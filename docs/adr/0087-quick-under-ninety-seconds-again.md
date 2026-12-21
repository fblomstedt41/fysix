# 0087 `quick` under ninety seconds again

**Status:** in force. 2026-12-09. Wave W8. Changes how the fast tests run (`build-logic`, the root build, `client-core`'s build), not what they check. Changes no `api` package and no file format. Touches production code in two places, neither seen from outside its module: `sim.internal.Bodies` makes a body's escape-speed table when it is first needed, and the lab runs its scenes side by side. Written in English at the customer's request.

## Context

`CLAUDE.md` asks that `quick`, which the commit hook runs, stay under 90 s. It had not for a while: W7's gate measured 2 min 0 s with every task forced, `0085` 2 min 13 s with every test run again, `0086` 3 min 21 s and 3 min 14 s while another build ran beside it.

Measured on this machine (Apple M1, 8 cores of which 4 are efficiency cores, 16 GB) with no other build running; the load average (1, 5, 15 minutes) is given as it was when each run started. macOS's own services and a browser took 1.5 to 2.5 cores throughout, which is why the numbers vary by a few seconds from run to run.

| Command | Before (`32173c5`) | After |
|---|---|---|
| `./gradlew cleanTest quick --no-build-cache`: every test again, nothing compiled (after: `cleanTest cleanTimedTest`, so the new task runs too) | **201 s** (load 5.67, 13.09, 14.23) | **66 s** (load 11.07, 36.21, 50.95) and **69 s** (11.26, 30.47, 46.86) |
| `./gradlew quick --rerun-tasks`: every task forced, compiling and formatting included | **294 s** (load 6.23, 15.21, 15.62) | **89 s** (load 9.38, 25.96, 42.63) and **92 s** (6.57, 20.79, 37.55) |

The higher load averages after are what the previous run left behind (a run now keeps eight cores busy, and the averages fall slowly); each run started after a minute or more with no build running.

### Where the time went

Gradle ran the modules' test tasks side by side already (`org.gradle.parallel=true`), but each module's tests ran in one JVM one at a time. `client-core`'s 529 tests took 193.5 s in a row, and that was the run: every other module was done long before. Test time per module, before (from the test reports of the first run):

| Module | Tests | Classes | Test time |
|---|---|---|---|
| `client-core` | 529 | 80 | 193.5 s |
| `ai` | 71 | 15 | 62.5 s |
| `editor-core` | 116 | 19 | 56.6 s |
| `format` | 113 | 16 | 53.6 s |
| `lab` | 17 | 1 | 51.3 s |
| `sim` | 514 | 58 | 48.8 s |
| `archtest` | 27 | 1 | 22.9 s |
| `session` | 34 | 4 | 9.0 s |
| `desktop`, `kravtool`, `client-gdx`, `testkit` | 40 | 11 | 4.2 s |
| **all** | **1 461** | **205** | **502.4 s** |

The twenty slowest test classes, before (same run; times are as measured beside the other modules' tests):

| Class | Module | Tests | Time |
|---|---|---|---|
| `LabTest` | `lab` | 17 | 51.3 s |
| `BargningTest` | `client-core` | 9 | 32.9 s |
| `ComputerShipsTest` | `ai` | 16 | 28.9 s |
| `ExtremeNumbersTest` | `editor-core` | 1 | 28.0 s |
| `NullsTest` | `format` | 1 | 27.7 s |
| `ArchitectureTest` | `archtest` | 27 | 22.9 s |
| `BelagringenTest` | `client-core` | 2 | 15.9 s |
| `NumbersTest` | `format` | 4 | 14.8 s |
| `GameSessionTest` | `client-core` | 50 | 14.8 s |
| `ShippedMissionChaosTest` | `client-core` | 4 | 12.4 s |
| `BotLevelsTest` | `ai` | 5 | 8.7 s |
| `TextWalkTest` | `client-core` | 1 | 8.5 s |
| `AerobaticsGameTest` | `client-core` | 2 | 8.2 s |
| `BotFlightTest` | `ai` | 4 | 7.3 s |
| `CheckOfModesAndGoalsTest` | `editor-core` | 3 | 6.9 s |
| `DamageTest` | `sim` | 18 | 6.5 s |
| `ShippedMissionsTest` | `client-core` | 7 | 6.4 s |
| `DuelLevelsTest` | `ai` | 4 | 6.0 s |
| `KroktaSkottTest` | `client-core` | 11 | 6.0 s |
| `CollisionTest` | `sim` | 8 | 5.7 s |

The same classes lead in the forced run (`BargningTest` then took 6.6 s and `ComputerShipsTest` 31.2 s: the order and the neighbours of a test move its time a lot). The flight recorder, run on every test JVM once each module's classes ran side by side (the first step below), put the CPU time of all the fast tests at about 450 CPU-seconds (the recorder's own cost included), half of it `client-core`'s. In `client-core`, a third of the samples were in opening the game (`GameSession.open` reads and checks every level under every ship class, rule set and mode, and `GameSessionTest.Game` opens it for each test), and 18 % in making bodies' escape-speed tables (`Bodies.fallenTable`: the pull summed in quarter units over the body's range, 40 000 steps for a range of 10 000 e), made for every level check and every world, though a level check never reads them. In `ai`, 13 % went to reading the same shipped files again each time a test made a pilot or a match. The lab ran its sixteen scenes one after another.

## Decisions

### A module's fast tests run side by side

The `test` task of every module turns on JUnit's parallel execution, for classes and for the tests within a class, with as many threads as the machine has cores (JUnit's default). JUnit's pool takes work from whichever thread is free, so a long class does not hold back the ones queued behind it. Gradle's `maxParallelForks` was not chosen: Gradle hands the classes to its forks in turn as it finds them, not to the one that is free, so one fork can get the long classes, and every fork would read the shared data (`MissionRun.shipped()`) again.

This is safe because the tests share nothing that changes:

- JUnit makes a new instance of a test class for each test; no test class keeps one instance (`PER_CLASS`), orders its tests, or nests.
- The production code has no static field that changes: `archtest` forbids it in `sim`, `format`, `ai` and `session`, and none was found in `client-core`, `editor-core` or the lab. Its static collections are tables filled once.
- The tests' own static fields are constants, data read once for the run (`MissionRun.shipped()`, `BotWorlds`, below), or, in `ArchitectureTest` and `LabTest`, set in `@BeforeAll` and only read after. `ExtremeNumbersTest`'s counter of played matches is atomic and its own.
- Every file a fast test writes is in its own `@TempDir`; the files the slow tests write (`build/bots`, the chaos report) are not in this task.
- `fysix.assets` is a system property set by the build and only read. The one test that sets a system property, `HomeDirectoryTest` (`user.home`), is marked `@Isolated` and runs with nothing beside it.
- `ArchitectureTest` is marked `@Execution(SAME_THREAD)`: its tests share the classes ArchUnit imported once, and those are not known to be safe from two threads. It still runs beside the other modules.

`slowTest`, `renderTest`, `perfTest` and `soakTest` are not changed: they still run one test at a time.

### A test whose limit is a time runs last, alone

Three fast tests assert a time a player would notice: the main menu within 5 s and every level within 2 s (`StartTimeTest`, FX_R19.04), the editor's test play within 2 s (`EditorWindowTest`, FX_R11.01), and the seams of the largest wrapping level checked within 2 s (`LevelRulesTest`, FX_R04.19, FX_R07.05). With the tests side by side and the flight recorder on, two failed: the main menu after 11.1 s, the seams after 2.02 s. They are tagged `timed` and run by `quick` in a new task, `timedTest`, in every module, which the root build orders after every module's `test`. There they run one at a time on a machine the other tests have left, in a JVM of their own that has not warmed up: the main menu was reached in 0.39 s and the test play started in 0.025 s (read by setting the limits to nothing for one run), and the seams' test took 0.4 s in all. They stay in `quick` and their limits are unchanged; the requirement is about the game on a player's machine, which is nearer to a quiet machine than to one running eight test JVMs.

The other limits in the fast tests guard against a check that never ends, with wide margins, and stay where they were: `ExtremeNumbersTest`'s 3 s per case (hundreds of cases take about 30 s together), `LevelRulesTest`'s 5 s for the zigzag wall (0.1 s) and `GameViewTest`'s 20 s (7 ms).

### The test JVMs use the serial collector, with up to 1 GB

Eight test JVMs share eight cores. G1 runs collector threads of its own beside the tests; the serial collector uses one. Three runs of each, alternated: G1 70, 66 and 68 s, serial 64, 60 and 66 s (the parallel collector 66 and 74 s). `client-core`'s tests side by side used at most 250 MB of heap; 1 GB leaves room, and the serial collector takes from it only what it needs.

### Data read once, and the lab's scenes side by side

- `BotWorlds` (`ai`'s tests) reads each shipped file once for the run and keeps what it read, which is immutable. `ComputerShipsTest` makes a computer's pilot afresh at each step it compares, a few thousand times, and each made the nine files be read again.
- `Lab.runAll` runs the scenes side by side on the common pool, and the step-time scene, which reads the clock, alone after them. The results come back in report order and are the same; `./gradlew labb` gets the same report sooner, its step time still measured alone. In `quick` the step time was already measured beside other tests; it is information, not a requirement.

### A body's escape-speed table is made when first needed (`sim`)

`Bodies` made every body's table when it was made. The table is only read for a ship's speed limit near bodies, a slingshot's entry speed and the view's escape speed; a level's check makes the bodies up to three times and reads none of them. The table is now made the first time a body's escape speed is asked for, from the body alone, so it is the same table whenever it is made. Nothing in `sim` runs on two threads. The reference sums do not move: `DeterminismTest` and `MatchDeterminismTest`, which compare them, run in `quick` and pass, and so does `LabTest`, every requirement of the lab held. Opening the game, which checks every level, does less work too; how much was not measured.

## No test moved

No test was moved to `slowTest` and none was changed in what it checks. `quick` runs the same 1 461 tests as before: 1 458 in `test` and 3 in `timedTest`, none skipped. Nothing was added to `slowTest`.

## After

Each module's tests, from the first test's start, in the second run of `cleanTest cleanTimedTest quick --no-build-cache` (69 s):

| Module | From | To |
|---|---|---|
| `archtest` | 0.3 s | 17.7 s |
| `ai` | 0.3 s | 23.2 s |
| `format` | 0.4 s | 26.0 s |
| `lab` | 3.0 s | 29.7 s |
| `editor-core` | 0.1 s | 31.4 s |
| `sim` | 9.4 s | 38.0 s |
| `client-core` | 1.1 s | 61.5 s |

Then `timedTest`: `client-core`'s two tests in 2.2 s, `sim`'s one in 0.4 s. The rest of the 69 s is Gradle's start, the formatting check, `kravCheck` and the test JVMs' start. `client-core` is still the last; its slowest tests are the mission scenarios (the scripted pilots' aim, `Flight.bestShot`, is a quarter of its time) and the chaos run's four seeds.

With every task forced, `client-core`'s tests start some 42 s after the first module's, once everything it needs is compiled, and take 34 to 37 s: 89 and 92 s, at the limit.

## Consequences

- **A fast test must not depend on another's leftovers or order.** A test that changes something the whole JVM shares is marked `@Isolated`; a class whose tests share something not known to be safe from two threads is marked `@Execution(SAME_THREAD)`; a test whose assertion is a time a player would notice is tagged `timed`. A failure that does not come back on a second run is a finding to report, not one to run again until it passes.
- **The order the tests run in is not fixed,** and a test's time in the report is measured beside up to seven others of its module and the other modules' tests; it says less about the test alone than before.
- **The commit hook keeps eight cores busy for about a minute**, where before it ended with one core busy for two minutes.
- **Not done, and what more would take:** opening the game still checks every level under every class, rule set and mode, each time a test opens it (a quarter of `client-core`'s samples after this change, its level checks a sixth), and `format`'s `LevelChecks.structure` builds the message for every number it checks before it knows whether the number is wrong (about a tenth). Both are production code and were left alone. With every task forced, `quick` is at its limit (89 and 92 s): compiling with Error Prone along the chain of modules comes before `client-core`'s tests can start, and this change does not touch it. A larger heap for the Gradle daemon, which compiles in its own 1 GB, was not tried.
- **Not reviewed:** `arkitekturvakt` (the build changed) and `flyglabb-domare` (`sim` changed) were not run, at the request of the one who asked for this change.

## Addendum, 2026-12-10: the gate's architecture review, round 3

The review's D1: a whole `./gradlew :ai:slowTest` hung at the W8 gate (`0093`, "Checks run") and stood for almost ten hours with no verdict, and `slowTest` had neither a time limit nor this note's heap and collector. Changed in `build-logic/src/main/kotlin/fysix.java-base.gradle.kts`, for every module:

- **`slowTest` stops after 60 minutes** (Gradle's task `timeout`), and fails with the task's name. The longest slow class takes about 13 minutes alone (`TeamBalanceTest`, `0096`) and the whole of `ai`'s `slowTest` about 25 (`0085`, `0093`), so an hour leaves room for a busy machine and stops a hang.
- **`slowTest` gets the fast tests' JVM:** at most 1 GB of heap and the serial collector, as `test` has had since this note. It had Gradle's default heap, a quarter of the machine's memory. The slow tests still run one test at a time; `ClassBalanceTest` and `BotLadderTest` run parallel streams inside that one JVM.
- **`timedTest` stops after 10 minutes.** Its three tests take a few seconds together.

**How it was shown:** an init script outside the repository printed each `Test` task's configured `timeout`, `maxHeapSize` and `jvmArgs`: every module's `slowTest` gives `PT1H`, `1g` and `[-XX:+UseSerialGC]`, its `timedTest` `PT10M`, and `test` is unchanged. `quick` passes with the change.

**Not shown:** the slow tests were not run with the new heap and collector, nor was `check`. Whether 1 GB is enough for `ClassBalanceTest`'s and `BotLadderTest`'s parallel streams, and how much slower the serial collector makes them, is not measured; an out-of-memory error would now fail the task by name, where before it had a larger heap. Why the whole task hung was not traced. The gate still needs one whole `./gradlew check` at the tip.
