package com.restfulapi.stepdefinitions;

import com.restfulapi.actions.ObjectApiActions;
import com.restfulapi.context.TestContext;
import com.restfulapi.models.ObjectRequest;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Step definitions for updating objects via the PUT endpoint.
 * Demonstrates the "go beyond given scenarios" requirement by adding
 * update functionality not explicitly listed in the sample scenarios.
 */
public class UpdateObjectStepDefinitions {

    /** API actions layer for HTTP calls */
    private final ObjectApiActions apiActions = new ObjectApiActions();

    /**
     * Updates the previously created object with a new name and price.
     * Builds a fresh ObjectRequest and sends a PUT to the stored object ID.
     *
     * @param newName  the new name for the object
     * @param newPrice the new price value as a string
     */
    @When("the item is updated with name {string} and price {string}")
    public void updateItem(String newName, String newPrice) {
        Map<String, Object> data = new HashMap<>();
        data.put("price", Double.parseDouble(newPrice));

        ObjectRequest updateRequest = ObjectRequest.builder()
                .name(newName)
                .data(data)
                .build();

        TestContext ctx = TestContext.getInstance();
        Response response = apiActions.updateObject(ctx.getCreatedObjectId(), updateRequest);
        ctx.setLastResponse(response);
    }
}
