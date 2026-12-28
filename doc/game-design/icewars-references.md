---
status: research
type: source-notes
---
# IceWars – Historical Inspiration

The following information comes from historical web sources, supplied materials, and an explicitly identified player's recollections of the original IceWars. Its numbers and mechanics may have changed between IceWars rounds. Cold Frontier's rules are decided separately.

The [source catalog](../sources/icewars-catalog.md) lists the supplied materials and tracks analysis, documentation, and archiving.

## Documented Background

- The game described itself in terms of colonizing planets, competing for resources, ships, research, and increasingly complex construction and technology options. Humor and self-mockery were explicitly part of its identity. [GamesSphere – Game Description](https://www.gamessphere.de/games/icewars)
- The game ran in real time, with rounds of about 9–12 months according to the overview. [GamesSphere – Overview](https://www.gamessphere.de/games/icewars)
- Changes to research, aliens and pirates as NPCs, and quests were among the features announced in 2009. [GamesSphere – Round Restart](https://gamessphere.de/games/icewars/news/2480_rundenneustart_mit_neuen_features)
- In 2008, new players had their own galaxies with protection mechanisms. [GamesSphere – New Players](https://gamessphere.de/games/icewars/news/1577_neueinsteiger_in_zukunft_mit_mehr_schutz)
- In 2010, an upgrade system for existing ships was described with research prerequisites, construction costs, and time-dependent modifiers. [GamesSphere – Ship Upgrades](https://gamessphere.de/games/icewars/news/3565_pimp_my_shuttle_-_aus_alt_mach_neu)
- For the ninth round in 2009, the IceWars team reported **several thousand participating players**, exceeding the initial estimate of fewer than 1,000. [GamesSphere – Round Start](https://gamessphere.de/games/icewars/news/2510_erfolgreicher_start_in_die_neunte_runde)

## Player Recollection – Ice Extraction and Competing Construction Priorities

**Source.** Benjamin Wöster, project discussion on 2026-11-01. Player recollection without independent confirmation in the supplied XML files. The round or version remains unknown.

- According to the recollection, declining yields affected only ice. Extraction was proportional to ice density. At 15% density the same mines yielded half as much as at 30%.
- Density stayed at or above 5% on ordinary planets and 15% on special ice planets. Extraction remained possible at those floors.
- The starting planet may have started at 30% density. The recollection is uncertain.
- The effect was barely noticeable for months. Players already had hundreds of ice mines by the time shortages became pronounced. Typical responses included building more mines, raiding, and choosing an ice planet for the next colony.
- Multiplying the number of mines would have taken months and displaced construction for research, the military, and the economy. Build time was therefore a major bottleneck.
- In the player's experience, even well-organized players rarely colonized more than six planets. Seven or eight were reported, and some beginners reached four. A hard game limit is unproven.

**Separate supporting sources:**

- The [Evo 1 Tech Tree](../sources/icewars-catalog.md#inventory) labels the large iron mine under *Robotik* as *gr.Eisenmine*. For the larger ice crusher, see [Glace la mine and the diagram comparison](../sources/icewars/analyses/production-buildings.md#which-building-does-a-prerequisite-name).
- [Resource Extraction](../sources/icewars-catalog.md#inventory) is an earlier redesign. The inspected values make extraction proportional to the relative remaining deposit. An initial density of 1 does not directly imply a planet with 100% absolute ice density. The spreadsheet does not establish the historical formula.

The resulting Cold Frontier design direction and absence protection goal are in [[economy#Declining Yield and Time as a Resource|Declining Yield and Time as a Resource]]. The historical numbers remain reference material.

## Drinking Water and Population

The [resource XML](../sources/icewars-catalog.md#official-xmls-according-to-the-project-owner-iw-01-to-iw-03) lists water and population separately; a [2005 forum discussion](https://www.mastersforum.de/index.php?page=Thread&postID=352483) mentions waterworks and population costs. The archived wiki adds direct historical descriptions (IW-16 and IW-17 in the [source catalog](../sources/icewars-catalog.md#archived-wiki-articles)).

**Population ([Bevölkerung, revision 9766](https://web.archive.org/web/20131106051804/http://doku.icewars.de/index.php/Bev%C3%B6lkerung), 2007-07-31).**

- Most buildings need workers; ships need crews. Tents provide residents immediately on completion, while houses provide more housing that fills through growth. Growth depends on satisfaction and existing population and stops at housing capacity.
- The article specifies one water unit per 50 residents, without an explicit consumption interval. Insufficient water stops growth; a negative water balance causes population loss until remaining residents can be supplied. The exact interpretation of negative water, partial coverage and timing is not defined.
- Employed residents generate tax income; unemployed residents incur unemployment benefits. The resource display distinguishes free population, total population and housing capacity, and shows hourly growth when space is available.
- Ship construction recruits unemployed residents who then no longer occupy planetary housing; workers trained for buildings remain housed. Few buildings and no ships can be built without free population, according to this revision.
- Crux and Kolpor transport colonists at one cargo resource slot per person. Arrivals without housing disappear. Planet size limits population, reportedly significant mainly for asteroids.

**Water shortage ([Wassermangel, revision 7164](https://web.archive.org/web/20131106082327/http://doku.icewars.de/index.php/Wassermangel), 2006-04-17).** Residents without water suffer a satisfaction reduction of 0.5 until supplied again; the time basis is unspecified. The article describes deaths associated with both lack of water and low satisfaction and mentions deliberate deprivation as a player tactic, without establishing a precise mechanic or formula.

**Interpretation and Cold Frontier relevance.** The [production calculation example](#historical-resource-simulation) implies an additional 10 water consumption per hour for 500 additional residents if other rates are unchanged. This corroborates an hourly interpretation of the 1:50 ratio (0.02 water per resident per hour), but the population article alone does not specify the interval and the example is not an explicit general formula. Cold Frontier adopts the historically supported ratio of one unit of drinking water per 50 residents per game hour as its [confirmed initial balancing](economy.md#colony-survival-and-critical-supply) (#41). For example, 200 residents require 4 water/h. Autonomous accrual remains #74; population reactions, housing and survival remain #30. Historical satisfaction, tax, employment, immediate tent population and transport behavior are inspiration, not accepted Cold Frontier rules. The two wiki revisions need not describe the same game round.

## Historical Resource Simulation

**Source:** [Ressourcenproduktionsberechnung, revision 11971](https://web.archive.org/web/20130825045046/http://doku.icewars.de/index.php/Ressourcenproduktionsberechnung), last edited 2011-06-24 (IW-18).

The article explicitly distinguishes real-time progression from periodic bulk ticks. A planet's ongoing quantities are materialized on activity rather than persisted each second. It motivates this with an illustrative workload of 5,000 accounts, five to seven planets and eleven resource-display values, plus fleet and construction computations; these are not measured load statistics. The last timestamp, quantity and rate determine the change. The display normally uses two decimal places while internal precision is higher; exact representation is unspecified.

- At 600 iron/h, a stock of 1,000 becomes 1,050 after five minutes. This illustrates elapsed-time calculation.
- Coupled changing rates during absence use the last known rates. The article's example starts at 2,000 residents, housing 2,500, growth 100/h, water stock 1,000 and net water production 20/h. After ten hours without updating, population is capped at 2,500 and water becomes 1,200; the newly calculated net rate is 10/h. The article notes housing would have filled after five hours. This is evidence for stale-rate behavior, not a fully specified population or water formula.
- Credits are player-wide but planet updates may materialize only one planet's contribution. With 1,000 credits and planetary rates +300/h and -100/h, updating the loss-making planet alone after one hour yields 900, then updating the other yields 1,200.
- Satisfaction can similarly retain stale effective values until refresh. Login, sitter activity, scans and raids trigger updates of relevant planets; the colony/resource overview updates all planets.
- Completed buildings contribute starting at their completion time, even during absence: a mine completed three hours before refresh at 20 iron/h contributes 60 iron.

**Comparison, not a claim about historical implementation internals.** Cold Frontier shares the goal of continuous effective-time progression without requiring every quantity to be written every second. Unlike the documented stale-rate approximation, our [simulation contract](../architecture/resource-simulation-contract.md) requires advancement subdivision invariance and effective-time settlement. Population-derived rates and shortage reactions are still outstanding (#74, #30). The historical example provides motivation for verifying coupled rates across effective changes, not for copying the approximation or mandating an execution architecture.

## Historical Buildings and Headquarters

**Source:** [Gebäude, revision 10204](https://web.archive.org/web/20131106021056/http://doku.icewars.de/index.php/Geb%C3%A4ude), last edited 2008-02-25 (IW-19). The article distinguishes nine functional groups: observation, population, research, leisure, extraction, storage/bunkers, spaceflight, defense, and economy/administration. It separately discusses special buildings and demolition. Leisure improves satisfaction; some resources (water, ice, oil in the example) need silos, with bunkers protecting against raids, while iron and steel are described as easy to store. Orbital shipyards are described as cheaper for ship construction than planetary yards; armor upgrades increase building durability against bombardment. Some administrative/economic special buildings are required to progress in research. The article's irreverent group descriptions are narrative inspiration. It provides no complete building list, costs, numeric capacities or unlock matrix. Its category structure is a candidate reference for our future catalog, not an adopted classification.

**Source:** [Hauptquartier, revision 11864](https://web.archive.org/web/20131106113222/http://doku.icewars.de/index.php/Hauptquartier), last edited 2010-10-21 (IW-20). This special economy/administration building allows relocation of the player's headquarters and home planet after research named *Interstellarem Vordringen* in the article. The strategic motivation is that visible player profiles reveal home-planet coordinates, often near valuable unique buildings (e.g. colonization center), scanners and nearby colonies; relocation may mislead enemies but is not guaranteed protection. Genetics and government form can also motivate relocation; the article hints at a government prerequisite beyond barbarism without naming a precise unlock condition. No housing, autonomous water, indestructibility, build cost or timing is documented. The historical headquarters is functionally distinct from Cold Frontier's [proposed autonomous starting habitat](economy.md#autonomous-starting-habitat-proposal). Do not infer the latter's properties or adopt historical headquarters relocation from the name alone.

## Reconstructed Historical Units

The [XML unit catalog](../sources/icewars-ships.md) preserves all 64 export entries with material costs, duration, and `baubar`. The [research mapping](../sources/icewars-ship-research.md) records 37 name-based matches in series B1–B5, one in A2, and 26 units without reliable research evidence. It distinguishes direct research prerequisites, explicit extra fields, selected indirect building requirements, and unknown construction prerequisites. Version and naming conflicts remain visible.

**Historical reference.** Cold Frontier can draw inspiration from these units. The list, costs, and prerequisites have no confirmed status as game rules.

## Player Recollection – Free Construction Minutes

**Source.** Benjamin Wöster, project discussion on 2026-11-02. Recollection of BFM without independent confirmation in the files reviewed. Adoption for Cold Frontier remains open.

- Free construction minutes (Bau-Frei-Minuten, BFM) mainly helped late entrants catch up in an advanced round.
- Players could use a BFM balance to speed up building construction. The difference from normal build time was deducted from that balance.
- The player tentatively recalls that builds could be shortened to a remaining or minimum time of **5 or 15 minutes**. The exact floor and usage are uncertain.
- Awarding, expiry, time of use, refunds on cancellation, interactions with shortages, and use for other order types remain open.
- BFM shows a tracked balance for acceleration. How to model ordinary elapsed time remains a separate question.

Current construction cost and cancellation rules are in [[economy#Costs, Cancellation, and Progress|Costs, Cancellation, and Progress]].

## Player Recollection – Planetary Construction Queues

**Source.** Benjamin Wöster, project discussion on 2026-11-02. The available files have not independently confirmed the recollection. Adoption for Cold Frontier remains open.

- Each planet had its own construction queue.
- The player recalls having resources deducted when the order was queued, before work started.
- The first building used normal cost and time. The second queued building cost **10% more resources and time**.
- Submitting manually after the queue emptied avoided the surcharge. Planning ahead cost more and allowed longer absences without frequent logins.
- Later **genetics options** could add a waiting slot. Base capacity, the exact option, and the number of upgrades remain uncertain.
- Surcharges for later positions (equal, linear, or multiplicative), which resources they affected, and rounding remain open.
- Did an order keep its surcharge when it moved up? How did cancellation or reordering affect other costs and times? Did unstarted orders also receive partial refunds? These details remain open.

**Analysis.** The surcharge gives absence and convenience an economic value. Frequent players can act sooner and save resources and time. On 2026-11-02 Cold Frontier confirmed retaining a surcharge as a design direction. Parameters remain open. See [[economy#Queue Surcharges and Collaboration|Queue Surcharges and Collaboration]].

## Player Recollection – Sitter Login

**Source.** Benjamin Wöster, project discussion on 2026-11-02. Historical recollection without independent confirmation from the supplied files.

- A dedicated sitter login allowed other players to take certain actions in the account they looked after.
- According to the recollection, permissions covered actions inside that account and prevented interactions with other players.
- This made it easier to cover absences and rewarded collaboration and coordination, including through construction queues.
- **Project owner's interpretation.** The restriction aimed to prevent one person from using multiple accounts to benefit one another.
- **Evidence and analysis.** The exact permissions and enforcement are undocumented. Blocking direct interactions alone cannot establish that the system prevented every kind of multi-account use or indirect benefit.
- Permitted construction and research, visibility of account information, permission management, and restrictions per account remain open.

Possible relevance for Cold Frontier is described in [[economy#Queue Surcharges and Collaboration|Queue Surcharges and Collaboration]]. A sitter system remains open.

## Player Recollection – Specialization Through Genetics

**Source.** Benjamin Wöster, project discussion on 2026-11-02. Historical recollection without independent confirmation in the files reviewed.

The project owner recalls that genetics supported specializations, encouraging distinct roles and collaboration between players. Specific options, effects, costs, and switching rules remain unreconstructed. Extraction, shipbuilding, and trade profiles are current Cold Frontier ideas. The historical options are unverified.

## Player Recollection – Galaxies and Colonization Range

**Source.** Benjamin Wöster, project discussion on 2026-11-03.

- Solar systems reportedly had about 1 to 15 planets. In principle every ship type could travel between systems within a galaxy. The project owner does not recall ships confined to a single solar system.
- Crossing galaxies required specialized research and suitable ships. The INS-03A is remembered as part of this advanced stage. The KISS-01 name “Systemkolonieschiff” alone does not establish a single-system limit.
- The player recalls every fourth galaxy being a chaos galaxy. They had extreme planets with large deposits often concentrated in one resource, plus anomalies such as time distortions and antimatter vortices. The player does not recall whether anomalies affected gameplay.
- **Inspiration for Cold Frontier.** Chaos galaxies with extreme deposits and anomalies as narrative elements. Placement and deposit rules remain open. Anomalies currently have no planned simulation effect.

## Player Recollection – End-of-Round Penguins

In the 2026-11-03 project discussion, Benjamin Wöster recalled penguins appearing shortly before the round ended. They spread and multiplied uncontrollably. As harbingers of the apocalypse they were part of IceWars humor. The resource XML lists penguins under ID 8. Timing and effects come from recollection. [Resource Mapping](../sources/icewars-ships.md#resource-mapping)

## Player Recollection – Raids and Large Wars

**Source.** Benjamin Wöster, project discussion on 2026-11-08. Round and version are unknown, and the available files have not independently verified this recollection. Adoption for Cold Frontier remains open.

| Conflict | Recalled conduct and effects | Recalled role in the game |
| --- | --- | --- |
| Raids | Limited losses of defensive installations and defending and attacking ships. A victorious attacking fleet could steal already extracted planetary resources that bunkers did not protect. The account does not mention destruction of civilian buildings during raids. | Occurred more often, though they were not an everyday event. |
| Large wars | Large fleets were destroyed and colonies bombarded, destroying buildings. Rebuilding consumed significant resources and game time. | The project owner recalls this as the largest balancing problem in IceWars because it substantially set back long-term development. |

The earlier blanket statement that costs prevented conflicts applies more specifically to large destructive wars. Raids were an established part of play. Loss limits, loot formulas, cargo limits, and bombardment rules remain unreconstructed.

**Open design question for Cold Frontier.** How can far-reaching wars coexist with the value of long-term development? The project owner has yet to find a satisfactory way to compensate for those losses. See [Late Evolution and Conflicts](evolution-and-balancing.md#late-evolution-and-appealing-conflicts).

## Historical Reference – Resource Trading and Its Unlocks

| Evidence                                | What it establishes                                                                                                                                                                                                                                                               |
| --------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| IW-02 · `handelskurse.xml`              | The historical IceWars trading-rate export lists buy and sell prices for resources, enables trading for seven resource entries, and includes fee and minimum-quantity fields. The export contains no research or building prerequisites and does not identify the order workflow. |
| IW-05 · Evo 1, series A                 | The community diagram shows the research `Handel` at 5,000 research points after `Race into Space`, with `Handelsgesellschaft 1+2` and `SpacePort` in its unlock field.                                                                                                           |
| IW-11 · Evo 1, series B                 | Another community diagram shows `Handel` at 5,000 research points, with `HG 1,2,3` and `Spaceport` in its unlock field. The listed building levels differ from the series A diagram.                                                                                              |
| IW-12 and IW-14 · Evo 2 and 4, series B | The matching building icon appears under `interstellare Kommunikation` as `HG 3,4` and under `Das hab ich bestellt ??` as `Handelsg. 5,6`. These are additional entries for the trade building.                                                                                   |

**Open historical question.** The sources establish resource trading and a documented research-to-building path. An official feature or building description that connects a specific `Handelsgesellschaft` level or a `Spaceport` to the intergalactic exchange remains unverified. The [source catalog](../sources/icewars-catalog.md) records the provenance of the XML and the community diagrams.

## Potential Areas of Inspiration

- A deep technology tree and unusual buildings
- Economic side effects of population and social mechanics
- Diplomacy, communities, and alliances
- Asymmetric ships, pirates, quests, and events
- Humor through advisors, event text, and mechanics

## Research Still Open

- The supplied resource XML includes VV4A. See [[sources/icewars-catalog#Official XMLs According to the Project Owner (IW-01 to IW-03)|Official XMLs According to the Project Owner]]. Confirm the original endpoint and game version. The XML does not establish production chains.
- Further building and research dependencies. Some unit mappings are reconstructed. Complete transitive chains, shipyards required for construction, and missing or unreadable later Tech Tree pages remain open.
- Construction, transport, and combat rules by game version.

**Source criteria.** Similar games such as XWars and GalaxyWars are separate sources and cannot establish IceWars rules.
