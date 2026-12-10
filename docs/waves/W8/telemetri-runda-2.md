# Telemetry analyst's report, W8 gate, round 2

Date: 2026-12-10. Reviewed commit: `cf3bc71` (branch `w8`, "class balance for the neutral pilot"), the code read in the worktree `w8m` (read only; I ran no Gradle task there and changed no file there). Data: the endurance run at `cf3bc71` in `gate8/soak-r3/` (`rapport.md`, `matcher.jsonl` = 1,000 bot duels, `matcher-w8.jsonl` = 1,200 team matches and 1,920 class duels; log `gate8/soak-r3.log`, 1,148 s), compared with round 1's `gate8/soak/` and my round-1 report `gate8/reports/telemetri.md`. Written by the review agent `telemetrianalytiker`, in English at the customer's request. I changed no code, test, requirement or data file and committed nothing. This file is the only thing I wrote outside the scratchpad's probe folder (section 10).

Labels: **Obstacle** (the gate must not pass), **Defect** (to be fixed in the wave, or accepted by the customer), **Note**. Findings of this report are numbered anew (D1, N1...). Round-1 findings are called "R1 O1", "R1 D1" and so on.

**Outcome: 0 Obstacles, 4 Defects, 9 Notes.**

**The numbers do not show whether the game is fun.** They show how the game's bots play one another: who wins, how often, how long a match lasts, how often nothing happens, and how the bots die. They do not show whether a mode, a class or a named bot is enjoyable for a person, whether a 10-second Håll zonen feels like a game, or whether a cautious bot reads as a character. That needs the wave's human check (section 7).

## Summary

- **R1 O1 (the game's bots crash and Cleo's levels do not differ) is lifted (checked).** `BotLadderTest` now flies the bots the game makes (`GameBots`, read). On 1,280 duels with seeds the test does not use, every ladder step of every named bot goes to the harder bot in 60–99 % of duels. Crash deaths per level are 4.4 / 2.2 / 2.5 % over all eight personalities (easy / medium / hard). In round 1 they were 10.0 / 12.5 / 2.5 % for the neutral bot and 37.5 / 40.8 / 45.0 % for Cleo. One cell of 24 is over W6's bound on these seeds (Frej at easy, 7 of 80 = 8.8 %), so the margin is thin (N2).
- **R1 D1 (Håll zonen on Månkarusellen) is fixed as stated and replaced by a new problem (D2).** The bots now ride with the moons and hold their zones. But the two teams never meet. In 40 three-minute matches with no limit, no ship of one team came within 1,530 e of the other team, nobody died, and 30 matches were drawn. At the setup's "first to 3" every match ends in 9–10 s, and the winner is whichever team reaches its zone first.
- **New lock (D1): Håll zonen on Vågskålen.** In 10 of 40 two-against-two soak matches nobody scored in three minutes. Eight of those had no death at all, and the ships spent 95 % of their time inside the zone. Both teams sit in the one ring on opposite sides of the planet, the shared zone scores for nobody, and nobody fights.
- **R1 D2 (class balance under the personalities) is still open, and it is the customer's decision.** The proof now asserts the band for the neutral pilot (Dag) only (`0093`, the builder's reading). On the soak's seeds Dag's six pairs are within 42.5–57.5 %. 20 of the 48 personality pairs are outside 35–65 % (19 in round 1). Ada's and Frej's Scout wins 8.3 and 4.6 % of its duels, and their Bomber wins 87.1 and 83.3 %.
- **R1 D3 (the soak plays nothing of W8) is closed in substance.** It plays every team mode, level and size with the named bots, plus class duels for each personality, and logs per match what I asked for. Some gaps remain (N8). The most important is a seating artefact: every one of the 1,200 team matches puts the same four bots against the other four.
- **R1 N5 (the default team for one person is favoured) is now a Defect (D4).** With a neutral bot in the person's place, the person's side wins 82.5–95.0 % of Strid. The soak shows why: the game's default seating always gives the person Bruno, Dag, Frej and Holger as teammates and Ada, Cleo, Esme and Gry as opponents. Across all 1,200 soak matches the first group beats the second in 62.3 % of them.
- **The duel part is unchanged.** `matcher.jsonl` is byte for byte round 1's file (`shasum` 87d253f3…), and the report's duel section is the same text but for one blank line (N1).
- **Limits (N3).** A limit of 3 points is short for every mode the bots score in, but each mode needs a different number. Strid gets to 5 kills (two against two) or 10 (four against four) in about two minutes. Samlarkamp gets to 10–20 crystals. Håll zonen scores 1.1 to 58 points a team-minute depending on the level, so no single limit fits all three levels. Erövra flaggan and Boll rarely reach 3, and the clock ends them.

## 1. How I checked

| What | How |
|---|---|
| The soak at `cf3bc71` (read, recounted) | `rapport.md` and both JSONL files, recounted with scripts: every row of the W8 tables, the deaths by cause, pairs by seed, the personalities by team, class shares, crash deaths by class, levels and rule sets. `shasum` and `diff` of the duel part against round 1. |
| `SoakTest`, `TeamMatches.playGame`, `GameBots`, `BotLadderTest`, `TeamTasks.holdTask`, `TeamPlay.hold`, `DuelSetup` (limits, seating), `GameMatch` (read) | Read what each soak field means, how the soak seats its bots, and how the game seats them. ADRs `0092` and `0093` read in full. |
| Team matches with a timeline (checked) | `TeamR2` (outside the repository): `TeamMatches.playGame`'s loop, the same seeds and seating as the soak, also logging every point with its time and team, and the distance from each ship to the nearest enemy. **Validated:** 40 matches at the soak's settings gave the soak's winner, scores and length in all 40. Run without a limit of points (180 s, seeds 1–10 in both orders, every level, mode and size: 600 matches). Cut at 3 points, these gave the soak's winner and limit in **600 of 600**, so the timelines are the soak's matches played on to the clock. |
| The ladder on other seeds (checked) | `LadderR2`: `BotLadderTest`'s ladder (fighters, `GameBots.duel`, eight personalities, medium v easy and hard v medium, five duel levels, both rule sets, both start places, 180 s), four seeds a cell from 3,000,001: 80 duels a step, 1,280 in all. |
| The default team (checked) | `TeamR2` with a neutral bot in a person's place, then Ada, Bruno and Cleo, as `DuelSetup` seats one person and three free places (round 1, N5): 15 level-modes, 20 seeds in both orders, 180 s, first to 3 (600 matches). |
| Idle spells (checked) | `IdleR2`: the soak's matches of the three rows with the most idle spells, logging each spell's ship, length, place and whether the ship was landed. |

My probes ran on a copy of the compiled classes and data of `cf3bc71` (taken from `w8m` at 15:27, the worktree clean). I ran no Gradle task and no test of the repository. The machine's load average was 9 to 70 during the runs, from other work and mine. In this report **checked** means I ran it or recounted it, **read** means it is in the code or a document, and **assumed** means neither.

## 2. Key figures

### 2.1 The duel part (1,000 duels, cannon-only bot)

| Measure | Round 1 (`a67ae68`) | Round 2 (`cf3bc71`) | Assessment |
|---|---|---|---|
| Matches / steps / decided / drawn / at the limit / problems | 1,000 / 17,034,797 / 888 / 112 / 321 / 0 | the same | `matcher.jsonl` is byte for byte the same (N1) |
| Deaths: shot / rammed / wall / body / wave | 6,009 / 207 / 67 / 19 / 14 | the same | – |
| Matches with a body or wall death, 2 / 3 / 4 players | 3.8 / 7.0 / 12.1 % | the same | within 7.5 % for duels |

### 2.2 The team modes: the soak's W8 part (checked)

Fighters with the afterburner, medium, the named bots seated as the soak seats them, 180 s, first to 3; 120 matches per mode and size; each mode is played on its three levels. The nearest-enemy columns come from my no-limit run on the same seeds 1–10.

| Mode, ships | Team 0's share | Drawn | No point in 180 s | At the limit | Median length | Over in < 30 s | Wall or body, share of deaths | Ship time with an enemy within 1,500 e (range over levels) | Limit or comparison | Assessment |
|---|---|---|---|---|---|---|---|---|---|---|
| Strid, 4 | 50.8 % | 2 | 0 | 119 | 69 s | 5 | 0.6 % | 0.82–0.88 | 50 ± 5 % per side | holds |
| Strid, 8 | 52.5 % | 0 | 0 | 120 | 39 s | 31 | 1.6 % | 0.85–0.90 | – | short (N3) |
| Erövra flaggan, 4 | 49.6 % | 37 | 4 | 13 | 180 s | 0 | 2.0 % | 0.79–0.87 | – | the clock ends 89 % (N4) |
| Erövra flaggan, 8 | 50.0 % | 44 | 27 | 1 | 180 s | 0 | 1.3 % | 0.88–0.90 | – | the clock ends 99 % (N4) |
| Boll, 4 | 47.5 % | 44 | **34** | 7 | 180 s | 0 | 1.2 % | 0.74–0.82 | – | scarce (N4) |
| Boll, 8 | 50.4 % | 83 | **81** | 1 | 180 s | 0 | 2.2 % | 0.73–0.83 | – | **68 % without a goal** (N4) |
| Håll zonen, 4 | 48.8 % | 15 | 10 | 108 | 25 s | 75 | 0 % | **Månkarusellen 0.00**, Vågskålen 0.95, Fyrklövern 0.84 | – | **D1, D2** |
| Håll zonen, 8 | 53.3 % | 6 | 4 | 109 | 30 s | 61 | 0.9 % | **Månkarusellen 0.00**, 0.95, 0.85 | – | D2 |
| Samlarkamp, 4 | 50.8 % | 0 | 0 | 120 | 22 s | 116 | – (2 deaths in 120) | **Månkarusellen 0.00**, Brunnarna 0.22, Vågskålen 0.52 | – | a race (N5) |
| Samlarkamp, 8 | 50.8 % | 0 | 0 | 120 | 19 s | 120 | – (28 deaths) | 0.22, 0.67, 0.81 | – | a race (N5) |

- **Sides (checked).** Over all 1,200 matches team 0 won 50.5 %. Every row of 40 lies within 42.5–55.0 %, which is within chance for 40 matches (a standard error of about 8 points). Of the pairs (one seed, both orders), one team won both in 80, split 44 to team 0 and 36 to team 1 (two-sided sign test p = 0.43).
- **Deaths (checked).** 7,114 deaths in all: shot 6,186; rammed by a ship 493 (6.9 %); by an object 216 (3.0 %; 205 of them in Boll, the ball); a wave 109; a body 88; a wall 22. Wall or body together make 1.5 % of deaths. In round 1 it was 3.7 % (neutral kit bot) and 4.3 % (named bots).
- **Over in seconds (checked).** 136 of 240 Håll zonen matches and 236 of 240 Samlarkamp matches ended within 30 s. All 80 Håll zonen matches on Månkarusellen ended in 8.8–10.1 s.
- **No point and no death (checked).** 8 matches of 1,200 had neither a point nor a death in three minutes. All 8 are Håll zonen on Vågskålen, two against two (D1).
- **Top speed (checked, no-limit run):** 631 e/s at most, against a cap of 1,500.

### 2.3 Class duels by personality (soak, checked)

40 duels a pair per personality, A's share with a draw counted as half; shares outside 35–65 % are in bold. The soak's seeds are not the test's: `0093`'s table, on the test's seeds, has 18 pairs outside.

| Personality | S v F | S v B | S v D | F v B | F v D | B v D | Outside | On the clock, of 240 | Duels with a wall or body death, round 1 → round 2 |
|---|---|---|---|---|---|---|---|---|---|
| Ada (0.9, 0.2) | **12.5** | **10.0** | **2.5** | **15.0** | 47.5 | **86.2** | 5 | 8 | 33 → 19 |
| Bruno (0.6, 0.6) | 47.5 | 46.2 | 45.0 | 57.5 | 61.2 | 50.0 | 0 | 42 | 45 → 5 |
| Cleo (0.3, 0.9) | **81.2** | **71.2** | **32.5** | 50.0 | **23.8** | **25.0** | 5 | **214** | 86 → 6 |
| Dag (0.5, 0.5), the proof's pilot | 57.5 | 43.8 | 51.2 | 42.5 | 48.8 | 56.2 | 0 | 42 | 38 → 17 |
| Esme (0.2, 0.4) | **72.5** | **66.2** | 50.0 | 35.0 | 43.8 | 46.2 | 2 | 103 | 53 → 29 |
| Frej (1.0, 0.3) | **8.8** | **2.5** | **2.5** | **23.8** | 37.5 | **76.2** | 5 | 6 | 31 → 21 |
| Gry (0.6, 0.8) | **70.0** | **77.5** | 47.5 | 61.2 | **17.5** | 43.8 | 3 | 112 | 103 → 8 |
| Holger (0.4, 0.2) | 55.0 | 50.0 | 63.8 | 52.5 | 51.2 | 53.8 | 0 | 33 | 36 → 14 |
| **All** | | | | | | | **20 of 48** (round 1: 19) | 560 of 1,920 | **425 → 119** (22 % → 6.2 %) |

Round 1's column is `ClassBalanceTest`'s seeds before the fixes. Round 2's is the soak's seeds, with the same design (40 a pair over the five duel levels, both rule sets and medium and hard).

- **Each class's share (checked):** Scout 8.3 % with Ada's traits and 4.6 % with Frej's. Bomber 87.1 and 83.3 %. Defender 72.9 % with Cleo's and 63.8 % with Gry's. Fighter 30.8 % with Cleo's.
- **Crashes by class (checked):** the share of a class's duels in which its own ship died of a wall or body is Scout 3.0 %, Fighter 2.2 %, Bomber 2.5 % and Defender 5.2 %. The Defender reaches 9.2 % with Ada's and Frej's traits (11 of 120 each), mostly against the Bomber (N6).
- **Start places (checked):** slot 0 won 828 duels and slot 1 won 809, with 283 drawn.

### 2.4 The ladder on other seeds (checked)

`BotLadderTest`'s ladder, my seeds, 80 duels a step. W–L–D is the harder bot's. Crash deaths per level are the test's measure: the share of a level's duels in which a ship of that level died of a planet or wall, with a bound of 7.5 %.

| Personality | Medium v easy | Hard v medium | On the clock, of 160 | Crash deaths easy / medium / hard | Round 1 (same measure, my seeds then) |
|---|---|---|---|---|---|
| Ada | 76–3–1 (95 %) | 75–4–1 (94 %) | 7 | 3.8 / 1.2 / 2.5 % | 12.5 / 10.8 / 2.5 % |
| Bruno | 72–1–7 (90 %) | 75–4–1 (94 %) | 21 | 6.2 / 0.6 / 2.5 % | 10.0 / 17.5 / 10.0 % |
| Cleo | 57–5–18 (71 %) | 48–4–28 (60 %) | **157** | 2.5 / 4.4 / 5.0 % | 37.5 / 40.8 / 45.0 %; steps 17 and 9 of 40 |
| Dag (neutral) | 74–3–3 (92 %) | 79–1–0 (99 %) | 27 | 2.5 / 3.1 / 3.8 % | 10.0 / 12.5 / 2.5 % |
| Esme | 71–1–8 (89 %) | 77–1–2 (96 %) | 76 | 7.5 / 4.4 / 3.8 % | – |
| Frej | 77–2–1 (96 %) | 72–6–2 (90 %) | 6 | **8.8** / 0.6 / 2.5 % | – |
| Gry | 57–12–11 (71 %) | 67–2–11 (84 %) | 104 | 2.5 / 1.9 / 0.0 % | 15.0 / 35.0 / 35.0 % |
| Holger | 75–1–4 (94 %) | 78–1–1 (98 %) | 12 | 1.2 / 1.2 / 0.0 % | – |
| All | 16 of 16 steps over half | | | 4.4 / 2.2 / 2.5 % | |

### 2.5 How fast each mode scores, and the limits this suggests (checked)

From the no-limit run: 20 matches per level, mode and size, played to 180 s. "To k" is the median time for one team to reach k points, among the matches that got there; brackets give how many of 20 did.

| Mode | Points a team per minute | To 3 | To 5 | To 10 | To 20 / 30 / 60 | First scorer won (decided matches) |
|---|---|---|---|---|---|---|
| Strid, 2 v 2 | 1.6–1.9 | 69–80 s | 104–132 s (17–18) | rare (0–2) | – | 36 of 55 |
| Strid, 4 v 4 | 3.6–4.1 | 30–43 s | 55–68 s | 101–132 s (19–20) | 20 in 2 matches | 37 of 58 |
| Erövra flaggan | 0.17–0.47 | 154–174 s in 8 of 60 (2 v 2), 0 of 60 (4 v 4) | – | – | – | **75 of 76** |
| Boll | 0.05–0.24 | 123–138 s in 6 of 120 | – | – | – | **52 of 55** |
| Håll zonen, Månkarusellen | **57.6–57.9** | 9–10 s | 11–12 s | 16–17 s | 26–27 / 36–37 / 66–67 s | 10 of 10 (30 of 40 drawn) |
| Håll zonen, Fyrklövern | 10.5–14.5 | 25–33 s | 34–39 s | 47–49 s | 63–69 / 90–95 / 148–154 s (9–13) | 21 of 40 |
| Håll zonen, Vågskålen | 1.1–2.4 | 33 s (11), 71 s (16) | 56–109 s | 102–155 s (3–10) | 20 in 4 of 40 | 21 of 31 |
| Samlarkamp | 7.9–11.9 | 14–24 s | 25–42 s | 47–78 s | 93–152 s (all) / 139–173 s (some) | 56 of 97 |

What the data suggest, for the builder who is now setting a default limit for each mode:

- **Strid:** 5 for two against two and 10 for four against four. Both end about two minutes into a three-minute match. At 3, the matches last 69 and 39 s.
- **Samlarkamp:** 10 to 20. 10 ends in 47–78 s, 15 in about 70–115 s (interpolated, assumed), and 20 in 93–152 s. At 3, it is over in one load: 14–24 s.
- **Håll zonen:** no single number fits. The same limit gives very different lengths by level: 30 points take 36 s on Månkarusellen, 90 s on Fyrklövern, and on Vågskålen were reached once in 40 matches. The data point to no limit of points (the clock decides, most points win) or a limit per level. A limit only sets the length, though. It does not fix D1 or D2, where the teams do not contest.
- **Erövra flaggan and Boll:** the limit hardly matters. Bots reach 3 in 8 of 120 and 6 of 120 matches, and the clock ends the rest. A lower limit would not lengthen anything. A longer clock would bring more points but also more of the long spells without one (N4).

## 3. Round-1 findings, one by one

| Round 1 | Status at `cf3bc71` | Numbers |
|---|---|---|
| **O1** (Obstacle): the game's bots crash beyond 7.5 %, Cleo's levels do not differ, and the proofs fly another bot | **Lifted** (checked) | `BotLadderTest` flies `GameBots` for all eight personalities (read; `0093` reports it passing, which I did not run). On my seeds: all 16 steps over half (Cleo 71 / 60 %), crash deaths 4.4 / 2.2 / 2.5 %, 23 of 24 cells within the bound (N2). |
| **D1**: Håll zonen on Månkarusellen, no bot holds a zone | **Closed as stated; replaced by D2** (checked) | The teams score 172–174 points each in 180 s (they hold). The nearest enemy is never within 1,530 e, there are 0 deaths in 80 soak and 40 no-limit matches, and 30 of 40 no-limit matches are drawn. |
| **D2**: the class balance holds for the neutral pilot only | **Open: the customer's decision** (D3) | 20 of 48 pairs outside 35–65 % (19 before); Dag within 42.5–57.5 %. Crashes in class duels fell from 22 % to 6.2 % of duels. |
| **D3**: the soak plays nothing of W8 | **Closed in substance**; residual gaps in N8 | 1,200 team matches and 1,920 class duels, a line each, 0 problems. |
| N1: the soak is W7's | Holds (N1) | byte-identical duel part |
| N2: sides hold; the test's interval misstates its precision | Sides hold (checked); **the interval is unchanged** (read, `TeamBalanceTest.java:127`) | soak 50.5 %, pairs 44:36, p 0.43 |
| N3: Erövra flaggan and Boll score little, and the first point decides | Better, **still holds** (N4) | `0092`'s fixes raised points (read). The first scorer still wins 75 of 76 flag and 52 of 55 ball matches (checked). |
| N4: Samlarkamp is a 20-second race | **Holds** (N5) | 236 of 240 matches under 30 s. On Månkarusellen every pair is split by slots (40 of 40), and the teams never come within 2,399 e (two against two). |
| N5: the default team for one person is favoured | **Worse; raised to Defect** (D4) | The person's side wins 82.5–95.0 % of Strid (round 1: 62.0–88.5 %). |
| N6: the game's bot uses its kit; bombs no longer dead weight | Changed: **fewer bombs** (read, `0092`; checked in the soak) | 5.5–7.5 bombs a Strid match (2 v 2, about 70 s), against about 20 per 2-minute match in round 1. Wave deaths are 1.5 % of all deaths. |
| N7: the named bots against each other | Not re-measured as a round robin | The ladder per personality is in section 2.4. |
| N8: what I looked for and did not find | Re-checked | No team match failed to end (2,400 played: soak and probes). No ship inside a wall (the soak's own check, 0 problems). Top speed 631 e/s. |

## 4. Defects

### D1. Håll zonen on Vågskålen locks in a standoff: a quarter of two-against-two matches have no point in three minutes

- **What (checked).**
  - **Soak, two against two, 40 matches:** 10 ended 0–0 after 180 s. In 8 of them nobody died, no bomb was dropped, and the ships spent 95.4 % of their time in play inside the zone (`inZone` 0.954). The 10 are five seeds, each the same in both orders (seeds 2, 3, 8, 10, 17).
  - **No-limit run, seeds 1–10:** the same seeds again ended 0–0 (8 of 20). In 6 of them the nearest enemy never came closer than 1,050–1,071 e in three minutes.
  - **Four against four:** 4 of 40 matches were 0–0, but with fighting (10–19 kills a match).
- **Why (read; the line of sight is assumed).**
  - Vågskålen has one zone: a ring of 420–620 e round the central planet (`levels/vagskalen.json`, `holdZones`).
  - A zone that holds ships of both teams scores for nobody (`TeamPlay.hold`, the `shared` flag).
  - The hold task goes to the point of the ring nearest the ship, on its own side (`TeamTasks.holdTask`: `out` is the direction from the zone's centre to the ship). It attacks only a target within notice. The teams come from opposite ends of the level, so each sits in the ring on its own side, about 1,040 e apart across the planet. That matches the 1,050–1,071 e measured.
  - That nobody shoots because the planet blocks the line between them is my assumption; I did not trace the bots' targets.
- **Why it matters.**
  - It is a shipped mode on a shipped level with the game's default size, two against two. A quarter of the matches are three minutes in which both teams sit still in a shared zone, and the soak's rule for a warning (R1 D3: "a match without a point or a death for its whole length") would catch it.
  - In this mode a person with a bot teammate would meet opponents who do not come to them. That is assumed; I did not run the client.
- **Severity: Defect.** To fix: a bot in a shared zone goes round the ring to the ships of the other team, or the team's second ship contests from the other side. A test: on Vågskålen in Håll zonen, two against two over the soak's seeds, no match is 0–0 without a death.

### D2. Håll zonen on Månkarusellen: the bots hold their zones, but the teams never meet, and at the default limit a match lasts ten seconds

- **What (checked).**
  - **Soak, 80 matches at "first to 3":** every match ended in 8.8–10.1 s, with 0 shots down, 0 bombs and 0 deaths. Of the 40 seed pairs, 38 were split by slots (the same places won in both orders) and 2 were drawn both times. So the result follows the seed, not the side or the bots.
  - **No-limit run, 40 matches of 180 s:** the teams scored 172–174 points each. The nearest enemy was at least 1,530 e away for the whole match in all 40 (`minCross` 1,530, `apartLongest` 179 s). 30 of 40 were drawn.
- **Why (read).** Each team holds the moon nearest its spawn (`holdTask` takes the nearest zone; `0092` says so too). Points come at one a second per zone held alone (FX_R09.01.09, "poäng för varje sekund i en zon"). Nothing sends a bot to the other team's zone.
- **Why it matters.**
  - R1 D1's fix works: the bots hold. But the mode is still a match without opponents: two parallel holds and no contest.
  - Raising the limit only lengthens the race. At 60 points a team gets there in 66–67 s, and the team that reached its moon first still wins or draws.
  - `0092` names this and puts it to the playtest ("should bots contest the other team's zone?").
- **Severity: Defect.** It is to be fixed in the wave or accepted by the customer. To fix: a team that holds its own zone sends a ship to contest the other zone (for example, once its zone is safe, or when it trails). A test: on Månkarusellen with no limit, ships of the two teams come within firing range in most matches, and the two teams' points differ.

### D3. The class balance under the named personalities is still outside the plan's band (R1 D2, open)

- **What (checked).**
  - On the soak's seeds, 20 of 48 personality pairs lie outside 35–65 % (section 2.3). The neutral pilot Dag is within 42.5–57.5 %, as is Bruno (45.0–61.2 %) and Holger (50.0–63.8 %).
  - The aggressive pair is as in round 1. Ada's Scout won 8.3 % of its duels and Frej's 4.6 %; their Bomber beat the Defender in 86.2 and 76.2 %.
  - The cautious pair changed. In round 1 Cleo's Scout lost to the Bomber (35.0 %) and the Defender (20.0 %); now it wins 81.2 % against the Fighter and 71.2 % against the Bomber, and still loses to the Defender (32.5 %). Cleo's Defender wins 72.9 % of its duels, and 214 of Cleo's 240 duels run to the clock (218 in round 1).
- **Read.** `0093` reads the plan's proof as the neutral pilot's ("choice (a)"). It retuned three ships' hull and shield against Dag, and calls this the builder's reading, open to the customer. `ClassBalanceTest` asserts the band for Dag, and reports the eight personalities without asserting them.
- **Why it matters.** The proof is now honest about whom it covers, and the classes are balanced for one pilot. Bot against bot in the game, a class's share still moves from 4.6 to 87.1 % with the traits alone. For example, a person who gives Ada (seat 1) the Scout and Bruno (seat 2) the Bomber sets up a duel whose outcome the bots' traits decide more than the classes do.
- **Severity: Defect, open for the customer's decision** (`0092` question 1, `0093` question 1). My numbers agree with `0093`'s within the noise of other seeds (40 duels give a standard error of about 8 points). One pair changes verdict between seed sets: Esme's Scout, 61.3 / 65.0 % on the test's seeds and 72.5 / 66.2 % on the soak's.

### D4. The game's default team for one person faces the bots that lose (R1 N5, raised)

- **What (checked).**
  - **The game's seating (read, `DuelSetup.botNameOf`, `freeName`, `teamOf`).** With one person and free places, the places go person, Ada, Bruno, Cleo, Dag, Esme, Frej, Gry, and teams alternate by place. The person's team therefore always gets Bruno, Dag, Frej (and Holger in larger matches), and the opponents always get Ada, Cleo, Esme and Gry.
  - **The soak seats its bots the same way** (`SoakTest.teamMatch`: the bot of place i is the data's (seed + i) mod 8, and teams alternate by place). So every one of its 1,200 matches is {Ada, Cleo, Esme, Gry} against {Bruno, Dag, Frej, Holger}, in pairs (two against two) or whole (four against four).
  - **The second group wins (soak).** It took 62.3 % of all 1,200 matches and 63.3 % of the 960 in modes with fighting: Strid 64.2 % (two against two) and 69.2 % (four against four), Håll zonen 59.6 and 68.3 %, Boll 66.7 % (two against two).
  - **The default setup (probe, a neutral bot in the person's place, then Ada, Bruno and Cleo, 40 matches a row).** The person's side wins Strid 90.0 % (Dubbelstjärnan), 95.0 % (Månkarusellen) and 82.5 % (Fyrklövern). Erövra flaggan 63.8–78.8 %, Boll 57.5–68.8 %, Håll zonen 55.0–70.0 %, Samlarkamp 52.5–60.0 %. This agrees with `0092`'s re-measure (83–91 % of Strid).
- **Why it matters.**
  - One person with bots is the commonest team setup. In it, the opponents are always the bots that lose: Cleo backs off and runs duels to the clock (section 2.4), and Ada and Esme lose in teams.
  - The soak cannot show this as an imbalance, because it never seats them otherwise and its team-0 share swaps sides.
  - Whether a person finds it easy is the playtest's question, but among bots it is a 4-to-1 imbalance in Strid by construction.
- **Severity: Defect.** It is to be fixed or accepted by the customer. To fix: deal the free places' bots to the teams so that each team gets a mix of traits (for example, alternate the data's order between the teams in pairs). Also make the soak seat its bots so that each personality plays on both sides of the split (N8).

## 5. Notes

### N1. The duel part is unchanged; its numbers stand

`matcher.jsonl` at `cf3bc71` has the same `shasum` as round 1's (87d253f3e17536116bf81fec812be8498c03fa87). The duel section of `rapport.md` is identical but for a trailing blank line (`diff`). It still flies the cannon-only `Bots.duel` in fighters, on purpose (`0092`, D3: "so that their numbers compare with W6's and W7's"). So it says nothing about the game's bots; the W8 part and the ladder do that. W6's and W7's duel figures stand.

### N2. The ladder holds on other seeds, with a thin margin for crashes, and Cleo's duels still end on the clock

- **Checked.** The ladder results on my seeds are in section 2.4. One cell is over the bound: Frej at easy, 7 of 80 (8.8 %). Esme at easy is on it, 6 of 80. The committed seeds pass (read, `0092`, `0093`), and `0092` itself calls the margin "about one duel in a hundred".
- **Cleo** won her steps, but 157 of her 160 ladder duels ran to the 180 s clock, as did 104 of Gry's. The harder Cleo wins mostly on the clock's verdict, not by finishing the duel.
- **Assessment.** FX_R12.03 and FX_R12.04 are shown for the bots the game fields, which round 1 asked for. A change to the bot can tip a 40-duel cell; more seeds in the test would make the bound steadier. A duel against seat 3 is three minutes long almost every time (question 4).

### N3. The default limit of 3 is too short for the modes that score

See section 2.5. At 3, Strid lasts 39–69 s, Samlarkamp 14–24 s, and Håll zonen 9–33 s on two of its three levels, in a match the setup gives three minutes. The suggested limits are there. The data do not show what a person wants.

### N4. Erövra flaggan and Boll: few points, decided by the first, and 4 v 4 Boll is mostly goalless

- **Checked.**
  - The first scorer won 75 of 76 decided flag matches and 52 of 55 decided ball matches, with a median of 0 changes of lead.
  - Boll with four against four had no goal in 81 of 120 matches; on Brunnarna 31 of 40 were 0–0. Two against two, 34 of 120 had no goal.
  - The ball itself killed 205 ships in 240 Boll matches (object deaths).
- **Read.** `0092` raised the points per match on every row (its D5) and says three captures in two minutes stay rare.
- **Assessment.** Better than in round 1, but bots still play these modes as one-point matches. More ships means fewer goals.

### N5. Samlarkamp is still a race the teams run apart

- **Checked.** All 240 soak matches reached 3 within 14–33 s (row medians 14–24 s). On Månkarusellen every one of the 40 pairs was split by slots, and with two against two the nearest enemy stayed at least 2,399 e away for three minutes (no-limit run). Two against two, 2 ships died in 120 matches, both on Vågskålen.
- With 10–20 crystals as the limit (section 2.5) the match lasts one to two and a half minutes. On Månkarusellen it is still a race without contact.

### N6. The Defender crashes most, under aggressive traits

- **Checked.** A Defender's own ship died of a wall or body in 5.2 % of its 960 class duels, and in 9.2 % with Ada's or Frej's traits (11 of 120 each). Most of those came against the Bomber: Ada's Bomber v Defender had a wall or body death in 13 of 40 duels, and Frej's in 11 of 40.
- Klassisk accounts for 86 of the 119 class duels with such a death, against 33 for Modern.
- **Assessment.** FX_R12.03's test flies fighters only, so the bound has not been measured for the other classes. Over all classes it holds (2.2–5.2 %), but not for an aggressive Defender. How the Bomber's weapons push it there I did not trace.

### N7. Idle spells are guards, not stuck ships

- **Checked (`IdleR2`).** The rows with the most idle spells were Erövra flaggan with four against four on Brunnarna (85 spells in 40 matches) and Vågskålen (57), and Boll with two against two on Brunnarna (82). In the two flag rows the spells sit at the teams' bases (Brunnarna x ≈ 500–600 and 4,200–4,300 at y = 900; Vågskålen x ≈ 400–500 and 4,500–4,600 at y = 1,600). In Boll they sit at two fixed points, one on each team's side (x ≈ 1,000 and 3,800, y ≈ 600); what those points are I did not read.
- Median length 11–14 s, longest 71 s. No ship was landed, and every spell ended with the ship moving off or the match ending.
- **Assessment.** In the flag rows these are the defenders the flag task keeps at home (`defendEvery`, read); in Boll, ships waiting on their side (assumed). Neither is a stuck ship. No stuck ship, lost object or unbounded growth found.

### N8. What the soak still leaves out

The W8 part answers R1 D3. Remaining gaps, from the soak's code (read):

- **The seating** pits the same two groups in every match (D4), so a row's team-0 share says nothing about personalities.
- **No measure of contact.** It records the share of time in a zone, but not how near the teams come; D2 and N5 needed my probe.
- **No per-match warning** for a match with neither a point nor a death. Eight such matches (D1) appear only as "With no point 10" in a row.
- **No order of points**, so who scored first and changes of lead (N4) need a timeline.
- **No limit-free variant.** The limits question (N3) needed my probe.
- **Fighters only, at medium, in the team modes:** no mixed classes, no easy or hard bots.
- **`TeamBalanceTest`'s interval** is still 1.96·√(p(1−p)/n) over matches that come in mirrored pairs (`TeamBalanceTest.java:127`). The proof's assertion does not use it.

### N9. What I looked for and did not find

- No match that did not end (the soak's 3,120 W8 matches; my 1,800 team matches and 1,280 duels).
- No speed above 631 e/s in the team modes.
- No side advantage on any team level.
- No crash share above 2.2 % of deaths in any team mode.
- No exception in any probe.

## 6. Verdict

Telemetry has no Obstacle in round 2. R1 O1 is lifted: the proofs fly the game's bots, and on other seeds the ladder holds with a thin margin. The bots crash a quarter as often as in round 1.

What the data show instead is two of the five team modes played as non-contests: Håll zonen (D1, D2) and Samlarkamp on Månkarusellen (N5). There is also a default seating that favours the person (D4), and a class balance that holds for some pilots and not others (D3, for the customer).

- **D1 and D2 should be fixed in the wave or put to the customer.** A shipped mode on two shipped levels is a standoff or a parallel race.
- **D3 waits for the customer's answer** to `0092`/`0093`'s question.
- **D4 should be fixed or accepted.** The cheapest fix is the seating order.
- **The limits (N3)** are the builder's current work. Section 2.5 gives the numbers.

## 7. Questions for the playtest

1. **Håll zonen with bots (D1, D2).** Play it two against two with a bot teammate on Vågskålen, then on Månkarusellen. On Vågskålen, does anyone come for you, or do both teams sit in the ring on either side of the planet? Among bots, a quarter of matches there were 0–0 with nobody hurt. On Månkarusellen, does anyone ever come to your moon? Among bots, the teams never came within 1,530 e in three minutes.
2. **Lengths and limits (N3, N4).** With the builder's new defaults, play Strid, Samlarkamp and Håll zonen two against two, and Boll four against four. Was a match too short, too long, or about right, and did Boll produce a goal? Among bots, at 3 points Strid lasts about 70 s, Samlarkamp about 20 s and Håll zonen 10–30 s, and Boll four against four ends goalless two times in three.
3. **The default team (D4).** Play Strid as one person with three bots, on Månkarusellen and Fyrklövern. Did your side win too easily? Among bots, a neutral pilot in your place wins 82.5–95 % of the time.
4. **Cleo, seat 3 (N2).** Play a duel against her on Tvillingarna and Gruvan. Does a three-minute duel decided on the clock feel careful or dull? Among bots, 157 of her 160 ladder duels ran to the clock.
5. **The classes under the bots' traits (D3).** Give seat 1 (Ada) the Scout against seat 2 (Bruno) in the Bomber, then swap. Does the Scout feel like a trap in the bots' hands, and the Bomber like a must? Among bots with Ada's traits the Scout wins 8 % of its duels. With Dag's traits every pair lies within 42–58 %.

## 8. What the data cannot tell

- **Whether any of it is fun:** a mode, a class, a named bot, a match length or a limit.
- **How a person changes it.** Every number is bots against bots. In D4 a neutral bot stands in for the person, and a person is not a bot.
- **The client.** I did not play through `GameMatch`. My probes make the bots as the soak and `GameBots` do (read to match `GameMatch.java:199–213`), but the game seeds its bots by slot, not by the match.
- **Mixed classes in the team modes, easy and hard team bots, the jump and the shield pulse in a match.** Neither the soak nor my probes fly them.
- **Why the planet stops the shooting on Vågskålen (D1)** and **how the Bomber drives the Defender into walls (N6):** measured, not traced.
- **Whether the ladder's committed seeds pass at `cf3bc71`:** read in `0093`; I ran neither `BotLadderTest` nor `ClassBalanceTest`.
- **Missions and the mother ship:** outside this round's data.

## 9. Reproducing the numbers

From the probe folder's `run/ai` (so that `../assets` is `cf3bc71`'s data), with the class path in `cp.txt`:

- `TeamR2 <out> soak 180 0 10 4,8` gives the no-limit timelines. `TeamR2 <out> default 180 3 20 4` gives the default team. `TeamR2 <out> soak 180 3 20 4 Dubbelstjärnan/battle` is the check against the soak.
- `LadderR2 <out> 4 3000000` gives the ladder on other seeds.
- `IdleR2 <out> <Level/mode> <ships> 20` gives the idle spells of one row.
- Analysis: `an/team.py` and `an/classes.py` (the soak), `an/nolimit.py` (timelines, limits, validation against the soak) and `an/ladder.py`.

## 10. Programs and data

All in the session's scratchpad, outside the repository; they may be removed on restart: `<scratch>/telemetri-w8-r2/`.

- `classes/`: the compiled classes of `format`, `sim`, `ai` and `testkit` (main and test) from `w8m` at `cf3bc71` (`SOURCE.txt`). `run/assets/`: the data at the same commit.
- `probe/`: `TeamR2.java`, `LadderR2.java` and `IdleR2.java` (package `ai`, to reach the tests' helpers), compiled to `probe-classes/`.
- `out/`: `team-nolimit.jsonl` (600), `team-default.jsonl` (600), `ladder.jsonl` (1,280), `check-battle.jsonl` (40), and `idle-*.jsonl` (three rows), with the runs' timings.
- `an/`: the analysis scripts.
