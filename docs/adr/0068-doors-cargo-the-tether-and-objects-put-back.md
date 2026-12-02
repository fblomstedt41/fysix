# 0068 Doors, cargo, the tether and objects put back

**Status:** in force. 2026-12-02. Wave W7, second part: the physical objects missions need. Written in English at the customer's request. This note decides the doors; the rest of the part comes in its addenda, as it is built.

## Context

ADR 0067 built the mission system and left out what needs new objects in the world: doors and locks (FX_R07.03.06) and the action that opens and closes them (FX_R10.04.24); cargo (FX_R07.03.12) and the tether (FX_R04.24, FX_R06.04.08), with the goal Deliver (FX_R10.02.04), the trigger "a cargo is delivered" (FX_R10.04.06) and the cargo half of the condition "has" (FX_R10.04.17); and objects that a mode or mission needs, put back where they started (FX_R07.13), with the properties anchored and resets (FX_R07.15). The level format 6 is not frozen yet, and the mission format 1 is new in this wave; both grow here.

## Doors (FX_R07.03.06, FX_R10.04.24)

Changes: `format.api` gets `DoorDef`, and `LevelDef` the list `doors`, last; a constructor with the fields of W6 is kept. `MissionDef.Action.DOOR` is a new action; `MissionChecks` checks it. `sim.api` gets `DoorState` and `WorldView.doorCount()` and `door(int)`; `WorldView.walls()` no longer lists what moves. `editorcore.api` gets `ObjectKind.DOOR`; `clientcore.api` gets `EditorSession.Tool.DOOR`.

- **What a door is.** A straight slab of wall from a frame end (`x`, `y`) to a far end (`toX`, `toY`), `width` thick, of the standard material. Its state is open or closed, as the level starts it (`open`), and its speed is how fast its end moves (`speed`, e/s). The requirement names these two properties; nothing else is stored.
- **How it moves.** Opening, the slab draws back into its frame end until nothing is left of it; closing, it comes out again to its far end. A sliding slab would need a wall to slide into; one that draws back into its frame needs none, and reads the same in play. A door that is fully open has no edges at all: nothing touches a frame end of zero length.
- **It never closes on anything.** A closing door stops while a ship or a loose object would lie in the place it comes out to, deeper than a millionth of an e, and goes on when the way is clear. Something resting against its side does not hold it. So nothing is ever caught inside a door (FX_R04.19) and a door never crushes; FX_R04.28's crushing stays the moving bodies'. A ship landed on or against a door that opens lets go and falls.
- **In the simulation.** A door is four wall edges that change as it moves, the last edges of the wall grid (`Walls`), listed in every cell of the box round the door closed, so that every query that finds walls finds the door as far as it is out: ships, loose objects, shots, turrets' sight, an Unseen goal's sight, and the mission's move action. The doors move first in each step, so that everything moves against them as they stand. Collisions with a door are told as collisions with a wall of the door's name; a level with deadly walls has deadly doors.
- **Where things may be.** The level's check treats every door as a wall, closed, whether it starts open or not: no start point, loose object, container, turret, pickup, mine or checkpoint may lie where a door can come. A door's two ends must lie in the field.
- **The action** `door` names a door (`object`) and `open` or `close` (`option`); the door goes that way from the next step at its speed. The format checks that the door is there and of that kind (`MissionChecks.references`).
- **The view.** `DoorState` gives the door's ends, width, how much of it is out (1 closed, 0 open), whether it is closing, and whether it moved in the latest step. `walls()` lists the walls that do not move: the computer's ships read it, and do not see doors yet (below).
- **The state sum** takes each door's place and way, and nothing on a level without doors: no reference sum changed.
- **Drawn** (`DoorMarks`): where the door can come is a faint outline; the part that is out is a wall with yellow stripes across it, told from a fixed wall by its shape and not by colour alone; while it moves, a yellow chevron at its end points the way it goes. The editor draws a door as it starts, closed or open.
- **In the editor**, a door is placed with its own tool, from the example in `data/editor/defaults.json`; moving and turning move both its ends, scaling scales its length and keeps its width. Every field has a label and a help line in both languages.
- **Not done:** the computer's ships do not know doors; one may fly into a closed door and bounce off it as off any wall. A door has no sound.

## Consequences

- **What the tests show** (`DoorTest`, `MissionFormatTest`, `DoorDrawingTest`, `TransformTest`, `SchemaTest`, `TextWalkTest`): a closed door stops a ship and an open one lets it through; an event opens and closes a door at its speed, half way after half the time; a closing door stops where it touches a stone in its way, does not push it, and closes once the stone is moved away; a ship landed on a door that opens falls; nothing may start where a door can come, and a door must lie in the field; a door's state is part of the state sum; the action's door is looked up in the level; a door is drawn closed, open and moving; and the editor places, moves, turns, scales and edits a door, with every field labelled in both languages.
- **Not shown by a test:** how a door looks and reads to a player.
