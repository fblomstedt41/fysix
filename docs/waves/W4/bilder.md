# Image review, wave W4 gate, at commit 81e39d2

Reviewer: `bildgranskare`. Date: 2026-12-01. Platform: macOS, Apple M1 (`macos-aarch64`). Commit `81e39d2`. `git status` was empty when I started. During the review someone committed `ae2b62c` on top (docs and `session` tests only, see N7). The earlier review of `lab-screen.png` alone is in `bilder-lab-screen.md`.

**Verdict: 0 Obstacles (*Hinder*), 3 Defects (*Brister*), 7 Notes (*Noteringar*).**

- `lab-screen.png` and `game-shared.png` are **approved** as new references.
- `game-split.png` is **rejected**. Its arrows sit in the right place and their tips point the right way, but their shape reads as pointing the other way (B1).

## The three changed references

| Image | Verdict | SHA-256 of the new image |
|---|---|---|
| `lab-screen.png`, "(53 till nedanför)" | **Approved** | `f2385c9d671d45079c83b8065a1d702bd2db8d606d31fc3f5e6429b2cf806d1f` |
| `game-shared.png`, with the radar | **Approved** | `9798abe96f3acad22f56e0e1111d0bfe294f8511756050763207c49675e4f2b4` |
| `game-split.png`, with radars and arrows | **Rejected** (B1) | (`e624ecbd2209e90646528cf5a555b84fdebea7dce4a4146012f7d9e8845f6366`, for traceability only) |

**How to install them.** Copy the two approved images in their own commit of type `golden`. Each must have exactly the sum above. Any other sum needs a new review. Both sums belong to `81e39d2`. Three renders gave the same 22 sums: the coordinator's render, mine in the repository, and mine from a `git archive` export of `81e39d2`. If the fix for B2 moves or changes the radar, `game-shared.png` changes again and needs a new review. `game-split.png` needs a new review after B1 is fixed.

**What changed in each, measured against the current reference:**

- **`lab-screen.png`**: 136 pixels differ, all in x 33–48, rows 592–603, the two digits of the count line. 123 of them differ by more than 8 levels; the test's limit is 46.
  - The line reads "(53 till nedanför)". It is whole and readable, in the panel's yellow, in the same place as before.
  - The number is right. `TuningV3ToV4` gained 13 values in `6a7c833` and `b7e5f3a`: nine `explosion.*`, two `shake.*`, `contact.sparksPerSpeed` and `shield.markLife`. With the 64 values from before that makes 77, of which 24 are shown and 53 lie below. `assets/data/tuning.json` has 77 values. `ControlsAndPanelTest.java` lines 120–122 asserts 77 values and "(53 till nedanför)".
  - What I judged in `bilder-lab-screen.md` still holds for everything else in the image.
- **`game-shared.png`**: 25,168 pixels differ, all inside the radar's square, x 560–719, rows 552–709. Nothing outside that square changed: the HUD, the ships, the rings with their arrows and the predicted paths are bit for bit as before.
- **`game-split.png`**: 50,432 pixels differ. They are all inside the two radars (x 240–399 and 880–1039, rows 552–709) and the two arrows (x 612–627, rows 518–531; x 652–667, rows 188–201). Nothing else changed.

## One line per image

"Unchanged" below means byte-identical to what `974ce11`, the commit at the W3 gate, rendered. I reviewed those images at the W3 gate. Every image is right way up and has alpha 255 in every pixel.

| Image | Reference? | Verdict | Reason |
|---|---|---|---|
| `lab-screen.png` | yes, changes | **Approved** | See above. |
| `game-shared.png` | yes, changes | **Approved** | The radar is right and covers nothing the player needs in this frame. Details below. |
| `game-split.png` | yes, changes | **Rejected** | The radars are right. The arrows are in the right place and colour, but their shape points the wrong way to the eye (B1). |
| `game-menu.png` | yes | Approved | Unchanged and equal to its reference. The title, five rows and the help row are whole and readable. |
| `game-setup.png` | yes | Approved | Unchanged and equal to its reference. 17 rows, all readable. |
| `game-pause.png` | yes | Approved | Unchanged and equal to its reference. No radar and no arrows are drawn under the menu, as ADR 0049 says. |
| `lab.png` | yes | Approved | Unchanged and equal to its reference. The ship is drawn on top of its exhaust (FX_R14.17). |
| `lab-wide.png` | yes | Approved | Unchanged and equal to its reference. Zoomed out with the zoom key, the ship is small and has its ring and an arrow along its nose (FX_R08.10). |
| `lab-start.png` | yes | Approved | Unchanged and equal to its reference. The measurements and the help row are whole. |
| `chain.png` | yes | Approved | Unchanged and equal to its reference. |
| `screen.png` | yes | Approved | Unchanged and equal to its reference. The magenta interface square is undistorted over the bent grid (FX_R14.03). |
| `world.png` | yes | Approved | Unchanged and equal to its reference. |
| `norings.png` | no | Approved | Unchanged. It equals `world.png`, as intended. |
| `distorted.png` | no | Approved | Unchanged. |
| `lab-dense.png` | no | Approved | Unchanged. The same picture as `lab.png` at twice the density. |
| `lab-start-dense.png` | no | Approved | Unchanged. The text is whole at twice the density. |
| `lab-liftoff.png` | no | Approved | Unchanged. The exhaust lies under the ship. |
| `lab-object-before.png` | no | Approved | Unchanged. |
| `lab-object.png` | no | Approved | Unchanged. |
| `lab-failure.png` | no | Approved | Unchanged. The red error text is whole. |
| `lab-blast.png` | no | Approved | Changed since `974ce11`; I have not traced which commit changed it. Right way up. The front bends the planet locally (changes in x 488–742, rows 139–448 against the flat image). The ship keeps its ring and arrow. No flash, sparks or smoke, because the lab does not draw them (N4). |
| `lab-blast-flat.png` | no | Approved | Changed since `974ce11`. The same moment without the front: the planet is round. |

## What the radar and the arrows show

**The radar is right in both images.** I computed where each part should be from `Radar.java` and the level files, and compared with the image. In `game-split.png` the radar is 158.4 px square, and the 9,000 × 6,000 level maps to x 240.8–399.2, rows 578–684. In the image the map frame is at x 240–400, rows 578–684. Each item, computed against seen:

| Item in `game-split.png` | Computed | Seen |
|---|---|---|
| Body "väster" | (290, 631) | (290, 630) |
| Body "öster" | (350, 631) | (350, 630) |
| The small moon after 1.5 s of its orbit | (346, 614) | (346, 613) |
| Player 1's dot | (257, 596) | (257, 595) |
| Player 2's dot | (383, 666) | (382, 665) |

In `game-shared.png` the map of Grottan is right way up and not mirrored: the hanging pillars are at the top, the shelf in the middle, the ledges at the sides and the central pillar rises from the floor. The ships' dots are at (572, 676) and (708, 676), against (572, 676) and (708, 676) computed. The frame of what the pane shows has its top at row 590, which is world y ≈ 4,030; the top of the main picture is at about y 4,047.

- **Colours:** player 1 is `#59ff8c` and player 2 is `#fff299`, the players' colours. The walls are blue and the bodies brown. The frame of the view is grey `#898c9a`.
- **The plate:** it lets 20 % of the world through. Under it, a wall line `#479dff` becomes `#0e1f36`.
- **The frames:** in each split pane, the grey frame holds the pane's own ship and not the other.

**Does the radar cover anything a player needs?** In these two images it does not:

- The HUDs are at the top and the radar at the bottom.
- No ship, shot or ring lies under it.
- In `game-shared.png` it covers the lower part of the central pillar and 160 px of the floor. The map on the radar shows both.

In play it can cover the player's own ship (B2). I rendered that from a scratch copy, and the ship was at 20 % brightness under the plate.

**Do the arrows point the right way?** Their position and the line they lie on are right, and so is the direction from the base to the tip. Their shape is not readable (B1). Measured in `game-split.png`:

- **Player 1's pane:** the enemy is 29.0° below the right-hand horizontal; the world gives −29.05°, from (900, 5000) to (8100, 1000). The arrow's base is at (615.5, 524), on that line from the middle of the pane and 24 px inside the right edge. Its tip is at (627, 531), at −31°, down and to the right. It is drawn in player 2's yellow.
- **Player 2's pane:** the base is at (663, 195), at 151° from the middle. The tip is at (652, 188), up and to the left. It is drawn in player 1's green.

**Are ships and shots still drawn above effects (FX_R14.17)?**

- In no image is a ship or a shot covered by particles, smoke or a flash. In the lab images with exhaust, the exhaust is under the ship; those images are unchanged since W3.
- None of the probe images contains W4's flash, sparks or smoke, so no image can show the rule against them (N4).
- `GameViewTest.shipsAndShotsAreDrawnAfterEveryParticleFlashAndPuffOfSmoke` checks the drawing order. It passed in my run.
- The radar and the arrows are interface. They are drawn over everything, ships included; that is B2.

**Is the interface undistorted (FX_R14.03)?**

- **No image shows the radar and a wave together.** I checked it by reading the code instead. The overlay is painted inside `pipeline.present(…)`'s interface callback, before the HUD text. That is true both in the probe (`RenderProbe.java`, `renderGameScreen`) and in the game (`Game.java`, the change in `6523432`).
- **The radar is not in the bent scene.** `GameViewTest.theRadarShowsTheWholeLevel…` asserts this, and it passed.
- **The probe's interface square is undistorted** in `screen.png`.

## Findings

| Finding | Severity |
|---|---|
| B1. The edge arrow's shape does not show which way it points | Defect (*Brist*) |
| B2. In a split pane the radar covers the player's own ship near the level's floor | Defect (*Brist*) |
| B3. No reference image with eight waves, which the plan names as W4's proof | Defect (*Brist*) |
| N1. The radar and the arrows tell the players apart by colour alone | Note |
| N2. An arrow can land under the HUD text, or inside the radar | Note |
| N3. With four players, the radar and the arrows are half size | Note |
| N4. No image shows an explosion's parts, contact sparks, shield marks or the shake | Note |
| N5. ADR 0048 still says 75 values and "(51 till nedanför)" | Note |
| N6. Earlier notes still open: W3 N3, N4, N5, N9 and N12 | Note |
| N7. A commit landed during the review | Note |

### B1. The edge arrow's shape does not show which way it points (Defect)

- **What:** the arrow is a closed triangle 14 px long with a base 14 px wide (`Radar.java` lines 28–29 and 225–242). The angle at the tip is 53°, and the other two are 63°. That is so close to equilateral that the eye cannot tell the tip from the other corners. The eye reads such a triangle by its flattest side. When the enemy lies about 27° above or below the horizontal, a side runs level and the arrow reads as pointing straight up or down.
- **Where:**
  - In `game-split.png`, player 1's arrow (x 612–627, rows 518–531) has a level bottom edge from (612, 530) to (627, 531). It reads as "△", pointing up, but the enemy is down and to the right.
  - Player 2's arrow (x 652–667, rows 188–201) has a level top edge and reads as "▽", pointing down, but the enemy is up and to the left.
  - I rendered the same thing again from a scratch copy, with the start points moved. With the enemy at 35° up and to the right, the arrow (x 612–627, rows 145–158) reads as "▽". The other pane's arrow, toward an enemy down and to the left, reads as "△".
- **Why it matters:** the arrow is a W4 deliverable ("Radar och kantpilar") and FX_R08.14 asks that it points to the nearest enemy. Here it points the opposite way vertically to what it shows. A player who reads the shape and not the position turns the wrong way. The test `anArrowAtTheEdgePointsTowardTheNearestEnemyOutsideThePicture` checks only an enemy straight below. There the shape happens to read right, so the test does not catch this.
- **Action:** make the tip unmistakable, for example a narrower arrow (a base of about half the length), a chevron, or a filled head. Then render `game-split.png` again for review. A test could check that the tip's angle is clearly the sharpest.

### B2. In a split pane the radar covers the player's own ship near the level's floor (Defect)

- **What:** the radar is horizontally centred at the bottom of the pane (`Radar.java` lines 76–78). The camera keeps the ship horizontally centred, and near the bottom edge of the level it stops, so the ship moves down from the middle (`Camera.withinWorld`, FX_R08.18). A ship low over the level's floor, away from the side walls, therefore ends up under the radar.
- **Where (seen in a scratch render, not in a committed image):** I copied the exported commit to a scratch directory and set Tvillingarna's first start point to (1200, 75). That is 9 e above the floor, which ends at y 60. Then I rendered the probe there. In player 1's pane:
  - The ship's outline (x 311–328, rows 560–582) lies under the radar plate. It is drawn at 20 % brightness, `#133222` against `#62ff99` for the ship in open space.
  - The radar's top frame line crosses it at rows 578–579.
  - At that zoom (1.93 px per e) a ship is under the plate whenever it is less than about 25 e above the floor. A ship landed away from the side walls (y ≈ 66) always is.
  - In the shared pane the radar covers the floor beside Grottan's central pillar: x 560–603 and 676–719, up to 840 e above the floor. A ship fits there.
- **Why it matters:** the own ship and its nose are what the player most needs to see (chapter 8, FX_R08.10). Landing and flying low along a floor are ordinary moves, and W5 adds pads on floors. FX_R14.17 says ships must never be hidden by effects. The radar is not an effect, but the harm is the same. ADR 0049 leaves this to the playtest. The geometry already shows that it happens.
- **Action:** the builder chooses. Some ways:
  - fade the radar while a ship or a shot is under it;
  - place it where the clamped camera does not push the ship;
  - size the plate to the map. It is a 158 px square, but the map is only 102–106 px tall, so 26–28 px above and below the map are empty plate.

### B3. No reference image with eight waves, which the plan names as W4's proof (Defect)

- **What:** `docs/genomforandeplan.md`, W4, "Automatiskt bevis", says: "Referensbilder med åtta vågor; gränssnittet är bildpunkt för bildpunkt lika med och utan förvrängning." No probe image has more than one front.
  - The eight-front frame is drawn only to time it (`timing.properties`, `rings=8`). It is never saved or compared.
  - FX_R14.04 is `klar` on `FrameContextTest.acceptsUpToEightShockwaveFronts` and a `GameViewTest` that counts rings. Neither looks at a drawn image.
  - The "pixel for pixel" half is shown for the probe's magenta square (`RenderChainTest.interfaceIsDrawnLastAndIsNotDistorted`), with one front. It is not shown for the game's HUD or radar.
- **Why it matters:** a fault in the shader that bends with only some of the eight fronts would pass every test there is.
- **Action:** add a probe image with eight fronts and a reference for it. Whether FX_R14.04 can stay `klar` without it is for `kravrevisor` to judge.

### N1. The radar and the arrows tell the players apart by colour alone (Note)

- **What:** every ship on the radar is the same 4 × 4 square, and every arrow is the same triangle. Only the colour differs.
- **Simulation (my own calculation, not seen by a colour-blind person):** I used the Viénot 1999 model on the two colours.
  - Player 1's `#59ff8c` becomes `#dfdf91` for deuteranopia and `#f3f38b` for protanopia.
  - Player 2's `#fff299` becomes `#f6f698` and `#f4f499`.
  - So to a red-green colour-blind player the two marks are almost the same.
- **Why it matters:** FX_R14.19 ("both colour and shape") is still `pågår`. W3 N3 noted the same in ring mode. In a split pane the grey frame shows which dot is your own. In a duel every arrow points to the one enemy, so it matters most with three or four players or with teams.

### N2. An arrow can land under the HUD text, or inside the radar (Note)

- **Under the HUD:** with the enemy up and to the left, between about 126° and 140°, the arrow's base lies within the HUD block (x 13–190, rows 12–98). That follows from `Radar.java` lines 216–228. I rendered it from a scratch copy with the enemy at about 135°. The yellow arrow lies under the "E" of "Energi" and touches the "F" of "Fart", and the text is drawn over it. The text stays readable, but the arrow is hard to see.
- **Inside the radar:** with the enemy within about 13° of straight below, the arrow lies inside the radar's square, below the map. I derived this from the code only and did not render it.

### N3. With four players, the radar and the arrows are half size (Note)

The scale is the pane's height over 720 (`Camera.screenScale`). In a 2 × 2 split of a 1280 × 720 window:

- the radar is 79 px;
- a ship's dot is 2 px;
- an arrow is 7 px long.

No probe image has four panes. I derived these numbers from the code and have not seen them.

### N4. No image shows an explosion's parts, contact sparks, shield marks or the shake (Note)

- **What:** the game draws these from simulation events (`GameView`), but no probe scene has an explosion in a game pane.
- **The lab does not draw them:** its sandbox explosion only bends the picture. `LabSession.noted` handles only `SlingBonus`. So `lab-blast.png` has no flash, sparks or smoke, and the lab cannot be used to look at them either.
- **Why it matters:** the look of FX_R14.13, FX_R14.14 and FX_R08.15, and FX_R14.17 against those effects, rests on unit tests and the playtest. I can say nothing about them from images.

### N5. ADR 0048 still says 75 values and "(51 till nedanför)" (Note)

The section "Consequences" in `docs/adr/0048-an-explosion-is-all-its-parts-sized-by-its-wave.md` gives the count before the addendum. The addendum says 77, which is what the image shows. A reader of the first part gets the wrong number.

### N6. Earlier notes still open: W3 N3, N4, N5, N9 and N12 (Note)

I saw these again:

- **W3 N3:** in ring mode, the marks tell the players apart by a few pixels only.
- **W3 N4:** the predicted paths in `game-shared.png` still run through the floor.
- **W3 N5:** player 1's HUD still lies over the frame lines.
- **W3 N9:** each probe run still logs seven false "ALLVARLIG: ljud: … gick inte att spela" lines from the silent sound port.
- **W3 N12:** all game text and the lab's text are still Swedish.

### N7. A commit landed during the review (Note)

`ae2b62c` (20:14) came after my render in the repository (20:11, at `81e39d2`, clean before and after). It changes only `docs/` and two test files in `session/`, none of which the probe reads. That is checked from its file list only; I did not render at `ae2b62c`. The sums above are for `81e39d2`. Rendering from a clean tree before committing the `golden` images, and comparing the sums, settles it.

## What I checked

**Run:**

- `./gradlew :client-gdx:renderProbe --rerun` in the repository at `81e39d2`, clean tree, exit code 0. All 22 images had the same sums as the coordinator's render.
- `git archive 81e39d2` into a scratch directory, then the same task there, exit code 0. All 22 sums were identical.
- `./gradlew :client-gdx:renderTest --rerun --continue` in that export: 30 tests, 3 failed, 27 passed. The failures:
  - `lab-screen.png`, `differingPixels=123`;
  - `game-shared.png`, 2,953;
  - `game-split.png`, 2,891.
- `git archive 974ce11` (the W3 gate), rendered. 17 of the 22 images are byte-identical to `81e39d2`. Changed: `game-shared`, `game-split`, `lab-screen`, `lab-blast` and `lab-blast-flat`.
- `./gradlew :client-core:test --tests '*GameViewTest*' --rerun` in the export: 37 tests, 0 failures. They include the radar, arrow, drawing-order, shake and "effects at nothing" tests.
- Three scratch renders from a copy of the export, with Tvillingarna's start points moved:
  - (1200, 75) and (8100, 5000), for B2 and B1;
  - (1200, 120) and (8100, 5000), for B1;
  - (8400, 600) and (3097, 5880), for N2.

  None of this touched the repository.

**Measured** with my own Java programs, outside the repository:

- the differences against each reference: count, bounding box, and that every changed pixel lies inside the radar or arrow areas;
- alpha and size of all 22 images;
- the radar's positions against the level files;
- the plate's transmission and the colours;
- the arrow corners, pixel by pixel;
- enlargements of the count line, both radars, both arrows and the ship under the radar.

**Looked at:** all 22 images at full size; both old and new versions of the three changed references; the enlargements; the four scratch renders.

**Read:**

- `Radar.java`, `OverlayPainter.java`, and the diff of `6523432` for `GameView`, `GamePane` and `Game.java`;
- `Camera.java` (`screenScale`, `withinWorld`) and `CameraState.java`;
- `RenderProbe.java` (`renderGame`, `renderGameScreen`, `renderFlightLab`);
- `GameViewTest.java` lines 1250–1385; `RenderChainTest.java` lines 95–225; `FlightLabRenderTest.java` lines 395–430;
- `LabSession.java` lines 185–300;
- ADRs 0048 and 0049; the diffs of `TuningV3ToV4.java` and `assets/data/tuning.json` since `45aa82d`; `ControlsAndPanelTest.java` lines 58 and 120–122;
- `tvillingarna.json` and `grottan.json`;
- the plan's W4 section, `docs/waves/W4/omfang.md`, and chapters 8, 14 and 16 of the requirements.

**Not done:**

- I did not run `./gradlew run` or `check`.
- I changed no file in the repository except this report, copied no images into the golden folder, and made no commits.
- Other platforms have no references.

## What a person must see in play

A still image shows no motion. These need a person:

1. **The radar at a glance.** Can it be read while flying? Does it hide your own ship, an enemy or a shot when flying low over a floor or landing (B2)? Does it stay still while the screen shakes?
2. **The arrows.** Can a player tell which way an arrow points while turning and moving (B1)? Do arrows appear and vanish cleanly when an enemy crosses the edge of the picture?
3. **The plan's human check for W4.** Can the battle be read under explosions: flash, sparks, smoke and shake? Is the game as playable with every effect at 0 %?
4. **Contact sparks and shield marks.** Do the sparks grow with the impact? Does a shield mark show the side the hit came from (FX_R14.14)?
5. **Many waves at once in the real window, up to eight.** The HUD and the radar must not bend or shake.
6. **Three or four players.** Can the half-size radar and arrows be read, also by someone who is colour-blind (N1, N3)?
7. **The lab panel.** Scroll with W/S through all 77 rows. Check that the 13 new rows can be reached and changed with A/D.
8. **The open points from the W3 gate.** They still apply (`docs/waves/W3/bilder.md`, "What a human must see in play").
