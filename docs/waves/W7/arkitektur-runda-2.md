# W7 gate: architecture review, round 2

Reviewer: `arkitekturvakt`, 2026-12-03. Commit `44532e8` (the tip of `w7`), against round 1's commit `1fe210e`: `git diff 1fe210e..44532e8`, 154 files, and against the W6 gate `4c7f4c2` for the freeze list. Checked against `docs/adr/0067`, `0068`, `0070`, `0071`, `0073` to `0076`, `0078`, `docs/arkitektur/granssnitt.md`, `docs/arkitektur/moduler.md` and `CLAUDE.md`. I read the code, ran `./gradlew quick`, and ran two probes outside the worktree (under "What I checked"). I changed no file except this report.

**Verdict: no obstacle in the architecture. Two small defects (one false sentence in `EditorSession`'s Javadoc; two public constants only tests read), and ten notes.** Round 1's three defects are fixed as the addenda say. I did not run `check`, and this is no verdict on the gate as a whole.

## State of round 1's findings

| Round 1 | At `44532e8` | How I know |
|---|---|---|
| **D1** an old profile lacks the new keys | **Fixed.** `GameFlow.startMatch` fills the seated keys with `SettingsEditor.withMissingKeys(withPlayers(…), data.shippedSettings)` (`GameFlow.java:690–695`); the profile's file is not rewritten | read; `ProfilesTest.aProfileMadeBeforeAnActionCameFliesWithTheShippedKeyForItWhereThatKeyIsFree` ran in my `quick`. The test builds its old profile by hand; the rule round 1 proposed (seat each old-version profile sample of `format`) is not what was written |
| **D2** `Progress` catches only `FormatException` | **Fixed.** `Progress.java:41` catches `RuntimeException` | read. No test, as `0070` says |
| **D3** `Command`'s Javadoc and `SetOffEvent` | **Javadoc fixed, behaviour kept by decision.** `Command.java:8–12` names the exception; the comment at `Replay.java:52–53` is true now. `Match.submit` still takes the command in any match, and only the caller's care keeps it out of a recorded one (`0071`, addendum). FX_R18.20 is `pågår` in `krav.yaml`, which is right | read; `session` and `sim` have no other change in `main` |
| **N1** dead "mission in no campaign" branches | **Fixed** (`0078`): `GameData.campaignOf` throws (`GameData.java:300`), the null branches are gone from `Progress.stillToWin` and `GameFlow.campaignLines` | read; every caller passes a path out of `data.missionPaths` or a setup match's `missionPath`; a test play never reaches the results |
| **N2** wins of missions the game no longer has | **Fixed** (`0078`): `Progress.wins` and `allStars` count the missions they are given | read |
| **N3** a mission is named by its path | **Half fixed, the rest recorded** (`0078`): the playback reads a path with spaces whole (`DuelRecording.words`); the campaign's check still takes any path, said as not done. That a renamed mission file loses its progress is said nowhere | read |
| **N4** a progress file from a newer game is moved aside | **Forgotten:** neither changed nor in any question list (searched `0070`, `0078`, `spelprov.md`) | searched |
| **N5** a test play from a checkpoint starts its computer pilots anew | **Forgotten:** `0071`'s addenda on the checkpoint do not say it | searched |
| **N6** `Feats` follows every ship round every body | **Answered by measurement, not mine:** `telemetri.md` reports `./gradlew perf` at 1.13 to 1.37 ms a step against the limit of 4 ms | read the report |
| **N7** a sling and a lap counted by two walks | **Recorded as left** (`0070`, "Left, and said") | read |
| **N8** `cargo.hull` read live; `MissionChecks`' copied bounds; `Walls`' Javadoc | First: recorded in `0068`, code unchanged. Second: unchanged (`MissionChecks.java:16`, `:28`). Third: **forgotten**, `Walls.java:18–20` still says a door is listed "in every cell of the box round the door closed" | read |
| **N9** small things in the documents | `CampaignDef`'s example fixed. **Forgotten:** `granssnitt.md:17` still ends "version 5 fryses vid W5-grinden med 84 namn" and names no later freeze; `ProgressDef.java:24` still gives `missions/prov.json`. `feat.curveDegrees`: not looked at again | read |
| **N10** no freeze note | **Still none.** The list is at the end of this report | — |

## State per module

- **format:** `Formats.writeCampaign` and `CampaignChecks.structure` (a public face of `DataChecks.campaign`, which the reader now calls, so there is one check); Javadoc of `CampaignDef` and `MissionDef`. No version changed. **In order.**
- **sim:** `Feats` (one new array, in the sum, cleared with the ship) and `Resets.clear` (reads the bodies; no new state). **In order;** the claim about the sums holds (probe 2).
- **session:** one comment. **ai:** nothing in `main`.
- **editor-core:** `CampaignDocument`, `CampaignCheck` in `api`; `CampaignEdits`, `CampaignProblems` in `internal`; `Checks` judges a mission level's start point. **In order;** see N5.
- **client-core:** the campaign tool, the layout (`ScreenLayout`, `TextMetrics`, `CampaignList`, `TextFit`), a mission's menus, the folders. Logic, in `internal`, with two new `api` types the painters share. **Two defects (D1, D2).**
- **client-gdx:** `MenuPainter` and `HudPainter` hold no numbers any more and draw what they are given; `PropertyPanel` wraps rows; `EditorScreen` follows `opened()`. No `if` about a level, a mission, a campaign or a rule. **In order;** see N1, N3.
- **desktop:** `saveMatch`, and `game.menu(width, height)`. **In order.**
- **testkit, build, hooks:** `git diff 1fe210e..44532e8` touches no `*.gradle.kts`, nothing under `build-logic/` or `tools/`. `archtest`: three lines in `SwedishLiterals.EXEMPT`, nothing else. No rule is turned off or weakened.

## The eight questions

### 1. The campaign tool

The split is right: the format owns the rule and the writer, `editor-core` the document and the check, `client-core` the page and the files, and `client-gdx` did not change for the tool itself.

**The builder's own review (`arkitektur-kampanj.md`), checked:**
- Brist 1 (one warning flag for two documents): fixed, two flags (`EditorModel.mayDiscard`, `EditorModel.java:1392–1414`). Read.
- Brist 2 (`EditorSession`'s Javadoc): fixed at `UNDO`, `REDO`, `SAVE`, `buttons()`, `properties()`, `showProblem`; the class comment written for it has since become false in one place (**D1**).
- Brist 3 (a missing file hid the format's refusal): fixed, `CampaignProblems.java:54–64`; probe 1 finds no case left.
- Brist 4, Notering 8 and 9: fixed (read). Notering 6 (the shared folder name): settled by `0078`. Notering 5, 7 and 10: left, as `0074` says.

**What it left, `CampaignProblems`:** see N5. In short: the second telling of the rule agrees with the format on every one of 400,000 drawn campaigns; reading the message by its shape is a habit of `FormatException`'s constructor and no promise, and a change of it would show as doubled lines, which tests catch.

### 2. Layout decided in `client-core`

- **The split is right in what decides what.** What is shown (which missions of a long campaign, what is cut, the counts of what is left out) is decided in `client-core` (`CampaignList`, `GameFlow.fitted`, `GameView.missionLines`, `TestPanel`), and the painters draw it. Nothing in `client-gdx` decides what is shown; `PropertyPanel` wraps and lets libGDX cut a box's word, which is layout of widgets that lay themselves out (`0074`).
- **`client-core` now holds the drawing side's font numbers:** a table of 224 advances and the line height of libGDX's `lsans-15` (`TextMetrics.java:18–45`). That is a copy, and the price of fitting text without a window. It is held to the font's file by `InterfaceFontTest` (in `quick`; no tag): the line height, every glyph's advance, the missing glyph, the shapes' overhang and the kerning's sign.
- **Would the test fail if the font changed?** If libGDX changed the file, yes. If a painter were given another font, **no** (N1).
- **1024×640:** `ScreenLayout.SMALLEST_WIDTH` and `SMALLEST_HEIGHT` are read by `ScreenFit.java:24` and `RenderProbe.java:567`, both test code, and by nothing else. The program does not hold the window to it (`desktop` sets no limit). It is no tuning value in `CLAUDE.md`'s sense, since nothing at run time reads it: it is the size the tests measure at, and does not belong in a data file. As a public constant of `clientcore.api` that only tests read, it is **D2**.

### 3. A mission's menus (`0078`)

- **"A mission is flown under Modern" is `GameData.standardRules`** (`GameData.java:439`), in `client-core`. Every place a mission's match is made (`MatchSetup.mission`, searched):
  - the game: `GameMatch.java:141`, through `DuelSetup.ruleSet()`, set from `standardRules(MISSION)` at `GameFlow.java:193`. Applied.
  - the editor's test play: `GameMatch.java:355`, `standardRules(mode)`. Applied.
  - playback: `DuelRecording.java:180–205` takes the rule set from the recording's line. Right: it plays what was recorded.
  - the game's check at start (`GameData.java:245–256`) and the editor's check (`Checks.java:153–163`): every rule set. Stricter than what is flown (N4).
  - the probe makes no match of its own (`RenderProbe` has no `MatchSetup`); it goes through `GameSession`.
  - test code: `ShippedMatches.java:58` (N4).
- **Does an earlier recording play back?** Read, not run: the file's name is read by nothing, and the rule set comes from the line, so the rename and the rule change break nothing in the reading. But see N6: a recording is bound to the commit that made it, and the state sum moved in this same diff.
- **A player's path built from `missions/` or `campaigns/`:** none left in production code. Every own path is built from `GameFlow.OWN_LEVELS`, `OWN_MISSIONS`, `OWN_CAMPAIGNS` (`GameFlow.java:1378–1390`; users in `EditorModel` and `CampaignTool`), and `OwnFoldersTest` holds the three apart from the folders of what ships.
- **`campaignOf` throwing:** safe today (see N1 in the table above).
- **The restart, the results' rows, the star limits:** logic in `GameFlow` and `Stars`; no number of the game in the code (`LIST_LINES`, `MOST_DECIMALS`, `EXACT` are presentation).

### 4. The two changes in the simulation

- **`Feats.landedHere`** (`Feats.java:34`) is the only new lasting state. It is in the state sum (`:202`), cleared where the ship is forgotten (`:58`, called each step a ship is destroyed, `:95–97`), and cleared when the ship is outside the near zone (`:134–136`). Plain arrays walked by index; `StrictMath` only. Deterministic.
- **`Resets.clear`** (`Resets.java:140–147`) reads `bodies.x/y` and `nextX/nextY`. At the point `resets.step` runs (`World.java:469`, before `tick++` and `bodies.update`), those are the body's place in this step and after it, as the Javadoc says. No new state.
- **"Only the sum's content moved": holds** (probe 2).

### 5. The tutorial, the missions and their scripts (structure only)

- **No production code depends on test code or on `testkit`:** every module names `testkit` under `testImplementation` only; no build file changed; no file under any `src/main` outside `testkit` names `testkit` or any of the helpers. There is no `testFixtures` and no test source directory on a main class path.
- **`ShippedMatches`** makes the simulation's match as `GameMatch` does at the setup's defaults: same factory, same pilot (`Pilot.forMission(mission, fighter, 0)`), seed 0, the middle level of difficulty (the setup's default, `DuelSetup.java:70`), the same `Bots.computer` per slot. The one place it has not followed `0078` is the rule set (N4). The restart is `GameFlow`'s (a new `GameMatch`) and has nothing to drift from.

### 6. `archtest`

Each of the three new exemptions is a file's name with one exact literal (`FlightFiles.java` `lopp-`, `FlightFiles.java` `uppdrag-`, `GameFlow.java` `uppdrag`), each with its reason: as narrow as the rule can make one. `noInterfaceTextIsWrittenInSwedish…` also requires each exempt literal to be found by the rule when run without exemptions, so each of the three is one the rule bites on. The planted-fault test (`theRuleOnSwedishLiteralsFindsThePlantedWordsAndNothingElse`) runs with no exemptions and still names its three planted words; both ran and passed in my `quick` (27 tests in `ArchitectureTest`).

### 7. `CLAUDE.md` over the whole diff

- **Decision notes:** each of the 15 commits in the range that touch an `api` package, the five merges among them, carries a file under `docs/adr/`; all but `cfd2fc5` (Javadoc and a comment only) carry `granssnitt.md`.
- **`granssnitt.md` and `moduler.md` against the code:** every new public type and member is there and said truly: `ScreenLayout` (`Menu`, `Hud`, `EDITOR_PANEL_WIDTH`, the smallest window), `TextMetrics`, `MenuScreen.side`, `GameSession.menu(width, height)`, `EditorSession.opened()` and `Tool.CAMPAIGN`, `FlightFiles.saveMatch`, `CampaignDocument`, `CampaignCheck`, `CampaignChecks`, `Formats.writeCampaign`, the folders `uppdrag/` and `kampanjer/`. Stale: line 17 (round 1's N9).
- **Public only in `api`, with Javadoc:** the build's rules passed. One Javadoc is false (D1).
- **Nothing in advance, no unused code:** D2, N3.
- **Tuning numbers in code:** none added. The new constants are pixels of layout (the ones the painters had), the font's table, and presentation.
- **`System.out`, `Random`, `HashMap`, clocks, threads, non-final statics** in the added lines of every `src/main`: none (searched).
- **The dependency table:** unchanged, and each module's `project(…)` lines agree with it.

### 8. The freeze list

At the end.

## Findings

### Obstacle

None.

### Defect

**D1. `EditorSession`'s class comment says the title stays the level's; it is the campaign's.**
- Where: `client-core/…/api/EditorSession.java:19–20`: "Everything else stays the level's with any tool: `Command.NEW`, `Command.SAVE`, `saveAsOwn` and `title()`", and "four things are the campaign's" just before.
- What the code and the decision say: `title()`'s own Javadoc (`:238–242`), `EditorModel.title` (`EditorModel.java:227–231`), `0074`'s addendum of 2026-12-03 and `granssnitt.md` all say the title is the campaign's while its tool is in hand. The class comment was written for the builder's review (Brist 2) and the later addendum did not bring it along.
- Why it matters: `CLAUDE.md` asks that `api` be usable from its Javadoc; the class comment is what a reader meets first.
- Fix: five things are the campaign's; take `title()` out of the other list.

**D2. Two public constants of `clientcore.api` are read by tests only.**
- Where: `ScreenLayout.SMALLEST_WIDTH`, `SMALLEST_HEIGHT` (`ScreenLayout.java:25`, `:28`); the only readers are `client-core/src/test/…/ScreenFit.java:24` and `client-gdx/src/test/…/RenderProbe.java:567`.
- What the rules say: FX_R18.11, and `CLAUDE.md`: nothing in advance. `0070`'s own first review removed `MessageBoard.done` and `finish` for being used by tests only. The Javadoc says "the smallest window the interface is laid out to fit", but no line of the program acts on it: the window can be dragged smaller and nothing is told (`0070` says so, question 10).
- Fix, either way: keep the size where it is used, in the tests' helper, until the customer has answered question 10; or let `desktop` hold the window to it, which is that question's other answer. Not a data file: nothing at run time reads it.

### Note

**N1. `TextMetrics` is held to libGDX's font file, not to the font the painters load.**
- Where: `InterfaceFontTest.java:21` reads `com/badlogic/gdx/utils/lsans-15.fnt` by name; `TextPainter.java:16` and `EditorSkin.java:36–37` each make `new BitmapFont()`.
- Today the two are the same font. If a painter is given another font, the test still passes and every fit in `client-core` is silently measured in the old one. That is the change the visual direction before W9 may bring.
- Rule to add: one place in `client-gdx` that names the interface's font file, used by `TextPainter`, `EditorSkin` and `InterfaceFontTest` alike; or an `archtest` rule that `new BitmapFont(` appears in that one place only.

**N2. The window's size is written in six places, and nothing holds them together.** `ScreenLayout.REFERENCE_WIDTH/HEIGHT` (1280, 720); `DesktopLauncher.java:28` (`setWindowedMode(1280, 720)`); `Window.java:8–9`; `EditorModel.java:178–179`; `Camera.java:15` (720.0); `LabInterface.java:13` (720f). `GameSession.menu()`'s Javadoc calls its size "the window the game opens with". `desktop` can see `clientcore.api`; it could use the constants.

**N3. Code in production that only tests call, each said openly:**
- `EditorScreen.cut()` (`EditorScreen.java:328`, public) and `PropertyPanel.cut()` with its `labels` list (`PropertyPanel.java:103–123`): called by `RenderProbe.java:604` only. `0074` decides it as the guard's instrument.
- `GameSession.menu()` without a size has no production caller since `desktop` calls `menu(width, height)`; 262 calls in tests. It is kept by decision (`0070`).
- `ScreenLayout.Hud.BLOCK_WIDTH` (`ScreenLayout.java:241`) is public and read only inside `ScreenLayout`.

**N4. "A mission is flown under Modern" is known to `client-core` alone.**
- The editor's check judges a mission's match under every rule set (`Checks.java:153–163`), and so does the game's check at start (`GameData.java:245–256`). `0078` says the latter; the editor's is not said. Both are stricter than what is flown, so nothing unsound passes; but a mission that cannot be played under Klassisk is refused or listed for a rule set no one can fly it under. `editor-core` cannot call `GameData.standardRules`; if the customer's answer to `0078`'s question 2 keeps the rule, it belongs lower (`format`), where all four places can read it.
- `ShippedMatches.java:58` names `data.rules.get(0)` where the game asks `data.standardRules(MatchSetup.MISSION)`. Equal today, and `GameDataTest` asserts that the standard for a mission is 0; one call would make it follow by itself. `DuelSetup.missionRules` likewise starts as 0 until `GameFlow` sets it.

**N5. `CampaignProblems`: sound, with two small things left.**
- Checked (probe 1): 400,000 drawn campaigns, of up to five missions, with missing files, empty and blank paths, a path with a space, names twice in `after`, and empty and blank campaign names. 39,055 taken by the format, 360,945 refused. The check lists something other than a missing file exactly when the format refuses; each missing file is listed; whenever the format refuses, the field of its first refusal is among the fields listed; nothing threw.
- **A line is listed twice** when `after` names the same thing twice (24,747 of the draws; for example `missions[0].after: ' ' is not a mission of the campaign…` twice). `0074` says "nothing listed twice". The editor cannot make such a campaign (`CampaignEdits.opened`) and the reader refuses such a file, so it is reachable through the public `CampaignCheck.check` only. In 112 draws the format's "named more than once" was then not in the list, behind the check's own line for the field.
- **The message's shape** (`CampaignProblems.java:66–70`, `source: field: text`) is `FormatException`'s constructor's habit (`FormatException.java:18`). As `0074` records, the remedy is for the format to list its problems as data; until then a line in `FormatException`'s Javadoc promising the shape, and a test in `format` of it, would make the habit a contract.

**N6. What "still plays back" means.** `0078` says a mission's recording made under Klassisk before the note "still plays back". True of the reading of its line. But a recording carries the commit it was made by, and playback refuses another (`Replay.java:91–98`; the version is `git describe`, `desktop/build.gradle.kts:21–30`); and the state sum's content moved in `ad7badc`, inside this diff, so no recording of an earlier commit ends in its recorded sum in a build of `44532e8`. That is FX_R18.23 at work, not a fault. Playback itself (`DuelRecording.play`) has no caller in the program; tests call it. The gate report should not promise the playtest's earlier files more than that.

**N7. The story of the reference sums stops one change short.** The Javadoc over `REFERENCE_HASH_AFTER_ONE_MINUTE` (`DeterminismTest.java:84–100`) and over `REFERENCE_AFTER_ONE_MINUTE` (`MatchDeterminismTest.java:22–34`) names every re-recording up to `0070`'s part A, with the value before. The constants are now `ad7badc`'s, and the comments do not say so, nor name the values before (`0x0acdee8adce132c5`, `0xb7ca0e6fb7ca6af2`). `0070`'s addendum has it; the test should too, as for every earlier change.

**N8. Round 1's notes that are neither fixed nor recorded:** N4 (a newer game's progress file moved aside), N5 (computer pilots anew after a checkpoint), the `Walls` Javadoc of N8, and the two document lines of N9. See the table at the top. Each is one sentence in a decision note or one line of text.

**N9. The mission and campaign formats have no sample file kept by version.** `format/src/test/resources/` has `progress/v1/`, `profiles/v1/`, `records/v1/`, `levels/v1…v7/`, `data/v1…v6/`; the mission's sample is `missions/every-kind.json`, in no version's folder, and the campaign format has no sample there at all (its tests build campaigns in memory; the one campaign file besides the shipped one is `testkit`'s). When the gate freezes mission 1 and campaign 1, a `v1` sample of each is what a later version's migration will be tested against (`CLAUDE.md`, "Ett filformats version").

**N10. `quick` at `44532e8`:** BUILD SUCCESSFUL in 52 s, `kravCheck: 409 requirements, 221 done, 301 cited by tests`. The tests of `client-core` (427, none failed), `archtest` (27), `lab` and `desktop` ran; those of `format`, `sim`, `ai`, `session`, `editor-core`, `client-gdx`, `testkit` and `kravtool` came from the build cache. So this run says nothing new about the 90 s limit on a cold build; round 1's remark stands.

## What a W7 freeze note must cover

From the code at `44532e8`. "Since W6" means since `4c7f4c2`.

### File formats and versions (`FormatVersion`)

Level 7, tuning 7, ship 3, weapon 3, rules 1, settings 2, sound 1, records 1, profiles 1, texts 1, bots 2, **mission 1, campaign 1, progress 1** (new). Recording: `fysix2-replay 2`, version 1 still read (unchanged).

### Level format 7 (over 6; `LevelV6ToV7`)

- `LevelDef.doors`: list of `DoorDef(id, x, y, toX, toY, width, open, speed)`. Checks: the far end away from the frame end; width above 0 and at most 1000 e; speed positive; id unique among the level's ids and not reserved.
- `LevelDef.cargo`: list of `CargoDef(id, x, y, radius, mass, fragility)`. Checks: radius and mass positive; fragility not negative, 0 for a cargo that cannot be hurt.
- `FreeBodyDef.anchored`, `FreeBodyDef.resets`, `ContainerDef.anchored`, `ContainerDef.resets` (false in a migrated file). The W6 constructors of `LevelDef`, `FreeBodyDef` and `ContainerDef` are kept.
- Value list: `LevelDef.MODES` = `duel`, `race`, `waves`, `mission`. `EDGES` and `FUELS` unchanged.
- Nullable fields in every format: `BodyDef.orbit`, `BodyDef.star`, `OrbitDef.around`, `WeaponDef.mine` (`JsonCodec.MAY_BE_NULL`); nothing else, and nothing in the mission, campaign or progress formats.
- Samples: `levels/v1` to `v7`.

### Tuning format 7 (`TuningV6ToV7`)

109 names in `assets/data/tuning.json` (counted). It grew in place during the wave (`0068`, `0070`); the note should count again from the file at the gate's commit. Sample: `data/v6/tuning.json`.

### Mission format 1 (`MissionDef`, a file of its own)

- `MissionDef(formatVersion, name, level, briefing, start, timeLimit, counters, flags, timers, texts, goals, events, stars, summaryWon, summaryLost)`.
- `Start(ship, ability, rounds, lives)`; `Star(seconds, fuel, damage)`, at most `MOST_STARS` = 3; `Text(id, text)`.
- `Goal(id, type, text, required, hidden, timeLimit, fuelLimit, place, objects, group, count, minSpeed, maxSpeed, land, minHull, seconds, body, sling, sight, engineSight, maxDamage)`; `Goal.TYPES` = `reach`, `destroy`, `protect`, `deliver`, `collect`, `survive`, `hold`, `aerobatics`, `unseen`.
- `Event(id, when, conditions, actions, repeat, delay)`.
- `Trigger(type, object, zone, name, value, option)`; `Trigger.TYPES` = `start`, `time`, `zone`, `destroyed`, `hull`, `pickup`, `counter`, `goal`, `landed`, `playerDestroyed`, `speed`, `shockwave`, `lost`, `delivered`.
- `Condition(type, name, object, compare, value)`; `Condition.TYPES` = `counter`, `flag`, `exists`, `has`, `time`, `difficulty`; `COMPARES` = `<`, `<=`, `=`, `!=`, `>=`, `>`.
- `Action(type, name, object, option, x, y, value, reach)`; `Action.TYPES` = `text`, `showGoal`, `setGoal`, `send`, `gravity`, `orbit`, `explode`, `pickup`, `counter`, `flag`, `timer`, `camera`, `sound`, `checkpoint`, `move`, `turret`, `end`, `door`.
- `DIFFICULTIES` = `easy`, `medium`, `hard`.
- Every record is flat: a field a type does not use is empty, zero or false. `MissionChecks.structure` and `references`, and `MissionFields` (`parts`, `types`, `always`, `used`, `choices`, `naming`), are what the editor builds its forms from.
- No field for a rule set. No sample by version (N9).

### Campaign format 1 (`CampaignDef`)

`CampaignDef(formatVersion, name, description, missions)`, `Entry(mission, after)`. `CampaignChecks.structure` refuses: no or blank name; null description; no mission; a blank path; a mission listed twice; a mission opened by one not listed before it (itself, one outside, one after); a name twice in `after`. No limit on the number of missions or the length of a name; a path is any text that is not blank. No sample (N9).

### Progress format 1 (`ProgressDef`)

`ProgressDef(formatVersion, won)`, `Entry(player, mission, stars)`: the player by a profile's name, empty for the player without one; the mission by its path; stars 0 to 3; one entry for a player and a mission, whatever the case of the name. File `framsteg.json`; one that cannot be read is set aside through `HomeFiles` (on the desktop as `framsteg.json.trasig`). Sample: `progress/v1/framsteg.json`.

### `sim.api` additions since W6

- `MatchSetup`: components `mission` (null for a match that is no mission) and `difficulty`; `MISSION` = `"mission"`; `MatchSetup.mission(level, tuning, rules, weapons, pilot, seed, ships, mission, difficulty)`; `isMission()`. The eight-argument constructor is kept.
- `Pilot.forMission(mission, ship, team)`.
- `Command.SetOffEvent(event)`: the one command a recording refuses.
- `WorldView.mission()`, `doorCount()`, `door(index)`, `tethers()`.
- `MissionStatus(seconds, goals, counters, flags, timers, held, fuel, damage, over, won, stars, checkpoint)` with `NONE`; `checkpoint` is null when none is saved. `GoalStatus(id, state, shown, amount, needed)`, `State` = `PENDING`, `DONE`, `FAILED`.
- `DoorState(id, x, y, toX, toY, width, out, closing, moving)`; `TetherState(slot, cargo, towed, x, y, length, tension)`.
- `FreeBodyState.Kind.CARGO`.
- `SimEvent`: `EventFired`, `MissionText`, `GoalChanged`, `CameraMoved`, `MissionSound`, `CheckpointSaved`, `ObjectReset`, `TetherReleased`, `Aerobatics(tick, slot, stunt, body)` with `Stunt` = `SLING`, `NEAR_PASS`, `LAP`, `CURVED_SHOT`, `MOVING_LANDING`.
- **Slot order** (`Computers.slots`, `groupsOf`): the players' slots; then the computer's ships in play from the start; then, in the Waves, as many as the largest wave sends; then one for each ship of each group a mission sends in, the groups in the order the mission first names them. A mission has one player, slot 0.
- **The state sum** covers the mission's, the doors', the resets', the tethers' and the aerobatics' state, `Feats.landedHere` included. Reference values: `0xe647ccfbd394ee05` (`DeterminismTest`), `0x9623fde489aaff52` (`MatchDeterminismTest`), `d1114fd9596a463d` (`replay/v1/flight.replay`).

### The recording of a mission

- Setup line: `mission <mission path> <rule set path> <difficulty> <lives>:<ABILITY>:<rounds, comma apart>:<who flew>`, one space apart; the path may hold spaces and is read as all that stands before the first word that is one of `GameData.RULE_SETS`.
- Header: the level's checksum is the mission's level's; the data's is of the ten data files, the rule set's file and the mission's file; `players` is the number of slots.
- A test play is not recorded. A match left from the pause menu, and a try left by "start again", are saved.
- File names (`FlightFiles.saveMatch`): `duell-`, `lopp-` (both kinds of race), `vagor-`, `uppdrag-`, then the time and the number; nothing reads a recording by its name.

### The player's files

`banor/` (own levels), `uppdrag/` (own missions, each named as its level's file), `kampanjer/` (own campaigns, the file made from the campaign's name), `framsteg.json`; all through `HomeFiles`' four methods, which are unchanged. The game's own: `levels/`, `missions/`, `campaigns/`. The game reads own levels only; own missions and campaigns are the editor's.

### `clientcore.api` additions since W6

- `Action.TETHER`, `Action.MAP`; `Sound.TYPE`.
- `EditorSession`: `Tool.DOOR`, `CARGO`, `MISSION`, `CAMPAIGN`; `Kind.BUTTON`; `mission()`; `opened()`; and what follows the tool in hand (Undo, Redo, their buttons, the panel's rows, the first lines of `problems()`, the title).
- `GameSession.menu(width, height)`; `MenuScreen.side`, with the five-argument constructor kept.
- `ScreenLayout` (`REFERENCE_WIDTH`, `REFERENCE_HEIGHT`, `SMALLEST_WIDTH`, `SMALLEST_HEIGHT`, `EDITOR_PANEL_WIDTH`, `scale`, `Menu`, `Hud`) and `TextMetrics` (`LINE_HEIGHT`, `CUT`, `width`, `fit`).
- `FlightFiles.saveMatch` in place of `saveDuel`.

### `editorcore.api` additions since W6

- `LevelDocument`: `open(mission, missionName, level, levelName, defaults)`, `mission()`, `missionFileName()`, `missionFile(name)`, `saved(name, mission)`.
- `Edit.SetMission`, `SetMissionField`, `AddMissionEntry`, `RemoveMissionEntry`.
- `EditorDefaults`: `MISSION_FILE`, `withMission`, `newMission`, `missionTemplate`, `missionPart`.
- `LevelCheck.check(level, mission, play)`; `ObjectKind.DOOR`, `CARGO`.
- `CampaignDocument` (`create`, `open`, `campaign`, `setName`, `setDescription`, `add`, `remove`, `move`, `setOpenedBy`, `canUndo`, `canRedo`, `undo`, `redo`, `fileName`, `modified`, `file`, `saved`, `UNDO_STEPS`) and `CampaignCheck.check(campaign, missions)`.
- `format.api` beside the records: `Formats.readMission`, `writeMission`, `readCampaign`, `writeCampaign`, `readProgress`, `writeProgress`; `MissionChecks`, `MissionFields`, `CampaignChecks`.

### What should not be frozen yet, and the question that could change it

- **The mission format beyond "additions only".** A rule set of its own means version 2 (`0078` q2, `0073` q4). Open besides: texts in two languages (`0073` q7), a placeholder for the player's keys (`0073` q3), a goal or trigger for the heading (`0073` q2), Reach taking a body (`0075` q5), a trigger for the tether breaking (`0075` q6), Deliver for any object (`0076` q2), guards with a field of view (`0067` q5), the mission in the level file (`0067` q1).
- **The level format beyond "additions only":** a cargo's starting velocity (`0075` q3), a pickup in orbit (`0075` q4), a turret that jams (`0076` q3).
- **The campaign format's unlocking rule:** any one of several (`0070` q2, `0074` q7), order free of unlocking (`0074` q4), other texts (`0074` q8).
- **Where progress lives** (`0070` q3), and what a newer file does to an older game (round 1's N4, not yet asked).
- **The folders' names and the recordings' names** (`0078` q1, q7), and whether the game reads own missions and campaigns at all (`0071` q1, `0074` q1): that brings back "a mission in no campaign" and makes `campaignOf`'s throw wrong.
- **`ScreenLayout`, `TextMetrics`, `MenuScreen.side` and the smallest window:** the campaign's place in the setup (`0070` q9), the smallest window (`0070` q10), a long briefing (`0070` q11), where the star limits stand (`0078` q5), the panel's width (`0074` q12), and the visual direction before W9, which may change the font.
- **The campaign tool's face in `EditorSession` and `CampaignDocument`'s methods:** a window of its own (`0074` q2), the file name (`0074` q3), the key (`0074` q6), boxes or a list (`0074` q10), the title (`0074` q11), what removing a mission does (`0074` q5).
- **`SimEvent.Stunt` and the `feat.*` tuning names:** what counts as aerobatics (`0070` q6; and the physics review's two notes that `0070`'s addendum leaves undecided).
- **`MissionStatus.checkpoint` and what a checkpoint restores** (`0067` q2; `0071` q3, q4); what damage means for a star (`0070` q1).
- **`FlightFiles`**, which `granssnitt.md` says is not frozen, and **`Command.SetOffEvent`**'s place outside the recording (FX_R18.20 is in progress).

## What I checked, in order

1. Round 1's report, and the addenda of `0070`, `0071` and `0068`; then D1 to D3 and N1 to N10 in the code.
2. `./gradlew quick` in the worktree (N10).
3. The whole diff of `sim`, `session`, `format`, `editor-core`, `client-gdx` and `desktop` in `main`; of `client-core`: every `api` file, `GameFlow`, `GameMatch`, `GameData`, `Progress`, `DuelRecording`, `DuelSetup`, `GameView`, `Stars`, `CampaignList`, `TextFit`, the first half of `CampaignTool`, and the code lines of `EditorModel`'s diff.
4. `0074` and `arkitektur-kampanj.md` whole; `CampaignProblems`, `CampaignCheck`, `CampaignDocument`, `DataChecks.campaign`, and the seeded test of `CampaignCheckTest`.
5. **Probe 1** (outside the worktree, against the built classes of `format` and `editor-core`): N5.
6. **Probe 2, the sums.** A copy of `44532e8` made with `git archive`, outside the worktree; the one line `Feats.java:202` taken out; the three reference values set back to `1fe210e`'s (`0x0acdee8adce132c5`, `0xb7ca0e6fb7ca6af2`, `4c1345d61a85079d`). `DeterminismTest` (3 tests), `MatchDeterminismTest` (2) and `ReplayTest` (15) ran and passed. So with the new state left out of the sum, the old references hold, with `Resets`' change in place too.
7. `0078` whole; every `MatchSetup.mission(` in the repository; every literal `missions/` and `campaigns/` and every use of the three folder constants in production code; `OwnFoldersTest`, `GameDataTest`.
8. `ShippedMatches` against both constructors of `GameMatch`; every build file's `project(…)` lines against the dependency table; a search of every `src/main` for `testkit` and the helpers' names.
9. `SwedishLiterals`, its two tests and the planted `Words.java`.
10. Each commit of the range that touches an `api` package, for its decision note; `granssnitt.md` and `moduler.md` for each new name; the added production lines for forbidden calls, statics and numeric constants.
11. For the freeze list: `FormatVersion`, the records of the three new formats, `JsonCodec.MAY_BE_NULL`, `LevelChecks`' diff, `git diff 4c7f4c2..44532e8` over every `api` package, `Computers.slots`, the count of names in `assets/data/tuning.json`, the sample folders, and the question lists of `0067`, `0070`, `0071`, `0073` to `0076` and `0078`.

## What I did not check

- **`./gradlew check`**, the render tests, `layout.txt`, `EditorLayoutRenderTest`, any image; `labb`, `perf`, `soak`. `0074`'s guard on the editor's panel is measured only there.
- **The missions' data, scripts and tests,** which another builder is changing, beyond where the helpers live and what they depend on; and whether any test ties `ShippedMatches` to the game's match step for step.
- **`TestPanel`, `MissionRows`, `DoorMarks`, the second half of `CampaignTool`, `CampaignEdits`,** and the text files, beyond what the searches cover. The Javadoc and comment lines of `EditorModel`'s diff.
- **Playing an old recording back:** N6 is read from the code, not run.
- **`quick` on a cold build and a quiet machine.**
- **Whether each requirement set to done is shown:** `kravrevisor`'s. **How anything looks, sounds or plays.**
