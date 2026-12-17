# Flight-lab judge, W9b part D: wormholes (FX_R07.03.15)

Reviewed: commit `41be91c1` (detached), against its parent, with `docs/adr/0115`. Written in English, like the earlier W9b reports.

**Verdict.** The core works as the ADR describes. Velocity is kept exactly. The place out is scaled as described. Something that passes is taken once, and nothing ping-pongs between the mouths. The code is deterministic, and the lab's state sum is unchanged at `0x1e14f245d0ef8b0a`. I found no **Hinder**. I found five **Brister**:

- **Slingshot bonus.** A wormhole gives the full slingshot bonus for a straight flight.
- **Speed.** Fast objects do not pass a mouth whose pair sits as close to a wall as the level check allows.
- **Wrap seam.** A mouth that lies across a wrapping field's seam is half dead, and what comes out across the seam is turned back.
- **Fresh shots.** A shot fired in a step is judged as if it had already flown that step, so it can pass a mouth it never reached.
- **Tests.** Four of the ADR's rules have no test that fails when they are removed.

## How it was checked

- **Code read.** I read the diff (`sim`, `lab`) and, in context:
  - `World.advance`, `World.fits`, `World.wrap`/`across`;
  - `Geometry.pathReachesCircle`, `Combat.fire`/`moveShots`, `Shots.add`;
  - `LevelRules.placement`/`seams` and the new pair check;
  - `Tethers.snap`, `SlingPassages.follow`, `Feats.follow`, `Doors`, `Edges.inPlay`, and `Bodies` (`x` against `nextX`).
- **Lab.** `./gradlew labb` at `41be91c1`, exit 0. Every `krav` row was `uppfyllt`.
- **Sim tests.** `./gradlew :sim:test` at `41be91c1`: 603 tests, 0 failures.
- **Probes.** A throwaway `WormholeProbeTest` in `sim/src/test/.../sim/` ran these scenes, each with the shipped tuning:
  - a sling body with and without a pair across it;
  - a wrap field with a mouth across the seam, with and without a wall beyond the seam;
  - the exit blocked by a stone, a turret or a parked ship;
  - a shot fired from inside a mouth;
  - a loop of two mouths, a loop in uniform gravity, tiny mouths at 1500 e/s, and a pair at the wall distance the check allows.
- **Planted faults.** I made 13 changes to `Wormholes.java` and `LevelRules.java`, one at a time. After each I ran `./gradlew :sim:test --tests '*WormholeTest'` and then restored the file with `git checkout -- <file>`.
- **Clean-up.** The probe file has been removed. `git status` shows only this report.

## Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: state sum after 120 s | 0x1e14f245d0ef8b0a | 0x1e14f245d0ef8b0a (`0115`) | none |
| Lab: checkpoints where the two runs differ | 0 of 120 | 0 (FX_R04.03) | none |
| Lab: speed out, stone in at 300 e/s | 300 e/s | 300 ± 1e-9 | none |
| Lab: offset from the pair's centre line (20 e in, radius 50 to 25) | 10 e | 10 ± 1e-9 | none |
| Lab: passes in 2 s | 1 | 1 | none |
| `:sim:test` | 603 run, 0 failed | 0 failed | none |
| Stone, 1500 e/s, mouths of radius 0.5 / 3 / 10 | 1 / 1 / 1 pass | 1 each | none |
| Ship out onto a stone 9.6 e beyond the rim (overlap 6.4 e) | collided at 100 e/s, 8.9 shield, bounced back at −35 e/s; no sticking | ordinary contact | see N1 |
| Same onto a turret / a parked fighter | collided, 10.5 / 2.25 shield; separated | ordinary contact | see N1 |
| Slingshot bonus, straight flight at 100 e/s, 250 e from a body of radius 100 (bonus 0.5), no mouths | 67.3°, gain 18.7 e/s | – | reference |
| Same flight with a pair (r 30) at (2000, 2250) and (2000, 1750) | **180°, gain 50.0 e/s** | about 67°, about 18.7 e/s (the ship never went further round) | see B1 |
| Pair r 20, wall at the first distance the check accepts (x = 3026): stone r 5 at 300 e/s | 2 passes (out, off the wall, back) | ≥ 1 | none |
| Same at 900 / 1500 e/s | **0 / 0 passes**: it flies through the mouth as if it were not there | 1 | see B2 |
| Wrap field, mouth (3995, 2000) r 40; stone comes over the seam into it at 200 e/s | **0 passes** | 1 | see B3 |
| Same mouth, wall at x 20–100 beyond the seam; stone through the pair at +200 e/s | **comes out at x 4036.7, is held at the edge, velocity −200** | velocity +200 | see B3 |
| Fighter at (963, 1000), inside mouth (1000, 1000) r 40, fires east | **the shot is at the pair, (3023, 2500), in the step it was fired** | the shot stays on this side | see B4 |
| Loop of two mouths 200 e apart, no gravity, 200 e/s | 17 passes in 10 s, forever | – | see N2 |
| Same, stacked in uniform gravity 100 e/s² | speed 0 → 750 e/s, held by the soft cap; 45 passes a minute | – | see N2 |

### Planted faults

| Fault | Caught by `WormholeTest`? |
|---|---|
| No scaling to the pair's size | yes |
| Out at the near side | yes |
| No remainder of the step after coming out | yes |
| Speed changed by 0.1 % at a pass | yes (the lab would catch it too) |
| The ship's tether not snapped | yes |
| Room check halved (`radius` 0) | yes |
| Pair-must-lead-back check removed | yes |
| Something that began inside a mouth passes (`t <= 0` → `t < 0`) | **no** |
| Exit into a wall or body allowed (`room.fits` bypassed) | **no** |
| A loose object's tether not snapped | **no** |
| Destroyed and landed ships not skipped | **no** |
| Anchored objects and mother-ship parts not skipped | **no** |

## Findings

### B1 — Brist: a wormhole gives the full slingshot bonus for a straight flight

- **Where.**
  - `Wormholes.java:96-104` moves the ship but tells no one that it moved.
  - `SlingPassages.java:78` then adds the jump in angle round the body, `IEEEremainder(now0 - angle)`, to `swept`.
  - The same pattern is in `Feats.java:123` and `:141` (the SLING aerobatic and laps) and in `Mission.java:870` and `:886` (a mission's lap and sling goals).
- **Scenario.** A pair sits on opposite sides of a sling body, inside its near zone (3 radii). The ship flies straight in at one mouth and out at the other. Its angle round the body jumps by about 180° in one step, so it leaves with `sweptDegrees = 180` and the full bonus. I measured this: 50.0 e/s instead of 18.7 e/s on the same line without the pair.
- **Level check.** `LevelRules` accepts the level: it keeps mouths clear of the body itself, not of its near zone.
- **Why it matters.** FX_R04.14 gives the bonus "in proportion to how far round it went". Here the ship never turned. Any level that sets mouths near a sling body hands out free speed. In a loop (N2) it may be repeatable.
- **Not run.** The `Feats` and `Mission` cases are from reading the code.
- **Suggested fix.** On a pass, end the ship's passages with no bonus (`passages.forget`, and the same for `feats` and the mission's trackers), or start them anew at the exit.

### B2 — Brist: above a few hundred e/s, a mouth whose pair is near a wall stops working

- **Where.** `LevelRules.java:762-775` keeps each mouth clear of walls by its radius plus the largest ship's radius. That covers only the rim. `Wormholes.java:164-168` puts the object at the pair's rim **plus the rest of the step**, up to |v|·dt: 12.5 e at the ship hard cap and 17.5 e for a cannon shot at the hard cap. If that place does not fit, the pass is refused, and the object flies on through the first mouth.
- **Scenario.** A pair of radius 20 sits at the closest wall distance the check accepts (x = 3026). A stone of radius 5 passes at 300 e/s. At 900 and 1500 e/s it passes 0 times and flies straight through the mouth on the near side.
- **Edge cases.**
  - Whether it passes depends on where in the step it met the rim, `1 − t`. In the speeds between, the same approach passes or not by chance.
  - An object larger than the largest ship, such as a big stone, can never pass such a mouth, at any speed.
- **Why it matters.** "Behaves differently at high speed" is exactly the case. A pilot who boosts into a mouth that worked slowly sails through it. The object is left inside the mouth's circle, and then it cannot pass that mouth until it leaves (see B4 for what a ship there can do).
- **Suggested fix.**
  - Option 1: when the full place does not fit, come out at the rim without the remainder; it fits there by the level check.
  - Option 2: widen the check's clearance by the longest step, `(hardCap + muzzle)·dt`.

### B3 — Brist: a mouth across a wrapping field's seam is half dead, and its exit can turn things back

- **Where.**
  - `LevelRules.java:764` (`placement`) accepts a mouth whose centre is in the field, even if its circle crosses the seam.
  - `Wormholes.passes` measures only against the unwrapped centre.
  - `World.fits` (`World.java:587`) sees no wall across the seam.
- **Scenario (a), dead half.** In a 4000 e wrap field, a mouth sits at (3995, 2000) with radius 40. A stone comes west over the seam into the part of the mouth that lies at x 0–35. It passes 0 times. After the wrap it begins the next step inside the circle and flies through.
- **Scenario (b), turned back.**
  - Setup: the same mouth as the pair, and a wall at x 20–100. The seam check accepts that wall.
  - What happens: a stone through the other mouth at +200 e/s comes out at x 4036.7. `fits` says yes. The wrap guard (`World.java:821-827`) finds the place across the seam inside the wall, holds the stone at the edge, and reverses it to −200 e/s.
  - Result: the velocity is not kept.
- **Why it matters.**
  - Velocity is not kept, and part of a mouth does nothing.
  - The ADR lists the seam as "Not checked", but the level check lets such a level through without a word.
- **Suggested fix.** In a wrap field, require the mouth's radius plus the ship's radius plus the longest step to be clear of the seam, as `seams` does for walls. Otherwise, test the wrapped images.

### B4 — Brist: a shot fired in a step can pass a mouth it never reached

- **Where.** In `World.java`:
  - line 533 moves the shots (`combat.moveShots`);
  - line 534 fires (`combat.fire`), and line 535 lets the turrets fire. Both put new shots at the ship's or turret's centre, unmoved (`Shots.add`).
  - line 541 runs the wormholes. `Wormholes.java:132-136` takes each shot's path back a whole step from where it is, so a new shot is judged as if it had flown a step behind its muzzle.
- **Scenario.**
  - A fighter at (963, 1000) is inside a mouth of radius 40 at (1000, 1000). The check accepts that as a start point.
  - It fires east. In that same step the shot is at (3023, 2500), beyond the pair, though it started inside the mouth and never crossed its rim.
  - By reading the code, the same happens for a ship or a turret just beside a mouth, when the backward line clips the circle within `(v + muzzle)·dt` (5 to 17.5 e).
- **How a shooter gets inside a mouth.**
  - a start point inside one (no check forbids it);
  - a refused pass (B2);
  - the seam (B3).
- **Why it matters.** It is a passage that did not happen: shots appear at the far mouth from someone who is not at the near one. The same timing applies to a laid mine with a velocity.
- **Suggested fix.**
  - Option 1: judge only shots that are older than this step.
  - Option 2: run the wormholes before `fire` and the turrets.
  - In addition: keep start points and turrets clear of mouths in `LevelRules`.

### B5 — Brist: four of the ADR's rules are untested

Each of these plants left `WormholeTest` green (see the table above).

- **"An object that began the step inside a mouth's circle does not pass that mouth"** (`Wormholes.java:153`). This is the rule that guards against being taken back.
- **"If that place is in a wall or a body … the object does not pass"** (`Wormholes.java:166`).
- **"A loose object that goes through snaps the tether that holds it"** (`Wormholes.java:116-118`). The ADR's test list says the tether snaps, but only the ship's branch is tested.
- **The skips:** destroyed or landed ship (`:89`), and anchored object or mother-ship part (`:107`).

Why it matters: B2 and B3 sit right on two of these rules. A regression there would go unseen.

### N1 — Notering: what comes out can overlap a loose object, turret, mine or ship

- **Where.** `World.fits` (`World.java:587-600`) checks walls and bodies only.
- **What I measured.** Coming out onto a stone, a turret or a parked fighter, the existing contact handling separated them in one step, with ordinary shield loss. Nothing stuck or exploded.
- **One odd result.** A ship that bounces back into the pair's circle has "begun inside", so it does not go back through. It drifts across the circle and leaves on the near side.
- **Level check.** It keeps none of these clear of mouths: start points, turrets, mines, loose objects, gates, mother-ship paths.
- **Bodies.** `fits` uses `bodies.x`, where a body was at the start of the step, while things have moved against `nextX`. For a moon round a moving centre this can be off by the body's speed·dt; the check sees only its starting place (`LevelRules.java:1089`). From reading the code; not run.

### N2 — Notering: loops and potential energy, for the customer's question list

- **Loop.** Two mouths in a line make a loop that never ends: 17 passes in 10 s with no gravity.
- **Gravity.** Stacked in a gravity field, every round adds the fall's speed and gives nothing back. A stone went from rest to 750 e/s and is held there only by the soft cap. A ship would do the same.
- **Assessment.** This follows from "bibehållen hastighet" and may be wanted (Portal-like). It is free energy, though, and with B1 it compounds.

### N3 — Notering: smaller points

- **First by list order.** When a path in one step reaches two mouths, the first in the list is taken, not the first along the path (`Wormholes.java:151-171`). This needs two mouths within one step of each other (≤ 17.5 e). Nothing keeps mouths of different pairs apart.
- **Tiny mouths.** For a mouth smaller than one step, `moveShip` and `moveShots` have already played the whole step on the near side before the teleport. A wall or target just beyond the far rim can be hit before the pass. There is no lower bound on the radius. The editor's default is 40, where this cannot happen. At 1500 e/s, mouths of radius 0.5, 3 and 10 each passed once, correctly.
- **Path judged from the end velocity.** The path is taken back from the end velocity, not from the true path. Under gravity the error is ½a·dt², about 0.009 e at 250 e/s², which is negligible. After a collision or a blast in the step, the judged path can differ from the real one; I found no case that matters beyond B4.
- **Velocity out.** It is kept exactly, including above the soft cap. The hard cap is not touched.
- **Determinism.**
  - No collections and no `Math` in `Wormholes`. `sqrt` goes through `Geometry`'s `StrictMath`.
  - Nothing is remembered between steps, so there is nothing new for the state sum.
  - `WormholeTest.theSamePassageComesOutTheSameEachTime` and the lab's two runs agree.

## Not checked

- I did not run a mission, the team modes, the Waves, or a replayed recording with wormholes.
- I did not run the B1 effect through `Feats` and `Mission`; it is from reading the code.
- I did not run a mother ship whose path crosses a mouth.
- How any of this feels to fly is for the W9b human check.
