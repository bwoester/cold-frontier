@economy-core @issue-80
Feature: Actual mining depletes a shared planetary reserve down to its density floor
  These deposits and capacities are fixtures. Mines operate continuously between their effective changes.

  Scenario: The first ice funds water production between two public timestamps
    Given a full ice deposit of 100 at reference density 1, with floor reserve 20 and rated capacity 10 per hour
    And a one-minute water operation requires 1 ice and uses the colony's 2 energy
    And one-water orders are due at nanoseconds 423636363636 and 423636363637
    When mining advances directly through second 425
    Then the earlier order fails with exactly 164999999999/165000000000 water visible and the later order spends 1 water
    And one water operation has completed, paying 1 ice and 2 energy, and no stock remains
    And a checkpoint at second 390 holds the paid operation at progress 29/66 and recreates the same outcome

  Scenario Outline: The floor keeps producing into <storage> storage
    Given a full ice deposit of 4 at reference density 1, with floor reserve 5/2 and rated capacity 16 per hour
    And the colony opens with <initial> ice and <storage> ice storage
    When mining advances directly through second 1800
    Then the remaining deposit is 5/2 with 3/2 debited, 3 whole ice earned and 11/16 unfinished
    And the colony holds <held> ice and lost <lost> ice to overflow
    And observing the floor at minute 9 and restoring there preserves the final movements

    Examples:
      | storage   | initial | held | lost |
      | unlimited | 0       | 3    | 0    |
      | 2         | 0       | 2    | 1    |
      | 2         | 1       | 2    | 2    |
      | 2         | 2       | 2    | 3    |
      | 0         | 0       | 0    | 3    |

  Scenario: Capacity doubles at the first ice credit and the next funded start crosses the floor
    Given a full ice deposit of 4 at reference density 1, with floor reserve 5/2 and rated capacity 16 per hour
    And a one-minute water operation requires 2 ice and uses the colony's 2 energy
    And another mine rated at 16 per hour starts at second 300
    And orders cost 1 ice at second 300, 2 ice at second 564 and 1 water at second 624
    When mining advances directly through second 660
    Then the two ice orders see 0 and 1 ice and both fail, and the water order succeeds at completion
    And one water operation has completed, paying 2 ice and 2 energy, and no stock remains
    And the remaining deposit is 5/2 with 3/2 debited, 2 whole ice earned and 1/3 unfinished
    And splitting and restoring around activation, floor and funding preserves stock, paid work, withdrawals and order
