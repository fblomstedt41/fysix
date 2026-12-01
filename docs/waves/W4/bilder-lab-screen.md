# Image review, wave W4: `lab-screen.png` at commit 86d3a20

Reviewer: `bildgranskare`. Date: 2026-12-01. Platform: macOS, Apple M1 (`macos-aarch64`). Commit `86d3a20`.

**Verdict: 0 Obstacles (Hinder), 0 Defects (Brister), 2 Notes (Noteringar). `lab-screen.png` with SHA-256 `5fa86ea43b33996f054469d54a985daeacb7982c38ce37d2b134f1875e6a283c` is approved as the reference image.**

| Image | Verdict | SHA-256 |
|---|---|---|
| `lab-screen.png`, "(40 till nedanför)" | **Approved** | `5fa86ea43b33996f054469d54a985daeacb7982c38ce37d2b134f1875e6a283c` |

The current reference (`b3b1e0f8f79947677eb33a976c1dd2cba71cd8c3a860df755c51ed0b735a45fe`, "(24 till nedanför)") is the one approved in W3, second round (`docs/waves/W3/bilder.md`, line 72).

**How to install it.** Copy the image the committed code draws, in its own commit of type `golden`. Its SHA-256 must be exactly the one above. If the image has any other sum, it needs a new review.

## Reasons

- **Only the two digits changed.** The new image is bit for bit equal to the reference except inside x 33–48, rows 592–603. There "40" stands where "24" stood. 154 pixels differ; the largest channel difference is 229. Measured with my own comparison program and confirmed by the render test: `differingPixels=149` above the tolerance of 8 levels, against a limit of 46 (`FlightLabRenderTest.java` line 70). The other 921,446 pixels are identical.
- **The text is whole.** Both digits are whole and readable, in the panel's yellow. The line keeps its place: yellow text in x 29–130, rows 592–605, the same as in the reference. Alpha is 255 in every pixel of both images. Size 1280 × 720 in both.
- **The number is right.** The probe reads its own frozen tuning file, `client-gdx/src/test/resources/probe/data/tuning.json`: format 1, 18 values. The migrations bring it to version 4. `TuningV3ToV4.java` adds 17 values (`wave.*` 12, `shrapnel.perMass`, `wave.leastMass`, `jet.*` 3) and removes `blast.frontSpeed`. That is 48 + 17 − 1 = 64 values: 24 are shown, 40 lie below.
- **The game has the same count.** The shipped `assets/data/tuning.json` has 64 values at `86d3a20`, and 48 at `382ec27`, where the old reference was drawn. `git diff 382ec27 86d3a20` on that file shows the same 17 additions and the removal of `blast.frontSpeed`. The unit test `ControlsAndPanelTest.java` lines 120–122 asserts 64 values and "   (40 till nedanför)".
- **The builder's account holds.** ADR 0046 line 15 says `blast.frontSpeed` is gone and the panel has 64 values. The added values are described in ADRs 0040 (wave values), 0041 (`shrapnel.perMass`, `wave.leastMass`) and 0042 (`jet.*`).
- **No new row shows.** All new rows lie below the 24-row window, and the first 24 rows are pixel-identical. So the earlier judgements of this image (W2, W3) still hold for the text, the panel, the help line, the ship and the colours.

## Checklist (chapters 8, 14 and 16)

| Question | Result |
|---|---|
| Right way up, complete, no black or broken areas | Yes. Measurements top left, panel on the left, help line at the bottom, ship near the centre. Checked at full size and enlarged. |
| Own ship and its heading visible (FX_R08.10) | Yes. Green outlined triangle at about (637, 358) with a white arrow pointing up and right. This image is not at the least zoom, so it does not test the least-zoom case. |
| Players and teams told apart by colour and shape (FX_R14.19) | Not applicable: one ship. |
| Ships and shots above particles and smoke (FX_R14.17) | At 5× enlargement the exhaust starts behind the hull and the green outline stays unbroken. Unchanged from the reference. |
| Interface undistorted when the world is distorted (FX_R14.03) | Not applicable: no wave in this scene. `RenderChainTest.interfaceIsDrawnLastAndIsNotDistorted` passed in the run below. |
| Text whole, inside the image, readable | Yes, with the two known remarks in N2. |

## Findings

| Finding | Severity |
|---|---|
| N1. The working tree changed during the review | Note |
| N2. Stars behind the panel text can be misread, as before | Note |

### N1. The working tree changed during the review (Note)

- **What:** `git status` was clean when I started, and my first `renderProbe --rerun` finished at 16:35. From 16:36:09 someone else changed seven files and added two (`assets/data/settings.json`, `GameView.java`, `SettingsEditor.java`, `FormatVersion.java`, `Formats.java`, `SettingsDef.java`, `DataChecks.java`, new `SettingsV1ToV2.java` and `format/src/test/resources/data/v1/settings.json`). My `renderTest` run at 16:36 may have built from that partly changed tree.
- **Why it matters:** the reference must be the image that the committed code draws.
- **What I did:** I exported `86d3a20` with `git archive` into a scratch directory outside the repository and rendered the probe there. That image has the same SHA-256, `5fa86ea4…`, as both renders in the repository. So the sum above belongs to `86d3a20`. The uncommitted settings changes did not change `lab-screen.png`. Whether they change the five game references I have not checked; that is outside this review.
- **Action:** commit the image with the sum above. If the settings changes are committed first, render again from a clean tree and check that the sum is still the same.

### N2. Stars behind the panel text can be misread, as before (Note)

- **What:** in the `body.friction` row, a star sits just above the decimal point, so "0.200" reads as "0:200" (a 2 × 2 white star at x 236–237, rows 343–344). Stars also show behind the help line, for example at "sväng," and "flyghjälp". "e/s2" stands for "e/s²" because the font lacks the glyph (noted in W1 and W2, `TextPainter.java`).
- **Where:** both the old reference and the new image; the pixels are identical outside the digits.
- **Why it matters:** a developer reading a value off the panel can misread it. W1 suggested a dark plate behind the text (`docs/waves/W1/bilder.md` line 141); it has not been added.
- **Action:** none for this image. It is not a result of the change under review.

The note from W3 (N12) also still applies: the lab screen is in Swedish, and it will change again when the text becomes English.

## What I checked

**Run:**

- `./gradlew :client-gdx:renderProbe --rerun` in the repository at `86d3a20`, from a clean tree, exit code 0 (16:35).
- `./gradlew :client-gdx:renderTest --rerun`: 30 tests, 1 failed, `theLabScreenWithMeasurementsAndPanelMatchesItsReference`, with `differingPixels=149`. All other references, including the five game screens, still match.
- `git archive 86d3a20` into a scratch directory, then `./gradlew :client-gdx:renderProbe --rerun` there, twice, both exit code 0. The `SEVERE: Flyglabbet kan inte startas` in the log is the intended failure screen (`lab-failure.png`, W2 N9).
- My own Java comparison: pixel diff, bounding box, alpha, the extent of the last panel line, and 5–6× enlargements of the changed digits, the ship, the panel, the measurements and the help line.

**Read:** `LabHud.java` lines 75–120, `ControlsAndPanelTest.java` lines 95–130, `TuningV3ToV4.java`, `RenderProbe.java` lines 225–300, `FlightLabRenderTest.java` lines 60–95, `RenderChainTest.java` lines 29 and 72–81, the probe's `tuning.json`, `assets/data/tuning.json` at both commits, ADR 0040 to 0042 and 0046 (the parts on tuning values), and the W3 reviews of this image.

**Looked at:** both images at full size, and the enlargements.

**Assumed, not checked:** that the probe renders the same on other `macos-aarch64` machines.

**Not done:** I did not run `check` or `run`, change any file in the repository other than this report, copy any image, or make any commit.

## What a person must check in play

A still image cannot show movement. In the flight lab, open the panel (Tab), then use W/S to scroll down through all 64 rows. Check that the "(n till ovanför)" line appears, that the new `wave.*`, `shrapnel.*` and `jet.*` rows can be reached and changed with A/D, and that the window keeps the selected row in view. No probe image shows the panel scrolled.
