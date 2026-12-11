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

import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;

import gov.nyc.doitt.gis.geoclient.parser.ParseContext;
import gov.nyc.doitt.gis.geoclient.parser.token.Chunk;
import gov.nyc.doitt.gis.geoclient.parser.util.Assert;

/**
 * Result of applying a regular expression to the current chunk of a {@link ParseContext}.
 *
 * @author mlipper
 */
public class Match {

    private final ParseContext parseContext;
    private final MatchType matchType;
    private final Matcher matcher;
    private final List<RegexTokenGroup> matchGroups;

    /**
     * Creates a match.
     *
     * @param parseContext the context being parsed
     * @param matchType    how the pattern matches the current chunk
     * @param matcher      the matcher holding the match result
     * @param matchGroups  the capture groups to convert to tokens
     */
    public Match(ParseContext parseContext, MatchType matchType, Matcher matcher, List<RegexTokenGroup> matchGroups) {
        super();
        Assert.notNull(parseContext, "ParseContext argument cannot be null.");
        this.parseContext = parseContext;
        Assert.notNull(matchType, "MatchType argument cannot be null.");
        this.matchType = matchType;
        Assert.notNull(matcher, "MatchResult argument cannot be null.");
        this.matcher = matcher;
        Assert.notEmpty(matchGroups, "List<RegexTokenGroup> argument cannot be empty or null.");
        this.matchGroups = matchGroups;
    }

    /**
     * Returns {@code true} if the pattern matches the entire current chunk.
     *
     * @return {@code true} if the entire chunk matches, otherwise {@code false}
     */
    public boolean matches() {
        return this.matcher.matches();
    }

    /**
     * Returns how the pattern matches the current chunk.
     *
     * @return the match type
     */
    public MatchType getMatchType() {
        return matchType;
    }

    /**
     * Returns the current chunk of the parse context.
     *
     * @return the chunk currently being parsed
     */
    public Chunk currentChunk() {
        return this.parseContext.getCurrent();
    }

    /**
     * Returns the result of the match.
     *
     * @return the match result
     */
    public MatchResult matchResult() {
        return this.matcher;
    }

    /**
     * Returns the capture groups to convert to tokens.
     *
     * @return the token groups
     */
    public List<RegexTokenGroup> matchGroups() {
        return this.matchGroups;
    }

    /**
     * Returns the context being parsed.
     *
     * @return the parse context
     */
    public ParseContext parseContext() {
        return this.parseContext;
    }

    /**
     * Returns the start index of the left-most matching capture group, or the
     * length of the matched text if no group matched.
     *
     * @return the left-most group start index, or the matched text length if no group matched
     */
    public int firstMatchingGroupStart() {
        int leftMostGroupStart = matcher.group().length();
        for (RegexTokenGroup matchGroup : matchGroups) {
            int start = matcher.start(matchGroup.getGroup());
            if (start != -1) {
                leftMostGroupStart = start < leftMostGroupStart ? start : leftMostGroupStart;
            }
        }
        return leftMostGroupStart;
    }

}
