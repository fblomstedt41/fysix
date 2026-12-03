# Telemetry analyst's report, W7

Date: 2026-12-03. Reviewed commit: `eead394` (the tip of branch `w7`), in the worktree `w7-soak`. Written by the review agent `telemetrianalytiker`, in English at the customer's request. I have not changed code, tests, requirements or data, and I have not committed. This file is the only thing I wrote in the repository. My probes were built and run outside it (section 10).

Labels: **Obstacle** (the gate must not pass), **Defect** (to be fixed in the wave, or accepted by the customer), **Note**. The numbering is new for this report. Findings from earlier reports are named "W6 D1" and so on.

**Outcome: 0 Obstacles, 2 Defects, 8 Notes.**

**Telemetry has no Obstacle for the gate.** The caller asked five things:

- **Is the soak W6's soak?** Yes, match for match.
  - `./gradlew soak` gives 1,000 matches, 17,034,797 steps, 888 decided, 112 drawn, 321 at the limit and 0 problems. Its `matcher.jsonl` is byte for byte the file of W6's gate run.
  - My own replay of all 1,000 matches on W6's gate code (`183e4f0`) and on W7's agrees in every row, and in every death, sling bonus, shot count and top speed.
  - 60 Waves matches agree too. No file under `ai/src/main` differs between the two commits.
- **Step time?** Not measurably changed.
  - `./gradlew perf`, six runs: 1.127 to 1.367 ms a step (W6: 1.232), 1.170 to 1.384 ms with eight waves (W6: 1.276).
  - Run side by side on W6's and W7's code, the two overlap. In a light scene W7's step costs about 0.2 µs more.
  - A whole bot match costs about 13 % more processor time. A profile puts that in the predicted path the bots ask for, not in `Feats` (N2).
- **Aerobatics among bots?** Neither noise nor absent, but uneven (N3, N4).
  - On the two duel levels with planets a ship is told of a sling about every two minutes; on the three without, of almost nothing.
  - The sling gives 68 % of all points. 85 % of the near passes come in the same step as a sling.
  - No bot ever landed on a moving body. A curved shot hit 27 times in 1,000 matches.
- **The mission chaos?** My recount gives the builders' eleven numbers exactly, and no lock in 8,844 runs. But the numbers say less than the record claims (D2, N6).
  - Where "the script never takes over", the mission was already over: all 100 runs of Snålskjuts ended in the chaos, 91 of Tjuven and 88 of Krökta skott.
  - 40 of Rivningen's 60 wins were made during the chaos, by the harness's own explosions, before the script flew.
- **Degenerate play in the missions?** One kind (D1): a ship that can do nothing waits for the clock.
  - After 60 s of random keys the tank is empty in Slungan, Rivningen, Krökta skott and Tjuven, the four missions that fly with the afterburner.
  - In Slungan 54 of 100 runs then drifted dry until the clock, for 223 s at the median.

**The numbers do not show whether the game is fun.** They show how bots play each other, how a script and random keys fare in the missions, and how often the simulation recognises a stunt. They do not show how a mission, a star limit or a "Slunga! +100" feels to a person. That is for the playtest (section 7).

## 1. How I checked

| What | How |
|---|---|
| The soak (checked) | `./gradlew soak` in the worktree: 11 min 7 s. Result as above. `cmp` of `build/soak/matcher.jsonl`, and a diff of the report below its headline, against the files of a W6 soak found in the session's scratchpad (`w6/build/soak/`, a checkout at `4c7f4c2`, written by another agent; its headline is the W6 gate's): identical. |
| Replay of the soak on both builds (checked) | `SoakFeatsProbe`, outside the repository, follows `SoakTest` at this commit. Run against the worktree's built classes (W7) and against `git archive 183e4f0` of `format`, `sim`, `ai`, `testkit` and `assets`, compiled with the same JDK 21 (W6). Both reproduce all 1,000 rows of the soak. Between the two builds, 0 rows differ in steps, winner, time-out, the four death counts, each ship's shots, deaths and top speed, and the step of the first death; every death (step, slot, cause, by whom) and every sling bonus (step, slot, body, gain) is the same. The W7 run also logs every `SimEvent.Aerobatics`. About 2.5 minutes each on five threads. |
| Waves (checked) | `WavesFeatsProbe`: Vågbrytaren as `EnemyLadderTest` sets it up, four medium bot players against easy, medium and hard enemies, Modern and Klassisk, 10 seeds each, a limit of 1,800 s. 60 matches, 2,252,973 steps; all ended. Run on both builds: 0 of 60 differ in steps, winner, waves beaten or ships sent in. |
| Perf (checked) | `./gradlew perf` six times (22 s the first, about 10 s after), at load averages of 5 to 12 from other work on the machine. `StepBench`, outside the repository: `StepTimeTest`'s world and loads, and a light scene (four ships that do not fire, a planet and a moon, no rocks), run four times on each build in turn. 60 soak matches (980,945 steps) timed six times on each build in turn; one run of each with the JDK's flight recorder. |
| The mission chaos (checked) | `./gradlew :client-core:slowTest`: 1 test, 0 failures, 61.4 s (1 min 4 s for the build). It prints no numbers. `MissionProbe`, outside the repository, in the tests' package: `ShippedMissionChaosTest.play` with the same draws in the same order, the same lock rules and the same script, and a line for every run: when the chaos ended, the ship's lives, fuel and damage at the hand-over, how the run ended, when, and whether the ship was landed or dry at the end. |
| | **Recount:** 100 seeds from 9000, 60 s of chaos: 1,100 runs, 45 s. Run twice; the two outputs are byte for byte the same. |
| | **The quick run:** 3 seeds from 20261203, 20 s. |
| | **Shorter chaos:** 5, 10, 20 and 30 s, 100 seeds each: 4,400 runs. |
| | **Keys only:** the same draws with the explosions and the stones left out, 20 and 60 s: 2,200 runs. |
| | **The script alone:** each mission once from its start in `MissionRun.Match`. |
| Read | `SoakTest`, `EnemyLadderTest`, `StepTimeTest`, `ShippedMissionChaosTest`, `MissionRun`, the head of `MissionChaosTest`; `Feats`, `StuntScore`, the head of `SlingPassages`, the end rules of `Mission` (`:1238–1313`); the diff of `World`, `Bodies` and the shipped `tuning.json` between `183e4f0` and `eead394`; ADR 0070 (aerobatics), 0073, 0075 and 0076; the eleven mission files and the campaign; W6's telemetry and gate reports. |

In total 8,844 mission runs (187 hours of game time), the soak three times (39.4 hours each), and 120 Waves matches. Words as before: **checked** (I ran or traced it), **read** (in the code or a document), **assumed**.

I did not read the other reviewers' files in `docs/waves/W7/`.

## 2. Key figures

### The soak and perf

| Measure | W6 gate (`183e4f0`) | W7 (`eead394`) | Limit or comparison | Assessment |
|---|---|---|---|---|
| Soak: matches / steps / decided / drawn / at the limit / problems | 1,000 / 17,034,797 / 888 / 112 / 321 / 0 | the same | identical, since no bot or weapon changed | **Holds** (N1) |
| Soak rows that differ between the builds | – | 0 of 1,000 | 0 | **Holds** |
| Waves matches that differ between the builds | – | 0 of 60 | 0 | **Holds** |
| Old tuning values changed | – | 0; 14 names added (95 to 109), format 6 to 7 | 0 | **Holds** (read: diff of the file) |
| Step at full load, `./gradlew perf` | 1.232 ms (one run) | 1.262, 1.367, 1.170, 1.134, 1.127, 1.305 ms (median 1.216) | 4 ms (FX_R19.02) | **Holds** |
| The same with eight live waves | 1.276 ms | 1.357, 1.384, 1.290, 1.182, 1.170, 1.293 ms (median 1.292) | not a requirement | within the spread |
| 20,000 particles, a frame | 0.775 ms | 0.989, 1.041, 0.866, 0.756, 0.759, 0.768 ms (median 0.817) | 4 ms (FX_R05.01.03) | **Holds** |
| Bytes allocated per object and step | −0.16 | −0.23 to 0.17 | under 1 (FX_R18.17) | **Holds** |
| `StepBench`, full load, best of five rounds, four runs | 1.19 to 1.28 ms | 1.09 to 1.38 ms | – | no difference to be seen |
| `StepBench`, eight waves | 1.31 to 1.35 ms | 1.33 to 1.40 ms | – | no difference to be seen |
| `StepBench`, light scene | 1.27 to 1.42 µs | 1.51 to 1.57 µs | – | about +0.2 µs a step (N2) |
| Processor time for 60 soak matches (980,945 steps), six runs | 32.4 to 38.7 s (median 32.9) | 36.2 to 40.0 s (median 37.3) | – | about +13 % (N2) |

### Aerobatics among bots

Soak: 1,000 duel matches, 7,309 ship-minutes. "Planet levels" are Tvillingarna and Månringen: 400 matches, 2,925 ship-minutes. Waves: 60 matches on Vågbrytaren, 1,121 ship-minutes of bot players and 788 of computer ships.

| Stunt (points) | Soak: told | On planet levels, per ship-minute | Matches with one | Share of the soak's points | Waves: bot players, per ship-minute | Waves: computer ships (no points) |
|---|---|---|---|---|---|---|
| Sling (100) | 1,612 | 0.55 | 388 of 1,000 | 67.6 % | 523; 0.47 | 289 |
| Near pass (50) | 946 | 0.32 | 364 | 19.8 % | 513; 0.46 | 160 |
| Lap (200) | 129 | 0.044 | 103 | 10.8 % | 143; 0.13 | 43 |
| Curved shot (150) | 27 | 0.003 | 19 | 1.7 % | 1; 0.001 | 9 |
| Landing on a moving body (100) | **0** | 0 | 0 | 0 % | 0 | 0 |

| Measure | Value |
|---|---|
| Stunts on Grottan, Gruvan and Bastionerna (600 matches) | 18 curved shots; nothing else can happen there, as they have no bodies |
| Near passes told in the same step as a sling | 801 of 946 (85 %) |
| Sling bonuses (Modern only) / slings told under Modern / both in the same step | 1,169 / 780 / 719 |
| Points per ship and match: mean / median / 90th percentile / most | 80 / 0 / 300 / 900 |
| Ships with any stunt | 969 of 2,990 |
| Points a minute by level of bot: easy / medium / hard | 22 / 33 / 44 |
| Decided matches with points where the winner had the most | 223 of 361 |
| Time between one ship's stunts: 10th percentile / median / 90th | 2.9 / 27.7 / 80.6 s |
| Most stunts by one ship in 60 s | 8 (match 815, Tvillingarna, Klassisk) |
| Share of ship time a stunt's text would be up (2.5 s each) | 1.06 % |

### The missions

The script alone, from the start, and 100 runs of 60 s of chaos (seeds 9000 to 9099). "Share" is the script's run as a share of the limit.

| Mission (campaign order) | Script: time | Three stars | Share | Clock | Share | Fuel burnt | Three-star fuel | Share | Lives used |
|---|---|---|---|---|---|---|---|---|---|
| Övningen | 73.2 s | 120 s | 61 % | none | – | 0 (never runs out) | none | – | 0 of 99 |
| Slungan | 22.4 s | 30 s | 75 % | 240 s | 9 % | 10.7 | 14 | 76 % | 0 of 3 |
| Snålskjuts | 35.0 s | 45 s | 78 % | 150 s | 23 % | 2.4 | goal: 2.5 | 96 % | 0 of 1 |
| Budet | 40.5 s | 55 s | 74 % | 180 s | 23 % | 6.5 | 9 | 72 % | 0 of 3 |
| Bogseringen | 31.7 s | 44 s | 72 % | 180 s | 18 % | 14.3 | 20 | 71 % | 0 of 3 |
| Krökta skott | 15.4 s | 23 s | 67 % | 180 s | 9 % | 3.2 | 5 | 65 % | 0 of 3 |
| Samlaren | 38.8 s | 54 s | 72 % | 180 s | 22 % | 8.0 | 12 | 66 % | 0 of 3 |
| Rivningen | 32.4 s | 45 s | 72 % | 150 s | 22 % | 10.7 | 15 | 71 % | 0 of 2 |
| Bärgning | 58.7 s | 82 s | 72 % | 180 s | 33 % | 29.5 | 41 | 72 % | 0 of 3 |
| Tjuven | 26.9 s | 37 s | 73 % | 120 s | 22 % | 2.4 | 3.5 | 69 % | 0 of 3 |
| Kometen | 44.5 s | 62 s | 72 % | 240 s | 19 % | 13.6 | 19 | 71 % | 0 of 3 |

Every script run is won with three stars, no damage and every optional goal. These are the builders' numbers (ADR 0073, 0075, 0076) to the decimal.

| Mission | Won of 100 (builders') | Ended during the chaos (won there) | Handed to the script | Won by the script | Lost after the hand-over: clock / lives / goal / the mission's own event | Lives lost in the chaos, mean |
|---|---|---|---|---|---|---|
| Övningen | 100 (100) | 0 | 100 | 100 | – | 0.04 of 99 |
| Slungan | 42 (42) | 2 (1) | 98 | 41 | 57 / 0 / 0 / 0 | 0.34 of 3 |
| Snålskjuts | 0 (0) | **100** (0): the fuel goal, at 2 to 8 s | **0** | – | – | 0 of 1 |
| Budet | 41 (41) | 48 (0): the cargo broke | 52 | 41 | 8 / 0 / 3 / 0 | 0.02 of 3 |
| Bogseringen | 100 (100) | 0 | 100 | 100 | – | 0 of 3 |
| Krökta skott | 8 (8) | **88** (4): 84 out of lives | 12 | 4 | 6 / 2 / 0 / 0 | 2.76 of 3 |
| Samlaren | 69 (69) | 29 (0): out of lives | 71 | 69 | 0 / 2 / 0 / 0 | 1.82 of 3 |
| Rivningen | 60 (60) | 54 (**40**): 14 out of lives | 46 | **20** | 16 / 10 / 0 / 0 | 0.70 of 2 |
| Bärgning | 55 (55) | 24 (0): a capsule fell in | 76 | 55 | 1 / 0 / 0 / 20 | 0 of 3 |
| Tjuven | 3 (3) | **91** (0): 71 seen, 20 out of lives | 9 | 3 | 5 / 0 / 1 / 0 | 1.21 of 3 |
| Kometen | 100 (100) | 0 | 100 | 100 | – | 0.02 of 3 |

Locks by the test's rules: 0 in these 1,100 runs and 0 in the other 7,744. No run was still on when the script's time was out.

## 3. Defects

### D1. A ship that can do nothing waits for the clock; after random keys that is the usual end of Slungan

- **What (checked, 100 runs of 60 s of chaos each).**
  - **Dry at the hand-over.** The ship's tank was empty in 86 of the 98 runs of Slungan the script was handed, 39 of 46 of Rivningen, 9 of 12 of Krökta skott and 7 of 9 of Tjuven. These four missions fly with the afterburner (`start.ability`); the chaos presses the equipment's key a sixth of the time. In the seven missions with the brake no ship was dry at the hand-over.
  - **Then it drifts.** Slungan: 54 runs were lost by the clock with a dry ship, dry for 223 s at the median and 230 s at most. Rivningen: 13 runs, median 106 s, most 136 s. Krökta skott: 6 runs, 150 s, most 166 s. Tjuven: 3 runs, 93 s.
  - **With keys alone** (no explosions, no stones) it is more: after 60 s, 95 of 100 ships in Slungan were dry and 70 waited for the clock; Rivningen 78 and 30; Krökta skott 19 and 13.
  - **A dry ship is saved only by being destroyed.** All 30 dry ships that went on to win Slungan lost a life after the hand-over and came back with a full tank. Of the 56 that lost, 3 did. In Rivningen 12 of the 14 dry winners lost a life first.
  - **The same with a full tank, landed.** In Krökta skott after 5 s of chaos, 5 of 100 runs were lost by the clock with all three lives: the script burnt the whole tank (100 of 100), three of them standing on the planet, and waited 86 s at the median. ADR 0076 says of this planet that a ship at rest on it cannot lift (700 e/s² against the engine's 165).
- **Why the chaos run does not see it (read).** Its lock rules (`ShippedMissionChaosTest.java:200–234`) look at the goals and the lives. A ship that can neither win nor lose by anything it does is not a lock to them while a clock runs. Every mission but the tutorial has a clock, so for ten of eleven missions "no lock" is true by the clock alone, as the caller says.
- **Why it matters.**
  - A player who empties the tank in Slungan has up to 3 min 50 s to wait, with three lives that cannot be spent. It is quickly done: after 20 s of random keys 70 of 99 ships were already dry. None of the four levels has a pad (read: `manporten.json`, `skuggsidan.json`, `depan.json`, `sparren.json`). The pause menu ends the wait (assumed; I did not run the client).
  - It is the question the builders left the customer (ADR 0073, question 6: shall the mission mode bring back a ship that cannot lift). The data says how often and for how long.
  - It is the same family as W5 D1 and W6 D1: a dry ship that the match does not bring back.
- **Severity: Defect.** It is no lock by the plan's words, since the clock ends it. Two ways out: bring a ship back at its start or checkpoint when it is dry or cannot lift, as the race and the waves do; or end the mission lost when the ship is dry with no pad on the level. A test that would show a fix: Slungan with the tank drained by `SetTuning` ends, or the ship is back, within some seconds.

### D2. The chaos run counts wins made during the chaos as the script's; 40 of Rivningen's 60 are the harness's own explosions

- **What (checked).**
  - `ShippedMissionChaosTest.play` returns `end.won()` (`:168`), whether the mission was won before or after the script took over, and the test asks that this count is above 0 "after the chaos" (`:83–91`).
  - **Rivningen:** 40 of 100 runs were won during the 60 s of chaos. The script flew 46 runs and won 20. With the explosions and stones left out, 0 of 100 were won during the chaos (and 0 at 20 s). So the 40 are the harness's explosions near the ship setting the depot off, not the keys.
  - **Krökta skott:** 4 of the 8 wins came during the chaos. With keys alone, 1 of 100 did: random fire that bent round the planet.
  - **Slungan:** 1 of the 42.
  - The explosions decide other counts too: Budet's cargo broke during the chaos in 48 runs with them and 9 without; Bärgning ended during the chaos in 24 runs with them and 0 without.
- **Where the record says otherwise (read).** ADR 0076: "After 60 s: 8, 60 and 3 of 100", of runs "the script won". ADR 0073 and 0075 word their counts the same way; for their missions the difference is one run (Slungan).
- **The test prints nothing.** `slowTest` passes or fails. ADR 0076 says its counts "were taken with a counting copy of the chaos run's own play, not committed". My recount needed a copy too.
- **Why it matters.**
  - The assertion that "the script does take over" can be met by the harness winning the mission itself. For Rivningen at 60 s it would hold with a script that never flew.
  - The record's numbers are quoted as evidence of what the scripts can recover from. For Rivningen they overstate it threefold (20 of 46 flown, not 60 of 100).
  - CLAUDE.md, rule 1: a report says only what is shown.
- **Severity: Defect.** Small to fix: count a win only when the script flew at least a frame; let the test write its counts and how each run ended to `build/`, as the soak does; correct the three ADRs' wording. It changes no verdict on the missions: no run locked.

## 4. Notes

### N1. The soak is W6's, match for match; W6's modes did not change

- **Measured (checked).** Section 1 and the first table. The soak's file is byte for byte W6's. On both builds my replay gives the same 1,000 rows, the same 6,316 deaths and 1,169 sling bonuses at the same steps, and the same top speed of every ship to a tenth of an e/s. 60 Waves matches agree in steps, winners and waves beaten.
- **What it rests on.** W6's side of the file comparison is a file another agent wrote in this session's scratchpad at `4c7f4c2`; I did not run that soak. My own W6 replay, from `git archive 183e4f0`, gives the same rows, so the two agree.
- **So W6's key figures stand unchanged:** the 321 time-outs, the difficulty steps (112–2, 110–0, 101–5), 5.4 shots a hit, the top speed of 1,291 e/s. I did not count them again.
- **Assessment.** As it should be. With `ai/src/main` unchanged and the old tuning values untouched, any difference would have meant W7 changed W6's modes. There is none in what the soak plays: duels, and here 60 Waves matches. The independent review's 88 matches said the same.

### N2. Step time: `Feats` is too small to see at full load; a bot match costs about 13 % more, in the predicted path

- **Measured (checked).**
  - **Full load.** Six runs of `./gradlew perf` spread over ±10 % (1.127 to 1.367 ms), and W6's 1.232 ms lies in the middle. Its two test tasks run at the same time (`org.gradle.parallel`), and the machine was busy. Side by side, W6 and W7 overlap, with and without eight waves.
  - **A light scene** (four ships, two bodies, no shots): W6 1.27 to 1.42 µs a step, W7 1.51 to 1.57 µs. About 0.2 µs more, or 15 % of a step that is itself 0.04 % of the 4 ms.
  - **A whole bot match.** 60 soak matches took 32.9 s of processor time on W6 and 37.3 s on W7 at the median, in six alternating runs with the order swapped half-way; W7 was the slower in every pair, by 1.4 to 4.6 s. That is about 4 µs more for each step, bots and the program's start included. The two full replays, under different loads, took 675 s and 750 s (+11 %).
- **Where it goes (checked by one sampled profile of each build, which is coarse; the cause is read).** Not `Feats`, which is in neither list of the 22 hottest methods. The samples that grew lie under `Prediction.path`, which the bots call: `Bodies.positionX` and `positionY` together (373 to 451), `GravityPoints.addAt` (58 to 80) and the new `GravityPoints.inAnyRange` (58). In W7 a body has a strength and an orbit a mission can stop (`Bodies.java:44`, `:236`), and gravity points have a range check, so each point of a predicted path does a little more.
- **What `Feats` costs (read).** For each ship and body a square root, an `atan2` and two remainders a step (`Feats.java:97–139`), and a new list each step (`:64`). The shipped most is 11 slots by one body (Waves) or four ships by three bodies (Månringen).
- **Mission checks in a match with no mission (read).** `Mission.step` and `check` return at once when no mission is on (`Mission.java:339`, `:1239`); doors, cargo, tethers and resets walk empty lists.
- **Not measured.** The step time of a mission that is on, with events, doors and tethers at work. `StepTimeTest` has no such load.
- **Assessment.** FX_R19.02 holds with the same margin as at W6. The 13 % is in what a bot or the client's path display asks of the view, which no requirement bounds. Worth a look before a later wave adds bots or longer paths.

### N3. Aerobatics among bots: the sling carries the points, the near pass rides on it, two stunts hardly exist

- **Measured (checked, soak).**
  - **Not noise.** On the planet levels a ship is told of a sling every 1.8 minutes and of a near pass every 3.1. A stunt's text would be up 1.06 % of all ship time. The busiest ship flew 8 stunts in 60 s (6 slings, 2 near passes and a lap in a match of 149 s).
  - **All or nothing by level.** 2,696 of the 2,714 stunts are on Tvillingarna and Månringen. Grottan, Gruvan and Bastionerna have no bodies; their 600 matches gave 18 curved shots (15 on Bastionerna, bent by its gravity points) and nothing else.
  - **The sling dominates.** 161,200 of 238,350 points (67.6 %). A lap is worth twice a sling but is told a twelfth as often.
  - **The near pass is mostly a sling's extra.** 801 of 946 near passes were told in the same step as a sling for the same ship and body: one pass, two texts, 150 points. Only 145 stood alone.
  - **Curved shot:** 27 in 1,000 matches, 18 of them by hard bots.
  - **Landing on a moving body:** 0 in the soak and 0 in the Waves. The bots do not land on moons.
  - **Points follow skill loosely.** Hard bots make 44 points a minute, easy ones 22. In 223 of 361 decided matches with any points, the winner had the most.
- **The stunt and the speed bonus are two slings (checked; the rules are read).** Under Modern, 1,169 sling bonuses were given and 780 slings told; 719 coincide. So 450 bonuses (38 %) came with no "Slunga!", and 61 slings with no bonus. The bonus needs an entry at half the escape speed and a body that gives one, at any sweep (`SlingPassages.java:48–51`); the stunt needs a quarter turn at any speed round any body (`Feats.java:118`). ADR 0070 says the stunt is the mission goal's sling; it is not the bonus's.
- **The lap is broad (read).** Any net full turn round a body within its range while not landed, at any distance, in any time, engine on or off (`Feats.java:127–138`). Månringen's middle body has a range of 4,500 e on a field of 11,000.
- **Assessment.** No mode is won by points (ADR 0070), so nothing is out of balance yet. If points come to matter (W9's looks, FX_R13.12), the sling's share and the levels without bodies will. Whether "Slunga! +100" with "Nära passage +50" under it reads as recognition is for the playtest (question 3).

### N4. Computer ships fly stunts that nobody is told of; bot players in the Waves fly about one a minute

- **Measured (checked, 60 Waves matches).**
  - **Bot players:** 523 slings, 513 near passes, 143 laps, 1 curved shot: 1.05 stunts a ship-minute, against 0.92 on the planet duel levels. Every match had slings.
  - **Computer ships:** 289 slings, 160 near passes, 43 laps, 9 curved shots: 0.64 a ship-minute. By type: enemy fighters 275, drones 170, the minelayer 32 (20 of them laps: it flies a ring round the planet), the bomber 24.
- **Read.** `StuntScore.add` drops a slot after the players' (`StuntScore.java:37–39`), so these 501 stunts give no points and no text. They are recognised and sent as events all the same.
- **In the missions' script runs** no computer ship flew a stunt. Only Tjuven has any (three guards).
- **Assessment.** As decided (ADR 0070). The cost is N2's. Among bot players the Waves on Vågbrytaren are where stunts are most frequent. A person who flew as the bots do would see a text about once a minute.

### N5. In the missions: "Krökta skott" never gives a curved shot; a moving landing exists only in Kometen

- **Measured (checked).**
  - **Script runs, the player's stunts:** Övningen 2 slings and a lap (400 points); Samlaren a sling and 2 laps (500); Tjuven a sling and a near pass (150); Slungan, Snålskjuts and Budet a sling each; Kometen a landing on a moving body. Bogseringen, Krökta skott, Rivningen and Bärgning: none.
  - **Krökta skott:** 0 curved shots in the script's run and in all 1,100 chaos runs of every length, though the mission is won by nothing else than a shot bent round the planet.
  - **Kometen:** 141 landings on a moving body in 100 chaos runs. It is the only place in all my data where that stunt is told.
- **Why (read).** A curved shot counts only when it hits a ship (`Combat.java:451–459`; ADR 0070). Krökta skott's targets are a turret and a mast.
- **Assessment.** By decision, and ADR 0070 asks the customer about the lines (its question 6). A person who has just bent a shot round a planet into a turret, in a mission named for it, is told nothing; the same person is told "Slunga! +100" for flying past the planet. For the playtest (question 3).

### N6. What the chaos numbers show, and what they do not

- **The recount (checked).** All eleven counts are the builders': 100, 42, 0, 41, 100, 69, 55, 100, 8, 60, 3 at 60 s, and 3, 1, 0, 2, 3, 3, 3, 3, 3, 2, 2 in the quick run. Nothing differs on the final scripts. What differs is whose wins they are (D2).
- **They show:** no run of 8,844 met the test's lock rules, and every run ended.
- **They do not show** that a script recovers a mission, where the mission was over before the script flew:

| Mission | During 60 s of chaos | With shorter chaos |
|---|---|---|
| Snålskjuts | All 100 lost by the fuel goal at 2 to 8 s (median 5). The script flew no frame, at 60, 30, 20 or 10 s. | After 5 s: 56 already lost; of the 44 handed over the script won **0**: 31 fell into the giant (at 18 s, median), 13 drifted to the 150 s clock with 2.0 of the 2.5 units gone. |
| Tjuven | 71 seen, 20 out of lives; 9 handed over, 3 won. | After 5 s: 93 handed over, **47** won, 42 lost by the clock with all three lives and 67 fuel left, 4 seen. After 10 s: 40 of 74. |
| Krökta skott | 84 out of lives (2.76 of 3 lost on average), 4 won by the chaos; 12 handed over, 4 won. | After 5 s: 95 of 100; after 20 s: 92 of 99 handed over; after 30 s: 59 of 73. |

- **Read from this.**
  - **Snålskjuts has no second try for the script after any disturbance.** One life, 2.5 s of thrust, a fall of 35 s. A third of the keys' thrust uses the allowance in 5 s. This is the mission's idea (ADR 0073), and the test exempts it. The chaos run shows only that it ends.
  - **Tjuven's script loses half its runs after five seconds of disturbance, by waiting.** ADR 0076 says a glide that misses "drifts where the engine may not be used" until the clock; its test shows one miss that the script recovers. In 42 of 93 runs it did not. The data cannot say whether that is the script or the mission.
  - **Krökta skott kills a ship flown at random:** 2.6 of 3 lives in 60 s with keys alone, by the turret's sight and the planet. The script recovers when it gets the ship in time.
- **How long a lost run took (checked, 60 s of chaos).** Snålskjuts 5 s at the median; Tjuven 21 s; Budet 27 s; Krökta skott 35 s; Samlaren 49 s; Bärgning 59 s; Rivningen 91 s; Slungan 240 s (D1).
- **The script's own failures, ship in order.** Budet: of 97 runs handed over after 5 s, 11 broke the cargo and 4 ran to the clock. Bärgning: 20 of 76 after 60 s were ended lost by the mission's own event, a capsule in the star or gone; whether the chaos had already sent the capsules falling in those runs I did not trace. Kometen, Bogseringen and Övningen: 100 of 100 at every length but one Kometen run at 5 s.
- **Assessment.** No Obstacle: nothing locked. The counts are a measure of what the chaos destroys more than of what the scripts mend. A run-on like the soak's would say more: hand over only ships that are alive, fuelled and with the mission still winnable, and count those.

### N7. The scripted runs against their limits: the same margins everywhere; lives are never used; four missions cannot hurt a flailing ship

- **Measured (checked; the second table of section 2).**
  - **Three stars** are set at the script's time and fuel with a third added, in every mission: the script uses 61 to 78 % of the time and 65 to 76 % of the fuel. Two stars lie at 2.2 to 4.5 times the script's time.
  - **The clock** is 3 to 11 times the script's run: nearest in Bärgning (33 % used), farthest in Slungan and Krökta skott (9 %).
  - **The tank** never limits a clean run: 2 to 30 of 100 units. Fuel matters through the star limit, through Snålskjuts' goal (2.4 of 2.5 allowed, the tightest margin in the campaign) and when the afterburner empties it (D1).
  - **Lives:** no script loses one. With random keys alone for 60 s, the mean lost was 2.56 of 3 in Krökta skott, 1.88 in Samlaren, 1.17 in Tjuven, 0.64 of 2 in Rivningen, 0.17 in Slungan, and **0.00 in Budet, Bogseringen, Bärgning and Kometen**. In those four, three lives are never touched by either pilot.
  - **After 60 s of chaos a won run earned** one or two stars, never three, in all 578 wins.
  - **Top speed in the chaos:** 1,032 e/s (Rivningen, thrown by a wave), 909 in Samlaren. The cap is 1,500.
- **Assessment.** The limits are a machine's with one rule applied eleven times, as ADR 0073 and 0076 say themselves. They say nothing of whether a person can earn three stars: the script works its aim out and never errs. Krökta skott's 23 s and Slungan's 30 s are the shortest. For the playtest (question 4).

### N8. The soak still plays no mission, no Waves and logs no stunt; the slow chaos run writes nothing (W6 N7, continued)

- **What.**
  - `SoakTest` plays the five duel levels, as at W6. Aerobatics, Waves and the eleven missions are outside it. Every number of N3 to N7 came from probes outside the repository.
  - `matcher.jsonl` has no field for stunts, and a time-out still looks the same whether it would end at 190 s or never.
  - `ShippedMissionChaosTest` writes no report (D2).
- **What it would need:** per match, the stunts by kind; a Waves part; and for the missions a line a run with how it ended, when, and the ship's fuel and lives at the hand-over.

### N9. What I looked for and did not find

- No lock by the test's rules, no run still on at its limit, and no exception, in 8,844 mission runs.
- No failed step, NaN or ship in a wall in the soak (its own check: 0 problems).
- No Waves match still on at 1,800 s in 60 (W6 D1 and D2 were fixed before W6's gate; this agrees).
- No speed above 1,032 e/s in the missions (cap 1,500).
- No difference between the builds in anything I recorded in W6's modes.
- No cargo gone for more than the test's 30 s.
- No stunt told so often that it is noise: the shortest steady rate is one a ship-minute.

### Earlier findings at this commit

| Finding | Status at `eead394` |
|---|---|
| W6 D1, D2, D3 | Fixed before W6's gate (its gate report). Not tested again here, but 60 Waves matches all ended |
| W6 N1 to N6 (time-outs, bombs unused, steep difficulty steps, a lone player in the Waves, pickups ignored, 1,291 e/s under Klassisk) | Stand: the soak is identical (N1) |
| W6 N7: what the soak leaves out | Stands, and grows with the missions and the stunts (N8) |
| W5 D1, W6 D1: a dry ship the match does not bring back | Now in the missions (D1) |

## 5. What I could not check

- Whether the game is fun; whether a mission is fair, too hard or too easy for a person; whether the campaign's order rises.
- Whether a person can earn three stars anywhere. The limits come from a script.
- Whether the stunt texts please or distract. I counted events; I did not see the display.
- The client: the pause menu, a restart, the results. D1's "the pause menu ends it" is assumed.
- The missions under Klassisk. The probes play them as `ShippedMatches.setup` does.
- The step time with a mission on (N2).
- Whether Tjuven's losses by the clock after a short disturbance are the script's fault or the mission's (N6).
- W6's side of the soak's file comparison is another agent's file (N1); my own replay of W6 agrees with it.

## 6. Verdict

There is no Obstacle from telemetry. The soak shows no problem and is W6's own; nothing locked; W6's modes did not change.

- **D1 should be fixed or accepted by the customer before the gate.** It is the builders' open question 6 of ADR 0073, with numbers: after careless use of the afterburner a mission can leave the player nothing to do for up to 3 min 50 s.
- **D2 should be fixed in the wave:** the count, a written report, and the ADRs' wording. It changes no verdict on the missions.
- The notes need no action for this gate. N6 and N7 are for the human check; N2 and N8 matter for later gates.

## 7. Questions for the playtest

1. **Running dry (D1).** In Slungan, hold the afterburner until the tank is empty. What can you do then, and how long do you wait? Do the same standing on the planet in Krökta skott. Among the runs, 54 of 100 in Slungan drifted dry for 223 s at the median, and the only dry ships that won had first been destroyed.
2. **A second try (N6).** In Snålskjuts and in Tjuven, make one mistake early: a burn at the wrong time, a glide that misses. Can you still win, do you know that you cannot, and how do you get to try again? The script won 0 of 44 in Snålskjuts and 47 of 93 in Tjuven after five seconds of disturbance, and the rest mostly waited for the clock.
3. **The stunts on the display (N3, N4, N5).** Duel on Tvillingarna or Månringen, then fly the Waves. Do "Slunga! +100" and a near pass in the same breath read as praise or as clutter (85 % of near passes come with a sling)? Did you ever get the speed bonus without the text, or the text without the bonus (450 and 61 times among bots)? Did you fly a lap, and know why? In Krökta skott, did you expect points for the bent shot that the display did not give?
4. **Stars, clocks and lives (N7).** After each mission, note your time and stars. Is three stars within reach where the script has a third to spare on a machine's run (23 s in Krökta skott, 30 s in Slungan)? Did a clock ever press you (the script uses 9 to 33 % of it)? Did you lose a life in Budet, Bogseringen, Bärgning or Kometen, where random flight never did?
5. **Where the campaign bites (N6, N7).** Krökta skott (sixth) and Samlaren (seventh) cost a ship flown at random 2.6 and 1.9 of 3 lives in a minute; Rivningen, Bärgning and Kometen after them cost almost none. Does the order feel rising, and is Krökta skott's turret fair to someone who has not yet found the planet's shadow?

## 8. Reproducing the numbers

- **The soak:** `./gradlew soak`; compare `build/soak/matcher.jsonl` with W6's. `SoakFeatsProbe <out> 1000`, run from `ai/`, gives the same rows and `events.csv` (match, step, slot, kind, body or cause).
- **A chaos run:** `MissionProbe <out.jsonl> <seeds> <first seed> <chaos seconds>…` with `-Dfysix.assets=<assets>`; `0` seconds plays the script alone; `-Dprobe.quiet=true` leaves the explosions and stones out but draws them. The test's long run is `100 9000 60`; its quick one `3 20261203 20`.
- **One run:** the seed of a row is the test's own, so `Props.forAll(1, <seed>, …)` in a copy of the test plays it again.
- **Waves:** `WavesFeatsProbe <out.jsonl> 10`. Players are seeded `seed·10+slot`, enemies `seed·1000+slot`, as in `EnemyLadderTest`.
- **Step time:** `StepBench 5` on each build's classes.

## 9. What the numbers do not show

They show that W7 left W6's bot matches as they were; how often the simulation recognises each stunt when bots fly; how a machine's script and random keys end each mission, and by which rule. They do not show whether the game is fun, whether a mission teaches what it means to, whether a star limit is fair, whether a clock is felt, or whether a stunt's text is a reward. Those are for the playtest.

## 10. Programs and data

All in the session's scratchpad, outside the repository; it may be emptied on restart: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/telemetri-w7/`.

- `probe/`: `SoakFeatsProbe.java`, `WavesFeatsProbe.java` (package `ai`), `MissionProbe.java` (package `clientcore`); `probe6/`: the first two without the aerobatics, for W6. `bench/`: `StepBench.java`.
- `w6src/`, `w6classes/`: `git archive 183e4f0` of `format`, `sim`, `ai`, `testkit` and `assets`, compiled.
- `out/soak/`, `out/soak6/`: the replays on W7 and W6. `out/waves.jsonl`, `out/waves6.jsonl`.
- `out/missions/`: `script.jsonl`, `chaos60.jsonl` (and `chaos60b.jsonl`, the same again), `quick.jsonl`, `sweep.jsonl` (5, 10, 20, 30 s), `quiet.jsonl` (keys only, 20 and 60 s).
- `out/w6.jfr`, `out/w7.jfr`: the two profiles.
- Analysis: `an_feats.py`, `an_chaos.py`, `an_hand.py`, `an_clock.py`.
- In the worktree, not committed and ignored by git: `build/soak/`, `build/perf/`, `client-core/build/test-results/slowTest/`.
