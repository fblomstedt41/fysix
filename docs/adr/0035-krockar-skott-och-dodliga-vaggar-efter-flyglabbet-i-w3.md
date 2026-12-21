# 0035 Krockar, skott och dödliga väggar efter flyglabbets granskning av W3

**Status:** gäller. 2026-11-30. Våg W3. Ändrar tre punkter i `0023`: skottens fartak, var krockande skepp hamnar, och landning på dödliga väggar. Inget gränssnitt och inget filformat ändras. Avsnittet om krockar mellan skepp rättat två gånger samma dag efter omgranskningarna: den första rättningen lät två skepp sjunka in i varandra intill väggar (B5, N13), den andra tre eller fler (B6). Följderna preciserade efter den tredje omgranskningen (N22, N23).

## Sammanhang

`flyglabb-domare` granskade W3:s fysik (`docs/waves/W3/flyglabb.md`) och fann ett hinder och fyra brister:

- **H1.** Ett skepp som trycker ett annat står still medan farten växer. Skepp som redan rörde varandra när steget började flyttades tillbaka dit de började, så hela stegets rörelse ströks, men farten fanns kvar.
- **B1.** Efter en krock mellan skepp kunde ett skepp sluta steget inne i en kropp. Kontaktpunkten prövades mot väggarna men inte mot kropparna, och en måne kan ha gått in över den.
- **B2.** Ett skyddat skepp kunde landa på en dödlig vägg och sedan stå där för alltid.
- **B3.** I Klassisk kunde ett skepp i det hårda taket skjuta ihjäl sig själv: skottet kapades till samma tak som skeppet och kom aldrig ut ur det.
- **B4.** Värdena för skada och kanon avviker från kapitel 21, och det står ingenstans.

Omgranskningen av den första rättningen (samma rapport, avsnittet "Omgranskning") fann två saker till:

- **B5.** Två skepp som möttes intill en vägg eller i ett hörn kunde sjunka in i varandra och bli kvar så, upp till 5,6 e i Grottan och 11,7 e i ett hörn utan gravitation. Kunde det ena skeppet inte ge vika, tog det andra inte över resten av överlappet, och skepp som låg stilla mot varandra sköts aldrig isär.
- **N13.** Resten av steget efter en krock prövades bara där skeppet hamnade, inte längs vägen. Ett tungt skepp kunde knuffa en jagare genom en vägg 1 e tjock.

Den andra omgranskningen (avsnittet "Andra omgranskningen") fann en sak till:

- **B6.** Tre eller fler skepp i rad mot en vägg sjönk in i varandra, och fyra kunde gå igenom varandra. Paren löstes ett i taget, och isärskjutningen av ett par räknades i nästa par som skeppets egen väg i steget. Då lades skeppet tillbaka där mötet skulle ha skett, och isärskjutningen var ogjord.

## Beslut

### Krockar mellan skepp (ändrar 0023)

- **Skepp som möts under steget** läggs där de rörde varandra och går resten av steget med sin nya fart.
- **Skepp som rörde varandra redan när steget började**, som när det ena trycker det andra, behåller båda sin rörelse i steget.
- **Inga skepp ligger kvar i varandra.** Det som är kvar av överlappet efter steget skjuts isär längs linjen mellan dem, det lätta längre. Kan det ena inte ge vika, mot en vägg, i ett hörn eller på en kropp, tar det andra resten. Ett skepp som ligger an mot en vägg glider längs den när det ger vika. Det gäller också skepp som ligger stilla mot varandra; då blir det ingen stöt och ingen händelse.
- **Isärskjutningen görs först när alla stötar i steget är lösta**, och i upp till åtta varv över alla par. Ett par som skjuts isär kan trycka in ett av skeppen i ett tredje, och nästa varv tar det. Ingen isärskjutning räknas som en del av ett skepps väg i steget.
- **En plats i en vägg eller en kropp används inte, och ingen flyttning går genom en vägg** (FX_R04.18). Kroppen räknas där den är vid stegets slut. Är platsen efter resten av steget upptagen prövas kontaktpunkten, och är också den upptagen står skeppet kvar där dess egen rörelse lämnade det.
- Ett skepp räknas som fritt från en vägg eller en kropp om det ligger högst 2·10⁻⁹ e inne, dubbla toleransen i `Mover`, som lämnar ett skepp som ligger an så djupt. Ligger det djupare får det ändå flyttas, så länge det inte kommer djupare in; `Mover` trycker ut det nästa gång det rör sig.
- Stöten, rörelsemängden och skadan är som förut. Bara var skeppen hamnar har ändrats.

### Skottens fartak (ändrar 0023)

- **Ett skott har ett eget hårt tak:** det hårda taket plus vapnets mynningsfart, för kanonen 2 100 e/s. Ett skott som avfyras framåt från ett skepp i taket lämnar alltså skeppet med full mynningsfart (FX_R06.01).
- Det är fortfarande en säkerhetsgräns (FX_R04.15). Skottets väg prövas längs hela sträckan i steget, så den högre farten gör inte att det tunnlar (FX_R04.18).
- Skadan växer med mötesfarten i kvadrat. En jagare har 150 i sköld och skrov, och ett kanonskott gör det från 3 347 e/s. Med det gamla taket kunde ett skott och ett skepp mötas i högst 3 000 e/s; nu i upp till 3 600. I Klassisk kan alltså ett skott framifrån, när båda är nära taket, förstöra en jagare i ett slag. Det läggs fram för beställaren.

### Dödliga väggar (förtydligar 0023)

- **Inget skepp landar på en dödlig vägg**, inte heller ett skyddat skepp som just kommit tillbaka. Det studsar eller vilar mot väggen och förstörs vid första beröringen efter att skyddet är slut (FX_R02.09, FX_R02.10).

### Avvikelserna från kapitel 21 läggs fram för beställaren

De här värdena valdes i `0021` och `0023`. Där står inte att de avviker från kapitel 21, och skälen är inte nedskrivna. De ändras inte här. Beställaren tar ställning till dem som en precisering (`docs/waves/W3/omfang.md`).

| Storhet | Kapitel 21 | Byggt | Var |
|---|---|---|---|
| Väggskada | 0,2 per e/s över 80 | 0,5 per e/s över 80 | `assets/data/tuning.json` |
| Sköld och skrov (jagaren) | 100 och 100; skölden laddar 15 per sekund efter 2 s | 50 och 100; skölden laddar 10 per sekund efter 3 s | `assets/data/ships/fighter.json` |
| Kanon | 450 e/s, 8 skott per sekund, livstid 2 s, skottmassa 0,5, skada 8 | 600 e/s, 6 skott per sekund, 3 s, 0,05, skada 10 plus 0,0005 · ½ m v² | `assets/data/weapons/cannon.json` |
| Jämn gravitation i grottor | 35 e/s² | 40 e/s² i Grottan | `assets/levels/grottan.json` |
| Duellbanans bredd | 3 000–6 000 e | 7 000, 9 000 och 11 000 e | `assets/levels/` |
| Kamerans zoom (från W2, `0017`) | ut på 0,4 s, in på 1,5 s | ut på 0,5 s, in på 2,0 s | `assets/data/tuning.json` |
| Jagarens massa | 100 | 10, och 1 för fullt bränsle | `assets/data/ships/fighter.json` |

Massan och skottmassan ändras tillsammans: en kanonträff knuffar en jagare omkring 2,7 e/s med de byggda värdena och 2,25 e/s med kapitel 21:s, inte en tiondel så mycket (domarens N24). Skillnaden ändrar vad som dödar (domarens uträkning). Med kapitel 21:s värden överlever en jagare en väggkrock i upp till 1 080 e/s. Med de byggda dör den från 380 e/s.

## Följder

- Två skepp som trycker varandra rör sig tillsammans. Med en jagare som trycker en annan i 3 s har paret 300 e/s och har gått 450 e, som motorkraften säger (`DamageTest`).
- Skepp överlappar efter ett steg bara när ingetdera kan ge vika, eller när fler än två trycks ihop och åtta varv inte räcker. Testerna i `DamageTest` håller gränsen 0,1 e för överlapp, och för hur mycket längre än sin fart ett skepp flyttas i ett steg. Siffrorna nedan är mätta, inga övre gränser. Med jagare i Grottan (domarens tredje omgranskning):
  - en stapel av tre eller fyra i vila: högst 0,001 e;
  - skepp som kör in i en rad mot väggen: högst 0,022 e överlapp och 0,058 e hopp;
  - en jagare som faller 400 e ned på en stapel av tre: 0,064 e (två varv ger 0,51 e);
  - slagsmålet med fyra skepp, i domarens egen låda med hörn, planet och måne: 0,000 e.
- Med ett skepp med massa 31 bakom en rad jagare blev det 0,116 e i tre steg. W3 har bara jagaren.
- En hög med skepp använder oftast alla åtta varv. Varje flyttning prövas mot alla väggkanter i banan, så tiden växer med kanterna. I Grottan, med 40 kanter, tar ett steg med fyra skepp i en hög omkring 20 µs. Domaren räknar med att 4 ms (FX_R19.02) nås vid omkring 20 000 kanter (N21).
- En ramning mot ett skepp som ligger mot en vägg räknas inte som en krock, om den som rammar studsar mot väggen i samma steg (domarens N18). Det är äldre än det här beslutet och ändras inte här.
- Ett skepp som vilar på ett annat ger fortfarande en `ShipsCollided` per steg, som förut.
- Ett skott kan gå fortare än det hårda taket för skepp. Bilden räknar fram skottets läge ur dess fart, och boten räknar redan med skeppets fart plus mynningsfarten; ingen av dem räknar med taket.
- Flyglabbets summa och duellens referenssumma (`0034`) är oförändrade.
