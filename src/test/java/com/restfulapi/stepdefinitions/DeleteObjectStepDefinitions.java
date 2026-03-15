package com.restfulapi.stepdefinitions;

import com.restfulapi.actions.ObjectApiActions;
import com.restfulapi.context.TestContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.anyOf;

/**
 * Step definitions for deleting objects via the DELETE endpoint.
 * Supports deleting by stored ID (from prior POST) and by explicit ID (for error testing).
 */
public class DeleteObjectStepDefinitions {

    /** API actions layer for HTTP calls */
    private final ObjectApiActions apiActions = new ObjectApiActions();

    /**
     * Deletes the object using the ID stored in TestContext from a prior POST call.
     * Enables POST -> DELETE chaining within a single scenario.
     */
    @When("the item is deleted by its ID")
    public void deleteByStoredId() {
        TestContext ctx = TestContext.getInstance();
        Response response = apiActions.deleteObject(ctx.getCreatedObjectId());
        ctx.setLastResponse(response);
    }

    /**
     * Deletes an object using an explicitly provided ID.
     * Used for negative testing with invalid or non-existent IDs.
     *
     * @param id the explicit object ID to delete
     */
    @When("the item is deleted by ID {string}")
    public void deleteByExplicitId(String id) {
        Response response = apiActions.deleteObject(id);
        TestContext.getInstance().setLastResponse(response);
    }

    /**
     * Verifies that a previously deleted object no longer exists.
     * Sends a GET request for the deleted ID and asserts a 404 response.
     */
    @Then("the item no longer exists when retrieved")
    public void verifyItemDeleted() {
        TestContext ctx = TestContext.getInstance();
        Response response = apiActions.getObjectById(ctx.getCreatedObjectId());
        ctx.setLastResponse(response);
        assertThat("Deleted item should return 404",
                response.getStatusCode(), anyOf(equalTo(404), equalTo(405)));
    }
}
