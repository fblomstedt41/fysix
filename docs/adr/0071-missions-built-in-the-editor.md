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
