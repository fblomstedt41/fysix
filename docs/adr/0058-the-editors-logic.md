# 0058 The editor's logic

**Status:** in force. 2026-12-01. Wave W5. Adds the module `editor-core` with its `api` package (`editorcore.api`). Adds a data file, `assets/data/editor/defaults.json`, in level format 5. Changes no other module's interface. Written in English at the customer's request.

## Context

W5 builds the level editor: "dokument, kommandon med ångra i hundra steg, verktyg, kontroll, spegling" in `editor-core`, and the window in `client-gdx` with scene2d and VisUI (`docs/genomforandeplan.md`). The plan's proof for the editor is: saving and reading give the same level; random edits followed by undoing all of them give the original; every field of the format has a description in the schema; every shipped level passes the check.

This note covers the logic. The window comes later and is not part of it.

## Decisions

- **`editor-core` is a game module,** pure Java, with `api` and `internal`. It may depend on `format` and `sim`; its tests on `testkit`. `archtest` guards its `internal`, bars presentation code and outside libraries, and holds it to the client's rules: no clock, no unseeded randomness, no threads, no mutable static state. It is not held to the replay rules (`Math`, hash order), since nothing it computes is replayed, but it uses `StrictMath` so that a saved level comes out the same on every platform.
- **`LevelDocument`** is a level being edited. It is created new from the defaults, or opened from the bytes of a level file (older versions are migrated as they are read, by `Formats.readLevel`). It saves to bytes; the program decides where the file lies. `save()` needs a file name, `saveAs(name)` gives one. A level whose file could not be read back (what `LevelChecks.structure` refuses, such as a race level without gates) is not saved: the error names the field. A level that is unplayable but well formed, such as one with a start point in a wall, is saved. `modified()` says whether the level differs from what was opened or last saved.
- **Every object has an `ObjectId`** for as long as the document is open: its kind and a serial number never given twice. It survives moves, renames and undo, and is not saved. A start point, which has no name in the file, is reached this way too. `LevelObject` is an id with the format's own record (`WallDef`, `BodyDef`, …); the editor has no second model of the level.
- **Every change is an `Edit`,** a sealed set of records: `SetLevelField`, `SetField`, `Place`, `AddPolygon`, `Move`, `Rotate`, `Scale`, `Copy`, `Delete`, `AddPoint`, `MovePoint`, `RemovePoint`. Fields are named by their path in the format (`"orbit.periodSeconds"`, `"material.bounce"`), and set by reflection over the records' components, so that a field added to the format can be edited without new editor code (FX_R07.04). An edit that cannot be carried out (an unknown object, a value of the wrong type, a name already taken) is refused with `IllegalArgumentException` and changes nothing. An edit that makes the level unplayable is carried out; the check judges the level.
- **Undo keeps whole states.** A state (the level's own fields and the list of objects) never changes; an edit makes a new one. Undo goes back to the previous state, redo forward. No edit has an inverse that could be wrong. The document keeps the last 500 steps (`UNDO_STEPS`); FX_R11.05 asks for 100. `apply(List<Edit>)` makes several edits one step, and either all are carried out or none.
- **How the edits treat each kind:**
  - Moving, turning and scaling moves places and corners; directions (a start point's heading, a gate's direction, a loose object's velocity, a zone's gravity and current) turn along; sizes (radius, range, core radius, width, corners, an asteroid's outline) scale; strengths and masses are kept.
  - A body in orbit around a fixed point moves its whole orbit. A moon whose body is moved along keeps its place relative to it; a moon moved alone keeps circling its body, from where it is put: its orbit's radius and phase are worked out from its place at time zero.
  - Renaming a body renames it in the orbits of its moons. Copying a moon with its body makes the copy circle the copy.
  - A placed or copied object gets a name of its own: its prototype's or original's name with a number, `planet-1`, `planet-2`.
  - A polygon's corners can be added, moved and removed for walls and zones. Removing corners below three is allowed and leaves a level that cannot be saved until it is fixed.
- **Snapping** (`Snapping.toGrid`, `toAngle`) fastens a point to a square grid and a line to whole steps of angle. The spacing and step are given by the caller, as the editor's settings.
- **The defaults are data,** a level file: `assets/data/editor/defaults.json`, read with `Formats.readLevel` and given to `EditorDefaults.of`. Its own fields and its start points are what "new" makes. Its first object of each kind is the prototype that `Place` puts out, with the middle of its box at the point given; its first body with an orbit around a fixed point gives the orbit a body starts with. Since it is a level, it can be opened and changed in the editor itself, and a field added to the format reaches it through the format's migration.

## Consequences

- **The window must still be built:** drawing and selecting, the tools that make these edits, the menus for new, open, save and save as, the file dialogs, and keys for undo and redo (FX_R11.17). Until then FX_R11.02, FX_R11.03, FX_R11.04, FX_R11.15 and FX_R11.26 are in progress. FX_R11.05 is shown whole by the document: undo and redo of every kind of edit, at least a hundred steps deep.
- **Missions** cannot be opened yet: they come in W7. FX_R11.26 asks for shipped missions too.
- **`client-gdx` may depend on `editor-core`** when the window is built; the dependency table already allows only what is listed, so the window's commit adds it.
- **A whole state per step** costs memory in proportion to the level times the steps kept. A level of a thousand objects keeps 500 lists of a thousand references, a few megabytes.

## Addendum, 2026-12-01: the schema

- **`Schema`** lists every field of every record of the level format, as `SchemaField`s: the record, the field's path, its Java type (and a list's element type), its `Unit`, a description, its default, its choices (`edge`, `fuel`, `gravityRole`, `modes`, `services`, from the format's own lists), whether it may be left out (a body's orbit, an orbit's `around`), and whether the panel edits it (not the format version, and not the level's lists of objects, which are placed and removed). The property panel is to be made from it (FX_R11.06).
- **The records and fields are found by reflection** from `LevelDef`, not listed by hand. The descriptions and units are a table in the editor, in English, keyed by record and field (`"BodyDef.radius"`). A field or record the format gains is in the schema at once, without a description, and the schema's test fails until it gets one: W5's proof that every field of the format has a description.
- **The defaults** are read from the editor's defaults: the new level's fields, the prototypes' fields, and the first record of each nested type met in them (the wall's material, the default orbit, a point at zero).
- **A point's parts** (`"uniformGravity.y"`) are given in the unit of the field holding the point.
- **A placed or copied gate** gets the number after the highest, so that two gates never share a number and the level can be saved.
- **FX_R07.04's editor half** is shown: every field a level file stores is set by an edit, saved and read back. Whether every field has an effect in the game is the simulation's half, and is not shown here.

## Addendum, 2026-12-01: the check

- **`LevelCheck.check(level, tuning)`** lists a level's problems as `Problem`s: errors first, then warnings, each with the kind and list place of the object it is about (`LevelDocument.idOf` finds the object), or none when it is about the whole level. Each message begins with where, in the format's own naming: `spawns[1]: …`, `bodies[moon]: …`.
- **The errors of FX_R11.12:**
  - A start point in a wall or a body, in the path of a moving body, outside the field, or where gravity is stronger than the engine: the simulation's own check, `Simulations.check(level, tuning, 1)`, which the editor calls rather than repeats. It runs only on a level the format accepts.
  - An orbit around a body the level lacks, or bodies that circle each other. Goals and events, which can also point at missing objects and zones, come with the missions in W7.
  - A zone that lies wholly inside walls: 81 points spread over the zone are tried, and none is free. Several walls together can cover a zone.
  - A mode without what it needs: a duel needs two start points, a race a gate, every level a start point.
  - What would make the file unreadable, from `LevelChecks.structure`. The format stops at its first problem, so only the first is listed; the editor's own checks above use the same words, so a problem is not listed twice.
- **The warnings of FX_R11.27:** a body's path is the ground it covers over all time: a ring round a fixed point, widened by the body's radius. A moon of a moving body covers the ring its circle can reach as its body goes round. The editor warns when that ring meets a wall, the ring of another body, or a body that stands still. A moon is warned of only when it touches the body it circles. Bodies that go round the same centre in the same time keep their distance, and are warned of only when they overlap.
- **Every shipped level passes,** with no errors and no warnings. To pass, **`levels/flyglabb.json` gets a second start point,** on the far side of its home planet (2500, 3694, pointing away). The flight lab names the duel among its modes, and a duel takes two (`0056`); with one start point it could not be played as one. The lab itself still starts at the first.
