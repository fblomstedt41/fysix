# W8 gate: architecture review, round 4 (the freeze note)

Reviewer: `arkitekturvakt`, 2026-12-10. Tree: `w8` at `aa0eaa5` in the worktree `scratchpad/w8m`, read only. Compared against W7's gate `ee4ac97` and round 1's `a67ae68`. Checked: the draft `scratchpad/gate8/docs/0098-what-the-w8-gate-freezes.md`, sentence by sentence; the scope `omfang.md` where the note leans on it; the questions for the customer in `docs/adr/0080` to `0097`; `docs/arkitektur/granssnitt.md`'s status column. Line numbers like "0098:133" are the draft's.

This file is the only thing I wrote. I did not run Gradle, did not compile anything, and did not change the worktree or the draft.

Severity: **Obstacle** means the gate must not be passed. **Defect** means it should be fixed before the note is put to the customer. **Note** means fix it when convenient, or record it.

**Verdict: no obstacle. Five defects and nine notes.**
- Most of the note holds. Every count I checked is right except the ones below, and so is every version, sample and constructor.
- **D1.** One sentence is false about what an earlier gate froze: settings format 2 is frozen by `0055`.
- **D2.** The note states a rule for formats it does not freeze, then lists three W8 changes that break that rule.
- **D3.** Two frozen items are contradicted by open questions: the gamepad layout (`0095`) and air that thins with height (`0086`, question 6).
- **D4.** Six sentences are false or imprecise.
- **D5.** `granssnitt.md`'s status column disagrees with the note in two rows. Thirteen more rows do not name the new freeze.

On the builder's choices, I mostly agree (section "The choices" below). I would not freeze anything else. Apart from D3, I would not move anything out of the frozen list either, but three frozen signatures name types that are not frozen, and the note should say so (N2).

## What I checked, and how

- **Diffs:** `git diff ee4ac97..aa0eaa5` and `a67ae68..aa0eaa5`, for every `*/api/*` file, the level and data samples, the migrations, `JsonCodec`, `DuelRecording`, `FlightFiles`, `World`, `Mission`, `TeamPlay`, `LevelRules`, `LevelChecks`, `DataChecks` and `Computers`.
- **Samples, compared byte for byte with `git show … | cmp`:**
  - `data/v7/tuning.json`, `data/v3/ships/fighter.json`, `data/v3/weapons/mine.json` and `data/v2/bots.json` against W7's shipped files;
  - `data/v4/ships/scout.json` against `fe83dda^`;
  - `data/v3/bots.json` against `6ec4229^`;
  - `data/v1/personalities.json` against `4f9bf14^`.

  All seven match.
- **Tuning:** a script compared W7's `tuning.json` with today's file. W7 has 109 names, today's file 118, and no W7 value changed. The nine new names and their values are the note's.
- **Record shapes:** a script counted components and constructors. `ShipDef` has 21 components, with constructors of 20 and 16. `WeaponDef` has 20 (W7: 17), with constructors of 17, 16 and 13. `LevelDef` has 38, with constructors of 37, 32, 30, 27, 23 and 10. `BodyDef` has 11, with constructors of 10 and 9. `SpawnDef` has 4, with one of 3. `BotsDef.Behaviour` has 36, with constructors of 35 and 31; neither has a caller in any module's source. `RuleSet` has 18.
- **Levels:** I listed W7's 23 shipped levels with their versions, and whether each changed since `ee4ac97`. The 11 version 5 levels and Vågbrytaren (version 7) are unchanged. All 11 mission levels are now version 8. Four level descriptions changed: Kometbanan, Kristallringen, Skuggsidan and Spärren. Kristallringen has four start points at x 1,150. Missions: only `samlaren.json` and `snalskjuts.json` changed, and `belagringen.json` is new.
  - Round 1 said "all ten" mission levels. That was my miscount; the draft's eleven is right.
- **Reference sums:** `git log a67ae68..aa0eaa5` is empty for `DeterminismTest.java`, `MatchDeterminismTest.java`, `ReplayTest.java` and `flight.replay`. W7's three values appear only in those tests' comments, not in any assertion.
- **The soak:** the `matcher.jsonl` of the soak runs in `gate8/soak-r3` and `gate8/soak-r4` is byte for byte that in `gate8/soak` (round 1's run, at `a67ae68`).
- **Commits after round 3** (`60634db`, `9d6a873`, `f7ac6c5`, `aa0eaa5`). The two that touch an `api` package carry a note and bring `granssnitt.md` along: `60634db` (`InputMapper`; `0087` and `0096` addenda) and `aa0eaa5` (`MissionDef` Javadoc; `0097`, `granssnitt.md` row 9). `60634db` gives `slowTest` a timeout of 60 min, a 1 GB heap and the serial collector, and `timedTest` a timeout of 10 min. It weakens no rule. FX_R18.25 holds.

**Not checked:** I did not see any test pass at `aa0eaa5`. Where the note says `quick` asserts something, I checked that the asserting files are unchanged, not that `quick` was green at the tip.

## `0098` against the code: what holds

Checked, and true at `aa0eaa5`:

- **Context and form:**
  - 0098:7–11: what each round checked, and `FormatVersionRowTest` (`format/src/test/…/FormatVersionRowTest.java`, `0096` addendum).
  - 0098:21–23. The level 7 migration and the samples are unchanged. W7's `sim.api` shapes changed only in Javadoc: `MissionStatus`'s change is Javadoc only, and `GoalStatus`, `DoorState`, `TetherState`, `Pilot` and the one-pilot `MatchSetup.mission` are not in the diff.
- **What changed on purpose since `a67ae68`:**
  - 0098:35–38, `World.bringBackDry` (`World.java:502–506, 564–571`): `comeBack`, the recorded start, `letGo`, `passages.forget`, `feats.forget`. All three dry rules call it.
  - 0098:39–42, the lost load (`Mission.java:472–491`) and `0097`'s failure (`:796–811`).
  - 0098:43–49, the shipped levels and missions (see above).
- **What W8 added (0098:55–86):** every item. `MatchSetup` keeps its constructors of 10, 8, 7 and 6 arguments. `SimEvent` has seven new events and `Score`. `EditorSession.Tool` and `ObjectKind` have six new constants each.
- **Level format 8 (0098:94–141):**
  - the five lists and the record shapes;
  - `MotherShipDef` and `BEHAVIOURS`;
  - `SpawnDef.ANY_TEAM` and `LevelChecks.MAX_TEAMS = 16`, with the rule that only a level for a team mode may give a start point a team (`LevelChecks.java:332–343`);
  - the air's bounds (`:240–254`, with `MAX_RANGE` 100,000 and `MAX_ZONE_DRAG` 10);
  - `MODES` and `TEAM_MODES`;
  - `LevelV7ToV8`'s defaults and refusals;
  - the mode checks (`:390–450`);
  - the nine names of `MAY_BE_NULL` (`JsonCodec.java:162–172`);
  - `levels/v8/everything.json`: two flags, one ball, one crystal, two bases, one zone, one mother ship and one body with air.
- **Tuning format 8 (0098:145–173):**
  - the nine names, their values and their order in `TuningV7ToV8`;
  - `SimApiContractTest`: 77 names today, 69 at `ee4ac97`;
  - `Tuning.TEAM_NAMES` and `World.stateHash` (`World.java:968–973`);
  - the whole-number refusal (`Tuning.java:394–397`);
  - the quotations from `0070`, `0084` and `0090`.
- **Ship format 5 and weapon format 4 (0098:177–214):**
  - `0064`'s row ("New equipment (W8) means version 4");
  - `EQUIPMENT`, `MotherDef`, `PartDef` and `KINDS`;
  - the one core and `MOST_LAUNCHED = 16` (`DataChecks.java:97, 165, 179`);
  - the weapon bounds: 16 shots, 1,080 °/s and 5,000 e (`DataChecks.java:256–312`).
- **`sim.api` (0098:218–281):**
  - `scoreLimit` (`MatchSetup.java`, record Javadoc and compact constructor);
  - the constants;
  - `TeamStatus`'s ten components and `NONE`;
  - the events;
  - the `TetherReleased` Javadoc;
  - the slot order: `Computers.launchSlots` returns the class's `launchMost`, and the Javadoc of `Simulations.create` and `WorldView.enemy` agrees;
  - every clause of the `check` contract, against the Javadoc (`Simulations.java:70–92`) and `LevelRules.teamMode` (`LevelRules.java:183–252`);
  - the quotations of `FlagStatus.Where.CARRIED` and `ZoneStatus.holder`.
- **`ai.api` and `clientcore.api` (0098:285–324):**
  - production calls `Bots.rival`, `racer` and `computer` only from `GameMatch` (`:203, :221, :361`);
  - `Rival`'s three methods;
  - `HomeFiles`' five methods;
  - `gamepadControls` and `heldPadControls`;
  - `Action`'s twelve constants, unchanged since `ee4ac97`;
  - `GamepadState`'s components.
- **The recording (0098:328–351):**
  - `"fysix2-replay 2"` (`Replay.java:26`);
  - the slot word (`DuelRecording.java:193–208`);
  - the team word and its parsing (`:299–306`);
  - the defaults for a word without a class or team (`:319–343`);
  - the check before `create` with a `ReplayException` (`:262–264, :377–381`);
  - the 18 paths of `DATA`: one tuning file, nine ships and eight weapons;
  - the `"duell-"` prefix (`FlightFiles.java:97–104`).
- **The unfrozen formats (0098:357–406):**
  - `ranglista.json`, `turnering.json` and `profiler.json`;
  - the records of the ranking, standings, tournament and personalities formats;
  - their samples, and none for standings;
  - `MissionFields.isPart`;
  - the `MissionDef` Javadoc of `COLLECT`, `LOST` and `HAS`;
  - `GameMatch.timed` and `Checks.timed`;
  - `FormatVersion.RULES = 1` and `SETTINGS = 2`.
- **Other items (0098:410–476):** `DuelSetup.GOALS` and `DEFAULT_GOAL` (`DuelSetup.java:96–108`). Every known limit I spot-checked still holds:
  - `SharedFrame.java:147`;
  - `0090:3` still says "being written";
  - `TeamTasks.clearOfBodies`;
  - `ExtremeNumbersTest`'s `ThreadMXBean`;
  - `ClassBalanceTest.java:264`;
  - `MotherShips.DOOR_GAP`;
  - `pad.start`;
  - `ProbeLevelsTest` is unchanged since `a67ae68`.

## Findings

### Obstacle

None.

### Defect

**D1. The note lists settings format 2 as not frozen. `0055` froze it.**
- **What:** 0098:359–361 opens "Formats new or opened in W8 that this gate does not freeze … These are not frozen beyond `0079`'s rule for missions". 0098:406 then lists "Settings format 2, unchanged in W8".
- **But:** `0055:24` froze "settings format 2". `0069:26` says "settings 2, frozen by `0055`".
- **The heading is also wrong for the rule set.** Rule set format 1 is "neither frozen" (`0069:24`), which is right, but it was not new or opened in W8 either.
- **Why it matters:** a customer signing this note would read it as unfreezing a format an earlier gate froze.
- **Correction:**
  - Retitle 0098:359 to "Formats this gate does not freeze".
  - Take 0098:406 out of that section and write, under "Other things not frozen" or under a short "Kept" line: "**Settings format 2** stays frozen as `0055` froze it, unchanged in W8. Gamepad buttons chosen in the settings (FX_R02.05) would make it version 3 (`0034`, `0095`)."

**D2. The rule for unfrozen formats, and W8's own changes of meaning, do not agree.**
- **What the note says:**
  - 0098:361: "Every later change comes as a new version with a migration and an old-version sample".
  - 0098:41: "This changes what a file of mission format 1 means, without a new version. The mission format was not frozen (`0079`)."
- **The note's own list contradicts the rule.** These changes were made within a version:
  - `keepAway`'s meaning in personalities 1 (0098:375, `0092`);
  - `defendEvery`'s meaning in bots 4 (0098:370, `0096`);
  - three changes of meaning in mission 1: "the player" means any of one to four (`0086`), a load is lost with its ship (`0091`), and a goal to collect fails when too few pickups are left (`0097`).
- **`0079` asked for a new version.** `0079:65` says that every later change to the mission format "comes as a new version with a migration and an old-version sample, as for a frozen format". "Was not frozen" does not answer that.
- **What reconciles them:** W7's gate is not signed (`docs/waves/W7/grindrapport.md:5`: "the gate is not passed", and W2 to W6 are not signed either). So `0079` is not yet in force. `0069:31` handled the same situation the same way: a change made before the freeze takes force, recorded in a note.
- **Why it matters:** after this gate the rule will be applied to these five formats. As written, it is already broken.
- **Correction:**
  - Replace 0098:361 with: "These are not frozen. A file that reads today will read after the freeze, and a change of shape comes as a new version, with a migration and an old-version sample. W8 changed what a field means within a version three times (`0086`/`0091`/`0097` for mission 1, `0092` for personalities 1, `0096` for bots 4), each recorded in its note. After this gate, a change of meaning in these formats is recorded the same way and needs no version. [Or the builder's other choice: it needs one.]"
  - Replace 0098:41 with: "This changes what a file of mission format 1 means, without a new version. `0079` asked for a new version for every later change of the mission format. It is not in force, since W7's gate is not signed, and the change is recorded in `0086`, `0091` and `0097`."
  - Add one sentence under "W7's freeze through W8" (0098:17): "W7's gate is not signed, so `0079` is not in force. W8 changed what it froze only where listed here, as `0069` did with W6's tightening."

**D3. Two frozen items are contradicted by open questions.**

*a. The gamepad layout.*
- **What the note freezes:** 0098:313 lists "`gamepadDrives(player, action)` is now true for every action of a player on a gamepad (`0095`)" under "What is frozen".
- **That sentence describes the layout.** `gamepadDrives`'s own contract is "true when the player uses a gamepad and the gamepad has a control for the action" (`InputMapper.java:378–384`). It is true for every action only because `PAD_LAYOUT` (`:331–346`) maps all twelve.
- **The layout is open:**
  - `0095:3`: "The layout is the builder's choice, open to the customer."
  - The note itself says buttons chosen in the settings, the rest of FX_R02.05, are still to come (0098:319). A player who unbinds an action would make `gamepadDrives` false for it.
- **Correction:** replace 0098:313 with: "`gamepadDrives(player, action)` keeps its contract: true when the player is on a gamepad and the gamepad has a control for the action. With `0095`'s layout that is every action. The layout is not frozen (below)."
  - Add `PAD_LAYOUT` to the "Not frozen" bullet at 0098:319.

*b. Air that thins with height.*
- **What the note freezes:** 0098:111–114 freezes `AtmosphereDef`, whose Javadoc says the drag is "the same at every height in the shell" (`AtmosphereDef.java:4–8`). 0098:230 freezes `BodyState.atmosphereDrag`, "how hard the air slows what moves through it".
- **The question has two answers.** `0086`'s question 6 says that air thinning with height "would be a field or a fixed rule". 0098:423 covers only "if it is a field". A fixed rule would change what a frozen level 8 field means without a field: the drag would become the drag at the surface.
- **Correction:** replace 0098:423 with: "air that thins with height (`0086`, question 6). As a field it means level format 9. As a fixed rule it would change what level 8's `drag` means, which is frozen as 'the same at every height', so it too needs level format 9, or `BodyState.atmosphereDrag`'s meaning left open."

**D4. Six sentences are false or imprecise.**
- **a, 0098:287, "W8 gave `Bots` three factories:".** W8 added two. The third in the list, the cannon-only `Bots.duel`, is W6's (`Bots.java:40`). `Bots` has five factories in all.
  - Correction: "`Bots` has five factories. W8 added two: `Bots.duel(bots, level, ship, weapons, seed)`, the bot with all its kit, and `Bots.rival(bots, level, ship, weapons, seed, personalities, who)`. W6's `Bots.duel(bots, level, ship, weapon, seed)` and `Bots.computer`, and W5's `Bots.racer`, are unchanged."
- **b, 0098:133–137, "Fields that may be null: nine … W7 had four:"** followed by all nine. The colon makes the nine read as W7's.
  - Correction: "**Fields that may be null:** nine, listed in `JsonCodec.MAY_BE_NULL`: [the four bullets]. W7 had four of them: `BodyDef.orbit` and `star`, `OrbitDef.around` and `WeaponDef.mine`."
- **c, 0098:351, "so a recording made at the old default (`hold/3/180`) still plays back".** This contradicts 0098:347, "no recording from before this gate plays back in a build of it". The program version is the commit (`desktop/…/Version.java:8`), and playback refuses another version. What `0094:84–86` shows is that a line rewritten to the old limit is still read.
  - Correction: "Playback reads a match's limit from its line and does not check it against the offered limits (`0094`). A line with a limit no longer offered, such as the old default `hold/3/180`, is read and played to its own limit; `TeamGameTest` rewrites a line to show it. A recording made by an older build is refused anyway, by its program version (`0050`)."
- **d, 0098:426, "A lower bound on an atmosphere's drag (`0090`, N7)".** `0090:173` asks whether the editor should "cap the drag lower": a lower *upper* bound, not a lower bound.
  - Correction: "A lower cap on an atmosphere's drag (`0090`, N7: "cap the drag lower") would refuse files that read today. A warning in the editor would not."
- **e, 0098:31, "They are still W7's: `matcher.jsonl` matched the gate's copy byte for byte".**
  - The gate's copy (`gate8/soak/matcher.jsonl`) was written at `a67ae68`, by W8. W7's own file was not on the disk (telemetry report round 1, line 26).
  - What makes the duels W7's is the headline: 1,000 matches, 17,034,797 steps, 888/112/321, 0 problems, as in `docs/waves/W7/grindrapport.md:14`.
  - I checked that `soak-r3` and `soak-r4` match the `a67ae68` copy byte for byte.
  - Correction: "**The soak's thousand duels** give W7's numbers (1,000 matches, 17,034,797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems; W7's gate report). Each later run's `matcher.jsonl` is byte for byte the gate's first run at `a67ae68` (`0092`, D3). W7's own file was not kept to compare."
- **f, 0098:440, "lives shared in the mission's file (question 3)".** `0086`'s question 3 asks only "should the players share the mission's lives?". It does not say where.
  - Shared lives need no field of the mission file: `Pilot.lives` already carries them.
  - They would change what `MatchSetup.mission(…, List<Pilot>, …)`'s pilots' lives mean, and the check's mission contract, both of which this note freezes.
  - Correction: move it from item 4 to item 3 ("`sim.api`"): "shared lives in a mission (`0086`, question 3): what each pilot's `lives` means in `MatchSetup.mission(…, List<Pilot>, …)`, and perhaps a count in `MissionStatus`, an addition; a field in the mission's file only if the mission is to set them."

**D5. `granssnitt.md`'s status column disagrees with the note.** The gate freezes against `granssnitt.md` (`granssnitt.md:3`), so its status column must say what `0098` says.

*Must change, because they now say "not frozen" for what the note freezes:*

| Row | Says now | Should say |
|---|---|---|
| **34** `TeamStatus`, `FlagStatus`, `ZoneStatus` | "new in W8, not frozen (`0081`)". Its purpose column lists `MatchSetup`'s team modes and `scoreLimit`, the four team events and `Kind.FLAG`/`BALL`/`CRYSTAL` | "new in W8. `TeamStatus`, and the team modes, `scoreLimit`, events and kinds named here, frozen at the W8 gate (`0098`). `FlagStatus` and `ZoneStatus` not frozen (`0081`, questions 1 and 3)" |
| **37** `MotherShipState` (with `Part`), `WorldView.motherShips()`, `FreeBodyState.Kind.PART` | "new in W8, not frozen (`0084`)" | "new in W8. `WorldView.motherShips()` and `Kind.PART` frozen at the W8 gate (`0098`). `MotherShipState` and `Part` not frozen (`0084`, questions 1, 2 and 7)" |

*Should name the new freeze, as row 15 names `0079` for level 7:*

| Row | Add to its status |
|---|---|
| 9 `MatchSetup`, `Pilot`, `Ability` | "W8 additions (`0080`, `0081`, `0086`) frozen at the W8 gate (`0098`)" |
| 15 `LevelDef` … | "version 8 at the W8 gate (`0098`)" |
| 17 `TuningSet` | "version 7 frozen at the W7 gate with 109 names (`0079`); version 8 at the W8 gate with 118, except `camera.fightDistance` and `mode.dryTime` (`0098`)". The row says neither today; that `0079` froze version 7 is missing too |
| 18 `ShipDef` | "version 5 frozen at the W8 gate (`0098`)" |
| 19 `WeaponDef` … `RuleSet` | "weapon version 4 frozen at the W8 gate (`0098`); `RuleSet` not frozen (`0069`)" |
| 35 `FlagDef` … `HoldZoneDef` | "level format 8, frozen at the W8 gate (`0098`)" |
| 38 `MotherDef`, `PartDef`, `ShipDef.mother` | "ship format 5, frozen at the W8 gate (`0098`)" |
| 39 `MotherShipDef`, `LevelDef.motherShips`, `MissionFields.isPart` | "level format 8, frozen at the W8 gate (`0098`); `MissionFields.isPart` not frozen, with the mission format" |
| 41 `AtmosphereDef` … `EditorDefaults.atmosphere()` | "`AtmosphereDef`, `BodyDef.atmosphere` and `BodyState`'s three frozen at the W8 gate (`0098`); `EditorDefaults.atmosphere()` not frozen". This depends on D3 b |
| 43 `Bot`, `Bots` | "`Bot` frozen at the W6 gate (`0069`); `Bots` and `Rival` not frozen (`0069`, `0098`)". `Rival` should also stand in the first column |
| 56 `Replay`… | "the setup lines frozen at the W8 gate (`0098`)" |
| 65 `HomeFiles` | "its fifth method `delete` (`0082`) frozen at the W8 gate (`0098`)" |
| 66 `InputMapper`, `Action`, `MenuKey` | "W8's `gamepadControls` and `heldPadControls` (`0095`), additions frozen at the W8 gate (`0098`); the layout not frozen" |
| 68 `PadControl` | "not frozen (`0095`, `0098`)" |

Rows 12–14, 26–31, 36, 40 and 67 already agree with the note.

**Build rule:** `FormatVersionRowTest` shows how to do this. A fast `format` or `archtest` test could read `granssnitt.md`'s status column and the freeze note's "Not frozen" type names, and require that no row says "not frozen" for a type the note's frozen list names. Simpler and enough: each status cell that names a frozen version must cite the freeze note that froze it (a regex over "version N" and "fryst" or "frozen").

### Notes

**N1. The reference sums paragraph (0098:24–30) can say more, with less reasoning.**
- `DeterminismTest.java`, `MatchDeterminismTest.java`, `ReplayTest.java` and `flight.replay` are unchanged since `a67ae68` (`git log` is empty). So `quick` at `aa0eaa5` asserts exactly the three W8 values it asserted where round 1 showed W7's.
- That includes `flight.replay`'s end sum (`65d12372cebf7c6f`, `0086`). The note's "two test sums" leaves it out.
- **Correction** for 0098:30's last two sentences: "The three tests that hold W8's sums, and `flight.replay`, are unchanged since `a67ae68`, and `quick` asserts them. So W7's three values should still hold with W8's names left out. That is reasoned, and has not been shown again."

**N2. Three frozen signatures name types that are not frozen. Say so once.**
- `InputMapper.gamepadControls` and `heldPadControls` return `List<PadControl>`, and `gamepad(int, GamepadState)` takes the unfrozen `GamepadState`, as since `0034`.
- `WorldView.motherShips()` returns `List<MotherShipState>`.
- `TeamStatus.flags` and `zones` are `List<FlagStatus>` and `List<ZoneStatus>`.
- Each is coherent: the method or record is frozen, and the element type may change. The note does not say that this is how it reads.
- **Add**, after 0098:90: "A frozen signature may name a type that is not frozen: `TeamStatus`'s flags and zones, `WorldView.motherShips()`, and `InputMapper`'s gamepad methods. The signature is frozen; the named type's shape is not."

**N3. `collect.carry` sits under an open question, as `camera.fightDistance` does.**
- `0081`'s question 4 asks whether a three-crystal limit is the game the customer wants. A "no" could be a value, an unlimited carry, or no limit at all, which would take away the tuning name and `TeamStatus.carry`'s meaning.
- The note excludes `camera.fightDistance` (0098:172) for the same kind of reason and keeps `collect.carry` frozen without saying why.
- **Either** add it to 0098:170–173 ("`collect.carry`: `0081`'s question 4"), **or** add a sentence: "`0081`'s question 4 is answered by a value; a carry without limit is `collect.carry` set high, and `TeamStatus.carry` says so." I think the second is right: the name can stay whatever the answer.

**N4. `ai.api`'s open questions are overstated (0098:300–303).**
- `0082`'s question 5 (who sits where) is the setup's (`DuelSetup`) and the personalities file's (`teamOrder`). `0092`'s D2(b), class tactics, would be `DuelBot` and the bots' data.
- Neither needs `Bots` or `Rival` to change. Only `0082`'s question 6 does: a rival that outlives a match. That one may also reach tournament format 2, if a grudge is to last through a tournament that is saved and resumed.
- **Correction:** "**Open questions that may change them:** `0082`'s question 6, a grudge through a series or a tournament: a rival that outlives a match, and perhaps the grudge in the tournament's file. `0082`'s question 5 and `0092`'s D2(b) change the setup and the bots' data, not `ai.api`."

**N5. Two questions reach further than the Consequences list says.**
- **`0080`'s question 3** (a player chooses the weapons). 0098:430 names only ship format 6. A yes needs the weapons in `Pilot`, which `sim.api` froze at W5 (`0064`), and in the recording's slot word (0098:332). Add both to item 2, or to item 3 and the recording.
- **`0091`'s question 1** (a lost load put back in the ring). `0091:151` offers two ways: "another rule of the simulation, or a mission format that can put a pickup back". 0098:441 gives only the second. As a rule, it would change, within mission 1, what `Trigger.LOST`, `Goal.COLLECT` (`0097`) and `Condition.HAS` mean, the three Javadoc comments 0098:399 cites.
  - Correction: "a lost load put back in the ring (`0091`, question 1): by the mission's file, mission format 2; as a rule of the simulation, it changes the meaning `0091` and `0097` gave mission 1".

**N6. Frozen details the level 8 and recording sections leave out.** The note freezes "every field as at the gate", so these are covered, but a reader of the note would not find them:
- `BaseDef.team` may be `-1` (`BaseDef.ANY_TEAM`), a base of every team. It counts only in Samlarkamp: `TeamPlay.java:172–179` leaves it out of Erövra flaggan and Boll, and `WorldView.bases()` follows.
- `FlagDef.team` is 0 or 1 (`LevelChecks.java:350`).
- A mission's slot word: playback reads only its last field, `who`. Lives, equipment and rounds come from `Pilot.forMission` (`DuelRecording.java:244–249`). The words are written and not read.
- **Add** to 0098:107–109: "A base's team is `-1` (`BaseDef.ANY_TEAM`) for a base of every team, which counts only in Samlarkamp. A flag's team is 0 or 1."
- **Add** to 0098:339: "Playback takes each player's lives, equipment and rounds from the mission (`Pilot.forMission`), and only `who` from the word."
- **Related, 0098:235:** "`WorldView.bases()`, which lists a base of every team only in Samlarkamp" can be read as "lists bases only in Samlarkamp". Correction: "`WorldView.bases()`: the bases of Erövra flaggan, Samlarkamp and Boll, in the level's order; a base of every team only in Samlarkamp; empty in any other match."

**N7. "Other things not frozen" holds a frozen thing (0098:416).** The player counts per team mode are frozen in the check's contract (0098:258), as the bullet itself says. What is not frozen is `DuelSetup`'s copy of them, which is a known limit and is already listed at 0098:455.
- **Correction:** delete 0098:416. 0098:455 covers it.

**N8. Wording, citations and smaller completeness:**
- **0098:23:** "The slot order keeps its four parts and gains a fifth." Its first part changed for a mission: one player became one to four, and the check's refusal of more was lifted. `MissionStatus.held`, `fuel` and `damage` became the players' together (`0086`). `0079:55` foresaw both, and the note should say so here, not only at 0098:281.
  - Add: "A mission's players are one to four (`0086`), and `MissionStatus.held`, `fuel` and `damage` are theirs together, as `0079` left W8 to decide."
- **0098:47:** the four descriptions are `0091`'s addendum ("what `ShippedLevelsTest` reads", `0091:166`). `0088`'s addendum only lists the commit. Cite "(`0091`, addendum; commit `eda0814`)".
- **0098:274:** "new modes, events, queries and enum constants are additions". `0069:103` names modes, events and queries. Enum constants come from `0034:19–20` (`Action`, `Sound`) and `0064:23` (`DamageCause.ZONE`). Cite them. `granssnitt.md:76` should add "konstanter i en uppräkning" with them.
- **0098:309:** "The architecture review counted it as an addition". The rule is `0064:24`: "A new method is an addition; a changed meaning is not". Cite the rule, not the review.
- **0098:319:** "the rest of FX_R02.05, come in W9". In `docs/krav/krav.yaml:100–105`, FX_R02.05 has `vag: W3` and `status: pågår`. "W9" is `0034`'s plan. Write "(`0034` places it in W9; the requirement is W3's, `pågår`)".
- **0098:350:** a successful save's log line also says "Duellen sparad i" (`FlightFiles.java:73–79`), not only a failed one.
- **0098:411–413:** each mode also offers "none" (0, most points win; `DuelSetup.java:96–102`). Write "offer the most points, or first to 3, 5 or 10".
- **0098:462:** since `60634db`, `SoakTest` does not copy `DuelSetup`'s seating. It departs from it on purpose, and its comment says so; only the free places' rule is copied. Correction: "`GameBots` copies `GameMatch`'s bot assembly by hand. `SoakTest`'s seating departs from `DuelSetup`'s on purpose and copies only the free places' rule (round 2's N6, round 3's N3; `SoakTest`'s comment)."
- **0098:463:** `ShieldPulsed` is read by the physics lab's `AbilitiesScene` (`lab/src/main`), though by nothing in the game. "no consumer in the game" stays true. Say "(the physics lab reads `ShieldPulsed`)".
- **0098:277:** `0084`'s question 1 asks whether the generator's shield should protect every part alike, a rule. Question 7 asks for a shield per part. Write "question 7 asks for a shield per part, as chapter 3's row says; question 1 whether the generator's shield guards every part alike; question 2 whether the hangar stays a kind".

**N9. The commits after round 3 were reviewed by no round before this one.** I checked the four (`60634db`, `9d6a873`, `f7ac6c5`, `aa0eaa5`) for FX_R18.25 and determinism (above). `Mission.collectedOrShort` walks an `int[]` by index and adds no state, so nothing new was summed. 0098:7 says the list comes from "the review's three rounds"; add round 4 once this report is in.

## The choices (judged)

| Choice | My view |
|---|---|
| **Level format 8 frozen** | **Agree**, with D3 b. No open question in `0080`–`0097` needs a new level field, except air that thins (`0086`, question 6) and `0079`'s carried-over questions, which the note lists. Pads at the bases (`0090`) are data. `0084`'s question 3 (a mother ship moved by a blow or a pull) is a rule, and the class has its mass already |
| **Tuning 8 frozen except `camera.fightDistance` and `mode.dryTime`** | **Agree.** Both exceptions are right: `0084`'s question 4 and `0090`'s "as well, or instead" can each take a name away. For `collect.carry` see N3. Questions that would add a name (`0080`'s 5 and 6, `0090`'s N9) mean tuning 9, which the freeze allows |
| **Ship 5 and weapon 4 frozen** | **Agree.** `0084`'s questions 2 and 7 would change `PartDef.KINDS` or add a shield to a part. Ship format 6 with a migration handles both, and the note says so (0098:427–430). Leaving a format open would not save the migration, since `0079`'s rule asks for one anyway |
| **`sim.api` additions and `TeamStatus` frozen** | **Agree**, with N2 written in. `TeamStatus`'s own components survive every open question: `0081`'s 1 and 3 change only `FlagStatus` and `ZoneStatus`, and question 4 is a value (N3). Freezing the team modes, `scoreLimit` and the check's contract now is what W10's network layer needs |
| **`Simulations.check`'s contract frozen** | **Agree.** No open question changes a team mode's refusals. The mission clauses would move only with shared lives (D4 f), which a yes would decide as a change of its own |
| **`Bot.decide`, `HomeFiles`, `InputMapper` and `Action` frozen** | **Agree**, except the sentence on `gamepadDrives` (D3 a) |
| **Recording format 2 and its setup lines frozen** | **Agree.** Every recording is bound to its build (`0050`), so freezing the line costs little and gives W10 a fixed form. A yes to `0080`'s question 3 would add to the slot word (N5) |
| **`MotherShipState`, `FlagStatus`, `ZoneStatus` and the meaning of `MissionStatus.fuel`/`damage` open** | **Agree.** Each is under a named question: `0084` 1/2/7, `0081` 1 and 3, `0086` 4 |
| **`Bots`, `Rival`, `GamepadState`, `PadControl` open** | **Agree.** `PadControl` waits for FX_R02.05. `Bots` waits for `0082`'s question 6 (N4) |
| **Bots 4, personalities 2, standings/ranking/tournament 1, mission/campaign/progress 1 open** | **Agree.** The bots' and personalities' files are the game's own and were changed three times in the fix round. The player's two new files reach nobody outside the project until the play test. Mission, campaign and progress stay as `0079` left them. **But** fix the rule they are left under (D2) |

**Is anything left open that should be frozen?** I found nothing that W9 or W10 needs to be fixed now and the note leaves open.
- The closest candidate is `ranglista.json` and `turnering.json`. The play test will write them on the customer's machine, and from then on "may still be renamed without a migration" (0098:357) is no longer true of that machine.
- That is acceptable if the note says the renaming window closes at the play test. Add: "…until the play test writes them; after it, a rename needs a migration".

## What I could not check

- **Gradle:** I did not run it, at the caller's request. I have not seen `quick`, `check`, the reference sums, the planted faults or the render tests pass at `aa0eaa5`. The claim at 0098:30 that "`quick` asserts them" rests on the test files being unchanged (N1).
- **The 448-run comparison** was round 1's, at `a67ae68`, and was not repeated.
- **Whether the customer reads "frozen" as the note means it.** That is the customer's to sign.
