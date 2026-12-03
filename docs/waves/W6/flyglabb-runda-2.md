# Flight-lab judge's report, W6 gate, round 2

Date: 2026-12-03. Commit reviewed: `f09a0e5` (the fixes `9299d37..f09a0e5`, merged as `caaffaa`). Machine: Apple M1, macOS 26.2, OpenJDK 24.0.1. The machine was shared with other runs during the review (load average 40–93).
Written by the review agent `flyglabb-domare`, in English. I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository, and it is not committed.

**Outcome: 0 Obstacles (Hinder), 1 Defect (Brist), 10 Notes (Noteringar).**

## Summary

Round 1's findings, run again the way I measured them then:

| Round 1 | Now | Verdict |
|---|---|---|
| **H1** A wave's ship pushes a ship into a wall; under Modern the wave never ends | Both checks now refuse round 1's levels. Past the check, the push goes sideways into room: 16 runs, no overlap with a wall. Round 1's locked match now ends (lost at 74.6 s) | **fixed** |
| **B1** The minelayer rams its fresh mine | It still touches its fresh mine 35 times in 48 matches, but slowly (at most 27.6 e/s), and the unarmed mine neither goes off nor hurts it. Its own mines caused 3 of its 60 deaths (round 1: 19 of 58) | **fixed** |
| **B2** The turret's lead ignores drag | With drag 0.1 / 0.3, a crossing ship is hit by 89–99 % of shots (round 1: 0–48 %). The same holds out to 1,400 e, at 440 e/s, and at drag 0.95 | **fixed** |
| **B3** A moon passes through a laid anchored mine | Laying is refused across the moon's whole band, 535–665 e. Mines laid just outside the band were never touched | **fixed** for moons round a still centre |
| **W5 N4** The push-out drives a centre that is inside a wall deeper in | A centre less than a radius inside one wall is led out in one step, at rest | **fixed** for a single wall. Not where two walls touch or overlap (N5) |

What still holds:
- The lab passes 59 of 59 requirements and 6 of 6 guide values, the same in two runs.
- Every lab number and all five plots are byte for byte as in round 1. Only the three step times differ.
- The state sum is still `0x8288cb588ae79475`.
- Three things run the same way twice in one process, and again in a second process:
  - the 48 Waves matches on Vågbrytaren;
  - six 30-minute chaos runs with every W6 object and enemy;
  - the lab.
- No NaN, and nothing inside a wall or a body, in any of those runs.

New:
- **One Defect (B4).** The match's check (`LevelRules`) knows only the level's own walls. It cannot see the field's frame or the pads' slabs.
  - So a computer ship's place, the new room rule, and (since W1) a start point all pass even when they overlap the frame or a pad. A bomber placed with its centre 10 e inside a pad's slab passed both checks. In play its centre stayed in the slab for 0.47 s.
  - The runtime push sees all walls, so H1's burial does not come back through this gap.
  - ADR `0065` says "on a level the check passes, a ship pushed aside goes straight away". Beside the frame or a pad, that is not true.
- **Notes.** The fixes are sound. Their edges are listed in section 5:
  - ships pushed aside can lie on each other for up to 0.15 s;
  - the turret's Newton loop gives up on about 1 in 15,000 meeting times;
  - a ship that coasts on a drag level is missed at range;
  - a moon of a moving body still passes through anchored mines;
  - the push-out fix does not work where walls touch or overlap, which is the case in 7 of the 12 shipped levels;
  - a dry return in the Waves is a free full refill;
  - two ships of one wave on the same path ram each other head-on.

**Gate verdict: the physics can pass the W6 gate.** Nothing blocks it. B4 is a small fix in W6's own check: one line, or an accepted exception the customer signs. The Notes can wait, but N7 needs the customer's answer to question 1 in `0065`.

I cannot see, hear or feel the game. Whether a fresh mine that a ship bumps harmlessly feels right is for the playtest. So is a turret that misses a coasting ship, and a dry landing that refills everything.

## 1. How the review was done

| What | How |
|---|---|
| The lab | `./gradlew labb` in my clone at `f09a0e5`, then again with `--rerun-tasks`. I compared `rapport.md`, `matvarden.csv` and the five SVGs with round 1's files (run) |
| Round 1's probes | The same programs as in round 1, compiled against this commit's `format`, `sim`, `ai` and `editor-core` jars and reading its shipped data. They are W1, W3 (`W3Lay`, `W3Rams`), W4, W7, W8, W9, W10 and W11. W4 needed one change: its thrust is now clamped to [0, 1]. It crashed on a negative thrust because the target was now hit often enough to be pushed backward. Round 1's levels for W8, W10 and W11 are now refused by the check. I ran them again straight into `World`, past the check, to test the push itself (run) |
| New probes | `R2H1`, `R2W10`, `R2W11`, `R2Rams`, `R2Turret`, `R2TurretDbg`, `R2Coast`, `R2Newton`, `R2Mover`, `R2Moon`, `R2Nested`, `R2Dry`, `R2Frame`, `R2PadBury`, `R2Anchored` and `R2Chaos`. They and their output are in my scratchpad (`fj6r2/`), outside the repository |
| Read | The diffs of all 23 commits. The full `Respawns`, `Mover.pushOutOfOverlaps` and `leaveWall`, `Combat.layMine` and `clear`, `LooseCollisions.hurt`, `Bodies.inPathOf`, `Turrets.meeting`, `Stranded`, `EnemyWaves.stillDry`, `World.step` (the dry rule, `servePads`, the drag), `Jets`, `Mines.step`, `Edges.walls`, `LevelRules.placement` and the computer-ship rules. The 2026-12-03 addenda in ADRs `0062` and `0065`. The names of the new tests |
| Not done | `./gradlew quick`, `check`, `perf` and the soak. I did not open the editor window or play the game |

Run means I ran it myself. Read means I read it in the code. Computed means I worked it out by hand.

## 2. The lab, and the same run twice (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 59 of 59 requirements, 6 of 6 guide values, in both runs | – | – |
| Lab output against round 1 | `rapport.md` and `matvarden.csv` differ only in the three step-time rows. All five SVGs are byte for byte the same | the fixes touch nothing the lab flies | none |
| State sum, scripted flight 120 s | `0x8288cb588ae79475` in both runs | the same, as the builder says | none |
| Turn at half / full escape speed | 80.05° / 38.00° | about 85° / 40° | −6 % / −5 %, unchanged |
| Largest speed gain past the moon | 66.17 e/s | at most 240 | within, unchanged |
| Speed out minus in, past a still body | 2.9·10⁻⁷, 1.9·10⁻⁷ and 9.9·10⁻⁷ e/s | 0 | none |
| Orbit at two surface radii, 10 min | within ±0.08 % | within 5 % | within, unchanged |
| Pull | at most the surface gravity, 0 at the range | – | within |
| A cannon hit on a laden fighter | 2.22 e/s | just over 2 | unchanged |
| Step time, mean / 99th percentile / longest | 0.86 / 2.52 / 4.82 ms, then 1.41 / 20.3 / 56.9 ms (round 1: 0.73 / 1.14 / 2.26 ms) | FX_R19.02: at most 4 ms at full load | not comparable: the machine was loaded (N10) |
| W1: 48 Waves matches on Vågbrytaren, twice in one process, then in a second process | all 48 identical every second. Combined sum `e66f9070faa86203` in both processes; round 1's was `bffc04b94507ec68`, and the behaviour has changed since | the same | none |
| W9: six 30-minute chaos runs, twice in one process, then in a second process | identical at 1,801 checkpoints each; combined sum `22e30f8813add7d5` in both processes | the same | none |

### The Waves on Vågbrytaren (W1; run)

Set-up as in round 1:
- four medium duel bots as the players, on team 0, laden, three lives;
- the computer's ships at easy, medium and hard;
- Modern and Klassisk, seeds 0–7;
- the shipped rules have no time limit; my cap of 1,800 s was never reached.

| Point | Now | Round 1 |
|---|---|---|
| Matches ended | 48 of 48: 27 won, 21 lost; the longest 443.4 s | 48 of 48: 23 won, 25 lost; 417.3 s |
| NaN; ship or loose object in a wall or a body | 0; 0 | 0; 0 |
| Enemies dead by a body or a wall | 4 of 1,182 (0.3 %) | 8 of 1,093 (0.7 %) |
| Laid mines | 535 in all: 20 set off by a player coming near (3.7 %); 197 set off another way, 37 of those by a ram; 267 expired | 474 in all: 29 by a player (6.1 %); 196 another way, 69 by a ram; 202 expired |
| Enemies hurt by their own side's blasts; enemies killed that way | 68; 8 | 89; 11 |
| Enemy deaths by ramming an object | 9 | 15 |
| Enemy deaths in ship-to-ship collisions | 22 | 16 |

## 3. Round 1's findings, case by case

### H1. A ship coming in pushes what stands at its place: fixed

**The check (run).**
- `Simulations.check` and the editor's `LevelCheck.check` now refuse every round-1 level:
  - W8's bomber beside a hovering player;
  - W10's two bombers 10 and 15 e from a wall;
  - W11's four-start-point version.
- Each gets `enemies[…] (room for a ship pushed aside): inside or touching a wall`. The room asked for is 9 + 2 × 9 + 1 = 28 e.

**The push itself, past the check (run, `R2H1` part A, `R2W10`, `R2W11`).**

| Case | Round 1 | Now |
|---|---|---|
| A bomber or a drone comes in at x 985, 980 or 970 (wall face at 1000), beside a player hovering at (994, +0) or (994, +3); Modern and Klassisk, 16 runs | player pushed 1 e into the wall, then held 6 e inside | the player went sideways, e.g. to (993.9, 5013.3) beside the bomber. Deepest overlap with a wall in any of the 16 runs: 0.00 (touching) |
| W10: two bombers of one wave 10 and 15 e from a wall, Modern | one bomber buried 9 e deep with its full hull; match **not over** at 300 s | no centre inside a wall; the match ended **lost at 74.6 s** |
| W10, the other three cases (bombers under Klassisk, enemy fighters under both) | ended | lost at 89.0 s; lost at 69.0 s; won at 69.7 s |
| W11: the pushed player at full gas for 5 s | could not leave the wall | toward the wall: it stays against it, overlap 0.0. Up and down: free. Away: it crossed 1,000 e and hit the frame |

**Levels the check passes, that press the push (run, `R2H1` parts B and C).** None of these runs left anything overlapping a wall after a step (deepest 0.00).
- *The field's frame:* a bomber placed 20 e from the left frame, beside a player hovering at x 12. The player was pushed sideways to (6.7, 4991.1), 0.7 e clear of the frame. This passed the check only because the check does not see the frame (B4).
- *A pad:* a bomber 12 or 20 e above a pad, with a player hovering 7 e above it. The player was pushed sideways along the pad.
- *A player grown ×2 by a pickup (radius 12):* at a bomber's place with the check's least room (28.5 e) to a wall. The player was pushed sideways to (987.1, 5015.6).
- *A stone of radius 20 or 40* beside a bomber's place near a wall: pushed into room, 0.25–3.15 e clear of the wall.
- *A crowd* of four players on and round a bomber's place, in a corridor 60 e high (the check passes): no overlap with a wall. Two players lay on top of each other for one step (N1).
- *Six bombers of one wave on the same place:* no overlap with a wall. They overlapped each other for 18 steps, 0.15 s, and were then spread in a line (N1).
- *A start point taken by a stone* 3–6 e from a wall when a duellist comes back: the stone was pushed 10–13 e sideways, at least 1 e clear of the wall.

### B1. The minelayer rams its own fresh mine: fixed

**Scripted (run, W7b).** The minelayer coasts at 151 e/s with its nose turned 0, 90, 135 and 180° from its motion, and lays a mine.
- Nothing happens in any of the four cases, and the layer keeps 160 of 160.
- In round 1, at 135° and 180° it rammed the mine at 98 and 151 e/s and lost 64 and 126.

**In play (run, `W3Lay` and `R2Rams`, all 48 matches).**

| Point | Now | Round 1 |
|---|---|---|
| Minelayers in; mines laid; laid while moving backward along the nose | 72; 538; 96 | 66; 474; 97 |
| The layer runs into its own laid mine | 38 times; 37 of them mines laid while it braked | 46 times; 45 of them mines laid while moving backward |
| … on an unarmed mine (under 1 s old) | 35: median age 0.51 s, median 1.2 e/s, fastest 27.6 e/s. **None went off; none hurt the layer** | 45 at a median age of 0.02 s and a median of 173 e/s |
| … on an armed mine | 3, all went off, 2 layers died (one at 258 e/s) | – |
| Minelayer deaths | 60: 53 shot by players, 2 by its own mine by impact, 1 by its own blast, 3 in ship collisions, 1 by a wall. **3 of 60 by its own mines** | 58, of which **19** by its own mines |
| Teammates that ram an armed mine of their team | 34 (the ring guard 26, the fighters 8), median 203 e/s, fastest 526.8 e/s. All went off; 7 rammers died | 22 |

**What happens now.**
- A layer that brakes, nose against its motion, lays the mine behind its motion. That is in front of its nose.
- Its engine then turns it round, and it touches the mine about half a second later at a walking pace. The mine is not yet armed, so this is harmless.
- So "a mine laid where the ship then turns into it" happens, as asked, and does no harm.
- The remaining harm is teammates running into **armed** mines. ADR `0065`'s question 2 covers it (N6).

### B2. The turret's lead with drag: fixed

**Round 1's probe (run, W4 with the thrust clamped).** A ship crosses 600 e from the turret and holds its speed with its engine:

| Drag | Still | 100 e/s | 200 e/s | 400 e/s | Round 1 at 100 / 200 / 400 |
|---|---|---|---|---|---|
| 0 | 100 % | 95 % | 98 % | 94 % | 95 / 98 / 94 % |
| 0.1 | 100 % | **89 %** | **99 %** | **98 %** | 48 / 0 / 0 % |
| 0.3 | 100 % | **99 %** | **99 %** | **96 %** | 0 / 0 / 0 % |

**Wider cases (run, `R2Turret`).**
- The target is a fighter made 1,000 times heavier with its engine scaled to match. Hits then barely move it, which keeps the geometry clean.
- Share of shots that hit:
  - **long range**, crossing 1,000 and 1,400 e off at 100 and 300 e/s: 95–99 % at drag 0, 0.1 and 0.3.
    - At drag 0.3 and 1,400 e the turret did not fire. The shot reaches 1,187 e in its 3 s life (computed), so that is right.
  - **fast**, crossing at 440 e/s (just under the 450 soft cap), 300 and 600 e off: 95–98 %.
  - **heavy drag** 0.6 and 0.95, 400 e off, still to 200 e/s: 99–100 %.
- The same test with a normal-weight fighter, flying straight at the turret or straight away from it: 96–99 % coming in, 100 % going away, at every drag. With the heavy fighter, going away gave 35–56 %. That was my probe's fault: a heavier engine gets a longer jet, and its jet blew the turret's shots back (`Jets`, read).

**The meeting time itself (run, `R2Newton`).**
- I compared `Turrets.meeting` (called by reflection) with a fine scan and bisection over 300,000 random cases.
- It never found a meeting where none exists, and its worst error was 7·10⁻¹² of the time.
- It found none in 35 cases where one exists (N2).

### B3. A moving body and an anchored laid mine: fixed for a moon round a still centre

The moon circles at 600 e from the centre with radius 60, so the mine (radius 5) must stay out of the band 535–665 (run, `R2Moon`):

| Mine wanted at, from the centre | Result |
|---|---|
| 519, 530, 533 | laid. The moon never touched it in 25 s (nearest −15.9, −5.5 and −1.7 e) |
| 535.4, 559, 599, 640, 663.6 | **not laid** |
| 665.4, 679.5 | laid; never touched (nearest −0.4 and −14.5 e) |

- Round 1 measured 166 steps of overlap, with the mine's centre 0.7 e from the moon's centre.
- A moon of a moving body is not covered (N4).

### W5 N4. The push-out from inside a wall: fixed for one wall

All cases below were started past the check (run, `R2Mover`). The ship is a fighter, radius 6.

| Case | Result |
|---|---|
| Centre 1, 3 or 5.9 e inside a thick wall, at rest | led out to touching (overlap 0.000) in one step, at rest |
| Centre 6.5, 8 or 20 e inside (deeper than the radius) | stays exactly where it is. Under full gas inward, the ship 8 e in **moves 60 e deeper through the wall in 1 s**. Under gas outward it leaves |
| Thin walls 2, 4 and 10 e thick, centre inside | led out on the nearer side; no overlap |
| Near a convex corner; in a V-shaped notch | led out; no overlap |
| **Two walls sharing an edge** (A [1000,1100], B [1100,1200]), centre at 1095, 1098, 1100.5, 1102 or 1105 | **held 6 e inside A or B** (overlap 12), as before the fix |
| **Two walls overlapping by 10 e**, centre at 1088–1098 | **held 6 e inside** (overlap 22) |
| Flying along the joint of the two walls, pressing down | no snag, no overlap |
| Klassisk, centre 3 e inside a deadly wall | led out; not destroyed |

## 4. Defect (Brist)

### B4. The match's check does not see the field's frame or the pads' slabs

**What (run, `R2Frame`, `R2PadBury`, `R2H1` B1 and B2).**
- `LevelRules` builds its walls from `level.walls()` only (lines 232 and 335). The game itself uses `Edges.walls(level, pads.walls())` (`World.java` line 179): the level's walls, the pads' 20 e slabs, and the four frame boxes when the edge is a wall.
- So `placement` and the new room rule cannot see the frame or a pad. In each case below both checks return `[]`:
  - a bomber (radius 9) placed at x 5, overlapping the frame by 4 e. In play it sat 4 e into the frame for the step it came in, then was pushed out to x 9;
  - a fighter's start point at x 3, overlapping the frame by 3 e. It was pushed out to x 6 on the first step;
  - a bomber placed 4 e into a pad's slab;
  - a bomber with its **centre 10 e inside a pad's slab**, deeper than its radius, so `leaveWall` does not find it.
    - In play its centre stayed in the slab for 56 steps (0.47 s), until its own engine flew it out. The match still ended (won at 133.5 s under Modern, 85.0 s under Klassisk).
    - 5 e deep, it was led out in one step.
- The room rule for H1 has the same gap. In `R2H1` B1 and B2 the straight push had no room at the frame or the pad. The runtime's 32-direction search caught both.

**Why it matters.**
- FX_R04.19: nothing may remain inside a wall after a step. Here a level the check passes starts a ship inside one, so the editor gives the builder no warning.
- ADR `0065` (addendum, H1) says "on a level the check passes, a ship pushed aside goes straight away and has room". Beside the frame or a pad that is not so.
- Putting an enemy on or near a pad is a natural thing to build in the Waves.
- No shipped level is affected. Vågbrytaren's enemy places are far from the frame and the pad (read).

**Where.**
- `LevelRules.java` lines 232 and 335 (`new Walls(level.walls(), …)`), and the `placement` calls for start points (line 385) and computer ships (lines 274–286).
- The start points' part of this has been there since W1 (`170963b`). The computer ships' part is W6's own.

**What would change it.** Build the check's `Walls` from `Edges.walls(level, new Pads(level.pads()).walls())`, as `World` does. Then a pad's own slab must not count as a wall for the pad's own check.

## 5. Notes (Noteringar)

- **N1. Ships pushed aside can lie on each other for a moment (run, `R2H1` B5 and B6).**
  - The room test in `Respawns.room` (lines 237–252) looks at walls and bodies, not at other ships or loose objects.
  - Results:
    - a crowd of four players: two of them coincided for one step;
    - six bombers of one wave on one place: overlapping each other for 18 steps (0.15 s) before `ShipCollisions` spread them along x;
    - nothing touched a wall, and no damage was booked.
  - The same holds when there is room in no direction: the push leaves the object where it is. That is as `0065` says.
- **N2. The turret's Newton loop can give up on a meeting it has found (run, `R2Newton`; read: `Turrets.java` lines 237–259).**
  - It returns only when `gap >= 0` or `next == t`. Near the root, `speed·(1 − e^(−d·t))/d − |p + v·t|` rounds to about −10⁻¹³. Each round then moves `t` up by one ulp, and after 32 rounds it returns infinity.
  - With the cannon (600 e/s), targets up to 450 e/s and ranges up to 2,500 e, this happened in this many of 300,000 cases:

    | Drag | Cases |
    |---|---|
    | 0.05 | 34 |
    | 0.1 | 20 |
    | 0.3 | 2 |

  - The turret then skips that ship for one step. It is harmless, but a tolerance on `gap` would end it.
- **N3. A ship that coasts on a drag level is missed at range (run, `R2Coast`).**
  - The turret takes the ship to keep its velocity. ADR `0062` says so.
  - On drag 0.1, a ship crossed 600 e off, coasting from 250 e/s. For its first 7 s, from 1,500 to 250 e west and slowing to 125 e/s, 28 shots hit nothing. Of 63 shots in all, 39 hit.
  - Without drag: 57 of 58.
  - A ship that holds its speed is hit (B2). Which of the two to lead for belongs to `0065`'s question 5.
- **N4. A moon of a moving body still passes through an anchored mine (run, `R2Nested`).**
  - `Bodies.inPathOf` returns false for such a moon (`circlesStillCentre`), in the level check and in laying alike.
  - I tested a level's anchored mine placed where the moon of an orbiting planet is at 24 s. The check passed. The moon then covered the mine for 65 steps, centre over centre.
  - A laid mine is refused by the same rule, so it can be laid there too (read).
  - ADR `0065` says so. No shipped level has such a moon (read).
- **N5. The push-out fix covers one wall only, and only up to a radius deep (run, `R2Mover`; scan of the shipped levels).**
  - Where two walls share an edge or overlap, a centre inside is held a radius deep, as before. Seven of the twelve shipped levels have such walls:
    - frames built of overlapping boxes: Flyglabbet, Grottan, Månringen, Runt planeten, Tvillingarna;
    - Gruvan's spikes and ledges;
    - Kanalen's banks.
  - A centre deeper than the radius stays put, and the ship can fly through the wall's inside.
  - Since H1 is fixed I found no way left for a centre to get into a wall, other than B4 at a pad.
- **N6. The computer's ships still run into their team's armed mines (run, `R2Rams`, `R2Chaos`).**
  - On Vågbrytaren:
    - 34 rams by teammates, at a median of 203 e/s, with 7 deaths;
    - 3 rams by the layer on its own armed mines, with 2 deaths.
  - `0065`'s question 2 asks whether a team's ram should be let through as well.
  - A related case shows on a level of my own. Wave 3 sends the same group twice, so two copies of the minelayer fly the same non-looping path. They collided head-on at 280.3 e/s, at the same spot, in each of the 8 matches of the 30-minute Waves run, and both died. In round 1 they had died on their own mines first, so this did not show.
  - This is the bots' crash avoidance, not the physics.
- **N7. The Waves' dry rule (run, `R2Dry`; read: `World.java` lines 359–369, `Ships.refill`).**
  - Set-up: a fighter with a 4-unit tank, on a level like Vågbrytaren.
  - **Its own pad:** it landed dry, was refuelled at once, and was not brought back within 60 s. A ship about to refuel there is safe.
  - **The other team's pad, or the end of its own pad:** with its centre 4.5 e beyond the pad's end, the pad does not serve it (`Pads.under`).
    - It was brought back 1.98 s after landing, to its start point.
    - Shield went from 38 to 50, energy from 92 to 100 and bombs from 2 to 4. It kept 3 of 3 lives and was protected for 2.0 s.
    - So burning off the tank and landing is a free full repair and rearm. With the afterburner a full tank burns in about 5 s (computed: 100 at 20 a second).
    - The race has its time penalty. The Waves have none. This belongs to `0065`'s question 1.
  - **On the planet, lying on its side** (the nose 26° off the surface normal): at rest but not `landed`, so it was not brought back.
    - Turning upright needs no fuel. When I turned it, it was brought back 2.05 s later.
    - A player who does not know to turn upright waits. The enemies can still reach it, so this is no lock.
- **N8. A ship that starts on an anchored object beside a wall stays overlapping it (run, `R2Anchored`).**
  - The check allows an anchored mine of the player's own team to overlap a start point.
  - With the mine overlapping the start point by 5 or 7 e and a wall 4 e behind the ship, the ship stayed overlapping it for the whole 2 s. Without the wall it was pushed clear at once.
  - `Respawns.pushAside` skips anchored objects and relies on this separation (comment at `Respawns.java` line 183).
  - This is no wall overlap, and only a level the builder made so shows it.
- **N9. The lab does not show any of the fixes.** Its output is round 1's, byte for byte. Round 1's section 7 still stands:
  - no moving target for a turret, and nothing on a drag level;
  - no laid mine;
  - no computer ships, and no Waves;
  - no wave coming in beside a wall;
  - no anchored object against a moving body.
  The fixes are shown by the new tests in `sim` (e.g. `ComputerShipTest.whatLiesWhereAShipOfAWaveComesInIsPushedAsideIntoRoomNeverIntoAWall`, `TurretTest.itLeadsForTheLevelsDragOnItsShotAndHitsAShipThatHoldsItsSpeed`, `MoverTest.aCircleWhoseMiddleIsInsideAWallIsLedOutOfItNotDeeperIn`). I read their names, not their bodies.
- **N10. Round 1's other notes, and the step time.**
  - Round 1's N1–N3 and N5–N11 rest on code these commits did not touch, except:
    - N4, a ship that survives inside a deadly wall: a shallow centre is now led out without being destroyed;
    - N6, a mine mostly pushes: laid mines now go off near a player 3.7 % of the time, against 6.1 %.
  - I did not run the rest again.
  - The lab's step times (1.41 ms mean, 56.9 ms longest in the second run) were measured on a machine under heavy load. They say nothing about FX_R19.02; that belongs to `perf` and the telemetry review.

## 6. Not checked

- How any of it looks, sounds or feels:
  - a minelayer nudging its fresh mine;
  - two bombers spreading out from one place;
  - a turret that misses a coasting ship;
  - a dry landing that refills everything.
- State sums on other operating systems.
- `./gradlew quick`, `check`, `perf` and the soak.
- The editor's window and tools. I called the editor's check only through `LevelCheck.check`.
- The bodies of the new tests, and the bot fixes (`c0e47ea`, `4fd88e3`). I measured the bot fixes only through the Waves runs: all 48 matches ended, and the longest took 443 s.
- Wrapping and soft edges with the new push. The chaos runs cover them in play, but no case pushes a ship aside across a seam.

## 7. The gate

**No Obstacle: the physics can pass the W6 gate.**
- H1 is closed twice over. The check refuses the levels, and the push itself goes into room on levels the check misses.
- The lock from round 1 no longer happens.
- B1, B2 and B3 are fixed as asked, with numbers.

**B4 belongs in this wave.** The check should see the frame and the pads, as the game does. Otherwise the customer should accept it explicitly. It is a small change in W6's own rule, and it makes ADR `0065`'s sentence about the room true.

**The Notes can wait. Two need the customer's word**, through the questions already in `0065`:
- N7, what a dry return in the Waves should give back (question 1);
- N6, whether a team's ram on its armed mine should be let through (question 2).
