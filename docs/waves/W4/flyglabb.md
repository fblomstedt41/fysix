# Flight-lab judge's report, W4

Date: 2026-12-01. Commit reviewed: `ae2b62c`. Machine: Apple M1, macOS.
Written by the review agent `flyglabb-domare`. I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository.

**Outcome: no Hinder, 4 Brister, 10 Noteringar.**

**Summary.** The core physics of W4 holds up:
- Momentum is conserved in every collision with a loose object, and restitution is exactly 0.5.
- The W3 obstacle (H1), where pushing ships stood still while their speed grew, does not come back with loose objects.
- Nothing tunnels, and nothing ends up inside a wall or a body, even after 30 minutes of chaos.
- The same run gives the same state sum every time.
- A cannon hit moves a fighter by 2.73 e/s, which meets FX_R05.03.

What does not hold up is how big the new effects are compared with each other:
- **The bomb throws its own thrower about as hard as its target** (B1).
- **The bomb and the large wave turn a ship's own cannon shots back onto it** (B2). Decision 0041 and decision F in the playtest protocol say this does not happen.
- **The jet only pushes things whose centre is inside the cone** (B3). A fighter's jet cannot move an asteroid with a radius of 60 e or more at all.
- **No lab scene covers any W4 physics** (B4). Each of B1–B3 would have shown up in the first scene written for it.

I cannot see the window, hear the sound or feel the controls. How the pushes feel is for the playtest.

## 1. How the review was done

| What | How |
|---|---|
| The lab | I ran `LabRunner` twice from my own build of `git archive ae2b62c`. I did not use the jars in `build/`, because they are older than the commit. Both reports match each other and `build/labb/rapport.md` in every line except the step times. `matvarden.csv` is the same apart from the step times |
| Read | Code: `World`, `Waves`, `Jets`, `Explosions`, `Combat`, `Shots`, `LooseCollisions`, `Respawns`, `SpeedLimits`, `Ships` (mass and acceleration). Tests: `WaveTest`, `JetTest`, `BombTest`. ADRs `0039`–`0045` and `0051`. Chapters 5, 6, 14 and 21, and the W4 requirements in `krav.yaml`. Data: `tuning.json`, `fighter.json`, `cannon.json`, `bomb.json`, `shrapnel.json`, both rule sets and the four levels. Also the playtest protocol `docs/waves/W4/spelprov.md`, which was untracked in the working tree while I worked (another agent's file) |
| My own runs | Nineteen small programs outside the repository (E1–E10 and variants). They were compiled against the same build and used the shipped data files. Each case below says what was set up |

What the words mean: **run** means I ran it myself. **Read** means I read it in the code. **Computed** means I worked it out by hand. **Assumed** means I took it as given without checking.

## 2. Measured against expected

### The lab and chapter 21's guide values

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 29 of 29 requirements, 5 of 5 guide values (run twice) | – | – |
| State sum after 120 s, two runs | `0x4389f4ce7dc918d6` both times | the same | none |
| Turn at half the escape speed | 80.05° | about 85° | −6 %, within the 20 % tolerance |
| Turn at the full escape speed | 38.00° | about 40° | −5 %, within |
| Largest speed gain past the moon | 66.17 e/s | at most 240 | within |
| Past a body standing still | 2.9·10⁻⁷, 1.9·10⁻⁷ and 9.9·10⁻⁷ e/s | 0 | none |
| Circular orbit at two surface radii, ten minutes | 599.5–600.5 e | within 5 % | within (±0.08 %) |
| Pull | At most the surface gravity, 0 at the range, largest jump 0.13 and 0.25 e/s² | – | within |
| A cannon hit on a fighter at rest | 2.727 e/s, at 100, 300 and 1,000 e (run, E1) | just over 2 (chapter 21), at least 2 (FX_R05.03) | within. The push comes from the relative speed. A target that flies away more than about 160 e/s faster than the shooter gets less than 2 e/s per hit (computed) |
| Eight hits a second against the engine | 6 hits/s × 2.73 = 16.4 e/s², which is 8 % of 200 (computed) | just under a tenth | within |
| Recoil per shot | −2.727 e/s. Shooter and target together have zero momentum (run) | 0.05 × 600 / 11 | none |

The lab values are the same as at the W3 gate. W4 did not change gravity, slingshots or orbits.

### W4's physics

| Point | Measured (run unless marked otherwise) | Expected | Deviation |
|---|---|---|---|
| Wave push on a fighter (mass 11) at distance d | Small: 52.7 at 10 e, 36.4 at 100 e, 18.2 at 200 e. Medium: 180 at 10 e, 127 at 300 e, 91 at 500 e. Large: 709 at 100 e, 545 at 1,000 e, 364 at 2,000 e, 182 at 3,000 e. Every value fits Δv = 2·(R − d)/11 e/s | 2·(R − d)/11, from impulse/reach = 2 for all three sizes (computed) | none. See N1 for how the sizes compare |
| How far the pushed fighter travels | Below 450 e/s it keeps its speed: 1 s of drift equals Δv. Above 450 e/s the soft cap pulls it back in open space. After a large wave at 100 e it has gone 670 e in 1 s and 1,841 e in 3 s | – | – |
| Wave damage near the centre | Small 10.4 at 10 e. Medium 38.4 at 10 e, 8 at 200 e. Large 144 at 100 e, 80 at 500 e | impulse × 0.02 × (1 − d/(R/4)) | none |
| Wave at exactly a ship's centre | No push and no damage. At 10⁻⁹ e away: 182 e/s and 40 damage (medium) | the full push | N3 |
| A fighter destroyed next to another (small wave and 11 pieces of shrapnel) | At 15 e: 49.7 e/s, 7.2 wave damage and 1 shrapnel hit (4.6). At 100 e: 35.8 e/s and nothing else | – | – |
| **Bomb, thrower coasting after the throw** | Goes off 300 e ahead after 2 s. **The thrower is thrown back at 408.5 e/s** and takes no damage | ADR 0044: "if it is within the reach". Playtest F5: about 400 (computed) | **B1** |
| Bomb, thrower already moving at 300 e/s | Goes from +301.7 to −146.0 e/s, a kick of 448 e/s | – | B1 |
| Bomb, thrower brakes from the moment it is pushed | Still travels about 415 e backwards (computed 408.5²/400 = 417) | – | B1 |
| **Bomb, wall 300, 600 or 1,000 e behind a coasting thrower** | Hits the wall at 408.5 e/s and is destroyed under both Modern and Klassisk | – | **B1** |
| Bomb hits a fighter 30 / 60 / 150 / 280 e ahead | Target: 548 e/s and 29.1 damage every time. Thrower: 542 / 528 / 485 / 422 e/s with 27.8 / 24.6 / 15.1 / 1.4 damage | "pushes more than it hurts" (FX_R06.04.07) | B1: the thrower is hit almost as hard as the target |
| Wall impact that destroys a fighter at full health | 380 e/s head-on (computed: 80 + 150/0.5). The bomb reaches that within 364 e of the blast, the large wave within 1,910 e | – | N1 |
| **Own cannon shots after a wave among them** (1 s of fire, then the wave 300 or 600 e ahead) | Small and medium: 0 hits. **Bomb: 2 and 3 own hits (20 and 32 damage). Large: 2 and 5 own hits (43 and 102 damage), and the ship is destroyed** | 0041 and decision F: "blown aside, not turned around" | **B2** |
| Shooting a large asteroid (mass 600, hull 300) from 300 / 800 / 1,500 e | 300 e: destroyed (3 own shots, 1 shrapnel, 69 wave damage). 800 e: destroyed (7 own shots, 1 shrapnel). 1,500 e: survives (1 hit) | – | B2 |
| Asteroids: shots needed | 6 (mass 30, hull 50), 9 (mass 100, hull 100), 25 (mass 600, hull 300) | – | – |
| Shrapnel speed after its own explosion | Small 300 + up to 120 e/s. Large: 1,900 e/s in the view, held to 1,800 when it moves | – | N2 |
| Jet on a fighter on the axis, A at full thrust for 1 s | Centre 13 e behind (touching): −63.3 e/s, moved 50 e. 26 e: −43.8. 40 e: −24.5. 60 e: −3.0. 66 e and beyond: 0. Two steps at 26 e: −2.22 e/s | 0042: about 1 e/s a step at 26 e | none |
| **Jet on a fighter off the axis, 20 e behind** | 2 e to the side: full push. **4 e to the side: nothing**, though the fighter has a radius of 6 | – | **B3** |
| **Jet on a loose object touching the nozzle**, as a share of the engine's force over its mass | Radius 5: 91 %. Radius 14: 76 %. Radius 30: 49 %. Radius 50: 16 %. Radius 59: 1 %. **Radius 61 or more: 0** | "pushes away objects in levels A and B" (FX_R05.05). Asteroids can be moved by the jet (FX_R05.13) | **B3** |
| Jet through a 2 e wall | Pushes a rock behind it at 132 e/s² | – | N7 |
| Shots fired through a thrusting ship's jet | Still hit: 3 of 6 in 1 s, against 4 of 6 without the jet | – | none |
| Loose object hits a fighter: momentum, restitution | Momentum before = after to 0.01, separating speed exactly 0.500 of the closing speed (5 cases, mass 10–1,000, 100–300 e/s) | conserved, 0.5 | none |
| Damage from a loose object hitting a fighter | Mass 10 at 300 e/s: 64.7. Mass 100 at 200: 53.5. Mass 100 at 300: 127.8. Mass 1,000 at 100: 10.3. Mass 1,000 at 200: 59.3 | over the threshold × 0.3 | – |
| A fighter pushes a rock it touches for 3 s (the W3 H1 case) | Mass 10: 472.7 e (rigid pair: 471.4), 314.6 e/s (314.3). Mass 100: 89.4 e (89.2). It keeps that speed when released | as a rigid pair | none. H1 does not come back |
| A fighter presses a rock against a wall for 5 s | Never inside the wall or the rock (smallest gap 0.000). Speeds at most 19 e/s. After release, at most 0.5 e/s | no overlap, no stored speed | none |
| A fighter falls onto a rock lying on a planet | Directly above: it rests on the rock and jitters at 0.23 e/s. 3 e to the side: it slides off and lands | – | – |
| Two rocks stacked on a planet, 60 s | The top one slides off. Both lie still | – | none |
| A heavy rock resting on a landed fighter | Two contacts every step. Impact speed 3 (mass 100), 30 (1,000) and 59 (2,000) e/s. Mass 3,000: the fighter is destroyed after 1.5 s, and again after each respawn under the rock | – | N5 |
| Recoil as an engine past the soft cap | Firing backwards in open space: about 480 e/s. Inside a body's range: 450 → 564 → 679 → 777 e/s after 10, 20 and 30 s | soft cap 450 + escape speed | N6 |
| The flight lab's ship (no class) and stone (radius 14, mass 400) | The ship's 5.5 e jet does not move the stone. An explosion 50 e from the stone moves it 0.71 e/s, while the ship 450 e away is thrown at 165 e/s | – | N9 |
| **Determinism with every W4 effect.** 4 fighters with seeded random controls (cannon, bomb, engine), 40 rocks and asteroids, a planet, a moon in orbit, walls | 10 min, run in two separate processes, two runs each: 600 checkpoints, 0 differences, `0x1d19fe4d7bc3d54d` all four times. 30 min: 1,800 checkpoints, 0 differences | the same | none |
| Long chaos run, 30 min (the same setup with 999 lives) | 441 ships destroyed, 1,885 explosions, 1,425 bombs. NaN: 0. Deepest into a wall or body: 0.000 e. Largest move in one step: 12.500 e (loose object) and 10.3 e (ship) | at most 12.5 e (hard cap) | none |
| Reported speed above the hard cap | 3 steps in 10 min for loose objects. Shots up to 3,173 e/s in the view | – | N2 |

## 3. Obstacles (Hinder)

None. Nothing I measured makes speed or energy out of nothing, tunnels, or behaves differently from one run to the next.

## 4. Flaws (Brister)

### B1. The bomb throws its thrower about as hard as its target

**What (run, E2).**
- A fighter that throws a bomb and does nothing else is thrown back at **408.5 e/s** when the bomb goes off 300 e ahead.
- With a wall behind it, at 300, 600 or 1,000 e, it hits the wall at 408.5 e/s and is destroyed under Modern and Klassisk alike.
- If it brakes from the moment it is pushed (its nose already points the right way), it still travels about 415 e (computed).
- If it is flying at 300 e/s when it throws, it gets a kick of 448 e/s.
- If it turns and flees, it cannot escape: the front moves at 800 e/s.
- When the bomb hits a fighter 30–150 e ahead, the thrower is thrown at 485–542 e/s against the target's 548. It takes 15–28 damage against the target's 29.

**Where.**
- `assets/data/weapons/bomb.json`, lines 4, 10, 15 and 16: thrown at 150 e/s with a 2 s fuse, so it goes off about 314 e from the thrower. Its push of 6,000 reaches 1,200 e and falls off in a straight line.
- `Waves.java` lines 120–139 push every ship, the owner included.
- ADR 0044, line 30, says: "A bomb thrown at a ship close by throws the thrower as well, if it is within the reach." In fact the thrower is always within reach, unless it is more than 1,200 e from the blast when the front gets there. From rest, with the engine's 200 e/s², it cannot be.

**Why it matters.**
- FX_R06.04.07 asks for a bomb that "pushes more than it hurts". Against walls the push is the hurt: 408 e/s into a wall is (408 − 80) × 0.5 = 164 damage, more than a fresh fighter's 150.
- In the Cave every throw is a risk to the thrower.
- The playtest (T5, decision B) asks the customer about a computed 400 e/s. It does not say that this speed kills against a wall anywhere behind the thrower, unless the thrower brakes within about 400 e.

**What would change it (computed, for the customer to choose).**
- For a coasting thrower to stay under the 80 e/s wall-damage threshold, the push where it stands must be under 880. With a push of 6,000, that means a reach of at most about 370 e.
- Alternatively, keep the 1,200 e reach and make the bomb go off at least 1,020 e away, for example 250 e/s with a 4 s fuse.
- A third option is to leave the owner out of its own bomb's push. That is a rule change, not a value.
- The customer may also want the rocket jump. Then the ADR and decision B should say plainly what it costs.

### B2. The bomb and the large wave turn a ship's own shots back onto it

**What (run, E5c, E5b).**
- A fighter fires its cannon forward for 1 s. A wave then goes off among the shots, 300 or 600 e ahead.
- With the small or medium wave, no shot comes back.
- With the bomb's wave, 2 and 3 of its own shots hit it, for 20 and 32 damage.
- With the large wave, 2 and 5 of its own shots hit it, for 43 and 102 damage. Together with the wave this destroys the fighter.
- A fighter that shoots a large asteroid (mass 600) apart from 800 e is destroyed by 7 of its own shots and 1 piece of shrapnel.

**Where.**
- `Waves.java` lines 171–172 push a shot by the impulse over `max(shotMass, wave.leastMass)`. `tuning.json` line 45 sets the least mass to 5.
- A shot therefore gets up to 600/5 = 120 e/s from a small wave, 400 from a medium one, 1,200 from the bomb and 1,600 from the large wave. Against a muzzle speed of 600, the last two turn it round.
- ADR 0041 line 23 says: "At 5 a shot is blown aside, not turned around." The playtest protocol's decision F asks the customer to accept exactly that.
- `WaveTest.aWavePushesAShotAsIfItWeighedAtLeastTheLeastMass` (lines 114–134) tests an impulse of 1,000 only.

**Why it matters.**
- Firing at what you just bombed is natural, and it hurts you.
- The customer is asked to accept a decision that is not true for the bomb.
- In W5, when levels get asteroids, shooting a heavy one becomes lethal at the distances where you would shoot it.

**What would change it (computed).** The push a shot gets must stay below its speed relative to its owner. That means a least mass of at least 10 for the bomb and 13.3 for the large wave, with some margin. Another option is to cap the push on a shot at a share of its own speed. Decision F should be corrected either way.

### B3. The jet only pushes what has its centre in the cone

**What (run, E3).**
- The jet pushes a fighter 20 e behind and 2 e off the axis fully, and the same fighter 4 e off the axis not at all, although its radius is 6.
- A loose object touching the nozzle gets 76 % of the push at radius 14, 49 % at radius 30, 16 % at radius 50 and 1 % at radius 59.
- **From radius 61 it gets nothing**, because its centre is farther than the jet's 60 e from the nozzle.
- In the flight lab the ship's jet is 5.5 e long, so it can never reach the lab's stones (radius 14). That is N9.

**Where.** `Jets.java` lines 93–109. `change()` takes the object's centre point, and lines 53, 61 and 69 call it with the centre.

**Why it matters.**
- FX_R05.05 (`klar`) says the jet pushes objects in levels A and B away. FX_R05.13 says asteroids can be moved with the jet.
- With this code, the bigger the asteroid, the less the jet does, and from radius 61 it does nothing. The exhaust is still drawn hitting it.
- `JetTest` only uses points on and off the axis, so this is not covered.
- No shipped level has an asteroid yet, so the playtest cannot show it. W5 will place them.

**What would change it.** Measure the jet against the part of the object nearest the nozzle, or against the object's circle, not its centre.

### B4. No lab scene covers W4's physics

**What.**
- The lab has the same nine scenes as in W3: gravity, passage, slingshot, orbit, tunnelling, determinism, the shipped level, the soft cap and step time. None measures a W4 requirement: FX_R05.03–05.05, 05.08, 05.09, 05.13, 06.04.07, 06.07, 14.01, 14.02 or 14.05.
- The determinism scene has no weapons. Its ship's jet reaches nothing, and no loose object touches a ship (ADR 0051 says so).
- The duel's reference sum has no bombs and no loose objects, since the bot does not throw bombs.
- So nothing in the repository shows that bombs, waves, shrapnel and collisions with loose objects run the same way twice. My own runs show that they do (section 2), but they are not in the repository.

**Why it matters.** Each of B1–B3 shows up the first time its scene runs. The playtest protocol already asks for a bomb scene (F5).

**Scenes that would cover W4.** These are proposals for the builder. I did not build them.

| Scene | Measures | Would have caught |
|---|---|---|
| Shot momentum | Cannon hit on a fighter at rest (at least 2 e/s), recoil, total momentum, a hit on a loose object | – |
| Waves by size | Δv and damage against distance for a fighter and a stone of mass 400, for every size and the bomb. Count own shots that hit their owner | B2 |
| The bomb's thrower | Throw at rest and at 300 e/s, and at a target 60, 150 and 280 e away. The thrower's speed and damage against the target's | B1 |
| The jet | Push against distance and angle, and objects of radius 5–100 touching the nozzle | B3 |
| Collisions with loose objects | Momentum and restitution. A ship pushing a rock (the H1 case). A rock pinched against a wall. A rock resting on a ship on a planet | N5 |
| Determinism with weapons | Four fighters firing cannon and bombs among asteroids, two runs, one checkpoint a second | – |
| Asteroids | Hits to destroy one, by hull. The shooter's risk by distance and size | B2 |

## 5. Notes (Noteringar)

- **N1. How the wave sizes compare.**
  - All three sizes have the same slope: a fighter gets 2·(R − d)/11 e/s. That is at most 55 e/s from a small wave, 182 from a medium one and 727 from a large one.
  - A fighter's explosion pushing a neighbour at 36–50 e/s, and 20 cannon hits matching one small wave at its centre, seem in proportion.
  - The large wave is wall-lethal within about 1,900 e. That is half a duel level. The spec does ask for a large wave to go through the whole level.
  - The bomb (6,000 over 1,200 e) is a fourth size. Its slope is 2.5 times the others', so near its centre it pushes three times as hard as a medium wave. FX_R14.05 names three sizes, and the client draws the bomb between medium and large (√(6,000/600) ≈ 3.2).
  - No shipped object reaches mass 50, so medium and large waves only come from W5 on (playtest F1).
- **N2. Speeds above the hard cap in the view.** A wave adds speed after the step's cap. Movement stays capped: I measured at most 12.500 e per step. But `WorldView` reported a loose object above 1,500 e/s in 3 steps in 10 min, and a shot at 3,173 e/s. Anything in the client that reads velocity sees these values. The large wave also throws an asteroid's 64 pieces of shrapnel at 1,800–1,900 e/s.
- **N3. A wave exactly at a ship's centre does nothing** (`Waves.java` line 185, `d > 0`). At 10⁻⁹ e away it does everything. Bombs and wrecks cannot cause this, because a bomb goes off at least 9 e from the ship's centre. The lab's explosion command can, if it is placed exactly on the ship.
- **N4. Waves ignore the rules on self-hits and friendly fire.**
  - With both turned off, a bomb that went off next to a teammate hurt it for 27 (run, E9). It hurts its thrower too, within 300 e.
  - FX_R06.08 (`pågår`) says a level can turn off damage between teammates.
  - Every pilot in the game is on its own team (`GameMatch.java` line 58), so nobody meets this yet.
- **N5. A heavy rock resting on a ship is carried by a fresh impulse every step.**
  - There are two `Collided` events per step. Their impact speed grows with the rock's mass, and at mass 3,000 (gravity 80) it destroys the fighter, which counts as crushing.
  - At 20 e/s and above, the client plays a contact sound and sparks every step (`AudioDirector.java` line 31, `GameView.java` lines 188–196). That happens from about mass 700 under a fighter.
  - `Respawns.away` (lines 124–134) moves a loose object only 1 e clear of a start point. Under gravity it falls back onto the ship that just came back: three lives lost in 10 s under a rock of mass 3,000. This needs a heavy rock on a start point with no other start point free.
- **N6. Recoil is not held by the soft cap.** Inside a body's range, firing backwards takes a fighter from 450 to 777 e/s in 30 s. `SpeedLimits.addThrust` only limits the engine, and `fallBack` (lines 50–59) does nothing inside a range. It takes unusual play, but it is a way past FX_R04.15.
- **N7. The jet passes through walls,** as waves do until FX_R14.06 (W9). Through a 2 e wall it pushes a rock at 132 e/s².
- **N8. The drawn exhaust reaches farther than the jet.**
  - Computed from `Particles.java` lines 79–88 and `tuning.json`: the exhaust lies about 170 e behind a fighter at full thrust on average, and up to about 310 e. The jet ends 66 e behind its centre.
  - Chapter 5 says the particles draw the jet. A ship in the visible exhaust but beyond 66 e is not pushed.
  - Whether this reads wrong on screen is for the playtest.
- **N9. In the flight lab nothing shows a jet or a wave moving a loose object.**
  - The lab's ship weighs 1 and its jet is 5.5 e long. The lab's stones weigh 400 and have a radius of 14.
  - The lab's explosion moves a stone by at most 0.75 e/s, but throws the ship at up to 300 e/s.
  - The protocol's section 5 expects this. But the customer's tool for trying the physics cannot show the W4 signature on loose objects.
- **N10. Read, not run: shrapnel added when level B is full.** In `Combat.moveShots` (lines 233–251), a hit that destroys a ship adds shrapnel through `Shots.add` (lines 36–45). When level B is full, `add` removes the oldest shot. If that is the hitting shot itself, `push` and `remove` then act on another shot. This only matters at 2,048 shots, which no duel comes near.

## 6. Not checked

- How any of it looks, sounds or feels. That includes whether the bomb's self-throw is fun (a rocket jump) or a nuisance, and whether N8 shows on screen.
- Other operating systems' state sums.
- The step time under full load (`./gradlew perf`). I did not run Gradle tasks in the shared repository.
- The bot's handling of recoil. That is the telemetry analyst's question.
- The world wave and dampening behind walls (W9).

## 7. The gate

**No Hinder from my side.**

- B1 and B2 should be settled before the customer plays part 2 of the playtest. Either retune the bomb's values and the least mass, or correct decision F and put the measured numbers to the customer in decisions B and F. Otherwise the customer judges the bomb on a claim (F) that is wrong and on a number (400 e/s) without its consequence.
- B3 and B4 belong in this wave, because FX_R05.05 is `klar` and W4 is the physics wave.
- The Noteringar can wait. N1, N5 and N8 are worth the customer seeing before W5 places asteroids.
