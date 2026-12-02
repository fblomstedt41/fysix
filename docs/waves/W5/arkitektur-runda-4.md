# W5 gate review, round 4: architecture

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Commit: `6f4bf51` (branch `w5`; `main` is at `90255f4`). Scope, narrow: the answers to my round-3 report (`docs/waves/W5/arkitektur-runda-3.md`: D6, D7, the rest of D4, and the corrections to 0064 and 0052), and the commits `2f9d492`, `3aca189` and `6f4bf51`. This report is the only file I wrote. I changed no code, test, data or document in the repository, and committed nothing.

Severities: **Obstacle** (Hinder: the gate may not be passed), **Defect** (Brist: to be fixed in this wave), **Note** (Notering).

## Verdict in short

- **D6 is fixed.** Every tiny number from round 3 is now refused by the format, naming the field. This holds in the game's editor, for the test play, and for an own level at start. At the new bound itself, 0.000001, ten seconds of firing left no ship at NaN.
- **D7 is fixed.** The 21 KB zigzag level is checked in 71 ms, and the 51 KB own level opens in 0.44 s at the default heap. Before, they ran out of memory.
  - The grid's queries find what they found before. I checked this against the old bounding-box listing and against a scan of every edge, on 14,000 random levels.
  - The cost of a level now grows with its length, not its area. A 5 MB own level still exhausts 2 GB (N23).
- **The rest of D4 is fixed** for every case I measured in round 3. One loose object of 0.5 e and 1,000 walls now takes 0.50 s and 0.10 s; it took 29 s and 27 s before.
  - The new carry is not exact for a wall edge that runs along a seam line, within one rounding step of it (N20).
  - A wall with thousands of corners across a seam is still slow (N23).
- **0064's D1 line and 0052's "0.13 s" sentence are corrected.**
- **New, D8 (Defect): D6's bound refuses numbers that the editor's own tools make.**
  - The editor draws a wall straight up from the corner of the field with snapping on, or turns a moving loose object or a corner wall a quarter turn.
  - These give numbers such as `6.1e-14` where 0 was meant. The format now refuses them, so the level cannot be saved or played, and the panel shows the number as "0".
- **No rule was weakened,** and **FX_R18.25 holds** for all three commits. 0052's note covers the stricter reading of whole numbers only for levels, but the change applies to every format (N22).
- **I planted nine faults.** Six were caught. The three that were not are the grid's rounding margin, the query box of the new crossing test, and the value of the small bound (N21).

## What I ran and what I only read

**Run by me:**

- **`./gradlew quick`:**
  - **Where and how:** a private `git clone --shared` of the repository at `6f4bf51`, in the session's scratchpad, with `--rerun-tasks --no-build-cache`.
  - **Result:** BUILD SUCCESSFUL in 1 min 8 s; 85 of 85 tasks executed. The load average was 11.2 at the end, from other reviewers' builds.
  - **Tests:** 760, with 0 failures and 0 skipped. By module: client-core 263, sim 252, editor-core 66, format 50, session 32, archtest 27, ai 22, kravtool 14, lab 12, client-gdx 10, desktop 9, testkit 3.
  - **`kravCheck`:** 409 requirements, 131 done, 205 cited by tests.
  - **The new tests:** the zigzag test took 0.09 s and the seam timing test 0.52 s. `NumbersTest`'s case took 2.12 s.
- **Round 3's probes,** recompiled with `javac` against the clone's class folders and run on its `assets`:
  - `FiniteExtremeProbe` and `FiringProbe` (D6);
  - `EditorFieldPlayProbe`: the game's editor, Tvillingarna's moon period, then F5;
  - `NanDuelProbe`: an own level, then a duel;
  - `GridMemoryProbe` and `GridOwnLevelProbe` (D7);
  - `SeamTimeProbe` (D4): round 3's whole table.
- **New probes, built in the same way:**
  - `GridCompareProbe`: the new grid against the old bounding-box grid (`Walls.java` from `3aca189`, renamed) and against a scan of every edge.
  - `SeamOracleProbe`: the seam check's own `LevelRules$Probe`, called by reflection, against a full scan at every place. I ran it on `6f4bf51` and on `3aca189`.
  - `CornerRunProbe` and `CornerLevelProbe`: seeded matches on both builds, with the state hashes compared. The first plays the shipped levels; the second plays levels with 80 small walls at the grid's cell lines.
  - `WholeNumberProbe`: fractions in whole-number fields of three formats, at `18f989d` and at `6f4bf51`.
  - `TinyEditProbe`: the editor's angle snapping, quarter turn and half-turn symmetry, then the editor's check and saving.
  - `SeamSawProbe`: a sawtooth wall across the seam lines.
- **Nine planted faults,** each in the clone and each followed by the test tasks it should trip. The clone was restored after each, and its classes rebuilt before I ran any more probes.
- **Scripts and checks:**
  - `git diff 18f989d 6f4bf51` for the build and rule files;
  - FX_R18.25 per commit, with `git diff-tree`;
  - the SHA-256 of `game-race.png` against `bilder-runda-4.md`.

**Read, not run:**

- **The diffs** of `2f9d492`, `3aca189` and `6f4bf51`.
- **Code:**
  - `Walls` whole;
  - `LevelRules.seams`, `seam`, `Probe` and `liftOff`;
  - `LevelChecks.finite`, and `JsonCodec`;
  - the callers of `Walls.query` in `Mover`;
  - `Respawns.comeBack`, `pushAside` and `away`, and `Race`'s gate passing;
  - `World.across` and `held`, and `SceneBuilder.addLine`;
  - `Affine`, `Snapping.toAngle`, `EditorModel.snappedCorner`, `PropertyRows.format` and `LevelDocument.file`.
- **Tests:** `LevelRulesTest`'s three new and changed tests, the change to `RaceTest`, and the change to `NumbersTest`.
- **Documents:** 0052's last two addenda, 0056's addendum, 0064's D1 line and freeze table, and `granssnitt.md`'s `Formats` row.

**Not checked:**

- **The window.** I did not open it.
- **D8 through the game's editor.** I did not click through it. I showed D8 with the editor-core functions that the game's editor calls (`EditorModel.java:540-543` calls `Snapping.toAngle`; the turn tool applies `Edit.Rotate`). That the panel shows such a number as "0" I read from `PropertyRows.format`; I did not see it.
- **Builds:** `check`, `renderProbe`, `labb`, `soak`, `perf`, `smoke` and `tools/hooks/test-hooks.sh` were not run.
- **The W6 branch.**

## D6 again: fixed

| Probe and input | At `18f989d` (round 3) | At `6f4bf51` |
|---|---|---|
| `FiniteExtremeProbe`: ±1e-300, 4.9e-324 and ±1e-10 in all 285 number shapes of the shipped levels, 240 steps | 1,425 cases; 3 ended at NaN | **All 1,425 refused by the format** |
| `FiringProbe`, 10 s, firing: 4.9e-324, 1e-300, 1e-200, 1e-150 | 1,140 cases; 4 at NaN | **All 1,140 refused by the format** |
| `FiringProbe`: 1e-307, 1e-305 | 570 cases; 4 at NaN | **All 570 refused by the format** |
| `EditorFieldPlayProbe`: Tvillingarna, `lillmånen`'s `orbit.periodSeconds` typed as `5e-324`, `1e-307` or `0.0000009`, then F5 | "Inga fel."; the test play started with the ship at NaN | **The problems say** "Fel: bodies[lillmånen].orbit.periodSeconds: must be 0, or at least 0.000001 either way". **F5 starts no test play**; the status line says "Provspelet kan inte börja: …" with the same words. |
| The same with `0.000001` | — | "Inga fel."; the test play ran 1,200 frames with thrust, and the ship stayed finite. |
| `NanDuelProbe`: Tvillingarna as an own level with the period `5e-324` or `1e-307` | A duel with the ship at NaN | **The game opens.** The menu says "En egen bana gick inte att läsa: banor/prov.json: bodies[lillmånen].orbit.periodSeconds: must be 0, or at least 0.000001 either way". |
| The same with `0.000001` | — | The duel ran 1,200 frames with thrust, and the ship stayed finite. |

**At the bound itself:** `FiringProbe` with 1e-6, −1e-6, 1.0000001e-6 and 0.999999e-6, for 10 s with every ship firing:

- 1,140 cases: 485 refused by the format, 121 by the check, and 534 ran clean;
- none ended at NaN.

**The whole-number fields:** a fraction such as `"team": 5e-324` used to be cut to 0 without a word. The reader now refuses it (`JsonCodec.java:32`); see N22 for how far that reaches.

## D7 again: fixed

`GridMemoryProbe`: the editor's new level at 200,000 e each way, edge `wall`, and one wall that zigzags across the field. It is written and read back by the format, then checked by `Simulations.check(MatchSetup)` at `-Xmx2g`.

| Corners | File | Round 3 | Now |
|---|---|---|---|
| 10 | 1,431 bytes | 158 ms; 83 MB in use | 41 ms; 42 MB in use |
| 100 | 5,926 bytes | 2,044 ms; 405 MB | 51 ms; 43 MB |
| 400 | 20,905 bytes | **`OutOfMemoryError` after 53 s** | **71 ms; 54 MB** |
| 1,000 | 50,911 bytes | — | 74 ms; 82 MB |
| 5,000 | 253,811 bytes | — | 320 ms; 217 MB |
| 20,000 | 1,019,710 bytes | — | 1,046 ms; 745 MB |
| 50,000 | 2,546,178 bytes | — | 2,546 ms; 1,831 MB |
| 100,000 | 5,087,523 bytes | — | `OutOfMemoryError` after 16.5 s (N23) |

`GridOwnLevelProbe`, the same level as an own level, then `GameSession.open`:

| Case | Round 3 | Now |
|---|---|---|
| 400 corners, 2 GB | `OutOfMemoryError` after 40 s | **Opened after 236 ms** |
| 1,000 corners, the default heap (4 GB) | `OutOfMemoryError` after 154 s | **Opened after 437 ms** |
| 50,000 corners, default heap | — | Opened after 6.0 s |
| 100,000 corners (5.1 MB), default heap | — | Opened after 13.1 s |

### Does the grid still find what it found before?

I compared the new grid with the old one, and both with a scan of every edge, in `GridCompareProbe`. The old grid is `3aca189`'s `Walls`, listing each edge in every cell of its bounding box, renamed and compiled beside the new one.

**The random cases:**

- **The levels:** field sizes from 1 e to 200,000 e, among them multiples of 256 e. Each has 1–6 walls of 3–9 corners.
- **The corners:**
  - on the cell lines, and 1e-9 or 1e-7 off them;
  - on the field's sides, and up to 20 % outside the field;
  - with upright and level edges.
- **The queries:** 300 per level. Each has a box (sometimes of zero size), a point with a reach, and a step (often level or upright).
- **The seeds:** 1–4,000 and 50,000–59,999, so 14,000 levels in all.

| Question | Result |
|---|---|
| An edge that meets the closed box, decided exactly in rational arithmetic, but is not returned | **0** of 4.2 million boxes, for the new grid and for the old |
| `edgeWithin` differs from a scan of every edge with the same `distanceToSegment` | **0** of 4.2 million, new and old |
| `edgeCrosses` differs from a scan of every edge with the same `pathCrossesSegment` | **0** of 4.2 million steps (706,820 of them crossing) |
| Grid entries | New 22.3 million, old 399 million (18 times fewer) |
| The order in which the edges within reach come | **Differs** in 381,321 of 1,257,620 lists of two or more edges (30 %) |

**What I conclude:**

- **The sets are the same.** Every caller that keeps only the edges within reach gets the same edges.
- **The order is not.** `Mover.pushOutOfOverlaps` (`Mover.java:312-330`) pushes away from the edges in query order, so in a corner the result could in principle differ.
- **I found no case where it does.** I ran seeded matches on `3aca189` and on `6f4bf51`, with four Fighters on random inputs:
  - 44 matches of 30 s and 176 matches of 60 s on the shipped levels, in every mode;
  - 16 matches of 60 s on Gruvan with 80 small walls at the cell lines, hashed every 10 s.
- **All state hashes were the same.** So were `DeterminismTest`'s recorded sums. Recordings are bound to the program (`ReplayException`), so an order change could not break an old recording. I record the order change as an observation, not a finding.

## The rest of D4: fixed for every case I measured

`SeamTimeProbe`: the editor's new level at 200,000 e each way, edge `wrap`, with octagonal walls. Times are in ms, as `LevelCheck.check` / `Simulations.check(MatchSetup)`.

| Walls (edges) | Loose objects, radii | Round 3 (`18f989d`) | Now |
|---|---|---|---|
| 50 (400) | none | 128 / 82 | 130 / 83 |
| 200 (1,600) | none | 271 / 85 | 222 / 81 |
| 50 (400) | 5: 0.5–1.98 e | **2,563 / 1,242** | **321 / 103** |
| 200 (1,600) | 10: 0.5–3.83 e | **10,071 / 4,798** | **491 / 144** |
| 1,000 (8,000) | 20: 0.5–7.53 e | **57,343 / 29,376** | **811 / 220** |
| 50 (400) | one, 0.5 e | 1,339 / 646 | 195 / 72 |
| 50 (400) | one, 1.0 e | 1,321 / 637 | 188 / 71 |
| 50 (400) | one, 1.01 e | 188 / 66 | 189 / 83 |
| 50 (400) | 5: 5–25 e | 185 / 72 | 191 / 74 |
| 200 (1,600) | one, 0.5 e | 4,750 / 2,328 | 256 / 107 |
| 1,000 (8,000) | one, 0.5 e | **29,263 / 26,948** | **503 / 98** |
| 1,000 (8,000) | 20: 1.1–20.1 e | 610 / 135 | 657 / 150 |

The timing test now guards the fix: with a full scan at every place put back (Q4 below), it fails.

## 0064 and 0052: corrected as asked

- **0064's D1 line** now names the third round's addendum: the small end, and whole-number fields. The freeze table's bounds row adds "none but zero below 0.000001 either way".
- **0052's "0.13 s" sentence** is marked "Corrected in the third round". It now says the reviewer's case still took 2.6 s, and that the new addendum finishes it.
- **A cosmetic remainder:**
  - 0064 still says "`0052`'s two addenda of 2026-12-02", although it goes on to name a third.
  - In 0052, the addendum titled "(last)" is no longer the last.

## Planted faults

| # | Fault planted in the clone | Result |
|---|---|---|
| Q1 | `Walls`: each column lists only the rows of the edge's two ends there, not those between (`Walls.java:85`) | **Caught,** by 12 or more `sim` tests, among them `CollisionTest`, `DamageTest` and `DeterminismTest`'s recorded reference |
| Q2 | `Walls.MARGIN` set to 0 (`:102`) | **Not caught:** `sim` passes. On 4,000 random levels, `GridCompareProbe` finds 7 edges that meet a box exactly but are missed, and 2 steps where `edgeCrosses` differs from a scan. With the margin there are none (N21). |
| Q3 | `LevelRules.Probe`: a crossing no longer asks again whether the place is inside (`LevelRules.java:279`) | **Caught,** by `aSmallObjectIsJudgedAlongTheWholeSeamToo`, `aSeamIsJudgedAlongItsWholeLengthWhereverItsSidesDiffer` and `LevelWorldTest`'s wrap test |
| Q4 | `LevelRules.Probe`: whether a place is inside is asked of every wall at every place | **Caught,** by the seam timing test (2 s) |
| Q5 | `Walls.edgeCrosses` asks only the start's cell, not the step's box (`Walls.java:168-174`) | **Not caught:** `sim` passes. `GridCompareProbe` finds `edgeCrosses` wrong in 17,666 of 600,000 steps (N21). |
| Q6 | `LevelChecks.MIN_NUMBER` set to 1e-300 (`LevelChecks.java:32`) | **Not caught** by `format`, `editor-core`, `sim` or `client-core`. `FiringProbe` with this bound and values from 1e-299 to 1e-7 found no NaN in 10 s either. So this is a gap in the guard, not a fault I could show (N21). |
| Q7 | Round 3's P2: the `int` bound turned off (`instanceof Integer` became `instanceof Long`, `:291`) | **Caught now,** by `NumbersTest`; it was not in round 3 |
| Q8 | `ACCEPT_FLOAT_AS_INT` enabled again (`JsonCodec.java:32` removed) | **Caught,** by `NumbersTest` |
| Q9 | `Walls` lists each edge across all the rows of its bounding box again | **Caught,** by the zigzag test, which timed out after 5 s |

Error Prone stopped my first version of Q9 at compile time (`UnusedVariable`).

## Rules and FX_R18.25

**No rule weakened:**

- `git diff 18f989d 6f4bf51` touches nothing in `build-logic/`, `tools/`, `gradle/`, `archtest`, `testkit`, `kravtool`, the root build files, `.github/`, `.claude/` or `CLAUDE.md`.
- No `@Disabled`, assumption, tag or `ignoreFailures` was added.
- **The test changes:**
  - **The seam timing test** keeps its 2 s limit and its assertions, with 1,000 walls and radii from 0.5 e where it had 50 walls and radii from 5 e.
  - **`RaceTest`'s dry-racer test** moves its gate from 12 e to 20 e above the floor, halves the pull and uses full gas, so that the level passes the new gate-room rule. Its assertions are kept, with the gate's new height.
  - **`NumbersTest`** gains three values; its message check is unchanged (N18).
- **No forbidden construct.** The new code in `sim` and `format` uses `StrictMath` only. `SceneBuilder.addLine` in `client-core` uses `Math.abs`, which `client-core` may.
- **`3aca189`** changes only `game-race.png` and adds `bilder-runda-4.md`. The image's SHA-256 begins `0e1ac12318c98e3d`, which is the sum that `bildgranskare` approved.

**FX_R18.25:**

| Commit | `api` or format | Decision note in the same commit |
|---|---|---|
| `2f9d492` | None. It changes `sim/internal` and `client-core/internal`, and the data file `kanalen.json`. | 0052 and 0056 gain addenda anyway |
| `3aca189` | None | — |
| `6f4bf51` | `format.api.LevelChecks` (the small bound) and `format.internal.JsonCodec` (whole numbers, in every format) | 0052's third-round addendum, 0064 and `granssnitt.md`'s `Formats` row. These cover levels; for the other formats, see N22. |

## What `2f9d492` does architecturally

- **The wrap hold** (`World.across`, `World.java:498-523`):
  - It allocates nothing per step; the `place` and `nearEdges` arrays are reused.
  - It uses `StrictMath.nextDown`, and asks `walls.contains` (every wall) only when an object actually wraps.
  - The hold is in the simulation, and it takes away the trap the seam check was there to prevent. From here on, the seam check is advice to the builder rather than the only guard.
- **The predicted path broken at a wrap** is presentation logic, in `client-core`'s `SceneBuilder.addLine`, and is shared by the game, the flight lab and the editor's probe. That is where it belongs; nothing new went into `client-gdx`.
- **The gate room** (`LevelRules.java:163`) is `3 * radius + 1`. This restates, as numbers, the push in `Respawns.away` (`Respawns.java:147-158`): reach `radius + r`, plus 1. See N24.

## Findings

### D8 — Defect: the small bound refuses numbers that the editor's own tools make, so a wall drawn or turned along the field's edge cannot be saved or played

**What and where:**

- **The bound.** `LevelChecks.finite` refuses any number between 0 and 0.000001 either way, in every field of a level (`LevelChecks.java:287-290`).
- **What the editor computes.** Its tools work in floating point, and none of them rounds the result:
  - `Snapping.toAngle` sets a corner to `from + length·(cos, sin)` of the snapped angle (`Snapping.java:43-44`). The game's editor calls it for every corner drawn with snapping on (`EditorModel.java:540-543`), and snapping is on from the start (`:123`). Since cos(π/2) ≈ 6.1e-17 and sin(π) ≈ 1.2e-16, a corner drawn straight up from x = 0, or level from y = 0, lands a hair off 0.
  - `Affine.rotation` (`Affine.java:41-45`) does the same in a quarter turn, for corners, and for velocities that are turned.
- **What the builder sees.**
  - The properties panel formats such a number with four decimals and strips the zeros (`PropertyRows.java:274-283`). So it shows "0" (or "-0"), while the problems list says the field "must be 0".
  - `LevelDocument.file` runs `LevelChecks.structure` (`LevelDocument.java:274-279`), so saving is refused.
  - The test play reads the level through the format as well, so it is refused too. I showed that for the moon's period above (D6); I did not run a test play for these cases.

**Evidence (run by me, `TinyEditProbe`, on the editor's new level):**

| Case | Numbers made | The editor's check | Saving |
|---|---|---|---|
| A wall drawn with angle snapping: (0, 0), then straight up, right, and down | Second corner x = `6.123233995736766E-14` | "walls[wall-1].points[1].x: must be 0, or at least 0.000001 either way" (ERROR) | **Refused**, same words |
| A loose object with velocity (0, 10), turned a quarter about its place | velocityX −10, velocityY = `6.123233995736766E-16` | "freeBodies[stone-1].velocityY: must be 0, …" (ERROR) | **Refused** |
| A 300 e square at the field's corner, turned a quarter about its centre | y = `-9.18E-15` and `9.18E-15` | "walls[wall-1].points[0].y: must be 0, …" (ERROR) | **Refused** |
| Half-turn symmetry, a wall along the right edge | Its image lands exactly on x = 0 | No problem | Saved |

At `18f989d`, all of these were accepted; the numbers are harmless anywhere but in a divisor.

**Why it matters:**

- Walls along the field's edges are common; every shipped level has a floor from (0, 0).
- The editor makes a level that its own format refuses, names a field that shows "0", and refuses to save the work.
- This is the opposite of D1's lesson: the editor and the format must agree on what a level is.

**Fix:**

- **Either** the editor rounds what its tools compute, for example by setting a result within 1e-9 of a whole number of e to that number, before it reaches the document. This needs no format change, and keeps the bound as frozen.
- **Or** the bound is narrowed to the fields that are divided by, such as an orbit's period and a loose object's mass (my round-3 alternative).
  - That relaxes format 5. By 0064's own reasoning, a newer file that an older game refuses is a change, so it should be decided before the signature.
- **Either way,** the editor's panel should not show a non-zero number as "0" where the check names it.

**Build rule:** an `editor-core` test that applies angle snapping from (0, 0) straight up, a quarter turn of a moving loose object, and a quarter turn of a corner wall, and requires `LevelDocument.file` not to throw. More general: a seeded test that applies random edits from `Edit` to every shipped level, and requires the result to pass `LevelChecks.structure`.

### N20 — Note: the new seam carry is not exact for a wall edge that runs along a seam line within a rounding step of it

**What and where:**

- **How the carry works.** `LevelRules.Probe.open` (`LevelRules.java:276-286`) asks `contains` again only when `Walls.edgeCrosses` finds an edge across the step.
- **Where it misses.** `Geometry.pathCrossesSegment` returns "no crossing" for an edge exactly parallel to the step (`Geometry.java:50-52`). An edge one rounding step off the seam line can slip through in the same way.
- **The effect.** If the inside changes where every edge at hand is parallel to the step, the stale answer is carried on: as far as the next crossing that is found, or to the end of the seam.
- **Round 3's carry was exact.** It asked `contains` again after any place with an edge within the radius, a test that tolerates rounding.

**Evidence (run by me, `SeamOracleProbe`):**

- **The random cases:**
  - **The levels:** fields 500–2,100 e. Each has 1–8 walls of 3–8 corners, drawn on, one rounding step off, 1e-9 off and 0.5 e off the four seam lines, and elsewhere.
  - **The objects:** one radius per level, from 0.5 e to 25 e.
- **The check:** at every place along all four sides, the actual `LevelRules$Probe` against a full scan, `!contains && !edgeWithin`.

| Build | Levels | Places | Places that differ from the full scan |
|---|---|---|---|
| `3aca189` (round 3's carry) | 23,000 | 65.4 million | **0** |
| `6f4bf51` | 23,000 | 65.4 million | **7,298, in 40 levels** |

- **Where it happens.** In the six of those levels that I inspected, a wall edge ran along the seam line one rounding step off it, such as x = 25.000000000000004 for a seam at 25. Some of those walls also had repeated or crossing corners.
- **What the probe said.** "Closed" where the full scan said "open", for up to 190 e along the seam.

**Why it matters, and why only a Note:**

- The result is a wrong seam problem, or a missing one, in the check: in the editor, and for own levels at start.
- Since `2f9d492`, the simulation holds back any wrap into a wall itself, so no object is trapped either way.
- It needs a wall side within a rounding step of exactly one radius from the edge. D8 shows that the editor's turn tool makes such rounding steps, but hitting that exact line is unlikely.

**Fix:** have `edgeCrosses` also count an edge whose distance to the step is below a small tolerance as a crossing. Or ask again after a place with an edge within the radius, as round 3 did.

**Build rule:** a seeded test in `sim` that compares the seam probe with a full scan at every place, with corners on the seam lines and one rounding step off them, and names the seed of any failure.

### N21 — Note: three of the new guards are not shown by any test

- **`Walls.MARGIN` (Q2).** With it at 0, every test passes. But `GridCompareProbe` finds 7 edges that meet a query box exactly yet are not returned, and 2 wrong `edgeCrosses`, in 4,000 random levels. With 1e-6 there are none. So the margin is doing real work.
- **`edgeCrosses`' query box (Q5).** If it asks only the start's cell, every test passes, while 17,666 of 600,000 random steps get the wrong answer.
- **The value of the small bound (Q6).** `NumbersTest` uses `5e-324` and `1e-307`, so a bound of 1e-300 passes it too. The upper bound, by contrast, is pinned by `1000001`.

**Build rules:**

- A seeded property test in `sim` that compares `query`, `edgeWithin` and `edgeCrosses` with a scan of every edge. Its corners should lie on cell lines and 1e-9 off them, as `GridCompareProbe` does; this guards FX_R04.22 for any later change to the grid.
- In `NumbersTest`, a value just below the bound, such as `9.99e-7`, so that a weaker bound fails.

### N22 — Note: the stricter reading of whole numbers applies to every format, but is recorded only for levels

**What and where:**

- **Where the change sits.** `ACCEPT_FLOAT_AS_INT` is off in the one mapper that reads every format (`JsonCodec.java:22-33`).
- **What it refuses.** A whole-number field now refuses any number written with a point or an exponent, `3.0` and `1e0` included.
- **Which formats.** All of them: levels, rules (`lives`), weapons (`maxLive`), sounds (`priority`), profiles (the statistics), settings, records and texts.

**Evidence (run by me, `WholeNumberProbe`):**

| Input | `18f989d` | `6f4bf51` |
|---|---|---|
| Gruvan, `"team": -1.0`, `-1.5` or `-1e0` | Read (`-1.5` as −1) | "pads[0].team: the value is of the wrong kind" |
| `modern.json`, `"lives" : 3.0` or `3.5` | Read, as 3 | "lives: the value is of the wrong kind" |

**What the documents say:**

- 0052's addendum and 0064's D1 line describe this as part of level format 5.
- 0064's row for weapon format 2 says "Every file that was valid still means the same". A weapon file with `"maxLive": 3.0` was valid and is now refused.
- `granssnitt.md`'s `Formats` row can be read either way.

**Why it matters:**

- The game writes whole numbers without a point, and every shipped file still reads (`quick` passes), so no player's file breaks.
- The freeze should say what it freezes. The message, "the value is of the wrong kind", does name the field.

**Fix:**

- One sentence in 0064: the reader of every format refuses a number with a point or an exponent in a whole-number field. Also in the weapon row.
- A `format` test outside levels, such as `lives: 3.5` refused, naming the field.

### N23 — Note: very large own levels can still exhaust memory or stall the check

**What and where:**

- **The grid's memory.** It now grows with the edges' length, not the area of their boxes: up to about 1,564 cells for an edge across a 200,000 e field, each first a boxed `Integer` (`Walls.java:66-89`).
- **The seam check's cost.** It asks `contains`, which checks every wall, at every crossing of a seam (`LevelRules.java:279-281`). So a wall that crosses a seam many times costs crossings × edges.
- **No size limit.** Nothing bounds the number of corners or the size of an own-level file.

**Evidence (run by me):**

- **Memory (`GridMemoryProbe`):**
  - 1.0 MB of zigzag corners used 745 MB in the check; 2.5 MB used 1.8 GB; 5.1 MB exhausted 2 GB.
  - As an own level at the default 4 GB heap, 5.1 MB opened after 13.1 s.
- **Seam time (`SeamSawProbe`):** two sawtooth walls across the bottom and top seams of a 200,000 e wrapping field, with 20 loose objects of 1–20 e. Times as `LevelCheck.check` / `Simulations.check`:

| Edges | No loose objects (ms) | 20 loose objects (ms) |
|---|---|---|
| 2,006 | 291 / 78 | 885 / 310 |
| 10,006 | 788 / 238 | 6,866 / 3,232 |
| 40,006 | 5,369 / 2,464 | 97,238 / 47,793 |

- **File sizes.** At about 51 bytes per corner (the 1,000-corner file was 50,911 bytes), 10,006 corners come to about 0.5 MB. This size is estimated, not measured.

**Why it matters:**

- This is D7's and D4's class, but now at hundreds of kilobytes to megabytes, not tens of kilobytes. No hand-made level comes near it.
- 0064 freezes "does not throw" for any level.

**Fix, if the customer wants one:**

- A limit on an own level's file size when the game reads it (no format change).
- Or a limit on corners in format 5, decided before the signature.
- Or let `contains` use the grid.

### N24 — Note: the gate-room rule restates the push-aside geometry as numbers

**What and where:**

- **The check.** `LevelRules` asks a gate's centre for `3 * radius + 1` of room (`LevelRules.java:163`).
- **The push it mirrors.** It mirrors `Respawns.away`, which pushes an object to `radius + r` plus 1 from the centre (`Respawns.java:130, 140, 147-158`).
- **They are not tied.** Nothing ties the two together; a change to the push would leave the check behind without a word.
- **What it assumes.** The check assumes that the object pushed is a ship of the same radius. A loose object of radius r ends up to `radius + 2r + 1` from the centre.

**Fix:** one method or constant in the `sim` package that both use. Whether larger loose objects matter is the flight lab's to judge.

### The round-3 notes

| Note | Now |
|---|---|
| N16 (guards without tests) | **P2 and P4 are now guarded** (Q7, and Q3 for the new carry). P1 and P6 are still guarded only by `NumbersTest`. |
| N17 (`Simulations.check`'s list) | Unchanged; `Simulations.java` is not in the diff. |
| N18 (`NumbersTest`'s looser message check) | Unchanged. |
| N19 (`w5` past the reviewed commit) | Closed: this review is of `w5`'s head. |

## Proposed build rules

| Finding | Rule |
|---|---|
| D8 | An `editor-core` test: angle snapping from (0, 0) straight up, quarter turns of a moving loose object and of a corner wall; `LevelDocument.file` must not throw. More general: random edits on every shipped level must pass `LevelChecks.structure`. |
| N20 | A seeded `sim` test comparing the seam probe with a full scan at every place, with corners on the seam lines and one rounding step off them. |
| N21 | A seeded `sim` test comparing `Walls.query`, `edgeWithin` and `edgeCrosses` with a scan of every edge, with corners on cell lines and 1e-9 off them. `NumbersTest`: add `9.99e-7`. |
| N22 | A `format` test: `lives: 3.5` in a rules file is refused, naming the field. |

## Verdict for the gate

`6f4bf51` meets the conditions I set in round 3:

- **D6 is fixed.** Every tiny period and mass is refused by the format, in the editor, for the test play and for an own level, and nothing at the new bound went to NaN.
- **D7 is fixed,** and the grid still finds every edge that it found before.
- **0064's D1 line and 0052's sentence are corrected.**
- **The rest of D4 is fixed** for every case I measured.
- **No rule was weakened,** and FX_R18.25 holds.

The fix for D6 brings a new **Defect, D8.** The bound refuses the tiny numbers that the editor's own snapping and turning produce, so a wall drawn up from the corner of the field cannot be saved or played, and the panel shows the offending number as "0". It should be fixed in this wave. The simplest fix, rounding in the editor, needs no format change, so it does not stand in the way of the freeze. If the builder would rather narrow the bound in the format, that must be decided before the signature.

There is **no Obstacle.** For my part the gate can pass once D8 is fixed. N20–N24 may follow in W6, provided the gate report records them.
