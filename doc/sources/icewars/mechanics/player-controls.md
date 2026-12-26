---
type: historical-mechanic
title: Player shortcuts, warnings and order settings
sources:
  - id: Q0008
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0094
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0320
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1988
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2410
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2866
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3725
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2908
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0105
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0334
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2365
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5153
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2675
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5123
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5109
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5102
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2648
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3564
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Player shortcuts, warnings and order settings

Which choices in the *Profil* changed the player's own commands?
Compare [the public view](player-settings.md) and [diplomatic filters](diplomatic-reports.md#what-did-a-missing-command-mean).

## Which settings could change an order?

The April 2004 texts, November 2006 edit and September 2007 edit
all distinguish filters from controls that affect spending. The seven
layouts below cover those versions. Repeated layouts add no independent
confirmation.[^Q0008][^Q0094][^Q0320][^Q1988][^Q2410][^Q2866][^Q3725]

1. **Protect a reservation.** An option prevents spending reserved
   resources. The authors limit its use to *User2User Handel*. Its
   default, release point and effect on an already accepted order
   are unspecified. Check [who could bind the account](trade-orders.md#who-could-bind-the-account)
   before inferring protection from a raid or a production cost.[^Q0008][^Q1988][^Q2866]
2. **Spend the last minute.** With automatic deactivation selected,
   a building order exhausting *[Baufreiminuten](../resources/baufreiminuten-balance.md)* switches off their
   use. New credit can then accumulate without being spent by
   accident. Changing the switch can be a [delegated action](sitters.md#which-rights-could-change-independently).
   A red warning about room in the queue is a separate option in the
   2007 edit. It places no order and promises no [time credit](construction-minutes.md).[^Q0008][^Q1988][^Q2866][^Q2908]
3. **Send a fleet.** A player can request a final review screen,
   exempt disposable probes from it and suppress warnings. The
   2007 edit also describes hiding subcommands and keeping boxes
   selected for cargo disclosure to the recipient, *Autoroute SG*,
   sparing civilian ships and *Jumpgate*. A default does not establish that the player used it. Check [cargo visibility](fleet-control.md),
   [route eligibility](flight.md) and [civilian losses](raids.md)
   separately. The text gives no way to bypass a prerequisite.[^Q0008][^Q1988][^Q2866]

### Could a hidden item still exist?

A player can hide buildings already at maximum and filter ships to
those with resources and space for at least one. Completed research
can be hidden **except the most recent completion**. The home page
can show local shipbuilding. The 2007 edit offers the entire yard
list instead, an option to skip shipbuilding confirmation, sorting
by colony or fleet type, base visibility and a return to the last
building. List order gives no execution priority.[^Q0008][^Q1988][^Q2866]

The trade page offers 10–200 entries. The 2007 edit separately gives
10–100 for messages. Players could turn off default building help
messages and later also contextual help and jokes about idle research.
A quiet inbox establishes neither active research nor a change in
[FP production](research.md). The reference to an attack effect
(*Defcon*) in the two later edits concerns the browser. The colour
changes, including a sitter variant, and the expressly ineffective
checkbox give no defensive bonus.[^Q0008][^Q1988][^Q2866]

## What survived navigation?

- **Shortcuts.** *Individuelle Scrollbox* can jump from one world's
  universe view to another world's build page. The expanded guide
  allows personal links, including an alliance forum. The later
  *Individuelles Dropdown-Menü* also describes such links. Neither
  establishes a new permission at the destination.[^Q0105][^Q0334][^Q2365][^Q5153]
- **Notes.** With *Stickit* the player saves both position and content
  of an editable note in the account. Wiki formatting examples may
  differ from the game. A guide suggests leaving sitter instructions
  there or in the notebook. The [notebook permission](sitters.md#what-could-a-sitter-do-with-a-request)
  can be withheld. Whether that also hides saved notes is unclear.[^Q2675][^Q5123][^Q5109]
- **Appearance.** The early profile offers alternative resource names,
  an approximate server clock, a one-character thousands separator,
  image and font controls and ordering of home-page blocks from
  1 to 9. *Skins* says the local options appear on selecting the
  local skin. Players can use their own graphics. A public listing
  needs a separate decision. Faster page loads are the author's
  claim about asset delivery. No production speed change follows.[^Q0008][^Q1988][^Q5102][^Q2648][^Q3564]

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Allgemeines Profil and what other players could see](player-settings.md)

<!-- /icewars:links -->

[^Q0008]: [Q0008](../sources.csv) Z16-20, Z21-30, Z31-40, Z41-49, Z50-65
[^Q0094]: [Q0094](../sources.csv) Z16-20, Z21-30, Z31-40, Z41-49, Z50-65
[^Q0320]: [Q0320](../sources.csv) Z16-20, Z21-32, Z33-44, Z45-53, Z54-69
[^Q1988]: [Q1988](../sources.csv) Z16-20, Z21-32, Z33-44, Z45-53, Z54-68, Z69-81
[^Q2410]: [Q2410](../sources.csv) Z16-20, Z21-32, Z33-44, Z45-53, Z54-68, Z69-81
[^Q2866]: [Q2866](../sources.csv) Z14-27, Z28-41, Z42-51, Z52-69, Z70-81, Z82-89, Z90-105
[^Q3725]: [Q3725](../sources.csv) Z14-27, Z28-41, Z42-51, Z52-69, Z70-81, Z82-89, Z90-105
[^Q2908]: [Q2908](../sources.csv) Z19-20
[^Q0105]: [Q0105](../sources.csv) Z1
[^Q0334]: [Q0334](../sources.csv) Z1
[^Q2365]: [Q2365](../sources.csv) Z1-3
[^Q5153]: [Q5153](../sources.csv) Z1-5
[^Q2675]: [Q2675](../sources.csv) Z1-4, Z6-13, Z14-17
[^Q5123]: [Q5123](../sources.csv) Z43
[^Q5109]: [Q5109](../sources.csv) Z39-40
[^Q5102]: [Q5102](../sources.csv) Z1-12
[^Q2648]: [Q2648](../sources.csv) Z1, Z15-26, Z38-42
[^Q3564]: [Q3564](../sources.csv) Z1, Z15-26, Z38-42
