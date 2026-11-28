# Flyglabb-domarens rapport, W1

Datum: 2026-11-28. Granskad commit: `2845ef6`. Dator: Apple M1, macOS, Java 24 som startare.
Skriven av granskningsagenten `flyglabb-domare`. Jag har inte ändrat kod, tester, krav eller datafiler.

**Arbetsträdet ändrades av någon annan medan jag granskade.** När jag var klar visade `git status` ändringar i `client-core`, `desktop` och `session` som inte är mina (bland annat en ny `LabSession` och flyttade klasser). `sim`, `lab`, `format` och `assets` var orörda hela tiden, så allt om fysiken, labbet, banan och värdena gäller. Rad- och filhänvisningar till `FlightLab` i B1 gäller commit `2845ef6`.

**Utfall: 0 Hinder, 5 Brister, 14 Noteringar.**

Fysiken håller mot kapitel 21 på varje punkt jag har kunnat mäta: gravitationskurvan, passagen, slungan, banan, tunnlingen och upprepbarheten. Bristerna gäller sådant runt omkring: ett reglage som stoppar programmet, friktionen vid ihållande kontakt, krockhändelser i vila, kläm mot vägg, och en labbscen som jämför två olika saker.

Jag kan inte se fönstret, känna styrningen eller avgöra om det är roligt. Det som sägs om skärmbilden nedan är räknat ur värdena, inte sett.

## Så gjordes granskningen

| Vad | Hur |
|---|---|
| `./gradlew labb` | Kört två gånger. `rapport.md`, `matvarden.csv` och de fem diagrammen lästa; diagrammen också tittade på som bilder |
| Labbets scener | Koden läst (`lab/src/main/java/.../lab/`) |
| Simuleringen | `World`, `Bodies`, `Mover`, `Walls`, `Geometry`, `Tuning`, `LevelRules` och `sim.api` lästa; testerna i `sim/src/test` genomgångna efter namn, `DeterminismTest` läst |
| Egna körningar | Sju små Java-program mot de byggda klasserna i `sim`, `format` och `session`, och en egen RK4-räkning i Python som inte använder spelets kod. Allt ligger utanför repot, i agentens scratch-katalog |

Ord jag använder: **kört** = jag har själv kört det och sett talet. **Läst** = följer av koden, inte kört. **Räknat** = egen uträkning. **Antaget** = inte kontrollerat.

## 1. Mätt mot väntat

| Punkt | Mätt | Väntat | Avvikelse | Källa |
|---|---|---|---|---|
| Starkaste dragning, landbar planet / slungkropp / måne | 80,000000000 / 250,000000000 / 200,000000000 e/s² | högst 80 / 250 / 200 | 0 | labb; kört själv |
| Dragning på ytan, 1 nm innanför och 1 nm utanför | 80 / 80 / 79,999999999 | 80 | 0 | kört |
| Dragning i centrum | 0 (ingen riktning, ingen kraft) | inget krav | – | kört |
| Dragning vid räckviddens slut och strax utanför | 0 och 0; 1 µe innanför: 1·10⁻¹⁶ | exakt 0 | 0 | kört |
| Avtoningen börjar vid 80 % av räckvidden utan språng | 5,000000 på båda sidor (planeten) | kontinuerlig | 0 | kört |
| Riktning och summa av två källor | (−17,28; −23,04) och −25,0 | samma, räknat för hand | 0 | kört |
| Flykthastighet, landbar planet | 193,1 e/s | cirka 220 | −12 % | labb; kört 193,15 |
| Flykthastighet, slungkropp (räckvidd 4 000) | 463,9 e/s | 500 | −7 % | labb; kört 463,89 |
| Flykthastighet, slungmåne | 221,0 e/s | cirka 245 | −10 % | labb; kört 221,05 |
| Flykthastighet, banans "jätten" (räckvidd 2 400) | 438,2 e/s | 500 | −12 % | kört |
| Sväng vid ytan, halva flykthastigheten, **med kapitel 21:s energi** (250 e/s i oändligheten, 312 vid kanten) | 80,05° | cirka 85 (exakt formel: 83,6) | −6 % (−4 %) | kört; egen RK4 80,05 |
| Sväng vid ytan, hela flykthastigheten, med kapitel 21:s energi (534 vid kanten) | 37,97° | cirka 40 (38,9) | −5 % (−2 %) | kört; egen RK4 37,97 |
| Sväng vid ytan, 250 e/s **vid räckviddens kant** (labbets fall) | 103,1° (labb), 102,65° (hel passage, kört) | inget riktvärde finns för detta fall | se fynd B5 | labb; kört; egen RK4 102,65 |
| Sväng vid ytan, 500 e/s vid kanten | 42,23° (labb), 42,00° (kört) | – | – | labb; kört; egen RK4 42,00 |
| Fart närmast ytan vid 250 e/s infart | 524,6 e/s (kant), 556,8 (kap. 21:s energi) | "ungefär 560" (kapitel 4) | −6 % / −0,6 % | labb; kört |
| Fart efter passage förbi stillastående kropp | 250,0000 och 500,0000 e/s | samma som in | under 0,0001 | kört, hel passage |
| Fartändring förbi stillastående måne | 9,9·10⁻⁷ e/s | 0 | – | labb |
| Största fartvinst bakom månen, infart 250 vinkelrätt | 66,2 e/s | högst 240; räknat för hand 66 | 0 mot egen räkning | labb; räknat |
| Största fartvinst från 24 håll, infart 250 / 400 / 450 | 71,3 / 35,2 / 30,5 e/s | högst 240 | – | kört |
| Största fartvinst, infart 120 | 127,8 e/s | högst 240 | – | labb |
| Cirkelbana på två ytradier, tio minuter | 599,5–600,5 e | 570–630 | ±0,08 % | labb |
| Samma bana i två timmar | 599,544–600,457 e | – | ingen drift | kört |
| Tunnling vid 1 500 e/s, vägg 1 e | 110 av 110 studsade | alla | 0 | labb |
| Tunnling, egen prövning: 6 frön × 300 föremål × 120 s, väggar 0,05–0,1 e, spets, kil, konkav vägg, två månar i rörelse, radier 0,05–30 | inget föremål i en vägg, i en kropp eller utanför banan, utom i ett klämfall (B4) | inget | se B4 | kört |
| Kanonträffens knuff | 0,5 · 450 / 100 = 2,25 e/s; åtta per sekund = 18 e/s² = 9 % av motorn | drygt 2 e/s; knappt en tiondel | stämmer | räknat; går inte att mäta i W1, kanonen finns inte |
| Tillståndssumma | `0x50ac941113557b59` i varje körning | samma två gånger | 0 | se avsnitt 6 |

**Slutsats om riktvärdena.** Alla sex riktvärden i min rolldefinition håller. De tre flykthastigheterna är 7–12 % lägre än kapitel 21 anger, eftersom kapitel 21 räknade med oändlig räckvidd och simuleringen tonar ned dragningen till noll. Det är kravet (FX_R04.08) som ger skillnaden, inte ett fel.

## 2. Mäter labbets scener rätt sak?

**Passagen (`FlybyScene`).** Förklaringen att "infart 250 e/s" är farten vid räckviddens kant och inte i oändligheten håller, och jag har räknat den på tre sätt:

1. *Formeln.* För en hyperbel med närmaste avstånd r, fart v∞ långt borta och μ = g₀R² är excentriciteten e = 1 + r·v∞²/μ och svängen 2·arcsin(1/e). Vid ytan och halva flykthastigheten blir e = 1,5 och svängen 83,6°; vid hela 38,9°. Kapitel 21:s "ungefär 85" och "ungefär 40" stämmer alltså.
2. *Energin.* Labbets sond har 250 e/s vid 4 000 e och 524,6 vid ytan. Innanför 3 200 e är fältet rent Newton, och där motsvarar den banan v∞ = 166 e/s, alltså en tredjedel av flykthastigheten, inte hälften. En tredjedel ger en skarpare sväng: 109,6° till oändligheten, 102,65° mätt vid 4 000 e.
3. *Egen integrering* (RK4, steg 0,5 ms, egen kod): 102,65° och 42,00° för labbets två fall; 80,05° och 37,97° när sonden i stället får kapitel 21:s energi. Simuleringen ger samma tal på två decimaler när jag kör en hel passage in och ut.

Av de 3,6 graderna mellan formelns 83,6° och de mätta 80,05° kommer 2,7 av att riktningen mäts vid 4 000 e i stället för i oändligheten, 0,5 av avtoningen och 0,3 av att passagen sker 5 e över ytan.

Labbets tal 103,1 skiljer sig 0,45° från min hela passage. Det kommer av att scenen simulerar halva passagen och dubblar: det första steget vrider farten g·dt/v = 0,22° innan sonden rört sig (räknat; stämmer med skillnaden). Se N8.

**Slungan (`SlingshotScene`).** Mäter rätt. Jag räknade för hand: i månens ram kommer sonden med 277 e/s, månen kan vrida den högst cirka 33°, och i världens ram ger det 316 e/s, alltså +66. Labbet mäter +66,17. Taket "högst 240" prövar däremot ingenting; 240 nås aldrig med dessa värden.

**Banan, gravitationskurvan, tunnlingen.** Mäter rätt. Tunnlingsscenen skjuter bara från ett håll mot en rak vägg och en stillastående kropp; mina slumpade körningar med hörn, tunna väggar och månar i rörelse fann inget utöver B4.

**Samma indata (`DeterminismScene`).** Jag spelade upp samma reglage själv: skeppet lämnar aldrig banans vänstra halva (x mellan 66 och 4 644), 234 av 243 krockar är mot "hemma", och det når varken "jätten" eller månen. Scenen visar upprepbarhet, men inte för krock mot en kropp i rörelse. Se N9.

**Fartaket (`SpeedCapScene`).** Räknar rätt men flaggar fel fall. Se avsnitt 5 och B5.

**Diagrammen.** Kurvorna stämmer med talen. Två saker vilseleder, se N10.

## 3. Fynd

### Hinder

Inga.

### Brister

**B1. Första raden i reglagepanelen stoppar flyglabbet.**
*Var:* `assets/data/tuning.json` rad 4 (`ship.mass`), `Tuning.isSimulationValue` (`sim/.../internal/Tuning.java` rad 37–54), `FlightLab.apply` (`desktop/.../FlightLab.java` rad 195–200) och `render` (rad 143–146).
*Vad:* `ship.mass` används inte av någon kod (läst: enda träffarna är datafilen och ett test i `format`). Panelen listar den först och markerar den från början. Ändras den skickas `SetTuning("ship.mass")` till simuleringen, som svarar `IllegalArgumentException: unknown tuning value 'ship.mass'`. Kört genom `Match` och simuleringen: felet kommer vid nästa steg. Läst i `FlightLab`: felet fångas, skärmen "Flyglabbet kan inte startas" visas, och R nås inte längre eftersom omstarten ligger i den kod som inte körs efter ett fel.
*Varför:* Vågen slutar med att beställaren skruvar på just den här panelen. `spelprov.md` varnar redan för raden, men en varning är inte en rättning, och ett oanvänt värde strider mot "inget i förväg". Rättningen är en rad: ta bort värdet tills något använder det.
*Läget i arbetsträdet:* i det pågående, ocommittade arbetet ligger samma logik i `client-core/.../api/LabSession.java`. Där skickas `ship.mass` fortfarande till simuleringen (läst, `apply`), men felskärmen ser ut att få en väg ut med R. `tuning.json` är oförändrad. Jag har inte kört den versionen; den hänvisar till `Simulations.tuningNames()`, som inte fanns i `sim` när jag tittade.

**B2. Ett föremål som ligger an mot en yta sitter i praktiken fast i sidled.**
*Var:* `Mover.bounce`, `sim/.../internal/Mover.java` rad 196–198; `wall.friction` 0,1 och `body.friction` 0,2 i `tuning.json`.
*Vad:* Friktionen tar en fast andel av farten längs ytan vid varje kontakt. Vid ihållande kontakt blir det en kontakt per steg, 120 per sekund, oavsett hur hårt föremålet trycker. Kört:

| Fall | Fart efter 10 s full gas | Utan friktion |
|---|---|---|
| Längs en vägg, nosen 5° in mot väggen | 31,6 e/s | 1 992 e/s |
| Nosen 45° in mot väggen | 10,6 e/s | 1 414 e/s |
| På "hemma", gas exakt längs ytan | 6,7 e/s | – |
| På "jätten", gas längs ytan | 6,7 e/s | – |

En enstaka studs fungerar som väntat: (300; −30) blir (270; 15).
*Varför:* Värdet 0,1 läses som "tio procent", men betyder 99,999 % per sekund vid anliggning. Provflygningens steg 7 säger att skeppet ska "studsa, inte fastna"; den som håller gasen snett in mot en vägg kryper i 10–30 e/s. Inget test prövar ihållande glid (`slidingAlongAWallLosesSpeedToFriction` prövar en kontakt). En friktion som står i proportion till trycket mot ytan löser det, men ändrar tillståndssumman och ska då bytas i en egen `golden`-commit.

**B3. Vila rapporteras som krock, 120 gånger per sekund.**
*Var:* `Mover.REPORT_SPEED = 1.0` (`Mover.java` rad 23–24) och villkoret på rad 199.
*Vad:* Kommentaren säger att långsammare stötar är vila och inte rapporteras. Tröskeln är en fast fart, men farten ett vilande föremål hinner få på ett steg är accelerationen gånger 1/120 s. Kört:

| Fall | Krockhändelser |
|---|---|
| Vila på landbar planet (80 e/s²), 590 s | 0 |
| Vila på månen (200 e/s²), 590 s | 70 799 (störst 1,24 e/s) |
| Vila på slungkroppen (250 e/s²), 590 s | 70 799 (störst 1,56 e/s) |
| Skepp som trycker rakt mot en vägg med full gas, 10 s | 1 179 |

*Varför:* Händelseströmmen är ett av gränssnitten som fryses vid grinden, och W2–W4 hänger skada, ljud och gnistor på den. Båda slungkropparna i kapitel 21 ligger över tröskeln. I W1 märks det inte, eftersom `FlightLab` samlar händelserna utan att använda dem (läst).

**B4. En kropp i rörelse kan trycka ett föremål in i och genom en vägg.**
*Var:* `Mover.pushOutOfOverlaps` (`Mover.java` rad 209–238): varje varv flyttar först ut ur väggar, sedan ut ur kroppar, så kroppen får sista ordet. `pushAwayFrom` (rad 240–258) flyttar bort från närmaste kantpunkt, vilket är längre in när mittpunkten redan är inne. Varken `LevelChecks` eller `LevelRules` hindrar en bana där en kropps väg går närmare en vägg än ett föremåls diameter.
*Vad:* Kört, måne i bana förbi en mur:

| Månens fart | Mur | Spalt | Föremål | Utfall |
|---|---|---|---|---|
| 120 e/s | 1 e | 1 e | radie 6 | 1,4 e in i muren, inget igenom |
| 120 e/s | 1 e | 0,5 e | radie 2 | 4 av 21 på murens baksida |
| 400 e/s | 1 e | 3 e | radie 6 | 18 av 21 på murens baksida |
| 120 e/s | 50 e | 0,5 e | radie 2 | mittpunkten inne i muren i tiotusentals steg; kommer inte ut |

Inget blev NaN och inget hängde sig. Mitt slumpprov fann samma sak en gång av sex frön (radie 26,7 klämd 5,7 e in i en tunn vägg av en måne).
*Varför:* FX_R04.18 står som `klar` och säger "inget föremål ska kunna passera genom en vägg"; FX_R04.19 säger "aldrig kvar inne i en vägg efter ett steg". Klämning hör till FX_R04.28 i W2, men undantaget står ingenstans. I den medföljande banan kan det inte hända: månens väg går som närmast 718 e från en vägg (räknat). Minsta rättning i vågen är antingen en spelbarhetsregel som avvisar en kropp vars väg går nära en vägg, eller att undantaget skrivs ut där kraven redovisas. Vilket avgör inte jag.

**B5. Labbet flaggar två riktvärden som avvikande av fel skäl.**
*Var:* `FlybyScene.java` rad 36–39 och 87–88; `SpeedCapScene.java` rad 85–92.
*Vad:*
- "Infart 250 e/s: sväng 103,1°, cirka 85" jämför fart vid räckviddens kant med kapitel 21:s fart i oändligheten (avsnitt 2). Med samma energi som kapitel 21 ger simuleringen 80,05°, inom toleransen.
- "Slungkroppen, infart 600 e/s: minsta marginal −6,24" gäller en sond som redan är 150 e/s över takfarten innan den når fältet. Marginalen är negativ därför, inte för att taket bromsar slungan (avsnitt 5).

*Varför:* Rapporten är grindens mätinstrument. Två falsklarm lär läsaren att "avviker" inte betyder något. Scenen bör mäta kapitel 21:s fall med kapitel 21:s energi, och redovisa svängen för fart i fri rymd som ett eget mätvärde, eftersom det är den farten spelaren har och banbyggaren räknar med.

### Noteringar

**N1. Tumregeln för slungkroppar behöver räknas om till fart i fri rymd.** Kapitel 4 säger att flykthastigheten ska vara ungefär dubbla infarten för 85°. Med ändlig räckvidd blir svängen större för samma fart i fri rymd (kört, passage vid ytan):

| Kropp | 250 e/s | 350 e/s | 450 e/s |
|---|---|---|---|
| Slungkropp, räckvidd 4 000 | 103° | – | – |
| "jätten", räckvidd 2 400 | 116,5° | 74,9° | 51,5° |
| "jätten", passage på två ytradier | 87,8° | – | – |
| "hemma" (150 / 250 e/s) | 76,3° / 34,7° | | |

Kapitel 21 bör få de mätta talen efter provflygningen.

**N2. Den verkliga slungan är värd en tredjedels sekund gas.** Bästa vinst vid 250 e/s är +66 e/s. Motorn ger 200 e/s². Utan bränsle och utan mjukt tak i W1 finns inget skäl att slunga för fartens skull; det månen ger är riktningsändring. I den medföljande banan (kört: 7 308 sonder utan gas från de tre öppningarna, alla månens lägen):

| Infart | Krock "jätten" | Krock månen | Ren passage | Vinst över 20 e/s | Största vinst |
|---|---|---|---|---|---|
| 150 e/s | 64 % | 8 % | 20 % | 10 % av de rena | +101 |
| 250 e/s | 46 % | 7 % | 41 % | 4,4 % | +64 |
| 350 e/s | 38 % | 6 % | 50 % | 1,6 % | +42 |

De bästa passagerna går 13–40 e över månens yta. Slungbonusen (FX_R04.14, W2) är det som är tänkt att göra slungan kännbar; beställaren bör inte döma slungan slutgiltigt i W1.

**N3. På "jätten" fastnar skeppet.** Kört: ett orört skepp från fältets kant slår i efter 37,6 s i 435 e/s och blir liggande. Full gas rakt ut i 30 s lyfter 0,007 e; längs ytan nås 6,7 e/s (B2). Gas från första studsen räddar bara den som redan har nosen rätt; med 0,3 s reaktionstid blir högsta höjden 33 e. `spelprov.md` säger detta och hänvisar till R. Från månen går det däremot att lyfta, från båda sidor (kört: 300 e upp på 3,1 s), eftersom skeppets mitt ligger 6 e över ytan där dragningen är 185 e/s². Protokollets "eller på månen" stämmer alltså inte.

**N4. Skeppet startar med nosen mot en planet som inte syns.** Kört: gasen i botten från start slår i "hemma" efter 3,28 s i 690 e/s. Orört faller skeppet in och slår i efter 27,5 s i 190 e/s, sedan 57, 17, 5 och 1,7. Med `camera.zoom` 2,0 visar skärmen 360 e från topp till botten (räknat ur `Camera`), planeten är 600 e bred, och i steg 3 ligger en bana på 600 e utanför bild i höjdled. Protokollet låter beställaren zooma ut först i steg 4.

**N5. Utan mjukt tak når skeppet 1 500 e/s på 7,5 s** (kört; 450 e/s efter 2,25 s). Banan är 10 000 e bred. Fartkänslan i W1 är alltså utan det tak som kommer i W2.

**N6. Fria föremål krockar inte med varandra eller med skeppet.** Kört: skeppet går rakt igenom en sten (minsta avstånd 0,42 e mot radiesumman 20, ingen händelse); två stenar går igenom varandra. Läst: `World.step` har ingen sådan prövning. FX_R04.20 hör till W3 och protokollet säger det.

**N7. Kanter som saknar regel.**
- *Två kroppar som möts:* två månar på korsande banor går igenom varandra, och ett föremål emellan hamnar upp till 10,5 e inne i en kropp (kört, 73 steg). Ingen kontroll hindrar banan.
- *Banans kant:* utan ramväggar fortsätter allt ut för alltid; skeppet stod på x = −83 481 efter en minut i en bana 1 000 e bred (kört). FX_R07.05 hör till W5; den medföljande banan har ram.
- *Kort räckvidd:* med räckvidd under 1,25 ytradier börjar avtoningen under ytan, och dragningen på ytan blir lägre än ytgravitationen (kört: 34,6 i stället för 80 vid räckvidd 330). Följer formeln, men "ytgravitation" betyder då inte dragningen på ytan.
- *Snabb måne:* när månens centripetalacceleration överstiger dess ytgravitation slungas det som ligger på den av (kört). Väntat, men värt att veta inför FX_R04.27.

**N8. Halv passage dubblad ger 0,45° för mycket** i `FlybyScene` (avsnitt 2). En hel passage in och ut är enklare och rätt.

**N9. Labbets upprepningsflygning rör aldrig en kropp i rörelse** (avsnitt 2). Tillståndssumman står dessutom i kolumnen "Jämförs med", medan värdet är antalet kontrollpunkter, 120 (`DeterminismScene.java` rad 77–82), och summan saknas i `matvarden.csv`.

**N10. Två diagram vilseleder.** `slunga-vinst.svg` drar en rak linje över de 17 passager som slutade i krock, från −225 till +225 e, som om det fanns mätpunkter där. `passage.svg` och `slunga-bana.svg` ritas med lika skala på båda axlar, men ändsiffran på den axel som inte fyller rutan visar datans största värde och inte värdet vid rutans kant (sett: `slunga-bana.svg` anger 195 överst, där rutan räknat når cirka 820).

**N11. Kommandot `SetTuning` tar vilket tal som helst.** Läst: inget golv eller tak. Panelen stegar 5 % eller 0,05 åt gången och kan föra studs över 1 och friktion under 0. NaN kan inte komma från panelen. Antaget, inte kört: ett NaN-värde ger ett skepp utan läge, utan fel.

**N12. Tal i koden.** `REPORT_SPEED` (B3) är ett avstämningsvärde och står i `Mover`. `omfang.md` nämner redan inbromsningen i "peka dit".

**N13. Vila i övrigt är stabil.** Kört: på planet, slungkropp och måne i bana (120 e/s) i tio minuter svävar föremålet 0,001–0,003 e över ytan med 0,15–0,5 e/s, sjunker aldrig in (minsta höjd alltid över noll) och glider 1° längs månen. I en kil med halv öppning 1–45° och full gas in i spetsen i 30 s: ingen inträngning, inget NaN. Den medföljande banan orörd i en timme: stenen håller 598,9–600,2 e, skeppet ligger still på "hemma".

**N14. Kravet om det mjuka fartaket behöver skrivas om före W2.** Se avsnitt 5.

## 4. Banan och värdena inför provflygningen

Är banan rimlig för frågan "är det roligt att flyga i gravitation"? Ja, med de kända förbehållen. Det går att lyfta, gå i bana, ta sig till "jätten" och slunga, och jag har kört vart och ett.

| Moment | Kört resultat |
|---|---|
| Lyfta från "hemma", full gas rakt upp | 100 e på 1,24 s (169 e/s); 300 e på 2,08 s; ur fältet på 3,9 s |
| Kortaste gaspådrag som lämnar "hemma" för gott | 1,20 s |
| Gå i bana runt "hemma" | 0,6 s gas upp och 0,69 s i sidled ger 323–457 e i fyra minuter utan krock; 0,8 s och 0,63 s ger 429–541 e |
| Till "jätten" | 2 250 e till porten, 4 300 e till ytan: cirka 8 s respektive 14 s i 300 e/s (räknat) |
| Runt "jätten" i 250 e/s vid ytan | sväng 116,5°, fart närmast 500 e/s, 17 s i fältet |
| Rakt genom mittporten mot "jätten" | krockkurs. För att snudda ytan från 250 e/s ska man sikta 1 017 e vid sidan av jättens mitt; porten är 600 e bred. De två yttre öppningarna leder rätt |
| Slunga förbi månen | se N2; månen går ett varv på 84 s i 119,7 e/s |

Det som gör bedömningen svårare än den behöver vara: banfart runt "hemma" nås på 0,6 s gas och flykthastighet på en sekund, så bana kräver korta tryck. Det är en följd av kapitel 21 (motor 200, ytgravitation 80) och just det provflygningen ska bedöma.

**Förslag. Jag har inte ändrat något.**

| Fil | Värde | Nu | Förslag | Skäl |
|---|---|---|---|---|
| `tuning.json` | `ship.mass` | 100 | tas bort | B1 |
| `tuning.json` | `camera.zoom` | 2,0 | 0,75 | Visar 960 e i höjdled: hela "hemma" och en låg bana syns från start. Skeppet blir cirka 9 bildpunkter långt i ett fönster på 720 och 20 på en skärm på 1 600 (räknat, inte sett). Från 2,0 till 0,75 är 19 tryck i panelen |
| `flyglabb.json` | `spawns[0]` | (1100, 4000, 0°) | (2500, 4306, 90°) | Stående start på "hemma" med nosen upp. Kört: godkänd av spelbarhetsreglerna, orört skepp står kvar i en minut utan krockhändelse, full gas lyfter direkt. Kräver att steg 2 i `spelprov.md` skrivs om; behålls nuvarande start räcker zoomen |
| `flyglabb.json` | "jätten" `surfaceGravity` | 250 | behåll | Det är kapitel 21:s värde som ska bedömas, och R finns. Vill man slippa fällan: 190 ger lyft från vila (kört), men flykthastigheten sjunker till cirka 382 e/s (räknat) och kroppen är inte längre en slungkropp enligt kapitel 4 |
| `flyglabb.json` | "slungan" `periodSeconds` | 84 | behåll; 60 om slungan inte märks | 60 s ger 168 e/s och största vinst +100 i stället för +64 vid 250 e/s (kört). Andelen passager som ger vinst ändras knappt |
| `tuning.json` | `speed.hardCap`, friktion, studs | – | behåll | B2 är ett fel i modellen, inte i värdet |

**Till protokollet, steg 6.** Farten på skärmen ändras med upp till 250 e/s av "jätten" ensam (250 vid fältets kant, 500 vid ytan). En vinst på 64 e/s från månen syns bara om farten läses av utanför jättens svaga ring både före och efter.

## 5. Det mjuka fartaket, FX_R04.15

Taket är inte byggt. Det här är räkning på labbets och mina spår.

**Stillastående kropp: ingen motsägelse, och det går att visa.** Ett föremål som har farten v∞ utanför fältet har farten √(v∞² + f²) där den lokala flykthastigheten är f. Gränsen är 450 + f. Eftersom √(a² + b²) ≤ a + b ligger farten under gränsen överallt så länge v∞ ≤ 450. Labbet bekräftar: marginal 316 e/s vid infart 250 och 137 vid infart 450. Det gäller bara om "lokal flykthastighet" räknas ur samma avtonade fält som simuleringen använder, summerat över alla kroppar. Räknas den med Newtons formel för oändlig räckvidd gör gränsen ett språng på 177 e/s vid slungkroppens räckvidd (räknat).

**Den som kommer in över takfarten bromsas under passagen.** Vid infart 600 är marginalen negativ där f < (600² − 450²)/900 = 175 e/s, alltså i fältets yttre halva, och positiv närmare kroppen (+156 vid ytan, räknat). Det är labbets −6,24. Taket bromsar då det överskott föremålet hade med sig, inte det gravitationen gav. Men meningen "taket får inte minska farten under en passage förbi en kropp" är som den står inte sann för det fallet.

**Kropp i rörelse: här finns motsägelsen.** Kört, sonder från 24 håll förbi månen:

| Infart | Rena passager | Över gränsen inne i månens fält | Minsta marginal | Största fart ut |
|---|---|---|---|---|
| 250 e/s | 1 160 | 0 | +129 | 321 |
| 400 e/s | 1 272 | 0 | +15 | 435 |
| 450 e/s | 1 280 | 627 | −30 | 480,5 |

Vid 450 e/s lyfter varje lyckad slunga skeppet över gränsen innan det lämnat fältet (upp till 0,38 s), och resten av vinsten tas tillbaka efteråt: 30 e/s över gränsen är 11 kvar efter 3 s och 1,5 efter 9 s. Kravet förbjuder inte det sista, men kapitel 4:s rubrik "fartaket får inte bromsa slungan" gäller då bara för skepp som flyger under cirka 415 e/s. Detsamma gäller gas nära kroppen: 1 s gas vid slungkroppens yta från 250 e/s ger cirka 560 e/s ut, 110 över taket (räknat).

**Det större: med tidskonstanten 3 s håller taket inte emot motorn.** Motståndet är (fart − gräns)/3 s. Med gasen i botten är jämvikten där det är lika med 200 e/s², alltså 600 e/s över gränsen: 1 050 e/s i fri rymd (räknat ur kravets ordalydelse). Takfarten 450 blir då den fart skeppet sjunker tillbaka till när gasen släpps, inte den högsta farten.

**Frågor till beställaren före W2:**

1. Ska 450 e/s vara skeppets högsta fart med gasen i botten, eller farten det faller tillbaka till?
2. Ska en slunga eller gas nära en kropp kunna ge fart över takfarten som får behållas en stund, eller är 450 slutgiltigt?
3. Förslag till lydelse för passagen: "taket får inte bromsa ett föremål vars fart utanför kroppens räckvidd var högst takfarten".

## 6. Samma körning, samma summa

- `./gradlew labb` körd två gånger av mig: `0x50ac941113557b59` båda gångerna.
- `matvarden.csv` före och efter min andra körning skiljer sig bara på de tre stegtiderna. De fem diagrammen är lika byte för byte.
- Samma reglage uppspelade i mitt eget program, i en egen Java-process: samma summa.
- Inte kontrollerat: andra operativsystem och andra processorer. Allt är kört på en Apple M1.

## 7. Det jag inte har kontrollerat

- Hur något ser ut eller känns. `camera.zoom` och startpunkten är räknade.
- Att `FlightLab` verkligen visar felskärmen vid B1; jag har kört felet genom `Match` och läst resten.
- Styrningen "peka dit" utöver att mina piloter använde den utan problem.
- Kapsel och polygon som rörliga former, landning, slungbonus, mjukt tak: finns inte i W1.
- Farter över det hårda taket efter studs mot en mycket snabb kropp. Läst: taket läggs före förflyttningen, inte efter studsen. Inte kört.
