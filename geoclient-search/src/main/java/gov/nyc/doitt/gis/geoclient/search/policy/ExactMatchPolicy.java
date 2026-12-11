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

import gov.nyc.doitt.gis.geoclient.search.Search;
import gov.nyc.doitt.gis.geoclient.search.SearchResult;

/**
 * Policy that decides which search in a {@link SearchResult} is an exact match.
 *
 * @author mlipper
 */
public interface ExactMatchPolicy extends Policy {

    /**
     * Finds the search considered an exact match, or returns null if there is none.
     *
     * @param searchResult the result containing the searches to examine
     * @return the exact match search, or null if there is none
     */
    Search findExactMatch(SearchResult searchResult);
}
