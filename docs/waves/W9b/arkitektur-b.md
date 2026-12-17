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
