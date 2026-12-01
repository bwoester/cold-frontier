Feature: Water production restarts when all inputs are available
  Scope: Game behavior.
  Purpose: Specifies input withdrawal and automatic restart after an energy shortage.
  Rationale: A plant starts a unit only when it can take all required inputs together.

  Scenario: The water plant leaves ice in the pool until enough energy is available
    Given a planet is prepared with 2 units of ice and 0 units of water before production starts
    And its water plant produces 10 units of water per hour when fully supplied
    And each unit of water requires 1 unit of ice and 2 units of energy
    And the planet has 3 units of energy before production starts
    And energy storage has capacity for 3 units
    And water storage has capacity for 100 units
    And an operational power plant produces 6 units of energy per hour with 0.1 units of retained energy production at minute 0
    And the simulation is initialized at minute 0
    When water production advances to minute 6
    Then the pool contains 1 unit of water, 1 unit of ice and 1 unit of energy
    And the water plant is no longer producing
    When water production advances to minute 8 and second 59
    Then the pool contains 1 unit of water, 1 unit of ice and 1 unit of energy
    And the water plant is no longer producing
    When water production advances to minute 9
    Then the pool contains 1 unit of water, 0 units of ice and 0 units of energy
    And a unit of water is in production with 0 progress
    When water production advances to minute 14 and second 59
    Then the pool contains 1 unit of water
    And a unit of water is in production
    When water production advances to minute 15
    Then the pool contains 2 units of water, 0 units of ice and 0 units of energy
    And the water plant is no longer producing

  Scenario: A shortage episode remains open until the recipe successfully starts
    Given a colony starts at minute 0 with 0 water and no processing in progress
    And the water recipe requires 1 ice and 2 energy per whole unit of water
    And water storage has capacity for 100 units
    And the colony has 1 operational water plant at game second 0
    And each plant can process 1800 water units per hour and requires 3600 energy per hour as fixed upkeep
    And another plant completes at game second 2 with its costs already paid
    And the pool contains 0 ice and 0 energy before processing starts
    And the colony receives 1 ice and 0 energy at game second 0.5
    And the colony receives 0 ice and 4 energy at game second 2.5
    When water processing attempts to start at minute 0
    Then the operation reports one recipe shortage at game second 0 with 0 ice and 0 energy eligible
    When the simulation advances through game seconds "0.5"
    Then the pool contains 1 ice and 0 energy
    And the operation reports no recipe shortage
    When the simulation advances through game seconds "1"
    Then exactly 1 plant has shut down
    And exactly 0 plants remain operational
    And the operation reports no recipe shortage
    When the simulation advances through game seconds "2"
    Then exactly 1 plant remains operational
    And the pool contains 1 ice and 0 energy
    And the operation reports no recipe shortage
    And the first recipe shortage still records game second 0 with 0 ice and 0 energy eligible
    When the simulation advances through game seconds "2.5"
    Then the pool contains 0 ice and 2 energy
    And exactly 1 ice and 2 energy have been taken for processing in total
    And water processing is "running"
    And the operation reports no recipe shortage
    When the simulation advances through game seconds "4.5"
    Then exactly 1 whole water unit is available
    And the operation reports one recipe shortage at game second 4.5 with 0 ice and 0 energy eligible
    And the audit contains exactly 2 water recipe shortage events
    And the first recipe shortage still records game second 0 with 0 ice and 0 energy eligible
