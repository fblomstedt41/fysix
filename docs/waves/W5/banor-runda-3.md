# W5: review of the shipped levels, third round

**Reviewer:** level and mission critic (`banor`). **Date:** 2026-12-02. **Reviewed:** commit `90255f4` (`main`), in a clone of my own. For comparison I also ran `ebf5c69`, the commit just before the soft-cap change. **Platform:** macOS 26.2, arm64, OpenJDK 24.0.1. **Earlier rounds:** `docs/waves/W5/banor.md` (at `e393311`) and `docs/waves/W5/banor-runda-2.md` (at `e854ee2`).

Severity: **Obstacle** (Hinder: the gate must not be passed), **Defect** (Brist: to be fixed in the wave), **Note** (Notering).

## Verdict

**0 Obstacles, 2 Defects, 5 new Notes.**

- **H3 is fixed. I checked it by running races.** A racer that passes beside a Solvinden gate is brought back to its last gate about 12 s after its closest pass. That happened at every gate I made it miss (gates 2, 3, 4 and 5), and the race then finished. Round two's locked run (disturbed seed 10) now finishes in 149.6 s. A racer driven at full thrust toward the wind's end is brought back at x 95,660, before it gets there.
- **B7 is fixed for gate 7.** Every line from gate 6 into the rapids now crosses gate 7: the inside, the middle and the outside. The race ends in 99.7–112.3 s.
- **The same trap is still at gates 4 and 6 (new Defect B8).**
  - On gate 6: a racer who flies the middle channel's lower calm lane misses it.
  - On gate 4: a racer who cuts the inside of the east bend misses it.
  - The lost rule rescues both, so the race no longer locks. But each costs 23–35 s on a 103 s race.
- **B1 (the camp on Bastionerna) stays open.** It is left to the playtest.
- **No race locked.** I ran about 1,800 races: five levels, both rule sets, one to four racers, the bot left alone, knocked off its line, after random input, and on scripted lines.
  - Every run in which the shipped racing bot flew after the disturbance finished. The runs that did not finish were all flown to the end by a driver of mine: an idle racer, my copies of the bot at other speeds, or a script that kept aiming beside a gate.
  - The bot also finishes from rest at every gate of every level, under both rule sets. That is the state the lost rule and the dry rule leave a racer in.
- **12 s is a sensible `race.lostTime` on all five levels.** On its normal line the bot never goes more than 6.3 s without coming nearer its gate; that is on Brunnen.
- **The rule sometimes takes back a racer that is on its way back to its gate.**
  - In my runs that was 1 of 70 near misses, and some racers that had been knocked far off.
  - The player gets no warning that it is about to happen (N16).
- **The soft-cap change hardly touches these levels.**
  - Kanalen is unchanged to the hundredth of a second, because no current there is faster than the cap.
  - On Solvinden the bot is 1.6 s faster under Modern, so Modern now equals Klassisk.
- **Both levels are still raceable.** But on Solvinden a racer that is put into the wind and then touches nothing finishes in 78.4 s, 31 s ahead of the racing bot (N15). That was already true before this change.

## How I checked

**Checked** (run, read or looked at by me):

- **Reading.**
  - The commits `0990515`, `ebf5c69`, `1e39b02`, `8e9eb28` and `b8d480c`, with their addenda to ADR 0052, 0054, 0056 and 0060.
  - `Race.java` (the lost rule and the dry rule), the `stillDry` call in `World.step`, `Respawns.comeBack`, `SpeedLimits`, `Pads.walls`, the HUD lines in `GameView` and `AudioDirector`.
  - `ShippedLevelsTest`, and the race-level parts of the playtest protocol `docs/waves/W5/spelprov.md` (lines 165–190).
  - Since `e854ee2` only `kanalen.json` (gate 7), `gruvan.json` (pads gain `equipment`) and `tuning.json` (`race.lostTime`) changed under `assets/`.
- **The builder's tests, rerun in my clone** with `--rerun --no-build-cache`. All pass:
  - `RaceTest` (13), `LevelRulesTest` (12), `PredictionTest` (5), `ShipControlTest` (16);
  - `EquipmentTest` (7), `LevelWorldTest` (16), `CheckTest` (14);
  - `RaceBotTest` (1), `GravityRolesTest` (7), `MatchDeterminismTest` (2), `ShippedLevelsTest` (3).
- **The simulation's check.** `Simulations.check` gives no problems for all 76 combinations: every level including the flight lab's, both rule sets, each mode the level offers, and 1–4 racers or 2–4 duellists.
- **The editor's check.** `LevelCheck.check` gives 0 problems for each of the eleven files under `assets/levels`, each opened with `LevelDocument.open`. I did not open the editor's window.
- **Probes.** These are tests I wrote in my clone; they are not in the repository.
  - Sources: `ZzR3Probe.java` and `ZzR3Probe2.java` (in `ai/src/test/java/net/force2dev/fysix2/ai/`) and `ZzR3Check.java` (in `editor-core/src/test/...`), all in the clone under `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/r3/`.
  - Output: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/banor-r3/out/`.
  - Each probe keeps its own copy of the lost rule, to tell a lost return from a dry one and to measure how long a racer goes without coming nearer. The copy reached 11.99–12.00 s every time the game's rule fired.
  - What the probes cover:
    - the racing bot alone and four at a time;
    - 40 runs per level and rule set with the bot knocked off its line once, the same seeds as round two;
    - 15 four-racer races per level and rule set, each racer knocked once;
    - 30 runs per level and rule set of random input for 1–25 s, then the bot, the same seeds as round two;
    - the bot coming back at rest at every gate;
    - scripted misses of Solvinden's gates;
    - Kanalen's lines through the bends;
    - near misses of every gate where the water beside it is open;
    - copies of the bot at 60–1,500 e/s;
    - Brunnen's fall through the edge;
    - waiting at the start;
    - full throttle down Kanalen's upper channel;
    - idle racers on Solvinden.
- **Round two's probes, rerun unchanged** at `90255f4` (output in `banor-r3/out-r2probes/`). These include the H3 and B7 probes.
- **Before and after the soft cap.** The bot's races, Solvinden's idle and miss probes, and Kanalen's full-throttle probe, run at `ebf5c69` as well (output in `banor-r3/out-pre/`).

**Inferred, not run:**

- Passing beside Solvinden's gates 4 and 5 in the 100 e gaps next to the planets, or beside the finish, is rescued in the same way. My scripts went through those gates instead of past them, so I measured only the open-water side of each gate.
- Brunnen's 50 e slits beside its gates: my steering was not precise enough to pass through them.
- Anything about how a person experiences the lost rule. No person flew any level.

## The second round's findings, one by one

| Finding | Fix | Holds? | Evidence |
|---|---|---|---|
| **H3** Solvinden can lock | The lost rule (`0990515`) | **Yes** | Below and in `wind.txt`, `disturbed*.txt`, `flail.txt` |
| **B7** Kanalen's gate 7 | Gate 7 moved to x 1,700, 1,600 wide (y 600–2,200) | **Yes, for gate 7** | Below; but see B8 |
| **B1** Bastionerna's camp | Left to the playtest | **Open** | See B1 |
| **N10** dry rule takes back a glider | A dry racer counts only while landed (`ebf5c69`) | **Yes** | See below |
| N11, N12, N13 | Not addressed | Unchanged | Files and code unchanged |
| **N14** tests guard the letter of the fixes | — | Still true; see N19 | `ShippedLevelsTest.java` 127–160 |

**H3 in detail** (both rule sets alike unless stated):

- **Scripted misses.** I flew the bot to each gate, then steered beside it. Every run took a lost return 10.1–10.2 s after the script ended, which is about 12 s after the closest pass. The racer was then 10,000–15,700 e downstream. It came back at the previous gate, and the bot finished:

  | Missed | Where | Race time | Without the miss |
  |---|---|---|---|
  | Gate 2 | north, y 11,400 / south, y 8,600 | 143.3 / 143.0 s | 109.7 s |
  | Gate 3 | north / south | 150.4 / 150.8 s | 109.7 s |
  | Gate 4 | south | 150.4 s | 109.7 s |
  | Gate 5 | north (the script ends at x 81,652, y 11,417) | 150.4 s | 109.7 s |

  So a miss costs 33–41 s.
- **Gate 5 missed, then other inputs.**
  - Then idle: 140.0 s.
  - Then full thrust east: 139.3 s (Modern) or 134.0 s (Klassisk). At the lost return the racer was at x 95,660, still short of the wind's end at x 97,000. So the round-two lock, a bot parked at the wind's end, can no longer arise.
- **Round two's exact H3 script** (`ZzR2Probe2.windEastEnd`) now crosses x 80,000 at y 10,956, inside the gate, and finishes in 108.7 s. With today's speeds it no longer misses. That is why I wrote the misses above afresh.
- **Round two's locked disturbed run** (seed 10: 3.7 s of thrust toward 306° at 66.7 s):
  - The bot passes under gate 5 at about y 9,300.
  - It is brought back at gate 4 at 103.5 s.
  - It finishes in 149.6 s (Modern) or 149.0 s (Klassisk). Every Solvinden run the bot flew, about 400, finished.
- **Random input, then the bot.** All 60 runs finished: 30 per rule set. In round two, 3 of 60 locked.

**B7 in detail:**

- **Round two's probe, rerun unchanged** (`canal7.txt`): the inside cut at y 2,150, then the bot, idle, thrust west or thrust north-west. All 8 runs finish, in 99.7–112.3 s.
- **The pinned-and-let-go case** (`canal-pinned.txt`) finishes too. The racer takes gate 7 on its way into the rapids, so it can no longer be pinned past an untaken gate.
- **My new lines:** inside (y 2,150), middle (1,400) and outside (700). All take gate 7, then 8 and 9, and finish in 99.7–110.2 s.

**N10 in detail:**

- The dry rule now fires only for a racer that sits landed with an empty tank (`World.java` line 272).
- In all my runs on shipped levels it never fired. Every dry racer that got stuck was drifting, pinned or resting tilted, and the lost rule brought it back after 12 s.
- **Examples:**
  - on Kanalen, 20 of the 22 lost returns in the random-input runs under Modern: racers pinned dry against the east bend's rubber by the upper current;
  - on Snålskjutsen, all 50 lost returns in the random-input runs, every one with an empty tank;
  - one resting against a pad's end (N18).
- Round two's dry-slow probe, rerun: Snålskjutsen's dry racers came back 0.89–47.5 s after the tank emptied, instead of the fixed 1.99 s of round two. So a dry glider now flies on.
- **That probe's other results are artifacts.** On the levels with larger tanks it now reports unfinished runs. The cause is the probe itself: it burns fuel in place to empty the tank, the lost rule refills the tank after 12 s, and the probe starts burning again.

## The race levels

Times are the race time in seconds, including penalties. "Lost" counts lost returns and "dry" counts dry returns. "Longest no-nearer" is the longest the racer went without coming nearer its next gate.

| Level | Bot alone (M / K) | Bot ×4 (M / K) | Bot: deaths, dry, lost | Longest no-nearer, bot | Knocked once, 40 runs (M / K): finished, slowest, lost | Random input, 30 runs (M / K): finished, slowest, lost |
|---|---|---|---|---|---|---|
| Runt planeten | 35.93 / 36.07 | 35.81–36.68 / 35.94–36.75 | 0, 0, 0 | 0.09 s | 40/40, 50.6, 0 / 40/40, 50.7, 0 | 30/30, 86.4, 15 / 30/30, 75.4, 1 |
| Snålskjutsen | 81.62 / 82.21 | 81.39–81.80 / 82.02–83.23 | 0, 0, 0 | 2.24–3.43 s | 40/40, 117.7, 1 / 40/40, 119.8, 2 | 30/30, 136.6, 29 / 30/30, 131.7, 21 |
| Kanalen | 102.63 / 102.63 | 102.31–103.66 (both) | 0, 0, 0 | 0.07 s | 40/40, 110.3, 0 / 40/40, 130.1, 0 | 30/30, 180.2, 22 / 30/30, 141.2, 1 |
| Brunnen | 131.51 / 131.51 | 131.84–133.35 (both) | 0, 0, 0 | 3.73–6.30 s | 40/40, 140.4, 0 / 40/40, 156.1, 0 | 30/30, 192.5, 18 / 30/30, 172.9, 1 |
| Solvinden | 109.68 / 109.68 | 109.66–109.68 (both) | 0, 0, 0 | 0.09 s | 40/40, 149.6, 1 / 40/40, 149.0, 1 | 30/30, 174.8, 24 / 30/30, 148.1, 21 |

- **Four racers, each knocked once.** I ran 15 races per level and rule set, 150 races in all. Every race ended and all 600 racers finished. There were 20 lost returns and no dry returns. The slowest racer took 214–216 s, on Brunnen.
- **Dry returns: 0 in every run above.** In round two the random-input runs had 186.
- **Under Klassisk** the random-input runs mostly end in deaths, because every wall kills, so they need few lost returns.

**Runt planeten** (race, sling). *Notes N11 and N16.*
- Unchanged from round two, to the hundredth of a second.
- From a near miss of any gate, the racer comes back by itself in 4.5–14.1 s and the lost rule does not fire.
- Several lost returns in the random-input runs (9 of 16) and in the four-racer runs (all 5) took a racer that was heading back to its gate at the bot's full speed (N16). The last gate is close here, so each costs the 5 s penalty and a short re-fly. I did not measure them one by one.

**Snålskjutsen** (race, scarce fuel, sling). *Notes N16 and N18.*
- Unchanged for the bot.
- The lost rule now does the dry rule's old work: 50 lost returns in random-input runs, all with an empty tank.
- One knocked run under Klassisk (seed 27) was taken back while 1,118 e from gate 3 and closing on it at 257 e/s.

**Kanalen** (race, no gravity). *Defect B8; Note N19.*
- The bot is 2.9 s faster than in round two (105.5 → 102.6 s) because gate 7 moved. The soft-cap change made no difference here: `ebf5c69` gives the same times.
- Full throttle down the upper channel tops out at 449 e/s under Modern, at both commits. The ship hits the east bend's rubber at 450 e/s and loses its shield and 68 of 100 hull. Under Klassisk it hits at 493 e/s and dies, as every wall kills.
- The four start slots finish within 1.35 s of each other, the same spread as in round two (105.18–106.54 s then).

**Brunnen** (race, resource, wrapping edge). *Note N12.*
- Unchanged.
- Falling through the bottom edge from gate 4 to gate 5 is counted as coming nearer, as `0990515` says. At 300–700 e/s the race takes 103.4–110.8 s with no lost return, and the longest stretch without coming nearer is 0.15 s.
- The longest stretch on the bot's own line is 3.7–6.3 s, while it climbs round gate 5 to enter it from above. That is about half of 12 s.

**Solvinden** (race, 100,000 e, obstacle). *Note N15.*
- H3 is fixed (above).
- The four bots finish within 0.02 s of each other.
- The soft-cap change took 1.6 s off the bot under Modern (111.28 → 109.68 s). Most of the wind band already lay inside some planet's range, where the cap never braked. By the file's ranges, only x 2,000–8,356 and 93,629–97,000 on the centre line lay outside every range; I computed this and did not measure it.

**The duel levels** are unchanged except for Gruvan's pads, which now also offer `equipment`. They pass both checks. I did not run them again.

**Missions.** None ship before W7. The race gates still run 1…n without gaps on all five levels. FX_R07.13 still does not apply, because no game level has a loose object. The flight lab's stone is not on a game level.

## Is 12 s a sensible `race.lostTime`?

**Yes, on all five.** It never touches the bot's normal race, and it ends every stuck case I made. The table gives the margins and the false alarms. "Taken back while heading for its gate" counts lost returns in the knocked, four-racer, random-input and near-miss runs where the racer was closing on its gate at more than 50 e/s.

| Level | Longest without coming nearer: the bot (my copies at other speeds) | Near misses: came back by itself / taken back | Taken back while heading for its gate | What a lost return costs |
|---|---|---|---|---|
| Runt planeten | 0.09 s (60–450 e/s: ≤ 1.13 s) | 25 / 0 | 14 | 5 s plus a short re-fly |
| Snålskjutsen | 3.4 s (100–450 e/s: ≤ 3.4 s; the 60 e/s copy wedged, N18) | 23 / 0 | 6 | 5 s plus re-flying up to 4,500 e |
| Kanalen | 0.07 s (160–450 e/s: ≤ 0.07 s; 60–100 e/s stall at gate 5) | 15 / 1 (gate 4, 450 e/s: +21.8 s) | 1 (that near miss); also both of B8's gate-4 lines | 23–35 s in B8's lines |
| Brunnen | 6.3 s (100–450 e/s under Modern: ≤ 5.1 s) | 6 / 0 | 5 | small: the last gate is near; a full fall to retry takes longer than 12 s anyway |
| Solvinden | 0.09 s (60–450 e/s: ≤ 0.16 s) | — (no way back upwind) | 14, all behind the start line coming back to gate 1 | 33–41 s, of which 12 s is drifting away |

- **Near misses.** I passed each gate 60 e beyond one end, at 260 and 450 e/s, wherever the water there is open, and then let the racer come straight back. It took the gate 4.5–14.1 s after the miss, at a cost of 3.4–14.5 s, in 69 of 70 cases. The clock restarts as soon as the racer comes back within its closest pass, so even recoveries longer than 12 s are spared.
- **Waiting at the start.** A racer that stands still at the start for 12 s is "lost" too. It is put back on its start point with 5 s added, and again every further 12 s:

  | Level | Waited | Race time |
  |---|---|---|
  | Runt planeten | 13 s | 53.9 s (35.9 + 13 + 5) |
  | Solvinden | 13 s | 127.7 s (109.7 + 13 + 5) |
  | Snålskjutsen | 11 s | 98.6 s: the planet pulls the idle racer away from gate 1 |
  | Kanalen | up to 25 s | no penalty: the current carries it toward gate 1 |

  This is harmless but unexplained (N16).
- **A racer that can never pass a gate loops for ever.** It is taken back every 12 s, or dies every few seconds under Klassisk.
  - The shipped bot never did this on a shipped level. It finished from rest at all 33 gate-and-level starts under both rule sets.
  - My slower copies of it did: at 60–100 e/s on Kanalen in front of gate 5, against the counter-current, and at 60 e/s on Snålskjutsen against a pad's end (N18).
  - For a person, this means a racer who never manages a gate keeps a race on time open. That is the open decision about a time limit (decision I), not a fault of a level.

## Findings

### B8 — Defect. Kanalen: the inside of the east bend misses gate 4, and the lower calm lane misses gate 6 (B7's pattern at two more gates)

- **What.**
  - **Gate 6** (`västra-kröken`, `kanalen.json` line 378) is a line at y 3,500, x 450–1,550, crossed downward.
    - The west bend's throat lies lower, at y 3,200, between `kanten-väst` (x ≤ 400) and the corner of `vallen-nedre` at (1,600, 3,200).
    - The middle channel's lower calm lane is y 3,200–3,600; the counter-current covers only y 3,600–4,400. The description advertises "lugnvatten längs kanterna".
    - A racer who flies that lane below y 3,500 and turns down into the throat never crosses the gate's line.
  - **Gate 4** (`östra-utfarten`, `kanalen.json` line 362) is a line at x 7,900, y 3,300–4,700, crossed westward.
    - The east bend is x 7,400–8,600, and the middle channel opens to it west of x 7,900. `vallen-övre` ends at x 7,400.
    - A racer who comes down the inside of the bend, west of x 7,900, enters the middle channel without crossing the line.
- **Measured** (`canal-lanes.txt`), the same under both rule sets:

  | Line | What happens | Race time | Cost |
  |---|---|---|---|
  | Lower lane at y 3,350 or 3,450, then into the throat | Misses gate 6. Carried into the rapids, back at gate 5 by the lost rule | 137.1–137.4 s | +35 s |
  | Lower lane at y 3,550 | Takes gate 6 | 103.5 s | — |
  | Down the east bend at x 7,550 or 7,750 | Misses gate 4. The bot turns back east, but the lost rule takes it back to gate 3 while it closes on gate 4 at 207–216 e/s, 1,800 e away | 126.0–127.4 s | +23 to +25 s |

  The bot's normal race is 102.6 s.
- **The narrower slits.** Gate 5 leaves 100 e of open water at each bank (y 3,200–3,300 and 4,700–4,800). Passing at y 3,250 misses it; the bot came back for it in 121.5 s (+19 s). Gate 4 has the same 100 e slits, and gates 3 and 6 have 50 e slits at their ends. With a ship radius of 6 e, a racer who hugs a wall fits through them.
- **Why it matters.**
  - Gate 6's miss is B7 again: a racer swept into the rapids past a gate it never took. It no longer locks, only because of the lost rule.
  - Both lines are where a racer naturally flies, on the inside of a bend and in the calm water the description points to.
  - A third of a race is lost, and nothing on screen says why (N16).
  - Round two's fix principle was that every route between two gates must cross the gate. The new gate 7 meets it; gates 4 and 6 do not.
- **Fix, tried in my clone only.** I moved gate 4 to (7,350, 4,000), 1,600 wide, spanning the middle channel's mouth bank to bank. I moved gate 6 to (1,000, 3,000), 1,200 wide, spanning the throat. Then (`canal-suggested.txt`):
  - the start check passes;
  - the bot finishes in 98.1 s alone and 97.8–99.2 s four at a time, under both rule sets;
  - both trap lines take the gates and finish in 100.9 and 99.5 s.

  The test should then check that no open water leads past a gate (N19).

### B1 — Defect, open. Bastionerna: the camp under a shield (left to the playtest)

- **Status.** `bastionerna.json` and the duel code are unchanged since the first round.
- **The soft-cap change** now spares the four shields' 1,600 e ranges. I expect that to change only speeds gained from their push, not the camp's protection, but I did not measure it.
- **Round two's conditions stand:**
  - It needs two people. The protocol still says "Alone, skip the camp" (`spelprov.md` line 217), and skipped is not passed.
  - Agree in advance what a failure means.
  - The bot never camps.

### N15 — Note. Solvinden: a racer that only drifts with the wind wins, and the planets bite only off the centre line

- **Measured** (`wind-idle.txt`). The start points lie at x 1,500, 500 e before the wind begins, where nothing moves a ship; a racer that never touches the controls there just stands still and is taken back every 12 s. So I placed the racer at rest at x 2,500, inside the wind, at each height, and left it alone. Under both rule sets:

  | Starts at y | What happens | Race time |
  |---|---|---|
  | 9,400–10,000 | Takes all six gates unaided | 78.4 s |
  | 8,600–9,000 | Misses gate 2, one lost return | 109.0 s |
  | 10,200–10,600 | Pulled off gate 3, one lost return | 114.3 s |
  | 11,000–11,400 | Destroyed once on `glöden` | 97.7–98.1 s |

  The racing bot takes 109.7 s. It brakes against the wind toward its 260 e/s cruise and cannot get below about 860 e/s. Thrusting with the wind (my copy at 1,500 e/s) gives 69.5 s (Klassisk) or 81.0 s (Modern).
- **This is not new to this round.** At `ebf5c69` the idle race was 79.8 s and the bot 111.3 s under Modern. Klassisk never had the cap.
- **Why it matters.**
  - The description says that whoever takes the gate next to a planet without steering away is pulled toward its surface. That is true off the centre line, and not on it.
  - Against bots, a human who gives one push into the wind and then lets go wins by about 30 s (inferred: my racer started 1,000 e further on).
  - Between two passive players, the start height decides: the heights of start points 1 and 2 (y 9,400 and 9,800) lead along the free line, those of 3 and 4 do not. For players who steer it does not matter, and the four bots finish within 0.02 s.
- **Judgement.** Whether the obstacle is felt is FX_R01.08's question for the playtest. I suggest the playtest also tries one race that only pushes into the wind and then lets go. Whether the race bot should ride the wind is the customer's call; it is "a proof that every race can be finished, not an opponent" (`RacingBot.java`).

### N16 — Note. The lost rule is invisible to the player

- **What.**
  - When a racer is brought back as lost (or dry), the client plays the respawn sound (`AudioDirector.java` line 183), and the ship jumps to its last gate.
  - The HUD's race line `Port {0} av {1}   Tid {2} s` (`sv.json` line 140) jumps by 5 s.
  - No text says why, and nothing warns while the 12 s run. `hud.respawn` is shown only for a destroyed ship (`GameView.java` lines 677–681).
- **Measured.**
  - The rule took back racers that were heading for their gate in:
    - 1 of 70 near misses;
    - 1 of 5 lost returns in the knocked-once runs;
    - 8 of 20 in the four-racer runs;
    - 30 of 153 in the random-input runs (14 of them racers behind Solvinden's start, coming back).
  - The rule also adds 5 s to a racer that waits 12 s at the start.
- **Why it matters.** A racer recovering from a near miss cannot see the clock running, and cannot tell a lost return from a fault. A newcomer on Kanalen's B8 lines is moved back a gate without knowing why.
- **Suggestion.**
  - A HUD line such as "Tillbaka till port N om X s" once the clock passes half its time, and a word on the event.
  - Or a rule that stops the clock while the racer is closing on its gate. It would still end every orbit, because the time spent moving away adds up.

### N17 — Note. The playtest protocol describes the old dry rule and does not mention the lost rule

- `spelprov.md` line 171 says a dry racer "come[s] back at your last gate 2 s later". Since `ebf5c69` that holds only for a racer sitting landed. One that drifts or rests tilted waits until it has come no nearer for 12 s.
- Line 186 says the planets "pull you in if you do not steer away". N15 shows that this is not so on the centre line.
- Nowhere does the protocol say that a racer who comes no nearer its gate for 12 s is moved back with 5 s added.
- Since the customer judges FX_R01.08 and the races partly from this text, it should match the build. The Kanalen part could also ask whether the player missed a gate in a bend (B8).

### N18 — Note. Snålskjutsen: the pads stand 26 e proud of the planets, and a racer resting against one is not "landed"

- **What.** A pad is a 20 e thick wall whose top is at its y (`Pads.java` lines 30–45). `tanken-öster` spans x 8,400–8,600 at y 3,945–3,965. The planet's surface at x 8,600 is at y 3,938.7, so the pad's end is a step of about 26 e.
- **Measured** (`slow-snal.txt`).
  - My 60 e/s copy of the bot skimmed the planet's top westward and stopped against the pad's east end at (8,610, 3,943).
  - With an empty tank it sat there, not landed, for 12 s, and the lost rule took it back. The dry rule did not fire.
  - With fuel, its own thrust wedged it against the step until the lost rule fired, and it did the same after every return, so the race never ended.
  - The shipped bot never goes there.
- **Why it matters.** It is small. But this is the spot a slow, fuel-saving racer reaches, and a dry racer resting there waits 12 s rather than 2 s. The same holds for the west pad, by symmetry; I did not run it.

### N19 — Note (N14 continued). The canal test still cannot see gates 4 and 6

`inTheCanalEveryGateInACurrentSpansItFromBankToBank` (`ShippedLevelsTest.java` lines 127–160) checks only gates inside a current's bounding box, and only against the zone's edges, not the banks.

- Gate 4 (x 7,900) lies outside the counter-current's box (x 1,600–7,400).
- Gate 6 is not an across-the-channel gate in its terms.
- Gate 5 passes because it reaches the zone's edges (3,600 and 4,400), not the banks (3,200 and 4,800).

A test that flood-fills the open water and asks whether the previous gate can reach the next one without crossing it would catch B7, B8 and the slits on every race level.

### Carried over, unchanged and not run again

- **N1, N2** (Gruvan), **N4, N9** (Bastionerna), **N5** (Kanalen's currents look alike), **N7** (no pads on the W3 duel levels), **N8** (texts), **N11** (Runt planeten's sling is small), **N12** (Brunnen's camera at the wrap) and **N13** (descriptions only in Swedish). Their files and code are unchanged.
- **N3** (Solvinden: nobody can fly upwind; the wind arrow; the coarse radar). Upwind no longer matters for finishing, since the lost rule brings a racer back. The rest is unchanged.

## Requirements touched

| Krav | Verdict |
|---|---|
| FX_R09.05 | **`klar` holds.** Gates in order; a destroyed racer back at its last gate with the penalty; best time kept. The lost return is an addition, and it works in my runs. The dry return never fired on a shipped level in my runs; its test (`RaceTest`) passes. |
| FX_R09.01.02 | **`klar` holds.** The racing bot finishes every race level under both rule sets, alone and four at a time, and from rest at every gate. |
| FX_R09.11 | **`pågår` is right.** All eleven files open as `LevelDocument`s, and the game's and the editor's checks pass. B8 is a fault of one level's gates, not of the count. |
| FX_R01.08 | **`pågår` is right.** N15 adds a measurement for the playtest on Solvinden. |
| FX_R03.09 | **`pågår` is right.** The dry rule now waits for a landing (N10 closed); scarce fuel is otherwise unchanged. |

## What only a playtest can decide

- **Kanalen.** Whether a player flies the lower calm lane or the inside of the east bend, and misses gate 6 or 4 (B8).
- **The lost rule.** Whether being moved back without warning feels fair (N16).
- **Bastionerna.** Whether two people can break a camp (B1). Skipped is not passed.
- **Solvinden.** Whether the planets feel like an obstacle, and what a race shows when the player only drifts with the wind (N15).
- **What cannot be measured at all:** whether anything is fun, readable or fair to a human. I cannot judge that.

## Verdict for the gate

The second round's Obstacle is gone. I checked it in runs, not in the code:

- no race flown by the shipped racing bot locked, in about 1,800 runs on the five race levels, under both rule sets and with one to four racers;
- every miss I forced on Solvinden was brought back and finished;
- the racing bot finishes from rest at every gate;
- both checks pass on every shipped level.

From the level side, nothing stops the gate. Two Defects remain for the wave:

- **B8.** Kanalen's gates 4 and 6 can be missed on natural lines, at a cost of 23–35 s. A two-gate change, tried in my clone, closes it.
- **B1.** Bastionerna's camp, which only the two-person playtest can settle.

The 12 s limit is sound on every level. It should be shown to the player (N16), and the playtest protocol should be brought up to date before the customer plays (N17).
