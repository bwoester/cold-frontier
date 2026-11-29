Feature: Buildings accrue a pooled colony upkeep bill
  Scope: Game behavior.
  Purpose: Specifies and verifies payment, shortage, and completion timing.
  Rationale: Operating facilities accrue each resource together and whole amounts due at one time form a single bill.

  Scenario: A building completes with empty stock and no charge
    Given the phase fixture has opening stock "-" and these facilities
      | type          | state  | build seconds | upkeep/hour | output/hour |
      | ENERGY_STORAGE | queued | 1             | ENERGY=3600 | -           |
    When the colony advances through game seconds "1"
    Then phase facility 1 is OPERATING
    And phase stock contains 0 ENERGY
    And the colony phase audit is
      | kind                   | second | subject | amounts | eligible |
      | CONSTRUCTION_COMPLETED | 1      | 1       | -       | -        |
      | FACILITY_OPERATIONAL   | 1      | 1       | -       | -        |

  Scenario: Staggered completions contribute only from their completion times
    Given the phase fixture has opening stock "ENERGY=4" and these facilities
      | type           | state  | build seconds | upkeep/hour | output/hour |
      | ENERGY_STORAGE | queued | 1             | ENERGY=1800 | -           |
      | OBSERVATORY    | queued | 5             | ENERGY=1800 | -           |
    When the colony advances through game seconds "7"
    Then phase facility 1 is OPERATING
    And phase facility 2 is OPERATING
    And phase stock contains 1 ENERGY
    And the colony phase audit is
      | kind                   | second | subject | amounts  | eligible |
      | CONSTRUCTION_COMPLETED | 1      | 1       | -        | -        |
      | FACILITY_OPERATIONAL   | 1      | 1       | -        | -        |
      | UPKEEP_PAID            | 3      | -       | ENERGY=1 | ENERGY=4 |
      | UPKEEP_PAID            | 5      | -       | ENERGY=1 | ENERGY=3 |
      | CONSTRUCTION_COMPLETED | 7      | 2       | -        | -        |
      | UPKEEP_PAID            | 7      | -       | ENERGY=1 | ENERGY=2 |
      | FACILITY_OPERATIONAL   | 7      | 2       | -        | -        |
    When the colony advances through game seconds "8"
    Then phase stock contains 0 ENERGY

  Scenario: A failed multi-resource bill retains eligible stock and fractional carry
    Given the phase fixture has opening stock "VV4A=1" and these facilities
      | type        | state     | build seconds | upkeep/hour                      | output/hour |
      | OBSERVATORY | operating | 1             | ENERGY=3600,VV4A=3600,WATER=1800 | -           |
    When the colony advances through game seconds "1,3"
    Then phase facility 1 is SHUT_DOWN
    And phase stock contains 1 VV4A
    And phase upkeep retains "1/2" of WATER
    And phase upkeep retains "0/1" of ENERGY
    And the colony phase audit is
      | kind             | second | subject | amounts         | eligible        |
      | UPKEEP_SHORTFALL | 1      | -       | ENERGY=1,VV4A=1 | ENERGY=0,VV4A=1 |
      | SHUTDOWN         | 1      | 1       | -               | -               |

  Scenario: A newly completed building can be selected for shutdown
    Given the phase fixture has opening stock "-" and these facilities
      | type           | state     | build seconds | upkeep/hour | output/hour |
      | IRON_MINE      | operating | 1             | ENERGY=3600 | IRON=3600   |
      | OBSERVATORY    | queued    | 1             | ENERGY=3600 | -           |
    When the colony advances through game seconds "1"
    Then phase facility 1 is OPERATING
    And phase facility 2 is SHUT_DOWN
    And phase stock contains 1 IRON
    And the colony phase audit is
      | kind                   | second | subject | amounts  | eligible |
      | PRODUCTION             | 1      | -       | IRON=1   | -        |
      | CONSTRUCTION_COMPLETED | 1      | 2       | -        | -        |
      | UPKEEP_SHORTFALL       | 1      | -       | ENERGY=1 | ENERGY=0 |
      | SHUTDOWN               | 1      | 2       | -        | -        |

  @pending @issue-53
  Scenario: Research resumes from retained progress after its facility returns to operation
    Given a supplied research facility has accrued 10 research points on the active topic
    When the facility shuts down at a pooled energy shortage
    Then its research contribution stops and the topic retains 10 research points
    When the facility resumes operation under its research recovery rules
    Then its contribution continues from the recovery time using the retained progress

  @pending @issue-53
  Scenario: A selected orbital shipyard descends and retains ship construction progress
    Given two shipyards are operational in orbit and the newer yard has a ship order at 40 percent
    When a pooled fuel bill fails and the strategy selects the newer yard
    Then the newer yard starts a controlled descent and pauses its order at 40 percent
    And the older yard stays in orbit
    When fuel returns and no player orders an ascent
    Then the grounded yard accrues no orbital upkeep and its ship order stays paused
