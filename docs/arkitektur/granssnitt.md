# Gränssnitt

De gränssnitt som modulerna möts genom. Ett fryst gränssnitt ändras bara med en beslutsnotering (`docs/adr/`) och nya referensfiler. Källan är alltid Javadoc i koden; det här är översikten.

| Gränssnitt | Modul | Status | Syfte |
|---|---|---|---|
| `Simulation` | sim.api | fryst sedan W1-grinden | `step(TickInput, EventSink)` tar ett steg på 1/120 s och lämnar sedan stegets händelser; `view()`, `tick()`, `stateHash()` |
| `Simulations` | sim.api | fryst sedan W1-grinden | `create(bana, värden, spelare, frö)` skapar flyglabbets värld; `create(MatchSetup)` en match (`docs/adr/0022`); `check(...)` listar varför en bana eller match inte går att spela; `tuningNames()`; `tuningProblem(namn, värde)` |
| `MatchSetup`, `Pilot`, `Ability` | sim.api | nya i W3; `MatchSetup` fick läget och `Pilot` lasten i W5 | Allt en match börjar från: bana, värden, regler, vapen, en pilot per plats (skeppsklass, lag, liv, förmåga: efterbrännare eller broms), frö (`docs/adr/0022`, `0025`), och sedan W5 läget: duell, lopp på tid eller lopp där den förste i mål vinner (`0056`), och pilotens skott i magasinen (`0060`) |
| `TickInput`, `PlayerInput`, `EventSink`, `SimConstants` | sim.api | fryst sedan W1-grinden; `SimConstants` fick taken i W4 (`docs/adr/0045`) | Stegets nummer, ett `PlayerInput` per spelarplats, kommandon; sväng −1…1 (+1 är höger, medurs), gas 0…1, knappar, önskad riktning; 120 steg per sekund; högst 200 i nivå A och 2 048 skott i nivå B |
| `Command` | sim.api | utkast till W4 | Förseglat; i dag `SetTuning(namn, värde)`, `SpawnFreeBody`, `Explode` (impulsen i centrum sedan `0040`) |
| `SimEvent` | sim.api | utkast till W4 | Förseglat; i dag `Collided` (vad som träffade vad, var och hur hårt), `Landed`, `Crushed`, `Exploded` (en tryckvåg börjar: centrum, impuls, frontfart, frontbredd, räckvidd; `0040`), `SlingBonus`, och sedan W3 `Fired`, `Damaged`, `Destroyed`, `ObjectDestroyed` (`0043`), `ShipsCollided` (`docs/adr/0023`), `Respawned`, `MatchOver` (`0024`). Sedan W4 kan `Collided` gälla ett löst föremål (`Surface.OBJECT`) och skada komma av ett (`DamageCause.OBJECT`) (`0051`); sedan W5 också av en zon (`DamageCause.ZONE`, `0054`); `GatePassed` när ett skepp tar nästa port i ett lopp (`0056`); `EquipmentChanged` när ett landat skepp byter utrustning på en platta (`0060`) |
| `WorldView`, `ShipState`, `BodyState`, `FreeBodyState` (med skrov och form sedan `0043`), `WaveState` (med frontfart sedan `0046`), `Vec2`, `PredictedPath` | sim.api | utkast till W4 | Skrivskyddad vy med oföränderliga ögonblicksvärden; ett eget objekt, inte simuleringen. Också `gravityAt`, `escapeSpeedAt`, `predictPath` (banprognos) och tryckvågorna som pågår, `waveCount`/`wave` (`0040`). Sedan W5 `race(plats)` med `RaceStatus`: nästa port, antal portar, i mål, lopptid (`0056`) |
| `ShipStatus`, `ShotState`, `MatchStatus` | sim.api | nya i W3; `ShipStatus` utökad i W5 | Skeppets resurser, liv och skydd (`status(plats)`), skotten i luften (`shotCount()`, `shot(i)`) och matchens läge (`match()`) (`docs/adr/0023`, `0024`). Sedan W5 också utrustningen, skotten kvar, totalmassan och accelerationen (`0060`) |
| `LevelDef`, `WallDef`, `BodyDef`, `OrbitDef`, `FreeBodyDef`, `SpawnDef`, `Point`, `GravityPointDef`, `PadDef`, `ZoneDef`, `GateDef` | format.api | fryst; version 5 under W5 | Banformatet. Version 2 lade till kroppens slungbonus (`docs/adr/0019`), version 3 jämn gravitation och dödliga väggar (`0021`), version 4 det lösa föremålets skrov och form, så att det kan vara en asteroid (`0043`), version 5 hur banans värld beter sig: kant, motstånd, bränsle, lägen, gravitationens roll, beskrivning, byggare och kamerans gränser (`0052`), väggens material (`0053`), och gravitationspunkter, plattor, zoner och portar (`0054`); äldre versioner läses in och förs över |
| `TuningSet` | format.api | fryst sedan W1-grinden | Namngivna avstämningsvärden. Avstämningsformatet är version 4 sedan W4: tryckvågens värden (`0040`), och version 5 under W5: motorns bränsle och den mjuka kanten (`0052`); äldre versioner förs över |
| `ShipDef` | format.api | version 2 sedan W3, version 3 under W5 | Skeppsklassen: form, radie, massa, motorkraft, rotation, skrov, sköld, energi, bränsle, vapen (`docs/adr/0021`); i version 3 utrustningen klassen kan bära med massan för varje, och magasinen per vapen (`0060`); version 2 förs över |
| `WeaponDef`, `RuleSet` | format.api | nya i W3 | Ett vapen, i version 2 sedan W4 med en sprängverkan där skottet slutar, som bombens (`0044`); en namngiven regeluppsättning (`docs/adr/0021`) |
| `SoundDef` | format.api | ny i W3 | Ett ljuds parametrar: slag, förtur, vågform, ton, brus, kurva, längd, styrka (`docs/adr/0032`) |
| `SettingsDef` | format.api | version 2 sedan W4 | Spelarens inställningar: styrning per spelare, volymer, bild, flyghjälp, språk, textstorlek (`docs/adr/0029`); i version 2 förvrängning, skärmskak, blixtar och partiklar var för sig (`0047`); version 1 förs över |
| `Formats`, `LevelChecks`, `FormatException` | format.api | fryst sedan W1-grinden | Läsa och skriva; välformadhet; fel med fil och fält |
| `RecordsDef` | format.api | ny i W5 | Spelarens bästa tider, en per bana, läge och regeluppsättning, med märket för ändrade regler (`docs/adr/0057`) |
| `ProfilesDef` | format.api | ny i W5 | Spelarnas profiler: namn, färg, tangenter och statistik per profil; framsteg kommer med uppdragen (`docs/adr/0061`) |
| `TextsDef` | format.api | ny i W5 | Gränssnittets texter på ett språk, en fil per språk (`assets/text/sv.json`, `en.json`): text per nyckel, med numrerade platshållare `{0}`, `{1}` …; `Formats.readTexts`; `TextsDef.placeholders` räknar en texts platshållare (`docs/adr/0059`). Sedan W5 vägrar läsningen av alla filer ett fält som står två gånger |
| `FormatVersion` | format.api | gäller | Versionsnummer per slags fil: bana 5, avstämning 5, skepp 3, vapen 2, regler 1, inställningar 2, ljud 1, rekord 1, texter 1, profiler 1 |
| `InputSource` | session.api | fryst sedan W1-grinden | Lämnar ett `PlayerInput` per steg; människa, senare bot och fjärrspelare |
| `Bot`, `Bots` | ai.api | nya i W3; `Bots.racer` ny i W5 | En bot läser vyn och lämnar `PlayerInput`, en gång per steg; `Bots.simple` är den enkla boten (`docs/adr/0027`, `0028`), `Bots.racer` loppboten som flyger portarna i ordning (`0056`) |
| `LevelDocument`, `Edit`, `ObjectId`, `LevelObject`, `ObjectKind` | editorcore.api | nya i W5, inte frysta (`docs/adr/0058`) | Banan som redigeras: ny, öppna och spara som byte. Varje ändring är en `Edit` (förseglad: banans fält, ett föremåls fält, placera, rita polygon, flytta, vrida, skala, kopiera, ta bort, hörn) och kan ångras och göras om i 500 steg; flera ändringar kan vara ett steg. Föremål nås med ett id som står sig så länge dokumentet är öppet. Spara ger filens byte; `file` och `saved` delar det i två, så att banan märks sparad först när filen är skriven |
| `EditorDefaults`, `Snapping` | editorcore.api | nya i W5 (`0058`) | Vad en ny bana och ett placerat föremål börjar som, ur banfilen `data/editor/defaults.json`; fästning mot rutnät och vinkelsteg |
| `Schema`, `SchemaField`, `Unit` | editorcore.api | nya i W5 (`0058`) | Varje fält i banformatets poster med beskrivning, enhet, förval, val och om det får utelämnas; poster och fält hittas genom reflektion, så att ett nytt fält syns och testet kräver dess beskrivning |
| `LevelCheck`, `Problem`, `PlayData` | editorcore.api | nya i W5 (`0058`) | Listar banans fel och varningar med det föremål de gäller: simuleringens kontroll av matchen med så många Fighters som spelet tar emot (`PlayData.players`) under varje regeluppsättning och läge (startpunkter i vägg, kropp eller bana, för stark dragning), tal som inte är ändliga, saknade kroppar i banor, zon helt i väggar, läge utan nödvändiga föremål, formatets första fel; varning när en kropps bana korsar en vägg eller en annan kropps bana |
| `PhysicsAids`, `GravitySource`, `FieldSample`, `BodyPlace`, `CursorReading` | editorcore.api | nya i W5 (`0058`) | Gravitationen som data för editorn, ur simuleringen: varje källas räckvidd och gränsen där dragningen är lika med Fighterns acceleration, fältet på ett rutnät, kropparnas platser och banor vid en speltid, provkroppens väntade bana, och vid markören flykthastighet, fart för cirkelbana och hur mycket en passage svänger |
| `Symmetry` | editorcore.api | ny i W5 (`0058`) | Spegeln: i två delar (vänster–höger, upp–ner, halvt varv) eller fyra; `LevelDocument.setSymmetry` och `images` ger det placerade föremålet dess spegelbilder och håller dem kopplade genom varje ändring |
| `ObjectList`, `ListedObject` | editorcore.api | nya i W5 (`0058`) | Listan över banans föremål med sökning på namn och platsen att gå till: mitten och storleken att visa |
| `ReplayHeader` | session.api | ändrad i W4: uppställningsraden (`docs/adr/0050`) | Programversion, kontrollsummor för bana och data, antal spelare, frö, och en rad om hur matchen ställs upp igen (`-` för flyglabbet) |
| `Match` | session.api | utkast till W4 (`docs/adr/0034`) | Driver simuleringen i fast takt: `advance(sekunder, mottagare)`, `alpha()`, `submit(kommando)`; lämnar ut vy, stegnummer och tillståndssumma. Sedan W3 paus, spelhastighet 0,5–1,5 och händelselyssnare (`docs/adr/0026`) |
| `BotInput` | session.api | ny i W3 | En bot som indatakälla för en spelarplats (`docs/adr/0027`) |
| `MatchStats`, `PlayerStats`, `Series` | session.api | nya i W3 | Statistik per spelare ur händelserna; en serie dueller till ett antal vinster (`docs/adr/0026`) |
| `Replay`, `Recorder`, `Playback`, `ReplayException` | session.api | inspelningsformat 2 sedan W4; spelar in flyglabbet och dueller (`docs/adr/0050`) | Inspelning och uppspelning; vägrar fel programversion, bana eller data, och en inspelning som inte leder till sin slutsumma. Format 1 läses fortfarande |
| `LabSession` | clientcore.api | gäller; flyglabbet är ett läge i spelet sedan W3, inte fryst (`docs/adr/0033`); `Environment` fick språket i W5 | Flyglabbet som programmet kör det: `open`, `frame`, `scene`, textrader, `close`. Sedan W5 på det språk omgivningen anger, och raden över reglagepanelen (`panelHelp`) kommer härifrån (`0059`) |
| `FrameTimer`, `FlightFiles` | clientcore.api | gäller för flyglabbet, inte fryst | Utjämnad tidmätning med given klocka; sparar varje flygning som inspelning och värdelista, och sedan W4 varje duells inspelning (`0050`) |
| `Control`, `Controls` | clientcore.api | gäller för flyglabbet | Hållna tangenter blir reglage och engångstryck i flyglabbet; `Controls` är en `InputSource` |
| `AudioPort`, `Sound` | clientcore.api | ny i W3, fryses vid W3-grinden (`docs/adr/0034`) | Spela, ändra och stoppa ljud; spelets ljud med sina filnamn (`docs/adr/0032`) |
| `GamePane`, `HudBlock` | clientcore.api | nya i W3; `GamePane` ändrad i W4 | En ruta av skärmen med egen kamera, scen, vågfronter och HUD; delad skärm (`docs/adr/0031`). Sedan W4 även gränssnittsformer som ritas efter förvrängningen: radarn och pilarna i kanten (`0049`) |
| `GameSession`, `MenuScreen`, `MenuRow` | clientcore.api | nya i W3; `GameSession.Environment` ändrad i W4 och W5; `GameSession.editor()` ny i W5 (`0058`) | Spelet som programmet kör det: menyer, duell, paus, resultat, inställningar som tillstånd (`docs/adr/0030`). Omgivningen ger sedan W4 programversionen och tar emot varje duells inspelning (`0050`), och sedan W5 spelarens egna filer, där spelet självt läser och sparar inställningarna och rekorden (`0057`). Sedan W5 på svenska eller engelska efter inställningarnas språk, med texterna ur `assets/text` (`0059`) |
| `EditorSession` | clientcore.api | ny i W5 (`docs/adr/0058`) | Editorns fönster som logik: ny, öppna, spara och spara som egen; verktyg, mus och tangenter; ritytan och översiktskartan som `DrawList`; egenskapspanelen gjord ur schemat med enhet och förval; föremålslistan, felen, avläsningen vid markören, tidsreglaget; spegeln; provspel. Nås genom `GameSession.editor()` medan spelaren är i editorn. `client-gdx` visar den med VisUI |
| `HomeFiles` | clientcore.api | ny i W5 | Spelarens egna filer i användarens katalog: läsa, skriva (och säga om filen blev skriven, `docs/adr/0058`), lista en mapp (spelarens egna banor), flytta undan en trasig fil (`docs/adr/0057`) |
| `InputMapper`, `Action`, `MenuKey` | clientcore.api | ny i W3, fryses vid W3-grinden (`docs/adr/0034`); ändrad i W5 före grinden (`0059`) | Tangenter och handkontroller till reglage för upp till fyra spelare, med kantdetektering; menytangenter; tangenttestare (`docs/adr/0029`). `Action.SECONDARY` för det andra vapnet sedan W4 (`0044`). I W5 försvann `Action.label()`: menyerna namnger handlingarna ur texterna; `keyFor` ger bara tangenter, och `gamepadDrives` säger om en spelares handkontroll styr handlingen (`0059`) |
| `GamepadState` | clientcore.api | ny i W3, utkast till W9 (`docs/adr/0034`) | En handkontroll i spelets termer; bär i dag handlingar, i W9 knappar |
| `DrawList`, `Palette` | clientcore.api | fryses vid W3-grinden i nuvarande form (`docs/adr/0031`, `0034`) | Det som ska ritas, i ritordning, i skärmens bildpunkter; de åtta grundfärgerna |
| `FrameContext`, `Ring` | clientcore.api | fryses vid W3-grinden (`docs/adr/0034`) | Bildrutans storlek och vågfronter, högst åtta |
| `RenderStage` | client-gdx | utkast till W9 (`docs/adr/0036`) | Ett steg i ritkedjan; ritar i det mål kedjan har bundit |
| `RenderPipeline.InterfacePainter` | client-gdx | fryses vid W3-grinden (`docs/adr/0034`) | Ritar gränssnittet sist, ovanpå den färdiga bilden |

Kamera, scenbygge, partiklar, stjärnor, reglagepanel, mätvärdestext och gränssnittets texter (`Texts`) ligger i `clientcore.internal` och nås genom `LabSession` och `GameSession`.

Besluten bakom `sim.api` och banformatet står i `docs/adr/0010`; besluten bakom `session.api` och `clientcore.api` i `docs/adr/0011`. Vad som fryses vid W1-grinden och varför resten väntar står i `docs/adr/0013`; vad "fryst" betyder står i `0014`. Tilläggen i W2 står i `0016`, `0018` och `0019`; i W3 i `0021`–`0036`, och vad som fryses vid W3-grinden i `0034` och `0036`. Fryst gäller signaturer och tidpunkter; nya metoder, kommandon, händelser och frågor till vyn är tillägg.

## Kommer

| Gränssnitt | Modul | Våg |
|---|---|---|
| `Transport` | net | W10 |

## Ritkedjan

```
LabSession.scene(…) eller spelets ruta (GamePane) → DrawList → DrawListPainter (i WorldStage)
GamePane.overlay() → DrawList → OverlayPainter (i present, före texten)

WorldStage → DistortionStage → GlowStage → present(…, gränssnitt)
  världen      böjer bilden       glöd        kopierar till målet, ritar sedan gränssnittet
```

Flyglabbet har en ritkedja; i spelet har varje ruta en egen ritkedja i sin storlek (`docs/adr/0033`). Varje steg ritar till en bild i minnet och läser föregående stegs bild. Två bilder används växelvis. `RenderPipeline.standard(...)` sätter ihop kedjan; programmet och bildtesterna använder samma. Gränssnittet ritas av `present` efter världens alla steg och förvrängs därför aldrig.

Bildtesterna beskrivs i `docs/adr/0006-bildtester.md`. Det som måste avgöras innan gränssnitten fryses stod i `docs/adr/0007`; vad som fryses vid W3-grinden står i `0034`, och att `RenderStage` väntar till glöden i W9 i `0036`.
