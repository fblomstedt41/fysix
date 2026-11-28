# Grindrapport W0 Grund

Datum: 2026-11-28. Granskad: den commit som den här rapporten ingår i. Dator: Apple M1, macOS, 2560 × 1600.

**Läge: den mänskliga kontrollen är gjord och godkänd 2026-11-28.** Kvar före taggen `wave-0`: omgranskning av `kravrevisor` och `arkitekturvakt` efter de sista rättningarna (öppen punkt 12).

Allt nedan är kört av den AI-agent som byggde vågen, om inget annat sägs.

## Grindsviten

Körd från en ren klon, utan byggcache (`./gradlew check --no-build-cache --rerun-tasks`), med skärmen försatt i vila före körningen. `kravrevisor` har kört samma svit i en egen klon med samma utfall för föregående commit.

| Svit | Tester | Överhoppade | Fel |
|---|---|---|---|
| `kravtool` – kravspårning | 13 | 0 | 0 |
| `archtest` – arkitekturregler | 12 | 0 | 0 |
| `client-gdx` – bildtester (`renderTest`) | 10 | 0 | 0 |
| `client-gdx` – snabba tester | 9 | 0 | 0 |
| `sim` | 4 | 0 | 0 |
| `format` | 2 | 0 | 0 |
| **Summa** | **50** | **0** | **0** |

`kravCheck`: 408 krav, 3 klara, 8 åberopade av tester. `tools/hooks/test-hooks.sh`: 34 kontroller, alla godkända.

De åtta commits som fanns före omgranskningen klarar `./gradlew quick` utcheckade var för sig; det har både byggaren och `kravrevisor` kört, i var sin klon utan cache.

Mätt bildtid: hela ritkedjan med åtta vågfronter i 1920 × 1080 och en nästan tom scen, 0,67 ms per bildruta. Det säger att förvrängningen i sig är billig, inte att en full scen klarar 60 bildrutor per sekund.

## Planterade fel

Gjorda i en klon och återställda. Varje fel ska stoppas.

| Planterat | Stoppat av | Utfall |
|---|---|---|
| `import com.badlogic.gdx.Gdx` i `sim` | Kompilatorn: libGDX finns inte på klassvägen | `error: package com.badlogic.gdx does not exist` |
| libGDX som beroende i `sim/build.gradle.kts` | `fysix.pure-module` | `Pure module :sim must not depend on com.badlogicgames.gdx:gdx` |
| En modul utan angivet slag | Rotbygget | `Module :format must apply exactly one of fysix.pure-module and fysix.gdx-module` |
| `format` beror på `sim` | Beroendetabellen i rotbygget | `Module :format must not depend on :sim; allowed: []` |
| Publik metod utan Javadoc i `sim.api` | `-Xdoclint` med varningar som fel | `warning: no comment`, bygget fallerar |
| Krav satt till klart utan test | `kravCheck` | `status is 'klar' but no test cites it and no human check is recorded` |
| Krav satt till klart på en kontroll utan underskrift | `kravCheck` | `has no line 'FX_R…: godkänt av <namn> <ÅÅÅÅ-MM-DD>'` (i `KravToolTest`) |
| `System.nanoTime()` i `sim` | `archtest` | `must not read the clock (FX_R04.03)` |
| Ospårad fil, ostadgad ändring, ändrat `api`-paket utan beslutsnotering | Kroken `pre-commit` | Vägrar, enligt `test-hooks.sh` |
| Meddelande utan `Krav:`, okänt krav-ID, fel format | Kroken `commit-msg` | Vägrar, enligt `test-hooks.sh` |
| `--no-verify`, `-n`, `-nm`, `--no-v`, ändrad `core.hooksPath` | Spärren i `.claude/settings.json` | Blockerar, enligt `test-hooks.sh` |

Tjugo planterade fel i `archtest` (klocka, `Math`, slump, ordning, trådar, statiskt tillstånd, grafik, paketindelning) körs i varje bygge och måste rapporteras med namn.

Under arbetet stoppade kroken dessutom en verklig commit: kravmatrisen var inaktuell efter ett nytt test. `kravrevisor` har i sin klon visat att kroken stoppar en commit som inte klarar format, test, arkitekturregel respektive kravkontroll; `test-hooks.sh` prövar inte de fyra leden.

## Kraven i vågen

"Visat av byggaren" betyder att underlaget finns men att kravet står som pågår tills du har skrivit under.

| Krav | Status | Underlag |
|---|---|---|
| FX_R18.03 | klar | `ArchitectureTest` (fem tester åberopar kravet), och de planterade felen mot bygget ovan. |
| FX_R18.06 | klar | `RenderChainTest`, tio tester: tre mot referensbilder, sju utan. Kedjan värld → förvrängning → glöd → presentation med gränssnittet sist. |
| FX_R18.21 | klar | `KravToolTest`, tretton tester, varav nio mot avsiktligt trasiga förråd. |
| FX_R18.01 | pågår, visat av byggaren | Ren klon bygger och klarar `check` med Gradle 9.9.3 och Java 21. `./gradlew run` startar programmet: processen levde efter 14 s utan fel i utskriften och stängdes sedan av byggaren. Att fönstret visar rätt sak har ingen sett. |
| FX_R18.11 | pågår, visat av byggaren | `arkitekturvakt` fann oanvänt: JaCoCo, `sim`:s beroende på `format`, insticket `application` i `kravtool`. Borttaget, liksom `testkit.Props` och `gateTest` efter omgranskningen. `arkitekturvakt` har inte sett rättningarna, och inget i bygget letar efter oanvända beroenden. |
| FX_R18.12 | pågår, visat av byggaren | README säger hur man bygger och kör och skiljer på visat och sådant som väntar på kontroll. `kravrevisor` anmärkte på fyra påståenden; de är rättade och omgranskade. |
| FX_R18.13 | pågår, visat av byggaren | Git-repo. Kroken `pre-commit` kör `quick` före varje commit. Enligt byggaren är alla commits gjorda genom kroken; det går inte att se i repot. |
| FX_R18.22 | pågår, visat av byggaren | Krokarna, `test-hooks.sh` (34 kontroller), och historiken: varje meddelande har raden `Krav:`. |
| FX_R18.25 | pågår, visat av byggaren | Åtta beslutsnoteringar. Kroken kräver en notering när en fil under ett `api`-paket ändras. Avvikelse i historiken: `sim.api` och `format.api` kom i den första commiten, noteringarna i den andra. |
| FX_R18.18 | pågår (Bör) | Inte granskat särskilt. |

## Granskningsagenterna

Tre agenter har granskat vågen. `spelprovsledare` har inte körts; kontrollistan sist i rapporten är skriven av byggaren, eftersom den mänskliga kontrollen i W0 är några punkter om ett fönster.

| Agent | Rapport | Första granskningen | Omgranskning |
|---|---|---|---|
| `kravrevisor` | `krav.md` | 2 Hinder, 9 Brister, 6 Noteringar | Kvar efter första rättningen: 1 Hinder, 5 Brister. Åtgärdade därefter enligt tabellen nedan; inte granskade en tredje gång. |
| `arkitekturvakt` | `arkitektur.md` | 0 Hinder, 7 Brister, 13 Noteringar | Inte omgranskad. Har inte sett rättningarna. |
| `bildgranskare` | `bilder.md` | 0 Hinder, 1 Brist, 7 Noteringar | Bristen stängd; alla tre referensbilderna godkända. |

### Vad som gjordes med fynden

| Fynd | Åtgärd |
|---|---|
| `./gradlew run` valde även `:kravtool:run` och fallerade (Hinder) | Rättat: `kravtool` har inte längre insticket `application`. Provstartat. |
| Fyra klara krav vilade på en tom grindrapport (Hinder) | Den här rapporten. `kravCheck` kräver nu att dokumentet nämner kravets ID. |
| Determinismreglerna släppte igenom metodreferenser, `Date`, `Set.of`, `Map.of`, ofröad `SplittableRandom`, trådar, statiskt tillstånd | Rättat: sex regler med sjutton planterade fel. Det reglerna inte kan se står i `docs/adr/0007`. |
| De planterade testerna blev gröna även om fixturen försvann | Rättat: varje planterat fel måste rapporteras med namn; regler som inte hittar några klasser fallerar. |
| Gränssnittssteget saknades; kedjan sattes ihop på två ställen | Rättat: `RenderPipeline.standard`, `present` med gränssnittet sist, och ett test som visar det oförvrängt. |
| Provscenen kunde inte visa en bild upp och ned eller en våg på fel höjd | Rättat: osymmetrisk scen och två nya tester. Referensbilderna utbytta efter ny granskning. |
| Tre tester åberopade krav de inte visade | Märkningen borttagen. |
| Spärren mot `--no-verify` gick att kringgå med förkortade och sammanslagna flaggor | Rättat. Spärren är ett skydd mot misstag, inte mot uppsåt. |
| Ingen kontroll av regeln om beslutsnotering | Rättat: kroken kräver en notering när ett `api`-paket ändras. |
| `testkit` använde `java.awt` | Bildjämförelsen flyttad till bildtesterna i `client-gdx`; regeln gäller nu även `testkit`. |
| README och planen påstod mer än som var visat | Rättat. |
| FX_R18.02 kunde inte bli klar i W0 | Flyttat till W3; kravet på tre operativsystem utbrutet till FX_R18.26 i W9. |
| "Varje modul har ett `api`-paket" stämde för två av sju | Preciserat i `docs/adr/0007`: gäller spelmoduler. |
| Ritprovet fallerade en gång från ren klon när skärmen sov | Rättat i `c0b585d`: bygget väntar tills skärmen rapporterar vaken. Prövat tre gånger från sovande skärm. |
| **Omgranskningen:** sex krav stod som klara på byggarens egna körningar, sedan byggaren ändrat regeln "mänsklig kontroll" till "kontroll" (Hinder) | Regeln återställd (`docs/adr/0008`). De sex kraven står som pågår. `kravCheck` kräver en underskriftsrad med namn och datum. |
| **Omgranskningen:** inget band modulernas beroenden till tabellen | Rättat: beroendetabell i rotbygget; ett beroende utanför den fallerar bygget. |
| **Omgranskningen:** en fil som bara nämnde kravets ID räckte som noterad kontroll | Rättat: underskriftsrad krävs; sex felaktiga former prövas i `KravToolTest`. |
| **Omgranskningen:** `Props` och `gateTest` fanns kvar oanvända | Borttagna tills något använder dem. |
| **Omgranskningen:** kroken för beslutsnoteringar såg inte underpaket | Rättat. Kvar: vilken fil som helst under `docs/adr/` räcker, och filformat utanför `api`-paket har ingen vakt. |
| **Omgranskningen:** fyra krav hade ändrats av byggaren utan beställarens godkännande | Redovisade nedan för godkännande, och i kravspecifikationen. |

## Öppna punkter

Förs vidare till W1 om inget annat sägs.

1. **Simuleringens gränssnitt har fem obesvarade frågor** före frysningen i W1: när händelser lämnas, vad som händer vid fel stegnummer och okänt kommando, hur kommandon och händelser spelas in, hur posterna får växa, och NaN i `aimAngle` (`docs/adr/0007`).
2. **`RenderStage` klarar inte glöd i två steg** som det är skrivet, saknar `resize` och läcker om en konstruktor kastar. Avgörs före frysningen i W2.
3. **`FrameContext` och `Ring`** ska flytta till `client-core` när den modulen skapas.
4. **De planterade felen mot bygget** (de fyra första i tabellen) görs för hand vid grinden. De bör bli ett skript.
5. **Ett beroende angivet som jar-fil** stoppas inte av regeln för rena moduler.
6. **`archtest` kan inte se `client-gdx` och `desktop`.** Att de hålls tunna bedöms av `arkitekturvakt`.
7. **Kroken `pre-push` och arbetsflödet för GitHub Actions är inte körda.** Det finns ingen fjärr.
8. **Windows och Linux är inte prövade**, inte heller bildtest utan skärm.
9. **Bildtesterna kräver inloggad session.** Med låst skärm fungerade de här; utan inloggning är det inte prövat.
10. **Tunna linjer blir ojämna** där vågfronten trycker ihop bilden, och glöden är en platshållare (`bilder.md`, N1 och N2). Avgörs i W4 och W9.
11. **Testet för vågfrontens höjd har liten marginal** och kan ge falskt fel när provscenen ändras (`bilder.md`, N7).
12. **`arkitekturvakt` har inte sett rättningarna**, och `kravrevisor` har inte sett de sista. Kör `/vaggrind W0` efter den mänskliga kontrollen.
13. **Kroken för beslutsnoteringar** godtar vilken fil som helst under `docs/adr/`.
14. **Versionerna** av Gradle (9.9.3, en dag gammal vid valet) och övriga verktyg är de senaste; inget problem har visat sig.

## Mänsklig kontroll

Gjord av beställaren, Fredrik Blomstedt, 2026-11-28. Beställaren körde `./gradlew run` själv och lämnade sedan sina besked i chatten med byggaren, som på beställarens uppdrag har fört in dem här. Beställarens egna ord står inom citattecken.

### 1. Fönstret

Utfall: **godkänt.** "Vågen såg rätt ut, snygg. Skeppet såg dock väldigt stort ut (om det var ett skepp?)."

Om storleken: triangeln är en provfigur som fyller en fjärdedel av bildens höjd för att synas i bildtesterna, inte spelets skepp. Det riktiga skeppet är 12 e långt (kapitel 3) och ritas i W1, där storleken på skärmen bestäms av kameran. Noterat som fråga till spelprovet i W1: känns skeppets storlek på skärmen rätt?

### 2. Krav som inget test kan visa

"Jag litar på grunden." Beställaren godtar byggarens redovisning i tabellen "Kraven i vågen" utan att själv ha granskat underlaget.

- FX_R18.01: godkänt av Fredrik Blomstedt 2026-11-28
- FX_R18.11: godkänt av Fredrik Blomstedt 2026-11-28
- FX_R18.12: godkänt av Fredrik Blomstedt 2026-11-28
- FX_R18.13: godkänt av Fredrik Blomstedt 2026-11-28
- FX_R18.22: godkänt av Fredrik Blomstedt 2026-11-28
- FX_R18.25: godkänt av Fredrik Blomstedt 2026-11-28

### 3. Kravändringar gjorda under vågen

"Ja jag litar på dig." Alla fyra godkända.

| Krav | Ändring | Godkänd |
|---|---|---|
| FX_R18.01 | Ledet "ett kommando ska ge ett körbart paket" struket; det täcks av FX_R19.08 i W9 | ja |
| FX_R18.02 | Ledet om tre operativsystem utbrutet; kravet flyttat från W0 till W3, där ljud och indata först finns | ja |
| FX_R18.03 | "Moduler utan libGDX" preciserat till "spelmodulerna utan libGDX" | ja |
| FX_R18.26 | Nytt krav i W9: bygga och köra på Windows, macOS och Linux | ja |
