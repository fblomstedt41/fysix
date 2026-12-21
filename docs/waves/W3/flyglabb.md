# Flyglabb-domarens rapport, W3

Datum: 2026-11-30. Granskad commit: `1ae9850`. `sim`, `format`, `lab`, `ai`, banorna och datafilerna är där desamma som i `6509662`, som jag körde labbet mot. Jämförelsen med W2 är gjord mot `aa7af21`. Dator: Apple M1, macOS.
Skriven av granskningsagenten `flyglabb-domare`. Jag har inte ändrat kod, tester, krav eller datafiler. Det enda jag har skrivit i repot är den här filen.

Medan jag skrev rapporten hade någon annan ändringar i arbetskopian som inte var committade, bland annat i `sim` (`World`, `SlingPassages`, `Rules` och tre testklasser). De är inte mina, och jag har inte granskat dem. Allt nedan gäller `1ae9850`.

**Utfall: 1 Hinder, 4 Brister, 12 Noteringar.**

**Grinden kan inte passeras från min sida.** Hindret är H1. När ett skepp trycker ett annat står båda stilla i rymden medan farten växer. Två jagare som trycker i tre sekunder har flyttat sig 0,81 e men har 300 e/s, och när den ena släpper flyger den iväg i 300 e/s. Bredvid en planet svävar paret utan att falla. Det har ingen labbscen, inget test och ingen botmatch fångat, men två människor som spelar mot varandra råkar ut för det. Den mänskliga kontrollen i grinden är just två personer som spelar tio matcher. Rättningen är liten (se H1).

Resten håller. Rörelsemängd och energi i krockar mellan skepp stämmer på tolv decimaler. Inget skepp och inget skott tunnlar. Banprognosen är exakt också med jämn gravitation, gravitationsfaktor och månar. Labbets skepp rör sig steg för steg som i W2.

Jag kan inte se fönstret, höra ljudet eller avgöra om en duell är rolig.

## 1. Så gjordes granskningen

| Vad | Hur |
|---|---|
| `./gradlew labb` | Kört två gånger, den andra med `--rerun-tasks`. Rapporten och `matvarden.csv` lästa och jämförda |
| Läst | Hela `World`, `Combat`, `Shots`, `ShipCollisions`, `Respawns`, `Duel`, `Abilities`, `Rules`, `Gravity`, `SpeedLimits`, `Landing`, `Ships`, `Geometry`, `Prediction`, `Bodies`, `SlingPassages`, `Mover`. Spawnkontrollen i `LevelRules`. `DamageTest` och testnamnen i `CollisionTest`, `RespawnTest`, `AbilityTest`, `CannonTest`, `MatchTest`, `GravityTest` och `PredictionTest`, plus `TestWorlds`. `docs/adr/0021`–`0025` och `0028`. Kapitel 21. FX_R02.08–02.10, 04.10, 04.15, 04.18–04.20, 04.28, 05.03, 05.11, 05.12, 06.04.09–10, 06.05 och 06.06 i `krav.yaml`. De tre duellbanorna och data­filerna |
| Egna körningar | Femton program utanför repot, körda mot de byggda klasserna (C1–C13, B1, LabMotion). W2-versionen av `sim`, `format` och `lab` byggde jag för sig ur `git archive aa7af21`. 180 botmatcher på de tre banorna med de medföljande reglerna, och ett prov med fyra skepp och slumpade reglage i en liten låda med planet och måne (2 regler × 6 frön × 5 min, med och utan skada) |

Orden betyder samma sak som förut. **Kört** har jag kört själv. **Läst** har jag läst i koden. **Räknat** har jag räknat för hand. **Antaget** är antaget.

## 2. Mätt mot väntat

### Labbet och kapitel 21:s riktvärden

| Punkt | Mätt | Väntat | Avvikelse |
|---|---|---|---|
| Tillståndssumma, två körningar | `0xddcbadfd2ac719dc` båda gångerna | samma | ingen. `matvarden.csv` skiljer sig bara på stegtiderna |
| Utfall | 29 av 29 krav, 5 av 5 riktvärden | – | – |
| Labbets skeppsrörelse mot W2 (`aa7af21`), labbets manus i 120 s | Samma x, y, fart, nos och landat i alla 14 400 steg, och samma 15 händelser (kört, LabMotion) | oförändrad (`0023`) | ingen |
| Labbets tillståndssumma W2 → W3 | `0xa7557bfa3670c6d4` → `0xddcbadfd2ac719dc` (båda körda) | ny, eftersom avstämningsvärden har lagts till (`0023`) | som beslutat |
| Sväng vid halva flykthastigheten | 80,05° | cirka 85° | −6 %, inom |
| Sväng vid hela flykthastigheten | 38,00° | cirka 40° | −5 %, inom |
| Största fartvinst förbi månen | 66,17 e/s | högst 240 | inom |
| Förbi en stillastående kropp | 2,9·10⁻⁷ och 9,9·10⁻⁷ e/s | 0 | ingen |
| Cirkelbana på två ytradier, tio minuter | 599,5–600,5 e | inom 5 % | inom |
| Dragningen | högst ytgravitationen, och 0 vid räckvidden | – | inom |
| En kanonträff ändrar en jagares fart | 0,0000 e/s. Ingen rekyl heller (kört, C13) | drygt 2 e/s | Hela skillnaden. Att skott ger rörelsemängd är FX_R05.03, som hör till W4. Med de byggda värdena blir knuffen 0,05 · 600 / 11 = 2,7 e/s (räknat), så kravet kan nås |
| Stegtid med 200 kroppar | Labbet: 0,87 och 0,94 ms. Mina körningar av labbets scen, W2 och W3 omväxlande: 0,39–0,43 ms för båda | W2: 0,53 | Ingen försämring. Labbets tal beror på hur belastad datorn är (N12) |

### W3:s fysik

| Punkt | Mätt (kört om inget annat står) | Väntat | Avvikelse |
|---|---|---|---|
| Rörelsemängd i en krock mellan skepp, 200 krockar (mitt på eller med förskjutning upp till 11,99 e, massa 11/11 och 11/31, mötesfart 2–1 600 e/s) | Relativt fel högst 1,9·10⁻¹² | bevarad | ingen |
| Energiförlust | Lika med (1 − 0,5²) · ½ μ vₙ² på 5·10⁻¹⁶ när. Farten längs ytan ändras högst 2·10⁻¹³ | samma | ingen |
| Farten längs normalen efter krocken | −0,500 gånger farten före | −0,5 | ingen |
| Skepp genom skepp | 0 av 200, också i 1 600 e/s mötesfart | 0 | ingen |
| **Ett skepp som trycker ett annat i 3 s** | **Det tryckta har flyttat sig 0,81 e och har farten 300 e/s** | **450 e och 300 e/s (räknat)** | **H1** |
| Skepp inne i en kropp efter ett steg | 0,955 e, när en krock mellan skepp och en studs mot en måne sker i samma steg | högst 10⁻⁶ (labbets gräns) | B1 |
| Skepp som tunnlar genom en vägg | 0 i lådprovet. Djupast −0,001 e | 0 | ingen |
| Skott som passerar ett skepp i 1 500 e/s | 0 av 200 korsningar | 0 | ingen |
| Skott kvar i en kropp, en vägg eller ett skepp de kan träffa, efter ett steg | 0 i lådprovet. Närmast en kropp −0,0004 e | 0 | ingen |
| Skott framåt från ett skepp i 1 500 e/s (Klassisk) | Farten mot skeppet är 0. 15 av 18 skott träffar det egna skeppet och förstör det | 600 e/s bort från skeppet | B3 |
| Skott framåt i 1 200 e/s | 300 e/s mot skeppet | 600 | B3 |
| Landningsgräns och skadetröskel | 60 och 80 e/s. Landning kostar inget | – | ingen |
| Väggkrock som förstör en jagare | från 380 e/s (räknat). I 450 e/s, Moderns tak: förstörd (kört) | Kapitel 21 (0,2 per e/s, 200 poäng): från 1 080 e/s | B4 |
| Mötesfart där två jagare förstör varandra | 442 e/s (kört). 430 (räknat) | – | – |
| Mötesfart 300 e/s | Hela skölden och 18,3 skrov | `0023`: "halv sköld och lite skrov" | N7 |
| Skyddat skepp som rör en dödlig vägg | Landar och lever i 20 s. Utan skydd: förstört | förstört vid varje kontakt (`0023`) | B2 |
| Efterbrännare i 450 e/s, Modern, fri rymd | +0 e/s, kostar 10 bränsle | taket gäller stöten (`0025`) | som beslutat (N5) |
| Efterbrännare under taket | +100 e/s per stöt (200 i stället för 100 efter 0,5 s) | dubbel kraft i 0,5 s | ingen |
| Broms över en planet i 60 s | Flyttat 0,0000 e, använt 0 bränsle | – | N5 |
| Banprognos med motorn av: Grottan med faktor 0,5, 1 och 2, Månringen med faktor 1 och 2, Tvillingarna | Fel 0,00 e i 326–2 400 punkter per fall | 0 | ingen |
| Fritt fall i jämn gravitation 40 e/s², Modern | Gränsfart 570 e/s (utan tak: 1 014 för samma fallhöjd) | inget sagt | N8 |
| Gravitationsfaktor 0, full gas förbi en kropp | 877 e/s ut ur fältet | 450 | N9 |
| Grottan, skepp som lämnas orört | Modern: −22,3 sköld efter 3,11 s. Klassisk: förstört efter 3,11 s, alla tre liv borta efter 13,3 s | – | N2 |
| Skyddat skepp som rammar ett annat i 235 e/s | Offret tappar 39,6 sköld, rammaren ingenting | "båda skadas lika" (`0023`) | N3 |
| Vrak efter en krock | Står still, men vyn ger farten −225 e/s | stilla (`0023`) | N6 |
| Slungbonus i steget där skeppet kommer tillbaka | 5·10⁻⁵ e/s, 5,3° | ingen | N10, samma som telemetrins B1 |
| En måne sveper förbi ett skepp på en vägg eller planet (W2 N14 och N15) | 120 e/s: ingen skada. 209 e/s: högst 22 sköld. 13–482 krockar och upp till ett `Crushed` per passage | – | N11 |

## 3. Hinder

### H1. Ett skepp som trycker ett annat står still medan farten växer

**Var.** `ShipCollisions.collide`, `ShipCollisions.java` rad 50–58 och 80–90. Kontakten söks längs skeppens raka vägar i steget. Båda flyttas sedan tillbaka dit de var vid kontakten (`place`, rad 89–90 och 107–112). Rör de redan varandra när steget börjar, ger `Geometry.pathReachesCircle` tiden 0 (rad 66–68). Då flyttas båda tillbaka till där de började, och hela stegets rörelse stryks. Men stöten ändrar bara skillnaden i deras fart (rad 75–79). Den gemensamma farten finns kvar och växer av motor och gravitation.

**Vad (kört, C4 och C5).** Så länge något pressar ihop skeppen, till exempel motorn eller en skillnad i dragning, står paret stilla. Farten fortsätter att växa.

Ett fall som går att köra om:

- Modern (`TestWorlds.modern()`) och två jagare (`TestWorlds.fighter()`).
- Bana 1 000 000 × 1 000 000 utan kroppar och väggar.
- Startpunkterna (100 000; 500 000) och (99 987,5; 500 000), båda med nosen 0°.
- Plats 0 utan reglage. Plats 1 med full gas, `PlayerInput(0, 1, 0, NaN)`, i 360 steg.

| Tid | Det tryckta skeppet har flyttat sig | Dess fart | `ShipsCollided` |
|---|---|---|---|
| 1 s | 0,81 e | 100,3 e/s | 106 |
| 2 s | 0,81 e | 200,3 e/s | 226 |
| 3 s | 0,81 e | 300,3 e/s | 346 |
| Plats 1 släpper gasen; sekunden efter | 300,3 e | 300,3 e/s | – |

Väntat (räknat): paret väger 22 och motorn ger 2 200. Det ger 100 e/s², alltså 300 e/s och 450 e efter 3 s. Farten och rörelsemängden blir rätt, men platsen ändras inte.

Fler fall, alla körda:

- **Bredvid en planet** (radie 300, ytgravitation 80), 200 e över ytan, där plats 1 trycker plats 0 åt sidan. Paret svävar 199,66 e över ytan i 2 s, medan farten mot planeten växer till 55,9 e/s. Fritt fall därifrån hade gett 179 e/s mot ytan. Farten kommer alltså utan att skeppen faller. Det är energi ur ingenting, och skeppen får den när de släpper varandra.
- **Två skepp i 300 e/s, där det bakre gasar** i 2 s: de kommer 254 e. Väntat är cirka 750.
- **Det tunga skeppet (massa 31) trycker en jagare** i 3 s: 1,9 e i stället för 236, och farten 157 e/s.
- **I lådprovet med fyra skepp** (seed 6, Modern utan skada) stod två skepp på samma plats i flera steg, i 190 respektive 140 e/s.
- **I 180 botmatcher** hände det aldrig. Botarna trycker inte varandra.

**Varför det spelar roll.**

- Det bryter mot FX_R04.02, där läget följer av farten, och mot FX_R04.20, som säger att krockar löses med rörelsemängd och massa, så att det lätta rubbas mer än det tunga. Här rubbas inget av skeppen.
- Det syns, och det är ett vanligt drag i en duell: att stöta i motståndaren och hålla gasen inne. Paret fastnar mitt i luften. När det släpper flyger skeppen iväg med all fart som byggts upp, och kan slå i en vägg och ta skada som ingen orsakat. Två personer som spelar tio matcher, grindens mänskliga kontroll, kan råka ut för det.
- `DamageTest.shipsBounceApartByMassAndTheHeavyOneIsMovedLess` prövar bara en enda stöt.

**Minsta rättning.** Låt bara överlappet styra var skeppen hamnar. Flytta inte tillbaka två skepp som redan rörde varandra när steget började. Skjut dem i stället isär längs normalen med det överlapp de har vid stegets slut, det lätta längre. Eller gör som `Mover` gör med väggar: lägg skeppen vid kontakten och låt dem gå resten av steget med den nya farten.

## 4. Brister

### B1. Ett skepp kan sluta steget inne i en kropp efter en krock med ett annat skepp

**Var.** `ShipCollisions.place`, rad 107–112. Kontaktpunkten prövas mot väggarna men inte mot kropparna. Punkten ligger på skeppets raka väg i steget, vid en tidpunkt då kroppen var någon annanstans. `0023` undantar en studs mot en vägg i samma steg men inte en studs mot en kropp.

**Vad (kört, C3).** I lådprovet med fyra skepp (Modern, ingen skada, seed 5, t = 240,85 s) hände det här. Skepp 2 studsade mot en måne i 147 e/s (`Collided`, 252 e/s) och krockade med skepp 0 i samma steg (`ShipsCollided`, 67 e/s). Det flyttades sedan tillbaka till där steget började, och månen hade då gått 1,2 e in över den platsen. Skeppet var 0,955 e inne i månen när steget var slut. I nästa steg sköts det ut, utan någon händelse.

Samma tillbakaflyttning ger också överlapp mellan skepp. När `place` vägrar flytta ett skepp som är nära en vägg står det andra kvar vid kontakten. Det gav 0,29 e överlapp i ett steg mot en vägg (C2) och 1,0 e i ett steg i lådprovet.

**Varför det spelar roll.** Labbet kräver att inget är mer än 10⁻⁶ e inne i en kropp efter ett steg (FX_R04.18 och FX_R04.19 i scenen "Ingen tunnling"). Djupet begränsas av hur långt kroppen hinner på ett steg: 1,7 e för Månringens månar i 209 e/s (räknat), så det går inte att passera en kropp. Rättningen av H1 kan ta bort det här också, om skeppen inte längre flyttas tillbaka längs sina vägar.

### B2. Ett skyddat skepp kan landa på en dödlig vägg och sedan stå där för alltid

**Var.** `World.advance`, rad 190–205. Ett landat skepp utan gas flyttas av `rideAlong` och når aldrig provet av dödliga väggar i `moveShip` (rad 260–262). När skeppet är skyddat gör `Combat.destroy` ingenting (rad 283), och `landIfTouchingDownSoftly` (rad 263–265) landar det.

**Vad (kört, C5).** Klassisk, ett golv och jämn gravitation 40 e/s², startpunkten 20 e över golvet.

| När | Vad som hände |
|---|---|
| Matchens start, inget skydd | Skeppet rör golvet i 40 e/s och förstörs |
| 1,0 s efter återkomsten, skyddat | `Landed` på golvet |
| 20 s senare | Lever, landat, skyddet är 0 |
| Ett litet lyft och en ny beröring | Förstört |

**Varför det spelar roll.** FX_R02.09 säger "all väggkontakt förstör skeppet", och `0023` säger "också när det vilar mot den". En pilot som hinner ned till en vägg inom 2 s efter återkomsten får en fristad. I Grottan går det om man gasar nedåt, eftersom fallet utan gas tar 3,1 s.

**Minsta rättning.** Låt inte ett skepp landa på en dödlig vägg. Eller pröva dödliga väggar också för ett landat skepp när skyddet tar slut.

### B3. I Klassisk skjuter ett skepp i det hårda taket ihjäl sig själv

**Var.** Skottet får skeppets fart plus mynningsfarten (`Combat.fire`, rad 105–111) och kapas sedan vid det hårda taket (`Combat.moveShots`, rad 130). Egna skott kan träffa efter 0,5 s (`canHit`, rad 218–219), och båda de medföljande regeluppsättningarna tillåter egna träffar. Ett skott som fortfarande är inne i skeppet träffar direkt (`pathReachesCircle`, rad 66–68).

**Vad (kört, C5).** Klassisk, 7,5 s full gas till 1 500 e/s, och sedan 3 s med avtryckaren nere och nosen framåt: 18 skott, 15 egna träffar, 150 i skada. Skeppet förstörs. Skotten ligger kvar i skeppets mitt, eftersom de rör sig lika fort som det. Över cirka 1 485 e/s når skotten inte ut ur skeppet på 0,5 s (räknat). Vid 1 200 e/s lämnar skottet skeppet i 300 e/s i stället för 600.

**Varför det spelar roll.** "Skott som ärver farten" och det hårda taket säger emot varandra. I Klassisk finns inget mjukt tak, och 1 500 e/s nås på 7,5 s. Botarna kom som mest upp i 712 e/s, men en människa på Månringen (11 000 e) kan komma upp i taket. Modern berörs inte, eftersom motorn där stannar under 900 e/s på de medföljande banorna (räknat). Det kan vara ett skäl att se över om skott ska ha samma hårda tak som skepp.

### B4. Värdena för skada och kanon avviker från kapitel 21, och det står ingenstans

**Var.** `assets/data/tuning.json` (`damage.wallFactor`), `assets/data/ships/fighter.json` och `assets/data/weapons/cannon.json`. Talen står i `docs/adr/0021` och `0023`, men där står inte att de avviker från kapitel 21.

| Storhet | Kapitel 21 | Byggt |
|---|---|---|
| Väggskada | 0,2 per e/s över 80 | 0,5 per e/s över 80 |
| Sköld och skrov | 100 och 100. Skölden laddar 15 per sekund efter 2 s | 50 och 100. Skölden laddar 10 per sekund efter 3 s |
| Kanon | 450 e/s, 8 skott per sekund, livstid 2 s, skottmassa 0,5, skada 8 | 600 e/s, 6 skott per sekund, 3 s, 0,05, skada 10 plus 0,0005 · ½ m v² (4,5 i 600 e/s) |
| Jämn gravitation i grottor | 35 | 40 i Grottan |
| Duellbanans bredd | 3 000–6 000 e | 7 000, 9 000 och 11 000 e (telemetrin har redan tagit upp det) |

**Varför det spelar roll.** Skillnaden ändrar vad som dödar. Med kapitel 21:s värden överlever en jagare en väggkrock i upp till 1 080 e/s, alltså i praktiken alltid i Modern. Med de byggda värdena dör den från 380 e/s, och därmed i varje krock med full fart (kört: förstörd i 450 e/s). Kapitel 21 är oprövade utgångsvärden, och det är tillåtet att avvika. Men beställaren ser inte avvikelsen i omfånget, i `0023` eller i preciseringarna han ska ta ställning till.

**Rättning.** Skriv avvikelserna och skälen i `0023`, och lägg in dem bland preciseringarna i `omfang.md`. Eller gå tillbaka till kapitel 21:s värden.

## 5. Noteringar

**N1. Krockar ger en ström av händelser också mellan skepp.** Kört (C2b): ett skepp som trycker ett annat mot en vägg ger cirka 1 170 `ShipsCollided` och cirka 1 160 `Collided` på 10 s, alltså en per steg. Ingen av dem skadar, eftersom de ligger långt under tröskeln. Det är samma sak som W2 N4, N6 och N14. Det berör ljudet och statistiken, inte fysiken.

**N2. Grottan straffar ett skepp som lämnas orört.** Kört (C5): startpunkterna ligger 194 e över golvet, och gravitationen är 40 e/s². Ett orört skepp slår i golvet efter 3,11 s i 124,7 e/s. Skyddet efter en återkomst varar 2 s och tar alltså slut 1,1 s före beröringen.

- **Modern:** −22,3 sköld varje gång skeppet startar. Det studsar två gånger och landar efter 7,8 s.
- **Klassisk:** skeppet förstörs varje gång. Två orörda skepp har förlorat alla tre liv efter 13,3 s, och matchen slutar oavgjord.

Botarna klarar sig: i botmatcherna dog ingen mot golvet. Ingen har gjort provet "skeppet orört" för duellbanorna, så som labbet gör det för flyglabbets bana. Om det är meningen är en fråga för beställaren.

**N3. Ett skyddat skepp skadar andra genom att ramma dem och tar ingen skada själv.** Kört (C5): ett skepp som just kommit tillbaka rammade ett stillastående skepp i 235 e/s. Offret tappade 39,6 sköld, rammaren ingenting. `0023` säger "båda skadas lika", men `0024` säger att ett skyddat skepp inte tar skada. Skyddet bryts bara av att skeppet skjuter. Det är en fråga för spelets regler.

**N4. Skepp som förstörs medan de är landade eller åker med en måne.** Läst, inte kört. Jag fick inte till en körning där skeppet förstörs medan det sitter på månen. `Combat.wreck` (rad 299–311) tar bort landningen och nollar farten. Förstörda skepp hoppas över av `moveShip`, av krockarna, av skotten och av provet av upptagen startpunkt. Vraket blir alltså stående där det var, och månen går vidare. Jag hittade inget som går sönder.

**N5. Bromsen svävar gratis, och efterbrännaren gör inget vid taket.** Båda körda (C7).

- **Bromsen:** hållen i 60 s, 100 e över en planet som drar 43,7 e/s². Skeppet flyttade sig 0,0000 e och använde inget bränsle. Där motorn är starkare än gravitationen gör bromsen skeppet tyngdlöst, och det kostar inget. Att bromsen inte tar bränsle står redan bland preciseringarna för beställaren. Det här är följden.
- **Efterbrännaren:** i 450 e/s i fri rymd under Modern ger den 0 e/s och kostar 10 av 100 bränsle. Det är vad `0025` har beslutat.

**N6. Vraket efter en krock har kvar en fart i vyn.** Kört (C8). Klassisk vägg: vraket står stilla men har farten −315 e/s. Moderns tak: −225 e/s, och efter 0,5 s har det inte flyttat sig. Orsaken är att `World.moveShip` (rad 254–259) skriver in `Mover`s fart efter att `wreck` har nollat den. En klient eller bot som läser farten ser ett vrak som rör sig.

**N7. Exemplet i `0023` och uträkningen i telemetrins rapport stämmer inte med koden.** Kört (C7): i 300 e/s mötesfart förlorar två jagare hela skölden och 18,3 skrov, inte "halv sköld och lite skrov". Rörelseenergin räknas i tusental: ½ · 5,5 · v² / 1 000. Vid 500 e/s blir skadan (687,5 − 20) · 0,3 = 200, inte (500 − 20) · 0,3 = 144 som `telemetri.md` skriver. Båda skeppen förstörs från 442 e/s (kört).

**N8. Under jämn gravitation verkar det mjuka taket som luftmotstånd.** Kört (C7). Taket drar bara ned farten där ingen kropp drar, och det gäller också i jämn gravitation. Ett fallande skepp i Modern får därför en gränsfart på 450 + 3 · g:

| Gravitation | Gränsfart | Fart utan tak för samma fallhöjd |
|---|---|---|
| 35 e/s² | 555 e/s | – |
| 40 e/s² | 570 e/s | 1 014 e/s |
| 100 e/s² | 750 e/s | – |

Motorn tar inte skeppet över 450, men gravitationen gör det. Prognosen räknar med detsamma (fel 0). I Grottan, som är 4 300 e hög, blir högsta möjliga fart cirka 586 e/s (räknat), så det märks knappt där. Att taket inte bromsar en passage gäller fortfarande för kroppar, men i en grotta finns ingen passage som kommer tillbaka.

**N9. Gravitationsfaktorn påverkar dragningen men inte flykthastigheten.** `Rules.gravityFactor` skalar dragningen. Flykthastigheten används till motorns gräns (`World.java` rad 238, `Bodies.escapeSpeedAt`), till slungans villkor (`SlingPassages`, rad 68) och till `WorldView.escapeSpeedAt`, och där skalas den inte. Kört (C7): med gravitationsfaktor 0 och full gas förbi en kropp (radie 500, ytgravitation 250) lämnar skeppet fältet i 877 e/s, som om kroppen drog. Efter 20 s är farten 461. Ingen medföljande regeluppsättning har en annan faktor än 1, och menyn kan inte ändra den. Det blir en brist den dag regler kan ändras.

**N10. Falsk slungbonus i steget där skeppet kommer tillbaka.** Kört (C12): ett skepp förstördes inne i en närzon och kom tillbaka utanför den. I samma steg fick det en `SlingBonus` på 5·10⁻⁵ e/s för 5,3°. Det är telemetrins B1. För fysiken betyder det inget. Arbetskopian har en orättad ändring som ser ut att ta hand om det, och den har jag inte granskat.

**N11. W2:s noteringar N14–N16 betyder lite mer nu, men inte i de medföljande banorna.** Kört (C6): en måne sveper förbi ett skepp som står på en vägg eller en planet, med spalterna 1–11,9 e, i tre farter.

| Månens fart | Skada | Händelser per passage |
|---|---|---|
| 30 e/s | 0 | – |
| 120 e/s | 0 (hårdaste kontakt 58 e/s) | – |
| 209 e/s, Månringens fart | högst 22,3 sköld, aldrig förstört | – |
| alla | – | 7–482 `Collided`, och på planeten ett `Crushed` per passage fast det fanns plats (N15 kvar) |

- Små kontakter under 80 e/s kostar inget, så stormen av händelser gör ingen skada.
- `Crushed` förstör inget i W3 (läst, `World.java` rad 266–270). FX_R04.28 ("ta skada; finns ingen plats ska det förstöras") står fortfarande som pågår. Det falska `Crushed` måste rättas innan det får förstöra något.
- W2:s B3 är rättad (rättningen i `3f9da12`): skeppet var aldrig inne i golvet i något av fallen.
- Ett fritt skepp som dras in mot en stark måne slår i den i cirka 200 e/s och tar 61 i skada. Det är som att falla mot en planet.
- I banorna går ingen måne närmare en annan kropp eller en vägg än 590 e (räknat: Tvillingarnas lillmåne mot öster). Månringens månar går 1 280 e från mitten.
- N16 (landning på en måne i rörelse är svårare) gäller också: en inflygning över 80 e/s mot månen kostar nu skada.

**N12. Smått.**

- **Stegtiden:** labbets stegtider beror på hur belastad datorn är (avsnitt 2). Vid samma belastning var W2 och W3 lika snabba.
- **Tillståndssumman** står kvar i kolumnen "Jämförs med" (W2 N12, punkt 3).
- **Labbet har inga scener för W3:s fysik:** inga krockar mellan skepp, inga skott i gravitation, ingen skadetröskel och inget skepp som trycker ett annat. En scen för det sista hade fångat H1.
- **`Respawns.pushAside`** (rad 101–135) flyttar skepp rakt ut från en startpunkt utan att se efter väggar och kroppar (läst). Det sker bara när alla startpunkter är upptagna, och det kan inte hända i W3:s banor, som har fyra startpunkter för högst fyra spelare.
- **`LevelRules`** prövar bara banan för en måne vars medelpunkt ligger fast. En måne kring en måne prövas bara där den står vid starten (läst, rad 186–200). Ingen bana har en sådan måne.
- **En väggkrock i Klassisk** ger två `Damaged`, först för farten och sedan för att väggen är dödlig (kört i Grottan).

## 6. W2:s öppna noteringar

| W2 | Läget nu |
|---|---|
| N4: varje landning rapporteras två gånger | Kvar (kört i Grottan: `Collided` och `Landed` i samma steg) |
| N5: banprognosen ser inte väggar | Kvar. I Grottan, som bara har väggar, slutar prognosen aldrig och går genom golvet, och nu skadar väggarna. Modern har prognos på |
| N12 punkt 3 | Kvar (N12) |
| N14–N16 | Se N11. Ingen fara i W3:s banor. Ny ström av händelser mellan skepp (N1) |
| N15: `Crushed` fast det finns plats | Kvar. Ofarligt så länge `Crushed` inte förstör något |
| N13: fria föremål krockar inte med skepp | Kvar, och planerat till W4 (`0023`). Skott stannar mot fria föremål men knuffar dem inte |

## 7. Inte kontrollerat

- Fönstret, ljudet, handkontrollen, och hur en duell känns.
- Ett skepp som förstörs medan det sitter på en måne har jag bara läst, inte kört (N4).
- `./gradlew soak`. Telemetrianalytikern har kört den. Jag körde 180 egna botmatcher.
- Krockar mellan skepp i samma steg som en studs mot en vägg, utöver det lådprovet och C2 visar. Läst: provet görs mot den raka linjen mellan stegets start och slut, och den kan skilja sig från vägen skeppet faktiskt tog.
- Skott mot fria föremål i rörelse. Läst: skottet prövas mot föremålets läge vid stegets slut, inte mot dess väg. Ingen duellbana har fria föremål.
- Arbetskopians ändringar i `sim` som inte var committade när jag skrev.

## 8. Grinden

**Från min sida kan grinden inte passeras så länge H1 finns kvar.** Ett test som visar H1:

> en jagare som trycker en annan i 3 s ska flytta den cirka 450 e

Det är kort att skriva, och rättningen berör bara `ShipCollisions`. B1–B4 bör rättas i vågen. B1 kan försvinna med rättningen av H1. B4 är en fråga om redovisning. Noteringarna kan vänta, men N2, N3 och N5 är frågor beställaren bör få före spelprovet.

## Omgranskning

Datum: 2026-11-30. Granskad commit: `b4aa996`, med arbetskopian ren. Jämförd med `1ae9850`, som är den commit jag granskade först. Dator: Apple M1, macOS.
Skriven av `flyglabb-domare`. Jag har inte ändrat kod, tester, krav eller datafiler. Det enda jag har skrivit i repot är det här avsnittet.

**Utfall: H1, B1, B2, B3 och B4 är åtgärdade. Rättningen har infört en ny brist, B5. Dessutom fem nya noteringar, N13–N17.**

**Grinden kan passeras från min sida.** Det finns inget hinder kvar.

- **H1 är borta.** Ett skepp som trycker ett annat flyttar det som rörelsemängden säger, också bredvid en planet.
- **B5 är ny.** Skepp som möts intill en vägg eller i ett hörn kan sjunka in i varandra och bli kvar så. Det händer i Grottan med de medföljande värdena: 4–5,6 e av 12. Utan gravitation når det 11,7 e. Före rättningen var det högst 0,3 e. B5 ska rättas i vågen, och helst före spelprovet, eftersom det syns.

Jag kan fortfarande inte se fönstret, höra ljudet eller avgöra hur en duell känns.

### O1. Så gjordes omgranskningen

| Vad | Hur |
|---|---|
| Läst | `git show b4aa996`: hela `ShipCollisions`, ändringarna i `Combat` och `World`, de fem nya testerna, `0035` och preciseringarna i `omfang.md`. Dessutom `Mover`, `Landing`, `Bodies` och `SpeedLimits`, och kapitel 21 mot `tuning.json`, `fighter.json`, `cannon.json` och banorna |
| Mutanter | Tre kopior av `b4aa996` utanför repot. I var och en tog jag bort en av rättningarna: `ShipCollisions` som i `1ae9850`, skottens tak som förut, och landningen på dödliga väggar som förut. I varje kopia körde jag den testklass som har de nya testerna |
| Egna körningar | Program utanför repot. Varje fall är kört mot både `1ae9850` och `b4aa996`, kompilerade för sig ur `git archive`. Mina första program fanns inte kvar, så fallen C2–C5 är skrivna om med samma uppställning. H1-siffrorna för `1ae9850` blev desamma som i första rapporten (0,81 e och 300,3 e/s), och det visar att uppställningen är densamma |
| Lådprovet | Byggt om, eftersom det första programmet inte fanns kvar. Låda 3 000 × 3 000 med ram, en hylla, en vägg 1 e tjock, en spets, en planet och en måne i 209 e/s. Fyra jagare med slumpade reglage som ibland jagar varandra. Modern och Klassisk, med och utan skada, sex frön, 300 s. Därtill ett tätare prov ("slagsmål"): 1 600 × 1 600 med hörn, planet och måne. Skeppen jagar varandra och hörnen i 40–300 e/s. Med och utan jämn gravitation 40, sex frön, 120 s |
| Bygget | `./gradlew labb` två gånger, båda med `--rerun-tasks`. `:sim:test --rerun` grönt, och `./gradlew quick` grönt, men från cache, eftersom indata inte hade ändrats. `ai`-testet `MatchDeterminismTest` (duellens referenssumma) kört om, grönt |

### O2. Fynden från första granskningen

| Fynd | Mitt fall | `1ae9850` | `b4aa996` | Väntat | Omdöme |
|---|---|---|---|---|---|
| H1 | En jagare trycker en annan i 3 s, fri rymd | 0,81 e, 300,3 e/s | 451,00 e, 300,28 e/s | 450 e, 300 e/s | **Åtgärdat** |
| H1 | Samma, och sedan 1 s utan gas | 300,28 e i 300,28 e/s, alltså fart som inte använts | 300,28 e i 300,28 e/s | lika | åtgärdat |
| H1 | Paret bredvid en planet, trycket åt sidan, 2 s | Paret svävar på 193,65 e höjd medan farten mot planeten växer till 57,3 e/s | Parets mittpunkt följer ett enda skepp med parets massa (22) på 0,013 e när. Höjd 174,35 mot 174,34, fart 201,24 mot 201,24 | lika | **Åtgärdat**, ingen fart ur ingenting |
| H1 | Två i 300 e/s, det bakre gasar i 2 s | 189,56 e | 787,87 e | 787,5 e (räknat, med Moderns mjuka tak) | åtgärdat |
| H1 | Det tunga skeppet (massa 31) trycker en jagare i 3 s | 1,85 e | 236,00 e, 157,29 e/s | 236 e, 157 e/s | åtgärdat |
| H1 | Ett skepp faller på ett annat som står på golvet, 0,5 e och 3 e åt sidan | Det övre står still i 20 s med 33,3 respektive 193,6 e/s åt sidan | Det glider av och landar bredvid | glider av | åtgärdat |
| B1 | Rättningens eget fall: en måne slår ett skepp in i ett annat | 0,42 e inne i månen (testet fallerar i mutanten) | aldrig inne | högst 10⁻⁶ e | **Åtgärdat** |
| B1 | Lådprovet (24 körningar × 300 s) och slagsmålet (12 × 120 s) | ingen gång inne | Inget steg med ett skepp mer än 10⁻⁶ e inne i en kropp eller en vägg. Ingen medelpunkt korsade en vägg | högst 10⁻⁶ e | åtgärdat |
| B1 | Stapling på en planet, och ett skepp som trycks ned mot ett landat skepp på en planet | – | aldrig inne i planeten | – | åtgärdat |
| B2 | Klassisk, golv, gravitation 40, start 20 e över golvet (C5) | Landar 0,825 s efter återkomsten och blir stående | Landar aldrig. Förstörs 2,075 s efter återkomsten, vid första beröringen när skyddet är slut. Alla tre liv borta efter 9 s | förstört vid beröring (`0023`) | **Åtgärdat** |
| B3 | Klassisk, skepp i 1 500 e/s skjuter framåt i 3 s | 15 egna träffar av 18, skeppet förstört. Skottet lämnar i 0 e/s | 0 egna träffar av 12. Skottet lämnar i 600 e/s | 600 e/s | **Åtgärdat** |
| B3 | Samma i 1 200 e/s | Skottet lämnar i 300 e/s | 600 e/s | 600 e/s | åtgärdat |
| B4 | Redovisningen av avvikelserna från kapitel 21 | Saknades | `0035` och `omfang.md`, se O5 | – | **Åtgärdat** (N17) |

### O3. Det rättningen kan ha förstört

| Punkt | `1ae9850` | `b4aa996` | Väntat | Omdöme |
|---|---|---|---|---|
| Rörelsemängd i 197 rena krockar (jagare mot jagare och mot massa 31, mötesfart upp till 3 000 e/s, förskjutning upp till 11,99 e) | relativt fel 2,0·10⁻¹⁵ | 2,0·10⁻¹⁵ | bevarad | ingen ändring |
| Energiförlust i samma krockar | lika med (1 − 0,5²) · ½ μ vₙ² på 8,7·10⁻¹⁶ när | samma | samma | ingen ändring |
| Överlapp efter krocksteget i samma krockar | 0 | högst −0,0012 e (glipa) | ≤ 0 | ingen |
| Skepp genom skepp | 0 av 197 | 0 av 197 | 0 | ingen |
| Ett skepp trycker ett annat mot en rak vägg i 10 s | överlapp 0 | högst 0,014 e | ≈ 0 | ingen |
| 54 ramningar mot ett skepp i ett hörn (250–1 500 e/s, 10°–90°) | inget överlapp, inget i väggen | Inget i väggen och ingen medelpunkt genom en vägg. Överlapp upp till 3,3 e i högst 3 steg efter mötet | ≈ 0 | liten, går över |
| **Ett skepp håller gasen in mot ett skepp i ett hörn, utan gravitation** | 0 | **upp till 11,67 e; kvar efter 10 s utan gas** | ≈ 0 | **B5** |
| **Grottan och Modern som de levereras: ett skepp faller på ett som står 0,1–3 e från sidoväggen** | 0 | **3,85–4,09 e; kvar efter 10 s** | 0 | **B5** |
| **Grottan: ett skepp dyker in mot ett skepp i ett hörn i 10°–20° och gasar i 3 s** | högst 0,30 e under trycket, 0 efteråt | **5,11–5,59 e efter 10 s utan gas** | 0 | **B5** |
| Grottan: samma dyk i 30°–70°, och tryck längs golvet in i hörnet | högst 0,30 | högst 0,30, 0,01 efteråt | ≈ 0 | ingen |
| Stapling på golv och planet, utan vägg intill | 0 | 0,06–0,08 e så länge staplingen står, 0,19 e när det övre trycker | ≈ 0 | liten (B5) |
| Ett skepp rammas mot en vägg 1 e tjock, jagare mot jagare (64 fall) | 0 genom | 0 genom | 0 | ingen |
| Samma vägg, det tunga skeppet (31) i 1 500 e/s mot en jagare (64 fall) | 0 genom | **2 hamnar på andra sidan** | 0 (FX_R04.18) | N13 |
| Fart efter krock, massa 31 mot 11 | 1 738,9 e/s (9 av 197 över taket) | samma | – | N13 |
| Skott i 2 100 e/s mot en vägg 1 e tjock (24 skott) | – | 0 genom | 0 | ingen |
| Skott framifrån, båda skeppen i 1 500 e/s, Klassisk | skottet träffar den som sköt (10) | 150 i skada, målet förstört av ett skott | – | N14 |
| Lådprov och slagsmål: överlapp mellan skepp | 0 | högst 0,27 e, aldrig över 1 e | – | ingen |
| Samma lådprov två gånger | – | samma tillståndssumma i alla 24 körningar | samma | ingen |

#### B5. Skepp som möts intill en vägg eller i ett hörn sjunker in i varandra och blir kvar så (Brist)

**Var.** `ShipCollisions.java`:

- **`place`, rad 140–148**, flyttar ett skepp hela vägen eller inte alls. Ligger skeppet mot en vägg och knuffen har minsta del in mot väggen, blir platsen "upptagen", och skeppet står kvar.
- **`separate`, rad 113–134**, ger varje skepp bara dess egen andel av överlappet. Vägras det ena skeppet sin andel, tar det andra inte över resten.
- **I steg där skeppen redan rör varandra** (`t == 0`) behåller båda hela stegets rörelse, rad 94–97. Den rörelsen räknade `Mover` ut utan att se det andra skeppet. Överlappet växer därför steg för steg så länge något pressar skeppen ihop, till exempel motorn eller gravitationen.
- **Glider skeppen inte mot varandra** (`closing >= 0`, rad 74–77) lämnar `collide` dem innan `separate` anropas. Ett överlapp mellan två skepp i vila skjuts alltså aldrig isär.

**Vad (kört).** Med de medföljande värdena för Grottan, Modern, jagaren och kanonen gäller följande:

- **Fallande skepp.** Ett skepp faller på ett annat som står 0,1–3 e från vänster ramvägg. Det sjunker 3,85–4,09 e in i det undre och ligger kvar så i 10 s, med ett `ShipsCollided` per steg.
- **Dyk.** Ett skepp dyker mot ett skepp i ett hörn i 10°–20° och gasar i 3 s. Efter 10 s utan gas ligger det 5,11–5,59 e in i det andra.
- **Samma i alla fyra hörn.** Utfallet blir detsamma vid ramväggarna och vid pelarens fot.
- **Utan gravitation.** När ett skepp trycker ett annat in i ett hörn från 20°–50° och 70° blir överlappet 4,2–11,67 e. Det står kvar 10 s efter att gasen släppts. Vid 11,67 e ligger medelpunkterna 0,33 e från varandra, och de två skeppen ritas nästan på samma plats.

Före rättningen var överlappet högst 0,30 e, och det gick isär efteråt.

Det som inte går sönder:

- Skeppen kommer loss när ett av dem gasar bort. Jag såg ingen våldsam stöt, och ingen fart ur ingenting.
- Inget skepp hamnar i väggen.

**Varför det spelar roll.**

- **Det motsäger `0035`.** Beslutet säger "Det rättas i nästa steg där de närmar sig varandra" (`0035` rad 50). Det stämmer inte: överlappet växer eller står kvar.
- **Det bryter mot FX_R04.20.** Krocken löses inte: två skepp ligger i varandra.
- **Det syns.** Det händer i en medföljande bana i ett vanligt läge, när ett skepp landar på eller trycker ett skepp som står vid en vägg.
- **Inget test fångar det.** Det nya H1-testet går i fri rymd, och inget test mäter överlapp intill en vägg.

**Minsta rättning.**

- Låt det andra skeppet ta hela resten av överlappet när det ena inte kan flyttas.
- Eller dra bort knuffens del in mot väggen i stället för att vägra hela knuffen.
- Skjut också isär skepp som överlappar fast de inte närmar sig varandra.

Ett test som visar det: i Grottan faller en jagare på en annan som står 0,3 e från väggen, och efter 10 s ska de inte överlappa mer än 0,1 e.

#### Noteringar

**N13. Resten av steget efter en krock prövas bara där skeppet hamnar, inte längs vägen.** `ShipCollisions.java` rad 87–93. FX_R04.18 säger "oavsett väggens tjocklek. Rörelsen ska testas längs hela sträckan i steget."

- **Kört:** det tunga skeppet (massa 31) i 1 500 e/s rammar en jagare som står intill en vägg 1 e tjock, samma tjocklek som i labbets prov för tunnling. Jagaren hamnade på andra sidan väggen i 2 av 64 fall, men i inget fall före rättningen.
- **Med bara jagare**, som är det enda skepp W3 levererar, är resten av steget högst 12,5 e (räknat). Då kommer ett skepp inte igenom en vägg som är tjockare än 0,5 e. Mot en vägg 0,4 e tjock kom det inte igenom i något av 64 fall (kört).
- **Fart över taket.** Efter en krock mellan massa 31 och 11 får det lätta skeppet upp till 1 739 e/s, alltså mer än det hårda taket. Det var så förut också, men nu flyttas skeppet med den farten under resten av steget.

Det här blir en brist när en andra skeppsklass eller banredigeraren kommer. Samma vägprov som i `Mover` stänger det.

**N14. Skottens tak gör ett skott dödligt i ett slag i Klassisk.** Kört: två skepp i 1 500 e/s möts framifrån, och det ena skjuter. Skottet träffar i 3 600 e/s mot målet och gör 10 + 0,0005 · ½ · 0,05 · 3 600² = 172 i skada (räknat). Uppmätt tog målet 150, hela sköld och skrov, och förstördes. Med det gamla taket blev det högst 122,5 (räknat). Ett skott dödar alltså från en mötesfart på cirka 3 350 e/s (räknat), och det går bara att nå i Klassisk.

`0035` och preciseringen nämner det högre taket men inte den här följden. Det är en fråga för beställaren, inget fel i fysiken. Att skott får gå fortare än det hårda taket är redovisat som en precisering mot FX_R04.15. Jag fann ingen tunnling i 2 100 e/s, och ingen annan del av koden räknar med att skott håller sig under 1 500 (läst: `git grep hardSpeedCap`).

**N15. Ett av de nya testerna visar inte rättningen.** `DamageTest.aShipRammedAgainstAPlanetIsNeverLeftInsideIt` (rad 295) går igenom också utan rättningen (kört i mutanten). Det är ett skydd mot återfall, inte ett bevis för B1. Det beviset ger månfallet på rad 324.

**N16. Stapling ger en ström av händelser, som förut.** Kört: ett skepp som bär ett annat ger ett `ShipsCollided` och ett `Landed` per steg, 2 275 av varje på 20 s, både före och efter rättningen. Det är N1 och W2:s N4, och de är kvar.

**N17. B4:s lista tar inte med kamerans tider.** Kapitel 21 säger ut på 0,4 s och in på 1,5 s. `tuning.json` har 0,5 och 2,0 s. Talen står i `0017` men där står inte att de avviker. Det hör till W2, och listan i `0035` gäller skada, kanon, gravitation och banbredd, så det är bara en notering.

### O4. De nya testerna

| Test | Faller utan rättningen? | Visar |
|---|---|---|
| `DamageTest.aShipPushingAnotherMovesBothAndMakesNoSpeedFromNothing` | Ja: "how far the pushed ship has gone, expected 450 but was 1,10" | H1 i fri rymd, och att farten stämmer med rörelsen efteråt. Hade fångat H1 |
| `DamageTest.aShipKnockedByAMovingMoonIntoAnotherIsNeverLeftInsideTheMoon` | Ja: "ship 0 is 0,42 e inside the moon at step 351" | B1 som jag beskrev det. Hade fångat B1 |
| `DamageTest.aShipRammedAgainstAPlanetIsNeverLeftInsideIt` | **Nej** | Inget om rättningen (N15) |
| `CannonTest.aShotLeavesAShipThatIsAtTheHardCap` | Ja: ett `Damaged` med `by=0`, alltså en egen träff | B3. Hade fångat B3. Inget test prövar skottets nya tak i sig, till exempel ett skott som faller i gravitation |
| `RespawnTest.aProtectedShipDoesNotLandOnADeadlyWallAndIsDestroyedWhenItsProtectionEnds` | Ja: `Landed` på det dödliga golvet | B2. Hade fångat B2 |

Inget av testerna prövar skepp intill väggar eller överlapp efter ett steg. Därför syns inte B5.

### O5. B4:s redovisning mot kapitel 21 och datafilerna

Kontrollerat rad för rad. Tabellen i `0035` och preciseringen i `omfang.md` stämmer med kapitel 21 och med filerna:

- **Väggskada:** `damage.wallFactor` 0,5.
- **Jagaren:** `shield` 50, `hull` 100, `shieldRate` 10, `shieldDelay` 3.
- **Kanonen:** `muzzleSpeed` 600, `fireRate` 6, `life` 3, `shotMass` 0,05, `damage` 10, `impactDamage` 0,0005.
- **Grottan:** gravitation −40.
- **Banbredder:** 7 000, 9 000 och 11 000.

Högst 12 levande skott är detsamma som i kapitel 21 och står därför inte med, med rätta. Uträkningen stämmer också: med de byggda värdena gäller 80 + 150 / 0,5 = 380 e/s, med kapitel 21:s 80 + 200 / 0,2 = 1 080 e/s. Preciseringen säger öppet att skälen inte är nedskrivna.

De andra värdena i kapitel 21 som W3 använder stämmer: acceleration 200, rotation 300°/s på 0,1 s, mjukt tak 450 och 3 s, hårt tak 1 500, återkomst 2 s och 2 s, väggstuds 0,5. Det enda som saknas är kamerans tider (N17).

### O6. Labbet

`./gradlew labb` kördes två gånger, båda med `--rerun-tasks`.

- **Utfall:** 29 av 29 krav och 5 av 5 riktvärden.
- **Tillståndssumman:** `0xddcbadfd2ac719dc` båda gångerna, samma som i `1ae9850`. `matvarden.csv` skiljer sig bara på stegtiderna, 0,47 ms i snitt.
- **Riktvärdena** är oförändrade: sväng 80,05° och 38,00°, största vinst förbi månen 66,17 e/s, förbi en stillastående kropp 2,9·10⁻⁷ och 9,9·10⁻⁷ e/s, cirkelbanan 599,5–600,5 e.
- **En kanonträff knuffar fortfarande inte**, eftersom FX_R05.03 hör till W4.
- **Referenssummorna:** labbets är oförändrad, och duellens referenssumma i `MatchDeterminismTest` går igenom, som `0035` säger.

### O7. Inte kontrollerat

- **Fönstret, ljudet och känslan.**
- **De första C-programmen.** De fanns inte kvar. Lådprovet är byggt om och är inte samma bana som i första granskningen. Det fall med frö 5 där B1 först syntes har jag därför inte kört om. Rättningens månfall återskapar det.
- **En vägg och en kropp i samma steg.** Läst: `Mover` minns bara den sista ytan i steget (rad 263–264). Ett skepp som rör en dödlig vägg och sedan en kropp i samma steg förstörs därför inte i det steget. Jag fick inte fram det i 39 försök i en spalt på 14 e mellan en planet och en dödlig vägg. Det gällde redan före rättningen.
- **Tre eller fler skepp i en hög intill en vägg.** Det har jag bara sett i slagsmålet, där det inte gav över 0,27 e.

### O8. Grinden

**Från min sida kan grinden passeras.** H1 är borta, och B1–B4 är åtgärdade.

**B5 är en brist som rättningen har infört, och den ska rättas i vågen.** Den syns i Grottan, så jag råder att den rättas före spelprovet. Annars ska spelprovarna få veta om den. Rättningen berör bara `ShipCollisions.place` och `separate`, och testet i B5 visar den.

Noteringarna N13–N17 kan vänta. N14 är en fråga för beställaren tillsammans med preciseringen om skottens tak.

## Andra omgranskningen

Datum: 2026-11-30. Granskad commit: `92ba40d`, med arbetskopian ren. Jämförd med `b4aa996`, som jag granskade i förra omgranskningen. Dator: Apple M1, macOS.
Skriven av `flyglabb-domare`. Jag har inte ändrat kod, tester, krav eller datafiler, och jag har inte committat. Det enda jag har skrivit i repot är det här avsnittet; `./gradlew labb` och ett test i `ai` har skrivit under `build/`.

**Utfall: B5 är borta för två skepp, och N13 är borta.** Rättningen har inte förstört glidningen längs väggar, hörn och spetsar. Den har inte heller förstört skepp på en måne, rörelsemängden eller energin, och inget skepp kryper in i en vägg eller en kropp på tio minuter.

**Men B5 finns kvar när tre eller fler skepp ligger i rad mot en vägg, och i ett fall har rättningen gjort det värre: ett skepp går igenom ett annat.** Det är B6, en brist. Dessutom har jag hittat en äldre brist i krockarna som ingen granskning har sett förut (N18), och två noteringar till (N19, N20).

**Grinden kan passeras från min sida.** Det finns inget hinder. B6 ska rättas i vågen. Ska tre eller fyra spela vid spelprovet, bör den rättas före det.

- **Två skepp:** alla mina B5-fall ger nu högst 0,005 e överlapp, mot 3,85–11,67 e i `b4aa996`.
- **Tre eller fler skepp:** tre jagare som står på varandra mot Grottans vägg sjunker in i varandra med 0,33 e/s tills de nästan ligger på samma plats. Efter 36 s hoppar det understa 12 e åt sidan i ett steg. Fyra jagare står i rad på golvet, och de tre bakre trycker mot väggen. Efter 8 s har ett skepp gått igenom ett annat.

Jag kan fortfarande inte se fönstret, höra ljudet eller avgöra hur en duell känns.

### A1. Så gjordes granskningen

| Vad | Hur |
|---|---|
| Läst | `git show 92ba40d`: hela `ShipCollisions`, ändringen i `Mover`, de tre nya testerna i `DamageTest`, `0035` och `omfang.md`. Dessutom `World.advance`, `Landing`, `Walls` och `Geometry.pathCrossesSegment` |
| Byggen | `format`, `sim` och `TestWorlds` ur `git archive` för `b4aa996` och `92ba40d`, kompilerade för sig utanför repot. Mina program från förra omgranskningen kördes oförändrade mot båda |
| Mutanter | Fem kopior av `92ba40d` utanför repot. I var och en tog jag bort en sak:<br>m0: hela `ShipCollisions` som i `b4aa996`<br>m1: vägprovet i `fits`<br>m2: isärskjutningen av skepp som inte närmar sig varandra<br>m3: glidningen längs väggar<br>m4: det tredje anropet av `giveWay`, där det första skeppet tar det som det andra inte kunde ta<br>I varje kopia körde jag `DamageTest` med Gradle, och mina egna fall mot m2, m3 och m4 |
| Nya egna fall | - Högar med tre och fyra skepp i Grottan<br>- En rad skepp på golvet som trycks mot väggen<br>- Fyra skepp som trycker in i samma hörn<br>- Skepp på en måne i bana, i 5, 20 och 40 e/s<br>- Två skepp parkerade bredvid varandra<br>- Tio minuters fasttryckning: i ett hörn, på en spets, i en V-skåra (med två och med tre skepp), på en planet och på en måne<br>- Snabba ramningar mot ett skepp som ligger mot en vägg: 150–1 500 e/s, sidoförskjutning 0–11,5 e, 192 fall per fart |
| Lådprov och slagsmål | Samma som förra gången: 24 körningar à 300 s och 24 à 120 s, mot båda commits. Slagsmålet två gånger mot `92ba40d` |
| Bygget | `./gradlew labb --rerun-tasks` två gånger. `:ai:test --tests MatchDeterminismTest --rerun` grönt. Testtiderna läste jag ur `sim/build/test-results`, från körningen kl. 14:55, strax före commit |

### A2. B5 och N13

| Fall | `b4aa996` | `92ba40d` | Väntat | Omdöme |
|---|---|---|---|---|
| Grottan som den levereras: ett skepp faller på ett som står 0–3 e från väggen, fyra hörn, fem avstånd, 10 s | 3,85–4,09 e vid 0,1–3 e från väggen, kvar efter 10 s | 0,000 e hela tiden | ≤ 0,1 e | **Åtgärdat** |
| Samma vid vänster ramvägg, med det fallande skeppet i plats 0 | 3,85–4,09 e | 0,000 e | ≤ 0,1 e | åtgärdat |
| Grottan: dyk mot ett skepp i ett hörn i 10°–70°, gas i 3 s, sedan 10 s utan gas, fyra hörn | 5,11–5,59 e efter 10 s (vid 10°–20°) | 0,000 e | ≤ 0,1 e | **Åtgärdat** |
| Grottan: tryck längs golvet in i hörnet i 1–3 s, 0°–30° | högst 0,014 e | 0,000 e | ≈ 0 | åtgärdat |
| Utan gravitation: full gas mot ett skepp i ett hörn i 10 s, 10°–90° | upp till 11,67 e, kvar 10 s efter | högst 0,0019 e | ≈ 0 | **Åtgärdat** |
| Samma med gravitation 40 | upp till 7,89 e under trycket och 11,95 e efter 10 s utan gas | 0,000 e | ≈ 0 | åtgärdat |
| 54 ramningar mot ett skepp i ett hörn, 250–1 500 e/s, där den som rammar håller gasen efter mötet | överlapp i 55 774 steg, upp till 12,00 e | 255 steg, högst 0,0053 e | ≈ 0 | åtgärdat |
| Stapling på golv och planet, och ett skepp som trycker ett annat mot en vägg | 0,014–0,19 e | 0,000 e | ≈ 0 | åtgärdat |
| Två skepp parkerade 0,5 e inne i varandra på ett golv | 0,5 e i 20 s | isär i första steget, och sedan landade igen | 0 | åtgärdat |
| **N13:** ett skepp med massa 31 rammar i 1 500 e/s en jagare mot en vägg 1 e tjock, 64 fall | 2 hamnar på andra sidan | ingen på andra sidan, ingen i väggen | 0 | **Åtgärdat** |
| N13: jagare mot jagare, väggar 0,4 och 1 e tjocka | 0 | 0 | 0 | ingen ändring |
| N13: fart efter en krock mellan massa 31 och 11 | 1 738,9 e/s (9 av 197 över taket) | samma | – | Kvar som notering. Det gäller först när en andra skeppsklass kommer |

### A3. Det rättningen kan ha förstört

| Punkt | `b4aa996` | `92ba40d` | Väntat | Omdöme |
|---|---|---|---|---|
| Rörelsemängd i 197 rena krockar | relativt fel 2,0·10⁻¹⁵ | 2,0·10⁻¹⁵ | bevarad | ingen ändring |
| Energiförlust i samma krockar, jämfört med (1 − 0,5²) · ½ μ vₙ² | 8,7·10⁻¹⁶ | 8,7·10⁻¹⁶ | samma | ingen ändring |
| Isärskjutning utan stöt (`giveWay`, rad 138–176) | – | ändrar bara läget, inte farten (läst) | ingen fart ur ingenting | ingen |
| H1-fallen: fri rymd, 300 e/s och massa 31 | 451,00 e; 787,87 e; 236,00 e | samma. Paret bredvid planeten följer samma bana som förut | 450 e; 787,5 e; 236 e | ingen ändring |
| Glidning längs golv och väggar (staplar, rader, hörnfall, spetsar, skåror) | – | Inget steg med ett skepp mer än 10⁻⁶ e in i en vägg. Ingen medelpunkt har korsat en vägg | 0 | ingen |
| En spets 2 e bred vid foten: ett skepp på toppen, ett annat gasar nedåt i 10 min | 0 i väggen | högst 2,4·10⁻¹² e i väggen | ≤ 2·10⁻⁹ e | ingen |
| En V-skåra på 37°, två skepp, det övre gasar nedåt i 10 min | 12,00 e överlapp den första minuten | 0,000 e. Högst 3,0·10⁻⁹ e i väggen | ≤ 2·10⁻⁹ e (`0035`) | ingen; skillnaden är avrundning |
| Samma skåra med tre skepp, 10 min | 12,00 e hela körningen | högst 0,33 e i ett steg, 0,0006 e den sista minuten | ≈ 0 | bättre |
| Krypning: hörn, planet och skåra, fasttryckta i 10 min | – | Största djup i en vägg 3,0·10⁻⁹ e och i planeten 2,0·10⁻⁹ e. Inget av dem växer från minut 1 till minut 10 | ska inte växa | ingen |
| Skepp på en måne i 5, 20 och 40 e/s: bredvid varandra, staplade, och det ena knuffar det andra längs ytan | högst 0,038 e överlapp; högst 8·10⁻¹² e i månen | 0,000 e; högst 2,0·10⁻⁹ e i månen | ≈ 0 | ingen |
| Fyra skepp gasar in i samma hörn utan gravitation i 5 s | högst 0,51 e i ett steg | högst 0,16 e i ett steg, isär efteråt | ≈ 0 | ingen |
| Lådprovet, 24 × 300 s | inget i en vägg eller en kropp, ingen medelpunkt genom en vägg | samma, och samma tillståndssummor | – | ingen |
| Slagsmålet, 24 × 120 s | högst 0,27 e i ett steg | högst 0,38 e i ett steg, när ett tredje skepp rammar ett par som trycker varandra | – | liten |
| Samma slagsmål två gånger | – | samma tillståndssumma i alla 24 körningar | samma | ingen |
| **Tre jagare i en stapel mot Grottans vägg, orörda** | sjunker 0,33 e/s; 12,00 e efter 40 s, och blir kvar så | sjunker 0,33 e/s. Efter 36,5 s hoppar det understa 12,0 e åt sidan i ett steg | ≤ 0,1 e, inga hopp | **B6** |
| **Tre i rad på Grottans golv, det bakre gasar mot väggen** | 3,26 e efter 6 s och kvar efter att gasen släppts; 12,00 e efter 24 s | 3,13 e efter 6 s och isär efter att gasen släppts. Efter 24 s har två skepp bytt plats | ≤ 0,1 e | **B6** |
| **Fyra i rad, de tre bakre gasar mot väggen** | 0,17 e under trycket, högst 0,66 e i något steg | 4,8 e efter 6 s. Efter 8 s har ett skepp gått igenom ett annat och ligger 6,0 e inne i två skepp i 16 s | ≤ 0,1 e, samma ordning | **B6, värre än förut** |
| Fyra jagare i en stapel mot väggen | 11,43 e | 6,00 e, och ett hopp på 13,4 e i ett steg | ≤ 0,1 e | B6 |
| Snabb ramning mot ett skepp som ligger mot en vägg | missade stötar, se N18 | lika många missade stötar, men inget överlapp efter steget | – | N18, äldre |
| Tid för de nya testerna | – | 10,7 s för tunnväggstestet, 17,2 s för hela `sim` | `quick` under 90 s | N20 |

#### B6. Tre eller fler skepp i rad mot en vägg sjunker in i varandra, och fyra kan gå igenom varandra (Brist)

**Var.** `ShipCollisions.java`:

- **Rad 64 och 99–105.** Paren löses ett i taget. Mötet räknas från stegets början (`combat.startX`) till där skeppet är nu. I "där skeppet är nu" ingår det som ett tidigare par i samma steg har skjutit det.
  - Antag att paret (0, 1) har skjutit skepp 1 in mot skepp 2.
  - Då ser det ut som att skepp 1 mötte skepp 2 under steget (`t > 0`).
  - `place` lägger då tillbaka skepp 1 där mötet skulle ha skett längs den vägen, och isärskjutningen från paret (0, 1) är ogjord.

  Jag har sett det steg för steg i en kopia av klassen med utskrifter: skepp 1 skjuts från 115,985 till 118,000, och paret (1, 2) lägger tillbaka det på 115,99.
- **Rad 146–148.** När två skepp ligger nästan helt i varandra blir riktningen mellan dem godtycklig. Vid avståndet 0 skjuts skeppet med lägst nummer 12 e i positiv x-led. Därför hoppar skeppen, eller byter plats.

**Vad (kört).** Grottan, Modern, jagaren och kanonen som de levereras:

- **Tre jagare i en stapel mot vänster ramvägg, orörda.** Skepp som ligger mot samma vägg har samma x och står därför exakt i rad.
  - Det mellersta sjunker in i det understa med 0,33 e/s: 3,15 e efter 10 s, 6,48 e efter 20 s och 9,82 e efter 30 s.
  - Efter 36,5 s hoppar det understa 12,0 e åt sidan i ett enda steg, utan fart.
  - I `b4aa996` sjönk det lika fort. Sedan låg två skepp på exakt samma plats resten av minuten.
- **Tre i rad på golvet vid väggen, och det bakre gasar mot väggen.**
  - Överlappet är 2,0 e efter 4 s, 6,5 e efter 12 s och 10,9 e efter 20 s.
  - Efter 24 s har det första och det andra bytt plats.
  - Släpps gasen efter 6 s, går de isär på mindre än 10 s.
- **Fyra i rad, och de tre bakre gasar mot väggen.**
  - Överlappet är 3,2 e efter 4 s.
  - Efter 8 s har det tredje gått igenom det andra. Det ligger 6,0 e inne i både det första och det andra så länge de trycker, alltså 16 s till.
  - I `b4aa996` var överlappet i samma fall 0,17 e under trycket och högst 0,66 e i något steg. **Här är rättningen sämre än det den ersatte.**
- **Fyra jagare i en stapel:** upp till 6,0 e, och ett hopp på 13,4 e i ett steg.
- **När stapeln är förskjuten 0,3 e eller mer** står den: högst 0,24 e.

Inget skepp hamnar i en vägg, och ingen medelpunkt korsar en vägg.

**Varför det spelar roll.**

- **W3 ska kunna spelas av två till fyra vid samma dator** (`omfang.md` rad 3). Tre skepp i en hög i ett av Grottans hörn är ett vanligt läge i en match för tre eller fyra. Det är också ett skepp som trycker två andra mot väggen.
- **Det syns.** Skepp ritas inne i varandra, hoppar 12 e eller byter plats.
- **Det motsäger `0035`.**
  - Rad 26 säger "Inga skepp ligger kvar i varandra".
  - Rad 59 säger "som mest 0,38 e i ett steg". Siffran kommer från mitt slagsmål och stämmer där, men inte för en rad mot en vägg.
- **Det är B5 med fler skepp.** Med två skepp, som i en duell, händer det inte.
- **Inget test har mer än två skepp intill en vägg.**

**Minsta rättning.** Något av det här:

- Låt `place` bara räkna skeppets egen rörelse i steget som dess väg, inte en isärskjutning som ett annat par har gjort. Ett skepp som `ShipCollisions` redan har flyttat i steget kan till exempel räknas som att det låg an från början (`t = 0`).
- Lös först alla stötar. Skjut sedan isär alla par som överlappar, i några varv.

Låt dessutom aldrig en isärskjutning föra ett skepp förbi det andra skeppets medelpunkt.

**Tester som visar det:**

- Tre jagare i en stapel mot Grottans vänstra vägg får efter 40 s inte överlappa mer än 0,1 e. Inget skepp får flytta sig mer än v·dt + 0,1 e i ett steg.
- Fyra jagare i rad på golvet, där de tre bakre gasar mot väggen i 10 s, ska ligga kvar i samma ordning och inte överlappa mer än 0,1 e.

#### Noteringar

**N18. En ramning mot ett skepp som ligger mot en vägg räknas inte som en krock, om den som rammar studsar mot väggen i samma steg.** Det är en äldre sak, utanför B5 och N13. Det händer också i `b4aa996` (kört i alla fall nedan) och i `1ae9850` (kört i tunnväggsfallet).

- **Var.** `ShipCollisions.java` rad 64–91. Mötet söks på den raka linjen från stegets början till dess slut, och `closing` räknas med farten efter `Mover`.
  - Om skeppet har studsat mot väggen i steget, är farten redan vänd.
  - Då ser det ut som att skeppen går ifrån varandra (`closing >= 0`).
  - Det blir ingen stöt, ingen `ShipsCollided` och ingen skada.
- **Kört.** En jagare ligger mot en vägg. En annan flyger rakt mot väggen med 0–11,5 e sidoförskjutning, i 192 fall per fart.

  | Fart | Missade stötar av 192 |
  |---|---|
  | 300 e/s | 0 |
  | 600 e/s | 3 |
  | 900 e/s | 12 |
  | 1 200 e/s | 26 |
  | 1 440 e/s | 31 |
  | 1 500 e/s | 32 (17 %) |

  Antalet är detsamma i `b4aa996` och `92ba40d`. Skillnaden är att överlappet efter steget var upp till 6,9 e i `b4aa996` och nu är 0, eftersom skeppen skjuts isär utan stöt.
- **Kört med skada, utan dödliga väggar, i 900 e/s och 9,5–11 e förskjutning.** När stöten räknas förlorar jagaren vid väggen 150, alltså allt, eller 101. När den missas förlorar den 0. Den som rammar förlorar 150 på väggen i båda fallen.
- **Tunnväggstestet (rad 424).** I fall 30 och 31 försvinner mötet i 1 500 e/s spårlöst. Mötet som testet räknar är det andra: det tunga skeppet har studsat, vänt och kommer tillbaka i 750 e/s.
- **Det bör rättas när krockarna rörs nästa gång.** Ett sätt är att räkna `closing` med farten före studsen.

**N19. Två delar av rättningen visas inte av något test.** Med m2 eller m4 går hela `DamageTest` igenom.

- **m2.** Utan isärskjutning av skepp som inte närmar sig varandra ligger två skepp som parkerats 0,5 e inne i varandra kvar så i 20 s (kört). Det är en del av det som commit-meddelandet säger att rättningen gör: "touching ships are pushed apart whether or not they close in".
- **m4.** Utan det tredje anropet av `giveWay` blir det upp till 0,06 e kvar när det fallande skeppet har plats 0. Det är litet.

**N20. Tunnväggstestet tar 10,7 s av de 17,2 s som alla tester i `sim` tar** (`sim/build/test-results`, körningen kl. 14:55, strax före commit). `quick` ska hålla sig under 90 s.

- Det mesta av tiden går åt till att det tunga skeppet tar sig fram 9 000 e, i 64 fall.
- Det bryter inte mot regeln nu, men det är en stor del av den.

**N16 kvar.** Ett skepp som ligger inklämt i V-skåran ger två `Collided` per steg så länge det övre gasar: 144 008 på 10 min. Till det kommer en `ShipsCollided` per steg. I `b4aa996` var det 1 803 `Collided`, men där låg skeppen i stället inne i varandra. Det är samma slag av händelseström som N16.

### A4. De nya testerna

| Test | m0 | m1 | m2 | m3 | m4 |
|---|---|---|---|---|---|
| `aShipDroppedOnAnotherBesideAWallDoesNotSinkIntoIt` (rad 363) | **faller:** 0,115 e vid steg 127 | går igenom | går igenom | **faller:** 0,115 e vid steg 127 | går igenom |
| `aShipPushedIntoACornerByAnotherDoesNotSinkIntoIt` (rad 396) | **faller:** 0,107 e vid steg 316 | går igenom | går igenom | går igenom | går igenom |
| `aShipRammedAgainstAThinWallIsNeverPushedIntoOrThroughIt` (rad 424) | **faller:** fall 32, jagaren på x 50 013,29 | **faller:** "case 30: they met" | går igenom | går igenom | går igenom |

- **Alla tre faller utan rättningen (m0).** De hade fångat B5 med två skepp och N13.
- **Tunnväggstestet faller i m1 på något annat än det det mäter.** I fall 30 flyttar isärskjutningen jagaren genom väggen utan att någon stöt räknas (N18). Därför faller testet på "they met" och inte på jagarens läge. Det fångar felet, men meddelandet leder fel.
- **Mina egna fall mot mutanterna:**
  - I m3 kommer B5 tillbaka: 4,09 e när ett skepp faller på ett annat, 5,55 e efter dyket och 9,62 e i hörnet.
  - I m2 och m4 är det högst 0,012 e respektive 0,06 e, utom de parkerade skeppen i m2 (N19).
- **Inget av testerna har tre skepp.** Därför syns inte B6.

### A5. Labbet och riktvärdena

`./gradlew labb --rerun-tasks` kördes två gånger:

- **Utfall:** 29 av 29 krav och 5 av 5 riktvärden.
- **Rapporterna** är lika i allt utom stegtiderna.
- **Diagrammen** är lika byte för byte mellan de två körningarna. Jag har inte jämfört dem med förra omgranskningens, eftersom de inte sparades.
- **Labbets scener** har ett skepp var (läst: `Simulations.create(…, 1)`). Ändringen i krockarna mellan skepp når dem alltså inte.

| Punkt | Mätt | Väntat | Avvikelse |
|---|---|---|---|
| Sväng vid ytan i halva flykthastigheten (infart 250 e/s) | 80,05° | cirka 85° | −5,8 % |
| Sväng i hela flykthastigheten (infart 500 e/s) | 38,00° | cirka 40° | −5,0 % |
| Största fartvinst förbi månen i bana | 66,17 e/s | högst 240 e/s (2 × 120) | inom |
| Förbi en stillastående kropp: fart ut minus fart in | 2,9·10⁻⁷ och 1,9·10⁻⁷ e/s; samma måne stillastående 9,9·10⁻⁷ e/s | 0 | försumbar |
| En kanonträff: ändring av jagarens fart (kört i `92ba40d`) | 0 e/s | Drygt 2 e/s; 0,05 · 600 / 11,05 = 2,7 e/s (räknat) | −100 %. FX_R05.03 hör till W4, som förut |
| Cirkelbana på två ytradier i 10 min | 599,5–600,5 e | 600 e ± 5 % | ±0,08 % |
| Dragningen högst ytgravitationen | 80 och 250 e/s² | högst 80 och 250 | 0 |
| Dragningen vid räckviddens slut | 0 | 0 | 0 |
| Tillståndssumma efter 120 s, två körningar | `0xddcbadfd2ac719dc` båda gångerna | samma som i `b4aa996` | 0 |
| Duellens referenssumma (`MatchDeterminismTest`) | går igenom | oförändrad (`0035`) | 0 |

### A6. Inte kontrollerat

- **Fönstret, ljudet och känslan.**
- **En riktig match för tre eller fyra i Grottan.** Jag har byggt lägena i B6, inte spelat dem, så jag vet inte hur ofta de uppstår i spel.
- **Stegtiden med många skepp i en hög i en bana med många väggkanter.** Läst: `fits` går igenom alla kanter (`Walls.distanceToNearestEdge`) och kan anropas upp till 30 gånger per `giveWay`. Jag har inte mätt det.
- **Spetsar smalare än 2 e vid foten och skåror smalare än 37°.**
- **Andra skeppsklasser än jagaren.** Den enda andra massan jag har prövat är 31, i tunnväggsfallet.
- **N18 i Klassisk med dödliga väggar.** Där dör den som rammar på väggen ändå. Jag har inte mätt vad det betyder för den som ligger vid väggen.

### A7. Grinden

**Från min sida kan grinden passeras.** Det finns inget hinder:

- B5 och N13 är borta i de lägen där jag beskrev dem.
- Rättningen har inte förstört glidningen, månen, rörelsemängden eller energin.

**B6 ska rättas i vågen.**

- Den gäller tre eller fler skepp, och W3 är gjord för upp till fyra.
- Ska spelprovet ha tre eller fyra spelare, bör B6 rättas före det. Annars ska spelprovarna få veta om den.
- Rättningen berör `ShipCollisions.collide` och `giveWay`. Testerna i B6 visar den.
- `0035` rad 26 och 59 ska rättas samtidigt.

Noteringarna kan vänta:

- N18 är äldre och bör tas när krockarna rörs nästa gång.
- N19 är ett test som saknas för en del av rättningen.
- N20 gäller tiden för `quick`.

## Tredje omgranskningen

Datum: 2026-11-30. Granskad commit: `3a8da92`, med arbetskopian ren. Jämförd med `92ba40d`, som jag granskade i förra omgranskningen. Dator: Apple M1, macOS.
Skriven av `flyglabb-domare`. Jag har inte ändrat kod, tester, krav eller datafiler, och jag har inte committat. Det enda jag har skrivit i repot är det här avsnittet. `./gradlew labb` och ett test i `ai` har skrivit under `build/`.

**Utfall: B6 är borta.** Inga skepp sjunker in i varandra eller går igenom varandra, varken i staplar eller i rader mot väggen, i V-skåran eller i hörnen. Ordningen bevaras i alla fall. Ingenting av det jag mätte förra gången har blivit sämre. I slagsmålet är överlappet nu 0,000 e, mot 0,38 e förra gången.

N19 och N20 är lösta. N18 finns kvar, som `0035` säger. Tre nya noteringar, N21–N23. Den viktigaste är N21: en hög med skepp använder alla åtta varv i varje steg, och kostnaden växer med antalet väggkanter.

**Grinden kan passeras från min sida.** Det finns inget hinder och ingen brist.

Jag kan fortfarande inte se fönstret, höra ljudet eller avgöra hur en match känns.

### T1. Så gjordes granskningen

| Vad | Hur |
|---|---|
| Läst | `git show 3a8da92`: `ShipCollisions` i sin helhet, de tre nya testerna och tunnväggstestet i `DamageTest`, och `0035`. Dessutom `World.advance` (ordningen mellan återkomst, startlägen och krockar) och `Walls.contains` och `distanceToNearestEdge` |
| Byggen | `format`, `sim` och `TestWorlds` ur `git archive 3a8da92`, kompilerade utanför repot. Mina program från förra omgranskningen kördes oförändrade mot `3a8da92` och `92ba40d`. Nytt program för B6-fallen: mäter i varje steg största överlapp, hopp (flyttat mer än största farten före eller efter steget gånger dt), par vars medelpunkter passerar varandra, djup i väggar och stegtid |
| Mutanter | Sju kopior av `3a8da92` utanför repot. I varje kopia körde jag hela `:sim:test` med Gradle, och mina egna fall mot de fem första:<br>mA: ett varv i stället för åtta<br>m2: två varv<br>mB: ingen isärskjutning<br>mC: inget tredje `giveWay`<br>mD: det andra `giveWay` med andel i stället för 1<br>mE: `ShipCollisions` som i `92ba40d`<br>mF: vägprovet i `fits` avstängt (N13)<br>Dessutom en kopia med räknare för hur många varv isärskjutningen använder i varje steg |
| Bygget | `./gradlew labb --rerun-tasks` två gånger. `:ai:test --tests MatchDeterminismTest --rerun` grönt. Hela `:sim:test` grönt i en omodifierad kopia av `3a8da92`: 155 tester |

### T2. B6

Alla fall gäller Grottan, Modern, jagaren och kanonen som de levereras, utom där något annat står. Fall i "fyra hörn" är körda vid vänster ramvägg, vid pelarens båda fötter och vid höger ramvägg.

| Fall | `92ba40d` | `3a8da92` | Väntat | Omdöme |
|---|---|---|---|---|
| Tre jagare faller 18 e på varandra mot väggen, orörda i 60 s. Fyra hörn, båda slotordningarna | Botten först: 6,4–12,0 e, och ett hopp på 12,0 e. Toppen först: 0,13 e | högst 0,0008 e, inga hopp, samma ordning | ≤ 0,1 e | **Åtgärdat** |
| Samma med fyra jagare | Botten först: 4,0–6,0 e, ett hopp på 13,4 e, och ordningen ändrades. Toppen först: 0,16 e | 0,015 e i nedslaget, 0,0010 e i vila; samma ordning | ≤ 0,1 e | **Åtgärdat** |
| Tre och fyra jagare som står an mot varandra från start (som i testerna), båda ordningarna, 60 s | upp till 12,0 e (tre, botten först) | högst 0,0010 e | ≤ 0,1 e | åtgärdat |
| Fyra i en stapel i 10 min, båda ordningarna | – | 0,0010 e, växer inte; inget i väggen | ska inte växa | ingen |
| En fjärde jagare faller 10, 100 och 400 e ned på en stapel av tre, båda ordningarna, 30 s | 1,2–12,0 e. Medelpunkter passerade varandra i två fall | 0,007–0,064 e i nedslaget, 0,0015 e efter | ≤ 0,1 e | **Åtgärdat** |
| Tre i rad på golvet. Det bakre eller alla bakre gasar mot väggen i 30 s, sedan 10 s utan gas. Fyra väggar, båda ordningarna (16 fall) | Skeppet vid väggen först: 12,0 e, och ordningen bruten i alla 8 fall. Sist: högst 0,08 e | högst 0,0008 e; ordningen kvar i alla 16 fall | ≤ 0,1 e, samma ordning | **Åtgärdat** |
| Samma med fyra i rad (16 fall) | Skeppet vid väggen först: 6,3–12,0 e, ordningen bruten i alla 8 fall, och skepp gick igenom varandra. Sist: högst 0,24 e | högst 0,022 e, när de bakre slår in i raden. Ordningen är kvar i alla 16 fall | ≤ 0,1 e, samma ordning | **Åtgärdat** |
| Fyra i rad, de tre bakre gasar mot väggen i 10 min | – | 0,022 e; ordningen kvar | ska inte växa | ingen |
| Det övre skeppet i en stapel gasar ned mot väggen i 3 s, förskjutning 0–5 e (förra gångens hög) | upp till 6,6 e | högst 0,017 e | ≤ 0,1 e | åtgärdat |
| V-skåran med tre skepp, det övre gasar nedåt i 10 min | 0,33 e i ett steg | 0,0005 e | ≈ 0 | **Åtgärdat** |
| Fyra jagare gasar in i samma hörn i 20 s och släpper sedan. Grottans fyra hörn, fyra ordningar | 0,09–0,22 e | högst 0,0003 e | ≈ 0 | **Åtgärdat** |
| Samma utan gravitation, förra gångens hörn, fyra ordningar | 0,10–0,16 e | högst 0,0002 e | ≈ 0 | åtgärdat |
| Par vars medelpunkter passerade varandra (staplarna, nedslagen, raderna och hörnen i Grottan) | 40 | 0 | 0 | **Åtgärdat** |
| Största hopp utöver farten i ett steg, samma fall | 19,3 e | 0,058 e | ≤ 0,1 e (testernas gräns) | **Åtgärdat** (N23) |
| Skepp i en vägg, medelpunkt genom en vägg | 0 | högst 1,0·10⁻⁹ e i en vägg; ingen medelpunkt genom en vägg | ≤ 2·10⁻⁹ e | ingen |

### T3. Det som kan ha gått sönder

| Punkt | `92ba40d` | `3a8da92` | Väntat | Omdöme |
|---|---|---|---|---|
| H1: fri rymd 3 s; två i 300 e/s där det bakre gasar; massa 31 som trycker | 451,00 e; 787,87 e; 236,00 e | samma | 450 e; 787,5 e; 236 e | ingen ändring |
| B5: Grottan, ett skepp faller på ett annat 0–3 e från väggen, fyra hörn | 0,000 e | 0,000 e | ≤ 0,1 e | ingen |
| B5: dyk mot ett skepp i ett hörn, 10°–70°, fyra hörn | 0,000 e | 0,000 e | ≤ 0,1 e | ingen |
| B5: full gas mot ett skepp i ett hörn i 10 s, med och utan gravitation | högst 0,0019 e | högst 0,000 e | ≈ 0 | bättre |
| B5: 54 ramningar mot ett skepp i ett hörn | överlapp i 255 steg, högst 0,0053 e | inget överlapp | ≈ 0 | bättre |
| Två skepp parkerade inne i varandra, på golvet och mot väggen | isär efter första steget | samma | 0 | ingen |
| N13: massa 31 i 1 500 e/s mot en jagare vid en vägg 1 e tjock, och jagare mot jagare vid väggar 0,4 och 1 e tjocka; 64 fall var | ingen på andra sidan | ingen på andra sidan, ingen i väggen | 0 | ingen |
| Rörelsemängd i 197 rena krockar | relativt fel 2,0·10⁻¹⁵ | 2,0·10⁻¹⁵ | bevarad | ingen |
| Energiförlust i samma krockar, mot (1 − 0,5²) · ½ μ vₙ² | 8,7·10⁻¹⁶ | 8,7·10⁻¹⁶ | samma | ingen |
| Krypning, 10 min fasttryckt: hörn, glidning längs vägg, spets rakt och snett, skåra med två och med tre skepp, planet, måne | Vägg högst 3,0·10⁻⁹ e, planet 2,0·10⁻⁹ e. Inget växer | Samma, utom skåran med tre skepp: 7,0·10⁻⁹ e en gång medan skeppen lägger sig (steg 202), och 8,9·10⁻¹⁰ e den sista minuten. Inget växer | ska inte växa | ingen; avrundning |
| Skepp på en måne i 5, 20 och 40 e/s, sju fall var, 60 s | – | utskriften är identisk med den från `92ba40d` | – | ingen |
| Lådprovet, 24 × 300 s | – | samma tillståndssumma som `92ba40d` i alla 24. Inget i en vägg eller en kropp, ingen medelpunkt genom en vägg | – | ingen |
| **Slagsmålet, 24 × 120 s** | 0,38 e i ett steg (frö 4, gravitation 40, utan skada) | **0,000 e.** Den körningen fick en ny summa. De andra 23 har samma summa som i `92ba40d` | – | bättre |
| Slagsmålet två gånger | – | samma summa i alla 24 | samma | ingen |
| N18: ramning mot ett skepp vid en vägg, 192 fall per fart | missade stötar: 0, 3, 12, 26, 31 och 32 vid 300–1 500 e/s | samma | – | N18 kvar |
| Kanonträff mot en jagare: ändring av farten | 0 e/s | 0 e/s | drygt 2 e/s | FX_R05.03 hör till W4, som förut |

### T4. Stegtid

Uppmätt med `System.nanoTime` runt varje anrop av `Simulation.step`, med datorn i övrigt utan last. De fyra första fallen är körda i två omgångar per commit, och talen anger spannet mellan omgångarna. Fallen med extra kanter är körda en gång.

| Fall | `92ba40d`: medel / sämsta tusendelen / längsta | `3a8da92`: medel / sämsta tusendelen / längsta |
|---|---|---|
| Fyra i en stapel mot Grottans vägg, 60 s, båda ordningarna | 4,8–8,6 µs / 63–156 µs / 0,26–2,9 ms | 18–22 µs / 96–301 µs / 1,8–3,4 ms |
| Fyra gasar in i Grottans hörn, 30 s | 9,7–12 µs / 100–230 µs / 0,78–0,99 ms | 11 µs / 103–207 µs / 0,44–0,45 ms |
| Fyra i rad mot väggen, 40 s | 5,2–6,1 µs / 64–85 µs / 0,18–0,20 ms | 13 µs / 84–113 µs / 0,09–0,26 ms |
| Fyra skepp långt isär | 0,6 µs | 0,4–0,6 µs |
| Fyra i en stapel i ett hörn, med en extra vägg på 1 000 kanter långt bort (efter 10 s uppvärmning) | 27 µs / längsta 0,10 ms | 200 µs / längsta 1,9 ms |
| Samma med 4 000 kanter | 96 µs / längsta 0,21 ms | 772 µs / längsta 2,9 ms |

- De längsta stegen i första raden kommer medan koden värms upp: 2,5–2,9 ms i `92ba40d` och 1,8–3,4 ms i `3a8da92`, i de första fallen i varje JVM. Efter 10 s uppvärmning är det längsta steget för fyra i en stapel 0,09 ms. Det är mätt i programmet för extra kanter, med noll extra kanter.
- Med räknaren i kopian syns varför en hög kostar mer. I en stapel av tre eller fyra som vilar används alla åtta varv i varje steg, 7 040–7 200 av 7 200 steg, och något flyttas fortfarande i det åttonde varvet. Det som blir kvar är högst 0,001 e i vila och högst 0,064 e när ett skepp landar på stapeln. I rader som trycks används åtta varv i varje steg under trycket. När fyra gasar in i ett hörn räcker åtta varv inte i 93–134 av 3 600 steg. Se N21.
- Labbets tekniska prov med 200 kroppar: 0,46–0,47 ms i snitt, samma som förut.

### T5. Mutanter

| Mutant | Tester som faller (av 155 i `sim`) | Mina fall: största överlapp |
|---|---|---|
| mA: ett varv | 1. Raden: "wall first false: ships 1 and 2 overlap by 0.101 e at step 12" | stapel 0,24 e, rad 0,33 e, stapel med nedslag 0,87 e |
| m2: två varv | **ingen** | stapel 0,11 e, rad 0,16 e, stapel med nedslag 0,51 e |
| mB: ingen isärskjutning | 5: de tre nya testerna och de två från förra rättningen (fallande skepp, hörnet) | 12,0 e. Ordningen bruten i alla 32 rader, och medelpunkter passerar varandra |
| mC: inget tredje `giveWay` | 1. De parkerade skeppen: "at x 117.5 and 106.0: the ships overlap by 0.001953125" | stapel med nedslag 0,12 e, annars högst 0,023 e |
| mD: det andra `giveWay` med andel | 1. De parkerade skeppen: "at x 106.0 and 117.5: … 0.001953125" | stapel med nedslag 0,67 e, rad 0,34 e |
| mE: `ShipCollisions` som i `92ba40d` | 2. Stapeln: "bottom first true: ships 0 and 1 overlap by 0.1025 e at step 35". Raden: "0.1011 e at step 12" | Inte kört med mina program. Koden i `sim` är densamma som i `92ba40d`, se T2 |
| mF: vägprovet i `fits` avstängt | 1. Tunnväggen: "case 30: the fighter is at x 50013.001 at 116" | – |

- **De nya testerna hade fångat B6 (mE).** De faller vid första steget med mer än 0,1 e, långt innan överlappet hinner bli stort.
- **Tunnväggstestet faller nu på jagarens läge (mF).** Förra gången föll det i stället på "they met" (A4). Det tar 0,74 s mot 10,7 s förra gången, och alla tester i `sim` tar 3,9 s i summa mot 17,2 s. **N20 är löst.**
- **Testet med de parkerade skeppen fångar mC och mD**, men bara för att det kräver 10⁻⁶ e. Varven täcker nästan över ett saknat tredje anrop: överlappet halveras i varje varv, och efter åtta varv är det 0,5 · 2⁻⁸ = 0,00195 e. **N19 är löst.**
- **Inget test kräver mer än två varv** (m2), och ett varv fångas med 0,001 e marginal (mA). Se N22.
- Jag kontrollerade också hur tunnväggstestet når upp i fart. I 62 av 64 fall går den som rammar i 1 500 e/s vid första mötet. I fall 30 och 31 missas det första mötet (N18), och mötet som räknas sker i 717 e/s. Jagarens läge prövas ändå i varje steg, så också det första mötet är prövat.

### T6. Labbet och referenssummorna

- **Utfall:** 29 av 29 krav och 5 av 5 riktvärden, båda gångerna.
- **Riktvärdena** är oförändrade:
  - sväng 80,05° och 38,00°, mot cirka 85° och 40°;
  - största fartvinst förbi månen 66,17 e/s, högst 240;
  - förbi en stillastående kropp 2,9·10⁻⁷, 1,9·10⁻⁷ och 9,9·10⁻⁷ e/s;
  - cirkelbanan 599,5–600,5 e;
  - dragningen högst 80 och 250 e/s², och 0 vid räckviddens slut.
- **Tillståndssumman:** `0xddcbadfd2ac719dc` båda gångerna.
- **Diagrammen** är lika byte för byte mellan de två körningarna, och med den körning av `92ba40d` som jag sparade förra gången. `matvarden.csv` skiljer sig bara på stegtiderna.
- **Duellens referenssumma** (`MatchDeterminismTest`) går igenom.

### Noteringar

**N21. En hög med skepp använder alla åtta varv i varje steg, och kostnaden växer med antalet väggkanter.** (Notering)

- **Var.**
  - `ShipCollisions.java` rad 58–70: loopen slutar bara när inget varv flyttar något.
  - Rad 256–298, `fits`: anropar `walls.contains` och två gånger `walls.distanceToNearestEdge`.
  - `Walls.java` rad 125–141: båda går igenom alla väggar och alla kanter i banan, inte bara de närmaste.
- **Kört.** Se T4.
  - En stapel som vilar blir aldrig helt isärskjuten inom åtta varv; räknaren visar att något flyttas i det åttonde varvet i varje steg. Jag antar att det beror på att skeppet mot golvet inte kan ge vika, så att det mellersta skjuts ned igen av paret ovanför. Det har jag inte följt steg för steg.
  - Stegtiden för fyra i en stapel är 18–22 µs mot 5–9 µs förut.
  - Med en extra vägg på 4 000 kanter blir det 0,77 ms i snitt och 2,9 ms som längst, mot 0,10 och 0,21 ms förut.
  - Tiden växer linjärt med antalet kanter i mina tre punkter. Räknar man vidare nås FX_R19.02:s 4 ms vid omkring 20 000 kanter (räknat, inte kört).
- **Varför det spelar roll.** Grottan har 40 kanter, så det märks inte i W3. Med banredigeraren kan banor få många kanter, och FX_R19.02 mäts i W4.
- **Förslag.** Låt `fits` fråga rutnätet (`walls.query`) om kanterna nära platsen, som `slideOut` redan gör. Eller sluta när största överlappet är under en tolerans.

**N22. Inget test visar att det behövs mer än två varv.** (Notering)

- Med två varv (m2) går alla 155 tester i `sim` igenom. Med ett varv (mA) faller ett enda test, på 0,101 e mot gränsen 0,1 e.
- I mina fall ger två varv upp till 0,51 e, när en fjärde jagare faller 400 e ned på en stapel av tre. `3a8da92` ger 0,064 e i samma fall.
- Talet åtta står i `0035` men visas inte av något test. Ett test som visar det är just det fallet: en jagare faller 400 e ned på tre som står i Grottans hörn, och överlappet får aldrig bli mer än 0,1 e. Där ger ett varv 0,87 e, två varv 0,51 e och åtta varv 0,064 e.

**N23. Siffrorna i `0035` rad 64 gäller skepp som börjar i vila mot varandra.** (Notering)

- **Vad `0035` säger.** "Som mest 0,004 e" i en rad av fyra, och "inget skepp flyttades mer än 0,012 e längre än dess fart bar det".
- **Vad jag mätte.** När skeppen kör in i raden är det upp till 0,022 e och 0,058 e. När ett skepp landar på en stapel är det 0,064 e överlapp och 0,028 e hopp.
- **Med det tunga skeppet** (massa 31, motor 6 200) bakom två eller tre jagare i rad blir det 0,116 e överlapp i 3 steg och 0,091 e hopp. Det är över testernas gräns, men W3 har bara jagaren.
- **Därför spelar det roll.** Alla jagarfall ligger under testernas gräns 0,1 e. Siffrorna i `0035` läses lätt som en övre gräns, och det är de inte.
- **Inaktuellt.** "Domarens slagsmål med fyra skepp är inte omkört" stämmer inte längre: slagsmålet ger 0,000 e (T3).

**Kvar sedan förut.**

- **N18** är oförändrad (T3), som `0035` säger.
- **N16:** en stapel av fyra ger tre `ShipsCollided` per steg, 216 000 på 10 min.
- **N14 och N17:** filerna är oförändrade sedan förra gången, och jag har inte prövat dem igen.

### T7. Inte kontrollerat

- **Fönstret, ljudet och känslan.**
- **En riktig match för tre eller fyra i Grottan.** Jag har byggt lägena, inte spelat dem.
- **Andra skeppsklasser än jagaren.** Jag har prövat massa 31 i tunnväggsfallet och bakom en rad, inget annat.
- **`./gradlew quick` i repot.** Jag har kört `:sim:test` i en kopia, labbet och `MatchDeterminismTest`.
- **Stegtiden på en annan dator.** Siffrorna i T4 gäller en M1. De 20 000 kanterna i N21 är uträknade, inte uppmätta.
- **Ett skepp som kommer tillbaka på en startpunkt där ett annat står.** Läst: återkomsten sker före `combat.rememberStart()` (`World.java` rad 182–183), så det blir ingen falsk väg. Jag har inte kört det.

### T8. Grinden

**Från min sida kan grinden passeras.** Det finns inget hinder och ingen brist:

- B6 är borta i alla mina fall. Inga skepp går igenom varandra, och ordningen bevaras.
- B5, N13 och H1 är oförändrat bra.
- Rörelsemängd, energi, månen, krypningen, lådprovet och labbet är oförändrade, och slagsmålet är bättre.
- Testerna hade fångat B6, och nu fångar de också det som N19 saknade.

Noteringarna kan vänta:

- **N21** bör tas före banredigeraren eller W4:s mätning av FX_R19.02.
- **N22** är ett test som saknas för talet åtta.
- **N23** är en precisering i `0035` rad 64.
- **N18** är äldre och tas när krockarna rörs nästa gång.

Grinden är passerad först när beställaren har skrivit under den mänskliga kontrollen. Spelprovarna behöver inte längre varnas för B6 om de spelar tre eller fyra.

## Gate summary at 974ce11 (2026-11-30)

Date: 2026-11-30. Commit reviewed: `974ce11`, compared with `3a8da92`, the commit of my third re-review. Machine: Apple M1, macOS.
Written by `flyglabb-domare`, in English as the customer has asked. I have not changed code, tests, requirements or data, and I have not committed. The only thing I have written in the repo is this section; `./gradlew labb` wrote under `build/`. My copies and programs are in my scratch directory outside the repo. While I worked, `docs/waves/W3/bilder.md` had uncommitted changes that are not mine; I have not reviewed them.

**Verdict: from the physics side the gate can be passed.** No blocker and no flaw is open. H1 and B1–B6 are fixed, and every fix in the code has a test that fails without it. N22 and N23 are closed. There are two new notes, N24 and N25. Both are about documentation. The gate is passed only when the customer has signed the human check.

I still cannot see the window, hear the sound, or judge how a match feels.

### G1. What I checked

| What | How | Result |
|---|---|---|
| What changed | `git diff 3a8da92 974ce11 --stat` | Four files: `DamageTest.java` (+25), `0035`, `matris.md`, and this report. No production code, data or level files changed. **Checked** |
| The N22 test | Read it. Ran all of `:sim:test` with Gradle in four copies of `974ce11` from `git archive`, with `SEPARATION_PASSES` set to 8 (as built), 4, 2 and 1. Replicated the test in a program that records the largest overlap and hop per slot order | See G2 |
| `0035` | Read the new wording (lines 3 and 64–70) line by line against T2–T4 and N21–N23, and against my saved result files from the third re-review | See G3 |
| The lab | `./gradlew labb --rerun-tasks`, once | See G4 |

### G2. N22: the new test is the case I described

`DamageTest.aShipLandingOnAStackAgainstAWallDoesNotSinkIntoIt` (line 495) matches N22:

- A floor and a wall meet in a corner at (100, 100), with a pull of 40 down, as in Grottan.
- Three fighters stand on each other against the wall (y 106, 118, 130), and a fourth falls 400 e onto them.
- For 10 s, `watchPile` checks after every step that no overlap exceeds 0.1 e and that no ship moves more than v·dt + 0.1 e.
- It also requires that the ships met.

My replica gives the same numbers for the faller-last order as my Grottan program gave at `3a8da92`: 0.0429 e with eight rounds and 0.3499 e with two. It is the same case.

| Rounds | `:sim:test` (156 tests) | Largest overlap (replica): faller last / faller first / my worst N22 order (stack top first, not in the test) |
|---|---|---|
| 1 | 2 fail. This test fails with "faller last true: ships 0 and 1 overlap by 0.473 e at step 536". The row test also fails, as with mA in T5 | 0.798 / 0.473 / 0.870 e |
| 2 | **1 fails, this test:** "faller last true: ships 0 and 1 overlap by 0.236 e at step 536" | 0.350 / 0.236 / 0.509 e |
| 4 | 1 fails, this test: "… 0.104 e at step 536" | 0.160 / 0.104 / 0.241 e |
| 8, as built | **All 156 pass.** This test takes 0.06 s | 0.043 / 0.024 / 0.064 e. Largest hop 0.028 e |

- **Two rounds fail the test, and so do four.** With eight, the largest overlap is less than half the 0.1 e limit.
- My worst order is not in the test. It does not need to be, because the test already fails with four rounds.
- The commit message's "0.24 e with two rounds and 0.10 e with four" are the first steps over the limit, as the test reports them. The largest overlaps are 0.35 and 0.16 e. This is not a fault.

### G3. `0035`: the new wording matches my measurements

| `0035` (lines 64–70) | My measurement | Match |
|---|---|---|
| Stack of three or four at rest: at most 0.001 e | T2: 0.0008 e (three) and 0.0010 e (four); T4: at most 0.001 e | yes |
| Ships driving into a row: 0.022 e overlap, 0.058 e hop | N23. The result files give 0.0224 e (row of four) and 0.0577 e (row of three) | yes |
| A fighter falling 400 e onto three: 0.064 e; two rounds 0.51 e | N22: 0.0644 e and 0.5085 e (stack top first). Reproduced today, see G2 | yes |
| The brawl with four ships: 0.000 e | T3 | yes, but see N25 |
| Mass 31 behind a row: 0.116 e in three steps | N23: 0.116 e in 3 steps | yes |
| A pile mostly uses all eight rounds; about 20 µs in Grottan, 40 edges; 4 ms at about 20 000 edges | T4: 7 040–7 200 of 7 200 steps; 18–22 µs. N21: 20 000 edges is calculated, not run, which `0035` says ("the judge reckons") | yes |
| "Measured, not upper bounds"; the tests hold 0.1 e on overlap and hop | That is what `watchPile` checks (`DamageTest.java` lines 586–622) | yes |

The sentence that N23 called out of date is gone.

### G4. The lab

29 of 29 requirements and 5 of 5 benchmarks were met. The state sum after 120 s was `0xddcbadfd2ac719dc`, and the lab's own two runs differed at 0 checkpoints. That is the same sum as at every review in W3. All five diagrams are identical byte for byte to my `3a8da92` run. `matvarden.csv` differs only in the step times.

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Turn at the surface, half escape speed | 80.05° | about 85° | −5.8 % |
| Turn at full escape speed | 38.00° | about 40° | −5.0 % |
| Largest speed gain past the moon in orbit | 66.17 e/s | at most 240 (2 × 120) | within |
| Past a stationary body: speed out minus speed in | 2.9·10⁻⁷ and 1.9·10⁻⁷ e/s; the same moon standing still, 9.9·10⁻⁷ | 0 | negligible |
| Circular orbit at two surface radii, 10 min | 599.5–600.5 e | 600 ± 5 % | ±0.08 % |
| Pull at most surface gravity; zero at the end of range | 80 and 250 e/s²; 0 | at most 80 and 250; 0 | 0 |
| A cannon hit on a fighter | Not measured again. `sim` is unchanged since T3, where it was 0 e/s | a little over 2 e/s | FX_R05.03 belongs to W4. See also N24 |
| Step time, 200 bodies | 0.83 ms on average; longest 88.7 ms | T4: 0.46–0.47 ms | **Not comparable.** The load average was 36 from other Java processes that were not mine (N12). The code is unchanged |

### G5. Blockers and flaws raised in W3

| ID | What | Fixed in | Test that fails without the fix | State at `974ce11` |
|---|---|---|---|---|
| H1 | A ship pushing another stood still while the speed grew | `b4aa996` | `aShipPushingAnotherMovesBothAndMakesNoSpeedFromNothing` (O4) | **Fixed.** Unchanged in A3 and T3 |
| B1 | A ship was left inside a body after a ship–ship collision | `b4aa996` | `aShipKnockedByAMovingMoonIntoAnotherIsNeverLeftInsideTheMoon` (O4) | **Fixed** |
| B2 | A protected ship landed on a deadly wall and stayed there | `b4aa996` | `RespawnTest.aProtectedShipDoesNotLandOnADeadlyWallAndIsDestroyedWhenItsProtectionEnds` (O4) | **Fixed** |
| B3 | In Classic, a ship at the hard cap shot itself | `b4aa996` | `CannonTest.aShotLeavesAShipThatIsAtTheHardCap` (O4) | **Fixed.** The consequence is N14 |
| B4 | The damage and cannon values differed from chapter 21 without a record | `b4aa996`; camera times added in `92ba40d` (N17) | – (documentation) | **Fixed as a record.** It is in the `0035` table and among the precisions in `omfang.md`, for the customer. One row is missing (N24) |
| B5 | Two ships beside a wall sank into each other. Introduced by `b4aa996` | `92ba40d` | `aShipDroppedOnAnotherBesideAWallDoesNotSinkIntoIt`, `aShipPushedIntoACornerByAnotherDoesNotSinkIntoIt` (A4) | **Fixed** |
| B6 | Three or more ships against a wall sank in or passed through each other | `3a8da92`; test for the eight rounds in `974ce11` | `threeShipsStackedAgainstAWallDoNotSinkIntoEachOther` and `shipsPushedInARowAgainstAWallKeepTheirOrderAndDoNotSinkIntoEachOther` (T5, mE); now also the landing on a stack (G2) | **Fixed** |

"State at `974ce11`" rests on two things. The production code is identical to `3a8da92`, and all 156 tests in `sim` pass in a clean copy. I have not run my earlier case programs again at `974ce11`, apart from the stack drop.

### G6. Open notes, and when to deal with them

| Note | In short | When |
|---|---|---|
| **N16** (with N1) | Touching ships give a `ShipsCollided` every step: three per step in a stack of four. The client plays `BUMP` for every one of them, with no lower limit (`AudioDirector.java` line 130). `Collided` has a limit of 20 e/s (lines 30 and 126). I have only read this, not heard it | **Before the playtest:** skip quiet bumps in the client the way quiet contacts are skipped, or tell the testers to listen for it |
| **N7** | `0023` line 32 still says that 300 e/s costs "half a shield and some hull". The code takes the whole shield and 18.3 hull | **Before the playtest**, since the customer weighs the damage values (B4) then. One line |
| **N24** (new) | B4's list lacks the fighter's mass | **Before the customer decides on B4** |
| W2 N5 | The path prediction does not see walls, so in Grottan it runs through the floor. Modern shows it. Unchanged | **Tell the testers**; later wave |
| N14 | In Classic, a shot fired head-on near the cap kills a fighter in one hit, from 3 347 e/s | **Customer**: `omfang.md` line 71 and `0035` line 40 put it to him |
| N2 | In Grottan, an untouched ship hits the floor 1.1 s after its protection ends: damage in Modern, death in Classic | **Customer**, at the playtest |
| N3 | A protected ship that rams takes no damage, but its victim does | **Customer** |
| N5 | The brake hovers for free over a planet. The precision on line 63 says the brake takes no fuel, but not that this is the result | **Customer** |
| N8 | Under uniform gravity the soft cap acts as air drag. In Grottan the top speed is about 586 e/s | **Customer**; no hurry |
| N18 | A ram is not counted if the rammer bounces off the wall in the same step: 3 of 192 cases at 600 e/s, 32 of 192 at 1 500 | **Later wave**, when the collisions are next touched (W4) |
| N21 | Pushing apart tests every wall edge, so the cost grows with the number of edges | **Later wave**: before the level editor, and before W4 measures FX_R19.02 |
| N13 (rest) | After a collision between masses 31 and 11, the light ship can exceed the hard cap | **Later wave**, with a second ship class |
| N11, W2 N15 | A moon sweeping past a ship gives a stream of events and a false `Crushed` | **Later wave**, before `Crushed` may destroy anything (FX_R04.28) |
| N6 | The view shows a velocity for a wreck after a crash. `World.java` lines 258–261 are unchanged; read only, not run again | **Later wave** (W4, wrecks) |
| N9 | The gravity factor does not scale the escape speed. Unchanged; read only | **Later wave**, when the rules can be changed |
| N12, W2 N4, W2 N12 p3, W2 N13 | Small items: no lab scene for ship collisions, `Respawns.pushAside`, moons around moons, two `Damaged` in Classic, double landing reports, the label for the state sum, free bodies that do not collide with ships (planned for W4) | **Later wave** |
| N25 (new) | A wording slip in `0035` line 64 | Any time, together with N24 |

Closed, or nothing to do:

- **Fixed:** N10 (`58466ee`; read, not run), N13 (`92ba40d`), N17 (`92ba40d`, now part of B4), N19, N20 (T5), N22 (G2) and N23 (G3).
- **Nothing to do:** N4 (nothing breaks) and N15 (a guard against regression, not proof of B1).

### G7. New notes

**N24. B4's list of deviations lacks the fighter's mass.** (Notering)

- **Where.** The specification sets the fighter at 100 mass units (`kravspecifikation.md` lines 52 and 158). The built fighter weighs 10 plus 1 in fuel (`fighter.json` line 6; `0021` line 15). Neither `0035` (lines 50–57) nor `omfang.md` (line 72) mentions this.
- **Why it matters.** Both lists give the shot's mass as 0.05 instead of 0.5. On its own, that reads as if shots knock ships ten times less. In fact the ratio is almost the same: 0.0045 against 0.005. Calculated, one hit would change a fighter's speed by 0.05 · 600 / 11 = 2.7 e/s, against chapter 21's "a little over 2" (0.5 · 450 / 100 = 2.25 e/s). The customer should see both numbers when he decides on B4. W4 needs them for FX_R05.03.

**N25. `0035` line 64 places the brawl in Grottan.** (Notering, trivial) The list is headed "with fighters in Grottan". My brawl was run in my own 1 600 × 1 600 box with corners, a planet and a moon (O1). The figure, 0.000 e, is right.

### G8. Not checked

- The window, the sound and the feel. Whether the stream of bumps in N16 can be heard is for the testers to judge.
- A real match for three or four players. I have built these situations, not played them.
- `./gradlew quick` in the repo. I ran `:sim:test` in clean copies, and the lab.
- My earlier case programs at `974ce11`. The code is the same as at `3a8da92`, where I ran them.
- N6, N9 and N10: I read the code, but did not run them again.
- The step time, because of the load (G4).

### G9. The gate

**From the physics side the gate can be passed.** No blocker or flaw is open.

Before the playtest, I recommend:

- the bump sound for resting ships (N16), or a warning to the testers;
- the one-line fix in `0023` (N7);
- the mass row in B4's list (N24).

The customer's questions are N2, N3, N5, N8 and N14, together with B4's list. Everything else can wait for a later wave. The gate is passed only when the customer has signed the human check.
