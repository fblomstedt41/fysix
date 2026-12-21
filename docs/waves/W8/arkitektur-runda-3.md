# W8 gate: architecture review, round 3

Reviewer: `arkitekturvakt`, 2026-12-10. Tree: `w8` at `16a0993` in the worktree `scratchpad/w8m`, compared with round 2's `8d1a7ce`. The range `git log 8d1a7ce..16a0993` has 14 commits (3 merges) and touches 53 files.

What I read:
- the new notes `0093`–`0096` and the addenda to `0080`, `0085`, `0090`, `0091` and `0092`;
- `docs/arkitektur/granssnitt.md` and `moduler.md` as each commit left them;
- every production diff in `format`, `sim`, `ai`, `client-core` and `client-gdx`;
- the changed test helpers (`SoakTest`, `ClassBalanceTest`, `TeamMatches`);
- the build files.

The only file I wrote is this report. `git status` in `w8m` was clean at the end.

Severity: **Obstacle** means the gate must not be passed. **Defect** means it should be fixed in the wave. **Note** means record it, or fix it when convenient.

**Verdict: no obstacle from the architecture.**
- **Round 2's four defects:**
  - D1 and D2 are closed. One small piece of D1's kind of drift came back with `0096` (N1 below).
  - D3, `check` red on purpose, is closed in substance: the failing proof now passes, by `0093`'s and `0096`'s word. But nobody has run `check` as a whole at the tip, and the one whole `:ai:slowTest` hung. That is this round's one defect (D1).
- **Round 2's notes:** N3 and N4 are closed. N1, N2, N5, N6, N7, N8 and N9 stand.
- **The four new api and format changes** (`0095` the gamepad, `0096` personalities format 2, `0096` `defendEvery`'s new meaning, and the Javadoc of `d4fbe8f`) each carry their note in the same commit. Each also brings `granssnitt.md` along, and `moduler.md` where a module's contents changed.
- **The data commits** (`0093` ship values, `0094` Belägringen) change no format.
- **`client-gdx`** got thinner: the button-to-action rules moved from `GdxGamepads` into `InputMapper`.
- **`allowedModuleDependencies` and every build file** are unchanged.
- **New lines in `sim`, `format` and `ai`:** I found no hashing collection, clock, `Random`, `Math`, thread or non-final static.

## What I ran, and what I did not

**Checked (read or run by me):**
- `git log`, `git show --stat` and `git show` for each non-merge commit in the range, and for each production file named in the brief.
- **Format 1 sample.** `git show 4f9bf14^:assets/data/personalities.json | cmp - format/src/test/resources/data/v1/personalities.json` reports no difference: the sample is the shipped version-1 file, byte for byte.
- **Build files.** `git diff --stat 8d1a7ce..16a0993` is empty for `build.gradle.kts`, `build-logic/`, `archtest/`, `tools/`, `settings.gradle.kts` and every module's `build.gradle.kts`.
- **Determinism search.** I searched the added lines of `sim/src/main`, `format/src/main`, `ai/src/main` and `session/src/main` for `Math.` (other than `StrictMath`), `HashMap`, `HashSet`, `Map.of`, `Set.of`, clocks, `Random`, `Thread`, `parallel`, `System.out`/`err`, `printStackTrace` and non-final statics. There were no hits. The new statics are `private static` methods, or `private static final` constants and `List.of` lists.
- **Callers.**
  - `PersonalitiesDef`'s canonical constructor: no Java code calls it outside the reader.
  - `BotsDef.Behaviour(`: only its declarations, at `BotsDef.java:124, 212, 325`. The two convenience constructors still have no caller.
  - `Feats.forget` and `SlingPassages.forget`: both are called by the destroy path (`World.java:455`, `Feats.java:96`) and now by `bringBackDry` (`World.java:569–570`).
- **Step order in `World.step`** (`World.java:494–534`): `bringBackDry` runs before `feats.step` in the same step, so the new `forget` takes effect in the step the ship comes back.
- **The `slowTest` task's configuration** (`build-logic/src/main/kotlin/fysix.java-base.gradle.kts:67–76`).

**Not run, as the brief asked:** Gradle of any kind (`quick`, `check`, `slowTest`, `kravCheck`, `labb`, archtest) and any compilation. So I have not seen any test pass or fail at `16a0993`. Where I say a test passes, I am repeating the note that says so.

**A build I need:** one whole `./gradlew check` at `16a0993`, run after the endurance run has finished with the worktree (D1).

## Round 2's findings at `16a0993`

| Round 2 | Now | How (commit) and how I know |
|---|---|---|
| **D1** documents and a message wrong about the bots' and personalities' formats | **Closed**, with a small new slip (N1) | `d4fbe8f`: <br>- `granssnitt.md:33` says bots 4. <br>- `granssnitt.md:28` describes the keep-away as `DuelBot` flies it. <br>- `moduler.md:25` names `mode.dryTime`. <br>- `StandingsChecks`' `keepAway` refusal names the closing-in distance. <br>Read in the diff |
| **D2** `Bots.duel` (kit) Javadoc before `0092` | **Closed** | `d4fbe8f`, `Bots.java:47–63`, now names all three: <br>- the bot's own blast at the meeting point or at the bomb's end; <br>- the afterburner only below the approach speed and above `burstAbove`; <br>- the fuel-saving mode. <br>These are the three points I listed against `DuelBot` in round 2 |
| **D3** `check` red on purpose | **Closed in substance; replaced by D1** | `94182ac`: `ClassBalanceTest` asserts the band for Dag (both traits ½) only, and the ship values were retuned. `0093` and `0096` report it passing, run class by class. Not seen by me. `check` as a whole was not run (D1) |
| **N1** bots format 4 made and replaced in one round | Open, as accepted | Unchanged |
| **N2** unused `BotsDef.Behaviour` constructors | Open | No caller (searched above) |
| **N3** personality effects unbounded | **Closed** | `d4fbe8f`: <br>- `StandingsChecks.WHOLE_VALUES` keeps `defendEvery` out of the effect targets, and `StandingsFormatTest` refuses an effect on it. <br>- Shares above 1 are kept on purpose, and `PersonalitiesDef`'s Javadoc lists what each one means. <br>- `PersonalityTest.everyNamedOpponentFlies…` guards the scaled values: finite, positive where the data's are, and whole numbers untouched. <br>This is a decision, not a clamp, and it is recorded (`0092` addendum) |
| **N4** `MissionDef.LOST`/`HAS` silent on held pickups | **Closed** | `d4fbe8f`, `MissionDef.java:320–325, 374–378`, plus the `0091` addendum |
| **N5** two balance proofs fly two bots | Open | `0096` (slow tests): `TeamBalanceTest` still flies the cannon-only bot |
| **N6** `GameBots` hand-copies `GameMatch` | Open, and **widened** | `4f9bf14` adds a hand copy of `DuelSetup`'s seating to `SoakTest` (N3 below) |
| **N7** `SharedFrame.clear` loop with no bound of its own | Open | `SharedFrame.java:147` unchanged |
| **N8** `0090` status "being written" | Open | `0090:3` still reads "being written", and `be38afd` added another addendum under it. `docs/adr/README.md:5` knows only "gäller" and "ersatt av" |
| **N9** clock limits in fast tests | Open | No `archtest` change |

## State per module at `16a0993`

| Module | State |
|---|---|
| `format` | **Personalities format 1 → 2** (`4f9bf14`, `0096`): <br>- `PersonalitiesDef.teamOrder`, documented. <br>- `FormatVersion.PERSONALITIES = 2` (`:101`). <br>- `PersonalitiesV1ToV2` gives a v1 file the order of its `bots` and refuses `teamOrder` in v1. <br>- `Formats.readPersonalities` runs the migration. <br>- `StandingsChecks` asks for every bot's name once, with a named refusal for each fault. <br>- The v1 sample is byte-identical to the shipped v1 file, and `NullsTest` now walks it. <br>**Also in this range:** <br>- `d4fbe8f`: `defendEvery` is no longer an effect target. The personalities format is not frozen and the change is recorded, so changing it within the version was in order. <br>- `85670d2`: `BotsDef.Behaviour.defendEvery`'s Javadoc widens its meaning to Håll zonen, with no version change. The bots format is not frozen (`0069:138`), and `0096` records the change. <br>Findings: N1 |
| `sim` | **One change** (`be38afd`): `World.bringBackDry` also forgets passages and feats, as the destroy path does (`World.java:564–571`). <br>- Both `forget`s walk indexed arrays. <br>- They run before `feats.step` in the same step (`World.java:530`). <br>- No new state or order dependence. <br>`0090`'s addendum reports the reference sums unchanged; I did not run them |
| `ai` | **`TeamTasks`** (`85670d2`) gains `zoneFor`, `contests`, `aloneOfTeamIn`, `inside`, `rivalIn` and `clearOfBodies` (`TeamTasks.java:582–683`). <br>- They walk ships and bodies by index, use `StrictMath`, and keep no state. <br>- Ties are broken by first index (`<`), so the result does not depend on any hash or address order. <br>- `contests` divides by `(int) defendEvery`. The bots' check requires it whole and at least 2, and since `d4fbe8f` no personality can scale it, so neither division by zero nor a silent cut can happen. <br>- Bots still give only `PlayerInput`; nothing in `ai/src/main` touches the simulation another way. <br>Findings: N4 |
| `session` | No change |
| `client-core` | **`clientcore.api`** (`810bb00`, `0095`): <br>- `GamepadState` now carries the stick, the triggers and a `Set<PadControl>`. The compact constructor copies it into an unmodifiable `EnumSet` and refuses analogue controls given as buttons. <br>- `PadControl` is new, and every constant has Javadoc. <br>- `InputMapper.gamepadControls` and `heldPadControls` are new queries. `0034:19` counts new queries on the frozen `InputMapper` as additions, and no signature changed. <br>- `PAD_LAYOUT` (`InputMapper.java:331–346`) holds the layout. <br>**`internal`:** <br>- `DuelSetup.GOALS[][]` and `DEFAULT_GOAL` (`DuelSetup.java:96–108`, `0094`). <br>- `DuelSetup.nameBots(names, teamOrder)` (`:312–313`, `0096`), fed by `GameFlow.java:221`. <br>- The controls menu and the key tester name the pad's controls through the texts. <br>`client-core` may use `Math`. Findings: N2, N6 |
| `client-gdx`, `desktop` | **Only `GdxGamepads` changed.** It now reads the stick, the two triggers (an axis, or a button where the pad gives one) and eleven buttons into a `GamepadState`. It holds no `if` about game rules; before, it decided that A or RB fires. The two axis numbers are device facts, not tuning. **Thinner than before.** `desktop` is unchanged |
| `editor-core`, `lab` | No change |
| Build | No change. `allowedModuleDependencies` (`build.gradle.kts:100–117`) still agrees with `moduler.md`. No new cross-module import: `client-gdx` reaching `clientcore.api.PadControl`, and `client-core` reaching `format.api.PersonalitiesDef.teamOrder()`, use dependencies they already had |

### Each api or format commit, and its documents

| Commit | api / format files | `docs/adr` and `docs/arkitektur` in the same commit |
|---|---|---|
| `d4fbe8f` | `MissionDef`, `PersonalitiesDef` (Javadoc), `StandingsChecks` (refusal), `Bots` (Javadoc) | `0091` and `0092` addenda, `granssnitt.md`, `moduler.md` |
| `810bb00` | `GamepadState`, `PadControl` (new), `InputMapper` | `0095`, `granssnitt.md` (rows 66–68), `moduler.md` |
| `85670d2` | `BotsDef` (Javadoc: `defendEvery`'s meaning) | `0096`, `granssnitt.md` (row 31), `moduler.md` |
| `4f9bf14` | `PersonalitiesDef`, `FormatVersion`, `Formats`, `PersonalitiesV1ToV2`, `StandingsChecks` | `0096`, `0085` addendum, `granssnitt.md` (rows 28, 33), `moduler.md` |
| `94182ac` | none (ship data, ship format unchanged) | `0093`, `0080` and `0092` addenda |
| `0675d1a` | none (`DuelSetup` internal; mission data, mission format 1) | `0094` |
| `be38afd` | none (`sim.internal`) | `0090` addendum |

FX_R18.25 holds for every commit in the range.

## Findings

### Obstacle

None.

### Defect

**D1. Nobody has run `check` as a whole at the tip, and the slow tests have no time limit.**
- **What:**
  - `0093` ("Checks run") reports that `./gradlew :ai:slowTest --rerun`, the whole task, hung. Four of its five classes wrote their reports. The task then stood "with no CPU for 9 h 41 min" while free disk fell to 731 MB, until it was stopped. It wrote no results.
  - Since then the slow classes have been run one at a time (`0093`, `0096`). `0096`'s list of what was not run says "The soak and `check` were not run".
  - So nobody has seen `check` complete since round 2's D3, when it was red on purpose. That includes `slowTest` across all modules, the render tests and `timedTest`.
- **Where:** `build-logic/src/main/kotlin/fysix.java-base.gradle.kts:67–74`. The `slowTest` task sets no `timeout`, and no `maxHeapSize` either, so the worker gets Gradle's default heap. The fast `test` task gets `1g` and `-XX:+UseSerialGC` (`:49–50`).
- **Why it matters:**
  - The gate needs a green `check`.
  - The pre-push hook runs it (`tools/hooks/pre-push`).
  - A task that can stand still for ten hours with no verdict is a build that can show nothing and look like it is still working.
  - Why it hung was not traced. Low disk and swap is `0093`'s guess, not shown. Running each class alone shows that each class passes, not that the task as a whole completes.
- **Fix:**
  - Run `./gradlew check` once at the tip, after the endurance run releases the worktree, and record the result in the gate report.
  - **Build rule:** give `slowTest` (and `timedTest`) a Gradle `timeout`, for example 30 minutes for `slowTest`, so that a hang fails the build by name. Give `slowTest` the same `maxHeapSize` and collector as `test`, since `ClassBalanceTest` and `BotLadderTest` run parallel streams in that JVM.

### Notes

**N1. The `FormatVersion` row and the `format` row now state the personalities' version twice, differently.**
- **Where:**
  - `docs/arkitektur/granssnitt.md:33` lists "… personligheter 1 och turnering 1 (`0082`); personalities 2 since `0096`".
  - `docs/arkitektur/moduler.md:25` says "`RankingDef`, `StandingsDef`, `PersonalitiesDef`, `TournamentDef`, var och en version 1 … ; the personalities version 2 …".
  - `granssnitt.md:28` likewise begins "`keepAway`, en andel av skjutavståndet; since `0092` a share of the distance it closes in to …". The first clause is no longer true, and the second corrects it.
- **Why it matters:** each sentence starts with something false and then corrects it. A reader who stops at the first clause gets the wrong version. This is the fourth round in which this row or its neighbours have drifted. Round 2's build rule was not built (`0092` addendum, "Not done").
- **Fix:**
  - Change "personligheter 1" to "personligheter 2 (`0082`, `0096`)".
  - Drop "var och en version 1" in favour of each format's own version.
  - Drop the first clause of the `keepAway` sentence.
  - **Build rule (repeated):** a fast `format` test that parses `granssnitt.md`'s `FormatVersion` row and requires each "name N" pair to equal the constant in `FormatVersion`.

**N2. `DuelSetup.GOALS[][]` and `DEFAULT_GOAL` keep measured limits in code (`0094`). Judged against `CLAUDE.md`.**
- **What:** `DuelSetup.java:96–108` holds, for each team mode, the score limits the setup offers and its default. Samlarkamp is {10, 20, 30} with 20 as the default; Håll zonen is {30, 60, 100} with 60. `0094` ("Where the values live") gives its reason: no data file holds them without a format change. The rule set has no score limit. The tuning file holds single numbers, and these are the menu's choices, like `MINUTES` and `SERIES`.
- **Judgement:** these are tuning values, but keeping them in code for now is defensible. A Note, not a defect.
  - **Against `0094`'s reading:**
    - `CLAUDE.md` says "Avstämningsvärden i datafiler, aldrig som tal i koden". Its table says that when a format must change, you change it with a note. "It would need a format change" is not, by itself, an exemption.
    - The defaults 20 and 60 are not neutral menu steps the way 2/3/5/10 minutes are. `0094` chose them from a probe of how fast the bots score ("about two loads home a minute", "a point a second"), and leaves them open to the customer. That makes them tuning values.
    - They are coupled to things that live in data: how many crystals a level has, `collect.carry`, the bots' values. If those change, the right defaults change too, and nothing will say so.
  - **For it:**
    - The project's practice puts the setup's choices in code: `MINUTES`, `SERIES` and the old `GOALS` all were, and no earlier review objected.
    - Moving one table on its own would split the setup's choices between code and data.
    - The open customer question (`0094`, question 1) may change them anyway.
- **Smaller point:** `GOALS` and `DEFAULT_GOAL` are matched by position to the team modes in `MODES` (`mode - FIRST_TEAM`), with only comments naming the rows. A reordered or inserted mode would shift them silently. `TeamGameTest.eachTeamModeOffersLimits…` walks each mode by its menu name, so it would catch a shift for today's five modes.
- **Fix:** keep them for the gate. If the customer moves them after the play test, or a further per-mode setup value appears, move the setup's choices together (`MINUTES`, `SERIES`, `GOALS`, `DEFAULT_GOAL`) into data, with one note: for example a `setup` file, or a per-mode field in the rule sets. Do not move them one table at a time.

**N3. `SoakTest` now hand-copies `DuelSetup`'s seating as well (this widens round 2's N6).**
- **Where:** `ai/src/test/.../SoakTest.java:397–413`. The first place flies `named.get(seed % 8)`, the others take `teamOrder` minus that name, and the teams alternate by place.
- **Against what:** `DuelSetup.freeName`/`botNameOf` (`DuelSetup.java:327–377`) works differently: a seat's bot is the seat's own named bot (Ada for seat 1), not one that turns with a seed, and free places start after the four seats.
- **Effect:** the soak's teams are a variation on the game's seating, close to it but not the same. `0096` says the soak "seats as the game seats", which is approximately true. `TeamSeatsTest` shows the game's seating, but nothing ties the soak's copy to it. `ai`'s tests cannot see `client-core`.
- **Fix:** put the pure rule ("the free places' names, given the seats' bots' names, the team order and a count") in `format.api.PersonalitiesDef` or `ai.api`, and have `DuelSetup` and the soak both call it. Or say in `SoakTest` that its seating deliberately differs from the game's.

**N4. Bodies now block the hold task's line of fire but not the duel bot's own.**
- **What:**
  - `TeamTasks.clearOfBodies` (`TeamTasks.java:664–683`) is a new check of a line of sight against bodies. `holdTask` uses it only to decide whether to attack or to contest (`:533–537`).
  - `DuelBot`'s own "in sight" (`DuelBot.java:441–443`, and `:817`) still checks walls only (`Walls.clearLine`), in every mode. `0096` says so itself ("The bot's own check of a line of sight … sees walls only").
  - The new check also ignores walls, so a rival behind a wall in a zone is attacked rather than contested.
- **Why it matters:** the idea "can I shoot at it" now lives in two places with two different answers. A later fix to one will miss the other.
- **Fix:** one helper in `ai.internal` (beside `Walls.clearLine`) that checks walls and bodies, used by both. Whether the duel bot should stop firing into planets is a behaviour question for the bots' review, not mine.

**N5. `ClassBalanceTest.theClassDuelsOfEveryNamedPersonalityAreReported` is a five-minute report inside `check`.**
- **Where:** `ClassBalanceTest.java:264` (`0093`: "about 5 minutes (295 s)"). It asserts only that each pair was played 40 times.
- **Why it matters:**
  - `CLAUDE.md` says "Ett test visar ett beteende". This one produces data for the customer's question.
  - It roughly sextuples the class class's share of `slowTest`. It was in the task that hung (D1).
  - The test shows that 48 tables were written, not a behaviour.
- **Fix:** move it into a measurement task like `labb` or `soak` (not in `check`), writing `ai/build/bots/klasser.md` on demand. Or keep it, and say in `0093` that `check` carries a report on purpose until the customer answers `0092`'s D2.

**N6. Small things in the gamepad change (`0095`).**
- **The layout table is mutable.** `InputMapper.PAD_LAYOUT` (`InputMapper.java:331`) is a mutable `EnumMap` behind `static final`, filled in a static block. Nothing writes it afterwards, but `gamepadControls` returns its lists directly. The lists come from `List.of`, so they are immutable. Wrapping the map in `Collections.unmodifiableMap` would make the intent hold.
- **One text is never shown.** `pad.start` exists only because `SettingsEditor.padKey`'s switch is exhaustive. No action maps to `START`, and the key tester leaves on Start, so the text is never shown (`0095` lists it as not reached). That is acceptable: the exhaustive switch is the guard.
- **Recorded, no finding:** `0095` does not say that `InputMapper` is frozen since `0034`. The change fits `0034:19`'s definition of an addition (new queries, no signature change). The behaviour change, Back no longer pauses or goes back, is recorded in `0095`'s Consequences.

**Still open from round 2, unchanged:** N1, N2, N5, N7, N8 and N9, as in the table above. Round 1's N1, N2, N3, N8, N9 and N12 were carried by round 2 and are untouched here.

## Determinism, beyond what `archtest` checks

All of this I checked by reading:
- **The added lines in `sim`, `format` and `ai`** have no hashing collection, clock, `Random`, `Math`, thread, parallel stream or non-final static (search above).
- **The new statics in `format`** are `private static final` `List.of` (`WHOLE_VALUES`) and `String` (`PersonalitiesV1ToV2.FIELD`). Neither can be changed.
- **Order in `TeamTasks`:** zones in `teams.zones()` order, ships and bodies by index, ties to the first. `rank` and `contests` count by slot. No result depends on the order of a set.
- **`World.bringBackDry`** adds two `forget` calls on arrays indexed by ship. Both are already part of the destroy path, and their order relative to `feats.step` is fixed. Round 2's remark on the `||` chain at `World.java:501–503` stands: only one mode's dry rule can be on.
- **`client-core`'s seating** is `List.copyOf(teamOrder)`, walked by index. It decides only names and personalities, which reach the simulation through `Bots.rival` and then through `PlayerInput` alone.
- **The test helpers** (`SoakTest`, `ClassBalanceTest`) use seeded, index-ordered seating and ordered parallel streams over immutable inputs, as in round 2.

`0093`, `0090` (addendum) and `0096` say the reference sums did not move: `0xf4e9a937045e0a77`, `0x67babce9189b0f90`, and the lab's `0x3109249f7b185a09`. I did not run them.

## What I could not check

- **Anything in Gradle** at `16a0993`, as the brief asked:
  - that `quick` passes, or how long it takes;
  - that archtest's rules and planted faults still report;
  - `kravCheck`;
  - the reference sums;
  - that `ClassBalanceTest`, `TeamBalanceTest` and the other slow tests pass;
  - that `check` completes (D1);
  - any render test or image. `0094` and `0096` list five team scenes and `game-classes.png` as likely to move.
- **Whether `GdxGamepads` reads real pads as intended:** axis 4 for the left trigger, and the `ControllerMapping` buttons. I have no gamepad, and `0095` says the same.
- **Any of the notes' measurements:** the class tables of `0093`, the limits probe of `0094`, and the contest and seating probes of `0096`. These are the bots' and the telemetry reviews' to weigh.
- **Whether the gamepad layout feels right**, whether contesting bots and the new team seats are fun or feel fair, and whether the per-mode limits make good matches. These are for the play test and the customer.
