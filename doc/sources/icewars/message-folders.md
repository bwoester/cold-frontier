---
type: historical-mechanic
title: Ordnermanagement and message retention
sources:
  - id: Q0138
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0340
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1689
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2759
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5064
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2725
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0325
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2758
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0070
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0202
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1035
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2339
    resource: sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4891
    resource: sources.csv
    x-cf-aspects: [mechanics]
---
# Ordnermanagement and message retention

**What happens to the messages if I delete a folder?** With a scan
still inside, the player should find no *Löschen* control for that
folder. The instructions say to delete the messages first. The
folder must be empty. This rules out using that button to delete a
whole batch in the described interface. Whether a player could
empty it by moving existing messages elsewhere is unclear.[^Q0138][^Q2759]

## Which actions belonged to the player?

In the *Nachrichtenzentrale*, open *Ordnermanagement* beside
*Eigene Ordner*. The July 2004 text survives in three layouts.
Revision 9042 adds the parent link *Nachrichten*. Its two copies
display different hours on either side of midnight in May 2007.
The actions and restrictions agree throughout.[^Q0138][^Q0340][^Q1689][^Q2759][^Q5064]

| Player action    | Object and timing                                                                                          | Limit of the evidence                                                                                                                                            |
| ---------------- | ---------------------------------------------------------------------------------------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Create (Z6–9)    | Enter a name and confirm with *hinzufügen*. The new folder then appears.                                   | Simple letters and digits. No spaces or umlauts. The listed punctuation exceptions are `-`, `/` and `.`. A slash does not establish a hierarchy.[^Q0138][^Q5064] |
| Reorder (Z10–23) | Change the numbers and press *Neuordnen*. The example immediately displays the folders in ascending order. | No tie rule or sorting of messages within a folder is given.[^Q0340][^Q1689]                                                                                     |
| Rename (Z24–25)  | Replace the current name and press *Ändern*.                                                               | Duplicate names, validation on rename and the fate of filters pointing there are unspecified.[^Q1689][^Q2759]                                                    |
| Remove (Z26–29)  | Press *Löschen* next to the empty folder. Clearing its contents is a separate step.                        | The guide says nothing about a newly arriving message competing with deletion or about recovery.[^Q2759][^Q5064]                                                 |

A player could organise scans by region or keep reports on a world
before and after [bombing](bombing.md). These are suggested uses.
They establish neither automatic pairing nor a permanent archive.
The sitter description excludes reading messages. It supplies no
separate right to manage folders. See [account access](account-access.md).[^Q0138][^Q2725]

## Why might a report be missing?

**Routing.** A sender filter can file incoming player messages, mark
them read immediately so they do not appear as new, or delete them
immediately. The fleet examples distinguish the other party from the
initiator. Filtering for oneself as counterpart selects transports
to one's own worlds in the example. Filtering for oneself as initiator
covers one's transports regardless of destination. A failed attack can
also be matched by opponent, initiator, coordinates and outcome. For
returning ships the previous command matters. The guides also mention
marking returns read. They give no precedence for overlapping filters
and do not explicitly extend immediate deletion to every fleet report.[^Q0325][^Q2758]

**Retention.** In the July and November 2004 *Nachrichten* edits,
read messages and alliance messages expire after 14 days. Diary
entries, news and online help texts are described as permanent.
The June 2005 edit explicitly includes messages in player-created
folders in the 14-day rule. Revisions 8620 and 10565 retain that
sentence. It specifies neither the starting event nor whether
unread items in a custom folder are treated differently. There is
no promise that filing or renaming resets the clock.[^Q0070][^Q0202][^Q1035][^Q2339][^Q4891]

**Consequence for reconstruction.** A return may generate a report
without a visible new-message flag. Later the report itself may
be gone. Neither observation establishes what the fleet delivered.
Compare [fleet visibility](fleet-control.md#who-sees-an-update)
and [transport receipts](freight.md). A dated sequence of arrival,
filing, first read and removal would help distinguish the possible
expiry clocks.[^Q0070][^Q2758][^Q4891]

[^Q0138]: [Q0138](sources.csv) Z1-5, Z6-9, Z10-23, Z24-29, L34-50, L55-81
[^Q0340]: [Q0340](sources.csv) Z1-9, Z10-23, Z24-29, L35-67
[^Q1689]: [Q1689](sources.csv) Z1-9, Z10-23, Z24-29, L36-68
[^Q2759]: [Q2759](sources.csv) Z1-9, Z10-23, Z24-30, L58-90, L96
[^Q5064]: [Q5064](sources.csv) Z1-9, Z10-23, Z24-30, L53-85, L91
[^Q2725]: [Q2725](sources.csv) Z1-4
[^Q0325]: [Q0325](sources.csv) Z3-5, Z6-13, Z14-17, L39
[^Q2758]: [Q2758](sources.csv) Z3-5, Z6-13, Z14-18, L62
[^Q0070]: [Q0070](sources.csv) Z1, Z9-16, L34
[^Q0202]: [Q0202](sources.csv) Z1, Z16
[^Q1035]: [Q1035](sources.csv) Z1-4, Z24, L32-34
[^Q2339]: [Q2339](sources.csv) Z2-5, Z16, L60-62
[^Q4891]: [Q4891](sources.csv) Z2-5, Z16, L55-57
