# Kravspecifikation för nya Fysix

Version 0.2, 2026-11-28. Ersätter version 0.1.

## Sammanfattning

Nya Fysix är ett 2D-spel där man flyger ett skepp med rotation och dragkraft i en värld av planeter, månar, väggar och andra skepp. Gravitationen är spelets huvudmekanik: man faller, går i bana, slungar sig förbi kroppar för att vinna fart, och allt annat i världen (skott, skrot, motorstoft, stjärnstoft) rör sig i samma fält. Spelet byggs som ett nytt projekt i Java med libGDX, med gamla Fysix som referens.

Fem saker skiljer spelet från förebilderna Turboraketti, Gravity Force och XPilot:

1. **Gravitation gjord för spelkänsla.** Varje kropp ställs in med ytgravitation, räckvidd och avtagande i stället för massa och en naturkonstant. Planeter och månar rör sig i fasta banor, så att en passage ger verklig fartvinst.
2. **Allt påverkar allt.** Skott och skrot har massa och knuffar det de träffar, motorstrålen trycker undan saker, och tryckvågor flyttar allt i sin väg.
3. **Kamera som ger överblick.** Nära en stor planet eller ett stort fiendeskepp zoomar kameran ut så att man ser hela situationen.
4. **Skepp med verklig massa och storlek.** Tunga skepp är tröga och knuffar; lätta är kvicka och knuffas. Massan ändras under spel med bränsle, last och utrustning.
5. **Inbyggd editor** för banor och uppdrag, där uppdrag byggs med mål och händelser i formulär utan programmering.

Kraven står i 19 kapitel. Därefter följer byggordningen i elva vågor (kapitel 20), startvärden för avstämning (21), fattade beslut och öppna frågor (22) och spårbarhet till önskemålen (23).

## Om dokumentet

Det här är den kravspecifikation som funktionsspecifikationen från 2007–2010 efterlyste. Underlaget ligger i `docs/underlag/`:

| Källa | Fil | Vad den bidrar med |
|---|---|---|
| Önskemål | meddelanden 2026-11-28 | Spelets inriktning och de fem särdragen |
| Funktionsspecifikationen | `Fysix_fs_rev01p.txt` | Spellägen, skeppsklasser, utrustning, presentation |
| Kodanalysen | `ANALYS.md` | Fel i gamla Fysix som inte får upprepas |
| Spelanalysen | `spelanalys.md` | Hur förebilderna löser samma frågor, med siffror |
| Granskningen | `KRAVGRANSKNING.md` | 55 fynd mot version 0.1, införda här |

**Kraven har en källa: `krav.yaml`.** Kravtabellerna i det här dokumentet genereras ur den med `./gradlew kravGenerate`, och bygget fallerar om de inte stämmer. Ändra aldrig en kravtabell för hand. Vilka tester som visar vilket krav står i `matris.md`.

**Krav-ID** följer schemat från 2007: `FX_RAA.BB`, där AA är kapitel och BB löpnummer. Rader i en tabell som ett krav hänvisar till har ett tredje led, `FX_RAA.BB.CC`. Ett ID byter aldrig betydelse; ett krav som utgår får status struken.

**Prioritet**: *Ska* (spelet är inte färdigt utan det), *Bör* (klart värde, kan vänta), *Kan* (idé att pröva).

**Våg**: W0–W10 enligt kapitel 20. Anger i vilken våg kravet först ska vara uppfyllt.

**Status**: planerad, pågår, klar eller struken. Ett krav får bara vara klart om minst ett test åberopar det eller en mänsklig kontroll är noterad.

**Ursprung** visar varifrån kravet kommer:

| Märkning | Betydelse |
|---|---|
| Önskemål | Det beställaren bett om |
| FS-2007 | Funktionsspecifikationen från 2007–2010 |
| Fysix | Lärdom ur kodanalysen av gamla Fysix |
| Förebild | Hämtat från Turboraketti, Gravity Force, XPilot eller genren i övrigt |
| Förslag | Ifyllnad av en lucka, godkänd 2026-11-28 |
| Granskning | Tillkommet genom granskningen av version 0.1 |
| Obekräftat | Förslag som väntar på beställarens besked; byter märkning när beställaren svarat |

**Enheter**: längd i världsenheter (e), där 1 e är en bildpunkt vid zoom 1,0. Tid i sekunder. Massa i massenheter där referensskeppet (Fighter utan last) väger 100. Alla siffror i kraven är startvärden som ska gå att ändra i datafiler (krav FX_R01.07).

### Ändringar sedan version 0.1

- **Fartaket bromsar inte längre slungan** (FX_R04.15), och slungbonusen har fått regler som går att bygga (FX_R04.14).
- **Kroppar som rör sig**: krock, landning och klämning är beskrivna (FX_R04.26–04.28).
- **Händelseström och kommandon** är enda vägen ut ur och in i simuleringen (FX_R18.19, 18.20).
- **Tabellrader har egna ID** (88 delkrav), krav med flera milstolpar är delade, och omätbara ord är bytta mot tal.
- **Nya lägen och regler**: Sandlåda, regeluppsättningarna Modern och Klassisk, spelhastighet, en enkel bot redan i duellen, övningsuppdrag som krav.
- **Felfall**: förlorade föremål, upptagna startpunkter, fullt föremålstak, trasiga sparfiler, tappad anslutning.
- **Editorn** har fått händelselogg, verktyg för grupper och vägar, föremålslista och tal vid markören.
- **Ljud** skapas med kod; kraven är anpassade till vad libGDX ljud klarar.
- **Moduler** är fler och smalare, och **vågorna W0–W10** ersätter milstolparna M0–M6.
- **Arbetssätt som krav**: kravspårning, kontroller vid varje commit och beslutsnoteringar (FX_R18.21, 18.22, 18.25).

### Ändringar under W0

Gjorda av den som byggde, efter granskningsagenternas fynd, och godkända av beställaren 2026-11-28 (`docs/waves/W0/grindrapport.md`).

| Krav | Ändring | Skäl |
|---|---|---|
| FX_R18.01 | Ledet "ett kommando ska ge ett körbart paket" struket | Paketet är ett eget krav, FX_R19.08, i W9 |
| FX_R18.02 | Ledet om Windows, macOS och Linux utbrutet; kravet flyttat från W0 till W3 | Ljud och indata finns först i W3 |
| FX_R18.03 | "Moduler utan libGDX" preciserat till "spelmodulerna utan libGDX" | Verktygsmodulerna ingår inte i spelet (`docs/adr/0007`) |
| FX_R18.26 | Nytt: bygga och köra på Windows, macOS och Linux, i W9 | Det utbrutna ledet ur FX_R18.02 |

---

## 1. Spelidé och pelare

Spelaren är pilot i ett litet skepp i en värld som hela tiden drar i en. Det roliga ska komma ur tre saker som förstärker varandra: att behärska en farkost som är lätt att förstå men svår att bemästra, att läsa och utnyttja gravitationen, och att möta motstånd (en annan spelare, datorstyrda skepp eller en uppgift på tid). Spelanalysen visade att alla tre förebilderna bärs av en motståndare och att ingen av dem bygger på gravitation runt kroppar; det senare är nya Fysix egen idé och måste därför få en tydlig roll i varje bana.

Planeten ska inte bara vara en fara att undvika. Den ska vara något man använder: en slunga för fart, ett skydd att gömma sig bakom, en bana att parkera i, ett sätt att kröka skott runt ett hörn.

**Vad spelet inte är:** ingen skalenlig rymdsimulator, inget 3D, ingen oändlig eller slumpgenererad värld, inget mobilspel i första hand.

<!-- KRAV-TABELL kapitel=01 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R01.01 | Spelet ska vara ett 2D-spel där spelaren styr ett skepp med rotation och dragkraft under tröghet. | Ska | W1 | FS-2007 | pågår |
| FX_R01.02 | Gravitation från kroppar i världen ska vara den mekanik som mest påverkar hur man flyger, och ska kunna utnyttjas för att vinna fart och ändra kurs. | Ska | W1 | Önskemål | pågår |
| FX_R01.03 | Allt som syns i spelvärlden och rör sig ska ha massa och hastighet och kunna påverka annat enligt kapitel 5, utom partiklarna i nivå C, som är bild. | Ska | W4 | Önskemål | klar |
| FX_R01.04 | Spelet ska kunna spelas av flera spelare vid samma dator. | Ska | W3 | FS-2007 | pågår |
| FX_R01.05 | Banor ska kunna byggas i en inbyggd editor utan programmering. | Ska | W5 | Önskemål | pågår |
| FX_R01.06 | Där fysikalisk korrekthet och spelkänsla står mot varandra ska spelkänslan gå före. Simuleringen ska inte vara skalenlig. | Ska | W1 | Önskemål | pågår |
| FX_R01.07 | Varje värde som påverkar spelkänslan ska ligga i datafiler och gå att ändra utan omkompilering. | Ska | W1 | Förebild | pågår |
| FX_R01.08 | Varje bana ska ge gravitationen en uttalad roll (slunga, skydd, hinder, resurs eller ingen), angiven i banans beskrivning. | Bör | W5 | Förslag | klar |
| FX_R01.09 | Spelet ska kunna spelas ensam, mot datorstyrda skepp och i uppdrag. | Ska | W7 | FS-2007 | klar |
| FX_R01.10 | Spelet ska kunna spelas över nätverk. | Ska | W10 | FS-2007 | planerad |
| FX_R01.11 | Uppdrag ska kunna byggas i den inbyggda editorn utan programmering. | Ska | W7 | Önskemål | pågår |
<!-- /KRAV-TABELL -->

## 2. Hur man spelar

**Kärnloopen** är densamma i alla lägen: flyg, läs fältet, möt motståndet, ta skada eller dö, kom tillbaka inom ett par sekunder. Ett liv ska vara kort nog att ett misstag inte svider och långt nog att man hinner planera en passage.

**Styrkänslan** följer det mönster spelanalysen fann i alla lyckade spel i genren: rotationen är skarp och lyder direkt, förflyttningen är trög och glider. Gasen läggs till hastigheten och ersätter den aldrig.

**Förlåtande som förval.** Väggkontakt ger studs och skada efter hur hårt man slår i, inte omedelbar död. Genren har rört sig åt det hållet, och det låter nybörjare överleva sina misstag. Dödliga väggar finns som baninställning.

Förslag på styrning (allt går att ändra):

| Handling | Tangentbord spelare 1 | Tangentbord spelare 2 | Handkontroll |
|---|---|---|---|
| Rotera vänster / höger | Vänsterpil / Högerpil | A / D | Vänster spak, eller "peka dit" |
| Gas | Uppil | W | Höger avtryckare (steglös) |
| Skjut | Mellanslag | Vänster Ctrl | A-knappen |
| Sekundärt vapen | Högerskift | Vänsterskift | X-knappen |
| Förmåga (broms, efterbrännare, hopp) | Nedpil | S | B-knappen |
| Vajer / dragstråle | Enter | E | Y-knappen |
| Zooma ut helt (hålls) | Tab | Q | Vänster axelknapp |
| Karta | M | – | Tillbaka-knappen |
| Paus | Esc | Esc | Start |

<!-- KRAV-TABELL kapitel=02 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R02.01 | Rotation ska styras direkt: vinkelhastigheten når skeppsklassens maxvärde inom 0,1 s och upphör inom 0,05 s när tangenten släpps. Ingen rotationströghet som förval; den vridning som sidomotorerna ger (FX_R03.14) får klinga av under skeppsklassens tid. | Ska | W1 | Förebild | klar |
| FX_R02.02 | Gas ska lägga en kraft i skeppets riktning som adderas till hastigheten. Hastigheten får aldrig skrivas över av styrningen. | Ska | W1 | Förebild | klar |
| FX_R02.03 | Rotation och alla andra rörelser ska räknas per sekund i simuleringens tidssteg, aldrig per bildruta. | Ska | W1 | Fysix | klar |
| FX_R02.04 | Handkontroll ska ge steglös gas, och ska kunna styra antingen med vänster/höger eller med "peka dit", där skeppet vrider sig mot spakens riktning med klassens maxfart. | Ska | W3 | Förslag | pågår |
| FX_R02.05 | Alla tangenter och knappar för spelet ska gå att ändra i inställningarna, per spelare. Menyernas tangenter (pilarna, Enter, mellanslag och Esc) är fasta, så att ingen inställning kan stänga ute en spelare. | Ska | W3 | FS-2007 | pågår |
| FX_R02.06 | Två spelare ska kunna dela ett tangentbord, och upp till fyra ska kunna spela lokalt med handkontroller. | Ska | W3 | FS-2007 | pågår |
| FX_R02.07 | Menyerna ska visa de tangenter som faktiskt gäller. | Ska | W3 | Fysix | klar |
| FX_R02.08 | Väggkontakt ska som förval ge studs och skada som växer med farten vinkelrätt mot väggen över en tröskel. Att snudda i låg fart ska vara gratis. | Ska | W3 | Förebild | klar |
| FX_R02.09 | En bana ska kunna ange dödliga väggar, där all väggkontakt förstör skeppet. | Ska | W3 | Förebild | klar |
| FX_R02.10 | Ett förstört skepp ska återuppstå efter 2 s vid sin bas eller senaste kontrollpunkt, med 2 s osårbarhet som bryts när spelaren skjuter. | Ska | W3 | Förebild | klar |
| FX_R02.11 | Landning ska lyckas på plattor och fasta ytor när farten mot ytan är under gränsvärdet, farten längs ytan är låg och skeppet lutar högst 20° från ytans normal. Hårdare landning ger studs och skada. | Ska | W2 | Förebild | klar |
| FX_R02.12 | Ett landat skepp på en platta ska tankas, lagas och kunna byta utrustning. | Ska | W5 | Förebild | klar |
| FX_R02.13 | Paus ska stoppa all speltid. Alla tidräknare i spelet ska gå på simuleringens tid, inte datorns klocka. | Ska | W3 | Fysix | pågår |
| FX_R02.14 | Paus, menyval och andra engångshandlingar ska utlösas en gång per tryck, oavsett hur länge tangenten hålls. | Ska | W3 | Fysix | klar |
| FX_R02.15 | En flyghjälp ska kunna slås på: banprognos (krav FX_R04.21) och en "vänd mot färdriktningen"-tangent som vrider skeppet rakt bakåt mot hastigheten för bromsning. | Bör | W2 | Förslag | klar |
| FX_R02.16 | Ett övningsuppdrag ska lära ut rotation, gas, broms, svävning, bana runt en planet och slunga, ett moment i taget. | Ska | W7 | Förslag | pågår |
<!-- /KRAV-TABELL -->

## 3. Skepp

Massa och storlek är verkliga egenskaper. Ett tungt skepp accelererar långsammare med samma motor, svänger långsammare, tål mer, knuffar ett lätt skepp ur vägen och rubbas mindre av skott och tryckvågor. Ett stort skepp är lättare att träffa och får kameran att zooma ut. Gravitationen drar däremot lika i alla, oavsett massa, så tunga skepp faller inte fortare.

Massan ändras medan man spelar: bränsle förbrukas, ammunition tar slut, last hängs på. Ett fullastat skepp ska kännas annorlunda än ett tomt. Turboraketti visade att den avvägningen, eldkraft och bränsle mot kvickhet, räcker som strategiskt djup.

Skeppsklasserna kommer ur funktionsspecifikationen. Värdena är startvärden:

| Klass | Massa | Längd (e) | Acceleration tom (e/s²) | Rotation (°/s) | Skrov | Sköld | Roll |
|---|---|---|---|---|---|---|---|
| Scout | 60 | 10 | 280 | 360 | 60 | 40 | Kvick, svag, svår att träffa |
| Fighter (referens) | 100 | 12 | 200 | 300 | 100 | 100 | Allround |
| Bomber | 180 | 16 | 140 | 220 | 160 | 120 | Tunga vapen, trög |
| Defender | 300 | 22 | 100 | 160 | 300 | 250 | Tål mycket, knuffar |
| Moderskepp | 5 000 och uppåt | 150–400 | 20 | 30 | Delar med eget skrov | Per del | Stort mål, datorstyrt eller två spelare |

<!-- KRAV-TABELL kapitel=03 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R03.01 | Varje skepp ska ha egenskaperna massa, form, motorkraft, rotationsfart, skrov, sköld, energi, bränslekapacitet och vapenfästen, angivna i en datafil per klass. | Ska | W3 | Önskemål | klar |
| FX_R03.02 | Skeppets acceleration ska vara motorkraften delad med den totala massan, där totalmassan är summan av skrov, utrustning, ammunition, bränsle och last. | Ska | W3 | Önskemål | klar |
| FX_R03.03 | Skeppets storlek ska avgöra träffyta, kollisionsform, hur det syns på radarn och hur kameran ramar in det. | Ska | W3 | Önskemål | klar |
| FX_R03.04 | Spelet ska ha minst klasserna Scout, Fighter, Bomber och Defender som spelbara. Mellan två klasser ska acceleration eller rotationsfart skilja minst 25 %. | Ska | W8 | FS-2007 | klar |
| FX_R03.05 | HUD ska visa aktuell massa och förhållandet mellan motorkraft och massa, så att spelaren ser varför skeppet känns tyngre. | Bör | W5 | Förslag | klar |
| FX_R03.06 | Utrustning och ammunition ska väga, så att valet av last är en avvägning mot kvickhet. | Ska | W5 | Förebild | klar |
| FX_R03.07 | Utrustning ska väljas före match och kunna bytas när skeppet står landat på en platta. | Ska | W5 | Förebild | klar |
| FX_R03.08 | Skeppet ska ha resurserna skrov (lagas på platta), sköld (laddas själv efter en paus) och energi (laddas själv, driver sköld och energivapen). | Ska | W3 | Förslag | klar |
| FX_R03.09 | En bana ska kunna ange bränsle som obegränsat, rikligt eller knappt. Med knappt bränsle ska gravitationsslungan vara det billigaste sättet att få fart. | Ska | W5 | Förslag | klar |
| FX_R03.10 | Plock i världen ska kunna ändra skeppets massa eller storlek tillfälligt (lättare, tyngre, mindre, större), med synlig förändring av skeppet. | Kan | W8 | Önskemål | klar |
| FX_R03.11 | Skeppens former ska vara polygoner i datafiler, ritade som linjegrafik. | Ska | W1 | FS-2007 | klar |
| FX_R03.12 | Moderskepp ska bestå av delar (skrovsektioner, kanontorn, sköldgenerator, motor, kärna) med eget skrov, som kan förstöras var för sig. | Ska | W8 | FS-2007 | klar |
| FX_R03.13 | Ett moderskepp ska kunna flygas av två spelare, en som styr och en som sköter vapnen. | Kan | W9b | FS-2007 | pågår |
| FX_R03.14 | Sidomotorer vars kraft inte går genom masscentrum ska kunna ge skeppet vridning som bieffekt. | Kan | W9b | FS-2007 | klar |
| FX_R03.15 | Skeppet ska ha resursen bränsle, som förbrukas av gas och tankas på platta eller plockas upp. | Ska | W5 | Förslag | klar |
<!-- /KRAV-TABELL -->

## 4. Fysik och gravitation

### Gravitationsmodellen

Gamla Fysix räknade med massa och en gravitationskonstant, och fick en planet som drog 67 gånger hårdare än motorn vid en yta som inte fanns. Spelanalysen visade att varje spelbart spel med punktgravitation avviker från Newton med flit. Nya Fysix ställer därför in varje kropp med det banbyggaren faktiskt bryr sig om:

- **Ytradie** *R*: där den fasta ytan ligger.
- **Ytgravitation** *g₀*: hur hårt kroppen drar vid ytan, i e/s². Jämförs direkt med skeppets acceleration.
- **Avtagande** *n*: hur fort dragningen minskar med avståndet. 2 är Newton; lägre värden ger ett bredare fält som märks på längre håll; 0 ger samma dragning i hela räckvidden.
- **Räckvidd** *R_max*: där dragningen är helt borta. De sista 20 procenten tonas den mjukt ned till noll.

Accelerationen på avståndet *r* från kroppens mitt är `a(r) = g₀ · (R / r)ⁿ · ton(r)`, riktad mot mitten och lika för alla föremål oavsett massa. Innanför ytan kommer man inte, så dragningen blir aldrig större än *g₀*. Kroppens gravitation har alltså ingenting med någon "massa" att göra, och en liten måne kan dra hårt om banan behöver det.

Två slags kroppar behövs, eftersom ett och samma värde inte kan ge både landning och slunga:

| Typ | Ytgravitation mot Fighterns acceleration | Vad man gör där |
|---|---|---|
| Landbar kropp | 0,3–0,6 | Svävar, landar, lyfter med marginal |
| Slungkropp | 1,0–2,5 | Passerar i fart för att svänga och vinna fart; går inte att sväva vid ytan |

### Att ta fart förbi en planet

Tre mekanismer ger fart, och alla tre ska finnas:

1. **Verklig slunga.** Förbi en kropp som står still kommer man ut med samma fart som man kom in, bara i ny riktning. Fartvinst kräver att kroppen rör sig. Därför går planeter och månar i fasta banor, och den som passerar bakom en måne i dess färdriktning får med sig upp till dubbla månens banfart.
2. **Gas nära kroppen.** Samma bränsle ger mer fart när det bränns där skeppet rör sig som snabbast, alltså närmast kroppen. Det följer av simuleringen och kräver ingen särskild regel, men ska läras ut.
3. **Slungbonus.** En inställbar extra fartökning vid nära passage, för banor där den verkliga slungan inte räcker för känslan. Spacewar! behöll en liknande ofysikalisk fartvinst just för att den var rolig.

Hur kraftigt en passage svänger beror på farten jämfört med kroppens flykthastighet vid ytan, `v_flykt = √(2 · g₀ · R)` vid *n* = 2. Kommer man in med halva flykthastigheten och passerar vid ytan svänger banan ungefär 85°; med hela flykthastigheten ungefär 40°. Tumregeln för banbyggaren är att en slungkropp ska ha en flykthastighet på ungefär dubbla den fart man väntas komma med. Det är en egen uträkning ur formeln för en hyperbelbana och ska bekräftas i flyglabbet (W1).

### Fartaket får inte bromsa slungan

Ett tak på farten behövs för att spelet ska gå att styra och läsa. Men nära en kropp är hög fart gravitationens verk, inte spelarens: med startvärdena passerar ett skepp slungkroppen i ungefär 560 e/s fast det kom in i 250. Ett tak som räknar ren fart skulle bromsa mitt i passagen och ta bort den fart slungan skulle ge. Taket räknas därför mot takfarten plus den lokala flykthastigheten, det vill säga den fart gravitationen själv ger på platsen. Långt från alla kroppar är det den vanliga takfarten; vid slungkroppens yta är det 450 + 500 e/s.

### Kroppar som rör sig

Planeter och månar går i fasta banor och kan inte knuffas, men allt annat måste kunna möta dem. Tre regler gäller. Krock och studs räknas mot ytans egen hastighet, så att en måne som kommer farande slår till det som står i vägen men inte "kör över" det som redan följer med. Ett landat skepp sitter fast på kroppen och åker med tills spelaren gasar. Och det som kläms mellan en kropp och en vägg flyttas dit det finns plats och tar skada, eller förstörs om det inte finns någon plats.

<!-- KRAV-TABELL kapitel=04 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R04.01 | Simuleringen ska gå med fast tidssteg, 120 steg per sekund, oberoende av bildfrekvensen, med högst 8 steg per ritad bildruta och utjämnad ritning mellan stegen. | Ska | W1 | Fysix | klar |
| FX_R04.02 | Varje steg ska först räkna ut ny hastighet och sedan flytta positionen med den nya hastigheten. | Ska | W1 | Förebild | klar |
| FX_R04.03 | Simuleringen ska vara deterministisk: samma startläge och samma indata ska ge exakt samma förlopp i samma programversion på samma system. Den får inte läsa datorns klocka eller använda slump utan angivet frö. Jämförelsen mellan system är FX_R04.31. | Ska | W1 | Förebild | klar |
| FX_R04.04 | Positioner ska lagras med dubbel precision, och världen ska kunna vara minst 100 000 e bred. | Ska | W1 | FS-2007 | klar |
| FX_R04.05 | Varje gravitationskälla ska ha ytradie, ytgravitation, avtagande (0–3) och räckvidd, och dra enligt formeln ovan. | Ska | W1 | Önskemål | klar |
| FX_R04.06 | Gravitationens acceleration ska vara oberoende av det påverkade föremålets massa. Varje föremålstyp ska ha en gravitationsfaktor (0–2) som skalar dragningen. | Ska | W1 | Förslag | klar |
| FX_R04.07 | Dragningen från en källa får aldrig överstiga dess ytgravitation. Källor utan fast yta ska ha en kärnradie där dragningen planar ut. | Ska | W1 | Fysix | klar |
| FX_R04.08 | Dragningen ska tonas till noll över de sista 20 procenten av räckvidden. Den ska vara kontinuerlig och exakt noll vid räckviddens slut. | Ska | W1 | Fysix | klar |
| FX_R04.09 | Dragningen från alla källor inom räckvidd ska läggas ihop. | Ska | W1 | Förebild | klar |
| FX_R04.10 | En bana ska kunna ha en jämn gravitation i en fast riktning, för grottbanor i Gravity Force-stil. | Ska | W3 | FS-2007 | klar |
| FX_R04.11 | Kroppar med fast yta ska gå att kollidera med, studsa mot och landa på. | Ska | W1 | Fysix | klar |
| FX_R04.12 | Planeter och månar ska kunna gå i fasta banor runt en punkt eller en annan kropp, angivna med radie, omloppstid och startläge. Kroppens läge ska vara en ren funktion av speltiden. | Ska | W1 | Förslag | klar |
| FX_R04.13 | En passage förbi en kropp i rörelse ska ändra skeppets fart i världen på det sätt som följer av kroppens rörelse. Ett test ska visa att en passage bakom en måne ökar farten. | Ska | W1 | Önskemål | klar |
| FX_R04.14 | Varje kropp ska kunna ha en slungbonus (0–50 %): en fartökning i färdriktningen när skeppet lämnar kroppens närzon, som är området inom två ytradier från ytan. Bonusen ska stå i proportion till den vinkel passagen svepte, högst 180°, ges högst en gång per passage, och kräva att skeppet kom in i minst halva kroppens flykthastighet och inte rörde kroppen under passagen. Förval 0 på landbara kroppar. | Bör | W2 | Önskemål | klar |
| FX_R04.15 | Skepp och andra föremål i nivå A ska ha ett mjukt fartak: motorn ska inte kunna höja farten över takfarten plus den lokala flykthastigheten, och fart över takfarten ska föras tillbaka mot takfarten med en tidskonstant på 3 s där ingen kropp, gravitationspunkt eller zon drar eller bär. Taket får inte minska farten under en passage förbi en kropp. Föremål i nivå B och C ska inte ha något mjukt tak. Ett hårt tak ska gälla alla föremål som säkerhetsgräns; för skott är det hårda taket plus vapnets mynningsfart. | Ska | W2 | Förslag | pågår |
| FX_R04.16 | Motstånd i rymden ska vara noll som förval och kunna anges per bana och per zon, som ett värde per sekund. | Ska | W5 | FS-2007 | klar |
| FX_R04.17 | Rörliga föremål ska krocka som cirklar; ett föremål med form ritas med sin form men krockar som sin cirkel. Väggar ska vara polygoner. | Ska | W1 | Förslag | pågår |
| FX_R04.18 | Inget föremål ska kunna passera genom en vägg eller en fast kropp, oavsett fart upp till det hårda taket och oavsett väggens tjocklek. Rörelsen ska testas längs hela sträckan i steget. | Ska | W1 | Fysix | klar |
| FX_R04.19 | Vid kontakt ska föremålet först flyttas ut ur väggen längs dess normal och därefter få ny hastighet, med studs och friktion enligt väggens material. Ett föremål får aldrig vara kvar inne i en vägg efter ett steg. | Ska | W1 | Fysix | klar |
| FX_R04.20 | Krockar mellan rörliga föremål ska lösas med rörelsemängd och massa, så att det tunga rubbas mindre än det lätta. | Ska | W3 | FS-2007 | klar |
| FX_R04.21 | Simuleringen ska kunna räkna fram ett föremåls väntade bana under gravitation ett antal sekunder framåt, för banprognos på skärmen, i editorn och för datorstyrda skepp. | Ska | W2 | Förslag | klar |
| FX_R04.22 | Sökningen efter möjliga krockar mot väggar ska använda ett rutnät som också kontrollerar grannrutor. Par av skepp och skott prövas alla, så länge simuleringssteget håller tidsgränsen i FX_R19.02. | Ska | W1 | Fysix | pågår |
| FX_R04.23 | Fria föremål (asteroider, last, skrot) ska kunna gå i bana. Ett test ska visa att en cirkelbana på två ytradiers avstånd håller sig inom 5 % i tio minuter. | Ska | W1 | Fysix | klar |
| FX_R04.24 | En vajer ska kunna koppla ihop skepp och last, med längd, styvhet och brottgräns, så att lasten svänger och drar i skeppet. | Bör | W7 | Förebild | klar |
| FX_R04.25 | Fria föremål ska kunna rotera och få vridning av krockar. | Bör | W9 | Förslag | klar |
| FX_R04.26 | Krock, studs och landning mot en kropp i rörelse ska räknas mot ytans egen hastighet i kontaktpunkten. | Ska | W2 | Granskning | klar |
| FX_R04.27 | Ett landat skepp ska sitta fast på kroppen och följa dess rörelse tills spelaren gasar. Ett test ska visa att ett skepp som står landat på en måne i bana i tio minuter varken tar skada eller rör sig mot ytan. | Ska | W2 | Granskning | klar |
| FX_R04.28 | Ett föremål som kläms mellan en kropp i rörelse och en vägg eller annan kropp ska flyttas åt det håll där det finns plats och ta skada som vid en kontakt med kroppen, alltså när stöten är över skadegränsen; finns ingen plats ska det förstöras. | Ska | W2 | Granskning | pågår |
| FX_R04.29 | Simuleringen ska använda en enda konvention för enheter och koordinater: längd i e, tid i sekunder, vinklar i radianer moturs från x-axeln, y-axeln uppåt. Konventionen ska vara dokumenterad. | Ska | W1 | Granskning | klar |
| FX_R04.30 | Kroppar ska kunna ha en atmosfär: ett skal med motstånd som bromsar. | Bör | W8 | Förslag | klar |
| FX_R04.31 | Samma startläge och samma indata ska ge exakt samma förlopp i samma programversion på macOS, Windows och Linux. | Ska | Senare | Förebild | planerad |
<!-- /KRAV-TABELL -->

## 5. Allt påverkar allt

Önskemålet är att skott, partiklar och allt annat ska kunna påverka skepp och saker. För att det ska gå att räkna på tusentals föremål, och för att nätverksspel och repriser ska bli likadana på alla datorer, delas föremålen i tre nivåer:

| Nivå | Vad | Antal (mål) | Påverkas av | Påverkar |
|---|---|---|---|---|
| A. Kroppar | Skepp, last, asteroider, minor, skeppsdelar | 200 | Gravitation, krockar, tryckvågor, motorstrålar, skott | Allt |
| B. Lätta föremål | Skott, missiler, skrot, splitter | 2 000 | Gravitation, tryckvågor, motorstrålar, väggar | Nivå A: skada och knuff. Inte varandra som förval. |
| C. Partiklar | Motorstoft, gnistor, rök, stjärnstoft | 20 000 | Gravitation, tryckvågor, motorstrålar, väggar, förbipasserande kroppar | Bara det man ser |

Nivå C ändrar aldrig spelets utgång. Det som för spelaren ser ut som att partiklar knuffar skepp bärs i stället av två saker i simuleringen: **motorstrålen**, en kraftkon bakom varje skepp som trycker på allt i nivå A och B och som partiklarna ritar ut, och **splitter**, som hör till nivå B och har verklig massa. Skälet är att partiklar ska kunna räknas olika på olika datorer utan att matchen blir olika. Se öppen fråga 5 i kapitel 22.

<!-- KRAV-TABELL kapitel=05 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R05.01 | Föremål ska delas i nivåerna A, B och C enligt tabellen, med angivna högsta antal som ska klaras i 60 bildrutor per sekund. | Ska | W4 | Förslag | pågår |
| FX_R05.01.01 | Nivå A (skepp, last, asteroider, minor, skeppsdelar) ska klara 200 föremål samtidigt i 60 bildrutor per sekund. | Ska | W4 | Förslag | pågår |
| FX_R05.01.02 | Nivå B (skott, missiler, skrot, splitter) ska klara 2 000 föremål samtidigt i 60 bildrutor per sekund. | Ska | W4 | Förslag | pågår |
| FX_R05.01.03 | Nivå C (motorstoft, gnistor, rök, stjärnstoft) ska klara 20 000 föremål samtidigt i 60 bildrutor per sekund. | Ska | W4 | Förslag | pågår |
| FX_R05.02 | Nivåerna A och B ska påverkas av gravitation (med sin gravitationsfaktor), tryckvågor och zoners motstånd. Nivå C är bild: den påverkas av gravitation och av väggar och kroppar (FX_R05.07), men inte av tryckvågor. | Ska | W4 | Önskemål | pågår |
| FX_R05.03 | Ett föremål i nivå B som träffar ett föremål i nivå A ska överföra sin rörelsemängd, utöver eventuell skada. Med startvärdena ska en kanonträff ändra en Fighters fart med minst 2 e/s. | Ska | W4 | Önskemål | klar |
| FX_R05.04 | Ett skepp som skjuter ska få en rekyl motsvarande skottets rörelsemängd. | Bör | W4 | Förslag | klar |
| FX_R05.05 | Varje skepp som gasar ska ha en motorstråle: en kon bakom skeppet, med räckvidd och styrka i proportion till motorkraften, som trycker undan föremål i nivå A och B. | Ska | W4 | Önskemål | klar |
| FX_R05.06 | Motorstoftet ska födas med skeppets hastighet plus utblåsets, och därefter röra sig fritt under gravitation. Det är bild och knuffas inte av tryckvågor eller andra motorstrålar. | Ska | W1 | Önskemål | pågår |
| FX_R05.07 | Partiklar ska studsa mot eller dö vid väggar och fasta kroppar, och virvla undan för kroppar som passerar. | Bör | W9 | Önskemål | klar |
| FX_R05.08 | En tryckvåg ska ge alla föremål i nivå A och B som den passerar en knuff utåt från centrum, i omvänd proportion till föremålets massa (kapitel 14). Skott och splitter knuffas som om de vägde minst `wave.leastMass` (50). Partiklar i nivå C är bild och knuffas inte. | Ska | W4 | Önskemål | pågår |
| FX_R05.09 | En explosion ska kasta ut splitter i nivå B med massa, som skadar och knuffar det som träffas. | Ska | W4 | Önskemål | klar |
| FX_R05.10 | Minor, bränslebehållare och andra explosiva föremål ska kunna utlösas av skada och tryckvågor, så att kedjereaktioner uppstår. | Bör | W6 | Förslag | klar |
| FX_R05.11 | Skott ska röra sig i gravitationsfältet, så att de kröker runt kroppar och kan gå i bana tills livstiden tar slut. | Ska | W3 | Önskemål | klar |
| FX_R05.12 | Skepp som krockar ska studsa efter massa, och skadan ska bero på den inbördes rörelseenergin över en tröskel. | Ska | W3 | FS-2007 | klar |
| FX_R05.13 | Asteroider och annan lös materia ska kunna flyttas med skott, motorstråle, tryckvåg och knuff, och kunna användas som vapen eller verktyg. | Ska | W4 | Önskemål | pågår |
| FX_R05.14 | När antalet partiklar når taket ska de äldsta partiklarna tas bort först. Föremål i nivå A och B får aldrig tas bort av prestandaskäl. | Ska | W4 | Förslag | klar |
| FX_R05.15 | Partiklar i nivå C får inte ändra tillståndet hos föremål i nivå A eller B. | Ska | W1 | Förslag | klar |
| FX_R05.16 | När taket för antal föremål i nivå B är nått ska det äldsta skottet eller splittret upphöra i förtid när ett nytt skapas. När taket för nivå A är nått ska nya föremål från vapen och händelser nekas, och det ska loggas. | Ska | W4 | Granskning | klar |
<!-- /KRAV-TABELL -->

## 6. Vapen och strid

Skott är föremål i världen: de ärver skeppets fart, har massa, faller i gravitationen och knuffar det de träffar. Det gör att man kan skjuta runt en planet, och att man kan träffas av sina egna skott ett varv senare. För att striden ska gå att läsa begränsas antalet levande skott per skepp, som i Asteroids och XPilots duellkartor.

| Vapen eller förmåga | Vad det gör |
| --- | --- |
| Kanon | Snabba, lätta skott. Grundvapen. |
| Spridare | Flera skott i solfjäder, kort räckvidd. |
| Raket | Ostyrd, tung, exploderar med liten tryckvåg. |
| Målsökande missil | Svänger mot målet med begränsad rotationsfart; faller i gravitation och kan luras runt en kropp. |
| Laser | Träffar direkt, drar mycket energi, lång laddtid. Böjs inte av gravitation. |
| Mina | Läggs ut, faller i gravitation eller ankras; utlöses av närhet. |
| Bomb | Exploderar med stor tryckvåg som knuffar mer än den skadar. |
| Vajer | Kopplar last eller annat skepp till det egna (krav FX_R04.24). |
| Efterbrännare | Kort stöt av dubbel motorkraft, drar bränsle. |
| Broms | Motorkraft mot färdriktningen utan att vända skeppet. |
| Hopp | Flyttar skeppet en kort sträcka i nosens riktning, lång laddtid. |
| Sköldstöt | Tömmer skölden i en liten tryckvåg runt skeppet. |

<!-- KRAV-TABELL kapitel=06 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R06.01 | Skott ska födas med skeppets hastighet plus vapnets mynningsfart i nosens riktning. | Ska | W3 | Förebild | klar |
| FX_R06.02 | Varje vapen ska i datafil ange mynningsfart, eldhastighet, skottets massa, skada, livstid, gravitationsfaktor, energi- eller ammunitionskostnad och högsta antal levande skott. | Ska | W3 | Förslag | klar |
| FX_R06.03 | Antalet levande skott per skepp och vapen ska vara begränsat (förval 12 för kanonen). | Ska | W3 | Förebild | klar |
| FX_R06.04 | Vapnen och förmågorna i tabellen ska finnas, i de milstolpar som anges. | Ska | W8 | FS-2007 | klar |
| FX_R06.04.01 | Kanon ska finnas: Snabba, lätta skott. Grundvapen. | Ska | W3 | FS-2007 | klar |
| FX_R06.04.02 | Spridare ska finnas: Flera skott i solfjäder, kort räckvidd. | Ska | W8 | Förebild | klar |
| FX_R06.04.03 | Raket ska finnas: Ostyrd, tung, exploderar med liten tryckvåg. | Ska | W8 | FS-2007 | klar |
| FX_R06.04.04 | Målsökande missil ska finnas: Svänger mot målet med begränsad rotationsfart; faller i gravitation och kan luras runt en kropp. | Ska | W8 | FS-2007 | klar |
| FX_R06.04.05 | Laser ska finnas: Träffar direkt, drar mycket energi, lång laddtid. Böjs inte av gravitation. | Ska | W8 | FS-2007 | klar |
| FX_R06.04.06 | Mina ska finnas: Läggs ut, faller i gravitation eller ankras; utlöses av närhet. | Ska | W6 | FS-2007 | klar |
| FX_R06.04.07 | Bomb ska finnas: Exploderar med stor tryckvåg som knuffar mer än den skadar. | Ska | W4 | Förebild | klar |
| FX_R06.04.08 | Vajer ska finnas: Kopplar last eller annat skepp till det egna (krav FX_R04.24). | Ska | W7 | Förebild | klar |
| FX_R06.04.09 | Efterbrännare ska finnas: Kort stöt av dubbel motorkraft, drar bränsle. | Ska | W3 | FS-2007 | klar |
| FX_R06.04.10 | Broms ska finnas: Motorkraft mot färdriktningen utan att vända skeppet. | Ska | W3 | Förebild | klar |
| FX_R06.04.11 | Hopp ska finnas: Flyttar skeppet en kort sträcka i nosens riktning, lång laddtid. | Ska | W8 | FS-2007 | klar |
| FX_R06.04.12 | Sköldstöt ska finnas: Tömmer skölden i en liten tryckvåg runt skeppet. | Ska | W8 | Förslag | klar |
| FX_R06.05 | Skölden ska ta skada före skrovet och laddas om efter en paus utan skada. Påfyllnaden ska räknas med decimaler så att den fungerar vid alla tidssteg. | Ska | W3 | Fysix | klar |
| FX_R06.06 | Skada ska bestå av vapnets grundskada plus ett tillägg efter rörelseenergin i träffen. | Bör | W3 | FS-2007 | klar |
| FX_R06.07 | Ett skepp vars skrov når noll ska explodera med splitter och en tryckvåg vars styrka växer med skeppets massa. | Ska | W4 | Önskemål | klar |
| FX_R06.08 | Egna skott ska kunna träffa det egna skeppet efter 0,5 s. Regeluppsättningen ska kunna stänga av det, liksom skada mellan lagkamrater. | Bör | W3 | Förslag | klar |
| FX_R06.09 | Varje träff, avlossat skott och förstört skepp ska bokföras på rätt spelare. | Ska | W3 | Fysix | klar |
| FX_R06.10 | Kanontorn på banor och på moderskepp ska sikta själva, med begränsad vridfart och synfält, och ta hänsyn till skottets fart men inte till gravitationen. Hur svåra de är sätts av banans värden för tornet. | Ska | W6 | FS-2007 | pågår |
| FX_R06.11 | Sköld i riktningar (fram, vänster, bak, höger), vald som regel för matchen, där varje del kan slås ut var för sig. | Kan | W9b | FS-2007 | klar |
| FX_R06.12 | Ett läge där alla spelare, botar på spelarplatser inräknade, bara har laser och en träff förstör skeppet. Datorns egna skepp och banans torn behåller sina vapen. | Kan | W9b | FS-2007 | klar |
<!-- /KRAV-TABELL -->

## 7. Värld och banobjekt

En bana är en yta med föremål och regler. Den kan vara en skärm stor eller ta fem minuter att flyga tvärs över, som funktionsspecifikationen ville. Trånga grottor och öppen rymd ska kunna finnas i samma bana.

| Föremål | Beskrivning | Viktiga egenskaper |
| --- | --- | --- |
| Planet, måne | Gravitationskälla med fast yta | Radie, ytgravitation, avtagande, räckvidd, bana, slungbonus, atmosfär |
| Stjärna | Stark källa med dödlig yta, lyser | Som planet, plus skada vid närhet |
| Gravitationspunkt | Källa utan kropp; dragande eller stötande | Kärnradie, styrka (även negativ), räckvidd |
| Asteroid | Fri kropp som kan knuffas och gå i bana | Massa, form, skrov, starthastighet |
| Vägg | Fast polygon | Material: studs, friktion, skada, förstörbar |
| Dörr, sluss | Vägg som öppnas och stängs av händelser | Tillstånd, fart |
| Kanontorn | Fast vapen som siktar själv | Vapen, synfält, lag |
| Platta, station | Landningsplats: tanka, laga, byta utrustning, kontrollpunkt | Ägare (lag eller alla), tjänster |
| Zon | Område med egna regler | Gravitation, motstånd, ström, skada, eldförbud, utlösare |
| Port | Passage som räknas | Nummer, riktning, bredd |
| Plock | Föremål som tas upp vid beröring | Bränsle, energi, vapen, massa- eller storleksändring |
| Last | Kropp som bärs med vajer | Massa, skörhet |
| Flagga, boll, kristall | Spelföremål för lägena i kapitel 9 | Massa, hemmabas |
| Explosiv behållare | Sprängs av skada eller tryckvåg | Styrka |
| Maskhål | Par som flyttar föremål med bibehållen hastighet | Par, radie |
| Startpunkt | Där skepp börjar och återuppstår | Lag, riktning |
| Moderskepp | Stort skepp i delar | Delar, vapen, beteende |
| Dekor | Bakgrund och förgrund utan fysik | Lager, parallax |

<!-- KRAV-TABELL kapitel=07 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R07.01 | En bana ska ange storlek, kantbeteende, global gravitation, globalt motstånd, bränsleläge, tillåtna spellägen och gravitationens roll. | Ska | W5 | FS-2007 | klar |
| FX_R07.02 | Banor ska kunna vara från en skärm stora upp till minst 100 000 e breda, och spelas på samma sätt oavsett storlek. | Ska | W5 | FS-2007 | pågår |
| FX_R07.03 | Föremålen i tabellen ska finnas, i de milstolpar som anges. | Ska | W8 | FS-2007 | pågår |
| FX_R07.03.01 | Föremålet planet, måne ska finnas: gravitationskälla med fast yta. Egenskaper: radie, ytgravitation, avtagande, räckvidd, bana, slungbonus, atmosfär. | Ska | W1 | FS-2007 | klar |
| FX_R07.03.02 | Föremålet stjärna ska finnas: stark källa med dödlig yta, lyser. Egenskaper: som planet, plus skada vid närhet. | Ska | W6 | FS-2007 | klar |
| FX_R07.03.03 | Föremålet gravitationspunkt ska finnas: källa utan kropp; dragande eller stötande. Egenskaper: kärnradie, styrka (även negativ), räckvidd. | Ska | W5 | FS-2007 | klar |
| FX_R07.03.04 | Föremålet asteroid ska finnas: fri kropp som kan knuffas och gå i bana. Egenskaper: massa, form, skrov, starthastighet. | Ska | W4 | FS-2007 | klar |
| FX_R07.03.05 | Föremålet vägg ska finnas: fast polygon. Egenskaper: material: studs, friktion, skada, förstörbar. | Ska | W1 | FS-2007 | klar |
| FX_R07.03.06 | Föremålet dörr, sluss ska finnas: vägg som öppnas och stängs av händelser. Egenskaper: tillstånd, fart. | Ska | W7 | FS-2007 | klar |
| FX_R07.03.07 | Föremålet kanontorn ska finnas: fast vapen som siktar själv. Egenskaper: vapen, synfält, lag. | Ska | W6 | FS-2007 | klar |
| FX_R07.03.08 | Föremålet platta, station ska finnas: landningsplats: tanka, laga, byta utrustning, kontrollpunkt. Egenskaper: ägare (lag eller alla), tjänster. | Ska | W5 | FS-2007 | klar |
| FX_R07.03.09 | Föremålet zon ska finnas: område med egna regler. Egenskaper: gravitation, motstånd, ström, skada, eldförbud, utlösare. | Ska | W5 | FS-2007 | klar |
| FX_R07.03.10 | Föremålet port ska finnas: passage som räknas. Egenskaper: nummer, riktning, bredd. | Ska | W5 | FS-2007 | klar |
| FX_R07.03.11 | Föremålet plock ska finnas: föremål som tas upp vid beröring. Egenskaper: bränsle, energi, ammunition till ett vapen som skeppet bär, massa- eller storleksändring. | Ska | W6 | FS-2007 | klar |
| FX_R07.03.12 | Föremålet last ska finnas: kropp som bärs med vajer. Egenskaper: massa, skörhet. | Ska | W7 | FS-2007 | klar |
| FX_R07.03.13 | Föremålet flagga, boll, kristall ska finnas: spelföremål för lägena i kapitel 9. Egenskaper: massa, hemmabas. | Ska | W8 | FS-2007 | klar |
| FX_R07.03.14 | Föremålet explosiv behållare ska finnas: sprängs av skada eller tryckvåg. Egenskaper: styrka. | Ska | W6 | FS-2007 | klar |
| FX_R07.03.15 | Föremålet maskhål ska finnas: par som flyttar föremål med bibehållen hastighet. Egenskaper: par, radie. | Kan | W9b | FS-2007 | pågår |
| FX_R07.03.16 | Föremålet startpunkt ska finnas: där skepp börjar och återuppstår. Egenskaper: lag, riktning. | Ska | W1 | FS-2007 | klar |
| FX_R07.03.17 | Föremålet moderskepp ska finnas: stort skepp i delar. Egenskaper: delar, vapen, beteende. | Ska | W8 | FS-2007 | klar |
| FX_R07.03.18 | Föremålet dekor ska finnas: bakgrund och förgrund utan fysik. Egenskaper: lager, parallax. | Bör | W9 | FS-2007 | klar |
| FX_R07.04 | Varje egenskap som lagras i en banfil ska ha verkan i spelet och gå att ändra i editorn. Fält som läses in men inte används får inte förekomma; banans byggare och dess gravitationsroll (FX_R01.08) är upplysningar som visas och prövas i editorn. En kropp i bana får sin plats av banan: dess x och y, och banans mitt när den går runt en annan kropp, används inte medan den går i bana. | Ska | W5 | Fysix | pågår |
| FX_R07.05 | Banans kant ska kunna vara vägg, runtgång (ut på ena sidan, in på andra) eller mjuk gräns, där en växande kraft och en varning för skeppet tillbaka. | Ska | W5 | Förslag | klar |
| FX_R07.06 | Väggar ska ha material som anger studs, friktion och skada. | Ska | W5 | Förebild | klar |
| FX_R07.07 | Förstörbar terräng: väggar som nöts bort av skott, explosioner och skepp. | Kan | W9b | Förebild | pågår |
| FX_R07.08 | Plattor ska kunna tillhöra ett lag eller vara öppna för alla. | Ska | W5 | Förebild | klar |
| FX_R07.09 | Startpunkter ska kontrolleras när banan laddas: en startpunkt inne i en vägg eller kropp, eller där dragningen överstiger Fighterns acceleration, ska ge ett fel och inte en ospelbar bana. | Ska | W1 | Fysix | klar |
| FX_R07.10 | Om en banfil saknas eller är trasig ska spelet visa filens namn och felet. En egen bana som inte går att läsa tas bort ur valen och nämns i huvudmenyn; saknas eller är en av spelets egna filer trasig visar spelet en felskärm som namnger den och går bara att avsluta. Ingen tyst reservbana. | Ska | W1 | Fysix | klar |
| FX_R07.11 | Dekor i bakgrund och förgrund ska kunna läggas i lager som rör sig olika fort mot kameran. | Bör | W9 | FS-2007 | klar |
| FX_R07.12 | Stora skepp ska kunna ha en egen svag gravitation. | Kan | W8 | Förslag | klar |
| FX_R07.13 | Föremål som ett läge eller uppdrag behöver (flagga, boll, last, uppdragsföremål) ska återställas till sin utgångsplats när de förstörs eller lämnar banan. | Ska | W7 | Granskning | klar |
| FX_R07.14 | Är en startpunkt upptagen när ett skepp ska återuppstå ska nästa lediga startpunkt för laget användas; finns ingen ska det som står i vägen knuffas undan. | Ska | W3 | Granskning | klar |
| FX_R07.15 | Föremål ska kunna ha egenskaperna ankrad (kan inte knuffas) och återställs (flyttas tillbaka enligt FX_R07.13). | Ska | W7 | Granskning | klar |
<!-- /KRAV-TABELL -->

## 8. Kamera

Kameran ska visa det spelaren behöver se för att fatta nästa beslut. I en trång gång är det väggarna närmast skeppet. Nära en planet är det hela planeten och den egna banan runt den. Inför ett moderskepp är det hela skeppet, så att man ser var kanontornen sitter och vart man ska flyga. Funktionsspecifikationen bad om just detta 2007 ("confronting a really large ship or base ... zoom out"), och gamla Fysix `AutoZoomManager` var ett första försök.

**Så räknas zoomen.** Varje bildruta samlar kameran en lista av *intressepunkter*, var och en med en yta som ska rymmas i bilden:

1. Det egna skeppet, alltid.
2. En punkt framför skeppet i färdriktningen, längre bort ju fortare det går.
3. Varje stor kropp som skeppet är nära: hela kroppen, eller så mycket som minsta zoom tillåter.
4. Varje stort fiendeskepp inom stridsavstånd: hela skeppet.
5. Det låsta målet eller närmaste hot.
6. Punkter som ett uppdrag pekar ut.

Zoomen väljs så att alla punkterna ryms med marginal, och kläms mellan banans minsta och största zoom. Utan stora föremål i närheten styr avståndet till närmaste vägg, så att kameran går in i trånga passager. Övergången är mjuk, snabbare ut än in, och gränserna för när ett föremål räknas har glapp så att kameran inte pendlar.

När skeppet blir litet på skärmen blir dess riktning svår att se, och den är det viktigaste man behöver veta i ett spel med rotation och gas. Därför ritas en markering med riktningspil runt skeppet när det är mindre än ett visst mått.

<!-- KRAV-TABELL kapitel=08 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R08.01 | Kameran ska följa det egna skeppet och förskjutas i färdriktningen i proportion till farten. | Ska | W1 | Fysix | struken |
| FX_R08.02 | Zoomen ska räknas automatiskt så att intressepunkterna 1–4 i listan ryms i bilden med marginal. Närmaste fiende och uppdragets mål pekas ut av radarns pilar (FX_R08.14). | Ska | W2 | Önskemål | pågår |
| FX_R08.03 | När skeppet är närmare en stor kropps yta än tre ytradier, eller dragningen från den överstiger ett tröskelvärde, ska kameran zooma ut så att både skeppet och kroppen syns, inom banans största vy (förval 2 400 e). Ryms inte kroppen gäller FX_R08.07. | Ska | W2 | Önskemål | pågår |
| FX_R08.04 | När ett fiendeskepp som är minst fem gånger längre än det egna är inom stridsavstånd ska kameran zooma ut så att hela det skeppet syns. | Ska | W8 | Önskemål | klar |
| FX_R08.05 | Utan stora föremål i närheten ska kameran zooma in när närmaste vägg är nära, och ut i öppen rymd. | Ska | W2 | Fysix | klar |
| FX_R08.06 | Kameran ska zooma ut med ökande fart. | Bör | W2 | Förslag | klar |
| FX_R08.07 | Varje bana ska ange minsta och största zoom. Kan en kropp inte rymmas inom minsta zoom ska kameran visa så mycket som går och radarn resten. | Ska | W5 | Förslag | klar |
| FX_R08.08 | Zoomen ska ändras utan översläng: en utzoomning ska vara klar inom 0,5 s och en inzoomning inom 2 s. | Ska | W2 | Förslag | klar |
| FX_R08.09 | Gränserna för när ett föremål börjar och slutar räknas ska skilja minst 20 %, så att kameran inte pendlar. Ett test ska visa att zoomen inte byter riktning mer än en gång när skeppet ligger still på en gräns. | Ska | W2 | Fysix | klar |
| FX_R08.10 | När det egna skeppet är mindre än 12 bildpunkter på skärmen ska en ring med riktningspil ritas runt det. Skeppet ska aldrig ritas mindre än 6 bildpunkter. | Ska | W2 | Förebild | klar |
| FX_R08.11 | Spelaren ska kunna hålla en tangent för att zooma ut helt, justera zoomen för hand och stänga av den automatiska zoomen i inställningarna. Inställningen ska ha verkan. | Ska | W3 | Fysix | klar |
| FX_R08.12 | Vid lokalt spel ska en gemensam kamera rama in alla spelare. Räcker inte minsta zoom ska bilden delas i en fast ruta per spelare. Fast delad skärm ska också kunna väljas från början. | Ska | W3 | FS-2007 | klar |
| FX_R08.13 | Ett uppdrag ska kunna styra kameran till en plats en stund och sedan lämna tillbaka den. | Bör | W7 | Förslag | klar |
| FX_R08.14 | En rund radar ska visa hela banan med kroppar, väggar, skepp och mål, det egna skeppet märkt, och pilar i bildens kant ska peka mot närmaste mål och närmaste fiende. | Ska | W4 | Förebild | klar |
| FX_R08.15 | Skärmskak ska läggas på kameran som en förskjutning som avtar i tiden, och skalas med en inställning från 0 till 100 %. | Ska | W4 | Förslag | klar |
| FX_R08.16 | Medan spelaren skjuter ska den automatiska zoomen, i egen och i gemensam bild, ändras högst hälften så fort som annars. | Bör | W3 | Granskning | klar |
| FX_R08.17 | Rutorna i en delad bild ska kunna gå ihop till en gemensam bild när spelarna närmar sig varandra. | Kan | W9 | FS-2007 | klar |
| FX_R08.18 | Det egna skeppet ska alltid stå i bildens mitt. Vid banans ytterkant ska bilden stanna, så att kanten ligger längs skärmens kant och skeppet rör sig ut från mitten mot den; på väg därifrån ska skeppet stå i mitten igen så snart bilden får plats. | Ska | W1 | Önskemål | klar |
<!-- /KRAV-TABELL -->

## 9. Spellägen

Banan avgör vilka lägen den kan spelas i. Alla lägen kan ha tidsgräns.

| Läge | Spelare | Mål |
| --- | --- | --- |
| Duell | 2–4 lokalt | Sista skepp kvar; var och en har ett antal liv |
| Lopp | 1–4 | Genom numrerade portar på tid, eller först i mål |
| Uppdrag | 1, senare 2–4 tillsammans | Uppfyll uppdragets mål (kapitel 10) |
| Vågor | 1–4 tillsammans | Överlev allt hårdare anfall |
| Strid | 2–16, alla mot alla eller lag | Flest poäng när tiden är ute, eller först till ett antal |
| Erövra flaggan | Två lag | Hämta motståndarens flagga och ta hem den medan den egna står kvar |
| Samlarkamp | 2–8, ensam eller lag | Flest kristaller hemburna till basen; den som bär är tyngre |
| Boll | Två lag | Dra en tung boll i vajer till motståndarens mål |
| Håll zonen | 2–8 | Poäng för varje sekund i en zon, till exempel en bana runt en måne |
| Sandlåda | 1–4 | Inget mål: fri flygning där man ställer ut föremål och utlöser explosioner |

### Två medföljande regeluppsättningar

Nybörjaren och veteranen vill olika saker. I stället för att välja åt dem följer två regeluppsättningar med, och rekord förs var för sig (FX_R13.04).

| | Modern | Klassisk |
|---|---|---|
| Väggar | Studs och skada | Dödliga |
| Kamera | Automatisk zoom | Fast skala |
| Banprognos | På | Av |
| Slungbonus | Enligt banan | Av |
| Mjukt fartak | På | Av |
| Passar | Banor med planeter | Grottbanor med jämn gravitation |

### Idéer till uppdrag

Varje idé är vald för att använda minst en av spelets särdrag. Alla ska gå att bygga med måltyperna och händelserna i kapitel 10.

| Uppdrag | Vad man gör | Vad det visar upp |
|---|---|---|
| Budet | Bär en skör last i vajer från en station till en annan, förbi en planet | Massa, vajer, gravitation |
| Slungan | Nå en port i en viss minsta fart; motorn räcker inte, så månen måste användas | Verklig slunga |
| Snålskjuts | Ta dig till målet med nästan inget bränsle | Banplanering, gas nära kroppen |
| Bärgning | Hämta räddningskapslar innan de faller in i stjärnan | Banor, tidspress |
| Eskort | Skydda ett trögt fraktskepp genom ett asteroidfält | Datorstyrda skepp, knuffa asteroider ur vägen |
| Belägringen | Slå ut ett moderskepp del för del: sköldgenerator, kanontorn, motor, kärna | Stort skepp, kameran zoomar ut |
| Gruvan | Knuffa asteroider in i en uppsamlare med skott, motorstråle och bomber | Allt påverkar allt |
| Rivningen | Spräng en bas genom att få behållare att explodera i kedja | Tryckvågor, kedjereaktioner |
| Flykten | Hinn ut ur systemet före en jättelik tryckvåg från en exploderande stjärna | Tryckvåg genom hela banan |
| Kometen | Landa på en liten kropp i snabb bana och lyft igen med lasten | Landning på rörligt mål |
| Tjuven | Smyg in i en bas, ta ett föremål och kom ut; motorn syns, så glid förbi vakterna | Tröghet, fria banor utan gas |
| Stjärnfall | En asteroid är på väg mot stationen; ändra dess bana i tid | Knuffa stora massor, banprognos |
| Vakten | Håll en zon mot vågor av fiender med begränsad ammunition | Plattor, omladdning under tryck |
| Bogseringen | Dra ett skadat skepp till en station innan dess bana förfaller | Vajer, två massor |
| Krökta skott | Slå ut ett torn som inte går att se, genom att skjuta runt planeten | Skott i gravitation |
| Samlaren | Plocka kristaller som går i bana runt en gasjätte utan att sugas in | Slungkropp, mjukt fartak |

<!-- KRAV-TABELL kapitel=09 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R09.01 | Lägena i tabellen ska finnas, i de milstolpar som anges. Sandlådan är flyglabbets och flygs av en spelare (FX_R09.13). | Ska | W8 | FS-2007 | klar |
| FX_R09.01.01 | Läget Duell ska finnas (2–4 lokalt): sista skepp kvar; var och en har ett antal liv. | Ska | W3 | Förebild | klar |
| FX_R09.01.02 | Läget Lopp ska finnas (1–4): genom numrerade portar på tid, eller först i mål. | Ska | W5 | FS-2007 | klar |
| FX_R09.01.03 | Läget Uppdrag ska finnas (1, senare 2–4 tillsammans): uppfyll uppdragets mål (kapitel 10). | Ska | W7 | FS-2007 | klar |
| FX_R09.01.04 | Läget Vågor ska finnas (1–4 tillsammans): överlev allt hårdare anfall. | Ska | W6 | Förslag | klar |
| FX_R09.01.05 | Läget Strid ska finnas (2–16, alla mot alla eller lag): flest poäng när tiden är ute, eller först till ett antal. | Ska | W8 | FS-2007 | klar |
| FX_R09.01.06 | Läget Erövra flaggan ska finnas (Två lag): hämta motståndarens flagga och ta hem den medan den egna står kvar. | Ska | W8 | FS-2007 | klar |
| FX_R09.01.07 | Läget Samlarkamp ska finnas (2–8, ensam eller lag): flest kristaller hemburna till basen; den som bär är tyngre. | Ska | W8 | Önskemål | klar |
| FX_R09.01.08 | Läget Boll ska finnas (Två lag): dra en tung boll i vajer till motståndarens mål. | Ska | W8 | Förebild | klar |
| FX_R09.01.09 | Läget Håll zonen ska finnas (2–8): poäng för varje sekund i en zon, till exempel en bana runt en måne. | Ska | W8 | Förslag | klar |
| FX_R09.02 | Banan ska ange vilka lägen den stöder, och spelet ska bara erbjuda dem. | Ska | W5 | FS-2007 | klar |
| FX_R09.03 | Alla lägen ska kunna ha tidsgräns, angiven i regeluppsättningen, i uppdraget eller i lagmatchens inställning. | Ska | W5 | FS-2007 | klar |
| FX_R09.04 | I Duell ska antalet liv gå att ställa in per spelare, som handikapp. | Ska | W3 | Förebild | klar |
| FX_R09.05 | I Lopp ska portarna tas i ordning. Ett förstört skepp ska återuppstå vid senaste port med ett tidstillägg. Bästa tid per bana ska sparas. | Ska | W5 | Förebild | klar |
| FX_R09.06 | I Lopp ska en skugga av det egna bästa varvet kunna visas. | Bör | W9 | Förslag | klar |
| FX_R09.07 | I Erövra flaggan ska ett lag få poäng när motståndarens flagga förs till den egna basen medan den egna flaggan står där. En tappad flagga ska ligga kvar som ett föremål i världen tills den tas eller återförs. | Ska | W8 | FS-2007 | klar |
| FX_R09.08 | Flaggor, kristaller och bollar ska vara föremål i nivå A med massa, så att de faller i gravitation, kan knuffas och gör bäraren tyngre. | Ska | W8 | Önskemål | klar |
| FX_R09.09 | Lediga platser i flerspelarlägen ska kunna fyllas med datorstyrda skepp. | Ska | W8 | Förebild | klar |
| FX_R09.10 | Regler för en match (liv, tid, vapen, skada, gravitation, bränsle) ska sparas som namngivna regeluppsättningar, med en standard per läge. | Ska | W3 | Förebild | klar |
| FX_R09.11 | Spelet ska levereras med minst 5 duellbanor, varav minst 2 grottbanor med jämn gravitation, och minst 5 loppbanor. Alla ska gå att öppna i editorn. | Ska | W5 | Förslag | klar |
| FX_R09.12 | Uppdrag ska kunna spelas av 2–4 spelare tillsammans. | Bör | W8 | FS-2007 | klar |
| FX_R09.13 | Läget Sandlåda ska finnas: fri flygning utan mål, där spelaren kan ställa ut föremål och utlösa explosioner medan spelet pågår. | Ska | W2 | Granskning | klar |
| FX_R09.14 | Regeluppsättningarna Modern (banprognos, förlåtande väggar, automatisk zoom, slungbonus enligt banan) och Klassisk (dödliga väggar, fast skala, ingen banprognos, ingen slungbonus, inget mjukt fartak) ska medfölja. | Ska | W3 | Granskning | klar |
| FX_R09.15 | Regeluppsättningen ska kunna ange spelhastighet från 50 till 150 %. | Bör | W3 | Granskning | klar |
| FX_R09.16 | Spelet ska levereras med ett övningsuppdrag och en kampanj på minst 10 uppdrag, i det format den egna editorn sparar. Varje uppdrag ska gå att öppna, kontrollera och spara i editorn utan att ändras. | Ska | W7 | Förslag | klar |
| FX_R09.17 | Spelet ska levereras med minst 3 banor för varje lagläge. | Ska | W8 | Förslag | klar |
<!-- /KRAV-TABELL -->

## 10. Uppdragssystem

Ett uppdrag är en bana plus en lista av **mål** och en lista av **händelser**. Båda fylls i som formulär i editorn. En händelse har formen *när* något inträffar, *om* ett villkor gäller, *gör* en eller flera saker.

**Måltyper**

| Mål | Uppfyllt när | Inställningar |
|---|---|---|
| Nå plats | Skeppet är i en zon eller har passerat en port | Zon, minsta eller högsta fart, måste landa |
| Förstör | Angivna föremål är förstörda | Vilka, antal av en grupp |
| Skydda | Angivet föremål finns kvar när uppdraget slutar | Vilket, lägsta skrov |
| Leverera | En last har lämnats i en zon | Last, zon, högsta skada |
| Samla | Ett antal plock har tagits eller burits hem | Antal, bas |
| Överlev | En tid har gått | Tid |
| Håll | Skeppet har varit i en zon en sammanlagd tid | Zon, tid |
| Flygkonst | En fart, en bana eller en slunga har uppnåtts | Minsta fart, antal varv runt en kropp, slunga förbi en viss kropp |
| Osedd | Ingen vakt har upptäckt skeppet | Vilka vakter |

Varje mål kan vara obligatoriskt, valfritt eller dolt tills en händelse visar det, och kan ha tidsgräns och bränslegräns.

**Händelser**

| Del | Val |
|---|---|
| När | Uppdraget börjar · en tid har gått · ett föremål går in i eller ut ur en zon · ett föremål förstörs · ett föremåls skrov går under en gräns · en last lämnas · ett plock tas · en räknare når ett värde · ett mål uppfylls eller misslyckas · spelaren landar · spelaren förstörs · en fart uppnås i en zon · en tryckvåg når en zon |
| Om | En räknare jämförs med ett värde · en flagga är satt · ett föremål finns kvar · spelaren har ett visst plock eller en viss last · tiden är före eller efter en gräns · svårighetsgraden är en viss |
| Gör | Visa text · visa eller dölj ett mål · sätt ett mål som uppfyllt eller misslyckat · skicka in en grupp skepp · öppna eller stäng en dörr · slå på eller av en gravitationskälla eller ändra dess styrka · starta eller stoppa en kropps bana · utlös en explosion eller tryckvåg · ge eller ta ett plock · ändra en räknare eller flagga · starta en tidräknare · flytta kameran · spela ett ljud eller byt musik · spara kontrollpunkt · flytta ett föremål · byt lag på ett torn · avsluta uppdraget som vunnet eller förlorat |

<!-- KRAV-TABELL kapitel=10 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R10.01 | Ett uppdrag ska bestå av en bana, en lista av mål, en lista av händelser, startutrustning och texter, lagrat i en egen uppdragsfil som namnger sin bana. | Ska | W7 | Önskemål | klar |
| FX_R10.02 | Måltyperna i tabellen ska finnas, var och en med sina inställningar. | Ska | W7 | Önskemål | klar |
| FX_R10.02.01 | Måltypen Nå plats ska finnas: uppfyllt när skeppet är i en zon eller har passerat en port. Inställningar: zon, minsta eller högsta fart, måste landa. | Ska | W7 | Önskemål | klar |
| FX_R10.02.02 | Måltypen Förstör ska finnas: uppfyllt när angivna föremål är förstörda. Inställningar: vilka, antal av en grupp. | Ska | W7 | Önskemål | klar |
| FX_R10.02.03 | Måltypen Skydda ska finnas: uppfyllt när angivet föremål finns kvar när uppdraget slutar. Inställningar: vilket, lägsta skrov. | Ska | W7 | Önskemål | klar |
| FX_R10.02.04 | Måltypen Leverera ska finnas: uppfyllt när en last har lämnats i en zon. Inställningar: last, zon, högsta skada. | Ska | W7 | Önskemål | klar |
| FX_R10.02.05 | Måltypen Samla ska finnas: uppfyllt när ett antal plock har tagits eller burits hem. Inställningar: antal, bas. | Ska | W7 | Önskemål | klar |
| FX_R10.02.06 | Måltypen Överlev ska finnas: uppfyllt när en tid har gått. Inställningar: tid. | Ska | W7 | Önskemål | klar |
| FX_R10.02.07 | Måltypen Håll ska finnas: uppfyllt när skeppet har varit i en zon en sammanlagd tid. Inställningar: zon, tid. | Ska | W7 | Önskemål | klar |
| FX_R10.02.08 | Måltypen Flygkonst ska finnas: uppfyllt när en fart, en bana eller en slunga har uppnåtts. Inställningar: minsta fart, antal varv runt en kropp, slunga förbi en viss kropp. | Ska | W7 | Önskemål | klar |
| FX_R10.02.09 | Måltypen Osedd ska finnas: uppfyllt när ingen vakt har upptäckt skeppet. Inställningar: vilka vakter. | Ska | W7 | Önskemål | klar |
| FX_R10.03 | Ett uppdrag ska vara vunnet när alla obligatoriska mål är uppfyllda, och förlorat när ett obligatoriskt mål misslyckas eller spelaren saknar liv. | Ska | W7 | Förslag | klar |
| FX_R10.04 | Händelser ska ha formen när–om–gör med valen i tabellen. En händelse ska kunna ha flera villkor, som alla ska gälla, och kunna gälla en gång eller varje gång, med valfri fördröjning. | Ska | W7 | Önskemål | klar |
| FX_R10.04.01 | Utlösaren »uppdraget börjar« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.02 | Utlösaren »en tid har gått« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.03 | Utlösaren »ett föremål går in i eller ut ur en zon« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.04 | Utlösaren »ett föremål förstörs« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.05 | Utlösaren »ett föremåls skrov går under en gräns« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.06 | Utlösaren »en last lämnas« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.07 | Utlösaren »ett plock tas« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.08 | Utlösaren »en räknare når ett värde« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.09 | Utlösaren »ett mål uppfylls eller misslyckas« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.10 | Utlösaren »spelaren landar« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.11 | Utlösaren »spelaren förstörs« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.12 | Utlösaren »en fart uppnås i en zon« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.13 | Utlösaren »en tryckvåg når en zon« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.14 | Villkoret »en räknare jämförs med ett värde« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.15 | Villkoret »en flagga är satt« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.16 | Villkoret »ett föremål finns kvar« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.17 | Villkoret »spelaren har ett visst plock eller en viss last« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.18 | Villkoret »tiden är före eller efter en gräns« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.19 | Villkoret »svårighetsgraden är en viss« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.20 | Åtgärden »visa text« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.21 | Åtgärden »visa eller dölj ett mål« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.22 | Åtgärden »sätt ett mål som uppfyllt eller misslyckat« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.23 | Åtgärden »skicka in en grupp skepp« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.24 | Åtgärden »öppna eller stäng en dörr« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.25 | Åtgärden »slå på eller av en gravitationskälla eller ändra dess styrka« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.26 | Åtgärden »starta eller stoppa en kropps bana« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.27 | Åtgärden »utlös en explosion eller tryckvåg« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.28 | Åtgärden »ge eller ta ett plock« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.29 | Åtgärden »ändra en räknare eller flagga« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.30 | Åtgärden »starta en tidräknare« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.31 | Åtgärden »flytta kameran« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.32 | Åtgärden »spela ett ljud eller byt musik« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.33 | Åtgärden »spara kontrollpunkt« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.34 | Åtgärden »flytta ett föremål« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.35 | Åtgärden »byt lag på ett torn« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.36 | Åtgärden »avsluta uppdraget som vunnet eller förlorat« ska finnas. | Ska | W7 | Önskemål | klar |
| FX_R10.04.37 | Utlösaren »ett föremål som uppdraget behöver går förlorat« ska finnas. | Ska | W7 | Granskning | klar |
| FX_R10.05 | Uppdrag ska kunna ha namngivna räknare, flaggor och tidräknare som händelser läser och ändrar. | Ska | W7 | Förslag | klar |
| FX_R10.06 | Händelser ska kunna ändra gravitationen och utlösa tryckvågor, så att banans fysik kan vara en del av berättelsen. | Ska | W7 | Önskemål | klar |
| FX_R10.07 | Texter ska visas på en meddelandetavla som skrivs fram tecken för tecken med ljud, och som en genomgång före och en sammanfattning efter uppdraget. | Bör | W7 | FS-2007 | klar |
| FX_R10.08 | Aktuella mål ska visas på skärmen, med markering i världen och på radarn. | Ska | W7 | Förslag | klar |
| FX_R10.09 | En kontrollpunkt ska spara var ett förstört skepp fortsätter, och skeppet ska fortsätta därifrån. Uppdragets räknare, flaggor, tidur och mål fortsätter som de står. | Ska | W7 | Förslag | pågår |
| FX_R10.10 | Uppdragets byggare ska kunna ange gränser för ett till tre stjärnor efter tid, bränsle och skada. | Bör | W7 | Förslag | klar |
| FX_R10.11 | Uppdrag ska kunna ordnas i en kampanj, där ett uppdrag låses upp av ett eller flera andra. Framstegen ska sparas. | Ska | W7 | FS-2007 | klar |
| FX_R10.12 | Mål och händelser ska peka på föremål med de namn de fått i editorn. Byter ett föremål namn ska alla hänvisningar följa med; tas det bort ska editorn varna. | Ska | W7 | Förslag | klar |
| FX_R10.13 | Uppdragslogiken ska köras i simuleringen och vara deterministisk. | Ska | W7 | Förslag | klar |
| FX_R10.14 | Inget i ett uppdrag ska kräva programmering. | Ska | W7 | Önskemål | klar |
| FX_R10.15 | Egna skript som komplement för avancerade byggare. | Kan | Senare | Förslag | struken |
<!-- /KRAV-TABELL -->

## 11. Editor

Editorn är en del av spelet och ritar banan med samma grafik som spelet. Det viktigaste den ska göra, utöver att rita, är att göra gravitationen synlig: var drar det, hur hårt, vart tar en kropp vägen om jag släpper den här. Utan det blir banbygge med gravitation gissningar.

<!-- KRAV-TABELL kapitel=11 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R11.01 | Editorn ska vara inbyggd i spelet. Man ska kunna gå från redigering till provspel och tillbaka på under två sekunder, och börja provspelet på valfri plats. | Ska | W5 | Önskemål | pågår |
| FX_R11.02 | Man ska kunna skapa, öppna, spara och spara som, och ange banans namn, byggare, beskrivning, lägen och inställningar enligt FX_R07.01. | Ska | W5 | Önskemål | klar |
| FX_R11.03 | Väggar ska ritas som polygoner: lägga till, flytta och ta bort punkter, med fästning mot rutnät och vinklar medan väggen ritas, och med väggens material (studs, friktion, skada och tålighet) som egna värden. | Ska | W5 | Fysix | pågår |
| FX_R11.04 | Alla föremål som finns i spelet ska kunna placeras, flyttas, vridas, skalas, kopieras och tas bort, ett eller flera åt gången. | Ska | W5 | Önskemål | klar |
| FX_R11.05 | Ångra och gör om ska finnas i minst 100 steg. | Ska | W5 | Förslag | klar |
| FX_R11.06 | En egenskapspanel ska visa alla egenskaper hos det markerade föremålet, med enhet, och förvalet i fältets hjälptext. Med flera markerade visar den hur många de är. | Ska | W5 | Fysix | pågår |
| FX_R11.07 | Gravitationsfältet ska kunna visas ovanpå banan, med räckvidd per källa och den gräns där dragningen är lika med Fighterns acceleration med full tank och utan utrustning. | Ska | W5 | Förslag | klar |
| FX_R11.08 | Fasta banor för planeter och månar ska ritas ut, och en tidsreglage ska visa var kropparna är vid en viss speltid. | Ska | W5 | Förslag | klar |
| FX_R11.09 | Man ska kunna släppa en provkropp med vald hastighet och se dess väntade bana, med hänsyn till kroppar som rör sig. | Ska | W5 | Förslag | klar |
| FX_R11.10 | Ett spegelverktyg ska kunna hålla en bana symmetrisk i två eller fyra delar, för rättvisa flerspelarbanor. Spegeln gäller det som ritas medan den är på; kopior och en bana som öppnas på nytt får inga spegelbilder. | Bör | W5 | Förebild | pågår |
| FX_R11.11 | Mål och händelser ska byggas i formulär med rullistor, där föremål väljs genom att klicka på dem i banan. | Ska | W7 | Önskemål | klar |
| FX_R11.12 | Editorn ska kontrollera banan och lista fel: startpunkt i vägg eller kropp, för stark dragning vid start, mål som pekar på föremål eller zoner som saknas, zon som ligger helt i en vägg, läge utan nödvändiga föremål. | Ska | W5 | Fysix | klar |
| FX_R11.13 | Ett urval ska kunna sparas som byggblock och återanvändas i andra banor. | Bör | W9 | Förslag | klar |
| FX_R11.14 | Banfilen ska vara läsbar JSON med versionsnummer. Äldre versioner ska läsas in och föras över; okända fält ska ge ett fel som anger fältets namn. | Ska | W1 | Fysix | klar |
| FX_R11.15 | En bana ska kunna lämnas ut som en enda fil och läsas in av någon annan. | Ska | W5 | Förslag | klar |
| FX_R11.16 | Provspel ska visa tid, bränsle, högsta fart och skada, som underlag för stjärngränser och rekord. | Bör | W7 | Förslag | klar |
| FX_R11.17 | Editorn ska ha fri panorering och zoom, översiktskarta och tangentbordsgenvägar för de vanligaste verktygen. | Ska | W5 | Förslag | klar |
| FX_R11.18 | Dekor ska kunna läggas i lager bakom och framför spelplanet. | Bör | W9 | FS-2007 | klar |
| FX_R11.19 | Kampanjer ska sättas ihop i editorn: ordning, upplåsning och texter. | Bör | W7 | Förslag | klar |
| FX_R11.20 | En editor för skeppsformer och skeppsklasser. | Kan | W9b | Förslag | pågår |
| FX_R11.21 | Provspelet ska ha en panel som visar utlösta händelser i ordning, räknarnas värden och målens läge, och där en händelse kan utlösas för hand. | Ska | W7 | Granskning | klar |
| FX_R11.22 | Editorn ska ha ett verktyg för att sätta ihop grupper av skepp som en händelse kan skicka in. | Ska | W6 | Granskning | klar |
| FX_R11.23 | Editorn ska ha ett verktyg för att rita vägar som skepp kan följa. | Ska | W6 | Granskning | klar |
| FX_R11.24 | Editorn ska ha en lista över banans föremål med sökning på namn och möjlighet att gå till föremålet. | Ska | W5 | Granskning | klar |
| FX_R11.25 | Editorn ska vid markören visa flykthastighet, fart för cirkelbana och hur många grader en passage i angiven fart svänger. | Bör | W5 | Granskning | klar |
| FX_R11.26 | Varje medföljande bana och uppdrag ska kunna öppnas i editorn och sparas som eget. | Ska | W5 | Granskning | klar |
| FX_R11.27 | Editorn ska varna när en kropps bana korsar en vägg eller en annan kropps bana. | Ska | W5 | Granskning | klar |
| FX_R11.28 | Provspel ska kunna börja från en kontrollpunkt med dess sparade uppdragsläge. | Bör | W7 | Granskning | klar |
<!-- /KRAV-TABELL -->

## 12. Datorstyrda skepp

Datorstyrda skepp flyger med samma fysik och samma reglage som spelaren. XPilots robotar var enligt veteranerna dumma men fyllde ändå sin uppgift; ambitionen här är densamma till en början: begripliga motståndare som inte kraschar i onödan, inte mästare.

<!-- KRAV-TABELL kapitel=12 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R12.01 | Datorstyrda skepp ska styras genom samma indata som en spelare (rotera, gasa, skjuta) och lyda samma fysik. | Ska | W3 | Förslag | klar |
| FX_R12.02 | Beteendet ska väljas i prioritetsordning: undvik krock, undvik skott, tanka eller laga vid behov, utför uppgift eller anfall, annars patrullera. | Ska | W6 | Förebild | klar |
| FX_R12.03 | Datorstyrda skepp ska använda banprognosen (FX_R04.21) för att inte falla in i kroppar eller flyga in i väggar, och ska kunna sväva och hålla en bana. | Ska | W6 | Förebild | klar |
| FX_R12.04 | Minst tre svårighetsgrader ska finnas, som skiljer i reaktionstid, siktfel, anfallslust och om sikten tar hänsyn till gravitationen. | Ska | W6 | FS-2007 | klar |
| FX_R12.05 | På högsta svårighetsgrad ska datorstyrda skepp kunna använda slungor och krökta skott: skott som gravitationen böjer runt eller förbi en kropp mot målet. | Kan | W9b | Förslag | pågår |
| FX_R12.06 | Fiendetyperna drönare, jaktskepp, bombare, minläggare och kanontorn ska finnas. | Ska | W6 | Förslag | klar |
| FX_R12.07 | Byggaren ska i editorn kunna ge varje skepp ett beteende: följ en väg, vakta en zon, eskortera, jaga, fly. | Ska | W6 | FS-2007 | klar |
| FX_R12.08 | Ett moderskepp ska röra sig trögt, låta tornen sikta var för sig, kunna släppa jaktskepp, och ändra beteende när delar slås ut. | Ska | W8 | FS-2007 | klar |
| FX_R12.09 | Datorstyrda motståndare i flerspelarlägen ska ha namn och personlighet (anfallslust, försiktighet) och minnas vem som senast sköt ned dem. | Bör | W8 | Förebild | klar |
| FX_R12.10 | Datorstyrda skepp ska inte skjuta på ett skepp som har osårbarhet efter återuppståndelse. | Ska | W3 | Förslag | klar |
| FX_R12.11 | Svårighet som anpassar sig efter hur spelaren klarar sig. | Kan | Senare | FS-2007 | struken |
| FX_R12.12 | Datorstyrda skepp som lär sig av hur de blir nedskjutna. | Kan | Senare | FS-2007 | struken |
| FX_R12.13 | En enkel datorstyrd motståndare ska kunna väljas i Duell. | Ska | W3 | Granskning | klar |
<!-- /KRAV-TABELL -->

## 13. Poäng och framsteg

<!-- KRAV-TABELL kapitel=13 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R13.01 | Per spelare och match ska följande räknas: avlossade skott, träffar, förstörda skepp, förluster, egna krascher, flygtid, bränsle, högsta fart och antal slungor. | Ska | W3 | FS-2007 | klar |
| FX_R13.02 | En resultatskärm ska visas efter varje match och uppdrag. | Ska | W3 | FS-2007 | klar |
| FX_R13.03 | Duell ska kunna spelas i serie, först till ett antal vunna matcher. | Bör | W3 | Förslag | klar |
| FX_R13.04 | Rekord ska sparas per bana, läge och regeluppsättning. Ett rekord satt med andra regler än lägets standardregeluppsättning ska märkas "Ändrade regler". | Ska | W5 | Förebild | klar |
| FX_R13.05 | Flygkonst ska ge poäng och synligt erkännande: slunga, nära passage, fullt varv i bana, träff med krökt skott, landning på rörlig kropp. | Bör | W7 | Förslag | klar |
| FX_R13.06 | Uppdrag ska ge stjärnor enligt FX_R10.10 och kampanjen ska visa dem. | Bör | W7 | Förslag | klar |
| FX_R13.07 | En turnering för upp till åtta lokala spelare ska kunna spelas, alla mot alla, med 3 poäng för vinst och 1 för oavgjort. | Bör | W8 | Förebild | klar |
| FX_R13.08 | I Strid ska poängen för ett nedskjutet skepp bero på skillnaden i poäng mellan de två, så att den som ligger under tjänar mer. | Bör | W10 | Förebild | planerad |
| FX_R13.09 | En spelarprofil ska spara namn, färg, tangenter, framsteg och statistik. | Ska | W5 | FS-2007 | klar |
| FX_R13.10 | I flerspelarlägen ska alla skepp och vapen vara tillgängliga från början. | Ska | W8 | Förslag | klar |
| FX_R13.11 | En lokal ranglista mellan profiler ska bestå mellan spelomgångar och uppdateras efter varje match. | Ska | W8 | Granskning | klar |
| FX_R13.12 | Utseenden som inte påverkar spelet (skeppsform, motorflammans färg, explosionsstil) ska kunna låsas upp av stjärnor och flygkonst. | Bör | W9 | Granskning | pågår |
<!-- /KRAV-TABELL -->

## 14. Effekter

**Tryckvågen** är spelets signatureffekt och har två sidor som hör till samma händelse. I simuleringen är den en ring som växer ut från en explosion och knuffar allt den passerar. På skärmen förvränger samma ring hela den ritade världen, så att bakgrund, väggar, planeter, skepp och partiklar buktar när fronten går förbi. En liten explosion ger en krusning; en stor ger en våg som går genom hela banan.

Bilden ritas i tre steg: först hela världen till en bild i minnet, sedan förvrängning av den bilden längs alla aktiva vågfronter, sedan glöd, och sist gränssnittet ovanpå, oförvrängt. Det är därför spelet behöver grafikkortet och libGDX.

Effekter ska förstärka det som händer, inte dölja det. Forskningen som spelanalysen hänvisar till fann att måttlig mängd effekter slog både ingen och extrem, så allt ska gå att skruva ned.

<!-- KRAV-TABELL kapitel=14 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R14.01 | En tryckvåg ska vara en händelse i simuleringen med centrum, energi, frontfart, frontbredd och största radie. Den ska skapas en gång per explosion. | Ska | W4 | Fysix | klar |
| FX_R14.02 | När fronten passerar ett föremål ska det få en knuff utåt, en gång per våg, som avtar med avståndet och delas med föremålets massa, för skott och splitter minst `wave.leastMass`. Nära centrum ska vågen också skada. | Ska | W4 | Önskemål | klar |
| FX_R14.03 | Allt som ritas i världen (bakgrund, kroppar, väggar, skepp, skott, partiklar) ska förvrängas av vågfronten när den passerar. Gränssnittet ska inte förvrängas. | Ska | W4 | Önskemål | klar |
| FX_R14.04 | Minst åtta vågor ska kunna förvränga bilden samtidigt. | Ska | W4 | Förslag | klar |
| FX_R14.05 | Vågor ska finnas i storlekarna liten, medel och stor. Explosionens storlek ska följa det förstörda föremålets massa. | Ska | W4 | Önskemål | klar |
| FX_R14.06 | Knuffen från en våg ska dämpas bakom väggar och fasta kroppar. | Bör | W9 | Förslag | klar |
| FX_R14.07 | Motorstoftet ska byta färg med åldern, från vitt och gult vid munstycket över rött till grått, och tona till genomskinligt under sin livstid. | Ska | W1 | FS-2007 | klar |
| FX_R14.08 | Stjärnstoft, glesa partiklar i spelvärlden, ska dras mot kroppar, virvla runt dem och knuffas av skepp, motorstrålar och tryckvågor. Tätheten ska anges per bana. | Ska | W9 | Önskemål | klar |
| FX_R14.09 | En fjärran stjärnbakgrund i lager ska röra sig mot kameran så att egen fart och riktning går att bedöma även i tom rymd. | Ska | W1 | Förebild | klar |
| FX_R14.10 | Ett bakgrundsnät ska kunna visas, som buktar in mot kroppar i proportion till dragningen och krusas av tryckvågor, så att gravitationen syns. | Bör | W9 | Förslag | pågår |
| FX_R14.11 | Ljuset från stjärnor i bakgrunden ska böjas nära tunga kroppar. | Kan | W9 | Önskemål | klar |
| FX_R14.12 | Linjegrafiken ska ha glöd, och ljuskällor (motorer, explosioner, stjärnor) ska lysa upp det som är nära. | Bör | W9 | Förslag | klar |
| FX_R14.13 | En explosion ska bestå av blixt, splitter, gnistor, rök, tryckvåg, ljud och skärmskak. Tryckvågens storlek (liten, medel, stor) följer det förstörda föremålets massa; blixt, gnistor, rök, ljud och skärmskak skalas efter tryckvågen, och splittret efter massan. | Ska | W4 | Önskemål | klar |
| FX_R14.14 | Väggkontakt ska ge gnistor i proportion till farten, och en sköldträff ska visa från vilket håll den kom. | Bör | W4 | Förslag | klar |
| FX_R14.15 | En lyckad slunga och fart över det mjuka taket ska synas och höras, till exempel som fartstreck och en stigande ton. | Bör | W9 | Förslag | pågår |
| FX_R14.16 | Förvrängning, skärmskak, blixtar och partikelmängd ska kunna ställas var för sig från 0 till 100 %. Spelet ska vara fullt spelbart med allt på 0. | Ska | W4 | Förslag | pågår |
| FX_R14.17 | Skepp och skott ska alltid ritas ovanpå partiklar och rök och aldrig döljas av effekter. | Ska | W4 | Förebild | klar |
| FX_R14.18 | Kort tidsfördröjning vid mycket stora explosioner i enspelarläge. | Kan | W9 | Förslag | klar |
| FX_R14.19 | Bildstilen ska vara linjegrafik mot mörk bakgrund med högst åtta grundfärger. Spelare och lag ska skiljas åt med både färg och form. | Ska | W1 | FS-2007 | pågår |
| FX_R14.20 | En världsvåg, som når hela banan, ska finnas och kunna utlösas av uppdrag. | Ska | W9 | Önskemål | klar |
<!-- /KRAV-TABELL -->

## 15. Ljud och musik

Ljud och musik skapas med kod ur parameterfiler: syntljud för effekterna och genererade slingor i lager för musiken. Det ger inga licensfrågor, och varje ljud går att ändra och testa. Det går att byta mot inspelat ljud senare utan att något annat ändras.

libGDX ljud kan ställa styrka, tonhöjd och sidoläge per ljud, men har inget filter och ingen förtur mellan ljud. Spelet ställer därför in 48 ljudkällor och sköter förturen själv, och "dämpning" betyder sänkt styrka och ton.

<!-- KRAV-TABELL kapitel=15 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R15.01 | Motorn ska ha ett oavbrutet ljud som följer gaspådraget i styrka och ton, och vara spelets djupaste ljud. | Ska | W3 | Förebild | klar |
| FX_R15.02 | Varje händelse i listan ska ha ett eget ljud: skott från varje vapen, sköldträff, skrovträff, väggkontakt, explosion i varje storlek, plock, landning, tankning, målsökning och varningar för lågt bränsle och skrov. Inga två ska dela ljud. | Ska | W3 | FS-2007 | klar |
| FX_R15.03 | Ljud ska placeras i sidled och dämpas efter avståndet till kameran. | Ska | W3 | Förslag | klar |
| FX_R15.04 | Gravitationen ska höras: en låg ton som växer med dragningen där skeppet är. | Bör | W9 | Förslag | pågår |
| FX_R15.05 | När en tryckvåg passerar kameran ska en duns höras, och övrigt ljud ska sänkas i styrka och ton en kort stund. | Bör | W9 | Förslag | pågår |
| FX_R15.06 | Musik ska finnas i lager som följer läget: lugn, spänning, strid. Banan ska välja musik. | Bör | W9 | FS-2007 | pågår |
| FX_R15.07 | Ljudstyrka ska ställas in var för sig för allt, effekter, musik och gränssnitt. | Ska | W3 | Fysix | klar |
| FX_R15.08 | Minst 32 ljud ska kunna spelas samtidigt. När alla röster är upptagna ska det minst viktiga ljudet ge plats för ett viktigare, enligt en angiven förtursordning. Ljudresurser ska återanvändas och frigöras; ljud får inte laddas eller skapas i spelslingan. | Ska | W3 | Fysix | klar |
| FX_R15.09 | Ljudfel ska loggas och inte tystas ned. | Ska | W3 | Fysix | klar |
| FX_R15.10 | Alla ljud ska ligga som filer som går att byta ut. | Bör | W3 | Förslag | klar |
| FX_R15.11 | Ljudeffekter och musik ska skapas ur parameterfiler i projektet (syntes), så att varje ljud går att återskapa och ändra. | Ska | W3 | Önskemål | klar |
| FX_R15.12 | Projektet ska ha en förteckning över allt ljud-, bild- och textmaterial med källa och licens. | Ska | W3 | Granskning | klar |
<!-- /KRAV-TABELL -->

## 16. Gränssnitt

<!-- KRAV-TABELL kapitel=16 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R16.01 | HUD ska visa skrov, sköld, energi och bränsle som mätare med siffra, och fart, valt vapen med ammunition, liv eller poäng och aktuellt mål. | Ska | W3 | FS-2007 | klar |
| FX_R16.02 | Runt skeppet ska en pil kunna visa färdriktning och fart, och en annan den sammanlagda gravitationens riktning och styrka. | Ska | W2 | Förslag | klar |
| FX_R16.03 | Banprognosen ska kunna visas som en linje framför skeppet. Regeluppsättningen ska avgöra om den är tillåten; den ska vara på som förval i Modern och av i Klassisk. | Ska | W2 | Förslag | klar |
| FX_R16.04 | Menyerna ska omfatta huvudmeny (Spela, Editor, Inställningar, Avsluta), val av läge, bana, skepp och utrustning, paus och resultat. | Ska | W3 | FS-2007 | klar |
| FX_R16.05 | Esc ska pausa under spel och gå tillbaka i menyer. Resultatskärmen lämnas genom sina val. Programmet ska avslutas från menyn. | Ska | W3 | Fysix | pågår |
| FX_R16.06 | Inställningar ska finnas för bild (fönstrets storlek, fönster eller helskärm, bildsynk, effektnivåer), ljud, styrning, flyghjälp och språk. Varje inställning ska ha verkan. | Ska | W3 | Fysix | pågår |
| FX_R16.07 | Spelet ska kunna köras i fönster och i helskärm utan att byta skärmens upplösning. | Ska | W1 | Fysix | pågår |
| FX_R16.08 | En kartvy ska visa hela banan med kroppar, banor, mål och den egna positionen, inom en ram och med en teckenförklaring. | Bör | W7 | FS-2007 | klar |
| FX_R16.09 | Gränssnittet ska finnas på svenska och engelska, med texterna i resursfiler. | Ska | W5 | Förslag | klar |
| FX_R16.10 | Gränssnittet ska ha färgval som fungerar vid nedsatt färgseende, möjlighet att minska blixtar, och val mellan att hålla och växla för gas och förmågor. | Bör | W9 | Förslag | pågår |
| FX_R16.11 | I utvecklingsläge ska en panel visa bildfrekvens, stegtid, antal föremål per nivå och reglage för avstämningsvärden. | Ska | W1 | Förslag | klar |
| FX_R16.12 | Spelare ska kunna chatta med varandra i nätverksspel. | Bör | W10 | FS-2007 | planerad |
| FX_R16.13 | En förevisning där botar spelar en duell bakom huvudmenyn, samt eftertexter. | Kan | W9 | FS-2007 | klar |
| FX_R16.14 | Inställningarna ska ha en tangenttestare som visar vilka tangenter som går att hålla nere samtidigt. | Bör | W3 | Granskning | klar |
| FX_R16.15 | Textstorleken i gränssnittet ska gå att ställa in. | Bör | W3 | Granskning | klar |
| FX_R16.16 | Menyer, HUD, resultat och editorns panel ska ritas i spelets bildstil och genom glöden, med samma färgroller, typografi och avstånd på alla skärmar. | Bör | W9 | Önskemål | pågår |
| FX_R16.17 | Gränssnittet ska använda ett medföljande typsnitt med fri licens, med å, ä, ö och tecken som ², skarpt i varje textstorlek och med siffror av samma bredd i HUD:en. Licensen ska följa med spelet och nämnas i eftertexterna. | Bör | W9 | Önskemål | pågår |
| FX_R16.18 | Varje skärm ska vara genomgången för layout, ordval och enhetlighet på svenska och engelska, och dess texter ska få plats från 1024 × 640 på båda språken. | Bör | W9 | Önskemål | pågår |
| FX_R16.19 | Menyernas hjälprader ska nämna knapparna för den enhet spelaren styr med, tangentbord eller handkontroll. | Bör | W9 | Önskemål | klar |
| FX_R16.20 | Text som ritas över spelvärlden, som resultat och provspelets panel, ska ha en bakgrund som håller den läsbar över allt som ritas under. | Bör | W9 | Önskemål | pågår |
| FX_R16.21 | Menyerna ska visa den valda raden tydligt, dela uppställningen i matchen och ett kort per spelare, visa tabeller i kolumner och visa en bild av vald bana eller valt skepp. | Bör | W9 | Önskemål | pågår |
<!-- /KRAV-TABELL -->

## 17. Nätverk

Den ursprungliga planen nämnde XPilot som förebild och bad om lag-kompensation. Spelanalysen visade att XPilot inte har någon: klienten ritar bara serverns bildrutor, och spelet var ändå spelbart upp till ungefär 150 ms. Kraven följer därför XPilots enkla och beprövade grund och lägger till det som saknades där, i två steg: först utjämning av andras rörelser, sedan förutsägelse av det egna skeppet.

Tre val tidigare i dokumentet finns till för nätverkets skull: fast tidssteg och determinism (kapitel 4), kroppar i fasta banor som inte behöver skickas (FX_R04.12), och partiklar som inte påverkar utgången (FX_R05.15).

<!-- KRAV-TABELL kapitel=17 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R17.01 | Servern ska äga simuleringen. Klienter skickar bara sina reglage och får aldrig bestämma positioner eller träffar. | Ska | W10 | Förebild | planerad |
| FX_R17.02 | Speldata ska skickas över UDP. Sådant som måste komma fram (anslutning, banfil, händelser, chatt) ska gå på en tillförlitlig kanal. | Ska | W10 | FS-2007 | planerad |
| FX_R17.03 | Klienten ska skicka hela sitt reglageläge med löpnummer 30–60 gånger per sekund och upprepa det tills servern kvitterat. | Ska | W10 | Förebild | planerad |
| FX_R17.04 | Servern ska skicka världens läge minst 30 gånger per sekund, begränsat till det som är nära klientens synfält, och bara det som ändrats. | Ska | W10 | Förebild | planerad |
| FX_R17.05 | Klienten ska rita andra skepp och föremål utjämnat mellan två mottagna lägen, 100 ms bakåt i tiden som förval. | Ska | W10 | FS-2007 | planerad |
| FX_R17.06 | Det egna skeppet ska förutsägas i klienten och rättas mot serverns svar över högst 0,2 s. | Bör | W10 | FS-2007 | planerad |
| FX_R17.07 | Spelet ska vara spelbart vid 150 ms tur och retur, 2 % tappade paket och 20 ms variation: åtta klienter ska kunna fullfölja en match under de villkoren. Fördröjningen ska visas för spelaren. | Ska | W10 | Förebild | planerad |
| FX_R17.08 | Kroppar i fasta banor ska räknas ur den gemensamma speltiden och inte skickas. | Ska | W10 | Förslag | planerad |
| FX_R17.09 | Partiklar ska räknas i varje klient. Skott och splitter ska skickas som födelsehändelser och därefter räknas på båda sidor. | Ska | W10 | Förslag | planerad |
| FX_R17.10 | Servern ska kunna köras fristående utan grafik från kommandoraden, och startas inifrån spelet av den som bjuder in. | Ska | W10 | Förebild | planerad |
| FX_R17.11 | Servrar i det lokala nätet ska hittas automatiskt. Det ska också gå att ansluta med adress. | Ska | W10 | FS-2007 | planerad |
| FX_R17.12 | Minst 8 spelare ska kunna spela samtidigt, med 16 som mål. | Ska | W10 | Förslag | planerad |
| FX_R17.13 | Spelare ska kunna ansluta och lämna under pågående match, och datorstyrda skepp ska fylla luckorna. | Bör | W10 | Förebild | planerad |
| FX_R17.14 | En klient som saknar banan ska få den från servern, med kontrollsumma. | Ska | W10 | FS-2007 | planerad |
| FX_R17.15 | Protokollet ska ha versionsnummer, och klienter med annan version ska nekas med ett besked som anger båda versionerna. | Ska | W10 | Förslag | planerad |
| FX_R17.16 | Träffbedömning som tar hänsyn till skyttens fördröjning. | Kan | W10 | FS-2007 | planerad |
| FX_R17.17 | Det ska gå att ansluta till en server över internet, genom en öppnad port eller en mellanserver. | Bör | W10 | Granskning | planerad |
| FX_R17.18 | Servern ska kunna rätta och ta bort skott och splitter som klienten räknat fel. | Ska | W10 | Granskning | planerad |
| FX_R17.19 | När en spelare tappar anslutningen ska en datorstyrd spelare ta över skeppet eller skeppet tas bort, enligt regeluppsättningen. Paus ska inte finnas i nätverksspel. | Ska | W10 | Granskning | planerad |
| FX_R17.20 | Utvecklingsläget ska ha en inbyggd simulator för fördröjning, tappade paket och variation. | Ska | W10 | Granskning | planerad |
<!-- /KRAV-TABELL -->

## 18. Teknik och arkitektur

Spelet skrivs i Java 21 med libGDX och byggs med Gradle. Den viktigaste arkitekturregeln är att allt med logik är ren Java utan grafik, ljud eller klocka. Simuleringen får indata, tar ett steg och lämnar händelser. Det gör den testbar utan skärm, körbar på en server och möjlig att spela upp igen.

| Modul | libGDX | Innehåll | Beror på |
|---|---|---|---|
| `format` | nej | Dataklasser, JSON, versionsbyte, kontroll, egenskapsschema | – |
| `sim` | nej | Fysik, vapen, regler, uppdragslogik, händelser | format |
| `ai` | nej | Botar: läser världen, lämnar reglage | sim |
| `session` | nej | Matchslinga, indatakällor, repris, telemetri | sim, ai |
| `client-core` | nej | Kamera, partiklar, ritlista, ljudstyrning, tangentmappning, menyer och HUD som tillstånd | session |
| `editor-core` | nej | Dokument, kommandon med ångra, verktyg | format, sim |
| `client-gdx` | ja | Ritsteg, shaders, scene2d-vyer, ljud- och handkontrollsadaptrar | client-core, editor-core |
| `desktop` | ja | Start, paketering | client-gdx |
| `net`, `server` | nej | Protokoll, transport, fristående värd | session |
| `testkit`, `kravtool`, `archtest` | nej | Testhjälp, kravspårning, arkitekturregler | – |

En modul skapas i den våg som först behöver den. Tre val i uppdelningen är värda att förklara:

- **Klienten är delad i två.** Allt med logik (kamera, partiklar, vad som ska ritas, vilket ljud som ska spelas, menyernas tillstånd) ligger i `client-core` och testas utan grafikkort. `client-gdx` är tunna adaptrar mot libGDX.
- **Botarna ligger utanför simuleringen.** En bot kan bara läsa världen och lämna reglage, precis som en spelare (FX_R12.01), och en repris håller även om boten skrivs om.
- **Fysiken skrivs själv** i stället för att använda Box2D. Skälen är gravitationsmodellen, de tre nivåerna av föremål och kravet på determinism.

Gränssnitten mellan modulerna beskrivs i `docs/arkitektur/` och ändras bara med en beslutsnotering i `docs/adr/`.

<!-- KRAV-TABELL kapitel=18 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R18.01 | Spelet ska skrivas i Java 21 och byggas med Gradle. Ett kommando ska bygga och köra spelet. Det som dokumentationen säger om bygget ska stämma. | Ska | W0 | Fysix | klar |
| FX_R18.02 | Grafik, ljud, indata och fönster ska gå genom libGDX. | Ska | W3 | Önskemål | klar |
| FX_R18.03 | Koden ska delas i moduler enligt tabellen i kapitel 18. Spelmodulerna utan libGDX får inte bero på libGDX eller annan grafik- eller ljudkod; bygget ska hindra det. | Ska | W0 | Fysix | klar |
| FX_R18.04 | Fysiken ska vara egen kod i modulen sim. | Ska | W1 | Förslag | klar |
| FX_R18.05 | Simuleringen ska använda `StrictMath` för matematiska funktioner, fast ordning vid genomgång av föremål och slumptal med angivet frö. | Ska | W1 | Förslag | klar |
| FX_R18.06 | Ritningen ska gå i stegen värld till minnesbild, förvrängning, glöd, skärm och sist gränssnitt. Kedjan ska finnas från W0, även om stegen är tomma. | Ska | W0 | Önskemål | klar |
| FX_R18.07 | Skepp, vapen, material, effekter, regeluppsättningar och avstämningsvärden ska ligga i JSON-filer i en datakatalog, som läses när spelet startar. | Ska | W1 | Förebild | klar |
| FX_R18.08 | Simuleringen ska ha enhetstester som körs utan grafik vid varje bygge, och minst täcka listan nedan. | Ska | W1 | Fysix | klar |
| FX_R18.09 | En match ska kunna spelas in som startläge, frö och indata, och spelas upp med samma resultat. | Ska | W1 | Förslag | klar |
| FX_R18.10 | All loggning ska gå genom ett loggbibliotek. Fel får inte sväljas tyst. | Ska | W1 | Fysix | klar |
| FX_R18.11 | Projektet får inte innehålla beroenden eller kod som inte används. | Ska | W0 | Fysix | pågår |
| FX_R18.12 | Projektet ska ha en README som säger hur man bygger och kör och vad som fungerar, uppdaterad vid varje milstolpe. | Ska | W0 | Fysix | klar |
| FX_R18.13 | Koden ska ligga i ett git-repo, och bygge och tester ska köras automatiskt vid varje commit. | Ska | W0 | Förslag | klar |
| FX_R18.14 | Medföljande banor ska läsas ur programpaketet och egna banor ur en katalog i användarens hemkatalog, oberoende av varifrån spelet startas. | Ska | W5 | Fysix | klar |
| FX_R18.15 | Editorns gränssnitt ska byggas med libGDX eget gränssnittsbibliotek (scene2d.ui) med VisUI. | Bör | W5 | Förslag | klar |
| FX_R18.16 | Stegtid, rittid och antal föremål ska mätas och kunna visas och loggas. | Ska | W1 | Förslag | klar |
| FX_R18.17 | Simuleringens steg ska inte skapa nya objekt i minnet per föremål och steg, där mätning visar att det spelar roll. | Bör | W4 | Fysix | klar |
| FX_R18.18 | Namn i koden ska vara på engelska. Kravspårningens namn (`@Krav`, `kravtool`, `kravCheck`, `kravGenerate`) är egennamn, som `FX_R`, och undantagna. | Bör | W0 | Förslag | pågår |
| FX_R18.19 | Simuleringen ska efter varje steg lämna en lista av händelser (föremål skapat, träff, explosion, landning, mål uppfyllt, text att visa). Händelserna och den skrivskyddade vyn ska vara enda vägen ut ur simuleringen. | Ska | W1 | Granskning | klar |
| FX_R18.20 | Sandlådans åtgärder, editorns ingrepp och ändrade avstämningsvärden ska gå in i simuleringen som kommandon som spelas in tillsammans med reglagen. | Ska | W1 | Granskning | klar |
| FX_R18.21 | Varje krav ska kunna spåras till de tester som visar det. Bygget ska fallera när ett krav är märkt klart utan test eller noterad mänsklig kontroll, när ett test åberopar ett krav som inte finns, och när de genererade kravdokumenten inte stämmer. | Ska | W0 | Önskemål | klar |
| FX_R18.22 | Varje commit ska ha klarat formatkontroll, snabba tester, arkitekturregler och kravkontroll, och dess meddelande ska ange vilka krav den rör. | Ska | W0 | Önskemål | klar |
| FX_R18.23 | En inspelad match ska bära programversion och kontrollsummor för bana och datafiler, och vägra spelas upp när de inte stämmer. | Ska | W1 | Granskning | klar |
| FX_R18.24 | Ritningen ska räknas relativt kameran, så att precisionen är densamma överallt i en stor bana. | Ska | W1 | Granskning | klar |
| FX_R18.25 | En ändring av ett gränssnitt mellan moduler eller av ett filformat ska ha en beslutsnotering i samma commit. | Ska | W0 | Önskemål | klar |
| FX_R18.26 | Spelet ska gå att bygga och köra på Windows, macOS och Linux. | Ska | Senare | Önskemål | planerad |
<!-- /KRAV-TABELL -->

**Tester som ska finnas från W1** (FX_R18.08), utom sköldtestet som kommer med skölden i W3. De första sex låser fel som kodanalysen fann i gamla Fysix:

1. Inget föremål är kvar inne i en vägg efter ett steg, för infallsfarter från 10 e/s upp till det hårda taket.
2. Inget föremål passerar en 1 e tjock vägg vid det hårda taket.
3. Skölden laddas om till fullt vid simuleringens tidssteg.
4. En cirkelbana håller sig inom 5 % i tio minuter (FX_R04.23).
5. En startpunkt inne i en vägg eller kropp ger ett fel vid laddning.
6. Två föremål som överlappar på var sin sida om en rutgräns hittas av krocksökningen.
7. En passage bakom en måne i rörelse ökar farten. Förbi en stillastående kropp utan slungbonus är farten densamma efter passagen som före, mätt på samma avstånd (FX_R04.13).
8. Samma indata ger samma sluttillstånd i två körningar, och oberoende av bildfrekvens.
9. Dragningen är aldrig större än ytgravitationen och går mjukt mot noll vid räckviddens slut.
10. Kamerans zoom pendlar inte när skeppet ligger på en gräns (FX_R08.09).

## 19. Övriga krav

Prestandatalen är mål. De mäts första gången i W1 och W4 och justeras därefter.

<!-- KRAV-TABELL kapitel=19 -->
| ID | Krav | Prio | Våg | Ursprung | Status |
|---|---|---|---|---|---|
| FX_R19.01 | Spelet ska hålla 60 bildrutor per sekund i 1920 × 1080 på referensdatorn (Apple M1 med inbyggd grafik) i en stressbana med 200 kroppar, 2 000 lätta föremål, 20 000 partiklar och 8 tryckvågor: under en minut får högst 1 % av bildrutorna ta längre än 16,7 ms. | Ska | W9 | Förslag | pågår |
| FX_R19.02 | Ett simuleringssteg ska i snitt ta högst 4 ms vid samma last som FX_R19.01: 200 föremål i nivå A, 2 000 i nivå B och åtta levande tryckvågor. | Ska | W4 | Förslag | pågår |
| FX_R19.03 | Tangenterna ska läsas varje bildruta, och ett tryck ska verka i det första simuleringssteget efter att det lästs, så att tiden från tryck till verkan är högst en bildruta. | Ska | W1 | Förslag | klar |
| FX_R19.04 | Spelet ska nå huvudmenyn inom 5 s och ladda en bana inom 2 s. | Bör | W5 | Förslag | pågår |
| FX_R19.05 | Felaktiga datafiler ska ge ett felmeddelande som anger fil och fält, inte en krasch. | Ska | W1 | Fysix | klar |
| FX_R19.06 | Ett fel i spelslingan ska loggas en gång och föra spelaren till menyn, inte upprepas varje bildruta. | Ska | W1 | Fysix | klar |
| FX_R19.07 | Spelet ska kunna spelas utan nätverksanslutning. | Ska | W1 | Förslag | klar |
| FX_R19.08 | Spelet ska kunna lämnas ut som ett paket med egen Java-miljö, så att användaren inte behöver installera Java. | Ska | W9 | Förslag | pågår |
| FX_R19.09 | Inställningar, profiler, rekord, framsteg och egna banor ska sparas i användarens hemkatalog och överleva en uppdatering av spelet. | Ska | W5 | Förslag | klar |
| FX_R19.10 | En trasig inställnings-, profil- eller sparfil ska sparas undan och ersättas med förval, med ett besked till spelaren. | Ska | W5 | Granskning | klar |
<!-- /KRAV-TABELL -->

## 20. Byggordning

Spelet byggs i elva vågor. Varje våg lämnar något som går att spela, och nästa påbörjas inte förrän vågens grind är passerad: kravmatrisen grön för vågens krav, grindsviten grön, granskningsagenternas rapporter utan öppna hinder, och en mänsklig kontroll noterad. "Komplett spel" är W0–W9; nätverket är W10.

| Våg | Mål | Automatiskt bevis | Mänsklig kontroll |
|---|---|---|---|
| **W0 Grund** | Repo, bygge, kontroller vid commit, kravmatris, agenter, prov av ritkedjan | Ren klon klarar `check`; planterade fel fångas; provbilden matchar referensen | Ett fönster öppnas |
| **W1 Flyglabb A** | Fast tidssteg, gravitation, planet och måne i banor, svepta väggar, ett skepp, motorstoft, enkel kamera, reglagepanel, banformat v1, repris | Testerna 1, 2 och 4–9 i kapitel 18; samma tillståndssumma på tre operativsystem | Är det roligt att flyga i tio minuter? Fortsätt eller tänk om |
| **W2 Flyglabb B och Sandlåda** | Automatisk zoom, banprognos, landning på rörliga kroppar, fartak, slungregler, Sandlåda | Kameran pendlar inte; labbscener för landning och slunga | Kameran känns bra; slungan känns som en vinst |
| **W3 Duell och första bot** | 2–4 lokala spelare, kanon, sköld, HUD, menyer, tangentval, grundljud, enkel bot, Modern och Klassisk | Botmatcher utan låsta lägen; rätt bokföring; menyflöde; ljudreferenser | Två personer vill spela en elfte match |
| **W4 Allt påverkar allt** | Tryckvåg med förvrängning, splitter, rekyl, motorstråle, asteroider, bomb, radar, effektreglage | Rörelsemängd bevaras; steg ≤ 4 ms; bildreferenser med åtta vågor | Explosioner går att läsa; spelbart med effekter på 0 |
| **W5 Editor och lopp** | Editor, fullt banformat med versionsbyte, gravitationsvisning, plattor, bränsle, zoner, portar, lopp, profiler, två språk, grottbanor | Spara–läs ger samma bana; ångra allt ger originalet; botar klarar varje lopp | En spelbar bana byggs på en kvart |
| **W6 Botar och Vågor** | Botar med prioriteter, tre svårighetsgrader, fiendetyper, torn, minor, plock, verktyg för vägar och grupper | Svårare bot vinner oftare; botar kraschar sällan i planeter | Botarna känns rättvisa |
| **W7 Uppdrag och övning** | Mål, utlösare och åtgärder, formulär, händelselogg, förlorade föremål, vajer, övningsuppdrag, kampanj | Ett test per utlösare, villkor och åtgärd; uppdrag genomspelade av skript; kaoskörning utan låsningar | En nybörjare klarar övningen själv |
| **W8 Lag, lägen och skepp** | Erövra flaggan, Samlarkamp, Boll, Håll zonen, Strid, fyra skeppsklasser, övriga vapen, moderskepp, ranglista | Speglade banor ger lika vinstchans; klassdueller inom 35–65 % | Fyra personer spelar varje läge |
| **W9 Finslipning och paket** | Glöd, stjärnstoft, världsvåg, musik i lager, tillgänglighet, paket med egen Java | Bildtid enligt FX_R19.01; ljudkontroll; paketet startar | Ljud och känsla; går på en annan dator |
| **W10 Nätverk** | Protokoll, server, utjämning, serversökning, därefter förutsägelse | Åtta botklienter klarar en match enligt FX_R17.07 | Åtta personer på två nät |

W1 är den avgörande vågen. Där bestäms värdena i kapitel 21, och om flygningen inte blir rolig där hjälper inget av det som kommer efter. W3 är redan ett litet färdigt spel, och W5 ett komplett spel utan botar och uppdrag.

Vad varje våg innehåller i detalj, hur den verifieras och vilka risker den bär står i `docs/genomforandeplan.md`.

## 21. Startvärden för avstämning

Utgångsvärden att börja skruva på i flyglabbet. Jämförelsetalen kommer ur spelanalysen, där Gravity Power-värdena är utlästa ur källkoden för v1.20 och XPilot-värdena är omräknade från 14 bildrutor per sekund. Förslagen är inte prövade.

| Storhet | Startvärde | Jämför med |
|---|---|---|
| Fighterns acceleration | 200 e/s² | Gravity Power cirka 112, XPilot cirka 353, gamla Fysix 120 |
| Fighterns rotation | 300°/s, full fart efter 0,1 s | Gravity Power 281, XPilot cirka 188, gamla Fysix 540 |
| Mjukt fartak | 450 e/s utöver den lokala flykthastigheten; återgång med tidskonstant 3 s | Gravity Power 87–137 hårt tak; XPilot och gamla Fysix inget |
| Hårt fartak | 1 500 e/s | Säkerhetsgräns; förslag |
| Jämn gravitation i grottbanor | 35 e/s² | Gravity Power 29–39, XPilot cirka 27 |
| Landbar planet | Radie 300 e, ytgravitation 80 e/s², avtagande 2, räckvidd 1 500 e | 0,4 av Fighterns acceleration; flykthastighet cirka 220 e/s |
| Slungkropp | Radie 500 e, ytgravitation 250 e/s², avtagande 2, räckvidd 4 000 e | 1,25 av Fighterns acceleration; flykthastighet 500 e/s; cirka 85° sväng vid 250 e/s |
| Slungmåne | Radie 150 e, ytgravitation 200 e/s², banfart 120 e/s | Flykthastighet cirka 245 e/s; största teoretiska fartvinst 240 e/s |
| Slungbonus | 0 % på landbar kropp, 15 % på slungkropp | Förslag |
| Kanon | 450 e/s plus skeppets fart, 8 skott/s, livstid 2 s, högst 12 levande, skottmassa 0,5, skada 8 | Gravity Power 100 plus skeppets fart; XPilot cirka 294 plus skeppets; gamla Fysix 450 utan skeppets fart |
| Sköld och skrov (Fighter) | 100 och 100; skölden laddar 15 per sekund efter 2 s | Gamla Fysix 50 och 100, 5 per sekund efter 2 s |
| Väggkontakt | Ingen skada under 60 e/s mot väggen; därefter 0,5 per e/s över (0,2 i den första tabellen; spelet har haft 0,5 sedan skadan byggdes); studs 0,5. Startvärdet var 80 e/s; release 1.0 sänkte det till landningsgränsen, så att landning och väggskada möts (FX_R02.11, `docs/adr/0132`) | Gamla Fysix 20 per bildruta; Gravity Power 4 av 28 per bildruta |
| Motorstråle | Räckvidd 60 e, halv öppningsvinkel 15°, full motorkraft vid munstycket och avtagande till noll | Förslag |
| Tryckvåg | Frontfart 800 e/s; radie 300 (liten), 1 000 (medel), 4 000 (stor), hela banan (världsvåg) | Gamla Fysix 80–120 e/s och radie 50–300 |
| Kamera | Zoomar ut inom 3 ytradier från en kropp; ut på 0,4 s, in på 1,5 s; riktningsring under 12 bildpunkter | Förslag |
| Återuppståndelse | 2 s väntan, 2 s osårbarhet | Gamla Fysix 3 s, ingen osårbarhet |
| Duellbana | 3 000–6 000 e bred | Gamla Fysix 5 400; Gravity Power 336 × 1 008 |

Med de här värdena knuffar en kanonträff en Fighter med drygt 2 e/s, och åtta träffar i sekunden motsvarar knappt en tiondel av dess motorkraft. Det är en egen uträkning och ett första riktmärke för "synbar knuff" (FX_R05.03).

## 22. Beslut och öppna frågor

**Beslut 2026-11-28.** Förvalen i version 0.1 är godkända av beställaren. De som är dyra att ändra sent är märkta.

| Beslut | Dyrt att ändra efter |
|---|---|
| Java 21 med libGDX; nytt projekt med gamla Fysix som referens | W1 |
| Egen fysik i stället för Box2D; 120 steg per sekund | W1 |
| Planeter och månar går i fasta banor; allt annat är fritt | W2 |
| Enskilda partiklar ändrar inte spelets utgång; knuffen bärs av motorstråle och splitter | W4 |
| Linjegrafik med glöd | W4 |
| Bränsle finns som resurs och kan stängas av per bana | W5 |
| Förlåtande väggar som förval; dödliga i Klassisk | – |
| Slungbonus som tillval per kropp | – |
| Avtagande 2 som startvärde, ställbart; avgörs i W1 | – |
| Ljud och musik skapas med kod | – |
| Nätverket är sista vågen, efter komplett lokalt spel | – |

**Öppna frågor.**

1. **Namn.** Arbetsnamnet är "nya Fysix" och repot heter `fysix2`. Spelet behöver ett namn.
2. **Licens.** Gamla Fysix har en `COPYING.txt`. Vilken licens det nya projektet ska ha är inte bestämt.
3. **Prestandamålen** i kapitel 19 är uppskattningar tills de har mätts.
4. **Om gravitation runt kroppar är roligt** avgörs i W1 och kan inte bevisas i förväg.

## 23. Spårbarhet

Varje önskemål och var det hanteras.

| Önskemål | Krav |
|---|---|
| Komplett kravbeskrivning: spelidé, funktioner, hur det spelas, effekter, spelmotor | Kapitel 1–19 |
| Hur det ska byggas och i vilket språk | Kapitel 18 och 20; FX_R18.01–18.04 |
| Editor för banor | Kapitel 11; FX_R11.01–11.10, 11.12–11.17 |
| Editor för uppdrag | Kapitel 10; FX_R10.01–10.06, 10.14; FX_R11.11, 11.19 |
| Idéer till uppdrag, erövra flaggan, samla saker | Kapitel 9; FX_R09.07, 09.08 |
| Zooma ut nära extremt stora föremål | FX_R08.02, 08.03, 08.07 |
| Zooma ut inför ett stort fiendeskepp | FX_R08.04, FX_R03.12 |
| Eget skepp blir mindre, man får perspektiv | FX_R08.10, 08.14, FX_R16.02, 16.03 |
| Ta fart genom att passera en planet | FX_R04.12–04.15, 04.21; FX_R13.05; FX_R14.15 |
| Lättare, tyngre, större, mindre | FX_R03.01–03.06, 03.10; FX_R04.20; FX_R05.12 |
| Gravitation som ger spelglädje, modell som passar spelet | FX_R01.02, 01.06; FX_R04.05–04.11; kapitel 21 |
| Skott, partiklar och allt påverkar skepp och saker | Kapitel 5; FX_R05.02–05.13 |
| Stor explosion ger en våg genom hela den ritade kartan | FX_R14.01–14.05; FX_R18.06 |
| Saker påverkas av tryckvågen | FX_R05.08, 05.10; FX_R14.02, 14.06 |
| Stjärnor påverkas av gravitation, fart och rörelse | FX_R14.08, 14.10, 14.11 |
| Motorpartiklar påverkas av gravitation, fart och rörelse | FX_R05.05–05.07; FX_R14.07 |
| Java med libGDX, nytt projekt | FX_R18.01–18.03 |
| Uppdrag byggs med mål och händelser i formulär | FX_R10.04, 10.14; FX_R11.11 |
| Spellägen: uppdrag, duell, lopp, nätverk | Kapitel 9 och 17 |
| Varje ökning av funktion testas automatiskt | FX_R18.08, 18.21 |
| Varje commit är testad och klar | FX_R18.22 |
| Tydliga gränssnitt och avgränsade moduler | FX_R18.03, 18.19, 18.20, 18.25 |
| Kod och dokumentation följs åt | FX_R18.12, 18.21, 18.25 |
| Ljud och musik skapas med kod | FX_R15.11 |
