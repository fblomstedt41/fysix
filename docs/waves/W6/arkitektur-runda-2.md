# W6 gate review: architecture, round 2

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-03. Commit: `f09a0e5`, against round 1's commit `9a6a186`. Scope:
- the fixes of round 1's D1 and D2 (`9299d37`);
- the gate fixes since then (`git log 9299d37..f09a0e5`, 18 commits, one of them a merge);
- the freeze draft `w6-adr-0069-draft.md`, which is to become `docs/adr/0069`.

This report is the only file I wrote. I changed no code, test, data or document in the repository and committed nothing. I built, planted and probed only in a private `git clone --shared` in the session's scratchpad, and restored it afterwards. `w6` has gained `9908d19` since `f09a0e5`: a reference image, its render test and the image review's document. I did not review it, since it touches no interface or format.

Severities: **Obstacle** (Hinder: the gate may not be passed), **Defect** (Brist: to be fixed in this wave), **Note** (Notering).

## Verdict

**I found no Obstacle.**

**D1 and D2 are fixed.**
- **D1:** the contracts of `Simulations.check`, `create`, `SimEvent.MatchOver` and `Bots.computer` now say what W6 made them do. Three small omissions are left (N1).
- **D2:** `ExtremeNumbersTest` now plays. In my run it played 91 cases in each of duel, race and the Waves. `NumbersTest` reads a level with every W6 object.

**The gate fixes keep the architecture sound.**
- Every commit that touches an `api` package or format code carries a decision note.
- The new code keeps to `StrictMath` and level order, and adds no statics but constants and no public types.
- `Stranded` is shared by the race and the Waves, and both put its count in their state sums.
- The two `DuelBot` fixes add no number to the code.
- Five planted faults in the fixes were each caught by a named test.

**23268eb needs no new version.** My differential walk read 62 files before and after the change. The only file newly refused is a weapon file whose `id` is null, and that holds in all three weapon versions. Lists given as null are now named; nothing else that was read before is refused.

**Two new Defects.**
- **D3:** the same walk found that null in a text or record field still escapes the readers as a `NullPointerException`, in five formats. In memory, the frozen `Simulations.check` throws on such a level, and on a Waves match with a nameless ship class. This is older than W6. But the freeze is about to restate "never throws", and FX_R19.10 and FX_R19.05 are marked done. A player's settings file with `"language": null` stops the game from starting.
- **D4:** the freeze draft says W7 needs no level format change and that doors and cargo mean level format 7. The W7 branches do otherwise:
  - they add the mode `mission`, doors, cargo, and `anchored` and `resets` to level format 6, without a new version;
  - they give `MatchSetup` two more components, and `FreeBodyState.Kind` a fifth constant.

  As drafted, 0069 would freeze shapes the next wave has already changed. It also cites notes that are not on the W6 branch.

**For my part the gate can pass** once:
- D3 is fixed;
- 0069 is corrected as listed below and decides how W7's changes come in.

## What I ran and what I only read

**Run by me (in the clone at `f09a0e5`):**

- **`./gradlew quick --rerun-tasks --no-build-cache`:** BUILD SUCCESSFUL, 85 of 85 tasks run, in 1 min 35 s.
  - **Load:** the machine's load average was 57 when the run started and 107 when it ended, from other reviewers' builds. The time says nothing about the 90 s limit.
  - **Tests:** 884, with 0 failures, 0 errors and 0 skipped. By module: sim 302, client-core 279, editor-core 79, format 62, ai 54, session 32, archtest 27, kravtool 14, lab 13, client-gdx 10, desktop 9, testkit 3.
  - **`kravCheck`:** 409 requirements, 145 done, 221 cited by tests.
  - **Slowest test:** `ExtremeNumbersTest` took 12.0 s (N2).
- **The null walk, `NullWalk`:** a probe compiled against the format classes.
  - **What it does:** for 62 files it sets each field (one per shape) to `null`, and the first entry of each list, then reads the file with its reader. The files are the 12 shipped levels, the level samples v1–v6, the tuning (shipped and v1–v5), the ships, weapons, rules, settings, bots, texts, records and the 15 sounds. That is 3,336 cases.
  - **Before and after:** it ran once with the format classes of `08c478a`, the commit before `23268eb`, compiled with `javac`, and once with `f09a0e5`'s. Then I compared the outcomes.
  - **Profiles:** a separate run read a profiles file I made from the shipped settings.
- **`NullLevel`:** a probe that makes levels in memory with one reference field set to `null`.
  - **Which fields:** every field of the level, of the first entry of each list, and of nested records. The levels were the shipped ones and `levels/v6/everything.json`.
  - **What it ran:** `Simulations.check(level, tuning, 2)`, and `check(MatchSetup)` for each mode the level names, with the shipped ship classes and weapons.
  - **Counts:** 407 variants; 253 were refused by a record's constructor, and 154 were checked.
- **`NullShip`:** the shipped Vågbrytaren in a Waves match, with one class of `MatchSetup.ships`, or the pilot's class, given the id `null` or `""`.
- **Two temporary tests in the clone, removed afterwards:**
  - in `client-core`: the game opened with a player's `settings.json` whose `language` is `null`; and with an own level whose `edge` is `null`, opened in the game and then in the editor;
  - in `editor-core`: `ExtremeNumbersTest` with a count of the matches played per mode and a list of the fields it visits.
- **Planted faults,** each restored with `git checkout`:

  | Fault | Caught by |
  |---|---|
  | `JsonCodec.java:90`, the call to `nulls` removed | `FormatsTest.aListOrAnEntryOfOneGivenAsNullIsRefusedNamingIt` |
  | `DataChecks.java:94`, the weapon id check removed | `FormatsTest.aWeaponWithoutANameIsRefusedNamingItsId` |
  | `LevelRules`, the refusal of a turret with a mine-laying weapon switched off | `TurretTest.aTurretGivenAWeaponThatLaysMinesIsRefusedAndEveryOtherShippedWeaponIsTaken` |
  | `LevelRules`, the path-point check switched off | `ComputerShipTest.aPathsPointOutsideThePlayingFieldIsAProblem` |
  | `EnemyWaves.stillDry` always false | `ComputerShipTest.aPlayerLandedWithAnEmptyTankInTheWavesComesBackAtItsStartWithItsLives` |

- **Scripts:**
  - FX_R18.25 over the 18 commits, each against its first parent;
  - greps of the added production lines for `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, `Random`, `Thread`, `parallel`, clocks, `hashCode`, non-final and array statics, `float`, `sort`, `Comparator`, `Locale`, `System.out`/`err` and `printStackTrace`;
  - greps of all added lines since `9a6a186` for `@Disabled`, `@Tag`, assumptions, `@SuppressWarnings` and `spotless:off`;
  - diffs of the build, rule and hook files since `9a6a186`;
  - the tuning names, version 6 against version 5 and against the W5 gate's file;
  - the shapes on the W7 branches (`w7` at `1ebb86c`, and `worktree-agent-a2a757f4b33fc2e61` at `d68af2d`), read with `git show` in the main repository without checking anything out.

**Read, not run:**
- **Commit diffs:** of every commit in scope.
- **Code:** `Simulations`, `SimEvent.MatchOver`, `Bots`, `WorldView`'s W6 queries, `MatchSetup`, `JsonCodec`, `DataChecks`, and `LevelRules` (`problems(MatchSetup)`, `references` and `computerShips`). Also `Computers`, `Respawns`, `Mover.leaveWall`, `Turrets.meeting`, `Combat.layMine`, `Bodies.inPathOf`, `Stranded`, `EnemyWaves` and `Race.check`.
- **Client code:** `SettingsStore`, `ProfileStore`, `BestTimes`, `GameFlow`'s own-level loading, `EditorModel.open` and `DesktopLauncher`.
- **Decision notes:** 0064, 0055's freeze list, 0034's rule on additions, and the 0065 addenda of the gate fixes.
- **On the W7 branches:** 0067, and 0068 on the worktree branch.
- **Documents:** `granssnitt.md` and `moduler.md`.

**Not checked:**
- **Not run:** `./gradlew check`, the render tests, `labb`, `slowTest`, `perf`, `soak` and `smoke`.
- **Not measured:** the cost of `Mover.leaveWall` (N4).
- **Not seen or heard:** the window, the sounds, and whether the fixes play well.

## D1 and D2: fixed?

| Round 1 | Now |
|---|---|
| **D1** `check(LevelDef, …)` | **Fixed.** The list names the computer ships' references and, since `e4588b3`, a path's point outside the field. |
| **D1** `check(MatchSetup)` | **Fixed in substance.** It names: the Waves' one team; a computer ship's class, weapons, place, engine and the room round its place; a turret with a mine-laying weapon; and a nameless weapon reported alone. **Not yet named** (N1): a race without a gate (`LevelRules.java:70`), and level A counted with the computer's slots (`:221`). |
| **D1** `create(MatchSetup)` | **Fixed.** The computer's slots come after the pilots', and a group's ships come in with their wave. |
| **D1** `MatchOver` | **Fixed for the Waves.** −1 is the players' loss there. **Still not described** (N1): how a race ends, which is when all racers finish, the first one does in `race-first`, or the time runs out, and the winner then. |
| **D1** `Bots.computer` | **Fixed.** The `IllegalStateException` and the `map` condition are documented. |
| **D2** `ExtremeNumbersTest` | **Fixed.** Objects are placed apart, a body is a star, and a computer ship comes in with a wave. `MatchSetup` gets `PLAY.ships()`, and all three modes are tried. **Measured:** 625 cases, 273 played, 91 in each of duel, race and the Waves. 91 fields are visited, `bodies.star.heat` and `.reach`, turrets, pickups, containers, mines, enemies and path points among them. A minimum is asserted, but only on the total (N2). |
| **D2** `NumbersTest` | **Fixed.** It walks `levels/v6/everything.json`, which holds a star, turrets, pickups, containers, mines, a computer ship on a path and a wave. |

## The gate fixes

| Commit | What I checked | Result |
|---|---|---|
| All 18 | FX_R18.25 | **Holds.** The five commits that touch an `api` file or format code (`9299d37`, `b435315`, `23268eb`, `e4588b3`, and the merge `caaffaa`) each touch `docs/adr/`. Since round 1 every change to a decision note is an added line; none was rewritten. |
| All | Build and rules | **Unchanged.** No build file, `build-logic`, `archtest`, hook or Gradle file changed since `9a6a186`. No `@Disabled`, assumption, suppression or `spotless:off` was added. |
| All | Determinism | **Holds.** Every added production line in `sim`, `format` and `ai` uses `StrictMath`. No `HashMap`, `HashSet`, `Set.of`, `Map.of`, clock, thread or randomness was added. The new statics are `static final` ints (`Respawns.DIRECTIONS`, `Turrets.NEWTON_ROUNDS`, `Stranded.DT`). `JsonCodec.nulls` walks record components in declaration order and a JSON object in its text's order. |
| `23268eb` | Format change | Below. `granssnitt.md` was updated in the same commit (the `WeaponDef` and `Formats` rows). |
| `e4588b3` | N1, N3 | **Done.** The turret's weapon is refused in `check(MatchSetup)`, which the editor runs per mode (`Checks.java:119`). A path point outside the field is refused in `check(LevelDef, …)`. Both are caught when planted (above). |
| `2260ac6` | `Stranded` | **Sound.** It is package-private and used by `Race` and `EnemyWaves`. The race's behaviour and the place of its count in the race's sum are unchanged. The Waves' sum now mixes in each player's count. `World` asks the race first and the Waves second; only one of them is on in a match, so the order decides nothing. |
| `cf24d12`, `b435315` | Push aside and room | **Sound.** `Respawns.aside` queries the wall grid and uses `StrictMath` for its 32 directions. The check's room rule and the push share the same 1 e gap, written as a separate literal in each place (N3). |
| `7977413` | `Mover.leaveWall` | **Sound,** with a new cost noted in N4. It walks the edges the grid gives; ties go to the first in grid order. |
| `925825e`, `08c478a` | Mines | **Sound.** `Bodies.inPathOf` replaces the check's own copy of the rule, so laying and the level's check share it; I read the two as equivalent. An unarmed mine takes no damage from an impact (`LooseCollisions.hurt`). |
| `3f5bde0` | Turret lead | **Sound.** With drag, Newton's method runs in a fixed number of rounds; without drag the old solution is used. The drag comes from the level, not from code. |
| `c0e47ea`, `4fd88e3` | `DuelBot` | **No number in code.** The pad test reuses `aboveColumn`. The reach is the weapon's `muzzleSpeed × shotLife`, from data. "Adrift" means a pull of exactly zero, which is what a body's range gives beyond it (FX_R04.08). |
| All | `internal` and `api`, Javadoc | **Holds.** No new public type or method. The new helpers (`Stranded`, `Bodies.inPathOf`, `circlesStillCentre`, `Turrets.meeting`) are package-private. The internal Javadoc of `LevelRules.problems(MatchSetup)` still describes only W3's checks (N1). |
| All | `granssnitt.md` | **Updated where `23268eb` changed a format.** The Javadoc-only `api` changes needed no row change. Round 1's N7 gaps are still there (N5). |

### Does `23268eb` change which files a format accepts?

**Measured, in all 62 files, old against new:**

| | Before (`08c478a`) | After (`f09a0e5`) |
|---|---|---|
| Read | 509 | 503 |
| Refused with `FormatException` | 2,738 | 2,744 |
| Other exception | 89 | 89 |

- **Newly refused:** six cases, and all are `"id": null` in a weapon file: `bomb`, `cannon`, `mine` and `shrapnel` as shipped, and the v1 and v2 samples. So weapon versions 1, 2 and 3 are all tightened, since the check runs after the migration.
- **Messages:** 403 refusals changed wording, from the library's ("Cannot construct instance of … LevelDef, problem: … "coll" is null") to the field's ("walls: must be a list, not null").
- **No other change:** nothing else that was read before is refused now.

**My judgement:** no new version is needed.
- **Who is affected:** a weapon file is the game's own. Its version 2 is frozen by `0055` (in force) and `0064` (pending the W5 signature).
- **Why such a file was useless:** a weapon without a name can be named by nothing. A ship's weapon may not be blank (`DataChecks.java:58`), nor may a turret's (`LevelChecks.java:290`). A pickup matches the ship's weapon names (`Pickups.java:61`). A null id made the match check throw.
- **Precedent:** `0064` recorded a tightening of this kind (whole numbers) in its freeze row for weapon format 2 instead of making a version.
- **What is missing:** the 0065 addendum decides it, but 0069 should record it the same way (corrections below). Its draft says weapon format 2 "changed only by new versions".

## Findings

### D3. Defect: null in a text or record field escapes the readers and the frozen check as a `NullPointerException`

**What and where, from my runs:**

- **The readers, from files.** 89 of the walk's 3,336 cases end in a `NullPointerException`, not a `FormatException`, in 34 of the 62 files. The profiles run adds three more. It is the same before and after `23268eb`.

  | Format | Field set to null | Where it throws |
  |---|---|---|
  | Level (every shipped level, the v5 and v6 samples) | `edge`, `fuel`, `gravityRole` | `LevelChecks.java:101`, `:103`, `:105`: `List.of(…).contains(null)` throws |
  | Level (the three shipped levels with zones) | `zones[].gravity`, `zones[].current` | `LevelChecks.java:176`, `:185` |
  | Settings (shipped and v1) | `language`, `players[].device`, `players[].steering` | `DataChecks.java:361`, `:340`, `:344` |
  | Profiles | `profiles[].colour`, `.controls.device`, `.controls.steering` | `DataChecks.java:389`, `:394`, `:398` |
  | Rules | `name` | `DataChecks.java:157` |
  | Sounds (all 15) | `wave`, `category` | `DataChecks.java:428`, `:433` |

  The walk also found nulls that are read without complaint. They are not followed further here: a ship's, rule set's or sound's `id`, a tuning value, and a key in the settings.
- **The frozen check, in memory.** `NullLevel` made `Simulations.check` throw 93 times:
  - on levels with `edge`, `fuel` or `gravityRole` null, from both `check(LevelDef, …)` and `check(MatchSetup)` in every mode;
  - on levels with a zone's `gravity` or `current` null.

  W6's own fields did not make it throw. Those null fields reached the checks: `BodyDef.star`, the `id` of each new kind that has one, a turret's and a pickup's `weapon`, and a computer ship's `ship`, `behaviour`, `path`, `zone`, `escort` and `group`. Null lists, and a path's `points` and a wave's `groups`, are refused by the records' constructors.
- **A nameless ship class.** `NullShip`: with one class of `MatchSetup.ships` given the id `null`, `check(MatchSetup)` throws in the Waves. The trace is `Computers.classOf` (`Computers.java:101`), called from `LevelRules.computerShips` (`:249`). The addendum of 2026-12-03 to 0065 knows this ("a nameless ship class made in memory can still make the check throw"). It explains why the *format* was not changed (ship format 3 is frozen). But the *check* can name such a class without any format change, as it now does for a weapon.
- **What a player meets.** Seen in the temporary `client-core` test:
  - **A settings file** in the player's folder with `"language": null`: `GameSession.open` throws, and the game does not start. `SettingsStore` catches only `FormatException` (`SettingsStore.java:44-46`). By reading: `DesktopLauncher` then logs "Programmet stannade på ett fel" and exits (`:61-70`). `ProfileStore` catches only `FormatException` too (`:38-40`), so a profiles file with a null colour should do the same. I read this; I did not run it.
  - **An own level** with `"edge": null`:
    - **In the game:** it opens, and the menu names the level "banor/nollkant.json: null" without its field. `GameFlow` catches every `RuntimeException` for own levels (`:968-977`).
    - **In the editor:** the level is listed, and `EditorSession.open` throws `NullPointerException`. `EditorModel.open` catches only `FormatException` (`:1032-1035`). I did not see what the window then does.

**Why it matters:**

- **The frozen contract is false.** `0064` froze it ("for any level, it returns a list of problems and does not throw"), and the 0069 draft restates it: "never throws, whatever the level or match holds".
- **The reader's contract is broken.** `Formats` says "`FormatException` naming the source and the field", and that reader is about to be frozen with level format 6.
- **Two requirements marked done do not hold** for a null value. FX_R19.10 ("a broken settings, profile or save file shall be set aside and replaced with defaults") and FX_R19.05 ("an error naming file and field, not a crash") are both *klar*. Their status is the requirements auditor's call.
- **Round 1's N5 asked for this walk.** `23268eb` answered it for lists only, and its message says "in every format".

None of it comes from W6; all of it predates the gate fixes. The fix is small and changes no format, since every case it touches is already refused or crashes:

1. **Null-safe checks** that refuse with the field named:
   - in `LevelChecks.structure`, `edge`, `fuel` and `gravityRole` (test for `null` before `contains`), and a zone's `gravity` and `current`;
   - in `DataChecks`, the rules' `name`, the settings' `language`, `device` and `steering`, a profile's `colour`, `device` and `steering`, and a sound's `wave` and `category`.

   Or, once for all of them: let `JsonCodec.nulls` refuse a JSON `null` for every component that is a `String`, an enum or a record, except a named list of the ones that may be null. Those are `BodyDef.star`, `BodyDef.orbit`, `OrbitDef.around` and `WeaponDef.mine`.
2. **In `check(MatchSetup)`:** report a ship class with a null or blank id, as it does for a weapon, and judge nothing more.
3. **A guard in the stores:** `SettingsStore`, `ProfileStore` and `BestTimes`, and `EditorModel.open`, catch any `RuntimeException` from a reader, as `GameFlow` already does for own levels.

**Rule:** add to `format`'s tests the walk my probe ran (`NullWalk`).
- For every shipped file and sample: each field, one per shape, and the first entry of each list set to `null`.
- The reader must either read the file or throw `FormatException` naming the field; any other exception fails the test.
- Run the same walk in memory through both `Simulations.check` methods (`NullLevel`), with the ship classes and weapons.
- Both probes are in the scratchpad (paths at the end) and can be turned into tests as they are.

### D4. Defect in the freeze draft: it misstates W7 and would freeze what the W7 branches already change

**What and where:**

- **What the draft says:** in its "A later change means" column for level format 6: "W7's missions name levels from their own files (`0067`), so they need no level format change. Doors and cargo (W7, `0068`) mean level format 7."
- **What the W7 branches do:**
  - **`0067` on `w7`** (`1ebb86c`) adds a value to a frozen value list, which `0064` defines as a format change. Its status line says: "a new level mode, `mission` (`LevelDef.MODE_MISSION`), in the level format 6, which is not yet frozen". `MODES` is now `duel, race, waves, mission`, and `FormatVersion.LEVEL` is still 6.
  - **`0068`, only on `worktree-agent-a2a757f4b33fc2e61`** (`d68af2d`), grows level format 6 in place: "The level format 6 is not frozen yet … both grow here". It adds `doors` and `cargo` to `LevelDef`, adds `anchored` and `resets` to `FreeBodyDef` and `ContainerDef`, and changes `LevelV5ToV6`. `LEVEL` stays 6 and `TUNING` becomes 7.
- **Shapes the draft freezes that W7 changes:**
  - **`MatchSetup`:** both branches give it `mission` and `difficulty`. They keep the eight-component constructor.
  - **`FreeBodyState.Kind`:** the worktree branch adds `CARGO` to it.
- **References that do not resolve:** neither `0067` nor `0068` is on the W6 branch at `f09a0e5`.

**Why it matters:**

- **The draft is wrong about W7.** It says the opposite of what W7's notes decide.
- **The freeze would already be broken.** The W6 freeze takes force when the customer signs, which may come after W7 is built (the customer's plan builds W4–W9 before the human checks). Frozen as drafted, level format 6 and `MatchSetup` would be changed by W7 without a version.
- **0064 set the precedent.** For the same situation with W6 and level format 5 it said what the next wave's branch must do.

**Fix:** decide it in 0069 (wording below). Either:
- **(a)** freeze level format 6 as at this gate, and require W7's additions to come in as level format 7 with a migration and a version 6 sample; or
- **(b)** leave level format 6, `MatchSetup` and `FreeBodyState.Kind` open until the W7 gate, and freeze now only what W7 does not touch.

The customer chooses.

### N1. Note: three small gaps left by D1

- **`Simulations.check(MatchSetup)`** names neither "a race needs at least one gate" (`LevelRules.java:70`) nor level A counted with the computer's slots (`:221`).
- **`SimEvent.MatchOver`** does not say how a race ends (`Race.check`): when every racer has finished, when the first has in `race-first`, or when the time runs out. The winner is the team of the best finished time, −1 if none finished.
- **`LevelRules.problems(MatchSetup)`'s** internal Javadoc still lists only the W3 checks.

### N2. Note: `ExtremeNumbersTest` asserts a total, not each mode, and costs 12 s

- **The assertion:** `ExtremeNumbersTest.java:108` asserts more than a quarter of the cases played, counted over all modes. With 625 cases that is more than 156. Today 273 play, 91 per mode. If the Waves branch died, 182 would still pass.
- **Rule:** assert a minimum per mode, for example that each mode plays at least a fifth of the cases.
- **The cost:** the test is now the slowest in `quick` (12.0 s under load 57–107). `quick` took 1 min 35 s at that load. Round 1 measured 1 min 12 s at load 1.9, before the test played anything. The limit should be measured again on a quiet machine.
- **Not visited in memory:** a wave's `pause`. `NumbersTest` covers it in the file, and its bounds (0–600 s) refuse the extremes.

### N3. Note: the 1 e gap of a push is written three times

- **Where:** `LevelRules.java:284` (`ship.radius() + 2 * largest + 1`), `:394` (`3 * radius + 1` for a gate) and `Respawns.java:215` (`distance + 1`).
- **What they encode:** the same rule. The check promises room for what the push does.
- **Why it matters:** a change to one literal silently breaks the promise.
- **Fix:** one named constant, used by all three.

### N4. Note: the push-out out of a wall adds a per-step cost for resting objects

`Mover.leaveWall` (`Mover.java:460`) runs `Geometry.inPolygon` over the whole outline of the wall for each edge the circle touches, in every pass of the push-out. A ship or object resting on a wall touches it every step. The cost grows with the wall's number of corners times the objects resting on it. This is the class of round 1's N12. I did not measure it. `./gradlew perf` would show whether FX_R19.02 still holds on a large level.

### N5. Note: round 1's notes that are still open

- **N2:** a pickup's weapon is not checked against the match's weapons.
- **N4:** the seam check's radii do not include containers, mines or the computer's classes.
- **N6:** there is no `pre-merge-commit` hook. `caaffaa` had a conflict, so it was committed through `git commit`; I assume the hook ran, but I did not see it.
- **N7, the documents:**
  - `moduler.md`'s `session` row and `granssnitt.md`'s `Replay` row still say "flyglabbet och dueller";
  - `moduler.md` still says "Elva scener", but `Lab.java` lists twelve;
  - the status column for `MatchSetup` and `ShipStatus` says neither that W5 froze them nor that W6 changed them.
- **N11:** unchanged.
- **N8 held in this stretch:** decision notes were only added to.

## The freeze draft against the code at `f09a0e5`

**Checked and right:**
- **Tuning format 6 has 95 names.** These are the 84 of version 5, with every value as shipped at the W5 gate (`fdbd3c4`), plus 11 (`TuningV5ToV6`): `mine.radius`, `mine.mass`, `mine.hull`, `explosive.reachPerImpulse`, `explosive.waveTrigger`, `turret.radius`, `turret.mass`, `turret.aimTolerance`, `pickup.radius`, `pickup.changeTime` and `waves.bannerSeconds`.
- **`WorldView`:** `enemy`, `waves`/`WavesStatus`, `pads`, `turretCount`/`turret`/`TurretState` and `pickups` exist.
- **`SimEvent`:** `WaveBegan`, `TurretFired`, `PickedUp` and `DamageCause.STAR` exist.
- **`MatchSetup`:** `WAVES` and `ships` exist.
- **`Bot`:** `decide(WorldView, int)`.
- **`FormatVersion`:** `LEVEL` 6, `TUNING` 6, `WEAPON` 3, `BOTS` 2, `SHIP` 3, `RECORDS` 1, `PROFILES` 1.
- **Unchanged since the W5 gate:** ship 3, records 1, profiles 1 and `HomeFiles` (no diff from `fdbd3c4`).

**Exact corrections:**

1. **Context, the sentence "W5's freeze held through W6: …".** Replace it with:
   > W5's freeze held through W6, with these changes, each decided in a note. Level format 5, tuning 5 and weapon 2 changed by new versions, with migrations and old-version samples. A weapon file of any version, version 2 among them, must now name its weapon: `id` given and not blank (`0065`, addendum 2026-12-03). That refuses only files no ship, turret or pickup could name, as `0064` recorded for whole numbers. `MatchSetup` gained `ships` (`0065`), and `ShipStatus` gained `massChange`, `sizeChange` and `changeLeft` (`0062`). Of the view records frozen at W4 (`0055`), `BodyState` gained `heat`, `heatReach` and `star()`, and `FreeBodyState` gained `kind`, `anchored`, `team` and `trigger` (`0062`). `ShotState.owner` −1 now also means a turret's shot. Ship 3, records 1, profiles 1 and `HomeFiles` are unchanged. Every reader now names a list, or an entry of one, given as null.
   
   Then add D3's state: fixed in which commit, or listed as a known limit.
2. **Level format 6, "What exactly".** Name the lists rather than "the value lists":
   > `EDGES`, `FUELS`, `MODES` (duel, race, waves), `ROLES`, `PadDef.SERVICES`, `EnemyDef.BEHAVIOURS`, and which field a behaviour names its object in (`EnemyDef.uses`, `NAMING_FIELDS`).
   
   Add `StarDef`'s `heat` and `reach` beside `BodyDef.star`.
3. **Level format 6, "A later change means".** Replace both sentences, choosing (a) or (b) of D4:
   > (a) A new field, or a new value in a list, means level format 7, with a migration and a version 6 sample. W7's branches already add the mode `mission` and the lists `doors` and `cargo`, and `anchored` and `resets` to loose objects and containers, to level format 6 without a version. Brought in after this gate, they come as level format 7, and the merge keeps every fix of this gate.
   
   or:
   > (b) Level format 6 stays open until the W7 gate, which W7 builds on.
   
   Either way, cite W7's notes as "W7's decision notes on missions, and on doors, cargo and the tether (on the W7 branches)" until `0067` and `0068` are on the same branch as `0069`.
4. **Weapon format 3.** Replace "The laid mine (`LaidMineDef`), with the checks the gate added to a weapon's id and lists" with:
   > `mine`, required in version 3: null for a weapon that fires shots, or a `LaidMineDef` (`trigger` above 0 and at most 1,000 e, `anchored`, `arming` 0 to 60 s). For a weapon that lays mines, `blastImpulse` is above 0 and `damage` and `impactDamage` are 0. `life`, `maxLive` and `muzzleSpeed` then mean how long a mine lies, how many of one ship's may lie at once, and how fast a mine that is not anchored leaves the ship (`WeaponDef`, `0065`). `id` must be given and not blank, in a file of any version. A turret may not carry such a weapon (`Simulations.check(MatchSetup)`).
   
   Move "lists" out of this row: naming a null list is the reader's, in every format.
5. **`sim.api`, W6's additions.**
   - **Add:**
     - `MatchSetup.waves()`, and its seven-argument constructor, kept (no computer classes);
     - `BodyState` `heat`, `heatReach`, `star()`;
     - `FreeBodyState` `kind` (`Kind`: `LOOSE`, `CONTAINER`, `MINE`, `TURRET`), `anchored`, `team`, `trigger`;
     - `ShotState.owner` −1 for shrapnel and for a turret's shot;
     - `MatchOver.winner` −1 in the Waves for the players' loss.
   - **Replace "the order of the slots: …"** with:
     > the players' slots first; then one slot for each computer ship without a group, in the level's order; then, in the mode Waves, as many slots as the largest wave sends in, which each wave fills anew, group by group, each group in the level's order (`Computers`). `WorldView.enemy(slot)` says which ship a slot flies, and is null for a player's slot. `TickInput` carries one `PlayerInput` per slot, the computer's included.
6. **"`MatchSetup` and `ShipStatus` as they now are".**
   - **Name the components:** `ShipStatus` `massChange`, `sizeChange`, `changeLeft`. Its old canonical constructor was not kept.
   - **Add the view records:** `BodyState` and `FreeBodyState`, whose shapes W6 also changed.
   - **Add W7:** W7's branches give `MatchSetup` `mission` and `difficulty` and `FreeBodyState.Kind` `CARGO`. Under choice (a) that is a decision of `0067`/`0068` of their own, with the eight-component constructor kept, as they do. Under (b) these shapes are frozen at W7.
7. **The contract of `Simulations.check`.**
   - **The list of what W6 added is incomplete.** It should read:
     > the computer ships' path, zone and escort, and which field their behaviour uses; a group no wave sends in, and a wave's group with no ships; a path's point outside the field; a computer ship's class among `MatchSetup.ships`, its weapons, its place, its engine against gravity there, and room round the place for a ship it pushes aside; level A with the computer's slots; the Waves' players on one team; a turret given a weapon that lays mines; a weapon without a name, reported alone.
   - **"Never throws"** may be written only once D3 is fixed.
8. **Not frozen.** Add:
   - **The recording.** Recording format 2 (frozen at W4, `0055`) keeps its version. Since W6 its setup line names each slot's pilot and its slot count includes the computer's (`0063`, `0065`). A recording is bound to the program that made them (`0050`).
   - **`Sound.WAVE`:** an addition to the frozen `Sound` (`0034`).
9. **Consequences, known limits.** Add, from this review and round 1:
   - a pickup's weapon not checked against the match's (round 1's N2);
   - the seam check's radii (N4);
   - no hook on a merge without conflicts (N6);
   - the documents' gaps (N7);
   - D3, if it is not fixed before the signature.

## Rules proposed, in short

| Finding | Rule |
|---|---|
| D3 | The null walk as a `format` test over every shipped file and sample: read, or a `FormatException` naming the field, never another exception. The same walk in memory through both `Simulations.check` methods, with the ship classes and weapons. |
| D3 | Or, in `JsonCodec.nulls`: a JSON `null` is refused for every `String`, enum and record component, except a named list of components that may be null. A test lists that exception list and fails when a new component appears in it without a decision note. |
| N2 | `ExtremeNumbersTest` asserts a minimum of played cases per mode. |
| N3 | One constant for the push's gap, used by `Respawns` and `LevelRules`. |

## Verdict for the gate

`f09a0e5` keeps W6's architecture sound, and I found no Obstacle.
- **Round 1's conditions are met.** D1 and D2 are fixed, with small gaps left as notes (N1, N2).
- **The gate fixes are sound:**
  - each change to an interface or format carries its decision note;
  - the deterministic modules keep their rules;
  - nothing new is public;
  - no rule was weakened;
  - each fix I planted a fault in is guarded by a named test.
- **`23268eb` refuses nothing new but a nameless weapon, in every weapon version.** That is the 0065 addendum's decision and needs no new version. 0069 should record it, as 0064 recorded its tightening.

Two Defects stand between this commit and the freeze:
- **D3:** a null in a text or record field still escapes five readers and the frozen check as a `NullPointerException`. It is older than W6, but the gate is about to freeze "never throws" again. It stops the game from starting on a player's settings file with a null language, and the editor's open throws on an own level with a null edge.
- **D4:** the freeze draft says the opposite of what W7's notes do to level format 6 and `MatchSetup`, and cites notes not on this branch.

**For my part the gate can pass** once:
- D3 is fixed and guarded by the null walk;
- 0069 carries the corrections above;
- 0069 records the customer's choice between (a) and (b) for W7's changes.

Probe sources and outputs, outside the repository:
- `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r2/probe-src/NullWalk.java`
- `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r2/probe-src/NullLevel.java`
- `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r2/probe-src/NullShip.java`
- the walk's outcomes, `old.tsv` and `new.tsv`, and `nulllevel.txt`, in the same `arkw6r2` folder.
