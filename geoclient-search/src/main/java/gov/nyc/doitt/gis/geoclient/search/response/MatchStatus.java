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
package gov.nyc.doitt.gis.geoclient.search.response;

/**
 * Classification of an individual search result based on how well it matched
 * the search input.
 *
 * @author mlipper
 */
public enum MatchStatus {
    /** The result satisfies the exact match policy. */
    EXACT_MATCH,
    /** The result is a plausible match but does not satisfy the exact match policy. */
    POSSIBLE_MATCH,
    /** The result was rejected by Geosupport or by the search policy. */
    REJECTED
}
