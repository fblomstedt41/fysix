# Arkitekturgranskning W1

Granskare: `arkitekturvakt`. Datum: 2026-11-28. Granskad commit: `2845ef6` (ändringarna sedan `e16bb39`, fem commits).

**Omdöme: 1 Hinder, 9 Brister, 10 Noteringar.**

Modulgränserna håller: ingen modul når en annans `internal`, de rena modulerna är fria från libGDX, och `sim`, `format` och `session` innehåller inget av det determinismreglerna förbjuder. Arkitekturtesterna ser nu också libGDX-modulernas klasser.

Hindret är ett fel i flyglabbet som stoppar provflygningen: reglagepanelens första rad fäller programmet (H1).

De tre gränssnitten bör inte frysas som de står. `format.api` håller efter en ändring (B7). `sim.api` håller i sin form, men fyra saker i kontraktet måste avgöras först, eftersom de inte går att ändra efteråt (B1–B4). Av `session.api` bör bara `InputSource` och reprisens principer frysas nu; resten har ingen användare utanför testerna och kommer att ändras i W3 (B5, B6). Hela bedömningen står i avsnittet "Frysningen".

Vad det betyder för de krav som berör mitt uppdrag:

| Krav | Mitt omdöme |
|---|---|
| FX_R05.15 (klar) | Partiklarna ändrar inget i dag. Men att det är "sant genom typerna" stämmer inte: vyn går att göra om till simuleringen. Se B1. |
| FX_R04.03 (pågår) | Jag hittar inget hot i koden. Tillståndssumman täcker inte hela tillståndet. Se B2. |
| FX_R18.19, FX_R18.20 (pågår) | Händelserna lämnas mitt i steget utan skydd (B3). Ett kommando som avvisas förstör inspelningen (B5). |
| FX_R18.10, FX_R19.07 (klar) | Ingen kod bryter mot dem. Reglerna som bevisar dem har luckor just i libGDX-modulerna. Se B8. |
| FX_R18.25 (klar) | Följd: varje commit som ändrat ett `api`-paket har en beslutsnotering (0010 i `170963b`, 0011 i `9b68348`, 0012 i `cbd85ac`). |
| FX_R18.03 (klar) | Beroendetabellen, `moduler.md` och byggfilerna säger samma sak. `desktop` är mer än start. Se B9. |
| FX_R18.11 (klar) | Ett oanvänt värde i `tuning.json` är orsaken till H1. Övrigt i N5. |

## Vad jag kontrollerade

Kört:

- `./gradlew quick`: godkänd (allt var redan byggt; `kravCheck`: 408 krav, 42 klara, 52 åberopade av tester).
- `./gradlew :archtest:test --rerun-tasks`: godkänd, 20 tester.
- Samma import som `ArchitectureTest` gör, i ett eget program utanför repot: 13 klasser lästes ur `client-gdx`, 3 ur `desktop`, 20 ur `client-core`, 15 ur `format`, 8 ur `session`, 25 ur `sim`. `DrawListPainter` har fyra beroenden till `com.badlogic` registrerade.
- 42 små klasser utanför repot, ett tänkbart brott per klass, mot de byggda reglerna (`ArchitectureRules.class`): 15 i paketet `…desktop.probe`, kompilerade mot libGDX och lästa som klassfiler utan libGDX på klassvägen, och 27 i `…sim.internal.probe`.
- Två egna program mot de byggda klasserna i `format`, `sim`, `session` och `client-core`, med de medföljande `flyglabb.json` och `tuning.json`: panelens väg till simuleringen, tillståndssumman, vyn, matchens ackumulator, reprisformatet, och vad som händer när händelsemottagaren anropar simuleringen eller kastar.

Läst: `CLAUDE.md`, beslutsnoteringarna 0003 och 0007–0012, `docs/arkitektur/`, `docs/waves/W1/omfang.md`, hela genomförandeplanen, de krav som nämns här, all produktionskod i `format`, `sim`, `session`, `client-core`, `client-gdx` (de nya klasserna och `RenderPipeline`) och `desktop`, hela `archtest`, alla byggfiler, `LabRunner` och `DeterminismScene` i `lab`, och de tester som nämns.

Inte kört: `./gradlew check`, `run`, `labb` och bildtesterna. Jag har inte sett fönstret och inte tryckt på en tangent; H1 är visad genom att göra samma anrop som `FlightLab` gör, inte i programmet. Resten av `lab` har jag bara sökt i. Inget i repot är ändrat utom den här rapporten.

`docs/waves/W1/spelprov.md` skrevs av en annan agent medan jag arbetade. Dess fynd 1 är samma som mitt H1; vi har kommit fram till det var för sig.

## Läget per modul

| Modul | Läge |
|---|---|
| `format` | Banformat version 1 som poster, sträng läsning, versionsbyte prövat med en påhittad version. Javadoc finns. `Migration` visar Jacksons typ i ett gränssnitt som ska frysas (B7). |
| `sim` | `api` och `internal` är rätt delade; bara `Simulations` går från `api` till `internal`. Inget hot mot determinismen funnet i koden. Fyra saker i kontraktet bör ändras före frysning (B1–B4). |
| `session` | Bara ett `api`-paket, sju typer. Matchslingan är liten och rätt tänkt. Reprisdelen används bara av modulens egna tester (B5), och textformatet tål inte allt det skriver (B6). |
| `client-core` | Bara ett `api`-paket, fjorton typer. Ingen klass använder `Simulation` eller `Match`; kontrollerat med sökning. Av typerna är det fyra som `client-gdx` behöver (N1). |
| `lab` | Använder bara `sim.api` och `format.api`; kontrollerat med sökning. Arkitekturtesterna ser inte modulen (N9). |
| `archtest` | Tolv regler, tjugo tester, planterade fel för de tre nya reglerna. Läser libGDX-modulerna som klassfiler, och det fungerar. De nya reglerna om konsol och nätverk missar det som är naturligt att skriva i en libGDX-modul (B8). |
| `client-gdx` | `DrawListPainter`, `TextPainter` och `LabInterface` är tunna. Inga spelregler. En textrad och ett tal som hör hemma i `client-core` (N6). |
| `desktop` | `FlightLab` är programmets huvudslinga och bär logik som inget test når (B9). Felet i H1 sitter där. |
| Bygget | Tabellen `allowedModuleDependencies` stämmer med `moduler.md` och med varje moduls byggfil, rad för rad. |

## Frysningen: håller gränssnitten för W2–W10?

| Behov | Våg | Håller? | Kommentar |
|---|---|---|---|
| Bot som indatakälla | W3, W6 | Ja, med precisering | `InputSource.inputFor(tick, view)` räcker. Boten får inte veta sin plats; den måste få den när den skapas, och det bör stå i Javadoc. Kontraktet bör lova ett anrop per steg och plats, i platsordning (N2). `ai` ligger under `session` i beroendeordningen och kan därför inte själv implementera `InputSource`; `session` får göra om en bot till en källa. |
| Landning | W2 | Inte utan beslut | Landat läge måste synas i `ShipState`, som är en post. Med 0010 är varje nytt fält en ändring av ett fryst gränssnitt (B4). Händelsen "landat" är en ny variant och går bra. |
| Vapen och händelser | W3–W4 | Delvis | Nya varianter av `SimEvent` går bra, och den som har en uttömmande `switch` får kompileringsfel, vilket är rätt. Knapparna finns i `PlayerInput`. Det som saknas är en identitet för föremål som kommer och går (B4) och ett beslut om när händelser lämnas (B3). |
| Sandlådans kommandon | W2 | Ja | Nya varianter av `Command`. Reprisens text måste tåla deras innehåll (B6), och regeln "världen oförändrad vid fel" måste hålla för varje nytt kommando. |
| Snapshot och restore | W7, W10 | Ja, som tillägg | 0003 rad 26 tillåter det. Det kräver att bara `sim` implementerar `Simulation`, vilket är sant i dag (kontrollerat med sökning) men inte vaktas, och att tillståndssumman täcker allt som ska sparas (B2). |
| Banprognos (FX_R04.21) | W2, W6 | Ja, som tillägg | `gravityAt` svarar bara för nuet, och prognosen behöver kropparnas kommande lägen och krockkoden. Den hör därför hemma i `sim` som en ny fråga i `WorldView`, vilket frysningen tillåter. Frågan får inte röra stegets arbetsminne (`Mover`, `Walls.stamp`); det är ännu ett skäl för B3. |
| Fjärrspelare, värld begränsad till synfältet | W10 | Ja | Fjärrspelaren är en `InputSource`. Klienten behöver en egen `WorldView` byggd av nätdata och måste då kunna skapa tillståndsposterna; ta med det i beslutet i B4. |
| Flera skepp, lag, skeppsklasser, regler, frö | W3, W8 | Inte utan beslut | `Simulations.create(bana, värden, antal)` och `ReplayHeader` får fler uppgifter i W3. En ny fabriksmetod är ett tillägg; ett nytt fält i `ReplayHeader` är det inte (B4, B5). |
| Banformat: slungbonus, lag, material | W2–W5 | Ja | Versionsbyte finns. Det första kommer troligen i W2 eller W3, inte i W5 (N4). |

**Ändra före frysning, i den ordning jag skulle göra det:**

1. Låt `view()` lämna ett eget objekt som inte är simuleringen (B1).
2. Ta med avstämningsvärdena i `stateHash()` (B2).
3. Bestäm när händelser lämnas, och skydda steget (B3).
4. Bestäm hur tillståndsposterna får växa och vad som identifierar ett föremål (B4).
5. Flytta `Migration` till `format.internal` (B7).
6. Frys i `session.api` bara `InputSource` och reprisens principer; låt `Match`, `Recorder`, `Playback`, `Replay` och formen på `ReplayHeader` stå kvar som utkast (B5), och rätta textformatet (B6).
7. Skriv i en beslutsnotering vad frysningen tillåter: nya varianter av `Command` och `SimEvent`, nya enum-värden, nya frågor i `WorldView`, nya metoder i `Simulation` och `Simulations`. I dag står delar i 0003 och delar i 0010 (N2).

## Hinder

### H1. Ett tryck på reglagepanelens första rad fäller flyglabbet

**Var:** `assets/data/tuning.json` rad 4; `desktop/…/FlightLab.java` rad 195–200 och 143–149; `sim/…/internal/World.java` rad 104–108; `sim/…/internal/Tuning.java` rad 37–54; `client-core/…/TuningPanel.java` rad 32–37.

**Vad:** `tuning.json` börjar med värdet `ship.mass`. Varken simuleringen eller klienten använder det; det förekommer i ingen annan kod än ett test som läser filens första namn. Panelen listar alla värden i filen, så `ship.mass` är den rad som är vald när panelen öppnas. `FlightLab.apply` skickar varje värde som klienten inte känner igen till simuleringen som ett kommando. Simuleringen avvisar okända namn med `IllegalArgumentException`, `FlightLab.render` fångar felet och visar felskärmen, och därifrån går det bara att avsluta.

Kört, med samma anrop som `FlightLab` gör och de medföljande filerna: första raden är `ship.mass`, `ClientTuning.set` svarar nej, och `Match.advance` kastar `unknown tuning value 'ship.mass'`. Av filens 21 värden är det det enda som varken klienten eller simuleringen tar emot. Jag har inte sett det i fönstret.

**Varför:** Vågens mänskliga kontroll är att flyga och skruva på reglagen. Tab och sedan D avslutar provflygningen, och de inställda värdena går förlorade.

Felet har tre orsaker i arkitekturen. Valet mellan klientvärde och kommando är ett beslut som ligger i `desktop`, där inget test når det (B9). Namnen på värdena står på tre ställen (filen, `Tuning`, `ClientTuning`) utan att något jämför dem. Testerna i `sim`, `session`, `client-core` och `lab` bygger var sin egen uppsättning värden, alla utan `ship.mass`, så ingen prövar den medföljande filen genom panelen.

**Förslag (maskinellt):** Ta bort `ship.mass` tills något använder det. Lägg till ett test som läser `assets/data/tuning.json` och kräver att varje värde tas emot av precis en av klienten och simuleringen. Avgör också om ett avvisat kommando ska fälla hela flyglabbet eller bara loggas.

## Brister

### B1. Vyn är simuleringen: `WorldView` går att göra om till `Simulation`

**Var:** `sim/…/internal/World.java` rad 24 och 223–226; `docs/adr/0003` rad 24; `sim/…/api/WorldView.java` rad 9–10.

**Vad:** `World` implementerar både `Simulation` och `WorldView`, och `view()` returnerar `this`. Den som har en vy kan skriva `((Simulation) view).step(…)` utan att nämna något i `sim.internal`. Kört: `view instanceof Simulation` är sant, och ett steg genom vyn flyttar simuleringen till steg 1. Kört: regeln om `internal` ser det inte, eftersom båda typerna ligger i `api`.

**Varför:** 0003 säger att FX_R05.15 är sant genom typerna, och `WorldView` säger att den som håller en vy aldrig kan ändra något. Partiklar, kamera, botar och editor får alla en vy. Det är billigt att rätta nu och omöjligt att lova i efterhand.

**Förslag (maskinellt):** Låt `view()` lämna ett eget objekt som bara implementerar `WorldView`. Regel i `archtest`: ingen klass implementerar både `Simulation` och `WorldView`, och ingen klass i `clientcore`, `client.gdx` eller `desktop` anropar `Simulation.step`.

### B2. `stateHash()` täcker inte hela tillståndet

**Var:** `World.java` rad 233–252; `sim/…/api/Simulation.java` rad 41–46; `session/…/Playback.java` rad 28.

**Vad:** Summan räknas över stegnummer, skeppens läge, fart, riktning och svängfart, och de fria föremålens läge och fart. Avstämningsvärdena är inte med, fast de ändras av kommandon och styr allt som händer sedan. Kört: två simuleringar, där den ena fått `SetTuning("ship.thrustAccel", 900)`, har samma summa efter steget. Ett steg med gas senare skiljer de sig.

**Varför:** Javadoc lovar en kontrollsumma av hela tillståndet. Uppspelningen godkänner en inspelning på slutsumman ensam, så ett ändrat kommando i sista steget märks inte. I W10 ska summan upptäcka att två datorer glidit isär, och snapshot ska spara det summan täcker. Varje våg lägger till tillstånd (sköld, bränsle, tidräknare), och inget påminner om att det ska in i summan.

**Förslag (maskinellt):** Ta med de tolv värdena. Lägg till ett test som för varje namn i `Tuning` kräver att summan ändras av kommandot. Referensvärdet i `DeterminismTest` byts då i en egen commit av typen `golden`.

### B3. Händelser lämnas mitt i steget, och steget är oskyddat

**Var:** `Simulation.java` rad 15–16; `World.java` rad 95–162, särskilt 133–136, 150–154 och 160; `docs/adr/0010` rad 23.

**Vad:** 0010 bestämde att händelser lämnas under `step`, och att mottagaren inte får anropa simuleringen. Inget hindrar det.

- Kört: en mottagare som anropar `step` med samma stegnummer tas emot, eftersom numret räknas upp först sist. Det yttre anropet började på steg 392 och slutade på 394.
- Kört: kastar mottagaren när ett fritt föremål krockar har skeppet redan flyttats, men stegnumret är oförändrat. Samma steg går att ta om, och resultatet skiljer sig då från en ostörd körning.
- Läst: en mottagare som läser vyn ser en värld där en del föremål är flyttade och andra inte, med det gamla stegnumret.

**Varför:** Tidpunkten är en del av kontraktet och går inte att ändra efter frysning. FX_R18.19 säger "efter varje steg". I W3–W4 lyssnar ljud, effekter, statistik och uppdragstext, och det ligger nära till hands att slå upp det som träffades i vyn. Banprognosen i W2 blir en fråga i vyn som använder samma arbetsminne som steget.

**Förslag:** Samla händelserna under steget och lämna dem i ordning när stegnumret räknats upp. Det kostar en lista som återanvänds, och de tre fallen ovan försvinner. Väljer man att behålla beslutet i 0010: en flagga som gör att ett anrop inifrån mottagaren ger `IllegalStateException`, och en mening i Javadoc om vad som gäller när mottagaren kastar. Ett test för vart och ett av fallen.

### B4. Tillståndsposterna fryses som poster, men varje våg lägger till fält; föremål saknar identitet

**Var:** `sim/…/api/ShipState.java` rad 15–23, `FreeBodyState.java` rad 14–21, `BodyState.java` rad 15–23; `SimEvent.java` rad 49–58; `WorldView.java` rad 73–79; `session/…/ReplayHeader.java` rad 12; `docs/adr/0010` rad 26.

**Vad:** 0010 säger att ett nytt fält i en befintlig post är en ändring av gränssnittet, med beslutsnotering och nya referensfiler. `ShipState` behöver landat läge i W2; sköld, skrov, energi, levande eller inte, osårbarhet och lag i W3; bränsle i W5; skeppsklass i W8. `ReplayHeader` behöver frö och regeluppsättning i W3. Regeln kommer alltså att brytas i varje våg.

Föremål pekas dessutom ut på tre sätt: skepp med platsnummer, fria föremål med ordningsnummer "i banans ordning", väggar och kroppar med namn. `Collided.moverIndex` är ett ordningsnummer. I W2 ställer sandlådan ut föremål, och i W4 uppstår och försvinner skott och splitter. Då betyder samma nummer olika föremål i olika steg, och en händelse som sparats går inte att tolka.

**Varför:** Det är detta frysningen ska skydda mot. Bättre att besluta nu än att vänja sig vid att frysta gränssnitt ändras.

**Förslag:** Skriv i en beslutsnotering att poster som bara simuleringen skapar (`ShipState`, `BodyState`, `FreeBodyState` och händelserna) får nya komponenter som tillägg, eller gör tillståndstyperna till gränssnitt med frågemetoder. Väg in att nätklienten i W10 måste kunna skapa dem. Ge varje föremål ett nummer som aldrig återanvänds och använd det i både vyn och händelserna, eller skriv att ordningsnumret bara gäller inom steget. Låt formen på `ReplayHeader` vara utkast tills W3 vet vad den ska bära (B5).

### B5. `session.api` fryses i sin helhet, men bara `InputSource` är färdig för det

**Var:** `docs/arkitektur/granssnitt.md` rad 20–22 mot `docs/genomforandeplan.md` rad 121; `session/…/Match.java` rad 108–120 och 136–138; `Playback.java` rad 22–27; `docs/adr/0011` rad 14; `desktop/…/FlightLab.java` rad 111–115.

**Vad:** Planen fryser `InputSource` och `ReplayHeader` vid den här grinden. `granssnitt.md` och 0011 fryser hela paketet. Fem iakttagelser talar mot det:

1. **Reprisen har ingen användare.** `Recorder`, `Replay`, `Playback` och `ReplayHeader` används bara av `session`:s egna tester; kontrollerat med sökning. Inget program skapar ett huvud, och bygget har ingen programversion att sätta i det. `FlightLab.restart` skapar dessutom simuleringen ur värden som panelen ändrat, så en kontrollsumma av filen hade inte beskrivit det matchen startade med.
2. **Reprisen är inte en indatakälla.** 0011, `granssnitt.md` och Javadoc i `InputSource` säger att den är det. `Playback.run` går förbi både `Match` och `InputSource` och tar alla steg i ett anrop. Kommandon har ingen källa alls. Att se en repris i matchens takt går inte med det som finns.
3. **`Match.simulation()` lämnar ut hela simuleringen.** `FlightLab` anropar den sex gånger, alltid för `view()`. Den som har matchen kan stega simuleringen förbi inspelningen.
4. **Ett avvisat kommando förstör inspelningen.** `Match.step` tömmer kön och anropar lyssnarna innan simuleringen har tagit steget. Kört, i fallet från H1: inspelningen innehåller steg 0 två gånger, och uppspelningen kastar `IllegalArgumentException`.
5. **`Match` kommer att ändras.** Paus och spelhastighet (W3), telemetri (W3) och en server som äger simuleringen (W10) rör alla den klassen.

**Varför:** Ett fryst gränssnitt som inget program har använt är fryst på en gissning.

**Förslag:** Frys `InputSource`, med kontraktet i N2, och principerna för reprisen: huvudet bär programversion, kontrollsummor och antal platser; flyttal skrivs bit för bit; fel huvud eller fel slutsumma vägras. Låt `Match`, `Recorder`, `Playback`, `Replay` och formen på `ReplayHeader` stå som utkast tills ett program spelar in och spelar upp. Byt `simulation()` mot `view()`, `tick()` och `stateHash()`. Anropa lyssnarna när steget har lyckats. Låt kontrollsumman räknas ur den bana och de värden simuleringen faktiskt skapades med.

### B6. Reprisens textformat tål inte allt det skriver, och fel i filen ger fel sorts undantag

**Var:** `session/…/Replay.java` rad 79–112 (särskilt 82 och 103), 147–161 och 175; `Playback.java` rad 19–27.

**Vad:** Kört:

- Ett namn med mellanslag i ett kommando skrivs rakt ut. Filen går inte att läsa tillbaka.
- En radbrytning i programversionen ger en fil där nästa rad tolkas som ett annat fält.
- En skadad fil med ett reglagevärde utanför sitt intervall ger `IllegalArgumentException` ur `PlayerInput`, inte `ReplayException`.
- En fil vars första steg har nummer 5 läses in utan anmärkning; uppspelningen kastar sedan `IllegalArgumentException` ur simuleringen.

**Varför:** Både `read` och `Playback.run` lovar `ReplayException`, och `FlightLab` visar hur ett oväntat undantag slutar. I dag är namnen ofarliga, men sandlådans kommandon i W2 bär namn som en människa har skrivit.

**Förslag (maskinellt):** Bestäm hur text skrivs i formatet. Låt `read` kontrollera att stegen kommer i följd från noll och göra om `IllegalArgumentException` till `ReplayException`. Ett egenskapstest i `session`: slumpade inspelningar, också med besvärliga strängar, ska gå att skriva och läsa tillbaka lika. Läsning och skrivning kan samtidigt flytta till `session.internal`.

### B7. `format.api` visar Jacksons typ i ett gränssnitt som ska frysas

**Var:** `format/…/api/Migration.java` rad 3 och 24; `format/build.gradle.kts` rad 6; `format/…/api/Formats.java` rad 17.

**Vad:** `Migration.apply` tar och lämnar `com.fasterxml.jackson.databind.JsonNode`. Därför är Jackson ett `api`-beroende, och hela biblioteket ligger på kompileringsvägen för `sim`, `session`, `client-core`, `client-gdx` och `desktop`. Ingen annan modul kan ändå lämna ett versionsbyte: `Formats` läser med en privat, tom lista. Det enda som implementerar `Migration` är ett test i `format.internal`.

**Varför:** Ett fryst gränssnitt bör inte hänga på en typ som ett annat projekt äger. Jackson 3 har bytt paketnamn; den dag biblioteket byts ändras då ett fryst gränssnitt. Regeln att `sim` bara bygger på egen kod fångar användning i `sim` (kört), men för `session` och `client-core` finns ingen sådan regel.

**Förslag (maskinellt):** Flytta `Migration` till `format.internal` och gör Jackson till `implementation`. Versionsbyten registreras ändå inne i `format`. Planens tabell (rad 120) nämner `Migration` som fryst gränssnitt och behöver då en rad. Regel i `archtest`: inget `api`-paket nämner en typ utanför Java och spelets egna paket.

### B8. Reglerna mot konsolutskrift och nätverk missar det naturliga sättet att bryta mot dem i en libGDX-modul

**Var:** `archtest/…/ArchitectureRules.java` rad 161–171 och 189–195; `archtest/…/planted/sim/Violations.java` rad 134–152; `docs/adr/0011` rad 38.

**Vad:** Läsningen av libGDX-modulerna fungerar, och regeln om `internal` biter där: en klass i `desktop` som skapar en `World` fångas (kört). Men libGDX egna typer är okända för ArchUnit, eftersom biblioteket med avsikt inte ligger på klassvägen. Kört: `FlightLab` har `ApplicationAdapter` som överklass, och den i sin tur ingen. En regel som frågar om en libGDX-typ ärver något får därför alltid nej.

Kört, ett brott per klass i paketet `…desktop.probe`:

| Brott | Fångas |
|---|---|
| `System.out::println` som metodreferens | ja |
| `printStackTrace()` på spelets eget `FormatException` | ja |
| `java.net.http.HttpClient` | ja |
| `printStackTrace()` på `GdxRuntimeException` | **nej** |
| `Gdx.app.log(…)` och `Gdx.app.error(…)`, som skriver till konsolen | **nej** |
| `System.console().printf(…)` | **nej** |
| `new PrintStream(new FileOutputStream(FileDescriptor.out))` | **nej** |
| `Thread.dumpStack()` | **nej** |
| `Gdx.net.newClientSocket(…)` och `Gdx.net.sendHttpRequest(…)` | **nej** |
| `java.nio.channels.SocketChannel.open()` och `DatagramChannel.open()` | **nej** |
| `javax.net.ssl.SSLContext` | **nej** |

Regeln om egen kod i `sim` biter som den ska: Jackson som fält, som vektor och som typargument fångas, och `javax.xml` likaså (kört).

De planterade felen för de tre nya reglerna ligger alla i `planted.sim` och använder bara Javas egna typer. Inget planterat fel prövar en klass som lästs som klassfil eller som använder libGDX.

**Varför:** FX_R18.10 och FX_R19.07 är klara med de här reglerna som enda bevis, och 0011 säger att de gäller hela spelet. Ingen kod bryter mot dem i dag; kontrollerat med sökning efter varje rad i tabellen. Men `Gdx.app.log` och `Gdx.net` är det första en libGDX-programmerare griper efter, och de går igenom.

**Förslag (maskinellt):** Förbjud anrop till en metod som heter `printStackTrace` utan argument, vem som än äger den. Förbjud `com.badlogic.gdx.Application.log`, `error` och `debug`, `System.console`, `Thread.dumpStack` och `FileDescriptor.out` och `err`. Lägg `com.badlogic.gdx.Net`, paketet `com.badlogic.gdx.net`, `javax.net`, `java.rmi` och kanalerna för uttag och datagram i `java.nio.channels` till nätverksregeln. Planterade fel för libGDX-fallen kan ligga bland testerna i `client-gdx` och läsas som klassfiler, på samma väg som produktionskoden.

### B9. Flyglabbets logik ligger i `desktop`, utan test

**Var:** `desktop/…/FlightLab.java` rad 111–115, 153–188 och 195–200; rad 56 och 175–176; `desktop/build.gradle.kts` rad 3; `docs/arkitektur/moduler.md` rad 34; `client-gdx/src/test/…/RenderProbe.java` rad 220–237.

**Vad:** Byggfilen säger att bara fönstrets uppsättning ligger i `desktop`, `moduler.md` säger "Programmets start", och klassens egen kommentar säger att bara koppling ligger där. I `FlightLab` ligger:

- beslutet om ett ändrat värde hör till klienten eller ska bli ett kommando (rad 195–200), det som går fel i H1;
- regeln att panelens tangenter bara verkar när panelen är öppen (rad 160–173);
- omstart med ändrade värden (rad 111–115);
- vad som sker i en bildruta och i vilken ordning: stega, släpp ut partiklar för skepp 0, flytta partiklar, logga (rad 174–187);
- en lista som fylls med alla händelser varje bildruta och aldrig läses (rad 56, 175–176).

`desktop` har inga tester. `RenderProbe` bygger upp samma koppling en gång till för bildtesterna, så bildtesterna kör inte programmets kod. Beroendetabellen ger `desktop` bara `client-gdx`, men `FlightLab` importerar tjugo typer ur `format`, `sim`, `session` och `client-core`, som följer med genom kedjan av `api`-beroenden.

**Varför:** Jag påpekade samma sak om demon i W0 (N7). Nu är klassen 250 rader, och det enda hindret i vågen sitter i den. I W2 kommer sandlåda, zoom och banprognos, och i W3 menyer; var och en hamnar här om inget ändras.

**Förslag (maskinellt):** En klass i `client-core` som äger matchen, partiklarna, panelen och valet mellan klientvärde och kommando, och som för varje bildruta tar emot gången tid, tangenternas läge och skärmens storlek och lämnar en ritlista och textrader. `FlightLab` blir då fönster, filer och anrop, och `RenderProbe` kan använda samma klass. Regel i `archtest`: klasser i `desktop` får bara bero på `client.gdx`, `clientcore.api`, libGDX och Java.

## Noteringar

### N1. `clientcore.api` och `session.api`: allt är publikt, och ingen av modulerna har ett `internal`-paket

**Var:** `client-core/src/main/java/…/clientcore/api/` (14 typer); `docs/arkitektur/moduler.md` rad 11.

`moduler.md` säger att spelmodulerna är uppdelade i `api` och `internal`. Två av fyra har bara `api`. Regeln i `archtest` godtar det.

Räknat med sökning: `client-gdx` använder fyra av typerna i `clientcore.api`, nämligen `DrawList`, `FrameContext`, `Palette` och `Ring`. `Starfield` används bara av `SceneBuilder`. De övriga nio används bara av `FlightLab` och, utom `Control` och `Controls`, av `RenderProbe`.

Det som bör vara `api` är det `client-gdx` ritar efter, och ingången från B9. `Starfield`, `Particles`, `Camera`, `CameraState`, `ClientTuning`, `TuningPanel`, `LabHud` och panelens tangenter i `Control` är då inre delar. `LabHud`, `TuningPanel` och panelvärdena i `Control` hör dessutom till flyglabbet och inte till spelet. `clientcore.api` fryses i W2; gör uppdelningen innan dess, annars fryses fjorton typer där fem hade räckt. I `session` kan läsning och skrivning av reprisen ligga i `internal` (B6).

### N2. `sim.api` och `InputSource`: det som återstår att säga i kontraktet

- **Okända knappbitar tas emot** (`PlayerInput.java` rad 34–44). Jag tog upp det i W0 (N2), och 0010 svarar inte. Att börja strängt och lätta senare går efter frysning; det omvända går inte.
- **`SetTuning` kontrollerar namnet men inte värdet.** NaN, noll och negativa tal tas emot. Panelen kan ge negativa värden: steget är 0,05 för små tal och det finns ingen gräns. Vilka värden som är giltiga är en del av kontraktet "världen oförändrad vid fel". Jag har inte prövat vad negativa värden gör med fysiken.
- **`InputSource`** (`InputSource.java` rad 13–20) säger inte att källan anropas en gång per steg och plats, i platsordning, före steget. En bot med egen slump är beroende av det. Den säger inte heller att källan inte får veta sin plats.
- **`Simulations.create(bana, värden, antal)`** får fler uppgifter i W3: frö, regler, skeppsklass och lag per plats. 0010 nämner fröet. Skriv att nya fabriksmetoder är tillägg.
- **Vad frysningen tillåter** står på två ställen: 0003 (nya händelser, nya frågor, `snapshot` och `restore`) och 0010 (nya varianter). Samla det i en lista, och vakta med en regel att bara `sim` implementerar `Simulation`.
- **`package-info.java` i `sim.api`** (rad 2 och 6–7) säger fortfarande att gränssnittet är ett utkast från W0 enligt 0003 och att `EventSink` är enda vägen ut. Detsamma som i W0 (N1).
- **Ritningen mellan stegen** räknar framåt längs farten (`SceneBuilder.java` rad 48), i stället för mellan två kända lägen. Ett skepp som just studsat ritas då upp till ett steg in i väggen. Det är ett rimligt val med en levande vy, men det står inte i någon beslutsnotering.

### N3. Hot mot determinismen som reglerna inte ser

Ingen kod i `sim`, `format` eller `session` bryter mot något av detta; kontrollerat med sökning efter `hashCode`, `String.format`, `getProperty`, `getenv` och statiska fält.

Kört, ett brott per klass i paketet `…sim.internal.probe`. Det här går igenom alla regler:

| Hot | Går igenom |
|---|---|
| Ordning eller värde ur minnesadresser | `hashCode()` på ett enum-värde, på ett objekt och på en post med ett enum-fält; `Objects.hash(…)`; sortering på `Object::hashCode` |
| Miljö | `System.getenv`, `System.getProperty`, `Runtime.availableProcessors()`, `Runtime.freeMemory()`, `ProcessHandle.current().pid()`, `ManagementFactory` |
| Språkinställning | `String.format` utan angivet språk |
| Filsystem | `File.list()`, `Files.list(…)` |
| Trådbundet eller svagt tillstånd | `ThreadLocal`, `WeakReference` |
| Kringgående | anrop genom reflektion; ett statiskt `final`-fält av föränderlig typ |

Det mesta stod kvar i omgranskningen av W0. Det som är nytt och värt en regel är raden om `hashCode`: `SimEvent.Collided` har två enum-fält, och den som i W3 vill jämföra två körningars händelser genom att summera `hashCode()` får ett värde som Java inte lovar är lika mellan körningar. I mina tre körningar var det lika; att det kan skilja är alltså antaget, ur hur Java definierar `hashCode` för enum-värden. `TickInput` och kommandona innehåller bara tal och text och är inte berörda.

**Förslag (maskinellt):** Förbjud anrop till `hashCode` och `Objects.hash` i de deterministiska modulerna, och typerna `java.io.File`, `java.nio.file`, `java.lang.management` och `ThreadLocal`. En vitlista för `sim`, som jag föreslog i W0, hade täckt alla rader utom reflektion.

**Flyttal och ordning.** Jag hittar inget hot. `sim.internal` använder bara `double` och `StrictMath`; det enda `float` är reglagen, som breddas. Summor går i banans ordning, kommandon i listans ordning, skepp före fria föremål. Kropparnas läge räknas ur stegnumret med samma uttryck för "nu" och "nästa steg". Java 21 räknar flyttal lika på alla plattformar.

**Matchens ackumulator** (`Match.java` rad 87–101) påverkar inte förloppet. Den avgör hur många steg som tas per bildruta, och varje steg får sitt eget indata, som spelas in. Kört: `advance(NaN)` låser matchen för gott; nästa hela sekund ger noll steg, och `alpha()` är NaN. libGDX lämnar inte NaN som tidssteg så vitt jag vet (antaget), men en rad som avvisar det kostar inget.

**`Walls.stamp`** (`Walls.java` rad 104–118) räknar upp ett heltal per sökning. Efter drygt fyra miljarder sökningar slår det runt, och en sökning hoppar då över kanter som aldrig setts förut. Det är samma på alla datorer, och en match når inte dit; men botmatcher som återanvänder en simulering länge kan göra det. Läst, inte kört.

### N4. Banformatet och datafilerna

- **Ett versionsnummer för tre slags filer.** `FormatVersion.CURRENT` gäller banor, avstämningsvärden och skeppsformer. När banformatet får version 2 saknar `tuning.json` och `fighter.json` ett versionsbyte från 1 och avvisas, om inte tomma versionsbyten registreras för dem. Läst i `JsonCodec.java` rad 72–75 och 86–95, inte kört.
- **Det första versionsbytet kommer före W5.** 0010 rad 40 säger att material per vägg i W5 blir det första. `omfang.md` lägger slungbonus i W2 och lag vid startpunkten i W3. Mekanismen är bara prövad med en påhittad version.
- **Versionsbytet måste själv skriva det nya numret** i trädet (`JsonCodecMigrationTest` rad 37). Glöms det får posten det gamla numret, och `Formats.writeLevel` skriver ut det. `JsonCodec` kan sätta numret själv.
- **`TuningSet.value`** (`TuningSet.java` rad 31) anger källan "tuning" i felet, inte filens namn.
- **Klientens och simuleringens värden ligger i samma fil.** Reprisens kontrollsumma för datafilerna ändras alltså när någon ändrar `camera.zoom`. När fler filer kommer i W3 måste det också vara bestämt i vilken ordning de räknas in.

### N5. Oanvänt och sådant som lagts in i förväg

| Vad | Var | Läge |
|---|---|---|
| `ship.mass` | `assets/data/tuning.json` rad 4 | Används inte; orsaken till H1 |
| `mass` på fria föremål | `FreeBodyDef`, `FreeBodyState`; `World.java` rad 325 | Krävs i filen och visas i vyn, men påverkar ingenting förrän W4 |
| Listan `events` | `FlightLab.java` rad 56, 175–176 | Fylls och töms, läses aldrig |
| `Replay.toBytes()` | `Replay.java` rad 192–194 | Används inte, inte heller i tester |
| `FormatException.source()` | `FormatException.java` rad 29–31 | Används inte, inte heller i tester |
| `InterfacePainter.NONE` | `RenderPipeline.java` rad 81 | Används inte längre |
| `FormatVersion.isReadable` | `FormatVersion.java` rad 25–27 | Bara i tester; `JsonCodec` gör samma kontroll själv |
| `Formats.writeLevel` | `Formats.java` rad 39–41 | Bara i ett test; första användaren är editorn i W5 |
| `ProbeScene` | `client-gdx/src/main/…/render/` | Produktionskod som bara testerna använder, sedan demon togs bort |
| `BUTTON_`-konstanterna och `isHeld` | `PlayerInput.java` rad 19–28, 52–54 | Bara i tester; överenskommet gränssnitt sedan W0 |
| Reprisdelen av `session` | se B5 | Bara i tester; leverans enligt planen |
| `failOnNoDiscoveredTests = false` | `fysix.java-base.gradle.kts` rad 49 | Kvar sedan W0 (O8) |

De tre sista raderna är avsiktliga eller redan kända. Alla poster i `gradle/libs.versions.toml` används.

### N6. Samma tal och text på flera ställen; avstämningsvärden i koden

- **Referenshöjden 720** står i `Camera.java` rad 14 och en gång till i `LabInterface.java` rad 13. De räknar olika: `LabInterface` låter aldrig skalan gå under 1, `Camera` gör det. På en skärm lägre än 720 bildpunkter krymper världen men inte texten. `LabInterface` bör fråga `Camera.screenScale`.
- **Tangenterna står på tre ställen:** `Keys.java` rad 13–25 väljer dem, `LabHud.java` rad 118–120 beskriver dem i hjälptexten, och `LabInterface.java` rad 46 har "W/S väljer, A/D ändrar" som egen text. Den sista raden är text som bestäms i `client-gdx`, tvärtemot klassens egen kommentar.
- **Avstämningsvärden i koden**, utöver dem `omfang.md` redan nämner: gränsen 1,0 e/s för att en krock ska bli en händelse (`Mover.java` rad 24), avtoningens början vid 80 % av räckvidden (`Bodies.java` rad 124), färgerna i `Palette`, styrkorna 0,18 och 0,12 och minsta storlekarna i `SceneBuilder`, åldersgränserna 0,25 och 0,6 i `Particles`, stjärnornas ruta på 160 bildpunkter, och 20 000 partiklar, som står i både `FlightLab` och `RenderProbe`.
- `LabHud`, `LabInterface` och `DesktopLauncher` har svensk text i koden. Det hör till språkstödet i W5.

### N7. Dokument, tabell och kod

Tabellen `allowedModuleDependencies`, tabellen i `moduler.md` och byggfilerna säger samma sak för alla tio moduler; jämfört rad för rad. `granssnitt.md` stämmer med koden för de typer den nämner, och "tolv regler" stämmer. Avvikelser:

- **Planens gränssnittstabell** (rad 120–121) heter `LevelCodec`, `Migration`, `Validator`; koden har `Formats`, `Migration`, `LevelChecks`. Den fryser `InputSource` och `ReplayHeader`, medan `granssnitt.md` fryser hela `session.api` (B5).
- **Planens modultabell** saknar `lab` och ger fortfarande `testkit` labbköraren. Stycket om W1 längre ned är rättat.
- **0011 rad 14** och `granssnitt.md` rad 21 säger att reprisen är en indatakälla (B5).
- **`granssnitt.md`** nämner inte `Match.InputListener`, `Match.step` och `Match.simulation`, och inte det i `client-gdx` som `desktop` använder: `RenderPipeline`, `WorldStage.Painter`, `DrawListPainter`, `TextPainter`, `LabInterface`.
- **`moduler.md` rad 34** anger att `desktop` beror på `client-gdx`. Det stämmer för byggfilen men inte för koden (B9).
- **`package-info.java` i `format.api`** (rad 5) säger att modulen inte beror på något; den beror på Jackson.
- **Beroendefiguren** i `moduler.md` (rad 47–50) har kvar den tvetydiga linjen från `editor-core` (W0 N11).

Inget kontrollerar att tabellen och `moduler.md` fortsätter säga samma sak.

### N8. `WorldView` skapar poster vid varje fråga

**Var:** `World.java` rad 279–338; `client-core/…/Particles.java` rad 117–126.

0010 säger att det duger för W1 och ska mätas innan det ändras. Underlag för den mätningen: `Particles.update` frågar efter gravitationen en gång per partikel, vilket ger tre nya objekt, och efter varje kropp tre gånger per partikel, vilket ger tre nya `BodyState`. Med taket 20 000 partiklar och banans kroppar blir det några hundra tusen objekt per bildruta i värsta fall. Det är räknat, inte mätt. I steget skapas ett funktionsobjekt per föremål (`World.java` rad 135 och 152). FX_R18.17 är ett Bör-krav i W4. Det som rör frysningen är bara att frågor utan minnestilldelning får läggas till, och det får de.

### N9. `lab` syns inte för arkitekturtesterna

**Var:** `archtest/…/ArchitectureTest.java` rad 42–44 och 56–61; `docs/adr/0012` rad 11.

0012 säger att labbet bara använder `sim`:s och `format`:s publika gränssnitt. Det stämmer i dag, kontrollerat med sökning, men `lab` är inte med i importen och `World` har en publik konstruktor. **Förslag (maskinellt):** läs `lab`:s klasser på samma sätt som libGDX-modulernas och låt regeln om `internal` gälla dem. Modulen behöver inte läggas på `archtest`:s klassväg.

### N10. Iakttaget utanför mitt uppdrag, till `kravrevisor`

- FX_R18.09 (klar) säger att en match spelas in som "startläge, frö och indata". Reprisen bär varken frö eller startläge, bara kontrollsummor. 0010 förklarar fröet; startläget förklaras inte.
- FX_R18.23 (klar): inget program skapar ett reprishuvud, och bygget har ingen programversion (B5).
- FX_R18.10 och FX_R19.07 (klara) vilar på regler med luckorna i B8.
- FX_R05.15 (klar) åberopar regeln om `internal`, som inte ser B1.

## Uppföljning av W0

| Fynd i W0 | Läge |
|---|---|
| B2, resten av determinismreglerna | Till största delen stängd. `GregorianCalendar`, `File.lastModified`, `java.util.random`, `UUID.randomUUID`, `identityHashCode`, parallella strömmar, `Arrays.parallelSort`, `groupingByConcurrent` och `Properties` har nu regler och planterade fel. Kvar: raderna i N3. |
| B3, regeln om `internal` ser inte klienten | Stängd för spelets kod: `session`, `client-core`, `client-gdx` och `desktop` läses, och ett brott i `desktop` fångas (kört). Kvar: `lab` (N9). |
| N1, N2, frågor före frysning | Besvarade i 0010 utom okända knappbitar och `package-info` (N2). |
| N3, determinismens räckvidd | `session` omfattas. `ai` återstår när modulen skapas i W3. |
| N6, `FrameContext` och `Ring` i libGDX-modulen | Stängd; flyttade till `clientcore.api`. |
| N7, demon är mer än fönsterstart | Kvar, och större (B9). |
| O4, `allowEmptyShould(true)` | Stängd; borttagen. |
| O6, glödens styrka på tre ställen | Stängd; `RenderPipeline.STANDARD_GLOW`. |
| O8, `failOnNoDiscoveredTests` | Kvar (N5). |

## Grinden

Ett Hinder: H1. Det är litet att rätta.

Bristerna B1–B7 gäller det som ska frysas och bör vara avgjorda innan gränssnitten märks som frysta i `granssnitt.md`. B8 och B9 gäller regler och placering och ska rättas i vågen. Efter rättning behöver jag se om `sim.api`, `session.api` och `format.api`, och `archtest`.

## Omgranskning 2026-11-28, commit eaad823

Granskad commit: `eaad823` (en commit efter `2845ef6`). Texten ovan är oförändrad.

**Omdöme: 0 Hinder, 2 Brister, 7 Noteringar. H1 och B1–B9 är åtgärdade, B6 till största delen. Grinden kan passeras för min del.** Den ena bristen är ny och bör vara rättad, eller stå i protokollet, före provflygningen (OB1). Den andra är text i det som fryses (OB2).

### Vad jag kontrollerade

Kört:

- `./gradlew quick`: godkänd (65 tester i `sim`, 16 i `session`, 39 i `client-core`, 17 i `format`, 12 i `lab`, 20 i `archtest`; `kravCheck`: 408 krav, 40 klara, 53 åberopade). Första körningen föll i `:archtest:test` och `:lab:test` med `NoSuchFileException` för en fil under `build/test-results`; ingen testrad hade fallerat, och körningen direkt efter gick igenom. Antaget: en annan agent körde bygget samtidigt i samma katalog.
- Mina tidigare prov på nytt mot de nya klasserna, och nya: 51 provklasser mot de byggda reglerna i `archtest` (24 i `…desktop.probe`, 27 i `…sim.internal.probe`), och ett program som kör `LabSession` med de medföljande filerna genom panelen, omstart, stopp och inspelning, samt stegets mottagare, tillståndssumman, vyn, matchen och reprisens läsning med elva skadade filer.

Läst: `docs/adr/0013`, ändringarna i `docs/arkitektur/`, hela `LabSession`, `World`, `Tuning`, `Simulation`, `Simulations`, `Match`, `Replay`, `ReplayHeader`, `Recorder`, `Playback`, `TuningPanel`, `FlightLab`, `FlightFiles`, ändringarna i `Mover`, `JsonCodec`, `ArchitectureRules`, `ArchitectureTest`, de planterade felen och byggfilerna, och testerna `SimApiContractTest` och `LabSessionTest` till de delar som nämns.

Inte kört: `check`, `run`, `labb` och bildtesterna. Jag har inte sett fönstret. Krockmodellens fysik har jag inte bedömt; den hör till `flyglabb-domare`. Inget i repot är ändrat utom det här avsnittet.

### Fynden i första rapporten

| Fynd | Läge | Underlag |
|---|---|---|
| H1 `ship.mass` fäller flyglabbet | **Åtgärdad** | Kört: panelen har 20 rader, och ett steg upp och två ned på varje rad stoppar inte labbet. Värdet är borta ur filen. `LabSession.load` (rad 171–182) kräver att filen har precis de värden spelet använder, och `LabSessionTest` prövar det mot de medföljande filerna. |
| B1 vyn är simuleringen | **Åtgärdad** | Kört: `view() instanceof Simulation` är falskt; vyn är en privat inre klass. Test: `theViewIsNotTheSimulation`. |
| B2 `stateHash()` | **Åtgärdad** | Kört: för vart och ett av de tolv värdena ändras summan av kommandot, och fröet ingår. |
| B3 händelser mitt i steget | **Åtgärdad** | Kört: händelsen från steg 232 lämnas när vyn står på 233; `step` inifrån mottagaren ger `IllegalStateException`; efter en mottagare som kastar är världen lika med en ostörd körning, också ett steg senare. `World.step` (rad 102–137) kontrollerar allt innan något ändras, och `finally` tömmer listan och släpper flaggan. Se ON1 om vad det betyder för `Match`. |
| B4 poster och identitet | **Åtgärdad genom beslut** | Vyn, tillståndsposterna, `SimEvent` och `Command` fryses inte nu. Kontrollerat med sökning: posterna skapas utanför `sim` bara i tester, som 0013 säger. Bedömningen står nedan. |
| B5 `session.api` | **Åtgärdad** | Bara `InputSource` och `ReplayHeader` fryses. `Match` lämnar ut vy, stegnummer och summa. Kört: efter ett avvisat kommando innehåller inspelningen steg 0 och 1 och går att spela upp. Programmet spelar in: kört, en flygning som börjat om med ändrat värde får `SetTuning` i steg 0 och spelas upp till samma slut. Rest: Javadoc i `InputSource` (OB2). |
| B6 reprisens textformat | **Till största delen åtgärdad** | Kört: mellanslag i ett namn och radbrytning i huvudet går inte att skapa; fel reglagevärde, fel stegföljd, saknad frörad och noll spelare ger `ReplayException`. Rest i ON2. Eftersom `Replay` och `Playback` inte längre fryses och inget program läser en inspelning räknar jag resten som notering. |
| B7 Jackson i `format.api` | **Åtgärdad** | `Migration` ligger i `format.internal` och Jackson är `implementation`. Kört: en klass utanför `format` som använder `Migration` fångas av regeln om `internal`. |
| B8 regler för konsol och nätverk | **Åtgärdad** | Kört: alla åtta rader som gick igenom förra gången fångas nu, lästa som klassfiler kompilerade mot riktiga libGDX. Rest i ON4. |
| B9 logik i `desktop` | **Åtgärdad** | `FlightLab` är 130 rader fönster, tangenter och ritning och importerar bara `clientcore.api` och `client.gdx`. `RenderProbe` kör samma `LabSession`. Inget vaktar att det förblir så (ON4). |

Av noteringarna är N1 åtgärdad: `client-core` har ett `internal`-paket, och varken `client-gdx`, `desktop` eller deras tester når det (kontrollerat med sökning; en provklass i `desktop` som gör det fångas). Ur N5 är listan i `FlightLab`, `Replay.toBytes`, `FormatException.source` och `InterfacePainter.NONE` borta och `ProbeScene` flyttad. N3, N4, N8, N9 och N10 är som förut.

### Nya och kvarstående brister

#### OB1. Panelen kan ge simuleringen ett värde den avvisar, och då stannar flyglabbet (ny)

**Var:** `client-core/…/api/LabSession.java` rad 311–315 och 293–295; `client-core/…/internal/TuningPanel.java` rad 65–78; `sim/…/internal/Tuning.java` rad 81–83; `client-core/src/test/…/LabSessionTest.java` rad 117–141.

**Vad:** 0013 lät simuleringen avvisa gravitationsfaktorer över 2, och lät ett fel stoppa labbet. Panelen har ingen övre gräns. Kört med de medföljande filerna: femton tryck uppåt på `gravity.shipFactor` ger 2,081, steget avvisas, och labbet visar "Flyglabbet stannade: tuning value 'gravity.shipFactor' must be within 0 to 2". R börjar om med filens värden, så allt som ställts in under flygningen är borta ur programmet. Detsamma gäller `gravity.freeBodyFactor`. Flygningen sparas och går att spela upp (kört), men filen med "värden som gällde" anger 2,081, som simuleringen aldrig tog emot.

Testet `everyRowOfThePanelCanBeChangedBothWaysWhileFlying` prövar ett steg upp och två ned per rad och ser därför inte gränsen.

**Varför:** Det är samma slags fel som H1, mildare: det tar femton tryck, felet förklarar sig, och R hjälper. Men `gravity.shipFactor` är ett av de tre värden som protokollet för provflygningen ber beställaren pröva, och att dubbla gravitationen är ett naturligt försök.

**Förslag (maskinellt):** Låt panelen fråga simuleringen innan ändringen skickas, till exempel genom en publik fråga i `Simulations` bredvid `tuningNames()`, och låt ett värde som inte tas emot stanna vid det förra, med en rad i loggen. `Simulations` fryses nu; en ny metod är ett tillägg. Test: håll "mer" och sedan "mindre" i tvåhundra tryck på varje rad; labbet ska aldrig stanna. Rättas det inte före provflygningen bör gränsen stå i protokollet.

#### OB2. Texten i det som fryses är inte färdig (kvar från N2 och B5)

**Var:** `session/…/api/InputSource.java` rad 6–9 och 13–20; `sim/…/api/PlayerInput.java` rad 34–44; `sim/…/api/package-info.java` rad 2 och 6–7; `docs/adr/0013` rad 34–47.

**Vad:** Fyra saker i gränssnitt som fryses vid den här grinden:

- `InputSource` säger fortfarande att en inspelning är en indatakälla, vilket 0013 rad 62 säger är fel. Den säger inte att källan anropas en gång per steg och plats, i platsordning, före steget, och inte att källan får sin plats när den skapas. En bot med egen slump bygger på det.
- `PlayerInput` tar emot okända knappbitar. Efter frysning går det att lätta på en kontroll men inte att skärpa den. Det behövs ett beslut, åt vilket håll som helst.
- `package-info.java` i `sim.api` säger att gränssnittet är ett utkast från W0 enligt 0003 och att `EventSink` är enda vägen ut.
- 0013 säger vad som får läggas till i det som är utkast, men inte i det som fryses. `Simulations` kommer att behöva fler fabriksmetoder i W3 (regler, skeppsklass och lag per plats), och `Simulation` får `snapshot` och `restore` enligt 0003. Skriv att nya metoder där är tillägg.

**Varför:** Det är det här som fryses. Allt är text och ändrar ingen signatur, så det går att rätta i samma commit som taggen förbereds.

### Noteringar

**ON1. En mottagare som kastar ger ett steg som är taget men inte inspelat.** `Match.java` rad 118–124. Sedan B3 rättades betyder ett undantag ur `simulation.step` inte längre att steget uteblev. `Match` hoppar då över lyssnarna. Kört: efter en kastande mottagare och ett steg till vägrar `Recorder.finish` med "step 232 is numbered 233", och hela inspelningen är förlorad. 0013 säger att bara steg simuleringen tagit emot spelas in; här spelas ett sådant steg inte in. I flyglabbet kan det inte hända, eftersom mottagaren där är tom. **Förslag (maskinellt):** anropa lyssnarna när stegnumret har ökat, också om mottagaren kastade; ett test i `MatchTest`.

**ON2. Resten av B6.** Kört: en fil vars kommando har ett okänt namn eller ett negativt värde läses in, och `Playback.run` kastar sedan simuleringens `IllegalArgumentException`, inte `ReplayException` som 0013 lovar för allt som är fel i en fil. Läsningen godtar också två slutrader, steg efter slutraden och extra fält i ett reglage; uppspelningen vägrar dem på slutsumman, med ett meddelande som pekar åt fel håll. `Replay.requireMatches` jämför inte fröet (kört), och huvudet "det som finns nu" måste ändå bära ett; en simulering skapad med fel frö vägras först på slutsumman.

**ON3. `LabSession` gör åtta saker.** 464 rader, varav ungefär 200 kod: läsa och kontrollera filer, panel, omstart, stopp och återstart, zoom, tidmätning, inspelning och text till skärmen. Det är rimligt för W1, och den stora vinsten är att allt nu är testat. Ordningen i `frame` hittar jag inget fel i: engångstrycken tas alltid, ändringar köas före stegen, och en flygning avslutas innan nästa börjar. Före sandlådan i W2 bör inläsningen och inspelningen bli egna klasser i `internal`, annars blir det här nästa `FlightLab`. Smått:

- `view()` (rad 458–463) används bara av tester.
- `Flight` lämnar ut `Replay`, så `desktop` anropar en typ ur `session` (`FlightFiles.java` rad 45). Texten hade räckt.
- Zoomens gränser och takt (rad 99–102) och stopptexterna är tal och text i koden.

**ON4. Arkitekturreglerna.**

- Kört: `Gdx.app.getApplicationLogger().log(…)`, `new com.badlogic.gdx.utils.Logger(…).info(…)` och `java.rmi` går fortfarande igenom. `printStackTrace(PrintWriter)` fångas nu också, fast det inte skriver till konsolen; det är strängt men enkelt.
- De två påhittade typerna `com.badlogic.gdx.Application` och `Net` ligger på `archtest`:s klassväg. När produktionskodens klassfiler läses pekar deras hänvisningar till de namnen därför på de påhittade typerna. Reglerna går på namn, så det ändrar inget i dag (kört: `Gdx.app.log` i en riktig klassfil fångas), men den som skriver en regel som frågar efter en metod eller ett arv hos de typerna får svar från fel klass.
- Rättningarna av B9 vaktas inte. Kört: en klass i `desktop` som anropar `Simulations` eller `Match.submit` går igenom alla regler. Förslaget från B9 står kvar: klasser i `desktop` får bara bero på `client.gdx`, `clientcore.api`, libGDX och Java. `lab` syns fortfarande inte (N9).

**ON5. `ReplayHeader` fryses med fem fält.** Det håller om det W3 behöver lägga till (regeluppsättning, skeppsklass och lag per plats) går in som datafiler under kontrollsumman eller som kommandon i steg 0, på det sätt `LabSession` nu gör med ändrade värden. Bestäm det när W3 börjar; annars ändras en fryst post. Programversionen är i dag den fasta texten `"w1-dev"` (`FlightLab.java` rad 27), så kontrollen skiljer inte två byggen åt förrän i W9. Det hör till `kravrevisor` och FX_R18.23.

**ON6. Fel utanför `frame` får fel förklaring.** `DesktopLauncher.java` rad 33–39 fångar varje `RuntimeException` ur `new Lwjgl3Application(…)`, som också kör hela huvudslingan, och loggar "Fönstret kunde inte öppnas. Är skärmen i viloläge?". `LabSession.frame` fångar sina egna fel, men `scene`, textraderna och ritningen ligger utanför. Läst, inte kört. Det fanns redan i `6c6759f` och jag såg det inte förra gången.

**ON7. Kvar ur N5 och N6.** `mass` utan verkan, `FormatVersion.isReadable` bara i tester, `failOnNoDiscoveredTests`. Referenshöjden 720 står kvar på två ställen och "W/S väljer, A/D ändrar" är fortfarande text i `client-gdx` (`LabInterface.java` rad 13 och 46). Nya tal i koden: `RESTING_FACTOR` och `PUSH_OUT_PASSES` i `Mover.java` rad 31 och 33.

### Är uppdelningen i 0013 rimlig inför W2–W10?

Ja. Den fryser det som har visat sig hålla och som allt annat vilar på: stegets kontrakt, indata, fabriken, indatakällan och banformatet. Den lämnar det som säkert ändras.

- **Det frysta nämner utkast**: `TickInput` bär `Command`, `EventSink` tar `SimEvent`, `view()` lämnar `WorldView`. Det hänger ihop så länge man läser det som att signaturerna och tidpunkterna är frysta medan mängden varianter och frågor växer. Skriv den meningen i `granssnitt.md`.
- **Utkast till W4 för vyn och händelserna** stämmer med när föremål börjar skapas och försvinna. Boten i W3 skrivs då mot ett utkast; det går bra i samma repo, och kroken kräver ändå en beslutsnotering för varje ändring i ett `api`-paket.
- **Regeln "nytt fält sist i en post, med en rad i en beslutsnotering"** fungerar så länge bara `sim` skapar posterna. Det är sant i dag och bör bli en regel i `archtest` innan nätklienten i W10 behöver skapa dem.
- **`Match`, `Replay`, `Recorder` och `Playback` till W3** är rätt: paus, spelhastighet och boten kommer då, och ON1 och ON2 visar att de inte är färdiga.
- **Planen** säger fortfarande att `SceneBuilder` fryses i W2. Den ligger nu i `clientcore.internal`; det som fryses i W2 är `DrawList` och `Palette`, som `granssnitt.md` säger. Planens tabell är inte ändrad.

Det enda jag skulle lägga till före taggen är texterna i OB2.

### Grinden

Inget Hinder. För min del kan grinden passeras när:

1. OB1 är rättad, eller gränsen 2 för gravitationsfaktorerna står i protokollet för provflygningen;
2. texterna i OB2 är rättade, eller står som öppen punkt i grindrapporten med beslutet om knappbitarna.
