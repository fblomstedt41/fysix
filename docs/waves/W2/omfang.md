# W2 Flyglabb B och Sandlåda: omfång

Mål: kameran, hjälpmedlen och reglerna som gör gravitationen användbar.

## Det som byggdes

| Del | Modul | Commit | Beslut |
|---|---|---|---|
| Kameran håller skeppet i mitten och stannar vid banans kant (beställarens besked efter W1) | `client-core` | f778cec | `docs/adr/0015` |
| Landning; mjukt fartak; banprognos; klämda föremål flyttas längs väggen | `sim` | 893cb6d | `0016` |
| Automatisk zoom; riktningsring runt ett litet skepp; flyghjälp med banprognos och pilar; bromstangent | `client-core`, `desktop` | d8da3c4 | `0017` |
| Sandlåda: ställa ut föremål och utlösa explosioner, som inspelade kommandon | `sim`, `session`, `client-core` | f618bd0 | `0018` |
| Slungbonus; banformat version 2 med versionsbyte från version 1 | `format`, `sim` | 89b783d | `0019` |

## Kraven i vågen

18 krav. Aktuell status och tester står i `docs/krav/matris.md`, avsnitt W2.

**Klara (13):** FX_R02.15, FX_R04.14, FX_R04.21, FX_R04.26, FX_R04.27, FX_R08.03, FX_R08.05, FX_R08.06, FX_R08.08, FX_R08.09, FX_R08.10, FX_R09.13, FX_R16.02. Därtill har två krav från W1 blivit klara i den här vågen: FX_R08.18 (skeppet i mitten) och FX_R11.14 (en verklig äldre banversion förs över).

**Preciserat av byggaren, väntar på beställarens besked (1).**

| Krav | Kravet säger | Byggt | Varför |
|---|---|---|---|
| FX_R04.15 | Fart över takfarten plus den lokala flykthastigheten bromsas med tidskonstanten 3 s; taket får inte minska farten under en passage | Motorn höjer inte farten över takfart plus lokal flykthastighet. Fart över takfarten faller tillbaka bara i fri rymd, där ingen kropp drar. Inne i en kropps räckvidd tas ingenting | Med kravets ordalydelse bromsades hälften av passagerna förbi månen i 450 e/s mitt i passagen (fysiklabbet i W1), vilket samma krav förbjuder. Beställaren har svarat B (farten faller sakta tillbaka; slungvinst och gas nära en planet får behållas en stund). Förvalet för följdfrågan är att motorn inte tar skeppet över taket i fri rymd |

**Större än vågen (4).** Den del som hör till W2 är byggd; resten kommer i den våg som anges.

| Krav | Byggt i W2 | Visat av | Återstår | Kommer |
|---|---|---|---|---|
| FX_R02.11 | Landning på väggar och kroppar när farten mot ytan är under gränsen och lutningen högst 20°; hårdare nedslag studsar | `LandingTest` | Plattor (W5); skada vid hård landning (W3) | W3, W5 |
| FX_R04.28 | Ett klämt föremål flyttas längs väggen dit det får plats; finns ingen plats rapporteras det som krossat och trycks aldrig in i väggen | `ContactTest` | Skada, och att föremålet förstörs | W3, W4 |
| FX_R08.02 | Zoomen rymmer skeppet, sträckan framåt i färdriktningen och stora kroppar nära, med marginal | `AutoZoomTest`, `LabSessionTest` | Stora fiendeskepp, låst mål, uppdragets punkter | W3, W7, W8 |
| FX_R16.03 | Banprognosen ritas som en linje framför skeppet och kan slås av | `LabSessionTest` | Att regeluppsättningen avgör om den är tillåten | W3 |

## Det som bara en människa kan avgöra

Planens mänskliga kontroll för W2: *Känns kameran bra nära planeten och i trånga gångar? Känns en slunga som en vinst?* Beställaren har bett byggaren bygga vidare utan att vänta; frågorna står i grindrapporten som obekräftade.

## Inte gjort

- Ingen har sett den automatiska zoomen, flyghjälpen eller sandlådan i rörelse. Programmet är inte startat av byggaren efter W1.
- Allt är kört på macOS med Apple M1.
- Fria föremål krockar fortfarande inte med varandra eller med skeppet (W3).
- Banprognosen räknar inte med väggar (behövs först för botarna i W6) och inte med slungbonusen.
