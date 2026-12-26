# IceWars encyclopedia

Explore historical IceWars through the German wiki, from a colony’s first mine
to a fleet at war. [Cold Frontier has its own rules](../../game-design/overview.md).

> **Start here · [From Eisen to Stahl](scenarios/iron-and-steel.md)**
>
> How many mines keep a steelworks running? Start with the
> [Kleine Eisenmine](buildings/kleine-eisenmine.md), then
> [compare the two layouts](analyses/steel-at-scale.md).

| I want to…      | Start here                                                                                               |
| --------------- | -------------------------------------------------------------------------------------------------------- |
| Look up a name  | [Buildings](buildings/README.md) · [Resources](resources/README.md) · [Research](research/README.md)     |
| Equip a fleet   | [Ships](ships/README.md) · [Defences](defences/README.md)                                                |
| Pick a site     | [Planet types](planet-types/README.md) · [Features](features/README.md)                                  |
| Shape a colony  | [Governments](governments/README.md) · [Genetics](genetics/README.md) · [Artifacts](artifacts/README.md) |
| Learn the rules | [Mechanics](mechanics/README.md) · [Browse by topic](#explore-by-topic)                                  |
| Try a decision  | [Scenarios](scenarios/README.md) · [Analyses](analyses/README.md) · [Strategies](strategies/README.md)   |
| Read stories    | [History](history/README.md) · [Lore](lore/README.md) · [Player language](analyses/player-shorthand.md)  |
| Check a claim   | [Evidence and progress](#follow-the-evidence)                                                            |

## Did you know?

- Why do the power bills disagree? [Check the Wasserwerk](buildings/wasserwerk.md) and try both readings.
- The large mine could supply enough iron. Could it [unlock a steelworks on its own](mechanics/steelworks.md#which-prerequisite-counts)?
- How did strawberries become jam? [Decode the alternative resource names](resources/stahl.md#from-strawberries-to-jam).
- The joke changed. The bonus stayed. [Meet the Planetarer Supercomputer](buildings/planetary-supercomputer.md#the-changing-joke).

## Explore by topic

Names lead to the properties documented so far. Look for **Context** to see
a rule or comparison in use. **Referenced by** lists mentions, including
alternatives and disputed accounts. Only the cited text can establish a
requirement. Coverage of the historical game is incomplete.

### Life on a planet

- **Can the colony run on empty?** [Generate power](mechanics/power-generation.md) · [Try a cold start](scenarios/cold-start.md) · [Check who gets water](mechanics/water-shortage.md)
- **Why did work stop?** [Read the warnings](mechanics/production-display.md) · [Check the stores](mechanics/storage.md) · [Follow a strike](mechanics/strikes.md)

### Building and discovery

- **Can an order wait?** [Queue a building](mechanics/construction-orders.md) · [Spend Baufreiminuten](mechanics/construction-minutes.md) · [Compare ship orders](scenarios/ship-queue.md)
- **Can a latecomer catch up?** [Start research](mechanics/research.md) · [Check the discount](mechanics/research-penalty.md) · [Test outside help](scenarios/research-support.md)

### New worlds and trade

- **Which world is worth the trip?** [Read a survey](analyses/planet-survey.md) · [Compare two sites](scenarios/mining-race.md) · [Start a colony](mechanics/colonisation.md)
- **Will the goods arrive?** [Trade at a station](mechanics/trade-orders.md) · [Follow the shipment](mechanics/freight.md) · [Try a Massdriver](buildings/massdriver.md)

### Ships and combat

- **Can they see us coming?** [Choose a ship](analyses/ship-roles.md) · [Check the warning](mechanics/fleet-warning.md) · [Turn back](mechanics/flight.md#recall-has-three-different-meanings)
- **What survives a raid?** [Trace the loot](scenarios/raid-stock.md) · [Rescue a shipyard](scenarios/orbital-recovery.md) · [Check the blockade](mechanics/blockades.md)

### Playing together

- **Who can act for me?** [Give a sitter access](mechanics/sitters.md) · [Take leave](mechanics/vacation.md) · [Check inactivity](mechanics/inactivity.md)
- **What can allies do?** [Join an alliance](mechanics/alliance-rights.md) · [Support a specialist](scenarios/alliance-support.md) · [Test a pact](mechanics/diplomacy.md)

### History and lore

[Date a round](history/round-history.md) · [Read the captain's log](lore/captains-log.md) ·
[Investigate the pirates](analyses/non-player-actors.md) · [Follow the changing wiki](history/wiki-navigation.md)

## Follow the evidence

1. **Find a passage.** Follow a claim's footnote. In [sources.csv](sources.csv)
   search for the full Q label in `q_v1` or the stable S key in `source`.
   Download as UTF-8 if GitHub truncates the preview. The row gives the request,
   public replay, known revision and hashes. Replays can disappear.
2. **Read the original privately.** Q4103 Z14 means line 14 of the V2 text
   named by `text_sha256` after trimming surrounding newlines. Q3254 L58 means
   line 58 of the original HTML. Ranges include both ends, starting at one.
   Check the atlas, headings, links and emphasis against the matching structure
   and HTML. The owner retains the originals and both private v1 catalogs.
3. **Check progress.** Match `content` to the C key in [review.csv](review.csv).
   Q4103 and Q4922 share text but differ in markup. Check them separately.
   The [offline report](../../../tooling/icewars/README.md) gives current
   totals, exclusions, outstanding aspects and references. A mechanics review
   can be complete while an object inventory is still open.

[Investigation log and methods](https://github.com/bwoester/cold-frontier/issues/201) ·
[First import](https://github.com/bwoester/cold-frontier/issues/199) ·
[Wiki title inventory](../icewars-wiki.md) · [Source catalog](../icewars-catalog.md)

The title inventory precedes redirect resolution and exclusions. Its units
differ from the register's captures and reviewable states. The catalog also
covers other materials and earlier PDF reviews.

## Interpreting a historical claim

- **Observation** records what one witness shows. A wiki account of play
  remains testimony. Identify personal [recollections](../../game-design/icewars-references.md)
  separately by speaker and context.
- **Inference or calculation** states its assumptions. A link alone establishes
  no prerequisite. Check the alternatives to a hypothesis and what could
  distinguish them. Keep conflicts visible after review.
- **Dating** matters across all rounds. Prefer XII for comparison where
  supported. Separate [capture, edit and effective round](mechanics/research-penalty.md#how-strong-is-the-dating).
  A final-round edit might record a change or just commentary.

[Historical sources](../README.md) · [Building selection](../../../tooling/README.md) ·
[Adoption discussions](https://github.com/bwoester/cold-frontier/issues/193)
