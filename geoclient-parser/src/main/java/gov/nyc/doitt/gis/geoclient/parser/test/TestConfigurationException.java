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
package gov.nyc.doitt.gis.geoclient.parser.test;

/**
 * Thrown when a parser test fixture is misconfigured.
 *
 * @author mlipper
 */
public class TestConfigurationException extends RuntimeException {

    private static final long serialVersionUID = 5574362457850309141L;

    /**
     * Creates an exception with the given detail message.
     *
     * @param message the detail message
     */
    public TestConfigurationException(String message) {
        super(message);
    }

    /**
     * Creates an exception with the given detail message and cause.
     *
     * @param message the detail message
     * @param cause   the underlying cause
     */
    public TestConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
