# 0071 Missions built in the editor, and the test play's panel

**Status:** in force. 2026-12-03. Wave W7, part B: building and test playing missions in the editor. This note decides the format's half: `format.api` gains `MissionFields` (the table of a mission's fields) and `Formats.writeMission`; `MissionChecks` reads the table. The mission format stays version 1, and no file changes. The editor's half comes in its addenda, as it is built. Written in English at the customer's request.

## Context

ADR 0067 built the mission system in the simulation and left for later parts of W7 "the editor's forms and test-play panel (FX_R01.11, FX_R11.11, .16, .19, .21, .28) and the rename half of FX_R10.12". This part builds them, except the campaigns (FX_R11.19), which part A builds with its campaign format:

- **FX_R11.11:** goals and events built in forms with drop-down lists, where objects are chosen by clicking them in the level;
- **FX_R11.21:** the test play has a panel that shows the events set off, in order, the counters' values and the goals' state, and where an event can be set off by hand;
- **FX_R11.16:** the test play shows time, fuel, top speed and damage, as a basis for star limits and records;
- **FX_R11.28:** a test play can start from a checkpoint with its saved mission state;
- **FX_R10.12:** goals and events name objects by the names they have in the editor; when an object is renamed every reference follows, and when it is removed the editor warns;
- **FX_R01.11, FX_R10.14:** missions are built in the editor without programming, and nothing in a mission needs it.

The rule for this part: a form's lists and choices come from the format's own value lists, not copies in the editor. The format had them, but private: which fields each type of goal, trigger, condition and action uses (`MissionChecks.goalFields` and the like, for the refusal of a field the type does not use), the words of each option (inline in the check), and what each field that names something names (inline in the check of references). The editor needs all three.

## Decisions

### The table of a mission's fields (`MissionFields`)

- **One public table in `format.api`**, read by the format's check and by the editor. For each part with a type (`MissionDef.Goal`, `Trigger`, `Condition`, `Action`):
  - `types(part)`: the part's `TYPES`;
  - `always(part)`: the fields every type uses (a goal's `id`, `type` and `text`; the others' `type`);
  - `used(part, type)`: the fields the type uses besides those, a goal's common settings (`required`, `hidden`, `timeLimit`, `fuelLimit`) among them;
  - `choices(part, type, field)`: the words of a field of fixed choices: the type, a trigger's or an action's option, a condition's comparison, and the level of difficulty a condition asks for;
  - `naming(part, type, field)`: what a field that names something names (`Naming`: words for the messages, and the lists it chooses among, `Among`), or null.
- **`Among`** is what a name is chosen among: kinds of the level's objects (zones, gates, pads, walls, bodies, bodies in orbit, gravity points, pickups, cargo, doors, turrets, computer ships, and the four sets the check already used: what an event may move, what moves, every ship and object, and what can be destroyed), the groups of the level's computer ships, the mission's own counters, flags, timers, texts and goals, and the game's sounds. `Among.names(mission, level)` lists the names there are, in the order of the level's and the mission's lists; `objects()` says whether they are objects of the level, each with a name of its own there, which is what the editor renames.
- **The game's sounds** are among the lists, but the format does not know them: `names` is empty for them, and the format's check passes them over, as before. The game knows them (`Sound`), and checks a shipped mission's sounds at start (ADR 0067).
- **The check reads the table:** a field a type does not use is refused by `used`, an option or comparison not among `choices` is refused, and `references` looks every field that names objects or groups up by `naming`, in a loop over the table rather than a case per type. Every message is as before. The check of the mission's own names (a counter, flag, timer, text or goal that is there) stays in `structure`, which knows the cases where a name may be empty (a time trigger without a timer).
- **A test ties the table to the records:** every field of each part is in `always` or in `used` for some type, so a field added to a part (part A may add star limits) fails the test until the table gives it a place; every name the sample mission holds is among the names its field's `naming` lists in the sample level, and the check finds none missing.

### Writing a mission (`Formats.writeMission`)

- The editor saves a mission through the format's writer and opens it through its reader. `writeMission` writes the current version as readable JSON, as `writeLevel` does, and refuses a mission that says it is of another version. A mission written reads back equal (`MissionFieldsTest`).

## Consequences

- **What the tests show** (`MissionFieldsTest`, and `MissionFormatTest` as before): the table names every field; the choices are the words the format takes; what a field names is what the check looks it up among; a mission written reads back equal. The format's own tests of the check pass unchanged.
- **No file changes;** the mission format stays version 1.

## Addendum, 2026-12-03: the mission in the editor's document

Changes `editorcore.api`: `LevelDocument` holds the mission the level is edited with (`mission()`, `open(mission, missionName, level, levelName, defaults)`, `missionFile`, `missionFileName`, `saved(level, mission)`); `Edit` gains `SetMission`, `SetMissionField`, `AddMissionEntry` and `RemoveMissionEntry`; `EditorDefaults` gains `MISSION_FILE`, `withMission`, `newMission`, `missionTemplate`, `hasMission` and `missionPart`; `LevelCheck.check(level, mission, play)`. A new data file, `data/editor/mission.json`, a mission of format 1.

- **The mission is part of the document's history.** A mission lies in a file of its own and names its level (ADR 0067), but it is edited with the level, in the same document and the same undo: an edit of the level that renames what the mission names, and its undoing, change both as one step. Opening a mission opens its level with it; `file` gives the level's bytes and `missionFile` the mission's, which the format checks by itself (`MissionChecks.structure`) and writes (`Formats.writeMission`), so that a mission saved reads back equal. What the mission names in the level does not stop the saving, as a level's errors of play do not: the check lists it. `saved(name)` marks only the level saved; `saved(level, mission)` both.
- **The mission's edits, by path.** `SetMissionField` sets a field by its path in the format, as `SetLevelField` does a level's: `"goals.2.place"`, `"events.0.when.zone"`, `"events.0.actions.1.option"`, `"start.lives"`. `AddMissionEntry` and `RemoveMissionEntry` add an entry to a list (goals, events, an event's conditions and actions, texts, counters, flags, timers) and remove one. An entry removed leaves what names it naming one that is missing, as a removed object does in the level; the check lists it.
- **A part given another type** keeps the fields both types use alike (a field that names something only when it names the same, so that a goal to reach made a goal to hold does not keep a gate as its place), takes for each other field the type uses the defaults' value for that type, with no name chosen, and empties every field the type does not use, which the format refuses (`MissionFields.used`). This is the rule a computer ship's behaviour follows (ADR 0066), from the format's table.
- **Renaming (FX_R10.12, its rename half).** An object of the level renamed (`SetField(…, "id", …)`) is renamed in every field of the mission that names objects of the level (`MissionFields.Naming.objects()`): the level's names are unique among all its objects, so a field that holds the old name names that object. A group renamed (`RenameGroup`) is renamed where the mission names a group. A goal, text, counter, flag or timer of the mission renamed is renamed where the mission names it; an empty name, or one another of its list has, is refused. An event's name is named by nothing.
- **What a new mission and its parts start as** is data, `data/editor/mission.json`, read with the level's defaults (`EditorDefaults.withMission`): its own fields are a new mission's; its first goal, event, text, counter, flag and timer give a new one's name (with the first number free, as a placed object's) and values; and its first part of each type is what a part given that type takes. It must have a goal, trigger, condition and action of every type, or the game does not start, naming the file. Names of the level and the mission in it are not taken over: the builder chooses them. The game's sound in its sound action is kept.
- **The check with the mission (FX_R10.12, its warning half; FX_R11.12, its goals).** `LevelCheck.check(level, mission, play)` lists the level's problems and the mission's, each an error that begins with `mission: `: the format's check of the mission by itself (its first problem), each name it holds that the level lacks or has of another kind (`MissionChecks.references`), and the simulation's check of the mission played on the level under each rule set (a checkpoint in a wall; the level's start point, which a level made only for missions is checked for here). So an object the mission names that is removed from the level is listed at once.

**What the tests show** (`MissionDocumentTest`): the shipped mission opened with its level, edited, saved and read back equal, and undone; parts given other types; new entries named and emptied of the defaults' names; entries removed; an object, a group, a goal, a text and a counter renamed where the mission names them, as one step with the level's rename; an object the mission names removed and listed by the check; the defaults refused without an example of every type.
