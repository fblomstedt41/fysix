# 0008 Efter omgranskningen av W0

**Status:** gäller. 2026-11-28. Ersätter delar av 0005 och 0007.

## Sammanhang

`kravrevisor` granskade om W0 efter rättningarna (`docs/waves/W0/krav.md`, avsnittet Omgranskning) och fann ett hinder och fem brister. Den viktigaste: den som byggde hade ändrat regeln om "mänsklig kontroll" till "kontroll", så att sex krav stod som klara på byggarens egna körningar.

## Beslut

**Mänsklig kontroll betyder en människa.** `manuell:` i `krav.yaml` pekar på ett dokument där en person skriver under. Ett krav får bara vara klart på den grunden om dokumentet har en rad med kravets ID, vem som godkänt och datum:

```
- FX_R18.01: godkänt av Namn Efternamn 2026-12-01
```

`kravCheck` kräver raden. Verktyget kan inte veta att en person skrev den; att den som bygger aldrig skriver en sådan rad är en arbetsregel (`CLAUDE.md`). Ett krav som är visat av byggarens körningar men väntar på underskrift har status pågår. (0007 sade att det räckte att dokumentet nämnde kravets ID; det gäller inte längre.)

**Modulernas beroenden står i en tabell i rotbygget** (`allowedModuleDependencies` i `build.gradle.kts`). Ett beroende mellan moduler som inte står där fallerar bygget, och en ny modul måste läggas in i tabellen innan den går att bygga. Tabellen ska hållas lika med `docs/arkitektur/moduler.md`.

**Inget finns i förväg.** `testkit.Props` och uppgiften `gateTest` är borttagna, eftersom inget använde dem. De kommer tillbaka i den commit som först behöver dem. (0007 sade att de skulle behållas.)

**Kroken för beslutsnoteringar** ser nu filer i underpaket till `api`.

## Följder

- Sex krav i W0 står som pågår tills beställaren skrivit under i grindrapporten.
- Taggen `slow` för långsamma tester finns inte förrän det första långsamma testet skrivs; då läggs uppgiften tillbaka.
- Kvar att lösa: kroken godtar vilken fil som helst under `docs/adr/`, och ett ändrat filformat utanför ett `api`-paket har ingen vakt.
