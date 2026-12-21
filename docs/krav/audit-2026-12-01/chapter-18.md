# Chapter FX_R18

Auditor 7. Commit `c8a08f5`, in my own clone. Every planted fault was made in the clone, run with the narrowest Gradle task, and undone with `git checkout -- .` and `git clean -fd` before the next one. I did not run `quick`.

Baselines I ran at `c8a08f5` before planting anything:

- `:archtest:test`: green.
- `kravCheck`: "409 requirements, 93 done, 127 cited by tests".
- `:client-gdx:renderTest`, with `caffeinate`: 30 render tests (`FlightLabRenderTest` 16, `RenderChainTest` 10, `GameRenderTest` 4). 0 skipped, 0 failed.

Status counts in this chapter: 16 `klar`, 6 `pågår`, 4 `planerad`, 0 `struken`.

## Requirements

| ID | Prio | Wave | Status | Verdict | Evidence |
|---|---|---|---|---|---|
| FX_R18.01 | Ska | W0 | klar | **shown** (signed at W0) | `manuell:` W0 `grindrapport.md:162`, signed "Fredrik Blomstedt 2026-11-28 (startade programmet själv; övrigt på byggarens redovisning)". **Checked:** toolchain and `release` are 21 (`build-logic/.../fysix.java-base.gradle.kts:15,26`); wrapper is Gradle 9.9.3; every command in README lines 44–59 exists as a task (`tasks --all`). **Not checked:** that `./gradlew run` starts the W3 game. Only the builder has started it (README line 35). Doc note in F13. |
| FX_R18.02 | Ska | W3 | pågår | built, no proof (matches status) | **Read:** every import in `client-gdx/src/main` and `desktop/src/main` is `com.badlogic.gdx…`, `java.util/io/nio/time` or the game's own code. There is no `java.awt`, `javax.swing`, `javax.sound`, `org.lwjgl` or `javafx`. **Planted:** `java.awt.Toolkit.getDefaultToolkit().beep()` in `desktop/.../SettingsFile.java:26`, then `:archtest:test --rerun-tasks`. **Not caught** (`javap` confirms the class held the method). No rule covers the libGDX modules. The omfang line is wrong (F8). |
| FX_R18.03 | Ska | W0 | klar | **partly shown** | **Caught:** `java.awt.Color` in `client-core/.../Starfield.java:24` → `pureModulesHaveNoPresentationCode`. libGDX import in `sim/.../Sandbox.java:3` → compile error "package com.badlogic.gdx.math does not exist". `implementation(project(":ai"))` in `sim/build.gradle.kts` → "Module :sim must not depend on :ai". `implementation(libs.gdx)` in `client-core` → "Pure module :client-core must not depend on com.badlogicgames.gdx:gdx". `session` referring to `sim.internal.World` (`Playback.java:13`) → `gameModulesShowOnlyTheirApi`. **Not caught:** `javax.imageio.ImageIO` in `client-core` (`Starfield.java:24`, `:archtest:test` green). Dropping `org.lwjgl`, `javax.swing` and `javax.sound` from `ArchitectureRules.java:225` keeps `:archtest:test` green. See F3, F10, F12. |
| FX_R18.04 | Ska | W1 | klar | **shown** | **Planted:** `implementation(libs.jackson.databind)` in `sim/build.gradle.kts`, plus `new ObjectMapper()` in `Sandbox.java`. **Caught** by `theSimulationIsBuiltOnNothingButJavaAndTheGamesOwnCode`. The Gradle build allowed the dependency; `archtest` is what stopped it. |
| FX_R18.05 | Ska | W1 | klar | **shown** | **Caught** by `simulationFormatBotsAndSessionAreDeterministic`, one plant per clause: `Math.sqrt` at `sim/.../Bodies.java:94`; `new java.util.HashSet<>(names)` in `Sandbox.java`; `new java.util.SplittableRandom()` in `Sandbox.java`. The simulation uses no randomness at all, so "seeded" holds trivially. The rules have a gap: dropping `"java.util.HashSet"` from `ArchitectureRules.java:35` keeps `:archtest:test` green (F3). |
| FX_R18.06 | Ska | W0 | klar | **shown** | **Planted:** `RenderPipeline.standard` without `GlowStage` (`client-gdx/.../RenderPipeline.java:138`), run with `:client-gdx:renderTest`. **Caught:** 11 of 30 failed, among them `RenderChainTest.fullChainMatchesItsReference`, `presentedScreenMatchesItsReference` and four `FlightLabRenderTest` reference tests. Robustness note in F11. |
| FX_R18.07 | Ska | W1 | pågår | partly built | Built: ships, tuning values, weapons and rule sets are JSON under `assets/data/`. Missing: materials, effects, and reloading in developer mode (no watcher anywhere in `src/main`). The tags are appropriate. W1's "what remains" line is stale (F14). |
| FX_R18.08 | Ska | W1 | pågår | partly built | Only `LabTest.theLabRunsWithoutGraphicsAndEveryRequirementItChecksHolds` is tagged. Item 3 of the list (shield, in `CannonTest`) and item 10 (zoom, `AutoZoomTest`) now exist but are not tagged FX_R18.08. Item 6 for moving objects cannot exist as written (F14). |
| FX_R18.09 | Ska | W1 | klar | **partly shown** | **Caught:** `Recorder.stepped` storing steps without commands (`session/.../Recorder.java:24`) → `:session:test`, 3 tests in `ReplayTest` fail. The lab's flights record and replay. **Contradicted for the game's matches:** `docs/adr/0034:25` says "En duell går inte att spela in i W3: reprishuvudet kan inte beskriva en `MatchSetup`." **Blocker F1.** |
| FX_R18.10 | Ska | W1 | klar | **partly shown** | Clause 1, **caught:** `System.out.println` replacing the log call at `desktop/.../SettingsFile.java:51` → `nothingInTheGameWritesStraightToTheConsole`. Clause 2 ("fel får inte sväljas tyst"), **not caught:** the same log call replaced by `assert e != null;` passes `:archtest:test` and `:desktop:test`; replaced by `// ignored` it passes compilation. Only a catch block with nothing in it at all is stopped (`[EmptyCatch]`). F4. |
| FX_R18.11 | Ska | W0 | klar | **partly shown** | `manuell:` W0 `grindrapport.md:163`, signed 2026-11-28 "på byggarens redovisning, utan egen kontroll". The signature predates W1–W3. **Planted:** unused `implementation(libs.snakeyaml.engine)` in `sim/build.gradle.kts` → `:sim:compileJava :archtest:test` green, **not caught**. Members with no user outside tests confirmed with `git grep`. F5. |
| FX_R18.12 | Ska | W0 | klar | **shown** (signed at W0) | `grindrapport.md:164`, signed 2026-11-28, "utan egen kontroll". The README says how to build and run, and what works; it was last changed in `c8a08f5`. Stale lines: F13. |
| FX_R18.13 | Ska | W0 | klar | **shown** (signed at W0) | `grindrapport.md:165`, signed, "utan egen kontroll". **Checked:** git repo. In the clone, `tools/hooks/install.sh` then `test-hooks.sh` gives 34/34 "ok". The real repo's `.git/config` has `hooksPath = tools/hooks` (read only). **Not checked:** that every past commit went through the hook. The CI workflow has never run (no remote). |
| FX_R18.14 | Ska | W5 | planerad | not started | Levels are read with `Gdx.files.internal` (`desktop/.../LabMode.java:46`) relative to the working directory, which `desktop/build.gradle.kts` sets to `assets/`. Started from elsewhere, nothing is found. Expected before W5. |
| FX_R18.15 | Bör | W5 | planerad | not started | No VisUI in `gradle/libs.versions.toml`. Menus are drawn as text (`docs/adr/0033`); that decision is about menus, not the editor. |
| FX_R18.16 | Ska | W1 | klar | **partly shown** | **Caught:** step time frozen at `client-core/.../LabSession.java:254` (`* 0.05` → `* 0.0`) → `LabSessionTest.stepTimeIsMeasuredAndTheMeasurementsAreLoggedEveryTenSeconds`. Shown and logged: `ControlsAndPanelTest` (two tests). **Not caught:** the program's draw time zeroed at `desktop/.../LabMode.java:85` (`drawTimer.meanMillis() * 0`) passes `:desktop:test :client-gdx:test :archtest:test --rerun-tasks`. F6. |
| FX_R18.17 | Bör | W4 | planerad | partly built already | `sim` keeps objects as parallel arrays allocated once (`Ships.java:96–110`, `FreeBodies.java:15–18`). There is no allocation measurement. |
| FX_R18.18 | Bör | W0 | pågår | partly built | Swedish names remain: the annotation `@Krav` (`testkit/.../Krav.java`), the module and package `kravtool`, and the Gradle tasks `labb`, `kravGenerate` and `kravCheck`. Nothing checks names. No omfang line says what remains. |
| FX_R18.19 | Ska | W1 | pågår | partly built | `SimEvent` has collision, landing, crush, explosion, sling bonus, shot fired, damage, destroyed, ship collision, respawn and match over. Missing: object created (other than shots), goal met, and text to show. This matches W1 omfang ("övriga händelseslag; föremålens identitet"). The tags are appropriate. |
| FX_R18.20 | Ska | W1 | pågår | partly built | Tuning commands (W1) and sandbox commands (W2) are recorded and replayed. Editor commands remain (W5), matching W1 omfang. The tags are appropriate. |
| FX_R18.21 | Ska | W0 | klar | **shown** | **Planted** in `kravtool/.../KravTool.java:86`: the "cites unknown requirement" line replaced by `assert where != null;` → `KravToolTest.aTestCitingAnUnknownRequirementFails` fails. **Repository plant:** FX_R18.18 set to `klar` in `krav.yaml` → `./gradlew kravCheck` fails with "status is 'klar' but no test cites it…", plus a stale matrix and stale tables. The three clauses (no proof, unknown ID, stale documents) each have a test. |
| FX_R18.22 | Ska | W0 | klar | **shown** (signed at W0) | `grindrapport.md:166`, signed, "utan egen kontroll". **Checked:** all 67 commit messages have a valid first line and a `Krav:` line. `test-hooks.sh` 34/34 ok. A formatting plant at `sim/.../Bodies.java:94` was caught by `:sim:spotlessCheck`. **Not checked:** whether each past commit passed `quick`. |
| FX_R18.23 | Ska | W1 | klar | **partly shown** | **Caught:** `Replay.requireMatches` with the data-checksum test disabled (`session/.../Replay.java:93`) → `ReplayTest.aRecordingMadeWithAnotherProgramLevelOrDataIsRefused`. The lab's checksums are covered by `LabSessionTest.theRecordingCarriesTheChecksumsOfTheFilesTheLabRead`. **But** the "program version" the program writes is a hand-set label (`desktop/.../LabMode.java:27`, `"w3-dev"`; it was `"w1-dev"` from `eaad823` through all of W2). F7. |
| FX_R18.24 | Ska | W1 | klar | **partly shown** | **Planted:** bodies and walls narrowed to `float` before the camera transform (`client-core/.../SceneBuilder.java:190–191, 207–208`). `:client-core:test --rerun-tasks` stays green, **not caught**. The two tests cover only `CameraState.screenX` and the ship, at one place. F9. |
| FX_R18.25 | Ska | W0 | klar | **shown** (signed at W0) | `grindrapport.md:167`, signed, "utan egen kontroll". **Checked in history:** every commit that touched an `api` package or file-format code also staged a file under `docs/adr/`, except the first commit (`936b5ac`, already known). The guard covers only `api` paths (F12). |
| FX_R18.26 | Ska | W9 | planerad | partly built already | `.github/workflows/ci.yml` runs `quick` on Ubuntu, macOS and Windows, but has never run. `gradlew.bat` exists. Render references exist only for `macos-aarch64`. |

**Verdicts on the 16 `klar` requirements:** 9 shown, 7 partly shown, 0 not shown.

## Findings

### F1. Blocker: FX_R18.09 (klar) is contradicted for the game's own matches

- **What:** The requirement says "En match ska kunna spelas in som startläge, frö och indata, och spelas upp med samma resultat." Since W3 the game's match is a duel. `docs/adr/0034-vad-som-fryses-vid-w3-grinden.md:25` says a duel cannot be recorded in W3, because the replay header (`session/.../ReplayHeader.java:13–14`: build, level checksum, data checksum, players, seed) cannot describe a `MatchSetup` (ship class, weapons, rule set, teams, lives).
- **Where it works:** `Recorder` is attached only in `LabSession` (`client-core/.../LabSession.java:165`). Nothing in `GameSession` or `GameMatch` records.
- **Why it matters:** The status says done, while a decision note says the main case is not built. The lab's flights do record and replay, and `ReplayTest` catches a recorder that drops commands, so the mechanism is real. The contradiction is in scope.
- **How found:** I read 0034 and searched `src/main` for `Recorder`, `Replay` and `Playback`. The W3 architecture guard raised this as B4 (`docs/waves/W3/arkitektur.md:117–129`); it was resolved by the decision and the status stayed `klar`.
- **Fix:** set it back to `pågår` until W4, or get the customer to narrow it in writing.

### F2. Flaw: FX_R18.09 and FX_R18.23 rest on a header that does not describe a duel

This follows from F1. A data checksum over tuning and ship files alone (`LabFiles.java:74–78`) is not enough for a match that also reads rule-set and weapon files. Nothing is wrong today, because nothing records a duel. It is noted so that W4 does not inherit the claim. Found by reading.

### F3. Flaw: "one planted fault per ban" is not true

- **Where the claim is made:** `CLAUDE.md` (Tests) and `docs/arkitektur/moduler.md:18`, which says: "Reglerna för spelmoduler kontrolleras av archtest, med ett planterat fel per förbud."
- **Meta-plants, both run by me:**
  - Dropping `"java.util.HashSet"` from `ArchitectureRules.java:35` keeps `:archtest:test` green. HashSet is named in `CLAUDE.md`'s own list of bans.
  - Dropping `org.lwjgl`, `javax.swing` and `javax.sound` from `ArchitectureRules.java:225` also keeps it green.
- **Bans with no planted fault, found by reading** (`Violations.java`, `ArchitectureTest.java:164–276`):
  - `HashSet`, `IdentityHashMap`, `Hashtable`, `WeakHashMap`;
  - `Set.copyOf`, `Map.ofEntries`, `Map.copyOf`;
  - `Collectors.toMap`, `groupingBy`, `groupingByConcurrent`, `toConcurrentMap`, `toUnmodifiableSet`, `toUnmodifiableMap`;
  - `stream.parallel()`;
  - `java.util.Timer`;
  - `FileDescriptor.err`;
  - libGDX's `Application.error` and `debug`;
  - the non-socket network channels;
  - in the presentation rule, `com.badlogic`, `org.lwjgl`, `javax.swing` and `javax.sound`. Only `java.awt` is planted.
- **Checked against `CLAUDE.md`'s list:** clock, `Math`, `Random`, `HashMap`, `Set.of`, `Map.of`, parallel streams (`parallelStream`), threads and non-final static fields each have a rule and a planted fault. **HashSet has a rule but no planted fault.**
- **Why it matters:** A rule can be weakened without any test noticing. Today the production code is clean, so FX_R18.05 is still shown.

### F4. Flaw: the second clause of FX_R18.10 has no test, and ADR 0011 overstates the compiler

- **What:** "Fel får inte sväljas tyst" is enforced only by Error Prone's `EmptyCatch`, and that stops only a catch block with nothing in it at all.
  - The log call at `desktop/.../SettingsFile.java:51` replaced by `// ignored`: `:desktop:compileJava` green.
  - Replaced by `assert e != null;`: `:archtest:test :desktop:test` green.
  - Replaced by nothing: compilation fails with `[EmptyCatch]`.
- **Doc claim:** `docs/adr/0011-session-klientlogik-och-skarmskala.md:46`, "Tomma catch-block stoppas av Error Prone", does not hold for a block that has a comment.
- **Why it matters:** The status is `klar` on two `archtest` tests that cover clause 1 only. W1's auditor noted the same thing (`docs/waves/W1/krav.md:222–224`).

### F5. Flaw: FX_R18.11 rests on a W0 signature given on trust; nothing has checked it since

- **The signature:** `grindrapport.md:163`, "utan egen kontroll", dated before any W1–W3 code existed.
- **The build does not look:** an unused dependency planted in `sim/build.gradle.kts` passed.
- **Code whose only users are tests, confirmed with `git grep`:**
  - `InputMapper.keyFor` (`client-core/.../InputMapper.java:315`);
  - `MatchStatus.secondsLeft()`;
  - `GdxAudio.started()` (`client-gdx/.../GdxAudio.java:42`), used only by `desktop/src/test/.../SmokeRun.java`.
- **Context:** The W3 architecture guard (N5, N16) chose not to count frozen interface members as faults. The requirement's text has no such exception, and no human has looked at it after W0.

### F6. Flaw: FX_R18.16, the program's draw-time measurement has no test

- **What:** The draw time is measured only in `desktop/.../LabMode.java:80–85`. Zeroing it passes every test.
- **Why the tests miss it:** `FrameTimer` is tested on its own, and `LabSessionTest` feeds in a made-up 1.5 ms (`lab.measured(59.6, 1.5)`).
- **History:** This is the W1 auditor's O-B2 (`docs/waves/W1/krav.md:359–363`). The W1 gate report (line 50) says the fix "has test" and "not reviewed". The class has a test; the wiring does not.

### F7. Flaw: FX_R18.23, the program version in recordings is a hand-set wave label

- **What:** `LabMode.java:27` holds `static final String BUILD = "w3-dev"`, with the comment "replaced by the package version in wave W9".
- **History:** `git log -G'BUILD = '` shows `"w1-dev"` from `eaad823` (W1) until `20788ee` (W3). All W2 physics changes shipped under the same version.
- **Why it matters:** A W1 recording replayed on W2 code passes the version check. It is refused only by the end-state hash. The header carries a label, not the program's version, so the clause "vägra spelas upp när de inte stämmer" works for the version only between waves.

### F8. Flaw: FX_R18.02's line in W3 omfang names a way to close it that cannot close it

`docs/waves/W3/omfang.md:56` says "arkitekturvakt bedömer … W3 (granskning)". Under rule 1 a review is neither a test nor a signed check. The W3 auditor says so (`docs/waves/W3/krav.md:484–486`, N13), and the W3 gate report (line 29) already says "a test, or a signed human check". My plant confirms that no rule exists. The omfang line should be corrected.

### F9. Flaw: FX_R18.24 shows the transform, not the drawing

- **What the tests cover:** `shapesFarOutInALargeLevelArePlacedAsExactlyAsNearTheOrigin` tests `CameraState.screenX` directly. `theShipIsDrawnAtTheCentreWhereverItIsInTheWorld` tests the ship at the fixture's single start position, despite its name.
- **What passes unseen:** bodies and walls narrowed to `float` before the camera (`SceneBuilder.java:190–191, 207–208`). The duel's `GameScene` and `Blasts` have no FX_R18.24 test at all.
- **What would show it:** a test that draws a body or wall about 100,000 e out and compares the result with the same scene drawn at the origin.

### F10. Flaw: FX_R18.03, "other graphics or sound code" is a short list

- **The list:** the pure-module plugin bans only the dependency groups `com.badlogicgames.gdx` and `org.lwjgl*` (`fysix.pure-module.gradle.kts:10`). `archtest` bans the packages `com.badlogic`, `org.lwjgl`, `java.awt`, `javax.swing` and `javax.sound`.
- **What gets through:** `javax.imageio` in `client-core` passed (planted). JavaFX or JOGL would also pass, as an external dependency and as a package (read, not planted, to avoid a download).
- **Also:** three of the five package bans have no planted fault (F3).

### F11. Note: FX_R18.06 robustness

`RenderChainTest.java:59` turns a missing reference image into a skipped test (`assumeTrue`), and `kravCheck` still counts it. Render tests run only in `check` and the pre-push hook, not in the pre-commit `quick`. A commit that removes the glow therefore passes the commit hook. My plant shows that `renderTest` catches it.

### F12. Note: the ADR guard in the pre-commit hook sees only `api` paths, and accepts any ADR file

I ran a copy of `tools/hooks/pre-commit` with the Gradle line replaced by `echo`, with changes staged and nothing committed:

| Staged change | Result |
|---|---|
| `format/.../internal/JsonCodec.java` (file-format code) | passes the guard |
| `client-gdx/.../render/RenderStage.java` (frozen by 0034) | passes the guard |
| a `formatVersion` change in `assets/data/tuning.json` | passes the guard |
| `sim/.../api/Vec2.java` | refused |

Any file under `docs/adr/` satisfies the guard. For example, `58466ee` changed how unknown action names in the settings file are read. Before, `Action.valueOf` threw; now the name is skipped with a warning. The commit added `InputMapper.unknownActions`, and no ADR or `granssnitt.md` mentions either (`git grep`). 0034:19 counts new queries as additions; the file rule itself has no note. The history is otherwise clean, so FX_R18.25 stays shown. The gaps are W0's open point 13 and W3 N12/N14, still open.

### F13. Note: documentation about the build and status

- **"Slow tests" that do not exist:** README line 55 ("quick + långsamma tester + bildtester"), `build.gradle.kts:4` and `ci.yml:38` describe a category with no task. `ADR 0008` says to add a `slow` task when one is needed.
- **Stale status line:** README line 5 says W3 "ska granskas", but the reviews are done and the gate report says it is waiting for the customer's playtest. The line was not changed in `c8a08f5`, which did edit the README.
- **A window that no longer exists:** README line 15 describes the W0 probe window; the program now opens the main menu.

None of these is serious. FX_R18.01 and FX_R18.12 are continuing obligations signed only at W0.

### F14. Note: FX_R18.07 and FX_R18.08, what remains is not written down anywhere current

- **FX_R18.07:** W1 omfang line 62 lists weapons and rule sets as remaining; W3 built both. No wave document records the real remainder: materials, effects, and reloading in developer mode.
- **FX_R18.08, items that now exist:** items 3 and 10 have tests (`CannonTest.theShieldTakesTheDamageFirstAndRechargesAfterAPause`, `AutoZoomTest`), but they are not tagged FX_R18.08.
- **FX_R18.08, item 6:** "two objects overlapping on either side of a grid cell boundary" has nothing to test. Ship collisions check every pair of ships (`ShipCollisions.java:51,60`), and free bodies do not collide with each other until W4.

### F15. Flaw: wrong tag

`ArchitectureTest.clientLogicTakesTimeAndRandomnessFromItsCaller` (`ArchitectureTest.java:103–110`) is tagged FX_R18.03. It checks clock, randomness, threads and static state in `client-core`, and none of these is in FX_R18.03's text (modules per the table; no libGDX or other graphics or sound code). `gameModulesShowOnlyTheirApi` (api/internal) is borderline in the same way. W0's auditor noted it (`docs/waves/W0/krav.md:164`).

### F16. Note: the module table that FX_R18.03 points to is out of date

The table in chapter 18 of the specification (`kravspecifikation.md:814–823`) has no `lab` module, and says `archtest` depends on "–". `docs/adr/0012` changed the plan and `moduler.md`, not the specification. `desktop` uses `format.api` directly (`SettingsFile`, `Game`) through the transitive `api` chain; neither table shows that and no rule limits it (W3 N7).

### F17. Note: the W0 human checks are formally valid but thin

- **What they are:** All six `manuell:` requirements point to `docs/waves/W0/grindrapport.md:162–167`. Each line is dated 2026-11-28 and was entered by the builder under `docs/adr/0009`. Five say "utan egen kontroll"; FX_R18.01 adds that the customer started the program.
- **What was asked:** one general question, answered "Jag litar på grunden."
- **The suggested confirmation was never made:** the report (lines 188–194) suggests the customer set the tag `wave-0` himself. Only `wave-1` exists, in the clone and in the real repo.
- **Why it matters:** For the continuing requirements (18.01, 18.11, 18.12, 18.13, 18.22, 18.25), nobody has signed anything since W0.

## Not checked

- **Other platforms:** Windows and Linux, the state sum across operating systems, and FX_R18.26. Not run.
- **Whole suites:** `quick`, `check`, `labb`, `soak`, `:desktop:smoke` and `./gradlew run`. Not run. I have not seen the window or heard any sound. That `run` starts the W3 game is **assumed**, from README line 35 (the builder) and the W0 signature.
- **History:** whether every past commit passed `quick` (FX_R18.13, FX_R18.22). **Not checked**; doing so means running `quick` on 67 commits. Commit messages and the ADR pairing **were** checked across all 67 commits.
- **JavaFX and JOGL:** not planted (needs a download). The gap is **by reading** of the two ban lists.
- **Render tests:** run twice (baseline and the glow plant) on macOS arm64 with `caffeinate`. Other platforms have no reference images.
- **Clone state:** `install.sh` set `core.hooksPath = tools/hooks` in my clone's local `.git/config`, so that `test-hooks.sh` could check it. The Claude hook blocks unsetting it. The working tree is clean (`git status --short` is empty) and no planted fault remains.
