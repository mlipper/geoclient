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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import gov.nyc.doitt.gis.geoclient.parser.token.Chunk;
import gov.nyc.doitt.gis.geoclient.parser.token.ChunkType;
import gov.nyc.doitt.gis.geoclient.parser.token.Token;

/**
 * Maintains the state of the parsing process, including the input, the list of chunks created so far,
 * and the index of the current chunk being parsed.<p>
 *
 * This class is not thread-safe.
 *
 * @author mlipper
 */
public class ParseContext {
    private final Input input;
    private final List<Chunk> chunks;
    private final AtomicInteger currentChunkIndex;
    private boolean parsed;

    /**
     * Creates a context whose first chunk is the sanitized input value.
     *
     * @param input the input to be parsed
     */
    public ParseContext(Input input) {
        super();
        this.input = input;
        this.chunks = new ArrayList<Chunk>();
        this.chunks.add(new Chunk(ChunkType.ORIGINAL_INPUT, this.input.getValue()));
        this.currentChunkIndex = new AtomicInteger(0);
    }

    /**
     * Returns the text of the current chunk.
     *
     * @return the current chunk's text
     */
    public String currentChunkText() {
        return getCurrent().getText();
    }

    /**
     * Returns {@code true} if the input has been completely parsed.
     *
     * @return {@code true} if parsing is complete, otherwise {@code false}
     */
    public boolean isParsed() {
        return parsed;
    }

    /**
     * Sets whether the input has been completely parsed.
     *
     * @param parsed {@code true} if no further parsing is needed
     */
    public void setParsed(boolean parsed) {
        this.parsed = parsed;
    }

    /**
     * Adds the chunk and makes it the current chunk.
     *
     * @param chunk the chunk to add and make current
     */
    public void setCurrent(Chunk chunk) {
        this.chunks.add(chunk);
        this.currentChunkIndex.incrementAndGet();
    }

    /**
     * Returns the chunk currently being parsed.
     *
     * @return the current chunk
     */
    public Chunk getCurrent() {
        return this.chunks.get(this.currentChunkIndex.intValue());
    }

    /**
     * Adds the chunk without changing the current chunk.
     *
     * @param chunk the chunk to add
     */
    public void add(Chunk chunk) {
        this.chunks.add(chunk);
    }

    /**
     * Returns all chunks created so far, starting with the original input.
     *
     * @return the chunks in order of creation
     */
    public List<Chunk> getChunks() {
        return chunks;
    }

    /**
     * Returns the tokens of all chunks in this context.
     *
     * @return the tokens of every chunk, in chunk order
     */
    public List<Token> getTokens() {
        List<Token> tokens = new ArrayList<>();
        for (Chunk chunk : this.chunks) {
            tokens.addAll(chunk.getTokens());
        }
        return tokens;
    }
}
