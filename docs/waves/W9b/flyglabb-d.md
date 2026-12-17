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

## Round 2

Reviewed: commit `dae81d04`, the fix after `41be91c1`, with the changed rules and "Reviews of part D" in `docs/adr/0115`, and `git diff 41be91c1 dae81d04`.

**Verdict.** Each round-1 Brist is answered, and the re-measurements show it. The lab's state sum is still `0x1e14f245d0ef8b0a`. `:sim:test` ran 616 tests with 0 failures. Two Brister remain: one new, and one that is what is left of B5. There is no Hinder.

- **R2-B1 (new).** A mouth at the edge distance the new check allows still misses fast objects that come over a wrapping seam.
- **R2-B2.** Four of the new rules have no test that fails when they are removed.

### How it was checked

- **Code read.**
  - The new `Wormholes.passes`: the first mouth reached; the rim, then the way on.
  - `Wormholes.step`: the shot age guard, the mother-part skip, `Moved`.
  - `World.wentThrough` and the new `Room.clear`.
  - `Mission.forget`, and `Mission.fly` and `Mission.passed`, which read `combat.startX`.
  - `LooseCollisions.restart`, with where its `startX` is read.
  - The new edge check in `LevelRules`.
  - The new tests in `WormholeTest` and `WormholeRulesTest`.
- **Lab and tests.** `./gradlew labb :sim:test` at `dae81d04`: exit 0. All lab `krav` rows were `uppfyllt`. `:sim:test` ran 616 tests with 0 failures.
- **Probes.** A throwaway `PassProbeTest` (since removed) ran the round-1 scenes again, plus one new one: a fast stone over a wrapping seam toward a mouth at the closest place the check accepts.
- **Planted faults.** I made 20 changes to `Wormholes.java`, `World.java` and `LevelRules.java`, one at a time. After each I ran `./gradlew :sim:test --tests '*Wormhole*'` and then restored the file with `git checkout -- <file>`. No other test or lab scene uses wormholes; outside these two test classes only `TestWorlds` and the lab mention them, so a fault these classes miss is not caught anywhere.
- **Clean-up.** `git status` shows only this report, which is uncommitted.

### Round-1 findings against the fix

| Finding | Claimed answer | Re-measured at `dae81d04` | Answered? |
|---|---|---|---|
| B1 sling for a straight flight | the ship "did not fly the way": passages, feats and mission forgotten | same flight as round 1: **SlingBonus 26.2°, gain 7.3 e/s**, only what it flew after coming out (round 1: 180°, 50.0 e/s; no pair: 67.3°, 18.7 e/s) | yes |
| B2 fast object beside a wall | come out at the rim; go on only where the way is clear and the place fits | pair at the closest wall distance the check accepts (x 3026): stone at 300 / 600 / 900 / 1500 e/s, 0, 10 and 25 e off the line. **Every run passed**, out at the rim (e.g. (3020, 2500)) or just beyond it; then the wall and back through | yes |
| B3 mouth over a wrapping seam | a mouth must lie inside the field, with a ship's room | the round-1 mouth (3995, 2000) r 40: `wormholes[ut]: reaches over the field's edge` | yes, for the mouth itself; see R2-B1 |
| B4 shot fired in the step | a shot of age 0 does not pass | fighter inside the mouth at x 963 fires east: the shot flies 963 → 1058 on this side and never passes. Fired 5 e short of the rim (x 955): it passes in its first real step, out at (3020, 2500). From 10 e short: in its second | yes |
| B5 untested rules | new tests, each planted against | began inside, rim has no room, way not clear, loose object's tether, landed, destroyed, mother part, shot age, `moved.ship`, `passages.forget`, the edge check: **each caught** | mostly; see R2-B2 |
| N1, N2 | moved into "Not checked" | read | yes |
| N3 first mouth reached | taken by the smallest `t` | read; caught when the list order is the one the test uses, not reversed (below) | yes |

### Planted faults, round 2

| Fault | Caught? |
|---|---|
| Begins inside a mouth and passes (`t > 0` → `t >= 0`) | yes (2 tests) |
| Rim with no room still passes | yes |
| Way on not checked for a wall crossing (`room.clear`) | yes |
| Way on never taken (always at the rim) | yes (3 tests) |
| Loose object's tether not snapped | yes |
| Landed ships pass / destroyed ships pass | yes / yes |
| Mother-ship parts pass | yes |
| Shots of age 0 pass | yes (2 tests) |
| `moved.ship` / `moved.freeBody` not called | yes / yes (the test sees only the call; see R2-N3) |
| `passages.forget` left out of `wentThrough` | yes |
| The edge check removed | yes |
| **The way on not checked to fit (`room.fits(on…)`)** | **no** |
| **`feats.forget` left out of `wentThrough`** | **no** |
| **`mission.forget` left out of `wentThrough`** | **no** |
| **`combat.startX/Y` not moved to the exit** | **no** |
| First reached → last reached in the list (`t < firstT` removed) | no: the one test lists the farther mouth first, so "last in the list" also picks the right one |
| Edge check on the right side only removed, or without the ship's radius | no: the test's mouth is at the left edge, 10 e over it |

### Findings, round 2

#### R2-B1 — Brist: a mouth near a wrapping seam still misses fast objects that come over it

- **Where.** The new check (`LevelRules.java:765-772`) keeps the mouth's radius plus the largest ship's radius inside the field. That is 6 e of margin with the shipped tuning, while one step at the hard cap is 12.5 e (17.5 e for a cannon shot). The wormholes are judged before the wrap (`World.java:541` before `:543`), on the unwrapped position beyond the edge. In the next step the object begins inside the mouth, so it never passes.
- **Scenario.**
  - Setup: a 4000 e wrap field, and the pair "ut" at (3954, 2000) with radius 40, the closest the check accepts.
  - A stone comes west over the seam at 1500 e/s along the mouth's centre line, from 16 evenly spread starting phases.
  - Result: **it misses the mouth in 8 of 16** and flies through it, ending at x ≈ 3130.
  - At 300 e/s it misses in 0 of 16.
- **Why it matters.** This is round 1's B2 and B3 again in a smaller strip: the same approach passes or not by chance, and only at speed.
- **Suggested fix.** In a wrap field, add the longest step, `(hardCap + largest muzzle speed)·dt` (17.5 e with the shipped data), to the edge margin. Otherwise, judge a pass against the mouth's wrapped image too.

#### R2-B2 — Brist: four of the new rules are untested

None of these plants made a test fail (see the table above):

- **`feats.forget` in `World.wentThrough`.** Without it, the SLING aerobatic and laps are again given for a straight flight through a pair round a body (`Feats.java:123`, `:141`).
- **`mission.forget`.** Without it, a mission's lap and sling goals again count the jump round the body (`Mission.java:885`, `:901`).
- **`combat.startX/Y` moved to the exit.** Without it, `Mission.passed` (`Mission.java:710`) sees a path from the step's start to the far mouth, across the field.
- **`room.fits` on the way on** (`Wormholes.java:202`). Without it, the object can be put inside a wall's radius, though no wall edge crosses its way.

The ADR states all four. Only `passages.forget` among the "did not fly the way" parts is held by a test.

**Weaker gaps (Notering):**

- The first-reached test (`WormholeRulesTest.theFirstMouthThePathReachesTakesItWhateverTheOrder`) uses one list order only.
- The edge test (`WormholeTest.aMouthThatReachesOverTheFieldsEdgeIsAnError`) covers the left edge, with the mouth's centre already over it. A right, top or bottom side, or the ship's radius in the margin, can be dropped unseen.

#### R2-N1 — Notering: a gate crossed in the same step, before the mouth, no longer counts

- **Where.** `World.wentThrough` moves `combat.startX` to the exit. `Mission.passed` (`Mission.java:710-726`) runs after the wormholes in the same step, so it now measures the step from the exit to the exit: no path.
- **Scenario.** A mission gate lies within one step (≤ 12.5 e) before a mouth's rim. A ship that crosses both in one step does not count the gate.
- **The other way round.** In round 1's code, the path ran from the step's start to the far mouth, a line across the field. The `> width / 2` guard drops only the longest such paths.
- **Assessment.** The fix is the better of the two, and the case is narrow. I did not run it; this is from reading the code.
- **Race gates.** `race.step` runs before the wormholes and is not affected.

#### R2-N2 — Notering: a sling or lap flown before the mouth is lost

- **What happens.** `passages.forget`, `feats.forget` and `mission.forget` clear what was flown before the mouth. A ship that swings 150° round a sling body and then leaves through a mouth whose pair is outside the near zone gets no bonus, aerobatic or mission sling.
- **Assessment.** This follows the ADR's rule ("only what the ship flies round the body after it came out counts"). It is a builder's choice, for the customer's list.

#### R2-N3 — Notering: `LooseCollisions.restart` has no effect

- **Why.** `LooseCollisions.startX/Y` are read only in `resolve`, which runs before the wormholes (`World.java:559`). `rememberStart` (`World.java:553`) overwrites them before the next `resolve`. So `restart` changes nothing. It is harmless.
- **The test.** `WormholeRulesTest` holds only that it is called, not an effect.

#### R2-N4 — Notering: a mine laid in the step can still pass from behind the gun

- **Where.** A loose (not anchored) mine is laid in `combat.fire`, after the loose objects move. It gets the ship's velocity minus the muzzle speed (`Combat.java:354-356`). Unlike shots, loose objects have no "fired in this step" guard in `Wormholes.step`.
- **Scenario.** A minelayer inside or right beside a mouth lays a mine that is judged from a step behind it. This is B4's case, for mines.
- **Not run.** From reading the code; the shipped mine weapon is not in `TestWorlds`.

#### R2-N5 — Notering: the ADR overstates when the rim has no room

- **The ADR says:** "If the rim itself is in a wall or a body, which the level's check leaves only to a body that circles a moving one…".
- **What the code does.** The check keeps the rim clear by the largest ship's radius only. A loose object larger than that, such as a stone of radius 10 against a fighter's 6, finds no room at a rim that sits at the closest wall distance allowed. It never passes there, at any speed.
- **Fix.** The wording should say so, or the check should take the largest loose object's radius as well.

### Not checked, round 2

- I did not run the mission gate case (R2-N1) or the laid mine case (R2-N4).
- I did not run any mission, team mode or Waves match with wormholes.
- How it plays remains for the W9b human check.
