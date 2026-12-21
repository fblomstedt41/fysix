# 0046 The picture bends around the simulation's waves

**Status:** in force. 2026-12-01. Wave W4. Adds the front speed to `WaveState` in `sim.api` (still a draft until W4). Removes a client tuning value. Written in English at the customer's request.

## Context

The shockwave has two sides that belong to the same event (chapter 14): in the simulation it pushes what it passes (`0040`), and on the screen the same ring bends the picture of the world (FX_R14.03). Until now the client kept fronts of its own, started from the events at a speed from its own tuning (`blast.frontSpeed`), and added a front of 500 e for every destroyed ship. Since `0041` a destroyed ship sets off a real wave, so the client's fronts could differ from the waves that push.

## Decisions

- **The rings that bend the picture are the waves in the world view** (`WaveRings`, in the game and in the flight lab):
  - newest first, at most 8, which the image chain can draw (FX_R14.04);
  - each ring drawn further along between steps by the wave's front speed, which `WaveState` now carries (FX_R04.01);
  - weakening as it goes, and gone at the wave's reach.
- **The client's own fronts (`Blasts`) are gone,** together with its tuning value `blast.frontSpeed`. The tuning migration from version 3 drops it, and the lab's panel has 64 values.
- **The effects setting scales how much the rings bend the picture.** At 0 none bends it, and the game plays as before (FX_R14.16, for the distortion).
- **The interface is drawn after the distortion and does not bend,** as since W0 (`RenderChainTest`).

## Consequences

- **A reference image changes:** the flight lab's panel says "(40 till nedanför)", not "(24 till nedanför)", since there are more tuning values. The new reference is put to the image reviewer in a commit of its own.
- **Separate settings:** the effects still have one setting. Splitting it into distortion, shake, flashes and particles (FX_R14.16) comes with the screen shake.
