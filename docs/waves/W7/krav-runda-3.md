# W7 gate, the requirements audit, round 3

Auditor: `kravrevisor`, 2026-12-04. Audited at commit `0559eb2` (the tip of `w7`), compared with `44532e8`, where round 2 was made (`krav-runda-2.md`). Round 1 is `krav-oberoende-a.md` and `krav-oberoende-b.md`. The round is narrow, as the caller set it: the four requirements round 2 found partly shown, a sample of the fix round's table, what changed after round 2, round 2's notes, and the list for the human check.

The work was done in a worktree of its own, detached at `0559eb2`. Nothing but this report was written there: every planted fault was put back, and `git status --short` was empty before this file was added.

**Verdict in a line:** no obstacle; the fix round's tests catch what round 2 planted (ten of ten sampled) and `0077`'s table holds (eight of eight), D3 was a missing test and P13b is equivalent, as claimed; but FX_R10.07, FX_R10.08, FX_R10.11 and FX_R16.08 are still partly shown by round 2's own measure: eleven of thirteen new faults aimed at their clauses pass every test, so four defects and seven notes.

## What was checked, and what was not

- **Run by me, at `0559eb2`:**
  - `./gradlew quick`: `BUILD SUCCESSFUL`; `kravCheck: 409 requirements, 221 done, 301 cited by tests`. `:client-core:test` was run and not taken from the build cache: 457 tests.
  - `:sim:test`, `:editor-core:test` and `:format:test` again with `--rerun`, since `quick` took them from the cache: 462, 111 and 89 tests, none failed, none skipped.
  - `./gradlew :client-core:slowTest --rerun`, the long chaos run over the shipped missions: passed in 3 min 14 s. The 22 rows it wrote to `client-core/build/chaos/uppdrag.md` are the 22 rows of `0077`'s two tables, character for character (compared by a script).
  - **34 faults planted, one at a time**, each compiled, run against a named test task, and the file put back: **22 caught, 12 passed**, one of the twelve equivalent. The table is section 7. Never the full `check`.
- **Read by me:**
  - the texts of FX_R10.07, FX_R10.08, FX_R10.11, FX_R16.08, FX_R09.16, FX_R02.16 and FX_R01.11 in `docs/krav/krav.yaml`, and the plan's section on W7;
  - round 2's report whole, and round 1's lines on the four requirements;
  - of the tests that cite one of the four: in full those of `MissionMenusTest`, `MapViewTest`, `MissionGameTest`, `CampaignGameTest` and `MessageBoardTest` and the new ones of `SetupFitTest` and `ShippedMissionsTest`; by their names and the earlier rounds' reading those of `ProgressTest`, `CampaignFormatTest`, `GameDataTest` and `MissionActionTest` and `SetupFitTest`'s three of the list;
  - `GameFlow`, `Progress`, `MessageBoard`, `MapView`, `MissionMarks` and `MenuList` whole; the parts of `GameView`, `Radar`, `SettingsEditor`, `InputMapper`, `EditorModel`, `TestPanel`, `CampaignTool`, `Mission`, `Resets` and `Feats` the faults stand in;
  - every line of `git diff 44532e8..0559eb2` that adds or removes a `@Krav`, and the tests behind them: the fix round's in full, the missions' design tests by their assertions;
  - the dated addenda of `docs/adr/0067`, `0068`, `0070`, `0071`, `0073`, `0074`, `0075`, `0076` and `0078`; `0077` whole; `README.md` "Det här fungerar"; the missions' rows of `docs/material.md`.
- **Checked by a script:** that every test the notes `0067`, `0068` and `0070`–`0078` name exists; the numbers of `0077`'s table of missions against the mission files; which shipped levels have a door or a body round a fixed point.
- **Not checked:** `./gradlew check` as a whole; the render tests and every image; the lab; the window; any sound; the other nineteen of round 2's fix table and the other 93 of `0077`'s; the missions' design and whether their scripts fly as a person would; the requirements rounds 1 and 2 judged shown and nothing touched since.
- **Assumed, not seen:** what a planted fault does in a game is described from the code and was not watched in a window (F07a, L11a and L11b above all). Each passed every test, which is what the findings rest on.
## 1. The four requirements: is every clause shown now?

Each text read again in `docs/krav/krav.yaml`, and the tests that cite it (which of them in full is said above); three or four new faults each, none of them round 1's or round 2's, each aimed at a clause. "Passed" means all 457 tests of `:client-core:test` passed with the fault in place. "Partly shown" is judged by the measure round 2 used for the same four: a fault that makes the clause false in the ordinary play of the shipped game passes every test.

| ID | Verdict | Evidence at `0559eb2` | New faults, and the result |
|---|---|---|---|
| FX_R10.07 texts on a board typed character by character with sound; a briefing before and a summary after | **partly shown** (D1) | The board: `MessageBoardTest.java:13`, `:30`. The briefing typed with `TYPE` sounds: `MissionGameTest.java:135`. The briefing of a mission that is not the first, from the setup and from the results, typed from its first characters to its end: `MissionMenusTest.java:590`, `:656`, `:417`. Every shipped briefing whole on the board in both windows: `SetupFitTest.java:266`. A mission's text typed on the display, heard: `MissionGameTest.java:192`. The summary of a win and of a loss typed, heard, then silent: `MissionGameTest.java:317`, `:323`. **Not shown:** that the summary is the flown mission's own, for any mission but the first of the game's list | F07a the summary is always the first mission's: **passed**. F07b a text the board already holds is not typed again: caught (`MissionMenusTest.theBriefingOnTheBoardIsTheChosenMissionsFromTheResultsAndFromTheSetup`, at `:680`). F07c the display's typing sound is asked for in every frame of a mission, typed or not: **passed** |
| FX_R10.08 the current goals shown on the screen, marked in the world and on the radar | **partly shown** (D3) | A required goal with its count, an optional one, a hidden one not listed; four rings and four dots or more: `MissionGameTest.java:68`. A goal set reached loses its ring, its dot and its ring on the map, and a goal shown later gets them, each at its place: `MapViewTest.java:479`. Show and hide in the simulation: `MissionActionTest.java:56`. **Not shown:** a goal reached or failed told so in the list; a crystal taken losing its mark; the place of a goal to deliver | G08a a goal reached is listed as still to reach on the display: **passed**. G08d the same in the results: **passed**. G08b a crystal taken keeps its ring and its dot: **passed**. G08c the place a cargo is to be left at is not marked: **passed** |
| FX_R10.11 missions in a campaign, a mission opened by one or more others, progress saved | **partly shown** (D2) | Order and what the format refuses: `CampaignFormatTest.java:52`, `:66`, `:155`, `:170`. Locked in the setup, opened by a win, kept for the next start: `CampaignGameTest.java:77`, `:97`. Opened by two, in the store: `ProgressTest.java:28`; in the game, on both ways: `MissionMenusTest.java:590`. The results' rows: `:417`, `:487`. The shipped campaign and its branches: `ShippedMissionsTest.java:154`, `:191`. The tester's file: `SetupFitTest.java:266`. **Not shown:** the lock, on either way, for a player seated with a profile | L11a the results offer by the progress of the player without a profile, whoever flew: **passed**. L11b the setup's lock judged by the same: **passed**. L11c a mission opens when any one of its openers is won: caught (`MissionMenusTest…UntilBothAreWon` at `:602`, `ProgressTest.java:33`) |
| FX_R16.08 a map of the whole level with bodies, orbits, goals and the own position | **partly shown** (D4) | The frame, a still body, the moon's orbit round its planet, player 1's ring: `MapViewTest.java:110`. The ring and the moon where they are now: `:178`. The goals ringed, the hidden one not: `:230`. The four walls, corner for corner: `:288`. Each pane's own player in a split match: `:321`. A goal reached and a goal shown: `:479`. **Not shown:** the orbit of a body that circles a fixed point; the second player's own position in a pane the two share; a door | K16b the orbit round a fixed point is drawn round the field's corner: **passed**. K16c in a pane two players share only the first is ringed: **passed**. K16a the doors are left off the map: **passed** |

**Two of thirteen caught.** The tests the fix round added hold exactly what round 2 planted (section 3: ten of ten). They do not hold the clause next to it. In each of the four, a fault of the same family as round 2's, one step to the side, passes.

**Nothing in the game is wrong, as far as I read.** Each fault was planted in code that does the right thing: the summary is the flown mission's (`GameFlow.java:352`), the lock reads the seated profile's progress (`:791`, `:1055`), a reached goal is told so (`GameView.java:876`, `GameFlow.java:1629`), the marks follow the pickups left (`MissionMarks.java:54`), and the map draws a fixed centre, every owner of a pane and the doors (`MapView.java:112`, `:158`, `:91`). What is missing is in the tests.

**The images cannot stand in for them.** No reference image shows a mission or the map (section 6), so `check`'s image tests would not catch any of the eleven. I ran them against `client-core` only, where their code and its tests are.
## 2. The two claims of the fix round

### "D3 was a missing test and not a wrong game": true

Read in `GameFlow.java` at `0559eb2`, every line that shows a briefing or starts a match (`grep` for `State.BRIEFING`, `startMatch()` and `new GameMatch(`; seven places):

| Where | What it is | The lock |
|---|---|---|
| `:520` | the setup's start row, to the briefing | asked for at `:507`; and the row cannot be reached at all, since `missionRows` (`:834`) turns it off and `MenuList.selected` and `move` pass a row that is off |
| `:565` | the results' row "Nästa uppdrag", to the briefing | asked for in `afterResults` (`:1054`–`:1055`): a row is made only for a mission the win opens and that has nothing still to win |
| `:528` | the briefing's one row, to the match | none of its own; the briefing is reached by `:520` and `:565` only, and Escape from it goes to the setup (`:601`) |
| `:542` | the pause menu's "Börja om uppdraget" | the mission being flown, started again |
| `:555` | the results' "Flyg igen" and "Försök igen" | the mission just flown, started again; `setup.level` is not changed in between |
| `:522` | a duel, a race or the waves | no mission |
| `:635` | the editor's test play | none; see below |

- **No way to the briefing or the match of a locked mission through the game's menus.** In the briefing no key changes the mission (`change`, `:419`, acts in the setup, a profile's page, the settings and the controls only).
- **The progress file changed while the game runs changes nothing.** `Progress` reads `framsteg.json` once, when the game starts (`Progress.java:34`), and answers from memory after that; the next win writes the memory over the file. A profile's wins are taken away only from the profile's page (`:498`), which is reached from the main menu, and the way back to a mission goes through the setup's start row.
- **No code of `GameFlow` changed** between `44532e8` and `0559eb2` (`git diff --stat -- '*/src/main'`: comments in four files and the window's size limits in `DesktopLauncher`). The condition round 2 removed was there when it removed it.
- So `0078`'s addendum says it rightly: two ways to a briefing, each asks first, and a third asking at the briefing would be code nothing reaches.

**Outside the game's lock (note 1):**

- **The editor's test play flies any mission of the game, locked or not.** The editor's file list offers every shipped mission (`EditorModel.java:1118`), and a test play flies it, from its start to its end if the builder likes (`GameFlow.java:632`); `EditorMissionTest.aMissionTheGameShipsIsOpenedInTheEditorCheckedAndTestPlayed` opens Slungan so and test plays it. Nothing is won by it: a test play ends in the editor without the results and without `keepProgress` (`:660`). It is not the campaign's lock, and I found no note that says whether it is wanted (`0071` and `0074` say nothing of locked missions in the editor).
- **The lock is the player's own file.** `framsteg.json` is plain text in the player's folder, and `tools/playtest/framsteg-alla-oppna.json` is made to open everything. That is `0077`'s decision for testers and no finding.

**What the tests hold of the lock, and what they do not,** is defect D2: for the player without a profile both ways are held; for a player seated with a profile, neither.

### "P13b is equivalent": true

- `SettingsEditor.withMissingKeys` (`SettingsEditor.java:268`) gives a key only through `bind` (`:250`), and `bind` gives the new settings back only when `InputMapper.conflicts` finds no key held twice, by any player, whatever the device (`InputMapper.java:120`).
- The set `used` holds the keys the players have and every key the method has tried. A key in it that a player holds is refused by `bind` too. A key in it that no player holds was tried and refused by `bind`, which then refuses it again for the same reason.
- So the set guards nothing that `bind` does not; it saves the work of asking. Planted in two forms of my own (section 7): with the guard taken away the build refuses the file, since the set is then written and never read (`ModifiedButNotUsed`, an error here); with the guard dropped for every player but the first, all 457 tests of `client-core` pass, as an equivalent fault must.
## 3. A sample of round 2's fix table

Ten of the 29, planted again in my own form from round 2's words (I did not use its scripts), each alone, run against the test class the addendum names. **All ten are caught by the test named**, and for the reason the addendum gives; I read each failure's message.

| Round 2's fault | Where | Run | Caught by, and what it said |
|---|---|---|---|
| S08b no signal when a counter comes down to the value | `Mission.act`, counter (`sim`) | `:sim:test --tests '*MissionEventTest*'` | `aCounterCountedDownToAValueSetsTheEventOffThatWaitsForIt` ("on the way down": `[59]` expected, none), and `aCounterSetToAValueFromBelowOrFromAbove…` |
| S14d `<=` taken as `<` | `Mission.compare` (`sim`) | the same | `eachOfTheSixComparisonsHoldsOnItsOwnSideOfTheValueAndAtItOrNot` (the step at the value missing) |
| R07a the put-back looks only at where the body is now | `Resets.clear` (`sim`) | `:sim:test --tests '*ResetTest*'` | `anObjectIsNotPutBackInTheStepThatBringsABodyOverItsPlace` ("not put back under the body that comes") |
| A13c a ship lost and back has still landed | `Feats.forget` (`sim`) | `:sim:test --tests '*AerobaticsTest*'` | `aShipLostAndComeBackThatLandsOnTheMovingBodyAgainHasMadeTheStuntAgain` (one stunt, two expected) |
| M16b every pane rings player 1 as its own | `MapView.build` (`client-core`) | `:client-core:test --tests '*MapViewTest*'` | `inAMatchOfTwoEachPanesMapRingsItsOwnPlayerAndNotTheOther` ("at its own ship") |
| MMa a mission that still waits for another win is offered | `GameFlow.afterResults` (`client-core`) | `--tests '*MissionMenusTest*'` | `aMissionThatTwoOthersOpenIsNeitherOfferedNorToBeStartedUntilBothAreWon` (a row "Nästa uppdrag" too many) |
| P07b the briefing is always the first mission's | `GameFlow`, the setup's start row (`client-core`) | the same | the same test, and `theBriefingOnTheBoardIsTheChosenMissionsFromTheResultsAndFromTheSetup` (the board began "Tr") |
| R12c the warning looks at the first object removed only | `EditorModel.warnMissionNames` (the editor's window logic) | `--tests '*EditorMissionTest*'` | `ofSeveralObjectsRemovedTogetherTheWarningNamesEveryOneTheMissionNames` (no warning) |
| TPj a mission's damage is the panel's own count | `TestPanel.block` (the editor's test play) | `--tests '*TestPlayPanelTest*'` | `aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy` ("the damage the stars judge") |
| CPa opening a campaign lets the checkpoint go | `CampaignTool.open` (the editor's campaign tool) | `--tests '*CheckpointPlayTest*'` | `aCampaignOpenedLeavesTheCheckpointOfTheMissionInHand` (the button gone) |

They touch round 2's D1, D2, D3, D4, D6, D7 and D8 and its notes 1, 4 and 6. Not planted again by me: the other nineteen. D9, the stale sentence of `0070`, is corrected in place (line 100, read).
## 4. What changed after round 2

`git diff 44532e8..0559eb2 --stat`: 73 files, 5 316 lines added and 215 taken away. Of the code that is not a test, only this changed: comments in `EditorSession`, `ScreenLayout`, `ProgressDef` and `Walls`; the window's opening size and its smallest size in `DesktopLauncher`; and the slow run's report in `client-core/build.gradle.kts`. The fix round's "no production code changed" is true of `sim`, `format`, `session`, `editor-core` and `client-core`.

### Statuses

**No requirement's status or text differs between `44532e8` and `0559eb2`**: `git diff` of `docs/krav/krav.yaml` and of `kravspecifikation.md` is empty. In between, `596c6d8` set FX_R10.07, FX_R10.08, FX_R10.11 and FX_R16.08 to `pågår` and `06a77e8` set them back to `klar` with the tests of section 1. `kravCheck` at `0559eb2`: 409 requirements, 221 done, 301 cited by tests, as in round 2.

### The tags

43 lines add a `@Krav` to a test and 2 take one away (one of each is `ResetTest`'s test moved into a helper). Every requirement cited is `klar` or `pågår`. Read against their tests:

| Tests | Tag | Reading |
|---|---|---|
| `MissionEventTest`, seven new | FX_R10.04.08 with FX_R10.05 (two), FX_R10.04.10 (two), FX_R10.04.11, FX_R10.04.14, FX_R10.05 | read in full; each asserts the steps at which its events happen and the counters at the end; each shows its trigger, condition or counter. "Varje gång" is not cited, as `0067` says |
| `ResetTest`, two new and one moved | FX_R07.13, FX_R07.15 | read in full; the put-back is asserted step by step |
| `AerobaticsTest`, three new | FX_R13.05 | read in full; each asserts the count of `MOVING_LANDING` and, where it matters, that the ship never left the near zone |
| `MapViewTest`, three new | FX_R16.08; the third also FX_R10.08 | read in full; section 1 |
| `MissionMenusTest`, two new; `SetupFitTest`, one new | FX_R10.11, FX_R10.07 | read in full; section 1. The tester's file opening every mission is a part of FX_R10.11 (progress read from the file opens what it names) |
| `ProfilesTest`, one new | FX_R13.09 | read in full; a profile's keys at the second seat |
| `TestPlayPanelTest`, three new; `CheckpointPlayTest`, `EditorMissionTest`, `MissionDocumentTest`, one new each | FX_R11.16, FX_R11.21, FX_R11.28, FX_R10.12 | read in full; each asserts the words or numbers of the panel, the button or the status |
| The missions' design tests, fifteen new in ten classes, and `ShippedMissionsTest`'s two | FX_R09.16; `OvningenTest`'s two also FX_R02.16; `TjuvenTest`'s also FX_R10.02.09 | read by their assertions, not line by line. Each flies a shortcut and asserts that the mission is not won by it. They show how the shipped missions are built, which is a part of FX_R09.16 in the widest sense, as rounds 1 and 2 said of the earlier ones: harmless while it is `pågår`. `TjuvenTest`'s shows a guard's sight failing the goal Unseen, a part of FX_R10.02.09 |
| `DoorChevronTest` | FX_R07.03.06 taken away | right: round 2's note 10 |

**No tag in advance, and none on a test that shows nothing of its requirement.**

**The layout test that changed.** `SetupFitTest.inAWindowTooLowForItsListsTheSetupLeavesLinesOutAndSaysHowManyAndDrawsNoneOverTheHelp` had the tutorial's briefing as four lines and its first words written in. It now takes the lines from the window the game opens with, asks that there are four or more and that the last ends the text, and asserts the low window against them: the first line and the count of the rest; the board's last two lines and the count above. It also asserts something new: that the board in the smallest window holds every line. It is not weaker for what it guards (what is left out is counted and said). The briefing's own words are no longer in this test; `withTheTestersProgressFile…` reads every shipped briefing word for word. No finding.

### FX_R09.16 (`pågår`)

In progress is right.

- **Shown now:**
  - a tutorial and ten missions after it in the one shipped campaign, the tutorial first and open, every other mission opened by exactly one listed before it, branching after Budet and nowhere else (`ShippedMissionsTest.java:154`);
  - the game keeps each branch shut until its own opener is won, played through the menu (`:191`);
  - every mission file has a scripted pilot that wins it with three stars and every optional goal, with a quarter to spare on the third star's time and fuel (`:60`);
  - every mission file and its level opens in the editor's document, the editor's check lists nothing, and what the document saves is the file byte for byte (`:118`);
  - the ground of every body a mission's ship cannot lift from takes the ship (`:211`);
  - each mission's own shortcuts are flown and do not win (the classes named in `0077`);
  - every shipped briefing is whole on the board in both windows (`SetupFitTest.java:266`).
- **The clause that remains: "byggda i den egna editorn".** The files were written by their builder and are in the form the editor saves. Whether that counts is `0073`'s question 1, which the customer has not answered. Besides it: the playtest (fair, fun, rising), which no test shows.
- **The numbers of `0077`'s table "The missions as they are now"** (clock, lives, equipment, the rounds, the limits of the second and third star) I read against the eleven mission files with a script: all agree. "Every text is 125 characters or fewer": the longest is 124.
- **Every test `0067`, `0068` and `0070`–`0078` name exists** under that name (936 names checked by a script). The script's nine hits are six former names, each given as former by the note that has it or by its addendum, and two helper methods named three times.
- **No document claims more than is shown.**
  - `README.md` "Det här fungerar" has no row for W7 and is unchanged since `44532e8`.
  - `0073` line 119 says FX_R02.16 was set to done; its own addendum (line 171) says it was set back, and it is `pågår`.
  - `0075`, `0076` and `0077` each say FX_R09.16 stays in progress and why.
  - `docs/material.md` says of each mission file "skriven för projektet i uppdragsformatet, sparad som editorn skriver den", which is what `ShippedMissionsTest.java:118` asserts; of the campaign file it claims only that it was written for the project.
  - `0077`'s "101 faults were planted, and every one was caught": the table has 101 rows (25, 25, 25 and 26), and the eight I planted are caught as it says (below).
  - `0077`'s chaos counts and "the slow run passes on the merged files": I ran it, it passed, and its report is the note's two tables to the character.

### Eight of `0077`'s 101 faults, planted by me

Each as a change of text in the shipped file, in the form the editor writes, alone; the mission's test class, `ShippedMissionsTest` and `ShippedMissionChaosTest` run (`:client-core:test --tests …`), as `0077` ran them; the file put back. **All eight are caught, each by the test `0077` names.**

| `0077`'s fault | The change | Caught by, and what it said |
|---|---|---|
| 77.H5 Slungan's ship carries its bombs again | `missions/slungan.json`: `"rounds" : [ 0, 0 ]` to `[ ]` | `SlunganTest.aBombsBlastBehindTheShipIsNoMoonTheGateIsNotPassedOnIt`: won on a blast, through the gate at 563 e/s |
| 77.B5 Bogseringen's planet pulls by the square again | `levels/blyklotet.json`: `"falloff" : 1.5` to `2.0` | `BogseringenTest.bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`: hooked where the pull is 2.26 e/s², the number `0077` gives for before |
| 77.B3 Rivningen's reactor as weak as it was | `levels/depan.json`: `"strength" : 16000.0` to `9000.0` | `RivningenTest.aShipThatStaysByTheWallIsTakenByTheReactorsWaveAndThatLosesTheMission`: won at 34.4 s by a ship 760 e from the reactor |
| 77.H4b the turret's close defence is weak | `levels/skuggsidan.json`: `"damage" : 3000.0` to `60.0` | `KroktaSkottTest.theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere`: won at 4.0 s without a shot |
| 77.B1j Jätten's ground does no harm | `levels/jatten.json`: `"damage" : 60.0` to `0.0` | `ShippedMissionsTest.theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`, and no flight, as `0077` says |
| 77.B8 the campaign is one chain again | `campaigns/stjarnvagen.json`: Rivningen opened by Samlaren | `ShippedMissionsTest.theGameKeepsEachBranchOfTheShippedCampaignShutUntilItsOwnOpenerIsWon` and `theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByOneBeforeIt` |
| 75.K3 Kometen has no clock | `missions/kometen.json`: `"timeLimit" : 180.0` to `0.0` | `KometenTest.aProbeLostIsPutBackInTheCometsWayAndTakenUpAgainAndAnIdlePlayerLosesByTheClock`, and not the quick chaos run, as `0077` says |
| 77.H2 Tjuven's no-fire zone does not forbid fire | `levels/sparren.json`: `"noFire" : true` to `false` | `TjuvenTest.theGuardsAreNotShotFromWhereTheyNeitherSeeNorHearSoThatTheEngineCouldBeUsedFreely`: won at 60.9 s, three guards shot with 124 shots, `0077`'s own numbers for before |

The failures' numbers are the ones `0077` reports for the missions as they were, which is a second sign that its "before" runs were made. Not planted by me: the other 93.
## 5. Round 2's twelve notes

"Fixed" means a test now holds it; "recorded" means a document says how it stands and nothing more was done; "open" means neither.

| # | Round 2's note | Now |
|---|---|---|
| 1 | FX_R11.16: three faults in the panel's own count of damage passed | **fixed**: two tests added and one made to assert what its name says (`0071`). TPj planted again: caught |
| 2 | FX_R11.21: a hidden goal always shown as pending passed; the order of one step's events is held by a test of FX_R11.28 | the first half **fixed** (`TestPlayPanelTest.aHiddenGoalIsListedWithTheStateItHasReachedFailedOrPending`, read, not planted again); the second half **open**, and no document names it |
| 3 | FX_R10.05: what starting a running timer does is neither decided nor tested | **recorded**: a test shows what the code does today (`MissionEventTest.aTimerStartedWhileItRunsStartsItsTimeAgainAndRingsOnceWhenThatIsOut`), and `0067` asks the customer (its question 6). Not decided |
| 4 | FX_R07.15: the put-back looking at now only, or at the first body only, passed | **fixed**: two tests (`0068`). R07a planted again: caught |
| 5 | FX_R13.09: P13b passed; a profile at the second seat was held by a test of the settings file | **fixed** for the second seat (`ProfilesTest.aProfileSeatedAsPlayerTwoGetsThatSeatsShippedKeyWhereItIsFreeAndNoKeySomeoneHas`, read); P13b **recorded** as equivalent in `0070`, which I agree with (section 2) |
| 6 | FX_R11.28: a campaign opened letting the checkpoint go passed | **fixed**. CPa planted again: caught |
| 7 | FX_R11.19: the row "Öppnas av" naming every other mission passed | **fixed**: the row's own words are read at four places (`EditorCampaignTest`, read, not planted again) |
| 8 | FX_R11.12: K12e is equivalent; a mission that names a ship class the check cannot seat leaves the start point judged by nothing | K12e **recorded** in `0074`; the ship class **open**: no code changed (`Checks.missionMatches` read again), and no document names it. Still read and not run |
| 9 | six faults were caught only by tests that do not cite the requirement | **fixed** for three: S08a and S14a are now caught by the new tests of `MissionEventTest`, which cite FX_R10.04.08 and FX_R10.04.14 (planted by me, section 7), and P13a by the profile's test (`0070`'s table; read). **Open** for S11b, S05a and PNp: I found no test added for them (read, not planted again) |
| 10 | the tag FX_R07.03.06 on `DoorChevronTest` stretches | **fixed**: the tag is gone and the test's comment says why |
| 11 | FX_R18.06 and FX_R18.17, done, are cited only by tests `quick` does not run | **open**; outside the wave, and no document but round 2's report names it |
| 12 | FX_R11.19's render test holds only as of the last `check`; the gate report should name the run | **open** until the gate report is written. I ran no render test |

For the gate report's list of open points: the second halves of 2 and 8, the rest of 9, and 11 and 12.
## 6. The list for the human check, at `0559eb2`

No one has played, built or heard anything of W7 in the window: `docs/waves/W7/spelprov.md` ends "Not signed. Nothing in this protocol is approved", and no requirement of W7 has a `manuell:` line. The plan's human check for W7 is "En nybörjare klarar övningsuppdraget utan hjälp. Bygg ett eget uppdrag med tre mål och två händelser."

**One line each: what the person must judge.**

| ID | Status | What the person must judge |
|---|---|---|
| FX_R02.16 | `pågår` | that a beginner gets through the tutorial without help, and that each of the six steps teaches its own moment (the plan's first check) |
| FX_R01.11 | `klar` | that a person builds a mission with three goals and two events in the window, with the forms alone (the plan's second check) |
| FX_R10.14 | `klar` | in the same sitting: that nothing the builder wanted had to be written in a file by hand |
| FX_R11.11 | `klar` | that the forms and their lists are found and worked, and that a click on an object in the level fills the field |
| FX_R11.16, FX_R11.21, FX_R11.28 | `klar` | that the test play's panel can be read while flying, that an event is set off by hand, and that the checkpoint's button is found |
| FX_R11.19 | `klar` | that a campaign is put together with the mouse: order, what opens what, the texts |
| FX_R09.16 | `pågår` | the customer's answer to `0073`'s question 1 ("built in its own editor": is the editor's form enough, or does a person build or save each in the window); and whether the missions are fair and of a rising difficulty |
| FX_R01.09 | `klar` | that the game is played alone, against the computer and in a mission, in the window |
| FX_R10.07 | `klar` | how the typing sounds, whether the briefing and the summary read well at the board's pace, and that a long briefing is read whole |
| FX_R10.08 | `klar` | that the goals' list, the rings in the world and the dots on the radar are seen and understood while flying |
| FX_R16.08 | `klar` | that the map's key is found, and that the map is understood: where am I, where is the goal |
| FX_R10.11, FX_R13.06 | `klar` | that the campaign's list, the lock's words ("låst: vinn först …"), the stars and the star limits can be read in the window, and that the two branches after Budet are understood |
| FX_R13.05 | `klar` | "synligt erkännande": that a stunt's line is noticed in the heat of a match |
| FX_R04.24, FX_R06.04.08 | `klar` | how the cargo on the tether swings and pulls at the ship |
| FX_R08.13 | `klar` | how the camera's move to a place and back looks |

**Which should carry a `manuell:` line pointing at `docs/waves/W7/grindrapport.md`:**

- **FX_R02.16.** "Lära ut" is the plan's first human check and nothing else can show it. It is `pågår` and cannot be `klar` without the line and the signature.
- **FX_R01.11.** The plan's second human check is this requirement's own sentence. It is `klar` on the forms' logic alone. By `CLAUDE.md` rule 1 what waits for a signature is `pågår`: either the line is added and the status follows the signature, or the customer says, in words written in as `docs/adr/0009` asks, that the forms' logic is enough. Round 1 (b, note 7) and round 2 said the same; nothing was changed for it, so it is said here a third time (note 2).
- **FX_R09.16**, once the customer has answered question 1: the line then points at where the answer is written.

The others of the table are done as the earlier waves' like requirements were (the logic by tests, the look by the image review, the feel by the gate report's human check): for them it is enough that the gate report names each with what was judged. No reference image has been installed or changed in W7: the last commit of type `golden` is `9908d19` (the mode Waves), and `client-gdx/src/test/resources/golden/macos-aarch64/` holds eighteen images, none of them a mission's briefing, map, tutorial or editor page. So what the image review approved in `bilder-grind.md` is not yet held by a test. I looked at no image.
## Findings

### Obstacle

None. No requirement that is `klar` is without a proof that holds for a part of it, and I found no statement in a document that is false of the code and tests at `0559eb2`.

### Defect

Each of D1 to D4 is a requirement that is `klar` and partly shown. In each the game does the right thing and no test would notice if it did not. By `CLAUDE.md` rule 1 each should be `pågår` until the assertions named are there, or the assertions should be added before the gate report is written. They are small: about ten assertions in tests that already exist, and no production code. The case is strongest for D1, D2 and D3, whose faults would be met in every mission or by every player with a profile, and weakest for D4, whose faults would be met on one shipped level and by two players flying close.

**D1. FX_R10.07: the summary after a mission is asserted for the first mission of the game's list only.**
- *What.* `MissionGameTest.java:317` and `:323` read the summary of Provuppdraget, the first mission of the tests' game. The second and third missions the menus' tests win are the same file under another name, with the same summary "Klart." (`MissionMenusTest.java:551`, `wonAs`, changes the name and the briefing). No test of a shipped mission reads its summary (the word is in none of their classes).
- *Where.* With `GameFlow.java:352`–`:357` showing the summary of the game's first mission whatever mission was flown (F07a), all 457 tests pass. In the shipped game that is Övningen's summary after each of the ten campaign missions.
- *Why it matters.* "En sammanfattning efter uppdraget" is one of the text's three places. It is round 2's D1 again, for the summary where that was for the briefing; the fix gave the second and third test missions briefings of their own and left their summaries alike.
- *Missing.* A summary of its own for `Andra` in `MissionMenusTest.openedByTwo`, read on the results titled "Andra: uppdraget klart".
- *Beside it.* The display's typing sound asked for in every frame of a mission, typed or not, passes too (F07c, `GameFlow.java:346`): the board is asserted silent once typed out (`MissionGameTest.java`, the summary's helper), the display is not.

**D2. FX_R10.11, and FX_R13.09 with it: the lock is not held by a test for a player seated with a profile.**
- *What.* The lock is judged for the player who flies: the first seat's profile, or the player without one (`GameFlow.progressPlayer`, `:784`). Every test that reads the mission's row, the start row or the results' rows plays without a profile. `CampaignGameTest.aProfileKeepsItsOwnProgressThroughARenameAndShowsIt` (`:152`) seats a profile and reads the campaign's lines beside the rows and the saved file, and leaves the results by "Till menyn".
- *Where.* Two faults pass all 457 tests: the setup's lock judged by the progress of the player without a profile, whoever is seated (L11b, `GameFlow.java:793`); and the results' rows judged by the same (L11a, `:1055`).
  - With L11b a player with a new profile can start every mission the household's player without a profile has opened, and a profile's own win opens nothing at the start row, while the campaign's lines beside the rows say the opposite (they are computed apart, `:857`).
  - With L11a a profile's win is not offered its "Nästa uppdrag", unless the player without a profile has won the same mission.
  - Read, not run in a game.
- *Why it matters.* It is the one way I found by which a locked mission's briefing could be reached with every test passing. Round 2's D3 was the same thing for the results' way; it was closed for the player without a profile.
- *Missing.* In the profile's test: after Anna's win the results offer "Nästa uppdrag"; with Anna seated the second mission's row has no "(låst)" and the start row can be chosen; with the seat given back, the row is "(låst)" and the start row is off. And the other way round: progress of the player without a profile does not open a mission for Anna.

**D3. FX_R10.08: the list never shows a goal reached or failed in a test, and marks are asserted for three of the kinds of goal.**
- *What and where.* Four faults pass all 457 tests:
  - a goal reached listed on the display as still to reach (G08a, `GameView.java:876`, `goalLines`), and the same in the results (G08d, `GameFlow.java:1629`). No test of `client-core` reads a line "[x] …: klart" or "[!] …: misslyckades": the marks and the words are in none of them (searched);
  - a crystal taken keeping its ring, its dot and its ring on the map while the goal waits for the rest (G08b, `MissionMarks.java:54`);
  - the place a cargo is to be left at not marked (G08c, `MissionMarks.java:73`).
- *Why it matters.*
  - "Aktuella mål … på skärmen": with G08a no goal is ever ticked off on the display, in any mission.
  - The fix round's test sets a gate's goal reached by an event and sees its mark go; the goal a player meets most, crystals fetched one by one, is not in it. Samlaren ships with one.
  - The test mission has goals to collect, destroy, protect, reach and stay unseen. The shipped missions also have goals to deliver (four missions), to hold (the tutorial) and of aerobatics (five), and I found no test that reads a mark of those kinds: the place of a goal to deliver was planted (G08c); for the other two I read `MissionGameTest`, `MapViewTest` and the missions' own test classes, which look at no ring or dot.
- *Missing.* A reached and a failed goal's lines read on the display and in the results; a crystal taken, and its three marks gone while the others stay; the marks of a goal to deliver: the cargo where it is and the place to leave it.

**D4. FX_R16.08: an orbit round a fixed point, the second player in a shared pane, and a door.**
- *What and where.* Three faults pass all 457 tests (`MapView.java`): the orbit of a body that circles a fixed point drawn round the field's corner (K16b, `:112`); in a pane that two players share, only the first ringed (K16c, `:158`); the doors left off the map (K16a, `:91`).
- *Why it matters.*
  - `0070` decides both kinds of orbit ("round the body it circles where that body is now, or round its fixed centre"); the test has the first. The second is the comet of `levels/kometbanan.json`, the one shipped level that has it, and Kometen's briefing sends the player to the map.
  - Two players share a pane while they fly close; the split match the fix round's test plays is the other case.
  - No shipped level has a door, so K16a is the least of the three; a door is a wall of the level all the same, and `MapView`'s own comment names it.
- *Missing.* The map of a level with a body round a fixed point: the circle round that point. Two players in one pane, both holding the key: two rings, each at its ship in its colour. A door's line.

### Note

1. **A locked mission of the shipped campaign can be opened and test played in the editor** (section 2). Nothing is won by it. Whether it is wanted is a question for the customer; no note decides it.
2. **FX_R01.11 is `klar` on the forms' logic while its own sentence is the plan's second human check.** Rounds 1 and 2 said so; nothing was changed. It needs the `manuell:` line and the status that follows, or the customer's word that the logic is enough (section 6).
3. **The pattern of the fix round.** Each test it added closes the fault round 2 planted, and is sound for that: ten of ten sampled are caught, for the right reason. Eleven of thirteen new faults aimed at the same four texts pass. A fourth round that plants a fourteenth fault will meet the same thing unless the next tests are written from the requirement's clauses and the kinds the format and the shipped missions have (each kind of goal, each kind of orbit, each kind of pane, each kind of player), not from the list of faults.
4. **Of round 2's notes, five are open in whole or in part** (section 5): the second halves of 2 and 8, the rest of 9, and 11 and 12.
5. **The tags on the missions' design tests** cite FX_R09.16 for how a mission is built. Harmless while it is `pågår`; when it is set to `klar`, the matrix will list 58 tests of which one, `ShippedMissionsTest.java:118`, is about "byggda i den egna editorn".
6. **`0067`'s line on what the first tests show** ("the goals with their marks and progress", line 109, in its addendum on the client's part) is true of the marks for required and optional. The lines above it describe marks for reached and failed too, as built; no sentence says a test reads them, and none does (D3).
7. **A planted fault that the build refuses is not a fault planted.** My first form of P13b did not compile (the set written and never read is an error here). `0067` records the same trap for an earlier count. All 34 faults counted below compiled and ran.

## Counts

| | Planted | Caught | Passed |
|---|---|---|---|
| New, aimed at the four requirements' clauses (section 1) | 13 | 2 | 11 |
| Round 2's fix table, a sample of ten (section 3) | 10 | 10 | 0 |
| P13b, said to be equivalent (section 2) | 1 | 0 | 1, equivalent |
| `0077`'s table, eight (section 4) | 8 | 8 | 0 |
| Round 2's note 9: S08a and S14a (section 5) | 2 | 2 | 0 |
| **All** | **34** | **22** | **12** |

One more was written and refused by the compiler (P13b's first form) and is not counted. Of the twelve that passed, one is equivalent (P13b) and eleven each change what a player would meet.

## 7. Every fault planted

Each alone, compiled, run, and the file put back by writing its own text again; `git status --short` was empty after each. "Wide" is all of `:client-core:test`, 457 tests.

| # | Fault | Where | Run | Result |
|---|---|---|---|---|
| F07a | the summary shown is the game's first mission's | `GameFlow.java:356`–`:357` | wide | **passed** |
| F07b | a text the board already holds is not typed again | `MessageBoard.show` | wide | caught: `MissionMenusTest.theBriefingOnTheBoardIsTheChosenMissionsFromTheResultsAndFromTheSetup` (`:680`: the briefing stood whole at once) |
| F07c | the display's `TYPE` sound in every frame of a mission | `GameFlow.java:346` | wide | **passed** |
| L11a | the results' rows by the progress of the player without a profile | `GameFlow.java:1055` | wide | **passed** |
| L11b | the setup's lock by the same | `GameFlow.java:793` | wide | **passed** |
| L11c | a mission opens when any one of its openers is won | `Progress.stillToWin` | wide | caught: `MissionMenusTest.aMissionThatTwoOthersOpenIsNeitherOfferedNorToBeStartedUntilBothAreWon` (`:602`), `ProgressTest.aMissionOpenedByMoreThanOneOpensWhenEveryOneOfThemIsWon` (`:33`) |
| K16a | the doors left off the map | `MapView.java:91` | wide | **passed** |
| K16b | an orbit round a fixed point drawn round (0, 0) | `MapView.java:112`–`:113` | wide | **passed** |
| K16c | only the first owner of a pane is ringed | `MapView.java:158` | wide | **passed** |
| G08a | a goal reached listed as still to reach on the display | `GameView.goalLines` | wide | **passed** |
| G08d | the same in the results | `GameFlow.java:1630` | wide | **passed** |
| G08b | the marks of a goal to collect are the level's pickups, not those left | `MissionMarks.java:54` | wide | **passed** |
| G08c | a goal to deliver marks its cargo and not its place | `MissionMarks.java:73` | wide | **passed** |
| S08b | a counter's signal only when it rises | `Mission.act` | `:sim:test`, `MissionEventTest` | caught (section 3) |
| S14d | `<=` as `<` | `Mission.compare` | the same | caught (section 3) |
| R07a | the put-back looks at now only | `Resets.clear` | `ResetTest` | caught (section 3) |
| A13c | a landing not forgotten when the ship is lost | `Feats.forget` | `AerobaticsTest` | caught (section 3) |
| M16b | every pane rings player 1 | `MapView.java:158` | `MapViewTest` | caught (section 3) |
| MMa | the results' rows without the lock | `GameFlow.java:1055` | `MissionMenusTest` | caught (section 3) |
| P07b | the briefing from the setup is the first mission's | `GameFlow.java:519` | `MissionMenusTest` | caught (section 3) |
| R12c | the warning looks at the first object removed | `EditorModel.warnMissionNames` | `EditorMissionTest` | caught (section 3) |
| TPj | a mission's damage is the panel's own count | `TestPanel.block` | `TestPlayPanelTest` | caught (section 3) |
| CPa | a campaign opened lets the checkpoint go | `CampaignTool.open` | `CheckpointPlayTest` | caught (section 3) |
| P13b | a later player is given a key whether someone has it or not | `SettingsEditor.withMissingKeys` | wide | **passed**; equivalent |
| 77.H5, 77.B5, 77.B3, 77.H4b, 77.B1j, 77.B8, 75.K3, 77.H2 | eight of `0077`'s | the shipped files | the mission's class, `ShippedMissionsTest`, `ShippedMissionChaosTest` | caught, each as `0077` says (section 4) |
| S08a | the counter's trigger answers at the value or above | `Mission.answers` | `MissionEventTest` | caught: `aCounterCountedDownToAValueSetsTheEventOffThatWaitsForIt`, `aCounterSetToAValueFromBelowOrFromAbove…` |
| S14a | `<` turned round | `Mission.compare` | `MissionEventTest` | caught: `eachOfTheSixComparisonsHoldsOnItsOwnSideOfTheValueAndAtItOrNot`, and `theTimeBeforeOrAfterALimitHolds` as before |
