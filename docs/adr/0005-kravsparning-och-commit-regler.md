# 0005 Kravspårning och commit-regler

**Status:** gäller. 2026-11-28.

## Sammanhang

Kodanalysen av gamla Fysix fann dokument som kallade funktioner klara fast de inte fungerade. Beställaren kräver att varje ökning av funktion testas automatiskt, att varje commit är testad, och att kod och dokumentation följs åt.

## Beslut

1. **`docs/krav/krav.yaml` är enda källan för kraven.** Tabellerna i kravspecifikationen och kravmatrisen genereras ur den (`./gradlew kravGenerate`).
2. **Tester märks med de krav de visar**, `@Krav("FX_R…")`. Verktyget läser märkningen ur testernas källkod; bara märkningar som börjar en rad räknas.
3. **`kravCheck` fallerar bygget** när ett klart krav saknar både test och noterad mänsklig kontroll, när ett test åberopar ett krav som inte finns eller är struket, och när de genererade dokumenten är inaktuella.
4. **Kroken `pre-commit`** vägrar ostadgade ändringar och ospårade filer, och kör `./gradlew quick`. Det som testas är alltså det som committas.
5. **Kroken `commit-msg`** kräver formatet `typ(modul): sammanfattning` och raden `Krav:` med ID som finns, eller `inga`.
6. **Kroken `pre-push`** kör `./gradlew check`.
7. **`--no-verify` är spärrat** för den AI-agent som bygger, genom en krok i `.claude/settings.json`.

## Följder

- Verktyget ser att ett test åberopar ett krav, inte att testet är bra. Det bedömer agenten `kravrevisor` vid varje grind.
- Att kroken vägrar ospårade filer är strängt, men utan det kan en commit sakna en fil som testerna behövde.
- `quick` måste hållas snabb, annars börjar regeln kännas som ett hinder. Gränsen är 90 sekunder.
- Krokarna måste slås på efter kloning (`tools/hooks/install.sh`); git gör det inte själv.
