# 0040 The shockwave

**Status:** in force. 2026-12-01. Wave W4. Changes `sim.api` (still a draft until W4, `granssnitt.md`) and the tuning format, to version 4. Written in English at the customer's request.

## Context

The shockwave is the game's signature effect (chapter 14).
- **In the simulation** it is a ring that grows out from an explosion and pushes everything it passes (FX_R14.01, FX_R14.02, FX_R05.08).
- **On the screen** the same ring bends the picture.

Until now the sandbox's explosion pushed everything at once, with the same change of speed whatever the mass. The audit of 2026-12-01 listed that as contradicting FX_R14.02.

## Decisions

- **A wave is a ring in the simulation:**
  - it has a centre, an impulse, a front speed, a front width and a reach;
  - its front grows at the front speed each step;
  - it is gone once the front has passed its reach by its width;
  - at most 64 waves exist at once, and a 65th replaces the oldest.
- **The front pushes what lies in it, once per wave:** ships, loose objects and shots (FX_R05.02).
  - The push is straight away from the centre. Its size is the impulse, falling evenly to nothing at the reach, over the object's mass.
  - A bit per wave in each object makes the push happen once, however long the object stays in the front.
  - The front is 60 e wide, more than anything moves in a step, so nothing jumps over it.
  - A pushed ship that was landed lets go.
- **Near the centre a wave hurts ships:**
  - within a quarter of its reach, by the impulse times 0.02;
  - falling to nothing at that quarter;
  - booked on whoever set it off (`DamageCause.WAVE`).
- **The interface:**
  - `SimEvent.Exploded` now carries the impulse, front speed, front width and reach, in place of the radius and push.
  - `WorldView.waveCount()` and `wave(i)` give each wave's state, oldest first (`WaveState`), so the picture can bend around them.
  - `Command.Explode`'s push is now the impulse at the centre.
- **Tuning format version 4 adds the wave values:**
  - the front speed (800 e/s, chapter 21) and front width (60);
  - the small, medium and large reaches (300, 1,000 and 4,000, chapter 21);
  - their impulses (600, 2,000 and 8,000);
  - the share of the reach that hurts (0.25) and the damage per impulse (0.02);
  - the masses at which an explosion is medium and large (50 and 500).
  A version 3 file gets them as shipped (`TuningV3ToV4`). The impulses and damage are the builder's first guesses, for the flight-lab judge and the customer to judge.
- **The sandbox's `blast.push` keeps its value of 300.**
  - It is now an impulse, so the lab's ship, of mass 1, is pushed as before.
  - A loose object of mass 50 is pushed a fiftieth as much, as FX_R14.02 asks.

## Consequences

- The state sums change, because the simulation's tuning values are part of its state.
  - The sim reference is now `0x9ede4e24bb5cb7db`.
  - The duel reference is now `0x890361246a7b02f5`, in place of `0x9ce14e658f9ea3fb` (`0039`).
  - The flight lab's sum changes the same way.
- Explosions take time to reach things: 500 e takes 0.6 s. Two landing tests that threw a ship with an explosion 500 e away now set it off 5 e away.
- The client still draws its own fronts from the event. Bending the picture from `WorldView.wave` comes with the rest of the client's part of W4.
