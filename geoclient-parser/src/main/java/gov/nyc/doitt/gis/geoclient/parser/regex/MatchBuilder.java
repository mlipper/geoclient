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

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import gov.nyc.doitt.gis.geoclient.parser.ParseContext;
import gov.nyc.doitt.gis.geoclient.parser.token.TokenType;

/**
 * Fluent builder for {@link Match} instances.
 *
 * @author mlipper
 */
public class MatchBuilder {
    private ParseContext parseContext;
    private MatchType matchType;
    private Matcher matcher;
    private List<RegexTokenGroup> matchGroups = new ArrayList<>();

    /**
     * Creates the {@link Match} from the values added so far.
     *
     * @return the new match
     */
    public Match build() {
        return new Match(parseContext, matchType, matcher, matchGroups);
    }

    /**
     * Sets the parse context.
     *
     * @param parseContext the context being parsed
     * @return this builder
     */
    public MatchBuilder add(ParseContext parseContext) {
        this.parseContext = parseContext;
        return this;
    }

    /**
     * Sets the match type.
     *
     * @param matchType how the pattern matches the current chunk
     * @return this builder
     */
    public MatchBuilder add(MatchType matchType) {
        this.matchType = matchType;
        return this;
    }

    /**
     * Sets the matcher holding the match result.
     *
     * @param matcher the matcher applied to the current chunk
     * @return this builder
     */
    public MatchBuilder add(Matcher matcher) {
        this.matcher = matcher;
        return this;
    }

    /**
     * Adds a capture group of the pattern that produces a token of the given type.
     *
     * @param pattern   the pattern containing the capture group
     * @param group     the capture group number
     * @param tokenType the type of token the group produces
     * @return this builder
     */
    public MatchBuilder add(Pattern pattern, int group, TokenType tokenType) {
        this.matchGroups.add(new RegexTokenGroup(pattern, group, tokenType));
        return this;
    }
}
