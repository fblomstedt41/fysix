# W6 gate review: architecture, round 3

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-03. Commit: `825bc92`, against round 2's `d36dcde`. Scope, as asked, and nothing else at length:
- round 2's D3 and its Notes N1–N5, fixed in `2eee2f9`..`9dea5f3` (merged in `825bc92`), with `75f8ec1` and `58f88d1`, which touch only tests and `omfang.md`;
- whether the null tightening of frozen formats may be recorded as a tightening;
- the physics review's B4 (`LevelRules` and the walls `World` builds) and `Turrets.CLOSE_ENOUGH`, as architecture;
- the rewritten freeze draft `w6-adr-0069-draft.md`, row by row against `825bc92`.

This report is the only file I wrote, and I left it untracked. I changed no code, test, data or document and committed nothing. I built, planted and probed only in a private `git clone --shared` (`arkitektur-w6r3`), and restored it (`git status` clean at `825bc92` afterwards). I read the W7 branch only with `git show` in the main repository.

Severities: **Obstacle** (Hinder: the gate may not be passed), **Defect** (Brist: to be fixed in this wave), **Note** (Notering). New findings are numbered on from round 2: D5, and N6–N10. Round 1's numbers are cited as "round 1's N…".

## Verdict

**No Obstacle.**

**D3 is fixed, and guarded by tests.** I reran all three of round 2's probes against `825bc92`.
- **No reader throws anything but a `FormatException`** on a null anywhere in 64 files: none in 3,392 cases. Round 2 found 92.
- **Neither `Simulations.check` method throws** on a level made in memory with a null field: none in 407 variants. Round 2 found 93.
- **Both checks name the field.** A new probe showed it for every field except the three that may be null.
- **A computer ship class without a name** is reported alone.
- **The stores and the editor's `open` now catch any error.**
- **Five planted faults** in the fixes were each caught by a named test.

**D4 is answered.** The draft records option (a) as the builder's choice and asks the customer (question 1). The W7 branch already follows it: `0068`'s addendum at `64b6faf` says that W7's level fields join level format 7 "per ADR 0069".

**The null tightening can be recorded as a tightening, with no new version,** on three conditions. They are set out in "The null tightening" below.
- 0069 names the freezes the tightening touches.
- 0069 answers `0064`'s own sentence that "tightening a frozen format later would need format 6".
- 0069 does not claim more than was shown.

**B4 and `CLOSE_ENOUGH` are sound as architecture.** `Edges.walls` is still the one wall list. But it is put together in two places, and W7 has a third (N8).

**One new Defect, D5:** three sentences of the freeze draft are false at `825bc92`.
- It says ship 3 and profiles 1 are "unchanged", but the null rule tightens both.
- It says each null "would have stopped the game or the check later". A null key and a null v1 `effects` did not.
- It freezes "never throws, whatever the level or match holds". A tuning set without one of the simulation's values makes both checks throw a `FormatException`.

**For my part the gate can pass once 0069 carries the corrections listed below.** No code change is required for the gate.

## What I ran and what I only read

**Run by me (clone at `825bc92`):**

- **`./gradlew quick --rerun-tasks --no-build-cache`:** BUILD SUCCESSFUL, 85 of 85 tasks run, in 3 min 50 s.
  - **Load:** the load average was 57 at the start and 207 at the end, from other builds. The time says nothing about the 90 s limit.
  - **Tests:** 896, with 0 failures, 0 errors and 0 skipped. By module: sim 309, client-core 282, editor-core 79, format 64, ai 54, session 32, archtest 27, kravtool 14, lab 13, client-gdx 10, desktop 9, testkit 3.
  - **`kravCheck`:** 409 requirements, 145 done, 221 cited by tests.
  - **Slowest tests:** `ComputerShipsTest.aGuardAndAnEscortDodgeFireAndGoForRepairBeforeTheirTask` 27.0 s and `ExtremeNumbersTest` 16.6 s, both under that load.
- **`NullWalk`** (round 2's probe, recompiled against `825bc92`'s `format.jar`).
  - **Files:** round 2's 62, plus my profiles file and the new sample `profiles/v1/profiler.json`. That makes 64 files and 3,392 cases.
  - **Baseline:** round 2's outcomes at `f09a0e5`. The format code is identical at `d36dcde`, which I checked with `git diff --stat`. For the profiles, I compiled `d36dcde`'s format sources with `javac` and ran the walk with them.
- **`NullLevel` and `NullShip`** (round 2's probes), recompiled against `825bc92`'s `format.jar` and `sim.jar`.
- **`NullNamed`, new.** It is `NullLevel`, but for each variant it checks whether a problem of each check names the field set to null. It ran over the 12 shipped levels, `levels/v6/everything.json` and `data/editor/defaults.json`.
- **`TuningGap`, new.** It runs both checks on Vågbrytaren (`check(level)`, and `check(MatchSetup)` in the Waves). The tuning set lacks `ship.radius`, `mine.radius` or `turret.radius`, or holds null or NaN for it.
- **`Eff`, new.** It reads a v1 settings file whose `effects` is `null`, `true`, `"0.5"`, `"loud"` or `0.5`, with the format classes of `d36dcde` and of `825bc92`.
- **Planted faults,** each restored with `git checkout`:

  | Fault | Caught by |
  |---|---|
  | `JsonCodec.refuseNull`: a null text or record field let through (`return` for the `throw`, `:227`) | `NullsTest.everyFieldOfEveryShippedAndSampleFileGivenAsNullIsRefusedNamingItUnlessNullByDesign`, `FormatsTest.eachFieldOfAComputerShipAPathAndAWaveIsCheckedAndAWrongOneIsNamed` |
  | `LevelChecks.oneOf`: the null test removed (`:462`) | `NullFieldTest` (one of its two tests; the quiet log does not say which) |
  | `LevelRules.wallsInPlay`: the level's own walls only, as before B4 (`:690`) | `LevelRulesTest.aStartPointInTheWallRoundTheFieldOrInAPadIsAnError`, `ComputerShipTest.aComputerShipsPlaceInTheWallRoundTheFieldOrInAPadIsAProblem` |
  | `Turrets.CLOSE_ENOUGH = 0` | `TurretsTest.theMeetingUnderDragIsFoundWhereRoundingLeavesAGapNewtonsStepsCannotClose` |
  | `SettingsStore` catching only `FormatException` again | `GameSessionTest.aPlayersFileThatCannotBeReadAtAllIsSetAsideAndTheGameStartsWithTheDefaults` |

  My first versions of the first and third faults did not compile: Error Prone with `-Werror` refused them (`ComplexBooleanConstant`, `UnusedMethod`). The table gives the versions that compiled.
- **Scripts:**
  - FX_R18.25 over the 12 commits, each against its first parent;
  - greps of the added production lines, and of all added lines, for the forbidden constructs, `@Disabled`, assumptions, `@Tag`, `@SuppressWarnings` and `spotless:off`;
  - `git diff --numstat` of the build, rule, hook and ADR files;
  - the history of every line that binds a key (`git log -G`).

**Read, not run:**
- **Format and checks:** the diffs of `JsonCodec`, `Formats`, `LevelChecks`, `SettingsV1ToV2`, `Simulations`, `SimEvent`, `LevelRules`, `Respawns` and `Turrets`.
- **Client:** `BestTimes`, `ProfileStore`, `SettingsStore`, `EditorModel.open` and `GameFlow`.
- **What writes files:** `RecordFields` (the editor's blank and `fit`), `SettingsEditor.bind`, `GameFlow.rebind` and `SettingsStore.windowOnly`.
- **Tests:** `NullsTest` and the two new tests in `GameSessionTest`.
- **Decision notes:** the 0065 addenda of 2026-12-03; `0064`'s D1 and its freeze table; `0055`'s freeze list.
- **Documents:** the `granssnitt.md` and `moduler.md` diffs, and `docs/waves/W5/grindrapport.md` (its state line).
- **On the W7 branch at `64b6faf`:** `MatchSetup`, `FreeBodyState.Kind`, `FormatVersion`, `LevelDef.MODES`, `Doors.placing`, the wall lines of `World` and `LevelRules`, and `0068`'s new addendum.

**Not checked:**
- **Not run:** `./gradlew check`, the render tests, `labb`, `slowTest`, `perf`, `soak` and `smoke`.
- **Not traced:** what a null level `name`, rule set `id` or sound `id` did in the game before; I take no position on the addendum's account of it.
- **Not seen or heard:** the window, the editor's status line and the main menu's message.

## D3 and round 2's notes: fixed?

| Round 2 | Now |
|---|---|
| **D3, the readers** | **Fixed.** `NullWalk`: 3,392 cases in 64 files. Every case is read, or refused with a `FormatException` naming the field. **No other exception** (round 2: 89 `NullPointerException`s, and 3 more in the profiles). The 20 nulls still read are the 17 `bodies[0].orbit` and `.star`, a minelayer's `mine`, and `values.blast.frontSpeed` in the v2 and v3 tuning samples, which `TuningV3ToV4` drops. |
| **D3, the checks** | **Fixed.** `NullLevel`: 407 variants, 253 refused by a record's constructor, 154 checked, **0 throws** (round 2: 93). `NullNamed`: 185 checked variants, 394 check runs, 0 throws. Each null field is named by both checks in every mode its level names, except `bodies[0].orbit` and `bodies[0].star` (38 runs), which may be null. |
| **D3, a nameless class** | **Fixed.** `NullShip`: a computer class with id `null` or `""` gives the single problem `ships[0].id: must not be empty`. A pilot's nameless class gives none; it is named by nothing and not judged (`LevelRules.java:68-75`). |
| **D3, the player's files** | **Fixed.** Read: `SettingsStore`, `ProfileStore` and `BestTimes` catch any `RuntimeException`, set the file aside and log it. `EditorModel.open` names the file and keeps the open level. Moving `files.read` into the `try` is harmless, since `HomeFiles.read` does not throw by contract (`HomeFiles.java:16-19`). Tested: the review's case (`"language": null`, a profile with a null colour) in `GameSessionTest:1188`, and the editor in `EditorWindowTest:496`. |
| **D3, bytes that are no text** | **Fixed** (`JsonCodec.java:119-122`). Tested over all eleven readers in `FormatsTest:528`. |
| **N1** | **Fixed.** `check(MatchSetup)` names the race without a gate and level A with the computer's slots. `MatchOver` says how a race ends. `LevelRules.problems(MatchSetup)` lists its checks in the order of the code, which I read against it. |
| **N2** | **Fixed.** `ExtremeNumbersTest` asserts more than a tenth of the cases played in each of duel, race and the Waves. |
| **N3** | **Fixed.** `Respawns.GAP` (package-private `static final double`) is used by the push (`Respawns.java:222`) and both room rules (`LevelRules.java:297`, `:413`). No other `+ 1` of that kind is left. |
| **N4** (the push out of a wall) | Not measured. It is listed under the draft's known limits for `perf`. |
| **N5 / round 1's N7** (documents) | **Mostly fixed.** `moduler.md` counts twelve scenes, and the `session`, `Replay` and `Formats` rows are updated. The status column of `MatchSetup` and `ShipStatus` in `granssnitt.md` (`:9`, `:14`) still says only W3 and W5; the description column now says what W6 added (N10). |

**FX_R18.25 holds.**
- Each of the 10 commits that touch an `api` file or format code also touches `docs/adr/`.
- `0065` only gained 34 lines; none was rewritten.
- No build, `build-logic`, `archtest`, hook or Gradle file changed.
- No `@Disabled`, assumption, suppression or `spotless:off` was added.

**Determinism holds in the added production lines.**
- **No forbidden construct:** no `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, randomness, clock, thread, non-final static, `System.out`/`err` or `printStackTrace`.
- **`MAY_BE_NULL`** is a `static final List.of(…)` of a private record, compared with `equals` only.
- **`nulls`** walks record components in declaration order, and a JSON object in its text's order, so the first refusal is always the same one.
- **`CLOSE_ENOUGH`** is a fixed share of a `StrictMath.sqrt`. It is a numerical tolerance, not a tuning value, like `NEWTON_ROUNDS`.

## The null tightening: is recording it enough?

**Measured: what is refused now that was read before.** I compared outcomes from round 2 (`f09a0e5`) with `825bc92`. **421 cases went from read to refused.** The other 89 that changed went from a throw to a refusal. No file as shipped or sampled is refused. The 421, plus the profiles:

| Field given as null | Formats and versions | Frozen by (pending signature) |
|---|---|---|
| a level's `name` | all 12 shipped levels, samples v1–v6 | level 4 (`0055`), level 5 (`0064`); level 6 here |
| a ship class's `id` | the 5 shipped classes, samples v1 and v2 | ship 3 (`0064`) |
| a rule set's `id` | both shipped sets | not frozen |
| a sound's `id` | all 15 | not frozen |
| a tuning value | shipped (95) and every sample v1–v5 (357 in all) | tuning 4 (`0055`), tuning 5 (`0064`); tuning 6 here |
| a key of a player's controls | settings (shipped, v1), profiles (both files) | settings 2 (`0055`), profiles 1 (`0064`) |
| `effects` in v1 settings | v1 sample | settings 2 (`0055`), through its migration |

This is exactly the list of the 0065 addendum. **Records format 1 is unchanged:** each of its null cases was refused before too.

**`effects` is tightened beyond null.** My `Eff` probe:

| v1 `effects` | Before (`d36dcde`) | Now |
|---|---|---|
| `null` | read, a share of 0 | refused |
| `"loud"` | read, a share of 0 | refused |
| `true` | read, a share of 1 | refused |
| `"0.5"` | read, a share of 0.5 | refused |
| `0.5` | read, 0.5 | read, 0.5 |

The code comment at `SettingsV1ToV2.java:33` ("a null or a text would be read as a share of 0") is wrong for a text that holds a number (N9).

**My judgement: a tightening with no new version is enough,** for three reasons I checked:
1. **The game never writes such a value.**
   - **The editor** gives a text field an empty text, never null, unless the field is one of the three nullable ones (`RecordFields.java:172-173`). Its `fit` refuses null in any other field (`:222-226`).
   - **A key** is bound only from a key that was pressed. `GameFlow.rebind` returns on a null press (`GameFlow.java:753-756`), and `SettingsEditor.bind` is called with shipped keys only when they are not null (`:279`). No line in the history wrote a null key: I searched with `git log -G` over every line that binds a key.
   - **The fallback settings** name the language (`SettingsStore.windowOnly`).
   - **The tuning, ships, rule sets and sounds** are the game's own files.
2. **A player's file that is refused is set aside, not lost,** and the game starts with the defaults and tells the player (FX_R19.10). The tests above show this, and the planted fault in `SettingsStore` was caught.
3. **None of the freezes it touches is in force yet.** `0055`'s and `0064`'s freezes take force "once the customer signs". `docs/waves/W5/grindrapport.md:5` says the gates of W2 to W5 are not signed. So the customer signs those freezes knowing of this tightening, as long as 0069 says it.

**What it needs, besides that:**
- **0069 must name the freezes it touches** (the table above).
- **0069 must meet `0064`'s own rule.** `0064`'s D1 says: "Tightening a frozen format later would need format 6". The weapon format 2 row of `0064` is the precedent, a tightening recorded at a gate before signature. 0069 should say that this is the same case, and why: it comes before signature. Correction C2 below gives the wording.
- **0069 should not claim more than was shown.** The draft says each null "would have stopped the game or the check later". The addendum itself says a null key "stood for no key". My probe shows a null v1 `effects` was read as a share of 0. Those files were usable (D5).

**An option for the customer's question 3.** For the two formats of the player's own (settings 2 and profiles 1), the reader could take a null key as no key, which is what it meant before, instead of refusing the whole file. That needs no version, and keeps FX_R19.09 ("survive an update") whole for such a file. Since the game never wrote one, I do not ask for it; it is the customer's choice.

**A guard for reason 1 (N6):** the reasons hold only while the game cannot write what it refuses. That can be made a rule rather than an argument; see N6.

## B4 and `CLOSE_ENOUGH` as architecture

- **One wall list: holds, with a caveat (N8).**
  - **The list:** `Edges.walls(level, pads)` is still the one place that says which walls there are: the level's own, then the pads' slabs, then the frame.
  - **Where it is put together:** `World` (`World.java:178-180`) and `LevelRules.wallsInPlay` (`LevelRules.java:688-691`) each build it, in two lines, as `Edges.walls(level, new Pads(level.pads()).walls())` and then `new Walls(…, width, height)`.
  - **W7:** the W7 branch adds door slabs to `World`'s list (`64b6faf`, `World.java:211-215`). In its own `LevelRules` it judges places with `Doors.placing(level)`, which is the level's own walls plus the doors: no pads and no frame (`Doors.java:96-100`).
  - **The risk:** the W7 merge will conflict on exactly these lines. If it keeps W7's side, B4's fix is gone. The two tests that caught my planted fault would catch that too.
- **No duplicated rule.** The `else if` in `placement` (`LevelRules.java:659`) says a place outside a walled field once, as outside the field, rather than also as in the frame. The check's room rule and the push share `Respawns.GAP`.
- **Determinism.**
  - **`wallsInPlay`** builds a list in level order from records, as `World` does.
  - **`CLOSE_ENOUGH`:** the test is `gap >= -CLOSE_ENOUGH * apart`, with `apart` from `StrictMath.sqrt`. It is a fixed relative tolerance with no branch on platform or order.
  - **Without drag** the old closed solution still runs (`Turrets.java`, unchanged).
  - **`Simulations.check`'s Javadoc** now says which walls it judges against (`Simulations.java:39-40`, `:63-64`).

## The freeze draft against `825bc92`

**Checked and right:**
- the fix commits of D1, D3 and the merge;
- **`MatchSetup`:** its eight components, and `WAVES` and `waves()`;
- **`ShipStatus`:** its 18 components, with `massChange`, `sizeChange` and `changeLeft`;
- **`BodyState`:** `heat`, `heatReach` and `star()`;
- **`FreeBodyState`:** `kind`, `anchored`, `team`, `trigger`, and `Kind` `LOOSE`, `CONTAINER`, `MINE`, `TURRET`;
- **`ShotState.owner`:** −1 for shrapnel and a turret's shots;
- **`SimEvent`:** `WaveBegan`, `TurretFired`, `PickedUp`, `DamageCause.STAR`, and `MatchOver`'s −1;
- **`FormatVersion`:** level 6, tuning 6, ship 3, weapon 3, settings 2, records 1, profiles 1, bots 2;
- **tuning 6's 95 names** (no file under `assets/` changed since round 2, which counted them);
- **weapon 3's mine bounds** (`DataChecks.java:122-137`);
- **W7 at `64b6faf`:**
  - `MatchSetup` gained `mission` and `difficulty`, and keeps the eight-, seven- and six-argument constructors;
  - `Kind` gained `CARGO`;
  - `LEVEL` is still 6, `TUNING` is 7, and `MODES` has `mission`;
  - `LevelV5ToV6` is changed.

**Exact corrections** (line numbers of the draft):

- **C1, Context (line 7).** Append:
  > Its third round (`arkitektur-runda-3.md`) checked the fixes of D3, and this draft, against `825bc92`.
- **C2, "Null values" (lines 22–29).** Replace the bullet and its list with:
  > - **Null values:** every reader now refuses a field given as null, and a list, or an entry of a list or a map, given as null, and names it (`JsonCodec`, `0065` addenda of 2026-12-03). The fields that may be null by design are the exceptions: `BodyDef.orbit`, `BodyDef.star`, `OrbitDef.around` and `WeaponDef.mine` (`JsonCodec.MAY_BE_NULL`, as `Formats` says). A file is judged after its migration, so every older version is tightened too. Files with a null in the following fields were read before and are refused now:
  >   - a level's `name` (level 4, frozen by `0055`; level 5, by `0064`);
  >   - the `id` of a ship class (ship 3, frozen by `0064`, and the older versions), of a rule set or of a sound (neither frozen);
  >   - a tuning value (tuning 4, frozen by `0055`; tuning 5, by `0064`);
  >   - a key of a player's controls, in the settings (settings 2, frozen by `0055`) or in a profile (profiles 1, frozen by `0064`);
  >   - `effects` in version 1 settings, given as anything but a number: a null or a word was read as a share of 0, `true` as 1, and a number in quotes as that number.
  >
  >   The game writes none of these. The editor gives a text field an empty text, never null. A key is bound only from a key pressed. The rest are the game's own files. Some of these nulls made the check throw later: a null tuning value, and a ship class without a name in the Waves. Others did no harm: a null key stood for no key, and a null `effects` for a share of 0. A player's file refused for one of them is set aside and replaced with the defaults, with a word to the player (FX_R19.10).
  >
  >   `0064` says that tightening a frozen format later needs a new version. This tightening comes before any of these freezes takes force, since the gates of W2 to W5 are not signed (`docs/waves/W5/grindrapport.md`). It is recorded here, as `0064` recorded whole numbers in weapon format 2. Whether it may stand is question 3 below.
- **C3, "Unchanged" (line 31).** Replace with:
  > - **Unchanged:** records 1 and `HomeFiles`. Ship 3 and profiles 1 keep their fields; the null rule above is their only change.
- **C4, level format 6, "What is frozen" (after line 45).** Add:
  > So is which of its fields may be null: `BodyDef.orbit`, `BodyDef.star` and `OrbitDef.around`. Any other field given as null is refused.
- **C5, "W7" (end of line 55).** Add:
  > W7's note on doors already says so (`0068`, addendum 2026-12-03, on the W7 branch). The merge also keeps the walls this gate's check judges places against, the pads' slabs and the wall round the field (`530f342`). W7's `Doors.placing` adds its doors to the level's own walls only. `LevelRulesTest.aStartPointInTheWallRoundTheFieldOrInAPadIsAnError` and `ComputerShipTest.aComputerShipsPlaceInTheWallRoundTheFieldOrInAPadIsAProblem` fail if the merge drops them.
- **C6, `sim.api`, `MatchSetup` (line 88).** Replace "The seven-argument constructor is kept (it takes no computer classes)" with:
  > The seven- and six-argument constructors are kept (they take no computer classes).
- **C7, the contract of `Simulations.check` (lines 116 and 125).**
  - **Line 116.** Replace "it never throws, whatever the level or match holds" with:
    > it returns a list of problems and does not throw, whatever the level, or a ship class or weapon of the match, holds, read from a file or made in memory. The one exception is a tuning set that lacks one of `Simulations.tuningNames()` or holds null for it: `TuningSet.value` throws a `FormatException` naming the value. A place is judged against the walls of play: the level's own, the pads' slabs, and the wall round a field whose edge is a wall.

    If the builder instead makes the check name a missing tuning value (N7), drop the sentence on the exception.
  - **Line 125.** Replace "a level field given as null" with:
    > a field of the level given as null, other than the three that may be null.
- **C8, question 2 (line 145).** Replace "The rest would change level format 6 if the answer is yes, and would come with level format 7:" with:
  > Two open questions would change the level format if answered yes, and would then come with level format 7:
- **C9, question 3 (line 148).** After "without a new version (above)", add:
  > , and so is a version 1 settings file whose `effects` is not a number
- **C10, known limits (after line 156).** Add:
  > - the walls of play are put together in two places, `World` and `LevelRules`; W7's doors must reach both (round 3, N8);
  > - unless fixed: a tuning set made in memory without one of the simulation's values makes both checks throw (round 3, N7).

## Findings

### D5. Defect: three sentences of the freeze draft are false at `825bc92`

**What and where:**
- **Line 31,** "Unchanged: ship 3, records 1, profiles 1 and `HomeFiles`". The same draft's lines 22–27 say a null ship class `id` and a null profile key are refused now. My walk confirms both for ship 3 (and ship v1 and v2) and profiles 1.
- **Line 29,** "Each such null would have stopped the game or the check later". The 0065 addendum says a null key "stood for no key". My `Eff` probe shows a null v1 `effects` was read as a share of 0. Both made a usable file.
- **Line 116,** "it never throws, whatever the level or match holds". In `TuningGap`, a tuning set lacking `ship.radius`, `mine.radius` or `turret.radius`, or holding null for it, made `check(level)` and `check(MatchSetup)` throw `FormatException: tuning: missing tuning value '…'`. That is six cases each. A NaN is named as a problem instead.
  - **The cause:** `Tuning`'s constructor calls `TuningSet.value`, which throws by its own contract (`TuningSet.java:26-31`).
  - **Who meets it:** the game's tuning is complete, since `ClientTuning` checks the names. So only a set made in memory meets this.

**Why it matters:**
- **0069 is what the customer signs.** A frozen contract stated wider than the code holds is the kind of error `0064`'s D1 and round 2's D3 were about.
- **The ship and profiles row would hide a change** to two formats frozen at W5.

**Fix:** corrections C2, C3 and C7 above. No code change is needed for the gate.

### N6. Note: nothing stops the game from writing a null that its reader refuses

- **What:**
  - **`JsonCodec.write`** (`JsonCodec.java:284-290`) writes a record as it is. A record holding null in any field is written as `null`, and the reader then refuses the file.
  - **Today:** the writers do not produce such a record (read above).
  - **The other copy of the rule:** the editor keeps its own list of the nullable fields, `RecordFields.NULLABLE` (`RecordFields.java:24-25`), which is a second copy of the level part of `MAY_BE_NULL` (N8).
- **Why it matters:** the judgement above rests on "the game never writes such a value". A future field, or a future writer, that leaves a text null would write a player's file the next start sets aside.
- **Rule:**
  - in `JsonCodec.write`, run the same walk over `MAPPER.valueToTree(value)` before writing, and throw `IllegalArgumentException` naming the field;
  - and a test that writes each record the client and the editor make (settings, profiles, best times, a new level) and reads it back equal.

### N7. Note: both checks throw on an incomplete tuning set, and `granssnitt.md` says "kastar aldrig" without condition

- **Where:**
  - **The code:** `Tuning(TuningSet)` calls `set.value(…)` (`Tuning.java:106` ff.), and `TuningSet.value` throws `FormatException` (`TuningSet.java:28-33`).
  - **The Javadoc:** neither `check` method says it throws. `check(LevelDef, …)` says "It never throws, whatever the level holds". `check(MatchSetup)` says "whatever a level or a class made in memory holds". Both are about the level and the classes; neither says what happens with the tuning set.
  - **The document:** `granssnitt.md:8` says plainly "kastar aldrig".
- **Why it matters:**
  - **The freeze wording:** it is the reason the freeze needs C7's wording.
  - **The editor:** it may hand a changed tuning set to the check; I did not trace whether it can lack a value.
- **Fix, either:**
  - make the check name it: test `Simulations.tuningNames()` against the set first, and report `tuning: missing value 'x'` alone, as a nameless weapon is reported. C7's exception sentence then goes;
  - or document `@throws FormatException` on both methods, and say so in `granssnitt.md`.

### N8. Note: the walls of play are put together in two places, and W7 has a third

- **Where:**
  - `World.java:178-180`;
  - `LevelRules.java:688-691`;
  - on W7 at `64b6faf`, `World.java:211-215` and `Doors.placing` (`Doors.java:96-100`).
- **What:** each builds the walls from `Edges.walls` (or `level.walls()`) plus pads (or doors) and a `Walls` grid. W7's version leaves out the pads and the frame.
- **The other wall checks:** the editor's own hints about zones inside walls and bodies' paths across walls still use `level.walls()` only (`editor-core/…/Checks.java:229`, `:250`). Pads' slabs and the frame are not among them. That is older than W6 and outside B4; I note it only.
- **Why it matters:** the next wall source, W7's doors, has to be added in each place, and the merge decides it by hand. The tests guard pads and the frame, but nothing says that doors belong in the check's list too.
- **Rule:** one package-private factory in `sim.internal`, for example `Edges.inPlay(LevelDef)`. It returns the `List<WallDef>` that `World` uses: the level's own walls, the pads' slabs, the frame, and on W7 the doors closed. `World`, `LevelRules` and W7's placing all use it. A test then asserts that `LevelRules` judges against every wall `World` builds, for a level with each kind.

### N9. Note: `effects` in v1 settings is tightened beyond null, and the comment says otherwise

- **Where:** `SettingsV1ToV2.java:32-36`.
- **What:** besides null, it now refuses `true` (read as 1 before) and a number in quotes (read as that number). The comment says a text "would be read as a share of 0", which holds only for a text that is no number.
- **Why it matters:** the record of what was tightened (0069, the addendum) should list it. C2 does.
- **Fix:** correct the comment.

### N10. Note: small leftovers

- **`granssnitt.md:9` and `:14`, the status column.** It still says only "nya i W3; … i W5". It should add that W5 froze them (`0064`) and W6 changed them (`ships`; `massChange`, `sizeChange`, `changeLeft`). This is the last part of round 1's N7.
- **`EditorModel.open`'s message.** It shows `path + ": " + e.getMessage()`, which reads "…: null" for an exception without a message (`EditorModel.java:1048`).
- **The list of nullable fields exists three times:**
  - `JsonCodec.MAY_BE_NULL`;
  - `NullsTest.NULL_BY_DESIGN`, which is pinned to the code by the test's own behaviour;
  - `RecordFields.NULLABLE`, which is pinned by nothing.

  One public list in `format.api` (for example in `Formats`, as `"Record.field"` texts), used by the codec, the editor and the test, would leave one place to decide a fifth.
- **Still open, and listed in the draft's known limits:**
  - round 1's N2 (a pickup's weapon);
  - round 1's N4 (the seam radii);
  - round 1's N12 and round 2's N4 (cost, for `perf`);
  - round 1's N6 (no hook on a merge without conflicts).

## Rules proposed, in short

| Finding | Rule |
|---|---|
| N6 | `JsonCodec.write` refuses to write a null the reader would refuse, naming the field. A round-trip test writes each record the client and the editor make and reads it back equal. |
| N7 | `Simulations.check` names a tuning set's missing value instead of throwing, or both methods document `@throws FormatException`. |
| N8 | One factory for the walls of play, used by `World`, `LevelRules` and W7's placing. A test asserts that the check sees every wall the world builds. |
| N10 | One public list of nullable fields in `format.api`, used by `JsonCodec`, `RecordFields` and `NullsTest`. |

## Verdict for the gate

`825bc92` fixes round 2's D3 and its Notes, and I found no Obstacle.
- **The readers and both checks** no longer throw on a null. They name the field, and the test walk guards it.
- **The player's files and the editor** survive any error from a reader.
- **B4's walls and the turret's tolerance** are deterministic, and each is guarded by a named test that fails when its fault is planted.
- **D4 is answered:** level format 6 freezes at this gate as the builder's choice, the customer is asked, and the W7 branch already plans level format 7.
- **The null tightening needs no new version.** The game never wrote such a value, a refused player's file is set aside, and none of the freezes it touches is signed yet. 0069 must say which freezes it touches and answer `0064`'s own rule (C2).

**For my part the gate can pass once 0069 is committed with corrections C1–C10.**
- **Required:** C2, C3 and C7, which fix D5.
- **The rest:** wording and completeness.
- **The Notes N6–N10** may be fixed in the wave or listed as open; none of them blocks the freeze.

Probe sources and outputs, outside the repository:
- round 2's probes, recompiled:
  - `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r2/probe-src/NullWalk.java`
  - `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r2/probe-src/NullLevel.java`
  - `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r2/probe-src/NullShip.java`
- the new probes:
  - `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r3/src/NullNamed.java`
  - `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r3/src/TuningGap.java`
  - `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r3/src/Eff.java`
- the outputs, in `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/arkw6r3/`:
  - `new.tsv`, `before.n`, `after.n` and `old-profiles.tsv` (the walk);
  - `nulllevel.txt`, `nullnamed.txt` and `nullship.txt` (the checks);
  - `plant-run.log`, `plant2-run.log` and `plant-walls.log` (the planted faults).
