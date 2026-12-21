# 0002 Moduler och gränser

**Status:** gäller. 2026-11-28.

## Sammanhang

Gamla Fysix hade spelslinga, indata, kamera och ritning i en metod på 610 rader, och gick ändå att testa utan grafik först när delarna lyftes ur för hand. Kravspecifikationen 0.1 föreslog sex moduler. En oberoende designgenomgång föreslog en finare uppdelning.

## Beslut

Modulerna i `docs/arkitektur/moduler.md`. De bärande valen:

1. **Allt med logik är ren Java.** Moduler utan libGDX har det inte på klassvägen, så en import kompilerar inte.
2. **Klienten är delad.** `client-core` (kamera, partiklar, ritlista, ljudstyrning, menyer som tillstånd) testas utan grafikkort; `client-gdx` är tunna adaptrar.
3. **Botar ligger utanför simuleringen** och kan bara lämna reglage.
4. **Editorn beror inte på klienten.** Programmet sätter ihop dem.
5. **Varje modul har ett `api`-paket.** Andra moduler får inte använda `internal`.
6. **En modul skapas när den först behövs.**

Gränserna hålls av Gradles beroenden och av reglerna i `archtest`. Javas modulsystem (JPMS) används inte: det ger lite utöver detta och krånglar med verktygen.

## Följder

- Fler moduler att hålla reda på, och fler byggfiler.
- Regeln om `internal` gäller bara det som `archtest` importerar; nya moduler måste läggas till där.
- Kod som "bara ska rita" men behöver ett beslut om spelregler måste få beslutet från en ren modul, vilket ibland kräver ett nytt fält i ritlistan eller en ny händelse.
