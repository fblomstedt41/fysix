# Telemetry analyst's report, W8

Date: 2026-12-10. Reviewed commit: `46a4392` (branch `w8`), in a detached worktree of my own. The soak and the gate's `check` ran at `a67ae68`; the two commits differ in comments and documents only (checked: `git diff a67ae68 46a4392 -- '*.java'` changes no line that is not a comment). Written by the review agent `telemetrianalytiker`, in English at the customer's request. I have not changed code, tests, requirements or data, and I have not committed. This file is the only thing I wrote in the repository. My probes ran outside it, on the compiled classes of the gate's own build (section 11).

Labels: **Obstacle** (the gate must not pass), **Defect** (to be fixed in the wave, or accepted by the customer), **Note**. The numbering is new for this report. Findings of earlier reports are named "W7 D1" and so on.

**Outcome: 1 Obstacle, 3 Defects, 8 Notes.**

**Telemetry has one Obstacle: the bots the game now fields fail W6's two bot proofs, which still pass because they fly the old bot (O1).** The soak and the plan's two W8 balance proofs say little about the game W8 ships. The caller asked five things:

- **Is the soak W7's soak?** Yes (N1). 1,000 matches, 17,034,797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems; the same 6,316 deaths. Its `matcher.jsonl` is byte for byte the file of the soak run at part D's merge (`66d3dca`). It flies the old cannon-only `Bots.duel` in fighters on the five duel levels, so it plays nothing of W8 (D3).
- **What does it mean that the proofs fly `Bots.duel` and the game `Bots.rival`?** It depends on the proof.
  - **The team sides (`TeamBalanceTest`) carry over.** Played again with the game's own bot (all its kit, neutral and with the named bots as the game seats them), each team's share stays near 50 % on every level and mode (N2). Mirrored levels and identical bots on both sides make that robust.
  - **The class balance (`ClassBalanceTest`) does not.** It holds for the neutral personality only, which of the eight named bots only Dag has. With Ada's traits on both sides five of six class pairs leave 35–65 %, and the Scout wins 10 % of its duels; with Cleo's the Defender wins 72 % and nine duels in ten end on the clock. Only Bruno and Dag keep all six pairs within the bounds (D2).
  - **W6's two bot proofs do not either, and they matter most.** Measured as `BotLadderTest` measures, a ship of the game's bot dies of a wall or a planet in up to 12.5 % of a level's duels with neutral traits and 17.5 % with Bruno's, and in 35 to 45 % at medium and hard with Gry's or Cleo's, against W6's bound of 7.5 % (FX_R12.03). With Cleo's traits a harder bot no longer beats an easier one in more than half the duels: 17 and 9 wins of 40, every duel to the clock (FX_R12.04). Both requirements are `klar`, and their tests are green because they fly the old bot (O1).
- **Locked or degenerate play?** Yes, in one shipped combination: in Håll zonen on Månkarusellen no bot ever holds a zone; in 600 matches with both bots nobody died, 58 % were drawn 1–1 or 2–2, and no enemy came within 1,500 e of a ship for more than 0.05 % of its time (D1). Samlarkamp is a race of about 20 s that the teams run apart (N4). Erövra flaggan and Boll score little, and the first point decides 99 % of decided matches (N3).
- **A bot that hides?** Not as such; the cautious bot turns away and flies off at full thrust. In a team Cleo makes about a tenth of the kills each other bot makes, and in a duel she ends on the clock or in a wall (O1, D2, N5).
- **Should the soak cover W8's modes?** Yes (D3): every team mode on its three levels, the classes, and the game's own bots with their names, with a line per match that tells how the points came.

**The numbers do not show whether the game is fun.** They show how bots play one another: who wins, how often, how long a match is and how often nothing happens. They do not show whether a mode, a class or a named bot is enjoyable to a person, whether the free places' bots are worthy teammates, or whether a match that ends in 20 s feels short. That is the wave's human check, four people playing every mode (section 8).

## 1. How I checked

| What | How |
|---|---|
| The soak (read, recounted) | The gate's output, copied to the session's scratchpad (`gate8/soak/`): `rapport.md` and `matcher.jsonl`. I did not run it again (the caller's instruction; the machine was loaded). Recounted with a script: every number of the report's headline, the deaths by cause and the lengths by number of players. `shasum` of `matcher.jsonl` against the other soak outputs on the disk: byte for byte the file another agent's worktree wrote at `66d3dca` (part D merged), and different from two older files (W6's era). W7's own file was not on the disk. |
| The gate's own W8 numbers (read) | The reports the gate's `check` wrote at `a67ae68` in the worktree `w8m` (`ai/build/bots/klasser.md`, `lag.md`, `stege.md`, `fiender.md`, `personalities.md`; `client-core/build/chaos/uppdrag.md`) and the timings in `gate8/check.log` and the test results. Each table is the ADRs' (0080 to 0086), number for number. |
| The team modes, three bots (checked) | `TeamProbe`, outside the repository: `TeamMatches.play`'s design, every shipped team level in each of its modes, each seed played twice with the teams swapped in slot order, a second of seeded random controls first, two minutes, first to three. It logs every point, death, shot and taken or dropped object. Three bots: **test** (the test's own: cannon-only `Bots.duel`, fighters without equipment), 200 seeds, 6,000 matches; **kit** (the game's bot of a free place: `Bots.rival` with a neutral personality, the fighter with its afterburner and full magazine, every weapon of the game in the match), 50 seeds, 1,500 matches; **named** (the game's seating for one person and three free places, N5), 50 seeds, 1,500 matches. A check class plays 60 matches through both `TeamMatches.play` and the probe: same winner, scores and length in all 60. The test run reproduces `lag.md` row for row. |
| The classes by personality (checked) | `ClassProbe`: `ClassBalanceTest`'s 240 duels (same levels, rule sets, start places, seeds, bot levels and equipment), flown by `Bots.rival` with one named personality on both sides, for neutral and each of the eight. Neutral reproduces `klasser.md` exactly; Dag (0.5, 0.5) reproduces neutral in all 240 duels. |
| The ladder and the tournament (checked) | `DuelProbe`: fighters with all their kit, as the game's duel and tournament fly them, over the five duel levels, both rule sets (180 s) and both start places. Ladder steps per personality, 40 duels each, and Cleo's traits once more without the keep-away; the eight named bots all against all at medium, 20 duels a pair; the neutral bot's ladder again without its afterburner, without its bombs, and without both. |
| One match, traced (checked) | `HoldTrace`: Månkarusellen in Håll zonen, each ship's place, speed and distance to each zone every 10 or 30 s, with both bots. |
| Read | `SoakTest`, `TeamBalanceTest`, `TeamMatches`, `ClassBalanceTest`, `BotLadderTest`, `PersonalityTest`, `TeamBotsTest`, `BotWorlds`; `Bots`, `RivalBot`, `TeamTasks.holdTask`, `TeamPlay.hold`; `GameMatch` (how the game makes its bots), `DuelSetup` (teams, names, defaults); `data/personalities.json`, `levels/mankarusellen.json`; ADRs 0080 to 0087; the plan's W8 section and its table of how each area is verified; W6's and W7's telemetry reports. |

In all I played 9,400 team matches and 3,800 duels outside the repository, besides the 120 of the check and two traces. Words as before: **checked** (I ran or traced it), **read** (in the code or a document), **assumed**. I did not read the other reviewers' files of this gate.

The probes ran in at most three processes at a time, at load averages of 17 to 64 from other work and mine; disk free stayed between 4.7 and 7.7 GB. I ran no Gradle task and no test of the repository.

## 2. Key figures

### The soak

| Measure | W7, which is W6 (`docs/waves/W7/telemetri.md` N1, `docs/waves/W6/telemetri.md`) | W8 (`a67ae68`) | Limit or comparison | Assessment |
|---|---|---|---|---|
| Matches / steps / decided / drawn / at the limit / problems | 1,000 / 17,034,797 / 888 / 112 / 321 / 0 | the same | identical, since no bot it flies changed | **Holds** (N1) |
| Deaths: shot / rammed / wall / body / wave | 6,316 in all | 6,009 / 207 / 67 / 19 / 14 = 6,316 | – | the same |
| Matches with a death by body or wall: 2 / 3 / 4 players | 3.8 / 7.0 / 12.1 % | the same | 7.5 % for duels (ADR 0063) | **Holds** for duels |
| Mean length: 2 / 3 / 4 players | – | 118 / 149 / 160 s; at the limit 48 / 107 / 166 | – | as W6 N1 |
| Wins by start place in duels | 149 / 181 | the same | 50 ± 5 % (plan, W8) | **Cannot be judged**: the harder bot sits in place 1 more often (W6 N3) |
| What it plays of W8 | – | nothing: no team mode, class, weapon, ability, named bot, mother ship or mission | – | D3 |

### The plan's proofs, as the gate ran them (read)

| Proof | What it flies | Result at `a67ae68` | Plan's limit |
|---|---|---|---|
| `TeamBalanceTest`, 6,000 matches, 1,102 s | cannon-only `Bots.duel`, fighters without equipment | team 0's share 48.4 to 54.0 % on all 15 level-modes | 50 ± 5 % |
| `ClassBalanceTest`, 240 duels, 29 s | `Bots.duel` with all its kit, neutral; afterburner only | 45.0 to 60.0 % on all six pairs | 35–65 % |
| `BotLadderTest` (W6) | cannon-only `Bots.duel`, fighters | 38–1–1, 36–1–3, 40–0–0; deaths by planet or wall 4.2 / 2.5 / 1.7 % of matches | over half; at most 7.5 % |
| `PersonalityTest`, 40 duels of 40 s | `Bots.rival`, fighters, a cautious and an aggressive made-up personality | cautious fires from 591 e (neutral 460), aggressive 72.7 shots (neutral 45.0) | its own bounds |

No production code calls `Bots.duel` (checked by `grep`: `GameMatch.java:203` makes every fighting bot with `Bots.rival`). The soak, the ladder, `TeamBalanceTest` and `MatchDeterminismTest` fly `BotWorlds.bot` (`BotWorlds.java:121`), the cannon-only bot; `ClassBalanceTest` flies `Bots.duel` with the kit (`ClassBalanceTest.java:115–116`), which a neutral `Bots.rival` flies as well: my 240 duels with neutral traits give `klasser.md`'s wins, draws and time-ups pair for pair, and `PersonalityTest` shows the two step for step for 20 s.

### The team modes: the test's bot against the game's (checked)

Two minutes, first to three, two against two, as `TeamBalanceTest`. Per mode, over its three levels: test 1,200 matches, kit 300.

| Mode | Drawn, test / kit | Any point scored | At the limit | A spell of over 60 s without a point | Median length | Kills a match | Bombs a match, kit | Decided matches won by the team that scored first, kit |
|---|---|---|---|---|---|---|---|---|
| Strid | 1 / 1 % | 100 / 100 % | 99 / 99 % | 2 / 2 % | 69 / 60 s | 4.1 / 4.1 | 20 | 65 % |
| Erövra flaggan | 42 / 45 % | 82 / 72 % | 0 / 0 % | 75 / 82 % | 120 / 120 s | 3.7 / 3.9 | 24 | 99 % |
| Boll | 55 / 69 % | 51 / 34 % | 2 / 0 % | 88 / 96 % | 120 / 120 s | 6.1 / 5.6 | 30 | 99 % |
| Håll zonen | 27 / 27 % | 93 / 94 % | 60 / 61 % | 41 / 44 % | 60 / 53 s | 1.0 / 0.9 | 9 | 69 % |
| Samlarkamp | 0 / 0 % | 100 / 100 % | 100 / 100 % | 0 / 0 % | 21 / 22 s | 0.0 / 0.1 | 1 | 56 % |

By level and mode, the test's bot (6,000 matches; the first four columns are `lag.md`'s):

| Level | Mode | T0 / T1 / drawn | Team 0's share | Pairs: split by slots / one team won both / both drawn / mixed | Drawn at | First point, median s | Longest spell without a point, median s | Deaths: shot / wall or body / other | Kills a match | Share of ship time with no enemy within 1,500 e |
|---|---|---|---|---|---|---|---|---|---|---|
| Dubbelstjärnan | Strid | 200 / 195 / 5 | 50.6 % | 142 / 53 / 0 / 5 | 2–2, 3–3 | 28.5 | 30 | 97 / 0.8 / 2.3 % | 4.1 | 0.24 |
| Dubbelstjärnan | Erövra flaggan | 125 / 124 / 151 | 50.1 % | 79 / 4 / 34 / 83 | 1–1: 112, 0–0: 38 | 48.0 | 70 | 96 / 0.8 / 3.3 % | 3.6 | 0.27 |
| Dubbelstjärnan | Boll | 110 / 109 / 181 | 50.1 % | 48 / 19 / 48 / 85 | 0–0: 160, 1–1: 20 | 56.0 | 96 | 88 / 2.3 / 9.9 % | 7.2 | 0.21 |
| Månkarusellen | Strid | 196 / 199 / 5 | 49.6 % | 115 / 80 / 0 / 5 | 3–3, 2–2 | 30.0 | 33 | 94 / 1.3 / 4.7 % | 4.2 | 0.30 |
| Månkarusellen | Håll zonen | 84 / 84 / 232 | 50.0 % | 84 / 0 / 116 / 0 | **1–1: 202, 2–2: 30** | 8.4 | **111** | **no deaths** | **0.0** | **1.00** |
| Månkarusellen | Samlarkamp | 200 / 200 / 0 | 50.0 % | **200 / 0 / 0 / 0** | – | 20.4 | 20 | **no deaths** | **0.0** | **1.00** |
| Brunnarna | Erövra flaggan | 110 / 115 / 175 | 49.4 % | 36 / 28 / 39 / 97 | 1–1: 90, 0–0: 83 | 56.6 | 76 | 96 / 0.1 / 3.5 % | 3.9 | 0.23 |
| Brunnarna | Samlarkamp | 203 / 195 / 2 | 51.0 % | 90 / 108 / 0 / 2 | 3–3 | 10.8 | 11 | 1 death in 400 matches | 0.0 | 0.97 |
| Brunnarna | Boll | 41 / 54 / 305 | 48.4 % | 6 / 5 / 116 / 73 | **0–0: 303** | 86.2 | **120** | 90 / 0.3 / 9.6 % | 5.4 | 0.26 |
| Vågskålen | Erövra flaggan | 113 / 114 / 173 | 49.9 % | 68 / 8 / 49 / 75 | 0–0: 94, 1–1: 79 | 56.0 | 70 | 91 / 1.7 / 7.7 % | 3.8 | 0.28 |
| Vågskålen | Håll zonen | 163 / 147 / 90 | 52.0 % | 111 / 35 / 36 / 18 | 0–0: 84 | 30.5 | 40 | 97 / 0.3 / 2.2 % | 2.2 | 0.16 |
| Vågskålen | Samlarkamp | 198 / 200 / 2 | 49.8 % | 198 / 1 / 1 / 0 | 3–3 | 11.8 | 12 | 74 / 0 / 26 % (38 deaths) | 0.1 | 0.71 |
| Fyrklövern | Strid | 214 / 182 / 4 | 54.0 % | 136 / 60 / 0 / 4 | 2–2 | 30.1 | 34 | 97 / 0.6 / 2.0 % | 4.0 | 0.34 |
| Fyrklövern | Boll | 116 / 110 / 174 | 50.7 % | 62 / 14 / 50 / 74 | 0–0: 124, 1–1: 47 | 39.9 | 86 | 87 / 1.6 / 11.3 % | 5.7 | 0.31 |
| Fyrklövern | Håll zonen | 199 / 201 / 0 | 49.8 % | 197 / 3 / 0 / 0 | – | 22.1 | 22 | 85 / 0 / 15 % | 0.7 | 0.36 |

The game's bot, 1,500 matches each (kit; named): team 0's share lies between 41.0 and 55.0 % (kit, 100 matches a row) and 41.0 and 52.5 % (named); Månkarusellen in Strid, the lowest, gives 46.9 % over 400 matches with the game's bot; Håll zonen on Månkarusellen has no death in 200 matches and 58 % drawn in each; Boll on Brunnarna has a goal in 14 and 15 matches of 100; Samlarkamp has no death on Månkarusellen and Brunnarna in 400. Deaths by wall or body are 3.7 % (kit) and 4.3 % (named) of all deaths, against 1.1 % with the test's bot; the game's bot drops 20 to 30 bombs a match in Strid, Erövra flaggan and Boll, the test's none. Top speed in all 9,400 team matches: 713 e/s (cap 1,500).

### The classes by personality (checked)

`ClassBalanceTest`'s 240 duels, each personality on both sides. A's share, a draw counting half; outside 35–65 % in bold.

| Personality (aggression, caution) | Scout v Fighter | Scout v Bomber | Scout v Defender | Fighter v Bomber | Fighter v Defender | Bomber v Defender | Outside | At the clock | Duels with a wall or body death |
|---|---|---|---|---|---|---|---|---|---|
| neutral, as the test; Dag the same (0.5, 0.5) | 45.0 % | 46.2 % | 46.2 % | 45.0 % | 60.0 % | 51.2 % | 0 of 6 | 60 of 240 | 38 of 240 (16 %) |
| Ada (0.9, 0.2), seat 1 | **18.8 %** | **7.5 %** | **5.0 %** | **25.0 %** | 47.5 % | **85.0 %** | 5 of 6 | 18 of 240 | 33 of 240 (14 %) |
| Bruno (0.6, 0.6), seat 2 | 50.0 % | 47.5 % | 41.2 % | 55.0 % | 51.2 % | 62.5 % | 0 of 6 | 61 of 240 | 45 of 240 (19 %) |
| Cleo (0.3, 0.9), seat 3 | 62.5 % | 35.0 % | **20.0 %** | 42.5 % | **25.0 %** | 40.0 % | 2 of 6 | **218 of 240** | **86 of 240 (36 %)** |
| Esme (0.2, 0.4) | 57.5 % | 41.2 % | **18.8 %** | 37.5 % | 40.0 % | 65.0 % | 1 of 6 | 110 of 240 | 53 of 240 (22 %) |
| Frej (1, 0.3) | **13.8 %** | **2.5 %** | **7.5 %** | **21.2 %** | 63.8 % | **88.8 %** | 5 of 6 | 14 of 240 | 31 of 240 (13 %) |
| Gry (0.6, 0.8) | 57.5 % | **25.0 %** | 36.2 % | **15.0 %** | **27.5 %** | **66.2 %** | 4 of 6 | 148 of 240 | **103 of 240 (43 %)** |
| Holger (0.4, 0.2) | 48.8 % | 41.2 % | 37.5 % | **31.2 %** | 56.2 % | **71.2 %** | 2 of 6 | 28 of 240 | 36 of 240 (15 %) |

Each class's share of its 120 duels: Scout 45.8 % neutral, **10.4 %** with Ada's traits, **7.9 %** with Frej's; Bomber 53.3 % neutral, **84.2 %** and **88.3 %** with theirs; Defender **71.7 %** with Cleo's; Fighter **28.3 %** with Gry's. A draw counts half; "at the clock" counts every duel that reached the 180 s limit, whether the simulation then named a winner or not.

### The ladder and the tournament with the game's bot (checked)

Fighters with all their kit (afterburner, four bombs), as the game's duel and tournament fly them; the same traits on both sides; 40 duels a step over the five duel levels, both rule sets and both start places. W–L–D is the first-named bot's. The last column is `BotLadderTest`'s measure, the share of a level's duels in which a ship of that level died of a wall or a body (easy and hard from one pairing, 40 duels; medium from three, 120).

| Traits on both sides | Medium v easy | Hard v medium | Medium v medium | At the clock, of 120 | Ship of the level dead of a wall or body: easy / medium / hard |
|---|---|---|---|---|---|
| The test's bot (`stege.md`: cannon only, no equipment) | 38–1–1 | 36–1–3 | 12–16–12 | – | 4.2 / 2.5 / 1.7 % (bound 7.5 %) |
| Neutral, with the kit (Dag the same) | 38–0–2 | 36–3–1 | 18–15–7 | 28 | **10.0 / 12.5** / 2.5 % |
| Ada (0.9, 0.2) | 36–2–2 | 34–5–1 | 18–20–2 | 5 | **12.5 / 10.8** / 2.5 % |
| Bruno (0.6, 0.6) | 37–1–2 | 36–2–2 | 16–16–8 | 35 | **10.0 / 17.5 / 10.0 %** |
| Gry (0.6, 0.8) | 25–4–11 | 28–6–6 | 13–16–11 | 70 | **15.0 / 35.0 / 35.0 %** |
| Cleo (0.3, 0.9) | **17–2–21** | **9–6–25** | 7–4–29 | **120** | **37.5 / 40.8 / 45.0 %** |
| Cleo's traits without the keep-away | 32–1–7 | 33–2–5 | 9–11–20 | 105 | **17.5 / 18.3** / 5.0 % |

The eight named bots all against all at medium, 20 duels a pair, 140 a bot (a tournament's setting, spread over every duel level and both rule sets):

| Bot | Won–drawn–lost | Points a duel (3 a win, 1 a draw) | At the clock | Duels its ship died of a wall or body |
|---|---|---|---|---|
| Ada | 80–15–45 | 1.82 | 35 | 37 |
| Frej | 79–13–48 | 1.79 | 43 | 33 |
| Dag | 67–37–36 | 1.70 | 67 | 22 |
| Bruno | 59–32–49 | 1.49 | 63 | 32 |
| Holger | 54–30–56 | 1.37 | 63 | 23 |
| Esme | 45–44–51 | 1.28 | 87 | 28 |
| Gry | 29–36–75 | 0.88 | 77 | 35 |
| Cleo | 14–59–67 | 0.72 | **131** | **57** |

### Missions (read, the gate's chaos report)

The chaos run (`ShippedMissionChaosTest`, `client-core/build/chaos/uppdrag.md` at `a67ae68`), 100 seeds of 60 s of random controls, then the mission's script:

| Mission | Over during the chaos | Handed to the script | Won by the script | Lost after |
|---|---|---|---|---|
| Belägringen (W8) | 67, all out of lives | 33 | 19 | 7 out of lives, 7 by Härskaren reaching the station |
| After 5 s of chaos, 40 seeds | 0 | 40 | 40 | 0 |

The other eleven missions are W7's and outside this report's question; no run locked, and no tank was empty at the hand-over except in Tjuven (6 of 8).

## 3. Obstacle

### O1. The game's bots crash into walls and planets beyond W6's bound, and Cleo's difficulty levels do not differ: FX_R12.03 and FX_R12.04 are shown for a bot the game no longer fields

- **What (checked).**
  - **W6's proofs fly the old bot.** `BotLadderTest` shows FX_R12.04 (a harder bot beats an easier one in more than half the duels at each step) and FX_R12.03 (a ship of a level dies of a planet or a wall in at most 7.5 % of the level's duels, `BotLadderTest.java:48`) with `BotWorlds.bot` (`:94`), the cannon-only `Bots.duel`, in fighters without equipment (`DuelLevelsTest.setup`). At the gate: easy 4.2, medium 2.5, hard 1.7 %.
  - **The game's bot, measured the same way** (section 2: fighters with the afterburner and four bombs, `Bots.rival`, the traits on both sides). A ship of the level died of a wall or a body in 10.0 / 12.5 / 2.5 % of duels (easy / medium / hard) with neutral traits; 10.0 / 17.5 / 10.0 % with Bruno's; 15 / 35 / 35 % with Gry's; **37.5 / 40.8 / 45.0 % with Cleo's**. In `ClassBalanceTest`'s duels across the four classes a ship died of a wall or a body in 16 % of duels with neutral traits, 36 % with Cleo's and 43 % with Gry's; Gry's Scout in 55 % of its duels.
  - **Cleo's levels do not differ.** With her traits medium beat easy 17 times in 40 (21 drawn) and hard beat medium 9 times (25 drawn), against the proof's "more than half". All 120 of her ladder duels ran to the 180 s clock.
  - **The keep-away is most of it.** Cleo's traits with the keep-away taken out (`keepAway` 0, her other numbers kept): the steps are 32 and 33 of 40 again, and the crashes fall to 17.5 / 18.3 / 5.0 %.
  - **The kit is the rest.** The neutral bot at medium, 120 duels each: with the afterburner and bombs 12.5 %; without the afterburner 10.8 %; without bombs 10.0 %; **without both 2.5 %**, the old bot's figure. Each of the two alone takes the neutral bot over the bound.
- **Why (read; the kit's share is measured, not traced).**
  - `RivalBot.decide` (`RivalBot.java:58–78`): while the duel bot attacks and its target is nearer than `keepAway × (2·caution − 1)` of its firing range (Cleo 0.56, Gry 0.42, Bruno 0.14; `PersonalitiesDef.java:64–66`), the bot's controls are replaced by full thrust away from the target, nose off it, in every such step. Nothing in that branch looks at the predicted path, a wall or a body; the duel bot's own controls, its crash avoidance among them, are not used.
  - FX_R12.03 asks that computer ships use the predicted path so as not to fall into bodies or fly into walls. FX_R12.04's proof is that a harder bot wins more than half; a bot that turns away from every fight it is about to win, at every level, draws instead.
  - How the afterburner and the bombs lead to crashes (speed, or a bomb's wave pushing a ship into the scenery) I did not trace.
- **Why it matters.**
  - Cleo flies seat 3: a person who sets up a duel of three with bots meets her. In a team mode with no bot seats Cleo flies the third free place and Gry the seventh (ADR 0085). Among bots, she runs from her target into the scenery, and her difficulty levels make no difference.
  - FX_R12.03 and FX_R12.04 are `klar` (Ska, W6). Their tests are green because they fly a bot no production code makes (`GameMatch.java:203`). CLAUDE.md rule 1: nothing is done without proof, and a report says only what is shown. For the bots the game fields, neither proof holds, and for FX_R12.03 not even with neutral traits.
  - This is the plan's own named risk: "Dokument som påstår mer än koden".
- **Severity: Obstacle.** Not for the crashes alone, but because two done requirements are false of the shipped game while every test passes. The gate can pass when one of these is done:
  1. the keep-away yields to the crash avoidance (for example: flee only along a predicted path that is clear, or not while the duel bot sees a crash coming), the kit's share of the crashes is brought within the bound or the bound is put to the customer, and `BotLadderTest` flies the bot `GameMatch` makes, with at least the four seats' traits; or
  2. the customer decides, in the words of ADR 0009, that the named bots may fail these proofs for now, and FX_R12.03 and FX_R12.04 go back to `pågår` until they are shown.

## 4. Defects

### D1. In Håll zonen on Månkarusellen no bot holds a zone: nothing happens for most of every match

- **What (checked).**
  - **The numbers.** With the test's bot, 400 matches: 232 drawn, 202 of them 1–1 and 30 2–2; 38 reached three points. No ship died in any of them; the bots fired no shot of their own (the 24 shots a match are the first second's random controls); and in every match no enemy came within 1,500 e of any ship for 99.95 % of its time or more. The first point came at 8.4 s at the median, and then the longest spell without a point was 111 s of the 120. With the game's bot, kit and named, 100 matches each: the same, 58 drawn, no death.
  - **The trace** (`HoldTrace`, seed 1 with the test's bot, seed 2 with the game's). Each team flies to the zone round the moon on its side and then follows the moon round the planet at about its speed, 298 to 367 e from the moon's centre at every sample after the first. The zone is the ring from 110 to 280 e. Each ship was inside a ring for 0.3 to 1.7 s in two minutes; the points come from the first approach.
- **Why (read).** `TeamTasks.holdTask` (`TeamTasks.java:460–504`) aims at the point of the ring nearest the ship as the zone stands now, and steers or cruises there; the orbit it flies round a still centre (`:499–501`) is not used because the zone moves (`still(...)` is false). The moon goes round at about 85 e/s (950 e radius, 70 s period, `mankarusellen.json`), as fast as the ships fly there, so the bot trails outside the ring. A point needs a whole second held (`TeamPlay.hold`, `TeamPlay.java:563–587`).
- **Why it matters.**
  - FX_R09.09 has free places filled with computer ships; here they fill them and do not play. A person who plays Håll zonen on Månkarusellen against bots meets no opponent in the zones and none in combat (assumed from the bots' paths; I did not run the client).
  - ADR 0081 gives the level's idea: "Each zone to hold is an orbit round a moon and goes round with it: to hold it a ship must keep pace with the moon." The bot cannot.
  - `lag.md`'s row reads fair (50.0 %, every match with points), and `TeamBotsTest` checks only that bots score once in four matches, on Fyrklövern. No number at the gate shows the lock.
- **Severity: Defect.** A shipped mode on a shipped level plays as an empty match with bots. To fix: let the hold task lead a moving zone (aim where the body will be, or match its velocity as the cruise to a pad does), or hold an orbit round the moon's centre in the moon's frame. A test that would show it: on Månkarusellen in Håll zonen, bots of both teams spend most of a two-minute match inside a ring, and ships of the two teams meet.

### D2. The classes are balanced for the neutral personality only; the balance proofs fly bots the game does not field

- **What (checked).**
  - **The test's bot is one of eight.** `ClassBalanceTest` flies `Bots.duel` with all its kit and no personality (`ClassBalanceTest.java:115–116`). In a duel that is `Bots.rival` with the neutral personality (my 240 neutral duels give the test's table pair for pair), and so the named bot Dag (0.5, 0.5), whose 240 duels are the neutral ones duel for duel. The game seats Ada in seat 1, Bruno in 2, Cleo in 3 and Dag in 4, and fills a team mode's free places with all eight (ADR 0085).
  - **With the other traits the bounds fail.** The same 240 duels with each named bot's traits on both sides (section 2): pairs outside 35–65 % for Ada 5 of 6, Frej 5, Gry 4, Cleo 2, Holger 2, Esme 1; Bruno and Dag 0.
  - **The aggressive bots** (Ada 0.9, Frej 1.0) make the Scout a loser and the Bomber a winner: the Scout won 10.4 and 7.9 % of its duels, Scout against Bomber went 2–36–2 and 1–39–0, the Bomber won 84.2 and 88.3 %.
  - **The cautious bots** (Cleo 0.9, Gry 0.8) turn duels into waits and crashes: 218 and 148 of 240 ran to the clock (neutral 60), and a ship died of a wall or a body in 36 and 43 % of them (O1). The Defender won 71.7 % under Cleo's traits, the Fighter 28.3 % under Gry's.
  - **`TeamBalanceTest` flies a third bot:** the cannon-only `Bots.duel`, fighters with no equipment, no bombs (`TeamMatches.java:82`, `:100`). The game's team bots carry the afterburner and four bombs and drop 20 to 30 bombs a match (N6).
- **Why (read; the mechanism is assumed).** The traits scale the bots' numbers (`data/personalities.json`): aggression lowers `closeIn` and `dodgeBelow` by up to 0.4 and raises `eagerness` and `approachSpeed`; caution raises `closeIn`, `margin`, `dodgeBelow` and the service thresholds, lowers `approachSpeed`, and adds the keep-away (O1). The class values were tuned in eleven rounds against the neutral bot alone (ADR 0080, "How it got there"). That an aggressive pilot who closes in and lets its shield take more loses most in the lightest class, and wins most in the class with the short-range heavy rocket, is plausible; I did not trace it.
- **Why it matters.**
  - The plan's proof, "Dueller mellan skeppsklasser ligger inom 35–65 %", passes for one style of pilot. The game fields eight, and a class's share of its duels moves from 8 to 88 % with the traits alone. What it says about a person, whose style is not a bot's, is less than it seems.
  - Bot against bot happens in the game: a duel of bot seats, every team match with free places, and a seat's bot in the class the person chose for it.
  - The proofs, the soak and the ladder build their bots in the tests (`BotWorlds.bot`, `Bots.duel`); the game builds its own in `GameMatch.java:199–213`. When W8 changed the game's bot, no proof moved with it. ADR 0083 and 0085 say so; nothing re-measured it.
- **Severity: Defect.** The proof passes as written, and ADR 0080 is candid about its precision. Either re-run the class balance with the bots the game fields (at least the four seats' traits) and tune until it holds, or the customer accepts that class balance is shown for the neutral pilot and leaves the rest to the human check. Either way the balance tests should make their bots the way the game does, so that the next change to the game's bot moves them.

### D3. The soak plays nothing of W8, and `matcher.jsonl` cannot show what W8 needs

- **What (checked, read).** `SoakTest` plays the five duel levels with fighters and the cannon-only `BotWorlds.bot` (`SoakTest.java:123`). Of W8 it plays no team mode, no class but the fighter, no weapon but the cannon, no ability, no named bot, no mother ship and no mission for several players. Its line per match has no field for points, objects or equipment. W7 N8 and W6 N7 said the same of their waves; W8's gap is the widest yet.
- **Why it matters.**
  - The plan verifies "Botar, lag, lägen" with "Botmatcher i mängd, symmetritester, `telemetrianalytiker`" (`docs/genomforandeplan.md`, the table "Hur varje område verifieras"), and the gate's soak is the instrument the telemetry review reads. For W8 it reports W7's numbers again.
  - D1 would have been in its first run: 0 deaths in a mode where four ships meet for two minutes is a number a soak line would carry. O1 and D2 need the game's bots, which no slow test flies.
  - The two balance tests run in `check` and cover part of the gap, but they are proofs with bounds, not logs: they write totals, not a line per match.
- **What the soak should play, and how.**
  - **Every team mode on each of its three levels**, two against two and four against four, with the setup's defaults (three minutes, first to three) and a variant without a limit of points, so that it shows how often the clock ends a match.
  - **The game's own bots**, made as `GameMatch` makes them: `Bots.rival` with the class's kit, the free places' fighters with the afterburner, and the named bots as the setup seats them, the seats' classes drawn from the twenty choices.
  - **Duels between classes** with the named bots, as part of the duel share.
  - **Per match:** the points by kind and team, the time of each point, the deaths by cause (wall and body apart), the objects taken, dropped and returned, the bombs and abilities used, the longest spell without a point and without a death, and the share of time each ship spent far from every enemy.
  - **Problems** as now, and a match without a point or a death for its whole length as a warning.
  - The cost is moderate: my 9,400 team matches took about 24 minutes of processor time.
- **Severity: Defect.** It is to be done in the wave or put to the customer. Without it, the next gate's telemetry will again rest on probes outside the repository.

## 5. Notes

### N1. The soak is W7's; W7's duel figures stand

- **Measured (checked).** The headline, the 6,316 deaths by cause and the shares with a body or wall death are W7's (section 2). `matcher.jsonl` is byte for byte the file of the soak run at `66d3dca`. Seven soak runs recorded in ADRs 0080 to 0086 give the same headline.
- **What it rests on.** W7's own file was not on the disk; the comparison with W7 is of the headline and the death counts W7 reported. The soak flies the cannon-only bot in fighters, and W8 left that bot and the fighter's tuning as they were (ADR 0080, 0083: the old `Bots.duel` "flies exactly as before"), so this is expected.
- **So W6's and W7's duel figures stand:** the 321 time-outs as slow fights, the difficulty steps, 5.4 shots a hit, the top speed of 1,291 e/s under Klassisk. I did not count them again.

### N2. The team sides hold with every bot; the test's interval misstates its precision

- **Measured (checked).**
  - **The test's bot:** 6,000 matches, the gate's table row for row: team 0's share 48.4 to 54.0 %.
  - **The game's bot, neutral:** 1,500 matches, 41.0 to 55.0 % at 100 matches a row. The lowest, Månkarusellen in Strid, played again over 200 seeds: 185 to 210, 5 drawn, 46.9 %.
  - **The game's named bots:** 1,500 matches, 41.0 to 52.5 %. Here each side's two bots are of different traits, and the compositions change sides in the pair, so the share is still a side's.
- **The pairs.** `TeamBalanceTest` plays each seed twice, the teams swapped in slot order (`TeamBalanceTest.java:67`). Each pair is near a mirror image: the same slots fly from mirrored start points with the same seeds. In 52 % of the test's 3,000 pairs the same slots won both, which gives each team one win; in 14 % one team won both; the rest were drawn or mixed. So the share is pulled to a half by construction, and side advantage shows only in the pairs one team won twice.
  - **A sign test on those pairs** finds no side advantage: across the 15 rows the smallest p is 0.052 with the test's bot (Fyrklövern, Strid: 38 pairs to 22) and 0.165 with the game's on Månkarusellen over 200 seeds (31 to 44). One p near 0.05 among 15 rows is what chance gives.
- **The interval is misstated (read).** `TeamBalanceTest.java:113` writes a 95 % interval of ±1.96·√(p(1−p)/n) for 400 independent matches. The matches are 200 pairs, and half the pairs give exactly one win to each team. The interval overstates how uncertain the share is about sides. The assertion (the share within 50 ± 5 %) does not use it, so the proof is unaffected; but `lag.md` and ADR 0081 offer the interval as the proof's precision, which it is not.
- **Assessment.** The plan's proof holds, and holds for the game's bot as well: the mirrored levels give neither side an advantage. It shows nothing about teams that are not alike (N5), mixed classes, or whether the modes are played (D1, N3, N4).

### N3. Erövra flaggan and Boll: points are scarce, and the first decides

- **Measured (checked, test's bot / game's bot).**
  - **Erövra flaggan:** 0 of 1,200 and 0 of 300 matches reached three captures in two minutes; 2 of 300 with the named bots. 42 and 45 % drawn, mostly 1–1 and 0–0. In 75 and 82 % a spell of over 60 s passed without a point.
  - **Boll:** a goal in 51 and 34 % of matches. **On Brunnarna 97 of 400 and 14 of 100**; 303 of the test's 305 draws there were 0–0, and the longest spell without a point was the whole match at the median.
  - **The first point decides.** With the game's bot, the team that scored first won 164 of 165 decided matches in Erövra flaggan and 91 of 92 in Boll; the lead changed hands in one match of 300 in each. In Strid the first to score won 194 of 297, and the lead changed hands in 126 matches.
  - **The game's bot scores less than the test's** in both: with points 72 against 82 % in Erövra flaggan, 34 against 51 % in Boll. It drops 24 and 30 bombs a match there.
- **Read.** The setup's default is three minutes, first to three (`DuelSetup.java:95–98`); the measure is at two, as the test. ADR 0081 reports the same (Boll "the hardest for the bots", Brunnarna "24 %").
- **Assessment.** Not a lock: the clock ends every match, and with a person carrying the flag or the ball points may come faster. But among bots these two modes are matches of one point, often none, and long spells of nothing. For the playtest (question 4).

### N4. Samlarkamp is a race of about twenty seconds that the teams run apart

- **Measured (checked).** All 1,200 and 300 matches reached three crystals, at a median length of 21 and 22 s (Vågskålen 16 s, Brunnarna 23 s, Månkarusellen 22 s). On Månkarusellen and Brunnarna no ship died in 800 matches with the test's bot and 400 with the game's, but one by a wall; on Månkarusellen no enemy came within 1,500 e of a ship at any moment. On Månkarusellen every one of the 200 pairs was split by slots: the same slots won both mirrored matches, so the side never mattered and the race was decided by the seeds.
- **Read.** A ship carries three (`collect.carry`), and the setup's default limit is three points: one full load brought home can end the match.
- **Assessment.** Fair by side, and not a lock, but the bots never contest: the priority target of a crystal carrier (ADR 0081) needs the carrier within notice, and the teams' crystals lie apart. Whether a person wants a twenty-second race is for the playtest (question 4).

### N5. The game's default team for one person is favoured: its opponents include the most cautious bot

- **Read.** With one person and three free places in a team mode of four, the places are the person, then Ada, Bruno and Cleo in that order (the free places take the names no seat has, in the data's order: `DuelSetup.java:307–335`), and the teams alternate by place (`DuelSetup.java:130–131`). So the person and Bruno (0.6, 0.6) play Ada (0.9, 0.2) and Cleo (0.3, 0.9). With two people, the first gets Ada and the second Bruno (read; not measured).
- **Measured (checked, a neutral bot in the person's place, 100 matches a row, the compositions swapping sides).** The person's side won 49.0 % (Samlarkamp on Brunnarna) to 88.5 % (Strid on Fyrklövern); in Strid 62.0, 70.0 and 88.5 %; in Boll 52.5 to 72.5 %. In Strid and Erövra flaggan Cleo fired 51 to 66 shots a match where each of the three others fired 124 to 186, and in Strid she made 13 to 27 of the kills in 100 matches where each of the others made 105 to 172. The keep-away turns her off every target that comes within about half her reach (O1).
- **Assessment.** The sides of a level are fair (N2), but the teams the game makes by default are not alike: in the commonest setup, one person with bots, the person's side is favoured in most modes. Whether that feels like help or like a weak opponent, and whether a person notices Cleo hanging back, is for the playtest (question 5).

### N6. The game's bot uses its kit in the team modes; the bombs are no longer dead weight

- **Measured (checked).** With the game's neutral bot, 20 bombs a match in Strid, 24 in Erövra flaggan, 30 in Boll, 9 in Håll zonen and 1 in Samlarkamp. Of all deaths, 4.9 % were by a shockwave and 2.5 % by an object (the test's bot: 0.4 and 2.3 %). The first kill in Strid on Dubbelstjärnan came at 16.1 s, against 28.5 s with the test's bot. The test's bot drops none, so W6 N2 ("the bombs are dead weight") still holds for the soak and the proofs, and no longer for the game.
- **Assessment.** A difference between what the proofs measure and what the game fields, with consequences for scoring (N3). Not a fault in itself.

### N7. The named bots against each other: the bold win, the careful wait

- **Measured (checked, section 2).** All against all at medium in fighters: Ada first (80 wins of 140, 1.82 points a duel), Frej 1.79, Dag 1.70; Gry 0.88 and Cleo last, 0.72, with 14 wins, 59 draws and 131 of 140 duels run to the clock. Between neighbours the gaps are small; between the ends they are wide: Ada beat Gry 14–4–2, Dag beat Cleo 13–0–7.
- **The ladder holds for every named bot but Cleo** (section 2 and O1): with the kit and the traits on both sides, medium beat easy and hard beat medium in more than half of 40 duels for neutral, Ada, Bruno and Gry.
- **Assessment.** No trait wins too often: the best bot won 57 % of its duels. The cautious traits do not lose by being outfought so much as by not finishing (O1). A tournament of named bots would, on these numbers, be won by Ada or Frej and ended by Cleo (assumed for any one level and rule set; I spread the duels over all). Whether the names read as characters is for the playtest.

### N8. What I looked for and did not find

- No team match that did not end: every one of the 9,400 ended at its limit or its clock (the probe throws otherwise), and no exception in any probe of mine.
- No speed above 713 e/s in the team matches (cap 1,500). I did not record speeds in the duels.
- No side advantage on any mirrored level with any of the three bots (N2).
- No wall or body death in Samlarkamp on Månkarusellen, none in Håll zonen there (D1), and one in Samlarkamp on Brunnarna in 400 matches: the crash avoidance holds in the modes where nothing is fought.
- No mother ship in any shipped level of the team modes or the Waves (read, ADR 0084), so the bots' blindness to one (they "do not attack a mother ship") cannot show in a shipped match. A player's own level could hold one.
- No telemetry of missions for several players beyond `MissionTogetherTest`'s one scripted run of Samlaren by two (read, ADR 0086).

### Earlier findings at this commit

| Finding | Status at `46a4392` |
|---|---|
| W7 D1 (a dry ship waits for the clock) and W7 D2 (the chaos run's count) | Answered before W7's gate (its gate report); the chaos report now lists every seed lost on the clock and an empty tank at the hand-over, and shows an empty tank only in Tjuven (6 of 8 handed over) |
| W7 N1 to N8 | Stand for W7's modes; N8 (what the soak leaves out) grows to D3 |
| W6 N2 (bombs unused) | Stands for the soak and the proofs; not for the game's bot (N6) |
| W6 N3 (start places cannot be judged in the soak) | Stands for the duel levels; answered for the team levels by `TeamBalanceTest` and N2 |

## 6. What I could not check

- Whether the game is fun; whether a mode, a class or a named bot is enjoyable, fair or worth choosing for a person.
- The client: I did not play a match through `GameMatch`. My probes make the bots as `GameMatch.java:199–213` does, and seat the named bots as `DuelSetup` names and teams them (`DuelSetup.java:130–131`, `:307–335`); the bots' seeds differ from the game's (it seeds a bot with its slot).
- How a person changes any of this. Every number is bots against bots, and a person is no bot; the default team (N5) has a person where my probe has a neutral bot.
- Mixed classes in the team modes, and the jump and the shield pulse anywhere in a balance: no test or probe of mine flies them (ADR 0083 lists it open).
- Three minutes, the game's default length: I measured at two, as the test.
- Missions for several players, the tournament's own screens and the ranking: only their bot matches.
- The mother ship beyond Belägringen's chaos figures.

## 7. Verdict

Telemetry has one Obstacle. Nothing locked and every match ended; the plan's two W8 proofs pass as written, and the team sides hold with the game's bot too. But the game's bots are not the bots the tests fly.

- **O1 must be lifted before the gate passes:** fix the keep-away and the kit's crashes and show W6's two proofs with the bot the game makes, or the customer decides otherwise and FX_R12.03 and FX_R12.04 go back to `pågår`.
- **D1 should be fixed in the wave:** a shipped mode on a shipped level is empty with bots.
- **D2 should be decided by the customer:** either the class proof is re-run with the named bots and the classes or the bots tuned until it holds, or the customer accepts that balance is shown for one style of pilot.
- **D3 should be done in the wave,** so that W9's gate reads W8's modes.
- The notes need no action for this gate; N3, N4 and N5 are for the human check.

## 8. Questions for the playtest

1. **The cautious bots (O1).** Play a duel against seat 3's bot, Cleo, then against seat 2's, Bruno, on Tvillingarna and on Gruvan. Does Cleo turn away and fly into walls and the planets? Does that read as a careful character or as a broken bot? Among bots, a ship with Cleo's traits died of a wall or a planet in 41 % of her duels at medium, and every one of her 120 ladder duels ran to the clock.
2. **Håll zonen on Månkarusellen (D1).** Play it with bots in the free places, then on Vågskålen and Fyrklövern. Do the bots ever hold a zone on Månkarusellen, and does anyone contest yours? Among bots, nobody died in 600 matches there and 58 % were drawn 1–1 or 2–2.
3. **The classes (D2).** In a Strid of four people, each in another class, then in duels between the Scout and the Defender: is any class a trap or a must? Among aggressive bots the Scout won 10 % of its duels; among the most cautious the Defender won 72 %, and nine duels in ten ran to the clock.
4. **Lengths and limits (N3, N4).** Play Samlarkamp, Erövra flaggan and Boll with the defaults (three minutes, first to three). Was Samlarkamp over before it began (bots: 22 s, no contact)? Did Erövra flaggan or Boll leave long stretches with nothing to do, and did the first capture or goal decide the match (bots: 99 %)? Which limit and length would you choose?
5. **Your bot teammates (N5).** Play a team mode as one person with three bots: your teammate is Bruno, your opponents Ada and Cleo. Did your side feel stronger? Did you notice Cleo hanging back? Among bots, a neutral pilot in your place won 49 to 89 % by level and mode.

## 9. Reproducing the numbers

- **The team modes:** `TeamProbe <test|kit|named> <seeds> <out.jsonl> [seconds] [limit]`, run from `ai/` with the classes of `format`, `sim`, `ai` (main and test) and `testkit`, Jackson and JUnit's API on the class path; `-Dprobe.only=Level/mode` plays one; `-Dprobe.threads=n`. `TeamProbe$Check <seeds>` compares the test configuration with `TeamMatches.play`.
- **The classes:** `ClassProbe <out.jsonl> <personality>…` (`neutral` or a named bot).
- **Duels:** `DuelProbe <out.jsonl> <seeds> name:level[:class],name:level[:class]…`; a name ending in `0` flies that personality without its keep-away; `-Dprobe.ability=NONE` takes the equipment away and `-Dprobe.nosecond=true` empties the second weapon (`attr.sh` runs the three).
- **One match:** `HoldTrace <level> <mode> <seed> [kit] [seconds between lines]`.
- **Analysis:** `an/team.py`, `an/team2.py`, `an/classes.py`, `an/crash.py`, `an/crashclass.py`, `an/duels.py`, `an/ladder.py`, `an/soak.py`.

## 10. What the numbers do not show

They show that W8 left W7's bot duels as they were; how the shipped team levels share wins between sides; how often each team mode scores, ends at its limit or leaves long spells empty; and how much the named bots' traits move the class balance and the crashes. They do not show whether a mode is fun, whether a twenty-second race or a one-goal match satisfies, whether a class feels different to fly, whether a cautious bot reads as a character, or whether a person with bot teammates enjoys it. Those are for the playtest.

## 11. Programs and data

All in the session's scratchpad, outside the repository; it may be emptied on restart: `<scratch>/telemetri-w8/`.

- `classes/`: a copy of the compiled classes of the gate's build (`w8m`, `a67ae68`, written at 23:04 by the gate's `check`): `format`, `sim`, `ai` and `testkit`, main and test.
- `probe/`: `TeamProbe.java`, `ClassProbe.java`, `DuelProbe.java`, `HoldTrace.java` (package `ai`, to reach the tests' helpers). `probe-classes/`, `probe-classes2/`, `probe-classes3/`: compiled, later versions first on the class path. `cp.txt`: the class path. `attr.sh`, `ladder-args.txt`, `rr-args.txt`: the duel runs' arguments.
- `out/`: `team-test.jsonl`, `team-kit.jsonl`, `team-named.jsonl`, `team-kit-mank-battle.jsonl`, `classes.jsonl`, `ladder.jsonl`, `roundrobin.jsonl`, `attr-noequip.jsonl`, `attr-nobombs.jsonl`, `attr-neither.jsonl`, with some analyses (`*.md`) and the runs' logs.
- `an/`: the analysis scripts.
- The gate's own outputs I read: `gate8/soak/`, `gate8/check.log`; `w8m/ai/build/bots/`, `w8m/client-core/build/chaos/uppdrag.md`, and the test results under `w8m/*/build/test-results/`.
