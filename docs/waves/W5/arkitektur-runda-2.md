# W5 gate review, round 2: architecture

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Commit: `90255f4` (`main`). Scope: the twelve commits since my first round (`e854ee2..90255f4`), measured against my first-round report (`docs/waves/W5/arkitektur.md`), ADR 0064, the 2026-12-02 addenda of 0052, 0056 and 0060, `docs/arkitektur/` and `CLAUDE.md`. This report is the only file I wrote. I changed no code, test, data or document, and committed nothing.

Severities: **Obstacle** (Hinder: the gate may not be passed), **Defect** (Brist: to be fixed in this wave), **Note** (Notering).

## Verdict in short

- **D1 is fixed for everything my first round showed.** All four probes, rebuilt against `90255f4`, now give a refusal that names the field, or a listed problem. Nothing throws, and the game opens.
- **A residual of D1 remains (D3, Defect).** A finite number large enough that its square overflows a double passes both the format and `Simulations.check`, when it is a wall corner or a pad's width. Above about 1.3e154 that is enough. The ships then stand at NaN.
  - I typed a pad width of `1e155` in the game's editor. The check said "Inga fel.", and the test play then threw from `GameSession.panes`.
  - This is the round-1 scenario with a pad in place of the field.
- **D2 is corrected.** I checked every item against the code. One gap remains in what 0064 freezes: the Javadoc of `Simulations.check` does not state the contract that 0064 freezes (D5, Defect).
- **ADR 0064 agrees with my freeze table,** with the differences listed below. Its claim that D1 "is done" must wait for D3.
- **New in these commits:** the wrap-seam check of `8e9eb28` costs (field ÷ step) × wall edges × (1 + loose-object radii). On a wrapping level at the format's size bound, the editor's check took 1.2 to 15.7 s per edit (D4, Defect).
- **No rule was weakened.** Nothing changed in `build-logic/`, `tools/hooks/`, `archtest`, `testkit`, `kravtool` or the root build files.
- **FX_R18.25 holds** for all four commits that touch an `api` package, format code or the tuning file.
- **Five Notes,** N11–N15.

## What I ran and what I only read

**Run by me:**

- **`./gradlew quick`:**
  - **Where:** a private `git clone --shared` of `90255f4`, in the session's scratchpad, outside the repository's working tree.
  - **How:** `--rerun-tasks --no-build-cache`.
  - **Result:** BUILD SUCCESSFUL in 1 min 36 s; 85 of 85 tasks executed. The load average was 9.8–11.3 over the minutes before (other reviewers' builds).
  - **Tests:** 751 tests, 0 failures, 0 skipped. By module: client-core 261, sim 246, editor-core 66, format 49, session 32, archtest 27, ai 22, kravtool 14, lab 12, client-gdx 10, desktop 9, testkit 3.
  - **`kravCheck`:** 409 requirements, 127 done, 204 cited by tests.
- **My four first-round probes,** recompiled with `javac` against the clone's class folders and Jackson 2.23.0, and run on the clone's `assets`: `NonFiniteProbe`, `OwnLevelProbe`, `EditorWidthProbe`, `EditorSessionWidthProbe`.
- **Eight new probes of my own,** in the same way:
  - `FiniteExtremeProbe`: large finite values, through the format, the check and a match.
  - `NanDuelProbe`: a duel in the game on an own level with one number changed.
  - `EditorPadProbe` and `EditorPadPlayProbe`: a pad's width in `editor-core`, then in the game's editor with a test play.
  - `SeamTimeProbe`: the cost of the checks on large wrapping levels.
  - `PlayersProbe`: odd numbers of player slots for `Simulations.check`.
  - `PlayerFilesProbe`: settings, records and profiles with extreme values.
  - `CodecProbe`: deep nesting and long number literals.
- **Scripts:**
  - FX_R18.25 per commit, over `git diff-tree`.
  - `git diff e854ee2 90255f4` for the build and rule files.
  - A grep of the new production code for the forbidden constructs.
  - A count of `tuning.json`'s names, and of the largest number per field in the shipped levels.

**Read, not run:**

- The diffs of all twelve commits.
- **The code behind the fixes:** `LevelChecks`, `JsonCodec`, `LevelRules`, `Walls`, `Pads`, `Pilot`, `Simulations`, `Gravity`, `WorldView`, `HomeFiles`, `HomeDirectory`, `GameSession.open`, `GameFlow.loadOwnLevels`, and `EditorModel.problems` and `aids`.
- **The editor's window code:** `EditorPointer.up`, `EditorScreen.refresh`, `DesktopLauncher.main`, and `editor-core`'s `Checks.matches`.
- **The new tests:** `NumbersTest`, `ExtremeNumbersTest`, and the client-core tests of `8cebcbd`.
- **Documents:** ADR 0064, the addenda of 0052, 0056 and 0060, the ADR README, `moduler.md` and `granssnitt.md`.
- **The W6 branch** (`worktree-agent-ac89adb46e35f22e7`): its `LevelChecks`, `JsonCodec` and `TuningV4ToV5`, read by `git show`. I did not build it.

**Not checked:** the window (not opened); `check`, `renderProbe`, `labb`, `soak`, `perf` and `smoke` (not run). What the program does after an exception is read from `DesktopLauncher.main` (`:61-70`, which ends the program on any `RuntimeException`), not seen.

## D1: the first round's probes again

| Probe and input | At `e854ee2` | At `90255f4` |
|---|---|---|
| `NonFiniteProbe`, `1e999` in Grottan's width, height and first wall corner, Tvillingarna's first radius, and Runt planeten's width | Accepted. `Simulations.check` threw `IndexOutOfBoundsException`; the corner gave NaN ships. | **All refused by `Formats.readLevel`, naming the path**, e.g. `grottan.json: walls[0].points[0].x: the number is too large to be used`. |
| `NonFiniteProbe`, `1e9` in the same places | `Simulations.check` ran out of memory at 2 GB. | **Width and height are refused:** `width, height: at most 200000 e each`. The radius is refused by its range. A corner at `1e9` is read; the check passes, and after 240 steps the ships are finite. |
| `OwnLevelProbe`: an own level `banor/stor.json` with width `1e999` | `GameSession.open` threw. | **The game opens.** The main menu says "En egen bana gick inte att läsa: banor/stor.json: width: the number is too large to be used", and the cause is logged. |
| `EditorWidthProbe`, `LevelDocument` with width `1e10`, `1e20`, `1e9` or `200001` | At `1e10`, out of memory after 53 s. | **The edit is accepted, and the problem is listed.** `LevelCheck.check` lists one problem, `width, height: at most 200000 e each`, in 3–6 ms. `PhysicsAids.of` refuses with `IllegalArgumentException`, which is its documented contract, and `EditorModel.aids` catches it. At `200000` there is no problem, and the aids are made in 5 ms. |
| `EditorSessionWidthProbe`: the game's editor, `enter("width", …)` with `1e20`, `1e9`, `200001` or `-1e300` | At `1e20`, `problems()` and `canvas()` threw `NegativeArraySizeException`. | **The editor goes on.** `problems()` lists "Fel: width, height: at most 200000 e each" (or "must have a size"), and `canvas()` draws. `1e999`, `NaN` and `Infinity` are refused at typing: "Bredd: ett tal behövs, inte '1e999'". |

**The four parts of my proposed fix:**

1. **`JsonCodec` and `LevelChecks`:** done.
   - `JsonCodec.finite` (`JsonCodec.java:57`, `:116`) walks every file before anything is built from it.
   - `LevelChecks.structure` bounds the field and walks every number of a level (`LevelChecks.java:55-59`, `:264`).
   - `CodecProbe`:
     - a 400-digit width is refused as too large;
     - nesting 5,000 deep is refused by Jackson's limit of 1,000;
     - `1e-999` reads as 0 and is refused as no size.
2. **`Simulations.check`:** done. `LevelRules` runs `LevelChecks.structure` first (`LevelRules.java:102`). `PlayersProbe`: −1, 0, 1,000 and `Integer.MAX_VALUE` player slots each give a listed problem.
3. **Defence in depth:** done for own levels (`GameFlow.java:962-966`).
   - **The player's other files hold too.** `PlayerFilesProbe` tried 193 one-value changes in the player's `settings.json`, `rekord.json` and `profiler.json`: every number shape set to ±1e300, ±2³¹, −1, 0 and 0.5, and every string to `""` and `zz`. Each time it opened the game and went through Spela, Inställningar and Profiler. Nothing escaped `GameSession`.
   - **The editor's half was not done.** The 0052 addendum gives the reason, and I accept it: the crash in D3 below is in the test play, not in the check or the aids, so such a catch would not have caught it either.
4. **The build rule:** done as `NumbersTest` and `ExtremeNumbersTest`. Both have blind spots, which D3 and D4 show.

## D2: item by item

All checked against the code at `90255f4`:

| Item | Now |
|---|---|
| **`moduler.md`, the `format` row** | `ShipDef` version 3 and `ProfilesDef` are named. |
| **`moduler.md`, the `ai` row** | `Bots.racer` is named. |
| **`moduler.md`, the `client-core` row** | Its `api` list has `HomeFiles`, and the row names `BestTimes`, `ProfileStore`, `SettingsStore`, `LevelMarks`, own levels and the race display. |
| **`moduler.md`, the `lab` row** | "Elva scener", which agrees with the eleven in `Lab.java:20-30`. |
| **`moduler.md:11`** (first round, N7) | Now says that `editor-core` holds the six rules, and names the test. |
| **`granssnitt.md`** | `WorldView` has `gates()`. `SimEvent` and `WorldView` are "fryst vid W4-grinden (`0055`); tillägg i W5". |
| **`WorldView.gravityAt`** | Bodies, gravity points, zones and the fixed pull, all scaled by the gravity factor. This agrees with `Gravity.finish` (`Gravity.java:46-51`). |
| **`FormatVersion`** | Levels to 5, tuning to 5 and ships to 3, each with its ADRs. |
| **`HomeFiles`** | The class Javadoc is right. `read` and `setAside` now say what `HomeDirectory` does: it logs and returns empty bytes, and it logs and returns the intended name (`HomeDirectory.java:35-45`, `:80-92`). |
| **`GameSession.Environment`'s `@param home`** | Right. |

**The ADR README** now describes dated addenda. That closes the first round's N9 for the README; the plan's module table is still open (see below).

**Still missing:** the Javadoc of `Simulations.check`, which 0064 freezes (D5).

## ADR 0064 against my freeze table

| Item | My round-1 proposal | 0064 | Judgement |
|---|---|---|---|
| **Level format 5** | Fields, value lists, and bounds once D1 is in place | The same, with "the bounds of `LevelChecks`", among them 200,000 e. W6's objects and W7's zone triggers mean format 6. | **Agrees.** But those bounds do not yet keep every number computable. Freeze after D3. |
| **Tuning format 5** | 83 names | 84 names, with `race.lostTime` | **Agrees.** I counted 84 names in `tuning.json`. `TuningV4ToV5` adds seven, and `0990515` added the last with its 0056 addendum. |
| **Ship format 3** | Equipment and magazines | The same | **Agrees.** |
| **Records 1, profiles 1** | — | The same | **Agrees.** |
| **Weapon format 2** | As `0055` froze it, with `ammoCost` (N1) | Says the widening in `0055`'s terms | **Agrees.** N1 is closed. |
| **`sim.api`, W5's additions** | My list | The same list | **Agrees.** No `sim.api` signature changed since round 1, only the Javadoc of `gravityAt` and `predictPath`. |
| **`HomeFiles`** | Four signatures, with N6 and D2 fixed | Its four methods, as the Javadoc now says. `setAside`'s limit is listed as open. | **Agrees.** N6 is closed by documentation. |
| **`Simulations.check`** | For a level the format accepts: a list, never a throw | For any level: a list, never a throw | **Broader than I asked, and it held in my probes.** No throw in the about 1,450 levels I tried, and a NaN corner made in memory is listed. But the Javadoc does not say so (D5), and nothing bounds the time (D4). |
| **Not frozen** | Five items | The same five | **Agrees.** |

0064's status line conditions it on the customer's signature, and no approval is claimed. Its statement "D1 … This is done" must be revised when D3 is fixed.

## Rules and FX_R18.25

**No rule weakened:**

- `git diff e854ee2 90255f4` is empty outside `docs/`, `assets/`, and the main and test sources of modules. So `build-logic/`, `tools/hooks/`, the root build files and `gradle/` are unchanged.
- `archtest`, `testkit` and `kravtool` are unchanged too.
- **No new `@Disabled`, assumption, tag or `ignoreFailures`.**
- **The changed test values** each follow a recorded decision:
  - two reference sums, `DeterminismTest` and `MatchDeterminismTest`, recorded again for `race.lostTime` (0056);
  - `SimApiContractTest`: 51 → 52 names;
  - `CannonTest`'s field: 1,000,000 → 200,000 e (0052 addendum);
  - two test levels made well formed.
- **No forbidden construct in the deterministic modules.** The new production code in `sim`, `format` and `editor-core` uses `StrictMath` only, and `Locale.ROOT` for its one `String.format`. The `Math` calls in the diff are all in `client-core` and `client-gdx`.

**FX_R18.25,** commit by commit:

| Commit | What it touches | Decision note |
|---|---|---|
| `0990515` | `TuningV4ToV5` and `tuning.json` | 0056 addendum |
| `8cebcbd` | `LevelChecks` and `JsonCodec` | 0052 addendum, and `granssnitt.md` |
| `3e935c4` | Javadoc in four `api` files | 0064, and `granssnitt.md` |
| `b8d480c` | `WorldView.predictPath`'s Javadoc, whose meaning changes | 0052 addendum |

No other commit in the range touches an `api` package or format code.

**`predictPath` in a frozen interface.** `WorldView` is frozen since `0055`. `granssnitt.md:3` allows a frozen interface to change with a decision note, which `b8d480c` has. The query now answers as the simulation moves a ship.

## Findings

### D3 — Defect: the residual of D1; a finite number whose square overflows passes both checks, and a pad typed 1e155 wide crashes the test play

**What and where:**

- **Finite is the only requirement.** `LevelChecks.finite` (`format/.../api/LevelChecks.java:264-266`) requires every number of a level to be finite and nothing more. A pad's width must only be positive (`:129`), and wall corners have no bound.
- **Pads become walls.** Each pad is a wall with corners at `x ± width/2` (`sim/.../internal/Pads.java:33-34`).
- **Where it fails.** A wall edge longer than about 1.3e154 e has a squared length that overflows, and the contact geometry returns NaN.

**Evidence (run by me):**

- **`FiniteExtremeProbe`:**
  - **The cases:** every numeric field shape of the eleven shipped levels (285 shapes), each set in turn to `1e300`, `-1e300`, `1.7976931348623157e308`, `1e155` and `-1e20`. That makes 1,425 levels.
  - **Each case:** through `Formats.readLevel`, then `Simulations.check(MatchSetup)` per mode with four Fighters, then 240 steps with every ship thrusting and turning.
  - **The result:**
    - 682 were refused by the format and 202 by the check;
    - 533 ran with every ship and loose object finite;
    - **8 passed both checks and ended with a ship at NaN:**
      - `walls[0].points[0].x` or `.y` in Grottan, Gruvan and Brunnen, at `-1e300` or `1.8e308`;
      - `pads[0].width` in Gruvan, at `1e155`, `1e300` and `1.8e308`.

    No case threw, and none took over 3 s.
- **`NanDuelProbe`, through `GameSession`:**
  - **A pad.** I made an own level: Gruvan, with its first pad `1e155` wide. A duel on it ran without error until player 1's thrust was held. Within 300–600 frames, `GameSession.panes` then threw `IllegalArgumentException: radius must not be negative: NaN`. The throw came from `Ring.<init>` (`Ring.java:21`), called by `WaveRings.rings:60` and `GameView.pane:551`.
  - **A wall corner.** A corner at `-1e300` put the ships at NaN within 300 frames. It threw nothing in 1,200 frames, but the match can then neither be played nor won.
  - **Below the threshold.** A pad `1e20` wide ran 1,200 frames without NaN.
- **`EditorPadPlayProbe`, the game's editor, step by step:**
  - Open Gruvan, find "platta-väst" through the object list, and type `1e155` into its width.
  - The status line stays empty, and the problems say "Inga fel.".
  - F5 starts the test play. With thrust held, the same exception comes from `GameSession.panes`.
  - `DesktopLauncher.main` ends the program on any `RuntimeException` (`:61-70`). I read that and did not see it; the unsaved level would be lost.
  - `EditorPadProbe` shows the same in `editor-core`: the edit is accepted, and `LevelCheck.check` and `PhysicsAids.of` find nothing at `1e155`, `1e20` or `1e9`.

**Why it matters:**

- **Same class as D1.** This is D1's class of fault, and D1's scenario: a number typed in the editor crashes the program. A level handed from player to player (FX_R11.15) reaches it as well.
- **The freeze.** 0064 freezes level format 5 with "the bounds of `LevelChecks`". Adding a bound after the freeze would need format 6.
- **Why the new tests miss it:**
  - `NumbersTest` tries only `1e999`.
  - `ExtremeNumbersTest` tries ±1e20, 1e9, 0 and −1 (`ExtremeNumbersTest.java:40`). None of these overflows, and the test runs the checks but never a match.

**Fix:**

- **Bound every number of a level** in the reflective walk that already exists. The largest number in any shipped level or the editor's defaults is 100,000 (Solvinden's width), so a bound such as |v| ≤ 1,000,000 would refuse no shipped file.
- **An alternative:** coordinates within the field ± 200,000, and lengths at most 200,000.
- **The value is the customer's.**
- **Then** revise 0064's "D1 … This is done".

### D4 — Defect: the wrap-seam check grows with the field, the wall edges and the loose objects' sizes; the editor waits seconds after each edit

**What and where:**

- **The new check.** `8e9eb28` added `LevelRules.seams`, `seam` and `open` (`sim/.../internal/LevelRules.java:186-192`, `:217-273`).
  - Along both seams of a wrapping level, it tries a place every `max(radius/2, 1)` e.
  - It does this once for the ships, and again for each distinct loose-object radius.
- **Each place walks everything.** `open` calls `Walls.contains` and `Walls.distanceToNearestEdge`, which walk every wall and every edge (`Walls.java:125-141`). They do not use the wall grid that `Walls` already has (`query`, `:104`).
- **How often it runs in the editor:**
  - The editor's check runs `Simulations.check` once per rule set and mode (`editor-core/.../internal/Checks.java:99-114`). That is up to four times.
  - `EditorModel.problems` runs that check again whenever the level differs from the last one checked (`EditorModel.java:1082-1087`).
  - The window asks for the problems as it refreshes (`EditorScreen.java:349`), on its own thread. Edits land on mouse-up (`EditorPointer.java:155-190`).

**Evidence (run by me, `SeamTimeProbe`, from the editor's new level, duel only, four players):**

| Field, edge | Walls (edges) | Loose objects, distinct radii | `LevelCheck.check` | `Simulations.check(MatchSetup)` |
|---|---|---|---|---|
| 200,000², wrap | 0 | 0 | 138 ms | 76 ms |
| 200,000², wall | 50 (400) | 0 | 110 ms | 20 ms |
| 200,000², wrap | 50 (400) | 0 | 1,184 ms | 852 ms |
| 200,000², wrap | 200 (1,600) | 0 | 4,909 ms | 2,469 ms |
| 200,000², wrap | 50 (400) | 5 (0.5–2 e) | 15,684 ms | 8,564 ms |
| 50,000², wrap | 50 (400) | 0 | 388 ms | 184 ms |

A run with 200 walls and 10 loose radii had not finished after about three minutes, and I stopped it.

**Why it matters:**

- **It is within the format's bounds.** Such a level is legal under format 5, and the editor's window would wait that long after every edit (read, not seen).
- **The editor is what the W5 human check exercises.**
- **The frozen contract holds only in the letter.** 0064 freezes "returns a list of problems and does not throw", and the check does eventually return.
- **No format change is needed** to fix it.

**Fix:** let `open` ask the grid (`Walls.query`) for the edges near a place, as the simulation's contacts do.

**Build rule:** a test that times `Simulations.check` on a wrapping level at the size bound, with a few hundred edges and several loose-object radii, against a limit such as 1 s. Also, `ExtremeNumbersTest`'s base level should be tried with each kind of edge, and at the bound itself.

### D5 — Defect: the Javadoc of `Simulations.check` does not state the contract 0064 freezes

`Simulations.check(LevelDef, TuningSet, int)` (`sim/.../api/Simulations.java:15-25`) and `check(MatchSetup)` (`:29-38`) say what they list. They do not say:

- **that they never throw.** 0064's frozen contract, and `granssnitt.md`'s `Simulations` row ("kastar aldrig"), say they don't, but the Javadoc is silent;
- **what a malformed level gives:** the format's message as its one problem. The tuning's problems come first, and with `MatchSetup` the mode, gate and weapon problems do too (`LevelRules.java:45-107`);
- **the checks added at this gate:**
  - the wrap seams;
  - a race gate's centre must have room;
  - the start check weighs each pilot's load.

`granssnitt.md` says "Källan är alltid Javadoc i koden". A caller who reads only the Javadoc cannot know the contract that is about to be frozen. This is D2's kind of gap, in the one contract 0064 adds.

### N11 — Note: the W6 branch predates the gate's fixes

0064 allows the W6 branch (`0062`) to be merged after the gate. It cites `0062`, which is not on `main`. That branch, `worktree-agent-ac89adb46e35f22e7` at `8a65806`, forked at `71e3363`, and I read its files with `git show`:

- its `LevelChecks` has no field bound and no walk of the numbers (it has only a `MAX_SIZE_CHANGE` for pickups);
- its `JsonCodec` has no `finite`;
- its `TuningV4ToV5` has no `race.lostTime`.

The merge must keep D1's guards in level format 6, and keep tuning format 5 at 84 names. Otherwise W6 silently undoes the gate. Two things help:

- 0064's consequences should say so;
- `NumbersTest` and `ExtremeNumbersTest` find fields generically, so if they are kept they will cover W6's new objects.

### N12 — Note: the 200,000 e bound is frozen while 0052 calls it the customer's question

The 0052 addendum calls the size "the builder's choice, and a question for the customer". 0064 freezes it as one of `LevelChecks`' bounds. So the signature of the gate answers that question. The gate report should list it as a decision the signature makes, together with D3's bound.

### N13 — Note: `quick` took 1 min 36 s

`CLAUDE.md` asks for under 90 s. The run was under heavy load (load average 9.8–11.3), so I cannot tell growth from load. Round 1 took 1 min 12 s under load. The cumulative test time is largest in `lab` (39 s), `sim` (36 s) and `client-core` (24 s). The slowest single test is `ExtremeNumbersTest` (4.3 s). Measure on a quiet machine before W6 adds to it.

### N14 — Note: an old-version sample re-recorded in a `fix` commit

`0990515` changed the end sum of `session/src/test/resources/replay/v1/flight.replay`, together with two reference sums in tests. The commit message and 0056 say why, and 0050 ties recordings to the program version. The sample was made in W4 (`9a915c5`) and has been re-recorded the same way in three earlier W5 commits (`568f9f9`, `3516fbe`, `9f98c6e`).

`CLAUDE.md` asks for a separate `golden` commit for "en referensbild eller annan referensfil". The practice treats state sums as outside that rule. That is reasonable, but it is not written down. Either `CLAUDE.md` or 0050 should say which files count as reference files. The hook could then check it.

### N15 — Note: `ExtremeNumbersTest` seeds from the clock

`ExtremeNumbersTest` seeds from `System.nanoTime()` unless `fysix2.seed` is given, and prints the seed on failure. Every case runs whatever the seed, so the seed only orders them, and that matters only when the time limit is hit. It does not use `testkit`'s `Props`, the helper `CLAUDE.md` names for seeded cases. This is harmless; I mention it for consistency.

## The first round's notes

| Note | Now |
|---|---|
| N1 (weapon format widened) | Closed by 0064. |
| N2 (hook for format code outside `api`) | Deferred by 0064 to a later wave. Holds by discipline, as I checked above. |
| N3 (the window reviews' leftovers) | Not re-checked, apart from the line numbers used here. |
| N4 (messages parsed; the reflection rule) | Deferred by 0064. `LevelChecks` now also uses reflection (`:264-285`), a fourth place beside `RecordFields`, `Schema` and `Levels`. |
| N5 (`GameFlow` size) | Not re-checked. |
| N6 (`HomeFiles` corners) | Closed by documentation. 0064 lists the `setAside` limit as open. |
| N7 (`editor-core` and the determinism rules) | `moduler.md` is fixed. The rule lists are unchanged. |
| N8 (hand-written module lists) | Deferred by 0064. This matters for the W6 merge and W10's modules. |
| N9 (plan table; ADRs changed afterwards) | The README is fixed. `docs/genomforandeplan.md:95` still has `client-gdx → client-core, editor-core`. |
| N10 (the recording's setup line) | `granssnitt.md:35` is unchanged. |

## Proposed build rules

| Finding | Rule |
|---|---|
| D3 | `NumbersTest`: every number shape of every shipped level set just above the new bound is refused, naming the field, as for `1e999`. `ExtremeNumbersTest`: add `1e155` and the bound itself to the values. |
| D3 | A seeded test that plays 10 s of a duel on levels with each number set to the bound, and asserts that every ship's state stays finite and that `GameSession.panes` answers. |
| D4 | `Simulations.check` on a wrapping level at the size bound, with a few hundred edges and five loose-object radii, within 1 s. `ExtremeNumbersTest`'s base level swept over `wall`, `soft` and `wrap`. |
| D5 | None needed. It is a Javadoc fix. |
| N11 | After the W6 merge: `NumbersTest` and `ExtremeNumbersTest` must still find more than their current counts of fields, so that format 6's new objects are covered. |
| N14 | The hook names the reference files (images, `golden/`, replay samples) and requires either a `golden` commit or an ADR citing 0050 when one changes. |

## Verdict for the gate

My first round's evidence for D1 is gone. Every probe now ends in a named refusal or a listed problem, and the game opens past a broken own level. D2's documents and Javadoc say what the code does, no rule was weakened, FX_R18.25 holds for every new commit, and ADR 0064 freezes what I proposed, with tuning format 5 at 84 names. D1's class of fault is still open, though. A finite number whose square overflows (D3) passes the format and the check, and through the editor's pad width it crashes the test play, as the typed width did in round 1. Level format 5 should not be frozen with that hole, because closing it later would need format 6. So for my part the gate can pass when:

- D3 is fixed, with a bound on every number of a level, and 0064's "D1 is done" is revised;
- `Simulations.check`'s Javadoc states the contract that 0064 freezes (D5);
- the seam check no longer makes the editor wait seconds per edit at the format's bounds (D4).

D4 needs no format change, so if the customer prefers, it may be recorded in the gate report as open and fixed early in W6. D3 and D5 should be fixed before the signature. N11 should be written into 0064 before the W6 branch is merged.
