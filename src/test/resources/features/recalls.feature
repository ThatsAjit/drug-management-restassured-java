@recalls
Feature: Drug recalls
  openFDA's enforcement reports list drug recalls with their classification, status and
  reason. A pharmacist uses them to pull affected stock off the shelves.

  Scenario: Class I recalls are all Class I and carry a recall number
    When I search drug recalls for classification "Class I" with a limit of 5
    Then the response status is 200
    And the response matches the schema "recall-search.json"
    And 5 results are returned
    And every recall has the classification "Class I"
    And every recall number has the form D-nnnn-yyyy

  Scenario: Recalls can be counted by classification
    When I count drug recalls by "classification"
    Then the response status is 200
    And the count results are sorted by count, highest first
    And the count terms include:
      | Class I   |
      | Class II  |
      | Class III |

  Scenario: Recalls can be counted by status
    When I count drug recalls by "status"
    Then the response status is 200
    And the count terms include:
      | Ongoing    |
      | Terminated |
      | Completed  |

  Scenario: Recalls reported in a date window fall inside it
    When I search drug recalls reported between "20240101" and "20240131" with a limit of 10
    Then the response status is 200
    And every recall was reported between "20240101" and "20240131"

  Scenario: Classification and status filters combine
    When I search drug recalls for classification "Class I" and status "Ongoing" with a limit of 10
    Then the response status is 200
    And every recall has the classification "Class I"
    And every recall has the status "Ongoing"

  Scenario: The newest recalls come first when sorted by report date
    When I search drug recalls for classification "Class II" newest first with a limit of 10
    Then the response status is 200
    And the recalls are ordered by report date, newest first

  Scenario: A recall can be fetched by its recall number
    When I look up the drug recall "D-1178-2018"
    Then the response status is 200
    And the response contains the fields:
      | results[0].recall_number  | D-1178-2018                     |
      | results[0].recalling_firm | Westminster Pharmaceuticals LLC |
      | results[0].classification | Class I                         |
    And the response has the fields:
      | results[0].reason_for_recall    |
      | results[0].product_description  |
      | results[0].distribution_pattern |
      | results[0].voluntary_mandated   |

  Scenario: A recalling firm with no recalls returns 404
    When I search drug recalls by the recalling firm "Zzqqxx Pharma"
    Then the response status is 404
    And the error code is "NOT_FOUND"
