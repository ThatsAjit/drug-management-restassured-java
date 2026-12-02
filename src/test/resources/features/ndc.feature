@ndc
Feature: NDC directory (openFDA)
  As a pharmacy system integrator
  I want to look products up in the National Drug Code directory
  So that inventory records carry valid product codes

  Scenario: Products in the NDC directory carry well-formed codes, a dosage form and a route
    When I search the NDC directory by brand "ibuprofen" with a limit of 5
    Then the response status is 200
    And 5 results are returned
    And every product NDC has the form labeler-product
    And every product has a dosage form and a route
    And the response matches the schema "ndc-search.json"

  Scenario: A product can be looked up by its exact product NDC
    When I search the NDC directory by brand "ibuprofen" with a limit of 1
    And I remember the first product NDC
    And I look up that product NDC
    Then the response status is 200
    And the single product returned is that NDC

  Scenario: Searching the NDC directory by generic name returns that ingredient
    When I search the NDC directory by generic name "metformin" with a limit of 3
    Then the response status is 200
    And every result's generic name contains "metformin"

  Scenario: An unknown product NDC returns 404
    When I look up the product NDC "00000-0000"
    Then the response status is 404
    And the error code is "NOT_FOUND"
