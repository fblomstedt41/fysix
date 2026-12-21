# W7, the mission's objects: audit of the requirements set to done

Requirement auditor (kravrevisor), 2026-12-03. Commits audited: 9411803, fd4079a, 3f6d67e, bc648a6, b9fd414 and d68af2d. Compared against 1ebb86c.

## What was checked

- **Checked:** `./gradlew quick` passes (`kravCheck: 409 requirements, 203 done, 286 cited by tests`).
- **Checked:** `git diff 1ebb86c HEAD -- docs/krav/krav.yaml` changes only `status:` lines: eleven to `klar`, and FX_R07.13 to `pågår`. No requirement text changed, so every test still cites the text it was written against.
- **Read:** the text of each requirement now marked done, and every test that cites it: `DoorTest`, `DoorDrawingTest`, `ResetTest`, `TetherTest`, `CargoTest`, `CargoDrawingTest`, `MissionCargoTest`, `MissionFormatTest`, `InputMapperTest`, `FormatsTest`, `LabTest` with `TetherScene`, and the parts of `MissionGoalTest`, `MissionEventTest` and `MissionActionTest` that cite FX_R10.02, FX_R10.04 and FX_R10.04.17. I also read the changes to `MissionChaosTest`, which cites only FX_R10.03. And I read the code those tests exercise: `Doors`, `Resets`, `Tethers`, `LooseCollisions`, `FreeBodies`, `Combat`, `Explosions`, `LevelRules`, `MissionRules` and `Mission`.
- **Checked by planting faults.** I exported HEAD with `git archive` to a scratch copy outside the repo. I planted one fault at a time there and ran the cited sim test classes (94 tests). When a fault touched them, I also ran `DoorDrawingTest`, `CargoDrawingTest`, `InputMapperTest` and `LabTest`. Each fault that survived I ran again against all 390 sim tests. Nothing in the worktree was changed.
  - Three faults first failed to compile under Error Prone (an unused variable or method). I rewrote them so that they compile, and counted only the versions that compiled: 22 faults.
  - To check that each surviving fault really changes behaviour, I added a probe test to the scratch copy only. The probe passes on HEAD and fails under the fault. Results:

| # | Fault planted (scratch copy only) | Where | Result |
|---|---|---|---|
| F1 | A door ignores its speed and always moves at 100 e/s | `Doors.java:129` | **survives**: all 105 cited tests and all 390 sim tests; the probe (a door of speed 50 is half open after half its time) fails |
| F2 | A closing door ignores ships in its way | `Doors.java:154` | survives; my probe (a ship drifting through a door that closes on it) also passes, so I found no difference; not counted |
| F3 | Control: the door action only ever opens | `Mission.java:1121` | caught by `DoorTest` (2 tests) |
| F4 | Control: every door starts closed, whatever its state | `Doors.java:56` | caught by `DoorTest` (3 tests) |
| F5 | A mission's checkpoint may lie where a door can come | `MissionRules.java:88` | **survives**: all 390 sim tests |
| F6 | An anchored loose object or container gives way in a collision (anchored mines still stay) | `LooseCollisions.java:171` | **survives**: all 390 sim tests; the probe (a ship flies into an anchored stone, which must not move) fails |
| F7 | Control: gravity moves an anchored loose object | `World.java:775` | caught by `ResetTest` |
| F8 | Control: an object is put back although its place is taken | `Resets.java:100` | caught by `ResetTest` |
| F9 | The tether hooks the first cargo within reach, not the nearest | `Tethers.java:119` | **survives**: all 390 sim tests |
| F10 | Every cargo weighs 5, whatever its mass | `FreeBodies.java:154` | caught by `TetherTest`, `MissionCargoTest` and `LabTest` |
| F11 | Control: the tether never breaks | `Tethers.java:212` | caught by `TetherTest`, `MissionCargoTest` and `LabTest` |
| F12 | A towed ship is not pulled | `Tethers.java:230-231` | caught by `TetherTest.aShipTowsAnotherShip` |
| F13 | Control: a cargo's fragility is ignored | `Combat.java:391` | caught by `CargoTest` |
| F14 | Deliver counts any cargo left in its zone, not the one it names | `Mission.java:375` | **survives**: all 390 sim tests; the probe (leaving "låda" in the base must not deliver "kista") fails |
| F15 | Deliver is reached when one of the cargo it names is left | `Mission.java:502-513` | **survives** the cited tests; the probe (a goal that names two cargo, one left) fails |
| F16 | A Deliver goal with `maxDamage` 0 allows no damage at all | `Mission.java:396` | **survives** the cited tests |
| F17 | "has" a cargo holds while the tether holds any cargo | `Mission.java:1001` | **survives**: all 390 sim tests; the probe (holding "låda", `has("kista")` must not hold) fails |
| F18 | "has" a pickup holds while the player holds any pickup | `Mission.java:1000` | **survives**: all 390 sim tests |
| F19 | Control: a tether that breaks counts as leaving the cargo | `Mission.java:360` | caught by `MissionCargoTest` |
| F20 | Part 1's M1 again: Hold starts over when the ship leaves | `Mission.java:660` | caught by `MissionGoalTest.holdCountsTheTimeInTheZoneInAll` |
| F21 | Part 1's M2 again: won when one required goal is reached | `Mission.java:1210` | caught by `MissionGoalTest.oneRequiredGoalReachedOfTwoDoesNotWinTheMission` |
| F22 | Part 1's M3 again: Unseen ignores its list of guards | `Mission.java:750` | caught by `MissionGoalTest.onlyTheGuardsTheGoalNamesKeepWatch` |

- **Checked against ADR 0068's numbers:**
  - `./gradlew labb` in the scratch copy gives the numbers in lines 53 and 79. The stretch is 0.50 e and the pull is 0.05 of the limit. The period is 6.91 s against 6.85 s at a swing of 66.30°. The speed ratio is 0.72. The most slack taken up is 65 e for a cargo of 5 and 45 e for a cargo of 20. Every requirement row in the scene is met.
  - For line 58, I left the five new tuning names out of the state sum in the scratch copy. With that change, `DeterminismTest` and `MatchDeterminismTest` pass with their old reference values (`0x65c6a854a2ff43c4`, `0x766e050950472185`).
  - The chaos test took 1.17 s in the worktree's own results, and 8.4 s in my run at a load average of 108. So "about 1.5 s" is plausible.
- **Not checked:**
  - The forty 180 s chaos seeds in `slowTest` (8 355 s by the ADR). I did not run them.
  - The version 1 recording sample's sum.
  - How doors, cargo and the tether look, swing and feel to play. Only a person can judge that.

## Requirements marked done

| Requirement | Verdict |
|---|---|
| FX_R07.03.06 doors | **partly shown** (finding 1) |
| FX_R10.04.24 door action | shown |
| FX_R07.15 anchored, resets | **partly shown** (finding 2) |
| FX_R04.24 tether | shown (finding 6 is about the ADR's claim of "nearest", not the requirement) |
| FX_R06.04.08 tether | shown (note 7) |
| FX_R07.03.12 cargo | shown |
| FX_R10.02.04 Deliver | **partly shown** (finding 3) |
| FX_R10.04.06 cargo left | shown |
| FX_R10.04.17 has a pickup or cargo | **partly shown** (finding 4) |
| FX_R10.02 all goal types | **partly shown** (finding 3) |
| FX_R10.04 events with every choice of the table | **partly shown** (findings 4 and 5) |

Shown in short:
- FX_R10.04.24 is shown by `DoorTest.anEventOpensAndClosesADoorAtItsSpeed` (F3).
- FX_R04.24 is shown as follows:
  - length: nothing beyond 80 e is hooked, and the cargo hangs at the length;
  - stiffness: the stretch is the weight over the stiffness;
  - breaking limit: a yank breaks the tether and a gentle pull does not (F11);
  - the swing: the period of a pendulum;
  - the drag on the ship: the masses together (F10).
- FX_R06.04.08 is shown by a cargo hooked, a ship towed (F12), and a key for each player.
- FX_R07.03.12 is shown as follows:
  - carried by the tether;
  - mass: F10 is caught;
  - fragility: 0, 1 and 2 (F13).
- FX_R10.04.06 is shown by the zone, the named cargo against "kista", any cargo, and not on a break (F19).
- Part 1's findings 1-3 are fixed: F20-F22 are caught. So FX_R10.02.07, FX_R10.02.09 and FX_R10.03 no longer hold FX_R10.02 back.

## Findings

1. **FX_R07.03.06: the property "speed" is not shown.** Severity: **Brist**.
   - The requirement gives a door two properties, state and speed ("Egenskaper: tillstånd, fart").
   - The state is shown, and fault F4 is caught.
   - The speed is not shown:
     - `DoorTest.anEventOpensAndClosesADoorAtItsSpeed` (lines 66-92) times only a door of speed 100.
     - The other doors (speeds 50, 200 and 30) are only checked long after they must have finished.
     - Fault F1, where every door moves at 100 e/s, passes all 390 sim tests and `DoorDrawingTest`.
   - **Missing:** a door of another speed timed half way, or two doors of different speeds side by side.

2. **FX_R07.15: "anchored (cannot be pushed)" is not shown against a collision.** Severity: **Brist**.
   - `ResetTest.anAnchoredObjectIsNotPushedNorPulledAndOneNotAnchoredIs` (lines 65-89) shows that a wave and gravity do not move an anchored stone or container.
   - No test flies a ship or rolls an object into one. ADR 0068 says so (line 41).
   - Fault F6 lets a ship shove an anchored stone or container. It passes all 390 sim tests, since no mine test checks a collision either. My probe shows that the fault does move the stone.
   - A ship bumping into it is the most ordinary push there is.
   - **Missing:** a ship, and a loose object, colliding with an anchored stone or container, which stays exactly where it was.

3. **FX_R10.02.04: the setting "cargo" is not shown, so FX_R10.02 is not shown either.** Severity: **Brist**.
   - The requirement's settings are cargo, zone and highest damage.
   - Zone and damage are shown by contrast:
     - the base against the field (`MissionCargoTest.java:77-103`);
     - a limit of 20 against 60 (lines 105-136).
   - The cargo setting is not:
     - only the named cargo is ever carried;
     - fault F14, where any cargo left in the zone delivers, passes all 390 sim tests;
     - my probe shows that F14 does deliver "kista" when "låda" is left.
   - FX_R10.02 needs each goal type "with its settings", so it is only partly shown until this is.
   - **Missing:** another cargo left in the goal's zone, and the goal still pending.

4. **FX_R10.04.17: "a certain pickup or a certain cargo" is not shown for either half.** Severity: **Brist**.
   - The cargo half: `MissionCargoTest.thePlayerHasACargoWhileItsTetherHoldsIt` (lines 176-200) holds only the cargo the condition names.
   - The pickup half: `MissionEventTest.thePlayerHoldingAPickupHolds` (lines 389-398) and `MissionActionTest.aPickupIsGivenAndTakenAway` (lines 257-283) each have only one pickup.
   - Faults F17 (any cargo held) and F18 (any pickup held) each pass all 390 sim tests. The probe for F17 confirms that it changes behaviour.
   - This requirement was "in progress" at part 1, so its pickup half is audited here for the first time.
   - FX_R10.04 cites `thePlayerHasACargoWhileItsTetherHoldsIt` and needs this condition too.
   - **Missing:** holding one cargo, or one pickup, while the condition names another, and the condition does not hold.

5. **FX_R10.04 is marked done while one choice of its table is still in progress.** Severity: **Brist**.
   - FX_R10.04 says events have the form when–if–do "with the choices in the table" (`krav.yaml:1233-1238`).
   - FX_R10.04.32, "play a sound or change the music", is still `pågår` (`krav.yaml:1425-1430`). The music half waits for W9.
   - At part 1 this audit kept FX_R10.04 in progress because two of its choices were not built (`krav-uppdrag.md:88`). Now those two are built, but this one is not.
   - This is the same case as FX_R10.09 at part 1. Either set FX_R10.04 back to `pågår` until FX_R10.04.32 is done, or record the customer's word that it may be done without music.

6. **ADR 0068 claims more than the tests show.** Severity: **Brist**.
   - Line 61 says "the key hooks the nearest cargo within the tether's length". No test has two cargo within reach, and fault F9 (the first cargo, not the nearest) passes all 390 sim tests.
   - Line 27 says "an event opens and closes a door at its speed". Only one speed is tested (finding 1).
   - Line 27 also says "nothing may start where a door can come", and line 17 names checkpoints among the things that may not.
     - The test shows only a start point.
     - Fault F5 lets a checkpoint lie in a door's path and passes all 390 sim tests. A checkpoint is the one place judged apart from the level, in `MissionRules`.
   - Line 68 says Deliver needs "each cargo it names", and that `maxDamage` 0 means "any". Faults F15 and F16 pass the cited tests, since every Deliver goal in the tests names one cargo and takes no damage under a 0 limit.
   - Line 41 says the object is back "the step after it was shot to pieces". `ResetTest` (line 158) asserts only that it is back later, not in that step.
   - **Fix:** narrow the claims, or add the tests.

7. **FX_R06.04.08: a gamepad player cannot use the tether.** Severity: **Notering**.
   - The requirement is shown on the keyboard, and `InputMapperTest.theTetherHasAKeyOfItsOwnForEachPlayer` shows that.
   - ADR 0068 line 50 says gamepads have no button for it yet.
   - Player 3 in the shipped settings is on a gamepad, so that player cannot carry cargo. This belongs to FX_R02.05 and FX_R02.06, which are still in progress. It must not be lost there.

8. **A closing door's hold for ships is not shown by any test.** Severity: **Notering**.
   - ADR 0068 line 15 says a closing door stops while a ship would lie in its way.
   - The test shows it for a stone only. Fault F2 (ships ignored) passes the cited tests and the chaos run.
   - My own probe, a ship drifting through a door that closes on it, found no difference either. Either wall collisions already push the ship clear, or the probe missed the case. I cannot say which.
   - This is not part of FX_R07.03.06's text, so it does not change the verdict.

## Requirements left in progress

| Requirement | Why it is not done yet |
|---|---|
| FX_R07.13 | Fairly left in progress. Flags and balls come with W8's modes, and whether every object a mission names should be put back without being marked is a question for the customer (ADR 0068 line 43). The rule itself is shown for loose objects, containers and cargo (destroyed, blown up, beyond a soft edge; F8 caught) |
| FX_R10.04.32 | The music waits for W9; see finding 5 |

`README.md` "Det här fungerar" did not change in these commits and makes no claim about doors, cargo, the tether or missions. No other W7 wave document was added. ADR 0068 is audited above (finding 6).
