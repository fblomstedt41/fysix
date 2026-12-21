# Chapter FX_R04

Audited at commit `c8a08f5` in clone-2. Every fault below was planted alone. Each was run with the narrowest test task, forced with `--rerun`, and judged from the Gradle console and fresh result files. The clone was restored with `git checkout -- .` after each one. "Checked" means I ran or read it myself; "read" means I read code or documents without running anything; "assumed" is said where it applies. No FX_R04 requirement has a `manuell:` field, so no signature had to be checked.

Totals over the 18 `klar` requirements: **11 shown, 7 partly shown, 0 not shown**. One blocker (FX_R04.18). Of the 8 `pågår` requirements, 6 match their wave scope; 2 have a stale scope line. All 4 `planerad` requirements are not started. No requirement in the chapter is `struken`.

## Requirements

| ID | Prio | Wave | Status | Verdict | Evidence |
|---|---|---|---|---|---|
| FX_R04.01 | Ska | W1 | klar | **partly shown** | 120 steps/s, independence from the frame rate, at most 8 steps per frame, and `alpha` are shown: session `MatchTest` (4), `SimApiContractTest`. Smoothing between steps is shown only for the ship, the lab's loose stone and the camera (`CameraAndSceneTest`, `LabSessionTest`). **F02** `Match.java:150` `steps < MAX` → `<=`: caught by `atMostEightStepsAreTakenPerFrameAndTheBacklogIsDropped`. **F01** `SceneBuilder.java:190–191`, bodies drawn without `velocity·ahead`: **not caught** (all 113 `client-core` tests pass). **F01b** `GameScene.java:66–67`, shots drawn without `velocity·ahead`: **not caught** (113 pass). |
| FX_R04.02 | Ska | W1 | klar | **partly shown** | `ShipControlTest.positionMovesWithTheNewVelocity` covers the ship; loose objects are covered through the orbit test. **F03** `World.java:246–247, 260–261`, the ship moves with its old velocity: caught by `positionMovesWithTheNewVelocity` (and the FX_R04.04 test). **F16** (same fault for loose objects, `World.java:288–289, 299–300`): caught by `GravityTest.aCircularOrbitAtTwoSurfaceRadiiHoldsForTenMinutes`. **F03c** `Combat.java:140–141`, shots move with the velocity they had before gravity: **all 157 `sim` tests pass**. Only the duel's reference sum `MatchDeterminismTest.aMinuteOfABotDuelEndsInTheRecordedState` (FX_R04.03) catches it. |
| FX_R04.03 | Ska | W1 | pågår | built part matches scope | Built: same input gives the same course, no clock, no unseeded randomness. Missing: the comparison across macOS, Windows and Linux (W1 `omfang.md:50`); still true. The lab's determinism scene passed in my `./gradlew labb` run at HEAD (0 differing checkpoints). Rules on clocks and maps belong to chapter 18's auditor. |
| FX_R04.04 | Ska | W1 | klar | shown | `ShipControlTest.aFieldAHundredThousandWideKeepsFullPrecisionAtItsFarEdge`. `LevelChecks` sets no width limit (read). **F04** `World.java:258–259`, ship position narrowed to `(float)`: caught by that test and by `positionMovesWithTheNewVelocity`. |
| FX_R04.05 | Ska | W1 | klar | **partly shown** | The formula is shown at five points for falloff 0–3 (`GravityTest.pullFollowsSurfaceGravityRadiusAndFalloff`), and the direction of the pull is shown too. **F05** `Bodies.java:194`, falloff capped at 2: caught by `pullFollowsSurfaceGravityRadiusAndFalloff`. The bound "0–3" is checked only in `format` (`LevelChecks.java:58`). **F05c** upper bound `<= 4`: caught, but only by `FormatsTest.malformedLevelsAreRejectedWithTheOffendingEntry`, which is tagged FX_R19.05 and not FX_R04.05. **F05b** lower bound `>= -1`: **not caught** (all 30 `format` tests pass). A negative falloff would also break FX_R04.07, since the pull would then exceed g₀. |
| FX_R04.06 | Ska | W1 | klar | shown | `GravityTest` (4): masses 1 and 5 000 fall alike; the ship has its own factor; the factor scales the pull; factors outside 0–2 are refused at start and as a command. **F06** `Tuning.java:133`, limit raised by 1: caught by `aGravityFactorOutsideZeroToTwoIsRefused`. See note N6 on the exhaust factor. |
| FX_R04.07 | Ska | W1 | pågår | built part matches scope | Built: the pull never exceeds g₀ (`Bodies.java:193`, radius clamped). Missing: a core radius for sources without a solid surface; `BodyDef` has no such field (read). W1 `omfang.md:51` says W4, but the W4 section of the plan does not mention it (N8). |
| FX_R04.08 | Ska | W1 | klar | shown | `GravityTest.theFadeCoversExactlyTheLastFifthOfTheRange` checks exact values at 1 199, 1 200, 1 201, 1 350 and 1 500. `pullNeverExceedsSurfaceGravityAndFadesSmoothlyToZero` checks monotonic falloff, jumps under 1 e/s², and 0 at and beyond the range. Lab: largest jump 0.13 and 0.25 e/s². **F07** `Bodies.java:196`, `r > fadeStart + 5` (a small jump): caught by `theFadeCoversExactlyTheLastFifthOfTheRange`. |
| FX_R04.09 | Ska | W1 | klar | shown | `GravityTest.pullFromSeveralBodiesIsAdded`. **F08** `Bodies.java:176–177`, `+=` → `=`: caught by it. |
| FX_R04.10 | Ska | W3 | klar | shown | sim `MatchTest.aLevelCanPullEverythingInOneFixedDirection` covers ships, loose objects, prediction and the lab. `FormatsTest` (2) covers the default and the 1 000 e/s² limit. Grottan has (0, −40); the deviation from chapter 21's 35 is recorded in `0035` and `omfang.md`. **F09** `Gravity.java:28`, the prediction leaves out the uniform pull: caught by `aLevelCanPullEverythingInOneFixedDirection`. |
| FX_R04.11 | Ska | W1 | pågår | **scope line stale** | Built: collision, bounce and resting on bodies (`CollisionTest`, `ContactTest`), and since W2 landing on bodies (`LandingTest`). The only "what remains" anywhere is W1 `omfang.md:52`: "Landning som tillstånd — W2", which W2 built. No later scope says what remains (F-9). |
| FX_R04.12 | Ska | W1 | klar | shown | `RailsTest` (4) covers phase, the circle, a moon around a moving planet, a negative period, and pure game time. **F10** `Bodies.java:144`, an orbit around a fixed point uses `centerY` for x: **not caught by `RailsTest`**. In the whole `sim` suite it is caught by `CollisionTest.aMovingBodyPushesWhatIsInItsWayAndNeverSwallowsIt` (FX_R04.11) and `DamageTest.aShipKnockedByAMovingMoonIntoAnother…` (FX_R04.20) (N4). |
| FX_R04.13 | Ska | W1 | klar | shown | `SlingshotTest` (3) and `LabTest` (2). Lab at HEAD: largest gain behind the moon 66.2 e/s; a still moon changes the speed by 1·10⁻⁶ e/s. **F11** `Bodies.java:171–172`, the field stays where the bodies were at tick 0: caught by `SlingshotTest.passingInFrontOfAMovingMoonLosesSpeed` **only**. The mandated test `passingBehindAMovingMoonGainsSpeed` and both lab FX_R04.13 tests pass with the fault (N3). |
| FX_R04.14 | Bör | W2 | klar | **partly shown** | `SlingBonusTest` (8), `MatchTest`, `FormatsTest`. **F12** `SlingPassages.java:84`, gain ∝ √angle: caught by `theBonusIsInProportionToHowFarAroundTheShipWent` and `theBonusCountsAtMostHalfATurnAroundTheBody`. **F12b** `SlingPassages.java:80`, threshold 0.45 of the escape speed instead of 0.5: **not caught** (`SlingBonusTest` and `MatchTest`, 16 pass). "Default 0 on landable bodies" is only the v1→v2 migration (all bodies get 0, test tagged FX_R11.14); in format 3 the field is mandatory (`FormatsTest.java:155`) (F-4). |
| FX_R04.15 | Ska | W2 | pågår | built part matches scope | Built as answer B plus the builder's default (`SpeedLimits.java`), as W2 `omfang.md:26` says; the follow-up question is still open. Shots have their own hard cap of 2 100 e/s, a precision in W3 `omfang.md` against "a hard cap for all objects". Tags show parts only. |
| FX_R04.16 | Ska | W5 | planerad | not started | No drag anywhere (read). Note: with no body in range, the soft cap's fall-back acts like air drag (judge W3 N8); that is not drag in the sense of this requirement. |
| FX_R04.17 | Ska | W1 | pågår | built part matches scope | Circles against wall polygons and bodies. Capsule and convex polygon are missing; "senast W8" (W1 `omfang.md:53`). No tagged test, which is allowed. |
| FX_R04.18 | Ska | W1 | klar | **partly shown — blocker** | Walls and bodies up to the hard cap: `CollisionTest` (2), `ContactTest` (2), `LabTest`. **F13** `Mover.java:200`, wall contacts found only in the first quarter of the step: caught by `aWallOneUnitThinStopsAnObjectAtTheHardSpeedCap` and `nothingIsEverLeftInsideAWallAtAnySpeedOrAngle`. **F13c** `Mover.java:167`, the same for bodies: caught by `LabTest.nothingAtTheHardSpeedCapPassesAThinWallOrABody`. **F13b** `ShipCollisions.java:293`, the path check after a ship collision off: caught by `DamageTest.aShipRammedAgainstAThinWallIsNeverPushedIntoOrThroughIt`, which is tagged only FX_R04.20. **But the code knowingly lets a moving body pass through a trapped object** (`Mover.java:291–300, 324–331`), and `ContactTest.anObjectWithNowhereToGoIsReportedAsCrushedOnce…` asserts exactly that. My probe in that scenario: the object sat up to **10.0 e inside the moon (radius sum 156) for 96 consecutive steps** (F-1). |
| FX_R04.19 | Ska | W1 | pågår | built part matches scope | Push-out, bounce and friction from global tuning values, and nothing left in a wall. Missing: material per wall; `WallDef` is only `(id, points)` (W1 `omfang.md:54`, W5). |
| FX_R04.20 | Ska | W3 | pågår | built part matches scope | Ships collide by mass (`DamageTest`, 11 tests); loose objects do not collide with ships or with each other (`World.moveFreeBody`, read). W3 `omfang.md:44` says W4. |
| FX_R04.21 | Ska | W2 | klar | shown | `PredictionTest` (4): the path equals the coasting ship's path within 10⁻⁶ e for 12 s past a planet and a moving moon. It is used by the bot (`SimpleBot.java:288`) and the screen (`GameView`, `LabSession`); the editor does not exist yet. **F14** `Prediction.java:73`, the soft cap's fall-back never applied in the prediction: **all 157 `sim` tests pass** (N5). The requirement is shown for what it says; see N5. |
| FX_R04.22 | Ska | W1 | klar | **partly shown** | The grid and its neighbour cells are used for wall edges: `WallsTest` (3). **F15** `Walls.java:108`, query only in the first cell column: caught by `anEdgeJustAcrossACellBorderIsFound` and `anEdgeSpanningManyCellsIsReportedOnce`. Every other collision search has no grid: ship–ship is all pairs (`ShipCollisions.java:51–57`), shots against loose objects and ships are loops (`Combat.java:175–186`), bodies are looped (`Mover.java:157`) (F-5). |
| FX_R04.23 | Ska | W1 | klar | shown | `GravityTest.aCircularOrbitAtTwoSurfaceRadiiHoldsForTenMinutes` (±5 %, more than 15 laps); lab at HEAD 599.5–600.5 e, 0 collisions. **F16** (above): caught. |
| FX_R04.24 | Bör | W7 | planerad | not started | No wire in code or formats (read). |
| FX_R04.25 | Bör | W9 | planerad | not started | `FreeBodyState` has no angle or spin (read). Loose objects do not collide with each other yet (FX_R04.20). |
| FX_R04.26 | Ska | W2 | klar | shown | `LandingTest.aMoonThatRunsIntoAShipHitsItAtItsOwnSpeed…` and `…RidesAlongForTenMinutes…`. **F17** `Mover.java:254–255`, contacts with bodies measured against the world: caught by both tagged tests and `aLandedShipLetsGoWhen…`. |
| FX_R04.27 | Ska | W2 | klar | **partly shown** | Stays landed until thrust, and rides a moon for ten minutes without moving on it or reporting an event: `LandingTest` (2). **But the mandated ten-minute test runs under flight-lab rules** (`LandingTest.java:137` → `Rules.lab`: `damageFactor` 0, ships without a class; `Combat.java:257–261` returns early), **so "takes no damage" cannot fail there.** **F18** `World.java:203`, a landed ship loses 1 point of shield or hull every step it sits: **not caught** by `LandingTest` (11 pass), by all 157 `sim` tests, or by the `ai` reference sum. Only the stats test `DuelSessionTest.flightTimeLeavesOutTheTimeLanded` (FX_R13.01) fails, incidentally (F-3). |
| FX_R04.28 | Ska | W2 | pågår | **scope line stale** | Built: an object pushed along the wall; `Crushed` reported; the ship lets go. Missing: squeezing between two bodies, damage, destruction. W2 `omfang.md:35` says "W3, W4"; W3 built none of it, and W3 `omfang.md` does not list FX_R04.28 (F-9). |
| FX_R04.29 | Ska | W1 | klar | shown | Documented in `docs/adr/0004`. Tagged tests: `rightIsClockwiseAndLeftIsCounterClockwise` and `theShipOutlineTurnsWithTheHeading`. **F19** `World.java:230`, thrust along −sin(heading) (y down): caught by `ShipControlTest.thrustIsAddedToTheVelocityAndNeverReplacesIt` (FX_R02.02) and `inOpenSpaceTheEngineTakesTheShipToTheSoftCap…` (FX_R04.15), not by the FX_R04.29 tests. Stale line in 0004 (N9). |
| FX_R04.30 | Bör | W8 | planerad | not started | `BodyDef` has no atmosphere (read). |

## Findings

**F-1. FX_R04.18 is `klar`, but the code lets a moving body pass through an object it traps against a wall. Blocker.**

- **What.** When a moon closes on an object with no room to slide, `Mover` reports `Crushed` and leaves the object inside the moon until it has passed (`Mover.java:291–300`, Javadoc; `324–331`, `crushedBy`). In a match the ship is neither damaged nor destroyed (`World.java:270–274`).
- **Evidence.** The test that pins this behaviour is `ContactTest.java:281–311`. In my temporary probe of that same scenario (checked; the probe was deleted afterwards), the object was up to **9.996 e inside the moon, with radius sum 156, for 96 consecutive steps**.
- **Why it matters.** The text says no object may pass through a solid body. The builder disclosed the exception in W1 (`omfang.md:42`) and put it to the customer. It is still unanswered: W1 question 15 d (`grindrapport.md:157`), and W2 protocol C(3). A klar requirement with a known, test-pinned contradiction breaks rule 1. By my reading of the orbits, it cannot happen in the four shipped levels (assumed, not run).
- **What would close it.** Either set FX_R04.18 to `pågår` until FX_R04.28 destroys trapped objects, or record the customer's acceptance under `docs/adr/0009`.
- **Also.** The Javadoc still says what crushing means "is decided by FX_R04.28 in wave W2" (`Mover.java:298–299`).

**F-2. FX_R04.01: smoothing between steps is untested for bodies and shots. Flaw.**

- F01: moving bodies drawn at their step positions (`SceneBuilder.java:190–191`). F01b: shots drawn at their step positions (`GameScene.java:66–67`). Both pass all 113 `client-core` tests.
- A moon at 120 e/s or a shot at 600 e/s would visibly stutter at frame rates that are not multiples of 120.
- The W1 auditor's O-N3 ("promises more than it asserts") still holds for these two.
- Add bodies and shots to `betweenStepsEverythingThatMovesIsDrawnFurtherAlongItsWay`, or to a match-scene test.

**F-3. FX_R04.27: the test the requirement asks for cannot see damage. Flaw.**

- **The test.** "A test shall show that a ship landed on a moon in orbit for ten minutes neither takes damage nor moves toward the surface." The ten-minute test is built with `Simulations.create(level, tuning, 1)` (`LandingTest.java:137`). That gives `Rules.lab` (`Rules.java:55, 69`): damage factor 0 and no ship class, and `Combat.hurt` returns early (`Combat.java:257–261`).
- **The fault.** F18 makes a landed ship lose 120 points per second. It passes `LandingTest`, the whole `sim` suite and the `ai` reference sum.
- **Why it matters.** Damage has existed since W3, and nothing re-ran the requirement's own test under match rules.
- **Fix.** Run the same ten minutes under `TestWorlds.modern()` with the fighter, and assert unchanged shield and hull.
- **Read, not reproduced.** `0036` (Consequences) and the judge's W3 N16 say that the bottom ship of a pile flips between landed and not landed without the engine. That would be a second departure from "stays fixed until the player thrusts". It is not listed as a precision against FX_R04.27. My own probe of a pile on a moving moon failed to land the ship, so I did not confirm or rule it out.

**F-4. FX_R04.14: two clauses are only loosely tied down. Flaw.**

1. **The speed threshold.** F12b, a threshold at 45 % instead of "at least half", passes. The test accepts a limit of 190–240 e/s around a true value of about 215 (`SlingBonusTest.java:266`). This was the W2 auditor's N9, and it is still open.
2. **"Default 0 on landable bodies".** No default exists in format 3: `slingBonus` is mandatory (`FormatsTest.java:155`). The only zero comes from migrating v1 files, and it goes to every body, sling bodies too, in a test tagged FX_R11.14. Nothing in code tells landable from sling bodies. The W2 auditor's N18 asked for this to follow to W5's scope; there is no W5 scope yet.

**F-5. FX_R04.22: the grid exists only for wall edges. Flaw.**

- Ship–ship collisions test all pairs (`ShipCollisions.java:51–57`). Shots are tested against every loose object and ship (`Combat.java:175–186`). Bodies are looped (`Mover.java:157`).
- The W1 auditor wrote that the requirement must be re-checked "when objects collide with each other (W3)". W3 added ship–ship collisions without a grid, and the requirement stayed `klar`.
- With W4's 200 level-A and 2 000 level-B objects, this is the part that matters. Set it to `pågår` with W4 as the wave, or build the grid.

**F-6. FX_R04.05: the bound "falloff 0–3" is half guarded by a test, and that test cites another requirement. Flaw.**

- F05b (accept −1) passes every `format` test.
- F05c (accept 4) is caught only by `FormatsTest.malformedLevelsAreRejectedWithTheOffendingEntry`, which is tagged FX_R19.05.
- `sim` has no check of its own: `Simulations.create` accepts a level built in code.

**F-7. FX_R04.02: shots' integration order is asserted only by a reference sum. Flaw (low).**

- F03c passes all 157 `sim` tests and is caught only by `MatchDeterminismTest`. That test notices any change and says nothing about which order is right.
- Shots came in W3. The requirement says "every step".

**F-8. README line 23 lists "mjukt fartak" and "klämning" without qualification. Note.**

- FX_R04.15 and FX_R04.28 are `pågår`. FX_R04.15 waits on the customer, and FX_R04.28 lacks damage, destruction and squeezing between two bodies.
- The tests do show what is built. This was the W2 auditor's N16, and it is unchanged.

**F-9. Two `pågår` scope lines are out of date. Flaw.**

- **FX_R04.11.** The only "what remains" is W1's "landing as a state — W2" (`W1/omfang.md:52`), which W2 delivered. Either FX_R04.11 can be closed by tagging a landing-on-a-body test, or what remains is unwritten.
- **FX_R04.28.** W2's line promises parts in "W3, W4" (`W2/omfang.md:35`). W3 built none of them and dropped the requirement from its scope. The judge (`W3/flyglabb.md:218`) confirms that `Crushed` destroys nothing.

**Notes**

- **N1. The sling body is smaller than chapter 21's.** Its range is 2 400 e, against 4 000 in chapter 21 (`assets/levels/flyglabb.json:20`). The deviation is mentioned in W1 `krav.md:245` and W1 `flyglabb.md`, but not in `0035`'s table of chapter-21 deviations put to the customer.
- **N2. Shipped levels give landable-class bodies a sling bonus.** Månringen's `mitten` is 100 e/s², which is 0.5 of the engine, and has 0.15; its moons have 0.05; Tvillingarna has 0.1 at 0.6 of the engine. The requirement only sets the *default*, so this is allowed. It is a question for the level critic.
- **N3. FX_R04.13's mandated test alone does not prove the mechanism.** With F11, the field frozen, `passingBehindAMovingMoonGainsSpeed` and both lab FX_R04.13 tests still pass. Only "in front loses speed" and the lab's aggregate test fail. All slingshot tests use loose objects, not ships; the text says "the ship's speed".
- **N4. No FX_R04.12 test places an orbit around a fixed point.** F10 is caught only by tests tagged FX_R04.11 and FX_R04.20. This was W1's N4, and it is still open.
- **N5. The path prediction has untested gaps.**
  - F14: the soft cap's fall-back is never checked in the prediction, so a ship above 450 e/s in open space would be mispredicted unnoticed.
  - The prediction always uses the ship's gravity factor and slot 0's radius (`Prediction.java:71–72, 80`), while the text says "an object's path".
  - Walls are ignored; this is documented in `omfang`.
- **N6. The exhaust's gravity factor has no upper bound.** `exhaust.gravityFactor` refuses only negative values (`ClientTuning.java:80–88`), so it can exceed 2. FX_R04.06 says every object type has a factor of 0–2.
- **N7. Shots at their own cap are not tested against a thin wall.** No test fires a shot at 2 100 e/s at a thin wall (W3 auditor's N15, still open). `CannonTest.aShotEndsAtTheFirstWallOrBodyItMeetsEvenAThinOne` is untagged and fires at 600 e/s.
- **N8. FX_R04.07's core radius has no home.** W1's scope promises it for W4, but the plan's W4 section (`genomforandeplan.md:267–277`) does not mention it.
- **N9. `docs/adr/0004:18` is stale.** It still says the fighter weighs 100. The built fighter weighs 10, a deviation recorded in `0035`.
- **N10. The escape speed is not chapter 4's formula.** The code integrates over the finite range (`Bodies.escapeSpeedFromSurface`). Chapter 4 defines `v_flykt = √(2·g₀·R)`. For `jätten` that is 438 against 500 e/s, so the FX_R04.14 threshold is 219 rather than 250. The text does not settle which is meant.
- **N11. The matrix under-reports two pieces of FX_R04.18 evidence.** `DamageTest.aShipRammedAgainstAThinWall…` and `CannonTest.aShotEndsAtTheFirstWall…` show parts of FX_R04.18 but are not tagged with it. Allowed, but the matrix does not list them.

## Not checked

- **Feel.** Whether slingshots, landing or the soft cap feel right; whether the smoothing gaps in F-2 are visible. I cannot see the window.
- **Render tests.** Not run (`@Tag("render")`, needs an awake display). It is assumed, not checked, that no image test covers smoothing of moving bodies or shots.
- **Other operating systems.** Only macOS (FX_R04.03).
- **Whole-suite runs.** I did not run `./gradlew quick` or `check`. I ran the full `sim` suite (157 tests, green at HEAD), `client-core` (113), `format` (30), `session` (27), `lab` (12) and `ai MatchDeterminismTest`, each only with a fault planted. `./gradlew labb` ran once at HEAD and was green.
- **The pile on a moving moon** (F-3, last point). My probe failed to set it up, so it is neither confirmed nor ruled out.
- **Crushing in the shipped levels** (F-1). Whether it can happen there is reasoned from the orbit radii, not run.
- **Chapter 18 rules** (StrictMath, maps, threads). Left to that chapter's auditor.
