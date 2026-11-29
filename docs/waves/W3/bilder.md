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
