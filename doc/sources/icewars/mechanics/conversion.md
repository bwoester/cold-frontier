---
type: historical-mechanic
title: Umwandlung from input to output
sources:
  - id: Q1880
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3810
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3492
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0006
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5193
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0148
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1424
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5252
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3882
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2508
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3996
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3187
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3994
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3423
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4008
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4003
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4112
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0691
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1125
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5179
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4126
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0083
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q0231
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q1315
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3468
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q4149
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q5131
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q3114
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4105
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4449
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4455
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4971
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3234
    resource: ../sources.csv
    x-cf-aspects: [buildings]
  - id: Q5123
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q5315
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
  - id: Q5246
    resource: ../sources.csv
    x-cf-aspects: [buildings, mechanics]
---
# Umwandlung from input to output

**Why am I still losing steel after building a steelworks?** Open
*Umwandlung* in the building menu. The later FAQ also points to the
start page beside the notepad. It describes choosing how much iron to
turn into steel. Rolling needs its own adjustment. A sitter can change
both quantities with the appropriate permission. A red minus on the
[start page](production-display.md) can reflect excessive conversion
as well as other expenses.[^Q0006][^Q5193][^Q5252][^Q0148][^Q5123][^Q5315]

*Die ersten Stunden* advises leaving the setting alone at one early
step. *Ressourcen* generally recommends maximum steel. To reduce steel,
the shortage guide tells players to turn off automatic maximum first.
This distinguishes a continuing option from choosing an amount once.
It leaves the default, numerical field and time unit, increments,
individual versus pooled controls, response to new capacity and any
equivalent automatic VV4A option open.[^Q1424][^Q5252][^Q3468]

## Three chains and two water bills

Revisions 9425 and 11338 make material and energy use depend on
*Umwandlung*. The older table labels expenses per hour. The later
conversion header explicitly **includes conversion costs**. Both
exclude government and genetic adjustments. A 100% reference planet with 30% ice
density tells us neither the chosen quantity nor how much the
plant can convert at maximum. Keep the [ice yield](ice-extraction.md)
of the mine separate.[^Q2508][^Q3882]

- **[Eisen](../resources/eisen.md) → [Stahl](../resources/stahl.md).** Two iron and one energy per steel. Compare [Kleines Stahlwerk](../buildings/kleines-stahlwerk.md), [Großes Stahlwerk](../buildings/grosses-stahlwerk.md) and [Kleiner Stahlkomplex](../buildings/kleiner-stahlkomplex.md) against the [mine supply calculation](../scenarios/iron-and-steel.md) and the third-tier account.[^Q5252][^Q3882][^Q3996]
- **Stahl → VV4A.** Two steel and one energy per VV4A in both the [VV4A-Walzwerk](../buildings/walzwerk.md) and the [Großes VV4A-Walzwerk](../buildings/grosses-vv4a-walzwerk.md). With no inventory draw or bonuses, four iron and three conversion energy cover one unit excluding extraction. One small steelworks covers only half the steel needed by one small rolling mill. Follow [both stocks through an hour](../scenarios/iron-and-steel.md#how-much-iron-reaches-the-rolling-mill).[^Q3187][^Q3994][^Q3882][^Q5252]
- **[Eis](../resources/eis.md) → [Wasser](../resources/wasser.md).** [Tauchsieder MkIV](../buildings/tauchsieder-mkiv.md) and [Wasserwerk](../buildings/wasserwerk.md) have two competing [Energie](../resources/energie.md) figures for the same ice and water flows. The [Eisschmelzanlage AlphaEins](../buildings/eisschmelzanlage-alphaeins.md) article names the materials and product. Only the list quantifies them. See the [unit costs and scale comparison](../analyses/production-buildings.md#how-much-energy-did-water-cost).[^Q3423][^Q4008][^Q2508][^Q3882][^Q4003][^Q4112]

**What gets debited?** The [production display](production-display.md)
distinguishes income from recurring expenses for upkeep, conversion
and population.[^Q3234] The lists give no split for a particular converter.
Adding the article figure to an inclusive cost risks counting the same
work twice. The difference alone cannot establish fixed upkeep.
Different accounting scopes, settings with different effective
capacities, stale information and a shared editorial error remain
possible. A change of load alone at a constant unit cost would also
change water output.[^Q2508][^Q3882]

Compare one enabled plant at zero, intermediate and maximum settings
against an otherwise identical colony without it. Keep stocks ample,
storage space available and other flows and modifiers fixed. Record
the selected quantity, credited product, input stocks and expenses over
the same update interval. A debit at zero would separate standing consumption
from a purely proportional bill. A second positive rate tests whether
the remaining cost scales with actual output.

## Faster conversion or cheaper units?

[Genetik](genetics.md#compare-like-quantities) illustrates *[Meister der Umwandlung](../genetics/meister-der-umwandlung.md)* at +5% with a small
works moving from 20 to 21 steel/h **and** from 40 to 42 iron/h.
That raises maximum throughput at the same material ratio. The example
does not price energy. It cannot establish the bill for a boosted
rolling mill. The colony display distinguishes local building effects,
global effects such as government and the combined modifier.[^Q0691][^Q5179][^Q5246]

Revision 12916 lists *[Meister des Buddelns](../genetics/meister-des-buddelns.md)*
up to +20% and conversion up to +10%, with a +15% option for a Diktator.
The May 2013 edit lies in the [last round window](research-penalty.md#how-strong-is-the-dating).
The +15% option already appears in revision 7538. Its neighbouring
+30% extraction entry for the Diktator explicitly limits the then
current 0.1337 version to +20%. Treat the larger figure as unconfirmed.[^Q1125][^Q5179]
*Staatsform* separately assigns [Diktatur](../governments/diktatur.md) +10% extraction and +5%
conversion and describes the choice as permanent. The [competing mine
formulas](ice-extraction.md) cannot resolve stacking here.[^Q4126]

**Umwandler is a player role.** Both accounts describe an alliance
specialist building conversion plants and laboratories, supplying mainly
the Fleeter and depending on reliable partners. The authors recommend
[Monarchie](../governments/monarchie.md) because staffing can support tax income. The later version
links the buildings to Förderungsgebäude. That link does not change
the role into a recipe.[^Q1880][^Q3810] The alliance account singles out
labour-intensive VV4A and shipyards. The monarchy's larger
[Handelslager](../buildings/handelslager.md) belongs to trade, with no stated increase to colony storage.[^Q3492][^Q4126]

## Which shortage?

The [shortage matrix](shortages.md) separates the power threshold,
output penalties and possible restart conditions. Compare
[water distribution](water-shortage.md) before cutting water production.

- *Ressourcen* specifies zero stored power **and** negative production
  for local research and conversion failure. *Fallen* also warns of
  apparent output without power. Neither fixes how long a shortfall
  must last.[^Q5252][^Q3114]
- Early *Energiemangel* describes lost research and an unspecified
  degree of conversion trouble. Disable automatic maximum steel before
  reducing it, or reduce water if reserves suffice. Add [solar panels](../buildings/solarplatten.md) or
  plants, raise conversion again and check supply. One version adds
  expensive purchases, another adds reducing Stahl → VV4A. The latter
  uses *W4A* in the warning and *VV4A* in the instructions. This
  suggests a spelling variant.[^Q0083][^Q0231][^Q1315]
- Revision 10910 retains that advice. Only this reading adds the
  [two extraction families](shortages.md#which-output-was-halved) in all three layouts. It gives
  no ice multiplier. Partial power, no power and a negative balance
  may be different cases. The scope of conversion failure is unresolved.[^Q3468][^Q4149][^Q5131]
- A strike account names iron, steel, chemicals and VV4A. It pairs
  satisfaction levels 20, 10 and 5 with cuts of 10%, 15% and 40%
  respectively, then describes population effects up to 90%. It warns
  of subsequent unrest and suggests lowering taxes for recovery.
  Do not attribute every drop to missing inputs.[^Q4105]

**Unknown settlement.** With power available, withhold only iron, steel
or ice. Does work wait, run proportionally or cancel? Restore one input
mid-operation, then repeat against a full water store. The rates above
cannot tell us when material is debited, whether energy still flows,
whether progress survives, when output appears or whether restart is
automatic. Compare the [last-slot probes](storage.md) and
[the same output with different settings](../scenarios/iron-and-steel.md#what-if-the-steel-runs-out).

## Water without ice

[Natürliche Quelle](../features/natuerliche-quelle.md) and [Ureinwohner](../features/ureinwohner.md) can supply water without melting Eis. Both distinguish visible production from the first credit after completion of the [Koloniezentrale](../buildings/koloniezentrale.md). Neither passage states the time unit. Both describe benefits even on a Kampfbasis despite its general extraction prohibition. The humorous explanation for the permanent loss of a spring on dismantling remains unverified.[^Q4449][^Q4455][^Q4971]

[Production comparisons](../analyses/production-buildings.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Abkürzungsfimmel and the meaning of player reports](../analyses/player-shorthand.md)
- [Eisabbau and changing Eisdichte](ice-extraction.md)
- [Eisschmelzanlage AlphaEins](../buildings/eisschmelzanlage-alphaeins.md)
- [Energiemangel and other supply failures](shortages.md)
- [FAQ and Kleine Hilfen as evidence for player actions](../analyses/player-help.md)
- [From Eisen to Stahl](../scenarios/iron-and-steel.md)
- [Fusionstechnologie](../research/fusionstechnologie.md)
- [Genetik prices, combinations and changes](genetics.md)
- [Großes Stahlwerk](../buildings/grosses-stahlwerk.md)
- [Großes VV4A-Walzwerk](../buildings/grosses-vv4a-walzwerk.md)
- [Kleiner Stahlkomplex](../buildings/kleiner-stahlkomplex.md)
- [Kleines Stahlwerk](../buildings/kleines-stahlwerk.md)
- [Koloniezentrale](../buildings/koloniezentrale.md)
- [Lager and the last free slot](storage.md)
- [Natürliche Quelle](../features/natuerliche-quelle.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Starting a colony without power or fuel](../scenarios/cold-start.md)
- [Tauchsieder MkIV](../buildings/tauchsieder-mkiv.md)
- [The captain's log and its tall tales](../lore/captains-log.md)
- [Ureinwohner](../features/ureinwohner.md)
- [VV4A as a material](../resources/vv4a.md)
- [VV4A-Walzwerk](../buildings/walzwerk.md)
- [Wasser](../resources/wasser.md)
- [Wassermangel from the store to the workforce](water-shortage.md)
- [Wasserwerk](../buildings/wasserwerk.md)
- [What arrived with a colony ship?](../analyses/colony-ships.md)
- [What counted as a resource in IceWars?](../analyses/resource-quantities.md)

<!-- /icewars:links -->

[^Q1880]: [Q1880](../sources.csv) Z1-8
[^Q3810]: [Q3810](../sources.csv) Z1-7
[^Q3492]: [Q3492](../sources.csv) Z20, Z42
[^Q0006]: [Q0006](../sources.csv) Z10-11
[^Q5193]: [Q5193](../sources.csv) Z20-21
[^Q0148]: [Q0148](../sources.csv) Z13-14
[^Q1424]: [Q1424](../sources.csv) Z12-16
[^Q5252]: [Q5252](../sources.csv) Z40-52, Z56-65, Z76-90
[^Q3882]: [Q3882](../sources.csv) Z2-4, Z25-37, L150-171
[^Q2508]: [Q2508](../sources.csv) Z20-28
[^Q3996]: [Q3996](../sources.csv) Z1
[^Q3187]: [Q3187](../sources.csv) Z1
[^Q3994]: [Q3994](../sources.csv) Z1
[^Q3423]: [Q3423](../sources.csv) Z1
[^Q4008]: [Q4008](../sources.csv) Z1
[^Q4003]: [Q4003](../sources.csv) Z1
[^Q4112]: [Q4112](../sources.csv) Z1
[^Q0691]: [Q0691](../sources.csv) Z59-66
[^Q1125]: [Q1125](../sources.csv) Z93-96
[^Q5179]: [Q5179](../sources.csv) Z132-139, Z202-204, Z212-214, Z222-237
[^Q4126]: [Q4126](../sources.csv) Z6, Z9-15
[^Q0083]: [Q0083](../sources.csv) Z1-5
[^Q0231]: [Q0231](../sources.csv) Z1-6
[^Q1315]: [Q1315](../sources.csv) Z1-6
[^Q3468]: [Q3468](../sources.csv) Z1-6
[^Q4149]: [Q4149](../sources.csv) Z1-6
[^Q5131]: [Q5131](../sources.csv) Z1-6
[^Q3114]: [Q3114](../sources.csv) Z2-5
[^Q4105]: [Q4105](../sources.csv) Z7-22
[^Q4449]: [Q4449](../sources.csv) Z9-17
[^Q4455]: [Q4455](../sources.csv) Z16-23
[^Q4971]: [Q4971](../sources.csv) Z62-65
[^Q3234]: [Q3234](../sources.csv) Z10
[^Q5123]: [Q5123](../sources.csv) Z16-21
[^Q5315]: [Q5315](../sources.csv) Z2
[^Q5246]: [Q5246](../sources.csv) Z17-21
