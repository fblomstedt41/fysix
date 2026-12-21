# 0090 The W8 gate's physics fixes

**Status:** in force, 2026-12-10, wave W8. Written in English at the customer's request. Changes no `api` package, but for one Javadoc sentence of `SimEvent.TetherReleased` in the addendum of 2026-12-10. Adds one name to tuning format 8 (`mode.dryTime`, below); the version stays 8, which is still open in W8 (`0083`).

## Context

At W8's gate the flight-lab judge (`flyglabb-domare`, report of 2026-12-10 on `a67ae68`) found one Obstacle (H1), one Defect (B1) and eight notes (N1–N8). This round fixes H1 and B1 and three of the notes (N5, N6, N8). The other notes go to the play test as questions (last section). For each fix: the test was written first and seen to fail on the code as it was; the code was then changed until it passed. Two tests came after their code, and each says so: H1's drifting test and N8's lab rows were seen to fail only with a fault planted. A fault was planted alone and its file put back afterwards (with `git checkout`, or from a copy of the fix where the fix was not yet committed); `git status` was as before after each. A fault that did not compile (an unused variable is an error here) was planted again in a form that compiles; only those are counted.

## B1. The shield pulse inside a zone that forbids firing (Defect)

**What the judge found.** Inside a zone that forbids firing, the cannon and the laser fire nothing, but the shield pulse went: the judge's probe pushed a ship 30 e away to 46.9 e/s and hurt it by 2.25. `Abilities.pulse` asked only `rules.weapons`; `Combat.fire` also asks the zone. Bastionerna, a shipped duel level, has four such shelters, which its description calls a place where no one can shoot.

**What was done.** The zone's ban now lives in one place, `Combat.fireForbidden(slot)`, which `Combat.fire` and `Abilities.pulse` both ask. A ship inside a zone that forbids firing sends no pulse: its shield is kept and nothing is pushed or hurt. A pulse sent from outside such a zone still reaches a ship inside it, as a shot fired from outside does; the ban is on the one who fires, where it stands.

**The builder's reading, open to the customer.** Chapter 6 lists the pulse among the weapons, and FX_R07.03.09 names the zone's "eldförbud"; ADR `0080` already withholds the pulse where the rules let no weapon fire. So the pulse is read as a weapon, and the ban holds it too. If the customer wants the pulse allowed in a shelter, it is the one condition in `Abilities.pulse` to take out, and ADR `0080` should then say so.

**Test.** `JumpAndPulseTest.theShieldPulseIsNotSentInsideAZoneThatForbidsFiringAsNoWeaponFiresThere` (FX_R07.03.09): the judge's case, two fighters 30 e apart inside a square zone with the ban; no `ShieldPulsed`, the shield kept, the other not pushed and not hurt. The same zone without the ban lets the pulse go and push the other. Seen to fail on the code before the fix ("no pulse where no weapon fires: expected 0 but was 1"). The judge's probe (`NoFire`) after the fix: the pulse inside the shelter, 0 `ShieldPulsed`, the other ship not hurt and at rest.

## H1. Ships in the team modes run dry and stay stranded (Obstacle)

**What the judge found.** None of the five team levels has a pad or a pickup, lives are endless, and both rule sets burn fuel. A ship that sat landed on an empty tank came back only in a race or the Waves (`Stranded`: the race's from W5's level review, H2, and the Waves' from W6's, H1). In 10-minute Samlarkamp matches 47 of 48 medium bots ran dry 156–375 s in, and in 8 of 9 matches the last point came at 212–291 s.

**The builder's choice.** The rule that brings back a ship stranded on an empty tank, as races and the Waves have it, is extended to every team mode, in the simulation, so that it holds on any level a player builds too. Measured with the rule alone (landed dry for `respawn.delay`, 2 s), the score moved to the end of every Samlarkamp match, but a ship that ran dry in flight hardly ever landed. One Fighter flew dry for 376 s of a 10-minute match on Vågskålen (seed 11), others up to 95–134 s on Månkarusellen. A probe of Vågskålen (`DryFlight`, every 20 s of a dry flight) found the dry ships crossing the field at 50–150 e/s, mostly where the pull is 0 or a few e/s², too fast to land where they met a wall. A person there could not land either (reasoned, not flown): with no engine and next to no pull, nothing turns the course. So the rule has a second half in the team modes, the counterpart of the race's lost rule:

- **Landed dry:** a ship that has sat landed on an empty tank for `respawn.delay` (2 s) comes back, as in a race and the Waves.
- **Flying dry:** a ship that has had an empty tank for `mode.dryTime` (10 s), landed or not, comes back too. The longer time leaves a ship gliding dry the chance to reach its base with what it carries, or a pad on a level that has one; a pad fills the tank and ends the count.
- **What it carries** (the flag, crystals) it leaves where it was, with its velocity, as a loose object (`ObjectDropped`), as a destroyed carrier drops it. Without that, coming back would carry the enemy's flag or the crystals home for free. A tether is not let go by the rule: the rope stretches from the place it comes back to, and breaks if that is beyond its limit, as any rope does (read, not tested). *Changed by the addendum of 2026-12-10 (B2): the ship's tethers now let go when it is brought back.*
- It **comes back** as a destroyed ship does, at a free start point of its team, at rest, with everything full and the protection of a ship that came back (`Respawns.comeBack`); it is not destroyed, loses nothing and gives no one a point.

**New tuning value.** `mode.dryTime` (10 s), a team-mode value: like `mode.reach` and `collect.carry` it is summed in a match's state only in a team mode, so no reference sum of any other match moves. Tuning format 8 gains the name; the migration from 7 (`TuningV7ToV8`) gives it 10, and the version 7 sample (`format/src/test/resources/data/v7/tuning.json`) now migrates to the shipped file with it (`TeamFormatTest`). `granssnitt.md` says version 8 has 118 names; the simulation uses 77 of them (`SimApiContractTest`), and the test tunings of `sim`, `session` and `client-core` have it. The 10 s is the builder's: a little less than the 12 s the race gives a lost racer (`race.lostTime`), and five times a destroyed ship's wait.

**The customer's question.** The judge named two other ways out; they are not built:
1. `"fuel": "unlimited"` on the five team levels (FX_R03.09 allows it). The fuel would then not matter in the team modes at all, and the afterburner's cost would be gone there. A player's own level with fuel would still strand ships.
2. A pad at each base. It keeps fuel as a resource and gives a reason to fly home, but each team level would change and need the level review again, and a player's own level without pads would still strand ships.
The rule built here holds on every level and changes no level. Either alternative can be added on top of it. **Does the customer want one of them as well, or instead?** And is a ship that runs dry in Håll zonen, landed in the zone, rightly taken out of the zone after 2 s? (It cannot lift off; it would hold the zone for its team as long as it sat there.)

**Tests.** `StrandedInTeamModesTest` (FX_R09.01.05–.09, one for each mode: as the Waves' rule is held under FX_R09.01.04, a mode that strands a ship for good does not play to its time):
- `inEveryTeamModeAShipLandedWithAnEmptyTankComesBackAndLeavesWhatItCarriedWhereItSat`: in each of the five modes a Fighter takes team 1's flag or a crystal where the mode has them, burns its tank in a short hop and lands. 2 s later it comes back at the next free start point of its team (in its own base, by its own flag), not destroyed, fuelled; nothing scores; what it carried was dropped where it sat and lies there.
- `inEveryTeamModeAShipDriftingOnAnEmptyTankComesBackAfterTheDryTimeAndLeavesWhatItCarried`: the same with no pull: the ship drifts up and never lands. Half a second short of `mode.dryTime` it still drifts; within a second more it has come back, not destroyed, nothing scored, and what it carried drifts on with the ship's velocity.

The landed test was seen to fail on the code before the rule ("battle: never came back"). The drifting test was written after the flying half was built, once the measurement below showed it was needed; it fails with that half taken out (the fourth fault). Faults planted after, each alone:

| Fault | Where | Result |
|---|---|---|
| The rule off in every team mode | `TeamPlay.stillDry` returns false | caught ("battle: never came back") |
| The rule off in Håll zonen only | the same, for `hold` | caught ("hold: never came back") |
| Nothing dropped: the carrier comes back with what it carries | `drop` not called | caught ("flag: nothing scored by coming back"): the flag was carried home and scored |
| Only a ship landed dry comes back | the flying half left out | caught by the drifting test ("battle: never came back") |
| A flying dry ship given `respawn.delay` instead of `mode.dryTime` | `TeamPlay.stillDry` | caught ("battle: drifting up": it was back at its start point already) |

**Measured, before and after.** The judge's probe `TeamFuel`, compiled against this branch's jars: four medium bots in Fighters, two against two, with the afterburner unless named, the setup's "most points". "Dry" is the time a ship's tank was empty, in all and in its longest spell.

| Level, mode, 10 min | Before (`6840bea`): dry per ship, last point | Landed rule only (a build of this branch between the two halves) | After: dry per ship (longest spell), last point |
|---|---|---|---|
| Månkarusellen, Samlarkamp, seed 7 | 388–397 s; 212 s | 85–172 s (longest 96 s); 592 s | 20 s (10 s); 598 s |
| Brunnarna, Samlarkamp, seed 7 | 307–430 s; 291 s | 48–95 s (50 s); 598 s | 20–30 s (10 s); 600 s |
| Vågskålen, Samlarkamp, seed 7 | 343–430 s; 262 s | 38–226 s (128 s); 594 s | 10–30 s (10 s); 597 s |
| Månkarusellen, Samlarkamp, seed 11 | 388–397 s; 212 s | 85–178 s (134 s); 595 s | 20 s (10 s); 598 s |
| Brunnarna, Samlarkamp, seed 11 | 353–444 s; 245 s | 56–94 s (48 s); 599 s | 20–30 s (10 s); 600 s |
| Vågskålen, Samlarkamp, seed 11 | 395–436 s; 243 s | 35–376 s (376 s); 591 s | 15–30 s (10 s); 599 s |
| The same three, seed 11, no equipment | – | – | 1–30 s (10 s); 596–599 s |
| Brunnarna, Erövra flaggan, seed 7 | two ships 348 and 484 s | 0–48 s | 10–20 s (10 s) |
| Vågskålen, Erövra flaggan, seed 7 | two ships 261 and 358 s | 0–130 s | 0–10 s (10 s) |
| Brunnarna, Boll, seed 7 | one ship 346 s | 0–54 s | 0–20 s (10 s) |
| The other team matches, seed 7 | at most 64 s | at most 31 s | at most 13 s (10 s) |
| The 13 level-and-mode pairs, 5 min, seed 23 | Samlarkamp 17–140 s (the judge's run) | – | at most 13 s (10 s) |

The bots now play every 10-minute Samlarkamp match to its end: the last point came at 596–600 s in all nine, against 212–291 s before. No ship was dry for more than 10 s at a time. The Strid and Håll zonen matches ended with the same scores at the same last point as before: their ships did not stay dry.

**Not verified.** Whether coming back after 10 s on an empty tank feels fair to a person, and whether a person notices why the ship came back (nothing on the screen says so), are for the play test. The play test should fly a 10-minute Samlarkamp and a 10-minute Erövra flaggan on Brunnarna, as the judge asked.

## N6. Taking a flag or a crystal through a thin wall (Note)

**What the judge found.** A ship took an object by distance alone (`TeamPlay.touch`): a crystal 5.5 e beyond a wall, the Fighter's centre 6.5 e before it, was taken through walls 1 e and 3 e thick, not through 5 e.

**What was done.** Touching now also takes a clear line: no wall edge, nor a closed door's, may cross the straight line between the ship's centre and the object's (`Walls.edgeCrosses`, the test the tether's hook uses). It holds for every touch of `TeamPlay`: taking a flag or a crystal, and returning one's own dropped flag. The ball is not touched; it is hooked, and the hook already asked for sight. The other half of N6, that taking costs the ship no speed (a ship at 450 e/s that takes the flag keeps 450), is not changed: FX_R09.08's "gör bäraren tyngre" holds from the step after, and a real catch would be a design change for the customer to ask for.

**Test.** `TakingObjectsTest.aCrystalOrAFlagBeyondAWallIsNotTakenThroughIt` (FX_R04.18, which `pågår`: no object passes a wall, and a taken object is carried to the ship's side). In Samlarkamp and Erövra flaggan, the judge's geometry: with no wall the object is taken within a second; behind walls 0.1, 1 and 3 e thick it is not. Seen to fail on the code before the fix ("collect: not through a wall 0.1 e thick: expected [] but was [k]"). Fault planted after: the wall asked only for crystals. Caught ("flag: not through a wall 0.1 e thick: expected [] but was [f1]"). The judge's probe (`Touch`) after the fix: the crystal is not taken through 1, 3 or 5 e.

## N5. FX_R03.04's 25 % held for bare ships, not as they are flown (Note)

**What the judge found.** FX_R03.04 says "Mellan två klasser ska acceleration eller rotationsfart skilja minst 25 %". ADR `0080` counts the acceleration of a bare class with a full tank. As a match starts, with full magazines, the Scout and the Fighter differed by 18 % in acceleration (206.5 against 169.2 e/s²) and by 17 % in turn rate (360 against 300 °/s): the Scout's six missiles weigh 2.4, 35 % of its bare mass.

**The reading.** The requirement is read as the classes are flown: each class as it starts a match, with a full tank, full magazines and whichever piece of equipment it is given, or none. Every pair of classes, and every pair of their loads, must differ by 25 % of the larger in acceleration or in turn rate. Only the Scout and the Fighter missed (25 of their 25 pairs of loads); every other pair holds by its turn rate alone, which no load changes.

**What was tuned.** The Scout's engine, 1 900 → 2 150 (`assets/data/ships/scout.json`). It is the least round value that holds: the Scout at its heaviest (afterburner, jump or pulse: mass 9.5) must reach 169.2 / 0.75 = 225.6 e/s², which takes 2 144; at 2 140 it misses by a hair (24.9 %). Nothing else changed.

| Class (mass bare, with tank and magazines) | Turn °/s | Bare with full tank | As it starts: no equipment | …with the brake | …with the pulse | …with the afterburner or the jump |
|---|---|---|---|---|---|---|
| Scout before (6; 9.2) | 360 | 279.4 | 206.5 | 202.1 | 200.0 | 200.0 |
| **Scout after** | 360 | **316.2** | **233.7** | **228.7** | **226.3** | **226.3** |
| Fighter (10; 13.0) | 300 | 200.0 | 169.2 | 165.4 | 164.2 | 163.0 |
| Bomber (18; 23.4) | 220 | 150.5 | 124.8 | 122.2 | 121.2 | 120.2 |
| Defender (30; 33.8) | 160 | 133.3 | 125.4 | 122.2 | 121.1 | 120.1 |

The narrowest pairs after: the Scout and the Fighter 25.2 % in acceleration (the Scout at its heaviest against the Fighter with nothing); the Fighter and the Bomber 26.7 % in turn rate; the Bomber and the Defender 27.3 % in turn rate.

**The other way, tried and left.** The Scout's turn rate 360 → 400 °/s also meets the requirement as flown (25.0 % exactly against the Fighter's 300). It broke the plan's balance: the Scout won only 33.8 % of its duels with the Defender (below). The engine keeps the balance.

**Test.** `ClassesAsFlownTest.asAMatchStartsEveryTwoClassesDifferByAQuarterInAccelerationOrTurnRateWhateverTheyCarry` (FX_R03.04, in `ai`): each of the four classes with each of its five loads (no equipment and the four pieces) is started in a match of the shipped tuning, rules and weapons; its acceleration is read from its status, and its turn rate held after a second at full turn. Seen to fail on the shipped classes before the tuning, with exactly the 25 Scout–Fighter pairs (the narrowest 15.4 % and 16.7 %). Faults planted after, each alone: the Scout's turn rate 395 with its old engine (caught: 24.1 % in turn) and the Scout's engine 2 140 (caught: 24.9 % against the Fighter with nothing). `ClassValuesTest` still holds the bare classes and the Fighter's 200 e/s² and 300 °/s of chapter 21. FX_R03.04 stays `klar`; it now has a test of the classes as flown.

**The balance** (`ClassBalanceTest`, slow, run once each; 40 duels a pair as ADR `0080` describes; a draw counts half):

| A | B | Before (Scout 1 900, 360 °/s): A won, B won, drawn, A's share | Scout 400 °/s, not taken | **After (Scout 2 150)** |
|---|---|---|---|---|
| Scout | Fighter | 15, 19, 6: 45.0 % | 24, 14, 2: 62.5 % | **22, 13, 5: 61.3 %** |
| Scout | Bomber | 16, 19, 5: 46.3 % | 15, 19, 6: 45.0 % | **17, 18, 5: 48.8 %** |
| Scout | Defender | 17, 20, 3: 46.3 % | 13, 26, 1: **33.8 %** (outside) | **21, 16, 3: 56.3 %** |
| Fighter | Bomber | 14, 18, 8: 45.0 % | the same | **the same: 45.0 %** |
| Fighter | Defender | 22, 14, 4: 60.0 % | the same | **the same: 60.0 %** |
| Bomber | Defender | 18, 17, 5: 51.2 % | the same | **the same: 51.2 %** |

All six pairs lie within 35–65 % after. The "before" column is this branch with the old Scout, and it is ADR `0080`'s table to the match. With 40 matches a share's standard error is about 8 points: the stronger Scout now wins more than half against the Fighter and the Defender, inside the plan's band. Whether the Scout now feels too strong is for the play test.

## N8. The lab measured nothing of the jump, the pulse or a mother ship's pull (Note)

**What was done.** A lab scene, "Hoppet, sköldstöten och moderskeppets drag" (`AbilitiesScene`, id `formagor-w8`), with the shipped tuning, Fighter, carrier and rules. Its rows are in Swedish, as every other row of the lab's report. It has 18 requirement rows, against the tuning values and class data they come from, so that `./gradlew labb` reports them and a later wave sees them move:

| Part | Rows (requirement) | Measured |
|---|---|---|
| The jump (FX_R06.04.11) | length against `jump.distance`; angle off the nose; time to the next jump against `jump.charge` | 120 e; 0°; 6.000 s |
| The jump at a wall 1 e thick, 50 e ahead (FX_R04.18) | the ship's edge still before the wall; ended beyond it | 2 e (it went 42 e); no |
| The pulse (FX_R06.04.12) | impulse against shield × `shieldPulse.impulsePerShield`; own shield after; the push on a Fighter 20, 80 and 159 e away against impulse × (1 − d/`shieldPulse.reach`) / its mass; nothing beyond the reach (170 e) | 750; 0; 50.48, 28.85 and 0.36 e/s; 0 |
| The pulse sent in flight (FX_R06.04.12) | own change of velocity; own hull lost | 0 at 41 e/s; 0 |
| A mother ship's pull (FX_R07.12) | at its radius, against the class's `pull`; at twice the radius, a quarter; the strongest; at its `pullRange` and beyond; its direction off the centre | 6; 1.5; 6; 0; 0° (and, as plain values, 0.43 at 600 e where it fades, and 0.017 the largest step between samples a quarter e apart) |

The pulse is sent in flight because a ship at rest stands where the front starts, and the front never reaches it whether it is spared or not. The first version of the scene measured the pulser at rest only, and a planted fault (the pulser not spared) passed it. `JumpAndPulseTest`'s own-ship check is made at rest too, so it does not hold the spare either; the lab row now does. Left as it is in `sim`, for the requirement auditors to weigh.

**Test.** The rows measure behaviour already built, so they held from their first run; each part was seen to fail with a fault planted. `LabTest.theJumpThePulseAndAMotherShipsPullMeasureAsTheirValuesSay` (FX_R06.04.11, FX_R06.04.12, FX_R07.12, FX_R04.18): every requirement row of the scene holds, and there are at least 18. The lab now runs 17 scenes. Faults planted, each alone, in `sim`:

| Fault | Result |
|---|---|
| The jump goes nine tenths of `jump.distance` (`Abilities.jump`) | caught ("Hoppets längd = 108.0") |
| The pulse spares nothing (`Abilities.pulse`) | caught once the scene pulses in flight ("Egna skeppets fartändring av stöten = 55.9", "Egna skeppets förlust av skrov = 8.9") |
| A mother ship's pull does not end at its range (`MotherShips.addPull`) | caught ("Draget vid räckvidden och bortom = 0.686") |

**The lab, before and after.** 98 of 98 requirements and 6 of 6 guide values (80 and 6 before). Every row the gate's copy (`gate8/labb/matvarden.csv`) has is the same in this run but the step times; the five plots are the same byte for byte; the state sum of the scripted flight is the gate's, `0x3109249f7b185a09`.

## The team balance and the reference sums

**`TeamBalanceTest`** (slow, run once after H1, B1 and N6; 6,000 matches of two medium bots against two in Fighters, 200 seeds each way round, at most two minutes, won at three points; 746 s on this machine, shared with other work): it passes, and its table is the one in ADR `0081`, number for number:

| Level | Mode | Matches | Team 0 won | Team 1 won | Draws | Team 0's share | 95 % interval | With points | At the limit |
|---|---|---|---|---|---|---|---|---|---|
| Dubbelstjärnan | battle | 400 | 200 | 195 | 5 | 50.6 % | 45.7–55.5 % | 400 | 396 |
| Dubbelstjärnan | flag | 400 | 125 | 124 | 151 | 50.1 % | 45.2–55.0 % | 362 | 0 |
| Dubbelstjärnan | ball | 400 | 110 | 109 | 181 | 50.1 % | 45.2–55.0 % | 240 | 15 |
| Månkarusellen | battle | 400 | 196 | 199 | 5 | 49.6 % | 44.7–54.5 % | 400 | 397 |
| Månkarusellen | hold | 400 | 84 | 84 | 232 | 50.0 % | 45.1–54.9 % | 400 | 38 |
| Månkarusellen | collect | 400 | 200 | 200 | 0 | 50.0 % | 45.1–54.9 % | 400 | 400 |
| Brunnarna | flag | 400 | 110 | 115 | 175 | 49.4 % | 44.5–54.3 % | 317 | 4 |
| Brunnarna | collect | 400 | 203 | 195 | 2 | 51.0 % | 46.1–55.9 % | 400 | 400 |
| Brunnarna | ball | 400 | 41 | 54 | 305 | 48.4 % | 43.5–53.3 % | 97 | 0 |
| Vågskålen | flag | 400 | 113 | 114 | 173 | 49.9 % | 45.0–54.8 % | 306 | 0 |
| Vågskålen | hold | 400 | 163 | 147 | 90 | 52.0 % | 47.1–56.9 % | 316 | 287 |
| Vågskålen | collect | 400 | 198 | 200 | 2 | 49.8 % | 44.9–54.6 % | 400 | 400 |
| Fyrklövern | battle | 400 | 214 | 182 | 4 | 54.0 % | 49.1–58.9 % | 400 | 394 |
| Fyrklövern | ball | 400 | 116 | 110 | 174 | 50.7 % | 45.9–55.6 % | 276 | 13 |
| Fyrklövern | hold | 400 | 199 | 201 | 0 | 49.8 % | 44.9–54.6 % | 400 | 400 |

That none of the fifteen rows moved does not show the fixes idle, and does not show them at work either. A match here lasts at most two minutes and most end sooner, at three points; in the judge's 10-minute probes the earliest any bot ran dry was 99 s, most later than 150 s, and a ship must then sit dry 2 s landed or 10 s in flight before the rule acts. The bots fly the Fighter with the afterburner, so neither the pulse nor the Scout is in it. Whether the rule or the wall check acted in any of the 6,000 matches the test does not say; the 10-minute probe above shows H1's effect. The two-minute matches are the plan's proof that the levels are fair, and they still show it.

**The reference sums did not move.** `DeterminismTest` (`0xf4e9a937045e0a77`) and `MatchDeterminismTest` (`0x67babce9189b0f90`) pass, run again with `--rerun` at the end; the lab's state sum of the scripted flight is the gate's (`0x3109249f7b185a09`). Neither script plays a team mode, a zone that forbids firing or the Scout. The new state, the stranded counts of `TeamPlay` and the tuning value `mode.dryTime`, is summed only in a team mode, as `mode.reach` and `collect.carry` are. No value had to be recorded anew, so there was no old value to show holding.

## The other notes: questions for the play test

The judge's notes N1, N2, N3, N4 and N7 are left as they are. Nothing in them breaks a requirement; each is a matter of feel or of design that a person must judge.

- **N1. A mother ship can push a ship wholly inside one of its parts.** A Fighter caught between the carrier's bow and a 1 e wall ended inside the bow's circle (15.5 e of overlap); one landed on a planet ended covered by the bow (12 e). Neither was hurt or pushed through anything, and both flew out when they turned. From inside the bow a ship's shots hit the bow at once, and the bow shields it from every enemy shot. *Does being pinned inside a mother ship's bow look and play acceptably?*
- **N2. The ball's tether breaks easily.** At full gas from rest the classes take up 10–40 e of slack with the ball (mass 40) without breaking the tether, and 0–15 e with the afterburner; the Defender's afterburner breaks it even taut. *Is that the challenge Boll should have, or a frustration?* The levers are `tether.breakForce` and the ball's mass.
- **N3. The jump adds height energy and can yank the tether.** A jump straight up from the ground of a g-110 planet ends in a landing at 132 e/s; a jump that stretches the tether just under its limit yanks the ship to 42.5 e/s and the ball to 14.3 e/s. *Is a jump that ends in a hard landing fair?*
- **N4. A Bomber with three crystals cannot lift straight up off Vågskålen's planet** (its acceleration 97–99 e/s² against 103.5 there, with no equipment, the brake or the pulse). It gets away by tilting at full gas, by a rocket jump, or with the afterburner or the jump; nothing on the screen says so. Since H1's rule, a Bomber that keeps pressing "up" there burns its tank (140 units, about 140 s at full gas) and then comes back within 10 s, leaving its crystals where it sat (reasoned from the rule, not run). *The judge ran it, and that is not what happens; see the addendum of 2026-12-10.* *Should the game tell a carrier that it is too heavy to lift, or should the carry limit or the Bomber change?*
- **N7. Dense air is a trap a builder can make.** At the editor's highest drag (10 a second) a Fighter needs 17.8 s at full gas to leave a 200 e shell over a g-110 planet, the Defender 31.3 s, and a pilot burning the afterburner can run dry inside it; everything that falls in lands at about 11 e/s. No shipped level has air. *Should the editor warn of a shell this dense, or cap the drag lower?* In a team mode such a ship is now brought back by H1's rule once it has been dry for 10 s (reasoned, not run).

The play test should also fly a 10-minute Samlarkamp and a 10-minute Erövra flaggan on Brunnarna, to see H1 gone for a person (the judge's request), and say whether the Scout's stronger engine (N5) makes it too strong.

## Not done, and why

- **The judge's two other ways out of H1** (unlimited fuel on the team levels, a pad at each base): not built; asked of the customer above.
- **A sign on the screen** when a ship is brought back on an empty tank: none. The race and the Waves have none either. Whether a person needs one is for the play test.
- **N6's second half,** that taking a flag or a crystal costs no speed: a design matter, left as it is (above).
- **`JumpAndPulseTest`'s own-ship check at rest,** which a pulse that spared nothing would pass: noted for the requirement auditors; the new lab row holds the spare in flight.
- **N1, N2, N3, N4 and N7:** questions for the play test, unchanged.
- **`granssnitt.md`'s `FormatVersion` row** lists tuning 8's names by part (`0083`, `0084`) and does not yet name `mode.dryTime`; the `TuningSet` row does, with the count. Branch `w8` changes the same line (the bots' format), so it is left for the merge to add, to keep the branches merging cleanly.
- **The reviews** that `CLAUDE.md` asks for after a change to the simulation, the tuning values and a file format (`flyglabb-domare` after `./gradlew labb`, and `arkitekturvakt`) were not run in this round; they are the gate's to run on the merged branch.
- **Nothing was flown by hand,** and nothing heard or seen. Whether the Scout with its stronger engine feels too strong, whether 10 s dry feels fair, and whether Bastionerna's shelters now feel safe, are for the play test.

## Addendum, 2026-12-10: the judge's second round (B2, N4, N9, N10, N11)

The flight-lab judge's second round (`flyglabb-domare`, report of 2026-12-10 on `2ef238b`) closed H1 and B1. It found one Defect in H1's fix (B2), corrected this record's N4, and left three new notes (N9–N11). B2 and N10 are fixed here; N9 and N11 go to the customer and the play test. One `api` change: a Javadoc sentence of `TetherReleased` (below). No format changes.

### B2. A ship brought back on an empty tank was swept from where it was to its start point (Defect)

**What the judge found.** `World.advance` records each ship's place at the start of the step (`combat.rememberStart()`). It then brings a ship stranded dry back in the middle of the step (`Respawns.comeBack`). After that, the loose objects (`LooseCollisions`) and the shots (`Combat.moveShots`) are met against each ship's path from its recorded start to where it is now. So the ship came back as if it had flown the straight line from where it was to its start point in one step:
- In Boll, a ship towing the ball away from home was put down next to the ball, 299–454 e from its start point, with the ball still on the tether. In bot matches on scarce fuel this happened 811–3,149 e from the start point.
- A Samlarkamp carrier of two or three crystals was hit by one of its own dropped crystals in every run (2,560 of 2,560). It reached its start point moving at 1.6–40 e/s.
- An enemy shot on the line was absorbed.

The jump moves a ship the same way, and it resets the recorded start (`Abilities.jump`).

**A race and the Waves had it too.** The race's and the Waves' dry rules (W5, W6) bring a ship back through the same `comeBack`, at the same point in the step. So does the race's lost rule (a racer that comes no nearer its next gate for `race.lostTime`). The tests below show a shot on the way absorbed in a race and in the Waves before the fix. Two other returns do not have the fault (read, not tested):
- A destroyed ship comes back in `Respawns.step`, before the step's start is recorded.
- A computer ship is brought in (`Computers`) after the step's shots and loose objects have been met, or, when a mission's event is set off by hand, before the start is recorded.

**What was done.** All three dry rules now go through `World.bringBackDry`, which does two things after `comeBack`:
- **It sets the ship's recorded start to where it is put** (`combat.startX/Y`), as the jump does. The step's loose objects and shots then meet the ship at its start point, and nothing on the way.
- **It lets go of the ship's tethers** (`Tethers.letGo`): what the ship's tether held, and the tether of a ship that towed it. This changes the line under H1 above, "A tether is not let go by the rule". Fixing the start alone, a ship towing the ball came home with the rope stretched from its start point. It broke a step later if the ball was more than about 90 e away (80 e of rope and 10 e of stretch at the break force). Within that distance the ship kept the ball, refuelled and protected, beside its base. That is the free carry home that the dry rule takes from a carrier of the flag or crystals. Now the ball is left where it was, with its velocity, as the flag and the crystals are.

The tether lets go with no `TetherReleased`, as a destroyed ship's tether does: the `Respawned` tells of it. `TetherReleased`'s Javadoc now says so. That is the one `api` change, and `granssnitt.md` notes it. A mission's delivery, which listens for a cargo let go by hand (`TetherReleased` with `broke` false), sees nothing: no mission has a dry rule.

**Left as it is: the ship that is pushed aside.** When the place a dry ship comes back to is taken (every start point of its team, or a racer's last gate), `Respawns.pushAside` moves what stands there aside, in the middle of the step. Another ship moved so keeps its recorded start, so what lies on its short way can meet it. The way is at most about twice the two ships' radii (reasoned, not run), and it needs that place taken at the moment of a dry return. It is not tested, and is for the judge to weigh.

**Tests.** `BroughtBackDryTest`, in `sim`, six tests. In each one, ship 0 was more than 30 e from its start point, and the thing named lay across the straight way home. After the step it came back in, the ship is exactly at its start point, at rest, with no `Collided` of its own in that step.

| Test | Requirement | On the code before the fix |
|---|---|---|
| `aShipTowingTheBallBroughtBackDryArrivesHomeAtRestAndLetsTheBallGoWhereItWas`: Boll. The ball is on the tether, trailing on the way home after a second of full gas and 10 s dry. Afterwards there is no tether, and the ball keeps its velocity and place | FX_R09.01.08 | failed: put down beside the ball, 399 e from its start point, at 49.3 e/s |
| `aCarrierOfCrystalsBroughtBackDryIsNotHitByTheCrystalsItDropped`: Samlarkamp, two crystals. They keep the ship's momentum | FX_R09.01.07 | failed: home, but moving at 3.51 e/s |
| `aShotOnTheWayHomeOfAShipBroughtBackDryFliesOn`: Strid. An enemy shot lies between the ship and its start point and flies on | FX_R09.01.05 | failed: the shot absorbed; home at 2.73 e/s, the shot's momentum |
| `aShotOnTheWayHomeOfARacerBroughtBackDryFliesOn`: a racer landed dry beside its start point; the other racer's shot along the floor | FX_R09.05 | failed as the Strid test (see below) |
| `aShotOnTheWayHomeOfAPlayerBroughtBackDryInTheWavesFliesOn`: the same in the Waves; the drone's shot | FX_R09.01.04 | failed as the Strid test (see below) |
| `aShipBroughtBackDryLetsGoOfTheShipItTowsAndIsLetGoByTheShipThatTowsIt`: Strid. Ship 0 tows ship 1, and is towed by it | FX_R09.01.05, FX_R06.04.08 | written after the let-go; seen to fail only with faults planted (below) |

Two tests did not go straight from failing to passing:
- **The race and the Waves.** Their first version fired the shot three steps too late: the shot then met the ship where it was put, fix or no fix. They also first had a stone lying on the floor in place of a shot. That passed on the code before the fix, because a ship that comes back at rest closes on nothing at rest. With the shot fired earlier, both were seen to fail with the start left unfixed (the first fault below). That fault is the code before the fix for them, since neither tows anything.
- **The towing test** was written after `letGo` was built. It was seen to fail only with the faults planted.

**Faults planted.** Each fault was planted alone, and the fix's files were put back from a copy afterwards:

| Fault | Result |
|---|---|
| The recorded start left as before (the two assignments taken out) | caught by the five sweep tests. Ball: "at its start point … expected 1000.0 but was 1399.02". Collect: "at rest … 3.51". Strid, race and Waves: "at rest … 2.73" |
| The tethers not let go (`letGo` not called) | caught by the ball test ("its tether let go of the ball") and the towing test ("towing: the tether let go") |
| Only what the tether held let go | caught ("towing: the tether let go") |
| The ship that tows it keeps its tether | caught ("towed: the tether let go") |

**The judge's probes after the fix.** Run against this fix's jars. They were compiled outside the repository and are not committed.

| Probe | Before (the judge's round 2) | After |
|---|---|---|
| `Sweep shots`, 120 returns | 17 touched something on the way | 0 |
| `Sweep rock`, 160 returns | 64; the ship 701–716 e from its start point | 0 |
| `BallBack`, four classes, seven start points | Scout, Fighter and Bomber put down next to the ball, 299–454 e away, still towing | all 28 at their start point at 0 e/s, rope gone, the ball at its own speed (the Defender had lost the ball before, as in round 2) |
| `DryDrop wall`, 20 runs a case: 240 runs, 480 drops | hit by what it dropped in every run with two or three crystals | 0 hit; 0 beyond the wall |

The judge's 75 ten-minute bot matches (`DryBack`) were not run again.

**The reference sums did not move.** `DeterminismTest` (`0xf4e9a937045e0a77`) and `MatchDeterminismTest` (`0x67babce9189b0f90`) pass, run with `--rerun`. Neither script brings a ship back dry. `./gradlew labb` gives:
- 98 of 98 requirements and 6 of 6 guide values;
- every row of the gate's copy (`gate8/labb/matvarden.csv`) the same, except the three step times;
- the five plots byte for byte the gate's;
- the scripted flight's state sum the gate's, `0x3109249f7b185a09`.

No value was recorded anew.

### N10. A lab row's label (Note)

The row "Hopp mot en vägg 1 e bort: sträcka" measured a jump at a wall 1 e thick whose face is 50 e ahead. It now reads "Hopp mot en vägg 1 e tjock, 50 e bort: sträcka". The value, 42 e, is the same. No test reads the label.

### N4, corrected

Under "The other notes" above, this record reasoned that a Bomber with three crystals pressing "up" on Vågskålen "burns its tank … and then comes back within 10 s, leaving its crystals where it sat". The judge ran it (`StuckBomber`), and that is not what happens:
- The Bomber stays on the ground under full gas until 126.6 s.
- By then the burnt fuel's mass has left it. Its acceleration reaches 103.8 e/s² against the 103.5 there, with 14.4 units of fuel left, and it climbs.
- It is never landed and dry at the same time, so the dry rule never takes it.

It is stuck for about two minutes, not for good. The question for the play test stands: *should the game tell a carrier that it is too heavy to lift, or should the carry limit or the Bomber change?*

### Questions for the customer and the play test

- **N9. The shield pulse pushes through walls of any thickness.**
  - The judge's probe (`PulseWall`): two Fighters 60 e apart. With no wall, and with walls 1, 20 and 40 e thick between them, the other ship is pushed to the same 36.06 e/s.
  - Every pressure wave has done this since W4, explosions too. `Waves` tests no walls, ADR `0040` does not mention walls, and FX_R05.08 says the push reaches "alla föremål den passerar".
  - The pulse is the one wave a player sends at will at close range. A Defender can push, and within 40 e hurt, a ship on the far side of a thin wall.
  - *Customer: should a wall stop a pressure wave, the pulse's or every one's? Play test: does a push through a wall feel wrong?* Not changed.
- **N11. Nothing on the screen says why a dry ship came back.**
  - A ship carrying the enemy flag may sit landed and dry at its own base, waiting for its own flag to come home. It drops the flag there after 2 s and comes back at a start point of its base, from where it can take the flag again at once.
  - In the judge's pad probe, a ship that came back 12 e from its drop took its crystal again at once. This was not measured on a shipped flag level.
  - *Customer: should a sign or a sound say why a ship came back? Play test: does a player understand it, and does the flag carrier's quick return look like a fault?* Not changed.

### Not done

- **The ship that is pushed aside** in the middle of the step keeps its recorded start (above): reasoned, not tested, not changed.
- **The judge's bot matches** (`DryBack`, 75 ten-minute matches) were not run again.
- **The reviews `CLAUDE.md` asks for** after a change to the simulation (`flyglabb-domare` after `./gradlew labb`, and `arkitekturvakt` for the `api` Javadoc) were not run in this round. They are the gate's to run on the merged branch.
- **Nothing was flown by hand,** and nothing seen or heard. Whether a ship that comes back looks right, and N9 and N11, are for the play test.

## Addendum, 2026-12-10: the flight lab's round 3, N12

### N12. A ship brought back dry kept its tracking round the bodies (Note)

The judge's third round found that `bringBackDry`, added for B2 above, put the ship at its start point but left what `Feats` and `SlingPassages` knew of its way round the bodies. A destroyed ship has both wiped. So a ship taken home from a body's near zone was seen to leave the zone, untouched, in that step, and scored a near pass or a sling from the jump home (the judge's probe `FeatBack`). Points moved only in the client's stunt score; physics, the match score and determinism were not touched.

**Decision.** `bringBackDry` now forgets the ship's passages (`SlingPassages.forget`) and its aerobatics (`Feats.forget`), as a destroyed ship's are. A ship brought back on an empty tank has passed no body on the way: no near pass, sling or lap, and no slingshot bonus.

**Shown.** `BroughtBackDryTest.aShipBroughtBackDryFromABodysNearZoneHasMadeNoStuntAndGetsNoSlingBonus` (FX_R13.05, FX_R04.14). In Strid a Fighter drifts dry 692 e from its start point and is brought back there. A body of radius 100, with almost no pull and a slingshot bonus, lies where it then is:
- straight ahead, its hull 5 e from the surface;
- beside its way, its hull 15 e from the surface at the nearest, 80 e past the closest point and about 100° round.

It makes no stunt, earns no bonus and hits nothing in the step it comes back, the step after, when it gives gas, or the 2 s after that. Each fault was planted on its own:
- without `Feats.forget`, the ahead case fails with a `NEAR_PASS`, and the beside case with a `SLING` and a `NEAR_PASS`;
- without `SlingPassages.forget`, the beside case fails with a `SlingBonus` of 0.46 e/s for 100°, paid as the ship gives gas at home.

**Not shown.** A lap scored by the jump home, which the judge reasoned can happen when the start point lies in the body's range, was not set up; `Feats.forget` clears the lap's tracking too, and that is reasoned, not run.

**Reference sums.** Unchanged: `DeterminismTest` `0xf4e9a937045e0a77`, `MatchDeterminismTest` `0x67babce9189b0f90`, and the lab's state sum after 120 s `0x3109249f7b185a09`; the lab holds 98 of 98 requirements and 6 of 6 guide values.

**Not done.** The judge was not asked to run `FeatBack` again; nothing was flown by hand or seen on the screen.

## Addendum, 2026-12-11: the display says why a dry ship came back (the customer's answer 12 in `0107`)

The customer answered on 2026-12-11 "Keep, and show why (Recommended)". The option's text was: "Same rule, plus a short text like 'Tom tank, tillbaka till start' when it happens." The question and answer are in `0107`, answer 12, word for word.

**What it settles here.**

- The rule of this note stays as it is, and so does `mode.dryTime`.
- The customer's question above ("Does the customer want one of them as well, or instead?") is answered: neither unlimited fuel on the team levels nor a pad at each base.
- N11's question "should a sign or a sound say why a ship came back?" is answered: a sign. A sound was not asked for, and none is added.
- The question whether a ship landed dry in Håll zonen is rightly taken out of the zone after 2 s was not asked. It stays open.

**What was built.** In a team match, a player's ship that is brought back for running dry gets a line on its display: "Tom tank, tillbaka till start" (sv), "Tank empty, back to start" (en), text key `hud.backDry`. The line stays for `dry.noticeSeconds` (4 s), a new client value of the tuning file, and goes if the ship is destroyed in that time.

- **How the picture knows.** `SimEvent.Respawned` comes both after a destruction and for a ship brought back dry. The simulation's only comeback without a destruction is `World.bringBackDry`. So `GameView` takes a `Respawned` for a player's slot, in a team match, whose ship was not destroyed when the picture last saw it, nor in the same update, as a dry return. Nothing in `sim.api` changes.
- **Only in the team modes.** A racer brought back dry goes to a pad or a start, and a player in the Waves to a start. Neither was asked about, and neither gets the line.
- **The value.** `dry.noticeSeconds` is a client value in tuning format 9, W9's one version: one more line in `TuningV8ToV9`'s table (4 for a version 8 file), in `assets/data/tuning.json` and in the client's test tuning. `ClientTuning` refuses 0 or less. The name avoids the prefix `hud.`, which the text-key test reads as a text.

**Test.** `BroughtBackDryShownTest` (`client-core`; it marks no requirement, since none names the line):

- `aShipBroughtBackForRunningDryIsToldWhyForAFewSeconds`: in Strid in open space a Fighter burns its tank and drifts dry until it is brought back. The line is not shown before that. It is shown when the ship is back at its start, still a moment before `dry.noticeSeconds`, and gone just after. Before the change it failed: "told when it happens".
- `aShipDestroyedAndBackIsNotToldItRanDry`: a ship destroyed by a blast and back after the respawn delay never gets the line.

**Fault planted:** the line on every comeback, destroyed or not. It is caught by `aShipDestroyedAndBackIsNotToldItRanDry` (frame 119).

**Not verified:** whether a player sees and understands the line in play, and whether 4 s is long enough. Those are the play test's.

## Addendum, 2026-12-11, later: `Respawned`'s Javadoc names the dry return (the W9 gate's architecture review, round 2, D2)

The architecture review's second round (`scratchpad/w9-reports/arkitektur-grind-runda-2.md`, not in the repository) found that `SimEvent.Respawned`'s Javadoc said "A destroyed ship came back". Since this note's rule (W8), `World.bringBackDry` brings a ship that was not destroyed back through `Respawns.comeBack`, which tells the same event. `GameView` reads exactly that case as a dry return (the addendum above). The event is frozen (`0055`, `0098`), and its Javadoc is the contract a reader codes against, W10's network client among them. That reader could not have learned the case without reading `World`.

**What was done.** Only the Javadoc changes; the event's shape and when it is told are unchanged. It now says:
- a ship came back, at rest, with everything full and protected for a while;
- either after it was destroyed (FX_R02.10), or without being destroyed, when brought back for running dry: a racer landed dry, a player stranded dry in the Waves, or a ship of a team match landed dry or flying dry too long;
- a reader that must tell the two apart looks for the ship's `Destroyed` before it, and a dry return has none.

`docs/arkitektur/granssnitt.md`'s `SimEvent` row says the same.

**Test.** No new test: the contract the Javadoc now states is already shown by `StrandedInTeamModesTest.inEveryTeamModeAShipDriftingOnAnEmptyTankComesBackAfterTheDryTimeAndLeavesWhatItCarried`. In every team mode it finds the ship's `Respawned` with no `Destroyed` among the events. The race and the Waves have their own tests in `BroughtBackDryTest`. The review's second rule (that no other path tells `Respawned` for a living ship) is not built. The only call to `Respawns.comeBack` outside the respawn delay is `World.bringBackDry`, which can be checked by reading `World`.

**For W10.** If a later comeback without a destruction is added (a wormhole, a ship placed by a mission), `GameView`'s reading would show "Tom tank" for it. A cause on the event would need a decision on the frozen shape. That is left to W10's freeze note, as the review suggests.
