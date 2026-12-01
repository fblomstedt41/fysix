# Chapters FX_R01–R03

Audited at commit `c8a08f5`, in a private clone (`scratchpad/audit/clone-1`). Every planted fault was made in the clone, run against the narrowest task that holds the tests concerned, and removed with `git checkout -- .` before the next one. The clone is clean at the end. The verdicts below come from the Gradle console (`FAILED`, `BUILD SUCCESSFUL`, test names). For runs that passed, I checked in the log that the module was recompiled and its `test` task ran. `kravCheck` was green: 409 requirements, 93 done, 127 cited by tests, so the matrix matches `krav.yaml`.

Counts for my 42 requirements: 10 `klar` (5 shown, 5 partly shown, 0 not shown), 14 `pågår`, 18 `planerad`, 0 `struken`.

## Requirements

Fault labels (F…) are explained in the evidence column. "Caught by X" means the named test failed with the fault in place.

| ID | Prio | Wave | Status | Verdict | Evidence |
|---|---|---|---|---|---|
| FX_R01.01 | Ska | W1 | pågår | Waits for a human check | `manuell:` W1 `grindrapport.md` line 169: question 2 is unanswered and there is no "godkänt av" line, so `pågår` is correct. No question in the W2 or W3 protocols (finding 13). |
| FX_R01.02 | Ska | W1 | pågår | Waits for a human check | Same document, question 3 unanswered. The status is correct. |
| FX_R01.03 | Ska | W4 | planerad | Partly built already | Ships and shots have mass. Ships collide by mass (`DamageTest`). Loose objects stop shots but are not pushed (`docs/adr/0023`). Level C particles are exempt under chapter 5. |
| FX_R01.04 | Ska | W3 | pågår | Matches omfang | `DuelLevelsTest.everyDuelLevelCanBePlayedByTwoToFour…` and `InputMapperTest.twoPlayersShareTheKeyboard…` each show part of it. What remains is T1, a human check. Tags OK. |
| FX_R01.05 | Ska | W5 | planerad | Not started | No editor module (`settings.gradle.kts`). |
| FX_R01.06 | Ska | W1 | pågår | Waits for a human check | W1 question 4 unanswered. The status is correct. |
| FX_R01.07 | Ska | W1 | pågår | Built in part; the "remains" list is out of date | The lab panel changes `tuning.json` values while the lab runs (`LabSessionTest`). The list in W1 `omfang.md` line 49 is incomplete (finding 10). |
| FX_R01.08 | Bör | W5 | planerad | Not started | `LevelDef` has no field for the role gravity plays. |
| FX_R01.09 | Ska | W7 | planerad | Partly built already | Duel against the simple bot (FX_R12.13). No missions yet. |
| FX_R01.10 | Ska | W10 | planerad | Not started | Only the determinism groundwork exists (FX_R04.03). |
| FX_R01.11 | Ska | W7 | planerad | Not started | – |
| FX_R02.01 | Ska | W1 | klar | **shown** | Three `ShipControlTest` tests. The class's maximum turn rate is also checked by `MatchTest.theShipClassDecidesHowFastTheShipTurns…` (150 − 6.875°). **F1a:** `Ships.java:187`, stop time `shipTurnStop * 2`. Caught by `turningReachesFullRateWithinATenthOfASecondAndStopsWithinAHalfTenth`. **F1b:** `Ships.java:164`, class turn rate raised to at least 300. Caught by `MatchTest.theShipClassDecides…` but not by any R02.01 test. Data: ramp 0.1 s, stop 0.05 s, 300 °/s, as in chapter 21. |
| FX_R02.02 | Ska | W1 | klar | **partly shown** | `ShipControlTest.thrustIsAddedToTheVelocityAndNeverReplacesIt` runs only under the soft-cap rules. **F2a:** `SpeedLimits.java:37–42`, soft-cap branch turns the velocity toward the heading. Caught by `thrustIsAdded…` and `inOpenSpace…`. **F2b:** the same fault in the Classic branch, `SpeedLimits.java:26–29`. **Not caught** by `:sim:test` (157 tests), `:session:test`, `:ai:test`, `:client-core:test` or `:lab:test`. Finding 1. |
| FX_R02.03 | Ska | W1 | klar | **shown** | `ShipControlTest.rotationIsMeasuredPerSecondOfGameTime`. That moves do not depend on the frame rate is shown by `session` `MatchTest` (tagged FX_R04.01/04.03). **F3a:** `Ships.java:192`, heading += rate/60 per step. Caught by `rotationIsMeasured…` and two others. **F3b:** `Match.java:148`, two steps per frame whatever the time. Caught by `oneSecondOfRealTimeIs120StepsWhateverTheFrameRate`, `atMostEightSteps…` and `alphaTells…`. |
| FX_R02.04 | Ska | W3 | pågår | Matches omfang | `InputMapperTest.aGamepadGivesThrottleWithoutSteps…`. "Point there" turns at the class's maximum rate (`Ships.java:179–182`; `ShipControlTest.pointThere…`). What remains is T2. |
| FX_R02.05 | Ska | W3 | pågår | Omfang incomplete; README claim not proven | Keys can be changed per player in the settings (`InputMapperTest`, `FormatsTest`). Rebinding through the menu is tested for player 1 only. **F205:** `GameFlow.java:371`, rebinding always changes player 1. **Not caught** by `:client-core:test`. Findings 8 and 16. |
| FX_R02.06 | Ska | W3 | pågår | Matches omfang | Two players on one keyboard, and four gamepads in the logic. T1 and T2 remain. |
| FX_R02.07 | Ska | W3 | klar | **partly shown** | `GameSessionTest.theSettingsChangeAtOnce…` opens only "Styrning, spelare 1". `InputMapperTest.everyKeyCanBeChanged…` checks `keyFor`, which is not what the menu shows. **F7:** `SettingsEditor.java:134`, every player's controls menu shows player 1's keys. **Not caught** by `:client-core:test` (113 tests). Finding 2. |
| FX_R02.08 | Ska | W3 | klar | **shown** | Four `DamageTest` tests. **F8a** (the earlier audit's P1b, rebuilt): `Mover.java:264` and `World.java:256`, so that above 80 e/s the damage uses the whole speed. Now caught by `anObliqueHitIsHurtByTheSpeedTowardTheWallOnly` (46.6 expected, 60.0 got). **F8b:** `Mover.java:256`, wall restitution × 0. Caught by `aWallIsFreeToTouchSlowly…` ("it bounced"). Data: threshold 80 and bounce 0.5 match chapter 21. The factor is 0.5, not 0.2; this is listed for the customer (finding 17). |
| FX_R02.09 | Ska | W3 | klar | **shown** | `DamageTest.aDeadlyWallDestroys…`, `FormatsTest.aLevelWrittenInVersionTwo…`, `RespawnTest.aProtectedShipDoesNotLandOnADeadlyWall…`. **F9:** `Rules.java:58`, the level's `deadlyWalls` ignored in matches. Caught by both the `DamageTest` and the `RespawnTest` case. No shipped level has deadly walls. A protected ship bounces off them (`docs/adr/0035` line 44). |
| FX_R02.10 | Ska | W3 | pågår | Matches omfang | `RespawnTest`: back after 240 steps at its own start point, protected for 2 s, and firing ends the protection. Checkpoints come in W5/W7. |
| FX_R02.11 | Ska | W2 | pågår | Earlier wave's "remains" line is stale | `LandingTest` (6 tests). W2 `omfang.md` line 34 promised "skada vid hård landning (W3)", but no W3 document mentions FX_R02.11. Finding 9. |
| FX_R02.12 | Ska | W5 | planerad | Not started | No pads in the level format. |
| FX_R02.13 | Ska | W3 | pågår | **Omfang line wrong** | Pause stops the simulation (`GameSessionTest`, `DuelSessionTest`). W3 `omfang.md` line 40 says only "Musik och andra tidräknare som kommer" remain, but two timers already run on the frame clock. Finding 6. |
| FX_R02.14 | Ska | W3 | klar | **partly shown** | `ControlsAndPanelTest.aOneOff…`, `InputMapperTest.aOneOffAction…`, `GameSessionTest.aPlayerStillFiring…`. **F14a:** `Controls.java:35`, a held lab key is pressed again every frame. Caught by `aOneOffControlActsOncePerPressHoweverLongItIsHeld`. **F14b:** `InputMapper.java:211`, a held gamepad Start/Back counts on every frame. **Not caught** by `:client-core:test`. **F14c:** `InputMapper.java:148`, the key-repeat guard removed. Not caught, but harmless (finding 12). Finding 3. |
| FX_R02.15 | Bör | W2 | klar | **partly shown** | `ControlsAndPanelTest.theRetroControl…` and `LabSessionTest.theFlightAid…` cover the flight lab only. **F15a:** `Controls.java:76`, the lab's retro control aims forward. Caught by `theRetroControl…` and `LabSessionTest.withTheShippedValues…`. **F15b:** `InputMapper.java:358`, the duel's "Vänd mot färden" key aims forward. **Not caught** by `:client-core:test`. Finding 4. |
| FX_R02.16 | Ska | W7 | planerad | Not started | – |
| FX_R03.01 | Ska | W3 | klar | **partly shown** | Three `FormatsTest` tests (every field of `fighter.json`; the shape's 4 points are checked in `theShippedDataFilesAreValid`) and three `MatchTest` tests (mass, engine, turn rate and radius per class). **F1b** above is caught. **F31:** `Ships.java:128`, a ship starts with hull 100 whatever its class. **Not caught** by `:sim:test`, `:session:test`, `:ai:test` or `:client-core:test`. Every test class has hull 100, shield 50, energy 100 and fuel 100 (`TestWorlds.java:256–263`). Finding 5. |
| FX_R03.02 | Ska | W3 | pågår | Matches omfang | `MatchTest` (2200/21) and `FormatsTest` (11 and 200/220). Ammunition and cargo come in W4/W7. Fuel is used only by the afterburner (`Abilities.java:41`). |
| FX_R03.03 | Ska | W3 | pågår | **Omfang claim not proven** | Collision shape by radius: `MatchTest`. **F303:** `Combat.java:191`, the shots' hit circle capped at radius 6. **Not caught** by `:sim:test`. Yet `omfang.md` line 42 says "Storleken avgör träffyta" is built. Findings 7 and 14. |
| FX_R03.04 | Ska | W8 | planerad | Partly built already | The class file and per-class simulation exist. Only `fighter.json` ships. Chapter 3's masses (60/100/180/300) do not fit the shipped fighter's mass of 10 (finding 17). |
| FX_R03.05 | Bör | W5 | planerad | Not started | The HUD shows hull, shield, energy, fuel, speed, weapon and lives, but not mass (`GameView.java:400–406`). |
| FX_R03.06 | Ska | W5 | planerad | Partly built already | Fuel has mass. Equipment is folded into `mass`. `ammoCost` must be 0 (`DataChecks.java:78`). |
| FX_R03.07 | Ska | W5 | planerad | Partly built already | The setup row "skepp och utrustning" chooses afterburner or brake before the match (`DuelSetup.java:102–107`). Pads do not exist yet. |
| FX_R03.08 | Ska | W3 | pågår | Matches omfang | `CannonTest`: energy cost and recharge; the shield takes damage first and recharges after 3 s. Repair on a pad comes in W5. That the shield draws on energy is not asserted (finding 15). |
| FX_R03.09 | Ska | W5 | planerad | Partly built; text differs from what is built | Fuel on or off is a rule-set flag (`RuleSet.fuel`). The text says a level sets it, with three levels. |
| FX_R03.10 | Kan | W8 | planerad | Not started | – |
| FX_R03.11 | Ska | W1 | klar | **shown** (by reference images, not by its tagged tests) | `CameraAndSceneTest.theShipOutlineTurnsWithTheHeading` (hard-coded triangle; checks only the nose and `closed`), `FlightLabRenderTest.theShipIsDrawnAsAnOutline…` (pixel count), `theFirstViewShows…` (ring and arrow). **F311:** `SceneBuilder.java:314`, the outline drops its last vertex. **Not caught** by `:client-core:test` or by the two R03.11 render tests. Caught by the FX_R18.06 reference tests: `lab.png` 178 px, `lab-screen.png` 178 px, `lab-start.png` 69 px. Finding 11. |
| FX_R03.12 | Ska | W8 | planerad | Not started | – |
| FX_R03.13 | Kan | W8 | planerad | Not started | – |
| FX_R03.14 | Kan | W8 | planerad | Not started | Compatible with FX_R02.01, which rules out rotational inertia only by default ("som förval"). |
| FX_R03.15 | Ska | W5 | planerad | Partly built already | The tank is in the class file. Fuel is used by the afterburner (`Abilities.java:41`), not by thrust. No refuelling yet. |

## Findings

No blockers. No `klar` requirement in my chapters lacks evidence, and no code contradicts a `klar` text.

1. **Flaw. FX_R02.02 is shown only for the soft-cap rules.**
   - Under Classic (`rules.softCap == false`), thrust goes through `SpeedLimits.java:26–29`, a separate branch.
   - I replaced that branch with one that turns the velocity toward the heading, which overwrites the velocity's direction (F2b). All 321 tests in `sim`, `session`, `ai`, `client-core` and `lab` stayed green. Every Classic test thrusts along the existing motion.
   - Why it matters: Classic is a rule set players can choose in the setup. "Hastigheten får aldrig skrivas över" has no test on that path.
   - Fix: run `thrustIsAddedToTheVelocityAndNeverReplacesIt` under Classic as well.

2. **Flaw. FX_R02.07 is shown only for player 1's controls menu.**
   - `SettingsEditor.java:134` builds the rows of each player's controls menu.
   - Making every player's menu show player 1's keys (F7) passes all 113 `client-core` tests. Player 2's menu would then list Up, Left and "." while W, A and L-Shift are the keys in force.
   - Fix: open "Styrning, spelare 2" in `GameSessionTest` and check that it shows W, A, D and L-Shift.

3. **Flaw. FX_R02.14 is not shown for gamepads.**
   - `Game.java:117` polls the gamepads every frame. So the edge checks in `InputMapper.gamepad` (lines 208, 211 and 215–226) are what keep Start (pause), A (choose) and stick steps to one per press.
   - Dropping the edge check on Start/Back (F14b) passes `client-core`. Holding Start would then toggle pause on every frame.
   - Caveat: the text ends "oavsett hur länge **tangenten** hålls", and a strict reading limits it to keys. Under that reading the keyboard paths are shown (F14a caught), and this finding is a note.
   - Fix: hold a gamepad's Start over two `gamepad()` calls and expect one BACK.

4. **Flaw. FX_R02.15: the duel's retro key is untested.**
   - `Action.RETRO` (javadoc cites FX_R02.15) is on Down and S in the shipped settings, and `InputMapper.java:355–360` carries it out.
   - Making it aim along the motion instead of against it (F15b) passes `client-core`. Only the lab's `Controls` is tested.
   - Fix: a retro case in `InputMapperTest` with a moving ship.

5. **Flaw. FX_R03.01: per-class hull, shield, energy and fuel are not shown to reach the ship.**
   - Every `ShipDef` in the `sim` tests has the fighter's resources (`TestWorlds.java:256–263`).
   - A ship that starts with hull 100 whatever its class (F31, `Ships.java:128`) passes `sim`, `session`, `ai` and `client-core`. Mass, engine, turn rate and radius are shown per class; these four are shown only to be read from the file.
   - Why it matters: chapter 3's Defender has hull 300.
   - Fix: one test class with other hull, shield, energy and fuel values, checked in `status()` at the start and after a respawn (`refill`).

6. **Flaw. FX_R02.13: the "remains" line is wrong (`omfang.md` line 40).**
   - `GameMatch.java:81` counts `END_SECONDS` in frame seconds. This is the first W3 review's N4, still open.
   - `AudioDirector.java:119`, added in `58efdfd`, keeps the landing hold-off on the clock of frame seconds (`GameFlow.java:190`).
   - Both stop during pause. But at game speed 0.5 or 1.5 they do not follow simulation time, against "Alla tidräknare … på simuleringens tid". The line says only future timers remain.
   - Found by reading; not run.

7. **Flaw. FX_R03.03: `omfang.md` line 42 claims "Storleken avgör träffyta" as built, without proof.**
   - With the shots' hit circle capped at radius 6 (F303, `Combat.java:191`), `:sim:test` stays green.
   - The only size tests concern walls and start points.

8. **Flaw. README line 31 claims more than the tests show.**
   - The line says "tangentval för fyra spelare" is shown by `client-core`. But only player 1 is rebound through the menu.
   - F205 (`GameFlow.java:371`, rebinding always changes player 1) and F7 both pass `client-core`.

9. **Flaw. FX_R02.11: hard landings.**
   - W2 `omfang.md` line 34 left "skada vid hård landning (W3)". No W3 document mentions FX_R02.11, and no `LandingTest` asserts damage.
   - In the code, a ship lands at ≤ 60 e/s (`Landing.java:94`, `landing.maxSpeed`) and is hurt only above 80 e/s (`Combat.java:281`, `damage.wallThreshold`). A touchdown at 60–80 e/s therefore bounces without damage, while the text says "Hårdare landning ger studs och skada".
   - The gap follows from FX_R02.08's free low-speed touch. It needs either a precision for the customer or a decision.

10. **Flaw. FX_R01.07: the "remains" list in W1 `omfang.md` line 49 is stale.**
    - `58efdfd` added tuning numbers in code: `AudioDirector.java:31` (`QUIET_CONTACT = 20`) and `:37` (`LANDING_AGAIN = 1`). CLAUDE.md says "Avstämningsvärden i datafiler, aldrig som tal i koden".
    - Other feel values in code: `InputMapper` dead zones 0.2/0.5, `GameView` zoom and sparks, and `Ships.java:181` 0.9 (already listed).
    - The values in the ship class, weapon and rule-set files cannot be changed while the game runs. Only the lab's tuning values can.

11. **Note. FX_R03.11's own tests do not pin the polygon.**
    - `CameraAndSceneTest` uses a triangle written in the test and checks only the nose.
    - `theFirstViewShowsTheShipStandingOnThePlanet…` measures the ring and arrow of FX_R08.10, not the outline.
    - A dropped vertex is caught only by the FX_R18.06 reference images (ran `:client-gdx:renderTest --tests FlightLabRenderTest` with the display kept awake).

12. **Note. The repeat case in `InputMapperTest.aOneOffAction…` does not test the guard it describes.**
    - Removing `if (!heldKeys.add(key)) return;` (`InputMapper.java:148`) passes: actions are deduplicated by the held set, and menu presses by a set within the frame.
    - This is harmless in the real game. libGDX 1.14.2 turns a repeat into `keyTyped`, not `keyDown` (`DefaultLwjgl3Input.java:156`, read from the sources jar).

13. **Note. FX_R01.01, FX_R01.02 and FX_R01.06 have no planned way to close.**
    - They have been `pågår` since W1 on unanswered questions 2–4.
    - W2's protocol (line 81) says they are not asked again, and W3's protocol has no question for them.

14. **Note. FX_R03.03, camera framing.**
    - `AutoZoom` ignores ship size. Chapter 3 says "Ett stort skepp … får kameran att zooma ut".
    - The omfang counts only the ring (`GameScene.java:120`) as camera framing. With one class (radius 6) this has no effect until W8.

15. **Note. FX_R03.08: the shield's draw on energy (`Combat.java:333–338`) is not asserted.** In `CannonTest` the target never fires, so its energy is full. Found by reading; not planted.

16. **Note. FX_R02.05: the flight lab's keys cannot be changed in the settings.**
    - The fixed keys are at `desktop/.../Keys.java:13–33`. The class comment on line 8 says "made settable in W3", which is misleading.
    - The omfang precision covers only the menu keys. Whether the lab counts as "the game" is for the customer.

17. **Note. Chapter 21 values in my area.**
    - Match: acceleration 200, rotation 300 °/s, full rate after 0.1 s, length 12, hull 100, wall threshold 80, bounce 0.5, respawn 2 s plus 2 s.
    - Differ: fighter mass 10 (chapter 3: 100); shield 50, recharging 10/s after 3 s (chapter 21: 100, 15/s after 2 s); wall damage 0.5 per e/s (chapter 21: 0.2).
    - All the differing values are in `omfang.md` "Preciseringar" and in protocol decision I, awaiting the customer. None contradicts a requirement text.

18. **Note. Old text errors still open (first W3 review, N5 and N9).**
    - `omfang.md` line 28 says "tre krav från andra vågor", but FX_R02.08, FX_R02.09 and FX_R05.12 are W3.
    - README line 26 says "Skeppsklasser", but one class ships.
    - The lab's help says "Esc: avsluta" (`LabHud.java:132`), but Esc goes back to the menu.

19. **Note. The FX_R02.13 tag on `GameRenderTest.thePauseMenuIsDrawnOverTheMatchWithoutTheDisplays` is weak.** It is one image taken one paused frame after Escape (`RenderProbe.java:423–424`). It shows the menu more than it shows that time stopped.

## Not checked

- **Sound, feel, fun.** I cannot hear or feel anything. The feel half of FX_R01.01, 01.02 and 01.06 is unjudged.
- **Gamepads and keyboards.** No gamepad was used, and two people on one keyboard (T1) was not tried. The gamepad findings come from reading the code and planting faults in `InputMapper`, not from hardware.
- **The real window.** I did not run `./gradlew run` or `:desktop:smoke`. That libGDX sends no repeated `keyDown` is read from its source, not observed.
- **Render tests.** Run once, with fault F311 in place, for `FlightLabRenderTest` only. `GameRenderTest` was not run, and no render baseline was taken; I assume the gate report's green run.
- **Not run:** `labb`, `soak`, `quick`, `check`. I did not plant faults for the `pågår` or `planerad` requirements beyond F205 and F303.
- **Assumed, not probed:** a ship shoved into a deadly wall by another ship. The deadly walls trigger only on the ship's own contact (`World.java:262`).
- **Platforms:** macOS (M1) only, as the repo states.
