# W8 gate, requirements audit round 3: the bot fixes

Auditor: `kravrevisor`, 2026-12-10. Worktree `scratchpad/w8rev`, detached at `8d1a7ce` (the merge of `w8-bots`: `6ec4229`, `142ba19`, `4b6e516`), against round 2's `521e02b`. Decision note read: `docs/adr/0092-the-w8-gate-bot-fixes.md`, in full.

**Verdict in a line:** no obstacle. One defect: `granssnitt.md` describes the keep-away as the variant `0092` measured and rejected. Every requirement in scope that is `klar` is shown by tests that pass at `8d1a7ce`. Round 2's N1 is **not closed**: the bot's half of FX_R12.09 is still held only by the slow `PersonalityTest`. Three new faults on the personality path passed all of `quick`.

## 1. What I checked

- **Run by me, at `8d1a7ce`:**
  - `./gradlew quick`: `BUILD SUCCESSFUL in 49s`. `kravCheck: 409 requirements, 251 done, 332 cited by tests` (the same counts as round 2).
  - `./gradlew :ai:slowTest --tests '*BotLadderTest' --tests '*PersonalityTest' --rerun`, with no faults planted: 2 of 2 and 1 of 1 pass.
    - `build/bots/stege.md` gives the same crash table as `0092`'s "After". Dag at easy is 3 of 40, which is the bound.
    - `build/bots/personalities.md` gives 447 / 543 e, 14.9 / 6.6 %, and 37.7 / 76.2 shots, as `0092` says.
  - 14 planted faults, in 17 Gradle runs, one build at a time (section 3). After each one I put the file back with `git checkout -- <file>`. `git status --short` is empty at the end.
  - Free space on the data volume: 6.8 GB at the start and 4.5 GB at the end. Load average 5–28 (another builder was working).
- **Read by me:**
  - the requirement texts in `krav.yaml` for FX_R12.03, FX_R12.04, FX_R09.09, FX_R12.09, FX_R03.04, FX_R18.07 and FX_R19.05;
  - the full diff `521e02b..8d1a7ce` of `DuelBot`, `RivalBot`, `TeamTasks`, `Bots`, `BotsDef`, `BotsV3ToV4`, `DataChecks`, `Formats`, `FormatVersion`, `PersonalitiesDef`, the two data files and the build files;
  - the tests `GameBots`, `BotLadderTest`, `TeamMatches` (its `playGame` part), `TeamBotsTest`'s new test, `PersonalityTest`'s slow test, and the diffs of `BotsFormatTest` and `PersonalityTest`;
  - the diffs of `granssnitt.md`, `moduler.md` and `matris.md`, and the README's "Det här fungerar";
  - `GameMatch` lines 150–240 and 313–317, `GameData.weapons()` and `DuelSetup.abilities()`/`magazine()`, to compare `GameBots` with how the game builds a bot.
- **Checked, not run:**
  - `git diff 521e02b..8d1a7ce` of `krav.yaml`, `kravspecifikation.md` and `README.md` is empty. No requirement text or status changed. In the matrix only test names changed: FX_R12.03, FX_R12.04 and FX_R03.04 have the renamed tests, FX_R09.09 has one new test and FX_R18.07 has one new test.
  - `git show 521e02b:assets/data/bots.json | cmp - format/src/test/resources/data/v3/bots.json`: identical. The v3 sample is the file that shipped before, byte for byte, as `0092` says.
  - `GameBots` builds a bot as `GameMatch` does:
    - `Bots.rival` with the shipped `bots.json` and `personalities.json`;
    - the weapons in `GameData.weapons()`'s order;
    - the afterburner, which is `DuelSetup`'s default;
    - full magazines, which is also `DuelSetup`'s default (`magazine(p)`).

    Two differences: the seeds, which `0092` states, and the first second of random controls, which is the soak's method. Neither weakens the proof.

## 2. Requirements audited

| Requirement (status) | Tests that carry it now | Faults (section 3) | Verdict |
|---|---|---|---|
| FX_R12.03 (klar): bots use the path prediction to avoid bodies and walls; they can hover and hold an orbit | `BotLadderTest.botsOfEveryLevelAndPersonalityDieOfPlanetsAndWallsInFewDuels` (slow), with `DuelBotTest` ×2, `BotFlightTest` ×2, `ComputerShipsTest`, `EnemyLadderTest` | Caught: A1 (in `quick`, through FX_R06.04.10's test), A2 and A3 (slow only) | **shown**. The hover and orbit clauses are shown for `Bots.duel`, not for the game's `Bots.rival` (N6) |
| FX_R12.04 (klar): three or more levels that differ in four ways | `BotLadderTest.aHarderBotBeatsAnEasierOne…WhateverItsPersonality` (slow), `BotLevelsTest` ×5 and others, unchanged | B1 caught by the slow ladder only (N2) | **shown** |
| FX_R09.09 (klar): free places in multiplayer modes can be filled with bots | `TeamBotsTest.inHoldTheZoneOnTheMoonCarousel…` (new, in `quick`, 4.6 s), plus round 2's `TeamGameTest`, `TeamKitTest` and `TeamClassesGameTest` | C1 and C2 caught in `quick` | **shown** |
| FX_R12.09 (klar): name, personality (aggression, caution), remembers who last shot it down | `PersonalityTest` ×3 (`quick`) and ×1 (slow), `RivalsInTheGameTest`, `TournamentGameTest`, `StandingsFormatTest` | K19, D1 and K31 all passed `quick`; the slow `PersonalityTest` caught each | **shown in `check`**. Round 2's N1 is not closed (N1 below) |
| FX_R03.04 (klar): four classes playable; acceleration or turn rate 25 % apart | `ClassValuesTest`, `ClassesAsFlownTest`, `ClassesGameTest` ×3, all passing in `quick`. `ClassBalanceTest` is also cited and fails on purpose (0092 D2; I did not run it) | E1 caught in `quick` by both 25 % tests | **shown**, by the tests that pass. See N4 on the failing test it also cites |
| FX_R19.05 (klar), the bots file part: `aValueTheBotsHaveNoMeaningForIsNamed` gains `burstAbove` at 0 and 1.5 and version 5 | `BotsFormatTest` | M4 caught | shown (for this part) |
| FX_R18.07 (pågår): bots format 4 and its migration | `BotsFormatTest.aFileOfVersionThreeGetsTheAfterburnersShareAsTheGameShipsIt` (new), and the version 1 and 2 tests | M1, M2 and M3 caught | the migration is shown. No status rests on it |

**Bots format 4 / `BotsV3ToV4`: shown by a test.**
- The new test reads the v3 sample and asserts that its behaviour and levels equal the shipped file's, and that `burstAbove` is 0.8.
- It also asserts that a v3 file holding `burstAbove` is refused, naming the field.
- Each of the three migration faults (M1–M3) was caught in `format`'s fast tests.

## 3. Faults planted

Each fault was planted alone. "Quick" means the module's `test` task (part of `quick`). "Slow" means `:ai:slowTest --tests …`.

| # | Requirement | Fault | Where | Fast tests run | Result |
|---|---|---|---|---|---|
| C1 | FX_R09.09 | The moon-zone branch is never taken (`carrier = best.inner() < 0 ? moving(…) : null`) | `TeamTasks.holdTask` | `:ai:test --tests '*TeamBotsTest'` | **caught in quick**: "most of the ships' time in a zone, seed 1: … pointsByKind={HOLD=2} …" |
| C2 | FX_R09.09 | `follow` drops the moon's velocity, so the bot trails the zone | `TeamTasks.follow` | same | **caught in quick**: seed 1, inZone=0.0, no points |
| K19 | FX_R12.09 | `Bots.rival` builds its duel bot and keep-away from `NEUTRAL`, keeping name and traits (round 2's K19) | `Bots.java:99–102` | `:ai:test`, `:client-core:test` (73 + 544 tests) | passed quick; **caught only by the slow** `PersonalityTest` ("a cautious bot keeps more distance") |
| D1 | FX_R12.09 | The cautious bot never backs off (`keepAway > 0` → `keepAway > 1`) | `DuelBot.attacking`, `:1283` | `:ai:test`, `:client-core:test` | passed quick; **caught only by the slow** `PersonalityTest` (cautious against neutral: 467 e against 447; the test needs more than 1.1 ×) |
| K31 | FX_R12.09 | Aggression has no effect: `Bots.rival` scales behaviour and level by `(who.name, 0.5, who.caution)` | `Bots.java:101–102` | `:ai:test` | passed quick; **caught only by the slow** `PersonalityTest` ("an aggressive bot attacks more": 37.7 shots, 14.9 % close, the neutral pair's numbers) |
| B1 | FX_R12.04 | `Bots.rival` flies every level as medium | `Bots.java:102` | `:ai:test`, `:client-core:test` | passed quick; **caught by the slow** `BotLadderTest`, both tests (e.g. Ada medium v easy 15–25; and 3 crash cells over the bound, N3) |
| A1 | FX_R12.03 | The kit bot skips crash avoidance (`orders.abilities() ? NaN : awayFromCrash(…)`) | `DuelBot.think`, `:453` | `:ai:test` | **caught in quick**, but only by `DuelBotKitTest.aBotBrakesWhileItKeepsOutOfACrashAtSpeed` (FX_R06.04.10). The slow ladder failed both tests (Ada easy 30 of 40, …) |
| A2 | FX_R12.03 | Bombs let go inside the bot's own blast (`clearOfBlast` always true) | `DuelBot.clearOfBlast` | `:ai:test` | passed quick; **caught by the slow** ladder's crash test: Dag easy 4, Dag hard 5, Esme easy 4 of 40 (the same cells as `0092`'s F3) |
| A3 | FX_R12.03 | No fuel saving (`saving` never true) | `DuelBot.think`, `:461` | `:ai:test` | passed quick; **caught by the slow** ladder: Cleo easy 7 of 40 crashes; Cleo hard v medium 8–0–32 |
| E1 | FX_R03.04 | Scout `engineForce` 2 150 → 1 700 | `assets/data/ships/scout.json` | `:ai:test --tests '*ClassValuesTest' --tests '*ClassesAsFlownTest'` | **caught in quick** by both ("scout and fighter: 0.2 and 0.167") |
| M1 | FX_R18.07 | `BotsV3ToV4.SHIPPED` 0.8 → 0.5 | `BotsV3ToV4` | `:format:test` | **caught**: the v3 test, and the v1 and v2 tests, which chain through it |
| M2 | FX_R18.07 | A v3 file holding `burstAbove` is not refused | `BotsV3ToV4.apply` | `:format:test` | **caught**: "Expected FormatException … nothing was thrown" |
| M3 | FX_R18.07 | The migration is not registered | `Formats.readBots` | `:format:test` | **caught** by 4 tests ("no migration from version 3") |
| M4 | FX_R19.05 | `burstAbove` left out of the range check | `DataChecks` | `:format:test` | **caught**: `"burstAbove" : 0` not refused |

In all: 14 faults. 7 were caught by fast tests in `quick`: C1, C2, A1, E1, M1–M4. That makes 8, since M1–M4 count as four; A1 was caught only through another requirement's test. 6 were caught only by slow tests in `check`: K19, D1, K31, B1, A2, A3. None passed everything I ran.

## 4. Findings

### Obstacles

None.

### Defects

**D1. `granssnitt.md` describes the rejected keep-away rule.**
- **What:** `docs/arkitektur/granssnitt.md:28` (the `PersonalitiesDef` row) says the cautious bot "backs off only while the gap closes".
- **What the code does:** `DuelBot.java:1283–1286` backs off when `closing(ship, other) > 0 || distance < keepAway * keep`. It backs off while the gap closes, and also whatever the gap does once the target is within `s` of the keep distance.
- **What the other records say:**
  - `PersonalitiesDef`'s Javadoc says the same as the code.
  - `0092` item 4 says the same, and records "backing off only while the gap closes" as a variant that was measured and left: two cautious bots spent 17.8 % of their time within 400 e, against 8.9 % allowed.
- **Why it matters:** the interface document states as the rule a behaviour that fails the slow test of FX_R12.09. Anyone reading it to change the bot or the data file is misled.
- **Severity:** Defect. One phrase to correct.

### Notes

**N1. Round 2's N1 is not closed: the bot's half of FX_R12.09 is held only in `check`.**
- K19 (round 2's fault, planted again) passed all 73 fast `ai` tests and all 544 fast `client-core` tests.
- So did two new faults:
  - D1, the cautious bot never backs off;
  - K31, aggression without effect.
- Only `PersonalityTest.overSeededDuels…` (slow) caught them.
- This round moved the keep-away from `RivalBot` into `DuelBot` and changed its rule, and added no fast test of it.
- `BotLadderTest` now flies the eight personalities, but asserts nothing about how they differ.
- The status is allowed: `check` runs `slowTest` (`build-logic/…/fysix.java-base.gradle.kts:76`). Two fast tests would close it, each a few lines:
  - one that `Bots.rival`'s duel bot flies `Personalities.behaviour(…, who)`;
  - one where a cautious `Bots.rival` backs off from a target in a set scene, as `DuelBotKitTest`'s scenes do.

**N2. FX_R12.04: that the game's bot flies the level chosen for it is held only by the slow ladder.**
- B1, every rival flying medium, passed all of `ai`'s and `client-core`'s fast tests.
- `GameSessionTest.eachBotSeatOffersThreeLevels…` checks the recording's level, not the bot's.
- `BotLevelsTest` checks `Bots.duel`, not `Bots.rival`.
- Held in `check`.

**N3. FX_R12.03: the crash bound's margins are thin.**
- **Fault B1 tipped three crash cells over the bound:** Bruno hard 4 of 40, Esme medium 7 of 80, Esme hard 4 of 40. B1 changes no crash avoidance; it only reshuffles who meets whom.
- **A2 and A3 were caught by one to four duels each.** A2 went 4–5 of 40 against a bound of 3; A3 went 7 of 40.
- **At the committed seeds Dag at easy sits on the bound,** at 3 of 40.
- `0092` says the margin is about one duel in a hundred ("a change to the bot can tip a cell of 40 duels"), and the seeds are fixed, so the test does not flicker.
- What this means for the proof: it bites, but a harmless change can turn it red, and a slightly harmful one can pass. The gate should know.

**N4. FX_R03.04 still cites `ClassBalanceTest`, which fails at this commit.**
- The status does not rest on it. The text (four classes playable; a 25 % gap in acceleration or turn rate) is shown by `ClassValuesTest` and `ClassesAsFlownTest`, which caught E1 in `quick`, and by `ClassesGameTest`, which passed in `quick` (I planted no fault there this round).
- But the matrix lists a failing test as evidence for a `klar` requirement, and the requirement text asks nothing of the balance: the 35–65 % band is the plan's proof.
- CLAUDE.md asks that a test be tagged only with a requirement it shows a part of. At most this test shows "playable".
- Whether to keep the tag belongs with the retune now in progress (0092 D2). I did not run the test, as the caller asked.

**N5. `PersonalityTest`: a cautious bot against a neutral one is at close quarters more often than a neutral pair.**
- My unplanted run gives "cautious against neutral" 20.1 % of the time within 400 e, against 14.9 % for "neutral against neutral".
- The test asserts that row's shot distance (543 against 447 e), and the close share only for the cautious pair (6.6 %).
- `0092` reports the 543 e and the 6.6 %, not the 20.1 %.
- FX_R12.09 does not say what caution must do, so the requirement is not affected. Whether "keeps more distance" holds against a neutral opponent is for the playtest (0092 question 2).

**N6. FX_R12.03: hovering and holding an orbit are shown for `Bots.duel` only.**
- `BotFlightTest`'s two tests fly `BotWorlds.bot`, the cannon-only duel bot.
- The game's `Bots.rival` shares the patrol code, but its personality scales values such as `margin`, and no test flies a named bot with no one to fight.
- This is unchanged by this round. `0092`'s "the proof now flies the game's bots" refers to the ladder only, which is accurate.

**N7. A stale error message.**
- `StandingsChecks.java:144` still says "keepAway: a share of the firing range, 0 to 1". Since `0092` the value is a share of the distance the bot closes in to.
- The message still names the file and field (FX_R19.05 holds). Only its description is out of date.

**N8. `0092`'s D5 changes have no test in the repository, as `0092` says.**
- The D5 changes are touching an object on a surface and a flag's carrier dodging fire.
- `0092` says its probe could not tell its fault P2 from chance, and that no test asserts the probe's numbers.
- No requirement status rests on them. Recorded so that the gate knows these rules are unguarded.

## 5. Do the documents claim more than the tests show?

- **`0092`:** every claim I could check by running held:
  - both ladder tests pass;
  - the ladder's crash table and the personality numbers match my run;
  - the moon-zone test fails without the moving branch (my C1);
  - F3's cells match my A2;
  - the v3 sample is the old file byte for byte;
  - FX_R03.04's 25 % clause is held by the passing tests.

  The probe numbers (`TeamRun`, `LadderSeeds`, `ClassSeeds`, `CrashProbe`) lie outside the repository, and I did not reproduce them.
- **`granssnitt.md`:** wrong on the keep-away rule (D1). The `BotsDef` row's account of format 4 matches the code and the test.
- **`moduler.md`:** the added sentence matches the code I read: the backing off sits below crash avoidance and dodging; the kit bot saves fuel and lets no bomb go within its own blast; a bot holds a zone that moves with a moon, may touch near a surface, and dodges while carrying a flag. The touch and the carrier's dodge are untested (N8).
- **`matris.md`:** generated; it matches the tags. It cites the failing `ClassBalanceTest` (N4).
- **`README.md`:** unchanged and has no W8 rows. Its W6 row, "den svårare slår den lättare i mer än hälften av matcherna", is still shown, now with the game's bots (slow). The command list's "`./gradlew soak` 1 000 botmatcher" understates the W8 part rather than overclaiming.

## 6. What I could not verify

- **Not run by me:**
  - `ClassBalanceTest`, as the caller asked;
  - `TeamBalanceTest`, `EnemyLadderTest` and `./gradlew soak`;
  - the full `check`, the render tests and `labb`;
  - `MatchDeterminismTest` with `--rerun` (it passed in `quick`, possibly from cache).

  `0092`'s statements about these runs are read, not repeated.
- **Not checked:**
  - that each changed test failed on `32a54f4` (I did not check out the old code). My C1 and C2 stand in for the moon-zone test;
  - `0092`'s F1/F1′ results and its probe tables.
- **Only a person can judge:**
  - whether Cleo reads as careful or shy;
  - whether the team modes against these bots are fun;
  - whether lifting the ball off a floor looks like a pilot or a glitch;
  - whether the bots still feel dangerous with fewer bombs.

  I cannot watch or play the game.
