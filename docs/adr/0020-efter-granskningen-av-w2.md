# 0020 Efter granskningen av W2

**Status:** gäller. 2026-11-29. Ändrar 0006 punkt 2 och 0014 (toleransen för flyglabbets referensbilder), 0016 (landning) och 0017 (zoomens fart). Skjuter upp frysningen av `DrawList` och `RenderStage` från W2- till W3-grinden.

## Sammanhang

Fem granskare gick igenom W2 i commit `1974bc3` (rapporterna i `docs/waves/W2/`). Ett hinder fanns: tre referensjämförelser föll, eftersom kameran och panelen ändrats. Därtill sexton brister. Här är besluten bakom rättningarna.

## Beslut

### Avstämningsfilen får version 2

Vågen lade till nitton värden utan versionsbyte, så en fil från W1 vägrades (`arkitekturvakt` B2). Avstämningsformatet har nu version 2. `TuningV1ToV2` lägger till de nya värdena med de värden spelet levereras med; det den gamla filen har behålls. Exempelfilen i version 1 (filen som den var vid W1-grinden) ligger bland testerna, och bildprovets frysta data är återställda till sina filer från W1 och läses genom versionsbytet.

`camera.zoom` bytte betydelse i W2, från zoomen själv till spelarens faktor ovanpå den automatiska zoomen. Talet förs över oförändrat.

### Värden som spelet inte har någon mening för stoppas vid inläsning

- Klientens värden får inte vara negativa, och de som är längder, tider eller storlekar måste vara större än noll (`ClientTuning.problem`). Ett sådant fel stoppar labbet med filens och värdets namn. Panelen kan inte heller ge ett sådant värde.
- En kropps räckvidd får vara högst 100 000 e.
- Namn som börjar på `nr-` är förbehållna föremål som skapas under spelet.
- En bana i version 1 får inte ha fältet `slingBonus`, och `Formats.writeLevel` skriver bara den aktuella versionen.
- Ett fel när en bild byggs stoppar labbet som andra fel, i stället för att avsluta programmet.

### Landning (ändrar 0016)

- **Farten längs ytan räknas också.** Ett skepp landar bara när det glider längs ytan i högst `landing.maxSlide` (20 e/s) efter friktionen, mätt mot ytan. Förut tvärstannade ett skepp som gled i 400 e/s med lite fart mot golvet (`flyglabb-domare` B1, `kravrevisor` B1).
- **Ett landat skepp släpper taget när en vägg eller en annan kropp når platsen där det sitter**, och flyttas sedan som allt annat: undan längs väggen, eller krossat. Förut gick en måne rakt igenom ett skepp som satt på en mur (`flyglabb-domare` B2).
- Att ett skepp är krossat ingår nu i tillståndssumman.

### Kamera och skärm

- **All fart syns i zoomen** (ändrar 0017). Sträckan skeppet hinner på `camera.speedSeconds` (0,3 s) läggs till vyn. Förut tog farten bara över när den krävde mer än den öppna vyn, och med de levererade värdena hände det först över 960 e/s (`kravrevisor` B3).
- **Kameran går närmare:** närmast 160 e och i öppen rymd 300 e från bildens mitt till kanten (förut 240 och 480). Skeppet var 6–8 bildpunkter i de flesta lägen, och beställaren zoomade själv in under sin provflygning.
- **Reglagepanelen visar högst 24 rader**, de kring den valda, med en rad om hur många fler som finns ovanför och nedanför. Med 37 värden nådde panelen förut ut ur bilden (`bildgranskare` B1).
- **Slungbonusen sägs i ord** i fyra sekunder ("SLUNGA +62 e/s (jätten)"), och mätraden säger LANDAT när skeppet har landat. Knuffen var annars bara ett hopp i fartsiffran (`spelprovsledare`).
- **Banan har en trång gång**, 140 e bred, till vänster om startplaneten, så att kameran i en trång passage går att pröva.

### Bilder

- **Toleransen för flyglabbets referensbilder är 0,005 %** (46 bildpunkter). Med 0,02 % märktes inte att ringen och skeppet försvann ur den utzoomade bilden, eller att skeppet flyttades en bildpunkt (`bildgranskare` B4).
- `lab-start.png`, det spelaren först ser, blir också referensbild.
- Sandlådans bildtester jämför nu samma ögonblick: bilden före och efter att föremålet ställs ut, och explosionen med och utan front. De gamla testerna gick igenom utan föremål och utan front (`bildgranskare` B2, B3).

### Referensbilder och referenssummor i arbetet

- **Referensbilder** som en ändring gör ogiltiga granskas direkt efter den commit som ändrar dem och byts i nästa commit. Under W2 låg de efter i fem commits, och under den tiden skyddade de ingenting (`kravrevisor`).
- **Tillståndssummans referensvärde** i `DeterminismTest` är ett tal i ett test, inte en referensfil, och uppdateras i samma commit som den ändring av fysiken som ändrar det. Tabellraden i `CLAUDE.md` om egen `golden`-commit gäller referensfiler (`arkitekturvakt` N2).

### Frysningen av `DrawList` och `RenderStage` skjuts upp till W3

Planen fryser dem vid W2-grinden. Båda granskarna som bedömt det säger att formen håller men att fyra saker måste avgöras först, och alla fyra hör till W3:s spelare:

1. **Färger för spelare och lag.** `Palette` har åtta roller och ingen färg kvar till spelare två, fast FX_R14.19 tillåter högst åtta grundfärger.
2. **Linjebredd per form**, det billigaste sättet att skilja spelare åt när skeppen är små.
3. **Fylld polygon**, så att skrovet inte är genomskinligt.
4. **Ett lager som inte förvrängs**, för flyghjälpen och annat som hör till gränssnittet (FX_R14.03).

`DrawList`, `RenderStage` och `FrameContext` står kvar som utkast till W3-grinden.

### Det första som görs i W3

`World` har fördubblats under W2 och bär tio saker; banprognosen är en andra kopia av steget. `LabSession` delades inte som 0014 lovade. Båda delas i W3:s första commit, innan vapen, sköld och fler skepp läggs till (`arkitekturvakt` B4).

## Följder

- Tillståndssummans referensvärde är nytt.
- Panelen har 37 rader; den levererade avstämningsfilen har version 2.
- Byggaren har lagt till ett villkor i slungbonusen som inte står i FX_R04.14: ett skepp som rör kroppen under passagen får ingen bonus. Det läggs fram för beställaren med de övriga preciseringarna i W2:s grindrapport.

## Genomfört i W3

Delningen blev två commits i stället för en, utan ändrat beteende och med samma tillståndssummor och referensbilder:

- `3ba01aa` delar `World` i skeppen, de fria föremålen, landningen, slungpassagerna, sandlådan, banprognosen, fartgränserna och tillståndssumman. Banprognosen och steget delar nu fartgränserna i `SpeedLimits` i stället för att räkna dem var för sig.
- Nästa commit delar `LabSession` i filläsningen (`LabFiles`), avstämningsvärdena med panelen och zoomen (`LabTuning`), explosionernas vågfronter (`Blasts`) och sandlådans kommandon (`SandboxActions`), alla i `clientcore.internal`. `LabSession`s publika gränssnitt är oförändrat.
