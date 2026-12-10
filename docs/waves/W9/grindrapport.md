# W9 gate report

**Not written yet.** W9's gate has not been run. This file exists so that requirements waiting for W9's human check can point to it (`manuell:` in `docs/krav/krav.yaml`); the gate report proper is written here at the gate (`/vaggrind W9`). Written in English at the customer's request.

## The human check "Ljud och känsla": what it must answer

The plan's human check for W9 is "Ljud och känsla. Paketet går på en annan dator. Uppdraget "Flykten" ser ut och känns som tänkt." Part D (`docs/adr/0101`) leaves these questions to it. The builders cannot hear; the tests show which sound plays, when, how loud and how high, nothing more. Each requirement below is `pågår` until the customer has answered and signed here.

- **FX_R15.04, the gravity tone.** Is the tone heard near a planet, on the speakers the game is played on, and does it grow with the pull? Is it felt, or does it drone?
- **FX_R15.05, a passing wave.** Is the thump heard when a pressure wave passes the camera? Does the rest of the sound going lower and deeper for a moment feel like a wave passing, and not like a fault?
- **FX_R15.06, the music.** Do the three pieces (Drift, Orbit, Pursuit) sound like music worth hearing? Does each piece's calm, tension and battle layer sound calm, tense and like battle, and do the layers sit together as they come in? Do they come in at the right moments (an enemy within 900 e, a fight within 700 e)?
- **FX_R14.15, the sound half.** Is the rising tone of a sling and of speed over the soft limit welcome, or tiring?

The values are in `assets/data/audio.json` and the parameter files under `assets/sounds/` and `assets/music/`; `./gradlew sounds` remakes the files after a change.

## The menu and text pass: what only a person can judge

Part B (`docs/adr/0103`) leaves these to the human check. FX_R16.16 to FX_R16.20 are proposals the customer has not confirmed (origin `Obekräftat`); whatever their status, the customer confirms, changes or strikes each.

- **FX_R16.17, the font.** Is Titillium Web SemiBold a suitable font for the game, and does it read well at the standard size (15 px in a 720 px window) and at the largest? Is it sharp at every text size on the screen the game is played on? The sample sheet is `docs/waves/W9/font-samples/`.
- **FX_R16.16, one look through the glow.** Do the menus, displays, results and radar read well through the glow, or does the halo round the text tire the eye? Does the editor's panel, in B's colours but VisUI's grey shapes and not through the glow, belong with the rest?
- **FX_R16.20, backdrops.** Does the text over the world read in play, over bright explosions and suns? Is the panel's edge welcome, or too hard?
- **FX_R16.18, wording.** Do the Swedish and English texts read well and consistently, the new help lines ("Upp/ned: välj rad  ·  Enter: välj") among them, and the English names of the levels?
- **FX_R16.13, the credits' licences.** The credits name libGDX, gdx-freetype, gdx-controllers, VisUI, LWJGL, Jackson, the font's OFL and FreeType's acknowledgement. The package also carries, by the review of part B, at least OpenAL Soft (LGPL) and GLFW (zlib) through LWJGL, SDL through gdx-controllers, and the Java runtime (GPLv2 with the Classpath Exception); this was assumed, not checked. Is the list complete enough, and must those licences ship with the package?
- **FX_R16.18, what does not fit.** Nothing of the game's own text is cut or left out any more where the player cannot reach it (`docs/adr/0103`, addendum 2026-12-11). In 1024 × 640 at the standard size, the team modes' setup shows the level's description beside the rows. Where a window has no room, the lines say how many stand above and below, and Down on the last row reads on a line at a time; the results' table is split into two or three tables at 200 %. Does reading on that way work for a player, and does the description beside the rows read well?
- **FX_R16.15, text size.** Is 200 % usable in a small window, where the rows scroll and the text under and beside them follows them in the same list, read on to with Down?

## Signatures

None yet.
