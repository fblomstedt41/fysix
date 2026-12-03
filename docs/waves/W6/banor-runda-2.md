# W6: review of the levels, round 2

**Reviewer:** level and mission critic (`banor`). **Date:** 2026-12-03. **Reviewed:** commit `f09a0e5`. Round 1 is `banor.md`, of `fa526c3`. **Platform:** macOS 26.2, arm64.

**Where I ran things:**

- Everything ran in `git clone --shared` copies in my own scratch folder:
  - `banor-w6r2`, `banor-w6r2b` and `banor-w6r2c` at `f09a0e5`;
  - `banor-w6r2d` at `2260ac6`, as a baseline. It has the H1 fix but not B1 or B2.
- My probes (`Zz*.java`) were added to those clones only. Their output is in the session scratchpad, under `banor-w6r2-out/`: `out/` and `out2/` for `f09a0e5`, `base/` for the baseline.
- I built nothing in the repository's working tree and committed nothing. The only file I wrote there is this report, which is untracked.

Severity: **Obstacle** (*Hinder*: the gate must not be passed), **Defect** (*Brist*: to be fixed in the wave), **Note** (*Notering*). The note numbers are new to this report. Round 1's findings are called "R1 H1", "R1 N5" and so on.

## Verdict

**0 Obstacles, 0 Defects, 6 Notes.**

- **R1 H1 is closed.**
  - A player that lands dry now comes back at its start after 2.0 s, fuelled, with its lives.
  - Every bot match I played on the shipped Vågbrytaren ended: 816 of 816, the longest at 569 s. In round 1, 1 of 72 was still running at the 1,500 s cap.
  - I found no state that nothing can act its way out of. What remains needs a person to do something (N1, N3, N6).
- **R1 B1 is closed.** Bot seats now land on the pad and fill up: 264 refuels in 816 matches. On the baseline it was 0 in 792.
- **R1 B2 is closed on Vågbrytaren.**
  - The wave-1 drones now come in on idle, landed players and shoot.
  - 15 of 16 idle runs ended, against 12 of 16 in round 1. The 16th is held by a dry enemy lying next to the idle players (N6).
- **All three fixes were needed.** On the baseline, with H1 alone, a bot that hopped dry on the pad was never landed for 2 s, so the rescue never caught it. One match was still running at 3,600 s, and two more took 1,760 s and 1,918 s.
- **The ladder's 17 of 24 at 300 s are slow fights, not locks.**
  - Played on with the same seeds, all 24 ended by 442 s: of the 17, 12 won and 5 lost.
  - My copy of the ladder reproduces the ADR's 300 s table exactly.
- **The W5 levels are unchanged where they should be.**
  - All 30 races give the same output as round 1, byte for byte.
  - All 180 duels ended. 178 are identical; one pair on Bastionerna changed (see below).
  - W5's B1, the camp on Bastionerna, is as before: the bot never destroyed a camper on a pad.

## What I ran

Checked, meaning run or read by me.

**Reading:**

- The diffs of `2260ac6`, `c0e47ea`, `4fd88e3` and `6b61634`, and ADR 0065's addenda of 2026-12-03.
- The new tests named there.
- In `DuelBot`: `think`, `task`, `service`, `attack`, `awayFromCrash`.
- In `sim`: `Landing`, `Abilities.dry`, `Respawns.comeBack` and `place`, `Ships.refill`, `Combat.fire` (recoil), and `World` lines 358–369.
- `git diff fa526c3 f09a0e5 -- assets/` is empty. No level, data or text file changed since round 1.

**The builder's tests, rerun** with `--rerun-tasks --no-build-cache`. All 140 passed:

| Test | Tests |
|---|---|
| `ComputerShipTest` | 21 |
| `RespawnTest` | 10 |
| `BotFlightTest` | 4 |
| `BotLevelsTest` | 5 |
| `ComputerShipsTest` | 16 |
| `DuelLevelsTest` | 4 |
| `GravityRolesTest` | 7 |
| `RaceBotTest` | 1 |
| `GameSessionTest` | 48 |
| `ShippedLevelsTest` | 4 |
| `WavesGameTest` | 6 |
| `CheckTest` | 14 |

**Start and editor checks:**

- `Simulations.check`: 136 of 136 combinations had no problems. The combinations are the same as round 1's: every level, both rule sets, every mode, 1–4 fighters.
- `LevelCheck.check` with `Shipped.play()`: 0 problems on each of the 12 levels.

**Vågbrytaren, with players flown by the duel bot (bot seats), under the shipped rules (no time limit):**

- **Round 1's 72 matches, same seeds, cap 1,500 s.** The players were medium bots with afterburner and four bombs; the enemies were easy, medium and hard.
- **A sweep of 720 matches, cap 3,600 s:**
  - both rule sets × enemies easy, medium and hard × player bots easy, medium and hard × 1–4 players × seeds 0–9;
  - afterburner; no bombs on even seeds (the setup's default), four on odd seeds;
  - seed 0 seeded as the game seats its bots (the slot).
  - Caveat: hard bots draw no randomness (`aimError` 0), so the cells with hard players against hard enemies repeat across seeds.
- **A copy of `EnemyLadderTest.playWaves`:** same pilots, bots, seeds and random first second, played on to 3,600 s.
- **The baseline:** the 72 and the 720 again, on `2260ac6`.
- **Recorded for each match:**
  - the result and the time of each wave;
  - player deaths by cause, with the place of each death by a body or a wall;
  - returns without a death (the rescue);
  - refuels, meaning fuel rising from below 30 to above 95 while landed on `verkstaden`;
  - the longest time a player was dry in the air and dry while landed;
  - enemies that ran dry.
  - A state dump at 300, 900, 1,800 and 2,700 s and at the cap.

**Vågbrytaren, targeted probes:**

- **R1 H1 again.** A copy of the level whose only wave is the group `minor` (the two ring ships), one player, both rule sets, all three enemy levels. The player variants:
  - idle on its start;
  - burns its tank hovering, then lands dry upright;
  - the same, then a medium bot takes the seat once the player is back;
  - lands dry with its nose along the surface for 60 s, then turns it up;
  - flies beyond the pull to (700, 3000), burns its tank there and floats, then fires outward for 20 s.
- **R1 B1 again:** the pad trace.
- **R1 B2 again:**
  - idle players: 1–4 players, both rule sets, easy and medium enemies, 900 s;
  - the drones' 60 s trace;
  - the one idle run still on at 900 s, traced to 1,800 s.
- **Starts:** 1–4 players, both rule sets.
- **Deaths at the pad:** the last 2 s before each of 7 bot deaths at the pad, traced.

**The W5 levels (cheap re-runs of round 1's probes):**

- 30 races;
- 180 duels;
- the Bastionerna camp: 3 starts × 300 s per camper place, three bot levels, both rule sets.

**Not done:**

- `./gradlew :ai:slowTest`. I copied the Waves half of `EnemyLadderTest`. I did not run its duel half or `BotLadderTest`; the builder reports both pass on `6b61634`.
- The telemetry review's grid. My 720-match sweep stands in for it.
- Nobody flew anything by hand. I looked at no image.

## Vågbrytaren

**Verdict:** sound. The three round-1 findings are fixed. N1–N6 are left for the playtest and the customer.

### Does a Waves match on Vågbrytaren now always end?

**With bot seats, measured: yes in every match.**

| Run | Matches | Won | Lost | Not ended | Longest | Rescues | Refuels on the pad |
|---|---|---|---|---|---|---|---|
| Round 1's 72, `f09a0e5` | 72 | 17 | 55 | 0 | 431.8 s | 0 | 28 (in 16 matches) |
| Round 1's 72, round 1 (`fa526c3`) | 72 | 12 | 59 | 1 at 1,500 s | — | — | 0 |
| Sweep, `f09a0e5` | 720 | 213 | 507 | 0 | 569.3 s | 2 | 206 (in 131 matches) |
| Ladder copy, `f09a0e5` | 24 | 14 | 10 | 0 | 442.3 s | 0 | 30 (in 18 matches) |
| Round 1's 72 + sweep, baseline `2260ac6` | 792 | 184 | 607 | **1 at 3,600 s** | — | 23 | **0** |

**Round 1's two long matches:**

- The match still running at the cap (Klassisk, easy, three players, seed 0) now ends, won at 362.4 s.
- The one that ran 961 s (Modern, easy, two players, seed 2) now ends, lost at 358.4 s.

**By enemy level, in round 1's 72 matches:**

| Enemies | Won | Lost | Round 1 (won, lost, capped) |
|---|---|---|---|
| easy | 13 | 11 | 11, 12, 1 |
| medium | 4 | 20 | 1, 23, 0 |
| hard | 0 | 24 | 0, 24, 0 |

**What held the baseline's long matches** (`base/r2-sweep-modern-dumps.txt`): each time, a player hopping dry on the pad in crash avoidance. That is R1 B1's loop.

- In the match still running at 3,600 s (Modern, medium enemies, two hard players, seed 7), the first player was at (4000, 3471–3473) with fuel 0.0–0.2 from 900 s on. The last enemy, the minelayer, ran dry at 1,622 s and lay landed under the planet.
- The hopping ship is never landed for 2 s, so the H1 rescue does not catch it.
- On `f09a0e5` these three matches end at 459, 292 and 516 s.

**The ladder's 17 of 24 at 300 s.**

- **My copy matches the ADR's table exactly.** At 300 s:
  - easy: won seeds 1 and 5; still on seeds 0, 2, 3, 4, 6 and 7; scores 11, 2, 11, 12, 12, 1, 12, 14;
  - medium: all 8 still on;
  - hard: lost seeds 0, 1, 2, 4 and 6; still on seeds 3, 5 and 7.
- **Played on, all 17 ended:**
  - easy: 6 won, at 304–378 s;
  - medium: 6 won (304–395 s) and 2 lost (302 and 409 s);
  - hard: 3 lost, at 373–442 s.
- **They are slow fights:**
  - the longest single wave took 160 s (hard, seed 5, wave 5);
  - no player was rescued, none sat dry on the ground, and no enemy ran dry;
  - two easy matches had a bot dry in the air for 32 s and 48 s.
- At 300 s the last waves (5 and 6) are simply still being fought.

**Dry players in the sweep:**

- 19 matches had a bot dry in the air, for at most 63.8 s.
- No player sat landed dry longer than 1.98 s: the rescue took it at 2.0 s, twice.
- All those matches ended.

### R1 H1: the stranded player

**The reproduction** (`out/r2-strand.txt`, `out/strand.txt`), the same in all 6 combinations of rule set and enemy level:

- **The player that burns its tank:**
  - landed dry on `kärnan` at 250.73 s, at 47.8 e/s;
  - came back at 252.72 s on start 0, at rest, with fuel 100, hull 100, shield 50, lives 3 and 2.0 s of protection.
- **With a medium bot taking the seat after the return,** the match was won at 291–343 s: the bot hunted and shot both ring ships.
- **The idle player with a full tank:**
  - the ring ships still came no nearer than 1,268–1,274 e in 600 s, as in round 1;
  - this is no longer a lock, because the player has fuel and can go out (N3).
- **On the shipped level with bot seats,** see the table above.

**Judgement:**

- H1's cause, a dry player landed off the pad, is closed.
- The rule covers only a ship that is landed. That means upright within 20° (`landing.maxTilt`) and at rest on a surface. See N1.

### R1 B1: refuelling on the pad

**The pad trace** (`out/pad-trace.txt`; Modern, two players, seed 2):

- Player 1 landed on `verkstaden` at 204.56 s, at 46.1 e/s, with fuel 33.2 and hull 5.8.
- It stayed landed. Its fuel was 100.0 at 207.31 s and its hull 95.8 at 209.06 s (`serviceUntil` 0.95). It then took off and went back to the fight.
- In round 1 the same seat made 222 one-step landings in 120 s with fuel 0.0–0.2.

**Counts:**

- 264 refuels in 816 matches at `f09a0e5`, in 165 of them.
- 0 in the baseline's 792.

**No new crashes at the pad:**

- I counted player deaths by a wall or a body within 200 e of the pad's middle, above y = 3,380.
- At `f09a0e5` there were 12 in 816 matches: 10 by a wall, 2 by the planet. Five of them are one hard-against-hard run repeated.
- On the baseline there were 11 in 792: 9 and 2.
- I traced 7 of them (`out/r2-pad-deaths.txt`). At impact all 7 were in crash avoidance:
  - five were thrown by a ram or a blast (`DAMAGED by SHIP` or `WAVE`) just before. Four of them fell onto the pad's top at 115–336 e/s, and one onto the planet beside it;
  - two skimmed the planet's surface at 174 and 298 e/s and struck the end of the pad's slab (N5).
- Three of the 7 had been heading for the pad in the 2 s before. The B1 exception was not what killed them: each died thrusting away under crash avoidance.
- One of the two end-face deaths (Klassisk, hard against hard) does not occur on the baseline. One case cannot tell B1 apart from the match simply going another way.

### R1 B2: drones hanging at the edge

**Idle players** (`out/respawns.txt`, 900 s):

- 15 of 16 runs ended, all lost, at 46.6–808.2 s.
- In round 1, 4 of these 16 had not ended at 900 s: easy enemies, three and four players, both rule sets.
- All 79 returns came back on their own start, at rest 3 s later. None was destroyed within 5 s; in round 1, 2 of 55 were.

**The drones** (`out/idle-trace2.txt`, four idle players, easy, Modern):

- At 60 s all three were within 708–996 e of the planet's centre and had fired 319 shots between them.
- In round 1 two of them sat at their entry points with speed 0 and fuel 60.0.

**The 16th run** (Klassisk, easy, four idle players; `out/r2-idle-trace.txt` to 1,800 s):

- The drones came in and fired 244–250 shots each in 120 s. Eight player lives were lost.
- Between 240 and 360 s `drönare-2` ran dry and landed on the planet at (4160, 2575), 124 e from player 3, with hull 4.1. It is still there at 1,800 s. The other two drones died on walls, at 342.65 s and 380.36 s.
- The wave waits for the players to shoot a harmless, dry ship lying beside them (N6). B2's hanging did not occur.

**Does wave 1 end?**

- With bot seats, wave 1 ended in every match in which a player survived it.
- With idle seats the match ends when the players lose, except in the 16th run. In three of the idle runs the drones crashed on their own first, so wave 1 was beaten before the loss.

**Judgement:** closed for Vågbrytaren. N4 covers a smaller gap the fix leaves elsewhere.

### The starts

Unchanged from round 1 (`out/starts.txt`):

- Every ship landed on `kärnan` at 0.258 s.
- At 4.98 s each was still landed, 3.97 e from its start, with hull 100, shield 50 and fuel 100.
- This holds for 1–4 players under both rule sets.

## The W5 levels

**Verdict: unbroken by the fixes. W5's B1 is as before.**

**Races** (`out2/races.txt`): 30 of 30 finished. The output is byte for byte the same as round 1's.

**Duels** (`out2/duels.txt`): 180 of 180 ended, with no time limit.

- 178 are identical to round 1.
- Two differ: Bastionerna, Klassisk, four hard bots, seeds 0 and 1. Hard bots draw no randomness, so these are one run. It now ends at 276.4 s with winner 2, against 240.2 s with winner 0.
- The difference is the B2 change, which acts where nothing pulls the attacker. Round 1's B2 analysis showed that Bastionerna's shields make such places near a landed ship.

**Bastionerna camp, W5's B1** (`out2/camp.txt`):

- A camper on the south-west or north-west pad was destroyed 0 times, for every bot level, start and rule set. A ship in the open was destroyed 9 of 9 times.
- North-west pad and open places: identical to round 1.
- South-west pad: the attacker now spends more of its 900 s in crash avoidance against the shield (hard bot: 260 s, against 111 s) and in service. The hard bot hit the camper 3–4 times, against 4–5.
- So the bot still cannot break the camp. W5's B1 stays with the two-person playtest, as before.

## Findings

### N1 — Note. The rescue covers only a dry ship that is landed; dry ships lying tilted or floating are not brought back, and nothing tells the player

**What.** `World` lines 362–369 bring a player back only when it is dry and `ships.landed`. A ship counts as landed only if it touched down upright, within 20° of the surface's normal. Two dry states fall outside that:

- **Lying tilted on the planet.** In my probe the ship lay at rest on the planet, not landed, for 57.2 s while its nose pointed along the surface. Then I turned the nose up: it landed at 308.24 s and came back at 310.23 s.
- **Floating beyond the pull.** Vågbrytaren has no drag and no pull beyond r = 3,000, so a dry ship there drifts for good.
  - In my probe it ran dry at (615, 3005), r = 3,385, and drifted at 19 e/s toward the corner.
  - Then it fired outward for 20 s. The cannon's recoil, 0.05 × 600 / 10 = 3 e/s per shot at 6 shots a second (`cannon.json`, `fighter.json`, `Combat.fire`), carried it into the pull.
  - It fell and was destroyed by the planet at 261.38 s, at up to 382 e/s. It lost a life and came back.

**Why it is not an Obstacle.**

- Turning costs no fuel (`Abilities`), and firing moves a dry ship that is not landed. A dry player can always act its way out.
- Among bots, a dry spell in the air lasted at most 63.8 s in 720 matches, and every match ended.

**Why it matters.**

- No text explains the rescue. The HUD shows "Bränsle 0", and there is no message in `sv.json` or `en.json`.
- A person lying on its side on the planet, or drifting dry in the dark, does not know that turning the nose up, or firing, is the way out.

**For the playtest.**

### N2 — Note. The rescue is a full refill at no cost

**What.** A rescued ship comes back through `Respawns.place` and `Ships.refill`, which restores:

- hull, shield, energy, fuel and every magazine, the bombs included;
- the ship's place, at its start;
- 2 s of protection.

It keeps its lives. The race's rescue costs `race.respawnPenalty` (5 s); this one costs nothing.

**Why it matters.**

- A person with a nearly empty tank can burn it, settle anywhere upright, and 2 s later be whole at home, with bombs.
- On Vågbrytaren the gain is small. The pad mends almost as fast (hull 5.8 → 95.8 in 4.5 s, measured), and the starts are beside it. What is gained is the jump home from under the planet and the bombs.
- It bears directly on the customer's question 1 in ADR 0065: come back free, lose a life, or stay. I make no recommendation.

### N3 — Note. The ring ships still never come to the planet

- The minelayer and the ring guard come no nearer than 1,268–1,274 e to a ship on its start in 600 s. This is unchanged.
- With the rescue it is no longer a lock: a player always has fuel to go out, and a bot seat goes out and beats them.
- R1 N3 stands: the description's "fiender som kommer in från kanterna" ("enemies that come in from the edges") does not hold for these two ships.

### N4 — Note. B2's limit is the shot's reach (1,800 e), but bots fire only within 500–1,000 e

**What.**

- `DuelBot.attack` line 896 now holds over a landed target only within `muzzleSpeed × shotLife`, which is 1,800 e for the cannon. That applies only where nothing pulls the attacker.
- `mayFire` and `think` (line 279) fire only within `firingRange × eagerness`, 1,000 × 0.5, 0.75 or 1, which is 500, 750 or 1,000 e (`bots.json`).
- So an attacker adrift between about 1,000 and 1,800 e from a landed target in a pull still hangs still without firing.
- Unchanged by the fix: the hold also applies at any distance when a wall stands between the attacker and the point above the target (lines 897–898).

**On Vågbrytaren it cannot happen.**

- An adrift ship is at r ≥ 3,000. A ship landed on the planet is at r ≈ 456. The distance between them is at least 2,540 e.

**Elsewhere (read, not run).**

- Among the shipped levels the geometry exists only around Tvillingarna's small moon (radius 90, range 700).
- Bots do not land there; a person could.

**Why it matters.** The fix holds for this wave level. A future level with a landed target near the edge of a weak pull could bring B2 back, as a pause.

### N5 — Note. The pad's ends are a step on the planet's top

**What.**

- The slab `verkstaden` spans x = 3,900–4,100 and y = 3,445–3,465. At its ends the planet's surface lies at y = 3,438.75.
- So each end face stands from 6.25 e to 26.25 e above the ground: a step across the top of the planet.

**Measured.**

- Two bot deaths in 816 matches struck an end face, at (3893, 3447) and (3893, 3454). Both bots were skimming the surface in crash avoidance, at 298 and 174 e/s.
- The same deaths occur on the baseline. The level has not changed since round 1.

**Why it matters.**

- Round 1 checked that nothing fits under the slab. It did not consider a ship sliding along the surface into its end.
- It is visible and rare. Whether people clip it when hugging the planet, which is the level's idea, is for the playtest.

### N6 — Note. A dry enemy lying beside idle players still holds a wave (R1 N5, continued)

- In 1 of 16 idle runs, a drone ran dry and landed on the planet 124 e from a player. It stayed there to 1,800 s.
- Computer ships are not rescued (by design, ADR 0065), and the wave waits for it to be shot.
- It takes seats that never act. In 816 bot matches only one enemy ran dry, and it was shot.
- This is not a lock in play.

### Round 1's notes

- **R1 N1, N2, N3, N5, N6 and N8 stand as written.** The level file, the data and the texts are unchanged. I did not re-measure the cost of each wave (N1) or the bending of shots (N2). "Överlev vågorna" is still the HUD's line (N8).
- **R1 N4**, being shot just after coming back: 0 of 79 idle returns were destroyed within 5 s, against 2 of 55 in round 1. The enemies now move differently. It is still for the playtest.
- **R1 N7 is closed.**
  - `EnemyLadderTest` now plays under the shipped rules, stops itself at 300 s and counts undecided matches apart.
  - Its 17 of 24 undecided matches all end when played on.

## Verdict for the gate

From the level side, **the gate may pass:**

- R1 H1, B1 and B2 are fixed and measured.
- In 816 bot matches on Vågbrytaren none failed to end, and the longest took 569 s.
- I found no state in which nothing that can act can reach anything.

The gate still waits on the human playtest and the customer's signature. The customer's answer to ADR 0065's question 1 decides the rescue's terms (N2).

## What I could not check

- **Whether a person ends up dry, tilted or drifting, and finds the way out (N1),** or uses the free refill (N2). Nobody flew the level.
- **Anything about feel, fairness to people, sound, or how the level looks.** I looked at no image.
- **"Always ends" for every possible match.** I showed it for 816 bot matches, 16 idle runs and the scripted cases above, and reasoned about the remaining states from the code. That is not a proof for all inputs.
- **The duel half of `EnemyLadderTest`, and `BotLadderTest`.** I did not run them; the ADR reports both pass at `6b61634`.
- **The telemetry review's own grid.** I did not rerun it.
