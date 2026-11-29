# 0025 Efterbrännare och broms

**Status:** gäller. 2026-11-30. Våg W3. Tillägg till `sim.api`.

## Sammanhang

W3 ska ha efterbrännare (FX_R06.04.09: kort stöt av dubbel motorkraft, drar bränsle) och broms (FX_R06.04.10: motorkraft mot färdriktningen utan att vända skeppet). `PlayerInput` har sedan W1 en knapp för förmåga, "broms, efterbrännare eller hopp beroende på utrustning".

## Beslut

- **Förmågan väljs med skeppet**, som utrustning: `Pilot` har fått `ability` (`Ability.NONE`, `AFTERBURNER` eller `BRAKE`). En pilot utan förmåga skapas med den gamla konstruktorn.
- **Efterbrännaren** tänds av ett nytt tryck på förmågeknappen, när ingen stöt brinner och det finns bränsle. Stöten brinner `afterburner.time` (0,5 s) vad knappen än gör, med `afterburner.factor` (2) gånger motorns fulla kraft längs nosen, oavsett gasen. Den drar `afterburner.fuelRate` (20) enheter bränsle per sekund medan den brinner, och slocknar när tanken är tom. Utan bränsleregeln drar den inget. Det mjuka fartaket gäller stöten som all motorkraft.
- Att avgöra ett nytt tryck görs i simuleringen, som minns om knappen hölls i förra steget. Indata är inspelad, så det är lika deterministiskt som allt annat.
- **Bromsen** verkar medan knappen hålls: motorns fulla kraft rakt mot hastigheten, aldrig mer än vad som stannar skeppet. Nosen vänds inte, och bromsen tar inget bränsle, eftersom kravet inte säger att den ska.
- En landad skepp lyfter av en stöt, som av gas; bromsen lyfter det inte.
- `ShipStatus` har fått `afterburner` (en stöt brinner) och `braking` (bromsen är på), för bild, ljud och mätare.
- Tillståndssumman omfattar knappens förra läge, stöten och bromsen för skepp av en klass; flyglabbets summa är oförändrad.
