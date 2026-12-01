Feature: Water production with a limited ice stockpile
  Scope: Game behavior.
  Purpose: Specifies agreed behavior for the first resource simulation stage.
  Rationale: Stock, production progress, and the effective time of ingredient shortages
  should agree across simulation engine implementations.
  The last prepayment uses the remaining ice and energy at minute 30.
  The recipe is short of both ingredients when it needs to fund its next unit at minute 36.

  Background:
    Given a planet is prepared with 6 units of ice and 0 units of water before production starts
    And its water plant produces 10 units of water per hour when fully supplied
    And each unit of water requires 1 unit of ice and 2 units of energy
    And the planet has 12 units of energy before production starts
    And energy storage has capacity for 12 units
    And water storage has capacity for 100 units
    And no other processes change these stocks
    And the simulation is initialized at minute 0

  Scenario: Initialization starts the first unit at minute 0
    Then at minute 0 the pool contains 5 units of ice and no water
    And the water plant has taken 2 units of energy from the pool
    And the first unit of water is in production
    When water production advances to minute 6
    Then the pool contains 1 unit of water

  Scenario: Repeating minute 0 preserves initialized water production
    When water production advances to minute 0
    Then at minute 0 the pool contains 5 units of ice and no water
    And the water plant has taken 2 units of energy from the pool
    And a unit of water is in production with 0 progress

  Scenario Outline: Water production stops after using the available ice - checkpoints <checkpoints>
    When water production advances through minutes "<checkpoints>"
    Then the pool contains 6 units of water and no ice
    And the water plant has taken 12 units of energy from the pool
    And the water plant is no longer producing

    Examples:
      | checkpoints    |
      | 60             |
      | 30, 33, 36, 60 |

  Scenario: The last water unit retains progress across checkpoints and finishes without more ice
    When water production advances to minute 30
    Then the pool contains 5 units of water and no ice
    And a unit of water is in production with 0 progress
    When water production advances to minute 33
    Then the pool contains 5 units of water and no ice
    And a unit of water is in production with 0.5 progress
    When water production advances to minute 36
    Then the pool contains 6 units of water and no ice
    And the water plant is no longer producing
    When water production advances to minute 60
    Then the pool contains 6 units of water and no ice
    And the water plant is no longer producing

  Scenario: Repeating minute 0 emits no events
    When water production advances to minute 0
    Then the advance emits no events

  Scenario Outline: The water recipe shortage has the same effective time across checkpoints <checkpoints>
    When water production advances through minutes "<checkpoints>"
    Then the audit records exactly one water recipe shortage at minute 36 with both ice and energy missing

    Examples:
      | checkpoints    |
      | 60             |
      | 30, 33, 36, 60 |

  Scenario: The water recipe shortage belongs to the advance that reaches it
    When water production advances to minute 30
    Then the advance emits no ingredient shortage for the water recipe
    And the advance prepays the final water unit at minute 30
    When water production advances to minute 33
    Then the advance emits no ingredient shortage for the water recipe
    When water production advances to minute 36
    Then the final water unit completes at minute 36
    And the advance emits exactly one water recipe shortage at minute 36 with both ice and energy missing
    When water production advances to minute 36
    Then the advance emits no events
    When water production advances to minute 60
    Then the advance emits no ingredient shortage for the water recipe
