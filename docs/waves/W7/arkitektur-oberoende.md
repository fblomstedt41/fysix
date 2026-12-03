# W7 as it stands: independent architecture review

Reviewer: `arkitekturvakt`, 2026-12-03, as an independent reader. Commit `1fe210e` (the tip of `w7`), against the W6 gate `4c7f4c2`: `git diff 4c7f4c2..1fe210e`, 240 files. Checked against `docs/adr/0067`, `0068`, `0069`, `0070`, `0071`, `0072`, `0073`, `docs/arkitektur/granssnitt.md`, `docs/arkitektur/moduler.md` and `CLAUDE.md`. I read the code, ran `./gradlew quick`, and ran five probes outside the repository against the built classes (listed under "What I checked"). I changed no file except this report.

**Verdict: no obstacle found in the architecture. Three defects to fix or list as open, and the notes below.** W7 is not finished as a wave (four of eleven missions, FX_R09.16; campaigns assembled in the editor, FX_R11.19, still planned), and I did not run `check`, so this is no verdict on the gate as a whole.

## State per module

- **format:** level format 7 and tuning format 7, each with a migration and old-version samples; three new formats of version 1 (mission, campaign, progress). Everything public is in `api` with Javadoc. Every reader refuses what it cannot use with a `FormatException` (probe 1). **In order.**
- **sim:** the additions to `sim.api` are additions (`0069`, `0014`); the new logic is in `internal`. The matches of W6's modes play exactly as at the W6 gate (probe 4). `Simulations.check` does not throw for a mission made in memory with a null anywhere (probe 3). **In order;** one defect in the Javadoc of `Command` (D3).
- **ai:** no change in `main`. `Bot.decide(WorldView, int)` is as frozen.
- **session:** eight lines in `Replay`, which refuse the one command that is not recorded (D3).
- **editor-core:** the mission is edited in the level's document; `MissionEditor`'s two static maps are final and unmodifiable. **In order.**
- **client-core:** campaigns, progress, board, map, points, the mission forms and the test play are logic in `internal`; nothing reaches the simulation but `TickInput` and `Match.submit`. **Two defects (D1, D2).**
- **client-gdx:** two files changed in `main`, both layout: the tool bar wraps (`EditorScreen.layoutTools`), and a button row is shown as a button (`PropertyPanel`). No `if` about a level, a mission or a rule. **In order.**
- **desktop:** no change in `main`.
- **testkit:** `TestFiles` and four test files in its main resources. No production module depends on it: every other module names it under `testImplementation` only, the dependency table allows it in tests only, and no file under any `src/main` outside `testkit` names `testkit`, `TestFiles` or the four files. The game ships none of them (`assets/` holds no `prov` file).
- **build, archtest, hooks:** `git diff 4c7f4c2..1fe210e -- archtest build-logic tools build.gradle.kts settings.gradle.kts` is empty; the one build change is `fysix.assets` for `client-core`'s `slowTest`. No rule is turned off or weakened. No `@Disabled` was added; the two new `@Tag("slow")` tests use the `slowTest` task that was there.

## Does W7 keep what W6 froze (`0069`)?

| Frozen | At `1fe210e` | How I know |
|---|---|---|
| Level format 6: fields, value lists, nullable fields | Kept. `LevelV5ToV6` and `JsonCodec` (with `MAY_BE_NULL`) have no diff; `EnemyDef`, `PadDef`, `WeaponDef` have no diff; `LevelChecks` only gains the doors' and the cargo's checks | `git diff --stat` on each |
| Level format 7 is an addition read through `LevelV6ToV7` | Yes: empty `doors` and `cargo`, `anchored` and `resets` false; a version 6 file with a version 7 field, or the mode `mission`, is refused. `LevelDef`, `FreeBodyDef` and `ContainerDef` keep their W6 constructors | read `LevelV6ToV7`; `quick` runs `FormatsTest` |
| Old-version samples | `levels/v6/*.json` are byte for byte W6's (no diff); `levels/v7/` and `data/v6/tuning.json` are new | `git diff --stat` |
| The eleven shipped version 5 levels | Untouched. Of `assets/levels`, only `vagbrytaren.json` changed (version 6 to 7, two empty lists), and four mission levels are new | `git diff --stat -- assets` |
| Tuning 6's 95 names | Kept. The sample holds the 95 names of W6's shipped file; version 7 adds 14, removes none and changes no value: 109 | compared the three files by script |
| Weapon 3 | No diff | `git diff --stat` |
| `sim.api` additions and slot order | Kept. `Computers.slots` gives a match that is no mission the slots it had; a mission's groups come after the waves' slots | read `Computers`; probe 4 (the Waves with 9 and 11 slots) |
| `Simulations.check` never throws | Holds for missions too | probe 2 and probe 3 |
| `Bot.decide(WorldView, int)` | `ai/src/main` has no diff | `git diff --stat` |

`MatchSetup` gained `mission` and `difficulty`, and `FreeBodyState.Kind` gained `CARGO`, as `0069` foresaw; the eight-, seven- and six-argument constructors of `MatchSetup` are kept.

## The questions asked

- **`GameData.MISSIONS` removed: can a mission outside every campaign be opened in the editor and test played?** One of the player's own can: `EditorModel.ownMissions` lists `missions/` in the player's files, `openMission` opens it with its level, and the test play takes the document's mission (`GameFlow.startTestPlay`). A file under `assets/missions` that no campaign lists is not read by the game at all, and so is not in the editor's list either (`EditorModel.java:1067` lists `data.missionPaths`); `ShippedMissionsTest` fails for such a file. The game's setup offers no mission outside a campaign, the player's own among them, which `0071` asks the customer about (question 1).
- **The test files in `testkit`:** see the module list above. In order.
- **The mission, campaign and progress formats:** unknown fields, nulls, wrong kinds, missing fields, duplicated entries, other versions and unreadable bytes all give a `FormatException` (probe 1: 37,054 variants, none threw anything else).
- **`Command.SetOffEvent` and what else `sim.api` gained:** see D3. The rest are additions: `MissionStatus`, `GoalStatus`, `DoorState`, `TetherState` (immutable records, lists copied), the events of `0067`, `0068` and `0070`, `WorldView.mission`, `doorCount`, `door`, `tethers`, `MatchSetup.mission` and `Pilot.forMission`.
- **Aerobatics:** recognised in `sim.internal.Feats`, which reads the world, changes nothing in it and has all its lasting state in the state sum (`Feats.hash`); told as `SimEvent.Aerobatics`. The points are the client's: `clientcore.internal.StuntScore` adds up what the client's tuning values give each stunt (`feat.*Points` in `data/tuning.json`, read by `ClientTuning`), for the players' slots only. No number of points is in the code. This is as `0070` decides.
- **`framsteg.json` unreadable or from a newer version:** both are a `FormatException` (`JsonCodec.read` names a newer version), so `Progress` sets the file aside as `framsteg.json.trasig`, logs it, starts with nothing won, and the main menu says so. See D2 and N4.

## Findings

### Obstacle

None.

### Defect

**D1. A profile made before W7 has no key for the tether or the map.**
- Where: `client-core/.../internal/GameFlow.java:661–667` seats a profile's controls as they are; `SettingsEditor.withMissingKeys` (`SettingsEditor.java:268`) is applied to the settings only (`GameFlow.java:145`).
- What the decisions say: `0068` and `0070` add `Action.TETHER` and `Action.MAP` and say that an older settings file gets the shipped keys. Profiles format 1 is frozen since W5 (`0064`), and a profile carries its own keys (FX_R13.09).
- Checked (probe 5): the version 1 profile sample (`format/src/test/resources/profiles/v1/profiler.json`, keys up to `ZOOM_OUT`), seated as player 1 the way `startMatch` does it, gives `keyFor(0, TETHER)` and `keyFor(0, MAP)` no key; the shipped settings give Enter and N.
- Why it matters: a player with such a profile cannot hook the cargo in Budet, the fourth shipped mission, and cannot show the map. The way out today is the profile's row "keys from player N" (`GameFlow.java:489`), which gives the profile that seat's keys as the settings have them now.
- Rule to add: a test in `client-core` that seats each old-version profile sample and requires a key for every `Action` the shipped settings bind.

**D2. `Progress` catches only `FormatException`; the other three stores of the player's files catch whatever goes wrong.**
- Where: `client-core/.../internal/Progress.java:41`, against `ProfileStore.java:40`, `BestTimes.java:38` and `SettingsStore.java:45`, which catch `RuntimeException` since W6's gate (round 2, D3: "whatever else goes wrong with the player's file, the game starts without it too").
- `Progress` was written before W6's gate was merged in, and the merge (`0072`) did not bring it in line. It is built in `GameFlow`'s constructor, so anything else thrown there stops the game at start.
- Checked: I found no input that makes `Formats.readProgress` throw anything else (probe 1: 352 variants of the progress sample, unreadable bytes among them), so this is the contract, not a known crash.
- Rule to add: one loader for the four stores, or a test that gives each store a `HomeFiles` whose file makes the reader throw a `RuntimeException`.

**D3. One command cannot be recorded, and the Javadoc of `Command` says every command is.**
- Where: `sim/.../api/Command.java:8–10` ("Commands enter through `TickInput` only, so they are recorded and replayed together with the players' controls (FX_R18.20)"); `session/.../api/Replay.java:51–56` refuses a step that holds `SetOffEvent`, and `Replay.java:155` throws when asked to write one.
- What the decision says: `0071` decides it ("only a test play sends it, and a test play is not recorded"), and said the format would need a line "when missions are recorded". Missions are recorded since `0070`. The comment at `Replay.java:52–53` still says "a mission is not recorded yet either".
- Why it matters: FX_R18.20 asks that the editor's interventions go in as commands that are recorded. Only the caller's care keeps the command out of a recorded match: `Match.submit` takes it, and the refusal comes when the recording is made, at the end of the match (`Recorder.finish`, called from `GameFlow.java:355` and `:531`), where nothing catches it. Today the only sender is `GameMatch.testKey` (`GameMatch.java:472–477`), whose panel exists only in a test play, so no shipped path reaches it; I read that, and did not run it.
- Fix: say in `Command`'s Javadoc that `SetOffEvent` is not recorded, and correct the comment; and either give the recording a line for it, or have the recorder refuse it when it is submitted. List FX_R18.20's open half in the gate report.

### Note

**N1. Three paths for "a mission in no campaign" can no longer be taken (FX_R18.11).** Since `0073` every mission the game has comes from a campaign, so `GameData.campaignOf` never returns null (`GameData.java:290`), and the null branches of `Progress.stillToWin` (`Progress.java:90–100`) and `GameFlow.campaignLines` (`GameFlow.java:809–812`) are dead. They become live again if the setup is to offer the player's own missions (`0071`, question 1); until then they are untested code.

**N2. A profile's page counts wins of missions the game no longer has.** `Progress.wins` and `allStars` (`Progress.java:115`, `:124`) count every entry of the file, whatever mission it names. A player who won Provuppdraget before `0073` moved it out keeps that win and its stars in the count, with no mission to show for it. Read from the code, not run.

**N3. Progress and recordings name a mission by its file's path.** A mission file renamed loses its progress, and the recording's setup line is split on spaces (`DuelRecording.java:125`, `:155–161`), so a mission whose path holds a space is recorded but refused when played back. `DataChecks.campaign` accepts any text that is not blank as a path. Rule to add: the campaign's check refuses a path with whitespace.

**N4. A progress file from a newer game is moved aside by an older one.** The newer game then finds no `framsteg.json` and starts with nothing won; the wins are in `framsteg.json.trasig`. The records, the profiles and the settings do the same since W5, so this is the pattern and not W7's own, but progress is what a player minds losing. A question for the customer rather than a fix.

**N5. A test play from a checkpoint starts its computer pilots anew.** `GameMatch` seats the bots and then winds the simulation forward with the recorded inputs (`GameMatch.java:382–388`, `:425–437`), so the bots have seen none of the wound steps. The world and the mission's state are as saved (the wind-forward goes through `Simulation.step` only); what the computer ships do next may differ from the first play. FX_R11.28 asks for the mission's state, so this is within it, but `0071` does not say it.

**N6. `Feats` follows every ship round every body in every step of every mode** (`Feats.java:85–93`: a square root and an `atan2` per ship and body), the computer's ships among them, whose stunts give no one points. For `./gradlew perf` at the gate; I did not measure it.

**N7. A sling and a lap are still counted by two walks** (`Mission.java:755–763` and `Feats.java:105–135`), sharing `SLING_SWEEP` and `NEAR_ZONE_RADII`. The part's own review says so; it is as it says.

**N8. Left from the earlier independent reviews, each as the decision notes say:**
- `Mission.damage` reads today's `cargo.hull` (`Mission.java:441–449`), so a `SetTuning` of it during a mission changes what Deliver counts (`arkitektur-foremal.md` note 8; `0068` lists it as left).
- `MissionChecks.MAX_NUMBER` and `MAX_BLAST` (`MissionChecks.java:16`, `:28`) are still copies of `LevelChecks`' (`arkitektur-uppdrag.md` note 4).
- The class Javadoc of `Walls` (`Walls.java:17–20`) still says a door's edges are listed "in every cell of the box round the door closed"; the code lists the cells the slab covers since the fix (`Walls.java:120–141`).

**N9. Small things in the documents.**
- `granssnitt.md` line 17 (`TuningSet`) names the freeze of version 5 with 84 names and not that of version 6 with 95 (`0069`).
- The Javadoc of `CampaignDef.Entry.mission` and `ProgressDef.Entry.mission` gives `missions/prov.json` as its example, which the game no longer has.
- `Tuning.get("feat.curveDegrees")` gives 29.999999999999996 for the shipped 30, by the round trip through radians, as `ship.turnRate` has done since W1. It does not touch determinism (`StrictMath`).

**N10. What W7's gate would freeze has no note yet.** When the wave is complete it needs its `0069`: level format 7; tuning format 7, counted from the file (109 names today); the mission, campaign and progress formats 1, which have grown in place through the wave; `sim.api`'s additions; and the slot order with a mission's groups after the waves' slots.

## The builders' own reviews, checked

`arkitektur-spela.md` (part A) and `arkitektur-editor.md` (part B):

- **True at `1fe210e`:** nothing in `client-gdx` or `desktop` `main` for part A; part B's two `client-gdx` files are layout only; `HomeFiles` changed in its Javadoc only; no rule changed; the determinism searches (mine found none of the forbidden calls in the added lines of `sim`, `format`, `session`, `editor-core` and `ai`; the added streams are sequential over lists); `Feats` marks a step's hits first (`hitNow`) and still has no test for the case; `MessageBoard.done`, `finish` and `EditorDefaults.hasMission` are gone; every commit that touches an `api` package carries its decision note (19 of 19 commits, and the three merges that change one).
- **"The physics did not change"** I checked another way than by the state sum: probe 4.
- **Not as written any more:** part B's note 3 ("when missions are recorded, the format will need a line") has come due (D3).
- **Not checked by me:** their 83 s for `quick`, and the two reference images they report as differing.

## The earlier independent reviews

- `arkitektur-uppdrag.md`: finding 1 (a null difficulty) fixed, `MissionRules.java:30`; note 2 fixed by `MissionNamesTest`; note 3 fixed, `GameData.java:218–236`; note 4 half fixed (N8); note 5 fixed (`shownGoals` and `MissionDef.MODE` are gone, `Computers.send` returns nothing); note 6 fixed (probe 3: "a mission is given, but the match is of the mode 'duel'"); note 7 fixed in `granssnitt.md`. Note 8 I did not check.
- `arkitektur-foremal.md`: finding 1 fixed, `LooseCollisions.java:111–124`; finding 2 fixed, `Walls.java:120–141` with `WallsTest.aSlantingDoorIsListedOnlyInTheCellsItCovers`; note 3 settled by level format 7; note 4 fixed in `Simulations`' Javadoc; note 5 fixed at W6's gate; note 6 fixed in the Javadoc of `TetherState` and `TetherReleased`; note 7 fixed, `FreeBodies.java:333`; note 9 fixed, `Tethers.java:290`; note 10 fixed in `moduler.md` (thirteen scenes, as `Lab.scenes` has). Note 8 is left (N8). Note 11 I did not check.

## What I checked

- **`./gradlew quick`** at `1fe210e`: BUILD SUCCESSFUL, `kravCheck: 409 requirements, 220 done, 300 cited by tests`. The first run took 57 s with much from the cache. A run with `--rerun-tasks` took 2 min 40 s, while other work loaded the machine (load averages of 72, 53 and 37 over one, five and fifteen minutes), so it says nothing about the 90 s limit of `CLAUDE.md` either way. The suites' own times add up to 266 s over twelve modules run side by side. **The limit should be measured on a quiet machine before the gate.**
- **Probe 1, the readers.** Each shipped mission, the editor's mission template, the format's sample mission, the shipped campaign, the progress sample, and three levels (version 7, version 6, Budvägen): every value replaced in turn by eleven odd values, every field removed, an unknown field added to every object, the first entry of every list doubled, five other versions, fourteen kinds of unreadable bytes, and the file cut off at two hundred places. 37,054 variants: 3,798 read, 33,256 refused with `FormatException`, none threw anything else.
- **Probe 2, every variant of a mission that still reads.** The four shipped missions and the two test missions, each value replaced in turn by twelve values of the right and the wrong kind and each list entry removed: 3,555 variants read. For each whose names the level has, every rule set and level of difficulty; for each of those `Simulations.check` passes, `Simulations.create` and three seconds of random controls for every slot, the tether's button among them, with an event set off by hand every 37 steps and one unknown event (which must be refused and leave the state sum as it was). 18,114 matches played; nothing threw.
- **Probe 3, the checks with a mission made in memory:** three missions, each with every text, record and list set to null in turn, at every depth, and each list given a null entry: 3,806 calls of `MissionChecks.references`, `Simulations.check` (with the difficulty `medium`, null and `x`) and `LevelCheck.check`, and a null mission, a null level, a mission in a duel, two pilots and none. Nothing threw.
- **Probe 4, W6's matches on both commits.** I built the classes of `4c7f4c2` from `git archive` in a copy, and played the same 88 matches on each: the eleven shipped levels in each of their modes, under both rule sets, with two and four players, once with random controls and once with the game's bots, the computer's ships flown by `Bots.computer`, 90 s each. After every step I took a digest of every event but `Aerobatics` and of everything the view shows of ships, their status, the race, loose objects, shots, bodies, turrets, shockwaves, the waves and the match. The tether's button was left out of both, since it did nothing at W6. **All 88 are the same, step for step.**
- **Probe 5:** D1.
- **Read in full:** `LevelV6ToV7`, `TuningV6ToV7`, `JsonCodec`, `DataChecks` (the new part), `CampaignDef`, `ProgressDef`, `MissionDef`, `Formats` (the diff), `Feats`, `MissionRules`, `Computers` and `World` (the diffs), `Mission`'s fields and state sum, `GameData`, `Progress`, `GameMatch`, `DuelRecording`, `StuntScore`, `MessageBoard`, `Stars`, `EditorModel` (the diff), `TestFiles`, every build file's dependencies, and the diffs of `client-gdx`, of every `api` package but `SimEvent` and `Edit`, and of `Replay`.
- **Tuning values in the code:** I listed every numeric constant W7 adds to production code. In `sim` they are the format's and the simulation's bounds, state codes, `SLING_SWEEP` (the goal's quarter turn) and `Doors.TOUCH`; in `client-core`, sizes of marks in pixels, as the radar's are. The tether's, the cargo's, the board's and the stunts' values are in `data/tuning.json`.
- **`internal` packages:** every import of an `internal` package in production code is from its own module.
- **`moduler.md` and the dependency table:** each module's `project(...)` lines agree with `allowedModuleDependencies`, and the rows of `moduler.md` with both.

## What I did not check

- **`./gradlew check`,** its slow tests and render tests, `labb`, `perf` and `soak`. The parts' own reviews say that `editor.png` and `lab-screen.png` differ from their reference images and that no reference is installed; if that still holds, `check` fails, and the image review and a `golden` commit come before the gate. I did not run it and looked at no picture.
- **`MissionRows`, `MissionTexts`, `TestPanel`, `MapView`, `MissionMarks`, `DoorMarks`, `CargoMarks`, `GameView` and `MissionEditor`** beyond their imports, their static fields and what the searches above cover; `SimEvent`'s and `Edit`'s new records beyond their being additions with Javadoc (`quick` passes the Javadoc rule).
- **`Mission`, `Doors`, `Resets` and `Tethers`** beyond what the earlier independent reviews covered, as asked.
- **Whether every requirement set to done in W7 is shown:** that is `kravrevisor`'s.
- **How anything looks, sounds or plays.**
