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
 * Request for a borough, block and lot (BBL) identifier.
 *
 * @author mlipper
 */
public class BblRequest extends CountyRequest {
    private InputValue blockInputValue;
    private InputValue lotInputValue;

    /** Creates a request with no input values at the initial level. */
    public BblRequest() {
        super();
    }

    /**
     * Creates a request with the same level, borough, block and lot input values as the given request.
     * Similar to a copy constructor, but specifically for BblRequest objects.
     * @param anotherRequest the request to copy
     */
    public BblRequest(BblRequest anotherRequest) {
        super(anotherRequest.getLevel(), anotherRequest.getBoroughInputValue(), null);
        this.blockInputValue = anotherRequest.getBlockInputValue();
        this.lotInputValue = anotherRequest.getLotInputValue();
    }

    /**
     * Returns the tax block value, or null if there is none.
     *
     * @return the tax block value, or null if there is none
     */
    public String getBlock() {
        return stringValueOrNull(blockInputValue);
    }

    /**
     * Returns the tax lot value, or null if there is none.
     *
     * @return the tax lot value, or null if there is none
     */
    public String getLot() {
        return stringValueOrNull(lotInputValue);
    }

    /**
     * Returns the block input value.
     *
     * @return the block input value
     */
    public InputValue getBlockInputValue() {
        return blockInputValue;
    }

    /**
     * Sets the block input value.
     *
     * @param blockInputValue the block input value
     */
    public void setBlockInputValue(InputValue blockInputValue) {
        this.blockInputValue = blockInputValue;
    }

    /**
     * Returns the lot input value.
     *
     * @return the lot input value
     */
    public InputValue getLotInputValue() {
        return lotInputValue;
    }

    /**
     * Sets the lot input value.
     *
     * @param lotInputValue the lot input value
     */
    public void setLotInputValue(InputValue lotInputValue) {
        this.lotInputValue = lotInputValue;
    }

    @Override
    public void setZipInputValue(InputValue zipInputValue) {
        throw new UnsupportedOperationException(getClass().getSimpleName() + " does not support zip input.");
    }

    @Override
    public String toString() {
        return "BblRequest [level= " + getLevel() + ", borough=" + getBorough() + ", block=" + getBlock() + ", lot="
                + getLot() + "]";
    }

    @Override
    public boolean containsAssignedValue() {
        return super.containsAssignedValue() || isAssigned(blockInputValue) || isAssigned(lotInputValue);
    }

    @Override
    public String summarize() {
        return String.format("bbl [borough=%s, block=%s, lot=%s]", getBorough(), getBlock(), getLot());
    }

}
