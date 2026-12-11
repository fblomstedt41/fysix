# Telemetry analyst's report, W9 gate, round 1

Date: 2026-12-11. Reviewed commit: `f37d628` (branch `w9`, worktree `fysix2-w9`). Written by the review agent `telemetrianalytiker`, in English at the customer's request. I changed no code, test, requirement or data file in the repository and committed nothing. This report is the only file I wrote in the repository. My probes ran outside it, in the session's scratchpad (section 9). When I read the worktree, it also had an uncommitted change to `client-core/.../GameViewTest.java` and other reviewers' reports. Neither was mine.

Data:
- The gate's soak at `f37d628` (10:49–11:04 today), `build/soak/`: `rapport.md`, `matcher.jsonl` (1,000 bot duels) and `matcher-w8.jsonl` (1,200 team matches and 1,920 class duels). I recounted both files and did not run the soak again.
- `build/perf/` from the same run.
- `client-core/build/chaos/uppdrag.md`, written 10:49 today in the worktree. I assume it was written at `f37d628`; I did not check that.
- For comparison: W8's gate (`docs/waves/W8/grindrapport.md`, Suites) and W8's telemetry reports, mainly `telemetri-runda-3.md`. W8's soak files are no longer on the disk. W8's numbers below come from those reports.

Labels: **Obstacle** (the gate must not pass), **Defect** (to be fixed in the wave, or accepted by the customer), **Note**. **Checked** means I ran or recounted it. **Read** means it is in the code or a document. **Assumed** means neither.

**Outcome: 0 Obstacles, 1 Defect, 7 Notes.**

**The numbers do not show whether the game is fun.** They show how the test's bots and the game's named bots play each other: how long matches last, how ships die, who wins, and how fast ships fly. They cannot show whether a rolling ball, a blast that a wall shades, Flykten's chase or the slowdown at a huge explosion feels good to a person. That is for the human check (section 7).

## Summary

- **The soak is clean.** There were 0 problems in 4,120 matches: no stuck or broken state, no ship inside a wall, and every match ended by its limit (checked).
- **The duels moved for the first time since W6, and the W9 wave shadow explains all of it (checked).**
  - The soak gives 887 decided and 113 drawn, against 888 and 112 in W6–W8. Deaths are 6,320, against 6,316.
  - I replayed all 1,000 duels at `f37d628` and matched the soak row for row. I then replayed them with the same code but `wave.shadowShare` set from 0.4 to 1 (the shadow off) in a copy of the data. That run gives W8's headline exactly: 888 / 112 / 321, and deaths 6,009 shot, 207 rammed, 67 wall, 19 body and 14 wave.
  - Only 2 of 1,000 matches differ, both four-player matches on Bastionerna under Klassisk (N1).
- **The team part moved too.** Deaths went from 7,263 to 7,182, and deaths by an object went from 170 to 193 (187 of them in Boll). Matches in Erövra flaggan with 4 against 4 and no capture went from 42 to 37, all of that on Brunnarna. The class-duel lines changed as well.
  - I could not isolate the cause. Read: the turning objects and the wave shadow are the only W9 changes that can reach these matches, because `ai` and `SoakTest` are unchanged since `aa0eaa5`. My attempt to replay the team part with each switched off was declined by the permission system, in line with the lead's "no fresh soak" (N2).
  - Håll zonen's rows are unchanged from W8 round 3: the same mean lengths and the same place-0 shares.
- **Key figures are within their limits, where a limit exists** (section 2). Team-0 share is 48.5 %. Wall or body deaths are 1.4 % of duel deaths and 1.7 % of team deaths. Top speed is 1,291 e/s against the cap of 1,500. A harder duel bot beats an easier one 112–2, 110–0 and 101–5. Step time is 1.290 ms against 4 ms.
- **Defect D1: W8's three telemetry proposals were never put to the customer.** They are the seat that holds the zone in Håll zonen, bots that contest crystals in Samlarkamp, and a soak at the game's limits. W8's gate left them "for the customer to choose before or in W9". `0107` did not ask them, and W9 did not build them. The soak still plays every team mode at first to 3 (`SoakTest.java:314`).
- **The soak does not see what W9 added to play** (N3). It does not cover Flykten, Belägringen's moon, the ghost, the slowdown, or how often objects turn.

## 1. How I checked

| What | How |
|---|---|
| The soak at `f37d628` (recounted) | Both JSONL files, with scripts. Deaths by cause and mode, the team sides and seed pairs, the place-0 group, matches with no point and no death, class duels by personality, and `shasum` of each part. |
| The missing duel measures (checked, probe) | `DuelProbe9`, outside the repository, follows `SoakTest`'s duel loop line for line on classes compiled with JDK 21 from `git archive f37d628`. It logs the first hit and first death, shots fired after the first second, hits on another ship, each ship's top speed and time over 450 and 900 e/s, sling bonuses, the longest spell without damage, and each ship's longest spell nearly still (under 2 e/s). **Validated:** all 1,000 rows equal the soak's in steps, winner, shot-down and rammed counts, and the headline is the soak's. |
| What moved the duels (checked) | The same probe with `wave.shadowShare` = 1 in a scratch copy of `assets`. |
| One idle ship (checked) | `Trace9`: match 265, slot 2, its position, speed and input every half second while it was slow. |
| What changed in W9 (read) | `git log main..w9` (97 commits), and `git diff --stat main w9` over `sim`, `ai`, `format`, `session` and `assets`. `ai` changed only `MatchDeterminismTest`, and `SoakTest` is identical. Read in full: the diff of `Waves.java` (the shadow), `Mover.java` (turning), `Combat.java` and `World.java`, plus the tuning and level diffs. I also read `Slowdown.java` and `GameView.size`. |
| Earlier figures (read) | `docs/waves/W8/grindrapport.md`, `telemetri.md`, `telemetri-runda-3.md`, `docs/adr/0093`, `0104`, `0107`, and W7's `telemetri.md` for slings, shots per hit and top speed. |

The probe runs used 2 threads at `nice 15`, while the machine's load average was 25–60 from the other reviewers. They took 465 s and 353 s.

## 2. Key figures

### 2.1 The duels (1,000 matches, the test's cannon-only bot, fighters)

| Measure | W8 gate | W9 (`f37d628`) | Limit | Assessment |
|---|---|---|---|---|
| Matches / problems | 1,000 / 0 | 1,000 / 0 | 0 problems | Holds |
| Decided / drawn / at the 180 s limit | 888 / 112 / 321 | **887 / 113 / 321** | – | Moved by 1 (N1) |
| Mean length, 2 / 3 / 4 players | 118 / 149 / 160 s | 118 / 149 / 160 s | – | As before; half of the four-player matches end on the clock (N6) |
| First death, median (p10–p90), 2 / 3 / 4 players | not measured | 33.8 (11.7–65.4) / 23.5 (7.7–47.7) / 18.9 (6.2–38.0) s | – | No match without a death. Neither too quick nor too slow for bots, but a person is not a bot |
| First hit on another ship, median, 2 / 3 / 4 players | not measured | 14.9 / 9.6 / 9.4 s | – | – |
| Longest spell without any damage, median / max, 2 / 3 / 4 players | – | 22 / 129, 17 / 60, 16 / 41 s | – | No long dead spells in a match as a whole |
| Deaths: shot / rammed / wall / body / wave | 6,009 / 207 / 67 / 19 / 14 | 6,013 / 205 / 69 / 19 / 14 | – | Wall or body is 88 of 6,320 (1.4 %) |
| Matches with a wall or body death, 2 / 3 / 4 players | 3.8 / 7.0 / 12.1 % | 3.8 / 7.0 / 12.1 % | 7.5 % for duels (ADR 0063) | Holds for duels |
| Wins by start place, 2 players | 149 / 181 | 149 / 181 (45.2 / 54.8 %) | 50 ± 5 % on mirrored levels | **Cannot be judged.** The schedule puts the hard bot in place 1 in 120 duels and in place 0 in 100, and the harder bot wins 97 % (checked) |
| Harder beats easier, 2 players (W–L–D) | 112–2, 110–0, 101–5 (W6) | medium v easy 112–2–6, hard v easy 110–0–0, hard v medium 101–5–4 | more than half | Holds |
| Shots per hit, after the first second | 5.4 (W7, counted differently) | **5.29** (easy 6.06, medium 5.56, hard 4.88). Level range: 3.9 (Grottan) to 6.3 (Bastionerna) | – | No level or bot level stands out |
| Top speed | 1,291 e/s (W7) | 1,291 e/s (Bastionerna, Klassisk). Median ship top speed 438–474 e/s | cap 1,500 | Holds; nothing grows without bound |
| Ship time over the soft cap of 450 e/s / over 900 e/s | – | 0.96–4.35 % / ≤ 0.032 % | – | Speed sits at the cap's knee, and rarely goes far past it |
| Sling bonuses (Modern only) | 1,169 (W7) | **1,169**, mean gain 18–22 e/s. 0.16–0.19 a ship-minute overall, and only on Tvillingarna and Månringen | – | The same as W7. The bot does not seek the sling |
| Ships nearly still and not landed for more than 5 s | – | 22 of 2,990 ship-matches. The longest is 28.9 s | – | N5 |

### 2.2 The team matches and class duels (the game's named bots)

| Measure | W8 gate (round 3) | W9 | Limit | Assessment |
|---|---|---|---|---|
| Team matches / class duels / problems | 1,200 / 1,920 / 0 | 1,200 / 1,920 / 0 | 0 | Holds |
| Team 0's share (a draw counts half) | 49.2 % | 48.5 % | 50 ± 5 % on mirrored levels | Holds. Rows range 37.5–60.0 %, and with 40 matches a row the error is about ±8 points |
| Seed pairs won by one side in both orders | 41 : 51 | 41 : 55 (sign test p = 0.18) | – | No side advantage shown |
| Matches with no point and no death | 0 | 0 | – | No lock |
| Deaths: shot / rammed / object / body / wave / wall | 6,339 / 537 / 170 / 106 / 92 / 19 = 7,263 | 6,293 / 492 / **193** / 103 / 81 / 20 = **7,182** | – | Moved (N2) |
| Wall or body, as a share of deaths | 1.7 % (Strid 1.3, flag 1.3, Boll 2.2, hold 0.9, Samlarkamp 0 of 31) | 1.7 % (1.3 / 1.4 / 2.2 / 0.9 / 0 of 31) | – | Unchanged |
| Erövra flaggan 4 v 4 with no capture | 42 of 120 (Brunnarna 21, Vågskålen 13, Dubbelstjärnan 8) | 37 (Brunnarna **16**, 13, 8) | – | Brunnarna moved (N2) |
| Drawn, Erövra flaggan / Boll | – | 89 / 126 of 240 | – | The clock decides most of them (N6) |
| Håll zonen rows (mean length, place-0 group) | Vågskålen 33 / 92 s, Månkarusellen 10 / 9 s, Fyrklövern 27 / 35 s | the same, and the same place-0 shares | – | Unchanged (D1) |
| Class duels: pairs outside 35–65 % | 18 of 48 (`0093`, `ClassBalanceTest`'s seeds) | 20 of 48 in the soak's own seeds. Dag, the neutral bot: 42.5–57.5 %, all inside | the band holds for the neutral bot only (`0107`, answer 5) | Holds as the customer decided |
| Class duels on the clock / with a wall or body death | – | 561 / 120 of 1,920. Cleo 214 of 240 on the clock | – | As in W8 |

### 2.3 Performance (`build/perf/`, read)

| Measure | W8 gate | W9 | Limit |
|---|---|---|---|
| Step at FX_R19.02's load | 1.382 ms | 1.290 ms | 4.0 ms |
| The same, with eight live waves | 1.507 ms | 1.370 ms | (not a requirement) |
| 20,000 particles, a frame | 1.030 ms | 1.161 ms | 4.0 ms |
| Memory per object and step | −0.23 bytes | 0.17 bytes | 1 byte |

All are within their limits. Both runs were measured under other builds' load, so the small differences say nothing about W9's cost.

## 3. W8's telemetry findings, one by one

| W8 round 3 | Status at `f37d628` |
|---|---|
| D1: Håll zonen leans to the person's side (66–78 % among bots), because Gry holds for the other team | **Open, unchanged.** `ai` is unchanged (read), and the Håll zonen rows are the same (checked). `0107`, answer 6, kept contesting but "does not decide the seating order". Part of D1 here. |
| D2: the soak plays every team mode at first to 3 | **Open, unchanged.** `TEAM_LIMIT = 3` at `SoakTest.java:314` (read). Part of D1 here. |
| D3: Samlarkamp on Månkarusellen at 20 is a race without contact | **Open.** The limits were kept (`0107`, answer 7). Bots that contest crystals were not asked about or built. Part of D1 here. |
| R2 D3: class balance per personality | **Settled by the customer** (`0107`, answer 5: the neutral bot only) |
| N6: the comment in `SoakTest` says team 0's share "says something about the order" | Still there (read). It is a side share. Not raised again |

## 4. Defects

### D1. W8's open point on the team bots was never put to the customer, and the soak still cannot see the team modes as the game plays them

- **What (read).**
  - W8's gate report, open point 1, ends with "Proposals, for the customer to choose before or in W9: choose the holder by personality; bots that contest crystals; the soak at the game's limits."
  - The twelve questions of `0107` do not include any of the three. Its "What is still open" lists W8's questions 4, 7 and 9, not this open point.
  - W9's commits touch none of them: `ai` changed only `MatchDeterminismTest`. The soak plays Håll zonen and Samlarkamp at first to 3 (`SoakTest.java:314`), while the game's defaults are 60 and 20.
- **Checked.** All 80 Håll zonen matches on Månkarusellen still end in 9–10 s, before a contesting bot arrives. So the soak still cannot tell whether the contest that `0107` kept works.
- **Why it matters.**
  - Håll zonen and Samlarkamp are two of the five team modes, and the soak is the gate's tool for "what the bots do".
  - In W9 the crystals and the ball turn by contact (`0104`). A soak at first to 3 plays Samlarkamp for 17–23 s, so it sees almost none of that.
  - The customer has not seen the choice, so silence cannot count as an answer (CLAUDE.md rule 1).
- **Severity: Defect.** Put the three proposals to the customer, or carry them openly to the next wave. The soak at the game's limits is the cheapest of the three, and it is a test change only.

## 5. Notes

### N1. The wave shadow moves 2 of the 1,000 duels, both on Bastionerna under Klassisk with four players

- **Checked.** I replayed W9 with `wave.shadowShare` = 1 and got W8's headline and death counts exactly. The two duels that change are both four-player matches on Bastionerna under Klassisk:
  - Match 59: the winner goes from slot 2 to slot 1. Deaths change from 2 rammed, 2 shot and 1 wall to 6 shot and 2 wall.
  - Match 839: a win for slot 2 becomes a draw, with one more wall death.
- In the duels every wave is a ship's own explosion: 6,320 waves for 6,320 deaths. A shaded push is the only way the shadow acts there.
- **Assessment.** The shadow works as `0104` built it, and it hardly touches the duels. Why only Bastionerna moved I did not trace. No W9 document says the soak's duels moved. `0104` reports that the reference sums are unchanged with the new names left out. Future gates should know this file is no longer W6's.

### N2. The team part moved. The turning objects are the likely cause, but this is not isolated

- **Checked.**
  - Deaths by an object went from 170 to 193, and 187 of them are in Boll.
  - Deaths by ramming went from 537 to 492, and by a wave from 92 to 81.
  - On Brunnarna, Erövra flaggan with 4 against 4 had no capture in 16 matches, against 21.
  - The `shasum` of the class-duel lines changed (3674357a… → 70ee3995…).
  - Håll zonen did not move.
- **Read.** Only two W9 changes can reach these matches: the wave shadow and contact friction, which makes the ball, flags and crystals turn. The class duels are on the duel levels, which have no loose objects, so there only the shadow can act.
- **Not done.** I tried to run the soak's W8 part on W8's code and on W9 with `wave.shadowShare` = 1 and `object.friction` = 0. The permission system declined it, in line with the lead's "no fresh soak". **If the lead wants the cause isolated, that run (about 6 minutes on 4 threads with no load) is what is needed.**
- **Assessment.** The shifts are small and lie within the rows' noise, except for the object deaths in Boll (+10 %). That fits a rolling ball, but it is assumed.

### N3. The soak does not cover what W9 added to play

- **Read.**
  - The soak flies no mission, so it does not cover Flykten or Belägringen's moon.
  - It does not record spin or how often objects turn.
  - It cannot see the ghost or the slowdown, which are client-side.
- **The slowdown (read).** It starts only at an explosion of size ≥ 3.5, which is an impulse of ≥ 7,350 (`GameView.size`, `slowdown.size`). That means only the large waves of 8,000: objects of mass ≥ 500, a mother ship's large parts, and assumed Flykten's star. Every ship explodes at 600 (mass 4–30). **So in a duel or team match the slowdown should never happen.** It belongs to missions.
- **The mission chaos run (read, `uppdrag.md`).**
  - Flykten never locks: 100 of 100 runs are lost during 60 s of chaos.
  - After 5 s of chaos, the script then loses 38 of 38. That fits `0104`: a rough run must start by about 3.3 s. But it also means a player who waits 5 s cannot win (question 1).
  - Belägringen: 40 of 40 won by the script after 5 s of chaos, and 17 of 32 after 60 s.
- **Assessment.** For W9 the numbers can only say "no lock". The rest is the human check's.

### N4. Flykten's window is short, measured in seconds of hesitation

This uses the chaos run above and `grindrapport.md` (read). A rough run wins if it starts by about 3.3 s, and the warning comes at 2 s. A chaotic first 5 s leaves no win. This is by design: the customer asked for "a little easier" and got one more second. It is noted here because it is the one W9 number about a person's time to act.

### N5. A test bot sometimes waits at its start point, still, for up to 29 s

- **Checked.**
  - In 22 of 2,990 ship-matches a ship is under 2 e/s and not landed for more than 5 s.
  - These are on Bastionerna, Tvillingarna and once Månringen, never on Gruvan, where the long still spells are landings on pads.
  - In match 265 (Tvillingarna, Klassisk, four players) slot 2 respawns at (900, 1000). That is outside every body's range (2,759 e from Väster, whose range is 2,600). It then sits at speed 0 with zero thrust and turn from 52.8 s to 81.5 s, while its aim drifts.
  - The same spells occur with the shadow off, so they are not W9's.
- **Assessment.** This is the cannon-only test bot (`Bots.duel`), not the game's named bots, and `ai` did not change in W9. It is not a stuck state, because it ends. But it is the "nothing happens" the soak should flag, and the soak does not count it. Why the bot waits I did not trace.

### N6. The clock decides much of the play among bots, as in earlier waves

- 4 players: 166 of 330 duels go to the limit, and 69 of them are draws. Bastionerna under Klassisk with 4 players goes to the clock in 33 of 33.
- Team modes: Erövra flaggan draws 89 of 240, and Boll 126 of 240. Boll with 4 against 4 has no goal in 71 of 120.
- Unchanged in kind since W6 N1 and W8 R2 N4.

### N7. No unbounded growth, no lost objects, no stuck states

Checked in the soak and the probes:
- top speed 1,291 e/s against 1,500;
- no NaN and no ship in a wall (the soak's own checks);
- every match ends by its limit;
- memory 0.17 bytes per object and step;
- explosions equal deaths in the duels.

I did not check object counts over a match. The soak does not log them.

## 6. What moved in W9, and why

| Change | Commits (read) | Reaches the soak? | Measured effect |
|---|---|---|---|
| Waves shaded by walls and bodies (FX_R14.06) | `0a100230`, `d5150686` | Duels and team matches | Duels: all of the shift, 2 matches (checked, N1). Team: part of it, not isolated (N2) |
| Objects turn by contact friction | `0a100230`, `d5150686`, `33378c6f` | Team modes with a ball, flags or crystals, but not the duels | Likely the Boll object deaths (assumed, N2) |
| Ghost of the best lap per profile | `b6187e29`, `99f36b46` | No (client, races) | – |
| Slowdown at a huge explosion | `1d946766` | No (client). It never fires in duels or team matches (read, N3) | – |
| Flykten, Belägringen's moon | `2b7bf762`, `5f6fc6dd`, `f5022c80` and others | No (missions). The chaos run only | No lock (read, N3) |
| Contesting in Håll zonen, kept (`0107`, answer 6) | none in W9 | Håll zonen rows | Unchanged (checked) |

## 7. Questions for the playtest

1. **Flykten, first try.** Read the briefing, then play as you would. Did you start in time? Among scripted runs, anyone who hesitates 5 s cannot win, and a run must start by about 3.3 s. Is that fair for a first try, or too short?
2. **Boll with a rolling ball.** Since W9 the ball turns and rolls on contact. Among bots, deaths by the ball rose about 10 %, and Boll with 4 against 4 has no goal in 71 of 120 matches. Does the ball move as you expect, and do you understand when it kills you?
3. **Hiding from a blast.** Since W9 a wall or planet shields you from a blast's push. Among bots it changed 2 of 1,000 duels. Do you notice the cover, and does a push that stops at a wall look right?
4. **The slowdown at Flykten's star.** It should happen only at a large wave, which no ship's own explosion makes. Does the one moment you see it feel like weight, or like a stall?
5. **Håll zonen as one person with bots, first to 60.** Among bots your side wins 66–78 % (W8, unchanged). Was it too easy?

## 8. What the data cannot tell

- **Whether any of it is fun:** the cover from a blast, a rolling ball, Flykten's chase, the slowdown.
- **A person's play.** Every number is bots against bots, and the duels fly a bot the game no longer fields (W8, O1).
- **What the soak does not log:** object counts and spin, the game's bots' speeds and slings in team matches, idle spells in duels (N5), and missions.
- **The team part's cause** (N2): not isolated.

## 9. Programs and data

All are in the session's scratchpad, `/private/tmp/claude-501/s/484867457600/scratchpad/tel9/`, outside the repository. A restart may remove them.

- `w9/`, `w8/`: `git archive` of `format`, `sim`, `ai`, `testkit` and `assets` at `f37d628` and `aa0eaa5`, compiled with JDK 21. The `w8` run was stopped unused.
- `w9ns/`: W9's data with `wave.shadowShare` = 1. `w9both/` (also `object.friction` = 0) was prepared but not run.
- `probe/`: `DuelProbe9.java`, `Trace9.java`, and `TeamProbe9.java` (prepared, not run).
- `out-w9.jsonl`, `out-w9ns.jsonl`, `trace265.txt`: the outputs. `an.py`, `duel.py` and `team.py`: the analyses.

## 10. Verdict

**Telemetry finds no Obstacle at W9's gate.** The soak is clean, and the duels' only shift is the wave shadow, which is proven. The team part moved slightly, most likely through the turning objects, but that is not isolated. D1 (W8's team-bot proposals were never put to the customer) should be asked or carried openly.
