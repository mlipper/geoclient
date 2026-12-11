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
package gov.nyc.doitt.gis.geoclient.search;

import java.util.ArrayList;
import java.util.List;

import gov.nyc.doitt.gis.geoclient.parser.LocationTokens;
import gov.nyc.doitt.gis.geoclient.search.policy.SearchPolicy;

/**
 * Accumulates the {@link Search}es performed for a single location input and
 * determines, through its {@link SearchPolicy}, which one is an exact match.
 *
 * @author mlipper
 */
public class SearchResult {
    private final SearchPolicy searchPolicy;
    private final LocationTokens locationTokens;
    private final List<Search> searches = new ArrayList<>();
    private int exactMatchIndex = -1;
    private int currentLevel = 0;

    /**
     * Creates an empty result for the parsed location.
     *
     * @param searchPolicy
     *            the policy used to find exact matches and plan sub-searches
     * @param locationTokens
     *            the tokens parsed from the input
     */
    public SearchResult(SearchPolicy searchPolicy, LocationTokens locationTokens) {
        super();
        this.searchPolicy = searchPolicy;
        this.locationTokens = locationTokens;
    }

    /**
     * Returns the identifier of the input being searched.
     *
     * @return the input id
     */
    public String getId() {
        return this.locationTokens.getInput().getId();
    }

    /**
     * Returns the original, unsanitized input string.
     *
     * @return the input string
     */
    public String getInputString() {
        return this.locationTokens.getInput().getUnsanitizedValue();
    }

    /**
     * Adds a search and raises the current level if the search's level is higher.
     *
     * @param search
     *            the search to add
     */
    public void add(Search search) {
        if (currentLevel < search.getLevel()) {
            currentLevel = search.getLevel();
        }
        this.searches.add(search);
    }

    /**
     * Returns the highest search level added so far.
     *
     * @return the current level
     */
    public int getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Returns the policy governing this result.
     *
     * @return the search policy
     */
    public SearchPolicy getSearchPolicy() {
        return searchPolicy;
    }

    /**
     * Returns the search the policy considers an exact match.
     *
     * @return the exact match, or {@code null} if there is none
     */
    public Search getExactMatch() {
        if (!isExactMatch()) {
            return null;
        }
        return this.searches.get(exactMatchIndex);
    }

    /**
     * Asks the policy to find an exact match among the searches and records it.
     *
     * @return {@code true} if an exact match exists
     */
    public boolean isExactMatch() {
        markExactMatch(searchPolicy.findExactMatch(this));
        return this.exactMatchIndex >= 0;
    }

    /**
     * Returns all searches added so far.
     *
     * @return the live list of searches
     */
    public List<Search> getSearches() {
        return searches;
    }

    /**
     * Returns the searches that were not rejected.
     *
     * @return a new list of successful searches
     */
    public List<Search> getSuccessfulSearches() {
        List<Search> successfulSearches = new ArrayList<>();
        for (Search search : this.searches) {
            if (!search.isRejected()) {
                successfulSearches.add(search);
            }
        }
        return successfulSearches;
    }

    /**
     * Returns the searches that were rejected.
     *
     * @return a new list of rejected searches
     */
    public List<Search> getRejectedSearches() {
        List<Search> rejectedSearches = new ArrayList<>();
        for (Search search : this.searches) {
            if (search.isRejected()) {
                rejectedSearches.add(search);
            }
        }
        return rejectedSearches;
    }

    /**
     * Returns the tokens parsed from the input.
     *
     * @return the location tokens
     */
    public LocationTokens getLocationTokens() {
        return locationTokens;
    }

    /**
     * Counts the searches that were not rejected.
     *
     * @return the number of successful searches
     */
    public int successCount() {
        int i = 0;
        for (Search search : this.searches) {
            if (!search.isRejected()) {
                i++;
            }
        }
        return i;
    }

    /**
     * Returns the searches the policy selects as input for the next sub-searches.
     *
     * @return the searches to base sub-searches on
     */
    public List<Search> inputForSubSearches() {
        return this.searchPolicy.inputForSubSearches(this);
    }

    /**
     * Returns the successful searches whose level is at or below the given level.
     *
     * @param level
     *            the maximum search level
     * @return a new list of matching searches
     */
    public List<Search> successfulSearchesEqualOrLessThan(int level) {
        List<Search> matchingSearches = new ArrayList<>();
        for (Search search : this.searches) {
            if (!search.isRejected() && search.lessThanOrEqualTo(level)) {
                matchingSearches.add(search);
            }
        }
        return matchingSearches;
    }

    private void markExactMatch(Search search) {
        if (search != null) {
            int index = this.searches.indexOf(search);
            if (index < 0 || index + 1 > this.searches.size()) {
                throw new IllegalArgumentException(
                    String.format("Give index %d is out of range for the search list whose size is %d.", index,
                        this.searches.size()));
            }
            this.exactMatchIndex = index;
        }
    }

    @Override
    public String toString() {
        return "SearchResult [searches=" + searches.size() + ", locationTokens=" + locationTokens + ", exactMatchIndex="
                + exactMatchIndex + "]";
    }

}
