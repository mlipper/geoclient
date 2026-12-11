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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SearchResultTest {
    private Fixtures fix;
    private SearchResult result;

    @BeforeEach
    public void setUp() {
        this.fix = new Fixtures();
        this.result = fix.searchResult;
    }

    @Test
    public void testIdAndInputString() {
        assertThat(result.getId()).isEqualTo("1-junit-test");
        assertThat(result.getInputString()).isEqualTo("59 Maiden Lane, Manhattan");
        assertThat(result.getSearchPolicy()).isSameAs(fix.searchPolicy);
        assertThat(result.getLocationTokens()).isSameAs(fix.locationTokens);
    }

    @Test
    public void testAdd_tracksHighestLevel() {
        assertThat(result.getCurrentLevel()).isZero();
        result.add(new Search(fix.requestLevelOne, fix.responseReject));
        assertThat(result.getCurrentLevel()).isEqualTo(fix.requestLevelOne.getLevel());
        result.add(new Search(fix.requestLevelZero, fix.responseReject));
        assertThat(result.getCurrentLevel()).isEqualTo(fix.requestLevelOne.getLevel());
        assertThat(result.getSearches()).hasSize(2);
    }

    @Test
    public void testSuccessfulAndRejectedSearches() {
        Search success = new Search(fix.requestLevelZero, fix.responseSuccess);
        Search rejected = new Search(fix.requestLevelOne, fix.responseReject);
        result.add(success);
        result.add(rejected);
        assertThat(result.getSuccessfulSearches()).containsExactly(success);
        assertThat(result.getRejectedSearches()).containsExactly(rejected);
        assertThat(result.successCount()).isEqualTo(1);
    }

    @Test
    public void testSuccessfulSearchesEqualOrLessThan() {
        Search levelZero = new Search(fix.requestLevelZero, fix.responseSuccess);
        Search levelOne = new Search(fix.requestLevelOne, fix.responseSuccess);
        result.add(levelZero);
        result.add(levelOne);
        assertThat(result.successfulSearchesEqualOrLessThan(0)).containsExactly(levelZero);
        assertThat(result.successfulSearchesEqualOrLessThan(1)).containsExactly(levelZero, levelOne);
    }

    @Test
    public void testExactMatch() {
        assertThat(result.isExactMatch()).isFalse();
        assertThat(result.getExactMatch()).isNull();
        result.add(new Search(fix.requestLevelZero, fix.responseReject));
        assertThat(result.isExactMatch()).isFalse();
        Search success = new Search(fix.requestLevelZero, fix.responseSuccess);
        result.add(success);
        assertThat(result.isExactMatch()).isTrue();
        assertThat(result.getExactMatch()).isSameAs(success);
    }

}
