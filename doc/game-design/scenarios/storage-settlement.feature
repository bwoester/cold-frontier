@pending @issue-107
Feature: Storage capacity reconciles shared stock after eligible boundary claims
  Accepted target. Fixtures do not assume any particular headquarters or
  building catalog. All deliveries are authorized, all other prerequisites
  hold, and no unrelated claims or flows occur unless specified.

  Scenario Outline: Delivered ice may be retained by same-time activated storage
    Given opening ice capacity and stock are both zero
    And a delivery transfers 5 ice at second 60
    And an independently funded store of capacity 10 completes at second 60
    And the store <activation> its activation checks
    When the colony advances through seconds "<checkpoints>"
    Then the delivery transfers 5 ice exactly once at second 60
    And final ice capacity is <capacity> and stock is <stock>
    And aggregate ice loss is <lost> at that boundary

    Examples:
      | activation | checkpoints | capacity | stock | lost |
      | passes     | 60          | 10       | 5     | 0    |
      | passes     | 59,60,60    | 10       | 5     | 0    |
      | fails      | 60          | 0        | 0     | 5    |
      | fails      | 59,60,60    | 0        | 0     | 5    |

  Scenario: Delivered ice can fund activation of its own store
    Given opening ice capacity and stock are both zero
    And a delivery transfers 5 ice at second 60
    And a store providing 10 ice capacity completes at second 60
    And the store requires discrete ice upkeep of 1 unit per hour with no paid coverage
    When the colony settles second 60
    Then the store operates with 1 paid ice coverage
    And final ice capacity is 10 and spendable ice stock is 4
    And no ice is lost and no elapsed work occurs at the boundary

  Scenario: A supported recipe binds a delivered unit without any ice storage
    Given ice capacity and stock remain zero
    And a delivery transfers 1 ice at second 60
    And an eligible recipe requires 1 discrete ice per operation
    And all other inputs and capacity support positive work after second 60
    When the colony settles second 60
    Then the recipe has one funded operation at zero progress
    And final spendable ice stock and ice loss are both zero
    And a repeated observation or restore at second 60 does not bind or deliver again

  Scenario: Losing the last store does not prevent an eligible instantaneous claim
    Given the colony has 5 ice and capacity 10
    And its last ice store shuts down at second 60
    And an eligible recipe can begin supported work with 2 discrete ice at second 60
    When the colony settles second 60
    Then the recipe has bound 2 ice and has zero progress
    And final ice capacity and spendable stock are zero
    And aggregate ice loss is 3 at second 60

  Scenario: Continuous zero-capacity flow cannot serve a consumer
    Given water capacity and stock remain zero
    And independent supported production supplies 5 water per hour
    And a continuous water consumer could otherwise use 5 water per hour
    When the colony advances for one hour
    Then gross water production and aggregate water loss are both 5
    And actual water supplied to the consumer and final stock are both zero
    And subdividing the interval does not change those amounts

  Scenario: Gross credits and instantaneous claims share stock before aggregate overflow
    Given the colony has 90 ice in capacity 100
    And extraction earns 5 ice at second 60
    And two authorized deliveries A and B transfer 10 and 5 ice at second 60 respectively
    And an eligible recipe binds 4 ice at second 60
    When the colony settles second 60
    Then gross extraction is 5 and deliveries A and B transfer 10 and 5 respectively
    And the recipe has bound 4 ice
    And final stock is 100 and aggregate ice loss is 6
    And neither consumption nor loss is allocated to particular incoming units
    And direct and subdivided advancement, restore and repeated observations agree on the gross movements and final balance

  Scenario: Same-time earned output can use newly activated capacity
    Given the colony has 90 ice in capacity 100
    And a recipe earns 15 discrete ice at second 60
    And an eligible store adds 20 ice capacity at second 60
    When the colony settles second 60
    Then final capacity is 120 and stock is 105
    And gross recipe output is 15 and aggregate ice loss is zero

  Scenario: Future production cannot supply its own collapsed loop
    Given a collapsed water and energy production loop has no usable stock or independent supply
    And the loop requires continuous water and energy to produce energy and water respectively
    When the colony evaluates the loop at an effective boundary
    Then neither process creates work or resources by assuming future output
    And repeated evaluation of that boundary does not activate the loop
