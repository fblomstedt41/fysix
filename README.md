# Fysix 2 (arbetsnamn)

Ett 2D-spel där man flyger ett skepp med rotation och dragkraft i en värld av planeter, månar och väggar, med gravitationen som huvudmekanik. Skrivet i Java 21 med libGDX. Efterföljare till Fysix från 2007–2010.

Spelet byggs i vågor. **Läget just nu: våg W0 och W1 är klara; W1 är provflugen av beställaren, som svarade "bygg klart allt, detta funkar bra!". Våg W2 (kamera, landning, fartak, flyghjälp, sandlåda) är byggd och granskad i två omgångar utan kvarstående hinder (`docs/waves/W2/grindrapport.md`); ingen människa har sett den i rörelse. Det finns inga vapen, motståndare eller menyer.**

## Det här fungerar

Bara sådant som en testkörning eller en människa har visat står här. Bevisen finns i `docs/krav/matris.md` och `docs/waves/`.

| Våg | Vad | Bevis |
|---|---|---|
| W0 | Bygget, kontrollerna vid varje commit och kravspårningen | `./gradlew check`; `tools/hooks/test-hooks.sh` |
| W0 | Ritkedjan: värld, förvrängning och glöd till en bild i minnet, som sedan presenteras med gränssnittet ritat sist och oförvrängt | Bildtesterna i `client-gdx` (`./gradlew check`) |
| W0 | Ett fönster med provscenen och en tryckvåg som breder ut sig | `./gradlew run`; sett och godkänt av beställaren 2026-11-28 |
| W1 | Simuleringen: gravitation, kroppar i banor, krockar utan tunnling, skeppets styrning, samma förlopp vid samma indata | Testerna i `sim` (`./gradlew quick`) |
| W1 | Banor och avstämningsvärden i JSON, med fel som anger fil och fält | Testerna i `format` |
| W1 | Matchslinga i fast takt och repris som vägrar fel programversion, bana eller data | Testerna i `session` |
| W1 | Fysiken mätt i nio uppställda scener mot startvärdena i kapitel 21: alla mätningar som rör krav håller; avvikelser från riktvärden redovisas | `./gradlew labb` skriver `build/labb/rapport.md` |
| W1 | Flyglabbets logik utan fönster: kamera, motorstoft, stjärnbakgrund, reglagepanel där varje rad går att ändra, fel som stoppar labbet med filens namn, inspelning av varje flygning | Testerna i `client-core`, mot de medföljande filerna |
| W1 | Samma logik ritad genom ritkedjan till bilder | Bildtesterna i `client-gdx` (`./gradlew check`) |
| W1 | Flyglabbet i fönster: flugit av beställaren 2026-11-28 | `docs/waves/W1/grindrapport.md`; hur det kändes är till största delen obesvarat |
| W2 | Landning, mjukt fartak, banprognos, slungbonus, klämning, sandlådans kommandon | Testerna i `sim`; `./gradlew labb` |
| W2 | Automatisk zoom, riktningsring, flyghjälp, sandlåda i flyglabbet | Testerna i `client-core`; bildtesterna i `client-gdx` |
| W2 | Banformat version 2 och avstämningsformat version 2; filer i version 1 läses in och förs över | Testerna i `format` |

W2 i fönster är startat av byggaren 2026-11-29 och gick i 14 sekunder utan fel enligt loggen; det avbröts utifrån, så ingen flygning sparades. Ingen har sett det. Hur zoomen, flyghjälpen och sandlådan känns står därför inte i tabellen.

Allt är prövat på macOS med Apple M1. Windows och Linux är inte prövade.

## Bygga och köra

Kräver en Java-installation som Gradle kan starta med (prövat med Java 24); Java 21 för själva bygget hämtas automatiskt om den saknas.

```
./gradlew run            starta flyglabbet: pilar svänger och gasar, pil ned vänder mot farten,
                         Z/X zoomar, H flyghjälp, 1 ställer ut ett föremål, 2 explosion,
                         Tab reglagen (W/S väljer, A/D ändrar), R börjar om, F helskärm,
                         Esc avslutar. Varje flygning sparas i flygningar/
./gradlew labb           kör fysiklabbet; rapport och diagram i build/labb/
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
session/     matchslinga och repris (ren Java)
client-core/ kamera, partiklar, ritlista, reglage (ren Java)
testkit/     testhjälp: kravmärkning
kravtool/    kravspårning: matris och kontroll
lab/         fysiklabbet: scener som mäter simuleringen
archtest/    arkitekturregler
client-gdx/  ritkedja, ritning av ritlistan, shaders (libGDX)
desktop/     start av programmet (libGDX)
assets/      shaders, data och banor; senare ljud
docs/        krav, plan, beslut, arkitektur, vågrapporter, underlag
tools/hooks/ commit-krokar
.claude/     granskningsagenter och färdigheten /vaggrind
```

Fler moduler tillkommer i den våg som först behöver dem; se genomförandeplanen.
