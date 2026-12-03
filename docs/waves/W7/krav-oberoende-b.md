# W7, part B (the mission editor) and the merge onto level format 7: independent audit B of the requirements set to done

Requirement auditor (`kravrevisor`), an independent reader, 2026-12-03. Audited: `1fe210e` (the tip of `w7`), compared against `4c7f4c2` (W6's gate). The play side (`docs/adr/0070`, `0073`) is another auditor's.

**Verdict: no Obstacle; seven Defects; eleven Notes.** Of part B's eight requirements five are shown and three are partly shown (FX_R11.16, FX_R10.12, FX_R11.21). Every finding of the two earlier audits is fixed or recorded as left. The sweep of chapter 10 found two lines and FX_R10.05 partly shown.

## What was checked

- **Run:** `./gradlew quick` in the worktree at `1fe210e`: `BUILD SUCCESSFUL`, `kravCheck: 409 requirements, 220 done, 300 cited by tests`.
- **Requirement texts:** a script over every commit of `4c7f4c2..1fe210e` that touches `docs/krav/krav.yaml` compared each requirement's `text:` with its parent's. No text changed; only `status:` lines did. 75 requirements are `klar` at `1fe210e` that were not at `4c7f4c2`, the 75 of the order.
- **Read:** the whole text of each requirement below; every test the matrix cites for part B's eight (`EditorMissionTest`, `MissionFormsTest`, `TestPlayPanelTest`, `CheckpointPlayTest`, `MissionDocumentTest`, `MissionByHandTest`, `MissionFieldsTest`, `MissionFormatTest`, `ShippedMissionsTest`, and the FX_R11.22 tests of `EditorShipsTest`); the code they exercise (`MissionRows`, `TestPanel`, `GameMatch`, `EditorModel`, `MissionEditor`, `Checks`, `MissionChecks`, `MissionFields`, `LevelV6ToV7`, `Mission`); `docs/adr/0071`, `0072`, the addenda of `0067` and `0068`, `docs/waves/W7/krav-editor.md`, `krav-uppdrag.md`, `krav-foremal.md`, the rows of `docs/arkitektur/granssnitt.md` that name `0071` and `0072`, and `README.md` "Det här fungerar".
- **Planted faults:** 169 faults, one at a time, in this worktree; the file put back with `git checkout` after each, and `git status` read clean before each fault of a batch. Six did not compile (an unused variable or a constant condition is an error here); four of them were planted again in a form that compiles, two were dropped. **163 compiled: 96 caught, 67 passed every test run against them.** Only named test tasks were run (`:sim:test`, `:format:test`, `:editor-core:test`, `:client-core:test`, most with `--tests`); never `check`. I read the logs of several runs that passed, to see that the test task had run. A fault planted a second time, alike, may take a module's result from the build cache; it is the same result. Every simulation fault that passed its cited tests was run again against all of `:sim:test` and the mission, tutorial, campaign and shipped-mission tests of `client-core`. Every other fault that passed was run again against wider tests: those behind Defects 1 to 3 and 6 against all of `:editor-core:test` and `:client-core:test`, the rules of the format's check against all of `:format:test`, `:editor-core:test` and `:sim:test` and the editor, mission, campaign and file tests of `client-core`. None of those second runs caught one, but for the one named in note 1.
- **Not checked:** `./gradlew check`, the render tests, `slowTest`, the lab; the window (`client-gdx`); how the forms and the panel look and feel; whether a person can build a mission (the wave's human check, which nobody has done). The ten requirements of the play side. I ran no mission that breaks a rule of the format's check; where I say what a dropped rule would let through, that is read from the code.

## The 75, and who covers them

| First set to `klar` by | Requirements | Covered by |
|---|---|---|
| Part B, `039de6f` | FX_R01.11, FX_R10.12, FX_R10.14, FX_R11.11, FX_R11.16, FX_R11.21, FX_R11.22, FX_R11.28 | this audit, in full |
| The mission core, `573104e`, `ca438e5` | FX_R08.13, FX_R10.02.01–.03, .05–.09, FX_R10.03, FX_R10.04.01–.05, .07–.16, .18–.23, .25–.31, .33–.37, FX_R10.05, FX_R10.06, FX_R10.08, FX_R10.13 (47) | `krav-uppdrag.md`; here its findings are checked and one fault or more is planted per line |
| Doors, cargo, tether, `9411803`–`bc648a6` | FX_R04.24, FX_R06.04.08, FX_R07.03.06, FX_R07.03.12, FX_R07.15, FX_R10.02, FX_R10.02.04, FX_R10.04.06, FX_R10.04.17, FX_R10.04.24 (10) | `krav-foremal.md`; here its findings are checked |
| The play side | FX_R01.09, FX_R02.16, FX_R10.07, FX_R10.10, FX_R10.11, FX_R13.05, FX_R13.06, FX_R13.09, FX_R16.08, FX_R19.09 (10) | the other auditor |

**None of the 75 is left uncovered.** Part B set no FX_R10.02.x or FX_R10.04.x line to `klar`, and none of those lines cites a form test or a file round trip: each cites a simulation test that plays it (`MissionGoalTest`, `MissionEventTest`, `MissionActionTest`, `MissionCargoTest`, `DoorTest`). Not among the 75, and read for what the merge rests on: FX_R11.14 (older level versions read and brought up; `klar` since W1) and FX_R11.12 (`pågår`).

## Part B's eight requirements

| Requirement | Verdict | Evidence | Faults planted, and the result |
|---|---|---|---|
| FX_R11.11 forms with drop-down lists, objects chosen by a click | shown (note 4) | `EditorMissionTest.java:89` `goalsAndEventsAreBuiltInFormsWithDropDownListsAndObjectsChosenByClickingThem`; `:247`; `MissionFormsTest.java:154`; `MissionDocumentTest.java:46`–`:170` | the row that says what a click fills is ignored: **caught**; a click takes an object of any kind: **caught**; a place clicked gets x for y: **caught**; a ship clicked gives its own name for a group: **caught**. A condition's fields are no target of a click: **passes**. A name of a list cannot be turned off in the panel: **passes**. "ingen" sets the first name: **passes** |
| FX_R11.21 the test play's panel | **partly shown** (Defect 3) | `TestPlayPanelTest.java:132`; `MissionByHandTest.java:45`, `:88` | a failed goal shown as reached: **caught**; F6 does nothing: **caught**; F8 sends nothing: **caught**; by hand waits for its conditions: **caught**. Every counter shows the first counter's value: **passes**. The log never moves past its first eight lines: **passes** |
| FX_R11.16 time, fuel, top speed and damage | **partly shown** (Defect 1) | `TestPlayPanelTest.java:176`, `:247`, `:273` | a mission's damage counts the shield only: **caught**. Top speed shown 100 too high: **passes**. A mission's top speed always 60: **passes**. Of a level alone: damage always 0, fuel always 0, damage the shield's only, time always 1.5: each **passes** |
| FX_R11.28 a test play from a checkpoint | shown (note 5) | `CheckpointPlayTest.java:112`, `:162` | not wound forward: **caught**; wound from another place than the first play started at: **caught**; played at the difficulty chosen now: **caught**. The refusal compares the step and not the place: **passes**. A play that saves none forgets the checkpoint: **passes**. The wound steps are not kept for the next checkpoint: **passes** |
| FX_R10.12 names, renames, the warning | **partly shown** (Defect 2) | `EditorMissionTest.java:201`; `MissionDocumentTest.java:216`, `:241`, `:275`; `MissionFieldsTest.java:123`; `MissionFormatTest.java:237` | an object's rename not followed: **caught**; removing says nothing: **caught**; actions not renamed: **caught**. Conditions not renamed: **passes**. The warning at removal looks only at goals and triggers: **passes**. The editor's check without its look-up of names: **passes** (as the builder said). The editor's check without the simulation's check: **passes** (Defect 6) |
| FX_R01.11 missions built in the editor | shown, as logic (note 7) | `MissionFormsTest.java:154`; `EditorMissionTest.java:89`, `:247` | Hold without its row for seconds, the speed trigger without its value, Move without its place: each **caught** (the game does not start); Send without a group let through by the check: **caught** by `MissionFormsTest` |
| FX_R10.14 nothing needs programming | shown | `MissionFormsTest.java:154`; `ShippedMissionsTest.java:86`; `MissionFormatTest.java:83`, `:175` | the door action offers only "open": **caught**; "cargo left" names pickups: **caught**; the turret action names doors: **caught** |
| FX_R11.22 the group tool, and an event that sends the group | shown (note 2) | `EditorMissionTest.java:247` `aGroupComposedWithTheGroupToolIsSentInByAnEventOfTheMission`; `EditorShipsTest.java:255`, `:348` | the group tool gives each ship a group of its own: **caught** by four tests; a click on a ship gives its own name: **caught**. Send brings in every group's ships: **passes** (no test has a second group) |

**FX_R11.22, what changed.** At W6's gate it stayed `pågår` because only a wave sent a group, and whether a wave is "en händelse" was the customer's question D. Nothing in the group tool changed in W7 (`GroupRows.java` is W6's). What is new is the mission's action `send`, a field of the mission tool that takes a group by a click on one of its ships, and the test at `EditorMissionTest.java:247`: two of three ships are put in a group with the group tool, an event of a mission is told to send it by a click on one, and in a test play the two wait until the event at three seconds while the third is in play from the start. Both halves of the text are shown; question D no longer decides it.

## The earlier audits' findings

| Finding | At `1fe210e` |
|---|---|
| `krav-uppdrag.md` 1, Hold's total time | fixed: Hold starting over when the ship leaves is **caught** by `MissionGoalTest.holdCountsTheTimeInTheZoneInAll` (`:297`) |
| 2, Unseen's guards | fixed: every computer ship a guard is **caught** by `onlyTheGuardsTheGoalNamesKeepWatch` (`:452`) |
| 3, won when all required goals are reached | fixed: won by one of two is **caught** by `oneRequiredGoalReachedOfTwoDoesNotWinTheMission` (`:479`) |
| 4, FX_R10.09 | `pågår` in `krav.yaml`; not among the 75 |
| 5, ADR 0067's claims | the addendum "what the first reviews found" counts the faults again and names the three rules; read |
| 6, note: rings and dots only counted | still counted (`MissionGameTest.java:102`, `:107`), and 0067 says so. Marking hidden and settled goals is now **caught**, by `MapViewTest.inAMissionTheMapRingsTheGoalsStillToReach`, which cites FX_R16.08, not FX_R10.08 |
| 7, note: how long the camera stays | a camera that stays ten times as long is **caught** by `MissionGameTest.java:68`; the event's seconds set to 0 by `MissionActionTest.java:321` |
| 8, note: only a loose stone is moved | left, and 0067 says so; not looked at further |
| `krav-foremal.md` 1, a door's speed | fixed: every door at 100 e/s is **caught** by `DoorTest.anEventOpensAndClosesADoorAtItsSpeed` (`:68`) |
| 2, anchored against a collision | fixed: an anchored stone that gives way is **caught** by `ResetTest.aShipThatRunsIntoAnAnchoredObjectBouncesOffAndDoesNotPushIt` (`:93`) |
| 3, Deliver's cargo | fixed: any cargo, one of them, a limit of 0, any zone: each **caught** (`MissionCargoTest.java:80`, `:108`, `:150`) |
| 4, "has" a certain pickup or cargo | fixed: any cargo, any pickup: each **caught** by `thePlayerHasOnlyTheCargoAndThePickupNamed` (`:235`) |
| 5, FX_R10.04 done with .32 in progress | FX_R10.04 is `pågår`; not among the 75 |
| 6, ADR 0068's claims | the first cargo and not the nearest: **caught** (`TetherTest.java:111`); a checkpoint judged against the level's own walls only: **caught** (`DoorTest.java:200`, `:241`); "the step after" is asserted (`ResetTest.java:190`, read) |
| 7 and 8, notes | recorded as left in 0068's addendum |

## Chapter 10, one fault or more per line

Each fault was planted where the line's behaviour lives (`Mission.java`, `Computers.java`, `Doors.java`, `World.java`, and for the client `GameView.java`, `MissionMarks.java`), and run against the mission, door, reset, tether and cargo tests of `sim`. "Passes" means it also passed all of `:sim:test` and the mission tests of `client-core`.

| Line | Verdict | Cited test | Fault, and the result |
|---|---|---|---|
| FX_R10.02.01 Reach | shown, in part by tests that do not cite it (note 1) | `MissionGoalTest.java:55`, `:71`, `:100` | landing not asked, highest speed ignored, a gate either way: **caught**. Least speed ignored: passes the cited tests; **caught** by `OvningenTest` (FX_R02.16) and `SnalskjutsTest` (FX_R09.16) |
| FX_R10.02.02 Destroy | shown | `:126`, `:159` | done with one of those named; the number of a group ignored: **caught** |
| FX_R10.02.03 Protect | shown (note 2) | `:190`, `:206` | least hull ignored: **caught**. Only the first of several objects judged for its hull: **passes** |
| FX_R10.02.04 Deliver | shown | `MissionCargoTest.java:80`–`:150` | see finding 3 of `krav-foremal.md` above |
| FX_R10.02.05 Collect | shown | `MissionGoalTest.java:232`, `:263` | the base ignored; the number ignored: **caught** |
| FX_R10.02.06 Survive | shown | `:282` | half the time: **caught** |
| FX_R10.02.07 Hold | shown | `:297` | unbroken time only: **caught** |
| FX_R10.02.08 Aerobatics | shown | `:332`, `:345`, `:367` | one lap is enough; inside the near zone is a sling; the speed not asked: each **caught** |
| FX_R10.02.09 Unseen | shown | `:432`, `:452` | every ship a guard; the engine seen no farther: **caught** |
| FX_R10.02 each with its settings | shown (note 3) | `:552`, `:573`; `MissionCargoTest` | a hidden goal's fuel counted from the start, not from when it is shown: **passes** |
| FX_R10.03 won and lost | shown | `:479`, `:505`, `:521` | won by one required goal; an optional goal failed loses; no life left does not end it: each **caught** |
| FX_R10.04.01 start | shown | `MissionEventTest.java:72` | also the second step: **caught** |
| FX_R10.04.02 time | shown | `:81`, `:91` | twice the time: **caught** (24 tests) |
| FX_R10.04.03 into or out of a zone | shown | `:109` | leaving never; a loose object never inside: **caught** |
| FX_R10.04.04 an object destroyed | shown (note 2) | `:141` | any object destroyed sets it off: **passes** |
| FX_R10.04.05 hull below a limit | shown | `:151` | always the player's hull: **caught** |
| FX_R10.04.06 cargo left | shown | `MissionCargoTest.java:171` | any cargo: **caught** |
| FX_R10.04.07 pickup taken | shown | `MissionEventTest.java:167` | any pickup: **caught** |
| FX_R10.04.08 a counter reaches a value | shown; which counter is not (Defect 5) | `:184` | any counter reaching the value: **passes** |
| FX_R10.04.09 a goal reached or failed | shown | `:199` | "failed" never: **caught** |
| FX_R10.04.10 the player lands | **partly shown** (Defect 4) | `:222` | any ship landing sets it off: **passes** |
| FX_R10.04.11 the player is destroyed | **partly shown** (Defect 4) | `:245` | any ship destroyed sets it off: **passes** |
| FX_R10.04.12 a speed in a zone | shown | `:257` | the speed ignored: **caught** |
| FX_R10.04.13 a shockwave reaches a zone | shown | `:272` | set off when the wave starts: **caught** |
| FX_R10.04.14 a counter compared | shown; which counter is not (Defect 5) | `:330` | `>=` made `>`: **caught**. Always the first counter: **passes** |
| FX_R10.04.15 a flag is set | shown (note 3) | `:351`, `:427` | always the first flag: **caught**. "Cleared" asked always holds: **passes** |
| FX_R10.04.16 an object still there | shown | `:377` | only loose objects judged: **caught** |
| FX_R10.04.17 has a pickup or cargo | shown | `MissionCargoTest.java:209`, `:235` | see finding 4 of `krav-foremal.md` above |
| FX_R10.04.18 time before or after | shown | `MissionEventTest.java:403` | always "before": **caught** |
| FX_R10.04.19 the difficulty | shown | `:414` | any difficulty holds: **caught** |
| FX_R10.04.20 show text | shown | `MissionActionTest.java:42`; `MissionGameTest.java:68`, `:192` | the event without its words: **caught**; the game shows nothing: **caught** (3 tests) |
| FX_R10.04.21 show or hide a goal | shown | `MissionActionTest.java:56` | never hides: **caught** |
| FX_R10.04.22 set a goal reached or failed | shown | `:92` | always reached: **caught** |
| FX_R10.04.23 send in a group | shown (note 2) | `:130` | every group's ships sent: **passes** |
| FX_R10.04.24 open or close a door | shown | `DoorTest.java:68` | only opens: **caught** |
| FX_R10.04.25 gravity off, on, changed | shown, for a body (note 3) | `MissionActionTest.java:179` | a body never turned up: **caught**. A gravity point only ever turned off: **passes** |
| FX_R10.04.26 start or stop an orbit | shown | `:209` | never starts: **caught** |
| FX_R10.04.27 explosion or shockwave | shown | `:243` | a shockwave hurts too: **caught** |
| FX_R10.04.28 give or take a pickup | shown | `:259` | take does nothing; give only marks it held: each **caught** |
| FX_R10.04.29 change a counter or flag | shown (note 3) | `:290` | toggle always sets: **caught**. "Set" adds: **passes** (the counter is 0 when it is set) |
| FX_R10.04.30 start a timer | shown | `MissionEventTest.java:91` | twice the time: **caught** |
| FX_R10.04.31, FX_R08.13 the camera | shown | `MissionActionTest.java:321`; `MissionGameTest.java:68` | see finding 7 above |
| FX_R10.04.33 save a checkpoint | shown | `MissionActionTest.java:347` | the place 100 e off: **caught** |
| FX_R10.04.34 move an object | shown | `:384` | y not moved; the speed kept: each **caught** |
| FX_R10.04.35 a turret's team | shown (note 2) | `:398` | always team 0: **passes** (the test moves it to team 0) |
| FX_R10.04.36 end the mission | shown | `:416` | always won: **caught** |
| FX_R10.04.37 an object the mission needs is lost | shown (note 2) | `MissionEventTest.java:301`, `:319` | beyond a soft edge is not lost: **caught**. A trigger that names one object set off by any needed object: **passes** |
| FX_R10.05 named counters, flags, timers | **partly shown** (Defect 5) | `MissionActionTest.java:290`, `:430`; `MissionEventTest.java:91`, `:184` | a timer that runs out tells of the first timer: **passes** |
| FX_R10.06 gravity and shockwaves by events | shown | `MissionActionTest.java:179`, `:209`, `:243` | as .25 to .27 |
| FX_R10.08 goals on screen, in the world, on the radar | shown | `MissionGameTest.java:68` | see finding 6 above |
| FX_R10.13 in the simulation, deterministic | shown | `MissionMatchTest.java:213`, `:243` | the mission left out of the state sum: **caught** |
| FX_R04.24, FX_R06.04.08, FX_R07.03.06, FX_R07.15 | shown | as above | see `krav-foremal.md` 1, 2 and 6 above |
| FX_R07.03.12 cargo | not planted again | | no finding of `krav-foremal.md` was open on it |

## The check: is there a case refused for every type?

**No.** The format's check (`MissionChecks.java:188`–`:470`) has a rule or more for nearly every type, and the editor's check passes them on. I dropped one rule at a time, 41 that compiled, and ran `:format:test`, `:editor-core:test`, the mission tests of `sim` and the editor and mission tests of `client-core`; those that passed I ran again against all of `:sim:test` and the editor, mission, campaign, shipped-mission and file tests of `client-core`. **Seven were caught; 34 passed both runs.**

| Part | Rule dropped: caught | Rule dropped: passes every test |
|---|---|---|
| Goals | Survive without seconds (`MissionFormatTest.java:121`); Collect with a count of 0 (by `MissionDocumentTest.java:275`, the editor's test; no test of the format) | Reach without a place; Destroy with nothing to destroy; Protect with nothing; Hold without a place; Hold without seconds; Aerobatics that asks nothing; Unseen with a sight of 0; Deliver without cargo |
| Triggers | zone with another option than in or out | time every 0 s; zone without a zone; destroyed without an object; a hull limit of 0; a counter the mission lacks; a speed of 0; shockwave without a zone |
| Conditions | a difficulty that is none | a counter the mission lacks; a flag it lacks; a flag's value other than 0 or 1; "still there" or "has" without an object; a time below 0 |
| Actions | a text the mission lacks; Send without a group (only by `MissionFormsTest`); Door without a door (only by `TextWalkTest`) | Show and Set with a goal the mission lacks; Pickup without a pickup; Gravity without a source, and with a value below 0; Orbit without a body; an explosion of impulse 0; a counter and a flag the mission lacks; a timer of 0 s; a camera for 0 s; Move without an object; Turret without a turret; End with another option than won or lost |

Shown before this, and still: a field its type does not use (`MissionFormatTest.java:175`), the twenty-two wrong values of `:121`, and seventeen names of the wrong kind (`:237`). The checkpoint action has no rule in the format; the simulation refuses one in a wall (`MissionMatchTest.java:91`, `DoorTest.java:241`). The trigger "a goal reached or failed" with a goal the mission lacks did not compile and was not planted again.

## The merge (`3dfaa90`, `3093d3a`, `4dcb271`; `docs/adr/0072`)

- **Old files, checked with `git diff 4c7f4c2 1fe210e`:** the two version 6 samples (`format/src/test/resources/levels/v6/`) are unchanged; `LevelV5ToV6.java` is unchanged; each of the eleven shipped version 5 levels is unchanged. The four levels added since are version 7, and `vagbrytaren.json` is rewritten in 7.
- **The migration** (`LevelV6ToV7`, `FormatsTest.java:303`): every old loose object and container made anchored: **caught** (also by the tests of versions 1, 2 and 5); a version 6 file with `cargo` let through: **caught**. 0072's own L1 to L5 cover the rest; I did not plant them again.
- **A mission's places against the walls of play** (0072's M2): **caught**, above.
- **No finding.** FX_R11.14 is shown for the step from 6 to 7.

## Findings

### Obstacle

None.

### Defect

1. **FX_R11.16 is partly shown: the top speed, and a level test played alone.**
   - **Top speed.** `TestPlayPanelTest.java:206`–`:208` asks only that the number is above 50. A panel that adds 100 to it, or shows 60 whatever is flown, passes (`TestPanel.java:118`).
   - **A level without a mission.** `TestPlayPanelTest.java:273` reads the panel after a second with no key pressed: time `1.x`, fuel 0, damage 0. A panel whose fuel is always 0, whose damage is always 0, or whose time is always 1.5 passes (`TestPanel.java:111`–`:113`). The text says "Provspel", and "rekord" are a level's.
   - **Shown:** of a mission, the time, the fuel and the damage, against the mission's own numbers (`:247`).
   - `krav-editor.md` says the four numbers are shown "in a mission's test play and a level's". Of a level's they are shown at nought.
   - **Missing:** a level test played with thrust and a hit, its numbers compared with the ship's; and the top speed compared with a speed the ship had.
2. **FX_R10.12 is partly shown: "alla hänvisningar" does not reach a condition.**
   - `MissionEditor.java:255` renames in an event's conditions. Without it all of `:editor-core:test` and `:client-core:test` pass: no test renames an object, a counter or a flag that a condition names. The conditions "still there" and "has" name objects of the level.
   - Goals, triggers and actions are shown (`MissionDocumentTest.java:216`, `:241`).
   - **Missing:** an object and a counter that a condition names, renamed, and the condition following.
3. **FX_R11.21 is partly shown: "räknarnas värden" with one counter.**
   - The panel's mission has one counter (`TestPlayPanelTest.java:54`). A panel that shows the first counter's value on every counter's line passes (`TestPanel.java:153`).
   - **Missing:** a second counter with another value.
4. **FX_R10.04.10 and FX_R10.04.11: "spelaren" is not shown.**
   - Each test has the player's ship alone (`MissionEventTest.java:222`, `:245`). A trigger set off when any ship lands, or when any ship is destroyed, passes all of `:sim:test` and the shipped missions' playthroughs (`Mission.java:904`, `:908`).
   - With such a fault, an event a builder hangs on the player's landing or loss would be set off by a computer ship's.
   - **Missing:** a computer ship that lands, and one that is destroyed, with the event not set off.
5. **FX_R10.05: "namngivna … som händelser läser" is shown for writing, not for reading.**
   - A counter is written by its name (`MissionEventTest.java:184` has two and reads both back). But a trigger set off by any counter reaching the value (`Mission.java:980`), a condition that reads the first counter whatever it names (`:1055`), and a timer that tells of the first timer when any runs out (`:510`) each pass every test: the counter or timer read is always the first or the only one.
   - This is also what FX_R10.04.08 and FX_R10.04.14 lack.
   - **Missing:** a second counter and a second timer, read by an event that names it.
6. **The editor's check with a mission: the simulation's half is not shown, and one assertion is met by another problem.**
   - `docs/adr/0071` line 51 and the `LevelCheck` row of `granssnitt.md` say the check lists "the simulation's check of the mission played on the level": a checkpoint in a wall, and the start point of a level made only for missions. With that call never made (`Checks.java:105`), all of `:editor-core:test` and `:client-core:test` pass. With the look-up of names gone instead (`:99`), the editor's and the mission tests pass too, as `krav-editor.md` note 4 says. The two tests of the check (`MissionDocumentTest.java:275`) show a name the level lacks, which either half reports, and one malformed goal.
   - `MissionDocumentTest.java:198`–`:204` removes a counter a condition names and expects the format to refuse the file. It does, but for the two new goals, which have no place yet: the condition's rule can be dropped and the test passes.
   - This is no `klar` requirement's proof (FX_R11.12 is `pågår`), but it is a claim of the interface document without a test.
   - **Missing:** a mission whose checkpoint lies in a wall, listed by `LevelCheck.check`; and the counter test with its goals made whole first.
7. **The format's check of a mission has no refused case for most types.**
   - The table above: 34 of 41 rules can be dropped without a test failing.
   - Some of them are what keeps a mission from stopping the simulation: `Mission.java:1055` and `:1148` index the counters by the name's place, which is -1 for a name the mission lacks (read, not run).
   - `docs/adr/0067` says "a wrong value named with the file and the field"; that holds for the values of `MissionFormatTest.java:121`, which sample the types.
   - **Missing:** a wrong case per rule, as `FormatsTest.eachFieldOfTheNewObjectsIsCheckedAndAWrongOneIsNamed` has for the level's objects.

### Note

1. **FX_R10.02.01's least speed is shown only by tests that do not cite it.** `MissionGoalTest.java:71` shows a ship fast enough reaching the goal, never one too slow left waiting. The tutorial's and Snålskjuts's tests catch it. Either cite them or add the slow ship.
2. **Which one is named is not told apart where the test has only one:** any object destroyed (FX_R10.04.04), every group sent (FX_R10.04.23, and so FX_R11.22 with two groups), any needed object lost for a trigger that names one (FX_R10.04.37), the hull of the first of several protected objects (FX_R10.02.03), a turret moved to another team than 0 (FX_R10.04.35). None is in the requirement's words; each is in `docs/adr/0067`.
3. **Choices no test takes:** a flag asked for cleared (FX_R10.04.15), a gravity point turned up or on again (FX_R10.04.25), a counter set when it is not 0 (FX_R10.04.29), a hidden goal's fuel limit counted from when it is shown (`MissionGoalTest.java:552` is named for "its limits" and shows the survive time).
4. **FX_R11.11:** no test clicks an object for a condition, turns a name of a list off in the panel, or chooses "ingen" to clear a name (`MissionRows.java:919`, `:899`, `named`).
5. **FX_R11.28:** 0071 says a changed play is refused when the checkpoint is not saved "at the same place", that a play which saves none leaves the checkpoint, and that the latest saved is offered. None of the three has a test (`GameMatch.java:437`, `:435`; `EditorModel.java:1397`). The ship starts where it was when the checkpoint was saved, not at the checkpoint's place; whether that is "börja från en kontrollpunkt" is 0071's questions 3 and 4, which the customer has not answered.
6. **FX_R11.21:** that the panel lists the *latest* eight events is 0071's word, with no test; a log that stops after eight passes (`TestPanel.java:179`).
7. **FX_R01.11:** what is shown is the editor's logic through `EditorSession`. Not shown: the window's part (`client-gdx` lays a button row out as a button; `editor-mission.png` has no reference image), and a person building a mission. A mission built is saved and test played, but the game's setup does not offer it (0071's question 1, unanswered). The requirement asks for building; the customer may read it otherwise.
8. **Tags on tests that show no clause of the requirement:**
   - FX_R10.07 on `EditorMissionTest.java:339`: it types a summary into a form and saves it. The requirement is about showing texts on the board.
   - FX_R10.10 on `TestPlayPanelTest.java:247`: it shows the panel reads the mission's numbers, not that a builder gives star limits.
   - FX_R07.03.06, FX_R07.03.12, FX_R07.15 on `FormatsTest.java:303`, and FX_R04.24 on the tuning migration's test: they show that old files get none of it.
   - FX_R11.12 on `MissionDocumentTest.java:275`: the missing zone is an event's, and the clause is about goals.
9. **"The shipped mission" is a test file.** `missions/prov.json` and `levels/uppdragsprov.json` were moved to the test kit in `f32fbcb` (`docs/adr/0073` line 24). `EditorMissionTest.theShippedMissionIsOpenedWithItsLevelAndItsPartsShownOneAtATime`, `EditorWindowTest.java:100` ("the two shipped missions") and 0071 line 66 still call them shipped. No test opens a mission that ships through `EditorSession`; `ShippedMissionsTest.java:86` opens each in the document, checks it and saves it back byte for byte, which is the stronger half.
10. **`editor.png`, not run by me.** 0071 lines 166 and 231 say the editor's image changes (the tool bar wraps to a second row) and that no reference is installed. A reference is installed: `client-gdx/src/test/resources/golden/macos-aarch64/editor.png`, W6's (`fa526c3`), and one was there at part B's base too. If the image differs, `GameRenderTest.theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties` fails in `./gradlew check` until a `golden` commit. It cites FX_R18.15, which is `pågår`. For `bildgranskare` and the gate.
11. **README** "Det här fungerar" has no row for W7 and did not change since `4c7f4c2`: it claims nothing of missions or their editor, so nothing beyond the evidence. `docs/adr/0072` claims what I checked above. One planted fault that passed is no finding: a mission's test play labelled with another mode in the game (`GameMatch.java`) still plays the mission in the simulation.

## Requirements covered

- **In full:** FX_R01.11, FX_R10.12, FX_R10.14, FX_R11.11, FX_R11.16, FX_R11.21, FX_R11.22, FX_R11.28.
- **The earlier audits' findings checked, and a fault or more planted per line:** FX_R04.24, FX_R06.04.08, FX_R07.03.06, FX_R07.15, FX_R08.13, FX_R10.02, FX_R10.02.01–.09, FX_R10.03, FX_R10.04.01–.31, FX_R10.04.33–.37, FX_R10.05, FX_R10.06, FX_R10.08, FX_R10.13. FX_R07.03.12 was read against `krav-foremal.md` only.
- **Left to the play-side auditor:** FX_R01.09, FX_R02.16, FX_R10.07, FX_R10.10, FX_R10.11, FX_R13.05, FX_R13.06, FX_R13.09, FX_R16.08, FX_R19.09.
- **Believed uncovered by all four audits:** none.
