package com.restfulapi.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Response model representing an object returned by the API.
 * Used for deserialization of GET and POST responses.
 *
 * Example JSON:
 * {
 *   "id": "ff80818191bf9e100191c09a3e620959",
 *   "name": "Apple MacBook Pro 16",
 *   "createdAt": "2024-11-28T08:42:56.340+00:00",
 *   "data": {
 *     "CPU model": "Intel Core i9",
 *     "price": 1849.99
 *   }
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ObjectResponse {

    /** Unique identifier assigned by the API upon creation */
    private String id;

    /** The display name of the object */
    private String name;

    /** ISO timestamp of when the object was created */
    private String createdAt;

    /** Flexible key-value map of object attributes */
    private Map<String, Object> data;
}
