# 0017 Automatisk zoom och flyghjälp

**Status:** gäller. 2026-11-28. Våg W2, klientdelen. Bygger på 0015 (skeppet i mitten).

## Sammanhang

Kameran ska visa det spelaren behöver se för nästa beslut (kapitel 8), och gravitationen ska gå att läsa: vart är jag på väg, och vad drar i mig. Beställaren zoomade själv in till det dubbla under sin provflygning av W1.

## Beslut

### Automatisk zoom (FX_R08.02–08.09)

Skeppet står alltid mitt i bilden (0015). Varje sak som ska synas begär därför ett avstånd från bildens mitt till dess kant; det största vinner, med 15 % marginal.

| Vad | Begär | Värde |
|---|---|---|
| Närmaste vägg | 1,5 gånger det fria avståndet till väggen, mellan närmaste och öppna vyn | `camera.baseView` 240 e, `camera.openView` 480 e |
| Farten | sträckan skeppet hinner på en given tid | `camera.speedSeconds` 0,5 s |
| Stor kropp nära | hela kroppen: avståndet till dess mitt plus dess radie, per axel | räknas inom tre ytradier från ytan, eller när dess dragning överstiger `camera.gravityThreshold` 25 e/s² |
| Tak | – | `camera.maxView` 2 400 e |

- **Glapp (FX_R08.09).** En kropp börjar räknas vid tre ytradier eller tröskelvärdet, och slutar först en fjärdedel längre ut och när dragningen är en femtedel under tröskeln.
- **Övergång (FX_R08.08).** Vyn närmar sig målet exponentiellt och kan därför inte slå över. Utzoomning är klar till en procent på `camera.zoomOutTime` (0,5 s), inzoomning på `camera.zoomInTime` (2 s).
- **Spelarens egen zoom.** Z och X ändrar en faktor ovanpå kamerans val (`camera.zoom`, 1 från början, 0,25–8). Kameran fortsätter att anpassa sig; spelaren bestämmer bara hur nära.
- Fiendeskepp, låst mål och uppdragspunkter i kapitel 8:s lista kommer med de vågor som har dem. FX_R08.02 står som påbörjat till dess.

### Litet skepp (FX_R08.10)

Är skeppet kortare än 12 bildpunkter ritas en ring med 10 bildpunkters radie runt det och en pil ut ur ringen åt det håll nosen pekar. Konturen ritas aldrig kortare än 6 bildpunkter. Måtten gäller referensskärmen och växer med skärmen.

### Flyghjälp (FX_R02.15, FX_R16.02, FX_R16.03)

- **Banprognosen** ritas som en svag linje från skeppet, så långt fram som `assist.pathSeconds` (6 s), med en ring där banan går in i en kropp. Ett landat skepp har ingen.
- **Två pilar** från skeppet: en ljus för fart och färdriktning, en i kropparnas färg för den sammanlagda gravitationen. Längden följer storleken upp till ett tak.
- **H** slår av och på hela hjälpen. Den är på från början. Att regeluppsättningen avgör om banprognosen är tillåten (FX_R16.03) kommer med regeluppsättningarna i W3.
- **Pil ned** vänder nosen mot färdriktningen, för bromsning. Riktningen räknas mot rörelsen i världen; nära en kropp i rörelse vore rörelsen mot kroppen bättre, och det tas upp när botarna behöver samma sak i W6.

### Ritordning

Stjärnor, kroppar, väggar, fria föremål, banprognos, motorstoft, flyghjälpens pilar, ringen, skeppet sist.

## Följder

- Stående på "hemma" visar kameran hela planeten, och skeppet är då så litet att det får ring. Det är kapitel 8:s avsikt, men beställaren zoomade in under sin provflygning. Frågan om kameran känns rätt nära en planet står i W2:s grindrapport.
- Avstämningsfilen har åtta nya värden; panelen har 30 rader. Alla flyglabbets provbilder ändras, och de tre referensbilderna byts efter `bildgranskare` när vågens sista värden är på plats.
