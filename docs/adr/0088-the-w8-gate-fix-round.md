# 0088 The W8 gate fix round

**Status:** being written, 2026-12-10, wave W8. Written in English at the customer's request. Adds one method to `ai.api` (`Rival.personality()`). Changes no file format so far.

## Context

At W8's gate two requirement audits (parts A and B, `kravrevisor`) and the architecture review (`arkitekturvakt`) found clauses of `klar` requirements that no test held, and a few small faults in code and documents. Their reports are the gate's; this note records what this round did with each finding. The method for each defect: write the missing assertion; plant the auditor's own fault (from its fault table) and see the new test fail; put the fault back and see it pass. Each fault was planted alone, its file put back with `git checkout`, and `git status` was clean after each.

## The simulation's clauses (commit `4b66b69`)

| Finding | Requirement | Test | Fault planted | Result |
|---|---|---|---|---|
| A D1 | FX_R06.04.11 | `JumpAndPulseTest.theJumpGoesAlongTheNoseWhicheverWayTheNosePoints`: the nose at 120°, the landing 120 e along it | F12, the jump along +x whatever the nose (`Abilities.java:148`–`:149`) | caught ("along the nose": −60 expected, 120 got) |
| A D2, note 1 | FX_R06.04.02, .03, .04, .05 | `NewWeaponsTest.theWeaponsTheseTestsFireAreTheWeaponsTheGameShips`: the copies of the cannon, spreader, rocket, missile and laser in `TestWorlds` equal the shipped files, so every quality `NewWeaponsTest` asserts of a copy holds for the game. The bomb's copy takes no rounds on purpose (the older tests fire it from ships with no magazine); only its blast reach is compared, the one value the rocket's test compares against | F15 (spreader life 4.0), F16 (rocket mass 0.05, reach 1 000), F27 (rocket mass 0.1), F28 (laser energy 20), F29 (laser energy 4) | each caught by the new test, on the file it changed |
| A D2 | FX_R06.04.03 | the drifted rocket copy (damage 25 against the shipped 27) | the new test failed on it before the copy was put right | fixed: the copy is now 27 |
| A note 1 | FX_R06.04.02 | `NewWeaponsTest.theSpreaderFires…`: the fan also fired with the nose at 120°, at 100°…140° | F25, the fan centred on +x (`Combat.java:150`) | caught |
| A note 2 | FX_R06.03 (in FX_R06.04.02's test) | the same test: a spreader with room for 12 in the air; two volleys fly and the third waits. The auditor's 150 steps would not bite: the shipped 15 is three whole volleys, which a second's life never fills at 2.5 volleys a second | F13, a volley checked as one shot (`Combat.java:140`) | caught (15 in the air, 10 expected) |
| A D3 | FX_R07.03.17 | `MotherShipTest.aHuntingMotherShipTurnsTowardAShipInSightAndStopsAtItsStandoffAndElseStays`: a ship of the other team 1 000 e off, within the sight of 1 500 e: the hunter faces it within 3° and stops 400 ± 15 e from it; the same ship 2 000 e off: it stays where it is | F14, the hunter turning away (`MotherShips.java:384`) | caught (180° off) |
| B D1 | FX_R09.07 | `FlagRuleTest.aDroppedFlagIsTakenAgainByAnotherShipOfTheTeamThatDroppedIt` | B1, only a flag at home can be taken (`TeamPlay.java:450`) | caught |
| B D2 | FX_R09.08 | `FlagRuleTest.aDroppedFlagFallsInGravityAndABlastPushesIt` | B2, a loose flag takes no gravity (`World.java:874`) | caught |
| B D3 | FX_R09.01.09 | `TeamModesTest.aZoneRoundAMoonScoresWhereTheMoonIsNotWhereTheFilePlacesTheZone`: a ship beside the moving moon scores 4 points in 4 s and none once the moon has carried the zone off; a ship at the zone's place in the file scores nothing | B3, the score counted round the zone's place in the file (`TeamPlay.java:572`) | caught ([0, 4] for [4, 0]) |
| B D4 | FX_R09.01.07 | `TeamModesTest.crystalsScoreInABaseOfTheCarriersTeamAndNotInTheOtherTeamsBase` | B6, any base takes crystals in Samlarkamp (`TeamPlay.java:601`) | caught |
| B D5 | FX_R07.13 | `TeamModesTest.aBallCrushedByAMovingBodyIsPutBackAtHomeWhenThePlaceIsClear` (the pocket of `ContactTest`'s crushed stone) | B4, an object caught in a body not counted as lost (`TeamPlay.java:623`) | caught |

The ball stands for the flag here: both are lost through the same branch of `TeamPlay.lost`. A flag at home is anchored and never moves, so it cannot be crushed; a dropped one can, and takes the same branch.

## The game's clauses (client-core)

| Finding | Requirement | Test | Fault planted | Result |
|---|---|---|---|---|
| A note 3 | FX_R08.04 | `MotherShipCameraTest.theGamesCameraFramesTheMotherShipForASecondPlayerByThatPlayersTeam`: a `GameView` of two players; player 2 in slot 1, of team 0, within fighting distance of a mother ship of team 1, frames all of it; player 1, far off, keeps the open view | F17, the slot passed as the team (`GameView.java:399`) | caught (552 e for the whole ship) |
| B D6 | FX_R12.09 | `RivalsInTheGameTest`, both tests: every rival of the game, a seat's and a free place's, is made with the traits of the named bot whose name it bears, "Cleo 2" with Cleo's. Read through the new `Rival.personality()` (below) | B12, every bot given aggression and caution ½ under its own name (`GameMatch.java:316`) | caught by both tests |
| B N1 | FX_R09.09 | `TeamGameTest.aFlagMatchOfOnePersonFillsTheFreePlaces…`: each of the five free places' ships uses its engine, turns and fires during the match | B11, a free place's ship given no controls (`GameMatch.java:221`) | caught ("free place 1 was flown") |
| B N3, K2 | FX_R13.10 | `TeamClassesGameTest.everyModeWithPlayersChoicesFliesTheClassChosen`: each of the nine modes with players' choices started with player 1 in the bomber, flown in the bomber | B13, Håll zonen flying the fighter whatever is chosen (`GameMatch.java:173`) | caught |
| K4 | (none) | `TeamClassesGameTest.aClassThatCannotLiftOffAPlayersOwnLevelIsRefusedAndTheSetupSaysSo`: a player's own level pulling 140 e/s² down at its start points; in the bomber the setup stays and shows `setup.cannotStart`, in the fighter the match starts | (none planted: the path had never run) | passes |

B12 was first planted as `new Personality(name, 0.5, 0.5)`; Error Prone refused to compile it (the traits read and not used), so it was planted as `0.5 + 0 * who.aggression()`.

The K4 test carries no requirement. It shows the one exception to "every ship from the start", a limit of physics on a level the player built, not that the requirement holds. `TextWalkTest`'s list of keys no walk reaches still names `setup.cannotStart` (the walk does not build such a level) and now names the test that reaches it.

### `Rival.personality()`

`Rival` gains `personality()`: the personality it was made with, its traits under its own name. `RivalBot` keeps the personality it is given instead of the name alone; `Bots.rival` hands it on. It is what lets a test of the game read the traits the game gave a bot, instead of the name the setup gave it (B D6, and `0085`'s claim that "Cleo 2" flies Cleo's personality, which only the name bore out before). An addition by `granssnitt.md`'s rule; recorded there.
