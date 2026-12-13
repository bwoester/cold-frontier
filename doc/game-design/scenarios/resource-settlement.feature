@issue-105
Feature: Extraction and recipe quantities settle according to each resource definition
  These accepted examples specify the target economy. Rates and names in the
  fixtures are illustrative. All storage capacities are sufficient and positive.

  @economy-core
  Scenario Outline: A mixed recipe keeps its funded work when <input> runs out
    Given a pooled recipe can perform 10 operations per hour
    And each operation takes 1 discrete <package>, 2 discrete <parts> and 2 continuous <input>
    And each operation yields 1 discrete <product> and 2 continuous <output>
    And the colony has exactly 1 <package>, 2 <parts> and 1 <input>, with neither output in stock
    And the facilities are eligible throughout and no other work or demand draws from stock
    When the colony settles its opening at minute 0
    Then the 1 <package> and both <parts> have been committed and the 1 <input> is still in stock
    When the colony reaches minute 3
    Then the operation is half complete with 0 <input>, 0 <product> and 1 <output> in stock
    When it reaches minute 8 without further supply
    Then progress and all five stock balances are unchanged
    When 1 more <input> becomes available at minute 9
    Then the same funded operation resumes at half progress with 1 <input> in stock
    And restoring the settled state at minute 8 with the same supply due at minute 9 produces the same resumption
    When the colony reaches minute 12
    Then exactly one operation has completed and no second operation is funded
    And stock contains 0 <package>, 0 <parts>, 0 <input>, 1 <product> and 2 <output>
    And restoring the settled state and observing minute 12 again leaves these balances and completion count unchanged

    Examples:
      | package | parts  | input  | product | output  |
      | ice     | steel  | energy | iron    | water   |
      | pellet  | sleeve | charge | insert  | brine   |

  @economy-core
  Scenario: An incomplete discrete bill leaves all ingredients in stock
    Given an eligible pool needs 1 discrete ice, 2 discrete steel and 2 continuous energy per operation
    And the colony holds 1 ice, 1 steel and 2 energy
    When the colony evaluates recipe funding
    Then all stocks are unchanged and there is no funded operation

  @economy-core
  Scenario: A funded operation waits for energy at zero progress
    Given an operationally eligible waterworks can perform 10 operations per hour
    And each operation takes 1 discrete ice and 2 continuous energy and yields 1 continuous water
    And the colony opens with 1 ice, 0 energy and 0 water
    And independent energy supply of 20 per hour is due to begin at minute 9
    When the colony settles its opening at minute 0
    Then the operation is funded with zero progress and spendable ice stock is zero
    And no energy has been used and no water has been produced
    When the colony reaches minute 9
    Then the same funded operation still has zero progress
    And no energy has been used and no water has been produced
    When the colony reaches minute 12
    Then the operation is half complete with exactly 1 energy used and 0.5 water produced
    And the discrete bill has been paid exactly once
    And a direct advance and a subdivided advance with restore at minute 3 and repeated observations agree on funding, progress and movements

  @economy-core
  Scenario: The next operation can be funded when completion exhausts energy
    Given an operationally eligible waterworks can perform 10 operations per hour
    And each operation takes 1 discrete ice and 2 continuous energy and yields 1 continuous water
    And the colony opens with 2 ice and 2 energy and receives no further inputs
    When the colony reaches minute 6
    Then exactly one operation has completed and produced 1 water
    And the next operation is funded at zero progress with no spendable ice or energy left
    When the colony reaches minute 12
    Then the funded operation still has zero progress and the waterworks has produced no further water

  @economy-core
  Scenario: A funding strategy can choose a recipe that must wait
    Given two operationally eligible recipe pools A and B each need 1 discrete ice per operation
    And A also needs continuous energy while B requires no other ingredient
    And the colony has exactly 1 ice and no energy or energy supply
    And the fixture uses a deterministic funding strategy that orders A before B
    When the colony settles its opening
    Then A has one funded operation at zero progress and B has no funded operation
    And spendable ice stock is zero
    When the colony advances for one hour without further supply
    Then neither pool has progressed or produced any output
    And the ice remains committed to A

  @issue-130 @pending
  Scenario Outline: Distinct recipes draw energy concurrently from shared colony stock
    Given a waterworks can process 2 operations per hour, each using 1 ice and 2 energy to produce 1 water
    And a steelworks can process 2 operations per hour, each using 1 iron and 1 energy to produce 1 steel
    And ice, iron and steel are discrete while energy and water are continuous
    And both pools are eligible with no prior progress or commitments
    And the colony starts with 2 ice, 2 iron, <stored> energy, no water and no steel
    And energy capacity is 6 and independent energy supply is <supply> per hour
    And there are no other claims, inputs or capacity changes
    When the colony settles both pools at minute 0
    Then each pool commits its own discrete ingredient and energy stock is still <stored>
    When the colony advances through minutes "<checkpoints>"
    Then the waterworks has consumed <waterDraw> energy and produced <water> water
    And the steelworks has consumed <steelDraw> energy and completed <steel> steel
    And shared energy stock is <remaining> with zero energy loss

    Examples:
      | stored | supply | checkpoints | waterDraw | steelDraw | water | steel | remaining |
      | 6      | 0      | 30          | 2         | 1         | 1     | 1     | 3         |
      | 6      | 0      | 60          | 4         | 2         | 2     | 2     | 0         |
      | 6      | 0      | 15,30,60    | 4         | 2         | 2     | 2     | 0         |
      | 3      | 0      | 30,60       | 2         | 1         | 1     | 1     | 0         |
      | 2      | 4      | 60          | 4         | 2         | 2     | 2     | 0         |
      | 0      | 6      | 60          | 4         | 2         | 2     | 2     | 0         |

  @economy-core
  Scenario Outline: A player order at second <time> sees accrued flow before discrete settlement
    Given a funded operation starts at second 0 and takes exactly 60 seconds
    And it earns 1 continuous water and 1 discrete iron per operation
    And no previous output, further operation or competing use exists
    And an otherwise valid order costs exactly 1 iron
    When that order takes effect at second <time>
    Then the player phase sees <accrued> water already earned and <visible> iron available
    And the order is <result>
    When the colony advances through second 61
    Then final stock is 1 water and <iron> iron
    And the operation completed once at second 60 regardless of intermediate observations

    Examples:
      | time | accrued | visible | result   | iron |
      | 59   | 59/60   | 0       | rejected | 1    |
      | 60   | 1       | 0       | rejected | 1    |
      | 61   | 1       | 1       | accepted | 0    |

  @economy-core
  Scenario Outline: A whole-unit purchase uses exact pooled stock at second <time>
    Given the fixture defines "brine" as a synthetic resource with continuous settlement
    And two operating extractors each supply 18 brine per hour from second 0
    And the colony opens with zero brine and has no competing claims or storage losses
    And the fixture permits ordering one part at a price of exactly 1 brine
    When an otherwise eligible order for one part takes effect at second <time>
    Then exactly <available> brine is available to the order
    And the order is <result> and leaves exactly <remaining> brine at that instant
    And observing that instant again leaves the stock and order outcome unchanged

    Examples:
      | time | available | result   | remaining |
      | 99   | 0.99      | rejected | 0.99      |
      | 100  | 1         | accepted | 0         |
      | 101  | 1.01      | accepted | 0.01      |

  @issue-108 @economy-core
  Scenario: Chemical elements accrue as spendable fractional stock
    Given an eligible extractor supplies 1 chemical element per hour
    And opening chemical stock is zero with sufficient storage
    And no other claim or supply changes that stock
    When the colony reaches minute 20
    Then exactly 1/3 chemical elements are spendable stock
    And no unfinished discrete extraction unit is required
    When the colony reaches minute 30
    Then exactly 0.5 chemical elements are spendable stock
    And subdividing the interval or restoring the settled state preserves the balance

  @issue-108
  @pending
  Scenario Outline: Player cargo quantities are whole units against actual stock
    Given a colony holds 10.75 water in spendable stock
    And a fleet can load at least 11 water
    And all other loading requirements hold
    When the player requests a load of <requested> water
    Then the request is <outcome>
    And the colony retains <remaining> water and the fleet receives <loaded> water

    Examples:
      | requested | outcome            | remaining | loaded |
      | 10        | accepted           | 0.75      | 10     |
      | 10.5      | invalid quantity   | 10.75     | 0      |
      | 11        | insufficient stock | 10.75     | 0      |
