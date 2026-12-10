@events
Feature: Adverse event reports (openFDA)
  As a pharmacovigilance integrator
  I want adverse event reports and reaction counts for a drug
  So that safety dashboards show real FAERS data

  Scenario: Reports for a drug name that drug and carry reactions
    When I fetch adverse event reports for "ibuprofen" with a limit of 3
    Then the response status is 200
    And 3 results are returned
    And every report names "ibuprofen" among its drugs
    And the first report has a receive date and at least one reaction
    And the response matches the schema "event-search.json"

  Scenario: Serious reports can be filtered
    When I fetch serious adverse event reports for "ibuprofen" with a limit of 5
    Then the response status is 200
    And every report is flagged serious

  Scenario: Reports can be counted by reaction, most frequent first
    When I count adverse event reports for "ibuprofen" by reaction
    Then the response status is 200
    And every count result has a term and a positive count
    And the count results are sorted by count, highest first

  Scenario: An unknown drug has no reports
    When I fetch adverse event reports for "zzqqxxnotadrug" with a limit of 1
    Then the response status is 404
    And the error code is "NOT_FOUND"
