@pending @issue-105
Feature: Extraction and recipe quantities settle according to each resource definition
  These accepted examples specify the target economy. Rates and names in the
  fixtures are illustrative. All storage capacities are sufficient and positive.

  Scenario Outline: A mixed recipe keeps its funded work when a continuous input runs out
    Given a pooled recipe can perform 10 operations per hour
    And each operation takes 1 discrete <package>, 2 discrete <parts> and 2 continuous <input>
    And each operation yields 1 discrete <product> and 2 continuous <output>
    And the colony has exactly 1 <package>, 2 <parts> and 1 <input>, with neither output in stock
    And the facilities are eligible throughout and no other work or demand draws from stock
    When supported work starts at minute 0
    Then the 1 <package> and both <parts> have been committed and the 1 <input> is still in stock
    When the colony reaches minute 3
    Then the operation is half complete with 0 <input>, 0 <product> and 1 <output> in stock
    When it reaches minute 9 without further supply
    Then progress and all five stock balances are unchanged
    When 1 more <input> becomes available at minute 9
    Then the same funded operation resumes at half progress with 1 <input> in stock
    And restoring a settled save from the pause and applying that same supply produces the same resumption
    When the colony reaches minute 12
    Then exactly one operation has completed and no second operation is funded
    And stock contains 0 <package>, 0 <parts>, 0 <input>, 1 <product> and 2 <output>
    And restoring the settled state and observing minute 12 again leaves these balances and completion count unchanged

    Examples:
      | package | parts  | input  | product | output  |
      | ice     | steel  | energy | iron    | water   |
      | pellet  | sleeve | charge | insert  | coolant |

  Scenario Outline: A blocked operation commits no part of its discrete bill
    Given an operation needs 1 discrete ice, 2 discrete steel and a continuous energy input
    And the pool has 1 ice, <steel> steel and <energy> energy
    And no other supply exists and the facilities are otherwise ready
    When the pool evaluates a start
    Then all stocks are unchanged and there is no funded operation

    Examples:
      | steel | energy |
      | 1     | 2      |
      | 2     | 0      |

  Scenario Outline: A player order at a completion boundary sees accrued flow before discrete settlement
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

  Scenario Outline: A whole-unit purchase uses exact stock from pooled continuous extraction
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

  @issue-108
  Scenario: Chemical elements accrue as spendable fractional stock
    Given an eligible extractor supplies 1 chemical element per hour
    And opening chemical stock is zero with sufficient storage
    And no other claim or supply changes that stock
    When the colony advances for 30 minutes
    Then exactly 0.5 chemical elements are spendable stock
    And no unfinished discrete extraction unit is required
    And subdividing the interval or restoring the settled state preserves the balance

  @issue-108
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
