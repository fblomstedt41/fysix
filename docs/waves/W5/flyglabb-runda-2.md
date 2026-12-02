# Flight-lab judge's report, W5 gate, round 2

Date: 2026-12-02. Commit reviewed: `90255f4` (`main`). Machine: Apple M1, macOS 26.2, OpenJDK 24.0.1.
Written by the review agent `flyglabb-domare`, in English at the customer's request. I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository, and it is not committed.

Round 1 is `docs/waves/W5/flyglabb.md` (at `e854ee2`). This round checks the answers in `8e9eb28` (H1, B5), `ebf5c69` (B3), `1e39b02` (B1) and `b8d480c` (B2), and looks for new faults those fixes made.

**Outcome: 0 Obstacles (Hinder), 4 new Defects (Brister, D1–D4), 9 Notes (Noteringar). Round 1's B4 and the rest of B5 are still open and wait for the customer.**

## Summary

| Round 1 | Now | How I know |
|---|---|---|
| **H1** A wrapping edge and a racer's return put a ship inside a wall; no check stopped it | **Fixed for the cases it named.** Both checks refuse all three of round 1's levels, and the game will not create them. Two narrower leaks remain, D1 and D2 below. Neither holds the gate. | run |
| **B1** The soft cap braked currents above 450 e/s and passes by gravity points | **Fixed.** Currents carry at their own speed. A pass by a gravity point leaves within 0.05 e/s of its entry speed. The fix leaves a loophole (N1). | run |
| **B2** The predicted path ignored drag, currents, the soft edge and the wrap | **Fixed in the simulation.** Over the whole 6 s it is 0 e from the path flown on every level where no wall or sling bonus intervenes. One new fault: the path is drawn as one line, so where it wraps it streaks across the field (D4). | run; the drawing read |
| **B3** A dry racer was sent back after 2 s even while coasting to its gate | **Fixed.** A coasting dry racer now finishes. A dry racer that never lands comes back by the lost-racer rule, unless it drifts slowly toward its gate (N2). | run |
| **B4** Scarce fuel is not scarce | **Unchanged.** The numbers are the same as in round 1. It waits for the customer's decision F. | run |
| **B5** The 200 e/s² fighter is assumed in three places | **Start check fixed.** It now weighs each pilot's load, and its limit matches where a ship can lift off. The editor's aids and the lab scene "Banans värld" are still at 200, waiting for the customer (ADR `0060` addendum says so). | run |

New faults I found:

- **D1.** The seam check looks one radius in from the edge. A ceiling whose top lies 6.5–12 e below a wrapping top edge makes the check look closed there, but ships and stones can still cross the seam. In my level a stone and a fighter came in 200 e deep inside the floor and stayed there.
- **D2.** A racer coming back at a gate pushes a racer that sits there 13 e aside. If a wall is within 19 e of the gate's centre, the pushed racer ends up inside the wall. The checks ask for only 6 e of room.
- **D3.** A gate where gravity is stronger than the laden engine passes both checks. A racer brought back there falls, crashes and is brought back, over and over, and the race never ends.
- **D4.** On Brunnen, a predicted path that crosses the wrapping seam is drawn with a line about 11,960 e long, back across the whole field.

Determinism holds:
- The lab passes 43 of 43 requirements and 6 of 6 guide values.
- Every chapter 21 guide value is unchanged.
- Every shipped level passes both checks.
- The racing bot finishes all five race levels, Solvinden included, under both rule sets.
- The same runs give the same state sums in two processes.
- Three 30-minute runs of a level with everything W5 added, each run twice, differ nowhere.

I cannot see the window, hear the sound or feel the controls. Two things are for the playtest: whether a 1,200 e/s ride on Solvinden can be steered through its gates, and what the streak in D4 looks like.

## 1. What I ran and what I only read

| What | How |
|---|---|
| The lab | `./gradlew labb` once, in the repository, as asked. I compared `rapport.md`, `matvarden.csv` and the five plots with my round-1 run. The plots are byte for byte the same as round 1's, so I did not render them again. |
| My own runs | I exported `git archive 90255f4` (format, sim, ai, lab, editor-core, assets) to my scratchpad and compiled it with `javac`. I recompiled all 26 of round 1's probes against it. Three of them use fields wider than the new limit of 200,000 e (`8cebcbd`); I reran them on 190,000 e. I also wrote 17 new probes, E13b and E15–E26. Each finding names the probe that showed it. Everything ran outside the repository. |
| Read, not run | The five commits' diffs. ADR addenda `0052` (two), `0054`, `0056` (two) and `0060`. The new tests in `LevelRulesTest` and `PredictionTest`. In the sim: `Respawns` (return and push-aside), `Mover.pushOutOfOverlaps` and `pushAwayFrom`. In the client and editor: `SceneBuilder.addPath`, `EditorCanvas` (the probe's line), `EditorModel.problems`, `ProbeWorld`, `GameData.checkPlayable`. Also the two rule files and `tuning.json`. |
| Not run again | E1Fuel and E3Duel (fuel, not touched by these commits), E11W4, E12Scene and E5Trace. `./gradlew perf` and the soak, which belong to the telemetry review. |

Each value below is marked: **run** if I ran it myself, **read** if I read it in the code, **computed** if I worked it out by hand.

## 2. Measured against expected

### The lab and chapter 21's guide values (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 43 of 43 requirements, 6 of 6 guide values | – | – |
| The lab's own check of two identical runs | 0 checkpoints differ | 0 | none |
| State sum of the lab's scripted flight, 120 s | `0x6b9b1d78a0b62c43` (round 1: `0xbcd8ad499a2aabfb`) | – | **Explained.** The sum mixes in every tuning value (`World.java` line 595), and `0990515` added `race.lostTime`. Every other row of the scene is the same, collision counts included. |
| Turn at half / full escape speed | 80.05° / 38.00° | about 85° / 40° | −6 % / −5 %, within 20 %, unchanged |
| Largest speed gain past the moon | 66.17 e/s | at most 240 | within, unchanged |
| Past a body standing still, speed out minus in | 2.86·10⁻⁷ and 1.93·10⁻⁷ e/s | 0 | none |
| Circular orbit at two surface radii, ten minutes | 599.5–600.5 e | within 5 % | within, unchanged |
| Pull | at most the surface gravity, 0 at the range | – | unchanged |
| A cannon hit on a fighter at rest | 2.22 e/s laden, 2.727 bare (E9b) | just over 2 | unchanged (round 1's N5 stands) |

### Round 1's findings, run again

| Point | Round 1 (`e854ee2`) | Now (`90255f4`) | Expected | Result |
|---|---|---|---|---|
| **H1** Wrapping cave with a floor along the bottom edge (E7Floor, E7Check) | both checks `[]`; the fighter 204.5 e inside the floor | game's check, editor's check and `Simulations.create` all refuse: "a ship: what leaves through the top at x = 0 comes in inside a wall at the bottom" | refused | fixed |
| **H1** Stone wrapping into a wall that touches the opposite edge (E7Stuck, E7Edge) | inside for 14,281 of 14,400 steps | refused, for the ship's radius and the stone's | refused | fixed |
| **H1** Gate centred on a 40 e buoy (E14Gate) | the racer placed inside it every time | both checks refuse it: "gates[ett] (where a racer comes back): inside or touching a wall" | refused | fixed |
| **B1** Current in open space after 60 s, drag 0.5 (E4Zones2) | 600 → 539.9; 1,200 → 899.4 | 300 → 300.0, 450 → 450.0, **600 → 600.0, 1,200 → 1,200.0** | the current | fixed |
| **B1** Solvinden's wind, stone from rest (E4Zones2) | at x 8,005: 897.3; x 96,000: 940.7 | x 5,006: 1,019.0 (still gaining); x 8,007: 1,153.7; then 1,170–1,250 all the way to x 96,002 (1,196.5) | 1,200 | fixed |
| **B1** Gravity-point pass, 3 points × 3 entry speeds × 5–7 offsets (E5Point) | speed out minus in as low as −112 e/s; a slow pass captured | between −0.05 and +0.02 e/s; no pass captured | 0 | fixed |
| **B2** Predicted 6 s path against the path flown, racing bot, Kanalen / Solvinden (E4Zones2, E19Pred, 20 samples each, both rule sets) | 599 / 1,569 e off on average, 1,123 / 2,296 at worst | **0.000000 e** at every point of every sample without a wall contact | 0 | fixed |
| **B2** Fighter at rest in a current, predicted against actual drift in 6 s (E4Rest) | predicted 0; drifted 2,082, 1,180, 4,483 and 4,778 e | predicted 2,082, 1,180, 4,918 and 4,778 e; drifted the same | equal | fixed |
| **B2** Across a wrapping seam, a soft edge with level drag, and a zone with current, pull, gravity point and body (E20Edges, both rule sets) | not covered before | largest gap 0 e, all four cases | 0 | fixed |
| **B3** Dry racer coasting at 450 e/s, 1,583 e short of the finish (E2Dry) | sent back 13,409 e at 32.00 s | **passes the finish at 33.53 s** | coasts home | fixed |
| **B3** Dry racer 600 e above Snålskjutsen's pad (E2Pad, E2PadDuel) | sent back after 2 s | Not sent back for being dry. It hits the pad at 7.26 s at 222 e/s, bounces and does not land. The lost-racer rule takes it back at 12.01 s. | – | Fixed as a rule. A fall of 600 e is too fast to land, which is physics, not the rule. |
| **B5** Start point pulling 173 e/s² (E13Lift) | both checks `[]`; the laden fighter cannot rise | Laden pilots: refused, "stronger than the ship's engine (163 e/s²)". Bare pilots: accepted, and they climb 984 e in 5 s. | refused for laden | fixed |
| **B5** Pulls of 160–201 e/s² × three loads (E13b) | – | Game's check: no load up to 200, brake and 4 bombs up to 165, afterburner and 4 bombs up to 163. Every accepted case lifts off; the closest climbs 108 e in 5 s. Editor's check: refuses from 164. | as the engine | fixed |
| **B4** Racing bot on Snålskjutsen, scarce (E1Race) | 81.6 s on 13.7 of 30 units | 81.6 s on 13.7 of 30 units; Klassisk 82.2 s on 13.0 | – | unchanged, still open |

### Shipped levels, racing bot and determinism (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Every shipped level against the game's check: lab rules, each mode, both rule sets, 1–4 players, 3 loads; 25 checks a level (E16Shipped) | no problems on any of the 11 | none | none |
| The same levels against the editor's check (E16Shipped) | no problems on any | none | none |
| Room around every shipped gate's centre (E18Clear) | at least 400 e at all 34 gates | at least 19 e (see D2) | none |
| Strongest pull at a shipped start point / gate centre (E13Ship) | 76.9 / 81.1 e/s² | below 163 | none |
| Racing bot, one racer, every race level × fuel as shipped, plenty and scarce × both rule sets (E1Race) | All 30 runs finish. Solvinden (unlimited): 109.7 s in both rule sets. | finishes | none. See N3 for Solvinden. |
| Four racing bots, every race level, both rule sets (E8Det) | All finish. Solvinden: 111 s under both; top speed 1,031 e/s under both (round 1: 933 under Modern). | finishes | none |
| E8Det in two processes: 5 race levels × 2 rule sets, and 5 duel levels × 2 fuel modes with seeded interruptions | 0 differences at 944 + 1,800 checkpoints; both processes print the same output, combined end sum `0x0386a0708c50eacd` | the same | none |
| E10Chaos: a level with every W5 feature, 30 min on each kind of edge, each run twice (the wrap version passes the new seam check) | 0 of 3 × 1,800 checkpoints differ. NaN 0. 0 ship-steps and 0 loose-object steps overlapping a wall or body. 140–155 ships destroyed per run. | the same; never inside | none |
| Springy, standard and sharp walls, 10 min (E6Wall) | unchanged from round 1; the springy wall keeps 501.281 e | no gain | none |
| Current 5,000 e/s, drag 10 (E9b) | the view shows 1,780 e/s; every step is held to 12.50 e; a 2 e wall is not passed | – | Round 1's N3 stands |

## 3. Obstacles (Hinder)

None.

## 4. Defects (Brister)

### D1. A wall just inside a wrapping edge hides an open seam from the check

**What (run, E15Slot and E15Sweep).**
- The test level is 6,000 × 4,000 e and its edge wraps.
  - A floor (y 0–200) and a ceiling run in from both side edges.
  - An open shaft (x 2,500–3,500) runs from top to bottom.
  - The ceiling's top is 9.6 e below the top edge.
- Both checks return `[]`. A stone sliding left over the ceiling crosses the top edge at x 2,250 and comes in at (2,250, 0.00), inside the floor. It stays there for 14,221 of 14,400 steps (120 s).
- A fighter starting in the slot gives 0.2 s of gas upward and comes in at (1,000, 0.24).
  - Modern: its centre stays inside the floor for 14,258 steps, up to 199.8 e below the floor's top.
  - Klassisk: the deadly wall destroys it at 6.76 s.
- I swept slot depths of 6.5–12 e against offsets of −12 to +12 e between the ceiling's ends and the floor's (E15Sweep). **33 of 300 slots pass the game's check.** They include the most natural drawing, a ceiling whose ends lie straight above the floor's, for every slot depth from 6.5 to 9 e. On a 10 e grid, no case I tried passes.

**Where.**
- `LevelRules.java` lines 217–274. `seam` tests the place `(t, h − r)` and its partner `(t, r)`. `open` asks for a radius of room there.
- A wall whose face lies between one and two radii inside the edge closes the test place. Yet a ship can still pass at the edge itself, with its centre between the wall and the edge.
- The object then comes in at y = 0 to v·dt (`World.wrap`, line 453), which is not the place that was tested.

**Why it matters.** FX_R04.19 says nothing remains inside a wall after a step. W5 exists so that people build levels, and the checks are what keep a level they build from breaking that rule. This is the round-1 fault in a narrower form.

**Why it is a Defect, not an Obstacle.** To get in, a ship must skim within a window of 0.5–3 e of the edge, or start in the slot. A slot needs a wall face 6.5–12 e inside the edge, which is off any 5 or 10 e grid. No shipped level has one.

**What would change it.**
- Also test the place on the seam itself, at 0 e in, for each side.
- Or test the band from the edge to one radius in.

### D2. A racer coming back at a gate pushes another into a wall

**What (run, E18Aside).**
- Two racers pass gate 1 and are then lost. The wall's face is 10 e from the gate's centre; the check asks for 6 e. Both checks return `[]`.
- The first racer comes back at the gate's centre and sits there at rest. When the second comes back, `pushAside` moves the first one 13 e (6 + 6 + 1) in +x.
  - Its centre lands 3 e inside the wall.
  - The push-out (N4) moves it on to 6 e inside, at x 20,016.
  - It stays there for 12 s, until the lost-racer rule takes it back.
- The two racers then take turns: each return pushes the other in. In 60 s the two centres were inside the wall for 2,882 and 2,400 steps.
- I got the same result with the wall 7, 10 and 12 e from the centre.

**Where.**
- `Respawns.java` lines 49–58 and 125–158. `pushAside` and `away` move other ships and loose objects a fixed distance, with no look at walls. A ship that sits exactly on the centre goes in +x (line 152).
- `LevelRules.java` lines 171–184 check the gate's centre for one ship's radius only.

**Why it matters.** It is round 1's second H1 path (the return at a gate) by another route. Several racers returning at the same gate at about the same time is the case the lost-racer rule was made for: a wind sweeping a pack past a gate (`banor-runda-2.md`, H3). It needs a wall within 19 e of a gate's centre, that is, a gate in a passage narrower than about 38 e. Every shipped gate has at least 400 e of room (E18Clear).

**What would change it.**
- Ask for 2·r + 1 + r = 19 e of room around a gate's centre for the largest ship.
- Or push aside only toward free room.
- The same applies to start points, but there the return first looks for another free start point.

### D3. A gate where gravity beats the engine traps a racer for good

**What (run, E17GatePull).**
- Gate 1 is 60 e above a sling body's surface: radius 500, surface gravity 250, so the pull at the gate is 199 e/s². That is above the laden fighter's 163. Both checks return `[]`.
- A racer passes gate 1 at 1.0 s. It cannot climb, falls onto the body and is lost, then is brought back at rest at gate 1, at 18.9, 37.1, 55.3 and 73.5 s and so on: 16 times in 300 s. **It never finishes.**
- Neither rule set has a time limit (`timeLimit: 0`). The race ends only when every racer is done (`Race.java` line 242).

**Where.**
- `LevelRules.java` lines 171–184 check a gate's place, but not the pull test that start points get (lines 155–167).
- ADR `0056`'s addendum says a gate is treated "like a start point". Its B3 addendum says "no racer can be stuck for good". This case contradicts both.

**Why it matters.**
- A gate skimming a heavy body is a natural design on a level built around slings. The chapter 21 sling body pulls more than 163 e/s² within 119 e of its surface (computed).
- Round 1's H1 asked for this test ("or whose pull is above the laden engine"), but it was not added.
- No shipped gate is affected; the strongest pull at one is 81 e/s².

**What would change it.** Apply the start points' engine test to gate centres in races, with the same laden engine.

### D4. A predicted path that wraps is drawn back across the whole field

**What.**
- Run (E21Streak): on Brunnen, a fighter 200–2,000 e above the bottom seam, falling at 250 e/s. Its 60-point path holds two points 11,955–11,972 e apart, one on each side of the seam.
- Read: the game draws the path as one polyline (`SceneBuilder.java` line 281, with `PATH_POINTS = 60`). The editor draws its probe the same way (`EditorCanvas.java` line 242). So a straight line will run from the seam across the field, most of it off screen.
- I have not seen it.

**Where.** The fault is in `SceneBuilder.addPath` (line 263) and `EditorCanvas` (line 242). `b8d480c` made it possible: the wrap is now in `Prediction` (correctly).

**Why it matters.**
- Brunnen is a shipped race level whose racers fall through its bottom seam.
- Modern, the standard rule set for races, shows the path.
- The editor's probe does the same on any wrapping level.

**What would change it.** Break the line where two points lie more than half the field apart. The image reviewer should look at it on screen.

## 5. Notes (Noteringar)

- **N1. The soft cap is off in any zone with any pull or current, and within any gravity point's range** (run, E25Pull).
  - A fall of 90 s under 35 e/s² ends at:
    - 555 e/s when the pull is the level's uniform gravity;
    - 1,500 e/s when the same pull is a zone over the field;
    - 1,500 e/s when the uniform gravity is joined by a field-wide "breeze" zone with a current of 1 e/s and drag 0.001.
  - So a builder can switch Modern's soft cap off with a zone that gives nothing, and the same pull behaves two ways.
  - `Zones.moves` (line 52) needs only drag above 0 and any current. `GravityPoints.inAnyRange` (line 21) ignores strength.
  - The hard cap still holds. The customer may prefer to spare only what the zone gives, for example by capping toward the larger of the soft cap and the current.
- **N2. A dry racer drifting slowly toward its gate is never taken back** (run, E22SlowDry).
  - In open space with no drag, a racer that runs dry at 8.8 e/s finishes after 2,273 s (38 min); at 51 e/s, after 390 s.
  - The lost-racer rule counts 1 e nearer in 12 s as progress (`Race.java` line 179). There is no input to give up.
  - A dry racer in orbit does come back (E22SlowDry b).
  - Running dry while slow in empty space is rare, but the player can do nothing until the race ends. This is the price of B3's fix. The customer may want a speed floor.
- **N3. On Solvinden, fuel slows the racing bot** (run, E1Race).
  - With the wind now at 1,200 e/s, the bot holds itself to at most 1,031 e/s.
  - With a 30-unit tank it runs dry and finishes in 89.6 s, against 109.7 s on unlimited fuel. A dry racer rides the wind faster than the bot flies.
  - Whether a human at 1,200 e/s can make Solvinden's 400 e gates is for the playtest (ADR `0054` addendum says the same).
- **N4. The push-out drives a centre that is inside a wall deeper in** (read; run in E18Aside and E15Slot).
  - `Mover.pushAwayFrom` (line 425) puts the circle one radius from the nearest edge point, in the direction from that point to the centre. When the centre is already inside the polygon, that direction points further in.
  - E18Aside showed it: the face at x 20,010, the centre pushed in to 20,013, then moved on to 20,016. That is why D1 and D2 last instead of being undone in the next step.
  - The direction should be reversed when the centre lies inside a wall.
- **N5. The predicted path leaves out the sling bonus** (run, E19Pred).
  - With no wall contact, the only remaining gaps are under Modern, on samples where a sling bonus fell: up to 278 e on Snålskjutsen and 170 e on Runt planeten. Under Klassisk, which has no bonus, the gap is 0.
  - This was there before W5. Snålskjutsen is built on slings, so the path is most wrong where its players look.
- **N6. The seam check costs time on large wrapping levels with many loose-object sizes** (run, E24Cost and E24b).
  - Shipped levels, warm: under 10 ms for the editor's whole check, as shipped or switched to wrap.
  - A 100,000 × 100,000 e wrapping level with 60 walls and 40 loose objects of distinct radii: 4.7 s for the game's check and 8.5 s for the editor's. At 200,000 e: up to 17 s and 35 s.
  - The editor checks again after every edit (`EditorModel.java` line 1084), and `Simulations.create` runs the check every time.
  - The probe world drops walls, so the physics aids are not slowed.
- **N7. A racer can come back inside a moon** (run, E26Moon).
  - A gate on a moon's path passes the checks: gates, like loose objects, may lie on a body's path (`LevelRules` lines 331–333).
  - In 100 returns, 4 placed the racer up to 99 e inside the moon. It was protected, survived, and was thrown off at up to 349 e/s.
  - Nothing stays inside.
- **N8. What the new checks do not cover** (read):
  - shots that wrap into a wall (ADR `0052` addendum says so);
  - bodies whose disc crosses a wrapping seam (round 1's N9 stands);
  - a pilot who takes a heavier load on a pad and then comes back at a strong start point (ADR `0060` addendum says so).
- **N9. The lab has no new scene.** Its numbers are the same as round 1's apart from the state sum.
  - It still has no current above 450 e/s, no pass by a gravity point, no wrap into a wall, no return at a gate, and no comparison of the predicted path with the path flown.
  - Round 1's N7 stands.
  - Round 1's notes N1, N3, N5, N6 and N10 are unchanged where I ran them again (Kanalen's currents 409.3 / 257.2 / 111.6 e/s; the cannon 2.22 / 1.63 e/s).

## 6. Not checked

- How the streak in D4 or a 1,200 e/s ride on Solvinden looks or feels.
- State sums on other operating systems.
- `./gradlew perf` and the soak.
- A person racing on scarce fuel.
- The editor's aids and the lab scene at 200 e/s² (B5's remainder). They are unchanged and wait for the customer.

## 7. The gate

The physics can pass the W5 gate now.

- **Round 1's Obstacle is gone.** The natural level that put a ship inside a wall is refused by both checks and by the game. So are round 1's stone and buoy cases.
- **B1, B2, B3 and the start check of B5 are fixed, and I measured each fix.**
  - Currents carry at their own speed, and a pass by a gravity point loses nothing.
  - The predicted path matches the path flown to 0 e wherever no wall or sling bonus intervenes.
  - A dry racer that coasts now finishes.
  - The start check limits each load where that load can lift off.
- **The fixes broke nothing I could find.** Every shipped level still passes both checks, the racing bot finishes every race level under both rule sets, Solvinden included, and the same runs give the same state.
- **The four new Defects should be fixed in this wave, or put off by the customer's word.** Each is a small change, and none touches a shipped level:
  - the seam test must also look at the edge itself (D1);
  - a gate needs room for a pushed racer (D2);
  - a gate needs the start points' engine test (D3);
  - the path's line must break at a seam (D4).
- **B4 (scarce fuel), the default load and B5's remaining aids** are decisions for the customer.
