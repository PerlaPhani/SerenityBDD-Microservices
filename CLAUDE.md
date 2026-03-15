# SerenityBDD-Microservices Framework Design Document

## Project Overview

A BDD-driven REST API test automation framework built with **Serenity BDD + Cucumber + REST Assured** targeting the open-source Objects API at `https://api.restful-api.dev/objects`. The framework demonstrates middleware QA testing best practices including multi-step API workflows, state sharing between calls, robust assertions via JSON Path, and comprehensive error/edge case coverage.

---

## API Under Test

| Operation        | Method | Endpoint                                      |
|------------------|--------|-----------------------------------------------|
| Add an object    | POST   | `https://api.restful-api.dev/objects`          |
| Get an object    | GET    | `https://api.restful-api.dev/objects/{id}`     |
| List all objects | GET    | `https://api.restful-api.dev/objects`          |
| Update an object | PUT    | `https://api.restful-api.dev/objects/{id}`     |
| Delete an object | DELETE | `https://api.restful-api.dev/objects/{id}`     |

---

## Technology Stack

| Component          | Technology                        |
|--------------------|-----------------------------------|
| Language           | Java 17                           |
| Build Tool         | Maven                             |
| BDD Framework      | Cucumber 7.x                      |
| Test Framework      | Serenity BDD 4.x + JUnit 5       |
| REST Client        | Serenity REST Assured             |
| Assertions         | Hamcrest + JSON Path assertions   |
| DI / Config        | Spring Boot (Nice-to-have)        |
| Boilerplate        | Lombok (Nice-to-have)             |
| Reporting          | Serenity Aggregate Reports        |

---

## Project Structure

```
SerenityBDD-Microservices/
├── CLAUDE.md
├── .gitignore                             # Excludes IDE & build artifacts
├── pom.xml
├── mvnw                                   # Maven Wrapper (Unix)
├── mvnw.cmd                               # Maven Wrapper (Windows)
├── .mvn/wrapper/maven-wrapper.properties  # Wrapper config
├── lombok.config                          # Lombok settings
├── src/
│   ├── test/
│   │   ├── java/
│   │   │   └── com/restfulapi/
│   │   │       ├── CucumberTestSuite.java           # Test runner
│   │   │       ├── models/
│   │   │       │   ├── ObjectRequest.java            # Request POJO (Lombok)
│   │   │       │   └── ObjectResponse.java           # Response POJO (Lombok)
│   │   │       ├── actions/
│   │   │       │   └── ObjectApiActions.java         # Serenity REST actions (Screenplay-style)
│   │   │       ├── stepdefinitions/
│   │   │       │   ├── CreateObjectStepDefinitions.java
│   │   │       │   ├── GetObjectStepDefinitions.java
│   │   │       │   ├── ListObjectsStepDefinitions.java
│   │   │       │   ├── DeleteObjectStepDefinitions.java
│   │   │       │   ├── UpdateObjectStepDefinitions.java
│   │   │       │   └── CommonStepDefinitions.java    # Shared steps (response code, cleanup)
│   │   │       ├── context/
│   │   │       │   └── TestContext.java               # State sharing between steps
│   │   │       └── hooks/
│   │   │           └── ApiHooks.java                  # @Before/@After setup & cleanup
│   │   └── resources/
│   │       ├── features/
│   │       │   ├── create_object.feature
│   │       │   ├── get_object.feature
│   │       │   ├── list_objects.feature
│   │       │   ├── delete_object.feature
│   │       │   ├── update_object.feature
│   │       │   └── edge_cases.feature
│   │       └── serenity.conf
```

---

## Cucumber Feature Scenarios

### Feature 1: Create Object (`create_object.feature`)

```gherkin
Feature: Ability to create an item

  Scenario: Successfully create an item with full details
    Given a "Apple MacBook Pro 16" item is created
    And the CPU model is "Intel Core i9"
    And has a price of "1849.99"
    When the request to add the item is made
    Then a 200 response code is returned
    And a "Apple MacBook Pro 16" is created
    And the response contains a non-null "id"
    And the response "createdAt" timestamp is present

  Scenario: Create an item with minimal data (name only)
    Given a "Basic Item" item is created
    When the request to add the item is made
    Then a 200 response code is returned
    And a "Basic Item" is created
```

### Feature 2: Get Object (`get_object.feature`)

```gherkin
Feature: Ability to return an item

  Scenario: Retrieve a previously created item by ID
    Given a "Samsung Galaxy S23" item is created
    And the CPU model is "Snapdragon 8 Gen 2"
    And has a price of "799.99"
    And the request to add the item is made
    When the item is retrieved by its ID
    Then a 200 response code is returned
    And the response name is "Samsung Galaxy S23"
    And the response data contains "Snapdragon 8 Gen 2" for "CPU model"
    And the response data contains "799.99" for "price"

  Scenario: Attempt to retrieve a non-existent item
    When the item is retrieved by ID "invalid_id_99999"
    Then a 404 response code is returned
    And the response contains an error message
```

### Feature 3: List Objects (`list_objects.feature`)

```gherkin
Feature: Ability to list multiple items

  Scenario: List all available objects
    When a request to list all objects is made
    Then a 200 response code is returned
    And the response contains a list of objects

  Scenario: Verify a created item appears in the full list
    Given a "Test Laptop" item is created
    And the request to add the item is made
    When a request to list all objects is made
    Then a 200 response code is returned
    And the list contains an item with name "Test Laptop"
```

### Feature 4: Delete Object (`delete_object.feature`)

```gherkin
Feature: Ability to delete an item

  Scenario: Delete a previously created item
    Given a "Item To Delete" item is created
    And the request to add the item is made
    When the item is deleted by its ID
    Then a 200 response code is returned
    And the item no longer exists when retrieved

  Scenario: Attempt to delete a non-existent item
    When the item is deleted by ID "invalid_id_99999"
    Then a 404 response code is returned
```

### Feature 5: Update Object (`update_object.feature`)

```gherkin
Feature: Ability to update an item

  Scenario: Update an existing item with new details
    Given a "Old Laptop Name" item is created
    And the request to add the item is made
    When the item is updated with name "New Laptop Name" and price "2999.99"
    Then a 200 response code is returned
    And the response name is "New Laptop Name"
    And the response data contains "2999.99" for "price"
```

### Feature 6: Edge Cases & Error Handling (`edge_cases.feature`)

```gherkin
Feature: Error handling and edge cases

  Scenario: Create an item with empty name
    Given a "" item is created
    When the request to add the item is made
    Then the response indicates a validation issue or accepts the request

  Scenario: Create an item with special characters in name
    Given a "Laptop @#$%^& Pro <2024>" item is created
    When the request to add the item is made
    Then a 200 response code is returned

  Scenario: Create and immediately retrieve confirms data consistency
    Given a "Consistency Check Device" item is created
    And the CPU model is "M3 Max"
    And has a price of "3499.99"
    And the request to add the item is made
    When the item is retrieved by its ID
    Then a 200 response code is returned
    And the response name is "Consistency Check Device"
    And the response data contains "M3 Max" for "CPU model"
    And the response data contains "3499.99" for "price"

  Scenario: Create, update, then verify the update persists
    Given a "Original Name" item is created
    And has a price of "100.00"
    And the request to add the item is made
    When the item is updated with name "Updated Name" and price "200.00"
    And the item is retrieved by its ID
    Then the response name is "Updated Name"
    And the response data contains "200.00" for "price"

  Scenario: Delete an item and confirm it is gone
    Given a "Temporary Item" item is created
    And the request to add the item is made
    When the item is deleted by its ID
    And the item is retrieved by its ID
    Then a 404 response code is returned
```

---

## Cross-Environment & IDE Compatibility

The solution **must run seamlessly** on local machines and in any development IDE (VSCode, IntelliJ IDEA, Eclipse) without additional configuration.

### How This Is Achieved

| Concern | Solution |
|---------|----------|
| **Maven Wrapper** | Include `mvnw` / `mvnw.cmd` so no pre-installed Maven version is required. Run via `./mvnw clean verify` on any OS. |
| **No hardcoded paths** | All file references use classpath-relative paths (`src/test/resources/`). No absolute or OS-specific paths anywhere. |
| **Java 17 source/target** | Configured in `pom.xml` via `<maven.compiler.source>` and `<maven.compiler.target>` — works with any JDK 17+ installation. |
| **IDE-agnostic runner** | `CucumberTestSuite.java` uses standard JUnit 5 + Cucumber annotations. IntelliJ, VSCode (with Java Extension Pack), and Eclipse all detect and run it natively. |
| **No IDE plugins required** | Lombok is the only annotation processor; configured via `maven-compiler-plugin` and `lombok.config` so it works without IDE-specific plugins (though IDE plugins improve developer experience). |
| **Serenity conf on classpath** | `serenity.conf` placed in `src/test/resources/` — auto-discovered by Serenity regardless of IDE or CLI execution. |
| **Platform-independent commands** | All build/run commands use Maven goals (`mvn clean verify`), not shell-specific scripts. |
| **`.gitignore`** | Excludes IDE-specific folders (`/.idea/`, `/.vscode/`, `/.settings/`, `.classpath`, `.project`, `/target/`) so IDE configs don't conflict across team members. |

### Running the Solution

```bash
# Terminal / CLI (any OS)
./mvnw clean verify

# IntelliJ IDEA
# Right-click CucumberTestSuite.java → Run, or right-click any .feature file → Run

# VSCode
# Install "Extension Pack for Java" + "Cucumber (Gherkin) Full Support"
# Click the green play button on CucumberTestSuite.java or use Test Explorer

# Eclipse
# Right-click CucumberTestSuite.java → Run As → JUnit Test
```

---

## Code Quality Principles

### No Redundancy / Optimised Code
- **Single source of truth for API calls**: All HTTP operations live exclusively in `ObjectApiActions.java`. Step definitions never make direct REST calls — they delegate to actions.
- **Shared step definitions**: Common assertions (response code, error messages) live in `CommonStepDefinitions.java` and are reused across all features. No duplicate assertion logic.
- **Unified `TestContext`**: One context class manages all shared state. No parallel/competing state holders.
- **Parameterised Gherkin steps**: Steps like `a {int} response code is returned` and `the response data contains {string} for {string}` are generic and reusable — not duplicated per feature.
- **Builder pattern for requests**: `ObjectRequest.builder()` constructs payloads incrementally across Given steps without redundant setter chains.
- **No copy-paste step definitions**: Each Cucumber expression is defined exactly once. Step definition classes are split by domain (create, get, delete, etc.) but share common steps via `CommonStepDefinitions`.

### Method-Level Comments
Every method in every class **must** include a Javadoc or inline comment explaining:
- **What** the method does (purpose)
- **Why** it exists (context within the framework)
- **Parameters** and **return values** where applicable

Example standard:
```java
/**
 * Sends a POST request to create a new object with the given payload.
 * The response is stored in TestContext for downstream step assertions.
 *
 * @param request the object payload containing name and data attributes
 */
public void createObject(ObjectRequest request) { ... }

/**
 * Extracts and stores the created object ID from the last API response.
 * This ID is used by subsequent GET, PUT, and DELETE steps within the same scenario.
 */
private void storeCreatedObjectId() { ... }
```

---

## Key Design Decisions

### 1. State Sharing Between Steps (`TestContext`)
A `TestContext` class (injected via Cucumber PicoContainer or Spring) holds shared state:
- `lastResponse` - the most recent `SerenityRest` response
- `createdObjectId` - ID extracted from POST response for use in GET/DELETE/PUT
- `requestPayload` - the object being built across Given steps

This satisfies the requirement: *"Be able to share information between rest calls in a given test case"*.

### 2. Serenity REST Actions Layer (`ObjectApiActions`)
A dedicated actions class wraps all REST calls using `SerenityRest`:
- `createObject(ObjectRequest)` - POST
- `getObjectById(String id)` - GET by ID
- `listAllObjects()` - GET all
- `updateObject(String id, ObjectRequest)` - PUT
- `deleteObject(String id)` - DELETE

This provides clean separation, reusability, and readable Serenity reports.

### 3. JSON Path Assertions
All response validations use Hamcrest matchers with JSON Path:
```java
response.then()
    .body("name", equalTo("Apple MacBook Pro 16"))
    .body("data.'CPU model'", equalTo("Intel Core i9"))
    .body("id", notNullValue());
```

### 4. Setup & Cleanup Hooks (`ApiHooks`)
- `@Before`: Initialize base URI, content type headers
- `@After`: If a test created an object (ID stored in context), send DELETE to clean up
- This ensures test isolation and no leftover data

### 5. Model POJOs with Lombok
```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ObjectRequest {
    private String name;
    private Map<String, Object> data;  // flexible key-value for CPU model, price, etc.
}
```

### 6. Spring Configuration (Nice-to-have)
- `application.yml` for base URL, timeouts, and API key configuration
- Spring DI for injecting `TestContext` and configuration properties
- Profiles for different environments (dev, staging)

---

## Requirements Traceability Matrix

| # | Requirement                                          | How It Is Addressed                                              |
|---|------------------------------------------------------|------------------------------------------------------------------|
| 1 | Multiple rest calls per scenario                     | Scenarios chain POST->GET, POST->DELETE->GET, POST->PUT->GET    |
| 2 | Clean code practices                                 | Layered architecture, descriptive naming, single-responsibility  |
| 3 | Share information between rest calls                 | `TestContext` holds response, IDs, and payloads across steps     |
| 4 | Error and edge cases                                 | `edge_cases.feature` + invalid ID scenarios in each feature      |
| 5 | BDD (Cucumber)                                       | Cucumber 7 feature files with Gherkin syntax                     |
| 6 | JSON Path assertions                                 | Hamcrest + `body("json.path", matcher)` in all validations       |
| 7 | Go beyond given scenarios                            | Update feature, edge cases, data consistency, CRUD lifecycle     |
| 8 | Git                                                  | Git-initialized repo with meaningful commits                     |
| 9 | Setup and cleanup                                    | `ApiHooks` with @Before/@After for init and object deletion      |
| 10| API key authentication                               | Configurable header/auth via serenity.conf or Spring properties  |
| 11| Spring/Lombok                                        | Lombok for models, Spring Boot for DI and config management      |
| 12| Runs on local + any IDE (VSCode, IntelliJ, Eclipse)  | Maven Wrapper, classpath-relative paths, standard JUnit 5 runner, `.gitignore` for IDE artifacts |
| 13| No redundant logic / optimised code                  | Single actions layer, shared common steps, parameterised Gherkin, builder pattern, no duplicated assertions |
| 14| Comment lines for each method                        | Javadoc on every method explaining purpose, parameters, and return values |

---

## Build & Run Commands

```bash
# Run all tests
mvn clean verify

# Run specific feature tag
mvn clean verify -Dcucumber.filter.tags="@create"

# Generate Serenity report
mvn serenity:aggregate

# Report location
target/site/serenity/index.html
```

---

## Implementation Order

1. **Project setup** - `pom.xml` with all dependencies, `serenity.conf`
2. **Models** - `ObjectRequest`, `ObjectResponse` POJOs with Lombok
3. **TestContext** - State-sharing class
4. **ObjectApiActions** - REST action methods using SerenityRest
5. **ApiHooks** - Setup and cleanup hooks
6. **Create scenario** - Implement the sample scenario first (reference implementation)
7. **Get scenario** - Retrieve item by ID + error case
8. **List scenario** - List all + verify created item in list
9. **Delete scenario** - Delete + confirm gone + error case
10. **Update scenario** - Update + verify persistence (beyond given scenarios)
11. **Edge cases** - Special chars, empty names, CRUD lifecycle tests
12. **CucumberTestSuite** - JUnit 5 runner
13. **Git init & final verification** - Run full suite, generate report
