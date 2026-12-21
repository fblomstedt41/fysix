# Image review, wave W5, round 2: the game's images at commit ae56872

Reviewer: `bildgranskare`. Date: 2026-12-01. Platform: macOS 26.2, Apple M1 (`macos-aarch64`). Commit `ae56872`, on `main`. `git status` was empty when I started and when I finished. Round 1 is `bilder.md` (at `4cc48b6`).

**Verdict: 0 Obstacles (*Hinder*), 0 Defects (*Brister*), 13 Notes (*Noteringar*). All three changed or new images are approved. Round 1's B1 and B2 are closed. Its N1–N8 stand, and N1, N3, N4, N7 and N8 are updated below. N9–N13 are new.**

| Image | Verdict | SHA-256 |
|---|---|---|
| `game-setup.png`, with the level's description | **Approved** | `522de35813d43f3c09a97cd7161932328943e8aac7d5350960eda95c83469b82` |
| `game-race.png`, with Kanalen's wider start gate | **Approved** | `8a288d0f0a8486d4724f347a05d668de2fba5fcd5dbf501e0b62ee52875b450e` |
| `game-marks.png` (new) | **Approved** | `fc490b53d3277f4c470026856f6792e46c44612131dcfd6c0539152dd5db8b95` |

**How to install them.**

- Copy the three images in one commit of type `golden`. Each must have exactly the sum above. An image with any other sum needs a new review.
- Round 1's sum for `game-setup.png` (`a535af7a…`) is void. That image was never installed, and the setup has changed since.
- The sums belong to `ae56872`. Two renders gave the same 24 sums: one in the repository and one from a `git archive` export of `ae56872` outside it.
- **Do not copy `game-bastions.png`.** See N13.
- **Tests in the same commit (round 1's N2):** that suits me. A test that compares `game-race.png` or `game-marks.png` cannot come before the image, because it would fail. Name each test after what its image shows. N10 says what the race test cannot catch.
- **If N9 is acted on, `game-marks.png` will change** and needs another review. Installing it now is still right: it guards what it shows.

**The image test.** In the export, `renderTest --rerun --continue` ran 30 tests, and 1 failed:

- The failure: `GameRenderTest.theMainMenuAndTheDuelSetupMatchTheirReferences`, with `game-setup.png` at `differingPixels=12970`.
- My own count of pixels above 8 levels against the reference (`b2bd1ca9…`) is also 12,970. Installing the approved `game-setup.png` is the intended fix.
- The other 29 passed. Among them are the split, shared and pause comparisons and `RenderChainTest.interfaceIsDrawnLastAndIsNotDistorted`.

## What was installed since round 1

The references `game-split.png` (`77e6d77c…`) and `game-shared.png` (`88c910f2…`) in `client-gdx/src/test/resources/golden/macos-aarch64/` have exactly the sums I approved in round 1 (`ae56872`). Today's render of both is byte-identical to them.

## The three images

### `game-setup.png`: approved

- **What changed:** I compared it with the image I approved in round 1 (`a535af7a…`, kept from round 1's export). 3,950 pixels differ, all in x 48–535 and rows 477–511. Every other pixel is identical, so all 21 menu rows and the help row are unchanged.
- **The new text:** two lines under "Starta":
  - "Två planeter drar åt var sitt håll. Mellan dem tar den som slungar sig runt en", x 48–534, rows 478–492;
  - "planet farten.", x 49–130, rows 497–510.
- **It agrees with the code and data:**
  - The text is Tvillingarna's `description`.
  - My own wrap at 80 characters splits it after "en" (78 and 14 characters), as `GameFlow.wrap` (`059eec4`) does and as the image shows.
- **Whole and readable:** I looked at it at 3×. Every glyph is whole, including "å" and "ä".
  - The text's brightest colour is `#c3c7da`. That is dimmer than the rows (`#e5eaff`) and brighter than the help row (`#727481`), so it does not read as a menu row.
  - It starts 17 rows below "Starta".
- **Room for longer texts (computed, not seen):** the longest shipped description is Kanalen's, 287 characters. It wraps to 4 lines (75, 76, 77 and 56 characters). In the duel layout it would end near row 550, well above the help row (row 673). The race setup is not in any image (see "Still missing for the gate").
- **Why approved:** one block of text was added, and it is whole, readable, inside the picture and the right text. Nothing else changed.

### `game-race.png`: approved

**What changed:** I compared it with round 1's approved image (`f525d97b…`). 999 pixels differ (776 by more than 8 levels), in three places. Everything else is bit for bit the same: the ship, the display ("Port 1 av 9   Tid 1.5 s"), the edge arrow, the radar, the current's edge and the no-fire cross. I use round 1's camera: 0.904 px per e, centred on (849, 6200).

| Where | Computed with width 1,600 e | Seen |
|---|---|---|
| The gate line's lower end, y 5800 | row 721.6, past the bottom | Column 1228 is `#ffffff` down to row 719 (in round 1 it ended at row 631) |
| The chevron's lower arm, `size` = width / 8 = 200 e, from (1300, 6400) | (1047.7, 179.2) | The arm now reaches (1048, 178), with its glow to row 181 (in round 1 it reached (1071, 155)) |
| Where the predicted path crosses the gate, (1228, 360) | the path drawn after the gate (B2's fix) | `#d1fff9` where it was `#ffffff`; 27 pixels in x 1225–1231, rows 357–363, change, and only 1 of them by more than 8 levels |

**The level:**

- The start gate (x 1500, y 5800–7400) spans the upper channel exactly, between `vallen-övre` (top at y 5800) and `stranden-norr` (bottom at y 7400).
- Gates 2, 8 and 9 also span their channels exactly (`kanalen.json`).
- Those three gates and both of the start gate's walls lie outside the picture, so the joints are not seen.

**What stands from round 1:** the gate's middle, with the chevron's tip, is still about 1.5 px above the picture (N3).

**Why approved:** the only change is the wider gate and the path drawn over it. Both are where the level and the code put them.

### `game-marks.png`: approved

**How the probe gets there (`4888d93`):**

- The game is opened with `levels/tvillingarna.json` read from `client-gdx/src/test/resources/probe/markers.json`.
- Then Enter, "Starta", Enter, and 30 frames (0.5 s).
- Both ships still stand at their starts ("Fart 0" in both displays). They are 300 e from the gravity points, outside their 250 e reach.

**The camera:** I derived it from the walls. The plain wall's left side (x 700) is at column 313 and the spiked wall's right side (x 1720) is at column 979. That gives 0.653 px per e, centred on (1200, 1000), midway between the ships. Computed and seen:

| Object (from `markers.json`) | Computed | Seen |
|---|---|---|
| Ship 1, (1000, 1000), heading 0° | ring centre (509.4, 360) | green ring `#3aa85c`, x 499–519, rows 350–369; arrow to the right, x 520–528 |
| Ship 2, (1400, 1000), heading 180° | ring centre (770.6, 360) | yellow ring `#a89f65`, x 760–780, rows 350–369; arrow to the left, x 751–759 |
| Wall `sten`, 700–820 × 1150–1270, plain | x 313.8–392.1, rows 183.8–262.1 | blue `#479dff`, x 313–392, rows 183–262 |
| Wall `gummi`, bounce 2 | x 607.4–685.7, rows 118.6–196.9 | blue, x 607–685, rows 118–196, with dots along every side |
| Wall `taggar`, damage 2.5 | x 901.0–979.3, rows 183.8–262.1 | red `#ff642b`, x 900–979, rows 183–262 |
| Zone `het`: damage 5, drag 0.5, current (60, 0) | outline x 411.6–542.1, rows 99.0–196.9; a 36 px arrow to the right from (476.9, 147.9) | dark red `#63230f`, x 411–542, rows 99–196; grey arrow `#64646e`, x 480–510 on row 148, head at x 507–510 |
| Zone `lugn`: no fire | outline x 737.9–868.4, rows 99.0–196.9; a cross of ±10 px at (803.1, 147.9) | grey `#585b63`, x 737–868, rows 99–196; cross x 793–812, rows 138–157 |
| Point `drar`: strength 40, core 30, reach 250 | centre (476.8, 555.9), core 19.6 px, reach 163.3 px | sand core `#b1894d`, x 457–496, rows 536–575; reach `#221a0e`–`#251c0f`, x 314–640 |
| Point `stöter`: strength −40 | centre (803.2, 555.9) | red core `#e14e22`, x 783–822, rows 536–575; reach `#2a0e07`–`#2b0f07`, x 640–966 |
| Pad `egen`: team 0; fuel, repair, checkpoint | top x 457.2–561.6, row 438.4; marks 10 px above, at x 500, 510 and 520 | green top `#64ff9d`, x 457–560, row 438; yellow `#ffffc0` x 497–501, green `#6fffaf` x 507–511, both rows 426–430; green flag x 519–524, rows 423–437 |
| Pad `allas`: open; equipment | top x 718.4–822.8, row 438.4; mark at x 770.6 | white top `#ffffff`, x 718–821, row 438; white mark x 768–772, rows 426–430 |

**The rest of the image:**

- **Each pad has a body.** It is drawn as a blue block 13 rows deep (rows 439–451) under its top line.
- **The radar** (x 560–719, rows 551–710) shows the field frame, the three walls, the two pads as blue lines, the two ships' dots and the view's frame (x 569–647, rows 648–692). I checked all of them against the level at 0.04 px per e.
  - By design, the radar draws no zones and no gravity points (`Radar.map`). It draws every wall in blue, whatever its material.
- **The displays** are the same seven lines as in the shared duel. I looked at both blocks at 4×: whole and readable. The right block ends at x 1228.
- **Two dots inside the rings:** a 1 × 2 px white dot inside ship 1's ring at (509, 355–356), and a grey pixel on ship 2's ring at (772, 368).
  - I assume they are stars, since the stars are drawn first and the rings are hollow.
  - I did not trace them.

**Why approved:**

- **What it shows:** in one picture, both kinds of pad with their service marks; a hurting zone with a current's arrow; a no-fire zone with its cross; a pulling and a pushing gravity point; and the three wall materials.
- **Where everything is:** within a pixel of where the level and the code put it.
- **The two ships:** in ring mode, with their arrows.
- **Nothing is broken, black or cut.**
- **Round 1's B1** is answered.

**What it does not show:**

- a ship on a pad (N9);
- a zone that only drags or flows (grey), or one that pulls (sand);
- anything of the race or the edge (N1).

## Nothing else changed

- **With references:** 11 of the 12 references are byte-identical to today's render: `chain`, `game-menu`, `game-pause`, `game-shared`, `game-split`, `lab-screen`, `lab-start`, `lab-wide`, `lab`, `screen` and `world`. The twelfth, `game-setup`, is the approved change above.
- **Without references:** the ten images without one have the same SHA-256 as in round 1's export of `4cc48b6`. They are `distorted`, `norings`, `lab-dense`, `lab-start-dense`, `lab-liftoff`, `lab-object-before`, `lab-object`, `lab-failure`, `lab-blast` and `lab-blast-flat`.
- **Not rendered any more:** `game-bastions.png`.
- **Every image:** all 24 have alpha 255 in every pixel. They are 1280 × 720, except `lab-dense` and `lab-start-dense` (2560 × 1440) and `chain`, `screen`, `world`, `norings` and `distorted` (640 × 360).

## One line per image

| Image | Reference? | Verdict | Reason |
|---|---|---|---|
| `game-setup.png` | yes, changes | **Approved** | Only the level's description was added, whole and readable. |
| `game-race.png` | no | **Approved** | The wider start gate and the path over it; nothing else changed. |
| `game-marks.png` | no, new | **Approved** | Pads, service marks, zones, gravity points and wall materials, all where they belong. |
| `game-menu.png`, `game-pause.png`, `game-split.png`, `game-shared.png` | yes | Approved | Equal to their references. |
| `lab-screen.png`, `lab.png`, `lab-wide.png`, `lab-start.png` | yes | Approved | Equal to their references. |
| `chain.png`, `screen.png`, `world.png` | yes | Approved | Equal to their references. |
| `norings.png`, `distorted.png`, `lab-dense.png`, `lab-start-dense.png`, `lab-liftoff.png`, `lab-object-before.png`, `lab-object.png`, `lab-failure.png`, `lab-blast.png`, `lab-blast-flat.png` | no | Approved | Unchanged since round 1; my earlier judgements stand. |

## Checklist (chapters 8, 14 and 16), for the three images

| Question | Result |
|---|---|
| Right way up, complete, no black or broken areas | Yes. In `game-marks.png`, the flag stands up from its pad, the zones (y 1250–1400) lie above the ships (y 1000), and the radar agrees. |
| Own ship and its heading visible (FX_R08.10) | Yes. Both ships in `game-marks.png` and the racer are in ring mode, with an arrow along the nose. Neither level is at its least zoom: the marks probe shows about 1,100 e of its 2,400 e. |
| Players and teams told apart by colour and shape (FX_R14.19) | **Colour:** green against yellow. **Shape:** player 2's dot is hard to see at ring size (W3 N3). **New:** a ship on a pad can wear a mark like that dot (N9). The team's pad is drawn in its player's colour and the open pad in white (FX_R07.08). |
| Ships and shots above particles and smoke (FX_R14.17) | **In these frames:** no particles or smoke. **In the order:** marks and gates now lie under paths, particles, shots and ships (`GameScene.java` lines 44–47). **Seen:** in `game-race.png`, and in a scratch render with ships on pads and in a gate (B2). |
| Interface undistorted when the world is distorted (FX_R14.03) | No wave in any of the three. `RenderChainTest` passed. |
| Text whole, inside the image, readable | Yes: the setup's description, the race display and both display blocks of `game-marks.png`. |

## Findings

### Round 1's findings

| Finding | Now |
|---|---|
| B1. `game-bastions.png` does not show what it is for | **Closed.** The image is gone, and `game-marks.png` shows what B1 asked for. |
| B2. Marks and gates drawn over ships and shots | **Closed.** See below. Two things are left over: N9 and N10. |
| N1. What no image shows | **Stands, much reduced.** See below. |
| N2. No test compares `game-race.png` | **Stands** until the golden commit adds the tests. It applies to `game-marks.png` too. |
| N3. `game-race.png` hangs on about 1.5 px | **Stands.** The gate's middle did not move. Related: gates are now 1,100–1,600 e, still longer than the race view is high (about 800 e). |
| N4. A no-fire zone and a current differ only in how light their grey is | **Stands.** `game-marks.png` now shows the no-fire outline, `#585b63`. A zone that only flows is still only seen as an edge in `game-race.png`, `#313137`. |
| N5. The gate arrow has player 3's colour and the rival arrow's shape | **Stands** (`Radar.java` unchanged). `game-marks.png` also shows player 3's white as the open pad's line and the equipment mark. |
| N6. The display is seven lines tall | **Stands.** |
| N7. The game images read the shipped level files | **Narrowed.** `game-marks.png` reads a probe level from the test resources. But `game-setup.png` now also prints Tvillingarna's description. The level critic notes it states the gravity role only implicitly (`banor.md` line 62); if it is reworded, `game-setup.png` changes. |
| N8. A pushing point's reach is faint, with one brighter dash | **Stands.** In `game-marks.png` the dash is at (966, 552–555), `#6a2510`, among `#2a0e07`–`#2b0f07`. That is the 0° point of `stöter`'s reach. |

**B2 in detail.**

- **The code:** `GameView.pane` now passes `LevelMarks.add` and `addGates` to `GameScene.build` (`GameView.java` lines 553–556). That method draws them right after the world and before the paths, particles, flashes, shots and ships (`GameScene.java` lines 44–47).
- **Seen in `game-race.png`:** the predicted path now crosses over the gate line.
- **Seen in a scratch render, not a committed image.** I took a `git archive` of `ae56872` outside the repository and changed only start points in it:
  - In `markers.json`, both ships start on their pads, at (1000, 886) and (1400, 886), heading 90°.
  - In Kanalen, the first start is at (1349, 6300), as in round 1.
- **What the scratch render shows:**
  - **In the gate:** where the white line (column 641) crosses the ship's ring, the pixels are `#afffde`, at (641, 350) and (641, 369). In round 1 the line ran through the hull in pure white.
  - **On the pads:** every line of both ships, their rings and their arrows is drawn whole over the pad's marks.
- **The test:** `GameViewTest.padsZonesAndGravityPointsAreDrawnSoThatTheirUseCanBeSeen` checks that the own pad's top and the zones' outlines come before the first ship outline. It is enough for B2 as I wrote it. What it does not cover is in N10.

**N1 in detail: how much `game-marks.png` answers.**

| Missing in round 1 | Now |
|---|---|
| A pad, its service marks, a team's pad against an open one | **Seen** (`game-marks.png`) |
| A zone's whole outline | **Seen**: two zones |
| The red of a damaging zone | **Seen** |
| A current's arrow | **Seen**, in the hurting zone |
| A gravity point's core, and a pulling (sand) point | **Seen**: both kinds |
| Sharp walls (red) and springy walls (dotted) | **Seen** |
| The sand of a pulling zone, and a whole zone that only drags or flows | Not seen. The probe's two zones have no gravity, and both hurt or bar firing |
| A gate that is not the next one (0.4 strength), a whole chevron, "I mål på … s" | Not seen |
| The soft edge's warning, the wrapping edge, the `kant-*` walls | Not seen |
| Menu values, English, the editor, W4 B3 and W4 N4 | Not seen. See "Still missing for the gate" |

Of the ten level-object and wall items, nine are now in a committed image. Missing besides those: a ship standing on a pad. I have seen that only in my scratch render (N9).

### N9. A ship on a pad still shows the pad's marks through its outline (Note)

- **What:** the marks are drawn 10 screen pixels above the pad's top (`LevelMarks.java` line 170). In my scratch render the landed ships stand over them:
  - **Ship 1, on `egen`:** the hull spans rows 341–363, with the pad's top at row 363. The marks lie on rows 351–355.
    - The yellow fuel mark (`#ffffbd`, x 497–501) sits on the ring's left side.
    - The green repair mark (x 507–511) fills the middle of the hull.
  - **Ship 2, on `allas`:** the white equipment mark fills the middle of its hull (`#ffffff` at (770, 353)).
  - The ships' lines are drawn on top, as B2 asked. But a hull and a ring are outlines, so a 5 px square shows through them.
- **Why it matters:**
  - **Player 1's mark:** player 1's ship has no mark of its own (`PlayerLook.MARKS`). With a green square in its middle, it looks like a ship with a dot in its middle, which is player 2's mark (`GameScene.java` lines 195–197). Colour still tells them apart. But FX_R14.19 asks for shape as well, and shape is all a player with red–green colour blindness has.
  - **Player 2's colour:** the fuel mark is player 2's yellow, on player 1's ring.
  - **When it happens:** this is round 1's second reason for B2, which the change of order did not reach. It happens while a ship is served on a pad, the main new action of W5. Where the marks fall depends on the zoom.
- **Action:** decide in play whether it confuses. If it does, put the marks where a landed ship cannot stand. For example, put them below the pad's top line, on the pad's block, or beside the pad. That changes `game-marks.png`.

### N10. The image tests and the unit test do not guard the gates' and the service marks' place in the order (Note)

- **What:**
  - **The unit test** finds pad tops and zone outlines before the ship. It looks at no service mark, no gravity disc and no gate. Its level has no gates.
  - **`game-race.png`** cannot catch a gate drawn over the path again. That change is 1 pixel above the tolerance of 8 levels, while `GameRenderTest` allows 46 (0.00005 of the picture).
  - **`game-marks.png`** has no ship over a mark.
- **Why it matters:** if gates or marks were drawn after the ships again, no test would fail.
- **Action:** extend the unit test with a gate, a service mark and a gravity disc. Or check in it that everything `LevelMarks.add` and `addGates` add comes before the first path.

### N11. Several new marks are told apart by colour alone (Note)

Derived from the code and the colours in `game-marks.png`. To be judged in play, and with W9's colour settings (FX_R16.10).

- **The service marks:** fuel, repair and equipment are the same 5 px square, in yellow, green and white (`LevelMarks.java` lines 173–175). Those are the colours of players 2, 1 and 3. Only the checkpoint has a shape of its own, the flag.
- **Red means several things:** a pushing core (`#e14e22`), a spiked wall (`#ff642b`), a hurting zone (`#63230f`) and player 4's colour are all `EMBER`.
- **A pulling core looks like a body:** both are a sand circle with a faint sand reach ring. A body only adds a faint fill and draws its outline at full strength, against 0.8 for the core (`SceneBuilder.java` lines 209–216). A player may take a pulling point for a moon they can hit. No image shows the two side by side.

### N12. Two things on the setup screen that no image shows (Note)

Derived from the code; not rendered.

- **The title:** the screen's title is always `setup.title`, "Duell" ("Duel"), even when "Läge" is "Lopp" (`GameFlow.java` line 498).
- **The description is not translated:** it is the level's `description`, one text in Swedish per level (`LevelDef`, `GameFlow.setupLines`). With English chosen, the setup shows Swedish under English rows.
- **Why it matters:** FX_R16.09 asks for the interface in Swedish and English. Whether a level's description is interface text is for the client to decide.

### N13. A stale `game-bastions.png` lies in the repository's render folder (Note)

- **What:** `renderProbe` does not clear `client-gdx/build/render/`. The repository's copy still holds `game-bastions.png` from round 1 (22:57, `b831b7bc…`, the rejected image). The fresh export has no such file.
- **Why it matters:** anyone who copies the folder wholesale into `golden/` installs a rejected image that no test reads.
- **Action:** copy the three images by name, or clear the folder before rendering.

## Still missing for the gate

From the images' side, these remain before `/vaggrind W5`:

1. **The menu values.** No image shows these:
   - the modes "Lopp" and "Lopp, först i mål";
   - the equipment "jagare, broms" and "jagare, ingen utrustning";
   - 0–3 bombs;
   - a race setup with Kanalen's four-line description, and its "Duell" title (N12);
   - the player's own levels, "{0} (egen)", and the notice "En egen bana gick inte att läsa: {0}" (`ec7b6ba`).

   Either probe images, or items on the human check.
2. **English screens.** No probe image is in English, and FX_R16.09 is `pågår`. The longer English values are unseen: "Race, first past the post", "fighter, no equipment", "Mass … Acceleration …", "Out of bounds – turn back". The level descriptions stay Swedish (N12).
3. **The eight rings from W4 (W4 B3).**
   - Still no image with eight bending fronts.
   - The probe draws eight only to time them. This render's `timing.properties` says `rings=8` at 1920 × 1080, 0.681 ms a frame on Apple M1.
   - FX_R14.03 and FX_R14.04 are `pågår`. The W4 gate report lists the image among the tests still due (`W4/grindrapport.md` lines 42 and 72).
   - W4 N4 is also still in no image: explosion parts, sparks, shield marks and the shake.
4. **The editor.** The plan puts the editor screen in `client-gdx` in W5. At `ae56872` only `editor-core` exists, so there is no image of it to review.
5. **Gates and edges:** a gate that is not the next one, a whole chevron, the finish line, and the soft and wrapping edges (N1).

The gate also needs the human check, signed by the client.

## What I checked

**Run:**

- `caffeinate -dimsu ./gradlew :client-gdx:renderProbe --rerun` in the repository at `ae56872`, clean tree: exit code 0 (23:20), 24 images written.
- `git archive ae56872` into a scratch directory, then the same render there: exit code 0. All 24 SHA-256 sums are equal to the repository's.
- In that export, `./gradlew :client-gdx:renderTest --rerun --continue`: 30 tests, 1 failed (above).
- The SHA-256 of all 12 references, against today's render. The 10 images without a reference, against the sums I kept from round 1's export of `4cc48b6`.
- The scratch render for B2 and N9, from a second export of `ae56872` with start points moved. It is not a candidate reference.
- The log's "levels/flyglabb.json: the file is missing" and the "ljud" lines appear in every render. They are the intended failure scene (`lab-failure.png`) and the probe's missing audio device.

**Measured** with my own Java programs, outside the repository:

- pixel differences against round 1's images and the references, with and without the 8-level tolerance;
- the colours and extents of every object in `game-marks.png` and of the changed parts of `game-race.png`;
- the positions computed from `markers.json`, `kanalen.json` and the drawing code, against the images;
- size and alpha of all 24 images.

**Looked at:**

- the three images at full size, and round 1's race and setup images beside them;
- enlargements: the setup's description (3×); both pads (5×); the walls and zones (3×); the ships (10×); the radar (5×); the right display block (4×);
- in the scratch render: the landed ships (12×) and the ship in the gate (12×).

**Read:**

- the diffs of `059eec4`, `a8f6702` (Kanalen), `4888d93` and `ec7b6ba` (texts), and `RenderProbe.java` since `4cc48b6`;
- `GameScene.java` lines 28–104 and 146–209, `GameView.java` lines 520–619, `LevelMarks.java`, `SceneBuilder.java` lines 183–260, `Palette.java` and `PlayerLook.java`;
- `GameRenderTest.java`, and in `RenderChainTest.java` and `ImageDiff.java` the tolerance and the comparison;
- the test `padsZonesAndGravityPointsAreDrawnSoThatTheirUseCanBeSeen`;
- `markers.json`, `kanalen.json`, and the descriptions of all eleven levels; `sv.json` and `en.json` (setup and display keys);
- the requirements FX_R01.08, FX_R07.03.03/.08/.09/.10, FX_R07.05, FX_R07.06, FX_R07.08, FX_R08.10, FX_R14.03, FX_R14.04, FX_R14.17, FX_R14.19, FX_R16.04 and FX_R16.09;
- the W5 part of `genomforandeplan.md`, `W5/banor.md` on Tvillingarna, `W4/grindrapport.md`, and my round 1.

**Assumed, not checked:**

- that the probe renders the same on other `macos-aarch64` machines;
- that the dots inside the two rings in `game-marks.png` are stars.

**Not done:** I did not run `check` or `run`. I changed no file in the repository except this report, copied no image into the golden folder, and made no commit.

## What a person must see in play

A still image cannot show motion. Points 1 and 2 are new or changed since round 1. The rest of round 1's list (`bilder.md`, "What a person must see in play", points 2–6) still applies.

1. **Land on a pad** (Gruvan, Bastionerna or Snålskjutsen), with and without a second player:
   - Can you see your own ship and its nose while the service marks sit inside it (N9)?
   - Does player 1 on a pad look like player 2?
   - Can you tell fuel, repair and equipment apart without reading the colours (N11)?
2. **The probe's objects in play:**
   - Can you tell a pulling point from a small moon?
   - Can you tell a pushing point from a spiked wall and a hurting zone (N11)?
   - Do you notice a gravity point's faint reach (N8)?
3. **The setup:** step through every mode and level. Check that each description reads whole, including Kanalen's four lines, and that the title fits a race (N12). Then do the same in English.
