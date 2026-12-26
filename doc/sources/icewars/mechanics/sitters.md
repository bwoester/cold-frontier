---
type: historical-mechanic
title: Accountsitter and delegated permissions
sources:
  - id: Q5226
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0002
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0053
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0201
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1007
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1151
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2343
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2627
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3208
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3518
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4636
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4908
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5215
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5105
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2367
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5108
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3177
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3861
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4058
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4360
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5076
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4059
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2725
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4054
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4347
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5075
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5109
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3354
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2644
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1962
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4913
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1199
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0160
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0332
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5123
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0708
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0158
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5193
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0148
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2675
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2482
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0297
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2025
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2908
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0331
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3182
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0417
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3181
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0012
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0314
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0006
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1988
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2866
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4808
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4813
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Accountsitter and delegated permissions

Can a substitute read an instruction, act on it and undo the order?
Compare the owner's [login](account-access.md) with the tests for
[inactivity](inactivity.md).

## Who could do what?

*Einstellungen* changes from a short list to entries for fleet commands
and sitter rights, then a link labelled five logins and later fifteen.
In revision 9979 *Administration* appears where earlier lists linked
directly to vacation and deletion. The separate Administration index
still lists both. A link can move without the action disappearing.
The menus neither document the defaults nor grant access.[^Q0002][^Q0053][^Q0201][^Q1007][^Q1151][^Q2343][^Q2627][^Q3208][^Q3518][^Q4636][^Q4908][^Q5215][^Q5105]

| Test                                            | Reported observation                                                                                                                                  | Limit                                                                                                                                        |
| ----------------------------------------------- | ----------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| Inspect *5 letzte Logins* or *15 letzte Logins* | Both describe times with sitter entries marked separately.[^Q2367][^Q5108]                                                                            | Labels differ. Neither proves retention duration, a unique human identity or what the user did.                                              |
| Use *Full-Login*                                | The ordinary login has full rights. The rule limits a player to one such account.[^Q3177][^Q3861][^Q4058][^Q4360][^Q5076]                             | *Multi* rules out a return in one edit and allows it after 14 days in later ones.[^Q2482][^Q3354][^Q4059]                                    |
| Use *Sitter-Login*                              | The dedicated mode can be used across many accounts. Examples exclude reading messages and selecting *Herrscherinfo*.[^Q2725][^Q4054][^Q4347][^Q5075] | The owner can restrict even entry. A login does not confer every action.[^Q5109]                                                             |
| Permit fleet dispatch                           | The guide allows sending to the owner's other planets or bases and bars foreign destinations. Recall is a separate permission.[^Q5109]                | Compare [fleet delegation](fleet-control.md). Trade permissions also appear. A universal ban on all economic interaction would be too broad. |

## What could a sitter do with a request?

Suppose the owner wants a building started while away. The May 2004
guide *Wann brauche ich einen Accountsitter?* suggests finding help
in the alliance forum for an absence of a day or more **or** for
missed afternoons and evenings. Falling in the *Highscore* is the
writer's concern. The guide sets no minimum absence and promises
neither an automatic penalty nor a volunteer.[^Q0160][^Q0332]

**Who receives the instructions?** The owner sets a distinct
*Sitterpasswort*, contacts the chosen player by in-game message,
leaves construction wishes and is advised to change the sitter
password afterwards. The early route goes through *Einstellungen*
and *Passwörter*. Revision 10924 goes via *Administration* and
*Mailoptionen & Passwörter*. The linked title is still *Passwörter*.
The sitter's guide describes a separate login option. This is a
historical account of the handover.[^Q0160][^Q0332][^Q0708][^Q5123][^Q4908][^Q5105][^Q0158]

Receiving the owner's message as a player is different from opening
the owner's inbox. Both guide readings exclude **sending and reading**
messages as the sitter, changing settings or passwords and launching
attacks. The FAQ also excludes the alliance menu. The login history
marks sitter visits. It cannot verify that a request was read or
completed.[^Q0160][^Q0332][^Q5123][^Q2725][^Q5193][^Q5108]

**A possible action still needs permission.** Both readings mention
starting buildings and research, setting taxes and adjusting conversion
of *[Eis](../resources/eis.md)* to *[Wasser](../resources/wasser.md)*, *[Eisen](../resources/eisen.md)* to *[Stahl](../resources/stahl.md)* and *Stahl* to what the first
calls *W4A*. The later link reads *VV4A*. The spelling alone gives
no evidence of a fourth conversion. The later guide explicitly points
to *Sitterberechtigungen*.[^Q0160][^Q0332][^Q5123]

- The permissions articles distinguish entry, building starts and
  cancellations, taxes, conversion and research. Starting research
  and cancelling it are separately listed. In the later account,
  queueing multiple buildings and building on all planets have
  their own controls. Recommendations do not establish defaults.[^Q0148][^Q5109]
- The companion advice assumes the sitter checks *Notizblock* and
  records what was built if the owner left it blank. A later permission
  can withhold notebook access. An inaccessible request and an empty
  notebook could therefore require different explanations. Revision
  10924 also suggests *PostIts*. *Stickit* describes saving a note and
  its position. Whether the same permission covers both is open.[^Q0158][^Q5123][^Q5109][^Q2675]
- A June 2004 permissions author recommends enabling dispatch for
  raids despite the May guide excluding attacks. The later guide
  explicitly bars dispatch to foreign planets. The separate controls
  allow supplies to the owner's other planets or bases and distinguish
  recall and resource trading. A change of rules, different meanings
  of attack and mistaken advice remain possible. Compare
  [fleet delegation](fleet-control.md) and [ship orders](ship-orders.md#can-a-sitter-cancel).[^Q0148][^Q0160][^Q0332][^Q5123][^Q5109][^Q5193]

A sitter visit, a [switch of full accounts](account-access.md#what-did-logout-change)
and [Urlaubsmodus](vacation.md#what-continued-during-urlaubsmodus) have different
conditions. The vacation guide recommends a sitter as an alternative
and disallows login during leave. Neither an exception for substitutes
nor the fate of an accepted order after permission is withdrawn is
documented here.[^Q2644][^Q4059][^Q1199][^Q5109]

## Which rights could change independently?

The owner could temporarily block sitter entry. Once inside, a sitter
might see an unfamiliar display of resources, lack access to instructions
or have permission for only one step of an operation. Neither a visible
control nor the author's advice to enable it establishes the initial
setting or a successful command.[^Q1962][^Q4913][^Q0158][^Q0148][^Q0297][^Q2025][^Q2908][^Q5109]

**Reading the permission lists.** Compare the June 2004 edit with
revision 8542 (October 2006) and 9094 (May 2007). The latter adds a
parent menu and changes spelling. The two layouts of 9094 preserve
the same controls.[^Q0148][^Q0297][^Q2025][^Q2908][^Q5109]

- **Building.** Starting and cancelling active work were separate
  permissions. The early writer could not explain *Abreissen*. The
  later list calls it ineffective and distinguishes multiple queue
  entries, building on all planets and toggling *[Baufreiminuten](../resources/baufreiminuten-balance.md)*.
  Changing minute use differs from the profile option to turn it off
  automatically. Trace [two accepted orders](construction-orders.md#could-the-sitter-undo-the-second-order).[^Q0148][^Q0297][^Q2025][^Q2908][^Q5109][^Q2866]
- **Research.** The early writer recommends similar settings for
  starting and stopping research. The later writer considers permission
  to interrupt it unusual. The sitter guide warns against tying up
  research for four days when an eleven-hour topic was available. These
  are judgments about trust and choice. Neither duration is a limit.[^Q0148][^Q2025][^Q5109][^Q0158][^Q0331][^Q3182]
- **Ships and defence.** One early heading groups starts and stops,
  with defence demolition listed separately. Later lists separate ship
  starts and cancellations and specify guns for defence orders. Under
  *Verteidigung abbrechen* the explanation describes dismantling. It
  remains unclear whether this allowed cancelling unfinished work,
  removing guns already in place or both.[^Q0148][^Q0297][^Q2025][^Q2908][^Q5109]
- **Movement and trade.** The early author would match recall to
  dispatch. The later one warns of wartime risk. The FAQ lists resource
  transport. Buying and selling resources through the *[Handelsgesellschaft](../buildings/handelsgesellschaft.md)*
  appear together in the permissions text. Ship purchases have their own
  early entry. Its later omission cannot date a prohibition. The later
  list also gives the owner a separate veto on *Massdriver* use.[^Q0006][^Q5193][^Q0148][^Q2025][^Q5109]
- **Managing shortages.** Adjusting taxes could affect mood. A separate
  control covers conversion amounts. The guide's warning about losing
  25 [chemical elements](../resources/chemische-elemente.md) per hour illustrates a budget to watch. It
  specifies no automatic stop or required rate.[^Q0148][^Q5109][^Q0158][^Q0331][^Q3182]

**Who was actually signed in?** *Was ist ein Sitterpasswort?* reports
complaints about suspension after forgetting sitter mode. Yet the same
source restricts a dedicated sitter credential to that mode. The report
does not identify which credential was used or show a failed attempt
causing a sanction. The earlier label for *Mailoptionen & Passwörter*
leads to *Passwörter*. The later target has no reviewable article
under that exact title here.[^Q0417][^Q3181][^Q0314]

The March 2004 *Passwörter* variants and February 2005 edit describe
immediate replacement of the ordinary password after verification and
confirmation. They report unrestricted choice, offer security advice
and mention an initial value for sitter access. Creating or updating
a wiki account required a separate action. The wiki name could follow
the game name or be chosen separately, with later changes limited to
letters and digits.
The text describes an update on each press. Continuous synchronisation
and the fate of open sessions remain unknown.[^Q0012][^Q0314][^Q0708]

**Changing access mid-session.** The guide adds a chat tool for managing
multiple sign-ins in November 2004. Revision 5263 retains it. That is
no evidence of automatic play. Switching accounts by direct login and
the automatic logout reported on a network address change are separate
cases. The profile could disable that address check. Neither case
describes a revocation. The sources leave open when a changed grant
reached an active sitter, whether a pending command was checked again
or whether an accepted job survived.
Two captures of the same index during [XII](../history/round-history.md) in
June 2012 merely link to *Accountsitter*.[^Q0158][^Q0331][^Q3182][^Q2644][^Q1988][^Q2866][^Q4808][^Q4813][^Q5226]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Bauen and the Bauschleife](construction-orders.md)
- [FAQ and Kleine Hilfen as evidence for player actions](../analyses/player-help.md)
- [Flotten and the limits of command](fleet-control.md)
- [Inactivity and removal of accounts](inactivity.md)
- [Mailoptionen and recovering access](account-recovery.md)
- [Ordnermanagement and message retention](message-folders.md)
- [Player shortcuts, warnings and order settings](player-controls.md)
- [Registration, logins and switching accounts](account-access.md)
- [Timeline and personal milestones](timeline.md)
- [Urlaubsmodus and incoming fleets](vacation.md)

<!-- /icewars:links -->

[^Q5226]: [Q5226](../sources.csv) Z6-15
[^Q0002]: [Q0002](../sources.csv) Z1-8
[^Q0053]: [Q0053](../sources.csv) Z1-11
[^Q0201]: [Q0201](../sources.csv) Z1-11
[^Q1007]: [Q1007](../sources.csv) Z1-12
[^Q1151]: [Q1151](../sources.csv) Z1-12
[^Q2343]: [Q2343](../sources.csv) Z1-12
[^Q2627]: [Q2627](../sources.csv) Z1-3
[^Q3208]: [Q3208](../sources.csv) Z1-3
[^Q3518]: [Q3518](../sources.csv) Z1-3
[^Q4636]: [Q4636](../sources.csv) Z1-3
[^Q4908]: [Q4908](../sources.csv) Z1-3
[^Q5215]: [Q5215](../sources.csv) Z1-3
[^Q5105]: [Q5105](../sources.csv) Z1-2
[^Q2367]: [Q2367](../sources.csv) Z1-2, L59
[^Q5108]: [Q5108](../sources.csv) Z1-3, L54
[^Q3177]: [Q3177](../sources.csv) Z1-4
[^Q3861]: [Q3861](../sources.csv) Z1-4
[^Q4058]: [Q4058](../sources.csv) Z1-4
[^Q4360]: [Q4360](../sources.csv) Z1-4
[^Q5076]: [Q5076](../sources.csv) Z1-4
[^Q4059]: [Q4059](../sources.csv) Z1-6, Z7-16, Z17-21
[^Q2725]: [Q2725](../sources.csv) Z1-4
[^Q4054]: [Q4054](../sources.csv) Z1-4
[^Q4347]: [Q4347](../sources.csv) Z1-4
[^Q5075]: [Q5075](../sources.csv) Z1-4
[^Q5109]: [Q5109](../sources.csv) Z1-6, Z7-20, Z21-32, Z33-43, L84, L124-125
[^Q3354]: [Q3354](../sources.csv) Z1-6, Z7-15, Z16-20
[^Q2644]: [Q2644](../sources.csv) Z1-2, L58-61
[^Q1962]: [Q1962](../sources.csv) Z1-4, Z5-6, L41-42
[^Q4913]: [Q4913](../sources.csv) Z1-4, Z5-6
[^Q1199]: [Q1199](../sources.csv) Z1-8, L36-44
[^Q0160]: [Q0160](../sources.csv) Z1-7, Z8-19, Z20-33, Z34-41, L34-97
[^Q0332]: [Q0332](../sources.csv) Z1-7, Z8-19, Z20-33, Z34-41, L35-76
[^Q5123]: [Q5123](../sources.csv) Z1-8, Z9-15, Z16-28, Z29-39, Z40-46, L53-62, L71-108
[^Q0708]: [Q0708](../sources.csv) Z1-8
[^Q0158]: [Q0158](../sources.csv) Z1-9, Z10-18, Z19-27
[^Q5193]: [Q5193](../sources.csv) Z27-28
[^Q0148]: [Q0148](../sources.csv) Z1-6, Z7-14, Z15-22, Z23-30, L102
[^Q2675]: [Q2675](../sources.csv) Z1-3
[^Q2482]: [Q2482](../sources.csv) Z1-8, Z9-13, Z14-16
[^Q0297]: [Q0297](../sources.csv) Z1-6, Z7-14, Z15-22, Z23-30
[^Q2025]: [Q2025](../sources.csv) Z1-6, Z7-20, Z21-32, Z33-42
[^Q2908]: [Q2908](../sources.csv) Z1-6, Z7-20, Z21-32, Z33-43
[^Q0331]: [Q0331](../sources.csv) Z1-9, Z10-18, Z19-27, Z28
[^Q3182]: [Q3182](../sources.csv) Z1-9, Z10-18, Z19-27, Z28
[^Q0417]: [Q0417](../sources.csv) Z1-10
[^Q3181]: [Q3181](../sources.csv) Z1-7
[^Q0012]: [Q0012](../sources.csv) Z1-5
[^Q0314]: [Q0314](../sources.csv) Z1-8
[^Q0006]: [Q0006](../sources.csv) Z14-15
[^Q1988]: [Q1988](../sources.csv) Z52-53
[^Q2866]: [Q2866](../sources.csv) Z32-33, Z88-89
[^Q4808]: [Q4808](../sources.csv) Z61
[^Q4813]: [Q4813](../sources.csv) Z61
