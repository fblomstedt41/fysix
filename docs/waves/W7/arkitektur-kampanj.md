# W7, campaigns put together in the editor: architecture review

Reviewer: `arkitekturvakt`, 2026-12-03. The four commits after `4dcb271`: `1f2abd4` (format), `69bd3d4` (editor-core), `6101546` (client-core), `11bf020` (tests, requirements), checked against `docs/adr/0074` (read whole), `0070` and `0071` where `0074` leans on them, the lines of `0064` and `0069` on `HomeFiles` and `EditorSession`, `docs/arkitektur/granssnitt.md`, `docs/arkitektur/moduler.md` and `CLAUDE.md`. I changed no file except this report.

**Result: no Hinder. Three Brist, six Notering.** The module boundaries hold. The one fault that loses work is in the window's logic, not in the boundaries (finding 1).

## What I did

- **Read:** the whole diff of production code (`CampaignChecks`, `Formats`, `CampaignDocument`, `CampaignCheck`, `Problem`, `CampaignEdits`, `CampaignProblems`, `CampaignTool`, `EditorModel`, `MissionRows`, `EditorSession`, `HomeFiles`), `DataChecks.campaign`, `Checks.failed`, `ArchitectureRules`, `ArchitectureTest`, `tools/hooks/pre-commit`, `HomeDirectory.write` and `list`, and `CampaignCheckTest`. Of the other tests I read only the set-up and the test of unsaved changes in `EditorCampaignTest`.
- **Ran:** `./gradlew quick` once: `BUILD SUCCESSFUL`, 85 tasks, 2 executed and 83 up to date. No test ran in that build: Gradle judged the stored results current. Those results are from 12:45 to 12:57 the same day and show `CampaignFormatTest` 6, `CampaignCheckTest` 9, `CampaignDocumentTest` 6, `EditorCampaignTest` 8, all passing. Then `./gradlew :archtest:test --rerun`, which did run: 27 tests, none failed.
- **Ran, outside the worktree:** two small programs compiled against the worktree's built classes (in the scratchpad, folder `arkitekturvakt-kampanj-7f3a`). They drive `EditorSession` and `CampaignCheck` as the tests do. Findings 1, 3, 6 and 7 quote what they printed.
- **Ran:** `javap` over the four new classes of `editor-core`, to list every library type they use.
- **Not checked:** the images (for `bildgranskare`); whether the tests show the whole of FX_R11.19 and FX_R11.12 (for `kravrevisor`); the 43 planted faults of `0074`, which I did not plant again; `./gradlew check` and the render tests; how the page is to use. I did not read the other decision notes.

## State per module

- **format:** `CampaignChecks.structure` is a one-line public face of `DataChecks.campaign` (`CampaignChecks.java:25`), and the reader now calls it (`Formats.java:307`), so there is one check. `writeCampaign` refuses another version and writes what it is given (`Formats.java:321`). Version and data files unchanged. Both have Javadoc. **In order**, but for one line of `CampaignDef`'s Javadoc (finding 4).
- **editor-core:** `CampaignDocument` and `CampaignCheck` in `api`, `CampaignEdits` and `CampaignProblems` in `internal`. The document saves only through the format's check and writer (`CampaignDocument.java:236-238`). The new classes use `String`, `List`, `ArrayList`, `Deque`, `ArrayDeque`, `Iterator`, `Collection`, `Predicate`, two exceptions and byte streams, and nothing else from the library; their only static fields are two final constants. **In order as to the rules.** The check restates the format's rule; it is sound today, with one hole (findings 3 and 5).
- **client-core:** `CampaignTool` holds the page, the files and the saving; the rules of a campaign are asked of the document and the check. `clientcore.api` gains one enum constant and Javadoc; no method is added or changed. `HomeFiles` is unchanged but for its class comment. **Two Brist:** the warning of unsaved changes (finding 1) and `EditorSession`'s Javadoc (finding 2).
- **client-gdx, desktop:** no production change (`git diff --stat` shows only `RenderProbe` in test code). The window passes keys, rows and the file list through without knowing the tool (`EditorScreen.java:108, 137, 225, 365`). **In order.**
- **Build, archtest, hooks:** `git diff 4dcb271..HEAD` touches no file under `archtest/`, `build-logic/`, `tools/`, no `*.gradle.kts` and no config. The diff adds no `@Disabled`, `@SuppressWarnings`, `assume…` or formatter switch. **No rule is switched off or weakened.**

## Answers to the seven questions

1. **Decision note in every commit that changed an `api` package: yes.** `1f2abd4` (`format.api`), `69bd3d4` (`editorcore.api`) and `6101546` (`clientcore.api`) each carry `docs/adr/0074`, `granssnitt.md` and `moduler.md`; `11bf020` changes no `api`. The addenda follow the rule for them in `docs/adr/README.md`. `granssnitt.md` rows 25, 38, 51 and 52 and `moduler.md` say what the code does. What they and the Javadoc leave out is in findings 2 and 4.
2. **Logic in the right module: yes, with remarks.** Nothing in `CampaignTool` or `EditorModel` decides what a campaign may be. What `client-core` decides is about files, which `CampaignDocument`'s Javadoc gives to the program: the file name a name makes, a taken file refused, and the game's mission winning over an own one of the same path (`CampaignTool.java:100, 195-204`). `CampaignProblems`: see findings 3 and 5. In short, it is sound today, the seeded test is the right tie for what it claims, and it is not enough for one case.
3. **Unused code: none at HEAD.** Every public method of `CampaignDocument`, `CampaignCheck`, `CampaignChecks` and `Formats.writeCampaign` and every method of `CampaignEdits` and `CampaignProblems` has a caller in production code, and so has every member opened in `EditorModel` and `MissionRows`. All 45 new texts are read by `CampaignTool` or `EditorModel`. No dependency was added. `CampaignDocument` and `CampaignCheck` had no production caller for one commit (`69bd3d4`), inside the part. Seven constants of `CampaignTool` are wider than their use (finding 8).
4. **Determinism rules for `editor-core`: kept, and covered.** `editorLogicComputesTheSameEverywhereAndKeepsNoStaticState` (`ArchitectureTest.java:122-129`) applies all six rules to the package root `…editorcore..`, so a new class is covered without being named; it passed in the fresh run. `javap` shows the same (above).
5. **`HomeFiles`: unchanged but for the class comment** (`HomeFiles.java:8-9`); the four methods and their Javadoc are untouched, which is what `0064` froze. `campaigns/` is handled as `missions/` is: listed, filtered on `.json`, read and written through the four methods; `HomeDirectory.write` makes the folder (`HomeDirectory.java:53`). It differs from own levels, which have a folder name of their own (`banor/` against `levels/`). **I agree that the shared name `missions/` is a real problem**, and it is closer than `0074` makes it sound (finding 6).
6. **Documentation:** `CampaignDocument` and `CampaignCheck` can be used from their Javadoc, with three small gaps (finding 9). The modal behaviour is stated at `Tool.CAMPAIGN` and at `problems()`, but not where a caller of Undo looks, and the class comment now says something untrue (finding 2).
7. **`./gradlew quick` passes**, with the reservation above that its tests were up to date and did not run again. No rule switched off or weakened.

## Findings

### Hinder

None.

### Brist

1. **A warning about the level lets the campaign go without a word, and the other way round.**
   - What: the editor has one flag, `warned`, for two documents. `mayDiscard(level, campaign)` warns only when `!warned`, and otherwise lets go whatever it was asked about (`EditorModel.java:136, 1357-1373`). A warning given for one document is taken as given for the other.
   - Checked, by running `EditorSession` with both the level and the campaign changed:
     - New campaign pressed: `Kampanjen har ändringar som inte är sparade…`. Then a level opened (`open(0)`): `Öppnade levels/tvillingarna.json.` The changed level is gone, never warned of.
     - `Command.NEW`: `Banan har ändringar som inte är sparade…`. Then New campaign pressed: empty status, the campaign's mission rows gone from 1 to 0.
     - `Command.NEW` (warns of the level), then `Command.LEAVE` once: the editor is left. The campaign was never named.
   - Where: `EditorModel.java:1357-1373`; the callers `392`, `452`, `1147`, `1152` and `CampaignTool.java:497`.
   - Why it matters: unsaved work is lost. `0074` says changes are "warned of once … before a new campaign or another one opened takes the campaign's place, and before the editor is left", and `EditorSession.open` says "With changes not saved, the first time only warns" (`EditorSession.java:449-450`). Before this part there was one document, so one flag was enough.
   - Why the tests miss it: `EditorCampaignTest.aCampaignWithChangesNotSavedIsWarnedOfOnceBeforeItIsLetGo` (lines 535-575) never has both changed at once.
   - Fix: remember what was warned of, not that something was: let go only what the last warning named.
   - Rule to add: a test with both changed that goes through the three sequences above and asserts a warning naming what is about to be lost.

2. **`EditorSession`'s Javadoc does not say that Undo, Redo and Save depend on the tool, and its class comment is no longer true.**
   - What and where (`client-core/…/api/EditorSession.java`):
     - line 12: "every change goes through the level document, so that it can be undone". A campaign's changes go through `CampaignDocument`.
     - lines 151, 153: `Command.UNDO` "Undoes the latest change", `REDO` likewise. With the campaign tool in hand they are the campaign's (`EditorModel.java:399-415`). `Tool.CAMPAIGN` says so (lines 131-136) and links to them; they do not say it themselves, nor does `buttons()`, whose `enabled` follows the campaign (`EditorModel.java:275-276`), nor `key`.
     - line 149: `Command.SAVE` saves the level also with the campaign tool in hand; the campaign is saved by a row of its page. Only `0074` and a help text say so.
     - line 219: `title()` shows the level's file while a campaign is in hand.
     - line 405: `properties()` says the rows are "made from the level format's schema"; line 42 (`PropertyRow.path`) names the group tool's rows only. The campaign's page is not mentioned at either.
     - line 506: `showProblem` does nothing for a line of the campaign's (`EditorModel.java:1604-1610`); not said.
   - Why it matters: `CLAUDE.md` asks that `api` be usable from its Javadoc. One who wires a button to `Command.UNDO` reads that constant, not another enum's.
   - Fix: one paragraph in the class comment (two documents; which commands follow the tool; where the campaign is saved), and a clause at `UNDO`, `REDO`, `SAVE`, `properties()` and `showProblem`.

3. **The check hides the format's refusal behind a missing mission file, the one message that does not stop the saving.**
   - What: `CampaignProblems.failed` drops the format's message when any message already listed is about the same field (`CampaignProblems.java:50-60`). "There is no mission file" is listed at `missions[n].mission` (line 99), the field of two of the format's refusals, and is itself no refusal.
   - Checked, by running: `CampaignCheck.check` of a campaign whose one mission has an empty path, with no files, gives only `campaign: missions[0].mission: there is no mission file ''`. `CampaignChecks.structure` refuses the same campaign with `campaign: missions[0].mission: the mission's file`. So the list shows a problem that "does not stop the saving", and the saving is stopped.
   - Reach: only through the public `CampaignCheck.check` with a campaign made by hand. `CampaignEdits.added` refuses an empty path (line 56) and the reader refuses such a file, so the window cannot get there today. Any rule the format later puts on `missions[n].mission` would be hidden the same way whenever the file is also missing.
   - Why it matters: `CampaignCheck`'s Javadoc promises "All but the first stop the campaign being saved" and lists "the first thing the format refuses besides" (`CampaignCheck.java:21-26`).
   - Why the seeded test misses it: it gives the check every file (`CampaignCheckTest.java:246`), and draws no empty path.
   - Fix: leave the file message out of what counts as "already said".
   - Rule to add: widen the seeded test. Draw missing files and empty paths too, and assert: the format refuses the campaign exactly when the check lists a message other than "there is no mission file".

4. **`CampaignDef`'s Javadoc says a campaign names missions "among the game's files"** (`format/…/api/CampaignDef.java:8, 26`). Since this part the editor writes campaigns that name the player's own missions (`CampaignTool.java:99-103`). The format's own documentation should say what a path may now mean, or say that it does not yet say (see finding 6). One line, but in `format.api`.

### Notering

5. **`CampaignProblems` is a second telling of the format's rule. It is sound today.** My answer to the question asked:
   - **Sound:** every message of the check's own, except the missing file, is a case the format refuses: listed twice; a locked first mission (nothing is before it); itself; outside the campaign; a ring (some member is always opened by one not before it); listed after. I went through `DataChecks.campaign` (lines 377-415) case by case. And whatever the format refuses is listed, either as the check's own message in that field or as the format's. So "nothing found exactly when the format takes it" holds for every campaign whose files are there, and dropping the format's message can never empty the list.
   - **The test is the right tie:** `theCheckFindsNothingExactlyWhenTheFormatTakesTheCampaign` draws 2000 campaigns with a seed and fails unless both kinds are drawn (`CampaignCheckTest.java:257`). If the format's rule is loosened, as question 4 to the customer may bring, the check will list what the format takes and this test fails. That is the drift that matters, and it is caught.
   - **Not tied:**
     - the case of finding 3;
     - the words. Line 103 copies the format's "is listed more than once". The comment at line 102 says the copy keeps the format from saying it again, but the comparison is by field (line 55), so the format's words could change and no test would notice;
     - the shape of the message. `where` (lines 63-66) reads `source: field: text` out of `FormatException.getMessage()`, which is the constructor's habit and no promise. If it changed, the format's message would be listed beside the check's own: a double, not a miss, and six tests catch a double (planted fault K9 of `0074`);
     - a refusal hidden for a while: with `after` = `a, a, z` the check lists only "'z' is not a mission of the campaign" while the format says "'a' is named more than once" (run). The builder sees the second once the first is mended. Harmless, but not what "the format's own message, its first only" suggests.
   - **Two ways of doing one thing:** the level's check drops the format's message only when the same words are already listed (`Checks.java:190-195`); the campaign's drops it by field.
   - **Proposal, when the check is next touched:** let the format list its problems as data (field, kind, the name concerned), with `structure` throwing the first. The editor then adds the file check and the words, and reads no message. That is one source. `MissionChecks.references` already lists every problem instead of throwing the first (`MissionChecks.java:66`), though as text, not as data.

6. **Own and shipped missions share the folder name `missions/`: a real problem, and three clicks away.**
   - Checked, by running: the shipped mission `missions/prov.json` opened and saved as one's own under the name `prov` gives `banor/prov.json` and `missions/prov.json` in the player's files. The file list then shows `missions/prov.json (uppdrag)` and `missions/prov.json (eget uppdrag)`. The campaign tool offers only the game's, and nothing tells the builder that the own one cannot be put in a campaign. An own mission takes its level's file name (`EditorModel.java:1302`), so the natural name collides.
   - Why it matters: a mission's path is its identity in a campaign's entries, in `framsteg.json` and in a recording's setup, as `0074` says. Nothing in the game reads own missions yet, so nothing is wrong in play. But every own campaign saved from now on holds paths that do not say whose file they mean, and the meaning is decided later.
   - Where: `GameFlow.java:1153` (`OWN_MISSIONS = "missions"`, decided in `0071`), `CampaignTool.java:94-107`.
   - `0074` raises it as part of question 1 to the customer. My advice: decide it in this wave rather than with question 1. A folder name of their own for own missions, as `banor/` is for levels, costs one constant now and a migration of players' files later. `campaigns/` has the same shape; no campaign is known by its path today, so it does no harm yet, but it should follow whatever missions get.
   - Rule to add once decided: a test that no folder of the player's own files (`GameFlow.OWN_*`, `CampaignTool.OWN_CAMPAIGNS`) is the folder of any path in `GameData.LEVELS`, `MISSIONS` or `CAMPAIGNS`.

7. **The campaign tool's list of mission files goes stale when a mission is saved with the tool in hand.** The list is made only when the tool is taken (`EditorModel.java:468-471`, `CampaignTool.java:94-107`); the tool bar's Save and "save as own" work with any tool and do not make it again (`EditorModel.java:1295`). Checked, by running: after `saveAsOwn("nytt")` with the campaign tool in hand, `missions/nytt.json` is not offered until the tool is put down and taken again. `0074` says the list is "asked for each time the tool is taken in hand", so this is as decided; a builder who saves a mission and looks for it on the page will not find it.

8. **Seven constants of `CampaignTool` are package-private and used only inside it:** `OWN_CAMPAIGNS`, `NEW`, `SAVE`, `ADD`, `FILE`, `NAME`, `DESCRIPTION` (`CampaignTool.java:31-48`). They can be private. `OWN_CAMPAIGNS` also sits apart from `OWN_LEVELS` and `OWN_MISSIONS` (`GameFlow.java:1147, 1153`); when the game comes to read own campaigns the three belong together.

9. **Small gaps in the new Javadoc** (`editor-core/…/api/CampaignDocument.java`):
   - line 51, `create`: a null name throws `IllegalArgumentException` (through `CampaignEdits.named`); not said.
   - lines 15-26: that a change which leaves the campaign as it was is no step is said only on the private `step` (line 148) and in `0074`. `canUndo` depends on it.
   - lines 232-233, `file`: the refusals listed leave out a mission listed twice and a name twice in `after`.

10. **Who may open a mission is worked out in three places.** The format (listed before it), `CampaignEdits.opened` (not itself, not outside; lines 122-126), and the page, which offers every other mission and leaves the mission itself out (`CampaignTool.java:374-380`). The page's rule is the document's, restated so that the choice is not shown; planted fault T2 guards it. If the rule changes after the customer's questions 4 and 5, a method of `CampaignDocument` that lists who may open a mission would keep it in one place.

## What I assume and have not seen

- That the stored test results `quick` relied on belong to the code at HEAD. Gradle compares inputs by content, and the class files are newer than some results, which fits the planted faults having been put in and taken out; I did not run the whole suite again.
- That `0073` belongs to another part: there is no such note in this worktree, and nothing here refers to one.
