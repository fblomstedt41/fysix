# W1 Flyglabb A: omfång

Mål: svara på frågan om det är roligt att flyga i ett gravitationsfält. Vågen slutar med att beställaren provflyger och beslutar: fortsätt eller tänk om.

## Det som byggdes

| Del | Modul | Commit |
|---|---|---|
| Banformat version 1, avstämningsvärden och skeppsform som JSON, med fel som anger fil och fält | `format` | 170963b |
| Simuleringen: fast tidssteg, gravitation, kroppar i banor, svepta krockar, skeppets styrning, fria föremål, händelser, tillståndssumma | `sim` | 170963b |
| Matchslinga i fast takt, indatakällor, inspelning och uppspelning med kontrollsummor | `session` | 9b68348 |
| Kamera, ritlista, motorstoft, stjärnbakgrund, reglage, reglagepanel, mätvärden | `client-core` | 9b68348 |
| Ritning av ritlistan genom ritkedjan; text; flyglabbet som program | `client-gdx`, `desktop` | 9b68348, 6c6759f |
| Fysiklabbet: nio scener med mätvärden och rapport, `./gradlew labb` | `lab` | cbd85ac |
| Banan "Flyglabbet": en landbar planet, en slungkropp, en måne i bana, en sten i bana, väggar | `assets` | 170963b |

Besluten står i `docs/adr/0010`, `0011` och `0012`.

## Kraven i vågen

55 krav, alla med prioritet Ska. Aktuell status och tester står i `docs/krav/matris.md`, avsnitt W1.

**Klara (33):** visade av tester, se matrisen.

**Väntar på beställarens provflygning (4).** Det här kan bara en människa avgöra:

| Krav | Fråga till beställaren |
|---|---|
| FX_R01.01 | Styr man ett skepp med rotation och dragkraft, och känns trögheten? |
| FX_R01.02 | Är gravitationen det som mest påverkar hur man flyger, och går den att utnyttja? |
| FX_R01.06 | Känns det som ett spel och inte som en simulator? |
| FX_R16.07 | Fungerar fönster och helskärm (F11) utan att skärmen byter upplösning? |

**Större än vågen (18).** Kravet som helhet rymmer mer än W1 bygger. Den del som hör till W1 är byggd och testad; resten kommer i den våg som anges. Statusen är `pågår`, och förslaget är att beställaren godkänner att resten följer med till den vågen (se grindrapporten).

| Krav | Byggt och visat i W1 | Återstår | Kommer |
|---|---|---|---|
| FX_R01.07 | Värdena i W1 ligger i `tuning.json` och ändras medan spelet körs, genom panelen | Kravet gäller varje värde som påverkar känslan, även kommande; några tal i koden återstår att flytta (inbromsningen i "peka dit", spridningen i motorstoftets fart och livslängd, stjärnlagrens djup) | löpande; slutkontroll W9 |
| FX_R04.03 | Samma indata ger samma förlopp; inga klockor eller ofröad slump (regler med planterade fel); tillståndssumma mot referensvärde | Jämförelse mellan macOS, Windows och Linux; kräver bygge på fler system | när en fjärr med automatiskt bygge finns |
| FX_R04.07 | Dragningen överstiger aldrig ytgravitationen | Källor utan fast yta, med kärnradie | W4 |
| FX_R04.11 | Krock och studs mot kroppar, även kroppar i rörelse | Landning | W2 |
| FX_R04.17 | Cirklar mot väggpolygoner och mot kroppar | Kapsel och konvex polygon som rörliga former | när ett föremål behöver dem; senast W8 |
| FX_R04.19 | Utflyttning, studs och friktion; inget kvar i en vägg | Material per vägg | W5 |
| FX_R05.06 | Motorstoft föds med skeppets fart plus utblåsets och faller i gravitationen | Påverkan av tryckvågor och andra motorstrålar | W4 |
| FX_R07.03.01 | Planet och måne med radie, ytgravitation, avtagande, räckvidd, bana | Slungbonus, atmosfär | W2, W5 |
| FX_R07.03.05 | Vägg som fast polygon | Material, skada, förstörbar | W5 |
| FX_R07.03.16 | Startpunkt med riktning | Lag | W3 |
| FX_R07.10 | Trasig eller saknad banfil ger en skärm med filens namn och felet; ingen reservbana | Tillbaka till menyn | W3 |
| FX_R11.14 | Läsbar JSON med versionsnummer; okänt fält ger fel med fältets namn; versionsbyte prövat med en påhittad version | En verklig äldre version som förs över | W5 |
| FX_R14.19 | Linjegrafik mot mörk bakgrund, åtta grundfärger | Spelare och lag skilda med färg och form | W3 |
| FX_R18.07 | Skepp och avstämningsvärden i JSON i en datakatalog | Vapen, material, effekter, regeluppsättningar; omläsning när filen ändras | W3–W5 |
| FX_R18.08 | Testerna 1, 2 och 4–9 i specifikationens lista | Test 3 (sköld) och 10 (zoom) | W3, W2 |
| FX_R18.19 | Händelseström; i dag krockar | Övriga händelseslag | med det som utlöser dem |
| FX_R18.20 | Ändrade avstämningsvärden går in som inspelade kommandon | Sandlådans och editorns kommandon | W2, W5 |
| FX_R19.06 | Fel i slingan loggas en gång och visas; upprepas inte | Tillbaka till menyn | W3 |

## Utöver kraven

- Skärmskala: samma del av världen på alla skärmar (`docs/adr/0011`).
- Arkitekturtesterna läser också libGDX-modulerna.
- Två tekniska prov ur planen, som scener i fysiklabbet: det mjuka fartaket (FX_R04.15) och stegtid med 200 kroppar.

## Inte gjort

- Tillståndssumman är inte jämförd mellan operativsystem. Allt är kört på macOS med Apple M1.
- Programmet är startat av byggaren och gick i 14 sekunder utan fel (loggraden med mätvärden skrevs), men byggaren kan inte se fönstret, höra eller känna styrningen.
- Ingen referensbild finns än för flyglabbets bilder; de kontrolleras med påståenden om innehållet och väntar på `bildgranskare`.
