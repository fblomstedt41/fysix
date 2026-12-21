# W7, part B, missions built in the editor: architecture review

Reviewer: the builder of part B, following `arkitekturvakt`'s method on its own work, as the order for the part asks. 2026-12-03. Commits `aebd6e1` to `039de6f` on top of `64b6faf` (branch `w7`), checked against `docs/adr/0071` and its addenda, `docs/arkitektur/granssnitt.md`, `docs/arkitektur/moduler.md` and `CLAUDE.md`. A reviewer who built the part is no independent reader; the customer's `arkitekturvakt` should read it again at the gate.

## State per module

- **format:** `MissionFields` is new in `api`, with Javadoc on every public member; `MissionChecks` now reads its table for the fields a type uses, the words of an option or comparison, and what a field names, so there is one table and not two (the W7 review's finding 4 asked for no rule written twice). `Formats.writeMission` is new. The mission format stays version 1, and no file of the repository changed. **In order.**
- **sim:** `Command.SetOffEvent` is new, an addition to a sealed interface that ADR 0014 allows. In `internal`, `Mission` keeps the events set off by hand for one step only (`byHand`, cleared at the start of `step`), so nothing of it reaches the state sum; `World` refuses the command, before anything changes, when the match is no mission or the event is not the mission's. No `Math`, hash collection, clock or thread in the changed files (searched). `DeterminismTest`, `MatchDeterminismTest` and the replay sample pass unchanged: no reference sum moved. `./gradlew labb`: 65 of 65 requirements, 6 of 6 guide values. **In order.**
- **session:** `Replay` refuses a step that holds `SetOffEvent` rather than the recording format growing a line nobody writes (test plays and missions are not recorded). **In order;** see note 3.
- **editor-core:** the mission is part of the document's `State`, so that an edit of the level that renames what the mission names, and its undoing, are one step. `MissionEditor` in `internal` sets fields by path, gives parts other types, adds and removes entries, and renames, all by `MissionFields`. `EditorDefaults` reads the mission template; `LevelCheck.check(level, mission, play)` adds the mission's problems. The static maps of `MissionEditor` are final and unmodifiable; `archtest`'s rule for `editor-core` passes. **In order.**
- **client-core:** `MissionRows` (the forms and the clicks), `MissionTexts` (every key written out), `TestPanel` (the test play's panel), and changes in `EditorModel`, `EditorPointer`, `EditorCanvas`, `GameMatch` and `GameFlow`. `clientcore.api` gains `Tool.MISSION`, `Kind.BUTTON` and `EditorSession.mission()`. Every choice of the forms comes from the format's lists (`MissionFields`) or the game's own (`Sound`, the fighter's id, `ShipDef.EQUIPMENT`, `MissionDef.DIFFICULTIES`); no list is copied. The test play reaches the simulation only through `Match.submit` and `Simulation.step`; the wind-forward of FX_R11.28 gives the simulation the recorded `TickInput`s and nothing else. **In order.**
- **client-gdx:** `PropertyPanel` shows a button row as a button; `EditorScreen` lays the tool buttons out in rows no wider than the window. Both are layout, with no `if` about levels or missions. `RenderProbe` (test code) has a new probe image. **In order.**
- **desktop, ai, lab, archtest, build:** untouched (`git diff 64b6faf -- archtest build-logic build.gradle.kts tools` is empty). No rule turned off or weakened.

## Findings

### Hinder

None.

### Brist

1. **The tool bar was wider than the window** (found in `editor.png`, rendered with `./gradlew :client-gdx:renderProbe`): with the tool Uppdrag the one row of 23 buttons needed about 1 330 pixels in a window of 1 280, and scene2d laid the whole window out wider than itself; the right panel's "Öppna", the units and the scroll bar were cut off. **Fixed in `039de6f`:** the buttons go on to as many rows as the width needs, each row a table of its own (`EditorScreen.layoutTools`). Rule to add: a render test, or a test of the window's layout, that the editor's widest row is no wider than its window; not added, since no reference image is installed in this part.
2. **Public API used by nothing** (FX_R18.11): `EditorDefaults.hasMission()` had no caller, and `LevelDocument.missionFileName()` only tests. **Fixed in `039de6f`:** the first is gone; the second names the mission's file in the editor's title.

### Notering

3. **The recording format and the new command.** `Replay` refuses `SetOffEvent`. When missions are recorded (ADR 0067 left it for later), the format will need a line for it, with the event's name written so that a name with spaces survives (a mission's ids may hold spaces; tuning names may not).
4. **`EditorSession.mission()` is used only by tests,** as `EditorSession.level()` already was. Both read what the window does not need; they are kept as the session's view of what it edits.
5. **Two lists of a level's groups.** `MissionFields.Among.GROUPS` lists the groups the level's computer ships carry, as the format's check demands of a mission; `EditorModel.groups` also lists the groups a wave sends that no ship carries. A wave may name a group with no ship; a mission may not. The difference is the format's rule, not a copy; ADR 0066's note N4 foresaw that events would need groups.
6. **The test play keeps every step's input** (`GameMatch.played`), for a checkpoint. A test play of ten minutes keeps 72 000 small records, a few megabytes. The wind-forward runs in one frame.
7. **The panel's keys F6, F7 and F8 are written in `TestPanel`**, not in the settings, and cannot be rebound (question 5 of ADR 0071).
8. **A field added to the mission itself:** a field added to `MissionDef` that is a record other than `Start` needs a line in `MissionRows.missionRows` to be walked; a field of another type appears by itself. ADR 0071's last section says what the meeting with part A needs.
9. **The editor's file box** at the top of the right panel shows the first file of the list, not the one open (seen in `editor-mission.png`). It was so before this part.

## What I checked

- **Build:** `./gradlew quick` passes at `039de6f` (`kravCheck: 409 requirements, 210 done, 291 cited by tests`), with Javadoc's checks. I did not run `./gradlew check`: its render test of `editor.png` fails until a new reference is installed, which this part does not do.
- **Decision notes:** every commit that changes an `api` package has ADR 0071 in it (the hook demands it); `granssnitt.md` and `moduler.md` are updated in the same commits.
- **Determinism:** searched the changed files of `format`, `sim` and `editor-core` for `Math.`, hash collections, `Set.of`, `Map.of`, `Random`, threads and the clock: none (`LinkedHashMap` and `LinkedHashSet` only).
- **New public members:** each listed by `git diff 64b6faf HEAD -- '*/api/*.java'`, and each searched for a caller outside tests (finding 2, note 4).
- **Images:** every probe image rendered at `039de6f` compared pixel by pixel with those rendered at `64b6faf`: only `editor.png` differs; `editor-mission.png` is new. Looked at both.
- **Not checked:** the window worked by hand with a mouse; the flight lab's review by `flyglabb-domare` (the physics is untouched, and the lab passes).
