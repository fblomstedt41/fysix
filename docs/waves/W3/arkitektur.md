# Arkitekturgranskning W3

Granskare: `arkitekturvakt`. Datum: 2026-11-30. Granskad commit: `dc3eca1` (`6509662` och de fem referensbilderna för spelets skärmar). Ändringarna sedan `aa7af21`, där vågen börjar: 21 commits. Under granskningen dök ändringar som inte är committade upp i arbetskatalogen (`GameFlow`, `GdxAudio`, `Game`, `desktop`s byggfil och tester). De är inte granskade.

**Omdöme: 0 Hinder, 6 Brister, 9 Noteringar. Grinden kan passeras för min del när B5 och B6 är rättade, B1 är rättad eller har ett beslut, B2 och B3 är avgjorda i en beslutsnotering innan något fryses, och B4 har ett beslut (se sist).**

Det W2-rapporten bad om först i vågen är gjort. `World` delades i första commit, från 914 till 370 rader, och är nu 479 rader som håller 18 delar; stegets ordning går att läsa i en metod (`World.java` rad 173–220). `LabSession` delades i nästa commit och är 503 rader. Avstämningsfilen har fått versionsbyten, och värden ur datafilerna stoppas vid inläsning. Den nya modulen `ai` ligger rätt: den ser bara `sim.api`, vaktas av alla determinismregler, och boten är upprepningsbar. Steget är fortfarande enda vägen in i simuleringen. Ingen spelregel har hamnat i `client-gdx` eller `desktop`.

Bristerna gäller annat. Filer som går att läsa men inte att använda stoppar programmet (B1). Tre saker är osagda inför frysningen av ritlistan och ritkedjan (B2), och `GamepadState` fryses med handlingar där FX_R02.05 kommer att behöva knappar (B3). Duellen har varken referenssumma eller inspelning (B4). Dokumenten har inte följt med på några punkter (B5). Fönsterprogrammet släpper aldrig de ritkedjor det gör för rutorna (B6).

## Vad jag kontrollerade

Kört:

- `./gradlew quick` i arbetskatalogen: godkänd (uppgifterna var aktuella). Samma med `--rerun-tasks` föll med `EOFException` i fyra testuppgifter medan andra granskare körde Gradle i samma katalog; det beror inte på koden. Därför körde jag allt i en egen klon av `dc3eca1` i min arbetsyta:
  - `quick` med `--rerun-tasks`: godkänd på 66 s, med hög last från andra körningar på datorn. Tester: `sim` 137, `client-core` 99, `format` 30, `session` 25, `archtest` 20, `kravtool` 13, `lab` 12, `client-gdx` 9, `ai` 8, `testkit` 3; ingen överhoppad. `kravCheck`: 409 krav, 97 klara, 127 åberopade.
  - `check`: godkänd. 30 bildtester (16 flyglabb, 10 ritkedja, 4 spelets skärmar), inget överhoppat, inget fel.
- Egna program mot de byggda klasserna och de medföljande filerna:
  - två botar per duell på var och en av de tre banorna, under Modern och Klassisk, med två och fyra spelare, 60 s speltid: varje match körd två gånger steg för steg och två gånger genom `Match.advance` med bildrutor på 1/144 s och 1/37 s; tillståndssumman jämförd efter varje steg;
  - en inställningsfil med ett okänt namn på en handling, genom `Formats.readSettings`, `InputMapper` och `GameSession.open`;
  - spelet öppnat med en jagare som bär ett vapen som inte läses in, och en duell startad med tangenttryck genom `GameSession`.
- Per commit: vilka som ändrar ett `api`-paket och om en beslutsnotering följer med.
- Sökning efter AWT, Swing, `javax.sound`, LWJGL och GLFW i produktionskoden, och efter avstängda tester och antaganden.

Läst: beslutsnoteringarna 0020–0033, `docs/waves/W3/omfang.md`, `docs/arkitektur/`, planens avsnitt om W3, min rapport för W2; hela `World`, `Ships`, `Combat`, `ShipCollisions`, `Respawns`, `Duel`, `Abilities`, `Rules`, `Gravity`, `Shots`, `Prediction`, delar av `Bodies` och `LevelRules`; ändringarna i `sim.api`, `format.api`, `session.api`; hela `ai`; `GameSession`, `GameFlow`, `GameMatch`, `GameData`, `DuelSetup`, `GameView`, `GameScene`, `PlayerLook`, `AudioDirector`, `InputMapper` med sina typer, `AudioPort`, `Sound`, `Palette`, `FrameContext`, `Ring`; i `client-gdx` ljud, handkontroller, meny, HUD, skiljelinjer, `RenderStage`, `RenderPipeline`; hela `desktop`; byggfilerna; `ArchitectureTest` och `ArchitectureRules`.

Läst, inte kört av mig: rapporten från långkörningen, `build/soak/rapport.md` (skriven 01:34 av en annan körning). Den ger samma siffror som 0028: 614 avgjorda, 386 oavgjorda, inga problem, startplats 1 med 333 vinster.

Inte kört: `run`, `labb`, `soak`. Jag har inte sett fönstret, hört ljudet eller prövat en handkontroll. Fysiken i skott, skada och krockar har jag inte bedömt; den hör till `flyglabb-domare`, bilderna till `bildgranskare`. Mina program ligger i min arbetsyta. Inget som git spårar är ändrat utom att den här rapporten är ny.

## Läget per modul

| Modul | Läge |
|---|---|
| `format` | Banformat 3, skepp 2, avstämning 3, och nya filer för vapen, regler, inställningar och ljud, var och en med eget versionsnummer. `DataChecks` avvisar värden spelet inte har någon mening för, med fil och fält. Namnen på handlingarna i inställningsfilen kontrolleras inte (B1). |
| `sim` | `World` 479 rader (914 vid vågens början), 18 delar; `internal` är sammanlagt 3 565 rader. Varje del skriver sitt eget tillstånd i summan. Kommandona prövas innan något ändras. Matchens tillstånd saknar referenssumma (B4). Banprognosen är fortfarande delvis en kopia av steget (N2). |
| `ai` | Ny, 444 rader. Ser bara `sim.api` (`Bot`, `Bots` i `api`, boten i `internal`). Med i alla fyra regelgrupper i `archtest`. Upprepningsbar: kört, se N1. Har sin egen geometri mot väggarna (N1). |
| `session` | `Match` har fått paus, spelhastighet och händelselyssnare; `BotInput`, `MatchStats`, `Series` är nya. `Replay` och `ReplayHeader` är orörda, och en duell kan inte spelas in (B4). |
| `client-core` | Allt spelet avgör ligger här: menyer och flöde, duellens bild, HUD, ljudstyrning, tangentmappning. `LabSession` 503 rader (675 vid vågens början). Läsbara men oanvändbara filer stoppar programmet (B1). |
| `client-gdx` | Tunn. Meny och HUD placerar text, `GdxAudio` spelar, `GdxGamepads` läser handkontroller och avgör vilken knapp som är vilken handling (B3). Inget `if` om spelregler. |
| `desktop` | `Game` kopplar ihop spelet med fönstret; `LabMode`, `SettingsFile`, `Window`, `Keys`. Ritkedjorna för rutorna släpps aldrig (B6). Använder `format.api` direkt för inställningsfilen (N7). |
| `archtest` | `ai` tillagd i alla listor och i importen. Inga regler ändrade, ingen försvagad, samma planterade fel. |
| Bygget | `ai` i `settings.gradle.kts`, i `allowedModuleDependencies` och i `moduler.md`, som säger samma sak. Taggen `soak` med egen uppgift (N8). gdx-controllers 2.2.4. |

## Gränssnitten

### Det som fryses vid W3-grinden

| Gränssnitt | Beslut | Bedömning |
|---|---|---|
| `InputMapper`, `Action`, `MenuKey`, `GamepadState` | 0029 | Håller för tangentbord. `GamepadState` bär handlingar, inte knappar (B3). |
| `AudioPort`, `Sound` | 0032 | Håller. Ett nytt ljud är en ny konstant i `Sound`. Musik som strömmas finns inte i porten; enligt `granssnitt.md` är en ny metod ett tillägg. |
| `DrawList`, `Palette` | 0020, 0031 | Oförändrade sedan W1. Formen håller. Vad som räknas som tillägg är osagt, och `Palette` beskriver roller som nu också är spelarfärger (B2). |
| `FrameContext`, `Ring` | 0031 | Oförändrade. |
| `RenderStage`, `RenderPipeline.InterfacePainter` | 0031 | Frågan i 0007 är obesvarad (B2). `RenderPipeline` har fått `present` med plats för en ruta, ett tillägg. |

### Det som var fryst förut

| Gränssnitt | Ändrat i W3? | Bedömning |
|---|---|---|
| `Simulation`, `TickInput`, `PlayerInput`, `EventSink`, `Command`, `InputSource`, `ReplayHeader`, `TuningSet` | Nej | Kontrollerat med `git diff`. |
| `Simulations` | `check(MatchSetup)`, `create(MatchSetup)` | Tillägg (0022). Den gamla `create` ger flyglabbets värld som förut. |
| `SimConstants` | `MAX_SHOTS` | Tillägg. Se N2 om vad konstanten säger. |
| `SimEvent`, `WorldView`, `ShipState` (utkast till W4) | Nya händelser och frågor | Tillägg. |
| Banformatet | Version 3 | Versionsbyte `LevelV2ToV3`, exempelfil i version 2 bland testerna, 0021 och `granssnitt.md` i samma commit (`5ee267f`). |
| Avstämningsformatet | Version 2 (0020) och 3 (0023) | Versionsbyten och exempelfiler i version 1 och 2. 0023 säger att version 3 växer medan W3 byggs och är fast från grinden; efter grinden är ett nytt värde version 4. |
| `Formats` | Fem nya läsare och en skrivare | Tillägg. |
| `ShipDef` | Version 2 | `ShipV1ToV2` och exempelfil i version 1. |

Varje commit som ändrar ett `api`-paket har sin beslutsnotering i samma commit (kontrollerat per commit). Elva av dem uppdaterade också `granssnitt.md`. De två som skapade och ändrade `ai.api` och `BotInput` (`eeb7428`, `df82e12`) gjorde det inte (B5).

## Brister

### B1. Filer som går att läsa men inte att använda stoppar programmet

**Var:** `client-core/…/api/GameSession.java` rad 36–54; `api/InputMapper.java` rad 71 och 92; `format/…/internal/DataChecks.java` rad 122–147; `desktop/…/SettingsFile.java` rad 30–41; `internal/GameFlow.java` rad 335–336; `internal/GameMatch.java` rad 60–64; `docs/adr/0030`; FX_R19.05 (klar), FX_R07.10.

**Vad:** Kört:

| Ändring | Följd |
|---|---|
| Inställningsfilen säger `ZOOMOUT` i stället för `ZOOM_OUT` | `Formats.readSettings` godtar filen. `GameSession.open` kastar `IllegalArgumentException: No enum constant …Action.ZOOMOUT` ur `InputMapper`, utanför det `open` fångar. |
| Jagaren bär vapnet `laser`, som spelet inte läser in | Spelet öppnas. Enter på Starta kastar `IllegalArgumentException` ur `Simulations.create` inne i `frame`: "the match on 'Tvillingarna' cannot be played: pilots[0]: the ship class 'fighter' carries the weapon 'laser' …". |

Läst, inte kört i fönstret: `SettingsFile.read` faller tillbaka på förvalen bara vid `IOException` och `FormatException`, så den första raden stoppar `Game.create`, och den andra stoppar huvudslingan. Båda hamnar i `DesktopLauncher`, som loggar och avslutar. På samma sätt prövas en bana som inte rymmer tre eller fyra spelare först när duellen startar. De medföljande banorna visas spelbara av `DuelLevelsTest`.

**Varför:** `GameSession.open` lovar att den aldrig kastar för en fil som saknas eller är trasig, och 0030 säger att spelet då visar filens namn och felet. FX_R19.05 är klar. Inställningsfilen är den fil spelaren själv har. En fil som en senare version skrivit, med en handling som kommer i W4, stoppar då den äldre versionen helt.

**Förslag (maskinellt):** Pröva handlingarnas namn när inställningarna läses, och låt ett fel bli ett `FormatException` med fält, som `SettingsFile` redan faller tillbaka på. Kör `Simulations.check(MatchSetup)` i `GameData.read` för varje bana, regeluppsättning och två till fyra spelare, så att felet visas på skärmen för trasiga filer. Ett test per rad i tabellen.

### B2. Frysningen av ritlistan och ritkedjan: tre saker är osagda

**Var:** `docs/adr/0031` rad 33–38; `docs/adr/0007` rad 48–52; `client-gdx/…/render/RenderStage.java` rad 8–9; `GlowStage.java` rad 6; `client-core/…/api/Palette.java` rad 7–23; `internal/PlayerLook.java` rad 14–15; `internal/Particles.java` rad 239–243; `docs/arkitektur/granssnitt.md` rad 35–38 och 42.

**Vad:** 0031 avgör de fyra frågorna som 0020 sköt till W3 och fryser `DrawList`, `RenderStage` och `FrameContext` "i den form de har". Det räcker för W3. Tre saker från W2:s B1 är fortfarande osagda:

1. **Vad som räknas som tillägg.** `granssnitt.md` rad 42 räknar upp nya metoder, kommandon, händelser och frågor. En ny variant av `Shape`, ett nytt värde i `Palette` eller en ny konstruktor nämns inte. W4–W8 behöver text i världen och fyllda ytor (tabellen i W2:s B1).
2. **Frågan i 0007 om `RenderStage` är obesvarad.** Kontraktet säger att ett steg aldrig binder ett mål själv. Glöd i två pass (FX_R14.12, W9) går då inte att skriva som ett steg. `GlowStage` är fortfarande en platshållare i ett pass.
3. **`Palette` säger roller som nu också är spelarfärger.** 0031 ger spelare 1–4 `SHIP`, `FLAME`, `LIGHT` och `EMBER`. Typens Javadoc säger fortfarande "The player's ship", "Fresh exhaust", "Cooling exhaust" och "Stars and text". `Particles.colourAt` ger motorlågan `FLAME` och sedan `EMBER`, så spelare 2:s skepp har färsk lågas färg och spelare 4:s svalnande. Om det syns är bildgranskarens fråga. Att det fryses utan att typens egen dokumentation säger det är min.

Dessutom säger 0031 att `DrawList`, `RenderStage` och `FrameContext` fryses, medan `granssnitt.md` också fryser `Palette`, `Ring` och `InterfacePainter`.

**Varför:** Efter grinden kräver varje ändring av det frysta en beslutsnotering och nya referensbilder. Det som inte är sagt nu avgörs då i efterhand.

**Förslag, före frysningen:** En beslutsnotering, eller ett tillägg i 0031, som säger: (a) en ny variant av `Shape`, ett nytt värde i `Palette` och en ny konstruktor är tillägg, och `DrawListPainter`s uttömmande `switch` ser till att de ritas; (b) antingen fryses `RenderStage` först vid W9, eller så får ett steg binda egna mellanmål om det lämnar kedjans mål bundet efteråt; (c) vilka typer som fryses, samma lista som i `granssnitt.md`. Låt `Palette`s Javadoc säga vad varje värde används till, spelarnumret med.

### B3. `GamepadState` fryses med handlingar där FX_R02.05 kommer att behöva knappar

**Var:** `client-core/…/api/GamepadState.java`; `client-gdx/…/input/GdxGamepads.java` rad 37–48; `api/InputMapper.java` rad 168 och framåt; `docs/adr/0029`, `0033`; `granssnitt.md` rad 34; `omfang.md` rad 37.

**Vad:** `GamepadState` har fälten `fire`, `ability`, `zoomFull`, `confirm` och `back`, alltså handlingar. Vilken knapp som är vilken handling avgörs i `client-gdx`: A eller R1 skjuter, B eller L1 är förmågan, Y zoomar ut, A väljer, Start eller Back går tillbaka, och gasen är det största av höger avtryckare och R2. Det är en mappning, och det är den `InputMapper` finns till för. Enligt omfånget är just den del av FX_R02.05 som återstår att handkontrollens knappar ska gå att byta (W9). Då måste `GamepadState`, som fryses nu, byta form, och logiken flytta ur `client-gdx`.

**Varför:** Ett gränssnitt som fryses i dag och som en känd rest av ett krav måste ändra är fryst för kort tid.

**Förslag, före frysningen:** Låt `GamepadState` bära knappar och axlar under sina namn (A, B, X, Y, L1, R1, Start, Back, vänster spak, avtryckare), och lägg dagens förvalda mappning i `InputMapper` eller i inställningsfilen. Då blir `GdxGamepads` den tunna adapter som `moduler.md` beskriver. Den andra vägen är att 0029 säger att `GamepadState` inte fryses vid W3.

### B4. Duellens förlopp har varken referenssumma eller inspelning

**Var:** `sim/src/test/…/DeterminismTest.java` rad 80–103; `sim/…/internal/Ships.java` rad 235–250; `Duel.java` (`hash`); `World.java` rad 336–349; `session/…/api/ReplayHeader.java`; `Replay.java` rad 81–103; `docs/adr/0027` rad 12; FX_R18.09 (klar), FX_R04.03.

**Vad:**

1. **Den enda referenssumman gäller flyglabbets värld.** Matchens tillstånd hålls medvetet utanför labbets summa (`Ships.hash` rad 235, `Duel.hash`), så att den skulle stå still. Följden är att skott, skada, sköld, energi, återuppståndelse, krockar mellan skepp, efterbrännare, broms och duellens slut saknar referens. Det är det mesta av det W3 byggde i `sim`. En ändring i W4 som av misstag ändrar en duell märks bara om ett beteendetest råkar pröva just det. När plattformar jämförs (FX_R04.03) ingår inga matcher.
2. **En duell kan inte spelas in.** `ReplayHeader`, fryst sedan W1, har bana, avstämningsdata, antal spelare och frö. Regeluppsättning, skeppsklasser, vapen och piloter (lag, liv, förmåga) finns inte med, och inget i `GameSession` spelar in. 0027 säger att en repris av en match med botar spelas upp utan botarna. Det visas i `SimpleBotTest` direkt mot simuleringen, inte med `Replay`.
3. **Summan omfattar inte reglerna.** Kört: Grottan med två botar i 60 s ger samma slutsumma, `d03bfe08bfd1a6c5`, under Modern och under Klassisk. En inspelning som spelas upp med fel regler kan alltså gå igenom både huvudet, som inte nämner reglerna, och slutsumman, som är de två kontroller `Playback` gör.

**Varför:** FX_R18.09 ("En match ska kunna spelas in som startläge, frö och indata") är klar sedan W1, men startläget har vuxit till en `MatchSetup`. W4:s tekniska prov, två simuleringar som utbyter reglage, behöver samma sak: ett startläge som båda sidor kan jämföra.

**Förslag:** (a) Maskinellt: en andra referenssumma i `DeterminismTest`, för en minuts duell med fasta reglage eller två botar på en av de medföljande banorna. Testet prövar också att skott, träff, förstört skepp, återkomst och krock förekommer, så att summan bevakar dem. (b) Ett beslut om hur en inspelning anger sin `MatchSetup`, till exempel att datasumman täcker varje datafil matchen läser och att piloterna skrivs i huvudet, och om duellen spelas in redan i W3 eller först i W4. Till grinden räcker beslutet.

### B5. Dokumenten stämmer inte med koden

**Var och vad:**

- `docs/arkitektur/moduler.md` rad 29: ansvaret för `client-core` säger "senare ljudstyrning och menyer", och båda finns nu. Kolumnen med innehåll nämner `LabSession`, `Controls`, `DrawList`, `Palette`, `FrameContext`, `FrameTimer` och `FlightFiles`, men inte `GameSession`, `InputMapper`, `AudioPort`, `Sound`, `GamePane` eller `MenuScreen`. Inte heller nämns `GameFlow`, `GameView`, `AudioDirector`, `SettingsEditor` och ljudsyntesen i `internal`. Raden ändrades inte i någon av de fyra commits som gav modulen ansvaret (`e22745d`, `1165e30`, `0577440`, `6049846`). `CLAUDE.md` kräver det i samma commit.
- `moduler.md` rad 18: "Om `client-gdx` håller sig till att rita bedömer agenten" – modulen spelar nu också ljud och läser handkontroller.
- `granssnitt.md` har ingen rad för `Bot` och `Bots` (`ai.api`) eller för `BotInput` (`session.api`). `CLAUDE.md` kräver det i samma commit som `api`-paketet ändras (`eeb7428`, `df82e12`).
- `granssnitt.md`: `Match` och `Replay` står som "utkast till W3", `LabSession`, `FrameTimer` och `FlightFiles` som "gäller för W1–W2". Vad de är efter grinden står inte någonstans. Rad 40 säger att det inre nås genom `LabSession`; det nås nu också genom `GameSession`. Avsnittet om ritkedjan (rad 50–59) beskriver bara labbet, inte en kedja per ruta (0033). Åtta rader säger fortfarande "fryses vid W1-grinden" om det som är fryst (W2:s N7).
- `docs/adr/0027` rad 13 och `ai/…/api/package-info.java` rad 5: "Samma värld ger samma reglage." Det gäller inte sedan 0028. Boten minns sin plan och tänker om var sjätte steg, så reglaget beror på när den senast tänkte. Det som gäller, och som jag har kört: samma match från steg 0, med boten frågad en gång per steg, ger samma reglage.
- `GameSession.open` lovar att den aldrig kastar (B1).
- `AudioDirector.java` rad 32–35 säger att varningen gäller en andel av klassens skrov och bränsle. Rad 159–160 räknar 0,3 och 0,2 gånger 100, alltså 30 och 20 som 0032 säger. Med en klass som har 200 i skrov varnar den vid 15 %.

**Varför:** De här dokumenten är det nästa våg läser först. Det som fryses vid grinden ska kunna förstås utan koden.

**Förslag:** Rätta raderna. Säg i `granssnitt.md` vad `Match`, `Replay`, `LabSession`, `FrameTimer` och `FlightFiles` är efter W3.

### B6. Fönsterprogrammet släpper aldrig ritkedjorna för rutorna

**Var:** `desktop/…/Game.java` rad 39, 153–157 och 165; `client-gdx/…/render/RenderPipeline.java` rad 36–47 och 134–139.

**Vad:** Läst, inte kört: `Game` gör en ritkedja för varje storlek på en ruta (`computeIfAbsent(bredd + "x" + höjd, …)`) och släpper dem först när programmet avslutas. Varje kedja har två bildbuffertar i rutans storlek, en `SpriteBatch` och tre steg med sina shaders. När fönstret dras i storlek medan en match syns, också i pausen, blir varje bildruta en ny storlek och en ny kedja. Två minnesbilder i 1280 × 720 är ungefär 7 MB, så några sekunders dragande kan binda hundratals MB i grafikminnet. `LabMode` gör rätt och släpper sin kedja vid `resize`.

**Varför:** Det är ett fel i en adapter, och det syns först hos den som spelar i fönster.

**Förslag:** Släpp kedjorna vid `resize`, eller behåll bara de storlekar som de aktuella rutorna har.

## Noteringar

### N1. Modulen `ai`

- **Platsen är rätt.** `ai` beror bara på `sim`, `session` på `ai`, och `client-core` når `Bots` genom `session`s `api`-beroende, på samma sätt som `sim` och `format` nås. `archtest` läser modulen och prövar alla determinismregler, paketregeln och reglerna mot konsolen och nätverket på den.
- **Boten är upprepningsbar.** Kört: tolv dueller (tre banor, två regeluppsättningar, två och fyra spelare), var och en fyra gånger, steg för steg och med bildrutor på 1/144 s och 1/37 s. Summan är densamma efter varje steg i alla fyra. Boten minns sin plan och tänker om när steget går bakåt, så en ny match från steg 0 börjar om. Att tänka var sjätte steg förutsätter att `decide` kallas en gång per steg i ordning. Det lovar `InputSource`, men `Bot` säger det inte. En bot som kommer in mitt i en match, till exempel när en server startar om den i W10, tänker i en annan takt än en som funnits från början. Det spelar ingen roll för en repris, där botens reglage är inspelade.
- **Tre kopior av geometrin mot väggarna:** `sim` (`Walls`, `Geometry`, med rutnät), `AutoZoom` rad 114–130 (W2:s N8) och nu `ai/internal/Walls`, med jämn–udda-regeln för "inne i en vägg". Boten prövar varje linje mot alla kanter; en omväg kan kosta drygt tusen linjeprov per tanke. Förslag: frågor i `WorldView`, till exempel närmaste vägg och fri sikt mellan två punkter, så att kameran och botarna får simuleringens rutnät och dess definition.
- **Banprognosen räknar med skeppet på plats 0** (`Prediction.java` rad 80). 0022 säger att vyn får en fråga per plats den dag flera spelare har var sin prognos. Den dagen har kommit: W3 ritar en prognos per människa, och varje bot frågar om sitt eget skepp. Med en enda skeppsklass syns det inte.

### N2. Simuleringen

- **Banprognosen är fortfarande delvis en kopia av steget.** Fartgränserna och gravitationen i fast riktning delas nu. Kropparnas dragning och frågan om punkten är inom räckvidd räknas på nytt i `Prediction.java` rad 52–70, i stället för med `Bodies.gravityAt` (rad 167–182) och `inAnyRange` (rad 116–125). Den senare jämför kvadrater, prognosen roten, och vid gränsen kan de svara olika. `PredictionTest` och `MatchTest` jämför prognosen med steget, så det märks om de glider isär.
- **Inget test visar att summan omfattar varje del** (W2:s B4, sista punkten). Läst: i dag är allt med; det enda som saknas, `thrust`, sätts från reglaget varje steg och bär inget till nästa. Förslag (maskinellt): ett test i `sim.internal` som ändrar ett värde i varje fält i `Ships` och de andra delarna, sökta med reflektion, och kräver att summan ändras. Då täcks också nästa fält.
- **`SimConstants.MAX_SHOTS`** i en fryst klass säger att ett vapen inte skjuter när världen är full. FX_R05.16 (W4) säger att det äldsta skottet då ska upphöra. W4 ändrar alltså vad en fryst konstant betyder.

### N3. Klientens klockor

- **Bilden går på bildrutans tid gånger spelhastigheten** (`GameMatch.java` rad 77), inte på de steg som togs. När en bildruta är längre än åtta steg, 67 ms, kastar `Match.advance` det som är kvar (`Match.java` rad 155–158), och då går partiklar, zoom och vågfronter före spelet. FX_R02.13 säger att tidräknarna går på simuleringens tid. Förslag: använd antalet steg som `advance` lämnar, gånger `TICK_SECONDS`.
- **`GameView.panes` sätter bildens proportion** (rad 286 och 306), som `update` läser i nästa bildruta: en fråga som matar tillstånd, som i W2:s N8.
- Ljudets klocka går på verklig tid, vilket är rätt för ljudens längd.

### N4. Avstämningsvärden som tal i koden

Fortsättning på W2:s N6. Nya i W3:

| Var | Tal |
|---|---|
| `GameView.java` rad 30–41 | gränsen 0,8 och marginalen 1,2 för rutorna, fördubbling på 0,6 s, 80 gnistor i 260 e/s som lever 1,4 s, fronten 500 e; flera av dem är beslutade i 0031, men som tal i koden |
| `GameScene.java` | minsta skepp 6, ring under 12, ringens radie 10 och pil 9 bildpunkter, fem blinkningar per sekund |
| `AudioDirector.java` | tystnad under 20 e/s, varningsgränserna (B5), motorns kurva 0,25 + 0,75, 0,8 + 0,5 och 0,3 (0032) |
| `InputMapper.java` | död zon 0,2, siktzon 0,5 (0029) |
| `SimpleBot.java` | blicken 1,5 s, marginalen 40 e, 600 e, 150 e/s, 1 000 e, 0,08 rad, omvägarnas avstånd (0027); när W6 inför svårighetsgrader bör de bli data |
| `Game.java` rad 129 | bakgrundens färg (0, 0, 0,02) en gång till, bredvid `Palette.BACKGROUND` |

### N5. Kod som bara tester använder (FX_R18.11)

`InputMapper.keyFor` och `InputMapper.takePress(spelare, handling)` har ingen användare utanför testerna. Detsamma gäller `GameView.split`, `half` och `factor`, och fortfarande `WorldView.escapeSpeedAt` (W2:s N4). `ShotState.weaponId` och `age` och `MatchStatus.secondsLeft` har ingen användare i produktionskoden; båda regeluppsättningarna har tidsgränsen 0. Det som ingår i ett beslutat gränssnitt räknar jag inte som fel. Men bestäm om `keyFor` och `takePress` hör till det som fryses i `InputMapper`.

### N6. `client-core`s form inför W5

- **`GameFlow` är 484 rader:** tio tillstånd, vart och ett utspritt över fem `switch` (`rows`, `menu`, `choose`, `back`, `change`). W5 lägger till editorn och lopp. Dela per tillstånd innan dess, av samma skäl som `World` före W3.
- **`GameSession.open` tar `LabSession.Assets`.** Spelets publika gränssnitt beror alltså på en inre typ i flyglabbet, vars status är "gäller för W1–W2". Lyft ut `Assets` till en egen typ.

### N7. Gränsen mot libGDX-modulerna

- **FX_R18.02, min bedömning.** Läst och sökt: all grafik, allt ljud, all indata och alla fönster i `client-gdx` och `desktop` går genom `com.badlogic.gdx`, med gdx-controllers och libGDX:s lwjgl3-bakände. Ingen `java.awt`, `javax.swing`, `javax.sound`, `org.lwjgl` eller GLFW finns i produktionskoden. Testerna i `client-gdx` använder `java.awt.image` och `javax.imageio` för bildjämförelsen, och det är inte spelets kod. `SettingsFile` skriver inställningarna med `java.nio.file`, vilket är filer, inte fönster. Förslag (maskinellt): en regel i `archtest` som förbjuder `java.awt`, `javax.swing`, `javax.sound` och `org.lwjgl` i `client-gdx` och `desktop`, med ett planterat fel. Då kan ett test visa kravet.
- **`desktop` använder `format.api` direkt** (`SettingsFile`, `Game`) för inställningsfilen. Inget förbjuder det. Kvar sedan W2:s N9: ingen regel säger vilka spelmoduler `client-gdx` och `desktop` får nå. En klass i `desktop` som anropar `Simulations` eller `Match.submit` går fortfarande igenom.
- **Ingen spelregel i libGDX-modulerna.** Det som finns där är placering av text, knapparnas betydelse (B3), helskärm och bildsynk ur inställningarna, och en ritkedja per ruta (B6).

### N8. Bygget

- **Uppgiften för `soak` ligger i `ai/build.gradle.kts`**, medan undantaget för taggen ligger i `build-logic` och gäller alla moduler. Ett test märkt `soak` i en annan modul skulle alltså varken köras av `quick` eller av `./gradlew soak`. `CLAUDE.md` säger att uppgiften för långsamma tester läggs i `build-logic`. Förslag: registrera `soakTest` där, för varje modul.
- `client-gdx` lägger gdx-controllers som `api`; `desktop` använder inget ur det, så `implementation` räcker.
- `quick` tog 66 s från början i min klon, under hög last (gränsen är 90 s). `sim` 12 s och `lab` 23 s står för det mesta av testtiden.

### N9. Kvar sedan W2

- `lab` läses fortfarande inte av `archtest`.
- `DesktopLauncher` loggar varje fel ur huvudslingan på samma sätt; texten säger nu att felet kan vara programmets. B1 är två sätt att hamna där.
- Programversionen i flyglabbets inspelningar är `"w3-dev"` (`LabMode.java` rad 27).

## Det W2-rapporten bad om

| Punkt | Läge |
|---|---|
| B1 Frysningen av `DrawList` och `RenderStage` | Färger, linjebredd, fylld polygon och lagret utan förvrängning är avgjorda i 0031. Tre saker är osagda (B2). |
| B2 Avstämningsfilens version | Rättad i 0020 och 0023: versionsbyten och exempelfiler i version 1 och 2. |
| B3 Värden ur datafilerna | Rättad i 0020. Samma slags fel finns nu för de nya filerna (B1). |
| B4 Dela `World` och `LabSession` först | Gjort i `3ba01aa` och `d3d760f`, före allt annat. Prognosen är delvis kvar som kopia, och summans test saknas (N2). |
| N1 Banformatets versionsbyte | De två första punkterna rättade i 0020. Inspelningens format är oförändrat; W3 har inga nya kommandon. |
| N3 Namnen på fria föremål | Rättad: förledet `nr-` är förbehållet. |
| N5 Landat skepp och krock | Rättad i 0020. |
| N6, N7, N8, N9 | Delvis; se N3–N9 ovan. |

## Grinden

Inget Hinder. För min del kan grinden passeras när:

1. B1 är rättad, eller står som öppen punkt i grindrapporten med beslut om vilken väg som väljs;
2. B2 och B3 är avgjorda i en beslutsnotering innan något fryses; det är några meningar var;
3. B4 har sitt beslut om hur en duell identifieras i en inspelning, och helst sin referenssumma;
4. B5 och B6 är rättade.

## Gate review at 974ce11 (2026-11-30)

Reviewer: `arkitekturvakt`. Reviewed commit: `974ce11`, working tree clean. Changes since my review at `dc3eca1`: eight commits. They are `1ae9850` (the uncommitted work I saw during that review), `58466ee` (the gate fixes), `b4aa996`, `92ba40d`, `3a8da92` and `974ce11` (ship collisions, the shot speed cap and deadly walls, decision 0035), and two commits with the flight lab judge's reports. This section is in English because the customer asked for that. The sections above are unchanged.

**Verdict: 0 Blockers. B1, B3, B4 and B6 are fixed or decided. Parts of B2 and B5 are still open, and both remaining parts are text. There are 0 new Flaws and 7 new Notes (N10–N16).**

### What I checked

Run:

- `./gradlew quick --rerun-tasks` in my own clone of `974ce11`, in my scratch space: passed in 49 s.
  - Tests: `sim` 156, `client-core` 109, `format` 30, `session` 26, `archtest` 20, `kravtool` 13, `lab` 12, `ai` 11, `client-gdx` 9, `testkit` 3. That is 389 in all; none skipped, none failed.
  - `kravCheck`: 409 requirements, 93 done, 127 cited by tests.
- My own program against the built classes. It ran a two-bot duel on each of the three shipped levels, under Modern and Klassisk, with two and four players, for 60 s each, and counted the events and the final state sum. The reference duel (Månringen, Modern, two bots) gives `80c01b845523e324`, the value in `MatchDeterminismTest`.
- Changes I planted in a copy of the `sim` sources, each run through that duel and through `:sim:test` in my clone (N11).

Read:

- `git show` of all eight commits.
- Decisions 0034 and 0035 and the changed lines of 0027 and 0033.
- `docs/arkitektur/` as it stands, and `docs/adr/README.md`.
- In full: `ShipCollisions`, `Rules` and `Game`. The changed parts of `World`, `Combat`, `Mover`, `SlingPassages`, `InputMapper`, `GameData`, `GameFlow`, `GameView`, `AudioDirector`, `SimpleBot`, `GdxAudio` and `Palette`.
- The tests that were added for B1 and the duel reference; `SmokeRun`; `desktop/build.gradle.kts`; `tools/hooks/pre-commit`; the rules for the libGDX modules in `ArchitectureRules`.

Checked per commit with `git show --name-only`:

- which commits touch an `api` package, `format/` or `assets/`;
- whether `archtest`, `build-logic`, the root build files or the hooks changed (they did not).

Searched:

- `sim`, `format`, `session` and `ai` (main sources) for `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, `Random`, the clock, threads, parallel streams, `synchronized`, `identityHashCode`, sorting and non-final static fields: none found.
- `client-gdx`, `desktop` and `client-core` for platform APIs (N10).

### Per module, since `dc3eca1`

| Module | What changed | Assessment |
|---|---|---|
| `format` | Nothing | – |
| `sim` | Changed: `ShipCollisions`, which resolves impacts first and then pushes ships apart in up to eight rounds, checking against walls and bodies; the shot cap in `Combat`; no landing on a deadly wall (`World`); `SlingPassages.forget`; `Rules.hash`. `internal` is 3,801 lines (3,565 before). | All inside `sim.internal`, with no change to `sim.api`. The code uses `StrictMath`, no hash collections and no new static state, and loops in slot order. `archtest` is unchanged and passes. |
| `ai` | The bot backs away inside 300 e and aims higher at a landed target. `Bot` and `package-info` now say the bot is asked once per step from the first step. | The contract I asked for in N1 is now in the Javadoc. |
| `session` | Tests only | – |
| `client-core` | New `InputMapper.unknownActions`. `GameData` checks each level as a match. `GameView` takes the weapon line from the data. `AudioDirector` uses absolute warning levels and logs a refused sound. The results ignore keys for 1.5 s. The shared view keeps its size when no ship is in play. `Starfield` refuses a view that is no view. | The logic is where it belongs. See N14 and N16. |
| `client-gdx` | `GdxAudio.started()` | A counter. No game rules. |
| `desktop` | `Game.resize` frees the pipelines. New `session()` and `audio()` for the smoke test, a `smoke` task, and `SmokeRun` among the tests. | No game rules. See N16. |
| `archtest`, `build-logic`, root build, hooks | Nothing | No rule switched off or weakened. |

### Interfaces and file formats

- `58466ee` changes two `api` packages:
  - `ai.api`: Javadoc of `Bot` and `package-info`;
  - `clientcore.api`: the new public `InputMapper.unknownActions`, and the Javadoc of `Palette`.

  Decision 0034 and `granssnitt.md` are in the same commit. N14 has a reservation.
- `1ae9850`, `b4aa996`, `92ba40d`, `3a8da92` and `974ce11` touch no file under an `api` package and nothing under `format/` or `assets/`. 0035's statement that no interface or file format changes is correct. `granssnitt.md` did not need to change.
- The flight lab's reference sum is unchanged (`DeterminismTest` passes). So is the duel's, `80c01b845523e324` (reproduced by me).

### The earlier flaws

| Flaw | State | What I saw |
|---|---|---|
| B1 | **Fixed** | `InputMapper` skips names it does not know (rows 71–74, 83–90), and `GameFlow` logs a warning (rows 89–96). `GameData.read` checks every level under every rule set with four fighters, using `Simulations.check`, and throws a `FormatException` (rows 51–67). `GameSession.open` catches it. Both rows of my B1 table are now tests in `GameSessionTest` (`aShipClassWithAWeaponTheGameHasNotIsFoundWhenTheGameOpens` and `settingsThatNameAnActionTheGameHasNotStillOpenTheGame`), and both passed in my run. `SettingsEditor` copies the key map (row 170), so an unknown name survives a save. |
| B2 | **Decided in part; (b) still open** | (a) 0034: a new shape is a change, not an addition; new constructors and queries are additions; there is no ninth colour. (c) 0034's list of frozen types is the same as `granssnitt.md` rows 33–41. `Palette`'s Javadoc names the player colours. (b) See below. |
| B3 | **Decided** | 0034: `GamepadState` is not frozen. In W9 it carries buttons and sticks, and `InputMapper` maps them to actions. `granssnitt.md` row 37 says the same. |
| B4 | **Decided, and a reference sum exists** | 0034 decides two things. A duel is not recorded in W3, and `Match`, `Replay` and `ReplayHeader` for matches remain drafts until W4. The rule set is part of a match's state sum (`World.java` row 355, `Rules.java` rows 78–92). `MatchDeterminismTest` holds the reference (row 26), and Modern and Klassisk now differ from step 0. The reference does not see what 0035 changed (N11). |
| B5 | **Fixed in part; the rest is open** | Fixed: the `client-core` row in `moduler.md`; in `granssnitt.md`, rows for `Bot`/`Bots` and `BotInput`, the status of `Match` and `Replay`, `GamepadState` and the frozen list; 0027 row 13 and `ai.api/package-info`; the promise in `GameSession.open` now holds; `AudioDirector`'s Javadoc and its absolute 30 and 20. Still open: the list below. |
| B6 | **Fixed (read, not run)** | `Game.resize` (rows 95–100) frees and forgets every pipeline. `GameView.panes` (rows 296–330) gives at most three pane sizes per window size (whole, half width, quarter), so the map stays small between resizes. I have not resized a window with a match on screen. |

**B2 (b), still open.** 0034 row 18 freezes `RenderStage`. It also says the W9 glow "is written as two stages, one horizontal and one vertical, each reading the previous one". 0007 (rows 50–51) said that this is exactly the case a straight chain cannot express. 0034 does not say why it now can.

Under the frozen contract, a stage gets one texture, the previous stage's output (`RenderStage.java` rows 8–19). It draws into a target the pipeline has just bound and cleared, and the pipeline takes its two buffers in turn (`RenderPipeline.java` rows 59–71). A glow is the sharp image plus a blurred copy of its bright parts. When the vertical stage runs, the sharp image is in the buffer it is drawing into, and it cannot read that buffer. What remains is one of two things:

- The horizontal stage writes the sharp image plus its horizontal blur, and the vertical stage adds a vertical blur of that. Each point then glows along x and along y, with only a faint round part. The glow is a cross, not a round halo.
- The horizontal stage keeps the blur in the alpha channel. Then the glow can only be one colour.

This is reasoning, not a test of a shader.

Suggestion: one sentence in 0034. Either `RenderStage` stays a draft until W9, as `GamepadState` does. Or a stage may own intermediate targets if it leaves the chain's target bound when it returns (my proposal in B2). Or the decision says that the W9 glow will be a cross or one colour, and that this is accepted.

**B5, still open:**

- `granssnitt.md` rows 30–31: `LabSession`, `FrameTimer` and `FlightFiles` still say "gäller för W1–W2". What they are after W3 is not said.
- `granssnitt.md` row 43: the inner parts are reached "through `LabSession`". They are now also reached through `GameSession`.
- `granssnitt.md` rows 53–64: the section on the render pipeline describes only the flight lab (`LabSession.scene`), not one pipeline per pane (0033). Row 64 still points to 0007 for what must be settled before the freeze; 0034 now settles it.
- `granssnitt.md` rows 7, 8, 10, 16, 21, 23 and 25 still say "fryses vid W1-grinden" (will be frozen at the W1 gate) about types that are already frozen (W2's N7). Row 25 (`ReplayHeader`) also does not say what 0034 says: for matches it remains a draft until W4.
- `moduler.md` row 18: "Om `client-gdx` håller sig till att rita bedömer agenten" (whether `client-gdx` keeps to drawing is judged by the agent). The module now also plays sound and reads gamepads.
- `moduler.md` row 25: `format` lists levels, rules, ships and weapons, but not the settings and sound files (`SettingsDef`, `SoundDef`).

### New findings

All Notes.

#### N10. FX_R18.02: my judgement is that it holds, by reading; no test shows it

**What I checked.** I listed every import in `client-gdx/src/main` and `desktop/src/main`. They are:

- `com.badlogic.gdx`: graphics, glutils, g2d, utils, files, controllers and `backends.lwjgl3`;
- `java.util`, `java.io` and `java.nio.file` (the settings file and the flight files);
- `java.time` (the name of the log file in `DesktopLauncher`) and `System.Logger`;
- the game's own `api` packages.

I searched the text of both trees and of `client-core` for `java.awt`, `javax.swing`, `javax.sound`, `org.lwjgl`, GLFW, `javafx`, `java.net`, `ProcessBuilder`, `Runtime.getRuntime`, `System.loadLibrary`, `sun.` and `jdk.internal`. None of them occurs. The only related call is one `System.exit` in `DesktopLauncher`.

**How each part goes through libGDX:**

| Part | Through |
|---|---|
| Graphics | `Lwjgl3Application`, `Gdx.gl`, `FrameBuffer`, `ShaderProgram`, `SpriteBatch`, `BitmapFont` |
| Sound | `Gdx.audio.newSound` on the `.wav` files (`GdxAudio.java` rows 21–25) |
| Keys | An `InputAdapter` on `Gdx.input` (`Game.java` rows 63–76) |
| Gamepads | gdx-controllers 2.2.4 (`com.badlogicgames.gdx-controllers`, libGDX's own extension) |
| Window and full screen | `Gdx.graphics` (`Window.java`) |

**Not part of the game.** The tests in `client-gdx` use `java.awt.image` and `javax.imageio` to compare images. `SmokeRun` uses `java.util.logging` and `System.exit`. Neither draws, plays sound, reads input or opens a window except through libGDX.

**Why it matters.** Under rule 1 in `CLAUDE.md`, my judgement does not make the requirement done.

**Suggestion (machine).** An `archtest` rule for the main classes of `client-gdx` and `desktop` that bans `org.lwjgl`, `java.awt`, `javax.swing`, `javax.sound` and `javafx`, with one planted fault per ban. It is `noPresentationLibraries` without `com.badlogic`. A test marked FX_R18.02 could then show the requirement.

#### N11. The duel's reference sum does not see what 0035 changed

**What.** The reference duel has 34 shots, 12 damage events, 2 ship collisions, 4 destroyed ships and 4 respawns.

- The two collisions are head-on rams at 587 e/s. When I cut ship collision damage to a thousandth, no ship was destroyed in that minute, so all four ships were destroyed by the two rams. No ship survives a collision, and no ship is destroyed by a shot.
- No shot reaches the speed cap, and Modern has no deadly walls.

So where ships end up after a collision never reaches the sum. Planted changes:

| Planted change in `sim` | Reference duel sum | `:sim:test` |
|---|---|---|
| Ships that meet during a step are not moved to where they touched and on from there (`ShipCollisions` rows 117–123 skipped) | Unchanged | **Every test passes** |
| No pushing apart (`SEPARATION_PASSES` 0) | Unchanged | 6 tests in `DamageTest` fail |
| Half the damage of ship collisions | Unchanged | 1 test in `DamageTest` fails |
| The old shot cap (`Combat`) | Unchanged | `CannonTest` fails |
| Landing on a deadly wall allowed again (`World`) | Unchanged | `RespawnTest` fails |
| No ship collisions at all (control) | Changes (`ee9ae401…`) | Not run |
| Ship collision damage a thousandth (control) | Changes (`dac0a065…`) | Not run |

**Why it matters.** The last line of 0035 says the duel's reference sum is unchanged. That is true, but the duel never runs these paths, so the line proves nothing about them. The first rule in 0035's section on ship collisions has no test that fails when it is removed. Without that rule, fast ships can end the step past each other and be pushed further apart in that direction. This last point is reasoning I have not run. FX_R04.20 is `pågår`, so nothing is claimed as done. This belongs to `flyglabb-domare` and `kravrevisor` as well.

**Suggestion (machine).**

1. Reference sums for the scripted contact scenarios that `DamageTest` and `CannonTest` already set up: a row of fighters pushed into a wall in Grottan, and a shot fired from a ship at the cap. Store them as constants, like `REFERENCE_AFTER_ONE_MINUTE`.
2. A test for the first rule: two fighters meeting head-on near the hard cap end the step each on its own side.
3. The last line of 0035 should say that the reference duel does not exercise these paths.

#### N12. The hook does not guard frozen types outside `api` packages

**What.** `tools/hooks/pre-commit` (rows 22–30) asks for a decision note only when a file matching `/api/.*\.java$` is staged. `RenderStage` and `RenderPipeline.InterfacePainter`, which 0034 freezes, live in `client.gdx.render`. A change to them goes through without a decision note.

**Suggestion (machine).** Add the two files to the hook's pattern. Or move them into a `client.gdx.api` package; then the existing hook and the `api`/`internal` rule in `archtest` cover them.

#### N13. Decision notes are changed after the fact

**What.** `docs/adr/README.md` row 5 says a note is not changed afterwards. In this range:

- 0035 was changed in three later commits;
- 0033 was changed in `1ae9850`;
- 0027 was changed in `58466ee`. That change followed my own B5 suggestion; I should have asked for a sentence in a new note instead.

Earlier, 0020, 0023, 0029 and 0031 were changed the same way. Only the tag `wave-1` exists, so "since the previous wave tag" has no base for W2 or W3.

**Suggestion.** Either the README says a note may be corrected within its own wave until the gate, or the rule is enforced (machine): the hook rejects changes to a `docs/adr/NNNN-*.md` that existed at the last wave tag, except to its Status line. Tag each gate when it passes.

#### N14. Skipping unknown names in the settings is not in any decision

**What.** `InputMapper.unknownActions` is new in a frozen type. The behaviour behind it is a rule of the settings file:

- an unknown action name is skipped with a warning;
- the name is kept when the settings are saved.

That rule is not in 0029, 0034 or `granssnitt.md`. 0034 names `InputMapper` only in its table of frozen types.

**Suggestion.** One line in 0034, or in a new note.

#### N15. What the state sum covers, before W4 records matches

**What.** The sum covers the tuning values and, now, the rule set. It does not cover the ship class, the weapon, or each pilot's team and ability (`Ships.hash` rows 223–252, `Shots.hash` rows 75–87, `World.stateHash` rows 340–355). 0034 puts the rule set in the sum because it "decides what happens next". The same is true of these.

Also, `Rules.lastStanding` doubles as "this is a match" (`Rules.java` rows 42 and 61). It also decides whether the rules enter the sum. A W5 mode that does not end with the last ship standing will need a flag of its own.

**Suggestion.** For W4: either these enter the sum, or the data checksum in the replay header covers every file the match reads (earlier B4).

#### N16. Numbers and names in code, and code that only tests use

Continues N4 and N5.

| Where | What |
|---|---|
| `GameView.java` rows 371–372 | `Map.of("cannon", "Kanon")`: the weapon's display name is a table in code. A new weapon in the data is shown by its id. `RuleSet` has a `name`; `WeaponDef` does not. |
| `GameFlow.java` row 72 | 1.5 s |
| `SimpleBot.java` row 38 | 300 e |
| `Game.session()`, `Game.audio()`, the public `GdxAudio.started()` | Used only by `SmokeRun` among `desktop`'s tests |

0034 freezes `InputMapper`'s signatures. `keyFor` and `takePress(player, action)` are therefore frozen, still without a user in the game's code. That answers N5's question.

### The earlier Notes

N1–N9 are as before, with three exceptions:

- N1: the bot's contract is now in the Javadoc.
- N4 and N5: see N16.
- N7: my judgement on FX_R18.02 is in N10.

### What I could not check

- Not run by me: `check`, `labb` and `soak` (the caller's runs report them green), `:desktop:smoke` and `run`.
- I have not seen the window, heard the sound, tried a gamepad, or resized a window with a match on screen. B6 is fixed by reading only.
- Whether the collisions of 0035 are right as physics is for `flyglabb-domare`. The images are for `bildgranskare`, and the requirement statuses for `kravrevisor`.
- The argument about the glow (B2 b) is reasoning. I have not written or run a shader.
- I count libGDX's own use of LWJGL, GLFW and OpenAL inside its lwjgl3 backend as "through libGDX" (N10).
- My programs and planted changes ran in a clone in my scratch space. Nothing git tracks in the repository has changed, except that this section has been appended.

### The gate

**No Blocker. For my part the gate can pass once 0034 says how the W9 glow gets the sharp image (or leaves `RenderStage` a draft until W9) and the remaining lines of B5 are corrected. Both are text.**
