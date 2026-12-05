@pending @issue-27
Feature: Delivery completion makes cargo available during earned-work settlement
  Scope: Game behavior.
  Purpose: Specifies when successfully unloaded cargo becomes available.
  Rationale: The economy rules distinguish an ongoing unloading operation from
  the completed transfer of cargo into the destination stockpile. Player actions
  precede delivery settlement; automatic supply and new recipe starts follow it.

  Scenario: Completed unloading transfers all cargo and excess stock is lost at settlement
    Given a transport is due to finish unloading 30 units of ice at minute 36
    And the destination can accept the delivery
    And the destination has room for exactly 10 more units of ice
    And no other process changes the destination ice stockpile through minute 37
    When the simulation advances to minute 36
    Then exactly 10 additional units of ice are available in the destination stockpile
    And none of the delivered ice remains aboard the transport
    And the delivery completion at minute 36 records 30 units transferred
    And the colony records aggregate ice overflow of 20 at minute 36
    When the simulation advances to minute 37
    Then the destination ice stockpile is unchanged

  Scenario: Ice delivered at the completion of a water unit can supply the next unit
    Given a water plant is due to finish its sixth unit of water at minute 36
    And the destination began the sixth operation with 5 water and has no ice left
    And each operation commits 1 ice and uses 2 energy in proportion to work
    And a transport is due to finish unloading 1 unit of ice into that stockpile at minute 36
    And the destination can accept the entire delivery
    And independent energy supply supports continuous work and water storage is sufficient
    And no player action changes those stocks at minute 36
    When the simulation advances to minute 36
    Then the stockpile contains 6 units of water and no ice
    And the seventh operation is funded with zero progress at minute 36
    And the advance emits no ingredient shortage for the water recipe

  Scenario: A player action cannot spend ice delivered later in the same game time
    Given a water plant is due to finish its sixth unit of water at minute 36
    And the destination began the sixth operation with 5 water and has no ice left
    And each operation commits 1 ice and uses 2 energy in proportion to work
    And a transport is due to finish unloading 1 unit of ice into that stockpile at minute 36
    And the destination can accept the entire delivery
    And independent energy supply supports continuous work and water storage is sufficient
    And a player action costing 1 unit of ice is due at minute 36
    And the player action meets all other requirements and does not affect the water plant
    When the simulation advances to minute 36
    Then the player action is rejected for insufficient ice
    And the stockpile contains 6 units of water and no ice
    And the seventh operation is funded with zero progress at minute 36
    And the advance emits no ingredient shortage for the water recipe

  Scenario Outline: A same-time player action frees storage before unloading settles
    Given the destination has 20 units of ice and capacity for 20 units
    And a transport is due to finish unloading 10 units of ice at minute 36
    And the destination is authorized to accept the delivery
    And a player action costing 10 units of ice is due at minute 36
    And the player action meets all other requirements
    And no other process changes the destination ice stockpile
    When the simulation advances through game minutes "<checkpoints>"
    Then the player action succeeds and consumes 10 units of ice
    And the destination ice stockpile contains 20 units
    And none of the delivered ice remains aboard the transport
    And exactly one delivery completion event at minute 36 records 10 units transferred
    And no aggregate ice overflow occurs

    Examples:
      | checkpoints |
      | 36          |
      | 35,36,36    |

  Scenario Outline: Cancelling unloading at or before completion leaves the cargo aboard
    Given a fleet is unloading 30 units of ice with completion due at minute 36
    And the destination has no ice and can accept the entire delivery
    And no other process changes the fleet cargo or destination ice stockpile
    When the player cancels unloading at minute <cancellation>
    And the simulation advances to minute 36
    Then all 30 units of ice remain aboard the fleet
    And the destination ice stockpile remains empty
    And no successful delivery completion event is emitted

    Examples:
      | cancellation |
      | 35           |
      | 36           |

  Scenario: Cancelling unloading after completion cannot undo the transfer
    Given a fleet is unloading 30 units of ice with completion due at minute 36
    And the destination has no ice and can accept the entire delivery
    And no other process changes the fleet cargo or destination ice stockpile
    When the simulation advances to minute 36
    And the player attempts to cancel unloading at minute 37
    And the simulation advances to minute 37
    Then the destination ice stockpile contains 30 units of ice
    And none of the delivered ice remains aboard the fleet
    And exactly one successful delivery completion event at minute 36 records 30 units transferred
    And no aggregate ice overflow occurs
