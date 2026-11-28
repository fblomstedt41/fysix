# 0013 Efter granskningen av W1

**Status:** gäller. 2026-11-28. Ändrar 0010 (när händelser lämnas, friktion), 0011 (klientlogikens paket, vad som fryses) och planens lista över vad som fryses vid W1-grinden.

## Sammanhang

Fem granskare gick igenom W1 (`docs/waves/W1/arkitektur.md`, `krav.md`, `flyglabb.md`, `bilder.md`, `spelprov.md`). Tre av dem fann samma hinder: reglagepanelens översta rad, `ship.mass`, stoppade flyglabbet. Därtill kom brister i simuleringens gränssnitt, i krockmodellen, i reprisen och i testerna. Det här är besluten som rättningarna vilar på.

## Beslut

### Flyglabbets logik ligger i `client-core`

Felet med `ship.mass` satt i fönsterprogrammet, som saknade tester. All logik är flyttad till `clientcore.api.LabSession`: inläsning, reglagepanel, omstart, zoom, felhantering, mätning och inspelning. `desktop` läser tangenter, anropar `frame` och ritar det den får tillbaka. Bildprovet (`RenderProbe`) kör samma `LabSession`, så bildtesterna visar programmets egen kod.

- En avstämningsfil ska innehålla exakt de värden spelet använder. Ett okänt namn eller ett saknat värde stoppar labbet med filens namn och värdets namn. Simuleringen talar om vilka namn den använder (`Simulations.tuningNames()`).
- Ett fel stoppar labbet, loggas en gång och visas tills spelaren trycker R, som börjar om med filens värden. Kunde labbet inte ens starta hjälper inte R.
- Engångstryck tas alltid emot, även när de saknar verkan, så att de inte utförs senare.
- Panelens steg är fem procent upp eller ned. Ett värde kan därför aldrig bli noll eller byta tecken genom panelen.
- Varje flygning spelas in. `./gradlew run` sparar inspelningen och de värden som gällde när flygningen tog slut i `flygningar/` (utanför git). En flygning som börjar med ändrade värden skapas ändå ur filens värden och får ändringarna som kommandon i första steget, så att inspelningen ensam återger den.
- Zoom har egna tangenter (Z och X), och helskärm ligger på F utöver F11, som systemet ofta tar.

`client-core` har nu ett `internal`-paket. Publikt är det `client-gdx` och `desktop` behöver: `LabSession`, `Controls`, `Control`, `DrawList`, `Palette`, `FrameContext`, `Ring`.

### Simuleringens gränssnitt

| Fråga | Beslut |
|---|---|
| När lämnas händelser? | **Efter** steget, i den ordning de inträffade (ändrar 0010). Världen står då vid nästa steg, och händelsen säger i vilket steg den hände. Mottagaren får läsa vyn men kan inte stega: ett sådant anrop ger `IllegalStateException`. Kastar mottagaren står steget kvar och resten av stegets händelser går förlorade. |
| Är vyn simuleringen? | Nej. `view()` lämnar ett eget objekt som inte går att göra om till `Simulation`. |
| Vad täcker `stateHash()`? | Hela tillståndet: stegnummer, frö, avstämningsvärden, skepp, fria föremål. Kroppar på räls är en funktion av stegnumret och banan. |
| Frö? | `Simulations.create(bana, värden, spelare, frö)`. Inget i simuleringen är slumpat än, men fröet är en del av tillståndet och av reprishuvudet från början (FX_R18.09). |
| Vilka värden tas emot? | Bara namn simuleringen använder, och bara tal som inte är negativa. Gravitationsfaktorerna ligger inom 0–2 (FX_R04.06). Annat avvisas innan något ändras, både när simuleringen skapas och i ett kommando. |

### Vad som fryses vid W1-grinden, och vad som inte gör det

Planen frös "simuleringens steg, indata, händelser och vy; banformatets läsare och versionsbyte; indatakälla och reprishuvud". Granskningen visar att en del av det inte håller för frysning än:

| Gränssnitt | Vid W1-grinden |
|---|---|
| `Simulation` (`step`, `view`, `tick`, `stateHash`), `Simulations`, `TickInput`, `PlayerInput`, `EventSink`, `SimConstants` | **fryses** |
| `InputSource`, `ReplayHeader` | **fryses** |
| Banformat version 1 (`LevelDef` med flera), `Formats`, `LevelChecks`, `FormatException` | **fryses** |
| `WorldView`, `ShipState`, `BodyState`, `FreeBodyState` | utkast till W4. Posterna får nya fält i W2 (landat, bränsle) och W3 (sköld, lag), och föremål börjar skapas och försvinna i W4. Att lägga till ett fält sist i en post är tillåtet med en rad i en beslutsnotering; kod utanför `sim` skapar posterna bara i tester. |
| `SimEvent`, `Command` | utkast till W4. `Collided.moverIndex` är ett ordningsnummer, och det slutar betyda något när föremål skapas och försvinner; föremål får en egen identitet då. Nya varianter läggs till som förut. |
| `Match`, `Replay`, `Recorder`, `Playback` | utkast till W3, när boten och menyn blir fler användare. |
| `clientcore.api` | utkast till W2 respektive W3, som förut. |

`Migration` är flyttad till `format.internal`, och Jackson syns inte längre utanför `format`.

### Krockmodellen

- **Friktion** tar från farten längs ytan i proportion till hur hårt föremålet trycks mot den: friktionstalet gånger ändringen av farten tvärs ytan. Förut togs en fast andel vid varje kontakt, vilket gav 120 avdrag i sekunden för ett föremål som låg an och låste det i sidled.
- **Vila är inte krock.** En kontakt vars fart mot ytan inte är större än dubbla det krafterna gav under steget räknas som anliggning: den studsar inte och rapporteras inte.
- **Väggar har sista ordet.** Ett föremål som kläms mellan en kropp i rörelse och en vägg trycks aldrig in i eller genom väggen. Kan det inte glida undan blir det kvar inne i kroppen tills den passerat. Vad klämning betyder för föremålet avgörs av FX_R04.28 i W2.

### Reprisen

- En inspelning som inte går att läsa tillbaka går inte att skapa: namn utan blanksteg, huvudets texter på en rad, steg numrerade från noll utan luckor.
- Allt som är fel i en fil ger `ReplayException`, också värden utanför reglagens gränser och steg i fel ordning.
- Bara steg som simuleringen tagit emot spelas in.
- `Match` lämnar ut vyn, stegnumret och tillståndssumman, inte simuleringen.
- 0011 sade att reprisen är en indatakälla. Det stämmer inte: en repris bär också kommandon och spelas upp av `Playback` direkt mot simuleringen.

### Fysiklabbet

- Passagen förbi slungkroppen räknas med kapitel 21:s energi och simuleras hel. Svängen blir 80° och 38° mot kapitel 21:s cirka 85° och 40°.
- Fartaksprovet mäter marginalen nära kroppen och i fri rymd var för sig, och hur stor andel av passagerna förbi månen som går över gränsen inne i fältet.
- Diagram bryter linjen där värden saknas, och axlarnas ändvärden stämmer vid lika skala.

### Felmeddelanden ur filer

Meddelanden om saknade fält och fel sorts värde skrivs i filens termer ("walls: the field is missing"), inte med JSON-bibliotekets egna ord.

## Följder

- Tillståndssummans referensvärde är nytt (`DeterminismTest`), eftersom summan täcker mer och krockmodellen är ändrad. Inspelningar från före den här ändringen går inte att spela upp; det finns inga sådana utanför testerna.
- Tre saker i kraven är preciserade av byggaren och väntar på beställarens besked i grindrapporten: kamerans förskjutning har ett tak (FX_R08.01), "zoom 1" betyder 720 e på höjden oavsett skärm (kapitel 3), och ett tangenttryck verkar i den bildrutans första steg, inte inom ett steg från själva trycket (FX_R19.03).
- Fartakets formulering i FX_R04.15 behöver beställarens svar före W2: labbet visar att hälften av passagerna förbi månen i 450 e/s går över gränsen redan inne i fältet, och att vinsten över 450 e/s sedan tas tillbaka.
- Flygningar sparas bara när programmet stängs med Esc eller fönstrets knapp, inte om det avbryts utifrån.
