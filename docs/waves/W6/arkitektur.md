# W6 gate review: architecture

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-02. Commit: `9a6a186` (branch `w6`), against the W5 gate's commit `fdbd3c4` (`main`). Scope: the whole wave, `git diff fdbd3c4..9a6a186` (28 commits, five of them merges), measured against `docs/arkitektur/`, ADRs 0062–0066 with their addenda, the W5 freeze (`0064`), `CLAUDE.md` and the three earlier W6 architecture reviews. This report is the only file I wrote. I changed no code, test, data or document in the repository, and committed nothing. Everything I built, planted or probed was in a private `git clone --shared` in the session's scratchpad.

Severities: **Obstacle** (Hinder: the gate may not be passed), **Defect** (Brist: to be fixed in this wave), **Note** (Notering).

## Verdict

I found no Obstacle. Two things need fixing in this wave. **D1:** the Javadoc of the frozen `Simulations.check` and `create`, and of `SimEvent.MatchOver`, does not say what W6 made them do. **D2:** the W5 gate's tests against numbers the game cannot hold reach only part of W6's new fields, and the half of `ExtremeNumbersTest` that plays a level has never run, at W5's gate or now. The rest holds:
- **Module boundaries hold.** No build file changed except the `slow` tag. `client-gdx` and `desktop` have no change to production code. No module reaches another's `internal`.
- **Determinism holds** in `sim`, `format`, `ai`, `session` and `editor-core`, and `archtest` passes.
- **FX_R18.25 holds commit by commit.** Each of the 17 commits that touch an `api` package or format code also touches `docs/adr/`.
- **No rule was turned off or weakened.**
- **The W5 freeze was respected.** Every frozen format changed only by a new version, with a migration and a sample file in the old version, or by additions. The two frozen `sim.api` records whose shape changed (`MatchSetup`, `ShipStatus`) are each changed by a decision note (N9).
- **W5's gate guards still hold on W6's objects, by my probes:**
  - 386 in-memory variants of W6's records never made either check throw;
  - the 85 the checks accepted played without an exception or a NaN;
  - a container larger than the seam check judges is held at the wrapping edge;
  - the grid is untouched.

For my part, the gate can pass once D1 and D2 are fixed and a decision note says what the W6 gate freezes (proposal below). Two points should be decided before weapon format 3 is frozen: a weapon id may be null (N5), and a turret may be given a weapon that lays mines (N1).

## What I ran and what I only read

**Run by me (in the clone at `9a6a186`):**

- **`./gradlew quick --rerun-tasks --no-build-cache`, twice.** Both times BUILD SUCCESSFUL and 85 of 85 tasks executed.
  - **First run:** 1 min 59 s, with the machine's load average at 33 from other reviewers' builds.
  - **Second run:** 1 min 12 s; the load was 1.9 when it started. That is under the 90 s limit.
  - **Tests:** 866, with 0 failures, 0 errors and 0 skipped. By module: sim 290, client-core 278, editor-core 79, format 60, ai 51, session 32, archtest 27, kravtool 14, lab 13, client-gdx 10, desktop 9, testkit 3.
  - **`kravCheck`:** 409 requirements, 145 done, 221 cited by tests.
  - **The clone and the repository:** `git status` was clean in both, before and after.
- **`./gradlew :ai:slowTest`:** both ladders pass on this commit. They took 2 min 23 s in all.
  - **`BotLadderTest`:** 2 tests in 77.6 s.
    - medium beat easy 38 of 40, hard beat medium 36 of 40, hard beat easy 40 of 40;
    - matches with a death by a planet or wall: easy 5 of 120 (4.2 %), medium 3 (2.5 %), hard 2 (1.7 %).
    - ADR 0063 gives 6 of 120 (5.0 %) for easy. That was measured before the W5 gate fixes were merged.
  - **`EnemyLadderTest`:** 3 tests in 64.3 s. `ai/build/bots/fiender.md` matches ADR 0065's table number for number.
- **Probes,** compiled with `javac` against the clone's class folders, with Jackson 2.23.0 from the Gradle cache. Their sources are in the scratchpad (`probe/`), not in the repository.

  | Probe | What it did | Result |
  |---|---|---|
  | `ProbeW6`, in memory | Took the probe level `objects.json` (a star, turrets, pickups, containers, mines) and `vagbrytaren.json` (computer ships, a path, waves). Made a copy for each W6 record field and each test value: null, `""`, `nr-1`, an unknown name, NaN, ∞, ±1e300, 1e-300, 0, −1, 1e6, 1e-6, 1e7, and the extremes of `int`. Ran `Simulations.check(level, tuning, 2)` and `check(MatchSetup)` with the five ship classes. Played each accepted copy for 20 s (duel), or 60 s (Waves) with the computer ships flown by `Bots.computer` at hard. | 386 copies; **0 throws**; 2 that the records' constructors refuse. 85 accepted and played: **0 throws, 0 NaN** |
  | `ProbeW6`, files | Set each field of the first entry of each W6 list, and each star field, to `null` in both files (66 places). Did the same for every field of `mine.json` (19) and `bots.json` (41). | No exception but `FormatException`. A `null` list or list entry is refused in the library's words (N5). `"id": null` in a weapon file is **read** (N5) |
  | `NullWeapon` | Read `mine.json` with `"id": null`, then ran `check(MatchSetup)` on Tvillingarna | **`check` threw `NullPointerException`** (N5) |
  | `MineTurret` | Gave the probe level's two turrets the weapon `mine` | The check returns no problem. Then, in 20 s: 10 `TurretFired` (N1) |
  | `WrapHold` | A wrapping level with a wall band 13–15 e below the top edge. Under gravity: a container of radius 20, a mine that is not anchored, and a bomber with no controls. | **The check accepts the level** (N4). The container went from y 0 to 300 and back, held at the bottom edge, and never came in at the top. No object overlapped the band in 30 s |
  | `ManyEnemies` | Vågbrytaren with 1,000, 5,000 and 20,000 computer ships, half of them escorts, and 500 waves | Files of 0.26, 1.2 and 4.8 MB. Read in 171, 408 and 1,377 ms; checked in 167, 628 and 4,966 ms (N12) |
  | `ExtremeBase` | Rebuilt `ExtremeNumbersTest`'s base level, then ran `check(MatchSetup)` | 14 problems, with the enemy and without it: the loose object, container, turret, pickup and mine, a start point and a gate all lie inside the wall and the planet placed at the same spot (D2) |

- **Three planted faults.** Each was planted in the clone; the clone was then restored with `git checkout` and its classes rebuilt.

  | # | Fault | Result |
  |---|---|---|
  | P1 | `LevelChecks.java:387`: the `enemy.behaviour() != null` check removed | **Caught**, by `FormatsTest.eachFieldOfAComputerShipAPathAndAWaveIsCheckedAndAWrongOneIsNamed` and by `ComputerShipTest.aComputerShipWithoutABehaviourIsNamedAndTheCheckDoesNotThrow` |
  | P2 | `ExtremeNumbersTest.played()` returns a failure at once | **Not caught**: the test passes at `9a6a186` (D2) |
  | P3 | P2 at `fdbd3c4`, the W5 gate | **Not caught** there either (D2) |

- **Scripts:**
  - FX_R18.25 over all 28 commits, each against its first parent: which touch `*/api/*.java`, `format/src/main`, `docs/adr/`, `granssnitt.md` and `moduler.md`.
  - `git merge-tree` on each merge's parents: which merges had conflicts.
  - The build and rule files, diffed against `fdbd3c4`.
  - The tuning names, version 5 against 6.
  - The old-version samples, their versions, and the tests that read them.
  - Greps of the added lines in the deterministic modules (`hashCode`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, `Math.`, `Random`, `Thread`, `parallel`, `System.`, `float`, `sort`, `Comparator`, `Locale`, clocks).
  - Greps of the added lines in all Java code for `@Disabled`, `@Tag`, `assume`, `@SuppressWarnings`, `System.out`/`err` and `printStackTrace`.
  - Greps for unordered reflection, for non-final and array statics, and for production callers of every new public element and of every method in W6's new classes.

**Read, not run:**

- **Decision notes:** ADRs 0062, 0063, 0065 and 0066 with their addenda; 0064; the freeze tables of 0034 and 0055; `docs/adr/README.md`.
- **Documents:** `docs/arkitektur/moduler.md` and `granssnitt.md`; the three earlier W6 architecture reviews; the W5 gate review and its round 4.
- **Code read in full or in the parts named:**
  - the whole `sim.api` diff;
  - `LevelRules` whole;
  - `LevelChecks`: `structure`, `objects`, `computerShips` and `finite`;
  - `DataChecks.weapon`;
  - `World`: `wrap`, `across`, `held` and `fits`;
  - `Combat.clear`, `Turrets.step` (firing), `Ships.resize` and `Ships.shotMass`;
  - `EnemyWaves.check` and `Computers.slots`;
  - `ComputerBot`, `Bots`, `EnemyDef`, `WeaponDef`, `BotsDef.AIM_LOCAL`;
  - `Transforms` (W6's kinds), `RecordFields.with`, `Snapping.tidy` and its callers;
  - `GameMatch` and `DuelSetup` (bot kinds and ship lists);
  - `ExtremeNumbersTest` and `NumbersTest`;
  - `tools/hooks/pre-commit`, `commit-msg` and `pre-push`, and the `build-logic` diff.

**Not checked:**
- **Not run:** `./gradlew check` and its render tests, `renderProbe`, `labb`, `soak`, `perf` and `smoke`.
- **Not seen or heard:** the window, the sounds, and whether the enemies are fair or fun. These are for the image review and the playtest.
- **Not reviewed:** the commit `bc7bcb3`, which `w6` gained after `9a6a186` (N13).

## State per module

| Module | State at `9a6a186` |
|---|---|
| `format` | **Version changes:**<br>- level format 6, with stars, turrets, pickups, containers, mines, computer ships, paths and waves (`LevelV5ToV6`);<br>- tuning format 6, 95 names: the 84 of version 5 with their values unchanged, plus 11 (`TuningV5ToV6`);<br>- weapon format 3 (`WeaponV2ToV3`, `LaidMineDef`);<br>- a new format, the bots' data, version 2 (`BotsV1ToV2`).<br>**Unchanged:** ship 3, records 1, profiles 1.<br>**Samples in the old versions:** `levels/v5/minimal.json`, `data/v5/tuning.json`, `data/v2/weapons/cannon.json` and `data/v1/bots.json`. Each is read by a test (`FormatsTest:54`, `:747`, `:1187`; `BotsFormatTest:45`).<br>**Checks:** no line of the W5 checks was removed. The bound on every number is a reflective walk (`LevelChecks.finite`), so it covers every new record by construction. |
| `sim` | **`api`:** additions, and Javadoc on the meaning of a slot. `MatchSetup` and `ShipStatus` changed shape (N9).<br>**`internal`:** `Turrets`, `Pickups`, `Mines`, `Computers` and `EnemyWaves`, and laid mines in `Combat` and `FreeBodies`.<br>**Determinism:** only `StrictMath`, lists in level order, and no new statics but constants.<br>**Wrapping:** the hold at the edge (`World.across`) covers every ship, sized by class and pickup, and every loose object, containers and mines among them.<br>**Turret aim:** line of sight uses the grid (`Walls.query`). |
| `ai` | **`api`:** `Bots.duel` replaced `Bots.simple`; `Bots.computer` is new. **`internal`:** `ComputerBot` and `Orders`.<br>**Imports:** only `sim.api`, `format.api` and `java.util`. **Randomness:** `SplittableRandom` with a seed.<br>**How it reaches the world:** it reads `WorldView` and the immutable `LevelDef` it is given (N11, earlier N6), and gives back `PlayerInput` only. |
| `session` | Javadoc only: a slot is a player's or the computer's. |
| `editor-core` | **Not frozen** (`0058`). Paths, groups, waves and behaviours (`0066`). Determinism rules pass. The tools' results are rounded through `Snapping.tidy` (`Affine`), the new kinds included. |
| `client-core` | Waves setup and display, computer ships' pilots, the wave's line and sound, and the editor's tools. Computer ships' controls go through `BotInput` and `TickInput` (`GameMatch.java:159-167`; FX_R12.01). The same `enemyShips` list goes to `MatchSetup.ships` and to `Bots.computer`. |
| `client-gdx`, `desktop` | **Production code unchanged.** Only the test `RenderProbe` and the probe level changed. |
| Build | `build-logic` adds the `slow` tag and the `slowTest` task, part of `check` (`0008`, `0063`). It is used by two new tests only, `BotLadderTest` and `EnemyLadderTest`; no existing test moved there.<br>`archtest`, `ArchitectureRules`, `tools/hooks/`, the root dependency table and the module build files are unchanged.<br>No `@Disabled`, assumption, suppression or `spotless:off` was added. |
| Docs | ADRs 0062–0066 are present. `granssnitt.md` and `moduler.md` follow on most points; the gaps are in N7. |

## FX_R18.25, commit by commit

- **Every commit that changes an `api` package or format code carries a decision note.** The script went over all 28 commits, each against its first parent:
  - 17 touch `*/api/*.java` or `format/src/main`;
  - all 17 touch `docs/adr/`.
- **`granssnitt.md` lags in five of them.** It is not updated in the same commit in `f267f00`, `c279db9`, `a5b1387`, `8a65806` and `9a9d795`. It is caught up later (N7).
- **Four merges had conflicts.** `8d71ddb`, `1302822`, `877ce13` and `328fa54` had 8, 6, 2 and 2 conflicting files, so they were finished with `git commit`, which runs the hook. I assume this; I did not see it.
- **The last merge, `9a6a186`, was clean.** Its tree equals what git merges by itself, so no hook ran on it (N6). My `quick` runs are of that tree.

## What W5 froze, and what W6 did to it (`0064`)

| Frozen item | At `9a6a186` |
|---|---|
| Level format 5 | Changed only by version 6, with a migration and a version 5 sample that a test reads. `LevelDef` keeps its 27- and 30-component constructors. No bound of `LevelChecks` was loosened or removed. `MODES` gained `waves` in version 6. |
| Tuning format 5 (84 names) | Version 6, with a migration and a version 5 sample. Every one of the 84 names keeps its shipped value; 11 names are added. |
| Ship format 3 | Unchanged. Four new class files, all of version 3. |
| Records 1, profiles 1, `HomeFiles` | Unchanged. |
| Weapon format 2 | Version 3, with a migration and a version 2 sample. The old 16-component constructor is kept. |
| `sim.api`, W5's additions | `RaceStatus`, `GatePassed`, `EquipmentChanged`, `DamageCause.ZONE`, `WorldView.race`/`gates`, `Pilot.rounds` and `Ability.item` are unchanged. `MatchSetup` gained a record component and `ShipStatus` three; both are decided in a note (N9). |
| The contract of `Simulations.check` | Holds by my probes: 386 variants and the file walk, with no throw. The one throw I found comes from a weapon file, not a level (N5). The Javadoc lags (D1). |

## W5's gate guards on W6's fields and objects

| Guard | On W6 |
|---|---|
| **No number beyond 1,000,000, none but 0 below 0.000001** | **Holds by construction.** The reflective walk in `LevelChecks.finite` visits every record and list, so stars, turrets, pickups, containers, mines, computer ships, paths and waves are bounded. My probe saw NaN, ∞, ±1e300 and 1e-300 refused in every W6 field, and 1e6 and 1e-6 accepted and played clean. **Not guarded by a test for most of W6's fields** (D2). |
| **The check never throws** | **Holds for every level I tried** (above). P1 shows a test guards the one hole the earlier review found. |
| **A wrap into a wall is held at the edge** | **Holds** (`World.java:574-592`): ships, computer ships at their class's radius, and every loose object. `WrapHold` showed it for a container of radius 20. The seam *check*, which is advice since W5, judges fewer radii than W6 brought (N4). |
| **The grid** | `Walls` is unchanged since the W5 gate. The turret uses the grid. Laying a mine, and a ship growing after a pickup, scan every edge (N12). |
| **The editor rounds near-zero numbers** | The tools' points, turns and velocities, W6's kinds among them, go through `Affine` and `Snapping.tidy`. |

## The earlier W6 reviews' notes, now

| Review and note | Now |
|---|---|
| Bots B1–B3, N2, N3, N4, N8 | **Done.** I ran the ladder on this commit (above). The null aim is fixed, and so are `moduler.md`, the `lookAhead` ceiling and the ADR's wording on recordings. Both Javadoc sentences, `Bots.duel @param ship` and `AIM_LOCAL`, are correct now. The Waves mode is named explicitly where a bot's kind is chosen (`DuelSetup.java:129`). |
| Bots N1 (null in a list, in the library's words) | **Open, and wider.** It now also covers W6's seven new lists, a path's points and a wave's groups (N5). |
| Bots N5 (numbers in code), N6 (`ONE_STEP` repeats the step), N7 (`doing()` for the tests), N9 (`ai.api` shows `format` types) | **Open,** unchanged. `ComputerBot.pilot()` joins N7. |
| Enemies B1–B4, N2, N3, N5, N10 | **Done.** The null behaviour is fixed (P1 shows it guarded), and so are the pilot after a wave with no pause, "slot", the unused constructor, the Waves' one team, respawns after the waves, and a consumer for `WaveBegan`. `AWAITING_TOOLS` is gone. |
| Enemies N1 (`MatchSetup` frozen) | **Recorded** in 0065's addendum (N9). |
| Enemies N4 (`Combat.MINE_GAP`), N6 (the level by a second channel, and `Bots.computer`'s undocumented `IllegalStateException`), N12 (static arrays: `BotsV1ToV2`, `TuningV5ToV6`, `LevelV5ToV6`) | **Open,** unchanged (N11). |
| Enemies N9 (`session` row, `Replay` row) | **Open** (N7). |
| Tools B1, N2, N3, N5, N7 | **Done.** `EnemyDef.uses` is used by the simulation, the editor and the panel, and a test ties them together. |
| Tools N1, N4, N6 | **Open,** as 0066's addendum says. |
| Tools N8 (`check` red) | **Open** (N13). |

## Findings

### D1. Defect: the frozen check's and the match's Javadoc does not say what W6 made them do

**What and where:**

- **`Simulations.check(LevelDef, TuningSet, int)`** (`Simulations.java:14-37`). Its list leaves out W6's level-wide check, `LevelRules.references` (`LevelRules.java:121-174`, called at `:273`): a computer ship's path, zone or escort must exist and belong to its behaviour; a ship's group must be sent by a wave; and a wave's group must have ships.
- **`Simulations.check(MatchSetup)`** (`:42-53`) names only "a level not made for the match's mode, and a ship class or a turret that carries a weapon the match does not have". It leaves out:
  - the Waves' players on more than one team (`LevelRules.java:61-70`);
  - a race without gates;
  - all of `computerShips` (`:180-246`): a class missing from `MatchSetup.ships`, a weapon the class carries but the match lacks, a computer ship's place, gravity against its engine, and level A with the computer's slots.
- **`Simulations.create(MatchSetup)`** (`:58-60`) says "one ship per pilot". It no longer says what the world holds: the computer's ships come in slots after the pilots'.
- **`SimEvent.MatchOver`** (`SimEvent.java:246-253`) says the match ends when "one team is left …, none is, or the time is up", and that `-1` is a draw.
  - In the Waves, `-1` means the players lost (`EnemyWaves.java:99`).
  - The race's ending (W5) is not described either.
- **Lesser:** `Bots.computer` (`Bots.java:41-66`) does not say that its bot throws `IllegalStateException` (`ComputerBot.java:96`, `:103`). It throws when given a player's slot, or when `ships` lacks the class the level names. Nor does it say that `map` must be the level of the match (earlier N6).

**Why it matters:**

- `0064` froze the check's contract, and its D2 asked that the Javadoc say what the code does.
- The editor lists this check's problems as the builder's guide (`0065`, `0066`).
- A client written from the Javadoc (W10's network, a replay viewer) would show a lost Waves match as a draw.
- The working rule is that a public interface is understandable without its implementation.

**Fix:** extend the three Javadoc texts and `MatchOver`'s. Say there what `-1` means in each mode, or add a separate "players lost" value by a decision note. Add the two throws and the `map` condition to `Bots.computer`.

**Rule:** none for wording.

### D2. Defect: W5's number guards reach only part of W6, and the half that plays a level has never run

**What and where:**

- **`ExtremeNumbersTest`'s play half never runs.**
  - **What the test does:** for every numeric field and value, it plays the level for half a second if `Simulations.check(setup)` is empty (`ExtremeNumbersTest.java:131`). This is the guard against a ship at NaN (W5 round 2, D3).
  - **Why it never plays:** the base level places one object of every kind at (1500, 1500) (`:168`). The loose object, container, turret, pickup and mine, a start point and a gate then lie inside the wall and the planet placed there. `ExtremeBase` lists 14 problems, with or without the computer ship. No single-field change clears them all.
  - **Shown:** with `played()` made to fail at once (P2, P3), the test passes, both at `9a6a186` and at `fdbd3c4`. So this predates W6. In W6 the test also:
    - gives `MatchSetup` no ship classes, so a computer ship would be refused anyway;
    - never tries the mode Waves;
    - skips a star's fields, since the placed body has no star and `RecordFields.with` refuses `star.heat` then; I read this, not ran it;
    - never visits the waves, since they are not a list of points.
- **`NumbersTest`'s million-and-millionth walk covers too little.** It walks only the shipped levels (`NumbersTest.java:59-64`). I counted: none of them holds a star, turret, pickup, container or mine. Only Vågbrytaren brings computer ships, a path and waves.

**Why it matters:**

- The freeze of level format 5 rested on these two tests (`0052`, `0064`), and W6 is about to freeze format 6 on them.
- Today the bound holds by construction. My probe played W6's extremes clean.
- But nothing in the build would notice a W6 change that made an accepted value break the simulation. For example, a division by a turret's turn rate, a star's reach or a wave's pause.
- A test that is believed to guard something it never reaches is worse than none: the W5 gate report counts it as a guard.

**Fix:**
- **`ExtremeNumbersTest`:**
  - place the base objects apart, in free places, or start from a shipped level with one object of each kind added where it fits;
  - give `MatchSetup` `PLAY.ships()`, and try `MatchSetup.WAVES` on a level for it;
  - make one body a star;
  - **assert how many cases were played**, so that a dead branch fails.
- **`NumbersTest`:** add a version 6 sample to the walk with every W6 object, for example `format/src/test/resources/levels/v6/minimal.json`, which has a star, a turret, a pickup, a container, a mine, computer ships and a path. Add one with waves.

**Rule:** a test that does something only when a check passes must count the times it did it and assert a minimum. A source-reading test in `archtest` could find `if (…check(…).isEmpty())` in tests that make no such assertion.

### N1. Note: a turret may be given a weapon that lays mines, and fires inert shots of it

- **What:** `LevelRules.java:76-86` only asks that the turret's weapon is in the match. `Turrets.step` fires a shot of whatever weapon it is given (`Turrets.java:134-150`); it has no branch for `laysMines()`. `MineTurret` gave both probe turrets `mine`:
  - the check returned no problem;
  - in 20 s the turrets fired 10 shots of 0 damage, which live 45 s, push what they meet and never explode (`explodes()` is false for a mine weapon).
- **Why it matters:**
  - Neither 0062 nor 0065 says what this combination means.
  - FX_R07.04 asks that a level hold only what has an effect.
  - It is cheap to settle before weapon format 3 and level format 6 are frozen.
- **Fix:** refuse it in the match check, naming the turret's `weapon` field, or define a turret that lays mines.
- **Rule:** a `sim` test that tries every shipped weapon in a turret and expects a mine weapon to be refused.

### N2. Note: a pickup's weapon is not checked against the match's weapons

- **What:** `ProbeW6` accepted `pickups[0].weapon = "ingen-sådan"`, with rounds 2, in both checks; a turret's weapon is checked (`LevelRules.java:76`). Such a pickup gives no rounds, and when rounds are all it holds it gives nothing, though it is taken and gone.
- **Why it matters:** this is the same consistency as for turrets (FX_R07.04). The editor will not tell the builder.
- **Fix:** in `check(MatchSetup)`, as for turrets.

### N3. Note: a path's points may lie outside the field

- **What:** `ProbeW6` accepted path points at x −1 and x 1,000,000. Every other placed thing must lie in the field (`LevelRules.placement`).
- **Why it matters:** a ship told to fly there flies into the edge. The builder is not told.
- **Fix:** check path points against the field in the simulation's check, or at least warn in the editor.

### N4. Note: the seam check on a wrapping level judges fewer radii than W6 brought

- **What:**
  - **Which radii it judges:** the players' largest ship and each loose object's radius (`LevelRules.java:337-347`).
  - **Which it does not:** containers, mines, and the computer's ship classes, which may be larger than the players' (`enemy-bomber` 9 e against the Fighter's 6 e).
  - **Seen:** `WrapHold` built a wall band 13–15 e below the top edge, and the check accepted the level. A container of radius 20 crossing there was held at the bottom edge by `World.across` instead of coming in.
- **Why it matters:**
  - No object is trapped: the simulation's hold is the guard since W5, and the seam check is advice.
  - But the check's Javadoc says it judges seams "for a ship or a loose object", and containers are loose objects (0062).
- **Fix:** add the containers' radii, the tuning value `mine.radius`, and the radii of `MatchSetup.ships` to the radii judged.

### N5. Note: weapon format 3 is new and unfrozen; a weapon's id may be null, and a null list is refused in the library's words

- **What:**
  - **A null id:** `DataChecks.weapon` checks no `id`. Since weapon format 1, `"id": null` has been read (`ProbeW6`).
    - `NullWeapon` then ran `Simulations.check(MatchSetup)`, which threw `NullPointerException` in `Ships.shotMass` (`Ships.java:323-330`).
    - Weapons are the game's own files, so this is not a player's file breaking the game. But the check that "never throws" throws on it.
  - **No number bounds:** the levels' bounds do not apply to weapons, so `life`, `maxLive` and `muzzleSpeed` have no ceiling.
  - **A null list:** `"turrets": null`, `"paths": null`, a null path point or a null wave group is refused, naming no field. The message is "Cannot construct instance of `…LevelDef`, problem: Cannot invoke "java.util.Collection.isEmpty()" because "coll" is null" (earlier N1, now on W6's lists).
- **Why it matters:** tightening a frozen format needs a new version (`0064`). Weapon format 3 is the cheap moment.
- **Fix:**
  - require a non-empty `id` in every data format that has one;
  - decide whether weapons get the levels' number bounds;
  - put the library's words for a null list into the field's name (`JsonCodec`).
- **Rule:** the null walk proposed in the earlier reviews: every field of every shipped file and sample set to `null` must give a `FormatException` naming the field. Run the same walk in memory through `Simulations.check`, with the match's weapons and classes included.

### N6. Note: a merge without conflicts is committed without the hook

- **What:** `tools/hooks/` has no `pre-merge-commit` hook, so `git merge` without conflicts runs neither `quick` nor the decision-note check. `9a6a186` is such a merge: its tree equals `git merge-tree`'s. `commit-msg` accepts any message while `MERGE_HEAD` exists.
- **Why it matters:** CLAUDE.md's rule 2: every commit is tested. Here no harm came of it: the merged side changed only a test and two documents, and my `quick` runs are of this tree.
- **Rule:** a `pre-merge-commit` hook that runs `pre-commit`, and a case in `tools/hooks/test-hooks.sh` showing it refuses an untested merge.

### N7. Note: the documents lag in small places

- **`granssnitt.md` not updated with its `api` change:** five commits that change `api` (`f267f00`, `c279db9`, `a5b1387`, `8a65806`, `9a9d795`) did not update `granssnitt.md` in the same commit, as CLAUDE.md's table asks. Later commits caught up.
- **"Lab and duels":** `moduler.md`'s `session` row and `granssnitt.md`'s `Replay` row still say recordings are of the flight lab and duels. Races and the Waves are recorded too (earlier N9).
- **Lab scenes:** `moduler.md`'s `lab` row says eleven scenes. `Lab.java` lists twelve since `ObjectsScene` (`9e9fad6`).
- **Status column:** `granssnitt.md`'s status for `MatchSetup` and `ShipStatus` says neither that W5 froze them nor that W6 changed their shape (N9).
- **Rule:** a test that reads `granssnitt.md` and requires every public type of every `api` package to be named in it. Its message should say which type is missing.

### N8. Note: decision notes were rewritten after the commit that made them

- **What:** `docs/adr/README.md` says a note is not changed afterwards: what is added comes as a dated addendum, and only the status line may change. Yet the body text of three W6 notes was replaced after their first commit. Comparing each note's first version with its version at `9a6a186`, outside the status line:
  - 0062 was changed in six later commits; two of its first lines are gone, among them the "not yet part of the game" sentence;
  - 0063 was changed in `9a9d795`, whose addendum says "Reworded above"; five of its first lines are gone;
  - 0065 was changed in four later commits; two of its first lines are gone.
- **Why it matters:** the note is the record of what was decided when. If it is rewritten, the commit history is the only record of that.
- **Fix:** either let the README say that a note grows until its wave's gate, or keep to addenda.
- **Rule:** `pre-commit` refuses removed lines in an already committed `docs/adr/*.md`, outside its status line, unless the README's exception applies.

### N9. Note: two frozen records changed shape; the W6 freeze should restate them

- **`MatchSetup`:** it gained the component `ships`, and its seven-argument constructor is kept. 0065's addendum decides this.
- **`ShipStatus`:** it gained `massChange`, `sizeChange` and `changeLeft`, and its old canonical constructor was not kept. 0062 decides this, and 0064 admits 0062 as a whole.
- **`BodyState` and `FreeBodyState`:** they changed too; they are view records under the W4 freeze (`0055`).
- **`ShotState.owner`:** its −1 now also means a turret's shot.

None of these is an addition in `0034`'s sense; all are decided in notes. The customer's signature on W5 would freeze shapes that no longer exist. The W6 gate's freeze should name these records as they are now.

### N10. Note: an event and a field with no consumer in the game

`SimEvent.PickedUp` is read only by tests; no sound or line tells a player of it. `ShipStatus.changeLeft` is read only by tests. They are output of the simulation, not code in advance. Whether taking a pickup should be heard (FX_R15.02) is for the requirements review.

### N11. Note: open from earlier W6 reviews

These are unchanged; the table above gives each:
- the null list in the library's words (N5 here);
- numbers in the bots' code;
- `ONE_STEP`;
- `doing()` and now `ComputerBot.pilot()`, public in `internal` for the tests;
- `ai.api` naming `format` types;
- `Combat.MINE_GAP`;
- the level given to `Bots.computer` beside `WorldView`;
- `static final` arrays in `format.internal`;
- the editor's N1, N4 and N6.

### N12. Note: the cost of very large levels grows with W6's objects too

- **The level-wide check:** `references` compares every computer ship with every other (`LevelRules.java:121-174`). With 20,000 ships (4.8 MB) the check took 5.0 s; with 1,000 ships, 0.17 s (`ManyEnemies`).
- **The match check builds the wall grid twice** when the level has computer ships (`LevelRules.java:199`, `:275`). The second build comes after the first is unreferenced, so it is time, not memory.
- **Two new places scan every wall edge** rather than the grid: laying a mine (`Combat.java:206-207`), and a ship waiting to grow after a pickup (`World.java:387-388`). The first runs per attempt, the second per step.
- No own level comes near these sizes; this is the class of W5's N23. A size limit on an own level's file would cover it.

### N13. Note: `check` is red by 0066's account, and `w6` has moved past the reviewed commit

- **`check` is red:** 0066 says `./gradlew check` fails the render tests of `editor.png` and `lab-screen.png`, whose references were not renewed. `pre-push` runs `check`. I did not run it. This is for `bildgranskare` and a `golden` commit.
- **`w6` has moved on:** since `9a6a186`, `w6` has gained `bc7bcb3`. Its file list shows Vågbrytaren's starts moved, a change in `LevelMarks`, and a test; no `api` or format code. I did not review it. It changes the level that `EnemyLadderTest` plays, so 0065's table was measured on the level as it was before.

## Rules proposed, in short

| Finding | Rule |
|---|---|
| D2 | A test that plays only when a check passes asserts how many it played. `ExtremeNumbersTest` plays W6's kinds and the Waves with `PLAY.ships()`. `NumbersTest` walks a version 6 sample with every W6 object. |
| N1 | A `sim` test: a turret with a weapon that lays mines is refused. |
| N5 | The null walk over every format, from files and in memory through `Simulations.check`, with weapons and classes. |
| N6 | A `pre-merge-commit` hook that runs `pre-commit`, with a case in `test-hooks.sh`. |
| N7 | A test that every public `api` type is named in `granssnitt.md`. |
| N8 | `pre-commit` refuses removed lines in a committed decision note outside its status line. |

## What the W6 gate should freeze (proposal)

Frozen once the customer signs the W6 gate. As before, a later wave changes a frozen item only by a new version, with a migration and a file in the old version, or by what `0034` counts as additions.

| Item | What exactly | Before freezing |
|---|---|---|
| **Level format 6** | **Fields:** every field at the gate: W5's, plus `BodyDef.star`, `turrets`, `pickups`, `containers`, `mines`, `enemies`, `paths` and `waves`.<br>**Value lists:** `EDGES`, `FUELS`, `MODES` (duel, race, waves), `ROLES`, `PadDef.SERVICES`, `EnemyDef.BEHAVIOURS`, and which field a behaviour names (`EnemyDef.uses`, `NAMING_FIELDS`).<br>**Bounds:** those of `LevelChecks`. W5's, plus a star's heat above 0 and reach within 100,000; a turret's view above 0 and at most 360° and its turn rate above 0; a blast above 0 and at most 20,000; a trigger above 0 and at most 1,000; a mass change of 0.25–4 and a size change of 0.5–2; a pause of 0–600 s; ids unique across every object; `nr-` kept for turrets, containers and mines. | **D2.** The customer's answers to 0065 Q1 (endless waves) and 0066 Q3 (a group by class and count), which would change the format. Or the decision that they come with level format 7, which W7's events and missions bring anyway. |
| **Tuning format 6** | 95 names: the 84 of version 5, plus `mine.radius`, `mine.mass`, `mine.hull`, `explosive.reachPerImpulse`, `explosive.waveTrigger`, `turret.radius`, `turret.mass`, `turret.aimTolerance`, `pickup.radius`, `pickup.changeTime` and `waves.bannerSeconds` | — |
| **Weapon format 3** | `mine` (`LaidMineDef`: `trigger`, `anchored`, `arming`), with the meanings 0065 gives the other fields for a weapon that lays mines | **N5**: a required id, and whether weapons get number bounds. **N1**: a turret with such a weapon. |
| Ship 3, records 1, profiles 1, `HomeFiles` | As frozen at W5 | — |
| **`sim.api`, W6's additions** | **The slot order:** the players' slots first, then the computer's (`TickInput`, `WorldView.shipCount`).<br>**`MatchSetup`:** `WAVES`, `ships`, `waves()`.<br>**`WorldView`:** `enemy`, `waves`, `pads`, `pickups`, `turretCount`, `turret`.<br>**New records:** `TurretState`, `WavesStatus`.<br>**`BodyState`:** `heat`, `heatReach`, `star()`.<br>**`FreeBodyState`:** `kind` (`Kind`), `anchored`, `team`, `trigger`.<br>**`ShipStatus`:** `massChange`, `sizeChange`, `changeLeft`.<br>**`ShotState.owner`:** −1 for shrapnel and a turret's shot.<br>**`SimEvent`:** `TurretFired`, `PickedUp`, `WaveBegan`, `DamageCause.STAR`, and what `MatchOver.winner` means in the Waves. | **D1.** |
| **The contract of `Simulations.check`** | Unchanged: for any level and match it returns a list and does not throw. Its Javadoc lists what it checks. | **D1**, and N5's weapon id. |
| **`Bot`** (`ai.api`) | `decide(WorldView, int)`: one input per step from the view. Unchanged since W3, and what `BotInput` and W10's host depend on. | — |

**Not frozen:**

- **`Bots` (the factories).** W7's missions give tasks, and `Bots.computer`'s `map` may give way to `WorldView` queries (earlier N6).
- **The bots' data format (`BotsDef`, version 2).** It is the game's own file, not among a recording's checksums, and W7's tasks may add values. It is like the texts.
- **`editorcore.api`, `EditorSession`, `GameSession`, `LabSession`.** Not frozen, as at W5 (`0058`, `0064`).
- **The recording's setup line and its slot count.** Recordings are bound to the build that made them (`0050`), so they need no freeze of their own.

Already frozen and only added to: `AudioPort` and `Sound`, with `Sound.WAVE` as an addition under `0034`.

## Verdict for the gate

`9a6a186` keeps W6's architecture sound. No Obstacle.
- **Boundaries and determinism hold.** The modules keep their boundaries; the deterministic modules hold their rules, and `archtest` passes. Every commit that changes an interface or a format carries its decision note. No rule was weakened.
- **The W5 freeze was kept.** Every frozen format changed only by a new version, with a migration and an old-version sample.
- **The W5 gate's guards hold on W6's new objects.** I saw this by probing:
  - the bound on numbers holds;
  - the check did not throw for any level I gave it;
  - the hold at the wrapping edge holds;
  - the grid is unchanged.
- **Both ladders pass on this commit.**

Two Defects remain, both cheap and both conditions for freezing what this gate is to freeze:
- **D1:** the Javadoc of the frozen check, of `create` and of `MatchOver` must say what W6 made them do.
- **D2:** the number guards must reach W6's fields, and `ExtremeNumbersTest` must actually play. Its play half has been dead since W5.

Before weapon format 3 is frozen, two choices should be made: whether a weapon must have an id (N5), and what a turret with a mine-laying weapon does (N1). The Notes may follow in later waves if the gate report lists them. Once D1 and D2 are fixed, and a decision note states the freeze proposed above, the gate can pass for my part.
