# W9 gate report

**Not written yet.** W9's gate has not been run. This file exists so that requirements waiting for W9's human check can point to it (`manuell:` in `docs/krav/krav.yaml`); the gate report proper is written here at the gate (`/vaggrind W9`). Written in English at the customer's request.

## The human check "Ljud och känsla": what it must answer

The plan's human check for W9 is "Ljud och känsla. Paketet går på en annan dator. Uppdraget "Flykten" ser ut och känns som tänkt." Part D (`docs/adr/0101`) leaves these questions to it. The builders cannot hear; the tests show which sound plays, when, how loud and how high, nothing more. Each requirement below is `pågår` until the customer has answered and signed here.

- **FX_R15.04, the gravity tone.** Is the tone heard near a planet, on the speakers the game is played on, and does it grow with the pull? Is it felt, or does it drone?
- **FX_R15.05, a passing wave.** Is the thump heard when a pressure wave passes the camera? Does the rest of the sound going lower and deeper for a moment feel like a wave passing, and not like a fault?
- **FX_R15.06, the music.** Do the three pieces (Drift, Orbit, Pursuit) sound like music worth hearing? Does each piece's calm, tension and battle layer sound calm, tense and like battle, and do the layers sit together as they come in? Do they come in at the right moments (an enemy within 900 e, a fight within 700 e)?
- **FX_R14.15, the sound half.** Is the rising tone of a sling and of speed over the soft limit welcome, or tiring?

The values are in `assets/data/audio.json` and the parameter files under `assets/sounds/` and `assets/music/`; `./gradlew sounds` remakes the files after a change.

## Part E: what only a person can judge, and what still lacks a test

Part E (`docs/adr/0106`) leaves these questions to W9's human check and play test. The tests show the decor's layers, speeds, order, place and strength, the ghost's place, and the looks' lines and colours. They cannot show how any of it looks or feels.

- **Decor, under FX_R14.19 and the play test.** FX_R07.03.18, FX_R07.11 and FX_R11.18 are `klar`: their texts are shown whole by tests (the requirements audit, `w9-reports/krav-del-e.md`, N1). What is left is a question for FX_R14.19, the picture's colours and shapes, which is `pågår`, and for the play test.
  - In a level with decor behind and in front of the field, does the decor read as far behind and near in front as the camera moves?
  - Is it ever taken for a wall, a planet or a ship, at play zoom and under the glow?
  - Does decor in front of the field hide a ship or a shot too much?
  - Are the two tools (keys 8 and 9), and the decor's fields, easy to use?

  No shipped level has decor yet; the probe pictures `game-decor.png` and `editor-decor.png` show a test level's.
- **FX_R13.12, looks.**
  - Are the fins, the spine, the white-hot and own-colour flames, and the ring and ember explosions worth unlocking?
  - Are the players still told apart by colour and mark when they wear them?
  - Are the thresholds in `assets/data/looks.json` fair: 3, 6 and 12 stars; 1500, 3000 and 6000 points of aerobatics?
- **Still without a test: FX_R13.12 stays `pågår` whatever is signed here.** No test plays a match in which a profile's player flies stunts and then finds the points in the profile's file (`GameFlow.keepProfileStats`). A person can only fly a stunt by hand. A signature on the questions above does not make FX_R13.12 `klar`; a test of that link does.
- **FX_R09.06, a question for the customer:** the ghost is of the best time set on this computer under the level's rules, by whichever person set it (records belong to the player's directory, not to a profile). If "det egna bästa varvet" means one ghost per profile, the requirement is only partly met. Please answer at the gate.
- **Not requirements, but for the play test:**
  - Is the ghost of the best lap (`ghost.strength` 0.3) ever taken for a ship?
  - Is the cut between one pane and two (`camera.joinShare` 0.8) too abrupt?

## Signatures

None yet.
