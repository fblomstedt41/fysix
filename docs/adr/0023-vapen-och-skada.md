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

### Händelser och vyn

- Nya händelser: `Fired` (vem, vilket vapen, var), `Damaged` (vem, av vem, vad, hur mycket sköld och skrov, var) och `Destroyed` (vem, av vem, vad, var). Orsaken är i dag bara `SHOT`; väggar, kroppar och krockar mellan skepp läggs till när de ger skada. Det är grunden för bokföringen av träffar, skott och nedskjutningar (FX_R06.09).
- `WorldView` har fått `status(plats)` (skrov, sköld, energi, bränsle, förstört, lag), `shotCount()` och `shot(i)`. Ordningen på skotten kan ändras mellan stegen.
- Flyglabbets skepp har inga resurser och inga vapen; labbets regler har ingen skada.

### Avstämningsformat 3

- `weapon.selfHitDelay` (0,5 s) är nytt. Version 3 av avstämningsformatet **växer medan W3 byggs** och är fast från W3-grinden: varje skiva som behöver ett nytt värde lägger det i `TuningV2ToV3` och i den medföljande filen i samma commit. En fil i version 2 ligger bland testerna.
- Tillståndssumman omfattar alla avstämningsvärden, så summan för `DeterminismTest` är ny (`0x8e9351013dd6bd40`), och labbets summa efter två minuter är ny. Skeppens och skottens rörelser i labbet är oförändrade.
