# W0 Grund: omfång

Mål: ett repo där allt senare kan byggas med bevis.

## Krav i vågen

Se `docs/krav/matris.md`, avsnitt W0, för aktuell status och tester.

| Krav | Innebörd | Hur det visas |
|---|---|---|
| FX_R18.01 | Java 21, Gradle, ett kommando bygger och kör | Ren klon klarar `check`; `run` startar |
| FX_R18.02 | libGDX på Windows, macOS och Linux | Visat på macOS; övriga inte prövade |
| FX_R18.03 | Moduler; rena moduler utan libGDX | Bygget och `ArchitectureTest` |
| FX_R18.06 | Ritkedjan finns | `RenderChainTest` |
| FX_R18.11 | Inga oanvända beroenden eller kod | Granskas av `arkitekturvakt` |
| FX_R18.12 | README som stämmer | Granskas av `kravrevisor` |
| FX_R18.13 | Git-repo; bygge och tester vid varje commit | Krokarna |
| FX_R18.18 | Namn i koden på engelska | Granskas av `arkitekturvakt` |
| FX_R18.21 | Kravspårning som fallerar bygget | `KravToolTest` |
| FX_R18.22 | Varje commit kontrollerad; meddelandet anger krav | `tools/hooks/test-hooks.sh` |
| FX_R18.25 | Beslutsnotering vid ändrat gränssnitt | Granskas av `arkitekturvakt` |

## Utöver kraven

- Kravspecifikation 0.2 med kraven i `krav.yaml`.
- Utkast till simuleringens gränssnitt (`sim.api`), för frysning i W1.
- Sju granskningsagenter och färdigheten `/vaggrind`.
- Genomförandeplanen.
- Tekniskt prov: ritkedjan med förvrängning, bildtest i dolt fönster, mätt bildtid.
