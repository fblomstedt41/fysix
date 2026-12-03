# W6: review of the levels, at the gate

**Reviewer:** level and mission critic (`banor`). **Date:** 2026-12-02. **Reviewed:** commit `fa526c3` (branch `w6`). It includes `bc7bcb3`, which moved Vågbrytaren's start points onto the planet. **Platform:** macOS 26.2, arm64.

**Where I ran things:**

- Everything ran in two `git clone --shared` copies of `fa526c3` in my own scratch folder.
- I built nothing in the repository's working tree and committed nothing.
- My probe tests were added to the clones only. They are not in the repository.
- The only file I wrote in the repository is this report.

Severity: **Obstacle** (*Hinder*: the gate must not be passed), **Defect** (*Brist*: to be fixed in the wave), **Note** (*Notering*).

## Verdict

**1 Obstacle, 2 Defects, 8 Notes.**

**Vågbrytaren is a sound level, and the new starts hold:**

- All four start points hold under both rule sets, for one to four players.
- After a lost life, every ship came back on its own start point and was at rest 3 s later.
- The waves can be won and they can be lost.
- Each wave sends more hull and shield than the one before. Measured, they get harder on the whole, though wave 4 is a dip.
- Gravity's role (shelter) is real.

**The mode can still lock (H1).**

- A match of the Waves ends only when every wave is beaten or every player is out. Neither rule set has a time limit.
- The two ships on the ring path (waves 5 and 6) never come within 1,100 e of a ship on or near the planet.
- A ship that runs dry anywhere but the pad stays there for good. The race's rule that brings a dry ship back does not apply in this mode.
- Put together, a player who is dry on the planet while the ring ships are left can neither finish the wave nor lose it.
- I saw the lock in one of 72 bot matches: it was still in wave 5 at the 1,500 s cap. I also reproduced it on purpose.

**Two bot flaws feed the lock and weaken the level:**

- **B1.** The duel bot, which flies a player's bot seat, can never refuel on Vågbrytaren's pad. The pad sits on the planet, and the bot's crash avoidance pushes it off every time it lands.
- **B2.** A computer ship that is "above" a landed target, in a 45° cone, sits still at any distance. On Vågbrytaren, two drones of wave 1 hang at the level's edge for as long as the players stay on their start points.

**The ten W5 levels are unbroken by W6's objects:**

- Every shipped level passes the simulation's start check and the editor's check.
- The racing bot finishes all five race levels in both rule sets, in both race modes, alone and four at a time, without a death.
- All 180 duel-bot matches on the duel levels ended, with no time limit.
- The W5 camp on Bastionerna (W5's B1) is unchanged by W6's duel bot. At every level it destroyed a camper on a pad 0 times in 900 s of trying per pad; the same bot destroyed a ship in the open 9 times in 9.

## What I ran

Checked, meaning run or read by me. Every probe's code and output is under the session scratchpad, in `banor-w6-gate/` (`repo/` and `repo2/` hold the probes `Zz*.java`; `out/` and `out2/` hold their output).

**Reading:**

- `assets/levels/vagbrytaren.json`; ADR 0065, including its addendum.
- In `ai`: `DuelBot` (`think`, `task`, `attack`, `awayFromCrash`, `layMine`), `ComputerBot` and `Orders`.
- In `sim`: `EnemyWaves`, `Computers`, `Respawns`, `Pads`, `Bodies.pull`, `Race.stillDry` and `World` lines 345–352.
- In the client: `GameMatch` and `GameData.checkPlayable`, and the Waves texts in `assets/text/sv.json` and `en.json`.
- My W5 reports.

**Start check:**

- `Simulations.check` on every level in `assets/levels` (twelve files, the flight lab included).
- For each: both rule sets, every mode the level names (each race level also as "first past the post"), and one to four fighters. In the Waves all players were on team 0, and the enemy classes were given.
- Result: 136 of 136 combinations, no problems (`out/simcheck.txt`).

**Editor check:** `LevelCheck.check` with `Shipped.play()` (the game's tuning, Fighter, rule sets, weapons, four players, enemy classes) on all twelve levels. Every level had 0 problems (`out2/editorcheck.txt`).

**The builder's tests, rerun:** `ComputerShipTest` (14), `CheckTest` (14), `WavesGameTest` (6), `ShippedLevelsTest` (4), `GameSessionTest` (48), `BotLevelsTest` (5), `ComputerShipsTest` (15), `DuelLevelsTest` (4), `GravityRolesTest` (7) and `RaceBotTest` (1). All passed, with `--rerun --no-build-cache`.

**`./gradlew :ai:slowTest`:** passed (`BotLadderTest`, `EnemyLadderTest`). This is the first enemy ladder measured with the new start points:

| Enemies | Score per seed | Waves beaten (of 48) | "Players won" | Ships in | Died of a body or wall |
|---|---|---|---|---|---|
| easy | 12, 4, 12, 13, 16, 13, 13, 14 | 41 | 8 | 233 | 2 (0.9 %) |
| medium | 17, 32, 18, 21, 30, 32, 15, 20 | 37 | 6 | 219 | 0 |
| hard | 32, 32, 19, 42, 42, 32, 42, 52 | 28 | 1 | 157 | 0 |

**Probes on Vågbrytaren:**

- **Gravity numbers:** the pull and escape speed at the start points, the pad, the ring and the enemy entry points; a cannon shot's bend past the planet, integrated through the level's own field.
- **The starts:** 1–4 players, both rule sets, players idle, enemies at medium, 40 s each.
- **Lost lives:** players idle so that the enemies kill them; 1–4 players, both rule sets, easy and medium enemies, up to 900 s. 55 returns in all.
- **Full matches:** 72 in all (2 rule sets × 3 enemy levels × 1–4 players × 3 seeds). The players were the game's bot seat: the medium duel bot with the cannon, on team 0, with afterburner and four bombs. The enemies were `Bots.computer`. The rules were the shipped ones (no time limit), with a cap of 1,500 s. I recorded each wave's start, end, lives lost and damage taken; how the enemies died; landings on the pad; enemies that ran dry; and where enemy cannon shots ended.
- **Traces:** idle players and the drones; a player bot at the pad; the ring ships with an idle player and with a dry one.

**Probes on the W5 levels:**

- **Races:** the racing bot on the five race levels, both rule sets; mode `race` with 1 and 4 racers, and `race-first` with 4 racers. 30 races, cap 600 s.
- **Duels:** duel bots on the five duel levels, both rule sets, 2–4 players, easy, medium and hard, 2 seeds each. 180 matches, no time limit, cap 900 s.
- **Bastionerna camp (W5's B1):** an idle ship on the south-west pad, then the north-west pad, then two open places, hunted by one duel bot. Each level, from three starts, for 300 s each, under both rule sets.

**Not done:**

- Nobody flew any level by hand.
- I looked at no image.
- I cannot judge whether the waves are fun, fair to people or readable, nor hear the wave's sound. Those are for the playtest (see the end).

## Vågbrytaren (mode Waves, gravity role "shelter")

**Verdict:**

- **Obstacle H1.**
- **Defects B1 and B2** (bot behaviour that this level exposes).
- **Notes N1–N6.**

### Is gravity's role real?

The description (line 49) says the planet "stands between you and the attacks and bends the shots", and that the pad on top "fills and mends whoever lands". The pad serves team 0, the players.

**The pull** (`out/gravity.txt`):

- 120 e/s² at the surface; 115 at the start points (r = 460).
- 49.6 at r = 700; 24.3 at r = 1,000; 7.5 at the ring (r = 1,800).
- 0 beyond r = 3,000, which includes every drone and fighter entry point (r ≥ 3,600) and all four corners.

**Against the engines:**

- The loaded Fighter does about 172 e/s². Every enemy class does 160–240 e/s².
- So the pull at the surface is 50–75 % of an engine. It slows every ship near the planet and makes approaching ships brake hard.
- No class is held down anywhere.

**Escape and orbit speeds:**

- Escape speed is 300 e/s at the surface and 95 e/s at the ring.
- Circular speed is 232 e/s at the surface and 116 e/s at the ring.
- The bots cruise at 220 e/s and approach at up to 250 e/s.
- A ship that dives straight in from the ring at approach speed would reach the surface at about 380 e/s, 6.3 times `landing.maxSpeed` (60). The enemies rarely crash, though: in the ladder, 0–2 of 157–233 ships died of the planet.

**Shots are bent.** A cannon shot (600 e/s, life 3 s) passing the centre at:

| Distance from centre | Bend |
|---|---|
| 550 e | 12.7° |
| 700 e | 9.1° |
| 1,000 e | 5.3° |
| 2,000 e | 1.6° |

At 800 e/s (a shot fired forward from a moving ship), the bend is 7.4° at 550 e and 3.4° at 1,000 e.

**The planet as cover.** Of 41,855 enemy cannon shots in the 72 matches:

- at most 4,632 (11 %) ended at the planet's surface (r < 462 e);
- 6,563 hit a player (16 %).

The first count is an upper bound. My probe could not tell a shot that hit the ground from one that hit a ship landed on it.

**Judgement:** the role is real, and it mostly comes from the planet's bulk and pull near the surface. Gravity's own part, bending shots, is a few degrees beyond 1,000 e. See N2.

### The start points (after `bc7bcb3`)

**Placement:**

- The four starts are 459.97 e from the centre: the ship's hull is 3.97 e above the surface.
- Each points straight out: the heading is within 0.02° of the outward radial.
- They are mirrored exactly, left–right and top–bottom.

**Measured** (`out/starts.txt`), for 1, 2, 3 and 4 players, Modern and Klassisk:

- Every ship touched the planet at 0.258 s at 29.8 e/s, below the 60 e/s limit. It landed on `kärnan` at once and took no damage.
- At 4.98 s each was still landed with hull 100, shield 50 and fuel 100. It had moved only the 3.97 e it fell.
- This holds for starts 3 and 4 under the planet too. `WavesGameTest` checks only the first two.

**After a lost life** (`out/respawns.txt`):

- All 55 returns of a player came back on the slot's own start point. None was hurt by the planet or a wall.
- Each was landed, within 10 e of its start, 3 s after coming back.
- `Respawns.taken` counts a body as occupying a start point. The planet does not: 460 > 450 + 6.

**The waves can be lost.** With idle players, every run against medium enemies ended lost, after 59–543 s. See N4 for being shot just after coming back.

### Can the waves be won and lost?

**Results of the 72 matches with bot players** (`out/matches.txt`):

| Enemies | Won | Lost | Capped at 1,500 s |
|---|---|---|---|
| easy | 11 of 24 (all six waves beaten; every run with three or four players, both rule sets, except the capped one) | 12 | 1 (H1) |
| medium | 1 of 24 (four players, Modern) | 23 | 0 |
| hard | 0 of 24 | 24 | 0 |

**Judgement:**

- Both outcomes occur, and they follow the difficulty.
- Against medium enemies, one medium bot beat at most two waves, and two bots at most four. Whether one human does better is for the playtest.
- Against hard enemies, no bot team beat more than three waves.

### Are the six waves harder one after another?

**What each wave sends** (hull + shield; the order is checked by `WavesGameTest`):

| Wave | 1 | 2 | 3 | 4 | 5 | 6 |
|---|---|---|---|---|---|---|
| Hull + shield sent | 75 | 240 | 315 | 365 | 595 | 810 |
| Ships | 3 | 2 | 5 | 6 | 7 | 7 |

**What each wave cost** (mean lives lost / damage taken per wave beaten):

| | Wave 1 | Wave 2 | Wave 3 | Wave 4 | Wave 5 | Wave 6 |
|---|---|---|---|---|---|---|
| Modern, easy enemies, 4 players | 0 / 40 | 0 / 35 | 0 / 72 | 0 / 108 | 0 / 231 | 1.67 / 639 |
| Modern, medium enemies, 4 players | 0.33 / 144 | 0 / 243 | 1.33 / 555 | 2.00 / 437 | 1.00 / 570 | 2.00 / 652 |
| Klassisk, medium enemies, 4 players | 0.33 / 144 | 0.33 / 224 | 1.67 / 578 | 1.67 / 458 | 4.33 / 935 | — |

**Judgement:** the trend is upward. Wave 4 (the bomber with its escorts, and the drones) cost less than wave 3 at medium in both rule sets and with three players. See N1.

### Does any wave lock?

**Yes. See H1.** I looked for every kind of lock:

**An enemy that cannot be reached:**

- None. The edge is a wall, and there are no inner walls.
- The strongest pull, 120 e/s², is below every engine.
- The pad's slab (200 × 20 e, `Pads.THICKNESS`) overlaps the planet in the middle. At its ends it leaves a wedge at most 6.3 e high, smaller than any ship (8–18 e across) or mine (10 e). Nothing can get under it.

**An enemy that never dies:**

- Every enemy has one life and no pad.
- An enemy that runs dry becomes harmless. It stays in play until shot, as the ring guard did twice: landed on the planet in one match, drifting on the ring in another (N5).

**An enemy that never arrives:**

- The ring ships (H1).
- Drones hanging in a "cone" at the edge (B2).

**FX_R07.13:**

- What the mode needs, the planet and the pad, is fixed. The pad is a slab of wall.
- An enemy cannot leave the field.
- Laid mines are anchored and are needed by nothing.

### The shared pad

**Reachable:**

- From starts 1 and 2 the pad's edge is 71 e away, about 175 e of arc to its middle.
- From starts 3 and 4, under the planet, it is about 1,270 e of arc away, or a hop over the planet.
- Player 3 (slot 2, which starts under the planet) reached and landed on it in the traced match (`out/pad-trace.txt`, 264.16 s).
- A ship that lands there with fuel is refuelled and mended. Measured: hull 66.7 → 69.4 in 9 s, while hopping (see B1).

**Fair:** the players fly together, so one pad on top favours starts 1–2 only in travel time. See N6.

**For the game's bot seat it is a trap.** See B1.

## The ten W5 levels

**Verdict: unchanged by W6. No new finding.**

- **Start check:** every W5 level passes `Simulations.check` under both rule sets for 1–4 players, in every mode it names (race levels also as `race-first`). This includes the new enemy classes and the mine weapon in the match. Every level has 0 problems in the editor's check.
- **Racing bot** (`out2/races.txt`): 30 of 30 races finished, with no death.

  | Level | Finish time (both rule sets) |
  |---|---|
  | Runt planeten | 35.8–36.8 s |
  | Snålskjutsen | 81.4–83.2 s |
  | Kanalen | 97.8–99.2 s |
  | Brunnen | 131.5–133.4 s |
  | Solvinden | 109.7 s |

- **Duel bots** (`out2/duels.txt`): 180 of 180 matches ended, with no time limit.

  | Level | Median end | Longest |
  |---|---|---|
  | Tvillingarna | 175–180 s | 310 s |
  | Grottan | 133–140 s | 173 s |
  | Månringen | 142–170 s | 295 s |
  | Gruvan | 188–240 s | 328 s |
  | Bastionerna | 252–276 s | 582 s |

  - Deaths: 1,282 by shot, 71 by ram, 18 by wall, 1 by shockwave, 1 by body.
  - Two Tvillingarna matches under Modern ended without a winner, meaning the last ships died in the same step.
- **W5's B1, the camp on Bastionerna** (`out2/camp.txt`):

  | Camper | Attacker (W6 duel bot, any level, either rule set) | Camper destroyed | Hits on the camper |
  |---|---|---|---|
  | On the south-west pad | 3 starts × 300 s | 0 | 0–5 per 900 s |
  | On the north-west pad | 3 starts × 300 s | 0 | 0–3 per 900 s |
  | In the open (spawn 0 or the middle) | 3 starts × 300 s | 9 of 9 | 92–101 |

  - The easy and medium bots never fired at a camper. The hard bot fired 37–44 shots per 900 s.
  - The bot spent 12–30 % of its time in crash avoidance against the shield's push.
  - **W6's duel bot does not change W5's B1.** It still cannot break a camp, so the question stays with the two-person playtest, on the terms in `banor-runda-3.md`.
  - The duel levels' bot matches all end only because the bots do not camp.

## Findings

### H1 — Obstacle. The Waves on Vågbrytaren can lock: a dry player and the ring ships, with nothing to end the match

**What.** Four things come together:

1. **Nothing ends a match while a player is in it.** A match of the Waves ends when the last wave is beaten, when every player is out, or when the time is up (`EnemyWaves.check`, line 102). Both shipped rule sets have `timeLimit: 0` (`assets/data/rules/modern.json` and `klassisk.json`, line 7), and the setup offers no limit.
2. **A dry ship is never brought back in this mode.** The rule that brings a dry ship back runs only for racers. `World.java` lines 349–352 call `race.stillDry`, and `Race.stillDry` returns false when no race is on (line 165). A ship that lands dry anywhere but the pad cannot take off again: the surface pull is 115–120 e/s².
3. **The ring ships never come in.** The minelayer and the ring guard (`vagbrytaren.json` lines 186–210, path `ringen` lines 212–251, radius 1,800 e) attack only a ship within `notice`, 600 e (`bots.json` line 30; `DuelBot.task` lines 326–329). A ship on the planet is about 1,340 e from the ring.
4. **Waves 5 and 6 send them.** After the hunters of those waves are shot, they are what is left.

**Measured.**

- **On a copy of the level whose only wave is the group `minor`** (`out/strand.txt`):
  - With one player idle on its start, at every enemy level, the ring ships came no nearer than 1,269 e in 600 s. They laid their 8 mines, never fired, and the match did not end.
  - With a player who burns its tank hovering over its start and lands dry (at 250.7 s), the ring ships came no nearer than 1,126 e. At 600 s the player was still landed with fuel 0.0 and hull 100, and the match was still on.
  - That player is stranded: it can neither win nor lose.
- **On the shipped level with bot players** (`out/matches.txt`, `out/matches-long.txt`), Klassisk, easy enemies, three players, seed 0:
  - Wave 5 began at 160 s and was still on at the 1,500 s cap.
  - The ring guard had run dry at 389.8 s and landed alive on the planet at (3572, 3159).
  - Player 1 was out of lives.
  - Player 2 sat landed and dry at (4394, 2771), off the pad.
  - Player 3 hopped on the pad with fuel 0.0–0.1 for over 1,100 s (B1).
  - That is 1 of 72 matches.
- **In a second match** (Modern, easy, two players, seed 2), wave 5 lasted 711 s:
  - The last player hopped dry on the pad from 460 s on.
  - The ring guard flew the ring until it ran dry at 909.5 s. The wave ended at 961 s.

**Why it matters.**

- The mode can lock. The only way out is "Avbryt matchen", and the result is then neither a win nor a loss.
- For people, it needs everyone left to be dry off the pad while only the ring ships, or ships hanging as in B2, remain. How often that happens is for the playtest.
- With a bot seat (B1) it happens without any human mistake.
- The HUD line "Liv {0}   Överlev vågorna" ("Survive the waves") suggests that holding out is enough. It is not, without a time limit.

**Possible remedies** (the builder's to choose):

- the race's dry rule (or a "lost" rule) for the Waves too;
- a time limit for the Waves, after which the players have survived, as ADR 0065 already provides for;
- ring ships that take on a ship from farther, or a ring nearer the planet;
- any of these together with B1.

### B1 — Defect. The duel bot can never refuel on a pad that sits on a planet, so a bot seat on Vågbrytaren ends up hopping dry on the pad

**What.**

- `DuelBot.awayFromCrash` (`ai/.../internal/DuelBot.java` lines 561–581) first pushes away from any body its predicted path ends on (line 570).
- The pad exception, `landingOn` and `aboveColumn`, applies only to walls.
- `verkstaden` lies 15 e above the planet's top (`vagbrytaren.json` lines 61–73). A ship on it predicts a path ending on `kärnan`, so the bot thrusts straight up (aim 1.57) every step it has fuel.

**Measured** (`out/pad-trace.txt`):

- Modern, two players: player 1 landed on the pad at 460.19 s with fuel 0.2. Its fuel then stayed between 0.0 and 0.2 for the next 120 s, while it made 222 landings on the pad in crash avoidance.
- Klassisk, three players: player 3 did the same from 264.16 s on.
- In the 72 matches, the pad-landing counts of 128, 196, 1,024 and 2,284 are this loop.
- Hull is still mended slowly, about 0.3 per second, because the pad serves it in the steps it is landed.

**Why it matters.**

- The game seats this bot in the Waves ("a bot's seat flies a duel bot of its level on the players' team", ADR 0065). It is the only teammate the game offers.
- A bot that goes to refuel is out of the fight for good, and it keeps the match alive (H1).
- Snålskjutsen's two pads are also 15 e above their planets. The racing bot does not stop there, so the W5 races are unaffected. I did not fly a duel bot to them.

**Remedy:** let the pad exception cover the body under a pad. The ADR's reasons for its bot values are the builder's; this is not a level-file fix.

### B2 — Defect. A computer ship "above" a landed target sits still at any distance; two drones of wave 1 hang at the edge while the players sit on their starts

**What.**

- In `DuelBot.attack` (lines 871–888), against a landed target, and always for a ship that carries bombs, the bot climbs to a point over the target. It does so only while it is below `standoff/2` or more to the side than above.
- Otherwise it returns `PlayerInput(0, 0, 0, aim)`: nose on the target, no thrust (line 888). Nothing checks how far away it is.
- In zero gravity it therefore never moves. Beyond r = 3,000 the planet does not pull.

**Measured** (`out/idle-trace.txt`, `out/idle-trace2.txt`, `out/respawns.txt`):

- `drönare-1` at (400, 1000) lies 43.5° off the outward direction of start 3, and `drönare-3` at (400, 5000) lies 43.5° off start 1.
- With three or four idle players at easy, both drones stayed at their entry points, speed 0 and fuel 60.0, "ATTACK", for 300 s.
- With four idle players, both did so for the 60 s I ran at medium. At hard, `drönare-1` did; `drönare-3` moved off once players had died and its nearest target changed.
- With one player at easy, `drönare-3` did the same.
- With three or four idle players at easy, wave 1 was not beaten after 900 s, with 0–2 player deaths.
- The players' bots go out and hunt the drones, so the bot matches finished wave 1. So does any player who takes off: the target is then no longer landed.

**Why it matters.**

- On a level whose idea is to shelter on the planet, a sheltering team waits for enemies that never come.
- The radar's arrow (`Radar`, line 80) does point at the nearest enemy, so the team can find them.
- With H1's other conditions it is one more way for a wave to stall.
- The bomber is unaffected in practice: it enters inside the pull (r = 2,600) and falls in.

**Remedy:** close in when the distance is beyond the firing range, as the code below line 888 already does for a target in the air.

### N1 — Note. "Harder and harder" holds by what is sent; measured, wave 4 is a dip

- The sent hull and shield rise in every step: 75, 240, 315, 365, 595, 810.
- The cost to medium bots dips at wave 4: lives 1.33 → 2.00 but damage 555 → 437 (Modern, four players); 776 → 533 (three players); 578 → 458 (Klassisk).
- At easy, wave 2 costs about as much as wave 1 (35 against 40).
- Whether people feel a steady climb is for the playtest.

### N2 — Note. The shelter is mostly the planet's bulk and its pull near the surface

- Gravity bends a passing shot 5–13° within 1,000 e of the centre, and up to about 11 % of enemy cannon shots end at the surface.
- Both are real but modest. The planet's role as cover would be nearly the same without its pull.
- What gravity does decisively here is slow every ship near the surface (50–75 % of an engine) and make diving in costly.
- The description's claim is true. It is a weaker use of gravity than Bastionerna's shields.

### N3 — Note. The description's "fiender som kommer in från kanterna" does not hold for the ring ships

- The minelayer and the ring guard come in at (5800, 3000) and (2200, 3000), 1,350 e from the planet's surface, not at an edge (`vagbrytaren.json` lines 186–210).
- The description is 50 words, as long as Bastionerna's, which W5 found long for a menu.
- The game shows it at the setup (`GameFlow` line 927).

### N4 — Note. A returning player can be shot soon after its protection ends

- Two of the 55 idle returns were destroyed 3.98 s and 4.47 s after coming back, by drones waiting near the start. Protection lasts 2 s (`respawn.invulnerable`).
- Only the playtest can say whether the starts get camped.
- ADR 0065's question 3, whether a wave's ships should come in protected, has its mirror here.

### N5 — Note. Enemies run dry and stay in play

- Enemies have their class's tank and no pad.
- The ring guard ran dry twice: at 389.8 s, when it then landed alive on the planet, and at 909.5 s on the ring.
- A dry enemy is harmless, but the wave waits for it to be shot. It is reachable, so this is not a lock by itself.

### N6 — Note. One shared pad, far from starts 3 and 4

- Starts 1 and 2 are about 175 e of arc from the pad; 3 and 4 are about 1,270 e.
- In a co-op mode this is a matter of travel time, not of fairness between rivals.
- The pad's slab cannot trap anything (see "Does any wave lock?").

### N7 — Note. The enemy ladder's 300 s limit counts survival as winning, so it cannot see a lock

- `EnemyLadderTest` plays the Waves with a 300 s time limit (`WAVES_LIMIT`). In the shipped game there is no limit.
- At `fa526c3` it reports "players won" 8, 6 and 1 times, against 41, 37 and 28 of 48 waves beaten.
- So at least some of those wins were time-ups, matches that the game would have let run on.
- The test bounds what it says it bounds; ADR 0065's "Players won" column is easy to over-read.

### N8 — Note. The texts are short and clear

- The HUD lines "Våg {0} av {1}   Fiender kvar {2}" and "Våg {0} av {1} om {2} s", and the results lines, are short and plain.
- "Överlev vågorna" is the only one that misleads (H1).
- I did not judge the English texts beyond reading them.

## What only a playtest can decide

- Whether a person ever ends up dry off the pad while only the ring ships remain (H1). If one does, the match cannot end.
- Whether a team that shelters on the planet notices the hanging drones (B2) and goes out for them.
- Whether one person can get through the waves at easy and medium, and whether the six waves feel harder one after another (N1).
- Whether coming back on a start point is fair while enemies wait near it (N4).
- Whether the shelter is felt: the planet as cover, and the bending of shots (N2).
- W5's B1: whether two people can break a camp on a Bastionerna pad. W6's duel bot still cannot.
