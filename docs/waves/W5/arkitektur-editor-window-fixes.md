# Follow-up architecture review: commit 3723aed

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02.

- **Scope:** `git diff 72de763 3723aed` in the worktree `agent-a02cc02096b185723`. HEAD is 3723aed and the tree is clean.
- **Measured against:** my earlier report, `docs/waves/W5/arkitektur-editor-window.md` (B1–B3, N1–N12), ADR 0057, ADR 0058 (with its new addendum), ADR 0059, `docs/arkitektur/granssnitt.md`, `docs/arkitektur/moduler.md`, and the root `build.gradle.kts`.
- **Read only.** As instructed, I did not run Gradle; a `check` is running in that worktree. I changed no file in the repository.

Severities: **Hinder** (the gate may not be passed), **Brist** (fix in this wave), **Notering** (a note).

## Verdict

- **No Hinder.**
- **All three Brister are fixed** in the code: B1, B2 and B3. Each fix to an `api` package comes with ADR 0058's addendum and a `granssnitt.md` row in the same commit (FX_R18.25).
- **N2 is fixed**, so `client-gdx` and `desktop` no longer compile against `editor-core`.
- **N4 and N11 are fixed. N1, N3, N7, N8 and N10 are partly fixed. N5, N6 and N9 are untouched.**
- **No rule was switched off or weakened.** `git diff --stat 72de763 3723aed -- archtest build-logic tools settings.gradle.kts build.gradle.kts gradle` is empty.
- **The commit brings one new Brist:** `LevelDocument.save()` and `saveAs()` now have no caller in production code, and they keep the "mark saved before writing" pattern that B2 was about.
- **It also brings four new Noteringar.**

## Earlier findings: fixed or not

| Finding | Status | Where |
|---|---|---|
| **B1** release without a press clicks | **Fixed** | Session: `EditorPointer.java:44` (`pressed`), set at `:66`, checked at `:141` (drag) and `:157` (release), cleared at `:160` and in `cancel()` at `:296`. Window: `EditorScreen.java:80` (`pressing`), set only on a canvas press `:231`, checked at `:238`/`:248`; an overview click (`:224-227`) does not set it. Test: `EditorDetailTest.aReleaseOrADragWithoutAPressOnTheCanvasDoesNothing` (`EditorDetailTest.java:55-72`) does overview click, then drag and release with the Body tool, then a release with the Test tool. Read against the old code: on a fresh session `moved` is false, so the old code would have placed a body and asked for a test play. The test would therefore have failed before the fix. One sub-point of my fix is not done: the `api` Javadoc (see N10/new N-c). |
| **B2** failed save told as saved | **Fixed** (logic). The desktop adapter's half is untested (new N-b) | `HomeFiles.java:28` returns `boolean`, and the Javadoc says a file not written is left as it was and the program logs why. `HomeDirectory.java:49-61` returns `true` after the move and `false` in the `catch`, after logging at ERROR. `EditorModel.write` (`EditorModel.java:902-920`) does `document.file(path)`, then `home.write`, and calls `document.saved(path)` only on `true`. Otherwise the status reads `editor.cannotWrite`. `LevelDocument.file` `:302`, `saved` `:314`. `MemoryHome.refused` simulates a full disk. Test: `EditorDetailTest.ctrlSSavesOnesOwnLevelAndAFileThatCannotBeWrittenLeavesItUnsaved` (`:74-97`) checks the status text, that the title keeps "(ändrad)", and that Escape warns. `RenderProbe.java:467-469` returns `false`, which is honest since it stores nothing. `TextWalkTest` (`:439-441`) walks the new text. Both `en.json` and `sv.json` have `editor.cannotWrite`. |
| **B3** `GameFlow.testPlaying()` unused | **Fixed** | Removed. `git grep testPlaying 3723aed` finds nothing. |
| **N1** `failed(...)` passes `CatchBlocks` by name without logging | **Partly fixed** | Done: `GameFlow.failed` (`GameFlow.java:479-482`) now logs at WARNING with the exception, and guards a null message (`String.valueOf`). Open: `EditorModel.failed` (`EditorModel.java:769-771`) still only formats a status line. The proposed `CatchBlocks` rule (a `fail`/`failed` must log, or be listed with a reason) was not adopted, so the rule still trusts the name. The catch at `GameFlow.java:470` is still wider than the refusal (`IllegalArgumentException` from `Texts.format` included), but it is no longer silent. See also new N-d. |
| **N2** `client-gdx` compiles against `editor-core` | **Fixed** | `client-core/build.gradle.kts:8` has `implementation(project(":editor-core"))`. `client-gdx/build.gradle.kts:7` is `api(project(":client-core"))`, so `editor-core` is no longer on the compile classpath of `client-gdx` or `desktop`, main or test. `git grep editorcore` in `clientcore/api`, `client-gdx` and `desktop` finds nothing. `client-core`'s own tests (`EditorDetailTest` imports `editorcore.api`) still compile, since `testImplementation` extends `implementation`. The root `soundRuntime(project(":client-core"))` takes the runtime classpath, which still carries `editor-core`. `allowedModuleDependencies` (`build.gradle.kts:95`) is unchanged and still right. `moduler.md:35` (`client-gdx` row) now says `editor-core` is there only at run time. Not compiled by me. The class files under `client-gdx/build` are dated 01:39, eight minutes before the commit, and `javap` shows the new `PropertyPanel` (package-private) and `HomeFiles.write → boolean`. That points to a compile with these sources; I did not confirm it with Gradle. |
| **N3** `GameSession.editor()` keeps the last editor | **Partly fixed** | Done: `GameSession.java:187` clears the field when `flow.editor()` is null. `desktop/Game.java:143` calls `game.editor()` every frame, so the model goes as soon as the editor is left. It is also let go for each test play; that costs nothing, since `GameFlow` keeps the model and a new thin `EditorSession` is made on return. Open: `EditorSession.model` is still package-visible (`EditorSession.java:165`). |
| **N4** test play's null recorder | **Fixed** | `GameMatch.java:196-198` throws `IllegalStateException` beside the field instead of an NPE far away. |
| **N5** editing decisions in `client-gdx`; screen rebuilt per test play | **Open** | `PropertyPanel` commit-on-leave and Escape commit unchanged; `desktop/Game.java` unchanged; the search text still lives only in the field. |
| **N6** window constants | **Open** | `EditorModel.java:139-140` (1280, 720) and `EditorHand.java:25` (`0.9`) unchanged. |
| **N7** canvas copies the game's drawing | **Partly fixed** | Done: `SceneBuilder.addSpringDots` is now package-visible and shared (`SceneBuilder.java:318`, `EditorCanvas.java:91-93`). The scale is `Camera.screenScale(h)` in both (`EditorCanvas.java:52`, `SceneBuilder.java:106`). Test `aBouncyWallIsDottedAndAHurtfulOneRedAsTheGameDrawsThem` (`EditorDetailTest.java:301-321`). Open: the wall rule (`damage() > 1` red, `bounce() > 1` dotted) is still written twice (`EditorCanvas.java:88-93`, `SceneBuilder.java:229-234`). The gate drawing is still a copy (`EditorCanvas.gateLine` `:408-436` against `GameView.addGates` `:572-618`). One shared `addWall`/`addGate` would end both. |
| **N8** `orbitHere` with `Math` in `client-core` | **Partly fixed** | Done: `StrictMath` (`EditorModel.java:725-730`), so the saved value is the same on every platform. Open: the rule for placing an orbit still lives in `client-core`, not `editor-core`, so the editor's level rules are in two modules. |
| **N9** per-frame work | **Open** | `levels()` still lists `banor/` on every call (`EditorModel.java:815-836`). `reading()` still predicts afresh on every call (`:1127-1140`). |
| **N10** `api` Javadoc leaves behaviour to the implementation | **Partly fixed** | Done: the `canvas(w, h)` Javadoc now says the size is what the mouse is read against, and that the first call fits the level. `goTo` and `showProblem` now both ignore a row out of range (`EditorModel.java:1036`, `:1082`). `PropertyPanel` and its constructor and `refresh()` are package-private (`PropertyPanel.java:26`). Open: the `pointerDragged`/`pointerUp` Javadoc (`EditorSession.java:269-288`) does not say that they do nothing without a `pointerDown` (new N-c). `goTo`/`showProblem` (`:429-454`) do not say a stale row is ignored. `level()` (`:511-518`) does not say it exists for tests. |
| **N11** documents and history | **Fixed**, with one small leftover (new N-e) | ADR 0058 status line (`docs/adr/0058-the-editors-logic.md:3`) now names `EditorSession`, `PlayData.players` and `HomeFiles.write`. The `granssnitt.md` row for `LevelCheck`/`Problem`/`PlayData` now says "så många Fighters som spelet tar emot (`PlayData.players`)". The VisUI history note needed no fix. |
| **N12** outside my remit | **Partly** | `FX_R11.17` is now `pågår` (`krav.yaml`). `game-menu.png` has still not been made again: the last change is in `dc3eca1` (2026-11-30), and ADR 0058 line 115 says it must be. That is for `bildgranskare`. |

## New findings

### New B-a — Brist: `LevelDocument.save()` and `saveAs()` have no production caller, and keep the pattern B2 was

- **What:** after this commit, the only production caller of the save path is `EditorModel.write` (`EditorModel.java:904`, `:909`), which uses `file` and `saved`. `git grep "\.saveAs(\|\.save()" 3723aed` finds `save()` (`LevelDocument.java:272`) and `saveAs()` (`:288`) only in `editor-core` tests: `DocumentTest`, `CommandsTest`, `MirrorTest` and `SchemaTest`. The new Javadoc of `saveAs` justifies it as "for a program that cannot fail to write"; there is no such program in the project. `testLevel` writes with `Formats.writeLevel` directly (`EditorModel.java:975`).
- **Why it matters:**
  - FX_R18.11 says "Projektet får inte innehålla … kod som inte används", and `CLAUDE.md` says "Inget i förväg". The earlier review graded the unused `testPlaying()` a Brist on this ground.
  - These two methods differ from the test-only `EditorSession.level()` (N10, a Notering) because they are the B2 trap kept open. They mark the level saved before the program has written anything. The next caller in `client-core` or a later editor may pick `saveAs`, since the name invites it, and bring B2 back.
- **Fix:**
  - Remove `save()` and `saveAs()` from `editorcore.api`, and let the editor-core tests use `file(name)`, then `saved(name)` where they test the saved state.
  - Change the `granssnitt.md` row ("Spara ger filens byte; `file` och `saved` delar det i två") and the addendum line "`save` and `saveAs` are the two together, as before".
  - If the customer prefers to keep them as convenience, say so in ADR 0058. The finding is then a Notering, but the Javadoc should warn that they mark the level saved before anything is written.

### New N-b — Notering: the desktop's half of `HomeFiles.write → boolean` is untested

- **What:** `HomeDirectory.write` returns `true` or `false` (`HomeDirectory.java:56`, `:59`). `HomeDirectoryTest` calls `write` seven times (`HomeDirectoryTest.java:28`, `:35`, `:46`, `:48`, `:60-62`) and never looks at the result. No test makes a write fail. The B2 logic is shown with `MemoryHome.refused`, a stand-in.
- **Why it matters:** B2 was born in exactly this adapter, which swallowed its failure. The new contract ("return whether the file was written") is shown for the stand-in and only read, not run, for the real program. The code is two lines and reads right; this is a gap in evidence, not a seen fault.
- **Proposal:** a deterministic test that needs no file permissions:
  - put a file named `banor` in the temp root;
  - `write("banor/x.json", …)` must then return `false`, because `createDirectories` fails;
  - `read` must give null, and there must be no `.ny` file;
  - the existing calls should `assertTrue` the result.

### New N-c — Notering: the gesture contract of B1 is in the ADR, not in the `api`'s Javadoc

- **What:** ADR 0058's addendum says "`EditorSession.pointerDragged` and `pointerUp` now do nothing without a `pointerDown` first". The Javadoc at `EditorSession.java:269-288` still says only "The mouse moved on the canvas with a button held" and "A mouse button let go on the canvas". My B1 fix asked for that sentence in `pointerUp`'s Javadoc.
- **Why it matters:** the window and its tests rely on this contract. A reader of the `api` cannot learn it without reading `EditorPointer`, which goes against the instruction that public interfaces be understandable without the implementation.
- **Fix:** one sentence each in `pointerDragged` and `pointerUp`. While there, add to `goTo` and `showProblem` that a row no longer in the list is ignored (N10).

### New N-d — Notering: a test play refused by an exception without a message shows "null" to the player

- **What:** `GameFlow.java:481`: `editor.testRefused(List.of(String.valueOf(e.getMessage())))`. The NPE inside the handler is gone, but the status line would then read "Provspelet kan inte börja: null".
- **Why it matters:** this is small, and the exception is now logged (`:480`), so nothing is lost. But "null" is not a reason the player can act on.
- **Fix:** fall back to a text from `assets/text` (or to the exception's simple name) when there is no message, as `LabSession.fail` does.

### New N-e — Notering: two document leftovers

- **`moduler.md:30`** (`editor-core` row) still says the check judges "med Fightern under varje regeluppsättning". That is the same stale phrase this commit fixed in `granssnitt.md:30`. It should say the check seats as many Fighters as the game takes (`PlayData.players`).
- **ADR 0058's new status line** (`:3`) lists what the addenda add to other modules' interfaces, but not `GameSession.editor()`. That method is new in `clientcore.api` (`granssnitt.md`, `GameSession` row: "`GameSession.editor()` ny i W5 (`0058`)").

## Checked and found sound (no finding)

- **FX_R18.25:** the commit changes `clientcore.api` (`HomeFiles.write`, the `EditorSession` Javadoc, the body of `GameSession.editor()`) and `editorcore.api` (`LevelDocument.file`, `saved`). It changes `docs/adr/0058-the-editors-logic.md` and the `granssnitt.md` rows for `LevelDocument` and `HomeFiles` in the same commit. No file format changed: `assets/text` gains a key, not a format version.
- **ADR 0057 and `HomeFiles`:** 0057 describes `write(name, bytes)` without a result. The change is recorded in 0058's addendum, and the `granssnitt.md` row points to both. That is how this project records later changes (compare 0059 on `InputMapper`), so I count it as no fault.
- **Other callers of `HomeFiles.write` ignore the result:** `BestTimes.java:140` and `SettingsStore.java:73`. That matches ADR 0057, where a failed write of settings or best times is only logged by the program. It also matches my earlier judgement that these can live with it.
- **Press tracked twice, in the screen and in the session:** the screen's `pressing` is input routing (which processor owns a gesture). That is a thin adapter's job, not a game rule.
  - Together, the two guards also cover a path the session alone would not: a press whose release never reaches the session because the screen was disposed in between. The new screen starts with `pressing = false`.
  - I traced the chorded cases by reading the code: the main button on the canvas, then the other button on the overview or the canvas. None places an object or starts a test play. `up` with `drag == NONE` clicks only for button 0, and the second `down` restarts the gesture.
- **The ADR addendum's claims** match the code, each item checked: release/drag guard, `file`/`saved`, `implementation`, logging of a refused test play, session let go, recording guard, dotted walls, `StrictMath`, stale rows ignored.
- **Logging:** the new log line in `GameFlow` is Swedish. That matches ADR 0059 ("The log is not translated").
- **Path safety of save as own:** `saveAsOwn` strips every character but letters, digits, `_` and `-` (`EditorModel.java:887-896`), so the name typed cannot leave `banor/`.

## Not checked

- I ran no Gradle task: no `quick`, no `check`, no tests. Whether the tests pass, and whether `client-gdx` and `desktop` compile with `implementation` scope, is for the running `check` to show. The class-file dates and `javap` only point that way.
- I did not open the window. What the screen does is read from `EditorScreen` and from libGDX's `Stage` as in my earlier report.
- `game-menu.png` and the render tests: not run; for `bildgranskare`.
