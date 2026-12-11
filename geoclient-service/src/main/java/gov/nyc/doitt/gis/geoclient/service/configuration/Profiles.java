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
package gov.nyc.doitt.gis.geoclient.service.configuration;

/**
 * Names of the Spring profiles used by the Geoclient service.
 *
 * @author mlipper
 */
public enum Profiles {

    /** Profile enabling API key support. */
    API_KEY("apikey");

    private final String value;

    private Profiles(String value) {
        this.value = value;
    }

    /**
     * Returns the profile name as used in Spring configuration.
     *
     * @return the profile name
     */
    public String value() {
        return this.value;
    }

}
