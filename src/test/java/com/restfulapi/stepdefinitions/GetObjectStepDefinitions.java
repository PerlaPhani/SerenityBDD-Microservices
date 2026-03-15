package com.restfulapi.stepdefinitions;

import com.restfulapi.actions.ObjectApiActions;
import com.restfulapi.context.TestContext;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

/**
 * Step definitions for retrieving objects via the GET endpoint.
 * Supports both retrieving by a previously created ID (from TestContext)
 * and by an explicitly provided ID (for error/edge case testing).
 */
public class GetObjectStepDefinitions {

    /** API actions layer for HTTP calls */
    private final ObjectApiActions apiActions = new ObjectApiActions();

    /**
     * Retrieves the object using the ID stored in TestContext from a prior POST call.
     * This enables POST -> GET chaining within a single scenario.
     */
    @When("the item is retrieved by its ID")
    public void retrieveByStoredId() {
        TestContext ctx = TestContext.getInstance();
        Response response = apiActions.getObjectById(ctx.getCreatedObjectId());
        ctx.setLastResponse(response);
    }

    /**
     * Retrieves an object using an explicitly provided ID.
     * Used for negative testing with invalid or non-existent IDs.
     *
     * @param id the explicit object ID to retrieve
     */
    @When("the item is retrieved by ID {string}")
    public void retrieveByExplicitId(String id) {
        Response response = apiActions.getObjectById(id);
        TestContext.getInstance().setLastResponse(response);
    }
}
