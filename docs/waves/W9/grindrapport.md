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

Part C1 (`docs/adr/0104` and its addendum) built Flykten and the world wave. The star explodes 5.5 s after the start, before any ship can be out, and its wave chases every flight to the system's edge. The tests show that a run past the star's flank wins ahead of the wave (the scripted pilot in 8.4 s, the front some 1 200 e behind it), that the ways round outside the star's pull, waiting by the edge and doing nothing all lose, that each loss is told by its cause, and that it never locks; not whether it is fair or feels as meant.

- **Time and understanding.** The briefing is read before the start. Are 5.5 s, the short start text and the warning at 2.5 s enough to act on? In the probes a rough run (the throttle held, the nose at a point beside the star until past it) still wins after a hesitation of up to 2 s if aimed 500–600 e from the star's centre, and up to 1 s if aimed 500–1 000 e out; after 3 s every such run is lost. Is that too hard for a first try, or right for the end of a branch?
- **The chase.** Is the wave seen coming behind the ship, and does it feel like being chased? Does the warning come early enough?
- **Fairness.** Is it fair that the wave destroys a ship it catches inside the system's edge?
- **The look.** Do the star's explosion and the wave sweeping the whole level look as meant (part C2's effects)? Is the star's heat near the pass clear enough to avoid?
- **Things that turn.** Since C1 every loose object that is not anchored turns by the friction of its contacts: asteroids (drawn turned), and also cargo, mines, and the ball, flags and crystals of the team modes, which are not drawn turned. Does a ball or a cargo that rolls look and play right?

## Signatures

None yet.
