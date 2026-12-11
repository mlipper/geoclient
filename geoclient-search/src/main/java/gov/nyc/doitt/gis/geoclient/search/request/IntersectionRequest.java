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
 * Request for an intersection of two cross streets, optionally with a compass direction.
 *
 * @author mlipper
 */
public class IntersectionRequest extends CountyRequest {
    private InputValue crossStreetOneInputValue;
    private InputValue crossStreetTwoInputValue;
    private InputValue compassDirectionInputValue;

    /** Creates a request with no input values at the initial level. */
    public IntersectionRequest() {
        super();
    }

    /**
     * Creates a request with the same level and input values as the given request.
     *
     * @param anotherRequest the request to copy
     */
    public IntersectionRequest(IntersectionRequest anotherRequest) {
        super(anotherRequest.getLevel(), anotherRequest.getBoroughInputValue(), anotherRequest.getZipInputValue());
        this.crossStreetOneInputValue = anotherRequest.getCrossStreetOneInputValue();
        this.crossStreetTwoInputValue = anotherRequest.getCrossStreetTwoInputValue();
        this.compassDirectionInputValue = anotherRequest.getCompassDirectionInputValue();
    }

    /**
     * Returns the first cross street value, or null if there is none.
     *
     * @return the first cross street value, or null if there is none
     */
    public String getCrossStreetOne() {
        return stringValueOrNull(crossStreetOneInputValue);
    }

    /**
     * Returns the second cross street value, or null if there is none.
     *
     * @return the second cross street value, or null if there is none
     */
    public String getCrossStreetTwo() {
        return stringValueOrNull(crossStreetTwoInputValue);
    }

    /**
     * Returns the compass direction value, or null if there is none.
     *
     * @return the compass direction value, or null if there is none
     */
    public String getCompassDirection() {
        return stringValueOrNull(compassDirectionInputValue);
    }

    /**
     * Returns the first cross street input value.
     *
     * @return the first cross street input value
     */
    public InputValue getCrossStreetOneInputValue() {
        return crossStreetOneInputValue;
    }

    /**
     * Sets the first cross street input value.
     *
     * @param crossStreetOneInputValue the first cross street input value
     */
    public void setCrossStreetOneInputValue(InputValue crossStreetOneInputValue) {
        this.crossStreetOneInputValue = crossStreetOneInputValue;
    }

    /**
     * Returns the second cross street input value.
     *
     * @return the second cross street input value
     */
    public InputValue getCrossStreetTwoInputValue() {
        return crossStreetTwoInputValue;
    }

    /**
     * Sets the second cross street input value.
     *
     * @param crossStreetTwoInputValue the second cross street input value
     */
    public void setCrossStreetTwoInputValue(InputValue crossStreetTwoInputValue) {
        this.crossStreetTwoInputValue = crossStreetTwoInputValue;
    }

    /**
     * Returns the compass direction input value.
     *
     * @return the compass direction input value
     */
    public InputValue getCompassDirectionInputValue() {
        return compassDirectionInputValue;
    }

    /**
     * Sets the compass direction input value.
     *
     * @param compassDirectionInputValue the compass direction input value
     */
    public void setCompassDirectionInputValue(InputValue compassDirectionInputValue) {
        this.compassDirectionInputValue = compassDirectionInputValue;
    }

    @Override
    public String toString() {
        return "IntersectionRequest [level= " + getLevel() + ", crossStreetOne=" + getCrossStreetOne()
                + ", crossStreetTwo=" + getCrossStreetTwo() + ", compassDirection=" + getCompassDirection()
                + ", borough=" + getBorough() + ", zip=" + getZip() + "]";
    }

    @Override
    public boolean containsAssignedValue() {
        return super.containsAssignedValue() || isAssigned(crossStreetOneInputValue)
                || isAssigned(crossStreetTwoInputValue) || isAssigned(compassDirectionInputValue);
    }

    @Override
    public String summarize() {
        return String.format("intersection [crossStreetOne=%s, crossStreetTwo=%s, borough=%s, compassDirection=%s]",
            getCrossStreetOne(), getCrossStreetTwo(), getBorough(), getCompassDirection());
    }
}
