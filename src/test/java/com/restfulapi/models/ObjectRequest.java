package com.restfulapi.models;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request payload model for creating or updating an object via the API.
 * Uses Lombok to eliminate boilerplate (getters, setters, builder, constructors).
 *
 * Example JSON output:
 * {
 *   "name": "Apple MacBook Pro 16",
 *   "data": {
 *     "CPU model": "Intel Core i9",
 *     "price": 1849.99
 *   }
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ObjectRequest {

    /** The display name of the object (e.g., product name) */
    private String name;

    /** Flexible key-value map for object attributes (CPU model, price, color, etc.) */
    private Map<String, Object> data;
}
