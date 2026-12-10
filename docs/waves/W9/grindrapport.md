# W9 gate report

**Not written yet.** W9's gate has not been run. This file exists so that requirements waiting for W9's human check can point to it (`manuell:` in `docs/krav/krav.yaml`); the gate report proper is written here at the gate (`/vaggrind W9`). Written in English at the customer's request.

## The human check "Ljud och känsla": what it must answer

The plan's human check for W9 is "Ljud och känsla. Paketet går på en annan dator. Uppdraget "Flykten" ser ut och känns som tänkt." Part D (`docs/adr/0101`) leaves these questions to it. The builders cannot hear; the tests show which sound plays, when, how loud and how high, nothing more. Each requirement below is `pågår` until the customer has answered and signed here.

- **FX_R15.04, the gravity tone.** Is the tone heard near a planet, on the speakers the game is played on, and does it grow with the pull? Is it felt, or does it drone?
- **FX_R15.05, a passing wave.** Is the thump heard when a pressure wave passes the camera? Does the rest of the sound going lower and deeper for a moment feel like a wave passing, and not like a fault?
- **FX_R15.06, the music.** Do the three pieces (Drift, Orbit, Pursuit) sound like music worth hearing? Does each piece's calm, tension and battle layer sound calm, tense and like battle, and do the layers sit together as they come in? Do they come in at the right moments (an enemy within 900 e, a fight within 700 e)?
- **FX_R14.15, the sound half.** Is the rising tone of a sling and of speed over the soft limit welcome, or tiring?
- **FX_R14.15, the visual half** (part C2, `docs/adr/0105`). Are the speed lines of a sling and of speed over the soft limit seen, and do they read as speed?

The values are in `assets/data/audio.json` and the parameter files under `assets/sounds/` and `assets/music/`; `./gradlew sounds` remakes the files after a change.

## The look of part C2: what only a person can judge

Part C2 (`docs/adr/0105`) draws star dust, a background grid, bent starlight, speed lines and particles at walls and bodies, and slows a one-player match at a huge explosion. The tests show where each thing is drawn and how it moves; whether it looks and feels right in motion only a person can say.

- **FX_R14.10, the bending grid.** Does the grid make gravity seen, near a planet and as a wave passes? Is it too busy, or too faint, in style B's colours and through the glow? (It is `pågår` for this question.)
- Do the star dust, the speed lines and the particles bouncing off walls read as intended in play, and is any of it tiring?
- **FX_R14.11, bent starlight.** Is the starlight bending round a heavy body noticed at all in play, and does it read as light bent by gravity, or as a fault in the picture?
- **FX_R14.18, the slowdown: the builder's reading, to be confirmed.** The builder reads "enspelarläge" as one person at the screen, with bots allowed to play, and turns the slowdown off with "Färre blixtar", as the shake is. Is that the meaning you intended? Question: "Should the short slowdown at a huge explosion happen whenever one person plays (also against bots), and never with fewer flashes?"
- **FX_R14.18, how it feels.** Does the moment of slowdown at a huge explosion (0.35 of the speed, back to full over 0.6 s) feel like weight, or like the game stuttering?

## Signatures

None yet.
