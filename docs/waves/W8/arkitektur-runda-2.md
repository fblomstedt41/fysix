# W8 gate: architecture review, round 2

Reviewer: `arkitekturvakt`, 2026-12-10. Tree: `w8` at `8d1a7ce`, in the worktree `scratchpad/w8m`, against round 1's `a67ae68`: `git log a67ae68..8d1a7ce`, 38 commits, 118 files. I read the fix rounds' notes `docs/adr/0088` to `0092` (and their addenda), `docs/arkitektur/granssnitt.md` and `moduler.md`, the root `build.gradle.kts`, and the changed production code in `format`, `sim`, `ai` and `client-core`. I also read the new and changed test helpers. I checked the notes' claims against the code and did not take them on trust. The only file I wrote is this report. `git status` in `w8m` was clean before and after.

Severity: **Obstacle** means the gate must not be passed. **Defect** means it should be fixed in the wave. **Note** means record it, or fix it when convenient.

**Verdict: no obstacle from the architecture.**
- **Round 1:** both defects (D1, D2) are closed. Of the thirteen notes, N4, N6 (part), N7 and N10 are closed, and N11 is closed in part. The rest stand as the notes say.
- **New in this round: three defects.**
  - **D1:** `granssnitt.md`, `moduler.md` and one format message say things about the bots' and the personalities' formats that are no longer so.
  - **D2:** the Javadoc of `Bots.duel` with the kit still describes the bomb and the afterburner from before `0092`.
  - **D3:** `check` is red at the branch tip on purpose (`ClassBalanceTest`), and nothing in the build marks the failure as known.
- **Also nine notes.** The one that matters most is N3: the bots the game fields fly with values that the bots' format would refuse (I computed Cleo's `dodgeBelow` at 1.05 against the check's 0 to 1). The five new bot values can now be targets of a personality's effect, with no bound on the result.

## What I ran, and what I did not

**Ran or read (checked):**
- `git log`, `git diff` and `git show` over `a67ae68..8d1a7ce`, file by file for the production code listed in the brief.
- I compared the old-version samples to the shipped files at the commits before each format change, byte for byte:
  - `format/src/test/resources/data/v2/bots.json` against `a67ae68:assets/data/bots.json`: same.
  - `data/v3/bots.json` against `6ec4229^:assets/data/bots.json`: same.
- I counted `assets/data/tuning.json`: format 8, 118 names. `mode.dryTime` is among them and is absent from the v7 sample, as the migration expects.
- For every non-merge commit that touched `/api/`, `format/internal`, `FormatVersion`, `DataChecks` or `DuelRecording`, I listed the files under `docs/adr/` and `docs/arkitektur/` that the same commit carries (table below).
- I searched the added lines of `sim`, `format`, `ai`, `session` and `editor-core` for `Math.`, `HashMap`/`HashSet`/`Map.of`/`Set.of`, clocks, `Random`, threads, parallel streams and non-final statics. The added lines have none of them. The new statics are `private static final` tables or constants only.
- I computed, with a short Python script outside the repo, each named personality's scaled bot values from `assets/data/bots.json` and `personalities.json`, using the formula in `Personalities.factor` (N3).

**Not run, as the brief asked:** Gradle of any kind (`quick`, `check`, `kravCheck`, `labb`, `soak`, archtest), the hook test script, and any compilation. So I have not seen any test pass or fail at `8d1a7ce`.

The build's rule files are unchanged since round 1. `git diff a67ae68..8d1a7ce` is empty for `build-logic/`, `archtest/`, `tools/`, `settings.gradle.kts` and every module's `build.gradle.kts` except `ai`'s, which only passes two soak properties on. So round 1's finding stands structurally: `quick` weakens no rule and skips no test. I have not seen it run at this commit. The time limit of `quick` is not judged.

## Round 1's findings at `8d1a7ce`

| Round 1 | Now | How (commit) and how I know |
|---|---|---|
| **D1** `Simulations.check` silent on the team modes | **Closed** | `46a4392`. `Simulations.java:78–84` now lists the six refusals. I read them against `LevelRules.teamMode` (`LevelRules.java:189–247`) and they agree: time limit, 2–16 or 2–8 players, teams 0 and 1 in Erövra flaggan and Boll, start points per team when two teams play, a base in Samlarkamp, and a points limit for team modes only |
| **D2** documents and Javadoc wrong about parts C and E | **Closed** | `46a4392`, `fc640e9`. Checked each item: <br>- `granssnitt.md:17` now counts 118 names, which matches the file. <br>- `:22` names all nine fields that may be null. <br>- `moduler.md:33` says "the scenes of `Lab.scenes()`" with no count. <br>- `moduler.md` rows 25, 29 and 30 have parts C and E. <br>- `granssnitt.md` rows 8, 13 and 15 point to the W8 rows. <br>- `FormatVersion.LEVEL`/`TUNING` and `JsonCodec.MAY_BE_NULL` are complete. <br>One count is left in prose, `granssnitt.md:17`'s "118 names", and no test reads it. New drift has come in since (D1 below) |
| **N1** W7's sums shown only by a manual plant | Open | `0088:118` lists it as not done |
| **N2** probe files read only by the render probe | Open | `ProbeLevelsTest` unchanged |
| **N3** hand copies of `RuleSet`, player counts stated three times | Open | `GameMatch.java:329` and `Checks.java:321` still copy `RuleSet`. `DuelSetup.java:111–113` still says "8 … else 16" by hand |
| **N4** a damaged match line escapes as `IllegalArgumentException` | **Closed** | `40ff690`: <br>- `DuelRecording.java:301–306` takes a slashed word only for a team mode. <br>- `:362–382` calls `Simulations.check` before `create` and wraps a refusal in `ReplayException`. <br>`0088` records the test and the fault it caught |
| **N5** proofs fly bots the game does not field | **Partly closed** | `6ec4229`: `BotLadderTest` and `ClassBalanceTest` now fly `GameBots`. `TeamBalanceTest` still flies the cannon-only `Bots.duel` (`0092:241`). See D3 and N5 below |
| **N6** jump with tether, laser with home flag | Open in part | `c3082a4` keeps the pulse out of a zone that forbids firing (`Abilities.java:218`, `Combat.fireForbidden`). Still no test uses `JUMP` in a team mode: I searched `sim/src/test` for a file that names both a jump and a team mode, and found none |
| **N7** `collect.carry` takes a fraction | **Closed** | `fc640e9`: `Tuning.java:394–398` refuses a value that is not whole. `LabTuning.whole` asks the simulation instead of restating the rule (`LabTuning.java:54–59`) |
| **N8** W8 events nothing in the game uses | Open | `ObjectTaken`, `ObjectDropped`, `FlagReturned`, `Scored` and `ShieldPulsed` have no consumer in `client-core`, `ai` or `session` `src/main`. I searched |
| **N9** `DuelRecording.DATA` copies `GameData`'s lists | Open | unchanged |
| **N10** team bots' numbers in code | **Closed** | `fc640e9`: <br>- `TeamTasks` reads `defendEvery`, `ballWait`, `ballGuard` and `hookReach` from `BotsDef.Behaviour` (`TeamTasks.java:162, 445, 463–464, 504`). <br>- No numeric literal was added to `ai/src/main` in this round. I searched the added lines. <br>- `MotherShips.DOOR_GAP` is kept as a clearance, with reasons (`0088:94`) |
| **N11** wall-clock limits in fast tests | **Partly closed** | `fc640e9`: <br>- `LevelRulesTest` and `GameViewTest` are now tagged `timed`. <br>- `ExtremeNumbersTest` measures processor time, with a 60 s hang guard on the clock. <br>- The `archtest` rule was not added (`0088:103`). See N9 below |
| **N12** parts C and E have no merge note | Open | `0084` and `0086` got addenda (`fc640e9`), but neither is about the meeting of C and E |
| **N13** hook test FAIL on this machine | Not re-run | `tools/` is unchanged |

## State per module at `8d1a7ce`

| Module | State |
|---|---|
| `format` | **Bots format 2 → 3 → 4.** <br>- **The 2 → 3 migration:** `BotsV2ToV3` gives the four team values and refuses a v2 file that holds one. <br>- **The 3 → 4 migration:** `BotsV3ToV4` gives `burstAbove` 0.8 and refuses a v3 file that holds it. <br>- **The chain:** `Formats.readBots` runs 1 → 2 → 3 → 4 (`Formats.java:295–300`). <br>- **The check:** `DataChecks` requires `defendEvery` to be whole and at least 2, and the four shares to lie in (0, 1] (`DataChecks.java:456–469`). <br>- **The samples** are the shipped files, byte for byte (above). `BotsFormatTest` reads v1, v2 and v3, and names each new field's refusal. <br>**Tuning 8** gains `mode.dryTime` (`TuningV7ToV8.java:28–32`) and stays version 8, as `0083`'s "one version for W8" allows. <br>**`PersonalitiesDef.keepAway`** changes meaning within version 1. The format is new in W8 and not yet frozen, so that is in order, and `0092` records it. <br>Findings: D1 (a stale message), N2, N3 |
| `sim` | **Deterministic as far as reading shows.** <br>- **The dry rule.** `TeamPlay.stillDry` counts in two `int` arrays, which are summed in the team-mode state only (`TeamPlay.java:844–847`). `mode.dryTime` is in `Tuning.TEAM_NAMES` (`Tuning.java:339`). <br>- **`World.bringBackDry`** (`World.java:563–568`) resets the recorded start and lets go of tethers. It now serves the race's and the Waves' dry rules too. `0090`'s addendum says so on purpose and shows it with two tests. Neither reference script brings a ship back dry, so the sums cannot show it. <br>- **`Tethers.letGo`** walks indexed arrays. <br>- **`Mission`** has a new pickup state, `GONE`. `loseLoad` walks the step's events in order (`Mission.java:472–491`). <br>- **The touch through a wall** uses a scratch array sized by the wall edges (`TeamPlay.java:152, 485–486`). <br>- **`World.java:502–504`:** the three dry rules are joined with `\|\|`, and `teamPlay.stillDry` has side effects. Only one mode's rule can be on, so the order decides nothing. I read this; I did not test it. <br>Contract: N4 |
| `ai` | **Bots still only leave controls.** <br>- `RivalBot.decide` now returns the duel bot's choice unchanged (`RivalBot.java:60–63`). The keep-away moved into `DuelBot` and is set once in the constructor. <br>- Every new kit rule is behind `orders.abilities()`. I read `DuelBot.equipment`, `:799–801` and `:458–465`, so the cannon-only and computer bots are untouched there. <br>- `Personalities.scaled` builds through the canonical constructor by component types (`Personalities.java:80`). The two extra `Behaviour` constructors do not disturb it. <br>- `Rival.personality()` is a new abstract api method (`0088`, recorded). <br>Findings: D2, N3, N6 |
| `session` | No production change |
| `client-core` | **New `SharedFrame`** (presentation only; reads `WorldView` and the layout). `client-core` may use `Math`. <br>Other changes: <br>- `GameScene` takes a second layer drawn over the effects. <br>- `TeamMarks` is split in two. <br>- `GameFlow` names a team mode's title key from the mode; all five keys exist in `sv.json:1207–1211`. <br>- `DuelRecording` (N4 of round 1). <br>- `LabTuning` and `TuningPanel` handle whole-number values. <br>No module boundary is crossed, and no new `Command` is sent. Findings: N7 |
| `editor-core` | Production unchanged |
| `client-gdx`, `desktop` | `src/main` unchanged since round 1 (`git diff --stat` is empty). So no new game logic sits in the adapters |
| `lab` | New `AbilitiesScene`. It has no static state, and its `Math` is for measuring, which a tool module may use |
| Build | Only `ai/build.gradle.kts`'s soak properties changed. `allowedModuleDependencies` (`build.gradle.kts:100–117`) agrees with `moduler.md`'s "Beror på" column. No module's dependencies changed |

### Each api or format commit, and its documents

| Commit | api / format files | `docs/adr` and `docs/arkitektur` in the same commit |
|---|---|---|
| `46a4392` | `FormatVersion`, `JsonCodec`, `Simulations` (Javadoc) | `0081` addendum, `granssnitt.md`, `moduler.md` |
| `6840bea` | `Rival`, `Bots` | `0088`, `granssnitt.md` |
| `fc640e9` | `BotsDef`, `FormatVersion`, `Formats`, `BotsV2ToV3`, `DataChecks` | `0084`, `0086`, `0088`, `granssnitt.md`, `moduler.md` |
| `a21f569` | `TuningV7ToV8` | `0090`, `granssnitt.md` |
| `e978efa` | `SimEvent` (Javadoc) | `0090`, `granssnitt.md` |
| `6ec4229` | `BotsDef`, `FormatVersion`, `Formats`, `PersonalitiesDef`, `BotsV3ToV4`, `DataChecks`, `Bots` | `0092`, `granssnitt.md`, `moduler.md` |
| `40ff690` | (`DuelRecording` only: an internal parser, no format change) | none. Recorded afterwards in `0088` |

Every api and format change carries a note in its own commit. FX_R18.25 holds. Two documents in those commits were not brought fully along (D1).

## Findings

### Obstacle

None.

### Defect

**D1. Three documents and one message are wrong about the bots' and the personalities' formats.**
- **What, and where:**
  - **The bots' version:** `docs/arkitektur/granssnitt.md:33` (`FormatVersion`) says "botar 3 (`0088`)". `FormatVersion.BOTS` is 4 (`FormatVersion.java:78`). `6ec4229` changed row 31 but not row 33.
  - **The keep-away:** `granssnitt.md:28` (`PersonalitiesDef`) says that since `0092` a cautious bot "backs off only while the gap closes". `0092:43` says the opposite: that variant was measured and dropped. The code backs off while the gap closes, *or* whenever the target is nearer than `s` of the keep distance (`DuelBot.java:1283–1286`). `PersonalitiesDef`'s Javadoc says the right thing.
  - **The format's refusal:** `StandingsChecks.java:144` says "keepAway: a share of the firing range, 0 to 1". Since `0092` it is a share of the distance the bot closes in to.
  - **The tuning entry:** `docs/arkitektur/moduler.md:25` (`format`) lists tuning 8's names by part, but not the gate's `mode.dryTime` (`0090`). `granssnitt.md:17` and `:33` do name it.
- **Why it matters:** the gate freezes against `granssnitt.md`. `CLAUDE.md` asks both documents to follow each format change in the same commit. And the message is what a person editing `personalities.json` would read.
- **Fix:** four one-line corrections.
- **Build rule:** a fast test that reads `granssnitt.md`'s `FormatVersion` row and requires each "name N" pair to equal the constant in `FormatVersion`. This is the third round in which this row or its neighbours have drifted.

**D2. The Javadoc of `Bots.duel(…, List<WeaponDef>, …)` describes the kit bot as it was before `0092`.**
- **Where:** `ai/src/main/java/net/force2dev/fysix2/ai/api/Bots.java:44–55`.
- **What it says, and what is true now:**
  - The Javadoc says a bomb or rocket is let go "when its predicted path meets the target's". Since `0092` the kit bot also does not let one go when it would itself be within the blast, where the bomb meets the target or where the bomb's life ends (`DuelBot.java:713–722`).
  - The Javadoc says the afterburner is lit "to close in on a target beyond its range". It is now lit only above `burstAbove` of the tank, and only while it closes slower than its approach speed (`DuelBot.java:821–828`).
  - The Javadoc does not mention that a kit bot low on fuel, with no pad to reach, no longer dodges or gives gas to close in (`DuelBot.java:459–465`).
- **Why it matters:**
  - `0092:3` says "No `ai.api` signature changes; `Bots.rival`'s Javadoc says what a cautious bot now does". That is true, but this public method's described behaviour did change.
  - `granssnitt.md:3` makes the Javadoc the source of truth, and `CLAUDE.md` asks for public api that can be understood without reading the implementation.
  - This is the same kind of gap as round 1's D1.
- **Fix:** three clauses in that Javadoc, citing `0092` and `BotsDef.Behaviour#burstAbove`.

**D3. `check` is red at the branch tip on purpose, and the build cannot tell this known failure from a new one.**
- **What:** `ClassBalanceTest.eachPairOfShipClassesWinsBetweenAThirdAndTwoThirdsOfItsDuelsWhateverThePersonality` (`@Tag("slow")`, `@Krav("FX_R03.04")`, `ClassBalanceTest.java:37, 230–231`) fails. `0092:119` says this, and so does the merge message of `8d1a7ce` ("fails on purpose"). FX_R03.04 stays `klar` (`krav.yaml:196`) on the strength of other tests.
- **Why it matters:**
  - The pre-push hook runs `check` (`tools/hooks/pre-push`). This repo has no remote today, but any push would be refused until this is decided.
  - Until then, every `check` run on `w8` ends red, so a new slow-test or render failure reads as "the known one". Round 1's thought, a build that shows nothing is lost, depends on `check` going green.
  - Whether a failing plan proof may stand at the gate is the customer's question (`0092`'s question 1) and the gate's to weigh, not mine. I am not weighing the proof, only the build mechanics.
- **Fix:** have the customer choose (a), (b) or (c) of `0092` before the gate. If the choice leaves the test failing for a while, record it explicitly. One way is a named list of known failures in `build-logic`, each citing its note. The test task then reports these, and fails if one of them starts to pass or any other test fails. Do not loosen the bound or skip the test quietly.

### Notes

**N1. Bots format 4 exists only because of a version made and replaced inside the same fix round.**
- `fc640e9` made bots format 3 at 00:31, and `6ec4229` made format 4 at 03:44 on the same day, both before any gate.
- `0083` chose "one version for all of W8" for tuning, for exactly this reason.
- As a result, `BotsV3ToV4`, `data/v3/bots.json`, the format-3 constructor of `BotsDef.Behaviour` and `aFileOfVersionThreeGets…` all serve a version that no build outside `w8` ever read.
- No harm is done, and `CLAUDE.md`'s table was followed to the letter. But the code carries more than it needs (FX_R18.11), and the inconsistency with `0083` is not explained in `0092`.
- Folding format 4 into 3 is still possible before the gate, since 3 never shipped. Keeping it is fine too, if it is said.

**N2. Unused api constructors, and the shipped values written in three places.**
- **Unused:** the two convenience constructors of `BotsDef.Behaviour` (format-3 and format-2 components, `BotsDef.java:169–391`) have no caller in any module, tests included. I searched for `Behaviour(` across all `.java` files.
- **Three places:** their defaults (0.8, and 3/0.7/0.3/0.97) restate the values in `BotsV3ToV4.SHIPPED`, `BotsV2ToV3.SHIPPED` and `assets/data/bots.json`.
- The project's habit of keeping old record constructors is meant to keep callers compiling. Here there are no callers.
- **Fix:** let the migrations be the only place the shipped values live, and drop the constructors. Or keep them, and have a test assert that each constructor's default equals its migration's value.
- `Rival.personality()` (`Rival.java:22–28`) is likewise used only by `RivalsInTheGameTest`. That is acceptable as an observable property, but it is an api method added for a test.

**N3. A personality's effects can push the bots' values outside the range the bots' format allows, and nothing checks the result.**
- **Where:** `Personalities.scaled` (`Personalities.java:63–85`) multiplies every `double` component of `BotsDef.Behaviour`, and `StandingsChecks.traitValues` (`StandingsChecks.java:120–129`) accepts any of them as an effect's target. The scaled `Behaviour` is never passed to `DataChecks.bots`.
- **Seen with today's data:** I computed it with `Personalities.factor`'s formula, outside the repo, without running Java. Cleo (caution 0.9, aggression 0.3) gets `dodgeBelow` = 0.5 × 1.6^0.8 × 0.4^−0.4 ≈ 1.05. `DataChecks.java:445–450` requires 0 to 1. `0092:34` reports the same 1.05.
- **New with this round:**
  - `defendEvery`, `ballWait`, `ballGuard`, `hookReach` and `burstAbove` became valid effect targets automatically.
  - An effect on `defendEvery` would give a fraction, which `TeamTasks.java:162` silently truncates with `(int)`.
  - An effect on `burstAbove` could pass 1, and then the bot never lights the afterburner.
  - No shipped effect names them today.
- **Build rule:** in `GameData` (or a format test), build each named personality's scaled `Behaviour` and `Level`, and run them through the bots' check. A planted effect of 1.6 on `defendEvery` must be refused. Or leave the whole-number components out of `traitValues`.

**N4. `sim.internal.Mission`'s new rule changes what a mission file means, and `MissionDef`'s Javadoc does not say so.**
- **The change (`0091`):** a pickup that a destroyed ship held is now `GONE`. It leaves `has`, no longer counts for a goal to collect, and makes the trigger `lost` with no object fire. Every pickup of a level is also now "needed" whenever a goal to collect exists (`Mission.java:283–286`).
- **Where it is recorded:** `granssnitt.md:9` says this. `0091:3` says "no file format changes".
- **Where it is not:** `MissionDef.Trigger.LOST` ("An object the mission needs is lost", `MissionDef.java:320`) and `Condition.HAS` (`:369`) are where a mission author looks, and they say nothing of it.
- **Who is affected:** a player's own mission (`uppdrag/`) with pickups and a collect goal now plays differently with no version change. The mission format is "not frozen" (`granssnitt.md:16`), so this is allowed. But the source of truth should say it.
- **Fix:** one sentence each on `LOST` and `HAS`.

**N5. Two balance proofs now measure two different bots.**
- `TeamBalanceTest` still flies the cannon-only `Bots.duel` (`0092:241`), while the W6 proofs and the class proof fly `GameBots`.
- `0092` keeps it so on purpose, pending the customer's word. Recorded here so the gate sees that round 1's N5 is only half closed.

**N6. `GameBots` is a hand copy of how `GameMatch` makes a bot.**
- `ai/src/test/.../GameBots.java:28–86` restates the following from `client-core`:
  - the weapons' order, through `ClassBalanceTest.WEAPONS`, against `GameData.weapons()` at `GameData.java:485–489`;
  - the default equipment (the afterburner), against `DuelSetup.java:189, 552`;
  - full magazines;
  - and how `Bots.rival` is called (`GameMatch.java:203–215`).
- They agree today; I compared all four.
- `ai`'s tests cannot see `client-core`, so if the game's assembly drifts, the proofs fly a bot the game no longer fields. That was round 1's N5, now one level down.
- **Build rule:** a `client-core` test that builds a seat's bot through `GameMatch` and through the same inputs `GameBots` uses, and compares `personality()`, the weapon list and the pilot's ability. Or move "a bot as the game fields it" into `ai.api` and have both call it.

**N7. `SharedFrame.clear` has a loop with no bound of its own.**
- `SharedFrame.java:147`: `for (double tried = half; ; tried = Math.min(most, tried * STEP))` ends only when `tried >= most`.
- If `half` is 0 or NaN, `tried` never grows and the render thread hangs. Today `GameView.sharedTarget` (`GameView.java:555–579`) cannot give either for finite ship positions: `largest` is positive, and the all-destroyed case returns a positive value. I read this and did not test it.
- **Fix:** a cheap guard (`!(half > 0)` returns at once), or a count limit.

**N8. Status and in-place edits of `0090`.**
- The status line of `0090` (`:3`) reads "being written". `docs/adr/README.md:5` knows only "gäller" and "ersatt av".
- `e978efa` also added italic corrections inside the body (`0090:27`, `:172`) after the note was complete (`c562a15`). The README allows a change only to the status line, and puts corrections in the addendum.
- The addendum is there, so this is about form only.

**N9. Remaining clock limits in fast tests.**
- `ExtremeNumbersTest` now measures with `ThreadMXBean.getCurrentThreadCpuTime()` (`ExtremeNumbersTest.java:145–186`). That returns −1 on a JVM without thread processor time, and the 3 s limit then never binds, silently.
- Round 1's `archtest` rule, that a fast test calling `assertTimeout*` must be tagged `timed` or listed, is still not there.

**Unchanged from round 1 and still open:** N1, N2, N3, N8, N9 and N12 of round 1 (table above).

## Determinism, beyond what `archtest` checks

All of the following I checked by reading:
- **Added lines in `sim`, `format`, `ai`:** only `StrictMath` (I searched). No hashing collections, no clock, no `Random`, no threads, no non-final statics.
- **The new `private static final` arrays** (`BotsV2ToV3.FIELDS`/`SHIPPED`, `BotsV3ToV4`'s constants, `TuningV7ToV8.VALUES`) are never written. `archtest` cannot see whether an array inside a final field is changed.
- **Order:**
  - `TeamPlay.drop` walks `items` (a list in construction order).
  - `Mission.loseLoad` walks the step's events in order.
  - `Tethers.letGo` walks indices.
  - `Personalities` uses `getRecordComponents()` (declaration order) and the canonical constructor.
- **Sums:** the new team state (`stranded`, `dryFor`) and `mode.dryTime` are summed only in a team mode. A `GONE` pickup changes a mission's sum only when a ship that holds one is destroyed.
- **The `||` chain** at `World.java:502–504` calls `teamPlay.stillDry` (which has side effects) only when the race's and the Waves' rules say no. Only one of them can be on in a match, so this is deterministic. If a later mode combines them, the order will matter.
- **Test helpers on threads:**
  - `SoakTest` collects its W8 matches with `invokeAll` in task order (`SoakTest.java:369–373`).
  - `BotLadderTest`/`ClassBalanceTest` use ordered parallel streams over immutable inputs.
  - `GameBots.PERSONALITIES` is set once at class load and is an immutable record.
  - Nothing shared is written.

`0092` and `0090` say the reference sums did not move: `0xf4e9a937045e0a77`, `0x67babce9189b0f90`, and the lab's `0x3109249f7b185a09`. I did not run them.

## What I could not check

- I ran nothing in Gradle, as the brief asked. So I have not seen, at `8d1a7ce`:
  - that `quick` passes, or how long it takes;
  - that archtest's rules and planted faults still report;
  - `kravCheck`;
  - the reference sums;
  - that `ClassBalanceTest` fails and every other slow test passes, as `0092` says;
  - any render test or image.
- I did not repeat round 1's cross-build comparison against W7 (448 runs). The race's and the Waves' dry return changed on purpose in `e978efa` (`World.bringBackDry`), so that comparison would now differ wherever a racer or Waves player is brought back dry. `0090` shows the intended difference with two tests, and I read those tests, but I did not measure how often the case occurs in W7's shipped races.
- I did not reproduce any of `0092`'s bot measurements, and did not run `tools/hooks/test-hooks.sh`.
- Whether the cautious bots read as characters, whether a carrier's quick return after a dry return looks like a fault, and whether the default team is too easy are for the play test and the customer (`0090`, `0092`).
