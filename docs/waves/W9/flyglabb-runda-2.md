# W9 gate: flight-lab review (round 2)

Reviewer: `flyglabb-domare`, 2026-12-11. Worktree `fysix2-w9`, branch `w9`. I judged the fix at `853f5bf4`; the only later commit, `f6f41214`, is documents only. The fix is the merge of `809543a3` (each loose object gets a drift; `LooseCollisions.settle` stops a resting object's spin) and `acf10049` (the Javadoc of `Waves.shade`).

Round 1 (`docs/waves/W9/flyglabb.md`) found B1: still stones in heaps two or more deep keep turning. This round asks four things:

- Does the fix remove B1?
- Does it hold in the three places the builder did not check: a deep heap on an orbiting moon, heaps that slide or throw, and the step-by-step courses of the duel and the replay?
- Is anything new broken?
- Do the lab's guide values still hold?

## What I ran and read

- **The lab.** The lead ran `./gradlew labb --rerun` on this tree; `build/labb/` was written at 15:08:53. I read `rapport.md` and diffed `matvarden.csv` against round 1's run. I did not run the lab myself, because the lead was running it and then the soak in the same tree.
- **Three builds, outside Gradle.** All are scratch copies, not in the repository. They were compiled with `javac` and deleted afterwards.
  - **pre:** `f37d628d`'s `sim/src/main`, the round-1 tree without the fix.
  - **post:** the tree's own `sim.jar`, built at 15:06. It holds the drift, and its sums match `0104`.
  - **W8:** `0e3e6201`'s `sim` and `format`, with W8's `tuning.json`.
  - For the duel and the replay, `ai` and `session` main were compiled at `853f5bf4`. The worktree's `ai` and `session` test classes supplied the setups (`DuelLevelsTest`, `BotWorlds`, `Fixtures`).
- **Probes of my own** (scratch Java programs):
  - **Full-state courses.** Every step, a 64-bit sum of the whole visible state: every ship and its status, and every loose object with angle and spin, every shot, body and wave, and the match. This ran for four scripts:
    - `DeterminismTest`'s script;
    - `MatchDeterminismTest`'s duel;
    - the replay sample `replay/v1/flight.replay`;
    - the lab's scripted flight.
  - **Round 1's heap probes**, rerun on pre and post.
  - **A heap watcher.** It lets a heap settle for 3 min, then watches minutes 4 to 8. For each minute it counts:
    - "still": the stone moved at most 0.5 e;
    - "still and turning": a still stone turned more than 0.01 rad;
    - the fastest stone;
    - "stuck-fast" steps: steps in which a stone had over 20 e/s both before and after the step, yet moved under 0.05 e.

    The scenes are:
    - a bin 1 000 e wide with stones of radius 8 to 33;
    - a bin 200 e wide with stones of radius 8 to 12 in rows of seven, the builder's kind;
    - 30 asteroids in a notch on a planet (round 1's heap);
    - two or three layers of stones or asteroids on a moon, still or in orbit at 42 and 120 e/s, measured against the moon.
  - **A bin of walls inside a moving moon's reach.**
  - **A stone at rest struck off-centre**, and **a stone set at rest on slopes** of 3° to 30°.
  - **An energy and burst audit** of round and shaped heaps.
  - **A scratch variant of post** that does not put the angle back.
- **Code read.**
  - `git diff f37d628d..853f5bf4` of `sim/`;
  - `0104`'s addendum "a heap at rest stops turning";
  - `TurningObjectsTest.aHeapManyStonesDeepComesToRestInTurningAsInPlace`;
  - `Mover.bounce` and `slideAndTurn`;
  - `LooseCollisions.collide`.
- **Not run:**
  - Gradle tests, because the soak was running in the tree. I reproduced the four reference sums with my copies of the scripts instead.
  - `TurningObjectsTest`, the perf run and the soak itself.

## Measured against expected

### The guide values (the lead's lab rerun on this tree)

`matvarden.csv` is the same as round 1's, line for line, except for two things: the state sum, and the machine's step times.

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Pass at the surface, half the escape speed (in at 250 e/s): turn | 80.05° | about 85° | −5.8 % (lab tolerance 20 %) |
| Pass at the surface, full escape speed (in at 500 e/s): turn | 38.00° | about 40° | −5.0 % |
| Gain past a moon in orbit (120 e/s) | at most 66.17 e/s | at most 240 e/s | within the ceiling; floor of 30 met |
| Stationary body, no sling bonus: speed out minus speed in | 2.9·10⁻⁷ and 1.9·10⁻⁷ e/s; the moon held still, 9.9·10⁻⁷ | 0 | none |
| Cannon hit on a Fighter at rest | 2.22 e/s; recoil 2.22 | a little over 2 e/s | as expected |
| Circular orbit at two surface radii, 10 min | 599.54 to 600.46 e | 570 to 630 | at most 0.09 % |
| Pull, landable planet: strongest, at the surface, at and past the range | 80, 80, 0 e/s² | ≤ 80, 80, 0 | none |
| Pull, sling body | 250, 250, 0 e/s² | ≤ 250, 250, 0 | none |
| Soft cap during a sling (in at 250, 400 and 450): out with cap minus out without | 0 e/s | 0 | none |
| Pendulum period (FX_R04.24) | 6.925 s (shown as 6.93) | 7.01 ± 0.21 | unchanged since round 1 |
| Lab totals | 98 of 98 requirements, 6 of 6 guide values | all | none |

### Determinism and courses, before and after the fix

Each row compares the full visible state on every step, pre against post.

| Script | Steps | Steps that differ | Sum, pre → post | Expected |
|---|---|---|---|---|
| `DeterminismTest`'s script | 7 200 | 0 | `0x3dc6b311882869e2` → `0xd6ecf9de551e44a8` | the `0104` values. **Shown.** |
| `MatchDeterminismTest`'s duel (Månringen, medium bots, seeds 0 and 1) | 7 200 | 0 | `0x4ba26170f03cd841` → same | unchanged. **Shown.** There is no loose object at the start or the end, so the rule has nothing to act on. |
| Replay sample `replay/v1/flight.replay` | 120 | 0 | plays to `af15a76ba4d009e6` → `dd92c0fad2e95663` | post equals the recorded `end` line. **Shown.** The one stone is in orbit and touches nothing. |
| The lab's flight | 14 400 | 0 | `0x2b919ad11f9020d8` → `0x1e14f245d0ef8b0a` | the lab report's value. **Shown.** |
| The same run, twice | – | – | `DeterminismTest`'s script and a planet heap: identical output both times | identical |

So the sums moved only because the drift is summed. In none of the four scripts did the rule change a step.

### Round 1's B1 cases (stones still in the watched minute, and turning)

| Heap | pre: turning (worst) | post: turning (worst) | post: anything else |
|---|---|---|---|
| Flat bin, g 50, seed 5, after 5 min | 20 (6.78 rad) | 0 | still |
| Flat bin, g 80, seed 2 | 31 (2.66 rad) | 0 | went on sliding: 23 moved more than 0.5 e, fastest 26 e/s |
| Flat bin, g 80, seed 6 | 34 (15.5 rad) | 0 | still |
| Flat bin, g 35, seed 1 | 22 (0.48 rad) | 0 | still |
| Planet heap, seed 1, after 3 / 10 min | 6 (0.28) / 9 (0.66 rad) | 0 / 0 | 8 and 11 asteroids crept 2.4 to 3.0 e a minute, without turning |
| Planet heap, seed 2, after 3 / 10 min | 12 (6.6) / 10 (6.6 rad) | 0 / 0 | still |

### The heap sweep: 56 heaps per build, minutes 4 to 8

The heaps are bins of both widths under g 35, 50 and 80, seeds 1 to 8, plus planet heaps of seeds 1 to 8. The same runs give the same figures each time; I checked this against an earlier pass.

| Build | Still stone-minutes | Still and turning (worst in a minute) | Runs with a stone over 30 / 60 e/s | Fastest | Stuck-fast stone-steps (runs) |
|---|---|---|---|---|---|
| W8 | 8 818 of 10 800 | 0 (spin did not exist) | 19 / 6 | 432 e/s | 780 491 (22) |
| pre | 8 731 of 10 800 | **6 723** (76.5 rad) | 6 / 2 | 76 e/s | 274 819 (11) |
| post | 8 927 of 10 800 | **247** (4.5 rad) | 13 / 4 | 259 e/s | 238 608 (15) |

Expected: no still stone turns, and no stone is thrown out of a heap at rest. The fix takes the turning of still stones from 77 % of still stone-minutes to 2.8 %. What remains is almost all in heaps where a wedged stone keeps firing: 228 of the 247 stone-minutes (see R2-N1). The throws are discussed in R2-N1.

### Moving bodies

| Case | pre | post | Expected | Deviation |
|---|---|---|---|---|
| Three layers (99 stones) on a still moon, 4 seeds: still and turning | 210 stone-minutes | 0 | 0 | none after the fix. In 3 of 4 seeds both builds creep, from 1.8 to 9.1 e a minute. |
| Three layers on a moon in orbit at 42 e/s (orbit radius 1 500), 4 seeds: still and turning | 168 | 4 (worst 0.11 rad) | 0 | small |
| The same: still stone-minutes, and worst move in a minute | 191 of 1 980; 56.6 e | 156 of 1 980; 24.6 e | a heap at rest | never at rest, in either build. W8: 52 of 1 980, 85.6 e. See N3. |
| Orbit at 120 e/s | 0 still stone-minutes | 0 | at rest | as above |
| Two layers of asteroids, 42 e/s: still and turning | 17 | 0 | 0 | none |
| **Bin of walls under g 80, with a moon whose reach covers it** (moon at 60 e/s, surface gravity 1, reach 4 000) | 32 of 40 still stones turning, 25 rad a minute | **the same, bit for bit** | 0 | **deviates: R2-B1** |
| The same, moon surface gravity 60, reach 1 500, passing in and out of reach | 40 of 40 turning, 23 to 27 rad | 38 of 40 turning, 5.1 rad, while the moon was in reach; 0 while it was out | 0 | **deviates: R2-B1** |
| The same, moon at 120 e/s, surface gravity 120, reach 1 500 | 37 of 40, 16 rad | 36 of 40, 3.3 to 4.1 rad a minute | 0 | **deviates: R2-B1** |
| The same bin with no moon | 29 to 36 of 37 to 40 still stones turning, up to 8 rad | 0 | 0 | none |

### Other combinations

| Point | pre | post | Expected | Deviation |
|---|---|---|---|---|
| Stone at rest on a slope, g 80, 3° to 30°: distance and speed after 1, 3 and 5 s | 3° and 5° hold; 10° gives 75.29 e and 30.07 e/s at 5 s | identical on every slope | unchanged | none. Rolling starts later: at 7°, spin · r / v is 0.22 at 1 s, against 1.00 before; both are 1.00 at 3 s. |
| A stone of radius 12, at rest on the floor, struck 10 e above its centre by a stone at 200 e/s | leaves at 95.56 e/s with +0.639 rad/s | leaves at 95.56 e/s with **0 rad/s**; after landing it turns by rolling, −0.16 to −0.32 rad/s | the hit's turn kept | **R2-N2** |
| A shaped heap with a burst (g 80, seed 1): the variant that does not put the angle back | – | identical to post, bit for bit | – | Putting the angle back is not what makes the bursts in this heap. |
| Energy of 40 round or shaped stones in a bin, g 35 and 80, 10 seeds each, minutes 1 to 6: runs with a stone over 60 e/s | 4 of 40 | 8 of 40; fastest 193 e/s, against 114 before | – | see N1 |

## Findings

### R2-B1. A heap on walls inside a moving body's reach still turns as before. **Brist**

**What.** The drift is measured against "the body whose surface lies nearest, of those whose reach it is within" (`LooseCollisions.frame`, line 419). For a heap lying on walls, that body may be a moon in orbit that the heap does not touch. Then the drift of a stone lying still is the moon's speed, so the test `drift < Mover.REPORT_SPEED` (line 407) never holds.

- In a bin of walls under g 80, with a moon going round at 60 e/s whose reach covers the bin, the post build gives exactly the pre build's figures: 32 of 40 still stones turn, up to 25 rad a minute.
- With a moon passing in and out of reach, 36 to 38 of 40 still stones turn, 3 to 5 rad a minute, while it is in reach. They stop when it leaves.

**Where.** `sim/.../internal/LooseCollisions.java:398` (the frame) and `:419` to `:424` (`frame`). `0104`'s addendum ("A moving moon") checked one layer on a moon, but not a heap near one.

**Why it matters.** This is round 1's B1 again, under a condition the editor allows and that shipped levels have: walls and an orbiting moon in one level, as in `flyglabb.json`, `kometbanan.json`, `manringen.json` and `tvillingarna.json`. An asteroid pile on a ledge near a moon's path spins in place while the moon is in reach. As with B1, no shipped level has a shaped loose object, so it is not a Hinder.

**A direction, not a prescription.** Measure the drift against what the object rests on: the velocity of a touched body (`Mover`'s surface velocity), 0 for a wall, or the frame its supports have. Alternatively, take a body as the frame only near its surface. A test with a heap in a bin inside a moving moon's reach should show it.

### R2-N1. Wedged stones store speed they do not move by, and throw it into the heap; the fix brings the throws halfway back toward W8. **Notation**, the mechanism from before W9

**What.** In heaps that throw a stone, one stone is wedged: it stays put while its speed grows by gravity each step. Every few seconds the stored speed goes into a neighbour.

- **Planet heap, seed 7, post.** Asteroid `a18` sits within 0.002 e from step 35 385 to step 35 398, while its downward speed grows from 189.7 to 196.4 e/s, about 0.48 e/s a step. At step 35 399 it jumps 7.4 e, and its neighbour `a12` leaves at 67 e/s. This repeats every 426 to 725 steps, with stored speeds of 196 to 237 e/s. The planet's escape speed from the surface is 193 e/s.
- **The cause.** `LooseCollisions.resolve` gives each pair one impulse, in a fixed order, and only if they close (`collide`, line 261). The separation passes (line 132) then move the objects apart without touching their speeds. A stone pressed into two or more neighbours keeps whatever closing speed the single pass leaves, and gains g · DT each step.
- **It is not new.** W8, with no friction, is worst: 22 of 56 heaps have stuck-fast steps, 19 throw a stone over 30 e/s, and one throws at 432 e/s. W9 before the fix: 11, 6, 76 e/s. After the fix: 15, 13, 259 e/s. The heaps are chaotic, and 13 against 6 of 56 is suggestive rather than proven. Still, the energy audit points the same way: 8 against 4 of 40 runs over 60 e/s. So the builder's 162 e/s sliding bin is this mechanism. The fix did not create it, but it gives up about half of what W9's friction had won.
- **It also feeds the turning that is left.** In the flat bin of g 80, seed 7, post, a wedged stone fires all through minutes 4 to 8 (50 398 stuck-fast steps). 13 to 16 still stones turn 2 to 4.5 rad a minute there. Over the whole sweep, 228 of the 247 still-and-turning stone-minutes after the fix are in heaps with stuck-fast steps. Every heap with any of them had a stone over 26 e/s in the watched minutes.

**Why it matters.**
- A heap at rest holds hidden speed. It can kick a stone faster than the planet's escape speed.
- It makes heaps twitch and slide for minutes.
- It is state, so it is summed, and it differs where nothing visibly moves.

It is from before W9, so it is not this wave's Brist. I recommend it as its own item: for example, iterate the impulses, or remove the closing speed where a separation pass moves a pair apart. The builder reports trying the latter "for the jitter", not for this.

### R2-N2. An object at rest that is struck loses the turn of the hit. **Notation**

**What.** In the probe above, the struck stone left at 95.56 e/s with no spin; before the fix it left with +0.639 rad/s. It touched the floor and the striker in that step, and its drift was still 0, so `settle` zeroed the spin. The striker, which was not at rest, kept its own spin. The rule removes only energy, but it also removes angular momentum that the hit gave. That is the "few steps late" of `0104`, except that the hit's turn is never given back; what turn the stone gets later comes from rolling.

**Why it matters.** Only for drawn asteroids. A rock lying on the ground that is shot off-centre slides off without turning, then starts to roll. Whether that reads as wrong is for the human check.

### R2-N3. A heap two or more deep on an orbiting moon never comes to rest. **Notation**, from W8

**What.** Three layers on a moon in orbit at 42 e/s keep sliding over the moon: up to 24.6 e a minute after the fix, 56.6 e before it, and 85.6 e on W8. Only 156, 191 and 52 of 1 980 stone-minutes are still, and none at 120 e/s. One layer lies still, as `0104` says. On a still moon, three layers creep 1.8 to 9.1 e a minute in 3 of 4 seeds, in pre and post alike. The fix does what it should there: still stones on a moon do not turn (4 stone-minutes against 168, at most 0.11 rad).

**Why it matters.** A pile left on a moon will be seen drifting. This is not the fix's doing.

### R2-N4. The new test cannot see R2-B1, and picks its seeds. **Notation**

`TurningObjectsTest.aHeapManyStonesDeepComesToRestInTurningAsInPlace` (line 436) runs three heaps of one seed each (lines 446 to 448), chosen as "ones whose heaps have settled by two minutes". No heap in it is near a moving body, and none slides, so it can show neither R2-B1 nor R2-N1. In my sweep after the fix, no still stone turned in any heap whose fastest stone stayed under 26 e/s in the watched minutes. So its bound holds for heaps that have come to rest.

### Round 1's findings

| Finding | Status |
|---|---|
| B1, still stones in deep heaps turn | **Fixed** for heaps on still ground and on still or orbiting moons: still-and-turning fell from 6 723 to 247 of about 8 800 still stone-minutes, and the rest is tied to R2-N1. **Not fixed** inside a moving body's reach (R2-B1). |
| N1, the lab measures none of W9's physics | Unchanged. The lab could not have seen B1 or R2-B1. |
| N2, the pendulum strikes the beam | Unchanged: 6.925 s. |
| N3, nothing slows a spin but a contact | Unchanged, as `0104` says. |
| N4, the stale Javadoc of `Waves.shade` | **Fixed** in `acf10049`. I read the diff. |

## What I did not check

- Gradle's own runs of `TurningObjectsTest`, `DeterminismTest`, `MatchDeterminismTest` and `ReplayTest`. I reproduced their scripts and sums outside Gradle instead.
- The perf run (`frame` loops over every body for every object each step), the soak and `FlyktenTest`.
- The sums on Windows and Linux.
- Ships or motherships resting in or carrying a heap.
- Whether a heap that stops turning looks at rest, and whether a struck rock that only starts turning when it rolls looks right. I cannot see or feel the game; that is for the human check.

**Verdict:** the fix holds every guide value and every course, and it stops still stones turning on still ground and on moons; one Brist remains (R2-B1: a heap inside a moving body's reach turns as before), and it does not block the gate.
