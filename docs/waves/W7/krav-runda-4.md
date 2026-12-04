# W7 gate, the requirements audit, round 4

Auditor: `kravrevisor`, 2026-12-04. Audited at `ebfb09e` (the tip of `w7`), compared with `0559eb2`, where round 3 was made (`krav-runda-3.md`). The round is narrow, as the caller set it:

- the four requirements round 3 found partly shown (FX_R10.07, FX_R10.08, FX_R10.11, FX_R16.08);
- the two changes since then that carry a tag: the editor's check (FX_R11.12) and `MatchStats` (FX_R13.06, FX_R13.01);
- the tags added since round 3;
- the claims in the README's new W7 rows, `omfang.md` and the new addenda;
- the list for the human check.

The work was done in a worktree of its own, detached at `ebfb09e`. Nothing was written there but this report. Every planted fault was put back with `git checkout` of its one file, and `git status --short` was empty after each run and before this file was added.

**Verdict in a line:** no obstacle. The fix round's tests hold what they claim: six of six of its faults sampled are caught as stated. Of my sixteen new faults aimed at the four requirements, every one that changes the shipped game in ordinary play is caught by some test, with three exceptions:

- FX_R10.07: a text shown again on the display is not typed again (B4d, defect D1);
- FX_R10.08: a goal to deliver several cargo marks only the first (G4b, defect D2);
- FX_R10.07: B4b, the text hidden while the map is held, which a render test I did not run probably catches (note 1).

A third defect (D3) is a README sentence that claims every shortcut is closed, which `0077` itself says is not so. Ten notes.

## What was checked, and what was not

- **Run by me, at `ebfb09e`:**
  - `./gradlew quick`: `BUILD SUCCESSFUL` in 1 min 26 s; `kravCheck: 409 requirements, 220 done, 301 cited by tests`. `:client-core:test` was run, not taken from the cache: 486 tests, none failed. `sim` (464), `editor-core` (111), `session` (33) and `format` (89) came from the build cache for the same sources.
  - **26 faults planted, one at a time.** Each was compiled and run against its module's whole test task: `:client-core:test` (486 tests), `:editor-core:test --rerun` (111), or `:session:test --rerun` with `:client-core:test`. The file was put back after each. **11 caught, 15 passed.** One more form was refused by the compiler and is not counted. The table is section 7. I never ran the full `check`.
  - `./gradlew :client-core:slowTest --rerun`: passed in 3 min 30 s. Its report `client-core/build/chaos/uppdrag.md` has the 22 table rows of `0077`'s last addendum, character for character, and the same 57 seeds lost on the clock, with the same fuel and lives. Both were compared by script.
  - A scratch probe outside the repository, against the built `client-core.jar`. It measured each of the 62 texts of the shipped missions against the display's room (`ScreenLayout.Hud.room(0)`) at 1280 × 720 and 1024 × 640: none is cut.
  - A script over the 23 shipped levels: no body is drawn smaller than 3 pixels on the map in either window.
  - A script over the doc text added since `0559eb2` (README, `omfang.md`, every ADR addendum): its 35 `Class.method` references and 19 test classes all exist under those names.
- **Read by me:**
  - the texts of FX_R10.07, FX_R10.08, FX_R10.11, FX_R16.08, FX_R11.12, FX_R13.06 and FX_R13.01 in `docs/krav/krav.yaml`;
  - round 3's report whole;
  - in full: `MissionBoardTest`, `CampaignLockTest`, `CampaignKit`, `GoalKindsTest`, `GoalPicture`, `MapKindsTest`, `MapPicture`, `ShippedGoalsOnScreenTest`, `ProgressTest`, the new tests of `MissionGameTest`, `MissionEventTest` and `CheckOfModesAndGoalsTest`, and `GameRenderTest`'s new tests;
  - in full: `MessageBoard`, `MissionMarks`, `MapView`, `Progress` and the diff of `Checks` and `MatchStats`;
  - in part: `GameFlow`, `GameView`, `DuelSetup`, `Radar`, `TextFit`, `Pilot` and the simulation's `Mission` (text, goals, deliver, show);
  - the addenda of `0067`, `0070`, `0071` and `0078` added since `0559eb2`; `0077`'s two new addenda; `0079` whole; `omfang.md`; the README's diff; sections 11 and 15 of `spelprov.md`.
- **Looked at:** the reference image `game-map.png`, to decide whether a fault on the display over the map shows in an image.
- **Not checked:**
  - the render tests (`:client-gdx:renderTest`, which opens a window): I ran none;
  - `check`, the lab, the window, any sound;
  - the other rows of the fix round's tables;
  - `0077`'s 106 planted mission faults. Of the tests that table names, I checked only that the names exist; I read two of them;
  - the requirements earlier rounds judged shown and nothing has touched since.
- **Assumed, not seen:**
  - What each planted fault would do in a window is told from the code.
  - B4b would probably be caught by the render test of `game-map.png`. That is inferred from the image and the test's tolerance; I did not run it (section 1, FX_R10.07).

## 1. The four requirements: their clauses, and whether each is shown

The clauses are my own, read from the text. Each fault was aimed at a kind the fix round's table does not name, and planted alone. "Passed" means the module's whole test task passed with the fault in place. "Shipped" says whether the fault changes the shipped game in ordinary play. That is round 3's measure for "partly shown".

### FX_R10.07: "Texter ska visas på en meddelandetavla som skrivs fram tecken för tecken med ljud, och som en genomgång före och en sammanfattning efter uppdraget."

**Clauses:**
1. A mission's texts are shown on a board.
2. Each showing is typed character by character.
3. Each showing is heard, and there is silence when nothing is typed.
4. The briefing before the mission is such a board.
5. The summary after the mission is such a board: the flown mission's own, won or lost.

**Evidence at `ebfb09e`:**
- `CampaignKit.assertTypedOut` (`CampaignKit.java:360`) follows a board frame by frame:
  - the text is this text and no other, from its first characters;
  - at most one character comes in a frame;
  - one `TYPE` sound comes for each character other than a space, and none in a frame where none came;
  - once whole, it stands in silence.
- `MissionBoardTest.java:21` applies it to the briefing, two texts and the summary, won and lost, of five missions, four of them not the first of the game's list.
- `CampaignLockTest.java:278` applies it on the ways in: the start row, `Nästa uppdrag`, `Flyg igen`, `Försök igen` and `Börja om uppdraget`.
- `MissionGameTest.java:135`, `:192`, `:317` and `:323` as before.

**Verdict: partly shown (D1).** Clauses 1, 4 and 5 are shown whole. Clauses 2 and 3 are shown for each text the first time it is shown, but not for a text shown again.

| Fault | Where | Result | Shipped |
|---|---|---|---|
| B4a: a text that comes while the one before is still being typed is dropped | `GameView.java:264` | caught, but only by `KroktaSkottTest`'s two loss tests (FX_R09.16) and `OvningenTest.theTutorialIsWonFromTheMenuOneStepAtATimeEachToldOnTheBoard` (FX_R02.16, FX_R09.16, FX_R01.09). No test that cites FX_R10.07 catches it (note 1) | yes: the tutorial's step 2 text was lost |
| B4b: the mission's text line is left off the display while a map key is held | `GameView.java:859` | **passed** all 486 tests of `client-core`. Probably caught in `check`, not run by me: `game-map.png` shows the line `> Steg 1 av 6, vrid: …` over the map, and `GameRenderTest` allows 0.005 % of the pixels to differ (`MAX_DIFFERING_FRACTION`, `GameRenderTest.java:20`). That test cites FX_R16.08 (note 1) | yes, while the map is held |
| B4c: a win that earns no star gets the summary of a loss | `GameFlow.java:355` | **passed** | no: every shipped mission's first star has no limit (note 4) |
| B4d: a text shown again while the display still holds it is not typed again, and makes no sound | `GameView.java:264` | **passed** | **yes**: repeating events show the same text again. Krökta skott's `störd` comes on entering each of four jamming zones, and its `igen` after each loss; Rivningen's and Kometen's `igen` likewise. The simulation emits `MissionText` each time (`Mission.java:1100`) |

### FX_R10.08: "Aktuella mål ska visas på skärmen, med markering i världen och på radarn."

**Clauses:**
1. The goals the player is shown are on the screen with their state, all through the mission and in every state of the pane.
2. Each is marked in the world, at every place or thing it names.
3. Each is marked on the radar likewise.

**Evidence at `ebfb09e`:**
- `GoalKindsTest.java:588` covers every goal type, every state, a gate, a zone and a pad, and seven kinds of object. After each event it reads the whole screen against `GoalPicture`'s table (`GoalPicture.java:118`, `:130`), and the map with it.
- `ShippedGoalsOnScreenTest.java:153`, `:170` and `:190` cover the tutorial, Kometen and Samlaren, read three times a second.
- `MapViewTest.java:479` and `MissionGameTest.java:68` as before.

**Verdict: partly shown (D2).** Clause 1 is shown, apart from two kinds held only by tests of other requirements (note 1). Clauses 2 and 3 are shown for every kind of goal, but for a goal to deliver only with one cargo.

| Fault | Where | Result | Shipped |
|---|---|---|---|
| G4a: the mission's lines (text and goals) are left off the display while the player's ship is lost | `GameView.java:817` | caught, but only by `KroktaSkottTest`'s two loss tests (FX_R09.16) and `MissionMenusTest.aMissionStartedAgainFromThePauseMenuIsAFreshMissionAndItsRecordingIsTheNewTrys` (FX_R16.04, FX_R18.09) (note 1) | yes |
| G4b: a goal to deliver marks only the first cargo it names | `MissionMarks.java:72`–`:74` | **passed** | **yes: Bärgning** delivers three capsules. While its optional `oskadda` (protect the same three, `minHull` 95) is pending, that goal's marks hide the fault. Once a capsule has taken 5 points of damage, capsules 2 and 3 have no mark in the world, on the radar or on the map. In any mission a builder makes with two cargo, the fault shows at once |
| G4c: a hidden goal that is reached or failed is listed | `GameView.java:881` | **passed** | no: no shipped event hides a goal or settles a hidden one (checked by script); the format allows both (note 4) |
| G4d: with more goals than the pane has room for, the last are listed, not the first | `GameView.java:870` | caught, but only by `ListsFitTest.aMissionWithMoreGoalsCountersFlagsAndTimersThanThePaneHoldsKeepsItsPanelInsideIt` (FX_R11.21) (note 1) | only in a mission with more goals than fit |

**Why G4b is the defect:** the fix round planted "of several objects named, only the first marked" (N08k) in the branch for destroy and protect. The branch for deliver has its own loop (`MissionMarks.java:70`–`:76`). Both `GoalKindsTest` and Kometen deliver a single cargo. This is round 3's remark again: the clause beside the one planted.

### FX_R10.11: "Uppdrag ska kunna ordnas i en kampanj, där ett uppdrag låses upp av ett eller flera andra. Framstegen ska sparas."

**Clauses:**
1. Missions are ordered in a campaign.
2. A mission is opened by one other.
3. A mission is opened by several.
4. The lock holds on every way into a mission, for whoever flies it.
5. Progress is saved for the player who flew, and read again.

**Evidence at `ebfb09e`:**
- `CampaignLockTest.java:278` asserts, at each step:
  - the setup's mission row and the campaign beside it for every mission;
  - the start row, on or off and passed by;
  - the results' rows, whole;
  - the mission flown, from its recording;
  - the player's file after each win and loss.
- It walks five ways in for Anna, the player without a profile and Bo, across a restart of the game.
- Beside it: `ProgressTest.java:28`, `CampaignFormatTest.java:52` and `:66`, `MissionMenusTest.java:487` and `:590`, and the `CampaignGameTest` tests.

**Verdict: shown** for the campaign's order, opening by one and by several, the five ways in, and the players seated at the first seat. Three edge kinds are not held (notes 2, 3 and 4).

| Fault | Where | Result | Shipped |
|---|---|---|---|
| L4a: whose progress counts is read from the first seat by number, not from the first seat that plays | `GameFlow.java:786` | **passed** | only when seat 1 is set to `ingen` and a profile flies from seat 2 (`DuelSetup.java:349`, `:517`). The lock and the wins then become the guest's (note 2) |
| L4j: a test play from the editor keeps a win as progress | `GameFlow.java:660` | **passed** | through the editor: its file list offers every shipped mission (note 3) |
| L4l: a win that earns no star is not kept | `GameFlow.java:775` | **passed** | no (note 4) |
| L4p: every `Nästa uppdrag` row leads to the first mission the win opened | `GameFlow.java:561` | caught: `MissionMenusTest.aWinThatOpensTwoMissionsOffersBothAndTheLastMissionOfACampaignOffersNone` (FX_R13.02, FX_R10.11), "expected `Genomgång: Tredje`". `CampaignLockTest` asserts both rows but follows only the first | yes |

### FX_R16.08: "En kartvy ska visa hela banan med kroppar, banor, mål och den egna positionen."

**Clauses:**
1. The whole level.
2. The bodies.
3. The orbits.
4. The goals.
5. The own position, for whoever holds the key.

**Evidence at `ebfb09e`:**
- `MapPicture.assertShows` (`MapPicture.java:128`) reads a map pane whole: frame, walls, pads, doors, bodies, orbits, goal rings, ship dots and own rings, each with "no other".
- It is applied in `MapKindsTest.java:154`, `:184` and `:204`: a shared pane, against the computer, and a split screen, in two windows, read twice four seconds apart.
- It is also applied in `GoalKindsTest` and `ShippedGoalsOnScreenTest` at every step of a mission, including the shipped comet's orbit round its fixed point.

**Verdict: shown.** Every clause is shown in every kind of pane the shipped game meets in ordinary play. The four faults below change only edge kinds (notes 2 and 4).

| Fault | Where | Result | Shipped |
|---|---|---|---|
| K4a: a body is drawn at its scaled size, with no floor of 3 pixels | `MapView.java:136` | **passed** | no: no shipped body falls below 3 px in either window (script) |
| K4b: the map key is read by slot, not by the seat's player | `GameView.java:322` | **passed** | only when seat 1 is empty: flying from seat 2, N opens the map and Tab does not (note 2) |
| K4d: an own ship that is lost is still drawn and ringed where it was lost | `MapView.java:152` | **passed** | while the own ship waits to come back. No decision says what the map shows then, and no test reads the map in that state |
| K4g: in a pane, only the first two owners' map keys count | `GameView.java:606` | **passed** | only for three or four players in one pane. Players 3 and 4 have no map key in the shipped settings (`assets/data/settings.json`: `MAP` only at lines 18 and 35, for N and Tab) |

## 2. FX_R11.12, FX_R13.06 and FX_R13.01

### FX_R11.12 (the editor's check)

**The new behaviour is shown for the case it names.** `CheckOfModesAndGoalsTest.aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode` (`:187`, cites FX_R11.12) has a fourth case: a level for missions only, whose mission starts the player in `pråmen`. The check lists the ship class, and then the wall, the body and the pull over the start point.
- The fix round's N8s (the match counted as made) was planted again. It was caught by that test: "with a mission that starts the player in a ship not had … expected: <1> but was: <0>".
- **The tag claims only what the test shows.**

**My fault N4:** the start point was judged as without a mission only when the ship class is unknown, not for other start problems the mission's form allows (`Checks.java:155`). Those problems are rounds the ship cannot carry, or equipment it lacks; `Pilot` throws for each (`Pilot.java:36`–`:50`). **Passed** all 111 tests of `editor-core`. The code handles every such case through one `catch`; only the ship class is tested (note 5).

### FX_R13.06 and FX_R13.01 (`MatchStats`)

**What the test shows:** the new test is `MissionGameTest.theResultsTableOfAMissionCountsItsTimeAndFuelToTheMissionsEndAsTheStarsDo` (`:364`). **It is tagged FX_R13.06 only.** No tag on FX_R13.01 was added since round 3: the caller's brief says otherwise, and `git diff 0559eb2..ebfb09e` has 40 added `@Krav` lines and none for FX_R13.01. The test asserts that the table's flight time and fuel equal, within 0.6, the time and fuel on the stars' line.
- That shows the new behaviour of the count (FX_R13.01: flight time and fuel per player and match) for a mission.
- Of FX_R13.06 it shows only that the stars' line gives a time and a fuel.

| Fault | Where | Result |
|---|---|---|
| R136a: the stars' line gives the table's time and fuel instead of the mission's (FX_R13.06) | `GameFlow.java:1611`–`:1612` | caught, but by `MissionGameTest.aMissionWonShowsTheStarsItEarnedAndWhatTheyWereEarnedWith` (`:339`, FX_R13.06), not by the new test |
| R13a: top speed goes on being counted after the mission's end (FX_R13.01) | `MatchStats.java:87` | **passed** `session` (33) and `client-core` (486) |
| R13b: the count stops when any match is over, duels too | `MatchStats.java:90` | **passed** the same |

**Conclusions:**
- The new behaviour is shown for flight time and fuel, under the wrong tag.
- `0078`'s addendum claims more than that. It says the count stops for "flight time, fuel and top speed", and that "duels, races and the Waves are untouched". By reading, both are true: the guard reads `view.mission().over()`, and that is false outside a mission (`MissionStatus.NONE`). No test holds either (note 6).
- R13b may even be harmless to FX_R13.01. Its passing shows only that the claim is unheld.

## 3. A sample of the fix round's own faults

Six faults, each planted again in my own form from the addendum's words, run against the module's whole test task.

| Fault (the addendum's) | Where | Caught by, and what it said |
|---|---|---|
| B07l: a lost mission's summary is the won one (`0070`) | `GameFlow.java:355` (my form: `won() \|\| over()`; the form with two equal branches was refused by Error Prone, `DuplicateBranches`) | `CampaignLockTest`, `MissionBoardTest`, `MissionGameTest.aLostMissionsSummaryIsItsOwnAndIsTypedOutTheSameWay`, as claimed and one more |
| M11d: the results offer only the first mission a win opened (`0070`) | `GameFlow.java:1054` | `CampaignLockTest`, and `MissionMenusTest.aWinThatOpensTwoMissionsOffers…` |
| Q16a: an orbit round another body is drawn round where the level file has that body (`0070`) | `MapView.java:118`–`:119` | the three `MapKindsTest` tests, as claimed |
| N08n: a computer ship a goal names is still marked after it is destroyed (`0067`) | `MissionMarks.java:120` | `GoalKindsTest`, as claimed |
| PNp: one step's events are listed backwards (`0071`) | `TestPanel.java:66` | `TestPlayPanelTest.theEventsSetOffInOneStepAreListedInTheOrderTheyHappenedThatOfTheMission`, and `CheckpointPlayTest`'s test as before |
| N8s: a mission's match that could not be made is counted as made (`0071`) | `Checks.java:155` | `CheckOfModesAndGoalsTest.aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode`, as claimed |

**Six of six caught, by the tests the addenda name.**

## 4. Tags added since round 3

`git diff 0559eb2..ebfb09e` adds 40 `@Krav` lines and removes none. Every requirement they cite is `klar` or `pågår`; none is `planerad`.

| Tests | Tag | Reading |
|---|---|---|
| `MissionBoardTest` (1), `CampaignLockTest` (1) | FX_R10.07; FX_R10.11 with FX_R10.07 | read in full; section 1 |
| `GoalKindsTest` (1), `ShippedGoalsOnScreenTest` (3) | FX_R10.08 with FX_R16.08 | read in full; each reads the map at every step, so the FX_R16.08 tag holds |
| `MapKindsTest` (3) | FX_R16.08 | read in full |
| `MissionGameTest.theResultsTableOfAMissionCountsItsTimeAndFuelToTheMissionsEndAsTheStarsDo` | FX_R13.06 | **stretches** (section 2, note 6): it shows FX_R13.01's count; of FX_R13.06 only that the stars' line gives time and fuel |
| `TestPlayPanelTest.theEventsSetOffInOneStepAreListedInTheOrderTheyHappenedThatOfTheMission` | FX_R11.21 | read; it catches PNp (section 3) |
| `MissionEventTest`: `thePlayerLostInADamagingZoneSetsTheEventOffAsALossAgainstAWallDoes`, `ofTwoFlagsEachActionChangesTheOneItNamesAndAConditionReadsTheOneItNames` | FX_R10.04.11, FX_R10.05 | read in full; each asserts the steps its events happen at and the flags at the end |
| `OvningenTest.theOrbitStepSaysThatTheLapCountsOnlyInsideTheFaintRingAndALapOutsideItDoesNot` | FX_R02.16 (`pågår`) | read by its name and `0077`'s row |
| Seventeen mission tests: `BargningTest` 3, `BudetTest` 1, `KometenTest` 2, `KroktaSkottTest` 2, `RivningenTest` 4, `SlunganTest` 2, `ShippedMissionsTest` 2, `ShippedMissionChaosTest` 1 | FX_R09.16 (`pågår`) | read by their names and assertions where `0077` cites them; harmless while `pågår`, as round 3 said |
| `GameRenderTest`, nine image tests | FX_R11.11, FX_R11.19 (2), FX_R11.21, FX_R10.11 with FX_R13.06, FX_R10.07, FX_R16.08 (2), FX_R13.06 | read; each compares an approved reference image, which shows a part of the requirement's look. Not run by me |

**No tag in advance, and none on a requirement its test shows nothing of.** The one tag that stretches is the FX_R13.06 tag above.

## 5. Claims in documents

**Test names:** all 35 `Class.method` references and all 19 test classes in the text added since `0559eb2` exist under those names (script). I read what four of them assert against the claim:
- `ShippedMissionsTest.everyShippedMissionsTextFitsTheBoardAndWritesItsDecimalsAsTheDisplayDoes` holds every text to 125 characters, as claimed (`:137`).
- `KometenTest.aShipLostToTheCometOrToTheStarsHeatIsToldWhatTookItAndOneLostElsewhereIsToldNoCause` flies the "elsewhere" case by an explosion, as claimed (`:325`–`:328`).
- The new `MissionGameTest` test: section 2.
- The new `CheckOfModesAndGoalsTest` case: section 2.

**`0067`'s and `0070`'s addenda of the third audit** claim "each clause is asserted over each kind above". That holds for the kinds they list. The two defects are kinds beside them: a text shown again, and a goal to deliver several cargo.

**`0077`'s addendum after the second mission review:** its 22 chaos rows and 57 clock seeds are what the slow run wrote (run by me). It says honestly what is not closed: M6, 78.K7, the "not flown" rows.

**`0078`'s last addendum:** "flight time, fuel and top speed", "duels … untouched", and a profile's statistics taking "their flight time from the same count" are all true by reading (`GameFlow.java:747`–`:768`). The first two are not held by a test (section 2, note 6).

**`0079`:** a draft, in force when the customer signs. It claims nothing of a requirement.

**The README's five W7 rows:**
- **Row 3 claims too much (D3):** "varje genväg som granskningarna hittat är stängd och prövad".
  - `0077` says of the mission review's M6, Budet's box thrown through the belt: "watched, not closed". It is won with two stars in 4 of 6 flights (`0077`, the latest addendum's "What was not fixed").
  - Besides, seven rows of `0077`'s first shortcut table are still "not flown: reasoned about only" (an eighth, Bärgning's, is closed by the latest addendum). Whether the reviews found them or the builder listed them, nothing is claimed of them.
  - The rest of the row holds: the scripted pilots win with three stars, and the chaos run finds no mission that locks (run by me).
- **Row 1 names "kontrollpunkter"** and events "med … åtgärder" with no reservation. FX_R10.09 (whether the mission's state goes back at a checkpoint, `0067` question 2) and FX_R10.04 (the music action) are `pågår`. `omfang.md` gives both reservations; the README does not (note 8).
- **Rows 2, 4 and 5** claim what the tests named in them show, within the defects of section 1. Row 4 says the person's check is not made.

**`omfang.md`:**
- Its table "What is larger than the wave" agrees with `krav.yaml`: FX_R02.16, FX_R01.11, FX_R09.16, FX_R07.13, FX_R09.01.03, FX_R10.01, FX_R10.04 and FX_R10.09 are all `pågår`.
- It points twice at `grindrapport.md`, which does not exist at `ebfb09e` (note 7).

## 6. The list for the human check, at `ebfb09e`

**Round 3's list is confirmed, with these corrections:**
- **FX_R01.11** is now `pågår` (commit `561a0b4`). It waits for the plan's second check, as round 3's note 2 asked.
- **Added from `spelprov.md` section 11:**
  - the doors, FX_R07.03.06 and FX_R10.04.24 (no shipped level has one);
  - the tether's colours, FX_R07.03.12, beside FX_R04.24 and FX_R06.04.08.
- **Added from this round:** three points for the customer to judge (notes 3, 9 and 10).
- **No W7 requirement has a `manuell:` line** (script over `krav.yaml`), and `spelprov.md` section 15 is "Not signed".

| ID | Status | What the person must judge |
|---|---|---|
| FX_R02.16 | `pågår` | that a beginner gets through the tutorial without help, and that each of the six steps teaches its own moment (the plan's first check) |
| FX_R01.11 | `pågår` | that a person builds a mission with three goals and two events in the window, with the forms alone (the plan's second check) |
| FX_R10.14, FX_R11.11 | `klar` | in the same sitting: nothing had to be written in a file by hand; the forms are found and worked, and a click on an object fills the field |
| FX_R11.16, FX_R11.21, FX_R11.28 | `klar` | the test play's panel can be read while flying, an event is set off by hand, the checkpoint's button is found |
| FX_R11.19 | `klar` | a campaign is put together with the mouse |
| FX_R09.16 | `pågår` | the answer to `0073`'s question 1 ("byggda i den egna editorn"); whether the missions are fair and rise in difficulty |
| FX_R01.09 | `klar` | the game is played alone, against the computer and in a mission, in the window |
| FX_R10.07 | `klar` | how the typing sounds; whether 40 characters a second reads well; and whether a test play in the editor should type texts silently, as it does (note 3) |
| FX_R10.08 | `klar` | that the list, the rings and the dots are seen and understood while flying; and whether a cargo already delivered should keep its ring while the goal waits for the rest (note 9) |
| FX_R16.08 | `klar` | that the map's key is found and the map understood; and whether players 3 and 4 need a map key in the shipped settings (note 10) |
| FX_R10.11, FX_R13.06 | `klar` | the campaign's list, the lock's words, the stars and the star limits can be read; the two branches after Budet are understood |
| FX_R13.05 | `klar` | that a stunt's line is noticed in the heat of a match |
| FX_R04.24, FX_R06.04.08, FX_R07.03.12 | `klar` | how the cargo swings and drags on the tether, and the tether's colours |
| FX_R07.03.06, FX_R10.04.24 | `klar` | how a door reads to a player (no shipped level has one) |
| FX_R08.13 | `klar` | how the camera's move looks (no shipped mission moves it) |

**These should carry `manuell: docs/waves/W7/grindrapport.md`:**
- **FX_R02.16:** it cannot be `klar` without the check.
- **FX_R01.11:** its own sentence is the plan's second check. Now `pågår`, so the line and the signature decide it.
- **FX_R09.16:** once the customer has answered `0073`'s question 1.

That is the same three as round 3 and `spelprov.md` section 11. The rest are done as earlier waves' like requirements were: logic by tests, look by the image review, feel by the gate report naming what was judged.

## Findings

### Obstacle

None. Every requirement that is `klar` has a test that holds a part of it. The one false statement I found is in the README and is graded as a defect (D3), since `0077` itself states the truth and the fix is one line.

### Defect

**D1. FX_R10.07: a text shown again on the display is not held to be typed again.**
- **What.** No test shows the same text twice on the display. `CampaignKit`'s missions show two different texts; `KroktaSkottTest`'s loss tests check only that the text shown begins as expected (`MissionRun.Loss.stood`, `MissionRun.java:325`).
- **Where.** With B4d planted (`GameView.java:264`: a `MissionText` equal to the last is not shown again), all 486 tests of `client-core` pass.
- **Why it matters.** Four shipped missions have repeating text events. With the fault:
  - Krökta skott's `störd` on entering a jamming zone again, and `igen` after a second loss, would stand silent and untyped;
  - the player would get no sign that the event happened again.
  - The board's own rule is that a new showing starts from the first character (`MessageBoardTest.aNewTextStartsOverFromItsFirstCharacter`); round 3's F07b was the same fault on the briefing's board, and is caught there.
- **Missing.** In `MissionBoardTest` or `CampaignKit`, a third event that shows the first text again while it stands, followed by `assertTypedOut`.
- **Beside it (not counted here).** B4b, the text left off while the map is held, is probably caught only by a render test (note 1).
- **By rule 1** FX_R10.07 should be `pågår` until that assertion is there, or the assertion should be added before the gate report is written.

**D2. FX_R10.08: a goal to deliver several cargo is marked for the first only, and no test sees it.**
- **What.** `GoalKindsTest` and Kometen deliver one cargo each. No test reads Bärgning's screen.
- **Where.** With G4b planted (`MissionMarks.java:72`–`:74`), all 486 tests pass.
- **Why it matters.** Bärgning ships a goal to deliver three capsules. Once its optional `oskadda` fails (a capsule below 95 hull), capsules 2 and 3 would have no ring, no dot and no map ring while they are still to be brought in. In a builder's mission with two cargo, it shows at once. The fix round planted the same fault in the branch for destroy and protect (N08k) and claimed "a cargo" as a kind; the branch for deliver has its own loop.
- **Missing.** A second cargo in `GoalKindsTest`'s goal `lämna`, or Bärgning in `ShippedGoalsOnScreenTest`.
- **By rule 1** FX_R10.08 should be `pågår` until then.

**D3. The README's W7 row on the missions says that every shortcut the reviews found is closed and tested.**
- **What.** `README.md`, the third new W7 row: "varje genväg som granskningarna hittat är stängd och prövad".
- **Where.** `0077`, latest addendum, "What was not fixed": "Budet's box through the belt (M6): watched, not closed". Its table says the shortcut wins with two stars in 4 of 6 flights. Seven more rows of the first shortcut table are still "not flown".
- **Why it matters.** Rule 1: the README says nothing works that is not shown.
- **Fix.** Say that the shortcuts found are closed or watched by a test, M6 watched and not closed.

### Note

1. **Faults caught only by tests that cite other requirements** (round 2's note 9 again):
   - B4a, a text dropped while another is typed: caught only by FX_R09.16 and FX_R02.16 tests;
   - G4a, the mission's lines gone while the ship is lost: only by FX_R09.16, FX_R16.04 and FX_R18.09 tests;
   - G4d, the last goals listed instead of the first: only by an FX_R11.21 test;
   - B4b, the text off while the map is held: by no test in `quick`. Probably by the render test of `game-map.png`, which cites FX_R16.08 (not run; `0070` decides "the display stays").

   Each requirement is held for these kinds, but not by its own tests.
2. **A player at a seat that is not its slot** (seat 1 set to `ingen`, a person at seat 2):
   - L4a, progress and lock by seat number: passes;
   - K4b, the map key read by slot: passes.

   The game is right by reading (`GameFlow.java:784`, `GameView.java:320`–`:322`). Every test seats the first person at seat 1.
3. **The editor's test play:**
   - L4j, a test play keeps a win as progress: passes. Nothing holds that a test play keeps none, and the editor offers every shipped mission (`0071` question 9).
   - By reading, a test play types a mission's texts with no sound: the test play's branch (`GameFlow.java:318`–`:333`) never asks `takeTyped`, unlike the match's (`:346`). No note decides it. A question for the customer, not a defect of the game's board.
4. **Format kinds that no shipped file has.** Each passes every test:
   - B4c and L4l: a win with no star gets the lost summary, or is not kept;
   - G4c: a hidden goal that is settled is listed. A goal shown and hidden again is still judged (`Mission.java:841`–`:847`);
   - K4a: a body below 3 px.

   Low weight; each is one assertion if wanted.
5. **FX_R11.12:** the start point when the mission's start cannot be seated is tested for an unknown ship class only. N4 (rounds or equipment the ship cannot carry, which the form lets a builder type) passes. The code is right by reading.
6. **FX_R13.06 and FX_R13.01:**
   - The new `MissionGameTest` test is tagged FX_R13.06, though what it shows is FX_R13.01's count. R136a is caught by another FX_R13.06 test, not by it.
   - FX_R13.01 gained no tag.
   - `0078`'s "top speed" (R13a) and "duels … untouched" (R13b) are true by reading and held by no test.
7. **`omfang.md` points at `grindrapport.md`** (lines 18 and 22), which is still to be written.
8. **README row 1** names checkpoints and event actions without the reservations `omfang.md` gives for FX_R10.09 and FX_R10.04.
9. **`GoalPicture`'s table is the code's table.**
   - `places` (`GoalPicture.java:130`) repeats `MissionMarks.of` switch for switch. It catches a fault planted on one side, but would not see a choice both make alike.
   - One such choice: a delivered cargo keeps its ring while the goal waits for the rest. The simulation only flags it (`Mission.java:423`–`:438`); a crystal taken loses its mark.
   - Neither `0067` nor the table discusses it. For the customer.
10. **Players 3 and 4 have no key for the map** in the shipped settings. `0070` names N and Tab only. For the customer.

## Counts

| | Planted | Caught | Passed |
|---|---|---|---|
| New, aimed at the four requirements' clauses (section 1) | 16 | 4 (3 only by tests of other requirements) | 12 |
| FX_R11.12, FX_R13.06, FX_R13.01 (section 2) | 4 | 1 | 3 |
| The fix round's own faults, a sample (section 3) | 6 | 6 | 0 |
| **All** | **26** | **11** | **15** |

**Of the fifteen that passed:**
- two change the shipped game in ordinary play and are the defects: B4d (D1) and G4b (D2);
- B4b is probably caught in `check` (not run);
- the other twelve are edge kinds, formats no shipped file uses, or claims that are true by reading (notes 2 to 6).

One more form, S1 with two equal branches, was refused by the compiler and is not counted.

## 7. Every fault planted

Each fault was planted alone, compiled, run, and put back with `git checkout -- <file>`; `git status --short` was empty after each. "client-core" means all 486 tests of `:client-core:test`.

| # | Fault | Where | Run | Result |
|---|---|---|---|---|
| B4a | a text that comes while another is typed is dropped | `GameView.java:264` | client-core | caught: `KroktaSkottTest` ×2, `OvningenTest` ("the board says what to do in step 2: > Steg 1 av 6 …") |
| B4b | the text line left off while a map key is held | `GameView.java:859` | client-core | **passed** |
| B4c | a win with no star gets the lost summary | `GameFlow.java:355` | client-core | **passed** |
| B4d | a text shown again is not typed again | `GameView.java:264` | client-core | **passed** |
| G4a | the mission's lines left off while the ship is lost | `GameView.java:817` | client-core | caught: `KroktaSkottTest` ×2 ("the board showed , where it should say …"), `MissionMenusTest.aMissionStartedAgainFromThePauseMenu…` |
| G4b | a goal to deliver marks its first cargo only | `MissionMarks.java:72` | client-core | **passed** |
| G4c | a hidden goal that is settled is listed | `GameView.java:881` | client-core | **passed** |
| G4d | of too many goals, the last are listed | `GameView.java:870` | client-core | caught: `ListsFitTest.aMissionWithMoreGoalsCountersFlagsAndTimersThanThePaneHoldsKeepsItsPanelInsideIt` |
| L4a | progress by seat 1's number, not the first seat that plays | `GameFlow.java:786` | client-core | **passed** |
| L4j | a test play keeps a win as progress | `GameFlow.java:660` | client-core | **passed** |
| L4l | a win with no star is not kept | `GameFlow.java:775` | client-core | **passed** |
| L4p | every `Nästa uppdrag` row leads to the first | `GameFlow.java:561` | client-core | caught: `MissionMenusTest.aWinThatOpensTwoMissionsOffersBoth…` |
| K4a | no floor of 3 px for a body | `MapView.java:136` | client-core | **passed** |
| K4b | the map key read by slot | `GameView.java:322` | client-core | **passed** |
| K4d | a lost own ship drawn and ringed | `MapView.java:152` | client-core | **passed** |
| K4g | only two owners' map keys count in a pane | `GameView.java:606` | client-core | **passed** |
| N4 | the start point judged alone only for an unknown ship class | `Checks.java:155` | `:editor-core:test`, 111 | **passed** |
| R136a | the stars' line from the table's time and fuel | `GameFlow.java:1611` | client-core | caught: `MissionGameTest.aMissionWonShowsTheStarsItEarnedAndWhatTheyWereEarnedWith` |
| R13a | top speed counted after the mission's end | `MatchStats.java:87` | `:session:test`, client-core | **passed** |
| R13b | the count stops for any match that is over | `MatchStats.java:90` | `:session:test`, client-core | **passed** |
| B07l | a lost mission's summary is the won one (as `won() \|\| over()`) | `GameFlow.java:355` | client-core | caught: `CampaignLockTest`, `MissionBoardTest`, `MissionGameTest.aLostMissionsSummaryIsItsOwn…` |
| M11d | only the first opened mission offered | `GameFlow.java:1054` | client-core | caught: `CampaignLockTest`, `MissionMenusTest` |
| Q16a | an orbit round the centre body's place in the file | `MapView.java:118` | client-core | caught: `MapKindsTest` ×3 |
| N08n | a destroyed computer ship still marked | `MissionMarks.java:120` | client-core | caught: `GoalKindsTest` |
| PNp | one step's events listed backwards | `TestPanel.java:66` | client-core | caught: `TestPlayPanelTest`, `CheckpointPlayTest` |
| N8s | a match not made counted as made | `Checks.java:155` | `:editor-core:test`, 111 | caught: `CheckOfModesAndGoalsTest` |
