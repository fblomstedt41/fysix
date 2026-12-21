# 0043 Asteroids

**Status:** in force. 2026-12-01. Wave W4. Changes the level format to version 4 and `sim.api` (still a draft until W4). Written in English at the customer's request.

## Context

An asteroid should be a loose object that can be pushed and go into orbit, with mass, shape, hull and a starting velocity (FX_R07.03.04). Loose objects already had mass, radius and a starting velocity, could orbit, and were pushed by collisions, shots (`0039`), jets (`0042`) and waves (`0040`). They had no hull and no shape, so nothing could destroy one.

## Decisions

- **The level format is version 4.** A loose object (`FreeBodyDef`) gains two fields:
  - `hull`: what it takes to destroy it, with 0 for an object that cannot be destroyed;
  - `shape`: its outline around its centre, empty for a round one, or at least three points.
- **The migration:** a version 3 file gets hull 0 and no shape for every loose object, so it plays as before (`LevelV3ToV4`).
  - The four shipped levels and the example file are written in version 4, and the version 3 example stays for the migration's test.
  - Code that makes a loose object without these fields uses a short constructor that gives a stone.
- **An asteroid is worn down:**
  - by shots, as a ship is: the weapon's damage plus the energy of the hit;
  - by a shockwave near its centre.
  The rule set's damage factor applies.
- **When its hull runs out it explodes as a ship does,** with a wave by its mass and its shrapnel (`0041`), and is removed from the world. The event `ObjectDestroyed` names it, where it was, and who destroyed it.
- **An asteroid's shrapnel is no one's.** Its owner is -1, so it can hit any ship without a team or a delay. The client draws it in the colour of embers.
- **The client draws an asteroid as its outline,** unturned, and a round object as a circle as before.
- **`FreeBodyState` carries the hull left and the outline.**
- **The state sum includes each loose object's hull and wave bits.** The simulation's reference is now `0xb57144d8f11f776b`. The duel levels have no loose objects, so the duel's sum is unchanged.

## Consequences

- An asteroid does not turn; its outline is drawn as the level gives it. Spin would need angular motion in the simulation.
- No shipped level has an asteroid yet. The levels of W5 and the editor can place them.
- Using an asteroid as a weapon by ramming it into a ship (FX_R05.13) is not shown.
