# 0012 Fysiklabbet som egen modul

**Status:** gäller. 2026-11-28. Ändrar 0002 och planens modultabell på en punkt.

## Sammanhang

Planen lade "simuleringsrigg och labbkörare" i `testkit`. Efter granskningen av W0 är `testkit` en modul utan beroenden, som alla andra moduler får använda i sina tester (0007). En labbkörare måste bero på `sim` och `format`, och då skulle `sim`:s egna tester bero på en modul som beror på `sim`.

## Beslut

Fysiklabbet är en egen verktygsmodul, `lab`, som beror på `sim` och `format` och bara använder deras publika gränssnitt. Den ingår inte i spelet.

- `./gradlew labb` kör alla scener med de medföljande avstämningsvärdena och skriver `build/labb/rapport.md`, diagram som SVG och `matvarden.csv`.
- Modulens tester kör samma scener vid varje commit. Hela labbet tar ungefär fem sekunder, så det behövs ingen uppdelning i korta och långa scener än.
- Varje mätvärde har ett slag:
  - **krav**: något ett krav i `krav.yaml` säger. Håller det inte fallerar både `labb` och testerna.
  - **riktvärde**: ett startvärde ur kapitel 21, som själv säger att förslagen inte är prövade. En avvikelse rapporteras men fäller inget; den är något för `flyglabb-domare` och beställaren att ta ställning till.
  - **mätvärde**: ett tal utan jämförelse.
- Scenerna mäter med fria föremål ("sonder"), som faller precis som ett skepp, så att inga reglage behövs. Skeppet står parkerat i ett hörn.
- Tekniska prov inför kommande vågor läggs som scener i labbet, med resultatet som riktvärden. Det första är det mjuka fartaket (FX_R04.15, W2).

## Följder

- Labbet upprepar några av påståendena i `sim`:s enhetstester (bana i tio minuter, slunga, tunnling), men mot startvärdena i kapitel 21 och med fler fall. Det är avsiktligt: enhetstesterna låser beteendet, labbet visar vad värdena ger.
- Stegtiden som labbet mäter beror på datorn och är aldrig ett krav i labbet. Prestandakraven får en egen uppgift (`perf`) i W4.
- Tillståndssumman efter labbets tvåminutersflygning står i rapporten, så att den kan jämföras mellan operativsystem den dag bygget körs på fler än ett.
