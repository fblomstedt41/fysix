# W8 gate, requirements audit round 4 (final)

Auditor: `kravrevisor`, 2026-12-10. Worktree `scratchpad/w8m`, branch `w8` at `aa0eaa5`, audited against round 3's `8d1a7ce`. Commits audited: the 19 of `git log 8d1a7ce..aa0eaa5`.

Decision notes read in full:
- `0092`'s three addenda and its correction of 2026-12-10;
- `0093`, `0094`, `0095`, `0096` with its addendum, and `0097`;
- the `0090` addendum (N12).

**Verdict in a line:** no obstacle and no defect. Every `klar` requirement in scope rests on tests that pass at `aa0eaa5` and cover the requirement's text. No status needs to change.

Round 3's open points:
- **Closed:** N1 (the bot's personality held only by slow tests), N2 (the game bot's level held only by the ladder), N8 (D5 untested), D1 (`granssnitt.md`'s keep-away) and N7 (the stale `keepAway` message).
- **Caught in `quick` now:** the four round-3 faults on the personality and the level that had passed `quick` (K19, D1, K31, B1). Round 3's A2 and A3 (FX_R12.03, out of this round's scope) were not planted again, and the `GameMatch` variant B1′.

I planted 24 faults, in 28 Gradle runs (three of them did not compile and were written again). 20 were caught in `quick`, 4 only by tests in `check`, and none passed everything I ran.

## 1. What I checked

### Run by me, at `aa0eaa5`, one build at a time

- **`./gradlew quick`:**
  - First run: `BUILD SUCCESSFUL in 3s`, mostly from cache.
  - Then `./gradlew quick --rerun-tasks`: `BUILD SUCCESSFUL in 2m 4s` at a load average of 17–33, including compilation of every module.
  - Fast results per module: `ai` 82 tests, `client-core` 550, `sim` 539 and `format` 119, with 0 failed and 0 skipped.
- **`kravCheck`:** `409 requirements, 251 done, 332 cited by tests`. These are the same counts as rounds 2 and 3: `git diff 8d1a7ce..aa0eaa5 -- docs/krav/krav.yaml docs/krav/kravspecifikation.md README.md` is empty, so no requirement text or status changed.
- **`./gradlew :sim:slowTest --tests '*MissionChaosTest*'`, with no fault planted:** passes, 1 of 1, in 101.4 s (task 1 min 44 s). This is the test that failed in the full `check` at `f7ac6c5` (seed 7002). `0097` gives 101.4 s.
- **`./gradlew :client-core:slowTest --tests '*ShippedMissionChaosTest*'`, with no fault planted:** passes, 1 of 1, in 268.3 s (task 4 min 30 s). This is the other slow mission test. The full `check` at `f7ac6c5` ran it before `aa0eaa5` changed the mission rule.
- **24 planted faults** (section 3). After each one I restored the file with `git checkout -- <path>`. `git status --short` is empty at the end.
- **Free disk:** 4.6 GB at the start, never below 4.5 GB, and 5.6 GB at the end. Load average 4–34 (other builds on the machine).

### Read by me

- The requirement texts in `krav.yaml` of the 16 requirements in scope (table below).
- **Matrix:** a row-by-row comparison of `matris.md` at `8d1a7ce` and at `aa0eaa5`.
  - Statuses: none changed.
  - Tests added or renamed in 15 rows:
    - FX_R02.06, FX_R02.07, FX_R02.14, FX_R03.04 and FX_R04.14;
    - FX_R09.09, FX_R09.16, FX_R10.02.05, FX_R10.03 and FX_R12.04;
    - FX_R12.09, FX_R13.05, FX_R16.04, FX_R18.07 and FX_R19.05.
  - FX_R18.06's row did not change, because `RenderChainTest` is tagged at class level.
- **Diffs of production code:**
  - `Bots.rival`, `TeamTasks` (`holdTask`, `zoneFor`, `contests`, `rivalIn`, `clearOfBodies` and `orbit`);
  - `DuelSetup` (`GOALS`, `DEFAULT_GOAL`, `scoreLimit` and `nameBots`), `GameFlow` and `GameMatch` (lines 190–225);
  - `InputMapper` (`gamepad`, `padLayout` and `MENU_BACK`);
  - `World.bringBackDry`, and `Mission` (`collectedOrShort`, `collected` and `loseLoad`);
  - `PersonalitiesV1ToV2`, and `StandingsChecks` (the `teamOrder` checks and the `keepAway` message);
  - `assets/missions/belagringen.json`, the three ship files and `personalities.json`;
  - the build file `fysix.java-base.gradle.kts`.
- **Tests:**
  - in full: the new tests of `PersonalityTest` (three), `BotLevelInTheGameTest`, `BroughtBackDryTest`'s new test, `MissionPlayersTest`'s new test, `ClassBalanceTest`'s diff, `RenderChainTest.reference`, and `StandingsFormatTest.theTeamOrderNamesEveryOpponentOnce`;
  - the assertions only: `TeamSeatsTest` and `GameSessionTest.aPlayerWithAGamepadIsShownTheControlOfItsGamepadForEveryAction`.
- **Documents:**
  - the word-level diff of `granssnitt.md` and `moduler.md`;
  - the README's rows "Det här fungerar", which are unchanged.
- **The full `check` at `f7ac6c5`** (`gate8/check-final-results/`), parsed by me: 1,613 tests, 1 failure (`sim` slowTest `MissionChaosTest`) and 0 skipped. These relevant classes all passed:
  - `ClassBalanceTest` 2/2 (291 s), `PersonalityTest` slow 1/1, `BotLadderTest` 2/2 and `TeamBalanceTest` 1/1;
  - `GameRenderTest` 42/42, `RenderChainTest` 10/10, `FlightLabRenderTest` 16/16 and `EditorLayoutRenderTest` 1/1, none skipped;
  - `ShippedMissionChaosTest` slow 1/1, and all the fast classes named in section 2.

## 2. Requirements audited

| Requirement (status) | What changed since round 3 | Tests that carry the change | Faults (section 3) | Verdict |
|---|---|---|---|---|
| FX_R03.04 (klar): four classes playable; acceleration or turn rate at least 25 % apart | Hull and shield of three classes (`0093`); `ClassBalanceTest` asserts the plan's band for Dag only | `ClassValuesTest` and `ClassesAsFlownTest` (25 %, quick, round 3's E1), `ClassesGameTest` (playable, quick), and `ClassBalanceTest.…WithTheGamesNeutralPilot` (slow, passes in `check` at `f7ac6c5`) | CB1 and CB2 caught by the slow test only | **shown**. N1 below covers what the tag on the slow test adds |
| FX_R12.09 (klar): name; personality (aggression, caution); remembers who last shot it down | Three fast tests (`0092` addendum); `RivalsInTheGameTest` for the team order | `PersonalityTest` ×6 fast, the slow one, `RivalsInTheGameTest`, `TournamentGameTest` and `StandingsFormatTest` | K19, D1, D1b and K31 **all caught in quick** | **shown in quick**. Round 3's N1 is closed |
| FX_R12.04 (klar): three or more levels that differ in four ways | `BotLevelInTheGameTest` (new, fast) | it, `BotLevelsTest` ×5, and the slow ladder | B1 and B1′ **caught in quick** | **shown**. Round 3's N2 is closed |
| FX_R09.09 (klar): free places in multiplayer modes can be filled with bots | Bots contest the zone (`0096` part 1); a team order deals the bots to the teams (part 2) | `TeamBotsTest` ×3 hold tests, `TeamSeatsTest` (new), and the earlier `TeamGameTest`, `TeamKitTest` and `TeamClassesGameTest` | R1, R2 and F3 **caught in quick** | **shown**. See N2 on what the hold tests' tag claims |
| FX_R19.05 (klar), the personalities' part: errors name the file and the field | `teamOrder` checks | `StandingsFormatTest.theTeamOrderNamesEveryOpponentOnce` | F5 caught | **shown** for this part. The test asserts the field and the place. The file comes from `FormatException(source, …)`, which every check of the class uses |
| FX_R18.07 (pågår): data in JSON files | Personalities format 2 and its migration | `StandingsFormatTest.aFileOfTheNamedOpponentsOfVersionOne…` | F4 caught | The migration is shown. No status rests on it |
| FX_R02.06 (pågår): two on one keyboard; up to four on gamepads | A gamepad drives all twelve actions (`0095`) | `InputMapperTest.everyActionAKeyboardPlayerHasReachesTheShipFromAGamepad` | G1 and G2 caught | One part is shown, through the mapper. It stays `pågår` correctly: real gamepads are for the play test |
| FX_R02.07 (klar): the menus show the keys in force | The controls menu names each gamepad control | `GameSessionTest.aPlayerWithAGamepadIsShownTheControlOfItsGamepadForEveryAction` (asserts all 12 rows) | G1 caught (`X` against `–`) | **shown**. See N3 on the menus' help lines |
| FX_R02.14 (klar): one-shot actions once per press | Start pauses; Back does not | `InputMapperTest.aGamepadsStartButtonHeldDownPausesOnce` | G2 and G3 caught | **shown** |
| FX_R16.04 (pågår): the menus | Each team mode has its own limits of points (`0094` B2) | `TeamGameTest.eachTeamModeOffersLimitsOfPoints…` | P1 caught | One part is shown. No status rests on it |
| FX_R09.16 (pågår): a training mission and a campaign of 10 or more | Belägringen's texts follow the counter (`0094` B1) | `BelagringenTest.anEngineKnockedOutBeforeTheTurret…` (new), and the turret-first test | BG1 caught | One part is shown. No status rests on it |
| FX_R04.14 (klar): slingshot bonus, at most once a passage | A ship brought back dry forgets its passages (`0090` N12) | `BroughtBackDryTest.aShipBroughtBackDryFromABodysNearZone…` | DR2 caught (`SlingBonus` 0.46) | **shown**. The earlier proof is unchanged and passes |
| FX_R13.05 (klar): stunts score and are recognised | The same: no stunt from the jump home | the same test | DR1 caught (`NEAR_PASS`) | **shown**. The earlier proof is unchanged and passes |
| FX_R10.02.05 (klar): the goal type Collect | A goal to collect fails when too few pickups are left (`0097`) | `MissionPlayersTest.aGoalToCollectThatALostLoadLeavesShortFailsAndOnlyThen`, and the changed `whatAShipHoldsIsLost…` | CG1 and CG2 caught in quick; CG1 also by the slow chaos test | **shown** |
| FX_R10.03 (klar): won when all required goals are done; lost when one fails or lives run out | The same; a required collect goal that cannot be reached now loses the mission instead of locking it | the same test, and `MissionChaosTest` (slow) | CG1 caught (quick and slow) | **shown**. The `check` failure at `f7ac6c5` is fixed: my run passes 40 of 40 |
| FX_R18.06 (klar): render chain world → … → interface | A missing reference now fails on a platform that keeps references | `RenderChainTest` (class-level tag), and 27 references installed for `macos-aarch64` (`9d6a873`) | RC1 caught (`renderTest`, in `check`) | **shown**. The render tests passed 69 of 69 with none skipped in `check` at `f7ac6c5` (42 game, 16 lab, 10 chain, 1 editor layout); my `RenderChainTest` run passed the other 9 of 10 |

**Tags in advance:** none found.
- Every test I read asserts something about the requirement it carries, and a planted fault in the code it names made it fail.
- The D5 tests in `TeamBotsTest` carry no tag, and neither do `FormatVersionRowTest` and `theClassDuelsOfEveryNamedPersonalityAreReported`, as their notes say.

## 3. Faults planted

Each fault was planted alone and then restored with `git checkout`. "Quick" means the module's `test` task, which is part of `quick`.

| # | Requirement | Fault | Where | Task run | Result |
|---|---|---|---|---|---|
| K19 | FX_R12.09 | `Bots.rival` takes behaviour, level and keep-away from `NEUTRAL`, keeping name and traits | `Bots.rival` | `:ai:test --tests '*PersonalityTest'` | **caught in quick**, by all three new tests ("Ada at easy"; "medium: the cautious bot moved −56.9, the neutral −56.9"; "easy: first shots at steps −1 and −1") |
| D1 | FX_R12.09 | The cautious bot never backs off (`keepAway > 0` → `> 1`) | `DuelBot.java:1283` | same | **caught in quick** by the caution test |
| D1b | FX_R12.09 | Backs off only while the gap closes (the variant `0092` rejected) | `DuelBot.java:1286` | same | **caught in quick** by the caution test |
| K31 | FX_R12.09 | Aggression has no effect (scaled as `(name, 0.5, caution)`) | `Bots.rival` | same | **caught in quick** by the values and aggression tests |
| B1 | FX_R12.04 | `Bots.rival` flies every level as medium | `Bots.rival` | `:ai:test` (PersonalityTest), `:client-core:test --tests '*BotLevelInTheGameTest'` | **caught in quick** by both ("Ada at easy"; "easy, step 0") |
| B1′ | FX_R12.04 | `GameMatch` passes `"medium"` instead of the seat's level | `GameMatch.java:203–205` | `:client-core:test` (BotLevelInTheGame, RivalsInTheGame, GameSession: 54 tests) | **caught in quick** by `BotLevelInTheGameTest` only |
| R1 | FX_R09.09 | Rule 1 off: no rival in the zone | `TeamTasks.holdTask` | `:ai:test --tests '*TeamBotsTest'` | **caught in quick**: "seed 3, Dag against Esme … nearest 1079 e" |
| R2 | FX_R09.09 | Rule 2 off: no ship contests | `TeamTasks.contests` | same | **caught in quick**: "seed 1 … nearest 1530 e" |
| F3 | FX_R09.09, FX_R12.09 | The free places take the data's order, not `teamOrder` | `DuelSetup.nameBots` | `:client-core:test --tests '*TeamSeatsTest' --tests '*RivalsInTheGameTest'` | **caught in quick** by both ("[[person, Bruno], [Ada, Cleo]]") |
| F4 | FX_R18.07 | The migration gives a v1 file its bots in reverse order | `PersonalitiesV1ToV2` | `:format:test` | **caught in quick** |
| F5 | FX_R19.05 | A name twice in `teamOrder` is let through | `StandingsChecks` | `:format:test` | **caught in quick**: "Expected FormatException … nothing was thrown" |
| G1 | FX_R02.06, FX_R02.07 | No gamepad control for `SECONDARY` | `InputMapper.padLayout` | `:client-core:test --tests '*InputMapperTest' --tests '*GameSessionTest'` | **caught in quick**: the every-action test (expected 2, got 0), the menu test (`X` against `–`) |
| G2 | FX_R02.14, FX_R02.06 | Back pauses and goes back instead of Start | `InputMapper.MENU_BACK` | same | **caught in quick** by 3 tests, among them "Back shows the map, it does not pause" |
| G3 | FX_R02.14 | Start pauses on every frame it is held | `InputMapper.gamepad` | `:client-core:test --tests '*InputMapperTest'` | **caught in quick** by `aGamepadsStartButtonHeldDownPausesOnce` |
| P1 | FX_R16.04 | A limit chosen in one team mode is copied to all | `DuelSetup` (the menu's step) | `:client-core:test --tests '*TeamGameTest'` | **caught in quick**: "Samlarkamp, from its default: expected [först till 20 …] but was [först till 10 …]" |
| BG1 | FX_R09.16 | The engine-first event tells the core text (`motor`), the bug `0094` B1 fixed | `belagringen.json` | `:client-core:test --tests '*BelagringenTest'` | **caught in quick**: "sent to the turret: Motorn är utslagen och Härskaren står still. Kärnan ligger öppen bakifrån …" |
| DR1 | FX_R13.05 | `bringBackDry` keeps the aerobatics (`feats.forget` removed) | `World.bringBackDry` | `:sim:test --tests '*BroughtBackDryTest'` | **caught in quick**: `Aerobatics[… NEAR_PASS, body=klot]` |
| DR2 | FX_R04.14 | `bringBackDry` keeps the passages (`passages.forget` removed) | same | same | **caught in quick**: `SlingBonus[… gain=0.464…, sweptDegrees=100…]` |
| CG1 | FX_R10.03, FX_R10.02.05 | A collect goal never fails (the code before `0097`) | `Mission.collectedOrShort` | `:sim:test --tests '*MissionPlayersTest'`; then `:sim:slowTest --tests '*MissionChaosTest*'` | **caught in quick** ("none is left: expected FAILED but was PENDING"), and by the slow chaos test: "seed 7002 (case 3 of 40) … locked after 13234 steps", the `check` failure exactly |
| CG2 | FX_R10.02.05 | Fails one too early (`left <= count`) | same | `:sim:test --tests '*MissionPlayersTest'` | **caught in quick** by 3 tests, among them "the spare is left: expected PENDING but was FAILED" |
| CB1 | FX_R03.04 | Defender hull 210 → 180 (`0093`'s old value) | `assets/data/ships/defender.json` | `:ai:slowTest --tests '*ClassBalanceTest.eachPair*'` | **caught by the slow test**: Bomber v Defender 22–6–12, 70.0 %. Not run in quick |
| CB2 | FX_R03.04 | Dag's caution 0.5 → 0.6 | `assets/data/personalities.json` | `:ai:test` and the same slow test | passed `:ai:test`; **caught by the slow test**: "Dag is neutral in caution ==> expected 0.5 but was 0.6" |
| RC1 | FX_R18.06 | The reference `chain.png` removed | `client-gdx/src/test/resources/golden/macos-aarch64/` | `:client-gdx:renderTest --tests '*RenderChainTest'` | **caught** (`renderTest`, in `check`): "no reference image /golden/macos-aarch64/chain.png …". The other 9 passed |

**In all: 24 faults.**
- **20 caught in `quick`:** K19, D1, D1b, K31, B1, B1′, R1, R2, F3, F4, F5, G1, G2, G3, P1, BG1, DR1, DR2, CG1 and CG2.
- **4 caught only by tests in `check`:** CB1 and CB2 by the slow `ClassBalanceTest`, RC1 by `renderTest`, and CG1 a second time by the slow `MissionChaosTest`. That makes 3 distinct faults, plus a slow confirmation of CG1.
- **None passed everything I ran.**

Two attempts did not compile, because Error Prone's `-Werror` refused the unused code they left: R1 and R2 as first written, and F5 as first written. I wrote each of them again so that it compiled. The results above are those of the versions that compiled.

## 4. Findings

### Obstacles

None.

### Defects

None.

### Notes

**N1. FX_R03.04's tag on `ClassBalanceTest` carries the plan's proof, not the requirement's text (round 3's N4, now with the test passing).**
- **What the requirement asks:** four playable classes and a 25 % gap. Neither clause names the 35–65 % band.
- **What holds each part:**
  - The status rests on the 25 % tests and `ClassesGameTest`, all in `quick`.
  - The band is held in `check` only: CB1 tipped Bomber v Defender to 70 %.
  - The choice of pilot is also held in `check` only: CB2, a non-neutral Dag, passed all of `:ai:test`.
- **The margin is thin.** On the test's seeds the nearest pair is 5 points inside the band (Scout v Defender at 40.0 %). `0093` gives a standard error of about 8 points for a set of 40 duels. The seeds are fixed, so the test does not flicker, but a harmless change can tip it.
- **Open questions:** `0093` reads the proof as the neutral pilot's, as the lead builder's choice. `0092`'s D2, whether the band must hold for every named personality, is still the customer's. 18 of 48 personality pairs lie outside the band (`0093`'s table, not rerun by me).

**N2. FX_R09.09: tests of how a bot plays are tagged in one note and left untagged in the other.**
- **The two notes:**
  - `0092`'s addendum leaves the D5 tests untagged, because they "show how a bot plays …, not that a place is filled".
  - `0096` tags the two new contest tests FX_R09.09.
- **My reading:** both kinds show bots in free places playing the mode. I count the contest tests, like round 3's moon-zone test, as showing the "filled" part, since a bot that never meets the other team does not fill a place in a contest. Both readings are defensible.
- **Status:** FX_R09.09 does not depend on these tests. `TeamSeatsTest`, `TeamGameTest` and `TeamKitTest` show the places filled.

**N3. FX_R02.07: the menus' help lines still name only the keyboard's keys.**
- **What a gamepad player sees:** the help lines name `Enter väljer` and `Esc tillbaka`, but not A or Start.
- **Since `0095`, Start is the only gamepad button that goes back.** Back no longer does, and nothing on screen says so.
- **`0095` leaves this for W9's menu and text pass,** so that no reference image moves.
- **Status:** the requirement says "tangenter", and the keys shown are in force, so it holds. Recorded so that the play test's protocol (part 1) covers it.

**N4. The full `check` predates `aa0eaa5`.**
- **What `aa0eaa5` changes:** one rule of `sim.internal.Mission`.
- **What I ran after it:**
  - `quick`, with every task rerun;
  - `MissionChaosTest` (slow), 40 of 40;
  - `ShippedMissionChaosTest` (slow): 1 of 1 in 268.3 s.
- **What I did not rerun after it:** the other slow tests, the render tests and `soak`. Their results are from `f7ac6c5`.
- **Why those results should still hold:** by `grep` of the test sources, the only slow, soak or timed classes that name missions are the two chaos tests I reran and `PersonalityTest`. `PersonalityTest` uses only the constant `MissionDef.MEDIUM`, and `EditorWindowTest` (timed, in `quick`) passed. The search is mine; I did not run those other classes again.

**N5. The caution test proves the rule with a synthetic pilot (caution 1).**
- The values test shows that every shipped personality flies by `Personalities`' values.
- `0092`'s addendum states that Cleo (caution 0.9) does not back off at medium in that scene.
- FX_R12.09 asks only that bots have the trait, so the proof is sufficient. Whether Cleo reads as careful is for the play test.

**N6. The team modes' limits of points are numbers in code (`DuelSetup.GOALS` and `DEFAULT_GOAL`).**
- `0094` argues that they are menu choices, like `MINUTES`, and not tuning values.
- CLAUDE.md says that tuning values belong in data files. This is for `arkitekturvakt`, not a requirement matter. FX_R16.04 is `pågår` either way.

## 5. Do the documents claim more than the tests show?

**`0092` addenda:**
- Every fault result I repeated matched its table: K19, D1, K31 and B1 caught in quick, with the same messages, and B1′ caught by `BotLevelInTheGameTest` only.
- The granssnitt D1 and the `keepAway` message (N7) are fixed as the note says. I read the current text of both.
- I did not plant P1–P3 for the D5 tests again.

**`0093`:**
- The test asserts Dag's traits and the band, as the note says. CB2 showed that it fails by name.
- The 25 % is unchanged: no engine force or turn rate moved in the diff.
- The tables come from runs I did not repeat, except the neutral run, where I planted CB1.

**`0094`:**
- Both B1 and B2 are shown as described (BG1, P1).
- Its data on match lengths comes from a probe outside the repository, which I did not rerun.

**`0095`:**
- The fault table is consistent with my G1, G2 and G3.
- It says plainly that no gamepad was pressed, and FX_R02.06 stays `pågår`.

**`0096`:**
- R1 and R2 failed with the note's messages ("nearest 1079 e", "nearest 1530 e"), and F3, F4 and F5 also failed as it says.
- The tables before and after come from probes, which I did not rerun. The note says they are not tests.

**`0097`:**
- These claims hold in my runs:
  - before the rule, the no-spare case fails "expected FAILED but was PENDING";
  - with the rule, the chaos run passes 40 of 40 in 101.4 s;
  - without the rule, seed 7002 locks at step 13,234.
- `collectedOrShort` counts every pickup that is not `GONE`. I read `loseLoad`, the only place that sets `GONE`. That matches the note's "a pickup lost with the ship that held it can never count again".

**`0090` addendum (N12):**
- DR1 and DR2 give exactly the note's events: `NEAR_PASS` ahead, and `SlingBonus` 0.46 e/s for 100° beside.

**`granssnitt.md` and `moduler.md`:**
- Each changed phrase I compared against the code matches it: the keep-away, the contest rules, `teamOrder`, format 2, the gamepad row and the collect rule.
- `FormatVersionRowTest` now guards the `FormatVersion` row in `quick`.

**`matris.md`:** generated. My row comparison matches the tags in the tests I read.

**`README.md`:**
- It is unchanged and has no W8 row.
- Its W7 row ("vinst och förlust") is still true, and stricter now.
- It claims nothing beyond what has been shown.

## 6. What I could not verify

**Not run by me:**
- The full `check` and `soak` at `aa0eaa5`.
- `ClassBalanceTest`'s eight-personality report, `TeamBalanceTest`, `BotLadderTest`, `EnemyLadderTest` and the slow `PersonalityTest`, at `aa0eaa5`. They were green in `check` at `f7ac6c5`, and `aa0eaa5` does not touch `ai`.
- `GameRenderTest`, `FlightLabRenderTest` and `EditorLayoutRenderTest`. I ran only `RenderChainTest`, with the planted fault.
- `labb`.
- The `0093`, `0094` and `0096` probes. Their tables are read, not repeated.

**Not checked:**
- That each new test failed on the code before its fix. My planted faults that restore the old code (CG1, D1b, BG1, R1, R2, F3, DR1, DR2) stand in for that check.
- The D5 faults P1–P3.
- The gamepad's libGDX side (`GdxGamepads`: axis 4 for LT, the button mapping). No test reaches it, and `0095` says so.

**Only a person can judge:**
- Whether a gamepad works and feels right with this layout, including the stick press for the retro and LT for the tether, and whether Back showing the map instead of pausing surprises anyone.
- Whether the retuned Scout and Defender feel worth choosing.
- Whether bots contesting the zone are fun, and whether a bot teammate leaving the person's zone feels like help.
- Whether a person finds the team seating even.
- Whether `motor först` is read in time on Belägringen.
- Whether a failed collect goal is understood without its own text.

I cannot play, see or hear the game.
