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

import gov.nyc.doitt.gis.geoclient.api.ReturnCodeValue;

/**
 * A Geosupport return code, reason code and message for a single call.
 *
 * @author mlipper
 */
public class GeosupportReturnCode {
    private String returnCode;
    private String reasonCode;
    private String message;

    /**
     * Indicates whether the return code means a compass direction is required.
     *
     * @return {@code true} if a compass direction is required
     */
    public boolean isCompassDirectionRequired() {
        return ReturnCodeValue.COMPASS_DIRECTION_REQUIRED.is(this.returnCode);
    }

    /**
     * Indicates whether the return code is neither a success nor a warning.
     *
     * @return {@code true} if Geosupport rejected the request
     */
    public boolean isRejected() {
        if (ReturnCodeValue.SUCCESS.is(this.returnCode) || ReturnCodeValue.WARN.is(this.returnCode)) {
            return false;
        }
        return true;
    }

    /**
     * Indicates whether the street was not recognized but similar names were
     * found.
     *
     * @return {@code true} if similar names are available
     */
    public boolean hasSimilarNames() {
        return ReturnCodeValue.NOT_RECOGNIZED_WITH_SIMILAR_NAMES.is(this.returnCode);
    }

    /**
     * Indicates whether a reason code has been set.
     *
     * @return {@code true} if the reason code is not null
     */
    public boolean hasReasonCode() {
        return this.reasonCode != null;
    }

    /**
     * Indicates whether a message has been included.
     *
     * @return {@code true} if the message is not null
     */
    public boolean hasMessage() {
        return this.message != null;
    }

    /**
     * Returns the Geosupport return code.
     *
     * @return the return code
     */
    public String getReturnCode() {
        return returnCode;
    }

    /**
     * Sets the Geosupport return code.
     *
     * @param geosupportReturnCode
     *            the return code
     */
    public void setReturnCode(String geosupportReturnCode) {
        this.returnCode = geosupportReturnCode;
    }

    /**
     * Returns the Geosupport reason code.
     *
     * @return the reason code
     */
    public String getReasonCode() {
        return reasonCode;
    }

    /**
     * Sets the Geosupport reason code.
     *
     * @param reasonCode
     *            the reason code
     */
    public void setReasonCode(String reasonCode) {
        this.reasonCode = reasonCode;
    }

    /**
     * Returns the Geosupport message.
     *
     * @return the message
     */
    public String getMessage() {
        return message;
    }

    /**
     * Sets the Geosupport message.
     *
     * @param message
     *            the message
     */
    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "GeosupportReturnCode [returnCode=" + returnCode + ", reasonCode=" + reasonCode + ", message=" + message
                + "]";
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((message == null) ? 0 : message.hashCode());
        result = prime * result + ((reasonCode == null) ? 0 : reasonCode.hashCode());
        result = prime * result + ((returnCode == null) ? 0 : returnCode.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        GeosupportReturnCode other = (GeosupportReturnCode) obj;
        if (message == null) {
            if (other.message != null)
                return false;
        }
        else if (!message.equals(other.message))
            return false;
        if (reasonCode == null) {
            if (other.reasonCode != null)
                return false;
        }
        else if (!reasonCode.equals(other.reasonCode))
            return false;
        if (returnCode == null) {
            if (other.returnCode != null)
                return false;
        }
        else if (!returnCode.equals(other.returnCode))
            return false;
        return true;
    }
}
