# W9b part C: architecture review (the shield in directions, FX_R06.11)

Reviewer: `arkitekturvakt`. Reviewed: commit `9cb87953` on top of `a724a463` (branch `w9b-c`), with `docs/adr/0114`. Written in English at the customer's request.

## Verdict

No Hinder, no Brist. The format change is built the way part A built ship format 6 and part B built rule format 2:

- the field joins ship format 6 under `0112`'s two conditions, which `0114` restates;
- `ShipV5ToV6` gives a version 5 class false, and refuses a version 5 file that names the field;
- the one other version 6 file, `scout.json`, gets the field;
- `DataChecks` refuses it on a mother ship and on a class with no shield;
- the 20-value constructor of format 6 is kept, and `ShipStatus` keeps its 19-value constructor;
- the ADR is in the same commit, and the `granssnitt.md` rows for `ShipDef`, `ShipStatus` and `FormatVersion` are updated.

No main code drops the new fields. The only `new ShipDef(` in main code is `ShipDef.withWeapons`, which carries `directionalShield`. The only `new ShipStatus(` in main code is `World`, which passes `sectors`. Module boundaries and the determinism rules hold, and `./gradlew quick` passes.

There are five Anmärkningar:

- the parts can leave the state sum without any test noticing (A1);
- "damage from no side" is decided by whether a caller passed the ship's centre (A2);
- the rule "four parts, each the class's shield" is restated in `ai` and `client-core` (A3);
- the `FormatVersion.SHIP` Javadoc still names only the side thrusters (A4);
- `0114` does not say that recordings move, and it names two reference images this commit does not contain (A5).

## State per module

| Module | What changed | State |
|---|---|---|
| `format` | `ShipDef.directionalShield` (last component), the old 20-value constructor, `withWeapons` carries it, `ShipV5ToV6`, `DataChecks` | Correct. The codec refuses the field when it is missing (`FAIL_ON_MISSING_CREATOR_PROPERTIES`) or null (`FAIL_ON_NULL_FOR_PRIMITIVES`). A primitive has no place in `MAY_BE_NULL`, and `NullsTest` needs no row. |
| `sim` | `ShipStatus.sectors` (api) and its 19-value constructor; `Ships.sectors`, `fillShield`, `emptyShield`, `sectorFacing`, the state sum; `Combat.hurt`, the recharge and `fillWeakestFirst`; the pulse in `Abilities` | Every write to `Ships.shield` goes through `hurt`, the recharge, `fillShield` or `emptyShield`, so the parts and the sum move together. It uses `StrictMath`, no new static state that is not final, and a fixed order of parts. `archtest` passes. |
| `ai` | `DuelBot.fullShield` counts four parts | Logic in a pure module. It restates the sim's rule with a literal `4` (A3). |
| `client-core` | The HUD line `hud.hullSectors`, four arcs in `GameScene`, texts in `sv.json` and `en.json` | Logic in a pure module. It reads `ShipStatus.sectors`, the sim's own figures. |
| `client-gdx` | Only `RenderProbe` and `GameRenderTest` (test sources) | Still thin. No main code changed. |
| `editor-core`, `session`, `desktop` | Unchanged | Their tests construct `ShipDef` through the 20-value constructor, which gives false. That is what they mean. |
| build, `archtest` | Unchanged | No rule removed or weakened. No file under `archtest/` or `build-logic/` is in the diff. |

## Findings

### A1 (Anmärkning): no test notices if the parts leave the state sum

- **Where:** `sim/src/main/java/net/force2dev/fysix2/sim/internal/Ships.java:601-606`. The parts are mixed into the state sum only for a class with the shield in directions.
- **What I did:** I planted a fault in my scratch worktree, then reverted it. The fault skipped that block (`directional(i) && i < 0`).
  - All of `:sim:test` passed.
  - `:ai:test --tests '*MatchDeterminismTest*'` passed.
- **Why it matters:**
  - The parts are state that decides what happens next. Two states with the same total but different parts take the next hit differently.
  - `0114` says "the state sum takes the parts". Today nothing guards that sentence. It is the same gap as part B's N6.
  - W10's peers compare these sums, so a gap in the sum shows up as a late, unexplained divergence.
- **Suggestion:** add a test to `DirectionalShieldTest`. Two defenders take the same damage, one on its front and one on its back, so their totals are equal. Assert that the sums differ. Also assert that a duel of fighters keeps its sum (the lab sum `0x1e14f245d0ef8b0a` already covers that).

### A2 (Anmärkning): "from no side" is decided by the hit point, not by the cause

- **Where:**
  - `sim/src/main/java/net/force2dev/fysix2/sim/internal/Combat.java:698`: `if (ships.directional(i) && x == ships.x[i] && y == ships.y[i])`.
  - Callers that pass the centre: `World.java:605` (zone), `World.java:622` (star) and `Waves.java:201` (wave).
  - `hurt`'s Javadoc (`Combat.java:653-657`) does not say that the point means anything.
- **What:**
  - The shared case is an unwritten protocol. A caller that passes the ship's own centre gets the damage shared over the four parts. Any other point gets one part.
  - Today it is right. I read every caller of `hurt`: shots, beams (the point where the beam meets the target's circle), ship and object contacts, and walls all pass a contact point. Zone, star and wave pass the centre.
  - But a future caller that has no contact point and passes the centre will silently get shared damage. A "no side" cause that passes some other point will silently hit one part.
- **Why it matters:** this is an internal method, so the Javadoc rule does not strictly apply. Still, the rule lives only in the comment in the method body, and the cause (`DamageCause.ZONE`, `STAR`, `WAVE`) already says what the coordinates are used to infer.
- **Suggestion:** decide by the cause, or pass an explicit flag. Then say in `hurt`'s Javadoc which causes are "from no side". The coordinates can stay as they are for the `Damaged` event.

### A3 (Anmärkning): "four parts, each the class's shield" is restated outside `sim`

- **Where:**
  - `ai/src/main/java/net/force2dev/fysix2/ai/internal/DuelBot.java:222`: `ship.shield() * (ship.directionalShield() ? 4 : 1)`, a literal that copies `Ships.SECTORS`.
  - `client-core/src/main/java/net/force2dev/fysix2/clientcore/internal/GameScene.java:192`: the full value of a part is taken from the class the picture holds for the slot (`shape.shield()`).
  - `sim/src/main/java/net/force2dev/fysix2/sim/internal/Ships.java:502-505` (`fullShield`): the rule itself.
- **What:**
  - Both consumers re-derive the sim's rule. `0114`'s first question to the customer is whether to split the class's shield over the parts, so the rule may change.
  - If it does, `Ships.fullShield` changes and the other two copies do not. The bot would then judge its shield against the wrong full value, and the arcs would show the wrong brightness. No test ties them together.
  - `MotherStatus` already solves the same need with a `fullShield()` of its own.
- **Why it matters:** this is the same hazard as part B's B2 (every consumer must remember the rule). It also affects W10, where a remote client should not have to re-derive it.
- **Suggestion:** put the rule in one place both sides can see. For example, a `ShipDef.fullShield()` in `format.api` (`shield * (directionalShield ? 4 : 1)`) together with a public constant for the number of parts, or a full value per part in `ShipStatus`. Then use it in `Ships`, `DuelBot` and `GameScene`.

### A4 (Anmärkning): the `FormatVersion.SHIP` Javadoc names only the side thrusters

- **Where:** `format/src/main/java/net/force2dev/fysix2/format/api/FormatVersion.java:46-47`: "version 6 what wave W9b adds, one version for the wave: the side thrusters (docs/adr/0112)".
- **What:** the `FormatVersion` row in `granssnitt.md` now says "the side thrusters, `0112`, and the shield in directions, `0114`". The code's Javadoc does not.
- **Why it matters:** it is small, but the Javadoc is where a reader of `format.api` looks first, and the next part that extends version 6 will copy whichever list it finds.
- **Fix:** add "and the shield in directions (docs/adr/0114)".

### A5 (Anmärkning): `0114` is silent on recordings, and names reference images that are not in the commit

- **Recordings:**
  - `defender.json` and `scout.json` are both in `DuelRecording.DATA` (`client-core/…/internal/DuelRecording.java:32-50`). Every duel, team or mission recording sums all 18 files, whatever classes it flew.
  - So this commit changes the data checksum of every recording. `Replay.requireMatches` (`session/…/api/Replay.java:102`) refuses one whose sum differs.
  - That is acceptable. A recording is bound to the program build anyway (`0050`; `Replay.java:91`), so no recording from before the commit would play back even without this change. No stored recording in the repository carries a data checksum: the only `.replay` fixture is the lab's version 1 flight.
  - `0112` said the same for `scout.json` in one sentence. `0114` says nothing, and lists "a recording … played back" only under "Not checked".
  - Suggestion: add one sentence under "Ship format 6, extended": the data checksum of every recording moves, which the build check already implies.
- **Reference images:**
  - `0114`, Tests (line 38), describes `game-classes.png` as changed and `game-shield-parts.png` as new.
  - Neither is in `9cb87953`. `game-shield-parts.png` does not exist in the tree, and `game-classes.png` was last changed in `644e0d53`.
  - So `GameRenderTest.aShieldInDirectionsShowsEachPartAsBrightAsItIsFullOutsideTheRingOfAFarShip`, which `matris.md` cites for FX_R06.11, cannot pass in `check` until a `golden` commit adds the image.
  - That is the order CLAUDE.md prescribes (a `golden` commit after `bildgranskare`). But FX_R06.11 is `klar` already, and the ADR reads as if the images were in. This is for `bildgranskare` and `kravrevisor`. I note it so that the golden commit is not forgotten.

## What I checked

- **The commit:** all of `git show 9cb87953` for `format`, `sim`, `ai`, `client-core`, `client-gdx`, the data files and the documents. I read `0114` in full, `0112`'s and `0113`'s notes on recordings, and `0098`'s section on the recording (`0098:335-360`).
- **Every constructor call in the repository:**
  - **`new ShipDef(`:** 31 sites. Main code has one, `ShipDef.withWeapons`, which passes the field. The rest are tests in `format`, `sim`, `ai`, `client-core`, `editor-core` and `session`, all through the 20-value constructor, where false is what they mean.
  - **`new ShipStatus(`:** 4 sites. Main code has one, `World.java:1042`, which passes `sectors`. In tests, `ai/…/AlteredView.java:61-79` copies a status through the 18-value constructor. That already dropped `abilityCharge` before this commit, and now drops `sectors` too. It is harmless, because the bots read neither. `CannonTest:418` and `MusicTest:118` build fixed values.
- **Other ways in:** no record in `format.api` embeds a `ShipDef`, and `Formats` has no `writeShip`. Ship classes are the game's own files only, so extending version 6 changes no player file. The only version 6 files are `scout.json` and `defender.json`, and no test fixture is version 6.
- **Old-version samples:** `format/src/test/resources/data/v5/ships/enemy-carrier.json` is read through `ShipV5ToV6` by `DirectionalShieldFormatTest`. `v4/ships/scout.json` covers the chain from version 4. The format version itself did not change in this part, so no new sample is due.
- **Writes to the shield:** every write to `Ships.shield` in `sim`. `MotherShips` keeps its own shield, and the format refuses the field on a mother ship.
- **Consumers of the shield in main code:** every `.shield()` and `sectors()` (`DuelBot`, `GameView`, `GameScene`, `MotherMarks`).
- **Javadoc:** `ShipDef` (`@param directionalShield`, the 20-value constructor, `withWeapons`), `ShipStatus` (`@param sectors`, the 19-value constructor) and `ShipV5ToV6`. All present. `FormatVersion.SHIP` is stale (A4).
- **`granssnitt.md`:** the `ShipDef` row (field, refusals, `0114`), the `ShipStatus` row (`sectors`, order, empty for a whole shield, `shield` the sum, 19-value constructor kept) and the `FormatVersion` row all match the code. No module dependency changed, so `moduler.md` is not due. `material.md` names `0114` for the defender.
- **Runs**, in my own detached worktree at `9cb87953` under the scratchpad. It is removed and pruned.
  - `./gradlew quick`: passed. `kravCheck: 414 requirements, 273 done, 364 cited by tests`.
  - `:format:javadoc` and `:sim:javadoc`: clean.
  - Faults planted, one at a time, each reverted:

| # | Fault | Caught by |
|---|---|---|
| P1 | `World`'s status passes no parts | Five tests of `DirectionalShieldTest` and `GameViewTest.aShieldInDirectionsIsShownInFourPartsAndAPartKnockedOutIsNot` |
| P2 | `ShipDef.withWeapons` drops `directionalShield` | `LaserOnlyRulesFormatTest.aClassArmedWithItsOwnWeaponsIsTheClassAsItWas` |
| P3 | `ShipV5ToV6` does not add the field | `DirectionalShieldFormatTest`, `SideThrustersFormatTest`, `MotherShipFormatTest`, `ShipsAndWeaponsFormatTest`, `FormatsTest` and `LaserOnlyRulesFormatTest`: every older ship fails to read |
| P5 | `Ships.hash` leaves out the parts | **Not caught** (A1) |

## What I did not check

- `./gradlew check`, render tests and reference images. That is `bildgranskare`'s work (A5).
- Whether left and right are drawn on the correct sides on screen. `GameViewTest` counts the arcs, and the picture is for `bildgranskare`.
- How the defender plays, whether 340 in all is too strong, and whether sharing a wave's damage over the four parts is fair, since a wave does have a direction. These belong to `flyglabb-domare` and the human check.
- A defender in Waves, in a team mode or under "Bara laser" in play, and a recording of one played back. I read the code paths; I did not run them.
- Whether the sum of the parts and `Ships.shield` can drift apart by rounding over a long match. They are updated by the same amounts in the same order. I did not measure it.

## Round 2

Reviewed: commit `14622e99` on top of `9cb87953` (branch `w9b-c`), with `docs/adr/0114` as rewritten. The design changed: the shield in directions is now a rule (`RuleSet.shieldsInDirections`, rule format 2) instead of a ship class field.

### Verdict

No Hinder, no Brist.

- **The ship format is back to what part A left.** `git diff a724a463 14622e99` touches nothing under `format/` except `FormatVersion.java`, `RuleSet.java`, `RulesV1ToV2.java` and the new `DirectionalShieldRulesFormatTest`. `ShipDef`, `ShipV5ToV6`, `DataChecks`, `defender.json`, `scout.json`, the `v4`/`v5` ship samples and `SideThrustersFormatTest` are byte for byte as at `a724a463`. The `ShipDef` row in `granssnitt.md` is as before, and so is `FormatVersion.SHIP`'s Javadoc.
- **The rule format change follows CLAUDE.md and `0113`'s two conditions.**
  - The field joins rule format 2, which is still W9b's one version and not frozen.
  - `RulesV1ToV2` gives a version 1 file false, and refuses one that names the field.
  - The version 1 sample (`format/src/test/resources/data/v1/rules/modern.json`) is read through it by the new test.
  - `bara-laser.json`, the one other version 2 file, gets the field.
  - The 18-value and 20-value constructors are kept and give false.
  - Nothing frozen is broken: `RuleSet` is not frozen (`0069`).
- **No main code drops the field.**
  - The only `new RuleSet(` in main code is `RuleSet.withTimeLimit` (`RuleSet.java:206`), and it carries the field.
  - Every main-code copy goes through `withTimeLimit`: `GameMatch.java:344` and editor-core `Checks.java:325`.
  - Nothing else in `client-core`, `session`, `editor-core` or the recordings builds a `RuleSet` field by field. They read it with `Formats.readRules` and pass it on whole.
- `./gradlew quick` passes. Javadoc is clean. No module dependency changed.

Of the round 1 findings:

- **Closed:** A1, A2, A4, and the recordings half of A5.
- **Partly closed:** A3.
- **Still open:** the image half of A5, waiting on the `golden` commit.

Two new Anmärkningar: A6 and A7.

### Round 1 findings

| # | Round 1 | State at `14622e99` |
|---|---|---|
| A1 | No test noticed if the parts left the state sum | **Closed.** `ShieldPartsSumTest` (`sim/src/test/…/internal/ShieldPartsSumTest.java`) builds two ships with the same total in different parts and asserts different sums. My planted fault P4 (the same as round 1's P5) is now caught by it. |
| A2 | "From no side" was told by the hit point | **Closed.** `Combat.fromNoSide(cause)` (`Combat.java:772-774`) decides it by `ZONE` and `STAR`. A sided hit now carries its own direction through `hurtFrom` (`Combat.java:688`). Wall and body contacts take the surface normal from `Mover.ContactListener` (`Mover.java:20-29`). Planted fault P7 is caught. |
| A3 | "Four parts, each the class's shield" restated outside `sim` | **Partly closed** (still an Anmärkning). `DuelBot`'s literal `4` is gone. But two places still re-derive "a full part holds the class's `shield`" on their own: `DuelBot.java:221-222` (`fullShield = ship.shield()`, compared with the weakest part) and `GameScene.java:192` (`shape.shield()` as a part's full value). `0114`'s question 2 to the customer, "split the class's shield over the parts?", would change `Ships.fillShield` (`Ships.java:519-524`) and not these two, and no test ties them together. The suggestion stands: a full value per part in `ShipStatus`, or one shared helper. |
| A4 | `FormatVersion.SHIP` Javadoc | **Closed**, because the field left the ship format. The `RULES` Javadoc (`FormatVersion.java:58-62`) and the `FormatVersion` row in `granssnitt.md` both name `0114`. |
| A5 | Recordings not mentioned; reference images not in the commit | **Recordings: closed.** `0114:47` says that a recording under "Bara laser" sums a changed file. With the ship files reverted, recordings under Modern and Klassisk sum exactly what they summed at `a724a463`. **Images: still open.** Neither `game-shield.png` nor `game-shield-parts.png` is in `14622e99`. `0114` names them, and FX_R06.11 cites `game-shield-parts.png`. The ADR says the `golden` commit will answer this. That commit is for `bildgranskare` and `kravrevisor`, and I note it so that it is not forgotten. |

### New findings

#### A6 (Anmärkning): no test fixes the side of a ramming or a loose object

- **Where:**
  - `sim/src/main/java/net/force2dev/fysix2/sim/internal/ShipCollisions.java:136-137`
  - `sim/src/main/java/net/force2dev/fysix2/sim/internal/LooseCollisions.java:346-347`
- **What:**
  - I flipped the sign of the direction for ship `a` in each file (planted faults P10 and P9). All of `:sim:test` still passed.
  - By reading, the code is right today. The normal is `a − b` (`ShipCollisions.java:93-94`, `LooseCollisions.java:274-275`), so `-n` points from `a` toward `b`.
  - The shot, the wall, the blast and the zone are each pinned by a test (P7, P8, P11 caught). The ramming and the loose object are not.
- **Why it matters:** `0114` lists "a ramming or a loose object: the side toward the other's centre" among the decided rules. A sign slip there would silently charge the wrong part. Round 1's `kravrevisor` N1 asked for a shot test and a ramming test, and only the shot test was added.
- **Suggestion:** one test in `DirectionalShieldTest`. Two ships under "Riktad sköld" ram head-on, so each loses only its front. Optionally, a loose object strikes one ship's side.

#### A7 (Anmärkning): comments and one ADR sentence still describe the class-based design

- **`Ships.java:83`:** "each ship's shield whose class has a shield in directions".
- **`Ships.java:613`:** "Only a class with a shield in directions has parts". Under the new design it is every shielded ship under the rule, `Ships.directional` (`Ships.java:507-512`).
- **`Abilities.java:229-230`:** "so that a full defender pulses as hard as before it had parts". It is every ship now.
- **`GameData.java:119-121`:** the Javadoc of `RULE_SETS` names the laser alone as W9b's addition, but not "Riktad sköld".
- **`0114:47`:** "so the index a recording names still means the same rule set".
  - A recording names the rule set by its path (`DuelRecording.java:63-76`), not by index. The index is used by the menus, `MatchSetup` and the tournament (`GameFlow.java:961`).
  - Appending is right either way, and `GameDataTest` pins the order. Only the wording is off.
- **Why it matters:** these are internal comments, so the Javadoc rule does not strictly apply. But they are the first thing the next reader of `Ships` and `Abilities` sees, and they now say the opposite of what the code does.

### What I checked (round 2)

- **The commit:** all of `git show 14622e99` in main code. I diffed `a724a463..14622e99` for `format/`, `assets/data/`, `editor-core/`, `session/` and `docs/arkitektur/`, and read `0114` in full.
- **Every `new RuleSet(` in the repository:** 21 sites.
  - Main code has one, `withTimeLimit`, which carries the field.
  - The rest are tests in `format`, `sim`, `ai`, `client-core` and `session`. They use the 18-value or 20-value constructor, which means false, except `DirectionalShieldTest` and `DirectionalShieldRulesFormatTest`, which pass the field.
- **Field-by-field copies in main code:** none. `GameMatch`, `BestTimes`, `GameView`, `DuelRecording`, editor-core `PlayData` and `Checks`, `StressMatch` and the lab scenes all read the record whole or copy it through `withTimeLimit`.
- **JSON codec:**
  - A version 2 file without the field is refused, naming it: I removed it from `bara-laser.json` and got "shieldsInDirections: the field is missing" from five tests, `NullsTest` among them.
  - The field is primitive, so it has no place in `JsonCodec`'s `MAY_BE_NULL` (`JsonCodec.java:185`), and `NullsTest` covers the new file.
- **Sim:**
  - `Rules.shieldsInDirections` is mixed into the sum only when set (`Rules.java:113-116`).
  - `Ships.directional` is the only gate (`Ships.java:507-512`). It is set once, through the `Ships` constructor from `World.java:239-241`.
  - A mother ship is excluded, and so is a class without a shield.
  - Every caller of `hurt`/`hurtFrom` passes a direction that matches `0114`'s list: shot, beam, wall/body by normal, ship, object, wave, zone, star.
  - `StrictMath` throughout. No new static state that is not final. `archtest` passes.
- **Recordings:**
  - The rule set is recorded by path, so appending `riktad-skold.json` leaves every existing name valid.
  - `DuelRecording.DATA` (`DuelRecording.java:32-50`) is unchanged, and so are the ship files in it.
- **Names and material:**
  - `rules.riktadSkold` is in `assets/text/names/en.json:37` (key from the id, as `0103` prescribes).
  - `docs/material.md` has the new row.
  - The round 1 `defender.json` row change is reverted with the file.
- **`granssnitt.md`:** the rows `RuleSet` (the field, both kept constructors, `withTimeLimit`), `ShipStatus` (`sectors`), `ShipDef` (unchanged from part A/B) and `FormatVersion` (`regler 2 … 0114`; `skepp 6` side thrusters only) all match the code.
- **Runs**, in my own detached worktree at `14622e99` under the scratchpad. It is removed and pruned.
  - `./gradlew quick`: passed. `kravCheck: 414 requirements, 273 done, 364 cited by tests`. The 4 min 07 s wall time was a fresh worktree with a partly cold cache, not a measure of `quick`.
  - `:format:javadoc`, `:sim:javadoc`, `:client-core:javadoc`: clean.
  - Faults planted, one at a time, each reverted:

| # | Fault | Caught by |
|---|---|---|
| P1 | `withTimeLimit` drops `shieldsInDirections` | `DirectionalShieldRulesFormatTest.aTimedCopyKeepsTheShieldInDirections` |
| P2 | `bara-laser.json` (version 2) lacks the field | `DirectionalShieldRulesFormatTest`, `LaserOnlyRulesFormatTest` (3), `NullsTest`: "the field is missing" |
| P3 | `RulesV1ToV2` does not add the field | `DirectionalShieldRulesFormatTest` (3), `FormatsTest` (3), `LaserOnlyRulesFormatTest` (2), `NullsTest` |
| P4 | `Ships.hash` leaves out the parts | `ShieldPartsSumTest` (A1 closed) |
| P5 | `Rules.hash` leaves out the flag | Not caught. Harmless: under the flag every shielded ship's parts enter `Ships.hash`, so the sum still differs. |
| P6 | `World` builds `Ships` with the flag false | Nine tests of `DirectionalShieldTest` |
| P7 | `fromNoSide` never true | `DirectionalShieldTest.damageFromNoSideIsSharedByTheFourParts` (A2 closed) |
| P8 | A wall's direction not negated | `DirectionalShieldTest.aWallIsTakenByThePartThatStruckItNotByThePartAheadOfTheFlight` |
| P9 | A loose object's direction for `a` flipped | **Not caught** (A6) |
| P10 | A ramming's direction for `a` flipped | **Not caught** (A6) |
| P11 | A blast's direction flipped | `DirectionalShieldTest.aBlastStrikesThePartThatFacesIt` |

### What I did not check (round 2)

- `./gradlew check`, the render tests and the two reference images, which are not yet installed (A5). That is `bildgranskare`'s work.
- `ClassBalanceTest` beyond `quick`, and how a match under "Riktad sköld" plays. That is for `flyglabb-domare` and the human check.
- A match under the rule set in Waves, a team mode or a tournament, and a recording of one played back. I read the paths; I did not run them.
