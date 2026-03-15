package com.restfulapi.stepdefinitions;

import com.restfulapi.actions.ObjectApiActions;
import com.restfulapi.context.TestContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Step definitions for creating objects via the POST endpoint.
 * Handles building the request payload incrementally across Given steps
 * and executing the POST call.
 */
public class CreateObjectStepDefinitions {

    /** API actions layer — the single point for all HTTP calls */
    private final ObjectApiActions apiActions = new ObjectApiActions();

    /**
     * Initialises a new object payload with the given name.
     * Resets any prior request state to avoid data leakage between steps.
     *
     * @param itemName the name of the object to create
     */
    @Given("a {string} item is created")
    public void setItemName(String itemName) {
        TestContext.getInstance().resetRequestState();
        TestContext.getInstance().setObjectName(itemName);
    }

    /**
     * Adds the CPU model attribute to the object payload being built.
     *
     * @param cpuModel the CPU model value (e.g., "Intel Core i9")
     */
    @Given("the CPU model is {string}")
    public void setCpuModel(String cpuModel) {
        TestContext.getInstance().getObjectData().put("CPU model", cpuModel);
    }

    /**
     * Adds the price attribute to the object payload being built.
     * Stores as a numeric value for proper JSON serialization.
     *
     * @param price the price value as a string (e.g., "1849.99")
     */
    @Given("has a price of {string}")
    public void setPrice(String price) {
        TestContext.getInstance().getObjectData().put("price", Double.parseDouble(price));
    }

    /**
     * Executes the POST request with the accumulated payload.
     * Stores the response in TestContext and tracks the created object ID for cleanup.
     * Cucumber treats When/And/Given as interchangeable, so a single annotation suffices.
     */
    @When("the request to add the item is made")
    public void submitCreateRequest() {
        TestContext ctx = TestContext.getInstance();
        Response response = apiActions.createObject(ctx.buildRequest());
        ctx.setLastResponse(response);

        System.out.println("[DEBUG] POST status: " + response.statusCode() + " | body: " + response.body().asString());

        // Track the created object ID for chaining and cleanup
        String id = response.jsonPath().getString("id");
        ctx.trackCreatedId(id);
    }

    /**
     * Asserts that the created object's name matches the expected value.
     * Validates the POST response body using JSON Path.
     *
     * @param expectedName the expected object name in the response
     */
    @Then("a {string} is created")
    public void verifyObjectCreated(String expectedName) {
        String actualName = TestContext.getInstance().getLastResponse().jsonPath().getString("name");
        assertThat("Created object name", actualName, equalTo(expectedName));
    }
}
