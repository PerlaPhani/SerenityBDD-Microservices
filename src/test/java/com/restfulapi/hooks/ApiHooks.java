package com.restfulapi.hooks;

import com.restfulapi.actions.ObjectApiActions;
import com.restfulapi.context.TestContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;

/**
 * Cucumber lifecycle hooks for test setup and cleanup.
 * Runs before and after each scenario to ensure test isolation.
 */
public class ApiHooks {

    /** API actions used for cleanup (deleting objects created during the scenario) */
    private final ObjectApiActions apiActions = new ObjectApiActions();

    /**
     * Runs before each scenario to reset the test context.
     * Ensures no stale state leaks between scenarios.
     */
    @Before
    public void setUp() {
        TestContext.reset();
    }

    /**
     * Runs after each scenario to clean up any objects created during the test.
     * Iterates all tracked IDs and sends DELETE requests to remove them from the API.
     * Failures during cleanup are logged but do not fail the test.
     */
    @After
    public void cleanUp() {
        TestContext context = TestContext.getInstance();
        for (String id : context.getCreatedObjectIds()) {
            try {
                apiActions.deleteObject(id);
            } catch (Exception e) {
                System.err.println("Cleanup failed for object ID: " + id + " - " + e.getMessage());
            }
        }
        TestContext.reset();
    }
}
