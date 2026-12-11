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

import java.util.List;

/**
 * {@link LocationTokenizer} that applies an ordered list of {@link Parser}s to
 * a single-field input until one of them fully parses it.
 *
 * @author mlipper
 */
public class SingleFieldSearchParser implements LocationTokenizer {
    private List<Parser> parsers;

    /**
     * Creates a parser that tries the given parsers in order.
     *
     * @param parsers the parsers to apply, in order of precedence
     */
    public SingleFieldSearchParser(List<Parser> parsers) {
        super();
        this.parsers = parsers;
    }

    @Override
    public LocationTokens parse(Input input) {
        ParseContext parseContext = new ParseContext(input);
        for (Parser parser : this.parsers) {
            parser.parse(parseContext);
            if (parseContext.isParsed()) {
                break;
            }
        }

        return new LocationTokens(input, parseContext.getChunks());
    }
}
