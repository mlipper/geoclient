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
package gov.nyc.doitt.gis.geoclient.search.response;

/**
 * Name and description of a search policy applied to a search, as reported in
 * a {@link SearchResponse}.
 *
 * @author mlipper
 */
public class PolicySummary {
    private String name;
    private String description;

    /**
     * Returns the name of the policy.
     *
     * @return the policy name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the name of the policy.
     *
     * @param name the policy name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns a human-readable description of the policy and its settings.
     *
     * @return the policy description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Sets the human-readable description of the policy.
     *
     * @param description the policy description
     */
    public void setDescription(String description) {
        this.description = description;
    }
}
