# Moduler

Vad varje modul ansvarar för, vad den får bero på, och vad som finns i den just nu. Beslutet bakom uppdelningen står i `docs/adr/0002-moduler-och-granser.md`.

## Regler

Tre slag av moduler (se `docs/adr/0007`):

| Slag | Moduler | Regler |
|---|---|---|
| Spelmoduler | `format`, `sim`; senare `ai`, `session`, `client-core`, `editor-core` | Ren Java utan grafik och ljud. Uppdelade i `api` och `internal`. `sim` och `format` är deterministiska: ingen klocka, `Math`, ofröad slump, osorterade samlingar, trådar eller föränderligt statiskt tillstånd. |
| Verktygsmoduler | `testkit`, `kravtool`, `archtest` | Ren Java. Ingår inte i spelet. |
| libGDX-moduler | `client-gdx`, `desktop` | Tunna adaptrar; ingen spellogik. |

- En ren modul har inte libGDX på klassvägen (`fysix.pure-module` i `build-logic/`), varken direkt eller genom ett annat beroende.
- Varje modul måste ange sitt slag; rotbygget fallerar annars.
- Vilka moduler en modul får bero på står i tabellen `allowedModuleDependencies` i rotens `build.gradle.kts`. Ett beroende utanför den fallerar bygget. Tabellen och det här dokumentet ska säga samma sak.
- Reglerna för spelmoduler kontrolleras av `archtest`, med ett planterat fel per förbud. `archtest` kan inte se libGDX-modulerna; dem bedömer agenten `arkitekturvakt`.
- En modul skapas i den våg som först behöver den.

## Moduler som finns

| Modul | libGDX | Ansvar | Beror på | Innehåll i dag |
|---|---|---|---|---|
| `format` | nej | Dataformat: banor, regler, skepp, vapen; läsning, versionsbyte, kontroll av att filen är välformad | – | Banformat version 1 (`LevelDef` m.fl.), `TuningSet`, `ShipDef`, `Formats` (läsa och skriva), `Migration`, `LevelChecks` |
| `sim` | nej | Simuleringen: fysik, regler, händelser; kontroll av att en bana är spelbar | format | `sim.api` (utkast, fryses vid W1-grinden). `sim.internal`: gravitation, kroppar i banor, väggar med rutnät, svepta krockar, skepp, fria föremål, tillståndssumma |
| `testkit` | nej | Hjälp för tester i alla moduler | – | `@Krav`, `Props` (slumpade fall med frö) |
| `kravtool` | nej | Kravspårning; körs av bygget, ingår inte i spelet | – | Register, testsökning, matris, tabeller, kontroll |
| `archtest` | nej | Arkitekturregler; bara tester | format, sim, testkit | Nio regler, var och en med planterade fel som måste rapporteras med namn |
| `client-gdx` | ja | Tunna adaptrar mot libGDX | – (senare client-core, editor-core) | Ritkedjan: `RenderPipeline`, `WorldStage`, `DistortionStage`, `GlowStage`, provscen. Bland testerna: ritprovet och bildjämförelsen |
| `desktop` | ja | Programmets start | client-gdx | Fönster med provscenen |

## Moduler som kommer

| Modul | Våg | Ansvar | Beror på |
|---|---|---|---|
| `session` | W1 | Matchslinga, indatakällor, repris, telemetri | sim, ai |
| `client-core` | W1 | Kamera, partiklar, ritlista, ljudstyrning, tangentmappning, menyer och HUD som tillstånd | session |
| `ai` | W3 | Botar: läser `WorldView`, lämnar `PlayerInput` | sim |
| `editor-core` | W5 | Dokument, kommandon med ångra, verktyg | format, sim |
| `net`, `server` | W10 | Protokoll, transport, fristående värd | session |

## Beroenden

```
format ← sim ← ai ← session ← client-core ← client-gdx ← desktop
   ↑      ↑                                    ↑
   └── editor-core ────────────────────────────┘
session ← net ← server
testkit, kravtool, archtest: bara i tester och bygge
```

En pil pekar på det som används. Inget pekar tillbaka.
