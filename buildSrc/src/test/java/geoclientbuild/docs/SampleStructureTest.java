/*
 * Copyright 2013-2026 the original author or authors.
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
package geoclientbuild.docs;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SampleStructureTest {

    private static String sample(String json) {
        return "// tag::user_guide[]\n" + json + "\n// end::user_guide[]\n";
    }

    @Test
    void valuesAreIgnored() {
        String committed = sample("{\"id\": \"1\", \"zip\": null, \"items\": [\"a\", \"b\"], \"nested\": {\"x\": 1}}");
        String generated = sample("{\"id\": \"2\", \"zip\": \"10025\", \"items\": [], \"nested\": {\"x\": \"y\"}}");
        assertThat(SampleStructure.differences(committed, generated)).isEmpty();
    }

    @Test
    void reportsAddedAndRemovedFieldsIncludingNestedOnes() {
        String committed = sample("{\"address\": {\"street\": \"a\", \"oldField\": 1}}");
        String generated = sample("{\"address\": {\"street\": \"a\", \"newField\": 1}}");
        assertThat(SampleStructure.differences(committed, generated)).containsExactly(
            "missing from the new response: $.address.oldField", "not in the committed sample: $.address.newField");
    }

    @Test
    void arrayElementsAreMergedSoTheirNumberDoesNotMatter() {
        String committed = sample("{\"rows\": [{\"a\": 1}, {\"b\": 2}]}");
        String generated = sample("{\"rows\": [{\"a\": 1, \"b\": 2}, {\"a\": 3}, {\"b\": 4}]}");
        assertThat(SampleStructure.differences(committed, generated)).isEmpty();
        assertThat(SampleStructure.differences(committed, sample("{\"rows\": [{\"c\": 1}]}"))).hasSize(3);
    }
}
