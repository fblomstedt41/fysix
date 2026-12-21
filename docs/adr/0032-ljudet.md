# 0032 Ljudet

**Status:** gäller. 2026-11-30. Våg W3. `AudioPort` fryses vid W3-grinden; nytt filformat för ljudens parametrar.

## Sammanhang

Kapitel 15 kräver en motor som följer gasen och är spelets djupaste ljud (FX_R15.01), ett eget ljud för varje händelse (FX_R15.02), placering i sidled och dämpning med avståndet (FX_R15.03), egna volymer för effekter, musik och gränssnitt (FX_R15.07), minst 32 samtidiga ljud med förtur (FX_R15.08), loggade ljudfel (FX_R15.09), ljud som filer (FX_R15.10) skapade ur parameterfiler (FX_R15.11), och en förteckning över materialet (FX_R15.12). libGDX har ingen förtur mellan ljud (`docs/adr/0001`), så den byggs själv.

## Beslut

### Ljuden och filerna

- Varje ljud har en parameterfil, `assets/sounds/<id>.json` (`SoundDef`, format 1): slag (effekt, gränssnitt, musik), förtur 1–10, vågform (sinus, fyrkant, sågtand, brus), ton i början och i slutet, inblandat brus, ADSR-kurva, längd, styrka och om det upprepas.
- `./gradlew sounds` gör `assets/sounds/<id>.wav` ur parameterfilen: 16 bit mono, 22 050 Hz. Syntesen använder bara `StrictMath` och ett eget frö per ljud, så samma parametrar ger samma bytes överallt. Ett test fallerar om en ljudfil inte är det dess parametrar ger.
- W3 har fjorton ljud: motor, skott, sköldträff, skrovträff, kontakt med vägg eller kropp, krock mellan skepp, explosion, landning, återkomst, varning för lågt skrov, varning för lite bränsle, och tre gränssnittsljud. Plock, tankning, målsökning, explosioner i fler storlekar och musik kommer med det de hör till. Motorn går på 55 Hz; inget annat ljud går så lågt.
- `docs/material.md` förtecknar varje fil under `assets/` med källa och licens; ett test fallerar om en fil saknas där.

### Ljudstyrningen

- `AudioPort` (`clientcore.api`) är gränssnittet mot fönsterprogrammets ljudsystem: spela (med styrka, tonhöjd, sidled och upprepning), ändra och stoppa. Porten laddar alla ljud när den skapas.
- `AudioDirector` (`internal`) bestämmer vad som hörs. Händelserna ger sina ljud; ett skepp som slår i något under 20 e/s hörs inte.
- **Motorn:** en per skepp i spel, hela tiden: styrka 0,25 + 0,75 × gas, tonhöjd 0,8 + 0,5 × gas, och 0,3 till medan en efterbrännare brinner. Den tystnar när skeppet förstörs.
- **Placering:** ljudet hörs från den närmaste kameran: fullt inom dess bild, avtagande till inget vid tre gånger så långt; i sidled efter hur långt åt sidan i bilden det är.
- **Volym:** ljudets egen styrka gånger volymen för allt och för dess slag. Ett ljud som inte skulle höras tar ingen röst.
- **Förtur:** högst 32 röster. När alla är tagna får ett viktigare ljud den minst viktiga röstens plats; ett ljud som inte är viktigare än någon spelande tappas. Fönsterprogrammet har 48 källor, så att porten aldrig är den som säger nej.
- **Varningar:** när skrovet går under 30 eller bränslet under 20 hörs varningen en gång, och igen först när värdet har varit över gränsen.
- **Fel:** ett fel från porten loggas som fel, en gång per ljud, och spelet går vidare.
- Pausen och matchens slut stoppar alla ljud; menyerna ger sina gränssnittsljud.
