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
package gov.nyc.doitt.gis.geoclient.parser.regex;

/**
 * Describes which part of the current chunk a regular expression match covers.
 *
 * @author mlipper
 */
public enum MatchType {
    /** The pattern matches the entire chunk. */
    COMPLETE,
    /** The pattern matches the end of the chunk, leaving preceding text to parse. */
    END_OF_INPUT,
    /** The pattern matches the start of the chunk. */
    START_OF_INPUT
}
