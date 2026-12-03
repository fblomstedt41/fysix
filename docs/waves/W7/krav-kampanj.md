# W7, campaigns put together in the editor: audit of the requirements set to done

Auditor: `kravrevisor`. 2026-12-03. The four commits `1f2abd4` to `11bf020`, compared against `4dcb271`, in the worktree `agent-a204a26c8ebb9d9ca`. The part set two requirements to `klar`: FX_R11.19 and FX_R11.12.

## Verdicts

| Requirement | Text | Status | Verdict | Findings |
|---|---|---|---|---|
| FX_R11.19 (Bör, W7) | Kampanjer ska sättas ihop i editorn: ordning, upplåsning och texter. | klar | **visat** (shown), with one gap in how sharp the proof of unlocking is | 2 (Brist), 6, 7, 8 (Noteringar) |
| FX_R11.12 (Ska, W5) | Editorn ska kontrollera banan och lista fel: startpunkt i vägg eller kropp, för stark dragning vid start, mål som pekar på föremål eller zoner som saknas, zon som ligger helt i en vägg, läge utan nödvändiga föremål. | klar | **delvis visat** (shown in part): the first two kinds are neither shown nor listed for a level made for missions | 1, 3, 4 (Brister), 5, 8 (Noteringar) |

No Hinder. Three Brister, of which two are on FX_R11.12. My advice on FX_R11.12 is that `klar` does not stand until finding 1 is settled, either by a change of the check with its test or by setting the requirement back to `pågår`.

## What was checked, and how

**Run by me:**

- `./gradlew quick` in the worktree, once: `BUILD SUCCESSFUL in 2s`, `kravCheck: 409 requirements, 220 done, 298 cited by tests`. Every test task was `UP-TO-DATE`, so that run executed no test (finding 9).
- The tests of `format`, `editor-core` and `client-core`, run fresh (results cleared, build cache off) in a copy of the worktree: 88, 105 and 330 tests, none failing.
- Seven faults of my own, none of them in the decision note's table, each planted alone in the copy and the three modules' tests run with results cleared; and one fault of the table (M6) planted again. The table is below.
- Two probes of my own, as tests that only print, in the copy: what the check says of a start point in a wall, in a body and under too strong a pull, in a level made for each mode of `LevelDef.MODES`; and what the window's list says for a level made for missions, built through `EditorSession`.

The copy was `kravrevisor-kampanj-7f3a/copy` in the session's scratchpad. Nothing in the worktree was changed but this file. After the last run the copy's sources were compared with the worktree's and were equal.

**Read by me:** the two requirements in `docs/krav/krav.yaml` (the part changed only their `status:` lines); their rows in `docs/krav/matris.md`; every test that cites them (`EditorCampaignTest`, `CampaignDocumentTest`, `CampaignCheckTest`, `CheckOfModesAndGoalsTest`, `EditorCheckListTest`, `CheckTest`, and the cited tests of `MissionDocumentTest`, `EditorWindowTest`, `EditorDetailTest`); the code they exercise (`CampaignTool`, `CampaignDocument`, `CampaignEdits`, `CampaignProblems`, `Checks`, the changed parts of `EditorModel`, `MissionChecks.references`); `docs/adr/0074`; the other documents the commits changed; `README.md`, "Det här fungerar"; the earlier audits of FX_R11.12 (`docs/waves/W5/krav-editor-core.md` finding 5, `docs/waves/W5/krav-editor-window.md`, `docs/waves/W7/krav-editor.md`).

**Not checked, only assumed:**

- The images. `0074` says `editor-campaign.png` was rendered and that `editor.png` and `editor-mission.png` changed in four places. I rendered nothing and looked at no image.
- The other 42 rows of the planted-fault table in `0074`. I planted one of them again (M6).
- That the real window passes the key 1 on to the campaign tool. `EditorScreen.java:225` hands the session `Input.Keys.toString(keycode)`; I assume that gives `"1"` and did not run it.
- `TextWalkTest` in detail: I read its new walk of the campaign tool, not the mechanism that judges the words.
- `ExtremeNumbersTest` and `PathsAndGroupsTest`, cited for FX_R11.12, were not read through; they are older and not counted below.

## FX_R11.19, clause by clause

| Clause | Shown by | Verdict |
|---|---|---|
| "i editorn" | `EditorCampaignTest` works only through `EditorSession`, the window's logic: the key 1 takes the tool (`EditorCampaignTest.java:159-162`), a campaign is made with the page's button (`:165-171`), missions are added from a list of the files there are (`:174-197`), the campaign is saved among the player's files and listed among the files (`:237-252`), and opened again on another visit (`:267-281`) | shown as logic; not as a drawn page worked by hand (finding 6) |
| "ordning" | added in the order chosen (`:186-193`); moved up and down by the page's buttons, none up for the first or down for the last (`:220-234`); the order written to the file (`:241-249`, `:352-354`); the mission whose button is pressed is the one removed (`:336-341`); in the document, `CampaignDocumentTest.java:119-148` | shown |
| "upplåsning" | what opens a mission is chosen among the campaign's other missions, never itself (`EditorCampaignTest.java:206-217`); written to the file (`:246-248`); read back on opening (`:280`); a name left by a removed mission offered and turned off (`:287-289`, `:319-321`); the check lists a ring, a locked first mission and a mission opened by a later one (`:225-231`, `:395-419`); in the document, `CampaignDocumentTest.java:95-104` | shown, except that one of several turned off is not asserted (finding 2) |
| "texter" | name and description typed (`EditorCampaignTest.java:168-170`, `:200-202`), written to the file (`:243-244`, `:346-351`); in the document, `CampaignDocumentTest.java:88-100` | shown, with "texter" read as the campaign's name and description (finding 7) |

## FX_R11.12, clause by clause

| Clause | Shown by | Verdict |
|---|---|---|
| "kontrollera banan och lista fel", in the editor | the window lists a start point in a wall as `Fel: spawns[0]: …` and its line chooses the object (`EditorWindowTest.java:326-337`); the goals' lines and the race's gate in the window (`EditorCheckListTest.java:39-92`) | shown; the list is not shown to follow a change of the mission alone (finding 3) |
| "startpunkt i vägg eller kropp" | `CheckTest.java:75-88`, on a new level, which is for duels | **shown for a level for duels only; for a level made for missions the check lists nothing (finding 1)** |
| "för stark dragning vid start" | `CheckTest.java:90-150`, on a new level, which is for duels | **as the row above (finding 1)** |
| "mål som pekar på föremål eller zoner som saknas" | a goal to hold a zone and a goal to destroy an object, each listed by the goal's name when what it names is removed, and gone when it is put back (`CheckOfModesAndGoalsTest.java:131-177`); the same two lines in the window (`EditorCheckListTest.java:43-78`) | shown |
| "zon som ligger helt i en vägg" | `CheckTest.java:190-215`: half covered is no problem, wholly covered is | shown |
| "läge utan nödvändiga föremål", for every mode of `LevelDef.MODES` | `CheckOfModesAndGoalsTest.java:57-122` goes through `LevelDef.MODES`: duel (`:63-69`), race (`:70-79`), waves (`:80-100`), mission (`:101-118`); a mode added to the format fails the test (`:119`). The window shows the race's gate (`EditorCheckListTest.java:80-91`) | shown |

## Faults I planted

Each alone, in the copy, in a form that compiles, then put back. "Survived" means every test of the modules run passed with the fault in place.

| | Fault | Planted in | Result |
|---|---|---|---|
| P1 | FX_R11.19, unlocking: turning off one mission that opens another turns off all of them | `CampaignEdits.java:121`, `after.removeIf(name -> name.equals(by))` made `after.clear()` | **survived** all 523 tests of `format`, `editor-core`, `client-core` (finding 2) |
| P2 | FX_R11.19, the check's list: the campaign's check is not made again when the mission files change | `CampaignTool.java:105-106`, `checkedCampaign = null` removed | caught by `EditorCampaignTest.aCampaignThatNamesAMissionFileThatIsNotThereIsOpenedAndTheCheckListsIt` |
| P3 | FX_R11.19, saving: an own campaign opened is not known as the player's own | `CampaignTool.java:168`, `own = isOwn` made `own = false` | caught by `EditorCampaignTest.aSavedCampaignIsOpenedAgainAMissionRemovedAndTheChangeUndone`, `…aCampaignThatNamesAMissionFileThatIsNotThereIsOpenedAndTheCheckListsIt` and `TextWalkTest` |
| P4 | FX_R11.12, the list: the window's list is not made again when only the mission changes | `EditorModel.java:1568`, the comparison of the mission made `(mission == null) != (checkedMission == null)`. First planted by removing the comparison, which the build refuses (a field never read); planted again | **survived** all 330 tests of `client-core` (finding 3) |
| P5 | FX_R11.12, goals: a field that holds a list of names, as a goal's objects, is not looked up in the level | `MissionChecks.java:709-710` | caught by `CheckOfModesAndGoalsTest.aGoalThatNamesAnObjectOrAZoneTheLevelLacksIsAnError`, `EditorCheckListTest`, and `MissionFormatTest.whatTheMissionNamesIsFoundInItsLevelByNameAndKind` |
| P6 | FX_R11.12, zones: a zone partly in a wall is listed as wholly inside | `Checks.java:330` and `:336` | caught by `CheckTest.aZoneWhollyInsideWallsIsAnError` and `CheckTest.everyShippedLevelPassesTheCheck` |
| P7 | FX_R11.12, start points: with a mission in hand, what is wrong with a start point is not listed | `Checks.java:153`, the condition made `!problem.startsWith("spawns") && !out.contains(problem)` | **survived** all 435 tests of `editor-core` and `client-core` (finding 1) |
| M6 | the table's own: the editor's rule for a race without a gate removed | `Checks.java:293-295` | no test fails, as `0074` says (finding 5) |

Of the note's 43 I can vouch for one. Of my seven, four were caught and three survived, none of the three equivalent: each changes what the editor shows.

## Findings

### 1. A start point in a wall, in a body or under too strong a pull is not listed for a level made for missions. **Brist**

**What.** FX_R11.12 names "startpunkt i vägg eller kropp" and "för stark dragning vid start" without exception. The tagged tests show both on a new level, which is for duels. For a level made for missions only, the check lists neither, unless a mission is in hand that the format accepts and whose every name is found in the level. No test shows the two kinds for a mission's level, and where the check does list them, no test would notice if it stopped.

**Where.**

- `Checks.java:206-211`: the start points are judged only in the modes duel, race and waves; the mode mission is passed over.
- `Checks.java:91-106`: with a mission in hand, the simulation's check of the mission on its level (`missionMatches`), which is what judges its start points, runs only when the mission is well formed and every name it holds is found (`whole`).
- `CheckOfModesAndGoalsTest.java:103` asserts that a level for missions has no error, which is true of a clean level and is the only thing asserted of its start points.
- My probe of the check (`LevelCheck.check`, the shipped play data), one fault at a time on a new level made for one mode:

  | Level for | Start point in a wall | in a body | pull 222 e/s² |
  |---|---|---|---|
  | duel, race, waves | `spawns[n]: inside or touching a wall` | `spawns[n]: inside the body 'planet-1'` | `spawns[n]: gravity here is 222 e/s² … stronger than the ship's engine (163 e/s²)` |
  | mission, no mission in hand | nothing | nothing | nothing |
  | mission, with a mission of one goal to survive | listed | listed | listed (169 e/s²) |

- My probe of the window (`EditorSession`): a new level, a wall drawn over `spawns[0]` as `EditorWindowTest` draws it, lists `Fel: spawns[0]: inside or touching a wall`. The same level made for missions only through the modes row lists `Inga fel.` With a new mission and a goal just added (its type "nå en plats", its place not yet chosen) the list is the one line `Fel: mission: goals[goal-1].place: the zone, gate or pad to reach`, and the start point in the wall is still not listed. Only when the goal is made whole (type "överleva") does `Fel: spawns[0]: inside or touching a wall` appear.
- Fault P7 survived: with a mission in hand, every problem of a start point dropped from the list, and all 435 tests of `editor-core` and `client-core` pass.

**Why it matters.** The level for missions is the kind of level W7 is about. A builder who makes one and chooses its mode before its mission is told "Inga fel." with the start point inside a wall; and while any goal or event is unfinished, which is the usual state of a mission being built, the same. That is the sentence FX_R11.12 exists to prevent, and the requirement is a Ska. What the game does when such a mission is started I did not check.

**To settle it.** Either the check judges the start points of a level for missions whatever the state of its mission (at least "in a wall or a body", which needs no ship), with a test that shows the two kinds for every mode of `LevelDef.MODES` as the fifth kind is shown now; or FX_R11.12 goes back to `pågår` with this as what remains.

### 2. Turning off one of several missions that open a mission is not shown. **Brist**

**What.** Fault P1 makes `CampaignEdits.opened` clear every name when one is turned off. All 523 tests pass. In the window that is: a mission opened by two others, one box unticked, both boxes empty, and the campaign saved so.

**Where.** `CampaignEdits.java:120-121`. Every test that turns a name off does it where the mission holds only that name, or does not read what is left:

- `CampaignDocumentTest.java:112-113`: the mission holds one name.
- `CampaignDocumentTest.java:141-143`: the second mission holds two and one is turned off, but only the check's empty list is asserted, which is empty either way.
- `CampaignCheckTest.java:112-114` and `:134-135`: the same.
- `EditorCampaignTest.java:319-320` and `:408-409`: the mission holds one name.

**Why it matters.** "Upplåsning" is one of the requirement's three named things, and choosing what opens a mission includes taking one choice back. The note's own table treats a fault that survives as a test to be written (D4, T4).

**To settle it.** One assertion in each layer: after `CampaignDocumentTest.java:142`, that the mission still holds `B`; and in `EditorCampaignTest`, one of two boxes turned off, the other read as still on, and the file saved with it.

### 3. The window's list is not shown to follow a change of the mission alone. **Brist**

**What.** Fault P4 makes the window keep its list of problems when the mission changes and the level does not. All 330 tests of `client-core` pass. With the fault, my probe's last step (the goal made whole) goes on showing `Fel: mission: goals[goal-1].place: the zone, gate or pad to reach`, which is no longer true, and never shows the start point in the wall.

**Where.** `EditorModel.java:1566-1574`. In `EditorCheckListTest.java:54-78` every change after which the list is read is a change of the level: the zone and the container deleted (`:59-62`), and put back by Undo (`:75`). `MissionDocumentTest.java:274-293` reads the check, not the window's list.

**Why it matters.** A goal that names what the level lacks is mended as often in the mission (another zone chosen) as in the level, and a goal is malformed from the moment it is added until its place is chosen. A list that does not follow says an error remains, or hides one.

**To settle it.** In `EditorCheckListTest`, mend one goal in the mission's form (another zone chosen, or another type) and assert that its line is gone.

### 4. The decision note says the check is shown whole. **Brist**

**What.** `0074` claims more for FX_R11.12 than finding 1 allows.

**Where.**

- `0074:98`, the heading "the check of a level, whole (FX_R11.12)".
- `0074:105`: "The other three kinds were shown at W5 and are as they were". True of the tests, which are W5's, but W5 had no level for missions; the sentence reads as if the kinds were shown for the levels there are now.
- `0074:107`, "What a level for missions needs, as the check has it", does not say that its start points are judged only with a whole mission in hand.
- `0074:118`, the table of requirements set to `klar`.

**Why it matters.** `CLAUDE.md`, rule 1: a report does not say that something works unless it is shown. The note is otherwise careful to say what is not shown (`:82`, `:120`).

**To settle it.** It follows finding 1: either the limit is gone, or the note names it.

`README.md`, "Det här fungerar", says nothing of campaigns in the editor and nothing of W7; the commits did not change it. `docs/arkitektur/granssnitt.md` and `moduler.md` describe interfaces and claim no proof. I found no other overstatement in the documents the commits changed, with the images left unchecked.

### 5. Fault M6 "changes nothing" only for a level with no other problem of the format. **Notering**

**What.** `0074:168` says that removing the editor's own rule for a race without a gate changes nothing, since the format's check says the same. I planted it again: no test fails, and the tests assert the line itself, so the format does supply it. By reading, though, not by a run: the format's check stops at its first problem (`Checks.java:165-173`), so with another problem of the format before the gate's rule, a wall of two corners for one, only the editor's own rule (`Checks.java:293-295`) lists the missing gate.

**Why it matters.** Little. The table's count "42 caught; one changes nothing" is a shade too tidy; the rule is not dead code.

### 6. "I editorn" is shown through the window's logic, not in the window. **Notering**

**What.** Every proof of FX_R11.19 goes through `EditorSession`. The drawn page has a probe image with no reference (`RenderProbe`, `editor-campaign.png`), which no test compares with anything, and no person has worked the page with a mouse. The note says so itself (`0074:82`, `0074:120`), and the matrix names no human check.

**Why it matters.** This is how the editor's other requirements were judged shown (`docs/waves/W7/krav-editor.md`), so I do not hold it against `klar`. What the note lists as seen in the image and not judged (a long mission name cut at the panel's edge, the description showing its first twenty letters, the file list's box showing a level's name while a campaign is in hand) is for the image review and the human check, and should be on their lists.

### 7. "Texter" is read as the campaign's name and description. **Notering**

**What.** `0074:22` reads the requirement's "texter" as the two texts the campaign format holds. The requirement does not say which texts. A mission's own texts (briefing, summaries) are built in the mission tool.

**Why it matters.** It is the builder's reading, a reasonable one, and it is not among the note's seven questions for the customer. If the customer meant more, such as a text between missions, the format lacks it and so does the editor.

### 8. The tags. **Notering**

**What.** No test is tagged in advance: every tagged test asserts behaviour that exists. Every tagged test shows something of its requirement, some only its headline:

- FX_R11.19: `CampaignCheckTest` (nine tests) shows the check of a campaign, which belongs to putting one together but is none of the three named things; `EditorCampaignTest.aCampaignWithChangesNotSavedIsWarnedOfOnceBeforeItIsLetGo` and `…undoWithTheCampaignToolInHandLeavesTheLevelAsItIsAndTheOtherWayRound` likewise. I count the verdict on the tests in the clause table above.
- FX_R11.12: what `docs/waves/W5/krav-editor-core.md` finding 5 said still holds. `CheckTest.anOrbitAroundABodyThatIsMissingIsAnError`, `…whatWouldMakeTheFileUnreadableIsAnError`, `…aNumberThatIsInfiniteOrNotANumberIsAnErrorNotACrash`, `EditorDetailTest.aWidthTooLargeForTheGameIsListedAsAProblemAndTheEditorGoesOn` and `MissionDocumentTest.anObjectTheMissionNamesRemovedFromTheLevelIsListedByTheCheck` (an event's trigger, not a goal) show "kontrollera banan och lista fel" and none of the five kinds. `0074:100` says this of the last one itself. The goals' clause now has tests of its own, so that finding's warning is met.

The two new tests of the format (`CampaignFormatTest.java:92`, `:120`) carry no tag, which is the cautious choice.

### 9. `./gradlew quick` passed without running a test. **Notering**

**What.** In the worktree every test task was `UP-TO-DATE` and the build took two seconds: Gradle found the sources as they were at its last passing run. That is evidence that the tests pass at `11bf020`, but not a run I watched, so I ran the three modules the part touches afresh in the copy (523 tests, none failing). The other modules' tests I did not run.

## Summary

- FX_R11.19 is shown, clause by clause, through the window's logic. One assertion is missing for it to be sharp (finding 2).
- FX_R11.12 is shown in part. The two clauses the part set out to close, goals and modes, are shown, and for every mode of the format. What is not shown is older and was uncovered by the new mode: a start point in a wall or a body, or under too strong a pull, in a level made for missions (finding 1). The check does not list it there, so this is a gap in what the editor does and not only in its tests.
