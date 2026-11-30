# 0035 Krockar, skott och dödliga väggar efter flyglabbets granskning av W3

**Status:** gäller. 2026-11-30. Våg W3. Ändrar tre punkter i `0023`: skottens fartak, var krockande skepp hamnar, och landning på dödliga väggar. Inget gränssnitt och inget filformat ändras.

## Sammanhang

`flyglabb-domare` granskade W3:s fysik (`docs/waves/W3/flyglabb.md`) och fann ett hinder och fyra brister:

- **H1.** Ett skepp som trycker ett annat står still medan farten växer. Skepp som redan rörde varandra när steget började flyttades tillbaka dit de började, så hela stegets rörelse ströks, men farten fanns kvar.
- **B1.** Efter en krock mellan skepp kunde ett skepp sluta steget inne i en kropp. Kontaktpunkten prövades mot väggarna men inte mot kropparna, och en måne kan ha gått in över den.
- **B2.** Ett skyddat skepp kunde landa på en dödlig vägg och sedan stå där för alltid.
- **B3.** I Klassisk kunde ett skepp i det hårda taket skjuta ihjäl sig själv: skottet kapades till samma tak som skeppet och kom aldrig ut ur det.
- **B4.** Värdena för skada och kanon avviker från kapitel 21, och det står ingenstans.

## Beslut

### Krockar mellan skepp (ändrar 0023)

- **Skepp som möts under steget** läggs där de rörde varandra och går resten av steget med sin nya fart.
- **Skepp som rörde varandra redan när steget började**, som när det ena trycker det andra, behåller båda sin rörelse i steget. Det som är kvar av överlappet skjuts isär längs linjen mellan dem, det lätta längre.
- **En plats i en vägg eller en kropp används inte.** Kroppen räknas där den är vid stegets slut. Är platsen upptagen prövas kontaktpunkten, och är också den upptagen står skeppet kvar där dess egen rörelse lämnade det.
- Stöten, rörelsemängden och skadan är som förut. Bara var skeppen hamnar har ändrats.

### Skottens fartak (ändrar 0023)

- **Ett skott har ett eget hårt tak:** det hårda taket plus vapnets mynningsfart, för kanonen 2 100 e/s. Ett skott som avfyras framåt från ett skepp i taket lämnar alltså skeppet med full mynningsfart (FX_R06.01).
- Det är fortfarande en säkerhetsgräns (FX_R04.15). Skottets väg prövas längs hela sträckan i steget, så den högre farten gör inte att det tunnlar (FX_R04.18).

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

Skillnaden ändrar vad som dödar (domarens uträkning). Med kapitel 21:s värden överlever en jagare en väggkrock i upp till 1 080 e/s. Med de byggda dör den från 380 e/s.

## Följder

- Två skepp som trycker varandra rör sig tillsammans. Med en jagare som trycker en annan i 3 s har paret 300 e/s och har gått 450 e, som motorkraften säger (`DamageTest`).
- Två skepp kan fortfarande överlappa efter ett steg, om de inte kan skjutas isär utan att hamna i en vägg eller en kropp. Det rättas i nästa steg där de närmar sig varandra.
- Ett skott kan gå fortare än det hårda taket för skepp. Bilden räknar fram skottets läge ur dess fart, och boten räknar redan med skeppets fart plus mynningsfarten; ingen av dem räknar med taket.
- Flyglabbets summa och duellens referenssumma (`0034`) är oförändrade.
