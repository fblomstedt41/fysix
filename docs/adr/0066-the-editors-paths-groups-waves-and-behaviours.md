# 0066 The editor's paths, groups, waves and behaviours, and the rest of W6

**Status:** in force. 2026-12-02. Wave W6, its last part. Changes `editorcore.api`: `ObjectKind.PATH` with `drawn()` and `fewestPoints()`, `Edit.AddPath` and `Edit.RenameGroup`, `SchemaField.names`; `EditorSession.Tool` (`PATH`, `GROUP`) and `Sound.WAVE` in `clientcore.api`. The tuning format version 6, not yet frozen, gains the client's value `waves.bannerSeconds`; no other file format changes. Amended the same day by an addendum (last): `format.api` gains `EnemyDef.uses` and `EnemyDef.NAMING_FIELDS`, and the editor's logic, not the window's, lets go of what a ship named for another behaviour. Written in English at the customer's request.

## Context

`0065` built the computer ships, their behaviours, the four enemy types and the mode Waves, and left for this part:

- **FX_R11.23:** the editor's tool for drawing paths that ships can follow;
- **FX_R11.22:** the editor's tool for composing groups of ships that a wave, and in W7 an event, can send in; and the editing of the level's waves;
- **FX_R12.07, its editor half:** choosing a ship's behaviour in the window, with what it names chosen from the level's objects;
- **FX_R12.02:** the pairs of the priority order no test set against each other;
- the two things its reviews found unshown: that the enemies' difficulty chosen in the setup reaches their pilots, and how the game draws a computer ship;
- **`SimEvent.WaveBegan`,** which nothing in the game used.

## Decisions

### The priority order (FX_R12.02)

- **Two pairs are now shown at every level:** keeping out of a crash wins over dodging fire, and dodging fire wins over going to a pad for repair (`BotPriorityTest`).
- **How:** at each step of a match, a bot thinking for the first time is shown the world as the simulation has it, and the same world with its shield gone and a shot coming down on it (`AlteredView`, a test's view that adds shots and sets one ship's hull and shield). So each moment is judged with one behaviour and with both, and nothing the bot remembers decides it.
  - falling toward a planet: while the path is safe it dodges the shot, sideways; once the path ends on the planet it keeps out of the crash, upward, though the shot still comes;
  - its hull set low in the cave with a repair pad: it goes to the pad; with the shot as well, it dodges first.
- **Planted faults:** with the crash and the dodge swapped in `DuelBot.think`, the first test fails; with the dodge and the service swapped, the second. Both were caught.
- **With the pairs of `0063` and `0065`** the whole order is shown, one step against the next: crash over shots, shots over service, service over attack (`0063`), a task or an attack over patrol (the tasks of `0065` never patrol while there is a path; a bot with no one to fight patrols). FX_R12.02 is set to `klar`.

### What `0065`'s reviews found unshown

- **The enemies' difficulty chosen in the setup reaches their pilots** (`WavesGameTest.theEnemiesDifficultyChosenInTheSetupIsTheOneTheirPilotsFlyAt`). The game is given bots' data whose hard level thinks again only every two seconds (the slowest the format allows). A drone of a level of the player's own is flown for six seconds with "svåra" chosen, then with "medel", and its recorded controls are read: the hard pilot changed its turn, thrust and aim at most three times, the medium pilot some forty. A planted fault flying the computer's ships always at medium, the one `0065`'s audit found unnoticed, now fails it.
- **A computer ship is drawn with its class's outline in the embers' colour** (`WavesGameTest.aComputerShipIsDrawnWithItsClassesOutlineInTheEmbersColour`). Before the wave no closed outline of the pane is in the embers' colour; with the drone in play exactly one is, and its sides, each as a share of the first, are the drone's within 1 %. Three planted faults were caught: the player's outline for the computer's ship (the fighter's sides differ by 7 %), the player's colour, and no computer ship drawn.

### The path tool (FX_R11.23)

- **A path is an object of the level** (`ObjectKind.PATH`, the list `paths`), as walls and zones are: it has a name, is in the object list, is chosen, moved, turned, scaled, mirrored, copied and removed as they are, and undone as they are.
- **Drawn point by point** with the tool **Väg / Path** (key Y): each click adds a point, fastened to the grid and to angles as a wall's corners are; Enter ends the path open; a click on its first point, once it has three, ends it as a loop; Delete takes back the last point; Esc lets it go. Fewer than two points are refused with a word in the status line (`ObjectKind.fewestPoints`: three for a polygon, two for a path).
- **Its points are edited as a wall's corners** with the select tool: dragged; the other button on a point removes it, on a side adds one there. A path that is no loop has no side from its last point back to its first.
- **`Edit.AddPath(points, loop)`** draws it as one step; `AddPoint`, `MovePoint` and `RemovePoint` take a path as they take a wall (`ObjectKind.drawn()`). A path left with one point is the check's to report, as a wall with two corners is: the format refuses it when the level is saved.
- **Transforms:** its points move, turn and scale with it. A mirrored path keeps the order of its points, so that its image is flown the mirrored way; a mirrored polygon is listed backwards, which a path must not be.
- **The canvas** draws a path in the computer's colour, fainter than the world: its line, closed when it is a loop, a dot at each point, and an arrow along its first side the way it is flown.
- **The editor's defaults** (`data/editor/defaults.json`) have an example path, so that a placed path, which `SchemaTest` places of every kind, has a form; the tool draws a path rather than places one.

### Choosing a ship's behaviour in the window (FX_R12.07)

- **The behaviour is a choice** of the five, as before. **What it names is chosen among the level's objects of that kind**, not typed: the path among the paths, the zone among the zones, the ship to escort among the other computer ships; "none" first. A name the ship holds of an object that is gone is offered too, so that it shows and can be changed.
- **Only the field of its behaviour is shown,** or one that is still set, so that a name left from another behaviour can be cleared.
- **Changing the behaviour clears in the same step** what the ship named for another behaviour, since the simulation's check refuses a name the behaviour does not use. Undo brings both back.
- **The ship's class is a choice** among the classes the game's computer ships fly.
- **What a field names is in the schema:** `SchemaField.names` gives the kind of object, for `OrbitDef.around` (a body), `EnemyDef.path`, `EnemyDef.zone` and `EnemyDef.escort`; one table in `editor-core` (`References`) says it, and the editor renames and copies by it.
- **Renaming** a path, zone or computer ship renames it in the ships that follow, guard or escort it, as a body is renamed in its moons' orbits. **A copy** of a ship copied with its path, zone or escorted ship names the copy; copied alone, it names the original.
- **The check** lists a ship whose behaviour names something the level lacks, with the ship as the object to go to. It is the simulation's own check (`0065`); a test now shows it reaches the editor's list and the window.
- **A whole run:** a path drawn with the mouse, a ship placed and told in the panel to follow it, and a test play from the editor: the ship flies round the loop, point after point in order, more than once (`EditorShipsTest`).

### The group tool and the waves (FX_R11.22)

- **A group is the ships that carry its name,** as the level format has it (`0065`). The tool composes a group from placed ships; "by class and count" is how the panel shows it, since the format has no group of classes.
- **The tool Grupp / Group** (key U): a click on a computer ship puts it in the group in hand; a click on one already in it takes it out, and it is then in play from the start. A click on anything else says to click a ship. The ships of the group in hand are ringed on the canvas.
- **The group in hand** is the group of a chosen ship when the tool is taken, else the one last in hand, else the level's first, else a new one, named `grupp-1` (`group-1` in English) or the first such name free.
- **Its panel** replaces the property panel while the tool is in hand: the group in hand, chosen among the level's groups or a new one; its name, which renames it (`Edit.RenameGroup`: in every ship of it and every wave that sends it, in one step; an empty name, a name another group has, and a group nothing has are refused); its ships by class and count; and the waves that send it, each turned on or off.
- **The waves are fields of the level's panel,** shown when the level is made for the mode Waves or has waves: how many there are, and for each wave its groups, each turned on or off, and its pause. More waves add copies of the last, or a first that sends every group after no pause; fewer drop the last. A level with no group is told to make one first.
- **A wave's groups keep their order:** a group turned on is sent last, and one turned off goes, every time it is named. The panel names a group once; a file that names one twice keeps it so until it is turned off.
- **A field of a list of records is reached by its place:** `Edit.SetLevelField("waves.1.pause", 8)`, which `RecordFields` and `Schema.field` read. The schema's level lists that are not objects, the waves, are now editable; `SchemaTest` changes the waves and each field of a wave, and saves and reads them back.
- **A whole run:** two ships put in a group with the tool, a wave set to send it after two seconds, and a test play: the ship in play from the start is there, the group's two wait, and come in with the wave (`EditorShipsTest`).
- **FX_R11.22 stays `pågår`.** Its text is a tool for groups "som en händelse kan skicka in". In this wave the waves send groups; the events that can send them come with the missions in W7. Whether a wave counts as such an event is a question for the customer (below).

### Planted faults against the editor's rules

Each was planted alone, the tests run, and the source put back. All twelve were caught:

| Fault | Caught by |
|---|---|
| a path drawn is never a loop | `PathsAndGroupsTest.aPathIsDrawnOpenOrAsALoop…` |
| a renamed path, zone or ship is not renamed in the ships that name it | `PathsAndGroupsTest.aShipGoesOnFollowing…`, `…aShipCopiedWith…` |
| a renamed group keeps its old name in the waves | `PathsAndGroupsTest.aGroupRenamedIsRenamed…` |
| the schema says no field names an object | `PathsAndGroupsTest.theSchemaSays…` |
| a changed behaviour keeps what another named | `EditorShipsTest.aShipsBehaviourIsChosen…` |
| every reference row shown whatever the behaviour | `EditorShipsTest.aShipsBehaviourIsChosen…` |
| an open path has a side back to its first point | `EditorShipsTest.aPathIsDrawnWithTheMouse…` |
| a click on the first point ends the path open | `EditorShipsTest.aPathIsDrawnWithTheMouse…`, `…aShipGivenAPath…` |
| the group tool never takes a ship out | `EditorShipsTest.groupsAreComposed…` |
| a new wave sends no group | `EditorShipsTest.groupsAreComposed…`, `…aGroupComposed…` |
| a level not for the waves is offered them | `EditorShipsTest.groupsAreComposed…` |
| a wave's groups lose their order | `EditorShipsTest.groupsAreComposed…` |

Two faults planted against the ships' flight were caught too: a ship that never flies its path (`EditorShipsTest.aShipGivenAPath…`), and the panel's choice of behaviour ignored.

### A guard's test made sharper

`0065`'s audit (its note 7) asked whether `ComputerShipsTest.aGuardGoesIntoItsZoneAndTakesOnOnlyAShipInsideIt` tells "only a ship inside the zone" from "inside the zone or within notice". It did not: a planted fault making the guard attack a ship within notice too passed. The player outside the zone now hovers 350 e from the guard's way in, well within notice; the fault now fails the test, and the guard as built passes it.

### What the editor changes as data

- **FX_R07.04's exception is gone:** `SchemaTest` no longer names paths and waves as waiting for their tools. Every field of a path and of a wave is changed with an edit and read back from the saved file.
- **The text walk** (`TextWalkTest`) reaches every new text: it draws a path, gives the computer ship each behaviour with what it names, asks for waves before there is a group, works the group tool through each thing it says, and sets the waves in the level's panel.

### A wave's beginning, seen and heard (FX_R09.01.04)

- **The display:** when a wave comes in (`SimEvent.WaveBegan`, which nothing in the game used before), each player's display gains a line under the wave's: "Våg 2 av 6 är här!   Fiender 5" ("Wave 2 of 6 is here!   Enemies 5"), for `waves.bannerSeconds` (3 s), a client value of the tuning file. The line of the wave under way stays as it was. A line more, rather than another in its place, because a wave's ships may be shot down within those seconds, and the count of those left must show.
- **The tuning format 6** gains `waves.bannerSeconds`: the version is not frozen until the W6 gate (`0062`), so a file of version 5 gets the value in `TuningV5ToV6`, as the other values of W6 do.
- **The sound:** the audio director had no sound for a wave, and every event is to have one of its own (FX_R15.02). `Sound.WAVE` (`sounds/wave.json`, made into `sounds/wave.wav` by `./gradlew sounds`) is a rising sawtooth, 330 to 990 Hz over 0.9 s, of the effects' category and importance 8, below the explosion and the hull's warning. It is played from no side and at its full strength, since a wave concerns every player. A new sound is an addition to the frozen `AudioPort` (`0034`). `docs/material.md` lists its two files.
- **What the tests show:** the display's line while the wave comes in (`WavesGameTest`), and that the event is heard with its own sound, from no side (`AudioTest.everyEventHasASoundOfItsOwn`). A planted fault giving the wave the sound of a ship coming back, and one that never shows the line, were each caught.
- **Not shown and not judged:** how the sound sounds, whether it can be told from the others, and whether three seconds is long enough to read the line. The builder cannot hear sound or judge a display as a player does; that is for the playtest.

## Consequences

- **Requirements:** FX_R12.02, FX_R11.23 and FX_R12.07 are set to `klar`; FX_R11.22 stays `pågår` (above).
- **No reference sum changed:** the simulation is untouched by this part; `DeterminismTest`, `MatchDeterminismTest` and the replay sample are as they were. The physics lab (`./gradlew labb`) meets 59 of 59 requirements and has 6 of 6 guide values within tolerance.
- **Images.** `./gradlew check` fails two render tests, both of images that already differed from their references before this part, since W6's earlier parts added tools and tuning values and no new reference was installed:
  - `editor.png`: the tool bar has two more buttons, Väg and Grupp, and the help line, with the keys Y and U and the keys of W6's earlier tools, wraps to two lines;
  - `lab-screen.png`: the flight lab's tuning panel counts 71 values below its first screenful instead of 70, the new `waves.bannerSeconds`.
  - No probe image was added; none shows a path or a computer ship. No reference was installed. The images are for `bildgranskare` and the customer at the gate.
- **A known limit:** a computer ship's mirror image names what the ship names, not that object's image: a ship following a path on the left, mirrored, follows the same path, not its image on the right. Mirrored levels with computer ships are not among the shipped ones.
- **Not judged by the builder:** how the window feels to build with: whether the tool bar of twenty tools is easy to find one's way in, whether the group tool is understood without help, whether a path's arrow is clear enough, and how the wave's sound sounds. The builder cannot hear the sound or work the window as a person does. That is the wave's human check.

## Questions for the customer

1. **FX_R11.22** asks for groups "som en händelse kan skicka in". In this wave the waves of the mode Waves send groups; the events that can send them come with the missions in W7. May a wave count as such an event, so that the requirement is judged at the W6 gate, or does it wait for W7's events?
2. **A group sent twice:** the level format lets a wave name a group twice, so that it comes in twice; the panel turns a group on or off. Is a count per group wanted in the panel?
3. **"By class and count":** a group is the ships placed on the level that carry its name, as the format has it; the panel counts them by class. Is a group of a class and a count, placed by the game rather than the builder, wanted, which would change the level format?
4. **The wave's line on the display** shows for three seconds. Is that long enough, and is a line in each player's display the right place, rather than one line across the middle of the screen?

## Addendum, 2026-12-02: what the reviews found

`arkitekturvakt` reviewed the five commits `b94901d`–`f1c6a63` (`docs/waves/W6/arkitektur-verktyg.md`): no Hinder, one Brist, eight Noteringar.

**Done:**

- **B1, the rule of which field a behaviour names its object in, had two copies:** the simulation's check (`LevelRules.references`) and the window's logic (`PropertyRows.BEHAVIOUR_FIELDS`, `EditorModel.behaviour`). Through `LevelDocument` a change of behaviour left the old name behind. Now:
  - **`format.api` gains `EnemyDef.uses(behaviour)`** (the field a behaviour names its object in: `path`, `zone`, `escort`, or none) **and `EnemyDef.NAMING_FIELDS`.** Level format 6 is not frozen; the file is unchanged.
  - **The simulation's check, the editor and the panel all use it.** `Editor` lets go of what a ship named for another behaviour in the same step as `SetField(ship, "behaviour", …)`, as a rename carries its names; `EditorModel.behaviour` and `PropertyRows.BEHAVIOUR_FIELDS` are gone. The simulation checks the same rule as before; no reference sum can move, since only the check of a level's names changed.
  - **A test ties the copies together** (`PathsAndGroupsTest.aShipNamesAnObjectOnlyInItsBehavioursField…`): `References` on `EnemyDef` names exactly `NAMING_FIELDS`; for every behaviour and every field, the check refuses the name exactly when `uses` says the behaviour does not use it; and a ship given each behaviour in turn through the document is never left naming what the check refuses. Two planted faults were caught: the editor not letting go, and the check taking a guard's path.
- **N2, a path ending at a list's entry:** `SetLevelField("waves.0", …)` replaced a wave whole and `SetField(wall, "points.0", …)` moved a corner, neither documented, and `Schema.field("waves.0")` described the list. Both `RecordFields` and `Schema.field` now refuse a path that ends at an entry: a field of an entry is reached by its place, or the whole list is set. A test shows it; a planted fault setting an entry whole was caught.
- **N3:** `EditorSession.PropertyRow.path` now says it is the row's key: a field's path in the level format, `waves` for how many waves there are, and names of its own for the group tool's rows.
- **N5:** a test shows that for each kind drawn point by point, one point fewer than `ObjectKind.fewestPoints()` is refused by the format when the level is saved, and that many are not.
- **N7:** `moduler.md`'s row for `client-core` names the wave's line and sound. The changed meanings the status line did not list are in the body: `Schema.field` and `Edit.SetLevelField` with list places, `AddPoint`/`MovePoint`/`RemovePoint` on a path, `SetField` and `Copy` carrying names. Two behaviours not said before: one number typed into the waves' row adds at most twenty waves (`EditorModel.MOST_NEW_WAVES`), so that a slip of the keys adds no thousands; and renaming a group to its own name is no step.

**Still open, or a note:**

- **N1:** two fields that name something not an object of the level, a ship's class (`EnemyDef.ship`) and a wave's groups (`WaveDef.groups`), are known to the panel by their keys; `SchemaField.names` can say only an object kind. Widening it is left until another such field comes.
- **N4:** a level's groups are reckoned in two places (`EditorModel.groups`, `Editor.renameGroup`). When W7's events send groups, three places need them: `RenameGroup`, `EditorModel.groups`, and `EditorTexts.ENTRIES` for any new list of records in the level.
- **N6:** a new group's name follows the interface's language (`grupp-1`, `group-1`), where every object's comes from the editor's defaults. A question for the customer (5, below).
- **N8:** `./gradlew check` fails the render tests of `editor.png` and `lab-screen.png`, as said above.

5. **(A question added to the list above.)** A new group is named in the interface's language, `grupp-1` or `group-1`, and the name is saved in the level. Should it rather come from the editor's defaults file, as every object's name does, whatever the language?

## Addendum, 2026-12-03: the probe images after the W6 gate

The sentence above that no probe image shows a computer ship no longer holds. Since the W6 gate, `game-enemies.png` shows one computer ship of each enemy class beside the players, and `game-waves.png` shows the computer ships of the first wave on the radar; both are approved and installed (`docs/waves/W6/bilder-runda-2.md`, `bilder-runda-3.md`; `f09a0e5`, `9908d19`). No image shows a path (requirements review W6, round 1, N7).

