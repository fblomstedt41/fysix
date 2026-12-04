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

**What the tests show** (`MissionDocumentTest`): the test mission (`missions/prov.json`, a test file since `docs/adr/0073`) opened with its level, edited, saved and read back equal, and undone; parts given other types; new entries named and emptied of the defaults' names; entries removed; an object, a group, a goal, a text and a counter renamed where the mission names them, as one step with the level's rename; an object the mission names removed and listed by the check; the defaults refused without an example of every type.

## Addendum, 2026-12-03: the mission tool's forms (FX_R11.11)

Changes `clientcore.api`: `EditorSession.Tool.MISSION` (key J), `EditorSession.Kind.BUTTON` (a row that is a button: choice 0 presses it) and `EditorSession.mission()`. `client-gdx` shows a button row as a VisUI button; nothing else in the window changes, since the mission's forms are rows of the property panel.

- **The mission tool** (`Uppdrag`/`Mission`, key J) shows the mission's forms in the property panel, one part at a time: the first row chooses the part in hand, the mission itself, a goal, an event, or the texts and names. Buttons add a goal or an event and put it in hand, add a condition or an action to the event in hand, add a text, counter, flag or timer, remove what they stand beside, and take the mission away. A level without a mission is offered one (`Nytt uppdrag`), which also gives the level the mode `mission` in the same step; until the level is saved, the mission names the own file the level's name makes.
- **Every choice is a drop-down list from the format's own lists:** a part's type among `MissionFields.types`, in the format's order; an option, a comparison and a level of difficulty among `MissionFields.choices`; a field that names something among `MissionFields.naming(...).names(mission, level)`, the level's objects of the kinds it takes, its groups, the mission's own names, with none first, and the game's sounds for a sound. A field that names a list (the objects to destroy, protect, guard or deliver) is a row of the names, each turned on or off. A name a field holds that is not among them is offered too, so that it shows and can be changed. Only the fields a part's type uses are shown (`MissionFields.always`, `used`), each with a label and help line in both languages, by type where the field means something of its own to it (`MissionTexts`, keyed by part, field and type, every key written out).
- **Objects are chosen by clicking them in the level.** With the mission tool in hand, a click on an object chooses it for the field in hand, which a row of the panel chooses (`Klick i banan väljer`), the part's first field that names objects by default: a name is set, a name of a list is added, or taken out when it is in it, a computer ship's group is chosen for a field that names a group, and the point clicked, fastened to the grid, is the place of an explosion, the camera, a checkpoint or an object moved. An object the field does not take is refused with a word in the status line. What the field in hand names is ringed on the canvas, and its place marked with a cross.
- **The mission's own fields are read from its record**, so that a field added to the mission (part A's star limits) is shown once it has words; the ship and equipment it starts with are chosen, its rounds typed with commas between.
- **Opening and saving.** The list of files offers the shipped missions and the player's own after the levels; a mission is opened with the level it names, the shipped one or the player's own. Saving as one's own writes the level among the own levels and the mission among the own missions (`missions/` in the player's files, a name in English as the customer asked of new names), naming the level's file, through the format's writer; a mission the format refuses is not written, the level is, and the status says why. The game's setup does not offer the player's own missions yet (a question below).
- **The check and its warnings (FX_R10.12).** The problems list is the level's and the mission's (`LevelCheck.check(level, mission, play)`); a mission's problem chosen in the list takes the mission tool, with the goal or event it is about in hand. Removing an object the mission names says so at once in the status line, and the check goes on listing it.

**What the tests show** (`EditorMissionTest`, `TextWalkTest`, `EditorWindowTest`): a mission built from a new level with the mouse and the panel: its goals' types chosen among the format's nine in order, a zone chosen by a click and a pad refused, objects of a goal to destroy clicked in and out and turned on in the panel, a trigger's zone and an explosion's place clicked, a condition's level of difficulty chosen, and the mission saved beside the level, reading back equal, with no name the level lacks; an object renamed in its own panel renamed in the mission and undone, and one removed warned of, listed and shown; the test mission (`missions/prov.json`, a test file since `docs/adr/0073`) opened with its level and its parts shown one at a time; every new word reached in both languages by the walk, which builds a goal of every type and an event of every trigger, condition and action.

**Not shown by a test, and not judged by the builder:** how the forms look and read, and whether building with them by mouse is easy. The builder cannot work the window by hand; that is the wave's human check ("Bygg ett eget uppdrag med tre mål och två händelser").

## Addendum, 2026-12-03: the test play's panel, and an event set off by hand (FX_R11.21, FX_R11.16)

Changes `sim.api`: the command `Command.SetOffEvent(event)`, an addition to the sealed interface as ADR 0014 allows. `session.api`: `Replay` refuses a step that holds it. `clientcore.api` is unchanged; the editor's test play is `GameMatch`'s.

- **A mission is test played as a mission.** A level edited with a mission is test played in the mode Mission, with the mission as it is in the editor (`MatchSetup.mission`), the player in what the mission starts it with, from the first start point or the point the test tool clicks, at the level of difficulty chosen on the mission's own page (`Svårighetsgrad i provspel`, the format's `MissionDef.DIFFICULTIES`; medium at first), which its computer ships also fly at. A mission the simulation's check refuses does not start, and the status says why, as for a level.
- **The panel** stands in the upper right corner of the test play's pane, as a block of the display (`TestPanel`, a `HudBlock` of corner 1; no new interface type): the time played; the fuel burnt and the top speed, from the match's statistics (`MatchStats`); the damage taken, the shield's and the hull's loss of every `SimEvent.Damaged` to the player; and, of a mission, each goal with its state (pending, reached, failed), its progress when it is counted, and whether it is hidden; the counters' values; the flags; the timers' seconds left or stopped; the latest eight events set off, in order, each with the time it was set off and a mark when it was set off by hand; and the event chosen to set off by hand.
- **An event set off by hand.** F6 and F7 choose the event before and after, in the mission's order; F8 sets it off. The game sends `Command.SetOffEvent` through the match, the only way into the simulation, so that it is a command of the step like the sandbox's. In the simulation it stands in for the event's trigger and its conditions: the event happens in that step, after the events whose triggers came, as when it is set off: told as `EventFired`, its actions done after its delay, and one that happens once spent from then on, so that its trigger does not set it off again. It happens even when it is spent, since the builder asked for it. Nothing happens once the mission is over. The command is refused, as a step the world cannot take, when the match is no mission or the mission has no event of the name. What is set off by hand in a step is gone when the step is over, so nothing of it is in the state sum: no reference sum changed.
- **Not recorded.** A test play is not recorded, nor is a mission yet (ADR 0067); `Replay` refuses a step with the command rather than the recording format growing a line nobody writes. When missions are recorded, the format will need it.
- **The numbers as a basis for star limits (FX_R11.16).** The time is the match's time; the fuel is what the player's engine burnt, never what a pad gave back; the top speed is the fastest the player's ship went; the damage is what its shield and hull lost. Part A builds the star limits by time, fuel and damage (FX_R10.10) at the same time; when the two parts meet, the limits and the panel should take these numbers from one place, so that a builder reads in the test play what the stars judge.

**What the tests show** (`MissionByHandTest`, `TestPlayPanelTest`, `ReplayTest`, `TextWalkTest`): an event set off by hand happens without its trigger and conditions, again when asked, after its delay, and spent so that its trigger does not set it off again; an event the mission lacks, and a match without a mission, refuse the command and leave the world as it was; the panel of a test played mission lists the events set off in order with their times, the goals pending, reached, failed and hidden with their progress, the counters, flags and timers, and an event chosen and set off by hand, marked so; it shows the time, no fuel and no damage at first, the damage of a blast set off by hand, and the fuel and top speed of a burst of thrust; a recording refuses the command; every word of the panel in both languages.

**Not shown by a test:** whether the panel can be read in play, and whether F6, F7 and F8 are good keys (on a Mac they may need the fn key). The builder cannot judge either.

## Addendum, 2026-12-03: a test play from a checkpoint (FX_R11.28)

No interface changes: the editor's test play is `GameMatch`'s and `EditorModel`'s, inside `client-core`.

- **The saved state is the state the play had when the checkpoint was saved.** ADR 0067 said that the mission's saved state (`MissionStatus.checkpoint`) is what a test play from a checkpoint starts from. A `MissionStatus` holds less than the mission: which events are spent, the runs waiting for their delay, when each goal was shown and how much fuel was burnt by then, how far a lap or a sling has come, which cargo has been left; and the world, its objects destroyed or moved, its doors and its computer ships, is not in it at all. A state built from it would differ from the one saved, and an event that happens once would happen again.
- **So the test play is wound forward.** Every test play from the editor keeps the input of each of its steps. When a mission saves a checkpoint (`SimEvent.CheckpointSaved`), the editor keeps, when the play ends, where it started from, its level of difficulty, its steps up to the one the checkpoint was saved in, and the checkpoint's place. A test play from the checkpoint (`Provspela från kontrollpunkten`, on the mission's own page, with how far in it was saved) makes the match anew from the level and the mission as they are in the editor, gives the simulation those steps, the computer's ships' too, through its one way in (`Simulation.step`), and then hands the play to the player and to the computer's own pilots. The simulation is deterministic, so the mission's state, and the world's, are exactly as they were saved: the counters, flags, timers, goals and the checkpoint itself, as the view tells them, and all that the view does not tell. The panel lists the events set off on the way, and the fuel and damage of it.
- **A play that no longer reaches the checkpoint is refused.** When the level or the mission has changed so that the same steps do not save a checkpoint in the same step at the same place, the test play does not start, and the status says so and to test play up to it again. A change that does not touch the way there (a later goal, a later event) keeps the checkpoint: the state is then the one the changed mission has there. The latest checkpoint any test play saved is the one offered; a test play that saves none leaves it.
- **Not done:** the ship is where it was when the checkpoint was saved, not moved to the checkpoint's place; it comes back there when destroyed, as in play (ADR 0067). Winding a long play forward takes as long as the simulation takes for its steps, in one frame.

**What the tests show** (`CheckpointPlayTest`, `TextWalkTest`): a mission test played past a checkpoint saved at two seconds, with thrust on the way; back in the editor the checkpoint is offered two seconds in; started from it, the play begins at two seconds, with the counters, the goals and the checkpoint as the first play saved them, the events set off on the way in the panel and the fuel burnt, and goes on from there; the mission changed so that its checkpoint is saved at five seconds, a test play from the old one is refused with its words; and every word of it in both languages, a shockwave still spreading when the play is wound forward among them.

## Addendum, 2026-12-03: every part of the format made in the forms (FX_R01.11, FX_R10.14)

No interface changes. The rule for a part given another type is refined: a setting every type of the part has (a goal's required, hidden, time and fuel limits) is always kept; a field both types use alike is kept only when it is filled in; any other field the new type uses takes the defaults' value. Before, a goal to reach with no least speed made a goal of aerobatics kept that speed of 0, and asked for nothing, which the format refuses; now it takes the defaults' speed to reach.

**What the test shows** (`MissionFormsTest`): on a level with an object of every kind a field can name, a mission is made in the forms alone, through `EditorSession`: the mission's own fields, each a row of its page; a goal of every type of `MissionDef.Goal.TYPES`, an event for every trigger of `Trigger.TYPES`, every condition of `Condition.TYPES` and every action of `Action.TYPES`, in the format's order, each type chosen in its row among the format's list and each field the type uses a row with a label and a help line; what the format's check says a part lacks filled in, in the part's own rows, by choosing among the names offered or typing a number; and the mission saved through the format, read back equal with every type in it, every name found in the level, no problem of the mission in the check, and test played. The walk takes the types from the format's lists, so that a type added to the format without words, an example in the editor's defaults, or rows for its fields fails it.

## Addendum, 2026-12-03: the requirements, the planted faults, and what the review of this part changed

**Changed by the review of this part** (`docs/waves/W7/arkitektur-editor.md`, `krav-editor.md`):
- `EditorDefaults.hasMission()`, which nothing used, is gone (FX_R18.11); `LevelDocument.missionFileName()` is now used: the editor's title names the mission's file beside the level's.
- **The tool bar wraps** (`EditorScreen`, `client-gdx`): with the tool Uppdrag the buttons no longer fitted the window's 1280 pixels, and the window was laid out wider than itself, its right panel cut off. The buttons now go on as many rows as the window's width needs, each row a table of its own.
- **A button row is its button** (`PropertyPanel`): its words are the row's label, so that "Nytt mål" is not written twice and "Gör 1: Ta bort" says what it removes. A trigger's, condition's and action's type are labelled `Utlösare`, `Villkor` and `Åtgärd` under their headings (`När: Utlösare`), not `När: När`.
- **A group by a click on a ship** is now shown by a test, and so is a group composed with the group tool and sent in by an event of the mission in a test play (`EditorMissionTest`). With it FX_R11.22, which ADR 0066 left in progress until an event could send a group, is shown whole: the editor's group tool composes groups that an event sends in. ADR 0066's question 1 (whether a wave counts) no longer decides it.
- **The damage of FX_R11.16 is shown to be both losses:** a planted fault counting only the shield's passed the first test, whose blast did not reach the hull; the test's blast now goes through the shield, and the damage shown must be the shield's loss and the hull's.

**Requirements set to `klar`:** FX_R11.11, FX_R11.21, FX_R11.16, FX_R11.28, FX_R10.12 (both halves: the rename follows into the mission, and a removed object the mission names is warned of at once and listed by the check), FX_R01.11, FX_R10.14 and FX_R11.22. FX_R11.12 (W5) gains a test of its part "mål som pekar på föremål eller zoner som saknas" and stays in progress for its other parts.

**Planted faults.** Each was planted alone in a copy of the tree, the named tests run with their results cleared, and the file put back. F6 did not compile (an unused variable is an error here) and was planted again as F6b; only faults that compile are counted. 36 faults; 35 caught; one changes nothing.

| Fault | Requirement | Planted | Caught by |
|---|---|---|---|
| F1 | FX_R11.11 | a type or option row lacks the last of the format's choices | `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem`, `MissionFormsTest.everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed` |
| F2 | FX_R11.11 | a click never chooses a name | `EditorMissionTest.anObjectRenamedInThePanelIsRenamedInTheMissionAndOneRemovedIsWarnedOf`, `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem` |
| F3 | FX_R11.11 | a click never takes a name out of a list | `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem` |
| F4 | FX_R11.11 | a field that names something offers every ship and object, of any kind | `EditorMissionTest.anObjectRenamedInThePanelIsRenamedInTheMissionAndOneRemovedIsWarnedOf`, `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem`, `MissionFormsTest.everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed` |
| F5 | FX_R11.11 | a part given another type keeps the fields the new type does not use | `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem`, `MissionDocumentTest.aPartGivenAnotherTypeKeepsWhatBothUseAlikeAndEmptiesWhatTheNewTypeDoesNotUse`, `MissionFormsTest.everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed` |
| F7 | FX_R11.11 | a place clicked gets x for its y | `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem` |
| F8 | FX_R11.11 | a mission saved keeps naming the level file it had | `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem` |
| F9 | FX_R11.11 | a part shows only the fields every type has | `EditorMissionTest.anObjectRenamedInThePanelIsRenamedInTheMissionAndOneRemovedIsWarnedOf`, `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem`, `EditorMissionTest.theTestMissionIsOpenedWithItsLevelAndItsPartsShownOneAtATime`, `MissionFormsTest.everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed` |
| P1 | FX_R11.21 | the log lists the events last first | `TestPlayPanelTest.thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand` |
| P2 | FX_R11.21 | every counter shows 0 | `TestPlayPanelTest.thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand` |
| P3 | FX_R11.21 | a goal reached shows as pending | `TestPlayPanelTest.thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand` |
| P4 | FX_R11.21 | F8 sends nothing to the simulation | `TestPlayPanelTest.thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand`, `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| P5 | FX_R11.21 | the simulation ignores an event set off by hand | `MissionByHandTest.anEventSetOffByHandHappensWithoutItsTriggerOrConditionsAndIsSpentLikeAnyOther`, `TestPlayPanelTest.thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand`, `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| P6 | FX_R11.21 | an event set off by hand waits for its conditions | `MissionByHandTest.anEventSetOffByHandHappensWithoutItsTriggerOrConditionsAndIsSpentLikeAnyOther` |
| P7 | FX_R11.21 | an event that happens once is never spent | `MissionByHandTest.anEventSetOffByHandHappensWithoutItsTriggerOrConditionsAndIsSpentLikeAnyOther` |
| P8 | FX_R11.21 | F7 chooses the event before | `TestPlayPanelTest.thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand`, `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| P9 | FX_R11.21 | an event the mission lacks is not refused | `MissionByHandTest.anEventTheMissionLacksOrAMatchWithoutAMissionRefusesTheCommand` |
| S1 | FX_R11.16 | the fuel shows 0 | `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| S2 | FX_R11.16 | the damage counts only the shield | `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| S3 | FX_R11.16 | the top speed shows the seconds flown | `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| S4 | FX_R11.16 | the time shows 0 | `TestPlayPanelTest.aLevelTestPlayedWithoutAMissionShowsTheSameNumbersAndNothingOfAMission`, `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| C1 | FX_R11.28 | the play is not wound forward | `CheckpointPlayTest.aMissionChangedSoThatThePlayNoLongerSavesTheCheckpointThenIsRefusedWithAWord`, `CheckpointPlayTest.aTestPlayStartsFromTheCheckpointAnEarlierOneSavedWithTheMissionsStateAsSaved` |
| C2 | FX_R11.28 | a play that no longer reaches the checkpoint is not refused | `CheckpointPlayTest.aMissionChangedSoThatThePlayNoLongerSavesTheCheckpointThenIsRefusedWithAWord` |
| C3 | FX_R11.28 | the steps kept end one before the checkpoint | `CheckpointPlayTest.aTestPlayStartsFromTheCheckpointAnEarlierOneSavedWithTheMissionsStateAsSaved` |
| C4 | FX_R11.28 | the play from a checkpoint is played at the difficulty chosen now | `CheckpointPlayTest.aTestPlayStartsFromTheCheckpointAnEarlierOneSavedWithTheMissionsStateAsSaved` |
| C5 | FX_R11.28 | the checkpoint a play saved is not kept | `CheckpointPlayTest.aMissionChangedSoThatThePlayNoLongerSavesTheCheckpointThenIsRefusedWithAWord`, `CheckpointPlayTest.aTestPlayStartsFromTheCheckpointAnEarlierOneSavedWithTheMissionsStateAsSaved` |
| R1 | FX_R10.12 | an object renamed is not renamed in the mission | `EditorMissionTest.anObjectRenamedInThePanelIsRenamedInTheMissionAndOneRemovedIsWarnedOf`, `MissionDocumentTest.anObjectRenamedInTheLevelIsRenamedInTheMissionsGoalsAndEventsAsOneStep` |
| R2 | FX_R10.12 | a group renamed is not renamed in the mission | `MissionDocumentTest.aGroupRenamedIsRenamedInTheMissionAndTheMissionsOwnNamesWhereItNamesThem` |
| R3 | FX_R10.12 | a goal renamed is not renamed where the mission names it | `MissionDocumentTest.aGroupRenamedIsRenamedInTheMissionAndTheMissionsOwnNamesWhereItNamesThem` |
| R4 | FX_R10.12 | removing an object the mission names says nothing | `EditorMissionTest.anObjectRenamedInThePanelIsRenamedInTheMissionAndOneRemovedIsWarnedOf` |
| R5 | FX_R10.12 | the check leaves out what the mission names that the level lacks | **not caught**: it changes nothing, since the simulation's check of the mission, which the editor's check runs next, lists each name the level lacks with the same words |
| W1 | FX_R01.11 | a type of action has no words | `MissionFormsTest.everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed` |
| W2 | FX_R10.14 | a type of action added to the format with no form | `MissionFormatTest.everyGoalTriggerConditionAndActionOfThisVersionIsFilledInNotProgrammed`, `MissionFormsTest.everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed` |
| W3 | FX_R01.11 | the mission's page leaves out its briefing | `MissionFormsTest.everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed` |
| F6b | FX_R11.11 | a part given another type takes the defaults of the type it had | `EditorMissionTest.aGroupComposedWithTheGroupToolIsSentInByAnEventOfTheMission`, `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem`, `MissionDocumentTest.aPartGivenAnotherTypeKeepsWhatBothUseAlikeAndEmptiesWhatTheNewTypeDoesNotUse`, `MissionDocumentTest.aSettingEveryTypeHasAndAFieldFilledInAreKeptAndAnEmptyOneTakesTheDefaults`, `MissionFormsTest.everyGoalTriggerConditionAndActionOfTheFormatIsMadeInTheFormsAndTheMissionIsPlayed` |
| G1 | FX_R11.22 | a click on a ship chooses its own name for a field that names a group | `EditorMissionTest.aGroupComposedWithTheGroupToolIsSentInByAnEventOfTheMission`, `EditorMissionTest.goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem` |

## Questions for the customer

1. **The player's own missions** are saved among the player's files (`missions/`, beside the own levels in `banor/`) and opened again in the editor, where they are test played; the game's setup offers only the shipped missions. Should the setup offer the player's own missions, as it offers the player's own levels?
2. **An event set off by hand** in the test play happens without its conditions, and even when it has happened once already, since the builder asks for it. Should it judge its conditions, and leave a spent event alone?
3. **A test play from a checkpoint** winds the earlier play forward through its steps, so that the mission's state and the world's are exactly as they were saved; when the level or the mission has changed so that the play no longer saves the checkpoint at the same moment and place, it is refused, and the builder plays up to it again. The alternative, starting from the mission's saved counters, flags, timers and goals with the world as the level starts it, would start from a state that never was (events that happen once would happen again). Is the way built acceptable?
4. **Where the ship is** when a test play starts from a checkpoint: where it was when the checkpoint was saved, not at the checkpoint's place. Should it be moved to the checkpoint's place?
5. **The panel's keys** are F6 and F7 to choose an event and F8 to set it off; on a Mac's keyboard these may need the fn key, and they cannot be changed in the settings. Are other keys, or the mouse, wanted?
6. **The damage** the test play shows is what the player's shield and hull lost. Part A's star limits by damage (FX_R10.10) are built at the same time: should they count the same, so that the test play is their basis (FX_R11.16)?
7. **Names of new entries** come from the editor's mission defaults, in English (`goal-1`, `event-1`, `counter-1`), as placed objects' names do (`zone-1`), whatever the interface's language. Is that wanted (ADR 0066's question 5 asks the same of groups)?
8. **Order:** goals, events, conditions and actions are added at the end and removed; they cannot be moved up or down, though the order of events and actions matters. Is moving wanted?

## Images

`editor.png` changes (no reference installed; for the image review): the tool bar has the button Uppdrag and goes on to a second row, which takes a line from the canvas; the help line names the keys J, D and X and wraps to three lines. `editor-mission.png` is new, without a reference: the mission tool on the shipped mission, its event at the lookout in hand, the zone it names ringed, and its rows. No other probe image differs from those of the part's starting point (`64b6faf`), compared pixel by pixel.

## When this part meets part A

Part A builds the campaign format, stars and the message board at the same time, and may add star limits to the mission format. What this part expects then:
- **A field added to a goal or an event's part** must be given its place in `MissionFields` (which `MissionFieldsTest` demands of every field), words in `MissionTexts` and both text files (which `MissionFormsTest` and the text walk demand), and an example value in `data/editor/mission.json`; its row then appears by itself, chosen or typed by its type.
- **A field added to the mission itself** (star limits on `MissionDef`, or a record of them) is shown on the mission's page by reflection once it has words keyed `Mission.<field>`, or `<Record>.<field>` for a record's fields, as `Start.lives`; a record other than `Start` needs one line in `MissionRows.missionRows` to be walked like `Start`. `data/editor/mission.json` and every mission file of the repository need the field.
- **The numbers of the test play** (FX_R11.16): the panel's time, fuel, top speed and damage should be the ones the stars judge, taken from one place, which part A's star limits will decide.

## Addendum, 2026-12-03: part B meets part A, W6's gate and the level format 7

Part B was built on `64b6faf`. It is merged onto part A (`0070`), W6's gate (`0072`) and the level format 7 (`0072`, addendum). `editorcore.api` changes in Javadoc only: `Edit.AddMissionEntry` also adds a star, and `EditorDefaults` says what a new mission's stars are. The mission format stays version 1.

**Conflicts, and how each was resolved:**
- **`GameMatch`: two rules about recording.**
  - Part A records every match from the setup, a mission's too. Part B leaves a test play unrecorded.
  - Both are kept: a match from the setup always has a recorder, and a test play never has one.
  - A test play names no mission file, so a won test play adds nothing to anyone's progress.
- **`EditorModel.open`.** W6's gate reads the file inside the `try` (`4493923`), and part B lists the missions after the own levels. Both are kept.
- **`Formats`.** Part A's campaign and progress readers, and part B's `writeMission`, are all kept.
- **`RenderProbe`.** Both lists of images are kept, and part A's three are named in its Javadoc.
- **`granssnitt.md`, `moduler.md`.** Each row keeps both parts' words:
  - the mission's row names `MissionFields`;
  - the recording's row says that missions are recorded (A) and that a step with an event set off by hand is refused (B).
- **`matris.md` and `kravspecifikation.md`** were generated again, not merged by hand.

**Part A's fields in part B's forms:**
- **The summaries.** `summaryWon` and `summaryLost` are rows of the mission's own page. They have words keyed `Mission.summaryWon` and `Mission.summaryLost` in `MissionTexts` and both text files.
- **The stars.** Each star is three number rows on the same page, `stars.<n>.seconds` (in seconds), `fuel` and `damage`, under `Stjärna <n>:`, with a button that removes it. While the mission gives fewer than three, a button adds one (`Ny stjärna`).
- **How a star starts.**
  - The first star starts as the template's first. `data/editor/mission.json` now has one star (300 s) and two empty summaries; without a star the game does not start.
  - A later star starts as the one before it, so that it asks no less, as the format demands.
  - `MissionEditor` refuses a fourth.
- **A new mission gives no stars.** It takes the template's summaries.
- **Every mission file in the repository has the fields:**
  - the shipped ones and the format's sample, through part A;
  - the editor's template, now;
  - the missions part B's tests build in Java, now: `MissionFieldsTest`, `MissionDocumentTest`, `TestPlayPanelTest` and `CheckpointPlayTest` give empty stars and summaries.

**Damage means one thing.** Of a mission, the test play's panel shows the mission's own time, fuel and damage (`MissionStatus.seconds`, `fuel` and `damage`), which its stars are judged by (`0070`).
- **What it showed before.** The match's time and statistics, and a damage of its own. The definitions were the same: shield and hull together; fuel burnt, not given back.
- **Where they parted.** Once a mission is over, the match goes on for the two seconds of its end, and the match's clock and fuel went on with it while the mission's stopped.
- **Of a level alone,** the panel shows the match's time and statistics and counts the damage alike, since there is no mission to ask.
- **The test** (`TestPlayPanelTest.aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy`): a mission is won at one second while the player thrusts on and is hurt by a blast set off by hand. 0.8 s after the win, the panel shows the mission's time (1.0 s, not 1.8 s), and the fuel and the damage the stars judged.

**`Command.SetOffEvent` and part A's recording.**
- `Replay` still refuses a step that holds the command (`ReplayTest`).
- Only a test play sends it: the panel and its keys F6, F7 and F8 exist only there, and a test play is not recorded. A mission played from the setup is recorded and cannot send it.

**A test play from a checkpoint and part A's state sum.**
- Part A's sum takes the level of difficulty.
- The wind-forward replays the steps at the level of difficulty they were played at (`Checkpoint.difficulty`).
- `CheckpointPlayTest` passes, its planted fault C4 among the faults it catches.

**W6's rule for a file that cannot be read** now covers the missions too.
- **Before:** `openMission` read the mission's file, and its own level's, outside its `try`. A file that failed to read stopped the game.
- **Now:** both are read inside it, and any error is named in the status line, as for a level (`EditorWindowTest.anOwnMissionOrItsOwnLevelThatCannotBeReadIsNamedWhenOpenedAndTheEditorGoesOn`, written first and seen to fail).

**Smaller changes:**
- `NullsTest` reads `data/editor/mission.json` as a mission.
- `EditorWindowTest` counts two shipped missions, part A's `Provflygningen` among them.
- `TextWalkTest` adds a star on the mission's own page, so that the star rows' words are reached in both languages.

**FX_R11.22 stays `klar`.** `EditorMissionTest.aGroupComposedWithTheGroupToolIsSentInByAnEventOfTheMission` passes after the merge. W6's gate report records it in progress at W6, which stays true of W6.

**Images for the image review.** None is installed here.
- `editor.png`: part B's tool bar wraps.
- `editor-mission.png`: new.
- Part A's `game-campaign.png`, `game-briefing.png` and `game-map.png`: new.
- The rest are listed in the merge's report.

**Planted faults.** Each was planted alone in the working tree, in a form that compiles, with the named tests run and the file put back.

| Fault planted | Caught by |
|---|---|
| SF1 no star rows on the mission's page | `EditorMissionTest.aMissionsStarLimitsAndSummariesAreMadeOnItsOwnPageAndSaved`, `TextWalkTest` |
| SF2 a new star always starts as the template's first | `MissionDocumentTest.aNewMissionGivesNoStarAndAStarAddedAsksAsMuchAsTheOneBeforeItUpToThree`, `EditorMissionTest.aMissionsStarLimitsAndSummariesAreMadeOnItsOwnPageAndSaved` |
| SF3 the button for a fourth star shown | `EditorMissionTest.aMissionsStarLimitsAndSummariesAreMadeOnItsOwnPageAndSaved` |
| SF4 a fourth star added | `MissionDocumentTest.aNewMissionGivesNoStarAndAStarAddedAsksAsMuchAsTheOneBeforeItUpToThree` |
| PF1 a mission's damage on the panel is not the mission's | `TestPlayPanelTest.aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy`, `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| PF2 a mission's fuel on the panel is the match's statistics' | `TestPlayPanelTest.aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy` |
| PF3 a mission's time on the panel is the match's | the same |
| OM1 a mission's file that cannot be read stops the game | `EditorWindowTest.anOwnMissionOrItsOwnLevelThatCannotBeReadIsNamedWhenOpenedAndTheEditorGoesOn` |

The first try at SF1 did not compile and is not counted.

## Addendum 2026-12-03: an event set off by hand is the one command not recorded

The independent architecture review of W7 (`docs/waves/W7/arkitektur-oberoende.md`, D3) found that `Command`'s Javadoc said every command is recorded, while a recording refuses `SetOffEvent`, and that the comment at the refusal still said missions are not recorded. The behaviour stays: only the editor's test play sends the command, and a test play has no recorder. The Javadoc of `Command` now names the exception, and the comment in `Replay` says what holds since `0070`. No behaviour and no format changed.

## Addendum, 2026-12-03 (later): what the independent audit of the requirements found in the editor, and what was done

The independent audit of the requirements (`docs/waves/W7/krav-oberoende-b.md`) planted 169 faults and found no obstacle, seven defects and eleven notes. FX_R11.16, FX_R10.12 and FX_R11.21 were set back to `pågår`. This addendum is the editor's side; the mission lines' side is `0067`'s addendum of the same day.

**No production code changed.** Every fault the audit planted that passed was planted in code that is right; the tests did not tell it from a wrong one. Tests were added and changed, three tags removed, and this note's words about the test mission corrected.

**Defect 1, the test play's numbers (FX_R11.16).** The top speed was only asked to be above 50, and a level without a mission was read with no key pressed, its fuel and damage nought.
- The tests now compare the panel with what the ship did, read from the world after every frame (`TestPlayPanelTest.Watched`): the highest speed it had, what its shield and its hull each lost, and the fuel gone from its tank. The flight is known: so many seconds played, the engine at full for so many (the Fighter burns a unit a second), and a blast that goes through the shield to the hull.
- `theTestPlayShowsItsTimeFuelTopSpeedAndDamage` (a mission): a blast set off by hand, three seconds of thrust, two seconds with the engine off in the level's pull, so that the ship is more than 20 e/s slower than it was at most when the panel is read; six seconds, three units, the highest speed within 1 e/s, both losses within a point.
- `aLevelTestPlayedWithoutAMissionShowsTheSameNumbersAndNothingOfAMission` (a level alone): a new level with a mine made strong enough to go through the shield, laid 50 e in front of the start point with the mine tool; a second standing still (time 1.0, all else 0), then two seconds of thrust into the mine and half a second on: 3.5 seconds, two units, the highest speed, both losses.

**Defect 2, a rename reaches every kind of part (FX_R10.12).** No test renamed what a condition names.
- `MissionDocumentTest.anObjectRenamedInTheLevelIsRenamedInConditionsAndActionsToo`: a container a condition "still there" names, a pickup a condition "has" names, a loose object an action moves and a pickup an action gives, each renamed in the level and followed, with the goal and the trigger that named the container, and every name then found in the level.
- `MissionDocumentTest.aCounterFlagTimerOrGoalRenamedIsRenamedInEveryTriggerConditionAndActionThatNamesIt`: a counter (a trigger, a condition, two actions), a flag (a condition, an action), a timer (a trigger, an action) and a goal (a trigger, an action); a gate with the goal's old name keeps its name.
- `EditorMissionTest.anObjectOnlyAConditionOrAnActionNamesIsWarnedOfWhenRemoved`: the warning at removal for an object only a condition names and one only an action names, each also listed by the check at its part; an object the mission does not name is removed without a word of the mission.
- With the tests there were (an object in a goal and a trigger, a group in a goal and an action, a goal and a text in actions, a counter in a trigger and an action), each kind of thing that can be renamed is now shown in each kind of part that can name it.

**Defect 3, each counter, flag and timer its own value (FX_R11.21).** The panel's mission had one counter and one flag. It now has two counters (2 and 40 when read), two flags (one cleared, one set) and three timers (27 s left, stopped, 7 s left), and `thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand` reads each line.

**Defect 6, the check of a level with its mission.**
- `MissionDocumentTest.theCheckListsACheckpointInAWallWhichOnlyTheSimulationJudges`: the test mission's checkpoint put inside the floor; the format's check and the look-up of names find nothing, and `LevelCheck.check` lists `mission: events[alla].actions[1]: inside or touching a wall`, an error. It carries no requirement's tag: no requirement names this error; it is what this note and `granssnitt.md` say the check lists.
- The start point of a level made for missions only, judged through the mission's match, has been shown since `0074` by `CheckOfModesAndGoalsTest.aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode` ("with a mission that is whole"); the call left out is now caught by it too.
- `MissionDocumentTest.newEntriesHaveNamesOfTheirOwnAndNoNameOfTheDefaultsLevel` removed a counter a condition names and expected the format to refuse the file; it was refused for the new goals, which had no place. The mission is now made whole and saved first, and the refusal must be `events[event-1].conditions[0].name: the mission has no counter named 'counter-1'`.

**Notes.**
- *4 (FX_R11.11):* `EditorMissionTest.aConditionsObjectIsChosenByAClickAndIngenClearsAName` (a click on a container for a condition; "ingen" first among the names, leaving the field with none, for a condition's object and an action's pickup) and `aNameOfAListIsTurnedOnAndOffAgainInThePanel`.
- *5 (FX_R11.28):* the three statements of this note without a test now have one each in `CheckpointPlayTest`: `aCheckpointNowSavedInTheSameStepButAtAnotherPlaceIsRefused`, `aTestPlayThatSavesNoCheckpointLeavesTheOneSavedBefore`, `aCheckpointSavedInAPlayFromACheckpointIsTheOneOfferedNext` (the test's mission saves a second checkpoint two seconds after the first; it is reached through the steps of both plays). That the ship starts where it was and not at the checkpoint's place is still questions 3 and 4.
- *6 (FX_R11.21):* `TestPlayPanelTest.thePanelListsTheLatestEightEventsSetOff`: ten events in nine seconds, the two first no longer listed.
- *8, tags on tests that show no clause:* FX_R10.07 is off `EditorMissionTest.aMissionsStarLimitsAndSummariesAreMadeOnItsOwnPageAndSaved` (it types a summary; the requirement is about showing texts; its FX_R10.10 stays, since the builder gives star limits there); FX_R10.10 is off `TestPlayPanelTest.aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy` (the panel reads the mission's numbers; no limit is given); FX_R11.12 is off `MissionDocumentTest.anObjectTheMissionNamesRemovedFromTheLevelIsListedByTheCheck` (the missing zone is an event's, and the clause is about goals; `CheckOfModesAndGoalsTest.aGoalThatNamesAnObjectOrAZoneTheLevelLacksIsAnError` shows that clause).
- *9, "the shipped mission":* `missions/prov.json` is a test file since `0073`. `EditorMissionTest.theShippedMissionIsOpenedWithItsLevelAndItsPartsShownOneAtATime` is now `theTestMission…`, and this note's two sentences on what the tests show, and the name in the table of planted faults above, say so; the list of this note's meeting with part A is left as it was written. A mission that ships is now opened through `EditorSession`: `EditorMissionTest.aMissionTheGameShipsIsOpenedInTheEditorCheckedAndTestPlayed` opens `missions/slungan.json` in a game with the shipped campaign, finds it equal to its file, the check listing nothing, and test plays it for a second, its goals judged and its first event set off.

**Planted again.** Each fault of the audit that passed was planted again, alone, with the audit's own text where it kept one (`spec_fmt.py`, `spec_wide.py`), the named tests run, and the file put back. Those the audit's report names without a kept text (a level's fuel always 0, a level's damage the shield's only) were written as the report describes them, and the flags' and timers' likes of the counters' fault were added. 26 faults; 25 caught; one changes nothing.

| Fault | Where | Caught by |
|---|---|---|
| a level's damage always 0 | `TestPanel.block` | `TestPlayPanelTest.aLevelTestPlayedWithoutAMissionShowsTheSameNumbersAndNothingOfAMission` |
| a level's fuel always 0 | `TestPanel.block` | the same |
| a level's damage the shield's only | `TestPanel.accept` | the same |
| a level's time always 1.5 | `TestPanel.block` | the same |
| the top speed shown 100 too high | `TestPanel.block` | the same, and `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| a mission's top speed always 60 | `TestPanel.block` | `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage` |
| a mission's fuel always 0 | `TestPanel.block` | `TestPlayPanelTest.theTestPlayShowsItsTimeFuelTopSpeedAndDamage`, `aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy`, `CheckpointPlayTest.aTestPlayStartsFromTheCheckpointAnEarlierOneSavedWithTheMissionsStateAsSaved` |
| a mission's time the match's, a second and a half more | `TestPanel.block` | the same three |
| every counter shows the first counter's value | `TestPanel.missionLines` | `TestPlayPanelTest.thePanelShowsTheEventsSetOffInOrderTheCountersAndTheGoalsAndSetsOneOffByHand` |
| every flag shows the first flag | `TestPanel.missionLines` | the same |
| every timer shows the first timer | `TestPanel.missionLines` | the same |
| the log never moves past its first eight lines | `TestPanel.missionLines` | `TestPlayPanelTest.thePanelListsTheLatestEightEventsSetOff` |
| conditions not renamed | `MissionEditor.eachPart` | `MissionDocumentTest.anObjectRenamedInTheLevelIsRenamedInConditionsAndActionsToo`, `aCounterFlagTimerOrGoalRenamedIsRenamedInEveryTriggerConditionAndActionThatNamesIt` |
| actions not renamed | `MissionEditor.eachPart` | the same two, and `aGroupRenamedIsRenamedInTheMissionAndTheMissionsOwnNamesWhereItNamesThem`, as before |
| triggers not renamed | `MissionEditor.eachPart` | the same three, and `anObjectRenamedInTheLevelIsRenamedInTheMissionsGoalsAndEventsAsOneStep` |
| goals not renamed | `MissionEditor.eachPart` | `anObjectRenamedInTheLevelIsRenamedInConditionsAndActionsToo`, `aGroupRenamed…`, `anObjectRenamedInTheLevelIsRenamedInTheMissionsGoalsAndEventsAsOneStep` |
| the warning at removal looks only at goals and triggers | `MissionRows.names` | `EditorMissionTest.anObjectOnlyAConditionOrAnActionNamesIsWarnedOfWhenRemoved` |
| the check without the simulation's check of the mission | `Checks.problems` | `MissionDocumentTest.theCheckListsACheckpointInAWallWhichOnlyTheSimulationJudges`, `CheckOfModesAndGoalsTest.aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode`, `everyModeOfTheLevelFormatIsAnErrorWithoutWhatItNeeds` |
| the format's rule for a condition's counter dropped | `MissionChecks` | `MissionDocumentTest.newEntriesHaveNamesOfTheirOwnAndNoNameOfTheDefaultsLevel` (and the format's own tests, `0067`) |
| a condition's fields are no target of a click | `MissionRows.targets` | `EditorMissionTest.aConditionsObjectIsChosenByAClickAndIngenClearsAName`, `anObjectOnlyAConditionOrAnActionNamesIsWarnedOfWhenRemoved` |
| a name of a list cannot be turned off in the panel | `MissionRows` | `EditorMissionTest.aNameOfAListIsTurnedOnAndOffAgainInThePanel` |
| "ingen" sets the first name | `MissionRows` | `EditorMissionTest.aConditionsObjectIsChosenByAClickAndIngenClearsAName` |
| the refusal compares the step and not the place | `GameMatch.windTo` | `CheckpointPlayTest.aCheckpointNowSavedInTheSameStepButAtAnotherPlaceIsRefused` |
| a play that saves none forgets the checkpoint | `EditorModel` | `CheckpointPlayTest.aTestPlayThatSavesNoCheckpointLeavesTheOneSavedBefore` |
| the wound steps are not kept for the next checkpoint | `GameMatch.windTo` | `CheckpointPlayTest.aCheckpointSavedInAPlayFromACheckpointIsTheOneOfferedNext` |
| the editor's check without its look-up of names | `Checks.problems` | **not caught**, as before (R5 of the table above): it changes nothing, since the simulation's check lists each name the level lacks with the same words and goes on to judge the level |

**Requirements.** FX_R11.16, FX_R10.12 and FX_R11.21 are `klar` again.

**Not shown by a test, as before:** the window's part and how the forms and the panel look and read; whether a person can build a mission. The audit's note 7 (FX_R01.11 is shown as the editor's logic) and note 10 (`editor.png`) are for the human check and the image review.

## Addendum, 2026-12-03: the checkpoint's button after the gate's playtest protocol (P11, P13, P16)

No interface changes: `MissionRows`, `EditorModel`, `GameMatch` and `TestPanel` are inside `client-core`. The findings are those of `docs/waves/W7/spelprov.md`, section 13. The rest of what the gate's reviews found round a mission is in `0078`.

**P11, the button says which checkpoint.** The addendum on the test play from a checkpoint says the button stands "with how far in it was saved". The session's row carried the seconds as its value, and the window draws a button row as a button with the row's label and nothing else (`PropertyPanel`), so the builder saw `Provspela från kontrollpunkten` and no time.

- **The time is in the button's label:** `Provspela från kontrollpunkten 2.0 s in` (`Test play from the checkpoint 2.0 s in`). The row's value still says it too (`2.0 s in i provspelet`), for whoever reads a row's value.
- **The window needed no change.** It lays the panel out again when a row's choices change, and a button row's one choice is its label, so a later checkpoint gives a new button.
- **While no test play has saved a checkpoint** the row is words, as before: the label without a time and `Inget provspel har sparat en kontrollpunkt än.`

**P13, a checkpoint is let go with the mission it was saved in.** The editor kept the latest test play's checkpoint when another level or mission was opened or a new level made, and offered it for the mission then in hand. It was refused with the words about a changed level, unless the other mission happened to save a checkpoint in the same step at the same place.

- **The checkpoint is let go** when a level or a mission is opened, when a new level is made, and when a new mission is made on the level in place of one taken away. The mission the checkpoint was saved in, opened again from its file, has none either: what is open then is the file as saved, not what was test played.
- **It is kept** through every other change to the level and the mission, undo and redo among them, where the rule of the earlier addendum decides: a play that no longer reaches the checkpoint is refused. Opening a campaign leaves the level as it is (`0074`), and so its checkpoint.

**P16, a checkpoint reached after an event set off by hand.** The protocol assumed that a match's input listeners are given each step's commands, so that an event set off by hand is among a checkpoint's steps. No test showed it.

- **It holds, and the test play starts:** the steps kept for a checkpoint hold `Command.SetOffEvent` in the step it was sent in, and winding forward gives it to the simulation again, so the mission's state is as it was saved.
- **One fault found and fixed:** in the play from the checkpoint, the panel listed the event among those set off on the way without `(för hand)`. The panel learns that an event is by hand from the key that sets it off, and winding forward presses no key. `GameMatch.windTo` now tells the panel of each `SetOffEvent` among the steps before it takes the step.
- **Not changed:** an event set off by hand is still the one command that is not recorded (the addendum above); a test play is not recorded, and its steps are kept in memory for as long as the editor is open.

**What the tests show** (`CheckpointPlayTest`), each written first and seen to fail:

- `theButtonItselfSaysHowFarInTheCheckpointWasSaved`: after a play past a checkpoint at two seconds the row is a button whose label and one choice are `Provspela från kontrollpunkten 2.0 s in`; after a play from it past the second checkpoint, `4.0 s in`; and the button is narrower than the panel with a time of 99999.9 s.
- `theCheckpointOfOneMissionIsNotOfferedForAnotherOneOpenedOrANewOneMade`: with a checkpoint saved, the row is words without a button after another mission is opened, after the first is opened again, after a level is opened and a mission made for it, after a new level and a new mission, and after the mission is taken away and a new one made.
- `aTestPlayStartsFromACheckpointReachedAfterAnEventWasSetOffByHand`: the panel's mission, whose event `smäll` never comes by itself, sets a flag, shows a goal, fails another, sets off a blast and saves a checkpoint. It is chosen with F7 and set off with F8 a second and a half in. Back in the editor the button names that time; the play from it begins at that time with the counters, flags, timers, goals and the checkpoint as saved, its panel lists `smäll (för hand)` at that time, and a second later the next second is counted and no new checkpoint is saved. It failed first on the button's label, which had no time yet; with that mended, the assertion on `(för hand)` was the one that failed, and everything it asks of the mission's state passed without a change to the code.

**The text walk** (`TextWalkTest`) reaches the new text in both languages.

**Not shown by a test:** how the button reads in the window, and whether its place on the mission's own page is where a builder looks for it. `editor-testplay.png` shows the panel in play, not this button.

## Addendum 2026-12-03: computer pilots after a checkpoint

The architecture reviews at the W7 gate (round 1, N5; round 2, N8) noted what this note had not said: a test play from a checkpoint winds the simulation forward through the earlier play's steps, and the computer's pilots are then seated anew. They have seen none of the wound steps, so what a pilot was in the middle of (a turn begun, a target chosen) starts over at the checkpoint. The world is the same as it was; the pilots' own memory is not. A mission played in the game is not started from a checkpoint this way, so this touches the builder's test play only.

## Addendum, 2026-12-03: the second audit, the editor's side (FX_R10.12, FX_R11.16, FX_R11.21, FX_R11.28)

The second requirements audit at the W7 gate (`docs/waves/W7/krav-runda-2.md`) judged the four requirements shown and planted seven faults in their code that passed every test: its defect D7 and its notes 1, 2 and 6. **No production code changed:** each fault was planted in code that is right. Tests were added and one was made to assert what its name says. The campaign tool's fault (note 7) is `0074`'s addendum of the same day.

**A rename in a list of several names, and several objects removed at once (FX_R10.12, D7).** Every list a test renamed in held one name, and every removal was of one object.

- `MissionDocumentTest.anObjectRenamedInAListOfSeveralNamesLeavesTheOtherNamesOfTheListAsTheyWere`: the goal to protect names the fuel store and the boulder. The boulder renamed in the level, then the fuel store: after each the list holds both names, in their order, and it is saved so.
- `EditorMissionTest.ofSeveralObjectsRemovedTogetherTheWarningNamesEveryOneTheMissionNames`: a pad the mission does not name is chosen first, and with it a container a condition names and a pickup an action names. Removed together, the status names the container and the pickup.

**The panel's own count of damage (FX_R11.16, note 1).** The panel counts the damage of a level test played alone itself; of a mission it shows the mission's count, which stops at the mission's end.

- `TestPlayPanelTest.aHitTheShieldTakesWholeIsDamageInTheLevelsPanel`: a mine as the editor places it, which the shield takes whole: the hull is whole, and the panel's damage is what the shield lost.
- `TestPlayPanelTest.theDamageInTheLevelsPanelIsThePlayersAndNotAComputerShips`: a computer ship placed in front of the player, who fires at it until it has lost 20 or more: the panel's damage is what the player's own ship lost and no more.
- `TestPlayPanelTest.aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy` said more of the damage than it asserted: its blast came before the mission's end, where the panel's own count and the mission's are the same. Its mission now has a second blast, 1250 e away and set off before the end, whose front comes to the ship after the mission is won. The test asserts that the ship is hurt after the end, that the mission's count stands still from the end, and that the panel shows the mission's count. The name is kept; it is true now.

**A hidden goal's state (FX_R11.21, note 2).** No hidden goal was settled in a test. `TestPlayPanelTest.aHiddenGoalIsListedWithTheStateItHasReachedFailedOrPending`: three goals that stay hidden; an event sets one reached and one failed and shows neither. The panel lists them as `nått, dolt`, `misslyckat, dolt` and `pågår, dolt`.

**A campaign opened leaves the checkpoint (FX_R11.28, note 6).** The addendum on the checkpoint's button says so, and the code does it; no test held it. `CheckpointPlayTest.aCampaignOpenedLeavesTheCheckpointOfTheMissionInHand`: after a test play that saved a checkpoint a campaign is opened; the mission is still in hand, the button still names the checkpoint two seconds in, and the play starts from it.

**Planted again**, each alone with the audit's own text (its `client1.py` and `scope3.py`), the named test class run (`:editor-core:test` for the rename), and the file put back. **All seven are caught.**

| The audit's fault | Where | Caught by |
|---|---|---|
| R12a renaming one of several names a field holds drops the others | `MissionEditor.renamedIn` | `MissionDocumentTest.anObjectRenamedInAListOfSeveralNamesLeavesTheOtherNamesOfTheListAsTheyWere` |
| R12c the warning looks at the first object removed only | `EditorModel.warnMissionNames` | `EditorMissionTest.ofSeveralObjectsRemovedTogetherTheWarningNamesEveryOneTheMissionNames` |
| TPc any ship's damage counted as the player's | `TestPanel.accept` | `TestPlayPanelTest.theDamageInTheLevelsPanelIsThePlayersAndNotAComputerShips` |
| TPg a hit the shield takes whole is not counted | `TestPanel.accept` | `TestPlayPanelTest.aHitTheShieldTakesWholeIsDamageInTheLevelsPanel` |
| TPj a mission's damage is the panel's own count | `TestPanel.block` | `TestPlayPanelTest.aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy` |
| PNa a hidden goal is always shown as pending | `TestPanel.missionLines` | `TestPlayPanelTest.aHiddenGoalIsListedWithTheStateItHasReachedFailedOrPending` |
| CPa opening a campaign lets the level's checkpoint go | `CampaignTool.open` | `CheckpointPlayTest.aCampaignOpenedLeavesTheCheckpointOfTheMissionInHand` |

**Requirements.** FX_R10.12, FX_R11.16, FX_R11.21 and FX_R11.28 were `klar` and stay so. **Not shown by a test:** that the panel can be read during a test play and the button found, which is a person's; no image was looked at or changed for this.

## Addendum, 2026-12-04: the third audit, the editor's side (round 2's notes 2 and 8, and a locked mission in the editor)

The third requirements audit at the W7 gate (`docs/waves/W7/krav-runda-3.md`, sections 2 and 5) left three things open on the editor's side: a locked mission that the editor opens (its note 1), and the second halves of round 2's notes 2 and 8.

**A locked mission of the shipped campaign is opened and test played in the editor.** The editor's file list offers every shipped mission, and a test play flies one from its start to its end, whether the player has opened it in the campaign or not. Nothing is won by it: a test play ends in the editor, without the results and without keeping progress. **Nothing is changed;** it is question 9 below.

**The order of one step's events in the panel (FX_R11.21; round 2's note 2, and its fault PNp of note 9).** That the panel lists the events of one step in the order they happened was held only by `CheckpointPlayTest.aTestPlayStartsFromTheCheckpointAnEarlierOneSavedWithTheMissionsStateAsSaved`, which cites FX_R11.28. Planted again in a form of my own (`TestPanel.accept` puts each event before those of its own step, so that one step's events are listed backwards), with `TestPlayPanelTest` run: it passed. Added, `TestPlayPanelTest.theEventsSetOffInOneStepAreListedInTheOrderTheyHappenedThatOfTheMission` (FX_R11.21): three events set off a second in, listed in the mission in an order that is neither their names' nor its reverse, and a fourth half a second later. The panel lists the three at 1.0 s in the mission's order, then the fourth. The fault is caught by it. The checkpoint's test keeps its one tag; the new test is the panel's own.

**A mission that starts the player in a ship the game has none of (FX_R11.12; round 2's note 8, its second half).** Round 2 read it and did not run it: such a mission's match cannot be made, and the start point of a level made for missions only was then judged by nothing. Run now: `CheckOfModesAndGoalsTest.aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode` has a fourth case, a level for missions only whose mission starts the player in `pråmen`. Written first and seen to fail: the check listed the ship and not the wall over the start point.

- **The fix**, in `editor-core` (`Checks.problems`, `Checks.missionMatches`): the mission's match tells whether it was made. When it was not, the start point of a level made for missions only is judged as without a mission, as the check's comment already said of a mission that is not whole yet or names what the level lacks; the comment now names this case too.
- Now the check lists the ship, and the wall, the body and the pull over the start point, each as for the other missions of the test. With the fix taken back (the match told as made when it was not), the test fails again.

**Planted again**, each alone, the named test task run, and the file put back by writing its text again.

| Fault | Where | Before the test | Now caught by |
|---|---|---|---|
| PNp the events of one step listed backwards | `TestPanel.accept` | passed `TestPlayPanelTest` | `TestPlayPanelTest.theEventsSetOffInOneStepAreListedInTheOrderTheyHappenedThatOfTheMission` |
| N8s a mission's match that could not be made counted as made | `Checks.missionMatches` | the code as it was: the test, written first, failed on it | `CheckOfModesAndGoalsTest.aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode` |

**Requirements.** FX_R11.12 and FX_R11.21 were `klar` and stay so. Round 2's note 9 in the mission lines (S11b, S05a) is `0067`'s addendum of the same day.

**Question for the customer, 9.** A mission of the shipped campaign that the player has not yet opened can be opened in the editor and test played from its start to its end; nothing is won by it, and the campaign's lock is not touched. Is that wanted, or should the editor offer only the shipped missions the player has opened, or show the others without a test play?
