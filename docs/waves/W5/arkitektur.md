# W5 gate review: architecture

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Commit: `e854ee2` (`main`). Scope: the whole wave, `git diff 3d96608..e854ee2` (58 commits since the W4 gate), measured against `docs/arkitektur/`, ADRs 0052–0061 and their addenda, `CLAUDE.md` and the four earlier W5 architecture reports. This report is the only file I wrote; I changed no code, test, data or document and committed nothing.

Severities: **Obstacle** (Hinder: the gate may not be passed), **Defect** (Brist: to be fixed in this wave), **Note** (Notering).

## Verdict

- **No Obstacle.**
- **Two Defects:**
  - **D1:** the level format accepts sizes and numbers that the simulation cannot hold. A level file of the player's own makes the game unable to start. A width typed in the editor crashes the program. I saw both by running the code, not in the window. Fix this before level format 5 is frozen: tightening a frozen format later would need format 6.
  - **D2:** documents and Javadoc lag behind the code, partly in what this gate would freeze.
- **Ten Notes,** N1–N10.
- **Module boundaries hold:**
  - `allowedModuleDependencies`, the build files and `moduler.md` say the same, including `client-core → editor-core` (as `implementation`).
  - No module imports another module's `internal`.
  - No `api` exposes an `internal` type.
  - `client-gdx` and `desktop` stay thin.
- **Determinism holds.** `sim`, `format`, `session`, `ai` and `editor-core` pass all six determinism rules. I found nothing the rules miss.
- **FX_R18.25 holds commit by commit.** Every one of the 27 commits that touch an `api` package or format code carries a decision note.
- **No rule was switched off or weakened.**
- **FX_R18.15 is confirmed by reading the code,** not by running it. Nothing automated shows it yet; see the FX_R18.15 section.
- **What to freeze** is proposed in its own section below.

For my part the gate can pass when D1 is fixed, D2 is corrected, and a decision note says what the W5 gate freezes.

## What I checked

Checked (run, read or seen myself):

- **`./gradlew quick`:**
  - **Where:** a private clone of `e854ee2` (`git clone --shared`, in the session's scratchpad), so that the six other reviewers' builds were not disturbed.
  - **How:** `--rerun-tasks --no-build-cache`.
  - **Result:** BUILD SUCCESSFUL in 1 min 12 s; 85 of 85 tasks executed. The machine was loaded by the other reviewers.
  - **Tests:** 726 tests, 0 failures, 0 skipped. By module: sim 233, client-core 254, editor-core 64, format 46, session 32, archtest 27, ai 22, kravtool 14, lab 12, client-gdx 10, desktop 9, testkit 3.
  - **`kravCheck`:** 409 requirements, 128 done, 204 cited by tests.
  - **An earlier run** on a `git archive` export without `.git` failed only `VersionTest`, which needs git by design (W4 N10).
- **No rule weakened:**
  - `git diff 3d96608 e854ee2` is empty for `build-logic/` and `tools/hooks/`.
  - `ArchitectureRules.java`, `CatchBlocks.java` and the existing planted faults are unchanged.
  - `archtest` gained three tests and lost none: `editorLogicComputesTheSameEverywhereAndKeepsNoStaticState`, the Swedish-words rule, and its test against the planted words. The Swedish-words rule now reads every module but `kravtool`, `lab` and `testkit` (`ArchitectureTest.java:417`).
  - No new `@Disabled`, assumption, tag or `ignoreFailures`. The only `assumeTrue` is the old one in `RenderChainTest`.
  - The three new `@SuppressWarnings("unchecked")` are generic casts: two over values read by reflection from records (`RecordFields.java:82`, `Editor.java:280`), one of a widget (`PropertyPanel.java:163`).
- **FX_R18.25 per commit,** by a script over `git diff-tree` of every commit in the range:
  - 27 commits touch `*/api/*.java` or the format's migrations, `DataChecks` or `JsonCodec`, and every one also touches `docs/adr/`.
  - The three commits that change `DuelRecording` each carry an ADR (`0052`, `0056`, `0060`).
  - Three `api` commits do not touch `granssnitt.md`: `3516fbe`, `cb7a52a` and `2fb50d8` (see D2 and N2).
- **The dependency table against the build files,** module by module:
  - `client-core`: `api(session)`, `implementation(editor-core)`.
  - `editor-core`: `api(format)`, `api(sim)`.
  - `client-gdx`: `api(client-core)` and VisUI as `implementation`.
  - Nothing in `client-gdx` or `desktop` names `editorcore` (grep).
  - No cross-module `internal` import (grep per module).
  - No `api` method signature names an `internal` type (grep over `editorcore.api` and `clientcore.api`).
- **Read in full:**
  - `moduler.md` and `granssnitt.md`;
  - ADRs 0052–0061 with every addendum, 0055, and the freeze tables of 0034;
  - the four earlier W5 architecture reports;
  - `EditorScreen`, `EditorSkin`, `PropertyPanel` (imports and decisions), and `desktop/Game` and `HomeDirectory` with their diffs;
  - the three W5 migrations;
  - the `sim.api` diff;
  - `FormatVersion`, `HomeFiles`, `Walls` (grid), `Checks` (editor), `GameData.checkPlayable`/`addOwnLevel`, `GameFlow.loadOwnLevels`, `GameSession.open`, `EditorModel.problems`/`aids`, `ArchitectureTest`, `ArchitectureRules` (determinism) and `World.stateHash` with `Ships.hash` and `Race.hash`.
- **Greps over `sim`, `format`, `session`, `ai` and `editor-core`** for what the rules cannot see: `hashCode`, `identityHashCode`, `Locale` (only `Locale.ROOT`), floats, threads, `System.getProperty`, and static collections and arrays. The static maps in `editor-core` and `client-core` are wrapped unmodifiable.
- **Format versions:**
  - Every shipped file carries the current version of its kind (script over `assets/**/*.json`).
  - `tuning.json` has 83 values: 77 at the W4 gate, plus the 6 of `TuningV4ToV5`.
  - Old-version samples exist for every migration: levels v1–v4, tuning v1–v4, ship v1–v2, settings v1, weapon v1.
- **The state sum** covers the state W5 added: rounds, equipment, race progress, the race penalty and the dry-tank counter.
- **A rough scan for unused code** (method names with no caller in production code). In W5 code it found only `PhysicsAids.fighterAcceleration`, which was already accepted as interface (editor-core review, N6). Every class added in W5 is referenced from production code.
- **Four probes of my own,** compiled against the clone's classes and run on its assets, in the scratchpad. They are the evidence for D1:
  - `NonFiniteProbe`: shipped levels with one number replaced, through `Formats.readLevel`, `Simulations.check(MatchSetup)` with four Fighters, then 240 steps.
  - `OwnLevelProbe`: `GameSession.open` with an in-memory `HomeFiles` that holds one own level.
  - `EditorWidthProbe`: `LevelDocument`, `LevelCheck.check` and `PhysicsAids.of` after `SetLevelField("width", …)`.
  - `EditorSessionWidthProbe`: the game's main menu, the editor, `EditorSession.enter("width", "1e20")`, then `problems()` and `canvas()`.

Not checked, or only assumed (each finding says where):

- **The window.** I did not open it. What the program does after an exception is read from `DesktopLauncher` and `Game`, not seen.
- **`check`, `renderProbe` and the render tests:** not run; `editor.png` has no reference image.
- **`labb`, `soak`, `perf` and `smoke`:** not run.
- **Whether the editor is pleasant to use** is for a person.

## State per module

| Module | State at `e854ee2` |
|---|---|
| `format` | **New in W5:**<br>- level format 5 (world, edge, drag, fuel, modes, role, views, wall material, gravity points, pads, zones, gates);<br>- tuning 5 (83 names);<br>- ship 3 (equipment, magazines);<br>- records 1, profiles 1, texts 1;<br>- `JsonCodec` refuses a field given twice.<br>**Holds:** deterministic. Every migration has an old-version sample.<br>**Gap:** the checks accept non-finite numbers and unbounded sizes (D1). |
| `sim` | **New in W5:**<br>- additions to `sim.api`: `MatchSetup.mode` with `DUEL`, `RACE` and `RACE_FIRST`, `Pilot.rounds`, `ShipStatus` (equipment, rounds, mass, acceleration), `RaceStatus`, `GatePassed`, `EquipmentChanged`, `DamageCause.ZONE`, `WorldView.race` and `gates`, `Ability.item`;<br>- `Respawned.spawn` may now be −1.<br>**Holds:** older constructors are kept, and lists are copied immutable. Deterministic; the state sum covers the new state.<br>**Gap:** `Simulations.check` throws, or runs out of memory, on a large field (D1). |
| `ai` | `Bots.racer` (`RacingBot`); deterministic, and reads only `WorldView`. |
| `session` | Unchanged in W5. Races and loads are recorded through `client-core`'s setup line. |
| `client-core` | **Where W5's logic lives:**<br>- the race display, best times, profiles and settings through `HomeFiles`;<br>- own levels, the two languages, the HUD's load;<br>- the editor's window as logic (`EditorSession`, `EditorModel`, `EditorPointer`, `EditorCanvas`).<br>**Holds:** it uses `editor-core` only through `editorcore.api`, and `clientcore.api` names no `editorcore` type.<br>**Watch:** `GameFlow` has grown to 1,092 lines and `EditorModel` is 1,219 lines (N5). |
| `editor-core` (new) | **Layout:** pure, `api` and `internal`.<br>**Rules:** held to all six determinism rules, the internals rule, the presentation ban and the outside-library ban.<br>**Use:** reaches the simulation through `sim.api` only. |
| `client-gdx` | Thin.<br>- The new `editor` package is VisUI widgets over `EditorSession`: layout, focus and routing of presses.<br>- `LabInterface` takes one more string.<br>- No rule logic. |
| `desktop` | Thin.<br>- `HomeDirectory` implements `HomeFiles`.<br>- `Game` swaps between the game's input and the editor's screen.<br>- The program carries `assets` as resources. |
| `archtest` | `editor-core` is in every list.<br>Three new tests.<br>The catch-block test fails when a new module is not listed. |
| `testkit` | `JavaLiterals`, used by `client-core`'s and `archtest`'s tests. |
| `lab` | Two new scenes (`WeaponsScene`, `WorldScene`); eleven in all. |

## Findings

### D1 — Defect: the level format accepts what the simulation cannot hold; an own level stops the game from starting, and a typed width crashes the editor

**What and where:**

- **The format's check.** `LevelChecks` (`format/.../api/LevelChecks.java:45`) requires only `width > 0` and `height > 0`. Nothing bounds them, and nothing requires them to be finite. Wall corners are not checked for finiteness either. A file can hold `1e999`, which no double can; the results below fit its being read as infinity (inferred: I did not print the parsed value).
- **The simulation's wall grid** is sized by the field, `ceil(width/256) × ceil(height/256)` lists, with an `int` product (`sim/.../internal/Walls.java:62-67`, indexed at `:75`).
- **The callers:**
  - `GameFlow.loadOwnLevels` (`client-core/.../internal/GameFlow.java:951-967`) catches only `FormatException`. It runs from `GameFlow`'s constructor (`:143`).
  - `GameSession.open` (`client-core/.../api/GameSession.java:59-70`) catches only `FormatException | IllegalArgumentException`, though its Javadoc says "Never throws for a missing or broken file".
  - `EditorModel.problems` (`EditorModel.java:1069-1075`) has no catch.
  - `EditorModel.aids` (`:1096-1108`) catches only `IllegalArgumentException`.
  - `EditorScreen.refresh` and `render` ask for `problems()` and `canvas()` every frame (`EditorScreen.java:318`, `:351`).
  - `DesktopLauncher.main` ends the program on any `RuntimeException` (`:61-70`).

**Evidence (run by me):**

| Input | Result |
|---|---|
| `grottan.json` and `runt-planeten.json` with `"width": 1e999` | `Formats.readLevel` accepts. `Simulations.check(MatchSetup)` throws `IndexOutOfBoundsException` (`Walls.java:75`). |
| The same file as `banor/stor.json` in the player's files | `GameSession.open` throws `IndexOutOfBoundsException`. The program cannot start while the file is there. That last step is read from `DesktopLauncher`, not seen. |
| `"width": 1e9`, a finite number | `Simulations.check` runs out of memory at a 2 GB heap. |
| In the editor, width `1e10` at the default heap of this machine (4 GB) | `LevelCheck.check` and `PhysicsAids.of` run out of memory after 53 s. |
| In the game's editor, `EditorSession.enter("width", "1e20")` | Accepted, with an empty status line. `problems()` and `canvas()` then throw `NegativeArraySizeException`. Since the window asks for both every frame, the program would stop and the unsaved level would be lost (read, not seen). |
| A wall corner at `1e999` | Passes both checks; the ships stand at `NaN` after 240 steps. |

**Why it matters:**

- **New exposure in W5.** Until W5 the game read only its own level files. W5 added the player's own levels (FX_R18.14), levels handed from player to player (FX_R11.15), and an editor whose fields a player types into.
- **Contracts broken:**
  - `GameSession.open` promises not to throw on a broken file. FX_R19.10 asks that a broken file of the player's is set aside and the game goes on, and `0057` says an own level that cannot be read or played is left out and named in the menu.
  - `Simulations.check` promises a list of problems, not an exception.
- **Timing.** ADR 0052 fixes level format 5 at this gate. Refusing values later that format 5 accepts would make existing files unreadable, so the bound belongs in format 5, before the freeze.

**Fix:**

1. **In `format`, in one place:**
   - `JsonCodec` refuses any number in any file that is not finite, naming the field.
   - `LevelChecks` bounds the field's size, as it already bounds a gravity point's range (`MAX_RANGE = 100_000`). The value is the customer's choice; the largest shipped level, Solvinden, is 100,000 × 20,000 e.
2. **In `sim`:** `Simulations.check` lists a field larger than its grid can hold as a problem, instead of throwing.
3. **Defence in depth in `client-core`:** one player's file that throws anything while being read is a broken file, logged and named in the menu. The editor's check and aids show a failure in the status line instead of letting it escape the session.
4. **A build rule** (see the table at the end): a seeded test over `Schema`'s numeric fields of the level format. It sets each to `1e20`, `-1e20`, `1e9`, `0` and, as file text, `1e999`. Each must then be refused by the edit or by `Formats.readLevel`, or `LevelCheck.check`, `PhysicsAids.of` and `Simulations.check(MatchSetup)` must return within a time limit. No other exception is allowed, and a failure prints the field, the value and the seed.

### D2 — Defect: documents and Javadoc behind the code, partly in what the gate would freeze

`CLAUDE.md` asks for these in the same commit.

**`moduler.md`:**

- **The `format` row** (`:25`) says `ShipDef` "version 2"; it is 3. It does not name `ProfilesDef`.
- **The `ai` row** (`:27`) does not name `Bots.racer`. This has been open since the language review (N5).
- **The `client-core` row** (`:29`):
  - its `api` list lacks `HomeFiles`;
  - it says nothing of the best times, profiles, settings through the player's files, own levels or the race display (`BestTimes`, `ProfileStore`, `SettingsStore`, `LevelMarks`).
- **The `lab` row** (`:33`) says "Nio scener"; there are eleven (`Lab.java:20-30`).

**`granssnitt.md`:**

- **The `WorldView` row** (`:13`) lacks `gates()`, added by `cb7a52a` without the row.
- **The status of `SimEvent` and `WorldView`** (`:12-13`) is still "utkast till W4", though `0055` freezes both at the W4 gate.

**Javadoc:**

- **`WorldView.gravityAt`** (`sim/.../api/WorldView.java:150-159`) names only bodies and the pull in a fixed direction. The simulation also adds the gravity points and the zones (`Gravity.java:29-34`), and the editor relies on that. This has been open since the editor-core review (N5). It must be right before `WorldView` is frozen again.
- **`FormatVersion`** (`FormatVersion.java:14-27`) describes levels up to version 3, tuning up to 3 and ships up to 2.
- **`HomeFiles`'** class Javadoc (`HomeFiles.java:5-8`) says "best times now, profiles and own levels later". `GameSession.Environment`'s `@param home` (`GameSession.java:31`) says "settings and best times".

### N1 — Note: weapon format 2 now accepts ammunition without a new version

`0055` froze weapon format 2. `0060` lets `ammoCost` be any whole number of rounds, where it had to be 0 (`DataChecks`, commit `3391c9d`), and the shipped `bomb.json` now takes one round, still at version 2. Every file that was valid still means the same, so this widens the format rather than changing it. `0060` should say so in terms of `0055`'s freeze, or the gate's freeze note should.

### N2 — Note: FX_R18.25 holds by discipline, not by the hook

The hook requires a decision note only for `*/api/*.java` (`tools/hooks/pre-commit:22-30`). W5 changed formats outside `api` too, and every such commit carried an ADR; I checked each one. But nothing machine-checks that:

- migrations, `DataChecks` and `JsonCodec`;
- the recording's setup line in `client-core/.../internal/DuelRecording.java`.

Three `api` commits also left `granssnitt.md` alone (D2). This is W4 F3/N7, still open.

**Proposed build rule:** the hook treats `format/src/main/java/**/internal/*`, `FormatVersion.java` and `DuelRecording.java` as format files, and requires `docs/arkitektur/granssnitt.md` beside any `api` change.

### N3 — Note: what the window reviews left open, and no note records

From `arkitektur-editor-window.md` and `-fixes.md`, all still in the code at `e854ee2`:

- **N1:** `EditorModel.failed` passes `CatchBlocks` by its name without logging (`EditorModel.java:771-773`). It also puts `null` into the status line for an exception without a message.
- **N5:**
  - typed text is committed when the field is left, and Escape commits a half-typed value (`PropertyPanel.java:99-113`);
  - the screen is rebuilt for every test play.
- **N6:** the unnamed 1280 × 720 of `EditorModel`.
- **N7:**
  - the wall rule is written twice (`EditorCanvas.java:88-91`, `SceneBuilder.java:231-232`);
  - the gate drawing is a copy (`EditorCanvas.gateLine` `:422`, `GameView.addGates` `:592`).
- **N8:** placing a new orbit is a level rule in `client-core` (`EditorModel.orbitHere` `:724`).
- **N9:** `levels()` lists `banor/` every frame (`:817-836`).
- **N10:** the Javadoc of `goTo`, `showProblem` and `level()` (`EditorSession.java:434-521`) does not say that a stale row is ignored, or that `level()` exists for the tests.

None is a fault seen in use. Each should be fixed, or recorded in `0058`, so that the gate report lists it as open.

### N4 — Note: what the editor-core review left open

- **N4:** the check finds the object a problem is about by parsing message text (`Checks.java:32`, the pattern `^(\w+)\[([^\]]*)\]`). `Simulations.check`'s Javadoc promises only "each naming the offending entry".
- **N2, second half:** the proposed rule confining `java.lang.reflect` to `RecordFields`, `Schema` and `Levels` was not adopted; the field-role half was (`TransformTest:93`).
- **B2:** the physics aids' tuning trick is recorded in `0058` and pinned by `AidsTest`. That is enough until `sim.api` offers a view of gravity.

### N5 — Note: `GameFlow` keeps growing

`GameFlow` was 515 lines at the W4 gate and is 1,092 now. It holds:

- the menus, the setup and the profiles' screens;
- best times and own levels;
- the editor's state and its test play.

`EditorModel` is 1,219. W3 N6 and W4 N9 asked for `GameFlow` to be split before W5. Missions (W7) will add to both. Profiles and own levels are the easiest to take out.

### N6 — Note: two quiet corners of `HomeFiles`

- **`setAside` and a failed move.** `HomeDirectory.setAside` returns the new name even when the move failed (`HomeDirectory.java:80-91`). The menu then says the file was set aside when it was not.
- **`read` and a failed read.** `read` returns an empty array on an I/O error (`:42-44`), so an unreadable file is treated as broken. `HomeFiles.read`'s Javadoc says only "its bytes, or null when there is none".

**Fix:** say both in the interface, or return null from `setAside` when nothing moved. `HomeFiles` is proposed for freezing below, so its contract should be complete.

### N7 — Note: `editor-core` is now under every determinism rule

`editorLogicComputesTheSameEverywhereAndKeepsNoStaticState` (`ArchitectureTest.java:122-129`) runs the same six rules as `simulationFormatBotsAndSessionAreDeterministic`. `moduler.md:11` still says `editor-core` "omfattas inte av reprisens alla regler". Adding `EDITOR_CORE` to `DETERMINISTIC_MODULES` would say the same thing once, and would put it under the test's `@Krav("FX_R18.05")`.

### N8 — Note: the archtest lists of modules are written by hand

The catch-block test fails when a module is added and not listed (`ArchitectureTest.java:350-363`), which is good. But `GAME_MODULES`, `PURE_MODULES`, `DETERMINISTIC_MODULES` and `GAME_CODE` are separate hand lists. A new game module, such as `net` and `server` in W10, is guarded only if someone remembers each list. `CLAUDE.md` asks for exactly that remembering.

**Proposed build rule:** an archtest test that reads the modules from `settings.gradle.kts`. Each must be in exactly one of three named lists (game, tool, gdx), and each game module must be in the rule lists its kind requires.

### N9 — Note: decision notes and the plan

- **The plan's module table.** `docs/genomforandeplan.md:95` still has `client-gdx → client-core, editor-core`; `0058`'s window addendum decided otherwise.
- **ADRs changed after the fact.** The ADR README says a note is not changed afterwards (`docs/adr/README.md`). W5 instead:
  - added addenda to five notes;
  - rewrote `0058`'s status line;
  - withdrew a sentence of `0058`.

  The practice is clear and well recorded, but the README says otherwise. This is W4 N7, still open.

### N10 — Note: the setup line of a recording is not described where the interfaces are

A recording's setup line now begins with the mode, and gives each pilot as `lives:ABILITY:rounds` (`0056`, `0060`). Older lines are read as before.

`granssnitt.md:35` says only "en rad om hur matchen ställs upp igen". Recordings are tied to the program version (`0050`), so compatibility is not at stake. But the line is a file format, written by `client-core` and read back by it, and its grammar is spread over three ADRs. Put it in one place: `DuelRecording`'s Javadoc and the `ReplayHeader` row.

## The earlier W5 architecture reports: fixed or recorded

Only what changed since each report; findings that still hold are in N3 and N4 above.

| Report | Fixed in the code | Recorded, not changed | Still open |
|---|---|---|---|
| `arkitektur-editor-core.md` | **B1:** the check asks `Simulations.check(MatchSetup)` with `PlayData`.<br>**B3:** decided, `EditorSession` in `client-core`.<br>**B4:** committed.<br>**B5:** `strictMathOnly` and `stableIterationOrder`.<br>**N2:** field roles.<br>**N3:** a test against the simulation.<br>**N5:** three of four.<br>**N6, N7, N8:** done. | **B2:** the aids' trick.<br>**N1:** `Checks.failed`.<br>**N9:** the schema is in `editor-core`. | **N4:** messages parsed.<br>**N2:** the reflection rule.<br>**N5:** `WorldView.gravityAt` (D2). |
| `arkitektur-editor-window.md` and `-fixes.md` | **B1, B2, B3** and **B-a** (`save`/`saveAs` removed).<br>**N2:** `implementation`.<br>**N4.**<br>**N-b:** `HomeDirectoryTest:62`.<br>**N-c:** `pointerDragged`/`pointerUp` Javadoc.<br>**N-d:** `GameFlow.failed`, `GameFlow.java:553-556`.<br>**N-e.**<br>**N3:** in part; the session is let go. | **N12:** `game-menu.png` is for `bildgranskare`. | **N1** (the editor's half), **N3** (the package field), **N5, N6, N7, N8, N9, N10:** see N3 above. |
| `arkitekturvakt-sprak.md` | **B1:** `0059` names `0034` and `0055`.<br>**B2:** `renderProbe` takes all of `assets`.<br>**B3:** `help()` and `panelHelp()` give `""` when stopped.<br>**B4:** `Texts.language()` removed.<br>**N1, N2:** described as the code does.<br>**N4:** the lab's Javadoc.<br>**N6:** the rule reads every module but three. | **N7:** `.trasig`. | **N3:** the fallback to Swedish is still decided twice (`GameFlow.java:120-129`, `LabSession.java:158-165`).<br>**N5:** the `ai` row and the `format` row (D2). |

## FX_R18.15: the editor's interface in scene2d with VisUI

**Confirmed by reading the code, not by running it.**

- **`EditorScreen`** (`client-gdx/.../editor/EditorScreen.java`) builds the window as a scene2d `Stage` with VisUI widgets:
  - `VisTable`, `VisTextButton`, `VisLabel`, `VisList`, `VisSelectBox`, `VisSlider`, `VisTextField`, `VisScrollPane`.
- **`PropertyPanel`** is a `VisTable` of VisUI rows: `VisTextField`, `VisCheckBox`, `VisSelectBox`, `Tooltip`.
- **`EditorSkin`** loads VisUI 1.5.9's skin with the game's font.
- **`desktop/Game.java:143-155`** makes the screen while `game.editor()` is not null.
- **Drawing.** The canvas and the overview map are drawn by `DrawListPainter` into the area of a scene2d `Actor`. That is the game's drawing, not interface widgets, and I judge it within the requirement.
- **Evidence.** No test cites FX_R18.15, and `krav.yaml:2336-2341` has it `pågår`. The probe draws `editor.png`, but there is no reference image yet. Evidence would be:
  - that reference image, once `bildgranskare` has judged it;
  - a person's check of the window.

  The status is for `kravrevisor`.

## What the W5 gate should freeze

`0055`'s pattern: frozen once the customer signs. Later waves change a frozen item only by a new version with a migration and an old-version sample, or by what `0034` counts as additions.

**Freeze:**

| Item | What exactly | Later change means |
|---|---|---|
| Level format 5 | **Fields:** every field as at the gate, including `description`, `builder`, `edge`, `drag`, `fuel`, `modes`, `gravityRole`, `minView`, `maxView`, wall `material`, `gravityPoints`, `pads`, `zones`, `gates`.<br>**Value lists:** `EDGES`, `FUELS`, `MODES`, `ROLES`, `PadDef.SERVICES`.<br>**Bounds:** with D1's bounds in place first. | A new value in a list is a change, since an older game would refuse it with the wrong message. W7's zone triggers (`0054`), or any new mode, therefore mean level format 6. |
| Tuning format 5 | The 83 names: the 77 of `0055` and `fuel.engineRate`, `fuel.scarceShare`, `edge.softPush`, `pad.fuelRate`, `pad.repairRate`, `race.respawnPenalty` | Version 6 |
| Ship format 3 | `equipment` by name with mass, `magazines` by weapon | New equipment (W8) means version 4 |
| Records format 1 and profiles format 1 | They live in the player's directory, where an update must not reach them (FX_R19.09); these matter most | Profile progress (W7, `0061`) means profiles format 2 with a migration |
| Weapon format 2 | As `0055` froze it, with `ammoCost` in whole rounds (N1) | — |
| `sim.api` additions of W5 | `MatchSetup` and its modes, `Pilot.rounds`, `ShipStatus`, `RaceStatus`, `Ability.item`, `GatePassed`, `EquipmentChanged`, `DamageCause.ZONE`, `WorldView.race`/`gates`; and `Respawned.spawn` may be −1 (`0054`) | New modes, events and queries are additions |
| `HomeFiles` | Its four signatures, with N6 and D2's Javadoc corrected; the boundary through which every file of the player's passes | — |
| `Simulations.check` contract | After D1: for a level the format accepts, it returns a list and does not throw | — |

**Do not freeze yet:**

- **`editorcore.api` and `EditorSession`.** `0058` says not frozen, and W7 adds goals, events and missions to both the check and the documents.
- **`GameSession` and its `Environment`, and `LabSession`.** They have changed in every wave.
- **`Bot`/`Bots`.** W6 builds the bots.
- **Texts format 1 and its keys.** They are the game's own files, not the player's, and `TextKeysTest` guards them.
- **`InputMapper`, `Action`, `MenuKey`.** The W3 freeze (`0034`) stands in the form `0059` gave it; nothing new.

## Proposed build rules (summary)

| Finding | Rule |
|---|---|
| D1 | `JsonCodec` refuses a non-finite number in any file. A seeded test over `Schema`'s numeric level fields at extreme values must give a refusal or a returned check, within a time limit, and never another exception, printing the field, the value and the seed. |
| D1 | A `client-core` test opens the game with an own level whose width is `1e999`, and another types `1e20` into the editor's width. Both must leave the game running and say what is wrong. |
| N2 | The hook treats format code outside `api` as a format change, and requires `granssnitt.md` beside an `api` change. |
| N7 | `EDITOR_CORE` joins `DETERMINISTIC_MODULES`. |
| N8 | Every module in `settings.gradle.kts` is in exactly one named kind list, and each game module is in every rule list. |
| FX_R18.15 | `editor.png` as a render reference, after `bildgranskare`. |
| N4 | (Carried over from the editor-core review) `java.lang.reflect` only in `RecordFields`, `Schema` and `Levels`; and messages from `Simulations.check` and `LevelChecks` follow the documented `list[key]:` form. |

## What I could not judge

- Whether the editor can be learnt and a level built in a quarter of an hour (the W5 human check).
- Whether the race feels fair.
- Whether the English reads well.

All three need a person. I did not open the window. Every statement above about what the window or the program does after an exception is read from the code, and marked so.
