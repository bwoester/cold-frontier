@economy-core @issue-30 @issue-74 @issue-95
Feature: Residents receive available water continuously
  These fixtures hold resident demand fixed to isolate service timing.
  They specify no population curve or minimum viable population.

  Background:
    Given 200 residents need 1 water per 50 residents per hour and have first claim on water
    And an independent source supplies 2 water per hour continuously
    And water storage is sufficient and positive
    And no other process changes the water balance

  Scenario: Stock covers the deficit until the exact exhaustion time
    Given the colony has 1 water at minute 0
    When the colony reaches minute 15
    Then the residents have received 1 water and 0.5 water remains
    When it reaches minute 30
    Then all 2 water demanded so far have been served and stock is empty
    And a shortfall begins at minute 30 for subsequent elapsed time
    When it reaches minute 45
    Then residents have received 2.5 water in total and missed 0.5 water
    And direct and restored observations agree across minute 30

  Scenario: Actual coverage recovers as soon as sufficient supply resumes
    Given water stock is empty at minute 0
    When the independent source increases to 4 water per hour at minute 15
    Then residents have received 0.5 of the 1 water demanded so far
    And the shortage ends at minute 15 for subsequent elapsed time
    When the colony reaches minute 30
    Then residents have received 1.5 water in total and stock remains empty
    And direct and restored observations agree across minute 15
