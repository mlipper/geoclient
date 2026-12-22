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

import static org.gradle.api.plugins.JavaBasePlugin.DOCUMENTATION_GROUP;
import static org.gradle.api.plugins.JavaBasePlugin.VERIFICATION_GROUP;

import org.gradle.api.Plugin;
import org.gradle.api.Project;
import org.gradle.api.logging.Logger;
import org.gradle.api.logging.Logging;
import org.gradle.api.tasks.Sync;
import org.gradle.api.tasks.TaskProvider;

import geoclientbuild.server.ApiServerExtension;
import geoclientbuild.server.ApiServerPlugin;
import geoclientbuild.server.ApiServerService;

/**
 * Plugin to configure generation of the sample API responses used by the
 * documentation.
 * <p>
 * The samples are committed to the project's source directory
 * ({@value #DEFAULT_SAMPLES_SOURCE_DIR}) so the documentation site can be built
 * without Geosupport. Three tasks work with them:
 * <ul>
 * <li>{@value #GENERATE_SAMPLES_TASK_NAME} ({@link GenerateSamples}) calls the
 * geoclient service for each request in the requests file and writes the
 * responses to {@value #DEFAULT_SAMPLES_RESPONSE_DIR} in the build directory.
 * It is cacheable, so Geosupport is only needed when samples are actually
 * generated: its inputs changed, no cached result is available or
 * <code>--refresh</code> was specified.</li>
 * <li>{@value #REFRESH_SAMPLES_TASK_NAME} copies the output of
 * {@value #GENERATE_SAMPLES_TASK_NAME} over the committed samples. It does not
 * force new samples itself; to do that, specify <code>--refresh</code> for
 * {@value #GENERATE_SAMPLES_TASK_NAME}, e.g.
 * <code>generateSamples --refresh refreshSamples</code>.</li>
 * <li>{@value #VERIFY_SAMPLES_TASK_NAME} ({@link CompareSamples}) compares the
 * output of {@value #GENERATE_SAMPLES_TASK_NAME} with the committed samples and
 * warns, without failing the build, about differences in structure. Like
 * {@value #GENERATE_SAMPLES_TASK_NAME}, it only needs Geosupport when samples
 * are actually generated.</li>
 * </ul>
 * The documentation site itself never generates samples. If
 * {@value #REFRESH_SAMPLES_TASK_NAME} is requested together with the site, the
 * project's build script orders it first.
 */
public class DocumentationPlugin implements Plugin<Project> {

    public static final String GENERATE_SAMPLES_TASK_NAME = "generateSamples";
    public static final String REFRESH_SAMPLES_TASK_NAME = "refreshSamples";
    public static final String VERIFY_SAMPLES_TASK_NAME = "verifySamples";
    public static final String SAMPLES_EXTENSION_NAME = "samples";
    public static final String DEFAULT_SAMPLE_REQUESTS_FILE = "src/main/resources/requests.json";
    public static final String DEFAULT_SAMPLES_RESPONSE_DIR = "generated/samples";
    public static final String DEFAULT_VERIFY_SAMPLES_REPORT_FILE = "reports/samples/verifySamples.txt";
    public static final String DEFAULT_SAMPLES_SOURCE_DIR = "src/docs/asciidoc/samples";

    private Logger logger = Logging.getLogger(DocumentationPlugin.class);

    public void apply(Project project) {
        logger.info("Applying DocumentationPlugin...");
        SamplesExtension extension = registerExtension(project);
        TaskProvider<GenerateSamples> generateSamplesProvider = project.getTasks().register(GENERATE_SAMPLES_TASK_NAME,
            GenerateSamples.class, t -> {
                t.setGroup(DOCUMENTATION_GROUP);
                t.setDescription("Generates sample API responses into build/generated/samples. "
                        + "Cacheable; --refresh forces new samples.");
                t.getRequestsFile().convention(extension.getSampleRequestsFile());
                t.getDestinationDirectory().convention(extension.getSamplesResponseDirectory());
                project.getPluginManager().withPlugin(ApiServerPlugin.APISERVER_PLUGIN_NAME, p -> {
                    // If the ApiServerPlugin is applied, the API server is run by a build
                    // service which starts it when samples are generated and stops it when
                    // the build finishes.
                    logger.info("The {} plugin has been applied.", p.getClass().getSimpleName());
                    ApiServerExtension apiServerExtension = project.getExtensions().getByType(ApiServerExtension.class);
                    t.getBaseUri().set(apiServerExtension.getBaseUri());
                    t.getServerJar().set(apiServerExtension.getServerJar());
                    t.getApiServer().set(apiServerExtension.getService());
                    t.usesService(project.getGradle().getSharedServices().getRegistrations().getByName(
                        ApiServerService.SERVICE_NAME).getService());
                });
            });
        project.getTasks().register(REFRESH_SAMPLES_TASK_NAME, Sync.class, t -> {
            t.setGroup(DOCUMENTATION_GROUP);
            t.setDescription("Replaces the committed samples with the output of generateSamples. "
                    + "Run 'generateSamples --refresh' first to force new samples.");
            t.from(generateSamplesProvider);
            t.into(extension.getSamplesSourceDirectory());
        });
        project.getTasks().register(VERIFY_SAMPLES_TASK_NAME, CompareSamples.class, t -> {
            t.setGroup(VERIFICATION_GROUP);
            t.setDescription("Warns if the structure of newly generated samples differs from the committed ones.");
            t.getExpected().set(extension.getSamplesSourceDirectory());
            t.getReportFile().convention(
                project.getLayout().getBuildDirectory().file(DEFAULT_VERIFY_SAMPLES_REPORT_FILE));
            t.getActual().set(generateSamplesProvider.flatMap(GenerateSamples::getDestinationDirectory));
        });
    }

    private SamplesExtension registerExtension(Project project) {
        SamplesExtension extension = project.getExtensions().create(SAMPLES_EXTENSION_NAME, SamplesExtension.class);
        extension.getSampleRequestsFile().convention(
            project.getLayout().getProjectDirectory().file(DEFAULT_SAMPLE_REQUESTS_FILE));
        extension.getSamplesResponseDirectory().convention(
            project.getLayout().getBuildDirectory().dir(DEFAULT_SAMPLES_RESPONSE_DIR));
        extension.getSamplesSourceDirectory().convention(
            project.getLayout().getProjectDirectory().dir(DEFAULT_SAMPLES_SOURCE_DIR));
        return extension;
    }
}
