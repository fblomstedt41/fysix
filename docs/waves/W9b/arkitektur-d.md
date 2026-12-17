# W9b part D: architecture review (wormholes, FX_R07.03.15)

Reviewer: `arkitekturvakt`. Reviewed: commit `41be91c1` on top of `dd426063` (detached worktree), with `docs/adr/0115`. Written in English at the customer's request.

## Verdict

No Hinder. Two Brister, four Noteringar.

- **B1:** the client reads a loose object by an event's index after all the frame's steps. Indexes move when objects are removed, so the game can crash with a NullPointerException.
- **B2:** the public Javadoc of `Simulations.check` does not say that it now checks wormholes, though `0115` moves the pair check there.
- N1 to N4: what the format's documentation still says about the pair; a sim array that relies on the check having run; what part E must rewrite in level format 10; the reference image that is not yet in the tree.

The format change follows the pattern of parts A to C. ADR in the same commit, `granssnitt.md` updated, a migration that gives none and refuses the field in version 9, the version 9 sample kept, the version 9 constructor kept. Module boundaries and the determinism rules hold. `./gradlew quick` passes.

## State per module

| Module | What changed | State |
|---|---|---|
| `format` | `WormholeDef` (api), `LevelDef.wormholes` as the last component, a kept 41-value constructor of format 9 that gives `List.of()`, `FormatVersion.LEVEL` 9 to 10, `LevelV9ToV10`, `LevelChecks.wormholes` | Correct. `LevelV9ToV10` is built like `LevelV8ToV9`: a `static final LinkedHashMap` filled once, and a refusal of the field in version 9. `format/src/test/resources/levels/v9/minimal.json` is still version 9, and `WormholeFormatTest` reads it through the migration. Blocks migrate their parts (`Formats.readBlock` passes `LEVEL_MIGRATIONS`), and `blocks/v1/port.json` still holds level 9 parts. Javadoc is complete, but see N1. |
| `sim` | `SimEvent.WentThrough` (api), `Wormholes`, `Tethers.snap`, the pair and room checks in `LevelRules`, one call in `World.step` before the edge wraps | Deterministic. There is no `Math`, no hashing and no static state. Mouths, ships, free bodies and shots are walked in index order. Nothing is kept between steps: `out` is scratch, written before it is read. `Geometry.pathReachesCircle` uses `StrictMath` and returns infinity for a path of length zero. The only way in is still `Simulation.step`. See N2. |
| `editor-core` | `ObjectKind.WORMHOLE` (appended last, as `LevelDef` lists it), `ObjectList` size of a mouth, `Editor.pairedMouth`, `References` (pair), `Transforms`, `FieldTexts`, `ProbeWorld` (no wormholes) | Logic sits in a pure module, under `internal`. `SchemaTest` walks `ObjectKind.values()`, so it takes the new kind with no change. |
| `client-core` | `EditorSession.Tool.WORMHOLE` (api), key `.`, three rings in `LevelMarks`, two flashes in `GameView`, texts | Logic sits in a pure module. `Math` is allowed here. The new key is inserted into the positional string `TOOL_KEYS` (`EditorModel.java:92`) at the enum's position, so `BLOCK` and later tools keep their keys. See B1. |
| `client-gdx` | Only `RenderProbe`, `GameRenderTest` and a probe level (test sources) | Still thin. No main code changed. |
| `lab` | A stone through a mouth in `WorldScene` | A tool, outside the game. |
| `ai`, `session`, `desktop` | Unchanged in main code | Still compiles against the sealed `SimEvent`. |
| build, `archtest` | Unchanged | No file under `archtest/`, `build-logic/` or any `*.gradle.kts` is in the diff. No rule is turned off or weakened. `moduler.md` needs no change, because no dependency was added. |

## Findings

### B1 (Brist): the client looks up a loose object by an event's index after every step of the frame

**What.** For `WentThrough` with `Mover.FREE_BODY`, `GameView` sizes the flash with `view.freeBody(through.moverIndex()).radius()` (`client-core/.../internal/GameView.java:432`). But `view` is the world after all of the frame's steps, while the index is the one the object had in the step where it passed:

- `GameMatch.frame` collects the events of `match.advance(seconds, …)` and only then calls `picture.update(match.view(), …, events, …)` (`GameMatch.java:589-599`);
- `Match.advance` runs steps in a loop (`session/.../api/Match.java:171`). At 120 steps a second, a 60 Hz frame has two steps;
- an index is not stable. `FreeBodies.remove` moves the last object into the hole and sets `defs[count] = null` (`sim/.../internal/FreeBodies.java:361-393`);
- `WorldView.freeBody` does not check the index: `World.java:1192` → `FreeBodies.state` → `defs[i].id()` (`FreeBodies.java:404-406`).

**Consequence.** Suppose the object that went through is the last in the list, and any loose object anywhere is destroyed in a later step of the same frame (debris, a crate, a mine). `defs[index]` is then null, and the picture throws a `NullPointerException` in the middle of a match. If another object only moved into that index, the flash gets the wrong size.

This is the first event-driven use of `view.freeBody(index)` in the client. `Jumped` reads `view.ship(slot)`, and ship slots are stable.

**Fix.** `WentThrough` is not frozen (`granssnitt.md`), so it can carry the radius of what went through. Alternatively, `GameView` can check `moverIndex < view.freeBodyCount()`. A test in `client-core` can check this by machine: one frame of two steps, where a stone at the last index passes in the first step and another loose object is destroyed in the second.

### B2 (Brist): `Simulations.check` does not say that it checks wormholes

**What.** The public Javadoc of `Simulations.check(LevelDef, TuningSet, int)` lists what makes a level unplayable (`sim/.../api/Simulations.java:15-42`, "Otherwise it lists: …"). The list was extended for W7 and is meant to be complete. It is not extended with the two new checks:

- each mouth's pair must exist and name it back (`LevelRules.java:319-335`);
- each mouth needs room for its radius plus the largest ship's, clear of walls, doors closed, bodies and the paths of moving bodies (`LevelRules.java:762-775`).

**Consequence.** `0115` moves the pair check out of the format on the grounds that it is "the simulation's check", but the simulation's api does not say so. The editor, or a later tool, reads `Formats.readLevel` as accepting a lone mouth and `Simulations.check` as silent about mouths. It cannot learn without reading `LevelRules` that such a level never starts. CLAUDE.md requires public interfaces to be understandable without the implementation.

**Fix.** Add one bullet for wormholes to the list.

### N1 (Notering): the decision to move the pair check is sound, but the format's documentation still describes the old split

The decision is sound:

- It is how every other name of another object is handled. `EnemyDef.path`, `zone` and `escort`, and `MotherShipDef.path`, are checked in `LevelRules`, and `References` already lists them.
- The editor can save a lone mouth.
- A block may hold one mouth without the format refusing it.
- It stays safe. `LevelChecks.structure` still requires a non-null `pair` and a unique `id` (`LevelChecks.java:677-686`). `LevelRules` runs `structure` first, so its `pair().equals(…)` cannot throw. `NullFieldTest` walks `defaults.json`, which now holds two mouths.

What still describes the old split:

- The Javadoc of `LevelChecks.wormholes` (`LevelChecks.java:674-675`) still says "in pairs that name each other". The method does not check that. It also names only the walls as the simulation's check, not the pair.
- `WormholeDef`'s `@param pair` (`WormholeDef.java:11`) says "which names this one". It does not say that the pair is empty for a mouth not yet paired. The editor writes `""` (`Editor.java:272`), and the format reads it. Compare `EnemyDef`'s "empty for any other".

A reader of the api would assume that every `LevelDef` holds proper pairs.

### N2 (Notering): `Wormholes` relies on the check having run

`Wormholes` leaves `pair[m] = -1` for a mouth whose pair is not found (`Wormholes.java:68-73`). Its `passes` then reads `radius[pair[m]]` (`Wormholes.java:157-158`), which throws `ArrayIndexOutOfBoundsException` if an object reaches such a mouth.

Today this cannot happen. `World` is only built by `Simulations.create`, after the check (`Simulations.java:119`, `:180`). `archtest` keeps `internal` out of other modules, and no `new World(` exists outside `Simulations`.

Since `0115` itself lets an unpaired mouth through the format, a `continue` when `p < 0` would make the sim independent of the order of calls. That is one line.

### N3 (Notering): what a later part must rewrite in level format 10

`0115` repeats `0113`'s two conditions: not frozen until W9b's gate, and nothing ships from `w9b` before it. It does not repeat `0112`'s second point: since the codec refuses a missing field, a later part extends the migration and rewrites every file of the new version in the repository.

Unlike `0112`, which left the shipped ship classes at their versions, `0115` moves 13 shipped levels to version 10. With `defaults.json`, the version 10 sample and the probe level, that makes 16 files:

- `assets/levels/{belagringen,blyklotet,budvagen,depan,harden,jatten,kometbanan,kristallringen,manporten,novan,ovningsfaltet,skuggsidan,sparren}.json`
- `assets/data/editor/defaults.json`
- `format/src/test/resources/levels/v10/minimal.json`
- `client-gdx/src/test/resources/probe/wormholes.json`

Part E (FX_R07.07, "the level format" in `0111`'s table) must rewrite all 16. The tests catch the files in the repository.

They do not catch files outside it. A level or block that a `w9b` build's editor has saved to the home folder is written as `FormatVersion.LEVEL` (`Editor.java:449`, `DataChecks.java:767`). After part E it will be refused, because version 10 then lacks a field. That is acceptable under "nothing ships", but `0115` should say so, as `0112` does.

### N4 (Notering): the reference image is not in the tree

`GameRenderTest.aWormholesMouthsShowAsRingsAndAShipGoingThroughFlashesAtBoth` asserts `game-wormhole.png`. `0115` names it as new, but the file is not in the commit or the tree. `check` (the render tests) fails until the `golden` commit, which comes after `bildgranskare`. That is the order CLAUDE.md prescribes, and part C had the same note (A5).

## What I checked and found in order

- **ADR and documents.** The ADR is in the same commit as the change to `api` and the format (FX_R18.25). `granssnitt.md` updates the rows for `SimEvent`, the level format and `FormatVersion`, and adds a new row for `WormholeDef`, `LevelDef.wormholes`, `ObjectKind.WORMHOLE` and `EditorSession.Tool.WORMHOLE`. What the row says matches the code: the format checks the name, the radius and that a pair is given; the simulation checks pairing and room. The ADR's statements on what passes, when, where it comes out, tethers and the editor match `Wormholes`, `Tethers.snap`, `LevelRules` and `Editor.pairedMouth`. A mother ship is no slot (`MotherShips` Javadoc), and its parts are anchored free bodies with `mother >= 0`, which `Wormholes` skips.
- **One version for the wave.** `FormatVersion.LEVEL` is 10. Its Javadoc and `Formats.LEVEL_MIGRATIONS` name `0115`. `LevelV9ToV10` has a version 9 sample and refuses the field in version 9, as `0113`/`0115` describe.
- **Backwards compatibility.** The 41-value constructor of format 9 is kept with full Javadoc and gives no wormholes, as `0098` keeps earlier constructors. `ObjectKind` is appended. `SimEvent` only gains a permitted record.
- **Nothing in advance.** `Tethers.snap`, `Wormholes.Room`, the `tuning` field and every new api member are used. `WentThrough.mouth` and `pair` are part of the event's account, not unused code.
- **Data in code.** The prototype mouth (radius 40) is in `assets/data/editor/defaults.json`. The sim adds no tuning number. The ring strengths `{0.7, 0.4, 0.2}` in `LevelMarks` are drawing constants beside `ZONE`, `REACH` and `DoorMarks`' constants, which is how the module already does it. No finding.
- **Searching the diff.** I looked for `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, `System.out` and `@Disabled`. They appear only in `client-core` (`Math.max`, allowed), `lab` and tests.
- **`./gradlew quick`** in the worktree: exit 0, `kravCheck: 414 requirements, 273 done, 365 cited by tests`. Wall time was 3 min 55 s, including a cold compile in a fresh worktree, so this run says nothing about the 90 s limit.

## Not checked

- The lab's state sum `0x1e14f245d0ef8b0a`, which `0115` says is unchanged. I did not run `./gradlew labb`.
- That libGDX's `Input.Keys.toString(Keys.PERIOD)` gives `"."`, so that the key `.` reaches `EditorModel` from `EditorScreen.java:223`. This is assumed, not run.
- That a carried flag, ball or crystal is out of the free-body list while it is carried (`0115`, "What passes").
- Whether `Wormholes` places the object correctly, and how wormholes play. That belongs to `flyglabb-domare` and the human check.
