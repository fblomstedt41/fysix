# W9 architecture review (gate, round 2)

Reviewer: `arkitekturvakt`. Worktree `fysix2-w9`, branch `w9` at `853f5bf4`. Compared with round 1 (`docs/waves/W9/arkitektur.md`, on `f37d628d`): `git diff f37d628..w9`, 14 commits, 46 files, +3,061 / −92. I changed no source, test, data, requirement or reference file. This report is the only file I wrote. It is not committed.

"Checked" means I read the code or ran the command myself. "Assumed" means I did not.

## What I ran and read

- **The diff since round 1.** Every changed main and build file in full: `ai/build.gradle.kts`, `client-core/build.gradle.kts`, `Bots`, `DuelBot`, `RivalBot`, `TeamTasks`, `GameMatch`, `TeamMarks`, `BotsDef`, `FreeBodies`, `LooseCollisions`, `Mission`, `Waves` and `World`. Also the tests `SoakLimitsTest`, `TurningObjectsTest` (new part) and `DeterminismTest`.
- **The notes.** `0108`, `0109` (decision, limits and the builder's own architecture review, line 168), the `0104` addendum "a heap at rest stops turning", and the `0100` addendum on the teams' marks. The `granssnitt.md` and `moduler.md` diffs.
- **FX_R18.25 per commit.** For each non-merge commit in `f37d628..w9` I listed the files (`git show --name-only`). Two commits change an `api` package:
  - `fdfcf5f7` changes `ai.api.Bots` and `format.api.BotsDef`, with `docs/adr/0109` and `granssnitt.md` in the same commit.
  - `4bad8799` touches the same two files, with `0109`, `granssnitt.md` and `moduler.md` in the same commit.

  No commit changes a file format, `FormatVersion`, a migration or `sim.api`. `0d54d50e` (`TeamMarks`) changes no interface; it adds the `0100` addendum anyway.
- **Build and rules.** `build-logic/`, `archtest/`, `settings.gradle.kts`, the root `build.gradle.kts` (`allowedModuleDependencies`) and `tools/hooks/` are unchanged since `f37d628`. The only build changes are:
  - `soakTest`'s 90-minute `timeout` (`ai/build.gradle.kts:24–27`);
  - one extra test input in `client-core/build.gradle.kts:17–21`.
- **Untouched modules.** `client-gdx` and `desktop` main code is unchanged (`git diff --stat`); `client-gdx` changed only six reference images. `editor-core`, `lab`, `kravtool` and `testkit` are unchanged.
- **`./gradlew quick --console=plain`:** BUILD SUCCESSFUL in 4 s, 98 tasks, 2 executed, 96 up to date; `kravCheck`: 414 requirements, 270 done, 361 cited by tests. Everything came from earlier runs on the same commit, so **this shows nothing about how long a cold `quick` takes** (see R2-N3).
- **The new tests, run myself:** `./gradlew :client-core:test --tests '*SoakLimitsTest' :sim:test --tests '*TurningObjectsTest' --tests '*DeterminismTest'`. All passed: `SoakLimitsTest` 1/1, `TurningObjectsTest` 9/9 (the heap test 13.4 s), and `DeterminismTest` 3/3 against the new reference `0xd6ecf9de551e44a8`.
  - This filtered run replaced the two modules' test results. A plain `quick` afterwards took `sim:test` and `client-core:test` back FROM-CACHE (4 s), so the worktree is as it was.
  - The machine's load average was 21–30 while I ran (the soak).
- **Merges:** `git merge-tree --write-tree` of each new merge's parents, compared with the merge's tree (N5 below).
- **Not run:** `tools/hooks/test-hooks.sh` (it clones; 7.6 GB free, 99 % full); `--rerun-tasks`; the soak.

## State per module (changes since round 1 only)

| Module | What changed | Kind |
|---|---|---|
| `format` | `BotsDef.Behaviour.defendEvery`'s Javadoc widened: Håll zonen and Samlarkamp, `ceil(n / defendEvery)` keep to the task, ranked by personality. No field, value or version changed. | `api` doc, note `0109`, `granssnitt.md` row |
| `sim` | New per-object state `FreeBodies.driftX/driftY`. New end-of-step rule `LooseCollisions.settle` with `frame`, and a `touching` flag per object. `World.moveFreeBody` reports wall and body contacts to it. `Mission`'s teleport zeroes the drift. The `Waves.shade` comment was corrected. | Internal only; `sim.api` unchanged. Hash covers the drift. Note `0104` addendum |
| `ai` | New `Bots.rival(…, who, crew)` overload. `RivalBot` and `DuelBot` keep a crew list. `TeamTasks` has a new rank (`boldRank`, `bolder`), the count `ceil(n / defendEvery)`, and the Samlarkamp chase (`carrierOfAnother`). `soakTest` has a timeout. | `api` addition, note `0109`, `granssnitt.md` and `moduler.md` rows |
| `session` | Only the test resource `replay/v1/flight.replay` (`end` line). | Reference file (N7) |
| `client-core` | `GameMatch` builds the crew once and passes it to every rival. `TeamMarks` draws a circle for red and a square for blue. New tests `SoakLimitsTest`, `TeamTasksInTheGameTest`, `DecorTest`, `GameViewTest` additions. The build reads one file from `ai`'s test sources. | Internal logic; build input |
| `client-gdx`, `desktop` | None in code; six reference images. | — |

**Module dependencies.** No project dependency changed, so `allowedModuleDependencies` still matches `moduler.md`. The one new edge is not a project dependency: `client-core`'s test task reads a file under `ai/src/test` (R2-N1). The `ai` row in `moduler.md` now describes `0109`'s rank, count and chase; the builder's own review found it missing, and `4bad8799` added it. I read the row and it matches `TeamTasks.contests`/`boldRank`.

## New findings

No **Obstacle** and no **Defect**. Three notes.

### R2-N1. A `client-core` test reads `ai`'s test source; the limits belong in a data file (Note)

- **What:** `SoakLimitsTest` checks the soak's copy of the setup's limits against the setup itself. It does this by reading source text from another module:
  - it builds a path to `ai/src/test/java/.../SoakTest.java` from the sibling of `fysix.assets` (`client-core/src/test/java/net/force2dev/fysix2/clientcore/internal/SoakLimitsTest.java:27–30`);
  - it reads the lines `TEAM_LIMITS.put(MatchSetup.X, n);` with a regular expression (line 36);
  - it compares them with `DuelSetup.scoreLimit()`.

  `client-core/build.gradle.kts:17–21` makes that file an input of `client-core:test`. The source of truth is `DuelSetup.GOALS` and `DEFAULT_GOAL` (`client-core/.../internal/DuelSetup.java:89–108`), numbers in code. The copy is `SoakTest.TEAM_LIMITS` (`ai/src/test/java/net/force2dev/fysix2/ai/SoakTest.java:316–328`), a static final `LinkedHashMap` filled in a static block.
- **What holds today (checked):**
  - The test passes.
  - It fails loudly if the copy changes form: a map with no matched line differs from the setup's five entries, and `0109` line 139 shows it failing on a planted `hold=3`.
  - The input declaration means a change to the copy reruns it.
  - Nothing in main code crosses a module boundary.
- **Why it matters:**
  - The edge `client-core` → `ai/src/test` is visible neither in `allowedModuleDependencies` nor in `moduler.md`. Only `0109` and a build comment record it.
  - A refactor of a test class in `ai` (renaming the map, an enum, `Map.of`, a formatter change) breaks a test in another module.
  - The path depends on the repository layout.
  - The limits are values of play that the menu offers. CLAUDE.md wants such values in data files, not code. `0094` put them in code in W8.
- **Answer to the question asked: it should be a data file.** Move `GOALS` and `DEFAULT_GOAL` to a file under `assets/data/`, for example a small setup-limits file or a field in an existing one.
  - Every `Test` task already has the whole `assets/` directory as an input (`build-logic/src/main/kotlin/fysix.java-base.gradle.kts:93`).
  - `ai`'s tests already read `../assets` (`GameBots.java:45`, `TeamMatches.java:48`).
  - The soak and the setup would then read the same numbers. The copy, `SoakLimitsTest`, the regular expression and the extra input would all go away.

  The cost is a new data file with its reader and a note. It is reasonable to do this in W9b or before the W10 freeze, not as a condition of this gate. Until then the current arrangement is checked and acceptable.
- **Rule instead of a reminder:** in the root build, fail when a task's declared inputs contain a path under another subproject's `src/`, unless the pair is listed in an allow-list next to `allowedModuleDependencies` with its note number. The edge would then be written where module edges are written. `0109` line 168 says `SetupFitTest` and `ScreenWalkFitTest` read `tools/playtest` the same way. `tools` is not a module, so those would not trip this rule; I did not check them further.

### R2-N2. Two more constructors that only tests call (Note, FX_R18.11; extends round 1's N3)

- **What:** since `GameMatch` calls the 8-parameter `Bots.rival(…, crew)` (`GameMatch.java:216–224`), two constructors have only test callers:
  - **The 7-parameter `Bots.rival`** (`ai/src/main/java/net/force2dev/fysix2/ai/api/Bots.java:99`). Callers: `GameBots.java:85`, `PersonalityTest.java:64` and `:383`, and `client-core`'s `ShippedMatches.java:124`.
  - **The 3-parameter `RivalBot(who, keepAway, bot)`** (`ai/.../internal/RivalBot.java:39`). Its only caller is `PersonalityTest.java:419`; `Bots` now uses the 4-parameter one.

  `0109` says the old `Bots.rival` has only test callers, but its Javadoc does not. The other two cases in round 1's N3 had Javadoc that said so and why.
- **Why it matters:** the same as N3. `Bots` is not frozen (`0098`), but W10 will freeze it. An overload kept for tests becomes part of the contract.
- **Rule:** the one proposed in N3. List public `api` members that no class under `src/main` references, with an allow-list that gives the reason for each. Both of these would appear in it.

### R2-N3. The heap test adds 13–37 s to `quick`, and nothing measures `quick`'s 90 s (Note)

- **What:** `TurningObjectsTest.aHeapManyStonesDeepComesToRestInTurningAsInPlace` runs twelve heaps for 2.5 simulated minutes each (`sim/src/test/java/net/force2dev/fysix2/sim/TurningObjectsTest.java`, last test). `0104`'s addendum puts it in `quick` on purpose.
  - In my filtered run it took 13.4 s.
  - In the cached full run of `sim:test` on `853f5bf4` it took 37.1 s, the longest test in `sim`.
  - In the same cached results, `client-core`'s new `TeamTasksInTheGameTest` hold test took 20.5 s.
  - The cached reports give module test durations of 2 min 1.6 s for `client-core`, 53.1 s for `sim` and 47.3 s for `format`. They were recorded at a load average of 21–30, so I cannot tell from them whether a cold `quick` on an idle machine stays under 90 s. **Not checked.**
- **Why it matters:** CLAUDE.md asks that `quick` stay under 90 s and that a slow test go to `slow`. The build does not enforce it: no task compares `quick`'s time, or any single fast test's time, with a limit. Each wave adds a long property test, and no single commit is the one that crosses the limit.
- **Rule:** a test listener in `build-logic` on the `test` task that lists every fast test over a limit (for example 10 s). It would fail when one is over a generous limit (for example 30 s) and not in an allow-list with its note. Load makes time noisy, which is why the hard limit should be generous; the listing alone already shows the drift. Before the gate, the lead could time one cold `quick` on an idle machine (`--rerun-tasks` on `quick` only, after the soak).

## Determinism of the new `sim` state (checked; no finding)

- **Fixed-index arrays, kept in step.** `driftX`/`driftY` are fixed-size arrays indexed like every other per-object array. They are set to 0 in `FreeBodies.add` (lines 138–139). The swap-remove copies them (lines 360–361). `Mission`'s teleport zeroes them (`Mission.java:1390–1391`). I searched `sim` for every write to `free.x/y` and `spin`, and none other needs the drift reset:
  - `Respawns`' push aside (`Respawns.java:227`) runs in `respawns.step` before `looseCollisions.rememberStart()` (`World.java:449`, `515`).
  - `wrap()` runs after `resolve` (`World.java:521`, `531`).
  - Mother-ship parts are anchored, which `settle` skips.

  So no teleport is counted as drift. I found no snapshot or copy of the world state that would also have to carry it.
- **Strict math, fixed order.** `settle` (`LooseCollisions.java:390`) uses `StrictMath.sqrt` and plain arithmetic, in index order. `frame` (line 419) scans bodies in index order and keeps the first on a tie (strict `<`). The `touching` flags are reset in `rememberStart` (line 87) for every present object. Between there and `settle` (line 140) no object is added or removed: removals happen after `settle`, in `combat.hurtObject`. The flags are set from `World.moveFreeBody` and from `collide` (lines 280–282, where `b` is always an object).
- **One formula.** The drift is computed the same way whichever contact set the flag. The rest rule only zeroes spin and restores the angle. There is no branch where the same quantity is computed by two formulas.
- **Hash.** The drift is mixed into `FreeBodies.hash` when it is non-zero (lines 447–452). That is right: it is state that changes later steps, so leaving it out could let two states with one sum part ways. The reference sums changed with reasons given in `DeterminismTest`'s comment and in `0104`. I ran `DeterminismTest` and it passed.
- **`sim.api` unchanged.** The drift is not exposed in `WorldView`.
- **`ai` determinism.** `bolder` compares `caution` and `aggression` with `!=`/`<` and breaks ties by slot, so the rank is a total order that depends on nothing but the data. `crew` is copied into an unmodifiable list. `ai` is among `ArchitectureTest`'s deterministic modules (`simulationFormatBotsAndSessionAreDeterministic`); `archtest` was up to date and passing in `quick`.

## Other checks (nothing found)

- **Ways into the simulation (FX_R05.15, FX_R12.01, FX_R18.19).** The crew reaches the simulation only as each bot's `PlayerInput` through `BotInput`. `GameMatch`'s crew list is built from `DuelSetup.botLevelOf`/`botNameOf`, which return null for a person's seat (`DuelSetup.java:281`, `329`). So a person is never given a personality, and the list is aligned with `players` by slot. `TeamMarks` only adds draw items.
- **Game logic in `client-gdx`/`desktop`.** None; their code did not change.
- **Public interfaces documented.**
  - The new `Bots.rival` overload documents every parameter. It says that `crew` is copied, that it must not be null, that `who` belongs at the bot's own slot, and that a slot beyond the list's end counts as a person's.
  - `BotsDef.defendEvery`'s Javadoc gives the rank and the tie-break, and the `granssnitt.md` rows say the same.
  - `DRIFT_TIME` is in code, not data. `0104`'s addendum explains why: a constant of the contact rules like `RESTING_FACTOR`, not a value of play. I accept that reading.
- **Unused code.** `DuelBot.crew(…)` is used by `RivalBot`, `Flier.crew()` by `TeamTasks`, and `carrierOfAnother` by `collectTask`. `TeamMarks.teamMark` and `TEAM_GAP` are used. Constructors with only test callers are in R2-N2.

## Round 1's notes now

| Note | Now | Evidence |
|---|---|---|
| N1, static final mutable maps in `format` | **Stands.** `format`'s internals are unchanged. The same pattern now appears in `SoakTest.TEAM_LIMITS`, which is test code and outside the rules' reach. | `git diff --stat f37d628..w9 -- format/src/main/.../internal` is empty |
| N2, two comments disagree with the code | **Half done.** `Waves.shade`'s comment now matches the class comment and the code (`acf10049`, `Waves.java:263–266` against `14–18`). `Formats.java:74–75` still says level 8 to 9 is "the music … and its star dust" and leaves out the decor. | Read |
| N3, `api` constructors that only tests call | **Stands, and grows** by R2-N2. | Read; grep of callers |
| N4, `StressMatch` ships in the game | **Stands, open.** The question is in `spelprov.md:418` (12.12). I found no answer recorded. | grep |
| N5, clean merges bypass `pre-commit` | **Stands; two more cases.** For both new merges, `134a7b2d` and `853f5bf4`, the tree equals `git merge-tree --write-tree` of the parents (`bc70ff24…`, `222b6892…`). They could have been committed without the hook running. Whether it ran I cannot tell. `tools/hooks/` still has no `pre-merge-commit`. | Ran `git merge-tree` |
| N6, packaging logic in `desktop/build.gradle.kts` | **Stands.** `desktop` is unchanged. | `git diff --stat` |
| N7, the reference replay's hash changes in `feat`/`fix` commits | **Recurs.** `flight.replay`'s `end` line changed in `809543a3` (`fix(sim)`), as did `DeterminismTest`'s reference. `0104`'s addendum gives the reason and says that, with the drift left out of the sum, all four sums were the old ones. Still no decision whether this file is a reference file in CLAUDE.md's sense. | Read the diff and the addendum |

## Verdict

No Obstacle and no Defect in the changes since round 1. From the architecture's side the W9 gate can be passed. The notes are R2-N1 (the soak's limits should become a data file), R2-N2 and R2-N3, plus N1–N7 from round 1, of which N2 is half done.
