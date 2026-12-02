@ai
Feature: AI-assisted execution
  As an automation engineer
  I want renamed or moved response fields resolved at run time and failures explained
  So that API contract drift costs less maintenance

  Background:
    When I search drug labels by brand "ibuprofen" with a limit of 2
    Then the response status is 200

  Scenario: A brand name read through a legacy path is healed from the intent
    Then the "brand name" read through the legacy path "results[0].openfda.brandName" contains "ibuprofen"
    And 1 field path was healed in this scenario
    And the healed path for "brand name" was decided by Claude or the heuristic

  Scenario: Two legacy metadata paths are healed and the values still make sense
    Then the "result limit" read through the legacy path "meta.results.pageSize" equals "2"
    And the "result total" read through the legacy path "meta.results.totalCount" is a positive number
    And 2 field paths were healed in this scenario

  Scenario: A healed path is cached and reused instead of being healed again
    Then the "manufacturer name" read through the legacy path "results[0].openfda.manufacturer" is present
    And the "manufacturer name" read through the legacy path "results[0].openfda.manufacturer" is present
    And at most 1 field path was healed in this scenario
    And the heal cache holds a replacement for the path "results[0].openfda.manufacturer"
