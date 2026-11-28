# W0 Grund: omfång

Mål: ett repo där allt senare kan byggas med bevis.

## Krav i vågen

Se `docs/krav/matris.md`, avsnitt W0, för aktuell status och tester.

| Krav | Innebörd | Hur det visas |
|---|---|---|
| FX_R18.01 | Java 21 och Gradle; ett kommando bygger och kör; dokumentationen om bygget stämmer | Ren klon klarar `check`; `run` startar; noterat i grindrapporten |
| FX_R18.03 | Moduler enligt tabellen; spelmoduler utan libGDX och annan grafik- och ljudkod; bygget hindrar det | `ArchitectureTest`; planterade fel mot bygget, noterade i grindrapporten |
| FX_R18.06 | Ritkedjan: värld, förvrängning, glöd, skärm och sist gränssnitt | `RenderChainTest` |
| FX_R18.11 | Inga oanvända beroenden eller kod | `arkitekturvakt`; noterat i grindrapporten |
| FX_R18.12 | README som säger hur man bygger och kör och vad som fungerar | `kravrevisor`; noterat i grindrapporten |
| FX_R18.13 | Git-repo; bygge och tester vid varje commit | Krokarna; `tools/hooks/test-hooks.sh`; noterat i grindrapporten |
| FX_R18.18 | Namn i koden på engelska (Bör) | `arkitekturvakt` |
| FX_R18.21 | Kravspårning som fallerar bygget | `KravToolTest` |
| FX_R18.22 | Varje commit kontrollerad; meddelandet anger krav | `tools/hooks/test-hooks.sh`; noterat i grindrapporten |
| FX_R18.25 | Beslutsnotering vid ändrat gränssnitt | Kroken `pre-commit`; noterat i grindrapporten |

FX_R18.02 (libGDX för grafik, ljud, indata och fönster) hörde först hit men flyttades till W3, där ljud och indata först finns. Kravet på tre operativsystem bröts ut till FX_R18.26 i W9.

## Utöver kraven

- Kravspecifikation 0.2 med kraven i `krav.yaml`.
- Utkast till simuleringens gränssnitt (`sim.api`), för frysning i W1.
- Sju granskningsagenter och färdigheten `/vaggrind`.
- Genomförandeplanen.
- Tekniskt prov: ritkedjan med förvrängning, bildtest i dolt fönster, mätt bildtid.
