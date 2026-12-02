# W5 requirement audit: the editor's window

**Auditor:** kravrevisor, 2026-12-02.

**Scope:**

- The 19 requirements the builder named: FX_R11.01–.10, .12, .15, .17, .24–.27, FX_R07.04 and FX_R01.05.
- The commits `main...HEAD`: `16437dc`, `98b5c10` and `72de763`, in the worktree `worktree-agent-a02cc02096b185723`. The merge base is `ae56872`; `main` has moved on since.
- This is an audit only. No code, test, data file, requirement or status was changed.

## What I ran, read and looked at

**Ran (checked):**

- `./gradlew quick`: BUILD SUCCESSFUL; `kravCheck: 409 requirements, 121 done, 203 cited by tests`.
- `./gradlew :client-core:test :editor-core:test --rerun`: no failures. The suites that matter here:
  - EditorSessionTest 5, EditorWindowTest 9, TextWalkTest 1;
  - in editor-core: AidsTest 8, CheckTest 13, CommandsTest 14, DocumentTest 10, MirrorTest 7, ObjectListTest 4, SchemaTest 4, TransformTest 2, UndoTest 2.
- `caffeinate -dimsu ./gradlew :client-gdx:renderProbe --rerun`: BUILD SUCCESSFUL. I looked at `client-gdx/build/render/editor.png`.
- **Mutation runs.** These ran on a copy of the worktree in the session scratchpad, outside the repo. Each run is one change to the window's logic in `client-core`, followed by all 233 `client-core` tests. "Green" means every test still passed.

| Id | Change | Requirement | Result |
|---|---|---|---|
| M1 | Save (Ctrl+S) on one's own level does nothing (`EditorModel.java:879`) | FX_R11.02 | **green** |
| M2 | Going to an object in the list no longer moves the view (`EditorModel.java:1033`) | FX_R11.24 | **green** |
| M3 | Wall corners are no longer fastened to angles (`EditorModel.java:543`) | FX_R11.03 | **green** |
| M4 | The probe's path ignores the dragged velocity (`EditorCanvas.java:221-228`) | FX_R11.09 | **green** |
| M5 | The field's range circle per source is not drawn (`EditorCanvas.java:187-188`) | FX_R11.07 | **green** |
| M5b | As M5, and the body's own range circle is not drawn either (`:73`) | FX_R11.07 | **green** |
| M6 | Dragging the view with the mouse leaves it where it was (`EditorPointer.java:140-141`) | FX_R11.17 | **green** |
| M7 | Turn and Scale act on the first chosen object only (`EditorPointer.java:173,178`) | FX_R11.04 | **green** |
| M8 | Copy and Delete act on the first chosen object only (`EditorModel.java:351,797`) | FX_R11.04 | **green** |
| M9 | The readings are taken 300 e to the right of the cursor (`EditorModel.java:1127`) | FX_R11.25 | **green** |
| M10 | An orbit's circle is drawn round the body itself, not round its centre (`EditorCanvas.java:78-79`) | FX_R11.08 | **green** |
| M11 | The engine boundary is drawn at twice its radius (`EditorCanvas.java:192`) | FX_R11.07 | **green** |
| C1 | Control: a click on the overview map does not move the view | FX_R11.17 | caught: `expected: <640.0> but was: <-127.5>` |
| C2 | Control: the window lists errors but no warnings | FX_R11.27 | caught by EditorWindowTest and TextWalkTest |
| C3 | Control: a test play starts 200 e from the click | FX_R11.01 | caught: `expected: <1500.0> but was: <1700.0>` |

- **Probes.** These are a test class in the same copy that prints what the session does and asserts nothing. It was removed afterwards.
  - **P1.** I sent the calls in the order `EditorScreen` sends them for a click on the overview map: `overviewClicked`, then `pointerUp` with no `pointerDown`.
    - With the Planet tool in hand, a planet appears at (-350, 200), outside the field.
    - A release below the canvas puts one at (1500, -400).
  - **P2.** With the mirror on, I placed a planet. It got an image at (5000, 1000). Ctrl+D then made a copy at (1100, 900) with no image, and moving the copy moved no image.
  - **P3.** I saved a level built with the mirror on, opened it again and set the mirror on. I then moved one planet to (1000, 1500). Its former image stayed at (5000, 1000).
  - **P4.** Ctrl+S on one's own level writes the file: the new name is in the file, and the status says "Sparad som banor/egen.json".
  - **P5.** I drew the third corner of a wall at (1000, 1100). It became (947.7, 1052.3), on the 135° line from the second corner, so angle fastening works.
  - **P6.** Going to an object moves the view: the field's corner on the canvas went from x 154 to x 478.
  - **P7.** With four objects chosen, the property panel's title is "4 föremål valda" and it has 0 rows.
  - **P8.** I test played every shipped level (11) with F5 and Escape through `GameSession`. Into the test play took at most 0.016 s; back took less than 0.001 s.
  - **P9.** I put the file one player saved into another player's `banor/`. The other player's setup offers it as "Utlamnad (egen)".
  - **P10.** The probe's path ends at (397, 360) with no drag and at (397, 1332) with a drag of 300 up, so the velocity reaches the path.
  - **P11.** The problem list reads "Fel: spawns[0]: inside or touching a wall".

**Read:**

- The requirement texts and statuses in `docs/krav/krav.yaml`, and their diff from the merge base. Only FX_R11.01 changed, from `planerad` to `pågår`. No requirement text changed.
- The rows of the 19 requirements in `docs/krav/matris.md`.
- The tests:
  - `EditorWindowTest`, `EditorSessionTest` and `EditorHand` in full;
  - the editor walk in `TextWalkTest`;
  - the undo tests that `CommandsTest` gained after the last audit.
- In `client-core`: `EditorSession`, `EditorModel`, `EditorPointer`, `EditorCanvas`, `PropertyRows`, and the editor's part of `GameFlow` and `GameSession`.
- In `client-gdx` and `desktop`: `EditorScreen`, `PropertyPanel`, `EditorSkin`, the editor's part of `RenderProbe`, and the editor branch of `desktop/…/Game.java`.
- The simulation's `Bodies.java:139-155`.
- `docs/adr/0058` (all addenda), `0053:19` and `0059:28`.
- The diffs of `moduler.md` and `granssnitt.md`, and the W5 section of `docs/genomforandeplan.md`.
- `README.md`. It is not changed in this range and says nothing about the editor.
- My earlier report, `docs/waves/W5/krav-editor-core.md`.

**Looked at:** `editor.png`, 1280 × 720, which shows Tvillingarna with the field on and the moon chosen.

**Not checked:**

- The real window: no one drove it with a mouse. Whatever I say about `EditorScreen` is from reading it, plus P1, which repeats its calls against the session.
- The switch time to and from a test play in the real window.
- `./gradlew check`. In particular I did not check whether `game-menu.png` still matches its reference now that the Editor row is no longer greyed out (`0058:115` says it must be made again).
- Anything only a person can judge: whether building a level is quick and easy (W5's human check), how the canvas and panels look and read, whether the keys feel right, and whether a tooltip counts as "showing" a default.

## Judgements

"Shown in part" on a requirement that is `pågår` agrees with its status and is not a finding in itself. The question here is whether each one could be set `klar` now.

| Requirement | Judgement | Could it be `klar`? What is missing |
|---|---|---|
| FX_R01.05 Levels built in a built-in editor without programming | **shown in part** | The logic is shown end to end: `aLevelBuiltWithTheMouseAndKeys…` builds with mouse and keys, saves as own, finds the level in the setup and plays it. No one has built a level in the real window. That is the plan's human check for W5 ("Bygg en spelbar bana på en kvart, utan hjälp"). The overall chapter 1 requirements of W1 were closed the same way (`manuell:` at `krav.yaml:12,19,44`). Not yet. |
| FX_R07.04 Every stored field has an effect and can be changed in the editor | **shown in part** | The game half is contradicted: an orbiting body's x and y, and an orbit's centre when it circles a body, are stored and not used. This is known (finding 3). In the window, a loose object's outline (`shape`) cannot be changed (finding 3). No. |
| FX_R11.01 Built in; to test play and back in under 2 s; start anywhere | **shown in part** | Shown in the logic:<br>• the main menu opens the editor;<br>• the Test tool starts where clicked;<br>• Escape comes back with the level as it was;<br>• both switches are under 2 s in the logic (P8: at most 16 ms on every shipped level).<br>The two seconds in the real window are not measured. `Game.java:147` builds a new `EditorScreen` on every return, and `:159` disposes it on every test play. Not yet (finding 6). |
| FX_R11.02 New, open, save, save as; name, builder, description, modes, settings (FX_R07.01) | **shown in part** | Shown: new with its warning, open (shipped, own, broken), save as own (name, refused names, refused files), and every field of FX_R07.01 as a row (the full list is asserted). **Save** on one's own level is not shown: M1 is green. The code works (P4). No, until a test saves with Ctrl+S or the button and reads the file. |
| FX_R11.03 Walls as polygons: add, move, remove corners; grid and angle fastening; material | **shown in part** | Shown: corners drawn, the grid, a corner moved, added and removed with the mouse, and the damage set in the panel. **Angle fastening in the window** is not shown: the test's corners lie at 0°, and M3 is green; P5 shows it works. **"Val av material"** is the three numbers. `0053:19` expected named materials to choose from in W5's editor. No. |
| FX_R11.04 Every object placed, moved, turned, scaled, copied, deleted, one or several | **shown in part** | The document shows all of it for every kind. In the window, only moving is shown for several objects; turning, scaling, copying and deleting several are not (M7 and M8 green). The code passes the whole selection (read). No, until the window test turns, scales, copies and deletes a box selection. |
| FX_R11.05 Undo and redo, at least 100 steps | **shown** | Ctrl+Z, Ctrl+Y, Ctrl+Shift+Z and the buttons all work. Each drag is one step: eight steps undone give the fresh level. The document keeps 500 steps (`UndoTest`), and a new edit forgets what was undone. Steps that change nothing are no steps (`CommandsTest:301-325`). My earlier findings 1 and 2 are settled. **Yes.** |
| FX_R11.06 Property panel: all properties of the chosen, with unit and default | **shown in part** | Shown for the level (every row, label, help, unit, default) and for one chosen object. TextWalkTest requires a label, help and default from the text files for every row of all eight kinds. With **several** chosen, the panel shows nothing (P7; `0058:133` lists it as open). It is whole if the customer reads "det markerade" as one object; that is a question for the customer. The window shows the default only in a tooltip (finding 9). |
| FX_R11.07 Gravity field over the level, range per source, engine boundary | **shown in part** | Shown: the field's arrows appear with F, and an engine-boundary circle is drawn. The values are right (`AidsTest`). Not shown: that a range circle is drawn per source (M5 and M5b green), or that the boundary is drawn at its size (M11 green). I saw range circles in `editor.png`. No, until the canvas's circles are checked against `GravitySource`. |
| FX_R11.08 Fixed orbits drawn; time slider shows where bodies are | **shown in part** | Shown: an orbit circle is drawn, the moon moves when the time is set, and the places are right (`AidsTest`). Not shown: that the circle is where the body goes (M10 green). The slider is wired (`EditorScreen.java:156-160`, read), but it is below the fold in `editor.png` (finding 9). No, until the circle's centre and radius are checked. |
| FX_R11.09 Probe body with chosen velocity; expected path with moving bodies | **shown in part** | Shown: a drag draws a path, and `AidsTest` checks that the path is right with the bodies moving. Not shown: that the dragged velocity reaches the path (M4 green). P10 shows it does. No, until one assertion is added. |
| FX_R11.10 Mirror tool keeps a level symmetric in two or four parts | **shown in part** | Shown: M steps through the symmetries; a start point placed with the mirror on gets its image; four parts and a resized field are covered in `MirrorTest`. Not held symmetric: a copy made with the mirror on (P2), and every object of a level that was opened again (P3). Bör; finding 5. No, until the customer answers the copy question or the tool covers both cases. |
| FX_R11.12 Check the level and list errors (five kinds) | **shown in part** | As the builder says: goals that point at missing objects or zones come with W7. The window lists errors, and a click chooses the object (asserted). No. |
| FX_R11.15 A level handed out as one file and read by someone else | **shown in part** | Shown: one file, read back by another document, and a file put in `banor/` is listed. P9 shows that another player's game offers it, but no test does. The game names the file only as `banor/…`. It lies in `~/.fysix2/banor` (`HomeDirectory.java:31`), a hidden directory the game never shows. No. |
| FX_R11.17 Free pan and zoom, overview map, keys for the common tools | **shown in part** | Shown:<br>• the arrow keys, Home, the wheel and the keys zoom about the mouse;<br>• a click on the overview map moves the view (C1 caught);<br>• every tool's key takes the tool.<br>Not shown: dragging the view with the mouse (M6 green). In the window, a click on the overview map also acts as a click of the tool in hand (finding 1). The status is still `planerad` (finding 7). No. |
| FX_R11.24 Object list with search by name and go to the object | **shown in part** | Shown: search by any part of the name, in any case, and going to an object chooses it. Not shown: that going to it moves the view (M2 green). The test says so in a comment (`EditorWindowTest.java:268`) but asserts nothing. P6 shows it works. No, until one assertion is added. |
| FX_R11.25 Escape speed, circular speed and turn of a pass at the cursor | **shown in part** | Shown: three lines with the right words, and the speed field changes the third. The values are right at a given point (`AidsTest`). Not shown: that the numbers in the window are those at the cursor (M9 green). Bör. No, until the window's numbers are checked against `PhysicsAids.reading` at the cursor's point. |
| FX_R11.26 Every shipped level and mission opened and saved as own | **shown in part** | All 11 shipped levels open in the window as their files say, are saved as own and open again. Missions come in W7. No. |
| FX_R11.27 Warn when a body's path crosses a wall or another body's path | **shown** | In the window, an orbit through a wall gives "Varning: bodies[planet-1]…", and C2 is caught. `CheckTest` covers the crossing of another body's path. The window lists the check's problems unchanged. **Yes.** |

**Whole: FX_R11.05 and FX_R11.27.** Of the builder's "whole" list, the other twelve are shown in part.

- For **FX_R11.02, .03, .04, .07, .08, .09, .24 and .25**, the gap is mostly in the tests: the function exists (P4–P6, P10, the picture), but a test that checks only that something is drawn or said stays green when it is wrong. One or two assertions each would close FX_R11.02, .04, .07, .08, .09, .24 and .25. FX_R11.03 also needs the material question settled (`0053:19`).
- For **FX_R11.01, FX_R11.17 and FX_R01.05**, what is missing is in the real window.
- For **FX_R11.06 and FX_R11.10**, the customer must answer a question.

The builder's reading of FX_R11.12, .15, .26 and FX_R07.04 as partial is right, for the reasons given.

**Every tagged test shows a part of what it is tagged with.** None is tagged in advance.

## Findings

### 1. A click on the overview map, or on a line below the canvas, also acts as a click of the tool in hand. **Brist**

**What:**

- `EditorScreen.touchDown` handles a click on the overview map with `overviewClicked` and returns, without `pointerDown` (`EditorScreen.java:221-224`).
- A press outside the canvas returns `false` (`:225-227`).
- But `touchUp` always calls `editor.pointerUp` (`:240-244`). The stage has no touch focus there, so the release falls through to the editor.
- `EditorPointer.up` treats a release with no drag going as a click (`EditorPointer.java:181-185`). With a place tool it places an object; with Wall or Zone it adds a corner; with Test it starts a test play.

**Where it was seen:** probe P1 repeats the adapter's calls. A planet appeared at (-350, 200) after a map click, and at (1500, -400) after a release below the canvas. I did not see this in the real window. It is read in the adapter and reproduced in the session.

**Why it matters:**

- The overview map is part of FX_R11.17. Using it with the Planet tool in hand puts a planet outside the field.
- No test runs `EditorScreen` or `PropertyPanel`. The render probe draws one picture without a reference and without an assertion. The W4 audit called lines like these, which only the window runs, a Brist (`docs/waves/W4/krav.md`, finding 6).

**What would settle it:**

- Let a release reach the editor only after a press that reached it. Better: let the session decide what a press on the map does, so that a test in `client-core` can drive the map the way the window does.
- Add a test of that order of calls.

### 2. The window's tests check that something is drawn or said, not that it is right. **Notering**

This is the evidence behind most "shown in part" verdicts above. Mutations M1–M11 all stay green. These assertions would close the gap:

| Requirement | Assertion to add |
|---|---|
| FX_R11.02 | Ctrl+S on one's own level writes the change to `banor/…` |
| FX_R11.03 | A corner off the grid's line is put on a 15° step (P5's corner) |
| FX_R11.04 | A box of several objects is turned, scaled, copied and deleted, each as one step |
| FX_R11.07 | A circle of each source's `range()` and `engineBoundary()` lies at the source |
| FX_R11.08 | The orbit circle has the `BodyPlace.Circle`'s centre and radius |
| FX_R11.09 | The path's end differs with the drag, or matches `PhysicsAids.probe` for the dragged velocity |
| FX_R11.17 | A middle-button or right-button drag moves the view |
| FX_R11.24 | After going to an object, the view's middle is at `ObjectList.locate` |
| FX_R11.25 | The numbers shown are `PhysicsAids.reading` at the cursor's world point |

The controls C1–C3 show that the harness does catch a real fault where an assertion exists.

### 3. FX_R07.04: the window cannot change a loose object's outline, and four orbit fields are still stored without effect. **Brist**

**(a) The outline (`FreeBodyDef.shape`):**

- The panel shows it as an information row, "n hörn" (`PropertyRows.java:105-115`).
- The canvas edits corners only for walls and zones (`EditorPointer.java:329-341`).
- The prototype loose object has `shape: []` (`assets/data/editor/defaults.json`).
- So a player can neither give a loose object an outline nor reshape one (for example the shaped one in `flyglabb.json`). They can only turn and scale it whole.
- `0058:41`, "FX_R07.04's editor half is shown", holds for `LevelDocument`, not for the editor a person uses.

**(b) Fields stored without effect:**

- The simulation ignores `BodyDef.x` and `y` when the body has an orbit, and `OrbitDef.centerX` and `centerY` when the orbit circles a body (`sim/…/Bodies.java:139-155`).
- This was reported in `docs/krav/audit-2026-12-01.md:104` and still stands.
- The new panel now offers these four fields as editable rows; `editor.png` shows lillmånen with x 0, y 0, Mitt x 0, Mitt y 0. Their help texts say they are not used (`assets/text/sv.json:290-310`).
- That is the very thing FX_R07.04 forbids: "Fält som läses in men inte används får inte förekomma".

**Why it matters:** FX_R07.04 is a W5 Ska requirement, so both halves must be settled in this wave.

### 4. FX_R11.06: what the panel shows for several chosen objects is undecided. **Notering**

- With several chosen, the panel shows none of their fields (P7).
- `0058:133` lists this as open.
- Whether "det markerade" means one object or the whole choice is a question for the customer, answered and recorded as `docs/adr/0009` requires.

### 5. FX_R11.10: the mirror does not hold copies or reopened levels symmetric. **Notering** (Bör)

- **Copies (P2).** A copy made with the mirror on gets no image. `0058:69` already puts this to the customer.
- **Reopened levels (P3).** A level opened again has no links (`0058:70`). With the mirror on, moving one of its objects leaves the image where it was. The button still reads "Spegel: vänster och höger", with nothing to say that the objects are not linked.
- **Why it matters.** "Hålla en bana symmetrisk" (keep a level symmetric) then holds only for what was placed in one sitting.
- **Settled since my earlier finding 4:** the resize case is now tested (`MirrorTest.whenTheFieldIsResizedTheImagesMoveWithItsMiddle`).

### 6. FX_R11.01: the two seconds are measured in the logic only. **Notering**

- The test measures the T key, the click and one frame of `GameSession` (`EditorWindowTest.java:384-403`). P8 gives at most 16 ms over all 11 levels.
- The real switch also builds a match picture. On the way back it builds a new `EditorScreen`, with all its VisUI widgets (`Game.java:143-163`).
- The risk looks small, but it is not shown.
- **What would settle it:** a timing in the desktop smoke run (editor, F5, Escape), or a dated human check with a clock at the W5 gate.

### 7. FX_R11.17 is still `planerad`, although it is cited and tagged. **Notering**

- `krav.yaml:1628` says `planerad`. `72de763` cites FX_R11.17 in its `Krav:` line, and `EditorWindowTest.theViewPans…` is tagged with it (`matris.md:261`).
- CLAUDE.md, step 1 of a slice, sets it to `pågår` when work begins.
- The brief for this audit says all 19 are `pågår`. FX_R11.17 is not.
- `0058:131` says the statuses were "left as they were (`pågår`)". In fact FX_R11.01 went from `planerad` to `pågår` in `72de763`, and FX_R11.17 stayed `planerad`.

### 8. Problem lines are half Swedish and half English. **Notering**

- P11 shows "Fel: spawns[0]: inside or touching a wall". The refusals and the test-play refusals pass on English exception texts in the same way (`EditorModel.java:769-771`, `GameFlow` `failed`).
- `0059:28` decides that what a file check says is English in both languages, so this is decided for file checks.
- But the level check is the editor's main feedback. The commit message of `72de763` says "Every word is in both languages", which says more than `0058:112` does.
- **What would settle it:** a question for the customer under FX_R16.09, which is `pågår`.

### 9. What `editor.png` shows. **Notering**

At 1280 × 720 the side panel ends at "Fel och varningar: Inga fel.":

- The readings at the cursor, the pass speed, the time slider, Open and Save as own lie below the fold of the scroll pane. They are not in the picture.
- The defaults ("Förval: …") appear only as tooltips on the labels (`PropertyPanel.java:77-79`). None is visible.

Whether this layout serves FX_R11.06, .08 and .25 is for the image reviewer and a person to judge. I make no claim about how it looks.

## Earlier findings (`krav-editor-core.md`), checked again

- **1** (FX_R11.05 `klar` on the document alone): settled. It is `pågår`, and the window offers undo and redo by key and button.
- **2** (redo after a new edit untested): settled by `CommandsTest.aNewEditAfterAnUndoForgetsWhatWasUndone`.
- **3** (numbers that are not finite): settled. Edits refuse them, the check lists them, and the panel refuses "1e400".
- **4** (mirror): the resize case is settled; copies remain (finding 5).
- **5** (goals in FX_R11.12): still stands, for W7.
- **6** (the ship factor is 1): still stands. `tuning.json:9` has `"gravity.shipFactor" : 1`.
- **7** (choice of material): still open, now with `0053:19` as evidence that named materials were meant for W5's editor.
- **8** (empty steps): settled.

## Claims in the documents

- **`README.md`** says nothing about the editor and is not changed. Nothing to strike.
- **`0058`, addendum of 2026-12-02,** matches what I read and ran, with these exceptions:
  - "the overview map … moves the view where it is clicked" leaves out that the same click also acts as a tool click (finding 1);
  - "Requirement statuses are left as they were (`pågår`)" is not accurate (finding 7);
  - "measured well under two seconds" is rightly said to be "in the game's logic".
- **`0058:41`** ("FX_R07.04's editor half is shown") claims more than the editor delivers (finding 3a).
- **The commit message of `72de763`** says "Every word is in both languages" (finding 8).
- **`moduler.md` and `granssnitt.md`** describe what exists and claim no requirement as met.

## Summary

| Severity | Count | Findings |
|---|---|---|
| Hinder | 0 | none |
| Brist | 2 | 1 (a click on the overview map acts as a click of the tool), 3 (FX_R07.04: outline not editable; four fields stored without effect) |
| Notering | 7 | 2, 4, 5, 6, 7, 8, 9 |

None of the 19 is `klar`, so no "shown in part" is a Brist or a Hinder by itself. Two could be set `klar` now: **FX_R11.05** and **FX_R11.27**.
