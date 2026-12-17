# 0115 W9b part D: wormholes

**Status:** in force. 2026-12-17, wave W9b, part D (`0111`). Written in English at the customer's request. Changes `format.api` (`WormholeDef`, `LevelDef.wormholes`, level format 10), `sim.api` (`SimEvent.WentThrough`), `editorcore.api` (`ObjectKind.WORMHOLE`) and `clientcore.api` (`EditorSession.Tool.WORMHOLE`).

## Context

FX_R07.03.15 (Kan, FS-2007): "Föremålet maskhål ska finnas: par som flyttar föremål med bibehållen hastighet. Egenskaper: par, radie." The requirement does not say what passes, where in the other mouth something comes out, what happens to a tether, or how a pair is made in the editor. Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**A mouth is an object, and names its pair.** `WormholeDef(id, x, y, radius, pair)`: a circle, and the name of the other mouth. Two mouths that name each other make a wormhole. A record per mouth, not per pair, because the editor places, moves, lists and names objects that have one place each. A level may hold any number of pairs.

**Level format 10, one version for W9b.** Level format 9 was W9's one version, and is frozen at W9's gate. W9b's additions to a level go in version 10, as one version for the wave, on the same two conditions as rule format 2 (`0113`): it is not frozen until W9b's gate, and nothing ships from `w9b` before it. `LevelV9ToV10` gives a level of version 9 no wormholes, and refuses a version 9 file that names the field. A later part of W9b adds its field to the same migration. The shipped levels the editor wrote, and the editor's defaults, are moved to version 10 so that the editor saves them back as they are; the hand-written ones stay at their versions and are migrated when read.

**What the format checks, and what the simulation checks.** The format checks that each mouth's name is unique among the level's objects and that its radius is positive. Whether its pair is another mouth that names it back is the simulation's check (`LevelRules`), as for every name of another object, such as a computer ship's path. So a level being built may hold a mouth not yet paired, and the editor can save it. The simulation's check also refuses a mouth without room round it: its radius and the largest ship's must be clear of every wall, every body and the path of every body that circles a still centre, as for an anchored object.

**What passes.** A ship, a shot and a loose object pass. A destroyed or landed ship does not, nor an anchored object, nor a mother ship or its parts. A beam does not bend through a wormhole: it is drawn and hits in the one step. A carried flag, ball or crystal is out of the world while carried, and travels with its ship.

**When something passes.** Nothing is remembered between steps. After everything has moved and fired in a step, and before the edge wraps it, each object's path in the step is taken back from where it is by its velocity. It passes when that path comes to a mouth's circle from outside. An object that began the step inside a mouth's circle does not pass that mouth.

**Where it comes out.** At the pair, where its straight line would have left the first mouth's circle on the far side, scaled to the pair's size, and moved on as far as it had left to go in the step. Its velocity is kept: its speed and its direction. So it flies through the two circles as through one hole, comes out moving away from the pair's centre, and is not taken back in the next step. A stone 20 e off the centre line of a mouth of radius 50 comes out 10 e off the centre line of a pair of radius 25. If that place is in a wall or a body, which the level's check makes rare, the object does not pass and flies on.

**A tether does not reach through.** A ship that goes through snaps its tether, and the tether of a ship that tows it, each with its `TetherReleased` as broken. A loose object that goes through snaps the tether that holds it. A tether across a mouth would otherwise pull its ends across the field at once.

**What the rest of the game sees.** `SimEvent.WentThrough` tells of a ship or a loose object that went through: which, the mouth it went in at and the one it came out at, and where it was and is. A shot passes without an event. Nothing is added to the state sum, since nothing is remembered: the lab's sum is still `0x1e14f245d0ef8b0a`. The computer's pilots know nothing of wormholes yet: their predictions of a flight take no mouth into account. The editor's physics aids (the probe and the passes) leave the wormholes out.

**The picture.** A mouth is three white rings: the outer at its edge, strength 0.7, and two inside at two thirds and one third of its radius, at 0.4 and 0.2. White, so that it is no player's colour and no warning's. Something that goes through flashes at both mouths, as a jump does (`0080`): a flash as large as two and a half of its radius, under the setting for flashes.

**The editor.** A tool places a mouth (key `.`; every letter and digit is taken). A mouth placed is paired with the first of the level's mouths that has no pair, which is paired with it back. With none such, it waits with an empty pair for the next mouth, and the check names it. A mouth renamed is renamed in its pair, as every name of an object is (`References`). The panel shows the mouth's name, place, radius and pair, and offers the level's mouths for the pair.

## Tests

- `WormholeFormatTest` (`format`), tagged FX_R07.03.15: the sample of version 10 holds two mouths and is written and read back the same; a level of version 9 has none, and a version 9 file that names the field is refused; a mouth without a positive radius, or with another object's name, is refused by name, and a mouth not yet paired is read.
- `FormatsTest` and the other format tests read the sample of version 10.
- `WormholeTest` (`sim`), tagged FX_R07.03.15:
  - A stone that reaches a mouth comes out at its pair with its velocity, at the place the rule above says, and goes on; once, and not back.
  - The same passage comes out the same each time, to the state sum.
  - A ship that flies into a mouth comes out at its pair at the speed it had.
  - A shot passes too, with no event.
  - A tether does not reach through: it snaps, with its event, in the step the ship goes through.
  - A mouth without room for a ship round it is an error, by a wall and by a body; a mouth that leads nowhere, to itself, or to a mouth that does not lead back is an error that names it.
- `WormholeEditorTest` (`editor-core`), tagged FX_R07.03.15: the second mouth placed is paired with the first, a third waits for a fourth; a lone mouth is saved and the check names it; the fields change in the panel; a level saved reads back the same; a mouth renamed is renamed in its pair. `TransformTest`, `ExtremeNumbersTest` and `SchemaTest` take the new kind.
- `GameViewTest` (`client-core`), tagged FX_R07.03.15: the two mouths are drawn as three rings each, fainter inward, and a ship that flies through flashes at both. `TextWalkTest` reaches the tool's and the fields' texts.
- The lab's world scene measures a stone through a mouth: its speed out, where it comes out, and that it passes once.
- Reference image `game-wormhole.png` (new, tagged FX_R07.03.15): a probe level with a mouth above player 1 and its pair to the right, a few frames after player 1 came out at the pair.

## Not checked

- How a wormhole plays: whether a pilot sees where it leads, and whether coming out at the far side reads as flying through. That is the W9b human check.
- A level with wormholes in a mission, in the team modes, or in Waves; and a recording of a match with them played back.
- Wormholes in a wrapping field next to the edge: the mouths are judged before the edge wraps, and the level's check keeps them clear of walls, not of the edge's seam.

## Questions for the customer, at W9b's human check

1. Should something come out at the far side of the pair, as built, or at the near side, as if the pair were the same mouth seen from the other end?
2. Should a tether snap at a mouth, as built, or go through with its ends?
3. Should the computer's pilots use wormholes? Today they fly as if there were none.

## Requirements

FX_R07.03.15 is shown by `WormholeFormatTest`, `WormholeTest`, `WormholeEditorTest`, `GameViewTest` and the image `game-wormhole.png`. It is `pågår` until the image review has approved the image and the human check has been signed.
