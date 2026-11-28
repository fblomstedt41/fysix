# Kravrevision W0

Granskad commit: `baaa757`, 2026-11-28. Granskare: agenten `kravrevisor`.

**Omdöme: grinden får inte passeras i nuvarande läge.** 2 Hinder, 9 Brister, 6 Noteringar.

## Vad jag gjorde

Kört av mig:

- `./gradlew quick`: grön. `kravCheck: 407 requirements, 7 done, 10 cited by tests`.
- De snabba testerna omkörda (`--rerun`), alla gröna: `ArchitectureTest` 7, `KravToolTest` 10, `SimApiContractTest` 4, `FormatVersionTest` 2, `FrameContextTest` 3, `ImageDiffTest` 6, `PropsTest` 3.
- `tools/hooks/test-hooks.sh`: 16 av 16 rader `ok`, slutstatus 0.
- `tools/hooks/pre-commit` på rent arbetsträd: slutstatus 0. Med den här rapporten som ospårad fil: avslag, slutstatus 1 (N5).
- `./gradlew run -m` (torrkörning, inget startas) och `./gradlew :kravtool:run` (skriver bara en hjälptext).
- `kravtool` direkt mot tre små provkataloger i arbetsmappen utanför repot, för att se slutstatus.
- `tools/hooks/claude-block-no-verify.sh` och `tools/hooks/commit-msg` med egna indata.

Läst: `krav.yaml` (W0-kraven och de åberopade kraven), `matris.md`, kapitel 18 i kravspecifikationen, alla tester och all källkod i repot, byggfilerna, krokarna, `README.md`, `omfang.md`, `grindrapport.md`, W0-avsnitten i genomförandeplanen, `moduler.md`, beslutsnoteringarna 0002, 0005 och 0006. Tittat på: de två referensbilderna.

**Inte kört:** `./gradlew check`, `renderProbe`, `renderTest` och `./gradlew run` (enligt uppdraget). Jag har alltså inte sett `RenderChainTest` gå igenom och inte sett fönstret. Ett försök att pröva bildtestens påståenden mot de sparade provbilderna utan fönster stoppades av behörighetssystemet och gjordes inte.

Punkt 4 i rolldefinitionen (ändrade krav): `krav.yaml` har bara en version i historiken (`936b5ac`), så inget krav har ändrats under ett test.

## Granskade krav

| Krav | Åberopat bevis | Omdöme | Fynd |
|---|---|---|---|
| FX_R18.01 | `manuell:` grindrapporten | **inte visat** | H1, H2, B9 |
| FX_R18.03 | `ArchitectureTest` (tre tester) | **delvis visat** | B1 |
| FX_R18.06 | `RenderChainTest` | **delvis visat**; grön körning inte sedd | B2, B3 |
| FX_R18.12 | `manuell:` grindrapporten | **inte visat** | H1, B6 |
| FX_R18.13 | `manuell:` grindrapporten | **inte visat** | H1, B5 |
| FX_R18.21 | `KravToolTest` | **delvis visat** | B4 |
| FX_R18.22 | `manuell:` grindrapporten | **inte visat** | H1, B5 |

Inget av de sju klara kraven är fullt visat i dag.

## Hinder

### H1. Fyra klara krav vilar på en mänsklig kontroll som inte är gjord

- **Vad:** FX_R18.01, 18.12, 18.13 och 18.22 har `status: klar` och `manuell: docs/waves/W0/grindrapport.md`. Filen innehåller två rader: "Vågen pågår. Rapporten skrivs när grindsviten och granskningen är körda." Det finns ingen kontroll, inget datum och ingen människa.
- **Var:** `docs/krav/krav.yaml` rad 2243–2244, 2310–2311, 2317–2318, 2372–2373; `docs/waves/W0/grindrapport.md` rad 3.
- **Varför:** Det är precis det som regel 1 i `CLAUDE.md` förbjuder, och bygget släpper igenom det (se B4). Matrisen visar fyra krav som klara med "mänsklig kontroll" som inte finns.
- **Åtgärd:** Antingen sätts de fyra till `pågår` tills kontrollen är gjord, eller så fylls grindrapporten enligt avsnittet "Vad grindrapporten måste innehålla" nedan innan grinden prövas igen.

### H2. `./gradlew run` väljer också `:kravtool:run`, som fallerar

- **Vad:** README:s kommando för att starta programmet kör två uppgifter. `kravtool` använder insticket `application` och får därmed en egen `run`. Utan argument skriver den hjälptexten och avslutar med status 2.
- **Var:** `kravtool/build.gradle.kts` rad 5 och 13; `README.md` rad 15 och 22.
- **Kontrollerat:** `./gradlew run -m` listar `:desktop:run` och `:kravtool:run`. `./gradlew :kravtool:run` ger `usage: kravtool (check|generate) <repository root>`, `finished with non-zero exit value 2`, `BUILD FAILED`.
- **Antaget, inte prövat:** att hela `./gradlew run` därför slutar med `BUILD FAILED`. Om fönstret hinner öppnas först har jag inte sett.
- **Varför:** FX_R18.01 kräver att ett kommando bygger och kör spelet och att dokumentationen om bygget stämmer. Vågens mänskliga kontroll är just detta kommando.
- **Åtgärd:** Ta bort `application` ur `kravtool` (rotbygget kör verktyget med `JavaExec` och behöver det inte), eller dokumentera `./gradlew :desktop:run`. Visa sedan slutstatus i grindrapporten.

## Brister

### B1. FX_R18.03 är delvis visat

Kravet har två led: modulerna enligt tabellen i kapitel 18, och att rena moduler inte beror på libGDX eller annan grafik- eller ljudkod, hindrat av bygget.

1. **Regeln gäller bara `sim` och `format`.** `ArchitectureTest.java` rad 44 går igenom två rötter. Tabellen har också `testkit`, `kravtool` och `archtest` som moduler utan libGDX, och fler kommer i W1.
2. **`testkit` använder grafikkod.** `testkit/src/main/java/net/force2dev/fysix2/testkit/ImageDiff.java` rad 3 importerar `java.awt.image.BufferedImage`. Samma regel som planteringen visar (`java.awt..`) skulle fälla modulen om den tillämpades. Undantaget kan vara rimligt, men det står ingenstans.
3. **Stoppet i bygget har inget planterat fel.** `build-logic/src/main/kotlin/fysix.pure-module.gradle.kts` rad 8–15 kastar ett fel när libGDX eller LWJGL begärs. Inget test och ingen körning visar att det biter. Planteringen i `archtest` visar bara `java.awt`.
4. **Inget test binder beroendena till tabellen.** Att `format` inte beror på `sim` följer i dag av byggfilerna (läst: stämmer), men inget fallerar om någon lägger till beroendet.
5. **Testet kan gå igenom tomt.** Alla regler körs med `allowEmptyShould(true)` (rad 35–37, 45–46), och inget påstår att `production` innehåller klasser. Tappar `archtest` sitt beroende till `sim` går testet igenom utan att granska något.

Åtgärd: låt regeln om grafik- och ljudkod omfatta alla rena moduler, med `testkit.ImageDiff` som uttalat undantag; lägg till ett påstående att importen inte är tom; visa klassvägsstoppet en gång i grindrapporten (ett tillfälligt beroende till `libs.gdx` i `sim`, felmeddelandet inklistrat).

### B2. FX_R18.06 är delvis visat: två av fem steg saknar bevis

Kravet räknar upp värld till minnesbild, förvrängning, glöd, skärm och sist gränssnitt, och säger att kedjan ska finnas även om stegen är tomma.

1. **Gränssnittssteget finns inte.** Det finns ingen klass och inget tomt steg. Det enda är en kommentar: "Draw the interface after this call" (`RenderPipeline.java` rad 76–77). `package-info.java` rad 3–4 påstår att gränssnittet ritas sist och aldrig förvrängs; inget visar det.
2. **Skärmsteget testas inte.** `RenderProbe` läser tillbaka minnesbilden med `readPixels()` (`RenderProbe.java` rad 111). `RenderPipeline.present` (rad 82–90) anropas bara av `PipelineDemo`, som väntar på mänsklig kontroll.
3. **Ordningen sätts ihop i testkoden.** Kedjan byggs på tre ställen i `RenderProbe.java` (rad 99–104, 139) och en gång till i `desktop/.../PipelineDemo.java` rad 42. `RenderPipeline` tar vilken lista som helst. Testet visar provets kedja, inte programmets: byter `PipelineDemo` ordning eller tappar ett steg går testet ändå igenom.
4. **`aShockwaveAndGlowVisiblyChangeTheImage`** (rad 95–101) skiljer inte förvrängning från glöd; det går igenom om bara det ena fungerar. Bara referensbilden `chain.png` håller isär dem.

Det som är visat enligt läsning: värld, förvrängning och glöd ger en bild som jämförs med referens; förvrängning utan vågor ändrar inte bilden.

Åtgärd: lägg kedjans ordning på ett ställe i `client-gdx` som både provet och programmet använder, med ett (tomt) gränssnittssteg sist, och låt provet gå genom samma väg till skärm. Annars: sätt kravet till `pågår`.

### B3. Den senaste sparade körningen av `RenderChainTest` är röd

- **Vad:** `client-gdx/build/test-results/renderTest/TEST-…RenderChainTest.xml` från 02:30:35 visar 6 tester, 1 fel: `worldImageIsUprightAndNotEmpty`, "the ship should extend further to the right: 320/320". `RenderChainTest.java` ändrades 02:30:51, efter den körningen. Ingen senare körning finns sparad (kontrollerat igen 02:49). `RenderProbe.java` ändrades 02:32:17, efter de senaste provbilderna (02:31:22).
- **Varför:** Kravet sattes till klart och referensbilderna committades 02:40 utan att det i byggkatalogen finns någon grön körning av det enda test som åberopar kravet. Testet ingår inte i `quick`, så varken kroken eller min körning säger något om det. Jag har inte sett det grönt.
- **Reservation:** Testet kan ha rättats och vara grönt; jag fick inte köra det. Provbilderna i `client-gdx/build/render` är i dag bit för bit lika med referensbilderna (kontrollerat med `cmp`).
- **Åtgärd:** Grindrapporten ska visa `./gradlew check` från ren klon vid grindens commit, med `renderTest` 6 av 6 och 0 överhoppade. Överhoppade ska anges: saknas referensbild hoppas två tester över utan fel (`RenderChainTest.java` rad 59–65).

### B4. FX_R18.21 är delvis visat: "noterad mänsklig kontroll" betyder bara att en fil finns

1. **Kontrollen ser bara att filen finns.** `KravTool.java` rad 93–101. Jag körde verktyget mot en provkatalog med ett klart krav och en **tom** fil som `manuell`: `kravCheck: 1 requirements, 1 done`, slutstatus 0. Repot visar samma sak i full skala (H1). `KravToolTest.aDoneRequirementWithARecordedHumanCheckPasses` (rad 91–98) låser beteendet. Kravets led "fallera när ett krav är märkt klart utan … noterad mänsklig kontroll" håller alltså inte.
2. **Åberopanden i annan form ses inte.** Jag körde verktyget mot en testfil med `@Krav(value = "FX_R99.99")` och med `@Test @Krav("FX_R98.98")` på samma rad: slutstatus 0, "0 cited by tests". Ledet "när ett test åberopar ett krav som inte finns" gäller bara formen i `TestScanner.java` rad 37–38. Formateraren gör den andra formen osannolik; den första kompilerar och formateras utan anmärkning.
3. **Ett test som inte körs räknas.** Verktyget läser källkod. Ett test utanför `quick` (FX_R18.06) eller ett avstängt test ger samma kryss i matrisen som ett som gått igenom.
4. **Vägen från fel till fallerat bygge har inget test.** `KravTool.main` med `System.exit(1)` (rad 43–46) testas inte. Jag har kontrollerat den själv: verktyget mot en kopia av `krav.yaml` utan testkällor gav 8 problem och slutstatus 1, och `quick` beror på `kravCheck` (`build.gradle.kts` rad 33).

Visat: matrisen med tester per krav; klart krav utan test och utan `manuell`; `manuell` till fil som saknas; okänt och struket krav i normalformen; inaktuell matris och inaktuella tabeller; kapitel utan tabell; dubbla och felaktiga poster.

Åtgärd: kräv att filen under `manuell` innehåller en rad med kravets ID, datum och namn, och plantera ett test med en platshållare. Fäll rader som börjar med `@Krav` men inte kan tolkas.

### B5. `test-hooks.sh` visar meddelandekroken, inte att en otestad commit stoppas

- **Vad:** Skriptet prövar `commit-msg` (9 fall) och spärren mot `--no-verify` (7 fall). `pre-commit` och `pre-push` prövas inte alls. Huvudledet i FX_R18.22, att varje commit har klarat format, snabba tester, arkitekturregler och kravkontroll, och ledet i FX_R18.13 att bygge och tester körs vid varje commit, har därmed inget bevis utöver att kroken finns och att `core.hooksPath` är `tools/hooks` i den här klonen (kontrollerat).
- **Spärren har hål.** Egen körning av `claude-block-no-verify.sh`, slutstatus 0 (släpps igenom) för: `git commit -m x -n`, `git commit -nm x`, `git commit -anm x`, `git commit --no-verif -m x`, `git config core.hookspath /dev/null`. Git godtar förkortade långa flaggor och skiftlägesokänsliga nycklar (antaget; inte prövat med en riktig commit). `CLAUDE.md` rad 8 säger att `--no-verify` är spärrat.
- **Meddelandekroken har en bakdörr.** Ett meddelande som börjar med `Merge ` godkänns utan typ och utan `Krav:`-rad (`commit-msg` rad 15–17; prövat med "Merge everything, no type, no Krav line": status 0).
- **Var:** `tools/hooks/test-hooks.sh` rad 21–42; `tools/hooks/claude-block-no-verify.sh` rad 5 och 10–11.
- **Åtgärd:** Lägg till fall i `test-hooks.sh` som kör `pre-commit` i en tillfällig klon med ostadgad ändring, ospårad fil och ett planterat fel av vart slag. Täta spärren för `-n` sist på raden, sammanslagna kortflaggor, förkortat `--no-verify` och annat skiftläge. Skriv i `CLAUDE.md` att spärren är ett hinder mot misstag, inte ett lås.

### B6. README "Det här fungerar" påstår mer än som är visat

| Rad | Påstående | Anmärkning |
|---|---|---|
| 13 | Bygget, kontrollerna vid varje commit och kravspårningen; bevis `./gradlew check`; `test-hooks.sh` | Kravspårningen: visad i `quick`. "Kontrollerna vid varje commit": `test-hooks.sh` prövar inte `pre-commit` (B5). `check`: jag har inte sett den grön, och senaste sparade bildtest är rött (B3). |
| 14 | Ritkedjan värld → förvrängning → glöd **→ skärm**; bevis bildtesterna | Bildtesterna når inte skärmsteget (B2 punkt 2). "→ skärm" saknar bevis tills en människa sett fönstret. |
| 15 | Ett fönster med provscenen och en tryckvåg; "väntar på mänsklig kontroll" | Ärligt märkt, men raden står under en rubrik vars egen regel (rad 9) är att bara visat står där. Kommandot fallerar dessutom troligen (H2). |
| 19 | "Kräver bara en Java-installation (17 eller senare) … rätt Java 21 hämtas automatiskt" | Inte kontrollerat av mig och inte visat någonstans; kräver en dator utan Java 21. |

Rad 5, "våg W0 (grunden) är byggd; inget av själva spelet finns än", stämmer med det jag sett. Kommandona på rad 22–27 finns alla som uppgifter eller filer (läst; `quick` och `kravCheck` körda).

Åtgärd: stryk "→ skärm" från rad 14 eller flytta det till rad 15; lägg det som väntar under en egen rubrik ("Väntar på kontroll").

### B7. Genomförandeplanen säger att W0 är klar

- **Var:** `docs/genomforandeplan.md` rad 15 ("W0 är klar när det här skrivs. Läget står i `docs/waves/W0/grindrapport.md`") och rad 197 ("W0 Grund (11 krav) — klar").
- **Varför:** Enligt planens egen rad 54 är en våg klar när grinden är passerad. Grindrapporten är en platshållare, och fyra av elva krav har status `pågår`. Tre av dem har prioritet Ska (FX_R18.02, 18.11, 18.25), och grindens punkt 2 (rad 59) kräver att varje Ska-krav i vågen är klart. Det är samma slags påstående som gamla Fysix dokument gjorde.
- **Åtgärd:** Skriv "pågår" tills grinden är underskriven. Avgör med beställaren hur de tre Ska-kraven ska hanteras; FX_R18.02 kan inte bli klart i W0 utan Windows och Linux.

### B8. Tre tester åberopar krav de inte visar någon del av

Ingen av dem är klar, men matrisen räknar dem under "Med test", och `kravCheck` kommer att godta `klar` på dem utan ett enda nytt test.

| Krav | Test | Vad testet visar | Vad kravet säger |
|---|---|---|---|
| FX_R12.01 (W3) | `SimApiContractTest.playerInputRejectsValuesOutsideTheControlRanges`, `.playerInputReportsHeldButtons` | Att en indatapost avvisar värden utanför området och svarar på vilka knappar som hålls | Att datorstyrda skepp styrs genom samma indata som en spelare och lyder samma fysik. Det finns ingen bot. |
| FX_R11.14 (W1) | `FormatVersionTest` (två tester) | Att `isReadable` är sann för 1 och falsk för 0, −1 och 2 | Banfil i JSON med versionsnummer, äldre versioner förs över, okända fält ger fel med fältets namn. Det finns ingen banfil. "OlderVersions" i testnamnet är tomt: `CURRENT` är 1, så slingan prövar bara 1. |
| FX_R18.20 (W1) | `SimApiContractTest.tickInputCannotChangeAfterItIsCreated` | Att `TickInput` kopierar sina listor | Att sandlådans åtgärder, editorns ingrepp och ändrade värden går in som kommandon och spelas in. Det finns inga kommandon och ingen inspelning. |

Åtgärd: ta bort märkningen tills beteendet finns; hänvisa till kravet i en kommentar om kopplingen ska synas.

### B9. FX_R18.01: ledet om körbart paket är inte visat, och omfånget utelämnar led

- **Paketet.** Kravet säger att ett kommando ska ge ett körbart paket. Inget sådant kommando står i README. `desktop` har insticket `application`, som ger `installDist` och `distZip`, men `desktop/build.gradle.kts` lägger inte med `assets/`, och shaders läses ur arbetskatalogen (`Shaders.java` rad 21–22; `run` sätter den till `assets`, rad 18). Läst, inte kört: ett sådant paket hittar troligen inte sina shaders. Planen lägger "Paket med egen Java" i W9.
- **`omfang.md` kortar kraven.** Rad 11 återger FX_R18.01 som "Java 21, Gradle, ett kommando bygger och kör": paketet och "dokumentationen om bygget ska stämma" saknas. Rad 14 återger FX_R18.06 som "Ritkedjan finns": gränssnittssteget saknas. Rad 13 återger FX_R18.03 utan "annan grafik- eller ljudkod".
- **`omfang.md` och `krav.yaml` anger olika bevis.** Rad 16: FX_R18.12 "Granskas av `kravrevisor`", men `krav.yaml` anger mänsklig kontroll. En agents läsning är inte en mänsklig kontroll. Rad 17 och 20: FX_R18.13 "Krokarna" och FX_R18.22 "`test-hooks.sh`", men `krav.yaml` anger grindrapporten för båda, och skriptet räcker inte (B5).
- **Åtgärd:** Visa paketet i W0, eller låt FX_R18.01 stå som `pågår` med beställarens beslut om var ledet hör hemma. Skriv kraven fullt ut i omfånget, eller hänvisa bara till ID.

I övrigt stämmer `omfang.md` med `krav.yaml`: samma elva krav som matrisens W0, version 0.2, sju agenter (räknade), och FX_R18.02 beskrivs ärligt som visat bara på macOS.

## Noteringar

### N1. Fyra åberopanden av ej klara krav är rimliga som delbevis men räcker inte

- **FX_R04.01** (`simulationRunsAt120StepsPerSecond`): visar konstanten 120 och inget om fast steg, oberoende av bildfrekvens, högst 8 steg per bildruta eller utjämning.
- **FX_R14.04** (`FrameContextTest.acceptsUpToEightShockwaveFronts`): visar att åtta ringar tas emot och nio avvisas. Ingen bild visar åtta vågor som förvränger samtidigt; `chain.png` har en. Tidmätningen körs med åtta men sparar ingen bild.
- **FX_R04.03 och FX_R18.05** (`ArchitectureTest`): reglerna mot klocka, `Math`, ofröad slump och hashordning är en verklig del av kraven, och planteringarna visar att de biter. Innan kraven sätts till klart i W1:
  - Testnamnet `simulationAndFormatAreDeterministic` lovar mer än testet visar. Det visar att några kända källor till skillnader saknas, inte att två körningar blir lika.
  - Reglerna släpper igenom (läst i `ArchitectureRules.java` rad 18–62, inte prövat): `new SplittableRandom()` utan frö, `Set.of` och `Map.of` (ordningen skiljer mellan körningar), `Collectors.toSet` och `toMap`, `java.util.Date`, `Collections.shuffle` utan slumpkälla.
  - Planteringen för slump och hashordning (`Violations.java` rad 24–28) bryter mot båda halvorna i samma metod, så ingen av dem är visad för sig. Klockregelns plantering prövar bara `nanoTime`.
  - `sim` och `format` innehåller i dag bara gränssnitt, poster och en konstantklass. Reglerna har ännu inget att fälla.

### N2. Regeln om `internal` ser bara `sim` och `format`

`ArchitectureTest.java` rad 24–27 importerar två paket, så `client-gdx`, `desktop`, `testkit` och `kravtool` granskas inte, och det finns i dag inget `internal`-paket alls. `docs/adr/0002` rad 25 säger det öppet. Testnamnet `…KeepInternalsPrivate`, planens rad 106 ("förbjuder andra moduler") och `moduler.md` rad 8 säger mer. Regeln ligger utanför kravtexten i FX_R18.03 och påverkar inte omdömet, men måste vidgas när `session` och `client-core` kommer i W1.

### N3. Referensbilderna är committade utan rapport från `bildgranskare`

Commit `baaa757` säger "reviewed by eye". `CLAUDE.md` rad 49 kräver att `bildgranskare` godkänt, och det finns ingen sådan rapport under `docs/waves/W0/` än. Jag har tittat på bilderna: `world.png` visar ett rutnät och en triangel med spetsen åt höger; `chain.png` visar samma scen med rutnätet böjt längs en ring och ljusare linjer. Om de är rätt avgör `bildgranskare`.

### N4. Tre tabeller över modulernas beroenden säger olika

Kravspecifikationen kapitel 18 (rad 811), som FX_R18.03 pekar på: `testkit`, `kravtool`, `archtest` beror på "–". Planen rad 92 och 94: "rena moduler". `moduler.md` rad 20: `archtest` beror på format, sim, testkit, vilket stämmer med `archtest/build.gradle.kts`.

### N5. Det som stämde

- `matris.md` och tabellen i kapitel 18 stämmer med `krav.yaml` (`kravCheck` grön; sju klara, fyra pågår i W0).
- Alla fyra commits har en `Krav:`-rad med ID som finns (läst i `git log`).
- `pre-commit` vägrar ospårade filer: körd med den här rapporten ospårad gav den "there are untracked files … docs/waves/W0/krav.md" och slutstatus 1, utan att starta bygget. Avslag på grund av fallerande bygge har jag inte kunnat pröva utan att ändra filer.
- `KravToolTest` skulle fallera om kontrollerna togs bort: varje test påstår ett bestämt felmeddelande och antal.
- De tre planterade testerna för FX_R18.03 skulle fallera om reglerna slutade bita.
- `quick` tog 1 s med allt aktuellt; gränsen på 90 s är inte prövad från rent läge.

### N6. Inte prövat någonstans

`.github/workflows/ci.yml` säger själv att den inte är körd. Linux och Windows är oprövade, och `omfang.md` säger det. README:s uppgift om Java 17 är oprövad (B6).

## Vad grindrapporten måste innehålla

För att `manuell:` ska hålla för de fyra kraven behöver rapporten datum, commit och namnet på den människa som gjorde kontrollen, och en egen rad per krav. En underskrift för hela vågen räcker inte, och inte heller en agents rapport.

**FX_R18.01**
- `./gradlew check` från ren klon: slutstatus och antal tester per svit, med `renderTest` 6 av 6 och 0 överhoppade.
- `./gradlew run` efter att H2 är rättat: slutstatus, och vad människan såg.
- Vilken Java som bygget använde, och om "Java 17 räcker, 21 hämtas" är prövat eller inte.
- Paketkommandot och att paketet startar utanför repot, eller ett uttalat beslut att ledet inte är visat (då är kravet inte klart).

**FX_R18.12**
- En människa har läst README mot repot: varje kommando i "Bygga och köra" kört, varje rad i "Det här fungerar" med sitt bevis. Bristerna i B6 rättade eller noterade.

**FX_R18.13**
- Utskriften av `git config core.hooksPath`.
- Ett commit-försök med ett fallerande snabbt test, och krokens avslag inklistrat.
- Att krokarna gäller först efter `tools/hooks/install.sh` i varje klon, och att CI inte är körd.

**FX_R18.22**
- Fyra commit-försök som `pre-commit` avslog, ett per led: formatfel, fallerande snabbt test, brott mot en arkitekturregel, inaktuell matris eller klart krav utan test. Avslagen inklistrade.
- Utfallet av `tools/hooks/test-hooks.sh`.
- `git log` som visar `Krav:`-raden i varje commit.
- De kända vägarna förbi (B5), som öppna punkter om de inte tätats.
