# W9: kravrevision, runda 5: visningen som märken, en list och en målruta

Granskat 2026-12-20, commit `1788ee55` ("feat(client): the display as marks, a strip and one goal box"), mot `docs/adr/0130`. Runda 4 är `docs/waves/W9/krav-runda-4.md`. Krav-ID, statusar och filnamn står som i repot.

Medan jag granskade kom `96dc32dd` på `main` ("fix(client): the goal box's headlines as written, the header steady"). Den har jag bara läst, inte kört. Var den ändrar ett fynd står det vid fyndet.

## Vad jag gjorde

- **En egen arbetskopia.** `wt-hud3` i scratchpad användes av någon annan samtidigt. Min första körning där gav 457 fel av typen `NoClassDefFoundError`, eftersom byggkatalogen skrevs om under körningen. Den körningen räknar jag inte. Jag gjorde en egen fristående arbetskopia på `1788ee55` (`scratchpad/wt-krav5`). Där planterade jag fel ett i taget, eller i en grupp där det står så, och återställde med `git checkout -- .`. `git status` var tom efter varje återställning. I `fysix2` ändrade jag ingenting utom den här rapporten.
- **Körningar utan planterade fel, på `1788ee55`:**
  - `:client-core:test`: 130 klasser, 780 tester, 0 fel.
  - `kravCheck`: `414 requirements, 273 done, 369 cited by tests`.
  - `kravGenerate` lämnade `docs/krav/matris.md` oförändrad.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'`: 48 tester, **29 fel** (H1, N4).
- **Läst:** hela diffen för `1788ee55`, alltså `HudLookTest`, `GameViewTest`, `SharedFramingTest`, `TextWalkTest` och `HudLooks`. Dessutom `GameView.display`, `Told`, `missionLines`, `goalLines`, `teamLines` och `underDisplays`, `HudLook.box`, `ground`, `chip` och `goalMark`, ADR `0130` och raderna för de sex kraven i `krav.yaml` och matrisen. `grindrapport.md` och `spelprov.md` har jag läst så som de stod vid `1788ee55` och i `96dc32dd`.
- **Inte kört:** `check` i sin helhet, `soak`, `perf`, `smoke`, `frameTime` och `packageCheck`.

### Planterade fel

Alla i `client-core/src/main/java/net/force2dev/fysix2/clientcore/internal/GameView.java` om inget annat sägs.

| # | Fel | Körde | Resultat |
|---|---|---|---|
| F1 | Duellens liv till målrutans tavla alltid 3 (`told.lives = 3`, rad 1488). Raden "Liv n" oförändrad | Hela `:client-core:test`, i grupp med F2b, F3 och F4 | **Fångades inte** (780 tester, 0 fel). Se B1. |
| F2a | Ett uppdrags mål läggs aldrig i målrutan (`box.addAll(items)` borttaget) | Hela `:client-core:test`, i grupp med F1 och F3 | Fångades bara av `TextWalkTest` (`:210`): "no goal box for: ⟦sv:hud.missionLives⟧ 3". Rutan blev tom och ritades inte. |
| F2b | Varje måls märke i rutan är `OPEN`, vad målet än står i | som F1 | **Fångades inte.** |
| F3 | Lagens poäng läggs inte i målrutan (`told.head` borttaget i `teamLines`) | som F1 | **Fångades inte.** |
| F4 | Varje måls text i rutan är "?" (`String whole = "?"`) | som F1 | **Fångades inte.** |
| F5 | Massan i mätarna alltid `10.0` (rad 1600) | `--tests '*GameViewTest'` | Fångades: `GameViewTest` fallerade. |
| F6 | Accelerationen alltid `100.0` (rad 1601) | `--tests '*GameViewTest'` | Fångades: `theDrawnDisplayReads…`, "the acceleration: [FART 210, SPELARE 1, 95, … 13.4, 100, …]". |
| F7 | Visningens grunder tonas inte ned över lagspelens föremål (`under.addAll(SharedFrame.objects(…))` borttaget) | Hela `:client-core:test` | Fångades: `SharedFramingTest.whatTheSharedCamera…`, "Månkarusellen collect at 8 s in 1280 by 720: CRYSTAL kristall-8 at 579, 689 is under the interface", och likadant i 1024 × 640. |
| F8 | `HudLookTest`: undantaget för fallet `full` borttaget (`full = false`, `HudLookTest.java:395`) | `--tests '*HudLookTest*'` | Fallerade just i det fallet: "over each other, 1024 x 640 at 2.0 with 4: [28.0, 28.0, 435.2, 251.04][367.2, 230.72, 656.8, 314.56]". |

Pixelräkning: med ett eget litet Java-program räknade jag vita bildpunkter (r, g och b över 180) i samma rutor som `GameRenderTest.java:94`, `:96` och `:118` räknar. Siffrorna står under H1.

## Kraven

| ID | Status | Omdöme | Grund |
|---|---|---|---|
| FX_R16.01 | klar | **delvis visat** | Skrov, sköld, energi, bränsle, fart och vapen läses ur den ritade visningen från en riktig duell (`GameViewTest.theDrawnDisplayReads…`, F5 och F6 fångas). Duellens mål "SISTA SKEPP KVAR" räknas en gång i rutan. **Liven som ritas som små skepp, och lagens poäng i målrutan, knyts inte till spelet av något test** (F1 och F3). Det enda renderade beviset fallerar (H1). |
| FX_R03.05 | klar | visat, med en öppen bedömning | Talen läses från skeppet (F5 och F6 fångas). `HudLookTest:200` visar att båda står i lastens bricka, var och en efter ett märke. Om ett tal efter ett märke, utan ord, gör att "spelaren ser varför skeppet känns tyngre" kan inget test avgöra. Se N1. |
| FX_R10.08 | klar | **delvis visat** | "Visas på skärmen": före `1788ee55` krävde `TextWalkTest` att varje rad i ett uppdrag ritades som den var. Nu krävs bara att den *inte* ritas så och att rubriken "MÅL" finns. Målens text och märken i rutan prövas bara med påhittade värden (`HudLookTest:268`). Ett uppdrag med fel text (F4) eller fel märke (F2b) i rutan går igenom alla 780 tester. Markeringen i världen och på radarn visas av de tidigare testerna, som är oförändrade. |
| FX_R16.16 | pågår | – | Fyra nya märkningar visar var sin del: en stil, smal panel och list, liv och mål, ingen överlappning. `manuell:` väntar på beställaren. |
| FX_R16.10 | pågår | – | `HudLookTest:268` visar att målens tillstånd skiljs åt genom form och inte bara färg. Det läser jag som en del av "färgval som fungerar vid nedsatt färgseende". Samma princip i `aDialUnderAQuarterRunsRed…NotOnlyItsColour` är bara märkt FX_R16.16. Ingen status hänger på det. |
| FX_R06.11 | klar | visat | Testet `HudLookTest:389` är oförändrat utom hjälpmetoden `gauges()`. `GameViewTest.aShieldInDirectionsIsShownInFourParts…` läser fortfarande bågarna i den ritade visningen och går igenom. |
| FX_R08.12 | klar | visat av de snabba testerna | `SharedFramingTest` med det godkända undantaget, se nedan. Dess renderade test `aSplitDuel…` och `aSharedDuel…` fallerar (H1). |

### De nya och ändrade märkningarna

| Test (fil:rad för `@Krav`) | Märkt | Omdöme |
|---|---|---|
| `HudLookTest:124` `aShipInPlayIsReadOffTwoDialsAndAStripOfMarksNotWords` | FX_R16.16 | Del visad. |
| `HudLookTest:172` `thePanelIsNarrowAndItsStripStandsUnderItInChipsInThePane` | FX_R16.16 | Del visad (avstånd, placering). |
| `HudLookTest:200` `theMassAndTheAccelerationStandInTheStripAfterTheirMarks` | FX_R03.05 | Del visad, med påhittade värden. |
| `HudLookTest:230` `theLivesAreShipsAfterTheNameAndTheGoalStandsOnceInABoxAtTheTop` | FX_R16.16, FX_R16.01 | Del visad (liv och mål visas), med påhittade värden. |
| `HudLookTest:268` `aMissionsGoalsStandInTheBoxWithAMarkEachToldByItsShape` | FX_R10.08, FX_R16.10 | Del visad av båda, med påhittade värden. |
| `HudLookTest:343` `noPartOfADisplayLiesOverAnotherAndAllStandInThePane` | FX_R16.16 | Del visad. Ett fall undantaget, se nedan. |
| `HudLookTest:379`, `:409`, `:419` | FX_R16.16 | Oförändrade i sak. |
| `GameViewTest:535` `theDrawnDisplayReads…` | FX_R16.01, FX_R03.05 | Del visad av båda. F5 och F6 fångas fortfarande. Kommentarerna på `:610` och `:617` säger mer än testet påstår (N2). |

**Märkt i förväg?** Nej. Varje märkning visar en del av kravets text i kraft. Inget krav har ändrat text eller status (`krav.yaml` är oförändrad över commiten).

## De ändrade testreglerna

### `SharedFramingTest.covered` (`SharedFramingTest.java:329–370`)

- **Vad som undantas:** en grund (`DrawList.Panel`) räknas inte som täckande när två villkor båda gäller:
  - den ligger inom målrutans ram (±1 px);
  - dess styrka är under hälften av den starkaste grundens i rutan (`:358`).
- **Ramen känns igen** som en sluten linje med fler än 8 punkter i `Palette.SOLID`. Jag läste `HudLook`:
  - Paneler och brickor ramas in i spelarens färg (`HudLook.java:774`, `:1037`), och de färgerna är MINT, YELLOW, ROSE och INDIGO (`PlayerLook.COLOURS`).
  - Mätarnas bågar är öppna linjer (`Strokes.java:95`).
  - Ett klart måls ruta är sluten och i SOLID men har 4 punkter.
  - Målrutans ram (`HudLook.java:1110`) är alltså den enda som passar. Skulle något annat passa blir testet strängare, inte svagare, för då hamnar ingen av målrutans grunder inom den ramen.
- **Panelerna, brickorna och den nedtonade radarn räknas som förut.** En panel eller bricka som tonats ned räknas fortfarande som täckande.
- **Beställarens svar** (citerat i `0130`, rad 22): "Testet som i dag bara godtar radarn när den tonas ned ändras till att även godta en nedtonad målruta." Undantaget är precis det och inget mer.
- **Undantaget behövs och är visat.** Med F7 fallerar testet på Månkarusellen, kristall-8 efter 8 s. Fallet som frågan beskrev finns alltså i testet, och målrutan tonas verkligen ned där.

### `TextWalkTest`

- **`HEADLINE_KEYS`** (`:81`). Raden ska ritas i versaler, efter `96dc32dd` som den står. Före `1788ee55` skulle den ritas som den stod. Det är lika starkt som förut. Men `hud.teamScore`, `hud.timeToPoints` och `hud.timeLeft` står i `NOT_REACHED`, eftersom genomgången inte spelar något lagspel. För de tre körs regeln aldrig.
- **`TOLD_KEYS`** (`:95`, prövas på `:205–212`). **Här är regeln försvagad.** Före `1788ee55` skulle varje sådan rad ritas som den stod. Nu krävs bara att den *inte* ritas så och att rubriken "MÅL" finns bland spelrutans ritade texter.
  - Inget i regeln kräver att liven eller målen kommer fram på skärmen i någon form. Den fångade bara en tom ruta (F2a), inte fel liv, fel mål eller fel märke (F1, F2b, F4).
  - Beställaren valde utformningen ("Ikonerna med den smalare panelen och listen under"), och därför kan raderna inte ritas som de står. Men beställaren tillfrågades inte om den här testregeln, och ersättningen är svagare än den behöver vara. Se B1.
- **`hud.kitSeconds` i `NOT_REACHED`** (`:1254`). Det är nödvändigt: `NOT_REACHED` jämförs med likhet (`:1419`), och nyckeln är ny. Skälet stämmer: genomgången flyger jaktskeppet med efterbrännare, och `hud.jumpCharging` står redan där av samma skäl. Men kommentaren nämner inget test som visar hoppets sekunder i brickan, och jag hittade inget (N5).

### `HudLookTest.noPartOfADisplayLiesOverAnotherAndAllStandInThePane` (`:343–412`)

- **Vad som undantas:** bara paren där det andra elementet är det sista (målrutan), och bara när `pane[0] == 1024 && corners.length == 4 && size == 2.0` (`:395`, `:405`).
- **Vad som fortfarande prövas:** att målrutan står i rutan, och att varje panel och bricka går fri från de andra.
- **F8 visar att undantaget behövs just där:** målrutan [367, 231, 657, 315] ligger över panelen [28, 28, 435, 251].
- Det är ett nytt test, inte en försvagad regel. Gränsen står i `0130` (rad 115 och 127). Beställaren har inte godkänt den (N3).

## ADR 0130

- **Citaten.** Rad 15–17 och 19–25 stämmer ord för ord med de kopior av chatten jag fick som bakgrund: frågan om skisserna, svaret "Ikonerna med den smalare panelen och listen under", frågan om målrutan och det valda alternativet "Tonas ned som radarn (Recommended)". **Själva chatten kan jag inte kontrollera.** Alternativens förklarande texter (rad 22–23) fick jag inga kopior av, och de har jag inte kunnat jämföra. Citatet på rad 7 och "Överst i mitten" på rad 11 står också i `docs/waves/W9/utseende-3/README.md`. Inte heller de kan jag kontrollera mot chatten.
- **Förs mer in än svaret täcker?** Nej. Undantaget i testet gäller bara den nedtonade målrutan. Rad 27 skriver ut vad som inte är besvarat: FX_R03.05 som tal efter märken, och att beställaren inte har sett visningen i spel. Inget i ADR:en påstår att utseendet är godkänt.
- **Kontrollerade påståenden:**
  - Inget `api`-paket ändras (rad 3): diffen har inga filer under `api`.
  - `hud.gauge.mass` och `hud.gauge.acceleration` är borta och sex nya nycklar finns (rad 56): diffen av `sv.json`.
  - Månkarusellens kristall under den nedtonade rutan (rad 99): F7.
  - Gränsen i testet gäller precis ett fall (rad 115): F8.
  - Uppräkningen av `HudLookTest` (rad 103–114) stämmer.
- **Påståenden utan bevis:**
  - Rad 116: `GameViewTest` "reads … the mass, the acceleration and "KANON" in the strip". Testet läser dem bland alla texter till vänster om x 600, inte i listen (N2).
  - Tabellen på rad 46–52 säger att lagens poäng och tiden står i målrutan, och rad 75 att rader som flera visningar delar står en gång. Det visas för duellen men inte för lagspelen (F3, B1).
  - Rad 54 (en förstörd spelares visning behåller sin tavla) har jag inte kontrollerat.
- **Rad 27** hänvisade till `grindrapport.md` för FX_R03.05. Vid `1788ee55` fanns ingen sådan fråga där. `96dc32dd` lägger till den (rad 140). Se N1.

## Matrisen

`kravGenerate` lämnade `matris.md` oförändrad, och `kravCheck` går igenom. De rader som ändrades i `1788ee55` är FX_R16.01, FX_R03.05, FX_R10.08, FX_R16.10 och FX_R16.16. Var och en stämmer med märkningarna ovan. FX_R06.11:s rad är oförändrad, eftersom testet behöll sitt namn. Ingen status ändrades.

## Fynd

Ett Hinder, en Brist, fem Noteringar.

### H1 (Hinder): duellens två renderade test fallerar igen på tröskeln för spelarens tal

- **Vad.** `GameRenderTest.aSplitDuelHasAPaneForEachPlayerWithADividerAndTheirDisplays` (FX_R08.12, FX_R16.01) och `aSharedDuelShowsBothPlayersInTheirColoursInOnePane` (FX_R08.12, FX_R14.19) fallerar vid `1788ee55` med "player 1's numbers" (`client-gdx/src/test/java/net/force2dev/fysix2/client/gdx/GameRenderTest.java:94` och `:118`). Tröskeln är 1000 vita bildpunkter i (0,30)–(300,170) och (640,30)–(940,170).
  - Min rendering vid `1788ee55`: split P1 **440**, P2 **580**; gemensam P1 **437**.
  - Referenserna från före `0130`: 1127, 1269 och 1129, samma som i runda 4:s tillägg.
  - Den smala panelen, med talen i listen och utan kolumnen av ord, har färre vita bildpunkter.
- **Varför det spelar roll.**
  - Det är samma fel som runda 4:s H1. Testen stannar före `assertMatchesReference`, så **en `golden`-commit med nya referenser räcker inte för att göra dem gröna**.
  - De är FX_R16.01:s enda renderade bevis och två av FX_R08.12:s.
  - `check` fallerar.
  - `96dc32dd` rör inte `GameRenderTest.java` (läst, inte kört).
- **Åtgärd (förslag).** Sätt tröskeln och rutan efter den nya panelen, mätt i den referens som `bildgranskare` godkänner, och se `:client-gdx:renderTest` gå igenom.

### B1 (Brist): de ritade liven och målrutan knyts inte till spelet av något test (FX_R16.01, FX_R10.08)

- **Vad.**
  - Sedan `0130` ritas liven som små skepp från `Board.lives` och målen i målrutan från `Board.goal` (`GameView.Told`, `GameView.java:1517–1538`), inte som raderna.
  - Testerna av liv och mål läser `HudBlock.lines()`: `theDisplayShowsTheFuelBurntAndTheLivesLost` gör det, och `MissionGameTest` och `GoalKindsTest` läser `hud()`/`lines()` men aldrig `display()` (grep).
  - `TextWalkTest:205–212` kräver nu bara att raden inte ritas som den står och att "MÅL" finns.
  - `HudLookTest` matar in en påhittad tavla.
  - Därför gick F1 (fel antal liv), F2b (fel märke), F3 (lagens poäng saknas i rutan) och F4 (fel måltext) igenom alla 780 tester i `client-core`.
  - Kommentaren på `GameViewTest.java:617` säger "the lives as ships after each name", men testet räknar inga skepp.
- **Varför det spelar roll.**
  - FX_R16.01 ("liv eller poäng och aktuellt mål") och FX_R10.08 ("aktuella mål ska visas på skärmen") är `klar`. Det spelaren läser är nu inte prövat, så de är delvis visade.
  - Det är samma mönster som runda 4:s B1 för mätarna. Den gången stängdes det med `theDrawnDisplayReads…`, men det testet täcker bara mätarna och duellens mål.
  - Försvagningen av `TextWalkTest` täcks inte av beställarens svar. Beställaren tillfrågades bara om `SharedFramingTest`.
- **Åtgärd (förslag).** Lägg till test i `client-core` som läser `pane.display()` i en riktig match och kontrollerar:
  - i en duell efter ett förlorat liv: antalet små skepp är skeppets liv;
  - i ett uppdrag med ett mål klart och ett kvar: varje visat måls text står i rutan, med ett märke som följer målets tillstånd;
  - i en lagmatch: lagens poäng och tiden står en gång i rutan.

  Märk testen FX_R16.01 respektive FX_R10.08, och se dem fallera med F1–F4.

### N1 (Notering): FX_R03.05 och frågan till beställaren

- **Vad.**
  - Massa och acceleration står nu som "13.4" och "163" efter en vikt och en pil, utan ord.
  - Testerna visar att talen är skeppets och att de står efter sina märken. Det är det kravet räknar upp, och därför kan statusen `klar` stå kvar på testerna.
  - Ledet "så att spelaren ser varför skeppet känns tyngre" hänger nu på att märkena förstås. Det kan inget test avgöra (CLAUDE.md regel 3).
  - `0130:27` lämnar det, med rätta, till beställaren och skriver att det inte är besvarat. Men vid `1788ee55` fanns frågan inte i `grindrapport.md`.
  - `96dc32dd` lägger till den (`grindrapport.md:140`): "FX_R03.05 stays `klar` on its tests; a no here reopens it", med `spelprov.md` del 6 B steg 3 (R20).
- **Varför det spelar roll.** Kravet har ingen `manuell:`. Utan frågan hade bedömningen aldrig kommit till beställaren.
- **Läge.** Stängd vid `96dc32dd` (läst).

### N2 (Notering): `GameViewTest` och `0130` säger "i listen", testet läser bara att talen finns

`GameViewTest.java:610` ("In the strip, after their marks") och `0130:116` ("in the strip"). Testet söker talen bland alla texter till vänster om x 600 (`:607–613`). F5 och F6 fångas ändå, så kopplingen till skeppet håller. **Åtgärd:** skriv "among the drawn texts", eller pröva att talen ligger i lastens bricka.

### N3 (Notering): gränsen vid 1024 × 640, 200 % text och fyra spelare

Målrutan [367, 231, 657, 315] ligger över en nedre panel [28, 28, 435, 251] (F8). Av rektanglarna att döma täcker den panelens övre högra hörn, där huvudet med farten står. Det är antaget; bilden har jag inte sett. FX_R16.18 (`pågår`) kräver att texterna får plats från 1024 × 640. Gränsen står i `0130` och i `spelprov.md` (vid `96dc32dd`), men som en upplysning och inte som en fråga till beställaren. **Åtgärd:** fråga under FX_R16.18 i `grindrapport.md` om gränsen kan godtas.

### N4 (Notering): 27 referenser till matcher väntar på sin `golden`-commit

Vid `1788ee55` skiljer sig 27 av `GameRenderTest`:s bilder från sina referenser, alla bilder av en match och `editor-testplay.png`: från 26 129 till 310 476 av 921 600 bildpunkter. Det är vad `0130:125` förutser. `check` fallerar tills de är installerade. Rättas H1 inte först, går de två duellerna inte heller då igenom.

### N5 (Notering): hoppets sekunder i brickan visas inte av något test

`hud.kitSeconds` står i `NOT_REACHED` (`TextWalkTest.java:1254`), och det är rätt. Men kommentaren nämner inget annat test, och jag hittade inget som läser hoppets sekunder i brickan. FX_R06.04.11 gäller själva hoppet, så ingen status hänger på det.

## Vad jag inte kontrollerade

- `check` i sin helhet, `soak`, `perf`, `smoke`, `frameTime` och `packageCheck`. `renderTest` körde jag bara för `GameRenderTest`.
- Om någon bild är rätt, eller om märkena går att läsa. Det är bildgranskarens och beställarens.
- `96dc32dd` utöver det som nämns vid N1, H1 och N2. Den är läst, inte körd.
- Att citaten i `0130` är beställarens ord.
- Rad 54 i `0130`, att en förstörd spelares visning behåller sin tavla.

## Omdöme

**Inte redo för grinden från kravens sida: ett Hinder och en Brist.**

- **H1.** Duellens två renderade test fallerar vid `1788ee55` på en tröskel som den nya panelen inte når, och de stannar före jämförelsen med referensen.
- **B1.** FX_R16.01 och FX_R10.08 är `klar`, men inget test knyter de ritade liven, målen och deras märken eller lagens poäng i målrutan till spelet. `TextWalkTest`:s regel för de raderna försvagades utan beställarens besked.

Undantaget i `SharedFramingTest` är precis det beställaren godkände, och det behövs i testet. Undantaget i `HudLookTest` gäller ett enda namngivet fall. Inget märks i förväg, och matrisen stämmer.

Detta är ingen underskrift; grinden väntar fortfarande på beställaren.

## Tillägg, 2026-12-20: efter `0f10b170` och `0ecb03cd`

Medan rapporten skrevs kom två commits till på `main`: `0f10b170` (bildgranskningens runda 8) och `0ecb03cd` (golden, 29 bilder). `0ecb03cd` tog också med ett tidigt utkast av den här rapporten. Den slutliga texten ligger ostadgad i arbetskatalogen. Jag har inte committat något.

- **H1 står kvar vid `0ecb03cd`.** Jag räknade de nya referenserna med samma program som ovan: split P1 **525**, P2 **667**; gemensam P1 **437**. `GameRenderTest.java:94` och `:118` kräver fortfarande mer än 1000. Om renderingen stämmer med referensen fallerar alltså båda testen ändå. Det är räknat på referenserna; `renderTest` har jag inte kört vid `0ecb03cd`.
- **N4** bör vara stängd av `0ecb03cd`, eftersom de 29 referenserna är installerade. Det har jag läst, inte kört.
- **B1** berörs inte av någon av de två commitarna. Ingen av dem ändrar `GameView`, `TextWalkTest` eller `GameViewTest`.

## Omkontroll, 2026-12-21: efter `00efd536`

En egen arbetskopia på `00efd536`. `:client-core:test` utan fel: 782 tester, 0 fel. `kravCheck`: 414/273/369. Fel planterade i `GameView` i fem grupper, varje grupp genom hela `:client-core:test` och återställd efteråt.

| Fel | Resultat |
|---|---|
| F1 duellens liv alltid 3 | Fångas: `GameViewTest.theDisplayShowsTheFuelBurntAndTheLivesLost`, "a ship fewer drawn ==> expected: <2> but was: <3>" |
| F2b varje märke öppet | Fångas: `MissionGameTest.theGoalsAreShown…`, `GoalKindsTest` |
| F3 lagens poäng borta ur rutan | Fångas: `TeamGameTest` |
| F4 måltexten "?" | Fångas: `MissionGameTest`, `GoalKindsTest` |
| F9 poängen i rutan alltid 0–0 | Fångas: `TeamGameTest`, "Röda 0 - Blå 1 in [Röda 0 - Blå 0, 58 s kvar, först till 3]" |
| F14 vågens rad i rutan fel | Fångas: `TextWalkTest`, "a headline of the goal box not drawn" |
| F10 lagspelets tid i rutan alltid 120 | **Fångas inte** |
| F11 uppdragets tid i rutan alltid 90 | **Fångas inte** |
| F12 uppdragets text saknas i rutan | **Fångas inte** |
| F13 vågornas liv alltid 3 | **Fångas inte** |

- **H1: stängd på läsning och räkning; `renderTest` inte körd av mig.** Referenserna har 236, 358 och 237 i mätarna (tröskel 160) och 279, 311 och 279 i listen (tröskel 180). Trösklarna ligger på 65–68 % av referensen, mot 89 % förut. Ett enda saknat tal fångas troligen bara av jämförelsen med referensen (antaget). ADR 0130:127, "told from its absence on its own", gäller en hel del som saknas (Notering).
- **B1: stängd för FX_R16.01 och FX_R10.08.** Märket FX_R16.01 på `TeamGameTest` är förtjänat (F9). `DrawnDisplay` läser märkena på färgen; formen visas av `HudLookTest`. Tiden i rutan prövas bara med reguljära uttryck (F10, F11). Uppdragets liv prövas bara vid 3, och vågornas inte alls (F13). Notering.
- **B2 (Brist, ny): FX_R10.07.** Uppdragets text i målrutan knyts inte till spelet. `MissionGameTest.theMissionsTextsAreTypedOutOnTheDisplayWithASound` (`MissionGameTest.java:211–244`) läser raden via `missionLine` (`:149–150`), och F12 går igenom alla 782 tester. Felet fanns redan vid `1788ee55`; jag planterade det inte i runda 5. Åtgärd: läs STORY-raden med `DrawnDisplay.box`, halvvägs och hel.
- **N2: stängd** (`GameViewTest` läser talen under mätarna; ADR 0130:116 följer). F5 och F6 är inte körda om.
- **N3: stängd** (`grindrapport.md:145` är en fråga till beställaren).

Omdöme: H1, B1, N2 och N3 stängda; B2 öppen. Detta är ingen underskrift.

*Byggarens not, inte revisorns: `./gradlew check --rerun-tasks` i en ren arbetskopia på `00efd536` gick igenom med 2 087 tester och 0 fel, `GameRenderTest` bland dem. B2 och noteringarna om tiden och liven (F10, F11, F13) rättas i releasens ström B (`docs/release/1.0/`).*
