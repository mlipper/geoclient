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

import java.util.List;

import gov.nyc.doitt.gis.geoclient.parser.token.Chunk;

/**
 * Holder for the {@link Chunk}s produced by tokenizing and parsing the search
 * input.
 *
 * @author mlipper
 */
public class ParseTree {

    private List<Chunk> chunks;

    /**
     * Returns the chunks produced by parsing the search input.
     *
     * @return the parsed chunks
     */
    public List<Chunk> getChunks() {
        return chunks;
    }

    /**
     * Sets the chunks produced by parsing the search input.
     *
     * @param chunks the parsed chunks
     */
    public void setChunks(List<Chunk> chunks) {
        this.chunks = chunks;
    }

}
