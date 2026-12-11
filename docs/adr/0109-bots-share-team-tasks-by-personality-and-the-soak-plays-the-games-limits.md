# 0109 The bots share Håll zonen and Samlarkamp by personality, and the soak plays the game's limits

**Status:** in force. 2026-12-11, wave W9, the gate. Builds the three proposals the customer chose in `0108`. Written in English at the customer's request. Changes `ai.api`: a second `Bots.rival`, which is told the personality of every slot's bot (`crew`). Widens what the bots' value `defendEvery` means (the Javadoc of `BotsDef.Behaviour`, `format.api`); no value moves, and no file format changes. The game (`client-core`'s `GameMatch`) tells its bots the crew. The soak (`ai`'s `SoakTest`) plays each team mode to the setup's default limit of points, and a new fast test in `client-core` checks its copy of the limits. How each is built is the builder's choice (`0108`, "does not decide"); the choices are below.

## Context

`0108` records the customer's answer of 2026-12-11, "All three now", to W8's open point 1:

1. **Håll zonen:** which bot holds a zone is chosen by personality, not by seat. With one person and bots, the person's side won 66–78 % among bots on five of six rows (telemetry W8 round 3, D1). The team order puts the cautious Gry first, so in every such match she was the other team's first ship, and the first ship of a team held (`0096`, rule 2: of each `defendEvery` ships by slot, the first holds).
2. **Samlarkamp:** the bots contest the crystals. On Månkarusellen, two against two, at the default limit of 20, a match was a 2.5-minute race in which the teams never came within 2,443 e of each other (median), 38 of 40 without a death (telemetry W8 round 3, D3).
3. **The soak** plays each team mode at the game's own limits (`0094`), not at first to 3 (`SoakTest.TEAM_LIMIT = 3`), so that it can see the zone contest: at first to 3, every Håll zonen match on Månkarusellen ended in 9–10 s, before a contesting ship arrived (telemetry W8 round 3, D2; W9, D1).

The customer gave no target for how often the person's side wins (`0108`). None was set here; the share was measured before and after.

## Decision

### 1. A team's tasks are shared by how boldly its bots fly

**The rank.** Of the ships of a team, ranked: first the ships whose bot's personality is not known (a person's), by slot; then the bots, the least cautious first; of the same caution, the more aggressive first; then by slot. This is `TeamTasks.boldRank`. A bot that knows no personality ranks the ships by slot; it still takes the new count below and, in Samlarkamp, the chase, so `Bots.duel` and the old `Bots.rival` change too (four against four, ranks 0 and 1 keep where ranks 0 and 3 did).

**Who keeps to the task and who contests.** Of a team of n ships, the first `ceil(n / defendEvery)` by that rank keep to their task, and the others contest (`TeamTasks.contests`). With the shipped `defendEvery` of 3: a team of one keeps to its task (as before); of two, the first keeps and the second contests (as before, by the new rank); of four, the first two keep and the other two contest. `0096` made every third ship by slot, counted from the first, hold (ranks 0 and 3 of four); now it is the boldest two. The number of each is unchanged.

**In Håll zonen** (`zoneFor`) a ship that keeps to its task holds the zone nearest it, and one that contests goes to the zone another team holds alone, as `0096` built it. Only who does which changed.

**Why caution.** Telemetry W8 round 3 measured the other team's holder, two against two at 60: Bruno (caution 0.6) 27.5–48.8 % for the person's side, Dag (0.5) 37.5–60.0, Esme (0.4) 35.0–57.5, Gry (0.8) 66.2–75.0, Cleo (0.9) 82.5–95.0. The more cautious the holder, the more its team lost; caution raises the shares at which a bot dodges, repairs and refuels (`personalities.json`), and a holder that leaves its zone loses it (assumed there, not traced). Caution is a trait every named bot has, so no new number was needed.

**A person ranks first.** The bots cannot know what a person will do, so a person's ship counts as keeping to its task: in a team of the person and one bot, the bot contests, as it did. So the person's own bot teammate in two against two does what it did before. Only the bots of an all-bot team, and the bots after the person in a larger team, are ranked by personality.

**How the bot knows.** A bot sees only the world, not its teammates' traits. The game now makes its named opponents with `Bots.rival(…, who, crew)`: `crew` is every slot's personality, its own among them, null for a slot no named opponent flies (a person's, a racer's). `GameMatch` builds the list once before it makes the bots. The old `Bots.rival` stays, with no crew, and ranks by slot; the game no longer calls it, only tests do; `Bots.duel` and the computer's ships know no crew either, so the proofs that fly them (`TeamBalanceTest`) rank by slot.

With the shipped seating of one person (`0096`, part 2) the teams' tasks become:

| Ships | The person's team, keeps / contests | The other team, keeps / contests |
|---|---|---|
| 2 v 2, before | person / Frej | Gry / Holger |
| 2 v 2, after | person / Frej | **Holger / Gry** |
| 4 v 4, before | person, Dag / Frej, Ada | Gry, Esme / Holger, Bruno |
| 4 v 4, after | person, **Ada / Frej, Dag** | **Holger, Esme / Bruno, Gry** |

### 2. In Samlarkamp, a contesting ship goes after the other team's carriers

A ship that contests (the same rule and rank as above) and carries nothing goes after the nearest carrier of another team in play, wherever it is (`TeamTasks.collectTask`, `carrierOfAnother`). Within notice, the existing attack on a carrier takes over (the priority target, FX_R09.01.07). With no carrier of another team in play, or once it carries crystals itself, it collects as the others do. So with one person and one bot a team, the bot is the one that contests.

**Two ways were tried** (probe below, one person's seating, 40 matches a row). (A) With no carrier, go to the crystal nearest a ship of the other team; (B) with no carrier, collect. Both ended the race without contact on Månkarusellen. (A) met more (an enemy within 600 e in 0.46 of the ship time two against two, against 0.34 for B), but scored much less: two against two, 6, 3 and 22 of 40 matches reached 20 (Månkarusellen, Brunnarna, Vågskålen), so the clock decided the rest, with 31 points of both teams a match on Månkarusellen against 39 before. (B) reached 20 in 26, 35 and 39 of 40, with 36 points. **B was chosen**: it contests the crystals in transit and keeps the mode a race to 20 that the customer kept (`0107`, answer 7). A is not built.

### 3. The soak plays the setup's limits

- **Limits.** `SoakTest.TEAM_LIMITS` is a copy of client-core's `DuelSetup.GOALS` and `DEFAULT_GOAL`: Strid, Erövra flaggan and Boll first to 3, Samlarkamp to 20, Håll zonen to 60. ai's tests cannot see client-core, so the copy is checked: client-core's new fast test `SoakLimitsTest` reads the copy's lines from `SoakTest.java` and requires them equal to the setup's default of every team mode. client-core's `test` task has `SoakTest.java` as an input, so a change to the copy runs it again. Matches still last at most 180 s.
- **One person's seating.** Håll zonen and Samlarkamp are also played a second time with the game's seating for one person (`0096`, part 2): a neutral bot in the person's place, which the other bots know no personality for, and the team order after it. These are the rows "person" in the report; the old rows are "soak", seated as before (the first place's named bot turns with the seed). 480 matches more.
- **New columns.** "The first place's side", the share of the first place's team, a draw half: in the rows "person", the person's side. "Nearest approach, median": the least distance between ships of the two teams in a match, after the first second. The match lines in `matcher-w8.jsonl` carry `seating`, `limit` and `closest`.
- **Bounded.** `soakTest` gets a time limit of 90 minutes (Gradle's `timeout`), as `slowTest` has one (`0087`, addendum of 2026-12-10): a run that stands still fails by the task's name.

## Before and after

**How it was measured.** Before is the code of `0d46bd53` (W9 at `0108`); after is this change. A probe outside the repository (`scratchpad/bots/probe/BotsProbe.java`) plays `TeamMatches.playGame`'s loop with the game's bots (`GameBots`, medium, fighters with the afterburner), 180 s, seeds 1–20 in both orders: 40 matches a row, at the setup's limits, with the soak's seating and with one person's seating (a neutral bot in the person's place, the team order after it). Its matches are the new soak's rows: the after columns below are the soak's own rows, and the probe on the after code gave the same winner, scores and length to the step in 960 of the soak's 960 matches of Håll zonen and Samlarkamp (checked). "Side" is the share of the person's side (one person's seating) or of the first place's side (the soak's seating), a draw half; with 40 mirrored matches a share has a standard error of about 8 points. "Enemy within 600 e" is the share of the ships' time in play, after the first second, with a ship of the other team within notice; the soak does not log it, so it is the probe's. "Nearest" is the median over the matches of the least distance between ships of the two teams.

### Håll zonen at 60, one person's seating

| Level, ships | Person's side | Deaths a match | Wall or body | Length, median | Nearest |
|---|---|---|---|---|---|
| Månkarusellen, 2 v 2 | 70.0 → **57.5 %** | 3.2 → 4.0 | 0 of 127 → 2 of 161 | 75 → 76 s | 58 → 60 e |
| Månkarusellen, 4 v 4 | 62.5 → 65.0 % | 8.6 → 10.1 | 4 of 342 → 6 of 405 | 75 → 79 s | 15 → 16 e |
| Vågskålen, 2 v 2 | 66.2 → 66.2 % | 12.9 → 12.9 | 5 of 515, the same | 180 s (none at 60) | 13 e |
| Vågskålen, 4 v 4 | 53.8 → 53.8 % | 25.7 → 25.7 | 9 of 1,027, the same | 180 s (none at 60) | 12 e |
| Fyrklövern, 2 v 2 | 75.0 → 75.0 % | 9.5 → 9.5 | 0 of 381, the same | 155 s | 14 e |
| Fyrklövern, 4 v 4 | 77.5 → 77.5 % | 26.6 → 26.6 | 2 of 1,064, the same | 180 s | 12 e |

The soak's seating, the first place's side: Månkarusellen 57.5 → 65.0 % (2 v 2) and 82.5 → 62.5 % (4 v 4); Vågskålen 57.5 and 75.0 %, Fyrklövern 52.5 and 77.5 %, the same before and after.

What the rows say:

- **Only Månkarusellen moves, and it can only move there.** Vågskålen and Fyrklövern have one zone each. Every ship goes to it, whether it holds or contests (`zoneFor`: the zone another team holds alone is the nearest zone), so who holds means nothing there, and the four rows on those levels are the same to the match before and after. W8 round 3's D1 found the lean on all three levels and varied the bot in Gry's place; on the one-zone levels that changed the bot's own flying, not its task. **The lean on those two levels, 66.2 / 53.8 % and 75.0 / 77.5 %, is untouched by this decision.**
- **Månkarusellen two against two** goes from 70.0 to 57.5 %, with the bold Holger holding for the other team and Gry contesting. Four against four it is 62.5 → 65.0 %, within the noise. (W8 round 3 measured 67.5 / 72.5 % for these two rows; W9's turning objects and wave shadow moved the team part since, W9 telemetry N2.)
- **The contest is unchanged in kind.** Deaths a match rise a little on Månkarusellen, crashes stay rare (2 of 161 and 6 of 405), and every match there still ends at 60 in about 80 s.

### Samlarkamp at 20, one person's seating

| Level, ships | Person's side | At 20 | Length, median | Deaths a match | Nearest | Enemy within 600 e | Points of both, median |
|---|---|---|---|---|---|---|---|
| Månkarusellen, 2 v 2 | 50.0 → 58.8 % | 40 → 26 | 153 → 169 s | **0.1 → 1.8** | **2,444 → 19 e** | **0.00 → 0.34** | 39 → 36 |
| Månkarusellen, 4 v 4 | 55.0 → 50.0 % | 40 → 39 | 98 → 134 s | 2.2 → 5.0 | 53 → 14 e | 0.14 → 0.45 | 38 → 36.5 |
| Brunnarna, 2 v 2 | 52.5 → 43.8 % | 40 → 35 | 125 → 156 s | 0.2 → 1.4 | 207 → 23 e | 0.03 → 0.24 | 38 → 36.5 |
| Brunnarna, 4 v 4 | 47.5 → 53.8 % | 40 → 39 | 89 → 114 s | 2.0 → 4.2 | 19 → 14 e | 0.19 → 0.43 | 38 → 36 |
| Vågskålen, 2 v 2 | 42.5 → 45.0 % | 40 → 39 | 113 → 141 s | 1.2 → 2.3 | 28 → 17 e | 0.20 → 0.41 | 38 → 37 |
| Vågskålen, 4 v 4 | 57.5 → 30.0 % | 40 → 40 | 91 → 120 s | 3.8 → 5.6 | 15 → 13 e | 0.40 → 0.53 | 37.5 → 36 |

The soak's seating gives the same picture: on Månkarusellen two against two, nearest 2,444 → 21 e, an enemy within 600 e 0.00 → 0.40, deaths 0.1 → 2.5 a match, 27 of 40 at 20 (median 172 s); the first place's side 47.5–70.0 % on the six rows (before 35.0–57.5 %). Wall or body deaths in Samlarkamp: 5 of 1,563 in the soak's 480 matches.

What the rows say:

- **Månkarusellen is no longer a race without contact.** The teams meet in every row (nearest 13–23 e), and a third to a half of the ships' time has an enemy within notice.
- **The matches are longer.** A team of two now has one collector, so it scores a little slower: 22 of the 240 matches in one person's seating end on the clock where none did, 20 of them two against two, and the median length rises by 16–36 s. On Månkarusellen two against two the clock decides 14 of 40.
- **The person's side** lies within 43.8–58.8 % on five rows and 30.0 % on Vågskålen four against four. The last is 2.5 standard errors from even; it was not traced.

### The soak

Before is the W9 gate's soak at `ea779614` (`build/soak/` of the `w9` worktree; `ai`, `sim` and `format` are the same as at `0d46bd53`), first to 3; after is this change's run.

| | Before | After |
|---|---|---|
| Duels (`matcher.jsonl`) | 1,000 | the same file, byte for byte (`shasum` 62ee187a…) |
| Class duels | 1,920 | the same lines, byte for byte |
| Team matches | 1,200, all first to 3 | 1,680: 1,200 seated as before, at the setup's limits, and 480 with one person's seating |
| Strid, Erövra flaggan, Boll (720 matches) | first to 3 | the same 720 matches to the step |
| Mean length, Håll zonen (soak's seating, 2 v 2 / 4 v 4) | Månkarusellen 10 / 9 s, Vågskålen 33 / 92 s, Fyrklövern 27 / 35 s | 80 / 88 s, 180 / 180 s, 159 / 169 s |
| Mean length, Samlarkamp | Månkarusellen 22 / 23 s, Brunnarna 23 / 17 s, Vågskålen 18 / 18 s | 169 / 129 s, 153 / 119 s, 142 / 112 s |
| Team deaths | 7,182; wall or body 1.7 % | 14,992; wall or body 1.1 % |
| Simulated ship-steps of the W8 part | 138.7 million (team 79.9) | 224.1 million (team 165.3), 1.62 times |
| W8 part, on 4 threads | 361 s | 651 s |
| Whole `./gradlew soak` | not recorded | 21 min 47 s |
| Problems | 0 | 0 |

**How much longer.** The W8 part does 1.62 times the simulation work (the duels' part is unchanged), and took 651 s against 361 s. The two times are from different loads: this run had load averages of 20–30 from other builds on the machine, and the W9 run's load is not recorded. The bound of 90 minutes is about four times this run.

**The soak now sees the contest.** Månkarusellen's Håll zonen matches (the soak's seating) last 80–88 s on average with 4.0–9.6 deaths a match, where at first to 3 they ended in 9–10 s with none. Samlarkamp's rows show the contact above.

## Tests

All fast (in `quick`). The times are from one run at a load average of about 30 from other builds.

| Test | Shows | Time |
|---|---|---|
| `ai`, `TeamBotsTest.inHoldTheZoneTheBoldestBotOfATeamHoldsAndTheMoreCautiousGoesToContest` (FX_R09.09, FX_R12.09), **new** | Two against two on Månkarusellen, no limit, 45 s, seeds 1 and 2: Gry, Ada, Holger, Cleo by slot, the teams alternating. Gry is first of her team by slot and its most cautious: she spends most of her time in the zone where Ada, the other team's boldest, spends most of hers, and Holger in the zone where Cleo spends most of hers. | 2.4 s |
| `ai`, `TeamBotsTest.inCollectOnTheMoonCarouselABotOfEachTeamContestsTheOtherTeamsCrystals` (FX_R09.09), **new** | Two against two on Månkarusellen in Samlarkamp (Ada, Bruno, Cleo, Dag), no limit, a minute, seeds 1 and 2: ships of the two teams come within notice of each other. | 2.5 s |
| `client-core`, `TeamTasksInTheGameTest.inHoldTheZoneTheGamesBoldestBotOfATeamHoldsWhateverItsSeat` (FX_R09.09, FX_R12.09), **new** | The game's own match (`GameMatch`) of Håll zonen on Månkarusellen with four bots in the four seats, 45 s: Bruno, first by place of his team but more cautious than Dag, contests the zone Ada holds, and Cleo the zone Dag holds. So the game tells its bots the crew. | 4.1 s |
| `client-core`, `SoakLimitsTest.theSoakPlaysEveryTeamModeToTheSetupsDefaultLimitOfPoints`, **new**, no requirement | The soak's copy of the limits equals the setup's default of every team mode. | fast |
| `ai`, `TeamBotsTest.inHoldTheZoneOnTheMoonCarouselABotOfEachTeamGoesToContestTheZoneTheOtherTeamHolds` | Its comment only: which bot contests is now the more cautious. It passes unchanged. | as before |

`TeamMatches.playGame` takes null for a slot's personality as a person's place: a neutral bot flies it, and the bots are told no personality for it. It has a second form that shows the world to a watcher after every step, which the new hold test uses.

**Seen failing.** The two `ai` tests were written first and run with the new rule planted back to the old one in `TeamTasks` (`contests` by slot, every `defendEvery`-th holding; no ship going after carriers): the hold test failed, "Gry contests the zone Ada holds, seed 1: [Gry, Ada, Holger, Cleo] in [södra-banan, norra-banan, norra-banan, södra-banan] ==> expected: <norra-banan> but was: <södra-banan>"; the collect test failed, "seed 1: ships of the two teams came within notice, 600 e, of each other in a minute; nearest 2440 e". The old soak has no copy of the limits for `SoakLimitsTest` to read.

**Faults planted**, each alone, the test named run, then restored:

| Fault | Where | Caught by |
|---|---|---|
| The old rule: by slot, the first of each `defendEvery` holds; no ship goes after carriers | `TeamTasks.contests`, `collectTask` | both new `ai` tests (above) |
| The game tells its bots no crew (`List.of()`) | `GameMatch` | `TeamTasksInTheGameTest`: "Bruno contests the zone Ada holds: Ada, Bruno, Cleo, Dag mostly in [södra-banan, norra-banan, norra-banan, södra-banan] ==> expected: <södra-banan> but was: <norra-banan>" |
| The soak's copy plays Håll zonen to 3 | `SoakTest.TEAM_LIMITS` | `SoakLimitsTest`: "limits by mode ==> expected: <{…, hold=60}> but was: <{…, hold=3}>" |

**Not shown by these tests.** Which two of four hold (the rank's `ceil(n / defendEvery)`), and the tie-break by aggression: no test flies four against four or two bots of the same caution; the probe's and the soak's rows show four against four only in sum. That the shares above are what they are: the tables are not a test.

## The reference sums and the slow tests

- **The reference sums** did not move: `DeterminismTest` and `MatchDeterminismTest` pass in `quick`. Neither plays a team mode.
- **`./gradlew check`** passed with this change (37 min 53 s, at load averages from 12 to 291 from other builds on the machine). In `ai`'s `slowTest`, `TeamBalanceTest` passed in 702 s. It flies the cannon-only bot (`Bots.duel`), which knows no crew and so ranks by slot; two against two the split is the same as before in Håll zonen, but in Samlarkamp the second ship of each team now goes after carriers. Its Samlarkamp rows: Månkarusellen 50.0 %, Brunnarna 48.3 %, Vågskålen 50.0 % for team 0 (`0090` recorded 50.0, 51.0 and 49.8 %, before W9); every row of the test lies within 47.4–54.0 %. The test asks for 50 ± 5 % and states no other figure, so no expected figure was changed. `BotLadderTest`, `ClassBalanceTest`, `EnemyLadderTest` and `PersonalityTest` fly duels and pass.
- **The soak** (`./gradlew soak`) passed: no problem in either part.

## What stays the customer's

- **The rule.** The least cautious bot holds, and a person counts as keeping to the task. Another rule is a change in `TeamTasks.boldRank`: the most aggressive first, a person last, or a person's bot teammate always holding. Which is right for a person is the playtest's.
- **The levels with one zone.** On Vågskålen and Fyrklövern the person's side still wins 66.2 / 53.8 % and 75.0 / 77.5 % among bots, as before, because there is no second zone to send anyone to. What tilts those levels is not traced here. Ways to look at it: choose the team order on Håll zonen as well as Strid (`0096` chose it on Strid alone), or let a holder hold its zone where its caution now sends it away to dodge, repair or refuel. Neither is built.
- **Samlarkamp's pace.** With one ship of a team of two chasing carriers, a team scores a little slower, and in one person's seating 20 of the 120 matches two against two end on the clock (14 of 40 on Månkarusellen). The limit of 20 is the customer's (`0094`, `0107`, answer 7). The other way tried (A) contested more and scored much less.
- **Samlarkamp's share on Vågskålen four against four,** 30.0 % for the person's side in one person's seating, not traced.
- **Månkarusellen one against one** in Håll zonen stays two parallel holds (`0096`): a team of one does not contest. In Samlarkamp likewise a team of one does not chase.
- **The soak's length.** It now does 1.62 times the work in its team and class part and plays 480 matches more. Fewer seeds (`-Dfysix.soak.w8seeds`) shorten it.

## What only a person can judge

Whether a bot teammate that leaves its crystals to chase the other team's carrier is help or desertion. Whether being chased across Månkarusellen with three crystals is fun or a nuisance. Whether a person notices or cares which bot of the other team holds the zone. Whether a Samlarkamp match that the clock ends short of 20 feels finished. None of this is in the numbers.

## Images

The rendered team scenes (`RenderProbe.teamProbe`, `GameRenderTest`) were rendered by `check` with this change: `game-battle.png`, `game-flag.png`, `game-collect.png`, `game-ball.png` and `game-hold.png` are byte for byte the references. `game-collect.png` is twelve seconds into Samlarkamp on Månkarusellen, before a bot goes after a carrier; `game-hold.png` is on Vågskålen, which has one zone.

## Addendum, 2026-12-11: the architecture review of the commit

`arkitekturvakt` read the commit (no Gradle run) and found no Obstacle and one Defect: `docs/arkitektur/moduler.md`'s `ai` row still gave `0096`'s rule. It now gives this note's rank, count and chase. Of its notes, done here: the paragraph on the rank now says that a bot with no crew also takes the new count and the chase; this note says the old `Bots.rival` has only test callers; `Bots.rival`'s Javadoc says `crew` must not be null and should hold the bot's own personality at its own slot, and `BotsDef.Behaviour.defendEvery`'s Javadoc and the interface table give the tie-break. Not done, left open: the setup's limits are numbers in client-core's `DuelSetup`, so the soak keeps a copy that `SoakLimitsTest` reads from `SoakTest.java` by path, a read across modules that no build rule records (`SetupFitTest` and `ScreenWalkFitTest` read `tools/playtest` the same way). Moving the limits into a data file under `assets/` would remove the copy; that changes the game's data and was not done here.
