# Flight-lab judge's report, W6 gate, round 3

Date: 2026-12-03. Commit reviewed: `825bc92` (the fixes `f09a0e5..825bc92`). Machine: Apple M1, macOS 26.2, OpenJDK 24.0.1. Other runs shared the machine during the review (load average 60–92).
Written by the review agent `flyglabb-domare`, in English. I changed no code, tests, requirements or data files. (The agent could not write this file; the builder saved its text unchanged.)

**Outcome: 0 Obstacles (Hinder), 0 Defects (Brist), 2 new Notes (Noteringar).**

## Summary

| Round 2 | Now | Verdict |
|---|---|---|
| **B4** The match's check cannot see the field's frame or the pads' slabs | All four of round 2's cases are refused, each tested alone, by both the match's check and the editor's check. The room rule's limit is 28 e from the frame and from a pad's top, the same as from a level wall. Objects resting on a pad pass; objects sunk into it are refused. Both checks give the same results as before on the 12 shipped levels, the editor's template and start level, and 9 sample levels | **fixed** |
| **N2** `Turrets.meeting` gives up near the root | Round 2's four sweeps (1.2 million cases) now miss **no** meeting (round 2: 35, 34, 20 and 2). They find no meeting where none exists | **fixed** |

Nothing else in the physics moved:
- **The lab:** 59 of 59 requirements and 6 of 6 guide values pass, in two runs.
  - `rapport.md` and `matvarden.csv` differ from round 2 only in the three step-time rows. The five plots are byte for byte the same.
  - The state sum is still `0x8288cb588ae79475`.
- **The Waves on Vågbrytaren:** the 48 matches give round 2's output byte for byte, combined sum `e66f9070faa86203`, in two processes.
- **The chaos runs:** the six 30-minute runs with every W6 object and enemy give round 2's output byte for byte.
  - Each run is the same twice, over 1,801 checkpoints. The combined sum is `22e30f8813add7d5`.
  - No NaN, and nothing inside a wall or a body.
- **The one change in what the simulation does** is the turret's meeting time under drag. In most cases it now stops one Newton round earlier, so the result differs in its last bits. No shipped level has a turret, so none of the runs above can show it (N11).

**Gate verdict: the physics can pass the W6 gate.** No Obstacle or Defect is left. Round 2's notes N1 and N3–N10 still stand. N6 and N7 still need the customer's answers to questions 2 and 1 in `0065`.

I cannot see, hear or feel the game. Nothing here says how the fixes feel in play.

## 1. How the review was done

| What | How |
|---|---|
| The lab | `./gradlew labb` in my own clone at `825bc92`, then again with `--rerun-tasks`. I compared the output with round 2's files (run) |
| Round 2's probes | Compiled against this commit's `format`, `sim`, `ai` and `editor-core` jars, reading its shipped data. Run: `R2Frame`, `R2PadBury`, `R2H1`, `R2Newton` (four sweeps), `R2W4`, `R2Turret` (three variants), `W1Waves` and `W9Chaos`. I also ran `R2Turret` against round 2's jars, as a control (run) |
| New probes | `R3B4`: round 2's cases one at a time, through both checks, plus the limits of the room rule. `R3LevelCheck`: the level-only check. `R3Shipped`: both checks on every shipped and sample level, with round 2's jars and with this commit's. `R3H1`: `R2H1`, running refused levels past the check, plus the 28 e cases. `R3Edge`: a ship pushed at the least room the check allows. `R3MeetDiff`: the old and new meeting times side by side. The probes and their output are in my scratchpad (`fj6r3/`), outside the repository |
| Read | The diffs since `f09a0e5` of `LevelRules`, `Respawns`, `Turrets`, `Simulations`, `SimEvent` and `LevelChecks`. Also `Edges.walls`, `Pads.walls` and the line where `World` builds its walls. The new tests `LevelRulesTest.aStartPointInTheWallRoundTheFieldOrInAPadIsAnError`, `ComputerShipTest.aComputerShipsPlaceInTheWallRoundTheFieldOrInAPadIsAProblem` and `TurretsTest`. The two 2026-12-03 addenda in ADR `0065` |
| Not done | `./gradlew quick`, `check`, `perf` and the soak. I did not open the editor window or play the game |

"Run" means I ran it myself. "Read" means I read it in the code.

## 2. The lab, and the same run twice (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 59 of 59 requirements, 6 of 6 guide values, in both runs | – | – |
| Lab output against round 2 | `rapport.md` and `matvarden.csv` differ only in the three step-time rows; all five SVGs are byte for byte the same | the fixes touch nothing the lab flies | none |
| State sum, scripted flight, 120 s | `0x8288cb588ae79475` in both runs | as in round 2 | none |
| Turn at half / full escape speed | 80.05° / 38.00° | about 85° / 40° | −6 % / −5 %, unchanged |
| Largest speed gain past the moon | 66.17 e/s | at most 240 | within, unchanged |
| Speed out minus speed in, past a still body | 2.9·10⁻⁷, 1.9·10⁻⁷ and 9.9·10⁻⁷ e/s (the CSV is unchanged) | 0 | none |
| Orbit at two surface radii, 10 min | within ±0.08 % | within 5 % | within, unchanged |
| Pull | at most the surface gravity; 0 at the end of the range | – | within, unchanged |
| A cannon hit on a laden Fighter | 2.22 e/s | just over 2 | unchanged |
| Step time: mean / 99th percentile / longest | 3.77 / 52.9 / 123 ms, then 8.37 / 96.7 / 190 ms | FX_R19.02: at most 4 ms at full load | not comparable: load average 60–92 during the runs (N12) |
| Waves on Vågbrytaren: 48 matches, each twice in one process, then all again in a second process | every match the same twice; output byte for byte round 2's; combined sum `e66f9070faa86203` in both processes | `e66f9070faa86203` | none |
| Six 30-minute chaos runs (duel and Waves; wall, soft and wrapping edges), each twice in one process | output byte for byte round 2's; each run the same twice over 1,801 checkpoints; combined sum `22e30f8813add7d5`; no NaN; nothing in a wall or a body | `22e30f8813add7d5` | none |

## 3. B4: the check sees the frame and the pads (fixed)

**What changed (read).**
- `LevelRules` now builds its walls with `wallsInPlay(level)`, that is `Edges.walls(level, new Pads(level.pads()).walls())` (`LevelRules.java` lines 688–691). That is the same call as `World.java` line 179.
- Both checks use it (lines 245 and 348), for every place they judge.
- A place outside the field is now named once, as outside the field (lines 656–660).

**Round 2's four cases, each tested alone (run, `R3B4` and `R3LevelCheck`).** In round 2, both checks returned `[]` for each of these.

| Case | Match's check | Editor's check |
|---|---|---|
| Bomber (r 9) placed at x 5, 4 e into the left frame | `enemies[e]: inside or touching a wall` | the same, as an error |
| Fighter's start point at x 3, 3 e into the frame | `spawns[0]: inside or touching a wall` (the level-only check says the same) | the same |
| Bomber 4 e into a pad (centre 4 e above the pad's top) | `enemies[e]: inside or touching a wall` | the same |
| Bomber with its centre 10 e (and 5 e) down in a pad's slab | `enemies[e]: inside or touching a wall` | the same |

Round 2's probes `R2Frame` and `R2PadBury` now stop at `Simulations.create`, which refuses these levels with the same words. The game will not start a match on them.

**The limits of the rule (run, `R3B4`).**
- **Room for a ship pushed aside** is 9 + 2 × 9 + 1 = 28 e, the same as against a level wall.

  | Measured from | Refused at | Passed at |
  |---|---|---|
  | The frame | x 9, 20 and 27.9 | x 28, 28.1, 30 and 500 |
  | A pad's top | 9, 20 and 27.9 e above | 28, 28.1 and 40 e above |
  | The end of a pad's slab | 5 and 9 e beside | 28.1 e beside |

- **The other three sides of the frame** (bottom, right, top): a bomber 5 e in is refused.
- **A start point** (Fighter, r 6) 5.9 e from the frame or 5.9 e above a pad is refused. At exactly 6 e it passes.
- **A soft or wrapping edge** has no frame. There, a bomber at x 5 and a start point at x 3 pass, as they should.
- **Objects on a pad:** a container, a turret, an anchored mine, a pickup and a stone, each resting on the pad, pass. Each one sunk 1–10 e into the pad is refused by name.

**In play, at the least room the check allows (run, `R3Edge` and `R3H1`).**
- **At the frame:** a bomber comes in at x 28, with a player hovering between it and the frame at x 14, 19, 22 or 25. The player was pushed straight to x 12, 6 e clear of the frame. A player on the bomber's own centre (x 28) went the other way, to x 44.
- **Over a pad:** the same with the bomber 28 e above the pad's top. The player went to 12 e above the top, 6 e clear.
- **Two bombers of one wave** on one place 28 e from the frame or a pad: one was put 19 e aside, clear of both.
- **Six bombers** on one such place: no overlap with a wall in any step. The deepest is 0.00, one bomber touching the frame at x 9. They lay on each other for 34 steps (0.28 s) by the frame and for 18 steps (0.15 s) by the pad. This is round 2's N1, unchanged.
- **Round 2's other push cases** (`R2H1` parts A and B3–B7) give the same output as in round 2.

**Nothing that passed before is refused now (run, `R3Shipped`).** I ran both checks, with round 2's jars and with this commit's, on:
- the 12 shipped levels;
- the editor's template (`data/editor/defaults.json`) and the level `LevelDocument.create` makes from it;
- 9 sample levels: the format's 7 and the 2 used by `client-gdx`'s render probe.

Each level ran in each of its modes, under both shipped rule sets, for 1–4 players. The output, 415 lines, is identical before and after.
- Every shipped level passes every case.
- The template's fourth start point touches the template's own wall, before and after, as the ADR says. The new level made from the template passes.

## 4. N2: the turret's meeting time (fixed)

**What changed (read).**
- With drag, `Turrets.meeting` now returns when the shot falls short of the ship by less than `CLOSE_ENOUGH` (1e-12) of the distance (`Turrets.java` lines 235 and 253).
- At t = 0 the gap is the whole distance, so the new rule cannot accept a meeting at once that the old rule would have refused.

**Round 2's sweeps, run again (run, `R2Newton`, 300,000 cases each, seed 20261203).**

| Sweep | Missed now | Missed in round 2 | Found where none exists | Worst relative error of the time |
|---|---|---|---|---|
| Speed 200–2,000 e/s, drag 0.0001–1, ship up to 1,500 e/s | **0** | 35 | 0 | 6.1·10⁻¹¹ |
| Cannon 600 e/s, ship up to 450 e/s, drag 0.05 | **0** | 34 | 0 | 1.6·10⁻¹⁰ |
| The same, drag 0.1 | **0** | 20 | 0 | 6.1·10⁻¹¹ |
| The same, drag 0.3 | **0** | 2 | 0 | 3.5·10⁻¹¹ |

**In flight (run).**
- **`R2W4`**, the turret against a ship that holds its speed at drag 0, 0.1 and 0.3: byte for byte round 2's output.
- **`R2Turret` with the heavy target:** byte for byte the same as with round 2's jars.
- **`R2Turret` with a normal Fighter:** every count of shots fired and shots hit is the same as with round 2's jars. Only the target's speed after hits differs, in the 15th digit (for example 197.82255822079762 against 197.8225582207976).

## 5. Notes (Noteringar)

- **N11. The meeting fix moves every turret's aim under drag a little, not only where it stalled (run, `R3MeetDiff`).**
  - I called the old and the new `Turrets.meeting` side by side on 200,000 cannon cases. The cannon is 600 e/s, the ship up to 450 e/s, 10–2,510 e away, with drag 0.05, 0.1, 0.3 and 0.6.
    - 83,374 results differ in some bit.
    - 13 meetings are found that were missed before; none is lost.
    - Where both versions find a meeting, the time differs by at most 3.5·10⁻¹¹ of itself, and the aim point by at most 1.3·10⁻⁷ e.
  - **Why:** Newton's method now stops at the first round whose gap is within 1e-12 of the distance. Before, it went one round further.
  - **What follows:** a match with a turret on a drag level no longer replays bit for bit against code from before `9dea5f3`.
    - No shipped level has a turret, so the lab, the Waves and every shipped level are unaffected.
    - I did not look in the tests for stored replays or recorded sums of such a match.
  - **The comment is loose.** The comment at `Turrets.java` lines 229–234 and ADR `0065` say the meeting "moves by about a picosecond".
    - The tolerance is a distance, 1e-12 of the range, so the time error is that distance divided by the closing speed.
    - Where the shot barely gains on the ship, the error is larger: I measured up to 1.6·10⁻¹⁰ of a 6.2 s meeting, about 1 ns.
    - The aim moves by less than a millionth of a unit either way. This is harmless; only the sentence is inexact.
- **N12. The step times mean nothing this round.** The lab's step times were measured with a load average of 60–92:
  - mean 3.77 and 8.37 ms;
  - longest 123 and 190 ms.

  They are evidence neither for nor against FX_R19.02. That question belongs to `perf` and the telemetry review.
- **Round 2's notes.**
  - N2 is closed (section 4).
  - N1 and N3–N10 rest on code these commits did not touch, except `Respawns.GAP`, a new constant with the old value 1. They still stand.
  - I reran only what sections 3 and 4 name. N1 shows again in `R3Edge`.
  - N6 and N7 still wait for the customer's answers to questions 2 and 1 in `0065`.

## 6. Not checked

- How any of it looks, sounds or feels.
- State sums on other operating systems.
- `./gradlew quick`, `check`, `perf` and the soak.
- The editor's window. I called the editor's check only through `LevelCheck.check`.
- The chaos runs in a second process. This round I ran them in one process only, each run twice.
- The null-field commits (`2eee2f9`..`6b05ade`, `4493923`), beyond what the lab, the Waves and the chaos runs exercise. They change the readers and the checks, not the step. I did not feed in null fields.
- Round 2's probes not named in section 1: `R2Rams`, `R2Coast`, `R2Mover`, `R2Moon`, `R2Nested`, `R2Dry`, `R2Anchored`, `R2Chaos`, `W3Lay`, `W3Rams`, and round 1's others. Their code is untouched, except as said in section 5.

## 7. The gate

**No Obstacle and no Defect: the physics can pass the W6 gate.**
- **B4 is fixed as asked.** Both checks judge places against the walls the game builds. All four of round 2's cases are refused, and no shipped or sample level changes its result.
- **N2 is fixed.** 1.2 million cases miss no meeting and find none that does not exist.
- **Nothing else moved.** The lab, the Waves on Vågbrytaren and the chaos runs give round 2's numbers and sums.

The two new Notes need no action before the gate. N6 and N7 from round 2 still need the customer's word, through questions 2 and 1 in `0065`.
