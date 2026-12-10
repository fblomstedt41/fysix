# 0105 W9 part C2: star dust, the bending grid and the effects

**Status:** being written on branch `w9-c2`; in force when part C2 is merged into `w9`. 2026-12-10, wave W9. Written in English at the customer's request. Changes the tuning format (version 9, W9's one version: new names).

## Context

Part C of W9 (`0099`) is built in two halves: C1 the simulation's side (the world wave, waves damped behind walls, turning objects, Flykten) and C2, this note, what is only seen: star dust (FX_R14.08), the bending grid (FX_R14.10), starlight bent near heavy bodies (FX_R14.11), speed lines (the visual half of FX_R14.15), particles at walls and bodies (FX_R05.07), and a short slowdown at huge explosions (FX_R14.18). All of it is drawn in style B through part A's chain (`0100`), and none of it may change what happens in a match: the particles and the dust are not simulation (FX_R05.15).

This note is written in steps with the part's commits.

## Decisions

### Particles at walls and bodies (FX_R05.07)

- A particle (exhaust, spark, smoke) that crosses a wall's edge in a frame **bounces**: it is put back just off the edge on the side it came from, its speed across the edge turned round and kept by `particle.bounce` (0.4), its speed along the edge kept. The edges are kept in a grid of cells of 128 e (`WallIndex`), built once for the world's list of walls, so that a particle tries only the edges near it.
- A particle that reaches a **fixed body** (a planet, a moon, a sun) **dies**, as it did since W1. The requirement asks for one or the other; the builder chose bouncing at walls, where a spray of sparks off rock reads well, and dying at bodies, whose round surface would send bounced exhaust in every direction.
- **Swirling aside** (`Wakes`): every ship in play, every loose object that moves and every moving body pushes the particles it comes toward aside and a little along with it: within `particle.wakeReach` (4) of its radii, the push is its speed against the particle times (1 − distance / reach) times `particle.wakePush` (8) per second, never more than that speed in one frame; aside across its way, and half as much along it. A particle the body moves away from is not pushed, so a ship's own exhaust leaves it as before. The particles are sorted into a grid of cells each frame (at least 64 e, at most 65 536 cells), so that each body tries only the particles near it.
- **A particle outside its pane is no longer drawn** (`SceneBuilder.addParticles`): it cost a shape in every frame for nothing.

### The values, in the tuning file

Client values in `assets/data/tuning.json`, tuning format 9 (W9's one version, `0100`); `TuningV8ToV9` gives a version 8 file the same values.

| Name | Value | Meaning |
|---|---|---|
| `particle.bounce` | 0.4 | the share of its speed across a wall a particle keeps |
| `particle.wakeReach` | 4 | how far a passing body pushes, in its radii |
| `particle.wakePush` | 8 /s | how hard it pushes |

## Tests

`ParticlesAtWallsTest` in `client-core` (FX_R05.07): a spark bounces off the lower edge of a wall, keeping 0.4 of its speed across it and its speed along it; a particle that reaches the planet dies and one far from it lives; still smoke ahead of a passing ship is pushed up above its way and down below it and a little along, while smoke behind it and out of its reach is not; a rock flying through smoke pushes it aside, and a thrusting ship's own exhaust still leaves it backward. A particle outside the pane is left out of the draw list.

| Fault planted | Caught by |
|---|---|
| a body pushes the particles it moves away from too | `particlesSwirlAsideForAShipPassingThroughThem` |
| a particle keeps all its speed across a wall | `aSparkBouncesOffAWall…` |
| particles never die in a body | `aParticleThatReachesAFixedBodyDies` |
| particles outside the pane drawn | `particlesOutsideThePaneAreLeftOutOfTheDrawList` |
