# 0026 Paus, spelhastighet, statistik och serier

**Status:** gäller. 2026-11-30. Våg W3. Tillägg till `session.api`.

## Beslut

- **Paus** (`Match.setPaused`): medan matchen står tas inga steg och ingen tid sparas till efteråt (FX_R02.13). Alla tidräknare i simuleringen räknar steg, så återuppståndelse, osårbarhet, sköldens paus och tidsgränsen står också still. Klientens egna tidräknare (meddelanden, zoomens mjuka övergång) ska stå still med pausen; det görs när pausmenyn byggs.
- **Spelhastighet** (`Match.setSpeed`, 0,5–1,5): matchen tar fler eller färre steg per sekund verklig tid (FX_R09.15). Stegen är desamma, så samma indata ger samma förlopp i alla hastigheter. Klienten sätter hastigheten ur regeluppsättningen.
- **Händelselyssnare** (`Match.addEventListener`) får varje händelse efter den mottagare som ges till `advance` eller `step`. Statistiken lyssnar där.
- **`MatchStats`** räknar per spelare det FX_R13.01 räknar upp: avlossade skott, träffar på andra skepp, förstörda skepp, förluster, egna krascher, flygtid, bränsle, högsta fart och slungor. Allt kommer ur simuleringens händelser och vyn efter varje steg, så samma inspelning ger samma siffror. Det är också bokföringen av skott, träffar och nedskjutningar på rätt spelare (FX_R06.09).
  - En **träff** är en skada av ett skott från en annan spelare.
  - Ett **förstört skepp** räknas den som förstörde det, om det var en annan spelare; annars är det en **egen krasch**: vägg, kropp, eget skott eller krock där ingen annan får skulden.
  - **Flygtid** är tid i spel och inte landad. **Bränsle** är det som tagits ur tanken.
- **`Series`** håller räkningen i en serie av dueller, först till ett antal vinster; oavgjort räknas för ingen (FX_R13.03).
