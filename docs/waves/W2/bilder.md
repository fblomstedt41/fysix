# Bildgranskning W2

Granskare: `bildgranskare`. Datum: 2026-11-29. Plattform: macOS, Apple M1 (`macos-aarch64`). Commit: `1974bc3`, arbetskatalogen utan ändringar i kod.

**Omdöme: 0 Hinder, 4 Brister, 10 Noteringar.**

Det nya i bilden fungerar: riktningsringen och pilen visar nosens håll, banprognosen syns utan att störa, gravitationspilen går att skilja från de andra, skeppet ritas sist, explosionens front böjer bilden i ett ringformat band och texten böjs inte. Bristerna: reglagepanelen når ut ur bilden och krockar med hjälpraden, två av sandlådans bildtester kan inte falla, och toleransen på 0,02 % räcker inte längre för det minsta i bilderna.

## Besked om referensbilder

| Bild | Besked | SHA-256 |
|---|---|---|
| `lab.png` | **Godkänd** | `4438df6e2d6a7d1c70dfec32f16dc42a05ccd5d0b214af470ec33846f87dc755` |
| `lab-wide.png` | **Godkänd** | `167d169b95e1697dc1c5ca7a9afb688da64d7b03d3fe4fbc2facd17be8740487` |
| `lab-screen.png` | **Avslås** | (`69125f62…2435`, för spårbarhet) |

| Bild | Skäl |
|---|---|
| `lab.png` | Skeppet står mitt i bilden som en hel kontur, 12 × 17 bildpunkter, med nosen uppåt höger. Fartpilen är ljus med tydlig spets och banprognosen fortsätter svagare i samma riktning ut till bildens kant. Stoftet ligger bakom. Räckviddsringen syns som en båge till vänster. Rättvänd (uträknat). Alfa 255. |
| `lab-wide.png` | Skeppet har ring och pil åt nosens håll, fartpilen går åt färdriktningen och banprognosen böjer av mot planeten. Bilden har stannat vid banans vänsterkant. Tre kroppar utan stjärnor i, räckviddsringar, portens väggar, klippans och takets spetsar. Allt ligger där uträkningen säger. Alfa 255. |
| `lab-screen.png` | Panelens 36 rader får inte plats: en rad ligger ovanpå hjälpraden, en är avskuren och två ligger utanför bilden (B1). Ny bild efter rättning. |

**Tolerans:** 0,02 % bör sänkas till 0,005 % (46 bildpunkter); se B4.

**`lab-start.png` bör bli referens.** Den är det spelaren först ser, den är stilla och ritas ur frysta värden, och den är den enda bilden med gravitationspilen i läsbar längd och en kropp på nära håll. Bilden är rätt och godkänd för det: SHA-256 `dd328f1bdcf465a97b578baa68fc2d0c68595fba959110a96655a6983a2f9c42`.

**`lab-blast.png` bör inte bli referens.** Fronten räknas om bildpunkt för bildpunkt i grafikkortet och ändrar 5 091 bildpunkter; det är den bild som troligast skiljer mellan datorer. Sandlådans explosion ersätts dessutom av tryckvågen i W4. Vakta den med ett test som jämför samma ögonblick med och utan front (B2).

## Omdöme om övriga bilder

| Bild | Omdöme |
|---|---|
| `lab-dense.png` | Samma bild som `lab.png` i dubbel storlek: skeppet 24 × 34 mot 12 × 17. |
| `lab-start.png` | Skeppet står på planeten mitt i bilden. Ring 20 bildpunkter tvärs över, grön pil uppåt ur ringen, skrovet 6 × 7 i mitten, gravitationspilen 33 bildpunkter rakt ned i planeten. Hela planeten syns, utan stjärnor i. Mätrader och hjälprad hela. |
| `lab-start-dense.png` | Samma i dubbel storlek, 42 × 59 mot 20 × 29. Linjer två bildpunkter breda. |
| `lab-liftoff.png` | Skeppet mitt i bilden med stoft ned till ytan. Pilarna ligger ovanpå varandra (N2, N3). |
| `lab-object.png` | Det utställda föremålet syns som en grå ring rakt framför nosen, 14 bildpunkter tvärs över, på banprognosens linje. Det ser ut som stenen till vänster, vilket det ska. |
| `lab-blast.png` | Planetens överkant är nedtryckt, ringen runt skeppet och stenen är hoptryckta. Fartpilen pekar ned mot planeten, och en röd ring markerar var banan går in i den. Se N4. |
| `lab-failure.png` | Oförändrad sedan W1 (samma kontrollsumma). |

## Svar på frågorna

- **Riktningsring och pil.** Läsbara i `lab-start.png` och `lab-wide.png`. Ringen är 20 bildpunkter tvärs över, pilen sticker 9 bildpunkter ut ur ringen åt nosens håll, och skrovet i mitten är 6–7 bildpunkter. Nosens riktning går att läsa ur pilen, inte ur skrovet.
- **Banprognosen.** Syns som en linje på en bildpunkt, färg (86, 88, 96). Den är tre gånger ljusare än räckviddsringen (27, 21, 12) och gråvit där ringen är brun, så de förväxlas inte. Stjärnorna är punkter och linjen är sammanhängande.
- **Pilarna.** Gravitationspilen har kropparnas färg och skiljer sig från allt ljust. Fartpilen har samma färg som banprognosen och ligger alltid på dess första sträcka; den skiljs ut av drygt dubbel ljushet och sin spets (N1).
- **Täcker flyghjälpen skeppet?** Nej. Konturen ritas sist och är hel där pilarna korsar den.
- **Hjälpraden.** Hel och läsbar, x 17–958 av 1 280.
- **Panelen.** Krockar med hjälpraden och klipps (B1).
- **Explosionens front.** Den är ett ringformat band: de 5 091 ändrade bildpunkterna ligger alla 59–193 bildpunkter från explosionens mitt, tätast vid frontens radie 124. I stillbilden syns den bara där den korsar något, och ser då ut som en buckla i planeten. Om den ser ut som en våg kan bara avgöras i rörelse.
- **Förvrängs texten?** Nej, men ingen provbild visar det; `lab-blast.png` har ingen text. I eget prov lät jag fronten gå genom mätraderna: 500 textpunkter låg inom en frontbredd från fronten, och texten var bildpunkt för bildpunkt densamma med och utan front, medan världen runt om var ändrad (N5).
- **Det utställda föremålet.** Syns.
- **Färgerna.** Alla lysande bildpunkter i de tio bilderna ligger inom 12,1° i färgton från en grundfärg.

## Fynd

| Fynd | Allvar |
|---|---|
| B1. Reglagepanelen når ut ur bilden och krockar med hjälpraden | Brist |
| B2. Explosionstestet går igenom utan front | Brist |
| B3. Föremålstestet går igenom utan föremål | Brist |
| B4. Toleransen 0,02 % märker inte att ringen och skeppet försvinner | Brist |
| N1. Fartpilen ligger på banprognosen och har samma färg | Notering |
| N2. Riktningspilen täcker fartpilen när man flyger rakt fram | Notering |
| N3. Gravitationspilen försvinner i stoftet vid start från en kropp | Notering |
| N4. Fronten syns inte i tom rymd, och flyghjälpen böjs av den | Notering |
| N5. Ingen provbild har text tillsammans med en explosion | Notering |
| N6. Provets huvudscen har dubbelt så stor zoomfaktor som programmet | Notering |
| N7. Två kvarstående skönhetsfel i `lab-wide.png` | Notering |
| N8. Småsaker i testerna | Notering |
| N9. Ett lyckat ritprov skriver fortfarande ett fel med stackspår | Notering |
| N10. Frysningen av `DrawList` och `RenderStage` | Notering |

### B1. Reglagepanelen når ut ur bilden och krockar med hjälpraden (Brist)

- **Vad:** Panelen börjar på rad 124 och har 18 bildpunkter per rad. 36 rader behöver nå rad 772; bilden är 720 hög.
  - Rad 32, `exhaust.rate`, ligger på bildrad 682–695, ovanpå hjälpraden (688–702). 212 av panelens bildpunkter ligger i hjälpradens rader, x 29–277. Båda texterna är svåra att läsa där.
  - Rad 33, `exhaust.speed`, syns (700–713).
  - Rad 34, `exhaust.spread`, är avskuren: två bildrader syns (718–719).
  - Rad 35 och 36, `exhaust.life` och `exhaust.gravityFactor`, ligger utanför bilden.
- **Var:** `lab-screen.png`, x 16–284, rad 682–719; `LabInterface.java` rad 44–50. Likadant i 2 560 × 1 440 (eget prov), eftersom texten växer med skärmen.
- **Varför:** Tre värden går inte att läsa när man ställer in dem, och ett fjärde bara med möda. Panelen ska visa reglagen (FX_R16.11). Inget test märker det: `measurementsAndTheTuningPanelAreDrawnOnTopOfTheLab` räknar ljusa bildpunkter i rutor som slutar på rad 500.
- **Åtgärd:** Låt panelen rulla med den valda raden, eller dela den i två kolumner. Lägg till ett test som kräver att sista raden syns och att ingen panelrad delar bildrader med hjälpraden. Därefter ny `lab-screen.png` till granskning.

### B2. Explosionstestet går igenom utan front (Brist)

- **Vad:** `anExplosionInTheSandboxBendsTheImageAlongItsFront` räknar bildpunkter som lyser i `lab-object.png` men inte i `lab-blast.png` eller tvärtom, och kräver fler än 400. Jag ritade samma ögonblick utan front (eget prov; med front blir min bild bit för bit `lab-blast.png`) och körde det riktiga testet mot den: det gick igenom.
- **Mätt:** 4 055 med front, 3 844 utan. Mellan de två bilderna går 42 bildrutor, så planetens kant, stenen, föremålet, pilarna och stjärnorna har flyttat sig ändå. Frontens egen verkan är 1 113.
- **Var:** `FlightLabRenderTest.java` rad 379–395.
- **Varför:** Testet är märkt FX_R09.13 och heter efter fronten, men faller inte om fronten aldrig ritas. Inget annat vaktar att sandlådans explosion syns.
- **Åtgärd:** Låt ritprovet skriva samma ögonblick utan front. Kräv att bilderna skiljer sig, att skillnaden ligger i ett band kring frontens radie och att inget utanför bandet är ändrat.

### B3. Föremålstestet går igenom utan föremål (Brist)

- **Vad:** `anObjectPutOutInTheSandboxIsDrawnInFrontOfTheShip` räknar grå bildpunkter ovanför skeppet, 60 bildpunkter åt var sida, och kräver minst 12. Jag körde det riktiga testet med `lab-liftoff.png` i stället för `lab-object.png`, alltså en bild där inget föremål är utställt: det gick igenom, med 45.
- **Varför det inte faller:** Stenen som redan finns i banan ligger delvis inom rutan (x 574–586) och har samma färg, och banprognosens linje rakt ovanför skeppet räknas också som grå.
- **Var:** `FlightLabRenderTest.java` rad 358–376.
- **Åtgärd:** Kräv en ring av rätt storlek på rätt plats: föremålets kontur ligger i x 633–646, rad 284–297, 150 e framför nosen. Eller jämför med samma ögonblick utan föremål.

### B4. Toleransen 0,02 % märker inte att ringen och skeppet försvinner (Brist)

- **Vad:** Gränsen är 184 bildpunkter. Med automatisk zoom är skeppet mindre i bild än förut.

| Ändring | Avvikande bildpunkter | Märks vid 184? | Vid 46? |
|---|---|---|---|
| Ring, riktningspil och skrov borta ur `lab-wide.png` | 108 | Nej | Ja |
| Samma ur `lab-start.png` | 121 | Nej | Ja |
| Skeppet flyttat en bildpunkt nedåt i `lab.png` | 175 | Nej | Ja |
| Skeppet flyttat en bildpunkt åt höger i `lab.png` | 267 | Ja | Ja |
| Skeppet borta ur `lab.png` | 350 | Ja | Ja |
| Hela flyghjälpen borta ur `lab.png` / `lab-wide.png` | 798 / 533 | Ja | Ja |

- **Var:** `FlightLabRenderTest.java` rad 64–69, där kommentaren lovar att ett saknat skepp och ett skepp flyttat en bildpunkt märks; `docs/adr/0014` rad 45.
- **Varför:** Det minsta och viktigaste i bilden ligger nu under gränsen. Ringen i `lab-start.png` vaktas av ett eget test; ringen i `lab-wide.png` vaktas av ingenting.
- **Åtgärd:** Sänk till 0,005 % (46 bildpunkter). Bilderna är bit för bit lika mellan körningar på den här datorn, tre av tre i dag och varje gång sedan W1. Som förut: faller jämförelsen på en annan dator ska orsaken utredas. Beslutet hör hemma i en ändring av ADR 0014.

### N1. Fartpilen ligger på banprognosen och har samma färg (Notering)

- **Vad:** Båda är ljusa, börjar i skeppet och går åt färdriktningen. Pilen är (201, 205, 223) och har spets; linjen är (86, 88, 96). I `lab.png` slutar pilen i (680, rad 328) och linjen fortsätter till bildens överkant.
- **Varför:** De går att skilja i stillbild. Hur det läses i fart avgör en människa.

### N2. Riktningspilen täcker fartpilen när man flyger rakt fram (Notering)

- **Vad:** I `lab-liftoff.png` pekar nos och fart åt samma håll. Fartpilens skaft syns på rad 350–359 och dess spets på rad 334–340; däremellan ligger den gröna riktningspilen ovanpå. Banprognosen fortsätter i samma linje. Tre saker i en kolumn.
- **Var:** `lab-liftoff.png`, x 636–643, rad 334–360; `SceneBuilder.java` rad 164–187.
- **Varför:** Att gasa i färdriktningen är det vanligaste läget.

### N3. Gravitationspilen försvinner i stoftet vid start från en kropp (Notering)

- **Vad:** I `lab-liftoff.png` pekar gravitationspilen rakt ned genom stoftet: 22 bildpunkter i kropparnas färg bland 19 röda på samma sträcka, rad 373–389. Färgerna ligger nära varandra. I `lab.png`, där dragningen är 4,8 e/s², är pilen 3 bildpunkter lång och syns som en fläck på 6 bildpunkter inuti skrovet.
- **Åtgärd:** Ingen i W2. Värt att se i spel.

### N4. Fronten syns inte i tom rymd, och flyghjälpen böjs av den (Notering)

- **Vad:** (1) Inget markerar explosionens mitt, och fronten syns bara där den korsar en linje. Blixt, gnistor och rök är W4 (FX_R14.13). (2) Fronten är 24 bildpunkter bred oavsett zoom (`LabSession.java` rad 109), medan dess radie följer zoomen. (3) Ringen runt skeppet trycks ihop av fronten: 12 × 36 bildpunkter i `lab-blast.png` mot 20 × 29 annars. Pilarna böjs på samma sätt.
- **Varför:** FX_R14.03 (W4) säger att gränssnittet inte ska förvrängas. Flyghjälpen står i kravens kapitel om gränssnittet (FX_R16.02) men ritas i världens bild. Det behöver ett beslut före W4; se N10.

### N5. Ingen provbild har text tillsammans med en explosion (Notering)

- **Vad:** `lab-blast.png` ritas utan gränssnitt. Att text inte böjs vaktas bara av W0:s test med en kvadrat.
- **Eget prov:** 80 bildrutor senare, front med radie 398 och styrka 2,8 bildpunkter: 500 textpunkter inom en frontbredd, 0 skiljer mot samma bild utan front. 92 bildrutor senare: 1 859 textpunkter i bandet, de ljusa tecknen på exakt samma platser; 22 bildpunkter i textens kanter skiljer i färg, alla över stjärnor som fronten flyttat bakom texten.
- **Åtgärd:** En provbild med front genom text, när tryckvågen byggs i W4.

### N6. Provets huvudscen har dubbelt så stor zoomfaktor som programmet (Notering)

- **Vad:** `probe/` har `camera.zoom` 2,0, programmet 1,0. I `lab.png` är skeppet 15,7 bildpunkter långt och ritas som kontur. Med programmets faktor blir det 7,8 i samma läge och får ring. Med levererade värden ses skrovet alltså bara nära väggar; i öppen rymd och vid planeter ser spelaren ringen.
- **Varför:** Det är avsikten enligt `docs/adr/0017`, och frågan till beställaren står där. Ringlägen finns i `lab-wide.png` och `lab-start.png`, så båda lägena är visade.

### N7. Två kvarstående skönhetsfel i `lab-wide.png` (Notering)

- **Vad:** Banans yttersta linje ligger på skärmkanten och syns inte (kolumn 0 är svart, ramens innerlinje ligger i kolumn 9). Räckviddsringen har ett ljusare streck längst till höger, (652, rad 363–369). Båda stod i W1:s rapport som N15 och N17.
- **Bortfallet:** W1:s N16 gäller inte längre. Linjerna ligger inte på gränsen mellan två bildpunkter, eftersom zoomen inte längre är ett jämnt tal.

### N8. Småsaker i testerna (Notering)

- `aPlanetHidesTheStarsBehindIt` kan nu falla: med en stjärna inritad i planeten föll det riktiga testet ("expected 0 but was 4"). W1:s B6 är åtgärdad.
- `theFirstViewShowsTheShipStandingOnThePlanetWithReadableText` (rad 207–246) vaktar ring, pil och gravitationspil väl. Det prövar inte åt vilket håll riktningspilen pekar; en pil nedåt ger samma mått. "ReadableText" räknar ljusa bildpunkter.
- `theBackgroundIsDarkWithStars`: kommentaren på rad 143–144 säger att bara stjärnor är ljusa och blåaktiga i `lab.png`. Fartpilen är det också, 52 av 266 bildpunkter. Testet faller fortfarande utan stjärnor.
- Ringen där banprognosen går in i en kropp syns bara i `lab-blast.png` och prövas inte av något bildtest.
- `SceneBuilder.java` rad 21 beskriver ritordningen utan banprognos, pilar och ring.

### N9. Ett lyckat ritprov skriver fortfarande ett fel med stackspår (Notering)

- **Vad:** "ALLVARLIG: Flyglabbet kan inte startas" med stackspår står i utskriften från varje lyckad körning; det kommer från felskärmens bild. W1:s N13.

### N10. Frysningen av `DrawList` och `RenderStage` (Notering)

`DrawList`, `Palette`, `FrameContext` och ritkoden i `client-gdx/src/main` är oförändrade sedan förra referensen. Bedömt mot det W3 ska rita (två till fyra spelare, skott, sköld, delad skärm; HUD och menyer görs med scene2d och går inte genom `DrawList`):

**Räcker:**

- Skott: punkter eller korta linjer, lagda efter stoftet i listan.
- Sköld: en cirkel runt skeppet med styrkan som mått.
- Olika form per spelare: skrovet är en polygon ur en datafil, och ringen kring ett litet skepp kan bytas mot en kvadrat eller romb med samma linjeslag.
- `RenderStage` och `FrameContext`: en ritkedja per ruta räcker för delad skärm.

**Saknas eller behöver beslut före frysningen:**

1. **Spelarfärger.** `Palette` hör till det som fryses, och den har en enda skeppsfärg. Fyra spelare behöver fyra färger inom gränsen åtta (FX_R14.19). De lediga är väggarnas blå, kropparnas bruna och stoftets tre, som då krockar med det de redan betyder. Det här måste avgöras nu.
2. **Linjebredd per form.** Listan har en bredd för allt. Eget skepp mot andras, sköld mot skrov och svag hjälplinje mot vägg kan bara skiljas med färg och styrka. I ringläget, som är det vanliga, är formen redan liten; linjevikt är det billigaste sättet att skilja spelare åt där.
3. **Fylld polygon.** Fyllt finns bara som cirkel och kvadratisk punkt. Skrovet är genomskinligt, så pilar, stoft och stjärnor syns genom det. Med fyra skepp, skott och sköldar blir det rörigt, och "fylld mot tom" är en form att skilja lag med.
4. **Ett lager som inte förvrängs.** Allt i listan går genom förvrängningen (N4). Ring, pilar, banprognos och senare målmarkeringar är gränssnitt i kravens mening. `DrawList` duger som den är, men `LabSession.scene` lämnar en enda lista. Bestäm före W4 om det ska finnas en lista till som ritas efter kedjan.
5. **Utanför det frysta:** `RenderPipeline.present` (rad 98) ritar alltid från målets hörn och över hela målet. Delad skärm behöver en ruta att rita i.

Punkt 1 behöver ett beslut före frysningen. Punkt 2 och 3 är billiga nu och kräver beslutsnotering och nya referensbilder senare.

## Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun` tre gånger, var och en med slutkod 0 och `BUILD SUCCESSFUL`. `lab.png` skrevs om varje gång (22:31:15, 22:31:20, 22:31:25). Alla femton bilder fick samma kontrollsummor alla tre gångerna.
- `./gradlew :client-gdx:renderTest`: 25 tester, 22 godkända, 3 fallerade. De tre är referensjämförelserna för `lab.png` (9 651 avvikande bildpunkter), `lab-wide.png` (77 018) och `lab-screen.png` (34 783). W0-bilderna är bit för bit lika med sina referenser.
- De riktiga testerna mot avsiktligt felaktiga bilder, utanför repot (B2, B3, N8).
- Ett eget ritprov utanför repot med `LabSession` och provets frysta värden: explosionens ögonblick med och utan front, med och utan gränssnitt, och två senare ögonblick; panelen i 1 280 × 720 och 2 560 × 1 440; de två flygningarna med flyghjälpen avslagen. Mina bilder av `lab.png`, `lab-wide.png` och `lab-blast.png` är bit för bit lika med ritprovets.

**Mätt:**

| Vad | Resultat |
|---|---|
| Alfa | 255 i varje bildpunkt i alla tio flyglabbsbilderna. |
| `lab.png`, rättvänd | Skeppets tillstånd (eget prov): läge (1286,9; 4069,9), riktning 67,5°, fart (203,4; 159,4). Zoom 1,304 bildpunkter per e. Uträknat: nos (643,5; rad 351,5), vingspetsar (632,1; rad 363,8) och (642,9; rad 368,3), räckviddsringens yttersta punkt i x 265,8. Uppmätt: skeppets färg x 632–643, rad 351–367; ringen i x 265. |
| `lab-wide.png`, rättvänd | Zoom 0,163. Uträknat: skeppet i (210,5; rad 360), planeten "hemma" i (407,6; rad 371,4), jätten i x 1 190, ramens innerlinje i x 9,8. Uppmätt: ringen x 200–220, planetens mitt (407, rad 371) med radie 49, jätten x 1 189,5, vägglinje i kolumn 9. |
| Ring, pil, skrov | `lab-start.png`: ring x 630–649, rad 348–369 (58 bildpunkter); pil rad 341–347 (18); skrov 6 × 7 (18). `lab-wide.png`: ring x 200–220; pil x 212–218, rad 342–348; skrov 5 × 7. |
| Gravitationspilen, `lab-start.png` | Rad 373–405, färg (188, 146, 86) mot ytans (56, 43, 32). |
| Planeten, `lab-start.png` | Kant x 485–794, nedersta rad 673; hjälpraden ligger under den. |
| Fronten, `lab-blast.png` | Mitt (640, rad 269), radie 123,7, bredd 24, styrka 10,3 bildpunkter. |
| Flyghjälpens andel | Med hjälpen avslagen skiljer 798 bildpunkter i `lab.png` och 533 i `lab-wide.png`, alla längs prognosen och pilarna. |
| Text, `lab-screen.png` | Gränssnittet x 16–958, rad 16–719. Hjälpraden rad 688–702. |

**Läst:** `SceneBuilder.java`, ändringen i `LabSession.java` (fronter), `RenderProbe.java`, `FlightLabRenderTest.java`, `LabInterface.java`, `distortion.frag`, `DrawList.java`, `FrameContext.java`, `Ring.java`, `RenderStage.java`, provets frysta värden, `docs/adr/0014`, `0017`, `0018`, `docs/waves/W2/omfang.md`, kraven FX_R08.10, FX_R08.12, FX_R14.03, FX_R14.19, FX_R16.01–16.03.

**Inte gjort:** `./gradlew run` och `./gradlew check`. Jag har inte sett fönstret och ingen rörelse. `AutoZoom.java` har jag inte läst; zoomen har jag mätt i bilderna. Inga filer i repot är ändrade utom den här rapporten; inga bilder är kopierade till referenskatalogen; inga commits.

## Vad en människa behöver se i rörelse

1. Hur den automatiska zoomen känns: när den zoomar ut och in, nära planeten och i trånga gångar, och om skeppet är för litet med programmets faktor (N6).
2. Om ringen och pilen räcker för att styra när skrovet är 6 bildpunkter.
3. Om fartpilen går att skilja från banprognosen och från riktningspilen i flykt (N1, N2).
4. Om gravitationspilen syns när man gasar bort från en kropp (N3).
5. Om banprognosen hjälper eller stör, och hur den beter sig när den sveper över bilden vid en sväng.
6. Om explosionens front ser ut som en våg när den rör sig, och om det stör att ring och pilar böjs (N4).
7. Reglagepanelen: de sista raderna går inte att se i dag (B1).
8. Banans kant vid alla fyra sidor (N7).
