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
