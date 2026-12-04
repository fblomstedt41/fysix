# Image review, wave W7, gate, round 3: the two images of round 2's defects, at commit 0105713

Reviewer: `bildgranskare`. Date: 2026-12-04. Platform: macOS 26.2, Apple M1 (`macos-aarch64`, renderer "Apple M1").

Round 2 is `docs/waves/W7/bilder-runda-2.md` (at `0559eb2`): fourteen images approved, `game-tether.png` not approved (D1), and `game-results.png` approved with a defect in what its numbers say (D2). This round judges those two images again and nothing else.

**Setup**

- Commit `0105713` (tip of `w7`, detached), in the same worktree as round 2, `w7-bild2` in the session's scratch folder.
- Before the checkout I copied my round 2 report aside and checked that the commit holds it byte for byte as I wrote it (SHA-256 `242123a1…06bc39` both). I did not change it.
- Nothing was committed, and no reference image was installed, copied or changed. `git status` in the worktree was empty before this report was written. This report is the only file I wrote there.

**Verdict: D1 and D2 are closed. Both images are approved as references. No Obstacle, no Defect; one new Note. Fifteen images now stand approved.**

## The two images

| Image | Verdict | What it shows | What is wrong | SHA-256 |
|---|---|---|---|---|
| `game-tether.png` | **Approve as first reference** | Player 1 at rest with a cargo beside it on a slack tether that hangs in a curve under the line between them, faint grey; player 2 under thrust with a cargo carried behind and below it on a straight white tether; both cargoes on the radar | Nothing that holds it back. D1 is closed. N24 of round 2 stands | `fa1a9637c8a1503f395bd3a3c6e04188e8cb26f6197e3ef2808cf622c763bab4` |
| `game-results.png` | **Approve as first reference** (replaces round 2's `64395a1a…`) | As in round 2, with the table's flight time, fuel and top speed counted to the mission's end: "4 s", "2", "319" | Nothing. D2 is closed. N29 | `dc7a1b5c278301da82f1ae940a9e66b749f414b9db44f6c5a997ad58b075fc35` |

Both sums are the ones the coordinator expected.

## Renders and tests

- **Two renders.** `./gradlew :client-gdx:renderProbe --rerun`, twice; the log shows the task running both times. All 40 PNG files and `layout.txt` are byte-identical between the two (SHA-256 of each). `timing.properties` differs, as a measurement does.
- **Against round 2's render:** exactly two of the 40 images have another sum, `game-tether.png` and `game-results.png`. The other 38 are byte-identical, and `layout.txt` still has eight lines of "nothing cut".
- **The image tests.** `./gradlew :client-gdx:renderTest --rerun --continue`: 37 tests, 3 failed, 34 passed, with round 2's numbers: `lab-screen.png` 144 pixels (largest difference 229), `game-objects.png` 1,698 (255), `editor.png` 111,068 (255). They are the three approved references that are not installed yet.

## `game-tether.png`: D1 is closed

Looked at whole at 1× and the scene at 6×; colours and the sag as pixel values.

- **What changed since round 2:** 1,097 pixels, in two places: the slack cargo and its tether (columns 535 to 586, rows 312 to 378), and the cargo's dot on the radar (four pixels). Player 2, its taut tether, its cargo, the displays and everything else are round 2's, pixel for pixel.
- **The slack tether sags.** The cargo `slak` now stands 36 px to the left of player 1 at the ship's height (the probe level has it at x 1040, y 1000, 60 e from the ship). The tether leaves the ship, hangs down in a curve and comes up to the crate. Its lowest point is at row 375, column 561, midway between the two and 17 px under the straight line between them (row 358). That agrees with `CargoMarks.addTether` for a tether of 80 e between ends 60 e apart: a drop of 26 e, 16 px at this zoom.
- **Slack and taut are now told apart by shape and by colour:** a grey curve, (100, 100, 110), against a white straight line, (247, 252, 255). I see the curve at 1× without looking for it; the line is thin and faint, but a bend is easier to find than round 2's straight line was.
- **The curve is drawn in eight straight pieces** and reads as a curve at 1×; at 6× the pieces can just be made out.
- **Good enough as the reference for how a tether looks:** yes, for the two states it shows. It does not show a tether in yellow or red (N26 of round 2), and that stays a thing for a person in play.
- **On the radar** the slack cargo's grey dot now lies at the left edge of player 1's green square and is mostly under it. In round 2 it lay above the square. It is how near the two are, not a fault.

## `game-results.png`: D2 is closed

Looked at whole at 1× and the table with the lines under it at 2×; the columns measured.

- **What changed since round 2:** 372 pixels, all in the table's one row (rows 227 to 238, columns 450 to 581): the three numbers under "flygtid", "bränsle" and "toppfart". Every other pixel is round 2's, so the title, the rows, the summary, the stars line, the goals, the aerobatics line and the world behind are as approved.
- **One time and one fuel for the flight:** the table says "flygtid 4 s" and "bränsle 2"; the stars line says "tid 4 s, bränsle 2, skada 0". They agree.
- **The top speed moved too,** from 450 to 319. The addendum to `0078` names it: the count of flight time, fuel and top speed stops with the step that ends the mission (`MatchStats.stepped`, read). 450 was reached in the two seconds after the win.
- **Every column is still under its heading.** The three numbers that changed:

| Heading | Heading ends at x | Number | Number ends at x |
|---|---|---|---|
| flygtid | 468 | 4 s | 468 |
| bränsle | 525 | 2 | 525 |
| toppfart | 582 | 319 | 581 |

  The other six columns have round 2's pixels, measured there.

## Findings

No Obstacle and no Defect.

- **N29 (Note): the table and the stars line can still differ by one in the last digit.** Read, not seen: the stars line rounds a measure up to the limits' precision (`0078`, so that a number shown within a limit kept it), and the table rounds to the nearest (`0078` for both; in `GameFlow` I read the fuel's `%.0f`). A mission over at 37.02 s would read "tid 38 s" by the stars and "flygtid 37 s" in the table. In this image both say 4. The new test allows the difference (its tolerance is 0.6 on a mission whose limits have a decimal). It is `0078`'s question 6 to the customer, which is open; a person should look for it in the playtest.
- **Round 2's notes stand as written,** N22 and N23 for the results and N24 for the tether among them. Neither image changed in what they describe.

## The other approved images and the unchanged references

**The twelve other images I approved in round 2 did not move** (SHA-256 of this render against round 2's report):

| Image | SHA-256 |
|---|---|
| `editor.png` | `4faae20fee2a4cadad7341c948d25c3f8203da5ba995e033fc3171c8d4777253` |
| `editor-mission.png` | `3950daebc96ac38be97fce76368eccf820d43f8f538aa8e1aed587d5b1f303e8` |
| `editor-campaign.png` | `e510fbf1e62f345e473084b5d8ea311526cc682382a0ba41bc59889ced0d6299` |
| `editor-campaign-long.png` | `bba09d15abf91b43246be34defdf8dc088cb54f27ed76c4eb7d996df33ec6c7e` |
| `editor-testplay.png` | `f105c82c701e21e0547fb9b2f010ed5a49c96f87b90cf2f11b8d727334cca831` |
| `game-campaign.png` | `e2f39951300069d461e6746a7ba0dfec79bbda7edaa55089c5cd791e9b2733ac` |
| `game-briefing.png` | `d1c6fb0f848cbbb5ef0a3719e17a2cb673b303e0f4c12aa2e250517517688e13` |
| `game-map.png` | `2ee5c23a57ebe6a5f882e5cb5c56e43fc92fa0c4910a1ff40caa36826c07d868` |
| `game-tutorial.png` | `7b8f95b41006135187ee499269a316c13494061d965f1959883c73cad8942627` |
| `game-door.png` | `9758b6b90b22d637540fa28df1b45156c1a2c6315606d882fbf557ca0825c7f7` |
| `game-door-map.png` | `b4436bc6bb384a3c917a47fc4cc3668e4efbb68a4e7946418af057bb5ecb7bcf` |
| `game-objects.png` | `26177e848e67ed7fd62e7fad0ff90698f3d969c97723b5bc0fd78372bc0de898` |

`lab-screen.png` is the thirteenth image round 2 approved beside the two judged here, and it did not move either: `cf10506f4611470c326ca613349c5c3d79cc8f95a413d937f1cf31c7bc3c68b7`.

**The fifteen unchanged references are byte-identical to their renders** (`cmp` against `client-gdx/src/test/resources/golden/macos-aarch64/`): `chain`, `screen`, `world`, `lab`, `lab-wide`, `lab-start`, `game-menu`, `game-setup`, `game-split`, `game-pause`, `game-shared`, `game-marks`, `game-race`, `game-enemies`, `game-waves`. Their sums are those in round 2's table.

## The images approved as references, as it now stands

Fifteen. Copy exactly these by name into `client-gdx/src/test/resources/golden/macos-aarch64/` in one commit of type `golden`; each must have its sum, and an image with another sum needs a new review. `game-results.png` with round 2's sum (`64395a1a…`) is no longer the one to install.

| Image | SHA-256 |
|---|---|
| `editor.png` | `4faae20fee2a4cadad7341c948d25c3f8203da5ba995e033fc3171c8d4777253` |
| `editor-mission.png` | `3950daebc96ac38be97fce76368eccf820d43f8f538aa8e1aed587d5b1f303e8` |
| `editor-campaign.png` | `e510fbf1e62f345e473084b5d8ea311526cc682382a0ba41bc59889ced0d6299` |
| `editor-campaign-long.png` | `bba09d15abf91b43246be34defdf8dc088cb54f27ed76c4eb7d996df33ec6c7e` |
| `editor-testplay.png` | `f105c82c701e21e0547fb9b2f010ed5a49c96f87b90cf2f11b8d727334cca831` |
| `game-campaign.png` | `e2f39951300069d461e6746a7ba0dfec79bbda7edaa55089c5cd791e9b2733ac` |
| `game-briefing.png` | `d1c6fb0f848cbbb5ef0a3719e17a2cb673b303e0f4c12aa2e250517517688e13` |
| `game-map.png` | `2ee5c23a57ebe6a5f882e5cb5c56e43fc92fa0c4910a1ff40caa36826c07d868` |
| `game-tutorial.png` | `7b8f95b41006135187ee499269a316c13494061d965f1959883c73cad8942627` |
| `game-door.png` | `9758b6b90b22d637540fa28df1b45156c1a2c6315606d882fbf557ca0825c7f7` |
| `game-door-map.png` | `b4436bc6bb384a3c917a47fc4cc3668e4efbb68a4e7946418af057bb5ecb7bcf` |
| `game-results.png` | `dc7a1b5c278301da82f1ae940a9e66b749f414b9db44f6c5a997ad58b075fc35` |
| `game-tether.png` | `fa1a9637c8a1503f395bd3a3c6e04188e8cb26f6197e3ef2808cf622c763bab4` |
| `game-objects.png` | `26177e848e67ed7fd62e7fad0ff90698f3d969c97723b5bc0fd78372bc0de898` |
| `lab-screen.png` | `cf10506f4611470c326ca613349c5c3d79cc8f95a413d937f1cf31c7bc3c68b7` |

Twelve of the fifteen are new references and guard nothing until a test compares each with its reference (round 2's N27, now with `game-tether.png` among them).

## What a person must check in play

Round 2's list stands. Two of its points change:

- **Point 3, a cargo on the tether:** the sag is now seen in the image when the cargo is beside the ship. Still a person's: the slack line when the cargo hangs straight under the ship, where the sag falls along the line; and the change to yellow and red before the tether breaks.
- **Point 4, a mission won:** the two times and fuels now agree in the image. Still a person's: whether they are ever seen to differ by one through the two ways of rounding (N29).

## What I checked, and what I did not

**Looked at with my own eyes:** `game-tether.png` whole at 1×, its scene at 6× and its radar at 5×; `game-results.png` whole at 1× and its table with the lines under it at 2×.

**Compared by numbers only:** the two renders against each other; all 40 images against round 2's render; the fifteen unchanged references against their renders; what changed in the two images, by pixel count, rows and columns; the three columns and the sag, as pixel positions; colours as pixel values. I did not open the other thirteen approved images again.

**Read:** the commit's changes to `probe/tether.json`, `MatchStats` and `0078`'s last addendum; the new test `MissionGameTest.theResultsTableOfAMissionCountsItsTimeAndFuelToTheMissionsEndAsTheStarsDo`; the line of `GameFlow` that writes the table's fuel.

**Not run by me:** the new test by itself, `quick` and `check`. I ran the render probe and the image tests only.

**Not checked:** motion, sound, other platforms, other window sizes and text sizes, and anything that needs a hand on the window.
