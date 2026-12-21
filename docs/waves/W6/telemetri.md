# Telemetry analyst's report, W6

Date: 2026-12-02. Reviewed commit: `fa526c3` (branch `w6`), in a `git clone --shared` of its own outside the repository. Written by the review agent `telemetrianalytiker`, in English at the customer's request. I have not changed code, tests, requirements or data, and I have not committed. This file is the only thing I wrote in the repository. I have not read or judged the other reviewers' files in this folder.

Labels: **Obstacle** (the gate must not pass), **Defect** (to be fixed in the wave, or accepted by the customer), **Note**. The numbering is new for this report. Findings from earlier reports are named "W5 D1", "W4 B1" and so on.

**Outcome: 0 Obstacles, 3 Defects, 8 Notes.**

**Telemetry has no Obstacle for the gate**, but the mode Waves does not always end among bots (D1, D2), and the minelayer mostly destroys itself (D3). The caller asked five things:

- **Are W5 D1 and D2 answered by the duel bot?** Mostly yes.
  - Touching bots no longer stop fighting. No soak match has resting contact between ships (W5: 28).
  - Every one of the 321 time-outs ends when run on, all by 481 s. At W5 two never ended.
  - The bots from Gruvan's shelves no longer fall to the floor. Under Klassisk they lost 7 of 210 lives to a wall (W5: 273 of 296).
  - The landed, dry bot still points its nose away from the surface under it and never fires. In the duels that is now rare, because the bots refuel on Gruvan's and Bastionerna's pads. On Vågbrytaren, whose pad stands on a planet, it becomes a lock (D1).
- **Imbalance among the duel bots?** The difficulty steps are steep (N3).
  - Medium beat easy 112 to 2 in the soak's duels, and hard beat medium 101 to 5.
  - In three- and four-player matches the one hard bot wins 85–90 % of the decided matches. An easy bot makes 0.23 kills per life it loses.
  - The soak cannot say whether the start places are fair, because the difficulty decides the duels.
- **The mode Waves on Vågbrytaren (912 matches):**
  - **Not every match ends.**
    - In 2 of the 720 matches of my grid, bot players and enemies were still in play at 1,800 s: a dry bot player bounced on the pad (D1), and the one enemy left lay landed and dry under the planet.
    - All 10 matches of four players who give no controls, against easy enemies, also ran to 1,800 s. Two of the three wave-1 drones held still from start to end (D2).
  - **Planets and walls kill few enemies:** 0.44–0.72 % of the enemy ships that came into play, against ADR 0065's bound of 2.5 %.
  - **Their own team's mines kill more:** 145 enemy ships in the grid (D3).
  - **One player alone almost never wins.** Among bots, 1 of 198 single-player matches was won, and most were lost in waves 1–3 (N4).
- **Why do 321 of 1,000 soak matches reach the 180 s limit?**
  - Most are three- and four-player matches on Gruvan and Bastionerna. Bots now dodge, fly to pads and shelter, and need more shots for a hit (5.4 against W5's 2.8).
  - None of the 321 is locked. All end by 481 s, and only one had a 60 s spell without a hit between ships before the limit (N1).
- **W6's objects in play** (my two test arenas, 240 matches; and the minelayer and bomber in the waves):
  - Chains of containers and mines go off one after the other and stop. At most 11 shockwaves were under way at once, against a cap of 64.
  - Turrets caused 4–9 % of deaths, and stars 14.
  - The bots never seek a pickup, and the duel bot still never drops a bomb (N5).

**The numbers do not show whether the game is fun.** They show how bots play each other. They do not show how the bots, the waves, the enemy types or the objects feel to a person. That is for the playtest (section 7).

## 1. How I checked

| What | How |
|---|---|
| The soak (checked) | `./gradlew soak` in my clone at `fa526c3`: **1,000 matches, 17,034,797 steps, 887 decided, 113 drawn, 321 ended by the 180 s limit, 0 problems.** These are the same as the gate's run at `c060901` that the caller gave. It took 25 min on a heavily loaded machine. |
| Replay of the soak (checked) | A program outside the repository (`SoakProbeW6`), built from `git archive fa526c3` of `format`, `sim`, `ai` and `assets`. It follows `SoakTest` at this commit: the five duel levels, the rules `(n/5) % 2`, `2 + (n/10) % 3` players, each slot's difficulty turn, bot seeds `n·4+i`, the random first second, `Pilot(fighter, i, lives)`, and the weapons cannon, bomb, mine and shrapnel. **It reproduces all 1,000 rows of `build/soak/matcher.jsonl`** (steps, winner, time-out, and the shot, ram, own and crash counts), with 0 differences. It also logs every kill, hit (with the weapon), shot, landing, collision, sling, explosion and loose object; and per ship, its speed, fuel, pad time, stillness, and how often it chose each priority (`DuelBot.doing()`). |
| Time-outs run on (checked) | The 321 time-outs again, with a 3,600 s limit instead of 180 s. |
| Mode Waves (checked) | `WavesProbe`, on `levels/vagbrytaren.json`, as `EnemyLadderTest` sets it up: three lives each, full bombs, afterburner, one team, `Bots.computer` for the enemies, and a 1,800 s limit to catch matches that do not end. The shipped rules have none. Three sets of matches: |
| | **Grid:** 1–4 players flying duel bots of each level × enemies at each level × Modern and Klassisk × 10 seeds. That is 720 matches, each with a random first second for the players. |
| | **Scripted:** 1 or 4 players who give no controls ("none"), or new random controls every half second ("random"), against each enemy level and under both rule sets, 5 seeds each. That is 120 matches. |
| | **As the game sets it up:** no random second, the bot seed is the slot (`GameMatch.java:93–103`, `:159–167`), one match for each player count, player level, enemy level and rule set. That is 72 matches. |
| Objects (checked) | Two test levels I made outside the repository, both accepted by `Simulations.check`. **Objektgruvan** is Gruvan with 2 turrets, 10 containers in three groups, 5 anchored and 2 free mines, and 6 pickups. **Objektrymden** is Vågbrytaren's field as a duel level, with a star, 2 turrets on the planet, 9 containers, 8 anchored mines in a ring and 4 free ones, and 6 pickups. On these, 240 bot matches on the soak's schedule, with a 600 s limit. |
| Traces (checked) | `TraceW6` replays a match step by step. I traced the locked Waves match (seed 4, four easy players against medium enemies, Modern) from 200 to 420 s, and one bounce on the pad step by step. I also traced soak match 739 (Bastionerna, Klassisk), where a ship reached 1,291 e/s. |
| Dry tanks (checked) | `DryProbe`: duels on Gruvan and Grottan under Modern, with every pair of levels and 4 seeds. Both tanks are drained (`SetTuning fuel.engineRate 200`) when the two bots first come within 600 e of each other. That is 72 matches to 900 s and 18 more to 300 s that print the end state. |
| The ladders (checked) | `./gradlew :ai:slowTest` in my clone: `BotLadderTest` and `EnemyLadderTest` pass (5 tests, 0 failures). Their reports are `ai/build/bots/stege.md` and `fiender.md`. |
| Read | In `ai`: `DuelBot`, `ComputerBot`, `Orders`, `SoakTest`, `BotLadderTest`, `EnemyLadderTest`, `BotWorlds`. In `sim`: the mine-laying part of `Combat`, `EnemyWaves`, the landing parts of `Landing` and `World`, the dry engine in `Abilities`. In `client-core`: the Waves parts of `GameMatch` and `DuelSetup`. Also ADRs 0062, 0063 and 0065, the plan's W6 section, `bots.json`, the enemy ship files, `mine.json`, `bomb.json`, `vagbrytaren.json` and both rule files. |

In total 2,563 matches and about 145 hours of game time, all run outside the repository (section 10). I also discarded a first `DryProbe` setup that drained the tanks at the start, because the bots then landed too far apart to show anything. The recorder that checks the invariants (`Rec`) watched 2,473 of the matches: all but the `DryProbe` runs. Words as before: **checked** (I ran or traced it), **read** (in the code or a document), **assumed**.

## 2. Key figures

From the soak (1,000 matches) unless another set is named. "W5" is my W5 report at `e854ee2`, with the simple bot.

| Measure | W5 (`e854ee2`) | W6 (`fa526c3`) | Limit or comparison | Assessment |
|---|---|---|---|---|
| Failed step, NaN, ship in a wall, ship outside a walled field | 0 | 0 in the soak, and 0 in the 1,473 other matches the recorder watched | 0 | **Holds** |
| Matches on the soak's 180 s limit | 11 | **321** (208 of them decided by lives) | Shipped rules have no time limit | N1 |
| Time-outs that do not end when run on | 2 of 11 | **0 of 321**: median end 221 s, all by 481 s | 0 | **Holds** (W5 D1 answered for the duel levels) |
| Matches with resting contact between ships | 28 | **0** | – | W4 B1 answered |
| Duels decided, of 68: Tvillingarna / Grottan / Månringen / Gruvan / Bastionerna | 39 / 2 / 31 / 45 / 0 | 66 / 67 / 67 / 63 / 67 | – | The mirror of W5 N1 is gone |
| Duel deaths in the same step as the opponent's | 68.9 % | 4.2 % | – | – |
| Mean duel length (s), in the same order | 125 / 76 / 112 / 65 / 35 | 125 / 100 / 122 / 137 / 105 | – | N1 |
| First death in a duel, median (s) | 40.9 / 25.5 / 30.3 / 19.4 / 10.4 | 46.3 / 27.4 / 35.2 / 23.4 / 19.8 | – | – |
| Deaths: shot / ram / wall / planet / wave (own) | 77.7 / 16.3 / 4.7 / 0.41 / 0.88 % | 95.1 / 3.3 / 1.06 / 0.30 / 0.22 % (6,314 deaths) | – | – |
| Matches with a death by planet or wall: 2 / 3 / 4 players | – | 3.8 / 7.0 / 12.1 % | 7.5 % for duels (ADR 0063); more crowded matches reported, not bounded | **Holds** for duels |
| Gruvan's shelf starts, lives lost to a wall, Modern / Klassisk | 36 of 267 / 273 of 296 | 0 of 215 / 7 of 210 | – | **W5 D2 answered** |
| Duels by difficulty, harder–easier–drawn: medium–easy / hard–easy / hard–medium | – | 112–2–6 / 110–0–0 / 101–5–4 | Harder wins over half (plan) | **Holds**; N3 |
| Three / four players: wins by the hard bot, of decided | – | 266 of 296 / 223 of 261 | – | N3 |
| Kills per life lost: easy / medium / hard | – | 0.23 / 0.77 / 3.38 | – | N3 |
| Shots per cannon hit: easy / medium / hard / all | 2.82 (one bot) | 6.31 / 5.66 / 4.91 / 5.37 | – | N1 |
| Duels: wins by start place 0 / 1 | 60 / 57 | 149 / 181, but the harder bot sat in place 1 in 180 of 340 duels | 50 ± 5 % (plan, W8) | **Cannot be judged** (N3) |
| Share of thinking time: avoid crash / dodge / service / attack / patrol | – | easy 19 / 10 / 9 / 62 / 0; hard 17 / 5 / 5 / 73 / 1 % | – | – |
| Pad landings; time on pads | 0; 0 s | 320; 1,238 s (Gruvan and Bastionerna) | – | Bots refuel in duels |
| Time in Bastionerna's shelters | 35 s | 17,264 s | – | – |
| Bombs dropped by duel bots | 0 | **0** (four carried by every bot) | – | N2 |
| Sling bonuses per Modern match: Tvillingarna / Månringen | 3.68 / 2.74 | 6.0 / 5.7 | – | – |
| Top speed; share of time above 450 e/s | 884 e/s; 0.87 % | **1,291 e/s** (Bastionerna, Klassisk); 3.32 % (Bastionerna Klassisk 6.9 %) | Hard cap 1,500 | Holds; N6 |
| Most shots / shockwaves / loose objects at once | 88 / 4 / 0 | soak 55 / 2 / 0; waves 116 / 6 / 9; arenas 66 / 11 / 23 | 2,048 / 64 / level A | Holds |
| Ships overlapping after a step; move beyond the speed | 0.0 e; 0.34 e | 0.0 e; 0.029 e | 0.1 e | Holds; W5 N7's 0.34 e went with the resting contacts |
| **Waves:** grid matches still on at 1,800 s | – | **2 of 720**; 6 more ran 1,000–1,800 s | Shipped rules have no time limit | **D1** |
| **Waves:** four players who give no controls, against easy enemies, still on at 1,800 s | – | **10 of 10** | – | **D2** |
| **Waves:** enemy ships dead of a planet, wall or star | – | easy 0.72 / medium 0.44 / hard 0.60 % of ships (6–14 % of matches) | 2.5 % of ships (ADR 0065) | **Holds** |
| **Waves:** enemy ships dead on their own team's mines | – | 145 of 11,593 ships in; **138 of 408 minelayer deaths** involve its own mines | – | **D3** |
| **Waves:** bot players that stayed landed on Vågbrytaren's pad for more than one step | – | **0** of 1,980 player ships (792 matches); 169 ran dry | – | **D1** |
| **Waves:** one player wins, among bots | – | 1 of 198 | – | N4 |

## 3. Defects

### D1. A bot cannot land on Vågbrytaren's pad: it hovers until dry, then bounces on the pad for good, and a match can lock

- **What (checked).**
  - **Not one landing lasts.** In all 792 Waves matches of the grid and the game's setup, every landing by a bot player on the pad `verkstaden` lasted exactly one step: in all 1,980 player ships, the steps on the pad equal the landings on it. No bot player was ever refuelled or mended there.
  - **Dry players.** 169 player ships ran dry, in 101 matches. 31 matches had 50 or more landings on the pad, which are bounces.
  - **For comparison:** in the duel soak the same bot makes 320 landings on Gruvan's and Bastionerna's pads and stays for 1,238 s in all.
  - **Trace of the locked match** (grid seed 4, four easy players against medium enemies, Modern):
    - At 348 s player 3 turns to the pad for fuel (25 left). It hovers 135–145 e above the pad until 413 s, switching between going to the pad and avoiding a crash, and burns its whole tank there.
    - Dry, it falls onto the pad at 150 e/s (36 shield lost).
    - From then on it lands every 65 steps. **Step by step** (416.217 s): it lands, the pad gives 0.2 fuel in that step, and the next step it gives full thrust away from the planet. It lifts off, spends the 0.2, and falls back.
    - The last enemy, the ring guard `ringvakt` (an enemy fighter on the ring path), ran dry later and lies landed under the planet at (3859, 2566). Neither ship can reach or see the other. **The match was still running at 1,800 s.**
  - **Other long matches.** The other grid match on the limit (four medium players against hard enemies, seed 2) has the same bouncing player and one enemy left on its path with 6 fuel. Six more matches ran 1,069–1,770 s. Three of them ended when the last enemy, dry, fell into the planet or a wall, and three when the last player was shot down.
- **Why (read).**
  - In `DuelBot.awayFromCrash` (`DuelBot.java:570–582`), a body that the engine-off path ends on always pushes the bot away. The exemption for sinking onto a pad covers the walls under it (`:584–588`), not a body under it. Vågbrytaren's pad stands on the planet `kärnan`, so every path that settles onto it "ends on" the planet.
  - The crash comes first in the priority order (`:290–292`), before the pad (`:300`).
  - A landed ship lets go of the surface when its thrust is above 0 (`World.java:316–319`). A dry ship gives none (`Abilities.java:57–59`), but the pad gives fuel at once, so the next step's thrust lifts it off again.
- **Why it matters.**
  - In the waves, a bot seat flies a duel bot on the players' team (ADR 0065). The shipped rules have no time limit (`modern.json`, `klassisk.json`: `timeLimit` 0, read).
  - A person who has lost all lives, with a bot teammate left, can be left watching a match that never ends. The pause menu still ends it (assumed from W5; I did not run the client).
  - Vågbrytaren's pad, meant to fill and mend team 0 between waves (ADR 0065), does nothing for bot teammates. They run dry over it.
  - FX_R12.02 ("refuel or repair when needed") is `klar`. It is shown in `BotPriorityTest` with a pad on a flat wall (read). It does not hold on the one shipped Waves level. Whether that changes the status is for `kravrevisor`.
  - It is the same failure as W5 D1's dry, landed bot, in a new place. In `DryProbe` the drained duel bots also ended landed with the nose at 81–99°, in "avoid a crash", firing 0–6 shots in some 250 s. They lay 1,500–5,900 e apart, so that run alone does not show the bot is at fault.
- **Severity: Defect.** It needs bots on the players' side, and the pause menu ends the match. If the customer reads FX_R09.01.04 or the plan as requiring that a Waves match with bot teammates always ends, it is an Obstacle. A test that would show a fix:
  - a bot low on fuel over Vågbrytaren's pad lands, is filled to 95 % and takes off, at each level;
  - and a Waves soak with run-on in which every match ends.

### D2. An enemy that sees its target landed holds still however far away it is; four landed players against easy enemies lock the waves

- **What (checked).**
  - **The locked matches.** In all 10 scripted matches of four players who give no controls against easy enemies (both rule sets), the match was still running at 1,800 s with wave 1 not beaten. The players land on the planet at their start points, 10 e above its surface.
    - Drones `drönare-1` at (400, 1000) and `drönare-3` at (400, 5000) never moved. Their speed stayed 0 and they fired no shot; their bot chose "attack" at every thought for 1,795 s.
    - The third drone shot down at most one player in some 350–420 s, holding its trigger for 15,100–17,400 steps, then ran dry and hit the pad, the planet or the field's edge.
  - **The same holds at the harder levels, but only for a while.** With medium and hard enemies, the same two drones held still for up to 115 s and 80 s, until the middle drone's kills put a player back in flight. Those matches were lost by the players in 107–181 s.
  - **One player who gives no controls** died within 87–116 s against easy enemies: there the drones did not hold still.
- **Why (read; the arithmetic is mine).**
  - Attacking a landed target, the bot climbs to `standoff` (300 e) over it, measured by the gravity at the target. Once it is at least half that height "above" the target, and no farther to the side than above, it gives no thrust and only aims (`DuelBot.java:871–888`). There is no limit on the distance.
  - For the drone at (400, 1000) and a player landed at (3830, 2577) under the planet, "up" at the target points away from the planet's centre. The drone lies about 2,740 e "above" and 2,610 e to the side, so it holds.
  - The drone is 4,118 e from the planet's centre, beyond its pull (range 3,000), so it stays exactly where it is. Its target is 3,770 e away, beyond any level's firing range (500–1,000 e), so it never fires.
- **Why it matters.**
  - A person who lands, for instance on the pad to refuel and mend as the level intends, would make enemies outside the planet's pull hang still while they sit. A wave cannot end while all players are landed and such an enemy waits (assumed for people; not tried with a person).
  - The same branch serves every duel bot against a landed target near a planet in a weightless field, such as Månringen and Tvillingarna. The soak does not show it, because the bots never land on planets there.
- **Severity: Defect.** For people it is a pause rather than a lock, ended by taking off. Among bots, or with passive seats, it locks the mode. A test that would show a fix: an enemy far "above" a landed target, outside any pull, closes in.

### D3. The minelayer lays mines in its own path and dies on them; the ring guard dies on them too

- **What (checked, grid of 720 matches).**
  - **Collisions.** Ships ran into laid mines 514 times: 513 enemies and 1 player.
  - **Enemy deaths.** 145 enemy ships died of the collision: 112 minelayers, 32 enemy fighters and 1 drone. 77 % of these collisions came within 2 steps after the mine was laid, at a median of 245 e/s. A collision breaks the mine's hull of 1, and its blast hurts the ship as well.
  - **Of 408 minelayer deaths, 138 (34 %) involve its own mines,** by collision or by its own mine's blast. Players shot down 237. 499 minelayers came into play.
  - **The minelayer hardly threatens the players.** Mine blasts hit players 82 times in the 720 matches. Blasts of bombs and mines together killed at most 16 of the 4,480 player deaths. Minelayers rammed 9 players to death.
  - The 32 fighters are mostly `ringvakt`, which flies the same ring path as the minelayer and meets its mines on the next lap.
- **Why (read).**
  - `Combat.layMine` puts an anchored mine 1 e behind the ship's circle along its heading, at rest (`Combat.java:162`, `:179–191`).
  - The bot lays one whenever no team mine lies within `mineSpacing` of that spot, it has rounds and it is not landed (`DuelBot.java:215–239`). It does not look at which way the ship is moving.
  - A bot that brakes or turns points its nose against its motion, so "behind" is where it is going. The mine lets its own team pass without going off, but an anchored object still hurts what hits it (ADR 0062).
- **Why it matters.**
  - The enemy type that should make waves 5 and 6 harder blows itself up about a third of the time, in a way a person will see.
  - These deaths are counted as OBJECT, not as planet or wall. They fall outside ADR 0065's bound, although they are deaths by the level rather than by the opponent. Counted with planets and walls, the enemies' crash share in the grid would be 1.9 % of ships instead of 0.6 %.
- **Severity: Defect.** Two ways to fix it: lay only while moving forward faster than some speed, or let a team's mines not hurt its own ships. A test that would show a fix: a minelayer on Vågbrytaren's ring, with no one to fight, lives through its 45 s and lays its eight mines.

## 4. Notes

### N1. The 321 time-outs are slow fights, not locks

- **Measured (checked).**
  - **All 321 end when run on:** median 221 s, 290 by 300 s, the last at 481 s (match 299, Bastionerna, Klassisk, four players). No resting contact, no failed step.
  - **Where:** Gruvan 111, Bastionerna 109, Månringen 55, Tvillingarna 42, Grottan 4. By number of players: 48 duels, 107 with three, 166 with four.
  - At 180 s, 244 of them had two ships with lives left, 71 three and 6 four. Only one had no ship-on-ship hit in the last 60 s.
  - In 208 of them the leader on lives at the limit won, so the soak counts them as decided.
- **Why so slow (checked).**
  - Bots need 5.4 cannon shots per hit, against 2.8 at W5.
  - They spend 17–19 % of their thoughts avoiding crashes, 5–10 % dodging and 5–9 % flying to pads.
  - They sit in Bastionerna's shelters (17,264 s in all) and on pads (1,238 s).
  - An easy bot makes 0.23 kills per life it loses, so matches with two easy seats drag on.
  - 36 of the 68 Gruvan duels and 23 of the 68 Bastionerna duels had a spell of 60 s or more without a death.
- **Assessment.** Not degenerate in the way W5's stuck pairs were. Whether a three- or four-player match on Gruvan or Bastionerna feels too long to a person is for the playtest (question 5).

### N2. W5 D1 and D2: answered on the duel levels; the bombs are still dead weight

- **W5 D1 (checked).**
  - Stuck pairs are gone: 0 matches with resting contact, against 28.
  - Only 10 ships ran dry within 180 s, 9 of them on Bastionerna. That is because the bots now refuel at pads where a level has them, and give up a trip after 25 s.
  - All time-outs end (N1).
  - The mechanism behind the lock is still there: a landed, dry bot keeps pointing away from what it stands on (D1). It now matters on Vågbrytaren, not on the duel levels.
- **W5 D2 (checked).** Gruvan's shelf starts lost 0 of 215 lives to a wall under Modern and 7 of 210 under Klassisk. At W5 the figures were 36 of 267 and 273 of 296. The look-ahead now includes the time the engine needs to stop the ship (`DuelBot.java:562–564`, read).
- **Bombs (checked, read).** The duel bot is given no bomb mount (`Orders.duel`, read) and dropped 0 bombs in the soak. Each bot in the soak still carries four (`Pilot(fighter, i, lives)` is a full load), and so does a bot seat in the game, which starts with a full magazine (`DuelSetup.java:342`). W5 N3 stands.

### N3. The difficulty steps hold, and are steep; start places cannot be judged

- **Measured (checked).**
  - **Soak duels:** medium beat easy 112–2 (6 drawn), hard beat easy 110–0, hard beat medium 101–5 (4 drawn).
  - **Crowded matches:** each three-player match has one bot of each level. The hard bot won 266 of the 296 decided ones. In four-player matches, hard won 223 of 261.
  - **`BotLadderTest` at `fa526c3`:** 38–1–1, 40–0–0 and 36–1–3. Matches with a death by planet or wall: easy 4.2 %, medium 2.5 %, hard 1.7 %, against a bound of 7.5 %. It passes.
  - **`EnemyLadderTest` passes.** The drone at medium beat easy 40 of 40, and at hard beat medium 36 of 40. The fighter did so 37 and 39 of 40.
- **Start places (checked).** Start place 1 won 181 duels and place 0 won 149. But the soak's turn put the harder bot in place 1 in 180 of the 340 duels, and only 7 duels were won by the easier bot. The soak's start-place figures measure the turn, not the levels. The plan's 50 ± 5 % proof is for W8; it will need bots of one level.
- **Assessment.** The plan's automatic proof holds with a wide margin. Whether the gap is right for people is the wave's human check: can one win against easy and lose against hard (question 4)?

### N4. The waves: one player alone almost never wins; the last waves are slow

- **Measured (checked, grid).**
  - **One player:** 1 win in 180 grid matches (a hard bot against easy enemies) and 0 of 18 as the game sets it up. Of the 179 losses, 47 came in wave 1, 87 in wave 2, 25 in wave 3 and 20 later. Against hard enemies, one bot as the game sets it up was down in 25–37 s.
  - **Four players:** they won 48 of 60 matches against easy enemies, 27 of 60 against medium and 6 of 60 against hard. Four medium bots against medium enemies won 6 of 20.
  - **Time to beat each wave, median (s):** 22, 39, 38, 35, 54, 69. Waves 5 and 6 are the longest. Their tails, 1,046 s and 1,517 s, are D1's matches.
  - **Enemies by planet, wall or star:** 39 of 5,410 ships at easy, 16 of 3,676 at medium, 15 of 2,507 at hard (0.72 / 0.44 / 0.60 %). That is within ADR 0065's 2.5 %. Counted by matches, as the plan words it, it is 14.2 / 6.7 / 6.2 %.
  - **Bombs:** bombers dropped 1,344 bombs. Bomb blasts hit players 181 times and killed 9 of them.
  - **Players:** of the bot players' 4,480 deaths, 42 were against a wall (the field's edge or the pad) and 20 against the planet.
- **Assessment.** The level was tuned for four medium bots (ADR 0065). Bot evidence says one player meets a wall at wave 2, two enemy fighters. Whether one person can beat the waves is for the playtest (question 2).

### N5. Objects in play: chains go off and end, caps hold; bots ignore pickups

- **Measured (checked, 240 matches on my two arenas).**
  - **All 240 matches end,** the longest at 344 s, with no problem, no NaN, no object or ship in a wall, and no overlap. At most 23 loose objects and 11 shockwaves were present at once.
  - **Chains:** objects going off within 0.75 s and 800 e of each other came in groups of up to 9. On Objektrymden, every container went off in every match, at a median of 16–28 s. Most went off with no ship booked (−1): a turret's shot, or a loose object drifting into an anchored mine. In a chain, each blast followed the one before by about 10 steps, as the front reached it.
  - **Turrets** caused 33 of the 862 deaths on Objektgruvan and 76 of the 834 on Objektrymden. **The star** killed 14 ships.
  - **Pickups:** 73 of 720 placed on Objektgruvan and 20 of 720 on Objektrymden were taken, by ships passing by. The bots have no rule to seek them.
  - **On Objektgruvan,** one group of containers placed in the air went off a few seconds after the start (median 5.9 s), with no ship booked. That fits a fall of about 1,100 e onto the floor (assumed; not traced).
- **Assessment.** The mechanics hold up under bots. My arenas decide most of these numbers, so they say nothing about a shipped level: none ships with turrets, pickups, containers, level mines or stars. In play, W6's objects exist only as the minelayer's mines and the bomber's bombs. That a bot never takes a pickup is not required by FX_R12; whether people miss it is for the playtest.

### N6. Under Klassisk a bot's crash avoidance can speed it up to 1,291 e/s

- **Measured (checked).**
  - The 11 fastest ships, above 900 e/s, were all on Bastionerna under Klassisk, which has no soft cap. There, 48 of 299 ships passed 700 e/s; under Modern, 0 of 299.
  - **Trace of match 739, slot 2:** from 141.5 to 144.5 s it chose "avoid a crash" at full throttle and sped up from 1,068 to 1,290 e/s, heading for the middle of the field. It had done the same at 131–133 s. It went 359 e beyond the soft edge.
  - **Wall deaths there:** Bastionerna under Klassisk has the most of any level and rule set, 24. 23 of them came with no hit in the 1.5 s before, at a median of 223 e/s and up to 956 e/s.
- **Why (read; the arithmetic is mine).**
  - The look-ahead grows with the time the engine needs to stop the ship (`DuelBot.java:562–564`). At 1,290 e/s and 169 e/s² that is about 9 s, some 11,600 e: longer than the 10,000 e field. So the path always reaches the far edge.
  - The edge pushes the bot toward the middle from where the ship is (`:606`). While it is on the near side and flying inward, that push is forward.
- **Assessment.** Within the hard cap of 1,500, and the planet-and-wall bound holds. It is degenerate flight that a person under Klassisk will see (question 5).

### N7. The soak still hides how a time-out would end, and covers neither the waves nor the objects (W5 N6, continued)

- **What.**
  - `matcher.jsonl` now has a `crashes` field, but a time-out still looks the same whether it would end at 190 s or never.
  - The soak plays only the five duel levels, which have no objects, and never the mode Waves. D1, D2 and D3 lie outside it.
- **What it would need:**
  - a run-on, or a flag, for time-outs;
  - a Waves part on Vågbrytaren with bot players of each level, including runs with landed or passive players;
  - and, per match, pad landings that last more than one step.

### N8. What I looked for and did not find

In the 2,473 matches the recorder watched:

- no failed step, NaN, ship in a wall, or ship outside a walled field;
- no overlap of ships after a step (largest 0.0 e) and no move beyond the speed larger than 0.029 e;
- no speed above 1,291 e/s (cap 1,500);
- at most 116 shots, 11 shockwaves and 23 loose objects at once;
- no loose object that is not a number or lies in a wall;
- no number that grows without bound: fuel only falls between pads, mines stay at most 9 at once (six per minelayer).

The longest a ship stood still in the soak was 29 s (match 265, Tvillingarna, easy). Easy bots on Bastionerna hovered within 150 e of one spot for up to 88 s.

### Earlier findings at this commit

| Finding | Status at `fa526c3` |
|---|---|
| W5 D1, W4 B1: touching bots stop fighting; landed, dry bots lock | Touching: **answered** (0 contacts). Dry and landed: rare on the duel levels; the same mechanism locks on Vågbrytaren (D1) |
| W5 D2: Gruvan's shelf bots fall | **Answered** (N2) |
| W5 N1: the mirror on Bastionerna and Grottan | **Gone**: 67 of 68 duels decided on each |
| W5 N2: start place 1 wins three-player matches | Cannot be judged; the difficulty decides (N3) |
| W5 N3: bots use nothing W5 added | Pads and shelters: **now used**. Bombs: still dead weight (N2) |
| W5 N4, W4 N1, W4 N4: no chains; a wave's death booked as own | Chains now exist (N5). Booking: 14 deaths "wave (own)" in the soak; unchanged |
| W5 N6, W4 N7: soak data | Stands (N7) |
| W5 N7: 0.34 e move during contact | Gone with the contacts (0.029 e) |

## 5. What I could not check

- Whether the game is fun. How the bots, the enemy types, the waves and the objects feel to a person.
- Whether a person can land on Vågbrytaren's pad and refuel, and whether enemies hang still while a person sits landed (D2). Both are assumed from the code and the bots.
- Start-place fairness among bots of equal level: the soak mixes levels (N3).
- The client: the menus, the drawing, the recording of a Waves match, and the pause menu. I read only the setup parts of `GameMatch` and `DuelSetup`, and ran neither `quick`, `check` nor the game.
- Shipped levels with turrets, pickups, containers, level mines or stars: there are none (N5).

## 6. Verdict

There is no Obstacle from telemetry.

- **D1 and D2 should be fixed or accepted by the customer before the gate.** Together they mean a Waves match without a time limit need not end when bots fly the players' side, or when all players sit landed. If the customer reads FX_R09.01.04 or the plan as requiring that every Waves match ends, D1 and D2 are Obstacles.
- **D3 should be fixed or accepted before the playtest judges waves 5 and 6.**
- The notes need no action for this gate. N3's steep steps and N4's solo difficulty are for the human check. N7 matters for every later gate that relies on the soak.

## 7. Questions for the playtest

1. **Vågbrytaren's pad (D1, D2).** Land on the pad mid-wave and refuel. Does it work, and how long do you sit? While you sit, do enemies far out hang still? With a bot teammate low on fuel, does it ever land, or does it hover over the pad until dry? Among bots, no landing on the pad lasted more than one step.
2. **One player alone (N4).** Play the waves alone on medium enemies. How far do you get? Among bots, one player lost in wave 1 or 2 in 134 of 179 lost matches, and won 1 of 198.
3. **The minelayer (D3).** In waves 5 and 6, watch the minelayer. Does it blow itself up on its own mines, and do its mines ever trouble you? Among bots, a third of minelayer deaths came from their own mines.
4. **The difficulty levels (N3).** Duel the easy, the medium and the hard bot. Can you win against easy and lose against hard? Among bots, medium beat easy 112 to 2, and hard won about nine in ten crowded matches.
5. **Long and fast matches (N1, N6).** Play three or four on Gruvan and Bastionerna. Does the match drag (among bots about half run past 180 s)? Under Klassisk on Bastionerna, do bots streak across the field at over 1,000 e/s, and does it look wrong?

## 8. Reproducing the numbers

- **The soak:** `SoakProbeW6` reproduces `build/soak/matcher.jsonl` row for row (section 1). To look at one soak match, run `TraceW6 <assets> soak <n> <from s> <to s> <every steps> <slots>`.
- **A Waves match:** `TraceW6 <assets> waves 4 easy medium modern 4 200 420 240 3,5` replays D1's lock. `WavesProbe <assets> <out> 4 none easy modern 0 5` gives D2's five Modern matches.
- **Seeds:** in the grid, players are seeded `seed·10+slot` and enemies `seed·1000+slot`, after a random first second drawn from the seed.

## 9. What the numbers do not show

They show how bots of three levels play each other, how computer ships fly the shipped waves against bot players, and how W6's objects behave on two test levels of mine. They do not show whether the game is fun, whether the bots feel fair, whether the waves feel harder and harder, or whether the enemies, mines, turrets and pickups add anything a person cares about. Those are for the playtest.

## 10. Programs and data

All in the scratchpad, outside the repository. It may be emptied on restart: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/telemetri-w6/`.

- `repo/`: the clone at `fa526c3`. In it are the soak's `build/soak/rapport.md` and `matcher.jsonl`, and the ladders' `ai/build/bots/stege.md` and `fiender.md`.
- `src/` and `classes/`: a `git archive` of `format`, `sim`, `ai` and `assets` at `fa526c3`, compiled.
- `probe/`: `Rec.java`, `SoakProbeW6.java`, `WavesProbe.java`, `TraceW6.java`, `DryProbe.java` and `CheckLevel.java`.
- `arenas/`: `objektgruvan.json` and `objektrymden.json`, made by `mkarenas.py`.
- `out/soak/` (the replay), `out/cont3600/` (time-outs run on), `out/waves/` (grid, scripted, game), `out/arena/`, and the traces `out/trace-*.txt`.
- Analysis: `an_soak.py`, `an_soak2.py`, `an_waves.py` and `an_waves2.py`.
