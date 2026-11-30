Feature: Colony phases share stock at the same effective time
  Scope: Game behavior.
  Purpose: Verifies eligibility and ordered audit outcomes with different advance subdivisions.
  Rationale: Settling earned output before demand preserves residents' priority and lets surviving work start immediately.

  Scenario Outline: Earned output can satisfy residents, upkeep, and a recipe start at the same time
    Given the phase fixture has opening stock "ICE=1,IRON=1" and these facilities
      | type              | state     | build seconds | upkeep/hour | output/hour |
      | SOLAR_POWER_PLANT | operating | 1             | -           | ENERGY=3600 |
      | OBSERVATORY       | operating | 1             | ENERGY=3600 | -           |
      | ENERGY_STORAGE    | queued    | 1             | -           | -           |
    And recipe "water" processes 3600 units per hour from "ICE=1" into "WATER=1"
    And recipe "steel" processes 3600 units per hour from "IRON=1" into "STEEL=1"
    And recipe "assembly" processes 3600 units per hour from "STEEL=1" into "VV4A=1"
    And recipe "cooling" processes 3600 units per hour from "WATER=1" into "ICE=1"
    And residents need 1 water at phase second 1
    When the colony advances through game seconds "<checkpoints>"
    Then phase stock contains 0 WATER
    And phase stock contains 0 ENERGY
    And phase stock contains 0 STEEL
    And phase colony has 1 operating buildings of type ENERGY_STORAGE
    And phase recipe "assembly" has progress "0/1"
    And phase recipe "cooling" has progress "unfunded"
    And the colony phase audit is
      | kind                   | second | subject  | amounts  | eligible |
      | RECIPE_STARTED         | 0      | steel    | IRON=1   | -        |
      | RECIPE_STARTED         | 0      | water    | ICE=1    | -        |
      | RECIPE_SHORTFALL       | 0      | assembly | STEEL=1  | STEEL=0  |
      | RECIPE_SHORTFALL       | 0      | cooling  | WATER=1  | WATER=0  |
      | PRODUCTION             | 1      | -        | ENERGY=1 | -        |
      | RECIPE_COMPLETED       | 1      | steel    | STEEL=1  | -        |
      | RECIPE_COMPLETED       | 1      | water    | WATER=1  | -        |
      | CONSTRUCTION_COMPLETED | 1      | ENERGY_STORAGE | -        | -        |
      | DRINKING_WATER         | 1      | -        | WATER=1  | WATER=1  |
      | UPKEEP_PAID            | 1      | -        | ENERGY=1 | ENERGY=1 |
      | FACILITY_OPERATIONAL   | 1      | ENERGY_STORAGE | -        | -        |
      | RECIPE_STARTED         | 1      | assembly | STEEL=1  | -        |
      | RECIPE_SHORTFALL       | 1      | steel    | IRON=1   | IRON=0   |
      | RECIPE_SHORTFALL       | 1      | water    | ICE=1    | ICE=0    |

    Examples:
      | checkpoints     |
      | 1               |
      | 0,0.25,0.75,1,1 |

  @pending @issue-64
  Scenario: Starting research cannot use an unlock that becomes available later at the same time
    Given a research facility completes when a pooled bill is due
    And a player action at the same time requires its research unlock
    When the colony processes that time
    Then the action cannot use the unlock
    And the topic becomes available after settlement only if the facility stays supplied
