# W7, part B, missions built in the editor: audit of the requirements set to done

Auditor: the builder of part B, following `kravrevisor`'s method on its own work, as the order for the part asks. 2026-12-03. Commits `aebd6e1` to `039de6f`, compared against `64b6faf`. A builder auditing its own work is no independent reader; the customer's `kravrevisor` should read it again at the gate.

## What was checked

- **Run:** `./gradlew quick` passes (`kravCheck: 409 requirements, 210 done, 291 cited by tests`); `docs/krav/matris.md` lists each requirement below with its tests.
- **Requirement texts:** `git diff 64b6faf HEAD -- docs/krav/krav.yaml` changes only `status:` lines; every test still cites the text it was written against.
- **Read:** each requirement's whole text, and every test that cites it: `EditorMissionTest`, `MissionFormsTest`, `TestPlayPanelTest`, `CheckpointPlayTest`, `TextWalkTest` (client-core); `MissionDocumentTest` (editor-core); `MissionByHandTest` (sim); `MissionFieldsTest` (format); `ReplayTest` (session).
- **Planted faults:** 37 faults, one at a time, in a copy of the tree with the test results cleared before each run (the table is in ADR 0071's last addendum). One did not compile and was planted again in a form that does; of the 36 that compile, 35 failed a test. Two needed stronger tests first: the damage counting only the shield's loss passed until the test's blast reached the hull, and no test showed a group chosen by a click on a ship until one was added. The one left changes nothing (finding 4).
- **Not checked:** how the forms and the panel look in motion and feel to use with a mouse and keys; whether a person can build a mission with them. That is the wave's human check ("Bygg ett eget uppdrag med tre mål och två händelser"), which no one has done.

## Requirements set to done

| Requirement | Text, in short | Verdict |
|---|---|---|
| FX_R11.11 | goals and events built in forms with drop-down lists; objects chosen by clicking them in the level | shown |
| FX_R11.21 | the test play's panel: events set off in order, counters' values, goals' state; an event set off by hand | shown |
| FX_R11.16 | the test play shows time, fuel, top speed and damage, as a basis for star limits and records | shown (note 1) |
| FX_R11.28 | a test play can start from a checkpoint with its saved mission state | shown (note 2) |
| FX_R10.12 | goals and events name objects by their editor names; a rename follows; a removal is warned of | shown (note 4) |
| FX_R01.11 | missions can be built in the editor without programming | shown (note 3) |
| FX_R10.14 | nothing in a mission requires programming | shown |
| FX_R11.22 | the editor's tool composes groups of ships that an event can send in | shown |

How each is shown:

- **FX_R11.11:** `EditorMissionTest.goalsAndEventsAreBuiltIn…` chooses a goal's type among the format's nine words in the format's order, a zone by a click (and a pad refused), a list of objects clicked in and out, a group by a click on one of its ships, a trigger's zone and an explosion's place by clicks, a condition's level of difficulty from its list, and saves the mission, which reads back equal. `MissionFormsTest` makes every type of every part in the forms alone. Faults F1–F9, F6b and G1 were each caught.
- **FX_R11.21:** `TestPlayPanelTest.thePanelShows…` reads the panel: the events set off in order with their times, goals pending, reached, failed and hidden with progress, counters, flags, timers, and an event chosen with F7 and set off with F8, marked "för hand", whose actions are seen done. `MissionByHandTest` shows the command in the simulation. Faults P1–P9 caught.
- **FX_R11.16:** the panel's time, fuel burnt, top speed and damage, at the start and after a blast and a burst of thrust, in a mission's test play and a level's. Faults S1–S4 caught.
- **FX_R11.28:** `CheckpointPlayTest` plays past a checkpoint, leaves, and starts from it: the mission's time, counters, goals and checkpoint are those saved, at the level of difficulty saved even when another is chosen now; a mission changed so that the checkpoint comes later is refused with words. Faults C1–C5 caught.
- **FX_R10.12:** the names the mission holds are looked up in the level (`MissionFieldsTest`, and `MissionFormatTest` of the first part); an object, a group, a goal, a text and a counter renamed are renamed where the mission names them, in one step with the level's rename and undone together (`MissionDocumentTest`, `EditorMissionTest`); an object removed is told at once in the status line and listed by the check, whose line takes the builder to the event (`EditorMissionTest`). Faults R1–R4 caught.
- **FX_R01.11, FX_R10.14:** `MissionFormsTest` walks the format's lists and makes each type in the forms, saves, reads back, finds every name in the level and test plays the mission. A type of action added to the format without a form (W2), a type without words (W1) and the mission's page without a field (W3) each fail it.
- **FX_R11.22:** `EditorMissionTest.aGroupComposedWithTheGroupToolIsSentInByAnEventOfTheMission`: two ships put in a group with the group tool, an event of the mission chosen to send the group by a click on one of them, and in a test play the group waits until the event sends it in. Fault G1 caught.

## Findings

### Hinder

None.

### Brist

None open. Two were found and fixed in the part: the damage's test let a count of the shield's loss alone through, and no test showed a group chosen by a click; both are now caught (see above).

### Notering

1. **FX_R11.16, "som underlag för stjärngränser och rekord":** the four numbers are shown. Whether they are the same numbers the star limits judge can be shown only when part A's star limits meet this part; ADR 0071 says the two should take them from one place. The damage is the shield's and the hull's loss; whether the stars count the same is question 6.
2. **FX_R11.28, the ship's place:** the play starts at the moment the checkpoint was saved, the ship where it was then, not moved to the checkpoint's place (question 4). The saved state is the whole state of that moment, which the view's `MissionStatus.checkpoint` shows a part of; a play that no longer reaches the checkpoint is refused (question 3).
3. **FX_R01.11, "byggas i editorn":** a mission is built, saved among the player's own and test played in the editor. The game's setup does not offer the player's own missions yet (question 1); the requirement asks for building, which is shown.
4. **FX_R10.12, one planted fault changes nothing (R5):** the editor's check without its own look-up of the mission's names still lists each missing name, since the simulation's check of the mission, which it runs next, says the same with the same words. The look-up still matters when the mission's start cannot be flown (the simulation's check is then not reached); no test shows that case.
5. **The texts of the forms** were reached in both languages by the text walk, which now builds a goal of every type, an event with every trigger, condition and action, and test plays a mission with its panel and a checkpoint; that shows each word comes from its language's file, not that it reads well.
6. **README:** "Det här fungerar" makes no claim about missions or the editor's forms; none was added. ADR 0071 claims only what the tests above show, and names what is not shown: the look and use of the forms and the panel by a person.

## Requirements this part touched and did not set to done

| Requirement | Status | Why |
|---|---|---|
| FX_R11.12 (W5) | pågår | Gains a test of its part about goals that name missing objects; its other parts are W5's |
| FX_R11.19 | planerad | Campaigns in the editor: part A builds the campaign format first |
| FX_R10.09 | pågår | Whether a destroyed ship's return should also restore the mission's state is ADR 0067's question 2 |
