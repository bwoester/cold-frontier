---
type: historical-mechanic
title: Ordnermanagement and message retention
sources:
  - id: Q0138
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0340
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1689
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2759
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5064
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2725
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0325
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2758
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0070
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0202
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1035
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2339
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4891
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1129
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1942
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2760
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3502
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4056
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4682
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5201
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1691
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5123
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5116
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5020
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3102
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0047
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0190
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q1131
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5189
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2893
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4955
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q3134
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4175
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5035
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0115
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q0291
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q2409
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4820
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4845
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q4857
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5164
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
  - id: Q5226
    resource: ../sources.csv
    x-cf-aspects: [mechanics]
---
# Ordnermanagement and message retention

**What happens to the messages if I delete a folder?** With a scan
still inside, the player should find no *Löschen* control for that
folder. The instructions say to delete the messages first. The
folder must be empty. This rules out using that button to delete a
whole batch in the described interface. Whether a player could
empty it by moving existing messages elsewhere is unclear.[^Q0138][^Q2759]

## Did the Outbox keep every sent message?

The July 2004 *Nachrichten* account describes selected outgoing
messages. The sender enters the recipient, subject and text under
*Neue Nachricht verfassen*. It recommends ticking a box to preserve
the wording. Sending is described as irreversible. No acknowledgment
of reading is promised.[^Q0070]

The November edit says **all** messages sent to other players go into
the Outbox for two weeks. Yet the checkbox advice survives, even as
the writing instructions move below the categories. The text never
says what an unticked box does under the newer description. Possible
explanations include obsolete advice or an additional copy. A dated
comparison of the two settings and what the sender could retrieve
after two weeks would distinguish these possibilities.[^Q0202][^Q1035][^Q1129][^Q5201]

**What could the recipient do?** The *Petzen-Button* forwards the
received message to an administrator. The guide warns against insults
and names loss of the sender's account as a possible extreme outcome.
It describes neither an automatic penalty nor a deletion of the
reported message by the button.[^Q0070][^Q1035][^Q5201]

**Could a player see every message?** The colony overview can flag
new messages, alliance notices and diary entries for retrieval in
*Nachrichten*. A *Sitter-Login* excludes reading messages and the
sitter guide also excludes sending. [Blocking a sender](#who-could-see-a-private-message)
can also suppress notices. Storage of blocked mail is unclear. Compare [delegated access](sitters.md)
and [filters and expiry](#why-might-a-report-be-missing).[^Q1691][^Q2725][^Q5123][^Q5116]

## Who could see a private message?

*Ingame-Message* or *IGM* denotes the game's internal messaging
function. A joke attributes access to all IGMs to one individual.
The three layouts repeat the same joke. The documented action is
narrower. The recipient can forward a particular message with the
*Petzen-Button*. Neither general staff access nor a guarantee that
only reported mail was readable follows.[^Q2893][^Q4955][^Q3134][^Q4175][^Q5035][^Q1035]

**Block or filter?** In *MsgBlock* the recipient lists a sender.
Two layouts say the recipient does not get that player's messages.
The settings articles add that even the notice disappears.
This differs from [marking a received message read](#why-might-a-report-be-missing).
There is no evidence here of a sender warning, retroactive deletion,
delivery on unblocking or suppression of system reports about that
player.[^Q0115][^Q0291][^Q2409][^Q5116][^Q0325][^Q2758]

**A different channel.** An edit dated 21 July 2012, within the
[Runde XII window](../history/round-history.md), describes opening chat from
*Hilfe & Chat*. It generates a nickname and connects the player
without a separate client. The June 2012 capture still describes
an external client. The first surviving capture of the added option
is August 2013. All three layouts carry revision 12903. The edit
cannot date rollout. Chat access alone says nothing about an IGM
block, account identity or alliance authority.[^Q4820][^Q4845][^Q4857][^Q5164][^Q5226]

## Who received which report?

| Category               | Whose information and when?                                                                                                                | What remains uncertain?                                                                |
| ---------------------- | ------------------------------------------------------------------------------------------------------------------------------------------ | -------------------------------------------------------------------------------------- |
| Nachrichten            | A recipient sees mail from another player.[^Q0070][^Q5201]                                                                                 | A saved outgoing copy cannot prove delivery.                                           |
| Transportberichte      | Reports concern ships arriving or returning. A return filter can select the previous order.[^Q1035][^Q2758]                                | The description leaves the full recipient list and successful unloading open.          |
| Sondierungsberichte    | Own and foreign espionage activity.[^Q1129]                                                                                                | No guarantee that both parties see identical fields.                                   |
| Geosondierungsberichte | Own successful geoscans of uninhabited worlds by scouts or probes.[^Q1942]                                                                 | A failed scan can also produce a message. The failure category is unspecified.[^Q5020] |
| Kampfberichte          | Attacker sees successes and failures. Defender gets an account of the attack. Both receive a summary after combat.[^Q2339][^Q2760][^Q3102] | Loot reported after battle does not confirm delivery at home.                          |
| Allimessages           | The guide reserves authorship to alliance HCs. Recipients can be all members, HCs, individuals or groups.[^Q0070][^Q5201][^Q0047][^Q0190]  | A choice of audience gives no additional sending rights.                               |

A failed scan and an incomplete scan are also different. The latter
can leave question marks in individual fields. See [scan results](scouting.md#which-report)
and [what a returning fleet can establish](freight.md).[^Q5020]

**Other categories.** *Events* has a menu entry without a trigger
rule. *Tagebuch* is described as continually updated. *News* includes
official announcements, *Onlinehilfe* help texts and *Adminnews*
details of changes. The later wording only suggests that an explanation
might be found there. The permanent retention statement names diary,
news and help. It does not separately settle *Adminnews* or *Events*.
See [event evidence](events.md).[^Q0070][^Q1129][^Q5201]

## Could a message be there but unreadable?

The May 2006 writing guide illustrates bold, italic, underlined,
small and coloured text. Its example uses `s` for small type.
It allows nested tags, calls the examples potentially incomplete
and warns that black text disappears against a black background.
White is the stated default. The November edit corrects its spelling.
The alliance guide also directs writers to the formatting instructions.[^Q1129][^Q1942][^Q2339][^Q2760][^Q1131][^Q5189]

The April 2008 edit names VGA colours and adds hexadecimal codes.
Five layouts preserve this explanation. The rendered examples show
how the wiki explains the tags. They give no exhaustive list of inputs
accepted by the game. Poor contrast is a different problem from losing
a message to a filter.[^Q3502][^Q4056][^Q4682][^Q4891][^Q5201]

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
separate right to manage folders. See [account access](sitters.md).[^Q0138][^Q2725]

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

<!-- icewars:links -->

[IceWars](../README.md) › [Mechanics](README.md)

**Referenced by**

- [Abkürzungsfimmel and the meaning of player reports](../analyses/player-shorthand.md)
- [Flotten and the limits of command](fleet-control.md)
- [Raumschiffsdaten and ship roles](../analyses/ship-roles.md)
- [Timeline and personal milestones](timeline.md)

<!-- /icewars:links -->

[^Q0138]: [Q0138](../sources.csv) Z1-5, Z6-9, Z10-23, Z24-29, L34-50, L55-81
[^Q0340]: [Q0340](../sources.csv) Z1-9, Z10-23, Z24-29, L35-67
[^Q1689]: [Q1689](../sources.csv) Z1-9, Z10-23, Z24-29, L36-68
[^Q2759]: [Q2759](../sources.csv) Z1-9, Z10-23, Z24-30, L58-90, L96
[^Q5064]: [Q5064](../sources.csv) Z1-9, Z10-23, Z24-30, L53-85, L91
[^Q2725]: [Q2725](../sources.csv) Z1-4
[^Q0325]: [Q0325](../sources.csv) Z3-5, Z6-13, Z14-17, L39
[^Q2758]: [Q2758](../sources.csv) Z3-5, Z6-13, Z14-18, L62
[^Q0070]: [Q0070](../sources.csv) Z1-5, Z7-16, Z18-22, L34, L37, L70
[^Q0202]: [Q0202](../sources.csv) Z1-2, Z14-16, L36, L49-51
[^Q1035]: [Q1035](../sources.csv) Z1-13, Z17-24, L32-34, L53-55
[^Q2339]: [Q2339](../sources.csv) Z2-5, Z9-16, Z32-41, L60-62, L99-100
[^Q4891]: [Q4891](../sources.csv) Z2-5, Z16, Z32-42, L55-57, L94-99
[^Q1129]: [Q1129](../sources.csv) Z1-5, Z8-16, Z18-22, Z23-31, Z32-41, L74-83
[^Q1942]: [Q1942](../sources.csv) Z9-16, Z32-41, L77-78
[^Q2760]: [Q2760](../sources.csv) Z9-16, Z32-41, L58, L104-105
[^Q3502]: [Q3502](../sources.csv) Z21, Z32-42, L115-120
[^Q4056]: [Q4056](../sources.csv) Z21, Z32-42, L117-122
[^Q4682]: [Q4682](../sources.csv) Z21, Z32-42, L117-122
[^Q5201]: [Q5201](../sources.csv) Z1-5, Z7-16, Z18-22, Z23-31, Z32-42, L83-90
[^Q1691]: [Q1691](../sources.csv) Z4
[^Q5123]: [Q5123](../sources.csv) Z22-27
[^Q5116]: [Q5116](../sources.csv) Z17-18
[^Q5020]: [Q5020](../sources.csv) Z22
[^Q3102]: [Q3102](../sources.csv) Z1
[^Q0047]: [Q0047](../sources.csv) Z26-27
[^Q0190]: [Q0190](../sources.csv) Z45-47
[^Q1131]: [Q1131](../sources.csv) Z63-66
[^Q5189]: [Q5189](../sources.csv) Z62-65
[^Q2893]: [Q2893](../sources.csv) Z1-2
[^Q4955]: [Q4955](../sources.csv) Z1-2
[^Q3134]: [Q3134](../sources.csv) Z1-3
[^Q4175]: [Q4175](../sources.csv) Z1-3
[^Q5035]: [Q5035](../sources.csv) Z1-3
[^Q0115]: [Q0115](../sources.csv) Z1
[^Q0291]: [Q0291](../sources.csv) Z1
[^Q2409]: [Q2409](../sources.csv) Z17-18
[^Q4820]: [Q4820](../sources.csv) Z1-6, Z36-39
[^Q4845]: [Q4845](../sources.csv) Z1-4
[^Q4857]: [Q4857](../sources.csv) Z1-4
[^Q5164]: [Q5164](../sources.csv) Z1-4
[^Q5226]: [Q5226](../sources.csv) Z7
