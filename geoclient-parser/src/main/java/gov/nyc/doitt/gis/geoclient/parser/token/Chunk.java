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
package gov.nyc.doitt.gis.geoclient.parser.token;

import java.util.ArrayList;
import java.util.List;

import gov.nyc.doitt.gis.geoclient.parser.util.TextUtils;

/**
 * A piece of input text, typed by {@link ChunkType}, together with the
 * {@link Token}s identified within it.
 *
 * @author mlipper
 */
public class Chunk {
    private final String text;
    private ChunkType chunkType;
    private List<Token> tokens;

    /**
     * Creates a chunk with no tokens.
     *
     * @param chunkType the kind of chunk
     * @param text      the chunk's text
     */
    public Chunk(ChunkType chunkType, String text) {
        super();
        this.chunkType = chunkType;
        this.text = text;
        this.tokens = new ArrayList<>();
    }

    /**
     * Returns {@code true} if this chunk's text is neither null nor empty.
     *
     * @return {@code true} if this chunk has text, otherwise {@code false}
     */
    public boolean containsText() {
        return this.text != null && this.text.length() > 0;
    }

    /**
     * Returns the number of tokens in this chunk.
     *
     * @return the token count
     */
    public int tokenCount() {
        return tokens.size();
    }

    /**
     * Returns {@code true} if the given token is one of this chunk's tokens.
     *
     * @param o the token to look for
     * @return {@code true} if this chunk contains the token, otherwise {@code false}
     */
    public boolean contains(Token o) {
        return tokens.contains(o);
    }

    /**
     * Creates a new {@link ChunkType#SUBSTRING} chunk from a sanitized portion of
     * this chunk's text.
     *
     * @param start the beginning index, inclusive
     * @param end   the ending index, exclusive
     * @return a new chunk containing no tokens
     */
    public Chunk subChunk(int start, int end) {
        return new Chunk(ChunkType.SUBSTRING, TextUtils.sanitize(this.text.substring(start, end)));
    }

    /**
     * Returns this chunk's text with a pipe character inserted at each of the two
     * given positions, for debugging purposes.
     *
     * @param start the index at which to insert the opening pipe
     * @param end   the index of the character after which to insert the closing
     *              pipe
     * @return the highlighted text
     */
    public String highlight(int start, int end) {
        StringBuffer buff = new StringBuffer(this.text);
        buff.insert(start, "|");
        buff.insert(end + 1, "|");
        return buff.toString();
    }

    /**
     * Adds a token to this chunk and returns {@code true} if it was added.
     *
     * @param e the token to add
     * @return {@code true} if the token was added
     */
    public boolean add(Token e) {
        return tokens.add(e);
    }

    /**
     * Returns this chunk's text.
     *
     * @return the chunk text
     */
    public String getText() {
        return text;
    }

    /**
     * Returns the kind of this chunk.
     *
     * @return the chunk type
     */
    public ChunkType getType() {
        return chunkType;
    }

    /**
     * Sets the kind of this chunk.
     *
     * @param chunkType the new chunk type
     */
    public void setType(ChunkType chunkType) {
        this.chunkType = chunkType;
    }

    /**
     * Returns the tokens identified within this chunk.
     *
     * @return the chunk's tokens
     */
    public List<Token> getTokens() {
        return tokens;
    }

    /**
     * Replaces the tokens identified within this chunk.
     *
     * @param tokens the new list of tokens
     */
    public void setTokens(List<Token> tokens) {
        this.tokens = tokens;
    }

    /**
     * Returns a debugging representation of this chunk's type and text with each
     * token's span enclosed in square brackets.
     *
     * @return the pictogram string
     */
    public String pictogram() {
        StringBuffer buff = new StringBuffer(text);
        int offset = 0;
        for (Token token : tokens) {
            buff.insert(token.start() + offset, '[');
            buff.insert(token.end() + 1 + offset, ']');
            offset = offset + 2;
        }
        return String.format("%s: '%s'", chunkType, buff);
    }

    @Override
    public String toString() {
        return "Chunk [text=" + text + ", chunkType=" + chunkType + ", tokens=" + tokens + "]";
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((chunkType == null) ? 0 : chunkType.hashCode());
        result = prime * result + ((text == null) ? 0 : text.hashCode());
        result = prime * result + ((tokens == null) ? 0 : tokens.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Chunk other = (Chunk) obj;
        if (chunkType != other.chunkType)
            return false;
        if (text == null) {
            if (other.text != null)
                return false;
        }
        else if (!text.equals(other.text))
            return false;
        if (tokens == null) {
            if (other.tokens != null)
                return false;
        }
        else if (!tokens.equals(other.tokens))
            return false;
        return true;
    }

}
