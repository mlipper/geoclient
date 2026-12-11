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
 * Request for a place such as a landmark or building name, scoped to a borough or zip code.
 *
 * @author mlipper
 */
public class PlaceRequest extends CountyRequest {
    private InputValue streetInputValue;

    /** Creates a request with no place name at the initial level. */
    public PlaceRequest() {
        super();
    }

    // Copy constructor
    /**
     * Creates a request with the same level and input values as the given request.
     *
     * @param anotherRequest the request to copy
     */
    public PlaceRequest(PlaceRequest anotherRequest) {
        super(anotherRequest.getLevel(), anotherRequest.getBoroughInputValue(), anotherRequest.getZipInputValue());
        this.streetInputValue = anotherRequest.getStreetInputValue();
    }

    /**
     * Returns the place name value, or null if there is none.
     *
     * @return the place name value, or null if there is none
     */
    public String getStreet() {
        return stringValueOrNull(streetInputValue);
    }

    /**
     * Returns the street (place name) input value.
     *
     * @return the street (place name) input value
     */
    public InputValue getStreetInputValue() {
        return streetInputValue;
    }

    /**
     * Sets the street (place name) input value.
     *
     * @param streetInputValue the street (place name) input value
     */
    public void setStreetInputValue(InputValue streetInputValue) {
        this.streetInputValue = streetInputValue;
    }

    @Override
    public String toString() {
        return "PlaceRequest [level= " + getLevel() + ", street=" + getStreet() + ", borough=" + getBorough() + ", zip="
                + getZip() + "]";
    }

    @Override
    public boolean containsAssignedValue() {
        return super.containsAssignedValue() || isAssigned(streetInputValue);
    }

    @Override
    public String summarize() {
        return String.format("place [name=%s, borough=%s, zip=%s]", getStreet(), getBorough(), getZip());
    }
}
