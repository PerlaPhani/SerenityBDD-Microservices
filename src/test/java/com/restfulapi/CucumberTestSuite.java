package com.restfulapi;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

/**
 * JUnit 5 test runner that discovers and executes all Cucumber feature files.
 * This is the single entry point for running the entire test suite from:
 * - Command line: ./mvnw clean verify
 * - IntelliJ IDEA: Right-click -> Run
 * - VSCode: Test Explorer or play button
 * - Eclipse: Run As -> JUnit Test
 *
 * Configuration is annotation-driven — no IDE plugins or external configs required.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.restfulapi")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "io.cucumber.core.plugin.SerenityReporterParallel,pretty")
public class CucumberTestSuite {
    // No body needed — annotations drive the configuration
}
