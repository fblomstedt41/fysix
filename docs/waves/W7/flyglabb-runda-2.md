# Flight-lab judge's report, W7 gate, round 2

Date: 2026-12-04. Commit reviewed: `0559eb2` (the tip of branch `w7`), in a worktree of its own. Machine: Apple M1, macOS. Other runs shared the machine (load average 12–21).
Written by the review agent `flyglabb-domare`, in English at the customer's request. A narrow round: what changed in the simulation and in the missions' data since round 1 (`docs/waves/W7/flyglabb.md`, at `eead394`). I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository, and it is not committed.

**Outcome: 0 Obstacles (Hinder), 0 Defects (Brist), 4 new Notes (Notering). B1 is fixed. B2 is fixed in the simulation; one of its consequences in Kometen remains (N12).**

## Summary

What holds:
- **The lab passes 65 of 65 requirements and 6 of 6 guide values, the same in two runs.** Against my round 1 run, the only rows that moved are the state sum and the three step times. The five plots are byte for byte the same.
- **All eleven mission classes pass (56 tests), and every script still wins its mission with three stars.**
- **B1 is fixed.** The same probe as in round 1, a frame of engine whenever landed for a minute on Kometen's comet: 790 landings, 0 stunts (round 1: 790 and 790).
- **Farming it the other way is not worth it.** Out of the comet's near zone and down again, as fast as a machine pilot of mine could: 7–8 landings a minute, 700–800 points. A lap in Samlaren's orbit gives 811 points a minute with the engine off.
- **B2 is fixed in the simulation.** In 480 losses spread over two laps of the comet, the probe was never put back inside the comet (round 1: up to 88.9 e inside). While the comet lies over the place it waits, at most 1.18 s.
- **The put-back cannot wait for ever on a shipped level.** A body that stands still over a home is refused by the level's check. A put-back waits for ever only for a body whose orbit a mission event has stopped over the home, which no shipped mission does.
- **A damaging zone takes damage in exact proportion to the time inside**, at every speed from 50 to 1 500 e/s.
- **Bogseringen's numbers are the builder's**: 8.27 e/s² where the script hooks the wreck, 50.9 e/s² in tow, at most 9.74 while towing; 0 in the whole yard.
- **The same run gives the same state**: the lab twice, the 11 missions twice in one process and in two processes.

What I want the coordinator to see:
- **N12. Kometen's probe, put back just behind the comet, is dragged off by the comet's pull.** A probe lost in about 2.0 s of the comet's 60 s lap comes back in the comet's wake, is pulled along to 10–37 e/s, and drifts for 69–88 s or misses the next pass, while the text says "Kometen tar upp den på nästa varv". This is the outcome round 1's B2 named, now by gravity and not by being put inside the comet.
- **N14. Rivningen's wave now throws the fleeing ship out of the field**, and a clean run does not need the afterburner (ADR `0077`'s question 7 says it does).
- **N5 of round 1 stands.** A wall 40 e thick takes nothing from a pressure wave: push and damage behind it equal those in the open to every digit I printed. Still the customer's question (ADR `0076`, question 7).

I cannot see, hear or feel the game. Whether a landing on the comet feels worth 100 points, whether the flight from Rivningen's wave is fair by hand, and how the new zones look are for the play test.

## 1. How the review was done

| What | How |
|---|---|
| The lab | `./gradlew labb` in the worktree, then once more with `--rerun-tasks`. `matvarden.csv` and the five SVGs compared with my round 1 run's (kept in my scratchpad) |
| Tests | `./gradlew :client-core:test` for the eleven mission classes, `ShippedMissionsTest` and `ShippedMissionChaosTest` (its quick seeds); `:sim:test` for `AerobaticsTest`, `ResetTest`, `DeterminismTest`; `:session:test`; `:ai:test` for `MatchDeterminismTest` |
| My own probes | Fourteen small programs and round 1's mission log, compiled outside the repository against the worktree's built classes and reading its shipped data (in my scratchpad, `fj7r2/`). Raw probes use only the public `Simulation` API with the shipped tuning, fighter, rules and weapons. Mission probes use the builder's `MissionRun.Match` and scripts, unchanged. Where a probe changes a value it does so in a copy in memory, and the row says so |
| Read | The diff `eead394..0559eb2` of `sim/src/main` (`Feats`, `Resets`, a comment in `Walls`, one line of `World`); `Landing`, `Waves`, `Explosions`, `Zones`, `World.hurtInZones`, `LevelRules.placement`, the orbit action in `Mission`; ADR `0077` whole; the addenda of 2026-12-03 in `0067`, `0068`, `0070`, `0073`, `0075`, `0076`; the eleven missions' levels |
| Not done | `quick`, `check`, `perf`, the soak and the slow chaos run. I did not open the game or the editor. Nothing was flown under Klassisk. Round 1's probes of the tether and the doors were not run again: their code is unchanged (the diff above) |

"Run" means I ran it myself. "Read" means I read it in the code or a file. "Computed" means I worked it out by hand.

## 2. The lab and the tests (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 65 of 65 requirements, 6 of 6 guide values, in two runs | – | – |
| Rows of `matvarden.csv` against round 1 | 147 rows; 143 identical; the other four are the state sum and three step times | only the state sum, since `Feats` has new state in it | none |
| The five plots | byte for byte round 1's | the same | none |
| State sum, scripted flight, 120 s | `0xdf4c60a1d3324f77` in both runs (round 1: `0x175966add711e377`) | the same in every run | none |
| Turn at half / full escape speed; gain past the moon; still body; cannon hit; ten-minute orbit; pull | all as in round 1 to the last digit (80.05° / 38.00°; 66.17 e/s; under 10⁻⁶ e/s; 2.22 e/s; 599.5–600.5 e; within) | chapter 21 | unchanged |
| Step time, mean | 1.40 ms in the first run, with the machine's load average at 21 (longest step 34 ms); 0.84 ms in the second (longest 4.6 ms). Round 1: 0.71–1.15 ms | FX_R19.02: at most 4 ms | within; the first run shows the machine's load, not the code |
| The eleven mission classes | 56 tests, 0 failed | – | – |
| `ShippedMissionsTest`, `ShippedMissionChaosTest` | 5 and 2 tests, 0 failed | – | – |
| `AerobaticsTest`, `ResetTest` | 11 and 10 tests, 0 failed | – | – |
| The three reference sums | `DeterminismTest` (3), `MatchDeterminismTest` (2) and `session`'s `ReplayTest` (15) pass. I read `0xe647ccfbd394ee05` in `DeterminismTest.java:104` and `d1114fd9596a463d` in `flight.replay:127` | as the coordinator gave them | none |
| The 11 missions with their scripts, twice in one process, then in a second process | every one won with three stars; the same sum each time; the per-frame logs byte for byte the same between the processes | the same | none |

## 3. B1, a landing on a moving body (run)

The comet's near zone ends 270 e from its centre: three radii of 90 e, 180 e above its ground. A landed Fighter's centre is 96 e from the centre, so leaving the zone is a climb of 174 e. It is not a hop of a few e.

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Kometen, the script's own landing | 1 landing, 1 stunt | 1 | none |
| Sitting still 30 s | 0 more landings, 0 more stunts | 0 | none |
| **One frame of engine whenever landed, 60 s** | **790 landings, 0 stunts; highest hop 1.2 e; 13 fuel** | 0 stunts (round 1: 790) | **none: fixed** |
| Out of the near zone and down again, 60 s, a machine pilot with "point there" steering, a turn at the top, twelve settings | 4–8 landings and as many stunts; the best 8, one each 7 s; 28 fuel; no damage in ten of the twelve | – | 800 points a minute at the most |
| The same with the nose kept up all the way (no turn) | 0 landings in 60 s in four settings: the comet turns away under the ship, which never comes down | – | – |
| A moon of radius 170 / 90 / 40 e in a slow orbit, the same pilot, 60 s | 6 / 8 / 12 landings and stunts; tapping: 0 stunts | – | – |
| A moon of radius 20 / 10 / 3.5 e | 16–17 / 23–24 / 24 landings and stunts; leaving is a hop of 34 / 14 / 1 e | – | N13 |
| A moon of radius 2 e (pulling 80 e/s²) | tapping 30 s: 52 landings, 52 stunts | one | N13 |

- **Against a sling's 100 points:** 7–8 landings a minute on the comet is 700–800 points. A pilot cannot do better than about 15 a minute on the comet (computed: 174 e out and 174 e back at the engine's 165 e/s², with two half turns at 300° a second, is a little over 4 s).
- **Against the other stunts:** Samlaren's orbit gives a lap of 200 points each 14.8 s with the engine off (round 1, run): 811 points a minute. So a moving landing farmed as hard as a machine can is worth about what an orbit is worth for doing nothing.
- **Is it reasonable?** As physics, yes: each stunt now costs a real take-off, a climb out of the zone, and a landing at under 60 e/s within 20° of upright on a body going 157 e/s. Whether 100 points is the right worth is ADR `0070`'s question 6, the customer's.
- **Every `Landed` is still told** (790 of them), and a mission event on the trigger "landed" that happens every time is set off by each. ADR `0067`'s addendum of 2026-12-03 says so and a test pins it. No shipped mission has that trigger (searched).
- **The new state is in the state sum** (`Feats.java:202`, read).

## 4. B2, an object put back while a body lies over its place (run)

**The probe of round 1 again, wider.** Kometen as shipped; the probe blown off the comet at 480 moments a quarter second apart over two laps, so that it leaves the field and is put back at its home at different moments of the comet's lap.

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Losses with the comet's centre within 98 e of the home | 8 of 480 | – | – |
| Probe inside the comet after a put-back | 0 steps in 480 runs (round 1: up to 88.9 e inside) | 0 | **none: fixed** |
| When it comes back, comet over the home | when the comet has passed: at t = 61.333 s whenever it was lost between 60.16 and 61.28 s; the longest wait 1.18 s | "waits until it has passed" (ADR `0068`, addendum) | none |
| Where it comes back | at its home, at rest, 1.43 e behind the comet's surface | at its home | none, but see N12 |
| Lost at any other moment (388 losses up to 100 s) | back in the next step; 385 ride the comet again 6–9 s after its next pass of the home | "tar upp den på nästa varv" | 3 do not: N12 |
| `Crushed` told | 0 | 0 | none |

**Can the put-back wait for ever?**

| Case | Measured | Verdict |
|---|---|---|
| A body that stands still over a cargo's home | The level's check refuses it: `cargo[c]: inside the body 'klot'`; 1 e clear of the body it says nothing | Cannot be built |
| Kometen with an event, added in a copy, that stops the comet's orbit at 60.7 s, the comet's centre 0.1 e from the home, the probe lost at 60.575 s | Not put back in the 118 s to the end of the run | Waits as long as the orbit stands still |
| The same with the orbit started again at 100 s | Put back at 100.633 s, the comet's centre 99.4 e from the home | Comes back when the body has passed |
| Kometen's level with the probe made to break (fragility 5 and 50, in a copy), no clock, 600 s | Lost 15 times and put back 15 times; the longest out of the world 1.26 s; never inside the comet. Each lap the comet breaks it twice: once as it comes, and once more 0.1 s after it was put back 14.6 e ahead of the comet | No wait for ever; a level whose builder puts something breakable in a body's path loses it twice a lap |

- **Shipped levels with a home inside a body's path:** one, Kometen's probe (worked out from the 23 level files: the home is exactly on the comet's orbit, 1 500 e from its centre). The other homes (Bogseringen's wreck, Budet's box, Bärgning's three capsules) lie 2 150 e or more from a body that stands still.
- **No shipped mission stops or starts an orbit** (searched: none of the eleven files has the action).
- **A ship parked on a home** makes the put-back wait as before; that is unchanged since round 1.

## 5. The new zones as physics

### A damaging zone (run; my own level, a zone of sixteen corners 260 e from its middle, as Krökta skott's)

The ship was brought to its speed outside the zone with the caps raised by `SetTuning`, and coasted through.

| Zone | Speed | Steps inside | Damage | Damage ÷ time inside | By chord and speed |
|---|---|---|---|---|---|
| 60 a second | 450 / 900 / 1 500 e/s | 139 / 69 / 41 | 69.5 / 34.5 / 20.5 | 60.00 a second | 69.3 / 34.7 / 20.8 |
| 100 a second, through the middle | 450 / 900 / 1 500 e/s | 139 / 69 / 41 | 115.8 / 57.5 / 34.2 | 100.00 a second | 115.6 / 57.8 / 34.7 |
| 100 a second, 120.5 e off the middle | 450 / 900 / 1 500 e/s | 120 / 61 / 36 | 100.0 / 50.8 / 30.0 | 100.00 a second | 102.4 / 51.2 / 30.7 |
| 60 and 100 a second | 51 and 151 e/s | 300 and 181 | 150: the ship is lost after 2.50 s and 1.51 s | – | – |
| 3 000 a second | 51 / 151 / 450 / 900 / 1 501 e/s | 6 at every speed | 150: lost after 0.05 s, 2.5 / 7.5 / 22.5 / 45 / 75 e into the zone | – | – |

- **Damage is the zone's rate times the time inside**, to the last digit, at every speed. It is taken once each simulation step of 1/120 s at the ship's centre (`World.java:502–516`, read), so the frame rate cannot change it. The grain is one step: 0.5 points at 60 a second, 25 points at 3 000.
- **Nothing gets through Krökta skott's zone.** A Fighter's hull and shield are 150; at 3 000 a second that is six steps at any speed. At the hard cap of 1 500 e/s the ship is lost 75 e into a zone 260 e deep. To reach the turret in six steps would take 5 200 e/s (computed).
- **A belt of Budet's kind** (100 a second, 1 000 e wide) is survived only above 667 e/s (computed from the measured rate). The engine's cap is 450.
- **A zone hurts ships only** (read: `hurtInZones` walks the ships). Shots, shrapnel, cargo and loose objects pass unhurt.

### Krökta skott as shipped (run)

A ship flown over the planet's rim and then straight at the turret, every life: six rim heights from 165 to 300 e, above and below, with the engine on or off past the rim. 24 runs.

| Point | Measured |
|---|---|
| Won | 0 of 24 |
| The turret destroyed | 0 of 24 |
| Ships lost | 72: 48 to the zone, 12 to the turret's shots, 6 on the planet, 6 on the field's wall |
| Where the zone took them | 228–258 e from the turret (the zone's edge is 255–260 e out), at 410–655 e/s |
| Shrapnel | 13 pieces a wreck, at the wreck's velocity and 300 e/s more in 13 fixed directions (`Explosions.java:129`, read). They fly on through the zone. By my count at most 4 pieces of a run's three wrecks ended at the turret |
| Eight of those lines with 40 lives and a clock of 900 s, in a copy | On three lines the turret (hull 60) was destroyed by the seventh wreck and on one by the ninth; on the other four it stood after 40 |

The wreck behaves as a wreck does anywhere: the zone takes the ship, not what the ship throws. See N15 for the number.

**The grounds of Svartklotet, Smygklotet and Jätten** (60 a second): the builder's tests fly them and pass (`KroktaSkottTest`, `ShippedMissionsTest`, run). A ship at rest there is lost after 2.5 s (computed from the rate measured above). I did not fly them myself.

### Rivningen's reactor at 16 000 (run)

By the tuning a container's wave reaches 0.5 e for each unit of strength: 8 000 e, more than the field's diagonal. It hurts within a quarter of that, 2 000 e.

**A blast of 16 000 between two ships at the same distance, one behind a wall 40 e thick and 5 000 e long** (my own level):

| Distance | Behind the wall: push, damage | In the open: push, damage | By the tuning |
|---|---|---|---|
| 400, 820, 1 000, 1 062 e | lost | lost | damage 256, 189, 160, 150.1 of a hull and shield of 150 |
| 1 100 e | 1 061.5 e/s, 144.0 | 1 061.5 e/s, 144.0 | 1 061.5, 144.0 |
| 1 365 e | 1 020.8 e/s, 101.6 | 1 020.8 e/s, 101.6 | 1 020.8, 101.6 |
| 1 500 e | 1 000.0 e/s, 80.0 | 1 000.0 e/s, 80.0 | 1 000.0, 80.0 |
| 2 000 e | 923.1 e/s, 0 | 923.1 e/s, 0 | 923.1, 0 |
| 3 100 e | 753.8 e/s, 0 | 753.8 e/s, 0 | 753.8, 0 |
| 4 750 e | 500.0 e/s, 0 | 500.0 e/s, 0 | 500.0, 0 |

- **The wall takes nothing.** Push, damage and arrival time are the same behind it as in the open. Round 1's N5 stands as it was.
- **The wave destroys a Fighter within 1 062 e**, as ADR `0077` says ("some 1 060 e").

**The mission, with the builder's script and three pilots of mine that take over in the frame the bomb is let go:**

| Pilot | Where the ship was when the reactor went | Where the wave met it | What it did | Outcome |
|---|---|---|---|---|
| The script (afterburner) | 1 365 e away | 3 097 e away, 3.9 s later | velocity changed by 809 e/s, to 1 258 e/s; no damage; 646 e beyond the field's edge and still outside when the mission was won | won, three stars, 39.4 fuel |
| Engine alone, due west | 1 128 e | 2 492 e | changed by 892 e/s, to 1 342 e/s; no damage; 644 e beyond the edge | won, three stars, 17.7 fuel |
| Engine alone, due north | 843 e | 1 391 e | changed by 1 068 e/s, to 1 476 e/s; damage 99; 847 e beyond the edge and back 2.4 s later | won, one star |
| Staying | 835 e | 851 e | lost | lost |

- The barrels and the reactor went off 26, 33 and 34 steps after one another, as in round 1 (travel times 27, 33, 33).
- The six seconds of the last goal are just enough: the front needs 5.94 s to the field's farthest corner, 4 754 e from the reactor (computed; the row for 4 750 e above was run).
- See N14.

## 6. Bogseringen with falloff 1.5 (run)

| Point | Measured | The builder's number | Deviation |
|---|---|---|---|
| The script | won, three stars, 32.6 s, 15.9 fuel | 32.5 s, 15.8 | none |
| Pull on the wreck where the script hooks it (14.9 s, 1 685 e from the centre) | 8.27 e/s² | 8.24 | 0.4 %, the frame I sampled |
| The engine with the wreck of 30 in tow (ship's mass 13.22) | 50.90 e/s² | 50.8 | none |
| The pull at the hook, and the most while towing | 16.2 % and 19.1 % of that (the most: 9.74 e/s²) | 16 to 19 % (9.71) | none |
| Where the wreck starts, 2 150 e out | 3.05 e/s² | "about 3" | none |
| Where the tow cannot hold | within 501 e of the centre | "about 500 e" | none |
| **The pull in the yard** | **0 everywhere in it.** The yard's nearest edge is 2 700 e from the planet's centre; the range ends at 2 400 e, 300 e east of the yard | – | – |
| The curve | 110 at the ground and never more; 71.4 at 400 e, 25.3 at 800 e, 9.84 at 1 500 e, each 110·(300/r)^1.5 to three decimals; 5.92 at 2 000 e (the plain power gives 6.39: the fade to the range's end has begun); 0.58 at 2 300 e; 0 at 2 399 e and beyond | FX_R04.07, FX_R04.08 | within |
| Largest jump between samples a quarter e apart | 0.14 e/s² | continuous | none |
| Peak tension in the script's run | 0.39 of the limit | – | – |

## 7. Round 1's findings, one by one

| Finding | State | Where |
|---|---|---|
| **B1** a landing on a moving body at every touch-down | **Fixed** | Section 3; ADR `0070`, addendum; `AerobaticsTest` |
| **B2** a cargo put back without looking at bodies | **Fixed in the simulation.** Its consequence in Kometen remains in part | Section 4; ADR `0068`, addendum; `ResetTest`; N12 |
| **N1** Slungan's speed is the cap's rule, not the moon's motion | **Fixed in the texts** | ADR `0077` ("Slungan's texts and the moon's motion"); read in `slungan.json` (briefing, summary) and `manporten.json` (description) |
| **N2** a sling and a near pass are geometry | **A question for the customer** | ADR `0070`, question 6, and its addendum's "Not decided here" |
| **N3** a lap is counted round the body, whoever moves | **Recorded as not decided; not asked as a question** | ADR `0070`, addendum of 2026-12-03, last line. Question 6 does not speak of laps |
| **N4** Krökta skott gives no curved-shot stunt | **A question for the customer** | ADR `0077`, question 12 |
| **N5** pressure waves pass through walls | **A question for the customer, still open**; measured again in section 5 | ADR `0076`, question 7 |
| **N6** a ship 0.5 e beside an opening door lands five times more | **Open.** Not recorded; `Doors` is unchanged; not run again | – |
| **N7** the rope goes through doors and bodies; only walls are written down | **Open.** ADR `0068` still names walls only | – |
| **N8** what a destroyed ship leaves (the tether in the view for a step; the cargo at rest on the star) | **Open.** Not recorded | – |
| **N9** a ship that stops is rammed by its own cargo | **Open.** Not in the play test's protocol | – |
| **N10** Samlaren's ship gets a sling bonus for leaving an orbit | **Open.** Not recorded; as built in W2 | – |
| **N11** the lab measures the tether and nothing else of W7 | **Open.** The lab has the same rows as in round 1. B1 and B2 are held by tests now, not by a lab row | – |

None of the open notes is more than a note. N6 to N10 each want one sentence in a decision note, or the customer's word.

## 8. New notes (Notering)

### N12. Kometen's probe, put back just behind the comet, is dragged off by the comet's pull

**What (run).** A finer scan of the moments round the comet's pass of the home, 60 s into the mission:

| The probe is lost at | Put back | What then |
|---|---|---|
| up to 60.03 s (the comet coming, its surface 7 e or more from the home) | in the next step, ahead of the comet | taken up at once; riding by 66 s |
| 60.16–61.28 s (the comet over the home) | at 61.333 s, 1.4 e behind the comet's surface | pulled along to 37.0 e/s; drifts out of the field at 130.1 s, 68.7 s later; put back again; the comet's next pass of the home is at 180 s, the mission's clock |
| 61.44 s | in the next step, 20 e behind the comet | 28.7 e/s; out of the field at 149.8 s |
| 61.6–61.9 s | 47–96 e behind | 13–21 e/s; not taken up at the comet's next pass: not riding when the run ended at 178 s |
| 62.1 s | 123 e behind | 9.9 e/s; out of the field at 147.3 s |
| from 62.3 s | 150 e or more behind | under 8 e/s; riding again at the next pass, by 129 s |

**Where.** `Resets.java:140–148`: the place is clear as soon as the body no longer touches it. The comet pulls 80 e/s² at its ground and reaches 500 e (`kometbanan.json`). The text is `kometen.json:27`.

**Why it matters.**
- For about 2.0 s of each 60 s lap, a probe that is lost does not do what the mission tells the player: "Sonden kom bort och ligger åter i kometens bana. Kometen tar upp den på nästa varv."
- Round 1's B2 gave this as one reason it mattered ("drifted for 68 s"). The fix took away the cause I named, the probe inside the comet. The drift was the pull's doing all along: 37.0 e/s now, 38.7 then.
- In the 1.2 s the comet covers the home, the outcome is now always the drift. In round 1 it was two runs of four.
- It is no lock: the probe is in the world and can be hooked while it drifts (not flown). It is rare: a probe has to be lost at all, and in that window.
- Nothing here breaks a requirement. An object put back at rest inside a passing body's pull is pulled, as it should be.

**Why a note and not a defect.** The simulation does what ADR `0068` decides, and the physics is right. What is wrong is a sentence in one mission in a rare case.

**What would change it.** Any one of: the text says only that the probe lies in the comet's path again; or the home is moved off the path and the level's description with it; or a put-back also waits while the place lies within a moving body's range. The last is a new rule and the customer's to want.

### N13. A body smaller than half the ship: every landing is a stunt again; and small bodies are cheap to leave

**What (run).**
- A moon of radius 2 e in orbit: tapping for 30 s gave 52 landings and 52 stunts. The near zone ends 6 e from its centre and a landed Fighter's centre is 8 e from it, so the ship is "out of the zone" while it stands (`Feats.java:114` and `:135`). This holds for any body of radius under half the ship's (3 e for the Fighter).
- `Simulations.check` said nothing of a level with a body of radius 2. I found no lower limit on a body's radius (read; I may have missed one).
- For a moon of radius 3.5 e, a hop of 1 e leaves the zone; for 10 e, 14 e; for 20 e, 34 e. The machine pilot made 16–24 landings a minute on these: 1 600–2 400 points.

**Why it matters.** Little today. The smallest shipped body in orbit has radius 90 (Kometen's comet and Tvillingarna's moon). A builder's level can have a pebble in orbit. It matters the day points unlock something (FX_R13.12, W9).

**What would change it.** Judge "has left the body" by a height above the ground (say three radii or some tens of e, whichever is more), or let the level's check ask a body to be larger than a ship.

### N14. Rivningen: the wave throws the fleeing ship out of the field, and a clean run does not need the afterburner

**What (run; the table in section 5).**
- At 16 000 the wave reaches 8 000 e. Where the script has fled to, 3 097 e out, it adds 809 e/s to the ship. At 9 000 the same place got 230 e/s (computed: the reach was 4 500 e).
- The script's ship is at 1 258 e/s and 646 e beyond the field's soft edge when the mission is won.
- A pilot who turns due west in the frame the bomb is let go, with the engine alone, is 2 492 e out when the wave comes: no damage, three stars, 17.7 fuel against the script's 39.4.
- ADR `0077` says of the same thing: "flown with the engine alone, as before, it was caught by the stronger wave and took 69 points of damage", and its question 7 says "a clean flight needs the afterburner". That holds for the old script's flight, not for the engine as such.

**Why it matters.** The customer is asked question 7 on a premise my run does not bear out. The briefing tells the player to use the afterburner; a player who does not, and flies west at once, does as well on less fuel. Whether a push of 800–1 070 e/s on a ship that got away feels right is for the play test.

### N15. Krökta skott: a wreck's shrapnel can take more of the turret than ADR `0077` measured

**What (run).** With the mission's lives raised to 40 and its clock to 900 s in a copy, on three of my eight lines over the rim the turret's 60 points were gone at the seventh wreck, and on a fourth at the ninth. On the three that is 8.6–10 points a wreck, 26–30 in three. ADR `0077` gives "at most 18 of the turret's 60 points in three wrecks" on the builder's lines, and its test asks that the hull stays above half (30).

**How sure.** The view does not give a turret's hull, so I counted wrecks to its destruction; I did not read the hull after three. The shrapnel's directions are fixed in the world, not turned with the ship, so the number depends on the line flown.

**Why it matters.** Not for winning: three lives are three wrecks and the third ends the mission; in my 24 runs as shipped the turret always stood. It matters for the test's margin, and for ADR `0077`'s question 3, where the customer should have the larger number: two wrecks can take about a third of the turret before the third life fires a shot.

## 9. Not checked

- How any of it looks, sounds or feels: the zones' outlines, the board's texts, the push of the wave.
- Anything under Klassisk.
- The grounds of Smygklotet and Jätten by my own flight (the builder's tests fly them).
- Budet's belts in the mission itself; I measured the rate in my own zone and computed the rest.
- A person's rate of landing on the comet. My pilot is a machine with "point there" steering and a decision every frame.
- Whether a drifting probe in N12 is easily hooked.
- The slow chaos run, `quick`, `check`, `perf` and the soak.
- Round 1's probes of the tether, the doors and the energy of orbits: their code is unchanged.

## 10. The gate

**No Obstacle and no Defect.** Both defects of round 1 are fixed as their decision notes say, each held by tests that I ran. Nothing I ran contradicts a requirement of the physics, locks a match or gains energy, and the same run gives the same state.

**For the coordinator to carry to the customer or the mission's builder:**
- N12: one sentence of Kometen's is untrue for two seconds of each minute.
- N14: question 7 of ADR `0077` should be asked with the engine-alone run beside it.
- N5 (round 1): waves through walls is still unanswered, and Rivningen still rests on it.
- N3, N6, N7, N8, N9 and N10 of round 1 are neither fixed nor written down as questions.
