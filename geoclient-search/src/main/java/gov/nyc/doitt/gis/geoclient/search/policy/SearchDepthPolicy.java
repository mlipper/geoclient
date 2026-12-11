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
package gov.nyc.doitt.gis.geoclient.search.policy;

import java.util.List;

import gov.nyc.doitt.gis.geoclient.search.Search;
import gov.nyc.doitt.gis.geoclient.search.SearchResult;

/**
 * Policy that decides which rejected searches may spawn sub-searches.
 *
 * @author mlipper
 */
public interface SearchDepthPolicy extends Policy {
    /**
     * Returns the searches in the given result that should be used as input for
     * the next level of sub-searches.
     *
     * @param searchResult the result containing the searches to examine
     * @return the searches that can spawn sub-searches at the next level
     */
    List<Search> inputForSubSearches(SearchResult searchResult);
}
