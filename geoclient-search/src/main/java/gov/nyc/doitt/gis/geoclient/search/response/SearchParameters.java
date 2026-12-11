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

import gov.nyc.doitt.gis.geoclient.search.policy.DefaultExactMatchPolicy;
import gov.nyc.doitt.gis.geoclient.search.policy.DefaultSearchDepthPolicy;
import gov.nyc.doitt.gis.geoclient.search.policy.DefaultSimilarNamesPolicy;
import gov.nyc.doitt.gis.geoclient.search.policy.SearchPolicy;

/**
 * Request parameters for a single-field search, including the input text and
 * options that tune the search policies and the content of the response.
 *
 * @author mlipper
 */
public class SearchParameters {
    /** Largest value allowed for {@code maxDepth}. */
    public static final int MAX_CONFIGURABLE_DEPTH = 6;
    private String input;
    private int maxDepth = DefaultSearchDepthPolicy.DEFAULT_MAX_DEPTH;
    private int similarNamesDistance = DefaultSimilarNamesPolicy.DEFAULT_SIMILAR_NAMES_DISTANCE;
    private int exactMatchMaxLevel = DefaultExactMatchPolicy.DEFAULT_EXACT_MATCH_MAX_LEVEL;
    private boolean exactMatchForSingleSuccess = DefaultExactMatchPolicy.DEFAULT_EXACT_MATCH_FOR_SINGLE_SUCCESS;
    private boolean returnTokens = false;
    private boolean returnPolicy = false;
    private boolean returnRejections = false;
    private boolean returnPossiblesWithExactMatch = false;

    /**
     * Creates parameters with no input and default policy settings.
     */
    public SearchParameters() {
        super();
    }

    /**
     * Creates parameters for the given input and default policy settings.
     *
     * @param input the single-field search text
     */
    public SearchParameters(String input) {
        super();
        this.input = input;
    }

    /**
     * Validates that required fields are populated and that bounded fields
     * fall within their supported ranges.
     *
     * @throws InvalidSearchParametersException if {@code input} is {@code null}
     *         or empty, or if {@code maxDepth} is outside the range
     *         {@code [0, }{@value #MAX_CONFIGURABLE_DEPTH}{@code ]}.
     */
    public void validate() {
        if (input == null || input.isEmpty()) {
            throw new InvalidSearchParametersException("'input' request parameter is required and must not be empty");
        }
        if (maxDepth < 0 || maxDepth > MAX_CONFIGURABLE_DEPTH) {
            throw new InvalidSearchParametersException(
                "'maxDepth' must be between 0 and " + MAX_CONFIGURABLE_DEPTH + " (inclusive); got " + maxDepth);
        }
    }

    /**
     * Returns the maximum search depth.
     *
     * @return the maximum search depth
     */
    public int getMaxDepth() {
        return maxDepth;
    }

    /**
     * Sets the maximum search depth.
     *
     * @param maxDepth the maximum search depth
     */
    public void setMaxDepth(int maxDepth) {
        this.maxDepth = maxDepth;
    }

    /**
     * Returns the maximum edit distance used when searching for similar street
     * names.
     *
     * @return the similar names distance
     */
    public int getSimilarNamesDistance() {
        return similarNamesDistance;
    }

    /**
     * Sets the maximum edit distance used when searching for similar street
     * names.
     *
     * @param similarNamesDistance the similar names distance
     */
    public void setSimilarNamesDistance(int similarNamesDistance) {
        this.similarNamesDistance = similarNamesDistance;
    }

    /**
     * Returns the deepest search level at which a result can be an exact match.
     *
     * @return the exact match maximum level
     */
    public int getExactMatchMaxLevel() {
        return exactMatchMaxLevel;
    }

    /**
     * Sets the deepest search level at which a result can be an exact match.
     *
     * @param exactMatchMaxLevel the exact match maximum level
     */
    public void setExactMatchMaxLevel(int exactMatchMaxLevel) {
        this.exactMatchMaxLevel = exactMatchMaxLevel;
    }

    /**
     * Returns whether a lone successful result is treated as an exact match.
     *
     * @return {@code true} if a single success is an exact match
     */
    public boolean isExactMatchForSingleSuccess() {
        return exactMatchForSingleSuccess;
    }

    /**
     * Sets whether a lone successful result is treated as an exact match.
     *
     * @param exactMatchForSingleSuccess {@code true} if a single success is an
     *        exact match
     */
    public void setExactMatchForSingleSuccess(boolean exactMatchForSingleSuccess) {
        this.exactMatchForSingleSuccess = exactMatchForSingleSuccess;
    }

    /**
     * Returns the single-field search text.
     *
     * @return the search input
     */
    public String getInput() {
        return input;
    }

    /**
     * Sets the single-field search text.
     *
     * @param input the search input
     */
    public void setInput(String input) {
        this.input = input;
    }

    /**
     * Returns whether the parse tree should be included in the response.
     *
     * @return {@code true} if tokens are returned
     */
    public boolean isReturnTokens() {
        return returnTokens;
    }

    /**
     * Sets whether the parse tree should be included in the response.
     *
     * @param returnTokens {@code true} to return tokens
     */
    public void setReturnTokens(boolean returnTokens) {
        this.returnTokens = returnTokens;
    }

    /**
     * Returns whether the applied policies should be included in the response.
     *
     * @return {@code true} if policies are returned
     */
    public boolean isReturnPolicy() {
        return returnPolicy;
    }

    /**
     * Sets whether the applied policies should be included in the response.
     *
     * @param returnPolicy {@code true} to return policies
     */
    public void setReturnPolicy(boolean returnPolicy) {
        this.returnPolicy = returnPolicy;
    }

    /**
     * Builds a {@link SearchPolicy} configured with the policy settings of
     * these parameters.
     *
     * @return a new, configured search policy
     */
    public SearchPolicy buildSearchPolicy() {
        SearchPolicy policy = new SearchPolicy();
        configure((DefaultExactMatchPolicy) policy.getExactMatchPolicy());
        configure((DefaultSearchDepthPolicy) policy.getSearchDepthPolicy());
        configure((DefaultSimilarNamesPolicy) policy.getSimilarNamesPolicy());
        return policy;
    }

    private void configure(DefaultExactMatchPolicy policy) {
        policy.setExactMatchForSingleSuccess(isExactMatchForSingleSuccess());
        policy.setExactMatchMaxLevel(getExactMatchMaxLevel());
    }

    private void configure(DefaultSearchDepthPolicy policy) {
        policy.setMaximumDepth(getMaxDepth());
    }

    private void configure(DefaultSimilarNamesPolicy policy) {
        policy.setSimilarNamesDistance(getSimilarNamesDistance());
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (exactMatchForSingleSuccess ? 1231 : 1237);
        result = prime * result + exactMatchMaxLevel;
        result = prime * result + ((input == null) ? 0 : input.hashCode());
        result = prime * result + maxDepth;
        result = prime * result + (returnPolicy ? 1231 : 1237);
        result = prime * result + (returnTokens ? 1231 : 1237);
        result = prime * result + similarNamesDistance;
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        SearchParameters other = (SearchParameters) obj;
        if (exactMatchForSingleSuccess != other.exactMatchForSingleSuccess)
            return false;
        if (exactMatchMaxLevel != other.exactMatchMaxLevel)
            return false;
        if (input == null) {
            if (other.input != null)
                return false;
        }
        else if (!input.equals(other.input))
            return false;
        if (maxDepth != other.maxDepth)
            return false;
        if (returnPolicy != other.returnPolicy)
            return false;
        if (returnTokens != other.returnTokens)
            return false;
        if (similarNamesDistance != other.similarNamesDistance)
            return false;
        return true;
    }

    /**
     * Returns whether rejected results should be included in the response.
     *
     * @return {@code true} if rejections are returned
     */
    public boolean isReturnRejections() {
        return returnRejections;
    }

    /**
     * Sets whether rejected results should be included in the response.
     *
     * @param returnRejections {@code true} to return rejections
     */
    public void setReturnRejections(boolean returnRejections) {
        this.returnRejections = returnRejections;
    }

    /**
     * Returns whether possible matches should be included in the response even
     * when an exact match exists.
     *
     * @return {@code true} if possible matches are returned with an exact match
     */
    public boolean isReturnPossiblesWithExactMatch() {
        return returnPossiblesWithExactMatch;
    }

    /**
     * Sets whether possible matches should be included in the response even
     * when an exact match exists.
     *
     * @param returnPossiblesWithExactMatch {@code true} to return possible
     *        matches with an exact match
     */
    public void setReturnPossiblesWithExactMatch(boolean returnPossiblesWithExactMatch) {
        this.returnPossiblesWithExactMatch = returnPossiblesWithExactMatch;
    }
}
