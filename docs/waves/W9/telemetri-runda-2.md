# Telemetry analyst's report, W9 gate, round 2

Date: 2026-12-11. Reviewed: branch `w9` at `f6f41214`, whose code is that of merge `853f5bf4` (worktree `fysix2-w9`). Written by the review agent `telemetrianalytiker`, in English at the customer's request. I changed no code, test, requirement or data file in the repository, and committed nothing. This report is the only file I wrote in the repository. One side effect: `./gradlew perf --rerun-tasks` rewrote `build/perf/` and rebuilt the worktree's `build/` outputs from unchanged sources. My probes ran outside the repository (section 10).

Data:
- The soak run on this code, `./gradlew soak --rerun`, which finished at 15:38 today. Its output is in `build/soak/`: `rapport.md`, `matcher.jsonl` (1,000 bot duels) and `matcher-w8.jsonl` (1,680 team matches and 1,920 class duels). I recounted both files. I did not run the soak again.
- `build/perf/`, which I reran at 16:07 (section 2.4).
- The builder's probe output for `0109`, in the session's scratchpad (`bots/out/`, `b-*` before and `a-*` / `vB-*` after). I recounted those files against `0109`'s tables.
- My round 1 report, `docs/waves/W9/telemetri.md`, for the earlier figures. Round 1's soak files are no longer on the disk.

Labels: **Obstacle** (the gate must not pass), **Defect** (to be fixed in the wave, or accepted by the customer), **Note**. **Checked** means I ran or recounted it. **Read** means it is in the code or a document. **Assumed** means neither.

**Outcome: 0 Obstacles, 1 Defect, 7 Notes.**

**The numbers do not show whether the game is fun.** They show how the game's named bots play each other and how the test's bots play duels: how long matches last, how ships die, who wins, and how near the teams come. They cannot show whether a bot teammate who leaves its crystals to chase a carrier is help or desertion. They cannot show whether a three-minute brawl in Vågskålen's zone that ends 6–4 feels like Håll zonen, or whether a person notices which bot holds. That is for the human check (section 8).

## Summary

- **The soak is clean.** There were 0 problems in 4,600 matches: no stuck or broken state, no ship inside a wall, and every match ended by its limit (checked).
- **The builder's figures in `0109` hold (checked).**
  - Every Håll zonen and Samlarkamp figure in `0109`'s tables matches the soak's rows or the builder's probe files.
  - The exceptions are four small differences that the heap fix made after `0109` was written (N2).
- **What `0108` asked is built, and the soak shows it (checked).**
  - The soak now plays at the game's limits.
  - On Månkarusellen, Håll zonen two against two is even: the person's side wins 50.0 % over 120 matches, against 70.0 % before.
  - Samlarkamp has contact on every level. On Månkarusellen two against two, the nearest approach went from 2,444 e to 19 e.
  - But the chase seldom takes a crystal: 1.4–2.2 dropped a match two against two, against about 38 taken (N3).
- **The heap fix moved Boll and nothing else of weight (checked, N1).**
  - I replayed the 720 Strid, Erövra flaggan and Boll matches on the simulation from before the fix.
  - Strid: 0 of 240 matches changed. Erövra flaggan: 8 of 240 changed, in their deaths only, with the same winners, scores and lengths. Boll: 169 of 240 changed, and 82 of them have another winner.
  - Boll's totals stay within noise. Rammed deaths in Boll went from 211 to 260.
  - The duels and the class duels are unchanged byte for byte.
- **Defect D1: the lean in Håll zonen comes from the team order, not from who holds (checked).**
  - With one person and bots, the person's side wins 61.7–74.2 % on the one-zone levels two against two, and 65.8–67.1 % four against four on Fyrklövern and Månkarusellen. That is over 120 matches a row.
  - With the same seats but the team order's halves swapped, the person's side wins 38.3–56.7 %. The lean follows the bots that the team order gives the person.
  - This is what `0109` left untraced. It is the customer's choice to accept it or to change the order.
- **Samlarkamp, Vågskålen, four against four: the 30 % is mostly the seeds (checked, N4).** Over 120 matches it is 45.8 %, and over seeds 21–60 it is 53.8 %.
- **The start side in Håll zonen (checked, N5).**
  - Fyrklövern leans toward team 0: 57.1 % over 560 matches.
  - Månkarusellen leans toward team 1: team 0 wins 44.3 %.
  - Both are just outside 50 ± 5 %, and I did not trace the cause. The plan's proof, `TeamBalanceTest`, plays first to 3 for two minutes with the cannon-only bot, so it cannot see this.

## 1. How I checked

| What | How |
|---|---|
| The soak at `853f5bf4` (recounted) | Both JSONL files, with scripts. Rows by seating, level, mode and size; deaths by cause and mode; team-0 and first-place shares; seed pairs; `shasum` of the duel file and of the class-duel lines. |
| `0109`'s figures (recounted) | Its tables against the soak's rows and against the builder's probe files (`b-*` for before, `a-hold-*` and `vB-collect-*` for after). The probe files were matched to the soak match by match: winner, scores and steps. |
| What the heap fix moved (checked, replay) | I compiled `git archive 134a7b2d sim/src/main` (the simulation before the heap merge; between `134a7b2d` and `853f5bf4` only `sim`'s main code changed, besides docs, tests and the replay sample) with JDK 21. I ran the soak's 720 Strid, Erövra flaggan and Boll matches on it through a probe that calls `TeamMatches.playGame` with the soak's seating. **Validated:** on the current build, the probe reproduces the soak's rows (8 of 8 Boll matches, and 480 of 480 Håll zonen and Samlarkamp matches in one person's seating, seeds 1–20). On the old build, it reproduces the builder's pre-fix results for the three Samlarkamp matches that the fix moved. |
| How the ball turns (checked, probe) | Boll two against two on Dubbelstjärnan, Fyrklövern and Brunnarna, seeds 1–5, both orders, on both builds. The ball's spin and speed every step. |
| The leans (checked, probe) | Håll zonen and Samlarkamp on every level and size, in one person's seating, seeds 1–60 (120 matches a row): first the game's seating, then the same with the team order's halves swapped between the teams (section 5). Per ship, I logged time in play, time in a zone and deaths. I also played Håll zonen on a copy of Fyrklövern turned 90°. |
| What changed since round 1 (read) | `git log f37d628..f6f41214` (15 commits). `0108`, `0109`, and `0104`'s addendum "a heap at rest stops turning". The diff of `LooseCollisions.java` and `Waves.java` (the latter is a comment only), `SoakTest`'s team part, `TeamMatches.playGame`, `TeamPlay.hold`, `DuelSetup`'s limits and minutes, `TeamBalanceTest`'s scope, and `personalities.json`. |

The probes ran at `nice 10` on 3–4 threads, while the machine's load average was 20–125, from other work and from the probes themselves.

## 2. Key figures

### 2.1 The duels (1,000 matches, the test's cannon-only bot)

| Measure | Round 1 (`f37d628`) | Now | Limit | Assessment |
|---|---|---|---|---|
| Matches / problems | 1,000 / 0 | 1,000 / 0 | 0 problems | Holds |
| `matcher.jsonl` | – | `shasum` 62ee187a…, the same as `0109`'s after | – | **Unchanged** by `0109` and by the heap fix (checked) |
| Decided / drawn / at the limit | 887 / 113 / 321 | 887 / 113 / 321 | – | As round 1 |
| Deaths: shot / rammed / wall / body / wave | 6,013 / 205 / 69 / 19 / 14 | the same | – | Wall or body is 1.4 % |
| Wins by start place, 2 players | 149 / 181 | 149 / 181 | 50 ± 5 % on mirrored levels | Cannot be judged, as in round 1: the schedule seats the harder bot unevenly |
| Harder beats easier | 112–2, 110–0, 101–5 | the same | more than half | Holds |
| Top speed, shots per hit, slings, idle ships | round 1, 2.1 | unchanged (same file) | cap 1,500 e/s | Hold |

### 2.2 The class duels (1,920)

The class-duel lines have `shasum` 70ee3995…, the same as round 1 (checked). The table in `rapport.md` is therefore round 1's: Dag, the neutral bot, lies at 42.5–57.5 % on every pair, as the customer decided (`0107`, answer 5).

### 2.3 The team matches (1,680, the game's named bots, at the setup's limits)

| Measure | Round 1 (1,200, first to 3) | Now | Limit | Assessment |
|---|---|---|---|---|
| Matches / problems | 1,200 / 0 | 1,680 / 0 | 0 | Holds |
| Limits played | all first to 3 | Strid, flag and Boll 3; Samlarkamp 20; Håll zonen 60; 180 s | the setup's defaults | **Holds.** `DuelSetup.GOALS` / `DEFAULT_GOAL` give 3, 3, 20, 3, 60, and `MINUTES[1]` is 3 minutes (read) |
| Team 0's share, a draw half | 48.5 % | 48.8 % (soak seating 47.8 %) | 50 ± 5 % on mirrored levels | Holds overall. Håll zonen on Fyrklövern and Månkarusellen lies just outside (N5) |
| Seed pairs won by one team in both orders | 41 : 55 | 119 : 129 (p = 0.57) | – | No team advantage overall |
| Seed pairs won by the first place's side in both orders | – | Håll zonen 57 : 22 (soak seating) and 52 : 14 (person), p ≤ 0.0001. Other modes 14 : 7, 39 : 40, 38 : 25, 31 : 40, 19 : 14 (all p > 0.1) | – | Only Håll zonen leans by side; the cause is the team order (D1) |
| Matches with no point and no death | 0 | 0 | – | No lock |
| Deaths: shot / rammed / wave / object / body / wall | 6,293 / 492 / 81 / 193 / 103 / 20 = 7,182 | 13,414 / 1,020 / 235 / 204 / 157 / 19 = **15,049** | – | More play. `0109` says 14,992; the heap fix accounts for the +57 exactly (N2) |
| Wall or body, share of deaths | 1.7 % | 1.2 % (Strid 1.3, flag 1.3, Boll 2.4, hold 0.7, Samlarkamp 0.3) | – | Crashes stay rare |
| Erövra flaggan 4 v 4 with no capture | 37 (16 / 13 / 8) | 37 (16 / 13 / 8) | – | Unchanged |
| Drawn: flag / Boll | 89 / 126 of 240 | 89 / 128 | – | Boll moved by the heap fix (N1) |
| Boll 4 v 4 with no goal | 71 of 120 | 70 | – | – |
| Håll zonen reaching 60 | – | Månkarusellen 160 of 160, mean 76–88 s; Fyrklövern 80 of 160; **Vågskålen 0 of 160** | – | Vågskålen four against four scores 8.9–11.4 points a match (N6) |
| Samlarkamp reaching 20 | – | 26–40 of 40 a row. Månkarusellen two against two: 13 and 14 of 40 end on the clock, at 16–19 points to the leader | – | A slower race, not a stall (N3) |
| Longest spell without a point, Samlarkamp | – | at most 40 s | – | No dead spells |
| Ship-steps, team / all W8 part | 79.9 / 138.7 M | 165.3 / 224.1 M | – | As `0109` (checked) |
| Soak time | – | 29 min 42 s in all, the W8 part 1,136 s on 4 threads | 90 min bound | `0109` measured 21 min 47 s and 651 s at a different load |

### 2.4 Performance (`./gradlew perf --rerun-tasks`, 16:07, load average 19–27)

| Measure | Round 1 (11:04) | Now | Limit |
|---|---|---|---|
| Step at FX_R19.02's load (196 loose objects) | 1.290 ms | 1.405 ms | 4.0 ms |
| The same, with eight live waves | 1.370 ms | 1.496 ms | (not a requirement) |
| 20,000 particles, a frame | 1.161 ms | 1.151 ms | 4.0 ms |
| Memory per object and step | 0.17 bytes | −0.22 bytes | 1 byte |

All are within their limits. Both runs were under other work's load, so the 0.1 ms difference in step time does not measure the heap fix's per-object drift. It does show that the fix leaves a wide margin.

## 3. The builder's figures in `0109`, checked

| `0109` says | The soak or the probe files say | Verdict |
|---|---|---|
| Håll zonen, one person's seating: the person's side, deaths, wall or body, length and nearest, on all six rows, before and after | The same, to the figure (before from `b-hold-game`, after from the soak's "person" rows) | Holds |
| The soak's seating, Håll zonen: Månkarusellen 57.5 → 65.0 / 82.5 → 62.5 %; Vågskålen 57.5 / 75.0; Fyrklövern 52.5 / 77.5 | The same | Holds |
| Samlarkamp, one person's seating: all columns on all six rows | The same, except Vågskålen 4 v 4: **39** at 20, not 40, and 35.5 points, not 36 | The heap fix moved one match (N2) |
| "Enemy within 600 e" (probe only): 0.34, 0.45, 0.24, 0.43, 0.41, 0.53; variant A: 6, 3, 22 matches at 20 | The same in `vB-collect-game` and `a-collect-game` | Holds |
| The soak's seating, Samlarkamp, Månkarusellen 2 v 2: nearest 21 e, 2.5 deaths, 27 at 20, median 172 s; first place's side 47.5–70.0 % | The same | Holds |
| Mean lengths of the soak's seating: Samlarkamp Brunnarna 153 / 119 s | 153 / **118** s | Heap fix (N2) |
| Samlarkamp wall or body: 5 of 1,563 | 5 of **1,562** | Heap fix (N2) |
| Team deaths 14,992, wall or body 1.1 % | 15,049, 1.2 % | Heap fix: Boll +55, flag +3, Samlarkamp −1 (checked, N2) |
| Duels and class duels byte for byte the same | The same `shasum`s | Holds, also after the heap fix |
| "Probe on the after code gave the same winner, scores and length in 960 of 960" | `a-hold-*` 480 of 480, `vB-collect-*` 477 of 480 against today's soak. The 3 that differ are the heap fix's: on the pre-fix build my probe gives the builder's values | Holds for the code it was measured on |

**Verdict on 0109's figures: correct for the commit they were measured on (`134a7b2d`).** They are four small differences away from the current soak, all made by the heap fix.

## 4. What `0108` asked, and what the bots now do

1. **"Choose by personality which bot holds the zone"**: built (read: `TeamTasks.boldRank`, `contests`). The new tests show it two against two (read in `0109`). No test flies four against four, as `0109` says.
   - **Checked:** on Månkarusellen, the only level with two zones, two against two, the person's side is 50.0 % over 120 matches (57.5 % in the soak's 40). Before, it was 70.0 %. So it works where it can.
   - **But:** four against four on Månkarusellen, the person's side is still 65.8 % over 120 matches (seed pairs 28 : 9, p = 0.003). On the one-zone levels nothing changed. Of the five rows where the builder's probe measured 62.5–77.5 % before, only Månkarusellen two against two is now even; the other four are 61.7–74.2 % over 120 matches (D1).
2. **"Bots that contest crystals in Samlarkamp"**: built as a chase of the other team's carriers (read).
   - **Checked:** the teams now meet on every row. The nearest approach is 13–23 e, and deaths rose (Månkarusellen 2 v 2: 0.1 → 1.8 a match in one person's seating, 2.5 in the soak's). The "race without contact" is gone.
   - **Also checked:** the chase seldom takes a crystal. Two against two, a match has 37.9–39.4 crystals taken and 1.4–2.2 dropped. Four against four, it has 40.5–42.7 taken and 3.7–5.4 dropped. The contact costs a team of two one of its two collectors, so the race is slower (N3).
3. **"The soak at the game's limits"**: built.
   - **Checked:** the soak's limits equal `DuelSetup`'s defaults. The matches last 180 s, the setup's default length. The soak now sees the zone contest: Månkarusellen's Håll zonen lasts 76–88 s on average, where at first to 3 it ended in 10 s.
   - `SoakLimitsTest` guards the copy (read).

**Round 1's D1 is settled.** The customer was asked (`0108`), and the soak now plays the team modes as the game seats and limits them. I agree with the requirements review (`krav-runda-2.md`, N4): the answer settled the first part, and the work in `0109` settled the second.

## 5. The leans, traced

### 5.1 Håll zonen: the person's side follows the team order (D1)

**Read:** in one person's seating, the free places take the team order `Gry, Frej, Holger, Ada, Bruno, Dag, Esme, Cleo` (`personalities.json`), and the teams alternate by place. So the person always gets Frej (two against two), or Frej, Ada and Dag (four against four). The other team always gets Gry and Holger, or Gry, Holger, Bruno and Esme.

**Probe (checked):** I kept the person's place and swapped the halves of the team order between the teams: the person with Gry (and Holger, Bruno), the other team with Frej (and Ada, Dag, Esme). That gives 120 matches a row, seeds 1–60, both orders.

| Level, ships | Person's side, game's seating | Person's side, halves swapped | Seed pairs, game's seating |
|---|---|---|---|
| Fyrklövern, 2 v 2 | **74.2 %** | 49.2 % | 35 : 6 (p < 0.0001) |
| Fyrklövern, 4 v 4 | **67.1 %** | 38.3 % | 31 : 10 (p = 0.001) |
| Vågskålen, 2 v 2 | **61.7 %** | 52.9 % | 23 : 8 (p = 0.01) |
| Vågskålen, 4 v 4 | 54.6 % | 44.2 % | 12 : 8 (p = 0.5) |
| Månkarusellen, 2 v 2 | 50.0 % | 56.7 % | 18 : 18 |
| Månkarusellen, 4 v 4 | **65.8 %** | 46.7 % | 28 : 9 (p = 0.003) |

- **Moving the bots moves the lean.** Wherever the game's seating leans, swapping the halves takes the person's side down 9–29 points. The person's place, and the neutral bot that flies it, are the same in both.
- **It is a team property.** On Fyrklövern, four against four, every ship of Frej's team spends 0.46–0.50 of its time in play in the zone and dies 2.2–2.8 times a match. Every ship of the other team spends 0.35–0.42 of its time there and dies 3.8–4.3 times. These hold in both makeups. Esme and the neutral bot change sides of that line when they change teams.
- **Which trait (checked, the soak's own seating, four against four on the one-zone levels).** There the first place's bot turns with the seed, so the teams' makeup varies.
  - The team with the lower mean caution wins 83–100 % when the gap is 0.22–0.28.
  - It wins 0–50 % when the gap is under 0.05, even with 0.23 more aggression.
  - So caution, not aggression, predicts the winner in a brawl at one zone. Two against two the pattern is less clear, with 4–8 matches a group.
- **The soak's 40-match rows overstated it on one row.** Fyrklövern 4 v 4 is 77.5 % on seeds 1–20 but 61.9 % on seeds 21–60.

`0109` suggests choosing the team order for Håll zonen as it was chosen for Strid. These numbers support that suggestion: the order decides the lean, not the seat.

### 5.2 Samlarkamp, Vågskålen, four against four: 30 % is the seeds (N4)

- **Checked:** over 120 matches it is 45.8 % (30.0 % on seeds 1–20, 53.8 % on seeds 21–60; seed pairs 11 : 16, p = 0.44). It is not a lean.
- With the halves swapped it is 60.0 % (23 : 11, p = 0.06). If anything, Samlarkamp leans slightly the other way from Håll zonen.
- **A row the soak did not flag:** Vågskålen two against two, the person's side wins 35.8 % (13 : 30, p = 0.01), and 40.8 % with the halves swapped. Pooled, the side with the neutral bot loses about 62 % there in both makeups. In the game a person flies that place, so this says something about the neutral bot as a collector on that level, not about a person. Not traced.

### 5.3 Samlarkamp is slower (N3)

- **Checked:** on Månkarusellen two against two, 40 of 120 matches end on the clock in my probe, and 13–14 of 40 in the soak. Those that end on the clock stop at 16–19 points to the leader, so they are short of time, not stuck.
- Both teams together score 12.6–12.7 points a minute, against about 15.3 before `0109` (a median of 39 points in a median of 153 s, the builder's probe).
- Read (`0109`): a team of two now has one collector while the other team has a carrier in play. The match has 1.5–1.7 drops out of about 38 crystals taken (checked); the soak does not say who made them drop.

### 5.4 The start side in Håll zonen (N5)

| Level | Team 0's share | Matches | Seed pairs team 0 : team 1 |
|---|---|---|---|
| Fyrklövern | 57.1 % (±2.1) | 560 (the soak's seating, 80; the probe, 480) | 67 : 27 (p < 0.0001) |
| Månkarusellen | 44.3 % (±2.1) | 560 | 42 : 74 (p = 0.004) |
| Vågskålen | 53.2 % (±2.1) | 560 | 67 : 46 (p = 0.06) |
| Fyrklövern turned 90° (a scratch copy) | 53.4 % (±2.3) | 480 | 46 : 30 (p = 0.09) |

- **Read:** all three levels are point-symmetric: spawns, headings, bodies, zones, and Månkarusellen's moons at phases 45° and 225°. The holding rule (`TeamPlay.hold`) treats the teams alike.
- **Checked:** the probe and the soak swap the teams' places by order, so slot order favours neither team.
- **Not traced.** On a copy of Fyrklövern turned 90°, team 1 no longer starts facing 180°, which is the wrap of the angle. There the lean is 53.4 %, but the difference from 57.0 % is within the noise. So the turn neither rules a heading effect in nor rules it out.
- `TeamBalanceTest`, the plan's proof of 50 ± 5 % a team, plays two minutes, first to 3, with the cannon-only bot (read). At those limits, Håll zonen on Månkarusellen ends in seconds.

## 6. What the heap fix moved

| Part | Matches changed (steps, winner, scores or deaths) | Winner changed | Totals |
|---|---|---|---|
| Duels | 0 of 1,000 (same `shasum`) | 0 | Unchanged |
| Class duels | 0 of 1,920 (same `shasum`) | 0 | Unchanged |
| Strid | 0 of 240 | 0 | Unchanged |
| Erövra flaggan | 8 of 240, in their deaths only (Brunnarna 4 v 4: 7, Vågskålen 2 v 2: 1) | 0 | Scores, draws and shares unchanged; deaths 2,081 → 2,084 |
| **Boll** | **169 of 240** (Dubbelstjärnan 71 of 80, Fyrklövern 72 of 80, Brunnarna 26 of 80) | **82** | Goals 194 → 217; draws 126 → 128; first place's side 50.0 → 53.3 %; team 0 49.2 → 48.8 % |
| Håll zonen | 0 of 480 | 0 | Unchanged |
| Samlarkamp | 3 of 480 | 0 | One match ends on the clock instead of at 20 |

Boll's deaths before → after:

| Cause | Before | After |
|---|---|---|
| Shot | 2,881 | 2,856 |
| Rammed | 211 | 260 |
| Wave | 31 | 46 |
| **Object (the ball)** | **187** | **195** |
| Body | 63 | 72 |
| Wall | 11 | 10 |

- **Why Boll.** The rule stops the spin of any loose object that touched something in the step and whose smoothed drift is under 1 e/s (read: `LooseCollisions.settle`). A ship's touch counts.
  - By my reading of the code (not tested by me), a ball lying still that a ship strikes still has a drift near 0 at the end of the step of the hit. So the spin that the hit's friction gave it is taken away in that step.
  - Once one step differs, a Boll match diverges, because the ball and eight ships make a chaotic system.
- **How the ball turns, before and after (checked, probe, 30 matches each build).**
  - The ball turns (faster than 0.05 rad/s) 69–77 % of the time with both builds.
  - It is under 1 e/s 13–19 % of the time. When it is that slow, it turns 0.1–0.2 % of the time with both builds.
  - Its mean spin is 1.47–1.86 rad/s before and 1.50–1.84 after.
  - **So the ball turns as much as before. The fix changed which matches happen, not how the ball behaves on average.**
- **Totals.** Goals (+23), deaths by the ball (+8, about 4 %), body (+9) and wall (−1) lie within the noise of 240 chaotic matches. Rammed deaths (+49, +23 %) and wave deaths (+15) are about two standard errors. I would not read a cause into them without a second sample.

## 7. Defects and Notes

### D1. Håll zonen leans to the person's side because of the team order, on rows the customer's choice could not reach

- **What (checked, section 5.1).** In the game's one-person seating, the person's side wins:
  - 74.2 % on Fyrklövern and 61.7 % on Vågskålen two against two;
  - 67.1 % on Fyrklövern and 65.8 % on Månkarusellen four against four.

  That is over 120 matches a row. With the halves of the team order swapped, the same four rows are 38.3–52.9 %.
- **Where.** `assets/data/personalities.json`, `teamOrder`, as `DuelSetup` seats one person (`0096` part 2; read). The bots' choice of holder (`TeamTasks.boldRank`) cannot act on Vågskålen or Fyrklövern, which have one zone (`0109`).
- **Why it matters.** The customer chose proposal 1 (`0108`) against a person's side of 66–78 % among bots. After it, four of the six rows still lean, all four over 60 %. A person playing Håll zonen with the default seating gets the bolder half of the bots as teammates. `0109` lists the lean as the customer's and says its cause is not traced. This traces it.
- **Severity: Defect.** It is for the customer to accept, or to have the team order for Håll zonen chosen as it was for Strid (`0109`'s own suggestion). The probe above shows the effect of one such swap. No target was set (`0108`), so this is a choice, not a failure.

### N1. The heap fix moved 169 of the soak's 240 Boll matches, and nothing in the duels

- **Checked:** section 6.
- **Read:** `0104`'s addendum reports the reference sums and says "no course moved" for its scripts. It does not mention the soak.
- **Assessment:** the totals are within noise, and the ball turns as much as before. Future gates should know that the soak's Boll rows changed at `853f5bf4`.
- **For the flight-lab judge (read, not tested).** `0104`'s addendum says a stone at rest that is struck "starts to turn a few steps late". By my reading, a strike that touches for only one step gives such a stone no spin at all, because the stone's drift is still under 1 e/s when that step ends. I did not build a scene to show it.

### N2. `0109`'s after figures predate the heap fix by four small differences

- **Checked:** section 3. Vågskålen 4 v 4 Samlarkamp is 39 at 20, not 40. Brunnarna 4 v 4 Samlarkamp has a mean length of 118 s, not 119 s. Samlarkamp wall or body is 5 of 1,562, not 5 of 1,563. Team deaths are 15,049, not 14,992.
- **Assessment:** each is explained match by match. `0109` is correct for `134a7b2d`. A reader comparing it to `build/soak/` should know why the figures differ.

### N3. Samlarkamp has contact now, but the contest seldom changes who scores

- **Checked:** section 5.3 and section 4, point 2. With two against two, a match has 1.4–2.2 dropped crystals against about 38 taken.
  - Månkarusellen ends on the clock in about a third of its matches, 1–4 points short of 20.
  - Both teams score about 12.7 points a minute, against about 15.3 before.
- **Assessment:** this is what `0109` chose (variant B) and reported. It is noted because the customer asked for "bots that contest crystals". The bots now chase, but they seldom take. Whether that reads as contest or as nuisance is for a person (question 2).

### N4. Samlarkamp, Vågskålen: the 30 % was the seeds, and two against two leans the other way

- **Checked:** section 5.2. Four against four is 45.8 % over 120 matches.
- **Also checked:** two against two, the side with the neutral bot wins 35.8–40.8 % in both makeups.
- **Not traced.**

### N5. The start side in Håll zonen: Fyrklövern 57 % for team 0, Månkarusellen 44 %

- **Checked:** section 5.4. Both are just outside 50 ± 5 % on point-symmetric levels, by about one standard error, with the game's bots at the game's limits.
- **Assessment.**
  - The soak's 40-match rows cannot show this. Its overall team-0 share, 48.8 %, hides it.
  - The proof of 50 ± 5 % (`TeamBalanceTest`, first to 3 for two minutes with the cannon-only bot) does not measure these conditions. This is for `kravrevisor` to weigh against FX_R09.01.09.
  - A slow test with the game's bots at 60 points, or a bot review of the approach to the zone, could settle it.

### N6. Håll zonen on Vågskålen never reaches 60, and four against four hardly scores

- **Checked (soak rows).** Vågskålen reaches 60 in 0 of 160 matches.
  - Two against two scores 41.5–44 points a match.
  - Four against four scores 8.9–11.4 points in three minutes, with 23.5–25.7 deaths. Its first point comes at 40–45 s, and the longest spell without a point is 66–70 s (the report's row figures).
  - The zone is shared most of the time: ships are in a zone 0.61–0.63 of their time.
- **Assessment:** it is not a lock, since every match has deaths and points. But a person may find a match that ends 6–4 on the clock a stalemate (question 3).

### N7. Round 1's other findings

| Round 1 | Now |
|---|---|
| D1: W8's three proposals never asked; the soak blind to the team modes | **Settled** (`0108`, `0109`; section 4) |
| N1: the wave shadow moved 2 duels | Stands. The duel file is unchanged since |
| N2: the team part moved; cause not isolated | Superseded. The team part is a new soak at new limits. The heap fix's share is now isolated (section 6); the wave shadow's share from round 1 stays unisolated, and no longer matters to the gate |
| N3: the soak does not cover Flykten, Belägringen's moon, the ghost, the slowdown or spin | Stands. The soak still logs no spin; my ball probe is outside the repository |
| N4: Flykten's window | Not rechecked. No mission data changed since (read: the heap merge's only change to `Mission.java` resets a drift) |
| N5: a test bot waits at its start point for up to 29 s | Stands (the same duel file) |
| N6: the clock decides much of the play | Stands for Boll (128 of 240 drawn) and Erövra flaggan (89). It now also holds for Håll zonen on Vågskålen (N6 here) |
| N7: no unbounded growth, no lost objects | Stands: 0 problems in 4,600 matches. The duels' top speed is unchanged. Object counts are still not logged |

## 8. Questions for the playtest

1. **Håll zonen on Fyrklövern, one person with bots, first to 60.** Among bots your side wins 74 % two against two. With the other half of the bots as teammates, it would be about 50 %. Was it too easy? Did your teammates feel stronger than the other team?
2. **Samlarkamp on Månkarusellen, two against two.** Your bot teammate now leaves its crystals to chase the other team's carrier, and a third of the matches end on the clock just short of 20. Does the chase feel like help or like desertion? Does a match that ends 19–17 on the clock feel finished?
3. **Håll zonen on Vågskålen, four against four.** Among bots, nobody holds the zone long: about 10 points in three minutes, and about 24 deaths. Does it feel like a fight for the zone, or like a stalemate?
4. **Boll.** Since the heap fix, by my reading of the code, a ball lying still that you strike briefly gets no spin from that touch. Among bots it changed which matches happen, not how often the ball turns. Does the ball move as you expect when you strike it from rest?
5. **Which side you start on, in Håll zonen on Fyrklövern and Månkarusellen.** Among bots the start side wins 57 % and 44 % there. Did either start feel worse?

## 9. What the data cannot tell

- **Whether any of it is fun:** the chase in Samlarkamp, a brawl at one zone, a ball that rolls.
- **A person's play.** Every number is bots against bots. The "person's side" is a neutral bot in a person's place. In the game a person flies it, and its teammates and opponents are bots.
- **Why caution loses the brawl at one zone.** Caution raises the shares at which a bot dodges, repairs and refuels (read), so a cautious bot plausibly leaves the zone more (assumed). My zone-time figures show the team effect but do not split it by why a ship left.
- **What tilts Fyrklövern and Månkarusellen by start side** (N5).
- **What the soak does not log:** spin, object counts, drops by whom, and per-ship time in a zone. My probes logged some of these outside the repository.

## 10. Programs and data

All are in the session's scratchpad, `/private/tmp/claude-501/s/484867457600/scratchpad/tel9b/`, outside the repository. A restart may remove them. I deleted the copied class files and jars (`lib/`, `pre/`, `probecls*/`) when done.

- `src/net/force2dev/fysix2/ai/ProbeTel9b.java`: team matches through `TeamMatches.playGame`, in the seatings `soak`, `person` and `swap`, with time in zone and deaths per ship. `BallProbe.java`: the ball's spin and speed in Boll.
- `run*.sh`: the runs. `fyrklovern-rot90.json`: the turned copy of the level.
- `hold.jsonl`, `collect.jsonl` (2,880 matches), `pre720.jsonl` (720 matches on the pre-fix simulation), `rot.jsonl` (480), `ball-*.jsonl` (60).
- `cmp.py`, `rows.py`, `agg.py`, `comp.py`, `ana.py`, `heap.py`: the analyses.

## 11. Verdict

**Telemetry finds no Obstacle at W9's gate.** `0109`'s figures hold, the three proposals do what `0108` asked where they can, and the heap fix moved only Boll, within noise. D1 (the Håll zonen lean, now traced to the team order) is for the customer to accept or change.
