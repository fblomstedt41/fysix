# Telemetrianalytikerns rapport, W3

Datum: 2026-11-30. Granskad commit: `dc3eca1`. Arbetskopian var ren när jag började. `ai`, `sim`, banorna och datafilerna är oförändrade sedan `df82e12`, där långkörningen kom in. Under granskningen har någon annan ändrat i `client-core` och lagt till `spelprov-protokoll.md`; de ändringarna är inte mina, och jag har inte granskat dem. Dator: macOS, hårt belastad under körningarna.
Skriven av granskningsagenten `telemetrianalytiker`. Jag har inte ändrat kod, tester, krav eller datafiler. Det enda jag har skrivit i repot är den här filen.

**Utfall: 0 Hinder, 3 Brister, 10 Noteringar.**

**Grinden kan för min del passeras.** Vågens automatiska bevis håller: 1 000 botmatcher utan ett enda låst läge, och 2 340 matcher till med andra frön och uppställningar gav inte heller något. Fysiken gjorde inget konstigt utom en sak: en falsk slungbonus i steget där ett skepp kommer tillbaka (B1). Den ändrar farten med under 0,3 e/s, men räknas som en "slunga" i matchstatistiken. Det som ligger närmast ett låst läge finns utanför provet: mot ett skepp som landar och står still i Grottan blir boten inte klar (B3, samma sak som B1 i `spelprov-protokoll.md`, nu mätt).

Det mesta som ser underligt ut i siffrorna kommer av att två likadana, helt förutsägbara botar spelar mot varandra. De skjuter lika fort och dör ofta i samma steg. Efter det kommer båda tillbaka spegelvända, och resten av matchen spelas likadant. Därför blir det många oavgjorda, och därför är matcherna i Grottan nästan identiska. Det säger mer om boten och om provet än om spelet.

**Siffrorna visar inte om spelet är roligt.** De visar hur två enkla botar spelar. Hur det känns att möta boten, och om banorna är rättvisa för människor, avgör spelprovet (avsnitt 6).

## 1. Så gjordes granskningen

| Vad | Hur |
|---|---|
| `./gradlew soak` | Kört en gång, 5 min 49 s. `build/soak/rapport.md` är **tecken för tecken lika** med byggarens körning, och siffrorna stämmer med `docs/adr/0028` |
| Läst | `SoakTest`, `SimpleBot`, `DuelLevelsTest`, `BotWorlds`, de tre banorna, regel-, skepps- och vapenfilerna, `tuning.json`; i `sim`: `World.step`, `Combat`, `Duel`, `Respawns`, `SlingPassages`; `MatchStats`; `docs/adr/0027`, `0028`; planens avsnitt om W3 och verifieringstabellen; kapitel 21 i kravspecifikationen |
| Egen körning (kontrollerat) | Ett program utanför repot (`SoakProbe`) som kör **samma schema som `SoakTest`**: samma ordning av banor, regler och antal spelare, samma frön, samma slumpade första sekund, samma botar. Programmet skriver en JSON-rad per match med alla nedskjutningar, träffar, skott, slungor, återkomster, krockar, och per skepp fart, gas, avtryckare och stillastående. Körningen ger **exakt** soak-rapportens tal: 614/386/0, 9 705 417 steg, vinster per startplats 136/333/96/49 och orsakerna 7 981/42/18 |
| Extra körningar (kontrollerat) | 900 dueller på de riktiga banorna och 900 med startplats 0 och 1 bytta (frö 10 000–10 899). 240 matcher med tre spelare med riktig ordning och 240 med omkastade startpunkter (frö 20 000–20 239). 60 matcher i Grottan med fem sekunders slumpstart. Sammanlagt 3 340 matcher med min egen körning av soak-schemat, omkring 80 timmar speltid |
| Spårning | Positioner och reglage för två utvalda matcher (soak-frö 363 och 956), skrivna varannan eller var femte sekund |
| Bot mot stillastående skepp (kontrollerat) | Ett skepp utan reglage mot boten, på varje bana och regel, med det stilla skeppet på plats 0 och på plats 1, tre frön vardera, tidsgräns 600 s: 36 matcher. Det var `spelprov-protokoll.md` som bad om det |

Ord som förut: **kört**, **läst**, **räknat**, **antaget**.

## 2. Nyckeltal

Från soak-körningen (1 000 matcher) om inget annat sägs. Gränsvärden finns bara för några av måtten. Där inget gränsvärde finns står det vad talet jämförs med.

| Mått | Mätt | Gränsvärde eller jämförelse | Bedömning |
|---|---|---|---|
| Låsta lägen: fel i steg, NaN, skepp i vägg, match utan slut | 0 av 1 000; 0 av 2 340 extra | 0 (planen, W3) | **Håller** |
| Match slut på tidsgränsen 180 s | 0 av 3 340. Längst: 179,1 s (soak-frö 956) | – | Håller, men med liten marginal, se N6 |
| Boten mot ett skepp som står still | Grottan, Modern: 150–204 s, och 2 av 6 inte klara efter 600 s. Tvillingarna och Månringen: 54–70 s | – | B3 |
| Skepp utanför fältet | 0 steg | 0 | Håller |
| Högsta fart | 811 e/s (Tvillingarna, Klassisk); 729 i Modern | Hårt tak 1 500 | Håller |
| Andel tid över fartaket 450 e/s | 0–1,8 % per bana | – | Botarna flyger långsamt |
| Flest skott i luften | 48 | 4 skepp × 12 (`maxLive`) | Håller |
| Återkomst efter förstörelse | 5 557 av 5 557 efter exakt 240 steg vid egen startpunkt | 2 s (`respawn.delay`) | Håller; inga skepp försvinner |
| Krossade, landade | 0 och 0 | – | Botarna landar aldrig |
| Avgjorda / oavgjorda | 614 / 386. Alla 386 slutar med att de sista skeppen förstörs i samma steg | Inget gränsvärde i W3 | N1 |
| Oavgjorda i duell | Grottan 92 %, Tvillingarna 71 %, Månringen 55 % | – | N1, N2 |
| Vinst per startplats, duell (ensidiga nedskjutningar, 1 800 extra dueller) | 48,6–53,1 % för startplats 0 på varje bana och regel, också med bytta startplatser; 95 %-intervallen ligger inom 43–59 % | 50 ± 5 % på speglade banor (planen, W8) | **Ingen skevhet går att mäta** |
| Vinst per startplats, tre spelare (av avgjorda) | Grottan 0/111/0, Tvillingarna 8/84/13, Månringen 28/40/34 | 33 % vardera vore jämnt | N3 |
| Vinst per startplats, fyra spelare | Grottan 0/0/8/4 (av 12 avgjorda), Tvillingarna 30/26/17/21, Månringen 27/23/24/24 | 25 % vardera | Grottan: N2; övriga inom slumpen |
| Matchlängd, medel | Duell: Grottan 72 s, Månringen 95 s, Tvillingarna 120 s. Tre och fyra spelare: Grottan 24 s, övriga 92–102 s | – | N2, N5 |
| Tid till första nedskjutning, median | Duell: 23,6 (Grottan), 26,7–28,7 (Månringen), 36,5–38,2 s (Tvillingarna). Grottan med 3–4: 6,8–7,0 s. Övriga med 3–4: 21,8–27,0 s | – | N5 |
| Andel sekunder med minst en träff | Duell 7–9 %; tre spelare 19–26 %; fyra 25–31 % | – | N5 |
| Längsta tid utan träff i en match | Duell: median 23 s (Grottan), 30 s (Månringen), 40 s (Tvillingarna); max 67,7 s | – | N5, N6 |
| Dödsorsaker (8 041 dödsfall) | Skott från annan 90,6 %, krock med annat skepp 8,6 %, planet eller måne 0,5 %, vägg 0,2 %, eget skott 0 | – | N4, N7 |
| Krock som dödsorsak, duell i Månringen | 63 % av dödsfallen; 98 % av de oavgjorda slutar i en krock | – | N4 |
| Skott per träff | Grottan 1,5; Tvillingarna 3,0–3,2; Månringen 3,7 | – | N7 |
| Slungor per match i Modern (bara äkta passager) | Tvillingarna 3,7; Månringen 2,9; fartvinst i median 7–27 e/s | – | N8; falska slungor: B1 |
| Gas och avtryckare | Gas 19 %, avtryckaren 17 % av tiden i spel | – | N5 |
| Svårighetsstegen | Går inte att mäta: det finns en bot | Planen: från W6 | – |

## 3. Brister

### B1. En falsk slungbonus i steget där ett skepp kommer tillbaka

- **Vad.** Ett skepp som förstörs inom en slungkropps närzon behåller sin passage genom döden. `SlingPassages.follow` minns att skeppet var "inne". När skeppet kommer tillbaka vid sin startpunkt, utanför zonen, räknas det som att passagen tog slut. Skeppet får då en `SlingBonus` med den gamla ingångsfarten och den gamla vridningen, men med sin nya fart, som är nästan noll. Fartvinsten blir därför 0,0 e/s.
- **Var.** `sim/src/main/java/net/force2dev/fysix2/sim/internal/SlingPassages.java:67–79` (grenen `else if (inside[i][b])`). Ingenting nollställer passagen vid förstörelse eller återkomst: `Respawns.comeBack`, `Respawns.java:42–70`, rör den inte, och `follow` anropas inte medan skeppet är förstört. Händelsen räknas i `session/.../MatchStats.java:76` och visas som "slungor" på resultatskärmen (`client-core/.../internal/GameFlow.java:468` i `dc3eca1`).
- **Mätt.** I Månringen med Modern kom 499 av 986 slunghändelser (51 %) i **samma steg** som skeppets återkomst, alla med fartvinst 0,0 e/s, nästan alla vid "mitten". De andra 487 var vanliga passager. I Tvillingarna fanns inga sådana fall. Där förstörs skeppen troligen sällan inom närzonen, 960 e från planetens mitt (antaget).
- **Varför det spelar roll.** Antalet slungor per spelare är ett W3-krav som står som klart (FX_R13.01). Det blir fel i varje match där någon dör nära en slungkropp, och i Månringen är det ungefär varannan "slunga". Kravet på en bonus per passage (FX_R04.14) bryts i ordets mening, även om farten bara ändras med under 0,3 e/s. Att jag hittar det här och inte i labbet beror på att labbet inte har återuppståndelse.
- **Allvar: Brist.** Felet sitter i simuleringen och bör ses av `flyglabb-domare`. Ett labbfall eller ett test behövs: ett skepp förstörs i närzonen och ska inte få någon slungbonus när det kommer tillbaka.

### B2. Långkörningen ger inte de mätdata per match som planen lovar, och rapporten döljer det viktigaste

- **Vad.** Planens tabell över provsorter säger "Många matcher bot mot bot med mätdata per match (`./gradlew soak`)", och min rollbeskrivning räknar med en rad per match. `SoakTest` skriver bara summor till `rapport.md` (`SoakTest.java:172–218`). Rapporten slår ihop skott och krockar till "nedskjuten eller nedkörd av annan" (`:164–167`). Etiketten "body (egen)" betyder "ingen annan", inte "eget skott". Rapporten delar inte upp vinsterna per startplats efter bana och antal spelare, och den visar inte samtidiga dödsfall.
- **Varför det spelar roll.** Alla fynd i avsnitt 4 utom de första raderna syns inte i rapporten. Hit hör att två tredjedelar av duellernas dödsfall sker i samma steg, att startplats 1 vinner för att den startar ensam, att krockar dödar 63 % i Månringens dueller och att halva antalet slungor i Månringen är falska. Jag fick skriva ett eget program för att se dem. Utan uppdelningen kan den som läser rapporten också tro att startplats 1 har en fördel i duell, och det har den inte.
- **Allvar: Brist.** Den stoppar inte grinden. Det räcker att `SoakTest` skriver en JSON-rad per match till `build/soak/` med nedskjutningar (tid, offer, av vem, orsak), skott, träffar, slungor och fart. Rapporten bör dessutom skilja skott från krock och dela upp startplatserna efter antal spelare. Från W6, när botarna och vapnen ändras, behövs det här vid varje grind.

### B3. I Grottan blir boten inte klar med ett skepp som landar och står still

- **Vad (kontrollerat).** Ett skepp utan reglage faller från startpunkten till golvet och landar där. Det står landat 84–97 % av tiden. I Grottan med Modern behövde boten 150, 157, 166 och 204 s för tre nedskjutningar. I två av sex matcher var den inte klar efter 600 s, med en och två nedskjutningar. Den sköt där 155 och 178 skott och träffade 71 och 91 gånger. I Tvillingarna och Månringen tog samma sak 54–70 s i alla 24 matcher. Svårast var det med det stilla skeppet på plats 0, under klippan.
- **Varför (antaget, utifrån koden och protokollets iakttagelse).** Boten svävar strax ovanför målet. Den växlar mellan säkerhetsregeln, som vänder nosen upp från golvet, och siktet, som vill ha nosen nedåt. Därför kommer skotten i korta skurar. Mellan skurarna laddas skölden: efter 3 s utan skada laddar den 10 per sekund, och den rymmer 50. Jag har inte spårat enskilda skott.
- **Varför det spelar roll.** Modern har ingen tidsgräns. En människa som landar i Grottan, en nybörjare eller någon som provar, får en match som inte tar slut av sig själv. Botmatcherna i soak kan inte visa det, eftersom ingen bot landar.
- **Allvar: Brist**, i linje med B1 i protokollet. Ett sätt att visa att det är rättat: lägg samma uppställning, ett stilla skepp mot boten i Grottan, som ett test med en gräns för tiden.

## 4. Noteringar

### N1. Oavgjort kommer av likadana botar som dör i samma steg

- **Mätt.** I duell sker 67 % av alla dödsfall i samma steg som motståndarens, och de två skjuter då ner varandra. Med tre och fyra spelare är det 32–33 %. Alla 386 oavgjorda slutar så.
- **Varför (räknat och spårat).** Botarna siktar perfekt med förhåll, skjuter lika fort och tänker på samma steg (`SimpleBot.java:44`). Skotten från ett skepp som just dött flyger vidare och träffar. Efter ett ömsesidigt dödsfall kommer båda tillbaka samtidigt, vid spegelvända startpunkter, med farten noll. Nästa liv spelas då likadant: i soak-frö 3 och 18 (Tvillingarna) sker de tre dödsfallen efter 35, 76 och 117 s, och båda skjuter 51 skott. Är första nedskjutningen ömsesidig blir hela matchen nästan alltid oavgjord. Slumpsekunden i början påverkar bara första livet.
- **Bedömning.** Det här är botens och provets egenskap. Mellan människor, eller mot boten, bör samtidiga dödsfall vara ovanliga, men det kan bara spelprovet visa (fråga 5). Regeln att ett dött skepps skott flyger vidare är rimlig.

### N2. Grottan spelas nästan likadant varje gång

- **Duell.** 103 av 112 matcher oavgjorda. Varje match varar 71–74 s, och de tre liven är 23–24 s vardera. De extra duellerna gav samma bild: 26 av 300 avgjorda med banans startplatser och 24 av 300 med bytta.
- **Tre spelare.** Startplats 1 vinner **111 av 111**, på 23–25 s. Den skjuter inte ett skott efter slumpsekunden, och den varken träffar eller blir träffad. Startplats 0 och 2 börjar på samma sida om pelaren, 1 600 e isär, och dödar varandra tre gånger. Startplats 1 hinner inte fram förrän det är över; i duell tar vägen över pelaren omkring 20 s. Med fem sekunders slumpstart blev det likadant: 19 av 19.
- **Fyra spelare.** De två på var sida dödar varandra. Efter 24 s är alla fyra slut i 98 av 110 matcher, och startplats 0 och 1 vinner aldrig.
- **Bedömning.** Att "1 000 matcher" ska betyda 1 000 olika matcher stämmer i bitar men inte i innehåll (`docs/adr/0028`, rad 22). Grottans 333 matcher har bara 28 olika förlopp, räknat som vem som dödar vem och i vilken ordning, och de tre vanligaste står för 209 av dem. Tvillingarna har 225 olika förlopp och Månringen 248. För att hitta låsta lägen i Grottan säger körningen därför mindre än talet antyder. En slump som varar hela matchen, till exempel botens tankesteg förskjutet med ett frö, skulle ge mer spridning. Med människor är Grottan med tre spelare troligen ändå skev, se N3.

### N3. Med tre spelare vinner den som börjar ensam, oavsett startplatsens nummer

- **Mätt.** Det är tre-spelarmatcherna som ger startplats 1 dess övervikt i soak-rapporten: 235 av dess 333 vinster. I duell vinner startplats 1 i 49 av 92 avgjorda och med fyra spelare i 49 av 204.
- **Prov (kontrollerat).** Jag kastade om startpunkterna så att den ensamma platsen fick nummer 0. Då vinner startplats 0 i stället: i Grottan 80 av 80 (förut 0), i Tvillingarna 61 av 76 (förut 1 av 78). Fördelen följer alltså platsen på banan, inte numret, och varken simuleringens ordning eller botens val av mål gynnar ett nummer.
- **Duell.** Inget går att mäta. Med bytta startplatser blir de ensidiga nedskjutningarna 48,6–53,1 % för startplats 0 på alla tre banorna, med 95 %-intervall på högst ±6 punkter. Banorna är rättvisa för två.
- **Varför.** Plats *i* är startpunkt *i* för alla antal spelare (`Ships.java:138`). Hörnen i Tvillingarna och de två sidorna i Grottan gör att tre spelare alltid blir två mot en på samma sida. I Månringen är det nästan jämnt med banans ordning (sammanlagt 32/38/30 % på 172 avgjorda), men inte med andra tre av de fyra punkterna (25/51/24 %).
- **Bedömning.** Banformatet har bara en lista med startpunkter och kan inte ge tre spelare andra punkter än två eller fyra. Det går alltså inte att rätta med banornas data i W3. Startpunkter per antal spelare eller per lag hör till W8 (FX_R07.14). Om tre spelare vid samma dator ska vara en del av W3-spelet bör spelprovet pröva det (fråga 3).

### N4. I Månringen kör botarna ihjäl varandra

- **Mätt.** I 712 dueller i Månringen (soak och extra körningar) är 63 % av dödsfallen krockar mellan skepp, i en mötesfart på i median 508–515 e/s. I soak-körningen förstörde 321 av 374 dödliga krockar båda skeppen. Av de oavgjorda duellerna i Månringen slutar 411 av 420 i en sådan krock. I Tvillingarna och Grottan är krockarna nästan noll i duell.
- **Varför (läst och spårat).** Botarna startar i norr och söder och siktar rakt på varandra genom planeten. De faller mot den, vänder när banan slutar på planeten, glider runt den och möts. Boten undviker planeter och väggar men inte andra skepp; att undvika krockar är W6 (FX_R12.02). En krock i 500 e/s ger (500 − 20) × 0,3 = 144 i skada, och det är nästan hela sköld och skrov (150).
- **Bedömning.** Det är boten som gör så. Om en frontalkrock ska ta båda skeppen är en fråga för spelprovet (fråga 4).

### N5. Boten är långsam och står still, och en människa kommer att se det

- **Regeln** (`SimpleBot.java:116`): boten gasar bara när målet är längre bort än 600 e och när den inte redan närmar sig fortare än 150 e/s. Den mäter då mot motståndarens fart, inte sin egen. Inom 600 e gasar den bara när säkerhetsregeln slår till.
- **Följder (spårat).** I soak-frö 363 kommer startplats 1 tillbaka vid (8100, 1000) och står **helt still i 22,9 s**, med farten 0,0 och utan att skjuta. Motståndaren glider under tiden emot den i 200 e/s från andra sidan banan. En människa som närmar sig får se samma sak. Inom 600 e står boten och byter skott utan att väja.
- **Takten.** I duell tar det 24–38 s till första nedskjutningen, och 7–9 % av sekunderna har en träff. I en duell i Tvillingarna är den längsta tiden utan träff i median 40 s, och det är i stort sett vägen från startpunkten fram till motståndaren. Banorna är 9 000, 7 000 och 11 000 e breda. Startvärdet för en duellbana i kapitel 21 är 3 000–6 000 e.
- **Bedömning.** Startvärdet är ett förslag och inget krav, och en människa flyger fortare än boten. Men den som spelar mot boten kommer att märka både väntan och den stillastående boten (fråga 1 och 2).

### N6. Planeten emellan ger dödläge

- **Vad (läst och spårat).** Boten prövar fri sikt bara mot väggar (`SimpleBot.java:103`, `301–314`), inte mot planeter. När motståndaren står på andra sidan planeten vill boten flyga rakt igenom den, medan säkerhetsregeln vänder den bort. I soak-frö 956 (Månringen, Modern) svävade båda botarna från 125 till 170 s strax ovanför ytan, på var sin sida och 1 200 e isär. Ingen sköt i över 60 s. Matchen slutade efter 179,1 s med en krock, 0,9 s före provets tidsgräns.
- **Hur ofta.** Mer än 45 s utan en träff i 4–5 % av duellerna i Tvillingarna och Månringen (67 av 1 424). Grottan har inga planeter och inga sådana fall.
- **Varför det spelar roll.** Modern och Klassisk har ingen tidsgräns (`timeLimit: 0`). Ett sådant läge mellan två botar slutar bara av en slump. Spelets uppställning kan ställa två botar mot varandra, och den som tittar på en sådan match kan få vänta länge. Mot en människa som gömmer sig bakom planeten blir boten lätt att lura.

### N7. Botarna dör nästan bara av varandra och sällan av banan

90,6 % av dödsfallen är skott från andra och 8,6 % krockar. Planeter och månar tar 0,5 %, väggar 0,2 % (också i Klassisk, där väggarna dödar), och ingen bot har träffat sig själv. Säkerhetsregeln fungerar. Skott per träff är 1,5 i Grottan och 3,0–3,7 på de öppna banorna. I Grottan faller skytten, skottet och målet lika fort, så boten behöver troligen inte räkna med tyngden (antaget). Två av tre skott träffar i Grottan, och det är mycket. Mot en människa som rör sig oförutsägbart lär det bli färre träffar (antaget).

### N8. Slungan används, men lite

I Modern ger äkta passager i snitt 3,7 slungor per match i Tvillingarna och 2,9 i Månringen. Fartvinsten är 7–11 e/s i median vid månarna och de små planeterna och 27 e/s vid Månringens mittplanet, alltså 5–10 % av botarnas vanliga 150–300 e/s. Botarna söker inte slungor, och siffrorna säger inget om hur människor använder dem.

### N9. Det jag letade efter men inte hittade

Inga skepp fastnade i väggar eller hamnade utanför fältet, och inga tal blev NaN. Ingen fart växte utan gräns, och antalet skott gick aldrig över 4 × 12. Ingen återkomst uteblev eller kom fel, och bara 3 av 5 162 dödsfall kom inom 3 s efter en återkomst, så ingen ligger och väntar vid startpunkterna. Att boten aldrig skjuter på ett skyddat skepp (FX_R12.10) kan jag inte se i händelserna, eftersom de inte säger vem boten siktar på. Simuleringen släpper inte igenom skada på ett skyddat skepp (`Combat.java:253`), och själva regeln prövas av `SimpleBotTest`. Två körningar av `soak` gav samma rapport, och mitt eget program räknade fram samma tal. Långkörningen kan alltså upprepas.

### N10. I Grottan med Klassisk dör ett skepp som inte gasar efter 3,1 s

Startpunkterna ligger 194 e över golvet eller klippan, och dragningen nedåt är 40 e/s². I Klassisk dödar väggarna. Ett skepp utan reglage når golvet efter 3,1 s och dör där. Efter en återkomst är det 1,1 s efter att skyddet tagit slut. Efter tre liv har matchen tagit 13,3 s, utan ett skott. Så ska Klassisk fungera, men en nybörjare som tar en sekund på sig att hitta gasen hinner inte mycket. Det får spelprovet visa.

## 5. Det jag inte kan avgöra

Om spelet är roligt. Om boten känns rättvis, för svår eller för lätt. Hur stora banorna känns med människor. Allt i avsnitt 4 som gäller känsla bygger på botmatcher. Människor flyger annorlunda, så andelen oavgjorda, tiden till första nedskjutningen och fördelen för den ensamma startplatsen kan bli helt andra.

## 6. Frågor till spelprovet

1. **Boten.** Den står still när du närmar dig, väjer aldrig för skott, siktar perfekt och kör rakt in i dig (N4, N5, N6). Märks det? Känns den som en motståndare eller som en måltavla? Hur många av tio dueller vinner en van spelare mot den på varje bana? Fastnar den ovanför planeten om du gömmer dig på andra sidan i Månringen, och blir den klar med dig om du landar i Grottan (B3)?
2. **Banornas storlek.** Mellan botar dröjer det 24–38 s till första nedskjutningen i en duell, och bara var tolfte sekund har en träff. Känns Tvillingarna (9 000 e) och Månringen (11 000 e) för stora för två, eller är vägen fram en del av nöjet? Startvärdet säger 3 000–6 000 e.
3. **Tre spelare.** Bland botar vinner den som startar ensam på sin sida i 80–100 % av matcherna, i Grottan utan att skjuta ett enda skott. Gör människor likadant och väntar ut de andra? Känns det orättvist för de två som börjar nära varandra?
4. **Krockar.** En frontalkrock i 500 e/s förstör båda skeppen. I Månringen är det så de flesta botar dör. Händer det mellan människor, och känns det rätt att båda förlorar ett liv?
5. **Oavgjort.** När de sista skeppen förstörs i samma steg blir matchen oavgjord, och det händer i två av tre botdueller. Händer det mellan människor? Känns ett oavgjort slut snöpligt, och syns det tydligt på resultatskärmen?

## 7. Att göra om körningarna

Programmen och data ligger utanför repot, i scratchpad-mappen (den kan tömmas vid omstart):

- Programmet: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26/fd4bfa21-d20a-4a42-98a5-0c48b985dab4/scratchpad/probe/SoakProbe.java`, med `TraceProbe.java` för spårning och `PassiveProbe.java` för boten mot ett stilla skepp (utfallet i `passive.txt` i samma mapp). Det kompileras mot `ai/`, `sim/` och `format/build/classes/java/main` och Jackson. Argument: assets-mapp, utfil, antal matcher, första frö, antal slumpsteg, banor, `players=…`
- Analysen: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26/fd4bfa21-d20a-4a42-98a5-0c48b985dab4/scratchpad/analyse.py`, `nonmutual.py`, `ram.py` och `timeline.py` i samma mapp
- Data, en rad per match: `soak1000.jsonl`, `duo-orig.jsonl`, `duo-byte.jsonl`, `trio-orig.jsonl`, `trio-perm.jsonl` och `grotta-slump5.jsonl` i `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26/fd4bfa21-d20a-4a42-98a5-0c48b985dab4/scratchpad/probe/`
- Banor med bytta eller omkastade startpunkter: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26/fd4bfa21-d20a-4a42-98a5-0c48b985dab4/scratchpad/levels/`


---

## Gate review at 974ce11 (2026-11-30)

Reviewed commit: `974ce11`. Written by the review agent `telemetrianalytiker`, in English at the customer's request. The sections above are kept as they were. I have not changed code, tests, requirements or data, and I have not committed. This section is the only thing I wrote in the repository. During the review four other reports in this folder (`arkitektur.md`, `bilder.md`, `flyglabb.md`, `spelprov-protokoll.md`) changed in the working tree. That was other reviewers' work, and I have not read or judged those changes. No source file changed.

Labels as above: **B** = Flaw (Brist), **N** = Note. The numbering continues from the earlier sections.

**Outcome: 0 Blockers, 1 Flaw, 4 Notes.** B1 and B3 are fixed and B2 is mostly fixed. The fix for B3 brought a new flaw, B4. Below 300 e the bot now always backs away without firing. In Månringen that makes bot duels drag on: 34 of the soak's matches hit its 180 s limit. It also makes the bot easy to beat by staying close.

**The numbers do not show whether the game is fun.** They show how two simple bots play each other. Whether the bot feels fair, and how people fly, only the playtest can tell (G7).

### G1. How I checked

| What | How |
|---|---|
| `./gradlew soak` | The caller's run at `974ce11`: `build/soak/rapport.md` and `matcher.jsonl`, read in full. I ran it once more myself (3 min 9 s), and both files came out byte for byte the same. |
| My own replay of the soak | The probe from section 7, extended with ship overlap, step jumps, resting contacts between ships and end positions. It runs **the soak's exact schedule** (levels, rules, player counts, seeds, random first second). At `974ce11` it reproduces **every one of the 1,000 rows** in `matcher.jsonl`: steps, winner, time-out, and the shot, ram and own counts, with 10,717,502 steps in total. At `dc3eca1` it reproduces my earlier run row by row (614/386/0, 9,705,417 steps). |
| Attribution runs (checked) | `sim` and `ai` built from `git archive` of `dc3eca1`, `58466ee`, `b4aa996` and `92ba40d` into the scratchpad. `3a8da92` and `974ce11` have the same `sim`, and `ai` is the same from `58466ee` to `974ce11`. Seven combinations × 1,000 soak matches. |
| Extra Månringen duels (checked) | 333 duels with new seeds (10,000–12,999, soak schedule filtered to Månringen with two players), in five variants: old and new code, and two scratch copies of the bot (G3). |
| The 34 time-out matches without the limit (checked) | Replayed with a 1,200 s limit. |
| Traces (checked) | Soak match 902 (Månringen, Modern, duel; no kill in 180 s) and 561 (scratch combination, see N11). |
| Bot against a stationary ship (checked) | As before (section 1): 36 matches over all levels, rules and both slots, plus 40 in Grottan, Modern (20 seeds × 2 slots), 600 s limit. |
| Aggressive copy against the bot (checked) | A scratch copy of the current bot that closes to 150 e and never backs off, against the shipped bot: 3 levels × 2 rule sets × 2 slots × 10 seeds = 120 duels. The same against the old bot (`dc3eca1`): 120 more. |
| Read | `git show` of `58466ee`, `b4aa996`, `92ba40d`, `3a8da92`, `974ce11` for `sim`, `ai` and `SoakTest`; `SimpleBot`, `ShipCollisions`, `SlingPassages`, `World.step`, `Duel`, `DuelSetup`, `GameMatch`; `docs/adr/0035`; the rule files. |

In total about 9,050 matches, all outside the repository (G9).

### G2. Key figures

From the soak (1,000 matches) unless stated otherwise. The `dc3eca1` column is my earlier run, which the replay reproduces exactly.

| Measure | `dc3eca1` | `974ce11` | Limit or comparison | Assessment |
|---|---|---|---|---|
| Lock-ups: failed step, NaN, ship in a wall or outside the field | 0 | 0; also 0 in the 7,665 other replayed matches | 0 (plan, W3) | **Holds** |
| Matches ending on the soak's 180 s limit | 0 | **34**, all in Månringen (26 duels, 4 with three players, 4 with four) | The shipped rule sets have no time limit (`timeLimit: 0`) | **B4** |
| The same 34 matches without the limit | – | All end: median 210 s, longest 342 s | – | Not a lock-up |
| Månringen duels: mean length | 96 s | 132 s | – | B4 |
| Månringen duels: longest stretch without a kill of 90 s or more | 0 of 112 (longest 75 s) | **21 of 112** (longest 179 s) | – | B4 |
| Månringen duels, 333 new seeds: time-outs; mean length | 0; 94 s | **76 (23 %)**; 131 s | – | B4 |
| Ships overlapping after a step (pair in play) | none | none (largest 0.0 e) | 0.1 e (`DamageTest`) | Holds |
| Steps of resting contact between ships | 0 | 0 | – | Holds; but see N11 |
| Largest step jump beyond the ship's speed | – | 0.000 e in the three largest candidates | – | Holds |
| Sling bonus in the step a ship comes back | 499 | **0** | 0 | **B1 fixed** |
| Real sling passages per match, Modern | Tvillingarna 3.7, Månringen 2.9 | 4.3, 3.4 | – | Bots do not seek slings |
| Largest damage from one shot | 36.4 | 38.1 | 150 destroys a fresh fighter | No one-shot kills between bots |
| Top speed; share of time above 450 e/s | 811 e/s; 0–1.8 % | 824 e/s; 0–2.0 % | Hard cap 1,500 | Holds |
| Most shots in flight | 48 | 48 | 4 × 12 (`maxLive`) | Holds |
| Respawns | All after exactly 240 steps at own spawn | 5,556 of 5,556, the same | 2 s | Holds |
| Deaths: shot / ram / body / wall | 90.6 / 8.6 / 0.5 / 0.2 % | 92.2 / 7.0 / 0.5 / 0.2 % | – | N7 stands |
| Duels: deaths in the same step as the opponent's | 67 % | 64 % | – | N1 stands |
| Duels: one-sided kills by slot 0 | 48.6–53.1 % (1,800 extra duels) | Grottan 50.2, Månringen 50.4, Tvillingarna 49.1 % (95 % intervals within 45–55) | 50 ± 5 % (plan, W8) | **Holds** |
| Three players: wins by the slot that starts alone (slot 1) | Grottan 111/111, Tvillingarna 84/105 | 111/111, 82/103 | 33 % would be even | N3 stands |
| Four players, Grottan: drawn | 98 of 110, 24 s | 98 of 110, 24 s; 109 of 110 matches identical | – | N2 stands |
| Shots per hit | Grottan 1.5; Tvillingarna 3.0–3.2; Månringen 3.7 | 1.5; 3.2–3.4; **4.4** | – | Månringen worse (B4) |
| Bot against a stationary ship, Grottan, Modern | 150–204 s, 2 of 6 unfinished after 600 s | **55–70 s, 40 of 40** | – | **B3 fixed** |
| Difficulty steps | Not measurable: one bot | Same | From W6 | – |

### G3. What changed in the soak, and why

**The change comes from the bot, not from the collisions.** Each row is the full soak schedule (1,000 matches) with `sim` and `ai` taken from the commits named.

| `sim` from | `ai` (bot) from | Decided / drawn | Time-outs | Månringen duels, mean | Rams as share of Månringen duel deaths |
|---|---|---|---|---|---|
| `dc3eca1` | `dc3eca1` | 614 / 386 | 0 | 96 s | 61 % |
| `974ce11` | `dc3eca1` | 616 / 384 | 1 (Tvillingarna; N11) | 95 s | 60 % |
| `dc3eca1` | `974ce11` | 625 / 375 | **37**, all Månringen | 137 s | 45 % |
| `58466ee` | `974ce11` | 616 / 384 | 29, all Månringen | 128 s | 52 % |
| `b4aa996` | `974ce11` | 609 / 391 | 34, all Månringen | 132 s | 54 % |
| `92ba40d` / `974ce11` | `974ce11` | 609 / 391 | 34, all Månringen | 132 s | 54 % |

- **The new bot on the old simulation** already gives the time-outs and the longer Månringen duels. **The new collision code with the old bot** gives the old figures.
- The collision commits change the count only through chaos: a small change early in a match changes the rest of it (29, then 34). `92ba40d` and `3a8da92` do not change a single soak match: the step totals are identical, 10,717,502.
- **Within the bot, the standoff rule is the cause** (`SimpleBot.java:38`, `:112–115`, from `58466ee`). On the 333 new-seed Månringen duels, a scratch copy of the current bot with the standoff set to 0 plays exactly like the old bot: 333 of 333 matches identical, 0 time-outs, 94 s. The other bot change, raising the aim for a landed target (`:271–274`), never comes into play between bots, because no bot ever landed in any of the runs.
- **The four-player Grottan draws are not new.** They are N2: the two ships on each side kill each other, and all four are gone after 24 s in 98 of 110 matches. 109 of these 110 matches are identical to `dc3eca1`. The new per-row report only makes them visible.
- **Slot 1 winning 225 of 306 three-player matches is not new either.** It is N3 (235 before). Slot 1 is the start point that is alone on its side in Grottan and Tvillingarna. In Månringen the three slots win 30/32/30.
- **Counting time-outs.** A match at the time limit goes to the side with the most lives left (`Duel.java:46–47`, `:52`). Of the 34, 5 were decided that way and 29 were tied. They are therefore counted inside the 609 and 391, not beside them.

### G4. Status of B1–B3

**B1, the false sling bonus: fixed (checked).** `World.java:187` calls `SlingPassages.forget` (`:39`) for every destroyed ship. In the soak, sling bonuses in the step where the ship comes back fell from 499 to 0. The one remaining bonus of 0.0 e/s is a real passage in another step. There is a test, `SlingBonusTest.java:271`. The physics judge measured the same thing (`flyglabb.md`, N10).

**B2, the soak's data: mostly fixed (checked).**

What is now there:
- `matcher.jsonl` has one row per match, with level, rules, players, steps, winner, time-out and kills by shot, by ram and "own" (`SoakTest.java:181`).
- The report splits shots from rams and splits start slots by player count (`:226`).
- With this the caller found the Månringen time-outs and the Grottan draws without my help.

What is still missing:
- the time, victim and killer of each kill;
- shots, hits, sling passages and speeds;
- deaths in the same step, and start slots by level.

So time to first kill, shots per hit, sling use, speed against the soft cap and the cause of a time-out all still need an outside program. See N12.

**B3, the bot cannot finish a landed ship in Grottan: fixed (checked), but the fix causes B4.**
- In Grottan with Modern the bot now finishes a stationary ship in 55–70 s in all 40 matches (20 seeds, both slots), with 3 kills each. Before it took 150–204 s, and 2 of 6 were unfinished after 600 s. The other levels and rules are as before (54–71 s; Grottan with Klassisk 13.3 s, N10).
- `DuelLevelsTest.java:89` tests this with the stationary ship in slot 0.
- **The standoff is what fixes B3.** A scratch copy with only the raised aim was unfinished after 600 s in 3 of 20 matches, and most others took 100–570 s.

### G5. New findings

#### B4. Below 300 e the bot always backs away without firing, which drags out Månringen bot duels and makes the bot easy to beat up close

- **What (read).** `SimpleBot.java:112–115`: when the target is nearer than `STANDOFF` = 300 e (`:38`), the bot turns its nose away, thrusts at full and does not fire. This applies to every target, flying or landed. It was added in `58466ee` to fix B3.
- **How it plays out (traced, soak match 902, Månringen, Modern, duel).** From 25 s to the end both bots stay 40–230 e above the centre planet's surface (radius 600 e). A cycle of about 5.5 s repeats:
  1. At 600–900 e apart, both fire a short burst. The bot checks the line of sight only against walls, not the planet (N6), and its aim leaves out the pull on a shot at a flying target.
  2. The planet rule turns them away from the surface.
  3. They close in. Below 300 e both turn away and thrust.
  4. They pass each other at 36–54 e (touching is 12 e) and separate.

  The match had 454 shots, 31 hits and **no kill in 180 s**. Without the limit, the first kill came at 183 s. Before the change, most deaths in Månringen duels were head-on crashes that destroyed both ships (61–65 %, N4).
- **Measured.** In Månringen duels:
  - 21 of 112 soak duels now have 90 s or more without a kill (before: 0). On 333 new seeds, 76 (23 %) reached 180 s (before: 0).
  - Passes within 300 e rose from 3.5 to 8.7 per match, and near misses (closer than 100 e without touching) from 0.7 to 6.3.
  - Both ships are within 400 e of the planet's surface 46 % of the time (before: 24 %).
  - Shots per hit went from 2.9 to 6.2 (the 333 new-seed duels; 3.7 to 4.4 over all Månringen soak matches).
- **Aggressive copy against the bot (checked).** A scratch copy of the bot that closes to 150 e and never backs off, against the shipped bot, over 40 duels per level:

  | Level | Against the current bot (wins : losses) | Against the old bot (wins : losses) |
  |---|---|---|
  | Månringen | **25 : 8**; kills by shot 75 : 50 | 6 : 10 |
  | Tvillingarna | 13 : 4 | 3 : 15 |
  | Grottan | 0 : 2 | 0 : 2 |

- **Why it matters.**
  - The duel menu lets every seat be a bot (`DuelSetup.java:80`), and Modern and Klassisk have no time limit. So a bot-against-bot duel in Månringen will often run 3–6 minutes, with long stretches without a kill.
  - A person meets the same rule. Up close the bot turns tail and stops shooting, and staying close is the obvious way to beat it. The playtest is to judge exactly this bot (FX_R12.13, `spelprov-protokoll.md`).
  - The soak no longer gives a clean signal. When time-outs are normal, a real lock-up that ends on the limit would not stand out.
- **A hint, not a design (checked, scratch copy only).** A copy that backs away only from a **landed** target (`distance < STANDOFF && other.landed()`) fixed B3 just as well: 20 of 20 stationary-ship matches in Grottan ended in 66–76 s. In the 333 Månringen duels it played exactly like the old bot (0 time-outs, 94 s). Two cautions:
  - It would bring back the old bot's behaviour between flying ships, including the glued pair in N11.
  - I have not run it on the full soak.
- **Severity: Flaw.** It is not a Blocker. Every match ends, the soak's checks pass, and what it does to people needs the playtest. It should be fixed in the wave, or accepted by the customer, and preferably before the playtest judges the bot.

#### N11. With the new collision code, two bots that do not back off can stay touching for a long time

- **What (traced).** With the new `sim` and the old bot, soak match 561 (Tvillingarna, Klassisk, duel) went like this:
  - At 66 s the ships crash at 272 e/s, and neither is destroyed.
  - From 70 s to the limit at 180 s they stay **touching**, 12 e apart, which is the sum of their radii. They drift together near the east planet with 8,273 contact events below 5 e/s, and neither fires.
  - In the same match at `dc3eca1` the ships do not stay together, and the match ends at 108 s.

  A second case is match 534 (four players): 28 s of contact. That is 2 of 1,000 matches.
- **Why (read, partly assumed).** Since `b4aa996`, ships that touch without closing in give no impact (`ShipCollisions.java:106`), and only overlap is pushed apart (`:58`). Two ships falling together stay together, which is physically reasonable. The old bot does not thrust inside 600 e except to escape danger. With a target 12 e away its aim jumps about, so it never fires. I assume the old code did not show this because it put ships back where they touched in every step (H1 in `flyglabb.md`), but I have not traced it.
- **Where it stands.** The shipped bot backs away below 300 e, so this never happened in 1,333 matches with the current code (0 resting contacts). It is hidden by the very rule B4 is about. A fix for B4 that narrows the standoff may bring it back.
- **Assessment: Note.** People will most likely fly apart. After the B4 fix, check resting contacts between ships in the soak.

#### N12. What is still missing from the soak's data (the rest of B2)

The soak's per-match row cannot show why a match stalls or who killed whom when. For this review I again had to replay the whole schedule with my own program. From W6, when bots and weapons change, every gate will need these per match:
- each kill's time, victim, killer and cause;
- shots and hits per slot;
- sling passages;
- top speed and time above the soft cap;
- resting contacts between ships;
- the longest stretch without a kill.

A per-level split of start slots in the report would also show N3 directly. This does not stop the gate.

#### N13. The collision and shot changes: what I looked for and did not find

In the 1,000 soak matches and in the variant runs:
- no pair of ships in play overlapped after a step, and the largest overlap was 0.0 e;
- no ship jumped further than its speed allows. My coarse measure, distance moved minus the end-of-step speed, gave at most 1.8 e (1.7 e at `dc3eca1`). The three largest cases were 0.000 e when measured against the higher of the speeds before and after the step;
- no ship ended up in a wall or outside the field, and no number became NaN;
- no respawn failed.

The shot's own speed cap (`0035`) did not show between bots. The largest damage from one shot was 38.1, against 36.4 before. No shot did 50 or more, and bots never went faster than 824 e/s. The one-shot kill that `0035` describes therefore does not happen between bots. Bots never pushed each other or rested against each other with the shipped bot, so **the soak does not exercise the new code paths for pushing and stacking** (H1, B5, B6 in `flyglabb.md`). The physics judge's tests cover them.

#### N14. A correction to N4 above

N4 says a crash at 500 e/s gives (500 − 20) × 0.3 = 144 damage. The physics judge has shown this is wrong (`flyglabb.md`, N7). Energy is counted in thousands, so the damage is (½ · 5.5 · 500² / 1000 − 20) · 0.3 ≈ 200. Both ships are destroyed from 442 e/s. The conclusion stands: a head-on crash at Månringen's usual 500 e/s destroys both. Rams are now 49–54 % of the deaths in Månringen duels, against 61–65 % before, because of B4.

### G6. The earlier notes at 974ce11

| Note | Status |
|---|---|
| N1, mutual kills | Stands: 64 % of duel deaths are in the same step as the opponent's |
| N2, Grottan plays alike | Stands, unchanged (G3) |
| N3, the lone start wins with three players | Stands, unchanged (G3) |
| N4, rams in Månringen | Fewer rams because of B4; figures corrected in N14 |
| N5, slow bot | Stands: gas 25 % and trigger 17 % of the time in play |
| N6, the planet in between | Worse: B4 adds a planet-hugging stalemate |
| N7, deaths mostly from each other | Stands (G2) |
| N8, slings | Stands: 3.4–4.3 real passages per match in Modern, median gain 9–11 e/s |
| N9, things not found | Stands, with N13 added |
| N10, Grottan with Klassisk | Unchanged: 13.3 s for a ship without controls |

### G7. Questions for the playtest

1. **Close to the bot.** Fly within about 300 e of the bot. Does it turn and run without shooting? Can you win just by staying on its tail? Would you notice and use that? (B4)
2. **Månringen against the bot.** How long does a duel take, and does it end up as circling low over the planet with few hits? (B4, N6)
3. **Landing in Grottan.** Land and sit still. Does the bot finish you in about a minute (55–70 s between bots), and does its backing off and hovering look sensible? (B3)
4. **Ships touching.** Two people: bump and push each other, and fly side by side touching. Do the ships move together as you expect, and do they ever seem stuck to each other? Bots never do this, so only people can show it. (N11, N13)
5. **Three or four in Grottan.** Question 3 in section 6 is still open. Does the player who starts alone win by waiting, and does a four-player match end within half a minute? (N2, N3)

### G8. What I could not check

- Whether the game is fun, and how the bot feels. Whether people use the bot's backing off (B4), and whether people's ships ever stay stuck together (N11).
- The pushing and stacking of ships in play. The shipped bots never touch for long, so the soak shows nothing about it (N13).
- The scratch variant of the bot (backing off only from landed targets). I ran it only in 20 stationary-ship matches and 333 Månringen duels, not on the full soak and not against people.
- Who the bot aims at, so FX_R12.10 still rests on `SimpleBotTest` (as in N9).
- The client changes in `58466ee`. I did not run `quick` or `check`.

### G9. Programs and data

All in the scratchpad, outside the repository; it may be emptied on restart: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/`.
- Probes in `probe/`: `SoakProbe2.java`, `SoakProbe3.java` (with the filter `-Donly=Månringen:2`), `Trace2.java`, `LongRun.java`, `JumpTrace.java`, `PassiveProbe.java`, `HugProbe.java`.
- Older versions of `sim` and `ai`, and the scratch bots, in `variants/`.
- Data, one row per match, in `out/`:
  - `base`, `simonly`, `botonly`, `s58`, `sb4`, `s92` and `cur.jsonl`;
  - `mr-*.jsonl`;
  - `timeup-1200.txt`, `passive-*.txt` and `hug-*.txt`.
- Analysis scripts: `analyse.py`, `extra.py`, `table.py`, `mr.py`.

**Verdict: no Blocker from telemetry. B1 and B3 are fixed and B2 mostly, but the B3 fix brought a new Flaw, B4 (the bot backs away below 300 e without firing). B4 should be fixed, or accepted by the customer, before the human playtest judges the bot.**
