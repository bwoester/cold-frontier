@issue-130
Feature: Ordinary recipes share continuous inputs after priority claims
  Scope: Game behavior
  Purpose: Specify expected resource sharing and upkeep checks for the initial policy in #130.
  Rationale: A facility claims its upkeep resource directly. Residents can also need priority
    for the inputs to drinking-water production. See "Sharing resources between upkeep and recipes" in economy.md.

  Each example starts at minute 0 and uses joint progressive filling.
  All stores have positive, sufficient capacity.
  Unless specified, stocks are empty and there are no other claims, supplies or changes.
  The named recipes are eligible and funded, with enough discrete ingredients throughout.
  All rates are per game hour. Unspecified products go into separate stores.

  @pending
  Scenario: Fixed upkeep takes priority over recipes drawing the same resource
    Given independent supply of 5 energy per hour and fixed upkeep of 2 energy per hour
    And two pools need 4 and 2 energy per hour respectively at full capacity
    When the colony advances one hour
    Then fixed upkeep has consumed 2 energy
    And both pools have worked at half capacity, consuming 2 and 1 energy respectively
    And the energy store is empty

  @pending
  Scenario: Water limits two pools and the third can use the remaining energy
    Given independent supplies of 30 energy and 10 water per hour
    And the full hourly input requirements are
      | pool | energy | water |
      | A    | 20     | 10    |
      | B    | 20     | 20    |
      | C    | 20     | 0     |
    When the colony advances one hour
    Then A and B have worked at 1/3 capacity and C at 5/6 capacity
    And the pools have consumed 30 energy and 10 water in total

  @pending
  Scenario: A fixed cooling claim gives the pump no special claim on energy
    Given independent supply of 2 energy per hour and no residents
    And a pump converts 1 energy to 1 water at up to 2 water per hour
    And a workshop recipe requests 2 energy per hour
    And a facility needs 2 water per hour as fixed upkeep
    When the colony assesses all three buildings at minute 0
    Then the pump would produce 1 water per hour and the operating set fails the cooling check
    When the colony assesses the same set without the workshop from the same opening state
    Then the pump would produce 2 water per hour and full cooling is supported
    And neither trial has changed stock, work, paid coverage or building state

  @pending
  Scenario: An industrial expansion exhausts the cooling buffer of a running plant
    Given an operating plant supplies 4 energy per hour for fixed upkeep of 2 water per hour
    And a waterworks converts 1 energy to 1 water at up to 4 water per hour
    And there are no residents and 1/3 water in stock
    And a second workshop joins the same recipe pool at minute 0, raising its full demand from 4 to 8 energy per hour
    And the test selection removes only the second workshop when full cooling fails
    When the colony advances to minute 60 directly and separately with a restore at minute 30
    Then the waterworks produces 4/3 water per hour until stock reaches zero at minute 30
    And only the second workshop shuts down at minute 30
    And the waterworks supplies 2 water per hour from that instant
    And the plant has consumed 2 water and supplied 4 energy over the hour
    And direct advancement and restore at minute 30 give the same result and shutdown time

  @pending
  Scenario: The water reserve delays priority for drinking until its exact exhaustion
    Given 100 residents need 2 water per hour and have 1 water stored
    And independent supply is 4 energy per hour
    And the waterworks needs 4 energy per hour to make 2 water per hour at full capacity
    And the steel recipe needs 2 energy per hour at full capacity
    When the colony advances to minute 90
    Then ordinary work has produced 2 water and residents have consumed 3 water
    And the priority decision records ordinary supply of 4/3 water per hour and a shortfall of 2/3 water per hour
    And the water store is empty and all 4 energy per hour now go to the waterworks
    When the colony advances another 30 minutes
    Then residents have received 4 water in total with no unmet demand
    And the steel recipe has used 2 energy in total and its building remains active

  @pending
  Scenario Outline: An oversized waterworks shares energy without changing rates on observation
    Given 100 residents need 2 water per hour and have <stored> water stored
    And independent supply is 4 energy per hour
    And a waterworks converts 1 energy to 1 water at up to 4 water per hour
    And an industrial recipe requests 8 energy per hour
    And both recipes have only continuous inputs and outputs
    And the test policy protects drinking as a minimum share of full waterworks capacity
    And supply in the second half hour is <supply> energy per hour with no event if unchanged
    When the colony advances to minute 60 directly and separately with a restore at minute 30
    Then protection first applies at minute <start>
    And residents have received 2 water with no unmet demand
    And the waterworks and industry have used <pump> and <industry> energy respectively
    And <left> water remains in stock
    And a single advance and a run restored at minute 30 agree on total movements and final state

    Examples:
      | stored | supply | start | pump | industry | left |
      | 0      | 4      | 0     | 2    | 2        | 0    |
      | 1/2    | 4      | 45    | 3/2  | 5/2      | 0    |
      | 0      | 9      | 0     | 5/2  | 4        | 1/2  |
