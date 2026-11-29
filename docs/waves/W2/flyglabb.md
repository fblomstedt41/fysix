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
