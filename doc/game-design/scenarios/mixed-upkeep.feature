@economy-core @issue-106
Feature: Mixed fixed upkeep funds supported colony operation
  Accepted target rules. All rates, facility names and resources in the fixtures
  are illustrative. Storage is sufficient and positive, resident demand is
  covered, and other eligibility conditions hold unless stated otherwise.
  Paid discrete coverage is separate from spendable stock.

  Scenario Outline: Continuous upkeep stops at actual exhaustion, not a whole-unit charge
    Given a facility needs 10 energy per hour and independent supply provides <supply> energy per hour
    And opening energy stock is <stock> with no other claims
    When the colony evaluates operation at minute 0 and advances to minute <time>
    Then the facility is <state> and energy stock is <remaining>
    And actual energy consumed by the facility is <consumed>
    And any shutdown takes effect at minute <shutdown>
    And direct and subdivided advancement and repeated observations agree on those outcomes

    Examples:
      | supply | stock | time | state    | remaining | consumed | shutdown |
      | 8      | 1     | 15   | active   | 0.5       | 2.5      | none     |
      | 8      | 1     | 30   | disabled | 0         | 5        | 30       |
      | 10     | 0     | 60   | active   | 0         | 10       | none     |
      | 8      | 0     | 0    | disabled | 0         | 0        | 0        |

  Scenario: Two facilities share one discrete prepaid unit
    Given two eligible facilities each require 1 discrete iron per hour
    And opening iron stock is 3 with no paid coverage
    When the colony settles opening operation
    Then both facilities operate with 2 spendable iron and 1 paid iron coverage
    When the colony reaches minute 30
    Then both operate with 1 spendable iron and 1 paid iron coverage
    When the colony reaches minute 60
    Then both operate with 0 spendable iron and 1 paid iron coverage
    When the colony reaches minute 90
    Then both facilities are disabled with 0 spendable iron and 0 paid iron coverage
    And no arrears or additional work arise from the failed renewal
    And direct and subdivided advancement agree on funding and shutdown times

  Scenario: Paid coverage follows the changed aggregate demand
    Given two eligible facilities each require 1 discrete iron per hour
    And one iron has been prepaid at minute 0 with one further iron in stock
    When one facility is destroyed at minute 15
    Then paid iron coverage is 0.5 and spendable iron is 1
    When the colony reaches minute 30
    Then paid iron coverage is 0.25 and spendable iron is 1
    When the colony reaches minute 45
    Then the remaining facility operates with 1 paid iron coverage and 0 spendable iron

  Scenario: Paid coverage survives destruction of every contributor
    Given a facility requires 2 discrete iron per hour
    And one iron has been prepaid at minute 0 with no further iron in stock
    When the facility is destroyed at minute 6
    Then paid iron coverage is 0.8 and spendable iron is 0
    When the colony reaches minute 60 with no applicable upkeep demand
    Then paid iron coverage is still 0.8 and spendable iron is 0
    When an otherwise eligible replacement with the same upkeep activates at minute 60
    Then it operates without another discrete debit
    When the colony reaches minute 84 without replenishment
    Then paid iron coverage is 0 and the replacement shuts down without arrears
    And restoring the settled idle state and applying the same replacement yields the same outcomes

  Scenario: Mixed upkeep cannot commit a discrete unit for an unsupported operation
    Given a facility needs 2 discrete iron and 10 continuous energy per hour
    And opening stock is 1 iron and 0 energy with no paid coverage or independent energy supply
    When the colony evaluates activation
    Then the facility is disabled and the iron remains spendable
    And no paid coverage or production has been created

  Scenario: Mixed upkeep preserves paid coverage when continuous support fails
    Given a facility needs 2 discrete iron and 10 continuous energy per hour
    And opening stock is 1 iron and 1 energy with no paid coverage or other supply
    When the colony settles opening operation
    Then the facility operates with 1 paid iron coverage and 0 spendable iron
    When the colony reaches minute 6
    Then the facility shuts down with 0 energy and 0.8 paid iron coverage
    And actual energy consumed is 1 with no arrears
    When independent energy supply of 10 per hour begins at minute 486
    And its scheduled automatic recovery is evaluated at that instant
    Then the facility operates with 0.8 paid iron coverage without another iron debit
    When the colony reaches minute 510
    Then the facility shuts down on exhausted iron coverage
    And no further iron or energy upkeep accrues for the disabled facility
    And repeated observations and settled restore do not duplicate payment or recovery

  Scenario: A failed pooled funding assessment commits nothing before selection
    Given A requires positive discrete iron upkeep, B positive discrete steel upkeep, and C both
    And there is 1 spendable iron and 0 steel with neither pool having paid coverage
    And the selection strategy returns a complete feasible result disabling B and C
    When the colony settles upkeep at the effective boundary
    Then the initial request for one iron and one steel fails without any new debit
    And the strategy is invoked once
    And A remains active with 1 paid iron coverage and 0 spendable iron
    And B and C provide no operating effects
    And no trial funding, elapsed operation or shutdown consequences occur before applying the selection

  Scenario: Shutdown selection must account for lost supply
    Given an operating plant produces 20 energy per hour from independent supported inputs and needs 5 energy upkeep per hour
    And two operating consumers each need 10 energy upkeep per hour and produce no energy
    And energy stock is exhausted
    When the strategy determines a complete feasible operating selection
    Then it returns in one invocation
    And actual supported energy supply covers the entire remaining upkeep rate
    And selecting only the plant for shutdown is not a valid result
    And no trial changes affect stock or operating state

  Scenario Outline: New and recovering facilities may compete with incumbents
    Given an active facility and an otherwise eligible <candidate> each need 10 energy per hour
    And independent supply is 10 energy per hour with empty stock
    And the configured valid strategy chooses to retain only the candidate
    When the colony settles the activation attempt
    Then the incumbent is disabled and the candidate becomes active at that effective time
    And no extra continuous payment or work is created by the boundary
    And the incumbent cannot automatically retry at that same instant

    Examples:
      | candidate              |
      | newly completed facility |
      | due recovery candidate  |

  Scenario Outline: Simultaneous retries use water already available at the boundary
    Given a disabled solar-powered pump and a disabled water-cooled generator are due at hour 8
    When solar supplies the pump and <water> water is delivered at that exact hour
    Then the pump recovers and the generator is <state> at hour 8
    And at hour 16 both operate and the generator has recovered exactly once

    Examples:
      | water | state     |
      | 0     | disabled  |
      | 1     | operating |

  @issue-187
  Scenario Outline: Destruction and partial recovery preserve separate retry times
    Given 1000 identical mines each need 1 energy per hour and only 880 can operate at opening
    And the supply falls to 800 per hour at hour 1
    Then 800 mines operate, 120 retry at hour 8 and 80 retry at hour 9
    When one <target> mine is destroyed at hour 2 and supply matches remaining operation
    Then <active> mines operate, <due> retry at hour 8 and 80 retry at hour 9
    When supply for 50 additional mines arrives at hour 8 and the strategy restarts that many
    Then <running> mines operate, 80 retry at hour 9 and <failed> retry at hour 16
    And restoring before the first retry gives the same payments and outcomes

    Examples:
      | target          | active | due | running | failed |
      | operating       |    799 | 120 |     849 |     70 |
      | due at hour 8   |    800 | 119 |     850 |     69 |
