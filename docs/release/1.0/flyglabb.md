# Release 1.0: flight-lab review of stream A

Reviewer: `flyglabb-domare`, 2026-12-21. Reviewed: `ed7f0983` (main, detached) in a scratch worktree. Stream A came in at merge `496a49ce`. Its first parent, `bfc6a2b6`, is main with streams B, C, D and F but without A, and it is the baseline here. Written in English, like the W9b gate's reports.

What stream A changed in the simulation and tuning (`docs/release/1.0/stream-a.md`, `docs/adr/0132`):

- `damage.wallThreshold` went from 80 to 60, to meet the landing limit (FX_R02.11).
- A crushed ship or object is destroyed (FX_R04.28, FX_R04.18).
- A star's heat and deadly surface follow the gravity strength a mission gives it. A body turned off still exempts a passage from the soft cap (FX_R04.15), and path prediction does the same.
- Mother ships may not overlap each other or stand in a moon's sweep.
- A new lab scene, `krafter-w4`.

The last reviewed lab report is the W9b gate, round 5 (`docs/waves/W9b/flyglabb-grind.md`): 103 of 103 requirement rows, 6 of 6 reference values, state sum `0x1e14f245d0ef8b0a`. W9 round 3 (`docs/waves/W9/flyglabb-runda-3.md`) gave the same figures, apart from the rows W9b added.

## Verdict

**No Hinder, no Brist, five Noteringar.**

- **The lab:** 118 of 118 requirement rows are met, and 6 of 6 reference values are within tolerance. The 15 new rows are `krafter-w4`'s.
- **Unchanged from the baseline:** every one of the 103 earlier rows. That covers the six reference values, the soft cap during a sling, the hard cap into a wall and a body, the pulls and the mother ship's limits. The six SVG plots are byte-identical.
- **The one line that moved** is the lab flight's state sum after 120 s: `0x1e14f245d0ef8b0a` → `0xf15ccf92e1b63418`. I put the threshold back to 80 for one run, and the old sum came back. The threshold alone explains the change (N1).
- **Landing and wall damage now meet exactly at 60 e/s,** on a wall and on a body alike. Below 60 the ship lands at the first contact and loses nothing. Above 60 it bounces and loses 0.5 × (v − 60). Nothing is left in between.
- **Crush detection:** in 30 notch layouts between still bodies and walls, each flown at two throttles, nothing was reported as crushed. In 7 probes where a moon passed a stone at clearances of 3 to 11 e, the stone was pushed aside and never destroyed.
- **Determinism:** two lab runs (the second with `--rerun-tasks`) gave the same report, apart from the step-time lines, and the same sum.

## How it was checked

- **Read.**
  - `stream-a.md`, `0132`, and `git diff 496a49ce^1 496a49ce` of `sim/src/main`, `format/src/main`, `assets/data/tuning.json` and `assets/missions/flykten.json`.
  - In code:
    - `World.step` (the crushed-object loop at `World.java:627`) and `World.moveShip` (`:985` to `:1000`);
    - the landed branch (`:538` to `:559`);
    - `Mover.pushOutOfOverlaps` (`CRUSH_DEPTH` 0.5, 4 passes);
    - `Landing.landIfTouchingDownSoftly` (lands at `touchSpeed ≤ landing.maxSpeed`);
    - `Combat.impact` and `Terrain.hit` (hurt at `speed − threshold > 0`);
    - `Combat.setOff`, `Explosions.object`, `Bodies.burning`, `heat`, `inAnyRange`, `reaches` and `inSweepOf`;
    - `LevelRules.motherShips` and `overlaps`;
    - `lab/.../ForcesScene.java`.
  - The changed tests: `LandingTest`, `ContactTest` and `MissionActionTest`.
  - Chapter 21 of `docs/krav/kravspecifikation.md` and FX_R02.11 in `krav.yaml`.
- **Run, in the scratch worktree.**
  - `./gradlew labb` at `ed7f0983`, and again with `--rerun-tasks`.
  - `./gradlew labb` at `bfc6a2b6` (the baseline).
  - `./gradlew labb` at `ed7f0983` with `damage.wallThreshold` put back to 80 in the working tree, then reverted.
  - These tests, uncached (`--rerun`), all passing:

    | Module | Test | Tests | Failures |
    |---|---|---|---|
    | `sim` | `ContactTest` | 13 | 0 |
    | `sim` | `LandingTest` | 13 | 0 |
    | `sim` | `MissionActionTest` | 23 | 0 |
    | `sim` | `MotherShipTest` | 16 | 0 |
    | `sim` | `CrewedMotherShipTest` | 21 | 0 |
    | `sim` | `LevelBMomentumTest` | 2 | 0 |
    | `lab` | `LabTest` | 19 | 0 |
    | `ai` | `MatchDeterminismTest` | 2 | 0 |
    | `client-core` | `FlyktenTest` | 10 | 0 |
    | `client-core` | `ShippedMissionChaosTest` | 5 | 0 |
- **Probes.** I wrote one throwaway test class in `sim/src/test`, `ReleaseProbeTest`, using the shipped tuning, fighter, weapons and rules. I deleted it afterwards, and `git status` was then clean. It held four probes:
  1. **Touchdown speed sweep.** The fighter is dropped under a uniform pull of 100 e/s² onto a wall floor and onto a still body. Touchdown speeds run from 40 to 150 e/s, upright and tilted 25°. I recorded the first contact only: whether the ship landed, what it lost in shield and hull, and its bounce.
  2. **Still-body notches.**
     - A still planet over a floor, with gaps of −20, 0, 2, 6, 11 and 13 e, and the ship pressed into the notch at headings −10°, 0° and 10°.
     - Two still planets with the same gaps.
     - A still planet beside a vertical wall.
     - Each ran at throttle 0.15 for 20 s, and once at full throttle for 10 s.
  3. **A moon over a floor.** A moon (radius 150, 120 e/s) passes over a stone of radius 5 lying on a floor, at clearances of 11, 10.5, 10.2, 9.8, 9.5, 8 and 3 e.
  4. **Stars a mission sets.**
     - A star set to 0, 0.5, 1 and 2 from the start.
     - A ship landing on a star turned off, which a mission then lights again (`gravity` 1 on `landed`).

## Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: requirement rows / reference values | 118 of 118 / 6 of 6 | all | none |
| Lab rows present before stream A | 103, every value identical to the baseline and to W9b round 5 | unchanged | none |
| Passage at the surface, half / full escape speed: turn | 80.05° / 38.00° | about 85° / about 40° | −5.8 % / −5.0 % (tolerance 20 %), unchanged |
| Largest gain past the moon in orbit | 66.17 e/s | at most 240; at least 30 | none, unchanged |
| Still body, no sling bonus: speed out minus in | 2.86·10⁻⁷ and 1.93·10⁻⁷ e/s; moon held still 9.87·10⁻⁷ | 0 | none, unchanged |
| Cannon hit on a Fighter at rest | 2.22 e/s (recoil 2.22) | a little over 2 e/s | none, unchanged |
| Circular orbit at two surface radii, 10 min | 599.5 to 600.5 e | 570 to 630 | at most 0.09 %, unchanged |
| Pull at the surface / at and past the range | 80 and 250 / 0 e/s² | at most surface g / 0 | none, unchanged |
| Soft cap during a sling (in at 250, 400, 450): out with cap minus without | 0 e/s | 0 | none, unchanged |
| Full thrust 10 s in free space | 450 e/s | 450 | none, unchanged |
| Hard cap 1 500 e/s into a wall / a body: deepest in | −0.05 / −0.06 e | ≤ 10⁻⁶ | none, unchanged |
| Lab flight run twice: checkpoints that differ | 0 of 120 | 0 | none |
| Lab flight state sum after 120 s | `0xf15ccf92e1b63418` in both runs (baseline and W9b: `0x1e14f245d0ef8b0a`) | changes only by the threshold | **N1**: with the threshold at 80 it is `0x1e14f245d0ef8b0a` again |
| `krafter-w4`: wave push halfway out, small / medium / large | 23.08 / 76.92 / 307.7 e/s | impulse × 0.5 / fighter mass 13 | 0 (1e-6) |
| `krafter-w4`: wave just beyond its reach | 0 e/s, all three sizes | 0 | none |
| `krafter-w4`: wave reach for asteroid masses 25 / 50 / 500 | 300 / 1 000 / 4 000 e | the size by mass (FX_R14.05) | none |
| `krafter-w4`: jet on its axis halfway / at 30° / beyond its end | 1.01 / 0 / 0 e/s | force × (1 − d/range) / mass × dt; 0; 0 | none (N5 on the 30°) |
| `krafter-w4`: two stones, momentum lost; separation over closing speed | 0; 0.50 | 0; `ship.restitution` 0.5 | none |
| `krafter-w4`: stone 50 at 300 e/s on a Fighter, momentum lost; ship after | 0; 357.1 e/s | 0; 1.5 × 50 × 300 / 63 = 357.14 by my own sum | none |
| Touchdown, upright, wall floor: 40, 55, 59.17 e/s | lands at the first contact, loses 0 | lands, no damage (FX_R02.11) | none |
| Touchdown, upright, wall floor: 60.83, 65, 70, 79.17, 80.83, 100, 150 e/s | bounces; loses 0.417, 2.5, 5.0, 9.58, 10.42, 20, 45 | bounces, loses 0.5 × (v − 60) | none |
| Touchdown on a still body, the same speeds | the same landing and loss at every speed; the bounce is lower (body restitution 0.3) | the same limit as a wall | none |
| Touchdown tilted 25°, 40 to 59.17 e/s | no landing, no loss, bounce | no landing (tilt); no damage under 60 | none: by design |
| Touchdown tilted 25°, 60.83 e/s and over | bounce, loss as upright | hurt over 60 | none |
| Still-body notches, 30 layouts × 2 throttles, gaps −20 to 13 e | `Crushed` 0, destroyed by a crush 0. The only losses were impacts over 60 e/s. At full throttle the ship reaches 90 to 450 e/s and dies of the impact | no crush without a moving body | none |
| Moon over a stone at clearances of 3 to 11 e (stone diameter 10) | `Crushed` 0; the stone is still there after 10 s | pushed aside where there is room (FX_R04.28) | none |
| Star set to 0 / 0.5 / 1 / 2 | `star` false, heat 0 / true, 15 / true, 30 / true, 60 | the level's heat × strength; off at 0 (`0132`) | none |
| A landed ship on a star turned off, then lit again | stays landed on the burning star; not destroyed by the surface; heat takes it from 150 to 23 in 5 s | nothing sits on a burning star (`0035`) | **N4** |

## Findings

### N1. The lab flight's state sum moved, and only the threshold moved it. **Notering**

- **What.** The lab's two-minute flight ends at `0xf15ccf92e1b63418`. Before stream A, at the W9b gate and at every W9 round since, it ended at `0x1e14f245d0ef8b0a`. With `damage.wallThreshold` put back to 80 and nothing else changed, the lab gives `0x1e14f245d0ef8b0a` again. The collision counts on the flight are unchanged: giant 1, frame right 2, frame top 2, sling 8, roof 1. So the flight hits the same things, and some of its hits between 60 and 80 e/s now cost shield or hull.
- **Where.** The row "Tillståndssumma efter 120 sekunder" in `build/labb/rapport.md`. `stream-a.md` point 2 names the re-recorded `MatchDeterminismTest` but not the lab sum.
- **Why it matters.** Later reviewers compare against this sum. The release's reference is now `0xf15ccf92e1b63418`, and the reason is the threshold, not drift. Stream A's other changes move nothing in the lab's flight: it has no mission, no star and no moving body that crushes.
- **Suggestion.** Add one sentence to `stream-a.md` point 2 or to the gate report.

### N2. Chapter 21 still gives the wall threshold as 80. **Notering**

- **What.** Chapter 21 says "Ingen skada under 80 e/s mot väggen; därefter 0,2 per e/s över" (`docs/krav/kravspecifikation.md:943`). The game now ships 60 (and 0.5 per e/s, an older deviation). The test start values in `TestWorlds.tuning()` keep 80 (`sim/src/test/.../TestWorlds.java:77`). So every sim test except `LandingTest`'s new one runs with the old gap between landing and damage.
- **Why it matters.** Chapter 21 calls its values untried proposals, and a requirement (FX_R02.11) outranks a start value. Lowering it is the right call. But a reader who checks the game against chapter 21 will find a silent deviation, and tests written on `TestWorlds.tuning()` will not see the meeting point.
- **Suggestion.** Record the deviation where the release's decisions are kept. Whether `TestWorlds` should follow is the builder's call; nothing measured here depends on it.

### N3. The lab does not measure landing or wall damage. **Notering**

- **What.** The lab has no row for FX_R02.11 or for wall damage, before or after stream A. Its only proof of the meeting point is `LandingTest.withTheShippedValuesATouchdownTooHardToLandIsHurtAndOneSoftEnoughIsNot`, at ±2 e/s around the limit.
- **Measured instead (probe).** On a wall and on a body alike:
  - upright touchdowns at 59.17 e/s or less land at the first contact and lose nothing;
  - at 60.83 e/s or more they bounce and lose exactly 0.5 × (v − 60);
  - by reading, the boundary itself (60.0) lands with no damage: `touchSpeed > 60` refuses the landing, and `speed − 60 > 0` hurts.
- **Why it matters.** The threshold was changed to meet this limit, and the lab is where tuning changes are judged. A row there would show it whenever either value is retuned.
- **Suggestion.** Add two rows, each comparing a touchdown just under and just over the limit, to a lab scene.

### N4. A ship landed on a star turned off stays landed when a mission lights the star again. **Notering**

- **What.** A landed ship skips `moveShip` (`World.java:538` to `:559`, `continue` after `rideAlong`). The star-surface check (`:985`, `bodies.burning`) and the rule "nothing lands on a star" (`:1000`) therefore never see it. In the probe a fighter landed on a star turned off. The mission then set the star's gravity back to 1. The ship stayed landed on a burning star. Its surface did not destroy it, and the heat took it from 150 to 23 in 5 s.
- **Why it matters.** `0035` keeps ships off a star's surface so that nothing sits on one. `0132` made a star landable when it is off, but did not say what happens to a ship on it when it comes back. The heat still ends it within seconds, so it does not sit there for good. No shipped mission lights a star again: only Flykten uses `gravity`, once, with 0. The mission format allows it, however.
- **Suggestion.** Either let a landed ship go when the body under it starts to burn (beside `placeIsTaken` and `groundIsGone`), or state in `0132` that it stays and burns.

### N5. `krafter-w4` measures the jet's cone at 30°, twice its half-angle. **Notering**

- **What.** `jet.halfAngle` is 15°. The scene's "off the axis" stone sits at 30° (`ForcesScene.jet`), so a cone of 25° would still pass. The stone-on-fighter collision also gives the fighter's speed (357.1 e/s) only as information. By my own sum it is exactly what `ship.restitution` 0.5 gives, so it could be a requirement row.
- **Why it matters.** Little. The rows pass for the right reason today. They would not notice a widened cone or a changed restitution between a ship and a loose object.

### Read, and found sound

- **The crushed-object loop** (`World.java:625`) runs from the last object down. `Combat.setOff` swap-removes. A crushed object's explosion adds no loose objects: shrapnel is shots, and a wave starts later. So no object is skipped or checked twice.
- **Mother-ship parts and anchored mines** are anchored (`FreeBodies.java:293`). They never go through the mover, so they are never crushed. A moving moon cannot reach them where they start: `inSweepOf` takes the full band from max(0, 2·longest − sum) to sum, widened by both radii.
  - That band is wider than the path when the orbits' periods are commensurate. The check may then refuse a place a moon never reaches, which is safe.
  - The overlap check reports a second ship once, against the first it overlaps, not once per pair as `0132` point 3 says. This is wording only.
- **The soft cap inside a turned-off body's range.** `reaches` and `inAnyRange` now ignore strength, and `Prediction` (`:87`) uses the same `reaches`. So the predicted path and the simulation agree. The engine's own limit (cap plus local escape speed) still follows the pull, so a ship cannot thrust past 450 e/s beside a dead body. Speed it was given stays unbraked within the range: Novan's is 2 500 e, in a 32 000 e field. That is `0132`'s intent.
- **A star's heat** follows the strength linearly (15, 30 and 60 at 0.5, 1 and 2). At 0 the view reports `star` false and heat 0.

## What I did not check

- `check`, the soak, and the slow series (`BotLadderTest`, `ClassBalanceTest`, `TeamBalanceTest`, `BotTricksSeriesTest`, `TurningObjectsTest`'s slow test). The lower threshold makes more wall contacts cost hull. Bots that bounce off walls between 60 and 80 e/s now take damage, so the bot and balance series can move. I did not run them.
- Whether any shipped level puts a landing place or a common resting place where a moon can crush a ship. I checked crushes only in probes.
- Windows and Linux (FX_R04.31 is not in 1.0).

## What only a person flying can judge (play session, part 2)

1. **Landing at the new limit.** Touch down a little under and a little over 60 e/s, on a pad and on a planet. Check that the bounce and the small loss at 61 to 80 e/s read as "too hard" rather than as a bug, and that the damage is visible.
2. **Caves and wall scrapes.** On a cave level (Grottan, Gruvan), fly as usual. Contacts at 60 to 80 e/s used to be free and now cost hull. Is that fair, or does it feel punishing?
3. **Being crushed.** Let a moon trap the ship in a pocket. Is the sudden loss of a life understood: what is seen and heard, and the cause shown? Does it feel fair, compared with the old behaviour of riding inside the moon until it passed?
4. **Flykten.**
   - Does Novan visibly go out when it explodes: glow, heat haze, star marker?
   - Can a player now land on the dead star, and does that look right?
   - Is fleeing after the explosion too easy now that nothing pulls and the soft cap does not brake within 2 500 e of it?
5. **Belägringen.** The new texts about the shield generator come in the right order (stream A point 6; not physics).
6. **The editor.** A level with two mother ships overlapping, or one in a moon's sweep, gives a refusal a level maker can act on.

I cannot see, hear or feel the game. Every point above is for the play session, not settled here.
