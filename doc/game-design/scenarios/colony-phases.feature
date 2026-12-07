Feature: Colony phases share stock at the same effective time
  Prototype phase and deferred gameplay cases. Bound credit, storage and bill expectations describe the current engine. See colony-phases.md for accepted phase visibility and final eligible capacity.

  Scenario Outline: Earned output can satisfy residents, upkeep, and a recipe start at the same time
    Given the phase fixture has opening stock "ICE=1,IRON=1" and these facilities
      | type              | state     | build seconds | upkeep/hour | output/hour | storage |
      | SOLAR_POWER_PLANT | operating | 1             | -           | ENERGY=3600 | ENERGY=1 |
      | OBSERVATORY       | operating | 1             | ENERGY=3600 | -           | -       |
      | ENERGY_STORAGE    | queued    | 1             | -           | -           | -       |
      | CITY_CENTER       | operating | 1             | -           | -           | WATER=1 |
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
      | kind                   | second | subject        | amounts  | eligible | produced/accepted/lost |
      | RECIPE_STARTED         | 0      | steel          | IRON=1   | -        | -                      |
      | RECIPE_STARTED         | 0      | water          | ICE=1    | -        | -                      |
      | RECIPE_SHORTFALL       | 0      | assembly       | STEEL=1  | STEEL=0  | -                      |
      | RECIPE_SHORTFALL       | 0      | cooling        | WATER=1  | WATER=0  | -                      |
      | PRODUCTION             | 1      | test-planet    | ENERGY=1 | -        | ENERGY=1/1/0           |
      | RECIPE_COMPLETED       | 1      | steel          | STEEL=1  | -        | STEEL=1/1/0            |
      | RECIPE_COMPLETED       | 1      | water          | WATER=1  | -        | WATER=1/1/0            |
      | CONSTRUCTION_COMPLETED | 1      | ENERGY_STORAGE | -        | -        | -                      |
      | DRINKING_WATER         | 1      | -              | WATER=1  | WATER=1  | -                      |
      | UPKEEP_PAID            | 1      | -              | ENERGY=1 | ENERGY=1 | -                      |
      | FACILITY_OPERATIONAL   | 1      | ENERGY_STORAGE | -        | -        | -                      |
      | RECIPE_STARTED         | 1      | assembly       | STEEL=1  | -        | -                      |
      | RECIPE_SHORTFALL       | 1      | steel          | IRON=1   | IRON=0   | -                      |
      | RECIPE_SHORTFALL       | 1      | water          | ICE=1    | ICE=0    | -                      |

    Examples:
      | checkpoints     |
      | 1               |
      | 0,0.25,0.75,1,1 |

  Scenario Outline: Earned recipe output cannot use storage from a facility completing at the same time
    Given the phase fixture has opening stock "ICE=90,IRON=2" and these facilities
      | type           | state     | build seconds | upkeep/hour | output/hour | storage |
      | CITY_CENTER    | operating | 1             | -           | -           | ICE=100 |
      | ENERGY_STORAGE | queued    | 1             | -           | -           | ICE=20  |
    And recipe "ice" processes 3600 units per hour from "IRON=1" into "ICE=15"
    When the colony advances through game seconds "<boundary>"
    Then phase stock contains 100 ICE
    And phase storage capacity is 120 ICE
    And the colony phase audit is
      | kind                     | second | subject        | amounts | eligible | previous capacity | produced/accepted/lost |
      | RECIPE_STARTED           | 0      | ice            | IRON=1  | -        | -                 | -                      |
      | RECIPE_COMPLETED         | 1      | ice            | ICE=10  | -        | -                 | ICE=15/10/5            |
      | CONSTRUCTION_COMPLETED   | 1      | ENERGY_STORAGE | -       | -        | -                 | -                      |
      | FACILITY_OPERATIONAL     | 1      | ENERGY_STORAGE | -       | -        | -                 | -                      |
      | STORAGE_CAPACITY_CHANGED | 1      | ENERGY_STORAGE | ICE=120 | -        | ICE=100           | -                      |
      | RECIPE_STARTED           | 1      | ice            | IRON=1  | -        | -                 | -                      |
    When the colony advances through game seconds "<later>"
    Then phase stock contains 115 ICE

    Examples:
      | boundary     | later    |
      | 1            | 2        |
      | 0.25,0.75,1,1 | 1.5,2,2 |

  Scenario Outline: Simultaneous credits fill storage in extraction and recipe order
    Given the phase fixture has opening stock "ICE=90,IRON=2" and these facilities
      | type        | state     | build seconds | upkeep/hour | output/hour | storage |
      | CITY_CENTER | operating | 1             | -           | -           | ICE=100 |
      | IRON_MINE   | operating | 1             | -           | ICE=3600    | -       |
    And recipe "z-ice" processes 3600 units per hour from "IRON=1" into "ICE=7"
    And recipe "a-ice" processes 3600 units per hour from "IRON=1" into "ICE=7"
    When the colony advances through game seconds "<checkpoints>"
    Then phase stock contains 100 ICE
    And the colony phase audit is
      | kind             | second | subject     | amounts | eligible | produced/accepted/lost |
      | RECIPE_STARTED   | 0      | a-ice       | IRON=1  | -        | -                      |
      | RECIPE_STARTED   | 0      | z-ice       | IRON=1  | -        | -                      |
      | PRODUCTION       | 1      | test-planet | ICE=1   | -        | ICE=1/1/0              |
      | RECIPE_COMPLETED | 1      | a-ice       | ICE=7   | -        | ICE=7/7/0              |
      | RECIPE_COMPLETED | 1      | z-ice       | ICE=2   | -        | ICE=7/2/5              |
      | RECIPE_SHORTFALL | 1      | a-ice       | IRON=1  | IRON=0   | -                      |
      | RECIPE_SHORTFALL | 1      | z-ice       | IRON=1  | IRON=0   | -                      |

    Examples:
      | checkpoints |
      | 1           |
      | 0.25,0.5,1,1 |

  @pending @issue-72
  Scenario: Starting research cannot use an unlock that becomes available later at the same time
    Given a research facility completes when a pooled bill is due
    And a player action at the same time requires its research unlock
    When the colony processes that time
    Then the action cannot use the unlock
    And the topic becomes available after settlement only if the facility stays supplied

  @economy-core @issue-107
  Scenario Outline: Ice retained when the replacement store activates at second <activation>
    Given two operating stores each provide 100 ice capacity and the colony has 180 ice
    And one store shuts down at second 60 while the other stays operational
    And a replacement providing 100 ice capacity qualifies for activation at second <activation>
    And there are no other stock or capacity changes
    When the colony settles second 60
    Then final eligible capacity is <capacity> and ice stock is <stock> at second 60
    And <lost> ice has been lost at that boundary
    When the colony advances through second 61
    Then final eligible capacity is 200, ice stock is <stock> and total ice lost is <lost>
    And a single advance across both boundaries gives the same loss and effective time if any

    Examples:
      | activation | capacity | stock | lost |
      | 60         | 200      | 180   | 0    |
      | 61         | 100      | 100   | 80   |
