# Kravmatris

Genererad av `./gradlew kravGenerate` ur `krav.yaml` och testernas `@Krav`-märkning. Ändra inte för hand.

## Läget per våg

| Våg | Krav | Klara | Med test | Strukna |
|---|---|---|---|---|
| W0 | 10 | 8 | 3 | 0 |
| W1 | 56 | 31 | 48 | 1 |
| W2 | 18 | 12 | 18 | 0 |
| W3 | 59 | 37 | 57 | 0 |
| W4 | 30 | 15 | 29 | 0 |
| W5 | 50 | 29 | 50 | 0 |
| W6 | 15 | 10 | 13 | 0 |
| W7 | 80 | 0 | 0 | 0 |
| W8 | 40 | 1 | 1 | 0 |
| W9 | 25 | 0 | 0 | 0 |
| W10 | 22 | 0 | 0 | 0 |
| Senare | 4 | 0 | 0 | 0 |

## W0

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R18.01 | Ska | klar | – | `docs/waves/W0/grindrapport.md` |
| FX_R18.03 | Ska | klar | `ArchitectureTest.pureModulesHaveNoPresentationCode`, `ArchitectureTest.gameModulesShowOnlyTheirApi`, `ArchitectureTest.theBotTheMatchAndTheClientLogicUseNoLibraryFromOutsideTheGame`, `ArchitectureTest.theRuleForAModuleBuiltOnALibraryStillCatchesAnyOther`, `ArchitectureTest.presentationRuleCatchesThePlantedViolation`, `ArchitectureTest.packageLayoutRuleCatchesThePlantedViolation`, `ArchitectureTest.internalPackageRuleCatchesThePlantedViolation` | – |
| FX_R18.06 | Ska | klar | `FlightLabRenderTest.theLabAtItsStartZoomMatchesItsReference`, `FlightLabRenderTest.theLabZoomedOutMatchesItsReference`, `FlightLabRenderTest.theFirstViewOfTheGameMatchesItsReference`, `FlightLabRenderTest.theLabScreenWithMeasurementsAndPanelMatchesItsReference`, `RenderChainTest` | – |
| FX_R18.11 | Ska | pågår | – | `docs/waves/W0/grindrapport.md` |
| FX_R18.12 | Ska | klar | – | `docs/waves/W0/grindrapport.md` |
| FX_R18.13 | Ska | klar | – | `docs/waves/W0/grindrapport.md` |
| FX_R18.18 | Bör | pågår | – | – |
| FX_R18.21 | Ska | klar | `KravToolTest` | – |
| FX_R18.22 | Ska | klar | – | `docs/waves/W0/grindrapport.md` |
| FX_R18.25 | Ska | klar | – | `docs/waves/W0/grindrapport.md` |

## W1

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R01.01 | Ska | pågår | – | `docs/waves/W1/grindrapport.md` |
| FX_R01.02 | Ska | pågår | – | `docs/waves/W1/grindrapport.md` |
| FX_R01.06 | Ska | pågår | – | `docs/waves/W1/grindrapport.md` |
| FX_R01.07 | Ska | pågår | `ControlsAndPanelTest.clientValuesAreChangedByNameAndOthersAreLeftForTheSimulation`, `LabSessionTest.everyRowOfThePanelCanBeChangedBothWaysWhileFlying`, `LabSessionTest.aChangeInThePanelReachesTheSimulationAndTheDrawing`, `LabSessionTest.aTuningFileWithAnUnusedOrMissingValueIsAnErrorThatNamesFileAndValue`, `LabSessionTest.noAmountOfPressingInThePanelStopsTheLabAndStepsBackAreExact`, `LabSessionTest.aTuningFileFromTheEndOfWaveOneStillStartsTheLab`, `FormatsTest.aTuningFileFromWaveTwoGetsTheValuesOfWaveThree`, `FormatsTest.tuningValuesAreLookedUpByNameAndAMissingNameIsAnError`, `FormatsTest.aTuningFileFromBeforeWaveTwoIsBroughtUpWithTheValuesThatWaveAdded`, `SimApiContractTest.theSimulationNamesTheTuningValuesItUsesAndRefusesOthers` | – |
| FX_R02.01 | Ska | klar | `ShipControlTest.turningReachesFullRateWithinATenthOfASecondAndStopsWithinAHalfTenth`, `ShipControlTest.rightIsClockwiseAndLeftIsCounterClockwise`, `ShipControlTest.pointThereSteeringTurnsTheShortWayAndSettlesOnTheAim` | – |
| FX_R02.02 | Ska | klar | `ShipControlTest.thrustIsAddedToTheVelocityAndNeverReplacesIt`, `ShipControlTest.underClassicRulesThrustIsAddedToTheVelocityToo` | – |
| FX_R02.03 | Ska | klar | `ShipControlTest.rotationIsMeasuredPerSecondOfGameTime` | – |
| FX_R03.11 | Ska | klar | `CameraAndSceneTest.theShipOutlineTurnsWithTheHeading`, `FlightLabRenderTest.theShipIsDrawnAsAnOutlineNearTheMiddleOfTheScreen`, `FlightLabRenderTest.theFirstViewShowsTheShipStandingOnThePlanetWithReadableText` | – |
| FX_R04.01 | Ska | klar | `CameraAndSceneTest.betweenStepsTheCameraMovesOnWithTheShip`, `CameraAndSceneTest.betweenStepsEverythingThatMovesIsDrawnFurtherAlongItsWay`, `CameraAndSceneTest.betweenStepsABodyInOrbitIsDrawnFurtherAlongItsWay`, `GameSessionTest.betweenStepsTheGameDrawsTheShipsFurtherAlong`, `GameViewTest.betweenStepsAShotIsDrawnFurtherAlongItsWay`, `GameViewTest.betweenStepsTheSharedCameraMovesOnWithTheShipsItFrames`, `GameViewTest.betweenStepsTheSharedCameraMovesUpWithTheShipsItFrames`, `GameViewTest.betweenStepsAShipFlyingUpIsDrawnFurtherUp`, `GameViewTest.betweenStepsAShotFlyingUpIsDrawnFurtherUp`, `GameViewTest.betweenStepsATurningShipIsDrawnTurnedFurther`, `LabSessionTest.betweenStepsTheLabDrawsTheShipFurtherAlong`, `MatchTest.oneSecondOfRealTimeIs120StepsWhateverTheFrameRate`, `MatchTest.theCourseOfTheGameDoesNotDependOnTheFrameRate`, `MatchTest.atMostEightStepsAreTakenPerFrameAndTheBacklogIsDropped`, `MatchTest.alphaTellsHowFarIntoTheNextStepRealTimeHasCome`, `SimApiContractTest.simulationRunsAt120StepsPerSecond` | – |
| FX_R04.02 | Ska | klar | `CannonTest.aShotMovesWithTheVelocityItHasAfterTheStepsGravity`, `ShipControlTest.positionMovesWithTheNewVelocity` | – |
| FX_R04.03 | Ska | pågår | `MatchDeterminismTest.aMinuteOfABotDuelEndsInTheRecordedState`, `ArchitectureTest.simulationFormatBotsAndSessionAreDeterministic`, `ArchitectureTest.wallClockRuleCatchesEveryPlantedViolation`, `ArchitectureTest.threadRuleCatchesEveryPlantedViolation`, `ArchitectureTest.staticStateRuleCatchesThePlantedViolation`, `LabTest.theShippedLevelFlownTwiceWithTheSameControlsGivesTheSameCourse`, `MatchTest.theCourseOfTheGameDoesNotDependOnTheFrameRate`, `DeterminismTest.theSameInputsGiveExactlyTheSameCourseOfEvents`, `DeterminismTest.differentInputsGiveADifferentState`, `DeterminismTest.theStateAfterAFixedScriptMatchesTheRecordedReference`, `SandboxTest.sandboxCommandsArePartOfTheStateAndGiveTheSameCourseEveryTime`, `SimApiContractTest.theStateSumCoversTuningValuesAndTheSeed` | – |
| FX_R04.04 | Ska | klar | `ShipControlTest.aFieldAHundredThousandWideKeepsFullPrecisionAtItsFarEdge` | – |
| FX_R04.05 | Ska | klar | `FormatsTest.malformedLevelsAreRejectedWithTheOffendingEntry`, `LabTest.pullNeverExceedsSurfaceGravityAndIsZeroFromTheRangeOut`, `GravityTest.pullFollowsSurfaceGravityRadiusAndFalloff`, `GravityTest.pullPointsAtTheBody` | – |
| FX_R04.06 | Ska | klar | `GravityTest.objectsFallAlikeWhateverTheirMass`, `GravityTest.theShipHasItsOwnGravityFactor`, `GravityTest.aGravityFactorOutsideZeroToTwoIsRefused`, `GravityTest.theGravityFactorScalesThePull` | – |
| FX_R04.07 | Ska | pågår | `LabTest.pullNeverExceedsSurfaceGravityAndIsZeroFromTheRangeOut`, `GravityTest.pullNeverExceedsSurfaceGravityAndFadesSmoothlyToZero` | – |
| FX_R04.08 | Ska | klar | `LabTest.pullNeverExceedsSurfaceGravityAndIsZeroFromTheRangeOut`, `GravityTest.pullNeverExceedsSurfaceGravityAndFadesSmoothlyToZero`, `GravityTest.theFadeCoversExactlyTheLastFifthOfTheRange` | – |
| FX_R04.09 | Ska | klar | `GravityTest.pullFromSeveralBodiesIsAdded` | – |
| FX_R04.11 | Ska | pågår | `CollisionTest.anObjectFallingOnABodyBouncesAndStaysOutside`, `CollisionTest.aMovingBodyPushesWhatIsInItsWayAndNeverSwallowsIt`, `ContactTest.anObjectLyingOnABodyIsNotReportedAsCollidingHoweverStrongThePull`, `ContactTest.anObjectSlidingOnAMoonInOrbitIsCarriedAlongWithoutHopsOrFalseCollisions` | – |
| FX_R04.12 | Ska | klar | `RailsTest.aBodyStartsWhereItsPhaseSaysAndFollowsItsCircle`, `RailsTest.aMoonCirclesAMovingPlanetAndANegativePeriodRunsClockwise`, `RailsTest.positionsDependOnlyOnGameTime`, `RailsTest.aBodysVelocityIsItsMotionOverTheComingStep` | – |
| FX_R04.13 | Ska | klar | `LabTest.aPassPastABodyThatStandsStillKeepsTheSpeed`, `LabTest.everyPassBehindAMovingMoonGainsSpeedAndNeverMoreThanTwiceItsSpeed`, `SlingshotTest.passingBehindAMovingMoonGainsSpeed`, `SlingshotTest.passingInFrontOfAMovingMoonLosesSpeed`, `SlingshotTest.passingABodyThatStandsStillKeepsTheSpeed` | – |
| FX_R04.17 | Ska | pågår | – | – |
| FX_R04.18 | Ska | pågår | `LabTest.nothingAtTheHardSpeedCapPassesAThinWallOrABody`, `CollisionTest.nothingIsEverLeftInsideAWallAtAnySpeedOrAngle`, `CollisionTest.aWallOneUnitThinStopsAnObjectAtTheHardSpeedCap`, `ContactTest.aMovingBodyNeverPushesAnObjectIntoOrThroughAWall`, `ContactTest.aGapNarrowerThanTheObjectOrAFastMoonStillLeavesTheWallUnbroken` | – |
| FX_R04.19 | Ska | pågår | `LabTest.nothingAtTheHardSpeedCapPassesAThinWallOrABody`, `CollisionTest.nothingIsEverLeftInsideAWallAtAnySpeedOrAngle`, `CollisionTest.aBounceReflectsTheVelocityAndLosesSpeed`, `CollisionTest.slidingAlongAWallLosesSpeedToFriction`, `ContactTest.aShipPressedAgainstAWallAtAnAngleSlidesAlongIt`, `ContactTest.frictionSlowsASlideAlongAWallButNeverTurnsItAround`, `ContactTest.aMovingBodyNeverPushesAnObjectIntoOrThroughAWall`, `ContactTest.aGapNarrowerThanTheObjectOrAFastMoonStillLeavesTheWallUnbroken`, `ContactTest.anObjectSlidingAroundABodyMovesEveryStepAndStaysOnTheSurface`, `LevelRulesTest.whereTheEdgeWrapsAFloorWithOpenSkyAcrossTheSeamIsAnError`, `LevelRulesTest.whereTheEdgeWrapsAShaftWhoseWallsGoOnAcrossTheSeamIsNoProblem`, `LevelRulesTest.aSeamIsJudgedAlongItsWholeLengthWhereverItsSidesDiffer`, `LevelRulesTest.aLooseObjectIsCheckedAcrossTheSeamWithItsOwnSize`, `LevelRulesTest.theSeamsOfTheLargestWrappingLevelAreCheckedInAMomentWhateverItHolds`, `LevelRulesTest.aSmallObjectIsJudgedAlongTheWholeSeamToo`, `LevelWorldTest.whatWouldWrapIntoAWallIsHeldBackAtTheEdgeInstead` | – |
| FX_R04.22 | Ska | pågår | `LevelRulesTest.aWallOfLongSlantingEdgesAcrossTheLargestFieldIsCheckedWithoutFillingTheGrid`, `WallsTest.anEdgeJustAcrossACellBorderIsFound`, `WallsTest.anEdgeSpanningManyCellsIsReportedOnce`, `WallsTest.queriesOutsideTheFieldAreClampedNotLost` | – |
| FX_R04.23 | Ska | klar | `LabTest.aCircularOrbitHoldsForTenMinutes`, `GravityTest.aCircularOrbitAtTwoSurfaceRadiiHoldsForTenMinutes` | – |
| FX_R04.29 | Ska | klar | `CameraAndSceneTest.theShipOutlineTurnsWithTheHeading`, `ShipControlTest.rightIsClockwiseAndLeftIsCounterClockwise` | – |
| FX_R05.06 | Ska | pågår | `ParticlesTest.exhaustIsBornWithTheShipsVelocityPlusItsOwnBackward`, `ParticlesTest.noThrottleNoExhaustAndHalfThrottleHalfAsMuch`, `ParticlesTest.exhaustMovesFreelyAndFallsInTheGravityField` | – |
| FX_R05.15 | Ska | klar | `ArchitectureTest.gameModulesShowOnlyTheirApi`, `ParticlesTest.particlesLeaveTheSimulationUntouched`, `SimApiContractTest.theViewIsNotTheSimulation` | – |
| FX_R07.03.01 | Ska | pågår | – | – |
| FX_R07.03.05 | Ska | pågår | `LevelWorldTest.aWallsMaterialSetsHowMuchBouncesBackAndHowMuchItRubsOff`, `LevelWorldTest.aWallsMaterialSetsHowMuchAHardContactHurts` | – |
| FX_R07.03.16 | Ska | pågår | – | – |
| FX_R07.09 | Ska | klar | `CheckTest.theStartPointsAreJudgedWithTheHeaviestLoadAPlayerMayChoose`, `LabTest.theShippedLevelIsPlayable`, `EquipmentTest.aStartPointIsCheckedForTheEngineWithTheLoadThePilotCarries`, `LevelRulesTest.aPlayableLevelHasNoProblems`, `LevelRulesTest.aStartPointInsideOrTouchingAWallIsAnError`, `LevelRulesTest.aStartPointInsideABodyIsAnError`, `LevelRulesTest.aStartPointWhereGravityBeatsTheEngineIsAnError`, `LevelRulesTest.aStartPointInTheWayOfAMovingBodyIsAnError`, `LevelRulesTest.aStartPointOutsideTheFieldAndTooFewStartPointsAreErrors`, `LevelRulesTest.theShippedFlightLabLevelIsPlayableWithTheShippedTuning`, `LevelRulesTest.aRaceGateNeedsRoomForAPushedRacerAndAnEngineThatCanLeave`, `MatchTest.aMatchIsCheckedForEveryShipClassBeforeItStarts` | – |
| FX_R07.10 | Ska | pågår | `GameSessionTest.aMissingLevelIsNamedAndTheGameCanOnlyBeLeft`, `LabSessionTest.aMissingOrBrokenFileStopsTheLabWithItsNameAndNoStandInLevel`, `LanguageTest.aBrokenTextFileOpensTheGameOnItsFailureScreenNamingTheFileAndTheKey`, `FlightLabRenderTest.whenTheLabCannotStartTheScreenSaysSoAndShowsNothingElse`, `NumbersTest.everyNumberOfEveryShippedLevelIsRefusedNamingItsFieldBeyondAMillionOrBelowAMillionth`, `NumbersTest.aFieldLargerThanAnyWorldCanHoldIsRefusedThoughItIsANumber` | – |
| FX_R08.01 | Ska | struken | – | – |
| FX_R08.18 | Ska | klar | `CameraAndSceneTest.inOpenSpaceTheShipIsAlwaysInTheMiddleOfTheScreenHoweverFastItGoes`, `CameraAndSceneTest.atTheEdgeOfTheWorldTheViewStopsAndTheShipMovesOutFromTheMiddle`, `CameraAndSceneTest.aWorldSmallerThanTheViewIsShownInTheMiddle` | – |
| FX_R11.14 | Ska | klar | `BotsFormatTest.aFileOfVersionOneGetsWhatTheComputersShipsNeedAsTheGameShipsIt`, `FormatsTest.aLevelOfTheCurrentVersionIsReadWithEveryFieldInPlace`, `FormatsTest.aLevelWrittenInVersionOneIsReadAndBroughtUpToTheCurrentVersion`, `FormatsTest.aLevelOfVersionFourGetsAWallAtTheEdgeNoDragAFullTankAndTheDuel`, `FormatsTest.aLevelOfVersionFiveGetsNoStarsTurretsPickupsContainersOrMines`, `FormatsTest.aLevelHoldsComputerShipsWithABehaviourTheirPathsAndTheWavesThatSendThemIn`, `FormatsTest.aLevelWrittenInVersionTwoGetsNoPullInOneDirectionAndOrdinaryWalls`, `FormatsTest.aSlingshotBonusOutsideZeroToAHalfIsRejected`, `FormatsTest.aLevelSurvivesBeingWrittenAndReadBack`, `FormatsTest.anUnknownFieldIsAnErrorThatNamesTheField`, `FormatsTest.aFileFromANewerGameIsRejectedWithBothVersions`, `FormatsTest.aShipFileOfVersionOneGetsTheClassValuesOfTheFighter`, `FormatsTest.aShipFileOfVersionTwoCarriesBothPiecesOfEquipmentWeightlessAndNoAmmunition`, `FormatsTest.aTuningFileFromWaveFiveGetsTheValuesOfWaveSix`, `FormatsTest.aLevelIsOnlyWrittenInTheCurrentVersionAndAnOldFileMayNotHoldNewFields`, `FormatsTest.aLevelWrittenInVersionThreeGetsLooseObjectsThatCannotBeDestroyed`, `FormatsTest.aWeaponFromVersionOneDoesNotExplodeAndTheBombDoes`, `FormatsTest.aWeaponFromVersionTwoFiresShotsAndTheMinelayersWeaponLaysMines`, `JsonCodecMigrationTest.anOlderFileIsMigratedOnTheWayIn`, `JsonCodecMigrationTest.aCurrentFileIsReadWithoutMigration`, `JsonCodecMigrationTest.anOlderFileWithoutAMigrationIsRejected` | – |
| FX_R14.07 | Ska | klar | `CameraAndSceneTest.everyExhaustParticleIsDrawnWithTheColourAndStrengthOfItsAge`, `GameViewTest.theExhaustInADuelTurnsFromYellowOverRedToGreyAndFades`, `ParticlesTest.exhaustGoesFromWhiteYellowOverRedToGreyAndFadesAway`, `ParticlesTest.aParticleIsGoneWhenItsLifeIsOver`, `FlightLabRenderTest.theExhaustTrailShowsBothFreshAndOldParticles`, `FlightLabRenderTest.aSecondOfThrustLiftsTheShipAndLeavesExhaustDownToThePlanet` | – |
| FX_R14.09 | Ska | klar | `ControlsAndPanelTest.starsMoveAgainstTheCameraSlowerTheFartherAwayAndAreAlwaysTheSame`, `FlightLabRenderTest.theBackgroundIsDarkWithStars` | – |
| FX_R14.19 | Ska | pågår | `CameraAndSceneTest.thePaletteHasEightBaseColours`, `GameViewTest.playersAreToldApartByColourAndByAMarkOnTheShip`, `WavesGameTest.aComputerShipIsDrawnWithItsClassesOutlineInTheEmbersColour`, `FlightLabRenderTest.theBackgroundIsDarkWithStars`, `GameRenderTest.aSharedDuelShowsBothPlayersInTheirColoursInOnePane` | – |
| FX_R16.07 | Ska | pågår | – | `docs/waves/W1/grindrapport.md` |
| FX_R16.11 | Ska | klar | `ControlsAndPanelTest.thePanelListsEveryTuningValueAndChangesTheSelectedOne`, `ControlsAndPanelTest.aNotchIsFivePercentSoASmallValueCanBeTunedAndNeverReachesZero`, `ControlsAndPanelTest.aValueThatIsZeroCanBeRaisedAndPutBack`, `ControlsAndPanelTest.theReadoutShowsFrameRateStepTimeAndObjectCounts`, `LabSessionTest.everyRowOfThePanelCanBeChangedBothWaysWhileFlying`, `LabSessionTest.noAmountOfPressingInThePanelStopsTheLabAndStepsBackAreExact`, `FlightLabRenderTest.theLabScreenWithMeasurementsAndPanelMatchesItsReference`, `FlightLabRenderTest.measurementsAndTheTuningPanelAreDrawnOnTopOfTheLab` | – |
| FX_R18.04 | Ska | klar | `ArchitectureTest.theSimulationIsBuiltOnNothingButJavaAndTheGamesOwnCode`, `ArchitectureTest.ownCodeRuleCatchesThePlantedViolation` | – |
| FX_R18.05 | Ska | klar | `ArchitectureTest.simulationFormatBotsAndSessionAreDeterministic`, `ArchitectureTest.strictMathRuleCatchesEveryPlantedViolation`, `ArchitectureTest.seededRandomRuleCatchesEveryPlantedViolation`, `ArchitectureTest.iterationOrderRuleCatchesEveryPlantedViolation` | – |
| FX_R18.07 | Ska | pågår | `LabSessionTest.aTuningFileFromTheEndOfWaveOneStillStartsTheLab`, `BotsFormatTest.theShippedFileHoldsHowBotsFlyAndThreeLevels`, `FormatsTest.theShippedDataFilesAreValid`, `FormatsTest.aTuningFileFromWaveTwoGetsTheValuesOfWaveThree`, `FormatsTest.aTuningFileFromBeforeWaveTwoIsBroughtUpWithTheValuesThatWaveAdded`, `LevelRulesTest.theShippedFlightLabLevelIsPlayableWithTheShippedTuning` | – |
| FX_R18.08 | Ska | pågår | `LabTest.theLabRunsWithoutGraphicsAndEveryRequirementItChecksHolds` | – |
| FX_R18.09 | Ska | klar | `GameSessionTest.escapePausesAndWhilePausedNoGameTimePasses`, `GameSessionTest.theEquipmentAndBombsChosenBeforeTheDuelAreFlownAndRecorded`, `GameSessionTest.aDuelIsRecordedAndPlaysBackToTheSameEndWithTheSameProgramAndFilesOnly`, `GameSessionTest.eachBotSeatOffersThreeLevelsAndARecordingOfThemPlaysBackToTheSameEnd`, `LabSessionTest.everyFlightIsRecordedAndPlaysBackToTheSameEndIncludingTunedValues`, `WavesGameTest.fourSeatsFlyTheWavesTogetherAndTheMatchPlaysBack`, `ReplayTest.aRecordedMatchPlaysBackToExactlyTheSameState`, `ReplayTest.aRecordingThatNoLongerLeadsToItsEndStateIsRefused`, `ReplayTest.aMatchsSetupLineIsWrittenAndReadBack`, `ReplayTest.aRecordingOfTheFirstVersionIsStillReadAndPlaysBack`, `ReplayTest.aDamagedOrCutShortRecordingIsAnErrorNotACrash`, `ReplayTest.damagedValuesAndStepsOutOfOrderAreReportedAsADamagedRecording`, `ReplayTest.aRecordingThatCouldNotBeReadBackCannotBeMade`, `ReplayTest.aStepTheSimulationRefusedIsNotPartOfTheRecording`, `ReplayTest.theSeedIsWrittenAndReadBack`, `ReplayTest.aRecordedCommandTheSimulationRefusesIsADamagedRecording`, `ReplayTest.aStepIsRecordedAlsoWhenTheReceiverOfItsEventsFails`, `ReplayTest.sandboxCommandsAreWrittenAndReadBackBitForBit` | – |
| FX_R18.10 | Ska | klar | `ArchitectureTest.nothingInTheGameWritesStraightToTheConsole`, `ArchitectureTest.consoleRuleCatchesEveryPlantedViolation`, `ArchitectureTest.noCatchBlockInTheProgramSwallowsItsError`, `ArchitectureTest.theCatchBlockRuleFindsThePlantedSwallowedError` | – |
| FX_R18.16 | Ska | klar | `ControlsAndPanelTest.theReadoutShowsFrameRateStepTimeAndObjectCounts`, `ControlsAndPanelTest.theMeasurementsCanBeWrittenToTheLogAsOneLine`, `LabSessionTest.stepTimeIsMeasuredAndTheMeasurementsAreLoggedEveryTenSeconds`, `LabSessionTest.aFrameTimerGivesTheSmoothedMeanOfWhatItMeasured`, `FlightLabRenderTest.measurementsAndTheTuningPanelAreDrawnOnTopOfTheLab`, `LabModeTest.theTimeDrawingAFrameTakesIsMeasuredAndShown` | – |
| FX_R18.19 | Ska | pågår | `CollisionTest.aCollisionIsReportedWithWhatHitWhatAndHowHard`, `CollisionTest.freeFlightReportsNothing`, `ContactTest.anObjectLyingOnABodyIsNotReportedAsCollidingHoweverStrongThePull`, `ContactTest.aShipHeldAgainstAWallByItsEngineIsReportedOnceNotEveryStep`, `ContactTest.anObjectSlidingOnAMoonInOrbitIsCarriedAlongWithoutHopsOrFalseCollisions`, `SimApiContractTest.eventsAreHandedOverWhenTheStepIsComplete`, `SimApiContractTest.aReceiverOfEventsCannotStepTheSimulation`, `SimApiContractTest.aReceiverThatFailsLeavesTheWorldWholeAndUsable`, `SimApiContractTest.theViewIsNotTheSimulation` | – |
| FX_R18.20 | Ska | pågår | `LabSessionTest.everyRowOfThePanelCanBeChangedBothWaysWhileFlying`, `LabSessionTest.aChangeInThePanelReachesTheSimulationAndTheDrawing`, `LabSessionTest.everyFlightIsRecordedAndPlaysBackToTheSameEndIncludingTunedValues`, `LabSessionTest.inTheSandboxAnObjectCanBePutOutAndAnExplosionSetOffWhileFlying`, `MatchTest.aSubmittedCommandGoesIntoTheNextStepOnly`, `ReplayTest.sandboxCommandsAreWrittenAndReadBackBitForBit`, `SandboxTest.anObjectPutOutIsThereFromTheSameStepWithTheGivenSizeAndMotion`, `SandboxTest.sandboxCommandsArePartOfTheStateAndGiveTheSameCourseEveryTime`, `ShipControlTest.aTuningCommandTakesEffectFromItsStepAndIsPartOfTheInput`, `ShipControlTest.aBadStepIsRefusedAndLeavesTheWorldUnchanged` | – |
| FX_R18.23 | Ska | klar | `GameSessionTest.aDuelIsRecordedAndPlaysBackToTheSameEndWithTheSameProgramAndFilesOnly`, `LabSessionTest.everyFlightIsRecordedAndPlaysBackToTheSameEndIncludingTunedValues`, `LabSessionTest.theRecordingCarriesTheChecksumsOfTheFilesTheLabRead`, `VersionTest.theProgramVersionIsTheCommitTheProgramWasBuiltFrom`, `ReplayTest.aRecordingMadeWithAnotherProgramLevelOrDataIsRefused`, `ReplayTest.theHeaderCarriesProgramVersionAndChecksums` | – |
| FX_R18.24 | Ska | klar | `CameraAndSceneTest.shapesFarOutInALargeLevelArePlacedAsExactlyAsNearTheOrigin`, `CameraAndSceneTest.theShipIsDrawnAtTheCentreWhereverItIsInTheWorld`, `CameraAndSceneTest.bodiesAndWallsFarOutAreDrawnAsExactlyAsNearTheOrigin`, `GameViewTest.farFromTheOriginADuelIsDrawnExactlyAsNearIt`, `GameViewTest.farFromTheOriginAnExplosionsFrontIsPlacedExactlyAsNearIt` | – |
| FX_R19.03 | Ska | pågår | `LabSessionTest.aControlHeldWhenAFrameBeginsActsInThatFramesFirstStep`, `MatchTest.controlsReachTheSimulationInTheVeryNextStep` | – |
| FX_R19.05 | Ska | klar | `GameSessionTest.anOwnLevelTooLargeForTheGameIsNamedAndTheGameOpensWithoutIt`, `GameSessionTest.anOwnLevelWhoseReadingFailsIsNamedAndTheGameOpensWithoutIt`, `GameSessionTest.aShipClassWithAWeaponTheGameHasNotIsFoundWhenTheGameOpens`, `GameSessionTest.aTuningFileWithoutOneOfTheClientsValuesIsNamedWhenTheGameOpens`, `GameSessionTest.aClientValueTheGameCannotUseIsNamedWhenTheGameOpens`, `GameSessionTest.aTuningValueNoPartOfTheGameUsesIsNamedWhenTheGameOpens`, `GameSessionTest.aTuningValueThatMakesALevelUnplayableIsNamedWithItsFile`, `GameSessionTest.settingsThatNameAnActionTheGameHasNotStillOpenTheGame`, `GameSessionTest.aBotsFileWithoutALevelTheSetupOffersIsNamedWhenTheGameOpens`, `GameSessionTest.everyBrokenDataFileIsNamedWhenTheGameOpens`, `LabSessionTest.aMissingOrBrokenFileStopsTheLabWithItsNameAndNoStandInLevel`, `LabSessionTest.aTuningFileWithAnUnusedOrMissingValueIsAnErrorThatNamesFileAndValue`, `LabSessionTest.aClientValueTheGameHasNoMeaningForIsAnErrorThatNamesFileAndValue`, `BotsFormatTest.aValueTheBotsHaveNoMeaningForIsNamed`, `BotsFormatTest.aFileWithFewerThanThreeLevelsIsRefused`, `FormatsTest.eachWorldSettingOfALevelIsCheckedAndAWrongOneIsNamed`, `FormatsTest.eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed`, `FormatsTest.eachFieldOfAComputerShipAPathAndAWaveIsCheckedAndAWrongOneIsNamed`, `FormatsTest.aPullInOneDirectionStrongerThanAnyLevelNeedsIsRejected`, `FormatsTest.anUnknownFieldIsAnErrorThatNamesTheField`, `FormatsTest.aMissingOrMistypedFieldIsAnErrorThatNamesTheField`, `FormatsTest.brokenJsonIsAnErrorNotACrash`, `FormatsTest.malformedLevelsAreRejectedWithTheOffendingEntry`, `FormatsTest.bodiesThatCircleEachOtherAreRejected`, `FormatsTest.aShipClassWithValuesTheGameHasNoMeaningForIsRejected`, `FormatsTest.aRuleSetWithValuesOutsideTheirRangeIsRejected`, `FormatsTest.aBrokenTuningFileIsAnErrorThatNamesTheFileAndTheField`, `FormatsTest.aBrokenShipFileIsAnErrorThatNamesTheFileAndTheField`, `FormatsTest.aBodyWithAnAbsurdRangeAndANameKeptForTheGameAreRejected`, `FormatsTest.theSettingsAreReadWrittenAndCheckedLikeEveryOtherFile`, `FormatsTest.aVersionOneSettingsFileGivesEachEffectTheShareItHadAndEachIsCheckedOnItsOwn`, `FormatsTest.everyShippedSoundIsAParameterFileAndAWrongValueNamesTheFileAndTheField`, `FormatsTest.aWeaponFromVersionTwoFiresShotsAndTheMinelayersWeaponLaysMines`, `NumbersTest.everyNumberInEveryShippedFileIsRefusedNamingItsFieldWhenNoDoubleCanHoldIt`, `NumbersTest.everyNumberOfEveryShippedLevelIsRefusedNamingItsFieldBeyondAMillionOrBelowAMillionth`, `NumbersTest.aFieldLargerThanAnyWorldCanHoldIsRefusedThoughItIsANumber`, `NumbersTest.aLevelMadeInMemoryWithANumberThatIsNoNumberIsRefusedNamingIt`, `ComputerShipTest.aMatchIsRefusedWhenAComputerShipCannotFlyThere`, `ComputerShipTest.whatAComputerShipOrAWaveNamesMustBeThereAndBeItsBehavioursOwn`, `ComputerShipTest.aComputerShipWithoutABehaviourIsNamedAndTheCheckDoesNotThrow`, `ComputerShipTest.aMatchOfTheWavesWhosePlayersAreOnDifferentTeamsIsRefused`, `LevelRulesTest.aWallOfLongSlantingEdgesAcrossTheLargestFieldIsCheckedWithoutFillingTheGrid` | – |
| FX_R19.06 | Ska | pågår | `LabSessionTest.aLabThatCouldNotStartLogsItOnceAndIsNotTriedAgain`, `LabSessionTest.anErrorWhileFlyingIsLoggedOnceShownAndNotRepeatedEveryFrame` | – |
| FX_R19.07 | Ska | klar | `ArchitectureTest.nothingInTheGameUsesTheNetwork`, `ArchitectureTest.networkRuleCatchesThePlantedViolation` | – |

## W2

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R02.11 | Ska | pågår | `LandingTest.aSlowUprightTouchdownLandsTheShipAndItStaysWhereItTouched`, `LandingTest.aHardTouchdownBouncesInsteadOfLanding`, `LandingTest.aShipLeaningMoreThanTwentyDegreesFromTheSurfaceDoesNotLand`, `LandingTest.aShipCanLandOnAWallToo`, `LandingTest.aShipUsingItsEngineDoesNotLand`, `LandingTest.aShipSlidingFastAlongASurfaceDoesNotLandUntilFrictionHasSlowedIt` | – |
| FX_R02.15 | Bör | klar | `ControlsAndPanelTest.theRetroControlPointsTheShipAgainstItsDirectionOfTravel`, `InputMapperTest.inADuelTheTurnAgainstTravelKeyAimsTheNoseStraightBackAlongTheMotion`, `LabSessionTest.theFlightAidShowsThePathAheadAndArrowsForSpeedAndGravityAndCanBeTurnedOff` | – |
| FX_R04.14 | Bör | klar | `FormatsTest.aLevelWrittenInVersionOneIsReadAndBroughtUpToTheCurrentVersion`, `FormatsTest.aSlingshotBonusOutsideZeroToAHalfIsRejected`, `MatchTest.underClassicRulesNoBodyGivesASlingshotBonus`, `SlingBonusTest.aShipThatSwingsAroundTheBodyGetsTheBonusOnceWhenItLeaves`, `SlingBonusTest.theBonusIsInProportionToHowFarAroundTheShipWent`, `SlingBonusTest.aShipThatWasSlowWhenItCameIntoTheNearZoneGetsNothing`, `SlingBonusTest.aShipThatTouchesTheBodyDuringThePassageGetsNothing`, `SlingBonusTest.theBonusCountsAtMostHalfATurnAroundTheBody`, `SlingBonusTest.theNearZoneReachesTwoSurfaceRadiiOutFromTheSurface`, `SlingBonusTest.onlyAShipThatCameInAtHalfTheBodysEscapeSpeedGetsTheBonus`, `SlingBonusTest.aShipDestroyedInTheNearZoneGetsNoBonusWhenItComesBack`, `SlingBonusTest.theSpeedNeededForTheBonusIsHalfTheEscapeSpeedFromTheSurface`, `SlingBonusTest.theBonusIsGivenExactlyAlongTheShipsDirectionOfTravel` | – |
| FX_R04.15 | Ska | pågår | `ContactTest.insideABodysRangeTheSoftCapTakesNothingSoAPassageIsNeverBraked`, `ContactTest.closeToABodyTheEngineMayTakeTheShipAsFarAboveTheCapAsTheEscapeSpeedThere`, `MatchTest.underClassicRulesTheEngineIsNotHeldBackAtTheSoftCap`, `ShipControlTest.speedNeverExceedsTheHardCap`, `ShipControlTest.inOpenSpaceTheEngineTakesTheShipToTheSoftCapAndNoFurther`, `ShipControlTest.aGravityPointsReachAndAZoneThatMovesThingsAreNotBrakedByTheSoftCap`, `ShipControlTest.speedAboveTheSoftCapInOpenSpaceFallsBackWithTheTimeConstant` | – |
| FX_R04.21 | Ska | klar | `PathLineTest.aPathThatWrapsIsDrawnInPiecesAndNeverStreaksAcrossTheField`, `PredictionTest.inEmptySpaceThePathIsAStraightLineOfEvenlySpacedPoints`, `PredictionTest.thePredictedPathIsThePathTheShipThenTakesWithTheEngineOff`, `PredictionTest.thePredictedPathFollowsTheLevelsDragCurrentsSoftEdgeAndWrap`, `PredictionTest.aPathThatRunsIntoABodyEndsThereAndNamesIt`, `PredictionTest.aPathNeedsSomeTimeAndAtLeastOnePoint` | – |
| FX_R04.26 | Ska | klar | `LandingTest.aShipLandedOnAMoonInOrbitRidesAlongForTenMinutesWithoutMovingOnIt`, `LandingTest.aMoonThatRunsIntoAShipHitsItAtItsOwnSpeedAndTheShipDoesNotLand` | – |
| FX_R04.27 | Ska | klar | `LandingTest.aLandedShipStaysUntilTheEngineIsUsedAndThenLifts`, `LandingTest.aShipLandedOnAMoonInOrbitRidesAlongForTenMinutesWithoutMovingOnIt`, `LandingTest.aShipLandedOnAMoonInOrbitTakesNoDamageInTenMinutesUnderTheRulesOfADuel` | – |
| FX_R04.28 | Ska | pågår | `ContactTest.anObjectSqueezedAgainstAWallIsMovedAlongItToWhereThereIsRoom`, `ContactTest.anObjectWithNowhereToGoIsReportedAsCrushedOnceAndStaysOutOfTheWalls`, `LandingTest.aLandedShipLetsGoWhenWhatItRidesOnCarriesItIntoAWall`, `LandingTest.aShipRidingOnAMoonPastAWallItBrushesNeverSitsLandedInTheWall` | – |
| FX_R08.02 | Ska | pågår | `AutoZoomTest.nearALargeBodyTheWholeBodyAndTheShipAreInView`, `AutoZoomTest.theViewNeverGrowsBeyondTheLargestTheTuningAllows`, `LabSessionTest.theCameraShowsTheWholePlanetWhileTheShipIsNearItAndLessOnceItHasLeft` | – |
| FX_R08.03 | Ska | pågår | `AutoZoomTest.nearALargeBodyTheWholeBodyAndTheShipAreInView`, `AutoZoomTest.aStrongPullMakesABodyCountEvenFromFartherAway`, `LabSessionTest.theCameraShowsTheWholePlanetWhileTheShipIsNearItAndLessOnceItHasLeft` | – |
| FX_R08.05 | Ska | klar | `AutoZoomTest.closeToAWallTheViewIsTheClosestAndInOpenSpaceItOpensUp`, `AutoZoomTest.withTheShippedValuesTheViewClosesInNearAWallAndOpensUpInSpace` | – |
| FX_R08.06 | Bör | klar | `AutoZoomTest.theFasterTheShipGoesTheMoreIsShown`, `LabSessionTest.withTheShippedValuesTheCameraShowsMoreAtFlyingSpeedsThanWhenSlow` | – |
| FX_R08.08 | Ska | klar | `AutoZoomTest.aZoomOutIsDoneInHalfASecondAndAZoomInInTwoWithoutOvershoot`, `AutoZoomTest.withTheShippedValuesAZoomOutIsDoneInHalfASecondAndAZoomInInTwo` | – |
| FX_R08.09 | Ska | klar | `AutoZoomTest.lyingOnALimitTheZoomDoesNotSwingBackAndForth`, `AutoZoomTest.whatMakesABodyCountAndWhatMakesItStopAreAtLeastAFifthApart`, `AutoZoomTest.theLimitsForABodysPullAreAlsoAFifthApart` | – |
| FX_R08.10 | Ska | klar | `GameViewTest.aShipTooSmallToReadHasARingAndAnArrowInItsPlayersColour`, `GameViewTest.theRingsArrowPointsUpAtAShipPointingUp`, `GameViewTest.inADuelARingShowsBelowTwelvePixelsAndTheShipIsNeverDrawnBelowSix`, `GameViewTest.inADuelTheRingsArrowPointsTheWayTheShipPoints`, `LabSessionTest.aShipTooSmallToReadGetsARingWithADirectionArrowAndIsNeverDrawnTiny`, `LabSessionTest.theRingComesBelowTwelvePixelsAndTheShipIsNeverDrawnShorterThanSix` | – |
| FX_R09.13 | Ska | klar | `LabSessionTest.inTheSandboxAnObjectCanBePutOutAndAnExplosionSetOffWhileFlying`, `LabSessionTest.anObjectThatCannotBePutOutIsSkippedAndTheLabGoesOn`, `LabSessionTest.manyExplosionsAtOnceNeverGiveMoreFrontsThanTheImageChainCanShow`, `FlightLabRenderTest.anObjectPutOutInTheSandboxIsDrawnInFrontOfTheShip`, `FlightLabRenderTest.anExplosionInTheSandboxBendsTheImageAlongItsFront`, `SandboxTest.anObjectPutOutIsThereFromTheSameStepWithTheGivenSizeAndMotion`, `SandboxTest.anObjectCannotBePutInAWallInABodyOutsideTheFieldOrWithoutSize`, `SandboxTest.theWorldHoldsALimitedNumberOfObjectsAndRefusesOneMore`, `SandboxTest.anExplosionsFrontPushesEverythingWithinReachStraightAwayByItsMass`, `SandboxTest.anExplosionBlowsALandedShipOffWhatItSatOn`, `SandboxTest.anExplosionWithoutAPlaceOrAReachIsRefused` | – |
| FX_R16.02 | Ska | klar | `LabSessionTest.theFlightAidShowsThePathAheadAndArrowsForSpeedAndGravityAndCanBeTurnedOff`, `LabSessionTest.theArrowsAreAsLongAsTheSpeedAndThePullAreLarge` | – |
| FX_R16.03 | Ska | pågår | `GameViewTest.thePredictedPathIsDrawnUnderModernRulesAndNeverUnderClassic`, `LabSessionTest.theFlightAidShowsThePathAheadAndArrowsForSpeedAndGravityAndCanBeTurnedOff` | – |

## W3

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R01.04 | Ska | pågår | `DuelLevelsTest.everyDuelLevelCanBePlayedByTwoToFourUnderBothRuleSets`, `InputMapperTest.twoPlayersShareTheKeyboardEachWithTheirOwnKeys` | – |
| FX_R02.04 | Ska | pågår | `InputMapperTest.aGamepadGivesThrottleWithoutStepsAndSteersByTurningOrByPointing` | – |
| FX_R02.05 | Ska | pågår | `GameSessionTest.theSettingsChangeAtOnceShowTheKeysInForceAndAreSavedOnTheWayOut`, `GameSessionTest.aSettingsFileFromBeforeTheBombGetsTheBombsShippedKey`, `GameSessionTest.eachPlayersControlsMenuShowsAndChangesThatPlayersOwnKeys`, `InputMapperTest.everyKeyCanBeChangedPerPlayerAndTheMenusShowTheKeysInForce`, `FormatsTest.theSettingsAreReadWrittenAndCheckedLikeEveryOtherFile` | – |
| FX_R02.06 | Ska | pågår | `InputMapperTest.twoPlayersShareTheKeyboardEachWithTheirOwnKeys` | – |
| FX_R02.07 | Ska | klar | `GameSessionTest.theSettingsChangeAtOnceShowTheKeysInForceAndAreSavedOnTheWayOut`, `GameSessionTest.aPlayerWithAGamepadIsShownItsGamepadForWhatItDrivesAndNothingForTheRest`, `GameSessionTest.eachPlayersControlsMenuShowsAndChangesThatPlayersOwnKeys`, `InputMapperTest.everyKeyCanBeChangedPerPlayerAndTheMenusShowTheKeysInForce` | – |
| FX_R02.08 | Ska | klar | `DamageTest.aWallIsFreeToTouchSlowlyAndHurtsMoreTheHarderItIsHit`, `DamageTest.anObliqueHitIsHurtByTheSpeedTowardTheWallOnly`, `DamageTest.aPlanetHurtsLikeAWall`, `DamageTest.onlyTheSpeedTowardTheWallHurtsNotTheSpeedAlongIt` | – |
| FX_R02.09 | Ska | klar | `FormatsTest.aLevelWrittenInVersionTwoGetsNoPullInOneDirectionAndOrdinaryWalls`, `DamageTest.aDeadlyWallDestroysAShipThatTouchesItHoweverSlowly`, `RespawnTest.aProtectedShipDoesNotLandOnADeadlyWallAndIsDestroyedWhenItsProtectionEnds` | – |
| FX_R02.10 | Ska | pågår | `RespawnTest.aDestroyedShipComesBackAfterTwoSecondsAtItsBaseAndIsProtectedUntilItFires`, `RespawnTest.theProtectionRunsOutAfterTwoSeconds`, `RespawnTest.aProtectedShipDoesNotLandOnADeadlyWallAndIsDestroyedWhenItsProtectionEnds` | – |
| FX_R02.13 | Ska | pågår | `GameSessionTest.escapePausesAndWhilePausedNoGameTimePasses`, `GameRenderTest.thePauseMenuIsDrawnOverTheMatchWithoutTheDisplays`, `DuelSessionTest.whilePausedNoGameTimePassesAndNoneIsSavedUp` | – |
| FX_R02.14 | Ska | klar | `ControlsAndPanelTest.aOneOffControlActsOncePerPressHoweverLongItIsHeld`, `GameSessionTest.aPlayerStillFiringWhenTheMatchEndsDoesNotSkipTheResults`, `InputMapperTest.aOneOffActionHappensOncePerPressHoweverLongTheKeyIsHeld`, `InputMapperTest.aGamepadsBackButtonHeldDownPausesOnce` | – |
| FX_R03.01 | Ska | klar | `FormatsTest.aShipClassFileHoldsEverythingTheClassIsMadeOf`, `FormatsTest.aShipFileOfVersionOneGetsTheClassValuesOfTheFighter`, `FormatsTest.aShipClassWithValuesTheGameHasNoMeaningForIsRejected`, `MatchTest.theAccelerationIsTheEngineForceOverTheTotalMassWithTheFuelInIt`, `MatchTest.theShipClassDecidesHowFastTheShipTurnsAndHowBigItIs`, `MatchTest.theShippedFighterFliesLikeTheShipOfTheShippedTuningValues`, `ShipControlTest.aShipClassUnlikeTheFighterFliesByTheValuesInItsOwnFile`, `ShipControlTest.aShipClassFiresItsOwnWeaponRechargesToItsOwnEnergyAndComesBackWithItsOwnHull` | – |
| FX_R03.02 | Ska | pågår | `FormatsTest.aShipClassFileHoldsEverythingTheClassIsMadeOf`, `EquipmentTest.aShipAcceleratesByItsEngineOverTheMassOfHullEquipmentAmmunitionAndFuel`, `MatchTest.theAccelerationIsTheEngineForceOverTheTotalMassWithTheFuelInIt` | – |
| FX_R03.03 | Ska | pågår | `MatchTest.theShipClassDecidesHowFastTheShipTurnsAndHowBigItIs`, `MatchTest.aMatchIsCheckedForEveryShipClassBeforeItStarts` | – |
| FX_R03.08 | Ska | pågår | `CannonTest.everyShotCostsEnergyAndTheEnergyRechargesItself`, `CannonTest.theShieldTakesTheDamageFirstAndRechargesAfterAPause` | – |
| FX_R04.10 | Ska | klar | `FormatsTest.aLevelWrittenInVersionTwoGetsNoPullInOneDirectionAndOrdinaryWalls`, `FormatsTest.aPullInOneDirectionStrongerThanAnyLevelNeedsIsRejected`, `MatchTest.aLevelCanPullEverythingInOneFixedDirection` | – |
| FX_R04.20 | Ska | pågår | `DamageTest.shipsBounceApartByMassAndTheHeavyOneIsMovedLess`, `DamageTest.aShipPushingAnotherMovesBothAndMakesNoSpeedFromNothing`, `DamageTest.aShipRammedAgainstAPlanetIsNeverLeftInsideIt`, `DamageTest.aShipKnockedByAMovingMoonIntoAnotherIsNeverLeftInsideTheMoon`, `DamageTest.aShipDroppedOnAnotherBesideAWallDoesNotSinkIntoIt`, `DamageTest.aShipPushedIntoACornerByAnotherDoesNotSinkIntoIt`, `DamageTest.aShipRammedAgainstAThinWallIsNeverPushedIntoOrThroughIt`, `DamageTest.threeShipsStackedAgainstAWallDoNotSinkIntoEachOther`, `DamageTest.aShipLandingOnAStackAgainstAWallDoesNotSinkIntoIt`, `DamageTest.shipsPushedInARowAgainstAWallKeepTheirOrderAndDoNotSinkIntoEachOther`, `DamageTest.shipsLeftInsideEachOtherArePushedApartWithoutAnImpact` | – |
| FX_R05.11 | Ska | klar | `CannonTest.shotsFallInGravityAndCanCircleABodyUntilTheirLifeIsOver` | – |
| FX_R05.12 | Ska | klar | `DamageTest.shipsBounceApartByMassAndTheHeavyOneIsMovedLess`, `DamageTest.aHardCrashHurtsBothShipsByTheEnergyOfTheImpactAndCannotBeSkippedOver`, `DamageTest.crashDamageGrowsWithTheEnergyOfTheImpact`, `DamageTest.aShipPushingAnotherMovesBothAndMakesNoSpeedFromNothing` | – |
| FX_R06.01 | Ska | klar | `CannonTest.aShotLeavesWithTheShipsVelocityPlusTheMuzzleSpeedAlongTheNose`, `CannonTest.aShotLeavesAShipThatIsAtTheHardCap` | – |
| FX_R06.02 | Ska | klar | `FormatsTest.theCannonIsAWeaponFileWithEveryValueAWeaponHas`, `CannonTest.theCannonFiresSixTimesASecondAndNeverHasMoreThanTwelveInTheAir`, `CannonTest.everyShotCostsEnergyAndTheEnergyRechargesItself`, `CannonTest.aWeaponUnlikeTheCannonFiresByTheValuesInItsOwnFile` | – |
| FX_R06.03 | Ska | klar | `FormatsTest.theCannonIsAWeaponFileWithEveryValueAWeaponHas`, `CannonTest.theCannonFiresSixTimesASecondAndNeverHasMoreThanTwelveInTheAir`, `CannonTest.theLimitOfShotsInTheAirIsForEachShipOnItsOwn` | – |
| FX_R06.04.01 | Ska | klar | `FormatsTest.theCannonIsAWeaponFileWithEveryValueAWeaponHas`, `CannonTest.aShotLeavesWithTheShipsVelocityPlusTheMuzzleSpeedAlongTheNose`, `CannonTest.theCannonFiresSixTimesASecondAndNeverHasMoreThanTwelveInTheAir` | – |
| FX_R06.04.09 | Ska | klar | `AbilityTest.theAfterburnerGivesHalfASecondAtTwiceTheEngineAndDrawsFuel`, `AbilityTest.withoutFuelTheAfterburnerDoesNotLightAndWithoutTheFuelRuleItTakesNone` | – |
| FX_R06.04.10 | Ska | klar | `AbilityTest.theBrakePushesAgainstTheMotionWithoutTurningTheShipAndStopsAtRest`, `AbilityTest.theBrakeWorksAgainstMotionInAnyDirection`, `AbilityTest.theBrakePushesWithTheShipsOwnEngine` | – |
| FX_R06.05 | Ska | klar | `CannonTest.theShieldTakesTheDamageFirstAndRechargesAfterAPause`, `CannonTest.hitsShotsAndTheShipDestroyedAreBookedOnTheRightPlayer` | – |
| FX_R06.06 | Bör | klar | `CannonTest.theShieldTakesTheDamageFirstAndRechargesAfterAPause`, `CannonTest.aFasterHitDoesMoreDamage` | – |
| FX_R06.08 | Bör | pågår | `CannonTest.aShipsOwnShotsCanHitItAfterHalfASecondUnlessTheRulesSayNo`, `CannonTest.shotsHurtATeammateOnlyWhenTheRulesAllowIt` | – |
| FX_R06.09 | Ska | klar | `GameSessionTest.theResultsNameEachPlayerByTheirNumberAndCountTheirFlight`, `DuelSessionTest.everyShotHitAndKillIsBookedOnThePlayerWhoMadeIt`, `DuelSessionTest.whenTheSecondPlayerShootsItsHitsAndKillAreItsOwnAndFlightTimeLeavesOutTheTimeDestroyed`, `CannonTest.hitsShotsAndTheShipDestroyedAreBookedOnTheRightPlayer`, `CannonTest.hitsAndTheShipDestroyedAreBookedOnTheSecondPlayerWhenItShoots`, `CannonTest.aShotKeepsItsOwnerWhenAnotherShotEndsBeforeIt`, `ExplosionTest.shrapnelBelongsToTheWreckNotToTheShipThatDestroyedIt` | – |
| FX_R07.14 | Ska | pågår | `RespawnTest.aTakenStartPointGivesWayToTheNextFreeOneAndWithNoneFreeTheWayIsCleared` | – |
| FX_R08.11 | Ska | klar | `GameSessionTest.theAutomaticZoomAndASplitScreenFromTheStartAreChosenInTheSettings`, `GameViewTest.aKeyZoomsAllTheWayOutKeysZoomByHandAndTheAutomaticZoomCanBeOff`, `GameViewTest.zoomingByHandChangesThePictureInAPlayersOwnPane`, `GameViewTest.theZoomAndFireKeysActOnTheSlotTheirPlayerFlies`, `GameViewTest.zoomingOutByHandWidensTheSharedCameraToo`, `GameViewTest.theZoomByHandWorksWithTheAutomaticZoomOff` | – |
| FX_R08.12 | Ska | klar | `GameSessionTest.theAutomaticZoomAndASplitScreenFromTheStartAreChosenInTheSettings`, `GameViewTest.oneCameraFramesEveryoneWhileTheyFitAndEachGetsAPaneWhenTheyDoNot`, `GameViewTest.whenEveryShipIsDestroyedAtOnceTheSharedViewKeepsItsSize`, `GameViewTest.theSharedCameraFramesEveryShipNotJustTheFirst`, `GameRenderTest.aSplitDuelHasAPaneForEachPlayerWithADividerAndTheirDisplays`, `GameRenderTest.aSharedDuelShowsBothPlayersInTheirColoursInOnePane` | – |
| FX_R08.16 | Bör | klar | `AutoZoomTest.atHalfPaceAZoomInChangesHalfAsMuchToo`, `GameViewTest.whileAPlayerFiresItsZoomChangesAtMostHalfAsFast`, `GameViewTest.whileAPlayerFiresTheSharedViewChangesAtMostHalfAsFast`, `GameViewTest.theZoomAndFireKeysActOnTheSlotTheirPlayerFlies` | – |
| FX_R09.01.01 | Ska | klar | `DuelLevelsTest.everyDuelLevelCanBePlayedByTwoToFourUnderBothRuleSets`, `GameSessionTest.theMenusLeadFromTheMainMenuThroughADuelAndItsResultsToTheEnd`, `RespawnTest.livesCanDifferAsAHandicapAndTheLastOneInTheMatchWins`, `RespawnTest.whenTheTimeIsUpTheTeamWithTheMostLivesWinsAndEqualLivesAreADraw`, `RespawnTest.twoShipsLostInTheSameStepWithTheirLastLivesAreADraw`, `RespawnTest.theFlightLabNeverEnds`, `RespawnTest.withThreePlayersTheDuelGoesOnUntilOnlyOneIsLeft` | – |
| FX_R09.04 | Ska | klar | `GameSessionTest.theMenusLeadFromTheMainMenuThroughADuelAndItsResultsToTheEnd`, `GameSessionTest.choosingARuleSetGivesEveryPlayerItsLivesAndAHandicapIsSetAfter`, `GameSessionTest.theLivesSetPerPlayerAreTheLivesInTheMatch`, `GameSessionTest.livesAndBotsFollowTheirPlayerWhenASeatBeforeThemIsEmpty`, `RespawnTest.livesCanDifferAsAHandicapAndTheLastOneInTheMatchWins` | – |
| FX_R09.10 | Ska | klar | `MatchDeterminismTest.theRuleSetIsPartOfTheStateFromTheStart`, `GameSessionTest.choosingARuleSetGivesEveryPlayerItsLivesAndAHandicapIsSetAfter`, `GameSessionTest.theRuleSetsGameSpeedIsTheMatchsSpeed`, `GameSessionTest.theRuleSetChosenInTheSetupIsTheMatchsRuleSet`, `GameSessionTest.aRuleSetsLivesAreEveryPlayersLivesInTheSetupAndInTheMatch`, `FormatsTest.modernAndClassicShipAsNamedRuleSetsAndModernIsTheStandardForDuelAndRace`, `FormatsTest.aRuleSetWithValuesOutsideTheirRangeIsRejected`, `AbilityTest.withoutFuelTheAfterburnerDoesNotLightAndWithoutTheFuelRuleItTakesNone`, `CannonTest.withoutWeaponsInTheRulesNothingFiresAndTheFlightLabHasNoWeapons`, `CannonTest.theRuleSetsDamageFactorScalesTheDamage`, `MatchTest.theRuleSetsGravityFactorScalesAllGravity`, `RespawnTest.whenTheTimeIsUpTheTeamWithTheMostLivesWinsAndEqualLivesAreADraw` | – |
| FX_R09.14 | Ska | klar | `GameViewTest.aKeyZoomsAllTheWayOutKeysZoomByHandAndTheAutomaticZoomCanBeOff`, `GameViewTest.thePredictedPathIsDrawnUnderModernRulesAndNeverUnderClassic`, `FormatsTest.modernAndClassicShipAsNamedRuleSetsAndModernIsTheStandardForDuelAndRace`, `DamageTest.aDeadlyWallDestroysAShipThatTouchesItHoweverSlowly`, `MatchTest.underClassicRulesTheEngineIsNotHeldBackAtTheSoftCap`, `MatchTest.underClassicRulesNoBodyGivesASlingshotBonus` | – |
| FX_R09.15 | Bör | klar | `GameSessionTest.theRuleSetsGameSpeedIsTheMatchsSpeed`, `FormatsTest.aRuleSetWithValuesOutsideTheirRangeIsRejected`, `DuelSessionTest.theGameSpeedChangesHowManyStepsASecondHoldsButNotTheCourseOfTheGame` | – |
| FX_R12.01 | Ska | klar | `ComputerShipsTest.theDroneAndTheFighterHuntWithTheirGuns`, `DuelBotTest.aBotOfEveryLevelHuntsDownAShipThatDoesNothing`, `DuelBotTest.theBotActsOnlyThroughTheControlsAPlayerHas`, `MatchDeterminismTest.aMinuteOfABotDuelEndsInTheRecordedState` | – |
| FX_R12.10 | Ska | klar | `ComputerShipsTest.noComputerShipFiresOrBombsAtAShipThatIsProtectedAfterComingBack`, `ComputerShipsTest.noBomberDropsABombOnAShipThatIsProtectedAfterComingBack`, `DuelBotTest.noBotFiresAtAShipThatIsProtectedAfterComingBack` | – |
| FX_R12.13 | Ska | klar | `DuelBotTest.aBotOfEveryLevelHuntsDownAShipThatDoesNothing`, `DuelBotTest.aBotOfEveryLevelFiresAtOnceAtAShipInFlightCloseInFront`, `DuelBotTest.aBotOfEveryLevelKeepsClearOfAPlanetItIsFallingToward`, `DuelBotTest.aBotOfEveryLevelKeepsOffTheFloorOfACave`, `DuelBotTest.twoBotsOfEachLevelFightADuelToTheEnd`, `DuelLevelsTest.twoMediumBotsFinishADuelOnEveryLevel`, `DuelLevelsTest.aBotOfEveryLevelFinishesAShipThatLandsAndSitsStillOnEveryLevel`, `GameSessionTest.theMenusLeadFromTheMainMenuThroughADuelAndItsResultsToTheEnd` | – |
| FX_R13.01 | Ska | klar | `GameSessionTest.theResultsNameEachPlayerByTheirNumberAndCountTheirFlight`, `DuelSessionTest.everyShotHitAndKillIsBookedOnThePlayerWhoMadeIt`, `DuelSessionTest.slingshotBonusesAreCounted`, `DuelSessionTest.whenTheSecondPlayerShootsItsHitsAndKillAreItsOwnAndFlightTimeLeavesOutTheTimeDestroyed`, `DuelSessionTest.flightTimeLeavesOutTheTimeLanded`, `DuelSessionTest.topSpeedIsTheSpeedInAnyDirectionAndFuelUsedSurvivesTheFullTankOfANewShip`, `DuelSessionTest.aRamIsNoHitAndAShipThatDestroysItselfMakesNoKill` | – |
| FX_R13.02 | Ska | pågår | `GameSessionTest.theMenusLeadFromTheMainMenuThroughADuelAndItsResultsToTheEnd`, `GameSessionTest.aPlayerStillFiringWhenTheMatchEndsDoesNotSkipTheResults` | – |
| FX_R13.03 | Bör | klar | `GameSessionTest.aSeriesGoesOnUntilSomeoneHasTheWinsNeeded`, `DuelSessionTest.aSeriesIsWonByTheFirstToTheWinsNeededAndDrawsCountForNoOne` | – |
| FX_R15.01 | Ska | klar | `AudioTest.everyShipHasAnEngineThatFollowsTheThrottleAndIsTheDeepestSound`, `AudioTest.theEngineIsTheDeepestSoundAtEveryThrottleWithTheAfterburnerToo`, `AudioTest.theEngineLoopsWithoutABreakAndIsHeardOnTheSideItsShipIsOn`, `GdxAudioTest.everySoundIsLoadedOnceFromItsOwnFileNothingWhilePlayingAndAllAreFreedAtTheEnd` | – |
| FX_R15.02 | Ska | pågår | `AudioTest.everyEventHasASoundOfItsOwn`, `AudioTest.aHullOrATankRunningLowIsWarnedOfOnce` | – |
| FX_R15.03 | Ska | klar | `AudioTest.soundsArePlacedLeftOrRightAndAreQuieterFarFromTheCamera`, `AudioTest.aSoundAtAnEventIsPlayedToTheSideItHappenedOnAndQuieterFarAway`, `AudioTest.theEngineLoopsWithoutABreakAndIsHeardOnTheSideItsShipIsOn`, `AudioTest.aSoundFarAboveOrBelowTheCameraIsQuieterToo`, `GameViewTest.withASplitScreenEachPaneHearsFromItsOwnShip`, `GdxAudioTest.everySoundIsLoadedOnceFromItsOwnFileNothingWhilePlayingAndAllAreFreedAtTheEnd` | – |
| FX_R15.07 | Ska | pågår | `AudioTest.effectsAndInterfaceHaveVolumesOfTheirOwn`, `AudioTest.theVolumeOfEverythingScalesEverySound` | – |
| FX_R15.08 | Ska | klar | `AudioTest.thirtyTwoSoundsPlayAtOnceAndTheLeastImportantGivesWay`, `AudioTest.whenEveryVoiceIsTakenTheLeastImportantSoundGivesWayNotAMoreImportantOne`, `GdxAudioTest.everySoundIsLoadedOnceFromItsOwnFileNothingWhilePlayingAndAllAreFreedAtTheEnd`, `DesktopLauncherTest.theWindowHasMoreSoundSourcesThanTheGameHasVoices` | – |
| FX_R15.09 | Ska | klar | `AudioTest.aFailingSoundIsLoggedAndTheGameGoesOn`, `AudioTest.aSoundTheSystemRefusesWithoutThrowingIsLoggedToo`, `AudioTest.anEngineThatCannotBeChangedIsLoggedAsAnError`, `AudioTest.eachSoundThatFailsIsLoggedOnceAndEveryOneOfThem` | – |
| FX_R15.10 | Bör | klar | `AudioTest.everySoundIsAFileMadeFromItsParameterFile`, `GdxAudioTest.everySoundIsLoadedOnceFromItsOwnFileNothingWhilePlayingAndAllAreFreedAtTheEnd`, `FormatsTest.everyShippedSoundIsAParameterFileAndAWrongValueNamesTheFileAndTheField` | – |
| FX_R15.11 | Ska | pågår | `AudioTest.everySoundIsAFileMadeFromItsParameterFile` | – |
| FX_R15.12 | Ska | pågår | `AudioTest.theInventoryListsEveryFileTheGameShipsWith` | – |
| FX_R16.01 | Ska | klar | `GameViewTest.theHeadsUpDisplayShowsWhatTheShipHasLeftItsSpeedWeaponLivesAndGoal`, `GameViewTest.theDisplayShowsWhatTheShipHasLeftAsItChanges`, `GameViewTest.theDisplayShowsTheFuelBurntAndTheLivesLost`, `GameRenderTest.aSplitDuelHasAPaneForEachPlayerWithADividerAndTheirDisplays` | – |
| FX_R16.04 | Ska | pågår | `GameSessionTest.theMenusLeadFromTheMainMenuThroughADuelAndItsResultsToTheEnd`, `WavesGameTest.theWavesAreChosenPlayedShownEndedWithTheirResultsAndRecorded`, `GameRenderTest.theMainMenuAndTheDuelSetupMatchTheirReferences` | – |
| FX_R16.05 | Ska | pågår | `GameSessionTest.escapePausesAndWhilePausedNoGameTimePasses`, `GameSessionTest.escapeGoesBackFromEveryMenuAndTheProgramEndsFromTheMainMenu`, `InputMapperTest.theMenusAreReachedFromTheFixedKeysFromEveryPlayersKeysAndFromGamepads`, `GameRenderTest.thePauseMenuIsDrawnOverTheMatchWithoutTheDisplays`, `GameTest.theWindowEndsTheProgramWhenTheGameAsksAndOnlyThen` | – |
| FX_R16.06 | Ska | pågår | `GameSessionTest.theSettingsChangeAtOnceShowTheKeysInForceAndAreSavedOnTheWayOut`, `GameSessionTest.settingsThatNameAnActionTheGameHasNotStillOpenTheGame`, `GameViewTest.theEffectsSettingDecidesHowMuchExhaustAndHowManyFrontsAreDrawn`, `FormatsTest.theSettingsAreReadWrittenAndCheckedLikeEveryOtherFile` | – |
| FX_R16.14 | Bör | klar | `GameSessionTest.theKeyTesterListsTheKeysHeldTogether`, `InputMapperTest.theKeyTesterSeesEveryKeyHeldAtOnce` | – |
| FX_R16.15 | Bör | pågår | – | – |
| FX_R18.02 | Ska | pågår | – | – |

## W4

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R01.03 | Ska | pågår | `CannonTest.aHitPassesTheShotsMomentumOnAndTheGunRecoilsSoNoneIsMadeOrLost`, `DamageTest.shipsBounceApartByMassAndTheHeavyOneIsMovedLess`, `ExplosionTest.theExplosionThrowsShrapnelThatHurtsAndPushesWhatItHits`, `LooseCollisionTest.aStoneThrownAtAShipPushesItByItsMomentumAndHurtsIt`, `LooseCollisionTest.aShipFlyingIntoAStonePushesItAway`, `LooseCollisionTest.twoStonesBounceOffEachOtherByMomentumAndMass`, `LooseCollisionTest.aFastStoneNeverPassesThroughAShip`, `LooseCollisionTest.aStoneNeverCarriesAShipThroughAWall`, `OffAxisTest.recoilAndAHitsPushFollowTheShotUpwardToo`, `OffAxisTest.aLooseCollisionAtAnAngleKeepsMomentumInBothDirections` | – |
| FX_R05.01 | Ska | pågår | – | – |
| FX_R05.01.01 | Ska | pågår | `CapTest.levelAHoldsTwoHundredShipsAndLooseObjectsAndRefusesAnother`, `StepTimeTest.aStepTakesAtMostFourMillisecondsOnAverageUnderFullLoad` | – |
| FX_R05.01.02 | Ska | pågår | `CapTest.whenLevelBIsFullTheOldestShotEndsSoANewOneCanBeFired`, `StepTimeTest.aStepTakesAtMostFourMillisecondsOnAverageUnderFullLoad` | – |
| FX_R05.01.03 | Ska | pågår | `ParticleTimeTest.aFrameOfTwentyThousandParticlesTakesAtMostFourMilliseconds` | – |
| FX_R05.02 | Ska | pågår | `JetTest.theJetPushesAShotAsIfItWeighedAtLeastTheLeastMass`, `LevelWorldTest.dragSlowsEverythingInFlightByItsSharePerSecondAndNoneMeansNone`, `LevelWorldTest.aZonePullsAndCarriesWhatIsInsideItAndNothingOutside`, `WaveTest.aWaveHurtsAShipNearItsCentreAndPushesShotsToo`, `WaveTest.aWavePushesAShotAsIfItWeighedAtLeastTheLeastMass` | – |
| FX_R05.03 | Ska | pågår | `CannonTest.aHitPassesTheShotsMomentumOnAndTheGunRecoilsSoNoneIsMadeOrLost`, `CannonTest.aShotMovesALooseObjectItHitsByItsMomentum`, `OffAxisTest.recoilAndAHitsPushFollowTheShotUpwardToo` | – |
| FX_R05.04 | Bör | klar | `CannonTest.aHitPassesTheShotsMomentumOnAndTheGunRecoilsSoNoneIsMadeOrLost`, `OffAxisTest.recoilAndAHitsPushFollowTheShotUpwardToo` | – |
| FX_R05.05 | Ska | klar | `JetTest.whatLiesInTheJetIsPushedBackByTheEngineFallingToNothingAtItsEnd`, `JetTest.aStrongerEngineHasALongerJet`, `JetTest.theJetPushesAnotherShipByItsMass`, `JetTest.theJetPushesAShotAsIfItWeighedAtLeastTheLeastMass`, `JetTest.aBigObjectIsPushedByThePartOfItThatReachesIntoTheJet`, `OffAxisTest.theJetPushesStraightBackWhateverWayTheShipPoints` | – |
| FX_R05.08 | Ska | pågår | `AsteroidTest.aShipThatShootsAHeavyAsteroidApartIsNotHitByItsOwnShotsInTheBlast`, `SandboxTest.anExplosionsFrontPushesEverythingWithinReachStraightAwayByItsMass`, `WaveTest.theFrontPushesEachObjectOnceHoweverLongItTakesToPass` | – |
| FX_R05.09 | Ska | klar | `ExplosionTest.theHeavierTheWreckTheMoreShrapnelUpToTheMost`, `ExplosionTest.theExplosionThrowsShrapnelThatHurtsAndPushesWhatItHits`, `ExplosionTest.shrapnelBelongsToTheWreckNotToTheShipThatDestroyedIt` | – |
| FX_R05.13 | Ska | pågår | `AsteroidTest.anAsteroidIsWornDownByShotsAndExplodesWhenItsHullRunsOut`, `CannonTest.aShotMovesALooseObjectItHitsByItsMomentum`, `JetTest.theJetPushesAnotherShipByItsMass`, `JetTest.aBigObjectIsPushedByThePartOfItThatReachesIntoTheJet`, `LooseCollisionTest.aStoneThrownAtAShipPushesItByItsMomentumAndHurtsIt`, `LooseCollisionTest.aShipFlyingIntoAStonePushesItAway`, `LooseCollisionTest.twoStonesBounceOffEachOtherByMomentumAndMass`, `LooseCollisionTest.anAsteroidThatHitsAShipHardEnoughExplodesOnThatShipsAccount`, `OffAxisTest.aLooseCollisionAtAnAngleKeepsMomentumInBothDirections` | – |
| FX_R05.14 | Ska | klar | `ParticlesTest.whenTheStoreIsFullTheOldestParticleGivesWayNotTheOneNearestItsEnd`, `CapTest.aFullLevelBLosesNoShotButByItsLifeOrAHit` | – |
| FX_R05.16 | Ska | klar | `CapTest.whenLevelBIsFullTheOldestShotEndsSoANewOneCanBeFired`, `CapTest.whenLevelBIsFullAShotThatDestroysAShipEndsThereAndAllTheWrecksShrapnelFlies`, `CapTest.levelAHoldsTwoHundredShipsAndLooseObjectsAndRefusesAnother` | – |
| FX_R06.04.07 | Ska | klar | `FormatsTest.aWeaponFromVersionOneDoesNotExplodeAndTheBombDoes`, `BombTest.theSecondButtonDropsABombThatExplodesWhenItsFuseRunsOut`, `BombTest.aBombGoesOffWhereItHitsAndPushesMoreThanItHurts`, `BombTest.aBombThatGoesOffOnItsFuseLeavesItsThrowerAlone` | – |
| FX_R06.07 | Ska | klar | `ExplosionTest.aDestroyedShipExplodesWithOneWaveWhoseSizeFollowsItsMass`, `ExplosionTest.theExplosionThrowsShrapnelThatHurtsAndPushesWhatItHits` | – |
| FX_R07.03.04 | Ska | klar | `CameraAndSceneTest.anAsteroidIsDrawnAsItsOutlineAndAStoneAsACircle`, `FormatsTest.aLevelWrittenInVersionThreeGetsLooseObjectsThatCannotBeDestroyed`, `FormatsTest.anAsteroidHasAHullAndAnOutlineAndWrongOnesAreRejected`, `AsteroidTest.anAsteroidIsWornDownByShotsAndExplodesWhenItsHullRunsOut`, `AsteroidTest.aStoneWithoutAHullIsNeverDestroyed`, `AsteroidTest.aWaveNearItsCentreWearsAnAsteroidDownAndItsShrapnelHurtsAnyone`, `LooseCollisionTest.anAsteroidThatHitsAShipHardEnoughExplodesOnThatShipsAccount`, `OffAxisTest.aHeavierAsteroidExplodesInALargerWaveWithMoreShrapnel` | – |
| FX_R08.14 | Ska | klar | `GameSessionTest.aRaceIsChosenInTheMenuPlayedAloneAndShownGateByGate`, `GameSessionTest.theRadarMarksEveryGateTheNextLargestAndTheArrowPointsTowardIt`, `GameViewTest.theRadarShowsTheWholeLevelWithItsBodiesWallsShipsAndThePartThePaneShows`, `GameViewTest.anArrowAtTheEdgePointsTowardTheNearestEnemyOutsideThePicture`, `GameViewTest.theRadarFadesWhileAShipIsUnderIt`, `GameViewTest.whereTheEdgeWrapsTheArrowPointsTheShortWayAcrossIt` | – |
| FX_R08.15 | Ska | klar | `GameViewTest.aLargerExplosionHasALargerFlashMoreSparksAndSmokeAndShakesTheCameraMore`, `GameViewTest.theShakeThrowsTheCameraAboutDiesAwayAndIsScaledByTheSetting` | – |
| FX_R14.01 | Ska | klar | `GameViewTest.theRingsThatBendThePictureAreTheSimulationsWavesAtMostEightNewestFirst`, `FormatsTest.aTuningFileFromWaveThreeGetsTheShockwaveValuesOfWaveFour`, `ExplosionTest.aDestroyedShipExplodesWithOneWaveWhoseSizeFollowsItsMass`, `WaveTest.aWaveIsAnEventWithCentreImpulseFrontAndReachThatGrowsUntilItIsGone` | – |
| FX_R14.02 | Ska | pågår | `AsteroidTest.aWaveNearItsCentreWearsAnAsteroidDownAndItsShrapnelHurtsAnyone`, `AsteroidTest.aShipThatShootsAHeavyAsteroidApartIsNotHitByItsOwnShotsInTheBlast`, `SandboxTest.anExplosionsFrontPushesEverythingWithinReachStraightAwayByItsMass`, `WaveTest.theFrontPushesEachObjectOnceHoweverLongItTakesToPass`, `WaveTest.aWaveHurtsAShipNearItsCentreAndPushesShotsToo`, `WaveTest.aWavePushesAShotAsIfItWeighedAtLeastTheLeastMass` | – |
| FX_R14.03 | Ska | pågår | `GameViewTest.theRingsThatBendThePictureAreTheSimulationsWavesAtMostEightNewestFirst`, `GameViewTest.withTheEffectsAtNothingNoRingBendsThePicture`, `RenderChainTest.interfaceIsDrawnLastAndIsNotDistorted`, `RenderChainTest.theShockwaveBendsTheImageAroundItsOwnCentre` | – |
| FX_R14.04 | Ska | pågår | `GameViewTest.theRingsThatBendThePictureAreTheSimulationsWavesAtMostEightNewestFirst`, `FrameContextTest.acceptsUpToEightShockwaveFronts` | – |
| FX_R14.05 | Ska | klar | `ExplosionTest.aDestroyedShipExplodesWithOneWaveWhoseSizeFollowsItsMass`, `OffAxisTest.aHeavierAsteroidExplodesInALargerWaveWithMoreShrapnel` | – |
| FX_R14.13 | Ska | pågår | `AudioTest.aLargerExplosionIsHeardDeeperAndFartherAway`, `GameViewTest.aLargerExplosionHasALargerFlashMoreSparksAndSmokeAndShakesTheCameraMore`, `ExplosionTest.theHeavierTheWreckTheMoreShrapnelUpToTheMost`, `OffAxisTest.aHeavierAsteroidExplodesInALargerWaveWithMoreShrapnel` | – |
| FX_R14.14 | Bör | klar | `GameViewTest.aShipsContactThrowsSparksInProportionToHowHardItHit`, `GameViewTest.aHitOnTheShieldShowsTheSideItCameFromAndFades` | – |
| FX_R14.16 | Ska | pågår | `GameSessionTest.eachEffectHasItsOwnRowAndTurningOneDownLeavesTheOthers`, `GameViewTest.eachEffectAtHalfIsDrawnAtHalf`, `GameViewTest.eachEffectFollowsItsOwnSettingAndNoOther`, `GameViewTest.withEveryEffectAtNothingTheGameIsDrawnWhole`, `GameViewTest.withTheEffectsAtNothingNoRingBendsThePicture`, `FormatsTest.aVersionOneSettingsFileGivesEachEffectTheShareItHadAndEachIsCheckedOnItsOwn` | – |
| FX_R14.17 | Ska | klar | `GameViewTest.shipsAndShotsAreDrawnAfterEveryParticleFlashAndPuffOfSmoke` | – |
| FX_R18.17 | Bör | klar | `StepTimeTest.aStepAllocatesNothingForEachObjectItMoves` | – |
| FX_R19.02 | Ska | pågår | `StepTimeTest.aStepTakesAtMostFourMillisecondsOnAverageUnderFullLoad` | – |

## W5

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R01.05 | Ska | pågår | `EditorWindowTest.aLevelBuiltWithTheMouseAndKeysIsSavedAsOwnAndPlayedFromTheGamesMenu`, `CommandsTest.aPlayableLevelIsBuiltWithEditsAloneWithoutWritingTheFile` | – |
| FX_R01.08 | Bör | pågår | `GravityRolesTest.inTheMineAShipThatGivesNoGasFallsAndOneThatHoldsItsHeightBurnsFuel`, `GravityRolesTest.aShipOnABastionsPadIsShelteredFromShotsThatHitItWhenTheShieldIsGone`, `GravityRolesTest.withScarceFuelASlingRoundAPlanetGivesSpeedThatCostsNoFuel`, `GravityRolesTest.roundThePlanetTheRacingBotGetsTheSlingBonusOnTheCourse`, `GravityRolesTest.theCanalHasNoGravityAnywhere`, `GravityRolesTest.inTheWellAShipThatOnlyFallsGainsSpeedForNothingAndKeepsItThroughTheBottom`, `GravityRolesTest.inTheSolarWindAShipThatTakesTheGateByAPlanetWithoutSteeringIsPulledIntoIt`, `GameSessionTest.theSetupShowsTheChosenLevelsDescriptionWhichSaysWhatGravityIsFor`, `ShippedLevelsTest.everyLevelSaysWhatGravityIsForAndIsBuiltForIt` | – |
| FX_R02.12 | Ska | klar | `EquipmentTest.aShipLandedOnAnEquipmentPadSwapsItsEquipmentAndHasItsRoundsFilled`, `LevelWorldTest.aShipLandedOnAPadOfItsTeamIsFilledUpAndMended` | – |
| FX_R03.05 | Bör | klar | `GameSessionTest.theEquipmentAndBombsChosenBeforeTheDuelAreFlownAndRecorded` | – |
| FX_R03.06 | Ska | klar | `GameSessionTest.theEquipmentAndBombsChosenBeforeTheDuelAreFlownAndRecorded`, `CheckTest.theStartPointsAreJudgedWithTheHeaviestLoadAPlayerMayChoose`, `FormatsTest.aShipFileOfVersionTwoCarriesBothPiecesOfEquipmentWeightlessAndNoAmmunition`, `EquipmentTest.aShipAcceleratesByItsEngineOverTheMassOfHullEquipmentAmmunitionAndFuel`, `EquipmentTest.eachRoundFiredLeavesTheShipLighterAndWithoutRoundsTheWeaponIsSilent`, `EquipmentTest.aStartPointIsCheckedForTheEngineWithTheLoadThePilotCarries` | – |
| FX_R03.07 | Ska | klar | `GameSessionTest.theEquipmentAndBombsChosenBeforeTheDuelAreFlownAndRecorded`, `EquipmentTest.aShipLandedOnAnEquipmentPadSwapsItsEquipmentAndHasItsRoundsFilled`, `EquipmentTest.onAPadWithoutEquipmentTheAbilityFiresAndNothingIsFilled`, `EquipmentTest.aShipComesBackWithTheRoundsItsPilotChose`, `EquipmentTest.aPilotCarriesOnlyWhatItsClassCanCarry` | – |
| FX_R03.09 | Ska | pågår | `GravityRolesTest.withScarceFuelASlingRoundAPlanetGivesSpeedThatCostsNoFuel`, `LevelWorldTest.theEngineBurnsFuelByItsGasAndADryEngineGivesNothing`, `LevelWorldTest.unlimitedFuelNeverRunsOutAndScarceFuelIsAShareOfTheTank`, `LevelWorldTest.aShipComesBackWithTheShareOfATankItStartedWith`, `RaceTest.aDryRacerGlidingTowardItsNextGateFliesOnAndFinishes`, `RaceTest.aRacerLandedWithAnEmptyTankComesBackAtItsLastGateWithThePenaltyAndAFullTank` | – |
| FX_R03.15 | Ska | klar | `LevelWorldTest.theEngineBurnsFuelByItsGasAndADryEngineGivesNothing`, `LevelWorldTest.aShipLandedOnAPadOfItsTeamIsFilledUpAndMended`, `LevelWorldTest.aPadOfAnotherTeamServesNothingAndAPadOpenToAllServesEveryone`, `PickupTest.fuelEnergyAndRoundsAreGivenUpToWhatTheShipHoldsOnceAndThePickupIsGone` | – |
| FX_R04.16 | Ska | klar | `LevelWorldTest.dragSlowsEverythingInFlightByItsSharePerSecondAndNoneMeansNone`, `LevelWorldTest.aZonePullsAndCarriesWhatIsInsideItAndNothingOutside`, `PredictionTest.thePredictedPathFollowsTheLevelsDragCurrentsSoftEdgeAndWrap` | – |
| FX_R07.01 | Ska | klar | `FormatsTest.aLevelOfTheCurrentVersionIsReadWithEveryFieldInPlace`, `FormatsTest.aLevelOfVersionFourGetsAWallAtTheEdgeNoDragAFullTankAndTheDuel`, `FormatsTest.eachWorldSettingOfALevelIsCheckedAndAWrongOneIsNamed`, `FormatsTest.aPullInOneDirectionStrongerThanAnyLevelNeedsIsRejected`, `NumbersTest.aFieldLargerThanAnyWorldCanHoldIsRefusedThoughItIsANumber` | – |
| FX_R07.02 | Ska | pågår | `WideLevelTest.aShipFliesTheSameAtTheFarEndOfTheWidestLevelAsOnALevelOneScreenWide`, `GameSessionTest.theWidestLevelIsRacedFromTheMenuAsOneAScreenWide` | – |
| FX_R07.03.03 | Ska | klar | `GameViewTest.padsZonesAndGravityPointsAreDrawnSoThatTheirUseCanBeSeen`, `GameRenderTest.padsZonesGravityPointsAndWallMaterialsAreDrawnByWhatTheyDo`, `LevelWorldTest.aGravityPointPullsOrPushesWithoutABodyAndFadesToNothingAtItsRange`, `ShipControlTest.aGravityPointsReachAndAZoneThatMovesThingsAreNotBrakedByTheSoftCap` | – |
| FX_R07.03.08 | Ska | klar | `GameViewTest.padsZonesAndGravityPointsAreDrawnSoThatTheirUseCanBeSeen`, `GameRenderTest.padsZonesGravityPointsAndWallMaterialsAreDrawnByWhatTheyDo`, `EquipmentTest.aShipLandedOnAnEquipmentPadSwapsItsEquipmentAndHasItsRoundsFilled`, `EquipmentTest.onAPadWithoutEquipmentTheAbilityFiresAndNothingIsFilled`, `LevelWorldTest.aShipLandedOnAPadOfItsTeamIsFilledUpAndMended`, `LevelWorldTest.aPadOfAnotherTeamServesNothingAndAPadOpenToAllServesEveryone`, `LevelWorldTest.aShipComesBackOnTheCheckpointPadItLastLandedOn` | – |
| FX_R07.03.09 | Ska | pågår | `GameViewTest.padsZonesAndGravityPointsAreDrawnSoThatTheirUseCanBeSeen`, `GameRenderTest.aRaceInTheCanalShowsTheNextGateTheCurrentAndTheRaceDisplay`, `GameRenderTest.padsZonesGravityPointsAndWallMaterialsAreDrawnByWhatTheyDo`, `LevelWorldTest.aZonePullsAndCarriesWhatIsInsideItAndNothingOutside`, `LevelWorldTest.aZoneHurtsAShipInsideItAndCanForbidFiring`, `PredictionTest.thePredictedPathFollowsTheLevelsDragCurrentsSoftEdgeAndWrap`, `ShipControlTest.aGravityPointsReachAndAZoneThatMovesThingsAreNotBrakedByTheSoftCap` | – |
| FX_R07.03.10 | Ska | klar | `GameRenderTest.aRaceInTheCanalShowsTheNextGateTheCurrentAndTheRaceDisplay`, `RaceTest.aRaceIsWonByPassingTheGatesInOrderTheWayTheyPoint`, `RaceTest.aGateCountsOnlyWhenTheShipPassesWithinItsWidth`, `RaceTest.passingTheLastGateFinishesTheRaceAndTheFastestWins`, `RaceTest.aGatePassedTheWrongWayDoesNotCount` | – |
| FX_R07.04 | Ska | pågår | `SchemaTest.everyFieldALevelFileStoresCanBeChangedInTheEditorAndIsSaved`, `FormatsTest.eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed`, `FormatsTest.eachFieldOfAComputerShipAPathAndAWaveIsCheckedAndAWrongOneIsNamed`, `ComputerShipTest.whatAComputerShipOrAWaveNamesMustBeThereAndBeItsBehavioursOwn` | – |
| FX_R07.05 | Ska | klar | `GameViewTest.whereTheEdgeWrapsTheArrowPointsTheShortWayAcrossIt`, `GameViewTest.beyondASoftEdgeThePlayerIsToldToTurnBack`, `LevelRulesTest.whereTheEdgeWrapsAFloorWithOpenSkyAcrossTheSeamIsAnError`, `LevelRulesTest.whereTheEdgeWrapsAShaftWhoseWallsGoOnAcrossTheSeamIsNoProblem`, `LevelRulesTest.aSeamIsJudgedAlongItsWholeLengthWhereverItsSidesDiffer`, `LevelRulesTest.aLooseObjectIsCheckedAcrossTheSeamWithItsOwnSize`, `LevelRulesTest.theSeamsOfTheLargestWrappingLevelAreCheckedInAMomentWhateverItHolds`, `LevelRulesTest.aSmallObjectIsJudgedAlongTheWholeSeamToo`, `LevelWorldTest.anEdgeThatIsAWallStopsAShipAtTheEdgeOfTheField`, `LevelWorldTest.anEdgeThatWrapsLetsAShipOutOnOneSideAndInOnTheOther`, `LevelWorldTest.whatWouldWrapIntoAWallIsHeldBackAtTheEdgeInstead`, `LevelWorldTest.beyondASoftEdgeAGrowingPullBringsTheShipBack`, `LevelWorldTest.beyondASoftEdgeThePullGrowsWithTheDistanceOut`, `PredictionTest.thePredictedPathFollowsTheLevelsDragCurrentsSoftEdgeAndWrap`, `RaceTest.whereTheEdgeWrapsFallingThroughItTowardTheGateCountsAsComingNearer` | – |
| FX_R07.06 | Ska | klar | `GameViewTest.aSharpWallIsRedAndASpringyWallIsDottedAlongItsEdges`, `GameRenderTest.padsZonesGravityPointsAndWallMaterialsAreDrawnByWhatTheyDo`, `LevelWorldTest.aWallsMaterialSetsHowMuchBouncesBackAndHowMuchItRubsOff`, `LevelWorldTest.aWallsMaterialSetsHowMuchAHardContactHurts` | – |
| FX_R07.08 | Ska | klar | `GameViewTest.padsZonesAndGravityPointsAreDrawnSoThatTheirUseCanBeSeen`, `GameRenderTest.padsZonesGravityPointsAndWallMaterialsAreDrawnByWhatTheyDo`, `LevelWorldTest.aShipLandedOnAPadOfItsTeamIsFilledUpAndMended`, `LevelWorldTest.aPadOfAnotherTeamServesNothingAndAPadOpenToAllServesEveryone` | – |
| FX_R08.07 | Ska | klar | `GameViewTest.theCameraComesNoCloserAndGoesNoFartherThanTheLevelSays`, `GameViewTest.aBodyTooLargeForTheFarthestViewIsShownWholeByTheRadar` | – |
| FX_R09.01.02 | Ska | klar | `RaceBotTest.aRacingBotFinishesEveryShippedRaceLevel`, `GameSessionTest.fourRacersRaceFromTheMenuAndAllFourAreInTheResults`, `GameSessionTest.aRaceFirstToTheFinishEndsWhenTheFirstRacerIsThrough`, `GameSessionTest.aRaceIsChosenInTheMenuPlayedAloneAndShownGateByGate`, `GameSessionTest.theRacingBotFliesARaceFromTheMenuAndTheResultsShowTheBestTimeItCannotBeat`, `RaceTest.aRaceIsWonByPassingTheGatesInOrderTheWayTheyPoint`, `RaceTest.passingTheLastGateFinishesTheRaceAndTheFastestWins`, `RaceTest.whenARacesTimeRunsOutTheFastestFinisherWinsAndWithoutOneNobody`, `RaceTest.firstToTheFinishEndsTheRaceWhenOneShipHasPassedTheLastGate` | – |
| FX_R09.02 | Ska | klar | `GameSessionTest.aLevelThatIsNotForDuelsIsNotOfferedForADuel`, `GameSessionTest.aRaceIsChosenInTheMenuPlayedAloneAndShownGateByGate`, `RaceTest.aRaceIsRefusedOnALevelThatIsNotForRaces` | – |
| FX_R09.03 | Ska | pågår | `RaceTest.whenARacesTimeRunsOutTheFastestFinisherWinsAndWithoutOneNobody`, `RespawnTest.whenTheTimeIsUpTheTeamWithTheMostLivesWinsAndEqualLivesAreADraw` | – |
| FX_R09.05 | Ska | klar | `GameSessionTest.aRaceIsChosenInTheMenuPlayedAloneAndShownGateByGate`, `GameSessionTest.theRacingBotFliesARaceFromTheMenuAndTheResultsShowTheBestTimeItCannotBeat`, `BestTimesTest.aFasterTimeIsKeptPerLevelAndRuleSetAndSurvivesARestart`, `BestTimesTest.aBotsTimeAndAnUnfinishedRaceAreNoRecord`, `GameRenderTest.aRaceInTheCanalShowsTheNextGateTheCurrentAndTheRaceDisplay`, `RecordsFormatTest.aBestTimeIsKeptPerLevelModeAndRuleSetWithTheMarkOfChangedRules`, `LevelRulesTest.aRaceGateWhoseCentreIsInAWallIsAnErrorSinceRacersComeBackThere`, `LevelRulesTest.aRaceGateNeedsRoomForAPushedRacerAndAnEngineThatCanLeave`, `RaceTest.aRaceIsWonByPassingTheGatesInOrderTheWayTheyPoint`, `RaceTest.passingTheLastGateFinishesTheRaceAndTheFastestWins`, `RaceTest.aRacerThatComesNoNearerItsNextGateForAWhileIsBroughtBackToTheLastGate`, `RaceTest.whereTheEdgeWrapsFallingThroughItTowardTheGateCountsAsComingNearer`, `RaceTest.aRacerSlowlyNearingAFarGateIsNotTakenBack`, `RaceTest.aDryRacerGlidingTowardItsNextGateFliesOnAndFinishes`, `RaceTest.aRacerLandedWithAnEmptyTankComesBackAtItsLastGateWithThePenaltyAndAFullTank`, `RaceTest.aDestroyedRacerComesBackAtItsLastGateWithAPenalty` | – |
| FX_R09.11 | Ska | klar | `EditorWindowTest.everyShippedLevelOpensInTheEditorAndIsSavedAsOwn`, `GameSessionTest.theGameOffersFiveDuelLevelsTwoOfThemCavesAndFiveRaceLevels`, `ShippedLevelsTest.noGateOfARaceLevelReachesIntoABody`, `ShippedLevelsTest.inTheCanalEveryGateInACurrentSpansItFromBankToBank`, `ShippedLevelsTest.inTheCanalEveryGateReachesFromWallToWall` | – |
| FX_R11.01 | Ska | pågår | `EditorSessionTest.leavingWithChangesNotSavedWarnsFirstAndThenGoesBackToTheMainMenu`, `EditorWindowTest.testPlayStartsWithinTwoSecondsWhereChosenAndGoesBackToTheEditor` | – |
| FX_R11.02 | Ska | klar | `EditorDetailTest.ctrlSSavesOnesOwnLevelAndAFileThatCannotBeWrittenLeavesItUnsaved`, `EditorSessionTest.thePropertyPanelShowsTheLevelsFieldsWithLabelHelpUnitAndValue`, `EditorSessionTest.aChangeInThePanelGoesThroughTheDocumentAndIsUndoneAndRedoneByKey`, `EditorWindowTest.aLevelBuiltWithTheMouseAndKeysIsSavedAsOwnAndPlayedFromTheGamesMenu`, `EditorWindowTest.everyShippedLevelOpensInTheEditorAndIsSavedAsOwn`, `EditorWindowTest.aNewLevelSavedAsOwnTakesTheNameTypedAndTheSetupKeepsItsChoices`, `EditorWindowTest.openingSavingAndNamingSayWhatTheyDid`, `HomeDirectoryTest.aFileThatCannotBeWrittenIsSaidSoAndLeavesNothingBehind`, `DocumentTest.aNewLevelHasTheDefaultsOwnFieldsAndStartPointsAndNothingElse`, `DocumentTest.savingAndOpeningEveryShippedLevelGivesTheSameLevel`, `DocumentTest.aLevelBuiltInTheEditorIsOneFileThatAnotherDocumentOpensAsTheSameLevel`, `DocumentTest.theLevelsNameBuilderDescriptionModesAndSettingsCanBeSet`, `DocumentTest.aLevelThatCouldNotBeReadBackIsNotSaved`, `DocumentTest.aFileThatCannotBeReadIsAnErrorNamingTheFileAndTheField` | – |
| FX_R11.03 | Ska | pågår | `EditorDetailTest.aWallsSideIsFastenedToAStepOfFifteenDegrees`, `EditorDetailTest.aBouncyWallIsDottedAndAHurtfulOneRedAsTheGameDrawsThem`, `EditorWindowTest.aLevelBuiltWithTheMouseAndKeysIsSavedAsOwnAndPlayedFromTheGamesMenu`, `EditorWindowTest.aWallsCornersAreDrawnOnTheGridAndMovedAddedAndRemovedWithTheMouse`, `CommandsTest.aWallIsDrawnAsAPolygonWhoseCornersCanBeAddedMovedAndRemoved`, `CommandsTest.cornersAreFastenedToTheGridAndLinesToWholeStepsOfAngle`, `CommandsTest.aWallsMaterialCanBeChosen`, `ToolNumbersTest.aSnappedWallATurnedVelocityAndATurnedCornerComeOutAsZeroWhereZeroIsMeant` | – |
| FX_R11.04 | Ska | klar | `EditorDetailTest.aReleaseOrADragWithoutAPressOnTheCanvasDoesNothing`, `EditorDetailTest.severalObjectsAreTurnedScaledCopiedAndDeletedTogetherEachAsOneStep`, `EditorDetailTest.eachPlaceToolPutsItsOwnKindOfObjectWhereClicked`, `EditorWindowTest.aLevelBuiltWithTheMouseAndKeysIsSavedAsOwnAndPlayedFromTheGamesMenu`, `EditorWindowTest.objectsArePlacedMovedTurnedScaledCopiedAndDeletedWithTheMouseAndUndoneByKey`, `CommandsTest.everyKindOfObjectCanBePlacedAndGetsANameOfItsOwn`, `CommandsTest.severalObjectsOfEveryKindAreMovedTurnedAndScaledTogether`, `CommandsTest.aTurnedLooseObjectAndZoneTurnTheirVelocityAndFlowAlong`, `CommandsTest.aBodyInOrbitMovesItsOrbitAndAMoonFollowsItsBody`, `CommandsTest.severalObjectsAreCopiedAndDeletedAtOnce`, `ToolNumbersTest.aSnappedWallATurnedVelocityAndATurnedCornerComeOutAsZeroWhereZeroIsMeant`, `TransformTest.everyFieldOfEveryObjectHasADecidedRoleInMovesTurnsAndScales`, `TransformTest.eachKindOfObjectIsScaledAndTurnedAsItsFieldsSay`, `TransformTest.aStarsHeatReachesAsFarAgainWhenItsBodyIsScaledTwiceAndItsHeatStays` | – |
| FX_R11.05 | Ska | klar | `EditorSessionTest.aChangeInThePanelGoesThroughTheDocumentAndIsUndoneAndRedoneByKey`, `EditorWindowTest.objectsArePlacedMovedTurnedScaledCopiedAndDeletedWithTheMouseAndUndoneByKey`, `CommandsTest.anEditThatCannotBeCarriedOutChangesNothing`, `CommandsTest.aNewEditAfterAnUndoForgetsWhatWasUndone`, `CommandsTest.editsThatChangeNothingAreNoStepToUndo`, `CommandsTest.severalEditsGroupedAreOneStepToUndo`, `DocumentTest.theDocumentIsModifiedUntilSavedOrUndoneBackToTheSavedLevel`, `UndoTest.randomEditsUndoneAllGiveTheOriginalAndDoneAgainGiveTheEnd`, `UndoTest.theDocumentKeepsItsLastFiveHundredStepsToUndo` | – |
| FX_R11.06 | Ska | pågår | `EditorSessionTest.thePropertyPanelShowsTheLevelsFieldsWithLabelHelpUnitAndValue`, `EditorSessionTest.everyRowShowsItsFieldsDefaultAsANewLevelOrPlacedObjectHasIt`, `EditorSessionTest.aChangeInThePanelGoesThroughTheDocumentAndIsUndoneAndRedoneByKey`, `EditorSessionTest.whatCannotBeSetIsNotSetAndTheStatusSaysWhy`, `EditorWindowTest.aLevelBuiltWithTheMouseAndKeysIsSavedAsOwnAndPlayedFromTheGamesMenu`, `EditorWindowTest.theObjectListFindsAndGoesToObjectsAndTheProblemsNameTheirObject`, `SchemaTest.everyFieldOfEveryRecordInTheLevelFormatHasADescriptionAUnitAndADefault`, `SchemaTest.theUnitsAndChoicesAreThoseOfTheFormat`, `SchemaTest.theDefaultsAreWhatANewLevelAndAPlacedObjectGet` | – |
| FX_R11.07 | Ska | pågår | `EditorDetailTest.eachSourcesReachAndEngineBoundaryAreDrawnRoundIt`, `EditorDetailTest.theFieldsArrowsPointToThePlanetAndAreRedWhereItsPullBeatsTheEngine`, `EditorWindowTest.theAidsAreDrawnOnTheCanvasAndReadAtTheCursor`, `AidsTest.theFightersAccelerationIsReadFromItsShipClass`, `AidsTest.eachSourceHasItsReachAndTheCircleWhereItsPullEqualsTheFightersAcceleration`, `AidsTest.theFieldGivesThePullAtEachPointAndWhetherItBeatsTheEngine` | – |
| FX_R11.08 | Ska | klar | `EditorDetailTest.theOrbitIsDrawnRoundItsCentreAndTheBodyWhereItIsAtTheTimeShown`, `EditorDetailTest.aPlanetOnAFixedOrbitIsDrawnOnItsCircleAtTheTimeShown`, `EditorWindowTest.theAidsAreDrawnOnTheCanvasAndReadAtTheCursor`, `AidsTest.theBodiesAreWhereTheirOrbitsPutThemAtAGameTime` | – |
| FX_R11.09 | Ska | klar | `EditorDetailTest.theProbesPathIsThePredictionForTheDraggedVelocity`, `EditorWindowTest.theAidsAreDrawnOnTheCanvasAndReadAtTheCursor`, `AidsTest.aProbeBodyTakesThePathAThrownObjectTakesWithTheBodiesMoving` | – |
| FX_R11.10 | Bör | pågår | `EditorWindowTest.theViewPansZoomsAndFollowsTheOverviewAndTheShortcutsChooseTools`, `MirrorTest.aStartPointPlacedWithTheMirrorOnGetsItsImageFacingTheOtherWay`, `MirrorTest.inFourPartsAMovedObjectMovesItsThreeImagesAndUndoTakesThemAllBack`, `MirrorTest.whenTheFieldIsResizedTheImagesMoveWithItsMiddle`, `MirrorTest.anObjectOnTheMirrorLineHasNoImageOnItself`, `MirrorTest.aMoonsImagesCircleTheImagesOfItsBodyTheOtherWayRound`, `MirrorTest.aWallDrawnWithTheMirrorOnIsMirroredCornerByCorner`, `MirrorTest.aSymmetricDuelLevelIsPlayableAndSavesWithEveryImage` | – |
| FX_R11.12 | Ska | pågår | `EditorDetailTest.aWidthTooLargeForTheGameIsListedAsAProblemAndTheEditorGoesOn`, `EditorWindowTest.theObjectListFindsAndGoesToObjectsAndTheProblemsNameTheirObject`, `CheckTest.everyShippedLevelPassesTheCheck`, `CheckTest.aStartPointInAWallOrABodyIsAnError`, `CheckTest.aStartPointWhereThePullIsStrongerThanTheEngineIsAnError`, `CheckTest.theStartPointsAreJudgedWithTheHeaviestLoadAPlayerMayChoose`, `CheckTest.theStartPointsAreJudgedWithTheFighterTheGamePlaysWith`, `CheckTest.aNumberThatIsInfiniteOrNotANumberIsAnErrorNotACrash`, `CheckTest.anOrbitAroundABodyThatIsMissingIsAnError`, `CheckTest.aZoneWhollyInsideWallsIsAnError`, `CheckTest.aModeWithoutTheObjectsItNeedsIsAnError`, `CheckTest.whatWouldMakeTheFileUnreadableIsAnError`, `ExtremeNumbersTest.everyNumberOfALevelIsRefusedOrHandledWhateverItsSize` | – |
| FX_R11.15 | Ska | pågår | `EditorWindowTest.everyShippedLevelOpensInTheEditorAndIsSavedAsOwn`, `DocumentTest.aLevelBuiltInTheEditorIsOneFileThatAnotherDocumentOpensAsTheSameLevel` | – |
| FX_R11.17 | Ska | klar | `EditorDetailTest.aReleaseOrADragWithoutAPressOnTheCanvasDoesNothing`, `EditorDetailTest.aDragWithTheOtherButtonMovesTheView`, `EditorDetailTest.theOverviewMapShowsTheLevelAndThePartTheCanvasShows`, `EditorWindowTest.theOverviewMapHasABackgroundOfItsOwnAndAFittedLevelLiesClearOfIt`, `EditorWindowTest.theViewPansZoomsAndFollowsTheOverviewAndTheShortcutsChooseTools` | – |
| FX_R11.24 | Ska | klar | `EditorDetailTest.goingToAnObjectPutsItInTheMiddleOfTheView`, `EditorWindowTest.theObjectListFindsAndGoesToObjectsAndTheProblemsNameTheirObject`, `ObjectListTest.theListHoldsEveryObjectOfTheLevelInTheOrderOfTheFile`, `ObjectListTest.aBodyIsFoundWhereTheSimulationPutsItAtTheStart`, `ObjectListTest.searchFindsObjectsByAnyPartOfTheirNameWhateverTheCase`, `ObjectListTest.goingToAnObjectGivesItsMiddleAndTheSizeToShow` | – |
| FX_R11.25 | Bör | klar | `EditorDetailTest.theReadingsAreThoseOfThePhysicsAidsAtTheCursorsPlace`, `EditorWindowTest.theAidsAreDrawnOnTheCanvasAndReadAtTheCursor`, `AidsTest.atTheCursorTheEscapeSpeedIsWhatItTakesToLeave`, `AidsTest.atTheCursorTheCircularSpeedKeepsAThrowAtTheSameDistance`, `AidsTest.atTheCursorAPassTurnsAsItsSpeedSays` | – |
| FX_R11.26 | Ska | pågår | `EditorWindowTest.everyShippedLevelOpensInTheEditorAndIsSavedAsOwn`, `DocumentTest.savingAndOpeningEveryShippedLevelGivesTheSameLevel`, `DocumentTest.aShippedLevelCanBeSavedAsOnesOwnAndOpenedFromThere` | – |
| FX_R11.27 | Ska | klar | `EditorWindowTest.theObjectListFindsAndGoesToObjectsAndTheProblemsNameTheirObject`, `CheckTest.everyShippedLevelPassesTheCheck`, `CheckTest.aBodyWhosePathCrossesAWallIsWarnedOf`, `CheckTest.aBodyWhosePathCrossesAnotherBodysPathIsWarnedOf`, `CheckTest.bodiesThatGoRoundTogetherOnOneCircleAreNotWarnedOfUnlessTheyTouch`, `CheckTest.aMoonWhosePathRunsThroughABodyThatStandsStillIsWarnedOf` | – |
| FX_R13.04 | Ska | pågår | `GameSessionTest.theRacingBotFliesARaceFromTheMenuAndTheResultsShowTheBestTimeItCannotBeat`, `BestTimesTest.aFasterTimeIsKeptPerLevelAndRuleSetAndSurvivesARestart`, `BestTimesTest.aTimeSetWithOtherRulesThanTheModesStandardIsMarkedAsChangedRules`, `RecordsFormatTest.aBestTimeIsKeptPerLevelModeAndRuleSetWithTheMarkOfChangedRules` | – |
| FX_R13.09 | Ska | pågår | `ProfilesTest.aProfileIsNamedColouredAndGivenKeysAndKeptForTheNextStart`, `ProfilesTest.aPlayerWithAProfilePlaysWithItsKeysColourAndNameAndTheMatchIsAddedToIt`, `ProfilesTest.twoPeopleWhoseKeysShareAKeyCannotStart`, `ProfilesTest.theProfilesScreensSpeakEnglish`, `ProfilesFormatTest.aProfileKeepsItsNameColourKeysAndStatsThroughTheFile`, `ProfilesFormatTest.aProfilesFileThatCannotBeTrustedIsRejected` | – |
| FX_R16.09 | Ska | pågår | `ArchitectureTest.noInterfaceTextIsWrittenInSwedishInTheCodeButOnlyInTheTextFiles`, `ArchitectureTest.theRuleOnSwedishLiteralsFindsThePlantedWordsAndNothingElse`, `LanguageTest.switchingToEnglishInTheSettingsChangesTheMenusAtOnceAndTheChoiceSurvivesARestart`, `LanguageTest.theMainMenuTheSetupTheMatchAndTheResultsSpeakEnglish`, `LanguageTest.theRaceSpeaksEnglishGateByGateAndInItsResults`, `LanguageTest.anUnknownLanguageInTheSettingsGivesSwedishAndIsLogged`, `LanguageTest.aBrokenTextFileOpensTheGameOnItsFailureScreenNamingTheFileAndTheKey`, `LanguageTest.theFlightLabSpeaksTheLanguageItIsOpenedIn`, `ProfilesTest.theProfilesScreensSpeakEnglish`, `TextKeysTest.everyKeyTheCodeNamesIsInTheTextFilesAndEveryKeyThereIsNamedByTheCode`, `TextKeysTest.aMisspelledKeyAndAKeyNoCodeNamesAreBothFound`, `TextWalkTest.everyScreenInBothLanguagesTakesItsWordsFromItsOwnLanguagesFile`, `BestTimesTest.theBestTimeAndABrokenFileAreToldInTheLanguageInForce`, `TextsTest.bothLanguagesHaveTheSameKeysAndTheSamePlaceholdersForEachKey`, `TextsTest.aFileThatLacksAKeyOfTheOtherIsRefusedNamingTheFileAndTheKey`, `TextsTest.aTextWithOtherPlaceholdersThanTheOtherLanguagesIsRefusedNamingTheFileAndTheKey`, `TextsTest.anUnknownKeyOrAValueTooManyIsAnErrorAndNotASilentFallback`, `TextsTest.placeholdersAreFilledByNumberAndEverythingElseStandsAsWritten`, `TextsTest.theGamesOwnWordsForBrokenTextFilesAreTheSwedishFilesWords`, `TextsFormatTest.textsAreReadByKeyInTheirOrderWithPlaceholdersAndApostrophesAsWritten`, `TextsFormatTest.aTextWithABraceThatIsNoPlaceholderOrASkippedNumberIsRefusedNamingItsKey`, `TextsFormatTest.aFileThatCannotBeTrustedIsRefusedNamingTheFileAndTheKey` | – |
| FX_R18.14 | Ska | klar | `GameSessionTest.aPlayersOwnLevelIsOfferedAfterTheShippedOnesAndPlayed`, `GameSessionTest.anOwnLevelThatCannotBeReadIsNamedAndTheGameOpensWithoutIt`, `GameSessionTest.anOwnLevelTooLargeForTheGameIsNamedAndTheGameOpensWithoutIt`, `GameSessionTest.anOwnLevelWhoseReadingFailsIsNamedAndTheGameOpensWithoutIt`, `HomeDirectoryTest.theFilesOfAFolderAreListedInOrderAndAMissingFolderHasNone`, `HomeDirectoryTest.theShippedFilesTravelInTheProgramItselfWhereverItIsStartedFrom` | – |
| FX_R18.15 | Bör | pågår | `GameRenderTest.theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties` | – |
| FX_R19.04 | Bör | pågår | `StartTimeTest.theGameReachesItsMainMenuWithinFiveSecondsAndLoadsEveryLevelWithinTwo` | – |
| FX_R19.09 | Ska | pågår | `GameSessionTest.aPlayersOwnLevelIsOfferedAfterTheShippedOnesAndPlayed`, `GameSessionTest.settingsSavedInOneRunAreInForceInTheNext`, `ProfilesTest.aProfileIsNamedColouredAndGivenKeysAndKeptForTheNextStart`, `BestTimesTest.aFasterTimeIsKeptPerLevelAndRuleSetAndSurvivesARestart`, `HomeDirectoryTest.aFileWrittenIsReadAgainByTheNextStartAndLiesInTheUsersOwnDirectory`, `HomeDirectoryTest.aFileThatCannotBeWrittenIsSaidSoAndLeavesNothingBehind` | – |
| FX_R19.10 | Ska | klar | `GameSessionTest.anOwnLevelThatCannotBeReadIsNamedAndTheGameOpensWithoutIt`, `GameSessionTest.aBrokenSettingsFileIsSetAsideAndTheGameStartsWithTheShippedSettings`, `GameSessionTest.aBrokenRecordsFileIsSetAsideAndTheMainMenuSaysSo`, `ProfilesTest.aBrokenProfilesFileIsSetAsideAndTheMainMenuSaysSo`, `BestTimesTest.aBrokenRecordsFileIsSetAsideAndTheGameStartsWithoutBestTimes`, `HomeDirectoryTest.aBrokenFileIsMovedAsideWithoutLosingAnEarlierOne`, `ProfilesFormatTest.aProfilesFileThatCannotBeTrustedIsRejected`, `RecordsFormatTest.aRecordsFileThatCannotBeTrustedIsRejectedSoThatTheGameCanSetItAside` | – |

## W6

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R05.10 | Bör | klar | `LabTest.theObjectsOfWaveSixMeasureAsTheyShould`, `ExplosiveTest.aContainerBlowsUpWithAWaveOfItsStrengthOnceDamageHasUsedUpItsHull`, `ExplosiveTest.aStrongEnoughShockwaveSetsOffAContainerAndAWeakerOneOnlyPushesIt`, `ExplosiveTest.containersAndMinesSetEachOtherOffOneAfterTheOtherInAChain`, `ExplosiveTest.aShotSetsOffAMineThatTheShipItselfWouldPass` | – |
| FX_R06.04.06 | Ska | klar | `ComputerShipsTest.theMinelayerLaysItsMinesApartAlongItsPath`, `ObjectMarksTest.eachObjectIsDrawnByAShapeOfItsOwnUnderTheShips`, `FormatsTest.eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed`, `FormatsTest.aWeaponFromVersionTwoFiresShotsAndTheMinelayersWeaponLaysMines`, `LabTest.theObjectsOfWaveSixMeasureAsTheyShould`, `ComputerShipTest.aShipLaysAMineBehindItThatArmsAndGoesOffForAnotherTeamOnly`, `ComputerShipTest.aShipOfTheLayersTeamPassesAndALaidMineIsGoneWhenItsTimeIsOver`, `ComputerShipTest.aMineThatIsNotAnchoredLeavesBackwardAndFallsAndNoMoreLieThanTheWeaponAllows`, `ExplosiveTest.containersAndMinesSetEachOtherOffOneAfterTheOtherInAChain`, `ExplosiveTest.aMineFallsInGravityAndAnAnchoredOneStaysWhereItIsLaidWhateverPushesIt`, `ExplosiveTest.aMineGoesOffWhenAShipComesWithinItsTriggerUnlessTheShipIsOfItsTeam`, `ExplosiveTest.aShotSetsOffAMineThatTheShipItselfWouldPass`, `ExplosiveTest.anAnchoredMineMayNotStandInTheWayOfAMoonNorHaveATriggerAShipCannotReach` | – |
| FX_R06.10 | Ska | pågår | `LabTest.theObjectsOfWaveSixMeasureAsTheyShould`, `TurretTest.everyShotItFiresHitsAShipThatFliesStraightAtAConstantSpeedWithoutGravity`, `TurretTest.itAimsAtTheShipAsIfThereWereNoGravityAndSoMissesWhereGravityBendsTheShot`, `TurretTest.itsBarrelTurnsNoFasterThanItsRate`, `TurretTest.itFiresOnlyAtAShipWithinItsFieldOfViewAndTheBarrelNeverLeavesIt` | – |
| FX_R07.03.02 | Ska | klar | `ObjectMarksTest.eachObjectIsDrawnByAShapeOfItsOwnUnderTheShips`, `TransformTest.aStarsHeatReachesAsFarAgainWhenItsBodyIsScaledTwiceAndItsHeatStays`, `FormatsTest.aLevelOfVersionFiveGetsNoStarsTurretsPickupsContainersOrMines`, `FormatsTest.eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed`, `LabTest.theObjectsOfWaveSixMeasureAsTheyShould`, `StarTest.aStarPullsExactlyAsAPlanetOfTheSameSizeAndStrength`, `StarTest.aShipThatTouchesAStarIsDestroyedWhereOnAPlanetItWouldLand`, `StarTest.theHeatIsFullAtTheSurfaceAndFallsEvenlyToNothingAtItsReach` | – |
| FX_R07.03.07 | Ska | klar | `ObjectMarksTest.eachObjectIsDrawnByAShapeOfItsOwnUnderTheShips`, `FormatsTest.aLevelOfVersionFiveGetsNoStarsTurretsPickupsContainersOrMines`, `FormatsTest.eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed`, `TurretTest.everyShotItFiresHitsAShipThatFliesStraightAtAConstantSpeedWithoutGravity`, `TurretTest.itAimsAtTheShipAsIfThereWereNoGravityAndSoMissesWhereGravityBendsTheShot`, `TurretTest.itsBarrelTurnsNoFasterThanItsRate`, `TurretTest.itFiresOnlyAtAShipWithinItsFieldOfViewAndTheBarrelNeverLeavesIt`, `TurretTest.itNeverAimsAtAShipOfItsOwnTeamNorThroughAWall`, `TurretTest.aTurretWithAHullIsDestroyedByShotsAndFiresNoMore`, `TurretTest.itFiresTheWeaponItNamesAndAMatchWithoutThatWeaponIsRefused`, `TurretTest.itDoesNotAimThroughAPlanetAndMayNotStandInTheWayOfAMoon` | – |
| FX_R07.03.11 | Ska | pågår | `ObjectMarksTest.eachObjectIsDrawnByAShapeOfItsOwnUnderTheShips`, `ObjectMarksTest.aShipThatTookAChangeOfMassAndSizeIsDrawnLargerAndWithASecondOutline`, `ObjectMarksTest.aShipMadeLighterAndSmallerIsDrawnSmallerWithAFaintHaloOutside`, `FormatsTest.aLevelOfVersionFiveGetsNoStarsTurretsPickupsContainersOrMines`, `FormatsTest.eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed`, `PickupTest.fuelEnergyAndRoundsAreGivenUpToWhatTheShipHoldsOnceAndThePickupIsGone`, `PickupTest.aPickupIsTakenByTheFirstShipToTouchItAndByNoOtherAfter`, `PickupTest.aChangeOfMassAndSizeLastsItsTimeAndThenTheShipIsAsItWas`, `PickupTest.roundsOfAWeaponTheShipDoesNotCarryAreNotGivenButTheRestIs`, `PickupTest.aShipMadeLighterAndSmallerPushesHarderAndIsHitAsSmaller`, `PickupTest.aShipGrowsOnlyWhereItsLargerCircleFits` | – |
| FX_R07.03.14 | Ska | klar | `ObjectMarksTest.eachObjectIsDrawnByAShapeOfItsOwnUnderTheShips`, `FormatsTest.aLevelOfVersionFiveGetsNoStarsTurretsPickupsContainersOrMines`, `FormatsTest.eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed`, `ExplosiveTest.aContainerBlowsUpWithAWaveOfItsStrengthOnceDamageHasUsedUpItsHull`, `ExplosiveTest.aStrongEnoughShockwaveSetsOffAContainerAndAWeakerOneOnlyPushesIt`, `ExplosiveTest.containersAndMinesSetEachOtherOffOneAfterTheOtherInAChain` | – |
| FX_R09.01.04 | Ska | klar | `EnemyLadderTest.harderEnemiesTakeMoreFromThePlayersOfTheWavesThanEasierOnesAtEachStep`, `WavesGameTest.theWavesAreChosenPlayedShownEndedWithTheirResultsAndRecorded`, `WavesGameTest.theEnemiesDifficultyChosenInTheSetupIsTheOneTheirPilotsFlyAt`, `WavesGameTest.eachWaveOfTheShippedLevelIsHarderThanTheOneBefore`, `WavesGameTest.fourSeatsFlyTheWavesTogetherAndTheMatchPlaysBack`, `FormatsTest.aLevelHoldsComputerShipsWithABehaviourTheirPathsAndTheWavesThatSendThemIn`, `FormatsTest.eachFieldOfAComputerShipAPathAndAWaveIsCheckedAndAWrongOneIsNamed`, `ComputerShipTest.theNextWaveComesAStepAfterTheOneBeforeIsBeatenThoughItsPauseIsNone`, `ComputerShipTest.aMatchOfTheWavesWhosePlayersAreOnDifferentTeamsIsRefused`, `ComputerShipTest.wavesComeOneAfterAnotherAndThePlayersWinWhenTheLastIsBeaten`, `ComputerShipTest.fourPlayersFlyTogetherAndTheMatchGoesOnWhileOneOfThemIsLeft`, `ComputerShipTest.thePlayersLoseWhenNoneOfThemIsLeft`, `ComputerShipTest.thePlayersWinWhenTheyAreStillInTheMatchWhenTheTimeIsUp` | – |
| FX_R11.22 | Ska | pågår | – | – |
| FX_R11.23 | Ska | pågår | – | – |
| FX_R12.02 | Ska | klar | `BotFlightTest.twoBotsTouchingAboveTheCaveFloorPullApartAndFightOn`, `BotPriorityTest.aBotFallingTowardAPlanetTurnsAwayEvenWithAnEnemyInItsSights`, `BotPriorityTest.keepingOutOfACrashWinsOverDodgingFire`, `BotPriorityTest.dodgingFireWinsOverGoingToAPadForRepair`, `BotPriorityTest.aBotWithItsShieldDownDodgesTheShotsItWouldOtherwiseTake`, `BotPriorityTest.aBotLowOnFuelLandsOnAFuelPadAndFillsUpBeforeItAttacks`, `BotPriorityTest.aBotWithItsHullLowLandsOnARepairPadAndIsMendedBeforeItAttacks`, `ComputerShipsTest.aShipOnALoopedPathFliesItsPointsInOrderAndRoundAgainWithNoOneNear`, `ComputerShipsTest.aShipOnAPathTakesOnAShipThatComesNearAndOnlyThen`, `ComputerShipsTest.aGuardGoesIntoItsZoneAndTakesOnOnlyAShipInsideIt`, `ComputerShipsTest.anEscortKeepsByTheShipItEscortsAndTakesOnAShipNearIt`, `ComputerShipsTest.aShipWhosePathCrossesAPlanetKeepsClearOfIt` | – |
| FX_R12.03 | Ska | klar | `BotFlightTest.aBotOfEveryLevelWithNoOneToFightHoversWhereItIs`, `BotFlightTest.aBotOfEveryLevelWithNoOneToFightHoldsAnOrbitRoundAPlanet`, `BotLadderTest.botsOfEveryLevelDieOfPlanetsAndWallsInFewMatches`, `ComputerShipsTest.aShipWhosePathCrossesAPlanetKeepsClearOfIt`, `DuelBotTest.aBotOfEveryLevelKeepsClearOfAPlanetItIsFallingToward`, `DuelBotTest.aBotCoastingTowardAWallWithItsTargetAlongsideBrakesBeforeItHitsIt`, `EnemyLadderTest.enemyShipsDieOfPlanetsAndWallsInAtMostTheStatedShare` | – |
| FX_R12.04 | Ska | klar | `BotLadderTest.aHarderBotBeatsAnEasierOneInMoreThanHalfTheMatchesAtEachStep`, `BotLevelsTest.theGameShipsThreeLevelsThatDifferInAllFourWays`, `BotLevelsTest.aBotChangesItsMindOnlyAsOftenAsItsReactionTimeAllows`, `BotLevelsTest.aBotsAimIsOffByAtMostItsAimErrorAndTheEasierAimWorse`, `BotLevelsTest.aMoreEagerBotOpensFireFartherAway`, `BotLevelsTest.theEasyAimLeavesGravityOutAndTheOthersAllowForIt`, `EnemyLadderTest.harderEnemiesTakeMoreFromThePlayersOfTheWavesThanEasierOnesAtEachStep`, `EnemyLadderTest.aHarderDroneOrFighterBeatsAnEasierOneInMoreThanHalfTheDuelsAtEachStep`, `GameSessionTest.eachBotSeatOffersThreeLevelsAndARecordingOfThemPlaysBackToTheSameEnd`, `WavesGameTest.theEnemiesDifficultyChosenInTheSetupIsTheOneTheirPilotsFlyAt`, `BotsFormatTest.theShippedFileHoldsHowBotsFlyAndThreeLevels`, `BotsFormatTest.aFileWithFewerThanThreeLevelsIsRefused` | – |
| FX_R12.06 | Ska | klar | `ComputerShipsTest.theDroneAndTheFighterHuntWithTheirGuns`, `ComputerShipsTest.noComputerShipFiresOrBombsAtAShipThatIsProtectedAfterComingBack`, `ComputerShipsTest.noBomberDropsABombOnAShipThatIsProtectedAfterComingBack`, `ComputerShipsTest.theBomberDropsItsBombsOnAShipLandedBelow`, `ComputerShipsTest.theMinelayerLaysItsMinesApartAlongItsPath`, `ComputerShipsTest.everyEnemyTypeIsAShipClassOfTheGameAndTheTurretFiresByItself`, `EnemyLadderTest.harderEnemiesTakeMoreFromThePlayersOfTheWavesThanEasierOnesAtEachStep`, `EnemyLadderTest.aHarderDroneOrFighterBeatsAnEasierOneInMoreThanHalfTheDuelsAtEachStep`, `EnemyLadderTest.enemyShipsDieOfPlanetsAndWallsInAtMostTheStatedShare`, `WavesGameTest.aComputerShipIsDrawnWithItsClassesOutlineInTheEmbersColour`, `ComputerShipTest.aComputerShipOfTheLevelIsInPlayFromTheStartInASlotAfterThePlayers`, `ComputerShipTest.aComputerShipNeitherWinsNorLosesTheDuel`, `ComputerShipTest.aMatchIsRefusedWhenAComputerShipCannotFlyThere` | – |
| FX_R12.07 | Ska | pågår | `ComputerShipsTest.aShipOnALoopedPathFliesItsPointsInOrderAndRoundAgainWithNoOneNear`, `ComputerShipsTest.aShipOnAPathThatIsNoLoopTurnsAtEachEnd`, `ComputerShipsTest.aShipOnAPathTakesOnAShipThatComesNearAndOnlyThen`, `ComputerShipsTest.aGuardGoesIntoItsZoneAndTakesOnOnlyAShipInsideIt`, `ComputerShipsTest.anEscortKeepsByTheShipItEscortsAndTakesOnAShipNearIt`, `ComputerShipsTest.aShipThatFleesKeepsAwayFromAShipThatComesNear`, `BotsFormatTest.aFileOfVersionOneGetsWhatTheComputersShipsNeedAsTheGameShipsIt`, `FormatsTest.aLevelHoldsComputerShipsWithABehaviourTheirPathsAndTheWavesThatSendThemIn`, `FormatsTest.eachFieldOfAComputerShipAPathAndAWaveIsCheckedAndAWrongOneIsNamed`, `ComputerShipTest.aComputerShipOfTheLevelIsInPlayFromTheStartInASlotAfterThePlayers`, `ComputerShipTest.whatAComputerShipOrAWaveNamesMustBeThereAndBeItsBehavioursOwn`, `ComputerShipTest.aComputerShipWithoutABehaviourIsNamedAndTheCheckDoesNotThrow` | – |

## W7

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R01.09 | Ska | planerad | – | – |
| FX_R01.11 | Ska | planerad | – | – |
| FX_R02.16 | Ska | planerad | – | – |
| FX_R04.24 | Bör | planerad | – | – |
| FX_R06.04.08 | Ska | planerad | – | – |
| FX_R07.03.06 | Ska | planerad | – | – |
| FX_R07.03.12 | Ska | planerad | – | – |
| FX_R07.13 | Ska | planerad | – | – |
| FX_R07.15 | Ska | planerad | – | – |
| FX_R08.13 | Bör | planerad | – | – |
| FX_R09.01.03 | Ska | planerad | – | – |
| FX_R09.16 | Ska | planerad | – | – |
| FX_R10.01 | Ska | planerad | – | – |
| FX_R10.02 | Ska | planerad | – | – |
| FX_R10.02.01 | Ska | planerad | – | – |
| FX_R10.02.02 | Ska | planerad | – | – |
| FX_R10.02.03 | Ska | planerad | – | – |
| FX_R10.02.04 | Ska | planerad | – | – |
| FX_R10.02.05 | Ska | planerad | – | – |
| FX_R10.02.06 | Ska | planerad | – | – |
| FX_R10.02.07 | Ska | planerad | – | – |
| FX_R10.02.08 | Ska | planerad | – | – |
| FX_R10.02.09 | Ska | planerad | – | – |
| FX_R10.03 | Ska | planerad | – | – |
| FX_R10.04 | Ska | planerad | – | – |
| FX_R10.04.01 | Ska | planerad | – | – |
| FX_R10.04.02 | Ska | planerad | – | – |
| FX_R10.04.03 | Ska | planerad | – | – |
| FX_R10.04.04 | Ska | planerad | – | – |
| FX_R10.04.05 | Ska | planerad | – | – |
| FX_R10.04.06 | Ska | planerad | – | – |
| FX_R10.04.07 | Ska | planerad | – | – |
| FX_R10.04.08 | Ska | planerad | – | – |
| FX_R10.04.09 | Ska | planerad | – | – |
| FX_R10.04.10 | Ska | planerad | – | – |
| FX_R10.04.11 | Ska | planerad | – | – |
| FX_R10.04.12 | Ska | planerad | – | – |
| FX_R10.04.13 | Ska | planerad | – | – |
| FX_R10.04.14 | Ska | planerad | – | – |
| FX_R10.04.15 | Ska | planerad | – | – |
| FX_R10.04.16 | Ska | planerad | – | – |
| FX_R10.04.17 | Ska | planerad | – | – |
| FX_R10.04.18 | Ska | planerad | – | – |
| FX_R10.04.19 | Ska | planerad | – | – |
| FX_R10.04.20 | Ska | planerad | – | – |
| FX_R10.04.21 | Ska | planerad | – | – |
| FX_R10.04.22 | Ska | planerad | – | – |
| FX_R10.04.23 | Ska | planerad | – | – |
| FX_R10.04.24 | Ska | planerad | – | – |
| FX_R10.04.25 | Ska | planerad | – | – |
| FX_R10.04.26 | Ska | planerad | – | – |
| FX_R10.04.27 | Ska | planerad | – | – |
| FX_R10.04.28 | Ska | planerad | – | – |
| FX_R10.04.29 | Ska | planerad | – | – |
| FX_R10.04.30 | Ska | planerad | – | – |
| FX_R10.04.31 | Ska | planerad | – | – |
| FX_R10.04.32 | Ska | planerad | – | – |
| FX_R10.04.33 | Ska | planerad | – | – |
| FX_R10.04.34 | Ska | planerad | – | – |
| FX_R10.04.35 | Ska | planerad | – | – |
| FX_R10.04.36 | Ska | planerad | – | – |
| FX_R10.04.37 | Ska | planerad | – | – |
| FX_R10.05 | Ska | planerad | – | – |
| FX_R10.06 | Ska | planerad | – | – |
| FX_R10.07 | Bör | planerad | – | – |
| FX_R10.08 | Ska | planerad | – | – |
| FX_R10.09 | Ska | planerad | – | – |
| FX_R10.10 | Bör | planerad | – | – |
| FX_R10.11 | Ska | planerad | – | – |
| FX_R10.12 | Ska | planerad | – | – |
| FX_R10.13 | Ska | planerad | – | – |
| FX_R10.14 | Ska | planerad | – | – |
| FX_R11.11 | Ska | planerad | – | – |
| FX_R11.16 | Bör | planerad | – | – |
| FX_R11.19 | Bör | planerad | – | – |
| FX_R11.21 | Ska | planerad | – | – |
| FX_R11.28 | Bör | planerad | – | – |
| FX_R13.05 | Bör | planerad | – | – |
| FX_R13.06 | Bör | planerad | – | – |
| FX_R16.08 | Bör | planerad | – | – |

## W8

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R03.04 | Ska | planerad | – | – |
| FX_R03.10 | Kan | klar | `ObjectMarksTest.aShipThatTookAChangeOfMassAndSizeIsDrawnLargerAndWithASecondOutline`, `ObjectMarksTest.aShipMadeLighterAndSmallerIsDrawnSmallerWithAFaintHaloOutside`, `LabTest.theObjectsOfWaveSixMeasureAsTheyShould`, `PickupTest.aChangeOfMassAndSizeLastsItsTimeAndThenTheShipIsAsItWas`, `PickupTest.aShipMadeLighterAndSmallerPushesHarderAndIsHitAsSmaller`, `PickupTest.aShipGrowsOnlyWhereItsLargerCircleFits` | – |
| FX_R03.12 | Ska | planerad | – | – |
| FX_R03.13 | Kan | planerad | – | – |
| FX_R03.14 | Kan | planerad | – | – |
| FX_R04.30 | Bör | planerad | – | – |
| FX_R06.04 | Ska | planerad | – | – |
| FX_R06.04.02 | Ska | planerad | – | – |
| FX_R06.04.03 | Ska | planerad | – | – |
| FX_R06.04.04 | Ska | planerad | – | – |
| FX_R06.04.05 | Ska | planerad | – | – |
| FX_R06.04.11 | Ska | planerad | – | – |
| FX_R06.04.12 | Ska | planerad | – | – |
| FX_R06.11 | Kan | planerad | – | – |
| FX_R06.12 | Kan | planerad | – | – |
| FX_R07.03 | Ska | planerad | – | – |
| FX_R07.03.13 | Ska | planerad | – | – |
| FX_R07.03.15 | Kan | planerad | – | – |
| FX_R07.03.17 | Ska | planerad | – | – |
| FX_R07.07 | Kan | planerad | – | – |
| FX_R07.12 | Kan | planerad | – | – |
| FX_R08.04 | Ska | planerad | – | – |
| FX_R09.01 | Ska | planerad | – | – |
| FX_R09.01.05 | Ska | planerad | – | – |
| FX_R09.01.06 | Ska | planerad | – | – |
| FX_R09.01.07 | Ska | planerad | – | – |
| FX_R09.01.08 | Ska | planerad | – | – |
| FX_R09.01.09 | Ska | planerad | – | – |
| FX_R09.07 | Ska | planerad | – | – |
| FX_R09.08 | Ska | planerad | – | – |
| FX_R09.09 | Ska | planerad | – | – |
| FX_R09.12 | Bör | planerad | – | – |
| FX_R09.17 | Ska | planerad | – | – |
| FX_R11.20 | Kan | planerad | – | – |
| FX_R12.05 | Kan | planerad | – | – |
| FX_R12.08 | Ska | planerad | – | – |
| FX_R12.09 | Bör | planerad | – | – |
| FX_R13.07 | Bör | planerad | – | – |
| FX_R13.10 | Ska | planerad | – | – |
| FX_R13.11 | Ska | planerad | – | – |

## W9

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R04.25 | Bör | planerad | – | – |
| FX_R05.07 | Bör | planerad | – | – |
| FX_R07.03.18 | Bör | planerad | – | – |
| FX_R07.11 | Bör | planerad | – | – |
| FX_R08.17 | Kan | planerad | – | – |
| FX_R09.06 | Bör | planerad | – | – |
| FX_R11.13 | Bör | planerad | – | – |
| FX_R11.18 | Bör | planerad | – | – |
| FX_R13.12 | Bör | planerad | – | – |
| FX_R14.06 | Bör | planerad | – | – |
| FX_R14.08 | Ska | planerad | – | – |
| FX_R14.10 | Bör | planerad | – | – |
| FX_R14.11 | Kan | planerad | – | – |
| FX_R14.12 | Bör | planerad | – | – |
| FX_R14.15 | Bör | planerad | – | – |
| FX_R14.18 | Kan | planerad | – | – |
| FX_R14.20 | Ska | planerad | – | – |
| FX_R15.04 | Bör | planerad | – | – |
| FX_R15.05 | Bör | planerad | – | – |
| FX_R15.06 | Bör | planerad | – | – |
| FX_R16.10 | Bör | planerad | – | – |
| FX_R16.13 | Kan | planerad | – | – |
| FX_R18.26 | Ska | planerad | – | – |
| FX_R19.01 | Ska | planerad | – | – |
| FX_R19.08 | Ska | planerad | – | – |

## W10

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R01.10 | Ska | planerad | – | – |
| FX_R13.08 | Bör | planerad | – | – |
| FX_R16.12 | Bör | planerad | – | – |
| FX_R17.01 | Ska | planerad | – | – |
| FX_R17.02 | Ska | planerad | – | – |
| FX_R17.03 | Ska | planerad | – | – |
| FX_R17.04 | Ska | planerad | – | – |
| FX_R17.05 | Ska | planerad | – | – |
| FX_R17.06 | Bör | planerad | – | – |
| FX_R17.07 | Ska | planerad | – | – |
| FX_R17.08 | Ska | planerad | – | – |
| FX_R17.09 | Ska | planerad | – | – |
| FX_R17.10 | Ska | planerad | – | – |
| FX_R17.11 | Ska | planerad | – | – |
| FX_R17.12 | Ska | planerad | – | – |
| FX_R17.13 | Bör | planerad | – | – |
| FX_R17.14 | Ska | planerad | – | – |
| FX_R17.15 | Ska | planerad | – | – |
| FX_R17.17 | Bör | planerad | – | – |
| FX_R17.18 | Ska | planerad | – | – |
| FX_R17.19 | Ska | planerad | – | – |
| FX_R17.20 | Ska | planerad | – | – |

## Senare

| ID | Prio | Status | Tester | Mänsklig kontroll |
|---|---|---|---|---|
| FX_R10.15 | Kan | planerad | – | – |
| FX_R12.11 | Kan | planerad | – | – |
| FX_R12.12 | Kan | planerad | – | – |
| FX_R17.16 | Kan | planerad | – | – |
