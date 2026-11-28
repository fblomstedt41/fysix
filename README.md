# Fysix 2 (arbetsnamn)

Ett 2D-spel där man flyger ett skepp med rotation och dragkraft i en värld av planeter, månar och väggar, med gravitationen som huvudmekanik. Skrivet i Java 21 med libGDX. Efterföljare till Fysix från 2007–2010.

Spelet byggs i vågor. **Läget just nu: våg W0 (grunden) är byggd; inget av själva spelet finns än.**

## Det här fungerar

Bara sådant som en testkörning har visat står här. Bevisen finns i `docs/krav/matris.md` och `docs/waves/`.

| Våg | Vad | Bevis |
|---|---|---|
| W0 | Bygget, kontrollerna vid varje commit och kravspårningen | `./gradlew check`; `tools/hooks/test-hooks.sh` |
| W0 | Ritkedjan: värld, förvrängning och glöd till en bild i minnet, som sedan presenteras med gränssnittet ritat sist och oförvrängt | Bildtesterna i `client-gdx` (`./gradlew check`) |

Allt är prövat på macOS med Apple M1. Windows och Linux är inte prövade.

## Väntar på mänsklig kontroll

| Våg | Vad | Så provar du |
|---|---|---|
| W0 | Ett fönster öppnas med provscenen och en tryckvåg som breder ut sig | `./gradlew run` |

## Bygga och köra

Kräver en Java-installation som Gradle kan starta med (prövat med Java 24); Java 21 för själva bygget hämtas automatiskt om den saknas.

```
./gradlew run            starta programmet (Esc stänger fönstret)
./gradlew quick          det varje commit måste klara: format, snabba tester, arkitektur, krav
./gradlew check          quick + långsamma tester + bildtester (kräver vaken skärm)
./gradlew spotlessApply  formatera koden
./gradlew kravGenerate   uppdatera kravmatrisen och tabellerna i kravspecifikationen
tools/hooks/install.sh   slå på commit-krokarna (en gång efter kloning)
tools/hooks/test-hooks.sh  visa att krokarna avvisar det de ska
```

## Hitta rätt

| Vill du | Läs |
|---|---|
| veta vad spelet ska bli | `docs/krav/kravspecifikation.md` |
| veta i vilken ordning det byggs och hur det verifieras | `docs/genomforandeplan.md` |
| se vilka krav som är klara och vilka tester som visar dem | `docs/krav/matris.md` |
| förstå modulerna och gränssnitten | `docs/arkitektur/` |
| veta varför något är som det är | `docs/adr/` |
| se vad som hände i en våg | `docs/waves/W<N>/` |
| arbeta i repot | `CLAUDE.md` |

## Struktur

```
format/      dataformat (ren Java)
sim/         simuleringen (ren Java)
testkit/     testhjälp: kravmärkning, egenskapstester
kravtool/    kravspårning: matris och kontroll
archtest/    arkitekturregler
client-gdx/  ritkedja och shaders (libGDX)
desktop/     start av programmet (libGDX)
assets/      shaders, och senare data, banor och ljud
docs/        krav, plan, beslut, arkitektur, vågrapporter, underlag
tools/hooks/ commit-krokar
.claude/     granskningsagenter och färdigheten /vaggrind
```

Fler moduler tillkommer i den våg som först behöver dem; se genomförandeplanen.
