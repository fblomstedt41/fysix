# Release 1.0: architecture review

Reviewed by the architecture guard (`.claude/agents/arkitekturvakt.md`) on 2026-12-21, in a clean worktree detached at `main` `ed7f0983`. Scope: `git diff 00efd536 ed7f0983`, the release work (streams A to F merged), read against `docs/arkitektur/`, ADRs 0131 to 0136 and `docs/release/1.0/stream-a.md`, `stream-b.md`, `stream-f.md` and `omrevision.md`. I review; no source, test or data file was changed. One fault was planted to check a rule and restored (finding 2); `git status` was clean afterwards.

**Verdict: nothing must be fixed before the release.** Five findings should be fixed (one guard missing from a new code path, one archtest check without a planted fault, a weak log de-duplication, and two documentation gaps). Seven are notes.

## What was run

- `./gradlew :archtest:test --rerun-tasks`: **31 tests, 0 failures, 0 skipped** (`archtest/build/test-results/test/TEST-…ArchitectureTest.xml`).
- One planted fault: `ArchitectureRules.uiLibrariesMissing` checking only VisUI (scene2d removed from its list), then `./gradlew :archtest:test --tests '*ArchitectureTest.theEditor*'`: **both editor tests still passed** (exit 0). Restored.
- Not run: `./gradlew quick`, `check`, `packageCheck` and `releaseZip`. I did not build the package or the zip, and did not run the format or client-core tests myself. Where I name their tests below, I read them and did not run them.

## State per module

| Module | What changed | State |
|---|---|---|
| `format` | Settings format 4 (`SettingsDef.windowSize`, `padButtons`, `SettingsV3ToV4`); Javadoc of `MissionDef` `GRAVITY` | Sound. Version step, migration, v3 example, checks, Javadoc and `granssnitt.md` rows are in place (see "Checked" below). |
| `sim` | Crushing destroys (`World.moveShip`, `World.step`); `Bodies.burning`/`heat`/`inSweepOf`; `LevelRules.motherShips` refusals | Sound. Determinism rules are kept; new members are package-private. |
| `client-core` | `GameSession.demoPanes`, `frame`/`panes` error handling (`GameFlow.fail`), `MenuDemo`, `MissionWords`, pad buttons in `InputMapper`, `LabSession.drawing`, `ScreenLayout` additions, `FlightFiles` names and pruning, `Sound` additions | Findings 1, 3, 4, 5, 7, 9, 10, 11. `MenuDemo` keeps the time and seed rules. |
| `client-gdx` | Editor skin and font at a text size; `LabInterface` reduced to painting `LabSession.drawing`; `ScreenPainter` paints the demo | Thin, and thinner than before: the lab's text layout moved into `client-core`. Finding 8 (unused overloads). |
| `desktop` | `ProgramFiles` (log, recordings folder), `Window.setWindowSize`, `Game.apply` window size, `HomeDirectory.setAside` truthful | Platform plumbing only; the window size is computed in `client-core` (`ScreenLayout.windowSize`). |
| build (`desktop/build.gradle.kts`, `gradle.properties`) | Version 1.0.0 from one property, icon task, licences, `unusedEntries`, `releaseZip` | Findings 6, 12. |
| `archtest` | `platformOnlyThroughLibGdx`, `editorWidgetsFromVisUi`, `uiLibrariesMissing`; five Swedish-literal exemptions | Finding 2. Nothing removed or weakened. |
| `ai`, `session`, `editor-core`, `lab` | Tests; a lab scene | No architectural change. |

## Findings

### 1. Should fix: an error in the demo's panes still ends the program

- **Where:** `client-core/src/main/java/net/force2dev/fysix2/clientcore/api/GameSession.java:252-254` (`demoPanes`), which calls `GameFlow.demoPanes` (`GameFlow.java:862`). That calls `MenuDemo.panes`, which calls `GameMatch.panes`.
- **What:** ADR 0135 catches a `RuntimeException` from `frame` and from `panes` and hands it to `GameFlow.fail` (FX_R19.06). `demoPanes` runs the same `GameMatch.panes` code for the duel behind the main menu, but it has no guard. `ScreenPainter.paint` calls it on every frame the main menu is shown, so an exception there goes up through `client-gdx` and ends the program, on the screen every player sees first. `MenuDemo.frame` is covered, because it runs inside `flow.frame`.
- **Smallest fix:** give `demoPanes` the same guard that `panes` has:
  ```java
  try { return flow.demoPanes(width, height); }
  catch (RuntimeException e) { flow.fail(e); return List.of(); }
  ```
  `fail` → `go(MAIN)` → `stopDemo()` then moves the demo on to the next level. Add a case to `GameLoopErrorTest`, and name `demoPanes` in the `GameSession` row of `granssnitt.md` and in ADR 0135.

### 2. Should fix: `uiLibrariesMissing` has no planted fault for its scene2d check

- **Where:** `archtest/src/test/java/net/force2dev/fysix2/archtest/ArchitectureRules.java:294` and `ArchitectureTest.java:229` (`theEditorRulesCatchAPlantedInterfaceBuiltWithoutVisUi`).
- **What:** The check has two parts: the editor uses VisUI, and the editor uses scene2d. The planted fixture `planted.editor.PlainEditor` uses scene2d and not VisUI, so only the VisUI part is ever shown to fire. I planted the fault: I removed scene2d from the list, and both editor tests still passed. CLAUDE.md requires one planted violation per ban, reported by name.
  - The other new rules do meet that requirement. `platformOnlyThroughLibGdx` has six bans and six planted methods in `planted.gdx.PlatformBypass`. `editorWidgetsFromVisUi` has one ban and one planted method, `makesAPlainLabel`.
- **Smallest fix:**
  - Add a stub `com.kotcrab.vis.ui.widget.VisLabel` in archtest's test sources.
  - Add a fixture package such as `planted.editorvisonly`, with one class that uses only that stub.
  - Assert `uiLibrariesMissing(planted, PLANTED + ".editorvisonly")` equals `List.of("com.badlogic.gdx.scenes.scene2d")`.

### 3. Should fix: `GameFlow.fail` de-duplicates on the message alone and never resets

- **Where:** `client-core/src/main/java/net/force2dev/fysix2/clientcore/internal/GameFlow.java:376-381`, with the field at line 165 and the main-menu notice at line 2537.
- **What:** `what = String.valueOf(error.getMessage())` is compared with the last message, and `loopFailure` is never cleared. Three things follow:
  - Two different errors with the same message are never both logged. Every exception with no message has the same one, `"null"`.
  - The same fault, met again in a later match of the session, is not logged again.
  - An exception with no message shows "Fel: null" on the main menu for the rest of the session.

  The release now has a log file (ADR 0136), and that log is the customer's only way to report a fault, so what reaches it matters.
- **Smallest fix:**
  - Compare and show `error.toString()`, which gives the class and the message.
  - Keep "last logged" apart from the notice, and clear it after the next frame that does not fail, for example in `GameSession.frame` after `flow.frame` returns normally.

  A fault that repeats every frame is then still logged once.

### 4. Should fix: `FlightFiles.KEPT` and pruning are missing from `granssnitt.md`, and ADR 0136 contradicts itself

- **Where:**
  - `docs/arkitektur/granssnitt.md:68` (row `FrameTimer`, `FlightFiles`);
  - `docs/adr/0136-release-1-0-version-icon-licences-log-and-zip.md:69`;
  - the code: `client-core/src/main/java/net/force2dev/fysix2/clientcore/api/FlightFiles.java:28` (`public static final int KEPT = 200`) and lines 132-155 (`keepNewest`).
- **What:**
  - The addendum to ADR 0136 adds a public constant to `clientcore.api` and a new behaviour: the class now deletes files. The interface row names only the team-mode prefixes.
  - ADR 0136's Consequences still say "Nothing clears them", while its addendum says the newest 200 are kept.
- **Smallest fix:**
  - Add one sentence to the row: "since release 1.0 (`0136`, addendum) `KEPT`: only the newest 200 recordings it named are kept, each older one deleted with its `-varden.txt`".
  - Change the Consequences line to point to the addendum.

### 5. Should fix: the scheme for the mission words in English has no decision note

- **Where:**
  - `docs/arkitektur/granssnitt.md:35` (row `TextsDef`, the sentence "Since release 1.0 it also holds the shipped missions'…", which cites no ADR);
  - `client-core/src/main/java/net/force2dev/fysix2/clientcore/internal/MissionWords.java`;
  - `GameMatch.java:57-65,163`;
  - commit `c0449a19`.
- **What:** Stream B defined a contract for `assets/text/names/en.json`. The keys are `missions.<file>.name|briefing|texts.<id>|goals.<id>|summaryWon|summaryLost`, `campaigns.<file>.*` and `levels.<file>.description`, and an id becomes part of a key through `MissionWords.part`, which folds å, ä and ö.
  - Stream B also took an architectural decision: the simulation plays the file's own `MissionDef`, and only the display gets the translated `shownMission`, so that a recording is the same in every language.
  - ADR 0131 (REL.25, REL.26) only records that the work is built. ADR 0133, stream B's own note, has no section on it.
  - The `TextsDef` format itself did not change, so the commit hook did not ask for an ADR. Still, a contract was added to a file that a translator edits.
- **Smallest fix:** add a section 6 to ADR 0133 that states:
  - the key scheme;
  - `part`'s folding, and that collisions within a shipped mission are refused by `MissionsInEnglishTest`;
  - that a mission of the player's own keeps its own words;
  - that the simulation never sees the translated mission.

  Then cite `0133` in the row.

### 6. Note: the release zip's notes are tied to 1.0, against "one place"

- **Where:** `desktop/build.gradle.kts:829,852` (`docs/release/1.0/versionsanteckningar.md`), and `docs/adr/0136…md:67`.
- **What:** ADR 0136 says "a release after 1.0.0 changes `gradle.properties` and nothing else". `releaseZip` would still pack 1.0's release notes into a 1.0.1 zip. `gradle.properties` is otherwise the only source of the version: I found no other hard-coded `1.0.0` in code or build files. jpackage's `--app-version`, the `Info.plist` check, the program version and the zip's name all take `releaseVersion`.
- **Smallest fix:** derive the folder from `releaseVersion` (major.minor), or reword the ADR's sentence.

### 7. Note: pruning also runs in the folder `fysix.flightDir` names, and a pruning error is reported as a failed save

- **Where:** `client-core/src/main/java/net/force2dev/fysix2/clientcore/api/FlightFiles.java:20-23` (class Javadoc), 69 and 95 (`keepNewest()` inside the save's `try`).
- **What:**
  - The Javadoc says the package keeps the newest 200 "in the player's own folder". In fact `keepNewest` runs in any folder, including the repository's `flygningar/` that `./gradlew run` sets. That folder was kept "for the reviewers".
  - An `IOException` while deleting an old file is caught by the save's `catch`, so the log says "kunde inte sparas" about a recording that was written.
- **Smallest fix:**
  - Call `keepNewest` in its own `try`, logging "could not clear old recordings".
  - Either state in the Javadoc and the ADR that pruning applies to every folder, or prune only when no property names one.

### 8. Note: unused overloads (FX_R18.11)

- **Where:**
  - `client-gdx/src/main/java/net/force2dev/fysix2/client/gdx/render/InterfaceFont.java:128`: `standard()` with no size has no caller anywhere, in production or in tests.
  - `client-gdx/src/main/java/net/force2dev/fysix2/client/gdx/editor/EditorSkin.java:29`: `load()` with no size is called only by `RenderProbe` (a test).
- **Smallest fix:** delete `InterfaceFont.standard()`. Make `RenderProbe` call `EditorSkin.load(1.0)` and delete `load()`.

### 9. Note: the 24-value `SettingsDef` constructor silently drops a player's window size and gamepad buttons

- **Where:**
  - `format/src/main/java/net/force2dev/fysix2/format/api/SettingsDef.java` (the secondary constructor);
  - its production callers: `SettingsEditor.java:242,515`, which are wrapped in `keeping(…)` at line 272, and `SettingsStore.java` (`windowOnly`), where the defaults are right.
- **What:** ADR 0133 keeps this constructor so that old code still builds. Every production use must remember `keeping`, or the player's choices are lost without a word. Today all the uses are correct. The guard is a convention.
- **Suggestion:** this can be checked by machine. Add an archtest rule that bans calls to the 24-argument constructor from production classes other than `SettingsStore`. The about 20 test call sites can keep it.

### 10. Note: gamepad button names in the settings are not checked; unknown ones are dropped silently

- **Where:** `format/src/main/java/net/force2dev/fysix2/format/internal/DataChecks.java:826-835` checks only that a value is not blank. `client-core/src/main/java/net/force2dev/fysix2/clientcore/api/InputMapper.java:474` (`ownPadLayout`) leaves out any action or button it does not know.
- **What:** The settings are otherwise read strictly: an unknown field or value is refused, naming the file. Here a mistyped button is ignored. The design is forced, because `format` cannot know `client-core`'s `Action` and `PadControl`, but the difference is not written down.
- **Suggestion:** log one warning in `InputMapper` for a name it drops, and say in `SettingsDef.padButtons`' Javadoc that the names are checked where they are used.

### 11. Note: drawing the main menu starts the demo

- **Where:** `client-core/src/main/java/net/force2dev/fysix2/clientcore/internal/GameFlow.java:2065` (`menuDrawing` sets `menuDrawn`).
- **What:** A query that draws also changes state. ADR 0133 §5 describes this and it is intended, so that the start check's time to the menu is unchanged. It does mean that any caller who only looks at the menu, such as a test or a probe, starts the duel.
- **Suggestion:** none needed now. If the demo ever has to wait on something else, move the flag to an explicit `GameSession.menuShown()` called by the painter.

### 12. Note: the `unusedEntries` package check has no self-check

- **Where:** `desktop/build.gradle.kts:180-184` (`unusedEntries`, `hasNatives`), 289-297 (`missingFromPackage`) and 650-676 (the planted check of native code).
- **What:** `packageCheck` shows that its native-code rule names planted libraries of every other system before it trusts the rule. The new rule, "libGDX's `lsans-15` font must not ship", has no such planted case, so a typo in an entry name would pass in silence.
  - `hasNatives` now also returns true for a jar that carries only an unused entry. Its name no longer says what it does.
- **Smallest fix:**
  - Put the two `lsans-15` entries into the planted jar under a planted app folder, and require `missingFromPackage` to name them.
  - Rename `hasNatives` to `needsTrimming`.

## Checked, no finding

**Settings format 4 (ADR 0133 §2):**
- `FormatVersion.SETTINGS` went from 3 to 4, with Javadoc.
- `SettingsV3ToV4` follows `SettingsV2ToV3` line for line: it adds `windowSize` `1280x720` and four empty maps, and refuses a version 3 file that already names either field. It is registered in `Formats.readSettings`.
- The v3 example `format/src/test/resources/data/v3/settings.json` is byte-identical to `assets/data/settings.json` at `00efd536` (checked with `diff`). The shipped file is version 4.
- `DataChecks` refuses a size not in `WINDOW_SIZES`, a list that is not four long, and a blank button. `JsonCodec.nulls` already refuses null at every depth of `List<Map<String,String>>`.
- The record components, constants, `with…` copies and the secondary constructor all have Javadoc.
- The rows of `FormatVersion` and `SettingsDef` in `granssnitt.md`, and the `format` row of `moduler.md`, name version 4.
- `WindowAndPadSettingsFormatTest` covers the migration, the round trip and the refusals. I read it and did not run it.

**API additions and their documentation.** Each has an ADR and a `granssnitt.md` row that matches the code, except `FlightFiles.KEPT` (finding 4):

| Addition | ADR |
|---|---|
| `GameSession.demoPanes`, and the behaviour of `frame`/`panes` | 0133, 0135 |
| `LabSession.Environment.textScale` with its five-value constructor, and `drawing` | 0133 |
| `ScreenLayout.EDITOR_MOST_SCALE`, `editorScale`, `editorPanelWidth`, `windowSize` | 0133 |
| `EditorSession.textScale` | 0133 |
| `InputMapper.padRebindable`, `padChoosable`, `takePadPress`, `holdPads`, and the layout per player | 0133 |
| `HomeFiles.setAside`'s return value (a frozen interface; the contract change is decided in its ADR) | 0136 |
| `FlightFiles.saveMatch`'s team prefixes | 0134 |
| `Sound`: nine constants; `AudioPort` is unchanged | 0134 |
| `MissionDef` `GRAVITY` Javadoc | 0132 |

**`MenuDemo` (`clientcore.internal`, package-private):**
- It takes its time from the caller (`frame(seconds, …)`). It reads no clock and uses no `Random`.
- Its matches are seeded as every match is, with `MatchSetup` seed `0L` and bots seeded by slot.
- Its `InputMapper` gets no key.
- Its events never reach `audio`, and its recording is never handed to `environment.recordings()`.
- It reaches the simulation only through `GameMatch` and `Match`, that is, through `TickInput`.

**`MissionWords` and `GameMatch.shownMission`:** the simulation is given `mission`, the file's own (`GameMatch.java:252`), and only the picture and the menus get `shownMission`. Recordings stay the same in every language.

**Simulation (stream A):**
- Every new calculation uses `StrictMath`. There are no hash collections, no non-final statics, no threads and no streams except one sequential `noneMatch` in `LevelRules.overlaps`.
- `inSweepOf`'s loop is bounded by `depth >= count`.
- `World.step`'s crushed-object loop runs from the last index down over `FreeBodies.remove`, which swaps with the last element, so it is safe. Resets and team modes remove crushed objects first (`Resets.lost`, `TeamPlay`, `Mission.isLost`), and an object put back starts with `crushed[count] = false`.
- The crushed state is in the state hash, as before.
- New members are package-private in `sim.internal`.
- `BodyState.heat` now changes with the strength, as ADR 0132 decides. Its `star()` follows `heat > 0`.

**Errors in the game loop:** `GameSession.frame` and `panes` catch `RuntimeException` and leave an `Error` uncaught, as ADR 0135 decides. `DesktopLauncher.main` logs what reaches it.

**Thin adapters:**
- The flight lab's text layout moved from `client-gdx`'s `LabInterface` into `LabSession.drawing`, which is an improvement.
- The window's size is computed by `ScreenLayout.windowSize`, and `desktop` only applies it.
- `ScreenPainter` paints whatever `demoPanes` returns.
- `ProgramFiles` (a JUL `FileHandler` on the root logger, plus the recordings folder) is platform plumbing with no game rule in it.

**Build:**
- `version=1.0.0` in `gradle.properties` is the one source. The program version is `<release>+<commit>`, from `git describe --exclude=*`, and jpackage's `--app-version` is `releaseVersion`.
- `packageCheck` requires `CFBundleShortVersionString`, the drawn icon byte for byte, every file in `desktop/licenses`, the runtime's `legal/java.base/LICENSE`, and the log naming the version.
- `requiredLicences` is listed from the folder, so a licence added there is required at once.
- No module's dependencies changed: the only build file changed is `desktop/build.gradle.kts`, and its `dependencies` block did not change. So `allowedModuleDependencies` needs no change. `moduler.md` was updated for the new contents of `format` and `client-core`.

**`archtest`:**
- No rule was removed or weakened: the diff of `archtest` removes no line, it only adds.
- The five new exemptions in `SwedishLiterals` are file-name prefixes (`strid-`, `flagga-`, `samlarkamp-`, `boll-`, `zon-`), each with a reason.
- ArchUnit 1.5.1 fails a rule that matches no classes (`failOnEmptyShould`), so the two rules over the libGDX modules cannot pass because `client-gdx` or `desktop` classes are missing.

## Handled in the fix round

Stream H, 2026-12-21, on `main` `79bd1e79`. Each finding with what was done, or why it is left.

| # | Finding | What was done |
|---|---|---|
| 1 | `demoPanes` unguarded | Guarded as `panes` is: an error goes to `GameFlow.fail` and no panes are returned. A failed menu duel is not started again in the session, for it would fail again each time it starts. `GameLoopErrorTest.anErrorWhileTheMenusDuelIsDrawnIsLoggedOnceAndTheMainMenuGoesOnWithoutTheDuel`; ADR 0135, addendum; the `GameSession` row of `granssnitt.md`. |
| 2 | No planted fault for scene2d in `uiLibrariesMissing` | `planted.visonlyeditor.VisOnlyEditor` uses a stub VisUI label (`com.kotcrab.vis.ui.widget.VisLabel`) and no scene2d; `ArchitectureTest.theEditorRulesCatchAPlantedInterfaceBuiltWithoutScene2d` requires `com.badlogic.gdx.scenes.scene2d` reported missing, and fails with scene2d dropped from the rule's list. The package is not named `editor…`, because the rule takes its root by prefix. ADR 0135, addendum. |
| 3 | `fail` de-duplicates on the message, never resets | Compared by `toString()`; the menu shows the message, or the class when there is none, never "null"; "last logged" is cleared after a frame that goes through (`GameFlow.wentThrough`). `GameLoopErrorTest.anErrorWithoutAMessageIsNamedByItsClassAndLoggedAgainWhenItComesBackLater`; ADR 0135, addendum. |
| 4 | `FlightFiles.KEPT` missing from `granssnitt.md`; ADR 0136 contradicts itself | The `FlightFiles` row names `KEPT` and the pruning; ADR 0136's Consequences point to the addendum instead of "Nothing clears them". |
| 5 | Mission words without a decision note | ADR 0133 §6: the keys, `MissionWords.part`'s folding and its collisions, a player's own words, and that the simulation plays the untranslated mission. The `TextsDef` row cites `0133` §6. |
| 6 | Release notes tied to 1.0 | `releaseZip` takes the folder from the version's major and minor number (`releaseNotes`); ADR 0136, second addendum, says a new minor version writes its notes there. |
| 7 | Pruning in every folder; a pruning error reported as a failed save | Pruning runs after the save is logged, in its own step, and a failed deletion is logged as "Gamla inspelningar kunde inte tas bort i …". The Javadoc and ADR 0136 say pruning holds in every folder a saver is given. `MatchFilesTest.aRecordingThatCannotBeClearedAwayIsLoggedAsThatAndTheNewOneAsSaved`. |
| 8 | Unused overloads | `InterfaceFont.standard()` removed: nothing called it. `EditorSkin.load()` is kept: `RenderProbe` uses it. |
| 9 | The 24-value `SettingsDef` constructor | Left. The `keeping(…)` wrapper is the guard, every production use has it today, and an archtest rule is not worth its cost now. |
| 10 | Pad button names unchecked | `InputMapper` logs a warning for an action or button name it does not know, and still leaves it out. `PadButtonsTest.aButtonOrActionTheGameDoesNotKnowIsLeftOutWithAWarningInTheLog`; ADR 0133 §4. |
| 11 | Drawing the main menu starts the demo | Left, as designed: ADR 0133 §5. |
| 12 | `unusedEntries` has no self-check | `packageCheck` first plants a jar with the two `lsans-15` entries and a font of another name, and fails unless the rule names the two alone; it failed with a misspelt entry planted in the set. `hasNatives` renamed `needsTrimming`. ADR 0136, second addendum. |
