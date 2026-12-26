---
type: historical-mechanic
title: Krieg, declarations and peace terms
sources:
  - id: Q5166
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3193
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4946
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4930
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5189
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3188
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2874
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3147
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3833
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5226
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3196
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1490
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5179
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4134
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4051
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2714
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5080
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1999
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4987
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5195
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1378
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4311
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1048
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1156
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1206
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1483
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2462
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2606
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4989
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2903
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3204
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3525
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4679
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4849
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0513
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Krieg, declarations and peace terms

**A declaration and an offer had different effects.** The ordinary
*Krieg* guide calls the war official after declaration and a notice
to the opponent. Its peace requests still require a response. An
older *Krieg V2* account allows automatic acceptance of certain
proposals. *Krieg V3 - War of the Universe* expressly rules that
out. Check the regime before interpreting silence.[^Q5166][^Q3193][^Q4946][^Q4930]

## One conflict from both sides

Let A and B be alliances. A's HP, HC or iHC searches for B by name
or tag under *Allianzen → Politik*. A selects *Krieg erklären* and
gives a reason. The notice identifies the declaring alliance and
person. The guide then reports war, a red opponent in the ranking
and a diplomatic entry. No counter-signature, precise start instant
or right to retract the declaration is described. A forum thread is
recommended afterwards. See [who could act](diplomacy.md) and
[what each view showed](diplomatic-reports.md#what-could-an-observer-establish).[^Q5166][^Q5189]

**With the ordinary war active**, either side can initiate the
following requests. Take A as sender. After a confirmation prompt
A sees the request under *eigene Anträge*. B gets a contract notice,
a red prompt and the request under *fremde Anträge*. B can refuse,
removing the request. A can withdraw its pending request without
other reported effect. The notice alone tells us neither which
terms are active nor which officer may answer.[^Q5166][^Q3188]

| A's request             | If B accepts                        | Limit on the inference                                                                                 |
| ----------------------- | ----------------------------------- | ------------------------------------------------------------------------------------------------------ |
| *Kapitulation fordern*  | War ends. B loses.                  | Only one demand every two days. The text gives no clock origin or reset rule after withdrawal.[^Q5166] |
| *Kapitulation anbieten* | War ends. B wins, so A concedes.    | No equivalent delay is stated for an offer.[^Q5166]                                                    |
| *Frieden*               | War ends without a winner or loser. | No automatic acceptance or expiry is described.[^Q5166]                                                |
| *WingFrieden*           | Wings are excluded from this war.   | The text gives no end to the parent conflict and no separate signature by a Wing.[^Q5166][^Q2874]      |

**Same relationship, different requests.** Both sides may still see a
war while A has an unanswered surrender demand in one history and
has withdrawn it in the other. B has an opportunity to accept only
while the request exists. Compare both request lists before and
after withdrawal, then try a second demand. The guide never says
whether withdrawal releases the two-day limit. Once accepted there
is no documented undo. An acceptance racing a withdrawal has no
specified winner.[^Q5166]

## Which proposal changes the war?

| Regime                    | Who starts it and what is pending?                                                                                                                            | Response and effect                                                                                                                             | What can end it?                                                                                  |
| ------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------- | ------------------------------------------------------------------------------------------------- |
| Ordinary war              | A declares against B. Both then have the request menu.                                                                                                        | The guide reports notification and official war. It gives B no refusal step for the declaration.                                                | Accepted ordinary peace or capitulation. Wing peace concerns participation.[^Q5166]               |
| V2 as described for 0.696 | A selects terms during ordinary war. Q3193 speaks of A having declared. Q4946 only requires already being at war.                                             | B can accept early. Refusal depends on terms. Otherwise the account describes automatic acceptance after three days. V2 is reported separately. | The menu contracts to demanding or offering surrender. Only capitulation ends V2.[^Q3193][^Q4946] |
| V3                        | The page describes an extension of V2 with selectable options. It does not specify the initiating rank or require a previously active V2 in its instructions. | No automatic acceptance. A previous Wing peace is cleared. Exact response controls and clearing time unknown.                                   | Ordinary peace is possible again. No full list of end conditions is given.[^Q4930]                |

**Scope of the V2 rule.** Q3193 was edited in January 2008 during
0.696. Q4946, edited in January 2011, warns that the text describes
0.696 and the then-current round already differed. The change in
wording leaves a real test case. Could B initiate V2 after A declared
ordinary war? The shared passages cannot settle this. A chronicle of
0.696 reports controversial V2 declarations and account suspensions,
without an event log or a rule linking the two.[^Q3193][^Q4946][^Q3147][^Q3833][^Q5226]

### Three days from when?

**Illustrative test, no historical timestamps.** Suppose A submits
on 1 June at 12:00:00 UTC and B receives the notice at 12:05:00.
If the clock starts at submission and three days mean 72 elapsed
hours, the boundary is 4 June at 12:00:00, after 259,200 seconds.
Receipt would shift it five minutes later. The article does not
choose a clock, time zone, calendar convention or processing
precision. Its word for “otherwise” leaves the fate of an unanswered
refusable proposal unclear.[^Q3193][^Q4946]

| Time on 4 June | If no refusal ground applies                                                                                                    | If A selected 94% rebuilding credit                                                                             |
| -------------- | ------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------- |
| 11:59:59       | B can accept early. No refusal under this premise. Silence leaves the request pending.                                          | Refusal is described for less than 95%. Compare refusal and acceptance in separate runs.                        |
| 12:00:00       | Silence reaches the assumed automatic boundary. Try acceptance at the same instant. Which action takes effect first is unknown. | Race a refusal against any timeout. Neither timeout applicability nor precedence is established.                |
| 12:00:01       | If activation has occurred, the old proposal would no longer be pending. Verify both displays and the reduced menu.             | Could still be pending in the silent case. Check whether B can still refuse. No exact last instant is attested. |

Repeat with a withdrawal by A at each instant. The four ordinary
requests have an explicit withdrawal path. V2 and V3 proposals
lack that evidence. First check whether the control even exists.
If B first received the notice five minutes after submission, all
three probes would precede a receipt-based deadline. Repeat under V3 with no response. Elapsed
time by itself cannot activate it.[^Q5166][^Q4946][^Q4930]

**Why 94%?** The incomplete V2 list permits refusal below 95%.
At 95% that particular ground disappears. The other listed ground,
building hit points below 100%, is called unavailable. The author's
range begins at 100%. Hence even 95% is insufficient to classify a
proposal without the remaining terms. Two V2 labels could hide
different recruitment or targeting rules. Test a new admission and
the bomber's target menu separately.[^Q3193][^Q4946][^Q3196]

**Follow one offer.** Imagine that B refuses A's 94% proposal early.
Under the account above that blocks this change to V2. Nothing says
the original war ends. If B instead accepts, check the V2 entry and
try to offer ordinary peace. The restricted menu now excludes it.
B could offer surrender, leaving A to respond. Only after a
capitulation would this account support testing the promised post-war
credit. Whether V2 inherits every ordinary confirmation and withdrawal
step is unresolved.[^Q5166][^Q4946]

## Who is included when the terms change?

- **Membership.** Before a freeze an MV normally handles admissions.
  Under the active no-admissions option the participating alliances
  cannot admit. Compare application just before activation with
  approval just after. Neither a pending application nor its
  cancellation is described by that rule. A freeze on entry gives
  no rule for leaving. A Wing joining an alliance politically is
  a different command from admitting a player.[^Q5189][^Q5166][^Q4946][^Q4930]
- **Compensation.** Follow a member whose building is destroyed
  under a qualifying term. Compare remaining through capitulation,
  leaving just before it, and leaving then returning. The wording
  requires continued membership and warns of loss on exit. A simple
  membership check at capitulation and an uninterrupted-membership
  test disagree on re-entry. A freeze may prevent the return. A
  newcomer without a loss has no stated award merely for joining.
  Exit at the same time, expulsion, the payment instant and the
  effect of leaving just afterwards remain open.[^Q3193][^Q4946][^Q4930]
- **Version check.** V2 places that condition in a separate indented
  list. V3 nests it as a suboption. How can the latter be tested if
  the war ends in ordinary peace without capitulation? V3 depicts
  95% and only guesses the range. Award and subsequent use also
  differ. A genetics choice can restrict even war minutes. See
  [rebuilding credit and modifiers](bomb-recovery.md) and
  [spending minutes](construction-minutes.md).[^Q4946][^Q4930][^Q1490][^Q5179][^Q4134]
- **Wing.** Let A and B first agree to Wing peace. C then asks to
  join as a Wing. Separate that request, actual affiliation and
  participation. Compare a V3 proposal left unanswered with an
  accepted V3. Q4930 says a prior Wing peace is deleted. It gives
  no timing for deletion, treatment of a pending request, immediate
  inclusion of C or restoration after peace. No main option starts
  selected. The annotated default for the home-planet exception is
  subordinate to the smoke option. Even with ordinary-looking terms,
  check C's status independently.[^Q5166][^Q2874][^Q4930]

### A fleet already on its way

Suppose A launches a joint attack due at 18:00. B accepts ordinary
peace at 17:45. With the large communications building and no gate
crossing, the later recall guide still bars joint recall from 17:30.
Try at 17:29:59 and 17:30:00. The former precedes this particular
barrier. It cannot guarantee success. Passage through a first gate
can cut off recall earlier.[^Q4051][^Q2714]

A should check its [fleet overview and recall evidence](fleet-control.md).
B should compare [scanner warning](fleet-warning.md) and any battle
report with the political record. Protection by vacation mode is
a poor analogy. That guide expressly preserves incoming attacks,
whereas the peace text gives no rule to cancel, divert, permit or
recheck a launched attack. Community reactions to peacetime bombing
suggest it could occur. They do not prove this flight would arrive
or that an attack under a NAP would succeed.[^Q5080][^Q1999][^Q4987][^Q5195][^Q5166][^Q1378][^Q4311]

## What changed in the accounts?

The 2005 *Krieg* article jokes about escalating retaliation and
advises sending bombers from small yards to players with better
visibility. It pairs a large fleet with chemical supplies and
warns rich, poorly defended players. These are tactics. The 2006
versions add links on chemical warfare, fleet leadership and then
V2. Q2606 replaces *Atts* with *Angriff* and drops the leadership
link. A link date cannot establish introduction. Compare advice to
target yards, scanners or concealed stores.[^Q1048][^Q1156][^Q1206][^Q1483][^Q2462][^Q2606][^Q4989][^Q1999][^Q2903]

The longer 2008 reading places political instructions before that
advice. One layout marks the Wing link as missing. The 2011 reading
also links to V3. A table marker near the start shifts the declaration
from Z38–40 in Q5166 to Z39–41 in the other five longer states.
Q4930 was edited in January 2012 and captured in November 2013,
on opposite sides of Runde XII. The May 2013 genetics mention of
V2 cannot date its rules to XII either.[^Q3188][^Q3204][^Q3525][^Q4679][^Q4849][^Q5166][^Q4930][^Q5179][^Q5226]

**A separate lead.** *Krieg der Ressourcen* describes raiding
*Bierflaschen* to raise the raider's resource production and lower
the opponent's. The guide itself doubts whether a dedicated account
exists. A bottle in *[Ureinwohner](../features/ureinwohner.md)* is no independent confirmation.
Whether this variant operated, the affected resources, scale, duration,
stacking and reversal at peace are unknown. Keep it separate from
ordinary [loot](raids.md) and from the V2 and V3 option lists.[^Q3188][^Q5166][^Q0513][^Q4946][^Q4930]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Allianzen, membership and treasury authority](alliance-rights.md)
- [Bomb losses and post-war recovery](bomb-recovery.md)
- [Diplomatie, Nichtangriffspakt and Verteidigungsbündnis](diplomacy.md)
- [Flotten and the limits of command](fleet-control.md)
- [Kriegsübersicht and diplomatic visibility](diplomatic-reports.md)
- [Rundenlänge and the two alien chronicles](../history/round-history.md)

<!-- /icewars:links -->

[^Q5166]: [Q5166](../sources.csv) Z1-4, Z21-45, Z46-53, Z54-63, Z64-75, Z76-107, L102-116, L122-147, L154-157
[^Q3193]: [Q3193](../sources.csv) Z10-25, Z26-47, L83-92
[^Q4946]: [Q4946](../sources.csv) Z1, Z10-21, Z22-30, Z31-48, L53, L79-96
[^Q4930]: [Q4930](../sources.csv) Z1-13, L54-70
[^Q5189]: [Q5189](../sources.csv) Z15-18, Z21-23, Z46-61
[^Q3188]: [Q3188](../sources.csv) Z1-5, Z27-46, Z48-76, Z77-107, L113
[^Q2874]: [Q2874](../sources.csv) Z30-34
[^Q3147]: [Q3147](../sources.csv) Z19-22, Z27-30
[^Q3833]: [Q3833](../sources.csv) Z19-22, Z27-30
[^Q5226]: [Q5226](../sources.csv) Z6-13
[^Q3196]: [Q3196](../sources.csv) Z1-11
[^Q1490]: [Q1490](../sources.csv) Z19-20
[^Q5179]: [Q5179](../sources.csv) Z25-27
[^Q4134]: [Q4134](../sources.csv) Z1-4
[^Q4051]: [Q4051](../sources.csv) Z41-47
[^Q2714]: [Q2714](../sources.csv) Z1-2, L64
[^Q5080]: [Q5080](../sources.csv) Z1-3
[^Q1999]: [Q1999](../sources.csv) Z8-12
[^Q4987]: [Q4987](../sources.csv) Z1
[^Q5195]: [Q5195](../sources.csv) Z3-4, Z8-9
[^Q1378]: [Q1378](../sources.csv) Z1-6
[^Q4311]: [Q4311](../sources.csv) Z18-24
[^Q1048]: [Q1048](../sources.csv) Z1-28
[^Q1156]: [Q1156](../sources.csv) Z1-30
[^Q1206]: [Q1206](../sources.csv) Z1-31
[^Q1483]: [Q1483](../sources.csv) Z1-31
[^Q2462]: [Q2462](../sources.csv) Z1-31
[^Q2606]: [Q2606](../sources.csv) Z1-30
[^Q4989]: [Q4989](../sources.csv) Z21-32
[^Q2903]: [Q2903](../sources.csv) Z14-15
[^Q3204]: [Q3204](../sources.csv) Z1-5, Z27-46, Z48-76, Z77-107, L118
[^Q3525]: [Q3525](../sources.csv) Z1-5, Z27-46, Z48-76, Z77-107, L129
[^Q4679]: [Q4679](../sources.csv) Z1-5, Z27-46, Z48-76, Z77-108, L220
[^Q4849]: [Q4849](../sources.csv) Z1-5, Z27-46, Z48-76, Z77-108, L197
[^Q0513]: [Q0513](../sources.csv) Z3-5
