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

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Compares the structure (the names of the fields) of sample responses while
 * ignoring their values, which depend on the Geosupport data used to create
 * them.
 */
public final class SampleStructure {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private SampleStructure() {
    }

    /**
     * Returns a description of each field present in only one of the samples.
     * The result is empty if both samples have the same structure.
     *
     * @param expected the content of a sample file, including AsciiDoc tag comments
     * @param actual the content of a sample file, including AsciiDoc tag comments
     */
    public static List<String> differences(String expected, String actual) {
        Set<String> expectedPaths = paths(expected);
        Set<String> actualPaths = paths(actual);
        List<String> differences = new ArrayList<>();
        for (String path : expectedPaths) {
            if (!actualPaths.contains(path)) {
                differences.add("missing from the new response: " + path);
            }
        }
        for (String path : actualPaths) {
            if (!expectedPaths.contains(path)) {
                differences.add("not in the committed sample: " + path);
            }
        }
        return differences;
    }

    static Set<String> paths(String sample) {
        String json = sample.lines().filter(line -> !line.startsWith("//")).collect(Collectors.joining("\n"));
        Set<String> paths = new TreeSet<>();
        collect(MAPPER.readTree(json), "$", paths);
        return paths;
    }

    private static void collect(JsonNode node, String path, Set<String> paths) {
        if (node.isObject()) {
            for (Map.Entry<String, JsonNode> property : node.properties()) {
                String propertyPath = path + "." + property.getKey();
                paths.add(propertyPath);
                collect(property.getValue(), propertyPath, paths);
            }
        }
        else if (node.isArray()) {
            // Elements are merged because the number of elements depends on the data.
            Set<String> elementPaths = new LinkedHashSet<>();
            for (JsonNode element : node) {
                collect(element, path + "[]", elementPaths);
            }
            paths.addAll(elementPaths);
        }
    }
}
