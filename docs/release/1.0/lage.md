# Release 1.0: where each open requirement stands

The basis the release's streams work from (`docs/adr/0131`). Made 2026-12-21 at `a8a45bf5` from `docs/krav/krav.yaml`, the gate reports and four surveys that read the code. Checked against the code, 13 of 16 gaps the reports claim still hold, two are fixed (the lab scenes of W5, and of W4 in part), and 23 requirements had their missing part built in a later wave without their status following.

*Why open* says what is missing by the code; *Action* what the release does. A requirement becomes `klar` only on a test that a planted fault fails, or on the customer's words (`docs/adr/0009`). The requirements' own text stays Swedish, as in the register.

## A part is missing in the code (22)

Action: built (stream A, B or D) or reworded to what is built (ADR 0131).

| Req. | Prio | Wave | Requirement | Why open |
|---|---|---|---|---|
| FX_R02.05 | Ska | W3 | Alla tangenter och knappar ska gå att ändra i inställningarna, per spelare. | Gamepad buttons cannot be rebound → built (B) |
| FX_R02.11 | Ska | W2 | Landning ska lyckas på plattor och fasta ytor när farten mot ytan är under gränsvärdet och skeppet lutar hö… | Landing limit 60, wall damage from 80 → made to meet (A) |
| FX_R04.03 | Ska | W1 | Simuleringen ska vara deterministisk: samma startläge och samma indata ska ge exakt samma förlopp i samma p… | No comparison between systems → Senare (ADR 0131) |
| FX_R04.17 | Ska | W1 | Kollisionsformer ska vara cirkel, kapsel och konvex polygon. Väggar ska vara polygoner. | Circles only → reworded |
| FX_R04.22 | Ska | W1 | Sökningen efter möjliga krockar ska använda ett rutnät som också kontrollerar grannrutor. | Grid for walls only → reworded |
| FX_R04.28 | Ska | W2 | Ett föremål som kläms mellan en kropp i rörelse och en vägg eller annan kropp ska flyttas åt det håll där d… | A crushed ship takes no damage → built (A) |
| FX_R05.02 | Ska | W4 | Alla tre nivåerna ska påverkas av gravitation (med sin gravitationsfaktor), tryckvågor och zoners motstånd. | Particles are not pushed → reworded |
| FX_R05.03 | Ska | W4 | Ett föremål i nivå B som träffar ett föremål i nivå A ska överföra sin rörelsemängd, utöver eventuell skada… | No test: missiles and scrap pass momentum on → test (A) |
| FX_R05.06 | Ska | W1 | Motorstoftet ska födas med skeppets hastighet plus utblåsets, och därefter röra sig fritt under gravitation… | Exhaust is not pushed → reworded |
| FX_R06.08 | Bör | W3 | Egna skott ska kunna träffa det egna skeppet efter 0,5 s. En bana ska kunna stänga av det, liksom skada mel… | A level cannot turn off self-hits → reworded |
| FX_R06.10 | Ska | W6 | Kanontorn på banor och på moderskepp ska sikta själva, med begränsad vridfart och synfält, och ta hänsyn ti… | Turret difficulty not built → reworded |
| FX_R11.10 | Bör | W5 | Ett spegelverktyg ska kunna hålla en bana symmetrisk i två eller fyra delar, för rättvisa flerspelarbanor. | The mirror does not cover copies → reworded |
| FX_R14.03 | Ska | W4 | Allt som ritas i världen (bakgrund, kroppar, väggar, skepp, skott, partiklar) ska förvrängas av vågfronten … | No reference image with eight rings → test (B) |
| FX_R14.04 | Ska | W4 | Minst åtta vågor ska kunna förvränga bilden samtidigt. | The window's hand-off line (C8) untested → test (B) |
| FX_R15.02 | Ska | W3 | Varje händelse ska ha ett eget ljud: skott, sköldträff, skrovträff, väggkontakt, explosion i varje storlek,… | Sounds for pickup, refuelling, homing, new weapons → built (B) |
| FX_R16.06 | Ska | W3 | Inställningar ska finnas för bild (upplösning, fönster eller helskärm, bildsynk, effektnivåer), ljud, styrn… | No window size → built (B) |
| FX_R16.09 | Ska | W5 | Gränssnittet ska finnas på svenska och engelska, med texterna i resursfiler. | Missions in Swedish only → built (B) |
| FX_R16.13 | Kan | W9 | En förevisning som spelar upp en inspelad match bakom huvudmenyn, samt eftertexter. | The demo behind the menu → built (B) |
| FX_R16.15 | Bör | W3 | Textstorleken i gränssnittet ska gå att ställa in. | Text size in the editor and flight lab → built (B) |
| FX_R18.02 | Ska | W3 | Grafik, ljud, indata och fönster ska gå genom libGDX. | No architecture rule → test (C) |
| FX_R18.07 | Ska | W1 | Skepp, vapen, material, effekter, regeluppsättningar och avstämningsvärden ska ligga i JSON-filer i en data… | No reload of data files → reworded |
| FX_R18.26 | Ska | W9 | Spelet ska gå att bygga och köra på Windows, macOS och Linux. | Windows and Linux → Senare (ADR 0131) |

## The evidence is incomplete (9)

Action: a test or a fix (stream C; FX_R02.13 in A).

| Req. | Prio | Wave | Requirement | Why open |
|---|---|---|---|---|
| FX_R01.07 | Ska | W1 | Varje värde som påverkar spelkänslan ska ligga i datafiler och gå att ändra utan omkompilering, och i utvec… | Moved to `audio.json` and `tuning.json` by stream G (`docs/adr/0137`); awaits the integrator's status |
| FX_R01.08 | Bör | W5 | Varje bana ska ge gravitationen en uttalad roll (slunga, skydd, hinder, resurs eller ingen), angiven i bana… | Levels' roles; levels not tried in play |
| FX_R02.13 | Ska | W3 | Paus ska stoppa all speltid. Alla tidräknare i spelet ska gå på simuleringens tid, inte datorns klocka. | GameMatch.overFor counts real time → game time (A) |
| FX_R08.02 | Ska | W2 | Zoomen ska räknas automatiskt så att alla aktuella intressepunkter enligt listan ryms i bilden med marginal. | A locked target and mission points in the zoom |
| FX_R08.03 | Ska | W2 | När skeppet är närmare en stor kropps yta än tre ytradier, eller dragningen från den överstiger ett tröskel… | The largest view cuts Månringen → reworded (ADR 0131) |
| FX_R11.15 | Ska | W5 | En bana ska kunna lämnas ut som en enda fil och läsas in av någon annan. | Another player's game offers the file |
| FX_R15.12 | Ska | W3 | Projektet ska ha en förteckning över allt ljud-, bild- och textmaterial med källa och licens. | lsans-15 unchecked in material.md |
| FX_R18.20 | Ska | W1 | Sandlådans åtgärder, editorns ingrepp och ändrade avstämningsvärden ska gå in i simuleringen som kommandon … | The editor's interventions as commands |
| FX_R19.04 | Bör | W5 | Spelet ska nå huvudmenyn inom 5 s och ladda en bana inom 2 s. | The window's start only in the smoke run → packageCheck |

## Built later, the status lags (23)

Action: re-audit: mark the test, plant a fault (stream C).

| Req. | Prio | Wave | Requirement | Why open |
|---|---|---|---|---|
| FX_R02.10 | Ska | W3 | Ett förstört skepp ska återuppstå efter 2 s vid sin bas eller senaste kontrollpunkt, med 2 s osårbarhet som… | Built in a later wave; mark and try |
| FX_R03.02 | Ska | W3 | Skeppets acceleration ska vara motorkraften delad med den totala massan, där totalmassan är summan av skrov… | Built in a later wave; mark and try |
| FX_R03.03 | Ska | W3 | Skeppets storlek ska avgöra träffyta, kollisionsform, hur det syns på radarn och hur kameran ramar in det. | Built in a later wave; mark and try |
| FX_R03.08 | Ska | W3 | Skeppet ska ha resurserna skrov (lagas på platta), sköld (laddas själv efter en paus) och energi (laddas sj… | Built in a later wave; mark and try |
| FX_R04.07 | Ska | W1 | Dragningen från en källa får aldrig överstiga dess ytgravitation. Källor utan fast yta ska ha en kärnradie … | Built in a later wave; mark and try |
| FX_R04.11 | Ska | W1 | Kroppar med fast yta ska gå att kollidera med, studsa mot och landa på. | Built in a later wave; mark and try |
| FX_R04.19 | Ska | W1 | Vid kontakt ska föremålet först flyttas ut ur väggen längs dess normal och därefter få ny hastighet, med st… | Built in a later wave; mark and try |
| FX_R04.20 | Ska | W3 | Krockar mellan rörliga föremål ska lösas med rörelsemängd och massa, så att det tunga rubbas mindre än det … | Built in a later wave; mark and try |
| FX_R07.03.01 | Ska | W1 | Föremålet planet, måne ska finnas: gravitationskälla med fast yta. Egenskaper: radie, ytgravitation, avtaga… | Built in a later wave; mark and try |
| FX_R07.03.05 | Ska | W1 | Föremålet vägg ska finnas: fast polygon. Egenskaper: material: studs, friktion, skada, förstörbar. | Built in a later wave; mark and try |
| FX_R07.03.09 | Ska | W5 | Föremålet zon ska finnas: område med egna regler. Egenskaper: gravitation, motstånd, ström, skada, eldförbu… | Built in a later wave; mark and try |
| FX_R07.03.16 | Ska | W1 | Föremålet startpunkt ska finnas: där skepp börjar och återuppstår. Egenskaper: lag, riktning. | Built in a later wave; mark and try |
| FX_R07.10 | Ska | W1 | Om en banfil saknas eller är trasig ska spelet visa filens namn och felet och gå tillbaka till menyn. Ingen… | Built in a later wave; mark and try |
| FX_R07.14 | Ska | W3 | Är en startpunkt upptagen när ett skepp ska återuppstå ska nästa lediga startpunkt för laget användas; finn… | Built in a later wave; mark and try |
| FX_R11.26 | Ska | W5 | Varje medföljande bana och uppdrag ska kunna öppnas i editorn och sparas som eget. | Built in a later wave; mark and try |
| FX_R13.02 | Ska | W3 | En resultatskärm ska visas efter varje match och uppdrag. | Built in a later wave; mark and try |
| FX_R16.03 | Ska | W2 | Banprognosen ska kunna visas som en linje framför skeppet. Regeluppsättningen ska avgöra om den är tillåten… | Built in a later wave; mark and try |
| FX_R16.04 | Ska | W3 | Menyerna ska omfatta huvudmeny (Spela, Editor, Inställningar, Avsluta), val av läge, bana, skepp och utrust… | Built in a later wave; mark and try |
| FX_R16.05 | Ska | W3 | Esc ska pausa under spel och gå tillbaka i menyer. Programmet ska avslutas från menyn. | Built in a later wave; mark and try |
| FX_R18.08 | Ska | W1 | Simuleringen ska ha enhetstester som körs utan grafik vid varje bygge, och minst täcka listan nedan. | Built in a later wave; mark and try |
| FX_R18.15 | Bör | W5 | Editorns gränssnitt ska byggas med libGDX eget gränssnittsbibliotek (scene2d.ui) med VisUI. | Built in a later wave; mark and try |
| FX_R18.19 | Ska | W1 | Simuleringen ska efter varje steg lämna en lista av händelser (föremål skapat, träff, explosion, landning, … | Built in a later wave; mark and try |
| FX_R19.06 | Ska | W1 | Ett fel i spelslingan ska loggas en gång och föra spelaren till menyn, inte upprepas varje bildruta. | Built in a later wave; mark and try |

## Waits for an answer (22)

Action: decided in ADR 0131, as a rule as built with the wording made precise.

| Req. | Prio | Wave | Requirement | Why open |
|---|---|---|---|---|
| FX_R01.03 | Ska | W4 | Allt som syns i spelvärlden och rör sig ska ha massa och hastighet och kunna påverka annat enligt kapitel 5. | W4 question 2: particles part of all that moves? |
| FX_R05.08 | Ska | W4 | En tryckvåg ska ge alla föremål den passerar en knuff utåt från centrum, i omvänd proportion till föremålet… | W4 question 1–2: least shot mass 50, particles |
| FX_R14.02 | Ska | W4 | När fronten passerar ett föremål ska det få en knuff utåt, en gång per våg, som avtar med avståndet och del… | W4 question 1–2 |
| FX_R03.09 | Ska | W5 | En bana ska kunna ange bränsle som obegränsat, rikligt eller knappt. Med knappt bränsle ska gravitationsslu… | W5 question 5: scarce fuel is not scarce |
| FX_R04.15 | Ska | W2 | Skepp och andra föremål i nivå A ska ha ett mjukt fartak: när farten överstiger takfarten plus den lokala f… | W1 16 B: thrust over the speed cap in free space |
| FX_R04.18 | Ska | W1 | Inget föremål ska kunna passera genom en vägg eller en fast kropp, oavsett fart upp till det hårda taket oc… | W1 15 d: an object swallowed by the moon → built with FX_R04.28 (A) |
| FX_R19.03 | Ska | W1 | Tiden från tangenttryck till verkan i simuleringen ska vara högst ett steg. | W1 15 c: a key within 1/60 s |
| FX_R07.03.11 | Ska | W6 | Föremålet plock ska finnas: föremål som tas upp vid beröring. Egenskaper: bränsle, energi, vapen, massa- el… | W6 I: a pickup's "weapon" = rounds? |
| FX_R07.04 | Ska | W5 | Varje egenskap som lagras i en banfil ska ha verkan i spelet och gå att ändra i editorn. Fält som läses in … | W5 question 11: orbits' x/y unused; an object's shape |
| FX_R09.01 | Ska | W8 | Lägena i tabellen ska finnas, i de milstolpar som anges. | Sandbox for 1–4, or the flight lab? |
| FX_R09.03 | Ska | W5 | Alla lägen ska kunna ha tidsgräns. | W5 question 2: a time limit in every mode; the W8 modes have tests (C) |
| FX_R09.16 | Ska | W7 | Spelet ska levereras med ett övningsuppdrag och en kampanj på minst 10 uppdrag, byggda i den egna editorn. | 0073 question 1: built in our own editor |
| FX_R10.01 | Ska | W7 | Ett uppdrag ska bestå av en bana, en lista av mål, en lista av händelser, startutrustning och texter, lagra… | 0067 question 1: the mission in the level file? |
| FX_R10.09 | Ska | W7 | Kontrollpunkter ska spara uppdragets läge, och ett förstört skepp ska fortsätta därifrån. | 0067 question 2: where a checkpoint restarts |
| FX_R11.03 | Ska | W5 | Väggar ska ritas som polygoner: lägga till, flytta och ta bort punkter, med fästning mot rutnät och vinklar… | Named wall materials |
| FX_R11.06 | Ska | W5 | En egenskapspanel ska visa alla egenskaper hos det markerade, med enhet och förval. | The property panel with several selected |
| FX_R11.07 | Ska | W5 | Gravitationsfältet ska kunna visas ovanpå banan, med räckvidd per källa och den gräns där dragningen är lik… | W5 question 4: the engine limit's load |
| FX_R13.04 | Ska | W5 | Rekord ska sparas per bana och regeluppsättning. Ett rekord satt med andra regler än banans standard ska mä… | W5 question 1: the level's standard rules |
| FX_R14.13 | Ska | W4 | En explosion ska bestå av blixt, splitter, gnistor, rök, tryckvåg, ljud och skärmskak, alla skalade efter d… | W4 question 4: three sizes enough? |
| FX_R18.18 | Bör | W0 | Namn i koden ska vara på engelska. | Swedish names in requirement tracking |
| FX_R19.01 | Ska | W9 | Spelet ska hålla 60 bildrutor per sekund i 1920 × 1080 på referensdatorn (Apple M1 med inbyggd grafik) i en… | W9 question 1: the measurement as proof → measured again in step 4 |
| FX_R19.02 | Ska | W4 | Ett simuleringssteg ska i snitt ta högst 4 ms vid samma last. | W4 question 3: eight waves in the load test |

## Only a person can judge, no `manuell:` line (12)

Action: a `manuell:` line to the release gate (stream C); then as a human check.

| Req. | Prio | Wave | Requirement | Why open |
|---|---|---|---|---|
| FX_R01.04 | Ska | W3 | Spelet ska kunna spelas av flera spelare vid samma dator. | Several at one computer; W3 T1 |
| FX_R02.04 | Ska | W3 | Handkontroll ska ge steglös gas, och ska kunna styra antingen med vänster/höger eller med \"peka dit\", där… | Keys at once; W3 T1 |
| FX_R02.06 | Ska | W3 | Två spelare ska kunna dela ett tangentbord, och upp till fyra ska kunna spela lokalt med handkontroller. | Gamepad; W3 T2, no hardware |
| FX_R01.05 | Ska | W5 | Banor ska kunna byggas i en inbyggd editor utan programmering. | A level without programming; W5 15 min |
| FX_R11.01 | Ska | W5 | Editorn ska vara inbyggd i spelet. Man ska kunna gå från redigering till provspel och tillbaka på under två… | The editor; W5 15 min, switch to test play |
| FX_R05.01 | Ska | W4 | Föremål ska delas i nivåerna A, B och C enligt tabellen, med angivna högsta antal som ska klaras i 60 bildr… | 60 fps in the window; frameTime |
| FX_R05.01.01 | Ska | W4 | Nivå A (skepp, last, asteroider, minor, skeppsdelar) ska klara 200 föremål samtidigt i 60 bildrutor per sek… | 60 fps; frameTime |
| FX_R05.01.02 | Ska | W4 | Nivå B (skott, missiler, skrot, splitter) ska klara 2 000 föremål samtidigt i 60 bildrutor per sekund. | 60 fps; frameTime |
| FX_R05.01.03 | Ska | W4 | Nivå C (motorstoft, gnistor, rök, stjärnstoft) ska klara 20 000 föremål samtidigt i 60 bildrutor per sekund. | 60 fps; frameTime |
| FX_R05.13 | Ska | W4 | Asteroider och annan lös materia ska kunna flyttas med skott, motorstråle, tryckvåg och knuff, och kunna an… | Asteroids as weapon and tool |
| FX_R07.02 | Ska | W5 | Banor ska kunna vara från en skärm stora upp till minst 100 000 e breda, och spelas på samma sätt oavsett s… | Plays the same at any size; W5 T8 |
| FX_R14.16 | Ska | W4 | Förvrängning, skärmskak, blixtar och partikelmängd ska kunna ställas var för sig från 0 till 100 %. Spelet … | Playable with every effect at 0 % |

## A human check (`manuell:`) (25)

Action: the customer's short play session, or a decision the customer approves without own check (steps 5–6).

| Req. | Prio | Wave | Requirement | Why open |
|---|---|---|---|---|
| FX_R18.11 | Ska | W0 | Projektet får inte innehålla beroenden eller kod som inte används. | No unused code; W0's check |
| FX_R01.01 | Ska | W1 | Spelet ska vara ett 2D-spel där spelaren styr ett skepp med rotation och dragkraft under tröghet. | A ship with thrust and inertia; W1 question 2–4 |
| FX_R01.02 | Ska | W1 | Gravitation från kroppar i världen ska vara den mekanik som mest påverkar hur man flyger, och ska kunna utn… | Gravity matters most; W1 |
| FX_R01.06 | Ska | W1 | Där fysikalisk korrekthet och spelkänsla står mot varandra ska spelkänslan gå före. Simuleringen ska inte v… | Feel before physics; W1 |
| FX_R16.07 | Ska | W1 | Spelet ska kunna köras i fönster och i helskärm utan att byta skärmens upplösning. | Window and full screen; W1 question 7 |
| FX_R01.11 | Ska | W7 | Uppdrag ska kunna byggas i den inbyggda editorn utan programmering. | Missions in the editor; W7 |
| FX_R02.16 | Ska | W7 | Ett övningsuppdrag ska lära ut rotation, gas, broms, svävning, bana runt en planet och slunga, ett moment i… | The tutorial teaches; W7 |
| FX_R13.12 | Bör | W9 | Utseenden som inte påverkar spelet (skeppsform, motorflammans färg, explosionsstil) ska kunna låsas upp av … | Looks to unlock; also a test that the stunt points reach the profile file (stream B) |
| FX_R14.10 | Bör | W9 | Ett bakgrundsnät ska kunna visas, som buktar in mot kroppar i proportion till dragningen och krusas av tryc… | The grid |
| FX_R14.15 | Bör | W9 | En lyckad slunga och fart över det mjuka taket ska synas och höras, till exempel som fartstreck och en stig… | Speed lines and tone |
| FX_R14.19 | Ska | W1 | Bildstilen ska vara linjegrafik mot mörk bakgrund med högst åtta grundfärger. Spelare och lag ska skiljas å… | Colour and shape |
| FX_R15.04 | Bör | W9 | Gravitationen ska höras: en låg ton som växer med dragningen där skeppet är. | Gravity's tone |
| FX_R15.05 | Bör | W9 | När en tryckvåg passerar kameran ska en duns höras, och övrigt ljud ska sänkas i styrka och ton en kort stu… | The wave's thump |
| FX_R15.06 | Bör | W9 | Musik ska finnas i lager som följer läget: lugn, spänning, strid. Banan ska välja musik. | The music |
| FX_R16.10 | Bör | W9 | Gränssnittet ska ha färgval som fungerar vid nedsatt färgseende, möjlighet att minska blixtar, och val mell… | Colour vision and fewer flashes |
| FX_R16.16 | Bör | W9 | Menyer, HUD, resultat och editorns panel ska ritas i spelets bildstil och genom glöden, med samma färgrolle… | One look |
| FX_R16.17 | Bör | W9 | Gränssnittet ska använda ett medföljande typsnitt med fri licens, med å, ä, ö och tecken som ², skarpt i va… | The font |
| FX_R16.18 | Bör | W9 | Varje skärm ska vara genomgången för layout, ordval och enhetlighet på svenska och engelska, och dess texte… | The texts |
| FX_R16.20 | Bör | W9 | Text som ritas över spelvärlden, som resultat och provspelets panel, ska ha en bakgrund som håller den läsb… | Backdrops |
| FX_R19.08 | Ska | W9 | Spelet ska kunna lämnas ut som ett paket med egen Java-miljö, så att användaren inte behöver installera Java. | The package on another computer |
| FX_R03.13 | Kan | W9b | Ett moderskepp ska kunna flygas av två spelare, en som styr och en som sköter vapnen. | A mother ship for two |
| FX_R07.03.15 | Kan | W9b | Föremålet maskhål ska finnas: par som flyttar föremål med bibehållen hastighet. Egenskaper: par, radie. | Wormholes |
| FX_R07.07 | Kan | W9b | Förstörbar terräng: väggar som nöts bort av skott, explosioner och skepp. | Walls that wear |
| FX_R11.20 | Kan | W9b | En editor för skeppsformer och skeppsklasser. | The ship editor |
| FX_R12.05 | Kan | W9b | På högsta svårighetsgrad ska datorstyrda skepp kunna använda slungor och krökta skott. | Bots that sling |

## Umbrella (1)

Action: follows its parts.

| Req. | Prio | Wave | Requirement | Why open |
|---|---|---|---|---|
| FX_R07.03 | Ska | W8 | Föremålen i tabellen ska finnas, i de milstolpar som anges. | The level's objects |

## Planned (26)

W10 (the network) waits until after 1.0, by the customer's word. FX_R17.16 moves to W10; FX_R10.15, FX_R12.11 and FX_R12.12 are struck (`docs/adr/0131`).

| Req. | Prio | Wave | Requirement |
|---|---|---|---|
| FX_R01.10 | Ska | W10 | Spelet ska kunna spelas över nätverk. |
| FX_R10.15 | Kan | Senare | Egna skript som komplement för avancerade byggare. |
| FX_R12.11 | Kan | Senare | Svårighet som anpassar sig efter hur spelaren klarar sig. |
| FX_R12.12 | Kan | Senare | Datorstyrda skepp som lär sig av hur de blir nedskjutna. |
| FX_R13.08 | Bör | W10 | I Strid ska poängen för ett nedskjutet skepp bero på skillnaden i poäng mellan de två, så att den som ligge… |
| FX_R16.12 | Bör | W10 | Spelare ska kunna chatta med varandra i nätverksspel. |
| FX_R17.01 | Ska | W10 | Servern ska äga simuleringen. Klienter skickar bara sina reglage och får aldrig bestämma positioner eller t… |
| FX_R17.02 | Ska | W10 | Speldata ska skickas över UDP. Sådant som måste komma fram (anslutning, banfil, händelser, chatt) ska gå på… |
| FX_R17.03 | Ska | W10 | Klienten ska skicka hela sitt reglageläge med löpnummer 30–60 gånger per sekund och upprepa det tills serve… |
| FX_R17.04 | Ska | W10 | Servern ska skicka världens läge minst 30 gånger per sekund, begränsat till det som är nära klientens synfä… |
| FX_R17.05 | Ska | W10 | Klienten ska rita andra skepp och föremål utjämnat mellan två mottagna lägen, 100 ms bakåt i tiden som förv… |
| FX_R17.06 | Bör | W10 | Det egna skeppet ska förutsägas i klienten och rättas mot serverns svar över högst 0,2 s. |
| FX_R17.07 | Ska | W10 | Spelet ska vara spelbart vid 150 ms tur och retur, 2 % tappade paket och 20 ms variation: åtta klienter ska… |
| FX_R17.08 | Ska | W10 | Kroppar i fasta banor ska räknas ur den gemensamma speltiden och inte skickas. |
| FX_R17.09 | Ska | W10 | Partiklar ska räknas i varje klient. Skott och splitter ska skickas som födelsehändelser och därefter räkna… |
| FX_R17.10 | Ska | W10 | Servern ska kunna köras fristående utan grafik från kommandoraden, och startas inifrån spelet av den som bj… |
| FX_R17.11 | Ska | W10 | Servrar i det lokala nätet ska hittas automatiskt. Det ska också gå att ansluta med adress. |
| FX_R17.12 | Ska | W10 | Minst 8 spelare ska kunna spela samtidigt, med 16 som mål. |
| FX_R17.13 | Bör | W10 | Spelare ska kunna ansluta och lämna under pågående match, och datorstyrda skepp ska fylla luckorna. |
| FX_R17.14 | Ska | W10 | En klient som saknar banan ska få den från servern, med kontrollsumma. |
| FX_R17.15 | Ska | W10 | Protokollet ska ha versionsnummer, och klienter med annan version ska nekas med ett besked som anger båda v… |
| FX_R17.16 | Kan | Senare | Träffbedömning som tar hänsyn till skyttens fördröjning. |
| FX_R17.17 | Bör | W10 | Det ska gå att ansluta till en server över internet, genom en öppnad port eller en mellanserver. |
| FX_R17.18 | Ska | W10 | Servern ska kunna rätta och ta bort skott och splitter som klienten räknat fel. |
| FX_R17.19 | Ska | W10 | När en spelare tappar anslutningen ska en datorstyrd spelare ta över skeppet eller skeppet tas bort, enligt… |
| FX_R17.20 | Ska | W10 | Utvecklingsläget ska ha en inbyggd simulator för fördröjning, tappade paket och variation. |
