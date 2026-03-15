package com.restfulapi.context;

import com.restfulapi.models.ObjectRequest;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Singleton context that holds shared state between Cucumber step definitions within a single scenario.
 * Uses ThreadLocal to ensure thread safety if tests run in parallel.
 *
 * This class is the single source of truth for:
 * - The request payload being constructed across Given steps
 * - The latest API response for assertions in Then steps
 * - The created object ID for chaining POST -> GET/PUT/DELETE calls
 * - Tracking all created IDs for cleanup in @After hooks
 */
public class TestContext {

    /** ThreadLocal instance to support parallel execution */
    private static final ThreadLocal<TestContext> INSTANCE = ThreadLocal.withInitial(TestContext::new);

    /** The object name being built incrementally across Given steps */
    private String objectName;

    /** Flexible data attributes (CPU model, price, etc.) accumulated across Given steps */
    private Map<String, Object> objectData = new HashMap<>();

    /** The most recent API response, used by assertion steps */
    private Response lastResponse;

    /** The ID of the most recently created object, used for GET/PUT/DELETE chaining */
    private String createdObjectId;

    /** All object IDs created during the scenario, used for cleanup in @After hook */
    private List<String> createdObjectIds = new ArrayList<>();

    /**
     * Returns the TestContext instance for the current thread.
     * Each thread (scenario) gets its own isolated context.
     *
     * @return the TestContext instance
     */
    public static TestContext getInstance() {
        return INSTANCE.get();
    }

    /**
     * Resets the entire context to a clean state.
     * Called by the @After hook to prevent state leakage between scenarios.
     */
    public static void reset() {
        INSTANCE.remove();
    }

    // --- Getters and Setters ---

    /** Gets the object name for the current request payload */
    public String getObjectName() { return objectName; }

    /** Sets the object name for the current request payload */
    public void setObjectName(String objectName) { this.objectName = objectName; }

    /** Gets the data attributes map for the current request payload */
    public Map<String, Object> getObjectData() { return objectData; }

    /** Gets the most recent API response */
    public Response getLastResponse() { return lastResponse; }

    /** Stores the most recent API response for downstream assertion steps */
    public void setLastResponse(Response lastResponse) { this.lastResponse = lastResponse; }

    /** Gets the ID of the most recently created object */
    public String getCreatedObjectId() { return createdObjectId; }

    /** Gets all object IDs created during the scenario (for cleanup) */
    public List<String> getCreatedObjectIds() { return createdObjectIds; }

    /**
     * Builds an ObjectRequest from the accumulated name and data attributes.
     * Called when the "request to add the item is made" step executes.
     *
     * @return a fully constructed ObjectRequest ready for POST
     */
    public ObjectRequest buildRequest() {
        ObjectRequest.ObjectRequestBuilder builder = ObjectRequest.builder().name(objectName);
        if (!objectData.isEmpty()) {
            builder.data(new HashMap<>(objectData));
        }
        return builder.build();
    }

    /**
     * Registers a created object ID for tracking.
     * The @After hook iterates this list to delete all objects created during the scenario.
     *
     * @param id the object ID returned by the POST response
     */
    public void trackCreatedId(String id) {
        if (id != null) {
            this.createdObjectId = id;
            this.createdObjectIds.add(id);
        }
    }

    /**
     * Resets the request-building state for constructing a new object payload.
     * Called at the start of each "Given a {string} item is created" step.
     */
    public void resetRequestState() {
        this.objectName = null;
        this.objectData = new HashMap<>();
    }
}
