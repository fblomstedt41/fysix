# W7 gate: architecture review, round 3

Reviewer: `arkitekturvakt`, 2026-12-04. Commit `ebfb09e` (the tip of `w7`), against round 2's `44532e8`: `git diff 44532e8..ebfb09e`, 119 files, of which 8 are production code. For the freeze note I compared against the W6 gate, `4c7f4c2`. I read `docs/adr/0079` sentence by sentence, the addenda to `0070` and `0078` written since round 2, and the questions of `0067`, `0069`, `0070`, `0071`, `0073` to `0076` and `0078`. I ran `./gradlew quick` and changed no file except this report. The round is narrow, as asked.

**Verdict: no obstacle. Seven defects. Five are in `0079` (three false facts, an imprecise frozen slot order, three question citations that say something else, an incomplete list of what W7 added to W6's freeze, and nothing on how W8's planned FX_R09.12 meets the one-player rule it freezes). Two are in Javadoc (`sim.api` does not state two contracts that `0079` freezes; `MatchStats` and `PlayerStats` do not state the new stop at a mission's end). There are also nine notes.** Round 2's two defects are fixed. This is no verdict on the gate as a whole.

## State of round 2's findings

| Round 2 | At `ebfb09e` | How I know |
|---|---|---|
| **D1** `EditorSession`'s class comment and the title | **Fixed.** Five things belong to the campaign, and `title()` is among them (`EditorSession.java:16–21`) | read the diff |
| **D2** the smallest window was read by tests only | **Fixed.** `DesktopLauncher.java:29–32` opens at `REFERENCE_WIDTH × REFERENCE_HEIGHT` and calls `setWindowSizeLimits(SMALLEST_WIDTH, SMALLEST_HEIGHT, -1, -1)`. `DesktopLauncherTest.theWindowOpensAtTheSizeTheInterfaceIsLaidOutForAndGoesNoSmallerThanItFits` reads the four fields of the configuration. `desktop` already depended on `client-core`. See N3 | read; the test came from the build cache in my `quick` |
| **N1** font named in three places | **Recorded:** `0079`, Known limits; `0070`'s addendum | read; `TextPainter.java:16`, `EditorSkin.java:36–37` and `InterfaceFontTest.java:21` are unchanged |
| **N2** window size written in six places | **Half fixed, the rest recorded.** `DesktopLauncher` now uses the constants. `Window.java:8–9`, `EditorModel.java:178–179`, `Camera.java:15` and `LabInterface.java:13` remain, and `0079` lists them | searched for `1280` and `720` in `src/main` |
| **N3** code only tests call | `cut()`: **recorded** (`0079`). `GameSession.menu()`: kept by decision in `0070`. `ScreenLayout.Hud.BLOCK_WIDTH`, public and read only inside `ScreenLayout` (`:242`, `:289`, `:312`): **forgotten** (N4) | searched |
| **N4** "flown under Modern" known to `client-core` alone | **Forgotten.** `Checks.java:157` still judges a mission under every rule set, and `ShippedMatches.java:58` still takes `data.rules.get(0)`. It is in no note and not in `0079`'s Known limits (N4) | read |
| **N5** `CampaignProblems` | The line listed twice is **recorded** (`0079`). That the message's shape is `FormatException`'s habit stays recorded in `0074` | read |
| **N6** what "still plays back" means | **Taken up** in `0079`'s recording section, with a false count (D1 b) | read |
| **N7** reference sums' story | **Fixed** in both `DeterminismTest.java:96–102` and `MatchDeterminismTest.java:34–35`, with the values before | read the diff |
| **N8** round 1's notes | Newer progress file: **recorded** as `0070`'s "question 14", which has no numbered line (N2). Pilots after a checkpoint: **recorded** (`0071`, addendum "computer pilots after a checkpoint"). `Walls` Javadoc: **fixed**. Two document lines: **fixed** (`granssnitt.md:17`, `ProgressDef.java:24`) | read |
| **N9** no version sample for missions and campaigns | **Recorded** in `0079` ("Before either of the first two is frozen…") and `0070`'s addendum. Not fixed: `format/src/test/resources/missions/` holds `every-kind.json` and `level.json` and no `v1/`, and there is no campaign sample | listed the folders |
| **N10** `quick` timing | An observation; see N9 for this round's run | — |

## What changed since round 2 (production code)

`git diff 44532e8..ebfb09e --stat -- '*/src/main/*'`: 8 files, 53 lines added, 19 removed.

- **`session.api.MatchStats`** (`0105713`, `0078`'s last addendum). **In the right module, deterministic, and it leaves other modes alone.**
  - *Module.* `sim` decides when a mission is over (`MissionStatus.over`). `session` only stops counting on that flag and does not judge the mission itself. Statistics are counted in `session` and nowhere else, and `session` may read `WorldView`. The rule belongs here.
  - *Determinism.* The only new state is one `boolean`, read from the view after each step (`Match.java:194–197` calls `stepped` only after a step the simulation took). `over` is set in one place (`Mission.java:1308`) and never cleared, and `Mission.step` returns at once when `over` (`:339`). The same steps therefore always stop the count at the same step. The step that ends the mission is counted and later steps are not, which matches the mission's own clock (`time = now + 1`, `:343`).
  - *Playback.* A recording replays the same steps, so it reaches `over` on the same step. In production only `GameMatch` builds a `MatchStats` (`:231`, `:384`). `DuelRecording.play` does not, so this is shown by construction and not exercised.
  - *Duels, races, the Waves.* `Mission.on` is `def != null` (`:197`), and `status()` returns `MissionStatus.NONE` with `over` false when it is off (`:1510–1511`). A mission given to another mode is refused by the check (`LevelRules.java:141–146`). Nothing changes there.
  - *Profiles.* `GameFlow.keepProfileStats` (`:747–768`) takes `PlayerStats.flightSeconds()` from the same count, as `0078` says. The counts that come from events go on through the wait (N7).
  - *Documents.* The public Javadoc was not brought along (D7).
- **`clientcore.internal.MissionMarks.group`.** Marks the ships in play of the group a destroy goal names. It is called only for `DESTROY`/`PROTECT`, and `MissionFields` leaves `group` empty for `PROTECT`. It reads `WorldView.enemy(s)` (null for a slot not yet sent) and `status(s).destroyed()`. Presentation logic in `client-core`, with no rule in `client-gdx`. **In order.**
- **`editorcore.internal.Checks`.** `missionMatches` now returns whether the match was made, and `whole` follows it. When the mission's ship is unknown, a mission level's start point is judged as for a level without a mission. Only control flow changed: no new state, no collection with unstable order. **In order** (N8 for one reference in it).
- **`desktop.DesktopLauncher`.** See D2 above. **In order** (N3).
- **Javadoc only:** `EditorSession`, `ScreenLayout.SMALLEST_WIDTH`, `ProgressDef.Entry`, `sim.internal.Walls`. Each is now true of the code as far as I read.
- **Build:** `client-core/build.gradle.kts` gives `slowTest` a report path and declares it as an output. No change under `build-logic/`, `archtest/` or the hooks, and no rule is turned off or weakened.

**`CLAUDE.md` over the diff.**
- Both commits that touch an `api` package carry a decision note: `6bcdac4` carries `0070` and `0071` plus `granssnitt.md`, and `0105713` carries `0078` but not `granssnitt.md` (D7).
- `moduler.md` and the dependency table are true: `desktop` reaches `clientcore.api`, as before.
- No tuning number was added; the window's sizes are layout constants that were already there.
- Nothing is in advance: `SMALLEST_*` now has a reader in production.
- No `System.out`, `Math` in `session`, `HashMap`, clock, thread or non-final static in the added lines.

## `0079` against the code

**Holds** (checked at `ebfb09e`):
- the eleven shipped version 5 levels, `LevelV5ToV6` and `levels/v5`, `v6` are unchanged since `4c7f4c2`;
- tuning 6's 95 names keep their values (script over the W6 file and today's file), 109 names in all;
- `ai/src/main` and `WeaponDef` are unchanged;
- `DoorDef` and `CargoDef`, their checks (`LevelChecks.java:281–292`, `:439–457`), `anchored`/`resets`, and the kept constructors;
- `LevelDef.MODES`, `LevelV6ToV7`'s refusals and `JsonCodec.MAY_BE_NULL`;
- `levels/v1`–`v7` and `data/v6` with `TuningV6ToV7`;
- every `sim.api` name and shape in the frozen list (`MissionStatus`, `GoalStatus`, `DoorState`, `TetherState`, the eight events, `Kind.CARGO`, `MatchSetup`'s and `Pilot`'s additions);
- `SetOffEvent` is sent only by `GameMatch.testKey` (`:481`) and refused by `Replay` (`:51`, `:155`), and FX_R18.20 is `pågår`;
- `MissionDef`'s shape and its counts (9, 14, 6 and 6, 18, 3), which `MissionFields.types` returns;
- `CampaignDef`, `ProgressDef` and `framsteg.json`;
- the setup line, the ten data files and the rule set and mission in the data sum (`DuelRecording.java:29–40`, `:131–161`), and no reader of a recording's name;
- `HomeFiles`' four methods: only Javadoc changed since `3e935c4`, the W5 freeze;
- the `0034` reading of `Action.TETHER`, `MAP` and `Sound.TYPE`;
- every Known limit.

**Every question number exists in the note it cites**, with one exception: `0070`'s "question 14" has no numbered line (N2). Three of the numbers say something else than `0079` says they do (D3).

## Findings

### Obstacle

None.

### Defect

**D1. Three facts in `0079` are false.**
- **a, the tuning names (line 38).** The list adds 4 + 1 + 1 + 2 + 5 = 13 names to the 95, which makes 108. The file has 109. The fourteenth is `feat.shownSeconds`, how long the display shows a stunt just flown (`ClientTuning.java:99`, `:638`; `0070`, "Changes so far"). A freeze that lists its names must list all of them.
  Correction: replace "and what each of the five stunts is worth (`0070`)." with "what each of the five stunts is worth, and how long the display shows a stunt just flown (`feat.shownSeconds`) (`0070`)."
- **b, the state sum (line 77).** "the state sum moved twice in W7" is false: `DeterminismTest`'s reference moved three times in W7. It went from `0x65c6a854a2ff43c4` at W6 to `0x7f32d4426c473cf7` (`3f6d67e`, `0068`), to `0x0acdee8adce132c5` (`1a03935`, `0070`) and to `0xe647ccfbd394ee05` (`ad7badc`, `0070`'s addendum on a landing).
  Correction: "the state sum's content moved three times in W7 (`0068`, `0070`, and `0070`'s addendum on a landing)".
- **c, the count of questions (line 65).** "since more than twenty open questions would change them (below)" is false. Items 2 to 4 below make 17 citations of 15 distinct questions: `0078` q2 asks `0073` q4 again, and `0074` q7 asks `0070` q2 again. More than twenty is reached only with item 1, which concerns the level format.
  Correction: "since fifteen open questions would change them (below, items 2 to 4)".

**D2. The frozen slot order is stated loosely enough to be read against the code (line 52).** "the groups in the order the mission first names them" does not say what naming counts. A destroy goal names a group in `Goal.group`, and goals come before events in the file. `Computers.groupsOf` (`Computers.java:111–126`) orders the groups by `send` actions only, event by event and action by action. Within a group the ships take the slots in the level's order (`:183–200`), and the note does not say so. W6's freeze said "in the level's order" for the ships in play from the start, and `0079` leaves that out too. A frozen order has to be exact.
Correction: "**The slot order:** the players; then the computer ships in play from the start, in the level's order; then, in the Waves, as many as the largest wave sends in; then one for each ship of each group the mission's `send` actions send in, the groups in the order a `send` action first names them (the events, and each event's actions, in the mission's order), and each group's ships in the level's order. A mission has one player, in slot 0."

**D3. Three citations do not say what `0079` says they say.**
- **Line 61.** "What `MissionStatus.checkpoint` means for where the ship starts (`0067`, question 2; …)". `0067`'s question 2 asks whether a ship that comes back at a checkpoint also takes the mission back to its saved state. It does not ask where the ship starts.
  Correction: "What a checkpoint restores: whether a ship that comes back at it takes the mission back to the state saved there too (`0067`, question 2), and how a test play starts from it and where its ship then stands (`0071`, questions 3 and 4)".
- **Line 98.** "The campaign's unlocking rule … `0074`, questions 4, 7 and 8". Question 8 asks about the campaign's other texts, not about unlocking.
  Correction: "3. **The campaign format:** its unlocking rule ("one or more" built as "all of them"; `0070`, question 2, which `0074`'s question 7 asks again), whether the order shown and the order of unlocking may differ (`0074`, question 4), and other texts of a campaign, such as one shown when it is finished (`0074`, question 8)."
- **Line 88.** "nine questions on the campaign tool's face are open". Besides 4, 7 and 8, nine of `0074`'s twelve questions are open, but two of the nine are not about the tool's face: question 1 asks whether the game offers own missions and campaigns, and question 9 asks which ship a mission level's start point is judged with.
  Correction: "nine more of `0074`'s questions are open: seven on the tool's face (2, 3, 5, 6, 10, 11 and 12), whether the game offers the player's own missions and campaigns (1), and the ship a mission level's start point is judged with before the mission is whole (9)".

**D4. "Two things W6 froze were added to" (line 17) is incomplete.**
- `0069` froze the slot order in three parts, and W7 gave it a fourth.
- W6's frozen `sim.api` also gained the following, which `0069` itself counts as additions ("new modes, events and queries are additions"):
  - four queries on `WorldView`;
  - nine events and `Stunt` on `SimEvent`;
  - `SetOffEvent` on `Command`;
  - `forMission` on `Pilot`.
- `0079` itself names three more additions further down (`Action.TETHER`, `MAP`, `Sound.TYPE`).
- `0069` calls `MatchSetup`'s new components "a changed shape … a decision of its own". They are such a shape, decided in `0067`.

A customer signing the freeze should see every change to the frozen surface in one place.
Correction: "W7 added to what W6 froze, each an addition as `0034` and `0069` count them or a decision of W7's own notes, as `0069` foresaw: `MatchSetup` got `mission` and `difficulty` and kept its eight-argument constructor, a changed shape decided in `0067`; `FreeBodyState.Kind` got `CARGO` (`0068`); the slot order got a fourth part, a mission's groups after the Waves' slots (`0067`); `WorldView` got `mission()`, `doorCount()`, `door(i)` and `tethers()`; `SimEvent` got nine events and `Stunt`; `Command` got `SetOffEvent`; `Pilot` got `forMission`; and `clientcore.api`'s `Action` and `Sound` got `TETHER`, `MAP` and `TYPE` (`0034`)."

**D5. `0079` freezes the one-player mission without saying that W8 is planned to lift it.**
- FX_R09.12 ("Uppdrag ska kunna spelas av 2–4 spelare tillsammans") is `vag: W8`, `status: planerad` (`krav.yaml:1125–1130`), and `0067` says "2–4 together come with FX_R09.12".
- `0079` freezes "A mission has one player, in slot 0" (line 52), the check's refusal of more than one (by "as W6 froze it" and `0067`), and a setup line with a single slot word (line 75).
- It also freezes `MissionStatus`, whose `held`, `fuel` and `damage` are "the player's" (`MissionStatus.java:14–18`).

This is a freeze that the next wave's own requirement will reopen, and the note does not say so.
Correction: add under `sim.api` "A later change": "FX_R09.12 (W8, planned) lets two to four players fly a mission. That lifts the one-player rule and the check's refusal of more; the players' slots stay first, and a slot word for each player in a mission's setup line is an addition to the recording. `MissionStatus.held`, `fuel` and `damage` are the one player's today; whether they become the players' together or per player is a decision of W8's own."

**D6. `sim.api` does not state two contracts that `0079` freezes, and one sentence of it is false for a mission.**
- `Simulations.create` (`Simulations.java:86–89`) says the level's computer ships "take the slots after the pilots', in the order the level lists them". For a mission's groups the order is the mission's `send` order (D2), and a mission that sends B before A breaks that sentence. `WorldView.enemy` (`WorldView.java:87–97`) names the Waves and not a mission.
- `Simulations.check(MatchSetup)` (`:58–80`) says nothing about a mission. It does not mention the mission's own problems (`MissionRules.problems`), the group slots counted against level A (`LevelRules.java:147–149` passes `groups`), or a mission given in another mode (`:141–146`). Yet `0079` freezes "the contract of `Simulations.check` with a mission".

`CLAUDE.md` asks that `api` be understandable from its Javadoc. A frozen contract that only `internal` code and a decision note state cannot be held to.
Fix:
- one sentence in `Simulations.create` and one in `WorldView.enemy`, with D2's wording;
- in `check(MatchSetup)`: "In the mode Mission it lists what `MissionChecks.references` finds missing in the level, a difficulty not in `MissionDef.DIFFICULTIES`, more than one pilot, a pilot not flying what the mission starts it with, and a checkpoint or place the mission names that a ship cannot come back at or that lies outside the field; the slots of the groups the mission sends in count against level A. A mission given to another mode is a problem."
- The builder should check that list against `MissionRules` before writing it; I read only its call sites and `0067:33`.

**D7. `MatchStats` and `PlayerStats` do not say that a mission's flight time, fuel and top speed stop at its end.**
- The rule lives in an implementation comment (`MatchStats.java:84–86`).
- The class Javadoc (`:13–19`) still says it counts "what happened in a match".
- `PlayerStats`' `flightSeconds` is "seconds in flight: in play and not landed" (`PlayerStats.java:12`), which is false for the wait after a mission: the ship is in play and not landed, and the seconds are not counted.
- `granssnitt.md:43` was not touched in `0105713`, although `CLAUDE.md` asks for it with every `api` change.

Fix:
- in `MatchStats`' class Javadoc and in `PlayerStats`' three `@param`s: "In a mission, flight time, fuel used and top speed are counted up to and with the step that ends it; shots, hits, kills, losses, crashes and sling bonuses are counted from the events until the match ends (docs/adr/0078)";
- one clause on `granssnitt.md:43`.

### Note

**N1. Smaller wording in `0079`.**
- Line 7 cites round 2's section as "Freeze list". Its heading is "What a W7 freeze note must cover".
- Line 14: the 3,806 calls were of `MissionChecks.references`, `Simulations.check` and `LevelCheck.check` together (`arkitektur-oberoende.md:119`).
- Line 15: the soak is `telemetri.md`'s, not the architecture review's, although line 9 says "The architecture review checked it twice".
- Line 65: "Every later change to them comes as an addition or as a new version …, as for a frozen format". A frozen format has no addition without a version (`0069`: "a new field, or a new value in a list, means" a new version), and items 1 and 2 of the Consequences say so. Drop "as an addition or".
- `format.api`'s `MissionChecks`, `MissionFields`, `CampaignChecks` and `Formats.read…`/`write…` for the three new formats are not named. Say "not frozen, with the formats".
- Line 83: "No one outside the project has files from W7 yet". `banor/` dates from W5. The reason that holds is that no one outside the project has played any wave (README).

**N2. `0070`'s question list lags its addenda.**
- "Question 14" exists only as a parenthetical in the addendum on the second architecture review (`0070:393`). No numbered line asks it, and `0079:99` cites it. A customer reading the question lists will not find it.
- Question 10 (`0070:326`) and the decision above it (`:304`) still say the window "is not stopped from being dragged smaller". Since `6bcdac4` it is stopped; the addendum says so, but the question's premise does not.

**N3. The window's limits are per side, but the layout scales with the height alone.**
- `ScreenLayout.scale` is `max(1, height/720)` (`ScreenLayout.java:46–48`), and every column scales with it (`:138`).
- `ScreenFit` measures only 1280 × 720 and 1024 × 640 (`ScreenFit.java:23–24`).
- A window or screen of 4:3 or 5:4 is allowed by the limits: 1024 × 768 lays out as if 960 wide, and 1280 × 1024 (full screen) as if 900 wide. Both are narrower than the smallest window measured.
- Read, not run: I did not see whether anything overlaps.
- **Build rule:** add 1024 × 768 and 1280 × 1024 to `ScreenFit`'s sizes, so the fit tests cover the narrowest shapes the window and full screen allow. Which shape the game supports belongs to the visual direction before W9 and to `0070` q10.

**N4. Two notes of round 2 are neither fixed nor recorded.**
- `ScreenLayout.Hud.BLOCK_WIDTH` is public and read only inside `ScreenLayout`.
- The editor's check judges a mission under every rule set (`Checks.java:157`) where the game flies it under Modern, and `ShippedMatches.java:58` takes `data.rules.get(0)` where the game asks `standardRules(MISSION)`.

Both lie in parts `0079` leaves unfrozen. One line each in `0079`'s Known limits would carry them to the gate report.

**N5. Tuning 7 is described incompletely in two other places.** `FormatVersion.java:30` says version 7 is "the tether's and the cargo's" and leaves out `0070`'s nine names. `granssnitt.md:17` names `0070`'s values but not `feat.shownSeconds`.

**N6. Three open questions are in no list of `0079`.**
- `0069`'s question 1 (level format 6 frozen at W6 or left to W7) is still open. Neither answer undoes level format 7, since it is built either way.
- `0069`'s question 3 (the null tightening) is still open; a yes adds migrations. One sentence would say both.
- `0071`'s question 1 and `0074`'s question 1 (does the game offer the player's own missions and campaigns) would bring back a mission in no campaign, and `GameData.campaignOf` throws today. They would also let a progress entry name a mission among the player's files, while `ProgressDef.Entry.mission` says "among the game's files". Round 2 listed them, and `0079` does not.

**N7. After a mission's end only three of `MatchStats`' nine counts stop.** Shots, hits, kills, losses, crashes and sling bonuses go on through the two-second wait. A crash there goes into the results table and into the profile, but into no star. `0078` says this ("What is counted from events … is as before"), so it is decided. I list it so that the gate report does not call the table and the stars "the same flight" without that.

**N8. `Checks.java:146` cites "round 2's note 8".** Four W7 reports are round 2; this one is `krav-runda-2.md`, note 8. Name the file.

**N9. `./gradlew quick` at `ebfb09e`:**
- BUILD SUCCESSFUL in 1 m 2 s; `kravCheck: 409 requirements, 220 done, 301 cited by tests`.
- `client-core`, `archtest` and `lab` ran their tests; `format`, `sim`, `ai`, `session`, `editor-core`, `client-gdx`, `desktop`, `testkit` and `kravtool` came from the build cache.
- No rule was found off or weakened.
- The run says nothing about a cold build.

## What I checked

1. Round 2's report whole, and `0070`'s addendum "the second architecture review"; each of D1, D2 and N1 to N10 in the code at `ebfb09e`.
2. `git diff 44532e8..ebfb09e` over every `src/main`, every build file, `build-logic`, `archtest` and `tools`; the commit list; the files of each commit that touches an `api` package.
3. `MatchStats` against `Match.java:194–197`, `Mission.java` (`on`, `over`, `step`, `status`), `World.mission()`, `LevelRules.java:139–166`, `GameMatch.java:231`, `:384` and `GameFlow.keepProfileStats`; `0078`'s last addendum.
4. `MissionMarks` whole around the change, `WorldView.enemy` and `Computers.flying`; `Checks.java:85–178`; `DesktopLauncher` and `DesktopLauncherTest`; `ScreenLayout.java:1–200`; `ScreenFit`'s sizes.
5. `0079` line by line:
   - `git diff 4c7f4c2..ebfb09e` over every `api` package, `LevelChecks`, `LevelV6ToV7`, `FormatVersion`, `JsonCodec.MAY_BE_NULL`, `MissionDef`, `MissionFields.types`, `CampaignDef`, `ProgressDef`, `DuelRecording`, `FlightFiles`, `HomeFiles`'s history and `Computers`;
   - every shipped level's version and diff against `4c7f4c2`;
   - the tuning names and values of `4c7f4c2`, `data/v6` and today's file, by script;
   - the history of `REFERENCE_HASH_AFTER_ONE_MINUTE`;
   - every question cited, in `0067`, `0069`, `0070`, `0071`, `0073`, `0074`, `0075`, `0076` and `0078`;
   - `krav.yaml` for FX_R18.20 and FX_R09.12;
   - `arkitektur-oberoende.md:26–28` and `:117–120` for the context's numbers.
6. `./gradlew quick` (N9).

## What I did not check

- `./gradlew check`, the render tests, any image; `labb`, `perf`, `soak`, `slowTest`.
- Any probe run of my own: the claims on playback and on the window's shape (N3) are read from the code.
- `MissionRules` itself (D6's list should be checked against it).
- The tests and data changed since round 2 (the missions, their levels, the scripts, `CampaignKit`, `MapPicture`), beyond the build file that runs them.
- Whether each requirement set to done is shown; how anything looks, sounds or plays.
