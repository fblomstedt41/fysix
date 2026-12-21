# 0010 Banformat version 1 och simuleringens gränssnitt i W1

**Status:** gäller som utkast; gränssnitten fryses vid grinden för W1. 2026-11-28. Bygger på 0003, besvarar frågorna i 0007 och 0009.

## Sammanhang

W1 behöver en bana att läsa och en simulering att stega. Åtta frågor om `sim.api` stod obesvarade efter W0.

## Beslut

**Banformatet (`format.api`).** En bana är JSON med `formatVersion` och fälten i `LevelDef`: storlek, väggar (slutna polygoner), kroppar (`BodyDef` med ytradie, ytgravitation, avtagande, räckvidd och valfri bana `OrbitDef`), fria föremål och startpunkter. Avstämningsvärden ligger i en egen fil som namngivna tal (`TuningSet`), skeppens form i en fil per klass (`ShipDef`).

- Läsningen är sträng: okänt fält, saknat fält, fel typ eller nyare version ger `FormatException` med fil och fält. Ett valfritt värde skrivs ut som `null`; det får inte utelämnas.
- Äldre versioner förs över av `Migration`, som arbetar på JSON-trädet innan det binds till poster. Version 1 har inga versionsbyten än; mekanismen är prövad med en påhittad version 2.
- Vinklar i filer är i grader; simuleringen räknar i radianer (0004).

**Två slags kontroll.** `format` avgör om en bana är välformad (`LevelChecks`): sådant som är fel oavsett spelregler. `sim` avgör om den är spelbar (`Simulations.check`): startpunkt i vägg eller kropp, i en rörlig kropps bana, utanför banan, eller där gravitationen är starkare än motorn. `Simulations.create` vägrar en ospelbar bana. (0002 och planen lade all kontroll i `format`; spelbarhet beror på reglerna och hör hemma i `sim`.)

**Svar på frågorna om `sim.api`:**

| Fråga | Beslut |
|---|---|
| När lämnas händelser? | Under `step`, i den ordning de inträffar. Mottagaren får inte anropa simuleringen. Händelser är oföränderliga och får sparas. |
| Fel stegnummer, fel antal spelare, okänt avstämningsvärde? | `IllegalArgumentException`, och världen är oförändrad. Kommandon kontrolleras före något ändras. |
| Hur spelas kommandon och händelser in? | `Command` och `SimEvent` är förseglade gränssnitt med poster som enda varianter. Varje variant kan skrivas och läsas av reprisen. |
| Hur får posterna växa? | Nya varianter får läggas till. Ett nytt fält i en befintlig post är en ändring av gränssnittet och kräver beslutsnotering och nya referensfiler. |
| NaN i `aimAngle`? | Behålls i minnet (`hasAim()` frågar). Reprisformatet är eget, inte JSON, och skriver "ingen riktning" uttryckligen. |
| Antal spelarplatser? | Bestäms när simuleringen skapas och ändras inte. `TickInput` ska ha exakt ett `PlayerInput` per plats. |
| Vad lovar `stateHash()`? | Samma värde för samma indata på alla plattformar som stöds. Ett test jämför mot ett inspelat referensvärde. |
| Tecknet på `turn`? | +1 är höger, alltså medurs: vinkeln minskar. |

**`WorldView`** ger skepp, kroppar, fria föremål och väggar som oföränderliga poster, samt `gravityAt`. Posterna skapas vid varje fråga; det duger för W1 och mäts innan det ändras.

**Krockar** räknas för cirklar mot väggkanter och mot kroppar, längs hela rörelsen i steget. Vid kontakt ställs cirkeln vid ytan och hastigheten speglas mot ytans egen rörelse. En kropps hastighet under ett steg är skillnaden mellan dess läge vid det här och nästa steg, så att svepet och det nya läget stämmer exakt. Kapsel och polygon som rörliga former kommer när något behöver dem.

**Styrningen "peka dit"** svänger kortaste vägen men aldrig fortare än skeppet hinner bromsa, så att det stannar på riktningen utan att pendla.

## Följder

- Studs och friktion är i W1 två avstämningsvärden för alla väggar och två för alla kroppar. Material per vägg (FX_R04.19) kommer med fullt banformat i W5 och blir då versionsbyte nummer ett.
- Referensvärdet för tillståndssumman ändras varje gång fysiken ändras med avsikt. Det ska då bytas i en egen commit av typen `golden`.
- `Simulations.create` tar inget frö än, eftersom simuleringen inte har någon slump. Det läggs till med det första som behöver det.
