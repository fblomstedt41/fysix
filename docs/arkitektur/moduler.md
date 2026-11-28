# Moduler

Vad varje modul ansvarar för, vad den får bero på, och vad som finns i den just nu. Beslutet bakom uppdelningen står i `docs/adr/0002-moduler-och-granser.md`.

## Regler

- En modul utan libGDX har det inte på klassvägen (`fysix.pure-module` i `build-logic/`).
- Varje modul visar sitt `api`-paket utåt. `internal` är privat; `archtest` kontrollerar det.
- `sim` och `format` får inte läsa klockan eller använda `Math`, `Random`, `HashMap` eller `HashSet`.
- En modul skapas i den våg som först behöver den.

## Moduler som finns (W0)

| Modul | libGDX | Ansvar | Beror på | Innehåll i dag |
|---|---|---|---|---|
| `format` | nej | Dataformat: banor, regler, skepp, vapen; läsning, versionsbyte, kontroll | – | `FormatVersion` |
| `sim` | nej | Simuleringen: fysik, regler, händelser | format | Gränssnitten i `sim.api` (utkast); ingen implementation |
| `testkit` | nej | Hjälp för tester i alla moduler | – | `@Krav`, `Props` (egenskapstester), `ImageDiff` (bildjämförelse) |
| `kravtool` | nej | Kravspårning; körs av bygget, ingår inte i spelet | – | Register, testsökning, matris, tabeller, kontroll |
| `archtest` | nej | Arkitekturregler; bara tester | format, sim, testkit | Fem regler, var och en med ett planterat fel |
| `client-gdx` | ja | Tunna adaptrar mot libGDX | – (senare client-core, editor-core) | Ritkedjan: `RenderPipeline`, `WorldStage`, `DistortionStage`, `GlowStage`, provscen |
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
