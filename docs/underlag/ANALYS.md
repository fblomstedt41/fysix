# Analys av katalogen fysix-26

Datum: 2026-11-28. Omfattar hela `fysix-26/`: de tre projektkopiorna, dokumentationen, byggfilerna och git-historiken.

## Sammanfattning

Katalogen innehåller ett Java-spel (Fysix, en 2D-rymdskjutare med egen fysikmotor) i tre generationer: originalet från 2007–2010, en ögonblicksbild från december 2025 och den aktiva versionen. Bara `fysix/` är levande kod; resten är historik och dubbletter som står för 64 av katalogens 68 MB.

Den aktiva versionen bygger utan fel, men den är längre från ett spelbart spel än dokumentationen säger:

- **Det finns ingen motståndare.** Spelet skapar exakt en spelare, och skott kan inte träffa den som sköt. Poäng, kills, seger och game over går därför aldrig att nå.
- **Sex buggar är bekräftade genom körning** mot den kompilerade koden, bland annat att skölden aldrig laddas om, att månen slungas ut ur banan inom en sekund och att skeppet fastnar i väggar.
- **Dokumentationen beskriver funktioner som inte finns eller inte fungerar**: objektpooler, loggning, TV-effekt, miljözoner, zoomtangenter.
- **`mvn clean package` ger inte den körbara jar-fil** som körinstruktionerna utgår från.

Fysikmotorn går att köra utan grafik, så felen ovan kan låsas fast med enhetstester. Det finns inga tester i dag.

Jag har inte startat spelet grafiskt (det tar över hela skärmen i exklusivt fullskärmsläge). Allt som står som "bekräftat" är kört i en testkörning utan grafik; övrigt är märkt som kodläsning.

## Vad katalogen innehåller

| Katalog | Storlek | Vad det är | Status |
|---|---|---|---|
| `fysix/` | 3,9 MB | Aktiv version. 63 Java-filer, ca 6 500 rader. Git-repo, gren `feature/shock-wave`, 15 commits, senaste 2025-12-29, i synk med `origin`. | Levande |
| `fysix-20251228/` | 3,3 MB | Klon på `master` med 49 ocommittade ändringar. Arbetskatalogen är identisk med commit `e0452b2` i `fysix/` (bara `COPYING.txt` och den ignorerade `sound/` skiljer). | Dubblett, kan tas bort |
| `fysix-org/` | 61 MB | Originalet: 29 Java-filer, ca 2 200 rader, Maven-anpassat 2023. Inget git-repo. | Historik |
| `fysix-org/bck/` | 58 MB | Gamla SVN-arbetskopior och varianter: 601 Java-filer, 266 `.svn`-kataloger, 1 208 `svn-base`-filer, samma foton i sju kopior. | Arkiv |
| `.github/modernize/java-upgrade/` | 12 KB | Hook-skript som loggar terminalanrop till JSONL. Skapade 2026-11-28 och ser ut att komma från ett verktyg för Java-uppgradering. | Verktygsrester |

Rotkatalogen är inget git-repo och har ingen README som förklarar hur delarna hänger ihop.

`fysix-org/bck/` är värd att känna till innan den arkiveras. Där finns en gren för JBox2D-migrering, en äldre motor (`net.sf.fysix`) med värld, planet och spelarhantering, nivåer i XML och originalets dokument. Enligt `Fysix_README.txt` hade version 0.1.1 från 2010 två spelare och delad skärm. Inget av det finns i den aktiva koden.

`fysix-org/README.txt` är korrupt (binärt skräp). Originalets `pom.xml` kräver lokalt installerade jar-filer och koden importerar `sun.audio.*`, som togs bort i JDK 9. Jag har inte provbyggt det.

## Den aktiva versionen

Java 17, Maven, AWT i fullskärm, egen fysikmotor. Källhänvisningarna nedan avser `fysix/src/main/java/net/force2dev/fysix/`.

| Paket | Rader | Innehåll |
|---|---|---|
| (rot) | 874 | `FysixMain` (665 rader, varav en `main`-metod på 610), `Renderer`, `InputManager` |
| `engine` | 608 | Fysikmotor: gravitation, integration, SAT-kollision mellan polygoner |
| `game` | 946 | Spelare, hälsa, poäng, projektiler, väggkollision, speltillstånd |
| `level` | 734 | Nivåmodell samt JSON-läsning och JSON-skrivning |
| `effects` | 779 | Partiklar, chockvågor, skärmskak |
| `ui` | 494 | HUD, huvudmeny, inställningsmeny |
| `communication` | 811 | TCP och multicast-UDP från originalet. Inte kopplat till spelet. |
| `camera`, `sound`, `equipment`, `physics`, `util` | 1 243 | Autozoom, ljud, vapen och sköld, spatial hash, pooler |

Banan `levels/default_arena.json` är 5400 × 5400 pixlar. En ringformad mittvägg omger en planet, med en öppning nedtill, och en ytterram har kilformade utsprång.

### Vad spelet gör i dag (enligt koden)

Meny med W/S och Enter, ett skepp som roterar, gasar och skjuter, planetgravitation, väggar som skadar, död och återuppståndelse efter tre sekunder, partiklar och chockvågor, autozoom samt genererad bakgrundsmusik. Det går att flyga runt och skjuta på väggar. Det finns inget mål och inget sätt att vinna eller förlora.

## Bekräftade buggar

Körda utan grafik mot klasserna byggda från `fysix/src`, med 60 steg per sekund och samma anropsordning som i `FysixMain`.

| # | Bugg | Vad körningen visade | Var |
|---|---|---|---|
| 1 | Skölden laddas aldrig om | Efter 20 i skada och 10 s uppdateringar på 16 ms: 30/50. Med steg på 1 000 ms: 50/50. Påfyllnaden per bildruta (0,08) trunkeras till heltal. | [Shield.java:60](fysix/src/main/java/net/force2dev/fysix/equipment/Shield.java#L60) |
| 2 | Månen går inte i bana | Starthastigheten sätts till en tiondel av banhastigheten (65 i stället för 654 px/s). Månen är inne i planeten efter 0,25 s, slungas ut i 10 656 px/s, passerar gravitationens räckvidd efter 0,57 s och kommer aldrig tillbaka. Med full hastighet håller den sig inom 182–193 px i 600 s. | [FysixMain.java:171](fysix/src/main/java/net/force2dev/fysix/FysixMain.java#L171) |
| 3 | Reservbanan är ospelbar | Ramväggen är en fylld rektangel över hela banan, så startpunkten (200, 200) räknas som inne i väggen. Reservbanan används när `levels/default_arena.json` inte hittas, och sökvägen är relativ till arbetskatalogen. | [LevelHandler.java:45](fysix/src/main/java/net/force2dev/fysix/level/LevelHandler.java#L45) |
| 4 | Skeppet fastnar i väggar | Studsen vänder hastigheten och halverar den, men flyttar inte ut skeppet. Vid 100 px/s satt skeppet kvar i väggen resten av körningen (27 s) med hastighet noll. Vid 300 px/s studsade det mot första väggen och fastnade i nästa. Med gas rakt ut tog det 2 s att komma loss. | [WallCollisionHandler.java:109](fysix/src/main/java/net/force2dev/fysix/game/WallCollisionHandler.java#L109) |
| 5 | Ytterramen går att flyga igenom | Ramen är 2 px tjock på de raka sträckorna, och bara skeppets mittpunkt testas. Ett skepp som studsat i 200 px/s (3,3 px per bildruta) passerade rakt igenom och lämnade banan. | [default_arena.json](fysix/levels/default_arena.json), [WallCollisionHandler.java:70](fysix/src/main/java/net/force2dev/fysix/game/WallCollisionHandler.java#L70) |
| 6 | Spatial hash missar grannceller | Två överlappande objekt 2 px isär, på var sin sida om en cellgräns: SAT-testet säger kollision, hashen ger noll kandidatpar. | [SpatialHash.java:114](fysix/src/main/java/net/force2dev/fysix/physics/SpatialHash.java#L114) |

Förklaring till nr 4: om skeppet tränger in mer än ett halvt bildrutesteg är det kvar i väggen nästa bildruta, hastigheten vänds då inåt igen, och så vidare tills den är noll. Det drabbar ungefär varannan vinkelrät träff.

Nr 6 påverkar inte spelet i dag. Hashen används bara vid fler än tio objekt, och resultatet av kollisionstestet byter bara en färg som ingen ritar.

## Fynd från kodläsning (inte körda)

**Spellogik**

- Ingen motståndare. `startGame` skapar en enda spelare ([GameManager.java:56](fysix/src/main/java/net/force2dev/fysix/game/GameManager.java#L56)) och projektiler hoppar över sin ägare ([ProjectileManager.java:84](fysix/src/main/java/net/force2dev/fysix/game/ProjectileManager.java#L84)). `VICTORY` kräver tio kills och `gameOver()` anropas aldrig.
- Planeten har ingen yta. Kollision mellan objekt sätter bara en felsökningsfärg ([FysixEngine.java:189](fysix/src/main/java/net/force2dev/fysix/engine/FysixEngine.java#L189)). Skeppet kan flyga genom planeten och slungas då ut på samma sätt som månen i bugg 2. Vid planetytan är gravitationen 8 000 px/s², mot skeppets dragkraft på 120.
- Skölden töms på tre bildrutor vid väggkontakt. Osårbarheten på en sekund börjar först när hälsan tar skada ([Player.java:83](fysix/src/main/java/net/force2dev/fysix/game/Player.java#L83)), så skölden tar 20 i skada per bildruta. Kommentaren utlovar skydd efter återuppståndelse, men `reset()` nollställer tidsstämpeln, så det skyddet finns inte.
- En ny chockvåg skapas varje bildruta under väggkontakt ([FysixMain.java:450](fysix/src/main/java/net/force2dev/fysix/FysixMain.java#L450)). Ett skepp som fastnat (bugg 4) ger 60 nya per sekund, och varje våg lever 2–4 s.
- Träffstatistiken bokförs på den som blir träffad i stället för på skytten ([ProjectileManager.java:99](fysix/src/main/java/net/force2dev/fysix/game/ProjectileManager.java#L99)).
- Luftmotståndet multipliceras in per bildruta, inte per sekund ([FysixEngine.java:167](fysix/src/main/java/net/force2dev/fysix/engine/FysixEngine.java#L167)). Det märks inte i dag eftersom banan har värdet 1,0.

**Tangenter och menyer**

- Paus växlar varje bildruta så länge P hålls nere ([FysixMain.java:255](fysix/src/main/java/net/force2dev/fysix/FysixMain.java#L255)). Menytangenterna har kantdetektering, paus har det inte.
- Esc avslutar alltid programmet ([FysixMain.java:251](fysix/src/main/java/net/force2dev/fysix/FysixMain.java#L251)). "Esc tillbaka till huvudmenyn" i inställningarna nås därför aldrig.
- Menyerna säger "Use UP/DOWN to navigate", men tangenterna är W och S. Pil upp och pil ned är skjut och gas.
- F3 (TV-effekt) slår sönder bilden. `janalogtv` är ersatt med tomma klasser som ger en bildbuffert på 1 × 1 pixel, och steget som skulle rita ut den är avstängt ([Renderer.java:135](fysix/src/main/java/net/force2dev/fysix/Renderer.java#L135)).
- F1 och F2 (zoom) är mappade, men koden är bortkommenterad. "Auto Zoom" i inställningarna läses aldrig av.

**Ljud**

- Varje ljudeffekt öppnar en ny `Clip` som aldrig stängs ([PlaySound.java:42](fysix/src/main/java/net/force2dev/fysix/sound/PlaySound.java#L42)), och det sker i spelslingan. Vid eldgivning blir det upp till tio per sekund. Alla undantag sväljs tyst, så ljudet kan dö utan spår.
- `thrust()` är tom. Filen `sound/thrust.au` används inte.

**Död kod och oanvända beroenden**

- Beroenden utan en enda import: JBox2D, SLF4J, Logback och JUnit. Koden har 37 anrop till `System.out` och `printStackTrace` i stället för loggning.
- Klasser som aldrig används av spelet: hela `communication` (811 rader), `equipment/Engine`, `ObjectPool`, `Vector2dPool`, `LevelSaver`, `FysixEvent`.
- Nivåfält som läses in men ignoreras: `zones`, `friction`, `gravityX`, `gravityY`, `affectRadius`, `collisionType`, `spawnType`, `backgroundType`. Gravitationens räckvidd är hårdkodad efter massa (2 500 eller 77 px).
- `bin/*.bat` pekar på `lib/fysix.jar`, klassen `fysix.FysixMain` och Java 8. `Manifest.txt` är från 2010.
- Kompilatorn ger 42 varningar med `-Xlint:all`: 20 råtyper, 8 okontrollerade, 5 om API som ska tas bort (`new Integer`), 5 föråldrade och 4 onödiga typomvandlingar.

## Dokumentationen jämfört med koden

`fysix/doc/` har 30 filer och ca 4 350 rader, mot 6 500 rader kod. Många ser ut att vara arbetsanteckningar från enskilda ändringar (tre om gravitation, tre om autozoom, tre om prestanda), och de säger emot varandra. `README_START.md` säger till exempel att huvudmenyn saknas, medan `CHANGELOG.md` säger att den är klar.

| Dokumentet säger | Koden gör |
|---|---|
| Sköld med automatisk omladdning | Laddas aldrig om vid 60 bildrutor per sekund (bugg 1) |
| Projektiler träffar spelare; poäng, seger, game over | Går inte att nå med en enda spelare |
| Object pooling | Klasserna finns men används inte |
| Loggning med SLF4J/Logback | Bara beroenden, inga anrop |
| Spatial partitioning, O(n) | Aktiv först vid fler än tio objekt, missar grannceller, resultatet används inte |
| TV-effekt med F3 | Tomma klasser, bilden går sönder |
| Zoom med F1 och F2 | Bortkommenterat |
| Motorljud | Tom metod |
| Miljözoner | Läses in, tillämpas aldrig |
| Fixed timestep | Variabelt tidssteg med tak på 0,25 s |
| `MOON_ORBIT.md`: G = 0,0001 och v ≈ 0,9 px/s | G = 50 och v = 65 px/s |
| `RUN.md`: reservbanan "fungerar ändå" | Ospelbar (bugg 3) |
| `FEATURES_SUMMARY.md`: "Mycket Mogen!"; `KODANALYS.md`: betyg B+ | Se ovan |

## Bygge och körning

- `mvn -o clean package` går igenom med JDK 24 och Maven 3.9.11, men ger bara `fysix-1.0-SNAPSHOT.jar` (119 KB). Assembly-pluginet ligger enbart under `<pluginManagement>` i [pom.xml](fysix/pom.xml#L59) och körs därför aldrig. `RUN.md` och `README_START.md` säger att samma kommando ger `jar-with-dependencies`.
- Den jar-fil som ligger i `fysix/target/` (2025-12-29 00:50, samma minut som de senaste källändringarna) måste alltså vara byggd på annat sätt, till exempel med `mvn compile assembly:single`.
- Det finns ingen `src/test`.
- Spelet måste startas från `fysix/` för att hitta `levels/`. Annars laddas reservbanan.
- `RUN.md` hänvisar till `/Users/fredrikblomstedt/development/fysix`, som inte är den här katalogens sökväg.
- `.DS_Store` är incheckad på två ställen, och `.gitignore` utesluter `/sound/`.

## Rekommenderad ordning

1. **Laga det som gör banan ospelbar.** Väggstudsen ska flytta ut skeppet och testa mot väggsegment i stället för en punkt (bugg 4 och 5). Ge planeten kollision. Ta bort divisionen med tio i månens hastighet. Räkna sköldens påfyllnad med decimaler. Rätta reservbanan eller läs banan från classpath.
2. **Lås fast det med tester.** Motorn, skölden och väggkollisionen går att köra utan grafik, och JUnit finns redan i `pom.xml`. De sex körningarna ovan är färdiga testfall.
3. **Bestäm vad spelet är.** En bot eller en andra spelare är det som gör poäng, vapen, seger och game over meningsfulla. Originalet hade två spelare på delad skärm.
4. **Rätta bygget.** Flytta assembly-pluginet till `<build><plugins>`, ta bort de oanvända beroendena och uppdatera `RUN.md`.
5. **Ta bort eller laga halvfärdigt.** F3, F1/F2, inställningen för autozoom, pauskantdetektering, Esc i inställningarna, menytexterna och ljudklippen som aldrig stängs.
6. **Ersätt dokumenthögen med en README** som beskriver vad som faktiskt fungerar. Behåll de gamla specifikationerna som historik.
7. **Städa katalogen.** Ta bort `fysix-20251228/` (allt finns i commit `e0452b2`). Packa ihop `fysix-org/bck/` till ett arkiv eller rensa `.svn` och fotodubbletterna.
8. **Dela upp `FysixMain` sist.** Det blir enklare och säkrare när testerna finns.

## Hur analysen gjordes

- Läste all källkod i `fysix/`, jämförde med `fysix-20251228/` och `fysix-org/` med `diff`, och läste byggfilerna, nivåfilen och dokumenten i `fysix/doc/`.
- Byggde en kopia av `fysix/` i en tillfällig katalog, så `fysix/target/` är orörd.
- Skrev ett litet testprogram som kör motorn, skölden, nivåladdningen och väggkollisionen utan grafik. Två första försök med väggtestet startade av misstag inne i en vägg; siffrorna i tabellen kommer från körningen med kontrollerad startpunkt i fritt utrymme.
- Jämförde `fysix-20251228/` mot `git archive e0452b2` från `fysix/`.

Inte gjort: spelet har inte körts med grafik, ljud eller tangentbord. `fysix-org/` har inte byggts, och de 601 Java-filerna i `fysix-org/bck/` är bara översiktligt inventerade.
