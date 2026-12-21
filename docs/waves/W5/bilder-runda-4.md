# Image review, wave W5, gate round 4: `game-race.png` at commit 2f9d492

Reviewer: `bildgranskare`. Date: 2026-12-02. Platform: macOS 26.2, Apple M1 (`macos-aarch64`). Commit `2f9d492`, on branch `w5`, in the W5 worktree. When I started, `git status` there showed `README.md` modified and `docs/waves/W5/grindrapport.md` and `docs/waves/W5/omfang.md` untracked. Those are not mine, and none of them affects drawing. This report is the only file I wrote in the worktree. My earlier W5 rounds are `bilder.md`, `bilder-runda-2.md`, `bilder-lab-screen.md`, `bilder-grind.md` and `bilder-runda-3.md`.

**Verdict: 0 Obstacles (*Hinder*), 0 Defects (*Brister*). `game-race.png` is approved as the reference, with SHA-256 `0e1ac12318c98e3dd0020a6473cf5026a0c9effb860b63132daee168ebcf30d8`. The only change is that the radar dots for gates 4 and 6 moved, each exactly as far as the level file moved its gate. N20 (round 3) still holds and now has a clearer example. One new Note: N23.**

| Image | Verdict | SHA-256 |
|---|---|---|
| `game-race.png` | **Approved** as a replacement for `9ee4cfc7…` | `0e1ac12318c98e3dd0020a6473cf5026a0c9effb860b63132daee168ebcf30d8` |

**How to install it:**

- Copy it in its own commit of type `golden`. Its sum must be exactly the one above. An image with any other sum needs a new review.
- Copy from the W5 worktree's `client-gdx/build/render/game-race.png`, or from a new render at `2f9d492`. Both have the sum above.
- **Do not copy from the main checkout's `client-gdx/build/render`.** It is at `90255f4` and holds `8a288d0f…`, the reference on `main`.
- No other image changed. All 25 images of my render at `2f9d492` match the caller's render byte for byte. 24 of them match round 3's render of `90255f4`; only `game-race.png` differs. Of the 15 references in the worktree, 14 match today's render byte for byte; only `game-race.png` differs.

## `game-race.png`: approved as reference

**What the image should show** (`RenderProbe.java` lines 544–566, and the test `GameRenderTest.aRaceInTheCanalShowsTheNextGateTheCurrentAndTheRaceDisplay`, lines 107–111):

- a race alone on Kanalen, 90 frames after the start, at 1280 × 720;
- the ship, the race display ("Port 1 av 9"), the next gate and the radar.

**What changed against the reference (`9ee4cfc7…`):**

- 36 pixels differ: exactly four 3 × 3 squares. With and without the test's tolerance of 8 levels, the count is the same. The largest channel difference is 125.
- Every other pixel is identical, 921,564 of them. That covers the whole world view, the ship and its path, the race display, the off-screen arrows and the rest of the radar.
- Each changed pixel goes from the radar ground (`#000004`) to gate grey (`#727481`), or back. That grey is the colour of every other gate dot. In the new image I sampled the dots of gates 2, 3, 5, 7, 8 and 9 and found the same grey. Gate 1, the next gate, is the larger white dot (`#e5eaff`) at (587, 585), unchanged.

**Where the dots should be.** I took the radar's geometry from `Radar.map` (`Radar.java` from line 128):

- side 0.22 × 720 = 158.4 px; left edge (1280 − 158.4) / 2 = 560.8; bottom margin 10;
- scale 158.4 / 9000 = 0.0176 px per e. The level's 8000 e height is 140.8 px, centred, so y 0 lies at 18.8 px from the bottom;
- image row = 720 − y. A 3 px gate dot covers the pixels its centre ± 1.5 falls on.

| Gate | In `kanalen.json`, before → after | Computed centre, before → after | Seen in the image, before → after |
|---|---|---|---|
| 4 `östra-utfarten` | (7900, 4000) → (7350, 4000) | (699.8, 630.8) → (690.2, 630.8) | x 698–700 → x 689–691, rows 629–631 in both |
| 6 `västra-kröken` | (1000, 3500) → (1000, 3000) | (578.4, 639.6) → (578.4, 648.4) | rows 638–640 → rows 647–649, x 577–579 in both |
| 3 `östra-kröken` | (8000, 5300), only its width changed | (701.6, 607.9), unchanged | unchanged; grey at (701, 607) |
| 5 `mellanrännan` | (4500, 4000), only its width changed | (640.0, 630.8), unchanged | unchanged; grey at (640, 630) |

Every moved dot lands on the pixels the computation predicts. So the moves are 550 e west for gate 4 and 500 e south for gate 6, as the commit says.

**Why the widths do not show:**

- The radar draws a gate as a dot only, so a new width changes nothing there.
- In the world view, the radar's view frame (x 563–588, rows 585–599) puts the camera at about x 100–1550 and y 5800–6600. Gates 3 to 6 lie far outside that: x 4500 and beyond, or y 5300 and below.
- The world view is identical to the reference, pixel for pixel. By my estimate of the camera, the white vertical line at x 1228 is gate 1 (x 1500). It is unchanged.
- So no gate whose width changed is in view (N23).

**The other drawing change in the commit does not show here.** `2f9d492` also changed `SceneBuilder.addPath`: a predicted path that wraps is now broken into pieces (`addLine`).

- Kanalen's edge is `wall`, so this path does not wrap.
- The green path from the ship to the right edge is identical to the reference, pixel for pixel.
- None of the 25 images shows a path broken at a wrapping edge. `PathLineTest.aPathThatWrapsIsDrawnInPiecesAndNeverStreaksAcrossTheField` in `client-core` covers it. I read that it exists; I did not run it.

**The image test.** I ran it in my export (reference `9ee4cfc7…`, render `0e1ac123…`):

- `GameRenderTest.aRaceInTheCanalShowsTheNextGateTheCurrentAndTheRaceDisplay` passes.
- 36 pixels differ, against a limit of 0.00005 × 921,600 = 46 (`GameRenderTest.java` line 20).
- All 33 image tests pass: `RenderChainTest` 10, `FlightLabRenderTest` 16, `GameRenderTest` 7.

**Why approved:**

- The only change is the two moved gate dots, each where the level now puts its gate.
- Everything else is the image I approved in round 3, pixel for pixel. Round 3's judgement of the ship, the race display, the arrows and the text still stands.
- It renders the same in two separate renders: the caller's, and mine from a `git archive` export of `2f9d492`.

## Checklist (chapters 8, 14 and 16)

| Question | `game-race.png` |
|---|---|
| Right way up, complete, no black or broken areas | Yes. The radar has the north channel and the start at the top left and the goal at the bottom right, as in the file. The new dots lie inside their channels. Alpha is 255 in every pixel; the size is 1280 × 720. |
| Own ship and its heading visible (FX_R08.10) | Yes, unchanged: green ship at (640, 360) with its arrow pointing right. Not at the least zoom. |
| Players and teams told apart by colour and shape (FX_R14.19) | One ship; not applicable. |
| Ships and shots above particles and smoke (FX_R14.17) | No particles in view; unchanged from the reference. |
| Interface undistorted when the world is distorted (FX_R14.03) | No wave in this scene. The radar is drawn in the pane's own pixels, unchanged. |
| Text whole, inside the image, readable | Yes. The display's seven rows, the last of them the race row "Port 1 av 9   Tid 1.5 s", are identical to the reference. |

## Findings

### N20. The race image test does not notice moved gates: **still holds, clearer now**

- **What:** each moved gate dot changes 18 pixels. This round two gates moved, 36 pixels differ, and the test still passes with its limit of 46. A third moved gate (54 px) would fail it; one or two do not.
- **Why it matters:** until the reference is replaced, it shows gates 4 and 6 where the level no longer has them, and the test does not say so. Once this image is installed, the reference matches the level again.
- **Action:** none for this gate. If the race view should catch a moved gate, it needs a check that does not count pixels, for example on the radar's draw list in `client-core`.

### N23. No image shows the widened gates (Note)

- **What:** commit `2f9d492` widened gates 3 to 6 so that each reaches from wall to wall (the level critic's B8). None of the 25 images shows that:
  - the radar draws gates as dots;
  - the world view of `game-race.png` shows only gate 1;
  - `editor.png` shows Tvillingarna.
- **What I checked, from the file only and not seen:** I compared each gate's line with the walls in `kanalen.json`. A gate's line runs across its heading, half its width to each side (`Race.java` lines 108–109).
  - gate 3, (8000, 5300), heading 270°, width 1200: x 7400–8600. `vallen-övre` ends at x 7400 (y 4800–5800), and `kanten-öst` begins at x 8600 (y 3200–7400).
  - gate 4, (7350, 4000), heading 180°, width 1600: y 3200–4800. `vallen-nedre` has its top at y 3200 (x 1600–9000), and `vallen-övre` has its bottom at y 4800 (x 0–7400). Both walls are there at x 7350.
  - gate 5, (4500, 4000), width 1600: y 3200–4800, between the same two walls.
  - gate 6, (1000, 3000), heading 270°, width 1200: x 400–1600. `kanten-väst` ends at x 400 (y 600–4800), and `vallen-nedre` ends at x 1600 (y 2200–3200).
  - So by the numbers, each of the four lines reaches exactly from wall to wall.
- **Why it matters:** whether a gate reads as spanning the channel on screen is not shown by any image or by me.
- **Action:** the human check (below).

### Earlier Notes not asked about

- N1 to N19, N21 and N22 are unchanged by this round, as far as this image goes.
  - The other 24 images are byte-identical to round 3's render.
  - `editor.png` and `lab-screen.png` are byte-identical to the references installed in `fa2addb`.

## One line per image

| Image | Reference? | Verdict | Reason |
|---|---|---|---|
| `game-race.png` | yes, changes (test still passes) | **Approved**, `0e1ac123…ebcf30d8` | Only the radar dots of gates 4 and 6 moved, to the pixels the level's new coordinates give. Everything else is identical to the reference approved in round 3. |
| The other 14 with references | yes | Approved | Byte-identical to their references in the worktree. |
| The 10 without references | no | Approved | Byte-identical to round 3's render; my earlier judgements stand. |

## What I checked

**Run:**

- `git archive 2f9d492` into a scratch directory outside the repository, then `caffeinate -dimsu ./gradlew :client-gdx:renderProbe --rerun` there.
  - Exit code 0, 25 images, written at 10:23:46.
  - All 25 SHA-256 sums equal the caller's render in the W5 worktree.
  - The log has the usual "ljud" lines (no audio device in the probe) and VisUI's libGDX version warning.
- In the export, `./gradlew :client-gdx:renderTest --rerun --continue`: 33 tests, 0 failures.

**Measured** with my own Java programs, outside the repository:

- every differing pixel between the reference and the new image, with its old and new colour, with and without the 8-level tolerance;
- the colour of all nine gate dots in the new image, and the edges of the radar's view frame;
- the radar positions computed from `Radar.map` and `kanalen.json`, against the image;
- size and alpha of both images;
- SHA-256 of all 25 renders, of round 3's render and of the 15 references.

**Looked at:**

- the new image and the reference at full size;
- the radar of both at 5×, and a difference mask of it at 5×. Red appears only at the four squares.

**Read:**

- the diff of `kanalen.json` in `2f9d492`;
- the drawing parts of `fa2addb..2f9d492`: `SceneBuilder.java`, `GameScene.java` and `EditorCanvas.java`, plus the wrap in `World.java`;
- `Radar.java` (`build`, `map`), `Camera.REFERENCE_HEIGHT`, and `Race.java` lines 108–109;
- `RenderProbe.java` (the class Javadoc and the race scene, lines 544–566);
- `GameRenderTest.java` (lines 20 and 107–111) and `RenderChainTest.assertMatchesReference`;
- the names of the tests in `PathLineTest`;
- round 3's report.

**Assumed, not checked:**

- that the probe renders the same on other `macos-aarch64` machines;
- that the game's window draws the race view as the probe's frame buffer does.

**Not done:**

- I did not run `check` or `run`, and I did not fly Kanalen.
- I changed no file except this report, copied no image and made no commit.

## What a person must see in play

A still image cannot show motion or handling:

1. **The gates span the channel (N23):** fly Kanalen through gates 3 to 6. Does each gate's line reach from wall to wall? Is there no gap at the ends where a ship could slip past without passing it?
2. **Gate 4 at x 7350:** it now stands just inside the east end of `vallen-övre`, at x 7400. Coming out of the eastern bend, is it clear that this is the gate to pass, and not a line in the bend?
3. **Gate 6 at y 3000:** it now stands between `kanten-väst` and the west end of `vallen-nedre`. Is it plain on the way down the western channel?
4. Round 3's list for the race view still applies otherwise (`bilder-runda-3.md` and `bilder-grind.md`, "What a person must see in play").
