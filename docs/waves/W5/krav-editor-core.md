# W5 requirement audit: `editor-core`

**Auditor:** kravrevisor, 2026-12-01. **Scope:** the requirements touched by `ff718aa..HEAD` (six commits, `d81f40f` to `509d4b4`) and the staged cleanup in `EditorDefaults` and `DocumentTest`, in the worktree `worktree-agent-a02cc02096b185723`. This is an audit only. No code, test, data file or requirement was changed.

## What I ran and read

**Ran (checked):**

- `./gradlew quick`: BUILD SUCCESSFUL. `kravCheck: 409 requirements, 111 done, 191 cited by tests`.
- `./gradlew :editor-core:test --rerun`: 55 tests, 0 failures, 0 skipped (AidsTest 8, CheckTest 11, CommandsTest 11, DocumentTest 10, MirrorTest 6, ObjectListTest 3, SchemaTest 4, UndoTest 2).
- Mutation runs on a copy of the worktree in the session scratchpad, outside the repo:
  - (a) `LevelDocument.java:192`, `redo.clear()` commented out, so that a new edit no longer discards what was undone: **all 55 tests pass**.
  - (b) `UNDO_STEPS = 99`: 2 failures, both UndoTest tests (`FX_R11.05 ==> expected <true>`; `Property failed for seed 5800 (case 1 of 12)`). This is the control: the harness does catch a real fault.
- Probe tests on the same copy, with output read from the test log:
  - the mirror when the field is resized;
  - a copy made with the mirror on;
  - an empty step;
  - redo after a new edit (the real code is right);
  - values that are not finite.

**Read:**

- The texts and statuses in `docs/krav/krav.yaml`, and its diff. Only statuses changed; no requirement text changed.
- The matrix rows in `docs/krav/matris.md`. The 53 `@Krav`-tagged tests in `editor-core` match the rows one for one.
- All eight test classes and `Shipped.java`.
- `LevelDocument`, `Edit`, `ObjectKind`, `EditorDefaults`, `PhysicsAids`, `State` and `Mirrors`.
- `docs/adr/0058-the-editors-logic.md`.
- The diffs of `docs/arkitektur/moduler.md`, `granssnitt.md`, `material.md`, `archtest` and `assets/levels/flyglabb.json`.
- The W5 section of `docs/genomforandeplan.md`.
- `README.md`. It has no editor claims and is not changed in this range.
- There is no window code yet. Nothing in `client-core`, `client-gdx` or `desktop` (source or build files) refers to `editorcore`.

**Not checked:**

- Anything a person must judge, such as whether the editor is usable. There is no window to try.
- Whether adding a second start point to `flyglabb.json` changes any reference file under `check`. I ran only `quick`.

## Judgements

"Shown in part" (delvis visat) on a requirement that is `pågår` agrees with its status and is not a finding in itself.

| Requirement | Status | Tagged tests | Judgement | What is missing |
|---|---|---|---|---|
| FX_R11.05 Undo and redo, at least 100 steps | **klar** | 5 | **shown in part** | Undo and redo exist only as API calls; nothing in the editor offers them. A new edit discarding the redo history is untested (finding 2). |
| FX_R01.05 Levels built in an editor without programming | pågår | 1 | shown in part | The editor itself; the plan's human check ("build a playable level in a quarter of an hour") |
| FX_R07.04 Every stored field has an effect in the game and can be edited | pågår | 1 | shown in part | The game half: that every field has an effect, and that no field is read but unused |
| FX_R11.02 New, open, save, save as; the level's own fields | pågår | 6 | shown in part | Menus, file dialogs and writing to disk. The logic covers every field of FX_R07.01. |
| FX_R11.03 Walls as polygons, snapping, material | pågår | 3 | shown in part | Drawing, and snapping wired into the tool. What "choice of material" means (finding 7). |
| FX_R11.04 Place, move, turn, scale, copy, delete, one or several | pågår | 5 | shown in part | Selection and tools in the window. All eight object lists of `LevelDef` are covered. |
| FX_R11.06 Property panel with unit and default | pågår | 3 | shown in part | The panel. The schema covers every field (checked by reflection). |
| FX_R11.07 Gravity field over the level, range, engine boundary | pågår | 3 | shown in part | Drawing over the level. The ship factor is never exercised (finding 6). |
| FX_R11.08 Fixed orbits drawn, time slider | pågår | 1 | shown in part | Drawing, and the slider |
| FX_R11.09 Probe body with a chosen velocity, moving bodies | pågår | 1 | shown in part | "See" the path in the window |
| FX_R11.10 Mirror tool, two or four parts | pågår | 6 | shown in part | The tool. Resizing breaks symmetry, and copies are not linked (finding 4). |
| FX_R11.12 Check the level and list errors | pågår | 7 | shown in part | Goals that point at missing objects or zones (W7); the list in the window. The check crashes on an infinite width (finding 3). |
| FX_R11.15 A level as one file that someone else can read | pågår | 1 | shown in part | Handing the file over, and reading it in the game |
| FX_R11.24 Object list with search and go to | pågår | 3 | shown in part | The list and the view in the window |
| FX_R11.25 Escape speed, circular speed and turn of a pass at the cursor | pågår | 3 | shown in part | Showing them at the cursor. The ship factor is never exercised (finding 6). |
| FX_R11.26 Every shipped level and mission opens and saves as one's own | pågår | 2 | shown in part | Missions (W7), and saving to the player's own place |
| FX_R11.27 Warn when a body's path crosses a wall or another body's path | pågår | 5 | shown in part | The logic looks whole. Only the warning in the window is missing. |

**No `pågår` requirement is in fact whole.** Each names something the window or a later wave must do.

**Every tagged test shows a part of the requirement it names.** None is tagged in advance. Two FX_R11.12 tests show the requirement's headline but none of its five listed items (finding 5).

## Findings

### 1. FX_R11.05 is `klar` but shown only in the document. **Brist**

**What.**

- The requirement says "Ångra och gör om ska finnas i minst 100 steg" ("undo and redo shall exist, at least 100 steps deep"). It sits in the editor's chapter, where its subject is the editor.
- The tests show the document's undo stack thoroughly:
  - 12 seeds × 150 random steps, every kind of edit and the mirror links, all undone and redone (`UndoTest.java:63-112`);
  - 500 steps kept (`UndoTest.java:114-129`);
  - grouped steps and refused edits (`CommandsTest.java:274-317`).
- Nothing yet lets a person undo anything. `client-gdx`, `client-core` and `desktop` do not use `editor-core`.

**Where.**

- `docs/krav/krav.yaml:1551-1556`.
- `docs/adr/0058-the-editors-logic.md:29`: "FX_R11.05 is shown whole by the document".

**Why it matters.**

- The note hands "keys for undo and redo" to FX_R11.17. But FX_R11.17 (`krav.yaml:1623-1628`) asks for "tangentbordsgenvägar för de vanligaste verktygen" (keyboard shortcuts for the most common *tools*). It names neither undo nor a menu entry or button.
- With FX_R11.05 `klar`, no open requirement obliges the window to offer undo or redo at all. The matrix would say "done" over a window that has none. That is the failure this audit exists to stop.
- The plan treats undo in the window as part of W5: "Tekniska prov. En egenskapspanel med ångra i scene2d, innan resten av editorn byggs" (technical trial: a property panel with undo in scene2d, before the rest of the editor; `docs/genomforandeplan.md:294`).
- The same work keeps FX_R11.27 and FX_R11.24 `pågår`, although their logic is just as complete. FX_R11.05 is judged by a looser standard.

**What would settle it.** Either:

- set FX_R11.05 back to `pågår` until the window offers undo and redo, with a test that the window's action reaches `LevelDocument.undo`/`redo`; or
- ask the customer whether FX_R11.05 is about the document's depth alone, and record the answer as `docs/adr/0009` requires.

### 2. Nothing tests that a new edit discards what was undone. **Brist**

**What.**

- With `redo.clear()` removed from `LevelDocument.apply` (`LevelDocument.java:192`), all 55 editor-core tests still pass (mutation run (a)).
- No test undoes, makes a new edit, and then checks that redo is impossible. UndoTest only undoes everything and then redoes everything (`UndoTest.java:99-110`). DocumentTest and CommandsTest redo straight after one undo.

**Where.** `LevelDocument.java:183-194` and `:232-238`; `UndoTest.java:99-110`.

**Why it matters.** This is the classic undo fault. Redo after a new edit would jump to a stale level and throw the new edit away. The code is right today (my probe: `canRedo after new edit=false`), but the tests behind a `klar` requirement would not notice if it broke.

**What would settle it.** A test, tagged FX_R11.05, that interleaves undo, a new edit and redo. The seeded random test could mix undo and redo into its steps.

### 3. The check crashes on a level the document accepts and saves. **Brist**

**What.**

- The probe was a new level with `SetLevelField("width", +∞)`.
- `LevelDocument.saveAs` writes it, and it opens again.
- `LevelCheck.check` throws `NegativeArraySizeException: -16` at `sim.internal.Walls.<init>(Walls.java:79)`. The path is `LevelRules.problems` → `Simulations.check` → `editorcore.internal.Checks.problems(Checks.java:47)` → `LevelCheck.check(LevelCheck.java:36)`.
- In the same probe a start point with heading NaN is saved and read back, and the check lists nothing (`[]`). So are a loose object's `velocityX` = NaN and a zone's `current.x` = NaN.

**Where.**

- The format accepts any width > 0, including infinite (`format/.../LevelChecks.java:45`).
- The check runs the simulation's check on any level the format accepts (`docs/adr/0058:47`).

**Why it matters.**

- The design is: "An edit that makes the level unplayable is carried out; the check judges the level" (`0058:16`). For values that are not finite, the check either crashes or stays silent.
- A property panel (FX_R11.06) that parses typed numbers can produce these values (`Double.parseDouble("Infinity")`).

**What would settle it.** Most likely the format's structure check refuses numbers that are not finite. The check would then list the format's error, as it does for a wall with two corners. A test in CheckTest should show this.

### 4. The mirror does not keep a level symmetric when the field is resized, and copies get no images. **Notering** (FX_R11.10 is Bör and `pågår`)

**What.**

- **Resizing.** My probe used the 6000 e field, `LEFT_RIGHT`, and a body placed at x = 1000; its image was at 5000.
  - After `width` was set to 8000, the image stayed at 5000. The new mirror line is at 4000, so the image belongs at 7000.
  - The next edit to the body (a move of 1 e) made the image jump to 6999.
  - `Mirrors.follow` redraws a group only when one of its members changed (`Mirrors.java:112-121`). A change to the level's own fields redraws nothing.
- **Copies.** A copy made with the mirror on gets no image (probe: planet-3 at x = 1101, no partner).
- **Saving.** The links are not saved.

**Where.** The decision note states the copy and saving cases openly (`0058:69-70`). The resize case is not mentioned, and no test covers it.

**Why it matters.** FX_R11.10 asks to "hålla en bana symmetrisk" (keep a level symmetric), for fair multiplayer levels. Before it is set `klar`:

- resizing should keep the groups symmetric, or be refused or warned about while links exist;
- the customer should answer the open question about copies.

### 5. Two FX_R11.12 tests show the headline, not a listed item. **Notering**

**What.**

- FX_R11.12 lists five errors:
  1. a start point in a wall or body;
  2. too strong a pull at the start;
  3. goals pointing at missing objects or zones;
  4. a zone wholly in a wall;
  5. a mode without the objects it needs.
- Two tagged tests show none of these five:
  - `anOrbitAroundABodyThatIsMissingIsAnError` (`CheckTest.java:100-111`) is an orbit, not a goal.
  - `whatWouldMakeTheFileUnreadableIsAnError` (`CheckTest.java:154-162`) is the format's structure.
- Both do show "kontrollera banan och lista fel" (check the level and list errors), so the tags are defensible.
- The decision note (`0058:48`) and `granssnitt.md` say plainly that goals come in W7.

**Why it matters.** When FX_R11.12 is judged whole, the orbit test must not be counted as covering "mål som pekar på föremål eller zoner som saknas" (goals that point at missing objects or zones). Only a W7 test on goals can show that.

### 6. The tuning's ship factor for gravity is 1, so the aids never test it. **Notering**

**What.**

- `assets/data/tuning.json:9` has `"gravity.shipFactor" : 1`.
- `PhysicsAids` multiplies by the factor in five places:
  - the field (`PhysicsAids.java:135-136`);
  - the escape speed (`:214`);
  - the circular speed (`:234`);
  - the engine boundary (`:297`, `:304`).
- Dropping the factor in any of them would leave every test green.
- The FX_R11.09 test compares the predicted path with a loose object thrown into the game (`AidsTest.java:189-231`). The prediction applies the ship factor (`sim/.../Prediction.java:71-72`). The two agree only because the factor is 1.

**Why it matters.**

- If the factor is tuned away from 1, the FX_R11.09 test fails although the aid would be right for a ship.
- Meanwhile a wrong or missing factor in FX_R11.07 and FX_R11.25 goes unseen.
- A test with a tuning set whose factor is not 1 would show both.

### 7. FX_R11.03: what "val av material" (choice of material) means is open. **Notering**

**What.** `aWallsMaterialCanBeChosen` (`CommandsTest.java:99-108`) sets the wall's three numbers: bounce, friction and damage. FX_R18.07 (`krav.yaml:2285-2290`) puts materials in JSON files in a data directory. That reads as named materials to choose between.

**Why it matters.** The current test shows only editing the numbers. Before FX_R11.03 is judged whole, settle whether "choice of material" means picking a named material.

### 8. An empty step, or one that changes nothing, still costs an undo step. **Notering**

**What.**

- `apply(List.of())` pushes an undo step. Probe: `canUndo=true`, `modified=false`.
- So does any edit that changes nothing, such as a move by (0, 0) (`LevelDocument.java:183-194`).

**Why it matters.** A window that sends such steps, for example a click without a drag, spends the user's undo depth on steps that do nothing. Undo then looks broken. The window can avoid it, or the document can skip a step that leaves the state equal.

## Claims in the documents

- **`docs/adr/0058:29`** ("FX_R11.05 is shown whole by the document") claims more than the evidence shows. See finding 1.
- **The rest of the decision note matches the tests I read and ran:**
  - every shipped level passes the check;
  - FX_R07.04's editor half is shown and its game half is named as not shown;
  - the probe agrees with the game;
  - the pass is measured against Newton's hyperbola;
  - the gaps for missions and mirror links are stated.
- **`moduler.md` and `granssnitt.md`** describe what exists and claim no requirement as met. The `Symmetry` row says the images are kept "kopplade genom varje ändring" (linked through every change). That is true of the links, but not of symmetry when the field is resized (finding 4).
- **`README.md`** is untouched and says nothing about the editor.

## Summary

| Severity | Count | Findings |
|---|---|---|
| Hinder | 0 | – |
| Brist | 3 | 1 (FX_R11.05 `klar` on the document alone), 2 (redo after a new edit untested), 3 (the check crashes or is silent on values that are not finite) |
| Notering | 5 | 4, 5, 6, 7, 8 |
