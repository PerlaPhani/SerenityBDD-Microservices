package com.restfulapi.stepdefinitions;

import com.restfulapi.actions.ObjectApiActions;
import com.restfulapi.context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Step definitions for listing objects via the GET (list all) endpoint.
 * Covers listing all objects and verifying specific items exist in the list.
 */
public class ListObjectsStepDefinitions {

    /** API actions layer for HTTP calls */
    private final ObjectApiActions apiActions = new ObjectApiActions();

    /**
     * Sends a GET request to retrieve all objects from the API.
     * Stores the response for subsequent assertion steps.
     */
    @When("a request to list all objects is made")
    public void listAllObjects() {
        Response response = apiActions.listAllObjects();
        TestContext.getInstance().setLastResponse(response);
    }

    /**
     * Asserts that the response body is a non-empty JSON array.
     * Validates that the API returns at least one object in the list.
     */
    @Then("the response contains a list of objects")
    public void verifyResponseIsList() {
        List<?> objects = TestContext.getInstance().getLastResponse().jsonPath().getList("$");
        assertThat("Response should be a non-empty list", objects, is(not(empty())));
    }

    /**
     * Asserts that the list response contains an object with the specified name.
     * Searches through the JSON array to find a matching name field.
     *
     * @param expectedName the name of the object expected to be in the list
     */
    @Then("the list contains an item with name {string}")
    public void verifyListContainsItem(String expectedName) {
        List<Map<String, Object>> objects = TestContext.getInstance()
                .getLastResponse().jsonPath().getList("$");
        boolean found = objects.stream()
                .anyMatch(obj -> expectedName.equals(obj.get("name")));
        assertThat("List should contain item with name '" + expectedName + "'", found, is(true));
    }
}
