@update
Feature: Ability to update an item
  As an API consumer
  I want to update existing objects via the PUT endpoint
  So that I can modify product information after creation

  Scenario: Update an existing item with new details
    Given a "Old Laptop Name" item is created
    And the request to add the item is made
    When the item is updated with name "New Laptop Name" and price "2999.99"
    Then a 200 response code is returned
    And the response name is "New Laptop Name"
    And the response data contains "2999.99" for "price"
