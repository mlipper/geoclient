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
package gov.nyc.doitt.gis.geoclient.parser;

import gov.nyc.doitt.gis.geoclient.parser.util.Assert;
import gov.nyc.doitt.gis.geoclient.parser.util.TextUtils;

/**
 * A single-field location input, holding both the raw and sanitized text.
 *
 * @author mlipper
 */
public class Input {
    private final String id;
    private final String value;
    private final String unsanitizedValue;

    /**
     * Creates an input.
     *
     * @param id          the input identifier, which must not be empty or null
     * @param inputString the raw input text, which must not be blank after
     *                    sanitization
     */
    public Input(String id, String inputString) {
        super();
        Assert.hasText(id, "id argument cannot be empty or null.");
        this.id = id;
        Assert.hasText(inputString, "inputString argument cannot be empty or null.");
        this.unsanitizedValue = inputString;
        this.value = TextUtils.sanitize(this.unsanitizedValue);
        Assert.hasText(this.value, "inputString cannot be empty or null after sanitization.");
    }

    /**
     * Returns the input identifier.
     *
     * @return the input identifier
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the sanitized input text.
     *
     * @return the sanitized input text
     */
    public String getValue() {
        return value;
    }

    /**
     * Returns the input text as originally provided.
     *
     * @return the unsanitized input text
     */
    public String getUnsanitizedValue() {
        return unsanitizedValue;
    }

    @Override
    public String toString() {
        return "Input [id=" + id + ", value=" + value + "]";
    }

}
