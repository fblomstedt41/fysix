# 0028 Duellbanor och långkörning av botmatcher

**Status:** gäller. 2026-11-30. Våg W3.

## Sammanhang

W3 ska ha minst tre duellbanor skrivna för hand i banformatet, och som automatiskt bevis 1 000 botmatcher utan låsta lägen (`./gradlew soak`). Botarna är deterministiska och simuleringen har ingen slump, så samma uppställning ger samma match.

## Beslut

### Banorna

Alla tre har fyra startpunkter och en ram av väggar runt fältet, och går att spela för två till fyra under både Modern och Klassisk (prövat av `DuelLevelsTest`).

- **Tvillingarna** (9 000 × 6 000): två planeter med slungbonus 0,1, och en liten måne i bana runt den östra. Startpunkterna i hörnen.
- **Grottan** (7 000 × 4 500): en grotta i de klassiska spelens anda, med dragning nedåt 40 e/s², en pelare mitt på golvet, två istappar, en hylla och två klippor. Startpunkterna nära golvet och ovanför klipporna.
- **Månringen** (11 000 × 11 000): en planet med slungbonus 0,15, två månar på samma bana på var sin sida, fyra stenar i diagonalerna. Startpunkterna i de fyra väderstrecken.

### Långkörningen

- `./gradlew soak` kör `SoakTest` i modulen `ai`, märkt `soak`. Den ingår inte i `quick` eller `check`; den körs vid våggrinden och kan köras nattligt. Antalet matcher går att ändra med `-Dfysix.soak.matches=N`.
- Matcherna går runt över de tre banorna, de två regeluppsättningarna och två till fyra spelare. **Varje match börjar med en sekund av reglage dragna ur matchens eget frö**, så att ingen match spelas som en annan; sedan tar en enkel bot över varje skepp.
- Varje match har en tidsgräns på 180 s, så att varje match tar slut. Efter varje steg prövas att varje tal är ett tal, att inget skepp i spel är inne i en vägg, och att steget inte fallerade. Ett låst läge är ett av de tre, eller en match som inte slutar vid sin tidsgräns.
- Rapporten skrivs till `build/soak/rapport.md`: avgjorda, oavgjorda, slut på tid, medellängd per bana, regler och antal spelare, vinster per startplats och förstörda skepp efter orsak. Den är underlag för `telemetrianalytiker`.

### Boten tänker 20 gånger per sekund

Att räkna ut banprognosen varje steg för varje bot gjorde långkörningen nästan 50 gånger långsammare. Boten tänker nu om var sjätte steg och håller sig till sin plan däremellan, ungefär som en människas reaktionstid. Om den ska skjuta prövas ändå varje steg, så att den aldrig skjuter på ett skepp som just blivit skyddat (FX_R12.10). En bot minns sin plan, så varje skepp har en egen bot.

### Omväg runt väggar

När en vägg skymmer målet styr boten mot en punkt som syns både från den och från målet, eller, om ingen sådan finns, mot en punkt som syns och från vilken en sådan punkt syns. Punkterna som prövas ligger beside mittlinjen mot målet och upp, ned och åt sidorna från boten och målet. Utan omvägen fastnade två botar på var sin sida om pelaren i Grottan.

## Följder

Första körningen av alla 1 000 matcher (2 min 40 s på byggarens dator): inga problem, ingen match slut på tid, 614 avgjorda, 386 oavgjorda. Det som syns är botarnas beteende, inte fel i spelet, men det ska bedömas vid grinden:

- **Många oavgjorda.** Två lika botar som ser varandra skjuter lika fort och förstörs ofta i samma steg. När de sista två gör det är matchen oavgjord.
- **Grottan med tre eller fyra spelare varar 24 s.** Spelarna på samma sida om pelaren ser varandra och förstör varandra samtidigt tre gånger, medan spelaren bakom pelaren inte hinner fram. Med fyra spelare blir det oftast oavgjort.
- **Startplats 1 vinner oftast** (333 av 614), startplats 3 minst (49).
