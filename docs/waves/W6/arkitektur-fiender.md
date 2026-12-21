# W6 architecture review: computer ships, their behaviours and the mode Waves

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Worktree: `agent-af4c5e3237b617030`.

Scope: three commits on top of `877ce13`:

- `3c6d363` feat: computer ships with behaviours, four enemy types, the Waves
- `4ec9061` test(ai): the enemies' ladder and their deaths by planets and walls
- `e9e233c` test(client): a match of the Waves plays back from its recording

Decision note: `docs/adr/0065-computer-ships-their-behaviours-and-the-mode-waves.md`. This report is the only file I wrote.

Severities: **Hinder** (the gate may not be passed), **Brist** (to be fixed in this wave), **Notering** (a note).

## Verdict

I found no Hinder. The determinism rules hold in `sim`, `format`, `ai` and `editor-core`, `archtest` passes, and the separation between `api` and `internal` is kept. The state sums of existing worlds cannot have changed: I checked this by reading the code, and the reference tests pass unchanged. The ADR matches the code on every point I compared but one (B2).

There are four Brister:

1. **B1. A `null` behaviour crashes the level reader and makes `Simulations.check` throw.** I ran this: `"behaviour": null` in a level file gives a bare `NullPointerException` from `LevelChecks.java:379`, not a `FormatException` (FX_R19.05). The same level built in memory makes `Simulations.check` throw. `0064` froze that method's contract: it never throws.
2. **B2. With a pause of 0, the next wave's ship keeps the previous ship's pilot.** I ran this too. A drone of wave 1 dies, and the bomber of wave 2 enters the same slot in the same step. `ComputerBot` never sees the slot empty, so the bomber is flown by the drone's `DuelBot`, with the drone's class and orders. The format allows a pause of 0. The ADR says the pilot is rebuilt "each time a ship comes into play".
3. **B3. "Player slot" now means two things in the public interfaces.** In `MatchSetup.pilots` it means the players' slots. In `TickInput`, `Simulation.step`, `WorldView.shipCount`, `Match`, `ReplayHeader` and `MatchStats` it now means every slot, the computer's included. Their Javadoc and `granssnitt.md` still say "one per player slot". Someone who reads only the Javadoc gives `Match` too few input sources, and the constructor throws.
4. **B4. Unused code (FX_R18.11).** The constructor `Ships(spawns, players, pilots, weapons)` (`Ships.java:138`) has no caller left.

## What I checked, and how

**Checked myself (read, run or seen):**

- **Read in full:**
  - ADR 0065;
  - the diff of all three commits for `sim/src/main`, `format/src/main`, `ai/src/main` and `editor-core/src/main`;
  - in `client-core`: `GameMatch`, `DuelRecording`, `GameData`, `GameFlow`, `GameScene`, `GameView`, `Radar` and `LevelMarks`;
  - `docs/arkitektur/granssnitt.md`, `moduler.md` and `material.md`;
  - the data diffs: `bots.json`, `editor/defaults.json`, `mine.json` and the four `enemy-*.json`;
  - the test diffs to `SchemaTest`, `EditorSessionTest`, `EditorWindowTest` and `GameSessionTest`.
- **Read for context:**
  - `JsonCodec`, `LevelChecks` (`unique`, `require`, `finite`), `LevelV5ToV6.apply`, `Respawns.step` and `Ships.inMatch`;
  - `FreeBodies` (constructor, `room`, `hash`), `Combat.mounted`, `Explosions` (the shrapnel lookup) and `Turrets`;
  - `Replay.requireMatches`, `ReplayHeader`, `Match`, `MatchStats`, `EditorModel.open`/`ownLevels`, `GameFlow.loadOwnLevels` and `DesktopLauncher` (its catch);
  - `ArchitectureTest` (which modules get which rules);
  - the root `allowedModuleDependencies` table, `ai/build.gradle.kts`, `fysix.java-base.gradle.kts` (`slowTest`);
  - ADRs 0034 (what counts as an addition) and 0064 (what W5 froze).
- **Ran `./gradlew quick` twice:**
  - normally: 85 tasks up to date, exit 0;
  - with `--rerun-tasks`: all 85 tasks executed, BUILD SUCCESSFUL in 1 min 14 s, under the 90 s limit.

  Counted from the JUnit XML of the second run, with 0 failures, 0 errors and 0 skipped in every module:

  | Module | Tests |
  |---|---|
  | `format` | 60 |
  | `sim` | 283 |
  | `ai` | 48 |
  | `session` | 32 |
  | `client-core` | 269 |
  | `client-gdx` | 10 |
  | `editor-core` | 67 |
  | `archtest` | 27 |
  | `lab` | 13 |
  | `desktop` | 9 |
  | `testkit` | 3 |

  `kravCheck` reported 409 requirements, 142 done, 219 cited by tests. Among the tests that ran:
  - `DeterminismTest` (3), `MatchDeterminismTest` (2) and `ReplayTest` (14);
  - `ComputerShipTest` (11), `ComputerShipsTest` (13) and `WavesGameTest` (3).

  `git status` was clean before and after.
- **Ran a probe against the committed classes.** The classes were the ones the second `quick` run had just compiled. I used Jackson 2.23.0 from the Gradle cache. The source is `Probe.java` in my scratchpad, not in the repository. It:
  - (P1) reads a level with `"behaviour": null`;
  - (P1b) gives `Simulations.check` the same level built in memory;
  - (P2) plays a Waves match with two waves of pause 0: a drone sent into a zone with damage 500/s, then a bomber. A `Bots.computer` pilot is created for the drone, and the probe looks at `ComputerBot.pilot()` after the bomber comes in.

  Results are under B1 and B2.
- **Grepped the diff:**
  - for `@Disabled`, `assume*`, `@Tag`, `SuppressWarnings` and `spotless:off`;
  - for non-final statics and numeric constants;
  - for `stream()`, `hashCode`, `sort`, `Comparator`, `Math.`, `Random`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, `Thread` and `System.` in the deterministic modules.
- **Grepped the tree for:**
  - production uses of every new public element;
  - callers of every constructor that was kept (with argument counts);
  - every implementer of `WorldView`.
- **Checked that the build, the hooks and `archtest` are unchanged.** `git diff 877ce13 e9e233c` touches no `*.gradle.kts`, no `build-logic`, no `archtest`, no `tools` and no `gradle` directory.

**Assumed, not checked:**

- **The slow ladder (`EnemyLadderTest`).** The caller asked me not to run slow tests. `ai/build/test-results/slowTest/TEST-…EnemyLadderTest.xml` shows 3 tests passing at 10:23:19Z, and `ai/build/bots/fiender.md` matches ADR 0065's table number for number. Commit `4ec9061` is from 10:24:47Z, 1.5 minutes later. I assume that run was of the committed sources.
- **What happens above `EditorModel.open` for B1.** I read that `EditorModel.open` catches only `FormatException` and that `DesktopLauncher` catches `RuntimeException` and exits. I did not trace every frame between them.
- **The acceleration column of the ADR's enemy table.** I checked radius, hull, shield, turn rate and weapons against the four ship files. I did not recompute the laden acceleration.
- **Requirement statuses.** These are the `kravrevisor`'s. I looked only at FX_R07.04 (`pågår`) and FX_R09.01.04 (`klar`) for N10.

## State per module

| Module | State after `e9e233c` |
|---|---|
| `format` | **New records in `api`:**<br>- `EnemyDef`, `PathDef`, `WaveDef` and `LaidMineDef`;<br>- `LevelDef` has three new components, and its 27- and 30-component constructors are kept;<br>- `WeaponDef.mine` and `laysMines()`;<br>- `BotsDef.Behaviour` has five values.<br>**Versions:** weapon 2→3 (`WeaponV2ToV3`, sample `data/v2/weapons/cannon.json`) and bots 1→2 (`BotsV1ToV2`, sample `data/v1/bots.json`). Level 6 grows unfrozen, and `LevelV5ToV6` refuses the three new lists in a version 5 file. Both old-version samples are read by tests (`FormatsTest:1184`, `BotsFormatTest:45`).<br>**Checks:** `LevelChecks.computerShips` checks the form. Ids are unique across every object of the level. `DataChecks` refuses a mine weapon that does damage or has no blast.<br>**Hole:** a `null` behaviour (B1). |
| `sim` | **New in `api`:**<br>- `MatchSetup.WAVES`, `ships` and `waves()`;<br>- `WorldView.enemy` and `waves()`;<br>- `WavesStatus`;<br>- `SimEvent.WaveBegan`.<br>**New in `internal`:** `Computers` (slots after the players') and `EnemyWaves` (the mode). Laid mines run through `Combat.layMine`, `FreeBodies.layMine` and `laidBy`, `Mines.step` (arming and life) and `Explosions.object`. `Duel` and `Race` count only `players`/`racers`. `LevelRules` adds `references` and `computerShips`.<br>**Determinism:** only `StrictMath`, and indices and lists in level order. The single sequential stream (`LevelRules.java:146`, `noneMatch`) is order-free. There are no new statics except `static final` constants.<br>**State sum:** see the section on state sums. |
| `ai` | **New in `api`:** `Bots.computer`.<br>**New in `internal`:**<br>- `ComputerBot`: one `DuelBot` per ship in the slot, seeded `seed + LIFE_SEED * n`;<br>- `Orders`: behaviour, path, zone, escort, and the gun, bomb and mine mounts;<br>- `DuelBot`: the `TASK` rank, the behaviours, bombing and mine laying.<br>**Imports:** only `sim.api`, `format.api` and `java.util`. `StrictMath` throughout, `SplittableRandom` as before. Read-only access to the world: `WorldView`, plus the match's `LevelDef` for paths and zones (N6).<br>**Problem:** the pilot is not rebuilt for a wave with no pause (B2). |
| `session` | **Not changed.** The meaning of `Match`'s sources, of `ReplayHeader.players` and of `MatchStats.players()` widened to every slot (B3). |
| `editor-core` | **New in `api`:** `ObjectKind.ENEMY`, and `PlayData.ships` with a constructor kept.<br>**Schema:** every record list of `LevelDef` is now untyped in the panel (`Schema`), and `RecordFields.blank` makes the example for `PathDef` and `WaveDef`.<br>**Other `internal` changes:** `Checks` puts the players on team 0 in Waves, and `Transforms` moves, turns and mirrors an enemy.<br>**Rules:** `archtest` holds `editor-core` to the full determinism rules (`ArchitectureTest.java:122-129`), and they pass. Reflection stays in `RecordFields`, as before. |
| `client-core` | **What changed:**<br>- `GameData` reads the four enemy classes and `mine.json`;<br>- `DuelSetup` has the mode Waves and the enemies' difficulty;<br>- `GameMatch` seats one `BotInput(Bots.computer(…))` per computer slot (`GameMatch.java:159-167`), so their controls go through `TickInput` (FX_R12.01);<br>- `DuelRecording` counts every slot and checksums the new files;<br>- `GameFlow`, `GameView`, `GameScene` and `Radar` read `waves()` and `enemy()` and draw;<br>- `LevelMarks.addEnemy` is used only by the editor's canvas.<br>**Separation:** none of it writes to the simulation. Results and recordings show the players' rows only. |
| `client-gdx`, `desktop` | **Only change:** `client-gdx/src/test/resources/probe/objects.json` gained the three empty lists. No game logic moved there. |
| Build | **Unchanged** in all three commits. Only `@Tag("slow")` was added (`EnemyLadderTest`), and the existing `slowTest` task picks it up (`fysix.java-base.gradle.kts:41-53`). No `@Disabled`, no assumptions, no suppressions. **One test exemption:** `SchemaTest.AWAITING_TOOLS` (N10). |
| Docs | **Updated:** ADR 0065; `granssnitt.md` (the `MatchSetup`, `SimEvent`, `WorldView`, `LevelDef`, `WeaponDef`, `BotsDef`, `FormatVersion`, `Bots`, `EditorDefaults` and `LevelCheck` rows); `moduler.md` (`format`, `sim`, `ai`); `material.md`.<br>**Not updated:** the `TickInput` and `ReplayHeader` rows (B3); the `client-core` and `session` rows of `moduler.md`, and the `Schema` row (N9). |

## Did any state sum of an existing world change?

No, as far as reading can show. Every change is either a no-op without computer ships and laid mines, or does not touch the sum:

- **Without pilots (the flight lab) there are no computer slots.** `World.java:176`: `computerSlots = pilots.isEmpty() ? 0 : Computers.slots(…)`. A level without `enemies` gives 0 in a match too. With 0 computer slots:
  - `Ships`, `FreeBodies(…, players + 0)` and `SlingPassages(ships.count)` get the same sizes as before;
  - `Duel(…, players)` and `Race(…, players)` loop over the same range as `ships.count` did before;
  - `Computers.hash` mixes nothing (`flies` is empty), and `EnemyWaves.hash` returns at once when the mode is off (`World.java:726`).
- **The laid-mine code is skipped for every other object.** `FreeBodies.hash` adds owner, arming and life only when `owner[i] >= 0`, which is only a laid mine. A level's mine has `lifeLeft == 0`, `arming == 0` and `owner == -1`, so `Mines.step` takes the old path and books its blast on −1 as before. `Explosions.object` takes the new branch only when `blast[f] != null`. `Combat.fireOne` diverts only when `laysMines()`, which no shipped weapon of version 2 does after migration (`mine: null`).
- **Adding `mine.json` to the weapons of every client match does not change a duel.** Every lookup in `sim` is by id (`Combat.mounted`, `Explosions` for shrapnel, `Ships.shotMass` and `Turrets`). Nothing indexes or hashes the list.
- **`DuelBot` flies as before for the duel.** `Orders.duel(weapon)` gives the same branches: `task` → `default` → `attacking`, and the same `aimAt + error`. `bombWouldHit`, `bombing` and `layMine` return before any draw from `random`.
- **The reference sums are unchanged and their tests pass.** `REFERENCE_HASH_AFTER_ONE_MINUTE = 0x65c6a854a2ff43c4L` (`DeterminismTest:97`) and `REFERENCE_AFTER_ONE_MINUTE = 0x766e050950472185L` (`MatchDeterminismTest:32`) are not touched by the three commits, and both pass in my `--rerun-tasks` run.
- **Older recordings are refused, but not because of this change.** `Replay.requireMatches` already refuses a recording from another build, so the new data checksum, now over the enemy files and `mine.json`, adds nothing to that.

## ADR 0065 against the code

These points match:

- **Format:**
  - the fields of `EnemyDef`, `PathDef` and `WaveDef`;
  - names unique among all objects;
  - a path of at least two points;
  - a wave of at least one group;
  - a pause of 0 to 600 s;
  - waves on a `waves` level and only there;
  - the version 5 file refused when it holds the new lists.
- **Simulation checks:**
  - path, zone and escort name an existing entry, and only for their own behaviour;
  - an empty reference is allowed;
  - a group is sent by some wave, and a sent group has ships;
  - an unknown class, a missing weapon, a bad placement, gravity stronger than the engine, and level A overflow are all refused.
- **Weapon format 3:**
  - a mine weapon must have a blast and no damage, and `explodes()` is false for it;
  - `muzzleSpeed` pushes the ship forward only when the mine is not anchored and the ship is not landed;
  - `shotRadius` and `gravityFactor` are unused for a mine, as the ADR admits.
- **Laid mines:**
  - laid behind the ship, clear of walls, bodies and loose objects, under `maxLive` and while level A has room;
  - laying ends protection;
  - armed after `arming`;
  - the blast is booked on the layer;
  - gone silently when its life ends.
- **Slots and modes:**
  - the slots come after the players', and a wave refills the waves' slots;
  - one life each;
  - a ship in play from the start is unprotected, and a wave's ship is protected and pushes aside what stands on its place;
  - duel and race count only the players;
  - the flight lab has no computer ships.
- **The mode Waves:**
  - the waves come in order, each after its pause from the start or from when the wave before was beaten;
  - won when the last wave is beaten or the time is up with a player left;
  - lost when no player is left.
- **Bots:**
  - `TASK` ranks with `ATTACK`;
  - the five behaviours are flown as described;
  - the per-step protection checks for both the gun and the bomb.
- **Client:**
  - the setup and its difficulty;
  - the display;
  - the results show the players' rows only;
  - the recording's slot count and checksums;
  - the editor tool, and `PlayData.ships`.

This point does not match:

- **"Each time a ship comes into play in the slot it reads `WorldView.enemy`".** This is false when a wave's pause is 0 (B2).

## Findings

### B1. A `null` behaviour: a bare `NullPointerException` from the reader, and `Simulations.check` throws (Brist)

- **What:** `LevelChecks.computerShips` checks `ship`, `path`, `zone`, `escort` and `group` for `null`. It passes `behaviour` straight to `EnemyDef.BEHAVIOURS.contains(…)`, at `LevelChecks.java:378-381`. `BEHAVIOURS` is a `List.of`, which throws on `contains(null)`.
- **Seen (probe P1):** `Formats.readLevel` on a level whose enemy has `"behaviour": null` threw `java.lang.NullPointerException: null`. The top frames were `ImmutableCollections$ListN.indexOf` → `LevelChecks.computerShips(LevelChecks.java:379)` → `LevelChecks.structure(LevelChecks.java:267)` → `Formats.readLevel(Formats.java:78)`.
- **Seen (probe P1b):** the same level built in memory, passed to `Simulations.check(level, tuning, 1)`, threw the same `NullPointerException`. `LevelRules.problems` catches only `FormatException` (`LevelRules.java:261-262`).
- **Why it matters:**
  - **FX_R19.05.** A broken data file must give a message that names the file and the field, not a crash. By reading:
    - `GameFlow.loadOwnLevels` (`GameFlow.java:973`) would list such a file in `banor/` with the message `banor/x.json: null`;
    - `EditorModel.ownLevels` still lists the file, and `EditorModel.open` catches only `FormatException` (`EditorModel.java:885`). If the editor opens it, the exception reaches `DesktopLauncher`, which logs it and exits.
  - **The frozen contract.** `0064` froze `Simulations.check` as "for any level, it returns a list of problems and does not throw".
- **Rule proposed:** a "null walk" in `format`'s tests, in the manner of `0052`'s number walk.
  - For every shipped level, data file and format sample, set each field in turn to `null` and require a `FormatException` that names the field.
  - Run the same walk on in-memory records through `Simulations.check` and require a list, not an exception.

  This would also have caught the `bots.json` case of the earlier report (`arkitektur-botar.md`, B2), and every future text field.

### B2. A wave with no pause hands its ship to the previous ship's pilot (Brist)

- **What:** `ComputerBot.decide` drops its pilot only when it sees the slot destroyed (`ComputerBot.java:76-79`). It builds a new one only when it has none (`:80-90`). But `EnemyWaves.step` sends the next wave in the same step that the last ship of the wave before is gone, when the pause rounds to 0 steps (`EnemyWaves.java:69-83`): `countdown = steps(pause)` is 0, so `send` runs at once. `World.advance` calls `enemyWaves.step` after the step's damage (`World.java:366`). The slot therefore goes from destroyed to in play inside one step, and the bot is never asked in between.
- **Seen (probe P2):**
  - `WaveBegan[tick=0, wave=1, ships=1]`;
  - the pilot was made at tick 1 for `d1 (enemy-drone)`;
  - `Destroyed[tick=245, slot=1, cause=ZONE]` and `WaveBegan[tick=245, wave=2, ships=1]` came in the same step;
  - the slot was never seen destroyed between the waves;
  - the slot now flies `b1 (enemy-bomber)`;
  - `ComputerBot.pilot()` was the same `DuelBot` object afterward (`true`).
- **Why it matters:**
  - **The wrong ship is flown.** The bomber is flown with the drone's class: hull and shield for the service thresholds, the gun's muzzle speed for the aim, no bomb mount. It also keeps the drone's orders (behaviour, path, zone, escort) and its waypoint.
  - **The ADR says otherwise.** It states the opposite ("Each time a ship comes into play in the slot it reads `WorldView.enemy`").
  - **The format allows it.** `WaveDef.pause` may be 0 (`LevelChecks`: "0 to 600 s"), and a builder will write 0 for "straight after".
  - **Determinism is unharmed.** The recording holds the controls, so playback is still exact. The harm is to play.
  - The shipped level uses pauses of 5–15 s, so this does not show today.
- **Fix options** (the builder's choice):
  - (a) Make the simulation leave a computer's slot out of play for at least one step between two ships: a countdown of at least 1 step. Show it in `ComputerShipTest`.
  - (b) Let the bot see a new ship without relying on the empty step, by a per-slot count of ships brought in that `WorldView` or `ShipStatus` gives. That is an `api` addition with a decision note.

  Comparing `view.enemy(slot)` by identity is not enough: a group named in two waves in a row is the same `EnemyDef`.
- **Test proposed:** in `ai`, "every ship of a wave with no pause gets its own pilot", on a level like the probe's.

### B3. "Player slot" now means every slot in six public interfaces, and not in `MatchSetup` (Brist)

- **What:** the number of slots is now `pilots + computer slots`. Each of these still says "player slot":
  - `TickInput.players`: "one entry per player slot" (`TickInput.java:9`);
  - `Simulation.step`: "@throws … the number of player inputs is not the number of player slots" (`Simulation.java:24`);
  - `WorldView.shipCount`: "Number of ships, one per player slot" (`WorldView.java:40-45`);
  - `Match(simulation, sources)`: "one input source per player slot" (`Match.java:57`), while the code checks against `view().shipCount()` (`:60`);
  - `ReplayHeader.players`: "the number of player slots" (`ReplayHeader.java:11, 29`), now written as `shipCount()` (`DuelRecording.java`, `GameMatch.java:134`);
  - `MatchStats.players()`: "one entry per player slot" (`MatchStats.java:101`), now including the computer's.

  `MatchSetup.pilots` (`MatchSetup.java:18`) uses the same words for the players' slots only. In `granssnitt.md`, the `TickInput` row (line 10) still says "ett `PlayerInput` per spelarplats", and the `ReplayHeader` row (line 36) "antal spelare". Only the `WorldView` row says "Platserna efter spelarnas är datorns".
- **Why it matters:**
  - **The interfaces cannot be understood from their own docs.** A caller who reads `MatchSetup` and `Match` passes one source per pilot, and `Match` throws on a level with computer ships. The rule is that a public interface must be understandable without its implementation.
  - **Frozen types changed meaning without a word.** `TickInput` (frozen since W1) and `WorldView` (frozen at W4) widened the meaning of their counts. ADR 0065 does not say so, though `0064` asked at the last gate that the Javadoc say what the code does (D2).
- **Fix:**
  - Define a slot once, in `WorldView.shipCount` and `TickInput`: the players' slots first, then the computer's (`docs/adr/0065`).
  - Update the five other Javadoc texts and the two rows of `granssnitt.md`.
  - Add a sentence to 0065's consequences.
- **Rule:** I see no build rule for wording. The behaviour itself is already shown by `WavesGameTest`.

### B4. An unused constructor (Brist, small)

- **What:** `Ships(List<SpawnDef>, int, List<Pilot>, List<WeaponDef>)` at `Ships.java:138` now only delegates to the new five-argument constructor. Its one caller, `World`, now uses the five-argument form (`World.java:177`), and no test calls it (`grep "new Ships("`).
- **Why it matters:** FX_R18.11 forbids code that is not used.
- **Rule proposed:** an `archtest` rule that every constructor and method of a class in a `..internal..` package of the game modules has a caller in production code. ArchUnit's `getAccessesToSelf()` makes this cheap. It needs a planted violation, as CLAUDE.md asks.

### N1. A component was added to the frozen `MatchSetup` without saying so (Notering)

- **What:** `0064` froze `MatchSetup` "and its modes" at the W5 gate. It allows new modes, events and queries as additions, and `0034` counts new constructors as additions. `MatchSetup` gained an eighth record component, `ships`, and kept the seven-argument constructor (`MatchSetup.java:80`).
- **Why it matters:**
  - **Source-compatible for callers, but a change for the record.** The canonical constructor, `equals`, `hashCode` and `toString` change, and record deconstruction patterns of seven components no longer compile. No such pattern exists in the tree (grep).
  - **ADR 0065 does not mention the freeze.** `granssnitt.md:9` still calls `MatchSetup` "nya i W3; … i W5", without the W5 freeze.
- **Suggestion:** one sentence in 0065. A new record component, with the old canonical constructor kept, is treated as an addition. Say what that costs.

### N2. The Waves mode trusts the caller to put every player on one team (Notering)

- **What:** `MatchSetup.WAVES`'s Javadoc says "the caller gives each of them" the one team. `EnemyWaves.check` then declares `ships.team[0]` the winner (`EnemyWaves.java:97, 100`). Nothing refuses a Waves setup whose pilots are on different teams.
- **Why it matters:** with players on two teams, they fight each other, and only slot 0's team is told it won. The client and the editor do it right (`GameMatch`, `Checks`), so this is a trap for a later caller, such as W10's network.
- **Rule proposed:** `LevelRules.check` refuses a `WAVES` setup whose pilots are not all on one team, with a test.

### N3. Respawns stop only when a duel is over (Notering)

- **What:** `World.java:296` passes `duel.over` to `respawns.step`. In the mode Waves, as in a race before it, `duel.check` never runs.
- **Why it matters:** after a won Waves match, a destroyed player with lives left still comes back while the end is shown before the results.
- **Suggestion:** one "match over" for all modes.

### N4. Small numbers in code (Notering)

- **What:**
  - `Combat.MINE_GAP = 1` e (`Combat.java:162`): a laid mine's clearance behind the ship;
  - `DuelBot.layMine` measures the place behind the ship as `2 * ship.radius()` (`DuelBot.java:223-224`), while the simulation lays at `radius + mineRadius + 1`;
  - `DuelBot.keepBy` treats a ship below `1` e/s as standing still (`DuelBot.java:482`).
- **Why it matters:** these are geometric tolerances rather than tuning values, and `sim` has precedent (`Pads.STANDING`, `Mover.CRUSH_DEPTH`). The bot's `2 * radius` only approximates the simulation's placement. This is acceptable, but if `bots.json` is the place for how bots fly, the last two belong there.

### N5. `SimEvent.WaveBegan` has no consumer in the game (Notering)

- **What:** only `ComputerShipTest` and `EnemyLadderTest` read it. The display uses `WorldView.waves()`.
- **Why it matters:** an event is output of the simulation, and the tests use it, so this is not "in advance" in the sense of CLAUDE.md. A sound or announcement for the wave would be its natural consumer.

### N6. The computer's pilot gets the level by a second channel (Notering)

- **What:** `Bots.computer(…, LevelDef map, …)` reads paths and zones from the `LevelDef` the client passes. Everything else comes through `WorldView` (`enemy`, `gates`, `pads`, `pickups`).
- **Why it matters:**
  - The two must be the same level. `GameMatch` passes its own `level` in both matches and test plays (`GameMatch.java:36, 70, 225`), but nothing checks it.
  - `WorldView.paths()` and `zones()` queries would close this and make `map` unneeded.
  - `Bots.computer`'s Javadoc does not mention that `decide` throws `IllegalStateException` for a players' slot or a class missing from `ships` (`ComputerBot.java:94-106`).

### N7. The slow ladder was not run by me (Notering)

See "Assumed". The result in the worktree precedes the commit by 1.5 minutes and matches the ADR. `check` will run it again.

### N8. Level files of version 6 written before this change are now refused (Notering)

- **What:** `enemies`, `paths` and `waves` are required fields of version 6. A level saved by an earlier W6 build lacks them and is refused as "the field is missing". ADR 0065 says so.
- **Why it matters:** the files in the player's `banor/` are the player's work (FX_R19.09). The risk exists only if someone saved levels with an intermediate W6 build. The format is unfrozen until the W6 gate, so this is allowed.

### N9. `moduler.md` and one row of `granssnitt.md` lag (Notering)

- **`moduler.md`, `client-core` row:** lists no Waves setup, enemy drawing or computer slots in the recording.
- **`moduler.md`, `session` row:** still says recordings are of "flyglabbet och dueller", though races and the Waves are recorded too.
- **`granssnitt.md`, `Schema` row:** does not say that every record list of a level is now untyped in the panel.

### N10. `SchemaTest` exempts `paths` and `waves` from FX_R07.04 (Notering)

- **What:** `SchemaTest.java:151, 171`, `AWAITING_TOOLS = List.of("paths", "waves")`, skips the "every field can be changed in the editor" check for these two lists.
- **Why it matters:**
  - It is a weakened test, but declared: in the ADR, in the test's Javadoc, and FX_R07.04 is `pågår`.
  - It must go when FX_R11.22 and FX_R11.23 bring their tools.
  - FX_R09.01.04 is `klar` while the ADR leaves "whether the waves feel harder and harder" to the human check. I leave that to the `kravrevisor`.

### N11. A data change in a commit typed `test` (Notering)

`4ec9061` (`test(ai)`) changed the shipped waves of `assets/levels/vagbrytaren.json`, which is tuning data. CLAUDE.md's types would make that `feat` or `fix`, or a separate commit. This has no effect on the code.

### N12. Mutable static arrays in the deterministic modules (Notering)

- **What:** `BotsV1ToV2.FIELDS` and `SHIPPED` are `static final` arrays whose contents can be changed (`BotsV1ToV2.java:15-19`). `LevelV5ToV6.LISTS` is the precedent.
- **Why it matters:** `archtest`'s `noMutableStaticState` looks at `final`, not at array contents. Nothing writes to these arrays today.
- **Rule proposed:** forbid `static final` array fields in `DETERMINISTIC_MODULES` and `editor-core` (use `List.of`), with a planted violation.

## Rules proposed, in short

| Rule | Catches |
|---|---|
| Null walk over every format record, from files and in memory through `Simulations.check` | B1, and the earlier `bots.json` case |
| `ComputerShipTest`/`ai` test: a wave with no pause still gives each ship its own pilot, or the simulation keeps a computer's slot empty for at least a step | B2 |
| `archtest`: every constructor and method of an `internal` class has a production caller | B4, FX_R18.11 |
| `LevelRules`: a Waves setup's pilots share one team | N2 |
| `archtest`: no `static final` arrays in deterministic modules | N12 |
