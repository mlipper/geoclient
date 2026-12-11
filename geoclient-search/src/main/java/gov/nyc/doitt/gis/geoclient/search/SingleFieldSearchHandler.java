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

import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.slf4j.Logger;

import gov.nyc.doitt.gis.geoclient.parser.Input;
import gov.nyc.doitt.gis.geoclient.parser.LocationTokenizer;
import gov.nyc.doitt.gis.geoclient.parser.LocationTokens;
import gov.nyc.doitt.gis.geoclient.search.policy.SearchPolicy;
import gov.nyc.doitt.gis.geoclient.search.task.SearchTask;
import gov.nyc.doitt.gis.geoclient.search.task.SearchTaskFactory;

/**
 * Runs a single-field search: parses the input string into location tokens,
 * executes the initial searches and then sub-searches until an exact match is
 * found or no more sub-searches remain. Closing the handler shuts down its
 * thread pool.
 *
 * @author mlipper
 */
public class SingleFieldSearchHandler implements AutoCloseable {
    private static final Logger LOGGER = org.slf4j.LoggerFactory.getLogger(SingleFieldSearchHandler.class);
    private final SearchId searchId;
    private final LocationTokenizer locationTokenizer;
    private final SearchTaskFactory searchTaskFactory;
    private final ExecutorService executorService = Executors.newFixedThreadPool(4);

    /**
     * Creates a handler.
     *
     * @param searchId
     *            generator of identifiers for each input
     * @param locationTokenizer
     *            parser for the input string
     * @param searchTaskFactory
     *            factory for the initial and sub-search tasks
     */
    public SingleFieldSearchHandler(SearchId searchId, LocationTokenizer locationTokenizer,
            SearchTaskFactory searchTaskFactory) {
        super();
        this.searchId = searchId;
        this.locationTokenizer = locationTokenizer;
        this.searchTaskFactory = searchTaskFactory;
    }

    /**
     * Finds a location using a default {@link SearchPolicy}.
     *
     * @param inputString
     *            the free-form location text
     * @return the result of all searches performed
     */
    public SearchResult findLocation(String inputString) {
        return findLocation(new SearchPolicy(), inputString);
    }

    /**
     * Finds a location by running the initial searches and, unless one is an
     * exact match, further sub-searches.
     *
     * @param searchPolicy
     *            the policy governing exact matches and sub-searches
     * @param inputString
     *            the free-form location text
     * @return the result of all searches performed
     */
    public SearchResult findLocation(SearchPolicy searchPolicy, String inputString) {
        Input input = new Input(searchId.next(), inputString);
        LOGGER.info("Searching for {}", input);
        LocationTokens locationTokens = locationTokenizer.parse(input);
        // Initial search
        SearchResult searchResult = doInitialSearch(searchPolicy, locationTokens);
        if (searchResult.isExactMatch()) {
            // We're done
            log(searchResult);
            return searchResult;
        }
        // Sub-searches
        doSubSearches(searchResult);
        log(searchResult);
        return searchResult;
    }

    /**
     * Builds and executes the initial search tasks.
     *
     * @param searchPolicy
     *            the policy governing the search
     * @param locationTokens
     *            the tokens parsed from the input
     * @return a result containing the initial searches
     */
    protected SearchResult doInitialSearch(SearchPolicy searchPolicy, LocationTokens locationTokens) {
        List<SearchTask> searchTasks = this.searchTaskFactory.buildInitialSearchTasks(searchPolicy, locationTokens);
        SearchResult searchResult = new SearchResult(searchPolicy, locationTokens);
        doSearches(searchResult, searchTasks);
        return searchResult;
    }

    /**
     * Repeatedly executes sub-search tasks until an exact match is found or the
     * factory has no more tasks to build.
     *
     * @param searchResult
     *            the result to add the sub-searches to
     */
    protected void doSubSearches(SearchResult searchResult) {
        List<SearchTask> subSearches = this.searchTaskFactory.buildSubsearchTasks(searchResult);
        while (!subSearches.isEmpty() && !searchResult.isExactMatch()) {
            doSearches(searchResult, subSearches);
            subSearches = this.searchTaskFactory.buildSubsearchTasks(searchResult);
        }
    }

    /**
     * Executes each task in turn and adds the resulting search to the result.
     *
     * @param searchResult
     *            the result to add searches to
     * @param searchTasks
     *            the tasks to execute
     */
    protected void doSearches(SearchResult searchResult, List<SearchTask> searchTasks) {
        for (SearchTask searchTask : searchTasks) {
            Search search = doSearch(searchTask);
            LOGGER.debug("Search {}", search);
            searchResult.add(search);
        }
    }

    /**
     * Submits the task to the thread pool and waits for its search.
     *
     * @param searchTask
     *            the task to execute
     * @return the completed search
     * @throws RuntimeException
     *             if the task fails or the wait is interrupted
     */
    protected Search doSearch(SearchTask searchTask) {
        Future<Search> future = this.executorService.submit(searchTask);
        try {
            return future.get();
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            future.cancel(true);
            throw new RuntimeException(e.getCause());
        }
        catch (ExecutionException executionException) {
            throw new RuntimeException(executionException.getCause());
        }
    }

    @Override
    public void close() {
        if (this.executorService != null) {
            this.executorService.shutdown();
        }
    }

    private void log(SearchResult searchResult) {
        LOGGER.info("Result for id: {} = {}", searchResult.getId(), searchResult);
    }
}
