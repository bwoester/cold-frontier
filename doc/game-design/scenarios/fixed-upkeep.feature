Feature: Buildings accrue a pooled colony upkeep bill
  Current prototype regression. The engine pools whole amounts into one bill. The accepted target uses continuous actual upkeep and pooled discrete prepayment; see mixed-upkeep.feature. Bound scenarios below intentionally retain the previous implementation expectations.

  Scenario: A building completes with empty stock and no charge
    Given the phase fixture has opening stock "-" and these facilities
      | type          | state  | build seconds | upkeep/hour | output/hour |
      | ENERGY_STORAGE | queued | 1             | ENERGY=3600 | -           |
    When the colony advances through game seconds "1"
    Then phase colony has 1 operating buildings of type ENERGY_STORAGE
    And phase stock contains 0 ENERGY
    And the colony phase audit is
      | kind                   | second | subject | amounts | eligible |
      | CONSTRUCTION_COMPLETED | 1      | ENERGY_STORAGE | -       | -        |
      | FACILITY_OPERATIONAL   | 1      | ENERGY_STORAGE | -       | -        |

  Scenario: Staggered completions contribute only from their completion times
    Given the phase fixture has opening stock "ENERGY=4" and these facilities
      | type           | state  | build seconds | upkeep/hour | output/hour |
      | ENERGY_STORAGE | queued | 1             | ENERGY=1800 | -           |
      | OBSERVATORY    | queued | 5             | ENERGY=1800 | -           |
    When the colony advances through game seconds "7"
    Then phase colony has 1 operating buildings of type ENERGY_STORAGE
    And phase colony has 1 operating buildings of type OBSERVATORY
    And phase stock contains 1 ENERGY
    And the colony phase audit is
      | kind                   | second | subject | amounts  | eligible |
      | CONSTRUCTION_COMPLETED | 1      | ENERGY_STORAGE | -        | -        |
      | FACILITY_OPERATIONAL   | 1      | ENERGY_STORAGE | -        | -        |
      | UPKEEP_PAID            | 3      | -       | ENERGY=1 | ENERGY=4 |
      | UPKEEP_PAID            | 5      | -       | ENERGY=1 | ENERGY=3 |
      | CONSTRUCTION_COMPLETED | 7      | OBSERVATORY    | -        | -        |
      | UPKEEP_PAID            | 7      | -       | ENERGY=1 | ENERGY=2 |
      | FACILITY_OPERATIONAL   | 7      | OBSERVATORY    | -        | -        |
    When the colony advances through game seconds "8"
    Then phase stock contains 0 ENERGY

  Scenario: A failed multi-resource bill retains eligible stock and fractional carry
    Given the phase fixture has opening stock "VV4A=1" and these facilities
      | type        | state     | build seconds | upkeep/hour                      | output/hour |
      | OBSERVATORY | operating | 1             | ENERGY=3600,VV4A=3600,WATER=1800 | -           |
    When the colony advances through game seconds "1,3"
    Then phase colony has 1 shut-down buildings of type OBSERVATORY
    And phase stock contains 1 VV4A
    And phase upkeep retains "1/2" of WATER
    And phase upkeep retains "0/1" of ENERGY
    And the colony phase audit is
      | kind             | second | subject | amounts         | eligible        |
      | UPKEEP_SHORTFALL | 1      | -       | ENERGY=1,VV4A=1 | ENERGY=0,VV4A=1 |
      | SHUTDOWN         | 1      | OBSERVATORY    | -               | -               |

  Scenario: A newly completed building can be selected for shutdown
    Given the phase fixture has opening stock "-" and these facilities
      | type           | state     | build seconds | upkeep/hour | output/hour | storage |
      | IRON_MINE      | operating | 1             | ENERGY=3600 | IRON=3600   | -       |
      | OBSERVATORY    | queued    | 1             | ENERGY=3600 | -           | ICE=20  |
    When the colony advances through game seconds "1"
    Then phase colony has 1 operating buildings of type IRON_MINE
    And phase colony has 1 completed buildings of type OBSERVATORY
    And phase colony has 1 shut-down buildings of type OBSERVATORY
    And phase storage capacity is 0 ICE
    And phase stock contains 1 IRON
    And the colony phase audit is
      | kind                   | second | subject     | amounts  | eligible | produced/accepted/lost |
      | PRODUCTION             | 1      | test-planet | IRON=1   | -        | IRON=1/1/0             |
      | CONSTRUCTION_COMPLETED | 1      | OBSERVATORY | -        | -        | -                      |
      | UPKEEP_SHORTFALL       | 1      | -           | ENERGY=1 | ENERGY=0 | -                      |
      | SHUTDOWN               | 1      | OBSERVATORY | -        | -        | -                      |

  Scenario: Ordinary storage shutdown discards excess stock immediately
    Given the phase fixture has opening stock "ICE=180,IRON=500" and these facilities
      | type           | state     | build seconds | upkeep/hour | output/hour | storage |
      | CITY_CENTER    | operating | 1             | -           | -           | ICE=100 |
      | ENERGY_STORAGE | operating | 1             | ENERGY=3600 | -           | ICE=100 |
    When the colony advances through game seconds "1,1"
    Then phase storage capacity is 100 ICE
    And phase stock contains 100 ICE
    And phase stock contains 500 IRON
    And phase colony has 1 completed buildings of type ENERGY_STORAGE
    And phase colony has 1 shut-down buildings of type ENERGY_STORAGE
    And the colony phase audit is
      | kind                     | second | subject        | amounts  | eligible | previous capacity |
      | UPKEEP_SHORTFALL         | 1      | -              | ENERGY=1 | ENERGY=0 | -                 |
      | SHUTDOWN                 | 1      | ENERGY_STORAGE | -        | -        | -                 |
      | STORAGE_CAPACITY_CHANGED | 1      | ENERGY_STORAGE | ICE=100  | -        | ICE=200           |
      | STORAGE_LOST             | 1      | ENERGY_STORAGE | ICE=80   | -        | -                 |

  Scenario Outline: Same-time activation of replacement storage cannot recover discarded stock
    Given the phase fixture has opening stock "ICE=180" and these facilities
      | type            | state     | build seconds | upkeep/hour | output/hour | storage |
      | CITY_CENTER     | operating | 1             | -           | -           | ICE=100 |
      | ENERGY_STORAGE  | operating | 1             | ENERGY=3600 | -           | ICE=100 |
      | CIVILIAN_BUNKER | queued    | 1             | -           | -           | ICE=100 |
    When the colony advances through game seconds "<checkpoints>"
    Then phase storage capacity is 200 ICE
    And phase stock contains 100 ICE
    And phase colony has 1 shut-down buildings of type ENERGY_STORAGE
    And phase colony has 1 operating buildings of type CIVILIAN_BUNKER
    And the colony phase audit is
      | kind                     | second | subject         | amounts  | eligible | previous capacity |
      | CONSTRUCTION_COMPLETED   | 1      | CIVILIAN_BUNKER | -        | -        | -                 |
      | UPKEEP_SHORTFALL         | 1      | -               | ENERGY=1 | ENERGY=0 | -                 |
      | SHUTDOWN                 | 1      | ENERGY_STORAGE  | -        | -        | -                 |
      | STORAGE_CAPACITY_CHANGED | 1      | ENERGY_STORAGE  | ICE=100  | -        | ICE=200           |
      | STORAGE_LOST             | 1      | ENERGY_STORAGE  | ICE=80   | -        | -                 |
      | FACILITY_OPERATIONAL     | 1      | CIVILIAN_BUNKER | -        | -        | -                 |
      | STORAGE_CAPACITY_CHANGED | 1      | CIVILIAN_BUNKER | ICE=200  | -        | ICE=100           |

    Examples:
      | checkpoints   |
      | 1             |
      | 0.25,0.75,1,1 |

  @pending @issue-72
  Scenario: Research resumes from retained progress after its facility returns to operation
    Given a supplied research facility has accrued 10 research points on the active topic
    When the facility shuts down at a pooled energy shortage
    Then its research contribution stops and the topic retains 10 research points
    When the facility resumes operation under its research recovery rules
    Then its contribution continues from the recovery time using the retained progress

  @pending @issue-73
  Scenario: A selected orbital shipyard descends and retains ship construction progress
    # Provisional design example: assumes pooled shipbuilding, which is not yet decided.
    # Revisit with #73 before binding; not an accepted specification of shipbuilding.
    Given two shipyards are operational in orbit and their shared ship order is at 40 percent
    When a pooled fuel bill fails and the strategy selects the newer yard
    Then the newer yard starts a controlled descent
    And the shared order retains its 40 percent progress
    And the older yard stays in orbit and contributes to the shared order at the reduced rate
    When fuel returns and no player orders an ascent
    Then the grounded yard accrues no orbital upkeep and contributes no shipbuilding capacity
