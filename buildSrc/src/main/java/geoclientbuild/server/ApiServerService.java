/*
 * Copyright 2013-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package geoclientbuild.server;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.logging.Logger;
import org.gradle.api.logging.Logging;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.services.BuildService;
import org.gradle.api.services.BuildServiceParameters;

import geoclientbuild.exec.JarExecutionService;
import geoclientbuild.exec.settings.Settings;

/**
 * Build service which runs the Geoclient API server for the duration of a
 * build. The server is started on first use by {@link #ensureStarted()} and
 * stopped when the build finishes, so tasks which need it do not have to be
 * wired to start and stop tasks.
 */
public abstract class ApiServerService implements BuildService<ApiServerService.Params>, AutoCloseable {

    public static final String SERVICE_NAME = "apiServer";

    private static final String READINESS_PATH = "version";
    private static final Duration POLL_INTERVAL = Duration.ofSeconds(1);

    public interface Params extends BuildServiceParameters {
        RegularFileProperty getServerJar();

        Property<URI> getBaseUri();

        ListProperty<String> getArguments();

        MapProperty<String, String> getEnvironment();

        Property<String> getJavaCommand();

        Property<Long> getStartupTimeoutSeconds();
    }

    private final Logger logger = Logging.getLogger(ApiServerService.class);

    private Settings settings;
    private JarExecutionService jarExecutionService;
    private Process process;

    /**
     * Starts the server if it has not been started yet and returns once it
     * answers HTTP requests.
     */
    public synchronized void ensureStarted() throws ApiServerException {
        if (process != null) {
            return;
        }
        Params params = getParameters();
        URI readinessUri = readinessUri(params);
        if (isReady(readinessUri)) {
            // Otherwise the readiness check would succeed against the other server.
            throw new ApiServerException(String.format(
                "Something is already answering at %s. Stop the running server before generating samples.",
                readinessUri));
        }
        settings = new Settings.Builder().withJavaCommand(params.getJavaCommand().get()).withJarFile(
            params.getServerJar().get().getAsFile()).withArguments(
                params.getArguments().get()).withSleepSecondsAfterStart(0L).build();
        Map<String, String> env = params.getEnvironment().getOrNull();
        if (env != null && !env.isEmpty()) {
            settings.setEnvironment(env);
        }
        jarExecutionService = new JarExecutionService(settings);
        try {
            process = jarExecutionService.start();
            logger.lifecycle("API server running with PID {}.", process.pid());
            awaitReady(process, readinessUri, params.getStartupTimeoutSeconds().get());
        }
        catch (Exception e) {
            stopQuietly();
            if (e instanceof ApiServerException apiServerException) {
                throw apiServerException;
            }
            throw new ApiServerException("Failed to start API server.", e);
        }
    }

    @Override
    public synchronized void close() {
        if (process == null) {
            return;
        }
        long pid = process.pid();
        logger.lifecycle("Stopping server process {}.", pid);
        stopQuietly();
        logger.lifecycle("Server process {} has been stopped.", pid);
    }

    private void stopQuietly() {
        if (process == null) {
            return;
        }
        try {
            jarExecutionService.stop(process);
        }
        catch (Exception e) {
            logger.warn("Error stopping API server process {}.", process.pid(), e);
        }
        finally {
            process = null;
        }
    }

    private URI readinessUri(Params params) {
        String base = params.getBaseUri().get().toString();
        return URI.create((base.endsWith("/") ? base : base + "/") + READINESS_PATH);
    }

    private boolean isReady(URI readinessUri) {
        HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        HttpRequest request = HttpRequest.newBuilder(readinessUri).timeout(Duration.ofSeconds(10)).GET().build();
        try {
            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() == 200) {
                return true;
            }
            logger.info("API server returned HTTP {} from {}; waiting.", response.statusCode(), readinessUri);
        }
        catch (IOException e) {
            logger.debug("API server not ready yet: {}", e.getMessage());
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiServerException("Interrupted while waiting for the API server.", e);
        }
        return false;
    }

    private void awaitReady(Process serverProcess, URI readinessUri, long timeoutSeconds)
            throws ApiServerException, InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(timeoutSeconds).toNanos();
        while (System.nanoTime() < deadline) {
            if (!serverProcess.isAlive()) {
                throw new ApiServerException(String.format(
                    "API server process exited with code %d before it was ready.", serverProcess.exitValue()));
            }
            if (isReady(readinessUri)) {
                logger.info("API server is ready at {}.", readinessUri);
                return;
            }
            Thread.sleep(POLL_INTERVAL);
        }
        throw new ApiServerException(
            String.format("API server was not ready at %s after %d seconds.", readinessUri, timeoutSeconds));
    }
}
