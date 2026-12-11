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

## The human check "Paketet går på en annan dator": what it must answer

FX_R19.08 is `pågår` until a person has answered here. `./gradlew :desktop:packageCheck` builds the package (`docs/adr/0102`) and starts it on the builder's own Mac, from an empty folder with a home folder of its own, and fails unless the main menu is drawn within 5 s with nothing logged as an error; since the gate's fix (`0102`, addendum 2026-12-11) it also fails if any jar in the package carries native code for another system or architecture. A computer that already has Java cannot show that a player needs none.

- **FX_R19.08, the package on another computer.** Does `Fysix2.app`, moved to another Mac with Apple silicon and no Java installed, start after the Gatekeeper step `0102` describes, reach the main menu and play a duel with sound? Does a gamepad work in it?

## Colour vision and fewer flashes: what only a person can judge

FX_R16.10 is `pågår` until a person has answered here. The tests show that the colour choices keep the players' colours apart in simulated colour vision (CIEDE2000, `0100`), that fewer flashes softens the flash, its light and the blinking of a protected ship, and that thrust and the ability can be held or toggled (`0103`). Whether the colours work for people with impaired colour vision, and whether fewer flashes is enough for those it is for, only such people can say.

- **FX_R16.10, colour vision.** With "Färgseende" set to *rött-grönt* or *blått-gult*, can a player with that colour vision tell the four players and the computer's red apart, in play and on the radar?
- **FX_R16.10, fewer flashes.** With "Färre blixtar" on, does anything in play still flash in a way that troubles a player who is sensitive to it?
- **FX_R14.19, players and teams told apart.** At play zoom, under the glow, can the four players and the two teams be told apart by both colour and shape: each player's mark, and the team's ring? Can a planet be told from a wall, by shape alone, as style B draws them? This is style B's named risk (`docs/adr/0099`, `0100`); the decor questions of part E below also belong here. FX_R14.19 stays `pågår` until this is signed.

## The menu and text pass: what only a person can judge

Part B (`docs/adr/0103`) leaves these to the human check. FX_R16.16 to FX_R16.20 began as proposals; the customer confirmed all five on 2026-12-11 ("Confirm all five (Recommended)"; `docs/adr/0107`, answer 1), and their origin is now `Önskemål`. That answer did not settle their statuses: the questions below still wait for the human check.

- **FX_R16.17, the font.** Is Titillium Web SemiBold a suitable font for the game, and does it read well at the standard size (15 px in a 720 px window) and at the largest? Is it sharp at every text size on the screen the game is played on? The sample sheet is `docs/waves/W9/font-samples/`. The customer chose on 2026-12-11 to keep the font ("Keep Titillium Web (Recommended)"; `docs/adr/0107`, answer 2); whether it reads well and is sharp is still asked here.
- **FX_R16.16, one look through the glow.** Do the menus, displays, results and radar read well through the glow, or does the halo round the text tire the eye? Does the editor's panel, in B's colours but VisUI's grey shapes and not through the glow, belong with the rest?
- **FX_R16.20, backdrops.** Does the text over the world read in play, over bright explosions and suns? Is the panel's edge welcome, or too hard?
- **FX_R16.18, wording.** Do the Swedish and English texts read well and consistently, the new help lines ("Upp/ned: välj rad  ·  Enter: välj") among them, and the English names of the levels?
- **FX_R16.13, the credits' licences.** The credits name libGDX, gdx-freetype, gdx-controllers, VisUI, LWJGL, Jackson, the font's OFL and FreeType's acknowledgement. The package also carries, by the review of part B, at least OpenAL Soft (LGPL) and GLFW (zlib) through LWJGL, SDL through gdx-controllers, and the Java runtime (GPLv2 with the Classpath Exception); this was assumed, not checked. Is the list complete enough, and must those licences ship with the package?
- **FX_R16.18, what does not fit.** On the screens the walk reaches, none of the game's own text is cut or left out any more where the player cannot reach it (`docs/adr/0103`, addendum 2026-12-11). In 1024 × 640 at the standard size, the team modes' setup shows the level's description beside the rows. Where a window has no room, the lines say how many stand above and below, and Down on the last row reads on a line at a time; the results' table is split into two or three tables at 200 %. Does reading on that way work for a player, and does the description beside the rows read well?
- **FX_R16.15, text size.** Is 200 % usable in a small window, where the rows scroll and the text under and beside them follows them in the same list, read on to with Down?

## The look of part C2: what only a person can judge

Part C2 (`docs/adr/0105`) draws star dust, a background grid, bent starlight, speed lines and particles at walls and bodies, and slows a one-player match at a huge explosion. The tests show where each thing is drawn and how it moves; whether it looks and feels right in motion only a person can say.

- **FX_R14.10, the bending grid.** Does the grid make gravity seen, near a planet and as a wave passes? Is it too busy, or too faint, in style B's colours and through the glow? (It is `pågår` for this question.)
- Do the star dust, the speed lines and the particles bouncing off walls read as intended in play, and is any of it tiring?
- **FX_R14.11, bent starlight.** Is the starlight bending round a heavy body noticed at all in play, and does it read as light bent by gravity, or as a fault in the picture?
- **FX_R14.18, the slowdown: the builder's reading, to be confirmed.** The builder reads "enspelarläge" as one person at the screen, with bots allowed to play, and turns the slowdown off with "Färre blixtar", as the shake is. Is that the meaning you intended? Question: "Should the short slowdown at a huge explosion happen whenever one person plays (also against bots), and never with fewer flashes?" **Answered by the customer on 2026-12-11** ("Yes, as built (Recommended)"; `docs/adr/0107`, answer 4): the reading stands. How it feels is the next question.
- **FX_R14.18, how it feels.** Does the moment of slowdown at a huge explosion (0.35 of the speed, back to full over 0.6 s) feel like weight, or like the game stuttering?

## The human check "Flykten ser ut och känns som tänkt": what it must answer

Part C1 (`docs/adr/0104` and its addendum) built Flykten and the world wave. After the customer's answer of 2026-12-11 ("Make it a little easier") the star explodes 6.5 s after the start (was 5.5 s), before any ship can be out, and its wave chases every flight to the system's edge; the warning "Starta nu!" comes at 2 s (`0104`, addendum 2026-12-11). When the star explodes the camera goes to it for 1.5 s, so that every win sees the flash and the ring (`0104`, the later addendum of 2026-12-11). The tests show that a run past the star's flank wins ahead of the wave (the scripted pilot in 8.4 s, the front some 2 000 e behind it at the win; the levels review measured 2 044 e), that the ways round outside the star's pull, waiting by the edge and doing nothing all lose, that each loss is told by its cause, that a ship that has won is not destroyed while the end is shown (the gate's levels review, D1), and that it never locks; not whether it is fair or feels as meant.

- **Time and understanding.** The briefing is read before the start. Are 6.5 s, the short start text and the warning to start at 2 s enough to act on? In the probes a rough run (the throttle held, the nose at a point beside the star until past it) wins if it starts by about **3.3 s** (3.2 s turning first and only then thrusting, 2.0 s with the throttle on 70 % of the time), aimed 500–700 e from the star's centre; started at 1.5 s, after reading the start text, it wins aimed 500–1 200 e out (250–950 e above the surface). At the gate, before the change, the last start was about 2 s and the warning came after it; 51 of the reviewer's 72 held flights win now, against 28. Is that fair for a first try, or right for the end of a branch?
- **The chase.** Is the wave seen coming behind the ship, and does it feel like being chased? Does the 1.5 s cut to the exploding star read as the start of the chase, and is the jump back to the ship clear? A fast run's ship is out of the picture for that time, in open space. Is the warning ("Starta nu! Tätt norr om Novan, sedan österut!", typed whole by 3.1 s) read in time? A late win is thrown on by the wave after the end and is not hurt: does that look like an escape?
- **Fairness.** Is it fair that the wave destroys a ship it catches inside the system's edge?
- **The look.** Do the star's explosion and the wave sweeping the whole level look as meant (part C2's effects)? Is the star's heat near the pass clear enough to avoid?
- **Things that turn.** Since C1 every loose object that is not anchored turns by the friction of its contacts: asteroids (drawn turned), and also cargo, mines, and the ball, flags and crystals of the team modes, which are not drawn turned. Does a ball or a cargo that rolls look and play right?

## Belägringen's moon: what only a person can judge

After the customer's answer of 2026-12-11 ("Yes, add a body"), Belägringen has the moon Klippan beside Härskaren's path, south of it, and its gravity's role is a shelter (`docs/adr/0091`, addendum 2026-12-11). A test shows that a ship landed in its lee is within the starboard turrets' reach for 51 s as Härskaren goes by and is never hit, where a ship at the same place without the moon takes 439. The path is straight, not bent round the moon as the customer's option named: every bend tried cost the scripted pilot its third star or its margin.

- Does a player see Klippan as a place to hide, and use it? Is a shelter on the starboard side any use while the goals ask for the port turret and the engine astern?
- Would the path bending round the moon play better?
- How does the moon look beside the mother ship?

## Part E: what only a person can judge, and what still lacks a test

Part E (`docs/adr/0106`) leaves these questions to W9's human check and play test. The tests show the decor's layers, speeds, order, place and strength, the ghost's place, and the looks' lines and colours. They cannot show how any of it looks or feels.

- **Decor, under FX_R14.19 and the play test.** FX_R07.03.18, FX_R07.11 and FX_R11.18 are `klar`: their texts are shown whole by tests (the requirements audit of part E, `docs/waves/W9/krav-del-e.md`, N1). What is left is a question for FX_R14.19, the picture's colours and shapes, which is `pågår`, and for the play test.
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
- **FX_R09.06, answered by the customer on 2026-12-11** ("Per profile (Recommended)"; `docs/adr/0107`, answer 3): the ghost of the best lap is now kept and shown per profile, each player racing their own; the people without a profile share one. The best times stay the computer's. Built and tested in `docs/adr/0106`'s addendum of 2026-12-11; FX_R09.06 stays `klar`.
- **Not requirements, but for the play test:**
  - Is the ghost of the best lap (`ghost.strength` 0.3) ever taken for a ship?
  - Is the cut between one pane and two (`camera.joinShare` 0.8) too abrupt?

## Signatures

None yet.
