# 0024 Återuppståndelse, liv och duellens slut

**Status:** gäller. 2026-11-30. Våg W3. Tillägg till `sim.api`.

## Sammanhang

En duell är sista skepp kvar, och var och en har ett antal liv, som får skilja sig som handikapp (FX_R09.01.01, FX_R09.04). Ett förstört skepp ska komma tillbaka efter 2 s med 2 s osårbarhet som bryts när det skjuter (FX_R02.10), och en upptagen startpunkt ska inte stoppa det (FX_R07.14).

## Beslut

- **Ett förstört skepp förlorar ett liv.** Har det liv kvar kommer det tillbaka efter `respawn.delay` (2 s), räknat i hela steg, vid platsens egen startpunkt: stilla, med nosen som startpunkten anger, och med skrov, sköld, energi och bränsle fulla. Kontrollpunkter finns inte än; de kommer med uppdragen och loppen.
- **Osårbarheten** varar `respawn.invulnerable` (2 s) och slutar i det steg skeppet avfyrar ett skott. Under den tar skeppet ingen skada och förstörs inte av dödliga väggar. Skott som träffar det tar ändå slut.
- **Upptagen startpunkt:** ett annat skepp i spel, ett fritt föremål eller en kropp på platsen. Då prövas nästa startpunkt i banans ordning, och så vidare runt. Är alla upptagna kommer skeppet tillbaka vid sin egen, och skepp och föremål där flyttas rakt ut från punkten tills de går fria. Startpunkter per lag finns inte än; de kommer med lagen i W8.
- **Duellen är slut** när bara ett lag har skepp kvar i matchen (i spel eller förstörda med liv kvar), när inget har det, eller när regeluppsättningens tid är ute. På tid vinner laget med flest liv kvar; lika många är oavgjort. Två skepp som förstörs i samma steg med sina sista liv ger oavgjort. En match som började med ett enda lag slutar först när det laget är ute, utan vinnare. Flyglabbet slutar aldrig.
- När matchen är slut kommer ingen tillbaka, men världen fortsätter att gå, så att skärmen kan visa slutet.
- I dag är varje match en duell. Andra lägen får ett fält i `MatchSetup` när de kommer.

### Gränssnittet

- `ShipStatus` har fått liv kvar, sekunder till återkomst och sekunder av osårbarhet. Det sista behövs också för att en bot inte ska skjuta på ett skepp som just kommit tillbaka (FX_R12.10).
- `WorldView.match()` ger `MatchStatus`: slut eller inte, vinnande lag (−1 för oavgjort eller inte slut), sekunder kvar (−1 utan tidsgräns).
- Nya händelser: `Respawned` (vem, vid vilken startpunkt) och `MatchOver` (vinnande lag).
- Tillståndssumman omfattar liv, nedräkningar och matchens slut för matcher; för flyglabbet är den oförändrad.
