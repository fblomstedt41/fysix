# W1 Flyglabb A: omfång

Mål: svara på frågan om det är roligt att flyga i ett gravitationsfält. Vågen slutar med att beställaren provflyger och beslutar: fortsätt eller tänk om.

## Det som byggdes

| Del | Modul | Commit |
|---|---|---|
| Banformat version 1, avstämningsvärden och skeppsform som JSON, med fel som anger fil och fält | `format` | 170963b |
| Simuleringen: fast tidssteg, gravitation, kroppar i banor, svepta krockar, skeppets styrning, fria föremål, händelser, tillståndssumma | `sim` | 170963b |
| Matchslinga i fast takt, indatakällor, inspelning och uppspelning med kontrollsummor | `session` | 9b68348 |
| Kamera, ritlista, motorstoft, stjärnbakgrund, reglage, reglagepanel, mätvärden; efter granskningen hela flyglabbets logik (`LabSession`) | `client-core` | 9b68348, rättningen efter granskningen |
| Ritning av ritlistan genom ritkedjan; text; flyglabbet som program | `client-gdx`, `desktop` | 9b68348, 6c6759f |
| Fysiklabbet: nio scener med mätvärden och rapport, `./gradlew labb` | `lab` | cbd85ac |
| Banan "Flyglabbet": en landbar planet, en slungkropp, en måne i bana, en sten i bana, väggar | `assets` | 170963b |

Besluten står i `docs/adr/0010`, `0011`, `0012` och, efter granskningarna, `0013` och `0014`.

## Kraven i vågen

55 krav, alla med prioritet Ska. Aktuell status och tester står i `docs/krav/matris.md`, avsnitt W1.

**Klara (31).** Var och en har tester som åberopar kravet; `kravrevisor` har gått igenom dem (`krav.md`), och det revisorn fann ofullständigt är kompletterat eller flyttat till listorna nedan.

**Väntar på beställarens provflygning (4).** Det här kan bara en människa avgöra:

| Krav | Fråga till beställaren |
|---|---|
| FX_R01.01 | Styr man ett skepp med rotation och dragkraft, och känns trögheten? |
| FX_R01.02 | Är gravitationen det som mest påverkar hur man flyger, och går den att utnyttja? |
| FX_R01.06 | Känns det som ett spel och inte som en simulator? |
| FX_R16.07 | Fungerar fönster och helskärm utan att skärmen byter upplösning? |

**Preciserade av byggaren, väntar på beställarens besked (2 som står som påbörjade, och två preciseringar till).** Det som är byggt avviker från kravets ordalydelse på en punkt, och testerna visar det byggda.

| Krav | Kravet säger | Byggt | Varför |
|---|---|---|---|
| FX_R08.01 | Kameran förskjuts i färdriktningen i proportion till farten | I proportion upp till ett tak (halva avståndet från bildens mitt till överkanten), därefter konstant | Med fast zoom lämnade skeppet annars bilden vid 360 e/s. Automatisk zoom kommer i W2 |
| FX_R19.03 | Tiden från tangenttryck till verkan i simuleringen är högst ett steg | Tangenterna läses en gång per bildruta och verkar i den bildrutans första steg | Vid 60 bilder per sekund går två steg per bildruta; ett tryck kan alltså vänta upp till en bildruta på att bli läst |

Till samma besked hör två preciseringar till:

- **FX_R04.18** (inget föremål passerar genom en vägg eller en fast kropp) står som klart, med ett undantag: ett föremål som ligger an mot en vägg när en kropp i rörelse kommer emot det blir överkört: det ligger inne i kroppen tills den passerat (ungefär en och en halv sekund för månen), också när det hade fri väg längs väggen. Det trycks aldrig in i eller genom väggen. Vad klämning ska betyda för föremålet avgörs av FX_R04.28 i W2. I den medföljande banan kan det inte inträffa (månens väg går som närmast 718 e från en vägg).
- Enheterna i kapitel 3: "1 e är en bildpunkt vid zoom 1,0" gäller på en skärm som är 720 bildpunkter hög; på andra skärmar ritas allt större eller mindre i samma mån (`docs/adr/0011`).

**Större än vågen (18).** Kravet som helhet rymmer mer än W1 bygger. Den del som hör till W1 är byggd; resten kommer i den våg som anges. Statusen är `pågår`, och förslaget är att beställaren godkänner att resten följer med till den vågen.

| Krav | Byggt i W1 | Visat av | Återstår | Kommer |
|---|---|---|---|---|
| FX_R01.07 | Värdena i W1 ligger i `tuning.json` och ändras medan spelet körs, genom panelen | `LabSessionTest`: varje rad ändras åt båda håll under flygning | Kravet gäller varje värde som påverkar känslan, även kommande; några tal i koden återstår att flytta (inbromsningen i "peka dit", spridningen i motorstoftets fart och livslängd, stjärnlagrens djup, zoomtangenternas fart) | löpande; slutkontroll W9 |
| FX_R04.03 | Samma indata ger samma förlopp; inga klockor eller ofröad slump; tillståndssumman täcker hela tillståndet | `DeterminismTest`, `ArchitectureTest`, labbets scen | Jämförelse mellan macOS, Windows och Linux | när bygget körs på fler system |
| FX_R04.07 | Dragningen överstiger aldrig ytgravitationen | `GravityTest`, labbet | Källor utan fast yta, med kärnradie | W4 |
| FX_R04.11 | Krock och studs mot kroppar, även kroppar i rörelse; ett föremål kan ligga still på en kropp | `CollisionTest`, `ContactTest` | Landning som tillstånd | W2 |
| FX_R04.17 | Cirklar mot väggpolygoner och mot kroppar | `CollisionTest` | Kapsel och konvex polygon som rörliga former | när ett föremål behöver dem; senast W8 |
| FX_R04.19 | Utflyttning, studs och friktion; inget kvar i en vägg | `CollisionTest`, `ContactTest` | Material per vägg | W5 |
| FX_R05.06 | Motorstoft föds med skeppets fart plus utblåsets och faller i gravitationen | `ParticlesTest` | Påverkan av tryckvågor och andra motorstrålar | W4 |
| FX_R07.03.01 | Planet och måne med radie, ytgravitation, avtagande, räckvidd, bana | `RailsTest`, `GravityTest` | Slungbonus (W2), atmosfär (W8) | W2, W8 |
| FX_R07.03.05 | Vägg som fast polygon | `CollisionTest` | Material, skada, förstörbar | W5 |
| FX_R07.03.16 | Startpunkt med riktning, där skeppet börjar | `LevelRulesTest`, `LabSessionTest` | Lag; att skepp återuppstår där | W3 |
| FX_R07.10 | Saknad eller trasig fil stoppar labbet med filens namn och felet; inget ritas i banans ställe | `LabSessionTest`, bildtestet av felskärmen | Tillbaka till menyn | W3 |
| FX_R11.14 | Läsbar JSON med versionsnummer; okänt fält ger fel med fältets namn; versionsbyte prövat med en påhittad version | `FormatsTest`, `JsonCodecMigrationTest` | En verklig äldre version som förs över | W5 |
| FX_R14.19 | Linjegrafik mot mörk bakgrund, åtta grundfärger | `CameraAndSceneTest`, bildtesterna | Spelare och lag skilda med färg och form | W3 |
| FX_R18.07 | Skepp och avstämningsvärden i JSON i en datakatalog | `FormatsTest`, `LabSessionTest` | Vapen, material, effekter, regeluppsättningar; omläsning när filen ändras | W3–W5 |
| FX_R18.08 | Testerna 1, 2, 4, 5, 7, 8 och 9 i specifikationens lista; test 6 för väggkanter över rutgränser | Testerna i `sim`, labbet | Test 3 (sköld), test 6 för två rörliga föremål, test 10 (zoom) | W3, W3, W2 |
| FX_R18.19 | Händelseström som lämnas när steget är klart; i dag krockar | `SimApiContractTest`, `ContactTest` | Övriga händelseslag; föremålens identitet | med det som utlöser dem; W4 |
| FX_R18.20 | Ändrade avstämningsvärden går in som inspelade kommandon, också i programmet | `LabSessionTest`: flygningen spelas upp till samma slut | Sandlådans och editorns kommandon | W2, W5 |
| FX_R19.06 | Ett fel i slingan loggas en gång, visas och försöks inte igen varje bildruta | `LabSessionTest` | Tillbaka till menyn | W3 |

## Utöver kraven

- Skärmskala: samma del av världen på alla skärmar (`docs/adr/0011`).
- Arkitekturtesterna läser också libGDX-modulerna.
- Två tekniska prov ur planen, som scener i fysiklabbet: det mjuka fartaket (FX_R04.15) och stegtid med 200 kroppar.

## Inte gjort

- Tillståndssumman är inte jämförd mellan operativsystem. Allt är kört på macOS med Apple M1.
- Programmet är startat av byggaren och gick i 13 sekunder utan fel (loggraden med mätvärden skrevs), men byggaren kan inte se fönstret, höra eller känna styrningen.
- Ingen har prövat tangenterna i fönstret. Att F11 tas av systemet på beställarens dator är antaget efter en läsning av systemets inställningar; därför finns F som andra tangent.
- Fria föremål krockar inte med varandra eller med skeppet. Det hör till W3 (FX_R04.20).
