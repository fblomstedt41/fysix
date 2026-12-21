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

## Gate review at 974ce11 (2026-11-30)

Reviewer: the agent `kravrevisor`. Reviewed commit: `974ce11`, compared with my first review above (`dc3eca1`). This section is in English at the customer's request; the sections above are left as they were written.

**Verdict: no blocker from me. 0 Blockers, 7 Flaws, 5 new Notes.**

- Of the 38 requirements now `klar` (done), **33 are shown and 5 are partly shown**: FX_R02.08, FX_R06.09, FX_R09.10, FX_R13.01 and FX_R16.01. None is `klar` without evidence.
- All 13 earlier planted faults that `58466ee` names are now caught. But 7 faults still pass the whole suite: P13 from the first review, and P1b, P2b, P17, P18b, P18c and P24, which I planted next to the old ones this time.
- Gate point 2 is not met: 19 Must requirements are `pågår` (in progress). Five of them have their remainder in W3.

### What I did

Run by me:

- **In the repo:** `./gradlew quick` was green. Output: `kravCheck: 409 requirements, 93 done, 127 cited by tests`.
- **In a private clone of `974ce11` in my scratchpad:**
  - `:sim:test :session:test :ai:test :client-core:test :lab:test` were green, 314 tests.
  - `:client-gdx:renderTest` was green, 30 tests.
- **25 planted faults**, one at a time, each reverted before the next (table below).
  - Faults in `sim` were run against `sim`, `session`, `ai`, `client-core` and `lab`.
  - Faults in `session` were run against `session` and `client-core`.
  - Faults in `client-core` were run against `client-core`. P17 and P18a–c were also run against `:client-gdx:renderTest`, and P17 also against `:desktop:test`.
- **`./gradlew :desktop:smoke` in a second private clone.** It was green, and its report says:
  - 8 055 frames in 67.8 s (119 per second);
  - a duel between two bots for 60.0 s, steps 0 to 7 198;
  - 74 sounds started by libGDX, 0 gamepads seen, 0 warnings or errors.
  - `~/.fysix2/` did not exist before or after the run.

Not run by me at `974ce11`: `check --rerun-tasks`, `labb` and `soak`. I rely on your runs, and I read `build/soak/rapport.md` and `build/soak/matcher.jsonl`.

Read:

- `58466ee`: its message and diff. Also `b4aa996`, `92ba40d`, `3a8da92` and `974ce11` with their tests, and `docs/adr/0034` and `0035`.
- `krav.yaml` against `dc3eca1`, the W3 matrix, `omfang.md`, `README.md`, `docs/material.md`, and `spelprov-protokoll.md` as committed.
- In `arkitektur.md`: the assessment of FX_R18.02. In `flyglabb.md`: the third re-review.
- In `bilder.md`: the fourth round. The five committed `game-*.png` match the SHA-256 sums approved there.

**Incident: the shared scratchpad.** The scratchpad turned out to be shared with other agents running at the same time.

- At the start I ran `rm -rf clone` and cloned the repo into `scratchpad/clone`.
- Another agent re-created that directory at 17:16 and wrote `ProtocolProbeTest.java` into it.
- My fault script ran `git checkout -- .` there several times before I noticed.
- I may have deleted or reset that agent's working copy.
- Nothing in the repo was touched. Every result in this section comes from `scratchpad/kravrevisor-W3/`.

**Working tree.** While I reviewed, other agents changed `arkitektur.md`, `bilder.md`, `flyglabb.md`, `spelprov-protokoll.md` and `telemetri.md` without committing. Those changes are not reviewed here unless I say so. My only change to the repo is this section.

### Planted faults

| # | Requirement | Change | Result |
|---|---|---|---|
| P1 | FX_R02.08 | Wall damage is based on the whole speed (`World.java` line 256) | Caught by `onlyTheSpeedTowardTheWallHurtsNotTheSpeedAlongIt` |
| P1b (new) | FX_R02.08 | The threshold uses the speed toward the wall, but above it the damage is based on the whole speed (same line) | **green** |
| P2 | FX_R05.12 | Crash damage is fixed at 1 000 above the threshold (`ShipCollisions.java` line 134) | Caught by `crashDamageGrowsWithTheEnergyOfTheImpact` |
| P2b (new) | FX_R05.12 | The reduced mass ma·mb/(ma+mb) is replaced by (ma+mb)/4 (`ShipCollisions.java` line 131) | **green** (N11) |
| P3 | FX_R06.03 | The cap on live shots is counted over all ships (`Shots.java` line 56) | Caught by `theLimitOfShotsInTheAirIsForEachShipOnItsOwn` |
| P4 | FX_R06.09 | All shot damage is booked on slot 0 (`Combat.java` line 241) | Caught by `CannonTest.hitsAndTheShipDestroyedAreBookedOnTheSecondPlayerWhenItShoots` and by `DuelSessionTest.whenTheSecondPlayerShoots…` |
| P5 | FX_R06.09 | Every kill is booked on slot 0 in the statistics (`MatchStats.java` line 71) | Caught by `whenTheSecondPlayerShoots…` |
| P15 | FX_R06.09 | Every hit is booked on slot 0 in the statistics (`MatchStats.java` line 65) | Caught by `whenTheSecondPlayerShoots…` |
| P24 (new) | FX_R06.09, FX_R13.01 | Every fired shot is counted on slot 0 in the statistics (`MatchStats.java` line 60) | **green** |
| P13 | FX_R13.01 | Flight time also counts time landed (`MatchStats.java` line 86) | **green** |
| P13d (new) | FX_R13.01 | Flight time also counts time destroyed (same line) | Caught by `whenTheSecondPlayerShoots…` |
| P6 | FX_R08.12 | The shared camera looks at player 1 (`GameView.sharedCentre`) | Caught by `theSharedCameraFramesEveryShipNotJustTheFirst` |
| P7 | FX_R09.04 | The match gets the rule set's lives, not the lives set per player (`GameMatch.java` line 52) | Caught by `theLivesSetPerPlayerAreTheLivesInTheMatch` |
| P8 | FX_R15.07 | The volume for everything has no effect (`AudioDirector.java` line 84) | Caught by `theVolumeOfEverythingScalesEverySound` |
| P9 | FX_R09.10 | The rule set's damage factor has no effect (`Combat.java` line 257) | Caught by `theRuleSetsDamageFactorScalesTheDamage` (in `sim`) |
| P10 | FX_R16.01 | The HUD shows the class's hull and shield (`GameView.java` line 401) | Caught by `theDisplayShowsWhatTheShipHasLeftAsItChanges` |
| P18a (new) | FX_R16.01 | The HUD speed is always 0 (`GameView.java` line 404) | Green in `client-core`. Caught by `renderTest`: 1 662 pixels differ in `game-shared.png` |
| P18b (new) | FX_R16.01 | The HUD fuel is the class's tank, not what is left (`GameView.java` line 403) | **green**, also with `renderTest` |
| P18c (new) | FX_R16.01 | The HUD always shows 3 lives (`GameView.java` line 406) | **green**, also with `renderTest` |
| P14 | FX_R09.01.01 | The duel ends when the first team is out (`Duel.java` line 44) | Caught by `withThreePlayersTheDuelGoesOnUntilOnlyOneIsLeft` |
| P16 | FX_R09.15 | `setSpeed` is removed (`GameMatch.java` line 65) | Caught by `theRuleSetsGameSpeedIsTheMatchsSpeed` |
| P17 (new) | FX_R09.10 | The match always gets the first rule set (Modern), whatever the setup chose (`GameMatch.java` line 63) | **green**, also with `renderTest` and `:desktop:test` |
| P19 (new) | FX_R06.01 | Shots are capped at the ships' hard cap again (`Combat.java` line 133) | Caught by `aShotLeavesAShipThatIsAtTheHardCap` |
| P20 (new) | FX_R02.09 | Ships may land on deadly walls again (`World.java` line 267) | Caught by `aProtectedShipDoesNotLandOnADeadlyWallAndIsDestroyedWhenItsProtectionEnds` |
| P21 (new) | FX_R04.20 | Two rounds of pushing apart instead of eight (`ShipCollisions.java` line 26) | Caught by `aShipLandingOnAStackAgainstAWallDoesNotSinkIntoIt` (0.236 e overlap) |

- P2 also made the moon and stack tests fail, and P9 the thin-wall test. That is a side effect: ships are destroyed that should not be.
- I did not run P11 and P12 again. Both were caught at `dc3eca1`, and their tests are unchanged.

### The earlier flaws

| Flaw | Now | What I found |
|---|---|---|
| B1 FX_R06.09 | **Partly open** | Fixed: slot 1 now shoots in `sim` and in `session`, and P4, P5 and P15 are caught. Open: the number of fired shots is checked only when slot 0 fires (`DuelSessionTest` lines 197 and 203), so P24 passes. Flight time without the landed time is not checked either (P13), which also concerns FX_R13.01. |
| B2 FX_R08.12 | Fixed | P6 is caught. |
| B3 FX_R09.01.01 | Fixed | P14 is caught. |
| B4 FX_R02.08, FX_R05.12 | FX_R05.12 fixed. FX_R02.08 **partly open** | FX_R05.12: P2 is caught. FX_R02.08: skimming along a wall is free (P1 caught). But the damage from an oblique hit is not checked: every damaging wall hit in the tests is head-on (`DamageTest` line 65), so P1b passes. My earlier action asked for both. |
| B5 FX_R06.03 | Fixed | P3 is caught. |
| B6 FX_R09.04, FX_R09.10, FX_R09.15 | FX_R09.04 and FX_R09.15 fixed. FX_R09.10 **partly open** | FX_R09.04: P7 is caught. FX_R09.15: P16 is caught. FX_R09.10: the damage factor is tested only in `sim` (`CannonTest` line 450), not through the duel as my action asked. The game-speed test changes `modern.json`, and Modern is the default (`GameSessionTest` line 341). So nothing shows that the rule set chosen in the setup reaches the match, and P17 passes. With that fault, a player who chooses Klassisk gets Modern physics. |
| B7 FX_R16.01 | **Partly open** | Fixed: hull, shield and energy are checked after a hit (P10 caught); the weapon comes from the ship's file; the goal as fixed text is now a precision (`omfang.md` line 68). Open: fuel and lives are read only at the start, when they equal the class and rule values, so P18b and P18c pass, also the image tests. The speed is checked only by an image (P18a). |
| B8 FX_R15.07, FX_R15.11 | Fixed | Both are `pågår` with the music in W9 (`omfang.md` lines 53–54). P8 is caught. |
| B9 FX_R15.09 | Fixed | A −1 is logged once per sound (`AudioDirector.java` lines 302–312), and `aSoundTheSystemRefusesWithoutThrowingIsLoggedToo` checks it. |
| B10 FX_R15.12 | Fixed | The requirement is `pågår`. `material.md` line 55 now says the licence is not checked. The remainder is W3 work. |
| B11 FX_R01.04 | Fixed | The requirement is `pågår` and waits for T1. |
| B12 Documents | **Open** | `omfang.md` line 30 says that every partly shown requirement got a test for its missing part or went back to `pågår`. That is not so for FX_R02.08, FX_R06.09, FX_R09.10 and FX_R16.01. Three README rows rest on them: line 27 ("skada av … väggar"), line 28 ("statistik per spelare") and line 30 ("uppställning", "HUD"). The precisions that B12 listed are now in `omfang.md` lines 66–70. |

**Actions:**

- **B1:** In `whenTheSecondPlayerShoots…`, check `b.shotsFired()` against the `Fired` events and `a.shotsFired() == 0`. Add a landed spell and check that it is left out of the flight time.
- **B4:** An oblique hit with a known speed toward the wall above 80 and a clearly higher total speed. The damage must be (v⊥ − 80) · 0.5.
- **B6:** Choose Klassisk in `GameSessionTest` and show that the match uses it. For example, compare the state sum at step 0 with a simulation made from `klassisk.json`, as `MatchDeterminismTest.theRuleSetIsPartOfTheStateFromTheStart` does.
- **B7:** Read the HUD after an afterburner burst (Bränsle 90) and after a lost life (Liv 2).
- **B12:** Adjust the texts when B1, B4, B6 and B7 are done, or set those four requirements back to `pågår`.

### The requirements reviewed

These are the requirements with new evidence or a new status. Each of the other 21 `klar` requirements has the same tests and the same verdict ("shown") as in my first review, and their tests pass.

| Requirement | Status | Verdict | Comment |
|---|---|---|---|
| FX_R02.08 | klar | **partly shown** | B4 (P1b). |
| FX_R02.09 | klar | shown | The new `RespawnTest` case catches P20. |
| FX_R02.14 | klar | shown | New test: a player still firing when the match ends does not skip the results. |
| FX_R05.12 | klar | shown | P2 is caught. On masses, see N11. |
| FX_R06.01 | klar | shown | P19 is caught. The test checks that the shot leaves the ship and is more than 500 e ahead after 2 s; it does not check 2 100 e/s exactly. |
| FX_R06.03 | klar | shown | P3 is caught. |
| FX_R06.09 | klar | **partly shown** | B1 (P24). |
| FX_R08.12 | klar | shown | P6 is caught. |
| FX_R09.01.01 | klar | shown | P14 is caught. |
| FX_R09.04 | klar | shown | P7 is caught. |
| FX_R09.10 | klar | **partly shown** | B6 (P17). |
| FX_R09.15 | klar | shown | P16 is caught. |
| FX_R12.01 | klar | shown | Adds a reference state sum for a bot duel. |
| FX_R12.13 | klar | shown | Adds: the bot finishes a landed ship on every level. |
| FX_R13.01 | klar | **partly shown** | Two faults pass. P24: fired shots for slot 1. P13: the flight time includes landed time, although `omfang.md` line 69 now defines flight time as time in play and not landed. In my first review P13 was a note (N7), because the definition was not settled then. |
| FX_R15.09 | klar | shown | B9. |
| FX_R16.01 | klar | **partly shown** | B7 (P18b, P18c). |
| FX_R02.10, FX_R04.20 | pågår | – | The new tests show the part built in W3; P20 and P21 are caught. |
| FX_R01.04, FX_R15.07, FX_R15.11, FX_R15.12 | pågår | – | Set back to `pågår` with their remainder in `omfang.md`. |

The new collision tests show what they cite:

- **`DamageTest`:** nine new tests for FX_R04.20; one of them also cites FX_R05.12.
  - Pushing moves both ships by the engine over the total mass: 450 e and 300 e/s after 3 s.
  - After a collision, no ship is left inside a planet or a moon.
  - Beside walls, in corners, in stacks and in rows, overlaps and jumps stay at or below 0.1 e.
  - Nothing is pushed into or through a wall 1 e thick.
  - Parked ships are pushed apart without an impact.
- **`CannonTest`:** `aShotLeavesAShipThatIsAtTheHardCap` shows FX_R06.01 at the hard cap.
- **`RespawnTest`:** `aProtectedShipDoesNotLandOnADeadlyWall…` shows part of FX_R02.09 and part of FX_R02.10.

### New findings

#### F1. `omfang.md` says 17 requirements are larger than the wave, but its table has 21 (Flaw)

- **What and where:** The heading on line 32 says "Större än vågen (17)". The table under it has 21 rows, and the matrix has 21 W3 requirements `pågår`.
- **Checked:**
  - Every one of the 21 is in the table, with what remains and the wave it comes in.
  - The four added rows (FX_R01.04, FX_R15.07, FX_R15.11 and FX_R15.12) agree with the matrix.
- **Why it matters:** The customer decides the gate from this document.

#### F2. The play-test protocol at `974ce11` does not tie FX_R01.04 to the check it waits for (Flaw)

- **What and where (`spelprov-protokoll.md` as committed):**
  - Line 96 marks FX_R01.04 as "Test", and line 98 marks FX_R15.07 as "Test". Both are `pågår` since `58466ee`.
  - T1 on line 106 names only FX_R02.06. Yet the remainder of FX_R01.04 (`omfang.md` line 52) is exactly T1.
  - Line 123 says the 17 requirements that are larger than the wave have no question in the protocol.
- **Why it matters:** Gate point 4 asks for one line per requirement that rests on the human check. Built from the committed protocol, the gate report would leave out FX_R01.04.
- **Seen, not reviewed:** The uncommitted working copy, which another agent rewrote during my review, ties FX_R01.04 to T1 (line 169) and marks FX_R15.07 as in progress (line 161).
- **Action:** Commit a protocol that agrees with the matrix.

### New notes

#### N11. Crash damage is checked only for ships of equal mass

P2b passes. The damage formula is checked for two fighters (`DamageTest` line 236); the heavy test class is used only below the threshold (line 128). W3 ships one class, so the game cannot show the difference yet; only the fuel makes the masses differ, and only by a hair. Add a hard crash between the fighter and the heavy class before a second class ships (W8).

#### N12. The smoke run fails only on a severe log line

- `SmokeRun.java` line 91 makes the run fail only on a SEVERE log line.
- A run that never reached a duel, or started no sound, would end with exit 0 (line 131). The README row on line 32 therefore rests on reading the report, not on the run's result.
- My run supports the row.
- Suggestion: let the run also fail if the duel lasts less than the set time, or if no sound started.

#### N13. FX_R18.02 cannot be closed by a review

`omfang.md` line 56 says the W3 remainder is that `arkitekturvakt` assesses the requirement. It has done so (`arkitektur.md` line 202). But an agent's assessment is neither a test nor a signed human check, so it cannot set the requirement to `klar`. Closing it needs the `archtest` rule that the review proposes, with planted faults.

#### N14. The soak at `974ce11`, from your run (report read, not rerun)

- 34 matches went to the time limit, against 0 before, all in Månringen.
- In Grottan with three players, slot 1 won all 111 matches, in about 24 s each.
- In Grottan with two players, 103 of 112 matches were drawn.
- README line 29 still holds as worded. `telemetri.md` was written at `dc3eca1`, so this belongs to `telemetrianalytiker`.

#### N15. Shots can now reach 2 100 e/s

- The only test of a shot against a thin wall (`CannonTest` line 360, without a requirement tag) fires at 600 e/s: 5 e per step against a wall 1 e thick. That already exercises the swept path.
- Nothing tests a shot at 2 100 e/s. By my reading this does not change FX_R04.18 (W1). I did not plant a fault here.

#### N16. The earlier notes

| Note | Now |
|---|---|
| N1 | Settled. |
| N2 | Still true, see N14. |
| N3 | Still true, see the list below. |
| N4 | Open. `GameMatch.java` line 81 counts the pause at the end of a match in real seconds, while `omfang.md` line 40 says only timers that are still to come remain. |
| N5 | Open. `SettingsEditor.java` line 134 still shows "–" for gamepad buttons, and `LabHud.java` line 132 still says "Esc: avsluta". |
| N6 | Unchanged. |
| N7 | Settled for the weapon mounts, the ammunition cost and the fuel. For the flight time, see FX_R13.01. The meaning of "while firing" in FX_R08.16 is still not in `omfang.md`. |
| N8 | Open. `GameFlow.back` (lines 331–350) has no case for the results screen. |
| N9 | Open. `omfang.md` line 28 still says "tre krav från andra vågor", and README line 26 still says "Skeppsklasser" though there is one class. |
| N10 | Holds. Since `dc3eca1`, `krav.yaml` has changed only in four status lines. W3 has no `manuell:` and, in the working tree, no "godkänt av". `CLAUDE.md`, `.claude/`, `docs/adr/0009`, the hooks, `kravtool` and `testkit` are unchanged. |

### Must requirements in W3 that are not `klar` (19)

Their remainder is in W3:

| Requirement | Waiting for |
|---|---|
| FX_R01.04 | Human check T1: which keys two players can hold at once on this computer. |
| FX_R02.04 | Human check T2: a real gamepad on this computer, in both steering modes. |
| FX_R02.06 | Human checks T1 (two players on one keyboard) and T2 (real gamepads). |
| FX_R15.12 | The builder: the font's source and licence checked (`material.md` line 55). |
| FX_R18.02 | A test, such as an `archtest` rule, or a signed human check (N13). |

Their remainder is in a later wave, as `omfang.md` says:

| Requirement | Waiting for | Wave |
|---|---|---|
| FX_R02.05 | Gamepad buttons that can be changed | W9 |
| FX_R02.10 | Checkpoints | W5, W7 |
| FX_R02.13 | Music and later timers (also N4) | W9 |
| FX_R03.02 | The mass of ammunition and cargo | W4, W7 |
| FX_R03.03 | The radar | W4 |
| FX_R03.08 | Hull repaired on a pad | W5 |
| FX_R04.20 | Free objects in collisions | W4 |
| FX_R07.14 | Start points per team | W8 |
| FX_R13.02 | Results after missions | W7 |
| FX_R15.02 | Sounds for pickup, refuelling, homing and more explosion sizes | W4–W8 |
| FX_R15.07 | The music volume; there is no music yet | W9 |
| FX_R15.11 | Music | W9 |
| FX_R16.04 | Choosing a ship; one class exists | W8 |
| FX_R16.06 | Resolution in a window; language | W5, W9 |

The two Should requirements in progress are FX_R06.08 (W5) and FX_R16.15 (human check T3, W3).

Gate point 2 asks that every Must requirement in the wave be `klar`. The 14 later-wave requirements need the customer's word to move. The five W3 requirements need the human check or the builder's work.

### What I could not check

- **What only a person can judge:** the window as a player sees it, the sound as heard, how the game feels, gamepads (the smoke run saw none) and which keys the keyboard can hold at once.
- **Suites I did not run:** `check --rerun-tasks`, `labb` and `soak` at `974ce11`.
- **libGDX with no sound device:** by my earlier disassembly, `OpenALSound.play` then returns 0, not −1. I have not checked whether that is logged anywhere (FX_R15.09).
- **The font's licence.**
- **Other platforms than macOS on Apple M1.**
- **The other agents' uncommitted changes.**

### Verdict

**No blocker from the requirement review. 7 Flaws:**

- B1, B4, B6, B7 and B12 are still partly or wholly open, and F1 and F2 are new.
- The 5 partly shown `klar` requirements (FX_R02.08, FX_R06.09, FX_R09.10, FX_R13.01, FX_R16.01) each need a test for the missing part or a return to `pågår`.
- Gate point 2 is not met while 19 Must requirements are `pågår`.
