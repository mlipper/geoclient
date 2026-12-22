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
package geoclientbuild.docs;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

import org.gradle.api.DefaultTask;
import org.gradle.api.file.DirectoryProperty;
import org.gradle.api.file.RegularFile;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.Property;
import org.gradle.api.tasks.CacheableTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.InputFile;
import org.gradle.api.tasks.Internal;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.OutputDirectory;
import org.gradle.api.tasks.PathSensitive;
import org.gradle.api.tasks.PathSensitivity;
import org.gradle.api.tasks.TaskAction;
import org.gradle.api.tasks.options.Option;

import geoclientbuild.client.HttpClient;
import geoclientbuild.client.Request;
import geoclientbuild.client.Response;
import geoclientbuild.client.RestClient;
import geoclientbuild.server.ApiServerService;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * Writes the responses of API requests as sample files for the documentation.
 * <p>
 * The samples are determined by the requests and the service which answers
 * them, both of which are task inputs. The values in the responses (which depend
 * on the Geosupport data) are not tracked, so a previous result is reused from
 * the build cache until the requests or the service jar change. Use the
 * <code>--refresh</code> option to generate new samples regardless.
 * <p>
 * Geosupport is only needed when samples are actually generated, i.e. when an
 * input changed, no up-to-date or cached result is available, or
 * <code>--refresh</code> was specified. A run with <code>--refresh</code> is
 * never stored in the build cache.
 *
 * @see DocumentationPlugin
 */
@CacheableTask
abstract public class GenerateSamples extends DefaultTask {

    public static final String ASCIIDOC_BEGIN_TAG = "// tag::user_guide[]";
    public static final String ASCIIDOC_END_TAG = "// end::user_guide[]";

    @Input
    abstract public Property<URI> getBaseUri();

    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    abstract public RegularFileProperty getRequestsFile();

    /**
     * The jar of the service which generates the samples, if it is run by the
     * build. Declared as an input so samples are regenerated when it changes.
     */
    @Optional
    @InputFile
    @PathSensitive(PathSensitivity.NONE)
    abstract public RegularFileProperty getServerJar();

    /** Runs the service for the duration of the build when it is set. */
    @Internal
    abstract public Property<ApiServerService> getApiServer();

    /**
     * Forces new samples to be generated, even when the inputs have not changed
     * or a result is available from the build cache.
     */
    @Internal
    @Option(option = "refresh", description = "Generate new samples even if the inputs are unchanged or cached.")
    abstract public Property<Boolean> getRefresh();

    @OutputDirectory
    abstract public DirectoryProperty getDestinationDirectory();

    public GenerateSamples() {
        Property<Boolean> refresh = getRefresh();
        getOutputs().upToDateWhen(task -> !refresh.getOrElse(false));
        getOutputs().doNotCacheIf("--refresh was requested", task -> refresh.getOrElse(false));
    }

    @TaskAction
    public void generateSamples() {
        if (getApiServer().isPresent()) {
            getApiServer().get().ensureStarted();
        }
        JsonMapper.Builder builder = JsonMapper.builder();
        builder.enable(SerializationFeature.INDENT_OUTPUT);
        JsonMapper mapper = builder.build();
        File file = getRequestsFile().getAsFile().get();
        List<HttpRequestAdapter> requests = loadRequests(mapper, file);
        RestClient restClient = new HttpClient();
        for (HttpRequestAdapter request : requests) {
            try {
                StringBuffer buff = new StringBuffer(ASCIIDOC_BEGIN_TAG);
                buff.append('\n');
                getLogger().info("request: {}", request.toString());
                Response response = restClient.call(request);
                getLogger().info("response: {}", response.toString());
                if (response.getHttpCode() != 200) {
                    throw new RuntimeException(
                        String.format("Non-200 response code received: %d", response.getHttpCode()));
                }
                buff.append(format(mapper, response.getBody()));
                buff.append('\n');
                buff.append(ASCIIDOC_END_TAG);
                buff.append('\n');
                String responseStr = buff.toString();
                getLogger().info(responseStr);
                writeResponse(request, responseStr);
            }
            catch (Exception e) {
                getLogger().error(e.getMessage());
                throw new RuntimeException("Build failed:", e);
            }
        }
    }

    private List<HttpRequestAdapter> adapt(List<HttpRequestAdapter> requests) {
        final URI uri = insureEndsWithSlash(getBaseUri().get());
        getLogger().info("Using service base URI: {}", uri.toString());
        return requests.stream().map(r -> {
            String serviceUrl = uri.resolve(r.getType()).toString();
            getLogger().info("Using service endpoint URL: {}", serviceUrl);
            r.setUri(serviceUrl);
            r.setMethod(Request.HTTP_GET_METHOD);
            return r;
        }).collect(Collectors.toList());
    }

    private URI insureEndsWithSlash(URI uri) {
        String uriStr = uri.toString();
        if (!uriStr.endsWith("/")) {
            try {
                return new URI(uriStr + "/");
            }
            catch (URISyntaxException e) {
                throw new RuntimeException("Invalid URI: " + uriStr, e);
            }
        }
        return uri;
    }

    private List<HttpRequestAdapter> loadRequests(JsonMapper mapper, File file) {
        JsonNode node = mapper.readTree(file);
        JsonNode requestsNode = node.get("requests");
        TypeReference<List<HttpRequestAdapter>> typeReference = new TypeReference<List<HttpRequestAdapter>>() {
        };
        List<HttpRequestAdapter> requests = mapper.convertValue(requestsNode, typeReference);
        return adapt(requests);
    }

    private String format(JsonMapper mapper, String response) throws JacksonException {
        //mapper.enable(SerializationFeature.INDENT_OUTPUT);
        JsonNode root = mapper.readTree(response);
        return mapper.writeValueAsString(root);
    }

    private Path outputFilePath(String fileName) {
        RegularFile regularFile = getDestinationDirectory().file(fileName).get();
        File javaIoFile = regularFile.getAsFile();
        return Paths.get(javaIoFile.toURI());
    }

    private void writeResponse(HttpRequestAdapter request, String response) {
        String fileName = String.format("%s-%s.jsonc", request.getType(), request.getId());
        Path filePath = outputFilePath(fileName.replace('/', '-'));
        try {
            Files.writeString(filePath, response, StandardCharsets.UTF_8);
            getLogger().info("Successfully wrote {} file.", filePath.toString());
        }
        catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
