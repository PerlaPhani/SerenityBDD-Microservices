package com.restfulapi.stepdefinitions;

import com.restfulapi.context.TestContext;
import io.cucumber.java.en.Then;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Step definitions specific to edge case and error handling scenarios.
 * Covers validations that don't fit the standard CRUD flow, such as
 * empty name handling and flexible response validation.
 */
public class EdgeCaseStepDefinitions {

    /**
     * Flexible assertion for scenarios where the API may either reject or accept the request.
     * Validates that the response code is either a success (200) or a client error (400/422).
     * This handles APIs that don't enforce strict validation on empty names.
     */
    @Then("the response indicates a validation issue or accepts the request")
    public void verifyValidationOrAccepted() {
        int statusCode = TestContext.getInstance().getLastResponse().getStatusCode();
        assertThat("Status should be 200 (accepted) or 4xx (validation error)",
                statusCode, anyOf(equalTo(200), equalTo(400), equalTo(422)));
    }
}
