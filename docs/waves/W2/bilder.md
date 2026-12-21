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

## Omgranskning 2026-11-29, commit b2d8862

Granskare: `bildgranskare`. Plattform: macOS, Apple M1 (`macos-aarch64`). Commit `b2d8862`; `git status` var tomt före granskningen. Rättningarna står i `docs/adr/0020-efter-granskningen-av-w2.md`.

**Omdöme: B1–B4 är åtgärdade. 0 Hinder, 0 Brister, 4 nya Noteringar (N11–N14). Alla fyra bilderna godkänns som referensbilder.**

### Besked om referensbilder

| Bild | Besked | SHA-256 |
|---|---|---|
| `lab.png` | **Godkänd** | `69e1cce06a720dacd694b1f6932ebb0027557468a309b85fc2e68497f0d4c9e5` |
| `lab-wide.png` | **Godkänd** | `97aec5b2691d9f0ac795399a3ec745592fd0abc1ac5829620ee287d7e6c4ad07` |
| `lab-screen.png` | **Godkänd** | `8ddff482d2f4f81ca4642af21b43b971209a65cf244b4ba0c5ecac11a4cdcff0` |
| `lab-start.png` | **Godkänd** | `de81edffc1ceee549b3e513586b5351d8c2b47024c35201a0b61e6855a91711c` |

Byggarens summor (de 16 första tecknen) stämmer för alla fyra. Bilderna läggs in under `client-gdx/src/test/resources/golden/macos-aarch64/` i en egen commit av typen `golden`. I ett eget prov med de fyra bilderna som referenser gick alla fyra jämförelserna igenom, också `lab-start.png`, som hoppas över i dag.

| Bild | Skäl |
|---|---|
| `lab.png` | Skeppet är en hel kontur mitt i bilden, 15 × 22 bildpunkter (x 630–644, rad 349–370), med nosen uppåt. Riktningen går att läsa ur själva skrovet. Fartpilen är ljus och har spets, och banprognosen fortsätter svagare till bildens överkant. Stoftet ligger bakom skeppet. Räckviddsringen syns som en båge till vänster. Alfa 255. |
| `lab-wide.png` | Ringen och pilen syns, 21 × 28 bildpunkter (x 261–281, rad 342–369). Pilen pekar ut ur ringen åt nosens håll. Fartpilen och banprognosen böjer av mot planeten. Bilden visar planeten utan stjärnor i, stenen, portens väggar, räckviddsringar och banans kant (innerlinjen i kolumn 12). Kameran har stannat vid banans vänsterkant som förut, så skeppet står i x 271 och inte i mitten. Se N14. Alfa 255. |
| `lab-screen.png` | Panelen ryms. Mätraderna ligger på rad 16–83 och "W/S väljer, A/D ändrar" på rad 125–137. Sedan kommer 24 namn och värden på rad 160–584 och "(13 till nedanför)" på rad 592–605. Hjälpraden ligger på rad 687–701, så 81 rader är tomma emellan. Namnen står i x 16–175 och värdena börjar i x 226. All text är hel och läsbar. Skeppet är detsamma som i `lab.png`. Alfa 255. |
| `lab-start.png` | Samma bild som den jag godkände i `1974bc3`, med ett tillägg: "LANDAT" står sist på första mätraden (x 260–313, rad 16–26). Ringen och pilen är 20 × 29 bildpunkter, och gravitationspilen går rakt ned i planeten i kropparnas färg. Planetens kant ligger i x 485–794 och dess nedersta rad är 673, som förut. Hjälpraden är hel. Alfa 255. |

### B1–B4

| Brist | Besked | Kort |
|---|---|---|
| B1. Panelen når ut ur bilden | **Åtgärdad** | 26 rader i stället för 36. Den sista slutar på rad 605, och hjälpraden börjar på rad 687. |
| B2. Explosionstestet går igenom utan front | **Åtgärdad** | Testet föll när bilden med front byttes mot bilden utan front. Kvar finns en svag kontroll (N11). |
| B3. Föremålstestet går igenom utan föremål | **Åtgärdad** | Testet föll utan föremål och med föremålet flyttat åt sidan. |
| B4. Toleransen märker inte att ringen och skeppet försvinner | **Åtgärdad** | Gränsen är nu 46 bildpunkter. Varje prövad ändring fångades, också den minsta på 67. |

**B1.** `LabHud.java` rad 76–104: högst 24 värden visas. Det blir alltid 26 rader, eftersom raden ovanför och raden nedanför finns med också när de är tomma. `ControlsAndPanelTest` rad 110–135 kräver 26 rader när det första värdet är valt och efter 30 steg nedåt. Bildtestet `measurementsAndTheTuningPanelAreDrawnOnTopOfTheLab` räknar fortfarande bara till rad 500. Det gick igenom när jag suddade ut den sista panelraden, men referensjämförelsen föll då med 601 avvikande bildpunkter. Från och med referensbilden vaktas panelens nederkant alltså av jämförelsen. Den rullade panelen syns inte i någon bild (N13), och vid låg fönsterhöjd kan krocken komma tillbaka (N12).

**B2.** Ritprovet ritar samma ögonblick med och utan front (`RenderProbe.java` rad 314–321). Mätt mellan bilderna:
- 1 113 bildpunkter skiljer i om de lyser eller inte, samma tal som frontens egen verkan i mitt prov förra gången.
- 2 743 bildpunkter skiljer mer än 8 nivåer, alla inom x 478–805 och rad 103–420.

Det riktiga testet föll i två prov:
- `lab-blast.png` utbytt mot `lab-blast-flat.png`: "pixels that the front changed: 0".
- Bilden utan front flyttad en bildpunkt i sidled och använd som bilden med front: "the change is local: 1260 by 700".

**B3.** Bilden före och bilden efter ligger två bildrutor isär. Med de riktiga bilderna räknar testet 9 grå bildpunkter i kolumnen ovanför skeppet före och 57 efter. Vid sidorna räknar det 109 före och 108 efter, och gränsen där är 6. Det riktiga testet föll i tre prov:
- `lab-object.png` utbytt mot `lab-object-before.png`: "6 before, 6 after".
- Båda bilderna lika med `lab-object.png`: "54 before, 54 after".
- Föremålet flyttat 200 bildpunkter åt vänster: "6 before, 6 after".

Föremålet syns i bilden som en grå ring, cirka 14 bildpunkter tvärs över, på banprognosens linje rakt ovanför nosen.

**B4.** `FlightLabRenderTest.java` rad 63–70: gränsen är 0,00005. Det tillåter högst 46 avvikande bildpunkter. `lab-start.png` jämförs på rad 84–88, och testet hoppas över eftersom referensen saknas. Jag prövade med de nya bilderna som referenser och det riktiga testet. Jag ändrade bara de bildpunkter som har skeppets färg och lät skenet runt dem vara kvar, så talen är lägsta värden:

| Ändring | Avvikande bildpunkter | Fångas vid 46? |
|---|---|---|
| Ring, pil och skrov borta ur `lab-wide.png` | 100 | Ja |
| Ring, pil och skrov borta ur `lab-start.png` | 102 | Ja |
| Skeppet flyttat en bildpunkt nedåt i `lab.png` | 70 | Ja |
| Skeppet flyttat en bildpunkt åt höger i `lab.png` | 104 | Ja |
| Skeppet borta ur `lab.png` | 67 | Ja |
| Skeppet borta ur `lab-screen.png` | 67 | Ja |
| "LANDAT" borta ur `lab-start.png` | 308 | Ja |
| Sista panelraden borta ur `lab-screen.png` | 601 | Ja |

Bilderna är bit för bit lika i tre körningar av tre.

### Den närmare kameran

- **`lab.png`.** Skeppet är 15 × 22 bildpunkter mot 12 × 17 förut, alltså 1,29 gånger större. Räckviddsringens vänstraste punkt har flyttat från x 265 till x 157.
  - Uträknat ur `AutoZoom.java` rad 85–109: (300 + 258,4 · 0,3) · 1,15 = 434 e från mitten till överkanten. Det ger 360 / 434 · 2,0 = 1,66 bildpunkter per e, mot 1,304 förut.
  - Uppmätt ur ringen: cirka 1,68.
  - Farten syns alltså i zoomen. Utan farttillägget hade zoomen blivit 2,09.
- **`lab-wide.png`.** Planetens radie är 63 bildpunkter mot 49 förut, alltså cirka 0,21 bildpunkter per e mot 0,163.
- **`lab-start.png`.** Ingen ändring. Här bestämmer planeten zoomen.
- **Frysta data.** Bildprovets frysta filer under `probe/` och `probe-start/` är bit för bit desamma som vid W1-grinden (`9d4a5ed`). Gäller avstämning, bana och skepp. `TuningV1ToV2` fyller i de nya värdena ur tal i koden, inte ur den levererade filen. Bilderna ändras alltså inte när `assets/data/tuning.json` stäms om.

### Färger och text

- **Färger.** Mätt i dag: av de lysande färgade bildpunkterna (summa över 150, minst 24 nivåer mellan starkaste och svagaste kanal) ligger alla utom några få inom 10° i färgton från en grundfärg i `Palette.java`:

  | Bild | Färgade bildpunkter | Mer än 10° från en grundfärg |
  |---|---|---|
  | `lab.png` | 1 025 | 11 |
  | `lab-wide.png` | 2 168 | 7 |
  | `lab-screen.png` | 16 489 | 11 |
  | `lab-start.png` | 2 091 | 9 |

  Undantagen ligger där två grundfärger korsar varandra. Det är den ljusa fartpilen över det gröna skrovet eller ringen, den bruna gravitationspilen i skrovets gröna sken, den gröna ringen över planetens kant och låga över glöd. Ingen ny färg ritas.
- **Text.** Hel och inom bild i båda bilderna med gränssnitt. "e/s2" i stället för "e/s²" är avsiktligt: teckensnittet saknar tecknet (`TextPainter.java` rad 58). Räckviddsringen och några stjärnor syns svagt bakom panelens och hjälpradens text. Texten ligger ovanpå och går att läsa.

### Nya fynd

| Fynd | Allvar |
|---|---|
| N11. Explosionstestets sista kontroll är tom, och gränsen för "lokal" är vid | Notering |
| N12. Panelen ryms bara från ungefär 640 bildpunkters höjd | Notering |
| N13. Ingen bild visar panelen rullad eller slungraden | Notering |
| N14. `lab-wide.png` är inte längre en översiktsbild | Notering |

#### N11. Explosionstestets sista kontroll är tom, och gränsen för "lokal" är vid (Notering)

- **Vad:**
  - Testets sista rad, `assertEquals(bent.getWidth(), flat.getWidth())`, prövar bara att bilderna är lika breda. Kommentaren över den (rad 426–427) säger mer än raden prövar.
  - Ändringen ska rymmas i en ruta mindre än 700 × 700 bildpunkter. Den uppmätta ändringen är 328 × 318. En front med dubbel radie, eller en front på fel ställe, skulle gå igenom.
  - Bandet kring frontens radie, som jag föreslog i B2, prövas inte.
- **Var:** `FlightLabRenderTest.java` rad 421–428.
- **Varför:** Bristen var att testet gick igenom utan front, och det är rättat. Det som återstår är en svag kontroll och en kommentar som lovar för mycket.
- **Åtgärd:** Ta bort eller byt ut den tomma kontrollen. Kräv gärna att ändringen ligger i ett ringformat band kring explosionens mitt, när tryckvågen byggs om i W4.

#### N12. Panelen ryms bara från ungefär 640 bildpunkters höjd (Notering)

- **Vad:**
  - Texten växer med skärmen men krymper inte under 720 bildpunkter (`LabInterface.java` rad 41: `Math.max(1f, height / 720)`).
  - Panelens sista rad slutar därför alltid 605 bildpunkter från överkanten. Hjälpraden ligger 19–33 bildpunkter från nederkanten.
  - Uträknat: under ungefär 639 bildpunkters höjd krockar de igen.
- **Var:** `LabInterface.java` rad 41 och 50; `DesktopLauncher.java` rad 31, där fönstret är 1 280 × 720.
- **Varför:** Fönstret är 1 280 × 720 när spelet startar, och med `HdpiMode.Pixels` på en Retina-skärm är det 1 440 bildpunkter högt. Om fönstret går att göra lägre har jag inte prövat; att det går är antaget (libGDX standard). Panelen finns bara i utvecklingsläge.

#### N13. Ingen bild visar panelen rullad eller slungraden (Notering)

- **Vad:** Raden "(N till ovanför)" och raden "SLUNGA +N e/s (kropp)" finns inte i någon provbild. I `lab-screen.png` är det första värdet valt, och ingen provflygning får slungbonus.
- **Kontrollerat i koden, inte sett:**
  - Panelen har alltid 26 rader (`LabHud.java` rad 96–104).
  - Slungraden har alltid sin plats, tom när ingenting har hänt (`LabSession.java` rad 622). Panelen flyttar sig alltså inte när raden fylls.
  - Texten i raderna vaktas av `ControlsAndPanelTest`.
- **Varför:** En människa bör se båda i spel (se nedan).

#### N14. `lab-wide.png` är inte längre en översiktsbild (Notering)

- **Vad:** Med den närmare kameran ger zoomknappen i provet 0,21 bildpunkter per e mot 0,163.
  - Jätten, klippan och taket ligger nu utanför bilden. Av jätten syns bara räckviddsringen.
  - Bilden visar fortfarande ringläget, hemplaneten, stenen, portens väggar och banans kant.
- **Var:** `RenderProbe.java` rad 283–288 (216 bildrutor med zoomknappen).
- **Varför:** Referensbilden vaktar fortfarande det viktigaste: ringen, stjärnorna bakom en kropp, väggar och räckviddsringar. Klippans och takets spetsar vaktas inte längre av någon bild. Om bilden ska visa hela området behöver provet zooma ut längre.

### Äldre noteringar

- **Kvarstår, sett i dag:**
  - N1: fartpilen och banprognosen i `lab.png`.
  - N3: gravitationspilen är en brun fläck inuti skrovet i `lab.png`.
  - N4: ringen i `lab-blast.png` är hoptryckt till 12 × 36 bildpunkter.
  - N5: `lab-blast.png` ritas utan text.
  - N6: provets `camera.zoom` är 2,0, och panelen visar 2.000.
  - N7: kolumn 0 är svart, och banans innerlinje ligger i kolumn 12 i `lab-wide.png`.
  - N9: "ALLVARLIG: Flyglabbet kan inte startas" med stackspår står i utskriften från varje lyckad körning.
- **Inte omprövade:** N2 och N8.
- **Uppskjuten:** N10 till W3-grinden genom ADR 0020.

### Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun` tre gånger, alla med slutkod 0 och `BUILD SUCCESSFUL`.
  - Uppgiften `renderProbe` kördes alla tre gångerna. `lab.png` skrevs 23:16:03 i första körningen och 23:16:25 i tredje.
  - Alla 17 PNG-filer fick samma SHA-256 alla tre gångerna.
  - Alfa är 255 i varje bildpunkt i alla 17.
- `./gradlew :client-gdx:renderTest`: 26 tester. 22 gick igenom, 3 föll och 1 hoppades över.
  - De tre som föll är som väntat referensjämförelserna för `lab.png` (10 353 avvikande bildpunkter), `lab-wide.png` (49 619) och `lab-screen.png` (40 044).
  - Den som hoppades över är `theFirstViewOfTheGameMatchesItsReference`, eftersom referensen saknas.
  - `RenderChainTest` gick igenom, 10 av 10.
  - Bildernas summor var desamma efter testet.
- De riktiga testmetoderna, alltså de kompilerade klasserna i `client-gdx/build/classes/java/test`, mot kopior av bilderna utanför repot. Referenserna var de nya bilderna. Kontrollkörning: alla 14 bildtester i `FlightLabRenderTest` gick igenom. Därefter fallen under B2, B3 och B4 ovan.

**Mätt:** skeppets mått, panelens och hjälpradens rader, planetens och ringens läge, färgtoner, bildskillnader. Allt med egna små program utanför repot.

**Tittat på:** `lab.png`, `lab-wide.png`, `lab-screen.png`, `lab-start.png`, `lab-object-before.png`, `lab-object.png`, `lab-blast.png` och `lab-blast-flat.png`, med förstoringar av skeppet, föremålet, mätraderna och panelens nederkant.

**Läst:**

- `git diff 1974bc3..b2d8862` för `client-core/src/main`, `client-gdx` och `assets`.
- `RenderProbe.java`, `FlightLabRenderTest.java`, `RenderChainTest.java` (rad 1–81), `ImageDiff.java`, `LabInterface.java`, `AutoZoom.java`, `TuningV1ToV2.java`.
- Ändringen i `ControlsAndPanelTest.java`.
- ADR 0006, 0014 (rad 45) och 0020.
- Kraven FX_R08.10, FX_R14.19 och FX_R16.11.

**Inte gjort:** `./gradlew run` och `./gradlew check`. Jag har inte sett fönstret eller någon rörelse. Jag har inte ritat några egna bilder i den här omgången; alla bilder kommer från ritprovet. Inga filer i repot är ändrade utom den här rapporten. Inga bilder är kopierade till referenskatalogen. Inga commits.

### Vad en människa behöver se i rörelse

1. Den närmare kameran och farttillägget: hur zoomen följer gas och inbromsning, och om skeppet är lagom stort med programmets faktor 1,0 (N6).
2. Den nya trånga gången, 140 e bred, till vänster om startplaneten. Den finns inte i någon provbild, eftersom provet använder banan från W1.
3. Panelen när man bläddrar med W/S förbi mitten och till sista raden: att raderna "till ovanför" och "till nedanför" stämmer och att den valda raden alltid syns (N13).
4. "LANDAT" när skeppet landar och när det lyfter igen.
5. Slungraden: att den kommer när knuffen kommer och försvinner efter fyra sekunder (N13).
6. Kvar från första granskningen: punkt 2–6 och 8.
