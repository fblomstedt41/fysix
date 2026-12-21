# Architecture review, wave W4

Reviewer: `arkitekturvakt`. Date: 2026-12-01. Reviewed commit: `ae2b62c`. Range: `5257b6d..ae2b62c`, 31 commits. `5257b6d` is where my review of the audit catch-up stopped (`docs/waves/W3/arkitektur-catch-up.md`). The range starts with that review's fixes (`b70edc5`, `9635374`, `af84fff` and others), and W4 itself starts at `b86962c`. Written in English at the customer's request.

**Verdict: 0 Blockers, 5 Flaws, 11 Notes.**

The wave keeps the boundaries:

- **One way in.** The only way into the simulation is still `Simulation.step(TickInput, …)`.
- **Thin libGDX modules.** `client-gdx` and `desktop` gained no game rules.
- **Decision notes in the same commit.** Every commit that changed an `api` package added a decision note in that commit.
- **No rule weakened.** No architecture rule was switched off or weakened. The new simulation parts (`Waves`, `Explosions`, `Jets`, `LooseCollisions`) use `StrictMath`, arrays and index order, and hold no static state.

The flaws:

- **F1.** When level B is full, a shot that destroys a ship keeps flying, and a new piece of shrapnel vanishes in its place. `Combat.moveShots` walks the shot list while `Shots.add` removes from it. I ran this.
- **F2.** No decision says yet what freezes at the W4 gate, or that tuning format 4 is now fixed. Its set of names has changed six times within the wave.
- **F3.** `moduler.md`, one row of `granssnitt.md`, and the Javadoc of `FormatVersion` and `ReplayHeader` lag behind the code.
- **F4.** `0038` promised that the sound's tuning numbers would move to the tuning file in W4. They have not.
- **F5.** `0034` put the comparison of state sums between platforms in W4. `natverksprov.md` says `0034` left it to W10, but no decision moved it.

## What I checked

**Run, in my own clone of `ae2b62c` in my scratch space** (so as not to disturb the other reviewers' Gradle runs):

- **`./gradlew quick --rerun-tasks`:** passed in 55 s, with all 79 tasks executed.
  - 511 tests, none skipped and none failed: `sim` 195, `client-core` 170, `format` 36, `session` 32, `archtest` 24, `kravtool` 13, `ai` 12, `lab` 12, `client-gdx` 10, `desktop` 4, `testkit` 3.
  - `kravCheck`: 409 requirements, 111 done, 154 cited by tests.
- **A probe test for F1.** It was a temporary `ReentryProbeTest` in the clone's `sim` tests, run with `:sim:test --tests` and then deleted.
- **Two planted-fault checks on `ArchitectureRules`.** I removed the ban on `groupingBy`, and separately the ban on `DatagramChannel`. Each time `:archtest:test` failed one of its 24 tests. Both were reverted with `git checkout`.
- **Data checks with a script:**
  - the number of tuning names in `assets/data/tuning.json` at each W4 commit that changed it (F2);
  - the 30 default values in `TuningV3ToV4` against the shipped tuning file: all equal.

**Read:**

- `docs/arkitektur/` and decision notes 0034 and 0036–0051 in full, and `docs/adr/README.md`.
- `docs/waves/W4/omfang.md` and `natverksprov.md`, and the plan's W4 section and freeze table.
- `git show --name-status` of all 31 commits, to see which touch `*/api/*`, `format/`, `assets/`, `docs/adr/`, `docs/arkitektur/`, build files or the hooks.
- **The whole diff of the range for:**
  - `sim.api`, `format.api`, `clientcore.api` and `session.api`;
  - the build files, `build-logic`, `ArchitectureRules`, `ArchitectureTest` and `CatchBlocks`;
  - `client-gdx/src/main` and `desktop/src/main`.
- **In full:**
  - `sim`: `World`, `Waves`, `Explosions`, `Jets`, `LooseCollisions`, `Combat`, `Shots`, `FreeBodies`, `Sandbox`;
  - `client-core`: `DuelRecording`, `WaveRings`, `ShieldHits`, the start of `Radar`, and `ClientTuning.check`;
  - `format`: `TuningV3ToV4`, `LevelV3ToV4`;
  - `desktop`: `Version`;
  - `client-gdx`: `OverlayPainter`;
  - `tools/hooks/pre-commit`.
- **Changed parts only:** `GameView`, `GameMatch`, `GameFlow`, `GameData`, `AudioDirector`, `Tuning`, `LevelRules`, `DataChecks`, `Replay`, `ReplayHeader`, `FlightFiles` and `LabSession`.

**Searched:**

- **The deterministic modules** (main sources of `sim`, `format`, `session` and `ai`), for:
  - `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of` and `Random`;
  - the clock, threads, `parallel`, `synchronized` and `volatile`;
  - `hashCode` and `identityHashCode`;
  - non-final static fields.

  Only `LinkedHashMap` appears, in `TuningSet` and `SettingsDef`.
- **`client-core`:** randomness, clocks and mutable statics (N8).
- **`client-gdx` and `desktop`:** every import from the game's own packages, and every path into the simulation (`submit`, `Simulations.`, `.step(`).
- **Production callers of members that may be unused** (N4), and the declared dependencies of every module.

**Not run:** `check`, the render tests, `labb`, `perf`, `soak` and `run`. The caller asked me to run Gradle only as my definition says. My definition names `quick`, and I added the two narrow runs above, in my own clone.

## State per module

| Module | In W4 | Assessment |
|---|---|---|
| `format` | **Level format 4:** a loose object's `hull` and `shape`. **Weapon format 2:** `blast*`. **Tuning format 4:** 77 names, against 48 before. **Settings format 2:** four effect shares. Four migrations, each with a sample in the old version (`levels/v3/minimal.json`, `data/v3/tuning.json`, `data/v1/weapons/cannon.json`, `data/v1/settings.json`). | Each change has its decision note. Tuning format 4 is not yet fixed (F2). The Javadoc of `FormatVersion` is behind (F3). Two constructors and `SettingsDef.effects()` are used by tests only (N4). |
| `sim` | `Waves`, `Explosions`, `Jets` and `LooseCollisions`; momentum and recoil in `Combat`; the level A and level B caps; asteroids. `sim.internal` has 4,875 lines, against 3,801 at `974ce11`. | No forbidden construct (archtest and my search), and every loop runs in index order. A defect at full level B (F1). A loose object's index in an event can be stale (N1). Details of wave order and the state sum (N2). |
| `ai` | Tests only. | – |
| `session` | `ReplayHeader.setup`; recording format 2 (format 1 is still read, and there is a sample); `LockstepTrialTest`. | Sound. The Javadoc of `dataChecksum` is behind (F3). |
| `client-core` | `WaveRings` (in place of `Blasts`), `Flashes`, `ShieldHits`, `Radar` and `DuelRecording`; explosions and shake in `GameView`; four effect rows in the settings; `Action.SECONDARY`; `GamePane.overlay`; `GameSession.Environment.build` and `.recordings`; `FlightFiles.saveDuel`. | The logic is in the right module. The sound's numbers are still in code (F4). Fixed seeds (N8). `GameView` has grown to 581 lines (N9). The list of data files a recording checks is kept by hand (N5). |
| `client-gdx` | `OverlayPainter`, 40 lines. | Thin. It sets the pane's pixels as the projection and hands the list to the same `DrawListPainter` the world uses. `Game.dispose` disposes it. |
| `desktop` | `Version`, which reads the version the build writes from git; `DesktopLauncher.configuration`; `LabMode.drawTimed`; `Game.quitIfAsked`; recordings passed to `FlightFiles.saveDuel`. | Wiring and timing only, with no game rule. See N10 on the version. |
| `archtest` | Every ban has a planted fault, by `0038`. Planted names are matched as whole names. Jackson is allowed in `format` only. The catch-block rule now ignores comments and asks for WARNING or ERROR. Module sources are inputs of the test task. | Nothing weakened: the diff only adds, and both of my removal runs failed as they should. |
| Build | `perf` tasks in `sim` and `client-core`; `assets` as an input of every test task; `testkit` for `desktop`'s tests; `writeVersion` in `desktop`. | `perf` is excluded from `quick` and `check` by design (0045), but only two modules have the task (N6). |
| `lab` | `StepTimeScene` adjusted. | – |

## Interfaces and file formats

Every `api` change in the range, with its decision note. I checked that each note is in the same commit as its change.

| Interface | Change | Decision note | `granssnitt.md` |
|---|---|---|---|
| `SimEvent` | `Exploded` with impulse, front speed, front width and reach; `ObjectDestroyed`; `DamageCause.WAVE` and `OBJECT`; `Surface.OBJECT` | 0040, 0043, 0051 | Updated. See N1. |
| `WaveState`, `WorldView.waveCount`/`wave` | New; front speed since 0046 | 0040, 0046 | Updated. See N2. |
| `FreeBodyState` | `hull`, `shape` | 0043 | Updated |
| `SimConstants` | `MAX_LEVEL_A` 200; `MAX_FREE_BODIES` 400 → 199; `MAX_SHOTS` 1024 → 2048, and the oldest now gives way | 0045 | **Not updated** (F3) |
| `Command.Explode` | `push` is now an impulse | 0040 | Updated. See N3. |
| `FreeBodyDef`, `LevelChecks`, level format 4 | `hull`, `shape` | 0043 | Updated |
| `WeaponDef`, weapon format 2 | `blastImpulse`, `blastReach`, `blastDamagePerImpulse` | 0044 | Updated |
| Tuning format 4 | 77 names, after six changes within the wave | 0040–0042, 0046, 0048 and its addendum | Updated, but nothing says it is fixed (F2) |
| `SettingsDef`, settings format 2 | Four effect shares | 0047 | Updated |
| `GamePane` | `overlay` | 0049 | Updated |
| `GameSession.Environment` | `build`, `recordings` | 0050 | Updated |
| `FlightFiles` | `saveDuel` | 0050 | Updated |
| `Action` | `SECONDARY` | 0044 | Updated |
| `LabSession` | `rings` now comes from the simulation's waves (behaviour; the signature is the same) | 0046 | – |
| `ReplayHeader`, `Replay`, recording format 2 | `setup`; format 1 still read | 0050 | Updated |

## Flaws

### F1. At full level B, a shot that destroys a ship keeps flying, and a new piece of shrapnel vanishes in its place

**Where:**

- `sim/.../internal/Combat.java:153`: `moveShots` walks the shots from the last index down.
- What it calls in the middle of that walk:
  - `hit(...)` at `:234` → `hurt` → `wreck` → `Explosions.ship` (`:403`) → `Shots.add` (`Explosions.java:112`);
  - for a shot that hits an asteroid, `hurtObject` at `:245` → `Explosions.object` (`:293`) → `Shots.add`.
- When level B is full, `Shots.add` removes the oldest shot (`Shots.java:37–44`). The last shot then moves into the freed place (`Shots.java:57`).
- Back in the loop, index `s` is used again on the assumption that it still holds the same shot:
  - `push(s, target)` at `:235`;
  - `shots.owner[s]` at `:249`;
  - `shots.remove(s)` at `:251`.

**What I saw (run).** The setup:

- Four ships fire until level B holds 2,048 shots.
- A fifth ship fires one shot with damage 100,000 at a fighter 40 e away. The fighter has mass 11, so it breaks into 11 pieces of shrapnel.

| Shots in the air before | Shots of the killing weapon still flying after the hit | Pieces of shrapnel | Level B after |
|---|---|---|---|
| 400 (control) | 0 | 11 | 411 |
| 2,048 (full) | **1** | **10** | **2,047** |

One step later, the killing shot was still in flight.

**How it happens (read):**

1. The killing shot is the last in the list.
2. The first piece of shrapnel makes room by removing the oldest shot. The killing shot moves into that place, which the loop has not reached yet.
3. Each later piece lands in index `s`.
4. `push` gives the destroyed fighter the momentum of a piece of shrapnel, not of the shot.
5. `remove(s)` removes the newest piece of shrapnel.
6. The loop reaches the killing shot again. It moves on, because its target is now destroyed.

By the same reading:

- **A bomb.** A bomb that destroys what it hits can be booked on another player (`shots.owner[s]` at `:249`).
- **An asteroid.** The same happens when a shot destroys an asteroid at full level B. I did not run that case.

**Why it matters:**

- **The rule is broken exactly at the cap.** FX_R05.16 (status `klar`) says that at the level B cap the oldest shot ends early. Here the newest shrapnel ends and a shot that hit survives.
- **The tests do not see it.** `quick` passes, and `CapTest` fires at full level B but destroys nothing.
- **The cause is structural.** A list is changed while it is being walked, so a test of each part on its own cannot catch it.
- **Not in today's duels.** By the shipped data, four fighters hold at most some 100 shots: 12 cannon shots and 2 bombs each, plus 11 pieces per wreck. The shipped levels have no asteroids.
- **Reachable elsewhere.** The `perf` scene reaches it, and so will W8's missiles and scrap.

**Proposed build rules:**

- **A test at full level B** with a shot that destroys a ship, and one that destroys an asteroid. It should require that the hitting shot is gone, every piece of shrapnel is there, and the count is 2,048.
- **A guard in `Shots`** that throws when `remove` is called while `moveShots` walks the list. Then any later path in the same pattern fails in a test.

The simplest fix, by my reading, is to collect the step's new shots and add them after the walk.

The status of FX_R05.16 is for `kravrevisor`.

### F2. No decision yet on what freezes at the W4 gate, and tuning format 4 is not fixed

**What is waiting for this gate:**

- **The plan.** Line 222: events, commands and the view's records were left to W4 at the W1 gate (`0013`, `0014`).
- **`0034`, line 25.** `Match`, `Replay` and `ReplayHeader` for matches stay drafts until W4.
- **`granssnitt.md`.** It still marks `Command`, `SimEvent`, `WorldView` with its records, and `Match` as "utkast till W4".

No note in the range says what becomes frozen now. `0034` did this for W3.

**Tuning format 4 has had six sets of names** within the wave (script over `git show`):

| Commit | Names | Change |
|---|---|---|
| `5257b6d` (version 3) | 48 | – |
| `22a2faf` | 60 | The shockwave |
| `de734d0` | 62 | Shrapnel |
| `79b00fa` | 65 | The jet |
| `86d3a20` | 64 | `blast.frontSpeed` removed |
| `6a7c833` | 75 | The client's explosion values |
| `b7e5f3a` | 77 | Contact sparks and shield marks |

**The rule that format 4 may grow is cited to a note that does not contain it.**

- `TuningV3ToV4.java:10` says "Version 4 grows while wave W4 is built and is fixed at its gate (docs/adr/0040)".
- `0048:3` cites `0040` the same way.
- `0040` says no such thing. It only adds the wave values.

**Old files of the same version are refused (read).** A version 4 file written by an earlier W4 commit is not carried over. `ClientTuning.check` refuses it (`ClientTuning.java:131–142`), naming either a missing value or `blast.frontSpeed` as unused. The lab saves the tuning in use with every flight, so reviewers' files from earlier in the wave no longer open.

**Why it matters:** a file format that changes without changing its number is the case versioning exists to prevent (FX_R11.14). And the freeze at the gate is what lets W5 build on these types.

**What would fix it:** one decision note before the gate, as `0034` was for W3. It would:

- list what is frozen at the W4 gate, and what stays a draft and until when;
- say that tuning format 4 is fixed with its 77 names, and that a new name means version 5 with a migration;
- correct the citation in `TuningV3ToV4`.

**Proposed build rule:**

- A list of names per tuning version in the test resources, for example `format/src/test/resources/names/tuning-v4.txt`.
- A test that the shipped file has exactly the listed names for `FormatVersion.TUNING`. Adding a name without raising the version then fails.
- The same for the record components of levels, weapons and settings.

### F3. Documents and Javadoc behind the code

`granssnitt.md:3` says "Källan är alltid Javadoc i koden". These are the types about to be frozen.

**`granssnitt.md` and `0045`:**

- **Line 10** still calls `SimConstants` "fryst sedan W1-grinden" and says nothing of the caps.
- **`8456867`** changed `SimConstants` without changing `granssnitt.md`. The table in `CLAUDE.md` asks for both in the same commit.
- **`0045:3`** says `SimConstants` is "still a draft until W4", which line 10 contradicts.

**`moduler.md`:**

| Row | What it says or misses |
|---|---|
| 25, `format` | Says "Banformat version 3" and "avstämningsformat version 3"; both are 4 |
| 26, `sim` | Names none of the shockwaves, shrapnel, jets, asteroids, loose-object collisions or caps |
| 29, `client-core` | Names none of the radar, flashes, shake, wave rings or duel recordings |
| 34, `client-gdx` | Misses `OverlayPainter` |
| 35, `desktop` | Misses `Version`, and that the build runs `git` |

**Javadoc and comments:**

- **`FormatVersion.java`:**
  - `LEVEL`'s Javadoc describes versions 2 and 3, not 4 (`0043`);
  - `TUNING`'s describes 2 and 3, not 4 (`0040`);
  - `WEAPON` and `SETTINGS` do not say what version 2 is.
- **`Formats.java`:** the comments at lines 30 and 34–37 stop at "2 to 3".
- **`ReplayHeader.java:9`:** `dataChecksum` is "checksum of the tuning data". It covers more:
  - for a duel: tuning, fighter, cannon, bomb, shrapnel and the rule set (`DuelRecording.java:25–31, 50–55`);
  - for the lab: tuning and ship (`LabFiles.java:53–58`).

**Proposed build rule:** the hook already requires a decision note when an `api` file is staged (`tools/hooks/pre-commit:22–30`). It should also require `docs/arkitektur/granssnitt.md`, which `CLAUDE.md` asks for in the same case. And a staged `FormatVersion.java` should require `moduler.md`.

### F4. The sound's tuning numbers did not move to the tuning file in W4, as `0038` said

**Where:** `0038`, Consequences, last point: "the engine's pitch range and the quiet thresholds in `AudioDirector`. They move to the tuning file with the effect values in W4." They are still numbers in code:

- `AudioDirector.java:31`: `QUIET_CONTACT = 20`;
- `:37`: `LANDING_AGAIN = 1`;
- `:234–235`: `0.25 + 0.75 * throttle`, and `0.8 + 0.5 * throttle + 0.3`.

The tuning file has no sound values (I listed its groups).

**Why it matters:**

- `CLAUDE.md` says tuning values belong in data files.
- A decision note made a promise for this wave, and nothing says it changed.
- Since `4540cc8`, the engine's pitch range limits what the sound files may hold (catch-up review N3).

**What would fix it:** move the values with tuning format 4 before it is fixed (F2), or write the deferral in a decision note.

### F5. The comparison of state sums between platforms: promised for W4, deferred without a decision

**Where:**

- **`0034:25`** says recording of matches comes in W4, "tillsammans med jämförelsen av tillståndssummor mellan plattformar".
- **`docs/waves/W4/natverksprov.md:22`** says that comparison "is left to W10 (`docs/adr/0034`)". `0034` does not say that.
- **`0010:29`** promises that `stateHash()` gives the same value for the same input on every supported platform.
- **The plan's test table** (line 151) says the reference states are to be equal on macOS, Linux and Windows.

No decision in the range moves the comparison. Every test run I know of was on macOS.

**Why it matters:** this is the one promise of the simulation's interface that no test checks. The reference sums are constants in the tests, so running the fast tests on a second platform would check it.

**What would fix it, and the proposed build rule:**

- Run `:sim:test :ai:test :session:test` in a Linux container as part of the gate suite. That is a task in `build-logic`, and needs no change to any test.
- Or decide in a note that it waits, and until when.
- In either case, correct the citation in `natverksprov.md`.

## Notes

### N1. A loose object's index in an event can point to another object after the step

**Where:**

- `SimEvent.java:55` and `:94`: `moverIndex` is "the free body's index".
- The events are made at `World.java:310` and `:318` and `LooseCollisions.java:218`.
- Later in the same step, an asteroid can be removed with the last object moved into its place (`Combat.java:296`). This happens from `LooseCollisions.java:99`, `Combat.java:245` and `Waves.java:156`.
- Events are delivered after the step, against the view after the step.

**What:** a `Collided` or `Crushed` event about a loose object can name an index that, in `WorldView`, is now another object or none. `ObjectDestroyed` and `Collided.surfaceId` already carry the object's id.

**Why only a note:** no client looks at loose-object movers today. `GameView.java:188` and `AudioDirector.java:149` act only on ships. Read, not run.

**Suggestion:** carry the id, or say in the Javadoc that the index is the numbering during the step. Decide this before `SimEvent` is frozen (F2).

### N2. Waves started during a wave step, wave order, and what the state sum leaves out

All read, not run.

- **A wave started during `Waves.step`** grows in its first step or not, depending on its slot.
  - A ship or asteroid that a wave destroys starts a new wave in the middle of `step` (`Waves.java:136`, `:156`).
  - If the new wave takes a slot after the current one, it grows by 6.7 e in this step (`:118`); if before, it does not.
  - When all 64 slots are live, the new wave can replace the very wave being stepped (`:79`). That is allowed (`0040`: a 65th replaces the oldest).
  - Deterministic, but the outcome depends on slots, not on time.
- **`WorldView.wave(i)` is "oldest first".** Waves started in the same step are ordered by slot (`Waves.java:202`), not by when in the step they started.
- **The state sum leaves out three of each wave's values:** `started`, `speed` and `width` (`Waves.java:222–247`).
  - `started` decides which wave a 65th replaces.
  - A changed tuning value gives a later wave another speed than an earlier one.
  - The W3 proposal of a test that changes each field of the simulation by reflection and requires the sum to change (W3 N2) is still not made. It would have found these three.

### N3. `Command.Explode` keeps its old names for new meanings

**Where:** `Command.java:47`, `Explode(x, y, push, radius)`.

**What:** since `0040`, `push` is an impulse, no longer a change of speed, while the event `Exploded` calls the same quantities `impulse` and `reach`.

**Why it matters:** recordings carry the program version, so no old recording is misread. But the names are part of the record, and freezing them now freezes the mismatch.

**Suggestion:** rename before the freeze (F2), or keep the names and say so in the note.

### N4. Code that only tests use (FX_R18.11)

Searched over every `src/main`:

| Member | Callers |
|---|---|
| `SettingsDef`'s constructor with one share, and `effects()` (`SettingsDef.java:73`, `:115`) | Tests only (`GameViewTest`, `AudioTest`, `InputMapperTest`). New in W4, in a format `api`. |
| `WeaponDef`'s constructor without blast (`WeaponDef.java:61`) | Tests only (`sim`, `session`). New in W4. |
| `GameView.shake(int)`, public (`GameView.java:319`) | `GameViewTest` only. New in W4. |
| `DuelRecording.play`, public (`DuelRecording.java:79`) | `GameSessionTest` only. `0050` says the demo of a later wave will use it. |
| `InputMapper.takePress(int, Action)` (`InputMapper.java:264`) | Tests only. Frozen by `0034`. |
| `WorldView.escapeSpeedAt` | No client since W2. |
| `Game.session()`, `Game.audio()`, `GdxAudio.started()` | `SmokeRun` only (W3 N16). |

**Settled since my earlier reports:** `InputMapper.keyFor` now has a caller, the controls menu (`SettingsEditor.java:148`).

**Dependencies:** each declared library is used by the module that declares it:

- Jackson in `format`, SnakeYAML in `kravtool`, ArchUnit in `archtest`;
- the libGDX core and gdx-controllers in `client-gdx`;
- the lwjgl3 backend, the native libraries and the desktop gamepads in `desktop`;
- `testkit` in every module's tests.

`client-gdx` still exposes gdx-controllers as `api`; `implementation` would do (W3 N8).

**Proposed build rule:** an `archtest` rule that lists public and package members of the production classes that no production class calls, using ArchUnit's `getAccessesToSelf()`. An allow-list in the test would name what a frozen interface or a decision note keeps. FX_R18.11 would then have a test for the code half of the requirement, and the human check would only need to cover what the list allows.

### N5. The files a duel recording checks are listed by hand

**Where:** `DuelRecording.java:25–31` lists the data files that go into the checksum. `GameData.java:52–65` reads the files that go into a match.

**What:** a file the match comes to use but that is missing from the list is not covered by the checksum. Examples are a new ship class (W5) or a weapon (W8). The end-state check still refuses a recording whose outcome changed, but not one where the change did not reach the end.

**Proposed build rule:** compute the checksum from the bytes `GameData` already keeps of every file it read, minus sounds and levels. Or add a test that the list plus the rule set equals the files that make up a `MatchSetup`.

### N6. A test tagged `perf` outside `sim` and `client-core` runs nowhere

**Where:**

- `build-logic/.../fysix.java-base.gradle.kts:40` leaves `perf` out of every module's tests.
- `perfTest` exists only in `sim/build.gradle.kts:10` and `client-core/build.gradle.kts:19`.
- The root `perf` names those two (`build.gradle.kts:55`).

This is the same as `soak`, which lives in `ai/build.gradle.kts` (W3 N8).

**Why it matters:** a `perf` test added in `session` or `lab` would pass every gate without ever running. FX_R18.17 and FX_R19.02 are among the requirements shown by `perf`.

**Proposed build rule:** register `perfTest` and `soakTest` in `build-logic` for every module, and let the root tasks depend on all of them.

### N7. The commit hook and decision notes

- **Any change under `docs/adr/` satisfies the hook** (`pre-commit:22–30`), even an addendum to an old note. `b7e5f3a` added two names to tuning format 4 with an addendum to `0048`.
- **File-format changes outside `api` packages are not guarded:**
  - the migrations in `format/internal`;
  - `FormatVersion` constants;
  - the shape of the files under `assets/data`.
- **Notes are changed after the fact** (W3 N13 continues):
  - `0045` twice (`366019a`, `81e39d2`);
  - `0048` once (`b7e5f3a`).

  `docs/adr/README.md:5` says a note is not changed afterwards.
- **W3 N12 is still open:** frozen types outside `api` packages (`RenderPipeline.InterfacePainter`) are not guarded. They are unchanged in W4.

**Proposed build rule:**

- The hook requires a new note (`--diff-filter=A`) when an `api` file, `FormatVersion.java` or a migration is staged.
- Either the README allows addenda within the wave until the gate, or the hook refuses edits to notes that existed at the last gate.

### N8. `client-core` picks two seeds itself

**Where:** `GameView.java:73` (`new Particles(MAX_PARTICLES, 1L)`) and `:83` (`new SplittableRandom(2L)`, the shake's direction, new in W4).

**What:** `CLAUDE.md` says `client-core` "tar tid och frö från den som anropar". The archtest rule `seededRandomOnly` passes, because both are seeded. The result is still reproducible.

**Suggestion:** pass the seeds in through `GameView`'s constructor, or word the rule as "a fixed seed".

### N9. The shape of `client-core` before W5

- **Two classes have grown:**
  - `GameView` is now 581 lines. It holds the explosion's flash, sparks, smoke and shake, the shield marks, the radar wiring and both cameras.
  - `GameFlow` is 514 lines (W3 N6 asked for it to be split before W5).
- **Sound depends on the picture class.** `AudioDirector` asks `GameView.size` how large an explosion is (`AudioDirector.java:161`).

**Suggestion:** one class for how an explosion looks and sounds, used by both, before the editor and missions add their own effects.

### N10. The program version when git is missing

**Where:** `desktop/build.gradle.kts` runs `git describe` with `isIgnoreExitValue`. `Version.current()` then says `unknown`.

**What:** two programs built without git both say `unknown`, so each accepts the other's recordings. `0050` names the same weakness for `-dirty`, but not for `unknown`. The end-state check still refuses a recording that does not reach its end.

**Suggestion:** do not record, or record with a warning, when the version is `unknown`. Or make `writeVersion` fail outside a git checkout unless that is asked for.

### N11. "Nothing jumps over the front" is not checked when the values change

**Where:**

- `0040` says the front is wider than anything moves in a step.
- `Tuning.problem` checks only that `wave.frontSpeed` and `wave.frontWidth` are greater than zero (`Tuning.java:187–193`).

**What:** with the shipped values the rule holds. A shot at the hard cap plus its muzzle speed meets the front at (800 + 1,500 + 600) / 120 = 24 e a step, against a front 60 e wide. The flight lab's panel can set the front speed to 10,000 e/s, or the width to 10, and then objects pass through the front without being pushed. Read, not run.

**Proposed build rule:** in `Tuning.problem`, or as a check of the whole set when it is applied, require `frontWidth ≥ (frontSpeed + hardCap + the largest muzzle speed) × TICK_SECONDS`. This is for `flyglabb-domare` too.

## What holds

- **The way in.** The simulation is still entered only through the step:
  - `client-core` reaches it only through `Match.submit` in the lab (sandbox and tuning, both inside `TickInput`);
  - and through `Simulations.create` for a new match (`GameMatch.java:68`) or a playback (`DuelRecording.java:101`).
- **The libGDX modules** import only:
  - `clientcore.api`;
  - `format.api` (`SettingsDef`, `Formats`, `FormatException`, for the settings file);
  - `session.api.Replay`, as the type of the recordings they save.
- **Particles and bots** read `WorldView`. Its records are immutable copies, and `FreeBodyState.shape` is `List.copyOf` of an already immutable list.
- **Earlier findings settled:**
  - **The catch-up review's flaws:**
    - **F1** (the archtest task's inputs) is fixed, at `archtest/build.gradle.kts:13, 18`;
    - **F2** (planted names matched by overlap) is fixed, at `ArchitectureTest.java:180`, and `0038` says every ban now has a planted fault. I checked two bans by removal, not all;
    - **F3** (the shared camera) is fixed, with `AutoZoom.approach`;
    - **F4** (`moduler.md`'s archtest row) is fixed.
  - **Its note N1 is settled in part:** comments no longer count, and a log call must be at WARNING or ERROR (`CatchBlocks.java:23–27`).
  - **W3 N15** (what identifies a duel) is answered by the recording's header. The data checksum covers the fighter, the weapons and the rule set, and the setup line gives each slot's lives and ability.
- **Migrations:**
  - a version 3 tuning file read now has exactly the shipped names (`FormatsTest:392–405`);
  - the 30 values `TuningV3ToV4` adds equal the shipped ones (my script);
  - every raised version has a sample file in the old version.
- **The network trial** (`LockstepTrialTest`) is in `quick`, which passed. It reaches the simulation only through `TickInput` and `stateHash()`.

## Earlier notes still open

| Note | State |
|---|---|
| W3 N1: copies of the wall geometry in `AutoZoom`, `ai`; the path prediction asks about slot 0 | Unchanged |
| W3 N3: the picture runs on frame time, not on the steps taken | Unchanged |
| W3 N4, N16: numbers in code | Continues, and W4 adds layout constants in `Radar`, `GameScene` (the shield mark) and `WaveRings` that the notes decide (`0048`, `0049`). The sound's numbers are F4. |
| W3 N6: split `GameFlow` before W5; `GameSession.open` takes `LabSession.Assets` | Unchanged (N9) |
| W3 N7, N10: no rule says which game modules `client-gdx` and `desktop` may use, and no rule bans `java.awt`, `javax.sound` or `org.lwjgl` there (FX_R18.02, `pågår`) | Unchanged |
| W3 N8: `soak` only in `ai` | Continues as N6 |
| W3 N12, N13: the hook and notes changed afterwards | Continues as N7 |

## What I could not check

- **Not run by me:** `check`, the render tests, `labb`, `perf`, `soak`, `:desktop:smoke` and `run`.
- **Not seen or heard:** the window, the radar or the shake. I have not heard the explosion's pitch.
- **Read, not run:** N1, N2, N10 and N11, and the asteroid and bomb paths of F1.
- **The physics values** (impulses, damage, the jet) are for `flyglabb-domare`.
- **The requirement statuses,** among them FX_R05.16 (F1) and FX_R18.11 (N4), are for `kravrevisor`.
- **Nothing tracked in the repository changed** except this report. The probe and the planted removals ran in my clone in the scratch space and are gone from it.

## The gate

**No Blocker.** For my part the gate can pass when:

1. **F1** is fixed, with a test at full level B that destroys a ship;
2. **F2** has its decision note: what is frozen at the W4 gate, and tuning format 4 fixed with its names;
3. **F3**'s documents and Javadoc are corrected;
4. **F4** and **F5** each have a decision: done in W4, or moved in a note.

The gate itself is passed only when the customer has signed (`CLAUDE.md`, `0037`).
