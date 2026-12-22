/*
 * Copyright 2013-2025 the original author or authors.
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

import java.io.File;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.file.RegularFile;
import org.gradle.api.logging.Logger;
import org.gradle.api.logging.Logging;
import org.gradle.api.provider.Provider;

public class ApiServerPlugin implements Plugin<Project> {
    private Logger logger = Logging.getLogger(ApiServerPlugin.class);

    public static final String APISERVER_EXTENSION_NAME = "apiserver";
    public static final String APISERVER_INFO_TASK_NAME = "apiServerInfo";
    public static final String APISERVER_PLUGIN_NAME = "geoclientbuild.apiserver";

    public static final String DEFAULT_BASE_URI = "http://localhost:8080/geoclient/v2/";
    public static final String DEFAULT_JAVA_COMMAND = "java";
    public static final String DEFAULT_OUTPUT_DIRECTORY = "api-server";
    public static final String DEFAULT_PID_FILE = "api-server.pid";
    public static final String DEFAULT_PID_FILE_PATH = DEFAULT_OUTPUT_DIRECTORY + File.separator + DEFAULT_PID_FILE;
    public static final String DEFAULT_PROFILE = "docsamples";
    public static final Long DEFAULT_SLEEP_AFTER_START_SECONDS = 8L;
    public static final Long DEFAULT_SLEEP_AFTER_STOP_SECONDS = 4L;
    public static final Long DEFAULT_STARTUP_TIMEOUT_SECONDS = 120L;

    public void apply(Project project) {
        // Apply base plugin
        project.getPluginManager().apply("geoclientbuild.base");

        // Register the extension
        ApiServerExtension extension = registerExtension(project);

        registerService(project, extension);

        // Register tasks
        project.getTasks().register(StartServer.TASK_NAME, StartServer.class, task -> {
            task.getServerJar().set(extension.getServerJar());
            task.getJavaCommand().set(extension.getJavaCommand());
            task.getUri().set(extension.getBaseUri().get());
            List<String> args = new ArgumentsBuilder.BootArgumentsBuilder().host(
                extension.getBaseUri().get().getHost()).port(extension.getBaseUri().get().getPort()).contextPath(
                    extension.getBaseUri().get().getPath()).profile(DEFAULT_PROFILE).build();
            task.getArguments().set(args);
            task.getPidFile().set(extension.getPidFile());
            task.getSleepSecondsAfterStart().set(extension.getSleepSecondsAfterStart());
        });

        project.getTasks().register(StopServer.TASK_NAME, StopServer.class, task -> {
            task.getUri().set(extension.getBaseUri().get());
            task.getPidFile().set(extension.getPidFile());
        });

        project.getTasks().register(APISERVER_INFO_TASK_NAME, task -> {
            Provider<File> jarfile = extension.getServerJar().getAsFile();
            task.doLast(s -> {
                logger.info("ApiServer base URI: " + extension.getBaseUri().get().toString());
                logger.info("ApiServer JAR: " + jarfile.get().getAbsolutePath());
            });
        });
    }

    private void registerService(Project project, ApiServerExtension extension) {
        Provider<ApiServerService> service = project.getGradle().getSharedServices().registerIfAbsent(
            ApiServerService.SERVICE_NAME, ApiServerService.class, spec -> {
                ApiServerService.Params params = spec.getParameters();
                params.getServerJar().set(extension.getServerJar());
                params.getBaseUri().set(extension.getBaseUri());
                params.getArguments().set(extension.getBaseUri().map(
                    uri -> new ArgumentsBuilder.BootArgumentsBuilder().host(uri.getHost()).port(
                        uri.getPort()).contextPath(uri.getPath()).profile(DEFAULT_PROFILE).build()));
                params.getEnvironment().set(extension.getEnvironment());
                params.getJavaCommand().set(extension.getJavaCommand());
                params.getStartupTimeoutSeconds().set(extension.getStartupTimeoutSeconds());
            });
        extension.getService().set(service);
    }

    private ApiServerExtension registerExtension(Project project) {
        ApiServerExtension extension = project.getExtensions().create(ApiServerPlugin.APISERVER_EXTENSION_NAME,
            ApiServerExtension.class);
        // Configure the extension with some defaults

        // Configure default base URI
        try {
            extension.getBaseUri().convention(new URI(DEFAULT_BASE_URI));
        }
        catch (URISyntaxException e) {
            throw new RuntimeException("Invalid default base URI: " + DEFAULT_BASE_URI, e);
        }

        // Configure process environment
        extension.getSleepSecondsAfterStart().convention(DEFAULT_SLEEP_AFTER_START_SECONDS);
        extension.getSleepSecondsAfterStop().convention(DEFAULT_SLEEP_AFTER_STOP_SECONDS);
        extension.getStartupTimeoutSeconds().convention(DEFAULT_STARTUP_TIMEOUT_SECONDS);
        extension.getEnvironment().convention(System.getenv());
        extension.getArguments().convention(java.util.Collections.emptyList());
        extension.getJavaCommand().convention(DEFAULT_JAVA_COMMAND);
        // Change to tmpDir?
        Provider<RegularFile> pidFile = project.getLayout().getBuildDirectory().file(DEFAULT_PID_FILE_PATH);
        extension.getPidFile().convention(pidFile);
        return extension;
    }
}
