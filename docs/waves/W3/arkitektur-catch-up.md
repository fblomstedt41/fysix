# Architecture review of the audit catch-up

Reviewer: `arkitekturvakt`. Date: 2026-12-01. Reviewed commit: `5257b6d`. Range: `c8a08f5..5257b6d`, nine commits: `a71defe`, `85cd6aa`, `b1aba2f`, `b43730f`, `c5c73c1`, `7e2ec9d`, `4540cc8`, `38af1e5`, `fc0cd57`, `5257b6d`.

**Verdict: 0 blockers, 4 flaws, 4 notes.**

The catch-up does not touch an `api` package, a file format or a build file. Nothing in it changes the simulation's state, and nothing moves game rules into `client-gdx` or `desktop`. `b43730f` and `38af1e5` remove duplicated code, which is an improvement.

The flaws are in the new architecture test and in the shared camera:

- **F1.** The new catch-block rule's verdict depends on what Gradle built before.
- **F2.** "A planted fault for every ban" is still not true. One of the planted faults has passed by a name overlap all along.
- **F3.** While someone fires, the shared camera slows down for one frame only.
- **F4.** `moduler.md` was not updated for the new rule.

## What I checked

**Run, all in my own clone at `5257b6d`:**

- **Baseline.** `./gradlew :archtest:test`: 22 tests, green (executed, not from cache).
- **The catch-block rule in an incremental build (F1).**
  - I planted a swallowing catch in `lab/.../Lab.java:35` (`assert e != null; return null;` in place of the `throw`). `:archtest:test` was **UP-TO-DATE**, so the build passed.
  - With `:archtest:test --rerun` the same plant fails: "catch blocks that neither throw nor log ==> expected: <[]> but was: <[Lab.java:35]>".
- **Meta-plants on `ArchitectureRules` (F2).** Each was reverted with `git checkout -- .`.
  - **26 bans removed at once:** 22 tests, all green.
  - **The `Random` ban removed** and the planted name changed from `usesRandom` to `usesRandom()`: fails ("did not report the planted violation 'usesRandom()'").
  - **`HashSet`, `javax.swing`, `javax.sound` and `javax.imageio` removed:** fails, naming `usesHashSet` and `usesSwing`.
  - **`javax.imageio` removed on its own:** fails, naming `usesImageIo`.
- **`CatchBlocks` without Gradle.** I copied the rule unchanged into my workspace and compiled it with `javac` (JDK 24).
  - **Against the whole tree:** it found 27 catch blocks under `*/src/main/java`, and I read every one.
  - **Against ten hand-made cases:** see N1.
- **A probe test for the shared camera (F3).** It reuses `GameViewTest.Duel` and the setup of `whileAPlayerFiresTheSharedViewChangesAtMostHalfAsFast`, and holds the fire key for 30 frames. I ran it with `:client-core:test --tests` and then deleted it.
- **`./gradlew sounds`:** the regenerated `.wav` files are identical to the committed ones (`git status` clean), so `explosion.wav` matches `explosion.json`.
- **Range checks with `git diff --stat`:**
  - no change under `*/api/*`, `format/src/main`, `*.gradle.kts`, `build-logic`, `gradle` or `tools`;
  - production changes only in six `client-core/internal` files.
- **Tests added in the range:** no `@Disabled`, `assume…` or `@SuppressWarnings`, and no import of another module's `internal`.

**Read:**

- every commit in the range with `git show`;
- `docs/arkitektur/` and decision notes 0007, 0011, 0031, 0034, 0036 and 0037, with the rest skimmed for archtest and catch blocks;
- the audit's chapter 18;
- the whole of `ArchitectureRules`, `ArchitectureTest`, `CatchBlocks`, `Violations`, `ClientTuning`, `GameData`, `LabFiles`, the changed parts of `GameView`, `GameScene` and `SceneBuilder`, `AutoZoom.update`, `AudioDirector.failed`, `LabSession.fail`, and `archtest/build.gradle.kts`;
- my W3 report.

**Not run:**

- `./gradlew quick`, `check`, the render tests, `labb` and `run`. The caller asked for narrow tasks only, because another reviewer runs Gradle in parallel.

**Not judged or not verified:**

- **Requirement statuses:** these are for `kravrevisor`.
- **The explosion sound:** I have not heard the changed explosion.
- **The commit hook:** that `quick` as a whole lets the F1 plant through is **assumed** from the run of `:archtest:test`; no other task in `quick` looks at catch blocks.

Nothing tracked by git in the real repo is changed, except that this report is new.

## State per module

| Module | In this range |
|---|---|
| `format` | Tests only (`FormatsTest`). |
| `sim` | Tests only. They use a ship class and a weapon unlike the shipped ones. `DamageTest` asserts more than before. |
| `ai` | Unchanged. |
| `session` | One new test (`DuelSessionTest`). |
| `client-core` | `ClientTuning.check` replaces a copy in `LabFiles`, and the game now checks its tuning file when it opens (`GameData.java:43`). `GameScene` uses `SceneBuilder`'s ring sizes and particle drawing instead of its own copies (same values and same code, read line by line). The full-zoom key accounts for the player's own zoom. The shared camera is paced while anyone fires (F3). |
| `client-gdx` | Test only (`GdxAudioTest`, which sets and restores `Gdx.audio` and `Gdx.files`). |
| `desktop` | Unchanged. |
| `archtest` | `javax.imageio` added to the presentation ban. Four new planted faults (`usesHashSet`, `usesSwing`, `usesJavaSound`, `usesImageIo`), each caught when its ban is removed (run). The new rule `CatchBlocks` reads the source of every module (F1, N1). No rule weakened. |
| `lab`, `kravtool`, `testkit` | Unchanged; their sources are now read by `CatchBlocks`. |
| Build | Unchanged. |

## Flaws

### F1. The catch-block rule's verdict depends on what Gradle built before

**Where:**

- `archtest/build.gradle.kts:11–15`. The task's inputs are its class path (`format`, `sim`, `ai`, `session`, `client-core`, `testkit`) and the classes of `client-gdx` and `desktop`.
- `ArchitectureTest.java:271–284`. The test reads `../*/src/main/java`.

**What:** The test reads the sources of `lab` and `kravtool` too, but they are not inputs of the task. A swallowing catch planted in `lab` left `:archtest:test` UP-TO-DATE and the build green; only `--rerun` made it fail (run, see above).

`gradle.properties` turns on the build cache (`org.gradle.caching=true`). So I **assume** a fresh clone can get the same green result FROM-CACHE (not run).

The test can also pass by seeing nothing. If `..` holds no directory with `src/main/java`, the list is empty and the assertion holds. This contradicts the file's own promise at lines 71–72: "a rule cannot pass by looking at nothing".

**Why it matters:**

- The commit hook runs `quick` incrementally, so the same commit can pass or fail depending on earlier builds.
- The rule's Javadoc and the test name say "every catch block in the program".

**Proposed build rule:**

- In `archtest/build.gradle.kts`, declare `inputs.files(fileTree(rootDir) { include("*/src/main/java/**/*.java") }).withPathSensitivity(PathSensitivity.RELATIVE)`.
- Pass the root as a system property instead of `..`.
- Make the test assert that the modules it scanned are exactly those in `settings.gradle.kts` that have `src/main/java`.

### F2. "A planted fault for every ban" is still not true, and one planted fault has only ever passed by name overlap

**Where:**

- The bans: `ArchitectureRules.java` lines 32–57, 72–74, 97, 107–111, 122, 179–184, 210–213 and 225–227.
- The name check: `ArchitectureTest.java:155–162`.
- The `Random` test: `ArchitectureTest.java:187–195`.
- Where the claim is made:
  - the title of `fc0cd57`;
  - `CLAUDE.md` (Tests);
  - `docs/arkitektur/moduler.md:18`;
  - `docs/adr/0007:18`: each planted fault must be reported by name, "så ett test kan inte bli grönt för att fixturen försvunnit".

**What:** I removed 26 bans from `ArchitectureRules` in one edit, and all 22 tests stayed green (run). The 26 bans:

- **Clock:** `java.util.Timer`.
- **Randomness:** `java.util.Random`, the type itself.
- **Collection types:** `IdentityHashMap`, `Hashtable`, `WeakHashMap`.
- **Collection methods:** `Set.copyOf`, `Map.ofEntries`, `Map.copyOf`.
- **Collectors:** `toMap`, `groupingBy`, `groupingByConcurrent`, `toConcurrentMap`, `toUnmodifiableSet`, `toUnmodifiableMap`.
- **Streams:** `Stream.parallel()`.
- **Console:** `FileDescriptor.err`; libGDX's `Application.error` and `Application.debug`.
- **Network:** `ServerSocketChannel`, `DatagramChannel`, `AsynchronousSocketChannel`, `AsynchronousServerSocketChannel`, and the package `com.badlogic.gdx.net`.
- **Presentation:** `com.badlogic` and `org.lwjgl`.

The `Random` ban is a special case. The audit counted it as planted (`usesRandom`). But `assertReportsEach` checks with `String.contains`, and `usesRandom` is contained in `usesRandomUuid`, which the same rule always reports. With the exact name `usesRandom()` and the ban removed, the test fails (run).

A script over the 42 planted names found no other name inside another.

**Why it matters:**

- `Random` is one of the bans `CLAUDE.md` lists by name.
- Any of these bans can be dropped without a test noticing. The production code is checked against them today, so nothing in the game breaks them now.

**Proposed build rules:**

- **Match names exactly.** `assertReportsEach` should match `Violations.<name>(` or `Violations.<name>>`, not a bare substring.
- **Hold each ban as data.** Keep each rule's bans as a list of pairs (ban, planted method), and add a test that fails when a ban has no planted method, or when its planted method is not reported.

### F3. While anyone fires, the shared camera slows down for one frame only

**Where:**

- `client-core/.../internal/GameView.java:198` and `212–217`. Line 216: `shared = … : shared + (target - shared) * 0.5;`
- The test: `GameViewTest.java:618–656`.
- `docs/waves/W3/grindrapport.md:36`.

**What:** The comment at lines 212–214 says the shared view "changes at most half as fast" while anyone fires. Without firing, the shared view jumps to its target. With firing, line 216 halves the remaining distance in each call to `update`, and `seconds` is not used.

The test compares one frame. My probe held the fire key for 30 frames at 1/60 s. The ships close in, so the view shrinks:

| Frames of firing | Change, nobody firing (e) | Change, someone firing (e) | Ratio |
|---|---|---|---|
| 1 | 0.778 | 0.389 | 0.50 |
| 2 | 1.594 | 0.991 | 0.62 |
| 5 | 4.266 | 3.397 | 0.80 |
| 10 | 9.469 | 8.391 | 0.89 |
| 30 | 39.656 | 37.828 | 0.95 |

From frame 25 to frame 30 the firing view changes 98% as fast as the calm one. The firing view lags about one frame behind the calm view (1.8 e at frame 30, about one frame's change). Because the factor applies per call, that lag is about 17 ms at 60 frames per second and about 7 ms at 144.

ADR 0031:25 says "half the step, frame by frame", but it says so about a player's own zoom. That zoom has its own smoothing (`AutoZoom.java:85–89`), so halving its step does slow it. The shared view has no smoothing, so halving its step adds only a one-frame lag.

**Why it matters:**

- The comment says something the code does not do.
- The `0.5` at line 216 works as an unnamed smoothing constant whose effect depends on the frame rate.
- FX_R08.16 was set to `klar` in this commit, but the gate report (line 36) says it "also needs the customer's decision on the shared camera".
- The commit message says the builder's reading "is listed for the customer". I found it in no document, only in the commit message (`grep` over `docs/`). ADR 0037 asks the builder to write its own choice down and list it for the customer.

**What would fix it:**

- Pace the shared view by time, as `AutoZoom` does. For example, limit its change per second to half of what it would otherwise be.
- Test it over several frames and at two frame rates.
- Write the reading down where the customer will see it, in the gate report or a decision note.

The status is for `kravrevisor`.

### F4. `moduler.md` does not describe the new rule

**Where:**

- `docs/arkitektur/moduler.md:33`: archtest has "Tolv regler", and it "läser klassfilerna från client-gdx och desktop".
- `moduler.md:18`, as in F2.
- `CLAUDE.md`: "hela listan står i `ArchitectureRules`".
- `docs/adr/0011:46`: "Tomma catch-block stoppas av Error Prone vid kompilering, inte av arkitekturtesterna."

**What:** After `fc0cd57`, archtest has 13 rules, and the new one (`CatchBlocks`) is not in `ArchitectureRules`. archtest now also reads the source of every module, including `lab` and `kravtool`, which it has no Gradle dependency on (F1). `fc0cd57` changed none of these documents. 0011:46 no longer describes what stops a swallowed error.

**Why it matters:** `CLAUDE.md`'s table asks for `moduler.md` to be updated in the same commit when a module's responsibility or dependencies change. No API or file format changed, so no decision note was required. Even so, the next decision note should say that 0011:46 no longer holds, and that archtest now reads source as well as class files.

## Notes

### N1. `CatchBlocks` reads text, so wording can fool it

**Where:** `archtest/.../CatchBlocks.java:20–22` (the patterns) and `56–68` (brace counting).

**What:** I ran the rule's own code against ten small files.

**Passes that should fail:**

| Case | Why it passes |
|---|---|
| A comment in the block: `// never throw here` | the word `throw` is found |
| `return StrictMath.log(1.0);` | any `.log(` counts as logging |
| `LOG.log(Level.TRACE, "ignored")`, without the error | any log call counts, at any level |
| A method named `failed()` that only sets a flag | the rule trusts the names `fail` and `failed` |
| `catch (@SuppressWarnings("unused") NumberFormatException e)` | the pattern never matches, so the block is not seen at all |
| `label = "{";` in the block, and a `throw` later in the method | the brace count runs past the block and finds the `throw` |

**Failures that should pass:**

| Case | Why it fails |
|---|---|
| `"}"` in a string before the log call | the brace count ends the block early |
| A block that only records the error for the player to see | it neither throws nor logs |
| `catch (IOException e) { }` inside a Javadoc `{@code …}` | the comment is read as code |

**Today's tree:** I read all 27 catch blocks under `*/src/main/java`. Each one:

- throws;
- or logs the error at WARNING or ERROR;
- or calls `LabSession.fail` (logs at ERROR, `LabSession.java:307–308`);
- or calls `AudioDirector.failed` (logs at ERROR the first time per sound, `AudioDirector.java:353–363`).

Each also names the caught variable in the statement that passes it on. The audit's two plants, `// ignored` and `assert e != null;`, are now caught, and the second is the planted fault.

**Proposed build rule:**

- Parse the source with the JDK's own compiler tree API (`com.sun.source`, module `jdk.compiler`, no new dependency).
- Require that the caught variable appears in a `throw`, or in a log call at WARNING or ERROR, or as an argument to a method whose body does one of those.
- Plant one fault for each kind of pass, for example `throw` in a comment and a DEBUG log.

### N2. Two members are public only for tests or for their own package

**Where:**

- `GameView.sharedHalf` (`GameView.java:255`). It was package-private before. It is public because `GameViewTest` lives in another package, and it is used nowhere outside `GameView` and that test. This continues W3 N5 (`GameView.split`, `half`, `factor`).
- `ClientTuning.check` (`ClientTuning.java:101`). Both callers (`LabFiles`, `GameData`) are in the same package, and no test calls it directly.

**Why it is only a note:** Both have Javadoc. archtest stops other modules from reaching `clientcore.internal`. Both could be package-private.

### N3. Tuning numbers in code

**The one new number:** the `0.5` at `GameView.java:216`, covered by F3.

**Constants moved, not added:** `38af1e5` moved the ring and ship sizes into `SceneBuilder.java:30–36`. They were already numbers in code (W3 N4), and now they are in one place instead of two.

**Data tuned around code:** `4540cc8` changed data (`assets/sounds/explosion.json`, `frequencyEnd` 60 → 95), not code. That is right. It was needed because the engine's pitch range `0.8 + 0.5 * throttle + 0.3` is in code (`AudioDirector.java:208`), and that range now limits what the sound files may hold. `AudioTest.theEngineIsTheDeepestSoundAtEveryThrottleWithTheAfterburnerToo` ties the two together, and W3 N4 continues.

### N4. What holds

**`b43730f`:**

- The lab and the game now check the tuning file with one method.
- `GameSession.open` still never throws for a broken file, as its Javadoc says. `ClientTuning.check` throws `FormatException`, which `open` catches (`GameSession.java:47–52`).

**`38af1e5`:**

- The two copies of the particle drawing were identical before the merge.
- The ring sizes keep their values.

**`7e2ec9d`:**

- The full-zoom fix is consistent: the shared target and the listeners both divide by the player's zoom (`GameView.java:243, 278`).

**`b1aba2f` (0037):**

- It is a working-method note. It changes nothing in `docs/arkitektur/` and passes no gate.

**Rules not weakened:** archtest's diff only adds, and no build file changed.
