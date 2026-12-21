# 0016 Landning, mjukt fartak, banprognos och klämning

**Status:** gäller. 2026-11-28. Första beslutsnoteringen i våg W2. Tillägg till `sim.api` enligt 0014 (inga signaturer ändras).

## Sammanhang

W2 ska göra gravitationen användbar: man ska kunna landa, se vart man är på väg, och slungan ska löna sig utan att farten skenar. Beställaren har svarat B på frågan om fartaket (450 är farten skeppet sakta faller tillbaka till; fart man vunnit på en slunga eller med gasen nära en planet får behållas en stund). Följdfrågan, om gasen i fri rymd också ska kunna ta skeppet över 450, är inte besvarad.

## Beslut

### Mjukt fartak (FX_R04.15)

Byggarens förval för den obesvarade följdfrågan: **nej, motorn tar inte skeppet över taket i fri rymd.**

- **Motorn** får höja farten upp till takfarten (`speed.softCap`, 450) plus flykthastigheten där skeppet är, och inte längre. Över den gränsen kan motorn fortfarande vrida färdriktningen och bromsa; det är bara fartökningen som uteblir. Nära en planet är gränsen alltså högre, som svar B säger.
- **Gravitationen** begränsas aldrig av det mjuka taket. Det en slunga eller ett fall ger får skeppet.
- **I fri rymd**, där ingen kropp drar, faller fart över takfarten tillbaka mot den med tidskonstanten `speed.softCapTime` (3 s). Det gäller skepp och fria föremål.
- **Inne i en kropps räckvidd tas ingenting.** En passage bromsas därför aldrig, oavsett hur farten förhåller sig till gränsen. Kravets ordalydelse (motstånd så snart farten överstiger takfart plus lokal flykthastighet) gav i labbet att hälften av passagerna förbi månen i 450 e/s bromsades mitt i passagen, vilket samma krav förbjuder.
- Det hårda taket (`speed.hardCap`, 1 500) gäller som förut.

Flykthastigheten räknas ur samma avtonade fält som simuleringen använder, med en tabell per kropp. `WorldView.escapeSpeedAt` lämnar ut den.

Skillnaden mot kravets ordalydelse och förvalet i följdfrågan läggs fram för beställaren i W2:s grindrapport. FX_R04.15 står som påbörjat till dess.

### Landning (FX_R02.11, FX_R04.26, FX_R04.27)

- Ett skepp landar när det möter en yta i högst `landing.maxSpeed` (60 e/s), står högst `landing.maxTilt` (20°) från ytans normal och inte gasar. Farten och lutningen mäts mot ytan: dess egen hastighet och dess normal där skeppet tog i.
- Ett landat skepp sitter där det tog i och har ytans hastighet. På en kropp i bana följer det med. Det får svänga. Gasen släpper taget, och skeppet lämnar då med ytans hastighet.
- Hårdare eller snedare nedslag studsar som förut. Skada kommer med skrov och sköld i W3.
- Landning gäller väggar och kroppar. Plattor kommer med banformatet i W5.
- `ShipState` har fått fältet `landed`, och händelsen `Landed` säger var och hur fort.

### Banprognos (FX_R04.21)

`WorldView.predictPath` räknar var ett skepp hamnar med motorn av, under gravitation, med kropparna där de kommer att vara. Den använder samma steg som simuleringen, så prognosen är exakt den bana skeppet sedan tar om inget annat händer. Den slutar vid första kropp i vägen och säger vilken. Väggar räknas inte med; det behövs först för botarna i W6.

### Klämning (FX_R04.28)

- Ett föremål som en kropp i rörelse trycker mot en vägg flyttas längs väggen till närmaste plats där det får rum, åt det håll det redan ligger från kroppens mitt.
- Finns ingen plats blir det kvar inne i kroppen, och händelsen `Crushed` rapporteras en gång. Det trycks aldrig in i en vägg.
- Skada och förstörelse kommer med skrov och sköld i W3 och med föremål som kan försvinna i W4. Kravet står som påbörjat till dess.

Detta ersätter undantaget i 0014 och noteringen N17 i flyglabb-domarens slutkontroll av W1: föremål med fri väg längs väggen blir inte längre överkörda.

## Följder

- Tillståndssummans referensvärde är nytt.
- Avstämningsfilen har fyra nya värden; flyglabbets panel har 22 rader. Referensbilden `lab-screen.png`, som visar panelen, stämmer därför inte längre och byts efter `bildgranskare` när vågens övriga värden är på plats.
- Skeppet står landat i startpunkten på "hemma" från första steget.
- Fysiklabbets fartaksscen mäter nu det byggda taket i stället för att räkna på ett tänkt.
