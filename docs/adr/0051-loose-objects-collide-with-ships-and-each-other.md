# 0051 Loose objects collide with ships and each other

**Status:** in force. 2026-12-01. Wave W4. Adds `Surface.OBJECT` and `DamageCause.OBJECT` to `SimEvent` in `sim.api` (still a draft until W4). Written in English at the customer's request.

## Context

FX_R01.03 asks that everything in the world that is seen and moves has mass and velocity and can affect other things as chapter 5 says. FX_R05.13 asks that asteroids and other loose matter can be moved by shots, jets, waves and pushes, and used as a weapon or a tool. Until now a loose object bounced off walls and bodies, and shots, jets and waves moved it, but it passed straight through ships and through other loose objects: nothing in the step brought them together.

## Decisions

- **A new pass, `LooseCollisions`, runs after the loose objects have moved.** It takes every pair of a ship and a loose object, and of two loose objects. Ships with each other stay in `ShipCollisions`, which runs earlier in the step, as before.
- **Each pair is handled as ships are with each other (`0035`):**
  - the first contact along both paths in the step, so a fast object never passes through (at the hard cap, 12.5 e a step);
  - an impulse along the line between the centres, keeping `ship.restitution` of the closing speed. No momentum is made or lost;
  - from the moment of contact each finishes the step with its new velocity, unless that would take it into or through a wall or into a body;
  - then what still overlaps is pushed apart, the light one farther, never into a wall or a body.
- **The impact hurts as between ships:** the kinetic energy of the impact in thousands, above `damage.shipThreshold`, times `damage.shipFactor`.
  - A ship takes it with the new cause `DamageCause.OBJECT`. It is booked on the other ship if there is one; a stone belongs to no one.
  - An asteroid loses that much hull. When the hull runs out it explodes (`0043`), on the account of the ship it hit or that hit it.
  - An asteroid's damage is given after all the step's impacts, so that one that explodes does not change the numbering of the others mid-pass.
- **Each impact is a `Collided` event** with the surface `OBJECT` and the loose object's id. A ship that is hit lets go of what it was landed on.

## Consequences

- **The step costs a little more:** 1.16 ms against 1.06 ms with 200 objects in level A and 2,048 shots (`./gradlew perf`). Every pair is checked; the grid of FX_R04.22 would bring that down.
- **No reference sum changed:** neither the flight lab's sum nor the duel's (Månringen, one minute between bots). No loose object touches a ship in either.
- **What a test cannot tell:** whether asteroids work as a weapon and a tool in play (FX_R05.13). That is for the playtest. FX_R05.13 stays in progress until then.
