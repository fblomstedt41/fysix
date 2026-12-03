# Flight-lab judge's report, W6 gate

Date: 2026-12-02. Commit reviewed: `9a6a186` (branch `w6`). Machine: Apple M1, macOS 26.2, OpenJDK 24.0.1.
Written by the review agent `flyglabb-domare`, in English at the customer's request. I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository, and it is not committed.

**Outcome: 1 Obstacle (Hinder), 3 Defects (Brister), 11 Notes (Noteringar).**

## Summary

What holds:
- The lab passes 59 of 59 requirements and 6 of 6 guide values, the same in two runs. Every chapter 21 guide value is where it was at the W5 gate.
- Everything W6 added runs the same way twice, in one process and in two:
  - 48 matches of the Waves on Vågbrytaren (both rule sets, three enemy levels, eight seeds);
  - six 30-minute runs of a level of my own with every W6 object and every enemy type and behaviour, on each kind of edge, in a duel and in the Waves.
- In all of those runs no number became NaN, and no ship or loose object was ever inside a wall or a body.
- Chain reactions go off at the distance the formula gives (within 0.5 %) and travel at the front's 800 e/s. More than 64 explosives all go off.
- A star pulls exactly as a planet of the same size, burns as its numbers say, and kills on touch. A protected ship bounces off it and never ends up inside it.
- The turret's lead is right for a target that flies straight: 94–98 % hits on ships crossing at 100–400 e/s. It also hits a ship that falls freely in uniform gravity (92 %), because shot and ship fall alike.
- A laid mine arms after its second (measured 1.008 s).
- A ship grows only where it fits. It never grew into a wall in a corridor or a pocket.

What does not hold:
- **A wave's ship that comes in pushes what stands at its place straight aside, with no look at walls (H1).** A player, or another ship of the same wave, ends up with its centre inside a wall, and stays there. The game's check and the editor's check both pass the level. Under Modern a ship buried this way cannot thrust its way out. A buried enemy kept its full hull for the 230 s the player's bot hunted it. The wave is then never beaten, and the match does not end. This is W5's round-2 D2 again, coming in through a new door.
- **The minelayer runs into the mine it has just laid (B1).** An anchored mine is put at rest just behind the nose, whatever way the ship is moving. Across 48 Waves matches the minelayer rammed its own fresh mine 46 times, at a median of 173 e/s. A third of all minelayer deaths (19 of 58) were its own mines.
- **The turret's lead ignores drag (B2).** On a level with drag 0.1 it hits 48 % of shots at a ship crossing at 100 e/s, and none at 200 or 400 e/s. With drag 0.3 it hits nothing that moves.
- **A moon passes straight through an anchored laid mine (B3).** The level check forbids this for a level's own mines, but a laid mine skips that check.

I cannot see the window, hear the sound or feel the controls. Whether the Waves feel harder and harder, and whether a mine that mostly pushes (N6) feels like a mine, is for the playtest.

## 1. The questions I was asked

**Chain reactions: right.**
- A front sets off a container or a mine when its impulse there is at least 300. The trigger distance is the blast's reach × (1 − 300 / strength).
- For strengths 800, 1,500 and 2,500 I measured where the next container goes off. It went off at 0.995 of the formula's 250, 600 and 1,100 e, and not at 1.005 (run).
- A chain of six containers 500 e apart went off at 0.617–0.625 s a link (run). 500 e at 800 e/s is 0.625 s.
- 30, 60, 64, 70 and 150 containers set off together all went off, the same way twice (run).
  - Above 64 the oldest fronts are replaced, as ADR `0062` says.
  - So 150 containers push a fighter 300 e away to 717 e/s, but 60 push it to 823 e/s (N8).
- The lab measures one chain of four and its timing. Its three trigger distances are computed from the formula, not measured (read: `ObjectsScene.java` line 377).

**A mass or size pickup: does what its numbers say, and that is a lot.**
- **Mass.** The factor multiplies the whole ship, load and fuel included. The lab shows ×2 halving the acceleration. The effects (run):
  - On chapter 21's landable planet (80 e/s²), ×2 leaves a laden fighter 81.5 e/s², and it climbs 37 e in 3 s. With ×4 neither a bare nor a laden fighter leaves the ground for the pickup's 10 s (N3).
  - With ×0.25, a cannon hit moves a laden fighter 8.89 e/s instead of 2.22. A bomb-sized wave 60 e away moves it 557 e/s instead of 141. 557 e/s into a wall is 238 damage, more than the fighter's 150 (computed).
  - With ×4 a hit gives 0.56 e/s. FX_R05.03 asks for at least 2 "with the starting values", so this is not a breach (N3).
  - A destroyed fighter with ×4 weighs 54 and explodes as a medium blast: 2,000 over 1,000 e instead of 600 over 300. In my run that set off a container 700 e away (N3).
- **Size.**
  - In a corridor 16 e wide a ×1.5 or ×2 ship never grew. Its radius stayed 6 for the whole change (run).
  - A ×0.5 ship that flew into a 10 e pocket stayed at radius 3 after the change ended. It grew back on the step it left the pocket. It never overlapped a wall (run).

**Heat near a star: as ADR `0062` says, with one consequence to know (N2).**
- The lab's five heat values are exact.
- A pass by chapter 21's sling body made a star (heat 30, reach 900 from the centre) took the same path as past the same planet: the same speed out and the same turn, to two decimals. The star cost 46.7 of a fighter's 150 at 10.8 e above the surface, 31.9 at 112 e, and 5.0 at 319 e (run).
- Any heat, however small, holds back the shield's recharge. 2 e inside the reach the heat is 0.15 a second, yet the shield sank from 9.6 to 8.2 in 12 s. 2 e outside it, the shield was full again by 9 s (run).

**Turret aim: right without drag, wrong with it (B2).** The numbers are in section 3.

**A laid mine's arming: right, but it does not protect the layer (B1).**
- With a ship sitting 16 e from the place, the mine went off 1.008 s after it was laid (run).
- Arming only holds off nearness. A fresh mine is still solid, and with a hull of 1 it goes off when its own layer runs into it.

**Can anything W6 added leave an object in a wall?** Yes: H1.
- No other way showed up in about 2,000 simulated minutes. That counts the 48 Waves matches, the six chaos runs twice each, and the probes.
- B3 leaves an object inside a moving body.

**Can it produce NaN?** I found none in any run.
- Read: the turret's meeting time handles a target as fast as the shot (`Turrets.java` lines 195–217).
- Read: a shockwave skips an object at its exact centre (`Waves.java` line 193).
- Read: the heat divides by reach − radius, which the format keeps above 0.

**Can it lock a match?** Yes: H1, in the Waves under Modern. Neither shipped rule set has a time limit.
- Without H1, all 48 Waves matches ended: 23 won and 25 lost, the longest in 417 s.
- There are three ways I know of that a wave can hang: an enemy that flees forever, one that is dry far away, or one that is unreachable. I found only H1's.

**Is anything braked or pushed in ways the numbers do not say?**
- The anchored mine of mass 2 stops a 33-mass minelayer dead and throws it back. That is what "anchored" means in `0062`, but together with how mines are laid it gives B1.
- Drag brakes the turret's shot, and the aim does not know it (B2).
- A moon is not stopped by an anchored mine, and does not move it either (B3).
- More explosives can push less (N8).

**Does the lab cover W6?** In part. See section 7.

## 2. How the review was done

| What | How |
|---|---|
| The lab | `./gradlew labb` in a `git clone --shared` at `9a6a186` in my scratchpad, then again with `--rerun-tasks`. The two `rapport.md` and `matvarden.csv` differ only in the three step-time rows. All five plots are byte for byte the same. I looked at three of them (the sling gain, the gravity curves and the ten-minute orbit), rendered to images. The W6 scene "Föremålen i W6" draws no plot |
| My own runs | Fourteen small programs, W1–W13 (plus a debug run), compiled against the clone's `format`, `sim`, `ai` and `editor-core` jars, reading the clone's shipped data. Each finding names the program that showed it. Everything ran outside the repository |
| Read | Code: `World` (step order, stars, drag, wrap), `Bodies.heatAt`, `Turrets`, `Mines`, `FreeBodies`, `Combat` (laying, hits on objects, setting off), `Waves`, `Explosions`, `LooseCollisions` (anchored objects), `Pickups`, the W6 part of `Ships`, `Respawns.bringIn` and `pushAside`, `Computers`, `EnemyWaves`, the W6 part of `LevelRules`, `Tuning.problem`. Also `DuelBot.layMine` and `EnemyLadderTest.crash`, the editor's `Checks.matches`, and the lab's `ObjectsScene`. Documents: ADRs `0062`, `0063` (in part), `0065` and `0066` (in part); chapters 5–7 and 21; the W6 requirements in `krav.yaml`; the names of the W6 tests in `sim` |
| Not done | `./gradlew perf`, the soak and `check`. Those belong to the telemetry review and the gate. I did not run the editor window or the game |

What the words mean: **run** means I ran it myself. **Read** means I read it in the code. **Computed** means I worked it out by hand.

## 3. Measured against expected

### The lab and chapter 21's guide values (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 59 of 59 requirements, 6 of 6 guide values, in both runs | – | – |
| State sum of the scripted flight, 120 s | `0x8288cb588ae79475` in both runs (W5 round 2: `0x6b9b1d78a0b62c43`) | the same in both | none. The sum mixes in every tuning value, and W6 added ten (`World.java` line 769; ADR `0062` says so) |
| Turn at half / full escape speed | 80.05° / 38.00° | about 85° / 40° | −6 % / −5 %, within 20 %, unchanged |
| Largest speed gain past the moon | 66.17 e/s | at most 240 | within, unchanged |
| Past a body standing still, speed out minus in | 2.86·10⁻⁷ and 1.93·10⁻⁷ e/s; past the still moon 9.87·10⁻⁷ | 0 | none |
| Circular orbit at two surface radii, ten minutes | 599.5–600.5 e | within 5 % | within (±0.08 %), unchanged; the plot shows no drift |
| Pull | at most the surface gravity, 0 at the range; largest jumps 0.13 and 0.25 e/s² | – | within |
| A cannon hit on a laden fighter at rest | 2.22 e/s | just over 2 | unchanged |

### What W6 added

| Point | Measured (run unless marked otherwise) | Expected | Deviation |
|---|---|---|---|
| Star pulls as a planet (lab; W2 for whole passes) | 0 e/s² difference. Six passes: the same speed out and turn to two decimals | the same | none |
| Star heat 8, 108, 208, 308, 448 e from the surface (lab) | 29.40, 21.90, 14.40, 6.90, 0 a second | 30 × (1 − b / 400) | none |
| Pass at 500 e/s past chapter 21's sling body as a star, heat 30, reach 900 (W2) | heat damage 46.7 / 31.9 / 5.0 at 10.8 / 112 / 319 e above the surface | – | for the customer's tuning |
| Protected ship dropped 20 e above a star (W2) | Bounced for its 2 s of protection; destroyed by `STAR` exactly when protection ended, three lives in a row. Deepest overlap 0.000 | never inside; nothing lands on a star | none |
| Shield 2 e inside / outside the heat's reach after a hit (W2) | inside: heat 1.8 in 12 s, shield 9.6 → 8.2. Outside: shield 10 → 50 by 9 s | `0062` addendum: the recharge stops | N2 |
| Container, stone and loose mine on a star, 60 s (W2) | rest on the surface, gap 0.00, nothing destroyed | heat hurts ships only | none |
| Turret, ship crossing 600 e off at 0 / 100 / 200 / 400 e/s, no drag, no gravity (W4) | 100 / 95 / 98 / 94 % of shots hit | all, bar the first shot inside the 2° tolerance | within |
| The same in level drag 0.1, speed held by the engine (W4) | 100 / **48 / 0 / 0 %** | as without drag | **B2** |
| The same in level drag 0.3 (W4) | 100 / **0 / 0 / 0 %** | as without drag | **B2** |
| Ship falling freely 600 e beside a turret, uniform gravity 35 (W4) | 61 of 66 hit | hits: shot and ship fall alike | none |
| Ship hovering on its engine, uniform gravity 35 (W4); the lab's ship standing on a floor in 100 e/s² | 20 % hit; lab 0 % | misses: no lead for gravity at the lowest difficulty | as FX_R06.10 says |
| Container between a turret and a ship (W4) | the turret fires through it; it goes off at 0.65 s | – | N7 |
| Next container goes off, strengths 800 / 1,500 / 2,500 (W5) | at 0.995 × 250 / 600 / 1,100 e yes; at 1.005 × no | reach × (1 − 300 / strength) | none |
| Chain of six, 500 e apart (W5) | 0.617–0.625 s a link | 0.625 | none |
| 30 / 60 / 64 / 70 / 150 containers set off at once (W5) | all go off; a fighter 300 e away reaches 733 / 823 / 808 / 795 / 717 e/s; the same twice | – | N8 |
| Laid mine, ship 16 e from where it lies (W7) | goes off 1.008 s after laying | 1 s | one step |
| Minelayer lays a mine at 151 e/s with its nose 0 / 90 / 135 / 180° from its motion (W7) | nothing / nothing / **rams it at 98 e/s, loses 64** / **rams it at 151 e/s, loses 126** of 160 hull and shield | clear of its circle | **B1** |
| Anchored laid mine on a moon's ring, 25 s (W7) | **The moon covered it for 166 steps; at the deepest the mine's centre was 0.7 e from the moon's centre.** It stayed, unmoved and live | the level's rule: no anchored object in a moving body's path | **B3** |
| The same minelayer sent by two waves in one slot (W7) | the second could not lay for 34 s, while the first's six mines lay | – | N9 |
| A bare fighter that sets off a mine at 100–400 e/s (W12) | Laid mine: 8.7–18.0 damage, pushed 88–95 e/s. Level mine of strength 800: 9.9–12.0, pushed 66–68 e/s. Strength 2,000: 33.9–36.0, pushed 175–177 e/s | – | N6 |
| Mass pickup on the 80 e/s² planet, full gas 3 s (W6) | ×1: 669 / 482 e (bare / laden). ×2: 148 / 37 e. ×4: 0 / 0 | – | N3 |
| A cannon hit / a bomb's wave 60 e away on a laden fighter at mass ×1, ×0.25, ×4 (W6) | 2.22 / 141; 8.89 / 557; 0.56 / 35 e/s | momentum over mass | N3 |
| The blast of a destroyed laden fighter at ×1 and ×4 (W6) | ×1: 600 over 300 e. ×4 (54): 2,000 over 1,000 e, and a container 700 e away goes off | a blast by mass | N3 |
| Size ×1.5 and ×2 in a 16 e corridor; ×0.5 in a 10 e pocket as the change ends (W6) | Never grew in the corridor. In the pocket it stayed at radius 3 until it left, then grew back. No overlap | grows only where it fits | none |
| `pickup.changeTime` 0 or 0.004 (both allowed) (W13) | a ×2 mass change still there 60 s later | no change, or a very short one | N10 |
| **A wave's bomber comes in 15 e from a wall where a player hovers** (W8, W11) | **Player pushed to 1 e inside the wall, then held 6 e inside for the rest of the run.** Full gas toward the face it came through: it does not move. Along the wall: it slides inside it. Game's check `[]`; editor's check `[]`. Under Klassisk, idle: still inside after 4 s | never inside a wall (FX_R04.19) | **H1** |
| **Two bombers of one wave placed 5 e apart, 10 and 15 e from a wall** (W10, W11) | **Modern: one is put 9 e inside the wall and stays there 300 s with full hull. The wave is never beaten and the match is not over at 300 s.** Klassisk: the wall destroys it at 3.0 s and the match ends at 57.6 s. Both checks `[]` | – | **H1** |
| The same with two enemy fighters (W10) | pushed 2 e short of the face; out again in one step | – | none |

### The Waves on Vågbrytaren (W1, W3; run)

4 duel bots at medium as players, all on team 0, laden, 3 lives; the computer's ships at easy, medium and hard; Modern and Klassisk; seeds 0–7. No time limit, as shipped, with a cap at 1,800 s that no match reached.

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Matches ended | 48 of 48: 23 won, 25 lost; longest 417.3 s | all end | none |
| Same twice in one process; and in a second process | all 48 identical every second; the combined sum `bffc04b94507ec68` both times | the same | none |
| NaN; ship or loose object in a wall or the planet | 0; 0 | 0 | none |
| Enemy ships in / killed by the planet or a wall | 1,194 / 8 (0.7 %) | at most 2.5 % (`0065`) | within |
| Enemy ships killed by their own side's mines and blasts | 15 by ramming an object, 11 by a blast booked on their own side (2.2 %) | – | **B1**. The ladder's bound does not count these (`EnemyLadderTest.java` lines 182–186) |
| Mines laid / set off by an enemy's nearness / expired / still lying at the end / set off another way | 474 / 29 (6 %) / 202 / 47 / 196, of which 69 were rammed by their own team | – | B1, N6 |
| Rams of own-team laid mines (W3: 32 matches, easy and medium) | 68: the minelayer 46 (45 of them on a mine it had just laid, median age 0.02 s), the ring guard flying the same path 17, enemy fighters 4, a drone 1. Median 173 e/s, highest 364.5. 66 of the 68 set the mine off; 15 rammers were destroyed | – | **B1** |
| Minelayers (W3b: all 48 matches) | 66 came in; 474 mines laid, 97 of them while the ship moved backward along its nose; 45 of its 46 rams were on those. 58 died: 34 shot by players, 13 rammed (booked on no one), 6 by their own blast, 3 planet, 1 wall, 1 teammate | – | **B1** |

### The same run, the same state (run)

| Run | Result |
|---|---|
| The lab, twice | identical apart from the step times |
| W1: 48 Waves matches, twice in-process and once more in a second process | identical at every second; combined sum `bffc04b94507ec68` |
| W9: a level of mine with every W6 object and every enemy type and behaviour, plus a wall of each W5 material, a zone with a current and a guarded zone. Duel and Waves × wall, soft and wrapping edge, 30 min each, twice, then all again in a second process | Identical at 1,801 checkpoints each; combined sum `677cf78934ac9d4d` both times. NaN 0. Ships or loose objects inside a wall or a body: 0. 2,000–5,000 turret shots, 24–111 objects set off, 0–6 deaths on the star per run |
| W5: 30–150 containers in a chain, twice | identical |

## 4. Obstacles (Hinder)

### H1. A wave's ship pushes what stands at its place into a wall, and a buried ship can lock the match

**What (run, W8, W10, W11).** When a ship of a wave comes in, `Respawns.bringIn` checks whether anything overlaps its place. If so, it moves those ships and loose objects straight away from the place by the sum of the radii plus 1 e. It does not look at walls.
- **A player.** A bomber (radius 9) comes in 15 e from a wall face, beside a player (radius 6) hovering 6 e from the face. Both places pass the checks.
  - The player is moved 16 e, to 1 e inside the wall.
  - The push-out then drives it to 6 e inside and holds it there.
  - Full gas toward the face it came through does not move it. Toward the wall's ends it slides inside the wall until the end, where it is destroyed.
- **A ship of the same wave.** Two bombers of one group are placed 5 e apart, 10 and 15 e from a wall. The second to come in pushes the first 19 e, so its centre lands 4 e inside the wall, and it is then held 9 e inside.
  - Under Modern it stayed there for the whole 300 s, with all 180 of its hull.
  - The player's bot shot the other bomber at 70.9 s and hunted on for the remaining 229 s without hurting the buried one. The wave was never beaten and the match was not over.
  - Under Klassisk the deadly wall destroyed the buried bomber at 3.0 s and the match ended normally. A player who does not move survives inside a deadly wall, though (W8 under Klassisk).
- Both the game's `Simulations.check` and the editor's `LevelCheck.check` return no problems for these levels. The editor calls the same check (read: `Checks.java` line 119).
- Two places of one group that overlap are easy to make: a pasted ship, or a tight formation at a hangar mouth. Places that coincide exactly are pushed in +x (`Respawns.java` line 171).

**Where.**
- `Respawns.java` lines 84–93 (`bringIn`) and 145–169 (`pushAside`, with `away` at line 171).
- `LevelRules.java` line 228 asks for only the enemy's own radius of room around its place. It does not check that two places of one wave do not overlap.
- `Mover.pushAwayFrom` (line 425) pushes a centre that is inside a wall further in. That is round 2's N4, unchanged, and it is what makes the burial permanent.

**Why it matters.**
- FX_R04.19: an object must never remain inside a wall after a step.
- FX_R09.01.04 (`klar`): a match of the Waves that cannot end under the standard rule set.
- This is the class of fault that W5's H1 and round-2 D2 closed. The W5 gate fixed it for gates with a room rule (3 r + 1, `LevelRules.java` line 334). W6's computer ships open it again for enemy places.
- W6's own tools make groups and waves in the editor (FX_R11.22). Building those levels is what the wave's human check asks a person to do.
- No shipped level is affected. Vågbrytaren has no walls, and its enemy places lie 300 e or more apart and 300 e or more from the edge.

**What would change it.**
- Ask the same room around an enemy's place that gates have: the enemy's radius plus twice the largest radius plus 1. Refuse two places of one wave that overlap.
- Or push aside only toward free room, as the start points do.
- Making the push-out lead a centre out of a wall rather than into it (round 2's N4) would make any remaining case undo itself in a step.
- A test or lab scene should show a wave coming in beside a wall, with nothing left inside.

## 5. Defects (Brister)

### B1. The minelayer runs into its own fresh mines

**What (run, W1, W3, W7).**
- `Combat.layMine` puts an anchored mine at rest 1 e behind the ship's circle, along the nose (`Combat.java` lines 171–203).
  - When the ship moves backward relative to its nose, it is on the mine within a step or two.
  - That happens when it has turned to brake or to aim. The bot lays mines whenever the spot behind it is 120 e from its team's mines (`DuelBot.java` lines 215–233).
- Arming holds off nearness only. The fresh mine is solid and has a hull of 1. The layer's impact sets it off, and the layer takes both the impact and the blast.
- In 48 Waves matches the minelayer laid 474 mines, 97 of them while moving backward.
  - It rammed 45 of those 97, at a median of 173 e/s. The mine's median age was 0.02 s.
  - Of 58 minelayer deaths, 13 were rams and 6 were its own blast.
- The ring guard flies the same ring path in the same group as the minelayer, and rammed its mines 17 times.
- Across all the matches, 15 enemies died by ramming and 11 by their own side's blasts. Only 6 % of all laid mines were set off by a player coming near.
- Scripted (W7): coasting at 151 e/s with the nose turned 180°, the minelayer rammed its mine at 151 e/s. It lost 100 to the impact (booked on no one) and 26 to its own blast. At 90° nothing happened.

**Where.** `Combat.java` lines 171–203 (`layMine` and `clear`); `DuelBot.java` lines 215–233; ADR `0065`, "just behind it, clear of its circle".

**Why it matters.**
- The minelayer is one of FX_R12.06's five enemy types (`klar`). In the shipped level it mostly removes itself, and it makes the waves it is in easier.
- `EnemyLadderTest` bounds deaths by "a body, a wall or a star" only, so it does not see these deaths.

**What would change it.**
- In the simulation, either of:
  - lay an anchored mine behind the ship's motion rather than its nose;
  - refuse to lay where the ship is closing on the place.
- Or let an unarmed mine take no harm from its own team.
- And have the bot lay mines only while it moves forward, and keep its team's mines out of its crash avoidance. The ring guard on the minelayer's path shows the second point.

### B2. The turret's lead ignores the drag on its shot

**What (run, W4).**
- The turret solves |p + v·t| = s·t with the muzzle speed s held constant (`Turrets.java` lines 195–217).
- On a level with drag, every shot slows (`World.java` lines 557–565), so it arrives late and passes behind a moving ship.
- The target ran at a steady speed, its engine holding it against the drag, and crossed 600 e off.

| Drag | Still | 100 e/s | 200 e/s | 400 e/s |
|---|---|---|---|---|
| 0 | 100 % | 95 % | 98 % | 94 % |
| 0.1 | 100 % | 48 % | **0 %** | **0 %** |
| 0.3 | 100 % | **0 %** | **0 %** | **0 %** |

- A zone's drag and current act on shots the same way (read), so a turret inside a zone with drag misses as well.

**Where.** `Turrets.java` lines 159–217; ADR `0062`, "It leads for the shot's speed and the ship's velocity, not for gravity or drag".

**Why it matters.**
- FX_R06.10 asks that a turret "take the shot's speed into account". With drag, the shot's speed is not its muzzle speed. Leaving out gravity is the lowest difficulty; leaving out the shot's own slowing is a wrong aim.
- A builder who puts a turret on a level like Kanalen (drag 0.1) gets a turret that never hits a moving ship. Nothing in the editor says so.
- The lab's and the tests' turret cases have no drag, and the lab's target stands still. A still target is hit in any drag, so neither could show this.
- This is the same kind of omission as W5's B2 (the predicted path ignored drag).

**What would change it.** The shot's distance under drag is s·(1 − e^(−d·t))/d. The meeting time can be found from that, for the level's drag at least, by a few steps of iteration. A lab row with a moving target on a drag level would show it.

### B3. A moving body passes through an anchored laid mine

**What (run, W7).**
- An anchored mine laid on a moon's ring is never moved or touched by the moon: `World.moveFreeBody` returns at once for anchored objects.
- In my run the moon covered the mine for 166 steps (1.4 s). At the deepest, the mine's centre was 0.7 e from the moon's centre.
- The mine stayed live, and it lies for 45 s, which is two passes of a 20 s moon.

**Where.**
- `Combat.clear` (line 206) tests walls, bodies where they are now, and loose objects, but not a moving body's path.
- `LevelRules.placement` refuses a level's anchored mine or turret in that path, for this very reason (lines 600–607; ADR `0062`, "A body on its circle does not push it aside either").

**Why it matters.**
- FX_R04.18: nothing passes through a solid body.
- A ship landed on the moon within 40 e of the buried mine would set it off from inside the moon (read: `Mines.step` looks at distance only; not run).
- A minelayer on a ring path round a planet with a moon is a natural level for the Waves.
- No shipped level has a moon and a minelayer.

**What would change it.** Refuse to lay a mine on a moving body's path, as the level check does. Or let a body that meets an anchored mine set it off or push it aside.

## 6. Notes (Noteringar)

- **N1. W5's open points.**
  - The code they are in is unchanged since round 2 (`git diff 90255f4 9a6a186`). The only changes are `Race` (it counts only the players' slots) and `Respawns` (H1's `bringIn`).
  - I did not run them again.

  | W5 point | Now |
  |---|---|
  | Round 2 N1: the soft cap is off in any zone with any pull or current, and in a gravity point's range | Unchanged. A star's range exempts as any body's does |
  | Round 2 N2: a dry racer drifting slowly toward its gate is never taken back | Unchanged |
  | Round 2 N4: the push-out drives a centre that is inside a wall further in | Unchanged, and now reached through H1 (run, W11) |
  | Round 2 N5: the predicted path leaves out the sling bonus | Unchanged (`Prediction` untouched) |
  | Round 2 N7: a racer can come back inside a moon | Unchanged. The enemies' places are kept off moving bodies' paths (read). B3 is the same kind of case for laid mines |
  | Round 2 N9: the lab has no W5 scene | Still none for currents above 450, gravity-point passes, a wrap into a wall, a return at a gate, or the path flown against the path predicted |
  | Round 1 N1 / N2: a level's drag dilutes a current; a current into a soft edge holds ships | Unchanged. B2 adds the turret's lead in a drag zone |
  | Round 1 N5: FX_R05.03's margin with the load | Unchanged. A mass pickup moves it: ×2 gives 1.11 e/s per hit, ×4 gives 0.56 (run, W6) |
  | Round 1 N9: gravity stops at a wrapping seam | Unchanged. Shockwaves, chains and the turret's aim also stop at the seam (read: `Waves.step` and `Turrets.aim` use plain distances) |

- **N2. Heat holds back the recharge across the whole reach.**
  - With heat 30 over a 400 e band, the heat is below the fighter's 10-a-second recharge for the outer third of the band. There, the lost recharge costs more than the heat (computed; run in W2).
  - The `0062` addendum says so. The customer should know that a star's reach is in effect a no-recharge zone with a hard edge.
- **N3. A mass pickup's reach goes beyond acceleration.** It also:
  - grounds a ship near a landable planet: ×4 cannot lift off from 80 e/s². FX_R07.09's start check does not know about pickups;
  - multiplies the push of hits and waves: ×0.25 turns a nearby bomb into a lethal throw at a wall;
  - turns a laden fighter's death into a medium blast from about ×3.7 (mass 50), with 2,000 over 1,000 e. That sets off containers 850 e away (computed from the trigger rule; one at 700 e went off in W6).

  All follow from "the ship's mass". The customer should choose the pickups' bounds (0.25–4) with these numbers.
- **N4. A ship pushed inside a deadly wall survives while it does not move (run, W8 under Klassisk).** The wall kills only on a move that touches it (`World.java` lines 677–679 and 440–444). A smaller form of H1.
- **N5. The turret's first shot can miss.** It fires when the barrel is within 2° of the meeting point. At 600 e that is up to 21 e off, wider than a fighter (computed; 2–3 misses in 53–90 shots in W4). This is a tuning value.
- **N6. A mine mostly pushes.**
  - The shipped mine's trigger (40 e) is 80 % of its damage reach (25 % of 200 e = 50 e). A ship that sets it off from the trigger's edge gets about a fifth of the 36 damage at the centre.
  - Measured: 8.7–18 damage and 88–95 e/s of push on a bare fighter. A level mine of strength 800 does 10–12 damage.
  - 6 % of the laid mines in the Waves runs went off because a player came near.
  - Whether that is a mine is for the customer and the playtest.
- **N7. A turret fires through loose objects.** `Turrets.clear` looks only at walls and bodies. A turret behind its own containers or mines sets them off: in W4 a container 300 e in front went off at 0.65 s. A builder may count on it or be surprised by it.
- **N8. More than 64 explosives push less than 64.** The oldest fronts are replaced before they reach far. A fighter 300 e from 150 containers reached 717 e/s, against 823 e/s from 60. The `0062` text says a front may end early. It does not say the total push falls.
- **N9. A wave's slot keeps its earlier ship's mines.**
  - `FreeBodies.laidBy` counts by slot (line 211). A minelayer that comes into a slot whose last ship's mines still lie cannot lay until they expire: 34 s in W7.
  - Those mines' blasts are also booked on the slot's new ship.
  - Vågbrytaren puts its two minelayers in different slots (read), so only a builder's level shows it.
- **N10. `pickup.changeTime` of 0 makes a change last forever.** The value only has to be not negative (`Tuning.java` line 267). It is rounded to steps, so 0 or anything below half a step gives a change with no count-down (`Pickups.java` line 72, `Ships.java` line 289). A ×2 mass change was still there 60 s later (run, W13). The shipped value is 10.
- **N11. The mine trigger check uses the players' radius only.** A level mine's trigger must exceed the mine's radius plus the largest player ship's (`LevelRules.java` line 408). An enemy bomber (radius 9) or a ship grown by a pickup can touch a level mine with a trigger of 12–16 e before its centre gets within the trigger. Read, not run.

## 7. Does the lab cover W6?

**In part.** The scene "Föremålen i W6" measures:
- the star's pull against a planet's, its heat at five distances, and death on touch;
- the turret's hits on a still target, with and without gravity, its turn rate and its range;
- one chain of four, with its timing;
- a loose mine falling and an anchored one staying;
- a mass pickup halving the acceleration and a size pickup's radius.

It does not measure:
- the turret's lead on a moving target, which is FX_R06.10's point, nor anything on a drag level (B2);
- a laid mine, its arming, or laying while moving backward (B1);
- the computer ships or the Waves at all. There is no determinism check with W6 objects or enemies; the lab's two-run checks use Flyglabbet and the W4 weapons match;
- wave ships coming in beside walls (H1), or anchored objects against moving bodies (B3);
- heat and the recharge (N2), or a mass pickup's effect on lift-off, pushes and blasts (N3);
- more than 64 explosives (N8).

Also:
- The three trigger distances in the lab are computed from the formula, not measured.
- The scene draws no plot.
- W5's own gaps (round 2, N9) remain.

## 8. Not checked

- How any of it looks, sounds or feels: the star, the turret, the blasts, the Waves' difficulty, and whether a mine that pushes 90 e/s and harms 10 feels right.
- State sums on other operating systems.
- `./gradlew perf`, `check` and the soak.
- The editor's tools for paths, groups and waves. I only called the editor's check, through `LevelCheck.check`.
- Computer ships in a duel or a race on a level of mine with walls near their places. By reading, `Computers.start` uses the same `bringIn`, so H1 applies to ships in play from the start too. I did not run it.

## 9. The gate

**H1 must be fixed before the gate.**
- Enemy places need the room that gate centres got in W5, and places of one wave must not overlap. Or the push aside must look for free room.
- A test should show a wave coming in beside a wall with nothing left inside it, and a Waves match that ends.
- Fixing round 2's N4 at the same time would make any case that slips through undo itself.

**B1, B2 and B3 belong in this wave.**
- The minelayer should not lay into its own path. This is a fault in the laying rule and the bot together. FX_R12.06 is `klar`, and its minelayer kills itself in a third of its deaths.
- The turret's lead should know its shot's drag.
- A laid mine should not lie inside a moon.

Each is a small change. None touches a shipped level except B1, which shows on Vågbrytaren.

**The Notes can wait, but two need the customer's word.**
- N3: the mass pickup's bounds.
- N6: what a mine should do to the ship that sets it off.

Everything else W6 added does what its numbers say, and the same way every time.
