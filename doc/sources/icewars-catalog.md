---
status: in-progress
type: source-catalog
---
# IceWars Materials – Source Catalog and Progress

**Original Drive inventory checked on 2026-11-01.** Private storage references stay with the owner.

The aim is to preserve and analyze earlier work in the repository with traceable origins. A mention in conversation or a Drive link is only a starting point. Historical IceWars data, community material, and earlier project redesigns retain their individual provenance. Cold Frontier’s accepted classifications are in the [resource settlement catalog](../game-design/economy.md#resource-settlement-catalog). Legacy identifiers and trade data do not determine settlement.

## Reading and Updating Progress

Track analysis, documentation, and archiving independently:

| Area | Status and meaning |
| --- | --- |
| Analysis | **Open:** Content unreviewed. **Skimmed:** Overview only. **Partial:** Selected aspects analyzed. **Read:** Content or data structure read, with domain questions potentially open. **Complete:** All relevant content analyzed or excluded with a rationale. |
| Documentation | **Listed:** Inventory only. **Initial findings:** Findings recorded here. **Partially incorporated:** Selected content also documented in topic pages. **Complete:** Relevant content documented in the repository with provenance and open questions. |
| Repository archive | **Open:** No standalone copy in the repository. **Partial:** Only some material archived. **Archived:** Original or suitable export stored with provenance and an integrity check. **Excluded:** Rationale agreed and recorded. |

**Current status.** 23 files in the original Drive inventory; five additional archived wiki articles and their CDX discovery index reviewed separately below. No source has been marked as fully analyzed, fully documented, or archived in the repository. Selected Tech Tree and extraction spreadsheet findings are documented. The [unit catalog](icewars-ships.md) reconstructs the resource mapping and all 64 entries of the ship cost XML. The [research matrix](icewars-ship-research.md) records 38 name-based diagram matches and 26 open matches. A common game version remains unclear. Use the table below to track individual sources.

As work continues, update the affected rows, result links, and next steps. Add newly found files without reassigning existing IDs. Record the reason for excluding a source and keep it in the inventory.

## Inventory

“Drive modified” is storage metadata. Creation date, IceWars round, and game version require separate evidence. IW, RD, and UNK identify sources.

| ID     | Source                                                  | Drive modified | Origin                      | Analysis | Documentation          | Repository archive | Findings and remaining work                                                                                                                                                                                                                                                                                             |
| ------ | ------------------------------------------------------- | -------------- | --------------------------- | -------- | ---------------------- | ------------------ | ----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| IW-01  | Resource Definitions XML (`ressourcen.xml`)             | 2014-05-04     | Official, per project owner | Read     | Partially incorporated | Open               | All ten resources mapped in the [unit catalog](icewars-ships.md). Semantics and game version remain open. See the [drinking-water evidence](../game-design/icewars-references.md#drinking-water-and-population).                                                                                                        |
| IW-02  | Trading Rates XML (`handelskurse.xml`)                  | 2014-05-04     | Official, per project owner | Read     | Initial findings       | Open               | Prices, availability flags, and fees reviewed. Dynamic pricing and export context remain open.                                                                                                                                                                                                                          |
| IW-03  | Ship Costs XML (`schiffkosten.xml`)                     | 2014-05-04     | Official, per project owner | Read     | Partially incorporated | Open               | [All 64 entries with costs](icewars-ships.md). The [research matrix](icewars-ship-research.md) covers all IDs, including 38 with diagram matches. Field semantics and common version remain open.                                                                                                                       |
| IW-04  | evo0.png                                                | 2025-04-04     | Community reference         | Skimmed  | Initial findings       | Open               | Starting technologies are visible. Series assignment and game version remain unknown.                                                                                                                                                                                                                                   |
| IW-05  | evo1.png                                                | 2014-05-04     | Community reference         | Partial  | Partially incorporated | Open               | Series A1. Readable unit links and the terraforming building field are documented separately in the [research mapping](icewars-ship-research.md). Other mechanics remain open.                                                                                                                                          |
| IW-06  | evo2.png                                                | 2014-05-04     | Community reference         | Partial  | Partially incorporated | Open               | Series A2. Additional match for Artefaktsammelbasis Alpha, including earlier research and building fields. See the [research mapping](icewars-ship-research.md).                                                                                                                                                        |
| IW-07  | evo3.png                                                | 2014-05-04     | Community reference         | Skimmed  | Listed                 | Open               | Overview only. Low resolution (312 × 229).                                                                                                                                                                                                                                                                              |
| IW-08  | evo4.png                                                | 2014-05-04     | Community reference         | Skimmed  | Listed                 | Open               | Overview only. Low resolution (350 × 194).                                                                                                                                                                                                                                                                              |
| IW-09  | evo5.png                                                | 2014-05-04     | Community reference         | Skimmed  | Listed                 | Open               | Overview only. Low resolution (388 × 232).                                                                                                                                                                                                                                                                              |
| IW-10  | evo7.png                                                | 2014-05-04     | Community reference         | Skimmed  | Listed                 | Open               | Overview only. Low resolution (372 × 298).                                                                                                                                                                                                                                                                              |
| IW-11  | IceWars-Techtree-Evo1.png                               | 2025-04-04     | Community reference         | Partial  | Partially incorporated | Open               | Series B1. Unit nodes and prerequisites in the [research matrix](icewars-ship-research.md). The mine under Robotik is an iron mine. Other mechanics have yet to be fully reviewed.                                                                                                                                      |
| IW-12  | IceWars-Techtree-Evo2.png                               | 2025-04-04     | Community reference         | Partial  | Partially incorporated | Open               | Series B2. Unit nodes, research, extra fields and building paths in the [research matrix](icewars-ship-research.md). Matches between Atombomber or SDI Gatling and XML names remain unconfirmed. See the [waterworks label](icewars/analyses/production-buildings.md#did-the-waterworks-come-in-two-sizes).             |
| IW-13  | IceWars-Techtree-Evo3.png                               | 2025-04-04     | Community reference         | Partial  | Partially incorporated | Open               | Series B3. Unit nodes, prerequisites, and the terraforming discrepancy in the [research matrix](icewars-ship-research.md).                                                                                                                                                                                              |
| IW-14  | IceWars-Techtree-Evo4.png                               | 2025-04-04     | Community reference         | Partial  | Partially incorporated | Open               | Series B4. Unit nodes including cross-Evo extra fields in the [research matrix](icewars-ship-research.md). Other mechanics remain open.                                                                                                                                                                                 |
| IW-15  | IceWars-Techtree-Evo5.png                               | 2025-04-04     | Community reference         | Partial  | Partially incorporated | Open               | Series B5. Unit nodes and cloaking and dreadnought research in the [research matrix](icewars-ship-research.md). Other mechanics remain open.                                                                                                                                                                            |
| RD-01  | Concepts (`Konzepte`)                                   | 2014-05-04     | Earlier project redesign    | Read     | Initial findings       | Open               | Actions, conditions, jobs, and production snapshots. The RD-01 context section explains its origin and historical lazy approach. For current cost and cancellation rules and open conditions, see [Planetary Economy](../game-design/economy.md#costs-cancellation-and-progress).                                       |
| RD-02  | Resource Extraction (`Resourcenabbau`)                  | 2019-05-12     | Earlier project redesign    | Partial  | Partially incorporated | Open               | Values and text notes reviewed. Context in [IceWars References](../game-design/icewars-references.md). Formulas A1:G12 checked on 2026-11-08. The [continuous follow-up model with charts](../game-design/continuous-ice-extraction.md) is documented. Other original formulas and charts have yet to be fully checked. |
| RD-03  | playground.tgz                                          | 2025-03-27     | Earlier project redesign    | Partial  | Initial findings       | Open               | Archive inventoried and Java sources, tests, and notes reviewed. Execution and a full comparison with current code are pending.                                                                                                                                                                                         |
| RD-04  | ResourceTicker.html                                     | 2016-02-15     | Earlier project redesign    | Read     | Initial findings       | Open               | Embedded diagram decoded. It shows Resource and Stock. The tick model is undeveloped.                                                                                                                                                                                                                                   |
| RD-05  | conceptual data model                                   | 2016-02-11     | Earlier project redesign    | Read     | Initial findings       | Open               | Diagram decoded. It shows Universe, CelestialBody, Outpost, and relationships for resources and buildings.                                                                                                                                                                                                              |
| UNK-01 | Untitled Diagram.html                                   | 2016-02-11     | Origin unclear              | Read     | Initial findings       | Open               | Diagram decoded. It shows storage, staffing, maintenance, and sales. Its relationship to the redesign is unclear.                                                                                                                                                                                                       |
| UNK-02 | Untitled Diagram (UNK-02) (`Unbenanntes Diagramm.html`) | 2016-01-26     | Origin unclear              | Read     | Initial findings       | Open               | Diagram decoded. It contains only “Button Text” and may be a placeholder. Exclusion remains open.                                                                                                                                                                                                                       |
| UNK-03 | paroScan-open-compare                                   | 2015-11-19     | Origin unclear              | Open     | Listed                 | Open               | Only metadata is known. Content and project relevance still need review.                                                                                                                                                                                                                                                |

### Archived Wiki Articles

The [historical knowledge base](icewars/README.md) tracks HTML evidence separately from these PDF reviews. In order, IW-16 through IW-20 match Q5067, Q5092, Q4881, Q5013 and Q5126 by capture and revision in the v1 register.

The [resource investigation](https://github.com/bwoester/cold-frontier/issues/202) connects IW-18 to [storage and offline updates](icewars/mechanics/storage.md), [ice depletion](icewars/mechanics/ice-extraction.md), [remote mining](icewars/mechanics/robot-mining.md), [production buildings](icewars/analyses/production-buildings.md) and [conversion](icewars/mechanics/conversion.md). The [iron and steel scenario](icewars/scenarios/iron-and-steel.md) links the individual accounts to the tables.

The [lunar mining investigation](https://github.com/bwoester/cold-frontier/issues/314) compares the [Mondbergwerk](icewars/buildings/mondbergwerk.md) with [surface mines](icewars/analyses/production-buildings.md#what-did-a-moon-unlock). It separates the three listed products from the open question of what happens when only one store fills.

The [power investigation](https://github.com/bwoester/cold-frontier/issues/309) connects [plant requirements](icewars/mechanics/power-generation.md) to [a second fuel payment and a common industrial load](icewars/scenarios/cold-start.md#when-could-the-plant-run-a-second-time). Its separate construction display gives individual quotes with uncertain queue conditions. The wiki rows give operating rates.

The [steel and VV4A investigation](https://github.com/bwoester/cold-frontier/issues/307) follows the [rolling mill prerequisites](icewars/analyses/production-buildings.md#which-building-does-a-prerequisite-name), [conversion controls](icewars/mechanics/conversion.md) and [both intermediate stocks](icewars/scenarios/iron-and-steel.md#how-much-iron-reaches-the-rolling-mill).

The [iron and chemicals investigation](https://github.com/bwoester/cold-frontier/issues/296) compares [equal output across tiers](icewars/analyses/production-buildings.md#which-producers-could-replace-each-other), [half output under power shortage](icewars/mechanics/shortages.md#which-output-was-halved) and [starting a chemical power loop](icewars/scenarios/cold-start.md#could-the-factories-power-a-mine-too).

The [supply investigation](https://github.com/bwoester/cold-frontier/issues/204) follows IW-16 and IW-17 into [water distribution](icewars/mechanics/water-shortage.md). The [shortage matrix](icewars/mechanics/shortages.md) links [display warnings](icewars/mechanics/production-display.md), [generation dependencies](icewars/mechanics/power-generation.md) and [orbital recovery](icewars/scenarios/orbital-recovery.md).

The [population investigation](https://github.com/bwoester/cold-frontier/issues/206) compares IW-16 with [housing and recruitment](icewars/mechanics/population.md) and [growth formulas](icewars/analyses/population-growth.md). Follow [taxes and support](icewars/mechanics/taxes.md) into [strikes and unrest](icewars/mechanics/strikes.md) for the limits of the crisis reports.

The [research investigation](https://github.com/bwoester/cold-frontier/issues/208) compares [progress and unlocks](icewars/mechanics/research.md) with the [B2 and B5 diagram transcriptions](icewars-ship-research.md#research-chains-and-buildings) for IW-12 and IW-15. It separates [technology prices](icewars/mechanics/research-penalty.md), [outside support](icewars/scenarios/research-support.md), [laboratory construction](icewars/analyses/research-laboratories.md) and [output modifiers](icewars/mechanics/research-output.md).

The [construction investigation](https://github.com/bwoester/cold-frontier/issues/210) traces [orders and cancellation](icewars/mechanics/construction-orders.md), [salvage](icewars/mechanics/recycling.md), [queue upgrades](icewars/analyses/construction-modifiers.md), [time credits](icewars/mechanics/construction-minutes.md) and [building prerequisites and quantity limits](icewars/mechanics/building-unlocks.md). Compare the [one-use aid accounts](icewars/scenarios/orbital-recovery.md#other-ways-to-change-the-starting-conditions) with ordinary production.

The [modifier investigation](https://github.com/bwoester/cold-frontier/issues/212) separates [permanent unlocks](icewars/analyses/genetic-unlocks.md) from [variable settings](icewars/mechanics/genetics.md). Compare [government choices](icewars/mechanics/government.md) with the [trade limit](icewars/analyses/trade-storage.md) and [installed artifacts](icewars/mechanics/artifacts.md).

The [colonisation investigation](https://github.com/bwoester/cold-frontier/issues/214) follows [scouting](icewars/mechanics/scouting.md), [site eligibility](icewars/analyses/planet-survey.md) and [changes to a site](icewars/mechanics/terraforming.md) through [ship inventories](icewars/analyses/colony-ships.md) and [first supply obligations](icewars/mechanics/colonisation.md).

The [transport investigation](https://github.com/bwoester/cold-frontier/issues/216) separates [market and ship sales](icewars/mechanics/trade-orders.md) from [freight and fleet handover](icewars/mechanics/freight.md). Compare [manifests](icewars/analyses/transporters.md), [flight, gates and recall](icewars/mechanics/flight.md) and [Massdriver packages](icewars/buildings/massdriver.md).

The [fleet investigation](https://github.com/bwoester/cold-frontier/issues/217) compares [orders and reports](icewars/mechanics/fleet-control.md) with [warning and cloaking](icewars/mechanics/fleet-warning.md). Follow [stationing and withdrawal](icewars/mechanics/stationing.md) and check the period limits of [alien blockades](icewars/mechanics/blockades.md).

The [raid investigation](https://github.com/bwoester/cold-frontier/issues/220) follows [orders and competing priorities](icewars/mechanics/raids.md) through [defence and the battle report](icewars/mechanics/defence.md). Check [stock at both ends](icewars/scenarios/raid-stock.md) to distinguish loss, loot and delivery.

The [bombing investigation](https://github.com/bwoester/cold-frontier/issues/222) follows [target selection and interception](icewars/mechanics/bombing.md) through [damage, shields and armour](icewars/scenarios/bomb-damage.md). Compare [lost capacity and post-war time credit](icewars/mechanics/bomb-recovery.md) under different war settings.

The [shipbuilding investigation](https://github.com/bwoester/cold-frontier/issues/224) traces [orders and first use](icewars/mechanics/ship-orders.md), [batch timing](icewars/scenarios/ship-queue.md) and [loss of yard capacity](icewars/scenarios/orbital-recovery.md).

The [base investigation](https://github.com/bwoester/cold-frontier/issues/226) follows [occupation and withdrawal](icewars/mechanics/base-deployment.md), [built-in services and exceptions](icewars/mechanics/base-services.md) and [orbital fuel transfers](icewars/scenarios/base-transfer.md).

The [alliance investigation](https://github.com/bwoester/cold-frontier/issues/228) separates [membership and permissions](icewars/mechanics/alliance-rights.md), [treasury income and debt](icewars/mechanics/alliance-treasury.md) and [funding a specialist](icewars/scenarios/alliance-support.md).

The [diplomacy investigation](https://github.com/bwoester/cold-frontier/issues/230) compares [pacts and actual orders](icewars/mechanics/diplomacy.md), [what observers could see](icewars/mechanics/diplomatic-reports.md) and [war declarations, participation and peace](icewars/mechanics/war-declarations.md).

The [NPC investigation](https://github.com/bwoester/cold-frontier/issues/232) separates [pirate claims and Sirius offers](icewars/analyses/non-player-actors.md) from [blocked voyages](icewars/mechanics/blockades.md). Check [round boundaries and retrospective reports](icewars/history/round-history.md) before dating an encounter.

The [first sweep by content identity](https://github.com/bwoester/cold-frontier/issues/234) connects [registration](icewars/mechanics/account-access.md), [sitter access](icewars/mechanics/sitters.md) and [inactivity](icewars/mechanics/inactivity.md) to [Highscore](icewars/analyses/highscore.md). It also checks [Nightcrawler](icewars/ships/nightcrawler.md) and the [Goldmine bonus](icewars/analyses/production-buildings.md#what-did-a-goldmine-pay).

The [Ressourcen review](https://github.com/bwoester/cold-frontier/issues/236) compares [goods, claims and progress](icewars/analyses/resource-quantities.md), [statistics](icewars/mechanics/production-display.md) and [iron from asteroids](icewars/analyses/production-buildings.md#which-asteroid-supplied-iron).

The [Manta through Zeitung review](https://github.com/bwoester/cold-frontier/issues/238) compares [fighter cards](icewars/ships/manta.md), [Startseite warnings](icewars/mechanics/colony-overview.md), [FAQ answers and tools](icewars/analyses/player-help.md) and [newspaper listings and subscriptions](icewars/mechanics/newspapers.md#who-could-publish-a-newspaper).

The [first Hauptseite review](https://github.com/bwoester/cold-frontier/issues/240) compares [the community index and its targets](icewars/history/wiki-navigation.md), [Events and seasonal gifts](icewars/mechanics/events.md), [early play styles](icewars/analyses/highscore.md#was-the-opening-a-race-for-rank) and [round recollections](icewars/history/round-history.md#what-survives-of-the-first-rounds).

The [second Hauptseite review](https://github.com/bwoester/cold-frontier/issues/241) follows [the April reset](icewars/history/wiki-navigation.md#what-changed-after-the-april-reset), [strategy links](icewars/history/wiki-navigation.md#what-changed-behind-the-strategy-links) and [late entry advice](icewars/history/wiki-navigation.md#what-could-a-late-entrant-learn) across changes in the wiki article count.

The [third Hauptseite review](https://github.com/bwoester/cold-frontier/issues/244) dates [the Alpha 0.1337 chronicle link](icewars/history/wiki-navigation.md#when-did-the-chronicle-open), checks [the index and production guide](icewars/history/wiki-navigation.md#what-did-the-may-links-add) and compares [round categories](icewars/history/round-history.md#how-many-independent-accounts-survive).

The [final Hauptseite review](https://github.com/bwoester/cold-frontier/issues/246) compares [the changed menu](icewars/history/wiki-navigation.md#when-did-the-menu-change) with [later chronicle edits](icewars/history/round-history.md#what-did-later-editors-add) and the [route to the press](icewars/mechanics/newspapers.md#who-could-publish-a-newspaper).

The [access and absence review](https://github.com/bwoester/cold-frontier/issues/248) distinguishes [switching accounts](icewars/mechanics/account-access.md#what-did-logout-change) from [Urlaubsmodus and fleet arrivals](icewars/mechanics/vacation.md#what-continued-during-urlaubsmodus). It also checks the [Kleiner Eisenminenkomplex](icewars/analyses/production-buildings.md#was-the-kleiner-eisenminenkomplex-a-separate-building) against the production table.

The [folder and building review](https://github.com/bwoester/cold-frontier/issues/250) distinguishes [filing from retention](icewars/mechanics/message-folders.md), compares [category membership and production rows](icewars/analyses/production-buildings.md#did-the-category-list-32-working-plants) and traces [a factory bonus](icewars/mechanics/strikes.md#what-did-the-factory-contribute). It also checks [what a picture link can establish](icewars/history/wiki-navigation.md#can-a-picture-link-establish-a-player-role).

The [Raumschiffsdaten review](https://github.com/bwoester/cold-frontier/issues/252) checks [ship roles and cargo](icewars/analyses/ship-roles.md) against ship cards, reported use and the XML catalog. It separates [carrier compatibility](icewars/analyses/ship-roles.md#which-craft-can-make-the-trip) from [player access](icewars/analyses/ship-roles.md#can-a-listed-ship-be-built).

The [menu, ship and message review](https://github.com/bwoester/cold-frontier/issues/254) follows [Spielkonzepte links](icewars/history/wiki-navigation.md#could-the-player-act-from-spielkonzepte), checks [Widowmaker and fleet visibility](icewars/analyses/ship-roles.md#could-a-defender-see-a-widowmaker) and compares [Outbox retention](icewars/mechanics/message-folders.md#did-the-outbox-keep-every-sent-message) with [incoming reports](icewars/mechanics/message-folders.md#who-received-which-report).

The [history, delegation and ship category review](https://github.com/bwoester/cold-frontier/issues/256) distinguishes [Timeline milestones](icewars/mechanics/timeline.md#what-did-timeline-record) from alerts, [sitter instructions](icewars/mechanics/sitters.md#what-could-a-sitter-do-with-a-request) from permissions and [category membership](icewars/analyses/ship-roles.md#did-sixty-pages-mean-sixty-playable-ships) from player access.

The [early terminology review](https://github.com/bwoester/cold-frontier/issues/258) follows [community wordplay](icewars/history/wiki-navigation.md#where-did-the-player-action-appear) to the map and checks [ambiguous player reports](icewars/analyses/player-shorthand.md) against [account switching](icewars/mechanics/account-access.md#what-did-logout-change) and [defence pacts](icewars/mechanics/diplomacy.md#did-an-ally-of-an-ally-owe-military-aid).

Use the [wiki title inventory](icewars-wiki.md) to select further articles from the private archive index. Its 699 title groups include the five titles below. Review status here applies only to the cited versions.

Source: project-owner-supplied PDF prints of Wayback Machine captures, reviewed 2026-12-02. Capture date is not article revision date or game round. The initial PDF review preceded HTML reconciliation. The [CDX discovery query](https://web.archive.org/cdx/search/cdx?url=doku.icewars.de/*&from=2012&to=2014&output=json&filter=statuscode:200&collapse=urlkey) was supplied as a PDF index; it establishes candidate captures, not article contents or all revisions. Further capture dates and older wiki URL paths remain to be explored.

| ID    | Article / archived capture                                                                                                                     | Last edited / revision | Analysis | Documentation | Original archive                    |
| ----- | ---------------------------------------------------------------------------------------------------------------------------------------------- | ---------------------- | -------- | ------------- | ----------------------------------- |
| IW-16 | [Bevölkerung](https://web.archive.org/web/20131106051804/http://doku.icewars.de/index.php/Bev%C3%B6lkerung)                                    | 2007-07-31 / 9766      | Read     | Incorporated  | PDF supplied; Drive archive pending |
| IW-17 | [Wassermangel](https://web.archive.org/web/20131106082327/http://doku.icewars.de/index.php/Wassermangel)                                       | 2006-04-17 / 7164      | Read     | Incorporated  | PDF supplied; Drive archive pending |
| IW-18 | [Ressourcenproduktionsberechnung](https://web.archive.org/web/20130825045046/http://doku.icewars.de/index.php/Ressourcenproduktionsberechnung) | 2011-06-24 / 11971     | Read     | Incorporated  | PDF supplied; Drive archive pending |
| IW-19 | [Gebäude](https://web.archive.org/web/20131106021056/http://doku.icewars.de/index.php/Geb%C3%A4ude)                                            | 2008-02-25 / 10204     | Read     | Incorporated  | PDF supplied; Drive archive pending |
| IW-20 | [Hauptquartier](https://web.archive.org/web/20131106113222/http://doku.icewars.de/index.php/Hauptquartier)                                     | 2010-10-21 / 11864     | Read     | Incorporated  | PDF supplied; Drive archive pending |

Findings: [population and water](../game-design/icewars-references.md#drinking-water-and-population), [simulation](../game-design/icewars-references.md#historical-resource-simulation), [buildings](../game-design/icewars-references.md#historical-buildings-and-headquarters). Keep raw PDFs, HTML and private metadata on Drive. Publish only reviewed metadata and findings. Original wiki redistribution rights are not verified. Do not mark Drive archival complete until files are actually uploaded.

Next sources from the index: FAQ, Bevölkerungszentrum, Wasser, Förderungsgebäude, Startphase, Kolonisation, Lager, Eisabbau, Zufriedenheit and Genetik. Review article revisions and game versions independently before combining rules.

### Folders and Gaps

- draw.io contains five files, listed individually above.
- The connector returned no files for gemini on the review date, so there was nothing to analyze.
- The older named Tech Tree series contains Evo 1–5 and 7, with Evo 6 missing. The other series covers Evo 1–5. The separately named Evo 0 file remains unassigned.
- Metadata alone does not establish authorship of community diagrams or the original official XML endpoints. Both need further verification.

## Findings to Date

The [historical building name inventory](icewars-buildings.md) collects names and candidate article titles from the supplied wiki PDFs, CDX index and previously transcribed tech-tree findings. It is preliminary and does not define Cold Frontier buildings.

### Official XMLs According to the Project Owner (IW-01 to IW-03)

The originals declare ISO-8859-1 encoding. The connector sometimes appended a misleading “.xsl” to the output. Check content and original filenames independently when archiving.

- **IW-01:** Resource IDs are 1 iron, 2 steel, 3 VV4A, 4 ice, 5 chemical elements, 6 water, 7 energy, 8 penguins, 10 credits, and 11 population. Sharing a data structure leaves storage, consumption, and ownership semantics open. Production recipes are absent.
- **IW-02:** Ten resource entries with buy and sell prices and a trading availability flag. IDs 1–7 are enabled. IDs 8, 10, and 11 are inactive. Fee fields show 4 percent, a one-time 100, and a minimum quantity of 100. How to apply the fees and whose perspective the fees and prices use remain open. The internal update timestamp is 2014-05-04 10:00:01 UTC. No pricing formula is evidenced.
- **IW-03:** 64 entries including life forms, with cost vectors, duration, category, and `baubar`. 56 entries have `baubar=1` and eight have `baubar=0`. Categories are life forms (2), probes (3), civilian ships (22), fighters (6), bombers (4), corvettes (5), destroyers (5), cruisers (6), battleships (4), dreadnoughts (5), and special ships (2). The internal update timestamp is 2014-05-03 22:00:01 UTC. Whether `baubar` is global or account-specific and the unit of duration remain unknown. The [complete unit list](icewars-ships.md) records all nonzero costs, duration, and `baubar` in Markdown. The ID hypothesis has counterexamples. [Research mappings](icewars-ship-research.md) exist for 38 entries, and 26 lack reliable evidence.

### Community Tech Trees (IW-04 to IW-15)

Keep the two series distinct. “Grundlagen Terraformen” (terraforming basics) appears in IW-05 (evo1.png) with 30,000 research points and in IW-13 (IceWars-Techtree-Evo3.png) with 500,000. The discrepancies are documented and the exact versions remain open.

IW-04 shows solar, combustion and nuclear plants under their respective technologies. IW-05 and IW-11 associate *Mikrowellen* with orbital solar. IW-12 shows fuel cells under *alternative Energiekonzepte* and IW-14 shows fusion power under *Fusionstechnologie*. IW-05 also shows a separate 10% energy production bonus. Its scope and compatibility with the [wiki rates](icewars/mechanics/power-generation.md) remain open.

IW-11 labels the large iron mine under *Robotik* as *gr.Eisenmine*. See the [crusher comparison](icewars/analyses/production-buildings.md#which-building-does-a-prerequisite-name) for the ice labels in IW-06 and IW-12. The IW-13 legend distinguishes research points, resource, research, and building prerequisites, as well as evolution and cross-Evo unlocks. The [research mapping](icewars-ship-research.md) records unit nodes from B1–B5, selected findings from the older A1 and A2, and the resolution and version limits of the other diagrams. The rest of the Tech Tree mechanics have yet to be fully reviewed.

### Earlier Project Designs (RD-01 to RD-05)

- **RD-01, Konzepte:** Actions with start, ongoing, and completion conditions. Jobs with success or failure results and client notification. Resource calculations over intervals of constant production rates. Time as a resource and production snapshots were ideas from that design. Cost deduction and condition checks remain unclear in the original text. Since 2026-11-02, [Planetary Economy](../game-design/economy.md#costs-cancellation-and-progress) has documented the current rules cited here for cost deduction at construction start, partial refunds on voluntary cancellation, and slowdown. Other conditions remain open.
- **RD-02, Resourcenabbau:** Model with an initial deposit of 50,000, base extraction of 20 per mine per tick, and a growing number of mines. Values follow mine count × base extraction × relative remaining deposit. Notes describe multiple deposit types, including deep ice and permafrost, with corresponding mines and recurring overexploitation at successive stages. Initial relative density of 1 does not imply 100% absolute planetary ice density. The A1:G12 formulas were checked on 2026-11-08 and confirm this relationship. The [continuous follow-up model](../game-design/continuous-ice-extraction.md) derives a new mathematical curve. The full workbook, original charts, and behavior at a minimum density still need review.
- **RD-03, playground:** Java prototype with Stock, Production, Buildings, and Construction, plus tick-based history and tests. The code advances step by step over ticks. Tracking history alone does not establish discrete-event simulation. Stocks are bounded at zero, while energy shortages and depletion remain TODOs. Included build artifacts and test reports document prior execution. Notes overlap the [historical tick prototype notes](../notes.md). A full comparison of origin and versions remains pending.
- **RD-04, ResourceTicker:** Diagram fragment with Resource (id, amount, field) and Stock (resources). A developed resource ticker remains unverified.
- **RD-05, conceptual data model:** Universe, User, CelestialBody, and Outpost, plus celestial body and outpost types and relationships for stock, production, storage capacity, construction costs, and upkeep. Includes time as a candidate resource. Review terms and cardinalities before adopting them into the current domain model.

### RD-01 Context – Earlier Lazy Approach and Current Priority

**Source for this assessment.** Benjamin Wöster, project discussion on 2026-11-01. This recollection supplements the original document.

- **Recalled origin.** “Konzepte” probably comes from an earlier PHP iteration. The project owner considers the match plausible and independent confirmation is pending. Its relationship to the later RD-03 Java prototype remains unverified.
- **Intent at the time.** Persist player actions as jobs in a database. Have a framework manage timed events such as scheduled building completions and their results. On a request, advance all affected objects, such as planets, to the current time using pending or stored events.
- **Goal.** Run simulation logic on user requests as far as possible and avoid a constantly running ticker or simulation process. Resource savings were expected but not measured.
- **Terminology.** “Lazy evaluation” in this discussion refers to advancing state on demand. Event sourcing and the choice of a discrete-event engine are separate decisions.
- **Difficulty experienced.** Later shortages such as lack of water and labor can invalidate predicted completion times, requiring adjustments to dependent schedules. Ripple effects and debugging difficulty were perceived risks. No catastrophic production failure is claimed.
- **Current priority.** The project owner values clarity, traceability, and manageability above technical complexity or hoped-for savings. The old design is historical work whose concepts and edge cases may still be relevant.
- **Time model status.** On-demand advancement, global ticks, real-time processing of all objects, and framework selection remain open. See the [knowledge base](../README.md) for the quality priority.

**Technical analysis.** A scheduled completion under changing production conditions is a forecast. A domain event that has occurred is a fact. Separate representations can improve traceability. Dependencies between objects still need to be handled. This is analysis and remains open as an architectural choice.

### Files of Uncertain Origin (UNK-01 to UNK-03)

UNK-01 shows departments and tasks for storage, staffing, maintenance, and sales. Its relation to the project remains open. UNK-02 only contains “Button Text”. UNK-03 has yet to be opened for review. Excluding any of them remains undecided.

## Results and Current Decisions

- [Research mapping for all XML units](icewars-ship-research.md) documents direct research, research points, extra fields, selected indirect building requirements, and explicit uncertainties. It lists 37 matches in B1–B5 and one additional in A2. Cold Frontier rules are decided separately.

- The [reconstructed unit catalog](icewars-ships.md) extracts all of IW-03 with resources from IW-01, source checksums, and a test of the ID and tier hypothesis. Technical extraction is complete. Historical interpretation and source archiving remain open.

- [IceWars references](../game-design/icewars-references.md) record selected findings and Benjamin's explicitly identified recollections from 2026-11-01. These are an additional source outside the Drive inventory.
- [Planetary Economy](../game-design/economy.md) records the confirmed directions for declining yield, scarce construction capacity, switching deposits, and survival during absence, with concrete rules and balancing open.

An archived source can still require analysis. Ideas can be adopted independently, and discarded ideas can be preserved for historical context.

## Next Steps

1. **Archive sources.** Keep original materials outside Git and verify redistribution rights before any change in scope.
2. **Preserve provenance.** Keep storage links and conversion details private. Record public source IDs, known versions and hashes. Use the [review workflow](../../tooling/icewars/README.md) for wiki captures.
3. **Analyze together.** First examine RD-01 actions and conditions and the RD-02 extraction model in depth, then the data model and Tech Trees. Identify findings, earlier ideas, current decisions, and open questions for each.
4. **Verify completion.** Document relevant content or explain its exclusion, add links to results, and verify archiving separately. Then mark the relevant area complete or archived.

This is a proposed order of work. Design and architectural decisions remain separate.
