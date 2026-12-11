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

import gov.nyc.doitt.gis.geoclient.api.invoker.GeosupportInvoker;
import gov.nyc.doitt.gis.geoclient.search.CountyResolver;
import gov.nyc.doitt.gis.geoclient.search.spi.ResponseStatusReader;

/**
 * Base class for search task builders, holding the collaborators needed to
 * create {@link SearchTask}s.
 *
 * @author mlipper
 */
public class TaskBuilderSupport {

    /** Resolves the county (borough) for location tokens. */
    protected final CountyResolver countyResolver;
    /** The invoker handed to each task for calling Geosupport. */
    protected final GeosupportInvoker geosupport;
    /** The reader handed to each task for reading Geosupport result status. */
    protected final ResponseStatusReader statusReader;

    /**
     * Creates a builder support instance.
     *
     * @param countyResolver resolves the county (borough) for location tokens
     * @param geosupport the invoker used to call Geosupport
     * @param statusReader reads the status from Geosupport results
     */
    public TaskBuilderSupport(CountyResolver countyResolver, GeosupportInvoker geosupport,
            ResponseStatusReader statusReader) {
        super();
        this.countyResolver = countyResolver;
        this.geosupport = geosupport;
        this.statusReader = statusReader;
    }

}
