# W9b part B: requirements audit (kravrevisor)

Audited on branch `w9b-b` at `23629a26`, 2026-12-17, in the worktree `fysix2-w9b`. Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them. The audit covers one commit: `23629a26`, "a rule set with the laser alone, where one hit destroys", which sets FX_R06.12 to `klar` and adds `docs/adr/0113`.

**Verdict: `klar` on FX_R06.12 is earned.** I found no Hinder. There is one Brist, about a claim in `0113` that goes beyond the requirement and that no test guards. There are six Notering.

## What I did

- **What I read.**
  - The whole diff of `23629a26` in `format`, `sim`, `client-core`, `editor-core` and the assets.
  - The three test classes that `0113` names, and `GameDataTest`'s changed line.
  - `0113`, the plan's W9b section (`docs/genomforandeplan.md`, delivery 4 and "Läget med bara laser"), and what `0080`, `0086` and `0098` say about FX_R06.12.
  - The rows of FX_R06.12 in `krav.yaml`, `kravspecifikation.md` and `matris.md`.
  - `Combat.hurt` and `Combat.destroy`, the beam's hit (`Combat.java` line 228), `World`'s constructor, `LevelRules`, `Pickups`, `DuelSetup`'s rules row, `GameFlow.makeSetup`, `Texts.name`, and the shipped ship classes' weapons and energy.
- **A scratch worktree.**
  - I made a detached worktree at `23629a26` under my scratchpad (`wt-krav-b`), so the shared worktree was never built in.
  - I planted one fault at a time and reverted each with `git checkout -- .`.
  - One probe test ran there and was deleted after its run. It was never in the shared worktree.
  - `git status` there was empty before I removed the worktree and pruned.
- **Unfaulted runs.**
  - `:sim:test` `LaserOnlyTest` (5 tests): 0 failures.
  - `:format:test` `LaserOnlyRulesFormatTest` (4): 0 failures.
  - `:client-core:test` `LaserOnlyInTheGameTest` (1) and `GameDataTest` (3): 0 failures.
  - `./gradlew kravCheck`: `414 requirements, 272 done, 363 cited by tests`. That is one more done and one more cited than at part A (271 and 362).
  - `./gradlew kravGenerate` left `git status` empty. The committed matrix is what the tool makes from `krav.yaml` and the tags.
- **The probe.** A copy of `LaserOnlyInTheGameTest` that prints the events. Both bots fire the laser at step 1818, and both miss. Slot 0 fires at step 2058 and hits. Slot 1 takes one `Damaged` (shield 50, hull 100, its whole fighter) and one `Destroyed`, both with cause `SHOT`, both at step 2058. Both ships are the shipped `fighter` (cannon and bomb). The match has one hit in all.
- **Not run.** No `quick`, `check`, `soak`, `labb` or `--rerun-tasks`. No `MatchDeterminismTest`, `DeterminismTest` or `editor-core` tests.

### Faults planted

| # | Fault | File | Ran | Result |
|---|---|---|---|---|
| F1 | No arming: the simulation flies `setup.pilots()` as they come | `World.java` | the three tagged classes | **Caught** by both tagged `LaserOnlyTest` tests ("fires the laser: [Fired … weaponId=cannon]") and by `LaserOnlyInTheGameTest` ("expected [laser] but was [cannon]") |
| F2 | No one hit: the `oneHit` branch never taken | `Combat.java` | same | **Caught** by the tagged `LaserOnlyTest` test ("one hit destroys") and `LaserOnlyInTheGameTest` ("the hit at step 2058 destroyed ship 1") |
| F3 | One hit only for a beam's hit, not a projectile's | `Combat.java` | `LaserOnlyTest` | **Caught**, but only by the untagged `theOneHitDestroysByTheClassesOwnWeaponTooButNotByAnythingButAShot`. Under the mode itself the players carry only a beam, so the tagged tests cannot see it. See N5. |
| F4 | Arming only slot 0 | `World.java` | the three tagged classes | **Caught** by `LaserOnlyTest`'s "either way round" leg and by `LaserOnlyInTheGameTest` ("expected [laser] but was [laser, cannon]") |
| F5 | The rule set not offered (`RULE_SETS` back to two) | `GameData.java` | same | **Caught** by `LaserOnlyInTheGameTest` ("the game offers the rule set: [Modern, Klassisk]") |
| F6 | The armed class keeps its second weapon | `Pilot.java` | `LaserOnlyTest`, `LaserOnlyInTheGameTest` | **Caught** by `underLaserOnlyTheSecondMountFiresNothing` ("step 0"). The in-game test passed: its bots never pressed the second weapon. |
| F7 | The bot is given the class unarmed | `GameMatch.java` | all of `:client-core:test` (122 suites) | **Caught** by `LaserOnlyInTheGameTest`, as an `IndexOutOfBoundsException` |
| F8 | `GameMatch.timed` drops `onlyWeapon` and `oneHit` (every team match) | `GameMatch.java` | all of `:client-core:test` | **Not caught.** All 122 suites pass. See B1. |
| F9 | The setup's rules row cycles over the first two rule sets only | `DuelSetup.java` line 1054 | all of `:client-core:test` | **Not caught.** All 122 suites pass. See N1. |
| F10 | The shipped `bara-laser.json` has `"oneHit" : false` | asset | the three tagged classes | **Caught** by `LaserOnlyRulesFormatTest`'s tagged test and by `LaserOnlyInTheGameTest` |
| F11 | One hit destroys whatever the cause (a ramming too) | `Combat.java` | all of `:sim:test` (67 suites) | **Not caught.** See N2. |
| F12 | `oneHit` ignored when `onlyWeapon` is set | `Rules.java` | the three tagged classes | **Caught** by the tagged `LaserOnlyTest` test and by `LaserOnlyInTheGameTest` |

## Requirements audited

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R06.12 | klar | W9b | shown | The text is "Ett läge där alla bara har laser och en träff förstör skeppet". Its parts and their evidence: <br>• **A mode the player can choose.** The shipped rule set `bara-laser.json` has the laser and the one hit, and it is no mode's standard (`LaserOnlyRulesFormatTest` lines 48–56; F10 is caught). The game's list of rule sets offers it (`LaserOnlyInTheGameTest` line 42; F5 is caught), and the in-game test plays it through `DuelSetup.tournamentMatch` and `GameMatch`. The menu row itself is shown by reading only (N1). <br>• **Everyone.** Both ships, either way round (`LaserOnlyTest` lines 130–132; F4 is caught), and both bots in the game's match (F1, F4 and F7 are caught). <br>• **Only the laser.** A class with the cannon and the bomb fires the laser (`LaserOnlyTest` lines 114–119), its second mount fires nothing (lines 137–143; F6 is caught), and in the game the only weapon fired is the laser (`LaserOnlyInTheGameTest` line 85). <br>• **One hit destroys the ship.** A ship with full shield and hull is destroyed by one hit, the kill booked on the one who fired (`LaserOnlyTest` lines 111–128), and in the game each hit destroys in the same step (`LaserOnlyInTheGameTest` lines 87–97). F2 and F12 are caught. <br>• **The plan's proof**, "en regeluppsättning som spelas i ett matchtest där en träff förstör": `LaserOnlyInTheGameTest` is that match test. |

### Are the tags where they belong?

Yes.

- The four tagged tests each show a part of the text above.
- The tagged test of `LaserOnlyRulesFormatTest` reads the shipped file. It shows that the mode exists in the game's data, not only the format's field.
- The untagged tests show other things: the laser alone without the one hit, the one hit with the classes' own weapons, a ramming, the refused match, version 1 and a blank weapon. None of them is the requirement's mode, and none is tagged. That is right.

### Should FX_R06.12 have stayed `pågår` with a `manuell:` line?

No. The reasoning is the same as for FX_R03.14 in part A. The text is a behaviour that a test can show, and the tests show all of it. Whether the mode is fun, and how a player fares against the hesitant bot, stays with the plan's human check ("… och läget med bara laser", line 369). `0113` says so under "Not checked".

### Does the matrix agree with `krav.yaml`?

Yes.

- `kravGenerate` changes nothing.
- The W9b row reads 8 / 2 / 2 / 0.
- FX_R06.12 is `klar` in `krav.yaml` (line 700), in `kravspecifikation.md` (line 338) and in the matrix, with the four tests.

### `0113`'s claims against the code and the tests

| Claim | Checked how | Holds? |
|---|---|---|
| Rule format 2 adds `onlyWeapon` and `oneHit`; v1 gets neither; a v1 file that names either is refused | `RulesV1ToV2`, and `LaserOnlyRulesFormatTest` lines 69–83 | Yes, tested |
| The checks refuse a blank `onlyWeapon` | `DataChecks`, test lines 85–90 | Yes, tested |
| The simulation refuses a match without the named weapon | `LevelRules` lines 149–156, `LaserOnlyTest` line 186 | Yes, tested |
| `modern.json` and `klassisk.json` stay at version 1 | the files | Yes, read |
| The game offers it third | `GameDataTest` | Yes, tested |
| Each player's ship carries the laser alone, everything else kept | `Pilot.armedBy`, `World` line 192 | Yes, read; tested for the fighter class (N4) |
| A bot is given the class armed the same way | `GameMatch` line 220 | Yes; F7 is caught |
| One hit is a hit whose cause is `SHOT`, from a ship or a turret | `Combat` lines 228, 634 and 664 | Yes, read; tested for the beam and the cannon |
| A ramming, a wall, a body … hurts as before | `Combat.hurt` | The code does it. The test that says it shows it does not (N2). |
| An invulnerable ship and a spared ship are not destroyed | `Combat.hurt` returns before the one hit (lines 657–662), and `destroy` checks again | Yes, read; not tested |
| Every player class holds at least 100 energy | `assets/data/ships/*.json`: bomber 120, defender 200, fighter 100, scout 100 | Yes, read |
| A copy of a rule set keeps the two fields (`GameMatch.timed`, the editor's check) | read | The code does it; no test guards it (B1) |
| A rule set can be played in every mode that takes rules: duel, team modes, tournament | read | Duel and tournament are played by the in-game test. The team modes are not (B1). |
| The bot fired 3 to 14 times in two minutes; on Tvillingarna no one was shot down | The note says the probe was not kept | Not checked by me (N5) |

## Findings

No Hinder. One Brist, six Notering.

### B1 (Brist): a team match under "Bara laser" can silently lose the laser and the one hit, and no test would see it

- **What.**
  - In a team mode, `GameMatch` builds the match's rules with `timed(...)` (line 160), which copies every field of `RuleSet` by hand (lines 341–364). The commit adds `onlyWeapon` and `oneHit` to that copy (lines 362–363), and to the editor's copy in `Checks.java` line 325.
  - Fault F8 drops the two fields from `timed`. All 122 suites of `:client-core:test` pass.
  - `0113` line 13 says "a rule set can be played in every mode the player chooses rules for: a duel, the team modes, a tournament", and line 18 says the game's own copies keep the two fields.
  - This is the very hazard that `0098` line 414 and `docs/waves/W8/arkitektur-merge.md` line 124 named for FX_R06.12: a new rule set field "dropped silently in every team match".
- **Why it matters.** The note claims team modes under "Bara laser", and the code does it today. But the risk that the reviews of W8 named for this requirement is unguarded. It is not a part of FX_R06.12's text, which a duel shows, so the verdict stands.
- **Fix.** Add a test that `GameMatch.timed` keeps `onlyWeapon` and `oneHit`. Better, a short team match under "Bara laser" in which only the laser is fired. Or, in `0113`, limit the claim to what is played.

### N1 (Notering): the menu's offer of the rule set is shown by reading only

- **What.** The tagged in-game test finds "Bara laser" in `GameData.ruleNames()` and hands its index straight to `DuelSetup.tournamentMatch`. It never moves the setup's rules row. I read that `GameFlow.makeSetup` passes `data.ruleNames()` to the setup (`GameFlow.java` line 253), that the row cycles over all of them (`DuelSetup.java` line 1054), and that it shows the name (line 869). Fault F9 caps the row at two rule sets, and no test of `client-core` fails.
- **Why it matters.** "Ett läge" means a mode the player can pick. The pick rests on code from before W9b that a test with two rule sets could not tell from a cap at two.
- **Fix (optional).** In the in-game test, or in a `DuelSetup` test, move the rules row until it shows "Bara laser", and play that.

### N2 (Notering): "a ramming is no shot" is not shown by the test that says it

- **What.** `LaserOnlyTest.theOneHitDestroysByTheClassesOwnWeaponTooButNotByAnythingButAShot` (lines 169–182) asserts that a `Damaged` with cause `SHIP` occurs, and that no `Destroyed` has cause `SHOT`. Under fault F11, where one hit destroys whatever the cause, the ramming destroys the ship with cause `SHIP`. Both assertions still hold, and all 67 suites of `:sim:test` pass.
- **Why it matters.** `0113` line 24 says that "a ramming … hurts as before", and line 33 lists this test for it. That is a reading beyond the requirement's text, but the note claims it is tested.
- **Fix.** Assert that the rammed ship is not destroyed, or that its `Damaged` takes less than its full shield and hull.

### N3 (Notering): the in-game test does not assert that every ship fired, and sees one hit

- **What.**
  - `LaserOnlyInTheGameTest` line 85 asserts that the set of weapons fired is `[laser]`. It does not assert that each slot fired. In my probe both did, at step 1818, so `0113`'s "Every ship fires the laser alone" holds for this seed.
  - The match ends at the first ship shot down (line 75). There is one hit in all, so "each hit … destroys it" is one hit.
- **Why it matters.** It is not a gap in the requirement: `LaserOnlyTest` shows both ships and the one hit, either way round. But a change to the bot that kept slot 1 from firing would leave the in-game test green, while its name says every ship fires.
- **Fix (optional).** Assert that each slot fired the laser.

### N4 (Notering): "alla" is tested with the fighter class

- **What.** Every test arms the fighter (cannon and bomb). The other player classes are armed by the same code (`Pilot.armedBy`): the bomber (rocket and mine, with a mine magazine), the scout (spreader and missile, with a missile magazine), and the defender, which already carries the laser and the bomb. I read the code; I did not run them.
- **Fix (optional).** Arm each shipped player class in `LaserOnlyTest` and check that it carries `[laser]` and no magazine but the laser's.

### N5 (Notering): the mode leans on the hesitant duel bot, and one hit for a projectile is guarded only outside the mode

- **What.**
  - `0113` line 28 says that under "Bara laser" the hardest bot fires 3 to 14 times in two minutes, and that on Tvillingarna no one was shot down. The in-game test chooses Månringen for that reason (lines 47–49). The note says so, and says the probe was not kept. I have not run the other levels.
  - Fault F3 (one hit only for a beam) is caught only by an untagged test. Within the mode the players carry only a beam. A turret's projectile is the only projectile shot left, and whether its hit should destroy at once is the builder's reading (`0113` line 24).
- **Why it matters.** Both are for the W9b human check and Part H. Neither changes the verdict.

### N6 (Notering): the shared worktree has uncommitted changes to this part that I have not audited

- **What.** While I worked, `w9b-b` gained uncommitted changes. They touch `GameMatch.java`, `LaserOnlyInTheGameTest.java`, `0113`, `granssnitt.md`, `Checks.java`, `RuleSet.java`, `ShipDef.java`, `MatchSetup.java`, `Pilot.java`, `Simulations.java`, `Combat.java`, `Rules.java` and `LaserOnlyTest.java`, and there are new `arkitektur-b.md` and `flyglabb-b.md`. They appear to answer the other reviews of part B. This audit is of `23629a26` only. A changed tagged test needs this audit's check again.

## Not checked

- How the mode plays, whether one laser shot a kill is fun, and a person against the hesitant bot. That is the W9b human check.
- The rules row and its English name ("Laser only") in a running game.
- The team modes and the waves mode under "Bara laser", beyond reading (B1).
- `MatchDeterminismTest`, `DeterminismTest`, the flight lab, and the `editor-core` check's copy of the rule set.
- The frozen interfaces and the format's raise, beyond what the tests above show. That is `arkitekturvakt`'s.

## Round 2 (d7512154)

Audited: `git diff 23629a26 d7512154` (commits `e065fd89` and `d7512154`), 2026-12-17. I worked in my own detached worktree at `d7512154` under the scratchpad. It is removed and pruned. Faults were planted one at a time and reverted. Probes were deleted before removal.

**Verdict: `klar` on FX_R06.12 still stands.** The Brist is answered. Four of the six Notering are answered, and two remain as documented open points. One new Notering: one claim in `0113` is only half guarded by its test (N7). No Hinder, no Brist.

### What I ran

- `./gradlew quick`: passed on the second run (the first failed in `kravCheck` on a race outside part B, `arkitektur-b.md` round 2 N7). It reports `414 requirements, 272 done, 363 cited by tests`, the same as at `23629a26`. FX_R06.12 now has five tagged tests: one more, in a requirement already counted.
- `kravGenerate`: the tree is unchanged, so `matris.md` (FX_R06.12 with five tests) is what the tool makes.
- `./gradlew labb`: exit 0, state sum 0x1e14f245d0ef8b0a.
- Round 1's two main faults, re-planted against the changed tagged tests:
  - **F1** (no arming in `World`): caught by both tagged `LaserOnlyTest` tests, two untagged ones and the tagged `inALaserOnlyMatch…`.
  - **F2** (no one hit): caught by the tagged `LaserOnlyTest` test, two untagged ones and the tagged `inALaserOnlyMatch…`.
- New faults:
  - **P1** (`withTimeLimit` drops the two fields): caught by `LaserOnlyRulesFormatTest.aTimedCopyKeeps…` and the tagged `everyClassAPlayerMayFly…`.
  - **P1b** (`GameMatch.timed` back to the format 1 constructor): caught by the tagged `everyClassAPlayerMayFly…`.
  - **P2** (one hit whatever the cause): caught by the ramming test and the shrapnel test.
  - **P3** (shrapnel destroys by one hit): caught by the shrapnel test.
  - **P4** (the display unarmed): caught by the tagged `inALaserOnlyMatch…`.
  - **P5** (neither field in the sum): caught by the state-sum test.
  - **P5b** (`onlyWeapon` not in the sum): **not caught** (N7).

### FX_R06.12 with the changed tagged tests

| ID | Status | Verdict | Grounds |
|---|---|---|---|
| FX_R06.12 | klar | shown | Every part shown in round 1 is still shown, and F1 and F2 are still caught. The two changed or new tagged tests add to it. <br>• **`inALaserOnlyMatch…`** now asserts that each player's display names the laser and not the cannon (line 81), and that each slot fired (line 103). I re-measured the match on all five duel levels: every shot fired was the laser and every kill was by the slot that fired it. <br>• **`everyClassAPlayerMayFly…`** (line 122, tagged) arms the fighter, the bomber, the scout and the defender under the rule set as `GameMatch.timed` gives it to a team mode. Each carries `[laser]`, with the laser's magazine only, and keeps its hull, shield, engine and side thrusters. This answers "alla" for every class a player may fly. It does not play a team match, and `0113` lists that under "Not checked". <br>The tags remain where they belong: both new tagged tests show "alla" and "bara laser"; the shrapnel, ramming and state-sum tests, which show the builder's readings and not the requirement's text, are untagged. |

### Round 1 findings

| Finding | Verdict | Grounds |
|---|---|---|
| B1 (Brist): a team match could lose both fields unseen | **Answered** | `GameMatch.timed` and the editor's `Checks.timed` now call `RuleSet.withTimeLimit`. A drop there is caught by a `format` test and a tagged `client-core` test (P1). A hand copy put back in `GameMatch` is caught (P1b). One put back in the editor's check is not (`arkitektur-b.md` round 2, P1c), and is harmless today. |
| N1: the menu's offer shown by reading only | **Open, now stated** | `0113` now says that no test moves the rules row. No test was added, so round 1's F9 (the row capped at two) would still pass. That is acceptable as a Notering, as in round 1. |
| N2: "a ramming is no shot" not shown | **Answered** | The test asserts that the ramming's first blow takes less than shield plus hull (`LaserOnlyTest.java:189`). P2 is caught. |
| N3: every ship firing not asserted | **Answered** | Each slot's `Fired` is asserted (`LaserOnlyInTheGameTest.java:103`). Checked by reading, and by my probe, in which both slots fired on four of five levels with this test's level among them. |
| N4: "alla" tested with the fighter only | **Answered** | The new tagged test arms every class in `GameData.classes`. Two small gaps: the energy check reads the unarmed class (line 137), and mass and turn rate are not compared (`flyglabb-b.md` round 2, N5). Neither touches the requirement's text. |
| N5: the hesitant bot; one hit for a projectile only untagged | **Unchanged** | Still for the human check and part H. Re-measured: 11 / 3 / 14 / 4 / 10 laser shots in two minutes on the five levels, none in Tvillingarna shot down, as `0113` says. Gruvan's 4 against round 1's 3 is the shrapnel fix letting the match run on. |
| N6: uncommitted changes not audited | **Answered** | They are now `e065fd89` and `d7512154`, audited here. |

### `0113`'s new claims

| Claim | Checked how | Holds? |
|---|---|---|
| Shrapnel hurts by its damage and destroys no one by one hit | P3; scene probe: 0 of 720 shooters destroyed (`flyglabb-b.md` round 2) | Yes, tested |
| Each player's display names the laser | P4; HUD on all five levels | Yes, tested |
| The two fields enter the state sum only when set | P5, P5b, probe | `oneHit` yes. `onlyWeapon`: the code does it, but the test does not show it (N7) |
| A copy keeps the two fields (`withTimeLimit`) | P1, P1b | Yes, tested |
| Every class a player may fly carries the laser alone and keeps hull, shield, engine, side thrusters | read; P6 caught | Yes, tested for the components it names |
| The fighter's mass 13.5 to 11.5, acceleration 163 to 191 e/s² | the HUD in my probe: 11.5 and 191 | Yes, measured |
| A ramming hurts by its damage | P2 | Yes, tested |
| Every ship fires (the match test) | read; probe | Yes |

### New findings

#### N7 (Notering): "the two fields enter the state sum" is tested for one of them

- **What.** `LaserOnlyTest.theOneWeaponAndTheOneHitEnterTheStateSumOnlyWhenSet` passes with `onlyWeapon` taken out of `Rules.hash` (P5b). Its ships carry two weapons, and arming changes their rounds, which changes the sum anyway. With a one-weapon class the sums under no rule and under `onlyWeapon: laser` are then equal (measured, `arkitektur-b.md` round 2, N6).
- **Why it matters.** `0113`'s Tests section lists this test for the claim, and the test's name says both. It is not part of FX_R06.12's text, so the verdict stands.
- **Fix.** As in `arkitektur-b.md` round 2, N6.

### Not checked

- A team match, Waves or a recording played under the rule set.
- The rules row moved in a running game.
- How the mode plays: the W9b human check.
