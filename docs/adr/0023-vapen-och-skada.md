# 0023 Vapen och skada

**Status:** gäller. 2026-11-30. Våg W3. Tillägg till `sim.api`; avstämningsformat 3.

## Sammanhang

W3 ska ha en kanon med skott som ärver skeppets fart och faller i gravitationen, sköld, skrov och energi, och bokföring av träffar och nedskjutningar (FX_R05.11, FX_R06.01–06.09, FX_R03.08). Vapnen och skeppsklasserna beskrivs i datafiler sedan `docs/adr/0021`.

## Beslut

### Skotten

- Ett skepp avfyrar sitt huvudvapen, det första på klassens fästen, medan knappen hålls och vapnet är redo: omladdningen är klar, skeppet har energi nog, det har färre än vapnets högsta antal skott i luften (FX_R06.03), världen har plats (`SimConstants.MAX_SHOTS`, 1 024), och regeluppsättningen tillåter vapen.
- Skottet lämnar skeppets mitt med skeppets hastighet plus mynningsfarten längs nosen (FX_R06.01), efter att skeppet har flyttats i steget, och rör sig från nästa steg.
- Skottet faller i samma gravitation som skeppen, gånger vapnets gravitationsfaktor (FX_R05.11), och det hårda fartaket gäller. Det mjuka fartaket gäller inte skott.
- Skottets väg i ett steg prövas som en sträcka mot väggarnas kanter, och som en cirkel mot kroppar, fria föremål och skepp, mätt mot deras egen rörelse i steget. Det första det möter avslutar skottet. Inget tunnlar, hur tunn väggen än är.
- **Fria föremål stoppar skott men knuffas inte av dem.** Att skott ger rörelsemängd hör till W4 (allt påverkar allt).
- **Omladdning och skottens ålder räknas i hela steg**, inte i summerade sekunder: 6 skott per sekund blir exakt 20 steg, och ett halvt sekund gammalt skott är exakt 60 steg. Med summerade decimaltal kunde en gräns missas med ett steg.

### Träff och skada

- Skadan av en träff är vapnets grundskada plus vapnets tal gånger rörelseenergin i träffen, ½ m v², där v är skottets fart mot skeppets (FX_R06.06). Allt gånger regeluppsättningens skadefaktor.
- Skölden tar skadan först, skrovet resten (FX_R06.05). När skrovet når noll är skeppet förstört: det står kvar där det var, rör sig inte, kan inte träffas och avfyrar inget. Återuppståndelsen kommer i en senare skiva av W3.
- Egna skott kan träffa det egna skeppet när de är minst `weapon.selfHitDelay` gamla (0,5 s), om regeluppsättningen tillåter egna träffar (FX_R06.08). Lagkamrater skadas bara om reglerna tillåter skada mellan lagkamrater; annars passerar skottet. Att en bana kan stänga av egna träffar är inte byggt än.
- Energin laddas med klassens takt. Efter klassens paus utan skada laddas skölden med sin takt och tar det ur energin. Allt räknas med decimaler varje steg.

### Väggar, kroppar och andra skepp

- Ett skepp som slår i en vägg eller en kropp skadas av farten mot ytan över `damage.wallThreshold` (80 e/s), med `damage.wallFactor` (0,5) poäng per e/s (FX_R02.08). Under gränsen är kontakten gratis; en landning, högst 60 e/s, kostar alltså inget. Orsaken är `WALL` eller `BODY`.
- **Dödliga väggar** gäller om banan eller regeluppsättningen säger det (FX_R02.09). Då förstörs ett skepp som rör en vägg, hur långsamt det än är, också när det vilar mot den. Skadefaktorn spelar ingen roll där. Kroppar är inte väggar.
- **Skepp som krockar** studsar efter rörelsemängd och massa, med `ship.restitution` (0,5) som studstal, så att det tunga rubbas mindre än det lätta (FX_R04.20, FX_R05.12). Krocken söks längs båda skeppens vägar i steget, så två snabba skepp kan inte passera genom varandra. De flyttas tillbaka till där de rörde varandra, utom när en studs mot en vägg i samma steg gör den platsen osäker.
- Båda skadas lika av krockens rörelseenergi, ½ μ v² där μ är den reducerade massan, räknad i tusental: det som går över `damage.shipThreshold` (20) gånger `damage.shipFactor` (0,3). Två jagare som möts i 80 e/s klarar sig utan skada; i 300 e/s förlorar de var sin halv sköld och lite skrov. Var och en bokförs som skadad av den andra. Händelsen `ShipsCollided` säger vilka, var och hur hårt.
- Fria föremål krockar ännu inte med skepp eller med varandra; det hör till W4.

### Händelser och vyn

- Nya händelser: `Fired` (vem, vilket vapen, var), `Damaged` (vem, av vem, vad, hur mycket sköld och skrov, var) och `Destroyed` (vem, av vem, vad, var). Orsaken är `SHOT`, `WALL`, `BODY` eller `SHIP`. Det är grunden för bokföringen av träffar, skott och nedskjutningar (FX_R06.09).
- `WorldView` har fått `status(plats)` (skrov, sköld, energi, bränsle, förstört, lag), `shotCount()` och `shot(i)`. Ordningen på skotten kan ändras mellan stegen.
- Flyglabbets skepp har inga resurser och inga vapen; labbets regler har ingen skada.

### Avstämningsformat 3

- Nytt i version 3: `weapon.selfHitDelay` (0,5 s), `damage.wallThreshold`, `damage.wallFactor`, `damage.shipThreshold`, `damage.shipFactor`, `ship.restitution`, och `respawn.delay` (2 s), `respawn.invulnerable` (2 s), `afterburner.factor` (2), `afterburner.time` (0,5 s), `afterburner.fuelRate` (20 per sekund).
- **Återuppståndelsens och efterbrännarens värden lades in i samma commit som skadan, före den kod som använder dem**, så att flyglabbets panel, och med den referensbilden `lab-screen.png`, bara ändras och granskas en gång i W3. De får verkan i de två närmaste skivorna. Version 3 av avstämningsformatet **växer medan W3 byggs** och är fast från W3-grinden: varje skiva som behöver ett nytt värde lägger det i `TuningV2ToV3` och i den medföljande filen i samma commit. En fil i version 2 ligger bland testerna.
- Tillståndssumman omfattar alla avstämningsvärden, så summan för `DeterminismTest` är ny (`0x2fb10693ff330655`), och labbets summa efter två minuter är ny. Skeppets rörelser i labbet är oförändrade.
- Panelen har 48 rader. Testerna av panelens fönster räknar inte längre med ett fast antal rader där det går att undvika, och testet av riktningsringen väljer raden innan skeppet lyfter, så att tiden det tar inte ändrar var skeppet är.
