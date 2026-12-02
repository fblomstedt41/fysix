# W5 architecture review: the editor's window

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Scope: `main..HEAD` on branch `worktree-agent-a02cc02096b185723`, which is three commits on top of the merge base `ae56872`:

- `16437dc` fix(editor-core): judge a level with four Fighters;
- `98b5c10` feat(client): trial of the editor;
- `72de763` feat(client): the editor's window.

`main` has moved on by four commits since `ae56872`, so I reviewed `git diff ae56872 HEAD`, not `git diff main HEAD`. The second would show `main`'s profile work as deletions. This report changes nothing else.

Severities: **Hinder** (the gate may not be passed), **Brist** (to be fixed in this wave), **Notering** (a note).

## Verdict

No Hinder. The customer's placement decision (`docs/adr/0058`, both window addenda) holds:

- The window's logic is in `client-core`: `EditorSession` in `clientcore.api`, with `EditorModel`, `EditorPointer`, `EditorCanvas`, `PropertyRows` and `EditorTexts` in `internal`.
- `client-gdx` does layout, widgets and painting. It touches nothing but `clientcore.api` (`EditorSession`, `DrawList`, `FrameContext`).
- `client-core` reaches `editor-core` only through `editorcore.api`.
- Every change to an `api` package came with ADR 0058 in the same commit.
- No rule was switched off or weakened.

Three Brister should be fixed in W5:

- **B1:** a mouse button let go without a press on the canvas still acts. A click on the overview map places an object or asks for a test play. The session places it; the screen sets it off.
- **B2:** a save that fails is reported as a success, and the level is marked as saved.
- **B3:** `GameFlow.testPlaying()` is public and nothing calls it (FX_R18.11).

## What I checked

Checked (run, read or seen myself):

- **`./gradlew quick`:** BUILD SUCCESSFUL. Every task was up to date from an earlier build of the same inputs. `kravCheck`: 409 requirements, 121 done, 203 cited by tests.
- **Tests rerun on this tree:** `./gradlew :client-core:test --rerun :archtest:test --rerun :editor-core:test --rerun`, so that I saw them run here. client-core: 233 tests, 0 failures. archtest: 27 tests, 0 failures. editor-core: 64 tests, 0 failures. `EditorWindowTest` and `EditorSessionTest` ran in 0.03–0.21 s per test.
- **No rule weakened:**
  - `git diff --stat ae56872 HEAD -- build-logic tools archtest settings.gradle.kts` is empty, so `ArchitectureRules`, `CatchBlocks`, the planted faults and the hooks are unchanged.
  - The changed tests add no `@Disabled`, `@Tag` or assumption.
  - The added main code has no `System.out`, `System.err`, `printStackTrace`, `Thread`, clock, `Random`, `HashMap` or `HashSet`. Its maps are `LinkedHashMap` and `EnumMap`.
- **FX_R18.25, per commit:**
  - `16437dc` changes `editorcore.api` (`PlayData`, `LevelCheck`);
  - `98b5c10` changes `clientcore.api` (`EditorSession` is new, `GameSession.editor()` is new);
  - `72de763` changes both (`EditorSession`, `GameSession`, `LevelDocument.symmetry()`).

  Each of the three also changes `docs/adr/0058-the-editors-logic.md`. `98b5c10` and `72de763` also change `granssnitt.md`; `16437dc` does not (N11).
- **Dependency table and docs agree:** `allowedModuleDependencies` has `:client-core → {session, editor-core}`, and `moduler.md` says the same in its row and its graph.
- **Read in full:**
  - in client-core: `EditorSession`, `EditorModel`, `EditorPointer`, `EditorCanvas`, `PropertyRows`, and the head and tail of `EditorTexts`;
  - the diffs of `GameSession`, `GameFlow`, `GameMatch`, `GameData` and `LevelMarks`;
  - in client-gdx: `EditorScreen`, `PropertyPanel`, `EditorSkin` and `package-info`;
  - the diffs of desktop `Game`, `RenderProbe`, the build files, `libs.versions.toml`, the editor-core main diff, `defaults.json`, `flyglabb.json`, `moduler.md`, `granssnitt.md` and ADR 0058.
- **Read for context:**
  - `CatchBlocks`, `ArchitectureRules` and `ArchitectureTest`;
  - `HomeFiles`, `HomeDirectory.write/list`, `LevelDocument.save/saveAs/objects/idOf`, `Simulations.check`/`create`, `Texts.format`;
  - `LabSession.fail`, `AudioDirector.failed`, `Checks.failed`;
  - `SceneBuilder` (walls), `GameView.addGates`;
  - `EditorWindowTest` (the test-play test), `EditorHand`, `GameSessionTest.Game`;
  - ADR 0059 on English messages; FX_R01.07, FX_R11.*, FX_R18.10, FX_R18.11 and FX_R18.25 in `krav.yaml`; chapter 11 and chapter 21 of `kravspecifikation.md`.
- **libGDX's `Stage`** (`gdx-1.14.2-sources.jar`, `Stage.java` lines 298–339): `touchDragged` and `touchUp` return `false` when no actor holds touch focus. That is the path B1 takes.
- **Greps:**
  - every `EditorSession` method has a caller in `client-gdx` or `desktop`, except `level()`, which only tests call;
  - `GameFlow.testPlaying()` has no caller anywhere (`git grep`);
  - no `editorcore` import in `client-gdx` or `desktop`;
  - no `editorcore.internal` import anywhere outside editor-core;
  - `clientcore.api` names no `editorcore` type.
- **A probe of my own, outside the repository** (in the session's scratchpad, compiled against the built classes and the test classes, assets from this tree). It does three things:
  - drives `EditorSession` as `EditorScreen` would after a click on the overview map (B1);
  - opens the editor with a `HomeFiles` whose `write` fails the way `HomeDirectory.write` does: it logs and throws nothing (B2);
  - times what `EditorScreen.refresh` and `render` ask of the session per frame, on every shipped level (N9).

Not checked, or only assumed (each finding says so where it matters):

- **The window itself.** I did not open it, click it or look at it. What happens on screen is reasoned from the code and from libGDX's source.
- **`./gradlew check`**, the render tests and `renderProbe`. In particular I did not check whether `game-menu.png` still matches. ADR 0058 says it must be made again, and this range has no new reference image.
- **How the window feels to use** (handles, hit distances, keys). That is for a person.
- **The time to rebuild `EditorScreen` after a test play.** It was not measured (N5).
- **The frame timings in N9.** They were taken on a machine under heavy load (load average 15–40), and are indicative only.

## State per module

| Module | State |
|---|---|
| `client-core` | Pure. Now depends on `editor-core` (`api` scope; see N2). `EditorSession` in `api` is a thin delegate over `internal.EditorModel`. The model holds the document, the selection, the tool and the view; `EditorPointer` handles the mouse and `EditorCanvas` the picture. Every level change is an `editorcore.api.Edit` through `LevelDocument.apply`. `GameFlow` has an `EDITOR` state and a test play: one pilot, no recorder, no best time. It reads the player's own levels again after a save. `GameData` reads `data/editor/defaults.json` and gives `PlayData` with four seats. Under the client's archtest rules (no clock, seeded randomness, no threads, no mutable static state); `Math` is allowed. |
| `editor-core` | `PlayData.players` (four seats in the check); `LevelDocument.symmetry()` is back. Still pure, under the archtest rules ADR 0058 lists. |
| `client-gdx` | New package `editor`: `EditorScreen`, `PropertyPanel`, `EditorSkin`. VisUI 1.5.9 is an `implementation` dependency of this module only. The canvas goes through `DrawListPainter`. It imports only `clientcore.api` types (`EditorSession`, `DrawList`, `FrameContext`). It holds no level logic, apart from B1 and the points in N5. |
| `desktop` | `Game` shows `EditorScreen` while `game.editor()` is non-null. It swaps the input processor and disposes the screen when the editor is left, and also for every test play (N5). |
| Data | `defaults.json`: a new level has four start points. `flyglabb.json`: two more start points. Both are recorded in ADR 0058. |
| `archtest`, `build-logic`, hooks | Unchanged in the range. |

## The six points I was asked to judge

1. **Decisions left in `client-gdx`.** Nearly none. The screen computes canvas coordinates, list selections and button labels, and the session decides the rest. Two exceptions:
   - The screen decides which presses reach the session but not which releases do, and the session acts on a release it never saw pressed (**B1**).
   - When typed text becomes an edit (Enter, or leaving the field, Escape included), and where the search text lives, are the screen's (**N5**).
2. **`failed(...)` putting errors in the status line.** Fair in substance for the errors expected there:
   - an edit refused;
   - a file that cannot be read or saved;
   - aids that cannot be made;
   - a test play the simulation refuses.

   The player reads each of these. But `archtest`'s rule accepts the name `failed` on the stated premise that such a method logs, and these do not. `GameFlow`'s catch is also wider than the refusal it is for, and would throw on an exception without a message (**N1**, with a rule proposal).
3. **Window constants in code.** Fair. FX_R01.07 asks for values that shape the game's feel to be in data. The grid, the step of angle, the hit distance and the zoom step shape the editor's handling, and no requirement or chapter 21 value names them (**N6**).
4. **The test-play path.** Sound:
   - Nothing records a test play or keeps a best time.
   - The round trip through `Formats.writeLevel` and `LevelDocument.open` plays the level as its file would hold it, through the format's own check, without building a `LevelDef` by hand.

   Two latent points and one side effect are in **N4**.
5. **`GameSession.editor()` caching per model.** Sound, and needed for a stable `EditorSession` per visit. It keeps the last model alive after the editor is left. The package-visible field can be avoided (**N3**).
6. **`client-core` reaching `editor-core` only through its `api`.** Checked: yes. Nothing outside `editor-core` imports `editorcore.internal`, and `clientcore.api` exposes no `editorcore` type. Because the dependency is `api(...)`, though, `client-gdx` and `desktop` compile against `editor-core` and could make an `Edit` themselves. A one-word change makes the boundary a compiler fact (**N2**).

## Findings

### B1 — Brist: a button let go without a press on the canvas still clicks; the overview map places objects and starts test plays

- **What:** `EditorScreen.touchDown` (`client-gdx/.../editor/EditorScreen.java:218-230`) sends a press on the overview map to `overviewClicked` and drops a press off the canvas. It does not call `pointerDown` in either case. `touchDragged` and `touchUp` (`:233-244`) pass every drag and release on to `pointerDragged` and `pointerUp` unconditionally. libGDX's `Stage` returns `false` from both when no actor has touch focus, which is the case for the canvas actor, labels and gaps, so the adapter always gets them. In the session, `EditorPointer.up` (`client-core/.../internal/EditorPointer.java:148-183`) treats `drag == NONE`, button 0 and `!moved` as a click. `moved` is whatever the previous press left (`:66`). So the click lands at the release point with the tool in hand: a place tool places, Wall or Zone adds a corner, Test asks for a test play.
- **Evidence:** the probe ran the session exactly as the screen would. It took the Body tool, made one normal click, then called `overviewClicked(0.1, 0.1)` and `pointerUp(50, 50, 0)` with no press. The level's bodies went 0 → 1 → **2**. With the Test tool, the same pair asked for a test play. The status line then read "Provspelet kan inte börja: the match on 'New level' cannot be played: spawns[0]: outside the playing field". The session side is shown by running it. The screen side is read from `EditorScreen` and libGDX's `Stage.java`, not seen in a window.
- **Why it matters:**
  - Clicking the overview map, or a label or gap of the window, with a place tool in hand edits the level where the player did not click. The edit can be undone, but the player may not notice it.
  - The pairing of press and release is a decision about editing. Today it is half in `client-gdx` (presses filtered) and half in `client-core` (releases trusted). No test covers a release without a press, because `EditorHand` always sends pairs.
- **Fix:** the session owns the gesture.
  - `EditorPointer` remembers whether it accepted a press. `pointerUp` and `pointerDragged` do nothing without one.
  - `EditorSession.pointerUp`'s Javadoc says so.
  - A test in `EditorWindowTest`: "a release without a press on the canvas changes nothing". It should cover the overview's case: `overviewClicked` followed by `pointerUp` with a place tool and with the test tool.

  The screen then needs no filter of its own beyond "is this point on the canvas".

### B2 — Brist: a save that fails is told as saved, and the level is marked as saved

- **What:**
  - `HomeFiles.write` cannot report failure (`client-core/.../api/HomeFiles.java:20-26`). The desktop's `HomeDirectory.write` catches the `IOException`, logs it at ERROR and returns (`desktop/.../HomeDirectory.java:49-58`).
  - `LevelDocument.saveAs` sets the file name and the saved state before returning the bytes (`editor-core/.../api/LevelDocument.java:287-293`).
  - `EditorModel.write` then calls `home.write`, sets `own` and `savedOwn`, and says "Sparad som …. Spelet erbjuder den nu." (`client-core/.../internal/EditorModel.java:901-914`).
- **Evidence:** the probe used a `HomeFiles` whose `write` stores nothing and throws nothing, as `HomeDirectory.write` does on a full disk or a read-only folder. Before the save, the title was "Editor: ny bana (ändrad)". After `saveAsOwn("probe")`:
  - status "Sparad som banor/probe.json. Spelet erbjuder den nu.";
  - title "Editor: banor/probe.json", with no "(ändrad)";
  - no file in the player's directory.
- **Why it matters:**
  - FX_R11.02 (save, save as) is the editor's way to keep the player's work. Here the player is told the level is saved and offered in the game when it is not.
  - Since the document counts as unmodified, leaving the editor does not warn, and the level is lost.
  - The log has the error, so FX_R18.10 is met in the letter. But the player, who is the one who can act, reads the opposite. Settings and best times could live with a write that only logs; a level the player built cannot.
- **Fix:** both parts touch an `api` package, so each needs an ADR addendum and a `granssnitt.md` row.
  - `HomeFiles.write` reports failure, by returning whether it wrote or by throwing.
  - `LevelDocument` separates making the bytes from marking them saved (for example `bytes(name)` and `saved(name)`), so that the editor marks the level saved only after the write succeeded.
  - A test with a failing home: the status says the level could not be saved, the title keeps "(ändrad)", and Leave warns.

### B3 — Brist: `GameFlow.testPlaying()` is not used (FX_R18.11)

- **What:** `public boolean testPlaying()` (`client-core/.../internal/GameFlow.java:621-629`). `git grep testPlaying` finds only its declaration.
- **Why it matters:** FX_R18.11 says the project may not contain code that is not used, and `CLAUDE.md` says "Inget i förväg".
- **Fix:** remove it, or use it where the window needs it. `GameSession` does not expose it, and the desktop does not need it today.

### N1 — Notering: the editor's `failed(...)` methods pass the catch-block rule by name, without the logging the rule assumes

- **What:**
  - `CatchBlocks` accepts a catch block that hands its error to a method named `fail` or `failed`, "which log it" (`archtest/.../CatchBlocks.java:13-24`). `LabSession.fail` and `AudioDirector.failed` do log at ERROR.
  - The new `EditorModel.failed` (`EditorModel.java:769-771`, used by the catches at `:755`, `:857`, `:912` and `:1092`) only formats a status line. So does `GameFlow.failed` (`GameFlow.java:479-481`, used by `:470`). `editor-core`'s `Checks.failed` already did the same; ADR 0058 recorded that.
  - `GameFlow`'s catch covers the whole `new GameMatch(...)`: the `GameView` and `MatchStats` constructors and every `texts.get` and `texts.format` in them. `Texts.format` throws `IllegalArgumentException` for a missing key (`Texts.java:161-176`), so a programming error there would read "Provspelet kan inte börja: no text …" in the status line and leave no trace in the log.
  - `List.of(e.getMessage())` (`GameFlow.java:480`) throws `NullPointerException` for an exception without a message, inside the handler. `LabSession.fail` guards against exactly this.
- **Judgement:** for the expected errors (an edit refused, a file unreadable or unsavable, aids impossible, a level the simulation refuses), putting them where the player reads them is right, and they are not silent. Logging a player's typo at WARNING would be noise. The rule, though, now trusts a name whose premise no longer holds. The next `failed` that drops its error would pass too.
- **Proposals:**
  - **A build rule.** In `CatchBlocks`, a method named `fail` or `failed` in production code must itself contain a `.log(` at WARNING or ERROR, or be listed in an exempt table with its reason, as `SwedishLiterals.EXEMPT` does ("shown to the player in the editor's status line"). Add a planted `failed` that neither logs nor is listed, reported by name.
  - **For `GameFlow`.** Ask `Simulations.check(setup)` (`sim.api`, already used by the editor's check) before making the match, and pass its list to `testRefused(List<String>)`. Its signature already takes a list. Then only the format's `FormatException` from the round trip needs a catch, and an error in `GameView` fails loudly.
  - Guard the null message as `LabSession.fail` does.

### N2 — Notering: `client-gdx` compiles against `editor-core`; one word makes "the window makes no `Edit`" a compiler fact

- **What:** `client-core/build.gradle.kts:8` has `api(project(":editor-core"))`. `clientcore.api` exposes no `editorcore` type: `EditorSession`'s signatures use its own records, `DrawList` and `format.api.LevelDef`. Yet `api` scope puts `editor-core` on the compile classpath of `client-gdx` and `desktop`. `moduler.md` says "client-core (och genom det editor-core)". The editor-core review proposed a rule that `client-gdx` makes no `Edit` itself; ADR 0058 recorded the proposal, and no rule exists.
- **Why it matters:** today `client-gdx` imports nothing from `editor-core` (grep). The customer's decision, though, is that every editing decision is in `client-core`. The surest way to keep the window from growing an `Edit` is that it cannot name one.
- **Proposals:**
  - **A build rule.** Make it `implementation(project(":editor-core"))`. Then `client-gdx` and `desktop` no longer compile against `editor-core`, and it stays on their runtime classpath.
  - Change `moduler.md`'s `client-gdx` row to say it does not see `editor-core`.
  - If an `api` type ever needs an `editorcore` type, that becomes a visible decision. An archtest rule (`client.gdx` and `desktop` depend on no `editorcore` class, with a planted fault) would do the same at the class level.

### N3 — Notering: `GameSession.editor()` keeps the last editor alive after leaving

- **What:** `GameSession.editor()` (`GameSession.java:183-192`) caches an `EditorSession` per model and compares `editor.model != model`, so `EditorSession.model` is package-visible (`EditorSession.java:164-165`). When the editor is left, `GameFlow` drops its model (`GameFlow.java:258`). `GameSession.editor` still holds the session until the next visit, and with it the document (up to 500 undo states), the physics aids' world and the check's cache.
- **Judgement:** the cache is right, since the window needs the same session for a visit and across a test play. Its cost is memory held for nothing.
- **Fix:** clear the field when `flow.editor()` returns null. Keep the compared model in `GameSession` itself (`private EditorModel editorModel`); then `EditorSession.model` can be private and the `api` class exposes nothing more than its methods.

### N4 — Notering: the test-play path

- **Checked and sound:**
  - The test-play branch of `GameFlow.frame` (`GameFlow.java:268-280`) never reaches `environment.recordings()` or `keepBestTime()`.
  - BACK ends the test play, so `PAUSE`, whose Quit row records, cannot be reached from it.
  - The editor's model stays in `GameFlow` during the play, and `EditorWindowTest` shows the level unchanged afterwards.
  - `testLevel` (`EditorModel.java:968-985`) is fair. The round trip through the format puts the level through `LevelChecks.structure`, as a save would, and moves the first start point with the document's own edits. That spares building a `LevelDef` with its many components by hand, which would break silently when the format grows. Its cost is one write and read of the level per test play.
- **Latent:**
  - The test-play `GameMatch` has `recorder = null` (`GameMatch.java:161`), and `recording()` dereferences it (`:196`). That is safe only because of the order of `GameFlow`'s branches. An `assert`, a guard, or a "no recording" value would keep the invariant beside the field.
- **Side effect:**
  - Leaving after a save rebuilds the match setup (`GameFlow.java:493-500`, `setup = makeSetup(data)`). The player's earlier choices in the setup (seats, lives, level, rules) start over.
  - Whether that is wanted is for the customer. Architecturally it is in the right place.

### N5 — Notering: two small editing matters remain in `client-gdx`, and the window is rebuilt for every test play

- **When typing becomes an edit:** `PropertyPanel` sends a typed value on Enter, and on leaving the field when the text differs from the session's (`PropertyPanel.java:99-113`). Escape leaves the field (`EditorScreen.java:205-212`), so Escape *commits* a half-typed value, where a player may expect it to cancel. The pass-speed field commits on Enter only (`EditorScreen.java:149-154`). None of this is tested, since `client-gdx` has no editor tests. It is small, but it is a decision about editing.
- **State split between screen and session:**
  - The search text lives in the `VisTextField`, and the session's query is set on each keystroke (`EditorScreen.java:131`). The session has no getter for the query, and `refresh()` never sets the field.
  - `Game.render` disposes `EditorScreen` whenever `game.editor()` is null (`desktop/.../Game.java:157-162`), which includes every test play, and makes a new one on return (`:145-150`). After a test play, the search field is empty while the object list is still filtered by the old query, and the "save as" name typed is gone.
- **Switch time:** FX_R11.01's two seconds are measured in the game's logic (`EditorWindowTest`). Building a new `Stage`, `ShapeRenderer` (a shader) and the widget tree on each return is not measured. I assume it is fast but did not see it.
- **Fixes:**
  - The session reports the query (or the screen keeps it). The desktop keeps the screen across a test play and only swaps the input processor.
  - Decide in the session, and say in `EditorSession.enter`'s Javadoc, whether leaving a field commits and whether Escape cancels.

### N6 — Notering: the window constants

- **Judgement:** `EditorModel` (`GRID`, `ANGLE_STEP`, `HIT`, `ZOOM_STEP`, `FIT`, `PAN`, `COPY_OFFSET`, `PROBE_SECONDS`, `PROBE_POINTS`, `PASS_SECONDS`, `PASS_SPEED`, `TIME_SPAN`), `EditorPointer.DRAG` and `EditorCanvas` (`GRID_GAP`, `FIELD_ARROWS`, `ARROW_PER_PULL`, `MARK`) are named, documented, and none is a value of the game's feel (FX_R01.07). Neither the requirements nor chapter 21 name a grid or an angle step. ADR 0058 says so and names the defaults file as their home if the customer wants them settable.
- **Two small points:**
  - `EditorModel.width` and `height` start as the unnamed 1280 and 720 (`EditorModel.java:140-141`), and they are what an arrow key pans by before the first `canvas()` call.
  - `EditorHand` repeats the fit formula with its own `0.9` (`EditorHand.java:25`), so a change of `FIT` would make the tests' clicks miss without saying why. It could ask the session where a world point lies, or read `EditorModel.FIT`.

### N7 — Notering: the canvas copies the game's drawing instead of sharing it, and one copy already differs

- **What:** the gate drawing is GameView.addGates's loop copied, about 30 lines (`EditorCanvas.java:403-434` against `GameView.java:586-618`). The wall drawing copies SceneBuilder's colour rule (`EditorCanvas.java:86-89` against `SceneBuilder.java:219-235`), but not the dots it draws along a wall that bounces more than standard. So the editor shows rubber and rock alike, while the game tells them apart (FX_R07.06). `LevelMarks` shows the better way: shared, with `view == null` in the editor.
- **Why it matters:**
  - Chapter 11 opens: "Editorn … ritar banan med samma grafik som spelet". ADR 0058 says the canvas shows "walls by material … gates as the game draws them".
  - Copies drift. The wall copy already has.
- **Fix:** static helpers in `SceneBuilder` or `GameScene` (`addWall`, `addGate`) used by both, as `LevelMarks` is. Whether the editor's picture matches is for `bildgranskare`, once `editor.png` has a reference image.

### N8 — Notering: `EditorModel.orbitHere` decides how a new orbit is placed, with `Math`, in `client-core`

- **What:** choosing yes on a body's `orbit` row makes an `OrbitDef` whose centre lies one orbit radius behind the body at the defaults' phase. It is computed with `Math.cos` and `Math.sin` (`EditorModel.java:723-733`) and saved in the level.
- **Why it matters:** ADR 0058 holds `editor-core` to `StrictMath` "so that a saved level comes out the same on every platform". This value goes into the saved file, but is computed outside that rule. The same is true of `EditorPointer.angle()` and `factor()`, but those come from the mouse and cannot be reproduced anyway. It is also a rule about levels, which by the module split belongs with the other editing rules.
- **Fix:** a helper in `editor-core`, such as `EditorDefaults.orbitAround(x, y)` or an `Edit` that sets an orbit going, so that the editor's rules about levels stay in one module, under one maths rule.

### N9 — Notering: work done every frame that need not be

- **What:** `EditorScreen.refresh()` runs every frame (`EditorScreen.java:330-355`) and asks the session for everything:
  - `levels()` lists the player's `banor/` folder every frame (`EditorModel.java:815-836`, `ownLevels` at `:829`, through `HomeFiles.list` and `Files.list` on the desktop);
  - `reading()` predicts a pass 60 s before and after the cursor every frame, whether or not the cursor, the time or the level changed (`EditorModel.java:1118-1127`);
  - `properties()` rebuilds the rows by reflection;
  - `canvas()` and `overview()` ask `bodyAt` per body, and each call asks the aids for every body (`EditorModel.java:1104-1111`).
- **Measured** (the probe; the logic only, without painting or widget layout; machine under load average 15–40, so indicative only):
  - First run: the whole per-frame set took 1.9–8.1 ms on the shipped levels after the first. `reading()` alone took 0.6–6.5 ms, the most on Månringen.
  - A second run, with a warm-up pass, under heavier load: 3–27 ms per frame.
- **Why it matters:** a frame at 60 Hz has 16.7 ms. The editor's logic alone can take a good part of it on a moon level. Disk listing every frame does not belong in a draw loop.
- **Fix:**
  - Keep the list of levels until a save or until the open panel is used.
  - Keep the reading until the cursor, time, speed or level changes, as the check and the aids already are kept (`problems(level)`, `aids()`).

### N10 — Notering: the `api` Javadoc leaves some behaviour to the implementation

- **What:**
  - `EditorSession.canvas(w, h)` also sets the size that mouse positions are read against, and fits the level on its first call (`EditorModel.java:559-566`). The Javadoc says only what it returns.
  - `pointerUp` does not say what a release without a press does (B1).
  - `goTo(row)` throws on a row out of range; `showProblem(row)` ignores one (`EditorModel.java:1029-1034`, `:1071-1075`). Neither says so.
  - `level()` is called only by tests.
  - `PropertyPanel` is public, but only `EditorScreen` uses it.
- **Fix:**
  - Say these things in the Javadoc. Make `goTo` and `showProblem` behave alike.
  - Consider making `PropertyPanel` package-private.
  - Note in the Javadoc that `level()` exists for the tests and the render probe, or have them read the level another way.

### N11 — Notering: documents and history

- **ADR 0058's status line** (`docs/adr/0058-the-editors-logic.md:3`) still says "Changes no other module's interface". Its window addenda change `clientcore.api` (`EditorSession` and `GameSession.editor()` are new). The status line should say so, as ADR 0059's does.
- **The `granssnitt.md` row** for `LevelCheck`, `Problem` and `PlayData` (`docs/arkitektur/granssnitt.md:30`) still says "med Fightern". It does not say that the check now seats as many Fighters as the game (`PlayData.players`). `16437dc` changed that `api` without the row.
- **VisUI was added in `16437dc`**, "fix(editor-core): judge a level with four Fighters" (`gradle/libs.versions.toml`, `client-gdx/build.gradle.kts`). Nothing in that commit uses VisUI, and its message does not mention it. For one commit the project carried an unused dependency (FX_R18.11), and `git log -- client-gdx/build.gradle.kts` points a reader to the wrong commit. This needs no fix now; it is recorded for whoever reads the history.

### N12 — Notering: outside my remit, seen in passing

- **FX_R11.17** is still `planerad` in `krav.yaml`. `72de763` names it, and `EditorWindowTest` cites it. `CLAUDE.md`'s workflow sets a requirement to `pågår` when work on it starts. This is for `kravrevisor`.
- **`game-menu.png`.** ADR 0058 says it must be made again, since the Editor row is no longer greyed out. This range has no new reference image, so the render test of the main menu in `check` is likely to fail until it does. Not run; for `bildgranskare`.

## Proposed build rules (summary)

1. **N2:** `client-core` depends on `editor-core` with `implementation`, not `api`. Then `client-gdx` and `desktop` cannot name an editor class, and every editing decision has to go through `EditorSession`.
2. **N1:** `CatchBlocks` requires that a method named `fail` or `failed` either logs at WARNING or ERROR, or is listed in an exempt table with its reason. A planted `failed` that does neither must be reported by name.
3. **B1:** not a build rule, but a test. In `EditorWindowTest`, a release without a press on the canvas, including after `overviewClicked`, changes nothing, with a place tool and with the test tool.
4. **B2:** a test with a `HomeFiles` whose write fails. The status says the level could not be saved, the title keeps "(ändrad)", and Leave warns.
