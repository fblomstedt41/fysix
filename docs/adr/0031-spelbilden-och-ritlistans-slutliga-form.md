# 0031 Spelbilden, och ritlistans slutliga form

**Status:** gäller. 2026-11-30. Våg W3. Avgör det `docs/adr/0020` sköt till W3 inför frysningen av `DrawList`, `RenderStage` och `FrameContext`.

## Sammanhang

En duell visar två till fyra skepp, deras skott, och en HUD per spelare (FX_R16.01). En gemensam kamera ska rama in alla, och bilden delas när minsta zoom inte räcker eller när spelaren valt delad skärm (FX_R08.12). Spelare och lag ska skiljas åt med både färg och form, med högst åtta grundfärger (FX_R14.19). Planen sköt fyra frågor om ritlistan till W3: färger för spelare och lag, linjebredd per form, fylld polygon och ett lager som inte förvrängs.

## Beslut

### Spelarna

- **Färger:** spelare 1 grön (`SHIP`), 2 gul (`FLAME`), 3 vit (`LIGHT`), 4 orange (`EMBER`). Inga nya färger; de åtta räcker.
- **Form:** varje skepp bär ett märke: spelare 1 inget, 2 en fylld prick i mitten, 3 ett tvärstreck, 4 en svans bakåt. Märket ritas i samma storlek som skrovet, också när skrovet förstoras för att inte bli mindre än sex bildpunkter.
- Ett skepp för litet för att läsas får en ring och en pil i nosens riktning i spelarens färg, som i flyglabbet (FX_R08.10).
- Skott ritas som prickar i skyttens färg. Ett förstört skepp ritas inte; där det var kastas gnistor ut och en vågfront går ut 500 e. Ett skyddat skepp blinkar fem gånger per sekund.
- **Lag** finns inte förrän W8. Då får ett lag färgen hos sin första spelare, och märkena skiljer spelarna inom laget.

### Kameran och rutorna

- **Delad kamera** när alla skepp ryms: den tittar på mitten av skeppen i spel och visar det största av spelarnas egna vyer och skeppens spridning med 20 % marginal. Den stannar vid banans kant som skeppets kamera gör.
- **Delad skärm** när den gemensamma vyn skulle behöva mer än den största vyn, `camera.maxView` (2 400 e). Rutorna går ihop först när vyn är under 80 % av den, så att bilden inte växlar fram och tillbaka vid gränsen. Två spelare får var sin halva sida vid sida; tre och fyra får var sin fjärdedel. Med delad skärm i inställningarna delas bilden från början.
- Varje spelare har sin egen automatiska zoom och sin egen zoomfaktor. Zoomtangenterna ändrar faktorn (en fördubbling på 0,6 s); att hålla tangenten för full utzoomning visar den största vyn (FX_R08.11).
- **Utan automatisk zoom**, i Klassisk eller om spelaren stängt av den, är skalan fast: 600 e från mitten till överkanten, dubbla den öppna vyn i avstämningsvärdena.
- **Medan en spelare skjuter** tar dess zoom halva steget mot det den annars skulle ta, bildruta för bildruta (FX_R08.16).
- **Banprognosen** ritas för människornas skepp i deras färg, när både regeluppsättningen och inställningarna tillåter den; aldrig för botar.

### HUD

- En ruta text per spelare i spelarens färg: namn, skrov och sköld, energi och bränsle, fart och vapen, liv och mål ("sista skepp kvar"). Ett förstört skepp visar tid kvar till återkomst eller "Ute"; ett skyddat skepp hur länge skyddet varar.
- Med en ruta ligger spelarnas HUD i var sitt hörn; med delad skärm ligger varje spelares i dess egen ruta.

### Ritlistans slutliga form (frysning vid W3-grinden)

- **Linjebredd per form behövs inte.** Märkena skiljer spelarna när skeppen är små; linjebredden är en för hela listan, som nu.
- **Fylld polygon behövs inte.** Stilen är linjegrafik (FX_R14.19); det som fylls är skivor (kroppar, prickar).
- **Lagret som inte förvrängs är gränssnittet**, som ritas efter förvrängningen. HUD och menyer hör dit. Banprognosen och flyghjälpens pilar ritas i världen och böjs med den, eftersom de visar vägar i världen (FX_R14.03).
- `DrawList`, `RenderStage` och `FrameContext` fryses alltså i den form de har.
