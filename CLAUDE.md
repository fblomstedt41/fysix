# Arbetsregler för fysix2

Det här repot byggs i vågor enligt `docs/genomforandeplan.md`, mot kraven i `docs/krav/krav.yaml`. Läs planens avsnitt om den våg du arbetar i innan du börjar.

## Tre regler som inte bryts

1. **Inget är klart utan bevis.** Sätt aldrig ett krav till `klar` utan ett test märkt `@Krav("FX_R…")` som visar hela kravet, eller en mänsklig kontroll som en person har skrivit under i dokumentet som `manuell:` pekar på. Det du själv har kört men som väntar på underskrift har status `pågår`. **En rad "godkänt av …" är beställarens ord.** Den skrivs av beställaren, eller förs in av dig först när beställaren uttryckligen har godkänt just den saken. Då gäller (`docs/adr/0009`): återge frågan och svaret ordagrant; för inte in mer än svaret täcker, och skriv obekräftade punkter som obekräftade; skriv "utan egen kontroll" när beställaren godtar något på din redovisning; berätta för beställaren att det är infört och var. Tolka aldrig tystnad, ett allmänt "fortsätt" eller ditt eget omdöme som ett godkännande. **Den här regeln ändrar du aldrig utan beställarens besked.** Märk bara ett test med krav som det visar en del av; märk aldrig i förväg. Skriv aldrig i README eller en rapport att något fungerar om det inte är visat.
2. **Varje commit är testad.** Krokarna kör `./gradlew quick`. Hoppa aldrig över dem (`--no-verify` är spärrat). Fallerar kroken: rätta orsaken.
3. **Det du inte kan verifiera säger du.** Du kan inte höra ljud, känna styrningen eller avgöra om spelet är roligt. Skriv det i rapporten och lämna det till den mänskliga kontrollen.

## Arbetsgång för en skiva

1. Välj krav ur vågen i `docs/krav/krav.yaml`; sätt status `pågår`.
2. Skriv testet först, märkt med kravet. Se det fallera.
3. Bygg det minsta som får det att gå igenom.
4. `./gradlew spotlessApply quick`.
5. Uppdatera dokumenten i samma commit (se nedan), kör `./gradlew kravGenerate`.
6. Sätt kravet till `klar` när hela kravet är visat.
7. Lägg till alla filer (`git add -A`; kroken vägrar ospårade och ostadgade filer) och committa.

Commit-meddelande, på engelska:

```
feat(sim): gravity fades to zero at the edge of its range

Krav: FX_R04.08
```

Typer: `feat fix docs test refactor perf build chore golden`. Skriv `Krav: inga` när ingen krav berörs.

## Var saker hör hemma

- **Logik i rena moduler** (`format`, `sim`, `session`, `client-core`, och senare `ai`, `editor-core`). De har inte libGDX på klassvägen.
- **`client-gdx` är tunna adaptrar.** Om du skriver ett `if` som handlar om spelregler där, hör det hemma i en ren modul.
- **Simuleringen (`sim`), `format` och `session`** får inte läsa klockan, använda `Math` (använd `StrictMath`), `Random`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, parallella strömmar, trådar eller statiska fält som inte är `final` (använd `SplittableRandom` med frö, `LinkedHashMap`, `List.of`). `archtest` stoppar det mesta; hela listan står i `ArchitectureRules`. `client-core` får använda `Math`, men tar tid och frö från den som anropar.
- **Logga, skriv inte ut.** `System.Logger`; aldrig `System.out`, `System.err` eller `printStackTrace` i spelets kod.
- **Enda vägen in i simuleringen** är `Simulation.step(TickInput, …)`; enda vägen ut är händelserna och `WorldView`.
- **Publikt i `api`-paketet**, allt annat i `internal`. Varje publik typ och metod i `api` har Javadoc.
- **Inget i förväg.** Lägg inte in hjälpklasser, uppgifter eller beroenden som inget använder än. Överenskomna gränssnitt som nästa våg ska fylla är undantagna.
- **Avstämningsvärden i datafiler**, aldrig som tal i koden.
- **Enheter:** e, sekunder, radianer moturs från x-axeln, y uppåt (`docs/adr/0004-enheter-och-koordinater.md`).

## Dokument som ska följa med

| Du ändrar | Uppdatera i samma commit |
|---|---|
| Ett `api`-paket eller ett filformat | En beslutsnotering i `docs/adr/` (kroken kräver det), och `docs/arkitektur/granssnitt.md` |
| En moduls ansvar eller beroenden | `docs/arkitektur/moduler.md`, och tabellen `allowedModuleDependencies` i rotens `build.gradle.kts` |
| En ny spelmodul | Lägg den i `archtest`:s byggfil och i dess regler, så att `internal` och determinismen vaktas |
| Ett krav eller ett test med `@Krav` | `./gradlew kravGenerate` |
| Ett filformats version | Versionsbyte (`Migration`) och en exempelfil i gamla versionen |
| En referensbild eller annan referensfil | Egen commit av typen `golden`, efter att `bildgranskare` godkänt |

Krav ändras i `docs/krav/krav.yaml`, aldrig i tabellerna i `kravspecifikation.md` (de genereras). Ett ID byter aldrig betydelse; ett krav som utgår får status `struken`.

## Tester

- Snabba tester körs vid varje commit och ska hållas snabba (`quick` under 90 s). Bildtester märks `@Tag("render")` och körs i `check`. Behövs ett långsamt test: lägg till en uppgift för taggen `slow` i `build-logic/` i samma commit (`docs/adr/0008`).
- Ett test visar ett beteende och heter efter det (`shieldRechargesAtTheSimulationStep`).
- Slumpade fall görs med frö, och ett fel ska ange fröet som återskapar det. Hjälpklassen för det läggs i `testkit` med det första testet som behöver den.
- Bildtester kräver vaken skärm. Bygget väcker den på macOS.
- En regel i `archtest` ska ha planterade fel, ett per förbud, som måste rapporteras med namn.
- Allt publikt i produktionskod ska ha Javadoc; bygget kräver det.

## Granskning

Agenterna i `.claude/agents/` granskar; de bygger inte. Anropa den som passar när du:

- ändrat simulering eller avstämningsvärden → kör `./gradlew labb`, sedan `flyglabb-domare`
- ändrat en referensbild → `bildgranskare`
- ändrat ett gränssnitt eller bygget → `arkitekturvakt`
- satt krav till klart → `kravrevisor`

Vid slutet av en våg: `/vaggrind W<N>`. Grinden är passerad först när beställaren skrivit under den mänskliga kontrollen.

## Kommandon

```
./gradlew quick | check | run | spotlessApply | kravGenerate | kravCheck
./gradlew labb                        kör fysiklabbet; rapport i build/labb/rapport.md
./gradlew :client-gdx:renderProbe     rendera provbilderna till client-gdx/build/render
tools/hooks/test-hooks.sh             visa att krokarna avvisar det de ska
```
