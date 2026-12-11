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

import java.util.List;

import gov.nyc.doitt.gis.geoclient.search.request.Request;

/**
 * A single request/response pair produced by executing one Geosupport search
 * as part of a {@link SearchResult}.
 *
 * @author mlipper
 */
public class Search {
    private final Request request;
    private final Response response;
    /**
     * Creates a search from a request and the response it produced.
     *
     * @param request
     *            the request that was executed
     * @param response
     *            the response to the request
     */
    public Search(Request request, Response response) {
        super();
        this.request = request;
        this.response = response;
    }

    /**
     * Returns the request that was executed.
     *
     * @return the request
     */
    public Request getRequest() {
        return request;
    }

    /**
     * Returns the response to the request.
     *
     * @return the response
     */
    public Response getResponse() {
        return response;
    }

    /**
     * Indicates whether Geosupport rejected the request.
     *
     * @return {@code true} if the response was rejected
     */
    public boolean isRejected() {
        return response.isRejected();
    }

    /**
     * Returns the similar street names suggested by Geosupport, if any.
     *
     * @return the similar names
     */
    public List<String> getSimilarNames() {
        return response.getSimilarNames();
    }

    /**
     * Indicates whether the response message mentions the given street name.
     *
     * @param streetName
     *            the street name to look for
     * @return {@code true} if the message applies to the street name
     */
    public boolean responseMessageAppliesTo(String streetName) {
        return this.response.messageAppliesTo(streetName);
    }

    /**
     * Returns the status of the response.
     *
     * @return the response status
     */
    public ResponseStatus getResponseStatus() {
        return response.getResponseStatus();
    }

    /**
     * Returns the level of the request within the search policy.
     *
     * @return the request level
     */
    public int getLevel() {
        return request.getLevel();
    }

    /**
     * Indicates whether this search's level is at or below the given level.
     *
     * @param level
     *            the level to compare against
     * @return {@code true} if this search's level is less than or equal to
     *         {@code level}
     */
    public boolean lessThanOrEqualTo(int level) {
        return getLevel() <= level;
    }

    @Override
    public String toString() {
        return "Search [request=" + request + ", responseIsRejected? " + response.isRejected() + "]";
    }
}
