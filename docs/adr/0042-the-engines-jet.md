# 0042 The engine's jet

**Status:** in force. 2026-12-01. Wave W4. Adds to tuning format 4 (`0040`) and changes the reference sums. No interface changes. Written in English at the customer's request.

## Context

Chapter 5 says that what looks like exhaust pushing things is carried in the simulation by the engine's jet: a cone of force behind every ship that uses its engine (FX_R05.05). The particles are only drawn and never change the outcome. Chapter 21 proposes a reach of 60 e, a half angle of 15°, and the engine's full force at the nozzle falling to nothing.

## Decisions

- **The cone:**
  - It starts at the ship's nozzle, a radius behind its centre, and points straight back.
  - Its half angle is `jet.halfAngle`, 15°.
  - Its length is `jet.range`, 60 e, times the engine's force over `jet.referenceForce`, 2,200, the fighter's. A stronger engine has a longer jet, and its strength follows its force too.
- **The push:**
  - Everything in the cone is pushed straight back from the ship by the engine's force times the throttle (the afterburner counts), times 1 at the nozzle falling evenly to 0 at the end, over its own mass, for the step.
  - This holds for other ships (a landed ship is held), loose objects and shots. A shot counts as weighing at least `wave.leastMass` (`0041`).
- **The flight lab's ship has no class.** Its engine is the tuning's push on its mass of 1, so its jet is 5.5 e long.
- **The jet pushes after the ships have moved and before the loose objects and shots move.** Ships feel it in the next step, everything else in this one.
- **Reference sums:** the duel's is now `0x3db3ecb17d7f1ae5`, the simulation's `0x3ad99e36a63cd86b`.

## Consequences

- A ship that flies close behind another, or rams with its engine on, is pushed by the jet: a fighter 26 e behind gets about 1 e/s per step. Whether that feels right is for the flight-lab judge and the customer.
- Nothing pushes back on the ship that uses its engine. The engine's own push already moves it.
