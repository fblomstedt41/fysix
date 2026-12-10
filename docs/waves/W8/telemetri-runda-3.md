# Telemetry analyst's report, W8 gate, round 3

Date: 2026-12-10. Reviewed commit: `16a0993` (branch `w8`, "bots contest the zone, even seats"). The worktree `w8m` is now at `f7ac6c5`. Between the two, `ai`, `format` and `client-core` changed only in a comment in `SoakTest` and in `InputMapper` (`git diff --stat`, checked). The `w8m` worktree was read only: I ran no Gradle task there and changed no file there.

Data:
- The endurance run at `16a0993`, in `gate8/soak-r4/` (`rapport.md`; `matcher.jsonl` = 1,000 bot duels; `matcher-w8.jsonl` = 1,200 team matches and 1,920 class duels; log `gate8/soak-r4.log`, 928 s).
- Compared with round 2's `gate8/soak-r3/` and my round-2 report `gate8/reports/telemetri-runda-2.md`.

Written by the review agent `telemetrianalytiker`, in English at the customer's request. I changed no code, test, requirement or data file and committed nothing. Besides this report I wrote only in the scratchpad's probe folder (section 10).

Labels: **Obstacle** (the gate must not pass), **Defect** (to be fixed in the wave, or accepted by the customer), **Note**. Findings are numbered anew (D1, N1, ...). Round-2 findings are called "R2 D1" and so on.

**Outcome: 0 Obstacles, 3 Defects, 8 Notes.**

**The numbers do not show whether the game is fun.** They show how the game's bots play one another: who wins, how long a match lasts, how near the teams come, and how ships die. They do not show whether contesting a zone, or a teammate leaving for the other moon, is enjoyable to a person. They do not show whether a three-minute match that the clock decides feels fair. That needs the wave's human check (section 7).

## Summary

- **R2 D1 (Vågskålen locks) is closed (checked).**
  - Soak, two against two at first to 3: no match without a point and none without a death in 40, against 10 and 8 in round 2.
  - My probe at the default limit of 60 and with no limit (80 matches): the same, with 12.9 and 23.5 deaths a match.
  - The cost is that Vågskålen now scores little (N2). No match of 80 reaches 60, and the zone is shared for 79 % (2 v 2) and 93 % (4 v 4) of the seconds.
- **R2 D2 (Månkarusellen: the teams never meet) is closed at the default limit and with no limit (checked).**
  - At 60: nearest approach 38.5 / 17 e (median), an enemy within 600 e for 0.58 / 0.65 of the ships' time, 3.4 / 6.5 deaths a match, no draw.
  - **The soak cannot see any of this.** At its first to 3, all 80 Månkarusellen Håll zonen matches have the same winner and the same length as in round 2, to the step, with 0 deaths (D2).
  - One against one is still two parallel holds: 40 of 40 drawn with no limit, 0 deaths (N3, as `0096` says).
- **R2 D4 (the default team) is closed for Strid and not for Håll zonen (checked).**
  - My probe of the game's one-person seating gives the person's side (a neutral bot) 42.5–65.0 % in Strid. These are `0096`'s six numbers exactly.
  - In Håll zonen at 60 the person's side wins 53.8–77.5 %, again `0096`'s numbers, and 66–78 % on five of six rows.
  - New here is the reason, which I measured (D1). The team order puts Gry first, so she is always the other team's holder, and a cautious holder loses its zone. With Cleo as the other team's holder the person's side wins 82.5–95 %; with Dag or Bruno it wins 27.5–60 %.
- **New (D3): Samlarkamp on Månkarusellen at the new default of 20 is a 2.5-minute race without an opponent** (2 v 2).
  - Median 153 s, nearest approach 2,443 e (median), 38 of 40 matches without a death.
  - All 20 seed pairs were won by the same bots in both orders.
  - This is R2 N5, now seven times as long.
- **R2 D3 (class balance) is unchanged and remains the customer's.** The class duels in `matcher-w8.jsonl` are line for line round 2's (N1).
- **The duel part is unchanged.** `matcher.jsonl` has the same `shasum` (87d253f3…) in rounds 1, 2 and 3. The duel section of `rapport.md` is byte for byte round 2's.
- **No new cause of death from the contest (N4).**
  - Wall or body deaths on Månkarusellen: 16 of 1,191 with no limit (1.3 %), 15 of them on the moons the zones go round and 1 on the hub planet.
  - Soak overall: 1.7 % of deaths by wall or body (round 2: 1.5 %).

## 1. How I checked

| What | How |
|---|---|
| The soak at `16a0993` (read, recounted) | Both JSONL files recounted with scripts: deaths by cause, each row's sides, the bots' groups, pairs by seed, the Håll zonen rows against round 2 line by line. `shasum` of the duel file, of the class-duel lines (in file order and sorted) and of the duel section of `rapport.md`, against round 2. |
| `SoakTest.teamMatch`, `TeamTasks.holdTask`, `zoneFor`, `contests`, `rivalIn`, `clearOfBodies`, `rank`, `DuelBot` (decide order, `service`, `dodge`), `DuelSetup` (`GOALS`, `DEFAULT_GOAL`, `shipCount`), `personalities.json` (read) | What the soak's seating is, which ship holds and which contests, the setup's limits and sizes. ADRs `0096` and `0094` read in full, and `0090`'s N12 addendum. |
| The no-limit and default-limit timelines (checked) | `TeamR3` (outside the repository) is `TeamMatches.playGame`'s loop with the soak's new seating. It logs every point and death (with place, cause, role and nearest body), and per second the nearest approach, the time with an enemy within 600 e, and whether a zone is shared. I ran Håll zonen and Samlarkamp, 180 s with no limit, seeds 1–20 in both orders, two against two and four against four: 480 matches. Each match is then cut at 3, 20 or 60 points. **Validated:** cut at 3, it gives the soak's winner and the soak's end (to 0.02 s) in **480 of 480** matches. |
| The game's one-person seating (checked) | `TeamR3 game1`: a neutral bot in the person's place, then the team order, as `DuelSetup` seats one person (`0096`'s `TeamSeatsTest` table). Håll zonen with no limit, 240 matches; Strid at 3, 240 matches; one against one and two against one in Håll zonen, 240 matches. **Validated against `0096`**: my Strid and Håll zonen shares are `0096`'s twelve numbers exactly. |
| What makes Håll zonen lean (checked) | The same seating with all four or eight ships neutral (240 matches). Frej and Holger swapped in the order (240). The other team's holder varied in two against two (Dag, Cleo, Bruno, Esme in Gry's place; 120 matches each). |

My probes ran on classes I compiled myself with `javac` from `git archive 16a0993` (`format`, `sim`, `ai` main and test, `testkit`), with `16a0993`'s data. In all, 2,160 probe matches. I ran them at `nice 15` on two threads while `check` ran in `w8m`; the load average was 7–25. **Checked** means I ran or recounted it. **Read** means it is in the code or a document. **Assumed** means neither.

## 2. Key figures

### 2.1 The duel part and the class duels

| Measure | Round 2 (`cf3bc71`) | Round 3 (`16a0993`) | Assessment |
|---|---|---|---|
| `matcher.jsonl` (1,000 duels) | `shasum` 87d253f3… | the same | unchanged since round 1 |
| Duel section of `rapport.md` | `shasum` 2292eb1e… | the same | unchanged |
| Class-duel lines of `matcher-w8.jsonl` (1,920) | `shasum` 3674357a… in file order | the same | R2 D3's numbers stand |

### 2.2 The soak's team rows that moved (checked)

Soak at first to 3, 40 matches a row. "Locked" means no point and no death. "Place-0 group" is the share of the ships seated at places 0, 2, 4, 6, which is the person's side in the game's seating (N6).

| Row | Round 2: drawn / no point / locked / mean length | Round 3 | Round 3 place-0 group |
|---|---|---|---|
| Håll zonen, Vågskålen, 2 v 2 | 11 / 10 / **8** / 86 s | 0 / 0 / **0** / 33 s | 50.0 % |
| Håll zonen, Vågskålen, 4 v 4 | 6 / 4 / 0 / 108 s | 1 / 0 / 0 / 92 s | 71.2 % |
| Håll zonen, Månkarusellen, 2 v 2 | 4 / 0 / 0 / 10 s, 0 deaths | **the same winner and length in 40 of 40**, 0 deaths | 55.0 % |
| Håll zonen, Månkarusellen, 4 v 4 | 0 / 0 / 0 / 9 s, 0 deaths | **the same in 40 of 40**, 0 deaths | 60.0 % |
| Håll zonen, Fyrklövern, 2 v 2 / 4 v 4 | 29 / 31 s | 27 / 35 s | 65.0 / 72.5 % |
| Erövra flaggan, 4 v 4, no point (3 rows) | 27 of 120 | **42 of 120** | – (N7) |

- **Sides (checked).** Team 0, which spawns on one side of each level, won 49.2 % of the 1,200 matches. The rows lie within 37.5–63.8 %. Pairs won by one side in both orders: team 0 41, team 1 51 (two-sided sign test p = 0.35).
- **Deaths (checked).** 7,263: shot 6,339, rammed 537, object 170, wave 92, body 106, wall 19. Wall or body is 1.7 % (round 2: 110 of 7,114, 1.5 %). By mode: Strid 1.3 %, Erövra flaggan 1.3 %, Boll 2.2 %, Håll zonen 0.9 %, Samlarkamp 0 of 31.
- **No point and no death (checked):** 0 matches of 1,200 (round 2: 8).

### 2.3 Håll zonen and Samlarkamp at the setup's defaults and with no limit (probe, soak seating, checked)

40 matches a row (seeds 1–20, both orders), 180 s. Cut at the setup's default: 60 for Håll zonen, 20 for Samlarkamp (`DuelSetup.GOALS`, read).

| Row | At the limit | Length, median (range) | Drawn | Deaths a match | Wall or body | Enemy within 600 e | Nearest approach, median | Seconds with a zone shared, median | Place-0 group |
|---|---|---|---|---|---|---|---|---|---|
| Håll zonen, Månkarusellen, 2 v 2, at 60 | 40 | 78 s (56–114) | 0 | 3.4 | 3 of 134 | 0.58 | 38.5 e | 31.5 | 57.5 % |
| the same, 4 v 4 | 40 | 70 s (55–126) | 0 | 6.5 | 1 of 260 | 0.65 | 17 e | 42 | **80.0 %** |
| Håll zonen, Vågskålen, 2 v 2, at 60 | **0** | 180 s | 2 | 12.9 | 4 of 516 | 0.61 | 12 e | 143.5 | 57.5 % |
| the same, 4 v 4 | **0** | 180 s | 2 | 23.5 | 8 of 939 | 0.74 | 12 e | 168.5 | **75.0 %** |
| Håll zonen, Fyrklövern, 2 v 2, at 60 | 25 | 170 s (93–180) | 0 | 9.6 | 0 of 382 | 0.67 | 17 e | 85.5 | 52.5 % |
| the same, 4 v 4 | 17 | 180 s (112–180) | 0 | 24.8 | 2 of 993 | 0.71 | 12 e | 133 | **77.5 %** |
| Samlarkamp, Månkarusellen, 2 v 2, at 20 | 40 | **153 s (149–156)** | 0 | **0.1** | 0 of 4 | **0.00** | **2,443 e** | – | 45.0 % |
| the same, 4 v 4 | 40 | 97 s (90–132) | 0 | 1.7 | 0 of 68 | 0.13 | 44 e | – | 70.0 % |
| Samlarkamp, Brunnarna, 2 v 2 / 4 v 4, at 20 | 40 / 40 | 126 / 89 s | 0 / 0 | 0.3 / 2.0 | 0 / 1 | 0.04 / 0.23 | 217 / 15 e | – | 57.5 / 52.5 % |
| Samlarkamp, Vågskålen, 2 v 2 / 4 v 4, at 20 | 40 / 40 | 111 / 91 s | 0 / 0 | 1.2 / 3.4 | 0 / 0 | 0.20 / 0.42 | 30 / 16.5 e | – | 42.5 / 37.5 % |

With no limit, Håll zonen on Månkarusellen: drawn 0 / 1, deaths 9.2 / 20.5 a match, wall or body 6 of 370 / 10 of 821, a zone shared for 85 / 125 s. Points of both teams on Vågskålen in 180 s: median 41.5 (2 v 2) and 10.5 (4 v 4). Top speed in all probes: 635 e/s against a cap of 1,500.

### 2.4 The game's one-person seating (probe, checked)

A neutral bot in the person's place, then Gry, Frej, Holger, Ada, Bruno, Dag, Esme. The share is the person's side's, with a draw counted as half; 40 matches a row. `0096`'s table gives the same twelve numbers.

| Mode, limit | Dubbelstjärnan 2 v 2 / 4 v 4 | Månkarusellen | Fyrklövern | Vågskålen |
|---|---|---|---|---|
| Strid, first to 3 | 52.5 / 53.8 % | 42.5 / 48.8 % | 65.0 / 53.8 % | – |
| Håll zonen, first to 60 | – | **67.5 / 72.5 %** | **75.0 / 77.5 %** | **66.2** / 53.8 % |
| Håll zonen, no limit | – | 72.5 / 70.0 % | 75.0 / 77.5 % | 66.2 / 53.8 % |
| Håll zonen 1 v 1, at 60 (the person against Gry) | – | 60.0 % (all 40 drawn with no limit) | 81.2 % | 75.0 % |
| Håll zonen 2 v 1, at 60 (the person and Frej against Gry) | – | 100 % | 100 % | 100 % |

## 3. Round-2 findings, one by one

| Round 2 | Status at `16a0993` | Numbers |
|---|---|---|
| **D1**: Vågskålen locks in a standoff | **Closed** (checked) | Soak 2 v 2: no point 10 → 0, locked 8 → 0. Probe at 60 and with no limit, 80 matches: 0 and 0. The two seeds `0096`'s test names come together (read; I did not run the test). New consequence: N2. |
| **D2**: Månkarusellen, the teams never meet | **Closed at 60 and with no limit; invisible in the soak** (checked) | Nearest approach 1,530 e in round 2 → 38.5 / 17 e at 60; deaths 0 → 3.4 / 6.5 a match; drawn at no limit 30 of 40 → 1 of 80. The soak at 3 is unchanged to the step (D2). One against one unchanged (N3). |
| **D3**: class balance under the personalities | **Open, the customer's** | Class duels unchanged line for line (N1). |
| **D4**: the default team faces the bots that lose | **Closed for Strid; remains for Håll zonen** (checked) | Strid 42.5–65.0 % (round 2: 82.5–95 %). Håll zonen 53.8–77.5 % at 60, the cause measured (D1). |
| N1 duel part unchanged | Holds | same `shasum` |
| N2 ladder margin | Not re-measured | The duel bot outside `TeamTasks` is unchanged (read: `0096` changes `TeamTasks` only). |
| N3 limits | **Acted on** (`0094`, read) | Samlarkamp 20, Håll zonen 60. But see D2 and D3. |
| N4 Erövra flaggan and Boll | Holds; flag 4 v 4 is more often goalless with the new seating (N7) | |
| N5 Samlarkamp is a race | **Worse at the new default; raised** (D3) | |
| N6 Defender crashes | Unchanged (class duels identical) | |
| N7 idle spells | Unchanged in kind | Brunnarna flag 4 v 4: 2.15 spells a match (round 2: 2.08) |
| N8 soak gaps | Partly answered | The seating now rotates. Still at first to 3 (D2), and "team 0's share" is a side share (N6). |

## 4. Defects

### D1. Håll zonen leans to the person's side, because the first bot of the team order is a cautious holder for the other team

- **What (checked).**
  - With the game's one-person seating, the person's side (a neutral bot) wins Håll zonen at 60 in 67.5 / 72.5 % (Månkarusellen), 75.0 / 77.5 % (Fyrklövern) and 66.2 / 53.8 % (Vågskålen), two against two / four against four (section 2.4).
  - Five of six rows are 66–78 %. With 40 mirrored matches a row, a share has a standard error of about 8 points.
- **The cause (checked as a measurement; the bot's inner reason is assumed).** In the one-person seating the other team's first ship is Gry (place 1). Rule 2 makes the first of a team hold (`TeamTasks.contests`, `rank % defendEvery != 0`, read). So Gry always holds the zone against the person's team. I varied only that bot. Two against two, the person's contester is Frej and the other's is Holger, at 60, on Månkarusellen / Vågskålen / Fyrklövern:

  | The other team's holder (aggression, caution) | Person's side |
  |---|---|
  | Bruno (0.6, 0.6) | 27.5 / 48.8 / 41.2 % |
  | Dag (0.5, 0.5), same traits as the person's neutral bot | 37.5 / 40.0 / 60.0 % |
  | Esme (0.2, 0.4) | 57.5 / 35.0 / 52.5 % |
  | **Gry (0.6, 0.8), the shipped order** | **67.5 / 66.2 / 75.0 %** |
  | **Cleo (0.3, 0.9)** | **95.0 / 95.0 / 82.5 %** |

  - The more cautious the holder, the more its team loses.
  - The soak shows the same. Four against four, Cleo is always a holder there (place 0 or 7), and the team with Cleo wins Håll zonen in 23.8 % of the soak's 120 matches at 3. At 60 it wins 5.0 % (Månkarusellen), 10.0 % (Vågskålen) and 12.5 % (Fyrklövern). In Strid the team with Cleo wins 38.3 %.
  - Swapping Frej and Holger, so that the person's contester is the cautious Holger, did not lower the lean. It rose to 65–92.5 %. So the contester is not the cause.
  - Why a cautious holder loses its zone I did not trace. Caution raises `dodgeBelow`, `repairBelow`, `refuelBelow` and `margin` (read, `personalities.json`); a holder that dodges or flies off to repair leaves the zone. That is an assumption.
- **Why it matters.**
  - One person with bots is the commonest team setup. Håll zonen is one of the five team modes.
  - `0096` chose the order on Strid alone and names the Håll zonen lean as open, so the customer knows of it. What is new is that the lean comes from which bot holds, not from the neutral bot being strong.
- **Severity: Defect, to be fixed or accepted by the customer.** To fix (the builder's choice): an order whose first bot is not cautious (Bruno or Dag measured at 27.5–60 %), measured on Strid and Håll zonen together. Or let the less cautious ship of a team hold. A test for either: in the one-person seating, Håll zonen at 60, the person's side within a stated band over the soak's seeds.

### D2. The soak plays Håll zonen and Samlarkamp at first to 3, so it cannot see the contest or the matches the game plays

- **What (checked).**
  - `SoakTest.TEAM_LIMIT = 3` for every team mode (read, `SoakTest.java:314`). The setup's defaults are 60 for Håll zonen and 20 for Samlarkamp (`DuelSetup.GOALS`, `DEFAULT_GOAL`, read).
  - **Månkarusellen, Håll zonen:** all 80 soak matches have the same winner and the same number of steps as round 2's, with 0 deaths, ending in 9–10 s. That is before a contesting ship arrives. The rule that closed R2 D2 does not show in the soak at all. At 60 the same seeds give contact, 3.4–6.5 deaths a match and lengths of 55–126 s (section 2.3).
  - **Other rows at 3 against the default:** Fyrklövern ends in 27 / 35 s at 3 and 170 / 180 s at 60. Vågskålen ends in 33 / 92 s at 3, and the clock ends every match at 60. Samlarkamp ends in 17–23 s at 3 and 89–153 s at 20.
  - The soak's 4 v 4 Håll zonen rows at 3 already show the seating lean (place-0 group 60.0–72.5 %). At 60 it is 75.0–80.0 %.
- **Why it matters.** The soak is the gate's instrument for "what the game's bots do". For two of the five modes it now measures matches the game does not play by default. On Månkarusellen it would not notice if rule 2 were switched off. `0094` named this and left it to the lead ("whether their limits should follow the setup is the lead's call").
- **Severity: Defect.** To fix: play each team mode at its setup default (taken from the same table, or a copy checked against it), or add a pass at the defaults beside the one at 3. Then add to the soak's rows the place-0 group's share (N6) and the nearest approach between teams, which my probe needed.

### D3. Samlarkamp on Månkarusellen, two against two, at the new default: two and a half minutes without meeting the other team

- **What (checked, probe, soak seating, 40 matches).**
  - At first to 20, a match lasts 153 s (median; 149–156 s). The nearest the two teams come is 2,443 e (median). The share of ship time with an enemy within 600 e is 0.00.
  - 38 of 40 matches have no death.
  - All 20 seed pairs were won by the same bots in both orders, so the faster collectors win the race.
  - At 3 (round 2) the same race took 20 s.
  - Four against four and on the other levels there is some contact (0.04–0.42 of ship time within 600 e).
- **Why it matters.** It is the same kind of non-contest as R2 D2 was for Håll zonen: a shipped mode on a shipped level at the default size. `0094`'s limit makes it last most of the match. Nothing in the bots' collect task sends a ship to the other team's carriers (assumed; I did not read `collectTask` in full).
- **Severity: Defect, to be fixed or accepted by the customer** (R2 N5 raised). To fix (the builder's choice): a ship of a team of two or more goes after the other team's carrier, as rule 2 does in Håll zonen. Or accept it as a race for this level.

## 5. Notes

### N1. The duel part and the class duels are unchanged

`matcher.jsonl`, the duel section of `rapport.md` and the 1,920 class-duel lines are byte for byte round 2's (section 2.1). W6's and W7's duel figures and R2 D3's class table stand.

### N2. Vågskålen is now a brawl that hardly scores, and the clock decides it

- **Checked (probe, soak seating).**
  - The zone is shared in 79 % (2 v 2) and 93 % (4 v 4) of the seconds (median). Both teams together score 41.5 and 10.5 points in 180 s (median).
  - No match of 80 reaches 60. Two against two, 17 of 40 reach 30; four against four, none does.
  - Four against four, the winning margin is 7.5 points (median), with 0 changes of lead (median). The first scorer wins 21 of 38 decided matches.
  - In the game's seating, the same: 0 of 80 reach 60.
- **Assessment.** No longer a standoff: ships fight (12.9–25.7 deaths a match). But the score barely moves, and a match is decided by a few seconds held alone. `0094` and `0096` both name the limit on Vågskålen as open. Whether a person reads a three-minute fight decided by 8 points as fair is the playtest's (question 1).

### N3. One against one on Månkarusellen is still two parallel holds

Checked: 40 of 40 drawn with no limit, 0 deaths, nearest approach 1,529 e. At 60 the first to arrive wins at 67 s. The setup offers two ships in a team mode (`DuelSetup`, `shipCount` from 2, read). `0096` names this ("a team of one has nobody to send").

### N4. The contest brings no new cause of death

- Checked, no limit.
  - Månkarusellen: 16 wall or body deaths of 1,191 (1.3 %), 11 of them contesters'. 15 are on the moons, within 8 e of their surface, and 1 on the hub planet `navet`.
  - Vågskålen: 12 of 1,455 (0.8 %), all on `vikten`.
  - Fyrklövern: 2 of 1,511.
- Contesting ships do not die crossing the hub. They die, rarely, at the moon whose zone they fight in. `0096`'s note of 6 of 736 is the same order.

### N5. Two against one in Håll zonen: the bigger team wins every match

Checked: the person and Frej against Gry, 120 matches on three levels: 120 to the team of two, at 60 and with no limit. The setup offers odd counts (3, 5, 7 ships). This is expected of a smaller team, but 100 % in a mode where a lone holder cannot hold against a contester is worth knowing.

### N6. The soak's "team 0's share" is a side share; it says nothing about the seating, and 40 matches a row is a wide band

- **Read.** `SoakTest.teamMatch` sets `teams[i] = (i + order) % 2`, and the teams spawn by team (`mankarusellen.json`, `spawns[].team`). Over a seed's two orders, the same bots play once as team 0 and once as team 1, so team 0's share is the share of a spawn side. The comment in `SoakTest` at `16a0993` (and `0096` part 2) says the share "says something about the order". It does not. The share of the bots at places 0, 2, 4, 6 does (my "place-0 group"). The comment at `f7ac6c5` still says it.
- **Checked: the noise of a row.** With every ship neutral (identical bots), the place-0 group's share in Håll zonen at 60 was 30.0, 35.0, 45.0, 66.2, 45.0 and 32.5 % (six rows of 40). A 40-match row therefore cannot resolve a lean of 10–15 points. Four of six below 50 may also hint at a small tilt against the lower slots; I did not trace that.

### N7. Erövra flaggan four against four is goalless more often with the new seating

Checked: 42 of 120 soak matches had no capture (round 2: 27). By level: Brunnarna 21 (12), Vågskålen 13 (9), Dubbelstjärnan 8 (6). `0096` does not touch the flag task (read), so this is the bots' reseating. R2 N4 stands: the clock ends almost every flag match.

### N8. What I looked for and did not find

- No match that failed to end: 3,120 in the soak and 2,160 in my probes.
- No match without a point and a death, in the soak or in any probe row of Håll zonen.
- No ship inside a wall: the soak's own check reports 0 problems.
- No speed above 635 e/s.
- No side advantage: 49.2 %, pairs 41 : 51, p 0.35.
- No exception in any probe.

## 6. Verdict

Telemetry has no Obstacle in round 3. R2 D1 and D2 are closed where the game plays: at the default limit and with no limit, the teams meet and fight on Vågskålen and on Månkarusellen. R2 D4 is closed for Strid.

What remains:

- **D1:** Håll zonen leans to the person's side because Gry, first in the team order, holds for the other team and a cautious holder loses. To fix or accept.
- **D2:** the soak plays the two scoring modes at 3 and cannot see the contest. To fix.
- **D3:** Samlarkamp on Månkarusellen at 20 is a 2.5-minute race without contact. To fix or accept.
- R2 D3 waits for the customer, as before.

## 7. Questions for the playtest

1. **Håll zonen, two against two, at the default 60, on Vågskålen and then Månkarusellen.** Does fighting over the ring feel like a contest for a zone, or like a brawl where the score barely moves? Among bots on Vågskålen the zone is shared four fifths of the time, no match reaches 60, and the clock decides.
2. **Your bot teammate in Håll zonen.** On Månkarusellen your teammate leaves for the other moon and one opponent comes to yours. Does that feel like help or desertion, and is one attacker too many or too few? Did your side win too easily? Among bots, a neutral pilot in your place wins 66–78 % (D1).
3. **Samlarkamp on Månkarusellen, two against two, first to 20.** Did you meet the other team at all in two and a half minutes, and did it matter? Among bots the teams never come within 2,000 e (D3).
4. **Strid as one person with three bots, on Fyrklövern and Månkarusellen.** Is the match now even? Among bots your side wins 42.5–65 % (it was 82.5–95 %).
5. **A cautious teammate holding a zone.** Give seat 3 (Cleo) to a bot in Håll zonen, four against four. Does she hold? Among bots the team with Cleo wins 5–12.5 % at 60.

## 8. What the data cannot tell

- **Whether any of it is fun:** the contest, the trip to the other moon, a match decided on the clock by 8 points, a race without contact.
- **How a person changes it.** Every number is bots against bots. In D1 a neutral bot stands in for the person, and a person is not a bot. A person may well beat Gry to the zone, or not.
- **Why a cautious holder loses its zone:** measured, not traced.
- **The client.** I did not play through `GameMatch`; the game seeds its bots by slot, the probes by the match (read in round 2).
- **Mixed classes, easy and hard bots, and three or more teams in the team modes.** Neither the soak nor my probes fly them.
- **The ladder and the class-balance tests at `16a0993`:** I ran neither. `0096` reports them passing (read).
- **Missions:** outside this round's data.

## 9. Reproducing the numbers

From `src/ai` in the probe folder (so that `../assets` is `16a0993`'s data), with the class path `probe-classes:classes/test:classes/main` plus the jars in `deps.txt`:

- `TeamR3 <out> soak 180 0 20 4,8 hold,collect`: the soak's seating, no limit.
- `TeamR3 <out> game1 180 0 20 4,8 hold` and `TeamR3 <out> game1 180 3 20 4,8 battle`: the game's one-person seating.
- `TeamR3 <out> game1 180 0 20 2,3 hold`: one against one, and two against one.
- `TeamR3 <out> allneutral 180 0 20 4,8 hold`: all ships neutral.
- `TeamR3 <out> "order:Gry/Holger/Frej/Ada/Bruno/Dag/Esme/Cleo" 180 0 20 4,8 hold`: Frej and Holger swapped.
- `TeamR3 <out> "order:Y/Frej/Holger/..." 180 0 20 4 hold`: the other team's holder varied.
- Analysis:
  - `an/cut.py <file> <limit> [soak file]`: the rows at a limit, and the check against the soak at 3.
  - `an/deep.py <file> <limit> hold`: deaths by role and the crash list.
  - `an/soak.py <round 2> <round 3>` and `an/hold.py`: the soak recounts.

## 10. Programs and data

All in the session's scratchpad, outside the repository, and may be removed on restart: `<scratch>/telemetri-w8-r3/` (17 MB).

- `src/`: `git archive 16a0993` of `format`, `sim`, `ai`, `testkit` and `assets`.
- `classes/`: compiled with `javac`.
- `probe/`: `TeamR3.java` (package `ai`, to reach the tests' helpers), compiled to `probe-classes/`.
- `out/`: the JSONL files and their timings.
- `an/`: the analysis scripts.
