# 0018 Sandlådan

**Status:** gäller. 2026-11-29. Våg W2. Tillägg till `sim.api` enligt 0014.

## Sammanhang

FX_R09.13 vill ha fri flygning utan mål, där spelaren kan ställa ut föremål och utlösa explosioner medan spelet pågår. FX_R18.20 kräver att sådana ingrepp går in i simuleringen som kommandon, så att de spelas in med reglagen.

## Beslut

**Flyglabbet är sandlådan.** Det är fri flygning utan mål, och nu med två ingrepp. När menyerna kommer i W3 blir det ett läge att välja.

**Två nya kommandon:**

| Kommando | Verkan | Avvisas när |
|---|---|---|
| `SpawnFreeBody(x, y, fart, radie, massa)` | Ett nytt fritt föremål finns från samma steg | platsen ligger utanför banan, i eller mot en vägg eller inne i en kropp; radie eller massa inte är större än noll; världen redan har 400 fria föremål (`SimConstants.MAX_FREE_BODIES`) |
| `Explode(x, y, knuff, räckvidd)` | Varje skepp och fritt föremål inom räckvidden får en fartändring rakt bort från mitten: hela knuffen i mitten, jämnt avtagande till noll vid räckviddens slut. Ett landat skepp lossnar | knuffen är negativ eller räckvidden inte större än noll |

- Ett avvisat kommando avvisar hela steget, och världen är oförändrad. Ett program kan fråga i förväg med `WorldView.placementProblem`.
- Händelsen `Exploded` säger var, hur långt och hur hårt.
- Fria föremål får namn av simuleringen (`nr-1`, `nr-2` …). Antalet och löpnumret ingår i tillståndssumman.
- Inspelningar bär de nya kommandona (`c spawn …`, `c explode …`), med tal skrivna så att varje bit kommer tillbaka.

**Knuffen är densamma oavsett massa i W2.** Rörelsemängd, splitter och skada är W4:s tryckvåg (FX_R05); sandlådans explosion är den enklaste form som låter spelaren se saker flytta på sig.

**I programmet** ställer tangenten 1 ut ett föremål ett stycke framför nosen, med skeppets fart, och 2 utlöser en explosion på samma ställe. Går platsen inte att använda händer inget utom en rad i loggen. Explosionens front syns som en våg som böjer bilden (ritkedjans förvrängningssteg från W0), breder ut sig med `blast.frontSpeed` och är borta när den nått räckvidden. Högst åtta fronter ritas samtidigt, de nyaste.

## Följder

- Tillståndssummans referensvärde är nytt.
- Avstämningsfilen har sex nya värden; panelen har 36 rader.
- Fria föremål krockar fortfarande inte med varandra eller med skeppet; det kommer i W3 och W4.
