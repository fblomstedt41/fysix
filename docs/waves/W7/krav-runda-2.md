# W7 gate, the requirements audit, round 2

Auditor: `kravrevisor`, 2026-12-03. Audited at commit `44532e8` (the tip of `w7`), compared with `1fe210e`, where round 1 was made (`krav-oberoende-a.md`, `krav-oberoende-b.md`). The work was done in a worktree of its own. Nothing but this report was written: every planted fault was put back with `git checkout`, and `git status --short` was empty before this file was added.

**Verdict in a line:** no obstacle; every one of round 1's faults that I planted again is caught by the test named (31 of 31); of the ten requirements set back to done, eight are shown and two are partly shown (FX_R10.07, FX_R16.08); of the done requirements the later fixes touched, one is partly shown on the new way into a mission (FX_R10.11); FX_R11.19 and FX_R11.12 are shown; nine defects and twelve notes.

## What was checked, and what was not

- **Run by me, at `44532e8`:**
  - `./gradlew quick`: `BUILD SUCCESSFUL`, `kravCheck: 409 requirements, 221 done, 301 cited by tests`. Several test tasks of that run took their result from the build cache, so I also ran the four modules the wave lives in afresh, results cleared and the build cache off: `format` 89 tests, `sim` 450, `editor-core` 110, `client-core` 427; none failed, none skipped.
  - `./gradlew :client-gdx:renderTest --tests '*EditorLayoutRenderTest*'`: passes; the probe ran in its hidden window and wrote `layout.txt` with eight lines, each "nothing cut".
  - **94 faults planted, one at a time**, each compiled, run against a named test task, and the file put back. All 94 compiled. **63 caught, 31 passed.** Of them:
    - 31 are round 1's faults planted again in my own form: 31 caught, each by the test the fix rounds name.
    - 63 are new, none of them in any earlier table: 32 caught, 31 passed. One of those that passed changes nothing that can be seen (K12e, below).
  - Every new fault was run against all the tests of the module it lives in and of `client-core`: the simulation's against `:sim:test` and `:client-core:test`; the client's against `:client-core:test`; the editor's against `:editor-core:test` and `:client-core:test`. The fifteen faults of the simulation that passed were run again against `:ai:test`, `:lab:test`, `:editor-core:test` and `:session:test`; none was caught there.
  - Never the full `check`; only named test tasks.
- **Read by me:** the text of every requirement below in `docs/krav/krav.yaml`; `git diff 1fe210e..44532e8 -- docs/krav/krav.yaml` (three status lines, no text changed); both round 1 reports; the dated addenda of `docs/adr/0067`, `0070`, `0071`, `0073`; `0074` and `0078` whole; `docs/waves/W7/krav-kampanj.md`; the tests named in the tables below and the code they rest on (`Mission`, `Feats`, `Resets`, `MissionChecks`, `MissionEditor`, `Checks`, `CampaignEdits`, `CampaignTool`, `TestPanel`, `MapView`, `MissionMarks`, `MessageBoard`, `Stars`, `CampaignList`, `FlightFiles`, `PropertyPanel`, and the parts of `GameFlow`, `GameMatch`, `EditorModel`, `MissionRows`, `Progress`, `SettingsEditor`, `DuelRecording` that the fixes touched); every line of `git diff 1fe210e..44532e8` that adds or removes a `@Krav`; `README.md` "Det här fungerar"; the W7 rows of `docs/material.md`; the plan's section on W7.
- **Checked by a script:** that every test a document names exists under that name at `44532e8` (`docs/adr/0067`, `0068`, `0070`–`0076`, `0078`, `docs/material.md`, `docs/arkitektur/granssnitt.md`, `moduler.md`); that no test cites a requirement that is `planerad` or `struken`; which done requirements are cited only by tests that `quick` does not run.
- **Not checked:** `./gradlew check` as a whole, `slowTest`, the lab, the soak; the window; any sound; how anything looks (I looked at no image); the missions' design and their scripts (another builder is changing them, and `banor.md` is the review of them); the tables of planted faults in `0075` and `0076`; the 43 faults of `0074`'s table one by one (I planted my own instead); the requirements round 1 judged shown and no later fix touched.
- **Assumed, not seen:** that the three faults whose effect I describe from the code and did not watch in a game behave as I say (P07a: the briefing's screen then shows the summary still on the board; MMa: the mission offered can then be started, since `GameFlow` starts a mission from its briefing without asking for its lock; note 8's ship class). Each passed every test, which is what the finding rests on.

## 1. The ten requirements set back to done after round 1

"Passed" means the fault passed every test it was run against; "caught" names the test that failed.

| ID | Verdict | Evidence | New faults planted, and the result |
|---|---|---|---|
| FX_R10.07 a board typed character by character with sound; a briefing before, a summary after | **partly shown** (D1) | The board: `MessageBoardTest.java:13`, `:30`. The briefing typed with `TYPE` sounds: `MissionGameTest.java:135`. The mission's text on the display: `:192`. The summary of a win and of a loss, typed, heard, then silent: `:317`, `:323`. Not shown: the briefing's text for any mission but the first of the game's list, or on the way to a mission from the results | P07a the next mission's briefing is not put on the board after a win: **passed**. P07b the briefing is always the first mission's: **passed**. P07k a later text of the mission does not replace the first on the display: caught (`OvningenTest`, `MissionMenusTest.java:262`) |
| FX_R16.08 a map of the whole level with bodies, orbits, goals and the own position | **partly shown** (D2) | The frame, a still body, the moon's orbit, player 1's ring: `MapViewTest.theMapShowsTheWholeLevel…`. The ring where the ship is now, the moon where it is now: `theMapsOwnPositionFollowsTheShip…`. Goals ringed, the hidden one not: `inAMissionTheMapRingsTheGoalsStillToReach`. Not shown: the walls; a goal reached losing its ring; the own position in another pane than player 1's | M16a a goal reached is still ringed: **passed**. M16b every pane rings player 1 as its own: **passed**. M16c the orbit is not drawn round its planet: caught (`theMapShowsTheWholeLevel…`). M16e the walls are left off the map: **passed** |
| FX_R11.16 the test play shows time, fuel, top speed and damage | **shown** (note 1) | A mission's four numbers against the flight: `TestPlayPanelTest.java:310`. The mission's own time and fuel after its end: `:375`. A level alone: `:401` | TPc any ship's damage counted as the player's: **passed**. TPg a hit the shield takes whole is not counted: **passed**. TPj a mission's damage is the panel's own count, not the mission's: **passed** |
| FX_R10.12 names, renames followed, a warning at removal | **shown** (D7) | Renames in goals and triggers: `MissionDocumentTest.java:225`; in conditions and actions: `:338`; the mission's own names: `:250`, `:362`. The warning: `EditorMissionTest.java:201`, `:310`. The check: `MissionDocumentTest.java:410` | R12a renaming one of several names a field holds drops the others: **passed**. R12c the warning looks at the first object removed only: **passed**. R12n an object's rename also renames the mission's own names: caught (`MissionDocumentTest.java:225`, `:338`) |
| FX_R11.21 the panel: events in order, the counters' values, the goals' state, an event by hand | **shown** (note 2) | `TestPlayPanelTest.java:136`, `:184`; `MissionByHandTest`; `CheckpointPlayTest.java:368` | PNa a hidden goal is always shown as pending: **passed**. PNp events of one step listed backwards: caught, by `CheckpointPlayTest.java:126`, which cites FX_R11.28 |
| FX_R10.04.08 the trigger "a counter reaches a value" | **shown**, for a counter counted up (D4) | `MissionEventTest.java:216`, `:231` | S08a set off whenever the counter is at least the value: caught, by `MissionByHandTest` only, which does not cite it. S08b no word of a counter that comes down to the value: **passed**. S08c no word of a counter set to the value: **passed** |
| FX_R10.04.10 the trigger "the player lands" | **shown**, on a pad (D5) | `MissionEventTest.java:273`, `:308` | S10a a landing on a body or a loose object is not counted: **passed**. S10b only the first landing of the match: **passed** |
| FX_R10.04.11 the trigger "the player is destroyed" | **shown** (D5) | `MissionEventTest.java:296`, `:354` | S11a only the first loss of the match: **passed**. S11b only a loss against a wall: passed the simulation's tests; caught by `OvningenTest.aShipLostInAStepComesBackAtThatStep…`, which cites FX_R02.16 |
| FX_R10.04.14 the condition "a counter compared with a value" | **shown**, for `>=` and `=` (D6) | `MissionEventTest.java:475`, `:496` | S14a `<` turned round: caught, by `theTimeBeforeOrAfterALimitHolds` (FX_R10.04.18), which shares the code. S14b `!=` as `=`: **passed**. S14c `>` as `>=`: **passed**. S14d `<=` as `<`: **passed** |
| FX_R10.05 named counters, flags and timers that events read and change | **shown** (note 3) | `MissionActionTest.java:338`, `:369`, `:512`; `MissionEventTest.java:92`, `:216`, `:231`, `:496`, `:534`; `MissionMatchTest.java:193` | S05a the flag action writes the first flag: caught, by `everyConditionMustHoldAndASpentEventWaitsNoMore` (FX_R10.04). S05b a running timer is not started again: **passed**. S05c a timer started again rings at once: **passed** |

### Round 1's faults, planted again

Thirty-one of the faults the fix rounds say are now caught, planted in my own form from the reports' words, each run against the test the addendum names. **All 31 are caught by that test.**

| Round 1 | Fault | Caught by |
|---|---|---|
| a, H1 | a later star may ask less fuel; a negative damage limit read | `MissionFormatTest.aStarAsksNoLessThanTheOneBeforeItAndNoLimitIsNegative`, each |
| a, D4 | fuel taken on counts back | `MissionStarsTest.fuelTakenOnAtAPadDoesNotCountBackAndHoldsTheStarBackAllTheSame` |
| a, D4 | damage forgotten at a new life | `MissionStarsTest.damageIsCountedInEveryLifeAndHoldsTheStarBackInTheLifeThatWins` |
| a, D5 | a better win's stars not written | `CampaignGameTest.aBetterWinRaisesTheStars…`, `ProgressTest.eachPlayerKeepsTheBestStars…` |
| a, D2 | the summary whole at once | both summary tests of `MissionGameTest` |
| a, D2 | no summary after a loss | `MissionGameTest.aLostMissionsSummaryIsItsOwnAndIsTypedOutTheSameWay` |
| a, D3 | the own ring stays at the start point; bodies in orbit left off | `MapViewTest.theMapsOwnPositionFollowsTheShipAndABodyInOrbitIsWhereItIsNow`, each |
| a, N1 | any pass is a sling; a lap outside the range; a computer ship's stunt gives player 1 points | `AerobaticsTest.aPassThroughTheNearZone…`, `…goingRoundABodyOutsideItsRangeIsNoLap`, `AerobaticsGameTest.aComputerShipsStuntGivesNoOnePoints` |
| a, D1 b | the tutorial's ship without its brake | five tests of `OvningenTest` |
| b, 4 | any ship landing; any ship destroyed | `MissionEventTest.aComputerShipLanding…`, `…aComputerShipDestroyed…` |
| b, 5 | any counter reaching the value; a condition reads the first counter; a timer tells of the first timer | `MissionEventTest.ofTwoCountersAnEventWaits…`, `…ofTwoCountersAConditionReads…`, `…ofTwoTimers…` |
| b, note 3 | "set" adds | `MissionActionTest.aCounterSetTakesTheValueWhateverItHeldAndOnlyTheCounterNamed` |
| b, 7 | three rules of the check dropped: Reach without a place, a flag's value other than 0 or 1, a timer of 0 s | `MissionFormatTest.eachRuleOfTheCheckOfAMissionsPartsRefusesItsOwnCaseAndNamesTheField`, each |
| b, 1 | the top speed 100 too high; a level's fuel always 0 | `TestPlayPanelTest` (`:310` and `:401`; `:401`) |
| b, 2 | conditions not renamed | `MissionDocumentTest.java:338`, `:362` |
| b, 2 | the warning at removal looks at goals and triggers only | `EditorMissionTest.anObjectOnlyAConditionOrAnActionNamesIsWarnedOfWhenRemoved` |
| b, 3 | every counter shows the first counter's value | `TestPlayPanelTest.java:136` |
| b, 6 | the check without the simulation's check of the mission | `MissionDocumentTest.theCheckListsACheckpointInAWallWhichOnlyTheSimulationJudges`, and two tests of `CheckOfModesAndGoalsTest` |
| b, note 6 | the log stops at its first eight | `TestPlayPanelTest.thePanelListsTheLatestEightEventsSetOff` |
| b, note 5 | a play that saves none forgets the checkpoint; the refusal compares the step only | `CheckpointPlayTest.java:237`, `:217` |

**Round 1b's note 8, the seven tags removed:** none came back. Checked at each test: FX_R10.07 is off `EditorMissionTest.java:478`; FX_R10.10 off `TestPlayPanelTest.java:375`; FX_R07.03.06, FX_R07.03.12 and FX_R07.15 off `FormatsTest.java:303`; FX_R04.24 off `FormatsTest.java:852`; FX_R11.12 off `MissionDocumentTest.java:410`.

## 2. Requirements whose status differs between `1fe210e` and `44532e8`

The diff of `krav.yaml` has three lines and no other: FX_R02.16 `klar` to `pågår`, FX_R11.12 `pågår` to `klar`, FX_R11.19 `planerad` to `klar`. The ten of section 1 went to `pågår` and back, so they do not show in the diff. No requirement's text changed.

| ID | Verdict | Evidence | Faults planted, and the result |
|---|---|---|---|
| FX_R11.19 campaigns put together in the editor: order, unlocking, texts | **shown**, as the window's logic (notes 7, 12) | Order, unlocking and texts through `EditorSession`, saved and read back: `EditorCampaignTest.java:155`; opened again, a mission removed, undone: `:295`; the button's own mission removed: `:370`; the shipped campaign whole in the tool: `:623`. The document and the check: `CampaignDocumentTest`, `CampaignCheckTest`. In the window as laid out: `EditorLayoutRenderTest` | C19a a mission moved loses what opens it: caught (seven tests). C19u a new name empties the description: caught (`CampaignDocumentTest.java:179`, `:251`, `EditorCampaignTest.java:574`). C19v a mission added goes first: caught. C19w removing a mission takes it out of what opens the others: caught. C19m the row's value names every other mission, not those chosen: **passed**. Layout: La, Lb, Lc, all caught (below) |
| FX_R11.12 the editor checks the level and lists errors of five kinds | **shown** (note 8) | A start point in a wall, in a body, pulled too hard, in a level for every mode and for a mission level with a mission whole, unfinished, and naming what the level lacks: `CheckOfModesAndGoalsTest.java:187`. Goals that name what the level lacks: `:217`. Each mode without what it needs: `:59`. A zone wholly in walls: `CheckTest.java:192`. In the window: `EditorCheckListTest.java:39` | K12b a mission level alone is not judged for the pull: caught (`:187`). K12l the mission's match is made with a bare Fighter: caught, by the simulation's own guard through seven tests. K12d a zone judged against the level's first wall only: caught (`CheckTest.java:192`). K12e the editor's own rule for a level without a start point removed: **passed**, and changes nothing: the format's check says the same words (`LevelChecks.java:293`). Round 1's "check without the simulation's check": caught |
| FX_R02.16 the tutorial (now `pågår`) | **in progress is right** | The six steps, the brake: `OvningenTest` | the ship without its brake: caught, five tests |

**The level check was changed after `krav-kampanj.md` judged it** (`f31cb4f`: a mission level's start point judged without a whole mission). I judged it again from the code and my own faults, not from that report. Its finding 1 no longer holds: the start point is judged in every mode and in each state of the mission, and a fault in either branch is caught (K12b; the builder's R1, R2 and P7 I did not plant again). Its finding 2 has its assertions now (`CampaignDocumentTest.java:115`, and in `EditorCampaignTest.java:155` "one of the two turned off leaves the other on"). For its finding 3 `0074` names `EditorCheckListTest.java:39`, which I read in part and did not attack.

**FX_R11.19 and the render-tagged test.** `EditorLayoutRenderTest` runs in `check` (`client-gdx/build.gradle.kts:77`), not in `quick`, so the hook does not run it.

- **It bites.** Three layout faults in `PropertyPanel`, each caught by it: La, the lines of boxes 40 pixels wider than the panel (3 366 widgets reported cut, the first `campaignPage.file: a widget ends 427.0 of 383.0`); Lb, a box wider than the panel not cut (3 292); Lc, a text shown not broken onto lines (202). The probe's page of a body's properties and the mission page are measured by the same test.
- **Is it a sound basis for `klar`?** As one leg of two, yes. FX_R11.19 is cited by 27 tests that `quick` runs and by this one; what the 27 show is the page's logic, and what this one adds is that every box stands inside the panel in the window. `klar` does not rest on it alone. What follows from the tag: a commit can break the panel's layout and pass the hook, and the requirement stays `klar` until someone runs `check`. So the gate report should name a `check` run at the gate's commit; I ran only this test class.
- **What neither leg shows:** a person working the page with a mouse (section 7).

## 3. Done requirements whose tests or code the later fixes touched

| ID | Verdict | Evidence | Faults planted, and the result |
|---|---|---|---|
| FX_R13.05 points and recognition for five stunts; the landing on a moving body after `ad7badc` | **shown** (D8) | One stunt for a ship that hops on a moving body: `AerobaticsTest.java:248`. The first landing: `:220` | A13b a landing is never a stunt again once made, though the ship leaves: **passed**. A13c a ship lost and back has still landed: **passed**. A13d landed on one body is landed on all: **passed** |
| FX_R07.15 anchored, and put back (FX_R07.13 is `pågår`) | **shown** (note 4) | No put-back while a body lies over the place: `ResetTest.java:265` | R07d the object's own size not counted: caught (`:265`). R07a only where the body is now, not where it is after the step: **passed**. R07c only the level's first body looked at: **passed** |
| FX_R13.09 a profile's keys (an old profile gets the new keys) | **shown** (note 5) | `ProfilesTest.java:148` | P13a only player 1 gets the missing keys: caught, by `GameSessionTest.aSettingsFileFromBeforeTheBombGetsTheBombsShippedKey` (FX_R02.05), not by the profile's test. P13b a key someone has is given all the same to a later player: **passed** |
| FX_R10.11 a campaign, a mission opened by one or more, progress saved | **partly shown** on the results' way to a mission (D3) | The list beside the rows: `SetupFitTest.java:76`, `:168`, `:215`. The results' rows: `MissionMenusTest.java:417`, `:486`. Wins counted of missions there are: `:525`, `ProgressTest` | CLa the count of missions below one too many: caught (`SetupFitTest.java:168`). MMb wins counted whatever the mission: caught (`MissionMenusTest.java:525`, `ProgressTest`). MMa a mission that still waits for another win is offered after this win: **passed** |
| FX_R13.06 stars given, shown in the campaign; the limits shown | **shown** | `StarLimitsTest.java:40`, `:101`, `:220`, `:255`; `StarsTest`; `MissionGameTest.java:339` | STa a measure rounded to the nearest: caught (three tests, `MissionGameTest.java:339` among them). STb the fuel written with the time's decimals: caught (`MissionGameTest.java:339`). STc the next star is always the last: caught. STd the setup shows the first mission's limits: caught. STe a star's damage limit not shown: caught |
| FX_R11.28 a test play from a checkpoint; the button and its clearing | **shown** (note 6) | `CheckpointPlayTest.java:289`, `:328`, `:368` | CPb a new mission in place of one taken away keeps the checkpoint: caught (`:328`). CPc the button's time rounded to whole seconds: caught (`:368`). CPa opening a campaign lets the level's checkpoint go: **passed** |
| FX_R18.09 a match recorded and played back (FX_R18.23 beside it); recordings named by mode, a path with spaces | **shown**, for what was touched | `MatchFilesTest.java:50`; `MissionMenusTest.java:571`; `GameDataTest.java:67` | RECa the waves saved as a duel: caught. RECc a race first to the finish saved as a duel: caught. RECb a path's spaces lost on playback: caught (both tests) |

**The test that changed its words.** `MissionGameTest.aMissionWonShowsTheStarsItEarnedAndWhatTheyWereEarnedWith` (FX_R13.06) asks for `tid 1.1 s` where it asked for `tid 1 s`. It follows a decision that is written down (`0078`: a measure is written with the decimals of the mission's limits and rounded up) and the test is not weaker: two of my faults in that rule are caught by this very test (STa, STb). The mission's third star asks for half a second, so the time has a decimal; a mission won by an event at one second is over a step later. No finding.

**FX_R18.20** ("commands recorded with the controls") is `pågår` and no test of this range cites it; the recordings of this range are FX_R18.09's and FX_R18.23's.

## 4. FX_R09.16 (`pågår`)

In progress is right. I did not audit the missions.

- **What is tested now:**
  - a tutorial and at least ten missions after it in the one shipped campaign, each opened by the one before (`ShippedMissionsTest.java:122`; the ten at its line 131);
  - every mission file has a scripted pilot that wins it with a star or more (`:51`);
  - every mission file and its level opens in the editor's document, the editor's check with the mission lists nothing, and what the document saves is the file byte for byte (`:86`). This goes through `LevelDocument` of `editor-core`, not through the window's logic;
  - one shipped mission, Slungan, is opened through `EditorSession`, checked and test played for a second (`EditorMissionTest.java:392`);
  - the shipped campaign opens whole in the campaign tool (`EditorCampaignTest.java:623`) and is saved back equal (`CampaignDocumentTest.java:251`).
- **"Byggda i den egna editorn" is not tested, and cannot be.** What the tests show is that the editor can hold and write each file exactly, so nothing in a shipped mission is beyond the editor. That the files were made in the editor they do not show, and `0073` says they were not: the builder wrote them. Whether that counts is `0073`'s question 1 (`spelprov.md` 73.1), which the customer has not answered.
- **For it to be `klar`, all of this would have to be true:**
  1. the customer has answered question 1, written in as `docs/adr/0009` asks: either "saved in the editor's form" is accepted, or a person builds or re-saves each in the window, with a `manuell:` line to where that is signed;
  2. the missions are settled: `banor.md` won five by shortcuts, and they are being changed now; the scripts and the tests of the missions pass on the files that ship;
  3. the long chaos run (`slowTest`) has been run on those files, which I did not do;
  4. the tutorial's own requirement, FX_R02.16, is a separate matter and stays with the human check.
- **No document claims more than is shown.** `README.md` has no row for W7. `docs/material.md` says of each file "skriven för projektet i uppdragsformatet, sparad som editorn skriver den", which is what `ShippedMissionsTest.java:86` shows. `0073`, `0075` and `0076` each say that FX_R09.16 stays in progress and why.

## 5. The tags added since `1fe210e`

135 lines add a `@Krav` and six take one away. Every requirement cited is `klar` or `pågår`; **none is `planerad`**, here or anywhere in the tree. Of the tests behind them I read those of sections 1 to 3 in full and the rest by their names and first lines.

- **No tag in advance, and none on a test that shows nothing of its requirement,** with one that stretches: FX_R07.03.06 ("föremålet dörr … vägg som öppnas och stängs av händelser; egenskaper: tillstånd, fart") on `DoorChevronTest.java:44`, which shows which way the mark of a moving door points. That is how a door's state is drawn, not the door. It is harmless: the requirement has the tests that play a door.
- FX_R09.16 is on the design tests of the seven new missions, as round 1's note N3 said of the first four: a part in the widest sense, harmless while it is in progress.
- `CampaignCheckTest`'s ten tests carry FX_R11.19 for the check of a campaign, which none of "ordning, upplåsning och texter" is by itself; `krav-kampanj.md` finding 8 said so, and the verdict above does not lean on them.
- Round 1b's seven removed tags have not come back (section 1).

## 6. Claims in documents

- **`README.md`** "Det här fungerar" has no row for W7 and is unchanged since `1fe210e`: it claims nothing of this wave.
- **Every test a document names exists** under that name at `44532e8`. The script's hits were three that the text itself gives as former names (`0070` line 241, `0071` line 285) and helper classes.
- **Read against the tests they name, and true:** `0070`'s lines on the board, the map and the stars under "What the tests show", and its addenda on the audit, the moving landing and the lists; `0071`'s two addenda on the audit and the checkpoint's button; `0073`'s addendum; `0074`'s addenda on the page's fit and the reviews; `0078` whole. Where `0078` says what a test asserts, it says no more than it asserts: of `afterAWonMissionTheResultsOfferTheMissionItOpenedAndToFlyItAgain` it says the test goes "on to the briefing of the mission it opened", and the test reads that screen's title (which is why P07a passes; D1).
- **One stale sentence** (D9): `0070` line 100.
- **`docs/material.md`** and **`docs/arkitektur/granssnitt.md`**: the rows added since round 1 describe files and interfaces and claim no proof beyond "sparad som editorn skriver den", which is tested.

## 7. What rests on a person

No one has played or built anything of W7 in the window, and no one has heard it. The plan's human check for W7 is "En nybörjare klarar övningsuppdraget utan hjälp. Bygg ett eget uppdrag med tre mål och två händelser."

**Done on tests alone, with a part of the text that only a person can judge.** For the gate report to name:

| ID | What the tests show | What is a person's |
|---|---|---|
| FX_R01.09 | each mode and each mission flown through `GameSession` by a script | that the game can be played so in the window |
| FX_R01.11, FX_R10.14 | every part of the format made in the forms, through `EditorSession` | that a person builds a mission in the window: the plan's second human check |
| FX_R11.11 | the forms' rows, the lists, a click that fills a field | that the forms can be found and worked |
| FX_R11.16, FX_R11.21, FX_R11.28 | the panel's lines and numbers; the button's label | that the panel can be read during a test play, and the button found |
| FX_R11.19 | the page's rows; no widget cut in the window | putting a campaign together with a mouse |
| FX_R10.07 | a `TYPE` sound asked for as each character comes | how it sounds, and whether the typing reads well |
| FX_R10.08, FX_R16.08 | shapes at the right places in the draw list | that the marks and the map are seen and understood |
| FX_R13.05 | a line with the stunt's name and points on the display | "synligt erkännande": that it is seen in the heat of a match |
| FX_R13.06, FX_R10.11 | the lines of the campaign, the stars and the limits, where they land by the font's numbers | that they can be read; `game-campaign.png` waits for the image review |
| FX_R04.24, FX_R06.04.08 | the tether's physics | how the cargo "svänger och drar" feels |
| FX_R08.13 | the camera's place and time | how the move looks |

**Which should get a `manuell:` line pointing at the W7 gate report:**

- **FX_R02.16** (`pågår`, no `manuell:`): "lära ut" is the plan's first human check. It cannot become `klar` without it.
- **FX_R01.11** (`klar`): the plan's second human check is this requirement's own sentence. By `CLAUDE.md` rule 1, what waits for a signature is `pågår`; either the line is added and the status follows, or the customer says that the forms' logic is enough. Round 1b's note 7 said the same and nothing was changed for it.
- **FX_R09.16** (`pågår`): for "byggda i den egna editorn", once the customer has answered question 1.

The others of the table are done as the earlier waves' like requirements were (logic by tests, the look by the image review); for them it is enough that the gate report's human check names them.

## Findings

### Obstacle

None. No requirement that is `klar` has a proof that does not hold at all, and I found no statement in a document that is false of the code and tests at `44532e8`.

### Defect

**D1. FX_R10.07: the briefing's text is asserted for one mission and on one way in.**
- *What.* `MissionGameTest.java:135` reads the briefing typed out for Provuppdraget, the first mission of the tests' game, started from the setup. No other test reads a briefing's text: `MissionMenusTest.java:441` and `:500` read the screen's title only.
- *Where.* With `GameFlow.java:519` showing the first mission's briefing whatever mission is chosen (P07b), and with `GameFlow.java:564` not putting the next mission's briefing on the board after a win (P07a), all 427 tests of `client-core` pass. By the code, P07a leaves the summary of the mission just won on the screen titled "Genomgång" (read, not run in a game).
- *Why it matters.* "En genomgång före uppdraget" is one of the text's three places, and the way from a win to the next mission is how a campaign is played. Round 1 found the summary shown less than claimed; this is the briefing's like.
- *Missing.* The briefing's first characters and its whole text asserted at `MissionMenusTest.java:441`, for a mission that is not the first and is reached from the results.

**D2. FX_R16.08, and FX_R10.08 with it: the walls, a goal reached, and a second player's own position.**
- *What and where.* Three faults pass all of `client-core`: the walls left off the map (M16e, `MapView.java`, the loop over the walls); a goal that is reached still ringed (M16a, `MissionMarks.java:47`, which the world's marks and the radar's use too); every pane ringing player 1 as its own (M16b, `MapView.java`, `own`).
- *Why it matters.* "Hela banan" on a level of caves is its walls, and `MapViewTest` asserts the field's frame and the bodies only. `inAMissionTheMapRingsTheGoalsStillToReach` looks at the first frame, when no goal is settled, so "still to reach" is in its name and not in its assertions; the same line decides FX_R10.08's "aktuella mål … med markering i världen och på radarn". Round 1b took a settled goal to be covered by that test; planted alone, it is not. The own position is asserted in player 1's pane.
- *Missing.* A wall's outline on the map; a goal's ring gone from the map, the world and the radar once the goal is reached; the ring of player 2 in player 2's pane, and no other.

**D3. FX_R10.11: the lock is not shown on the results' way into a mission.**
- *What.* `0078` gave the results a row "Nästa uppdrag" for each mission the win opens, and says "a mission that still waits for another win is not offered". No test has such a mission: in `MissionMenusTest.java:486` each mission offered is opened by the mission won alone.
- *Where.* `GameFlow.afterResults`, the condition `progress.stillToWin(…).isEmpty()`. Without it (MMa) all 427 tests pass. The row leads to the mission's briefing, and a mission is started from its briefing without its lock being asked for (`GameFlow.java:528`; the lock is asked for at the setup's start row, `:507`). So that condition is the lock on this way in (read, not run in a game).
- *Why it matters.* "Låses upp av ett eller flera andra" was shown for the setup, the only way into a mission when round 1 judged it. There are two ways now, and on the new one a mission opened by two could be flown after one win with every test passing.
- *Missing.* A campaign where a third mission waits for the first and the second: after the first is won, no row for the third.

**D4. FX_R10.04.08: a counter is shown to reach a value only by being counted up.**
- `Mission.java:1150`: with no signal when the counter comes down to the value (S08b), and with none when it is set to it (S08c), every test of `sim`, `client-core`, `ai`, `lab`, `editor-core` and `session` passes. In every test the counter goes up by one. A counter counted down to nought is an ordinary use.
- The one fault of mine in this trigger that was caught (S08a) was caught by `MissionByHandTest`, which does not cite the requirement.
- The text is shown as it reads; I would not set it back. *Missing:* a counter added to with a negative number, and one set, each setting off the event that waits for the value.

**D5. FX_R10.04.10 and FX_R10.04.11: where the player lands, and the second time.**
- A trigger that counts only a landing on a wall or a pad (S10a, `Mission.java:899`) passes everything: the player lands on a pad in both tests. Landing on a planet or a moon is what this game's landings are.
- A trigger set off by the first landing of the match only (S10b), and by the first loss only (S11a), pass everything: no test lands or is lost twice with an event that is to happen every time. "Varje gång" is FX_R10.04's, which is `pågår`; say there that these two are what it lacks.
- The texts are shown as they read; I would not set them back. *Missing:* the player landing on a body with the event set off; two landings and two losses with a repeating event counted twice.

**D6. FX_R10.04.14: three of the six comparisons are never played.**
- `0067` line 69 decides six: `<`, `<=`, `=`, `!=`, `>=`, `>`, and the form offers them. The counter's tests use `>=` and `=`; the time condition's test uses `<` and `>=` and shares the code. `!=` taken as `=`, `>` as `>=`, and `<=` as `<` each pass everything (S14b, S14c, S14d, `Mission.java:1074`).
- I would not set it back. *Missing:* a row for each comparison, at a value where it differs from its neighbour.

**D7. FX_R10.12: a rename in a field of several names, and several objects removed at once.**
- `MissionEditor.java` `renamedIn`: with the other names of a list dropped when one of them is renamed (R12a), all of `editor-core` and `client-core` pass. Every list a test renames in holds one name. A goal to destroy or protect three objects is the ordinary case.
- `EditorModel.warnMissionNames`: with only the first object of those removed looked at (R12c), everything passes. The check's list still names what is missing; it is the word at once that is not shown.
- The text's clauses are each shown; I would not set it back. *Missing:* a goal of two objects, one renamed, both read back; two objects deleted together, the second named by the mission, and the warning naming it.

**D8. FX_R13.05: "until the ship has left" is in the test's name, and the test never leaves.**
- `0070`'s addendum decides that a landing on a moving body "can be told of again when the ship has been out of the body's near zone … or has been destroyed and come back". `AerobaticsTest.aShipHoppingOnAMovingBodyHasLandedOnItOnceUntilItHasLeftTheBody` shows the first half: one stunt for many touch-downs.
- With the landing never forgotten when the ship leaves (A13b), not forgotten when the ship is lost (A13c), and kept as one for all bodies (A13d), everything passes. With any of them a second landing on the comet, after a flight away from it, earns nothing for the rest of the match.
- The addendum's own words about the test are exact; it is the test's name that says more than it asserts (`CLAUDE.md`: a test is named after the behaviour it shows). *Missing:* the ship leaves the near zone, lands again, and has two stunts; or the name changed.

**D9. `docs/adr/0070` line 100 is stale.** Under "What the tests show of campaigns" it says "the shipped campaign is shown under the briefing with its stars". The campaign `CampaignGameTest` plays is the test campaign since `0073`, and it reads the lines beside the setup's rows (`CampaignGameTest.java:80`), as the same note's addendum says at line 315. Round 1 found three stale places in this note and they were corrected in place; this one was left. Graded a Defect, not an Obstacle, since the note itself gives the truth further down.

### Note

1. **FX_R11.16.** Three faults in the panel's own count of damage pass: another ship's damage counted (TPc), a hit the shield takes whole not counted (TPg), and a mission's damage taken from that count and not from the mission (TPj). The first two need a level test play with a second ship or a weak hit, which the test does not have. The third makes `aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy` say more than it asserts for the damage: its blast comes before the mission's end, where the two counts are equal.
2. **FX_R11.21.** A hidden goal always shown as pending passes (PNa): no hidden goal is settled in a test. That the events of one step are listed in their order is held by a test of FX_R11.28 (`CheckpointPlayTest.java:126`), not by the panel's own.
3. **FX_R10.05.** What starting a timer that is running does is neither decided in `0067` nor tested: left running (S05b) and ringing at once (S05c) both pass.
4. **FX_R07.15.** The put-back looks at where each body is now and where it is after the step (`Resets.java`, `clear`); looking at now only (R07a) passes, and so does looking at the first body only (R07c): the test has one body, which is leaving.
5. **FX_R13.09.** "A key someone has is not given twice" is asserted for player 1 (`ProfilesTest.java:148`); given all the same to a later player (P13b), it passes. That a profile seated as player 2 gets its missing keys is held by a test of the settings file (FX_R02.05), not of a profile.
6. **FX_R11.28.** `0071` says opening a campaign leaves the level's checkpoint; letting it go there (CPa) passes.
7. **FX_R11.19.** The value of the row "Öppnas av" naming every other mission and not those chosen (C19m) passes: the tests read the boxes, which is what the window draws.
8. **FX_R11.12.** K12e is an equivalent fault, as the builder's M6 was: the format's check lists a level without a start point with the same words, as long as the format has no earlier problem with the level. Read, not run: when a mission names a ship class the check cannot seat (`Checks.java:148` asks for the Fighter), the mission's match is not made and `whole` stays true, so the level's start point is judged by nothing until that error is mended; an error is listed meanwhile, so the builder is never told "Inga fel".
9. **Faults caught only by tests that do not cite the requirement:** S08a (`MissionByHandTest`), S11b (`OvningenTest`), S14a (the time condition's test), S05a (FX_R10.04's test), PNp (FX_R11.28's test), P13a (FX_R02.05's test). The behaviour is held; the matrix does not say by what.
10. **The tags** (section 5): one that stretches, `DoorChevronTest` for FX_R07.03.06.
11. **Outside the wave, seen in passing:** two done requirements are cited only by tests `quick` does not run: FX_R18.06 (W0, one render test) and FX_R18.17 (W4, one test tagged `perf`).
12. **FX_R11.19's render test** holds only as of the last `check`; the gate report should name the run (section 2).

## Counts

| | Planted | Caught | Passed |
|---|---|---|---|
| Round 1's faults again (31 of the fix rounds' tables) | 31 | 31 | 0 |
| New, the ten of section 1 | 29 | 8 | 21 |
| New, FX_R11.19 and FX_R11.12 (three of them layout faults) | 12 | 10 | 2 |
| New, the requirements of section 3 | 22 | 14 | 8 |
| **All** | **94** | **63** | **31** |

One of the 31 that passed is equivalent (K12e). The other 30 each change what a player or a builder would meet.

## Every new fault planted

Each alone, in a form that compiles, the file put back after. "Wide" is all of `:sim:test` and `:client-core:test` for the simulation's, all of `:client-core:test` for the client's, and `:editor-core:test` with `:client-core:test` for the editor's.

| # | Fault | Where | Result |
|---|---|---|---|
| S08a | the trigger answers when the counter is at least the value | `Mission.answers` | caught: `MissionByHandTest.anEventSetOffByHandHappensWithoutItsTriggerOrConditionsAndIsSpentLikeAnyOther` |
| S08b | a signal only when the counter rises | `Mission.act`, counter | **passed** wide, and `ai`, `lab`, `editor-core`, `session` |
| S08c | no signal when a counter is set | the same | **passed**, the same |
| S10a | only a landing on a wall counts | `Mission.triggered`, landed | **passed**, the same |
| S10b | only the first landing of the match | the same | **passed**, the same |
| S11a | only the first loss of the match | `Mission.triggered`, player destroyed | **passed**, the same |
| S11b | only a loss against a wall | the same | caught in `client-core`: `OvningenTest.aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon` |
| S14a | `<` turned round | `Mission.compare` | caught: `MissionEventTest.theTimeBeforeOrAfterALimitHolds` |
| S14b | `!=` as `=` | the same | **passed** wide, and the four modules |
| S14c | `>` as `>=` | the same | **passed**, the same |
| S14d | `<=` as `<` | the same | **passed**, the same |
| S05a | the flag action writes the first flag | `Mission.act`, flag | caught: `MissionEventTest.everyConditionMustHoldAndASpentEventWaitsNoMore` |
| S05b | a running timer is not started again | `Mission.act`, timer | **passed** wide, and the four modules |
| S05c | a timer started again rings at once | the same | **passed**, the same |
| P07a | the next mission's briefing not put on the board | `GameFlow.java:564` | **passed** wide |
| P07b | the briefing always the first mission's | `GameFlow.java:519` | **passed** wide |
| P07k | a later text does not replace the first | `GameView`, `MissionText` | caught: `OvningenTest.theTutorialIsWonFromTheMenu…`, `MissionMenusTest.java:262` |
| M16a | settled goals still marked | `MissionMarks.of` | **passed** wide |
| M16b | every pane rings player 1 | `MapView.build` | **passed** wide |
| M16c | the orbit not drawn round its parent | the same | caught: `MapViewTest.theMapShowsTheWholeLevelItsBodiesTheirOrbitsAndThePlayersOwnPosition` |
| M16e | the walls left off the map | the same | **passed** wide |
| TPc | any ship's damage counted | `TestPanel.accept` | **passed** wide |
| TPg | a hit the shield takes whole not counted | the same | **passed** wide |
| TPj | a mission's damage the panel's own count | `TestPanel.block` | **passed** wide |
| PNa | a hidden goal always pending | `TestPanel.missionLines` | **passed** wide |
| PNp | the events of one step listed backwards | `TestPanel.accept` | caught: `CheckpointPlayTest.aTestPlayStartsFromTheCheckpointAnEarlierOneSaved…` |
| R12a | renaming one of a list drops the others | `MissionEditor.renamedIn` | **passed** wide |
| R12c | the warning looks at the first removed only | `EditorModel.warnMissionNames` | **passed** wide |
| R12n | an object's rename renames the mission's own names too | `MissionEditor.renamedObject` | caught: `MissionDocumentTest.java:225`, `:338` |
| A13b | the landing never forgotten when the ship leaves | `Feats.follow` | **passed** wide, and the four modules |
| A13c | not forgotten when the ship is lost | `Feats.forget` | **passed**, the same |
| A13d | landed on one body is landed on all | `Feats.step` | **passed**, the same |
| R07a | only where the body is now | `Resets.clear` | **passed**, the same |
| R07c | only the first body | the same | **passed**, the same |
| R07d | the object's own size not counted | the same | caught: `ResetTest.anObjectIsNotPutBackWhileABodyLiesOverItsPlace` |
| P13a | only player 1 gets the missing keys | `SettingsEditor.withMissingKeys` | caught: `GameSessionTest.aSettingsFileFromBeforeTheBombGetsTheBombsShippedKey` |
| P13b | a key someone has is given to a later player | the same | **passed** wide |
| CLa | the count below one too many | `CampaignList.lines` | caught: `SetupFitTest.everyMissionOfACampaignFarLongerThanTheWindowIsSeenByMovingThroughTheList` |
| STa | a measure rounded to the nearest | `Stars.measure` | caught: `StarsTest`, `StarLimitsTest.java:255`, `MissionGameTest.java:339` |
| STb | the fuel with the time's decimals | `GameFlow`, the results' stars line | caught: `MissionGameTest.java:339` |
| STc | the next star always the last | the same | caught: `StarLimitsTest.java:255` |
| STd | the setup shows the first mission's limits | `GameFlow`, the campaign's lines | caught: `StarLimitsTest.java:40`, `:101`, `TextWalkTest` |
| STe | a star's damage limit not shown | `Stars.limits` | caught: seven tests |
| MMa | a mission still locked offered after the win | `GameFlow.afterResults` | **passed** wide |
| MMb | wins counted whatever the mission | `Progress.counted` | caught: `MissionMenusTest.java:525`, `ProgressTest.theWinsAndStarsCountedAreThoseOfTheMissionsAskedFor` |
| CPa | a campaign opened lets the checkpoint go | `CampaignTool.open` | **passed** wide |
| CPb | a new mission in place of one taken away keeps it | `MissionRows` | caught: `CheckpointPlayTest.java:328` |
| CPc | the button's time in whole seconds | `MissionRows` | caught: `CheckpointPlayTest.java:368` |
| RECa | the waves saved as a duel | `FlightFiles.prefix` | caught: `MatchFilesTest.java:50` |
| RECb | a path's spaces lost on playback | `DuelRecording.words` | caught: `GameDataTest.java:67`, `MissionMenusTest.java:571` |
| RECc | a race first to the finish saved as a duel | `FlightFiles.prefix` | caught: `MatchFilesTest.java:50` |
| K12b | a mission level alone not judged for the pull | `Checks.matches` | caught: `CheckOfModesAndGoalsTest.java:187` |
| K12l | the mission's match made with a bare Fighter | `Checks.missionMatches` | caught: seven tests, through the simulation's guard |
| K12d | a zone judged against the first wall only | `Checks.zones` | caught: `CheckTest.aZoneWhollyInsideWallsIsAnError` |
| K12e | the editor's rule for no start point removed | `Checks.modes` | **passed**; equivalent |
| C19a | a mission moved loses what opens it | `CampaignEdits.moved` | caught: seven tests |
| C19m | the row's value names every other mission | `CampaignTool.missionRows` | **passed** wide |
| C19u | a new name empties the description | `CampaignEdits.named` | caught: three tests |
| C19v | a mission added goes first | `CampaignEdits.added` | caught: seventeen tests |
| C19w | removing a mission takes it out of the others | `CampaignEdits.removed` | caught: four tests |
| La | the lines of boxes 40 pixels wider than the panel | `PropertyPanel.rebuild` | caught: `EditorLayoutRenderTest` |
| Lb | a box wider than the panel not cut | `PropertyPanel.lines` | caught: the same |
| Lc | a text shown not broken onto lines | `PropertyPanel.widgets` | caught: the same |
