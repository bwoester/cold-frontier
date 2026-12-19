# IceWars wiki title inventory

**Proposal for source review · 19 December 2026.** This index helps select historical material for [#87](https://github.com/bwoester/cold-frontier/issues/87). It records likely relevance from titles. An entry establishes neither a successful download nor a Cold Frontier rule.

## Where to start

1. **First colony.** Compare `Die_ersten_Stunden`, `Startphase`, `Startplanet` and `Hauptquartier`. Which starting conditions were fixed and which were player advice?
2. **Water shortage.** Trace `Eisabbau`, `Eisdichte`, `Energie`, `Wasserwerk`, `Wassermangel` and `Bevölkerung`. Check the FAQ and `Genetik` for growth conditions. Separate documented effects from assumptions about their order.
3. **Building catalog.** Follow `Förderungsgebäude`, `Lager`, `Bevölkerungszentrum` and `Zufriedenheit` into individual buildings. Compare names with the [building inventory](icewars-buildings.md) and prerequisites with the [research mapping](icewars-ship-research.md).

## Review queues

- **A — first pass.** Direct evidence candidates for settlement, supply, growth, building definitions and early progression.
- **B — targeted review.** Other gameplay systems, narrative voice, interface, strategy and supporting indexes. Review with the relevant feature.
- **C — context.** Historical operations, community material, account support and navigation. Retain for terminology and dating.
- **Check — unresolved.** Inspect the heading, target of any redirect and category first. Damaged spellings stay separate even when a likely match exists.

| Topic                                                             | A   | B   | C   | Check | Titles |
| ----------------------------------------------------------------- | --- | --- | --- | ----- | ------ |
| [Resources and production](#resources-and-production)             | 61  | 10  | 0   | 0     | 71     |
| [Population and housing](#population-and-housing)                 | 28  | 3   | 0   | 1     | 32     |
| [Construction and facilities](#construction-and-facilities)       | 9   | 24  | 0   | 5     | 38     |
| [Settlement and onboarding](#settlement-and-onboarding)           | 26  | 22  | 0   | 0     | 48     |
| [Planets and exploration](#planets-and-exploration)               | 10  | 45  | 0   | 2     | 57     |
| [Research and progression](#research-and-progression)             | 13  | 18  | 0   | 2     | 33     |
| [Trade and finance](#trade-and-finance)                           | 3   | 10  | 0   | 1     | 14     |
| [Politics and alliances](#politics-and-alliances)                 | 0   | 28  | 0   | 1     | 29     |
| [Fleet operations and logistics](#fleet-operations-and-logistics) | 0   | 36  | 0   | 2     | 38     |
| [Ships and shipyards](#ships-and-shipyards)                       | 0   | 73  | 0   | 0     | 73     |
| [Combat and defence](#combat-and-defence)                         | 0   | 61  | 0   | 3     | 64     |
| [Detection and intelligence](#detection-and-intelligence)         | 0   | 17  | 0   | 0     | 17     |
| [Interface and reports](#interface-and-reports)                   | 4   | 19  | 7   | 6     | 36     |
| [Accounts and fair play](#accounts-and-fair-play)                 | 0   | 12  | 20  | 1     | 33     |
| [Story and seasonal events](#story-and-seasonal-events)           | 0   | 20  | 1   | 2     | 23     |
| [Rounds and history](#rounds-and-history)                         | 1   | 0   | 16  | 0     | 17     |
| [Community and reference](#community-and-reference)               | 0   | 0   | 42  | 1     | 43     |
| [Unresolved titles](#unresolved-titles)                           | 0   | 0   | 3   | 30    | 33     |
| Total                                                             | 155 | 398 | 89  | 57    | 699    |

## Evidence and updates

The private [index.csv](https://drive.google.com/file/d/1BaP8rDF8GlUEvxlqve7v5U8z3QXNRDd7/view?usp=drivesdk) contains 5,357 rows and 738 distinct title strings. Read the CSV title field, URL-decode once where valid, preserve underscores and group by lowercase spelling. Display the first spelling in file order. This yields 699 lookup keys, including 27 with replacement characters. Case variants can collide. Spelling variants, redirects, categories and singular/plural forms can still refer to the same subject. Assign one primary topic to each key to avoid double counting.

**Rows** counts matching CSV records, including planned downloads. Different archive digests may represent the same MediaWiki revision. For each selected key, recover all original rows, follow the file column and check the HTML and metadata together. Compare revision IDs and article text before interpreting differences. Keep capture time, edit date and game round separate.

A source ID points to a previously reviewed PDF in the [source catalog](icewars-catalog.md#archived-wiki-articles). Blank flags carry no review claim. For new evidence, record the original URL, capture date, revision if known, private location and review status there. Summarize findings in the relevant existing topic document and link conflicting versions explicitly. Keep original files private. Adoption requires a separate [game design](../game-design/overview.md) decision.

## Resources and production

Which inputs, rates and shortages affect colony output?

| Queue | Index title                                       | Rows | Flag or source                                     |
| ----- | ------------------------------------------------- | ---- | -------------------------------------------------- |
| A     | `Asteroidenmine`                                  | 23   |                                                    |
| A     | `Asteroidenminen`                                 | 4    |                                                    |
| A     | `Chem._Elemente`                                  | 6    |                                                    |
| A     | `Chemie`                                          | 1    |                                                    |
| A     | `Chemische_Elemente`                              | 2    |                                                    |
| A     | `Eis`                                             | 5    |                                                    |
| A     | `Eisabbau`                                        | 7    |                                                    |
| A     | `Eiscrusher_der_Sirius_Corp,_Typ_"Glace_la_mine"` | 2    |                                                    |
| A     | `Eiscrusher`                                      | 3    |                                                    |
| A     | `Eisdichte`                                       | 2    |                                                    |
| A     | `Eisen`                                           | 13   |                                                    |
| A     | `Eisenmine`                                       | 2    |                                                    |
| A     | `Eisschmelzanlage_AlphaEins`                      | 2    |                                                    |
| A     | `Energie`                                         | 12   |                                                    |
| A     | `Energiemangel`                                   | 16   |                                                    |
| A     | `Fernwärmekraftwerk`                              | 2    |                                                    |
| A     | `Förderungsgebäude`                               | 14   |                                                    |
| A     | `Gold`                                            | 10   |                                                    |
| A     | `Goldmine`                                        | 13   |                                                    |
| A     | `Große_Chemiefabrik`                              | 1    |                                                    |
| A     | `Große_Eisenmine`                                 | 2    |                                                    |
| A     | `Großes_Stahlwerk`                                | 2    |                                                    |
| A     | `Großes_VV4A-Walzwerk`                            | 1    |                                                    |
| A     | `Kleine_Chemiefabrik`                             | 1    |                                                    |
| A     | `Kleine_Eisenmine`                                | 3    |                                                    |
| A     | `Kleiner_chemischer_Fabrikkomplex`                | 1    |                                                    |
| A     | `Kleiner_Eisenminenkomplex`                       | 2    |                                                    |
| A     | `Kleiner_Stahlkomplex`                            | 1    |                                                    |
| A     | `Kleines_Stahlwerk`                               | 5    |                                                    |
| A     | `Kosten-Nutzen-Verhältnis`                        | 1    |                                                    |
| A     | `Kraftwerk_(Atom)`                                | 1    |                                                    |
| A     | `Kraftwerk_(Brennstoffzellen)`                    | 3    |                                                    |
| A     | `Kraftwerk_(Fernwärmekomplex)`                    | 4    |                                                    |
| A     | `Kraftwerk_(Fusionsreaktor)`                      | 1    |                                                    |
| A     | `Kraftwerk_(Solar)_(orbital)`                     | 1    |                                                    |
| A     | `Kraftwerk_(Solar)`                               | 1    |                                                    |
| A     | `Kraftwerk_(Verbrennung)`                         | 1    |                                                    |
| A     | `Liste_von_Förderungsgebäuden`                    | 2    |                                                    |
| A     | `Mondbergwerk`                                    | 6    |                                                    |
| A     | `Monokulturen`                                    | 6    |                                                    |
| A     | `Recycling`                                       | 3    |                                                    |
| A     | `Recyclinganlage`                                 | 13   |                                                    |
| A     | `Recyclinganlagen`                                | 18   |                                                    |
| A     | `Ressource`                                       | 1    |                                                    |
| A     | `Ressourcen`                                      | 32   |                                                    |
| A     | `Ressourcenproduktionsberechnung`                 | 20   | [IW-18](icewars-catalog.md#archived-wiki-articles) |
| A     | `Roboter_Minen_Komplex`                           | 5    |                                                    |
| A     | `Roboterminenkomplex`                             | 10   |                                                    |
| A     | `Robotermining`                                   | 37   |                                                    |
| A     | `Rohstoffe`                                       | 6    |                                                    |
| A     | `Solarplatten`                                    | 3    |                                                    |
| A     | `Stahl`                                           | 9    |                                                    |
| A     | `Stahlwerk`                                       | 3    |                                                    |
| A     | `Umwandler`                                       | 2    |                                                    |
| A     | `VV4A_Walzwerk`                                   | 1    |                                                    |
| A     | `VV4A-Walzwerk`                                   | 6    |                                                    |
| A     | `VV4A`                                            | 12   |                                                    |
| A     | `Wasser`                                          | 8    |                                                    |
| A     | `Wassermangel`                                    | 15   | [IW-17](icewars-catalog.md#archived-wiki-articles) |
| A     | `Wasserwerk`                                      | 1    |                                                    |
| A     | `Wirtschaft`                                      | 26   |                                                    |
| B     | `Design_Eiscrusher_der_Sirius_Corp`               | 3    |                                                    |
| B     | `Farm`                                            | 6    |                                                    |
| B     | `Icecrusher_V3a`                                  | 1    |                                                    |
| B     | `Icecrusher_V3b`                                  | 1    |                                                    |
| B     | `Kategorie:Gebäude:Förderungsanlagen`             | 5    | Category                                           |
| B     | `Komposthaufen`                                   | 4    |                                                    |
| B     | `Orbitaler_Recycler`                              | 8    |                                                    |
| B     | `Ress`                                            | 1    |                                                    |
| B     | `Robominer_V1`                                    | 7    |                                                    |
| B     | `Robominer`                                       | 1    |                                                    |

## Population and housing

How do living conditions, staffing and morale interact?

| Queue | Index title                                              | Rows | Flag or source                                     |
| ----- | -------------------------------------------------------- | ---- | -------------------------------------------------- |
| A     | `Asteroidenwohnanlage`                                   | 2    |                                                    |
| A     | `Asteroidenwohnplattform`                                | 1    |                                                    |
| A     | `Bauarbeitersiedlung_aus_Containern_und_einem_Plumpsklo` | 1    |                                                    |
| A     | `Bauarbeitersiedlung_aus_Containern_und_einem_Plumsklo`  | 3    |                                                    |
| A     | `Bevölkerung_-_Gebäude`                                  | 1    |                                                    |
| A     | `Bevölkerung`                                            | 22   | [IW-16](icewars-catalog.md#archived-wiki-articles) |
| A     | `Bevölkerungsgebäude`                                    | 2    |                                                    |
| A     | `Bevölkerungszentrum`                                    | 7    |                                                    |
| A     | `Gasriesenwohndingens`                                   | 1    |                                                    |
| A     | `Großes_Haus`                                            | 1    |                                                    |
| A     | `Kleines_Haus`                                           | 1    |                                                    |
| A     | `Klonzentrum_(Gebäude)`                                  | 9    |                                                    |
| A     | `Klonzentrum_(Menü)`                                     | 9    |                                                    |
| A     | `Klonzentrum`                                            | 8    |                                                    |
| A     | `Lebensbedingung`                                        | 1    |                                                    |
| A     | `Lebensbedingungen`                                      | 24   |                                                    |
| A     | `Liste_von_Bevölkerungsgebäuden`                         | 3    |                                                    |
| A     | `Liste_von_Freizeitgebäuden`                             | 1    |                                                    |
| A     | `Mittleres_Haus`                                         | 1    |                                                    |
| A     | `Orbitales_Habitat`                                      | 3    |                                                    |
| A     | `Siedlungskomplex`                                       | 1    |                                                    |
| A     | `Stadtzentrum`                                           | 5    |                                                    |
| A     | `Streik`                                                 | 13   |                                                    |
| A     | `Villenkomplex_V2`                                       | 1    |                                                    |
| A     | `Villenkomplex`                                          | 2    |                                                    |
| A     | `Zelt`                                                   | 2    |                                                    |
| A     | `Zufriedenheit`                                          | 17   |                                                    |
| A     | `Zufriedenheitsgebäude`                                  | 3    |                                                    |
| B     | `Bev`                                                    | 3    |                                                    |
| B     | `Kategorie:Gebäude:Bevölkerung`                          | 2    | Category                                           |
| B     | `Lebensbedinungen`                                       | 3    |                                                    |
| Check | `Bev�lkerung`                                            | 7    | Encoding                                           |

## Construction and facilities

Which building roles, queues and placement limits matter?

| Queue | Index title                                 | Rows | Flag or source                                     |
| ----- | ------------------------------------------- | ---- | -------------------------------------------------- |
| A     | `Bauen`                                     | 38   |                                                    |
| A     | `Baufreiminuten`                            | 31   |                                                    |
| A     | `Gebäude_abreissen`                         | 7    |                                                    |
| A     | `Gebäude_abreißen`                          | 2    |                                                    |
| A     | `Gebäude`                                   | 20   | [IW-19](icewars-catalog.md#archived-wiki-articles) |
| A     | `Gebäudeübersicht`                          | 5    |                                                    |
| A     | `Hauptquartier`                             | 6    | [IW-20](icewars-catalog.md#archived-wiki-articles) |
| A     | `Lager`                                     | 18   |                                                    |
| A     | `Standardgebäude`                           | 10   |                                                    |
| B     | `BFM`                                       | 7    |                                                    |
| B     | `Bunker`                                    | 16   |                                                    |
| B     | `Bürokratischer_Verwaltungskomplex`         | 4    |                                                    |
| B     | `Große_Kommunikationsanlage`                | 13   |                                                    |
| B     | `Kategorie:Bauen`                           | 2    | Category                                           |
| B     | `Kategorie:Gebäude:Raumfahrt`               | 5    | Category                                           |
| B     | `Kategorie:Gebäude:Spezialgebäude`          | 7    | Category                                           |
| B     | `Kategorie:Gebäude:Wirtschaft_&_Verwaltung` | 2    | Category                                           |
| B     | `Kategorie:Gebäude`                         | 7    | Category                                           |
| B     | `Kategorie:Gebäudetypen`                    | 2    | Category                                           |
| B     | `Kategorie:Lagerhaltung`                    | 3    | Category                                           |
| B     | `Kategorie:Spezialgebäude`                  | 2    | Category                                           |
| B     | `Kategorie:Standardgebäude`                 | 1    | Category                                           |
| B     | `Katzeundmausabwehrstockproduktionsfabrik`  | 7    |                                                    |
| B     | `Kleine_Kommunikationsanlage`               | 12   |                                                    |
| B     | `Kontrollzentrum_mit_Startrampe`            | 5    |                                                    |
| B     | `Liste_von_Spezialgebäuden`                 | 8    |                                                    |
| B     | `Niederlassung_der_Sirius_Corp`             | 14   |                                                    |
| B     | `Orbitaler_Lift`                            | 8    |                                                    |
| B     | `Pfadfindercamp`                            | 1    |                                                    |
| B     | `Spaceport`                                 | 6    |                                                    |
| B     | `Spezialgebäude`                            | 35   |                                                    |
| B     | `Statue`                                    | 12   |                                                    |
| B     | `Wirres_Löffelmonument`                     | 4    |                                                    |
| Check | `Geb�ude`                                   | 5    | Encoding                                           |
| Check | `Geb�udeanzeige`                            | 6    | Encoding                                           |
| Check | `Geb�ude�bersicht`                          | 5    | Encoding                                           |
| Check | `Spezialgeb�ude`                            | 6    | Encoding                                           |
| Check | `Standardgeb�ude`                           | 4    | Encoding                                           |

## Settlement and onboarding

Which choices shape the opening hours and later expansion?

| Queue | Index title                                                                            | Rows | Flag or source |
| ----- | -------------------------------------------------------------------------------------- | ---- | -------------- |
| A     | `Der_richtige_Planet_für_Einzelspieler`                                                | 17   |                |
| A     | `Der_Weg_des_Buddlers`                                                                 | 1    |                |
| A     | `Die_ersten_Stunden`                                                                   | 6    |                |
| A     | `Die_richtige_Welt_für_Buddler`                                                        | 10   |                |
| A     | `FAQ`                                                                                  | 27   |                |
| A     | `Hauptplanet`                                                                          | 1    |                |
| A     | `Imperiale_Hilfsgüter`                                                                 | 5    |                |
| A     | `Kolonie`                                                                              | 3    |                |
| A     | `Kolonieinfo`                                                                          | 8    |                |
| A     | `Kolonien`                                                                             | 2    |                |
| A     | `Koloniezentrale`                                                                      | 1    |                |
| A     | `Kolonisation`                                                                         | 35   |                |
| A     | `Kolonisationszentrum`                                                                 | 16   |                |
| A     | `Kurze_Anleitung`                                                                      | 22   |                |
| A     | `Schnellstart`                                                                         | 10   |                |
| A     | `Spielablauf`                                                                          | 4    |                |
| A     | `Spielkonzepte`                                                                        | 27   |                |
| A     | `Startphase`                                                                           | 30   |                |
| A     | `Startplanet`                                                                          | 1    |                |
| A     | `Startstrategien`                                                                      | 19   |                |
| A     | `Tipps_für_Späteinsteiger`                                                             | 21   |                |
| A     | `Was_bau_ich_als_Buddler?`                                                             | 1    |                |
| A     | `Was_bau_ich_als_Buddler`                                                              | 1    |                |
| A     | `Wie_sieht_eine_gute_Welt_aus?`                                                        | 17   |                |
| A     | `Wie_sieht_eine_gute_Welt_aus`                                                         | 2    |                |
| A     | `Wo_sollte_ich_besser_nicht_siedeln?`                                                  | 8    |                |
| B     | `Der_"Ich_weiß_noch_nicht_was_ich_machen_will"_Schaufensterbummel`                     | 2    |                |
| B     | `Ein_lauschiges_Plätzchen_für_Fleeter`                                                 | 1    |                |
| B     | `Hallo?_Ich_will_nicht,_dass_mich_jeder_als_Newbie_erkennt._Wie_kann_ich_mich_tarnen?` | 7    |                |
| B     | `Kategorie:Kolonisation`                                                               | 5    | Category       |
| B     | `Kategorie:Tipps_für_Späteinsteiger`                                                   | 2    | Category       |
| B     | `Kleine_Hilfen`                                                                        | 30   |                |
| B     | `Kletterpfade_für_Fleeter`                                                             | 1    |                |
| B     | `Noob`                                                                                 | 6    |                |
| B     | `Noobschutz`                                                                           | 13   |                |
| B     | `Noobschutzbarriere`                                                                   | 4    |                |
| B     | `Planeten_aufgeben`                                                                    | 10   |                |
| B     | `Planeten_umbenennen`                                                                  | 10   |                |
| B     | `Planetensuche_für_Späteinsteiger`                                                     | 16   |                |
| B     | `Schutz_für_Späteinsteiger`                                                            | 11   |                |
| B     | `Warum_kann_ich_bestimmte_Galaxien_nicht_auswählen?`                                   | 1    |                |
| B     | `Was_bau_ich_als_Fleeter?`                                                             | 1    |                |
| B     | `Was_bau_ich_als_Fleeter`                                                              | 1    |                |
| B     | `Was_bedeutet_die_Auswahl_der_Galaxie?`                                                | 1    |                |
| B     | `Was_ist_ein_spezialisierter_Fleeter`                                                  | 1    |                |
| B     | `Was_ist_mit_den_Galaxien_hinter_der_Noobbarriere?`                                    | 1    |                |
| B     | `Was_muss_ich_alles_machen_um_ins_Spiel_zu_kommen?`                                    | 7    |                |
| B     | `Wie_viele_Buddler_und_Umwandler_braucht_ein_Fleeter`                                  | 1    |                |

## Planets and exploration

Which planetary traits change settlement value or reveal discoveries?

| Queue | Index title                                     | Rows | Flag or source |
| ----- | ----------------------------------------------- | ---- | -------------- |
| A     | `Eisplanet`                                     | 22   |                |
| A     | `Eisplaneten`                                   | 1    |                |
| A     | `Galaxieweite_Modifikatoren`                    | 3    |                |
| A     | `Maximalwerte_normaler_Planeten`                | 4    |                |
| A     | `Natürliche_Quelle`                             | 7    |                |
| A     | `Planet`                                        | 7    |                |
| A     | `Planetengröße`                                 | 1    |                |
| A     | `Planetenmerkmale`                              | 37   |                |
| A     | `Terraforming`                                  | 27   |                |
| A     | `Viele_Rohstoffe`                               | 4    |                |
| B     | `Alte_Ruinen`                                   | 15   |                |
| B     | `Artefakt`                                      | 9    |                |
| B     | `Asteroid`                                      | 7    |                |
| B     | `Asteroiden`                                    | 14   |                |
| B     | `Asteroidengürtel`                              | 11   |                |
| B     | `Atomares_Terraforming`                         | 10   |                |
| B     | `Besonderheiten`                                | 42   |                |
| B     | `Biosphären`                                    | 1    |                |
| B     | `Blauer_Nebel`                                  | 19   |                |
| B     | `Chaosgalaxie`                                  | 7    |                |
| B     | `Ein_Berg`                                      | 4    |                |
| B     | `Ein_Loch`                                      | 2    |                |
| B     | `Elektrosturm`                                  | 6    |                |
| B     | `Feuchtbiotop`                                  | 1    |                |
| B     | `Galaxie`                                       | 10   |                |
| B     | `Galaxien`                                      | 5    |                |
| B     | `Gasgigant`                                     | 19   |                |
| B     | `Gasgiganten`                                   | 1    |                |
| B     | `Gelber_Nebel`                                  | 17   |                |
| B     | `Grav._Anomalie`                                | 6    |                |
| B     | `Grüner_Nebel`                                  | 13   |                |
| B     | `Instabiler_Kern`                               | 14   |                |
| B     | `Ionensturm`                                    | 5    |                |
| B     | `Kategorie:Astronomie,_das_Universum_und_sowas` | 8    | Category       |
| B     | `Kategorie:Planetenmerkmale`                    | 5    | Category       |
| B     | `Koordinaten`                                   | 1    |                |
| B     | `Mond`                                          | 11   |                |
| B     | `Mystische_Quelle`                              | 4    |                |
| B     | `Nebel`                                         | 25   |                |
| B     | `Nichts`                                        | 16   |                |
| B     | `Planetarer_Ring`                               | 11   |                |
| B     | `Planeten`                                      | 8    |                |
| B     | `Radioaktiv`                                    | 20   |                |
| B     | `Raumverzerrung`                                | 6    |                |
| B     | `Roter_Nebel`                                   | 20   |                |
| B     | `Schwarzes_Loch`                                | 1    |                |
| B     | `Sonnensystem`                                  | 1    |                |
| B     | `Steinklumpen`                                  | 16   |                |
| B     | `Temporäre_Besonderheiten`                      | 3    |                |
| B     | `Terraformer_Alpha`                             | 17   |                |
| B     | `Toxisch`                                       | 20   |                |
| B     | `Universum`                                     | 23   |                |
| B     | `Ureinwohner`                                   | 14   |                |
| B     | `Violetter_Nebel`                               | 10   |                |
| B     | `Wenig_Rohstoffe`                               | 10   |                |
| Check | `Asteroideng�rtel`                              | 4    | Encoding       |
| Check | `Gr�ner_Nebel`                                  | 4    | Encoding       |

## Research and progression

What unlocks technologies and constrains research capacity?

| Queue | Index title                                                          | Rows | Flag or source |
| ----- | -------------------------------------------------------------------- | ---- | -------------- |
| A     | `Area_42_(unterirdischer_Forschungskomplex)`                         | 2    |                |
| A     | `Forschen`                                                           | 8    |                |
| A     | `Forschung`                                                          | 39   |                |
| A     | `Forschungen`                                                        | 3    |                |
| A     | `Forschungsbaum`                                                     | 2    |                |
| A     | `Forschungsfreipunkte`                                               | 4    |                |
| A     | `Forschungsgebäude`                                                  | 15   |                |
| A     | `Forschungspunkte`                                                   | 3    |                |
| A     | `Genetik`                                                            | 46   |                |
| A     | `Großes_Forschungslabor`                                             | 2    |                |
| A     | `Kleines_Forschungslabor`                                            | 2    |                |
| A     | `Liste_von_Forschungsgebäuden`                                       | 6    |                |
| A     | `Techtree`                                                           | 21   |                |
| B     | `Evo`                                                                | 10   |                |
| B     | `Evolutionsstufe`                                                    | 8    |                |
| B     | `Forschungsübersicht`                                                | 2    |                |
| B     | `FP`                                                                 | 3    |                |
| B     | `Geheimes_Vulkanlabor`                                               | 2    |                |
| B     | `Interstellarer_Bibokomplex`                                         | 7    |                |
| B     | `Kategorie:Forschung`                                                | 4    | Category       |
| B     | `Kategorie:Gebäude:Forschung`                                        | 3    | Category       |
| B     | `Orbitaler_Forschungskomplex`                                        | 1    |                |
| B     | `Planetarer_Supercomputer`                                           | 8    |                |
| B     | `Quantencomputer`                                                    | 21   |                |
| B     | `Statistiken/Forschungsablauf`                                       | 1    |                |
| B     | `Strukturelle_Integritätsverstärkung_mittels_Phasenfluxdehydrierung` | 3    |                |
| B     | `Strukturelle_Intigritätsverstärkung_mittels_Phasenfluxdehydrierung` | 3    |                |
| B     | `Techteam`                                                           | 2    |                |
| B     | `Techteams`                                                          | 6    |                |
| B     | `Universität`                                                        | 10   |                |
| B     | `Was_tun,_wenn_der_Techtree_komplett_erforscht_wurde`                | 2    |                |
| Check | `Forschungs�bersicht`                                                | 5    | Encoding       |
| Check | `Universit�t`                                                        | 5    | Encoding       |

## Trade and finance

How do goods, money and taxes move between actors?

| Queue | Index title               | Rows | Flag or source |
| ----- | ------------------------- | ---- | -------------- |
| A     | `Handel`                  | 32   |                |
| A     | `Imperiale_Steuerbehörde` | 7    |                |
| A     | `Steuern`                 | 22   |                |
| B     | `Anonym_verkaufen`        | 4    |                |
| B     | `Bank`                    | 26   |                |
| B     | `Credits`                 | 15   |                |
| B     | `Handelsgesellschaft`     | 28   |                |
| B     | `Hansgesellschaft`        | 1    |                |
| B     | `Kommerztempel`           | 17   |                |
| B     | `Schiffe_verkaufen`       | 5    |                |
| B     | `Schiffhandel`            | 1    |                |
| B     | `Schiffskauf`             | 10   |                |
| B     | `Top_Angebot`             | 6    |                |
| Check | `Imperiale_Steuerbeh�rde` | 5    | Encoding       |

## Politics and alliances

Which rights, roles and incentives govern cooperation?

| Queue | Index title                                                                                  | Rows | Flag or source |
| ----- | -------------------------------------------------------------------------------------------- | ---- | -------------- |
| B     | `Allianz`                                                                                    | 4    |                |
| B     | `Allianzen`                                                                                  | 20   |                |
| B     | `Allianzsuche_für_Späteinsteiger`                                                            | 5    |                |
| B     | `Auf_Goldsuche_mit_Monarchen`                                                                | 1    |                |
| B     | `Buddler-Fleeter_Allianzsystem`                                                              | 1    |                |
| B     | `Buddler-Fleeter-Allianz_mit_Wing`                                                           | 1    |                |
| B     | `Buddler-Fleeter-Allianz`                                                                    | 5    |                |
| B     | `Buddler`                                                                                    | 4    |                |
| B     | `Deklarationen`                                                                              | 17   |                |
| B     | `Demokratie`                                                                                 | 9    |                |
| B     | `Diktator`                                                                                   | 3    |                |
| B     | `Diktatur`                                                                                   | 15   |                |
| B     | `Diplomatie_für_Anfänger`                                                                    | 16   |                |
| B     | `Einzelspielerallianz`                                                                       | 2    |                |
| B     | `Erfolgreiche_Allianzsysteme`                                                                | 15   |                |
| B     | `Kategorie:Allianzsystem`                                                                    | 21   | Category       |
| B     | `Kategorie:Politik_ist_die_Fortsetzung_des_Krieges_mit_anderen_Mitteln,_quatsch,_andersrum!` | 6    | Category       |
| B     | `Kommunismus`                                                                                | 9    |                |
| B     | `Member`                                                                                     | 1    |                |
| B     | `Monarchen_und_ihr_Traum_vom_Reichtum`                                                       | 2    |                |
| B     | `Monarchie`                                                                                  | 15   |                |
| B     | `Nichtangriffspakt`                                                                          | 2    |                |
| B     | `Squad`                                                                                      | 1    |                |
| B     | `Staatsform`                                                                                 | 31   |                |
| B     | `Staatsformen_in_der_Allianz`                                                                | 22   |                |
| B     | `Staatsformen`                                                                               | 3    |                |
| B     | `Verteidigungsbündnis`                                                                       | 1    |                |
| B     | `Wing`                                                                                       | 1    |                |
| Check | `Diplomatie_f�r_Anf�nger`                                                                    | 4    | Encoding       |

## Fleet operations and logistics

What determines orders, travel, delivery and basing?

| Queue | Index title                        | Rows | Flag or source |
| ----- | ---------------------------------- | ---- | -------------- |
| B     | `Artefaktsammelbasen`              | 3    |                |
| B     | `Artefaktsammelbasencenter`        | 2    |                |
| B     | `Artefaktsammelbasis_Alpha`        | 4    |                |
| B     | `Artefaktsammelbasis_Beta`         | 4    |                |
| B     | `Basen_ploppen`                    | 1    |                |
| B     | `Basen`                            | 2    |                |
| B     | `Eigene_stationierte_Flotten`      | 11   |                |
| B     | `Flotte_übergeben`                 | 2    |                |
| B     | `Flotten_zurückrufen`              | 2    |                |
| B     | `Flotten`                          | 24   |                |
| B     | `Flottenbefehle`                   | 28   |                |
| B     | `Flottenkontrollzentrum`           | 27   |                |
| B     | `Flugdauerberechnung`              | 2    |                |
| B     | `Flugkosten`                       | 2    |                |
| B     | `Flugzeiten`                       | 4    |                |
| B     | `Fremde_stationierte_Flotten`      | 7    |                |
| B     | `Geleitschutz`                     | 1    |                |
| B     | `Kampfbasen`                       | 1    |                |
| B     | `Kampfbasenverwaltung`             | 6    |                |
| B     | `Kampfbasis_Alpha`                 | 14   |                |
| B     | `Kampfbasis_Beta`                  | 8    |                |
| B     | `Kampfbasis_Gamma`                 | 4    |                |
| B     | `Kampfbasis`                       | 7    |                |
| B     | `Massdriver_(Gebäude)`             | 10   |                |
| B     | `Massdriver_(Menü)`                | 7    |                |
| B     | `Massdriver`                       | 17   |                |
| B     | `Raumstation`                      | 7    |                |
| B     | `Sammelbasis`                      | 4    |                |
| B     | `Schiffsgeschwindigkeit`           | 2    |                |
| B     | `Stargate`                         | 8    |                |
| B     | `Stationieren`                     | 7    |                |
| B     | `Stationierte_Flotten_zurückrufen` | 8    |                |
| B     | `Transportieren&_Res._holen`       | 7    |                |
| B     | `Transportieren`                   | 6    |                |
| B     | `Treibstoffverbrauch`              | 6    |                |
| B     | `Unbekannte_Flotten`               | 4    |                |
| Check | `Flotte_�bergeben`                 | 5    | Encoding       |
| Check | `Stationierte_Flotten_zur�ckrufen` | 4    | Encoding       |

## Ships and shipyards

Which hulls, construction steps and specialist roles appear?

| Queue | Index title                              | Rows | Flag or source |
| ----- | ---------------------------------------- | ---- | -------------- |
| B     | `Atombomber`                             | 6    |                |
| B     | `Big_Daddy`                              | 15   |                |
| B     | `Bomber`                                 | 3    |                |
| B     | `Carrier`                                | 1    |                |
| B     | `Crawler`                                | 2    |                |
| B     | `Downbringer`                            | 1    |                |
| B     | `Dreadnoughts`                           | 1    |                |
| B     | `Eraser`                                 | 1    |                |
| B     | `Fenix`                                  | 2    |                |
| B     | `Flughund`                               | 8    |                |
| B     | `Gargoil`                                | 2    |                |
| B     | `Hitman`                                 | 17   |                |
| B     | `Hunter`                                 | 11   |                |
| B     | `INS-03A_(interstellares_Kolonieschiff)` | 11   |                |
| B     | `INS-03A`                                | 1    |                |
| B     | `INS`                                    | 4    |                |
| B     | `Jäger`                                  | 4    |                |
| B     | `Kamel_Z-98`                             | 5    |                |
| B     | `Kamel`                                  | 7    |                |
| B     | `Kampfschiffe`                           | 1    |                |
| B     | `Kategorie:Bomber`                       | 1    | Category       |
| B     | `Kategorie:Dreadnoughts`                 | 1    | Category       |
| B     | `Kategorie:Jäger`                        | 6    | Category       |
| B     | `Kategorie:Kolonisten-Transporter`       | 1    | Category       |
| B     | `Kategorie:Korvetten`                    | 4    | Category       |
| B     | `Kategorie:Kreuzer`                      | 1    | Category       |
| B     | `Kategorie:Kriegsschiffe`                | 7    | Category       |
| B     | `Kategorie:Raumschifftypen`              | 11   | Category       |
| B     | `Kategorie:Schlachtschiffe`              | 7    | Category       |
| B     | `Kategorie:Spezialschiffe`               | 4    | Category       |
| B     | `Kategorie:Tarnschiffe`                  | 1    | Category       |
| B     | `Kategorie:Trägerschiffe`                | 2    | Category       |
| B     | `Kategorie:Transportraumschiffe`         | 5    | Category       |
| B     | `Kategorie:Zerstörer`                    | 1    | Category       |
| B     | `KISS_(Systemkolonieschiff)`             | 2    |                |
| B     | `KISS-01_(Systemkolonieschiff)`          | 3    |                |
| B     | `KISS`                                   | 4    |                |
| B     | `KlS-01_(Systemkolonieschiff)`           | 11   |                |
| B     | `KlSS-01_(Systemkolonieschiff)`          | 1    |                |
| B     | `Kreuzer`                                | 1    |                |
| B     | `Lionheart`                              | 9    |                |
| B     | `Lurch`                                  | 10   |                |
| B     | `Manta`                                  | 11   |                |
| B     | `Mule`                                   | 6    |                |
| B     | `Nightcrawler`                           | 4    |                |
| B     | `Raumschiffsdaten`                       | 34   |                |
| B     | `Rosa-Plüschhasen-Spezialschiff`         | 1    |                |
| B     | `Schiffbau`                              | 23   |                |
| B     | `Schiffe`                                | 1    |                |
| B     | `Schiffsbauschleife`                     | 2    |                |
| B     | `Schlachtschiffe`                        | 1    |                |
| B     | `Scout`                                  | 11   |                |
| B     | `Seepferdchen`                           | 2    |                |
| B     | `Settlers_Delight`                       | 1    |                |
| B     | `Shark`                                  | 15   |                |
| B     | `Sheep`                                  | 7    |                |
| B     | `Silent_Sorrow`                          | 9    |                |
| B     | `Sirius_X300`                            | 7    |                |
| B     | `Sirius_XPi`                             | 3    |                |
| B     | `Slayer`                                 | 7    |                |
| B     | `Stormbringer`                           | 8    |                |
| B     | `Succubus`                               | 10   |                |
| B     | `Systrans`                               | 12   |                |
| B     | `TAG_Vario_Kreuzer`                      | 1    |                |
| B     | `Takeru`                                 | 1    |                |
| B     | `Tauchsieder_MkIV`                       | 2    |                |
| B     | `Terminus_Sonde`                         | 8    |                |
| B     | `Terminus`                               | 2    |                |
| B     | `Trägerschiff`                           | 1    |                |
| B     | `Vendeta`                                | 6    |                |
| B     | `Widowmaker`                             | 5    |                |
| B     | `X12`                                    | 6    |                |
| B     | `Zeus`                                   | 15   |                |

## Combat and defence

Which targets, protections and outcomes affect combat?

| Queue | Index title                                                                 | Rows | Flag or source |
| ----- | --------------------------------------------------------------------------- | ---- | -------------- |
| B     | `Angriff`                                                                   | 7    |                |
| B     | `Atomrakete`                                                                | 1    |                |
| B     | `Atts`                                                                      | 5    |                |
| B     | `Auch_stationierte_Flotten_angreifen`                                       | 10   |                |
| B     | `Bomben?_Aber_wann,_wie_und_was?`                                           | 5    |                |
| B     | `Bomben`                                                                    | 1    |                |
| B     | `Bombenzielfunktion`                                                        | 1    |                |
| B     | `Chemische_Kriegsführung`                                                   | 5    |                |
| B     | `Deffen`                                                                    | 3    |                |
| B     | `Einfache_Ressourcen-Sicherung`                                             | 2    |                |
| B     | `Fakes`                                                                     | 2    |                |
| B     | `Fallen`                                                                    | 27   |                |
| B     | `Fleeter`                                                                   | 5    |                |
| B     | `Fortgeschrittenene_Ressourcen-Sicherung`                                   | 1    |                |
| B     | `Fusiontorpedowerfer_(Sat)`                                                 | 3    |                |
| B     | `Gatling`                                                                   | 2    |                |
| B     | `Gatlings`                                                                  | 6    |                |
| B     | `Gausskanone`                                                               | 1    |                |
| B     | `Gausskanonensatellit`                                                      | 3    |                |
| B     | `Kampfbericht`                                                              | 3    |                |
| B     | `Kampfberichte`                                                             | 2    |                |
| B     | `Kategorie:Kreative_Landschaftsneugestaltung`                               | 7    | Category       |
| B     | `Kategorie:Verteidigungsysteme`                                             | 5    | Category       |
| B     | `KB`                                                                        | 1    |                |
| B     | `Krieg_V2`                                                                  | 2    |                |
| B     | `Krieg_V3_-_War_of_the_Universe`                                            | 1    |                |
| B     | `Krieg`                                                                     | 23   |                |
| B     | `LaserSat`                                                                  | 4    |                |
| B     | `Lunare_Defensivstation`                                                    | 16   |                |
| B     | `MassdriverSat`                                                             | 3    |                |
| B     | `Militär`                                                                   | 12   |                |
| B     | `Orbitale_Basenverteidigungskontrolle`                                      | 5    |                |
| B     | `Orbitale_Verteidigungsstellung`                                            | 33   |                |
| B     | `Panzerungsupdate_Orbital`                                                  | 6    |                |
| B     | `Panzerungsupdate_Planetar`                                                 | 7    |                |
| B     | `Planetare_Verteidigungsstellung`                                           | 5    |                |
| B     | `Planetare_Verteidigungstellung`                                            | 20   |                |
| B     | `Planetares_Alpha_Schild`                                                   | 13   |                |
| B     | `Plündern_als_Späteinsteiger`                                               | 2    |                |
| B     | `Plündern,_Morden,_Brandschatzen_und_eine_Lamafelldecke_für_zuhause_kaufen` | 1    |                |
| B     | `Plündern,_Morden,_Brandschatzen_und_kleinen_Kindern_ihre_Lollis_klauen`    | 3    |                |
| B     | `Primärziele`                                                               | 3    |                |
| B     | `Professionelle_Ressourcen-Sicherung`                                       | 3    |                |
| B     | `PulslaserSat`                                                              | 3    |                |
| B     | `Raiden`                                                                    | 7    |                |
| B     | `Raider`                                                                    | 2    |                |
| B     | `Raids`                                                                     | 20   |                |
| B     | `Raketensatellit`                                                           | 3    |                |
| B     | `Ressourcen_Sichern`                                                        | 3    |                |
| B     | `Schildsysteme`                                                             | 10   |                |
| B     | `Schutz_gegen_Bomben`                                                       | 24   |                |
| B     | `SDI_Gravitonbeam`                                                          | 1    |                |
| B     | `SDI_Plasmalaser`                                                           | 7    |                |
| B     | `SDI_Raketensystem`                                                         | 1    |                |
| B     | `Simulator`                                                                 | 22   |                |
| B     | `Stopfentenwerfer`                                                          | 1    |                |
| B     | `Verteidigung`                                                              | 27   |                |
| B     | `Verteidigungsanlagen`                                                      | 29   |                |
| B     | `Wie_deffe_ich_Bomber_erfolgreich?`                                         | 3    |                |
| B     | `Wie_deffe_ich_Bomber_erfolgreich`                                          | 1    |                |
| B     | `Zusammen_Angreifen`                                                        | 8    |                |
| Check | `Milit�r`                                                                   | 5    | Encoding       |
| Check | `Pl�ndern,_Morden,_Brandschatzen_und_kleinen_Kindern_ihre_Lollis_klauen`    | 1    | Encoding       |
| Check | `Verr�ckte_Ressourcen-Sicherungsmethoden`                                   | 2    | Encoding       |

## Detection and intelligence

What can players see, hide or scan?

| Queue | Index title                         | Rows | Flag or source |
| ----- | ----------------------------------- | ---- | -------------- |
| B     | `Beobachtungsgebäude`               | 4    |                |
| B     | `Flottenscanner`                    | 7    |                |
| B     | `Galaxiescanner`                    | 8    |                |
| B     | `Liste_von_Beobachtungsgebäuden`    | 1    |                |
| B     | `Orbitales_Tiefenraumteleskop`      | 1    |                |
| B     | `Passiver_Basensonnensystemscanner` | 1    |                |
| B     | `Scans`                             | 1    |                |
| B     | `Sichtweite`                        | 4    |                |
| B     | `Sonde_X11`                         | 11   |                |
| B     | `Sonde_X13`                         | 3    |                |
| B     | `Sonde`                             | 3    |                |
| B     | `Sonden`                            | 4    |                |
| B     | `Sondenverteidigung`                | 5    |                |
| B     | `Sondieren`                         | 9    |                |
| B     | `Tarnen`                            | 13   |                |
| B     | `Tarnung`                           | 1    |                |
| B     | `Universum_-_Sichtweite`            | 1    |                |

## Interface and reports

What must players see to understand state and consequences?

| Queue | Index title                            | Rows | Flag or source |
| ----- | -------------------------------------- | ---- | -------------- |
| A     | `Kolo-/Ressübersicht`                  | 4    |                |
| A     | `Planeteninfo`                         | 5    |                |
| A     | `Produktionsübersicht`                 | 3    |                |
| A     | `Statistiken/Ressourcen`               | 1    |                |
| B     | `Allgemeines_Profil`                   | 12   |                |
| B     | `Defenceübersicht`                     | 1    |                |
| B     | `Einstellungen`                        | 22   |                |
| B     | `Flottenübersicht`                     | 2    |                |
| B     | `Herrscherinfo`                        | 27   |                |
| B     | `Highscore-Spieler`                    | 4    |                |
| B     | `Highscore`                            | 25   |                |
| B     | `Individualisierung`                   | 2    |                |
| B     | `Ingame-Message`                       | 2    |                |
| B     | `Ingame`                               | 1    |                |
| B     | `Koordinaten_und_andere_Auswahllisten` | 7    |                |
| B     | `MsgBlock`                             | 5    |                |
| B     | `Nachrichten`                          | 20   |                |
| B     | `Nachrichtenfilter`                    | 5    |                |
| B     | `Ordnermanagement`                     | 8    |                |
| B     | `Persönliche_RPG_Einstellungen`        | 2    |                |
| B     | `Spielerinfo`                          | 2    |                |
| B     | `Statistiken`                          | 8    |                |
| B     | `Werftübersicht`                       | 5    |                |
| C     | `Ausblenden_von_diversen_Zeugs`        | 2    |                |
| C     | `Individuelle_Scrollbox`               | 7    |                |
| C     | `Individuelles_Dropdown-Menü`          | 1    |                |
| C     | `Lokale_Skins`                         | 3    |                |
| C     | `Mailoptionen`                         | 7    |                |
| C     | `Signaturbild`                         | 1    |                |
| C     | `Skins`                                | 1    |                |
| Check | `Flotten�bersicht`                     | 4    | Encoding       |
| Check | `Pers�nliche_RPG_Einstellungen`        | 4    | Encoding       |
| Check | `PlaniRess�bersicht`                   | 4    | Encoding       |
| Check | `Produktions�bersicht`                 | 4    | Encoding       |
| Check | `Schiff�bersicht`                      | 5    | Encoding       |
| Check | `Werft�bersicht`                       | 5    | Encoding       |

## Accounts and fair play

How are absence, access and abuse handled?

| Queue | Index title                                                                                  | Rows | Flag or source |
| ----- | -------------------------------------------------------------------------------------------- | ---- | -------------- |
| B     | `Account`                                                                                    | 6    |                |
| B     | `Accountsitter`                                                                              | 19   |                |
| B     | `Anmeldung,_Regeln_und_Wissenswertes`                                                        | 21   |                |
| B     | `Inaktivenskript`                                                                            | 27   |                |
| B     | `Multi`                                                                                      | 5    |                |
| B     | `Pushen`                                                                                     | 1    |                |
| B     | `Sitter`                                                                                     | 4    |                |
| B     | `Sitterberechtigungen`                                                                       | 9    |                |
| B     | `Urlaubsmodus`                                                                               | 24   |                |
| B     | `Wann_brauche_ich_einen_Accountsitter?`                                                      | 7    |                |
| B     | `Wann_brauche_ich_einen_Accountsitter`                                                       | 1    |                |
| B     | `Wie_sittet_man_einen_Account?`                                                              | 7    |                |
| C     | `15_letzte_Logins`                                                                           | 1    |                |
| C     | `5_letzte_Logins`                                                                            | 1    |                |
| C     | `Aaaargh!_Ich_wurde_gesperrt!_Wieso_nur?`                                                    | 6    |                |
| C     | `Account_löschen`                                                                            | 2    |                |
| C     | `Administration`                                                                             | 1    |                |
| C     | `Direktlogin`                                                                                | 1    |                |
| C     | `Freischaltung`                                                                              | 2    |                |
| C     | `Full-Login`                                                                                 | 3    |                |
| C     | `Ich_habe_keinen_Freischaltcode_bekommen_-_was_mache_ich_jetzt?`                             | 1    |                |
| C     | `Ich_habe_keinen_Freischaltcode_bekommen_-_was_mache_ich_jetzt`                              | 1    |                |
| C     | `Login_per_URL/Bookmark`                                                                     | 11   |                |
| C     | `Login`                                                                                      | 3    |                |
| C     | `Logout`                                                                                     | 18   |                |
| C     | `Passwort`                                                                                   | 1    |                |
| C     | `Passwörter`                                                                                 | 2    |                |
| C     | `Sitter-Login`                                                                               | 2    |                |
| C     | `Sitterlogin`                                                                                | 4    |                |
| C     | `Sitterpasswort`                                                                             | 1    |                |
| C     | `Uhm...hallo?_Ich_war_nur_3_Tage_weg!_Wo_ist_mein_Account_hin?_Ich_komme_nicht_mehr_hinein!` | 7    |                |
| C     | `Was_ist_ein_Sitterpasswort?`                                                                | 7    |                |
| Check | `Passw�rter`                                                                                 | 9    | Encoding       |

## Story and seasonal events

What illustrates the voice, setting or seasonal rhythm?

| Queue | Index title                                               | Rows | Flag or source |
| ----- | --------------------------------------------------------- | ---- | -------------- |
| B     | `5_Sterne_Pizzalokal`                                     | 9    |                |
| B     | `Adventskalender`                                         | 7    |                |
| B     | `Aktuelle_Ereignisse`                                     | 38   |                |
| B     | `Eisbär`                                                  | 4    |                |
| B     | `Events`                                                  | 21   |                |
| B     | `Hasi`                                                    | 10   |                |
| B     | `Hasiversum`                                              | 7    |                |
| B     | `Kaffee_und_Kuchen_mitnehmen`                             | 7    |                |
| B     | `Kategorie:Heilige_Wörter`                                | 7    | Category       |
| B     | `Personen,_Lebewesen,_Orte_und_Hintergrundgeschichten`    | 1    |                |
| B     | `RPG`                                                     | 9    |                |
| B     | `Sirius_Corp`                                             | 3    |                |
| B     | `Sirius_Corporation`                                      | 3    |                |
| B     | `Story/Quests`                                            | 5    |                |
| B     | `Taverne_(zum_volltrunkenen_Raumfahrer)`                  | 1    |                |
| B     | `The_Mantarrochen's_Guide_to_the_Icewars_Galaxy_-_Teil_1` | 6    |                |
| B     | `The_Mantarrochen's_Guide_to_the_Icewars_Galaxy_-_Teil_2` | 2    |                |
| B     | `The_Mantarrochen's_Guide_to_the_Icewars_Galaxy`          | 9    |                |
| B     | `Waschbär`                                                | 2    |                |
| B     | `Weihnachtsmann`                                          | 6    |                |
| C     | `Current_events`                                          | 11   |                |
| Check | `Eisb�r`                                                  | 3    | Encoding       |
| Check | `Waschb�r`                                                | 4    | Encoding       |

## Rounds and history

Which dates or rule changes help separate eras?

| Queue | Index title                | Rows | Flag or source |
| ----- | -------------------------- | ---- | -------------- |
| A     | `Rundenlänge`              | 9    |                |
| C     | `Chronik_0.696`            | 2    |                |
| C     | `Chronik_Alpha_0.1337`     | 9    |                |
| C     | `Chronik_Alpha_0.3`        | 14   |                |
| C     | `Chronik_Alpha_0.385`      | 17   |                |
| C     | `Chronik_Alpha_0.4`        | 15   |                |
| C     | `Chronik_Alpha_0.42`       | 17   |                |
| C     | `Chronik_Alpha_0.696`      | 2    |                |
| C     | `Chronik_Closed_Alpha`     | 17   |                |
| C     | `Icewars-Server`           | 2    |                |
| C     | `IceWars`                  | 12   |                |
| C     | `IW-News`                  | 10   |                |
| C     | `IW`                       | 2    |                |
| C     | `Kategorie:Icewars-Runden` | 4    | Category       |
| C     | `Reset`                    | 7    |                |
| C     | `Restart`                  | 2    |                |
| C     | `Timeline`                 | 7    |                |

## Community and reference

Where might further sources or terminology be found?

| Queue | Index title                                                            | Rows | Flag or source |
| ----- | ---------------------------------------------------------------------- | ---- | -------------- |
| C     | `A_-_D`                                                                | 2    |                |
| C     | `Abkürzungsfimmel`                                                     | 3    |                |
| C     | `Aküfi`                                                                | 6    |                |
| C     | `Allgemeine_Imformationen`                                             | 3    |                |
| C     | `Allgemeine_Informationen`                                             | 10   |                |
| C     | `Details_für_Neugierige`                                               | 18   |                |
| C     | `Doku-Bauplan`                                                         | 17   |                |
| C     | `Doku`                                                                 | 5    |                |
| C     | `E_-_H`                                                                | 3    |                |
| C     | `Forum`                                                                | 23   |                |
| C     | `GameSurge`                                                            | 19   |                |
| C     | `Hauptseite`                                                           | 128  |                |
| C     | `Huhu?_Äh...wie_heißen_eigentlich_die_Icewars-Moderatoren_und_Admins?` | 8    |                |
| C     | `I_-_L`                                                                | 5    |                |
| C     | `IRC-Befehle`                                                          | 28   |                |
| C     | `IRC-Channel_registrieren`                                             | 11   |                |
| C     | `IRC`                                                                  | 61   |                |
| C     | `Kategorie:!Hauptkategorie`                                            | 1    | Category       |
| C     | `Kategorie:IRC`                                                        | 14   | Category       |
| C     | `Kategorie:IWpedia`                                                    | 1    | Category       |
| C     | `Kategorie:Stubs`                                                      | 6    | Category       |
| C     | `M_-_P`                                                                | 18   |                |
| C     | `Moderator`                                                            | 9    |                |
| C     | `Onlinehilfe`                                                          | 12   |                |
| C     | `Programmiersprache`                                                   | 2    |                |
| C     | `Q_-_T`                                                                | 6    |                |
| C     | `Startseite`                                                           | 17   |                |
| C     | `Stichwortverzeichnis`                                                 | 8    |                |
| C     | `Team`                                                                 | 2    |                |
| C     | `Testwunsch`                                                           | 2    |                |
| C     | `Tools`                                                                | 20   |                |
| C     | `U_-_Z`                                                                | 3    |                |
| C     | `Was_ist_IRC?`                                                         | 15   |                |
| C     | `Was_ist_IRC`                                                          | 1    |                |
| C     | `Was_passiert_im_IRC?`                                                 | 17   |                |
| C     | `Was_passiert_im_IRC`                                                  | 1    |                |
| C     | `Werbung`                                                              | 1    |                |
| C     | `Wie_komme_ich_in_den_IRC?`                                            | 15   |                |
| C     | `Wie_komme_ich_in_den_IRC`                                             | 1    |                |
| C     | `Wikiquette`                                                           | 16   |                |
| C     | `Wunschliste`                                                          | 17   |                |
| C     | `Zeitung`                                                              | 1    |                |
| Check | `Details_f�r_Neugierige`                                               | 5    | Encoding       |

## Unresolved titles

Check the page heading, redirects and categories before assigning a topic.

| Queue | Index title                                                      | Rows | Flag or source |
| ----- | ---------------------------------------------------------------- | ---- | -------------- |
| C     | `-`                                                              | 5    | Unclear        |
| C     | `"_vor_den_Begriff_und_"`                                        | 3    | Unclear        |
| C     | `Ungültiger_Titel`                                               | 1    | Unclear        |
| Check | `Blind?`                                                         | 3    | Unclear        |
| Check | `Blind`                                                          | 1    | Unclear        |
| Check | `Blork`                                                          | 5    | Unclear        |
| Check | `Crux`                                                           | 11   | Unclear        |
| Check | `DasBoese`                                                       | 7    | Unclear        |
| Check | `FFM`                                                            | 1    | Unclear        |
| Check | `Gorgol_9`                                                       | 3    | Unclear        |
| Check | `Gorgol`                                                         | 6    | Unclear        |
| Check | `Hallo`                                                          | 1    | Unclear        |
| Check | `HP`                                                             | 7    | Unclear        |
| Check | `HSINC`                                                          | 11   | Unclear        |
| Check | `Huhu`                                                           | 1    | Unclear        |
| Check | `Kolpor`                                                         | 8    | Unclear        |
| Check | `Kronk`                                                          | 13   | Unclear        |
| Check | `Moep`                                                           | 3    | Unclear        |
| Check | `Nepomuk`                                                        | 1    | Unclear        |
| Check | `Nova`                                                           | 3    | Unclear        |
| Check | `Pflaumenmus`                                                    | 8    | Unclear        |
| Check | `Rahmenprogramm`                                                 | 14   | Unclear        |
| Check | `Rauchwert`                                                      | 1    | Unclear        |
| Check | `Standartprotokoll_SV/moep-schranz/AXQ33`                        | 3    | Unclear        |
| Check | `Stickit`                                                        | 1    | Unclear        |
| Check | `Uhm...hallo`                                                    | 1    | Unclear        |
| Check | `Unifragen`                                                      | 6    | Unclear        |
| Check | `Universumskontrolleinrichtung`                                  | 4    | Unclear        |
| Check | `Victim`                                                         | 10   | Unclear        |
| Check | `Wandern_mit_Punktefritten`                                      | 1    | Unclear        |
| Check | `Warum_grinst_HSINC_immer_so?_Weiß_der_was,_was_ich_nicht_weiß?` | 6    | Unclear        |
| Check | `Warum_grinst_HSINC_immer_so`                                    | 1    | Unclear        |
| Check | `Was_mache_ich_heute_Abend`                                      | 4    | Unclear        |
