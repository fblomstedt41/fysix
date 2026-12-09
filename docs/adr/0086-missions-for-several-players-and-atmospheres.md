# 0086 Missions for several players, and atmospheres

**Status:** in force. 2026-12-09. Wave W8, part E. Written in English at the customer's request. Part C (the mother ship, `0084`) is built at the same time on its own branch; both add to level format 8, which is W8's and not frozen.

## Context

Part E brings two requirements of W8 (`docs/genomforandeplan.md`, W8):

- **FX_R04.30** (Bör): "Kroppar ska kunna ha en atmosfär: ett skal med motstånd som bromsar."
- **FX_R09.12** (Bör), with what remained of **FX_R09.01.03** (in progress since W7): a mission played by two to four players together.

## Decisions

### Atmospheres (FX_R04.30)

**The format.** `BodyDef` gets `atmosphere`, last: an `AtmosphereDef(height, drag)` or null for a body without air. `height` is how far the shell reaches above the surface, in e (positive; the shell's top not beyond 100 000 e from the centre, as a range); `drag` is how hard the air slows, per second (above 0, at most 10, as a zone's drag). The field is in level format 8: `LevelV7ToV8` gives every body of a version 7 file `atmosphere: null` and refuses a version 7 file that names it; every version 8 file names it, null or not.

**The simulation.** Inside the shell, from the surface to its top, a ship that flies (not one landed), a shot, and a loose object that is not anchored (a stone, a container, a mine, a cargo, a flag, a ball, a crystal) keeps `e^(-drag·Δt)` of its velocity against the body each step. The air goes with its body: what moves with the body is not slowed, and what stands still in the shell of a moving body is carried along. The drag is the same at every height of the shell. It acts after the level's drag and a zone's, in the same place of the step; the predicted path follows it as the step does. Nothing is added to the state sum, which a body's definition does not enter; a level without air steps as before, bit for bit (the step looks for air only when a body has some).
