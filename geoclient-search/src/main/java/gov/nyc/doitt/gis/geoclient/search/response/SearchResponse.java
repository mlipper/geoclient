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

import java.util.List;

import gov.nyc.doitt.gis.geoclient.parser.token.Chunk;

/**
 * Top-level response of a single-field search, containing the overall status,
 * the individual results and optionally the parse tree and policy summaries.
 *
 * @author mlipper
 */
public class SearchResponse {
    private String id;

    private Status status;

    private String input;

    private List<SearchSummary> results;

    private List<Chunk> parseTree;

    private List<PolicySummary> policy;

    /**
     * Returns the identifier of this response.
     *
     * @return the response id
     */
    public String getId() {
        return id;
    }

    /**
     * Sets the identifier of this response.
     *
     * @param id the response id
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Returns the overall status of the search.
     *
     * @return the search status
     */
    public Status getStatus() {
        return status;
    }

    /**
     * Sets the overall status of the search.
     *
     * @param status the search status
     */
    public void setStatus(Status status) {
        this.status = status;
    }

    /**
     * Returns the original search input text.
     *
     * @return the search input
     */
    public String getInput() {
        return input;
    }

    /**
     * Sets the original search input text.
     *
     * @param input the search input
     */
    public void setInput(String input) {
        this.input = input;
    }

    /**
     * Returns the chunks produced by parsing the search input.
     *
     * @return the parse tree chunks
     */
    public List<Chunk> getParseTree() {
        return parseTree;
    }

    /**
     * Sets the chunks produced by parsing the search input.
     *
     * @param parseTree the parse tree chunks
     */
    public void setParseTree(List<Chunk> parseTree) {
        this.parseTree = parseTree;
    }

    /**
     * Returns summaries of the search policies applied to the search.
     *
     * @return the policy summaries
     */
    public List<PolicySummary> getPolicy() {
        return policy;
    }

    /**
     * Sets summaries of the search policies applied to the search.
     *
     * @param policy the policy summaries
     */
    public void setPolicy(List<PolicySummary> policy) {
        this.policy = policy;
    }

    /**
     * Returns the summaries of the individual search results.
     *
     * @return the result summaries
     */
    public List<SearchSummary> getResults() {
        return results;
    }

    /**
     * Sets the summaries of the individual search results.
     *
     * @param results the result summaries
     */
    public void setResults(List<SearchSummary> results) {
        this.results = results;
    }

}
