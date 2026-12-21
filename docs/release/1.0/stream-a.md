# Release 1.0, stream A: the simulation, the missions and the lab

What stream A changed for release 1.0, item by item, and which requirement each item shows a part of. The plan is `docs/release/1.0/lage.md` (`docs/adr/0131`); the one decision of its own is `docs/adr/0132`. A requirement's status is set by the integrator, not here.

## 1. A ship or object crushed with no room is destroyed (FX_R04.28, FX_R04.18)

A ship caught between a moving body and a wall or another body, with nowhere to be pushed, is now destroyed by the body (`DamageCause.BODY`, by -1) in the step it is caught, loses a life and comes back as after any loss. A ship protected after coming back is destroyed once it no longer is. A loose object so caught explodes and is gone, after the team modes and the resets have taken out and put back what they bring home (`World.moveShip`, `World.step`).

Tests: `ContactTest.anObjectWithNowhereToGoIsCrushedAndDestroyedNeverLeftInsideTheMoonOrTheWalls`, `ContactTest.aShipWithNowhereToGoIsDestroyedLosesALifeAndComesBack`.

## 2. Landing and wall damage meet (FX_R02.11)

The landing's limit was 60 e/s and wall damage began at 80 e/s, so a touchdown between them neither landed nor hurt. The shipped `damage.wallThreshold` is now 60 (`assets/data/tuning.json`): a touchdown too hard to land bounces and hurts. The landing's limit stayed at 60, because Kometen's goals and their tests are built on it. Old tuning files keep the 80 they wrote; the format tests that compare an old file with the shipped values say so (`OldTuning`). The chaos harness's own check of its stranded rule (`ShippedMissionChaosTest.theRunsRuleSeesAShipLeftStandingOnAPlanetWhoseGroundDoesItNoHarm`) let its probe fall onto a planet at 350 e/s, and with the lower threshold the probe broke up on its second bounce; it now comes down with its engine braking and stands on the ground before the hands go off. The bot duel's recorded state after a minute (`MatchDeterminismTest`) is recorded again, as it is at each change of the shipped values. The lab flight's state sum after 120 s moved for the same reason, from `0x1e14f245d0ef8b0a` to `0xf15ccf92e1b63418`, which is release 1.0's reference: with the threshold at 80 the old sum comes back (`docs/release/1.0/flyglabb.md`, N1). The reference image `game-flag.png` changed as a whole for the same reason, the match it shows playing differently (`docs/release/1.0/bilder.md`, N38).

Tests: `LandingTest.withTheShippedValuesATouchdownTooHardToLandIsHurtAndOneSoftEnoughIsNot`; since the fix round also the lab's four touchdown rows in `krafter-w4` (`LabTest.aTouchdownJustUnderTheLandingLimitLandsUnhurtAndOneJustOverBouncesHurt`, `docs/adr/0132`, addendum).

## 3. The end of a match counts game time (FX_R02.13)

The two seconds the world is shown after a match ends were counted in frames of real time, so a pause or a slower game shortened them. `GameMatch` now counts them from the tick the match ended, in game time.

Tests: `MatchEndTimeTest.theEndOfAMatchIsShownForTwoSecondsOfGameTimeWhateverThePauseAndTheSpeed`.

## 4. Mother ships that overlap, or stand in a moon's way, are refused (FX_R07.03.17)

The level check (`LevelRules.motherShips`) refuses two mother ships whose parts overlap where they start, and a mother ship whose part stands in the band a body's centre can sweep: a moon of a moving planet, the chain of its orbits around the still body at its root (`Bodies.inSweepOf`). `docs/adr/0132`, points 3 and 4.

Tests: `MotherShipTest.theCheckRefusesTwoMotherShipsPlacedOverlapping`, `MotherShipTest.theCheckRefusesAMotherShipWhereAMoonWhoseCentreMovesCanCome`.

## 5. Novan stops pulling and burning when it explodes (FX_R09.16, FX_R10.04.25, FX_R07.03.02, FX_R04.15)

Flykten's event `novan` now also turns Novan's gravity to 0 after its explosion. The format had no means of its own to put a star out, so the simulation now lets a star's heat and its deadly surface follow the strength a `gravity` action gives it: at 0 it burns no more, its surface no longer destroys, and `BodyState.star` is false. A body turned off is still a body to pass: the soft cap still takes nothing within its range (FX_R04.15), so that the ships fleeing Novan are not braked the moment it explodes. `docs/adr/0132`, points 1 and 2; a row in `docs/arkitektur/granssnitt.md` for the sentence added to the Javadoc of `MissionDef`'s `value`.

Flykten's tests still hold: the script wins with three stars, the ways around outside the pull lose, waiting loses and riding the wave loses. The test of a won ship the wave passes during the end now flies a run started at 3.4 s, aimed 500 e past the star (`FlyktenTest.THROWN_WIN`): with no pull holding it back after the explosion, the run of 3.2 s is too far ahead for the front to reach it in the two seconds.

Tests: `MissionActionTest.aStarWhoseGravityIsTurnedOffBurnsNoMoreAndItsSurfaceNoLongerDestroys`, `MissionActionTest.aPassagePastABodyWhoseGravityIsTurnedOffIsNotBrakedByTheSoftCap`, `FlyktenTest.novanStopsPullingAndBurningWhenItExplodes`.

## 6. Belägringen's counter takes in the shield generator (FX_R09.16)

The counter `utslagna` was raised by the turret and the engine only. The generator now raises it too (event `skölden utslagen`), and the texts that hang on it count three: a player who leaves the generator for last is sent to it (`generatorn`) and not told the core lies open, when the shield is down for good with the engine still there they are sent to the engine (`sköld motor`), and when it goes last they are sent to the core from ahead, through the armour, where they are then (`sköld sist`): sent astern, the scripted pilot was shot down three times by the starboard turret on the way. The three new texts are in Swedish, as the mission's others are; their English is stream B's, with the missions' other texts.

Tests: `BelagringenTest.aGeneratorLeftForLastIsNamedBeforeThePlayerIsSentToTheCore`; the mission's other tests and `ShippedMissionsTest` still hold.

## 7. Missiles and scrap pass their momentum on (FX_R05.03)

A test only: a missile and the shrapnel of a broken rock each push the ship they hit by their share of the momentum, no more and no less.

Tests: `LevelBMomentumTest.aMissilePassesItsMomentumToTheShipItHits`, `LevelBMomentumTest.shrapnelPassesItsMomentumToTheShipItHits`.

## 8. Turning objects (FX_R04.25)

A slow stone that touches nothing keeps its spin. The heap test's bound no longer rests on seed 6: a stone at rest is one slower than what it is said to be still at, 12 e/s, and the test holds over every seed it draws.

Tests: `TurningObjectsTest.aSlowStoneThatTouchesNothingKeepsItsSpin`, `TurningObjectsTest.deepHeapsOfEverySeedInARangeThatComeToRestDoNotTurn` (slow).

## 9. A lab scene for W4's forces (FX_R14.02, FX_R14.05, FX_R05.05, FX_R05.13)

The scene `krafter-w4`, the 18th: a wave of each size halfway out and just beyond its reach, the size of the wave an asteroid of each size's mass explodes with, the engine's jet on its axis, just outside its cone (since the fix round, one degree outside the cone's edge, not 30° off the axis) and beyond its end, and loose objects that collide with each other and with a ship, keeping momentum and bouncing as ships do. Fifteen measurements against requirements, in `build/labb/rapport.md`; since the fix round twenty, with the fighter's speed after a stone hits it and four touchdowns at the landing's limit.

Tests: `LabTest.theWavesOfEachSizeTheJetAndLooseCollisionsMeasureAsTheirValuesSay`, `LabTest.theLabRunsWithoutGraphicsAndEveryRequirementItChecksHolds`.

## 10. Bots and an uncrewed mother ship

Not done: it was optional, and the release's time went to items 1 to 9. A bot still leaves a mother ship that no one crews alone.
