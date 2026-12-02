@labels
Feature: Drug labels (openFDA)
  As a pharmacy system integrator
  I want to query structured product labels by brand and generic name
  So that dispensing screens can show regulatory information

  Scenario: Searching labels by brand name returns matching labels
    When I search drug labels by brand "ibuprofen" with a limit of 3
    Then the response status is 200
    And the response content type is JSON
    And 3 results are returned
    And every result's brand name contains "ibuprofen"
    And the response matches the schema "label-search.json"

  Scenario: The paging metadata describes the result window
    When I search drug labels by brand "ibuprofen" with a limit of 5
    Then the response status is 200
    And the paging metadata shows limit 5, skip 0 and more than 100 matches

  Scenario: A label carries the regulatory sections a pharmacist needs
    When I search drug labels by brand "ibuprofen" with a limit of 1
    Then the response status is 200
    And the first label has the sections:
      | warnings              |
      | indications_and_usage |
      | active_ingredient     |

  Scenario: Searching labels by generic name works as well
    When I search drug labels by generic name "metformin" with a limit of 3
    Then the response status is 200
    And every result's generic name contains "metformin"

  Scenario: An unknown brand returns a 404 with a NOT_FOUND error
    When I search drug labels by brand "zzqqxxnotadrug" with a limit of 1
    Then the response status is 404
    And the error code is "NOT_FOUND"

  Scenario: Labels can be counted by route of administration
    When I count labels for brand "ibuprofen" by route
    Then the response status is 200
    And the route counts include "ORAL"

  Scenario: The label endpoint answers within ten seconds
    When I search drug labels by brand "paracetamol" with a limit of 1
    Then the response arrives within 10 seconds
