# Kravrevision W2

Granskad commit: `1974bc3`, jämförd med W1:s slut (`wave-1`, `4f1269a`). 2026-11-29. Granskare: agenten `kravrevisor`.

**Omdöme: grinden får inte passeras vid den här commiten.** 1 Hinder, 6 Brister, 8 Noteringar.

Av de 15 krav som blivit klara (13 i W2, 2 från W1) är **9 visade, 6 delvis visade och inget utan bevis**.

Hindret är att `./gradlew check` är röd: tre referensjämförelser faller, och de åberopas av två klara krav (H1). Det är känt och redovisat och stängs när referensbilderna är godkända och bytta. Inget krav står som klart genom en underskrift, beskedet "bygg klart allt" har inte gjort något krav klart, och ingen verifieringsregel är ändrad (N3).

## Vad jag gjorde

Kört av mig i en egen klon av `1974bc3` i arbetsmappen utanför repot:

- `./gradlew quick --rerun-tasks --no-build-cache`: grön på 38 s. `kravCheck: 409 requirements, 55 done, 71 cited by tests`. 251 tester, 0 överhoppade, 0 fel.
- `./gradlew :client-gdx:renderTest`: **röd**. 25 tester, 3 fel: `theLabAtItsStartZoomMatchesItsReference`, `theLabZoomedOutMatchesItsReference`, `theLabScreenWithMeasurementsAndPanelMatchesItsReference`. Övriga 22 gröna.
- `quick` och `renderTest` på var och en av de fyra tidigare commits i vågen, se N1.
- `./gradlew labb`: 30 av 30 kravmätningar, 4 av 4 riktvärden.
- Sjutton planterade ändringar, en i taget, se tabellen nedan.
- Två egna tester: vad kameran begär vid olika fart med de medföljande filerna (B3), och när skeppet landar bredvid en måne i rörelse (B1).

Kört av mig i repot: `./gradlew quick`, grön.

Läst: `krav.yaml` (W2 och skillnaden sedan `eaad823`), `matris.md`, `omfang.md`, `docs/adr/0015`–`0019`, W1:s grindrapport (läget, kravmatrisen, "Beställarens svar"), kapitel 8 och 9 i kravspecifikationen, planens avsnitt om W2, `README.md`, alla nya och ändrade tester i `sim`, `client-core`, `format`, `session` och `client-gdx`, och koden de prövar i `World`, `Mover`, `Bodies`, `AutoZoom`, `Camera`, `SceneBuilder` och `LabSession`.

**Inte kört:** `./gradlew run`. Ingen, inte heller byggaren, har sett den automatiska zoomen, flyghjälpen eller sandlådan i rörelse (`omfang.md` rad 42).

Planterade ändringar och utfall:

| Krav | Ändring | Utfall |
|---|---|---|
| FX_R04.26 | Studs och landning räknas mot världen, inte mot ytans hastighet (`Mover.java` rad 248–249) | Bara `ContactTest.anObjectSlidingOnAMoonInOrbit…` fallerar; det åberopar FX_R04.11 och 18.19. **Testet för 04.26 går igenom** |
| FX_R04.27 | Ett landat skepp får inte kroppens hastighet | `aShipLandedOnAMoonInOrbit…` fallerar |
| FX_R04.14 | Inget tak vid ett halvt varv (`World.java` rad 401) | **`sim` och `lab` gröna** |
| FX_R04.14 | Närzonen två radier från mitten i stället för tre (rad 365) | `theBonusIsInProportion…` fallerar |
| FX_R04.14 | Närzonen fem radier från mitten | **`sim` och `lab` gröna** |
| FX_R04.14 | En tiondel av flykthastigheten räcker (rad 400) | **`sim` och `lab` gröna** |
| FX_R04.21 | Prognosen låter kropparna stå där de är nu | `thePredictedPathIsThePathTheShipThenTakes…` fallerar |
| FX_R08.09 | Inget glapp i avstånd (`AutoZoom.java` rad 27) | Två tester för 08.09 fallerar |
| FX_R08.09 | Inget glapp i dragning (rad 29) | **`client-core` grön** |
| FX_R08.10 | Skeppet har ingen minsta storlek (`SceneBuilder.java` rad 27) | **`client-core` grön** |
| FX_R08.10 | Ring först under 7 bildpunkter (rad 30) | **`client-core` grön** |
| FX_R08.10 | Ring under 40 bildpunkter | Bara ett test för FX_R14.07 fallerar (ordningen i ritlistan). **Testet för 08.10 går igenom** |
| FX_R16.02 | Pilarna är alltid lika långa (rad 237) | **`client-core` grön** |
| FX_R08.06 | Farten vidgar inte bilden (`AutoZoom.java` rad 89) | `theFasterTheShipGoesTheMoreIsShown` fallerar |
| FX_R08.18 | Bilden stannar inte vid banans kant | Två tester för 08.18 fallerar |
| FX_R08.18 | En bana mindre än bilden läggs inte i mitten | `aWorldSmallerThanTheViewIsShownInTheMiddle` fallerar |

(Den sjuttonde, ett första försök på FX_R16.02, kompilerade inte och räknas inte.)

## Granskade krav

| Krav | Åberopat bevis | Omdöme | Kommentar |
|---|---|---|---|
| FX_R02.15 | `ControlsAndPanelTest`, `LabSessionTest` | **visat** | Bromstangenten ger riktningen rakt mot farten och simuleringen vrider dit; prognosen visas och slås av. |
| FX_R04.14 | `SlingBonusTest` (fyra), `FormatsTest` | **delvis visat** | B2. |
| FX_R04.21 | `PredictionTest` (fyra) | **visat** | Prognosen är inom 10⁻⁶ e av banan skeppet sedan tar i tolv sekunder förbi en planet och en måne i rörelse. Väggar räknas inte; `omfang.md` säger det. |
| FX_R04.26 | `LandingTest` (ett) | **delvis visat** | B1. |
| FX_R04.27 | `LandingTest` (två) | **visat** | Tio minuter på en måne i bana: läget mot månen ändras inte med mer än 10⁻⁹ e, och ingen händelse rapporteras. Skada finns inte än. |
| FX_R08.03 | `AutoZoomTest` (två), `LabSessionTest` | **visat** | Exakta tal för hela kroppen i bild, uppåt och åt sidan, och för dragning över tröskeln. |
| FX_R08.05 | `AutoZoomTest` | **visat** | |
| FX_R08.06 | `AutoZoomTest` | **delvis visat** | B3. |
| FX_R08.08 | `AutoZoomTest` | **visat** | Aldrig förbi målet; inom en procent efter 0,5 s ut och 2 s in. |
| FX_R08.09 | `AutoZoomTest` (två) | **delvis visat** | B4. |
| FX_R08.10 | `LabSessionTest` | **delvis visat** | B4. |
| FX_R09.13 | `SandboxTest` (sex), `LabSessionTest` (tre), `FlightLabRenderTest` (två) | **visat** | Flyglabbet är sandlådan; se N5. |
| FX_R16.02 | `LabSessionTest` | **delvis visat** | B4. |
| FX_R08.18 (W1) | `CameraAndSceneTest` (tre) | **visat** | Mot kravets text. Om texten är det beställaren menade är obekräftat; se N2. |
| FX_R11.14 (W1) | `FormatsTest` (sex), `JsonCodecMigrationTest` (tre) | **visat** | Filen `levels/v1/minimal.json` är oförändrad sedan W1 och läses nu genom versionsbytet. |

## Hinder

### H1. `check` är röd, och tre fallande tester åberopas av klara krav

- **Vad:** Tre referensjämförelser i `FlightLabRenderTest` (rad 71–87) faller. De åberopar FX_R18.06 (klar, W0), och den tredje också FX_R16.11 (klar, W1). Matrisen visar dem som bevis; `kravCheck` läser källkod och ser inte att de är röda.
- **Kontrollerat:** `renderTest` i min klon: `lab.png` skiljer i 9 651 bildpunkter, `lab-wide.png` i 77 018, `lab-screen.png` i 34 783.
- **Varför:** Grindens punkt 1 är att hela sviten är grön. Den är det inte.
- **Vad som talar för byggaren:** Det är redovisat i varje commit-meddelande, och referensbilder får bara bytas efter `bildgranskare` (`CLAUDE.md` rad 52). Byggaren har alltså följt den regeln hellre än att byta bilderna själv.
- **Stängs när:** `bildgranskare` har godkänt, bilderna är bytta i en commit av typen `golden`, och `./gradlew check` är grön från en ren klon.

## Brister

### B1. FX_R04.26 är delvis visat: testet som åberopar kravet visar det inte

- **Vad:** Kravet säger att krock, studs och landning mot en kropp i rörelse räknas mot ytans egen hastighet. Det enda test som åberopar kravet är `LandingTest.aShipLandedOnAMoonInOrbitRidesAlongForTenMinutesWithoutMovingOnIt` (rad 112–147). Påståendet på rad 128, `speed() < 60` med texten "measured against the moon, not the world", håller i båda fallen: skeppet står stilla i världen, och månen rör sig längs ytan där skeppet tar i, inte mot den.
- **Kontrollerat:** Med studs och landning räknade mot världen går testet igenom. Felet fångas av ett test som åberopar andra krav.
- **Landning mot en yta som kommer emot skeppet prövas inte av något test.** `LevelRules` vägrar en startpunkt i en kropps bana, så fallet går inte att ställa upp med ett skepp i startpunkten; det får flygas dit.
- **Testets kommentar stämmer inte med vad som händer.** Rad 115–118 säger att friktionen bär med skeppet tills det ligger still. Mitt test i klonen visar att skeppet landar i första steget, med fart 1,5 e/s mot ytan, medan ytan glider förbi i 120 e/s. Landningsvillkoret (`World.java` rad 441–450) ser bara farten *mot* ytan; farten *längs* den räknas inte, och skeppet får kroppens hastighet i ett steg. Det följer FX_R02.11:s ord ("farten mot ytan"), men ett skepp som stryker längs en yta i hög fart med nosen utåt och motorn av stannar då tvärt. Om det är avsett hör till `flyglabb-domare` och beställaren.
- **Åtgärd:** Ett test där ytan kommer emot skeppet fortare än landningsgränsen (ska studsa, fast skeppet står stilla i världen), och ett där skeppet följer med kroppen och sätter ned långsamt mot den (ska landa, fast farten i världen är över gränsen). Rätta kommentaren.

### B2. FX_R04.14 är delvis visat: tre tal i kravet är inte låsta

- **"Högst 180°".** Utan taket är allt grönt. Ingen passage i testerna sveper mer än ett halvt varv.
- **"Två ytradier från ytan".** En närzon på fem radier går igenom; två radier fälls bara för att ett förhållande mellan två passager råkar ändras.
- **"Minst halva flykthastigheten".** En tiondel går igenom. Det enda testet för villkoret har ett skepp som börjar stilla inne i zonen.
- **Ett villkor som inte står i kravet.** Ett skepp som rör kroppen under passagen får ingen bonus (`World.java` rad 413, `docs/adr/0019`). Det är rimligt, men det är byggarens tillägg och står inte bland det som väntar på beställaren.
- **"Förval 0 på landbara kroppar".** Version 2 kräver fältet i varje kropp, så formatet har inget förval. Versionsbytet ger 0, och den medföljande banan har 0 på "hemma". Var förvalet ska bo (editorn i W5) bör sägas.
- **Åtgärd:** En passage som går mer än ett halvt varv runt (bonus som för 180°); ett skepp strax innanför och strax utanför tre radier; en infart strax under och strax över halva flykthastigheten. För upp villkoret om beröring till beställaren.

### B3. FX_R08.06 är delvis visat: med de medföljande värdena zoomar kameran aldrig ut av fart

- **Vad:** Kameran begär farten gånger `camera.speedSeconds` (0,5 s) och tar det största av det och vad väggar och kroppar begär (`AutoZoom.java` rad 86–89). Den öppna vyn är 480 e och den närmaste 240 e. Det mjuka fartaket är 450 e/s, och 450 gånger 0,5 är 225.
- **Kontrollerat:** Mitt test i klonen frågade `AutoZoom.wanted` med den medföljande banan och de medföljande värdena på fem platser. I öppen rymd är svaret 552,0 vid 0, 200, 450, 700 och 900 e/s; farten märks först över 960 e/s. Tätt vid en vägg märks den först över 480 e/s.
- **Testet säger det själv.** `theFasterTheShipGoesTheMoreIsShown` (rad 72–80) påstår att 300 e/s inte ändrar något och visar verkan vid 1 200 och 1 500 e/s, som skeppet inte kan hålla i fri rymd.
- **Varför:** Mekanismen är visad, men kravet är att kameran zoomar ut med ökande fart, och i spelet gör den inte det. Samma sak gäller "sträckan framåt i färdriktningen" i omfångets rad om FX_R08.02.
- **Åtgärd:** Välj värden där farten syns inom det skeppet kan flyga (till exempel så att 450 e/s ger mer än den öppna vyn), och lägg ett test mot de medföljande filerna. Annars pågår, med frågan till beställaren om kameran ska zooma ut med farten alls nu när fartaket finns.

### B4. Tre krav där ett led saknar påstående

- **FX_R08.09.**
  - Glappet i dragning (`LEAVE_WEAKER`, `AutoZoom.java` rad 29) prövas inte; bara glappet i avstånd.
  - Kravets eget test, skeppet still på en gräns, kan inte fallera: ett skepp som ligger exakt still ger samma svar varje bildruta med eller utan glapp. Det som fäller ett borttaget glapp är slutpåståendet i vickningsdelen.
  - `turns < 600` (rad 189) skiljer inte en kamera som pumpar från en som följer: båda ger omkring 120 vändningar.
  - Rad 206, `assertTrue(1125.0 / 900.0 >= 1.2)`, jämför två tal i testet med varandra.
- **FX_R08.10.** Varken 12 eller 6 är låst. Ringen prövas när skeppet är drygt 6 bildpunkter och när det är ungefär 50 (räknat ur zoomen, inte mätt). Skeppet är aldrig under 6 bildpunkter i testet, så minsta storleken prövas inte, fast testet heter "…AndIsNeverDrawnTiny".
- **FX_R16.02.** Kravet säger riktning *och fart*, riktning *och styrka*. Testet påstår bara åt vilket håll pilarna pekar (`LabSessionTest` rad 549–556).
- **Åtgärd:** En kropp som räknas genom sin dragning och slutar räknas först en femtedel under tröskeln; skeppet på 11 och 13 bildpunkter, och på 3; en pil dubbelt så lång vid dubbla farten, upp till taket.

### B5. `omfang.md` säger på två ställen mer än beställaren sade, och har inget om det som väntar på honom

- **Rad 9:** "stannar vid banans kant (beställarens besked efter W1)". Beställaren sade "en 'kant' där skeppet inte kan åka igenom". Att det är banans ytterkant är byggarens tolkning; `docs/adr/0015` och W1:s grindrapport säger det öppet, omfånget gör det inte. Se N2.
- **Rad 38:** "Beställaren har bett byggaren bygga vidare utan att vänta". Beställaren skrev "jättebra, perfekt, bygg klart allt, detta funkar bra!". Att det betyder *utan att vänta vid varje grind* är byggarens läsning, och W1:s grindrapport rad 184 kallar den så. Här står den som beställarens ord.
- **Rad 19:** "Klara (13)". Sex av de femton är delvis visade.
- **Rad 32:** FX_R04.28 nämner inte att kravet också gäller klämning mellan två kroppar. Det är varken byggt särskilt eller prövat.
- **Saknas:** en lista över det som väntar på beställaren efter W2. Den bör ha med: tolkningen av "kant" (N2), fartaket och förvalet om gas i fri rymd (FX_R04.15), villkoret om beröring i slungbonusen (B2), läsningen av "bygg klart allt", och om fart längs ytan ska hindra landning (B1).
- **Varför:** `docs/adr/0009` punkt 2: det som förs in täcker inte mer än svaret, och det obekräftade skrivs som obekräftat.

### B6. README beskriver läget före W1-grinden

README är inte ändrad sedan `eaad823`.

**Stämmer inte längre:**

| Rad | Påstående | Läget |
|---|---|---|
| 5 | "Våg W1 … väntar på beställarens provflygning. Ingen människa har ännu flugit skeppet." | W1:s grindrapport säger att grinden är passerad och att beställaren har flugit (fyra sparade flygningar, knappt två minuter). Planen rad 15 säger samma föråldrade sak. |
| 13, 14, 21 | Bevis: `./gradlew check` | `check` är röd (H1). |
| 19 | "de rör nio krav" | Labbets kravmätningar rör nu tio, och två av dem mäter byggarens förval för FX_R04.15 (N4). |
| 20 | "kamera" | Kameran är ombyggd två gånger sedan dess. |
| 23 | "ingen har sett fönstret eller flugit" | Beställaren har flugit W1. Ingen har sett W2. |
| 32–34 | Tangenterna | Saknar pil ned (vänd mot farten), H (flyghjälp), 1 och 2 (sandlådan). |

**Får påstås för W2, med testerna som bevis:** landning på kroppar och väggar, och tio minuter på en måne i bana; banprognos som stämmer med banan skeppet tar; den automatiska zoomens val vid väggar och nära kroppar, utan översläng och med glapp i avstånd; ring och riktningspil runt ett litet skepp; flyghjälpens linje och pilar i ritlistan; sandlådans två kommandon, inspelade och uppspelade; slungbonus en gång per passage; banformat version 2 och inläsning av version 1.

**Får inte påstås:**

- att W2 är klar eller att dess grind är passerad;
- att någon har sett den automatiska zoomen, flyghjälpen eller sandlådan, eller att kameran känns bra;
- att kameran zoomar ut med farten (B3);
- att fartaket uppfyller FX_R04.15; det är byggt enligt svar B och ett förval, och väntar på besked;
- att bildtesterna är gröna, förrän de är det.

## De fem som står som pågår

| Krav | Stämmer `omfang.md`? | Kommentar |
|---|---|---|
| FX_R02.11 | ja | Fem tester. 15° landar och 25° inte; gränsen själv är ett avstämningsvärde. Plattor och skada återstår. |
| FX_R04.15 | ja | Se nedan. |
| FX_R04.28 | ja, med ett tillägg | Två tester: nio föremål flyttas längs väggen utan att bli överkörda; ett instängt föremål rapporteras som krossat en gång och går aldrig in i väggen. Klämning mellan två kroppar saknas i raden (B5). |
| FX_R08.02 | ja, med en reservation | Skeppet och stora kroppar: visat. "Sträckan framåt" finns i koden men har ingen verkan med de medföljande värdena (B3). |
| FX_R16.03 | ja | Linjen börjar i skeppet, slutar där banan går in i en kropp, och slås av med hela flyghjälpen. Regeluppsättningar återstår. |

**FX_R04.15.** Omfångets rad beskriver det byggda rätt. Jag läste koden mot den (`World.java`, `addThrustUpToTheSoftCap` och `fallBackTowardTheSoftCap`):

- motorn höjer inte farten över takfart plus flykthastigheten där skeppet är, men får vrida och bromsa;
- i fri rymd faller fart över takfarten tillbaka med tidskonstanten, för skepp och fria föremål;
- inne i en kropps räckvidd tas ingenting;
- det hårda taket gäller alla.

Avvikelserna från kravets ord är tre, och raden nämner dem: inget motstånd inne i en räckvidd även över gränsen; gränsen farten faller mot är takfarten, inte takfart plus lokal flykthastighet (i fri rymd är de lika); motorns gräns står inte i kravet alls. Mot beställarens svar B håller det: fart från slunga och från gas nära en planet behålls tills skeppet lämnar räckvidden. Förvalet att motorn inte tar skeppet över 450 e/s i fri rymd är byggarens och är uttalat som det. De fem testerna visar det byggda med exakta tal (450 e/s efter tio sekunders gas; 300/e kvar efter en tidskonstant; samma bana med och utan tak så länge föremålet är i räckvidd). Frågan är inte ställd till beställaren än.

## Noteringar

### N1. Att arbeta med fallande referensjämförelser under vågen

Kört i klonen, commit för commit:

| Commit | `quick` | `renderTest` |
|---|---|---|
| `893cb6d` | grön | 1 fel: `lab-screen.png` |
| `d8da3c4` | grön | 3 fel: de tre referenserna |
| `f618bd0` | grön | samma 3 |
| `89b783d` | grön | samma 3 |
| `1974bc3` | grön | samma 3 |

- **Mot regel 2 håller det.** Regeln säger att kroken kör `quick`, och varje commit klarar `quick`. Felen är exakt de som commit-meddelandena anger, inga andra.
- **Mot repots egen ordning för push håller det inte.** `tools/hooks/pre-push` kör `check`, och planen rad 150 säger att bildtesterna körs vid varje push. Ingen av de fem commits hade gått att pusha. Det har inte märkts eftersom det inte finns någon fjärr.
- **Vad det kostar.** I fem commits har referensjämförelserna inte skyddat något: en oavsiktlig ändring i bilderna hade inte synts bland de väntade felen. Bildtesterna som påstår innehåll har gått hela tiden, och det är de som bär kraven.
- **Samma sak gjordes i W1** (`f778cec`, följd av `0aad8ff`), då med en commit emellan.
- **Min bedömning:** godtagbart inom en våg så länge det sägs i varje commit och stängs före grinden, men det bör inte bli vana över fem commits. Antingen granskas bilderna efter den commit som ändrar dem, eller så säger `CLAUDE.md` uttryckligen att referenserna får ligga efter inom en våg och att `check` då inte är grön.

### N2. FX_R08.01 struket och FX_R08.18 tillagt: gjort enligt reglerna, med en tolkning som är obekräftad

- **Reglerna är följda.** FX_R08.01 har sin text kvar och status struken; skillnaden i `krav.yaml` är bara statusraden. FX_R08.18 är ett nytt ID, infört i `krav.yaml`, med ursprung Önskemål. Frågan och beställarens svar står ordagrant i W1:s grindrapport, och svaret i `docs/adr/0015`.
- **Vad svaret täcker:** skeppet alltid i mitten; bilden stannar vid en kant skeppet inte kan passera och skeppet går ut mot den; mitten igen åt andra hållet.
- **Vad byggaren lagt till:**
  - att "kant" är banans *ytterkant*. Beställaren sade "en 'kant' där skeppet inte kan åka igenom", vilket lika gärna kan vara en vägg inne i banan. I flyglabbet är skillnaden 60 e, eftersom ramen ligger längs ytterkanten. I en grottbana är den hela beteendet. `0015` och grindrapporten säger att det är en tolkning; kravtexten, commit-meddelandet (`f778cec`) och `omfang.md` rad 9 säger det inte.
  - att det gäller varje axel för sig, och att en bana som är mindre än bilden visas i mitten. Det står i `0015`, inte i kravet, men ett test som åberopar kravet prövar det.
- **Kravet står som klart mot sin text.** Testerna visar texten. Om texten är rätt avgörs av fråga 6 i W1:s protokoll, som är obesvarad. "Detta funkar bra!" skrevs efter att kameran byggts om och efter flygningarna samma kväll, men nämner inte kameran.
- **Specifikationen** har ingen ändringsrad om strykningen (version 0,2, senaste ändringslista "under W0").

### N3. Underskrifter, beskedet och reglerna

- **Inget krav är klart genom en underskrift utom W0:s sex.** FX_R01.01, 01.02, 01.06 och 16.07 har fått `manuell:` till W1:s grindrapport men står som pågår, liksom FX_R19.03.
- **"Bygg klart allt" har inte gjort något krav klart.** W1:s grindrapport läser det som svaret "fortsätt" på fråga 1 och lämnar fråga 2–13 och 15 b–d som obesvarade.
- **Reglerna är orörda.** `CLAUDE.md`, `kravtool`, `tools/hooks`, `build-logic`, `.claude` och rotens `build.gradle.kts` har ingen skillnad mot `eaad823`.
- **Taggen `wave-1`** är en lätt tagg utan upphovsman; repot visar inte vem som satte den. `wave-0` finns inte.
- **Att bygga vidare utan grind** ändrar ingen regeltext, men i praktiken punkt 4 i grinden. Det vilar på byggarens läsning av fyra ord (B5). En fråga till beställaren avgör det: "Menade du att jag ska bygga alla vågor utan att stanna och vänta på dig vid varje grind?"

### N4. Labbet kallar byggarens förval för krav

Två av labbets 30 kravmätningar är "Gasen i botten i tio sekunder i fri rymd: 450 e/s (FX_R04.15)" och "300 e/s över taket … efter en tidskonstant". Den första mäter ett förval som beställaren inte har fått frågan om. Rapporten säger "FX_R04.15 som det är byggt i W2", men summeringen "30 av 30 krav uppfyllda" gör ingen skillnad. De bör vara riktvärden tills beskedet finns.

### N5. FX_R09.13: flyglabbet är sandlådan

`docs/adr/0018` säger att flyglabbet är sandlådan och att den blir ett läge att välja när menyerna kommer i W3. Kravets led är visade: fri flygning utan mål, ett föremål framför nosen, en explosion som knuffar allt inom räckvidd och syns som en front, medan spelet pågår, inspelat och uppspelat. Två saker att bära med sig: kravet måste prövas igen när lägen och menyer finns, och tabellen i kapitel 9 säger 1–4 spelare.

### N6. Märkning som lovar mer än testet visar

- `LandingTest.aShipLandedOnAMoonInOrbit…` åberopar FX_R04.26 (B1).
- `LabSessionTest.aShipTooSmallToReadGetsARing…AndIsNeverDrawnTiny` (B4).
- `LabSessionTest.theFlightAidShows…ArrowsForSpeedAndGravity…` (B4).
- `AutoZoomTest.theFasterTheShipGoesTheMoreIsShown` (B3).
- `FlightLabRenderTest.anExplosionInTheSandboxBendsTheImageAlongItsFront` räknar bildpunkter som ändrats mellan två bilder en tredjedels sekund isär. Det visar att bilden ändrats, inte att den böjts längs fronten; kommentaren säger det själv.
- De tre referensjämförelserna åberopar klara krav och är röda (H1).

Inget nytt test åberopar ett krav det inte rör.

### N7. Det som stämde

- **Talen.** 18 krav i W2: 13 klara, 5 pågår, alla 18 med test. W1: 56 krav, 33 klara, 1 struket. 55 klara sammanlagt, 71 åberopade.
- **Testerna i `sim` är skarpa** där de är skarpa: landat i tio minuter inom 10⁻⁹ e; prognosen inom 10⁻⁶ e; explosionens knuff 150,0 e/s på halva räckvidden; fartaket 450,0 e/s.
- **Sju av de planterade ändringarna fälldes av rätt test**, däribland båda för FX_R08.18 och den för FX_R04.21.
- **`omfang.md` är ärlig om det som inte är gjort**: ingen har sett W2 i rörelse, programmet är inte startat efter W1, prognosen räknar inte med väggar eller bonus.
- **FX_R11.14** är visat med en verklig äldre fil, och ett okänt fält i en gammal fil avvisas fortfarande.

### N8. Inte prövat någonstans

Fönstret efter W1. Windows och Linux. Planens mänskliga kontroll för W2: om kameran känns bra nära planeten och i trånga gångar, och om en slunga känns som en vinst.

## Vad som krävs för att grinden ska kunna passeras

1. **H1 stängt:** referensbilderna godkända och bytta, `./gradlew check` grön från ren klon.
2. **B1–B4 rättade**, eller de sex kraven satta till pågår: FX_R04.14, 04.26, 08.06, 08.09, 08.10, 16.02.
3. **B5 och B6 rättade** i `omfang.md` och README.
4. **En grindrapport för W2**, med det som väntar på beställaren uppställt som frågor (`docs/adr/0009`): tolkningen av "kant", fartaket och förvalet, villkoret om beröring, landning med fart längs ytan, de två frågorna i planens mänskliga kontroll, och om han menade att vågorna byggs utan att vänta på honom.

När 1–3 är gjorda finns inget hinder från min sida mot att grinden går vidare till beställarens frågor.
