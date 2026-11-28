# 0004 Enheter och koordinater

**Status:** gäller. 2026-11-28.

## Sammanhang

Granskningen (fynd A9) noterade att axlar, vinklar och nollriktning inte var bestämda. Gamla Fysix blandade bildpunkter, bildrutor och sekunder, och roterade skeppet per bildruta.

## Beslut

| Storhet | Enhet och konvention |
|---|---|
| Längd | e (världsenhet); 1 e är en bildpunkt vid zoom 1,0 |
| Tid | sekunder; simuleringen går i steg om 1/120 s |
| Fart, acceleration | e/s, e/s² |
| Vinkel | radianer, moturs positivt, 0 längs positiva x-axeln |
| Axlar | x åt höger, y uppåt |
| Massa | massenheter; Fighter utan last väger 100 |
| Position | dubbel precision i simuleringen |
| Ritning | räknas relativt kameran, i enkel precision |

Allt i simuleringen räknas per sekund och multipliceras med stegets längd. Inget räknas per bildruta.

I datafiler anges vinklar i grader, eftersom människor läser och skriver dem; formatet räknar om vid inläsning.

## Följder

- y uppåt är motsatt många bildformat och skärmkoordinater. Omvändningen görs på ett ställe, i ritningen.
- Skärmkoordinater (mus, gränssnitt) hålls helt i klienten och når aldrig simuleringen.
