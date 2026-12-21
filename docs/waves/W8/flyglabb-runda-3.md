# Flight-lab judge's report, W8 gate, round 3

Date: 2026-12-10. Commit reviewed: `cf3bc71` (branch `w8`, "Merge branch 'w8-balance' into w8"). The review checkout is `scratchpad/w8m`; I read it and changed nothing in it, and I ran no Gradle there.
Written by the review agent `flyglabb-domare`, in English at the customer's request. I changed no code, tests, requirements or data files, and wrote nothing into `docs/waves/`. This file is the only thing I wrote outside my probe folder. My probes, their levels and their output are in the session scratchpad (`r3lab/`). They are compiled against copies of the `sim`, `format` and `ai` jars in the checkout, and read the checkout's shipped data. Rounds 1 and 2 are beside this file (`flyglabb.md`, `flyglabb-runda-2.md`).

Severity: **Obstacle** (*Hinder*: the gate must not be passed), **Defect** (*Brist*: to be fixed in the wave), **Note** (*Notering*).

**Outcome: no Obstacle and no Defect.**
- Round 2's Defect B2 is closed, and so is N10.
- The four class values of `0093` match what the ADR says about them. They move nothing in the lab, and no mass, acceleration or lift-off changed.
- One new Note, N12: a ship brought back dry still collects its aerobatics. It is the same kind of omission as B2, but it touches only stunt points.

## Summary

| Point | Measured, this round | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 98 of 98 requirements, 6 of 6 guide values | all | none |
| Lab rows against the gate's first copy (`gate8/labb/`) | all 173 old rows identical except the 3 step times; 24 `formagor-w8` rows added; 197 in all | identical | none (see "A count corrected") |
| The five plots | byte for byte the gate's | identical | none |
| State sum, scripted flight, 120 s | `0x3109249f7b185a09`; the two runs differ at 0 of 120 checkpoints | `0x3109249f7b185a09`; 0 | none |
| Turn at half / full escape speed | 80.05° / 38.00° | about 85° / 40° | −5.8 % / −5.0 % (as since W7) |
| Gain past the moving moon | 66.17 e/s | at most 2 × 120 = 240 | within |
| Out minus in past a still body, same distance | 2.9·10⁻⁷ and 1.9·10⁻⁷ e/s | 0 | none |
| The same moon standing still | 9.9·10⁻⁷ e/s | 0 | none |
| The soft cap braking the sling (the 0.1 trap) | 0.0 e/s difference with and without the cap at 250, 400 and 450 e/s | 0 | none |
| Cannon hit on a Fighter at rest | 2.22 e/s | just over 2 | as before |
| Orbit at two surface radii, 10 min | 599.54–600.46 e for 600 (±0.08 %), 0 crashes | within 5 % | within |
| Pull | at most surface gravity (80, 250); 0 at and beyond the range | ≤ surface; 0 at the edge | within |
| Step time, mean / worst 1 % / longest | 0.83 / 1.01 / 2.71 ms | at most 4 ms (FX_R19.02) | within |
| Scout as a match starts, no kit / brake / pulse | 233.7 / 228.7 / 226.3 e/s² (run) | the same as round 2 | none |
| Fighter as a match starts | 169.2 e/s²; narrowest gap 226.3 against 169.2 = 25.2 % (run) | ≥ 25 % (FX_R03.04) | holds, unchanged |
| Lift off Vågskålen, 4 classes × 5 kits × 0–3 crystals | each acceleration the same as round 2 to the decimal (run) | unchanged | none |
| Tether slack held, 4 classes × 2 kits; lifting the ball | Scout 30/10, Fighter 35/10, Bomber 25/5, Defender 10/breaks; lift tension 0.33–0.60 (run) | unchanged | none |
| Same run twice, two processes (4 ten-minute team matches) | 80 of 80 state sums identical | identical | none |
| B2: ship brought back dry, all probes | 0 swept or put down away from its start point (details in section 2) | 0 | none |

## 1. What changed since round 2, and what it touches (read)

Round 2 reviewed `2ef238b`. Between `2ef238b` and `cf3bc71`, the production code of `sim` changed in three files:
- `World.java`: the new `bringBackDry`.
- `Tethers.java`: the new `letGo`.
- `SimEvent.java`: one Javadoc sentence.

The lab changed in one line, the label of N10. The data changed as follows:
- `ships/scout.json`, `bomber.json` and `defender.json`: hull and shield only.
- `bots.json` (format 4, `burstAbove`) and `personalities.json`: bot values, no physics.
- Four mission levels: description text only.

`git diff` shows no change to any hex reference sum in a Java file. `DeterminismTest` still holds `0xf4e9a937045e0a77` and `MatchDeterminismTest` `0x67babce9189b0f90`. I did not rerun those two tests myself; the builders report them passing (`0090`, `0093`).

**Hull and shield do not enter mass (read, and shown by run).**
- `ShipDef.totalMass` is `mass + fuelLeft × fuelMass`.
- `Ships.mass` adds what is carried, the mode's mass and the pickup factor.
- In `sim`, hull and shield are read only for damage, repair, refill, recharge and mission conditions.
- Every mission flies the Fighter (`"ship" : "fighter"` in all mission files). So no mission condition reads the changed classes.
- My `Lift` probe reads the same masses and accelerations as in round 2 for all 80 class, kit and load cases.

## 2. Round 2's findings

### B2. A ship brought back dry swept from where it was to its start point: closed

**The fix (read).** `World.bringBackDry` (`World.java:563–568`) calls `respawns.comeBack`. It then sets `combat.startX/Y` to the new place and calls `tethers.letGo(i)`.
- That is the fix I proposed, plus the tether release.
- All three dry rules go through it: the race, the Waves and the team modes (`World.java:502–506`).
- `letGo` clears what the ship's tether held, its own tow, and any ship towing it. The rest of the tether state is `held` (the button), which is right to keep, and `tension`, which is set again on the next step.

**My round 2 probes, run again on this commit (run):**

| Probe | Round 2 (`2ef238b`) | Round 3 (`cf3bc71`) |
|---|---|---|
| `Sweep shots`: enemy cannon stream across the way home | 17 of 120 returns: a shot absorbed, ship home at 2.47 e/s | **0 of 120**; ship home at 0.000 e/s, shots 6 → 6 |
| `Sweep rock`: asteroid crossing the way home at 60 e/s | 64 returns: ship put down beside the rock 701–716 e from home | **0 of 120**; ship home at rest, rock untouched |
| `BallBack`: Boll, towing the ball away from home, 4 classes × 7 start points | Scout, Fighter, Bomber put down beside the ball 299–454 e from home, still towing | **28 of 28 at their start point, 0.0 e off, 0.00 e/s, rope gone; the ball keeps its own speed (16–44 e/s) and place** |
| `BallBack` with a side pull of 30 | all home; rope broke a step later | all 4 home at rest, rope gone at once; the ball flies on at 326–354 e/s |
| `DryDrop wall`: carrier of 1–3 crystals drifting dry into walls 0.2 and 1 e, Scout and Fighter | 2,560 of 2,560 two- and three-crystal runs hit by their own drop; 18 single | **3,840 runs, 7,680 drops: 0 hit by what they dropped, 0 beyond the wall, 0 put back as lost** |
| `DryBack2`: 21 ten-minute bot matches on scarce fuel (Boll seeds 7, 11, 23; Samlarkamp and Erövra flaggan seeds 7, 11) | 553 returns, 38 odd, of which 3 put down by the ball 811–3,149 e from home | **382 returns (98 landed, 284 flying, fastest 333 e/s): every one ends 0.0 e from its start point.** 10 end it moving at 0.11–2.58 e/s, see below. 0 returned with fuel. 0 drops placed in a wall or body. Least gap between two returns of one ship: 32.1 s |

- **The 10 slow ones are not B2.**
  - I reran three of their matches with the ship's own events printed. In the 2.34 and 2.58 e/s cases the bot fired its cannon in the step it came back: `Fired` at its start point. The speed is the recoil.
  - The other four 2.34 e/s cases have the same value. I take them to be the same recoil (reasoned).
  - The 0.11–0.78 e/s cases show no event of the ship's own. Another ship's exhaust or a wave in the same step would explain them (reasoned, not traced).
  - One more case collided with the bottom edge at its old place, in the step's flight before the return, and came home at 0.00 e/s.
- **The bots changed in between (`0092`).** So the round 3 matches are not the same matches as round 2's. The comparison is of rates, not of matches.
- **Two flags were "reset" 3.9 and 4.1 s after the rule dropped them.** This is new against round 2. `TeamPlay` sends a flag `AWAY` and puts it home with `ObjectReset` both when it is lost and when its own team returns it (`TeamPlay.java:492–495`, `338–342`). `0092`'s bots now return flags. So this is most likely a return (reasoned; I did not print `FlagReturned` for those two).
- **The fix's own test.** `BroughtBackDryTest` has six tests. They cover the ball, the crystals, a shot in Strid, a race and the Waves, and towing. `0090`'s addendum says each was seen to fail before the fix or with a fault planted. I read the test names and the ADR. I did not rerun the test.
- **Left as it is.** A ship pushed aside by `Respawns.pushAside` keeps its recorded start. Its way is at most about two radii. `0090` records this as reasoned and not tested. I did not probe it either.

### N10. The jump row's label: closed

`AbilitiesScene.java:246–247` now reads "Hopp mot en vägg 1 e tjock, 50 e bort: sträcka". The value is the same, 42 e (lab row 174).

### N1, N2, N3, N4, N7, N9, N11: open, unchanged

- **N1 (mother ship pin), N3 (jump and tether), N7 (dense air), N9 (pulse through walls).** The code behind them did not change between `2ef238b` and `cf3bc71` (read: the diff of `sim/src/main` is the three files above). Not rerun.
- **N2.** `Ball` gives round 2's numbers to the digit (run).
- **N4.** `Lift` gives the same numbers as round 2 (run). With three crystals the Bomber's acceleration is 96.4–99.3 against 103.5, so it is stuck for any kit. `0090`'s addendum now states the two minutes correctly.
  - **Detail I did not spell out before.** With *two* crystals and the afterburner or the jump fitted, the Bomber's engine gives 103.2 against 103.5. It does not lift straight up on the engine alone, but the ability itself gets it away. With the pulse fitted it has 103.9 and crawls 21 e in 5 s.
  - This has been the same since round 1, because no mass moved. It is for the play test, with N4.
- **N11.** Nothing on the screen says why a ship came back (read; for the play test).

## 3. The class values against chapters 3 and 21 (read)

`0080` reads chapter 3's table with masses divided by ten and shields halved, because the Fighter's 100 is its 50. "Table" below is the table on that reading. The shield deviation for the Fighter (50 against chapter 21's 100, recharging 10/s after 3 s against 15/s after 2 s) was decided in `0035` (W3) and is unchanged.

| Class | Mass (table → data) | Turn °/s (table = data) | Hull: table / before / now | Shield: table (halved) / before / now | Hull + shield: table / before / now |
|---|---|---|---|---|---|
| Scout | 60 → 6 | 360 | 60 / 90 / **80** | 20 / 60 / **50** | 80 / 150 / **130** |
| Fighter | 100 → 10 | 300 | 100 / 100 / 100 | 50 / 50 / 50 | 150 / 150 / 150 |
| Bomber | 180 → 18 | 220 | 160 / 180 / **165** | 60 / 70 / 70 | 220 / 250 / **235** |
| Defender | 300 → 30 | 160 | 300 / 180 / **210** | 125 / 85 / 85 | 425 / 265 / **295** |

- **`0093`'s claim that every change moves toward the table holds** (checked value by value).
- **Chapter 3 says a heavy ship "tål mer" (takes more), and the Scout is "svag" (weak).**
  - Before this round, the Scout's hull plus shield equalled the Fighter's (150 = 150).
  - Now the order follows mass: 130 < 150 < 235 < 295.
  - The distance from the table is still large: the Scout is 1.6 times the table's toughness and the Defender 0.69 times. `0093` puts this to the customer (its question 2). I have nothing to add on the physics side.
- **Chapter 21 is unaffected.** Its numbers (Fighter acceleration, turn rate, caps, gravity, cannon, wall contact, waves) are all Fighter or world values. The Fighter file did not change, and neither did `tuning.json`.
- **The lab has no row for hull or shield.** Its one Scout and Defender scene (`vapen-w8`) measures missile turn, beam level and damage dealt. Those rows are unchanged.

## 4. New finding

### N12. A ship brought back dry keeps its aerobatics and sling tracking, and the jump home scores a stunt (Note)

**What (read).**
- A destroyed ship's tracking round the bodies is wiped:
  - `SlingPassages.forget` (`World.java:455`);
  - `Feats.forget`, in `Feats.step` for a destroyed ship (`Feats.java:94–97`).
- `bringBackDry` (`World.java:563–568`) calls neither.
- So when a ship inside a body's near zone (3 radii) is brought back, `Feats.follow` sees it leave the zone untouched in that step (`Feats.java:126–132`; laps at `:140–149`).
  - It scores a near pass if it had come within 0.25 radius of the surface.
  - It scores a sling if it had swept 90° round the body.

**What happens (run, probe `FeatBack`).** A Fighter drifts dry past a weak body (radius 100, g 1) in Strid on an open level, and is brought back after 10 s. The body is placed in five spots, each relative to where the ship then is:

| Where the body is when the ship is brought back | Aerobatics in that step |
|---|---|
| Straight ahead, the ship 5, 10 or 20 e from striking it | **`NEAR_PASS`**. Left alone, it would have hit the body and scored nothing |
| Straight ahead, 40 e | none |
| Beside the line, just at or past the closest point (gap 15–21 e) | `NEAR_PASS` |
| Beside the line, 80 and 150 e past the closest point | `SLING` and `NEAR_PASS` |
| Beside the line, 150 e before the closest point | none |

**Why it matters.**
- The client counts these as stunt points (`StuntScore`; `feat.nearPassPoints` 50, `feat.slingPoints` 100). It shows them on the display and in the results.
- A ship that runs dry heading into a planet is rewarded by being taken away from it.
- **Reasoned, not run:** if a ship's start point lies within the body's range, `lapSwept` takes the jump home as up to half a turn and can complete a `LAP` (200).
- **Reasoned, not seen in my probe:** a sling body's bonus (`SlingPassages.follow`) is paid in the next step on the ship's new speed. That speed is near zero from rest, so the gain is at most about 0.15 × g·dt.
- **What it does not touch:** physics, the match score, determinism (`Twice`), or the race and the Waves (there the rule takes only landed ships, which count as touching).
- **What would change it:** call `feats.forget(i)` and `passages.forget(i)` in `bringBackDry`, as a destroyed ship gets, with a test that a ship brought back dry 5 e from a body scores no `Aerobatics`.
- I mark it a Note because only stunt points move. It is two lines next to B2's fix, so the coordinator may want it done in this wave.

## 5. A count corrected

Round 2 said `matvarden.csv` had 193 rows, of which the gate's 169 were unchanged. The gate's first copy (`gate8/labb/matvarden.csv`) has 173 data rows; this round's has 197 (173 + 24). Every one of the 173 is identical apart from the three step times. The round 2 copy was not kept, so I cannot recount it. The miscount was mine, not the lab's.

## 6. How the review was done

| What | How |
|---|---|
| The lab | Read the caller's copy of the `cf3bc71` run (`gate8/labb-r3/`, log `labb-r3.log`: `:labb` executed, `sim:jar` and `format:jar` up to date). Compared `rapport.md`, `matvarden.csv` and the five SVGs with the gate's first copy (`gate8/labb/`) by `diff` and `cmp` |
| Code and data | `git diff 2ef238b..cf3bc71` of `sim/src/main`, `lab/`, `assets/data/ships`, `assets/levels`, `bots.json`, `personalities.json`. Read `World.advance`, `bringBackDry`, `Tethers`, `Respawns.comeBack`/`place`, `Feats`, `SlingPassages`, `TeamPlay` (reset and return), `ShipDef.totalMass`, `Ships.mass`. Also ADRs `0080` (addenda), `0090` (addendum B2), `0093`, and chapters 3 and 21 of `kravspecifikation.md` |
| Jars | Copied from the checkout. `javap` shows `World.bringBackDry` and `Tethers.letGo` in `sim.jar`. Gradle found `sim:jar` and `format:jar` up to date at the lab run. `ai.jar` (05:12) is newer than the last `ai/src/main` commit (04:54) |
| Probes run | `Sweep shots`, `Sweep rock`, `BallBack` (both), `DryDrop wall` (60 and 320 a case), `DryBack2` (21 matches, scarce fuel), `DryBack3` (three of them again, with events), `Twice` (two processes), `Lift`, `Ball`, and the new `FeatBack` and `SlingBack` |
| Not done | `quick`, `check`, the reference-sum tests, `BroughtBackDryTest`, `ClassBalanceTest`, `TeamBalanceTest`, `perf`, the render tests. I did not rerun round 2's 75 plenty-fuel matches, `MotherPin`, `JumpTether`, `Air` or `PulseWall`, whose code did not change. I did not open the game. The soak (`gate8/soak-r3/`, 1000 duels and 1200 team matches plus 1920 class duels, "Problem: 0") I only glanced at; it is not mine to judge |

"Run" means I ran it. "Read" means I read it in the code or a file. "Reasoned" means I worked it out from what I read and did not run it.

## 7. What only a person can judge

- **Feel of the retuned classes.** Does the Scout at 80 hull and 50 shield still feel quick and worth choosing, or only fragile? Does the Defender at 210 feel tough enough for how slow it is? Hull and shield change nothing in the flight; they change how long a ship lasts under fire, and only play shows whether that feels right.
- **The dry return now that it is clean.** A ship disappears from mid-flight and stands at rest at home, and a towed ball flies on alone. Does that read as fair? Does a player understand why (N11)?
- **N12, if not fixed.** Does a "near pass" or "sling" banner, shown as a dry ship is taken home, look like a bug?
- **The rest, as before:** N1, N2, N3, N4 (now also two crystals with the afterburner or the jump), N7 and N9.

I cannot see, hear or feel the game; none of the above is judged here.

## 8. The gate

- **No Obstacle and no Defect from the flight lab.**
  - B2 and N10 are closed.
  - The class values change no mass and no lab row.
  - The state sum is the gate's (`0x3109249f7b185a09`).
  - The same run gives the same state.
  - Nothing I ran passed a wall or contradicted a chapter-21 value.
- **N12 is a Note** for the coordinator. It is a two-line fix beside B2's, if the wave wants it.
- **For the customer:**
  - the classes' distance from chapter 3's table (`0093` question 2, `0080` question 1);
  - N9.
- **For the play test:** N1–N4, N7, N11 and the feel of the classes.
