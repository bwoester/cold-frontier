---
type: historical-mechanic
title: Energiemangel and other supply failures
sources:
  - id: Q0013
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0237
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0414
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0779
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1197
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4471
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4788
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5252
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3468
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3114
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4113
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4103
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1030
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5193
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3470
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5143
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1691
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4391
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3817
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4944
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0008
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0083
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0231
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1315
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4149
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5131
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2999
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3333
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Energiemangel and other supply failures

**Empty storage alone is a poor test.** The most specific power warning
requires both zero stored [Energie](../resources/energie.md) and negative production on the affected
planet. It describes failure of research and conversion buildings there.
The same wiki also reports half production for two other activities.
It supplies no single factor for the colony.[^Q5252][^Q3468]

## What still works?

“Direct” means an explicit wiki statement. “Conflict” marks competing
descriptions. “Open” means the source supplies a normal input or cost
but no shortage response. A question mark leaves that detail unresolved,
including whether staff stay assigned. No controlled outage trace
accompanies these claims.

| Trigger                                                                | Activity                                                               | Remaining output          | Ongoing cost           | Recovery             | Evidence                         |
| ---------------------------------------------------------------------- | ---------------------------------------------------------------------- | ------------------------- | ---------------------- | -------------------- | -------------------------------- |
| Empty + negative power                                                 | Local research                                                         | None despite displayed FP | Lab bills?             | Power needed, delay? | Direct[^Q5252][^Q3114]           |
| Energiemangel                                                          | Eisenminen, Chemiewerke                                                | Half                      | Power and crew?        | Automatic?           | Direct, threshold?[^Q3468]       |
| Power short or absent                                                  | [Stahl](../resources/stahl.md), VV4A, [Wasser](../resources/wasser.md) | Impaired or none          | Material and power?    | Check settings       | Conflict[^Q3468][^Q3114][^Q5252] |
| Power short                                                            | Ice extraction                                                         | ?                         | Work and crew?         | ?                    | Open[^Q4113][^Q3468]             |
| No [Eisen](../resources/eisen.md), Stahl or [Eis](../resources/eis.md) | Corresponding conversion                                               | ?                         | Other inputs?          | Buffer or queue?     | Open[^Q4113]                     |
| No [Chemie](../resources/chemische-elemente.md) or cooling water       | Dependent generators                                                   | ?                         | Other inputs and mood? | Can they start cold? | Open[^Q4113]                     |
| Chemie shortage                                                        | Scanner                                                                | Outage                    | Secondary draw?        | ?                    | Direct, type?[^Q1691][^Q4391]    |
| Last Chemie lost during deficit                                        | Orbital yards                                                          | Current ships finish      | Lifting costs extra    | Player lifts yard    | Direct[^Q4944]                   |
| No water distributed                                                   | Residents                                                              | Mood falls, lives at risk | Demand may fall        | Serve again          | Direct, rate unclear[^Q3817]     |

See [production displays](production-display.md), [water and staffing](water-shortage.md)
and [orbital recovery](../scenarios/orbital-recovery.md) for the witnesses behind the exceptions.

## Where the accounts diverge

The March 2004 *Ressourcen* text stresses dependence on power. An October
edit gives the two-part test. A later link to *Energiemangel* connects
the articles. By February 2005 the warning explicitly locates the
failure on the planet.[^Q0013][^Q0237][^Q0414][^Q0779] The condition persists through
8498 and the layouts of 11979. The latter was edited in July 2011.
Its June 2015 capture supplies no new round-specific evidence.[^Q1197][^Q4471][^Q4788][^Q5252]

In the May 2008 edits, *Fallen* (10894) describes no production without
power, while *Energiemangel* (10910) qualifies the effect on conversion.
One possible reading distinguishes total loss from insufficient supply.
Another is imprecise or obsolete advice. Neither article gives a curve
or a second threshold. See [earlier versions and manual controls](conversion.md#which-shortage).[^Q3114][^Q3468][^Q4113]

**Research has separate gates.** *Forschung* requires energy in store to
begin. The FAQ repeats that research fails during Energiemangel.
Whether an empty, balanced colony can start or continue work stays
open.[^Q4103][^Q1030][^Q5193] Cancelling loses investment and idle FP lapse.
Neither tells us whether an outage cancels an order, suppresses future
points alone or affects other planets' contributions.[^Q4103][^Q5252]
The building tables illustrate the exposure. The *[kleines Forschungslabor](../buildings/kleines-forschungslabor.md)*
pairs 25 FP with 20 energy per hour. [Area 42](../buildings/area-42-unterirdischer-forschungskomplex.md) pairs 185 with 380 energy
and 50 Chemie. The later table also charges *[Geheimes Vulkanlabor](../buildings/geheimes-vulkanlabor.md)*
both inputs. No rule assigns priority or states which bill survives an
interruption.[^Q3470][^Q5143]

The August 2013 edit lies in the [final round window](research-penalty.md#how-strong-is-the-dating).
It cannot date the outage rule to that round or to XII.[^Q5143]

**Other consumers.** *Startseite* names scanner failure through lack of
Chemie. The [Flottenscanner](../buildings/flottenscanner.md) lists 20 Chemie and 25 Energie, *[orbitaler Galaxienscanner](../buildings/orbitaler-galaxienscanner.md)* lists 50 Chemie. The warning identifies neither model.
A reservation option explicitly concerns User2User trade in one settings
account. It cannot establish production reservations or debts.[^Q1691][^Q4391][^Q0008]

## Which output was halved?

**Only two collective terms.** The May and July 2004 texts and revision
7497 discuss research and conversion. In May 2008 revision 10910 says
*Eisenminen* and *Chemiewerke* produce half as much. The three layouts
repeat one reading. Neither term links to a model. No round is named.[^Q0083][^Q0231][^Q1315][^Q3468][^Q4149][^Q5131]

- **Iron.** The [generic definition](steelworks.md#which-prerequisite-counts) and the small
  and large mine rows make those tiers plausible. Including the
  separately named iron complex requires another inference.[^Q2999][^Q4113]
- **Chemicals.** The list names two factories and one factory
  complex. Applying *Chemiewerke* to any of them is an inference.
  There is no stated extension to ice, moon mines or remote devices.[^Q3468][^Q4113]

**Half of what?** The sentence concerns output. It does not identify
the denominator as listed, modified or recently achieved production.
Halving output does not establish half the work or half the energy debit. A displayed
rate cannot establish a stock credit. Hold modifiers fixed and compare
the increment at two different densities to test the reference.[^Q3468][^Q3114]

**Stored power and supply.** The [owner clarification](https://github.com/bwoester/cold-frontier/issues/289)
adds a condition separate from the wiki evidence. A deficit with usable
reserves does not trigger halving. An empty store is necessary. Its
sufficiency is open. Apply these distinctions to each family separately.

- With adequate supply, establish a staffed baseline with free space.
  During a buffered deficit, follow the falling store until it empties.
- At zero stock, balanced inflow can still cover demand. Some inflow
  below demand leaves a shortfall. No inflow leaves the whole demand
  uncovered. Only the latter two fit the negative balance test for
  research and conversion. Neither proves how extractors settle.[^Q5252]
- After supply returns, players are advised to restore conversion
  settings and recheck power. For neither family do we know the
  duration, staff retention, pending progress, arrears or restart
  policy. Control separately for [strikes](strikes.md), [loss of workers](water-shortage.md)
  and [full chemical stores](storage.md). Iron is reported unlimited.[^Q3468][^Q3333]

### What if no power arrives?

**[Owner’s working hypothesis](https://github.com/bwoester/cold-frontier/pull/298#discussion_r5086305987).** With an empty store and no incoming
power, otherwise eligible extractors could deliver 50% of their
normally supplied output under otherwise identical conditions.
Compare each building with its own powered run at the same density,
staffing and modifiers. Partial supply below demand remains open.
The [startup example](../scenarios/cold-start.md#could-the-factories-power-a-mine-too) tests this alternative.

**Evidence boundary.** Revision 10910 names only the two families
above. Extending the hypothesis to other extractors, including ice,
goes beyond that evidence. No Cold Frontier rule follows from this
hypothesis.[^Q3468][^Q4149][^Q5131]

## Observations that would discriminate

These are proposed comparisons. No matched before and after balances
were found in the cited accounts.

1. Hold settings, staff, inputs and free storage fixed. Follow a deficit
   through the last stored unit. Contrast zero with balanced inflow,
   an uncovered deficit and zero inflow. Record displayed net, usable
   stock, actual debits, credited goods and FP per planet separately.
   A deficit with reserves never satisfies the explicit two-part test.
2. Supply a quarter, then half, then three quarters of demand. Half
   output in the middle case alone fits both a fixed cut and proportional
   operation. Compare individual buildings and exchange their order to
   detect priority. Repeat separately with only iron, steel, ice, water
   or chemicals missing and power held adequate.
3. Compare a short interruption with prolonged loss. Deliver one unit,
   then a sustained flow. Watch the first debit, first credit, work in
   progress, other inputs, staffing and any catch-up charge. Repeat
   without touching controls and then with a manual reset. Vary pulse
   spacing to look for delays, restart order or protection against
   repeated stops. A player's advice to buy energy establishes none of
   these policies.[^Q3468]

[Generation and cold starts](../scenarios/cold-start.md) · [Storage and offline updates](storage.md)

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Abkürzungsfimmel and the meaning of player reports](../analyses/player-shorthand.md)
- [Chemische Kriegsführung and recovery of orbital yards](../scenarios/orbital-recovery.md)
- [Eisabbau and changing Eisdichte](ice-extraction.md)
- [Energie](../resources/energie.md)
- [Evolutionsstufe and Highscore](../analyses/evolution-and-score.md)
- [From Eisen to Stahl](../scenarios/iron-and-steel.md)
- [Mondbergwerk](../buildings/mondbergwerk.md)
- [Produktionsübersicht and Fallen](production-display.md)
- [Reading the Liste von Förderungsgebäuden](../analyses/production-buildings.md)
- [Starting a colony without power or fuel](../scenarios/cold-start.md)
- [Umwandlung from input to output](conversion.md)
- [Wassermangel from the store to the workforce](water-shortage.md)
- [What counted as a resource in IceWars?](../analyses/resource-quantities.md)

<!-- /icewars:links -->

[^Q0013]: [Q0013](../sources.csv) Z13-16
[^Q0237]: [Q0237](../sources.csv) Z21-26
[^Q0414]: [Q0414](../sources.csv) Z25-26
[^Q0779]: [Q0779](../sources.csv) Z25-26
[^Q1197]: [Q1197](../sources.csv) Z87-88
[^Q4471]: [Q4471](../sources.csv) Z90-91
[^Q4788]: [Q4788](../sources.csv) Z90-91
[^Q5252]: [Q5252](../sources.csv) Z60, Z77-80, Z84-90, L154
[^Q3468]: [Q3468](../sources.csv) Z1-6, L74
[^Q3114]: [Q3114](../sources.csv) Z2-5, L64
[^Q4113]: [Q4113](../sources.csv) Z2-11, Z15-23, Z25-35
[^Q4103]: [Q4103](../sources.csv) Z2-6, Z9
[^Q1030]: [Q1030](../sources.csv) Z20-21
[^Q5193]: [Q5193](../sources.csv) Z22-23
[^Q3470]: [Q3470](../sources.csv) Z2-5, Z10-11
[^Q5143]: [Q5143](../sources.csv) Z11-12, Z36-37, Z44-45
[^Q1691]: [Q1691](../sources.csv) Z6
[^Q4391]: [Q4391](../sources.csv) Z17, Z22-23
[^Q3817]: [Q3817](../sources.csv) Z5-9
[^Q4944]: [Q4944](../sources.csv) Z4-14
[^Q0008]: [Q0008](../sources.csv) Z19-20
[^Q0083]: [Q0083](../sources.csv) Z1-5
[^Q0231]: [Q0231](../sources.csv) Z1-6
[^Q1315]: [Q1315](../sources.csv) Z1-6
[^Q4149]: [Q4149](../sources.csv) Z1-6, L76
[^Q5131]: [Q5131](../sources.csv) Z1-6, L53
[^Q2999]: [Q2999](../sources.csv) Z1
[^Q3333]: [Q3333](../sources.csv) Z28
