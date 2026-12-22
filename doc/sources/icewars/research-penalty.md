---
type: historical-mechanic
title: Forschungsmalus and Forschungsbonus
sources:
  - id: Q3820
    resource: sources.csv
    x-cf-aspects: [research, history, balancing]
  - id: Q4103
    resource: sources.csv
    x-cf-aspects: [research, mechanics, balancing, society, history]
  - id: Q4922
    resource: sources.csv
    x-cf-aspects: [research, mechanics, balancing, society, history]
  - id: Q4211
    resource: sources.csv
    x-cf-aspects: [research, resources]
  - id: Q3785
    resource: sources.csv
    x-cf-aspects: [society, research, resources]
  - id: Q3492
    resource: sources.csv
    x-cf-aspects: [society, resources]
  - id: Q4921
    resource: sources.csv
    x-cf-aspects: [history]
  - id: Q5226
    resource: sources.csv
    x-cf-aspects: [history]
---
# Forschungsmalus and Forschungsbonus

**IceWars evidence.** A popular technology could get cheaper even while a
rare prerequisite kept it expensive. The accounts describe two factors on
normal cost. Neither uses alliance membership as the price variable.

## Two different populations

*Forschung* revision 11599 describes absolute adoption thresholds. At 50,
250, 500, 1,000, 2,000, 3,000 and 4,000 players with the target technology,
the reported discounts on research points are respectively 5%, 15%, 30%,
50%, 70%, 80% and 90%.[^Q3820]

Revisions 11833 and 12438 describe a later model. Their reading texts
match exactly. The structure hashes differ, including anchor markup.
These are two witnesses to one wording.[^Q4103][^Q4922]

- **Forschungsbonus.** From round 10.1 the wiki reports the share of all
  players who already have the **target**, with schedules varying by
  evolution stage. It gives no replacement table. It describes faster
  catch-up for late entrants and lower laboratory needs for *Solos* and
  *Buddler* willing to wait for better buildings or special planets.[^Q4103]
- **Forschungsmalus.** The text dates this to round 9 and says it takes
  effect from Evo 2. Look three predecessor levels back. The least widely
  completed research on that level governs the surcharge. For *große
  Schiffsrümpfe* the examples are *perfekte Waffeln dank Waffeleisen* and
  *Interstellares Vordringen*. When **each** reaches at least half the
  players the factor is 100% of normal. When only the researcher has
  reached that level the stated maximum is 400% of normal, or four times
  cost before the bonus. The intermediate curve is unspecified.[^Q4922]

Both factors can apply. The stated calculation is normal cost × bonus
factor × penalty factor. Five percent adoption in the wiki example is
a population share, not a quoted discount. The account leaves open
population eligibility, branches with no third level, rounding, affected
cost components beyond research points and when the price locks.[^Q4103][^Q4922]

## Deliveries and player incentives

Deliveries of resources to a *Raumstation* can reduce the **maximum**
penalty. The predecessor calculation remains separate. Prices, conversion
rate, payer, duration and the exact way a lower maximum enters the curve
are unknown.[^Q4103] The station article describes ship brokerage and
Stargate billing. It supplies no payment schedule for research.[^Q4211]
A station link cannot establish that allies could pay directly.

*Pushen* describes a different transfer. Suppliers let a newcomer skip
local extraction and concentrate on research buildings and expansion.[^Q3785]
The *Buddler* and *Fleeter* account also describes specialization and
the risk of losing a supplier.[^Q3492] **Inference.** A supplied leader
might reach rare branches earlier and afford more station deliveries.
A fast solo researcher could face the same penalty. Membership alone
does not measure either effect.

## How strong is the dating?

*Rundenlänge* puts round 9 in 2009–10 and 10.1 in 2010–11. The May 2009
research edit still lists absolute discounts. Silence about a penalty in
that section cannot date its introduction.[^Q3820][^Q5226] The August 2010
and August 2013 captures bracket XII, but both research edits predate that
round. The chronologies agree on 28 April 2012 to the 27 April 2013
transition. They disagree on the successor's name and end date
(*Runde delfin*, 1 May 2014 versus *Runde 666*, 11 May 2014). Preserve
both accounts.[^Q4103][^Q4922][^Q4921][^Q5226]

**Motivation.** The wiki explicitly describes slowing the leaders.[^Q4103]
Protecting solo players, slowing overall progression and creating a
resource sink are alternative hypotheses about design intent. The
[owner's question in #196](https://github.com/bwoester/cold-frontier/issues/196#issuecomment-7925920050)
concerns equally early starters with different outside support. It is
a project concern, separate from player recollections and historical
evidence. Compare fixed prices with and without deliveries first. No
historical measurement here establishes the size of that gap.

See the [Planetarer Supercomputer](planetary-supercomputer.md) for a
different use of “bonus” and the [pilot](README.md) for evidence handling.

[^Q3820]: [Q3820](sources.csv) Z13-22
[^Q4103]: [Q4103](sources.csv) Z13-24
[^Q4922]: [Q4922](sources.csv) Z13-24
[^Q4211]: [Q4211](sources.csv) Z1-2
[^Q3785]: [Q3785](sources.csv) Z1
[^Q3492]: [Q3492](sources.csv) Z14-20, Z26-28
[^Q4921]: [Q4921](sources.csv) Z6-7
[^Q5226]: [Q5226](sources.csv) Z6-10
