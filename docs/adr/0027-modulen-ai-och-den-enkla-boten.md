# 0027 Modulen ai och den enkla boten

**Status:** gäller. 2026-11-30. Våg W3. Ny modul.

## Sammanhang

W3 ska ha en enkel datorstyrd motståndare i Duell (FX_R12.13) som styrs genom samma indata som en spelare och lyder samma fysik (FX_R12.01), och som inte skjuter på ett skepp med osårbarhet efter återuppståndelse (FX_R12.10). Planen lägger botarna i en egen modul, `ai`, som bara läser världen och lämnar reglage.

## Beslut

- **`ai` beror bara på `sim`** och ser bara `sim.api`. En bot är ett `Bot`: `decide(vy, plats)` ger ett `PlayerInput`. Den kan alltså inte göra något som en spelare inte kan, och dess skepp lyder samma fysik.
- `session` beror på `ai` och har `BotInput`, som gör en bot till indatakälla för en spelarplats. Det som spelas in är botens reglage, så en repris av en match med botar spelas upp utan botarna.
- **Botarna är deterministiska**, som simuleringen: `StrictMath`, ingen klocka, ingen ofröad slump. `archtest` vaktar `ai` med samma regler som `sim`, `format` och `session`. En bot som tillfrågas en gång per steg från första steget, som en indatakälla gör, ger samma reglage för samma förlopp, vilket gör långkörningar av botmatcher upprepningsbara. (Före `docs/adr/0028` gav samma värld samma reglage; sedan dess minns boten sin plan mellan stegen.)
- **Den enkla boten** (`Bots.simple(mynningsfart)`):
  - **Säkerheten först.** Den räknar ut banan skeppet skulle följa med motorn av, 1,5 s framåt. Slutar banan på en kropp, kommer den närmare än 40 e utöver skeppets radie till en vägg eller till fältets kant, eller går in i en vägg, vänder boten nosen bort från faran och gasar.
  - **Annars jagar den** närmaste skepp i spel av ett annat lag. Den siktar med förhåll för skottets flygtid, mätt mot sin egen rörelse eftersom skottet ärver den; gravitationen på skottet räknas inte. Den gasar mot målet när det är längre bort än 600 e och den inte redan närmar sig fortare än 150 e/s.
  - **Den skjuter** när nosen ligger inom 0,08 radianer från siktet, målet är närmare än 1 000 e, ingen vägg står i vägen och målet inte är skyddat efter återuppståndelse.
- Svårighetsgrader, prioriteter och vägval kommer i W6.
