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
 * Request for an address consisting of a house number, street and borough or zip code.
 *
 * @author mlipper
 */
public class AddressRequest extends PlaceRequest {
    private InputValue basicHouseNumberInputValue;
    private InputValue houseNumberSuffixInputValue;

    /** Creates a request with no input values at the initial level. */
    public AddressRequest() {
        super();
    }

    // Copy constructor
    /**
     * Creates a request with the same level and input values as the given request.
     *
     * @param anotherRequest the request to copy
     */
    public AddressRequest(AddressRequest anotherRequest) {
        super(anotherRequest);
        this.basicHouseNumberInputValue = anotherRequest.getBasicHouseNumberInputValue();
        this.houseNumberSuffixInputValue = anotherRequest.getHouseNumberSuffixInputValue();
    }

    /**
     * Returns the house number combined with its suffix, or null if neither is present.
     *
     * @return the house number with suffix, or null if neither is present
     */
    public String getHouseNumber() {
        String basic = stringValueOrNull(basicHouseNumberInputValue);
        String suffix = stringValueOrNull(houseNumberSuffixInputValue);
        if (basic == null && suffix == null) {
            return null;
        }
        return (basic != null ? basic : "") + (suffix != null ? suffix : "");
    }

    /**
     * Returns the basic house number input value.
     *
     * @return the basic house number input value
     */
    public InputValue getBasicHouseNumberInputValue() {
        return basicHouseNumberInputValue;
    }

    /**
     * Sets the basic house number input value.
     *
     * @param basicHouseNumberInputValue the basic house number input value
     */
    public void setBasicHouseNumberInputValue(InputValue basicHouseNumberInputValue) {
        this.basicHouseNumberInputValue = basicHouseNumberInputValue;
    }

    /**
     * Returns the house number suffix input value.
     *
     * @return the house number suffix input value
     */
    public InputValue getHouseNumberSuffixInputValue() {
        return houseNumberSuffixInputValue;
    }

    /**
     * Sets the house number suffix input value.
     *
     * @param houseNumberSuffixInputValue the house number suffix input value
     */
    public void setHouseNumberSuffixInputValue(InputValue houseNumberSuffixInputValue) {
        this.houseNumberSuffixInputValue = houseNumberSuffixInputValue;
    }

    @Override
    public String toString() {
        return "AddressRequest [level=" + getLevel() + ", houseNumber=" + getHouseNumber() + ", street=" + getStreet()
                + ", borough=" + getBorough() + ", zip=" + getZip() + "]";
    }

    @Override
    public boolean containsAssignedValue() {
        return super.containsAssignedValue() || isAssigned(basicHouseNumberInputValue)
                || isAssigned(houseNumberSuffixInputValue);
    }

    @Override
    public String summarize() {
        return String.format("address [houseNumber=%s, street=%s, borough=%s, zip=%s]", getHouseNumber(), getStreet(),
            getBorough(), getZip());
    }
}
