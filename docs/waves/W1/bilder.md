# Bildgranskning W1

Granskare: `bildgranskare`. Datum: 2026-11-28. Plattform: macOS, Apple M1 (`macos-aarch64`). Commit: `2845ef6`, arbetskatalogen utan ändringar i kod.

**Omdöme: 0 Hinder, 5 Brister, 12 Noteringar.**

Flyglabbets bilder visar det de ska: skeppet syns tydligt och dess riktning går att läsa vid programmets zoom, motorstoftet har tre färger och tonar bort, stjärnorna syns utan att störa, texten är hel och läsbar. Bristerna gäller stjärnor som syns genom planeten, och hur bilderna vaktas: referensjämförelsen som den är i dag skulle inte märka att skeppet försvann.

## Omdöme per bild

| Bild | Omdöme | Skäl |
|---|---|---|
| `build/render/lab.png` | **Godkänd** som referensbild | Skeppet är en hel kontur på 25 × 19 bildpunkter med nosen åt vänster och urtaget i aktern synligt. Stoftet går från vitgult närmast munstycket över rött till grått och blir svagare med åldern. Cirka 110 stjärnor i tre storlekar. Räckviddsringen syns som en svag båge till vänster. Rättvänd åt båda håll (uträknat, se nedan). Svart bakgrund utan skräp. Se B2 och B3 om testet runt bilden. |
| `build/render/lab-wide.png` | **Avslås** som referensbild | Stjärnorna syns genom planeten (B1). I övrigt rätt: planetens kant, räckviddsringen, väggen, stenen och skeppet ligger där uträkningen säger. Ny bild efter rättning. |
| `build/render/lab-screen.png` | **Avslås** som referensbild | Texten är sparad halvgenomskinlig, så filen visar inte det skärmen visar (B5). Bilden trycker dessutom varje avstämningsvärde och byts därför vid varje ändring i `tuning.json` (B3). Innehållet är i övrigt rätt: fyra mätrader, panelens två kolumner, tangenthjälp, inget klippt. |
| `build/render/lab-dense.png` | Inget referensärende | Samma bild som `lab.png` i dubbel storlek: skeppet 50 × 37 bildpunkter, linjer 2 bildpunkter breda, stoftkorn 8 × 8 mot 4 × 4, lika många korn och stjärnor. Skarpare, inte hårtunn. Glöden är smalare i förhållande till bilden (N6). |
| `build/render/lab-failure.png` | Inget referensärende | Begriplig: "Flyglabbet kan inte startas:", filens namn och fält, "Esc avslutar." i röd text på svart, inget annat på skärmen. Samma genomskinlighet som i B5. Se N11. |
| `build/render/world.png`, `chain.png`, `screen.png` | Stämmer med referenserna | Bit för bit lika med `golden/macos-aarch64/`. Samma kontrollsummor som godkändes i W0. |

Kontrollsumma (SHA-256) för den bild jag har godkänt. Commiten av typen `golden` ska lägga in just den:

| Bild | SHA-256 |
|---|---|
| `lab.png` | `97af1813005c5c3aba75d28396b8dcfc0877e13e520fc27b9f6e68adc8176df3` |

Godkännandet gäller bilden. Att lägga filen i referenskatalogen vaktar ingenting förrän ett test jämför mot den, och med dagens tolerans vaktar det för lite (B2).

De avslagna bildernas kontrollsummor, för spårbarhet: `lab-wide.png` `773d00a1…c0409`, `lab-screen.png` `06f78d72…a07a`.

## Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun` tre gånger. Alla fem flyglabbsbilderna fick samma kontrollsummor varje gång. Bilden är alltså upprepbar på den här datorn, trots slump i stoftet (fröet är fast) och trots text.
- `./gradlew :client-gdx:renderTest`: 16 tester, 16 godkända, 0 överhoppade (6 i `FlightLabRenderTest`, 10 i `RenderChainTest`, varav de tre referensjämförelserna från W0).
- Ett eget mätprogram utanför repot (Python) som läser PNG-filerna och räknar bildpunkter.
- Ett eget ritprov utanför repot (Java, mot projektets publika klasser och levererade datafiler) för vyer som ritprovet inte skriver: hela skärmen med panel i 2560 × 1440, 1920 × 1080 och 2560 × 1600; planetens kant, stenen och ett vägghörn vid programmets zoom; skeppet vid zoom 1 och 0,5. De bilderna ligger inte i repot och vaktas inte av något test. Där jag stöder mig på dem står "eget prov".

**Tittat på:** alla tio bilderna i `build/render/` i full storlek, och förstoringar (2–14 gånger) av skeppet i tre tätheter, stoftspåret, planeten, väggen, stenen, alla textrader och felskärmen.

**Mätt:**

| Vad | Resultat |
|---|---|
| Storlek | `lab`, `lab-wide`, `lab-screen`, `lab-failure` 1280 × 720; `lab-dense` 2560 × 1440. |
| Skeppet, `lab.png` | 66 bildpunkter i skeppets färg, x 622–646, rad 446–464, linjebredd 1. Nos i (622, 455). |
| Skeppet, `lab-dense.png` | 279 bildpunkter (4,23 gånger), x 1244–1293, rad 893–929, linjebredd 2. |
| Skeppet, `lab-wide.png` | 7 bildpunkter, x 638–640, rad 370–372. En grön prick. |
| Skeppet vid zoom 1 och 0,5 (eget prov) | 13 × 10 bildpunkter, pilformen går att läsa; 7 × 6, en klump utan läsbar riktning. |
| Rättvänd | Skeppets läge enligt simuleringen (eget prov): (1196,4; 4141,8), riktning 178,1°, fart (7,6; 190,9). Uträknat ska skeppets mitt ligga i (636, rad 455) med nosen i x 622: stämmer. Räckviddsringen ska korsa rad 100 i x 312 och rad 600 i x 246: stämmer på bildpunkten. I `lab-wide.png` ska väggens linjer ligga i x 340 och 355 och planeten till höger om och under skeppet: stämmer. En spegelvänd eller upp och ned-vänd bild hade inte stämt. |
| Stoft, `lab.png` | 406 vitgula, 519 röda bildpunkter; 40 röda och 26 grå korn om 4 × 4. De grå kornen går från 76 ned till 9 i ljushet, alltså till nästan osynligt. |
| Stjärnor, `lab.png` | Cirka 110: 41 om en bildpunkt, 22 om två, 46 om fyra. Lysande andel av bilden 0,28 %. |
| Räckviddsringen | En bildpunkt bred, färg (27, 21, 12) i `lab.png` och `lab-wide.png`; två bildpunkter (28, 22, 13) i `lab-dense.png`. |
| Planeten, `lab-wide.png` | Kant (237, 183, 103), en bildpunkt; fyllning (56, 43, 24); radie 75 bildpunkter kring (965, rad 407). |
| Färger (FX_R14.19) | Varje bildpunkt ljusare än 60 i alla fem bilderna ligger inom 11° i färgton från en av de sju grundfärgerna utom bakgrunden. De största avvikelserna är korn som överlappar och glödens kant. Bakgrunden är (0, 0, 0). |
| Text, `lab-screen.png` | All text inom x 16–521, rad 16–702. Namnkolumnen x 16–180, värdekolumnen x 226–284. 26 rader plus tangenthjälpen på rad 688–702. Skeppet kan som mest hamna 180 bildpunkter från mitten, alltså aldrig under texten. |
| Genomskinlighet | `lab.png`, `lab-wide.png`, `lab-dense.png`: alfa 255 överallt. `lab-screen.png`: 35 073 bildpunkter under 255, lägst 156. `lab-failure.png`: 4 386, lägst 157. |
| `lab-dense.png` mot `lab.png` | Nedskalad till hälften skiljer den sig i 980 bildpunkter med mer än 40 nivåer, 734 av dem i stoftspåret. Samma korn på samma platser; skillnaden är glödens bredd och en halv bildpunkts avrundning. |
| W0-bilderna | `world.png`, `chain.png`, `screen.png`: samma SHA-256 som referenserna. `timing.properties`: 0,682 ms per bildruta. |

**Läst:** `Palette.java`, `SceneBuilder.java`, `Starfield.java`, `Camera.java`, `CameraState.java`, `DrawList.java`, `Particles.java`, `LabHud.java`, `TuningPanel.java`, `DrawListPainter.java`, `TextPainter.java`, `LabInterface.java`, `RenderPipeline.java`, `WorldStage.java`, `glow.frag`, `DesktopLauncher.java`, `FlightLab.java`, `RenderProbe.java`, `FlightLabRenderTest.java`, `RenderChainTest.java`, `ImageDiff.java`, testnamnen i `client-core`, `docs/adr/0006`, `docs/waves/W1/omfang.md`.

**Inte gjort:** `./gradlew run` och `./gradlew check`. Jag har inte sett fönstret och ingen rörelse. Inga filer i repot är ändrade utom den här rapporten; inga bilder är kopierade till referenskatalogen; inga commits.

## Fynd

| Fynd | Allvar |
|---|---|
| B1. Stjärnorna syns genom planeter | Brist |
| B2. Referensjämförelsen skulle inte märka att skeppet försvann, och inget test jämför flyglabbets bilder | Brist |
| B3. Provets scen följer de levererade avstämningsvärdena | Brist |
| B4. Två tester lovar mer än de visar: stjärnor och kontur | Brist |
| B5. Bilderna med text sparas halvgenomskinliga | Brist |
| N1. Skeppet går inte att läsa under zoom 1, och zoomen har ingen undre gräns | Notering |
| N2. Räckviddsringen är mycket svag | Notering |
| N3. Stjärnor och räckviddsring lyser igenom texten | Notering |
| N4. Småsaker i textens form | Notering |
| N5. Ingen bild i repot visar gränssnittet på tät skärm | Notering |
| N6. Glöden följer inte skärmskalan | Notering |
| N7. Väggar är tomma konturer med skarvar; ingen provbild visar vägg eller kropp vid programmets zoom | Notering |
| N8. Mellanlagrets stjärnor får olika form; stoft och stjärnor har nästan samma färgton | Notering |
| N9. `Palette.BACKGROUND` används inte | Notering |
| N10. Småsaker i bildtesterna | Notering |
| N11. Felskärmen blandar språk och bryter inte rader | Notering |
| N12. Panelen har plats för ungefär tio värden till | Notering |

### B1. Stjärnorna syns genom planeter (Brist)

- **Vad:** Planetens yta ritas som en färgton på 18 % ovanpå stjärnorna. Stjärnorna behåller nästan hela sin ljushet inuti planeten.
- **Var:** `lab-wide.png`: (967–968, rad 360–361) med värdet (236, 229, 225) och (1004–1005, rad 448–449), samt två svagare i (913, rad 432) och (976, rad 416), alla inuti planetskivan. `SceneBuilder.java` rad 56. Eget prov vid programmets zoom, med kameran vid planetens kant: ett dussin stjärnor inuti den synliga delen av planeten.
- **Varför:** Stjärnorna är en fjärran bakgrund (FX_R14.09) och planeten en fast kropp som man krockar med och ska landa på. Med stjärnor i ytan ser den ut som färgat glas, och stjärnorna rör sig där inne i annan takt än planeten när kameran rör sig. Bilden skulle låsas som referens med felet i.
- **Förbehåll:** Det här är ett omdöme om utseende. Vill beställaren uttryckligen ha genomskinliga kroppar är `lab-wide.png` i övrigt rätt och kan godkännas vid omgranskning.
- **Åtgärd:** Täck stjärnorna under kroppens skiva innan färgtonen läggs på. `lab.png` påverkas inte; där syns ingen kropp.

### B2. Referensjämförelsen skulle inte märka att skeppet försvann (Brist)

- **Vad:** (1) Inget test jämför flyglabbets bilder mot referens; `FlightLabRenderTest` har ingen sådan jämförelse. En fil i referenskatalogen gör alltså ingenting i dag. (2) Med toleransen i `docs/adr/0006` (8 nivåer, 0,2 % av bildpunkterna, här 1 843 stycken) vaktar jämförelsen nästan ingenting i de här bilderna, eftersom de är svarta till över 99 %.
- **Mätt på `lab.png`:** bildpunkter som skiljer sig från svart med mer än 8 nivåer: skeppet med glöd 581 (0,063 %), alla stjärnor 1 163 (0,126 %), räckviddsringen 720 (0,078 %), stoftet 4 683 (0,51 %). Skeppet och alla stjärnor kan försvinna samtidigt (0,189 %) utan att jämförelsen faller. På `lab-wide.png`: skepp och stoft 324, stenen 86, räckviddsringen 1 299, var för sig under gränsen. På `lab-screen.png`: en hel mätrad 1 572 (0,17 %), en panelrad 841, ett värde cirka 300.
- **Var:** `RenderChainTest.java` rad 29–31 och 72–77; `FlightLabRenderTest.java` (ingen jämförelse); `docs/adr/0006` punkt 2.
- **Varför:** Syftet med referensbilden är att märka när bilden ändras. Det viktigaste i bilden, skeppet, är 0,007 % av den.
- **Åtgärd:** Lägg till jämförelsen för `lab.png`, med en gräns som passar bilden: ett antal bildpunkter i stället för en andel, eller jämförelse i rutor (skeppets ruta för sig). Bilderna är bit för bit lika mellan körningar på samma dator (tre körningar i dag, och W0-bilderna sedan i natt), så gränsen kan vara snäv. Ändringen hör hemma i `docs/adr/0006`.

### B3. Provets scen följer de levererade avstämningsvärdena (Brist)

- **Vad:** Ritprovet läser `levels/flyglabb.json`, `data/tuning.json` och `data/ships/fighter.json` ur de levererade filerna och flyger 180 steg med dem. Varje ändring av dragkraft, svängtakt, kamera, stoft eller bana flyttar skepp, stoft och stjärnor i bilden.
- **Var:** `RenderProbe.java` rad 221–223 och 228–232.
- **Varför:** W1 och W2 går ut på att ändra just de värdena. Referensbilden kommer då att falla utan att ritkoden har ändrats, och varje gång krävs en ny `golden`-commit med granskning. Det är vägen till referenser som godkänns av slentrian (risken i `genomforandeplan.md` rad 357). `lab-screen.png` är värst: den trycker alla 21 värdena och ändras också när ett värde läggs till.
- **Åtgärd:** Ge ritprovet egna, frysta kopior av bana, värden och skeppsform bland testresurserna. Med dagens värden blir `lab.png` densamma och godkännandet ovan står kvar; kontrollsumman visar det.

### B4. Två tester lovar mer än de visar (Brist)

- **Vad och var:**
  - `theBackgroundIsDarkWithStars` (`FlightLabRenderTest.java` rad 109–126) kräver fler än 100 ljusa bildpunkter i `lab-wide.png`. Bilden har 2 178; väggen står för 1 440 och planetens kant för 430. Testet går igenom utan en enda stjärna. Klassens beskrivning (rad 17–19) säger att testerna visar att stjärnorna når skärmen genom den riktiga ritkoden; inget bildtest visar det.
  - `theShipIsDrawnAsAnOutlineNearTheMiddleOfTheScreen` (rad 94–96) kräver färre än 500 bildpunkter och säger att ett fyllt skepp skulle ha omkring 900. Skeppets form är 12 × 9 e med ytan 45 e², alltså cirka 180 bildpunkter vid zoom 2. Ett fyllt skepp går igenom. Konturen har 66.
- **Varför:** Ett test ska visa det det heter (`CLAUDE.md`). Det första är märkt FX_R14.19, det andra FX_R03.11 ("ritade som linjegrafik"). Båda kraven har också tester på ritlistan i `client-core`, så kraven står inte utan bevis, men steget genom den riktiga ritkoden är inte vaktat för de här två sakerna.
- **Åtgärd:** Räkna enstaka ljusa prickar i en del av bilden utan vägg och planet (eller i `lab.png` utanför stoftspåret). Sätt konturgränsen under det fyllda skeppets storlek, till exempel 120.

### B5. Bilderna med text sparas halvgenomskinliga (Brist)

- **Vad:** I `lab-screen.png` och `lab-failure.png` har textens bildpunkter alfa mellan 156 och 232. Öppnad i ett bildprogram visas texten med en grå skugga och suddigare än på skärmen; så såg jag den först. Skuggan är typsnittets egen och syns inte mot svart på en riktig skärm.
- **Var:** `RenderProbe.java` rad 178–192 (minnesbilden som står in för skärmen har alfakanal, och textens blandning skriver till den).
- **Varför:** Den som granskar eller jämför en referensbild ska se det skärmen visar. `ImageDiff` räknar med alfa, medan `FlightLabRenderTest` inte gör det. I det riktiga fönstret spelar alfa ingen roll; felet finns bara i provets filer.
- **Åtgärd:** Spara bilderna utan genomskinlighet.

### N1. Skeppet går inte att läsa under zoom 1, och zoomen har ingen undre gräns (Notering)

- **Vad:** Vid programmets zoom 2 är skeppet 25 bildpunkter och tydligt. Vid zoom 1 är det 13 och går att läsa. Vid 0,5 är det 7 och en klump; vid 0,25 (`lab-wide.png`, kring (639, rad 371)) en grön prick på 3 × 3 som bara hittas tack vare stoftet. Panelen sänker `camera.zoom` i steg utan botten och kan nå noll och negativa värden (`TuningPanel.java` rad 55–61). Ingen bild visar det.
- **Varför:** FX_R08.10 (ring med riktningspil under 12 bildpunkter, aldrig mindre än 6) hör till W2, så det är ingen brist nu. Men beställaren kan zooma ut under provflygningen och tappa bort skeppet.
- **Åtgärd:** Ingen i W1 utöver att säga det i provflygningens anvisning. Ringen i W2.

### N2. Räckviddsringen är mycket svag (Notering)

- **Vad:** En bildpunkt bred med färgen (27, 21, 12), ungefär en tiondel av full ljushet. Jag ser den i `lab.png` (x 246–335, hela höjden) och `lab-wide.png` (ring med radie 375 kring planeten), men den ligger nära gränsen.
- **Var:** `SceneBuilder.java` rad 59–61.
- **Åtgärd:** En människa avgör på den riktiga skärmen om den syns.

### N3. Stjärnor och räckviddsring lyser igenom texten (Notering)

- **Vad:** Texten har ingen platta bakom sig. I `lab-screen.png` ser en stjärna ut som en punkt efter "4142" (152, rad 45), en ligger under nollan i "60" (28, rad 64), en står som en punkt framför "0.300" (225, rad 313) och en under "och" i tangenthjälpen (109, rad 698). Räckviddsringen går genom värdekolumnen från rad 300 och nedåt.
- **Varför:** Stjärnor kan läsas som decimaltecken i en panel full av tal. Här blev inget tal fel, och i rörelse flyttar sig stjärnorna.
- **Åtgärd:** En mörk platta bakom texten, när gränssnittet byggs på riktigt (W3).

### N4. Småsaker i textens form (Notering)

- **Vad:** (1) "e/s2" i stället för "e/s²"; typsnittet saknar tecknet (`TextPainter.java` rad 56–59). (2) Talen fylls ut med blanksteg i ett typsnitt med olika breda tecken, så "läge     1196,     4142" får stora luckor och tredje raden börjar fyra bildpunkter in. Text till höger om ett tal kommer att hoppa i sidled när talet byter antal siffror. (3) Panelens värden är vänsterställda, så decimaltecknen står inte under varandra.
- **Var:** `lab-screen.png` rad 16–84; `LabHud.java` rad 36–57 och 97.
- **Åtgärd:** Ingen i W1. Hoppandet kan bara ses i rörelse.

### N5. Ingen bild i repot visar gränssnittet på tät skärm (Notering)

- **Vad:** Programmet startar med `HdpiMode.Pixels` (`DesktopLauncher.java` rad 24–25), så på den här datorn är fönstret 2560 × 1440 bildpunkter och texten ritas i dubbel skala. `lab-screen.png` är 1280 × 720 och `lab-dense.png` har ingen text.
- **Eget prov:** I 2560 × 1440 ligger texten på exakt dubbla mått (x 32–1043, rad 32–1405) och är läsbar. Den är ett uppförstorat typsnitt på 15 bildpunkter och därför mjukare än formerna runt om. Även i 1920 × 1080 (skala 1,5) och 2560 × 1600 (skala 2,22) är den läsbar men mjuk.
- **Åtgärd:** Låt ritprovet skriva hela skärmen även i dubbel täthet, så att det beställaren faktiskt ser finns som bild.

### N6. Glöden följer inte skärmskalan (Notering)

- **Vad:** Glöden hämtar färg tre bildpunkter åt varje håll oavsett skärm (`glow.frag` rad 16–18). I `lab.png` flyter de vitgula kornen ihop till en sträng; i `lab-dense.png` står de mer för sig. Vitgula bildpunkter ökar 3,2 gånger mellan bilderna, skeppets 4,2. Runt ljusa stjärnor syns glöden som en svag fyrkant på 7 × 7, och bredvid vägglinjer som en extra svag linje.
- **Varför:** Samma bild ska visas på alla skärmar (`docs/adr/0011`). Glöden är en platshållare till W9 (W0 N2 kvarstår).
- **Åtgärd:** Ingen i W1.

### N7. Väggar är tomma konturer med skarvar (Notering)

- **Vad:** Varje väggpolygon ritas som en blå kontur. Insidan är svart med stjärnor, som rymden. Där två väggstycken möts ritas skarven: i banans nedre vänstra hörn fortsätter golvets linje tvärs genom ramen (eget prov). I `lab-wide.png` syns ramen som två linjer i x 340 och 355.
- **Varför:** Det går inte att se på en linje vilken sida som är vägg. Stilen är linjegrafik, så det kan vara avsett. Ingen bild från ritprovet visar en vägg eller en kropp vid programmets zoom; `lab.png` har bara räckviddsringen.
- **Åtgärd:** En människa avgör i spel om väggarna går att läsa. Lägg en vy nära planetens yta och en vägg i ritprovet senast när landning byggs (W2).

### N8. Mellanlagrets stjärnor får olika form (Notering)

- **Vad:** Mellanlagret ritas 1,5 bildpunkter stort (`Starfield.java` rad 49). Av dess 38 stjärnor i `lab.png` blir 6 en bildpunkt, 22 två och 10 fyra, beroende på var de hamnar. På tät skärm blir alla 3 × 3. Stoftets grå och stjärnornas vita har nästan samma färgton; vid zoom 2 skiljer storleken (4 × 4 mot högst 2 × 2), vid zoom 0,5 och lägre är båda en bildpunkt.
- **Varför:** Stjärnorna kan blinka när kameran rör sig. Det går inte att se i en stillbild.
- **Åtgärd:** Ingen i W1.

### N9. `Palette.BACKGROUND` används inte (Notering)

- **Vad:** Bakgrunden rensas till (0, 0, 0) i `RenderPipeline.java` rad 66. Grundfärgen `BACKGROUND` (0; 0; 0,02) används ingenstans. Paletten har åtta färger, sju av dem syns i bilderna och alla former och all text hämtar färg ur den.
- **Åtgärd:** Använd den eller säg i `Palette` att den är svart.

### N10. Småsaker i bildtesterna (Notering)

- **Vad:** (1) Inget bildtest prövar att flyglabbets bilder är rättvända; `everyImageIsTheRightWayUp` gäller W0-bilderna. Jag har prövat det med uträkning, och ritlistans tester i `client-core` prövar nosens riktning. (2) `theExhaustTrailShowsBothFreshAndOldParticles` räknar vitgult och rött men inte grått och inte att stoftet tonar bort; det visas i `ParticlesTest`. (3) `measurementsAndTheTuningPanelAreDrawnOnTopOfTheLab` räknar ljusa bildpunkter i fyra rutor, med god marginal (2 300 mot 600, 5 613 mot 1 500, 2 286 mot 800, 1 404 mot 300). Det visar att text finns där, inte att den är läsbar, oklippt eller att kolumnerna inte går i varandra. (4) `aScreenTwiceAsDenseShowsTheSamePictureTwiceAsLarge` räknar bara skeppets bildpunkter (4,23 gånger, gränser 2,5–6); lägen prövas i `client-core`.
- **Varför:** Påståendena är rimliga för det de räknar. Luckorna täcks av en referensbild först när B2 är rättad.

### N11. Felskärmen blandar språk och bryter inte rader (Notering)

- **Vad:** Ramen är på svenska och felet på engelska ("the field is missing"). Meddelandet i provet är 349 bildpunkter brett; ett längre meddelande ritas rakt ut över högerkanten, eftersom inget bryter raden. Det är inte visat i någon bild.
- **Var:** `lab-failure.png` rad 16–81; `LabInterface.java` rad 62–67.
- **Åtgärd:** Radbrytning när menyerna byggs (W3).

### N12. Panelen har plats för ungefär tio värden till (Notering)

- **Vad:** 21 värden fyller rad 124–498 med 18 bildpunkter per rad. Tangenthjälpen ligger på rad 688. Efter cirka tio värden till går panelen in i hjälpen och sedan ut ur bild. Det längsta namnet slutar i x 180 och värdena börjar i x 226; ett namn som är 46 bildpunkter längre går in i värdena.
- **Var:** `LabInterface.java` rad 18 och 44–50.
- **Åtgärd:** Ingen i W1. W2–W5 lägger till värden.

## Vad bilderna inte visar

| Punkt | Krav | Läge |
|---|---|---|
| Skeppets riktning vid minsta zoom | FX_R08.10 | Inte byggt (W2). Se N1. |
| Spelare och lag skilda med färg och form | FX_R14.19, andra delen | Ett skepp. W3. |
| Skepp ovanpå partiklar | FX_R14.17 | Ritlistan lägger skeppet sist, och ett test i `client-core` prövar det. I bilderna överlappar inget korn skeppet, så det syns inte. |
| Gränssnittet oförvrängt | FX_R14.03 | Ingen tryckvåg i flyglabbets bilder. Visat i W0 för en kvadrat. |
| Kropp och vägg vid programmets zoom | | Bara i mitt eget prov. Se N7. |
| Gränssnittet på tät skärm och i andra skalor | | Bara i mitt eget prov. Se N5. |
| Stängd panel | | Ingen bild. Mätraderna och hjälpen ritas av samma kod. |
| Långt felmeddelande | FX_R07.10 | Ingen bild. Se N11. |
| Slungkroppen, månen i bana, klippan, porten | | Utanför bild i alla vyer. |
| Fönster och helskärm | FX_R16.07 | Ritprovet använder minnesbilder. |

## Vad en människa behöver se i rörelse

Jag ser stillbilder. Det här kan bara avgöras med `./gradlew run`:

1. Att fönstret fylls av bilden på den täta skärmen, rättvänt, och att texten går att läsa där (N5). Likaså i helskärm (F11), där skalan blir ojämn.
2. Att skeppets riktning går att följa när det svänger. Konturen är en bildpunkt bred utan kantutjämning och kan krypa.
3. Om stoftet uppfattas som en låga som svalnar. Färgen byts i tre steg utan övergång, och korn av olika ålder ligger blandade.
4. Om stjärnorna gör att fart och riktning går att bedöma i tom rymd (FX_R14.09), och om de blinkar (N8).
5. Stjärnorna inuti planeten när man flyger nära den (B1).
6. Om räckviddsringen syns på skärmen (N2).
7. Om det går att se vad som är vägg och vad som är rymd (N7).
8. Om texten hoppar i sidled när talen ändras, och om stjärnorna bakom den stör (N3, N4).
9. Vad som händer med bilden när `camera.zoom` sänks under 1 och mot noll (N1).
10. Att bildfrekvensen är jämn med fullt stoftspår.

---

# Omgranskning 2026-11-28, commit eaad823

Granskare: `bildgranskare`. Plattform: macOS, Apple M1 (`macos-aarch64`). Granskat: `eaad823` mot rapporten ovan, som gällde `2845ef6`. Koden i arbetskatalogen är oförändrad mot `eaad823`.

**Omdöme: 0 Hinder, 3 Brister (B2 kvarstår i väntan på referensen, B6 och B7 är nya), 13 Noteringar (11 kvarstår, 2 nya).**

B1, B3, B4 och B5 är åtgärdade. Alla tre föreslagna referensbilder är godkända. Det nya testet som ska vakta B1 genom den riktiga ritkoden kan inte falla (B6), och den vy programmet nu startar i finns inte i någon provbild (B7).

## Besked om referensbilder

| Bild | Besked | SHA-256 |
|---|---|---|
| `lab.png` | **Godkänd** | `fd5fa549a98bb947e309bbf763de50845f06da54b93c28541984a5374a910ece` |
| `lab-wide.png` | **Godkänd** | `b2aaca55bdec66587b5259be90733d9cd5fd84272ac0d5d032a1bc649eb83d7d` |
| `lab-screen.png` | **Godkänd** | `cd5e812d8a76091810508746d4b413518535e30693e7d6e1fd2c9bd9e044821c` |

Godkännandet av `lab.png` i den första rapporten (`97af1813…`) gäller inte längre; flygningen i provet är ny.

| Bild | Skäl |
|---|---|
| `lab.png` | Skeppet är en hel kontur på 18 × 27 bildpunkter (62 bildpunkter, linjebredd 1) med nosen uppåt och något åt höger, och urtaget i aktern syns. Stoftet ligger bakom skeppet, vitgult närmast, sedan rött, sedan grått som tonar bort. Cirka 80 ljusa stjärnor spridda över hela bilden. Svart bakgrund, alfa 255 överallt. Rättvänd (uträknat, se nedan). Räckviddsringen syns bara som ett fragment i övre vänstra hörnet. |
| `lab-wide.png` | Planeten har hel kant och jämn yta utan en enda stjärna i. Hela räckviddsringen syns, svagt. Väggens två linjer, stenen och skeppet ligger där uträkningen säger. Skeppet är en prick på 3 × 4 bildpunkter utan läsbar riktning; det är väntat vid zoom 0,25 och ändras när FX_R08.10 byggs (W2). |
| `lab-screen.png` | Fyra mätrader, panelens rubrik och 20 rader i två kolumner, tangenthjälpen med Z/X och F. All text inom bild (x 16–623, rad 16–702), skarp och utan genomskinlighet. Världen bakom är bit för bit `lab.png`. De kända skönhetsfelen (N3, N4) låses medvetet; de rättas med gränssnittet i W3. |

`lab-screen.png` kommer att ändras varje gång ett avstämningsvärde läggs till eller mätraderna ändras. Det är då bilden som har ändrats, och en ny granskning är rätt ordning.

### Tolerans

Jag godkänner förslaget: högst 8 nivåer per kanal och högst **0,02 %** avvikande bildpunkter (184 av 921 600) för flyglabbets tre referensbilder. Mätt på de nya bilderna, med `ImageDiff`:s räknesätt:

| Ändring | Avvikande bildpunkter | Märks vid 184? |
|---|---|---|
| Skeppet borta ur `lab.png` | 576 | Ja |
| Skeppet flyttat en bildpunkt åt höger / nedåt | 472 / 272 | Ja |
| Alla stjärnor borta ur `lab.png` | 1 176 | Ja |
| En ljus stjärna borta | 48 | Nej |
| Ringfragmentet borta ur `lab.png` | 156 | Nej |
| Hela räckviddsringen borta ur `lab-wide.png` | 471 | Ja |
| Skepp och stoft borta ur `lab-wide.png` | 311 | Ja |
| Stenen borta ur `lab-wide.png` | 75 | Nej |
| Stjärnor tillbaka i planeten i `lab-wide.png` (mätt på den gamla bilden) | 34 | Nej |
| En mätrad / en panelrad / ett helt värde borta ur `lab-screen.png` | 1 129 / 867 / 326 | Ja |

Förbehåll:

- Att bilderna är bit för bit lika mellan körningar är visat på en dator. En annan Mac i samma plattformskatalog kan runda linjekanter annorlunda. Faller jämförelsen där ska orsaken utredas, inte gränsen höjas i tysthet.
- `docs/adr/0006` punkt 2 säger 0,2 %. Den nya gränsen för flyglabbets bilder ska in där i samma commit som testet. `docs/adr/0013` nämner den inte.
- Stenen, enstaka stjärnor och stjärnor i planeten ligger under gränsen. De vaktas alltså inte av referensen; det sista är skälet till att B6 behöver rättas.

## B1–B5

| Fynd | Läge | Vad jag såg |
|---|---|---|
| B1. Stjärnorna syns genom planeter | **Åtgärdad** | `SceneBuilder.java` rad 58–59 täcker skivan med bakgrundsfärgen i full styrka före färgtonen. I `lab-wide.png` är ingen bildpunkt inom 70 bildpunkter från planetens mitt (929, rad 387) ljusare än ytans färg (56, 43, 32); kanten ligger kvar på radie 75. I eget prov av programmets startvy: 0 stjärnpunkter inuti planeten. `CameraAndSceneTest.aBodyHidesTheStarsBehindIt` prövar ordningen i ritlistan. Bildtestet för samma sak kan däremot inte falla, se B6. |
| B2. Referensjämförelsen | **Kvarstår**, väntar på referensen | Ingen referens och ingen jämförelse finns än för flyglabbets bilder. Planen (0,02 %) är godkänd ovan. Stängs när de tre bilderna ligger inne med rätt kontrollsummor, testet jämför dem och ADR 0006 är ändrad. |
| B3. Provets scen följer de levererade värdena | **Åtgärdad** | `RenderProbe.java` rad 216–223 läser `/probe/…` ur testresurserna och kör `LabSession`. De levererade filerna säger nu start (2500, 4306) och zoom 1,0; de frysta säger (1100, 4000) och zoom 2,0. Bilden visar läget (1287, 4070) vid zoom 2, alltså de frysta. Skeppsformen är lika i båda. Byggets indata för provet är shaders och klassvägen. Följden står i B7. |
| B4. Två tester lovar mer än de visar | **Åtgärdad** | Stjärntestet räknar 246 blåvita bildpunkter i `lab.png` (gräns 60), 65, 66, 55 och 60 per fjärdedel (gräns 8). Bara 15 av dem ligger vid skepp och stoft, så utan stjärnor faller testet. Konturen har 62 bildpunkter mot gränsen 120; ett fyllt skepp har cirka 180. |
| B5. Halvgenomskinliga bilder | **Åtgärdad** | Alfa 255 i varje bildpunkt i alla fem filerna. Texten är skarp även i ett bildprogram. |

## Nya fynd

### B6. Bildtestet för planeten går igenom på den felaktiga bilden (Brist, ny)

- **Vad:** `FlightLabRenderTest.aPlanetHidesTheStarsBehindIt` ska visa att ingen stjärna syns i planeten. Jag körde det riktiga testet mot `lab-wide.png` från `2845ef6`, bilden med fyra stjärnor i planeten: testet gick igenom (1 hittat, 1 godkänt, 0 fallerade). Det går också igenom på den nya bilden.
- **Varför det inte faller:** `isStar` (rad 110–112) kräver att blått är minst lika starkt som rött. En stjärna sedd genom planetens färgton har (236, 229, 225), alltså mindre blått än rött, och räknas inte.
- **Två svagheter till:** `planetCentre` (rad 158–179) räknar också räckviddsringens bildpunkter (26, 20, 12) som planetyta och hamnar i (922, rad 379) i stället för (929, rad 387). Rutan som prövas är 80 × 80 av en skiva som är 150 tvärs över.
- **Var:** `FlightLabRenderTest.java` rad 140–155.
- **Varför det spelar roll:** Samma slags fel som B4: testets namn lovar något det inte visar. Rättningen av B1 vaktas i ritlistan men inte genom den riktiga ritkoden. Referensbilden räddar det inte heller: i den gamla bilden avvek stjärnorna i planeten med sin glöd i 34 bildpunkter, långt under gränsen 184, och ytans färg med och utan täckskiva skiljer exakt 8 nivåer, vilket inte räknas. Kommer felet tillbaka i ritkoden märker alltså varken det här testet eller referensen det.
- **Åtgärd:** Kräv att inget inuti skivan, en bit innanför kanten, är ljusare än ytans färg. Hitta mitten ur kanten, inte ur färgtonen. Visa att testet faller på den gamla bilden.

### B7. Vyn programmet startar i finns inte i någon provbild (Brist, ny)

- **Vad:** Programmet startar med skeppet stående på planeten "hemma" vid zoom 1,0. Provets frysta scen startar i tom rymd vid zoom 2,0. Det beställaren först ser, och den vy där B1 betyder mest, är varken visad eller vaktad i repot.
- **Eget prov** (utanför repot, med `LabSession` och de levererade filerna):
  - Vid start, 1280 × 720: skeppet är 10 × 13 bildpunkter, står på planetens överkant med nosen uppåt och hela konturen ovanför kanten. Det går att läsa som en pil men är litet. På den täta skärmen 20 × 25.
  - Planeten fyller nedre halvan, utan stjärnor i. Stenen syns som en ring rakt ovanför.
  - Tangenthjälpen ligger delvis över planetens yta och är läsbar där.
  - Efter en sekunds gas: stoftet går rakt ned och slutar vid ytan.
  - Skeppet står stilla i två sekunder utan gas (läge och fart oförändrade).
- **Svar på frågan:** Ja, bilden bör finnas. Den behöver inte hindra provflygningen, eftersom jag har sett vyn i eget prov och inte hittat något fel. Den ska finnas före grinden.
- **Det jag vill se i den:** skeppet på ytan med hela konturen synlig och minst 12 bildpunkter; planetens kant och yta utan stjärnor; mätraderna och tangenthjälpen läsbara där de ligger över planeten; samma vy i 2560 × 1440, som är beställarens skärm (N5); gärna en bild efter en sekunds gas med stoft mellan skepp och yta.
- **Åtgärd:** En andra fryst scen med start på planeten vid zoom 1,0, med påståenden om innehållet. Den behöver inte bli referens.

### N13. Ett lyckat ritprov skriver ett fel med stackspår (Notering, ny)

- **Vad:** Felskärmens bild görs genom att öppna labbet utan banfil, och `LabSession` loggar då "ALLVARLIG: Flyglabbet kan inte startas" med stackspår. Det står i utskriften från varje lyckad körning.
- **Var:** `RenderProbe.java` rad 225–234 och 274.
- **Varför:** Det ser ut som att provet har fallerat. Jag läste det själv så först.
- **Åtgärd:** Ge det stoppade labbet en tyst loggare i provet.

### N14. En körning av ritprovet föll på att klassen saknades (Notering, ny)

- **Vad:** Min första körning i omgranskningen slutade med `BUILD FAILED` efter 15 s. Orsaken står i byggets logg: `ClassNotFoundException: net.force2dev.fysix2.client.gdx.RenderProbe`. Nästa körning hämtade `client-gdx:compileJava` ur cachen.
- **Antaget, inte visat:** att en annan byggning i samma katalog tog bort klassfilerna just då. Sex körningar därefter gick igenom.
- **Varför:** Flera byggen samtidigt i samma arbetskatalog kan fälla bildtesterna utan fel i koden.
- **Följd för den här rapporten:** Mina tre första körningar räknas inte som bevis; jag såg bara slutet av utskriften. Kontrollsummorna nedan kommer ur tre nya körningar.

## Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun` tre gånger, var och en med `BUILD SUCCESSFUL` och slutkod 0. `lab.png` skrevs om varje gång (14:36:52, 14:36:57, 14:37:04). Alla fem flyglabbsbilderna och de tre W0-bilderna fick samma kontrollsummor alla tre gångerna. Dessförinnan en körning som föll (N14).
- `./gradlew :client-gdx:renderTest`: 17 tester, 17 godkända, 0 överhoppade. De tre W0-bilderna är bit för bit lika med referenserna.
- Det riktiga testet `aPlanetHidesTheStarsBehindIt` mot den gamla `lab-wide.png`, utanför repot (B6).
- Ett eget ritprov utanför repot med `LabSession`: skeppets tillstånd bakom `lab.png`; programmets startvy i 1280 × 720 och 2560 × 1440, efter två sekunder och efter en sekunds gas; minsta och största zoom. Första försöket föll på sovande skärm; jag väckte den och körde om.

**Mätt:**

| Vad | Resultat |
|---|---|
| Alfa | 255 i varje bildpunkt i `lab`, `lab-dense`, `lab-wide`, `lab-screen`, `lab-failure`. |
| Skeppet, `lab.png` | 62 bildpunkter, x 526–543, rad 426–452. |
| Rättvänd | Tillstånd ur eget prov: läge (1286,9; 4069,9), riktning 67,5°, fart (203,4; 159,4). Uträknat: nos i (543,6; rad 426,8), vingspetsar i (526,2; rad 445,5) och (542,8; rad 452,4). Uppmätt: nos (543, 426), ytterkanter x 526 och rad 452. Mätraden visar 258,4 e/s och 1287, 4070, vilket stämmer. |
| `lab-dense.png` | Skeppet 36 × 52, 279 bildpunkter (4,5 gånger); 40 röda korn om 8 × 8 mot 39 om 4 × 4. Samma bild i dubbel storlek. |
| `lab-wide.png` | Planetens kant x 854–1004, rad 312–462. Vägglinjer i x 304 och 319. Stenen x 841–847, rad 260–267. Skeppet x 625–627, rad 368–371. Räckviddsringen 471 bildpunkter, färg (26, 20, 12). Uträknat ur väggens och planetens läge ligger skeppet i (627, rad 370): stämmer. |
| Stoft, `lab.png` | 408 vitgula och 533 röda bildpunkter. |
| Färger | Alla bildpunkter ljusare än 60 ligger inom 12,2° i färgton från en grundfärg. |
| Text, `lab-screen.png` | 25 rader plus hjälpen. Namn x 16–180, värden x 226–284, hjälpen x 17–623, rad 688–702. |
| Testernas marginaler | Mätrader 2 317 (gräns 600), namn 5 438 (1 500), värden 2 144 (800), hjälp 1 672 (300). |
| `lab-failure.png` | Text inom x 16–256, rad 16–81, färg (255, 89, 38), inget annat lyser. |
| Minsta zoom, 0,05 (eget prov) | Hela banan syns. Ingen bildpunkt har skeppets färg. |

**Inte gjort:** `./gradlew run` och `./gradlew check`. Jag har inte sett fönstret och ingen rörelse. Inga filer i repot är ändrade utom den här rapporten; inga bilder är kopierade till referenskatalogen; inga commits.

## Noteringarna från första granskningen

| Notering | Läge |
|---|---|
| N1. Skeppet under zoom 1 | Kvarstår (W2). Zoomen har nu gränserna 0,05–16 (`LabSession.java` rad 101–102) och panelen kan inte nå noll. Vid 0,05 ritas skeppet inte alls. Zoomtangenterna står i hjälpraden, så beställaren kommer att pröva. |
| N2. Räckviddsringen är svag | Kvarstår. I `lab.png` syns nu bara ett fragment (x 0–20, rad 0–119). |
| N3. Stjärnor genom texten | Kvarstår. En stjärna ligger i nollan i `camera.zoom` "2.000" (242, rad 344) och en efter "e/s" (106, rad 16). Stoftet går genom hjälpraden vid x 405–473; texten ligger överst och går att läsa. |
| N4. Textens form | Kvarstår. |
| N5. Gränssnittet på tät skärm | Kvarstår. Fortfarande bara i eget prov. |
| N6. Glöden följer inte skärmskalan | Kvarstår. |
| N7. Väggar som tomma konturer | Kvarstår. Kropp vid programmets zoom är nu B7. |
| N8. Stjärnornas form | Kvarstår. |
| N9. `Palette.BACKGROUND` | Åtgärdad i sak: den används för planetens täckskiva. Rymden rensas fortfarande till (0, 0, 0) och täckskivan är (0, 0, 5); skillnaden syns inte. |
| N10. Småsaker i bildtesterna | Kvarstår. Inget bildtest prövar att flyglabbets bilder är rättvända. |
| N11. Felskärmen | Kvarstår. Meddelandet i provet är nu "levels/flyglabb.json: the file is missing". |
| N12. Panelens utrymme | Kvarstår. 20 rader, rad 124–480. |

## Vad en människa behöver se

Listan i första rapporten gäller, med två tillägg:

11. Startvyn: att skeppet på planeten syns och går att läsa på den täta skärmen innan man gasar (B7).
12. Att zooma ut med Z tills skeppet försvinner, och om det går att hitta tillbaka (N1).

---

# Nya referensbilder efter ändrad kamera, 2026-11-28

Granskare: `bildgranskare`. Plattform: macOS, Apple M1 (`macos-aarch64`). Granskat: arbetskatalogen ovanpå `ade1d9a`, med den ännu inte committade kameraändringen (skeppet mitt i bilden, bilden stannar vid banans kant; FX_R08.18).

**Besked: alla tre bilderna är godkända som nya referenser. Toleransen 0,02 % står kvar. 0 Hinder, 0 Brister, 3 nya Noteringar.**

## Besked per bild

| Bild | Besked | SHA-256 |
|---|---|---|
| `lab.png` | **Godkänd** | `45ddbe1eea3c4fd65d1ab8582a55372f67260863ad3ee5e292b46d5714050bdf` |
| `lab-wide.png` | **Godkänd** | `e195caa9b66f15330f6e5a106a8cb339e25f3bcd7561a445666e7206d56d7591` |
| `lab-screen.png` | **Godkänd** | `3e96561d1afc63b9e0f94138d179414623d100a2e63678c3dba38e2f280b3d7a` |

De ersätter `fd5fa549…`, `b2aaca55…` och `cd5e812d…`, som ligger i referenskatalogen i dag och är bit för bit de bilder jag godkände förra gången. Commiten av typen `golden` ska lägga in just kontrollsummorna ovan. Ändras något mer i arbetskatalogen före den commiten ska bilderna ritas om och summorna jämföras.

| Bild | Skäl |
|---|---|
| `lab.png` | Skeppets mitt ligger i (640, rad 360), exakt mitt i bilden. Konturen är densamma som förut. Stoftet är samma korn, flyttade lika långt som skeppet. Räckviddsringen syns nu som en lång båge till vänster. Alfa 255. |
| `lab-wide.png` | Bilden har stannat vid banans vänsterkant: banans x = 0 ligger i skärmens x = 0 och inget utanför banan visas. Skeppet står till vänster om mitten, (322, rad 360), och mitt i höjdled. Planeten är utan stjärnor. Hela räckviddsringen, portens två väggar och kanten av jättens räckvidd syns. Alfa 255. Se N15–N17. |
| `lab-screen.png` | Världen bakom är bit för bit nya `lab.png`. Texten är densamma som i den gamla referensen, bildpunkt för bildpunkt, utom att panelens två kamerarader är borta och raderna under har flyttat upp. 18 panelrader. Alfa 255. |

De fyra övriga, som inte är referenser:

| Bild | Omdöme | SHA-256 |
|---|---|---|
| `lab-dense.png` | Samma bild som `lab.png` i dubbel storlek; skeppet x 1255–1291, rad 694–745. | `83833e96…143e` |
| `lab-start.png` | Skeppet står på planeten mitt i bilden, x 635–644, rad 353–365. Oförändrat läge; skeppet stod stilla och låg redan i mitten. | `2b73e582…bc98f` |
| `lab-start-dense.png` | Samma i dubbel storlek, x 1270–1289, rad 706–730. | `e887404b…fa5e` |
| `lab-liftoff.png` | Skeppet mitt i bilden med stoftet ned mot planetens yta. | `2ce38a45…8ac9` |

## Vad jag kontrollerade

**Kört:**

- `./gradlew :client-gdx:renderProbe --rerun` tre gånger, var och en med slutkod 0 och `BUILD SUCCESSFUL`. `lab.png` skrevs om varje gång (16:42:02, 16:42:06, 16:42:11). Alla bilder fick samma kontrollsummor alla tre gångerna, och de är de summor samordnaren angav.
- `./gradlew :client-gdx:renderTest`: 23 tester, 20 godkända, 3 fallerade. De tre är referensjämförelserna för `lab.png` (13 073 avvikande bildpunkter), `lab-wide.png` (63 613) och `lab-screen.png` (19 097). Inget annat faller. W0-bilderna är bit för bit lika med sina referenser.

**Läst:** ändringen i `Camera.java`, `LabSession.java`, `ClientTuning.java`, `FlightLabRenderTest.java` och de tre `tuning.json` (levererad, `probe`, `probe-start`). I datafilerna är bara `camera.lookAhead` och `camera.lookAheadLimit` borta. Ritkoden i `client-gdx/src/main`, ritprovets program, banorna och shaders är oförändrade. Kamerans tester i `CameraAndSceneTest` har jag inte granskat.

**Står skeppet mitt i bilden?**

| Vad | Uträknat | Uppmätt |
|---|---|---|
| `lab.png`, skeppets tillstånd som förut: läge (1286,9; 4069,9), riktning 67,5° | Mitt (640, rad 360), nos (645,4; rad 347,1), vingspetsar (627,9; rad 365,8) och (644,5; rad 372,7) | Skeppets färg x 628–645, rad 347–372 |
| `lab-wide.png`, zoom 0,25, bilden 5 120 e bred, kameran stannar i x = 2 560 | Skeppet i x 321,7; innerkanten av vänster ram i x 15,0; planetens mitt i x 625,0; portens väggar i x 1 162,5 och 1 212,5 | Skeppet x 321–323, rad 358–361; vägglinje i kolumn 14; planetens kant x 550–699 (mitt 624,5); portens linjer i kolumn 1 162 och 1 212 |
| `lab-start.png`, `lab-liftoff.png` | Mitt i bilden | x 635–644, rad 353–365 i båda |

**Är något annat ändrat?**

| Vad | Resultat |
|---|---|
| Skeppets kontur, `lab.png` mot gamla referensen | Samma form, flyttad (102, −80). 60 bildpunkter mot 62; 26 skiljer efter flytten. Jag har sett båda förstorade: samma pil, men trappstegen i de sneda kanterna hamnar olika, eftersom skeppet förut låg på en bråkdels bildpunkt och nu på en hel. |
| Stoftet | 139 partiklar i båda (mätraden). Den gamla bilden flyttad (102, −80) täcker 785 av 948 stoftpunkter; resten är korn som avrundas en bildpunkt åt sidan. Uträknad flytt (101,7; −79,7). 420 vitgula och 528 röda mot 408 och 533. |
| Stjärnorna | Andra lägen, vilket följer av kameran: varje lager flyttas en egen andel av kamerans flytt. 76 ljusa stjärnor mot 77. |
| Texten i `lab-screen.png` | Mätrader, rubrik och tangenthjälp: 0 avvikande bildpunkter mot gamla referensen där bakgrunden är svart i båda. Panelens rader till och med `camera.zoom`: 0. Raderna `exhaust.*`: 0 när de jämförs med gamla rader två steg längre ned. |
| `lab-wide.png` | Allt som lyser är redovisat: väggar, planet, två räckviddsringar, sten, skepp med stoft, stjärnor. Inuti planeten avviker ingen bildpunkt från ytans färg (56, 43, 32). |
| Alfa | 255 i varje bildpunkt i alla åtta flyglabbsbilderna. |

**Inte gjort:** `./gradlew run` och `./gradlew check`. Jag har inte sett fönstret och ingen rörelse. Inga filer i repot är ändrade utom den här rapporten; inga bilder är kopierade till referenskatalogen; inga commits.

## Tolerans

0,02 % (184 bildpunkter) och 8 nivåer per kanal står kvar. Mätt på de nya bilderna:

| Ändring | Avvikande bildpunkter | Märks? |
|---|---|---|
| Skeppet borta ur `lab.png` | 580 | Ja |
| Skeppet flyttat en bildpunkt åt höger / nedåt | 422 / 236 | Ja |
| Skepp och stoft borta ur `lab-wide.png` | 350 | Ja |
| Vänster vägglinje en kolumn åt sidan i `lab-wide.png` | 1 440 | Ja |
| En mätrad / en panelrad borta ur `lab-screen.png` | 1 132 / 869 | Ja |
| Stenen borta ur `lab-wide.png` | 92 | Nej |

## Fynd

### N15. Banans yttersta linje ligger på skärmkanten och syns inte till vänster (Notering)

- **Vad:** När bilden stannar vid banans kant hamnar ramens ytterlinje exakt på skärmens kant. I `lab-wide.png` är kolumn 0 svart; det som markerar kanten är ramens innerlinje i kolumn 14. Förut syntes ramen som två linjer.
- **Var:** `lab-wide.png`, x 0–15, hela höjden; `Camera.java` rad 81–86.
- **Varför:** Det stämmer med beställarens besked: kanten ligger längs skärmens kant och inget utanför banan visas. Men om ytterlinjen syns eller inte avgörs av en avrundning på en halv bildpunkt, och det kan bli olika vid olika kanter och zoom. Jag har bara sett vänsterkanten vid zoom 0,25.
- **Åtgärd:** En människa avgör i spel om banans kant ser rätt ut vid alla fyra kanterna.

### N16. `lab-wide.png` har nu linjer exakt på gränsen mellan två bildpunkter (Notering)

- **Vad:** Med kameran stilla i x = 2 560 och zoom 0,25 hamnar ramens innerlinje i x = 15,0, mitt mellan kolumn 14 och 15. Här ritas den i kolumn 14. I den gamla referensen låg linjerna på bråkdelar och hade ingen sådan tvekan.
- **Varför:** Ett annat grafikkort kan välja kolumn 15. Det ger 1 440 avvikande bildpunkter och fäller jämförelsen utan fel i ritkoden. Jag kan inte pröva det; på den här datorn är bilden bit för bit lika tre gånger av tre.
- **Åtgärd:** Ingen nu. Faller `lab-wide.png` på en annan Mac med ungefär 1 440 bildpunkter i kolumn 14–15 är detta orsaken. Rätta då provets scen så att linjen inte ligger på en gräns; höj inte toleransen.

### N17. Räckviddsringen har ett ljusare streck längst till höger (Notering)

- **Vad:** I `lab-wide.png` är ringen 2,6 gånger ljusare på åtta bildpunkter, (999, rad 369–376): (70, 55, 31) mot (27, 21, 12) i resten.
- **Var:** `DrawListPainter.java` rad 64.
- **Antaget, inte läst i bibliotekets kod:** att cirkelns första sträcka ritas flera gånger där ringen sluts, och att det syns för att ringen är halvgenomskinlig. Ritkoden är oförändrad; strecket syns nu för att ringens högra punkt har kommit in i bild.
- **Varför:** Ett litet skönhetsfel som låses i referensen. Åtta bildpunkter ligger under toleransen, så en rättning kräver ingen ny referens.
- **Åtgärd:** Ingen i W1.

## Vad en människa behöver se

Tillägg till listorna ovan:

13. Hur det ser ut och känns när bilden stannar vid banans kant och skeppet rör sig ut från mitten, och när den släpper igen. Jag har sett ett stillastående läge vid en kant.
14. Banans kant vid alla fyra sidor och i hörnen, vid programmets zoom (N15).
15. Om fart och riktning går att bedöma nu när skeppet alltid står mitt i bilden och bara stjärnorna rör sig.
