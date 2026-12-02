# Telemetry analyst's report, W5

Date: 2026-12-02. Reviewed commit: `e854ee2` (`main`). Written by the review agent `telemetrianalytiker`, in English at the customer's request. I have not changed code, tests, requirements or data, and I have not committed. This file is the only thing I wrote in the repository. Other reviewers are writing in this folder at the same time; I have not read or judged their files.

Labels: **Obstacle** (the gate must not pass), **Defect** (to be fixed in the wave, or accepted by the customer), **Note**. The numbering is new for this report. Findings from earlier reports are named "W4 B1", "W3 N3" and so on (`docs/waves/W4/telemetri.md`, `docs/waves/W3/telemetri.md`).

**Outcome: 0 Obstacles, 2 Defects, 7 Notes.**

**Telemetry has no Obstacle for the gate.** All 1,000 soak matches end. None has a failed step, a NaN, a ship inside a wall or a ship outside a walled field. The same holds for the 3,411 other matches and races I ran. The caller asked five things:

- **Do two-player duels on Bastionerna and Grottan nearly always end drawn, and why?** Yes: 68 of 68 on Bastionerna and 66 of 68 on Grottan. The cause is the soak, not the levels. After the random first second, two identical bots come back at the same moment at mirror-image start points, so every later life is played as an exact mirror. On Bastionerna, 136 of the 136 second and third lives ended in the same head-on crash at (5000, 4332), at 263 e/s. Give the bots one more random second after each respawn and 38 of the 68 Bastionerna duels are decided, 19 to each side (N1).
- **Do the bots crash into walls on Gruvan?** Yes, the ships that start on the shelves do. Under Klassisk, start points 2 and 3 lose 273 of their 296 lives on Gruvan against a wall, 269 of them on the floor or the low block that stands on it. 248 of Gruvan's 298 wall deaths under Klassisk had no hit, ram or explosion in the 1.5 s before. The bot drops from the shelf, lets gravity build up a fall of about 410 e/s, and starts braking too late. The four bombs it never uses make this worse: without them, Gruvan's wall deaths fall from 340 to 109 (D2).
- **Do three-player matches favour one start place?** Yes. Start place 1 wins 217 of the 295 decided three-player matches (74 %). On Grottan it wins 65 of 66, and on Tvillingarna and Gruvan 49 each. It starts alone on its side, as at W3 and W4 (W3 N3). This is not a mirror effect: it remains with the extra random second (N2).
- **Can anything lock a match?** Yes, but only with bots. Two of the 1,000 soak matches (623 and 643, Gruvan, Modern) never end without the soak's 180 s limit. I let them run to 7,200 s. Two bots that stopped fighting while touching (W4 B1) burn their fuel. They land on the floor with empty tanks and sit there. A landed bot is always "in danger" from the floor beneath it, so it keeps trying to climb away with a dead engine and never fires again (D1).
- **Does W4 B1 (two touching bots stop fighting) still show?** Yes, more often than at W4. 28 matches have resting contact between ships (3 at W4), 18 of them for 1,000 steps or more. 10 of the 11 time-outs are such pairs (1 of 1 at W4). In those ten, no ship fired a shot in the last 60 s. The W6 bot work is not on `main`, so nothing here tests it (D1).

**The numbers do not show whether the game is fun.** They show how two simple bots play each other. They do not show how the heavier fighter, fuel, the shelters, the pads or the race feel to a person; that is for the playtest (section 7).

## 1. How I checked

| What | How |
|---|---|
| The soak at `e854ee2` | The caller's run: `build/soak/rapport.md` and `build/soak/matcher.jsonl`, read in full. I did not run `./gradlew soak` myself, so as not to disturb the other reviewers' Gradle runs. |
| My replay of the soak (checked) | A program outside the repository (`SoakProbeW5`), built from `git archive e854ee2` of `format`, `sim`, `ai` and `assets`. It follows `SoakTest` exactly: five levels in `DuelLevelsTest.DUEL_LEVELS` order, rules `(n / 5) % 2`, players `2 + (n / 10) % 3`, seed `n`, the random first second, full magazines (four bombs), cannon, bomb and shrapnel. **It reproduces all 1,000 rows of `matcher.jsonl`**: steps, winner, time-out, and the shot, ram and own counts, with 9,370,782 steps in total, the same as the report. For each match it also logs every kill, hit (with the weapon), shot, explosion, contact, landing, respawn and sling passage, plus speed, fuel, mass, time on pads and in zones, and stillness per ship. |
| One-hour limit (checked) | The whole schedule again with a 3,600 s limit instead of 180 s. Exactly the same 11 matches go past 180 s: 9 end by 255 s, and 2 run the full hour. Those two I also ran to 7,200 s. |
| Variants (checked) | (a) **No bombs**: every pilot with 0 bombs, mass 11 instead of 13, as at W4. (b) **Random second after each respawn**: each ship gets one second of random controls, drawn from a second seed, after every respawn as well as at the start. Both use the full schedule of 1,000 matches. |
| Traces (checked) | Match 18 (Gruvan, Klassisk, three players): slot 2's first fall to the floor, sampled every 0.05 s. Match 643: the stuck pair from 150 to 400 s, and to 7,200 s without a limit. Match 4 and 34: Bastionerna duels. |
| Races (checked) | A second program (`RaceProbe`): the shipped racing bot on the five race levels, in both race modes, under both rule sets, with 1–4 racers and 5 seeds each (seeds 1–4 begin with a random second). 400 races, limit 300 s. |
| Read | `SimpleBot`, `RacingBot`, `SoakTest`, `BotWorlds`, `DuelLevelsTest`, `RaceBotTest`; in `sim`: the fuel, pad and deadly-wall parts of `World`, `Abilities`, `Ships.mass`, the changes to `Combat` since W4; `Pilot`, `ShipStatus`, `SimEvent`; the bot and bomb parts of `GameMatch` and `DuelSetup`; the five duel level files, `fighter.json`, `bomb.json`, `tuning.json`, both rule files; the plan's sections on W3, W5 and W6; the W5 requirements in `krav.yaml`. |

In total 4,411 matches and races, about 100 hours of game time. All of it ran outside the repository (section 10).

Words as before: **checked** (I ran or traced it), **read** (in the code or a document), **assumed**.

## 2. Key figures

From the soak (1,000 matches) unless stated otherwise. "W4" is my W4 report at `ae2b62c`, which had three levels. The schedule now has five, so the same seed no longer means the same match, and the totals cannot be compared match by match. That 679 matches were decided at both W4 and W5 is a coincidence.

| Measure | W4 (`ae2b62c`) | W5 (`e854ee2`) | Limit or comparison | Assessment |
|---|---|---|---|---|
| Failed step, NaN, ship in a wall, ship outside a walled field | 0 | 0; and 0 in 3,411 more | 0 (plan, W3) | **Holds** |
| Matches on the soak's 180 s limit | 1, a stuck pair | 11: 10 stuck pairs (8 on Gruvan, 2 on Grottan) and 1 on Månringen | Shipped rules have no time limit | **D1** |
| Matches that never end without the limit | 0 (W4's stuck pair ended after 1,004 s) | **2** (623 and 643, Gruvan, Modern): still running at 7,200 s | 0 | **D1** |
| Matches with resting contact between ships | 3 | 28; 18 with 1,000 contacts or more | – | **D1**, W4 B1 |
| Decided / drawn | 679 / 321 | 679 / 321 | – | Coincidence |
| Duels decided, of 68: Tvillingarna / Grottan / Månringen / Gruvan / Bastionerna | 38 / 3 / 51 of 112 (T / G / M) | 39 / 2 / 31 / 45 / **0** | – | **N1** |
| Duel deaths in the same step as the opponent's | 66.8 % | 68.9 % (Grottan 90 %, Bastionerna 94 %) | – | N1 |
| Duels: one-sided kills by slot 0 | 47.7–51.8 % per level | 47.6–50.4 % per level; 49.9 ± 4.0 % overall (95 %) | 50 ± 5 % (plan, W8) | **Holds**, but Grottan and Bastionerna give 42 and 24 such kills, too few to judge (N1) |
| Three players: wins by slot 1, of decided | Grottan 106/110, Tvillingarna 88/104, Månringen 31/100 | Grottan 65/66, Tvillingarna 49/62, Gruvan 49/61, Bastionerna 30/50, Månringen 24/56; 217/295 overall | 33 % would be even | **N2** |
| Four players: wins by slot 0/1/2/3 | Grottan 32/26/4/7 | Grottan 24/28/0/1; Gruvan 20/15/10/10; Bastionerna 16/7/9/9; Tvillingarna 11/11/16/20; Månringen 13/15/16/16 | 25 % each | Grottan as W4 N2; Gruvan depends on the rules (D2) |
| Mean length, duels: Tvillingarna / Grottan / Månringen / Gruvan / Bastionerna | 121–122 / 72 / 95–105 s | 125 / 76 / 112 / 65 / **35** s | – | N1 |
| Time to first kill, duels, median | T 40.0, G 23.6, M 29.1 s | T 40.9, G 25.5, M 30.3, Gruvan 19.4, Bastionerna 10.4 s | – | – |
| Duels with 60 s or more without a kill | Månringen 11 of 112 | Månringen 15, Tvillingarna 3, Gruvan 2 (stuck pairs) of 68 each | – | W3 N6 stands |
| Deaths: shot / ram / wall / planet / explosion (wave and shrapnel) | 87.7 / 10.6 / 0.56 / 0.40 / 0.76 % | 77.7 / 16.3 / **4.7** / 0.41 / 0.88 % | – | Wall deaths: 340 of 383 on Gruvan (D2) |
| Gruvan, Klassisk: deaths against a wall | – | 298 of 781 (38 %); start points 2 and 3 lost 273 of their 296 lives that way | – | **D2** |
| Explosions; chains | 8,043; 0 | 8,080, one per destroyed ship; 0 chains among 71 explosion deaths | One per explosion (FX_R14.01) | Holds |
| Shots per cannon hit, duels: T / G / M / Gruvan / B | 2.52 / 1.78 / 3.28 | 2.78 / 1.85 / 3.86 / 1.57 / 1.51; 2.82 over all matches | – | – |
| Sling bonuses per Modern match: Tvillingarna, Månringen | 3.72, 2.69 | 3.68, 2.74 | – | Unchanged; the bots do not seek slings |
| Top speed; share of time above 450 e/s | 859 e/s; 0–1.62 % | 884 e/s; 0.03–1.27 % per level, 0.87 % overall | Hard cap 1,500 | Holds |
| Most shots / waves at once | 74 / 4 | 88 / 4 | 2,048 / 64 | Holds |
| Respawns | 5,594, all after 240 steps | 5,622, all after 240 steps | 2 s | Holds |
| Ships overlapping after a step; move beyond the speed | 0.0 e; 0.017 e | 0.0 e; 0.34 e, only during resting contact between ships | 0.1 e overlap | Holds; N7 |
| Fighter mass at start; acceleration | 11; 200 e/s² | 13 (four bombs of 0.5); 169 e/s² | – | D2, N3 |
| Bombs dropped | 0 | **0** | – | N3 |
| Lowest fuel left in a ship, normal play / stuck pairs | – | 26 / 5.2 of 100; no empty tank within 180 s | – | N3 |
| Landings; time on a pad; time in Bastionerna's shelters | 0 | **0; 0 s; 35 s** (9 of 598 ships, counted once per match) | – | **N3** |
| Engine / trigger, share of time in play | 21.7 / 16.6 % | 28.5 / 14.5 % (Gruvan 46 % engine; stuck pairs about 52 %) | – | – |
| Races (`RaceProbe`, 400) | – | 400 of 400 end; 0 deaths; lowest fuel 16 (Snålskjutsen, scarce fuel) | – | N5 |
| Difficulty steps | Cannot be measured: one bot | Same | From W6 | – |

## 3. Defects

### D1. Bots that touch stop fighting (W4 B1), now ten times as often; with fuel, two such matches never end

- **What (checked).**
  - **28 soak matches** have resting contact between ships (W4: 3). 18 have 1,000 or more contacts slower than 5 e/s: 12 on Gruvan and 6 on Grottan, under both rule sets, with 2–4 players.
  - **10 of the 11 time-outs are such pairs.** The pair hovers about 100 e above the floor (Gruvan y ≈ 452 over a floor at 350; Grottan y ≈ 190 over a floor at 100). They thrust about half the time and fire almost never. In all ten, not one shot was fired in the last 60 s.
  - **With a one-hour limit, 8 of the 10 stuck pairs ended by 255 s, each soon after a ship in the pair ran dry.** Under Klassisk the dry ship drops onto the deadly floor (matches 106, 178, 618, 658, 748, 946). Under Modern a dry ship lands or drifts, the fight starts again, and the match ends by 251 s (matches 3 and 243). The eleventh time-out, match 692 on Månringen, had no contact between ships; it ended at 222 s with a crash.
  - **Matches 623 and 643 (Gruvan, Modern, four and three players) never end.** In 643, slots 1 and 2 have been stuck together since about 86 s. Their tanks run dry, and they hit the floor at 238.8 s and 241.6 s and land at 240.8 s and 243.5 s, 14 e apart. From then on both sit with heading 87°, throttle full and the trigger released, in every sample I printed to 400 s. The match was still running at 7,200 s. In 623 the counts show the same: both remaining ships stood landed and dry for more than 3,350 s of the hour.
- **Why (read and traced).**
  - **Stuck pairs:** the mechanism is the one in W4 B1. In the trace of 643 from 150 to 235 s, one ship turns to climb away from the floor while the other turns toward its neighbour. Each bot thinks again every 0.05 s (6 steps), and the safety rule takes over on many of those thoughts. So the nose never stays within the bot's firing tolerance of 0.08 rad long enough (`SimpleBot.java:47`, `:100–103`).
  - **The lock (read, and seen in the trace):** `think()` asks the safety rule first (`SimpleBot.java:100–103`). A ship standing on the floor is always within its radius plus 40 e of a wall (`:298–304`), so for a landed bot the rule fires on every thought. It points away from the floor and thrusts. With fuel, the bot lifts off and goes on; with an empty tank (`Abilities.java:30–33`) nothing moves, and the bot never reaches the part of `think()` that aims and fires (`:119–131`). **A landed bot with an empty tank never fires again.** Two of them make a match that cannot end.
  - **Why more often than at W4 (checked in part):** Gruvan is a new cave with a stronger pull (50 against Grottan's 40). With no bombs aboard (variant a), the long pairs on Grottan go from 6 to 0, and those on Gruvan stay at 12. The time-outs fall from 11 to 3. So both the new level and the extra weight contribute.
  - **Fuel (read):** the tank holds 100. The engine burns 1 per second at full thrust (`fighter.json`, `tuning.json`: `fuel.engineRate`). The bot never lands on purpose, so it never refuels: refuelling is FX_R12.02 (W6). A pair thrusting half the time runs dry in about 200 s.
- **Why it matters.**
  - The shipped rule files have no time limit (`modern.json`, `klassisk.json`: `timeLimit` 0, checked). Nothing in the seat choice stops every seat being a bot (`DuelSetup.java:98–121`, read). In a three- or four-player match, a person who has lost all their lives watches the bots who remain.
  - Such a person can wait forever on Gruvan under Modern. The pause menu still ends the match (`GameFlow`, read at W4).
  - The plan's proof for the soak is "1,000 bot matches without locked states" (`docs/genomforandeplan.md`, line 261). The soak meets it only because it stops every match at 180 s. Its row says "timeUp", which looks the same for a slow match and for one that can never end.
  - **Assumed:** a person is not locked in this way. A person who lands dry can still turn and fire, and a dry, landed bot is a sitting target for them. I have not tested this with a person.
- **Severity: Defect.** It is not an Obstacle, because it needs bots on both sides, a person can leave through the pause menu, and the soak passes as written. The customer may read the plan's "without locked states" as covering the shipped rules without a time limit. If so, this should be treated as an Obstacle. It should be fixed with the W6 bot work, or accepted until then. That work must cover the landed, dry bot as well as W4 B1. Two ways to show a fix:
  - a test with two bots landed dry on Gruvan's floor under Modern, which must end the match within a set time;
  - a soak that runs each time-out on, for example to 3,600 s, and reports any match that still has not ended.

### D2. On Gruvan the bots from the shelves fall to the floor, and the unused bombs make it three times worse

- **What (checked).**
  - Gruvan's start points 2 and 3 are on the shelves at y = 2,600 (`gruvan.json`). 0 and 1 are near the floor at y = 500.

    | Gruvan | Lives lost by start points 2 and 3 | Of these, against a wall |
    |---|---|---|
    | Klassisk, three players (slot 2) | 99 | 94 |
    | Klassisk, four players (slots 2, 3) | 197 | 179 |
    | Modern, three players (slot 2) | 90 | 18 |
    | Modern, four players (slots 2, 3) | 177 | 18 |

  - Under Klassisk, 248 of Gruvan's 298 wall deaths came with no hit, ram or explosion within 1.5 s; the bot just flew in. 250 were on the floor and 43 on the low block that stands on it (`tröskeln`). The ships hit at 171 e/s in the median. None died on the spikes in the roof.
  - **The result follows the rules, not the start place.** In four-player Gruvan under Klassisk the shelf starts win 1 of 29 decided matches. Under Modern they win 19 of 26. With three players under Klassisk, slot 2 wins 0 of 31.
  - **Trace of match 18 (Klassisk, three players).**
    - Slot 2 leaves its shelf toward slot 0 below. From 3.7 s it hardly thrusts, and gravity builds the fall to 410 e/s by 11 s.
    - At 10.95 s, about 650 e above the floor, the aim swings from the target to away from the floor and the throttle opens: the safety rule. The bot turns its nose up and brakes at full throttle. It hits the floor at 13.2 s at 161 e/s.
    - The same slot died on the floor again at 27.6 and 41.0 s, 11–13 s after each start.
  - **Without bombs (variant a), Gruvan's wall deaths fall from 340 to 109**, and on the floor from 290 to 72.
- **Why (read; the arithmetic is mine).**
  - The bot thrusts toward a target only while it closes slower than 150 e/s (`SimpleBot.java:126`). Toward a target below, gravity adds speed freely, and no rule limits how fast it falls.
  - Its safety rule looks 1.5 s ahead along the coasting path, whatever the speed (`:24`, `:286–313`). At 410 e/s it must first turn the nose about 180°, which takes over half a second at 300°/s. Then it brakes at the engine's acceleration minus gravity:

    | Mass | Acceleration | Net against Gruvan's 50 e/s² | Distance to stop from 410 e/s |
    |---|---|---|---|
    | 13 (four bombs) | 169 e/s² | 119 e/s² | about 700 e |
    | 11 (no bombs) | 200 e/s² | 150 e/s² | about 560 e |

  - By default the menu gives every seat, bots included, a full magazine of four bombs (`DuelSetup.java:210`, `GameMatch.java:75–82`). The bot never drops one (`SimpleBot.java`: only `BUTTON_FIRE`).
- **Why it matters.**
  - On one of the two new duel levels, the shipped bot loses most of its lives to the floor from half the start points under Klassisk.
  - Among bots, Gruvan's three- and four-player balance flips with the rule set, and the soak cannot say what the level itself does.
  - A person who sets up a match on Gruvan against bots under Klassisk will see them crash.
  - FX_R12.13 (a simple bot in Duel) has status `klar` since W3, and FX_R12.02 (avoid crashes first) is W6.
- **Severity: Defect.** Fix it in the wave or accept it until W6. One way to fix it would be a safety rule that looks as far ahead as the ship needs to stop. Another would be bots that do not carry bombs they cannot use. A test that shows a fix: a bot that starts on Gruvan's shelf with a target below must reach the floor level without touching a wall, under Klassisk, in, for example, 19 of 20 seeds.

## 4. Notes

### N1. Duels on Bastionerna and Grottan are drawn because the bots replay each other in a mirror

- **Measured (checked).**
  - **Bastionerna duels, 68 of 68 drawn, all at 34–39 s.**
    - Each first life ends with both ships dying within 81 steps of each other: shot by each other in 67 matches, and a crash in 1.
    - **Every second and third life (136 of 136) ends in the same head-on crash at (5000, 4332), at 263 e/s.** That point lies just above the rock `klippan-syd`, which stands on the mirror line between the two start points, (3600, 3600) and (6400, 3600).
    - The two ships come back in the same step at mirror-image places, and their bots are identical and have no chance in them. So the rest of the match is an exact mirror. The rock's lowest corner lies on the straight line between the start points, at (5000, 3600). Both bots go over it and meet on the line between them.
  - **Grottan duels: 66 of 68 drawn.** 364 of 406 deaths (90 %) fall in the same step as the opponent's. This is as W3 N2.
  - **Variant (b), with a random second after every respawn**, gives:

    | Duels decided, of 68 | Tvillingarna | Grottan | Månringen | Gruvan | Bastionerna | Wins by slot 0 / slot 1 |
    |---|---|---|---|---|---|---|
    | Shipped soak | 39 | 2 | 31 | 45 | 0 | 60 / 57 |
    | Random second after each respawn | 64 | 26 | 62 | 59 | 38 | 127 / 122 |

    With the variant, deaths in the same step fall from 69 % to 45 % of all duel deaths.
- **Assessment.** The mirror is a property of the soak, not of the levels: two people never play an exact mirror.
  - The cost is that **the soak cannot judge whether a duel on Bastionerna or Grottan is fair**. Only 24 and 42 kills there are one-sided. On the other levels it under-reports how many duels are decided.
  - A random second after each respawn, or bots that differ by seed (W6), would make the soak informative there.
  - The level critic should not read the soak's draws as a sign that the levels are drawn. Bastionerna's duels last 35 s among bots because the bots fly straight at each other through the middle.

### N2. With three players, start place 1 wins three matches in four

- **Measured (checked).** Wins of the decided three-player matches, by slot 0 / 1 / 2:

  | Level | Shipped soak | Random second after each respawn |
  |---|---|---|
  | Grottan | 1 / 65 / 0 | 0 / 66 / 0 |
  | Tvillingarna | 3 / 49 / 10 | 9 / 45 / 12 |
  | Gruvan | 4 / 49 / 8 | 9 / 37 / 10 |
  | Bastionerna | 4 / 30 / 16 | 7 / 31 / 24 |
  | Månringen | 16 / 24 / 16 | 24 / 23 / 14 |

- **Why (read and checked).**
  - On Grottan, Tvillingarna and Gruvan, slot 1 starts alone on its side. Slots 0 and 2 start on the same side and fight each other first, because the bot hunts the nearest enemy (`SimpleBot.java:224–243`). This is as W3 N3.
  - On Bastionerna, slot 0 starts 2,800 e from each of the others, and they are 3,960 e from each other. Slot 0 died first in 46 of the 66 matches.
  - On Gruvan under Klassisk, slot 2 also loses its lives to the floor (D2).
  - The pattern stays with the random second, so it is not the mirror of N1.
- **Assessment.** It comes from bots that hunt the nearest ship, more than from the levels. Whether people see anything like it is for the playtest (question 4).

### N3. The bots use nothing W5 added, and carry the bombs as dead weight

- **Measured (checked), within the soak's 180 s.**
  - **No ship landed**, so none stood on a pad, refuelled or was repaired.
  - **On Bastionerna, 9 of 598 ships (counted once per match) entered a shelter**, for 35 s in all. They held the trigger there for 603 steps, but no weapon fires in a no-fire zone (`Combat.java`, read).
  - **No bomb was dropped.**
  - Fuel never ran out. The lowest left in any ship outside the stuck pairs was 26 of 100. In half of the ships the tank never fell below 90.
- **The weight (checked, variant a).** Four bombs of 0.5 make the fighter 13 instead of 11, and its acceleration 169 e/s² instead of 200 (`Ships.java:197–215`, read).
  - Without them, Gruvan's wall deaths fall to a third (D2), and the time-outs from 11 to 3 (D1).
  - The duels change course widely: for example, 17 instead of 39 Tvillingarna duels are decided. Bot matches are chaotic, so only the large changes say much.
- **Assessment.**
  - The soak shows nothing about pads, shelters, refuelling, repair or the bomb. FX_R01.08 says each level gives gravity a role; Bastionerna's role is shelter, and no bot uses it.
  - Whether the shelter, the pads and the weight of a load matter to people is for the playtest (questions 2 and 5). Bots that refuel and seek cover are W6 (FX_R12.02).

### N4. Explosions still do not chain; a wave's death still counts as an own crash

- **Measured (checked).** 71 deaths came from an explosion: 44 by a wave and 27 by shrapnel. None of these ships went on to kill another with its own explosion within 1.5 s and 400 e. All 44 wave deaths are booked on the dying ship itself.
- **Read.** `Waves.java`, `Explosions.java` and `MatchStats.java` are unchanged since `ae2b62c`.
- **Assessment.** W4 N1 and W4 N4 stand as they were. The customer's decision on how such deaths are booked is still open.

### N5. The race: every race ends, and the racing bot meets no trouble

- **Measured (checked, `RaceProbe`).**
  - 400 races, on Brunnen, Kanalen, Runt planeten, Snålskjutsen and Solvinden; in modes `race` and `race-first`; under both rule sets; with 1–4 racers. **All 400 end.**
  - No racer died or ran dry. The lowest fuel left was 16, on Snålskjutsen, which has scarce fuel.
  - The finishing times per level hardly move with the seed or the rules: Runt planeten 36–37 s, Snålskjutsen 81–83 s, Kanalen 105–106 s, Solvinden 111–114 s, Brunnen 131–133 s. With four racers, the start places finish within 1.5 s of each other.
- **Assessment.** No lock-up or imbalance in the race among bots. The racing bot does not fire and races alone in effect, so this says nothing about a race between people. It does not show whether scarce fuel makes the sling the cheapest way to speed (FX_R03.09).

### N6. The soak's data hides lock-ups behind its time limit (W4 N7, continued)

- **What.** `matcher.jsonl` still has one row per match with three death counts. A time-out looks the same whether the match would have ended at 190 s or never (D1).
- **Its cause labels mislead as before.** "nedskjuten av annan" includes 27 shrapnel kills. "wave (egen)" means killed by the wave of the ship one destroyed (N4).
- **What it would need.**
  - Whether each time-out would end. Run it on, or flag matches where every remaining ship has been landed, dry or still for 60 s.
  - Resting contact between ships, landings, pad time and bombs dropped, per match.
  - From W6, when the bots change, per-kill data.
- For this review I replayed the whole schedule four times with my own program.

### N7. What I looked for and did not find

In the 4,000 replayed soak matches (the soak, variants a and b, and the one-hour run), the 11 longer runs and the 400 races:

- no failed step or NaN;
- no ship inside a wall, and no ship outside the field on a level with walled edges. On Bastionerna, whose edge is soft, ships went up to 140 e beyond it and were pushed back;
- no pair of ships in play overlapping after a step (largest 0.0 e);
- **one thing not seen at W4:** during resting contact between ships, a ship can move up to 0.34 e further in a step than its speed allows (matches 916 and 611, both stuck pairs; at most 0.015 e elsewhere). It is small beside a fighter's radius of 6 e, and I have not traced where it comes from;
- every one of the 5,622 respawns in the soak after exactly 240 steps;
- no speed above 884 e/s, against a hard cap of 1,500;
- at most 88 shots and 4 waves at once, against caps of 2,048 and 64;
- no number that grows without bound. Fuel only falls, and mass only falls as fuel burns.

The duel levels have no loose objects, so the soak does not exercise them. One ship stood still for 30 s (match 75, Tvillingarna). Pairs hovered within 150 e of one spot for 37–50 s on Månringen. W3 N5 and N6 stand.

### Earlier findings at this commit

| Finding | Status at `e854ee2` |
|---|---|
| W4 B1, touching bots stop fighting | **Stands, and worse**: D1. The W6 fix is not on `main`. |
| W4 N1, no chains | Stands (N4) |
| W4 N2, Grottan with four: the lower start points win | Stands: 52 of 53 decided |
| W4 N3, rams and floor deaths in Grottan | Grottan's wall deaths fell from 40 to 19 (in 200 Grottan matches instead of 333). The floor deaths moved to Gruvan (D2). |
| W4 N4, wave booking | Stands (N4) |
| W4 N6, the bomb never used | Stands, and the bombs now weigh (N3) |
| W4 N7, soak data | Stands (N6) |
| W3 N1, N2, kills in the same step; Grottan plays alike | Explained by the mirror (N1) |
| W3 N3, the lone start wins with three | Stands (N2) |
| W3 N5, N6, slow bot; the planet in between | Stand (N7) |

## 5. What I could not check

- Whether the game is fun. How the heavier fighter, fuel, the shelters, the pads, the materials and the race feel to a person.
- Whether a person who lands dry can still fight, and whether a person parked against a bot near a floor is never shot at. I assume both from the bot's rules (D1).
- Whether the levels are fair to people. The soak's bots are mirrored on Bastionerna and Grottan (N1), crash on Gruvan (D2) and never use the shelters or pads (N3).
- Where the 0.34 e step during contact comes from (N7).
- The editor, the menus, the recording and the race's records. I read no client code beyond the parts named in section 1, and I did not run `quick` or `check`.

## 6. Verdict

There is no Obstacle from telemetry.

- **D1 should be fixed with the W6 bot work or accepted by the customer before the gate.** It covers the stuck pairs and the permanent lock of dry, landed bots. If the customer reads the plan's soak criterion as covering the shipped rules without a time limit, D1 is an Obstacle.
- **D2 should be fixed or accepted before the playtest judges Gruvan.** It covers the bots falling from Gruvan's shelves.
- The notes need no action for this gate. N1 and N6 matter for every later gate that relies on the soak.

## 7. Questions for the playtest

1. **Gruvan's shelves (D2).** Start on a shelf in Gruvan, with four bombs aboard, and drop to the fight below, under Modern and under Klassisk. Can you stop your fall in time? Then try with no bombs: is the difference worth the bombs? Among bots, the shelf starts lose about 90 % of their lives to the floor under Klassisk.
2. **Bastionerna (N1, N3).** Play a duel against a person. Do you use the shelters and the pads, and does that help? How long does a duel take, and does it end drawn? Among bots, every duel is a draw within 40 s, and no bot shelters.
3. **Stuck and dry (D1).** Park beside a bot just above Gruvan's floor: does it stop shooting? Then let your tank run dry and land: what can you still do? Set up three bots on Gruvan under Modern and watch: does the match end?
4. **Three players (N2).** Among bots, start place 1, which starts alone on its side, wins 74 % of decided three-player matches. Does a person in that place feel favoured, and does the start between two others on Bastionerna feel exposed?
5. **Fuel and weight (N3).** Over a long life, do you notice the fuel falling, and do you ever go to a pad to refuel or mend? Do you feel the weight of the bombs?

## 8. Reproducing the numbers

My replay reproduces `build/soak/matcher.jsonl` row for row (section 1). To look at one match, run `SoakProbeW5` (one match, seed base = the match number) or `TraceW5` with the match number. Both follow `SoakTest`'s schedule at this commit: level `n % 5` in the order Tvillingarna, Grottan, Månringen, Gruvan, Bastionerna; rules `(n / 5) % 2`, Modern first; players `2 + (n / 10) % 3`.

## 9. What the numbers do not show

They show how simple, identical bots play each other on five levels. They do not show whether the game is fun, whether the levels feel fair to people, or whether fuel, weight, shelters and pads add anything a person cares about. Those are for the playtest.

## 10. Programs and data

All in the scratchpad, outside the repository. It may be emptied on restart: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/tele-w5/`.

- **Sources and classes.** A `git archive` of `e854ee2` (`format`, `sim`, `ai`, `assets`) in `src/`, compiled to `classes/`.
- **Probes.** `SoakProbeW5.java` (options `limit=`, `nobombs`, `rerandom`), `TraceW5.java` and `RaceProbe.java`, compiled to `pclasses/`. `run.sh` runs the soak probe.
- **Data in `out/`:**
  - `cur.jsonl`: the soak replay;
  - `nobombs.jsonl`, `rerandom.jsonl` and `limit3600.jsonl`;
  - `nolimit/m*.jsonl`: the 11 time-outs run to 7,200 s;
  - `race.txt`.
- **Analysis.** `verify.py` (compares the replay with `matcher.jsonl`), `an.py`, `key.py`, `walls.py` and `bast.py`.
