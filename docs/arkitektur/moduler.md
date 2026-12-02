# Moduler

Vad varje modul ansvarar för, vad den får bero på, och vad som finns i den just nu. Beslutet bakom uppdelningen står i `docs/adr/0002-moduler-och-granser.md`.

## Regler

Tre slag av moduler (se `docs/adr/0007`):

| Slag | Moduler | Regler |
|---|---|---|
| Spelmoduler | `format`, `sim`, `ai`, `session`, `client-core`, `editor-core` | Ren Java utan grafik och ljud. Uppdelade i `api` och, där det finns något att dölja, `internal` (`session` har bara `api`). `sim`, `format`, `ai` och `session` är deterministiska: ingen klocka, `Math`, ofröad slump, osorterade samlingar, trådar eller föränderligt statiskt tillstånd. `client-core` får använda `Math`, men tar tid och frö från den som anropar. `editor-core` håller samma sex regler, så att den räknar likadant på varje plattform (`archtest`: `editorLogicComputesTheSameEverywhereAndKeepsNoStaticState`, sedan W5). |
| Verktygsmoduler | `testkit`, `kravtool`, `archtest`, `lab` | Ren Java. Ingår inte i spelet. |
| libGDX-moduler | `client-gdx`, `desktop` | Tunna adaptrar; ingen spellogik. |

- En ren modul har inte libGDX på klassvägen (`fysix.pure-module` i `build-logic/`), varken direkt eller genom ett annat beroende.
- Varje modul måste ange sitt slag; rotbygget fallerar annars.
- Vilka moduler en modul får bero på står i tabellen `allowedModuleDependencies` i rotens `build.gradle.kts`. Ett beroende utanför den fallerar bygget. Tabellen och det här dokumentet ska säga samma sak.
- Reglerna för spelmoduler kontrolleras av `archtest`, med ett planterat fel per förbud. `archtest` läser också libGDX-modulernas klassfiler och kontrollerar där det som gäller hela spelet: ingen väg in i en annan moduls `internal`, ingen utskrift förbi loggen, inget nätverk. Om `client-gdx` och `desktop` håller sig till att rita, spela ljud och läsa tangenter och handkontroller, utan spellogik, bedömer agenten `arkitekturvakt`.
- En modul skapas i den våg som först behöver den.

## Moduler som finns

| Modul | libGDX | Ansvar | Beror på | Innehåll i dag |
|---|---|---|---|---|
| `format` | nej | Dataformat: banor, regler, skepp, vapen, inställningar, ljud, botarnas data (`BotsDef`, sedan W6), gränssnittets texter; läsning, versionsbyte, kontroll av att filen är välformad | – | Banformat version 6 (`LevelDef` m.fl.; stjärnor, kanontorn, plock, behållare och minor sedan W6, `0062`; datorstyrda skepp, vägar och vågor, `EnemyDef`, `PathDef`, `WaveDef`, `0065`), avstämningsformat version 6, `TuningSet`, skeppsklasser (`ShipDef`, version 3: utrustningens massa och magasinen, `0060`), vapen (`WeaponDef`, version 3: ett vapen som lägger minor, `LaidMineDef`, `0065`), regeluppsättningar (`RuleSet`), inställningar (`SettingsDef`, version 2), ljudparametrar (`SoundDef`), bästa tider (`RecordsDef`, sedan W5), spelarnas profiler (`ProfilesDef`, sedan W5, `0061`), botarnas data (`BotsDef`, sedan W6, `0063`; version 2 med det datorstyrda skepp behöver, `0065`), gränssnittets texter (`TextsDef`, sedan W5), `Formats` (läsa och skriva), `LevelChecks`; i `internal` JSON-läsaren, versionsbytena och kontrollen av värden |
| `sim` | nej | Simuleringen: fysik, regler, händelser; kontroll av att en bana är spelbar | format | `sim.api` (se `granssnitt.md` för vad som fryses). `sim.internal`: gravitation, kroppar i banor, väggar med rutnät, svepta krockar, skepp med klasser, fria föremål, landning, slungbonus, sandlåda, skott och skada, krockar mellan skepp, återuppståndelse, duellens slut, efterbrännare och broms, tillståndssumma; sedan W4 tryckvågor, explosioner med splitter, motorstråle, asteroider, bomben, krockar med lösa föremål och taken för nivå A och B; sedan W6 datorstyrda skepp i platser efter spelarnas (`Computers`), läget Vågor (`EnemyWaves`) och minor som skepp lägger ut (`0065`) |
| `ai` | nej | Botar: läser `WorldView`, lämnar `PlayerInput` (`docs/adr/0027`, `0063`) | sim | `Bot`, `Bots.duel`: boten som strider, i prioritetsordning (undvik krock, undvik skott, tanka eller laga, uppgift eller anfall, patrullera) och med en av tre svårighetsgrader ur `data/bots.json`; `Bots.computer`: piloten för ett datorstyrt skepp, med skeppets beteende som uppgift och klassens vapen (kanon, bomber, minor) (`0065`); `Bots.racer`: loppboten |
| `session` | nej | Matchslinga, indatakällor, repris, statistik; senare telemetri | sim, ai | `Match` (fast takt, högst åtta steg per bildruta, paus, spelhastighet), `InputSource`, `BotInput`, `Replay` med `ReplayHeader` (inspelningsformat 2, flyglabbet och dueller), `Recorder`, `Playback`, `MatchStats`, `Series` |
| `client-core` | nej | Allt som avgör vad som visas, hörs och hur tangenter blir reglage, utan att rita; editorns fönster som logik (`docs/adr/0058`) | session, editor-core | `api`: `GameSession` (spelets flöde: menyer, duell, paus, resultat, inställningar), `InputMapper` med `Action`, `MenuKey`, `GamepadState`, `AudioPort` och `Sound`, `GamePane`, `HudBlock`, `MenuScreen`, `LabSession` (flyglabbet), `Controls`, `DrawList`, `Palette`, `FrameContext`, `FrameTimer`, `FlightFiles`, `HomeFiles` (spelarens egna filer, sedan W5). `internal`: spelets tillstånd och uppställning, spelbild med delad och gemensam kamera och HUD, ljudstyrning, ljudsyntes, kamera, automatisk zoom, scenbygge, partiklar, stjärnor, flyglabbets delar; sedan W4 vågornas ringar, explosionernas blixt, rök och skärmskak, sköldmärken, radar och kantpilar, inspelning av dueller; sedan W5 gränssnittets texter på svenska och engelska (`Texts`, ur `assets/text`), bästa tider (`BestTimes`), profiler (`ProfileStore`), inställningarna genom spelarens filer (`SettingsStore`), egna banor ur `banor/`, loppets visning och banans märken för plattor, zoner, gravitationspunkter och portar (`LevelMarks`), och editorns fönster som logik: `api` `EditorSession` (nås genom `GameSession.editor()`), `internal` `EditorModel` (filer, paneler, knappar, tangenter), `EditorPointer` (musen och verktygen), `EditorCanvas` (bilden och översiktskartan), `PropertyRows`, `EditorTexts`; provspel från editorn (`GameMatch`); sedan W6 läget Vågor i uppställningen, visningen och resultaten, datorns skepp med egna botar i platserna efter spelarnas, och editorns verktyg Fiende (`0065`) |
| `editor-core` | nej | Banredigerarens logik utan fönster (`docs/adr/0058`) | format, sim | `api`: `LevelDocument` (ny, öppna, och spara som byte i två steg, `file` och `saved`, ångra och gör om i 500 steg), `Edit` (förseglade ändringar: banans fält, ett föremåls fält, placera, rita polygon, flytta, vrida, skala, kopiera, ta bort, hörn), `ObjectId`, `LevelObject`, `ObjectKind`, `EditorDefaults` (det nya och de placerade föremålen ur `assets/data/editor/defaults.json`), `Snapping`, `Schema` med `SchemaField` och `Unit` (banformatets fält med beskrivning, enhet och förval), `LevelCheck` med `Problem` och `PlayData` (banans fel och varningar, bedömda med så många Fighters som spelet tar emot under varje regeluppsättning), `PhysicsAids` med `GravitySource`, `FieldSample`, `BodyPlace` och `CursorReading` (gravitationen som data, ur en simulering av banans gravitation), `Symmetry` (spegeln), `ObjectList` med `ListedObject` (föremålslistan med sökning och gå till). `internal`: tillstånd, fält genom reflektion, fältens texter, flyttning och vridning av varje slags föremål, kontrollen, kropparnas banor som ringar, polygoner, världen med bara banans gravitation, spegelgrupperna; sedan W6 `ObjectKind.ENEMY` och `PlayData.ships`, och spelarna i ett lag i kontrollen av läget Vågor (`0065`) |
| `testkit` | nej | Hjälp för tester i alla moduler | – | `@Krav`, `Props` (slumpade fall med frö), `JavaLiterals` (strängarna i källkod, för testerna som läser källkoden; sedan W5) |
| `kravtool` | nej | Kravspårning; körs av bygget, ingår inte i spelet | – | Register, testsökning, matris, tabeller, kontroll |
| `lab` | nej | Fysiklabbet: uppställda scener som mäter vad simuleringen gör och jämför med krav och startvärden (`./gradlew labb`); ingår inte i spelet (`docs/adr/0012`) | sim, format | Elva scener: gravitationskurva, passage, slunga, cirkelbana, tunnling, determinism, medföljande banan, fartaksprov, vapnen med bomben och lasten (sedan W5), banans värld (sedan W5), stegtid; rapport, diagram |
| `archtest` | nej | Arkitekturregler; bara tester | format, sim, ai, session, client-core, editor-core, testkit; läser klassfilerna från client-gdx och desktop, och källkoden i alla moduler | Tolv regler på klassfilerna, och två på källkoden: inget `catch`-block får svälja sitt fel (FX_R18.10, `0038`), och inga svenska ord i spelets kod, i alla moduler utom `kravtool`, `lab` och `testkit`, utom i loggen, filnamn och några namngivna undantag (FX_R16.09, `0059`); den regeln läser också `assets/text`. Varje förbud har ett planterat fel som måste rapporteras med sitt hela namn. Påhittade typer med libGDX- och LWJGL-namn gör att förbuden mot bibliotekets logg, nätverk och grafik kan planteras |
| `client-gdx` | ja | Tunna adaptrar mot libGDX | client-core (editor-core bara när spelet körs: `client-core` använder det som `implementation`, och `EditorSession` visar inga av dess typer) | Ritkedjan: `RenderPipeline`, `WorldStage`, `DistortionStage`, `GlowStage`; `DrawListPainter`; text för flyglabbet, menyerna och HUD (`TextPainter`, `LabInterface`, `MenuPainter`, `HudPainter`); skiljelinjer för delad skärm; gränssnittsformer efter förvrängningen (`OverlayPainter`, sedan W4); ljud (`GdxAudio`); handkontroller (`GdxGamepads`); editorns fönster i scene2d med VisUI 1.5.9 (`editor`: `EditorScreen` med verktygsrader, ritytan och översiktskartan genom `DrawListPainter`, och panelerna; `PropertyPanel`; `EditorSkin`, sedan W5). Bland testerna: ritprovet och bildjämförelsen |
| `desktop` | ja | Programmets start | client-gdx; i testerna testkit | `DesktopLauncher.configuration`: fönstret och ljudkällorna, som programmet och röktestet öppnar det; `Game`: fönstret kring `GameSession`; `LabMode`: flyglabbet i samma fönster; `HomeDirectory`: spelarens egna filer i användarens katalog, inställningarna, rekorden och de egna banorna (sedan W5; spelet läser och skriver dem genom `HomeFiles`); programmet bär spelets filer (`assets`) i sitt eget paket, så att de hittas var det än startas; `Keys`: flyglabbets tangenter; `Version`: programversionen ur bygget (sedan W4) |

## Moduler som kommer

| Modul | Våg | Ansvar | Beror på |
|---|---|---|---|
| `net`, `server` | W10 | Protokoll, transport, fristående värd | session |

## Beroenden

```
format ← sim ← ai ← session ← client-core ← client-gdx ← desktop
format ← editor-core
sim    ← editor-core
editor-core ← client-core (editorns fönster som logik, `EditorSession`, `0058`)
session ← net ← server
testkit, kravtool, archtest, lab: bara i tester och bygge
```

En pil pekar på det som används. Inget pekar tillbaka.
