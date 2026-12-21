# Flyglabb-domarens rapport, W2

Datum: 2026-11-29. Granskad commit: `1974bc3`, mot taggen `wave-1`. Dator: Apple M1, macOS.
Skriven av granskningsagenten `flyglabb-domare`. Jag har inte ändrat kod, tester, krav eller datafiler.

**Utfall: 0 Hinder, 2 Brister, 13 Noteringar.**

**Grinden kan för min del passeras.** Det som höll i W1 håller fortfarande, och de nya reglerna gör det de säger i alla mätningar utom två: landningen bryr sig inte om farten längs ytan, och ett landat skepp står utanför krockreglerna. Ingen av dem stoppar en provflygning i den medföljande banan. Om de ska rättas i vågen avgör inte jag.

Det beställaren bör veta före sitt besked om fartaket: med gasen i botten förbi "jätten" lämnar skeppet fältet i upp till 760 e/s, och i banan kan en pilot som vet det hålla 500–750 e/s nästan hela tiden. Det följer av svar B som det är byggt, men det syns inte i labbets rapport.

Jag kan inte se fönstret, känna styrningen eller avgöra om en slunga känns som en vinst.

## Så gjordes granskningen

| Vad | Hur |
|---|---|
| `./gradlew labb` | Kört två gånger; rapporten läst |
| Ändringarna | `git diff wave-1..HEAD -- sim lab assets format` läst; `World`, `Mover`, `Bodies` lästa i sin helhet där de ändrats; `docs/adr/0016`, `0018`, `0019` lästa |
| Egna körningar | Åtta nya program (W2A–W2H) mot de byggda klasserna, och W1-proven (Exp1–Exp10) körda igen. Allt ligger utanför repot |

Ord som förut: **kört**, **läst**, **räknat**, **antaget**.

## 1. Labbet och upprepbarheten

- **Samma summa två gånger:** `0x9b84d3c3a3a98d39`. `matvarden.csv` skiljer sig bara på stegtiderna.
- **Utfall:** 30 av 30 krav, 4 av 4 riktvärden.
- **Scenen "fartak" stämmer med det jag mäter**, så långt den går:

| Punkt | Labbet | Mina körningar |
|---|---|---|
| Gasen i botten i fri rymd | 450 e/s | 450,000000000 e/s i sju sätt att gasa (rakt, sicksack, vinkelrätt mot farten, 45°, pulser, slumpat), 120 s vardera |
| Fart över taket i fri rymd efter en tidskonstant | 110,4 av 300 e/s kvar | 577,7 → 497,0 efter 3 s → 454,6 efter 10 s; 759,7 → 563,9 → 461,0 |
| Passage förbi månen med och utan tak | samma fart ut | passage förbi "jätten" i 250, 450, 578 och 760 e/s: fart ut minus fart in 0,00 e/s |

- **Det scenen inte mäter** är det som betyder mest för farten i banan: gas inne i ett fält. Se avsnitt 2 och N1.
- **Tre småfel i labbet**, se N12.

## 2. Fartaket

### Det som håller

| Fråga | Kört resultat |
|---|---|
| Kan motorn ta skeppet över gränsen i fri rymd? | Nej. Högsta fart 450,000000000 e/s i alla sju prov |
| Gör gränsen språng vid räckviddens kant? | Nej. Från ytan till förbi kanten är största skillnaden mellan två punkter 0,01 e isär 0,006 e/s. Gränsen är 884,8 vid ytan, 609,1 på 1 500 e, 450,3 på 2 390 e, 450,000 vid 2 400 e |
| Överlappande fält ("jätten" och månen)? | Flykthastigheterna läggs ihop som energier: 274 e/s på månens sida mot "jätten", 244 på den bortre. Största språng 0,008 e/s, också där månens fält sticker ut förbi jättens |
| Bromsas någon passage? | Nej. Fart ut är lika med fart in på två decimaler, också för den som kommer in över taket |
| Gasa precis i fältets kant? | Ger inget: gränsen där är 450 |

### Det som följer av regeln, och som beställaren bör se

**Gasen i botten genom ett fält ger mycket mer än taket.** Kört, "jätten" ensam med räckvidd 2 400, motorn längs färdriktningen hela vägen genom fältet:

| Fart in | Närmast | Högsta fart | Fart ut ur fältet | 3 s senare | 10 s senare |
|---|---|---|---|---|---|
| 250 | 506 e (snuddar ytan) | 883,5 | 757,5 | 563,1 | 461,0 |
| 250 | 695 e | 799,1 | 718,8 | 548,9 | 459,6 |
| 250 | 917 e | 729,7 | 674,0 | 532,4 | 458,0 |
| 250 | 1 322 e | 641,2 | 612,1 | 509,6 | 455,8 |
| 250 | 1 978 e (fältets utkant) | 522,1 | 517,1 | 474,7 | 452,4 |
| 450 | 698 e | 798,0 | 718,1 | 548,6 | 459,6 |
| 450, räckvidd 4 000 | 783 e | 803,4 | 721,5 | 549,9 | 459,7 |

Farten ut beror nästan inte på farten in. Det stämmer med regeln: motorn får nå 450 plus flykthastigheten f på platsen, och det som blir kvar utanför är √(450² + 900·f), alltså cirka 770 e/s vid jättens yta (räknat).

**Inne i ett fält tas ingenting, så farten går att behålla.** Kört, fem minuter i cirkel runt "jätten" med motorn riktad inåt:

| Avstånd | Fart, minut 2–5 | Motorns gräns där |
|---|---|---|
| 1 250–1 360 e | 555 i snitt, högst 581 | cirka 640 |
| 1 430–1 550 e | 583 i snitt, högst 606 | 609 |
| 1 320–2 130 e, skepp som kom in med 600 | 521–661 | 609 vid 1 500 e |
| "hemma"-stort fält (räckvidd 1 500), 1 160–1 260 e | 520–562 | 514 vid 1 300 e |

Räknat tillåter motorn och dragningen tillsammans upp till cirka 690 e/s i en cirkel vid fältets kant; mitt enkla styrprogram höll inte den banan.

**I den medföljande banan** täcker fälten ungefär 32 % av ytan (räknat), och gapet mellan hemmas och jättens fält är 900 e, drygt en sekund i 700 e/s. Fyra slumpflygningar om tio minuter (kört): högsta fart 791–883 e/s, över 450 e/s 9–14 % av tiden, varav bara 1–2 procentenheter i fri rymd.

### Vad det säger om kravet

FX_R04.15 säger "ett motstånd för farten tillbaka mot gränsen" (takfart plus lokal flykthastighet). Det byggda har två regler som kravet inte nämner och saknar den kravet nämner:

1. Motorn höjer inte farten över gränsen. *Inte i kravet.*
2. Fart över 450 faller tillbaka bara där ingen kropp drar. *Kravet säger: överallt, mot gränsen på platsen.*
3. Inne i ett fält tas ingenting. *Kravet säger motsatsen, men förbjuder samtidigt att en passage bromsas.*

Byggarens läsning är rimlig och redovisad i 0016. Frågorna till beställaren bör ställas med talen ovan:

- Är det avsett att en pilot kan ligga kvar i ett fält i 520–660 e/s hur länge som helst?
- Är 760 e/s ut ur fältet, som tar tio sekunder att falla tillbaka, "en stund"?
- Följdfrågan (gas i fri rymd) har fått svaret nej, men svaret betyder lite så länge gas i ett fält ger 520–760.

## 3. Landningen

### Det som håller

| Prov | Kört resultat |
|---|---|
| Gränsen 60 e/s mot ytan | Fritt fall mot "hemma": 59,4 e/s landar, 65,1 studsar och landar sedan i 19,8 |
| Gränsen 20° | 19,9° landar, 20,1° studsar |
| Månen i bana, åtta lägen runt om (också fram- och baksidan) | Landar på alla. Tio minuter: landat hela tiden, flyttat mot månen högst 10⁻¹² e, inga händelser, avstånd till månens mitt 156,000000 e |
| Gas i ett steg och släpp, hundra gånger | "hemma": hundra landningar, högsta höjd 0,012 e, slutläge exakt startpunkten. Månen: flyttat 0,02° längs ytan |
| Landat skepp vrids 90° och gasar 0,25 s | Glider i 46 e/s, stannar efter 79 e, ligger stilla utan att vara landat. Vrids nosen upp igen landar det |
| "jätten" | Faller, studsar (435 → 130 → 40 e/s) och landar. Rakt ut lyfter det inte (10⁻¹³ e). Med gasen 60° från rakt ut är det ute ur fältet efter 7,0 s. Inget läge där skeppet inte kommer loss |
| Väggens hörn | Landar på hörnet när nosen pekar rakt ut från hörnet, och sitter i (3204,24; 3204,24). Med nosen 45° därifrån studsar det |
| Landning "i luften" | Inte funnen: landning kräver en kontakt i samma steg (läst och kört) |
| Explosion under ett landat skepp | 10 e under: lossnar i 296 e/s. 100 e ovanför: trycks ned, studsar och landar igen, aldrig in i planeten. Knuff 1 000 000: 1 500 e/s, ingen inträngning |

### Brister

**B1. Landningen ser bara farten mot ytan, inte farten längs den.**
*Var:* `Mover.java` rad 264 (`touchSpeed` är farten tvärs ytan) och `World.landIfTouchingDownSoftly`, `World.java` rad 441–474.
*Vad:* Kört, nosen rakt ut från ytan, motorn av:

| Fall | Fart före | Steget efter | Händelsen säger |
|---|---|---|---|
| 150 e/s längs ett golv, 10 e/s mot det | 150,3 | 0,0, landat | landat i 10,0 e/s |
| 400 e/s längs golvet | 400,1 | 0,0, landat | 10,0 e/s |
| 532 e/s längs golvet | 532,0 | 0,0, landat | 5,3 e/s |
| Glid längs "hemma" i 143 e/s | 143,1 | 0,0, landat | 1,7 e/s |
| Landat skepp, explosion 100 e åt sidan (knuff 270 e/s längs ytan) | – | 0,0, landat igen i samma steg | 0,6 e/s |

*Varför:* Skeppet stannar på noll sträcka från vilken fart som helst, och ett landat skepp går inte att knuffa i sidled. I W1 gled samma skepp med friktion (från 120 e/s i 10,5 s och 723 e, mätt då). När skadan kommer i W3 blir det en gratis broms: snudda en yta med nosen ut. FX_R02.11 säger "farten mot ytan", så bokstaven är uppfylld; fysiken är det inte.
*Förslag:* kräv också låg fart längs ytan, med ett eget värde (se avsnitt 9). Ett skepp som är för snabbt glider då med friktionen som i W1 och landar när det saktat in, eftersom anliggningen prövas varje steg (läst).

**B2. Ett landat skepp står utanför krockreglerna.**
*Var:* `World.advance`, `World.java` rad 191–199: ett landat skepp utan gas flyttas av `rideAlong` (rad 421–434) och hoppar över förflyttningen helt.
*Vad:* Kört:

| Fall | Utfall |
|---|---|
| Skepp landat på en mur; en måne sveper förbi med 3 e spalt | Månen går rakt över skeppet: 9,00 e djupt i 101 steg. Skeppet står kvar som landat. Ingen händelse alls |
| Samma med 20 e spalt | Ingen beröring |
| Skepp landat på en månes utsida; månens väg går 3 e från en mur | Skeppet bärs in i muren: 6,25 e överlapp i 316 steg, mittpunkten inne i muren. Ingen händelse. Landat efteråt |
| Samma med 14 e spalt | Ingen beröring |

*Varför:* Det är N17 från W1 i ny form, för just det föremål spelaren sitter i, och varken klämregeln eller `Crushed` når det. FX_R04.18 (inget genom en vägg) och FX_R04.28 gäller också ett landat skepp. I den medföljande banan kan det inte hända: månens väg går som närmast 718 e från en vägg.
*Minsta rättning:* låt ett landat skepp släppa taget när en vägg eller en annan kropp når det, så tar de vanliga reglerna över.

### Noteringar

**N3. Skeppet kan landa på undersidan av en vägg.** Kört: i en planets fält, knuffat mot en vägg med nosen från väggen, landar skeppet och hänger kvar i en minut medan dragningen (29,5 och 46,4 e/s² i två prov) pekar rakt bort från väggen. Banan har ingen vägg inne i något fält.

**N4. Varje landning rapporteras två gånger**, som krock och som landning med samma fart. Hundra korta gastryck på "hemma" gav hundra av varje.

## 4. Banprognosen

| Prov | Kört resultat |
|---|---|
| Sex sekunder nära månen i rörelse, tre startlägen, tre tidpunkter | Avvikelse 0,00 e i varje punkt tills något annat händer |
| Genom en fältkant | 0,00 e |
| 700 e/s i fri rymd med taket i kraft | 0,00 e; farten efter 6 s är 483,7, och utan tak i prognosen hade felet varit 854 e |
| Bana som slutar på en kropp | Prognosen slutar där och namnger kroppen. Sista punkten ligger 0,8–12 e från skeppets verkliga läge, eftersom skeppet då har studsat |
| Landat skepp i startpunkten | En punkt, slutar på "hemma" |
| Lyft och fall tillbaka | Slutar på "hemma" efter 2,3 s; verklig krock efter 2,25 s |
| Räknetid | 0,1–0,2 ms per anrop för 6 s |

**N5. Prognosen visar inte slungbonusen och inte väggar.** Båda står i 0016 och 0019. Kört: efter en bonus på 19–48 e/s ligger prognosen 15–74 e fel inom sitt eget fönster på sex sekunder; mot blocket "port-nere" fortsätter linjen rakt igenom väggen (619 e fel vid sista punkten). Bonusen blir alltså en överraskning varje gång, vilket kan vara meningen; väggen är värre för den som styr efter linjen.

## 5. Klämningen

N17 från W1 är åtgärdad.

| Prov | Kört resultat |
|---|---|
| Fri väg längs väggen: radie 6, måne 120 e/s, spalt 11 / 9 / 6 / 3 / 1 e | Inget föremål inne i månen i något steg (förut upp till 11,00 e). Inga `Crushed` |
| Samma med snabb måne (400 och 800 e/s), radie 2, mur 1 och 50 e, utsida och insida | Samma: 0 inne i månen, 0 i väggen |
| Ingen plats: en tvärvägg stänger vägen. Fem uppställningar × 21 föremål | Alla 21 inne i månen (upp till 10,73 e). Exakt en `Crushed` per föremål. Inget djupt utan händelse, ingen händelse utan djup. Inget i någon vägg |
| Skepp som ligger mot muren utan att vara landat | Skjuts 4 383 e längs muren. Med tvärvägg: en `Crushed` |
| Rutnätet från W1: 480 uppställningar × 41 föremål | 0 i eller genom muren; 0 steg inne i månen utan väggkontakt |
| Slumpprov, 6 frön × 300 föremål | Inget i vägg, inget i kropp |

**N6. Ett föremål som skjuts framför en måne utan dragning rapporterar tusentals krockar.** Kört: 1 000–15 000 krockhändelser per passage för 21 föremål. Med månens dragning 200 e/s²: 84. Det spelar roll när krockar börjar ge skada i W3.

## 6. Slungbonusen

**Storleken**, kört, "jätten" med 15 % och räckvidd 2 400, motorn av:

| Fart in | Närmast | Svept | Sväng | Bonus | Fart ut (utan bonus) | 3 s senare | 10 s senare |
|---|---|---|---|---|---|---|---|
| 250 | 520 e | 180° | 114° | 44,4 | 301,3 (250) | 301,3 | 301,3 |
| 250 | 1 000 e | 138° | 85° | 34,1 | 289,7 | 289,7 | 289,7 |
| 250 | 1 400 e | 58° | 64° | 14,4 | 266,9 | 266,9 | 266,9 |
| 350 | 520 e | 180° | 73° | 57,7 | 412,5 (350) | 412,5 | 412,5 |
| 450 | 520 e | 174° | 50° | 69,3 | 522,9 (450) | 476,8 | 452,6 |
| 450 | 1 000 e | 111° | 29° | 44,1 | 496,5 | 467,1 | 451,7 |

- **Under taket behålls bonusen:** +51 e/s vid 250 och +62 vid 350, alltså 18–21 %. Det är lika mycket som den verkliga slungan förbi månen (+64 vid 250) och mycket lättare att få: varje passage innanför 1 500 e ger något.
- **Vid taket äts den upp:** från 523 är 27 e/s kvar efter 3 s och 3 efter 10 s.
- **Mot gasen är den liten:** en passage med gasen i botten ger +424 e/s från samma infart (avsnitt 2). Så länge bränslet är gratis är det gasen nära planeten som ger fart, inte slungan.

**N7. Villkoret "minst halva flykthastigheten" mäts vid närzonens kant, mot kroppen.** *Var:* `World.java` rad 394 och 400. Dit har skeppet redan fallit en bit. Kört: lägsta fart vid fältets kant som ger bonus är 151 e/s (farten in i närzonen är då 219,8; halva flykthastigheten från ytan är 219,1). Mätt i fri rymd hade gränsen varit 219. Kravet säger inte var farten ska mätas.

**N8. Bonusen går att hämta om och om igen.** Kört: i cirkel runt "jätten" kring 1 500 e, där banan korsar närzonens kant, gav fem minuter 21 bonusar på sammanlagt 1 189 e/s. Farten blev ändå bara 560–643 e/s mot 563–605 utan bonus, eftersom skeppet inte kan hålla cirkeln fortare. Jag fann alltså ingen väg till skenande fart, men "högst en gång per passage" hindrar inte många korta passager. Inne i zonen hela tiden: ingen bonus förrän utträdet. Landning på "jätten" och start igen: ingen bonus. Landat på månen medan den bär skeppet in i och ut ur jättens närzon: ingen bonus (tio minuter, kört).

**N9. Svept vinkel är inte sväng.** Passagen på 520 e sveper 180° runt kroppen men svänger 114°. Också en passage som knappt böjs ger bonus efter hur långt runt den går. Det är vad kravet säger; jag nämner det för att "slunga" kan läsas som sväng.

## 7. Sandlådan

| Prov | Kört resultat |
|---|---|
| Tio explosioner bland 300 föremål vid väggar 0,05–0,1 e tjocka, en planet och en måne; knuff 300, 5 000 och 1 000 000 | Inget genom en tunn vägg, inget i en vägg eller kropp, inget utanför banan, inget NaN. Högsta fart 1 500 |
| 400 föremål i banan | Stegtid 0,049 ms i snitt, sämsta hundradelen 0,13 ms, längsta 1,3 ms. Nummer 401 avvisas och världen står kvar på samma steg |
| Föremål utsatta i månens väg, och ett precis intill den | Skjuts undan; djupast i en kropp 10⁻¹¹ e; inga `Crushed`. Ett föremål inne i månen avvisas |

**N10. Explosionens mitt är en singularitet.** *Var:* `World.explode`, rad 343 och 355 (`distance > 0`). Kört: ett föremål exakt i mitten får ingen knuff alls; ett en miljarddels enhet därifrån får hela knuffen, åt det håll avrundningen råkar peka. Ett landat skepp med explosionen exakt i sin mitt står kvar.

**N11. En orimligt stor knuff nollar farten.** Kört: två explosioner med knuff 10³⁰⁰ lämnar skeppet stilla i startpunkten. Farten blir oändlig i kvadrat, och `capSpeed` (rad 546–552) multiplicerar då med noll. Kommandot tar emot varje ändligt tal. Panelens 5-procentssteg når inte dit.

## 8. Det som höll i W1 håller

| Kontroll | Kört nu | W1 |
|---|---|---|
| Passager under taket (250 förbi slungkroppen, tre förbi "jätten", två förbi "hemma") | 102,65° / 116,50° / 74,89° / 51,51° / 76,26° / 34,65° | samma tal |
| Bana i två timmar | 599,544–600,457 e | samma |
| Vila i 590 s på planet, slungkropp och måne i bana | 0 händelser; höjd −10⁻¹² e | samma |
| Glid på planet från 60 / 120 e/s | 126,7 / 723,0 e, inga tappade steg | samma |
| Studs från 100 e | 107,8 → 32,3 → 9,5 → 2,9 e/s | samma |
| Svag gas från vila | 0,38 står, 0,39 lyfter | samma |
| Energi, 200 föremål utan motor i 300 s | största ökning 193 (e/s)² | samma |
| Stående skepp i en timme | 0 e, 0 händelser | samma |
| Bana runt "hemma" | 323–457 e i fyra minuter | samma |
| Friktion: full gas 45° mot vägg i 10 s | 449,9 e/s (taket) | 1 272,8 utan tak |

## 9. Förslag på värden

Jag har inte ändrat något. Inget i den medföljande banan behöver ändras för provflygningen.

| Var | Värde | Nu | Förslag | Skäl |
|---|---|---|---|---|
| `tuning.json`, nytt | fart längs ytan vid landning | finns inte | 15–20 e/s | B1. Fortare än så: glid med friktion, landa när farten sjunkit |
| `tuning.json` | `landing.maxSpeed`, `landing.maxTilt` | 60, 20 | behåll | Gränserna fungerar som de står |
| `tuning.json` | `speed.softCap`, `speed.softCapTime` | 450, 3 | behåll tills beställaren svarat | Vill han ha kortare "en stund": 1,5 s halverar tiden över taket |
| `tuning.json`, nytt | andel av flykthastigheten som motorn får lägga till | 1 (i koden) | bara om beställaren tycker 760 är för mycket | Med 0,5 blir farten ut ur jättens fält cirka 510 i stället för 760 (räknat) |
| `flyglabb.json` | "jätten" `slingBonus` | 0,15 | behåll | Ger +51 vid 250; storleken är kapitel 21:s |

## 10. Noteringar som inte står ovan

**N1. Labbets scen "fartak" saknar gas inne i ett fält** (avsnitt 2). En rad med farten ut ur slungkroppens fält efter en passage med gasen i botten, och farten tre och tio sekunder senare, skulle visa det beställaren ska ta ställning till.

**N2. Kravets lydelse och det byggda går isär på tre punkter** (avsnitt 2). FX_R04.15 står riktigt som påbörjat.

**N12. Tre småfel i labbet.**
- Passagen "infart 500 e/s (kap. 21:s energi)" har inte längre kapitel 21:s energi: sonden startar utanför fältet, över taket, och tappar fart innan den går in (531,2 vid kanten mot 533,7; sväng 38,33° mot 37,97° i W1).
- "Skeppet orört i en minut: krockar 1" räknar landningen i första steget som en krock (`ShippedLevelScene.java` rad 61 räknar alla händelser).
- Tillståndssumman står kvar i kolumnen "Jämförs med".

**N13. Kvar från W1:** tumregeln för slungkroppar i fri rymd (W1 N1); fria föremål krockar inte med varandra eller med skeppet (W3); två kroppar som möts och banans kant saknar regel; tal i koden, nu också närzonens tre radier (`World.java` rad 365) och krossdjupet 0,5 e (`Mover.java` rad 36).

## 11. Inte kontrollerat

- Fönstret, den automatiska zoomen, flyghjälpen och hur något känns.
- Banformatets versionsbyte utöver att den medföljande banan i version 2 läses och spelas.
- Studs mot månen inne i jättens närzon som sätt att mjölka bonusen: läst (beröring av månen förstör inte jättens passage, och vinkeln räknas med tecken), inte kört.
- Cirkeln i 690 e/s vid fältets kant är räknad; körd har jag 520–660.
- Slungbonus på en kropp i rörelse. Läst: vinsten läggs på farten i världen, inte mot kroppen. Banan har bonus bara på den stillastående "jätten".

## Kontroll 2026-11-29, commit b2d8862

Granskad commit: `b2d8862`, mot min rapport ovan (commit `1974bc3`). Dator: Apple M1, macOS. Skriven av `flyglabb-domare`. Jag har inte ändrat kod, tester, krav eller datafiler, och inget ovanför detta avsnitt.

**Utfall: 0 Hinder, 1 Brist (B3, ny), 4 nya Noteringar (N14–N17). B1 är åtgärdad. B2 är delvis åtgärdad: det grova felet är borta, en rest finns kvar och står som B3.**

**Grinden kan för min del passeras.** Inget av det som höll vid `1974bc3` har gått sönder, och ingen av resterna kan hända i den medföljande banan (månens väg går som närmast 718 e från en vägg och 950 e från jättens yta). B3 är enligt min klassning något som ska rättas i vågen; om den får vänta till W3:s första commit, när `World` ändå delas, avgör inte jag.

Det beställaren bör veta före provflygningen: en landning på månen i rörelse tar nu längre tid och kräver att piloten håller nosen rätt medan skeppet glider (N16). Hur det känns kan jag inte avgöra.

### Så gjordes kontrollen

| Vad | Hur |
|---|---|
| `./gradlew labb` | Kört två gånger; rapport och `matvarden.csv` jämförda |
| Ändringarna | `git diff 1974bc3..b2d8862 -- sim lab assets` och `docs/adr/0020` lästa; `World.landingPlaceIsTaken`, `rideVelocity`, `landIfTouchingDownSoftly` och `Mover.bounce` lästa i sin helhet; byggarens nya prov i `LandingTest` lästa |
| Egna körningar | Sju nya program (K1, K2, K2b–K2d, K3, K4) och en hjälpklass utanför repot, körda mot klasserna i `b2d8862` och mot `sim` och `format` i `1974bc3`, som jag byggt för sig utanför repot ur `git archive`. Varje tal "före" nedan är från den körningen, inte avskrivet. W1-programmet Exp8 (fall, gas, glid) kört igen |

Ord som förut: **kört**, **läst**, **räknat**, **antaget**. Allt i tabellerna är kört om inget annat står.

### Labbet och upprepbarheten

| Punkt | Mätt | Väntat | Avvikelse |
|---|---|---|---|
| Tillståndssumma, två körningar | `0xa7557bfa3670c6d4` båda gångerna | samma | ingen. `matvarden.csv` skiljer sig bara på stegtiderna |
| Utfall | 29 av 29 krav, 5 av 5 riktvärden | – | Förut 30 och 4: fartaket i fri rymd är nu riktvärde, som 0020 säger |
| Passagen "500 e/s": fart vid kanten, sväng | 533,4 e/s, 38,00° | W1: 533,7 e/s, 37,97° | 0,3 e/s, 0,03°. N12 punkt 1 åtgärdad |
| "Skeppet orört i en minut: krockar" | 0 | 0 (landningen är ingen krock) | ingen. N12 punkt 2 åtgärdad |
| Tillståndssumman i rapporten | står i kolumnen "Jämförs med"; värdet är 120 (antalet kontrollpunkter), också i CSV | summan som värde | N12 punkt 3 kvar |
| Stegtid med 200 kroppar | 0,53 / 0,61 ms i snitt; längsta 1,7 / 20,1 ms | – | Andra körningen gick medan mina egna prov körde; talet säger inget om simuleringen |

### B1. Farten längs ytan: åtgärdad

`Mover.bounce` sparar glidfarten mot ytan efter friktionen (`Mover.java` rad 281), och `World.landIfTouchingDownSoftly` landar inte över `landing.maxSlide` (rad 485). Läst och kört:

| Fall (nosen rakt ut från ytan, motorn av) | `1974bc3` | `b2d8862` |
|---|---|---|
| Golv i fri rymd, 400 e/s längs, 10 e/s mot | landat i 10,0 e/s, fart 0,0 | krock 10,0; glider vidare i 398,5 e/s, 5,0 e/s ut från golvet; ingen landning på 5 s |
| Samma, 532 e/s längs (5,3 mot) | landat, 0,0 | krock 5,3; 531,0 e/s vidare |
| 400 e/s längs, 3,3 mot | landat, 0,0 | 399,5 e/s vidare |
| 25 e/s längs, 10 mot (glid 23,5 efter friktionen) | landat | studsar; 23,5 e/s vidare |
| 15 e/s längs, 10 mot | landat | landat |
| Gränsen: längs 21,49 / 21,51 e/s, mot 10 (glid efter friktionen 19,99 / 20,01, räknat) | båda landar | 21,49 landar, 21,51 studsar |
| Gränsen vid svag stöt: längs 20,05 / 20,15, mot 0,6 (glid 19,96 / 20,06) | – | 20,05 landar, 20,15 glider vidare |
| "hemma", glid i 143 e/s | landat efter 0,04 s och 5 e | glider 15,3 s och 1 530 e (fyra femtedelar av varvet runt planeten) och landar när farten sjunkit till 20,1 e/s |
| "hemma", 94 / 56 / 34 e/s | landat efter 22 / 9 / 5 e | landat efter 346 / 91 / 10 e, alla i 20,1 e/s |
| Landat på "hemma", explosion 100 e åt sidan (knuff 300) | landat igen i samma steg, fart 0,0 | lossnar i 269,9 e/s längs ytan, alltså över banfarten vid ytan (153 e/s, räknat), lyfter 2 239 e |
| Samma 50 / 200 / 400 e åt sidan | landat igen, 0,0 | lossnar i 284,9 / 239,9 / 179,9 e/s |
| Samma med knuff 100 (89,9 e/s) | landat igen, 0,0 | glider; med nosen hållen rakt ut landar det efter 5,4 s och 308 e. Utan styrning landar det inte, eftersom nosen inte längre pekar ut från ytan där skeppet stannar |

Den gratis bromsen är borta, och ett landat skepp går att knuffa i sidled. Ett skepp kan fortfarande tvärstanna från högst 20 e/s längs ytan efter friktionen; före friktionen blir det upp till 29 e/s mot en vägg och 36 e/s mot en kropp vid 60 e/s mot ytan (räknat ur `wall.friction`, `body.friction` och studstalen). Det är vad 0020 beslutat.

### B2. Ett landat skepp och det som når det: delvis åtgärdad

**Skepp landat på en mur, en måne sveper förbi** (det som var B2:s första fall):

| Fall | `1974bc3` | `b2d8862` |
|---|---|---|
| Månen 120 e/s, spalt 1 / 3 / 6 / 9 / 11 e (skeppet behöver 12) | 11,00 / 9,00 / 6,00 / 3,00 / 1,00 e in i månen i 111 / 101 / 83 / 59 / 34 steg; ingen händelse; landat kvar | 0,00 e i alla. Skeppet släpper, skjuts längs muren framför månen och lämnar platsen i 117–127 e/s. 38–131 krockar per passage |
| Spalt 11,9 | 0,10 e i 11 steg | 0,03 e i 12 steg; skeppet släpper och landar igen 13 gånger, flyttas 20,7 e längs muren, landat efteråt |
| Spalt 12,1 och 20 | ingen beröring | ingen beröring; landat kvar |
| Månen 400 och 800 e/s, spalt 3 och 9 | 9,00 och 3,00 e | 0,00 e |
| Månen med dragning 200, spalt 3 och 9 | 9,00 och 3,00 e | 0,00 e |
| Långsam måne, 15 / 30 / 60 e/s, spalt 9–11,5 | 0,50–3,00 e i 48–469 steg | högst 0,06 e, aldrig två steg i följd; men skeppet släpper och landar igen i nästan varje steg: 56–540 gånger och 748–6 971 krockar per passage (N14) |

Det här fallet är åtgärdat.

**Skepp landat på en måne som bär det förbi en mur** (B2:s andra fall). Skeppet får först landa där friktionen låter det, och muren sätts sedan där den platsen passerar, så att månen själv går med den angivna spalten:

| Månens fart, spalt | `1974bc3`: djupast i muren (steg) | `b2d8862`: djupast i muren (steg) | Landat vid stegets slut medan skeppet var i muren | Landat-händelser |
|---|---|---|---|---|
| 120 e/s, spalt 1 / 3 / 6 / 9 / 11 | 11,00 / 9,00 / 6,00 / 3,00 / 1,00 e (420 / 380 / 310 / 219 / 127); mittpunkten inne i muren vid spalt 1–6 | 0,10 / 0,09 / 0,09 / 0,09 / 0,17 e (34 / 32 / 66 / 58 / 63) | ja, i alla dessa steg | 50–81 |
| 60 e/s, spalt 3 / 9 / 11 | – / 3,00 / 1,00 e (– / 435 / 253) | 0,49 / 0,64 / 0,64 e (241 / 235 / 212) | ja | 213–277 |
| 30 e/s, spalt 9 / 10 / 11 / 11,5 | 3,00 / 2,00 / 1,00 / 0,50 e (365 / 358 / 346 / 333) | 0,81 / 1,11 / 1,00 / 0,50 e (461 / 538 / 506 / 358), upp till 4,4 s i följd | ja, i varje steg | 358–538, en per steg |
| 120 e/s, spalt 11,9 / 12,1 / 14 | 0,10 / 0 / 0 | 0,10 / 0 / 0 | – | 40 / 0 / 0 |
| Mur 0,3 e tjock, 30 e/s, spalt 9 | – | 0,81 e; mittpunkten aldrig i muren | ja | 462 |
| Piloten gasar mot muren när skeppet är 0,8 e inne i en mur 0,3 e tjock | – | ut ur muren, inte igenom | – | – |
| Piloten gasar så fort skeppet släpper (120 e/s, spalt 3) | 9,00 e, landat kvar | 0,07 e i ett steg, sedan borta | – | 1 |

Det grova felet är borta: inget skepp har mittpunkten i en vägg, och ingen mur passeras. Men vid långsamma månar och spalter strax under skeppets bredd är djupet detsamma som före rättningen (1,00 mot 1,00 e vid spalt 11, 0,50 mot 0,50 vid 11,5). Se B3.

**Mellan två kroppar:**

| Fall | `1974bc3` | `b2d8862` |
|---|---|---|
| Skepp landat på en måne som går 3 / 9 / 11,9 e från en planets yta | 9,00 / 3,00 / 0,10 e in i planeten (137 / 80 / 15 steg) | 0,04 / 0,13 / 0,10 e (8 / 8 / 16 steg); inget `Crushed` |
| Skepp landat på en planet, en måne går 3 / 9 e över platsen | 9,00 / 3,00 e in i månen (101 / 59 steg), ingen händelse | 0,55 / 0,95 e (11 / 20 steg) och ett `Crushed` vardera; skeppet ligger oskadat på planeten efteråt (N15) |
| Löst föremål, radie 6, på samma plats | – | 0,55 / 0,95 e och ett `Crushed` vardera: skeppet behandlas nu som allt annat |

**Skrevor:** skepp som landar där en vägg står på en planet, och på ett golv 12 e under en planet, så att det rör både väggen och kroppen: landat i alla steg, inget släpp. Toleransen 10⁻⁹ i `landingPlaceIsTaken` (rad 455) gör att en beröring inte räknas som att platsen är tagen.

### Det som höll vid `1974bc3` håller

| Kontroll | `b2d8862` | `1974bc3` |
|---|---|---|
| Start i den medföljande banan | Landat i första steget (0,008 s), en landning i 0,6 e/s, ingen krock. En timme orört: flyttat 0 e, 0 händelser | samma |
| Fritt fall mot "hemma", nosen upp | 59,4 e/s landar; 65,1 studsar och landar i 19,8 | samma |
| Lutning | 19,9° landar, 20,1° studsar | samma |
| 100 korta gastryck på "hemma" | 100 landningar, högsta höjd 0,012 e, slutläge exakt startpunkten | samma |
| 100 korta gastryck på månen, fyra lägen | 100 landningar i varje, landat igen inom 2 s varje gång, flyttat 0,003–0,005° | samma |
| Landat, nosen 90°, gas 0,25 s | 46,3 e/s, glider 79,0 e, ligger stilla olandat; nosen upp igen: landat efter 0,23 s | samma |
| "jätten" | Studs 435 → 130 → 40 e/s, landat efter 39,1 s. Rakt ut lyfter det inte (3·10⁻¹³ e); 60° från rakt ut: ute ur fältet efter 7,0 s | samma |
| Väggens yta och hörn i fri rymd | landar på ytan i 30 e/s, på hörnet med nosen rakt ut från hörnet (3204,24; 3204,24); studsar annars | samma |
| Undersidan av en vägg i ett fält (N3) | landar och hänger kvar en minut, dragningen 29,5 och 46,4 e/s² rakt bort | samma; N3 kvar |
| W1-proven: glid från 60 / 120 e/s (fritt föremål), gas 0,38 / 0,39, studsar | 126,7 / 723,0 e; står / lyfter | samma |
| Landning i luften | Över 1,75 miljoner landade steg i alla dessa prov: största avstånd till närmaste yta 9·10⁻¹³ e | samma |
| Läge som låser skeppet | Inget funnet: motorn släpper alltid; ett skepp som ligger olandat landar när nosen vrids rätt | samma |

**Landning på månen i rörelse.** Skeppet står stilla i världen ovanför månen (120 e/s) och nosen hålls rakt ut från månen. Tid från start till första beröring och till landat:

| Läge | 4 e över ytan: beröring → landat (glid längs ytan) | `1974bc3` | 30 e över: beröring → landat (glid) | `1974bc3` |
|---|---|---|---|---|
| 0° | 2,00 → 2,43 s (5 e) | 2,43 s | 3,80 → 4,64 s (24 e) | 3,65 s |
| 45° | 1,54 → 5,10 s (227 e) | 1,93 s | 3,33 → 6,35 s (257 e) | 3,33 s |
| 90° | 0,28 → 5,68 s (404 e) | 0,28 s | 1,41 → 6,48 s (527 e) | 1,41 s |
| 135° | 0,38 → 1,22 s (31 e) | 0,38 s | 0,74 → 1,72 s (38 e) | 0,74 s |
| 180° | 0,03 → 0,44 s (1 e) | 0,44 s | 0,74 → 0,75 s (0 e) | 0,75 s |
| 225° | 0,43 → 2,43 s (88 e) | 0,44 s | 0,84 → 2,93 s (108 e) | 0,84 s |
| 270° | 0,34 → 2,73 s (178 e) | 0,34 s | 1,64 → 3,54 s (125 e) | 1,28 s |
| 315° | 2,02 → 2,03 s (0 e) | 2,03 s | 3,16 → 3,16 s (0 e) | 3,16 s |

Från första beröring till landat tar det nu upp till 5,4 s och 527 e, drygt halva varvet runt månen. Därefter, i alla sexton: landat hela tiden i tio minuter, flyttat mot månen högst 10⁻¹² e, inga händelser, avstånd till mitten 156,000000 e (FX_R04.27 håller).

### Brist

**B3. Ett skepp som släpper taget landar igen i samma steg och sätts tillbaka i muren.**
*Var:* `World.landIfTouchingDownSoftly`, `World.java` rad 480–516. Efter att `Mover` har flyttat det släppta skeppet ut ur muren landar det på nytt om sista beröringen var mjuk mot månen, och `rideAlong(i)` (rad 516) sätter det på månens yta längs beröringens normal (rad 510), alltså där det satt, inte där `Mover` lämnade det. För en mur sätts det i beröringspunkten (rad 497), före utflyttningen. `landingPlaceIsTaken` (rad 437) prövas först i nästa steg, och då är det samma sak igen.
*Vad:* Kört, se tabellen ovan: vid en måne i 30 e/s och spalt 10–11 e sitter skeppet landat 1,00–1,11 e inne i muren i 506–538 steg i följd (4,2–4,4 s), med en `Landed` i varje steg. Vid 120 e/s, den medföljande månens fart, högst 0,17 e i 63 steg. Skeppet på muren när månen sveper förbi hamnar på samma sätt högst 0,06 e inne i månen, ett steg i taget.
*Varför:* FX_R04.19 säger att inget får vara kvar i en vägg efter ett steg, och 0020 säger att skeppet "flyttas sedan som allt annat". För spalter strax under skeppets bredd gör rättningen ingen skillnad för djupet; den lägger bara till en landning per steg. Det går inte igenom en vägg (prövat ned till 0,3 e, också med gas mot muren), och det kan inte hända i den medföljande banan.
*Minsta rättning:* pröva platsen innan skeppet landar, med samma prov som `landingPlaceIsTaken` på viloplatsen, eller låt inte ett skepp landa i det steg där det släppt taget.

### Noteringar

**N14. Klämning ger händelsestorm.** Kört: ett skepp som skjuts undan av en måne ger 38–6 971 krockar per passage, och skeppet släpper och landar igen upp till 540 gånger. Mätraden skulle visa LANDAT och släppa det i nästan varje steg. Samma slag som N4 och N6. Det spelar roll när krockar ger skada (W3) och när en landning tankar och lagar (FX_R02.12, W5). B3:s rättning tar bort landningarna men inte krockarna.

**N15. `Crushed` mellan två kroppar fast det finns plats.** Kört: skepp eller löst föremål på en planet, en måne går 3 eller 9 e över platsen: 0,55 / 0,95 e inne i en kropp i 11 / 20 steg och ett `Crushed`, och föremålet ligger oskadat på planeten efteråt. FX_R04.28 säger att föremålet ska förstöras bara när det inte finns plats. Det gällde lösa föremål redan vid `1974bc3`; nu gäller det skeppet också, eftersom det flyttas som allt annat. Det har ingen följd i W2 men måste avgöras innan `Crushed` förstör något (W3). Hör ihop med N13 (två kroppar som möts saknar regel).

**N16. Att landa på månen i rörelse är svårare nu.** Kört, se tabellen: från första beröring till landat upp till 5,4 s och 527 e. Utan styrning, med nosen kvar där den pekade vid starten, landar skeppet i 2 av 8 lägen (förut 6 av 8); i de andra ligger det stilla mot månen olandat, med nosen 22–163° från ytans normal, tills piloten vrider nosen rätt. Det följer av B1:s rättning och är rimligt, men hur det känns för den som flyger kan bara provflygningen visa.

**N17. Glid på månen kan ge jättens slungbonus.** Kört: i ett av sexton landningsprov (30 e ovanför, 90°) fick skeppet en bonus på 2,9 e/s från "jätten" medan det gled på månen innan det landade. Regeln är densamma som förut (en beröring av månen förstör inte jättens passage, läst vid `1974bc3`); det nya är att skeppet glider i flera sekunder i stället för att landa direkt. Liten, men en bonus utan slunga.

### Inte kontrollerat

- Fönstret, mätraden (blinkar LANDAT vid N14?) och hur en landning på månen känns.
- Skepp burna förbi en mur av månar långsammare än 30 e/s: med min uppställning landar skeppet för nära startplatsen för att en mur ska få plats. Läst: inget i koden begränsar djupet till det jag mätt, så djupare än 1,11 e kan inte uteslutas.
- Flera skepp, och lösa föremål som når ett landat skepp (de krockar inte med skepp förrän W3).
