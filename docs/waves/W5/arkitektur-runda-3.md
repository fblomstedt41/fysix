# W5 gate review, round 3: architecture

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Commit: `18f989d` (branch `w5`; `main` is at `90255f4`). Scope, narrow: the answers to my round-2 report (`docs/waves/W5/arkitektur-runda-2.md`, D3, D4, D5 and N11), and the commits `3c0d67b`, `7a6deed`, `fa2addb` and `18f989d`. This report is the only file I wrote. I changed no code, test, data or document, and committed nothing.

Severities: **Obstacle** (Hinder: the gate may not be passed), **Defect** (Brist: to be fixed in this wave), **Note** (Notering).

## Verdict in short

- **D3 is fixed as I asked.**
  - All 1,425 of round 2's large-number cases are now refused by the format.
  - Gruvan's pad typed `1e155` wide in the game's editor is now listed as a problem that names the pad, and the test play does not start. The editor goes on.
  - At the bound itself, 1,000,000, every match I ran stayed finite for 10 s with ships firing.
- **D5 is fixed.** `Simulations.check` now says it never throws, and what a malformed level gives. One small gap remains: the list it gives is not complete (N17).
- **0064 is revised as I asked:** the D1 line, the bounds as the builder's choice, and N11's condition for the merge.
- **D4 is fixed only for loose objects larger than 1 e.** One loose object of radius 1 e or less still makes the seam check ask every wall at every place. On the largest wrapping level with 50 walls, the editor's check then takes 1.3 s; with 1,000 walls it takes 29 s.
  - 0052's "the reviewer's case now takes 0.13 s" is measured on a different case.
  - The new timing test still passes with the old algorithm put back.
- **New, D6 (Defect): D3's class at the small end.** An orbit period or a loose object's mass of `5e-324`, or `1e-307`, passes the format and the check, and the ships end at NaN. In the game's editor the problems list says "Inga fel.", and the test play starts with the ship at NaN.
- **New, D7 (Defect): the wall grid.**
  - A level within every bound of format 5 can exhaust memory: one wall whose 400 corners zigzag across a 200,000 e field, in a 21 KB file. `Simulations.check` then throws `OutOfMemoryError` at 2 GB.
  - As an own level of 51 KB, the same shape stops the game from starting at the default heap.
  - This contradicts the contract 0064 freezes, and FX_R19.05, which is `klar`.
- **No rule was weakened,** and **FX_R18.25 holds** for all four commits.
- **I planted six faults against the new guards.** Three were caught and three were not (below).

## What I ran and what I only read

**Run by me:**

- **`./gradlew quick`:**
  - **Where and how:** a private `git clone --shared` of the repository at `18f989d`, in the session's scratchpad, with `--rerun-tasks --no-build-cache`.
  - **Result:** BUILD SUCCESSFUL in 58 s; 85 of 85 tasks executed. The load average was 28.8 at the end, from other reviewers' builds.
  - **Tests:** 754, with 0 failures and 0 skipped. By module: client-core 261, sim 248, editor-core 66, format 50, session 32, archtest 27, ai 22, kravtool 14, lab 12, client-gdx 10, desktop 9, testkit 3.
  - **`kravCheck`:** 409 requirements, 131 done, 205 cited by tests.
  - **The slowest tests:** `ExtremeNumbersTest` took 4.63 s. The new `NumbersTest` case took 0.93 s, and the new seam timing test 0.14 s.
- **Round 2's probes,** recompiled with `javac` against the clone's class folders and run on its `assets`:
  - `FiniteExtremeProbe` with round 2's values, and again at the bound;
  - `EditorPadPlayProbe`: the game's editor, with test play;
  - `NanDuelProbe`: an own level, then a duel;
  - `SeamTimeProbe`: round 2's table, plus a split by loose-object radius.
- **New probes, built in the same way:**
  - `FiringProbe`: as `FiniteExtremeProbe`, but 1,200 steps (10 s) with every ship firing half the time;
  - `EditorFieldPlayProbe` and `EditorFieldCanvasProbe`: any field typed in the game's editor, then the canvas and a test play;
  - `GridMemoryProbe` and `GridOwnLevelProbe`: the wall grid's memory, through `Simulations.check` and through `GameSession.open`.
- **Six planted faults,** each in the clone and each followed by the test tasks it should trip. The clone was restored and recompiled after each.
- **A recheck at `w5`'s head:** `3aca189`, which came after `18f989d` (see N19). I reran four probes there.
- **Scripts and checks:**
  - `git diff 90255f4 18f989d` for the build and rule files;
  - FX_R18.25 per commit, with `git diff-tree`;
  - the SHA-256 of the three reference images, against the image review;
  - the smallest non-zero number in the shipped levels and the editor's defaults (0.05).

**Read, not run:**

- **The diffs of the four commits.**
- **Code:**
  - `LevelChecks` whole;
  - `LevelRules.problems`, `seams`, `seam` and `Probe`;
  - `Walls`: the grid, `query`, `edgeWithin` and `contains`;
  - `Bodies.angle`, and the divisions by a loose object's mass in `Combat`, `Waves` and `Jets`;
  - `GameFlow.startTestPlay` and `loadOwnLevels`, `GameData.checkPlayable` and `addOwnLevel`, `EditorModel.testLevel`, and `DesktopLauncher.main`.
- **The tests:** `NumbersTest`, `ExtremeNumbersTest` and `LevelRulesTest`.
- **Documents:** 0064 whole, 0052's new addendum, and `granssnitt.md`'s `Simulations` and `LevelChecks` rows.

**Not checked:**

- **The window.** I did not open it. What the program does after an `Error` I read from `DesktopLauncher.main:61`, which catches only `RuntimeException`. I did not see it.
- **Builds:** `check`, `renderProbe`, `labb`, `soak`, `perf`, `smoke` and `tools/hooks/test-hooks.sh` were not run.
- **The later commits** `2f9d492` and `3aca189`, beyond the four probes.

## D3 again: fixed

| Probe and input | At `90255f4` (round 2) | At `18f989d` |
|---|---|---|
| `FiniteExtremeProbe`: the 285 number shapes of the eleven shipped levels at `1e300`, `-1e300`, `1.8e308`, `1e155` and `-1e20`, through the format, the check and 240 steps | Of 1,425 cases: 682 refused by the format, 202 by the check, 533 ran clean, **8 ended with a ship at NaN** | **All 1,425 refused by the format** |
| `EditorPadPlayProbe`: the game's editor, Gruvan's `platta-väst` with width `1e155`, `1e20`, `1e9` or `1000001`, then F5 and thrust | "Inga fel."; the test play threw from `GameSession.panes` | **The problems list says** "Fel: pads[platta-väst].width: must be within 1000000 either way". F5 starts no test play; the editor is told why (`GameFlow.java:541-556`), and the cause is logged. |
| The same at `1000000` | — | "Inga fel."; the test play ran 1,200 frames with thrust, the panes answered, and the ship stayed finite. |
| `NanDuelProbe`: own level `banor/prov.json`, Gruvan with the pad `1e155` wide | A duel; `GameSession.panes` threw within 600 frames | **The game opens.** The menu says "En egen bana gick inte att läsa: banor/prov.json: pads[platta-väst].width: must be within 1000000 either way". |
| The same at `1000000` | — | The duel ran 1,200 frames with thrust; no exception, and the ship stayed finite. |

**At the bound itself:**

- **`FiniteExtremeProbe`** with ±1,000,000 and ±999,999.5:
  - 1,140 cases: 554 refused by the format, 160 by the check, and 426 ran 240 steps clean;
  - none ended at NaN.
- **`FiringProbe`** with the same values and 0 and −1, for 10 s with every ship firing:
  - 1,710 cases: 776 refused, 216 refused by the check, and 718 clean;
  - none ended at NaN.

**What changed:**

- The walk now runs last (`LevelChecks.java:238`), so a field's own check names it first where it has one. I checked that no earlier check in `structure` loops, allocates or throws anything but `FormatException` on a NaN or a huge number. None does.
- **The walk covers every number of the format.** Every number in `LevelDef` and its records is a `double` or an `int`; there is no `long`, `float`, map or array.

## D5 again: fixed

`Simulations.check(LevelDef, TuningSet, int)` (`Simulations.java:15-36`) and `check(MatchSetup)` (`:40-53`) now say:

- they never throw;
- a malformed level gives the format's message as its one problem;
- the seams, a race gate's centre, and the laden engine.

That is what I asked for. `granssnitt.md`'s `Simulations` row says the same. Two small gaps remain in the list (N17), and D7 shows that the "never throws" does not yet hold for every level.

## 0064 and N11: revised as asked

- **The D1 line** now names both addenda and D3's bound.
- **The bounds row** says that the 200,000 e field and the 1,000,000 bound are the builder's choice, and that the customer's signature accepts them unless the customer says otherwise. This closes N12, provided the gate report lists them.
- **The consequences** make keeping every fix of the gate the condition for bringing in the W6 branch. This closes N11.
  - I saw, but did not review, that a branch `w6` (`877ce13`) now has `18f989d` as its merge base, and its `LevelChecks` has `MAX_NUMBER` (by `git show` and `grep`).
  - The old W6 branch, `worktree-agent-ac89adb46e35f22e7`, still lacks the bounds.
- **What is now wrong in 0064:** "D1 … This is done" (D6, D7), and "does not throw" (D7).

## Planted faults

| # | Fault planted in the clone | Should be caught by | Result |
|---|---|---|---|
| P1 | The double bound raised to `1e300` (`LevelChecks.java:277`) | The new `NumbersTest` case; `ExtremeNumbersTest`'s play | **Caught:** `NumbersTest` fails, in `everyNumberOfEveryShippedLevelIsRefusedNamingItsFieldBeyondAMillionEitherWay`. **Not caught by `ExtremeNumbersTest`** (run alone): its half second of play does not reach the NaN. |
| P2 | The `int` bound turned off: `instanceof Integer` became `instanceof Long` (`:280`) | — | **Not caught.** Every test in `format`, `editor-core` and `sim` passes. |
| P3 | A stale inside: `known = false` removed when an edge is near (`LevelRules.java:296`) | The new partly overlapping seam test | **Caught:** `aSeamIsJudgedAlongItsWholeLengthWhereverItsSidesDiffer` fails. |
| P4 | The inside always carried, also when the places are a radius or more apart (`:290`) | — | **Not caught.** `sim` and `editor-core` pass. |
| P5 | The old `open` put back: every wall at every place | The new timing test (limit 2 s) | **Not caught.** The test passed in 0.87 s, and again in 0.98 s with `--rerun --no-build-cache`. |
| P6 | The walk turned off: its call put under a condition that is never true (`LevelChecks.java:238`) | `NumbersTest`, `ExtremeNumbersTest` | **Caught by `NumbersTest`,** two cases. `editor-core` and `sim` pass. |

Error Prone also stopped three of my first versions of these plants at compile time (`ComparisonOutOfRange`, `ComplexBooleanConstant`, `UnusedVariable`).

## Rules and FX_R18.25

**No rule weakened:**

- `git diff 90255f4 18f989d` touches nothing in `build-logic/`, `tools/`, `gradle/`, `archtest`, `testkit`, `kravtool`, the root build files, `.github/`, `.claude/` or `CLAUDE.md`.
- No `@Disabled`, assumption, tag or `ignoreFailures` was added.
- **The test changes:**
  - `ExtremeNumbersTest` gains values and a play.
  - `LevelRulesTest` gains two tests.
  - `NumbersTest` gains a case. Its message check is looser than before (N18).
  - `aLevelMadeInMemory…` expects the entry named by id, as 0052's addendum decides.
- **`fa2addb`:**
  - It adds a render test for `editor.png` with the existing `MAX_DIFFERING_FRACTION`, and changes two comments in `RenderProbe`.
  - The three images' SHA-256 begin `03fc8b70`, `9ee4cfc7` and `a06d863d`. These are the sums `bildgranskare` approved in `bilder-runda-3.md`.
- **`7a6deed`** adds one requirement to a test's `@Krav`.
- **No forbidden construct.** The new production code uses `StrictMath` only.

**FX_R18.25:**

| Commit | `api` or format | Decision note in the same commit |
|---|---|---|
| `18f989d` | `LevelChecks` (a new bound) and `Simulations` (Javadoc) | The 0052 addendum, 0064, and `granssnitt.md`'s `LevelChecks` row |
| `3c0d67b`, `7a6deed`, `fa2addb` | None | — |

## Findings

### D4, residual — Defect: one loose object of radius 1 e or less still makes the seam check ask every wall at every place; 0052's measurement is of another case, and the timing test does not guard the fix

**What and where:**

- **The step and the carry.** The step is `max(radius/2, 1)` (`LevelRules.java:219`), and the inside is carried only when `step < radius` (`:290`).
- **So for a radius of 1 e or less** every place calls `Walls.contains` (`:300`), which walks every wall (`Walls.java:142`). That is about 200,000 places per side of each seam.

**Evidence (run by me, `SeamTimeProbe`):** the editor's new level at 200,000 e each way, edge `wrap`, with octagonal walls. Timings in ms; round 2's timings are those I measured at `90255f4`.

| Walls (edges) | Loose objects, radii | `LevelCheck.check` | `Simulations.check(MatchSetup)` | Round 2 |
|---|---|---|---|---|
| 50 (400) | none | 128 | 82 | 1,184 / 852 |
| 200 (1,600) | none | 271 | 85 | 4,909 / 2,469 |
| 50 (400) | 5: 0.5–1.98 e (round 2's case) | **2,563** | **1,242** | 15,684 / 8,564 |
| 200 (1,600) | 10: 0.5–3.83 e | **10,071** | **4,798** | not finished in about 3 min |
| 1,000 (8,000) | 20: 0.5–7.53 e | **57,343** | **29,376** | — |
| 50 (400) | one, 0.5 e | 1,339 | 646 | — |
| 50 (400) | one, 1.0 e | 1,321 | 637 | — |
| 50 (400) | one, 1.01 e | 188 | 66 | — |
| 50 (400) | 5: 5–25 e (the test's radii) | 185 | 72 | — |
| 200 (1,600) | one, 0.5 e | 4,750 | 2,328 | — |
| 1,000 (8,000) | one, 0.5 e | 29,263 | 26,948 | — |
| 1,000 (8,000) | 20: 1.1–20.1 e | 610 | 135 | — |

**What is claimed:**

- **The ADR.** 0052's addendum says "With 50 walls and five sizes it took 15.7 s … The reviewer's case now takes 0.13 s". The commit message says the same.
- **The case it was measured on.** The 15.7 s was measured with radii 0.5–2 e. The test that stands for "the reviewer's slow case" (`LevelRulesTest.java:219-240`) uses boxes and radii 5–25 e (`:229`).
- **My case now** takes 2.6 s and 1.2 s.
- **With the old algorithm put back (P5),** the test passes in under 1 s. So it does not guard the fix.

**Why it matters:**

- The editor runs this check after each edit (round 2, D4).
- The editor's default loose object has radius 14 e, so the slow case needs a small object typed in or scaled down. That makes it rarer than in round 2, but the level is legal.
- The ADR states a measurement that does not hold for the case it names.

**Fix:**

- Carry the inside across places a radius or more apart as well: ask the grid for the edges near the segment between two places, and test whether any of them crosses it. Or let `contains` use the grid.
- Correct 0052's sentence.

**Build rule:** the timing test with one loose object of radius 0.5 e and a few hundred edges, and a limit the old algorithm fails. For example, at most four times the same level checked without walls.

No format change is needed, so as in round 2, this may be recorded open in the gate report.

### D6 — Defect: a number very near zero, as an orbit period or a loose object's mass, passes both checks and leaves the ships at NaN; the game's editor says "Inga fel."

**What and where:**

- **The period.** `Bodies.angle` divides by `orbit.periodSeconds()` (`Bodies.java:157-160`).
  - At `4.9e-324` the angle is infinite at once, and the body's place is NaN.
  - At `1e-307` it overflows after about 2.9 s, since 1.8e308 × 1e-307 / 2π ≈ 2.9.
- **The mass.** A loose object's mass is divided into a shot's mass, a wave and a jet (`Combat.java:254`, `Waves.java:151`, `Jets.java:66`).
- **What the format requires.** It asks only that a period is not zero (`LevelChecks.java:205`) and that a mass is positive (`:226`). The new walk bounds size, not smallness.

**Evidence (run by me):**

- **`FiniteExtremeProbe`, 240 steps:**
  - **The values:** ±1e-300, `4.9e-324` and ±1e-10, on all 285 number shapes. That makes 1,425 cases.
  - **The result:** 357 were refused by the format, 199 by the check, and 866 ran clean.
  - **3 ended with a ship at NaN:** `orbit.periodSeconds` at `4.9e-324` in Flyglabbet, Månringen and Tvillingarna.
- **`FiringProbe`, 10 s, firing:**
  - With `4.9e-324`, 1e-300, 1e-200 and 1e-150, 4 of 1,140 cases ended at NaN. These were the three periods, and Flyglabbet's `freeBodies[0].mass` at `4.9e-324`.
  - With `1e-307` and `1e-305`, 4 of 570 ended at NaN: the three periods and the same mass, all at `1e-307`.
- **`EditorFieldPlayProbe`, the game's editor:**
  - Open Tvillingarna, find "lillmånen", and type `5e-324` into `orbit.periodSeconds`.
  - The status line stays empty, and the problems say "Inga fel.".
  - F5 starts the test play with ship 0 at NaN from the first frame. It runs 1,200 frames without an exception.
  - With `1e-307` the ship is finite at frame 0 and NaN by frame 300.
  - `EditorFieldCanvasProbe`: the editor's canvas and overview draw at 0, 1, 10 and 100 s without throwing.
- **`NanDuelProbe`, an own level:** Tvillingarna with that period, chosen as "Prov (egen)".
  - The duel starts with the ship at NaN, or at NaN by frame 300 with `1e-307`.
  - No exception came in 1,200 frames, but the match can be neither played nor won.
- **The test play does not run the check.** It reads the level through the format only (`EditorModel.java:981-1001`, `GameFlow.java:541-550`). So only a bound in the format would stop it there, as D3's bound now does for the pad.

**Why it matters:**

- **It is D3's class:** a number that the format accepts and the simulation cannot hold. And it is D1's scenario: a number typed in the editor that the check calls fine, with a match that cannot be played.
- **The freeze.** 0064 freezes level format 5 with "the bounds of `LevelChecks`". A smallest size added after the signature would need format 6.

**Fix:**

- **In the same walk:** a number that is not zero must be at least 1e-6 either way, the reciprocal of `MAX_NUMBER`. The smallest non-zero number in any shipped level or the editor's defaults is 0.05, so no shipped file would be refused.
- **An alternative:** targeted bounds, such as a period of at least one tick and a mass of at least a set minimum.
- **The value is the customer's.** Then revise 0064's D1 line again.

**Build rules:**

- `NumbersTest` refuses `5e-324` and `-1e-7` in every number shape of every shipped level, as it does `1e155`.
- `ExtremeNumbersTest` adds `5e-324`, `1e-307` and the bound ±1,000,000 to its values, and plays long enough to reach the NaN (see N16).

### D7 — Defect: the wall grid lists an edge in every cell of its bounding box, so a 21 KB level exhausts 2 GB in `Simulations.check`, and a 51 KB own level stops the game from starting

**What and where:**

- **How the grid lists edges.** `Walls` lists each edge in every grid cell that its bounding box touches (`Walls.java:68-79`), with cells of 256 e. Each entry is first a boxed `Integer` in an `ArrayList`.
- **Why that is costly.** A field of 200,000 e has 782 × 782 = 611,524 cells. An edge across the field is listed in all of them.
- **No bound applies.** Nothing in format 5 bounds the number of corners.
- **Where the level is checked.** The game checks every own level at start, through `GameData.addOwnLevel` → `checkPlayable` → `Simulations.check`, per rule set and mode (`GameData.java:135-150`, `:164-166`).
- **What is caught.** `GameFlow.loadOwnLevels` catches `FormatException` and `RuntimeException` (`GameFlow.java:962-964`), and `DesktopLauncher.main` catches `RuntimeException` (`:61`). An `OutOfMemoryError` is neither.

**Evidence (run by me):**

- **`GridMemoryProbe`:**
  - **The level:** the editor's new level at 200,000 e each way, edge `wall`, plus one wall whose corners zigzag between opposite sides of the field.
  - **The steps:** the level is written and read back by the format, then checked by `Simulations.check(MatchSetup)` for a duel with four Fighters, at `-Xmx2g`.

| Corners | File | Result |
|---|---|---|
| 10 | 1,431 bytes | 158 ms; 83 MB of heap in use afterwards |
| 100 | 5,926 bytes | 2,044 ms; 405 MB in use |
| 400 | 20,905 bytes | **`OutOfMemoryError` after 53 s** |

- **`GridOwnLevelProbe`:** the same level as an own level, `banor/sicksack.json`, then `GameSession.open`.
  - **50 corners, 2 GB:** opened after 918 ms.
  - **400 corners, 2 GB:** **`GameSession.open` threw `OutOfMemoryError` after 40 s.**
  - **1,000 corners (50,911 bytes), the JVM's default heap** (4 GB on this 16 GB machine): **`OutOfMemoryError` after 154 s.**

**Why it matters:**

- **Round 1's D1 scenario.** A player's file, small and within every bound of the format, stops the game from starting, and the game cannot get past it until the file is removed by hand. A level handed from player to player (FX_R11.15) reaches it as well.
- **The frozen contract.** 0064 freezes "For any level, it returns a list of problems and does not throw". `Simulations.check` throws for this level.
- **FX_R19.05** ("Felaktiga datafiler ska ge ett felmeddelande som anger fil och fält, inte en krasch") is `klar`, and this is a counterexample. Its status is the `kravrevisor`'s to judge.
- **The shipped levels are not affected.** Their fields are small, so their edges touch few cells.

**Fix:**

- **No format change is needed.** List an edge only in the cells its segment passes through. Then the memory grows with the edges' length / 256 e instead of the area of their boxes: about 1,600 cells for an edge across the field, instead of 611,524.
- **FX_R04.22's promise still holds.** If an edge comes within r of a point, its nearest point lies inside the point's query box, and so does that point's cell, in which the edge is then listed.
- **What the builder must watch.** The order in which `query` returns edges may change, so the reference sums may need recording again. That is for the builder to judge.
- **An alternative** is a bound on corners in format 5, which is a format change and would have to be made before the signature.

**Build rule:** a test that checks the 400-corner zigzag level at the size bound within a time limit, under the test JVM's heap. And a `Walls` unit test asserting that an edge is listed in at most about (length / 256 + 2) × 2 cells.

### N16 — Note: three of the new guards are not shown by any test

- **P1 and P6.** The half second of play that `ExtremeNumbersTest` added (`ExtremeNumbersTest.java:152`) did not reach the NaN with the bound raised to `1e300`, nor with the walk turned off. In round 2 the NaN came after 300–600 frames of thrust. Only `NumbersTest` guards the bound. 0052's addendum lists the play among the things "shown by tests", so the play should be long enough, or aimed, to catch it.
- **P2.** No test fails without the `int` bound. Either a case in `NumbersTest` or `ExtremeNumbersTest` that only the `int` bound refuses (such as `pads[].team` at 2,000,000), or the bound is not needed.
- **P4.** No test fails when the inside is carried across places a radius or more apart. Fixing D4's residual should come with a test of a thin wall between two places along a seam, for an object of radius 1 e or less.

### N17 — Note: `Simulations.check`'s list is not complete

The Javadoc says "Otherwise it lists:" and gives four kinds of problem (`Simulations.java:16-29`). The check also lists three more, and has one more rule that the Javadoc does not state:

- fewer than one player slot (`LevelRules.java:113`);
- more loose objects and ships than a world holds (`:115`);
- fewer start points than players (`:129`);
- **the tuning rule:** a tuning value the simulation has no meaning for is listed, and then nothing else is judged (`:92-98`). So a malformed level gives the format's message as its one problem only when the tuning is sound.

**Fix:** a few words in the Javadoc. No build rule is needed.

### N18 — Note: `NumbersTest`'s message check is looser than in round 1

- **The new check.** `names` (`NumbersTest.java:127-136`) accepts a message that names only the entry, such as `walls[0]`. For a field of the level it accepts any message that contains the field's name. The old case, `…WhenNoDoubleCanHoldIt`, now uses it too.
- **What was required before.** The old case required `walls[0].points[0].x:`.
- **What it would let pass.** The reader's messages still give the full path, so nothing fails today. But "width" would also match "pads[x].width: …".
- **Fix:** keep the old case at the full path, and let only the new case accept the entry or the two-field messages.

### N19 — Note: `w5` has moved on past the commit I reviewed

- **The new commits.** `w5` is at `3aca189`. `2f9d492` changes `LevelRules` and `World`, and adds to 0052 and 0056.
- **What I did there.** I did not review them. I reran four probes on a clone of `3aca189`. D4's residual, D6 and D7 are unchanged there:
  - one 0.5 e loose object: 1,373 ms and 610 ms;
  - the tiny period and mass: 8 of 570 cases at NaN, and "Inga fel." in the editor;
  - the 400-corner level: `OutOfMemoryError` after 47 s.

### The round-2 notes

| Note | Now |
|---|---|
| N11 (the W6 branch) | Closed by 0064's consequences. |
| N12 (the bounds the signature answers) | Closed by 0064's bounds row. The gate report must list the bounds. |
| N13 (`quick` time) | 58 s at a load average of 28.8. |
| N14 (old-version samples in `fix` commits) | Unchanged. |
| N15 (`ExtremeNumbersTest` seeds from the clock) | Unchanged. |

## Proposed build rules

| Finding | Rule |
|---|---|
| D4 residual | The seam timing test with one 0.5 e loose object and a few hundred edges, against a limit relative to the same level without walls, so that P5 fails. |
| D6 | `NumbersTest`: `5e-324` and `-1e-7` refused in every number shape of every shipped level. `ExtremeNumbersTest`: add `5e-324`, `1e-307` and ±1,000,000. |
| D7 | `Simulations.check` on the 400-corner zigzag at the size bound, within a time limit. A `Walls` unit test bounding the cells per edge by its length. |
| N16 | Plant P1, P2 and P4 as the archtest plants its faults, and require each to be caught by name. |

## Verdict for the gate

`18f989d` does what my round 2 asked:

- D3 is fixed, and every case from round 2 now ends in a refusal that names the field;
- `Simulations.check`'s Javadoc states the contract;
- 0064 is revised, with the bounds named as the builder's choice and N11's condition for the merge;
- no rule was weakened, and FX_R18.25 holds.

But two new findings stand in the way:

- **D6 is the same gap as D3, at the small end.** A period or a mass near zero passes the format and leaves the match at NaN, and the editor says "Inga fel.". A bound added after the freeze would need format 6, so it should be fixed before the signature, with a smallest size in the same walk.
- **D7 means a 21–51 KB level within every bound of format 5 exhausts memory.** The frozen check then throws, and the game will not start with such a level among the player's own. It needs no format change, so the customer may choose to record it open. If so, FX_R19.05 cannot be shown whole, and the frozen "does not throw" should be noted as not yet held.

D4's residual, which needs no format change either, may be recorded open, as round 2 allowed. N16–N19 may follow in W6.

So for my part the gate can pass when:

- D6 is fixed;
- D7 is fixed, or explicitly recorded open by the customer;
- 0064's D1 line and 0052's 0.13 s sentence are corrected.
