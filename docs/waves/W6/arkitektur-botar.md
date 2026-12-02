# W6 architecture review: the duel bot and its levels

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Scope: commit `4e3f5b1` ("feat(ai): bots choose by priority and fly at three levels") in the worktree `agent-aa69b2661a9fc9b1f`. Decision note: `docs/adr/0063-bots-with-priorities-and-three-levels.md`. This report is the only file I wrote.

Severities: **Hinder** (the gate may not be passed), **Brist** (to be fixed in this wave), **Notering** (a note).

## Verdict

No Hinder found in the code. `ai` stays deterministic and keeps to `api` and `internal`. The new `sim.api` query is a read-only addition. The ADR matches the code on every point I compared, with two inaccurate Javadoc sentences. There are three Brister:

1. **B1. No artifact shows the ladder passing on this commit, and the last recorded run failed.** That run was 5.5 minutes before the commit. FX_R12.03 and FX_R12.04 are `klar` partly on that test. If `:ai:slowTest` fails in the `check` now running, this becomes a Hinder.
2. **B2. A `null` text in `bots.json` crashes the reader.** `"aim": null` makes `Formats.readBots` throw a bare `NullPointerException`, not a `FormatException` that names the file and the field (FX_R19.05).
3. **B3. `moduler.md` was not updated for the new format.** The `format` row does not list `BotsDef` or the bots' data.

## What I checked, and how

**Gradle not run.** The caller asked me not to run it, because a soak run and `check` are running in this worktree. So I did not run `./gradlew quick` myself. Everything about rules in the build comes from reading the build files and the commit's diff.

Checked myself (read, run or seen):

- **Read in full:**
  - the commit's diff (`git show 4e3f5b1`);
  - ADR 0063;
  - `DuelBot.java`, `Walls.java`, `Bots.java`, `BotsDef.java` and `DataChecks.bots`;
  - the diffs to `Formats`, `FormatVersion`, `WorldView`, `World`, `GameData`, `DuelSetup`, `GameMatch` and `DuelRecording` (the last read in full);
  - `fysix.java-base.gradle.kts`, `assets/data/bots.json`, and `BotLadderTest`, `BotWorlds` and `BotsFormatTest`;
  - the diffs to `GameSessionTest`, `SoakTest` and `MatchDeterminismTest`;
  - the `granssnitt.md` and `moduler.md` diffs and both files as they stand.
- **Read for context:**
  - `JsonCodec` (the reader's strictness flags);
  - `Replay.requireMatches` and `Playback.run`;
  - `Prediction.path`, `Edges.walls`, `Pads.walls`, `LevelDef` and `PadDef`;
  - `ArchitectureTest` (which modules count as deterministic) and `ArchitectureRules`;
  - the `allowedModuleDependencies` table in the root `build.gradle.kts`, and `ai/build.gradle.kts`, `sim/build.gradle.kts` and `desktop/build.gradle.kts:19` (the build string);
  - ADRs 0008, 0034 (what counts as an addition), 0050, 0055 (what was frozen at W4) and 0060 (the earlier setup-line field).
- **Ran the committed format reader on bad input.**
  - I copied `format/build/classes/java/main` to the scratchpad and ran the class files with Jackson 2.23.0 from the Gradle cache. They were compiled at 01:38:00, after the last edit of `DataChecks.java` (01:33:52) and `BotsDef.java` (01:37:57), and `git status` is clean. So they are the committed code.
  - Each probe changed the shipped `bots.json` in one place. The results are under B2, N1 and N2.
- **Read the build outputs already in the worktree:** `ai/build/test-results/slowTest/TEST-…BotLadderTest.xml`, `ai/build/bots/stege.md`, and the modification times of the sources and class files. The results are under B1.
- **Grepped:**
  - every import in `ai/src/main`;
  - every use of `DuelBot` and `doing()`;
  - every `@Tag("slow")`;
  - every consumer of the recording's setup line;
  - leftover references to `SimpleBot` or `Bots.simple` outside history documents.

Assumed, not checked:

- That the commit hook's `quick` passed at 01:55. `ai/build/test-results/test/*.xml` are from 01:55; I did not open them all.
- That the `sim` reference sums are unchanged because the simulation is unchanged. The commit does not touch them, and it passed the hook.

## State per module

| Module | State after `4e3f5b1` |
|---|---|
| `format` | **New file format.** `BotsDef` (version 1, `FormatVersion.BOTS`), with no migrations, which is right for a first version. It has a reader (`Formats.readBots`) and checks (`DataChecks.bots`). It is read through `JsonCodec`, so unknown, missing, duplicated and wrong-kind fields, trailing tokens and newer versions are refused as for every other file. The checks cover ranges, at least three levels, unique ids, and an aim among `straight`, `local` and `path`. `BotsFormatTest` plants 17 bad files. **Holes:** a `null` text crashes the reader (B2); a `null` in a list is refused in the library's words (N1); there are no upper bounds (N2). |
| `sim` | **One read-only query added:** `WorldView.pads()` returns `level.pads()`. That list is `List.copyOf`, and `PadDef` is a record that copies its `services` too, so a bot cannot change the simulation through it (FX_R12.01). ADR 0034 counts new queries as additions, so the interface frozen at W4 (`0055`) may take it. It has Javadoc. Nothing else in `sim` changed. |
| `ai` | **Packages:** only `api` (`Bot`, `Bots`) and `internal` (`DuelBot`, `RacingBot`, `Walls`). **Imports:** only `sim.api`, `format.api` and `java.util.{List, ArrayList, SplittableRandom}`. **Determinism:** `StrictMath` throughout; `SplittableRandom(seed)`; loops over the view by index; ties go to the lowest index (strict `<` in `nearestEnemy` and `nearestPad`). Static fields are four `static final` primitives, and there are no threads. `archtest` counts `ai` among `DETERMINISTIC_MODULES` (`ArchitectureTest.java:36`). **Bot state:** the bot keeps per-life state (plan, pad, hold place, orbit, learned tank). It is reset on death, and the bot thinks again when the tick goes backward. |
| `session` | Unchanged. The setup line is the client's own text, which `session` does not read (`0050`). |
| `client-core` | **Changes:** `GameData` reads `data/bots.json` and refuses a file without `easy`, `medium` and `hard`. `DuelSetup` cycles the three levels on a bot seat. `GameMatch` seats `Bots.duel(…, slot)` in a duel and `Bots.racer()` in a race. `DuelRecording` writes a fourth field per slot and reads lines with or without it. **Concerns:** see N3 (old recordings) and N8 (how the race is told from the duel). |
| `client-gdx`, `desktop` | Not touched by the commit. No game logic moved there. |
| Build | **Only one build file changed:** `build-logic/…/fysix.java-base.gradle.kts`. It adds `slow` to the tags `test` leaves out, and a `slowTest` task that `check` depends on, as ADR 0008 foresaw. **Nothing weakened:** `archtest`, `ArchitectureRules`, `tools/hooks/` and the root dependency table are unchanged. **No new dependency:** `ai` still declares only `api(project(":sim"))`, and it reaches `format` through `sim`'s `api` dependency, as it did before (`Walls` already used `WallDef`). |
| Docs | **Up to date:** ADR 0063 is there; the `granssnitt.md` rows for `WorldView`, `BotsDef`, `FormatVersion`, `Bot`/`Bots` and `ReplayHeader` are updated; the `ai` row in `moduler.md` is updated; `material.md` lists `data/bots.json`. **Not updated:** the `format` row in `moduler.md` (B3). |

### ADR 0063 against the code

The code matches the ADR on each of these points:

- **The priority order:** crash, then shots (only below `dodgeBelow` of the shield), then service, then attack, then patrol (`DuelBot.java:195-215`).
- **How far ahead it looks:** `lookAhead`, plus the reaction time, plus the time to stop (`:228-233`).
- **What counts as danger:**
  - bodies the path ends on;
  - walls and the edge within `margin` beyond the ship's radius;
  - ships within `contactGap`;
  - a collision within `dodgeTime` (`:236-308`).
- **Dodging:** across the line of the shot that comes soonest, never toward a wall or the edge (`:346-407`).
- **Service** (`:431-496`):
  - triggered by `refuelBelow` and `repairBelow`;
  - the nearest pad of the bot's team or of every team;
  - a detour round walls;
  - a descent with the engine off at the end;
  - waits until `serviceUntil`;
  - gives up after `serviceGiveUp`, once per life.
- **Attack:**
  - closes in until within `closeIn` of the range;
  - goes round a wall that hides the target;
  - climbs to the `standoff` height over a landed target (`:529-572`).
- **Patrol:** an orbit when a body pulls harder than `orbitPull`, otherwise a hover (`:828-870`).
- **Firing:** checked every step against protection; range and wall checked when the bot thinks (`:156-168`, `:185-189`).
- **The levels table** equals `bots.json`: 0.3, 0.15 and 0.05 s; 0.045, 0.025 and 0 rad; eagerness 0.5, 0.75 and 1; aims `straight`, `local` and `path`.
- **The menu:** the seat cycles guest, profiles, three bot levels, no one. A race shows `bot`. Each bot's seed is its slot (`GameMatch.java:86-97`).
- **The recording:**
  - the setup line looks like the ADR's example;
  - `bots.json` is not among the checksums (`DuelRecording.DATA` is unchanged);
  - the game checks the three levels when it starts (`GameData.java:105-113`).
- **The ladder:**
  - 6 pairings × 40 matches = 240;
  - the 7.5 % limit is `MOST_CRASHES`;
  - the soak takes each slot's level in turn from the match number.

Only two Javadoc sentences differ from the ADR and the code (N4).

### Nothing added in advance

- Every one of the 26 fields of `BotsDef.Behaviour` is read by `DuelBot`.
- `BotsDef.AIMS`, the three `AIM_*` constants, `BotsDef.level`, `FormatVersion.BOTS`, `DuelRecording.PERSON` and `RACER`, `Walls.clearLine` and both `skip` overloads, the three text keys, `SoakTest.limited(r, limit)` and `slowTest` all have users.
- `slowTest` has one test today, `BotLadderTest`.
- No writer was added for `BotsDef`, which nothing needs.
- The only member used by nothing but tests is `DuelBot.doing()` (N7).

## Findings

### B1. No artifact shows the ladder passing on this commit, and the last recorded run failed (Brist; a Hinder if `check` fails)

**What.**
- **The last recorded result:** the only `slowTest` result in the worktree is `ai/build/test-results/slowTest/TEST-net.force2dev.fysix2.ai.BotLadderTest.xml`. It started at `2026-12-02T00:50:32Z` (01:50:32 local time) and ran for 34.6 s. It has one failure: `aHarderBotBeatsAnEasierOneInMoreThanHalfTheMatchesAtEachStep` failed with "medium won 15 of 40 against easy".
- **Its report:** `ai/build/bots/stege.md`, written at 01:51, gives:
  - medium against easy: 15 to 18;
  - hard against medium: 13 to 18;
  - hard against easy: 14 to 16.
- **What the ADR says instead:** its "first measurement" is 38 of 40, 36 of 40 and 40 of 40, and its run time is about 75 s.

**When the files changed.**
- `DuelBot.java` was last written at 01:50:29.
- The slow run then went from 01:50:32 to about 01:51:07.
- `Bots.java` was written at 01:51:07.
- The `ai` classes were recompiled at 01:51:43.
- The `test` results are from 01:55, and the commit is from 01:56:03.
- No later `slowTest` result exists.

**What the timing suggests.**
- **A planted fault, most likely:** every pairing came out about even, and the run took half the ADR's time. That fits every bot flying as easy, which is what a "see it fail" check would do, for example a temporary edit in `Bots.java` that was then undone.
- **Not shown either way:** I cannot tell which code produced the run. Nothing in the worktree shows that the committed code passes the ladder. Nothing traces the ADR's numbers to a run.

**Why it matters.**
- `BotLadderTest` is the only automatic proof of "a harder bot beats an easier one" (FX_R12.04, now `klar`). It is also part of the proof of the crash share (FX_R12.03, now `klar`).
- The commit hook runs `quick`, which leaves `slow` out by design. So the hook never ran this proof on the commit.
- CLAUDE.md rule 1: nothing is done without proof.

**What to do.**
- **First:** look at the result of `:ai:slowTest` in the `check` now running.
  - If it passes, put its `stege.md` numbers in ADR 0063, so that the ADR cites a run of the committed code.
  - If it fails, it is a Hinder, and FX_R12.03 and FX_R12.04 go back to `pågår`.
- **Build rule (proposal):**
  - `kravCheck` already reads the tests. It could also read `build/test-results/slowTest/*.xml`.
  - It should refuse `klar` for a requirement whose test tagged `slow` has no passing result newer than the test's module sources.
  - At the least, `kravGenerate` should mark slow tests and render tests in `matris.md`, so that a reviewer sees which `klar` rows rest on tests the hook does not run.

### B2. A `null` text in `bots.json` crashes the reader instead of naming the field (Brist)

**What.** With `"aim" : null` in the hard level, `Formats.readBots` throws a bare `java.lang.NullPointerException`. I ran this on the committed classes.

**Where.**
- `DataChecks.java:271` calls `BotsDef.AIMS.contains(level.aim())`.
- `AIMS` is a `List.of(…)`, and `List.of(…).contains(null)` throws `NullPointerException` (checked separately on JDK 21).
- `JsonCodec` refuses a *missing* field. It does not refuse an explicit `null` for a non-primitive: `FAIL_ON_NULL_CREATOR_PROPERTIES` is not enabled.

**Why it matters.**
- FX_R19.05 asks for the file and the field, not a crash.
- The game reads this file at start (`GameData.java:105`), so a hand-edited `bots.json` stops the program with a stack trace.
- `id: null` is handled (`levels[2].id: lower-case letters`); `aim: null` is not.

**The same pattern elsewhere (assumed, not run):**
- `DataChecks.java:339`, `ProfilesDef.COLOURS.contains(p.colour())`. `COLOURS` is a `List.of`, and the profiles live in the player's own files.
- `DataChecks.java:378` and `:383`, `List.of(…).contains(sound.category() / sound.wave())`.

**Build rule (proposal).** A format test that covers every shipped data file under `assets/` (one per format):

1. walks the JSON tree;
2. replaces each value in turn with `null`, and then with a value of the wrong kind;
3. requires a `FormatException` whose message holds the file name, and never any other exception.

This covers every future format without a test written by hand, and it would have found this.

### B3. `moduler.md` does not list the new format (Brist)

**What.**
- **What is missing:** the `format` row of `docs/arkitektur/moduler.md` lists the formats the module holds "today". `BotsDef` and the bots' data are not among them.
- **Also missing:** the responsibility column ("banor, regler, skepp, vapen, inställningar, ljud, gränssnittets texter").
- **What the commit did change:** it updated only the `ai` row.

**Already in the same row, from earlier commits:**
- `ProfilesDef` is missing (commit `71e3363`).
- The row says `ShipDef, version 2`, while `FormatVersion.SHIP` is 3 and `granssnitt.md` says "skepp 3".

**Why it matters.**
- `moduler.md` is the map of what each module holds.
- CLAUDE.md asks for it to follow a change of a module's responsibility.
- The task asked whether the two architecture documents match the code. `granssnitt.md` does; `moduler.md` does not.

**Build rule (proposal).** A test in `format` (or `kravtool`) that reads both documents and requires:

- every `public record` in `format.api` with a `formatVersion` component to be named in both `granssnitt.md` and the `format` row of `moduler.md`;
- every `FormatVersion` constant's number to match the `FormatVersion` row of `granssnitt.md`.

### N1. A `null` inside a list is refused in the library's words (Notering)

**What.** These inputs give a `FormatException`, but its message names Java classes, not the file's fields:

- `"levels" : [ null, … ]` gives `bots.json: Cannot construct instance of \`net.force2dev.fysix2.format.api.BotsDef\`, problem: \`java.lang.NullPointerException\``.
- `"detourSteps" : [ 800, null ]` gives the same text for `BotsDef$Behaviour`.

**Where.** The compact constructors call `List.copyOf` (`BotsDef.java:36`, `:131-132`). It throws before `DataChecks` runs, so the null checks at `DataChecks.java:239`, `:242` and `:252` can never be reached.

**Why it matters.** `JsonCodec` itself says the library's wording should be put into the file's terms. The proposed test in B2 would catch this too.

### N2. Nothing caps `lookAhead`, so one hand-edited value hangs the game (Notering)

**What.** `"lookAhead" : 1e12` is accepted; I ran this. The only checks are "positive, finite, and at least `pathStep`" (`DataChecks.java:217-221`).

**What happens then.**
- `DuelBot.awayFromCrash` (`:230-233`) asks `predictPath` for about `1e12` seconds.
- `Prediction.path` turns that into `(int) StrictMath.ceil(seconds / DT)` steps, which is `Integer.MAX_VALUE`.
- So the first time the bot thinks, the game freezes or runs out of memory.

**Why it matters.** A hang is worse than the crash FX_R19.05 forbids. Only `lookAhead` scales the bot's work. The other values only change how it flies.

**What to do.** Give `lookAhead` a ceiling, as `reactionTime` already has (`SLOWEST_REACTION`).

### N3. Old recordings: the parser accepts them, but the build check refuses them anyway (Notering)

**What.**
- **The parser accepts a line without the fourth field:** `pilot.length > 3 ? pilot[3] : ""` (`DuelRecording.java:128-129`).
- **The setup line is never compared:** `Replay.requireMatches` (`Replay.java:84-101`) checks the build, the level checksum, the data checksum and the number of players.
- **The build is a git commit:** `desktop/build.gradle.kts:19` sets it to the commit the program was built from. So a recording from before W6 is refused for its build before its setup line is read.
- **Not tested:** no test plays a setup line without the fourth field. The test recordings all come from the current code.

**Why it matters.** ADR 0063 says "A recording from before W6, without the field, still plays". That is true of the parser only.

**What to do.** Either add a test that plays a three-field line under the same `test-build`, or say in the ADR what is actually kept: the parser accepts the line, and FX_R18.23 still refuses another build.

Adding the field without a new version follows ADR 0050 (the line is the client's own text) and 0060 (the third field was added the same way).

### N4. Two Javadoc sentences do not match the code (Notering)

- **`Bots.duel`, `@param ship`** (`Bots.java:27`, and the same sentence at `DuelBot.java:100`) says "for its tank and hull". The ship class gives the full hull and shield (`DuelBot.java:110-111`). The tank is learned as the most fuel seen (`:70-73`, `:173`), as ADR 0063 says.
- **`BotsDef.AIM_LOCAL`** (`BotsDef.java:19-22`) says "the pull where the bot and the target are now". The code allows for the pull on the target (none when it is landed) minus the pull at the midpoint between bot and target (`DuelBot.java:709-712`). The ADR's table says "the pull where the target and the shot's midpoint are". This is `api` documentation, so a reader should not need the implementation to get it right.
- **A private comment** (`DataChecks.java:161`) says "a quarter of a turn would never hit" about 0.5 rad. A quarter turn is π/2, about 1.57 rad.

### N5. Some numbers are still in the code (Notering)

**What is left in `DuelBot`.**
- **Constants for the path aim** (`:739-750`): `HORIZON_FACTOR = 1.5`, `HORIZON_EXTRA = 0.25`, `AIM_STEPS = 2` and `AIM_ROUNDS = 2`.
- **Factors written inline:**
  - `2 *` the descent speed (`:327-328`, `:470`);
  - `radius / 2` (`:392`, `:480`);
  - `2 *` the margin (`:415-416`, `:858`);
  - `standoff / 2` (`:549`).

**Is that a problem?**
- **Mostly not:** most of these are settings of a numerical method, not tuning a designer would touch.
- **The exceptions:** `HORIZON_FACTOR` and `HORIZON_EXTRA` shape the hard level's aim. Under a strict reading of CLAUDE.md ("tuning values in data files") they belong in `behaviour`.

**For balance.** The commit moved all eleven of `SimpleBot`'s constants into `bots.json`. `RacingBot` still has five tuning constants in code (`RacingBot.java:19-31`); that was already so before this commit. Its values could move into `bots.json` when the racing bot is next changed.

### N6. `format` repeats the step length (Notering)

**What.** `DataChecks.ONE_STEP = 1.0 / 120` (`DataChecks.java:156`) repeats `SimConstants.TICKS_PER_SECOND`, which `format` cannot see.

**Why it is a note only.** The value was frozen at W1. If it ever changes, the lower bound on `reactionTime` will silently disagree with the simulation. A comment pointing to `SimConstants` would make that visible.

### N7. `DuelBot.doing()` is there only for the tests (Notering)

**What.** `DuelBot.Doing` and `doing()` are public in `ai.internal`. They are used only by `BotPriorityTest` and `BotFlightTest`, which cast the result of `Bots.duel` to `DuelBot`.

**Why it is acceptable.** It is the only way to see which priority the bot chose. It stays in `internal`, and `archtest` keeps other modules out. It is not added in advance, because it has users.

### N8. A bot's kind now depends on a menu index (Notering)

**What.**
- **Before:** `GameMatch` chose the racing bot when `MatchSetup.levelMode(mode)` was `race`.
- **Now:** it chooses the racing bot when `setup.botLevelOf(player)` is null. That happens when `DuelSetup.mode != 0` (`DuelSetup.java:94`).

**Why it is a note only.**
- **Today it is the same:** mode 0 is the duel, 1 the race on time and 2 the race first to the finish (`DuelSetup.java:44`).
- **Later it may not be:** a mode added later (W7 missions, Waves) would get the racing bot by default.

**What to do.** Asking `MatchSetup` for "is this a race" would keep the choice tied to the simulation's own name for the mode.

### N9. `ai.api` names `format` types that the docs do not show (Notering)

**What.**
- `Bots.duel(BotsDef, String, ShipDef, WeaponDef, long)` puts three `format.api` types into `ai.api`.
- The root table and `moduler.md` still say `ai` depends on `sim` only. `format` reaches `ai` through `sim`'s `api` dependency.

**Why it is a note only.** It works, and it is the existing practice: `client-core` uses `format.api` the same way.

**What to do.** `moduler.md` could say "sim (and format through it)" for `ai`. An `archtest` rule could require every package a module references to belong to a module listed, directly or through an `api` dependency, in its row.
