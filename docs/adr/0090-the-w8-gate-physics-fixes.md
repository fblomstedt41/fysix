# 0090 The W8 gate's physics fixes

**Status:** being written, 2026-12-10, wave W8. Written in English at the customer's request. Changes no `api` package. Adds one name to tuning format 8 (`mode.dryTime`, below); the version stays 8, which is still open in W8 (`0083`).

## Context

At W8's gate the flight-lab judge (`flyglabb-domare`, report of 2026-12-10 on `a67ae68`) found one Obstacle (H1), one Defect (B1) and eight notes (N1–N8). This round fixes H1 and B1 and three of the notes (N5, N6, N8). The other notes go to the play test as questions (last section). For each fix: the test was written first and seen to fail on the code as it was; the code was then changed until it passed. A fault planted afterwards was planted alone, its file put back with `git checkout`, and `git status` was clean after each.

## B1. The shield pulse inside a zone that forbids firing (Defect)

**What the judge found.** Inside a zone that forbids firing, the cannon and the laser fire nothing, but the shield pulse went: the judge's probe pushed a ship 30 e away to 46.9 e/s and hurt it by 2.25. `Abilities.pulse` asked only `rules.weapons`; `Combat.fire` also asks the zone. Bastionerna, a shipped duel level, has four such shelters, which its description calls a place where no one can shoot.

**What was done.** The zone's ban now lives in one place, `Combat.fireForbidden(slot)`, which `Combat.fire` and `Abilities.pulse` both ask. A ship inside a zone that forbids firing sends no pulse: its shield is kept and nothing is pushed or hurt. A pulse sent from outside such a zone still reaches a ship inside it, as a shot fired from outside does; the ban is on the one who fires, where it stands.

**The builder's reading, open to the customer.** Chapter 6 lists the pulse among the weapons, and FX_R07.03.09 names the zone's "eldförbud"; ADR `0080` already withholds the pulse where the rules let no weapon fire. So the pulse is read as a weapon, and the ban holds it too. If the customer wants the pulse allowed in a shelter, it is the one condition in `Abilities.pulse` to take out, and ADR `0080` should then say so.

**Test.** `JumpAndPulseTest.theShieldPulseIsNotSentInsideAZoneThatForbidsFiringAsNoWeaponFiresThere` (FX_R07.03.09): the judge's case, two fighters 30 e apart inside a square zone with the ban; no `ShieldPulsed`, the shield kept, the other not pushed and not hurt. The same zone without the ban lets the pulse go and push the other. Seen to fail on the code before the fix ("no pulse where no weapon fires: expected 0 but was 1"). The judge's probe (`NoFire`) after the fix: the pulse inside the shelter, 0 `ShieldPulsed`, the other ship not hurt and at rest.

## H1. Ships in the team modes run dry and stay stranded (Obstacle)

**What the judge found.** None of the five team levels has a pad or a pickup, lives are endless, and both rule sets burn fuel. A ship that sat landed on an empty tank came back only in a race or the Waves (`World.java`, the stranded rule of `0056` and W6's level review, H1). In 10-minute Samlarkamp matches 47 of 48 medium bots ran dry 156–375 s in, and in 8 of 9 matches the last point came at 212–291 s.

**The builder's choice.** The rule that brings back a ship stranded on an empty tank, as races and the Waves have it, is extended to every team mode, in the simulation, so that it holds on any level a player builds too. Measured with the rule alone (landed dry for `respawn.delay`, 2 s), the score moved to the end of every Samlarkamp match, but a ship that ran dry in flight hardly ever landed. One Fighter flew dry for 376 s of a 10-minute match on Vågskålen (seed 11), others up to 95–134 s on Månkarusellen. A probe of Vågskålen (`DryFlight`, every 20 s of a dry flight) found the dry ships crossing the field at 50–150 e/s, mostly where the pull is 0 or a few e/s², too fast to land where they met a wall. A person there could not land either (reasoned, not flown): with no engine and next to no pull, nothing turns the course. So the rule has a second half in the team modes, the counterpart of the race's lost rule:

- **Landed dry:** a ship that has sat landed on an empty tank for `respawn.delay` (2 s) comes back, as in a race and the Waves.
- **Flying dry:** a ship that has had an empty tank for `mode.dryTime` (10 s), landed or not, comes back too. The longer time leaves a ship gliding dry the chance to reach its base with what it carries, or a pad on a level that has one; a pad fills the tank and ends the count.
- **What it carries** (the flag, crystals) it leaves where it was, with its velocity, as a loose object (`ObjectDropped`), as a destroyed carrier drops it. Without that, coming back would carry the enemy's flag or the crystals home for free. A tether is not let go by the rule: the rope stretches from the place it comes back to, and breaks if that is beyond its limit, as any rope does.
- It **comes back** as a destroyed ship does, at a free start point of its team, at rest, with everything full and the protection of a ship that came back (`Respawns.comeBack`); it is not destroyed, loses nothing and gives no one a point.

**New tuning value.** `mode.dryTime` (10 s), a team-mode value: like `mode.reach` and `collect.carry` it is summed in a match's state only in a team mode, so no reference sum of any other match moves. Tuning format 8 gains the name; the migration from 7 (`TuningV7ToV8`) gives it 10, and the version 7 sample (`format/src/test/resources/data/v7/tuning.json`) now migrates to the shipped file with it (`TeamFormatTest`). `granssnitt.md` says version 8 has 118 names; the simulation uses 77 of them (`SimApiContractTest`), and the test tunings of `sim`, `session` and `client-core` have it. The 10 s is the builder's: a little less than the 12 s the race gives a lost racer (`race.lostTime`), and five times a destroyed ship's wait.

**The customer's question.** The judge named two other ways out; they are not built:
1. `"fuel": "unlimited"` on the five team levels (FX_R03.09 allows it). The fuel would then not matter in the team modes at all, and the afterburner's cost would be gone there. A player's own level with fuel would still strand ships.
2. A pad at each base. It keeps fuel as a resource and gives a reason to fly home, but each team level would change and need the level review again, and a player's own level without pads would still strand ships.
The rule built here holds on every level and changes no level. Either alternative can be added on top of it. **Does the customer want one of them as well, or instead?** And is a ship that runs dry in Håll zonen, landed in the zone, rightly taken out of the zone after 2 s? (It cannot lift off; it would hold the zone for its team as long as it sat there.)

**Tests.** `StrandedInTeamModesTest` (FX_R09.01.05–.09, one for each mode: as the Waves' rule is held under FX_R09.01.04, a mode that strands a ship for good does not play to its time):
- `inEveryTeamModeAShipLandedWithAnEmptyTankComesBackAndLeavesWhatItCarriedWhereItSat`: in each of the five modes a Fighter takes team 1's flag or a crystal where the mode has them, burns its tank in a short hop and lands. 2 s later it comes back at the next free start point of its team (in its own base, by its own flag), not destroyed, fuelled; nothing scores; what it carried was dropped where it sat and lies there.
- `inEveryTeamModeAShipDriftingOnAnEmptyTankComesBackAfterTheDryTimeAndLeavesWhatItCarried`: the same with no pull: the ship drifts up and never lands. Half a second short of `mode.dryTime` it still drifts; within a second more it has come back, not destroyed, nothing scored, and what it carried drifts on with the ship's velocity.

Seen to fail on the code before the rule ("battle: never came back"). Faults planted after, each alone:

| Fault | Where | Result |
|---|---|---|
| The rule off in every team mode | `TeamPlay.stillDry` returns false | caught ("battle: never came back") |
| The rule off in Håll zonen only | the same, for `hold` | caught ("hold: never came back") |
| Nothing dropped: the carrier comes back with what it carries | `drop` not called | caught ("flag: nothing scored by coming back"): the flag was carried home and scored |
| Only a ship landed dry comes back | the flying half left out | caught by the drifting test ("battle: never came back") |
| A flying dry ship given `respawn.delay` instead of `mode.dryTime` | `TeamPlay.stillDry` | caught ("battle: drifting up": it was back at its start point already) |

**Measured, before and after.** The judge's probe `TeamFuel`, compiled against this branch's jars: four medium bots in Fighters, two against two, with the afterburner unless named, the setup's "most points". "Dry" is the time a ship's tank was empty, in all and in its longest spell.

| Level, mode, 10 min | Before (`6840bea`): dry per ship, last point | Landed rule only | After: dry per ship (longest spell), last point |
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
| The 13 level-and-mode pairs, 5 min, seed 23 | Samlarkamp 17–140 s | – | at most 13 s (10 s) |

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

**Test.** `LabTest.theJumpThePulseAndAMotherShipsPullMeasureAsTheirValuesSay` (FX_R06.04.11, FX_R06.04.12, FX_R07.12, FX_R04.18): every requirement row of the scene holds, and there are at least 18. The lab now runs 17 scenes. Faults planted, each alone, in `sim`:

| Fault | Result |
|---|---|
| The jump goes nine tenths of `jump.distance` (`Abilities.jump`) | caught ("Hoppets längd = 108.0") |
| The pulse spares nothing (`Abilities.pulse`) | caught once the scene pulses in flight ("Egna skeppets fartändring av stöten = 55.9", "Egna skeppets förlust av skrov = 8.9") |
| A mother ship's pull does not end at its range (`MotherShips.addPull`) | caught ("Draget vid räckvidden och bortom = 0.686") |

**The lab, before and after.** 98 of 98 requirements and 6 of 6 guide values (80 and 6 before). Every row the gate's copy (`gate8/labb/matvarden.csv`) has is the same in this run but the step times; the five plots are the same byte for byte; the state sum of the scripted flight is the gate's, `0x3109249f7b185a09`.
