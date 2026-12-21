# Arkitekturgranskning W0

Granskare: `arkitekturvakt`. Datum: 2026-11-28. Granskad commit: `baaa757` (hela trädet, eftersom ingen tidigare vågtagg finns).

**Omdöme: 0 Hinder, 7 Brister, 13 Noteringar.**

Inget i koden bryter i dag mot en modulgräns. Bristerna gäller att flera av de regler som ska hålla gränserna är svagare än dokumenten säger, och det är billigast att rätta innan W1 börjar fylla `sim` med kod.

Vad det betyder för de krav som omfånget lämnar till mig:

| Krav | Mitt omdöme |
|---|---|
| FX_R18.03 (klar) | Gränsen mot libGDX håller i dag, men beviset täcker inte hela kravet. Se B4. |
| FX_R18.11 (pågår) | Kan inte sättas till klar förrän B5 är rättad. N8 är mindre saker av samma slag. |
| FX_R18.18 (pågår) | Uppfyllt utom för orden kring kravspårningen. Se N12. |
| FX_R18.25 (pågår) | Beslutsnoteringen finns och stämmer med koden, men kom en commit för sent, och inget vaktar regeln. Se B6. |

## Vad jag kontrollerade

Kört:

- `./gradlew quick`: godkänd. 35 snabba tester i sju testklasser, `kravCheck` godkänd (407 krav, 7 klara, 10 åberopade av tester).
- `./gradlew :<modul>:dependencies` för `runtimeClasspath` och `testRuntimeClasspath` i alla fem rena moduler, och för `client-gdx` och `desktop`.
- Prov av byggregeln i `fysix.pure-module`: ett tillfälligt init-skript utanför repot lade libGDX på `:sim`, först direkt, sedan genom `project(":client-gdx")`, sedan som jar-fil. Därefter `:sim:dependencies`.
- Prov av reglerna i `archtest`: 30 små klasser utanför repot, var och en med ett tänkbart brott, kompilerade med Java 21 och körda mot de byggda reglerna (`ArchitectureRules.class`) med ArchUnit 1.5.1.
- Samma import som `ArchitectureTest` gör av produktionskoden, för att se att den inte är tom.
- `javac -Xdoclint:all/protected` på `sim.api` och `format.api`.
- `javap` på `GLFrameBuffer` i libGDX 1.14.2, för att se vad `end()` gör.
- Ett litet program kört fem gånger, för att se om `Set.of` och `Map.of` ger samma ordning mellan körningar.

Läst: `CLAUDE.md`, `docs/arkitektur/`, alla sex beslutsnoteringar, genomförandeplanens avsnitt 3, 4 och 6 (W0, W1), kapitel 18 i kravspecifikationen, alla byggfiler, all Java-kod i `sim`, `format`, `testkit`, `archtest`, `client-gdx` och `desktop`, shaderfilerna, krokarna, och `kravtool` översiktligt. Git-historiken för alla fyra commits.

Inte kört: `./gradlew check`, `renderProbe`, `run` och paketering. Jag har alltså inte sett ritkedjan rita, och allt jag säger om `client-gdx` bygger på läsning. Inga filer i repot är ändrade utom den här rapporten.

## Läget per modul

| Modul | Läge |
|---|---|
| `format` | En klass, `FormatVersion`. Inga beroenden. Javadoc finns. Inget att anmärka. |
| `sim` | Bara `sim.api`, nio typer, ingen implementation. Stämmer med ADR 0003 och `granssnitt.md`. Flera frågor bör avgöras före frysningen i W1 (N1–N3). Beroendet på `format` används inte än (N8). |
| `testkit` | `Krav`, `Props`, `ImageDiff`. Ren enligt bygget men använder `java.awt.image` (B4). Har inget `api`-paket (B7). `Props` används bara av sitt eget test (N8). |
| `kravtool` | Körs av bygget. Utdata i fast ordning (`TreeMap`, sorterade sökvägar). Inget att anmärka utöver namnfrågan (N12). |
| `archtest` | Fem regler, vart och ett med ett planterat fel, som dokumenten säger. Reglerna täcker bara `sim` och `format`, de planterade felen visar mindre än de ser ut att göra, och flera hot mot determinismen släpps igenom (B1–B3). |
| `client-gdx` | Ritkedjan är tunn adapterkod utan spelregler. Två rena datatyper ligger här i väntan på `client-core` (N6). Kontraktet för `RenderStage` räcker inte för glöd i två steg (N4). |
| `desktop` | Start och en demo. Demon innehåller animation och är mer än "bara fönster" (N7). |
| `build-logic` | Regeln mot libGDX biter, direkt och genom andra moduler. JaCoCo ligger på utan att användas (B5). `fysix.gdx-module` gör ingenting (N8). |

Ingen modul utanför `sim` beror på `sim` eller `format`, utom `archtest`. Ingenting i klienten kan alltså nå simuleringen i W0, varken genom `TickInput` eller på annat sätt. Kontrollerat i beroendeträden och med sökning efter importer.

## Brister

### B1. De planterade felen skiljer inte på "regeln bet" och "regeln kontrollerade ingenting"

**Var:** `archtest/src/test/java/net/force2dev/fysix2/archtest/ArchitectureTest.java` rad 24–28, 35–37, 45–46 och 56–89; `planted/sim/Violations.java` rad 16–32.

**Vad:** Tre svagheter i de tester som ska visa att reglerna fungerar.

1. De planterade testerna kräver bara `AssertionError`. ArchUnit kastar samma fel när en regel inte hittar några klasser alls. Kontrollerat: `noWallClock("no.such.pkg").check(...)` ger `AssertionError` med texten "failed to check any classes". Flyttas eller döps fixturpaketet om blir testerna alltså gröna utan att något planterat fel finns kvar.
2. Kontrollen av produktionskoden har `allowEmptyShould(true)` och ingen kontroll av att importen hittade något. Kontrollerat: mot en tom import går samma anrop igenom tyst. I dag hittar importen nio klasser, så felet är inte aktivt, men ett ändrat paketnamn eller en ändrad klassväg skulle stänga av alla fem reglerna utan att något test fallerar.
3. Varje regel har ett planterat fel, men reglerna har flera led. `noWallClock` har tre led och bara `System.nanoTime()` är planterat. `noUnseededRandomOrHashOrder` listar sex klasser, och fixturen bryter mot två av dem i samma metod, så testet är grönt även om `Random` tas bort ur listan. `noPresentationLibraries` listar fem paket och bara `java.awt` är planterat.

**Varför:** `CLAUDE.md` kräver att en regel har ett planterat fel som visar att den biter. Hela värdet av `archtest` vilar på det.

**Förslag (maskinellt):** Låt de planterade testerna kontrollera feltexten, till exempel att den nämner fixturens metod. En fixturmetod per förbjuden sak, och en slinga som kräver en träff per metod. Lägg till ett test som kräver att produktionsimporten innehåller kända klasser (`Simulation`, `FormatVersion`) och minst en klass per täckt modul.

### B2. Determinismreglerna släpper igenom klockan på två sätt och flera andra hot

**Var:** `archtest/.../ArchitectureRules.java` rad 18–30 (klocka), 44–62 (slump och hashordning).

**Vad:** Jag kompilerade ett brott per klass och körde reglerna mot dem. Resultat:

| Brott | Fångas |
|---|---|
| `Math.sin` genom statisk import | ja |
| `Math::sin` som metodreferens | ja |
| Egen underklass till `Random` | ja |
| `java.time.Instant.now()` | ja |
| `java.awt.Color` | ja |
| `System::nanoTime` och `System::currentTimeMillis` som metodreferens | **nej** |
| `new java.util.Date()` | **nej** |
| `new SplittableRandom()` utan frö | **nej** |
| `Collections.shuffle(list)` | **nej** |
| `RandomGenerator.getDefault()`, `UUID.randomUUID()` | **nej** |
| `Set.of(...)`, `Map.of(...)` | **nej** |
| `Collectors.toSet()`, `Collectors.groupingBy()` | **nej** |
| `ConcurrentHashMap`, `Hashtable`, `WeakHashMap` | **nej** |
| `new Thread(...)`, `parallelStream()` | **nej** |
| `System.identityHashCode`, `Object.hashCode()` | **nej** |
| Statiskt fält som ändras | **nej** |
| `System.getenv`, `System.getProperty`, `java.nio.file.Files` | **nej** |
| `String.format` utan angivet språk | **nej** |

Det som ska gå igenom gör det: `StrictMath`, `SplittableRandom(frö)`, `LinkedHashMap` och `LinkedHashSet` flaggas inte. `Math.PI` flaggas inte heller, vilket är ofarligt eftersom kompilatorn skriver in talet.

**Varför:** `CLAUDE.md` och min egen rolldefinition säger att bygget hindrar simuleringen från att läsa klockan. Det stämmer inte för metodreferenser och `Date`: regeln ser bara direkta anrop till två metoder. Av de övriga är `Set.of` och `Map.of` värst, eftersom de är det naturliga sättet att skriva i modern Java och ordningen är slumpad per körning. Kontrollerat: fem körningar av samma program gav fyra olika ordningar för `Set.of("a",…,"f")`. `new SplittableRandom()` är också lätt att skriva av misstag, och regelns egen text säger "med frö" utan att kontrollera det.

Ingen kod bryter mot något av detta i dag; `sim` har ingen implementation. Men FX_R04.03 ska bäras av de här reglerna från första dagen i W1.

**Förslag (maskinellt):** Vänd regeln till en vitlista för `sim`: tillåt egna paket, `format.api`, och en uppräknad mängd klasser ur `java.lang` och `java.util`. Då fallerar det okända i stället för att passera, och listan behöver inte jaga varje ny JDK. Därtill tre särskilda regler: ingen åtkomst till de förbjudna metoderna i `System` (åtkomst, inte bara anrop, så att metodreferenser räknas), inget anrop till `SplittableRandom()` utan argument, och inga statiska fält som inte är `final`. Ett planterat fel per rad i tabellen ovan.

### B3. Regeln om `internal` ser bara `sim` och `format`, och kan inte se klienten

**Var:** `ArchitectureTest.java` rad 24–27 och 46; `archtest/build.gradle.kts` rad 2; `docs/arkitektur/moduler.md` rad 8.

**Vad:** `internalsStayInside` körs mot en import som bara innehåller paketen `sim` och `format`. Det enda den kan upptäcka är alltså att `sim` använder `format.internal`. Att `client-gdx`, `desktop`, `testkit` eller en kommande `session` använder `sim.internal` syns inte. `archtest` är dessutom en ren modul, så den kan aldrig få `client-gdx` på klassvägen med nuvarande uppläggning.

Det finns heller ingen regel som säger att en klass i `sim` måste ligga i `api` eller `internal`. En klass i `sim.physics` vore synlig för alla utan att någon regel reagerar.

**Varför:** ADR 0003 säger att FX_R05.15 är "sant genom typerna". Det håller bara om ingen i klienten kan göra om en `WorldView` till den interna klass som ligger bakom, och det är just den här regeln som ska hindra det. I W0 är luckan utan verkan: det finns inget `internal`-paket och ingen klientmodul beror på `sim` (kontrollerat). I W1 kommer `session` och `client-core`, och då är den öppen. ADR 0002 nämner att nya moduler måste läggas till för hand; den nämner inte att libGDX-modulerna inte går att lägga till.

**Förslag (maskinellt):** Låt Gradle lämna sökvägarna till alla modulers klasskataloger till `archtest` som en systemegenskap, och importera dem med `importPaths` i stället för från klassvägen. ArchUnit behöver inte libGDX för att läsa `client-gdx`. Ta listan ur vilka projekt som har `fysix.pure-module` och `fysix.gdx-module`, så täcks en ny modul utan att någon minns det. Lägg till regeln att klasser i en ren spelmodul ligger i `..api..` eller `..internal..`.

### B4. Beviset för FX_R18.03 täcker inte hela kravet

**Var:** `build-logic/src/main/kotlin/fysix.pure-module.gradle.kts` rad 1–2 och 8–15; `ArchitectureRules.java` rad 78–87; `testkit/src/main/java/net/force2dev/fysix2/testkit/ImageDiff.java` rad 3; `docs/krav/matris.md` rad 28.

**Vad:** Kravet säger att moduler utan libGDX inte får bero på libGDX "eller annan grafik- eller ljudkod", och att bygget ska hindra det. Fyra iakttagelser:

1. **Regeln mot libGDX biter.** Kontrollerat: med libGDX lagt direkt på `:sim` visar `:sim:dependencies` `com.badlogicgames.gdx:gdx:1.14.2 FAILED`, och likaså när det kommer genom `project(":client-gdx")`. Alla fem rena moduler har rena klassvägar.
2. **Men inget test visar det.** De tre tester som matrisen anger för FX_R18.03 är ArchUnit-tester. Det planterade felet där är `java.awt.Color`, inte libGDX. Tas blocket i `fysix.pure-module` bort fallerar inget test. Det jag gjorde för hand ovan finns inte i bygget.
3. **Jar-filer går förbi.** Regeln ser bara beroenden med koordinater. Kontrollerat att ett beroende angivet som fil inte stoppas vid upplösningen; att kompileringen då går igenom är antaget, inte kört. För `sim` och `format` skulle ArchUnit-regeln ändå fånga användningen.
4. **"Annan grafik- eller ljudkod" kontrolleras bara i `sim` och `format`.** `testkit` är ren enligt bygget och använder `java.awt.image.BufferedImage`. Det är rimligt för bildjämförelse, men det är ett undantag från kravets ordalydelse som inte står någonstans. `kravtool` kontrolleras inte alls. Kommentaren på rad 1 i `fysix.pure-module` säger att grafik och ljud inte finns på klassvägen, vilket inte stämmer för JDK:ns egna paket.

Dessutom: inget hindrar att en ny modul som ska vara ren skapas utan `fysix.pure-module`. Då gäller ingen regel för den.

**Varför:** Kravet är satt till klar. Regeln fungerar, så det är beviset som brister, inte gränsen. Men arbetsregel 1 kräver ett test som visar hela kravet.

**Förslag (maskinellt):** Ett planterat fel för byggregeln, till exempel i `tools/hooks/test-hooks.sh`: kör `:sim:dependencies` med ett init-skript som lägger till libGDX och kräv `FAILED`. En kontroll i rotbygget att varje delprojekt har exakt en av de två modultyperna och att libGDX-modulerna står i en uttalad lista (`client-gdx`, `desktop`). Kör `noPresentationLibraries` mot alla rena moduler, med `ImageDiff` och `java.awt.image` som ett namngivet undantag, och skriv undantaget i `moduler.md`.

### B5. JaCoCo är påslaget i alla moduler och används inte

**Var:** `build-logic/src/main/kotlin/fysix.java-base.gradle.kts` rad 7.

**Vad:** Pluginen `jacoco` läggs på varje modul. Ingen uppgift skapar en rapport, ingen gräns är satt, och ordet förekommer inte i något dokument, någon krok eller i CI. Kontrollerat: varje testkörning skriver `build/jacoco/*.exec` i sex moduler, och ingen rapport finns under `build/reports`.

**Varför:** FX_R18.11 förbjuder beroenden som inte används. Varje testkörning går dessutom med en agent som ingen läser resultatet från.

**Förslag:** Ta bort raden. Behövs täckningsmätning senare läggs den till då, med en gräns som bygget kontrollerar.

### B6. Gränssnitten kom en commit före sin beslutsnotering, och inget vaktar regeln

**Var:** commit `936b5ac` (införde `sim.api`, `format.api` och ritkedjans publika typer) och `dab26c4` (införde `docs/adr/` och `docs/arkitektur/`); `tools/hooks/pre-commit`, `tools/hooks/commit-msg`.

**Vad:** FX_R18.25 kräver beslutsnoteringen i samma commit som gränssnittet. Den enda gång regeln hittills har gällt följdes den inte. Innehållet är det inget fel på: ADR 0003 och `granssnitt.md` stämmer med koden. Krokarna kontrollerar format, tester och kravrad, men inte detta.

**Varför:** Följden den här gången är ingen. Men regeln är den som ska skydda frysta gränssnitt från W1, och i dag bygger den på att någon minns den.

**Förslag (maskinellt):** Låt `pre-commit` vägra en commit som ändrar en fil under `*/src/main/java/**/api/` utan att samma commit lägger till en fil under `docs/adr/` och ändrar `docs/arkitektur/granssnitt.md`, med ett planterat fall i `test-hooks.sh`. Avvikelsen i historiken kan föras upp som öppen punkt i grindrapporten; att skriva om historiken är inte värt det.

### B7. "Varje modul har ett `api`-paket" stämmer för två moduler av sju

**Var:** `docs/adr/0002-moduler-och-granser.md` rad 17; `docs/arkitektur/moduler.md` rad 8; `docs/genomforandeplan.md` rad 107 och 135.

**Vad:** Bara `sim` och `format` har `api`-paket. `testkit` har sina publika klasser i rotpaketet, `kravtool` likaså, `client-gdx` i `client.gdx.render`, `desktop` i `desktop`. `testkit` används av alla modulers tester och `client-gdx` av `desktop`, så båda har i praktiken gränssnitt mot andra moduler. `archtest` har ingen produktionskod.

**Varför:** Tre dokument beskriver en regel som koden inte följer, och granskningsuppdraget "publika typer i `api` har Javadoc" blir tomt för fem moduler.

**Förslag:** Bestäm vilket som gäller. Antingen flyttas `testkit` och `client-gdx` till `api`-paket, eller så sägs det i `moduler.md` att regeln gäller spelets rena moduler och att verktygs- och libGDX-modulerna är undantagna, med skäl. Eftersom en beslutsnotering inte ändras i efterhand behövs i det senare fallet en rad i en ny notering. Vilket som väljs bör sedan bäras av regeln i B3.

## Noteringar

### N1. `sim.api`: kontraktet har hål som bör täppas före frysningen

**Var:** `sim/src/main/java/net/force2dev/fysix2/sim/api/`.

Javadoc finns på allt och är läsbar. Det här går inte att utläsa utan en implementation, och blir svårt att ändra efter W1:

- **När anropas `EventSink`?** `Simulation.java` rad 15 säger "in order", inte om det sker under steget eller efter. Sker det under steget kan en lyssnare läsa `view()` i ett halvfärdigt läge. FX_R18.19 talar om en lista "efter varje steg".
- **Får en lyssnare spara en händelse?** Om händelser återanvänds för att slippa minnestilldelning (FX_R18.17) är svaret nej, och det måste då stå i kontraktet.
- **Vad händer vid fel?** `step` säger att `input.tick` ska vara lika med `tick()` (rad 14) men inte vad som händer annars. Detsamma gäller fel antal spelare i `TickInput.players`, ett okänt `Command`, och ett undantag ur lyssnaren.
- **Hur många spelarplatser finns?** `TickInput.java` rad 9 säger "one entry per player slot". Antalet går inte att fråga efter.
- **`view()` är levande** (rad 22). Utjämnad ritning mellan stegen (FX_R04.01) behöver föregående läge också. Antingen får vyn frågor för det eller så kopierar klienten själv varje steg; det bör vara ett uttalat val.
- **`stateHash()`** bör lova samma värde för samma tillstånd mellan körningar och plattformar, inte bara olika värden för olika tillstånd. Planen jämför summan mellan tre operativsystem. Implementationen får då inte bygga på `Object.hashCode()`, som för till exempel enum-värden inte är fastställd. Antaget, inte visat: i mina fem körningar var värdet detsamma.
- `package-info.java` rad 6–7 kallar `EventSink` "the only way out". ADR 0003 och `SimEvent` säger händelserna och `WorldView`.

### N2. `sim.api`: typer som blir svåra att frysa

- **`Command` och `SimEvent` är öppna, tomma gränssnitt** (`Command.java` rad 11, `SimEvent.java` rad 11). Vem som helst kan skapa ett kommando; testet gör det med `new Command() {}`. Ett kommando ska spelas in (FX_R18.20), men gränssnittet ger inget sätt att skriva ned det, och simuleringen kan inte veta vilka typer som finns. Avgör före frysningen om de ska vara `sealed` med poster i `sim.api`. Att stänga ett öppet gränssnitt i efterhand bryter mot frysningen; att lägga till en tillåten typ gör det inte.
- **Oföränderligheten är bara ytlig.** `TickInput` kopierar listorna (rad 19–20), men ett `Command` kan vara föränderligt. Går att kontrollera maskinellt: en regel att allt som implementerar `Command` eller `SimEvent` är poster.
- **Poster går inte att bygga ut.** ADR 0003 tillåter nya händelser och nya frågor efter frysningen. Ett nytt fält i `PlayerInput` eller `TickInput` ändrar däremot konstruktorn för alla. Gå igenom reglagekraven en gång före frysningen. Ett exempel jag såg: tangenten "vänd mot färdriktningen" (FX_R02.15) har ingen knapp; den kan lösas i klienten genom `aimAngle`, men det bör vara bestämt. Jag har inte gått igenom alla reglagekrav.
- **`aimAngle` använder NaN som "inget värde"** (`PlayerInput.java` rad 12–13). Det fungerar i Java men JSON har inget NaN, och reprisformatet ska bära reglagen. Vinkeln har heller ingen gräns och ingen angiven referens; ADR 0004 bör åberopas i Javadoc.
- **Tecknet på `turn`.** +1 är "full right" (rad 9), alltså medurs, medan vinklar räknas moturs (ADR 0004). Det är ett giltigt val men ett teckenbyte i kärnan som bör stå i ADR 0003.
- **Okända knappbitar tas emot.** `buttons` kontrolleras inte (rad 33–43). Att börja strängt och lätta senare är möjligt efter frysning; det omvända är det inte.
- Poster jämför flyttal bitvis, så `0f` och `-0f` ger olika `PlayerInput`. Spelar roll först om repris eller nätverk jämför reglage.

### N3. Determinismens räckvidd för kommande moduler

Reglerna gäller `sim` och `format`. `session` (repris) och `ai` (botmatcher som ska gå att återskapa) behöver sannolikt samma regler, och `ai` behöver slump med frö. Bestäm det när modulerna skapas, och låt det följa av modultypen snarare än av en lista i `ArchitectureTest` (se B3).

### N4. `RenderStage`: en rak kedja med en inbild räcker inte för glöd i två steg

**Var:** `client-gdx/.../render/RenderStage.java` rad 7–8 och 16; `RenderPipeline.java` rad 58–72; `assets/shaders/glow.frag` rad 2; `GlowStage.java` rad 5.

Kontraktet säger att ett steg får föregående stegs bild och aldrig binder ett eget mål. Glöden är en platshållare för en tvåstegsglöd i W9. Den behöver både originalbilden och den suddade bilden i sista ledet, alltså två inbilder, eller ett eget mellanmål. Det senare går inte ihop med kontraktet, och inte med libGDX: `FrameBuffer.end()` binder alltid skärmens buffert, så ett steg som använt ett eget mål kan inte lämna tillbaka kedjans. Kontrollerat i bytekoden för `GLFrameBuffer.end(int,int,int,int)`, som anropar `unbind()`.

Gränssnittet fryses i W2 och behovet kommer i W9. Avgör i W2 hur ett steg får tillgång till fler bilder, annars måste ett fryst gränssnitt ändras.

Övrigt som kontraktet inte säger och som den som skriver ett nytt steg måste veta: att inbilden ligger med nedersta raden först och ska vändas (står bara som kommentar i `FullscreenStage.java` rad 40), att inbilden bara gäller under anropet, och vilket OpenGL-tillstånd (blandning, vy) ett steg får räkna med och ska lämna efter sig. `WorldStage` struntar tyst i en inbild medan `FullscreenStage` kastar fel utan en; det är olika svar på samma sorts felkoppling.

### N5. `RenderPipeline`: resurser

**Var:** `RenderPipeline.java` rad 35–46, 45, 82–102; `FullscreenStage.java` rad 16–19; `desktop/.../PipelineDemo.java` rad 29–43.

`dispose()` frigör stegen, båda minnesbilderna och ritbufferten, och både demon och ritprovet anropar den. Det jag ser i övrigt:

- Kedjan äger stegen, men kastar konstruktorn (tom lista, eller en minnesbild som inte kan skapas) frigörs de inte. Detsamma gäller om den andra minnesbilden inte kan skapas efter den första, och om ett steg i en lista inte kan skapas efter ett tidigare. I W0 avslutas programmet ändå.
- Det finns ingen `resize`. Demon bygger om hela kedjan vid varje storleksändring, vilket kompilerar om alla shaders medan fönstret dras. Bara minnesbilderna behöver bytas.
- `present()` och `readPixels()` före första `render()` visar en bild som aldrig ritats (rad 45).

### N6. `FrameContext`, `Ring` och gränsen åtta ligger i libGDX-modulen

**Var:** `client-gdx/.../render/FrameContext.java` rad 15 och 23–25; `Ring.java`; `assets/shaders/distortion.frag` rad 8; `FrameContextTest.java`.

Båda typerna är ren Java utan libGDX, med egna regler och ett eget test. Det är rimligt i W0, eftersom `client-core` inte finns. Men ritlistan ska byggas i `client-core` (W2), som inte får bero på `client-gdx`, så typerna måste flytta dit innan de fryses. `granssnitt.md` rad 16 anger i dag `client-gdx` som hemvist.

Valet av vilka åtta vågor som ritas när det finns fler är en regel och hör hemma i `client-core`. I dag kastar `FrameContext` ett fel vid den nionde.

Talet 8 står på två ställen, i Java och i shadern. **Förslag (maskinellt):** ett snabbt test som läser `distortion.frag` och jämför med `FrameContext.MAX_RINGS`, eller att Java skriver in talet i shadern vid laddning.

### N7. `PipelineDemo` är mer än fönsterstart

**Var:** `desktop/src/main/java/net/force2dev/fysix2/desktop/PipelineDemo.java` rad 21 och 54–63; `desktop/build.gradle.kts` rad 3.

Byggfilen säger att bara fönstrets uppsättning ligger i `desktop`. Demon är programmets huvudslinga och räknar ut hur en våg växer och avtar. Som prov i W0 är det i sin ordning och klassen säger själv att den ersätts i W1. Men huvudslingan bör då hamna i `client-gdx` och vågens förlopp i `client-core`, så att `desktop` blir det dokumenten säger. Talen i demon (2,5 s, 0,9, 1/18, 1/22) och glödens 0,6, som står på tre ställen, är avstämningsvärden i kod; godtagbart för ett prov som försvinner.

### N8. Mindre saker under FX_R18.11

- **`gateTest`** (`fysix.java-base.gradle.kts` rad 39–49) finns i alla moduler och kör tester märkta `slow`. Inget test är märkt så. Uppgiften är en del av den dokumenterade testordningen och bör vara kvar, men i dag kör den ingenting.
- **`fysix.gdx-module`** (rad 1–5) är samma sak som `fysix.java-base` med `java-library`. Den gör inget som har med libGDX att göra. Ge den ett innehåll (se förslaget i B4, och startflaggan för macOS som nu står i två byggfiler) eller säg i en kommentar att den bara är en märkning.
- **`java-library` i `desktop`** följer med modultypen. `desktop` är ett program och lämnar inget gränssnitt.
- **`Props`** används bara av `PropsTest`. Den är beslutad i ADR 0001 och första riktiga användning kommer i W1.
- **`sim` beror på `format` med `api`** (`sim/build.gradle.kts` rad 4), men ingen klass i `sim` använder `format`. Beroendet är planerat. `api` blir rätt först när en typ ur `format` syns i `sim.api`.

Alla poster i `gradle/libs.versions.toml` används. Kontrollerat mot byggfilerna.

### N9. Javadoc i `api`-paketen: komplett i dag, men inget kontrollerar det

Alla publika typer och metoder i `sim.api` och `format.api` har Javadoc. Kontrollerat: `javac -Xdoclint:all/protected` begränsad till de två paketen ger inga anmärkningar. Bygget kör inte den kontrollen.

**Förslag (maskinellt):** lägg `-Xdoclint:all/protected` och `-Xdoclint/package:` för `api`-paketen i `fysix.java-base`. Det går att slå på utan att ändra en rad kod.

### N10. Regler som är avstängda eller försvagade i `quick`

Ingen regel är avstängd i smyg, och koden har inga `@SuppressWarnings`. Det här är medvetna lättnader som bör vara kända:

- `failOnNoDiscoveredTests = false` gäller alla testuppgifter (`fysix.java-base.gradle.kts` rad 59). Det behövs för `gateTest`, men gör också att `test` och `renderTest` går igenom om ett filter av misstag väljer bort allt. Sätt det bara på `gateTest`.
- Ett test märkt `render` i en annan modul än `client-gdx` körs aldrig: `test` väljer bort det och bara `client-gdx` har `renderTest`. Går att kontrollera i `kravtool` eller `archtest`.
- `-Xlint:all,-processing` (rad 28) stänger av en varningsgrupp utan angivet skäl.
- `allowEmptyShould(true)` i `ArchitectureTest`, se B1.

### N11. Små avvikelser mellan dokument och kod

- **Beroendefiguren** i `moduler.md` rad 36–42 har en pil från `editor-core` upp mot `client-gdx`. Med figurens egen regel, att pilen pekar på det som används, säger den att editorn använder klienten. ADR 0002 punkt 4 säger motsatsen, och tabellen ovanför har rätt.
- **`granssnitt.md`** tar inte upp `RenderPipeline` och `WorldStage.Painter`, som är det `desktop` faktiskt använder, och inte `testkit` (`Krav`, `Props`, `ImageDiff`), som alla moduler använder.
- **Vad `testkit` och `archtest` beror på** står på tre sätt: "–" i kravspecifikationens kapitel 18, "rena moduler" i genomförandeplanen, och "–" respektive "format, sim, testkit" i `moduler.md`. Det sista stämmer med bygget.

### N12. FX_R18.18: svenska ord i koden kring kravspårningen

`@Krav`, `KravTool`, paketet `kravtool`, uppgifterna `kravCheck` och `kravGenerate`. Samma modul har posten `Requirement`, så det är blandat. Allt annat jag läst är på engelska. "Krav" fungerar som ett egennamn här, på samma sätt som `FX_R`. Antingen skrivs undantaget in (ADR 0005 använder redan `@Krav`) eller så byts namnen innan fler tester märks; i dag är det 16 märkningar i sex testfiler.

### N13. Iakttaget utanför mitt uppdrag, till `kravrevisor`

- `docs/genomforandeplan.md` rad 15 och 197 säger att W0 är klar. `docs/waves/W0/grindrapport.md` säger att vågen pågår, och tre Ska-krav i W0 har status pågår.
- Fyra krav (FX_R18.01, 18.12, 18.13, 18.22) är klara med hänvisning till en mänsklig kontroll i grindrapporten, som i dag är tre rader utan någon kontroll.
- FX_R18.01 kräver ett kommando som ger ett körbart paket. `README.md` nämner inget sådant, och planen lägger paketering i W9. Läst i `desktop/build.gradle.kts`, inte kört: `application`-pluginens paket får inte med `assets/`, och startflaggan för macOS sätts bara på `run` (rad 17–22). Antaget: paketet startar därför inte utanför repot.

## Omgranskning

Datum: 2026-11-28. Granskad commit: `4d07e82` (sju commits efter `baaa757`). Texten ovan är oförändrad.

**Omdöme: 0 Hinder. Fem av sju Brister är stängda, två är delvis kvar (B2, B3). Inget står i vägen för taggen `wave-0` från min sida, om resten av B2 förs upp som öppen punkt.**

### Vad jag kontrollerade

Kört:

- `./gradlew quick`: godkänd, 40 snabba tester. `./gradlew check`: godkänd.
- `./gradlew :client-gdx:renderTest --rerun-tasks`, eftersom `check` annars återanvände en tidigare körning: ritprovet kördes på nytt och alla tio bildtester gick igenom. Bildtid 0,64 ms. Jag har tittat på `screen.png`: rutnätet böjs runt vågen och gränssnittsmarkören ligger rak mitt på vågfronten.
- `tools/hooks/test-hooks.sh`: 34 kontroller godkända, däribland att kroken vägrar ett ändrat `api`-paket utan beslutsnotering.
- 64 små klasser utanför repot mot de byggda reglerna i `archtest`, som förra gången: de 30 gamla och 34 nya.
- Sex prov av bygget med tillfälliga init-skript: beroenden som tabellen inte tillåter, libGDX på `:sim`, ett beroende som fil, och ett beroende som läggs till sent.

Läst: alla ändrade filer i `archtest`, `build-logic`, rotbygget, `client-gdx`, `desktop` och krokarna, beslutsnoteringarna 0007 och 0008, `docs/arkitektur/`, grindrapporten och ändringarna i `CLAUDE.md`.

Inte prövat: att rotbygget stoppar en modul utan angivet slag. Det går inte att prova utan att ändra en fil; jag har läst koden (`build.gradle.kts` rad 62–66) och grindrapporten säger att det är planterat för hand.

### Bristerna

| Brist | Läge | Underlag |
|---|---|---|
| B1 Planterade fel | **Stängd** | `assertReportsEach` kräver varje planterat fel med namn (`ArchitectureTest.java` rad 74–81). Kontrollerat: en regel mot en tom import fallerar nu. Tjugo planterade fel, räknade. Se O4 om en kvarleva. |
| B2 Determinismreglerna | **Delvis kvar** | Det som är lätt att skriva av misstag är stängt. En mindre grupp går fortfarande igenom, se nedan. |
| B3 `internal`-regeln | **Delvis kvar**, förd som öppen punkt 6 | Regeln om `api` och `internal` finns och har ett planterat fel. Att klientmodulerna inte syns är kvar, se nedan. |
| B4 FX_R18.03 | **Stängd**, resten förd som öppna punkter 4 och 5 | Modulslag och beroendetabell i rotbygget; bildjämförelsen flyttad; `testkit` har bara `@Krav` kvar och omfattas av regeln mot grafikkod. Kontrollerat: `format` → `sim` och `sim` → `client-gdx` stoppas av tabellen, libGDX på `:sim` stoppas som förut. |
| B5 JaCoCo | **Stängd** | Borta ur `fysix.java-base`. |
| B6 FX_R18.25 | **Stängd**, resten förd som öppen punkt 13 | Kroken finns och är prövad. Avvikelsen i historiken står i grindrapporten. Sedan dess har ett gränssnitt ändrats en gång (`RenderPipeline` i `ff9a285`), med notering 0007 i samma commit. De äldre noteringarna är orörda. |
| B7 `api`-paket | **Stängd** | Preciserat i 0007 och `moduler.md` rad 7–18; planen rad 107 säger samma sak. |

**B2, det som är stängt.** Kontrollerat med egna klasser: klockan som metodreferens, `Date`, `Calendar.getInstance()`, `new SplittableRandom()`, `Collections.shuffle(list)`, `Set.of`, `Set.copyOf`, `Map.of`, `Map.ofEntries`, `Collectors.toSet/toMap/groupingBy`, `Hashtable`, `WeakHashMap`, `ConcurrentHashMap`, `Thread`, `ThreadLocalRandom`, `SecureRandom` och statiska fält som inte är `final` fångas alla.

Inga falska larm: `LinkedHashMap`, `LinkedHashSet`, `TreeMap`, `List.of`, `StrictMath`, `SplittableRandom(frö)`, `Collections.shuffle(list, slumpkälla)`, poster, enum, `switch` över enum, `assert`, lambda och mönster-`switch` går igenom. Det är viktigt för W1: regeln om statiska fält stör inte det kompilatorn själv lägger till.

**B2, det som fortfarande går igenom.** Kontrollerat, ett brott per klass:

| Hot | Går igenom |
|---|---|
| Klocka | `new GregorianCalendar()`, `File.lastModified()`, `ManagementFactory.getRuntimeMXBean().getUptime()` |
| Slump utan frö | `RandomGenerator.getDefault()`, `RandomGenerator.of(...)`, `RandomGeneratorFactory`, `UUID.randomUUID()`, frö taget ur `System.identityHashCode` |
| Trådar | `parallelStream()`, `stream.parallel()`, `Arrays.parallelSort` |
| Ordning | `Collectors.groupingByConcurrent`, `new Properties()`, sortering på `Object::hashCode`, `File.list()` |
| Miljö | `System.getenv`, `System.getProperty`, `Runtime.availableProcessors()`, `String.format` utan angivet språk, `WeakReference` |

Parallella strömmar är det jag skulle rätta först. Regeln mot trådar ser bara typer, och en parallell ström nämner ingen trådtyp. En flyttalssumma i en parallell ström delas upp efter antalet kärnor (antaget, ur hur JDK delar arbetet; inte mätt här), och det är just den sortens optimering någon kan tänkas göra i W4.

Noteringen 0007 säger att reglerna "ser användning, inte beteende" och nämner två saker de inte kan se. Raderna ovan är användning som reglerna skulle kunna se, så listan i 0007 är inte hela sanningen, och `CLAUDE.md` säger fortfarande att `archtest` stoppar ofröad slump och trådar utan förbehåll. Anrop genom reflektion går också igenom; det går inte att hindra och hör till granskningen.

Det mesta är en rad var i `ArchitectureRules`: paketet `java.util.random` och `UUID.randomUUID` i slumpregeln, åtkomst till `parallel`, `parallelStream` och `Arrays.parallel*` i trådregeln, `groupingByConcurrent`, `toConcurrentMap` och `Properties` i ordningsregeln, `System.identityHashCode` som förbjuden åtkomst, och `Calendar` med `isAssignableTo` i stället för exakt namn. Det sista går inte att göra för `HashMap`, eftersom `LinkedHashMap` ärver den. Vitlistan jag föreslog förra gången valdes bort; med en svartlista kommer listan att behöva fyllas på igen.

Ingen kod bryter mot något av detta, eftersom `sim` saknar implementation. Därför räknar jag resten som något som ska stå bland de öppna punkterna och rättas i W1:s första commit i `sim`, inte som ett hinder för W0. I dag står det bara här.

**B3, det som är kvar.** `ArchitectureTest` importerar `sim`, `format` och `testkit` (rad 33). Öppen punkt 6 beskriver luckan som att libGDX-modulerna "hålls tunna" efter bedömning. Den lucka jag pekade på är en annan: att en modul utanför `sim` använder `sim.internal`, vilket är det som gör FX_R05.15 sant. Det gäller dessutom de rena modulerna `session` och `client-core` i W1, som måste läggas till för hand i både importen och `GAME_MODULES`. Punkten bör säga att regeln ska nå varje modul som beror på `sim` innan den första sådana modulen skapas. Beroendetabellen hjälper inte här: den styr vilka moduler som får anges, inte vilka paket i dem som används.

### De nya delarna

**O1. Beroendetabellen skiljer inte på test och produktion.** `build.gradle.kts` rad 47–56 och 71–79. Kontrollerat: `:sim` med `implementation(project(":testkit"))` går igenom, eftersom `:testkit` står i raden för `:sim`. `moduler.md` rad 50 säger att `testkit` bara används i tester. Förslag: två mängder per modul, eller en regel att verktygsmoduler bara får stå i testkonfigurationer.

**O2. Tabellen stoppar misstag, inte uppsåt.** Kontrollen körs när modulen är färdigläst. Kontrollerat: ett beroende som läggs till senare, och ett som anges som fil, går igenom. Det är samma slags skydd som spärren mot `--no-verify` och räcker för sitt syfte; det bör stå i 0008.

**O3. Tabellen och `moduler.md` säger samma sak i dag.** Jämfört rad för rad för alla sju moduler. Inget kontrollerar att de fortsätter göra det. Planens tabell (rad 91–94) anger fortfarande målbilden för `sim`, `testkit` och `archtest`, vilket är i sin ordning men bör sägas.

**O4. `allowEmptyShould(true)` behövs inte.** `ArchitectureTest.java` rad 66. Skälet som angavs, att inga `internal`-paket finns, stämmer inte med vad flaggan gör: den gäller urvalet av klasser som granskas, och det är inte tomt. Kontrollerat: regeln går igenom utan flaggan för både `sim` och `format`. Ta bort den, så finns ingen lättnad kvar i `archtest`.

**O5. Det egna villkoret i `ArchitectureRules`** (rad 154–180) är rätt tänkt: det går igenom alla åtkomster, alltså anrop, metodreferenser, konstruktorer och fält, och alla direkta beroenden. Två saker att känna till:

- `toMap` och `groupingBy` förbjuds även när de får en `LinkedHashMap` att fylla, vilket ger stabil ordning. Det är strängare än nödvändigt men enkelt, och bör stå i `CLAUDE.md` så att ingen letar efter felet.
- `noMutableStaticState` fallerar med "failed to check any classes" för en spelmodul utan statiska fält. Det drabbar den första commiten i en ny modul.

Av förbuden saknar `Calendar`, `Timer`, `copyOf`, `ofEntries`, `toMap` och `groupingBy` egna planterade fel. De delar villkor med sådana som har det, så jag räknar inte det som en brist.

**O6. `RenderPipeline.standard` och `present`.** Båda är tunn adapterkod. `present` sätter vyn, kopierar bilden och anropar sedan gränssnittet, så ordningen följer av koden och inte av en kommentar som förut. Testet jämför varje bildpunkt utanför markören med kedjans bild och kräver ren markörfärg innanför. Tre småsaker:

- Glödens styrka 0,6 står på tre ställen (`PipelineDemo.java` rad 35, `RenderProbe.java` rad 106 och 190). Programmet och testerna går genom samma kedja men med var sitt tal; ändras programmets tal testas det gamla.
- `Shaders.fullscreenPass` lägger `#define MAX_RINGS` först i varje fragmentshader, även glödens. En shader som börjar med `#version` skulle sluta kompilera, eftersom den raden måste stå först.
- `standard` skapar tre steg i en lista. Kastar det andra eller tredje läcker de tidigare. Det ryms i öppen punkt 2.

**O7. Javadoc.** `-Xdoclint:all/protected` gäller nu all produktionskod (`fysix.java-base.gradle.kts` rad 33), vilket är mer än jag föreslog. N9 är stängd.

**O8. `failOnNoDiscoveredTests = false` är kvar** (rad 49) för alla testuppgifter. Skälet var `gateTest`, som är borttagen. Antaget, inte prövat: raden kan tas bort utan att något fallerar, och då stoppas ett filter som av misstag väljer bort allt.

### FX_R18.11

Det jag pekade ut är borta: JaCoCo, `gateTest`, `Props`, `sim`:s beroende på `format`, och `application` i `kravtool`. Alla poster i `gradle/libs.versions.toml` används, och varje beroende på `testkit` motsvaras av en `@Krav` i modulens tester. Kontrollerat med sökning. `fysix.gdx-module` har nu en uppgift, eftersom rotbygget kräver ett angivet slag.

Jag hittar inget oanvänt som bör hindra att kravet är klart. En sak bör sägas rakt ut: `FormatVersion` och typerna i `sim.api` används bara av sina egna tester, precis som `Props` gjorde. De är vågens uttalade leverans, ett skelett att bygga på, och jag anmärkte inte på dem förra gången. Men 0008 och `CLAUDE.md` säger nu "inget i förväg" utan undantag. Skriv in undantaget, annars säger regeln en sak och repot en annan.

Mindre: `java-library` läggs på alla moduler men bara `client-gdx` använder `api(...)`.

### Dokumenten

0007, 0008 och `docs/arkitektur/` stämmer med koden på de punkter jag kunnat pröva: nio regler, tjugo planterade fel, modulslagen, tabellen, bildjämförelsens plats, `standard`, `present` och `MAX_RINGS`. Avvikelser:

- 0007 "Att avgöra före frysning" tar upp fem av frågorna i N1 och N2. Kvar bara i den här rapporten: antalet spelarplatser, att `view()` är levande, vad `stateHash()` lovar mellan plattformar, att oföränderligheten i `TickInput` är ytlig, tecknet på `turn`, okända knappbitar, och att `package-info.java` i `sim.api` kallar `EventSink` enda vägen ut. Gå igenom N1 och N2 här när `sim.api` fryses.
- Beroendefiguren i `moduler.md` rad 45–51 har kvar pilen från `editor-core` mot `client-gdx` (N11).
- `fysix.pure-module` rad 1 säger fortfarande att grafik och ljud inte finns på klassvägen.
- Grindrapporten rad 23 anger 3 klara krav; `kravCheck` säger 9 efter underskriften. Rad 75 och öppen punkt 12 säger att jag inte sett rättningarna; det gäller inte längre.

N3, N7, N10 (utom O8), N12 och N13 är som förut eller hör till `kravrevisor`. FX_R18.18 är ett Bör-krav med status pågår och hindrar inte grinden.

### Taggen

Inget Hinder. För min del kan `wave-0` sättas när:

1. resten av B2 står som öppen punkt i grindrapporten, eller är rättad;
2. öppen punkt 6 säger vad som ska göras och när (se B3).

Båda är text i grindrapporten och ändrar ingen kod. `kravrevisor` granskar om samtidigt; `docs/waves/W0/krav.md` ändrades under min körning och jag har inte läst den.
