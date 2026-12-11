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

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import gov.nyc.doitt.gis.geoclient.api.invoker.GeosupportInvoker;
import gov.nyc.doitt.gis.geoclient.function.Function;
import gov.nyc.doitt.gis.geoclient.search.request.AddressRequest;
import gov.nyc.doitt.gis.geoclient.search.request.Request;
import gov.nyc.doitt.gis.geoclient.search.spi.ResponseStatusReader;

/**
 * Search task that geocodes an {@link AddressRequest} using Geosupport
 * Function 1B.
 *
 * @author mlipper
 */
public class AddressSearchTask extends SearchTask {
    private static final Logger LOGGER = LoggerFactory.getLogger(AddressSearchTask.class);

    /**
     * Creates a task for the given address request.
     *
     * @param request the {@link AddressRequest} to submit to Geosupport
     * @param geosupport the invoker used to call Geosupport
     * @param statusReader reads the status from the Geosupport result
     */
    public AddressSearchTask(Request request, GeosupportInvoker geosupport, ResponseStatusReader statusReader) {
        super(request, geosupport, statusReader);
    }

    @Override
    protected Map<String, Object> doCall() {
        AddressRequest addressRequest = (AddressRequest) this.request;
        LOGGER.debug("Calling {} with {}.", Function.F1B, addressRequest);
        return this.geosupport.callFunction1B(addressRequest.getHouseNumber(), addressRequest.getStreet(),
            addressRequest.getBorough(), addressRequest.getZip());
    }

}
