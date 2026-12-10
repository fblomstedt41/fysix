# Flight-lab judge's report, W8 gate, round 2

Date: 2026-12-10. Commit reviewed: `2ef238b` (branch `w8` with the gate's fix rounds for tests, images, physics and missions merged), in a detached worktree of its own. Machine: Apple M1, macOS, shared with other work (load average 17–38 during the review).
Written by the review agent `flyglabb-domare`, in English at the customer's request. I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository, and it is not committed. My probes, their levels and their output are outside the repository, in the session's scratchpad (`r2lab/`). Round 1's report is beside this one (`flyglabb.md`).

Severity: **Obstacle** (*Hinder*: the gate must not be passed), **Defect** (*Brist*: to be fixed in the wave), **Note** (*Notering*).

**Outcome: round 1's Obstacle and Defect are closed. One new Defect (B2) and three new Notes (N9–N11).**

## Summary

Round 1's findings:

| Finding | Status | Measured in this round |
|---|---|---|
| H1, ships run dry in the team modes (Obstacle) | **closed** | Ten-minute Samlarkamp: the last point now comes at 597–600 s in all nine matches, against 212–291 s in round 1. No ship stayed dry longer than 10 s at a time. 150 ships were brought back for an empty tank in 75 ten-minute matches. None of them had fuel left. The shortest gap between two returns of one ship was 143 s. But see B2 |
| B1, the shield pulse in a no-fire zone (Defect) | **closed** | My round 1 probe: pulse in the shelter, 0 `ShieldPulsed`, the other ship 0 hurt and at rest |
| N1, a mother ship pins a ship inside its bow | open, unchanged | 12.0 e of overlap on the planet, as in round 1 |
| N2, the tether breaks easily | **changed, a little worse for the Scout** | The Scout now holds 30 e of slack (was 40) and 10 e with the afterburner (was 15). The other classes are as before |
| N3, the jump adds height energy and can yank the tether | open, unchanged | Jump code unchanged; the tether yank is as in round 1 |
| N4, the Bomber with three crystals cannot lift straight up | **changed** | Straight up it is still stuck for the first 5 s. Pressing on, it lifts after 126.6 s of full gas: the burnt fuel's mass is gone, and it still has 14.4 units left. ADR `0090`'s reasoning, "burns its tank … then comes back within 10 s", is not what happens |
| N5, FX_R03.04's 25 % as flown | **closed** | The Scout as a match starts: 233.7 e/s², and 226.3 at its heaviest, against the Fighter's 169.2. The narrowest gap is 25.2 %. `ClassesAsFlownTest` passes |
| N6, taking through a thin wall | **closed** (the wall half) | 0 taken through 1, 3 or 5 e. At wall corners, 4,169 placements: taken exactly when the line between the centres is clear. No shipped flag or crystal is within 150 e of a wall, so the rule changes nothing on a shipped level |
| N7, dense air is a trap | open, unchanged | The same numbers. In a team mode the dry rule now brings such a ship back (reasoned, not run) |
| N8, the lab did not measure W8's abilities | **closed** | 24 new rows, of which 18 are requirement rows. Their values are my round 1 values to the digit. One row has the wrong label (N10) |

New:
- **B2 (Defect). A ship brought back for an empty tank is moved in the middle of the step, and the collision code sees it fly from where it was to its start point.**
  - In Boll, a ship towing the ball away from home ends up next to the ball instead of at home: 299–454 e from its start point at 39–44 e/s, ball still on the tether, tank full.
  - In bot matches on scarce fuel, ships were put down by the ball 811, 2,377 and 3,149 e from their start points (Brunnarna, Fyrklövern).
  - A Samlarkamp carrier of two or three crystals flying dry is hit by its own dropped crystal in every run I made. It reaches its start point already moving at 1.6–40 e/s.
  - The cause is a two-line omission. The jump has the same teleport and does it right.
- **N9 (Note).** The shield pulse pushes through walls of any thickness, as every pressure wave has since W4.
- **N10 (Note).** A lab row says "1 e bort" (1 e away) where it means 1 e thick.
- **N11 (Note).** H1's return is sound, but nothing on the screen says why a ship came back. A ship carrying the flag that is landed dry at its own base drops the flag after 2 s and can take it straight back. This is for the play test.

What holds:
- **The lab passes 98 of 98 requirements and 6 of 6 guide values.**
  - All 169 rows round 1 had are the same here except the three step times.
  - The five plots are identical byte for byte.
  - The state sum of the scripted flight is the gate's (`0x3109249f7b185a09`).
- **No reference sum moved.** `DeterminismTest` (`0xf4e9a937045e0a77`) and `MatchDeterminismTest` (`0x67babce9189b0f90`) pass, run with `--rerun`. No hex sum in any Java file changed between `a67ae68` and `2ef238b`.
- **The same run gives the same state.** I ran four 10-minute team matches twice, in two processes, with all four classes and all four kits. The matches were Samlarkamp, Boll, Erövra flaggan and Håll zonen, with 9 dry returns, 31 jumps and 24 pulses. All 80 state sums were identical.
- **What a dry ship drops never ends up in or beyond a wall or a body.**
  - Landed dry on a pad 0.2 or 1 e thick, or on a g-110 planet, all four classes with 1–3 crystals: every crystal ends on the surface, its centre exactly 5.00 e (its radius) above it.
  - Drifting dry into walls 0.2 and 1 e thick at 60–157 e/s: 7,680 drops, 0 beyond, 0 put back as lost.
  - In 75 bot matches: 0 drops with a centre in a wall.
- **A ship that is landed but not dry is never taken.** In 24 runs, a ship sat 30 s landed with 0.2 units of fuel and stayed. Of the 700-odd returns I logged, none came with fuel in the tank.
- **The bots' format 3 flies the same (read).** The four new values in `bots.json` are 3, 0.7, 0.3 and 0.97, exactly the constants taken out of `TeamTasks`. No difficulty level or personality effect touches them. `TeamBotsTest` and `MatchDeterminismTest` pass.
- **The Scout's new engine opens no body to it alone.** Only two shipped bodies pull between the Fighter's 169 and the Scout's 234 e/s² at their surface: the lab's `slungan` and the mission body Härden. Both pull 200, which the Scout already beat at 206.5 before.

I cannot see, hear or feel the game. These are for the play test:
- whether 10 s on an empty tank before a ship comes back feels fair, and whether a player understands why it came back;
- whether the Scout with 2,150 of engine is now too strong (ADR `0090`: it wins 61 % against the Fighter in 40 duels);
- whether the shelters of Bastionerna now feel safe;
- B2's oddities, if they are not fixed first: a ship that comes back already moving, and in Boll a tank refilled next to the ball.

## 1. How the review was done

| What | How |
|---|---|
| The lab | `./gradlew labb` in the worktree, once. `matvarden.csv` and the five SVGs compared with the gate's copy (`gate8/labb/`) |
| Tests | `./gradlew :sim:test :ai:test --rerun` for `DeterminismTest`, `StrandedInTeamModesTest`, `TakingObjectsTest`, `MissionPlayersTest`, `JumpAndPulseTest`, `TeamModesTest`, `FlagRuleTest`, `NewWeaponsTest`, `MotherShipTest`, `AtmosphereTest`, `ResetTest`, `MatchDeterminismTest`, `ClassesAsFlownTest` and `TeamBotsTest`: 81 tests, 0 failed |
| Round 1's probes | Nine of them, run again against this commit's jars: `NoFire`, `Touch`, `Pulse`, `Ball`, `Lift`, `MotherPin`, `JumpTether`, `Air` and `TeamFuel` (three seeds and lengths) |
| New probes | `Sweep`, `DryBack`, `DryDrop`, `BallBack`, `TakeReach`, `Corner`, `StuckBomber`, `PulseWall` and `Twice`. They are compiled outside the repository against the jars Gradle built from this commit (`sim`, `format`, `ai`), read its shipped data and use only the public API. A probe that needs a ship to run dry soon raises nothing but `fuel.scarceShare` (through `TuningSet.with`) on a level of its own, or on a copy of a shipped level with `"fuel": "scarce"`; this is said where it is done |
| Read | `git diff a67ae68..2ef238b` of `sim/src/main`, of `ai` and of `bots.json`; the step order in `World.advance`; `Respawns.comeBack`, `Stranded`, `TeamPlay.stillDry` and `drop`, `Combat.moveShots` and `fireForbidden`, `LooseCollisions.collide`, `place` and `fits`, `Abilities.jump`, `Waves`; ADRs `0088`–`0091` |
| Not done | `quick`, `check`, `perf`, the soak, the render tests, `ClassBalanceTest` and `TeamBalanceTest` (slow). I did not open the game or the editor, and I flew nothing by hand |

"Run" means I ran it myself. "Read" means I read it in the code or a file. "Reasoned" means I worked it out from what I read and did not run it.

## 2. The lab against chapter 21 (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 98 of 98 requirements, 6 of 6 guide values | – | – |
| Rows of `matvarden.csv` against the gate's copy | 193 rows; the gate's 169 identical except the three step times; 24 new (`formagor-w8`) | the same | none |
| The five plots | byte for byte the gate's | the same | none |
| State sum, scripted flight, 120 s | `0x3109249f7b185a09`; two runs differ at 0 of 120 checkpoints | the gate's; 0 | none |
| Turn at half / full escape speed | 80.05° / 38.00° | about 85° / 40° | −5.8 % / −5.0 %, as W7 and round 1 |
| Gain past the moving moon | 66.17 e/s | at most 240 | within |
| Out minus in past a still body | 2.9·10⁻⁷ e/s | 0 | none |
| Cannon hit on a Fighter at rest | 2.22 e/s | just over 2 | as before |
| Orbit at two radii, 10 min | within ±0.08 % | 5 % | within |
| Pull | at most surface gravity; 0 at the range | – | within |
| Step time, mean | 0.75 ms | at most 4 ms | within |

**The new scene `formagor-w8`** (run; compared with my round 1 probes):

| Row | Lab | Round 1 probe |
|---|---|---|
| Jump length, angle off the nose, time to next jump | 120 e, 0°, 6.000 s | 120 e |
| Jump at a 1 e wall 50 e ahead | stops 2 e short; not beyond | 0 through of 8,432 |
| Pulse impulse; push at 20, 80, 159 e; at 170 e | 750; 50.48, 28.85, 0.36 e/s; 0 | the same to the digit |
| Pulser in flight: own change of speed, own hull lost | 0; 0 | 0 |
| Mother ship's pull at 180, 360, 600, ≥700 e; largest step | 6, 1.5, 0.433, 0; 0.017 | the same |

## 3. Round 1's findings, one by one (run unless marked)

### H1. Ships running dry in the team modes: closed

`TeamFuel`, round 1's probe, has four medium bots in Fighters with the afterburner and plays to the most points.

| Matches | Round 1 (`a67ae68`) | This round (`2ef238b`) |
|---|---|---|
| Samlarkamp, 10 min, seeds 7 and 11, three levels | each ship dry 225–444 s; last point 212–291 s | each ship dry 10–30 s, longest spell 10 s; last point 597–600 s |
| Erövra flaggan, Brunnarna and Vågskålen, 10 min, seed 7 | two ships dry 261–484 s in each | 0–20 s; longest spell 10 s |
| Boll, Brunnarna, 10 min, seed 7 | one ship 346 s | 0–20 s; longest spell 10 s |
| All 13 pairs, 5 min, seed 23 | Samlarkamp 17–140 s | at most 13 s; longest spell 10 s |

`DryBack` logs every ship brought back without being destroyed:

| Runs | Dry returns | Landed / flying | Fastest at the moment of return | Had fuel | Least gap, one ship | Pushed or moved after being put back |
|---|---|---|---|---|---|---|
| 15 level-and-mode pairs × 10 min; seeds 7 and 11 with the afterburner, 11 without; seed 7 in Bombers and in Scouts (75 matches) | 150 | 13 / 137 | 377 e/s | 0 | 143 s | 5 (B2) |
| The same levels on scarce fuel (my change): Boll seeds 7, 11 and 23; Samlarkamp and Erövra flaggan seeds 7 and 11 (21 matches) | 553 | 107 / 446 | 446 e/s | 0 | 20.7 s | 38 (B2) |

- **A ship that is brought back comes back at rest at its start point, refuelled and protected.** It loses nothing and nobody scores. The only exceptions are B2's.
- **No dry ship came back again and again.** A ship returns only after it has burnt a whole tank again.
- **A dry ship in Håll zonen leaves the zone after 2 s.** ADR `0090` asks the customer about this. I have nothing to add.

### B1. The pulse in a no-fire zone: closed

- **Run.** My round 1 probe, `NoFire`: in the shelter the cannon, the laser and the pulse each gave 0 `Fired`, 0 `Beamed` and 0 `ShieldPulsed`. The other ship, 30 e away, was neither hurt nor moved.
- **Read.** `Abilities.java:218` asks `combat.fireForbidden(i)`, the same test `Combat.java:104` uses for every weapon.
- **What is still allowed.** A pulse sent from outside a zone still reaches ships inside it. That is by design, as for a shot.
  - Bastionerna's shelters are octagons about 1,660 e across, with the pad at the centre (read). A pulse reaches 160 e, so one sent from outside cannot touch a ship on the pad.

### N2. The tether: changed

- **Run.** `Ball`, round 1's probe: the most slack a class takes up at full gas from rest without breaking the rope.

| Class | Without kit | With the afterburner |
|---|---|---|
| Scout | **30 e** (was 40) | **10 e** (was 15) |
| Fighter | 35 e | 10 e |
| Bomber | 25 e | 5 e |
| Defender | 10 e | breaks even taut |

- **Lifting the ball taut is unchanged.** For 10 s in a pull of 20 the rope never breaks; the most tension is 0.33–0.60 of the limit.
- The stronger Scout snaps the rope a little sooner than before. The question for the play test is the same as in round 1.

### N4. The Bomber with three crystals: changed

- **Run.** `Lift` gives the same as round 1: with no kit, the brake or the pulse, and three crystals, the Bomber does not lift in 5 s of full gas (acceleration 97.0–99.3 against 103.5 e/s²).
- **Run.** `StuckBomber`: the same Bomber, landed, holds full gas with no kit.
  - It stays on the ground until 126.6 s. By then the burnt fuel's mass has left the ship, and its acceleration reaches 103.8 with 14.4 units of fuel left.
  - It then climbs straight up. On my test level it struck the top edge at 139.6 s and was destroyed. Its three crystals were dropped there and fell.
- **Why it matters.**
  - The Bomber is not stuck for good; it is stuck for two minutes.
  - ADR `0090` reasons that it "burns its tank … and then comes back within 10 s, leaving its crystals where it sat". That does not happen: the ship is never landed and dry at the same time.
  - The question for the play test stands: should the game tell a carrier that it is too heavy?

### N5. The 25 %: closed

- **Run.** `Lift` reads the Scout's status as a match starts: 233.7 e/s² with no kit, 228.7 with the brake and 226.3 with the pulse. The Fighter starts at 169.2.
  - The narrowest gap is 226.3 against 169.2: 25.2 %. That agrees with ADR `0090`'s table.
- **Run.** `ClassesAsFlownTest` passes.
- **Not run.** I did not run `ClassBalanceTest`. ADR `0090` reports the Scout winning 61.3 % against the Fighter and 56.3 % against the Defender, inside the plan's band of 35–65 %. With 40 duels a pair, 61.3 % is one standard error from the band's edge. Whether the Scout is now too strong is for the play test.

### N6. Taking through a wall: closed

- **Run.** `Touch`, round 1's probe: the crystal 5.5 e beyond the wall is taken through 1, 3 and 5 e walls 0 times (it was taken through 1 and 3 e before).
- **Run.** `Corner`: a crystal at the corner of a block 100 e thick, and of pads 1 e and 0.2 e thick. It sits 5.5 and 8 e from the corner at 30 angles. A Fighter at rest is placed at 48 points within reach around it.
  - 4,169 placements: 4,128 taken, and 4,128 with a clear line.
  - In every placement, the crystal was taken exactly when the straight line between the centres crossed no wall edge (0 mismatches).
  - Five of the lines passed within 10⁻⁶ e of the corner point itself; they agreed too.
- **Run.** `TakeReach`: every flag and crystal of the five team levels lies 150 e or more from any wall. Most of those levels have no walls at all. Every place a ship's circle fits within reach has a clear line, for all four classes. The rule changes nothing on a shipped level.
- **Unchanged, by design.** The other half of N6 is that taking costs no speed (ADR `0090`).

### N8. The lab: closed

- The new rows are in section 2, and they match my round 1 probes.
- The scene sends its pulse in flight, so the lab now holds the rule that a pulse spares its own ship. ADR `0090` notes that `JumpAndPulseTest`'s check at rest does not.
- One row has a wrong label (N10).

### N1, N3 and N7: open, unchanged

- **N1.** `MotherPin`: the bow covers a landed Fighter by 12.0 e. Off the axis it slides away. Neither ship is hurt and both fly off. This is the same as round 1.
- **N3.** `JumpTether`: the rope holds and yanks at the same headings as before. The jump's code is unchanged (read).
- **N7.** `Air` gives the same numbers as round 1. `Air` plays a duel, so the dry rule does not apply in it. In a team mode, a ship trapped dry in a dense shell would be brought back after 10 s (reasoned).

## 4. New findings

### B2. A ship brought back for an empty tank is swept from where it was to its start point (Defect)

**What (read).**
- `World.advance` records each ship's position at the start of the step: `combat.rememberStart()`, `World.java:449`.
- It then brings back a dry ship in the middle of the step: `teamPlay.stillDry` → `respawns.comeBack`, `World.java:504–505`.
- After that it resolves loose objects and shots against each ship's path from its recorded start to where it is now:
  - `looseCollisions.resolve`, `World.java:520`, uses `combat.startX/Y` (`LooseCollisions.java:152–157`);
  - `combat.moveShots`, `World.java:522`, does the same (`Combat.java:486–490`).
- So the ship comes back as if it had flown, in one step, the straight line from where it ran dry to its start point.
- The jump moves a ship the same way and resets the recorded start (`Abilities.java:171–172`). The return of a destroyed ship happens before the start is recorded (`World.java:448`). The dry return does neither.

**What happens (run).**

| Probe | Case | Result |
|---|---|---|
| `Sweep` (open level, Strid) | A Fighter drifts dry; an enemy Fighter fires a cannon stream across the line between it and its start point, 900 e from that point | 17 of 120 returns: a shot vanishes, and the ship sits at its start point moving 2.47 e/s |
| `Sweep` | An asteroid (mass 40) crosses the line at 60 e/s | 64 of 160 returns: the ship is not at its start point but next to the asteroid, **701–716 e away**, moving 0.8–68.9 e/s; the asteroid is pushed |
| `BallBack` (Boll, open level, scarce tank) | A ship tows the ball away from its start point and runs dry; 10 s later it is to come back | Scout, Fighter and Bomber: **put down next to the ball, 299, 359 and 454 e from their start points**, moving 39–44 e/s, the ball still on the tether, the tank full. The Defender had lost the ball already and came home. With the ball pulled off the line by a side pull, all four came home at rest, and the rope broke a step later without a kick, as ADR `0090` says |
| `DryDrop` (Samlarkamp, walls 0.2 and 1 e) | A Scout or Fighter carrying 1–3 crystals drifts dry at 60–157 e/s | With 2 or 3 crystals: **every run (2,560 of 2,560)**. One of its own dropped crystals hits the departing ship. The ship reaches its start point moving 1.6–40 e/s; the crystal is braked or thrown back. With 1 crystal: 18 of 1,280 runs, all in the step the ship met the wall |
| `DryBack`, shipped levels, plenty of fuel | 150 dry returns in 75 bot matches | 5 pushed after being put back: 0.07–18 e/s. Two of them hit by their own crystal (Bomber, Brunnarna: the ship 18.0 e/s at its start point, the crystal braked from 161 to 70 e/s) |
| `DryBack`, the same levels on scarce fuel | 553 dry returns in 21 bot matches | 38 pushed or moved. In Boll, **3 ships put down by the ball 811 e (Brunnarna), 2,377 e (Brunnarna) and 3,149 e (Fyrklövern) from their start points**, at 2.9–22.3 e/s. One more was left at its start point at 25.7 e/s, where a wall lay between its start point and the ball |

- **Why the ship stays out in the field.** When the contact falls mid-step, `LooseCollisions.place` moves the ship to the point of contact. It does so only if the straight way from the start point to that point crosses no wall (`LooseCollisions.java:347–396`). Where a wall is in the way, the ship stays home but keeps the impulse.
- **What I did not see.** I saw nothing put inside a wall or a body. The probes saw nothing pass one.
- **Why it matters.**
  - In Boll, the main way to run dry is towing the ball, and there the rule fails: the ship is refuelled where it is, keeps the ball, and is protected for 2 s.
  - In Samlarkamp, a loaded carrier comes back moving, and one of the crystals it left is knocked back by a ship that is no longer there.
  - A shot aimed at the ship where it was is absorbed far away.
  - None of this breaks determinism (`Twice`). But it is wrong physics, and it is visible.
  - Race and the Waves (`World.java:502–503`) take the same path since W5 and W6. Their stranded ships are landed and carry no load (read, not run).
- **What would change it.** Set `combat.startX/Y` to the ship's new place when it is brought back, as `Abilities.jump` does, in `Respawns.comeBack` or after the call in `World`. Then add a test in which a dry carrier of two crystals, and a ship towing the ball, come back at rest at their start points.

### N9. The shield pulse pushes through walls

- **What (run).** `PulseWall`: two Fighters 60 e apart. With no wall, and with walls 1, 20 and 40 e thick between them, the other ship is pushed to the same 36.06 e/s: 750 × (1 − 60/160) / 13.
- **Where (read).** `Waves` has no test against walls. Every pressure wave since W4 behaves this way, explosions too. ADR `0040` does not mention walls, and FX_R05.08 says the push goes to "alla föremål den passerar".
- **Why it matters.** The pulse is the one wave a player sends at will at close range. A Defender can push, and within 40 e hurt, a ship on the far side of a thin wall. Whether that is acceptable is a design question for the customer, and a matter of feel for the play test.

### N10. A lab row's label is wrong

- **What.** `AbilitiesScene.java:246` labels the row "Hopp mot en vägg 1 e bort: sträcka". The wall is 1 e thick and 50 e ahead (the scene's own text at `:171`, and the code at `:226–236`). The measured 42 e is right; the label is not.
- **Why it matters.** A later wave reads these rows by name.

### N11. What the dry rule leaves to the play test

- **What (read).** Nothing on the screen says why a ship came back. ADR `0090` says so too.
- **A carrier at its own base.** A ship carrying the enemy flag sits landed and dry at its own base, waiting for its own flag to come home. After 2 s it drops the flag there and comes back at a start point of its base, where it can take the flag again. In my pad probe, a ship that came back 12 e from its drop took its crystal again at once.
  - I did not measure this on a shipped flag level. It is a quirk, not a fault, and the play test should watch for it.

## 5. Edges and long runs (run)

| Point | Measured | Expected |
|---|---|---|
| Four 10-minute team matches, two processes, four classes and four kits | 80 of 80 state sums identical; 9 dry returns, 31 jumps, 24 pulses | the same |
| Fastest ship at the moment it was brought back | 446 e/s; it arrives at rest unless B2 | at rest |
| What a dry carrier drops, landed on a pad 0.2 / 1 e or a g-110 planet, 4 classes, 1–3 crystals | each crystal's centre ends 5.00 e (its radius) above the surface; 0 put back as lost | not in the pad or the body |
| The same, drifting into walls 0.2 / 1 e at 60–157 e/s | 3,840 runs, 7,680 drops, 0 beyond | none through |
| A ship landed with 0.2 units of fuel for 30 s | not brought back (24 runs) | not taken |
| A ship class with `fuel` 0 (read) | allowed by `DataChecks` ("must not be negative"). In a team mode it would come back every 2 s landed, or every 10 s flying. No shipped player class has it | – |
| `mode.dryTime` 0 (read) | allowed; it becomes one step, and a dry ship comes back at once | – |

## 6. Not checked

- How any of it looks, sounds or feels: a ship coming back after 10 s dry, the stronger Scout, the shelters of Bastionerna, the Bomber climbing after two minutes.
- Anything flown by hand. A person's fuel use in a long team match is measured with bots only.
- `ClassBalanceTest`, `TeamBalanceTest` (slow), the soak, `quick`, `check`, `perf` and the render tests.
- The missions' new rule (`0091`), beyond `MissionPlayersTest` passing. That a mission ship's held pickups are lost with it is mission logic. It changes no motion.
- The reference sums on Windows and Linux.
- B2 in a race or the Waves (read only).

## 7. The gate

- **H1 and B1 are closed.** The team modes now play to their time, and the pulse respects a no-fire zone.
- **One Defect, B2.** It should be fixed in this wave, before the play test sees it: the fix is two assignments and a test. Until then the dry rule fails in Boll when the ball lies on the line home, and every loaded carrier comes back moving.
- **The notes are for the coordinator:**
  - N1–N4 and N7 to the play test, as before. N4's ADR text should say that the Bomber lifts after two minutes.
  - N9 to the customer.
  - N10 to the lab's owner.
  - N11 to the play test.

Nothing I ran lets anything through a wall, contradicts a chapter-21 value or moves a reference sum, and the same run gives the same state.
