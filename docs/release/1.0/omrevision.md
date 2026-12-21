# Release 1.0: the re-audit (stream C)

Made 2026-12-21 on branch `rel-c`, from main at `693c59f2`, for `docs/adr/0131`. It goes through the requirements that `docs/release/1.0/lage.md` lists as built later or with incomplete evidence, and asks of each part of the requirement's text: which test shows it, and does that test fail when the part is broken in the production code?

**How a fault was planted.** Each fault is a small change to production code (named by file and what it does), planted, the named tests run with `--rerun`, the failure read from the test report, and the code restored; `git status` showed no production file changed after each run. To save time several faults were planted at once when they lie in different places and are meant for different tests; the failure message says which fault a test met. A fault that left its test passing is listed too, with what replaced it.

**Verdicts.** *Shown whole*: every part of the text has a test that a planted fault fails. *Shown in part, the rest needs a person*: a `manuell:` line is proposed for `docs/release/1.0/grindrapport.md`. *Not shown*: what is missing is named. This document changes no status: `docs/krav/krav.yaml` is the integrator's (proposals at the end).

The requirements' own text stays Swedish, as in the register.

## The 23 requirements whose missing part was built later

| Req. | Part of the text | Tests | Planted fault → failure | Verdict |
|---|---|---|---|---|
| FX_R02.10 | Back after 2 s at the base, protected 2 s until it fires | `RespawnTest.aDestroyedShipComesBackAfterTwoSecondsAtItsBaseAndIsProtectedUntilItFires` (marked before) | F36 `Respawns`: the `Respawned` event not told → `IndexOutOfBoundsException: Index 0 out of bounds for length 0` | **Shown whole** |
| | … or at the latest checkpoint (W5 pads, W7 mission checkpoints) | `LevelWorldTest.aShipComesBackOnTheCheckpointPadItLastLandedOn`, `MissionActionTest.aCheckpointSavesTheMissionAndTheShipComesBackThere` | F01 `Respawns.place`: a checkpoint's place ignored → "not at a start point ==> expected: <-1> but was: <0>"; "expected: <1100.0> but was: <300.0>" | |
| FX_R03.02 | Acceleration = engine force / total mass of hull, equipment, fuel | `EquipmentTest.aShipAcceleratesByItsEngineOverTheMassOfHullEquipmentAmmunitionAndFuel`, `MatchTest.theAccelerationIsTheEngineForceOverTheTotalMassWithTheFuelInIt` (marked before) | — (shown before) | **Shown whole** |
| | … ammunition | the same `EquipmentTest` | F03 `Ships.mass`: the rounds weigh nothing → "expected: <14.0> but was: <13.0>" | |
| | … cargo: a tethered cargo and carried crystals | `TetherTest.aCargoDragsTheShipAsTheirMassesTogether`, `TeamModesTest.aCrystalBroughtHomeScoresAndItsCarrierIsHeavierUntilThen` | F04 `Tethers`: the cargo's mass taken as 100 → "the engine moves both masses … expected: <0.6875> but was: <0.9954…>"; F02 `Ships.mass`: the crystals' mass dropped → "the carrier is heavier ==> expected: <19.0> but was: <11.0>" | |
| FX_R03.03 | Size decides the hit area | new `ShipSizeTest.aShotThatPassesASmallShipHitsALargeOneInTheSamePlace` | F05 `Combat`: every ship hit as a fighter (radius 6) → "the large ship is hit ==> expected: <1> but was: <0>" | **Shown whole** (the radar part built: `docs/adr/0135`) |
| | … the collision shape | `MatchTest.theShipClassDecidesHowFastTheShipTurnsAndHowBigItIs` (marked before) | — (shown before) | |
| | … how it shows on the radar: **built** (`Radar`: a ship's mark grows with the square root of its radius over the smallest ship's, at most twice) | new `RadarShipMarkTest.aLargerShipHasALargerMarkOnTheRadarThanASmallerOne` | G02 `Radar`: every ship given the smallest ship's mark → "the bomber's larger mark ==> expected: <4.618…> but was: <4.0>" | |
| | … how the camera frames it | `MotherShipCameraTest.onlyALargeEnemyShipWithinFightingDistanceCounts` | G03 `AutoZoom`: every enemy mother ship counts as large → "expected: <552.0> but was: <1444.4>" | |
| FX_R03.08 | Hull mended on a pad | `LevelWorldTest.aShipLandedOnAPadOfItsTeamIsFilledUpAndMended` | F07 `World`: the pad mends nothing → "mended ==> expected: <100.0> but was: <89.99…>" | **Shown whole** |
| | Shield recharges after a pause | `CannonTest.theShieldTakesTheDamageFirstAndRechargesAfterAPause` | F24 `Combat`: no pause → "expected: <35.5> but was: <36.50…>" | |
| | Energy recharges and drives the shield | new `CannonTest.theShieldRechargesOnTheShipsEnergy` | F06 `Combat`: the shield draws no energy → "the shield's draw ==> expected: <99.916…> but was: <100.0>" | |
| | … and energy weapons | `CannonTest.everyShotCostsEnergyAndTheEnergyRechargesItself` (marked before) | — (shown before) | |
| FX_R04.07 | The pull never above surface gravity | `GravityTest.pullNeverExceedsSurfaceGravityAndFadesSmoothlyToZero` (marked before) | F29 `Bodies`: the pull grows inside the surface → "Property failed for seed 7 (case 1 of 40)" | **Shown whole** |
| | Sources without a surface have a core radius | `LevelWorldTest.aGravityPointPullsOrPushesWithoutABodyAndFadesToNothingAtItsRange` | F08 `GravityPoints`: no core → "in the core ==> expected: <50.0> but was: <200.0>" | |
| FX_R04.11 | Bodies: collide, bounce | `CollisionTest.anObjectFallingOnABodyBouncesAndStaysOutside` | F17 `Mover`: a body gives no bounce → "the stone should have bounced off the surface" | **Shown whole** |
| | … land on | `LandingTest.aSlowUprightTouchdownLandsTheShipAndItStaysWhereItTouched` | F09 `Landing`: a ship lands 50 e above the surface → "it sits on the surface ==> expected: <5306.0> but was: <5356.0>" | |
| FX_R04.19 | Out along the normal, never left inside a wall | `CollisionTest.nothingIsEverLeftInsideAWallAtAnySpeedOrAngle` | F22 `Mover`: contact found a radius late, and no push out at the end of the step → "Property failed for seed 11 (case 1 of 300)" (contact a radius late alone left it passing) | **Shown whole** |
| | Bounce and friction by the wall's material | `LevelWorldTest.aWallsMaterialSetsHowMuchBouncesBackAndHowMuchItRubsOff` | F10 `Mover`: the material's bounce ignored → "rubber ==> expected: <-180.0> but was: <-100.0>" | |
| FX_R04.20 | Moving objects by momentum and mass, the heavy one moved less | `LooseCollisionTest.twoStonesBounceOffEachOtherByMomentumAndMass`, `…aStoneThrownAtAShipPushesItByItsMomentumAndHurtsIt`, `…aShipFlyingIntoAStonePushesItAway`; between ships `DamageTest.shipsBounceApartByMassAndTheHeavyOneIsMovedLess` (marked before) | F11 `LooseCollisions`: equal masses → "no momentum made or lost ==> expected: <2000.0> but was: <6500.0>"; "the light ship flies off faster than the stone came: 225.0". The third passed F11; F11b, a ship and a loose object do not collide → "one impact, then apart ==> expected: <1> but was: <0>" | **Shown whole** |
| FX_R07.03.01 | Planet, moon: radius, surface gravity, falloff, range | `GravityTest.pullFollowsSurfaceGravityRadiusAndFalloff`, `GravityTest.theFadeCoversExactlyTheLastFifthOfTheRange` | F12 `Bodies`: falloff fixed at 2 → "expected: <40.0> but was: <20.0>"; F13: no fade → "fading has begun" | **Shown whole** |
| | … orbit | `RailsTest.aBodyStartsWhereItsPhaseSaysAndFollowsItsCircle` | F14: the orbit's phase ignored → "expected: <5000.0> but was: <7000.0>" | |
| | … sling bonus | `SlingBonusTest.aShipThatSwingsAroundTheBodyGetsTheBonusOnceWhenItLeaves` | F15 `SlingPassages`: the gain a thousandth → "a gain worth having: 0.045…" | |
| | … atmosphere | `AtmosphereTest.aLooseObjectInTheShellLosesSpeedByTheDragAndOneOutsideItNone` | F16: no drag → "slowed by e^(-drag·t) ==> expected: <67.03…> but was: <100.0>" | |
| | … a fixed surface | `CollisionTest.anObjectFallingOnABodyBouncesAndStaysOutside` | F17 (above) | |
| FX_R07.03.05 | Wall: bounce, friction, damage (marked before) | `LevelWorldTest.aWallsMaterialSetsHowMuchBouncesBackAndHowMuchItRubsOff`, `LevelWorldTest.aWallsMaterialSetsHowMuchAHardContactHurts` | F10 (above) | **Shown whole** |
| | … destructible | `WornWallTest.shotsWearThePieceTheyStrikeUntilItBreaksOffAndThenTheOneBehind` | F18 `Terrain`: shots do not wear → "two seconds of fire: []" | |
| FX_R07.03.09 | Zone: gravity, drag, current, damage, no fire (marked before) | `LevelWorldTest.aZonePullsAndCarriesWhatIsInsideItAndNothingOutside`, `LevelWorldTest.aZoneHurtsAShipInsideItAndCanForbidFiring` | — (shown before) | **Shown whole** |
| | … trigger | `MissionEventTest.aShipGoingIntoAZoneAndAnObjectLeavingOneSetEventsOff` | F19 `Mission`: the zone trigger inverted → "expected: <[out, in]> but was: <[in]>" | |
| FX_R07.03.16 | Start point: direction | new `StartPointTest.aShipStartsAndComesBackFacingItsStartPointsDirection` | F20 `Respawns`: the heading ignored → "facing north again ==> expected: <1.5707…> but was: <0.0>" | **Shown whole** |
| | … team | `TeamModesTest.inTwoTeamsEachShipStartsAndComesBackAtAStartPointOfItsTeam` (marked before), new `StartPointTest` cases | F21: any team's start point serves → "team 1's next free start point, not team 0's ==> expected: <3> but was: <2>" | |
| FX_R07.14 | The next free start point of the team | new `StartPointTest.aShipWhoseStartPointIsTakenComesBackAtTheNextFreeOneOfItsOwnTeam` | F21 (above) | **Shown whole** |
| | none free: what stands in the way is pushed aside | new `StartPointTest.withNoStartPointOfItsTeamFreeAShipClearsItsOwnAndNeverTakesTheOtherTeams` | F21 → "its own start point ==> expected: <1> but was: <2>" | |
| FX_R07.10 | A shipped file missing or broken: its name and the error | `GameSessionTest.aMissingLevelIsNamedAndTheGameCanOnlyBeLeft` (marked before) | — (shown before) | **Shown whole, with a deviation to settle** (proposal below): the game cannot show a menu without its own files, so a broken shipped file ends on a screen that names it and can only be left |
| | An own level broken: named in the menu, no silent substitute | `GameSessionTest.anOwnLevelThatCannotBeReadIsNamedAndTheGameOpensWithoutIt` | G04 `GameFlow`: a broken own level not named → see `CC2` below | |
| FX_R11.26 | Every shipped level opens in the editor and is saved as own | `EditorWindowTest.everyShippedLevelOpensInTheEditorAndIsSavedAsOwn` (marked before) | — (shown before) | **Shown whole** |
| | … every shipped mission | new `ShippedMissionsAsOwnTest.everyShippedMissionOpensInTheEditorAndIsSavedAsOwnWithItsLevel` | G06 `EditorModel.write`: a mission not saved as own → "missions/ovningen.json ==> expected: <Sparad som banor/eget-0.json med uppdraget uppdrag/eget-0.json.> but was: <Banan är sparad som banor/eget-0.json, men inte uppdraget: >" | |
| FX_R13.02 | A results screen after every match and mission | `GameSessionTest.aPlayerStillFiringWhenTheMatchEndsDoesNotSkipTheResults`, `MissionMenusTest.afterALostMissionTheResultsOfferToTryAgainAndTheMissionStartsAnew`, `…afterAWonMission…`, `…aWinThatOpensTwoMissions…` (marked before) | G07 `GameFlow`: a finished match goes to the main menu → "expected: <Bruno (bot) vann> but was: <Fysix 2>"; "expected: <Provuppdraget: uppdraget misslyckades> but was: <Fysix 2>" | **Shown whole** |
| FX_R16.03 | The path ahead as a line; the rule set decides; on in Modern, off in Classic | `GameViewTest.thePredictedPathIsDrawnUnderModernRulesAndNeverUnderClassic` (marked before) | G08 `GameView`: the rule set ignored → "expected: <0> but was: <2>" | **Shown whole** |
| FX_R16.04 | Main menu: Play, Editor, Settings, Quit | `GameSessionTest.theMenusLeadFromTheMainMenuThroughADuelAndItsResultsToTheEnd` (marked before; its check of the editor row looked at the lab's row, `get(2)`, and now looks at `get(3)`) | G09 `GameFlow`: no editor row → "expected: <[Spela, Turnering, Flyglabb, Editor, …]> but was: <[Spela, Turnering, Flyglabb, Inställningar, …]>" | **Shown whole** |
| | Mode, level, ship and equipment | `MenuLookTest.theSetupShowsTheMatchAndEachPlayerOnACardOfTheirOwnAndTheStartAsAButton`, `TeamClassesGameTest.everyModeWithPlayersChoicesOffersEveryClassWithAllItsEquipmentFromTheStart` (marked before) | G15 `DuelSetup`: no ship row → see `CC2` below | |
| | Pause | `GameSessionTest.escapePausesAndWhilePausedNoGameTimePasses` | G10 `GameFlow`: Escape does not pause → see `CC2` below | |
| | Results | as FX_R13.02 | G07 (above) | |
| FX_R16.05 | Esc pauses in play | `GameSessionTest.escapePausesAndWhilePausedNoGameTimePasses` (marked before) | G10 (above) | **Shown whole** |
| | Esc goes back in menus | `GameSessionTest.escapeGoesBackFromEveryMenuAndTheProgramEndsFromTheMainMenu` | G11 `GameFlow`: Escape stays in the setup → see `CC2` below | |
| | The program ends from the menu | the same, and `GameSessionTest.theMenusLead…` | G12 `GameFlow`: the main menu's last row does not end the program → "expected: <true> but was: <false>" in both | |
| FX_R18.08 | 1 nothing left inside a wall | `CollisionTest.nothingIsEverLeftInsideAWallAtAnySpeedOrAngle` | F22 (above) | **Shown whole**: every item of the list has a sim test run in every build, without graphics |
| | 2 a wall one unit thin at the hard speed cap | `CollisionTest.aWallOneUnitThinStopsAnObjectAtTheHardSpeedCap` | F23 (the wall search covers only the start box) left it passing; F23b `Mover`: the sweep finds no wall edge → "passed through the fence from x=610.0, y=1108.1 at tick 15" | |
| | 3 shield before hull, recharge after a pause | `CannonTest.theShieldTakesTheDamageFirstAndRechargesAfterAPause` | F24 (above); F37 the `Damaged` event not told → "expected: <1> but was: <0>" | |
| | 4 a circular orbit holds | `GravityTest.aCircularOrbitAtTwoSurfaceRadiiHoldsForTenMinutes` | F25 `World`: loose objects pulled a fifth too hard → "orbit decayed to 428.57…" | |
| | 5 a start point in a wall or a body is an error | `LevelRulesTest.aStartPointInsideOrTouchingAWallIsAnError`, `…aStartPointInsideABodyIsAnError` | F26/F26b `LevelRules`: accepted → "[] ==> expected: <1> but was: <0>"; "[spawns[0]: gravity here is 250 e/s² …] ==> expected: <true> but was: <false>" | |
| | 6 the grid finds pairs across a cell border | new `LooseCollisionTest.twoObjectsOverlappingOnEitherSideOfACellBorderAreFound` | F11 (above) | |
| | 7 the slingshot gains behind a moving moon, not from a still body | `SlingshotTest.passingBehindAMovingMoonGainsSpeed`, `…passingABodyThatStandsStillKeepsTheSpeed` | F27: bodies in orbit stand still → "no gain passing 250.0 behind the moon"; F27b: gravity does extra work on what falls → "speed changed passing 300.0 from a still body ==> expected: <250.0> but was: <254.91…>" | |
| | 8 the same inputs give the same course | `DeterminismTest.theSameInputsGiveExactlyTheSameCourseOfEvents` | F28: an unseeded random number in a ship's motion → "the runs differ at tick 0" | |
| | 9 the pull never above surface gravity, fades to zero | `GravityTest.pullNeverExceedsSurfaceGravityAndFadesSmoothlyToZero` | F29 (above) | |
| | 10 the zoom's slack on a limit | `AutoZoomTest.lyingOnALimitTheZoomDoesNotSwingBackAndForth` (client-core) | G14 `AutoZoom`: no slack → "the planet still counts: 1508.80…" | |
| FX_R18.15 | The editor's interface with scene2d.ui and VisUI | new `ArchitectureTest.theEditorsInterfaceIsBuiltWithScene2dAndVisUi`, `…theEditorRulesCatchAPlantedInterfaceBuiltWithoutVisUi`; the look: `GameRenderTest.theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties` (marked before) | H02 `EditorSkin`: a label of scene2d.ui's own → "Rule 'code in …client.gdx.editor must not make a scene2d.ui widget that is not VisUI's (FX_R18.15)' was violated"; H04 the rule takes any widget for VisUI's → "Expected java.lang.AssertionError to be thrown, but nothing was thrown"; H05 the check counts any library as VisUI → "expected: <[com.kotcrab.vis.ui]> but was: <[]>" | **Shown whole** |
| FX_R18.19 | Events: object created (`Fired`, `Respawned`) | `CannonTest.aShotLeavesWithTheShipsVelocityPlusTheMuzzleSpeedAlongTheNose`, `RespawnTest.aDestroyedShipComesBack…` | F35 `Fired` not told → "expected: <1> but was: <0>"; F36 (above) | **Shown whole** |
| | … hit (`Collided`, `Damaged`) | `CollisionTest.aCollisionIsReportedWithWhatHitWhatAndHowHard` (marked before), `CannonTest.theShieldTakesTheDamageFirst…` | F37 (above) | |
| | … explosion | `ExplosionTest.aDestroyedShipExplodesWithOneWaveWhoseSizeFollowsItsMass` | F34 `Waves`: `Exploded` not told → "one wave per explosion, mass 10.0 ==> expected: <1> but was: <0>" | |
| | … landing | `LandingTest.aSlowUprightTouchdownLandsTheShipAndItStaysWhereItTouched` | F31 `Landing`: `Landed` not told → "[Collided[…]] ==> expected: <1> but was: <0>" | |
| | … goal met | new `MissionGoalTest.aGoalReachedIsToldAsAnEventInTheStepItIsReached` | F32 `Mission`: `GoalChanged` not told → "told in the step that reached it ==> expected: <[GoalChanged[tick=169, …]]> but was: <[]>" | |
| | … text to show | `MissionActionTest.showTextToldWithItsWords` | F33 `Mission`: `MissionText` not told → "expected: <[MissionText[tick=0, id=hello, …]]> but was: <[]>" | |
| | The events and the read-only view the only way out | `SimApiContractTest` (marked before), `ArchitectureTest.gameModulesShowOnlyTheirApi` | — (shown before) | |
| FX_R18.20 | Sandbox actions and tuning changes as recorded commands | `SandboxTest`, `ShipControlTest.aTuningCommandTakesEffectFromItsStepAndIsPartOfTheInput`, `ReplayTest` (marked before) | — (shown before) | **Shown whole** |
| | The editor's interventions: an event set off by hand is a command, and a test play's steps keep it | `MissionByHandTest.anEventSetOffByHandHappensWithoutItsTriggerOrConditionsAndIsSpentLikeAnyOther`, `CheckpointPlayTest.aTestPlayStartsFromACheckpointReachedAfterAnEventWasSetOffByHand` | F38 `Mission`: an event set off by hand ignored → "its trigger never came, its flag is not set ==> expected: <[rare]> but was: <[]>"; G13 `GameMatch.windTo`: the steps wound forward without their commands → "Provspelet når inte längre kontrollpunkten 1.6 s in …" | |
| FX_R19.06 | An error in the game loop: logged, back to the menu — **built** (`docs/adr/0135`): `GameSession.frame` and `panes` caught nothing | new `GameLoopErrorTest.anErrorInTheGameLoopIsLoggedOnceAndTheGameGoesOnAtTheMainMenu`; the lab: `LabSessionTest.anErrorWhileFlyingIsLoggedOnceShownAndNotRepeatedEveryFrame` (marked before) | G01 `GameFlow.fail`: the error thrown on → "java.lang.IllegalStateException: disken är full" | **Shown whole** |

## Nine with incomplete evidence

FX_R19.04 is stream D's, FX_R02.13 stream A's and FX_R08.03 the integrator's; the other six, and FX_R09.03:

| Req. | Part of the text | Tests | Planted fault → failure | Verdict |
|---|---|---|---|---|
| FX_R01.07 | Feel values in data files, changed without compiling, live in development mode | `ControlsAndPanelTest`, `LabSessionTest.everyRowOfThePanelCanBeChangedBothWaysWhileFlying` and the rest of the matrix's list (marked before) | — (shown before for the values in `tuning.json` and `audio.json`) | **Not shown whole**: values that set the feel are still in code (list below) |
| FX_R01.08 | Every level gives gravity a stated role, in its description | `ShippedLevelsTest.everyLevelSaysWhatGravityIsForAndIsBuiltForIt`, `…everyLevelsDescriptionNamesNoRoleForItsGravityButTheOneItsFileGives` (marked before) | — (shown before) | **Shown whole** |
| | … and it plays that way: Grottan (obstacle) | new `GravityRolesTest.inTheCaveAShipThatGivesNoGasFallsToTheFloorAndOneThatHoldsItsHeightBurnsFuel` | I01 `Gravity`: a level's even pull not felt → "the ship without gas fell to the cave's floor ==> expected: <ram-nere> but was: <>" | |
| | … Tvillingarna (sling) | new `GravityRolesTest.inTheTwinsAShipThatSwingsRoundAPlanetWithoutGasGetsTheSlingsSpeed` | I02 `SlingPassages`: no body gives its bonus → "the ship was slung ==> expected: <true> but was: <false>" | |
| | … Månringen (sling) | new `GravityRolesTest.inTheMoonRingAShipThatSwingsRoundThePlanetWithoutGasGetsTheSlingsSpeed` | I02 → "the ship was slung ==> expected: <true> but was: <false>" | |
| FX_R08.02 | Points 1–4 of the list in `kravspecifikation.md`: the ship, a point ahead, a large body near, a large enemy ship within fighting distance | `AutoZoomTest`, `MotherShipCameraTest`, `LabSessionTest.theCameraShowsTheWholePlanet…` (marked before) | — (shown before) | **Not shown**: points 5 (the locked target or the nearest threat) and 6 (points a mission points out) are not in `AutoZoom`. The game has no locked target. Proposal below |
| FX_R09.03 | Every mode can have a time limit: duel, race, waves, mission | `RespawnTest.whenTheTimeIsUpTheTeamWithTheMostLivesWinsAndEqualLivesAreADraw`, `RaceTest.whenARacesTimeRunsOutTheFastestFinisherWinsAndWithoutOneNobody`, `TeamModesTest.whenTheTimeIsOutTheMostPointsWinAndEvenPointsAreADraw` (marked before); `ComputerShipTest.thePlayersWinWhenTheyAreStillInTheMatchWhenTheTimeIsUp`, `MissionGoalTest.whenItsTimeIsUpTheMissionIsLostWithARequiredGoalStillToReach` (marked now) | K02 `EnemyWaves`: the time limit ignored; K03 `Mission`: the mission's own limit ignored → see `K` below | **Shown whole** in the simulation. In the menus the player chooses the time only for a team mode; a duel, a race and the waves take it from the rule set, a mission from its file |
| | … the five team modes of W8 | new `TeamTimeLimitTest.everyTeamModeEndsWhenItsTimeIsUp` | K01 `TeamPlay`: the time limit ignored → see `K` below | |
| FX_R11.15 | A level is one file another player's game reads | `DocumentTest.aLevelBuiltInTheEditorIsOneFileThatAnotherDocumentOpensAsTheSameLevel` (marked before) | — (shown before) | **Shown whole** |
| | … and another player's game offers and plays it | new `SharedLevelTest.aLevelSavedInOnePlayersGameIsOfferedAndPlayedInAnothersFromItsOneFile` | G05 `GameFlow`: the player's own levels not read at the start → see `CC5` below | |
| FX_R15.12 | A list of all sound, image and text material with source and licence | `AudioTest.theInventoryListsEveryFileTheGameShipsWith` (marked before) | — (shown before) | **Shown in part**: the font inside libGDX's jar, `lsans-15`, is now checked and recorded in `docs/material.md` (Liberation Sans, by libGDX's own source; not drawn by the game). Its licence text does not ship with it: a packaging decision (below) |

The faults whose failures are named only by batch above:

- **CC2** (four faults at once, each in its own place): G04 `GameFlow`: a broken own level not named → `GameSessionTest.anOwnLevelThatCannotBeReadIsNamedAndTheGameOpensWithoutIt`: "[] ==> expected: <true> but was: <false>". G10 Escape in a match does not pause → `GameSessionTest.escapePausesAndWhilePausedNoGameTimePasses`: "NullPointerException: … the return value of … Game.menu() is null". G11 Escape stays in the setup → `GameSessionTest.escapeGoesBackFromEveryMenuAndTheProgramEndsFromTheMainMenu`: "from the setup ==> expected: <Fysix 2> but was: <Duell>". G15 the setup's ship row empty and closed → `TeamClassesGameTest.everyModeWithPlayersChoicesOffersEveryClassWithAllItsEquipmentFromTheStart`: "expected: <6> but was: <1>" (`MenuLookTest.theSetupShows…` passed it).
- **CC5**: G05 `GameFlow.loadOwnLevels`: the own levels not read at the start → `SharedLevelTest`: "the other game offers the level ==> expected: <Tvillingarna (egen)> but was: <Tvillingarna>".
- **K** (three faults at once): K01 `TeamPlay`: a team mode's time limit ignored → `TeamTimeLimitTest.everyTeamModeEndsWhenItsTimeIsUp`: "battle is over when the time is up ==> expected: <true> but was: <false>"; `TeamModesTest.whenTheTimeIsOut…`: "over when the time is out ==> expected: <600> but was: <7200>". K02 `EnemyWaves`: the waves' limit ignored → `ComputerShipTest.thePlayersWin…`: "over when the time was up ==> expected: <240> but was: <911>". K03 `Mission.limitSteps`: a mission's own limit ignored → `MissionGoalTest.whenItsTimeIsUp…`: "expected: <2.0> but was: <-1.0>".

## FX_R18.02: the platform only through libGDX (new rule)

| Req. | Part of the text | Tests | Planted fault → failure | Verdict |
|---|---|---|---|---|
| FX_R18.02 | Graphics, sound, input and the window through libGDX: `client.gdx` and `desktop` use no AWT, Swing, JavaFX, LWJGL, Java Sound or ImageIO directly. No exception: no direct use was found (LWJGL is reached through libGDX's `backends.lwjgl3`, which the rule allows) | new `ArchitectureTest.theLibGdxModulesReachThePlatformOnlyThroughLibGdx` | H01 `desktop/Window`: asks AWT for the screen size → "Rule 'code in net.force2dev.fysix2.desktop must not reach the platform past libGDX (FX_R18.02)' was violated (2 times): Method <…Window.screen()>…" | **Shown whole** |
| | One planted violation per ban, reported by name | new `ArchitectureTest.thePlatformRuleCatchesEveryPlantedWayPastLibGdx` over `archtest.planted.gdx.PlatformBypass`: `usesAwt`, `usesSwing`, `usesJavaFx`, `usesLwjgl`, `usesJavaSound`, `usesImageIo` (a JavaFX stand-in, `javafx.application.Platform`, as LWJGL's) | H03 the rule forgets JavaFX → "the rule did not report the planted violation 'usesJavaFx'" | |

## FX_R19.02: the step time with eight live waves

`StepTimeTest.aStepTakesAtMostFourMillisecondsOnAverageUnderFullLoad` timed the full load twice, without waves and with eight live pressure waves, but asserted the 4 ms only for the first. The decision is ADR 0131, row W4.G3 (on branch `rel-e`); the requirement's text is to name the eight live waves. The test now asserts the limit for the run with waves too, and that eight waves were live (seven or more after a step on average, as one ends and the next is set off).

| Req. | Part of the text | Tests | Planted fault → failure | Verdict |
|---|---|---|---|---|
| FX_R19.02 | A step at most 4 ms on average at the full load | `StepTimeTest.aStepTakesAtMostFourMillisecondsOnAverageUnderFullLoad` (marked before; run by `./gradlew perf`) | — (shown before) | **Shown whole** on this computer (2026-12-21, with other streams building on the same computer: 1.734 ms without waves, 1.537 ms with eight live waves, 8.0 live after a step on average) |
| | … with eight live pressure waves | the same test, its new assertions | J01 `Waves.step`: each live wave does 400,000 square roots more a step → "… The same load with eight live waves (8.0 live after a step on average; 32 set off): **6.261 ms** on average (at most 4.0 ms, FX_R19.02). ==> expected: <true> but was: <false>" | |

## FX_R01.07: the feel values still in code

Read 2026-12-21. The lab's tunings (`assets/data/tuning.json`) and the sound's (`assets/data/audio.json`, `docs/adr/0101`) hold most values, and the lab changes them while it runs. `Blasts` is gone (`docs/adr/0046`). These remain in code:

| Where | Value | Feel value? |
|---|---|---|
| `GameView.MARGIN` | 1.2: the room the shared camera leaves round the ships | **Yes**, the shared camera's framing |
| `GameView.ZOOM_DOUBLING_SECONDS` | 0.6: how fast the zoom keys zoom | **Yes** |
| `GameView.fixedHalf` | `camera.openView × 2`: the Classic rules' fixed view | **Yes**, the view of Classic |
| `GameView.update` | 0.25 to 8: the player's own zoom factor's limits | A range of a setting, not a feel value |
| `GameView`, the pace while firing | 0.5: the requirement's own number (FX_R08.16, "halv hastighet") | No, fixed by a requirement |
| `GameView.MAX_PARTICLES` | 20,000: FX_R05.01.03's number | No, fixed by a requirement |
| `GameView` aboard a mother ship | `fightDistance / 2` round the ship | Derived from a tuned value |
| `GameView.JUMP_FLASH`, `PATH_POINTS`, `STILL`, `SAME_PLACE` | the jump's flash 2.5 radii, the path's 60 points, two numerical limits | Look and arithmetic, not feel |
| `AudioDirector`, lines 625–626 (not edited: stream B's) | the engine's volume `0.25 + 0.75 × throttle`, its pitch `0.8 + 0.5 × throttle`, `+ 0.3` with the afterburner | **Yes**, the engine's sound |
| `AudioDirector`, line 722 | sound fades to nothing over twice the half width of the view | **Yes**, how far sound carries |
| `AudioDirector.VOICES`, `LOWEST_PITCH` | 32 voices (FX_R15.08's number); pitch 0.5 to 2 | No: a requirement's number and a limit |
| `InputMapper` | the gamepad's dead zone 0.2 | A control setting, untried without a gamepad |

Moving the six feel values means a tuning format step (version 10 with a migration and an old example file) and two names in `audio.json`, with an ADR. Stream C did not do it: `tuning.json` and `AudioDirector` are edited by other streams in this release, and a format step from two streams at once would collide. **Proposal for the integrator:** move them in one commit after the streams are merged, or reword FX_R01.07 to the values the lab tunes and leave these six as named constants.

**Moved (stream G, 2026-12-21):** the six, the shake's fall-off and `AutoZoom`'s `MARGIN` and `WALL_VIEW` are now named values in `audio.json` (format 2) and `tuning.json` (format 10), with the numbers the code had (`docs/adr/0137`).

## Proposed `manuell:` lines for `docs/release/1.0/grindrapport.md`

One line each: what a person must judge. FX_R02.04 and FX_R02.06 cannot be judged without a gamepad, which the customer does not have (`docs/adr/0131`).

| Req. | `manuell:` line |
|---|---|
| FX_R01.04 | Two people play a duel at one computer, on one keyboard and then in split screen, and find that each can follow and fly their own ship. |
| FX_R02.04 | With a gamepad: the trigger gives gas without steps, and both steering modes, left/right and "point there", turn the ship as the class allows. (No gamepad: open.) |
| FX_R02.06 | Two players share the keyboard in a duel without keys blocking each other; with gamepads, four play at once. (Four without gamepads cannot be tried.) |
| FX_R01.05 | A person who does not program builds a playable level in the editor in about fifteen minutes, saves it and plays it from the menu. |
| FX_R11.01 | In the editor, a person goes from editing to a test play started at a chosen place and back, and finds each switch quick (under two seconds). |
| FX_R05.01 | The game runs smoothly (60 frames a second, no visible stutter) in a full battle with many objects of all three levels on the screen. |
| FX_R05.01.01 | With about 200 ships, cargo, asteroids, mines and parts in play, the game stays smooth. |
| FX_R05.01.02 | With about 2,000 shots, missiles, scrap and splinters in play, the game stays smooth. |
| FX_R05.01.03 | With the particles at 100 % in a large explosion, the game stays smooth. |
| FX_R05.13 | A person moves an asteroid with shots, the engine's jet, a pressure wave and a push, and uses it once as a weapon or a tool. |
| FX_R07.02 | A small level of one screen and a large one (100,000 e wide) both play the same way: the ship handles alike, and the camera and the radar help on the large one. |
| FX_R14.16 | With distortion, shake, flashes and particles each at 0 %, a whole match is played without missing anything needed to play. |

Among the 23 and the seven above, no part needs a person beyond these; FX_R03.03, FX_R08.02 and FX_R19.06 change what a player sees, and the customer's play session will see them.

## Proposals for `docs/krav/krav.yaml` (the integrator decides)

| Req. | Proposal | Why |
|---|---|---|
| FX_R02.10, FX_R03.02, FX_R03.03, FX_R03.08, FX_R04.07, FX_R04.11, FX_R04.19, FX_R04.20, FX_R07.03.01, FX_R07.03.05, FX_R07.03.09, FX_R07.03.16, FX_R07.14, FX_R11.26, FX_R13.02, FX_R16.03, FX_R16.04, FX_R16.05, FX_R18.08, FX_R18.15, FX_R18.19, FX_R18.20, FX_R19.06, FX_R01.08, FX_R09.03, FX_R11.15, FX_R18.02 | status `klar` | Shown whole above, each part by a test a planted fault fails |
| FX_R19.02 | text: "Ett simuleringssteg ska i snitt ta högst 4 ms vid samma last som FX_R19.01, även med åtta levande tryckvågor." Status `klar` | ADR 0131 row W4.G3; the test now asserts both runs |
| FX_R07.10 | text: "Om en banfil saknas eller är trasig ska spelet visa filens namn och felet. En egen bana som inte går att läsa tas bort ur valen och nämns i huvudmenyn; saknas eller är en av spelets egna filer trasig visar spelet en felskärm som namnger den och går bara att avsluta. Ingen tyst reservbana." Then `klar` | What is built and tested: without its own files the game has no menu to go back to |
| FX_R08.02 | text: "Zoomen ska räknas automatiskt så att intressepunkterna 1–4 i listan ryms i bilden med marginal. Närmaste fiende och uppdragets mål pekas ut av radarns pilar (FX_R08.14)." Strike points 5 and 6 from the list in `kravspecifikation.md`. Then `klar` | The game has no locked target; the nearest enemy and a mission's goals are shown by the arrows at the edge (FX_R08.14, FX_R10.08). Building 5 and 6 into the camera now would change the view of every match the customer has played, unseen |
| FX_R01.07 | keep `pågår` until the six values are moved, or reword (above) | Six feel values in code |
| FX_R15.12 | keep `pågår` until the packaging decides on `lsans-15` (leave the two files out of the packaged jar, or ship the Liberation fonts' licence) | The font's licence does not ship with it |
| FX_R01.04, FX_R02.04, FX_R02.06, FX_R01.05, FX_R11.01, FX_R05.01, FX_R05.01.01–.03, FX_R05.13, FX_R07.02, FX_R14.16 | `manuell: docs/release/1.0/grindrapport.md` with the lines above | Only a person can judge |
