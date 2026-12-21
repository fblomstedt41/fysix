# Image review, wave W5, gate round 3: `lab-screen.png` and `editor.png` at commit 90255f4

Reviewer: `bildgranskare`. Date: 2026-12-02. Platform: macOS 26.2, Apple M1 (`macos-aarch64`). Commit `90255f4`, on `main`. `git status` was empty when I started. This report is the only file I wrote in the repository. My earlier W5 rounds are `bilder.md`, `bilder-runda-2.md`, `bilder-lab-screen.md` and `bilder-grind.md`.

**Verdict: 0 Obstacles (*Hinder*), 0 Defects (*Brister*). B1 is closed. N14 is half answered. N15, N16, N17 and N18 still hold. Four new Notes: N19 to N22. Both images are approved as references. A third image, `game-race.png`, has also changed. Its test still passes, and I approve the new render as its reference (N20).**

| Image | Verdict | SHA-256 |
|---|---|---|
| `lab-screen.png`, "(60 till nedanför)" | **Approved** | `a06d863db9e621b688feeb0e5605936fde1d42eb4c83bea36bb14eb1eef1116d` |
| `editor.png` (new reference) | **Approved** | `03fc8b7086e56ca7379718b636bb1815ae63cf25a75d02a1d974b9a843c45828` |
| `game-race.png` (not asked; see N20) | **Approved** as a replacement | `9ee4cfc7732e01a61589942c782e9ac63f4902409046c3fae76cd5e7a0b0ed1c` |

**How to install them.**

- Copy the images in one commit of type `golden`. Each must have exactly the sum above. An image with any other sum needs a new review.
- **Copy from the W5 worktree's render folder, or from a new render at `90255f4`. Do not copy from the repository's own `client-gdx/build/render`.** That folder still holds the render of `e854ee2`: `editor.png` `c7c96dfd…` (the B1 image), `lab-screen.png` `c3513904…` (the current reference) and `game-race.png` `8a288d0f…` (the current reference). It also still holds the stale `game-bastions.png` (N13).
- I got the same sums twice: in the caller's render in the W5 worktree, and in my own render of a `git archive` export of `90255f4`. All 25 images match.
- **The test for `editor.png`** belongs in the same commit, as I said in round 2. Two Javadoc lines in `RenderProbe` need updating with it:
  - line 393 still says "with the level given a name and a mode", which the method does not do;
  - lines 76–77 say "no reference image yet", which will no longer be true.

**The image test.** In the export, `./gradlew :client-gdx:renderTest --rerun --continue` ran 32 tests, and 1 failed:

- `FlightLabRenderTest.theLabScreenWithMeasurementsAndPanelMatchesItsReference`, with `differingPixels=105, maxChannelDifference=229`. That agrees with the caller's figures and with my own count of pixels more than 8 levels off.
- `game-race.png` differs from its reference in 18 pixels. Its limit is 46 (`GameRenderTest.java` line 20, 0.005 %), so it passed. See N20.

## `lab-screen.png`: approved as reference

**What changed:**

- 127 pixels differ from the reference (`c3513904…`), and 105 of them by more than 8 levels. The largest channel difference is 229.
- All of them lie in x 33–48, rows 592–603: the two digits of the count line. "(59 till nedanför)" became "(60 till nedanför)".
- The other 921,473 pixels are identical: the measurements, the 24 rows of the panel, the help line, the ship, its exhaust and its path.

**The text is whole:**

- I looked at the line at 8×, old and new side by side, with a difference mask.
- "60" is whole and readable, in the panel's yellow, and in the same place as "59" was.
- The rest of the line ("till nedanför)") is unchanged, pixel for pixel.

**The number is right:**

- The probe reads its own frozen tuning file (`client-gdx/src/test/resources/probe/data/tuning.json`, format 1, 18 values).
- `0990515` added `race.lostTime` (12) to `TuningV4ToV5.java`. Like the six values before it, it is added only if missing.
- I read the frozen file through `Formats.readTuning`, from the `format.jar` built in my export: version 5, 84 values. The 24th is `camera.baseView`, the panel's last visible row. That leaves 84 − 24 = 60 below.
- The shipped `assets/data/tuning.json` also has 84 values and contains `race.lostTime: 12`.

**Why approved:** the only change is the count. It goes from 59 to 60, and that is what the probe's data now give. Everything I judged at earlier gates is the same pixel for pixel: the ship and its heading (FX_R08.10), the exhaust behind the hull, and the text.

## `editor.png`: approved as reference; B1 closed

**How the probe gets there** (`RenderProbe.renderEditor`, from line 394): unchanged since round 2.

1. It opens Tvillingarna, turns the field on and chooses `lillmånen`.
2. It renders a frame.
3. It presses "Hela banan" (fit), puts the mouse at (300, 300) and renders again.

The image is 1280 × 720, with alpha 255 in every pixel.

**What changed since round 2's image (`c7c96dfd…`):**

| Area | Change |
|---|---|
| Title, both button bars, status line and help (rows 0–72 and 654–719) | None: 0 pixels differ. |
| Right panel | Two new rows at the top (rows 73–129): the level choice with "Öppna", and a name field with "Spara som egen". Below them, rows 130–653 are exactly round 2's rows 73–596 moved down 57 px (0 pixels differ). The scrollbar thumb still spans rows 73–478 of 73–653. |
| Canvas | The level is fitted into the band above the overview map, and the map has a ground and a frame. Details below. |

**The canvas, against `tvillingarna.json`.** I took the camera from the frame walls:

- x 0 is at column 132, x 60 at 136 and x 9000 at 741.
- y 6000 is at row 95, y 5940 at 99 and y 0 at 501.
- That gives 0.0677 px per e (round 2 had 0.0862). The level's centre is at (436.5, 298).
- This agrees with the new fit (`EditorModel.fit`, line 594 on): 0.9 × (581 − 130) / 6000 = 0.0677, for a canvas 581 px high and a map 130 px high. The level is centred in the band above the map.

| Object | Computed | Seen |
|---|---|---|
| `väster`, (2800, 3000), radius 320 | centre (321.5, 298), radius 21.7 | sand disc outline from x 300 to row 320 |
| `öster`, (6200, 3000) | centre (551.5, 298) | disc outline ends at x 573 |
| `lillmånen` at phase 90°, 1000 e above `öster`, radius 90 | (551.5, 230.3), radius 6.1 | disc from row 224; its orbit circle passes through its centre |
| The chosen moon's box | round (551.5, 230) | `#e5d98a`, x 537–566, rows 216–244 |
| The moon's orbit | radius 67.7 round `öster`: x 484–619, rows 230–366 | `#473722`, x 484–619, rows 231–366 |
| Reach, 2600 e for the planets | 176 px: x 145.5–727.5, rows 122–474 | grey `#524e51`, x 146–727, rows 122–474 |
| The four start points | (192.9, 162.7), (680.1, 433.3), (192.9, 433.3), (680.1, 162.7) | green noses centred on (193.5, 162), (679.5, 434), (193.5, 434), (679.5, 162). At 10×, the one at (900, 5000) points down and to the right, as −30° should. |

Everything is within a pixel of my computation. The image is the right way up: the start point at y 5000 is near the top, and the moon at phase 90° is above its planet. Nothing is black or broken.

**The overview map** (x 6–205, rows 524–653; `MAP_WIDTH` 200, `MAP_HEIGHT` 130):

- Inside it are only the map's own drawing: the level's frame walls in blue, the two planets, the moon and the four start dots. Each is where round 2 found it, within a pixel of 0.0217 px per e.
- The map's ground is `#000005`, the same as the canvas.
- The map's own grey frame (`#7f7f8c`) is drawn on its right side (column 205, all 130 rows) and along its top (row 524), where the map's top wall line is drawn over it. See the remark under B1.
- The canvas's view frame is not in the map. At this view the canvas shows more than the level, so the view frame falls outside the map (computed, not seen; as in round 2).

**The panel:**

- I looked at the new rows at 2× and 5×. "levels/tvillingarna.json" with its drop-down arrow, "Öppna" and "Spara som egen" are whole and readable, and the "Ö" is drawn.
- The "Öppna" button ends at x 1261, and the scrollbar starts at 1262.
- The name field is empty (N22).
- Below the new rows, the properties are round 2's, unchanged: "Egenskaper: lillmånen (kropp)" and its 15 rows.
- Then come "Föremål", "Sök" and six list rows. The sixth, "öster (kropp)", is now cut by the panel's bottom edge (row 653) rather than by the list's own scroll area.
- "Fel och varningar" and "Inga fel." are no longer in view (N19).

**Why approved:**

- The image is right way up, complete and whole.
- Every object is within a pixel of where the file puts it.
- All its text is whole, inside the picture and readable.
- It renders the same in two separate renders.
- The fix for B1 shows as intended (below).
- What it does not show is the same list as in round 2 (`bilder-grind.md`, "What it does not show"). Of the panel items in that list, only the open and save rows are now in view; the readings and the time slider are still out of view.

## Checklist (chapters 8, 14 and 16)

| Question | `lab-screen.png` | `editor.png` |
|---|---|---|
| Right way up, complete, no black or broken areas | Yes; identical to the reference outside the two digits | Yes; y up and angles counter-clockwise, as above; the map no longer overlaps anything |
| Own ship and its heading visible (FX_R08.10) | Yes, unchanged: green triangle at about (637, 358) with its white arrow. Not at the least zoom. | No ship. The start points show their heading. |
| Players and teams told apart by colour and shape (FX_R14.19) | One ship; not applicable | Not applicable |
| Ships and shots above particles and smoke (FX_R14.17) | Unchanged from the reference | Not applicable |
| Interface undistorted when the world is distorted (FX_R14.03) | No wave; `RenderChainTest` passed | No wave |
| Text whole, inside the image, readable | Yes (W4 N2's star in "0:200" still stands) | Yes. The help item "Home hela banan" is still split across two lines (N15). |

## Findings

### B1. The overview map drawn over the canvas with no ground of its own: **closed**

**Seen in the image:**

- At the fitted view nothing of the level lies under the map. The level's lowest pixel is row 501 and its reach circles end at row 474. The map starts at row 524.
- The start point at (900, 1000), which round 2 found under the map, is at (193, 433), clear of it.
- Inside the map's rectangle, the only colours are the map's own: the background, the map's walls, planets and start dots, and its grey frame. Nothing of the canvas shows through it.
- The map and the level are now clearly two things. A band of 22 empty rows lies between them, and they are drawn at different scales.

**Read in the code and tests, not seen:**

- `EditorCanvas.overview` (line 357 on) first fills the map with squares of `Palette.BACKGROUND` at full strength, covering all 200 × 130 px. It then draws the frame.
- `EditorScreen.render` (line 318 on) asks for the map before the canvas. So the map's height is known before a newly opened level is fitted, and the first view after opening is fitted clear of the map. The probe presses "Hela banan" after a first frame, so the image does not itself show the first view.
- `EditorWindowTest.theOverviewMapHasABackgroundOfItsOwnAndAFittedLevelLiesClearOfIt` checks the ground and the fitted level's lower edge. I read the test; I did not run it.
- **Not seen:** that the ground hides something. At this view nothing lies under the map, and its ground has the canvas's colour. A person should pan the level under the map in the human check.

**Remark, not a finding:**

- The map's grey frame shows only on its right side. Its top coincides with the map's top wall line, and its left and bottom sides are not drawn.
- The left and bottom sides lie on the canvas's own edges, so there is nothing there to set apart.
- In a level without a frame wall along its top, the grey top line would show.

**The price of the fix:** the fitted level is drawn 21 % smaller than in round 2 (0.0677 against 0.0862 px per e). It fills 609 × 407 px of a canvas of about 861 × 581, and the strip right of the map stays empty. That is the fix that round 2 offered as one option. Whether the level is still easy to work with at this size is for the human check.

### N14. Half of the right panel is out of sight at the default size: **half answered**

- **Answered:** "Öppna" and "Spara som egen" are now the first two rows, in view (`6b97372`).
- **Still out of view:**
  - the readings "Vid markören" (FX_R11.25, which is `klar`), the pass's speed, and the time slider "Speltid (s)" (FX_R11.08);
  - the chosen object's row in the list (`lillmånen`, the seventh).
- **Newly out of view:** the problems list (N19).

### N15. The help line breaks inside an item and leaves out keys: **still holds**

- The help, status and title rows are identical to round 2's, pixel for pixel. `editor.help` in `sv.json` (line 236) is unchanged.
- It still breaks between "Home hela" and "banan".
- It still leaves out Ctrl+N, Ctrl+S, plus and minus, which `docs/adr/0058` line 124 says it lists.
- The smaller points still hold:
  - the title and status name the file, not the level, and so does the new level choice;
  - "e/s2" is written for e/s²;
  - the grey buttons are faint.

### N16. An orbiting body's panel shows a place it is not at: **still holds**

- The property rows are round 2's, pixel for pixel, moved down 57 px.
- `lillmånen` is drawn at (6200, 4000), but the panel shows x 0, y 0, "Mitt x" 0 and "Mitt y" 0.

### N17. The field's arrows are mostly ticks, and lie across the planets: **still holds, in a new form**

**Seen at 4×:**

- Away from the planets, most arrows are still dots or ticks of 1 to 5 px.
- At the new scale, one sample point falls inside each planet instead of four:
  - in `väster` its arrow runs from about (311, 309), through the centre, to a head at about (328, 292);
  - in `öster` it runs from about (563, 309) to a head at about (545, 292).
- So each planet has one arrow across it whose head lies beyond the centre. Read from its head, it points away from the planet.
- Round 2 had an X of four arrows meeting at each centre.
- There are still no red arrows and no engine boundary. Tvillingarna's pull never beats the Fighter's engine.

**Action:** unchanged. The human check judges whether the field reads at the fitted view. Leaving out samples inside a body would remove the misleading arrow.

### N18. The editor's text has one fixed size: **still holds**

- Derived from the code; not seen.
- `EditorSkin.java` lines 36–37 still use libGDX's unscaled `new BitmapFont()`. The file has not changed since `13c5559`.
- So the text-size setting (FX_R16.15) does not reach the editor.

### N19. The problems list is now out of view at the default window size (Note)

- **What:** the two new rows pushed the panel down 57 px. "Fel och varningar" and "Inga fel." were at rows 612–644 in round 2. They would now be at about rows 669–701, below the panel's bottom (row 653). Round 2 had them in view.
- **Why it matters:**
  - FX_R11.12 (`pågår`) asks the editor to check the level and list errors.
  - The list is the only place a problem shows while editing (`EditorModel.problems`, line 1065).
  - Of the status messages `EditorModel` sets, only two speak of the check: on saving, "saved but not offered" (`editor.savedNotOffered`, line 931), and when test play is refused (`editor.testRefused`, line 1014).
  - So a builder who puts a start point in a wall sees nothing at the default size until scrolling.
- **Action:** the human check decides. Two possible fixes: put the problems above the object list, or show their count in the status line or the title. Either changes `editor.png`.

### N20. `game-race.png` has changed, and its test does not notice (Note)

- **What:** 18 pixels differ from the reference, all by up to 125 levels, in x 579–591, rows 675–677.
  - On the radar, the grey 3 × 3 dot of gate 7 moved from x 579–581 to x 589–591.
  - `0990515` moved Kanalen's gate 7 (`västra-utfarten`) from x 1100 to x 1700. At the radar's scale (about 0.0178 px per e) that is 10.7 px.
  - I computed the dot's place on the radar: x 590, row 676. Gates 8 and 9 at y 1400 sit on the same row, at x 649 and 702. Both match the image.
  - Nothing else in the image changed.
- **Why it matters:**
  - The limit is 46 pixels, so the test passes. But the reference now shows a gate where the level no longer has one.
  - The 18 pixels also count against the limit. A later regression in the race view of up to 28 pixels would pass unseen.
- **Verdict:** the change is exactly the intended level change. The new render (`9ee4cfc7…`) is approved as the reference.
- **Action:** install it in the same `golden` commit.

### N21. The lab screen changes whenever a migration adds a tuning value (Note)

- **What:** `RenderProbe` (lines 236–238) reads frozen copies "so that the images change only when the drawing does, not when a shipped value is tuned".
  - The frozen tuning file is format 1, and the migrations add every new value to it.
  - So each new tuning value changes `lab-screen.png`: 40 to 53 (W4), 53 to 59, and now 59 to 60.
- **Why it matters:** each new value means a failing image test and a `golden` commit, though nothing drawn has changed.
- **Outside this review:** `0990515` added the value to the existing `TuningV4ToV5` migration, without a new format version. So two files that both say format 5 can differ. That is for `arkitekturvakt`; I have not checked what reads such a file.
- **Action:** none for this image.

### N22. The name field for "Spara som egen" has no label or hint (Note)

- **What:** at rows 101–122 the panel shows an empty text field, left of "Spara som egen", with no hint of what to type (`EditorScreen.java` line 68, a plain `VisTextField`). An empty name gives the status `editor.badName` (`EditorModel`, about line 904).
- **Why it matters:** this is the first time the field is in view. A person sees an empty box at the top of the panel. Probably it will be read as the name to save under.
- **Action:** decide in the human check. A hint text such as "namn på egen bana" would settle it.

### Earlier Notes not asked about

- N1 to N13 are unchanged by this round, as far as these images go. N13 still stands: the repository's render folder still holds `game-bastions.png` (`b831b7bc…`).
- The ten images without a reference have the same SHA-256 as at `e854ee2`: `distorted`, `norings`, `lab-dense`, `lab-start-dense`, `lab-liftoff`, `lab-object-before`, `lab-object`, `lab-failure`, `lab-blast` and `lab-blast-flat`.
- Of the 14 references, 12 are byte-identical to today's render: `chain`, `game-marks`, `game-menu`, `game-pause`, `game-setup`, `game-shared`, `game-split`, `lab-start`, `lab-wide`, `lab`, `screen` and `world`. The other two are `lab-screen` and `game-race`, above.
- All 25 images have alpha 255 in every pixel and their usual sizes.

## One line per image

| Image | Reference? | Verdict | Reason |
|---|---|---|---|
| `lab-screen.png` | yes, changes | **Approved** | Only the count changed, from 59 to 60. That is what the probe's 84 values leave below 24 rows. The text is whole. |
| `editor.png` | no, new | **Approved** | The level is fitted clear of the map, and the map shows only its own drawing (B1 closed). Every object is within a pixel of the file. The text is whole and readable. It renders the same twice. |
| `game-race.png` | yes, changes (test still passes) | **Approved** | Only gate 7's radar dot moved, by the 600 e that `0990515` moved the gate (N20). |
| The other 12 with references | yes | Approved | Byte-identical to their references. |
| The 10 without references | no | Approved | Unchanged since `e854ee2`; my earlier judgements stand. |

## What I checked

**Run:**

- `git archive 90255f4` into a scratch directory outside the repository, then `caffeinate -dimsu ./gradlew :client-gdx:renderProbe --rerun` there: exit code 0, 25 images. All 25 SHA-256 sums are equal to the caller's render in the W5 worktree (also at `90255f4`).
  - The log has the expected "levels/flyglabb.json: the file is missing" (the failure scene) and the "ljud" lines (no audio device in the probe).
  - VisUI's libGDX version warning appears too, as in round 2.
- In the export, `./gradlew :client-gdx:renderTest --rerun --continue`: 32 tests, 1 failed (above).
- `Formats.readTuning` from the export's `format.jar` on the probe's frozen tuning file and on the shipped one: 84 values each.

**Measured** with my own Java programs, outside the repository:

- pixel differences, with and without the 8-level tolerance, of `lab-screen.png` and `game-race.png` against their references, and of `editor.png` against round 2's image;
- per region: title, bars, canvas, panel, and status with help;
- the panel against round 2's moved down 55–59 px (0 pixels differ at 57);
- colour histograms and extents of the canvas and the map, the map's grey frame pixel by pixel, the scrollbar column and the "Öppna" row;
- positions computed from `tvillingarna.json` and `kanalen.json` against the images;
- size and alpha of all 25 images.

**Looked at:**

- `lab-screen.png`, `editor.png`, `game-race.png` and round 2's `editor.png` at full size;
- enlargements:
  - the count line, old and new, with a difference mask (8×);
  - in `editor.png`: the frame corners (10×), the map (4× and 16×), both planets with their arrows (4×), a start point (10×), the panel in three parts (2×) and the file buttons (5×);
  - the race radar, old and new (8×).

**Read:**

- the diffs of `6b97372`, `5b5af7e` and `0990515` in the parts that draw, and their effect on levels and tuning;
- `RenderProbe.java` (the class Javadoc, `renderEditor`, the race scene);
- `EditorScreen.java` (`side`, `render`, `paint`), `EditorCanvas.java` (`field`, `overview`), and `EditorModel.java` (`canvas`, `overview`, `fit`, `opened`, `problems`);
- `EditorSkin.java`, `DrawList.Dot`, `FlightLabRenderTest.java` line 69 and `GameRenderTest.java` line 20;
- the new test in `EditorWindowTest`;
- `sv.json` lines 162, 236 and 240;
- `docs/adr/0056` (addendum) and `docs/adr/0058` line 124;
- FX_R11.02, .06, .07, .08, .12, .17, .25, .26 and .27 in `krav.yaml`.

**Assumed, not checked:**

- that the probe renders the same on other `macos-aarch64` machines;
- that the editor looks the same in the game's window as in the probe's frame buffer;
- that the map's ground hides what lies under it (read in the code, not seen).

**Not done:** I did not run `check` or `run`, and I did not open the editor by hand. I changed no file except this report, copied no image and made no commit.

## What a person must see in play

A still image cannot show motion or handling. Round 2's list (`bilder-grind.md`, "What a person must see in play") still applies, with these changes:

1. **The map (B1):** pan or zoom so that part of the level lies under the map. Does the map hide it fully? Does a click in the map move the view, and is the view frame clear in the map when zoomed in?
2. **The fitted level:** open several shipped levels. Is the level, now drawn smaller above the map's band, still easy to work on at 1280 × 720?
3. **Problems (N19):** put a start point in a wall at the default window size. Do you notice that the level has an error without scrolling the panel?
4. **Saving (N22):** without being told, can you save a shipped level as your own from the new top rows?
5. **The field (N17):** do the arrows across the planets mislead?
