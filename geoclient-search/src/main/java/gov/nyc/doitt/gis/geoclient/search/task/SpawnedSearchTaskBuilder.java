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

import gov.nyc.doitt.gis.geoclient.search.SearchResult;

/**
 * Builds follow-up (subsearch) tasks derived from the results of earlier
 * searches.
 *
 * @author mlipper
 */
public interface SpawnedSearchTaskBuilder {
    /**
     * Builds subsearch tasks for the given search result.
     *
     * @param searchResult the result from which to spawn subsearches
     * @return the subsearch tasks, possibly empty
     */
    List<SearchTask> getSearchTasks(SearchResult searchResult);
}
