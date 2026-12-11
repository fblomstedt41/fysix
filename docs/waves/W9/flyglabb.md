# W9 gate: flight-lab review (round 1)

Reviewer: `flyglabb-domare`, 2026-12-11. Worktree `fysix2-w9`, branch `w9` at `f37d628d`, clean tree. I judged it afresh. The earlier round's report was lost; I used only what `docs/adr/0104` records of it.

## What I ran and read

- **The lab.** `./gradlew labb --rerun`, run twice on `f37d628d`, plus the cached report from 10:49. The three `matvarden.csv` files are identical line for line, apart from the machine's step times. Result: 98 of 98 requirements and 6 of 6 guide values.
- **A W8 baseline.** I exported `main` (`0e3e6201`, the W8 gate) with `git archive` into my scratch folder and ran its `./gradlew labb`. I then diffed its measurements against W9's.
- **Tests, run fresh with `--rerun`:**
  - `:sim:test`: `DeterminismTest`, `TurningObjectsTest`, `WaveShadowTest`, `WorldWaveTest`, `MissionMatchTest`.
  - `:ai:test`: `MatchDeterminismTest`.
  - `:session:test`: `ReplayTest`.
  - All 46 tests pass.
- **Probes of my own.** These are scratch Java programs built against the jars of both builds. They are not in the repository.
  - The lab's scripted flight and `DeterminismTest`'s script, tick by tick in both builds.
  - The lab's pendulum, tick by tick in both builds.
  - An energy audit of 40 to 60 stones in closed boxes, with and without gravity.
  - Heaps settling in a bin, a flat bin, and a notch on a planet with asteroids.
  - Stones riding an orbiting moon for ten minutes.
  - Spinning stones at up to 1 500 e/s in a room of walls 1 e thick.
  - A turning stone in a level with drag.
  - The gravity curves of Novan (`novan.json`) and Klippan (`belagringen.json`).
- **Code read.** The W9 diff of `sim/` and `assets/data/tuning.json` (`git diff main..w9`), `docs/adr/0104` and its three addenda, and `docs/adr/0091`'s addenda of 2026-12-11 on Klippan.

## Measured against expected

### The guide values of chapter 21 and what follows from them

| Point | Measured (W9) | Expected | Deviation | Source |
|---|---|---|---|---|
| Pass at the sling body's surface, at half the escape speed (in at 250 e/s): turn | 80.05° | about 85° | −5.8 % (within the lab's 20 %) | lab, `passage` |
| Pass at the surface, at the full escape speed (in at 500 e/s): turn | 38.00° | about 40° | −5.0 % | lab |
| Speed gained past a moon in orbit (moon at 120 e/s) | at most 66.17 e/s | at most 2 × 120 = 240 e/s | 28 % of the ceiling; the requirement's floor of 30 is met | lab, `slunga` |
| Past a stationary body without sling bonus: speed out minus speed in, same distance | 2.9·10⁻⁷ and 1.9·10⁻⁷ e/s (the two passes); 9.9·10⁻⁷ e/s (the moon held still) | 0 | none worth the name | lab |
| A cannon hit on a Fighter at rest: change of speed | 2.22 e/s (the recoil is also 2.22) | a little over 2 e/s | as expected | lab, `vapen` |
| Circular orbit at two surface radii, ten minutes (72 000 steps): distance | 599.54 to 600.46 e | 570 to 630 (±5 %) | at most 0.09 % | lab, `bana` |
| Pull, landable planet: strongest / at the surface / at and past the range | 80 / 80 / 0 e/s² | ≤ 80 / 80 / 0 | none; largest step between samples 0.13 e/s² | lab |
| Pull, sling body | 250 / 250 / 0 e/s² | ≤ 250 / 250 / 0 | none | lab |
| Pull, Novan (new in W9; surface gravity 900, range 2 500) | 900 / 900 / 0 e/s² | ≤ 900 / 900 / 0 | none; largest step per 0.25 e is 1.80 | my probe `PCurve` |
| Pull, Klippan (new in W9; surface gravity 50, range 600) | 50 / 50 / 0 e/s² | ≤ 50 / 50 / 0 | none; largest step per 0.25 e is 0.25 | my probe `PCurve` |
| Escape speed from the surface, landable planet and sling body | 193.1 and 463.9 e/s | about 220 and 500 | −12 % and −7 %: the range is finite, as at every gate since W1 | lab |
| Soft cap during a sling (in at 250, 400 and 450 e/s): speed out with the cap minus speed out without it | 0 e/s | 0 | none: the cap does not brake the sling (the lesson of 0.1) | lab, `fartak` |

### Edges, determinism and W9's own physics

| Point | Measured | Expected | Deviation | Source |
|---|---|---|---|---|
| Top speed (1 500 e/s) against a wall 1 e thick and against the sling body | 110 + 76 shots, all bounced, deepest −0.05 e | none through, none inside | none | lab |
| Spinning stones (spin up to the 25 rad/s cap), 1 500 e/s, room and slanted wall 1 e thick, 2 min, 3 seeds | 0 escapes, 0 crossings | 0 | none. Speeds up to 1 977 e/s after impacts between objects, as on W8 (up to 2 091): this is 0104's N5 from before W9 | `PThin`, W9 and W8 |
| Total energy (kinetic + turning + potential), stones in a closed box, 8 runs of 2 to 5 min, g 0/20/35/80 | never above the start (Emax/E0 = 1.000000) | never above the start | none. Single-step rises are of the same size as on W8; this is 0104's N3 from before W9 | `PEnergy`, W9 and W8 |
| Stones lying on an orbiting moon, 10 min | stay where they lie, spin 0 | stay | none, as on W8 | `PMoonRide` |
| The lab's two scripted flights, 120 checkpoints | 0 differ; three lab runs and my probe give the same final sum, `0x2b919ad11f9020d8` | 0, same sum | none | lab, `PFlight` |
| Heap at rest: still stones that turn | see finding B1 | none turn | **deviates** | `PRest*`, `PPlanetHeap` |
| Lab measurements W8 → W9, every line | only two lines differ: the state sum, and the pendulum period, 6.917 → 6.925 s (one step; 7.01 ± 0.21 expected) | unchanged apart from the sum | the pendulum, see N2 | diff of `matvarden.csv` |

### The reference sums of the W8 gate

| Sum | W8 gate | W9 (`f37d628d`) | Changed? | Explained by a decision note? |
|---|---|---|---|---|
| `DeterminismTest` | `0xf4e9a937045e0a77` | `0x3dc6b311882869e2` | yes | Yes: `0104`, "The reference sums", from five new tuning names summed. **Checked:** my copy of the test's script gives the same ship and stone state on every one of 7 200 steps, bit for bit, on W8 and W9, and the two builds' sums are the two values. |
| `MatchDeterminismTest` | `0x67babce9189b0f90` | `0x4ba26170f03cd841` | yes | Yes: `0104`, same reason. The test passes with the new value. I did not compare its course between the builds, so the "no behaviour moved" part is the note's word. |
| The flight recording `replay/v1/flight.replay`, end sum | `65d12372cebf7c6f` | `af15a76ba4d009e6` | yes; the sample's `end` line was re-recorded in `0a100230` and `d5150686`, as W8 did in `866fa1b` | Yes: `0104`. `ReplayTest` passes (15 tests). I did not compare the course between the builds. |
| The lab's state sum after 120 s | `0x3109249f7b185a09` | `0x2b919ad11f9020d8` | yes | Yes: `0104`. **Checked:** the lab's flight is identical between W8 and W9 on every one of 14 400 steps, ship and loose object, bit for bit, and W8's build gives `0x3109249f7b185a09`. |

The later fixes `33378c6f` (a stone at rest on stones) and `226a80ff` (a won player's ship is not hurt) moved none of the four sums. That matches the 2026-12-11 addenda.

## Findings

### B1. Still stones and asteroids in a heap two or more deep keep turning. **Brist**

**What.** I let heaps settle for 3 to 10 minutes, then watched them for one minute. Stones that do not move keep turning, and never stop.

- **Flat bin, 40 stones, after 5 min:**
  - 20 to 34 of the 40 turned more than 0.01 rad in the watched minute (g 50, 80 and 80; seeds 5, 2 and 6).
  - The worst stone turned **15.5 rad** in the minute, while no stone moved 0.5 e (g 80, seed 6).
  - On W8 the same heaps jitter just as much in place. Their fastest jitter is 12 to 21 e/s on both builds.
- **Asteroids on a planet, 30 shaped asteroids in a notch on top of a planet** (radius 300, surface gravity 80), after 3 min and after 10 min:
  - 12 and 10 of the 30 turned.
  - None moved more than 0.02 e.
  - The worst, `a29`, turned **6.6 rad (about 380°) a minute** at a steady −0.12 rad/s. It lies on other asteroids, not on the planet or a wall.
- **Bin with a slope, 40 stones, after 10 min:** 33 of 40 turned, the worst 5.6 rad a minute.

The results are deterministic: the same command gives the same figures.

**Where.**
- `sim/.../internal/LooseCollisions.java:258`: the gate. Friction (`rub`, line 312) applies when two objects close faster than `RESTING_FACTOR · DT ·` gravity. The still rule (`rest`, line 343) applies only otherwise.
- `Mover.java:305`: the wall and body still rule, which only covers resting contacts.
- In a heap, the pressure of the stones above makes contacts jitter closed faster than the gate's 2 · g / 120 (1.33 e/s at g 80). So friction acts on the jitter, and `rest` never runs for those contacts.
- `0104`'s addendum of 2026-12-11 names this "the review's N1" and counts it as 2 of 451 stones, in bins of 24. My one-layer bins of 24 stones agree: 0 and 7 turned. In heaps three or four deep it is most of the stones.
- `TurningObjectsTest.aHeapOfStonesComesToRestOnAPlanetOnAFloorAndInANotch` (line 170) heaps three stones, and the cradle test (line 226) drops one stone onto two. Both are too shallow to see this.

**Why it matters.**
- `0104` promises that "a stone that stops turning at rest" (addendum, "What only a person can judge"), and the game's aim is that "things come to rest on planets as they did". In a deep heap that is not so.
- Asteroids are drawn turned (`SceneBuilder`). An asteroid pile that a player builds in the editor (`ObjectKind` offers asteroids) on a planet will show rocks lying still and spinning in place, up to a full turn a minute.
- It is also state: `spin ≠ 0` is summed.

**Why not a Hinder.** No shipped level has a shaped loose object (I checked every file in `assets/levels/`), and round stones, cargo, containers and mines are not drawn turned. It is invisible in what ships today.

**A direction, not a prescription.** For example, give the contact the still rule by its slide alone, `|along| < REPORT_SPEED`, whatever the closing speed. Or damp the spin of an object whose own speed stays below `REPORT_SPEED`. Either one should then be shown by a test with a heap three layers deep.

### N1. The lab measures none of W9's physics. **Notation**

No lab scene has turning objects, a wave shaded by a wall or body, a world wave, or the won-mission rule. `0104` ("The flight lab") says so and leaves it to the tests. The lab is unchanged by W9 apart from the two lines above, so it cannot catch B1, which the tests miss too.

A scene with a deep heap at rest (speed and spin over a minute), a wave behind a wall (the push against 0.4 of the open one), and a world wave's reach would put W9's rules among the numbers the gate reads.

### N2. The lab's pendulum strikes the beam at the top of each swing. **Notation**, from before W9

**What.** In `TetherScene.swinging` (`lab/.../TetherScene.java:225`), the cargo hits the underside of the left beam `vänster` at steps 416 and 1 236. The impacts are 23.9 and 8.2 e/s, at (1 012.9, 994). The swing reaches 74.6°, which takes the cargo, radius 6, up to the beam's underside at y 1 000. So the "pendulum period" (FX_R04.24) is measured on a pendulum that bounces off a beam on each left swing.

**What changed in W9.** This is also why the period moved by one step, 6.917 → 6.925 s, which `0104` (N1) records without a cause. The two builds are identical up to step 416. At the strikes, W9's friction now turns the cargo and changes the tangential speed after the second strike: vx −1.27 against −0.87 e/s on W8.

The value is still within 7.01 ± 0.21, and FX_R04.24 has its own tests. Starting the swing lower, or moving the beam, would make the scene measure what it claims to.

(The `Destroyed` event at step 1 577 in that scene is the idle second ship falling to the bottom edge at (5 800, 6), not the cargo.)

### N3. Nothing slows a spin but a contact. **Notation**

**What.** A stone given −4.32 rad/s by a slanted bounce, in a level with drag 0.5 (FX_R04.16):

| Time | Speed | Spin |
|---|---|---|
| 5 s | 16.2 e/s | −4.324 rad/s |
| 20 s | 0.009 e/s | −4.324 rad/s |

So the stone hangs still in a resisting medium and turns for ever.

**Where.** `World.java:737` damps only the velocity. In the code, spin is written only by contacts, the cap, `Mission`'s teleport and `LooseCollisions.rest`: `grep "spin\["` finds no other writer. Atmospheres (FX_R04.30) and current zones (FX_R07.03.09) are the same from my reading of the code; I did not run them.

**Why it matters.** Only for drawn asteroids, in a level with drag, an atmosphere or a zone: a rock that has stopped and keeps spinning. In vacuum, keeping the spin is right.

### N4. Stale words about the moving bodies' shadow. **Notation**

**What.** Two places still give the old rule:

- The Javadoc of `Waves.shade` (`Waves.java:265`) says "The bodies are where they are now". The code uses the bodies' places when the wave started (`bodyX`, `bodyY` and `inside`, per wave), as the class Javadoc and `0104`'s addendum say.
- `0104`'s "Decisions" section still says "The bodies are where they are at that step" and names `Waves.SHADOW_GRACE`. The addendum's own rule ("where this addendum differs, this addendum holds") covers the ADR, but not the Javadoc.

**Physics.** For a world wave, which lives up to 37 s in Flykten's field, a moving moon's shadow stays where the moon stood. Flykten has only the star, which the wave starts inside, so no shipped mission is affected.

## Combinations I worked through and found sound

- **Turning against a wall** (`Mover.slideAndTurn`) and **between objects** (`LooseCollisions.rub`). I re-derived the contact point's slip, the torque signs, and the slip change of push · (1 + 1/k). The friction never more than stops the slip, so it only removes energy. Between two loose objects it keeps linear and angular momentum. The energy audit agrees: no run ever went above its starting energy.
- **The sling, the soft cap and a world wave.** Inside Novan's range of 2 500 e, the engine's higher limit and "no fall-back" apply. Outside, a ship thrown by the wave falls back to the soft cap. The soft cap still takes nothing during a pass (lab: 0 e/s).
- **The won-mission rule** (`Combat.hurt`/`destroy` and `Mission.spares`). It changes damage only, not motion. A crushed ship was never destroyed by the simulation, so nothing is left stuck by the rule. `MissionMatchTest` passes (8 tests).
- **Gravity.** Klippan's and Novan's curves keep to the rule: never above the surface gravity, 0 at the range, continuous.

## What I did not check

- That `MatchDeterminismTest`'s and the replay sample's courses are unchanged between W8 and W9. I checked this for `DeterminismTest` and the lab only.
- The sums on Windows and Linux.
- `FlyktenTest`, `BelagringenTest` and the slow chaos run.
- Whether 25 rad/s looks like spinning or flicker, whether a world wave feels like a chase, and whether the shadow reads as shelter. I cannot see or feel the game; those belong to the human check.

**Verdict:** the physics holds against every guide value and the four sums' changes are explained and, for two of them, shown by an identical course. One Brist (B1, heaps that turn in place) should be fixed in W9 but does not block the gate.
