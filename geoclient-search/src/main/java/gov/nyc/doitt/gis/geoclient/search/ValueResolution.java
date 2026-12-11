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

import java.util.ArrayList;
import java.util.List;

/**
 * Collects {@link InputValue}s, separating those that are resolved (usable as
 * search arguments) from those that are not.
 *
 * @author mlipper
 */
public class ValueResolution {
    private final List<InputValue> resolved = new ArrayList<>();
    private final List<InputValue> unresolved = new ArrayList<>();

    /**
     * Adds the value to the resolved or unresolved list depending on
     * {@link InputValue#isResolved()}.
     *
     * @param inputValue
     *            the value to add
     */
    public void add(InputValue inputValue) {
        if (inputValue.isResolved()) {
            resolved.add(inputValue);
        }
        else {
            unresolved.add(inputValue);
        }
    }

    /**
     * Returns the resolved values.
     *
     * @return the live list of resolved values
     */
    public List<InputValue> resolved() {
        return this.resolved;
    }

    /**
     * Returns the resolved value at the given index.
     *
     * @param index
     *            position in the resolved list
     * @return the resolved value
     */
    public InputValue resolvedValue(int index) {
        return this.resolved.get(index);
    }

    /**
     * Returns the unresolved value at the given index.
     *
     * @param index
     *            position in the unresolved list
     * @return the unresolved value
     */
    public InputValue unresolvedValue(int index) {
        return this.unresolved.get(index);
    }

    /**
     * Returns the number of resolved values.
     *
     * @return the resolved count
     */
    public int resolvedCount() {
        return this.resolved.size();
    }

    /**
     * Returns the number of unresolved values.
     *
     * @return the unresolved count
     */
    public int unresolvedCount() {
        return this.unresolved.size();
    }

    /**
     * Returns the number of resolved and unresolved values combined.
     *
     * @return the total count
     */
    public int totalCount() {
        return this.resolvedCount() + this.unresolvedCount();
    }
}
