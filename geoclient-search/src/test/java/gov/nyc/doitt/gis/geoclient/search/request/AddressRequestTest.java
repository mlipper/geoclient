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
package gov.nyc.doitt.gis.geoclient.search.request;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import gov.nyc.doitt.gis.geoclient.parser.token.TokenType;
import gov.nyc.doitt.gis.geoclient.search.InputValue;

public class AddressRequestTest {

    @Test
    public void testSummarize() {
        AddressRequest request = new AddressRequest();
        assertThat(request.summarize()).isEqualTo("address [houseNumber=null, street=null, borough=null, zip=null]");
        request.setBasicHouseNumberInputValue(new InputValue(TokenType.HOUSE_NUMBER, "123"));
        request.setHouseNumberSuffixInputValue(new InputValue(TokenType.HOUSE_NUMBER_SUFFIX, "A"));
        request.setStreetInputValue(new InputValue(TokenType.STREET_NAME, "main st"));
        request.setBoroughInputValue(new InputValue(TokenType.BOROUGH_NAME, "manhattan"));
        request.setZipInputValue(new InputValue(TokenType.ZIP, "10001"));
        assertThat(request.summarize()).isEqualTo(
            "address [houseNumber=123A, street=main st, borough=manhattan, zip=10001]");
    }

    @Test
    public void testCopyConstructor() {
        AddressRequest request = new AddressRequest();
        request.setLevel(2);
        request.setBasicHouseNumberInputValue(new InputValue(TokenType.HOUSE_NUMBER, "123"));
        request.setStreetInputValue(new InputValue(TokenType.STREET_NAME, "main st"));
        AddressRequest copy = new AddressRequest(request);
        assertThat(copy.summarize()).isEqualTo(request.summarize());
    }

}
