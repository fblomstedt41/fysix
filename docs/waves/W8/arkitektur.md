# W8 gate: architecture review

Reviewer: `arkitekturvakt`, 2026-12-09. Tree: `a67ae68` (tip of `w8`), against W7's gate `ee4ac97`: `git diff ee4ac97..a67ae68`, 32 commits, 256 files. I read W8's section of `docs/genomforandeplan.md`, `docs/adr/0079` to `0087`, `docs/arkitektur/granssnitt.md` and `moduler.md`, and the earlier review of the A+B merge (`docs/waves/W8/arkitektur-merge.md`, at `b8846c2`). I checked the notes' claims against the code and did not take them on trust. The only file I wrote is this report.

Severity: **Obstacle** (Hinder) means the gate must not be passed. **Defect** (Brist) means it should be fixed in the wave. **Note** (Notering) means record it or fix it when convenient.

**Verdict: no obstacle. Two defects, both about documentation: the Javadoc of `Simulations.check(MatchSetup)` does not state the team modes' refusals (D1), and `granssnitt.md`, `moduler.md` and three Javadoc comments say things about parts C and E that are not so (D2). There are also thirteen notes.**

The main claim of the wave holds, and I checked it rather than read it. With W8's seven new simulation tuning names left out of the state sum, `a67ae68` gives W7's three reference sums exactly. On W7's shipped levels and missions it plays step for step as W7's build did, across 448 runs. The build change of `0087` weakens no rule and skips no test. `quick` runs 1,462 fast tests, and the commit hook still runs `quick`.

## What I ran, and what I did not

**Ran:**
- **`./gradlew quick`, once:** BUILD SUCCESSFUL in 3 min 45 s.
  - The load average was 55 to 75 at the time, because `check`, `labb` and `soak` were running in the `w8m` copy.
  - 61 of 98 tasks came from the build cache, including the `test` task of `testkit`, `kravtool`, `format`, `session`, `ai`, `sim`, `editor-core`, `desktop` and `client-gdx`. So those tests passed with these exact inputs, but not in my copy.
  - Executed in my copy: `lab:test` (17), `client-core:test` (527, side by side under that load), `archtest:test` (27) and `client-core:timedTest` (2).
  - Totals from the XML reports: 1,459 tests in `test` and 3 in `timedTest`, none skipped or failed.
  - `kravCheck`: 409 requirements, 251 done, 332 cited by tests.
  - I did not judge the 90 s limit: a time measured under that load says nothing.
- **Targeted, with a plant:** I left the seven names `jump.*`, `shieldPulse.*`, `mode.reach` and `collect.carry` out of the loop in `World.stateHash` (`World.java:946–951`). Then I ran `:sim:test --tests '*.DeterminismTest'`, `:ai:test --tests '*.MatchDeterminismTest'` and `:session:test --tests '*.ReplayTest'`. Results are in N1. I put the file back with `git checkout`.
- **A comparison across builds, outside Gradle and the repo:**
  - The sources of `format`, `sim` and `ai` at `ee4ac97` and at `a67ae68` (the latter with the same plant), compiled with `javac --release 21` into the scratchpad. Each build ran against its own `assets/`.
  - Details and results are in N1. The harness is not kept in the repo.
- **`tools/hooks/test-hooks.sh`** (temporary files in the scratchpad): 34 checks ok, 1 FAIL (N13).

**Not run:** `check`, `slowTest`, `renderTest`/`renderProbe`, `labb` and `soak` (the caller runs them in `w8m`). So I have not seen `TeamBalanceTest`, `ClassBalanceTest`, `PersonalityTest`'s seeded duels or any render test pass, and I have not looked at any image.

`git status` in my copy shows only this report.

## State of the earlier review's findings (`arkitektur-merge.md`, at `b8846c2`)

| Then | At `a67ae68` | How I know |
|---|---|---|
| **M1** `0083` cited but missing | **Fixed.** `0083` exists. Every ADR number cited in `.java`, `.md` and `.kts` files names an existing note: 86 numbers checked | listed and searched |
| **M2** `0080`/`0081` made untrue by the merge | **Fixed** by dated addenda to both (`0080:177–184`, `0081:183–191`) | read |
| **M3** the team balance measures a bot the game does not field | **Recorded, not measured** (`0083:98`, `0085:102`). Since part D the gap is wider (N5) | read |
| **M4** `MatchSetup`'s Javadoc on start points | **Fixed** (`MatchSetup.java:19–21`). The same kind of gap remains in `Simulations.check` (D1) | read |
| **N1** `granssnitt.md` rows malformed, and stale where types changed | **Half fixed.** The three rows have four cells now. The rows of the types themselves are still stale (D2) | read |
| **N2** the lab row | **Updated, with a wrong count** (D2) | `Lab.java:18–35` |
| **N3** the recording's parser | **Half fixed.** A team is read only from a team mode's word (`DuelRecording.java:336–338`). A mission's line wraps the check's refusal in a `ReplayException` (`:263–265`). A match line still does not (N4) | read |
| **N4** team-mode rules restated | **Open**, listed as open in `0083:118`. Now there is also a second hand copy of `RuleSet` (N3) | read |
| **N5** jump and tether, laser and a home flag | **Open**, listed as open in `0083:117`. No test uses `JUMP` or `SHIELD_PULSE` in a team mode | searched |
| **N6** `collect.carry` accepts a fraction | **Open** (`Tuning.java:383`, `TeamPlay.java:454, 761`) | read |
| **N7** tuning file order, duplicate migration tests | **Unchanged.** `camera.fightDistance` now also stands after the client's names | read |
| **N8** part B's events unused in the game | **Unchanged**, and `ShieldPulsed` joins them (N8) | searched |
| **N9** `DuelRecording.DATA` copies `GameData`'s lists | **Open**, now 18 paths (`DuelRecording.java:32–50`). The lists agree today | read both |

## State per module

| Module | State at `a67ae68` |
|---|---|
| `format` | **Migrations and samples: in order.** Level 8 (`LevelV7ToV8`): the five team lists, `motherShips`, a start point's `team`, a body's `atmosphere` and the five modes, each refused in a version 7 file. Ship 4 and 5 (`ShipV3ToV4`, `ShipV4ToV5`), weapon 4 (`WeaponV3ToV4`) and tuning 8 (`TuningV7ToV8`, eight names) are all listed in `Formats.java:52–90`.<br>**The old-version samples are byte for byte the files they stand for** (`git diff` of the two paths is empty for each): `data/v3/ships/fighter.json` and `data/v3/weapons/mine.json` against W7's shipped files, `data/v7/tuning.json` against W7's `tuning.json`, and `data/v4/ships/scout.json` against the shipped scout before part C (`fe83dda^`). `levels/v1`–`v7` are untouched.<br>**The four new formats** (ranking, standings, personalities, tournament) are version 1, with samples for the player's two files and all four in `NullsTest`. Version 1 needs no migration.<br>**W7's data is unchanged:** `tuning.json` only adds names, the 109 old values stand, and the fighter only adds the masses of two pieces of equipment.<br>Stale Javadoc: D2. |
| `sim` | **Deterministic, as far as reading and running show.** New code: `TeamPlay`, `MotherShips`, `Abilities`, `Combat` (spread, homing, beam), `Mission` for one to four players, and `Bodies`' air with its lazily made table.<br>- Indexed arrays only. No collection whose order depends on hashing, no `Math`, no clock, no new static state. Only read-only `static final` tables (searched).<br>- In a mission's sum, each player's lap and sling are added in slot order, and the holder of a pickup only with two players or more (`Mission.java:1766–1844`).<br>- The lazy escape-speed table is per `Bodies` instance and made from the body alone, so it does not matter when it is made.<br>- Shown at the wave's tip, not only claimed: N1. Contract gap: D1. |
| `ai` | **Bots only leave controls.** `RivalBot` learns from events and changes only its own `PlayerInput` (`RivalBot.java:54–90`). `Personalities` copies the bots' records by their components, which reflection returns in declaration order, and uses `StrictMath.pow`. `TeamTasks` is static with no state.<br>No production code calls either `Bots.duel` overload any more: the game uses `Bots.rival` (`GameMatch.java:203`). Both remain as measuring tools for tests (N5). New numbers in code: N10. |
| `session` | **No production change in W8.** The setup line of a recording, now with class, team and up to four mission players, is parsed in `client-core`'s `DuelRecording`. Its partial fix: N4. |
| `client-core` | **No module boundary crossed**: no other module's `internal` is used from `src/main` (searched).<br>- The new presentation logic (`MotherMarks`, `TeamMarks`, `AutoZoom.largeShips`, display lines, radar) reads `WorldView`. It belongs here.<br>- Ranking and tournament (`Ranking`, `Tournament`, `TournamentMenu`) take their numbers from `data/standings.json`, and the Elo uses `StrictMath` (`Ranking.java:165–168`).<br>- No new `Command` is sent to the simulation (searched the diff).<br>- Restated rules: N3. |
| `editor-core` | **Archtest's six rules hold** (archtest ran in my `quick`). New: the team object kinds, `MOTHER_SHIP`, a body's air, and the check of a team mode with a time limit. That check copies `RuleSet` by hand (N3). |
| `client-gdx`, `desktop` | **`client-gdx/src/main` is unchanged since W7** (`git diff ee4ac97..a67ae68 -- client-gdx/src/main` is empty). So no game rule of W8 (team scores, mother ship, zoom, air, ranking) is there.<br>`desktop` gains `HomeDirectory.delete` (`HomeDirectory.java:79–90`): `deleteIfExists` and a log line. |
| `lab` | **Sixteen scenes**, three new. `Lab.runAll` runs them on the common pool, then the step-time scene alone (`Lab.java:50–66`). Each scene makes its own world, the shared `TuningSet` is an immutable record, and `lab` has no static state (searched), so this is safe. |
| `archtest` | **Rules unchanged in W8.** `ArchitectureTest` is `@Execution(SAME_THREAD)`. 27 tests pass, the planted faults among them. |
| **Build (`0087`)** | **Weakens nothing** (see "The build change" below). |

## The build change of `0087` (`4e73f61`, `001d653`)

**Checked:**
- **Nothing is skipped.** `test` now excludes `timed` (`fysix.java-base.gradle.kts:42`), and the new `timedTest` includes exactly that tag (`:59–65`). `quick` depends on every module's `timedTest` (`build.gradle.kts:76–80`), and `timedTest` runs after every module's `test` (`:84–89`).
- **No test was dropped.** `001d653` changed test files only by annotations: three `@Tag("timed")`, one `@Isolated`, one `@Execution`, and the read-once cache in `BotWorlds`.
- **The counts add up.** 1,459 + 3 at `a67ae68` is `0087`'s 1,458 + 3 plus `ProbeLevelsTest`'s one test from `a67ae68`.
- **`failOnNoDiscoveredTests = false`** is from before W8.
- **No rule was weakened.** `ArchitectureRules` is unchanged. `SAME_THREAD` only orders the class's tests.
- **The hook still runs `quick`.** `tools/hooks/pre-commit:33` is unchanged since W0, and so is `pre-push` (`check`).
- **Shared state between threads:**
  - Searched every test and production source for:
    - non-final statics;
    - `static final` collections that are mutated;
    - `System.setProperty`, `Locale.setDefault`, `setOut`/`setErr`, JUL handlers, `@TestInstance`, `@TestMethodOrder`, `@Nested`;
    - `junit-platform.properties`;
    - file writes outside `@TempDir`.
  - Found:
    - the two `@BeforeAll` statics, set once and then only read (`ArchitectureTest`, `LabTest`);
    - read-only tables filled in `static` blocks (`TransformTest.ROLES`, `InputMapper.MENU_KEYS`);
    - `BotWorlds.READ`, a `ConcurrentHashMap` of immutable records filled with `computeIfAbsent`;
    - `MissionRun.Shipped`, a class-initialisation holder;
    - `ExtremeNumbersTest.PLAYS`, an `AtomicIntegerArray` in a class of one test;
    - `HomeDirectoryTest`'s `user.home`, now `@Isolated`;
    - file writes only in tests tagged `slow`, `perf` or `soak`, and in the `RenderProbe` and `SmokeRun` programs;
    - `desktop`'s `Window.java:8–9` statics, which are from before W8 and not in a test path.
  - Nothing a test depends on is shared and changed.
- **Timing:** only the three `timed` tests assert a limit a player would notice. Three untagged tests keep hang guards: N11.

**Not checked:** `0087`'s times (66 and 69 s, 89 and 92 s). I could not measure them under this load.

## Findings

### Obstacle

None.

### Defect

**D1. `Simulations.check(MatchSetup)` does not state what it refuses in the team modes.**
- **What:** The Javadoc (`sim/src/main/java/net/force2dev/fysix2/sim/api/Simulations.java:58–87`) lists every refusal of the duel, the race, the Waves, the computer ships, the mother ships and the mission. It does not list the team modes' refusals, which `LevelRules.teamMode` makes (`LevelRules.java:183–252`):
  - a team mode without a time limit;
  - fewer than 2 or more than 16 players, or 8 in Samlarkamp and Håll zonen;
  - Erövra flaggan or Boll not played by teams 0 and 1;
  - too few start points for each team;
  - a player in Samlarkamp with no base of its team nor of every team;
  - a limit of points in any other mode.
- **Why it matters:**
  - `granssnitt.md:3` names the Javadoc as the source of truth, and `Simulations` is frozen since W1.
  - W8's freeze note will freeze this contract, as `0079` froze its mission part. The network layer of W10 will build setups from it.
  - Part of it is spread over `MatchSetup`'s constants (`MatchSetup.java:84–113`), but "needs a time limit" and "start points for each team" are stated nowhere in `sim.api`.
  - This is the same kind of gap as M4 of the merge review, and as round 3's D7 in W7.
- **Fix:** One sentence in `check`'s Javadoc listing the six refusals, citing `0081`.

**D2. The architecture documents and three Javadoc comments say what the code does not do, mostly about parts C (mother ship) and E (atmosphere).**
- **False:**
  - `docs/arkitektur/granssnitt.md:17` says tuning 8 is "one version of 116 names". `assets/data/tuning.json` has 117: `camera.fightDistance` (`0084`) is the eighth name of version 8 (`TuningV7ToV8.java:20–31`).
  - `granssnitt.md:22` says a value given as `null` is refused "utom i de fyra fält som får vara tomma". There are nine: `JsonCodec.java:160–169` adds `BodyDef.atmosphere`, `WeaponDef.spread`, `homing`, `beam` and `ShipDef.mother`.
  - `docs/arkitektur/moduler.md:33` says "Femton scener". `Lab.java:18–35` has sixteen, and the row itself lists sixteen, `stegtid` included. Part E's merge message says "the lab counts its sixteen scenes".
- **Missing:**
  - `moduler.md:25` (`format`): the ship format stops at version 4. There is no `MotherDef`, `PartDef`, `MotherShipDef` or `AtmosphereDef`, and tuning 8 lacks `camera.fightDistance`. The row cites neither `0084` nor `0086`.
  - `moduler.md:30` (`editor-core`): nothing of W8. It lacks the five team object kinds, `MOTHER_SHIP`, the air fields and `EditorDefaults.atmosphere()`, and the check of a team mode.
  - `moduler.md:29` (`client-core`): nothing of the mother ship: `MotherMarks`, `AutoZoom`'s framing with `camera.fightDistance`, the display lines, the radar mark, and the tool Moderskepp.
  - `granssnitt.md:8` (`Simulations`), `:13` (`WorldView`, status still "tillägg i W5, W6 och W7"), `:15` (`LevelDef`, status still "version 7 under W7") and `:52` (`ReplayHeader`): W8's changes are only in the separate rows 34–41 and 56 (N1 of the merge review, not taken further).
  - `FormatVersion.java:14–24` (`LEVEL`): lists the team objects and the mother ships, but not the atmosphere (`0086`).
  - `FormatVersion.java:28–35` (`TUNING`): lists `0080` and `0081`, but not `camera.fightDistance` (`0084`).
  - `JsonCodec.java:153–158`: names six of the nine fields that may be null.
- **Why it matters:**
  - The gate freezes against `granssnitt.md`, and `CLAUDE.md`'s table asks both documents to follow every api, format and responsibility change in the same commit.
  - Parts C and E changed `format.api`, `editorcore.api` and `client-core` without bringing `moduler.md` along. The A+B and D merges did bring it along.
- **Fix:**
  - Correct the three false numbers.
  - Give the `format`, `editor-core` and `client-core` rows of `moduler.md` their part C and E entries.
  - Fold W8's rows of `granssnitt.md` into the rows of the types they change, or make each old row's status point to them.
  - Complete the three Javadoc comments.
- **Build rule:** Counts in prose are what went wrong three times here. Drop them from the documents (say "the names of `Tuning.NAMES`", "the fields of `JsonCodec.MAY_BE_NULL`", "the scenes of `Lab.scenes()`"). A count that stays should be checked by a test that reads the document.

### Notes

**N1. "The W7 values hold when W8's state is left out" is stated in the notes and shown only by a manual plant. I repeated the plant and extended it. It holds, but nothing in the repo shows it.**
- **The claim:**
  - `0080:51` and `0083:71–79` say that with W8's tuning names left out of `World.stateHash` the three reference sums are W7's.
  - `0083` did this by "a change made for the check and put back" at the merge. `0084` and `0086` argue it from the code ("nothing is summed on a level without one").
  - No test holds W7's values. `DeterminismTest.java:106` and `MatchDeterminismTest.java:39` hold W8's, and `flight.replay:127` was re-recorded (`866fa1b`).
- **What I saw at `a67ae68`, with the seven names left out:**
  - `DeterminismTest` gave `e647ccfbd394ee05`, `MatchDeterminismTest` gave `9623fde489aaff52`, and `flight.replay` played back to `d1114fd9596a463d`.
  - These are exactly W7's three values (`0083:75–77`). So parts C, D and E kept the A+B result.
- **Beyond the three sums:**
  - I compiled W7's `format`, `sim` and `ai` (at `ee4ac97`) and W8's (at `a67ae68`, with the plant), and ran each against its own `assets/`.
  - Cases: every one of W7's 23 shipped levels in each of duel, race, race-first and Waves that it names, under Modern and Klassisk; and each of W7's 11 missions at easy and hard. That is 56 cases × 4 seeds × 3 minutes (21,600 steps), with the state sum compared every 10 s.
  - **Run A:** the players on seeded random controls (fire, second weapon, afterburner and tether bits included), computer slots idle.
  - **Run B:** as A, but slot 1 flown by W7's cannon-only `Bots.duel` in duels and the racing bot in races, and every computer slot flown by `Bots.computer` at the mission's difficulty.
  - **All 448 runs gave the same sums on both builds at every point.**
  - What happened in run B: 87,931 shots, 1,108 ships destroyed, 1,246 come-backs, 167 matches over, 688 gates, 340 mission events fired, 66 goals changed, 28 objects put back, 27 tethers released and 1,948 turret shots. Samlaren, whose level gained three start points in `0086`, is among them.
  - So I found **no W7 behaviour changed** in the modes and missions W7 froze. That includes the one-player mission after `Mission`'s rewrite for four players, and the computer pilots after `DuelBot` and `Orders` changed.
- **Limits:**
  - I passed W7's four weapons and four computer classes in both builds, not the eight and five the W8 game passes.
  - The game's setup and its seat bots were not compared. They changed on purpose (`0080`, `0082`).
  - The compiler was plain `javac`, not Error Prone, which does not change behaviour.
- **Build rule:**
  - Make the previous gate's values a test, not a claim. Add a package-private `World.stateHash(Predicate<String> summedName)`, and a second assertion in `DeterminismTest` and `MatchDeterminismTest` that the sum without the names added since the last gate equals that gate's value.
  - Keep the cross-build comparison as a gate task (`tools/` or `./gradlew crossGate -Pbase=<tag>`) that builds the base tag's `format`/`sim`/`ai` and compares sums over the base's shipped levels and missions. That is what showed the 448 runs here.

**N2. Probe files that only the render probe reads (question 5).**
- **What `ProbeLevelsTest` (`a67ae68`) does:** it reads every probe level with `Formats.readLevel`. So a probe level the format refuses now fails at the commit.
- **Two gaps remain:**
  - **Playability.** `RenderProbe` plays each probe level by putting it in place of a shipped level and opening the game (`RenderProbe.java:1183`, and alike for `atmosphere`, `classes`, `markers`, `objects`, `enemies`, `tether`). Opening the game runs `GameData`'s check of every level under every class, rule set and mode. A probe level that reads but that check refuses still fails only in `renderProbe`, that is in `check`, at the gate. Examples: a mother ship whose class or turret weapon changed, or a start point too steep for the bomber.
  - **The probe's own data.** `ProbeLevelsTest` skips `data/` (`ProbeLevelsTest.java:46`). `probe/data/tuning.json`, `probe/data/ships/fighter.json` and their `probe-start` twins are version 1 files, read only by `RenderProbe` through the flight lab (`RenderProbe.java:316–330`). Three are byte for byte `format`'s `data/v1` samples. `probe/data/tuning.json` differs only in `camera.zoom` (2.0 against 1.0). So the migrations they need are run by the fast tests on files of the same shape, and the risk is small.
- **Nothing else I found is read only by a slow or render task:**
  - The `slow`, `perf` and `soak` tests read the shipped `assets/`, which the fast tests read too.
  - `tools/playtest/framsteg-alla-oppna.json` is read by `SetupFitTest` (fast).
  - The `testkit` files are read by fast tests.
  - The reference images are render-only by design.
- **Build rule:** Extend `ProbeLevelsTest` to open `GameData` with each substitution `RenderProbe` makes, or to run `Simulations.check` for each probe level in each mode it names with the shipped data. Also read `probe*/data/*` with the format's readers.

**N3. Rules restated outside the simulation, and two hand copies of `RuleSet` (merge review N4, still open).**
- **Copies of `RuleSet`'s 18 components:**
  - `GameMatch.timed` (`client-core/.../GameMatch.java:329`), used by `GameMatch`, `GameData`'s check (`GameData.java:404`) and `DuelRecording`'s playback (`DuelRecording.java:355`).
  - New since that review: `editorcore.internal.Checks.timed` (`editor-core/.../Checks.java:321–342`).
  - The project keeps every old constructor of a record when a field is added (`MatchSetup`, `ShipStatus`, `BodyState`, `LevelDef` in this wave). So a new `RuleSet` field (FX_R06.12 would add one, `0086:61`) would compile against a kept constructor and be dropped silently in every team match, the game's check, the playback and the editor's check.
- **The player counts "8 in Samlarkamp and Håll zonen, else 16" are stated three times:**
  - `LevelRules.java:198–202`, using `LevelChecks.MAX_TEAMS`, which means team numbers, as the count of players;
  - `DuelSetup.java:111–119`;
  - `TeamLevelsTest.java:45`.
  - The test's own copy cannot catch the setup drifting from the simulation.
- **Build rule:**
  - Add `RuleSet.withTimeLimit(double)` in `format.api` and use it in both places.
  - Let `sim.api` answer the counts (`MatchSetup.mostPlayers(mode)`, `twoTeamsOnly(mode)`).
  - Add a `client-core` test that walks the counts and team choices `DuelSetup` itself offers in each team mode and requires `Simulations.check` to accept them.

**N4. A damaged match line can still escape playback as an `IllegalArgumentException` (merge review N3, half fixed).**
- `DuelRecording.java:298–304` accepts a slashed word for a mode that is not a team mode (`duel/3/120`). The limit 3 then reaches `Simulations.create` (`:361`) outside any `try`, and its refusal ("a limit of points is for the team modes") escapes, against `play`'s contract (`:289–290`). So does a team line whose teams the check refuses.
- The mission path already checks first and wraps (`:262–265`). No production code calls `play` today (searched: tests only).
- **Fix:** Refuse a slashed word unless the mode is a team mode, and call `Simulations.check` before `create`, as the mission path does.

**N5. The wave's balance proofs measure bots the game no longer fields (merge review M3, recorded).**
- `TeamBalanceTest` flies the cannon-only `Bots.duel`, and `ClassBalanceTest` the neutral kit `Bots.duel`.
- The game flies `Bots.rival` with personalities in every seat and free place (`GameMatch.java:203`, `0085:52–66`). No production code calls either `Bots.duel` overload any more: both are measuring tools that live in `ai.api` (FX_R18.11, borderline).
- The notes say so (`0083:98`, `0085:102`): a fair level is expected because the levels are mirrored, but it is not measured for the bots the game fields.
- Whether the measure stands is the customer's question, not mine. The table is fair to ±5 points for the instrument it uses.

**N6. Jump and tether, laser and a home flag: still undecided and untested (merge review N5, open since `0083:117`).**
- `Abilities.jump` (`Abilities.java:147`) moves the ship up to `jump.distance` with no regard to a tether.
- The beam stops at the first loose object, a home flag or crystal included.
- No test uses `JUMP` or `SHIELD_PULSE` in a team mode (searched).
- For the human check of the wave.

**N7. `collect.carry` still accepts a fraction (merge review N6, open since `0083:118`).**
- `Tuning.problem` refuses only 0 (`Tuning.java:376–383`).
- With 2.5, a ship takes three crystals (`TeamPlay.java:454`), while `TeamStatus.carry` and the display say 2 (`:761`).
- **Build rule:** Refuse a value that is not whole, with a planted fault.

**N8. Events with no consumer in the game (merge review N8).** `ObjectTaken`, `ObjectDropped`, `FlagReturned`, `Scored` and now `ShieldPulsed` are used by tests only. `GameView` handles `Beamed` and `Jumped` (`GameView.java:309`, `:318`). Whether a capture, a goal or a pulse should be heard or seen is for the human check.

**N9. `DuelRecording.DATA` still copies `GameData`'s lists by hand (merge review N9).**
- 18 paths at `DuelRecording.java:32–50`, against `GameData.java:91–116`. They agree today; the mother ship's file was added in both by hand.
- **Build rule:** a test that `DATA` contains every path `GameData` reads under `data/ships/` and `data/weapons/`.

**N10. New numbers in code that tune play.**
- `TeamTasks.java:144` (`DEFENDED_TEAM = 3`), `:409` (`TETHER_SHARE = 0.7`), `:412` (`GUARD_SHARE = 0.3`) and `:454` (`HOOK_SHARE = 0.97`) decide how the bots play the team modes.
- `MotherShips.java:60` (`DOOR_GAP = 4`, e) decides where a fighter is launched.
- `CLAUDE.md` asks for tuning values in data files. The bots' values live in `data/bots.json` (version 2), and `0080:86` says W8 added no value to it, which is true of `DuelBot` but not of `TeamTasks`.
- Moving them means bots format 3 with a migration. Record them, or move them when the format is next opened.

**N11. Three fast tests keep a wall-clock limit while running side by side.**
- `ExtremeNumbersTest.java:52` (3 s per case, `assertTimeoutPreemptively`), `LevelRulesTest.java:341` (the zigzag wall's guard) and `GameViewTest.java:384` (20 s).
- `0087:83` decided they guard against a hang with wide margins: about 30 times for `ExtremeNumbersTest`, by its own measure.
- In my run `editor-core:test` came from the cache, so I did not see `ExtremeNumbersTest` under a load of 75.
- **Build rule:** a source rule in `archtest` that a fast test calling `assertTimeout*` is tagged `timed` or named in a short list of hang guards. Plant one untagged call.

**N12. Parts C and E have no merge note.**
- A+B got `0083` and D got `0085`. Parts C and E were merged with only their commit messages (`53392ea`, `32173c5`).
- Where they meet is consistent by construction: a mother ship's parts are anchored and so not slowed by air, and the ship holds its course by its engine; several mission players take the first slots and the fighters the fifth part.
- But it is written nowhere. One fault of the meeting (a probe level of part E without part C's `motherShips`) was found only by the render probe and fixed in `a67ae68`. `0084` and `0086` have no addendum, and their counts (labs of 76 and 72 requirements, images) are each part's alone.
- An addendum to `0086`, or a short note, would close this and carry D2's corrections.

**N13. `tools/hooks/test-hooks.sh` reports one FAIL in this setup.**
- "core.hooksPath is not tools/hooks". The main checkout's `.git/config` holds the absolute path to its own `tools/hooks`, where `tools/hooks/install.sh:5` writes the relative `tools/hooks`.
- The hooks run, and every other check passed (34 of 35). But a commit in a worktree runs the main checkout's copy of the hooks, not the branch's.
- The hooks have not changed since W0, so nothing differs today. This is the machine's configuration, not the repo's.

**Small, unchanged since the merge review:** `mode.reach`, `collect.carry` and `camera.fightDistance` stand after the client's names in `tuning.json`. `TeamFormatTest` and `ShipsAndWeaponsFormatTest` each assert the whole 7→8 migration. `desktop`'s `DesktopLauncherTest` imports `clientcore.internal`; that is a test, it is from W7 (`6bcdac4`), and archtest checks production only.

## Checked and found in order (no finding)

- **Each api or format change of W8 has a note and a `granssnitt.md` row.**
  - Every non-merge commit that touched `/api/`, a migration, `JsonCodec`, `DataChecks`, `StandingsChecks` or `DuelRecording` carried a file under `docs/adr/`.
  - The rows exist for every new type: rows 18–19, 26–29, 33–41, 43, 56 and 65.
- **The new api additions are additions as `granssnitt.md:75` counts them.** Old constructors are kept: `MatchSetup`'s ten arguments, `ShipStatus`'s eighteen, `BodyState`'s ten, `LevelDef`'s 32 and 37, `SpawnDef`'s three, and the weapon and ship format constructors. `HomeFiles.delete` is an abstract fifth method on an interface `0079` froze at four. That counts as an addition, and it is recorded (`0082`, `granssnitt.md:65`).
- **What `0079` froze is kept:**
  - W7's `sim.api` shapes (`MissionStatus`'s components, `GoalStatus`, `DoorState`, `TetherState`, `Pilot.forMission`, `MatchSetup.mission(…, Pilot, …)`) are unchanged, apart from Javadoc.
  - The slot order's fifth part is `0084`'s.
  - The mission's line with a slot word per player is `0086`'s, as `0079` foresaw.
  - The data checksum's wider list is recorded in `0080` and `0084`.
  - W7's shipped mission levels changed only by the version 8 re-save; I diffed all ten, and only version, empty lists, `team: -1`, `atmosphere: null` and commas changed. Kristallringen also gained start points (`0086`).
- **Bots, particles and client change the simulation only through `TickInput`.** Rivals receive events within each step (`Match.java:169–200`), and no new `Command` is sent.
- **Javadoc of the new public types is readable on its own:** I read `TeamStatus`, `Rival`, `MotherShipState`'s header and `MatchSetup`'s team modes. D1 is the gap I found.
- **The dependency table and module kinds are unchanged:** no module's `build.gradle.kts` dependencies changed in W8.

## For the human check

I cannot judge:
- whether a jump that snaps a tether in Boll, or a home flag that stops a laser, feels like a rule or a bug (N6);
- whether captures, goals and shield pulses need a sound or a flash (N8);
- whether bots with personalities keep the team modes fair, which no test measures (N5).
