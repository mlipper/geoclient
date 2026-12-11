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
package gov.nyc.doitt.gis.geoclient.search.request;

import gov.nyc.doitt.gis.geoclient.search.InputValue;

/**
 * Base class for requests that are scoped to a borough or zip code.
 *
 * @author mlipper
 */
public abstract class CountyRequest extends Request {
    private InputValue boroughInputValue;
    private InputValue zipInputValue;

    /** Creates a request at the initial level with no borough or zip code. */
    public CountyRequest() {
        super();
    }

    /**
     * Creates a request at the given level with the given borough and zip code input values.
     *
     * @param level the sub-search level of the request
     * @param borough the borough input value, or null if there is none
     * @param zip the zip code input value, or null if there is none
     */
    public CountyRequest(int level, InputValue borough, InputValue zip) {
        super(level);
        this.boroughInputValue = borough;
        this.zipInputValue = zip;
    }

    /**
     * Returns the borough value, or null if there is none.
     *
     * @return the borough value, or null if there is none
     */
    public String getBorough() {
        return stringValueOrNull(boroughInputValue);
    }

    /**
     * Returns the zip code value, or null if there is none.
     *
     * @return the zip code value, or null if there is none
     */
    public String getZip() {
        return stringValueOrNull(zipInputValue);
    }

    /**
     * Returns the borough input value.
     *
     * @return the borough input value
     */
    public InputValue getBoroughInputValue() {
        return boroughInputValue;
    }

    /**
     * Sets the borough input value.
     *
     * @param boroughInputValue the borough input value
     */
    public void setBoroughInputValue(InputValue boroughInputValue) {
        this.boroughInputValue = boroughInputValue;
    }

    /**
     * Returns the zip code input value.
     *
     * @return the zip code input value
     */
    public InputValue getZipInputValue() {
        return zipInputValue;
    }

    /**
     * Sets the zip code input value.
     *
     * @param zipInputValue the zip code input value
     */
    public void setZipInputValue(InputValue zipInputValue) {
        this.zipInputValue = zipInputValue;
    }

    @Override
    public boolean containsAssignedValue() {
        return isAssigned(boroughInputValue) || isAssigned(zipInputValue);
    }

}
