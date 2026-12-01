# Image review, wave W5: `lab-screen.png` at commit 84c3810

Reviewer: `bildgranskare`. Date: 2026-12-01. Platform: macOS 26.2, Apple M1 (`macos-aarch64`). Commit `84c3810`, on `main`. `git status` was empty when I started and when I finished.

**Verdict: 0 Obstacles (Hinder), 0 Defects (Brister), 4 Notes (Noteringar). `lab-screen.png` with SHA-256 `c35139041770b0e136064232d015f86dabb850738913a767d7a23d5fc1a3862d` is approved as the reference image.**

| Image | Verdict | SHA-256 |
|---|---|---|
| `lab-screen.png`, "(59 till nedanför)" | **Approved** | `c35139041770b0e136064232d015f86dabb850738913a767d7a23d5fc1a3862d` |

The current reference (`f2385c9d671d45079c83b8065a1d702bd2db8d606d31fc3f5e6429b2cf806d1f`, "(53 till nedanför)") is the one approved at the W4 gate (`docs/waves/W4/bilder.md`, line 14) and installed in `c0bc4ac`.

**How to install it.** Copy the image that the committed code draws, in its own commit of type `golden`. Its SHA-256 must be exactly the one above. An image with any other sum needs a new review.

## Reasons

- **Only one digit changed.** The new image is bit for bit equal to the reference except inside x 41–48, rows 592–603: the second digit of the count line, where "9" now stands instead of "3". The "5" before it is unchanged. 63 pixels differ in total, and 52 of them by more than 8 levels. The largest channel difference is 229. I measured this with my own comparison program, and the render test gives the same count: `differingPixels=52` against a limit of 46 (`FlightLabRenderTest.java` line 69, 0.005 % of 921,600). The other 921,537 pixels are identical.
- **The text is whole.** The count line is whole and readable, in the panel's yellow. It sits in the same place in both images, yellow text in x 29–130, rows 592–605. Alpha is 255 in every pixel of both images, and both are 1280 × 720. I looked at the changed line at 8× enlargement, with the old and new versions side by side.
- **The number is right.** The probe reads its own frozen tuning file (`client-gdx/src/test/resources/probe/data/tuning.json`, format 1, 18 values), and the migrations bring it to version 5. `TuningV4ToV5.java` adds the six values `fuel.engineRate`, `fuel.scarceShare`, `edge.softPush`, `pad.fuelRate`, `pad.repairRate` and `race.respawnPenalty`, each only if it is missing, and removes nothing. None of the six is in the frozen file. I read the frozen file through `Formats.readTuning` from the built `format.jar`: 83 values. That leaves 59 below the 24 shown.
- **The game has the same count.** The shipped `assets/data/tuning.json` has 83 values at `84c3810` and 77 at `6a21e9f` (the last `golden` commit). The difference is exactly the six values, at format version 5. Read through `Formats.readTuning`, it also gives 83. `ControlsAndPanelTest.java` lines 120–123 derive the count line from the tuning set's size, so they make no claim about the number 83 itself.
- **The builder's account holds.** The six names and their shipped values (1, 0.3, 2, 25, 20, 5) match ADR 0052 lines 19–26, ADR 0054 lines 29–33 and ADR 0056 lines 14–18.
- **No new row shows.** The new values lie below the 24-row window, and every other pixel is identical. So what I judged at earlier gates about the text, the panel, the help line, the ship and the colours still holds.
- **Nothing else changed.** I exported the W4 gate commit (`3d96608`) with `git archive` into a scratch directory outside the repository and rendered the probe there. Of the 22 probe images, 21 are byte-identical between `3d96608` and `84c3810`. That includes the 10 images that have no reference (`distorted`, `lab-blast`, `lab-blast-flat`, `lab-dense`, `lab-failure`, `lab-liftoff`, `lab-object`, `lab-object-before`, `lab-start-dense`, `norings`). Only `lab-screen.png` changed. The W4 gate's `lab-screen.png` has the current reference's sum, `f2385c9d…`.

## Checklist (chapters 8, 14 and 16)

| Question | Result |
|---|---|
| Right way up, complete, no black or broken areas | Yes. Measurements top left, panel on the left, help line at the bottom, ship near the centre. Identical to the reference outside the one digit. |
| Own ship and its heading visible (FX_R08.10) | Yes. Green outlined triangle at about (637, 358), with a white arrow pointing up and to the right. This image is not at the least zoom, so it does not test the least-zoom case. |
| Players and teams told apart by colour and shape (FX_R14.19) | Not applicable: one ship. |
| Ships and shots above particles and smoke (FX_R14.17) | Unchanged from the reference, pixel for pixel. In W4 I checked that the exhaust starts behind the hull. |
| Interface undistorted when the world is distorted (FX_R14.03) | Not applicable: there is no wave in this scene. `RenderChainTest` passed in the run below. |
| Text whole, inside the image, readable | Yes, with the earlier remark in N3. |

## Findings

| Finding | Severity |
|---|---|
| N1. No probe image can show the `kant-*` walls, and none does | Note |
| N2. A one-digit change only just exceeds the test's limit | Note |
| N3. Stars behind the panel text can be misread, as before | Note |
| N4. Nothing W5 draws has a probe image | Note |

### N1. No probe image can show the `kant-*` walls, and none does (Note)

- **What:** I saw nothing of the walls round the field in any image I looked at (`lab-screen`, `lab-wide`, `game-shared`, `game-split`, `game-setup`). Every probe scene has them: all shipped levels are format 5 with `edge: wall`, and the probe's frozen `flyglabb.json` (format 1) gets `edge: wall` from `LevelV4ToV5.java` line 52. But the probe images cannot show them:
  - `game-shared.png` (the cave, 7000 × 4500, with its own frame `ram-*`, 100 e thick): the view reaches about 95 e beyond the left and right edges. The inner outline of each `kant-*` wall falls on the outer outline of the level's own frame (screen x 17 and 1262). The outer outlines, 200 e out (`Edges.java` line 22), fall off screen, and so does the line y = 0 (row 720). Columns 0–13 are black in rows 696–719, and so are columns 1266–1279. Walls are drawn as outlines without fill, so a `kant-*` wall shows nothing between its edges.
  - `lab-wide.png` (the lab level, frame 60 e): the field's left face lies at screen column 0, and column 12 is the inner face of `ram-vänster`. Columns 0–8 are black.
  - The radars in `game-shared.png` and `game-split.png` are byte-identical to the W4 gate render, which came before the `kant-*` walls existed. This agrees with `84c3810` ("the radar leaves out the walls round the field"). It is the only image evidence I have for that fix.
- **Why it matters:** `Edges.java` lines 10–11 says the walls are "seen and hit as such". If the main view can look more than 200 e beyond a field edge, a second outline 200 e outside the level's own frame will probably show there. I have not seen that, and no probe image covers it.
- **Action:** a person checks it in play (see the last section). If it is meant to look like that, a probe image of a view past a field edge would pin it down.

### N2. A one-digit change only just exceeds the test's limit (Note)

- **What:** this change, one digit from "3" to "9", differs in 52 pixels against the limit of 46 (`FlightLabRenderTest.java` line 69). The two-digit changes in W4 gave 149 and 123.
- **Why it matters:** the margin is 6 pixels. A future count change between two digits that look more alike than 3 and 9 could stay under 46. The test would then pass while the reference image shows a stale number. I have not measured other digit pairs, so this is a possibility, not something I have shown.
- **Action:** none for this image. The ADR 0020 tolerance is a separate decision, outside this review.

### N3. Stars behind the panel text can be misread, as before (Note)

- **What:** this is W4 N2 unchanged. In the `body.friction` row a star sits just above the decimal point, so "0.200" reads as "0:200". Stars also show behind the help line. "e/s2" stands for "e/s²".
- **Where:** both images; the pixels are identical outside the changed digit.
- **Action:** none for this image. It is not caused by the change under review. The lab screen is also still in Swedish (W3 N12).

### N4. Nothing W5 draws has a probe image (Note)

- **What:** 21 of the 22 probe images are byte-identical to the W4 gate, and the remaining one differs only in a digit. So no probe image shows anything W5 added to the screen. That covers the race (gates and their direction, the next gate and the time on the display, gate marks and the arrow on the radar, per `05ea39d`), pads, zones, gravity points, the edge warning and the other edge kinds. `game-setup.png` shows "Läge: Duell" with the default level, as in W4.
- **Why it matters:** I cannot judge FX_R14.19, readability or FX_R14.17 for any of these at this gate. `FX_R08.14` (radar and edge arrows toward goals) is `klar` from W4, and the race extends it to gates without any image showing it.
- **Action:** outside this review. The W5 gate's image review will need probe images of a race and of a level with pads and zones, or will have to say that it has none.

## What I checked

**Run:**

- `./gradlew :client-gdx:renderProbe --rerun` in the repository at `84c3810`, from a clean tree, exit code 0 (21:23). All 22 images were written at 21:23:05–06. `lab-screen.png` has SHA-256 `c3513904…3862d`, the same as the caller's render. The other 11 images that have references are byte-identical to them. The `ALLVARLIG: ljud: …` lines in the log come from the probe's missing audio device and are not image errors.
- `./gradlew :client-gdx:renderTest --rerun`: 30 tests, 1 failed, `theLabScreenWithMeasurementsAndPanelMatchesItsReference`, with `differingPixels=52, maxChannelDifference=229`.
- `git archive 3d96608` (the W4 gate report) into a scratch directory, then `./gradlew :client-gdx:renderProbe --rerun` there, exit code 0. I compared all 22 images by SHA-256 with the `84c3810` render.
- `Formats.readTuning` from `format/build/libs/format.jar` (built from `84c3810` by the run above) on the probe's frozen tuning file and the shipped one: 83 values each.
- My own Java programs: pixel diff, bounding box, alpha, the extent of the count line, an 8× enlargement of old and new line with a difference mask, an 8× enlargement of the lower left corner of `game-shared.png`, and pixel dumps of its corners and the left edge of `lab-wide.png`.

**Read:** `TuningV4ToV5.java`, `LevelV4ToV5.java`, `Edges.java`, `LevelChecks.java` line 32, `Formats.java` and `FormatVersion.java` (diff since `6a21e9f`), `FlightLabRenderTest.java` lines 60–96, `RenderChainTest.java` lines 70–82, `RenderProbe.java` lines 225–260 and 370–440, `ControlsAndPanelTest.java` lines 100–130, `LabHud.java` line 103, the diff of `assets/data/tuning.json` since `6a21e9f`, the walls of the probe's `flyglabb.json`, `grottan.json` (at `3d96608` and `84c3810`) and `tvillingarna.json`, ADR 0052, 0054 and 0056 (the parts on tuning values), the `05ea39d` commit message, `FX_R08.14`, `FX_R09.01.02`, `FX_R09.02` and `FX_R09.05` in `krav.yaml`, and my W4 reviews of this image.

**Looked at:** `lab-screen.png`, new and reference, at full size; the enlargements; `lab-wide.png`, `game-shared.png`, `game-split.png` and `game-setup.png` at full size.

**Assumed, not checked:** that the probe renders the same on other `macos-aarch64` machines.

**Not done:** I did not run `check` or `run`, change any file in the repository other than this report, copy any image, or make any commit.

## What a person must check in play

A still image cannot show movement or a scrolled panel.

1. In the flight lab, open the panel (Tab) and scroll down with W/S. Check that the six new rows (`fuel.engineRate`, `fuel.scarceShare`, `edge.softPush`, `pad.fuelRate`, `pad.repairRate`, `race.respawnPenalty`) can be reached and changed with A/D, and that the count line counts down as you scroll. In the shipped file they are rows 29–34. No probe image shows the panel scrolled.
2. In a duel on the cave and in the flight lab, fly to a field edge and zoom out as far as the camera allows. Check whether a second wall outline shows outside the level's own frame (the `kant-*` walls, 200 e thick), and whether that is the intended look. Check that the radar does not show it (N1).
3. Everything in N4 that W5 draws (gates, the race display, radar gate marks and the arrow, pads, zones), until probe images exist for it.
