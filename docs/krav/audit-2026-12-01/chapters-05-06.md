# Chapters FX_R05–R06

Auditor 3 of 8. Commit `c8a08f5`, in a private clone (`scratchpad/audit/clone-3`). Every fault was planted alone, run with the Gradle task named in the row, and reverted with `git checkout -- .`. Every fault compiled: no log has an `error:` line. Every test task named ran fresh (none was `FROM-CACHE`). The clone was clean at the end. Fault logs: `scratchpad/audit/tools-3/logs/Q*.log`.

**Summary.** 43 requirements: 12 `klar`, 2 `pågår`, 29 `planerad`, 0 `struken`.

- `klar`: 9 shown, **3 partly shown** (FX_R06.02, FX_R06.04.10, FX_R06.09), 0 not shown. No blocker.
- `pågår`: both match their wave's `omfang.md`. No premature tags: no test cites a planned requirement from chapters 5–6 (checked with grep over all `*.java`, and against `matris.md`).
- `planerad`: 18 not started, 9 partly built, 2 contradicted by current code (FX_R05.01.02, FX_R05.16).
- No requirement in these chapters has `manuell:`, so none rests on a human check.

## Requirements

| ID | Prio | Wave | Status | Verdict | Evidence |
|---|---|---|---|---|---|
| FX_R05.01 | Ska | W4 | planerad | partly built | Caps exist: level A 400 loose objects (`SimConstants.java:13`), level C 20 000 particles (`GameView.java:37`, `LabSession.java:88`). Level B is capped at 1 024, below the 2 000 the text asks for (see FX_R05.01.02). Nothing measures frame rate. |
| FX_R05.01.01 | Ska | W4 | planerad | not started | No measurement. Mines, cargo and ship parts don't exist yet. The cap (400 loose objects plus ships) allows 200. |
| FX_R05.01.02 | Ska | W4 | planerad | **contradicted** | `SimConstants.MAX_SHOTS = 1024` (`SimConstants.java:16`), stated in `docs/adr/0023` line 13. The text asks for 2 000. |
| FX_R05.01.03 | Ska | W4 | planerad | partly built | The particle store holds 20 000 (`GameView.java:37`). No frame-rate measurement. |
| FX_R05.02 | Ska | W4 | planerad | partly built | Gravity with a factor applies to all three levels: ships, shots (`Combat.java:128-129`, the weapon's `gravityFactor`) and exhaust (`Particles.java:157-158`, `exhaust.gravityFactor`). The only blast is the sandbox's, and it moves ships and loose objects but not shots or particles (`Sandbox.java:86-110`). No zones. |
| FX_R05.03 | Ska | W4 | planerad | not started | `Combat.hit` (`Combat.java:235-242`) hurts the ship but transfers no momentum. Deferred in `0023` line 17. With the built values a hit would push about 2.7 e/s (`0035`), which meets the "at least 2 e/s" clause. |
| FX_R05.04 | Bör | W4 | planerad | not started | `Combat.fire` leaves the ship's velocity alone. |
| FX_R05.05 | Ska | W4 | planerad | not started | No engine jet in `sim`, and no jet values in `tuning.json`. |
| FX_R05.06 | Ska | W1 | pågår | built part shown; remainder matches omfang | `ParticlesTest` (3 tests). The fault Q14 (exhaust born without the ship's y velocity, `Particles.java:78`) is caught by `exhaustIsBornWithTheShipsVelocityPlusItsOwnBackward`. Remainder per `docs/waves/W1/omfang.md:55`: blasts and other engine jets (W4). That is still accurate: `Particles.update` applies only gravity and removes particles that reach a body. |
| FX_R05.07 | Bör | W9 | planerad | partly built | Particles die inside bodies (`Particles.java:161-169`). They pass through walls, and nothing makes them swirl. |
| FX_R05.08 | Ska | W4 | planerad | partly built; the current form contradicts the mass clause by decision | The sandbox `Explode` gives the same speed change whatever the mass, all at once rather than as a front, to ships and loose objects only (`Sandbox.java:86-110`). `docs/adr/0018` line 25 makes that a deliberate W2 simplification, to be replaced by W4's blast. |
| FX_R05.09 | Ska | W4 | planerad | not started | A destroyed ship throws only level-C sparks in the client (`GameView.java:153-160`). There is no level-B splinter. |
| FX_R05.10 | Bör | W6 | planerad | not started | No explosive objects. |
| FX_R05.11 | Ska | W3 | klar | **shown** | `CannonTest.shotsFallInGravityAndCanCircleABodyUntilTheirLifeIsOver`: the shot orbits within ±3 %, turns around the body, ends at 3 s, and goes straight with factor 0. Fault Q1 (`Combat.java:128-129`, weapon `gravityFactor` dropped) is caught by that test (`:sim:test --tests …CannonTest`). |
| FX_R05.12 | Ska | W3 | klar | **shown** (gap noted, N1) | `DamageTest`: 4 tagged tests. Fault Q2b (`ShipCollisions.java:113-114`, the second ship bounces with the first ship's mass) is caught by `shipsBounceApartByMassAndTheHeavyOneIsMovedLess`. Fault Q2a (`ShipCollisions.java:131`, reduced mass `ma·mb/(ma+mb)` replaced by `(ma+mb)/4`) is **not caught** by `:sim:test` (157 tests), `:session:test` or `:ai:test`. See finding 4. |
| FX_R05.13 | Ska | W4 | planerad | partly built | The sandbox blast moves loose objects. Shots stop at them without pushing (`0023` line 17). Ships don't collide with them yet (FX_R04.20, W4). No jet. |
| FX_R05.14 | Ska | W4 | planerad | partly built | `Particles.removeOldest` (`Particles.java:122-130`) has an untagged test, `whenTheStoreIsFullTheOldestGivesWay`. It removes the particle with the largest age/life ratio, not the oldest (finding 9). Level A and B objects are refused when full, never removed. |
| FX_R05.15 | Ska | W1 | klar | **shown** | `ParticlesTest.particlesLeaveTheSimulationUntouched` (same state sum with and without particles), `SimApiContractTest.theViewIsNotTheSimulation`, `ArchitectureTest.gameModulesShowOnlyTheirApi`. Fault Q4 (`World.java:459`, `View.gravityAt`, which particles call, also nudges `ships.vx[0]`) is caught by `particlesLeaveTheSimulationUntouched` (state sum differs; `:client-core:test --tests …ParticlesTest`). |
| FX_R05.16 | Ska | W4 | planerad | **contradicted** | When 1 024 shots are in flight, a new shot is refused (`Combat.java:99`, `0023` line 13). The text says the oldest should end instead. Level A: the sandbox refuses a spawn at 400, and the client logs it (`0018` line 27). |
| FX_R06.01 | Ska | W3 | klar | **shown** | `CannonTest.aShotLeavesWithTheShipsVelocityPlusTheMuzzleSpeedAlongTheNose` (100 + 600 e/s, nose up while moving right), `aShotLeavesAShipThatIsAtTheHardCap`. Fault Q5 (`Combat.java:108`, ship's vx dropped) is caught by both. |
| FX_R06.02 | Ska | W3 | klar | **partly shown** | `FormatsTest.theCannonIsAWeaponFileWithEveryValueAWeaponHas`: all eight values are in `cannon.json` and the reader checks them. Fault Q8 (`cannon.json` muzzle speed 600 → 60) is caught. But five values are never tested at more than one value, so a simulation that ignores the file passes the whole of `:sim:test` (157 tests): **Q6a** `Combat.java:115` fire rate fixed at `6.0`; **Q6b** `Combat.java:209` life fixed at `3.0`; **Q6c** `Combat.java:100` limit fixed at `12`; **Q6d** `Combat.java:239-240` shot mass fixed at `0.05` and damage at `10.0`. All **not caught**. See finding 1. |
| FX_R06.03 | Ska | W3 | klar | **shown** (gap noted) | `CannonTest.theCannonFiresSixTimesASecondAndNeverHasMoreThanTwelveInTheAir`, `theLimitOfShotsInTheAirIsForEachShipOnItsOwn`, `FormatsTest` (`maxLive` 12). Fault Q7b (`Shots.java:56`, count over all ships) is caught by `theLimitOfShotsInTheAirIsForEachShipOnItsOwn`. Fault Q7a (`Shots.java:56`, weapon id ignored) is **not caught** by `:sim:test`; that can't be seen in W3 (finding 5). |
| FX_R06.04 | Ska | W8 | planerad | partly built | 3 of 12 rows are `klar` (cannon, afterburner, brake). Text unclear: the requirement says "in the milestones given", but chapter 6's table gives none (finding 11). |
| FX_R06.04.01 | Ska | W3 | klar | **shown** | `FormatsTest` (600 e/s, mass 0.05; `fighter.json` carries `["cannon"]`, `FormatsTest.java:294`), `CannonTest` (2). Fault Q8 caught (above). Fault Q5 caught. |
| FX_R06.04.02 | Ska | W8 | planerad | not started | |
| FX_R06.04.03 | Ska | W8 | planerad | not started | |
| FX_R06.04.04 | Ska | W8 | planerad | not started | |
| FX_R06.04.05 | Ska | W8 | planerad | not started | |
| FX_R06.04.06 | Ska | W6 | planerad | not started | |
| FX_R06.04.07 | Ska | W4 | planerad | not started | The text gives no measure for "pushes more than it damages" (finding 11). |
| FX_R06.04.08 | Ska | W7 | planerad | not started | |
| FX_R06.04.09 | Ska | W3 | klar | **shown** | `AbilityTest` (2): half a second at twice the force (200–202 e/s), 10 fuel per burst, no light without fuel. Players can choose it in the setup (`DuelSetup.java:42,145`). Fault Q9 (`Abilities.java:51`, factor halved) is caught by `theAfterburnerGivesHalfASecond…`. Fault Q9b (`Abilities.java:41`, no fuel drawn) is caught by both tests. |
| FX_R06.04.10 | Ska | W3 | klar | **partly shown** | `AbilityTest.theBrakePushesAgainstTheMotionWithoutTurningTheShipAndStopsAtRest`: motion only along x. Fault **Q10** (`Abilities.java:78`, line `push[1] -= velocity[1] / speed * change;` deleted, so the brake acts only on x) is **not caught** by `:sim:test`. No other test uses the brake (grep). See finding 3. |
| FX_R06.04.11 | Ska | W8 | planerad | not started | |
| FX_R06.04.12 | Ska | W8 | planerad | not started | |
| FX_R06.05 | Ska | W3 | klar | **shown** | `CannonTest.theShieldTakesTheDamageFirstAndRechargesAfterAPause`, `hitsShotsAndTheShipDestroyed…`. Caught: Q11a (`Combat.java:268`, damage no longer restarts the pause); Q11b (`Combat.java:335`, recharge per step rounded to tenths), which shows the decimals; Q11c (`Combat.java:264-265`, hull before shield, failing 4 tests). Values differ from chapter 21 (finding 6). |
| FX_R06.06 | Bör | W3 | klar | **shown** | `CannonTest.theShieldTakesTheDamageFirst…` (exact at 600 e/s), `aFasterHitDoesMoreDamage` (exact at 800 e/s relative). Fault Q12 (`Combat.java:237-238`, energy from the shot's own speed, not the speed against the target) is caught by `aFasterHitDoesMoreDamage`. |
| FX_R06.07 | Ska | W4 | planerad | partly built (visual only) | A destroyed ship gives sparks and a ring with a fixed reach of 500 e set in code (`GameView.java:42,153-163`). There are no splinters, no push in `sim`, and the strength doesn't grow with mass (finding 10). |
| FX_R06.08 | Bör | W3 | pågår | built part shown; remainder matches omfang | `CannonTest.aShipsOwnShotsCanHitItAfterHalfASecond…` (hit at step 61), `shotsHurtATeammateOnlyWhenTheRulesAllowIt`. Fault Q13 (`Combat.java:226`, delay halved) is caught. Remainder per `docs/waves/W3/omfang.md:45`: a level cannot turn it off yet (W5). `LevelDef` has no such field, so that is accurate. |
| FX_R06.09 | Ska | W3 | klar | **partly shown** | `CannonTest` (2) and `DuelSessionTest` (2). Fault Q3 (`MatchStats.java:60`, every shot counted for slot 0, the old P24) is now caught by `whenTheSecondPlayerShoots…`. Fault **Q2c** (`ShipCollisions.java:135-136`, crash damage booked on each ship itself, `hurt(a, a, …)` and `hurt(b, b, …)`) is **not caught** by `:sim:test`, `:session:test`, `:client-core:test` (113) or `:ai:test`. See finding 2. |
| FX_R06.10 | Ska | W6 | planerad | not started | |
| FX_R06.11 | Kan | W8 | planerad | not started | A ship has one shield value (`ShipDef`). |
| FX_R06.12 | Kan | W8 | planerad | not started | No laser yet. |

## Findings

1. **Flaw. FX_R06.02 is partly shown: nothing shows that five of the weapon file's values reach the simulation.**
   - **What and where:**
     - Every `WeaponDef` that is fired or hits in any test has fire rate 6, shot mass 0.05, damage 10, life 3 and max live 12.
     - They come from `TestWorlds.java:270`, `CannonTest.java:72-85` and `:193`, `DuelSessionTest.java:107`, or `cannon.json` itself (read by `ai` and `client-core`).
     - So planting those constants in `Combat.java` lines 100, 115, 209 and 239–240 passes `:sim:test` (Q6a–Q6d, run).
     - It also passes every other module's tests by construction. That is checked by reading every `new WeaponDef(` and `readWeapon` call, not by running them.
     - Only muzzle speed, gravity factor and energy cost are tested at a second value.
   - **Why it matters:**
     - The requirement exists so that weapons are tuned in the data file (CLAUDE.md: tuning values in data files, never as numbers in code).
     - Chapter 21's cannon (8 shots/s, 2 s, mass 0.5, damage 8) could be entered in `cannon.json`, and a regression to constants would go unnoticed.
     - The W3 audit's verdict (`docs/waves/W3/krav.md:68`, "Eldhastighet, energikostnad, högsta antal och livstid verkar", i.e. fire rate, energy cost, maximum and life take effect) rests on tests that a constant also passes.
   - **Fix:** one sim test with a weapon whose every value differs from the cannon's, checking the fire interval, life, live limit and damage.

2. **Flaw. FX_R06.09 is partly shown: a ship destroyed by a crash with another ship can be booked on itself.**
   - **What and where:**
     - `docs/adr/0023` line 32 says each ship in a crash is booked as damaged by the other.
     - The only check is `DamageTest.java:212`, `assertEquals(1, hurt.get(0).by() + hurt.get(1).by(), "each is hurt by the other")`.
     - A sum of 1 is also what "each by itself" gives (0 + 1).
     - With Q2c, the crash gives `Destroyed.by == slot`. `MatchStats` (`MatchStats.java:70-74`) then counts an own crash for both ships instead of a kill for the rammer.
     - `sim`, `session`, `client-core` and `ai` all pass (run).
   - **Why it matters:**
     - The requirement says every destroyed ship is booked on the right player.
     - Ramming is a way to kill in W3.
     - README lines 27 ("krockar", crashes) and 29 ("statistik per spelare", statistics per player) rest partly on this.
   - **Fix:** assert `hurt.get(0).by() == hurt.get(0).slot() ^ 1` (or the explicit pair), and in `session` check that a ramming kill is a kill.

3. **Flaw. FX_R06.04.10 is partly shown: "against the direction of travel" is tested only along the x axis.**
   - **What and where:**
     - `AbilityTest.java:111-126` brakes a ship moving at (300, 0).
     - Deleting the y component of the brake (`Abilities.java:78`, Q10) passes `:sim:test`.
     - No other test uses the brake.
   - **Why it matters:** ships fly diagonally almost all the time. A brake that brakes only x would be obviously wrong in play, and no test would see it.
   - **Fix:** brake from a diagonal velocity, with the nose pointing elsewhere, and check that the velocity shrinks along its own direction.

4. **Note. FX_R05.12: the mass weighting of crash damage is untested (confirms W3 N11).**
   - Q2a passes `sim`, `session` and `ai` (run).
   - In W3 the only masses are 10–11 (fighter plus fuel). For those, `(ma+mb)/4` and the reduced mass differ by about 0.2 %, so I rate the requirement shown.
   - It becomes a flaw once a second ship class ships (W8).
   - Also, `DamageTest.aShipPushingAnotherMovesBothAndMakesNoSpeedFromNothing` is tagged FX_R05.12, but it shows pushing (FX_R04.20), not a bounce or crash damage. The tag is loose, though not wrong enough to remove.

5. **Note. FX_R06.03, "per … weapon":** Q7a (weapon id ignored in `Shots.live`) passes. In W3 only the primary weapon fires, and only one weapon exists, so the difference can't be seen. It needs a test when a second weapon arrives.

6. **Note. Values differ from chapter 21, still without the customer's decision.**
   - **Cannon:** 600 e/s, 6 shots/s, 3 s life, mass 0.05, damage 10 plus a kinetic share. Chapter 21: 450 e/s, 8 shots/s, 2 s, mass 0.5, damage 8.
   - **Fighter shield:** 50, recharging 10/s after 3 s. Chapter 21: 100, 15/s after 2 s.
   - **Wall damage:** 0.5 per e/s. Chapter 21: 0.2.
   - **Fighter mass:** 10. Chapter 21: 100.
   - Where: `assets/data/weapons/cannon.json`, `ships/fighter.json`, `tuning.json`. Listed in `0035` and in `docs/waves/W3/omfang.md`, "Preciseringar".
   - `grindrapport.md` is unsigned, and W3 has no "godkänt av" (approved by) line.
   - The texts of FX_R06.02/03/05/06 don't fix these numbers, and FX_R06.03's default of 12 matches. So this is not a verdict on those requirements.

7. **Note. FX_R05.01.02 and FX_R05.16 are contradicted by current code and by `0023`.**
   - Level B is capped at 1 024 shots, not 2 000 (`SimConstants.java:16`).
   - A shot beyond the cap is refused (`Combat.java:99`), where FX_R05.16 wants the oldest ended.
   - W4 must change both and amend `0023` line 13.

8. **Note. FX_R05.08: the sandbox blast is mass-independent and instant** (`Sandbox.java:86-110`). That was a deliberate W2 choice (`0018` line 25). W4's blast must push inversely to mass, as a front moving at `blast.frontSpeed` (800 e/s, as in chapter 21), and reach level B and C too (FX_R05.02).

9. **Note. FX_R05.14: "oldest" vs "nearest its end."** `Particles.removeOldest` (`Particles.java:122-130`) evicts the particle with the largest `age/life`, not the largest `age`. With lives spread 0.6–1.4× (`Particles.java:79`), these differ. The requirement says "äldsta" (oldest). Either the code or the text should be made precise before the requirement is tagged.

10. **Note. FX_R06.07: the destroyed ship's ring reach is a fixed number in code** (`GameView.java:42`, `FRONT_REACH = 500`). It is not in a data file, not one of chapter 21's radii (300/1 000/4 000), and not mass-dependent. It is presentation only, but W4's mass-dependent blast should replace it.

11. **Note. Two texts are unclear.**
    - FX_R06.04 says "in the milestones given", but chapter 6's table gives none. Only the sub-requirements' `vag` fields do.
    - FX_R06.04.07 ("pushes more than it damages") compares two different quantities and needs a measure before it can be tested.

12. **Note. How I read "fungerar vid alla tidssteg" in FX_R06.05** (that the recharge works at every time step). The simulation has one fixed step, 1/120 s. The test shows that recharge is not rounded per step: rounding to tenths (Q11b) is caught. There is no other step length to test, so I read the clause as "not rounded per step", and by that reading it is shown.

## Not checked

- **Not run:** `quick`, `check`, the render tests, `labb`, `soak`, `kravCheck`/`kravGenerate`. None of my requirements rests on a render test.
  - Matrix rows: compared with a grep of `@Krav` over all `*.java` files. They agree.
- **Faults Q6a–Q6d** were run against `:sim:test` only. That they also pass `session`, `ai` and `client-core` is **assumed from reading** (every weapon there has the same five values), not run.
- **Faults Q2a and Q2c** were run against `sim`, `session` and `ai`, and Q2c also against `client-core`. Q10 and Q7a were run against `sim` only; by grep, no other module uses the brake, and only one weapon exists.
- **Performance** (FX_R05.01.x, 60 fps): not measured.
- **What only a person can judge:** whether a 2.7 e/s knock would be visible, how the afterburner and brake feel, and whether the chapter 21 deviations play better.
- **Planned requirements:** judged by reading code, data and ADRs only. No faults planted, as instructed.
- **Shared build cache:** some compile tasks came `FROM-CACHE`. Every test task named above executed fresh (checked in each log).
