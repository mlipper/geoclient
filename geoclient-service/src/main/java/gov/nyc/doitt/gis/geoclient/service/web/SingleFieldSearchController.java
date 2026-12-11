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
package gov.nyc.doitt.gis.geoclient.service.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.ConversionService;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import gov.nyc.doitt.gis.geoclient.search.SearchResult;
import gov.nyc.doitt.gis.geoclient.search.SingleFieldSearchHandler;
import gov.nyc.doitt.gis.geoclient.search.response.ParamsAndResult;
import gov.nyc.doitt.gis.geoclient.search.response.SearchParameters;
import gov.nyc.doitt.gis.geoclient.search.response.SearchResponse;

/**
 * Handles RESTful single-field search requests, where the location is provided
 * as a single free-form input string.
 *
 * @author mlipper
 */
@CrossOrigin
@RestController
public class SingleFieldSearchController {

    /** Request URI of the single-field search endpoint. */
    public static final String SEARCH_URI = "/search";

    @Autowired
    private SingleFieldSearchHandler singleFieldSearchHandler;

    @Autowired
    private ConversionService conversionService;

    /**
     * Performs a single-field search and returns a summary of the results.
     *
     * @param params the search input and options
     * @return the summarized search response
     */
    @RequestMapping(value = "/search", method = RequestMethod.GET)
    public @ResponseBody SearchResponse search(SearchParameters params) {
        params.validate();
        ParamsAndResult paramsAndResult = new ParamsAndResult(params,
            this.singleFieldSearchHandler.findLocation(params.buildSearchPolicy(), params.getInput()));
        SearchResponse searchResponse = this.conversionService.convert(paramsAndResult, SearchResponse.class);
        return searchResponse;
    }

    /**
     * Performs a single-field search and returns the raw, unconverted search
     * result for debugging purposes.
     *
     * @param params the search input and options
     * @return the complete search result
     */
    @RequestMapping(value = "/search/debug", method = RequestMethod.GET)
    public @ResponseBody SearchResult searchDebug(SearchParameters params) {
        return this.singleFieldSearchHandler.findLocation(params.buildSearchPolicy(), params.getInput());
    }

}
