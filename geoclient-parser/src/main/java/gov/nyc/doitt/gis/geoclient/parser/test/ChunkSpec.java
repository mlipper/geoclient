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

import java.util.List;

import gov.nyc.doitt.gis.geoclient.parser.Input;
import gov.nyc.doitt.gis.geoclient.parser.ParseContext;
import gov.nyc.doitt.gis.geoclient.parser.token.Chunk;

/**
 * Test fixture describing the expected {@link Chunk}s for an input string whose
 * token values are delimited with square brackets.
 *
 * @author mlipper
 */
public class ChunkSpec {
    private final String id;
    private final String delimitedTokenValues;
    private final List<Chunk> chunks;
    /**
     * Creates a chunk specification.
     *
     * @param id                   identifier used for the {@link Input}
     * @param delimitedTokenValues input text with token values enclosed in square
     *                             brackets
     * @param chunks               the expected chunks
     */
    public ChunkSpec(String id, String delimitedTokenValues, List<Chunk> chunks) {
        super();
        this.id = id;
        this.delimitedTokenValues = delimitedTokenValues;
        this.chunks = chunks;
    }

    /**
     * Returns an {@link Input} built from this spec's id and plain text.
     *
     * @return the input
     */
    public Input input() {
        return new Input(this.id, plainText());
    }

    /**
     * Returns the input text with the square bracket delimiters removed.
     *
     * @return the plain input text
     */
    public String plainText() {
        return this.delimitedTokenValues.replaceAll("[\\[\\]]", "");
    }

    /**
     * Returns the input text including the square bracket token delimiters.
     *
     * @return the delimited input text
     */
    public String delimitedText() {
        return this.delimitedTokenValues;
    }

    /**
     * Returns the identifier of this spec.
     *
     * @return the spec id
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the expected chunks.
     *
     * @return the expected chunks
     */
    public List<Chunk> getChunks() {
        return chunks;
    }

    /**
     * Returns the number of expected chunks, or zero if there are none.
     *
     * @return the chunk count
     */
    public int chunkCount() {
        return this.chunks == null ? 0 : this.chunks.size();
    }

    /**
     * Returns the first expected chunk.
     *
     * @return the first chunk
     * @throws IllegalStateException if there are no chunks
     */
    public Chunk firstChunk() {
        if (this.chunkCount() == 0) {
            throw new IllegalStateException("There are zero Chunks.");
        }
        return this.chunks.get(0);
    }

    /**
     * Returns the second expected chunk.
     *
     * @return the second chunk
     * @throws IllegalStateException if there are fewer than two chunks
     */
    public Chunk secondChunk() {
        if (this.chunkCount() < 2) {
            throw new IllegalStateException("There are less than two Chunks.");
        }
        return this.chunks.get(1);
    }

    /**
     * Returns {@code true} if the given context's chunks equal this spec's chunks.
     *
     * @param parseContext the context whose chunks are compared
     * @return {@code true} if the chunks are equal, otherwise {@code false}
     */
    public boolean matchesStateOf(ParseContext parseContext) {
        return this.chunks.equals(parseContext.getChunks());
    }

    /**
     * Returns the expected chunk types as a comma-separated string.
     *
     * @return the comma-separated chunk type names
     */
    public String chunkTypeNames() {
        StringBuffer buff = new StringBuffer();
        for (Chunk chunk : this.chunks) {
            buff.append(chunk.getType());
            buff.append(",");
        }
        String chunkTypes = buff.substring(0, buff.length() - 1);
        return chunkTypes;
    }

}
