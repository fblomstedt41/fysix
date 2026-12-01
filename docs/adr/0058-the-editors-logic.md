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

## Addendum, 2026-12-01: the physics aids

- **`PhysicsAids.of(level, tuning, fighter)`** answers what gravity does in a level, as data the window draws. Every answer comes from the simulation: the aids make a world that holds the level's bodies, gravity points, zones and pull in a fixed direction, and nothing a ship could run into, and ask its `WorldView`. They repeat none of the physics. The world's one ship is put at the first of the level's start points, or places across the field, that the simulation accepts; its engine is not judged (`ship.thrustAccel` is set to the largest number for this world alone), since it never fires, so that the world can be made where gravity is strong. A level whose bodies are malformed has no aids until it is fixed; the check lists why.
- **Time:** the aids step their world forward to the game time asked for and keep it, so a time slider moving forward is cheap; an earlier time makes the world again.
- **FX_R11.07:** `sources(t)` gives each body and gravity point with its place, its range, and the distance at which its pull, times `gravity.shipFactor`, equals the Fighter's acceleration with a full tank (engine force over mass, from `data/ships/fighter.json`), found by halving on the simulation's `pullFrom`. A gravity point's pull alone is measured in a world with nothing else. `field(t, box, columns, rows)` gives the pull as a ship feels it on a grid, and whether it beats the Fighter's engine; it includes the pull in a fixed direction and the zones'.
- **FX_R11.08:** `bodies(t)` gives each body's place at a game time and the circle it follows, centred where its centre is at that time.
- **FX_R11.09:** `probe(t, place, velocity, ahead, points)` is the simulation's `predictPath` from that game time: the bodies move as they will. A test throws a loose object into the real game at the same moment and finds it on the same path.
- **FX_R11.25:** `reading(t, place, passSpeed, passSeconds)` gives the escape speed (`escapeSpeedAt`, for a ship: times √`gravity.shipFactor`), the speed of a circular orbit round the body that pulls hardest (√(pull × distance) for a ship), and a pass: a ship through the cursor at the given speed, at right angles to that body, so that the cursor is the nearest it comes. Its path after the cursor and, thrown the other way, before it, are predicted, and the turn from the one to the other is summed along them. It may be more than 180°. Below the escape speed the pass is bound; a path into a body hits it. How long the pass is followed is the caller's, as the window's setting.

## Addendum, 2026-12-01: the mirror

- **`Symmetry`:** `NONE`, `LEFT_RIGHT` and `TOP_BOTTOM` (two parts, mirrored in a line through the field's middle), `HALF_TURN` (two parts, turned half a turn about the middle), and `QUARTERS` (four parts, mirrored both ways). FX_R11.10 asks for two or four parts; the half turn is the usual symmetry of a fair duel, so it is offered beside the mirror lines.
- **`LevelDocument.setSymmetry`** is the tool's setting: not saved in the level, not undone. An object placed or drawn while it is on gets its images, made by the same transforms as `Move` and `Rotate` (headings and directions mirrored, polygons listed backwards so they go round the same way, a mirrored orbit going round the other way). An image that would lie on its original, on the mirror line, is left out.
- **The original and its images are linked** in a mirror group, which is part of the state and so of the undo history. After every edit, a group with a changed member has its other members made that member's images again; each keeps its own name and, for a gate, its own number. So moving, turning, scaling, setting a field or moving a corner of any of them keeps them symmetric. Removing one removes the group. A moon's image circles the image of its body, or the body itself when that lies on the line. `LevelDocument.images(id)` gives an object's linked images.
- **Not linked:** a copy, and an object placed before the mirror was set on. Whether a copy should get images is a question for the customer; with a whole group copied, it would be four copies of four.
- **Not saved:** the links last as long as the document is open. A level opened again has no links; its objects can be placed again with the mirror on.

## Addendum, 2026-12-01: the object list

- **`ObjectList.search(document, text)`** lists the level's objects whose names hold the text, without regard to case, in the order of the file; an empty text lists them all. A start point, which has no name, is listed as `spawns[n]`, as the check's messages name it, so that a problem can be looked up in the list.
- **`ObjectList.locate(document, id)`** gives where to go to see an object (FX_R11.24): the middle of the box round it and the box's size, so that the view can be moved and zoomed to show it. A body in orbit is shown where it is at time zero; a gate as the line it is; a pad as its top.

## Addendum, 2026-12-01: what the reviews changed

The architecture guard (`docs/waves/W5/arkitektur-editor-core.md`), the requirement auditor (`krav-editor-core.md`) and the level critic (`banor-flyglabb.md`) reviewed the module. Changed:

- **FX_R11.05 is in progress, not done.** The document has undo and redo of every edit, 500 steps deep, but nothing in the editor lets a person use them until the window does; no other requirement asks the window for undo. The sentence under Consequences that FX_R11.05 "is shown whole by the document" is withdrawn.
- **The check judges a level as the game does.** `LevelCheck.check(level, play)` takes `PlayData`: the tuning, the Fighter, the rule sets and the weapons. It asks the simulation's check of a match (`Simulations.check(MatchSetup)`) with a Fighter under every rule set, in every mode the level names, as `GameData` does for the shipped levels. A problem found under some rule sets only names them. Before, it asked with the flight lab's ship and rules, which agree with the Fighter only because the data give the same numbers.
- **Numbers must be finite.** An edit that gives a field an infinity or a NaN is refused, and the check lists such a number in a level made elsewhere instead of letting the simulation crash on it. The format's own check lets them through.
- **An edit that changes nothing is no step,** and a step made after an undo forgets what was undone; both are tested.
- **A resized field moves the mirror lines,** so every mirror group is drawn again from its first member.
- **`editor-core` is held to `StrictMath` and to collections of fixed order** by `archtest`, as this note claimed; the client's other rules still apply. The three `Map.of` it had are gone.
- **Every field of every object has a decided role** in moving, turning and scaling (`TransformTest`): a place, a size, a direction, a vector, corners, an outline, an orbit, or kept. A field the format gains fails that test until someone decides how the edits treat it.
- **The editor's time-zero places of moons** (used to move a moon alone and to go to it) are tested against the simulation's for every shipped level and for a moon of a moon.
- **Unused:** `EditorDefaults.prototypes()` and `LevelDocument.symmetry()` are removed. The field texts are fixed once made.

Recorded, not changed:

- **The physics aids rely on the simulation's behaviour:** that the start-point check of a level without pilots measures `ship.thrustAccel`, that an idle ship never uses its engine, and that `Tuning.problem` sets no upper bound on that value. `AidsTest` fails if this stops holding (its field test runs on a level whose whole field is beyond the engine). A world without ships, or a view of gravity at any tick, in `sim.api` would remove the trick; that is the simulation's decision, with a note of its own. Going back on the time slider replays the world from tick 0.
- **The window's logic** (tools, selection, hits, the editor's camera, test play) must have a place decided before the window's first commit: in `client-core` beside `GameSession`, with `client-core` depending on `editor-core`, or elsewhere. The guard proposes a rule that `client-gdx` makes no `Edit` itself.
- **The schema is in `editor-core`,** where the plan put it in `format` (`docs/genomforandeplan.md`, the module table). It needs the editor's defaults and texts, and `format` should not carry the editor's words.
- **`Checks.failed`** passes the format's error on to the editor's list instead of logging it, which `archtest`'s catch-block rule accepts by its name. A check in `format.api` that lists problems instead of throwing the first would remove both the catch and the limit to one structural problem.
- **The flight lab's second start point** is sound and changes nothing the lab measures (the level critic ran the lab before and after). As a duel it is a very close one, and the level holds two players, not four. Whether the lab should name a mode at all is a question for the customer.

## Addendum, 2026-12-01: the check seats as many players as the game

- **`PlayData` gets `players`,** the number of players the game seats on a level. The game offers a level, shipped or the player's own, only when four Fighters can play it under every rule set and in every mode (`GameData.checkPlayable`); a level saved in the editor is offered from the game's menu, so the editor's check now asks the same of it: a start point for each of the four. This answers question 2 of this note's first report as the game already does. The editor's own rule that a duel needs two start points goes; the simulation's "the level has 3 start points but 4 are needed" says it for every mode.
- **A new level has four start points** (`assets/data/editor/defaults.json`), so that it can be played as it is.
- **`levels/flyglabb.json` gets two more start points,** on the left and right of its home planet (2194, 4000) and (2806, 4000), on the surface as the first two are, so that every shipped level passes the check. The lab still starts at the first.

## Addendum, 2026-12-01: the editor's window, and its first trial

The plan asks first for a technical trial: a property panel with undo, in scene2d with VisUI. The customer decided where the window's logic lives.

- **`EditorSession` in `clientcore.api`** is the editor as the window shows it: the level document, the models of its panels, and what its buttons, keys and mouse do. Every decision is made there, tested without a window; every change goes through the document's edits. `client-core` depends on `editor-core` (`allowedModuleDependencies`). `client-gdx` stays thin: VisUI widgets over the session's models, and later the canvas through `DrawListPainter`. An `if` about levels or editing belongs in `client-core`.
- **The editor is a state of the game.** The main menu's "Editor" row opens it; `GameSession.editor()` gives the session while the player is in it, and null elsewhere. The window then draws the editor and gives it the keys and the mouse, instead of the menus. Escape, or the Leave button, goes back to the main menu; with changes not saved, the first time only warns.
- **The property panel is made from `Schema`.** Each editable field is a row with a label, a help line, a unit and a value; a point is two rows, x and y; a nested record, such as a wall's material, is its fields; a field that may be left out, such as an orbit, is a yes or no that sets it going, then its fields. A row is typed (a number or a text), ticked (yes or no), or chosen (one of a list, or several on or off). A number that cannot be read, or one that is not finite, is not set, and the status line says which field and what was typed. A decimal comma is read as a point.
- **Every word is the language's own** (`docs/adr/0059`): each field's label and help line, and each choice's word, have keys in `assets/text/sv.json` and `en.json`, written out whole in `EditorTexts`; the schema's English descriptions stay the format's documentation. `TextWalkTest` walks the editor in both languages.
- **VisUI 1.5.9** (`com.kotcrab.vis:vis-ui`) is in `client-gdx` only. It was built against libGDX 1.14.1 and warns at start that the game has 1.14.2; nothing has failed. Its skin is VisUI's own, with the game's font in place of VisUI's, which lacks å and Å. The game's font has no raised two, ²; the editor's widgets write it as 2, as the game's other text does. The editor's texts avoid the dash and the curved quotes, which the font also lacks.
- **The trial:** the panel shows the level's own fields; every change is an edit, undone and done again by the buttons and by Ctrl+Z, Ctrl+Y and Ctrl+Shift+Z. `EditorSessionTest` drives it through the game's main menu, and the render probe draws the window as `editor.png`, without a reference image until the image review has judged it.
- **The main menu's picture changes:** the "Editor" row is no longer greyed out with "kommer senare". The reference image `game-menu.png` must be made again, in a commit of its own after the image review.
