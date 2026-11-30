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
