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

import java.util.Map;

/**
 * Summary of a single search task result: its match status, the request sent
 * to Geosupport and the response returned.
 *
 * @author mlipper
 */
public class SearchSummary {
    private String level;
    private MatchStatus status;
    private String request;
    private Map<String, Object> response;

    /**
     * Returns the match status of this result.
     *
     * @return the match status
     */
    public MatchStatus getStatus() {
        return status;
    }

    /**
     * Sets the match status of this result.
     *
     * @param status the match status
     */
    public void setStatus(MatchStatus status) {
        this.status = status;
    }

    /**
     * Returns the description of the request that produced this result.
     *
     * @return the request description
     */
    public String getRequest() {
        return request;
    }

    /**
     * Sets the description of the request that produced this result.
     *
     * @param request the request description
     */
    public void setRequest(String request) {
        this.request = request;
    }

    /**
     * Returns the Geosupport response data for this result.
     *
     * @return the response fields keyed by name
     */
    public Map<String, Object> getResponse() {
        return response;
    }

    /**
     * Sets the Geosupport response data for this result.
     *
     * @param response the response fields keyed by name
     */
    public void setResponse(Map<String, Object> response) {
        this.response = response;
    }

    /**
     * Returns the search depth level at which this result was produced.
     *
     * @return the search level
     */
    public String getLevel() {
        return level;
    }

    /**
     * Sets the search depth level at which this result was produced.
     *
     * @param level the search level
     */
    public void setLevel(String level) {
        this.level = level;
    }
}
