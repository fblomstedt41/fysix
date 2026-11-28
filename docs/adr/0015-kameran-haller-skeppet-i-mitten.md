# 0015 Kameran håller skeppet i mitten

**Status:** gäller. 2026-11-28. Beställarens beslut. Ersätter det 0011 säger om kamerans förskjutning och dess tak.

## Sammanhang

FX_R08.01 sade att kameran ska förskjutas i färdriktningen i proportion till farten. Byggaren lade till ett tak på förskjutningen, så att skeppet inte lämnade bilden, och frågade beställaren om det (grindrapporten för W1, fråga 15 a). Beställaren svarade i chatten 2026-11-28 med ett annat beteende:

> "Om man är i en "rymd" som skeppet kan förflytta sig inom så ska skeppet alltid vara centrerat. Om man kommer mot en "kant" där skeppet inte kan åka igenom så kan man "frysa" kanten i ytterkant av skärmen och skeppet kan åka mot skärmen, om man åker åt andra hållet så appliceras "centreringen"."

## Beslut

- **Skeppet står alltid mitt i bilden.** Ingen förskjutning framåt.
- **Vid banans ytterkant stannar bilden.** Kanten ligger då längs skärmens kant, inget utanför banan visas, och skeppet rör sig ut från mitten mot kanten. På väg därifrån står skeppet i mitten igen så snart bilden får plats. Det gäller varje axel för sig.
- Är banan mindre än bilden på en axel visas banan mitt i bilden på den axeln.
- "Kant där skeppet inte kan åka igenom" är tolkat som banans ytterkant. Väggar inne i banan stoppar inte bilden; det vore ett annat beteende och får i så fall sägas särskilt.

**Kraven.** FX_R08.01 är struket, eftersom ett krav-ID inte byter betydelse. Det nya kravet är FX_R08.18, med beställarens beteende. Avstämningsvärdena `camera.lookAhead` och `camera.lookAheadLimit` är borttagna; panelen har 18 rader.

## Följder

- Vid hög fart ser man lika långt framåt som bakåt. Det som ska ge överblick i fart är den automatiska zoomen i W2 (FX_R08.02–08.09), inte en förskjutning.
- De tre referensbilderna för flyglabbet ändras, eftersom skeppet nu står i mitten och den utzoomade bilden stannar vid banans kant. De byts i en egen commit efter `bildgranskare`.
- Frågan om hur bilden ska stanna när zoomen ändras nära en kant (bilden kan då behöva flytta sig i sidled) kommer med den automatiska zoomen i W2.
