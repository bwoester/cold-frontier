# IceWars encyclopedia

Explore historical IceWars through the German wiki, from a colony’s first mine
to a fleet at war. [Cold Frontier has its own rules](../../game-design/overview.md).

> **Start here · [From Eisen to Stahl](scenarios/iron-and-steel.md)**
>
> How many mines keep a steelworks running? Start with the
> [Kleine Eisenmine](buildings/kleine-eisenmine.md), then
> [compare the two layouts](analyses/steel-at-scale.md).

| I want to…     | Start here                                                                                              |
| -------------- | ------------------------------------------------------------------------------------------------------- |
| Look up a name | [Buildings](buildings/README.md) · [Resources](resources/README.md) · [Research](research/README.md)    |
| Explore rules  | [Mechanics](mechanics/README.md) · [Browse by topic](#explore-by-topic)                                 |
| Compare        | [Scenarios](scenarios/README.md) · [Analyses](analyses/README.md) · [Strategies](opening-strategies.md) |
| Read stories   | [History and lore](#history-and-lore) · [Player language](player-shorthand.md)                          |
| Check a claim  | [Evidence and progress](#follow-the-evidence)                                                           |

## Did you know?

- The large mine could supply enough iron. Could it [unlock a steelworks on its own](mechanics/steelworks.md#which-prerequisite-counts)?
- How did strawberries become jam? [Decode the alternative resource names](resources/stahl.md#from-strawberries-to-jam).
- The joke changed. The bonus stayed. [Meet the Planetarer Supercomputer](planetary-supercomputer.md#the-changing-joke).

## Explore by topic

The object indexes start with the steel chain. The wider investigations below
also cover buildings, ships and technologies that have no separate entry yet.

### Life on a planet

- **Production** · [Resource types](resource-quantities.md) · [Production buildings](production-buildings.md) · [Robotermining](robot-mining.md) · [Ice density](ice-extraction.md) · [Conversion](conversion.md)
- **Supply** · [Storage](storage.md) · [Production display](production-display.md) · [Shortages](shortages.md) · [Drinking water](water-shortage.md)
- **Society** · [Housing and jobs](population.md) · [Growth](population-growth.md) · [Taxes](taxes.md) · [Strikes](strikes.md) · [Government](government.md)

### Building and discovery

- **Construction** · [Orders](construction-orders.md) · [Unlocks](building-unlocks.md) · [Queues and prices](construction-modifiers.md) · [Baufreiminuten](construction-minutes.md)
- **Research** · [Progress](research.md) · [Laboratories](research-laboratories.md) · [Output](research-output.md) · [Catch-up](research-penalty.md) · [Outside support](research-support.md) · [Supercomputer](planetary-supercomputer.md)
- **Specialisation** · [Genetics](genetics.md) · [Permanent choices](genetic-unlocks.md) · [Artifacts](artifacts.md)

### New worlds and trade

- **Exploration** · [Scouting](scouting.md) · [Planet survey](planet-survey.md) · [Terraforming](site-changes.md) · [Colony ships](colony-ships.md) · [Settlement](colonisation.md)
- **Exchange** · [Trade orders](trade-orders.md) · [Market limits](trade-storage.md) · [Freight](freight.md) · [Transporters](transporters.md) · [Massdriver](massdriver.md)
- **Bases** · [Deployment](base-deployment.md) · [Services](base-services.md) · [Resupply](base-transfer.md)

### Ships and combat

- **Shipyards** · [Orders](ship-orders.md) · [Queues](ship-queue.md) · [Orbital recovery](orbital-recovery.md) · [Ship roles](ship-roles.md) · [Manta](manta.md) · [Nightcrawler](nightcrawler.md)
- **Fleets** · [Command](fleet-control.md) · [Flight and recall](flight.md) · [Detection](fleet-warning.md) · [Stationing](stationing.md)
- **Battle** · [Combat roles](combat-roles.md) · [Defence](defence.md) · [Raids](raids.md) · [Loot](raid-stock.md) · [Blockades](blockades.md)
- **Bombing** · [Interception](bombing.md) · [Damage](bomb-damage.md) · [Rebuilding](bomb-recovery.md)

### Playing together

- **The account** · [First steps](player-help.md) · [Overview](colony-overview.md) · [Profile](player-settings.md) · [Messages](message-folders.md) · [Sitters](account-access.md) · [Ranking](highscore.md)
- **Alliances** · [Rights](alliance-rights.md) · [Treasury](alliance-treasury.md) · [Research funding](alliance-support.md)
- **Diplomacy** · [Pacts](diplomacy.md) · [Newspapers](diplomatic-reports.md) · [War and peace](war-declarations.md)

### History and lore

[Round chronicles](round-history.md) · [Pirates and aliens](non-player-actors.md) ·
[Seasonal events](events.md) · [The changing wiki](wiki-navigation.md)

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
  supported. Separate [capture, edit and effective round](research-penalty.md#how-strong-is-the-dating).
  A final-round edit might record a change or just commentary.

[Historical sources](../README.md) · [Building selection](../../../tooling/README.md) ·
[Adoption discussions](https://github.com/bwoester/cold-frontier/issues/193)
