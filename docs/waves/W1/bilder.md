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
