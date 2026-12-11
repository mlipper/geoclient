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
package gov.nyc.doitt.gis.geoclient.search.policy;

/**
 * Policy that decides whether a street name suggested by Geosupport is similar
 * enough to the input street name.
 *
 * @author mlipper
 */
public interface SimilarNamesPolicy extends Policy {
    /**
     * Returns true if the proposed street name is similar to the original one.
     *
     * @param original the street name that was originally searched for
     * @param proposed the street name proposed by Geosupport
     * @return true if the proposed name is similar to the original name
     */
    boolean isSimilarName(String original, String proposed);
}
