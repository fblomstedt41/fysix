# Follow-up requirement audit: the editor window's fixes (commit 3723aed)

**Auditor:** kravrevisor, 2026-12-02.

**Scope:** the nine requirements my earlier audit (`docs/waves/W5/krav-editor-window.md`) found short of assertions: FX_R11.02, .03, .04, .07, .08, .09, .17, .24 and .25. Also the last addendum of `docs/adr/0058-the-editors-logic.md` (lines 135–143). I changed no file in the repo and no status. I did not run Gradle in the worktree.

## What I ran, read and looked at

**Ran (checked).** All runs used a copy of the worktree at `3723aed`, which was clean, in `scratchpad/krav-fixes-mut`.

- Baseline, `:client-core:test :editor-core:test`: green. EditorDetailTest 11/11, EditorWindowTest 9/9, EditorSessionTest 5/5.
- **Mutations.** Each is one change, followed by all `client-core` tests (244 in 19 classes); N8 also ran `editor-core`'s tests. I checked in each log that the code compiled and the tests ran, and afterwards that the copy was restored. The logs are in `scratchpad/krav-fixes-logs/`.

| Id | Change | Requirement | Result |
|---|---|---|---|
| N1 | Going to an object sets the view's x only, not its y (`EditorModel.java:603` removed) | FX_R11.24 | **green** |
| N2 | The step of angle is 5° instead of 15° (`EditorModel.java:53`) | FX_R11.03, addendum | **green** |
| N3 | The field's arrows point the opposite way (`EditorCanvas.java:182-183`, `-pullX`, `-pullY`) | FX_R11.07 | **green** |
| N4 | The overview map draws only the level's outline: no walls, bodies, start points or view frame (`EditorCanvas.java:343-388`) | FX_R11.17 | **green** |
| N5 | The Pad tool places a gate (`EditorPointer.java:227`) | FX_R11.04 | caught, but only by `TextWalkTest` (the pad's words went unseen) |
| N6 | The probe is let go at time 0, whatever the time slider shows (`EditorCanvas.java:227`) | FX_R11.09 | **green** |
| N7 | The wheel zooms about the canvas's middle, not the mouse (`EditorModel.java:512-513`) | FX_R11.17 | **green** |
| N8 | A fixed orbit's circle (no `around`) is put 300 e off its centre (`editor-core` `PhysicsAids.java:157`) | FX_R11.08 | **green** in editor-core and client-core |

**Read:**

- the nine requirement texts and FX_R07.01 in `krav.yaml`;
- `EditorDetailTest`, `EditorWindowTest`, `EditorSessionTest` and `EditorHand` in full;
- the editor walk in `TextWalkTest`;
- `AidsTest:76-192` and `DocumentTest:102-138`;
- `EditorModel`, `EditorPointer` and `EditorCanvas` in full;
- `PhysicsAids.bodies`;
- the commit's diffs of `EditorScreen`, `HomeDirectory`, `GameFlow`, `GameMatch`, `GameSession`, `LevelDocument`, `HomeFiles` and `SceneBuilder`;
- `0053:19`;
- the matrix rows of the nine.

**Not checked:**

- **The builder's 15 planted faults.** I did not plant them again. From reading the tests and the code, I expect each new assertion to fail on its fault, but that is assumed, not run.
- **The real window.** No one drove it with a mouse.
- **Anything a person must judge.**

## Judgements

| Requirement | Shown whole? | What is missing |
|---|---|---|
| FX_R11.02 | **yes** (logic) | Nothing in the text. New, open (shipped, own, broken), save as and every FX_R07.01 row were shown before. Now Ctrl+S writes the change into `banor/egen.json`, and a write that fails leaves "(ändrad)" and a warning on leaving (`EditorDetailTest:74-97`). Builder and description are set and read back in `DocumentTest:102-138`; the window sends them by the same `enter` path. |
| FX_R11.03 | **no** | *"och val av material"*: the window offers three numbers (bounce, friction, damage), not a material to choose. `0053:19`: "Named materials to choose from in the editor are the editor's business (W5)". This is a question for the customer, not a missing assertion. The test side is otherwise whole: angle fastening now fails when removed (60.3° → 60°, `EditorDetailTest:99-120`), and the grid and the corners were shown before. See finding 3 on moved corners. |
| FX_R11.04 | **yes** (logic) | Nothing in the text. In the window: one object placed, moved, turned, scaled, copied and deleted, and now several turned, scaled, copied and deleted (`EditorDetailTest:122-159`). Every kind is shown in `CommandsTest`. Notering: the tools for loose objects, pads, gates and zones are used only by `TextWalkTest`, which catches a wrong kind only because its words go unseen (N5). |
| FX_R11.07 | **no** | *"Gravitationsfältet ska kunna visas ovanpå banan"*: the arrows are only counted, more than 30 extra shapes (`EditorWindowTest:310-313`). Arrows that point away from the source stay green (N3). Each source's reach and engine boundary are now shown at their place and size (`EditorDetailTest:161-184`). |
| FX_R11.08 | **no** | *"Fasta banor för planeter"*: only a moon's circle round a body is checked (`EditorDetailTest:186-214`, `AidsTest:183-187`). The circle of a body that orbits a fixed point is checked nowhere. Moving its centre 300 e stays green in both modules (N8). The time slider's logic is shown (the moon at 20 s); the slider widget is only read. |
| FX_R11.09 | **yes** (logic) | Nothing in the text. The path's end is the aids' prediction for the dragged (100, 250) e/s (`EditorDetailTest:216-239`). `AidsTest:199-240` shows the prediction with the bodies moving. Notering: the release time is not checked (N6 green). |
| FX_R11.17 | **no** | *"översiktskarta"*: what the map shows is unchecked; the only assertion is that it draws something (`EditorWindowTest:216`). A map with only the outline, no walls, no bodies and no frame of the view stays green (N4). Panning with the mouse is now shown (`EditorDetailTest:241-254`), and so is a release without a press (`:55-72`). The keys, the wheel and the click on the map were shown before. |
| FX_R11.24 | **no** | *"möjlighet att gå till föremålet"*: only the across direction is checked (`EditorDetailTest:276`). With the view's y left alone the test stays green (N1). I reckoned from the code: the planet at (5000, 3000) is then drawn at y 960 px with radius 120 px, wholly below a canvas 720 px high (zoom 0.6 from `EditorModel.java:606`, body width 400). One assertion on y would close it. |
| FX_R11.25 | **yes** (logic) | Nothing in the text. The three lines equal `PhysicsAids.reading` at the cursor's world point, at the speed typed (`EditorDetailTest:279-299`). The values themselves are checked in `AidsTest`. |

**Shown whole now: FX_R11.02, .04, .09 and .25.**

- **FX_R11.24, .07, .08 and .17** each need one or two more assertions: the y of the view after going to an object; the arrows' direction; a fixed orbit's circle; and what the overview map draws.
- **FX_R11.03** waits on the customer's word on "val av material".

**Corrections to my earlier audit:**

- I listed "the field's arrows appear with F" as shown for FX_R11.07, and "the wheel … zoom about the mouse" as shown for FX_R11.17. N3 and N7 show that neither is asserted.
- I did not question the overview map's picture or a fixed orbit's circle before.

## Findings

All nine are `pågår`, so none of the gaps above is a Brist by itself.

### 1. The addendum says more than the tests show at two points. **Notering**

**Where:** `0058:143` (the "More tests" bullet).

- **"going to an object centres it".** The test checks only the across direction (`EditorDetailTest:276`), and N1 is green. The code does centre both ways (`EditorModel.java:602-603`, read).
- **"a side is fastened to 15°".** The test, `aWallsSideIsFastenedToAStepOfFifteenDegrees`, shows a step that divides 60°: 60.3° goes to 60° with a step of 1°, 5°, 15° or 30° alike. N2 (5°) is green. The code uses 15° (`EditorModel.java:53`). The requirement names no step.

**Why it matters:** a decision record should not credit a test with more than it checks. Either add the assertion (the planet's y at 360 px; a second corner, say 52°, which only a 15° step sends to 45°), or narrow the words.

The other claims of that bullet match the tests. In particular:

- the orbit circle has its centre and radius (for a moon);
- each source's reach and engine boundary lie round it;
- the other button pans;
- the probe's path is the prediction for the dragged velocity;
- the readings are those of the physics aids at the cursor;
- Ctrl+S writes to `banor/`;
- a file not written leaves the level unsaved;
- a release without a press does nothing.

### 2. Claims in the addendum that are read, not tested. **Notering**

- **The window's routing.** "`EditorScreen` passes a drag or release on only when the canvas took the press" (`0058:139`). This is in the code (`EditorScreen.java:231, 238-240, 248-251`), but no test runs `EditorScreen`.
- **A failed write on a real disk.** "a program that cannot write it logs why and returns false" (`0058:140`). This is in `HomeDirectory.java` (diff read), but `HomeDirectoryTest` has no case where the write fails.
- **The wording of "do nothing".** "`pointerDragged` … now do nothing without a `pointerDown` first" (`0058:139`). It still moves the cursor (`EditorModel.java:479-480`), which the readings and the preview of a wall being drawn use. Only the edits and the view are left alone. This is harmless, but the words say more.

The addendum does not claim any requirement as met.

### 3. FX_R11.03: angle fastening applies only to corners being drawn. **Notering**

- **What:** `snappedCorner`, which fastens to angles, is used only for a new wall's or zone's next corner (`EditorPointer.java:220`, `EditorCanvas.java:292`). A corner moved (`EditorPointer.java:174`) or added on a side (`:318`) is fastened to the grid only.
- **Why it matters:** the text joins the fastening to "lägga till, flytta och ta bort punkter". Whether fastening while drawing is enough is a reading for the customer, together with "val av material".

### 4. Earlier findings settled by this commit. Checked

- **Finding 1 (a click on the map acted as a tool click).** It is settled in the session: there is a guard at `EditorPointer.java:141,157`, and the test `EditorDetailTest:55-72` checks it. In the adapter it is settled by reading only.
- **Finding 7 (FX_R11.17 still `planerad`).** FX_R11.17 is now `pågår` (`krav.yaml:1628`).
