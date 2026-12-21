# 0041 A ship's explosion

**Status:** in force. 2026-12-01. Wave W4. Adds to tuning format 4 (`0040`) and changes the reference sums. No interface changes. Written in English at the customer's request.

## Context

A ship whose hull runs out should explode with shrapnel and a shockwave whose strength grows with its mass (FX_R06.07). The explosion's size should follow the mass, in small, medium and large (FX_R14.05). The shrapnel should be light objects with mass that hurt and push what they hit (FX_R05.09).

## Decisions

- **A destroyed ship starts one shockwave where it was** (FX_R14.01), sized by its mass from the tuning values of `0040`:
  - small below a mass of 50: 300 e reach, impulse 600;
  - medium below 500: 1,000 e and 2,000;
  - large above that: 4,000 e and 8,000.
- **It throws out shrapnel:**
  - one piece for each unit of its mass (`shrapnel.perMass`, 1), at least 4 and at most 64;
  - spread evenly around, at the ship's velocity plus the shrapnel's speed.
  - The pieces are shots of the weapon `shrapnel`, from `data/weapons/shrapnel.json`: 300 e/s, mass 0.02, damage 4, life 1.5 s.
  - The game gives every match this weapon beside the cannon. A match without it explodes with the wave alone, as the test fixtures do.
- **The shrapnel belongs to the wreck's player.** The ship that destroyed it can be hit by it, and the hits are booked on the wreck's player. The builder first booked them on the destroyer, but under Modern a ship's own shots can hit it after half a second, so the destroyer was hurt by "its own" shrapnel.
- **A shot or a piece of shrapnel is pushed by a wave as if it weighed at least 5** (`wave.leastMass`).
  - Divided by its own mass of 0.05, a small wave would throw a shot at thousands of e/s, and a ship's own bullets came back and hit it.
  - At 5 a shot is blown aside, not turned around.
  - Ships and loose objects are pushed by their own mass, as FX_R14.02 and FX_R05.08 ask.
  - This is the builder's reading, for the customer and the flight-lab judge to judge.

## Consequences

- **Reference sums:** the duel's is now `0x5715c58d8837ea0c` and the simulation's `0x20beac67b3258686`. The flight lab's changes too, since its tuning values are part of its state.
- **Explosions push what is near.** A respawn test placed a stone on a start point at once after an explosion. The wave blew it off, so the test now waits for the wave to pass.
- **Not yet:** the client still draws its own front for a destroyed ship, and the sound and screen shake of an explosion do not yet scale with its mass (FX_R14.13). These are in the client part of W4.
