# Arkitekturgranskning W2

Granskare: `arkitekturvakt`. Datum: 2026-11-29. Granskad commit: `1974bc3` (ändringarna sedan taggen `wave-1`, `4f1269a`; fem commits).

**Omdöme: 0 Hinder, 4 Brister, 9 Noteringar. Grinden kan passeras för min del, när B1 är avgjord i en beslutsnotering och B2–B4 är rättade eller står som öppna punkter med beslut.**

Modulgränserna håller. `client-gdx` är orörd i vågen, `desktop` har fått fem rader koppling, och allt nytt ligger i `sim`, `format`, `session` och `client-core`. Det som frystes vid W1 är inte ändrat annat än genom tillägg. Versionsbytet av banformatet är gjort enligt reglerna. Banprognosen läser utan att ändra något, och jag hittar inget nytt hot mot determinismen.

Bristerna gäller annat. Frysningen av `DrawList` och `RenderStage` har inget beslut bakom sig, och två frågor måste avgöras först (B1). Avstämningsfilen har ändrats så att äldre filer vägras, utan versionsbyte (B2). Värden ur datafilerna når kod som inte tål dem (B3). `LabSession` delades inte som 0014 lovade, och `World` har fördubblats (B4).

## Vad jag kontrollerade

Kört:

- `./gradlew quick`: godkänd. 96 tester i `sim`, 20 i `session`, 61 i `client-core`, 17 i `format`, 12 i `lab`, 20 i `archtest`; `kravCheck`: 409 krav, 55 klara, 71 åberopade.
- Samma import som `ArchitectureTest` gör, i ett eget program: 33 klasser lästes ur `sim`, 16 ur `format`, 8 ur `session`, 29 ur `client-core`, 12 ur `client-gdx`, 3 ur `desktop`. Mina 51 provklasser från W1 på nytt mot de byggda reglerna.
- Egna program mot de byggda klasserna, med de medföljande filerna:
  - banprognosen frågad före varje steg och inifrån händelsemottagaren i 90 sekunders flygning, jämförd med en körning utan frågor; prognosen jämförd med den bana skeppet sedan tog;
  - sandlådans kommandon i ordning, avvisade kommandon, taket för fria föremål, namnen;
  - banfiler i version 1 och 2, också felaktiga, och en bana med mycket stor räckvidd;
  - `LabSession`: varje panelrad 40 steg upp, 80 ned och 40 upp, 450 utställda föremål och 21 explosioner, uppspelning av den inspelade flygningen;
  - `LabSession` med avstämningsfilen från `wave-1`, och med tre värden i dagens fil satta till noll eller negativt.

Läst: beslutsnoteringarna 0014–0019, `docs/waves/W2/omfang.md`, `docs/arkitektur/`, hela `World`, ändringarna i `Bodies`, `Mover`, `Tuning`, `LevelRules`, `sim.api`, `format`, `Replay`, hela `LabSession`, `AutoZoom` och `SceneBuilder`, ändringarna i `Controls`, `Camera`, `FlightLab` och `Keys`, `DrawList`, `Palette`, `FrameContext`, `RenderStage`, `GlowStage`, och kraven i kapitel 8 och 14 som nämns.

Inte kört: `check`, `run`, `labb` och bildtesterna. Jag har inte sett fönstret. Fysiken i landning, fartak, klämning och slungbonus har jag inte bedömt; den hör till `flyglabb-domare`. Inget i repot är ändrat utom den här rapporten.

## Läget per modul

| Modul | Läge |
|---|---|
| `format` | Banformat version 2 med versionsbyte, exempelfil i version 1 och beslutsnotering. `FormatVersion` har ett nummer per slags fil. Avstämningsfilens innehåll har ändrats utan att dess nummer gjort det (B2). |
| `sim` | `Simulation`, `Simulations`, `TickInput`, `PlayerInput` och `EventSink` är orörda. Utkasten har fått tillägg: två kommandon, fyra händelser, fyra frågor i vyn, ett fält i `ShipState`. `World` är 851 rader (B4). Flykthastighetens tabell tar sin storlek ur banfilen utan gräns (B3). |
| `session` | Bara `Replay` är ändrad: två nya kommandorader. `InputSource` och `ReplayHeader` är orörda. |
| `client-core` | `AutoZoom` ny i `internal`. `LabSession` är 639 rader (B4). Klientens värden kontrolleras inte när filen läses (B3). `DrawList`, `Palette` och `FrameContext` är orörda sedan W1. |
| `client-gdx` | Ingen ändring i produktionskoden. Fortfarande tunn. |
| `desktop` | `FlightLab` skickar explosionsfronterna till ritkedjan, `Keys` läser fyra tangenter till. Importerar bara `clientcore.api` och `client.gdx`; kontrollerat med sökning. |
| `archtest` | Orörd. Reglerna går på paket och omfattar därför de nya klasserna; importen ser dem (kört). Det som återstod efter W1 återstår (N9). |
| Bygget | `allowedModuleDependencies`, byggfilerna och beroendekolumnen i `moduler.md` är oförändrade och säger samma sak. |

## Det som frystes vid W1

| Gränssnitt | Ändrat i W2? | Bedömning |
|---|---|---|
| `Simulation`, `Simulations`, `TickInput`, `PlayerInput`, `EventSink` | Nej | – |
| `SimConstants` | `MAX_FREE_BODIES` tillagd | Tillägg. Se N3 om att taket är en konstant. |
| `InputSource`, `ReplayHeader` | Nej | – |
| Banformatet | Version 2: `BodyDef.slingBonus` | Ändring av ett fryst format, gjord enligt reglerna: `LevelV1ToV2`, `levels/v1/minimal.json` kvar bland testerna, beslutsnotering 0019 och `granssnitt.md` i samma commit (`89b783d`). Kört: en fil i version 1 läses som version 2 med bonusen 0; en fil i version 2 utan fältet avvisas med fältets namn. |
| `FormatVersion` (gällde sedan W0) | `CURRENT` och `isReadable` borttagna; `LEVEL`, `TUNING`, `SHIP` tillagda | Inte ett tillägg, men beslutat i 0019, och ingen utanför `format` använde det borttagna (kontrollerat med sökning). Uppdelningen håller: ett nytt slags fil får sitt eget nummer, och `JsonCodec` sätter numret efter varje versionsbyte. Den svarar på det jag tog upp i W1 (N4). |
| `Command`, `SimEvent`, `WorldView`, `ShipState` (utkast till W4) | Tillägg | Nya varianter och frågor, och `landed` sist i `ShipState`, som 0013 tillåter. `SetTuning` har fått ny Javadoc ("from this step on") som stämmer med koden. |

Varje commit som ändrat ett `api`-paket har sin beslutsnotering: 0016 i `893cb6d`, 0017 i `d8da3c4`, 0018 i `f618bd0`, 0019 i `89b783d`.

## Brister

### B1. `DrawList` och `RenderStage` ska frysas, men inget beslut säger vad som fryses eller svarar på de öppna frågorna

**Var:** `client-core/…/api/DrawList.java` rad 17 och 131–149; `Palette.java` rad 7–23; `FrameContext.java` rad 12; `client-gdx/…/render/RenderStage.java` rad 8–9 och 19; `docs/adr/0007` rad 48–50; `docs/arkitektur/granssnitt.md` rad 24–27; `docs/genomforandeplan.md` rad 122 och 238.

**Vad:** Planen och 0014 fryser `DrawList` och `RenderStage` vid den här grinden. Inga av dem är ändrade i vågen, och ingen av vågens fem beslutsnoteringar nämner dem. `granssnitt.md` säger fortfarande "utkast, fryses W2" för sex typer. Tre saker är oavgjorda:

1. **Färgerna räcker inte för W3.** `Palette` har åtta värden, och alla är roller: bakgrund, vägg, kropp, skepp, låga, glöd, rök, ljus. FX_R14.19 tillåter högst åtta grundfärger och kräver att spelare och lag skiljs åt med färg och form. W3 har två till fyra spelare. Det finns alltså ingen färg kvar att ge den andra spelaren utan att antingen gå över åtta eller göra om roller till kulörer.
2. **`RenderStage` har en känd lucka.** 0007 lade frågan till "före grinden för W2": en rak kedja med en inbild, där steget inte får binda ett eget mål, kan inte uttrycka glöd i två steg (W9). Den är inte besvarad. `GlowStage` är fortfarande en platshållare i ett steg.
3. **`FrameContext` kommer att växa.** Den är en post med bredd, höjd och vågfronter. W4 och W9 behöver mer per bildruta: ljuskällor (FX_R14.12), ljusböjning nära kroppar, blixt, och effektnivåer från 0 till 100 % (FX_R14.16). Med regeln från 0010 är varje nytt fält en ändring av ett fryst gränssnitt.

**Håller `DrawList` för W3–W10?** Ja, i sin form, om det sägs vad som är tillägg:

| Behov | Våg | Går det? |
|---|---|---|
| Färg per spelare och lag | W3, W8 | Inte med dagens `Palette`; se punkt 1 |
| Form per spelare | W3 | Ja; skeppets kontur är en `Polyline` |
| Text i världen (namn över skepp, meddelandetavla) | W3, W7 | Ingen form finns; en ny variant av `Shape` |
| Fyllda ytor (zoner, plattor, delar av moderskepp) | W5, W8 | Bara cirklar kan fyllas; en ny variant |
| Linjebredd per form | W3, W9 | En bredd per lista i dag; en ny konstruktor i `Polyline`, och för posterna `Disc` och `Dot` en andra konstruktor |
| Lager (värld, radar och kantpilar som inte förvrängs) | W4 | Listan är platt och har bara ordning. Det går med en lista per lager: en för världen och en för det som ritas efter förvrängningen |
| Sprites | – | Behövs inte; bildstilen är linjegrafik |
| Många små former (2 000 lätta föremål, 20 000 partiklar) | W4 | En post per form och bildruta. En variant som bär många punkter i ett fält kan läggas till när mätning visar behovet |

Varje rad utom den första är ett tillägg, och `DrawListPainter` har en uttömmande `switch`, så en ny variant ger kompileringsfel där den ska ritas. Det som saknas är meningen som säger att nya varianter, nya färger och nya konstruktorer är tillägg, och hur lager uttrycks.

**Varför:** Ett gränssnitt som fryses utan beslut fryses av en rad i en tabell. Färgfrågan kommer i första veckan av W3.

**Förslag, före frysning:**

- En beslutsnotering som säger: `DrawList` fryses med sina tre former; nya varianter av `Shape`, nya värden i `Palette` och nya konstruktorer är tillägg; ett lager är en egen lista; `strength` är täckning, inte ljusstyrka.
- Avgör färgmodellen: antingen är `Palette` kulörer, och roller som "vägg" och "spelare 2" pekar på en kulör, eller så ändras FX_R14.19:s tal. Det första kräver att värdena byter namn, och det bör göras innan de fryses.
- Frys inte `RenderStage` och `FrameContext` nu. `RenderStage` implementeras bara inne i `client-gdx`; `desktop` använder `RenderPipeline.standard`, `DrawListPainter` och `InterfacePainter`. Den är alltså inget gränssnitt mellan moduler, och frysningen skyddar ingen. Låt den stå som utkast tills glöden i W9 har visat vad ett steg behöver. Väljer man ändå att frysa: besvara frågan i 0007 först.

### B2. Avstämningsfilen har ändrats så att äldre filer vägras, utan versionsbyte

**Var:** `assets/data/tuning.json`; `format/…/api/FormatVersion.java` (`TUNING = 1`); `client-core/…/api/LabSession.java` rad 191–198; `client-gdx/src/test/resources/probe/data/tuning.json` och `probe-start/data/tuning.json`; `docs/adr/0016`, `0017`, `0018` under "Följder".

**Vad:** 0013 bestämde att en avstämningsfil ska innehålla exakt de värden spelet använder. W2 lade till arton värden i tre omgångar. Filens versionsnummer är fortfarande 1, och inget versionsbyte finns. Kört: med avstämningsfilen från `wave-1` startar flyglabbet inte, med meddelandet "data/tuning.json: values.speed.softCap: the value is missing".

De två "frysta" uppsättningarna data för bildtesterna visar följden. Banorna i dem är kvar i version 1 och läses genom versionsbytet. Avstämningsfilerna fick redigeras för hand, arton rader var, för att gå att läsa. 0014 beskriver den ena som "värdena som de var vid W1-grinden"; det är de inte längre.

**Varför:** Versionsnumret ska säga om en fil går att läsa. För banor gör det nu det. För avstämningsfiler säger numret 1 både "går att läsa" och "vägras". I W3 kommer regeluppsättningarna Modern och Klassisk, som är filer av samma slag, och varje våg lägger till värden. `CLAUDE.md` kräver versionsbyte och en exempelfil i gamla versionen när ett filformats version ändras; här ändrades innehållet men inte versionen.

**Förslag (maskinellt):** Bestäm vilket som gäller. Antingen höjs `TUNING` när ett värde tillkommer, med ett versionsbyte som ger det nya värdet dess startvärde, och en avstämningsfil i gamla versionen bland testerna. Eller så får en fil som saknar ett värde spelets startvärde för det, med en rad i loggen, och bara okända namn är fel. Lägg sedan tillbaka provdata som de var, så att "fryst" stämmer.

### B3. Värden ur datafilerna når kod som inte tål dem

**Var:** `client-core/…/internal/ClientTuning.java` rad 64–86; `LabSession.java` rad 511–535; `client-core/…/internal/Camera.java` rad 109; `sim/…/internal/Bodies.java` rad 66–69; `format/…/api/LevelChecks.java` rad 43.

**Vad:** Simuleringen kontrollerar sina avstämningsvärden när den skapas. Klienten kontrollerar inte sina, och en kropps räckvidd har ingen övre gräns. Kört, med ett värde i taget ändrat i den medföljande filen:

| Värde i filen | Följd |
|---|---|
| `assist.pathSeconds` 0 | `IllegalArgumentException` ur `LabSession.scene`. Den ligger utanför det `frame` fångar, så programmet avslutas, och `DesktopLauncher` loggar att fönstret inte kunde öppnas |
| `camera.maxView` 0 | Zoomen blir oändlig, och `scene` slutar med `OutOfMemoryError` |
| `blast.push` −5 | Labbet öppnas. Första trycket på 2 stoppar det, och igen efter varje R |
| En kropp med `range` 3 · 10⁹ i en bana | `NegativeArraySizeException` ur `Simulations.check` |
| En kropp med `range` 2 · 10⁸ | Kontrollen tar 3,6 s och tabellen 1,6 GB |

Genom panelen går inget av detta att nå: kört, 40 steg upp, 80 ned och 40 upp på var och en av de 36 raderna stoppar inte labbet.

**Varför:** FX_R07.10 och FX_R19.05 vill ha filens namn och fältets namn när en fil inte går att använda. Avstämningsfilen är den fil beställaren själv ska skriva i när värdena från provflygningen förs in, och noll är ett rimligt försök att slå av banprognosen. Räckvidden blir en fråga när editorn kommer i W5.

**Förslag (maskinellt):** En kontroll för klientens värden vid inläsning, av samma slag som `Simulations.tuningProblem`, så att felet blir en `FormatException` med fil och namn. En övre gräns för `range` i `LevelChecks`, till exempel banans diagonal, eller en tabell vars storlek inte följer räckvidden. Låt `scene` och `rings` ligga innanför samma felhantering som `frame`. Ett test per rad i tabellen.

### B4. `LabSession` delades inte som 0014 lovade, och `World` har fördubblats

**Var:** `client-core/…/api/LabSession.java` (639 rader; 482 vid `wave-1`); `sim/…/internal/World.java` (851 rader; 424 vid `wave-1`); `docs/adr/0014` rad 51.

**Vad:** 0014 säger under Följder att `LabSession` "delas före sandlådan i W2". Sandlådan är byggd, och klassen har i stället fått den, tillsammans med automatisk zoom, flyghjälp och explosionsfronter. Den gör nu elva saker: läsa och kontrollera filer, panel, omstart, stopp, zoom, tidmätning, inspelning, text, sandlådans två ingrepp, fronternas ålder, och valet av vad flyghjälpen visar.

`World` är fortfarande läsbar. Metoderna är korta, har talande namn och säger vilket krav de bär. Men den bär nu tio saker: stegets ordning, kontroll och utförande av kommandon, sandlådan, styrning, fartak, landning, passager och slungbonus, tillståndssumman, banprognosen och vyn. Klassen har 36 fält, varav 26 bär tillstånd. Tre följder syns redan:

- **Banprognosen är en andra kopia av steget** (rad 705–764 mot 201–226): gravitation, fall tillbaka mot takfarten, hårt tak, förflyttning. Kört: de ger i dag samma bana, till sista biten, över 360 steg. Men den som i W3 lägger en kraft till i steget måste minnas att lägga den i prognosen också, och inget test säger till förrän banorna skiljer sig.
- **Tillståndssumman räknas upp för hand** (rad 584–622). `shipCrushed` och `freeCrushed` (rad 55 och 64) är inte med, fast de avgör om händelsen `Crushed` lämnas i nästa steg. Läst, inte kört.
- **`Mover` lämnar sitt resultat i nio fält** som `World` läser efter anropet (`touchedBody`, `touchSpeed`, `crushedBy` med flera).

**Varför:** W3 lägger till vapen, skott, sköld, skrov, energi, skada, återuppståndelse, krockar mellan skepp, jämn gravitation, regeluppsättningar och statistik. Görs det i samma stil blir `World` över två tusen rader, och varje nytt fält ska in på tre ställen: steget, summan och vyn.

**Förslag:** Dela `LabSession` nu; det är en följd som en beslutsnotering redan har lovat. Inläsning med kontroll, inspelning och sandlådan kan bli egna klasser i `internal`. Dela `World` i W3:s första commit, innan något nytt läggs till:

- skeppens tillstånd med styrning, fartak och landning;
- de fria föremålen, med plats för att ta bort dem i W4;
- passagerna;
- kommandona, med kontroll och utförande bredvid varandra;
- ett fritt flygsteg som både steget och prognosen anropar;
- en summa där varje del skriver sitt eget tillstånd, och ett test som för varje del visar att summan ändras när tillståndet gör det.

## Noteringar

### N1. Banformatets versionsbyte: tre små saker

- **En fil i version 1 som har `slingBonus` godtas.** Kört: bonusen 0,3 följer med. 0019 rad 15 säger att ett okänt fält i en version 1-fil avvisas. Versionsbytet lägger bara till fältet där det saknas (`LevelV1ToV2.java` rad 25) och ser därför inte att filen har ett fält dess version inte känner.
- **`Formats.writeLevel` skriver det versionsnummer posten bär.** Kört: en `LevelDef` som säger version 1 skrivs som en fil i version 1 med `slingBonus` i. Den går att läsa tillbaka, på grund av punkten ovan. Skrivaren bör sätta dagens version; editorn i W5 blir första användare.
- **Inspelningens format har fått två nya radslag** (`c spawn`, `c explode`) men heter fortfarande `fysix2-replay 1` (`Replay.java` rad 26). Det spelar ingen roll så länge en inspelning bara gäller mot samma program. Kontrollen i `Replay`:s konstruktor har samtidigt gått från en uttömmande `switch` till `instanceof` (rad 45), så ett nytt kommando med text i ger inte längre kompileringsfel där.

### N2. Tillståndssumman och dess referensvärde

- Det nya tillståndet är med i summan: landat läge och viloplats, passagernas fem värden per skepp och kropp, antalet fria föremål, löpnumret, och varje föremåls radie och massa. Undantaget är de två fälten i B4.
- Inget test skulle märka om nästa nya fält glömdes. `theStateSumCoversTuningValuesAndTheSeed` prövar avstämningsvärdena och fröet.
- **Referensvärdet har bytts tre gånger i vågen, varje gång inne i en `feat`-commit** (`893cb6d`, `f618bd0`, `89b783d`). 0010 rad 41 säger att det ska bytas i en egen commit av typen `golden`, och `CLAUDE.md` säger detsamma om referensfiler. Regeln går inte att följa för ett tal som står i ett test, eftersom kroken kräver att varje commit är grön. Kommentaren vid värdet säger varför det ändrats, vilket är det regeln är till för. Ändra regeln så att den beskriver det som görs, eller flytta värdet till en fil.

### N3. Fria föremål som skapas under spelet

- **Ordningen är fast.** Kört: kommandon utförs i listans ordning; ett föremål som ställs ut före en explosion i samma steg får knuffen, och ett som ställs ut efter får den inte. Nya föremål läggs sist och tas aldrig bort.
- **Namnen kan krocka.** Kört: en bana som själv har ett fritt föremål med namnet `nr-1` får två föremål med det namnet efter första kommandot. Reservera förledet i `LevelChecks`, eller låt löpnumret hoppa över upptagna namn.
- **Taket 400 är en konstant i `SimConstants`**, som är fryst. FX_R05.16 talar om tak per nivå av föremål, och W4 inför tre nivåer. Blir taken avstämningsvärden då, som kapitel 21 antyder, står en konstant kvar i det frysta gränssnittet. Fälten i `World` har dessutom fast längd 400.
- Ordningsnumret är fortfarande föremålets identitet i `Collided` och `Crushed`. Det är utkast till W4 enligt 0013, och håller så länge inget tas bort.

### N4. Banprognosen

- **Den ändrar ingenting.** Kört: 90 sekunders flygning där prognosen, flykthastigheten, platskontrollen och dragningen frågas före varje steg och prognosen dessutom inifrån händelsemottagaren ger samma tillståndssummor och samma 34 händelser som en körning utan frågor. Läst: den rör varken `Mover` eller väggarnas rutnät, och läser bara stegnumret, kropparnas banor och fyra avstämningsvärden.
- **Den är exakt** i dag (B4).
- **Kostnaden har inget tak.** Antalet steg är `seconds` gånger 120, utan gräns; ett mycket stort tal ger en slinga som inte tar slut. Mätt: en prognos på sex sekunder med banans tre kroppar tar 0,1 ms. `LabSession.scene` räknar om den för varje ritad bildruta.
- `WorldView.escapeSpeedAt` används bara av ett test. Simuleringen använder sin egen inre metod, och ingen klient frågar. Den är beslutad i 0016, men ingen har behövt den än.
- Till `flyglabb-domare`: flykthastigheten räknas utan `gravity.shipFactor`, som skalar dragningen på skepp med 0 till 2. Jag har inte bedömt om det är avsett.

### N5. Ett landat skepp går förbi krockkoden

**Var:** `World.java` rad 191–199 och 421–434.

Ett landat skepp flyttas av `rideAlong` och hoppar över `Mover`. Läst, inte kört: ett skepp som står på en måne följer månen utan att prövas mot väggar, och ett skepp som står på en vägg prövas inte mot en kropp som går över det; händelsen `Crushed` kan då inte heller lämnas. Det är fysik och hör till `flyglabb-domare`, men det är också det slags fall som kommer av att landning lades vid sidan av rörelsen i stället för i den.

### N6. Avstämningsvärden som tal i koden

Tal som ett krav anger räknar jag inte hit: tre ytradier (FX_R08.03, FX_R04.14), 12 och 6 bildpunkter (FX_R08.10), halva flykthastigheten och ett halvt varv (FX_R04.14). Det här är värden någon har valt:

| Var | Tal |
|---|---|
| `AutoZoom.java` rad 27–35 | glappet 1,25 och 0,8; marginalen 1,15; 1,5 gånger avståndet till väggen |
| `SceneBuilder.java` rad 32–40 och i `build` | ringens radie 10 och pil 9; pilarnas skala 0,2 och 0,6, längsta pil 120, pilspets 7 och dess vinkel 0,5; styrkorna 0,18, 0,12, 0,35, 0,6, 0,7 och 0,9; märket 5 där banan slutar |
| `LabSession.java` rad 94–114 | 20 000 partiklar; zoomens gränser 0,25 och 8 och takt 0,6 s; frontens bredd 24 och styrka 14; 60 punkter i prognosen |
| `Controls.java` rad 19 | lägsta fart för bromstangenten, 1 e/s |
| `Mover.java` rad 24–43 | rapportgränsen 1 e/s, vilofaktorn 2, klämdjupet 0,5 e, fyra utflyttningsvarv |
| `Bodies.java` rad 69 och 195 | tabellens steg 0,25 e; avtoningen från 80 % av räckvidden |

Zoomens gränser står dessutom i 0017 som om de vore värden i filen. Kvar sedan W1: referenshöjden 720 på två ställen och texten "W/S väljer, A/D ändrar" i `client-gdx` (`LabInterface.java` rad 13 och 46).

### N7. Dokumenten

- **`moduler.md` är inte ändrad i vågen.** Kolumnen "Innehåll i dag" säger banformat version 1 för `format`, nämner inte landning, fartak, banprognos, sandlåda eller slungbonus för `sim`, och inte den automatiska zoomen för `client-core`. Beroendena stämmer.
- **`granssnitt.md`** säger "fryses vid W1-grinden" om det som nu är fryst. Raden om `WorldView` nämner inte `placementProblem` och `pullFrom`. Raderna om `DrawList`, `Palette`, `FrameContext`, `Ring`, `RenderStage` och `InterfacePainter` säger "utkast, fryses W2" (B1).
- Commit `d8da3c4` ändrade `clientcore.api` med beslutsnotering men utan att röra `granssnitt.md`. Raderna som berörs behövde inte ändras.

### N8. Klienten: smått

- **`scene` och `rings` ändrar tillstånd.** Båda anropar `camera`, som sparar skärmens proportion för nästa bildrutas zoom (`LabSession.java` rad 539). Första bildrutan räknas med 16:9 (rad 131). En metod som heter som en fråga bör inte vara den som matar zoomen.
- **Plats 0 är inskriven** i `Controls.inputFor` (rad 74), `SceneBuilder` och `LabSession`. Det räcker för en spelare; i W3 måste platsen bli en uppgift.
- **`AutoZoom` har sin egen uträkning av avståndet till närmaste vägg** (rad 114–130), över alla kanter varje bildruta. `sim` har samma uträkning med rutnät. En fråga i vyn skulle tjäna både kameran och botarna.
- **Publikt som bara tester använder:** `SceneBuilder.build` med sju argument, `ShipState`:s konstruktor med åtta argument, `AutoZoom.wanted` och `LabSession.view`. Konstruktorn i `ShipState` ligger i `sim.api` och finns för att testerna i `client-core` ska slippa ändras; nästa fält ger en till.

### N9. Kvar sedan W1

- Arkitekturreglerna är oförändrade. Kört på nytt: en klass i `desktop` som anropar `Simulations` eller `Match.submit` går igenom alla regler, liksom `Gdx.app.getApplicationLogger()`, `com.badlogic.gdx.utils.Logger` och `java.rmi`. Listan över det determinismreglerna inte ser är densamma. `lab` läses fortfarande inte.
- `DesktopLauncher` loggar varje fel ur huvudslingan som att fönstret inte kunde öppnas. B3 visar ett sätt att hamna där.
- Programversionen i inspelningar är fortfarande texten `"w1-dev"` (`FlightLab.java` rad 28), också för det som spelas in med W2:s program. Till `kravrevisor` och FX_R18.23.

## Grinden

Inget Hinder. För min del kan grinden passeras när:

1. B1 är avgjord i en beslutsnotering: vad i `DrawList` som fryses och vad som är tillägg, hur färgerna ska räcka för spelare och lag, och att `RenderStage` och `FrameContext` står kvar som utkast eller att frågan i 0007 är besvarad;
2. B2 och B3 är rättade, eller står som öppna punkter i grindrapporten med beslut om vilken väg som väljs;
3. B4 står i planen för W3 som det första som görs, med `LabSession` delad innan dess.
