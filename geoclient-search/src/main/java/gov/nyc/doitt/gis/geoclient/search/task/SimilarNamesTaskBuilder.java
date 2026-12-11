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
package gov.nyc.doitt.gis.geoclient.search.task;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import gov.nyc.doitt.gis.geoclient.api.invoker.GeosupportInvoker;
import gov.nyc.doitt.gis.geoclient.parser.token.TokenType;
import gov.nyc.doitt.gis.geoclient.search.CountyResolver;
import gov.nyc.doitt.gis.geoclient.search.InputValue;
import gov.nyc.doitt.gis.geoclient.search.Search;
import gov.nyc.doitt.gis.geoclient.search.SearchResult;
import gov.nyc.doitt.gis.geoclient.search.policy.SearchPolicy;
import gov.nyc.doitt.gis.geoclient.search.request.AddressRequest;
import gov.nyc.doitt.gis.geoclient.search.request.BlockfaceRequest;
import gov.nyc.doitt.gis.geoclient.search.request.IntersectionRequest;
import gov.nyc.doitt.gis.geoclient.search.request.PlaceRequest;
import gov.nyc.doitt.gis.geoclient.search.request.Request;
import gov.nyc.doitt.gis.geoclient.search.spi.ResponseStatusReader;

/**
 * Builds subsearch tasks that retry earlier requests using street names that
 * Geosupport reported as similar to the one that was not found.
 *
 * @author mlipper
 */
public class SimilarNamesTaskBuilder extends TaskBuilderSupport {
    /** Logger for this builder and its subclasses. */
    protected static final Logger LOGGER = LoggerFactory.getLogger(SimilarNamesTaskBuilder.class);

    /**
     * Creates a builder.
     *
     * @param countyResolver resolves the county (borough) for location tokens
     * @param geosupport the invoker used to call Geosupport
     * @param statusReader reads the status from Geosupport results
     */
    public SimilarNamesTaskBuilder(CountyResolver countyResolver, GeosupportInvoker geosupport,
            ResponseStatusReader statusReader) {
        super(countyResolver, geosupport, statusReader);
    }

    /**
     * Builds similar-name tasks for every previous search eligible for a
     * subsearch.
     *
     * @param searchResult the result from which to spawn subsearches
     * @return the subsearch tasks, possibly empty
     */
    public List<SearchTask> getSearchTasks(SearchResult searchResult) {
        List<SearchTask> searchTasks = new ArrayList<>();
        List<Search> previousSearches = searchResult.inputForSubSearches();
        for (Search search : previousSearches) {
            searchTasks.addAll(buildSearchTasks(searchResult.getSearchPolicy(), search));
        }
        return searchTasks;
    }

    /**
     * Builds a task for each similar name of the given search that the policy
     * accepts, according to the type of its request.
     *
     * @param searchPolicy the policy deciding whether a name is similar enough
     * @param search the previous search whose similar names are used
     * @return the subsearch tasks, possibly empty
     */
    protected List<SearchTask> buildSearchTasks(SearchPolicy searchPolicy, Search search) {
        List<SearchTask> searchTasks = new ArrayList<>();
        for (String similarName : search.getSimilarNames()) {

            SearchTask task = null;
            Request req = search.getRequest();
            if (AddressRequest.class.equals(req.getClass())) {
                task = buildSearchTask(searchPolicy, (AddressRequest) req, similarName);
            }
            else if (BlockfaceRequest.class.equals(req.getClass())) {
                task = buildSearchTask(searchPolicy, search, (BlockfaceRequest) req, similarName);
            }
            else if (IntersectionRequest.class.equals(req.getClass())) {
                task = buildSearchTask(searchPolicy, search, (IntersectionRequest) req, similarName);
            }
            else if (PlaceRequest.class.equals(req.getClass())) {
                task = buildSearchTask(searchPolicy, (PlaceRequest) req, similarName);
            }

            if (task != null) {
                searchTasks.add(task);
            }
        }
        return searchTasks;
    }

    /**
     * Builds an address task that substitutes the similar name for the street.
     *
     * @param searchPolicy the policy deciding whether the name is similar enough
     * @param request the original address request
     * @param similarName the candidate street name
     * @return the task, or {@code null} if the policy rejects the name
     */
    protected SearchTask buildSearchTask(SearchPolicy searchPolicy, AddressRequest request, String similarName) {
        if (searchPolicy.isSimilarName(request.getStreet(), similarName)) {
            AddressRequest newRequest = new AddressRequest(request);
            newRequest.incrementLevel();
            newRequest.setStreetInputValue(new InputValue(TokenType.STREET_NAME, similarName));
            LOGGER.debug("Created {} from {}.", newRequest, request);
            return new AddressSearchTask(newRequest, geosupport, statusReader);
        }
        return null;
    }

    /**
     * Builds a blockface task that substitutes the similar name for whichever
     * street the Geosupport message applies to.
     *
     * @param searchPolicy the policy deciding whether the name is similar enough
     * @param search the previous search whose response message is checked
     * @param request the original blockface request
     * @param similarName the candidate street name
     * @return the task, or {@code null} if no street qualifies
     */
    protected SearchTask buildSearchTask(SearchPolicy searchPolicy, Search search, BlockfaceRequest request,
            String similarName) {
        String onStreet = request.getOnStreet();
        BlockfaceRequest newRequest = new BlockfaceRequest(request);
        newRequest.incrementLevel();
        if (search.responseMessageAppliesTo(onStreet) && searchPolicy.isSimilarName(onStreet, similarName)) {
            newRequest.setOnStreetInputValue(new InputValue(TokenType.ON_STREET, similarName));
            return new BlockfaceSearchTask(newRequest, geosupport, statusReader);
        }
        String crossStreetOne = request.getCrossStreetOne();
        if (search.responseMessageAppliesTo(crossStreetOne)
                && searchPolicy.isSimilarName(crossStreetOne, similarName)) {
            newRequest.setCrossStreetOneInputValue(new InputValue(TokenType.CROSS_STREET_ONE, similarName));
            return new BlockfaceSearchTask(newRequest, geosupport, statusReader);
        }
        String crossStreetTwo = request.getCrossStreetTwo();
        if (search.responseMessageAppliesTo(crossStreetTwo)
                && searchPolicy.isSimilarName(crossStreetTwo, similarName)) {
            newRequest.setCrossStreetTwoInputValue(new InputValue(TokenType.CROSS_STREET_TWO, similarName));
            return new BlockfaceSearchTask(newRequest, geosupport, statusReader);
        }
        return null;
    }

    /**
     * Builds an intersection task that substitutes the similar name for
     * whichever cross street the Geosupport message applies to.
     *
     * @param searchPolicy the policy deciding whether the name is similar enough
     * @param search the previous search whose response message is checked
     * @param request the original intersection request
     * @param similarName the candidate street name
     * @return the task, or {@code null} if no cross street qualifies
     */
    protected SearchTask buildSearchTask(SearchPolicy searchPolicy, Search search, IntersectionRequest request,
            String similarName) {
        IntersectionRequest newRequest = new IntersectionRequest(request);
        newRequest.incrementLevel();
        String crossStreetOne = request.getCrossStreetOne();
        if (search.responseMessageAppliesTo(crossStreetOne)
                && searchPolicy.isSimilarName(crossStreetOne, similarName)) {
            newRequest.setCrossStreetOneInputValue(new InputValue(TokenType.CROSS_STREET_ONE, similarName));
            return new IntersectionSearchTask(newRequest, geosupport, statusReader);
        }
        String crossStreetTwo = request.getCrossStreetTwo();
        if (search.responseMessageAppliesTo(crossStreetTwo)
                && searchPolicy.isSimilarName(crossStreetTwo, similarName)) {
            newRequest.setCrossStreetTwoInputValue(new InputValue(TokenType.CROSS_STREET_TWO, similarName));
            return new IntersectionSearchTask(newRequest, geosupport, statusReader);
        }
        return null;
    }

    /**
     * Builds a place task that substitutes the similar name for the street.
     *
     * @param searchPolicy the policy deciding whether the name is similar enough
     * @param request the original place request
     * @param similarName the candidate street name
     * @return the task, or {@code null} if the policy rejects the name
     */
    protected SearchTask buildSearchTask(SearchPolicy searchPolicy, PlaceRequest request, String similarName) {
        if (searchPolicy.isSimilarName(request.getStreet(), similarName)) {
            PlaceRequest newRequest = new PlaceRequest(request);
            newRequest.incrementLevel();
            newRequest.setStreetInputValue(new InputValue(TokenType.STREET_NAME, similarName));
            LOGGER.debug("Created {} from {}.", newRequest, request);
            return new PlaceSearchTask(newRequest, geosupport, statusReader);
        }
        return null;
    }
}
