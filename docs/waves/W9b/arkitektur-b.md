# W9b part B: architecture review (the laser alone and one hit, FX_R06.12)

Reviewer: `arkitekturvakt`. Reviewed: commit `23629a26` on top of `99759928` (branch `w9b-b`), with `docs/adr/0113`. Written in English at the customer's request.

## Verdict

No Hinder. The format change is built the way earlier waves built theirs:

- rule format 2, a migration (`RulesV1ToV2`) and a sample in version 1;
- `onlyWeapon` listed as null by design in both places (`JsonCodec`, `NullsTest`);
- the format 1 constructor kept;
- the ADR, and the `granssnitt.md` rows for `RuleSet`, `FormatVersion` and `Pilot`.

Both hand copies of a rule set in main code carry the two new fields. Module boundaries and the determinism rules hold.

There are three Brister:

- the new rules are not in the match's state sum, though `0034` says the rule set is;
- the game's display names the class's own weapon, not the laser the ship fires;
- the new refusal and the re-arming of pilots are not in `sim.api`'s Javadoc or in the `Simulations` row.

## State per module

| Module | What changed | State |
|---|---|---|
| `format` | `RuleSet.onlyWeapon`, `oneHit`, the format 1 constructor, `RulesV1ToV2`, `FormatVersion.RULES = 2`, a blank-weapon check, `MAY_BE_NULL` | Migration and v1 sample present. The sample is byte for byte the shipped `modern.json`, which stays at version 1. The migration follows `ShipV5ToV6`'s pattern. |
| `sim` | `Pilot.armedBy` (api), `Rules.oneHit`, the one-hit branch in `Combat.hurt`, a refusal in `LevelRules`, pilots armed in `World` | `LinkedHashMap`, `List.of`, a sequential stream. No new static state and no new collections of a forbidden kind. `archtest` passes. |
| `client-core` | `RULE_SETS` gets a third path, the bot gets the armed class, `GameMatch.timed` copies all 20 fields, `en.json` names it | Logic stays in a pure module. The display still uses the unarmed class (B2). |
| `editor-core` | `Checks.timed` copies all 20 fields | Correct |
| build, `archtest` | Unchanged | No rule removed or weakened. No file under `archtest/` or `build-logic/` is in the diff. |

## Findings

### B1 (Brist): neither new rule is in the match's state sum

- **Where:**
  - `sim/src/main/java/net/force2dev/fysix2/sim/internal/Rules.java:83-97`: `hash` mixes 5 numbers and 8 flags, not `oneHit`.
  - `docs/adr/0034-vad-som-fryses-vid-w3-grinden.md:29`: "Regeluppsättningen ingår i en matchs tillståndssumma, eftersom den avgör vad som händer härnäst".
- **Measured:** my own probe test in a scratch worktree at `23629a26`, since removed. It runs a duel of two test fighters on an open level and changes only the rules.
  - Four rule sets: Modern; Modern with `oneHit`; with `onlyWeapon: laser`; with both.
  - All four give the same sum at tick 0, `0x75d8e4d09988700e`.
  - `onlyWeapon` reaches the sum only indirectly, through the rounds list of the armed class. That list differs only when the original class has a mount with a magazine (the shipped fighter's bomb does; the test fighter's cannon does not).
  - `oneHit` never reaches the sum until a hit has already made the states differ.
- **Why it matters:**
  - `0034` put the rules into the sum so that two machines that set up a match differently are caught at the first comparison, not when play has already diverged.
  - That is the comparison W10's network play will make. Two peers with a different `oneHit` agree on every sum until the first shot lands.
- **Fix:**
  - In `Rules.hash`, mix the new rules only when they are set, so that every existing sum holds, as `Ships.hash` does for the side thrusters:
    - `oneHit`: mix a marker when it is true.
    - `onlyWeapon`: hold it in `Rules` and, when it is not null, mix a marker plus a deterministic number for it. Either its index in `setup.weapons()` or `String.hashCode`, which the JLS specifies.
  - Add a test: two setups that differ only in `oneHit` (and only in `onlyWeapon`) give different sums at tick 0. Modern's sum stays as it is (`MatchDeterminismTest` keeps passing).
  - Say in `0113` that the sum covers the two rules only when they are set.

### B2 (Brist): the game's display names the class's own weapon, not the laser

- **Where:**
  - `client-core/src/main/java/net/force2dev/fysix2/clientcore/internal/GameMatch.java:186-187`: `flies.add(ship)`, the unarmed class.
  - `GameMatch.java:312`: `picture.classes(flies, …)`.
  - `GameView.java:1290-1292`: `weaponLine(classOf(slot), …)`.
  - `GameView.java:1312-1319`: the second mount's line reads the unarmed class too.
- **Measured:** my probe in a scratch worktree, since removed. It is the match of `LaserOnlyInTheGameTest`: "Bara laser", Månringen, two hard bots on fighters, 30 s. Both players' displays read `Fart … Kanon (energi)`, while every shot fired was the laser. The kit line shows only the equipment, because the guard `second < status.rounds().size()` catches the one-mount status. That guard holds by luck, not by design.
- **Why it matters:**
  - **It contradicts the decision.** `0113` says the game gives a bot the armed class "so that the bot knows what it carries". The display is the player's way of knowing the same thing, and it is wrong in the one mode this part delivers.
  - **It is the hazard `armedBy` exists to prevent.** Every consumer of the class must remember to arm it. The bot was remembered, the display was not.
  - **The bot would have failed hard.** `DuelBot` indexes `rounds()` by mount (`DuelBot.java:702`, `777`, `868`), so a bot given the unarmed class would fail on a one-mount status.
- **Fix:**
  - In `GameMatch`, compute the armed pilot once per slot and use it for both the bot and `flies` (`flies.add(pilot.armedBy(rules).ship())`).
  - Extend `LaserOnlyInTheGameTest` to assert that each player's display line names the laser (`match.picture.hud(...)` is reachable from the test's package).
  - Related, for the setup screen and the human check: the setup still offers the second weapon and its rounds under "Bara laser", and they are ignored.

### B3 (Brist): `sim.api` does not say that the match re-arms its pilots, or that it refuses an unknown `onlyWeapon`

- **Where:**
  - `sim/src/main/java/net/force2dev/fysix2/sim/api/MatchSetup.java:17-21`: `@param rules`, `@param pilots`.
  - `sim/src/main/java/net/force2dev/fysix2/sim/api/Simulations.java:96`: `check(MatchSetup)`'s Javadoc, which lists what is refused. A search of `sim/api` for `onlyWeapon` or `0113` finds only `Pilot.java`.
  - `sim/src/main/java/net/force2dev/fysix2/sim/internal/LevelRules.java:150-156`: the new refusal.
  - `docs/arkitektur/granssnitt.md:8`: the `Simulations` row.
- **What:**
  - **The setup is not what flies.** Under rules with `onlyWeapon`, the pilots in `MatchSetup.pilots()` are not what the match flies: `World.java:191-192` replaces each by `armedBy(rules)`. So `ShipStatus.rounds()` has one entry where the setup's pilot had two.
  - **A new refusal.** `check` and `create` now refuse rules that name a weapon the match lacks.
  - **Neither is documented.** `Pilot.armedBy`'s Javadoc says "The simulation arms its pilots so itself". The contract of `MatchSetup` and `check`, where a caller looks, says neither thing.
- **Why it matters:** CLAUDE.md requires public interfaces to be understandable without the implementation, and the `granssnitt.md` row says `check`'s cases are in its Javadoc. The display bug in B2 is what happens when a caller reads `pilots` as what flies.
- **Fix:**
  - `@param pilots`: "under rules that name one weapon, each is flown as `Pilot.armedBy(rules)`, its rounds then full (docs/adr/0113)".
  - `@param rules` or `check`: "rules whose `onlyWeapon` is not among `weapons` are refused (docs/adr/0113)".
  - Add the same clause to the `Simulations` row of `granssnitt.md`.

### N1 (Notering): the copies of the rule set are fixed, but the trap that `0098` named is still there

- **Where:**
  - `docs/adr/0098-what-the-w8-gate-freezes.md:412-415` and `:468`, which list hand copies of `RuleSet` as a known limit: "Fix the copies when the format is next opened".
  - `GameMatch.java:341-364` and `editor-core/…/internal/Checks.java:321-346`.
  - `format/…/api/RuleSet.java:82` (the kept format 1 constructor).
- **What I checked:** every `new RuleSet(` in the repository.
  - **Main code:** only the two copies. Both now use the 20-value canonical constructor and pass `onlyWeapon` and `oneHit` through. Their callers are team matches (`GameMatch.java:160`), playback of a team recording (`DuelRecording.java:357`), the game's own level check (`GameData.java:430`) and the editor's check (`Checks.java:255`).
  - **Elsewhere:** the 17 other uses are tests, all through the format 1 constructor, where null and false are what they mean.
  - **Nothing drops the new fields today.**
- **Why it matters anyway:** the silent drop that `0098` described comes from the kept old constructor plus hand copies, and both are still there.
  - A later W9b part that adds a field to rule format 2 (allowed by `0113`'s condition 2) would follow the same pattern and keep a 20-value constructor.
  - Both copies would then compile and drop the new field silently in team matches, their playback and both checks.
- **Suggestion:**
  - **One copy method.** Replace the two copies by one method in `format.api`, `RuleSet.withTimeLimit(double seconds)`, so that no caller lists fields.
  - **A build rule** (cheap with ArchUnit): no class outside `format` and tests calls a non-canonical constructor of `RuleSet`. Planting a call in `client-core` would show it with a named failure.
  - **A sentence in `0113`:** a later part that adds a field to version 2 keeps no constructor of the earlier version 2 shape.

### N2 (Notering): the setup check judges the pilots the setup names, and the world flies the armed ones

- **Where:**
  - `LevelRules.java:134-147`: each class's weapons must be among the match's.
  - `LevelRules.java:170-178`: start points and lift-off, through `laden(pilot, …)` at `:982`.
  - Both use `setup.pilots()`. `World.java:191-192` flies `armedBy(rules)`.
- **What:** two consequences.
  - **Stray refusals.** A class whose own weapon the match lacks is refused even under rules that take that weapon away.
  - **Mass from the wrong pilot.** The laden mass used for the weakest engine is the unarmed pilot's. For the laser that check is stricter than the truth, since the laser has no rounds and the bombs are gone. But a future `onlyWeapon` with a heavy magazine would make the armed ship heavier than the one judged. The check could then pass a start point the armed ship cannot lift off from.
- **Why it matters:** the check's principle since `0065` is that it judges what is flown.
- **Suggestion:** arm the pilots once, in one internal place that both `LevelRules.problems` and `World` call. The weapon check can then stay on the setup's pilots, or move to the armed ones, by decision.

### N3 (Notering): `Pilot.armedBy` belongs in `sim.api`; two details of it

- **Placement:** I find it right.
  - **The sim's own rule.** It is the simulation's rule for what a slot flies, and the bot in `ai` must apply exactly the same rule without seeing `sim.internal`.
  - **Not in `format`.** In `format` it would have to restate `Pilot.fullLoad` and the meaning of mounts.
  - **An addition.** A new method on the record frozen at W5 (`0064`) is an addition in the sense of `0034` ("nya frågor är tillägg"), and `0113` and the `Pilot` row in `granssnitt.md` record it.
  - **A risk that remains.** Each consumer must remember to call it (B2). For W10, consider letting the world say what each slot carries, for example the weapon ids in `ShipStatus` or the armed classes in `WorldView`, so that a remote client does not have to re-derive it.
- **The early return** (`Pilot.java:123`): when the class already carries exactly the one weapon, the pilot is returned as it is, rounds included. In every other case the rounds become full. The Javadoc says "full". No shipped player class carries one weapon alone (the defender carries `laser` and `bomb`), so nothing differs today. Either drop the shortcut or say in the Javadoc that the rounds are then the pilot's own.
- **The canonical constructor in `sim`:** `armedBy` calls `ShipDef`'s 20-value canonical constructor (`Pilot.java:130-150`). If a later W9b part adds a component to ship format 6 (`0112`, condition 2) and keeps a 20-value constructor, `armedBy` silently drops it, which is the same trap as N1. A `ShipDef.withWeapons(List<String>, Map<String,Integer>)` in `format.api` would close it. At the least, `0112`'s condition 2 should name `armedBy` among the places to extend.

### N4 (Notering): recordings and data checksums

- **What I checked:**
  - `DuelRecording.data` (`DuelRecording.java:170-177`) sums the 18 data files and the chosen rule set's file.
  - `modern.json` and `klassisk.json` are untouched by the commit, so their checksums do not move.
  - "Bara laser" has its own file in its recordings' sum. `RULE_SETS` gains the new path at the end, so indexes 0 and 1 keep their meaning for the tournament file and `DuelSetup`.
  - `DuelRecording.words` finds the new path in a setup line.
- **Measured:** my probe recorded the 30 s "Bara laser" match above and played it back with `DuelRecording.play`. The end sum matched the live match, `0xb01a9ac130254356`.
- **What the recording holds:** the slot words record the setup's unarmed rounds (`3:AFTERBURNER:0,4:hard:fighter`), not what flew. Playback re-arms them the same way, so it is consistent. A reader of the setup line should know this, and W10 should too if it sends the slot word.
- **Suggestions:**
  - One sentence in `0113` on recordings: the slot word names the pilot as set up, and the match arms it.
  - Add the round trip to `LaserOnlyInTheGameTest` (`DuelRecording.play(data, "test", match.recording())`). It costs one line and guards the re-arming on playback.

### N5 (Notering): "one rule version for the wave" is stated with the conditions of `0112`

- **Where:** `0113`, Decision, last sentences; the `RuleSet` row of `granssnitt.md`.
- **What:** both conditions of part A's N2 are written down.
  1. Not frozen until W9b's gate, and nothing ships from `w9b` before it.
  2. A later part extends `RulesV1ToV2`.
- **Why the conditions are safe here:** rule sets are the game's own files only. `GameData.RULE_SETS` is a fixed list. Player files store a rule set's id (`RecordsDef`) or its path (the tournament file), never its contents.
- **The one follow-on:** because the codec refuses missing fields, a later part that extends version 2 must also rewrite `bara-laser.json`. That is implied but not said.

## What I checked

- **The commit:** all of `git show 23629a26`; `0113` in full; the freeze notes `0034`, `0064`, `0069` and `0098` (the rule set paragraphs `0098:405-415`, `:456`, `:468`); my part A report for the one-version conditions.
- **Uses across the repository:**
  - every `new RuleSet(`, and every main-code reader of `RuleSet`'s fields;
  - every `GameMatch.timed` and `Checks.timed` caller;
  - every `Bots.rival` and `new DuelBot` in main code (only `GameMatch`);
  - every consumer of `ShipStatus.rounds()` in main code;
  - every main-code reference to `data/rules/` and `RULE_SETS`.
- **Format:** the migration against `ShipV5ToV6`; the v1 sample against `modern.json` (identical); `bara-laser.json` against `modern.json` (same values apart from id, name, `standardFor` and the two new fields); `MAY_BE_NULL` and `NullsTest`; Javadoc of `RuleSet` (both constructors), `RulesV1ToV2`, `FormatVersion.RULES` and `Pilot.armedBy`.
- **Sim:** `Combat.hurt` and `destroy` (a one hit still emits `Damaged` before `Destroyed`, so listeners of `Damaged` see it); `Rules.hash`; `Ships.hash`; `LevelRules`' use of `setup.pilots()`.
- **Documents:** the `granssnitt.md` rows for `MatchSetup`/`Pilot`, `RuleSet` and `FormatVersion` updated; `Simulations` row not (B3). `material.md` lists the new file. No module dependency changed, so `moduler.md` is not due.
- **Runs**, in my own detached worktree at `23629a26`, with targeted tasks only. The worktree is removed and pruned.
  - `:archtest:test`: 27, 0 failures.
  - `:format:test`: 157 in 27 classes, 0 failures.
  - `:sim:test`: `LaserOnlyTest` and `DeterminismTest`, 8, 0 failures.
  - `:ai:test`: `MatchDeterminismTest`, 2, 0 failures.
  - `:editor-core:test`: 123, 0 failures.
  - `:client-core:test`: `LaserOnlyInTheGameTest` and `GameDataTest`, 4, 0 failures.
  - `:format:javadoc` and `:sim:javadoc`: clean.
  - Probes, deleted before removal: the state sum under four rule sets (B1); the display lines and the recording round trip of a "Bara laser" match (B2, N4).

## What I did not check

- `./gradlew quick` or `check` as a whole. I ran targeted tasks only.
- Render tests and golden images. A menu that lists the rule sets could change, but the setup screens show the chosen set, and I did not render them.
- A team mode, or a mission recording that names "Bara laser". I read the code paths and did not run them.
- A player flying a mother-ship class under `onlyWeapon`. `armedBy` keeps `mother()`, and I did not check whether a player can choose such a class.
- How the mode plays, and the hesitant duel bot. These belong to the human check and `flyglabb-domare`.
- Whether FX_R06.12 may be `klar` with B2 open. That is for `kravrevisor`.

## Round 2 (d7512154)

Reviewer: `arkitekturvakt`. Reviewed: `git diff 23629a26 d7512154` (commits `e065fd89` and `d7512154`), with `0113` as it now stands. I worked in my own detached worktree at `d7512154` under the scratchpad. It is removed and pruned. Probes and planted faults were made there only and reverted.

### Verdict

No Hinder, no Brist. All three round 1 Brister are answered in code and documents.

- **State sum.** The rules now enter the state sum, but the new test guards only half of it: taking `onlyWeapon` out of the sum passes (N6).
- **New API.** `RuleSet.withTimeLimit` and `ShipDef.withWeapons` are well placed and documented. `0113`'s status line does not name them (N8).
- **Outside part B.** `quick` failed once on a race in `kravCheck` (N7).

### What I ran

- **`./gradlew quick`.**
  - First run: failed in `:kravCheck`, `NoSuchFileException: …/testkit/build/test-results/test/binary` (N7).
  - Second run: passed. `kravCheck: 414 requirements, 272 done, 363 cited by tests`.
  - No rule is switched off or weakened: no file under `archtest/` or `build-logic/` is in the diff.
- **`./gradlew labb`:** exit 0, state sum 0x1e14f245d0ef8b0a, as before.
- **`:format:javadoc` and `:sim:javadoc`:** clean.
- **`kravGenerate`:** left the tree unchanged.
- **Faults planted,** one at a time:

| # | Fault | Caught by |
|---|---|---|
| P1 | `RuleSet.withTimeLimit` drops `onlyWeapon` and `oneHit` | `LaserOnlyRulesFormatTest.aTimedCopyKeepsTheOneWeaponAndTheOneHit` and the tagged `LaserOnlyInTheGameTest.everyClassAPlayerMayFly…` |
| P1b | `GameMatch.timed` goes back to a hand copy through the format 1 constructor | the tagged `LaserOnlyInTheGameTest.everyClassAPlayerMayFly…` |
| P1c | `Checks.timed` (editor) goes back to such a copy | **Not caught.** All of `:editor-core:test` passes. Harmless today, see N1 below. |
| P5 | `Rules.hash` mixes neither field | `LaserOnlyTest.theOneWeaponAndTheOneHitEnterTheStateSumOnlyWhenSet` |
| P5b | `Rules.hash` mixes `oneHit` but not `onlyWeapon` | **Not caught.** See N6. |
| P4 | The display given the unarmed class | `LaserOnlyInTheGameTest.inALaserOnlyMatch…` |
| P6 | `ShipDef.withWeapons` drops `sideThrusters` | the tagged `everyClassAPlayerMayFly…` |
| P7 | `withWeapons` drops `equipment` | `inALaserOnlyMatch…`, by `Pilot`'s own check ("cannot carry the afterburner") |
| P9 | `withWeapons` changes mass and turn rate | **Not caught.** See `flyglabb-b.md`, round 2, N5. |

### Round 1 findings

| Finding | Verdict | Grounds |
|---|---|---|
| B1 (Brist): neither rule in the state sum | **Answered, half guarded** | `Rules.hash` (`Rules.java:99–108`) mixes a marker for `oneHit`, and a marker, the length and the characters for `onlyWeapon`, each only when set. `String.charAt` is deterministic, and Modern's sums hold (lab sum and `MatchDeterminismTest` in `quick`). `0113` states it. The test catches removing both (P5) but not removing `onlyWeapon` alone (N6). |
| B2 (Brist): the display names the class's own weapon | **Answered** | `GameMatch.java:206` arms the pilot for the picture, as for the bot. For a mission's pilot under Modern, `armedBy` returns it unchanged, so nothing else moves. The test reads the HUD and catches P4. |
| B3 (Brist): `sim.api` silent on arming and the new refusal | **Answered** | Javadoc now says it in three places: `MatchSetup` `@param rules` (arms each pilot; the weapon must be among `weapons`), `Simulations.check(MatchSetup)` (reports such rules) and `Simulations.create(MatchSetup)` (one ship per pilot "as the setup's rules arm it"). The `Simulations` row of `granssnitt.md` says the same. `@param pilots` was left as is. The clause sits on `rules`, which is enough. |
| N1: hand copies of `RuleSet` | **Answered** | Both copies now call `RuleSet.withTimeLimit`. No `new RuleSet(` remains in main code outside `RuleSet.java`. The build rule was not taken: a hand copy put back in `Checks` passes (P1c). It is harmless there today, because the editor's check judges the unarmed pilots, so only the refusal of a missing weapon would be lost. A copy put back in `GameMatch` is caught (P1b). |
| N2: the setup check judges unarmed pilots | **Answered by decision** | `0113`: the check judges the pilots as set up; for the laser that is stricter than the truth. |
| N3: `armedBy` placement; the early return; the canonical constructor | **Answered** | `Pilot.armedBy`'s Javadoc now says that a class already carrying the weapon alone keeps the rounds it was given. The copy is `ShipDef.withWeapons` through the canonical constructor. Its "all else kept" is only partly tested (`flyglabb-b.md`, round 2, N5). |
| N4: recordings | **Answered by the note** | `0113` "Recordings" says the setup's pilots are stored and playback arms them, and that no test plays one back. |
| N5: one rule version for the wave | **Answered** | `0113` says a later part extends `RulesV1ToV2` and rewrites `bara-laser.json`. |

### The new API

- **`RuleSet.withTimeLimit(double)`** (`format.api`).
  - Javadoc: purpose, `@param` with "0 for no limit", `@return`, and the rule that a new field is carried here.
  - It goes through the canonical constructor, so it can only drop a field if someone adds a field and keeps a 20-value constructor.
  - `LaserOnlyRulesFormatTest` line 69 round-trips `bara-laser.json` through it and compares with `equals`. That catches any dropped field that the shipped file sets to a non-default value.
  - `RuleSet` is not frozen (`0069`, `0113`). The `granssnitt.md` row names it.
- **`ShipDef.withWeapons(List, Map)`** (`format.api`).
  - Javadoc: purpose, both `@param`s and `@return`.
  - The compact constructor copies both collections and refuses a null map, so a caller cannot alias them.
  - `ShipDef`'s format 5 was frozen at W8 (`0098`). A new method is an addition in `0034`'s sense, and the `granssnitt.md` row calls it one, citing `0113`.
  - No round-trip test exists (`flyglabb-b.md`, round 2, N5).
- **FX_R18.25.** `e065fd89` changes `format.api` and `sim.api` and carries `0113` in the same commit. `d7512154` changes tests and documents only.
- **Determinism.** No new static state, collections or threads. `Rules.onlyWeapon` is read only by `hash`.

### New findings

#### N6 (Notering): the state-sum test passes without `onlyWeapon` in the sum

- **What.** `LaserOnlyTest.theOneWeaponAndTheOneHitEnterTheStateSumOnlyWhenSet` (line 237) uses `duel`, whose fighters carry the cannon and the bomb (line 86). Arming them changes the rounds list from two mounts to one, and that reaches the sum by itself (round 1 measured the same path). So "laser" and "neither" differ whether or not `Rules.hash` mixes `onlyWeapon`. Planted fault P5b (the `onlyWeapon` block at `Rules.java:103–108` skipped) passes.
- **Measured** (probe, two test fighters with the cannon alone, weapons cannon and laser; probe deleted):
  - **At `d7512154`:** neither `0x75d8e4d09988700e`, `onlyWeapon` laser `0x565cd3e78f732d49`, `onlyWeapon` cannon `0x5462fb8a295fb442`.
  - **With P5b:** all three `0x75d8e4d09988700e`, which is round 1's B1 again for any class whose arming leaves its rounds alike.
- **Why it matters.** `0113` and the test's name claim the field enters the sum. W10's peers compare these sums, and the guard of half of round 1's B1 is incidental.
- **Fix.** Run the test's duel with a class that carries one weapon (`TestWorlds.fighter()`), or compare `onlyWeapon` laser with `onlyWeapon` cannon.

#### N7 (Notering, outside part B): `kravCheck` can race the test tasks

- **What.** `quick` depends on `kravCheck` and every module's `test`, with no order between them (`build.gradle.kts:14–23`, `:70–81`). `TestScanner.scan` walks the whole tree with `Files.walk` and filters `build/` out only after walking it (`TestScanner.java:63–74`). When a test task replaces `*/build/test-results/test/binary` during the walk, the walk throws.
- **Where.** My first `quick` in a fresh worktree: `NoSuchFileException …/testkit/build/test-results/test/binary`. The second run passed. `docs/waves/W1/arkitektur.md:376` saw the same and assumed another agent's build.
- **Why it matters.** A red `quick` that is not about the code costs a rerun, and it teaches people to rerun red builds.
- **Fix.** Skip `build` and hidden directories during the walk (`Files.walkFileTree` with `SKIP_SUBTREE`), or give `kravCheck` `mustRunAfter` every `test` task. A unit test of `TestScanner` with a vanishing directory would pin it.

#### N8 (Notering): `0113`'s status line names less than the note changes

- **What.** The status line says "Changes `format.api` (`RuleSet`, rule format 2) and `sim.api` (`Pilot.armedBy`)". Since `e065fd89` the note also adds `ShipDef.withWeapons` and `RuleSet.withTimeLimit` to `format.api`, and changes the contracts of `MatchSetup` and `Simulations` in `sim.api`. The body and `granssnitt.md` say all of it.
- **Fix.** Extend the status line, so that a search of the ADRs by interface finds it.

### Not checked

- A team mode, Waves or a mission played under Bara laser; a recording played back.
- Render tests of the setup screens.
