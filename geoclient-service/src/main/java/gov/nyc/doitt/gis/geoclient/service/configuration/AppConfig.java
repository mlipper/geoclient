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
package gov.nyc.doitt.gis.geoclient.service.configuration;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;

import gov.nyc.doitt.gis.geoclient.api.invoker.DoubleFieldSetConverter;
import gov.nyc.doitt.gis.geoclient.api.invoker.FieldSetConverter;
import gov.nyc.doitt.gis.geoclient.api.invoker.GeosupportInvoker;
import gov.nyc.doitt.gis.geoclient.api.invoker.GeosupportService;
import gov.nyc.doitt.gis.geoclient.api.invoker.GeosupportServiceContext;
import gov.nyc.doitt.gis.geoclient.api.invoker.GeosupportServiceImpl;
import gov.nyc.doitt.gis.geoclient.api.mapper.GeosupportVersionMapper;
import gov.nyc.doitt.gis.geoclient.api.mapper.Mapper;
import gov.nyc.doitt.gis.geoclient.api.version.FieldSet;
import gov.nyc.doitt.gis.geoclient.api.version.GeosupportVersion;
import gov.nyc.doitt.gis.geoclient.api.version.Version;
import gov.nyc.doitt.gis.geoclient.config.GeosupportConfig;
import gov.nyc.doitt.gis.geoclient.function.Function;
import gov.nyc.doitt.gis.geoclient.jni.Geoclient;
import gov.nyc.doitt.gis.geoclient.jni.GeoclientJni;
import gov.nyc.doitt.gis.geoclient.parser.configuration.ParserConfig;
import gov.nyc.doitt.gis.geoclient.search.CountyResolver;
import gov.nyc.doitt.gis.geoclient.search.SearchId;
import gov.nyc.doitt.gis.geoclient.search.SingleFieldSearchHandler;
import gov.nyc.doitt.gis.geoclient.search.mapper.ResponseStatusMapper;
import gov.nyc.doitt.gis.geoclient.search.task.DefaultInitialSearchTaskBuilder;
import gov.nyc.doitt.gis.geoclient.search.task.DefaultSpawnedTaskBuilder;
import gov.nyc.doitt.gis.geoclient.search.task.InitialSearchTaskBuilder;
import gov.nyc.doitt.gis.geoclient.search.task.SearchTaskFactory;
import gov.nyc.doitt.gis.geoclient.search.task.SpawnedSearchTaskBuilder;

/**
 * Java-based configuration for the <code>geoclient-service</code> application.
 *
 * @author mlipper
 * @since 1.0
 */
@Configuration
@PropertySource(value = "classpath:version.properties")
@ComponentScan(basePackages = { "gov.nyc.doitt.gis.geoclient.service",
        "gov.nyc.doitt.gis.geoclient.parser.configuration" })
public class AppConfig implements GeosupportServiceContext {

    @Autowired
    private Environment env;

    // Spring bean methods

    /**
     * Provides the configuration for the single-field search parser.
     *
     * @return the parser configuration
     */
    @Bean
    public ParserConfig parserConfig() {
        return new ParserConfig();
    }

    @Bean
    @Override
    public FieldSetConverter latLongFieldSetConverter() {
        return new DoubleFieldSetConverter(latLongConversions());
    }

    /**
     * Defines the Geosupport functions and fields whose values are converted to
     * latitude/longitude decimal degrees.
     *
     * @return the field sets to convert
     */
    @Bean
    public List<FieldSet> latLongConversions() {
        List<FieldSet> conversions = new ArrayList<>();
        // Self-encapsulate by using instance methods instead of Function
        // constants directly to prevent having two places where function
        // id needs to stay consistent.
        conversions.add(new FieldSet("F" + functionAP().getId(), new String[] { "latitude", "longitude" }));
        conversions.add(new FieldSet("F" + function1B().getId(),
            new String[] { "latitude", "longitude", "latitudeInternalLabel", "longitudeInternalLabel" }));
        conversions.add(new FieldSet("F" + functionBL().getId(),
            new String[] { "latitudeInternalLabel", "longitudeInternalLabel" }));
        conversions.add(new FieldSet("F" + functionBN().getId(),
            new String[] { "latitudeInternalLabel", "longitudeInternalLabel" }));
        conversions.add(new FieldSet("F" + function2W().getId(), new String[] { "latitude", "longitude" }));
        return conversions;
    }

    /**
     * Provides the JNI-based client used to call Geosupport.
     *
     * @return the Geosupport client
     */
    @Bean
    public Geoclient geoclient() {
        return new GeoclientJni();
    }

    /**
     * Provides the handler that executes single-field searches.
     *
     * @return the single-field search handler
     */
    @Bean
    public SingleFieldSearchHandler singleFieldSearchHandler() {
        return new SingleFieldSearchHandler(searchId(), parserConfig().singleFieldSearchParser(), searchBuilder());
    }

    /**
     * Provides the factory that creates initial and spawned search tasks.
     *
     * @return the search task factory
     */
    @Bean
    public SearchTaskFactory searchBuilder() {
        return new SearchTaskFactory(initialSearchTaskBuilder(), spawnedSearchTaskBuilder());
    }

    /**
     * Provides the builder for the first search task of a single-field search.
     *
     * @return the initial search task builder
     */
    @Bean
    public InitialSearchTaskBuilder initialSearchTaskBuilder() {
        return new DefaultInitialSearchTaskBuilder(countyResolver(), geosupportInvoker(), responseStatusMapper());
    }

    /**
     * Provides the builder for search tasks spawned from an earlier search.
     *
     * @return the spawned search task builder
     */
    @Bean
    public SpawnedSearchTaskBuilder spawnedSearchTaskBuilder() {
        return new DefaultSpawnedTaskBuilder(countyResolver(), geosupportInvoker(), responseStatusMapper());
    }

    /**
     * Provides the invoker that searches use to call Geosupport.
     *
     * @return the Geosupport invoker
     */
    @Bean
    public GeosupportInvoker geosupportInvoker() {
        return geosupportService();
    }

    /**
     * Provides the resolver that maps borough and city names to boroughs.
     *
     * @return the county resolver
     */
    @Bean
    public CountyResolver countyResolver() {
        return new CountyResolver(parserConfig().boroughNamesToBoroughMap(), parserConfig().cityNamesToBoroughMap());
    }

    /**
     * Provides the generator of identifiers for single-field searches.
     *
     * @return the search id generator, based on the local host name
     */
    @Bean
    public SearchId searchId() {
        return new SearchId(hostname());
    }

    /**
     * Resolves the name of the local host.
     *
     * @return the host name, or {@code "UnknownHost"} if it cannot be resolved
     */
    @Bean
    public String hostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        }
        catch (UnknownHostException e) {
            return "UnknownHost";
        }
    }

    /**
     * Provides the Geosupport function configuration backed by the JNI client.
     *
     * @return the Geosupport configuration
     */
    @Bean
    public GeosupportConfig geosupportConfiguration() {
        return new GeosupportConfig(geoclient());
    }

    /**
     * Provides the service used to call Geosupport functions.
     *
     * @return the Geosupport service
     */
    @Bean
    public GeosupportService geosupportService() {
        return new GeosupportServiceImpl(this);
    }

    /**
     * Provides the mapper that translates Geosupport return codes into search
     * response statuses.
     *
     * @return the response status mapper
     */
    @Bean
    public ResponseStatusMapper responseStatusMapper() {
        return new ResponseStatusMapper();
    }

    // Regular methods
    @Override
    public Function geosupportFunction(String id) {
        return geosupportConfiguration().getFunction(id);
    }

    /**
     * Creates the mapper that reads the Geosupport version from function
     * results.
     *
     * @return a new Geosupport version mapper
     */
    public Mapper<GeosupportVersion> geosupportVersionMapper() {
        return new GeosupportVersionMapper();
    }

    // Do not declare as @Bean, but as a regular method
    // since we don't want proxies generated for incoming args
    @Override
    public Version version(Map<String, Object> functionHrData) {

        Version version = new Version();
        version.setGeosupportVersion(geosupportVersionMapper().fromParameters(functionHrData, new GeosupportVersion()));
        // Uses version.properties file created by geoclient-service gradle build
        version.setGeoclientJniVersion(env.getProperty("jni.version", "UNKNOWN"));
        version.setGeoclientVersion(env.getProperty("core.version", "UNKNOWN"));
        version.setGeoclientParserVersion(env.getProperty("parser.version", "UNKNOWN"));
        version.setGeoclientServiceVersion(env.getProperty("service.version", "UNKNOWN"));
        version.setAccessMethod("Local/JNI");
        return version;
    }

}
