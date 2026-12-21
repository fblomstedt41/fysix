# Kravrevision W1

Granskad commit: `2845ef6`, 2026-11-28. Granskare: agenten `kravrevisor`.

**Omdöme: grinden får inte passeras i nuvarande läge.** 1 Hinder, 8 Brister, 9 Noteringar.

Av de 33 krav som står som klara är 23 visade (ett av dem med en avvikelse från kravtexten), 10 delvis visade och inget helt utan bevis. Hindret är inte ett bevisfel utan ett fel i programmet som bevisen inte fångade: reglagepanelen fäller flyglabbet på sin första rad, och det är just panelen beställaren ska använda vid provflygningen (H1).

Inget krav i W1 står som klart genom en underskrift, och ingen verifieringsregel har försvagats sedan W0 (N1).

## Vad jag gjorde

Kört av mig i repot:

- `./gradlew quick`: grön. `kravCheck: 408 requirements, 42 done, 52 cited by tests`.
- `./gradlew quick --rerun-tasks`: grön på 22 s. 159 tester, 0 överhoppade, 0 fel: `ArchitectureTest` 20, `KravToolTest` 13, `LabTest` 12, `ShipControlTest` 10, `FormatsTest` 10, `CameraAndSceneTest` 9, `CollisionTest` 8, `LevelRulesTest` 8, `ControlsAndPanelTest` 8, `GravityTest` 7, `ParticlesTest` 7, `MatchTest` 7, `ImageDiffTest` 6, `ReplayTest` 5, `RailsTest` 4, `WallsTest` 4, `SimApiContractTest` 4, `SlingshotTest` 3, `DeterminismTest` 3, `JsonCodecMigrationTest` 3, `FrameContextTest` 3, `PropsTest` 3, `FormatVersionTest` 2.
- `./gradlew :client-gdx:renderTest --rerun`: grön. `FlightLabRenderTest` 6, `RenderChainTest` 10, 0 överhoppade. Provbilderna var skrivna 14:03 av en körning som inte var min (`renderProbe` var aktuell); testerna körde jag mot dem 14:07.
- `./gradlew labb`: 25 av 25 kravmätningar uppfyllda, 8 av 10 riktvärden inom tolerans.

Kört av mig i en egen klon av `2845ef6` i arbetsmappen utanför repot:

- `./gradlew quick`: grön, samma tal.
- Nio planterade ändringar, en i taget, se tabellen under B5 och fynden B2 och N3.
- Ett eget test som ändrar varje rad i reglagepanelen med de medföljande värdena, på samma sätt som `FlightLab.apply` gör (H1).

Läst: `krav.yaml` (alla 55 krav i W1; skillnaden mot `e16bb39`), `matris.md`, `omfang.md`, kapitel 4, 5, 18 och 21 i kravspecifikationen, planens avsnitt om W1 och grinden, `docs/adr/0004` och `0009`–`0012`, `README.md`, alla tester i `sim`, `format`, `session`, `client-core`, `client-gdx`, `archtest` och `lab`, och källkoden de prövar, samt `desktop` i sin helhet. Skillnaden sedan `e16bb39` i `CLAUDE.md`, `build.gradle.kts`, `archtest`, `kravtool`, `tools/hooks`, `build-logic`, `.claude` och `docs/waves/W0`. Tittat på: `lab-screen.png` och `lab-failure.png`.

**Inte kört:** `./gradlew run`, `./gradlew check` som helhet (jag körde dess delar `quick` och `renderTest`) och `tools/hooks/test-hooks.sh`. Fönstret har jag inte sett. Inget är prövat på annat än macOS med Apple M1.

Punkt 4 i rolldefinitionen (ändrade krav): skillnaden i `krav.yaml` sedan `e16bb39` är bara statusrader, 33 till klar och 22 till pågår. Ingen kravtext är ändrad.

## Granskade krav

| Krav | Åberopat bevis | Omdöme | Fynd |
|---|---|---|---|
| FX_R02.01 | `ShipControlTest` (tre tester) | **visat** | Full fart efter exakt 12 steg, stopp efter 6. Om det känns direkt hör till provflygningen (N6). |
| FX_R02.02 | `ShipControlTest.thrustIsAddedToTheVelocityAndNeverReplacesIt` | **visat** | |
| FX_R02.03 | `ShipControlTest.rotationIsMeasuredPerSecondOfGameTime` | **visat** | Testet visar rotationen. Gasen per sekund visas av testet för 02.02, oberoendet av bildfrekvens av `MatchTest` (N4). |
| FX_R03.11 | `CameraAndSceneTest`, `FlightLabRenderTest` | **visat** | Filen läses i `FormatsTest`, blir en sluten linje i ritlistan och gröna bildpunkter i `lab.png`. |
| FX_R04.01 | `MatchTest` (fyra), `CameraAndSceneTest`, `SimApiContractTest` | **delvis visat** | Tre led av fyra. Utjämningen är visad för kameran, inte för det som ritas (B5), och programmets egen slinga har inget test (B1). |
| FX_R04.02 | `ShipControlTest.positionMovesWithTheNewVelocity` | **visat** | |
| FX_R04.04 | `ShipControlTest.aFieldAHundredThousandWideKeepsFullPrecisionAtItsFarEdge` | **visat** | |
| FX_R04.05 | `GravityTest` (två), `LabTest` | **visat** | Formeln i fem punkter med avtagande 0, 1, 2 och 3; riktningen; avtagande 4 avvisas i `FormatsTest`. |
| FX_R04.06 | `GravityTest` (två) | **delvis visat** | B2. |
| FX_R04.08 | `GravityTest`, `LabTest` | **delvis visat** | Kontinuerlig och exakt noll: visat. "De sista 20 procenten" har inget påstående (B5). |
| FX_R04.09 | `GravityTest.pullFromSeveralBodiesIsAdded` | **visat** | |
| FX_R04.12 | `RailsTest` (fyra) | **visat** | Bana runt en punkt har inget eget lägespåstående men används i `CollisionTest` och `SlingshotTest` (N4). |
| FX_R04.13 | `SlingshotTest` (tre), `LabTest` (två) | **visat** | Mätt med fria föremål, som går genom samma kod som skeppet. |
| FX_R04.18 | `CollisionTest` (två), `LabTest` | **visat** | 300 slumpade fall, 1 e tunn vägg i 1 500 e/s, 110 skott i elva vinklar, 76 skott mot en kropp. |
| FX_R04.22 | `WallsTest` (tre) | **visat** | Rutnätet gäller väggkanter; kroppar gås igenom en och en (N4). |
| FX_R04.23 | `GravityTest`, `LabTest` | **visat** | 599,5–600,5 e på tio minuter i labbet. |
| FX_R04.29 | `ShipControlTest`, `CameraAndSceneTest` | **visat** | Dokumenterad i `docs/adr/0004`; grader i filer står där och i `0010`. |
| FX_R05.15 | `ArchitectureTest`, `ParticlesTest` | **visat** | Samma tillståndssumma med och utan partiklar. |
| FX_R07.09 | `LevelRulesTest` (åtta), `LabTest` | **visat** | |
| FX_R08.01 | `CameraAndSceneTest` (två) | **visat, med en avvikelse från kravtexten** | B6. |
| FX_R14.07 | `ParticlesTest` (två), `FlightLabRenderTest` | **delvis visat** | Färgerna visade. Att stoftet tonar bort när det ritas har inget påstående (B5). |
| FX_R14.09 | `ControlsAndPanelTest.starsMoveAgainstTheCameraSlowerTheFartherAwayAndAreAlwaysTheSame` | **delvis visat** | Bara rörelse i sidled prövas (B5). Om fart och riktning går att bedöma hör till provflygningen (N6). |
| FX_R16.11 | `ControlsAndPanelTest` (tre), `FlightLabRenderTest` | **delvis visat** | Delarna är visade var för sig. Programmets panel fäller labbet på första raden (H1) och kopplingen har inget test (B1). |
| FX_R18.04 | `ArchitectureTest` (två) | **visat** | |
| FX_R18.05 | `ArchitectureTest` (fyra) | **visat** | |
| FX_R18.09 | `ReplayTest` (tre) | **delvis visat** | B3. |
| FX_R18.10 | `ArchitectureTest` (två) | **visat** | Första ledet av testet. Andra ledet, att fel inte sväljs, av kompilatorn; prövat av mig, inte av något test (N3). |
| FX_R18.16 | `ControlsAndPanelTest` (två), `FlightLabRenderTest` | **delvis visat** | Visas och loggas: visat. Själva mätningen ligger i `desktop` utan test (B1). |
| FX_R18.23 | `ReplayTest` (två) | **visat** | Som bibliotek. Programmet har ännu ingen version att skriva i huvudet (N5). |
| FX_R18.24 | `CameraAndSceneTest` (två) | **visat** | |
| FX_R19.03 | `MatchTest.controlsReachTheSimulationInTheVeryNextStep` | **delvis visat** | B4. |
| FX_R19.05 | `FormatsTest` (fem) | **delvis visat** | Banfiler: visat. Avstämningsfilen och skeppsfilen har inga egna fall, och ett saknat värde namnger inte filen (B5). |
| FX_R19.07 | `ArchitectureTest` (två) | **visat** | Ingen kod i spelet använder `java.net`. |

## Hinder

### H1. Reglagepanelen fäller flyglabbet på sin första rad

- **Vad:** `assets/data/tuning.json` har värdet `ship.mass` först. Varken simuleringen eller klienten använder det. Panelen listar alla värden i filens ordning och öppnas med första raden vald. När den raden ändras skickar `FlightLab.apply` värdet till simuleringen, som avvisar okända namn med ett undantag.
- **Var:**
  - `assets/data/tuning.json` rad 4.
  - `desktop/src/main/java/net/force2dev/fysix2/desktop/FlightLab.java` rad 195–200 (`apply`) och 143–149 (undantaget fångas och labbet stängs).
  - `sim/src/main/java/net/force2dev/fysix2/sim/internal/World.java` rad 104–108 och `Tuning.java` rad 37–54.
  - `client-core/src/test/java/net/force2dev/fysix2/clientcore/ClientFixtures.java` rad 25–48: testernas värden är 20 stycken och saknar `ship.mass`; de medföljande är 21.
- **Kontrollerat:** I klonen skrev jag ett test som läser den medföljande banan och de medföljande värdena och för varje rad gör det `apply` gör: `panel.adjust(1)`, `ClientTuning.set`, annars `Match.submit`, därefter `Match.advance`. Rad 0 gav `IllegalArgumentException: unknown tuning value 'ship.mass'`. Övriga 20 rader gick igenom. Bilden `lab-screen.png` visar panelen med `> ship.mass 100.000` överst och vald.
- **Läst, inte kört:** `FlightLab.render` fångar undantaget och anropar `fail`. Därefter visas "Flyglabbet kan inte startas: unknown tuning value 'ship.mass'" i stället för spelet. `R` läses bara i `advance`, som inte längre anropas, så enda vägen ut är Esc och omstart.
- **Varför:** Planens mänskliga kontroll för W1 är "Skruva på reglagen tills det känns rätt". README rad 32–33 säger "Tab öppnar reglagen (W/S väljer, A/D ändrar)". Den som följer det och trycker A eller D direkt förlorar sin flygning. FX_R16.11 står som klart, och `omfang.md` rad 38 säger om FX_R01.07 att värdena "ändras medan spelet körs, genom panelen".
- **Varför testerna inte såg det:** Panelens test använder egna värden utan `ship.mass`, och koden som kopplar panelen till simuleringen ligger i `desktop`, som inte har några tester (B1).
- **Åtgärd:** Ta bort `ship.mass` ur filen tills något använder det (`CLAUDE.md`: inget i förväg), eller låt panelen bara lista värden som har en ägare. Lägg ett test som går igenom varje rad i den medföljande filen, och ett som kräver att varje namn i filen hör till simuleringen eller klienten.

## Brister

### B1. Flyglabbets koppling har inga tester; bildtesterna visar provets egen hopsättning

- **Vad:** `desktop` har inga tester (`:desktop:test NO-SOURCE`). `FlightLabRenderTest` granskar bilder som `RenderProbe.renderFlightLab` sätter ihop själv (`RenderProbe.java` rad 220–319), med samma byggstenar som programmet men inte genom programmets kod. Det är samma slags fynd som B2 punkt 3 i W0, som då rättades för ritkedjan.
- **Det som bara finns i `FlightLab.java` och därför inte prövas av något:**
  - inläsning av bana, värden och skepp och vägen till felskärmen (rad 82–108);
  - panelens tangenter och `apply` (rad 157–173, 195–200), se H1;
  - mätningen av stegtid och rittid (rad 174–180, 203–213);
  - slingan: `Match.advance` med bildrutans tid och `alpha` vidare till kamera och ritlista (rad 145, 176, 205–209);
  - loggraden var tionde sekund (rad 183–187).
- **Följd per krav:**
  - FX_R18.16: att mätvärden *visas och loggas* är visat med påhittade tal (`new LabHud.Timing(59.6, 0.0123, 1.5)`). Att något *mäts* är inte visat av något test. Byggaren såg en loggrad i en egen körning på 14 s (`omfang.md` rad 66).
  - FX_R16.11: panelen som lista, text och bild är visad; att den ändrar något i programmet är det inte.
  - FX_R04.01: att programmet driver matchen med verklig tid och ritar med `alpha` är läst, inte visat.
- **Åtgärd:** Flytta labbets bildrutelogik till `client-core` (tid in som argument, ritlista och textrader ut) så att provet och programmet går samma väg, och låt `FlightLab` bara läsa tangenter och rita. Annars: för upp punkterna i provflygningens protokoll som saker beställaren ser, och låt 16.11 och 18.16 stå som pågår till dess.

### B2. FX_R04.06 är delvis visat

Kravet har två led: dragningen är oberoende av massan, och varje föremålstyp har en gravitationsfaktor (0–2).

1. **Testet för massan varierar inte massan.** `GravityTest.objectsFallAlikeWhateverTheirMass` (rad 113–130) jämför föremålen "light" och "heavy", men `TestWorlds.free` ger alla fria föremål massan 100 (`TestWorlds.java` rad 112). I klonen lät jag dragningen på fria föremål bero på massan (gånger massa/100): båda testerna som åberopar kravet gick igenom. Felet fångades i stället av fem tester för andra krav, där massan råkar vara en annan (stenen i den medföljande banan väger 400, labbets sonder 1).
2. **Skeppets faktor prövas inte.** Jag tog bort `gravity.shipFactor` ur skeppets rörelse (`World.java` rad 124 och 128): `sim`, `lab`, `session` och `client-core` var gröna. Bara faktorn för fria föremål har ett test.
3. **Intervallet 0–2 vaktas inte.** Varken filen, panelen eller `Command.SetTuning` avvisar en faktor utanför 0–2. För avtagande (0–3, FX_R04.05) finns både kontroll och test.

Åtgärd: ge de två föremålen olika massa; ett test där skeppets faktor är 0 och 2; bestäm om 0–2 är en gräns som ska vaktas eller bara ett riktmärke, och skriv det.

### B3. FX_R18.09 är delvis visat: inget frö, och programmet spelar inte in

- **Vad:** Kravet säger "startläge, frö och indata". `ReplayHeader` (rad 12) har programversion, två kontrollsummor och antal spelare. Det finns inget frö, och `Simulations.create` tar inget (`Simulations.java` rad 38). `docs/adr/0010` rad 42 säger det öppet: simuleringen har ingen slump än.
- **Programmet spelar inte in.** Ingen kod utanför testerna skapar en `Recorder` eller ett `ReplayHeader`. Det som är visat är att biblioteket kan spela in, skriva, läsa och spela upp 2 400 steg med en ändring av ett avstämningsvärde till samma tillståndssumma, och att en ändrad slutsumma och en trasig fil avvisas.
- **Varför det spelar roll nu:** Planen rad 222 fryser reprishuvudet vid den här grinden. Ett frö som läggs till senare är en ändring av ett fryst gränssnitt och av filformatet.
- **Varför det är en brist och inte en notering:** `omfang.md` sorterar krav med ett led kvar som "större än vågen" och pågår. FX_R18.09 har ett led kvar men står som klart, och ledet nämns inte i omfånget.
- **Åtgärd:** Lägg fröet i huvudet nu (även om det inte används), eller för FX_R18.09 till listan "större än vågen" med fröet som det som återstår, och låt beställaren avgöra.

### B4. FX_R19.03 är delvis visat

- **Vad:** Kravet gäller tiden "från tangenttryck till verkan i simuleringen". Testet visar sista länken: när indatakällan ändras har nästa steg gasen. Länken före ligger i `desktop/…/Keys.java` rad 13–25, som läser av tangenterna en gång per bildruta (`FlightLab.java` rad 132).
- **Följd (läst, inte mätt):** En tangent som trycks strax efter avläsningen når simuleringen först nästa bildruta. Vid 60 bilder per sekund är det upp till 16,7 ms, alltså två steg; vid 30 bilder fyra.
- **Åtgärd:** Antingen preciserar beställaren kravet till "från att programmet läst tangenten", och då är det visat, eller så tas tangenterna emot som händelser med tid. Tills dess pågår.

### B5. Fem krav där ett led saknar påstående

Prövat i klonen: ändringen gjord, de berörda testerna körda.

| Krav | Ändring | Utfall |
|---|---|---|
| FX_R04.08 | Avtoningen börjar vid 60 % av räckvidden i stället för 80 % (`Bodies.java` rad 124) | Bara `DeterminismTest.theStateAfterAFixedScriptMatchesTheRecordedReference` fallerade |
| FX_R04.08 | Avtoningen börjar vid 95 % | Samma |
| FX_R04.01 | `SceneBuilder` bortser från `alpha` (rad 48) | `client-core` grön |
| FX_R14.07 | Partiklar ritas alltid med full styrka (`SceneBuilder.java` rad 94) | `client-core` grön |
| FX_R14.09 | Stjärnorna rör sig inte i höjdled (`Starfield.java` rad 34) | `client-core` grön |

- **FX_R04.08.** Referenssumman fallerar för varje ändring av fysiken och säger inte vad som är rätt. `GravityTest` rad 84 heter "the fade starts at four fifths of the range" men påstår bara att dragningen vid 1 200 e är större än noll. Enligt läsning är koden rätt (0,8).
- **FX_R04.01.** Alla anrop till `SceneBuilder.build` i testerna har `alpha` 0. Utjämningen är visad för kamerans läge (`betweenStepsTheCameraMovesOnWithTheShip`) men inte för skepp, kroppar och fria föremål. Rör sig kameran med `alpha` och skeppet inte, skakar skeppet i bild.
- **FX_R14.07.** `Particles.strengthAt` är prövad som funktion. Inget påstår att ritlistans punkter får den styrkan, och bildtestet räknar bara vitgula och röda bildpunkter.
- **FX_R14.09.** Testet flyttar kameran 100 e i sidled och aldrig i höjdled.
- **FX_R19.05.** Läst, inte ändrat:
  - `TuningSet.value` (rad 31) kastar `FormatException("tuning", …)`. Saknas ett värde i `data/tuning.json` blir meddelandet "tuning: missing tuning value '…'", som namnger fältet men inte filen.
  - Kontrollen att ett skepp har minst tre punkter (`Formats.java` rad 65–67) har inget test.
  - Alla fall i de fem testerna gäller banfiler.

Åtgärd: ett påstående per led. Dragningen vid 79 % lika med formeln och vid 81 % mindre; en ritlista byggd med `alpha` 0,5; en gammal partikel svagare än en ny i ritlistan; kameran flyttad i höjdled; en avstämningsfil utan ett värde och ett skepp med två punkter.

### B6. FX_R08.01: testet låser en avvikelse från kravtexten som beställaren inte har fått frågan om

- **Vad:** Kravet säger att kameran förskjuts "i proportion till farten". `docs/adr/0011` rad 34 inför ett tak: proportionellt upp till en andel av skärmens halva höjd, därefter konstant. `CameraAndSceneTest.howeverFastTheShipGoesItStaysOnTheScreen` (rad 53–58) påstår just det: samma förskjutning vid 360, 720 och 1 500 e/s. Med de medföljande värdena nås taket vid 360 e/s; labbet mäter 525–680 e/s vid slungkroppens yta.
- **Samma sak för skärmskalan.** `0011` rad 30 preciserar specifikationens "1 e är en bildpunkt vid zoom 1,0" till att gälla en skärm som är 720 bildpunkter hög. `omfang.md` rad 59 nämner den under "Utöver kraven" men inte som en fråga.
- **Min bedömning:** Båda besluten är rimliga, och utan taket lämnar skeppet bilden. Men de ändrar vad ett krav och specifikationen betyder, och det är inte byggarens beslut (samma fynd som O-B5 i W0). Kravtexten är inte ändrad.
- **Åtgärd:** För upp de två preciseringarna i grindrapporten som punkter beställaren godtar eller avslår, med frågan återgiven (`docs/adr/0009`).

### B7. README påstår mer än som är visat

| Rad | Påstående | Anmärkning |
|---|---|---|
| 5 | "ett skepp går att flyga runt en planet och en måne" | Ingen har flugit. Byggaren startade programmet i 14 s utan att se fönstret (`omfang.md` rad 66), och rad 23 säger själv att labbet inte är provfluget. Det visade är att simuleringen lyder reglage i tester. |
| 5 | "våg W0 (grunden) är klar" | Planen rad 15 säger "grinden väntar på den mänskliga kontrollen". Grindrapporten för W0 rad 5 säger att kontrollen är gjord i chatt och att det som återstår är att beställaren sätter taggen `wave-0`. `git tag` är tomt. Tre dokument säger tre saker, och grindens punkt 5 (taggen) är inte uppfylld. |
| 18 | "med fel som anger fil och fält" | Stämmer för banor. För ett saknat avstämningsvärde anges inte filen (B5). |
| 20 | "25 krav uppfyllda i nio uppställda scener" | Det är 25 mätningar av slaget krav. De rör nio krav: FX_R04.03, 04.05, 04.07, 04.08, 04.13, 04.18, 04.19, 04.23 och 07.09. Två av de nio scenerna innehåller inget krav alls. |
| 32–33 | "Tab öppnar reglagen (W/S väljer, A/D ändrar)" | Stämmer med koden, men första raden fäller labbet (H1). |

Raderna 17, 19, 21 och 23 stämmer med det jag sett, och rad 25 säger öppet att bara macOS är prövat. Tabellen är dessutom delad av en tomrad (rad 16), så W1-raderna hamnar utanför tabellen i de flesta visare.

Åtgärd: skriv "är byggt; inte provfluget" på rad 5; skriv W0:s läge som grindrapporten gör, eller låt beställaren sätta taggen; skriv "25 mätningar som rör nio krav".

### B8. `omfang.md`: sex av de arton raderna säger mer än testerna visar

Se nästa avsnitt. Rad 23, "Klara (33): visade av tester", håller för 23 av dem.

## De 18 kraven "större än vågen"

Inget av dem är i själva verket klart. Beskrivningen av vad som återstår stämmer för alla utom tre småsaker. Kolumnen heter "Byggt och visat i W1"; för sex rader är "visat" för mycket sagt.

| Krav | Stämmer raden? | Kommentar |
|---|---|---|
| FX_R01.07 | **delvis** | Värdena ligger i `tuning.json`: läst. "Ändras medan spelet körs, genom panelen": kopplingen har inget test och fallerar för första raden (H1, B1). Listan över tal kvar i koden är inte hela: även åldrarna där motorstoftet byter färg (`Particles.java` rad 201 och 204) och tröskeln för när en krock rapporteras (`Mover.java` rad 24). |
| FX_R04.03 | ja | Tre tester, sex regler med planterade fel och labbets tvåminutersflygning (243 krockar, 120 kontrollpunkter). Ärligt om att bara macOS är prövat. |
| FX_R04.07 | ja | Dragningen över ytgravitationen prövas var halv enhet för 40 slumpade avtaganden. Kärnradie finns inte i `BodyDef`. |
| FX_R04.11 | ja | Studs mot stillastående kropp och knuff från en måne i rörelse. |
| FX_R04.17 | ja | Matrisen har inget test för kravet, men `CollisionTest` visar cirklar mot väggpolygoner och kroppar. |
| FX_R04.19 | ja | Studs 0,5 och friktion 0,1 med exakta tal; 300 slumpade fall utan överlapp. |
| FX_R05.06 | ja | |
| FX_R07.03.01 | ja, med en rättelse | Inget test åberopar kravet. Atmosfär är FX_R04.30, som ligger i W8, inte W5. |
| FX_R07.03.05 | ja | Inget test åberopar kravet. |
| FX_R07.03.16 | **delvis** | Kravet säger "där skepp börjar och återuppstår". Återuppståndelse finns inte och saknas i kolumnen "Återstår". |
| FX_R07.10 | **delvis** | Testet visar att en given text ritas ensam på skärmen; provet skickar in texten själv (`RenderProbe.java` rad 313–314). Vägen från en saknad eller trasig fil till den skärmen ligger i `FlightLab.create` och har inget test. Enligt läsning fungerar den. |
| FX_R11.14 | ja | Ärligt om att versionsbytet är prövat med en påhittad version. |
| FX_R14.19 | ja | |
| FX_R18.07 | ja | |
| FX_R18.08 | **delvis** | Test 6 i listan lyder "två föremål som överlappar på var sin sida om en rutgräns". Det som finns är en väggkant och en sökruta (`WallsTest`). Föremål krockar inte med varandra i W1, så testet som det är skrivet kan inte finnas än. |
| FX_R18.19 | ja | |
| FX_R18.20 | **delvis** | Ett kommando går in i nästa steg, når lyssnaren och spelas upp till samma summa (`ReplayTest`). "Inspelade" gäller biblioteket; programmet spelar inte in något (B3). |
| FX_R19.06 | **nej** | Inget test alls (matrisen: –). Enligt läsning loggar `FlightLab.fail` en gång och slingan körs inte igen. H1 går just den vägen. |

Omfånget föreslår att beställaren godkänner att resten av varje krav följer med till en senare våg. Det är rätt väg: grindens punkt 2 kräver att varje Ska-krav i vågen är klart, och 22 av 55 är det inte. Ingen kravtext och ingen våg är ändrad i förväg.

## Noteringar

### N1. Det som stämde

- **Inga underskrifter i W1.** Inget krav i W1 har `manuell:`. De sex raderna med `manuell:` i `krav.yaml` är W0:s, och `docs/waves/W0` är oförändrat sedan `e16bb39`.
- **Ingen regel är försvagad.** Regel 1 i `CLAUDE.md` är ordagrant densamma. `kravtool`, `tools/hooks`, `build-logic` och `.claude` har ingen skillnad alls mot `e16bb39`. `core.hooksPath` är `tools/hooks`. I `archtest` är inga regler borttagna. Tre är nya (konsol, egen kod, nätverk), var och en med planterat fel som måste rapporteras med namn, och determinismreglerna gäller nu också `session`.
- **Beroendetabellen** i `build.gradle.kts` följer kapitel 18 för de nya modulerna (`sim` på `format`, `session` på `sim`, `client-core` på `session`).
- **Talen stämmer.** 55 krav i W1: 33 klara, 4 som väntar på provflygning, 18 större än vågen. 46 med test, 9 utan. 52 åberopade krav. Nio scener i labbet.
- **Alla fem commits** har en `Krav:`-rad med ID som finns.
- **Testerna i `sim` påstår exakta tal** (12 steg, 6 steg, 286,25°, 150 e/s efter studs, 360 e/s efter friktion) och skulle fallera vid fel. Av mina nio planterade ändringar stoppades en av kompilatorn och en av tester för andra krav; två fällde bara referenssumman och fem gick igenom allt. De sju sista är fynden B2, B5 och N3.
- **`omfang.md` är ärlig** om det som inte är gjort (rad 63–67) och sätter inget till klart som väntar på en människa.

### N2. Stickprov på märkningen

Inget test åberopar ett krav det inte rör. Tre gränsfall:

- `ControlsAndPanelTest.aOneOffControlActsOncePerPressHoweverLongItIsHeld` åberopar FX_R02.14, som ligger i W3 med status planerad. Testet visar en verklig del (ett tryck, en verkan), men paus och menyer finns inte. Status bör vara pågår när ett test åberopar kravet.
- `FlightLabRenderTest.whenTheLabCannotStartTheScreenSaysSoAndShowsNothingElse` lovar i namnet mer än det visar (se FX_R07.10 ovan).
- FX_R04.17, 07.03.01, 07.03.05 och 07.03.16 har tester som visar en del men inte är märkta.

### N3. FX_R18.10: andra ledet vilar på kompilatorn

`docs/adr/0011` rad 46 säger att tomma `catch`-block stoppas av Error Prone. Prövat i klonen: ett tomt block i `sim` gav `warning: [EmptyCatch]` och `error: warnings found and -Werror specified`. Ett block som i stället returnerar ett förvalt värde utan att logga gick igenom både kompilering och `archtest`; det kan ingen regel se. Jag läste de elva `catch`-blocken i produktionskoden: alla kastar vidare eller loggar. Provet görs för hand och syns inte i matrisen.

### N4. Svaga eller smala påståenden som inte ändrar omdömet

- `WallsTest` rad 54: `assertTrue(walls.query(…) >= 0)` kan inte fallera.
- `SlingshotTest` rad 104–108 hoppar över passager som slutar i krock; slutar alla i krock går testet igenom utan att ha jämfört något. Det sker inte i dag.
- `LevelRulesTest.aStartPointInsideABodyIsAnError` läser bara det första problemet.
- Labbets scen "Passage förbi en stillastående kropp" simulerar halva passagen och räknar infarten ur energin. Hela passager finns i `SlingshotTest`.
- FX_R04.22: rutnätet används för väggkanter. Det räcker i W1; kravet måste prövas igen när föremål krockar med varandra (W3).
- FX_R02.03: partiklarna flyttas per bildruta med bildrutans tid, inte i simuleringens steg. De är nivå C och ligger utanför simuleringen (`0011`).

### N5. FX_R18.23: huvudet har ännu inget att bära

Programmet har ingen version (ingen `version` i byggfilerna) och räknar ingen kontrollsumma för de verkliga filerna; testerna använder strängen "test-build" och summan av ordet "level". Två saker att tänka på när inspelningen kopplas in: en ändring i panelen följd av `R` startar om med andra värden än filens, så filens kontrollsumma beskriver då inte startläget; och "datafiler" är i dag en enda summa.

### N6. Till provflygningen

Tre klara krav har ett led som bara en människa kan avgöra, och frågorna i `omfang.md` täcker dem inte uttryckligen: om rotationen känns direkt (FX_R02.01), om stjärnorna räcker för att bedöma fart och riktning i tom rymd (FX_R14.09), och om kamerans förskjutning med tak känns rätt (FX_R08.01).

### N7. Labbets avvikelser är inte mina att bedöma

Två riktvärden avviker: svängen vid 250 e/s förbi slungkroppen är 103° mot kapitel 21:s 85°, och det mjuka fartaket skulle bromsa 6 e/s nära kroppen vid infart 600 e/s. Slungkroppen i den medföljande banan har räckvidd 2 400 e mot kapitel 21:s 4 000. Det hör till `flyglabb-domare` och beställaren.

### N8. Filer i arbetsträdet

Andra granskares rapporter (`spelprov.md`, `arkitektur.md`, `bilder.md` under `docs/waves/W1/`) dök upp som ospårade filer medan jag granskade; jag har inte läst dem. Den här rapporten är också ospårad tills den committas, och `pre-commit` vägrar ospårade filer.

### N9. Inte prövat någonstans

Tillståndssumman på Windows och Linux; fönster och helskärm; ljud finns inte. `omfang.md` säger alla tre.

## Vad som krävs för att grinden ska kunna passeras

1. **H1 rättad före provflygningen**, med ett test som går igenom varje rad i den medföljande filen.
2. **B2–B5 rättade**, eller de berörda kraven satta till pågår: FX_R04.06, 18.09, 19.03, och ett påstående per led för FX_R04.01, 04.08, 14.07, 14.09 och 19.05.
3. **B1 avgjord:** logiken flyttad och testad, eller punkterna uppförda i provflygningens protokoll och FX_R16.11 och 18.16 som pågår till dess.
4. **B7 och B8 rättade** i README och `omfang.md`.
5. **Beställarens besked**, återgivna ordagrant enligt `docs/adr/0009`, om:
   - de fyra kraven som väntar på provflygningen;
   - att resten av de arton kraven får följa med till senare vågor, krav för krav;
   - de två preciseringarna i B6;
   - hur FX_R19.03 ska läsas (B4), och fröet i reprisen (B3).
6. En grindrapport för W1; det finns ingen än.

---

# Omgranskning 2026-11-28, commit eaad823

Granskad commit: `eaad823`. Granskare: agenten `kravrevisor`. Texten ovan är den första granskningen av `2845ef6` och är inte ändrad.

**Omdöme: inget Hinder står kvar. 2 Brister, båda nya och små, och 7 Noteringar.** H1 och B1–B8 är åtgärdade; B1 har en rest som är den ena nya bristen.

Av de 31 krav som nu står som klara är **30 visade, 1 delvis visat och inget utan bevis**.

För min del kan grinden gå vidare till beställarens kontroll. O-B1 bör rättas före provflygningen, eller sägas till beställaren innan han flyger.

## Vad jag gjorde

Kört av mig i en egen klon av `eaad823` i arbetsmappen utanför repot:

- `./gradlew quick --rerun-tasks --no-build-cache`: grön på 23 s. `kravCheck: 408 requirements, 40 done, 53 cited by tests`. 194 tester, 0 överhoppade, 0 fel: `ArchitectureTest` 20, `KravToolTest` 13, `CameraAndSceneTest` 12, `FormatsTest` 12, `LabTest` 12, `LabSessionTest` 11, `GravityTest` 10, `ShipControlTest` 10, `SimApiContractTest` 10, `ControlsAndPanelTest` 9, `CollisionTest` 8, `LevelRulesTest` 8, `MatchTest` 8, `ReplayTest` 8, `ParticlesTest` 7, `ImageDiffTest` 6, `ContactTest` 5, `RailsTest` 4, `WallsTest` 4, `DeterminismTest` 3, `SlingshotTest` 3, `JsonCodecMigrationTest` 3, `FrameContextTest` 3, `PropsTest` 3, `FormatVersionTest` 2.
- `./gradlew :client-gdx:renderTest`: grön. Provet ritade bilderna i klonen; `FlightLabRenderTest` 7, `RenderChainTest` 10, 0 överhoppade.
- `./gradlew labb`: 25 av 25 kravmätningar uppfyllda, 9 av 10 riktvärden inom tolerans.
- Femton planterade ändringar, en i taget, se tabellerna nedan.
- Två egna tester: ett som trycker 60 gånger åt vart håll på varje rad i panelen (O-B1) och ett som låter `FlightFiles` spara en flygning och läser tillbaka den (O-N4).

Kört av mig i repot: `./gradlew quick`, grön (två testuppgifter ur byggcachen). Se O-N1 om två körningar som fallerade.

Läst: hela skillnaden `2845ef6..eaad823` i testerna och i `desktop`; `LabSession.java`, `Tuning.java`, `Simulations.java`, `TuningPanel.java`, `ReplayHeader.java` i sin helhet; skillnaden i `Mover`, `Match`, `Replay`, `LevelRules` och `archtest`; `docs/adr/0013`; nya `omfang.md`, `README.md` och matrisens avsnitt W1.

**Inte kört:** `./gradlew run`. Fönstret har jag inte sett.

## De första fynden

| Fynd | Läge | Vad jag kontrollerade |
|---|---|---|
| H1 Panelens första rad fällde labbet | **åtgärdad** | `ship.mass` är borta ur `tuning.json`. `LabSession.load` (rad 171–182) kräver att filen har exakt de värden spelet använder. `LabSessionTest.everyRowOfThePanelCanBeChangedBothWaysWhileFlying` går igenom alla 20 rader mot de medföljande filerna. Planterat: `ship.mass` tillbaka i filen fällde 10 av 11 tester i `LabSessionTest`. |
| B1 Flyglabbets koppling utan tester | **åtgärdad, med en rest** | Logiken ligger i `LabSession` och har elva tester. `RenderProbe` kör samma `LabSession` (rad 225–275), så bildtesterna visar programmets kod. `FlightLab` är 130 rader utan beslut. Planterat: en paneländring som aldrig skickas till simuleringen, och en stegtid som aldrig mäts, fälldes var och en av ett test. Rest: rittidens mätning (O-B2) och filskrivningen (O-N4). |
| B2 FX_R04.06 | **åtgärdad** | Massorna är 1 och 5 000; skeppets faktor har eget test; faktorer utanför 0–2 avvisas både vid start och som kommando. Planterat: massberoende dragning, skepp utan faktor och borttagen gräns fälldes av var sitt test som åberopar kravet. |
| B3 FX_R18.09 utan frö, programmet spelade inte in | **åtgärdad** | `ReplayHeader` har frö, `Simulations.create` tar det, och tillståndssumman täcker det (`SimApiContractTest.theStateSumCoversTuningValuesAndTheSeed`). `LabSession` spelar in varje flygning, och testet spelar upp två flygningar till samma slutsumma, den andra med ett ändrat värde som kommando i första steget. Rest i O-N3. |
| B4 FX_R19.03 | **flyttad till beställaren** | Status pågår. Står i `omfang.md` under "Preciserade av byggaren" med kravets och det byggdas ordalydelse. Det nya testet heter efter det som är byggt (`aControlHeldWhenAFrameBeginsActsInThatFramesFirstStep`). |
| B5 Fem led utan påstående | **åtgärdad** | Alla fem planterade ändringar från förra gången fälls nu av ett test som åberopar kravet, se tabellen nedan. FX_R19.05 har fall för avstämnings- och skeppsfiler, och ett saknat eller oanvänt värde ger "data/tuning.json: values.…". |
| B6 FX_R08.01 och skärmskalan | **flyttad till beställaren** | Status pågår. Båda preciseringarna står i `omfang.md` rad 34–41. |
| B7 README | **åtgärdad** | Rad 5 säger att ingen människa har flugit och återger W0:s läge som grindrapporten gör. Rad 19 säger "alla mätningar som rör krav håller (de rör nio krav)"; jag räknade nio. Rad 23 säger att ingen sett fönstret. Tabellen är hel. Rest i planen, se O-N5. |
| B8 `omfang.md` | **åtgärdad** | Kolumnen "Visat av" finns, och de sex raderna är rättade: FX_R19.06 har två tester, FX_R07.10 prövar vägen från saknad och trasig fil, FX_R18.08 säger "test 6 för väggkanter", FX_R07.03.16 nämner återuppståndelse, atmosfär står i W8. Talen stämmer: 31 + 4 + 2 + 18 = 55. |

Ändringarna från B5 och B2, planterade igen:

| Krav | Ändring | Utfall nu |
|---|---|---|
| FX_R04.08 | Avtoning från 60 % | `theFadeCoversExactlyTheLastFifthOfTheRange` fallerar |
| FX_R04.08 | Avtoning från 95 % | samma test fallerar |
| FX_R04.01 | `SceneBuilder` bortser från `alpha` | `betweenStepsEverythingThatMovesIsDrawnFurtherAlongItsWay` fallerar |
| FX_R14.07 | Partiklar alltid i full styrka | `everyExhaustParticleIsDrawnWithTheColourAndStrengthOfItsAge` fallerar |
| FX_R14.09 | Stjärnorna rör sig inte i höjdled | `starsMoveAgainstTheCameraSlowerTheFartherAwayAndAreAlwaysTheSame` fallerar |
| FX_R04.06 | Dragning beroende av massan | `objectsFallAlikeWhateverTheirMass` fallerar |
| FX_R04.06 | Skeppet utan egen faktor | `theShipHasItsOwnGravityFactor` fallerar |
| FX_R04.06 | Gränsen 0–2 borttagen | `aGravityFactorOutsideZeroToTwoIsRefused` fallerar |

## De 31 klara kraven

| Krav | Omdöme | Kommentar |
|---|---|---|
| FX_R02.01, 02.02, 02.03 | **visat** | Oförändrade tester. |
| FX_R03.11 | **visat** | Bildtestet går nu genom `LabSession`. |
| FX_R04.01 | **visat** | Förut delvis. Skeppet ritas en halv stegs väg längre vid `alpha` 0,5. Två tunna ställen i O-N3. |
| FX_R04.02, 04.04, 04.05, 04.09, 04.12, 04.13 | **visat** | Oförändrade. Labbets passage förbi slungkroppen simuleras nu hel. |
| FX_R04.06 | **visat** | Förut delvis. Tre led, tre påståenden. |
| FX_R04.08 | **visat** | Förut delvis. Formeln orörd vid 1 199 och 1 200 e, mindre vid 1 201, hälften kvar vid 1 350. |
| FX_R04.18 | **visat** | Med ett uttalat undantag för klämning, se O-N2. |
| FX_R04.22, 04.23, 04.29 | **visat** | Oförändrade. |
| FX_R05.15 | **visat** | Nytt: vyn går inte att göra om till en simulering. |
| FX_R07.09 | **visat** | Startpunkten står nu på planetens yta; avståndet är exakt summan av radierna och godtas. |
| FX_R14.07 | **visat** | Förut delvis. Varje punkt i ritlistan har sin ålders färg och styrka. |
| FX_R14.09 | **visat** | Förut delvis. Båda riktningarna, och stjärnor i alla fyra bildkvartar. Om det räcker för att bedöma fart avgör provflygningen. |
| FX_R16.11 | **visat** | Förut delvis. Varje rad ändras åt båda håll under flygning. En gräns stoppar labbet, se O-B1. |
| FX_R18.04, 18.05 | **visat** | Oförändrade. |
| FX_R18.09 | **visat** | Förut delvis. |
| FX_R18.10 | **visat** | Regeln ser nu också `System.console`, `FileDescriptor.out`, `Thread.dumpStack` och fönsterbibliotekets logg. Andra ledet vilar fortfarande på kompilatorn (N3 ovan). De tolv `catch`-blocken i spelets kod loggar eller kastar vidare (läst). |
| FX_R18.16 | **delvis visat** | Förut delvis. Stegtiden mäts nu i `LabSession` med en klocka som testet styr. Rittiden mäts fortfarande bara i `FlightLab`, se O-B2. |
| FX_R18.23 | **visat** | Som bibliotek, som förut. Programmet skriver nu version och summor; se O-N3 om vad som inte påstås. |
| FX_R18.24 | **visat** | Oförändrat. |
| FX_R19.05 | **visat** | Förut delvis. |
| FX_R19.07 | **visat** | Regeln ser nu också `javax.net`, nätverkskanaler och fönsterbibliotekets nät. |

## Brister

### O-B1. Femton tryck uppåt på en gravitationsfaktor stoppar labbet (nytt)

- **Vad:** Simuleringen avvisar nu gravitationsfaktorer över 2 (rättningen av B2). Panelen har ingen gräns, så det femtonde trycket uppåt från 1 skickar 2,081. Kommandot avvisas med ett undantag, och `LabSession.frame` (rad 293–295) stoppar labbet.
- **Kontrollerat:** Mitt test i klonen tryckte upp till 60 gånger åt vart håll på var och en av de 20 raderna, med de medföljande filerna. Två fall stoppade labbet, båda efter 15 tryck uppåt: `gravity.shipFactor` och `gravity.freeBodyFactor`. Skärmen visar då "Flyglabbet stannade: tuning value 'gravity.shipFactor' must be within 0 to 2 (FX_R04.06): 2.081" och "R börjar om med startvärdena. Esc avslutar." Flygningen lämnas över för att sparas. Övriga 38 fall gick igenom.
- **Varför:** Det är samma väg som H1, i mildare form: beskedet är begripligt och R hjälper, men R återställer *alla* värden till filens (`docs/adr/0013` rad 16). Att dubbla gravitationen är en naturlig sak att pröva när frågan är om gravitationen är det som mest påverkar flygningen (FX_R01.02), och den som gör det förlorar allt han har skruvat fram.
- **Varför testerna inte såg det:** `everyRowOfThePanelCanBeChangedBothWaysWhileFlying` tar ett steg upp och två ned per rad.
- **Åtgärd:** Låt panelen stanna vid det sista värde simuleringen tar emot (fråga `Tuning.problem` eller motsvarande innan ändringen görs), och lägg ett test som håller en riktning tills värdet slutar ändras. Hinner det inte rättas: skriv i provflygningens anvisning att gravitationsfaktorerna tål fjorton steg uppåt.

### O-B2. FX_R18.16: rittidens mätning har inget test (rest av B1)

- **Vad:** Kravet räknar upp stegtid, rittid och antal föremål. Stegtiden mäts i `LabSession` och prövas med en styrd klocka (planterat: borttagen mätning fäller testet). Rittiden mäts i `desktop/…/FlightLab.java` rad 88–93 och lämnas in med `lab.measured`. Testet ger `measured(59.6, 1.5)` påhittade tal.
- **Varför:** Ett led av kravet saknar påstående. Det är fem rader och kan inte prövas utan att något ritas, så bristen är liten.
- **Åtgärd:** Antingen mäts tiden där ritkedjan körs i `client-gdx`, så att bildprovet kan påstå att den är större än noll, eller så förs "raden *ritning* visar ett tal som ändras" in i provflygningens protokoll och FX_R18.16 står som pågår till dess.

## Noteringar

### O-N1. Två körningar i repot fallerade i testmaskineriet, inte i något test

`./gradlew quick --rerun-tasks` i repot fallerade två gånger i `:archtest:test` och `:lab:test`, andra gången med `java.io.EOFException`. Resultatfilerna innehöll inget fallerat test. Andra Gradle-processer arbetade i samma katalog samtidigt (jag såg dem i processlistan). I min klon gick samma kommando igenom utan byggcache, och en vanlig `quick` i repot var grön direkt efteråt. Jag bedömer det som krockar mellan samtidiga körningar men har inte kunnat utesluta annat. Grindsviten bör köras när inget annat bygger i katalogen.

### O-N2. FX_R04.18 har ett undantag som inte står i omfånget

`docs/adr/0013` rad 54: ett föremål som kläms mellan en kropp i rörelse och en vägg, och inte kan glida undan, "blir kvar inne i kroppen tills den passerat". Kroppen går då igenom föremålet, vilket kravets ordalydelse förbjuder. Testet `aMovingBodyNeverPushesAnObjectIntoOrThroughAWall` visar väggsidan och påstår inget om kroppen. Beslutet är rimligt och FX_R04.28 (W2) ska avgöra saken, och i den medföljande banan är det aldrig mindre än drygt 700 e mellan månens yta och närmaste vägg (räknat ur filen, inte kört). Men det är en precisering av samma slag som de tre i omfångets lista och bör stå där, eller som öppen punkt i grindrapporten.

### O-N3. Fyra ställen där en planterad ändring gick igenom

| Ändring | Utfall | Vad det betyder |
|---|---|---|
| `LabSession.scene` skickar `alpha` 0 i stället för `match.alpha()` (rad 400–403) | `client-core` grön | Utjämningen är prövad i `SceneBuilder` och i `Match`, inte att labbet kopplar ihop dem. |
| Fria föremål ritas utan `alpha` (`SceneBuilder`) | `client-core` grön | Testet heter "…EverythingThatMoves…" men påstår bara skeppets läge. |
| Banans kontrollsumma räknas på noll byte (`LabSession.java` rad 189) | `client-core` grön | Testet spelar upp mot inspelningens eget huvud, så summorna jämförs aldrig med filerna. Att fel summa avvisas är visat i `ReplayTest`. |
| Fröet skrivs alltid som 0 i filen (`Replay.java` rad 111) | `session` och `client-core` gröna | Alla inspelningar i testerna har frö 0. |

Ingen av dem ändrar ett omdöme: varje led har ett påstående i den del som bär logiken. Men fyra rader test skulle stänga dem.

### O-N4. Att flygningar sparas till fil är prövat av mig, inte av repot

`desktop/…/FlightFiles.java` har inget test, och katalogen `flygningar/` fanns inte i repot när jag granskade: byggarens körning på 13 s avbröts utifrån, och då sparas inget (`0013`, sista raden). README rad 34, "Varje flygning sparas i flygningar/", har alltså ingen sett hända. Jag lät `FlightFiles` spara en flygning på 240 steg från `LabSession` i klonen: två filer skrevs, och inspelningen gick att läsa tillbaka med 240 steg och programversionen `w1-dev`. Granskarna av provflygningen är beroende av de filerna; be beställaren avsluta med Esc.

### O-N5. Planen följer inte med

- Rad 15 säger fortfarande att W0:s grind "väntar på den mänskliga kontrollen"; README rad 5 och W0:s grindrapport säger att den är gjord i chatten. Taggen `wave-0` är inte satt.
- Rad 222 listar vad som fryses vid W1-grinden. `0013` säger att den ändrar den listan, men planens text är densamma.
- `0013` rad 7 hänvisar till `spelprov.md`; filen bytte namn i arbetsträdet medan jag granskade (inte min ändring).

### O-N6. Märkningen

Inget nytt test åberopar ett krav det inte rör. Tre anmärkningar:

- `betweenStepsEverythingThatMovesIsDrawnFurtherAlongItsWay` (FX_R04.01) lovar i namnet mer än det påstår, se O-N3.
- `everyFlightIsRecordedAndPlaysBackToTheSameEndIncludingTunedValues` åberopar FX_R18.23 men påstår bara programversionen, se O-N3.
- FX_R02.14 (W3) åberopas fortfarande av ett test och står som planerad (N2 ovan).

### O-N7. Det som stämde

- **Reglerna är orörda.** `CLAUDE.md`, `kravtool`, `tools/hooks`, `build-logic` och `.claude` har ingen skillnad mot `2845ef6`. I `archtest` är inget borttaget; två regler är vidgade, med sju nya planterade fel.
- **Kraven.** Skillnaden i `krav.yaml` är två statusrader, FX_R08.01 och FX_R19.03 från klar till pågår. Ingen kravtext är ändrad, och inget krav i W1 har `manuell:`.
- **Talen.** 55 krav i W1: 31 klara, 24 pågår; 47 med test; 53 åberopade krav. Labbet: 25 mätningar av slaget krav, som rör nio krav.
- **`omfang.md`** säger öppet vad som inte är gjort: ingen har prövat tangenterna i fönstret, och F som helskärmstangent vilar på ett antagande.
- **Till provflygningen**, som förut (N6 ovan): om rotationen känns direkt (FX_R02.01) och om stjärnorna räcker för att bedöma fart och riktning (FX_R14.09) står inte bland frågorna.

## Kan grinden gå vidare till beställarens kontroll?

Ja, för min del. Inget Hinder står kvar, och det som var delvis visat är kompletterat eller flyttat till beställaren. Före eller vid provflygningen:

1. O-B1 rättad, eller sagd till beställaren.
2. O-B2 rättad, eller rittiden uppförd i protokollet och FX_R18.16 som pågår.
3. Beställaren ombedd att avsluta med Esc, så att flygningarna sparas (O-N4).
4. Beställarens besked, återgivna enligt `docs/adr/0009`: de fyra provflygningskraven, de tre preciseringarna i omfånget och undantaget i O-N2, och att resten av de arton kraven får följa med till senare vågor.
5. En grindrapport för W1; det finns fortfarande ingen.
