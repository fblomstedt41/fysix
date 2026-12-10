# 0088 The W8 gate fix round

**Status:** in force. 2026-12-10. With an addendum of 2026-12-10 on the requirements audit's second round. Wave W8, the gate. Written in English at the customer's request. Adds one method to `ai.api` (`Rival.personality()`), and changes `format.api` and a file format: bots format 3 (`BotsDef.Behaviour`'s four team values, `FormatVersion.BOTS`). The rest is tests, two refusals (`DuelRecording`, `Tuning`) and documents.

## Context

At W8's gate two requirement audits (parts A and B, `kravrevisor`) and the architecture review (`arkitekturvakt`) found clauses of `klar` requirements that no test held, and a few small faults in code and documents. Their reports are the gate's; this note records what this round did with each finding. The method for each defect: write the missing assertion; plant the auditor's own fault (from its fault table) and see the new test fail; put the fault back and see it pass. Each fault was planted alone and its file put back after the run: at first with `git checkout`, later from a copy of the file taken before the fault went in, since one `git checkout` also took out a fix not yet committed in the same file (`DuelRecording`, below), which was put back before its commit. Each file was the same as before the fault after each run.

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

## The game's clauses (client-core, commit `6840bea`)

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

## The team bots and the balance proof (commit `40ff690`)

- **B N6, FX_R09.01.05–.09:** `TeamBotsTest`'s table names the kind of points each mode scores; the test now reads it. In each team mode the bots score that kind and no other (`TeamMatches.Result` carries the kinds scored). Fault planted: crystals scored as captures (`TeamPlay.bringHome`). Caught: "collect scores its own kind of points only" ([CAPTURE] for [CRYSTAL]).
- **B N2, FX_R09.01.05–.09:** `TeamBalanceTest` counts a draw half to each team, so a level and mode where no team ever scores gave exactly 50 % and passed; its guard, most matches with points, was summed over all fifteen rows. Each row must now have at least a fifth of its matches end with points scored. The lowest shipped row is Brunnarna's Boll, 97 of 400 in `0081`'s table. The share is still counted with draws as halves, and its interval over all the matches; the floor only stops a row of draws passing as fair. **Run once after the change** (`./gradlew :ai:slowTest --tests '*.TeamBalanceTest' --rerun`, at `40ff690`, 12 min 7 s, the test itself 723 s): passed. Its table, `ai/build/bots/lag.md`, is `0081`'s, row for row (compared line by line):

| Level | Mode | Matches | Team 0 won | Team 1 won | Draws | Team 0's share | 95 % interval | With points | At the limit |
|---|---|---|---|---|---|---|---|---|---|
| Dubbelstjärnan | battle | 400 | 200 | 195 | 5 | 50.6 % | 45.7–55.5 % | 400 | 396 |
| Dubbelstjärnan | flag | 400 | 125 | 124 | 151 | 50.1 % | 45.2–55.0 % | 362 | 0 |
| Dubbelstjärnan | ball | 400 | 110 | 109 | 181 | 50.1 % | 45.2–55.0 % | 240 | 15 |
| Månkarusellen | battle | 400 | 196 | 199 | 5 | 49.6 % | 44.7–54.5 % | 400 | 397 |
| Månkarusellen | hold | 400 | 84 | 84 | 232 | 50.0 % | 45.1–54.9 % | 400 | 38 |
| Månkarusellen | collect | 400 | 200 | 200 | 0 | 50.0 % | 45.1–54.9 % | 400 | 400 |
| Brunnarna | flag | 400 | 110 | 115 | 175 | 49.4 % | 44.5–54.3 % | 317 | 4 |
| Brunnarna | collect | 400 | 203 | 195 | 2 | 51.0 % | 46.1–55.9 % | 400 | 400 |
| Brunnarna | ball | 400 | 41 | 54 | 305 | 48.4 % | 43.5–53.3 % | 97 | 0 |
| Vågskålen | flag | 400 | 113 | 114 | 173 | 49.9 % | 45.0–54.8 % | 306 | 0 |
| Vågskålen | hold | 400 | 163 | 147 | 90 | 52.0 % | 47.1–56.9 % | 316 | 287 |
| Vågskålen | collect | 400 | 198 | 200 | 2 | 49.8 % | 44.9–54.6 % | 400 | 400 |
| Fyrklövern | battle | 400 | 214 | 182 | 4 | 54.0 % | 49.1–58.9 % | 400 | 394 |
| Fyrklövern | ball | 400 | 116 | 110 | 174 | 50.7 % | 45.9–55.6 % | 276 | 13 |
| Fyrklövern | hold | 400 | 199 | 201 | 0 | 49.8 % | 44.9–54.6 % | 400 | 400 |

Every row clears the floor; the nearest is Brunnarna's Boll, 97 against 80.

**The floor bites.** Run once more with audit B's fault B3 planted (the zone's points counted round its place in the file, not round its moon; the test 784 s): Månkarusellen's Håll zonen came to 400 draws of 400, no match with points, team 0's share exactly 50.0 %, the other fourteen rows as before. The share's own assertion passed it, as the audit said it would (it comes first in the test, and the failure was the floor's); the old guard summed over all rows would have passed it too (4 714 of 6 000 with points, counted from the table). The floor failed the test: "fewer than a fifth of the matches end with points scored, so draws make the share: [Månkarusellen hold: 0]".

## A damaged recording (architecture N4; commit `40ff690`)

`DuelRecording.play` took a slashed word (`duel/3/120`) for a mode that is not a team mode, and made the simulation without checking the setup first, so a damaged line escaped as an `IllegalArgumentException` against `play`'s contract. A slashed word is now taken only for a team mode, and the setup is checked before the simulation is made, as a mission's is; either refusal is a `ReplayException` naming the line. Test: `TeamGameTest.aDamagedMatchLineIsRefusedAsADamagedRecordingNotAsAnyOtherError` (FX_R18.09): a recorded flag match's line with the duel's word and its limit and length, and with a slot of a third team. It failed before the fix with the `IllegalArgumentException`; with the check left out and the new rule for the slashed word kept, the third team's line fails it.

## Numbers in code (architecture N7, N10, N11; audit B N9; commit `fc640e9`)

### `collect.carry` is a whole number (N7)

`Tuning.problem` refused only 0 for `collect.carry`. With 2.5 a ship took three crystals (`TeamPlay.touch` counts while below it) while `TeamStatus.carry` and the display said two. A value that is not whole is now refused, by the tuning check, the match's check and a tuning command alike: "tuning value 'collect.carry' must be a whole number of crystals". Test: `TeamModesTest.aShipCarriesNoMoreCrystalsThanTheTuningAllows` (FX_R09.01.07) asks `Simulations.tuningProblem` and `Simulations.check` about 2.5. Fault planted, the check made to ask nothing of the value (`Double.isNaN` in place of the whole-number test): caught.

**What it changed in the flight lab.** The tuning panel moves every value by 5 % a notch, so `collect.carry` went from 3 to 3.15, which the simulation now refuses: `LabSessionTest.everyRowOfThePanelCanBeChangedBothWaysWhileFlying` failed on it (the commit hook caught it). A value the simulation takes only whole (the lab asks the simulation: a whole value whose half more it refuses and whose one more it takes; today `collect.carry` alone) now moves by one a notch, and stays at one below that with the notches still counted, so that as many notches down as up give it back, as `noAmountOfPressingInThePanelStopsTheLabAndStepsBackAreExact` asks (it failed while the value stopped at one and the notches below were lost). `TuningPanel` gets a constructor that takes which names are whole; `ControlsAndPanelTest.aValueTakenOnlyAsAWholeNumberMovesByOneANotch` holds it.

### The team bots' values move to the bots' data: bots format 3 (N10, B N9)

`TeamTasks` held four numbers that decide how the bots play the team modes: every third ship of a team of three or more defends (`DEFENDED_TEAM`), a ship waits 0.7 of the tether's length from the ball to hook it (`TETHER_SHARE`), a defender of Boll waits 0.3 of the way from its goal (`GUARD_SHARE`), and a bot presses to hook the ball within 0.97 of the tether's length (`HOOK_SHARE`). Each is a value someone would tune to change how the bots play, so each is a tuning value, and the bots' values live in `data/bots.json` (`0063`, `0065`). They move there as `defendEvery`, `ballWait`, `ballGuard` and `hookReach` of `BotsDef.Behaviour`, with the values they had:

- **Bots format 3.** `FormatVersion.BOTS` is 3. `BotsV2ToV3` gives a version 2 file the four values the game shipped, which are the ones the code had, and refuses a version 2 file that holds one. The shipped file is version 3. The sample `format/src/test/resources/data/v2/bots.json` is the shipped file as it was, byte for byte.
- **The check:** `defendEvery` a whole number, 2 or more; the three shares above 0 and at most 1.
- **`BotsDef.Behaviour`** gets the four components last; its 31-component constructor is kept and gives the shipped values.
- **Tests:** `BotsFormatTest.aFileOfVersionTwoGetsTheTeamModesValuesAsTheGameShipsThem` (FX_R18.07) reads the version 2 sample and gets the shipped behaviour, the four values among it, and refuses a version 2 file holding a field of version 3; `aValueTheBotsHaveNoMeaningForIsNamed` names `defendEvery` at 2.5 and at 1, `ballWait` at 0, `ballGuard` at 1.5 and `hookReach` at 1.2. Faults planted: the migration giving `defendEvery` 2 (caught by both migration tests: the behaviour differs from the shipped one); the check taking any `defendEvery` of 2 or more (caught: 2.5 not refused).
- **Behaviour unchanged:** the values are the same, so the team bots fly as before. Shown, not only argued: `TeamBalanceTest` run again at `fc640e9` (17 min 17 s at a load average near 70) wrote the same table as at `40ff690`, row for row, over its 6 000 matches of medium bots in every team mode.

**Not moved: `MotherShips.DOOR_GAP`** (4 e), how far beyond the touching of a hangar's circle and a launched fighter's that fighter comes out. It is a clearance, so that a fighter starts clear of the part it leaves and not inside it; it decides nothing a player sees beyond the fighter appearing at the door, as the simulation's other clearances do (`Mover`'s push-out depth and passes). Moving it would open ship format 6 for a number no one would tune.

### Wall-clock limits in the fast tests (N11)

Since `0087` the fast tests run side by side, and three of them kept a limit on the clock that a loaded machine could break:

- **`LevelRulesTest.aWallOfLongSlantingEdgesAcrossTheLargestFieldIsCheckedWithoutFillingTheGrid`** (5 s; it takes about 0.1 s) and **`GameViewTest.whenEveryShipIsDestroyedAtOnceTheSharedViewKeepsItsSize`** (20 s; about 7 ms): **moved to `timed`.** Each is a time a player would notice, a level's check and a frozen view, and together they add well under a second to `timedTest`, where they run alone.
- **`ExtremeNumbersTest`** (3 s for each of 862 levels, about 30 s in all): **not moved**, since in `timedTest` its half minute would run alone and put `quick` over its limit. **Its guard is made safe instead:** the 3 s are now the processor time of the thread that runs the checks for one level (`ThreadMXBean.getCurrentThreadCpuTime`), which other builds do not inflate, and the clock's limit, which stops a check that never ends, is 60 s. Fault planted, the limit at 1 ms: caught, each level named with its time: 862 levels, between 0.002 and 0.086 s of processor time each, so 3 s is some thirty-five times the longest.

The architecture review's build rule, an `archtest` rule that a fast test calling `assertTimeout*` be tagged `timed` or listed, was not added.

## Documents (commit `fc640e9`)

- **`0084`** gets an addendum (audit A notes 4 and 5, the image review's N14): the shipped carrier's departures from chapter 3's mother-ship row (mass, acceleration, turn rate, one shield), and that a turret with the spreader fires one shot, each as a question for the customer (its questions 7 and 8); and the correction that `camera.fightDistance` is in the flight lab's panel, which its "Tuning format 8" denied. By `docs/adr/README.md` a note is not changed afterwards, so the corrections are an addendum and the status line points to it.
- **`0086`** gets an addendum (audit B N5): what keeps FX_R09.01 in progress is the table's "Sandlåda, 1–4", not a mother ship's mode, which the table does not have.
- **`granssnitt.md`** names `Rival.personality()` and bots format 3; **`moduler.md`** bots format 3.

## Statuses

No requirement changes status. Each defect of the audits is closed by the tests above, each seen to fail with the auditor's fault in place, so none of FX_R06.04.05, FX_R06.04.11, FX_R07.03.17, FX_R09.07, FX_R09.08, FX_R09.01.09, FX_R09.01.07, FX_R07.13 or FX_R12.09 goes back to `pågår`.

## Not done, and why

- **Architecture D1 and D2** were dealt with before this round (`46a4392`, recorded in `0081`'s addendum).
- **Architecture N1, N2, N3, N5, N6, N8, N9, N12, N13** and audit B's N4, N7 and N8, and audit A's notes 6 to 10: not in this round's list. They stand in the reports for the gate.
- **The `archtest` rule for wall-clock limits** (N11's build rule): not added; the three tests were dealt with one by one instead.
- **The K4 test** carries no requirement (above).

## What only a person can judge

Nothing in this round changes what a player sees or hears in the game: the tests are new, the bots fly by the same values, the recording's refusal and the tuning check only refuse what the game never writes. In the flight lab, the panel now moves `collect.carry` by one a notch. The open questions of `0084` (7 and 8, new) are the customer's.


## Addendum, 2026-12-10: the requirements audit, round 2

The gate's requirements audit ran a second round on `w8` at `e978efa` (`gate8/reports/krav-runda-2.md`): no obstacle, two defects (D1, D2) and fourteen notes. This round closed both defects and eight notes. The method is the one above: write the missing assertion, plant the auditor's own fault (its K-number in the report's fault table), see the new test fail, put the fault back from a copy or with `git checkout` of the file it went into, and see the test pass. Each fault was planted alone and run against the test's own class.

| Item | Requirement (status) | Test | Fault planted | Result with the fault | Commit |
|---|---|---|---|---|---|
| D1: the jump along the nose only from rest | FX_R06.04.11 (klar) | `JumpAndPulseTest.aShipMovingAcrossItsNoseJumpsAlongTheNoseNotAlongItsTravel`: thrust along +x, the nose turned to 120°, the jump while coasting | K01, the jump along the velocity when the ship moves faster than 1 e/s (`Abilities.jump`) | caught: "along the nose ==> expected: <-60.0…> but was: <120.0>" | `028fc5e` |
| D2: the role and description tests read 16 levels, not 29 | FX_R01.08 (pågår) | `ShippedLevelsTest`'s two FX_R01.08 tests now read 28 levels: `GameData.LEVELS` and the levels of the campaigns' missions, and ask that no other file under `assets/levels` but the flight lab's is left out | K17, Belägringen's role `sling`; K18, "en slunga" in Kristallringen's description | K17 caught: "Belägringen says in its description that gravity is slung"; K18 caught by `everyLevelsDescriptionNamesNoRoleForItsGravityButTheOneItsFileGives` | `eda0814` |
| N2: the equipment chosen in a team mode | FX_R13.10 (klar) | `TeamClassesGameTest.everyModeWithPlayersChoicesFliesTheClassChosen` now chooses "bombare, broms" and asserts the brake as well as the bomber's radius in all nine modes | K20, the team modes flying the afterburner whatever is chosen (`GameMatch`) | caught: "Strid: the brake ==> expected: <BRAKE> but was: <AFTERBURNER>" | `ba2dd29` |
| N3: a crushed flag, not only the ball | FX_R07.13 (klar) | `TeamModesTest.aDroppedFlagCrushedByAMovingBodyIsPutBackAtHomeWhenThePlaceIsClear`: a dropped flag held in the ball test's pocket by a zone, crushed by the moon, put back anchored at home | K06, a crushed object lost only if it is the ball (`TeamPlay.lost`) | caught: "the crushed flag was taken out" | `7b68419` |
| N4: the way home not level | FX_R09.01.05 (klar) | `BroughtBackDryTest.aShotBelowAShipBroughtBackDryFromAboveItsStartFliesOn`: ship 0 drifts straight up, a shot lies on the way down | K23, the recorded start reset along x only (`World.bringBackDry`) | caught: "from above: at rest … expected: <0.0> but was: <2.727…>" (the shot met it on the swept way) | `7b68419` |
| N5: returning one's own flag through a wall | FX_R04.18 (pågår) | `TakingObjectsTest.aShipDoesNotReturnItsOwnDroppedFlagThroughAWall`: a dropped flag held against a wall 0.1 and 1 e thick, the ship against the far face within reach; returned with no wall | K09, the wall check skipped for a ship touching its own team's flag (`TeamPlay.touch`) | caught: "not through a wall 0.1 e thick ==> expected: <false> but was: <true>" | `7b68419` |
| N6: a pad ends the count of flying dry | none (a rule of `0090`, not a requirement's clause) | `StrandedInTeamModesTest.aPadThatFillsTheTankEndsTheCountOfFlyingDry`: two dry flights, each shorter than `mode.dryTime` and together longer, with a fuel pad between them | K24, the count not reset when the tank is filled (`TeamPlay.stillDry`) | caught: "flight 1: not brought back, 9.98 s dry in all" | `7b68419` |
| N10: a hunter passes by its own team | FX_R07.03.17 (klar) | `MotherShipTest.aHuntingMotherShipPassesByAShipOfItsOwnTeamAndHuntsTheOther`: its own team's fighter nearer than the other team's | K02, the hunter takes the nearest ship of any team (`MotherShips.target`) | caught: "it turned its nose to the other team's ship ==> expected: <0.0> but was: <164.4>" | `7b68419` |
| N9: `0080`'s class table | FX_R03.04 (klar) | – (a document) | – | `0080` has an addendum: the Scout's engine is `0090`'s 2 150, its acceleration 316 e/s² against chapter 3's 280, as a question for the customer | this addendum's commit |
| N11: `moduler.md`'s lab row | – | – (a document) | – | the row names `AbilitiesScene` | this addendum's commit |

**What D2 found in the mission levels.** Four levels whose role is `resource` (Kometbanan, Kristallringen, Skuggsidan, Spärren) said "Gravitationen är verktyget", which names no role of FX_R01.08's list; they now say "Gravitationen är resursen, ett verktyg: …". The test's word for an obstacle now takes "hindret" as well as "hinder" (Budvägen, Blyklotet, Härden), and its rule for a sling now takes a body in orbit as well as one with a sling bonus (Månporten). `0091`'s addendum has the detail, and corrects its "all 29 shipped levels".

**Tags.** N4's test cites FX_R09.01.05, as the level test beside it does (the audit's N13 on such thin tags stands). N6's test cites no requirement: it holds a rule of `0090`, and no requirement's text names the pad or the count. N3's, N5's, N10's and N2's cite the requirement the audit placed the note under.

**Statuses.** No requirement changes status. FX_R06.04.11 stays `klar`: its clause "i nosens riktning" is now shown for a ship whose travel and nose differ. FX_R01.08 and FX_R04.18 stay `pågår`.

**Not done in this round, as the caller asked:** N1 (FX_R12.09's bot half held only by the slow `PersonalityTest`), N7 (a lost load and a goal to collect without a base), N8 (the radar's part of the shared camera's safe area), N12 (the balance proof read, not run), N13 (thin tags) and N14 (the pulse sparing its sender held only by the lab). They are for the gate report or the bots round.

**Not covered.** The flight lab's level, `flyglabb.json`, is not read by `ShippedLevelsTest`: it is the lab's, and its description names no role. Nothing here was flown or looked at: whether a jump in flight feels right, and whether "resursen, ett verktyg" reads well, are for the play test.
