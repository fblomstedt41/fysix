# 0014 Efter omgranskningen av W1

**Status:** gäller. 2026-11-28. Kompletterar 0013 och ändrar 0006 punkt 2 för flyglabbets bilder.

## Sammanhang

De fem granskarna gick igenom rättningarna i commit `eaad823` (avsnitten "Omgranskning" i rapporterna under `docs/waves/W1/`). Ingen fann något hinder. Sju brister återstod eller var nya; de rättas här. Provflygningens protokoll heter nu `docs/waves/W1/spelprov-protokoll.md` (0013 och de första rapporterna säger `spelprov.md`).

## Beslut

### Det som fryses, i ord

"Fryst" betyder att signaturer och tidpunkter inte ändras. Nya metoder i `Simulation` och `Simulations`, nya kommandon, nya händelser och nya frågor till vyn är tillägg och kräver en rad i en beslutsnotering men inget mer. Efter 0013 har `Simulations` fått `tuningNames()` och `tuningProblem(namn, värde)` på det sättet.

- **Knappar.** `PlayerInput` tar bara emot de knappbitar som finns. En ny knapp är en ny konstant. En okänd bit avvisas, så att indata aldrig bär något som ingen version av spelet gett en mening. Det går inte att skärpa efter frysning; därför görs det nu.
- **Indatakälla.** `InputSource.inputFor` anropas exakt en gång per steg och spelarplats, i stegordning, strax före steget. En inspelning är inte en indatakälla.
- **Frö.** `Replay.requireMatches` jämför inte fröet. Fröet hör till inspelningen, och simuleringen den spelas upp i skapas med det.
- `SceneBuilder` ligger i `clientcore.internal` och fryses inte; i W2 fryses `DrawList` och `RenderStage`.

### Reglagepanelen kan inte stoppa labbet

Femton steg uppåt på en gravitationsfaktor gav ett värde över 2, som simuleringen avvisar, och labbet stannade. Panelen frågar nu simuleringen (`Simulations.tuningProblem`) innan ett värde skickas. Ett värde som skulle avvisas skickas inte, och panelen står kvar på det sista tillåtna.

Panelens steg räknas från värdets utgångsläge: värdet är utgångsvärdet gånger 1,05 upphöjt till antalet steg, med fyra gällande siffror. Lika många steg ned som upp ger därför exakt samma tal tillbaka.

### Krockmodellen, två rättningar till

- **Glidning tappade steg.** Ett föremål som låg an mot en yta hade en fart mot ytan som var noll så när som på avrundning. Det räknades som en ny kontakt gång på gång, och steget tog slut utan förflyttning. På en måne i bana blev föremålet efter och "krockade" när det sköts ikapp. Nu är en fart mot ytan under en miljarddels enhet per sekund ingen kontakt.
- **Klämning.** En kropp som trycker ut ett föremål ur sig flyttar det nu bara fram till första vägg i vägen: utflyttningen är själv en rörelse, och ingen rörelse går genom en vägg. Det föremål som inte får plats blir kvar inne i kroppen tills den passerat. Formuleringen i 0013, att föremålet "aldrig" trycks in i en vägg, höll inte när spalten var smalare än föremålet eller månen mycket snabb; testerna prövar nu de fallen.

Detta undantag från FX_R04.18 (ett klämt föremål kan under en stund ligga inne i en kropp i rörelse) förs till beställaren bland preciseringarna. Vad klämning ska betyda avgörs av FX_R04.28 i W2.

### Inspelning

- Ett steg som simuleringen tagit spelas in också när mottagaren av dess händelser kastar.
- Ett kommando i en fil som simuleringen avvisar ger `ReplayException`.

### Mätning och sparade flygningar

- Rittiden mäts med `FrameTimer` i `client-core`, som har tester; förut låg mätningen i fönsterprogrammet.
- `FlightFiles` ligger i `client-core` och har tester. Fönsterprogrammet ger den bara klockslaget till filnamnen.

### Bilder

- **Referensbilder för flyglabbet.** `lab.png`, `lab-wide.png` och `lab-screen.png` är godkända av `bildgranskare` och läggs in som referenser. De jämförs med högst 8 nivåer per kanal och **högst 0,02 %** avvikande bildpunkter (184 av 921 600), inte 0,2 % som i 0006 punkt 2: med 0,2 % kunde skeppet och alla stjärnor försvinna utan att jämförelsen föll. Tre körningar gav bit för bit samma bilder på den dator där de togs. Faller jämförelsen på en annan dator ska orsaken utredas; gränsen höjs inte.
- **Startvyn** finns nu som provbild (`lab-start.png`, `lab-start-dense.png`, `lab-liftoff.png`), ur en andra fryst uppsättning data: banan och värdena som de var vid W1-grinden. De kontrolleras med påståenden om innehållet och är inga referensbilder.
- Vid mycket låg zoom, där skeppets kontur blir mindre än två bildpunkter, ritas en punkt under konturen så att skeppet går att hitta.

## Följder

- `LabSession` gör mycket för en klass. Den delas före sandlådan i W2.
- Arkitekturreglerna ser inte om en klass i `desktop` börjar anropa simuleringen direkt; det bedömer `arkitekturvakt`.
- Programversionen i inspelningar är den fasta texten `w1-dev` till dess paketeringen i W9 ger en riktig.
- Att flygningar sparas när programmet stängs med Esc är inte prövat i fönstret av byggaren; `FlightFiles` och `LabSession.close` är prövade var för sig.
