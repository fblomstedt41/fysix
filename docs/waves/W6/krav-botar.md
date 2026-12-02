# W6 requirement audit: the bots (`4e3f5b1`)

**Auditor:** kravrevisor, 2026-12-02. **Scope:** the requirements touched by `4e3f5b1` ("feat(ai): bots choose by priority and fly at three levels") on `worktree-agent-aa69b2661a9fc9b1f`:

- FX_R12.03 and FX_R12.04, set to `klar`;
- FX_R12.02, set to `pågår`;
- FX_R12.13, FX_R12.01 and FX_R12.10, already `klar`, whose tests moved from the removed simple bot to the duel bot.

This is an audit only. I changed no code, test, data file or requirement, and committed nothing.

## What I ran and read

**Ran:** nothing through Gradle. The caller asked me not to, because a soak and `check` were running in this worktree. So I did **not** run `./gradlew quick`, as my standing procedure asks, and I did not plant any faults. I took the builder's list of planted faults as reported, without repeating them.

**Read (checked):**

- The diff of `docs/krav/krav.yaml`. Only three statuses changed; no requirement text changed. `kravspecifikation.md` and `matris.md` agree with `krav.yaml` and with the `@Krav` tags in the tests. The W6 summary row reads 15 / 2 / 3 / 0.
- Every test that cites FX_R12.01–04, 12.10 and 12.13: `BotPriorityTest`, `BotFlightTest`, `BotLevelsTest`, `BotLadderTest`, `DuelBotTest`, `DuelLevelsTest`, `BotsFormatTest` and `GameSessionTest.eachBotSeatOffersThreeLevelsAndARecordingOfThemPlaysBackToTheSameEnd`. I also read the removed `SimpleBotTest` (from `4e3f5b1^`) to see what moved and what changed.
- `DuelBot.java` in full; the diffs of `Bots.java`, `DuelSetup.java`, `GameMatch.java`, `GameData.java` and `DuelRecording.java`; `Replay.requireMatches` and `Playback.run`; `assets/data/bots.json`; `assets/data/ships/fighter.json`.
- `docs/adr/0063-bots-with-priorities-and-three-levels.md`; the diffs of `granssnitt.md`, `moduler.md` and `material.md`; the W6 section of `docs/genomforandeplan.md`; `README.md`; `docs/waves/W4/telemetri.md` (the 77 deaths); `docs/krav/audit-2026-12-01.md`.
- Test results left in the build folders, with their times:
  - `ai/build/test-results/slowTest/TEST-net.force2dev.fysix2.ai.BotLadderTest.xml`, written at 01:51:06. It is the only ladder result there.
  - `ai/build/bots/stege.md`, written by the same run.
  - The JUnit files for the `ai` tests (01:55), `GameSessionTest` (01:55:45) and `BotsFormatTest` (01:52). All show 0 failures.
  - The commit was made at 01:56:03. I assume the 01:55 results are the commit hook's `quick` on the committed tree. I did not check this.
  - The soak that finished while I worked: `build/soak/rapport.md` and `build/soak/matcher.jsonl`, both written at 02:05:55. I broke the per-match lines down by level with a short Python script read from standard input. Apart from this report I wrote nothing to the worktree.

**Not checked:**

- Whether any test fails when a behaviour is taken out. I made no mutation runs.
- The result of the `check` I was told was running. Up to 02:17 no new ladder result had appeared. No file in this worktree's build folders was written after 02:06.
- Anything a person must judge: whether the bots feel fair, and whether one can beat the easy bot and lose to the hard one. That is the wave's human check (`genomforandeplan.md:306`).

## Judgements

| Requirement | Status | Tagged tests | Judgement | What is missing |
|---|---|---|---|---|
| FX_R12.03 Use the predicted path not to fall into bodies or fly into walls; hover and hold an orbit | **klar** | 5 | **shown in part** | No test shows that the bot looks ahead along its predicted path. The only quick test for walls is the W3 floor test. An earlier audit showed that it did not fail when the W3 bot's wall margin was removed; for the duel bot this is not checked (finding 2). |
| FX_R12.04 At least three levels, differing in reaction time, aim error, eagerness and gravity in the aim | **klar** | 9 | **shown** (the requirement text) | Nothing in the text. But the plan's proof, `BotLadderTest`, has no passing run I could see; its only result fails (finding 1). |
| FX_R12.02 Priority order: crash, shots, refuel/repair, task or attack, patrol | pågår | 5 | shown in part | "Utför uppgift", as the builder says. Also several pairs of the order, dodging at the easy level, and what "patrol" means (finding 5). |
| FX_R12.13 A simple bot can be chosen in a duel | klar | 8 | shown | The menu test now picks "bot, lätt". The W3 assertions are kept and run at every level. The two-bot duel limit went from 5 to 10 minutes. |
| FX_R12.01 Bots use a player's controls and obey the same physics | klar | 3 | shown | Replaying the bot's controls without the bot gives the same state (medium level, seed 7). `Bot.decide` returns `PlayerInput` at every level. |
| FX_R12.10 No firing at a ship protected after coming back | klar | 1 | shown | Every level, checked at every step while the target is protected, at least twice; and the bot does fire otherwise. |

**How each FX_R12.04 leg is shown (checked by reading):**

- **At least three levels:** the shipped data has easy, medium and hard, easiest first (`BotLevelsTest.java:34-50`, `BotsFormatTest.java:30-39`). A file with fewer than three is refused (`BotsFormatTest.java:72-81`). The setup offers all three and records them (`GameSessionTest.java:551-605`). `GameMatch` builds the bot from the same `level` value it records, so the bot that flies is the one the menu shows.
- **Reaction time:** the shortest time between two changes of aim equals each level's reaction time exactly (`BotLevelsTest.java:61-87`).
- **Aim error:** the aim is off by at most the level's error and by at least half of it, worst for easy and best for hard (`:89-116`).
- **Eagerness:** the first shot comes within 85–100 % of the firing range times the eagerness, nearest for easy and farthest for hard (`:118-145`).
- **Gravity in the aim:** easy aims due east on average over 100 seeds; medium and hard aim above. Hard's shot meets a falling target within 7.5 e, where a straight shot misses by more than 50 e (`:147-182`).

**Tags.** Every tagged test shows a part of the requirement it names. None is tagged in advance. `BotFlightTest.twoBotsTouchingAboveTheCaveFloorPullApartAndFightOn` is tagged FX_R12.02. It shows "avoid a crash" with a ship it touches, though not the order between behaviours. That is a fair part.

## Findings

### 1. The only ladder result is a failing run, and the ADR's measurement has no run behind it. **Brist**, which becomes a **Hinder** if the running `check` fails the ladder

**What.**

- `ai/build/test-results/slowTest/TEST-net.force2dev.fysix2.ai.BotLadderTest.xml` comes from a run that started at 2026-12-02T00:50:32Z (01:50 local time) and took 34.6 s. It has one failure: `medium won 15 of 40 against easy` (`BotLadderTest.java:217`). The crash-share test passed.
- `ai/build/bots/stege.md` (01:51:06) is that run's table:

  | Pairing | A won | B won | Drawn | Time-ups |
  |---|---|---|---|---|
  | medium – easy | 15 | 18 | 7 | 20 |
  | hard – medium | 13 | 18 | 9 | 19 |
  | hard – easy | 14 | 16 | 10 | 19 |

  Its crash shares are easy 4.2 %, medium 0.8 % and hard 0.8 %.
- ADR 0063 says (`:103-108`):
  - "medium beat easy 38 of 40, hard beat medium 36 of 40, hard beat easy 40 of 40";
  - crash shares of 5.0 / 2.5 / 1.7 %;
  - "240 matches in about 75 s" (`:95`);
  - "two easy bots reach the 180 s limit in about half their matches, two medium in about 40 %".

  No file in the worktree holds these numbers.
- No ladder ran between 01:51 and the commit at 01:56. The 01:55 results are from `test`, which leaves out the `slow` tag.
- **Assumed, not checked:** the failing run is the builder's planted fault "every level flying as medium".
  - All six pairings come out about even, each with 18–20 time-ups, which is what medium against medium gives.
  - At 01:55, `BotLevelsTest.aMoreEagerBotOpensFireFartherAway` passed. It could not pass with every level flying as medium, so the fault was gone by then.

**Where.** The two build files above; `docs/adr/0063-bots-with-priorities-and-three-levels.md:95,103-108`; `BotLadderTest.java:211-221`.

**Why it matters.**

- `BotLadderTest` is the plan's automatic proof for W6: "En svårare bot slår en lättare i mer än hälften av matcherna, i varje steg" (`genomforandeplan.md:304`).
- FX_R12.04 is `klar` and cites this test.
- The ADR's numbers are the only record that the proof passed. The only file that could back them says the opposite.

**What would settle it.**

- The ladder result for the committed tree from the `check` now running, with its `stege.md`.
- The ADR's "first measurement" replaced by that run's numbers, or by a line naming the run they come from.
- If that run fails, the ladder is a Hinder for the gate, and FX_R12.04 cites a failing test.

### 2. FX_R12.03: no test shows that the bot uses the predicted path, and the walls leg rests on a test that did not catch the W3 bot's wall margin being removed. **Brist** (shown in part, on a `klar` requirement)

**What.** The requirement has five legs: (a) use the predicted path, so as (b) not to fall into bodies and (c) not to fly into walls; (d) hover; (e) hold an orbit.

- **(d) and (e) are shown well.** At every level the bot holds within 40 e for 30 s in a pull of 50 e/s² (`BotFlightTest.java:30-57`). It keeps within 15 % of 1,200 e and goes round a planet at least once in 90 s, never touching it (`:59-108`). Both tests have a control showing that the ship falls without the bot.
- **(b) and (c) are shown by two quick tests and by the ladder:**
  - `DuelBotTest.aBotOfEveryLevelKeepsClearOfAPlanetItIsFallingToward` (`:131-156`) and `aBotOfEveryLevelKeepsOffTheFloorOfACave` (`:158-183`).
  - `BotLadderTest.botsOfEveryLevelDieOfPlanetsAndWallsInFewMatches` (`:223-233`), which runs in `check` only.
- **The two quick tests are W3's `SimpleBotTest` tests, unchanged and now run at every level.** Compare `4e3f5b1^:ai/src/test/.../SimpleBotTest.java:122-167`.
  - The 2026-12-01 audit confirmed that "the bot's wall margin can be removed with no test failing (`SimpleBot.java:302`)" (`docs/krav/audit-2026-12-01.md:138`). The cave-floor test already existed then; it came with the simple bot in `eeb7428` (2026-11-30).
  - The README still says of that bot: "att den håller avstånd till väggar visar inget test" (no test shows that it keeps away from walls) (`README.md:30`).
  - The same test now carries FX_R12.03's walls leg in `quick`.
- **Neither quick test puts the bot where only looking ahead saves it.**
  - In both, a lone bot starts at rest 40 e above a planet or 100 e above a floor.
  - With no one to fight, the duel bot patrols. Patrol hovers or orbits against gravity on its own (`DuelBot.java:828-885`).
  - A check of the ship's present distance would raise the alarm just as the predicted path does.
  - The floor test has no control showing that the ship would hit the floor without the bot.
- **No planted fault took the crash avoidance out, or made it ignore the path.**
  - The reported faults that touch it are "attack before crash avoidance" and "no pulling apart when touching".
  - "Predicted path ignored" is listed among the aim faults. The test comment at `BotLevelsTest.java:175` ties the path to the hard aim.
  - If that fault was in fact in the crash avoidance, and an FX_R12.03 test failed with it, this finding drops to a Notering. The builder should name the test.
- The ladder's crash share could catch a bot with no crash avoidance at all. Whether it does is not checked.

**Where.** `docs/krav/krav.yaml:1707-1712`; `DuelBotTest.java:131-183`; `DuelBot.java:227-311` (`awayFromCrash`) and `:828-885` (patrol, steer).

**Why it matters.**

- The requirement names the predicted path as the means. Looking ahead is what lets a fast bot brake or turn in time, where reacting to what is near comes too late.
- By my reading, a bot that only reacts to what is near it would pass every quick FX_R12.03 test. I did not run this.
- "Klar" here would repeat W3, where a wall rule could be removed without any test noticing.

**What would settle it.**

- A test where the danger lies only along the path. For example: the bot moves at cruise speed toward a wall, or its gravity-bent path runs into a planet while it attacks an enemy beyond. The test asserts that it turns away while still farther from the obstacle than a reaction to its present position can explain.
- Plant "path cut to its first point" and "crash avoidance off" and see that test fail. Check at the same time whether the floor test fails; if it does not, it should not carry the walls leg.
- Otherwise, set FX_R12.03 back to `pågår`.

### 3. The touching-bots test does not show that they fight on, and the ADR says it does. **Brist**

**What.**

- `BotFlightTest.twoBotsTouchingAboveTheCaveFloorPullApartAndFightOn` records the first kill on any `SimEvent.Destroyed` (`:136-138`). It asserts "one shot the other down within a minute" (`:142`).
- The test plays Grottan under Klassisk, where walls kill. The bots start at y = 190, 90 e above the top of the floor (`ram-nere`, y 0 to 100).
- A bot that pulls apart and dies on the floor therefore passes, as does one destroyed by a ram.
- ADR 0063 says: "they must touch for less than a second and one must shoot the other down within a minute" (`:90`).

**Why it matters.** Telemetry W4's B1 was that touching bots stopped fighting. The "pull apart" half is shown: they touch for less than a second (`:141`). The "fight on" half is claimed in the ADR but not shown.

**What would settle it.** Count only a `Destroyed` with cause `SHOT` and `by` set to the other slot, as `DuelBotTest.java:64` does. Or let the ADR say what the test shows.

### 4. The crash-share limit is not like for like with the W3 bot, and the soak on this tree does not show "better". **Brist** (the ADR claims more than is shown)

**What.**

- `MOST_CRASHES = 0.075` of matches (`BotLadderTest.java:42-48`). ADR 0063 justifies it like this (`:97`):

  > The W3 bot came to about one match in thirteen: 77 such deaths in the thousand soak matches … The W6 bots should do better at every level.
- **The baseline counts deaths, not matches.** The 77 are deaths, not matches with a death. The W4 telemetry gives wall 0.56 % and planet 0.40 % of 8,043 deaths, which is about 77 (`docs/waves/W4/telemetri.md:56`). That soak had two to four players and three levels.
- **The ladder plays duels only:** two players, three lives, a draw at 180 s.
- **The soak that ran on this tree after the commit gives a comparable figure:** two to four players, counted per death as in W4. It wrote `build/soak/rapport.md` and `matcher.jsonl` at 02:05:55. It started 11 s after the commit, on a clean tree, so I assume it is the committed code. I did not start it; I read its output.
  - 1,000 matches, with bots of all three levels in turn (`SoakTest.java`, `LEVELS.get((n + i) % 3)`); 6,349 ships destroyed.
  - 31 died against a body and 56 against a wall: 87 deaths, or 1.37 % of all deaths. The W4 soak had 77, or 0.96 %.
  - On the three levels the W4 soak played, at least 50 of 4,040 deaths (1.24 %) were against a body or a wall. Per match only the total of own deaths is kept, waves included, so I counted all 23 wave deaths as if they fell on these levels; that gives the lower bound.
  - Of the 660 matches with three or four players, 89 have an own death (body, wall or wave). Even if all 23 wave deaths fell in different ones of these matches, at least 66 matches (10 %) remain with a death against a body or a wall. That is above the ladder's 7.5 %, and above the W3 bot's one in thirteen.
  - In the 340 duels, 12 matches (3.5 %) have an own death.
- **Not checked:** why the share rose. Two candidates are the new levels and fuel, which the engine has burned since W5, so a bot may fall when its tank is empty. The soak does not record why a ship died.

**Why it matters.**

- The plan's proof is "Botar dör av planeter och väggar i högst en angiven andel av matcherna" (`genomforandeplan.md:304`). It names no number of players.
- The ladder measures duels only, where the bots crash least. The ADR then compares the result with a soak baseline of two to four players and calls it better.
- The soak on the same tree shows the opposite per death, and also on the same three levels.

**What would settle it.**

- The ADR stops claiming "better", or the limit is measured where the baseline was: the soak, per death, on the same levels.
- If a crash share of three- and four-player matches is meant to hold, the ladder or the soak should check it.
- The soak should record why a ship died, so that an empty tank can be told from a missed wall.

### 5. FX_R12.02 (`pågår`): what remains besides the task. **Notering**

- **Orders shown:**
  - avoiding a crash wins over attack (`BotPriorityTest.java:38-79`, every level);
  - dodging wins over attack (`:135-149`, medium and hard only);
  - refuel and repair win over attack (`:232-275`, every level);
  - the bot patrols when no one is there to fight (`BotFlightTest.java:44,48`).
- **Not shown:**
  - crash over shots, shots over refuel or repair, and crash over refuel or repair;
  - dodging at the easy level;
  - that it does not dodge while its shield is above half (ADR `:34`).
- **What counts as patrol.** Patrol is hovering or orbiting in place (ADR `:48-50`). Whether that is "patrullera" is for the customer, or for FX_R12.07's "följ en väg, vakta en zon".
- **Timing.** FX_R12.07 belongs to W6 (`krav.yaml:1731-1736`). FX_R12.02 can become `klar` within W6 only if FX_R12.07 lands in it.
- **The bot's own report.** Several assertions rest on the bot's report of what it is doing, `DuelBot.doing()` (`DuelBot.java:122`). That method is public and used only by tests. In `BotPriorityTest.java:215`, "did not attack while in need" is that report alone. The landing on the pad that follows is observed. This is for arkitekturvakt to judge as a test hook in production code.

### 6. Statements in ADR 0063 with no test or record behind them. **Notering**

| Line | Statement | Evidence |
|---|---|---|
| `:34` | Dodges only below half its shield | No test that it does not dodge above |
| `:35` | Never dodges toward a wall or the edge | No test |
| `:36` | "Without this condition … 7 % of shots hit and matches did not end" | An earlier experiment with no record |
| `:40` | Gives up a trip after 25 s; "under the pushing shields of Bastionerna a bot otherwise burned its whole tank" | No test |
| `:49` | Orbits "in the sense it was already going" | The orbit test starts at rest |
| `:72` | "The game checks at start that the file has the three levels the setup offers" | Code at `GameData.java:105-113`; no test produces its message |
| `:84` | "A recording from before W6, without the field, still plays" | No test. `Replay.requireMatches` (`Replay.java:85-91`) refuses a recording from another program version, so a recording made before W6 cannot play anyway. The sentence holds only for reading the setup line (`DuelRecording.java:129`). |
| `:109` | "No reference image changes. The setup's image shows no bot seat." | Not checked by me |

### 7. A stale comment. **Notering**

`BotPriorityTest.java:202` says "the slowest level keeps to a plan for 0.35 s". The easy level's reaction time is 0.3 s (`assets/data/bots.json`). 0.35 s was its earlier value (ADR `:66`). The 60-step allowance covers both, so the test is not wrong.

### 8. The README still describes the removed bot. **Notering**

- `README.md:30` names "En enkel bot", with "Testerna i `ai`" as the evidence. `Bots.simple` is gone, and those tests now fly the duel bot.
- The soak (`:30`) and smoke (`:33`) rows rest on runs made with the old bot.
- The commit did not change the README, and the README makes no W6 claim, so nothing is overclaimed.
- When W6 reaches the README, these rows should say the bot was replaced and which runs are from before.

## Summary

- **FX_R12.04: the requirement text is shown, leg by leg.** The open question is the ladder: its only visible result is a failing run (finding 1). If the running `check` passes it, finding 1 shrinks to correcting the ADR's numbers.
- **FX_R12.03: shown in part.** Hovering and orbiting are shown well. Use of the predicted path is not shown, and the walls leg rests on a test that an earlier audit showed blind to the W3 bot's wall avoidance (finding 2). The soak on this tree has more deaths against bodies and walls per death than the W3 bot had (finding 4).
- **FX_R12.02: `pågår` is the right status,** for more reasons than the task alone (finding 5).
- **FX_R12.13, FX_R12.01 and FX_R12.10 are still shown** after their tests moved to the duel bot.
