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
 * Request for a building identification number (BIN).
 *
 * @author mlipper
 */
public class BinRequest extends Request {
    private InputValue binInputValue;

    /** Creates a request with no BIN at the initial level. */
    public BinRequest() {
        super();
    }

    /**
     * Creates a request with the same level and BIN input value as the given request.
     *
     * @param anotherRequest the request to copy
     */
    public BinRequest(BinRequest anotherRequest) {
        super(anotherRequest.getLevel());
        this.binInputValue = anotherRequest.getBinInputValue();
    }

    /**
     * Returns the BIN value, or null if there is none.
     *
     * @return the BIN value, or null if there is none
     */
    public String getBin() {
        return stringValueOrNull(binInputValue);
    }

    /**
     * Returns the BIN input value.
     *
     * @return the BIN input value
     */
    public InputValue getBinInputValue() {
        return binInputValue;
    }

    /**
     * Sets the BIN input value.
     *
     * @param binInputValue the BIN input value
     */
    public void setBinInputValue(InputValue binInputValue) {
        this.binInputValue = binInputValue;
    }

    @Override
    public String toString() {
        return "BinRequest [level= " + getLevel() + ", bin=" + getBin() + "]";
    }

    @Override
    public boolean containsAssignedValue() {
        return isAssigned(binInputValue);
    }

    @Override
    public String summarize() {
        return String.format("bin [%s]", getBin());
    }

}
