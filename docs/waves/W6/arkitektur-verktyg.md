# W6 architecture review: the editor's paths, groups and waves, and a wave's coming in

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Worktree: `agent-a4fa280e827097282`.

Scope: the five commits on top of `328fa54`:

- `b94901d` test(ai): crash over fire, fire over a pad, at every level
- `4e58784` test(client): the enemies fly at the level chosen, drawn as their class
- `12ebba9` feat(editor): paths, groups and waves; a ship's behaviour chosen
- `b9906c8` feat(client): a wave's coming in is shown and heard
- `f1c6a63` docs: what W6's last part leaves, its images and its questions

Decision note: `docs/adr/0066-the-editors-paths-groups-waves-and-behaviours.md`. This report is the only file I wrote.

Severities: **Hinder** (the gate may not be passed), **Brist** (to be fixed in this wave), **Notering** (a note).

## Verdict

I found no Hinder.

- **The rules hold.** `editor-core` keeps its determinism rules: `archtest` passes, and the new code adds no `Math`, unordered collections, clock, randomness, threads or mutable statics; it uses `LinkedHashMap`, `List.of` and reflection in declaration order. The `api`/`internal` split is kept.
- **Commits and decision note.** Each commit that changes an `api` package or a file format carries ADR 0066 (`12ebba9`, `b9906c8`). The ADR matches the code on every point I compared.
- **Separate from the simulation.** Nothing new writes to the simulation. The wave's line and sound only read `SimEvent.WaveBegan`.
- **The tuning value follows the convention.** `waves.bannerSeconds` is added the way W4's client values were (see the section on the tuning format).
- **An improvement.** The old panel guessed that "an optional text field names a body". The schema now says it outright (`SchemaField.names`). Renaming and copying go by one table in `editor-core` (`References`).

There is one Brist:

1. **B1. The rule of which field a behaviour uses lives in `client-core`, as a second copy of the simulation's rule.**
   - **In `client-core`.** `PropertyRows.BEHAVIOUR_FIELDS` and `EditorModel.behaviour` decide which name a computer ship's behaviour uses, and clear the others when the behaviour changes.
   - **In `sim`.** `LevelRules.references` holds the same rule. Nothing ties the two copies together.
   - **In `editor-core`.** Through its API, a change of behaviour leaves the old name behind; I ran this. Yet a rename and a copy keep names right.

The Noteringar (N1–N8) are below.

## What I checked, and how

**Checked myself (read, run or seen):**

- **Read in full:**
  - ADR 0066, and the parts of 0034, 0058, 0062 and 0064 that this part relies on: what counts as an addition to `AudioPort`, that `editorcore.api` is not frozen, and that tuning format 6 grows until the W6 gate;
  - the diff of all five commits for `editor-core/src/main`, `client-core/src/main` and `format/src/main`;
  - the new `GroupRows` and `References`;
  - `docs/arkitektur/granssnitt.md` and `moduler.md` (their diffs and the rows they touch), and `material.md`;
  - the data diffs: `tuning.json`, `editor/defaults.json` and `sounds/wave.json`;
  - the test diffs of `SchemaTest`, `TransformTest` and `ComputerShipsTest`.
- **Read for context:**
  - `LevelRules.references` and `named` (`sim`);
  - `LevelChecks`, for the least number of points;
  - `TuningV3ToV4`, `TuningV4ToV5` and `FormatsTest.aTuningFileFromWaveFiveGetsTheValuesOfWaveSix`;
  - `ClientTuning.POSITIVE` and `problem`;
  - `Texts.format`, `Shapes.box`, `ObjectList.all`, `Editor.setLevelField`, `RecordFields.NULLABLE` and `EditorSession.PropertyRow`;
  - `client-gdx`'s `PropertyPanel`, for its use of row paths;
  - `ArchitectureTest`, for which rules hold `editor-core` and `client-core`;
  - the start of `PathsAndGroupsTest` and of `EditorShipsTest.aShipsBehaviourIsChosen…`, and the imports of `BotPriorityTest` and `AlteredView`.
- **Ran `./gradlew quick --rerun-tasks` once.** All 85 tasks ran; BUILD SUCCESSFUL in 1 min 14 s (74.5 s real), under the 90 s limit, exit 0. `kravCheck` reported 409 requirements, 145 done, 221 cited by tests. Counted from the JUnit XML, with 0 failures, 0 errors and 0 skipped in every module:

  | Module | Tests |
  |---|---|
  | `format` | 60 |
  | `sim` | 290 |
  | `ai` | 50 |
  | `session` | 32 |
  | `client-core` | 278 |
  | `client-gdx` | 10 |
  | `editor-core` | 76 |
  | `archtest` | 27 |
  | `lab` | 13 |
  | `desktop` | 9 |
  | `testkit` | 3 |

  `git status` was clean before and after.
- **Ran two probes against the classes that run had just compiled.** I used Jackson 2.23.0 from the Gradle cache. The sources (`Probe.java`, `Probe2.java`) are in my scratchpad, not in the repository. They read the shipped `assets/data/editor/defaults.json` and did the following:
  - (Q1) `Schema.field(LevelDef.class, "waves.0")` returns path `waves.0`, value type `List`, element type `WaveDef`. `"waves.0.pause"` gives `double`.
  - (Q2) `Edit.SetLevelField("waves.0", new WaveDef(["b"], 7))` is accepted, and the wave is replaced whole.
  - (Q3) `Edit.SetField(wall, "points.0", new Point(150, 50))` is accepted and moves the corner. With a left–right mirror on, `SetField(path, "points.0", …)` and `MovePoint(path, 0, …)` give the same image (`Probe2`).
  - (Q4) A ship given `behaviour = path`, `path = path-1`, then `SetField(ship, "behaviour", "hunt")` through `LevelDocument`, is left with `behaviour=hunt path='path-1'`.
  - (Q5) `Edit.RenameGroup("g1", "g1")` is accepted.
- **Grepped the diff:**
  - added lines, for `@Disabled`, `assume`, `@Tag`, `@SuppressWarnings`, `spotless:off`, `System.out`/`err` and `printStackTrace`. None found;
  - added lines in `editor-core` and `format`, for `HashMap`, `HashSet`, `Set.of`, `Map.of`, `Math.`, `Random`, `Thread`, `stream()`, `parallel`, `hashCode`, `System.` and `sort`. Only `LinkedHashMap` found;
  - every added `static` in production code. All are `final`, methods, or immutable `List.of`/`unmodifiableMap`/`singletonMap`, except the two `double[]`/`String[]` arrays in `TuningV5ToV6`, which were there before;
  - `client-core/src/main` outside `EditorTexts`, for string literals of the form `XxxDef.field`. It found `"EnemyDef.ship"` and `"WaveDef.groups"` (`PropertyRows.java:160, 166`).
- **Grepped the tree:**
  - for production uses of every new public element: `ObjectKind.drawn` (`Editor.java:341`), `fewestPoints` (`EditorPointer.java:287`), `References.named`/`renamed` (`Schema`, `Editor`), and `Sound.WAVE` (`AudioDirector:186`);
  - for every place that maps a behaviour to a field (`EnemyDef.PATH/GUARD/ESCORT`);
  - for `Sound` ordinals (none);
  - for production readers of the tuning file (`GameData`, `LabFiles`, `Lab`, all from `assets`).
- **Checked that the build is unchanged.** `git diff --stat 328fa54..HEAD` over `*.gradle.kts`, `build-logic`, `archtest`, `tools`, `gradle`, `client-gdx` and `desktop` is empty. No rule is turned off or weakened. One exemption was removed: `SchemaTest.AWAITING_TOOLS` (the earlier review's N10).

**Assumed, not checked:**

- **`./gradlew check`, the render tests and the slow tests.** I did not run them. ADR 0066 says `check` fails two render tests (`editor.png`, `lab-screen.png`) whose references were not renewed. See N8.
- **The sound.** That `sounds/wave.wav` is what `./gradlew sounds` makes from `wave.json`: I did not rerun the synthesis. How it sounds I cannot hear.
- **`EditorShipsTest`, `TextWalkTest` and `WavesGameTest` beyond the parts named above.** I read their imports (no `internal`) and their `@Krav` lines, not every assertion.
- **Requirement statuses.** These are the `kravrevisor`'s.
- **The earlier reviews' Brister.** I did not recheck B1–B4 of `arkitektur-fiender.md`. This part's diff does not touch the files they name.

## State per module

| Module | State after `f1c6a63` |
|---|---|
| `format` | Only `TuningV5ToV6` changed: `waves.bannerSeconds` = 3 added to the names and values a version 5 file gets. No record or `api` change. |
| `sim` | **Not changed.** The reference sums cannot have moved, and `DeterminismTest` and `MatchDeterminismTest` pass in my run. |
| `ai` | **Production code not changed.** In tests:<br>- `BotPriorityTest` and `AlteredView`, a test's implementation of `WorldView` that adds shots and sets one ship's hull and shield;<br>- `ComputerShipsTest`: the guard's test moves the player 350 e from the guard's way in.<br>`BotPriorityTest` reads `ai.internal.DuelBot.Doing`, as `BotFlightTest` already does. |
| `session` | **Not changed.** |
| `editor-core` | **New in `api`:**<br>- `ObjectKind.PATH`, `drawn()` and `fewestPoints()`;<br>- `Edit.AddPath` and `Edit.RenameGroup`;<br>- `SchemaField.names`;<br>- `Schema.field` reads a list entry by place.<br>**Wider meaning:** `AddPoint`/`MovePoint`/`RemovePoint` take a path. `SetField` on `id` renames the names other objects hold, and `Copy` points copies at copies.<br>**New in `internal`:**<br>- `References`, the table of fields that name an object;<br>- `RecordFields.get`/`with` take list places;<br>- `Editor.renameGroup` and `addPath`;<br>- `Transforms` keeps a mirrored path's order.<br>**Rules:** `editorLogicComputesTheSameEverywhereAndKeepsNoStaticState` holds, and it passes. Reflection stays in `RecordFields`, `Schema` and now `References`. |
| `client-core` | **New in `api`:** `EditorSession.Tool.PATH` and `GROUP`, and `Sound.WAVE`, an addition under `0034`.<br>**New in `internal`:**<br>- `GroupRows`, the group panel and the clicks of the group tool;<br>- `PropertyRows`, which offers names by `SchemaField.names`, shows only the behaviour's field, and shows a list of records with each entry by number;<br>- `EditorModel`, with the group in hand, the waves' count and groups, and the change of behaviour (B1);<br>- `EditorPointer`, which draws and hit-tests a path;<br>- `EditorCanvas`, which draws paths and rings the group's ships;<br>- `GameView`, with the wave's line, and `AudioDirector`, with the wave's sound;<br>- `ClientTuning`, which takes `waves.bannerSeconds`.<br>**Separation:** everything reads `WorldView`/`SimEvent` and edits through `LevelDocument.apply`. Nothing reaches the simulation in any other way. |
| `client-gdx`, `desktop` | **Not changed.** The new tools, panels and rows reach the window through the existing `EditorSession` rows, which `PropertyPanel` treats as opaque keys. No game logic moved there. |
| Build | **Not changed.** No rule turned off. One test exemption removed (`AWAITING_TOOLS`). |
| Docs | **Updated:**<br>- ADR 0066, and 0065's status line;<br>- `granssnitt.md`: the rows for `TuningSet`, `LevelDocument`/`Edit`, `Schema`, `AudioPort`/`Sound` and `EditorSession`;<br>- `moduler.md`: the `client-core` and `editor-core` rows;<br>- `material.md`: two sound files.<br>Small gaps in N7. |

## ADR 0066 against the code

These points match:

- **The path tool:**
  - drawn point by point, fastened like a wall's corners;
  - Enter ends it open, a click on its first point ends it as a loop once it has three points, and Delete and Esc work as described;
  - fewer than two points are refused in the status line;
  - its points are edited like corners. An open path has no closing side, both for hit-testing and for adding a point;
  - `AddPath` is one step;
  - a mirrored path keeps its order;
  - it is drawn in the computer's colour at 0.55, with dots and an arrow on its first side;
  - the defaults have an example path.
- **Behaviours:**
  - the five behaviours as a choice;
  - names chosen among the level's objects of the kind, with the object itself left out, "none" first, and a missing name still offered;
  - only the behaviour's field shown, or one still set;
  - a change of behaviour clears the other names in the same step;
  - the class is chosen among `GameData.enemyShips`.
- **References:**
  - `SchemaField.names` for `OrbitDef.around`, `EnemyDef.path`, `zone` and `escort` from one table (`References.ALL`);
  - a rename and a copy follow that table.
- **The group tool:**
  - a click toggles membership, and a click on anything else says to click a ship;
  - the group in hand is chosen in the order the ADR gives;
  - `RenameGroup` covers ships and waves and refuses an empty name, a name another group has, and a group nothing has.
- **Waves:**
  - shown when the level is for the mode Waves or already has waves;
  - more waves copy the last, or make a first that sends every group with no pause;
  - a level with no group is told to make one first;
  - a wave's groups keep their order;
  - a list entry is reached by its place.
- **The wave's coming in:**
  - one more line in the display while `waves.bannerSeconds` lasts, and only for the wave under way;
  - `Sound.WAVE` played from no side at full strength;
  - `wave.json` is a sawtooth from 330 to 990 Hz over 0.9 s, of the category `effect`, at priority 8. That is below the explosion (9) and the hull warning (9).

Nothing contradicts the code. What the ADR leaves out is listed in N2, N3 and N7.

## The tuning format's new value

It follows the convention, as W4's client values did (`0048`, `TuningV3ToV4`):

- the value is in `assets/data/tuning.json`;
- `TuningV5ToV6` gives a version 5 file the shipped value;
- `ClientTuning` lists the name and reads it;
- the simulation never reads it;
- `granssnitt.md`'s `TuningSet` row names it.

Version 6 is unfrozen until the W6 gate (`0062`, `0064`), so a new name does not need a new version. `FormatsTest.aTuningFileFromWaveFiveGetsTheValuesOfWaveSix` requires that a migrated version 5 file equal the shipped values, name for name and value for value. It passes, so the migration's `3` cannot drift from the file's `3` without a failing test.

Two points of detail, neither a finding:

- **Zero means "never shown".** `waves.bannerSeconds` is not in `ClientTuning.POSITIVE`, so 0 is allowed and means "never shown". That is a defensible reading.
- **No player data is at stake.** The game reads the tuning file only from `assets`. No player-written tuning file of version 6 can lack the new name.

## Findings

### B1. Which field a behaviour uses, and clearing the others, live in `client-core`, as a second copy of the simulation's rule (Brist)

- **What:** the rule "a ship that follows a path names a path, a guard a zone, an escort a ship, and no ship names what its behaviour does not use" now has two independent sources:
  - `sim`: `LevelRules.references` (`LevelRules.java:136-150`) reports a name set for a behaviour that does not use it ("only for the behaviour that uses it; empty").
  - `client-core`: `PropertyRows.BEHAVIOUR_FIELDS` (`PropertyRows.java:124-131`) maps `path`→`"path"`, `guard`→`"zone"` and `escort`→`"escort"`. `PropertyRows.shown` (`:115-121`) uses it to hide rows. `EditorModel.behaviour` (`EditorModel.java:872-884`) uses it to clear the other names in the same step.

  `editor-core`, which ADR 0058 and `moduler.md` make the home of "banredigerarens logik utan fönster", holds neither copy. Its `References` table knows *what kind of object* each field names, not *for which behaviour*.
- **Seen (probe Q4):** through `LevelDocument.apply`, `SetField(ship, "behaviour", "hunt")` leaves `path='path-1'`. The simulation's check then reports the ship. The same API keeps names right on a rename and a copy (`Editor.setField`, `Editor.copy`, by `References`).
- **Why it matters:**
  - **Two copies drift.** A behaviour or a reference field added in a later wave (W7's missions, W8's mothership) must be added in `sim` and in `client-core`, and nothing fails when only one is changed. With a new behaviour that names something, the panel would hide the new field's row whenever it is empty: `uses` is `null`, so the row is never shown. The builder could then never set it.
  - **The logic is in the window's module.** Any other user of `editor-core`, such as its own tests, W7's mission tools or a level converter, must clear stale names itself or produce levels its check refuses. That is inconsistent with how the same API handles renames.
  - **The `client-core` copy is rule logic, not presentation.** It decides what the level file holds after an edit.
- **Fix:**
  - (preferred) Put the table in `format`, next to the behaviours, for example `EnemyDef.uses(String behaviour)` returning the field's name or `""`. Use it in `LevelRules.references`, in `editor-core` and in `PropertyRows.shown`. Move the clearing into `Editor.setField`: when an `EnemyDef`'s `behaviour` changes, the names the new behaviour does not use are emptied in the same step, as a rename carries its references. This is a `format.api` addition, so it needs a line in a decision note and in `granssnitt.md`.
  - (lesser) Keep it in `editor-core`: a `behaviour` column in `References.Reference`, the clearing in `Editor.setField`, and an `editorcore.api` query the panel asks. `LevelRules` keeps its copy, so pair this with the test below.
- **Rule proposed:** a test in `editor-core`, which has `sim` on its class path. For every behaviour in `EnemyDef.BEHAVIOURS` and every `References` entry on `EnemyDef`, set the field to an existing object of its kind. Then require that `Simulations.check` reports it exactly when the shared table says the behaviour does not use it. Also require that `SetField(behaviour)` through `LevelDocument` never leaves a name the check reports. This ties the copies together whichever fix is chosen.

### N1. Two fields that name something are recognised by their key in `client-core`, not by the schema (Notering)

- **What:** `SchemaField.names` is an `ObjectKind`, so it can say "names a path" but not "names a ship class" or "names a group". `PropertyRows.fieldRows` therefore recognises `"EnemyDef.ship"` (`PropertyRows.java:160`) and `"WaveDef.groups"` (`:166`) by their keys. They are the only two such literals in `client-core/src/main` outside the texts table (my grep). In the same spirit, `pointsWord` (`:221`) and `field.type().equals("PathDef")` (`:251`) pick "points" over "corners" by type name.
- **Why it matters:** the schema is meant to be the one description of the format's fields that the panel is built from (`0058`). A renamed or new field of this sort silently becomes a text row. `EditorShipsTest` would catch these two today, since it requires a choice row for `ship`, but not a new one.
- **Suggestion:** widen what `names` can say, for example to a small record or enum that adds `SHIP_CLASS` and `GROUP` to the object kinds. Then the panel decides by the schema alone.
- **Rule proposed:** a `client-core` test using `testkit`'s `JavaLiterals`: no string literal naming a format field (`[A-Z]\w*Def\.\w+`) in `client-core/src/main` outside `EditorTexts`. Today it would report exactly the two above.

### N2. List places reach more than the Javadoc says, and `Schema.field` describes a whole entry as the list (Notering)

- **What (seen, Q1–Q3):** `RecordFields.withEntry` (`RecordFields.java:97-113`) also accepts a path that ends at the entry. That gives two undocumented abilities:
  - `SetLevelField("waves.0", aWaveDef)` replaces a wave whole;
  - `SetField(wall, "points.0", aPoint)` moves a corner, a second way to do what `MovePoint` does. The mirror image follows; I ran it.

  Neither has a caller in production or in a test. `Edit.SetLevelField`'s Javadoc names only "a list … set whole, or one of its records' fields by its place", and `Edit.SetField`'s names no list places. `Schema.field(LevelDef.class, "waves.0")` returns the `waves` field (`valueType` `List`), not a `WaveDef`. `Edit`'s class Javadoc says "the Schema lists" the paths, so the two disagree on what `waves.0` is.
- **Why it matters:** this is a public meaning that nothing documents or tests, of the kind FX_R18.11 asks to keep out. The `Schema`/`RecordFields` mismatch will mislead the first caller that asks the schema about a path it then sets.
- **Suggestion:** refuse a path that ends at a list place, both in `RecordFields.with` and in `Schema.field`. Only fields *of* an entry should be reachable. Otherwise, document it in both `Edit` records and make `Schema.field` return the element type.
- **Rule proposed:** a `SchemaTest` case. For every path `RecordFields.with` accepts on the shipped defaults, `Schema.field(path).valueType()` must be the class of the value at that path.

### N3. `EditorSession.PropertyRow.path` is documented as a level-format path, which the group panel's rows are not (Notering)

- **What:** `PropertyRow`'s Javadoc says `path` is "the field's path in the level format" (`EditorSession.java:39`). With the group tool in hand, the rows' paths are `group`, `groupName`, `groupShips` and `groupWaves` (`GroupRows.java:22-31`). `group` is also a real field of `EnemyDef`, with another meaning. The `waves` row is a format path, but a number typed there sets the *count*, not the field.
- **Why it matters:** `client-gdx` treats the path as an opaque key (`PropertyPanel.java:63, 90, 185`), so nothing breaks today. But the public interface is no longer understandable from its own documentation.
- **Fix:** one sentence in `PropertyRow`. The path is the row's key, given back on an edit: a field's path in the level format, or a name of its own for the group tool's rows.

### N4. "The level's groups" is defined in two modules, and W7's events will touch three places (Notering)

- **What:** the groups of a level are computed in `client-core` as `EditorModel.groups(level)` (`EditorModel.java:747`): the ships' groups, then the waves' groups. They are computed again inside `Editor.renameGroup` (`Editor.java:183`), where the result decides what is refused. `0066` says W7's events will also send groups. Three places will then need the change, and nothing points from one to the others:
  - `RenameGroup`, so that events are renamed too;
  - `EditorModel.groups`;
  - `EditorTexts.ENTRIES` (`EditorTexts.java:29`) for any new list of records in `LevelDef`. `PropertyRows` calls `texts.format(EditorTexts.ENTRIES.get(key), …)` (`PropertyRows.java:176`), which throws `IllegalArgumentException` when the key is missing (`Texts.format`).
- **Suggestion:** a public `editor-core` query, the level's groups in order, used by both. Name the three places in 0066's consequences for W7. The text walk should catch the third when W7 adds its lists.

### N5. `ObjectKind.fewestPoints` restates the format's least numbers of points (Notering)

- **What:** `fewestPoints()` returns 3 for a polygon and 2 for a path (`ObjectKind.java:110`). The format's checks say the same: `LevelChecks.java:136-137` (walls), `:174` (zones) and `:376` (paths). There is no shared constant, and the test only asserts `2` (`PathsAndGroupsTest.java:95`).
- **Why it matters:** two sources of one rule. If the format ever relaxes or tightens it, the window will refuse or allow drawings the file disagrees with.
- **Rule proposed:** an `editor-core` test that, for each kind with `drawn()`, saves a level whose object has `fewestPoints() - 1` points and expects `Formats` to refuse it, and with `fewestPoints()` points expects it to pass.

### N6. A group's default name follows the interface language; every object's comes from the defaults file (Notering)

- **What:** a new group is named from the texts, `editor.groupBase` (`EditorModel.java:767`), so `grupp-1` in Swedish and `group-1` in English. Every new object is named from `data/editor/defaults.json` (`path-1`, `enemy-1`), whatever the language. The ADR says so.
- **Why it matters:** a name written into the level file depends on the builder's interface language, which no other name in the file does. Two builders sharing a level will see mixed group names. It is harmless to play.
- **Suggestion:** take the base name from the editor's defaults, like the objects' names, or confirm the choice with the customer.

### N7. Small documentation gaps (Notering)

- **ADR 0066's status line** lists the new `api` elements but not the changed meanings:
  - `Schema.field` and `Edit.SetLevelField` with list places;
  - `AddPoint`/`MovePoint`/`RemovePoint` on paths;
  - `SetField` and `Copy` carrying references.

  All four are in its body, so the decision is recorded. The summary is incomplete.
- **`moduler.md`, `client-core` row:** names `GroupRows` and the tools, not the wave's line or `Sound.WAVE`. `granssnitt.md` has the sound.
- **Undocumented behaviours:**
  - `EditorModel.MOST_NEW_WAVES = 20` (`EditorModel.java:897, 912`) caps how many waves one number adds. It is a sensible guard, but neither the ADR nor the help text mentions it;
  - `RenameGroup` to the same name is accepted as an empty step (Q5).

### N8. `./gradlew check` is red by the ADR's own account (Notering)

- **What:** ADR 0066 says two render tests fail, `editor.png` (two more tool buttons, and the help line wraps) and `lab-screen.png` (71 values below the first screenful). No reference was renewed. I did not run `check`.
- **Why it matters:** the gate needs `check` green or the references renewed after `bildgranskare` has passed them, in a `golden` commit. This is for the image reviewer and the customer, not a finding against the architecture.

## Rules proposed, in short

| Rule | Catches |
|---|---|
| `editor-core` test: for every behaviour × every `EnemyDef` reference field, `Simulations.check` reports the field exactly when the shared table says the behaviour does not use it. `SetField(behaviour)` through `LevelDocument` leaves no reported name | B1 |
| `client-core` source test (`JavaLiterals`): no `XxxDef.field` literal in `client-core/src/main` outside `EditorTexts` | N1 |
| `SchemaTest`: for every path `RecordFields.with` accepts, `Schema.field(path).valueType()` is the type of the value there (or whole entries are refused) | N2 |
| `editor-core` test: for each `drawn()` kind, `fewestPoints() - 1` points are refused by `Formats` and `fewestPoints()` points pass | N5 |
