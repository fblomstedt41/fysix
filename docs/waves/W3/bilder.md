# Bildgranskning W3

## `lab-screen.png` efter `weapon.selfHitDelay`, 2026-11-30, commit 0257647

Granskare: `bildgranskare`. Plattform: macOS, Apple M1 (`macos-aarch64`). Commit `0257647`. `git status` var tomt när granskningen började. Under granskningen ändrades arbetskatalogen av någon annan (se N1).

**Omdöme: 0 Hinder, 0 Brister, 2 Noteringar. `lab-screen.png` godkänns som referensbild.**

### Besked om referensbilder

| Bild | Besked | SHA-256 |
|---|---|---|
| `lab-screen.png`, "(14 till nedanför)" | **Godkänd** | `103c241880162367f396c4ef758557b24e5f78d74cf3ebb74e37940cef87bf65` |
| `lab-screen.png`, "(19 till nedanför)" | **Godkänd på villkor** (N1) | `be6a9ff1f60ba679c4c1aef3950993aed5c65652619676478e319d0e76f76fc4` |

| Bild | Skäl |
|---|---|
| `lab-screen.png` (`103c…`) | Bilden är densamma som den referens jag godkände i W2 (`8ddff482…`) utom på en plats. Där står "(14 till nedanför)" i stället för "(13 till nedanför)". 78 bildpunkter skiljer, alla i x 41–48, rad 592–603. Det är ental-siffran i raden under panelen. Siffran är en hel och läsbar "4" i panelens gula färg. Raden har samma läge som förut, x 29–201 och rad 592–605. Alla andra 921 522 bildpunkter är bit för bit lika. Alfa är 255 överallt. Talet stämmer: ritprovet läser avstämningsfilen i format 1 (18 värden). `TuningV1ToV2` lägger till 19 värden och `TuningV2ToV3` ett. Det blir 38 värden, varav 24 visas och 14 ligger nedanför. Det nya värdet hamnar sist och syns inte i bilden. Det som godkändes i W2 gäller därför också här: text, panel, hjälprad, skepp och färger. |
| `lab-screen.png` (`be6a…`) | Ritad ur arbetskatalogen kl. 00:19, med ändringar som inte var committade. Den skiljer sig på samma sätt från referensen och bara där: "(19 till nedanför)", 63 bildpunkter i x 41–48, rad 592–603. Talet stämmer: om `TuningV2ToV3` lägger till sex värden blir det 43 värden, varav 24 visas och 19 ligger nedanför. |

**Hur bilden ska läggas in.** Lägg in den bild som den committade koden ritar, i en egen commit av typen `golden`. Bildens SHA-256 ska vara exakt en av de två ovan. Bilden `103c…` hör till koden i `0257647`. Om de fem nya värdena i `TuningV2ToV3` committas först, ritar koden `be6a…` och då är det den bilden som ska in. Får bilden någon annan summa ska den granskas igen.

### Fynd

| Fynd | Allvar |
|---|---|
| N1. Arbetskatalogen ändrades under granskningen, och bilden ändrades med den | Notering |
| N2. En ändrad siffra fångas med liten marginal | Notering |

#### N1. Arbetskatalogen ändrades under granskningen, och bilden ändrades med den (Notering)

- **Vad:** `./gradlew :client-gdx:renderProbe --rerun` kördes två gånger (kl. 00:17:42 och 00:17:55). Båda gav `103c…`. Därefter körde jag `renderTest` (kl. 00:19:18). Då hade någon ändrat tio filer utan att committa dem, bland annat `assets/data/tuning.json` och `TuningV2ToV3.java`. Ändringen lägger till `damage.wallThreshold`, `damage.wallFactor`, `damage.shipThreshold`, `damage.shipFactor` och `ship.restitution` i migreringen. Testet ritade då `be6a…` med "(19 till nedanför)".
- **Var:** `format/src/main/java/net/force2dev/fysix2/format/internal/TuningV2ToV3.java` rad 13–22 i arbetskatalogen.
- **Varför:** Lägg in `103c…` som referens och committa sedan de fem värdena: då faller referensjämförelsen igen, med 73 bildpunkter. ~~I `0257647` innehåller den levererade filen de fem värdena, men ritprovets migrerade fil saknar dem. Därför visar panelen 38 rader där spelet har 43.~~ Det här var fel; se rättelsen i andra omgången. Att rättelsen kommer i nästa commit är antaget.
- **Åtgärd:** Rendera referensbilden från en ren arbetskatalog vid samma commit som den ska följa. Jämför summan med tabellen ovan.

#### N2. En ändrad siffra fångas med liten marginal (Notering)

- **Vad:** Jämförelsen räknar bildpunkter som skiljer mer än 8 nivåer (`RenderChainTest.java` rad 29). Den tillåter 46 sådana (`FlightLabRenderTest.java` rad 70). Uppmätt för en enda ändrad siffra i raden under panelen:

| Ändring | Över 8 nivåer |
|---|---|
| "13" till "14" | 74 |
| "13" till "19" | 52 |
| "14" till "19" | 73 |

- **Varför:** Varje ändring jag mätte fångas. "13" till "19" fångas dock med bara 6 bildpunkters marginal. Siffror med fler gemensamma streck kan antagligen hamna under gränsen, till exempel 3 och 8 eller 6 och 8. Det har jag inte prövat. Gränsen valdes för skepp, ringar och hela textrader (ADR 0020). Den är inte gjord för att vakta enskilda siffror. Panelens text vaktas av `ControlsAndPanelTest`.
- **Åtgärd:** Ingen nu. Bör ett tal i bilden vaktas, gör det med ett test på texten och inte med jämförelsen.

### Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun` två gånger, båda med slutkod 0. Båda gångerna fick `lab-screen.png` summan `103c…`, samma som byggarens bild. De övriga sex referensbilderna har samma summa i ritprovet som i referenskatalogen: `chain.png`, `screen.png`, `world.png`, `lab.png`, `lab-wide.png` och `lab-start.png`. Utskriften innehåller fortfarande "ALLVARLIG: Flyglabbet kan inte startas" från felskärmens bild (W2 N9).
- `./gradlew :client-gdx:renderTest` (på den ändrade arbetskatalogen, se N1): 26 tester, 1 fallerade: `theLabScreenWithMeasurementsAndPanelMatchesItsReference`, med 52 avvikande bildpunkter. `RenderChainTest` gick igenom, 10 av 10.
- Ett eget jämförelseprogram i Java, utanför repot. Det mätte alla bildpunkter mellan referensen och de två nya bilderna, gränsrutan, alfa, radens utsträckning och antalet bildpunkter över 8 nivåer.

**Tittat på:** referensen och den nya bilden i hel storlek, byggarens förstoring av siffran, och en egen fyrdubbel förstoring av panelens två nedersta rader i alla tre bilderna.

**Läst:** `git show 0257647` för `assets/data/tuning.json` och `TuningV2ToV3.java`; `TuningV1ToV2.java` (rad 15–40); `LabTuning.java` (rad 129–145); ritprovets `probe/data/tuning.json`. Ändringen i `FlightLabRenderTest.java` sedan `49ab87b`, där W2:s N11 är åtgärdad. `RenderChainTest.java` (rad 29 och 72–78) och `ImageDiff.java`.

**Inte gjort:** Jag har inte kört `./gradlew run` eller `./gradlew check` och inte sett fönstret. Jag har inte prövat att de riktiga testerna går igenom med den nya bilden som referens. Med `103c…` som referens är bilden från `0257647` bit för bit lika med referensen, så jämförelsen ger 0. Jag har inte ändrat några filer i repot utom den här rapporten. Jag har inte kopierat några bilder till referenskatalogen och inte gjort några commits.

### Vad en människa behöver se i rörelse

Inget nytt. Från W2 gäller fortfarande att panelen bör ses när man bläddrar med W/S till sista raden. Enligt koden (`LabTuning.java` rad 132), inte sett, följer raderna i spelet ordningen i `assets/data/tuning.json`, så `weapon.selfHitDelay` står där efter `landing.maxSlide`. Hos ritprovet står den sist.

## Andra omgången: `lab-screen.png` vid commit 382ec27, 2026-11-30

Granskare: `bildgranskare`. Plattform: macOS, Apple M1 (`macos-aarch64`). Commit `382ec27`. `git status` var tomt före och efter mina tre körningar. Därefter ändrade någon annan tre filer under `sim/`. De ingår inte i granskningen.

**Omdöme: 0 Hinder, 0 Brister, inga nya Noteringar. `lab-screen.png` med SHA-256 `b3b1e0f8f79947677eb33a976c1dd2cba71cd8c3a860df755c51ed0b735a45fe` godkänns som referensbild.** De två summorna från första omgången (`103c…` och `be6a…`) gäller inte längre. Ingen av dem ska läggas in.

| Bild | Besked | SHA-256 |
|---|---|---|
| `lab-screen.png`, "(24 till nedanför)" | **Godkänd** | `b3b1e0f8f79947677eb33a976c1dd2cba71cd8c3a860df755c51ed0b735a45fe` |

**Skäl:**

- **Bara de två siffrorna har ändrats.** Bilden är bit för bit lika med referensen `8ddff482…` utom i x 33–48, rad 592–603. Där står "24" i stället för "13". 132 bildpunkter skiljer. 128 av dem skiljer mer än 8 nivåer, och gränsen är 46.
- **Texten är hel.** Båda siffrorna är hela och läsbara, i panelens gula färg. Raden ligger kvar i x 29–201, rad 592–605. Alfa är 255 överallt.
- **Talet stämmer.** Ritprovet läser 18 värden ur sin fil. `TuningV1ToV2` lägger till 19 och `TuningV2ToV3` lägger nu till 11. Det blir 48 rader, varav 24 visas och 24 ligger nedanför.
- **Spelet har samma antal.** Den levererade `assets/data/tuning.json` har också 48 värden vid `382ec27`.
- **Ingen ny rad syns.** De nya raderna ligger alla nedanför fönstret, så bedömningen från W2 gäller fortfarande.

**Rättelse till N1.** Jag skrev att den levererade filen i `0257647` hade de fem skadevärdena. Det var fel. Jag läste filen i arbetskatalogen efter att den hade ändrats. Enligt `git show 0257647:assets/data/tuning.json` hade filen 38 värden, lika många som ritprovets panel. Resten av N1 gäller som historik. Från och med `382ec27` är det löst: summan ovan är ritad från en ren arbetskatalog vid samma commit.

**Kontrollerat:**

- `./gradlew :client-gdx:renderProbe --rerun` två gånger på ren arbetskatalog vid `382ec27`, båda med slutkod 0. Båda gav `b3b1e0f8…`, och filen är byte för byte lika med `lab-screen-382ec27.png` som jag fick från samordnaren. De övriga sex referensbilderna har samma summa i ritprovet som i referenskatalogen.
- `./gradlew :client-gdx:renderTest`: 26 tester. Bara `theLabScreenWithMeasurementsAndPanelMatchesItsReference` föll, med `differingPixels=128`. `RenderChainTest` gick igenom, 10 av 10.
- Med mitt eget jämförelseprogram mätte jag alla bildpunkter, gränsrutan, alfa och radens utsträckning. Jag tittade på hela bilden, samordnarens förstoring och en egen fyrdubbel förstoring av panelens två nedersta rader.
- Jag läste `TuningV2ToV3.java` (rad 13–27) och `git diff 0257647 382ec27` för `assets/data/tuning.json`. Inget under `client-gdx` eller i `client-core/src/main` har ändrats mellan commitarna.

**Inte gjort:** Jag har inte kört `check` eller `run`. Jag har inte ändrat några filer i repot utom den här rapporten, inte kopierat några bilder och inte gjort några commits.

## Tredje omgången: spelets fem skärmar vid commit 20788ee, 2026-11-30

Granskare: `bildgranskare`. Plattform: macOS, Apple M1 (`macos-aarch64`). Commit `20788ee`. `git status` var tomt före och efter mina körningar.

**Omdöme: 0 Hinder, 1 Brist, 6 Noteringar. Fyra bilder godkänns och `game-shared.png` avslås (B1).**

### Besked om referensbilder

| Bild | Besked | SHA-256 |
|---|---|---|
| `game-menu.png` | **Godkänd** | `e491a45ede34f264c4e4900d5eb6c37efe38fe63be430ee0934449d153bb0da2` |
| `game-setup.png` | **Godkänd** | `b2bd1ca98ba22d071d391a9da44f2060adc5b225ca59dc8050b3a8d34af68efd` |
| `game-split.png` | **Godkänd** | `5162ef4d79f65c05b42e9fd5bba0bd00adc8bdafb00284c8f412ea853f6bbf9b` |
| `game-pause.png` | **Godkänd** | `125f0677325e472051975b7eaa18d494004f4f54a2aedd2699853001e665a00c` |
| `game-shared.png` | **Avslås** | (`76ae9e6d…9bac`, för spårbarhet) |

Alla fem bilderna är 1 280 × 720 med alfa 255 i varje bildpunkt.

| Bild | Skäl |
|---|---|
| `game-menu.png` | Rubriken "Fysix 2" är 1,6 gånger förstorad och lite mjuk i kanterna, men läsbar. De fem raderna står i x 49–136, rad 89–171. "> Spela" är markerad i gult. "Editor" och "kommer i W5" är svagare än de andra raderna. Hjälpraden ligger i x 48–538, rad 672–685. Ingen text klipps och ingen text krockar med annan text (se N7). |
| `game-setup.png` | Uppställningen har 17 rader. Namnen står i x 49–206 och värdena i x 308–443. Raderna för Spelare 3 och 4 visar "ingen", och deras "liv" och "skepp och utrustning" är svagare och saknar värde. Den sista raden, "Starta", slutar på rad 387. Allt är läsbart. |
| `game-split.png` | **Rutorna:** två rutor på 640 bildpunkter med en blå skiljelinje i x 638–642. Varje skepp står mitt i sin ruta, i (320, 358) och (960, 360). **Skeppen:** spelare 1 är en grön tom triangel och spelare 2 en gul triangel med en fylld prick i mitten. Spelarna skiljs alltså med både färg och form (FX_R14.19). Skrovet är cirka 14 bildpunkter långt, så ingen ring behövs. **Nosen (uträknat ur startpunkterna i `tvillingarna.json`):** spelare 1 pekar −29° (startvärde −30°) och spelare 2 151° (startvärde 150°). **Räckviddsringarna** är de svaga bågarna. De ligger på den sida där kropparna är, 183 bildpunkter från skepp 1, vilket stämmer med 159 e utanför räckvidden. **HUD:** fem rader i spelarens färg uppe till vänster i varje ruta, hela och läsbara. |
| `game-pause.png` | Världen är bit för bit densamma som i `game-split.png`. Det som skiljer ligger bara i HUD-rutorna, som är borta, och där menyns text står. Menyn är "Paus", "> Fortsätt" och "Avbryt matchen", med hjälpraden längst ned. Ingen HUD ritas under menyn. En svag räckviddsring går genom ordet "vänster" i hjälpraden, men texten är läsbar. |
| `game-shared.png` | En ruta utan skiljelinje. Bilden stämmer med `grottan.json` (uträknat). Skalan är 0,178 bildpunkter per e, vilket är skeppens spridning på 6 000 e plus 20 %. Ramen ligger i x 17 och 1 262, pelaren i x 604–675 med överkant i rad 453 och hyllan i rad 222–240. Skeppen står i x 106 och 1 173, rad 675: startpunkten y 300 efter 1,5 s fritt fall i 40 e/s². Det stämmer med "Fart 61". Båda HUD-rutorna är hela, en i vardera övre hörnet. **Avslås** eftersom ringen saknar riktningspil (B1). Ny bild efter rättning. |

### Fynd

| Fynd | Allvar |
|---|---|
| B1. I spelet saknar ringen kring ett litet skepp riktningspil | Brist |
| N3. I ringläget skiljer märkena spelarna med bara två eller tre bildpunkter | Notering |
| N4. Banprognosen går rakt genom golvet | Notering |
| N5. I den gemensamma rutan ligger HUD:en ovanpå banans ram | Notering |
| N6. Skiljelinjen har samma färg som väggarna | Notering |
| N7. Två texter i menyerna | Notering |
| N8. Spelbildtesterna rapporteras som överhoppade tills referenserna finns | Notering |

#### B1. I spelet saknar ringen kring ett litet skepp riktningspil (Brist)

- **Vad:** I `game-shared.png` är skeppen så små att de ritas med ring. Ringen är 21 bildpunkter tvärs över (rad 664–684), men det finns ingen pil. Ovanför ringen syns bara en bildpunkt, i rad 664, och den hör till ringens kant. Skrovet är 5 × 7 bildpunkter. Flyglabbet ritar pilen: i `lab-start.png` går den 9 rader ut ur ringen, rad 341–349.
- **Var:** `GameScene.java` rad 120–123 ritar bara ringen (`DrawList.Disc`). Flyglabbets `SceneBuilder.java` rad 143–158 ritar ringen och pilen.
- **Varför:** FX_R08.10 kräver "en ring med riktningspil" när skeppet är mindre än 12 bildpunkter. Kravet är `klar`, men bara flyglabbet uppfyller det och bara flyglabbet testas (`LabSessionTest`). I spelet är det här det vanliga läget i en gemensam ruta, och nosens håll ska då läsas ur ett skrov på 5 × 7 bildpunkter.
- **Åtgärd:** Rita pilen i spelarens färg också i `GameScene`. Lägg till ett test som visar pilen i spelet. Ny `game-shared.png` till granskning.

#### N3. I ringläget skiljer märkena spelarna med bara två eller tre bildpunkter (Notering)

- **Vad:** I `game-shared.png` är båda skroven 5 × 7 bildpunkter. Spelare 2:s prick fyller två till tre bildpunkter inuti skrovet (rad 674–675). Spelare 1:s skrov är tomt. I `game-split.png` syns pricken tydligt.
- **Varför:** FX_R14.19 kräver både färg och form. Grönt och gult är det par som är svårast att skilja för den som är rödgrönt färgblind. I ringläget bär då formen nästan ingenting. Ringarna har samma form för alla spelare.
- **Åtgärd:** Bedöms av en människa i spel. Ett sätt är att låta märket synas på ringen också, till exempel som pricken på ringens kant eller som ett streck över den.

#### N4. Banprognosen går rakt genom golvet (Notering)

- **Vad:** I `game-shared.png` går båda skeppens banprognos rakt ned genom golvets överkant i rad 702 och vidare till bildens underkant.
- **Var:** `WorldView.java` rad 174: banan blir kortare "when it runs into a body", men stannar inte vid väggar.
- **Varför:** Linjen visar en väg genom en vägg. Det har inte syns förut, eftersom ingen bild i flyglabbet har en vägg i banprognosens väg. FX_R12.03 (W6) kommer att behöva prognosen mot väggar.

#### N5. I den gemensamma rutan ligger HUD:en ovanpå banans ram (Notering)

- **Vad:** Spelare 1:s HUD börjar i x 14. Ramens linjer ligger i x 17 och 35 och går genom de första bokstäverna i alla fem rader. Texten går att läsa.
- **Varför:** Kameran stannar vid banans kant, så ramen hamnar ofta under HUD:en i hörnen. Om det stör bedöms i spel.

#### N6. Skiljelinjen har samma färg som väggarna (Notering)

- **Vad:** `PaneDividers.java` rad 36 ritar skiljelinjen i `Palette.WALL`. ADR 0033 säger "en blå linje", så det är avsiktligt.
- **Varför:** I en delad duell på en bana med väggar kan skiljelinjen se ut som en vägg. Ingen bild visar det läget (Grottan visas bara i en gemensam ruta).

#### N7. Två texter i menyerna (Notering)

- "kommer i W5" (`GameFlow.java` rad 362) visar planens vågnamn för spelaren.
- Hjälpraden (`GameFlow.java` rad 42) är densamma i alla menyer. I pausmenyn står därför "vänster och höger ändrar", fast inget där går att ändra.

#### N8. Spelbildtesterna rapporteras som överhoppade tills referenserna finns (Notering)

- **Vad:** `renderTest` vid `20788ee` gav 30 tester, varav 4 hoppades över. Det är alla fyra i `GameRenderTest`.
- **Var:** Färgräkningarna körs före jämförelsen, men testet räknas som överhoppat när referensen saknas.
- **Varför:** `aSharedDuelShowsBothPlayersInTheirColoursInOnePane` förblir överhoppat tills en ny `game-shared.png` är godkänd. FX_R08.12 och FX_R16.01 är `klar`, och testerna som visar dem syns i dag som överhoppade. Det här hör till `kravrevisor`.

### Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun` två gånger på ren arbetskatalog vid `20788ee`, båda med slutkod 0.
  - De fem spelbilderna fick båda gångerna samma summor som samordnarens.
  - De sju referensbilderna har samma summa i ritprovet som i referenskatalogen, också `lab-screen.png` (`b3b1e0f8…`, inlagd i `20d8f8d`).
- `./gradlew :client-gdx:renderTest`: 30 tester. 26 gick igenom, 0 föll och 4 hoppades över (N8).

**Mätt:** med egna små program utanför repot.

- Förstoringar och bildpunktsrutnät av båda skeppen i båda duellerna, ringarna, HUD-hörnen, menyernas text och pausmenyns hjälprad.
- Bildpunkt för bildpunkt mellan `game-split.png` och `game-pause.png`.
- Alfa i alla fem bilderna.

**Läst:**

- ADR 0031 och 0033.
- `GameRenderTest.java`.
- Ritprovets nya del i `RenderProbe.java`.
- `Game.java` rad 100–158: provet ritar på samma sätt som programmet, med textstorlek 1,0 som i den levererade `settings.json`.
- `HudPainter.java`, `MenuPainter.java` och `PaneDividers.java`.
- `GameScene.java` rad 36–140 och `GameView.java` rad 320–352.
- `SceneBuilder.java` rad 29–33 och 140–158.
- `tvillingarna.json` och `grottan.json`.
- Kraven FX_R08.10, FX_R08.12, FX_R14.19, FX_R16.01, FX_R16.03–16.05 och FX_R16.15.

**Inte gjort:** Jag har inte kört `check` eller `run`. Jag har inte sett fönstret, ingen rörelse, inget ljud och ingen handkontroll. Jag har inte ändrat några filer i repot utom den här rapporten, inte kopierat några bilder och inte gjort några commits.

### Vad en människa behöver se i spel

1. Om spelarna går att skilja åt i den gemensamma rutan när skeppen är små, också för den som är färgblind (N3). Detsamma efter rättningen av B1.
2. Om nosens håll går att läsa i ringläget, efter rättningen av B1.
3. Övergången mellan gemensam ruta och delad skärm vid gränsen. Bilden ska inte växla fram och tillbaka.
4. Om spelare 2:s gula skepp och skott går att skilja från avgasflammans gula, och spelare 4:s orange från glöden (ADR 0031). Ingen bild visar avgaser i en duell.
5. Om HUD:en går att läsa över väggar och ram (N5), och om skiljelinjen förväxlas med en vägg (N6).
6. Menyerna med tangentbord och handkontroll. Att "Editor" inte går att välja syns inte i en stillbild.

## Fjärde omgången: spelets fem skärmar vid commit 6509662, 2026-11-30

Granskare: `bildgranskare`. Plattform: macOS, Apple M1 (`macos-aarch64`). Commit `6509662`. `git status` var tomt före och efter mina körningar.

**Omdöme: B1 är åtgärdad, och så är N6 och N7. 0 Hinder, 0 Brister, inga nya fynd. Alla fem bilderna godkänns som referensbilder.**

### Besked om referensbilder

| Bild | Besked | SHA-256 |
|---|---|---|
| `game-menu.png` | **Godkänd** | `324c78ecb31246c189d4b0638629a6a3a994e059f5ed78f8f7c6e8bf40b0639a` |
| `game-setup.png` | **Godkänd** | `b2bd1ca98ba22d071d391a9da44f2060adc5b225ca59dc8050b3a8d34af68efd` |
| `game-split.png` | **Godkänd** | `f29fe13f7e3d46024f980c48b8325cbcea2d00e67d8e5682c18f9ccdc64daf56` |
| `game-pause.png` | **Godkänd** | `bbbc93f2133c531c92b93e4ca6f026d095ca29b468eb1ba6aebfcc3dee29d382` |
| `game-shared.png` | **Godkänd** | `77f1b35311a1c3d253fd8212203dc799e77a8f05007af5f7dfe64f18eecca778` |

De godkända summorna från tredje omgången för `game-menu.png`, `game-split.png` och `game-pause.png` gäller inte längre. Alla fem bilderna är 1 280 × 720 med alfa 255.

Jag jämförde bildpunkt för bildpunkt med bilderna från tredje omgången. Allt som skiljer ligger där rättningarna ska synas, och inget annat har ändrats:

| Bild | Skiljer | Var, och vad jag såg |
|---|---|---|
| `game-menu.png` | 2 591 | "kommer senare" (x 360–439, rad 120–159) och hjälpraden "Upp och ned väljer rad   Enter väljer" (x 200–559, rad 640–719). Texten är hel, svag och läsbar. |
| `game-setup.png` | 0 | Samma fil som jag godkände i tredje omgången. |
| `game-split.png` | 1 440 | Bara skiljelinjen, i x 639–640 hela vägen ned. Färgen är (103, 105, 114), ljusgrå. Den syns tydligt och kan inte tas för väggarnas blå. |
| `game-pause.png` | 3 622 | Skiljelinjen som ovan och hjälpraden "Upp och ned väljer rad   Enter väljer   Esc fortsätter". |
| `game-shared.png` | 324 | Två fläckar med 162 bildpunkter vardera, kring skeppen (x 80–119 och 1 160–1 199, rad 640–679). |

### B1 och noteringarna

- **B1, åtgärdad.** I `game-shared.png` har båda ringarna nu en pil i spelarens färg. Pilen pekar rakt upp, åt nosens håll (startvärde 90°), och går 9 rader ut ur ringen, rad 656–664. Det är samma längd som i flyglabbet (`lab-start.png`, rad 341–349).
  - Ändringen finns i `GameScene.java`.
  - Nytt test: `GameViewTest.aShipTooSmallToReadHasARingAndAnArrowInItsPlayersColour`. Det gick igenom i min körning, liksom de andra sju testerna i `GameViewTest`.
  - Testet kräver en öppen linje med fem punkter i varje spelares färg. Skrovet har fyra punkter, så det är pilen som räknas. Att testet faller utan pil har jag antagit, inte prövat.
- **N6, åtgärdad.** Skiljelinjen är ljusgrå. `GameRenderTest` letar nu efter grått. Färgen (103, 105, 114) uppfyller det nya villkoret.
- **N7, åtgärdad.** Huvudmenyn säger "kommer senare", och hjälpraderna i huvudmenyn och pausen nämner inte vänster och höger.
- **Kvar till grindrapporten:**
  - N3. Pilen har samma form för alla spelare, så i ringläget skiljer fortfarande bara pricken.
  - N4, N5 och N8. N8 gäller fortfarande: `GameRenderTest` hoppas över, 4 av 4, tills referenserna ligger inne.

### Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun` två gånger på ren arbetskatalog vid `6509662`, båda med slutkod 0.
  - De fem spelbilderna fick båda gångerna samma summor som samordnarens.
  - De sju referensbilderna är oförändrade.
- `./gradlew :client-gdx:renderTest`: 30 tester. 26 gick igenom och 4 hoppades över.
- `./gradlew :client-core:test --tests '*GameViewTest*'`: 8 tester, alla gick igenom.

**Mätt:** med egna program utanför repot.

- Var bilderna skiljer sig från tredje omgångens.
- Skiljelinjens bildpunkter.
- Rutnät och förstoringar av båda skeppen med ring och pil.
- Alfa.

**Tittat på:** alla fem bilderna i hel storlek.

**Läst:** `git show 6509662` för `GameFlow.java`, `GameScene.java`, `PaneDividers.java`, `GameRenderTest.java`, `GameViewTest.java` och ADR 0031 och 0033. `SceneBuilder.addHeadedLine`. `git diff --stat 20788ee 6509662`, som visar att `caf260f` också ändrade `client-core`. I bilderna syns det bara som ovan; `game-setup.png` är oförändrad.

**Inte gjort:** Jag har inte kört `check` eller `run`. Jag har inte sett fönstret eller någon rörelse. Jag har inte ändrat några filer i repot utom den här rapporten, inte kopierat några bilder och inte gjort några commits.

### Vad en människa behöver se i spel

Samma som i tredje omgången, punkt 1–6. Punkt 2, nosens håll i ringläget, kan nu bedömas med pilen.

## Gate review at 974ce11 (2026-11-30)

Reviewer: `bildgranskare`. Platform: macOS, Apple M1 (`macos-aarch64`). Commit `974ce11`. `git status` was empty before and after my runs. This section is in English at the customer's request; the earlier sections stay as they were.

**Verdict: 0 Blockers, 0 Flaws, 4 new Notes (N9–N12). All twelve reference images still match what the code renders at `974ce11`, byte for byte. No reference image should change, so there is nothing to approve or reject.**

### The references

| Image | SHA-256 at `974ce11` | Same as the committed reference |
|---|---|---|
| `game-menu.png` | `324c78ecb31246c189d4b0638629a6a3a994e059f5ed78f8f7c6e8bf40b0639a` | yes |
| `game-setup.png` | `b2bd1ca98ba22d071d391a9da44f2060adc5b225ca59dc8050b3a8d34af68efd` | yes |
| `game-split.png` | `f29fe13f7e3d46024f980c48b8325cbcea2d00e67d8e5682c18f9ccdc64daf56` | yes |
| `game-pause.png` | `bbbc93f2133c531c92b93e4ca6f026d095ca29b468eb1ba6aebfcc3dee29d382` | yes |
| `game-shared.png` | `77f1b35311a1c3d253fd8212203dc799e77a8f05007af5f7dfe64f18eecca778` | yes |
| `lab-screen.png` | `b3b1e0f8f79947677eb33a976c1dd2cba71cd8c3a860df755c51ed0b735a45fe` | yes |

The other six references also match: `chain.png`, `screen.png`, `world.png`, `lab.png`, `lab-wide.png` and `lab-start.png`. All six images above are 1,280 × 720, with alpha 255 in every pixel.

**What the images show.** I looked at each one in full size:

- `game-menu.png`: the title "Fysix 2" and five rows, with "> Spela" in yellow. "Editor" and "kommer senare" are faint, and the help row is "Upp och ned väljer rad   Enter väljer". All text is whole and readable.
- `game-setup.png`: 17 rows. Players 3 and 4 are "ingen", and their sub-rows are faint and have no values. "Starta" is the last row.
- `game-split.png`: two panes with a light grey divider. Player 1 is a green hollow triangle and player 2 a yellow triangle with a dot, so the players differ in both colour and shape (FX_R14.19). Each pane has a five-line HUD in the player's colour, with the weapon line "Kanon (energi)".
- `game-pause.png`: the same world as `game-split.png`, without the HUDs. It shows "Paus", "> Fortsätt", "Avbryt matchen" and the help row with "Esc fortsätter".
- `game-shared.png`: one pane over Grottan. Both ships are in ring mode, each with an arrow in the player's colour pointing up, along the nose (FX_R08.10). I enlarged both 8×. There is a HUD in each upper corner, reading "Fart 61   Kanon (energi)".
- `lab-screen.png`: the measurements, the panel with 24 rows and "(24 till nedanför)", and the help row. The ship is drawn over its exhaust particles (FX_R14.17).
- `screen.png`: the magenta interface square is still undistorted over the distorted grid (FX_R14.03).

**Why nothing changed, although client code did.** I read `git diff dc3eca1 974ce11` for `client-core/src/main`, `client-gdx/src/main` and `desktop/.../Game.java`:

- **The weapon line** in `GameView` now comes from the weapon data. `assets/data/weapons/cannon.json` line 13 has `"ammoCost" : 0`, so it still reads "Kanon (energi)", the same text as before.
- **`lastShared`** (`GameView.java` lines 257–263) only acts when no ship is in play. No probe scene has that state.
- **`Palette`** changed only in its Javadoc.
- **The new check in `Starfield`** only acts when the zoom is zero, infinite or not a number.
- **Freeing pipelines on resize** is in `desktop`'s `Game.java`. The probe is in `client-gdx` and does not run it.

**The six simulation commits change nothing either.** I exported `6509662` with `git archive` into a scratch directory outside the repository and rendered the probe there. I compared all 22 probe images with those at `974ce11`, and all 22 are byte-identical. That includes the ten without a reference: `distorted.png`, `norings.png`, `lab-blast.png`, `lab-blast-flat.png`, `lab-dense.png`, `lab-failure.png`, `lab-liftoff.png`, `lab-object.png`, `lab-object-before.png` and `lab-start-dense.png`. The collision work reaches no probe image.

### Findings

| Finding | Severity |
|---|---|
| N9. The probe's log reports a silent sound port as broken sound | Note |
| N10. No image shows any of the client changes since `dc3eca1` | Note |
| N11. N3, N4 and N5 from the third round are still open | Note |
| N12. All game references will change when the game gets English text | Note |

N8 is resolved: `GameRenderTest` ran 4 tests out of 4, and none was skipped.

#### N9. The probe's log reports a silent sound port as broken sound (Note)

- **What:** each probe run at `974ce11` logs seven ERROR lines like "ALLVARLIG: ljud: menu-choose gick inte att spela: ljudsystemet gav ingen röst". They are for `menu-move`, `menu-choose`, `menu-back` and `engine`. At `6509662` the same run logged one ERROR line: the known lab failure (W2 N9).
- **Where:**
  - `AudioPort.java` lines 12–16: `SILENT`, "a port that plays nothing", returns −1.
  - Since `58466ee`, `AudioDirector.java` line 313 treats −1 as a failure, and line 339 logs it at ERROR.
  - The probe uses `SILENT` (`RenderProbe.java` line 387), and so does `GameSessionTest` (line 54).
- **Why it matters:** a port that is meant to be quiet is now reported as broken sound. The images are not affected. But the probe log and the test logs now carry false errors, which makes a real error harder to see. I searched `client-core/src/main`, `client-gdx/src/main` and `desktop/src/main` and found no use of `SILENT`, so the game's own log should not get these lines. That is checked by search only, not by running the game.
- **Action:** the builder decides. One way is to let `SILENT` return a voice number of 0 or more.

#### N10. No image shows any of the client changes since `dc3eca1` (Note)

- **What:** none of these appears in a probe image:
  - the weapon line for a weapon that uses ammunition, "(ammunition)";
  - the shared view when every ship is destroyed at once;
  - freeing pipelines when the window changes size;
  - the 1.5 s lock on the results screen;
  - the new check in the starfield.

  Each is reached only in play or through a window event. The probe also has no image of the results screen.
- **Where:** tests exist for two of them. I read the names only, not the bodies, and did not run them myself:
  - `GameViewTest.whenEveryShipIsDestroyedAtOnceTheSharedViewKeepsItsSize` (line 345);
  - `GameSessionTest.aPlayerStillFiringWhenTheMatchEndsDoesNotSkipTheResults` (line 311).

  No test contains the word "ammunition". `SmokeRun.java` lines 103–104 pass `resize` on to `Game`. I did not check whether the smoke run ever changes the window size.
- **Why it matters:** the images only show that these changes did not disturb the screens that are drawn. Whether they work on screen is for a human to see (points 7–9 below).

#### N11. N3, N4 and N5 from the third round are still open (Note)

I saw all three again in `game-shared.png` at `974ce11`:

- **N3:** in ring mode the two players differ only by a few pixels inside a 5 × 7 hull. The arrows have the same shape for both players.
- **N4:** both predicted paths still run straight down through the floor, which starts at row 702, to the bottom edge.
- **N5:** the frame lines at about x 17 and x 35 still run through the first letters of player 1's HUD. The text is still readable.

#### N12. All game references will change when the game gets English text (Note)

- **What:** all text on the game screens and the lab screen is Swedish. ADR 0030 line 17 says the language is Swedish "tills engelskan kommer i W5", and FX_R16.09 (W5, `planerad`) asks for Swedish and English.
- **Why it matters:** the customer has asked for English. When the menus, the HUD and the lab panel change language, all five game references and `lab-screen.png` will change and need a new review. Nothing needs to be done in W3.

### What I checked

**Run:**

- `./gradlew :client-gdx:renderProbe --rerun`, twice on a clean tree at `974ce11`. Both runs ended with exit code 0, and the 22 images got the same sums both times.
- `./gradlew :client-gdx:renderTest --rerun`: 30 tests, 0 failed, 0 skipped. The split is `FlightLabRenderTest` 16, `GameRenderTest` 4 and `RenderChainTest` 10.
- `./gradlew :client-gdx:renderProbe --rerun` at `6509662`, from the export outside the repository, with exit code 0. I compared all 22 images with those at `974ce11`.

**Measured:** with a small Java program of my own, outside the repository:

- the size and alpha of the six images above;
- 8× and 10× enlargements of both ships in `game-shared.png` and `game-split.png`;
- a 4× enlargement of player 1's HUD in `game-shared.png`.

**Looked at:** at full size, `game-menu.png`, `game-setup.png`, `game-split.png`, `game-pause.png`, `game-shared.png`, `lab-screen.png`, `screen.png` and `distorted.png`; and the enlargements.

**Read:**

- the client diff named above;
- `AudioPort.java`, and `AudioDirector.java` lines 280–345;
- `cannon.json`;
- in `RenderProbe.java`, the list of images and the place where `SILENT` is used;
- `RenderChainTest.java` line 128: `norings.png` equals `world.png` on purpose;
- the test names in `GameViewTest.java`;
- ADR 0030 line 17, and FX_R16.09.

### What I could not check

- **Motion, sound, gamepads and the window itself.** I did not run `./gradlew run`.
- **Screens with no image:** a window resize, fullscreen, the results screen, two ships destroyed at once, and a weapon that uses ammunition.
- **The collision work in play.** No probe image changed, so the images say nothing about it either way.
- **The full build.** I did not run `./gradlew check --rerun-tasks`; that it is green at `974ce11` is the coordinator's word. I ran the probe and `renderTest` myself.
- **Other platforms.** References exist only for `macos-aarch64`.
- **No changes.** I changed no file in the repository except this report, copied no images and made no commits.

### What a human must see in play

Still open from the third round:

1. Whether the players can be told apart in a shared pane when the ships are small, also by someone who is colour-blind (N3).
2. Whether the nose's direction can be read from the ring's arrow.
3. The switch between one shared pane and a split screen at its limit. It must not flip back and forth.
4. Whether player 2's yellow ship and shots stand out from the yellow exhaust flame, and player 4's orange from the glow (ADR 0031).
5. Whether the HUD stays readable over walls and the frame (N5).
6. The menus, with keyboard and with a gamepad.

New at this gate:

7. Two ships destroyed at once in a shared pane: the camera keeps its view and does not jump (`1ae9850`).
8. Resizing the window and switching to fullscreen during a split duel and in the lab: the picture stays whole, with no black, stretched or stale panes (`58466ee`).
9. The results screen after a match that ends while a player is firing: the fire key must not skip it in the first 1.5 s, and the text must be readable.
10. Ships pushing each other, ships against walls, and a ship landing on a stack (`b4aa996` to `974ce11`): the motion should look steady, with no shaking and no ship drawn inside a wall.

**Verdict in one line:** the images pass the gate. The twelve references match the code at `974ce11`, no reference needs to change, and nothing was up for approval.
