# W9b part H: architecture review (bots that sling and curve their shots, FX_R12.05)

Reviewer: `arkitekturvakt`. Reviewed: commit `2e9c756d` against `80285cde`, and the merge `e7112844`, which brings in part G (`121af90b`). I reviewed in a detached worktree of `e7112844`, with `docs/adr/0119`. Written in English at the customer's request.

## Verdict

No Hinder. Three Brister and four Noteringar.

- **B1:** a personalities file may name the two new whole-number values, `curveHeadings` and `curveNarrow`. A trait then scales them to a fraction, or past the cap that `DataChecks` sets. The guard that `0092` added for `defendEvery` (`WHOLE_VALUES`) was not extended to them. Part of the cost bound in `0119` ("whatever the field holds") is lost this way. I ran this.
- **B2:** "a computer ship never slings or bends its shots" is in `0119`, in `granssnitt.md` and in the Javadoc. No fast test holds it. I set `tricks` to true in `Orders.computer`, and `:ai:test` and `:client-core:test` both still pass.
- **B3:** the Javadoc of `Bots.duel` in `ai.api` still gives the old priority order and the old rule for firing. Part H changed both, and the ADR says `Bots.duel` and `Bots.rival` now do more with the data.
- N1 to N4: `moduler.md`'s `ai` row lacks the new priority; the sim's near-zone rule is copied into `ai` and `format`; another unused format-4 constructor holds a third copy of the shipped values; the counters that only tests use are public on `DuelBot`.

The format change follows the rules:

- `FormatVersion.BOTS` goes from 4 to 5. The migration `BotsV4ToV5` is added to `Formats.readBots`.
- The commit has an old-version sample, `format/src/test/resources/data/v4/bots.json`. It is byte-identical to the shipped file at the parent (blob `39ab783b`).
- `0119` and `granssnitt.md` are in the same commit (FX_R18.25). Both the `BotsDef` row and the `FormatVersion` row were updated. The `Bot`/`Bots`/`Rival` row was too.
- Every new public member of `BotsDef` has Javadoc: the ten components, `AIM_CURVED`, `Level.slings`, and the two compatibility constructors.
- The migration refuses a version-4 file that names a version-5 field, or the aim `curved`. It gives such a file `slings: false`, and each level keeps its own aim. The tests cover this.
- No signature in `ai.api` changes, as `0119` says.

Module boundaries hold:

- All new logic is in `ai/internal` (`CurvedAim`, `DuelBot`, `Orders`) and `format/internal` (`BotsV4ToV5`, `DataChecks`).
- `client-gdx`, `desktop`, `sim`, `session`, `build-logic` and every `*.gradle.kts` file are untouched. No module dependency changed.
- The bot still acts only by returning `PlayerInput`. The sling returns its own input, or one through `push`. `CurvedAim` only reads `WorldView` (`predictPath`, `bodyCount`, `body`).

`./gradlew quick` passes on `e7112844`. That took 4 min 5 s, but the machine's load average was 82 at the time, so the time says nothing about the 90 s budget. Run alone at a load of about 21, `BotTricksTest` took 3.0 s; `0119` says about two seconds. `./gradlew kravCheck` passes.

## State per module

| Module | What changed | State |
|---|---|---|
| `format` | `BotsDef` (api): ten `Behaviour` components, `Level.slings`, `AIM_CURVED`, the format-4 constructors of `Behaviour` and `Level`. `FormatVersion.BOTS = 5` (api). `Formats.readBots` with `BotsV4ToV5`. `DataChecks.tricks` (internal). The v4 sample. | Deterministic. `DataChecks` uses `StrictMath.rint` and `StrictMath.PI`. The migration uses two `static final` arrays of constants, as `BotsV3ToV4` does. The range checks match the ADR's table: `slingPass` in (1, 3); `slingLook` at most 10 s; `curveSpan` and `curveAimed` below π; `curveHeadings` a whole number from 2 to 64; `curveNarrow` a whole number from 0 to 16; the rest positive. `BotsFormatTest` names each value when it is out of range. See B1 and N3. |
| `ai` | `CurvedAim` (new, package-private). `DuelBot`: `Doing.SLING`, `sling`, `bodyInTheWay`, `nearer`, `sense`, `passes`, `curving`, four public counters. `Orders.tricks`. | Deterministic. The added lines have no `Math.`, no `HashMap`, `HashSet`, `Set.of`, `Map.of` or `Random`, no threads, and no static state that isn't final. Every iteration is over an index or a fixed array. No random draw is added. The search's cost is bounded by `curveHeadings + 2 × curveNarrow + 2` paths for data that passed `DataChecks`, but not for a named opponent's scaled data (B1). The computer ship's aim at `hard` falls through to the path aim, because `aimAt` tests only `AIM_STRAIGHT` and `AIM_LOCAL` (`DuelBot.java:1834–1844`). So a `curved` level aims by the path wherever `tricks` is false. See B1–B3, N1, N2 and N4. |
| `archtest` | Unchanged | `ai` is in `DETERMINISTIC_MODULES` (`ArchitectureTest.java:44`). No rule was turned off or weakened. |
| `client-core`, `client-gdx`, `desktop`, `sim`, `session`, `editor-core`, `lab` | Unchanged by H | Part G's changes come in through the merge; `arkitektur-g.md` covers them. |
| Data | `assets/data/bots.json` to version 5. Only `hard` has `slings: true` and `aim: curved`. | All tuning values are in data. The rest are not values to tune: `NEAR_ZONE_RADII` is the sim's rule (N2), and `AIM_STEPS` was there before. The shipped values are also written in code twice (N3). |

## The merge with part G

- `e7112844` had a conflict only in the generated `docs/krav/matris.md`. The resolved file gives W9b 8 requirements, 3 `klar` and 8 with tests, and FX_R11.20 and FX_R12.05 are both `pågår`. `./gradlew kravCheck` passes, so the matrix agrees with `krav.yaml` and the tests.
- G's changes to `Formats.java` (`writeShip`, ship readers), `DataChecks.java` (outline checks) and `ShipDef` merged on their own. They touch other methods than H's bots parts. `granssnitt.md` keeps both G's rows and H's.
- G's own ship classes and H's bot do not meet in code. The sling's climb-away test uses the ship's `acceleration()` from `ShipStatus`, so an own class with a weak engine makes the bot sling less, not crash more. I read this; I did not run it.
- `quick` passes on the merge.

## Findings

### B1. The new whole-number values can be scaled by a personality, past their cap and into fractions (Brist)

- **What:** `curveHeadings` and `curveNarrow` are counts. `DataChecks.tricks` requires each to be a whole number, at most 64 and 16 (`DataChecks.java:528–530, 680ff`), and `CurvedAim.aim` casts both to `int` (`CurvedAim.java:72, 86`). But `StandingsChecks.WHOLE_VALUES` still lists only `defendEvery` (`StandingsChecks.java:32`). So a personalities effect may name either one, and `Personalities.scaled` (`Personalities.java:63ff`) multiplies it without checking it again.
- **Run:** I planted an effect file in a probe test, now removed: aggression × 20 on `curveHeadings`, caution × 1.37 on `curveNarrow`, and caution × 20 on `slingPass`. `Formats.readPersonalities` accepted it. Scaled for a personality with both traits at 1, the bot got `curveHeadings=480.0 curveNarrow=8.22 slingPass=40.0`.
  - That is 2 + 480 + 16 = 498 paths a decision, against the bound of 46 that `0119` claims "whatever the field holds".
  - A factor that lowers `curveHeadings` below 2 makes `spacing = 2·span / (headings − 1)` divide by zero (`CurvedAim.java:73`).
- **Why it matters:** `0092`'s addendum fixed exactly this for `defendEvery`. It said "`defendEvery` is the only whole number among them", and that is no longer true. `PersonalityTest.WHOLE` (`PersonalityTest.java:110`) has the same one-name list. The shipped `personalities.json` names none of these values, so no shipped bot is affected today.
- **Fix:**
  - Add `curveHeadings` and `curveNarrow` to `StandingsChecks.WHOLE_VALUES` and to `PersonalityTest.WHOLE`.
  - Update the Javadoc of `PersonalitiesDef.Effect` (`PersonalitiesDef.java:116`, "not the whole number `defendEvery`") and its `granssnitt.md` row to match.
  - `slingPass`'s range (1, 3) can still be left through an effect. That is the general case already raised as W8 runda 2 N3 and still open. `0119` could say so for the new ranges.
- **A build rule instead of a reminder:** derive `WHOLE_VALUES` from the data checks instead of keeping a separate list by hand. For example, mark whole-number components with an annotation on `BotsDef.Behaviour` that both `DataChecks` and `StandingsChecks` read. Then a new count cannot be left out of one list.

### B2. "A computer ship never slings or bends its shots" is not held by any fast test (Brist)

- **What:** `Orders.computer` passes `tricks = false` (`Orders.java:183`). That is the whole of the answer `0119` gives to its question 1. `granssnitt.md` states it, and so does the Javadoc of `BotsDef.Level.slings`.
- **Run:** I changed that argument to `true` and ran `./gradlew :ai:test :client-core:test`. BUILD SUCCESSFUL. I reverted the change. I did not run the slow tasks (`EnemyLadderTest` and others), so a slow test may still catch it. That is assumed, not checked.
- **Why it matters:** the rule decides what the hard level means in Vågor and the missions, and it is stated in the interface. A later change to `Orders` could reverse it unseen.
- **Fix:** in `BotTricksTest`, a short case with `Bots.computer` at `hard` in the planet-between scene that asserts no sling and no search. The pilot's `DuelBot` counters (`slings()`, `curveSearches()`) can be reached the way `BotTricksTest` already reaches the duel bot's.

### B3. `Bots.duel`'s Javadoc no longer describes what the bot does (Brist)

- **What:** `Bots.duel(…, WeaponDef, …)` (`Bots.java:21–29`) lists the priority order as "keep out of a crash; dodge; go to a pad; attack; hover". It does not have the new step "sling round a body in the way" between the pad and the attack. It says "it fires when its nose lies on its aim" and that "the level sets … whether its aim allows for gravity".
- **What the bot does now:**
  - A `curved` level holds its fire when no bent shot is found.
  - It fires a found bent shot out to its gun's reach, not just its firing range.
  - It gives no gas while it aims one.
  - Whether a level slings is set by data.
- `Bots.duel(…, List<WeaponDef>, …)` and `Bots.rival` point to that order. `Bots.computer` does not say that a `curved` level flies by the path there.
- **Why it matters:** `0119` says that what `Bots.duel` and `Bots.rival` make of the data changes. The `api` Javadoc is the contract that people read without opening `DuelBot`. `0092` updated this Javadoc when it changed the bot.
- **Fix:** a sentence or two in each Javadoc, citing `0119`.

### N1. `moduler.md`'s `ai` row lacks the new priority

`docs/arkitektur/moduler.md:27` gives the duel bot's priority order as "undvik krock, undvik skott, tanka eller laga, uppgift eller anfall, patrullera", and it does not mention `0119`. `0092`, `0096` and `0109` each added their changes to this row. Add the sling step and the curved aim there too.

### N2. The sim's near-zone rule is copied into `ai` and `format`

- **What:** `NEAR_ZONE_RADII = 3` is defined in `sim/internal/SlingPassages.java:13`. It is copied as a literal into `DuelBot.java:608` and `DataChecks.java:533`. Both copies say it is "the simulation's rule (FX_R04.14), not a value to tune".
- **Why it matters:** if the sim's near zone changes, nothing would fail, but the bot would plan its passes against the wrong zone. And `slingPass`'s upper bound would no longer mean "in the near zone".
- **Fix:** `ai` may depend on `sim.api`, so expose the constant there (for example in `SimConstants`) and use it in `DuelBot`. `format` cannot see `sim`, so let an `ai` test assert that the sim's value is the 3 that `DataChecks` assumes.

### N3. One more unused compatibility constructor, and a third copy of the shipped values

- **What:** the format-4 constructor of `BotsDef.Behaviour` (`BotsDef.java:259ff`) has no caller in any module, tests included. I searched for `new BotsDef.Behaviour`, `new Behaviour(` and `Behaviour(` across every `.java` file. Its ten literals repeat `BotsV4ToV5.SHIPPED` (`BotsV4ToV5.java:28`) and `assets/data/bots.json`.
- **What I checked:** all three copies agree today. Only the migration copy is held by a test, `shipped.behaviour()` equals the v4 sample's behaviour. The format-3 constructor now reaches the new one through `this(…, 0.8)`, so the chain is consistent.
- **Why it matters:** this is the pattern W8 runda 2 already noted as N2 (unused constructors, the values in three places). Part H continues it. The new `Level` five-argument constructor does have a caller, in `BotsFormatTest`.
- **Fix:** as in W8: either keep the values only in the migrations, or add a test asserting that each constructor's defaults equal its migration's.

### N4. Counters that only tests use are public on `DuelBot`

`slings()`, `curveSearches()`, `curvedAims()` and `aimsCurved()` (`DuelBot.java:270–299`) are public members of an `internal` class, and only `BotTricksTest`, `BotTricksSeriesTest` and `BentShots` call them. `doing()` set the pattern earlier, and the class is under `internal`, so `api` does not grow. The counters cost a few increments a decision. I note them so that the pattern is a decision rather than drift.

## Planted faults

Each was reverted. `git status --short` was empty before this report was written.

| Fault | Where | Run | Result |
|---|---|---|---|
| A personalities effect on `curveHeadings` (×20), `curveNarrow` (×1.37) and `slingPass` (×20) | Probe test in `ai/src/test` | `:ai:test --tests ZzPlantedProbeTest` | **Accepted**, and scaled to 480 / 8.22 / 40.0 (B1) |
| `BotsV4ToV5` removed from `Formats.readBots` | `Formats.java` | `:format:test --tests '*BotsFormatTest*'` | Caught: 4 of 7 fail, the v4 sample's test among them |
| `Orders.computer` given `tricks = true` | `Orders.java:183` | `:ai:test :client-core:test` | **Not caught** (B2) |
| `Math.sqrt` in `CurvedAim.miss` | `CurvedAim.java` | `:archtest:test` | Caught: `simulationFormatBotsAndSessionAreDeterministic` names `CurvedAim.miss` calling `java.lang.Math.sqrt` |
| `new HashMap<>().put(…)` in `CurvedAim.miss` | `CurvedAim.java` | `:archtest:test` | Caught: the same rule names the constructor and `put` |

## What I checked and what I assumed

- **Checked (read):**
  - the diff `80285cde..2e9c756d` in full for `format`, `ai/src/main`, `docs/arkitektur`, `assets/data/bots.json` and `krav.yaml`;
  - the merge's combined diff and its stat;
  - `Personalities`, `StandingsChecks`, `PersonalityTest`, the `Bots` Javadoc, and `moduler.md`;
  - the `0092` addendum on whole numbers, and W8 runda 2 N2 and N3.
- **Checked (ran):**
  - `./gradlew quick` and `kravCheck` on `e7112844`;
  - `BotTricksTest` alone (3.0 s);
  - the five planted faults above.
- **Assumed:**
  - the measured numbers in `0119`'s tables, which I did not rerun (`BotTricksSeriesTest` and the other slow ladders, which are `flyglabb-domare`'s and `kravrevisor`'s to judge);
  - that no slow test catches B2's planted fault.
