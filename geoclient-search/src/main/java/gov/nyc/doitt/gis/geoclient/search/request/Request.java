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
 * Base class for the requests that a {@link gov.nyc.doitt.gis.geoclient.search.Search} sends to
 * Geosupport. Each request tracks the sub-search level at which it was created.
 *
 * @author mlipper
 */
public abstract class Request {
    private int level = 0;

    /** Creates a request at the initial level (0). */
    public Request() {
        super();
    }

    /**
     * Creates a request at the given sub-search level.
     *
     * @param level the sub-search level of the request
     */
    public Request(int level) {
        super();
        this.level = level;
    }

    /**
     * Returns true if any input value was assigned (guessed) rather than parsed from user input.
     *
     * @return true if any input value was assigned
     */
    public abstract boolean containsAssignedValue();

    /**
     * Returns a short, human-readable summary of this request's input values.
     *
     * @return a summary of this request's input values
     */
    public abstract String summarize();

    /** Increases the sub-search level of this request by one. */
    public void incrementLevel() {
        level++;
    }

    /**
     * Returns the sub-search level of this request.
     *
     * @return the sub-search level
     */
    public int getLevel() {
        return level;
    }

    /**
     * Sets the sub-search level of this request.
     *
     * @param level the sub-search level
     */
    public void setLevel(int level) {
        this.level = level;
    }

    /**
     * Returns true if the input value is non-null and was assigned, not parsed from user input.
     *
     * @param inputValue the input value to check, possibly null
     * @return true if the input value is non-null and assigned
     */
    protected boolean isAssigned(InputValue inputValue) {
        if (inputValue == null) {
            return false;
        }
        return inputValue.isAssigned();
    }

    /**
     * Returns the value of the input value, or null if the input value is null.
     *
     * @param inputValue the input value to read, possibly null
     * @return the string value, or null if the input value is null
     */
    protected String stringValueOrNull(InputValue inputValue) {
        return inputValue != null ? inputValue.getValue() : null;
    }
}
