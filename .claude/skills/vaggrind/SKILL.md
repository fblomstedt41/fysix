---
name: vaggrind
description: Kör grinden för en våg i nya Fysix. Kör hela testsviten, anropar granskningsagenterna och sammanställer grindrapporten. Använd när en våg bedöms vara klar, till exempel "/vaggrind W1".
---

# Våggrind

En våg är klar först när grinden är passerad. Argumentet är vågens namn, till exempel `W1`.

## Steg

1. **Arbetsträdet ska vara rent.** `git status --short` ska vara tomt. Annars stopp.
2. **Kör grindsviten:** `./gradlew check`. Från W1 även `./gradlew labb`, från W3 `./gradlew soak`, från W4 `./gradlew perf`. Skärmen måste vara vaken för bildtesterna. Fallerar något: stopp, rätta, börja om.
3. **Kontrollera kravmatrisen.** Läs `docs/krav/matris.md`. Varje krav med prioritet Ska i vågen ska ha status klar. Lista dem som inte har det.
4. **Anropa granskningsagenterna**, var och en med vågens namn. De kan köras samtidigt:
   - alltid: `arkitekturvakt`, `kravrevisor`, `bildgranskare`, `spelprovsledare` (förbereder protokollet);
   - från W1: `flyglabb-domare`;
   - från W3: `telemetrianalytiker`;
   - från W5: `ban-och-uppdragskritiker`.
5. **Läs rapporterna** under `docs/waves/<våg>/`. Varje Hinder ska rättas och den agenten köras om. Brister ska rättas eller föras upp som öppna punkter med beställarens godkännande.
6. **Skriv grindrapporten** `docs/waves/<våg>/grindrapport.md`:
   - datum, commit, och utfallet av varje svit med antal tester;
   - läget i kravmatrisen för vågen;
   - varje agents omdöme i en rad, med länk till rapporten;
   - öppna punkter;
   - den mänskliga kontrollen: vad som ska provas (ur spelprovsprotokollet) och en rad för beställarens underskrift och datum.
7. **Uppdatera** avsnittet "Det här fungerar" i `README.md`. Skriv bara det som grindsviten eller en människa har visat.
8. **Vänta på beställaren.** Grinden är passerad när den mänskliga kontrollen är underskriven i grindrapporten. Sätt då taggen `wave-<N>` och låt `spelprovsledare` göra om anteckningarna till resultat.

## Regler

- Påstå aldrig att grinden är passerad utan underskrift.
- Hoppa inte över en agent för att spara tid. En agent som inte kunde köras redovisas som en öppen punkt med skälet.
- Det som inte kunde verifieras ska stå i rapporten, inte utelämnas.
