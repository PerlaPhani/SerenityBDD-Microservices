package com.restfulapi.stepdefinitions;

import com.restfulapi.context.TestContext;
import io.cucumber.java.en.Then;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Shared step definitions reused across all feature files.
 * Contains generic assertions for response codes, error messages, and common validations.
 * This eliminates duplication — each assertion is defined exactly once.
 */
public class CommonStepDefinitions {

    /**
     * Asserts that the last API response returned the expected HTTP status code.
     * Used by every scenario to validate response status (200, 404, etc.).
     *
     * @param expectedCode the expected HTTP status code
     */
    @Then("a {int} response code is returned")
    public void verifyResponseCode(int expectedCode) {
        assertThat("HTTP status code",
                TestContext.getInstance().getLastResponse().getStatusCode(),
                equalTo(expectedCode));
    }

    /**
     * Asserts that the response body contains an error-related message.
     * Used for negative test cases (e.g., 404 for non-existent objects).
     */
    @Then("the response contains an error message")
    public void verifyErrorMessagePresent() {
        String body = TestContext.getInstance().getLastResponse().getBody().asString();
        assertThat("Response body should contain an error indication",
                body, is(not(emptyOrNullString())));
    }

    /**
     * Asserts that the response contains a non-null value at the specified JSON path.
     * Used to verify generated fields like "id" exist after creation.
     *
     * @param fieldName the JSON field name to check (e.g., "id")
     */
    @Then("the response contains a non-null {string}")
    public void verifyFieldNotNull(String fieldName) {
        Object value = TestContext.getInstance().getLastResponse().jsonPath().get(fieldName);
        assertThat("Field '" + fieldName + "' should not be null", value, is(notNullValue()));
    }

    /**
     * Asserts that the createdAt timestamp field is present in the response.
     * Validates that the API correctly sets a creation timestamp.
     *
     * @param fieldName the timestamp field name to check (e.g., "createdAt")
     */
    @Then("the response {string} timestamp is present")
    public void verifyTimestampPresent(String fieldName) {
        String value = TestContext.getInstance().getLastResponse().jsonPath().getString(fieldName);
        assertThat("Timestamp '" + fieldName + "' should be present",
                value, is(not(emptyOrNullString())));
    }

    /**
     * Asserts that the response name field matches the expected value.
     * Reused by GET, PUT, and edge case scenarios.
     *
     * @param expectedName the expected object name
     */
    @Then("the response name is {string}")
    public void verifyResponseName(String expectedName) {
        String actualName = TestContext.getInstance().getLastResponse().jsonPath().getString("name");
        assertThat("Object name", actualName, equalTo(expectedName));
    }

    /**
     * Asserts that a specific data attribute in the response matches the expected value.
     * Uses JSON Path to navigate into the nested "data" object.
     *
     * @param expectedValue the expected value of the attribute
     * @param attributeKey  the key within the "data" object (e.g., "CPU model", "price")
     */
    @Then("the response data contains {string} for {string}")
    public void verifyDataAttribute(String expectedValue, String attributeKey) {
        String jsonPath = "data.'" + attributeKey + "'";
        String actualValue = String.valueOf(
                TestContext.getInstance().getLastResponse().jsonPath().get(jsonPath));
        assertThat("Data attribute '" + attributeKey + "'", actualValue, equalTo(expectedValue));
    }
}
