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
package gov.nyc.doitt.gis.geoclient.search.task;

import java.util.List;

import gov.nyc.doitt.gis.geoclient.parser.LocationTokens;
import gov.nyc.doitt.gis.geoclient.search.policy.SearchPolicy;

/**
 * Builds the tasks for the first level of a search from the parsed input.
 *
 * @author mlipper
 */
public interface InitialSearchTaskBuilder {
    /**
     * Builds the initial search tasks for the given parsed input.
     *
     * @param searchPolicy the policy governing the search
     * @param locationTokens the parsed search input
     * @return the initial search tasks, empty if the input type is not supported
     */
    List<SearchTask> getSearchTasks(SearchPolicy searchPolicy, LocationTokens locationTokens);
}
