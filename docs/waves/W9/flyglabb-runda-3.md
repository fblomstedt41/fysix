# W9 gate: flight-lab review (round 3)

Reviewer: `flyglabb-domare`, 2026-12-11. Worktree `fysix2-w9`, branch `w9`. I judged the fix at `43e3e018`. That is the merge of `f908772e`, which adds `FreeBodies.restsOn`: the drift is measured against what an object lies on. The only later commit, `b984c937`, is documents only (`docs/adr/0110`), and `sim/`, `format/`, `ai/` and `session/` main are the same at both.

Round 2 (`docs/waves/W9/flyglabb-runda-2.md`) left one Brist, R2-B1: a heap on walls inside a moving moon's reach kept turning, because its drift was measured against the moon. This round asks four things:

- Does the fix remove R2-B1, in my own cases and at reach 1 500?
- Does it hold in the gaps the builder named?
  - a body moved by something other than its own orbit;
  - an object touching a wall and a body in the same step;
  - an object touching only a ship.
- Do the courses and the guide values still hold?
- Which of R2-N1 to R2-N4 still stand?

## What I ran and read

- **The lab.** I ran `./gradlew labb --rerun` on this tree; `build/labb/` was written at 20:13. Then I read `rapport.md`.
- **Gradle tests.** I ran `./gradlew :sim:test --tests …TurningObjectsTest :sim:slowTest --tests …TurningObjectsTest`. Both passed:
  - the quick class has 9 tests, 9.3 s; `aHeapManyStonesDeepComesToRestInTurningAsInPlace` took 9.3 s of that;
  - the slow test, `deepHeapsOfEverySeedInARangeThatComeToRestDoNotTurn`, took 126 s.
- **Builds outside Gradle.** All are scratch copies, compiled with `javac` and deleted afterwards.
  - **post2:** `853f5bf4`'s `sim/src/main`, round 2's build, which still has `frame()`.
  - **post3:** `HEAD`'s `sim/src/main`.
  - **post3i:** post3 with counters added to a scratch copy of `LooseCollisions.settle`. Its runs gave the same figures as post3, bit for bit. The counters are:
    - spin stops;
    - spin stops within 0.5 s of a change of `restsOn` on an object moving over 20 e/s against what it now lies on;
    - changes of `restsOn`;
    - steps in which a touching object lay on the level.
  - For the duel and the replay, `ai` and `session` main were compiled at `HEAD`, with the worktree's `ai` and `session` test classes for the setups.
- **Probes.** These are round 2's programs, reused unchanged, plus three new ones:
  - **full-state courses**, which sum every visible thing on every step;
  - **`PFrame`**, round 2's R2-B1 case: a bin of 40 stones under g 80 with a moon in orbit. Settled 3 min, then minutes 4 to 6 watched;
  - **`PWatch`**, the heap watcher;
  - **`PStruck`** and **`PSlope`**;
  - **`P3Scenes`** (new): a heap two rings deep on a moon that is moved in three ways:
    - **nested:** a moon circling a moon that circles a point;
    - **simple:** the same speed on a plain orbit, for comparison;
    - **stopmoon:** a moon whose orbit a mission stops every 20 s and starts every 31 s;
    - **scrape:** a moon at 42 e/s carrying its heap under a wall that reaches to 30 e above the moon's surface.
  - **`P3Ship`** (new): a ship landed on a stopped moon, with stones dropped on it; the moon starts at 40 s;
  - **`PAudit`** (new): a wrapper that prints post3i's counters.
- **Code read.**
  - `git diff 853f5bf4..43e3e018` of `sim/`;
  - `0104`'s addendum "a heap near a moving moon";
  - `Bodies.update`, which sets `vx = (nextX − x) / DT` for every body each step;
  - the order of `World.step` (`rememberStart`, `motherShips.move`, `resolve`, then `wrap`);
  - every use of `restsOn` and `driftX`: add, swap-remove, hash, and `Mission`'s move.
- **Not run:** the perf run, the soak, and the sums on other systems.

## Measured against expected

### The guide values (my lab run on this tree, 20:13)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Pass at the surface, half the escape speed (in at 250 e/s): turn | 80.05° | about 85° | −5.8 % (lab tolerance 20 %) |
| Pass at the surface, full escape speed (in at 500 e/s): turn | 38.00° | about 40° | −5.0 % |
| Gain past a moon in orbit (120 e/s) | at most 66.17 e/s | at most 240 e/s | within the ceiling; floor of 30 met |
| Stationary body, no sling bonus: speed out minus speed in | 2.86·10⁻⁷ and 1.93·10⁻⁷ e/s; the moon held still, 9.87·10⁻⁷ | 0 | none |
| Cannon hit on a Fighter at rest | 2.22 e/s; recoil 2.22 | a little over 2 e/s | as expected |
| Circular orbit at two surface radii, 10 min | 599.5 to 600.5 e | 570 to 630 | at most 0.09 % |
| Pull, landable planet: strongest, at the surface, at and past the range | 80, 80, 0 e/s² | ≤ 80, 80, 0 | none |
| Pull, sling body | 250, 250, 0 e/s² | ≤ 250, 250, 0 | none |
| Soft cap during a sling (in at 250, 400 and 450): out with cap minus out without | 0 e/s | 0 | none |
| Hard cap, 1 500 e/s into a wall and a body: deepest in after a step | −0.05 and −0.06 e | ≤ 10⁻⁶ | none |
| Pendulum period (FX_R04.24) | 6.93 s | 7.01 ± 0.21 | unchanged since round 1 |
| The lab's flight, run twice: checkpoints that differ | 0 of 120 | 0 | none |
| Lab totals | 98 of 98 requirements, 6 of 6 guide values | all | none |

Every figure is the same as round 2's.

### Determinism and courses, post2 against post3

Each row compares the full visible state on every step.

| Script | Steps | Steps that differ | End sum | Expected |
|---|---|---|---|---|
| `DeterminismTest`'s script | 7 200 | 0 | `0xd6ecf9de551e44a8` | unchanged. **Shown.** |
| `MatchDeterminismTest`'s duel (Månringen, medium bots, seeds 0 and 1) | 7 200 | 0 | `0x4ba26170f03cd841` | unchanged. **Shown.** |
| Replay sample `replay/v1/flight.replay` | 120 | 0 | plays to `dd92c0fad2e95663`, equal to its `end` line | unchanged. **Shown.** |
| The lab's flight | 14 400 | 0 | `0x1e14f245d0ef8b0a` | unchanged. **Shown.** |
| The same run twice (`DeterminismTest`'s script on post3) | 7 200 | 0 | identical output | identical |

The four courses are also byte-identical to round 2's recorded outputs. The same probe runs gave identical figures every time; post3 and post3i gave the same figures in 16 of 16 scene runs.

### R2-B1: a bin of walls inside a moon's reach

This is round 2's `PFrame`: a bin under g 80, settled 3 min, with minutes 4 to 6 watched. "Still" means moved at most 0.5 e in the minute, and "turning" means still and turned more than 0.01 rad.

**Seed 1, the case as I built it in round 2.**

| Moon | post2: still, turning, worst a minute | post3 | Expected |
|---|---|---|---|
| 60 e/s, surface gravity 1, reach 4 000 (covers the bin) | 40/40, **32**, 25.1 rad (round 2: 32, 25 rad) | 40/40, **0** | 0 |
| 60 e/s, surface gravity 60, **reach 1 500** (passes in and out) | 34 to 36/40, **34 and 30** while in reach, 5.0 rad | 40/40, **0** | 0 |
| 120 e/s, surface gravity 120, **reach 1 500** | 40/40, **36 to 37**, 2.5 rad | 40/40, **0** | 0 |
| 60 e/s, surface gravity 60, reach 2 000 (the builder's) | 40/40, **40**, 30.3 rad | 40/40, **0** | 0 |
| No moon | 40/40, 0 | 40/40, 0 | 0 |

**Seeds 1 to 8, 24 stone-minutes per seed per moon.**

| Moon | post2: still stone-minutes, turning, worst; seeds with any | post3 | Deviation |
|---|---|---|---|
| No moon (baseline) | 883/960, 34, 0.36 rad; seeds 2, 4, 5 | **identical** | – |
| Covering, 60 e/s, surface gravity 1, reach 4 000 | 888, **827**, 79.2 rad; all 8 | 924, **44**, 0.31 rad; seeds 4, 5, 7 | at the level of the baseline |
| Passing, 60 e/s, surface gravity 60, reach 1 500 | 819, **502**, 17.5 rad; all 8 | 850, **23**, 3.35 rad; seeds 4, 5 | at the level of the baseline |
| Passing, 120 e/s, surface gravity 120, reach 1 500 | 846, **778**, 11.6 rad; all 8 | 847, **19**, 0.45 rad; seeds 4, 5 | at the level of the baseline |
| Passing, 60 e/s, surface gravity 60, reach 2 000 | 887, **597**, 54.6 rad; all 8 | 948, **29**, 3.36 rad; seed 5 | at the level of the baseline |

Some of post3's minutes still have a still stone turning: 23 minutes in all, the no-moon baseline included. **In every one of them a stone went 21 e/s or faster.** In 97 quiet minutes the fastest stone had a median of 8.4 e/s. Those turning minutes are R2-N1's wedged stones, the same signature the baseline without a moon has. Two cases are the largest:

- **3.35 rad** in seed 5 under the passing moon of surface gravity 60. The fastest stone went 27.8 e/s while the worst move was 0.86 e. The moon's pull stirs that heap differently from the baseline's seed 5.
- **0.31 rad** under the covering moon, seed 5. All 40 stones lay still, yet the fastest went 37 e/s.

### The heap watcher, post2 against post3

These are the scenes of round 2's sweep, settled 3 min and watched minutes 4 to 8. 40 runs per build.

| Scenes | Result | Expected |
|---|---|---|
| Flat bin, narrow bin and planet heap, g 80, seeds 1 to 8 (24 runs) | **identical** output in both builds, stuck-fast counts included | identical: these frames were the level or a still planet before, and still are |
| Three layers on a still moon, seeds 1 to 4 | identical | identical |
| Three layers on a moon at 42 e/s, seeds 1 to 4: still stone-minutes, still and turning | post2: 156 of 1 980 still, 4 turning (0.11 rad). post3: 153 still, 0 turning | 0 turning |
| Three layers on a moon at 120 e/s | 0 still in both | as round 2 (R2-N3) |
| Two layers of asteroids at 42 e/s | post2: 80 still, 10 turning (0.11 rad). post3: 26 still, 2 turning (0.34 rad) | small; these heaps slide (R2-N3) |

The moon runs differ step by step between the builds. A stone's frame is now found through its contacts rather than the moon's reach, and its first contact starts from the level. After that the heaps are chaotic. In post3i, after the first minute, **no touching object lay on the level** in any moon heap with no walls. That is 0 of about 1.5 million object-steps per run, in nested, simple and stopmoon, seeds 1 to 4. So what the heap lies on is found all the way up.

### The gaps the builder named

**A body moved by something other than its own orbit.** Each row is a heap two rings deep (60 stones), settled 2 min and watched 3; seeds 1 to 4, 180 stone-minutes per seed. The first two figures are "still stone-minutes / turning" over the four seeds.

| Scene | post2 | post3 | post3i | Expected |
|---|---|---|---|---|
| **nested:** a moon (40 e/s around a parent) on a parent moon (42 e/s around a point) | 47 / 16 (0.70 rad) | 49 / 14 (0.73 rad) | 60 frame changes per run (each stone once, level to moon); 0 spin stops after a change | no stone measured against the wrong frame. Shown. |
| **simple:** the same speed on a plain orbit | 21 / 1 | 23 / 1 | 60; 0 | as above |
| **stopmoon:** the orbit stopped every 20 s and started every 31 s | 68 / 3 (0.82 rad) | 63 / 9 (1.59 rad) | 60; 1 spin stop after a change, at under 20 e/s | as above |

None of these heaps comes to rest: their fastest stones go 17 to 44 e/s against the moon, as R2-N3 says for heaps on an orbiting moon. The few still-and-turning stone-minutes are of the same size in both builds. By reading, the frame follows any body motion. `Bodies.update` sets every body's `vx` from its positions at this tick and the next. So an orbit around a moving parent, or a stop or start, gives a frame velocity equal to what the body actually moved in the step. **Checked**, for the two kinds of body motion the code has.

**An object touching a wall and a body in the same step** is the **scrape** scene. The body wins. post2 and post3 judge such a stone alike, against the moon. Still-and-turning:

- post2: 1 of 82 still stone-minutes;
- post3: 0 of 28.

In post3i, seeds 1 to 4, the counters show:

- **148 to 286 frame changes per run.** Scraped stones flip between the level (the wall) and the moon from step to step.
- **10 to 45 spin stops** on stones moving 20 to 35 e/s against what they then lie on, within 0 to 4 steps of a change. In seed 4 that removed spins up to 1.04 rad/s, 0.36 on average.
- **7 to 312 touching object-steps** lying on the level, of about 1.55 million.

See R3-N1.

**An object touching only a ship.** In `P3Ship` a ship lands on a stopped moon. Three stones (radius 6) are dropped on it, and the moon then orbits from 40 s to 160 s. The stones roll off the ship and lie on the moon beside it, touching the moon. The output is identical in both builds, and the stones lie still without turning from 20 s on. I could not make a stone rest on a ship alone: a ship is one circle, about the size of a stone. So the case is checked only by reading. See R3-N2.

### Other combinations, post2 against post3

| Point | Result | Expected | Deviation |
|---|---|---|---|
| Stone at rest on a slope, g 80, 3° to 30° | identical. At 10°: 75.29 e and 30.07 e/s at 5 s, as in round 2 | unchanged | none |
| Stone at rest, struck 10 e above its centre at 200 e/s | identical: leaves at 95.56 e/s with spin 0, then −0.164 rad/s once it rolls | the hit's turn kept | R2-N2, unchanged |

## Findings

### R2-B1. Fixed.

In the bin inside a moving moon's reach, still stones no longer turn because of the moon. I checked my round-2 cases and reach 1 500 at surface gravity 60 and 120:

- Seed 1, as I built it: from 32 to 40 turning stones of 40 (up to 30 rad a minute) to 0.
- Seeds 1 to 8: from 502 to 827 still-and-turning stone-minutes per moon to 19 to 44. That is the level of the bin with no moon (34). All of it lies in minutes where a stone goes 21 e/s or faster, which is R2-N1.

The fix also keeps every course and every reference sum bit for bit, and gives the same figures as round 2 wherever no body moves.

### R3-N1. After a change of what it lies on, an object's drift still holds the old frame for a few steps. **Notation**

**What.** When `restsOn` changes (`LooseCollisions.java:453` to `:455`), the smoothed drift is not carried over into the new frame. It keeps what it had against the old one, and the new frame's figures enter at 1/60 a step (`:463`). For a step or a few, an object that is moving fast against what it now touches can be judged at rest. Its spin is then set to 0 and its angle put back (`:467` to `:470`).

In the scrape scene, stones riding the moon are scraped along the wall. Their frame flips between the level and the moon from step to step: 148 to 286 changes per run. Each run had 10 to 45 spin stops on stones moving 20 to 35 e/s against what they then lay on, within 0 to 4 steps of a change. They removed spins up to 1.04 rad/s. Two things feed it:

- **The body wins.** A stone touching the moon and the wall in one step is judged against the moon (`World.java:927` passes the body, and `LooseCollisions.java:118` takes it), so the wall's rub on it is undone.
- **The lag.** When it lies on the wall alone, the drift has not yet caught up.

**Why it matters.** Only for drawn asteroids, and only for an object scraped between a moving body and a wall. The turn the wall gives it is lost for a few steps at a time. It is smaller than what it replaces: in post2 the frame was the moon all the time, inside its reach. It is the same lag as R2-N2. A direction, not a prescription: when `restsOn` changes, add the old frame's velocity minus the new one's to the drift, so that the drift is the object's own movement against the new frame. Whether it can be seen is for the human check.

### R3-N2. What an object lies on is kept stale where nothing is found. **Notation**

**What.** An object keeps its old `restsOn` when its contacts find nothing. That happens in three cases:

- it touched only a ship: no `meet` is noted (`LooseCollisions.java:303` to `:306`);
- it touched only anchored objects: an anchored mine is not moved (`World.java:894`), so it never touches a wall or a body, and it is skipped in `settle`;
- it touched only objects whose pairs did not close in the step.

The value is right while it is still the right frame. It is wrong after an object has moved from one frame to another and then rests only on a ship or on laid mines. Two examples:

- A stone that fell off a moon onto a field of laid mines is measured against the moon. It never counts as at rest and can turn as R2-B1 did.
- A stone that came off walls and lies only against a ship landed on a moving moon is measured against the level.

**Where seen.** In my probes the stale cases are rare:

- 0 object-steps lying on the level in the moon heaps after the first minute;
- 7 to 312 of about 1.55 million in the scrape scene, where scraped stones re-enter the heap.

I could not build a lasting rest on a ship alone (`P3Ship`).

**Why it matters.** Little in today's levels: shaped asteroids on mines, or on a ship on a moon, are an edge. It is the builder's own listed gap, confirmed by reading and bounded by the probes.

### Round 2's findings

| Finding | Status |
|---|---|
| R2-B1, a heap in a moving body's reach turns | **Fixed** (above). |
| R2-N1, wedged stones store speed and throw it | **Stands, unchanged.** The bins and planet heaps are bit-identical in post2 and post3, stuck-fast counts included. It also carries all of the turning left in heaps after the fix, with or without a moon: every such minute has a stone at 21 e/s or more. |
| R2-N2, a struck stone at rest loses the hit's turn | **Stands, unchanged** (`PStruck` is identical in both builds). R3-N1 is the same lag at a change of frame. |
| R2-N3, a heap two or more deep on an orbiting moon never rests | **Stands.** In both builds none of the two- and three-layer heaps came to rest on a moon at 42 or 120 e/s, on a nested moon, or on one that stops and starts. The fix changes which stones count as at rest, not whether the heap slides. |
| R2-N4, the test cannot see R2-B1 and picks its seeds | **Resolved.** The quick test now has a bin under a covering moon and one under a passing moon; the builder reports it fails without the fix (I did not check that). The new slow test takes seeds 1 to 8 of five kinds, none picked. I ran both; both pass. Two limits are stated in `0104`. A heap counts as at rest only below 20 e/s, so R2-N1 heaps are left out by design. The test moons have surface gravity 1; my probe covers 60 and 120 at reach 1 500. |
| Round 1's N1 to N3 (the lab measures none of W9's physics; the pendulum strikes the beam; nothing slows a spin but a contact) | Unchanged. The lab could not see R2-B1 either. |

## What I did not check

- Whether the quick heap test fails without the fix. That is the builder's claim.
- The perf run. `frame()`'s loop over the bodies is gone. The new spread loop in `settle` repeats until nothing changes, over at most the pairs that met. With at most 199 objects that is small, but I did not time it.
- The soak, and the sums on Windows and Linux.
- A lasting rest on a ship alone, or on laid mines (R3-N2). Both are checked by reading only.
- Whether a heap near a moon's path looks at rest, and whether a scraped rock that briefly stops turning looks right. I cannot see or feel the game; that is for the human check.

**Verdict:** R2-B1 is fixed, every guide value, course and reference sum holds, and what remains is two Notations (R3-N1, R3-N2) plus R2-N1 to R2-N3, which still stand; nothing blocks the gate from the flight lab's side.
