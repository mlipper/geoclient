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

import java.net.URI;

import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.MapProperty;
import org.gradle.api.provider.Property;

public interface ApiServerExtension {
    ListProperty<String> getArguments();

    MapProperty<String, String> getEnvironment();

    Property<Long> getSleepSecondsAfterStart();

    Property<Long> getSleepSecondsAfterStop();

    Property<Long> getStartupTimeoutSeconds();

    /** The shared build service which runs the server for the duration of a build. */
    Property<ApiServerService> getService();

    Property<String> getJavaCommand();

    Property<URI> getBaseUri();

    RegularFileProperty getPidFile();

    RegularFileProperty getServerJar();
}
