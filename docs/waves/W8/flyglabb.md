# Flight-lab judge's report, W8 gate

Date: 2026-12-09 and 10. Commit reviewed: `a67ae68` (the tip of branch `w8`), in a detached worktree of its own. Machine: Apple M1, macOS. Other work shared the machine, a soak among it (load average 8–50).
Written by the review agent `flyglabb-domare`, in English at the customer's request. I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository, and it is not committed. My probes and their levels are outside the repository, in the session's scratchpad (`fj8/`).

Severity: **Obstacle** (*Hinder*: the gate must not be passed), **Defect** (*Brist*: to be fixed in the wave), **Note** (*Notering*).

**Outcome: 1 Obstacle (Hinder), 1 Defect (Brist), 8 Notes (Notering).**

## Summary

What holds:
- **The lab passes 80 of 80 requirements and 6 of 6 guide values.** My run matches the gate's copy row for row except the three step times. All five plots are the same byte for byte, and the state sum is the same (`0x3109249f7b185a09`). Every chapter-21 value that W7's reports print (the two turns, the gain past the moon, the still body, the cannon hit, the orbit) is the same here to the last digit.
- **The reference sums hold.** `DeterminismTest` passes (`0xf4e9a937045e0a77`). I ran it without the build cache together with seven other suites, six of them W8's: 55 tests, 0 failed.
- **The same run gives the same state.** I ran three minutes of Erövra flaggan on Vågskålen twice, in two processes. It had all four classes, all four new abilities, air round the planet and a hunting mother ship. All 18 state sums were the same.
- **The laser does not pass thin walls.** 1,833 beams had a line that met a wall 1 e or 0.1 e thick. 39 of them ended beyond it, and every one of those touched only a corner: less than 10⁻¹¹ e of its line lay inside the wall. Against a slanting wall 1 e thick, 0 of 1,331 beams got through.
- **The jump never passes or enters a wall.** I made 8,432 jumps by three classes at walls 1 e and 0.1 e thick, and 1,296 at a slanting wall. None got through and none overlapped. A ship stops touching the wall.
- **The shield pulse spares its own ship and pushes others exactly as FX_R14.02 says:** impulse × (1 − d/reach) / mass, to every digit printed.
- **No missile goes round for ever.** Each one dies at 5.000 s. It stops seeking once its target is outside its cone, and then flies straight.
- **The mother ship's parts never drift.** Over five minutes on a loop, with 243 impacts at up to 206 e/s and rockets and bombs, no part was ever more than 1.3·10⁻¹² e from where the ship's pose puts it. Its pull is 6 e/s² at 180 e and 1.5 at 360 e, and it is 0 at 700 e. The curve is continuous.
- **A mother ship pushes nothing through a wall or into a planet** (but see N1).
- **Air never throws anything.** A moon at 157 e/s that sweeps probes at rest gives them at most its own speed: 157.0 e/s without pull, and 166.8 with a pull of 30 e/s².
- **What a destroyed carrier drops never ends up beyond a thin wall.** I checked 3,949 drops in 1,936 runs.
- **The ball stays at home where the pulls cancel.** The pull there is exactly 0 on both levels, and the ball stays put for ten minutes.

What does not hold:
- **H1. Ships in the team modes run out of fuel, and nothing refuels them or brings them back.** None of the five team levels has a pad or a pickup. Ships come back only when destroyed, and in Samlarkamp almost no one is destroyed. I played 10-minute Samlarkamp matches with medium bots on all three of its levels. 47 of 48 bots ran dry 156–375 s in, and most then sat landed on an empty tank until the clock ran out. In 8 of 9 matches the last point came at 212–291 s. The setup offers 5 and 10 minutes.
- **B1. The shield pulse works inside a zone that forbids firing.** The cannon and the laser are stopped there, but the pulse is not. It pushed a ship 30 e away to 46.9 e/s and hurt it by 2.25. Bastionerna, a shipped duel level, has four such shelters, which its description calls a place where no one can shoot.

What I want the coordinator to see:
- **N4.** A Bomber carrying three crystals cannot lift straight up off Vågskålen's planet. It gets away by tilting and running along the ground. Nothing tells the player this.
- **N2.** The ball's tether breaks easily. The Defender's afterburner snaps it even when it is taut.
- **N5.** FX_R03.04's 25 % holds for ships without their magazines. As a match starts, the Scout and the Fighter differ by only 18 % in acceleration and 17 % in turn rate.

I cannot see, hear or feel the game. These are for the play test: whether the jump, the pulse and the missile are worth their slots, whether being pinned inside a mother ship's bow looks acceptable, whether the ball's tether is too brittle, and whether a person runs dry in a long team match as the bots do (H1).

## 1. How the review was done

| What | How |
|---|---|
| The lab | `./gradlew labb` in the worktree, once. `matvarden.csv` and the five SVGs compared with the gate's copy (`gate8/labb/`). Two plots rendered to images and looked at: the ten-minute orbit and the gain past the moon |
| Tests | `./gradlew :sim:test --rerun` for `DeterminismTest`, `JumpAndPulseTest`, `NewWeaponsTest`, `AtmosphereTest`, `MotherShipTest`, `FlagRuleTest`, `TeamModesTest` and `ResetTest` |
| My own probes | Nineteen small programs, compiled outside the repository against the jars Gradle built from this commit (`sim`, `format`, `ai`). They read its shipped data (tuning, the four classes, the eight weapons, `modern.json`, `bots.json`, and the shipped levels where named) and their own test levels. They use only the public API (`Simulation`, `WorldView`, `Bots.duel`). Raw probes give team modes a time limit, as the setup does; nothing else is changed |
| Read | The W8 diff of `sim/src/main` for `Abilities`, `Combat` (fire, beam, seek), `Waves`, `Tethers`, `TeamPlay`, `MotherShips` (move, fits, place), `LooseCollisions`, `Bodies` (air, the lazy escape-speed table `4e73f61`), the step order in `World`; ADRs `0080`, `0081` (the physics lines and the balance), `0084`, `0086` (atmospheres); requirement texts of chapters 3, 4, 6, 7, 9 and 12; the five team levels and Bastionerna; `docs/waves/W7/flyglabb.md` and `flyglabb-runda-2.md` for form |
| Not done | `quick`, `check`, `perf`, the soak, `ClassBalanceTest` and `TeamBalanceTest` (slow), the render tests. I did not open the game or the editor, and I flew nothing by hand |

"Run" means I ran it myself. "Read" means I read it in the code or a file. "Computed" means I worked it out by hand.

## 2. The lab against chapter 21 (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 80 of 80 requirements, 6 of 6 guide values | – | – |
| Rows of `matvarden.csv` against the gate's copy | 173 rows; all identical except the three step times | the same | none |
| The five plots | byte for byte the gate's | the same | none |
| State sum, scripted flight, 120 s | `0x3109249f7b185a09` | the gate's | none |
| Turn at half escape speed (250 e/s) | 80.05° | about 85° | −5.8 %, W7's value |
| Turn at full escape speed (500 e/s) | 38.00° | about 40° | −5.0 %, W7's value |
| Largest speed gain past the moving moon | 66.17 e/s | at least 30; at most twice the moon's 120 = 240 | within |
| Speed out minus speed in, past a still body | 2.9·10⁻⁷, 1.9·10⁻⁷ and 9.9·10⁻⁷ e/s | 0 | none |
| A cannon hit on a Fighter at rest | 2.22 e/s | just over 2 | as W7 |
| Circular orbit at two surface radii, 10 min | 599.5–600.5 e; the plot shows a steady swing, no drift | within 5 % | ±0.08 % |
| Pull | at most the surface gravity (80 and 250); 0 at the range; largest jump between quarter-e samples 0.13 and 0.25 | – | within |
| Escape speed from the surface | 193.1 and 463.9 e/s | about 220 and 500, within 15 % | −12 % and −7 % |
| Shots at 1,500 e/s at a 1 e wall and at the sling body | 110 and 76, all bounced; deepest −0.05 and −0.06 e | none through | none |
| Two runs of the scripted flight | 0 of 120 checkpoints differ | 0 | none |
| Step time, mean | 0.84 ms (my run); 1.41 ms in the gate's, under heavier load | FX_R19.02: at most 4 ms | within |

**W8's three scenes** (run, the same in both copies):

| Scene | Measured | Expected |
|---|---|---|
| `vapen-w8`, missile behind a planet | hidden 3.16 s; at most 0.06 of its turn rate in a step while hidden; closest 105.9 e to the surface; no hit | the pull, not the seeker, turns it (≤ 0.5) |
| `vapen-w8`, laser across 100 e/s² | rises or falls 0 e over 1,000 e; 40 damage in the step it fires; a cannon shot would fall 138.9 e | 0 e; 40 |
| `moderskepp` | top speed 25.00, speed-up 8.00 e/s², turn 8.00 °/s; shield gone at 3.41 s with the bow at 149.8 of 150; core hurt 0; a fighter in its way is pushed with no overlap and no slowing | the class's 25, 8, 8; shield first |
| `atmosfar` | 109.8 e/s after 1 s at drag 0.6 (200·e^−0.6 = 109.76); 0 lost outside; 14.17 e/s gained in a moving moon's air; a fall through 400 e of air 81.8 e/s against 184.2 without | FX_R04.30 |

The lab measures neither the jump, the pulse, the spreader, the rocket, the mode objects' mass nor the mother ship's pull (N8). My probes did.

## 3. W8's physics, point by point (run unless marked)

### Weapons

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Spreader volley, Scout at rest | 5 shots; Scout recoils 9.49 e/s | 0.04 × 450 × 4.85 (the five shots' cosines) / 9.2 = 9.49 | none |
| Spreader: momentum of ship plus shots after a volley | 0.77, of 90 sent | 0 | Each later shot of a volley inherits the recoil of the ones before it. Shots of energy weapons have mass the ship does not lose, as since W4. Under 1 % |
| Rocket, Bomber at rest | recoil 7.48 e/s; ledger 0 | 0.5 × 350 / 23.4 = 7.48 | none |
| Missile, Scout at rest | recoil 13.64 e/s; mass 9.2 → 8.8 (the round leaves); ledger 0 | – | none |
| Laser at thin walls (1 e and 0.1 e, aimed at corners, faces and random points) | 4,880 beams; 1,833 with a line meeting a wall; 39 ended beyond, each with less than 10⁻¹¹ e of its line inside the wall | none through | Only exact corner grazes pass. That is right |
| Laser at a slanting 1 e wall | 0 through of 1,331 | 0 | none |
| Missile with its target inside its turning circle (four places) | lived 5.000 s each; turned 1°, 14°, 49° and 88° in all; no hit | no endless circling | none. Once the target is behind its ±90° cone it stops seeking |

### Abilities

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Jump at walls 1 e and 0.1 e thick: Scout, Fighter and Defender, the ship's edge 0.5–140 e from the wall, nose −80° to +80° off the wall's normal | 8,432 tries; 8,296 jumps; 0 through, 0 overlapping; nearest 0.000 e (touching). 34 starts refused by the level's check | stops short | none |
| Jump at a slanting wall 1 e thick | 0 through of 1,296 | – | none |
| Jump straight up from the ground of a planet with g 110, r 260 | r 266 → 386; the ship gains 8,690 (e/s)² of height energy per unit of mass, as much as 132 e/s would give | – | N3. It falls back and hits at 132.0 e/s |
| Jump with the ball (mass 40) hooked 60 e below, nose up, 45° or sideways | the rope breaks; the ship and the ball are left at 0 e/s | no kick at a break | none |
| The same, nose 44–47° down to the side, so the rope stretches just under 10 e | the rope holds and yanks: the ship to 42.5 e/s, the ball to 14.3 e/s; their momenta are equal and opposite | – | N3 |
| Shield pulse on a Fighter at 20, 40, 80, 120 and 159 e (Fighter's pulse, 750) | 50.48, 43.27, 28.85, 14.42 and 0.36 e/s; hurt 4.5 at 20 e, 0 beyond 40 e. Own ship 0 e/s, 0 hurt | impulse × (1 − d/160) / 13.0, the other Fighter's mass: the same numbers | none |
| The same with the Defender's (1,275) and the Scout's (900) | 85.82 and 60.58 e/s at 20 e; hurt 7.65 and 5.4 | the same formula | none |
| Pulse with one's own ball on the tether, 60 e away | the first pulse gives the ball 468.75 of momentum (750 × 0.625) and the ship nothing. Eight pulses in 60 s: ship plus ball keep 559, the ship 5.9 e/s; the rope never broke (tension at most 0.36 of its limit) | – | Momentum from nothing, as from any wave the ship is spared. It is too little to fly by |
| Most a pulse sends, pressing at full shield | 87.5 (Fighter) to 148.75 (Defender) units of impulse a second: 3.5–4 % of the engine's force | – | – |
| A pulse as a rocket comes, 20–150 e away | the rocket's speed changes by 6–14 e/s and it still hits | – | Shots are pushed as if they weighed 50 (`wave.leastMass`). The pulse is no shield against them |
| A pulse among four anchored mines 60–130 e away | all four set off, in a chain; the pulser loses 8.0–8.5 hull | – | The pulse clears mines at a small cost. Worth knowing, no finding |
| Pulse inside a zone that forbids firing | 1 `ShieldPulsed`; the other ship 30 e away pushed to 46.9 e/s and hurt by 2.25. The cannon and the laser in the same place: 0 `Fired`, 0 `Beamed` | no weapon fires there | **B1** |

### Classes

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Acceleration as a match starts (full tank and magazines, no equipment) | Scout 206.5, Fighter 169.2, Bomber 124.8, Defender 125.4 e/s² (`ShipStatus`) | FX_R03.04: acceleration or turn rate at least 25 % apart | Scout against Fighter: 18 % and 17 % (turn 360 against 300). **N5** |
| With the heaviest equipment | 200, 163, 120.2, 120.1 e/s² | ADR `0080`'s table | none |

### Team objects

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lift-off from a planet like Vågskålen's (g 110, r 260; 102.4–105.9 e/s² where a landed ship's centre is), 0–3 crystals, every class and kit (80 cases) | Scout and Fighter lift with 3 crystals and any kit. The Defender lifts or crawls (15–50 e in 5 s with 3). The Bomber with no kit, the brake or the pulse and 3 crystals: +0.0 e in 5 s of full gas, straight up | – | **N4.** With the afterburner or the jump it gets away. So does any Bomber that tilts while at full gas (r 1,840 in 10 s), or rocket-jumps off the ground |
| The stuck Bomber lays a mine to get lighter | 0 laid in 4 tries. It would go into the ground behind it | – | – |
| The ball (40) on the tether, full gas from rest: largest slack taken up without a break | Scout 40 e, Fighter 35, Bomber 25, Defender 10. With the afterburner: 15, 10, 5, and none for the Defender, which breaks it even taut | – | **N2** |
| The ball lifted taut for 10 s in a pull of 20 down (Brunnarna's) | rises 506–1,075 e; the rope never breaks; tension at most 0.31–0.60 | – | none |
| The ball at rest at its home on Dubbelstjärnan and Fyrklövern, ten minutes | the pull there is (0, 0) exactly; 0.00 e from home at every minute | stays | none |
| A Scout or a Fighter carrying the flag or crystals destroyed against walls 0.2, 1 and 20 e thick, deadly and not (1,936 runs, 3,949 drops) | 0 steps with a dropped object's centre in or beyond the wall. Edges overlap the near face by up to 2.49 e as they are dropped | none through | none |
| A crystal 5.5 e beyond a wall, a Fighter's centre 6.5 e before it | taken through walls 1 e and 3 e thick, not through 5 e | – | N6 |

### The mother ship

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Five minutes on a loop; a Fighter and a Bomber ram it and fire everything | 243 impacts on parts at up to 206 e/s; no part lost (the shield took it all); largest distance of a part from its pose 1.3·10⁻¹² e; largest overlap of a ship and a part 0 | parts fixed in its frame | none |
| Its pull straight out from its centre | 6.0000 at 180 e, 3.1104 at 250, 1.5000 at 360, 0.7776 at 500 (6·(180/r)²); 0.4329 at 600, 0.0060 at 690, 0 at 700 and beyond; largest jump between quarter-e samples 0.017 | FX_R07.12: weak, falling with the square, fading to nothing at its range | none |
| Driven at a Fighter of its team against a wall 1 e thick, on its axis | the Fighter never passed or entered the wall (far side at 4,000.0 exactly). It ended wholly inside the bow's circle: 15.5 e of overlap, its centre 18.5 e from the bow's. It was never hurt and flew out when it turned | no tunnelling | **N1** |
| The same 10 e off the axis | slid aside; overlap 0 | – | none |
| Driven at a Fighter landed on a planet | the bow stopped touching the ground (4,200.0). It covered the landed Fighter (12 e of overlap); no hurt; it lifted off and left | stops short of a body | N1 |

### Atmospheres

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Leaving a 200 e shell from the ground of a g-110 planet at full gas: drag 0.6 / 3 / 10 | Fighter 2.7 / 6.0 / 17.8 s; Defender 4.2 / 10.4 / 31.3 s. A probe pilot of mine pressed the Fighter's afterburner every second at drag 10 and ran dry before it got out | – | N7 |
| A Fighter falling from 1,000 e above the ground, engine off | drag 0.6: hits at 123.8 e/s; 3: lands at 33.0; 10: lands at 10.9 | – | N7 |
| Probes at rest swept by a moon going 157.08 e/s, air 100 e at drag 3 | without pull: highest 156.98 e/s (18 of 18 probes reach it); with a pull of 30: highest 166.8 e/s | at most the moon's speed, plus what its pull gives | none |

## 4. Edges and long runs (run)

| Point | Measured | Expected |
|---|---|---|
| A match of Erövra flaggan on Vågskålen, three minutes, with air on its planet and a hunting mother ship. Scout with the jump, Bomber with the pulse, Defender with the afterburner, Fighter with the brake, all on seeded random controls; two processes | 28 jumps, 39 pulses, 76 beams, 24 ships destroyed; all 18 state sums (one every 10 s) identical | the same |
| The lazy escape-speed table (`4e73f61`) | Read: each table is made from the body's definition alone, so it is the same whenever it is first asked for. The game's own code starts no thread that reads the view (searched `client-core`, `client-gdx`, `desktop`, `session`, `ai`). Run: the reference sum and my lab's state sum match the gate's | no moved sums |
| Ten-minute team matches, four medium bots in Fighters, 13 level-and-mode pairs, three seeds, with and without the afterburner | see H1 | ships fly the whole match |

## 5. Findings

### H1. Ships in the team modes run dry, and nothing refuels them or brings them back (Obstacle)

**What (run).** I played 2-against-2 matches of medium bots flying the Fighter (`Bots.duel`, as the game's free places are flown), with the setup's "most points". Tank: 100 units; full gas burns 1 a second, and each afterburner burst burns 10.

| Level, mode | Length, seeds, kit | First ship dry | Each ship's time dry (of it, landed) | Last point |
|---|---|---|---|---|
| Månkarusellen, Samlarkamp | 10 min; seeds 7, 11, 23; afterburner, and seed 11 without | 203–220 s | 380–397 s (109–343 s) | 212 s in all three where measured |
| Brunnarna, Samlarkamp | 10 min; the same | 156–375 s | 225–444 s (193–426 s) | 232–291 s |
| Vågskålen, Samlarkamp | 10 min; the same | 164–595 s | 5–436 s (0–416 s) | 243 s and 262 s; 592 s in one match where ships were destroyed |
| The same three, Samlarkamp | 5 min; seed 23 | 160–283 s | 17–140 s | – |
| Brunnarna and Vågskålen, Erövra flaggan; Brunnarna, Boll | 10 min; seed 7 | 116–339 s | two ships in each flag match 261–484 s (180–455 s); in Boll one ship 346 s | – |
| The other flag and ball matches | 10 min, seeds 7 and 11; 5 min, seed 23 | – | at most 64 s in ten minutes; one ship 103 s in a five-minute flag match on Vågskålen | – |
| Strid and Håll zonen | 10 min, seeds 7 and 11; 5 min, seed 23 | – | at most 1 s | – |

- **Where.** All five team levels say `"fuel": "plenty"`: `vagskalen.json:82`, `mankarusellen.json:122`, `brunnarna.json:121`, `dubbelstjarnan.json:95`, `fyrklovern.json:169`. None has a pad or a pickup (read), so the tank fills only when a ship comes back. A ship that is dry and landed comes back only in a race or the Waves (`World.java:494–503`; the Waves' rule was W6's level review H1). Lives are endless, and both rule sets burn fuel (`modern.json`, `klassisk.json`: `"fuel": true`).
- **Why it matters.**
  - In Samlarkamp almost no one is destroyed, so no tank is ever refilled. Within some 3 to 6 minutes every bot is landed on an empty tank or drifting, and the score stands still from then on: in 8 of 9 ten-minute matches the last point came at 212–291 s.
  - The setup offers 2, 3, 5 and 10 minutes, and "most points" or first to 3, 5 or 10. Its defaults (3 minutes, first to 3) mostly end before the tanks do. `TeamBalanceTest` plays two minutes, before the first bot runs dry at 156 s.
  - FX_R03.15 says fuel "tankas på platta eller plockas upp". On these levels it can be neither.
  - A person: computed, not flown. The Fighter's tank is 100 s of full gas, the Scout's 80. A person who flies actively will very likely run dry inside a 5-minute match unless destroyed, and is then stuck with nothing to do.
- **Why an Obstacle.** The team modes are this wave's product. At two of the four lengths offered, one of the five modes stalls on all three of its levels: for the last one to two minutes of a 5-minute match, and for more than half of a 10-minute one. No input frees a dry ship. The Waves had the same fault in W6 and it was graded an Obstacle there.
- **What would change it.** Any one of these: `"fuel": "unlimited"` on the five team levels (FX_R03.09 allows it); a pad at each base; or the race's and the Waves' rule for a ship stranded dry (and N4's case), extended to the team modes.

### B1. The shield pulse works inside a zone that forbids firing (Defect)

- **What (run).** On my own level with a no-fire zone, I put two ships in the zone 30 e apart. The pulse was sent (`ShieldPulsed`): the other ship moved off at 46.9 e/s and lost 2.25. In the same place the cannon fired nothing (0 `Fired`) and the laser fired nothing (0 `Beamed`).
- **Where.** `Abilities.java:218` asks only `rules.weapons`. `Combat.java:104` also asks `zones.noFire`, and that is what holds back every gun, bomb and mine.
- **Why it matters.** Bastionerna, a shipped duel level where any class and kit may be chosen, has four shelters with a fire ban (`bastionerna.json`, `freden-*`). Its description says you refuel there "i skydd för det mesta som skjuts mot en … inne i skyddet går det inte att skjuta". A Defender's pulse pushes a ship 20 e away to 86 e/s and hurts it by 7.65 (section 3), and that holds inside a shelter too, so it can push a ship off its pad. FX_R07.03.09 names the zone's "eldförbud". Chapter 6 lists the pulse among the weapons. ADR `0080` withholds the pulse where the rules let no weapon fire, and makes it end a ship's protection "as firing does", but it does not mention zones.
- **What would change it.** Ask `zones.noFire` in `Abilities.pulse` as `Combat.fire` does. Or the customer decides that the pulse may be used in a shelter, and ADR `0080` says so.

### N1. A mother ship can push a ship wholly inside one of its parts

- **What (run).** In section 3, a Fighter caught between the bow and a 1 e wall ended with its whole circle inside the bow's circle (15.5 e of overlap). A Fighter landed on a planet ended covered by the bow (12 e). Neither was ever hurt or pushed into the wall or the planet, and both flew out.
- **Where.** `MotherShips.fits` (`MotherShips.java:490`) looks at walls, bodies and anchored objects, not at ships. `LooseCollisions.push` (`:333–341`) refuses to move a ship into a wall, so it stays where it is. ADR `0084` says such a ship "stays overlapping". This measures how far.
- **Why it matters.** It is no tunnelling and no damage. But from inside the bow, a ship's shots start inside the part and hit it at once (read: `Geometry.pathReachesCircle` gives 0 when it starts inside), and the bow stands between it and every enemy shot. That is for a person to judge. The ship is out as soon as it turns away.

### N2. The ball's tether breaks easily

- **What (run).** Section 3 gives the slack each class can take up at full gas with the ball (mass 40) without breaking the tether: 10–40 e, and 0–15 e with the afterburner. The Defender's afterburner breaks it even taut (2 × 4,240 = 8,480 of force against a limit of 8,000).
- **Why it matters.** A tether hooks within 80 e, so a pilot who hooks the ball from close and opens the throttle loses it. FX_R09.01.08 asks for a heavy ball, and lifting it taut is sound (no break in 10 s in Brunnarna's pull). Whether this is the challenge the customer wants or a frustration is for the play test. `tether.breakForce` and the ball's mass are the levers.

### N3. The jump adds height energy and can tension the tether

- **What (run).** A jump straight up from the ground of a g-110 planet gives the ship as much energy as 132 e/s, and the fall back hits at 132 e/s. With the ball on the tether, a jump that stretches the tether more than 10 e breaks it with no kick. One that stretches it just less yanks the ship to 42.5 e/s and the ball to 14.3 e/s.
- **Why it matters.** It is what a teleport does, and none of it is large. With the jump's 6 s charge it cannot be pumped into flight. No test covers it. Whether a jump that ends with a hard landing is fair is for the play test.

### N4. A Bomber with three crystals cannot lift straight up off Vågskålen's planet

- **What (run).** With no equipment, the brake or the pulse, its acceleration is 97.0–99.3 e/s² against 103.5 where it stands: 0.0 e in 5 s of full gas. It cannot lay its mines there (0 of 4 tries). It gets off by tilting while at full gas (r 1,840 in 10 s), by rocket-jumping off the ground, or with the afterburner or the jump. With two crystals or the flag (4) it lifts, crawls off, or is freed by its kit. The Defender lifts or crawls off with three (15–50 e in 5 s).
- **Why it matters.** It is sound physics, and it is a way out. But a player who presses only "up" stays there, and nothing in the game says why. ADR `0080` checks that every class lifts off every start point with its heaviest load. A carrier at the mode's carry limit, on a body's ground, is checked nowhere. No other team level pulls this hard (90 at most).

### N5. FX_R03.04's 25 % holds for bare ships, not as they start a match

- **What (run).** With full magazines, as `Pilot` starts them, the Scout's acceleration is 206.5 e/s² and the Fighter's 169.2: 18 % apart. Their turn rates are 360 and 300 °/s: 17 % apart. The Scout's six missiles weigh 2.4, 35 % of its bare mass. The Bomber and the Defender start 0.5 % apart in acceleration, but 27 % apart in turn rate.
- **Why it matters.** The requirement does not say with which load. ADR `0080` measures "bare with a full tank", where the Scout is 279 and the Fighter 200 (28 %). Against the ships as flown, one pair of classes misses on both counts until the Scout has fired its missiles. This is for the requirement reviewer and the customer.

### N6. Taking a flag or a crystal costs no speed, and works through a thin wall

- **What.** Read (`TeamPlay.java:438–439`, `:461–466`, `:295–301`): a ship takes an object by distance alone. Its velocity is unchanged and it is heavier from then on. When it is destroyed, the object leaves with the ship's last velocity. Run: a crystal was taken through walls 1 e and 3 e thick, and not through 5 e.
- **Why it matters.** FX_R09.08's "gör bäraren tyngre" holds. A ship at 450 e/s that takes the flag keeps 450, where a real catch would leave it 340. No shipped team level is likely to have a wall that thin next to a crystal or a flag (I did not measure their walls). Neither is a fault. Both are simplifications the customer may want to know of.

### N7. Dense air is a trap that a builder can make

- **What (run).** In section 3, at the editor's upper bound for drag (10 per second), leaving a 200 e shell over a g-110 planet takes 17.8 s at full gas for the Fighter and 31.3 s for the Defender. A pilot who burns the afterburner can run dry before getting out. Everything that falls in lands at 11 e/s. A cannon shot loses its speed within some 60 e (computed).
- **Why it matters.** No shipped level has air, and the editor's default is drag 0.6, where all of this is mild. The editor's check judges start points and gates, not a shell. FX_R04.30 holds.

### N8. The lab does not measure what W8 added to the ships

- **What.** The lab's W8 scenes cover the missile, the laser, the mother ship's motion and the air. They do not cover the jump, the pulse, the spreader, the rocket, the mode objects' mass, the ball's tether or the mother ship's pull. Unit tests hold those (`JumpAndPulseTest`, `NewWeaponsTest`, `FlagRuleTest`, `TeamModesTest`, `MotherShipTest`, run), but there is no row a later wave would see move.
- **What would change it.** Rows like those of section 3 in a lab scene.

## 6. Not checked

- How any of it looks, sounds or feels: the beam, the darts, the jump's flash, the pulse's rings, the air's shell, the mother ship pinning a ship.
- Anything flown by hand, and a person's fuel use in a long team match (H1 is measured with bots and computed for a person).
- `ClassBalanceTest` and `TeamBalanceTest` (slow), the soak, `quick`, `check`, `perf` and the render tests.
- Belägringen and the missions for several players, beyond what the lab and `MotherShipTest` show.
- A jump across a wrapping edge into a wall or body near the far side. Brunnen, the only shipped wrapping level, has no bodies, and its walls are the same on both sides of its seams (read).
- A door closing onto a mother ship (ADR `0084` says it is not handled; no shipped level has one).
- The thickness of the shipped team levels' walls next to their crystals and flags (N6).
- W7's open notes. The code they rest on was not part of this review.

## 7. The gate

**One Obstacle.** H1 stalls Samlarkamp on every one of its levels: for the last one to two minutes of a 5-minute match, and for more than half of a 10-minute one. It strands ships in other modes too. It is a data and rules matter, cheap to change, and it should be changed before the human check is signed. The person check should then play a 10-minute Samlarkamp and a 10-minute Erövra flaggan on Brunnarna to see it gone.

**One Defect.** B1 is one condition in one method, or one sentence of the customer's.

Nothing I ran contradicts a requirement of the physics, lets anything through a wall, or makes the same run give a different state. The notes are for the coordinator to carry to the customer: N1, N2 and N4 to the play test, N5 to the requirement reviewer, and N8 to the lab's next scene.
