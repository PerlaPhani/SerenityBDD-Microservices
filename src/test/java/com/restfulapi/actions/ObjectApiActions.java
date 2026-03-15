package com.restfulapi.actions;

import com.restfulapi.models.ObjectRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import net.serenitybdd.rest.SerenityRest;

/**
 * Centralised actions layer for all REST API operations against the Objects endpoint.
 * This is the ONLY class that makes direct HTTP calls — step definitions delegate here.
 *
 * All methods return the raw Response object, which is then stored in TestContext
 * for downstream assertion steps to validate.
 */
public class ObjectApiActions {

    /** Base URL for the objects API endpoint */
    private static final String BASE_URL = "https://api.restful-api.dev/objects";

    /** User-Agent header — matches a standard browser agent to avoid API rate-limit fingerprinting */
    private static final String USER_AGENT = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36";

    /**
     * Reads the API key from the RESTFUL_API_KEY system property (set via -DRESTFUL_API_KEY=...)
     * or falls back to the environment variable of the same name.
     * Returns null if neither is set, in which case requests are sent unauthenticated.
     */
    private static final String API_KEY = System.getProperty("RESTFUL_API_KEY") != null
            ? System.getProperty("RESTFUL_API_KEY")
            : System.getenv("RESTFUL_API_KEY");

    /**
     * Creates a base request specification with common headers applied.
     * Attaches the API key header when the RESTFUL_API_KEY environment variable is set,
     * allowing authenticated requests with higher rate limits.
     *
     * @return a pre-configured RequestSpecification
     */
    private RequestSpecification baseRequest() {
        System.out.println("[DEBUG] API_KEY = " + API_KEY);
        RequestSpecification spec = SerenityRest.given()
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json");
        if (API_KEY != null && !API_KEY.isBlank()) {
            spec = spec.header("x-api-key", API_KEY);
        }
        return spec;
    }

    /**
     * Sends a POST request to create a new object with the given payload.
     * The API returns the created object including its generated ID and createdAt timestamp.
     *
     * @param request the object payload containing name and optional data attributes
     * @return the API response containing the created object details
     */
    public Response createObject(ObjectRequest request) {
        return baseRequest()
                .contentType("application/json")
                .body(request)
                .log().all()
                .when()
                .post(BASE_URL);
    }
    

    /**
     * Sends a GET request to retrieve a single object by its unique ID.
     * Returns 200 with the object if found, or 404 if the ID does not exist.
     *
     * @param id the unique identifier of the object to retrieve
     * @return the API response containing the object or an error message
     */
    public Response getObjectById(String id) {
        return baseRequest()
                .when()
                .get(BASE_URL + "/{id}", id);
    }

    /**
     * Sends a GET request to list all objects in the system.
     * Returns a JSON array of all available objects.
     *
     * @return the API response containing the array of all objects
     */
    public Response listAllObjects() {
        return baseRequest()
                .when()
                .get(BASE_URL);
    }

    /**
     * Sends a PUT request to update an existing object with new data.
     * Replaces the object's name and data attributes with the provided values.
     *
     * @param id      the unique identifier of the object to update
     * @param request the updated payload containing new name and data
     * @return the API response containing the updated object details
     */
    public Response updateObject(String id, ObjectRequest request) {
        return baseRequest()
                .contentType("application/json")
                .body(request)
                .when()
                .put(BASE_URL + "/{id}", id);
    }

    /**
     * Sends a DELETE request to remove an object by its unique ID.
     * Returns 200 with a confirmation message if successful, or 404 if not found.
     *
     * @param id the unique identifier of the object to delete
     * @return the API response confirming deletion or an error message
     */
    public Response deleteObject(String id) {
        return baseRequest()
                .when()
                .delete(BASE_URL + "/{id}", id);
    }
}
