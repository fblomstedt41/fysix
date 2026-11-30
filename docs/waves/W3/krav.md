# Kravrevision W3

Granskad commit: `dc3eca1`, jämförd med W2:s slut (`aa7af21`). Granskningen började vid `6509662`; `dc3eca1` lade bara till de fem referensbilderna och `bilder.md`. 2026-11-30. Granskare: agenten `kravrevisor`.

**Omdöme: inget hinder från min sida.** 0 Hinder, 12 Brister, 10 Noteringar.

Av de 42 krav som W3 har satt till klart är **27 visade, 15 delvis visade och inget utan bevis**. Inget krav är sänkt i text, och inget är klart genom en underskrift (N10).

Det viktigaste: av 16 planterade fel som gör spelet fel gick 14 igenom hela sviten. Det allvarligaste gäller FX_R06.09. Att träffar, skott och nedskjutningar bokförs på rätt spelare är vågens uttalade automatiska bevis, men det är bara prövat när spelare 1 skjuter (B1).

## Vad jag gjorde

Kört av mig i kloner av repot i min arbetsmapp utanför repot:

- `6509662`: `./gradlew quick --rerun-tasks --no-build-cache` var grön på 1 min 16 s. Utskriften var `kravCheck: 409 requirements, 97 done, 127 cited by tests`. 356 tester, 0 överhoppade, 0 fel. `./gradlew check` var grön, men de fyra testerna i `GameRenderTest` hoppades över, eftersom referensbilderna saknades (N1).
- `dc3eca1`: `./gradlew check --rerun-tasks --no-build-cache` var grön på 1 min 49 s. 386 tester, varav 30 bildtester. 0 överhoppade, 0 fel.
- `./gradlew soak` vid `6509662` var grön på 5 min 42 s. `ai`, `sim` och banorna är oförändrade fram till `dc3eca1`. Utfall: 1 000 matcher, 614 avgjorda, 386 oavgjorda, 0 slut på tid, 0 problem.
- `./gradlew labb` vid `dc3eca1`: 29 av 29 krav och 5 av 5 riktvärden.
- 16 planterade fel och en kontroll, ett i taget, se tabellen nedan. För fel i `sim` körde jag testerna i `sim`, `session`, `ai`, `client-core` och `lab`. För fel i `session` körde jag `session` och `client-core`, och för fel i `client-core` körde jag `client-core`. P6 och P10 körde jag också med `:client-gdx:renderTest`.
- Två egna körningar. Den första var en långkörning av 180 matcher där orsaken till varje nedskjutning delades upp på skott och krock. Den andra var tre dueller i Grottan, med fröna 1, 7 och 13, där jag skrev ut varje nedskjutning (N2).

Kört av mig i repot: `./gradlew quick`, grön.

Läst:
- `krav.yaml` och skillnaden sedan `aa7af21`, `matris.md`, `omfang.md`, `bilder.md`, `docs/adr/0021`–`0033` och planens avsnitt om W3 och om våggrinden.
- `README.md` och `docs/material.md`.
- Alla tester som åberopar ett krav i W3, och koden de prövar i `Combat`, `ShipCollisions`, `Shots`, `Duel`, `World`, `MatchStats`, `GameView`, `GameMatch`, `GameFlow`, `DuelSetup`, `SettingsEditor`, `AudioDirector` och `GdxAudio`, och i fönsterprogrammets `Game` och `DesktopLauncher`.
- Två saker i libGDX 1.14.2: vilka typsnittsfiler som finns i burken, och den disassemblerade `OpenALSound.play`.

**Inte gjort:** Jag har inte kört `./gradlew run`. Jag har inte sett fönstret, inte hört ljudet och inte prövat någon handkontroll. Under granskningen ändrade någon annan arbetskatalogen utan att committa: `GameFlow.java`, `GameSessionTest.java`, `GdxAudio.java`, `desktop/…/Game.java`, och två nya filer, `spelprov-protokoll.md` och `telemetri.md`. De ingår inte i granskningen.

Planterade fel och utfall:

| # | Krav | Ändring | Utfall |
|---|---|---|---|
| P1 | FX_R02.08 | Väggskadan räknas på hela farten, inte på farten vinkelrätt mot väggen (`World.java` rad 254) | **grön** |
| P2 | FX_R05.12 | Krockskadan är 1 000 över tröskeln, hur stor rörelseenergin än är (`ShipCollisions.java` rad 101) | **grön** |
| P3 | FX_R06.03 | Taket på levande skott räknas över alla skepp, inte per skepp (`Shots.java` rad 56) | **grön** |
| P4 | FX_R06.09 | All skottskada bokförs på slot 0 i simuleringen (`Combat.java` rad 234) | **grön** |
| P5 | FX_R06.09 | Statistiken bokför varje nedskjutning på slot 0 (`MatchStats.java` rad 71) | **grön** |
| P6 | FX_R08.12 | Den gemensamma kameran tittar på spelare 1 i stället för mitt mellan skeppen (`GameView.java` rad 253–271) | **grön**, också med bildtesterna: `game-shared.png` blir bit för bit lika med referensen |
| P7 | FX_R09.04 | Matchen får regeluppsättningens liv, inte de liv som ställts in per spelare (`GameMatch.java` rad 52) | **grön** |
| P8 | FX_R15.07 | Volymen för allt verkar inte (`AudioDirector.java` rad 84) | **grön** |
| P9 | FX_R09.10 | Regeluppsättningens skadefaktor verkar inte (`Combat.java` rad 250) | **grön** |
| P10 | FX_R16.01 | HUD visar klassens skrov och sköld i stället för skeppets (`GameView.java` rad 369) | **grön**, också med bildtesterna |
| P11 | FX_R08.12 | Bilden delas redan vid halva den största vyn (`GameView.java` rad 196) | Tre tester i `GameViewTest` fallerar |
| P12 | FX_R13.01 | Toppfarten är den senaste farten i flykt, inte den högsta | `everyShotHitAndKillIsBookedOnThePlayerWhoMadeIt` fallerar |
| P13 | FX_R13.01 | Flygtiden räknar också tid som förstörd och landad | **grön** (N7) |
| P14 | FX_R09.01.01 | Duellen slutar när det första laget är ute, inte när ett enda är kvar (`Duel.java` rad 44) | **grön** |
| P15 | FX_R06.09 | Statistiken bokför varje träff på slot 0 (`MatchStats.java` rad 65) | **grön** |
| P16 | FX_R09.15 | Matchen får inte regeluppsättningens spelhastighet (`GameMatch.java` rad 65) | **grön** |
| K | kontroll | Skölden laddas i hela poäng per steg | `theShieldTakesTheDamageFirstAndRechargesAfterAPause` fallerar, som det ska |

## Granskade krav

| Krav | Åberopat bevis | Omdöme | Kommentar |
|---|---|---|---|
| FX_R01.04 | `DuelLevelsTest`, `InputMapperTest` | **delvis visat** | B11. |
| FX_R02.07 | `GameSessionTest`, `InputMapperTest` | **visat** | Styrningsmenyn visar den tangent som gäller, också efter ett byte, och mapparen ger samma tangent. Om handkontrollen, se N5. |
| FX_R02.08 | `DamageTest` (två) | **delvis visat** | B4. |
| FX_R02.09 | `DamageTest`, `FormatsTest` | **visat** | En långsam beröring förstör skeppet. Klassisk gör alla väggar dödliga. Fältet finns i banformat 3. Flyglabbets skepp studsar. |
| FX_R02.14 | `ControlsAndPanelTest`, `InputMapperTest` | **visat** | En tangent som upprepas ger ett tryck, och ett nytt tryck kommer först efter att tangenten släppts. Escape pausar en gång per tryck. |
| FX_R03.01 | `FormatsTest` (tre), `MatchTest` (tre) | **visat** | Egenskaperna läses ur klassfilen. Massa, motor, rotation och storlek verkar i simuleringen. Om vapenfästena, se N7. |
| FX_R04.10 | `FormatsTest` (två), `MatchTest` | **visat** | |
| FX_R05.11 | `CannonTest` | **visat** | Ett skott går runt kroppen inom ±3 % av radien och försvinner när livstiden är slut. Utan gravitationsfaktor går skottet rakt. |
| FX_R05.12 | `DamageTest` (två) | **delvis visat** | B4. |
| FX_R06.01 | `CannonTest` | **visat** | Hastigheten är 100 + 600 e/s, på 10⁻³ när. |
| FX_R06.02 | `FormatsTest`, `CannonTest` (två) | **visat** | Alla åtta värden står i filen. Eldhastighet, energikostnad, högsta antal och livstid verkar. Om ammunitionen, se N7. |
| FX_R06.03 | `FormatsTest`, `CannonTest` | **delvis visat** | B5. |
| FX_R06.04.01 | `FormatsTest`, `CannonTest` (två) | **visat** | |
| FX_R06.04.09 | `AbilityTest` (två) | **visat** | En halv sekund med dubbel kraft drar 10 bränsle. Varje tryck ger en ny stöt, och utan bränsle tänds efterbrännaren inte. |
| FX_R06.04.10 | `AbilityTest` | **visat** | |
| FX_R06.05 | `CannonTest` (två) | **visat** | Skölden tar skadan före skrovet. Pausen räknas från den senaste skadan. Skölden laddas 10 per sekund i steg om 1/120. Kontrollen K fångas. |
| FX_R06.06 | `CannonTest` (två) | **visat** | Formeln stämmer exakt vid 600 och 800 e/s mot målet. |
| FX_R06.09 | `DuelSessionTest`, `CannonTest` | **delvis visat** | B1. |
| FX_R08.11 | `GameViewTest` | **visat** | |
| FX_R08.12 | `GameViewTest`, `GameRenderTest` (två) | **delvis visat** | B2. |
| FX_R08.16 | `GameViewTest` | **visat** | Ändringen är exakt hälften vid tre tillfällen. |
| FX_R09.01.01 | `DuelLevelsTest`, `GameSessionTest`, `RespawnTest` (fyra) | **delvis visat** | B3. |
| FX_R09.04 | `GameSessionTest` (två), `RespawnTest` | **delvis visat** | B6. |
| FX_R09.10 | `GameSessionTest`, `FormatsTest` (två), `CannonTest`, `MatchTest`, `RespawnTest` | **delvis visat** | B6. |
| FX_R09.14 | `GameViewTest`, `FormatsTest`, `DamageTest`, `MatchTest` (två) | **visat** | De medföljande filerna har alla nio egenskaperna, och var och en har prövats i spelet. |
| FX_R09.15 | `FormatsTest`, `DuelSessionTest` | **delvis visat** | B6. |
| FX_R12.01 | `SimpleBotTest` (två) | **visat** | Botens reglage, uppspelade i en ny simulering, ger samma tillstånd. |
| FX_R12.10 | `SimpleBotTest` | **visat** | |
| FX_R12.13 | `DuelLevelsTest`, `SimpleBotTest` (fyra), `GameSessionTest` | **visat** | Boten väljs i uppställningen och vinner mot en spelare som inte rör sig. Om långkörningen, se N2. |
| FX_R13.01 | `DuelSessionTest` (två) | **visat** | Alla nio talen räknas. En toppfart som bara är den senaste farten fångas (P12). Om flygtiden, se N7. |
| FX_R13.03 | `GameSessionTest`, `DuelSessionTest` | **visat** | |
| FX_R15.01 | `AudioTest` | **visat** | I logiken: en motor per skepp, starkare och högre med gasen, och 55 Hz, lägst av alla ljud. Ingen har hört det. |
| FX_R15.03 | `AudioTest` | **visat** | |
| FX_R15.07 | `AudioTest` | **delvis visat** | B8. |
| FX_R15.08 | `AudioTest` | **visat** | 32 röster, förtur, och rösterna frigörs. Att ljuden bara laddas vid start och att det finns 48 källor har jag läst, inte prövat (N6). |
| FX_R15.09 | `AudioTest` | **delvis visat** | B9. |
| FX_R15.10 | `AudioTest` | **visat** | Filerna läses ur `sounds/` vid start; det har jag läst i `GdxAudio`. Se N6. |
| FX_R15.11 | `AudioTest` | **delvis visat** | B8. |
| FX_R15.12 | `AudioTest` | **delvis visat** | B10. |
| FX_R16.01 | `GameViewTest`, `GameRenderTest` | **delvis visat** | B7. |
| FX_R16.05 | `GameSessionTest`, `InputMapperTest`, `GameRenderTest` | **visat** | Se N8. |
| FX_R16.14 | `GameSessionTest`, `InputMapperTest` | **visat** | I logiken. Vad tangentbordet klarar avgör provet. |

**De 17 krav som pågår** stämmer med sina tester och med tabellen i `omfang.md`, utom på en punkt om FX_R02.13 (N4). Fyra av dem har resten kvar i W3 själv (N3).

## Hinder

Inga. Inget klart krav saknar bevis. `check` är grön vid `dc3eca1` utan överhoppade tester. `soak` och `labb` är gröna.

## Brister

### B1. FX_R06.09 är delvis visat: bokföringen är prövad bara när spelare 1 skjuter

- **Vad:** I varje test som bokför träffar, skott eller nedskjutningar är det bara slot 0 som skjuter (`CannonTest` rad 270–296, `DuelSessionTest` rad 179–221). Det enda test där slot 1 skjuter ned någon är menyflödet i `GameSessionTest`, och där kontrolleras bara rubriken.
- **Kontrollerat:**
  - P4 bokför all skottskada på slot 0 i simuleringen.
  - P5 bokför varje nedskjutning på slot 0 i statistiken.
  - P15 bokför varje träff på slot 0.
  - Alla tre gick igenom `sim`, `session`, `ai`, `client-core` och `lab`.
- **Varför:** Planen räknar upp just detta som W3:s automatiska bevis (`genomforandeplan.md` rad 261). Resultatskärmen visar talen.
- **Åtgärd:** Ett test där spelare 2, och gärna spelare 3, skjuter och skjuter ned spelare 1. Kontrollera `Fired.slot`, `Damaged.by`, `Destroyed.by` och statistiken för båda, åt båda hållen.

### B2. FX_R08.12 är delvis visat: att den gemensamma kameran ramar in alla är inte prövat

- **Vad:** `GameViewTest` rad 99–147 prövar hur många rutor det blir och var de ligger. Det prövar inte vart den gemensamma kameran tittar eller hur mycket den visar. Bilden i `GameRenderTest` med en gemensam ruta visar Grottan.
- **Kontrollerat:**
  - Med P6 tittar kameran på spelare 1 i stället för mitt mellan skeppen. `client-core` och `renderTest` var gröna.
  - Den ritade `game-shared.png` var bit för bit lika med referensen (SHA-256 `77f1b353…`).
  - Min förklaring är antagen: Grottan är mindre än bilden, så kameran hålls kvar av banans kant och siktet syns inte.
  - P11 fångas, alltså gränsen för att dela bilden.
- **Varför:** Kravet säger att kameran ska rama in alla spelare.
- **Åtgärd:** Ett test på en bana som är större än bilden, med två skepp som står isär men ryms inom `camera.maxView`. Kontrollera att båda syns i rutan, att mitten ligger mellan dem, och att bilden följer med när det ena skeppet flyttar sig.

### B3. FX_R09.01.01 är delvis visat: "sista skepp kvar" är bara prövat med två spelare

- **Vad:** Alla tester av hur en match slutar har två spelare (`RespawnTest` rad 156–247). `DuelLevelsTest` prövar bara att tre och fyra spelare går att ställa upp. Långkörningen har matcher med tre och fyra spelare, men kontrollerar bara att de tar slut.
- **Kontrollerat:** Med P14 slutar duellen när det första laget är ute (`Duel.java` rad 44). Den gick igenom.
- **Åtgärd:** En match med tre spelare. När den första är ute fortsätter matchen. När den andra är ute vinner den tredje.

### B4. FX_R02.08 och FX_R05.12 är delvis visade: varje skaderegel har ett led som inte prövas

- **FX_R02.08, "farten vinkelrätt mot väggen":** Varje vägg i testerna träffas rakt framifrån (`DamageTest` rad 34–81, och W1:s `CollisionTest`). Med P1 räknas skadan på hela farten (`World.java` rad 254), och allt gick igenom.
- **FX_R05.12, "skadan ska bero på den inbördes rörelseenergin":** `DamageTest` rad 161–201 visar två fall. Vid 80 e/s blir det ingen skada, och över 1 400 e/s förstörs båda skeppen. Med P2 är skadan 1 000 över tröskeln vad energin än är (`ShipCollisions.java` rad 101), och allt gick igenom. Testets namn, "…ByTheEnergyOfTheImpact…", säger mer än det kontrollerar.
- **Åtgärd för FX_R02.08:** Två snedträffar mot väggen. Ett skepp som stryker längs väggen i hög fart, med under 80 e/s mot väggen, ska inte få någon skada. En snedträff med känd fart mot väggen ska ge (v⊥ − 80) · 0,5.
- **Åtgärd för FX_R05.12:** Två krockar över tröskeln med olika energi. Skadan ska stå i proportion till energin över tröskeln.

### B5. FX_R06.03 är delvis visat: taket "per skepp" är bara prövat med ett skepp

- **Vad:** `CannonTest` rad 164–180 har bara en skytt.
- **Kontrollerat:** Med P3 räknas taket över alla skepp (`Shots.java` rad 56). Det gick igenom.
- **Varför:** Med det felet slutar alla fyra i en duell att kunna skjuta så snart tolv skott är i luften.
- **Åtgärd:** Två skepp skjuter samtidigt, och vart och ett når tolv skott i luften.

### B6. FX_R09.04, FX_R09.10 och FX_R09.15 är delvis visade: det är inte prövat att uppställningen och regeluppsättningen når matchen

- **FX_R09.04:**
  - `GameSessionTest` rad 111–130 ger spelare 1 ett liv. Rad 281–294 prövar bara raderna i `DuelSetup`.
  - Med P7 får matchen regeluppsättningens liv (`GameMatch.java` rad 52), och testerna gick igenom. Boten vinner inom 300 s ändå.
- **FX_R09.10, "skada":**
  - Med P9 verkar regeluppsättningens skadefaktor inte (`Combat.java` rad 250), och testerna gick igenom.
  - Båda de medföljande regeluppsättningarna har skadefaktorn 1, och inget test prövar något annat värde.
- **FX_R09.15:**
  - Med P16 tas `setSpeed` bort i `GameMatch.java` rad 65, och testerna gick igenom.
  - Båda regeluppsättningarna har spelhastigheten 1.
- **Varför:** De delar som prövas fungerar: formatet, simuleringen och `Match`. Kravet gäller att duellen använder dem.
- **Åtgärd:** Tre kontroller i `GameSessionTest` eller ett test av `GameMatch`:
  - liven i världen efter starten är 1 och 3;
  - en regeluppsättning med skadefaktorn 0,5 halverar en träff;
  - en regeluppsättning med hastigheten 0,5 ger 60 steg per sekund.

### B7. FX_R16.01 är delvis visat: HUD prövas bara vid starten, och vapen och mål är fast text

- **Vad:** `GameViewTest` rad 175–197 läser HUD efter en bildruta. Då är skrov, sköld och bränsle lika med klassens värden.
- **Kontrollerat:** Med P10 visar HUD klassens skrov och sköld (`GameView.java` rad 369). Testerna gick igenom, också bildtesterna, eftersom `game-split.png` visar läget vid starten.
- **Fast text:** "Kanon (energi)" och "Mål: sista skepp kvar" är fasta strängar (rad 372 och 374). De tas inte från skeppets vapen eller från läget. Med ett vapen och ett läge blir texten rätt i dag.
- **Tolkning:** "Valt vapen med ammunition" läses som vapnets namn med energin som dess ammunition. Den tolkningen står inte bland preciseringarna.
- **Åtgärd:** Läs HUD efter en träff och efter en stöt med efterbrännaren. Ta vapnets namn ur `WeaponDef`. För fram tolkningen till beställaren, eller låt kravet gå tillbaka till pågår tills det finns fler vapen (W4).

### B8. FX_R15.07 och FX_R15.11 är delvis visade: musiken finns inte, och volymen för allt är inte prövad

- **FX_R15.11, "Ljudeffekter och musik":** `docs/material.md` rad 57 säger "Ingen musik finns ännu; den kommer i W9", och `docs/adr/0032` rad 15 säger samma sak. Ändå är kravet klart, och det som återstår står inte i tabellen i `omfang.md`.
- **FX_R15.07:**
  - `AudioTest` rad 283–303 prövar volymerna för effekter och gränssnitt.
  - "Ljud: allt" ändras och sparas i `GameSessionTest`, men inget test prövar att det ändrar ljudet. Med P8 verkar volymen för allt inte (`AudioDirector.java` rad 84), och testerna gick igenom.
  - Volymen för musik har inget att verka på.
- **Åtgärd:**
  - Sätt FX_R15.11 till pågår, med musiken kvar till W9.
  - Gör likadant med FX_R15.07, eller visa musikvolymen med ett ljud av slaget musik.
  - Lägg till ett test där "allt" på 0,5 halverar styrkan.

### B9. FX_R15.09 är delvis visat: ett ljud som inte går att starta tappas utan att loggas

- **Vad:** Enligt `AudioPort.java` rad 34 ger `play` tillbaka −1 när ljudet inte gick att starta. `AudioDirector.java` rad 303 har `if (id >= 0)` utan annars-gren, så ingenting loggas.
- **Kontrollerat:**
  - Jag disassemblerade `OpenALSound.play` i libGDX 1.14.2. Den kastar inget undantag när den misslyckas.
  - Den ger tillbaka −1 när den inte får någon källa, inte heller på ett andra försök. Den ger tillbaka 0 när det inte finns någon ljudenhet.
  - `GdxAudio` i den committade versionen skickar talet vidare.
- **Varför:** `AudioTest` rad 333–350 prövar ett undantag från porten, men libGDX misslyckas inte så.
- **Åtgärd:** Logga −1 på samma sätt som ett undantag, en gång per ljud. Pröva det med en `Recorder` som ger tillbaka −1.

### B10. FX_R15.12 är delvis visat: förteckningen anger fel typsnitt, och testet prövar inte källa och licens

- **Vad:** `docs/material.md` rad 55 anger "Arial 15 px … Apache License 2.0, som libGDX".
- **Kontrollerat:** `new BitmapFont()` (`TextPainter.java` rad 16) använder lsans-15 i libGDX 1.14.2. Burken innehåller `com/badlogic/gdx/utils/lsans-15.fnt` med `face="LSans"`, och inget Arial.
- **Inte kontrollerat:** Jag har inte hittat typsnittets licens i burken. libGDX:s POM anger Apache 2.0 för biblioteket. Att Liberation Sans brukar ges ut under SIL Open Font License är antaget.
- **Testet:** `AudioTest` rad 367–381 prövar bara att varje fil under `assets/` nämns inom backticks. Det prövar inte att källa och licens är ifyllda, och inte avsnittet "Utanför `assets/`".
- **Åtgärd:** Rätta raden med rätt namn och en kontrollerad licens. Låt testet kräva källa och licens på varje rad.

### B11. FX_R01.04 är delvis visat: två personer vid samma tangentbord är inte prövat

- **Vad testerna visar:**
  - Två till fyra spelare går att ställa upp på alla banor (`DuelLevelsTest` rad 54–70).
  - Två spelares tangenter ger skilda reglage (`InputMapperTest` rad 83–98).
  - `GameSessionTest` startar en match för två personer, men inget test styr en match med två personers tangenter.
- **Varför:** Planen rad 263 tar upp det tekniska provet "Tangentbord med två spelare: vilka tangenter går att hålla samtidigt", och `omfang.md` rad 65 lämnar frågan till en människa. Tills provet är gjort vet ingen om förvalets sex samtidiga tangenter fungerar på den här datorns tangentbord. FX_R02.06, som omfattar samma sak, står som pågår.
- **Åtgärd:** Gör provet med tangenttestaren och för in det med datum och vem som gjorde det. Annars får kravet stå som pågår tills den mänskliga kontrollen är gjord.

### B12. `omfang.md` och README säger mer än det som är visat

- **`omfang.md` rad 30:** "Varje klart krav åberopas av ett test som visar hela kravet." Det stämmer inte för de 15 kraven ovan.
- **Preciseringar som saknas i `omfang.md` (rad 54–61):**
  - Musiken väntar, fast FX_R15.07 och FX_R15.11 står som klara (B8).
  - Ammunitionskostnaden måste vara 0 (`docs/adr/0021` rad 22).
  - Vapen och mål i HUD är fast text (B7).
  - Vapenfästena är en lista över vapen (N7).
  - "Flygtid" och "bränsle" i statistiken (N7).
- **README:** Tre rader säger mer än som är visat:
  - Rad 27: "skada av … väggar och krockar … duellens slut" (B3, B4).
  - Rad 28: "statistik per spelare" (B1).
  - Rad 30: "delad och gemensam kamera, HUD, ljudstyrning" (B2, B7, B8).
- **README rad 31:** "Spelets skärmar ritade | Bildtesterna" skrevs vid `6509662`, när jämförelserna hoppades över. Från `dc3eca1` stämmer raden.
- **Åtgärd:** Justera texterna när B1–B11 är rättade.

## Noteringar

### N1. Granskad commit flyttades under granskningen

Vid `6509662` hoppades de fyra testerna i `GameRenderTest` över, genom `assumeTrue` i `RenderChainTest.java` rad 59. Bildpunkträkningarna före jämförelsen kördes ändå och gick igenom. Testet för FX_R16.04 består bara av jämförelser och kördes alltså inte alls.

Från `dc3eca1` körs alla fyra. Bildgranskarens invändning om FX_R08.12 och FX_R16.01 är därmed besvarad till formen. B2 och B7 visar att jämförelserna inte fångar det som saknades.

### N2. Långkörningen hittar inga låsta lägen, men Grottan avgörs aldrig mellan två botar

Av 1 000 matcher blev 386 oavgjorda, och ingen tog slut på tid.

Jag körde tre dueller i Grottan med fröna 1, 7 och 13. I alla tre dör båda skeppen i samma steg i varje liv. Med frö 1 avlossade båda 48 skott. Andra och tredje livet varar exakt 2 901 steg vardera. Matchen upprepar sig alltså spegelvänt och slutar alltid oavgjort.

I min körning av 180 matcher var 1 325 nedskjutningar skott och 116 krockar mellan skepp. `telemetrianalytiker` har kommit fram till samma sak (`telemetri.md`, inte committad).

README rad 29 säger "utan låsta lägen". Det stämmer med `SoakTest`:s mått: inga tal som inte är tal, inget skepp i en vägg, och tidsgränsen hålls. Det säger inget om huruvida matchen kan avgöras.

### N3. Grindens punkt 2 och 4 är inte uppfyllda

Punkt 2 kräver att varje Ska-krav i vågen är klart. 15 Ska-krav pågår.

Fyra av de 17 krav som pågår har resten kvar i W3 själv:
- FX_R02.04 och FX_R02.06: handkontroll, prövas av en människa.
- FX_R16.15: prövas av en människa.
- FX_R18.02: bedöms av `arkitekturvakt`.

De ska besvaras vid den här grinden eller flyttas med beställarens besked. `omfang.md` rad 65 hänvisar till `spelprov-protokoll.md`, som inte finns i den committade versionen.

### N4. FX_R02.13: en tidräknare går redan på datorns klocka

`omfang.md` rad 40 säger att det som återstår är "Musik och andra tidräknare som kommer". Men `GameMatch.java` rad 79 räknar de två sekunderna före resultatet i verkliga sekunder, inte i speltid. Det spelar liten roll, eftersom matchen redan är slut, men meningen stämmer inte.

### N5. FX_R02.07: handkontrollens knappar visas inte

För en spelare med handkontroll visar styrningsmenyn "–" för varje handling (`SettingsEditor.java` rad 134), och `keyFor` ger "handkontroll N" för alla handlingar. Knapparna som gäller visas alltså inte. Kravet talar om tangenter, så jag godtar det. Det hör till det som återstår av FX_R02.05 (W9).

Flyglabbets hjälprad säger "Esc: avsluta" (`LabHud.java` rad 132), men Esc går tillbaka till menyn (README rad 48).

### N6. FX_R15.08 och FX_R15.10: två saker vilar på läsning

- **Laddning:** Att ljud inte laddas eller skapas i spelslingan, och att det finns 48 källor, har jag läst i konstruktorn i `GdxAudio` och i `DesktopLauncher.java` rad 36. Inget test prövar det. `AudioPort` har ingen metod för att ladda, så `client-core` kan inte ladda något i spelslingan.
- **Utbyte:** `AudioTest` kräver att varje wav-fil är exakt det som dess parameterfil ger. En utbytt fil stoppar därför `quick`, och den som vill ändra ett ljud ändrar parameterfilen. I det levererade spelet läses filerna vid start och går att byta ut.

### N7. Tolkningar som inte står i `omfang.md`

- **FX_R03.01, "vapenfästen":** en lista över vapen där det första är huvudvapnet (`docs/adr/0021` rad 13). Fästena har inga lägen.
- **FX_R06.02:** ammunitionskostnaden måste vara 0 (`docs/adr/0021` rad 22).
- **FX_R13.01:** "flygtid" är de steg då skeppet är i spel och inte landat, och "bränsle" är förbrukat bränsle. P13 räknar alla steg som flygtid och går igenom, eftersom testet bara kräver mer än 2 s.
- **FX_R08.16:** "medan spelaren skjuter" betyder medan skjuttangenten hålls nere.

### N8. FX_R16.05: Esc gör inget på resultatskärmen

`GameFlow.back` (rad 308–327) har inget fall för resultatskärmen. Där finns bara "Till menyn", som väljs med Enter. Att Avsluta når `Gdx.app.exit` i fönsterprogrammets `Game` har jag läst, inte kört.

### N9. Två felaktiga uppgifter i texterna

- `omfang.md` rad 28 talar om "tre krav från andra vågor", men FX_R02.08, FX_R02.09 och FX_R05.12 har `vag: W3` i `krav.yaml`.
- README rad 26 säger "Skeppsklasser", men bara en klass levereras (`fighter.json`).

### N10. Det jag kontrollerade och som inte behöver rättas

- `krav.yaml` mellan `aa7af21` och `dc3eca1`: bara 58 statusrader har ändrats, och ingen text, prioritet eller våg. FX_R18.02 pågick redan.
- Inget krav är klart genom `manuell:`, och ingen rad "godkänt av" finns i W3.
- `CLAUDE.md`, `.claude/`, `docs/adr/0009`, krokarna, `kravtool` och `testkit` är oförändrade sedan `aa7af21`.
- Matrisen stämmer med `krav.yaml` (`kravCheck`).

## Vad som behövs från min sida

- **Inget hinder.** Grinden stoppas inte av kravrevisionen.
- **De 15 delvis visade kraven ska rättas i W3.** Antingen visar ett test det som saknas, eller så går kravet tillbaka till pågår med resten i `omfang.md`.
  - Testerna är små för B1–B7, B9 och B10; för B9 behövs också en rad kod i `AudioDirector`.
  - Pågår passar naturligt för B8 och B11.
- **Därefter justeras `omfang.md` och README** (B12).
- **Grindens punkt 2 och 4** (N3) avgörs inte av mig.

När det är gjort har jag inget mer att invända.
