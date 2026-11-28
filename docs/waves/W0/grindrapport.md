# Grindrapport W0 Grund

Datum: 2026-11-28. Granskad commit: `c0b585d`. Dator: Apple M1, macOS, 2560 × 1600.

**Läge: byggd och granskad. Grinden är inte passerad förrän den mänskliga kontrollen sist i rapporten är underskriven.**

Allt nedan är kört av den AI-agent som byggde vågen, om inget annat sägs. Ingen människa har ännu kontrollerat något.

## Grindsviten

Körd från en ren klon av `c0b585d`, utan byggcache (`./gradlew check --no-build-cache --rerun-tasks`), med skärmen försatt i vila före körningen.

| Svit | Tester | Överhoppade | Fel |
|---|---|---|---|
| `archtest` – arkitekturregler | 12 | 0 | 0 |
| `kravtool` – kravspårning | 12 | 0 | 0 |
| `client-gdx` – snabba tester | 9 | 0 | 0 |
| `client-gdx` – bildtester (`renderTest`) | 10 | 0 | 0 |
| `sim` | 4 | 0 | 0 |
| `testkit` | 3 | 0 | 0 |
| `format` | 2 | 0 | 0 |
| **Summa** | **52** | **0** | **0** |

`kravCheck`: 408 krav, 9 klara, 8 åberopade av tester. `tools/hooks/test-hooks.sh`: 34 kontroller, alla godkända.

Åtta commits fanns före den här rapporten. De sju första klarar `./gradlew quick` utcheckade var för sig (körda i klon utan cache); den åttonde, `c0b585d`, är den som hela sviten ovan kördes på.

Mätt bildtid: hela ritkedjan med åtta vågfronter i 1920 × 1080 och en nästan tom scen, 0,67 ms per bildruta. Det säger att förvrängningen i sig är billig, inte att en full scen klarar 60 bildrutor per sekund.

## Planterade fel

Gjorda i en klon och återställda. Varje fel ska stoppas.

| Planterat | Stoppat av | Utfall |
|---|---|---|
| `import com.badlogic.gdx.Gdx` i `sim` | Kompilatorn: libGDX finns inte på klassvägen | `error: package com.badlogic.gdx does not exist` |
| libGDX som beroende i `sim/build.gradle.kts` | `fysix.pure-module` | `Pure module :sim must not depend on com.badlogicgames.gdx:gdx` |
| En modul utan angivet slag | Rotbygget | `Module :format must apply exactly one of fysix.pure-module and fysix.gdx-module` |
| Publik metod utan Javadoc i `sim.api` | `-Xdoclint` med varningar som fel | `warning: no comment`, bygget fallerar |
| Krav satt till klart utan test | `kravCheck` | `status is 'klar' but no test cites it and no human check is recorded` |
| `System.nanoTime()` i `sim` | `archtest` | `must not read the clock (FX_R04.03)` |
| Ospårad fil, ostadgad ändring, ändrat `api`-paket utan beslutsnotering | Kroken `pre-commit` | Vägrar, enligt `test-hooks.sh` |
| Meddelande utan `Krav:`, okänt krav-ID, fel format | Kroken `commit-msg` | Vägrar, enligt `test-hooks.sh` |
| `--no-verify`, `-n`, `-nm`, `--no-v`, ändrad `core.hooksPath` | Spärren i `.claude/settings.json` | Blockerar, enligt `test-hooks.sh` |

Tjugo planterade fel i `archtest` (klocka, `Math`, slump, ordning, trådar, statiskt tillstånd, grafik, paketindelning) körs i varje bygge och måste rapporteras med namn.

Under arbetet stoppade kroken dessutom en verklig commit: kravmatrisen var inaktuell efter ett nytt test.

## Kraven i vågen

| Krav | Status | Underlag |
|---|---|---|
| FX_R18.01 | klar | Ren klon bygger och klarar `check` med Gradle 9.9.3 och Java 21 (ovan). `./gradlew run` startar programmet: processen levde efter 14 s utan fel i utskriften och stängdes sedan av agenten; torrkörning visar att bara `:desktop:run` väljs. README:s kommandon är de som körts här. Ledet om körbart paket har flyttats ur kravet; det täcks av FX_R19.08 i W9. |
| FX_R18.03 | klar | `ArchitectureTest` (fem tester åberopar kravet) och de tre första planterade felen ovan. |
| FX_R18.06 | klar | `RenderChainTest`, tio tester: tre mot referensbilder, sju utan. Kedjan värld → förvrängning → glöd → presentation med gränssnittet sist. |
| FX_R18.11 | klar | `arkitekturvakt` fann oanvänt: JaCoCo, `sim`:s beroende på `format`, insticket `application` i `kravtool`. Alla tre borttagna i `ff9a285`. Kvar med uttalat skäl (`docs/adr/0007`): `gateTest` och `testkit.Props`. |
| FX_R18.12 | klar | README säger hur man bygger och kör och skiljer på visat och sådant som väntar på kontroll. `kravrevisor` anmärkte på tre påståenden; de är rättade. |
| FX_R18.13 | klar | Git-repo. Kroken `pre-commit` kör `quick` före varje commit; samtliga commits i historiken är gjorda genom den. |
| FX_R18.18 | pågår (Bör) | Inte granskat särskilt. |
| FX_R18.21 | klar | `KravToolTest`, tolv tester, varav åtta mot avsiktligt trasiga förråd. |
| FX_R18.22 | klar | Krokarna, `test-hooks.sh` (34 kontroller), och historiken: varje meddelande har raden `Krav:`. |
| FX_R18.25 | klar | Sju beslutsnoteringar. Från `ff9a285` kräver kroken en notering när ett `api`-paket ändras. Avvikelse i historiken: `sim.api` och `format.api` kom i den första commiten, noteringarna i den andra. |

## Granskningsagenterna

Tre agenter har granskat vågen. `kravrevisor` och `arkitekturvakt` granskade `baaa757`; rättningarna gjordes därefter. `bildgranskare` granskade två gånger.

| Agent | Rapport | Fynd | Efter rättning |
|---|---|---|---|
| `kravrevisor` | `krav.md` | 2 Hinder, 9 Brister, 6 Noteringar | Se tabellen nedan; omgranskning noteras sist i rapporten |
| `arkitekturvakt` | `arkitektur.md` | 0 Hinder, 7 Brister, 13 Noteringar | Se tabellen nedan |
| `bildgranskare` | `bilder.md` | 0 Hinder, 1 Brist, 7 Noteringar | Bristen stängd vid omgranskning; alla tre referensbilderna godkända |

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
12. **Versionerna** av Gradle (9.9.3, en dag gammal vid valet) och övriga verktyg är de senaste; inget problem har visat sig.

## Mänsklig kontroll

Det här kan bara en människa avgöra. Kör:

```
./gradlew run
```

Kontrollera:

1. Ett fönster öppnas och fylls helt av bilden, utan svarta kanter eller en bild i ena hörnet.
2. Ett blått rutnät, en grön triangel med nosen åt höger och en ljus kvadrat uppe till vänster syns.
3. En ring breder ut sig från mitten om och om igen och böjer rutnätet där den går fram.
4. Rörelsen är jämn, utan ryck.
5. Flimrar de tunna linjerna där ringen passerar? (Väntat i någon mån; se öppen punkt 10.)
6. Fönstret går att ändra i storlek utan att bilden går sönder.
7. Esc stänger fönstret.

Utfall: ☐ godkänt  ☐ inte godkänt

Anteckningar:

Namn och datum:
