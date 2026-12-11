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

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.Strings;

/**
 * The outcome of a Geosupport call: its {@link ResponseStatus}, the geocode
 * values returned and the time the response was created.
 *
 * @author mlipper
 */
public class Response {
    private final ResponseStatus responseStatus;
    private final Map<String, Object> geocodes;
    private final Instant timestamp;

    /**
     * Creates a response, recording the current time as its timestamp.
     *
     * @param responseStatus
     *            the Geosupport return codes and similar names
     * @param geocodes
     *            the geocode values returned by Geosupport
     */
    public Response(ResponseStatus responseStatus, Map<String, Object> geocodes) {
        super();
        this.responseStatus = responseStatus;
        this.geocodes = geocodes;
        this.timestamp = Instant.now();
    }

    /**
     * Indicates whether the first return code's message mentions the street name,
     * ignoring case.
     *
     * @param streetName
     *            the street name to look for
     * @return {@code true} if the message contains the street name
     */
    public boolean messageAppliesTo(String streetName) {
        GeosupportReturnCode grc = this.responseStatus.getGeosupportReturnCode();
        return Strings.CI.contains((CharSequence) grc.getMessage(), streetName);
    }

    /**
     * Indicates whether Geosupport requires a compass direction to continue.
     *
     * @return {@code true} if a compass direction is required
     */
    public boolean isCompassDirectionRequired() {
        return responseStatus.isCompassDirectionRequired();
    }

    /**
     * Indicates whether Geosupport rejected the request.
     *
     * @return {@code true} if the response was rejected
     */
    public boolean isRejected() {
        return this.responseStatus.isRejected();
    }

    /**
     * Returns the number of similar street names suggested by Geosupport.
     *
     * @return the similar names count
     */
    public int similarNamesCount() {
        return responseStatus.similarNamesCount();
    }

    /**
     * Returns the similar street names suggested by Geosupport.
     *
     * @return the similar names
     */
    public List<String> getSimilarNames() {
        return responseStatus.getSimilarNames();
    }

    /**
     * Returns the Geosupport return codes and similar names.
     *
     * @return the response status
     */
    public ResponseStatus getResponseStatus() {
        return responseStatus;
    }

    /**
     * Returns the geocode values returned by Geosupport.
     *
     * @return the geocodes keyed by field name
     */
    public Map<String, Object> getGeocodes() {
        return geocodes;
    }

    /**
     * Returns the time this response was created.
     *
     * @return the creation timestamp
     */
    public Instant getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return "Response [responseStatus=" + responseStatus + "]";
    }

}
