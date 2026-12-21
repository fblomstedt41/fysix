# 0074 Campaigns put together in the editor

**Status:** in force. 2026-12-03. Wave W7: putting campaigns together in the editor (FX_R11.19). This note decides the format's half: `format.api` gains `Formats.writeCampaign` and `CampaignChecks`. The campaign format stays version 1, and no file changes. The editor's half comes in its addenda, as it is built: the campaign as a document and its check, the campaign tool, why the game does not yet offer the player's own campaigns, the check of a level shown whole (FX_R11.12), the requirements and the planted faults, what the part's reviews found and what was changed for it (the check of a level is changed there), the questions, and the images. Written in English at the customer's request.

## Context

ADR 0070 built the campaign format 1 (`CampaignDef`, `Formats.readCampaign`), the shipped campaign and the players' progress, and left "the assembly of a campaign in the editor" for a later part. ADR 0071 built the mission tool and left the campaigns to the part that had the format. This part builds them:

- **FX_R11.19:** campaigns are put together in the editor: order, unlocking and texts.

The rule is 0071's: what the editor offers and checks comes from the format, not from copies in the editor. The format could read a campaign and check it, but only as it read a file: the check was internal (`DataChecks.campaign`), and nothing wrote a campaign.

## Decisions

### Writing a campaign (`Formats.writeCampaign`)

- The editor saves a campaign through the format's writer and opens it through its reader. `writeCampaign` writes the current version as readable JSON, as `writeMission` does, and refuses a campaign that says it is of another version. It writes what it is given: the check is the reader's and `CampaignChecks`'s, as for a mission.

### The format's check, for a campaign made in memory (`CampaignChecks`)

- **`CampaignChecks.structure(campaign, source)`** is the check `Formats.readCampaign` makes of a file, made public for a campaign that is not read from a file, as `LevelChecks.structure` and `MissionChecks.structure` are for a level and a mission. The rules are 0070's, unchanged, and their words too: a name; at least one mission; no mission listed twice; a mission opened only by missions listed before it, none named twice. It stops at the first problem. The reader now calls it.
- **No field is added, and the version stays 1.** Order is the list's order, unlocking is `after`, and the texts are `name` and `description`: the format already holds all that FX_R11.19 names.

## Consequences

- **What the tests show** (`CampaignFormatTest`): a campaign written reads back equal, with its order, what opens each mission and its texts; a campaign of another version is not written; a campaign made in memory is refused by `CampaignChecks.structure` with the words the reader has for the same campaign written to a file.
- **No file changes.** The shipped campaign and missions are as they were.

## Addendum, 2026-12-03: the campaign as a document, and its check

Changes `editorcore.api`: the new `CampaignDocument` and `CampaignCheck`; `Problem`'s Javadoc says that a problem may be a campaign's. Nothing that was there changes.

- **A document of its own, beside the level's.** A campaign names its missions by their files and is a file of its own (`0070`); it names no level. So it is not part of `LevelDocument` and its history, as the mission is (`0071`): `CampaignDocument` holds one campaign, with its own steps to undo and do again, as many as a level's (`UNDO_STEPS`, 500).
- **Its changes are methods, not `Edit`s:** `setName`, `setDescription`, `add(mission)`, `remove(index)`, `move(index, places)` and `setOpenedBy(index, by, opens)`. A campaign has six things to change; a sealed type for them would only be passed through. Each is one step; a change that leaves the campaign as it was is none; a change that cannot be made throws and changes nothing.
- **What a change refuses** is what could never be meant: a mission added twice; a mission opened by itself, or by one that is not in the campaign. What can be meant for a while is let through and left to the check: a mission moved above one that opens it, missions that open each other, and an empty name.
- **A mission removed is not taken out of what opens the others.** One that it opened goes on naming it, the check lists it, and the builder chooses anew. This is the rule a mission's removed entries follow (`0071`): the editor does not decide silently that a mission that was locked is now open. The name left behind can always be turned off.
- **Saved in two steps, as a level and a mission:** `file(name)` runs the format's check (`CampaignChecks.structure`) and writes through `Formats.writeCampaign`, so that what is saved reads back equal; `saved(name)` marks it saved once the bytes are written. A campaign the format refuses is not made a file.
- **A new campaign** has the name it is given, no description and no mission. The name comes from the one who makes it (the window, in the interface's language), since a campaign's name is shown to the player; the format refuses the campaign until it has a mission.

### The check (`CampaignCheck.check(campaign, missions)`)

The check lists every problem it finds, mission by mission in the campaign's order, each an error whose message begins with `campaign: ` and where it is. The one who calls it says which mission files there are.

| Rule | Listed as | The format |
|---|---|---|
| A mission whose file is not there | `missions[n].mission: there is no mission file '…'` | does not know the files; the campaign is saved all the same |
| A mission listed twice | `missions[n].mission: '…' is listed more than once` (the format's words) | refuses it |
| A mission opened by one outside the campaign | `missions[n].after: '…' is not a mission of the campaign, so it could never be won to open this one` | refuses it |
| A mission that opens itself | `missions[n].after: a mission cannot open itself` | refuses it |
| Missions that wait for each other, two or more in a ring | `missions[n].after: '…' waits for this mission in its turn, so neither could ever be opened`, at each mission of the ring | refuses it |
| A first mission that is locked | `missions[0].after: the campaign's first mission is locked: it waits for '…', and the first must be open from the start` | refuses it |
| A mission opened by one listed after it, with no ring | `missions[n].after: '…' is listed after it, and a mission is opened by missions listed before it; move one of them` | refuses it |
| What the format refuses besides: no name, no mission, a name twice among those that open a mission | the format's own message, its first only | refuses it |

- **The format's rule is one, the check's words are several.** The format refuses any mission opened by one "not listed before it" (`0070`), which is true of a mission outside the campaign, of the mission itself, of a ring, of a locked first mission and of two missions in the wrong order alike. The builder is helped by knowing which: a ring is mended by taking a choice out, the wrong order by moving a mission. The check says which; the format's own message is then not listed again for the same field.
- **The check and the format agree.** With every file there, the check finds nothing exactly when the format takes the campaign: a test draws two thousand campaigns with a seed and compares the two.
- **The first mission's rule is the format's, not the game's.** The game opens a mission when the missions it names are won, whatever their order (`Progress.stillToWin`), so a first mission that waits for a later, open one could be played. The format asks for an order the missions can be won in, and the check follows the format, since the file must be read.

**What the tests show** (`CampaignDocumentTest`, `CampaignCheckTest`): a new campaign named, described, given three missions and what opens each, saved through the format and read back equal; a mission moved up and down, and past either end refused; a mission removed, with what it opened left naming it, and the name turned off; a mission not added twice, not opened by itself or by one outside the campaign; every change undone and done again step by step, and five hundred steps kept; a campaign the format refuses not made a file; every shipped campaign opened, passing the check, saved back equal, and saved under another name with its missions; each rule of the table above listed with its words, and gone when mended; nothing listed twice; and the check and the format agreeing on two thousand drawn campaigns.

## Addendum, 2026-12-03: the campaign tool (FX_R11.19)

Changes `clientcore.api`: `EditorSession.Tool.CAMPAIGN` (key 1), an addition to the enum; the Javadoc of `EditorSession.levels`, `open` and `problems` says what the tool adds to them, and `HomeFiles`'s names the player's own missions and campaigns among the files it holds. No method is added or changed. `client-gdx` is unchanged: the campaign's page is rows of the property panel, of the kinds the panel already shows, and the tool bar and the list of files are made from what the session returns.

- **The campaign tool** (`Kampanj`/`Campaign`, key 1: every letter is another tool's or a command's) shows the campaign's page in the property panel. Without a campaign it offers one (`Ny kampanj`); a campaign is also opened from the list of files.
- **The page:** the campaign's file, and whether it has changes; its name and its description, typed; then each mission in the campaign's order, with:
  - its name and its file (`Provuppdraget (missions/prov.json)`), or that the file is not there or cannot be read;
  - `Öppnas av`: the campaign's other missions, each a box turned on or off, named by place and name (`1: Provuppdraget`). The mission itself is not among them. A name the mission holds that is no mission of the campaign, as after a mission is removed, is offered too (`… (inte i kampanjen)`), so that it shows and can be turned off;
  - buttons `Flytta upp`, `Flytta ned` and `Ta bort`; the first has no button up and the last none down.
  Last come a list that adds a mission, and the buttons `Spara kampanjen` and `Ny kampanj`.
- **The missions to add are the files there are:** the game's (`GameData`), in its order, then the player's own (`missions/` in the player's files), each with the name its file gives; those in the campaign already are not offered. Nothing is copied into the editor: the list is asked for each time the tool is taken in hand. The check is given the same list, so a mission whose file is not there is listed.
- **Undo and Redo are the campaign's while its tool is in hand,** the buttons and Ctrl+Z, Ctrl+Y alike, and their buttons are lit by the campaign's steps. With any other tool they are the level's, as before. The campaign is not part of the level's history (addendum above), so one of the two must be meant, and the page in view says which.
- **Saving is the page's own button,** not the tool bar's Save, which goes on saving the level. An own campaign is written to its file again. A new campaign, and one of the game's, is saved as one of the player's own under the file its name makes (`campaigns/<name>.json` in the player's files; letters, digits and dashes, as an own level's): so a shipped campaign is opened and saved as one's own, and the game's file is never written. A name that makes no file name is refused with a word; so is a name whose file another own campaign has, so that a campaign called "Ny kampanj" does not write over the one saved before it.
- **A campaign the format refuses is not written,** and the status says why; one whose only problem is a mission file that is not there is written, and the status says it has problems. What is written is the document's file, so it reads back equal.
- **The check's list** begins with the campaign's problems while the tool is in hand, each as `Fel: campaign: …`; the level's follow. With another tool in hand the list is the level's own: the campaign is then not what is being built.
- **Changes not saved are warned of once,** as a level's: before a new campaign or another one opened takes the campaign's place, and before the editor is left. Opening a level leaves the campaign as it is, and opening a campaign the level.
- **A campaign that cannot be opened,** because the format refuses it or its reading fails, is named with the reason in the status line, and the campaign in hand stays, as for a level and a mission (`0072`).
- **`HomeFiles`, frozen at W5 (`0064`), is unchanged:** `campaigns/` is one more folder the game lists, reads and writes through its four methods, as `missions/` became in `0071`.

**What the tests show** (`EditorCampaignTest`, `TextWalkTest`, `EditorWindowTest`): through `EditorSession` alone, a campaign made with the key 1 and the page's button, missions added from the game's and the player's own in that order, a mission in the campaign not offered again, the name and description typed, what opens a mission chosen among the others and never itself, a mission moved up above one that opens it listed by the check and moved back, and the campaign saved under the file its name makes, reading back with its order, its unlocking and its texts; the saved campaign found in the list of files on another visit, opened in its tool, a mission removed, the name left behind offered and listed, the saving refused with the format's words and the file as it was, the removal undone and done again, and the campaign saved in its own file; Undo with the campaign tool in hand leaving the level alone, and the other way round; a mission in the middle removed by its own button and the others keeping their order, and a campaign saved, changed and saved again in the same file; missions that open each other and a locked first mission listed, and nothing written; a campaign that names a missing mission file opened, listed, saved with a word, and whole once the file is there; a campaign the format refuses and one whose reading fails named, with the one in hand kept; every shipped campaign opened and saved as one's own with its missions, nothing written to the game's file, a taken file name, a name that makes none and a file that cannot be written each refused with its word; changes not saved warned of once before a new campaign, another opened and the editor left, and a level opened without touching the campaign; every new word reached in both languages by the walk.

**Not shown by a test, and not judged by the builder:** how the page reads and whether putting a campaign together with the mouse is easy. The builder cannot work the window by hand. What the probe image shows without judging it: the page fits the panel for the shipped campaign of two missions; a long mission name with its file is cut at the panel's edge (`Provflygningen (missions/provflyg…`); the description is a one-line field that shows its first twenty letters or so; and the file list's own box at the top goes on showing a level's name while a campaign is in hand.

### Own missions and the game's share a folder name

A campaign names a mission by its path (`0070`), and `0071` put the player's own missions under `missions/` in the player's files, the folder name the game's own have among its files. So `missions/prov.json` can be the game's or the player's, and the path does not say which. Here the game's wins: an own mission under a path the game has is not offered to a campaign as a mission of its own. Levels do not have the problem (`levels/` and `banor/`). This is part of question 1 below.

## Addendum, 2026-12-03: the player's own campaigns and missions in the game (0071's question 1)

**Not built; it stays a question.** The part was asked to build it if the game's campaign list could offer the player's own with little code. It cannot, for three reasons found in the code:

- **The game has no list of campaigns to add to.** The setup offers every mission in one row and shows, under the briefing, the first campaign that lists the mission chosen (`GameData.campaignOf`). An own campaign of the game's missions would never be shown, since the shipped campaign lists them first; offering it needs a choice of campaign in the setup, which is new interface.
- **Own missions are not loaded by the game at all.** They would need what own levels have (`GameFlow.loadOwnLevels`): read at start and again when the editor saves one, checked as a shipped mission is (its level, its names, a match under each rule set and level of difficulty), and left out with a notice in the main menu when broken, since a player's file must not stop the game.
- **A mission is known by its path in three places that would then meet two files of one path:** the progress (`framsteg.json`), a recording's setup line, and a campaign's entries. Own and shipped missions share the folder name `missions/` (above), so a win of the player's `missions/prov.json` would count as a win of the game's.

What exists now: own missions and campaigns are built, saved and opened again in the editor, and missions are test played there.

## Addendum, 2026-12-03: the check of a level, whole (FX_R11.12)

No interface changes, and no change to the check: only tests. FX_R11.12 (W5) asks the editor to check the level and list five kinds of error. It was left in progress at W5 for the goals, which came with the missions, and `0071` gave it a test of an event's trigger that names a zone the level lacks. Two parts were not shown by a tagged test:

- **"Mål som pekar på föremål eller zoner som saknas."** The tagged test showed an event, not a goal. Now `CheckOfModesAndGoalsTest.aGoalThatNamesAnObjectOrAZoneTheLevelLacksIsAnError` shows a goal to hold a zone and a goal to destroy an object, each listed by the goal's name when what it names is removed, and gone when it is put back; and `EditorCheckListTest` shows the same two lines in the window's list, each an error, and the line taking the mission tool with the goal in hand.
- **"Läge utan nödvändiga föremål."** The tagged test showed the duel and the race. The format has four modes since W7 (`LevelDef.MODES`). Now `CheckOfModesAndGoalsTest.everyModeOfTheLevelFormatIsAnErrorWithoutWhatItNeeds` goes through the format's list and shows for each what it needs: a duel its start points for the players the game seats; a race a gate, and the start points; the waves a wave, a computer ship in each group a wave sends, and the start points; a mission a start point, and a level that is made for missions. A mode added to the format fails the test until it is given its case. The window's list shows a race without a gate (`EditorCheckListTest`).

The other three kinds were shown at W5 and are as they were: a start point in a wall or a body, too strong a pull at a start point, and a zone wholly inside walls (`CheckTest`), and the list in the window (`EditorWindowTest`, `EditorDetailTest`).

**What a level for missions needs, as the check has it:** a level alone needs a start point, as every level; what its mission needs of it is what the mission names, which is the goals' part above. A mission edited with a level that is not made for missions is an error (`the level is not for the mode 'mission'`), from the simulation's check of the mission's match.

**The tests were written first and passed at once,** for the check already did all of this; the planted faults below show that they would fail without it.

## Addendum, 2026-12-03: the requirements and the planted faults

**Requirements set to `klar`:**

| Requirement | Shown by |
|---|---|
| FX_R11.19 campaigns are put together in the editor: order, unlocking and texts | `EditorCampaignTest` (eight tests, through the window's logic `EditorSession`): a campaign made, named and described; missions added in an order, moved up and down and removed; what opens each chosen; saved and opened again. `CampaignDocumentTest` and `CampaignCheckTest` show the document and each rule of the check; `TextWalkTest` every word in both languages |
| FX_R11.12 the editor checks the level and lists errors, of five kinds | `CheckTest` (W5: start point in a wall or a body, too strong a pull, a zone wholly in walls, duel and race), `CheckOfModesAndGoalsTest` (every mode of the format, and goals that name what the level lacks), `MissionDocumentTest` (an event's zone), and in the window `EditorWindowTest`, `EditorDetailTest` and `EditorCheckListTest` |

Neither is shown as to how it is to use: that the campaign's page reads well and can be worked with a mouse is for a person, and no person has done it.

**Planted faults.** Each was planted alone in the working tree, in a form that compiles, the tests named run with their results cleared, and the file put back. 43 faults; 42 caught; one changes nothing. Two (K9 and D7) were first planted in a form the build refuses and were planted again; those first tries are not counted. Two (D4 and T4) survived every test at first, and tests were written for them.

| Fault | Rule or requirement | Planted | Caught by |
|---|---|---|---|
| W1 | FX_R11.19, the writer | the writer writes a campaign of any version | `CampaignFormatTest.aCampaignWrittenReadsBackEqualWithItsOrderItsUnlockingAndItsTexts` |
| W2 | FX_R11.19, the format's check | CampaignChecks.structure checks nothing | `CampaignCheckTest` (3 tests), `CampaignDocumentTest.aCampaignTheFormatRefusesIsNotMadeAFileAndOneWithNothingListedIs`, `CampaignFormatTest.aCampaignThatCouldNeverOpenAMissionIsRefused`, `CampaignFormatTest.aCampaignMadeInMemoryIsCheckedAsAFileOfItIsWhenRead`, `EditorCampaignTest` (3 tests) |
| K1 | the check: a mission file that is not there | a mission file that does not exist is not listed | `CampaignCheckTest.aMissionFileThatDoesNotExistIsListed`, `EditorCampaignTest.aCampaignThatNamesAMissionFileThatIsNotThereIsOpenedAndTheCheckListsIt` |
| K2 | the check: a mission named twice | a mission named twice is not listed by the check | `CampaignCheckTest.aMissionNamedTwiceIsListed` |
| K3 | the check: opened from outside the campaign | a mission opened by one outside the campaign is not said to be | `CampaignCheckTest.aMissionOpenedByOneOutsideTheCampaignIsListed`, `EditorCampaignTest.aSavedCampaignIsOpenedAgainAMissionRemovedAndTheChangeUndone` |
| K4 | the check: a ring of missions | missions that wait for each other are not found | `CampaignCheckTest.missionsThatWaitForEachOtherAreListedAsNeverOpened`, `EditorCampaignTest.theCheckListsMissionsThatWaitForEachOtherAndAFirstMissionThatIsLocked` |
| K5 | the check: a mission that opens itself | a mission that opens itself is not said to | `CampaignCheckTest.missionsThatWaitForEachOtherAreListedAsNeverOpened` |
| K6 | the check: a locked first mission | a locked first mission is not listed as one | `CampaignCheckTest` (4 tests), `EditorCampaignTest.aSavedCampaignIsOpenedAgainAMissionRemovedAndTheChangeUndone`, `EditorCampaignTest.theCheckListsMissionsThatWaitForEachOtherAndAFirstMissionThatIsLocked` |
| K7 | the check: opened by one listed after it | a mission opened by one listed after it is not said to be | `CampaignCheckTest.aMissionOpenedByOneListedAfterItIsListedUntilOneOfThemIsMoved`, `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved` |
| K8 | the check: what the format refuses besides | what the format refuses besides is not listed | `CampaignCheckTest.whatTheFormatRefusesBesidesIsListedAndNothingIsListedTwice` |
| K9 | the check: nothing listed twice | the format's message is listed beside the check's own for the same field | `CampaignCheckTest` (6 tests), `EditorCampaignTest` (3 tests) (first planted with a variable left unused, which the build refuses; planted again) |
| D1 | FX_R11.19, order | a mission moved up goes down | `CampaignCheckTest.aMissionOpenedByOneListedAfterItIsListedUntilOneOfThemIsMoved`, `CampaignCheckTest.aCampaignWhoseFirstMissionIsLockedIsListed`, `CampaignDocumentTest` (3 tests), `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved`, `EditorCampaignTest.theCheckListsMissionsThatWaitForEachOtherAndAFirstMissionThatIsLocked` |
| D2 | FX_R11.19, unlocking | a mission may be chosen to open itself | `CampaignDocumentTest.aMissionIsNotAddedTwiceAndIsOpenedOnlyByOtherMissionsOfTheCampaign` |
| D3 | FX_R11.19, order | a mission is added twice | `CampaignDocumentTest.aMissionIsNotAddedTwiceAndIsOpenedOnlyByOtherMissionsOfTheCampaign` |
| D4 | FX_R11.19, order | removing a mission removes the first | `CampaignDocumentTest.aMissionIsMovedUpAndDownAndRemovedAndWhatOpensTheOthersStaysAsItWasChosen`, `EditorCampaignTest.theMissionWhoseButtonIsPressedIsTheOneRemovedAndACampaignSavedIsSavedAgainInItsFile` (it survived every test at first: no test removed any mission but the first; the tests named were written or widened for it) |
| D5 | FX_R11.19, undo | a change after an undo keeps what was undone | `CampaignDocumentTest.everyChangeOfACampaignIsUndoneAndDoneAgainStepByStep` |
| D6 | FX_R11.19, saving | a campaign the format refuses is made a file | `CampaignDocumentTest.aCampaignTheFormatRefusesIsNotMadeAFileAndOneWithNothingListedIs`, `EditorCampaignTest.aSavedCampaignIsOpenedAgainAMissionRemovedAndTheChangeUndone`, `EditorCampaignTest.theCheckListsMissionsThatWaitForEachOtherAndAFirstMissionThatIsLocked` |
| D7 | FX_R11.19, unlocking | a mission that opens another cannot be turned off | `CampaignCheckTest.missionsThatWaitForEachOtherAreListedAsNeverOpened`, `CampaignCheckTest.aMissionOpenedByOneOutsideTheCampaignIsListed`, `CampaignDocumentTest.aCampaignIsNamedGivenItsTextsAndItsMissionsInOrderAndSavedThroughTheFormat`, `CampaignDocumentTest.aMissionIsMovedUpAndDownAndRemovedAndWhatOpensTheOthersStaysAsItWasChosen`, `EditorCampaignTest.aSavedCampaignIsOpenedAgainAMissionRemovedAndTheChangeUndone`, `EditorCampaignTest.theCheckListsMissionsThatWaitForEachOtherAndAFirstMissionThatIsLocked` (first planted with a condition the build knows to be false and refuses; planted again) |
| D8 | FX_R11.19, unlocking | a mission opened by another forgets the ones chosen before | `CampaignCheckTest.aMissionOpenedByOneOutsideTheCampaignIsListed`, `CampaignDocumentTest.aCampaignIsNamedGivenItsTextsAndItsMissionsInOrderAndSavedThroughTheFormat`, `CampaignDocumentTest.aMissionIsMovedUpAndDownAndRemovedAndWhatOpensTheOthersStaysAsItWasChosen`, `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved` |
| T1 | FX_R11.19, adding | a mission in the campaign is offered again | `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved` |
| T2 | FX_R11.19, unlocking | a mission is offered to open itself | `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved`, `EditorCampaignTest.aSavedCampaignIsOpenedAgainAMissionRemovedAndTheChangeUndone` |
| T3 | FX_R11.19, order | the button up moves two places | `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved` |
| T4 | FX_R11.19, saving | a saved campaign is not known as an own file | `EditorCampaignTest.theMissionWhoseButtonIsPressedIsTheOneRemovedAndACampaignSavedIsSavedAgainInItsFile` (it survived every test at first: no test saved a new campaign twice; the test named was written for it) |
| T5 | FX_R11.19, undo | Undo with the campaign tool in hand undoes the level's change | `EditorCampaignTest.aSavedCampaignIsOpenedAgainAMissionRemovedAndTheChangeUndone`, `EditorCampaignTest.undoWithTheCampaignToolInHandLeavesTheLevelAsItIsAndTheOtherWayRound` |
| T6 | FX_R11.19, the check's list | the campaign's problems are not in the check's list | `EditorCampaignTest` (4 tests) |
| T7 | FX_R11.19, saving | the first shipped campaign is saved as if it were the player's own file | `EditorCampaignTest.everyShippedCampaignIsOpenedAndSavedAsOnesOwnWithItsMissionsAndWhatOpensThem` |
| T8 | FX_R11.19, changes not saved | leaving the editor does not warn of a campaign not saved | `EditorCampaignTest.aCampaignWithChangesNotSavedIsWarnedOfOnceBeforeItIsLetGo` |
| T9 | FX_R11.19, saving | a new campaign is written over another's file | `EditorCampaignTest.everyShippedCampaignIsOpenedAndSavedAsOnesOwnWithItsMissionsAndWhatOpensThem` |
| T10 | FX_R11.19, adding | the player's own missions are not offered | `EditorCampaignTest` (6 tests) |
| T11 | the check: a mission file that is not there | the check is told that every mission named is there | `EditorCampaignTest.aCampaignThatNamesAMissionFileThatIsNotThereIsOpenedAndTheCheckListsIt` |
| T12 | FX_R11.19, texts | the name typed is doubled | `EditorCampaignTest` (3 tests) |
| T13 | FX_R11.19, unlocking | a box turned on turns nothing on | `EditorCampaignTest` (3 tests) |
| T14 | FX_R11.19, changes not saved | a new campaign takes the place of one not saved without a word | `EditorCampaignTest.aCampaignWithChangesNotSavedIsWarnedOfOnceBeforeItIsLetGo` |
| T15 | FX_R11.19, changes not saved | a campaign opened takes the place of one not saved without a word | `EditorCampaignTest.aCampaignWithChangesNotSavedIsWarnedOfOnceBeforeItIsLetGo` |
| T16 | FX_R11.19, texts | the description typed is not kept | `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved`, `EditorCampaignTest.aCampaignThatNamesAMissionFileThatIsNotThereIsOpenedAndTheCheckListsIt` |
| T17 | FX_R11.19, order | the button that removes a mission removes the campaign's first | `EditorCampaignTest.theMissionWhoseButtonIsPressedIsTheOneRemovedAndACampaignSavedIsSavedAgainInItsFile` |
| T18 | FX_R11.19, order | the button down moves two places | `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved`, `EditorCampaignTest.theMissionWhoseButtonIsPressedIsTheOneRemovedAndACampaignSavedIsSavedAgainInItsFile` |
| M1 | FX_R11.12, goals | the check of a level ignores its mission | `CheckOfModesAndGoalsTest.aGoalThatNamesAnObjectOrAZoneTheLevelLacksIsAnError`, `CheckOfModesAndGoalsTest.everyModeOfTheLevelFormatIsAnErrorWithoutWhatItNeeds`, `EditorMissionTest.anObjectRenamedInThePanelIsRenamedInTheMissionAndOneRemovedIsWarnedOf`, `MissionDocumentTest.anObjectTheMissionNamesRemovedFromTheLevelIsListedByTheCheck` |
| M2 | FX_R11.12, modes | the start points of the mode waves are not judged | `CheckOfModesAndGoalsTest.everyModeOfTheLevelFormatIsAnErrorWithoutWhatItNeeds` |
| M3 | FX_R11.12, modes | what the format refuses of a level is not listed | `CheckOfModesAndGoalsTest.everyModeOfTheLevelFormatIsAnErrorWithoutWhatItNeeds`, `CheckTest.whatWouldMakeTheFileUnreadableIsAnError` |
| M4 | FX_R11.12, modes | the simulation's check of the mission on its level is not run | `CheckOfModesAndGoalsTest.everyModeOfTheLevelFormatIsAnErrorWithoutWhatItNeeds` |
| M5 | FX_R11.12, the list | the mission's problems are not in the window's list | `CheckOfModesAndGoalsTest.aGoalThatNamesAnObjectOrAZoneTheLevelLacksIsAnError`, `CheckOfModesAndGoalsTest.everyModeOfTheLevelFormatIsAnErrorWithoutWhatItNeeds`, `EditorCheckListTest.theWindowListsAGoalThatNamesWhatTheLevelLacksAndAModeWithoutWhatItNeeds`, `EditorMissionTest.anObjectRenamedInThePanelIsRenamedInTheMissionAndOneRemovedIsWarnedOf`, `MissionDocumentTest.anObjectTheMissionNamesRemovedFromTheLevelIsListedByTheCheck` |
| M6 | FX_R11.12, modes | a race without a gate is not listed | **not caught:** it changes nothing, since the format's own check of the level, which the editor's check lists, says the same with the same words (`LevelChecks.structure`) |

## Addendum, 2026-12-03: what the part's reviews found

The part was reviewed by `arkitekturvakt` (`docs/waves/W7/arkitektur-kampanj.md`: no Hinder, four Brist, six Notering) and `kravrevisor` (`docs/waves/W7/krav-kampanj.md`: no Hinder, four Brist, five Notering). The reports are as the reviewers wrote them. This addendum says what was done about each; where it differs from what stands above, this is what holds.

**Done:**

- **A start point of a level made for missions only was judged by nothing** (kravrevisor 1, a Brist on FX_R11.12). The check judged start points in the modes duel, race and waves, and through a mission's match only when the mission was whole and found its names. A wall drawn over the start point of a mission level listed no error until the mission was finished. So the addendum above was wrong to say that the check needed no change and that FX_R11.12 was whole. **The check is changed** (`Checks`, `editorcore.internal`; `LevelCheck`'s Javadoc says so): the start point of a level made for missions only is judged by the mission's match when a whole mission is in hand, and otherwise by the simulation's check of the level by itself, with one ship (`Simulations.check(level, tuning, 1)`). The engine is then the tuning values', since the mission that will name the level decides the ship. A level that is also made for another mode is judged by that mode's matches, as before.
  - The same check lists what else of the level stops a ship being put in it, so a computer ship of a mission level that guards a zone the level lacks is now listed without the mission too (`enemies[vakten].zone: there is none named 'utkiken'`, in `MissionDocumentTest`).
  - `CheckOfModesAndGoalsTest.aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode` shows the three kinds for every mode of `LevelDef.MODES`, and for a mission level with a whole mission, with a goal not yet filled in, and with a goal that names a zone the level lacks. It was written first and failed for the mode mission.
- **A warning of the level's changes let the campaign's go, and the other way round** (arkitekturvakt 1): one flag served two documents. Each now has its own, set when it is warned of and cleared by its own next change. `EditorCampaignTest.aWarningOfTheLevelsChangesDoesNotLetTheCampaignsGoNorTheOtherWayRound`, written first and seen to fail, has both changed at once: a warning of the campaign and then a level opened, a warning of the level and then a new campaign, and the editor left.
- **A mission file that is not there hid what the format refuses in the same field** (arkitekturvakt 3): a mission with an empty path was listed only as a file that is not there, which does not stop the saving, while the format refuses it. The format's message is now left out only where the check has listed something the format refuses too. The seeded comparison draws missing files and empty paths as well, and asserts that the format refuses a campaign exactly when the check lists something other than a missing file, and that each missing file is listed.
- **Turning off one of several missions that open a mission was asserted nowhere** (kravrevisor 2): now in `CampaignDocumentTest` and in `EditorCampaignTest`.
- **The window's list after a change of the mission alone was asserted nowhere** (kravrevisor 3): `EditorCheckListTest` now turns an object of a goal off and on in the goal's own row and reads the list each time.
- **`EditorSession`'s Javadoc** (arkitekturvakt 2) now says in its class comment what is the campaign's while its tool is in hand and what stays the level's, and at Undo, Redo, Save, the buttons, the title, the panel's rows and `showProblem`. **`CampaignDef`'s** (arkitekturvakt 4) no longer says that a campaign's missions are among the game's files only. **`CampaignDocument`'s** (Notering 9) names the null name, the change that is no step, and all that the format refuses.
- **The tool's constants** are private (Notering 8).

**Planted for these,** each alone and in a form that compiles, as above: the reviewer's three survivors again, P1 (turning one opener off turns them all off), P4 (the window's list not made again when only the mission changes; first planted without the brackets the build asks for) and P7 (a start point's problems dropped with a whole mission in hand), and five for the fixes: R1 (an unfinished mission leaves the start point judged by nothing), R2 (so does no mission), R4 and R5 (a warning of the one lets the other go, each way), and R6 (a missing file hides the format's refusal). All eight are caught: P1 by `CampaignDocumentTest` and `EditorCampaignTest`, P4 by `EditorCheckListTest`, P7, R1 and R2 by the new test of `CheckOfModesAndGoalsTest` (R2 also by `MissionDocumentTest`), R4 and R5 by the new test of `EditorCampaignTest`, R6 by the two tests of `CampaignCheckTest`. With them the part has 51 planted faults, 50 caught.

**M6, said more exactly** (kravrevisor 5): a race without a gate not listed by the editor's own rule changes nothing only while the format has no earlier problem with the level, since the format stops at its first. No test shows the case where it has one.

**Left, and said:**

- **Own and shipped missions share the folder name `missions/`** (arkitekturvakt 6, who ran it: the shipped `missions/prov.json` saved as one's own under the name `prov` gives the same path in the player's files, and the campaign tool then offers only the game's). It is question 1 below, and the reviewer's advice is to decide it in this wave, with a folder name of their own for own missions as `banor/` is for levels, and a test that no folder of own files is the folder of a shipped path. Not changed here: `0071` chose the folder, and moving it is a decision about files players may already have.
- **The list of missions to add is looked for when the tool is taken in hand,** not when a mission is saved with the tool in hand (arkitekturvakt 7); taking the tool again shows it.
- **`CampaignProblems` tells the format's rule a second time, in the builder's words** (arkitekturvakt 5), and knows the format's message by its shape, `source: field: text`. The seeded test ties the two; the reviewer proposes that the format list its problems as data, so that the editor reads no message. Not done: it changes `format.api` for the level and the mission too.
- **Who may open a mission is worked out in three places** (arkitekturvakt 10): the format, the document's change and the page's list.
- **"Texter"** is read as the campaign's name and its description, the two texts the format has (kravrevisor 7); it is question 8 below.
- **Tests that show only the headline of their requirement** (kravrevisor 8): the check's and the document's tests carry FX_R11.19 for the parts of the tool they hold up, as W5's did for FX_R11.12.

**FX_R11.12 stays `klar`,** now with the start point judged in every mode and shown so. **FX_R11.19 stays `klar`.**

## Questions for the customer

1. **The player's own missions and campaigns in the game** (0071's question 1, still open): should the setup offer them, with a choice of campaign? If so, own missions need a folder name of their own, as own levels have, or another way to tell them from the game's; see the two sections above.
2. **Undo, Redo and the check's list follow the tool in hand:** with the campaign tool they are the campaign's, otherwise the level's. Saving the campaign is a button of its page, and the tool bar's Save stays the level's. Is that the wanted division, or should the campaign have a window of its own?
3. **A campaign's file name is made from its name** the first time it is saved, and a name another own campaign's file has is refused. Should the builder type a file name instead, as for a level?
4. **A first mission that waits for a later, open one is refused,** because the campaign format asks that a mission be opened only by missions listed before it (`0070`); the game itself would open it. Is the format's rule wanted, or should the order shown and the order of unlocking be free of each other?
5. **A mission removed from a campaign stays named by the missions it opened,** which the check lists until the builder turns the name off. Should removing it also take it out of what opens the others?
6. **The key 1** takes the campaign tool, since every letter is taken. Is a digit acceptable, or should the tool have no key?
7. **0070's question 2** ("any one of several" opening a mission) is not built here either: the page offers what the format has, all of the missions named.
8. **"Texter"** in FX_R11.19 is read as the campaign's name and its description. Are other texts meant, such as a text shown when the campaign is finished?
9. **A level made for missions only, with no whole mission in hand,** has its start point judged with one ship and the engine of the tuning values (see the reviews' addendum). Is that the right ship to judge with before the mission says which?

## Images

No reference image is installed by this part. Rendered with `./gradlew :client-gdx:renderProbe` and compared pixel by pixel with the images of the part's starting point (`4dcb271`):

- **`editor-campaign.png` is new,** without a reference: the campaign tool on the first shipped campaign, its two missions in order, each with what opens it and its buttons, the list that adds a mission, and the two buttons.
- **`editor.png` and `editor-mission.png` change,** each in the same four places and nowhere else (15 598 of 921 600 pixels):
  - the tool bar's second row has the button `Kampanj` at its end;
  - `Provkropp` has moved from the end of the second row to the third, before `Provspela här`. The tool bar had three rows already;
  - the help line names `1 kampanj` after `J uppdrag`, so its second line ends `Ctrl+D kopiera` and its third begins `Delete ta bort`.
  The canvas, the panels and the overview map do not move. `editor.png` differed from its reference image before this part (`0071`) and still waits for the image review.
- **No other probe image differs.**

## Addendum 2026-12-03: merged onto the tutorial part (`0073`)

This part was built beside `0073`, which removed `GameData.MISSIONS` and moved the test campaign to the test kit. At the merge:

- `EditorModel.open` counts the game's missions from `data.missionPaths`, as the rest of the editor does since `0073`.
- The campaign tool's tests take the tests' game's missions from `GameSessionTest.MISSIONS` (those the test campaign lists) and read files as the tests' game does (`GameSessionTest.file`). In the tests' game the test campaign lies under the shipped campaign's path, so the file list names that path.
- A new test, `theCampaignTheGameShipsWithOpensInTheToolWholeWithEveryMissionItLists`, opens the campaign the game ships with, Stjärnvägen, in the tool: it opens with nothing to remark on, lists every mission, leaves none to add, and a new campaign is offered every one of them.
- The probe's `editor-campaign.png` now shows the shipped campaign. No reference image is installed; the image review at the W7 gate judges it.

## Addendum 2026-12-03: the campaign's page fits its panel (the W7 image review, H2)

Changes `clientcore.api`: `EditorSession.opened()`, new; `EditorSession.title()` names the campaign while its tool is in hand; `ScreenLayout.EDITOR_PANEL_WIDTH` (`ScreenLayout` is `0070`'s, addendum of the same day). The rows of the campaign's page are unchanged: what changed is how `client-gdx`'s property panel lays a row out.

**What was wrong.** The image review of the W7 gate (`docs/waves/W7/bilder-grind.md`, H2) rejected `editor-campaign.png`: each mission's row "Öppnas av" had one box for each other mission of the campaign, all on one line, in a panel 400 pixels wide that does not scroll sideways. With eleven missions two or three boxes showed, and from mission 5 on the ticked one was outside the panel, where it could be neither seen nor clicked. Mission names with their files were cut too. The tests went through `EditorSession` and asserted the rows, not where the panel puts them. The line above that says the page fits "for the shipped campaign of two missions" was true of two.

### Decisions

- **The fault is the panel's, and so is the fix.** A row of choices (`Kind.CHOICES`) is any set of a list, each on or off: the campaign's "Öppnas av", and also a level's modes, the groups a wave sends, the waves that send a group and the objects a goal names. All of them were laid out as boxes on one line. The row itself says the right thing, so the page keeps its rows, and the panel lays out any row so that it fits:
  - **boxes that do not fit beside their label stand under it,** on as many lines as the panel's width needs, each line laid out by the boxes' own widths, as the tool bar's rows are since the W6 gate. Boxes that do fit beside the label stay there, so a short row looks as it did;
  - **a box whose own word is wider than the panel** is as wide as the panel and shows its word cut, with `...`;
  - **a text that is only shown** (`Kind.INFO`) is broken onto lines in its place: a mission's name with its file, and a file name with no space in it, which is broken where the line ends;
  - **a list to choose from** (`Kind.CHOICE`) is no wider than its place and shows its chosen word cut with `...`; the list that drops down shows the words whole, and libGDX moves it to the left when it would pass the window's right edge.
- **The panel lays its rows out by its width,** which it knows once the window has been laid out: the first frame of a page is laid out as before and the next one fitted. So that the panel has one width and not two to go between, the scroll bar of the panels keeps its place also when the panels are short enough not to need it.
- **What the page can do is as it was:** each mission is opened by any set of the campaign's other missions, never itself; a name that is no mission of the campaign is offered so that it can be turned off; the check's rules are the check's. No row, path or word of the page changed, so `EditorCampaignTest` and `TextWalkTest` are as they were for it.
- **The page grows with the square of the campaign.** Each mission has a box for each other one, three to a line with the shipped names: four lines for each of eleven missions, and thirteen for each of forty with names of that length; a box whose word fills the panel stands alone on its line. Everything is reachable by scrolling the panel, and nothing is cut, but a long campaign makes a long page. A list to pick from would grow with the campaign and no faster; that is question 10.
- **The title and the list of files name the campaign** (N6 of the same review). With the campaign tool in hand and a campaign in it, the window's title is the campaign's: `Editor: kampanjen Stjärnvägen, campaigns/stjarnvagen.json`, with `(ändrad)` when it has changes and `inte sparad` in the file's place before it has one. With any other tool the title is the level's, as before. The list of files at the top of the panel shows the file last asked for (`EditorSession.opened()`), whoever asked: it showed the first level's name whenever a file was opened some other way than by the list itself, as in the probe. After that the list is the player's to choose in.
- **The help line keeps a key with what it does** (N5): the one space between them is not a place to break the line at, so the line no longer ends with `J` and begins the next with `uppdrag`. This is the panel's too (`EditorScreen`): the text is unchanged.

### The guard

- **Where the widgets land is measured where they are laid out.** libGDX's widgets place themselves, with a skin's frames and a font, and that needs the graphics card's window. So the render probe measures: for each editor window it draws, laid out at 1280 by 720 and once more at 1024 by 640 (`0070`'s smallest window), it asks the window what is cut (`EditorScreen.cut()`): a widget of the property panel whose right edge passes the panel's, and a button, the title, the status line or the help that passes the window's. It writes the answer to `layout.txt`, and `EditorLayoutRenderTest` (tag `render`, so in `check`, not in `quick`) fails on any line that is not "nothing cut". The pages measured are the probe's: a body's properties, a goal of the mission tool, the campaign tool on the shipped campaign, and the campaign tool on a campaign of forty missions with long file names.
- **In `client-core`, what the panel cannot break is measured in the font** (`EditorPanelFitTest`, in `quick`): for the shipped campaign and for one of sixty own missions with long names, no row's label, no button's word and no box with the beginning of its word is wider than the panel's 400 pixels less its scroll bar, by `TextMetrics`. It takes the widgets' frames as allowances written in the test, so it is a first line, not the measure: the measure is `layout.txt`.
- **Not covered:** the lists that drop down; the panel's other pages with rows of many boxes (a goal that names many objects, a wave of many groups), which the panel now lays out the same way but no probe page shows; windows smaller than 1024 by 640; and the picture itself, which the image review judges.

### What the tests show

- `EditorCampaignTest` and `TextWalkTest`: unchanged, and passing: the page's rows are what they were.
- `EditorPanelFitTest`: the guard above; and the title and the file last asked for, through `EditorSession`: nothing asked for at first, the campaign's line once it is opened, the title naming the campaign and its file, a change shown, the level's title with another tool in hand, a new campaign without a file, and a level asked for next.
- `EditorLayoutRenderTest`: nothing cut in any of the eight windows measured. It carries FX_R11.19 for the part of it that it shows: that what opens each mission of the shipped campaign, and of a long one, stands inside the panel in the window, where it can be reached.

**FX_R11.19 stays `klar`.** The image review found that the unlocking of mission 5 and later could not be set in the window. The page's logic was whole and is unchanged (`EditorCampaignTest`); that every box of every mission now stands inside the panel is measured in the window as it is laid out (`EditorLayoutRenderTest`, in `check`). Not shown by any test, as before: a person working the page with a mouse.

### Planted faults

**No row of the table above changed:** its faults are planted in the document, the check and the tool's rows, which are as they were, and the tests that catch them are unchanged. Three more were planted for this addendum, each alone and in a form that compiles, and put back:

| Fault | Planted | Caught by |
|---|---|---|
| L1 | the panel puts a row's boxes on one line whatever their width, as it did | `layout.txt`: 3,628 lines of widgets past the panel's edge, the shipped campaign's among them (`missions.0.after: a widget ends 432.0 of 383.0`), which `EditorLayoutRenderTest` fails on |
| L2 | the title is the level's with the campaign tool in hand | `EditorPanelFitTest.theTitleAndTheFileLastAskedForNameTheCampaignWhileItsToolIsInHand` |
| L3 | the file asked for is always taken to be the first | the same test |

### Questions for the customer

10. **"Öppnas av" as boxes or as a list.** The boxes are kept and wrapped onto lines, so every other mission is one click from on or off and all are in view; the page then grows with the square of the campaign. Should it be a short text of the missions chosen with a list to add or take one away, which stays short however long the campaign is?
11. **The window's title is the campaign's while its tool is in hand,** and the level's otherwise. Is that right, or should the title always name both?
12. **The panel is 400 pixels wide in every window.** In a window wider than 1280 the canvas takes the room. Should the panel grow too?

### Images

No reference image is installed. Rendered with `./gradlew :client-gdx:renderProbe`:

- **`editor-campaign.png`** changes: each mission's boxes stand under "Uppdrag n: Öppnas av", three to a line, all ten in view with their names whole; the mission's name and file stand whole on one line; the title names the campaign and the list of files shows it.
- **`editor-campaign-long.png`** is new: the campaign tool on forty missions whose files have long names and are not there.
- **`editor.png` and `editor-mission.png` change,** though both were approved at the W7 gate: the help's first line now ends `U grupp` and its second begins `J uppdrag` (N5), and in `editor-mission.png` the list of files shows `missions/ovningen.json (uppdrag)` where it showed the first level (N6). Nothing else of them moves: wrapping the texts shown and letting the lists shrink moved no pixel of either, by their SHA-256 before the two notes were mended. They come back to the image review.

## Addendum, 2026-12-03: the second audit, the words of the row "Öppnas av" (FX_R11.19)

The second requirements audit at the W7 gate (`docs/waves/W7/krav-runda-2.md`, note 7) planted one fault in the campaign tool that passed every test: the value of the row "Öppnas av" naming every other mission of the campaign and not those chosen. The tests read the row's boxes, which is what the window draws. **No code changed.**

`EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved` now reads the row's own words too: `ingen` with none chosen, the one mission chosen, both when both are, and the one left when one of two is turned off.

**Planted again** with the audit's own text (its `scope3.py`), `:client-core:test --tests '*EditorCampaignTest*'` run, and the file put back.

| The audit's fault | Where | Caught by |
|---|---|---|
| C19m the row's value names every other mission, not those chosen | `CampaignTool.missionRows` | `EditorCampaignTest.aCampaignIsPutTogetherInTheEditorWithItsOrderItsUnlockingAndItsTextsAndSaved` |

The audit's other fault that passed here, K12e (the editor's own rule for a level without a start point removed), is equivalent, as the audit says: the format's check lists the same words. Nothing was done for it.
