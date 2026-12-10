# W9 gate report

**Not written yet.** W9's gate has not been run. This file exists so that requirements waiting for W9's human check can point to it (`manuell:` in `docs/krav/krav.yaml`); the gate report proper is written here at the gate (`/vaggrind W9`). Written in English at the customer's request.

## The human check "Ljud och känsla": what it must answer

The plan's human check for W9 is "Ljud och känsla. Paketet går på en annan dator. Uppdraget "Flykten" ser ut och känns som tänkt." Part D (`docs/adr/0101`) leaves these questions to it. The builders cannot hear; the tests show which sound plays, when, how loud and how high, nothing more. Each requirement below is `pågår` until the customer has answered and signed here.

- **FX_R15.04, the gravity tone.** Is the tone heard near a planet, on the speakers the game is played on, and does it grow with the pull? Is it felt, or does it drone?
- **FX_R15.05, a passing wave.** Is the thump heard when a pressure wave passes the camera? Does the rest of the sound going lower and deeper for a moment feel like a wave passing, and not like a fault?
- **FX_R15.06, the music.** Do the three pieces (Drift, Orbit, Pursuit) sound like music worth hearing? Does each piece's calm, tension and battle layer sound calm, tense and like battle, and do the layers sit together as they come in? Do they come in at the right moments (an enemy within 900 e, a fight within 700 e)?
- **FX_R14.15, the sound half.** Is the rising tone of a sling and of speed over the soft limit welcome, or tiring?

The values are in `assets/data/audio.json` and the parameter files under `assets/sounds/` and `assets/music/`; `./gradlew sounds` remakes the files after a change.

## The human check "Flykten ser ut och känns som tänkt": what it must answer

Part C1 (`docs/adr/0104`) built Flykten and the world wave. Its tests show that the mission is won by a sling past the star before the wave, that the way round outside the pull and waiting for the wave lose, and that it never locks; not whether it is fair or feels as meant.

- **Time and understanding.** Are ten seconds and the two texts on the board enough for a player who has just read the briefing to see what to do? Does the sling feel like the way out or like a trick? The scripted pilot is out in 7.6 s; the wave comes to the edge at 13.75 s.
- **The chase.** Does a player who is a little late see the wave coming and feel chased by it? Does one who is out before 10 s miss the explosion, and does that matter?
- **Fairness.** Is it fair that the wave destroys a ship it catches inside the system's edge, before the player has seen it?
- **The look.** Do the star's explosion and the wave sweeping the whole level look as meant (part C2's effects)? Is the star's heat near the pass clear enough to avoid?

## Signatures

None yet.
