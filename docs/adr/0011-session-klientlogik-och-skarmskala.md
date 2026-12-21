# 0011 Matchslinga, repris, klientlogik och skärmskala

**Status:** gäller som utkast; `session.api` fryses vid grinden för W1, `clientcore.api` vid grinden för W2. 2026-11-28. Bygger på 0002, 0003 och 0010.

## Sammanhang

W1 ska gå att flyga. Det kräver en slinga som driver simuleringen i fast takt, något som gör tangenter till reglage, en kamera, motorstoft, och något som ritar. Planen lade logiken i två rena moduler, `session` och `client-core`, och lät `client-gdx` bara rita.

## Beslut

**`session.api`.**

- `Match` äger takten. `advance(sekunder, mottagare)` tar så många steg som den gångna tiden räcker till, högst åtta per anrop; tid utöver det kastas, så att ett hack inte ger en lavin av steg. `alpha()` säger hur långt in i nästa steg verklig tid har kommit, för utjämnad ritning.
- `InputSource` lämnar ett `PlayerInput` per steg. Människa, repris och senare bot och fjärrspelare är alla indatakällor; matchen vet inte vilken sort den har.
- Kommandon lämnas med `submit` och går in i nästa steg, aldrig mitt i ett.
- En repris (`Replay`) är huvud, indata per steg och sluttillståndets summa. Huvudet (`ReplayHeader`) bär programversion, kontrollsumma för banan, kontrollsumma för datafilerna och antal spelare; `requireMatches` vägrar spela upp när något av dem skiljer. `Playback.run` vägrar också en inspelning som inte leder till sin egen slutsumma.
- Reprisfilen är text, inte JSON: flyttal skrivs hexadecimalt så att varje bit kommer tillbaka, och "ingen riktning" skrivs ut uttryckligen (0010).
- `session` lyder under samma determinismregler som `sim` och `format`: en repris ska ge exakt samma förlopp.

**`clientcore.api`.** Allt som avgör *vad* som visas, utan att rita:

- `Camera` och `CameraState`: var kameran tittar. `SceneBuilder` gör världen till en `DrawList` (linjer, cirklar, punkter i ritordning, i skärmens bildpunkter); `client-gdx` ritar listan utan att ta några egna beslut.
- Lägen räknas relativt kameran i dubbel precision och smalnas av till enkel först därefter (FX_R18.24).
- `Particles` (motorstoft) och `Starfield` läser `WorldView` och kan inte ändra simuleringen (FX_R05.15).
- `Controls` gör hållna tangenter till reglage och engångstryck; `TuningPanel` och `LabHud` är reglagepanelen och mätvärdena som data och text.
- `Palette` är de åtta grundfärgerna.
- `FrameContext` och `Ring` flyttade hit från `client-gdx`, som 0007 förutsåg.
- `client-core` får använda `Math` och egen ordning: det den räknar visas bara. Den får däremot inte läsa klockan eller slumpa utan frö. Tid och frö kommer från den som anropar, så att en scen kan byggas om exakt i ett test.

**Skärmskala.** Specifikationen säger att 1 e är en bildpunkt vid zoom 1,0. Det preciseras: *på en skärm som är 720 bildpunkter hög*. På en högre skärm ritas allt större i samma mån (`Camera.screenScale`), så att varje skärm visar samma del av världen. Linjer, stjärnor och text växer med skärmen. Utan detta blev skeppet hälften så stort på en skärm med dubbel täthet.

Linjer bredare än en bildpunkt ritas som fyllda remsor; grafikdrivrutinens egen linjebredd går inte att lita på över en bildpunkt.

**Kamerans förskjutning har ett tak.** FX_R08.01 säger att kameran förskjuts i färdriktningen i proportion till farten. Med fast zoom skulle skeppet lämna bilden vid hög fart. Förskjutningen är därför proportionell upp till en andel av skärmens halva höjd (`camera.lookAheadLimit`, startvärde 0,5) och därefter konstant. Den automatiska zoomen i W2 tar över uppgiften att visa mer vid hög fart.

**Startvärdet för zoom är 2,0** i flyglabbet, så att skeppet (12 e långt) blir ungefär 24 bildpunkter på referensskärmen. Värdet ligger i `tuning.json` och går att ändra i panelen medan man flyger; beställaren avgör vid provflygningen.

**Arkitekturtesterna läser nu också libGDX-modulerna**, som klassfiler ur deras byggkataloger, så att `archtest` själv förblir fri från libGDX. Fyra regler gäller därmed hela spelet: ingen modul utanför `sim` når `sim.internal`; ingen skriver direkt till konsolen eller skriver ut ett undantag i stället för att logga (FX_R18.10); ingen använder nätverket (FX_R19.07, till och med W9); `sim` bygger bara på Java och spelets egen kod (FX_R18.04).

**Loggning** går genom `System.Logger`, det loggränssnitt som följer med Java. Det räcker tills något behöver mer; ett tyngre bibliotek läggs inte in i förväg.

## Följder

- `Keys` i `desktop` läser tangenterna med fasta val. Valbara tangenter (`InputMapper`) kommer i W3.
- Felskärmen i flyglabbet visar fil och fel och väntar på Esc. "Tillbaka till menyn" (FX_R07.10, FX_R19.06) kan uppfyllas först när det finns en meny, i W3.
- Tomma `catch`-block stoppas av Error Prone vid kompilering, inte av arkitekturtesterna.
- Flyglabbets text ritas med libGDX inbyggda typsnitt, som saknar upphöjd tvåa; "e/s²" skrivs "e/s2" tills spelet får ett eget typsnitt i W3.
