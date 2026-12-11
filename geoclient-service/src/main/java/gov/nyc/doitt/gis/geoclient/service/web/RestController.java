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

import java.util.HashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import gov.nyc.doitt.gis.geoclient.api.GeosupportResponse;
import gov.nyc.doitt.gis.geoclient.api.invoker.GeosupportService;
import gov.nyc.doitt.gis.geoclient.api.version.ServiceType;
import gov.nyc.doitt.gis.geoclient.api.version.Version;

/**
 * Handles RESTful requests for Geosupport data.
 *
 * @author mlipper
 */
@CrossOrigin
@org.springframework.web.bind.annotation.RestController
public class RestController {

    /** Request URI of the address endpoint. */
    public static final String ADDRESS_URI = "/address";

    /** Request URI of the address point endpoint. */
    public static final String ADDRESSPOINT_URI = "/addresspoint";

    /** Request URI of the borough, block and lot (BBL) endpoint. */
    public static final String BBL_URI = "/bbl";

    /** Request URI of the building identification number (BIN) endpoint. */
    public static final String BIN_URI = "/bin";

    /** Request URI of the blockface endpoint. */
    public static final String BLOCKFACE_URI = "/blockface";

    /** Request URI of the generic Geosupport function endpoint. */
    public static final String GEOSUPPORT_URI = "/geosupport";

    /** Request URI of the intersection endpoint. */
    public static final String INTERSECTION_URI = "/intersection";

    /** Request URI of the street name normalization endpoint. */
    public static final String NORMALIZE_URI = "/normalize";

    /** Request URI of the place (point of interest) endpoint. */
    public static final String PLACE_URI = "/place";

    /** Request URI of the street code endpoint. */
    public static final String STREETCODE_URI = "/streetcode";

    /** Request URI of the 5-digit street code (B5SC) endpoint. */
    public static final String STREETCODE_B5SC_URI = "/streetcode/b5sc";

    /** Request URI of the version endpoint. */
    public static final String VERSION_URI = "/version";

    /** Name of the response element wrapping address results. */
    public static final String ADDRESS_OBJ = ServiceType.ADDRESS.elementName();

    /** Name of the response element wrapping address point results. */
    public static final String ADDRESSPOINT_OBJ = ServiceType.ADDRESSPOINT.elementName();

    /** Name of the response element wrapping BBL results. */
    public static final String BBL_OBJ = ServiceType.BBL.elementName();

    /** Name of the response element wrapping BIN results. */
    public static final String BIN_OBJ = ServiceType.BIN.elementName();

    /** Name of the response element wrapping blockface results. */
    public static final String BLOCKFACE_OBJ = ServiceType.BLOCKFACE.elementName();

    /** Name of the response element wrapping intersection results. */
    public static final String INTERSECTION_OBJ = ServiceType.INTERSECTION.elementName();

    /** Name of the response element wrapping name normalization results. */
    public static final String NORMALIZE_OBJ = ServiceType.NORMALIZE.elementName();

    /** Name of the response element wrapping place results. */
    public static final String PLACE_OBJ = ServiceType.PLACE.elementName();

    /** Name of the response element wrapping street code results. */
    public static final String STREETCODE_OBJ = ServiceType.STREETCODE.elementName();

    /** Name of the response element wrapping 5-digit street code results. */
    public static final String STREETCODE_B5SC_OBJ = ServiceType.STREETCODE_B5SC.elementName();

    private static final Logger logger = LoggerFactory.getLogger(RestController.class);

    @Autowired
    private GeosupportService geosupportService;

    /**
     * Geocodes an address using Geosupport function 1B.
     *
     * @param houseNumber the house number, optional
     * @param street the street name
     * @param borough the borough, required if zip is not provided
     * @param zip the zip code, required if borough is not provided
     * @param f the requested response format, optional
     * @return the geocoding response
     * @throws MissingBoroughAndZipRequestParameters if neither borough nor zip is provided
     * @throws Exception if the Geosupport call fails
     */
    @RequestMapping(value = ADDRESS_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse address(@RequestParam(required = false) String houseNumber,
            @RequestParam String street, @RequestParam(required = false) String borough,
            @RequestParam(required = false) String zip, @RequestParam(required = false) String f) throws Exception {
        logger.debug("address[houseNumber='{}', street='{}', borough='{}', zip='{}']", houseNumber, street, borough,
            zip);
        String format = ".NONE";
        if (f != null && !f.isEmpty()) {
            format = "." + f.toUpperCase();
        }
        logger.warn("address[{} {} {} {}]{}", houseNumber, street, borough, zip, format);
        if (borough == null && zip == null) {
            throw new MissingBoroughAndZipRequestParameters();
        }
        Map<String, Object> addressMap = new HashMap<String, Object>();
        addressMap.put(ADDRESS_OBJ, this.geosupportService.callFunction1B(houseNumber, street, borough, zip));
        return new GeosupportResponse(addressMap);
    }

    /**
     * Retrieves the address point for an address using Geosupport function AP.
     *
     * @param houseNumber the house number, optional
     * @param street the street name
     * @param borough the borough, required if zip is not provided
     * @param zip the zip code, required if borough is not provided
     * @return the address point response
     * @throws MissingBoroughAndZipRequestParameters if neither borough nor zip is provided
     * @throws Exception if the Geosupport call fails
     */
    @RequestMapping(value = ADDRESSPOINT_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse addresspoint(@RequestParam(required = false) String houseNumber,
            @RequestParam String street, @RequestParam(required = false) String borough,
            @RequestParam(required = false) String zip) throws Exception {
        logger.debug("addresspoint[houseNumber='{}', street='{}', borough='{}', zip='{}']", houseNumber, street,
            borough, zip);
        if (borough == null && zip == null) {
            throw new MissingBoroughAndZipRequestParameters();
        }
        Map<String, Object> addressPointMap = new HashMap<String, Object>();
        addressPointMap.put(ADDRESSPOINT_OBJ, this.geosupportService.callFunctionAP(houseNumber, street, borough, zip));
        return new GeosupportResponse(addressPointMap);
    }

    /**
     * Geocodes a place name using Geosupport function 1B.
     *
     * @param name the place name
     * @param borough the borough, required if zip is not provided
     * @param zip the zip code, required if borough is not provided
     * @return the geocoding response
     * @throws MissingBoroughAndZipRequestParameters if neither borough nor zip is provided
     * @throws Exception if the Geosupport call fails
     */
    @RequestMapping(value = PLACE_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse place(@RequestParam String name,
            @RequestParam(required = false) String borough, @RequestParam(required = false) String zip)
            throws Exception {
        logger.debug("place[name='{}', borough='{}', zip='{}']", name, borough, zip);
        if (borough == null && zip == null) {
            throw new MissingBoroughAndZipRequestParameters();
        }
        Map<String, Object> placeMap = new HashMap<String, Object>();
        placeMap.put(PLACE_OBJ, this.geosupportService.callFunction1B(null, name, borough, zip));
        return new GeosupportResponse(placeMap);
    }

    /**
     * Geocodes the intersection of two streets using Geosupport function 2.
     *
     * @param crossStreetOne the first cross street
     * @param crossStreetTwo the second cross street
     * @param borough the borough of the first cross street
     * @param boroughCrossStreetTwo the borough of the second cross street, optional
     * @param compassDirection the compass direction used to select among multiple intersections, optional
     * @return the intersection response
     */
    @RequestMapping(value = INTERSECTION_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse intersection(@RequestParam String crossStreetOne,
            @RequestParam String crossStreetTwo, @RequestParam String borough,
            @RequestParam(required = false) String boroughCrossStreetTwo,
            @RequestParam(required = false) String compassDirection) {
        logger.debug(
            "intersection[crossStreetOne='{}', crossStreetTwo='{}', borough='{}', boroughCrossStreetTwo='{}', compassDirection='{}']",
            crossStreetOne, crossStreetTwo, borough, boroughCrossStreetTwo, compassDirection);
        Map<String, Object> intersectionMap = new HashMap<String, Object>();
        intersectionMap.put(INTERSECTION_OBJ, this.geosupportService.callFunction2(crossStreetOne, borough,
            crossStreetTwo, boroughCrossStreetTwo, compassDirection));
        return new GeosupportResponse(intersectionMap);
    }

    /**
     * Geocodes a blockface using Geosupport function 3.
     *
     * @param onStreet the street containing the blockface
     * @param crossStreetOne the first cross street bounding the blockface
     * @param crossStreetTwo the second cross street bounding the blockface
     * @param borough the borough of the on street
     * @param boroughCrossStreetOne the borough of the first cross street, optional
     * @param boroughCrossStreetTwo the borough of the second cross street, optional
     * @param compassDirection the compass direction used to select the side of the street, optional
     * @return the blockface response
     */
    @RequestMapping(value = BLOCKFACE_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse blockface(@RequestParam String onStreet,
            @RequestParam String crossStreetOne, @RequestParam String crossStreetTwo, @RequestParam String borough,
            @RequestParam(required = false) String boroughCrossStreetOne,
            @RequestParam(required = false) String boroughCrossStreetTwo,
            @RequestParam(required = false) String compassDirection) {
        logger.debug(
            "blockface[onStreet='{}',crossStreetOne='{}', crossStreetTwo='{}', borough='{}', boroughCrossStreetOne='{}', boroughCrossStreetTwo='{}', compassDirection='{}']",
            onStreet, crossStreetOne, crossStreetTwo, borough, boroughCrossStreetOne, boroughCrossStreetTwo,
            compassDirection);
        Map<String, Object> blockfaceMap = new HashMap<String, Object>();
        blockfaceMap.put(BLOCKFACE_OBJ, this.geosupportService.callFunction3(onStreet, borough, crossStreetOne,
            boroughCrossStreetOne, crossStreetTwo, boroughCrossStreetTwo, compassDirection));
        return new GeosupportResponse(blockfaceMap);
    }

    /**
     * Geocodes a tax lot by borough, block and lot using Geosupport function BL.
     *
     * @param borough the borough
     * @param block the tax block
     * @param lot the tax lot
     * @return the BBL response
     */
    @RequestMapping(value = BBL_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse bbl(@RequestParam String borough, @RequestParam String block,
            @RequestParam String lot) {
        logger.debug("bbl[borough='{}',block='{}', lot='{}']", borough, block, lot);
        Map<String, Object> bblMap = new HashMap<String, Object>();
        bblMap.put(BBL_OBJ, this.geosupportService.callFunctionBL(borough, block, lot));
        return new GeosupportResponse(bblMap);
    }

    /**
     * Geocodes a building by its identification number using Geosupport function BN.
     *
     * @param bin the building identification number
     * @return the BIN response
     */
    @RequestMapping(value = BIN_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse bin(@RequestParam String bin) {
        logger.debug("bin[bin='{}']", bin);
        Map<String, Object> binMap = new HashMap<String, Object>();
        binMap.put(BIN_OBJ, this.geosupportService.callFunctionBN(bin));
        return new GeosupportResponse(binMap);
    }

    /**
     * Normalizes a street name using Geosupport function N.
     *
     * @param name the street name to normalize
     * @param length the maximum length of the normalized name
     * @param format the normalization format, {@code S} for sort format or {@code C} for compact format
     * @return the normalization response
     */
    @RequestMapping(value = NORMALIZE_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse normalize(@RequestParam String name,
            @RequestParam(required = false, defaultValue = "32") Integer length,
            @RequestParam(required = false, defaultValue = "S") String format) {
        logger.debug("normalize[name='{}',length='{}',format='{}']", name, length, format);
        Map<String, Object> resultMap = new HashMap<String, Object>();
        resultMap.put(NORMALIZE_OBJ, this.geosupportService.callFunctionN(name, length, format));
        return new GeosupportResponse(resultMap);
    }

    /**
     * Retrieves street names for up to three street codes.
     *
     * @param streetCode the first street code
     * @param streetCodeTwo the second street code, optional
     * @param streetCodeThree the third street code, optional
     * @param length the maximum length of the returned names
     * @param format the name format, {@code S} for sort format or {@code C} for compact format
     * @return the street name response
     */
    @RequestMapping(value = STREETCODE_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse streetcode(@RequestParam String streetCode,
            @RequestParam(required = false) String streetCodeTwo,
            @RequestParam(required = false) String streetCodeThree,
            @RequestParam(required = false, defaultValue = "32") Integer length,
            @RequestParam(required = false, defaultValue = "S") String format) {
        logger.debug("street[streetCode='{}',streetCodeTwo='{}',streetCodeThree='{}',length='{}',format='{}']",
            streetCode, streetCodeTwo, streetCodeThree, length, format);
        Map<String, Object> resultMap = new HashMap<String, Object>();
        resultMap.put(STREETCODE_OBJ,
            this.geosupportService.callStreetNameFunction(streetCode, streetCodeTwo, streetCodeThree, length, format));
        return new GeosupportResponse(resultMap);
    }

    /**
     * Retrieves street names for up to three 5-digit street codes using
     * Geosupport function D.
     *
     * @param streetCode the first 5-digit street code
     * @param streetCodeTwo the second 5-digit street code, optional
     * @param streetCodeThree the third 5-digit street code, optional
     * @param length the maximum length of the returned names
     * @param format the name format, {@code S} for sort format or {@code C} for compact format
     * @return the street name response
     */
    @RequestMapping(value = STREETCODE_B5SC_URI, method = RequestMethod.GET, produces = {
            MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse streetcodeB5sc(@RequestParam String streetCode,
            @RequestParam(required = false) String streetCodeTwo,
            @RequestParam(required = false) String streetCodeThree,
            @RequestParam(required = false, defaultValue = "32") Integer length,
            @RequestParam(required = false, defaultValue = "S") String format) {
        logger.debug("street[streetCode='{}',streetCodeTwo='{}',streetCodeThree='{}',length='{}',format='{}']",
            streetCode, streetCodeTwo, streetCodeThree, length, format);
        Map<String, Object> resultMap = new HashMap<String, Object>();
        resultMap.put(STREETCODE_B5SC_OBJ,
            this.geosupportService.callFunctionD(streetCode, streetCodeTwo, streetCodeThree, length, format));
        return new GeosupportResponse(resultMap);
    }

    /**
     * Calls a Geosupport function using the request parameters as its input.
     *
     * @param params the request parameters, including the function to call
     * @return the Geosupport response
     */
    @RequestMapping(value = GEOSUPPORT_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody GeosupportResponse geosupport(@RequestParam Map<String, Object> params) {
        logger.debug("geosupport[{}]", params);
        return new GeosupportResponse(this.geosupportService.callGeosupport(params));
    }

    /**
     * Returns version information; the action path variable is ignored.
     *
     * @param action the requested meta action, unused
     * @return the version information
     */
    @RequestMapping(value = "/meta/{action}", method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody Version meta(@PathVariable String action) {
        return this.geosupportService.version();
    }

    /**
     * Returns Geoclient and Geosupport version information.
     *
     * @param f the requested response format, optional
     * @return the version information
     */
    @RequestMapping(value = VERSION_URI, method = RequestMethod.GET, produces = { MediaType.APPLICATION_JSON_VALUE,
            MediaType.APPLICATION_XML_VALUE })
    public @ResponseBody Version version(@RequestParam(required = false) String f) {
        return this.geosupportService.version();
    }

    /**
     * Sets the service used to call Geosupport.
     *
     * @param geosupportService the Geosupport service
     */
    public void setGeosupportService(GeosupportService geosupportService) {
        this.geosupportService = geosupportService;
    }
}
