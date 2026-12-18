# Telemetry analyst's report, W9b gate

Date: 2026-12-18. Reviewed: `w9b` at `02a1e42a` (parts A–H merged), in a detached worktree. Written by the review agent `telemetrianalytiker`, in English at the customer's request. I changed no code, test, requirement or data file, and committed nothing. This report is the only file I wrote in the repository. Side effects: `build/soak/` and `ai/build/` were written by the Gradle runs below. My probes were compiled and kept outside the repository (section 9).

Labels: **Hinder** (Obstacle: the gate must not pass), **Brist** (Defect: to be fixed in the wave, or accepted by the customer), **Notering** (Note). **Checked** means I ran or recounted it. **Read** means it is in the code or a document. **Assumed** means neither.

## Verdict

**0 Hinder, 2 Brister, 8 Noteringar.** From the numbers, nothing stops the gate. The soak is clean, and it moves only where part H says it should. But the wave's one new team level is outside every bot measurement. When I measured it myself, the setup that `0117` gives for trying the crewed mother ship stalls (B1, B2).

**The numbers do not show whether the game is fun.** They show how bots play bots, and how a scripted crew of my own flies a mother ship against bots. They cannot show whether flying a mother ship by two is fun, whether a person at the guns hits more than my script does, or whether a bot that slings round a planet looks clever or just takes longer. That is for the W9b human check (section 7).

## Summary

- **The soak is clean (checked).**
  - I ran a reduced soak: all 1,000 duels, 336 team matches and 384 class duels (seeds 1–4 of the gate's 20). It found 0 problems, no stuck ship, no ship inside a wall, and every match ended.
- **Part H moves only what it should (checked).**
  - 335 of the 1,000 duels changed against W9's soak. Every one has a `hard` bot and is played on Tvillingarna or Månringen, the two duel levels with a planet. No duel without a `hard` bot changed.
  - The harder bot still beats the easier one: 112–2, 110–0 and 101–4, against 101–5 before. Draws went from 113 to 121, and duels that ran out the clock from 321 to 335 (N4).
- **The rest of W9b leaves the bots' team play unchanged (checked).** All 336 team matches are byte for byte W9's. W9's Håll zonen lean (`0110`) therefore reaches the W9b playtest as it was (N5).
- **Brist B1: no bot measurement plays Moderskeppen (checked).**
  - The soak and `TeamBalanceTest` play the team levels in `TeamMatches.LEVELS`, and that list does not include Moderskeppen.
  - `TeamMatches.playGame` could not play it as written: the level's mother ships need classes that `playGame` does not pass, and the carriers' drones need inputs. My probe failed on both until I added them.
- **Brist B2: in the setup `0117` gives for trying it, Moderskeppen stalls (checked, with a scripted crew).**
  - The setup is two people in seats 1 and 3 and a bot in seat 2: four ships.
  - The two bots stand still at their start for as long as no enemy fighter is in play.
  - 40 of 40 matches ended 0–0 at 180 s with the helm holding still. 39 of 40 did, with a helm that flies round the planet to the bots and a gunner that leads its target.
- **Moderskeppen among bots plays, but the mother ships are scenery that kills (checked, N1).**
  - The bots alone end matches at first to 3, in 69 s two against two and 41 s four against four.
  - No mother ship was lost in 80 matches.
  - 33–39 % of the ships' deaths are the computer's (turrets, drones and the carriers themselves), and they score nothing. 23 % are of cause `OBJECT` next to a mother ship. The two shares may overlap; I did not split them.
- **The crewed side loses most matches (checked, scripted crew, N2 and N3).**
  - One person alone at the helm is the single-player case: their team wins 15–17.5 % two against two, and 22.5–27.5 % four against four.
  - My scripted gunner destroyed 0.00–0.03 ships a match. Uncrewed, the computer's turrets and drones account for a third of all deaths.
- **The new rule sets, never soaked (checked, probe, N6 and N7).**
  - Under Riktad sköld, with Dag, the fighter takes 17.5 % against the bomber and 22.5 % against the defender. Duels that run out the clock go from 27 to 64 of 120.
  - Under Bara laser, duels last 23–57 s on the cave levels and 115–139 s on the planet levels.
- **The slow bot series (`./gradlew :ai:slowTest --rerun`):** the reports in `ai/build/bots/` match `0119`'s tables to the count: slings, the ladder and the class duels. Dag's class rows stay inside 35–65 %. Holger's scout against the defender (70.0 %) and fighter against the defender (67.5 %) lie outside the band, as `0119` reports; the band is not asserted for them. `TeamBalanceTest` gives every one of its 15 rows 47.4–54.0 %, and has no row for Moderskeppen (B1). All 14 slow tests pass.

## 1. How I checked

| What | How |
|---|---|
| The soak (checked) | `./gradlew :ai:soakTest -Dfysix.soak.w8seeds=4 -Dfysix.soak.threads=3`, at `nice 10`. The duel part is the gate's 1,000 duels. The W8 part plays seeds 1–4 of the gate's 20, with the same seeds and seating, so each line can be matched against the gate's. I compared `build/soak/matcher.jsonl` and `matcher-w8.jsonl` line by line with W9's soak in the `fysix2-w9` worktree (`build/soak/`, 17 December, on `w9` at `f6249d33`, from which `w9b` branched, whose `sim`, `ai` and `assets` are those of `43e3e018`; I read it there and wrote nothing there). |
| The slow bot tests (checked) | `./gradlew :ai:soakTest :ai:slowTest` first took `slowTest` **from the build cache**: the same inputs had passed elsewhere, but no report was written. I then ran `./gradlew :ai:slowTest --rerun` for the reports in `ai/build/bots/`. |
| Moderskeppen (checked, probe) | A probe in the `ai` test package, compiled outside the repository against the build's classes. It plays Strid on Moderskeppen with the soak's seating and limits (medium named bots, fighters, 180 s, first to 3), with the level's carrier class and computer-flown drones as the game gives them (`GameMatch.computers`). 20 seeds, both team orders, two and four a side: five setups (section 2.3), and one more for the gunner (3.5). |
| Bara laser and Riktad sköld (checked, probe) | `GameBots.duel` under each rule set, armed as the game arms a bot (`Pilot.armedBy`), 180 s. Bara laser: fighter against fighter, 5 duel levels × medium and hard × 8 seeds, against the same under Modern. Riktad sköld: the 6 class pairs with Dag, 5 levels × medium and hard × both start places, against the same under Modern. |
| What changed (read) | `0111`–`0119`, the W9b review reports for parts F and H, `SoakTest`, `TeamMatches`, `GameBots`, `DuelLevelsTest`, `GameData.LEVELS`, `Turrets.step`, `Pilot.armedBy`, the shipped levels' contents and `git diff 853f5bf4..02a1e42a` for `assets/data` and `ai/src`. |

**What I could not run:**
- The full soak with 20 seeds in the W8 part. A full `check soak` runs in another worktree, so I ran the W8 part at 4 seeds. Its 720 lines are a subset of the gate's, line for line.
- `./gradlew perf`: W9b's step-time checks are outside my brief, and the machine was loaded.
- Any bot match with wormholes or wearing walls, because no shipped level has either (N8).

The machine's load average was 7–22 throughout, from the other worktree's `check soak` and from my own runs.

## 2. Key figures

### 2.1 The duels (1,000, the test's cannon-only bot, `Bots.duel`)

| Measure | W9 gate | W9b | Limit | Assessment |
|---|---|---|---|---|
| Matches / problems | 1,000 / 0 | 1,000 / 0 | 0 problems | Holds |
| Changed matches | – | 335, all with a `hard` bot, all on Tvillingarna or Månringen; 89 with another winner | – | Only part H. The 3 levels without a planet: 0 of 600 changed |
| Decided / drawn / at the limit | 887 / 113 / 321 | 879 / 121 / 335 | – | With a `hard` bot: 285 → 299 at the limit. Without: 36 → 36 |
| Mean length | 142.0 s | 142.5 s | – | – |
| Harder beats easier (2 players) | 112–2, 110–0, 101–5 | 112–2, 110–0, 101–4 | more than half | Holds |
| Wins by start place, 2 players | 149 / 181 | 151 / 178 | 50 ± 5 % on mirrored levels | Cannot be judged, as at W9: the schedule seats the harder bot unevenly |
| Deaths: shot / rammed / wall / body / wave | 6,013 / 205 / 69 / 19 / 14 | 6,005 / 211 / 68 / 19 / 14 | – | Wall or body is 1.4 % in both |
| Matches with a wall or body death, 2 / 3 / 4 players | 13 / 23 / 40 | 14 / 29 / 35 | – | Within noise. The bot ladder's bound (7.5 %) is per bot and level, not per match |

The rows that moved most are multi-player duels on the planet levels. Matches at the limit:
- Månringen Klassisk: 5 → 10 (3 players) and 14 → 21 (4 players).
- Tvillingarna Modern, 4 players: 9 → 15.
- Månringen Modern, 4 players: 17 → 13.

### 2.2 The W8 part (seeds 1–4: 336 team matches, 384 class duels)

| Part | Lines equal to the gate's | Changed | Winner changed |
|---|---|---|---|
| Team matches: Strid, flag, Boll, Håll zonen, Samlarkamp (medium bots) | 336 of 336 | 0 | 0 |
| Class duels, medium | 192 of 192 | 0 | 0 |
| Class duels, hard | 102 of 192 | 90 | 32 |

At `hard`, the class duels on the clock went from 42 to 38, and those with a wall or body death from 12 to 11. The changed lines are all `hard`, as `0119` says ("only rows with a bot at `hard` can move"). Problems: 0.

**N5: the team modes are untouched by W9b (checked).** All 336 team matches of seeds 1–4 are W9's byte for byte: every mode and level, both seatings. Part H's tricks are for duels only (`0119`), the team modes' bots are `medium`, and none of the shipped team levels has a wormhole or a wall that wears. So W9's Håll zonen lean (`0110`, `telemetri-runda-2.md` D1) reaches the W9b playtest as it was. I checked 4 of the 20 seeds, not all.

### 2.3 Moderskeppen, Strid (probe, 40 matches a row)

| Setup | Ships | Drawn | Mean length | Deaths a match | By the computer | Next to a mother ship (`OBJECT`) | Mother ships lost | The crewed side's share |
|---|---|---|---|---|---|---|---|---|
| Bots only | 4 | 3 | 69 s | 6.7 | 39 % | 22 % | 0 of 80 | – (team 0: 41 %) |
| Bots only | 8 | 0 | 41 s | 6.4 | 33 % | 24 % | 0 of 80 | – (team 0: 60 %) |
| 1 person at the helm, holds still | 4 | 0 | 92 s | 7.4 | 43 % | 27 % | 0 | 15.0 % |
| 1 person at the helm, holds still | 8 | 0 | 38 s | 5.3 | 26 % | 17 % | 0 | 22.5 % |
| 1 person at the helm, flies round the planet to the nearest enemy | 4 | 0 | 95 s | 7.2 | 41 % | 22 % | 0 | 17.5 % |
| the same | 8 | 0 | 42 s | 5.5 | 23 % | 14 % | 0 | 27.5 % |
| 2 people: helm holds still, gunner aims at the target | 4 | **40** | **180 s** | **0** | – | – | 0 | 50 % (all 0–0) |
| the same | 8 | 0 | 37 s | 4.9 | 21 % | 18 % | 0 | 10.0 % |
| 2 people: helm flies to the enemy, gunner leads | 4 | **39** | **180 s** | 0.8 | 94 % | – | 0 | 51.3 % (39 at 0–0, 1 won 1–0) |
| the same | 8 | 0 | 32 s | 4.6 | 23 % | 20 % | 0 | 5.0 % |

- "By the computer" counts deaths whose `by` is no player: the carriers' turrets and drones, and the carriers themselves. They score nothing in Strid.
- "Next to a mother ship" counts deaths of cause `OBJECT` within the ship's radius plus 60 e. In every row, these are all or nearly all of the `OBJECT` deaths.
- The crewed side's share counts a draw as half.
- Team 0's share with bots only is 41 % and 60 %, over 40 matches each, with seed pairs 2 : 5 and 7 : 3. This is within the noise.

## 3. Moderskeppen

### 3.1 Brist B1: no bot measurement plays the new level

- **What.** Moderskeppen is a shipped level of Strid (`GameData.LEVELS`, the last entry), and no bot match measures it.
  - `TeamMatches.LEVELS` (`ai/src/test/java/net/force2dev/fysix2/ai/TeamMatches.java:39-45`) lists the five W8 team levels. Both the soak (`SoakTest.java:359`) and `TeamBalanceTest` (`:63`) take their levels from it.
  - No test ties that list to the shipped team levels, as `DuelLevelsTest` ties `DUEL_LEVELS` to the duel levels (`DuelLevelsTest.java:73`).
- **The soak's report says otherwise.** It still says "every team mode on each of its levels" (`rapport.md`, the W8 part, written by `SoakTest`). `0092` decided "every team mode on each of its shipped levels".
- **Not a one-line fix (checked).** `TeamMatches.playGame` passes no enemy ship classes (`List.of()`), so `Simulations.create` refuses the level: "the match has no mother ship class 'enemy-carrier'". Once given them, the match has six slots, not four: each carrier's drone has a slot, and `playGame` gives inputs to its own ships only. My probe adds both, as the game does (`GameMatch.computers`).
- **Why it matters.**
  - It is the only shipped level where the game crews a mother ship by itself (`0117`).
  - It is also the only Strid level with anything of the computer's in it: the other three have no turret, enemy, mine or mother ship (checked). There the computer kills a third of the ships (N1).
  - What the soak exists to catch has not been looked for there: stuck states, endless matches and leans.
  - My probe ended all its 440 matches within the limit, without an exception. But it did not make the soak's checks for a ship at a non-number or inside a wall, and it is a probe, not the soak.
- **Severity: Brist.** Either the soak and `TeamBalanceTest` play Moderskeppen (bots only, as in the game when no person sits in it), or the customer accepts the gap.

### 3.2 Brist B2: the documented two-person setup stalls

- **What (checked).** In Strid on Moderskeppen with four ships, people in seats 1 and 3 and a bot in seat 2, which is `0117`'s "How to try it":
  - The two people crew Västra, and their team has no fighter in play.
  - The other team's two bots stand still at their start, about 3,800 e from Västra.
  - My trace shows them at speed 0 at (5466, 2504) and (5469, 1492) from 20 s to 180 s, while the crewed ship holds still.
  - Neither bot ever attacks Västra's parts. `0117` says they hunt only what they hunted before, and in Strid that is enemy fighters.
- **Scripted crews (checked).**
  - Helm holds still, gunner aims at the target: 40 of 40 matches 0–0 at 180 s, no death, no point.
  - Helm flies round the planet toward the nearest enemy at full throttle and stops within 900 e; gunner leads its target: 39 of 40 matches 0–0 at 180 s.
    - In my trace the ship arrived after 100–120 s. The mother ship's top speed is 25 e/s (`enemy-carrier.json`, `mother.maxSpeed`), and the way round the planet is about 3,000 e.
    - The bots then move. Over 40 matches the crew destroyed one ship and won one match 1–0. 19 matches had no death at all.
    - The deaths that came were 94 % the computer's: drones and turrets.
- **Why it matters.** The setup the ADR gives for trying FX_R03.13 is likely to give the playtest three minutes in which the bots wait.
  - My helm and gunner are scripts. A person may fly and aim better, and that is for the playtest.
  - That the bots wait is not the script's doing. It is how the bots behave when the only enemy is a crewed mother ship.
  - **This is a situation where nothing happens for a long time**, which my role is to report.
- **Severity: Brist**, for the customer to fix or accept. It bears on `0117`'s question 5 ("Should the other team's bots and missiles go after a crewed mother ship first?"). As built, the answer is that they do not go after it at all.

### 3.3 N1: Moderskeppen among bots

- **It plays (checked, 80 matches, bots only).**
  - All but 3 matches reach 3 points: 69 s two against two and 41 s four against four, against 55–68 s and 35–45 s on W8's Strid levels.
  - The first point comes at 19 s and 9 s (medians).
- **The mother ships are a hazard, not a target.**
  - Of 523 deaths, 190 (36 %) are the computer's: turret fire, drones, and ships that ran into a carrier. They score nothing, so the matches have 161 and 171 points against 267 and 256 deaths.
  - 120 of the deaths (23 %) are of cause `OBJECT`, nearly all within a carrier's reach. On W8's levels at the W9 gate, `OBJECT` was 204 of 15,049 deaths (1.4 %).
  - I did not trace whether the carriers' pull (`pull` 6, `pullRange` 700) draws the ships in, or the bots fly into them.
- **No mother ship broke up** in any of the 400 matches. The bots shot off 0.2–0.3 parts a match. In Strid a computer's mother ship is worth nothing to break, and the bots do not try.

### 3.4 N2: a person alone at the helm is a fighter short

- **Read (`0117`):** "A team with one person on it puts that person at the helm." So one person playing Strid on Moderskeppen against bots flies the mother ship, with no gun of their own. The turrets aim themselves and book on no one.
- **Checked (probe):** that person's team won 15.0 % and 17.5 % two against two, and 22.5 % and 27.5 % four against four. The two numbers in each pair are for a helm that holds still and one that closes in.
- **Why it matters.** It is the game's default for one player on this level. It supports `0117`'s question 8 with numbers: the person's side plays one fighter short, and the helm scores nothing.

### 3.5 N3: the gunner's one aim

- **Read:** `Turrets.step` gives every crewed turret the gunner's one world direction, and fires when its barrel is within the aim tolerance. The computer's own aim (`Turrets.aim`) leads each turret from where it stands. The carrier's turrets stand 82–95 e off its centre, with a spreader of 450 e/s and 1 s life.
- **Checked (probe, four against four):**
  - A gunner aiming from the ship's centre destroyed 0.00–0.03 ships a match, with or without leading the target. It hit 0–2 times a match in the four matches I traced.
  - In the same matches the enemy fighters came to within 159–197 e of the crewed ship (median).
- **Why it matters.** With my script, crewing the guns costs the turrets their aim. A person may do better. Whether one can is `0117`'s question 3 (one aim or each turret by turns) and a playtest question.

## 4. Part H in the measurements

### 4.1 The soak (N4)

- **Checked:** see 2.1 and 2.2. The moves are confined to `hard` on the two planet levels, as `0119` says.
- The harder bot still wins, and wall and body deaths are unchanged (88 → 87).
- The clock ran out more often in multi-player duels on the planet levels (321 → 335 overall). That fits `0119`'s mirror-image circling, which it reduced but did not remove. I did not trace which matches circle.

### 4.2 The slow bot series (checked, N4)

`./gradlew :ai:slowTest --rerun`. I compared its reports in `ai/build/bots/` with `0119`'s tables.

| Report | What it shows | Against `0119` |
|---|---|---|
| `slungor.md` (`BotTricksSeriesTest`, 104 s) | `hard` chose 127 slings on Tvillingarna and 61 on Månringen. While slinging it earned 158 sling stunts and 155 bonuses. It ran 9,481 curve searches and hit 33 times while aiming by them, 2 of the hits round a body. `easy` and `medium` chose 0 slings and 0 searches. No `hard` duel crashed (0 of 64) | **Equal in every cell** |
| `stege.md` (`BotLadderTest`) | `hard` beats `medium` for every personality: Cleo 24–3 (13 drawn, 39 on the clock), Gry 26–2 (12 drawn, 31 on the clock), the others 35–39 won. Planet or wall: `hard` at most 1 of 40 (2.5 %), `easy` at most 3 of 40 (Dag, 7.5 %, at the limit) | Equal to the "after" column |
| `klasser.md`, `klasser-neutral.md` (`ClassBalanceTest`) | Dag: 53.8, 47.5, 46.3, 52.5, 46.3 and 56.3 %; 44 of 240 on the clock. Holger: scout v defender 70.0 %, fighter v defender 67.5 % | Equal |
| `fiender.md` (`EnemyLadderTest`) | Waves: the players win 8, 6 and 0 of 8 against easy, medium and hard. Enemy duels: the harder type wins 37–40 of 40 | Not changed by W9b (the computer does no tricks) |
| `personalities.md` (`PersonalityTest`) | Read; medium bots only, so part H cannot touch it | Not compared row by row; `0119` says unchanged |
| `lag.md` (`TeamBalanceTest`, 576 s) | 15 rows, team 0's share 47.4–54.0 %, every 95 % interval containing 50 %. Five levels: Moderskeppen is not among them | Medium bots, unchanged by part H; the missing level is B1 |

Two things the series shows that `0119` does not dwell on:
- **`hard` hits less than `medium` in self-play:** 1,668 against 2,312 on Tvillingarna, and 1,743 against 2,139 on Månringen. That was so before part H too (1,814 and 1,643, `0119`). Hard bots shoot less and still beat medium 24–39 to 0–5. So the number of hits does not measure the difficulty.
- **The hits round a body are 2 grazes in 64 duels**, the same as `0119`'s "Not checked" says. In the measured series the curved shot is a shot past the rim, not round the planet. That is `0119`'s question 5, and nothing in the numbers settles it.


## 5. The new rule sets (probe)

### 5.1 N6: Riktad sköld

| Pair (Dag, 20 duels each) | Modern | Riktad sköld |
|---|---|---|
| scout v fighter | 40.0 % | 55.0 % |
| scout v bomber | 45.0 % | 30.0 % |
| scout v defender | 50.0 % | 35.0 % |
| fighter v bomber | 40.0 % | **17.5 %** |
| fighter v defender | 42.5 % | **22.5 %** |
| bomber v defender | 50.0 % | 35.0 % |
| On the clock, of 120 | 27 | **64** |
| Mean length | 131 s | 158 s |

- **Read:** `0114` says that the classes are not in balance under this rule set and that the band is not asserted there. It asks the customer whether it should be (question 1). The flight lab measured the bomber at 17.5 % against the defender, with the neutral pilot.
- **Checked:** with Dag, the rows that leave the band are the fighter against the bomber (17.5 %, where the flight lab had 27.5 %) and against the defender (22.5 %). The bomber against the defender is 35.0 % here, where the flight lab had 17.5 %. With 20 duels a row the noise is about ±11 points, so which pairs are out is not settled. But that some are out is.
- **New:** under the rule set, half the duels run out the clock (64 of 120, against 27 under Modern). Under `0114` each of the four parts holds the class's whole shield, so a ship's shield is four times the class's. That is the likely cause (assumed, not traced).

### 5.2 N7: Bara laser

| Level | Medium: decided / at the limit / mean length | Hard: decided / at the limit / mean length |
|---|---|---|
| Tvillingarna | 4 / 5 / 137 s | 6 / 2 / 139 s |
| Grottan | 8 / 0 / 57 s | 8 / 0 / 45 s |
| Månringen | 7 / 3 / 136 s | 7 / 2 / 115 s |
| Gruvan | 8 / 0 / 48 s | 8 / 0 / 36 s |
| Bastionerna | 8 / 0 / 27 s | 8 / 0 / 23 s |

8 duels a cell, fighters with the laser alone, three lives each.

- **Checked:**
  - The bots play the rule set: 72 of 80 duels decided, and no ship crashed.
  - `0113` saw the hardest bots fire 3–14 times in two minutes. Under one hit, that is enough on the cave levels, where duels end in 23–57 s.
  - On the two planet levels, 12 of 32 duels ran out the clock, against 10 of 32 under Modern in the same probe.
- **Not traced:** on Bastionerna at `hard`, start place 0 won 7 of 8. That is 8 duels with different personalities, so it may be chance.
- **A sharp edge (checked).** Given the class unarmed, that is the fighter's cannon and bomb and not the laser alone, the duel bot fails with an `IndexOutOfBoundsException` in `DuelBot.bombWouldHit` (`DuelBot.java:1006`). `Pilot.armedBy`'s Javadoc says that a bot must be given the armed class, and the game does that (`GameMatch.java:206` and `:221`, read). So this is my probe's mistake, and it does not reach the game. It is noted only because a tool that builds bots the way the soak does would meet it.

### 5.3 N8: what no bot can measure

- **Checked:** no shipped level has wormholes or walls that wear. Every `wormholes` list is empty, and every `toughness` is 0.
- **Read (`0116`):** the bots see the walls as built, and do not fly through a hole.
- No bot number can say anything about parts D and E. They are for the playtest's duel on a level made for them.
- **Checked:** the bots press no side-thruster buttons (part A: no `BUTTON_SIDE` in `ai/src/main`), so the scout's new class file changes no bot match. Every medium class duel, the scout's included, is W9's byte for byte (2.2).

## 6. The degenerate, looked for

- **Checked:**
  - In the soak: 0 problems in 1,720 matches. That means no ship at a non-number and none inside a wall (the soak's own checks), and every match ended within its limit.
  - In my probes: 440 Moderskeppen matches and 400 rule-set duels all ended within their limits, without an exception, once the probe gave the bots what the game gives them. The probes did not repeat the soak's checks for non-numbers and walls.
- **The one long lock is B2:** bots that wait for 180 s.
- **Not looked for:** speed against the speed cap, and shots per hit. The soak does not report them, and part H's series reports its own counts (section 4.2).

## 7. Questions for the playtest

1. Moderskeppen, two people at Västra and one bot: the bots wait at their start until the mother ship reaches them, about two minutes at full throttle. Does a match like that feel like a match, or should the bots come to the ship (B2, `0117` question 5)?
2. Moderskeppen alone: one person at the helm with no gun, their team a fighter short, wins about one match in five among bots. Does it feel fair, or would you rather fly a fighter (N2, `0117` question 8)?
3. At the guns: with one aim for four turrets that stand apart, my script hit almost nothing at 150–200 e. Can a person hit with it, and is it fun (N3, `0117` question 3)?
4. Against a `svår` bot on Månringen or Tvillingarna: do you see it swing round the planet on purpose and fire past the rim? Do multi-player duels there now drag (N4)?
5. Riktad sköld: half the bots' duels run out the clock. Do duels under it feel like a stand-off (N6, `0114` questions 1 and 2)?

## 8. Proposals for the customer

1. **Put Moderskeppen in the soak and `TeamBalanceTest` (B1).** Teach `TeamMatches.playGame` the enemy classes and the computer's slots, as `GameMatch` does, and tie `TeamMatches.LEVELS` to the shipped team levels with a test, as `DuelLevelsTest` does for duels. Recommended. Without it, the next change to the bots or the mother ships goes unmeasured on the one level that has them.
2. **Decide what bots do against a crewed mother ship (B2).** Two choices:
   - (a) Teach the bots, in Strid on Moderskeppen, to go after an enemy mother ship when no enemy fighter is in play.
   - (b) Accept it, and change `0117`'s "How to try it" to a setup where each team keeps fighters in play, for instance four a side, so that the playtest meets a match and not a wait. In my probe, crewed matches four a side ended in 32–37 s.
   - My recommendation is (b) for the playtest now and (a) as `0117` question 5's answer, if the customer wants it.

## 9. My probes (outside the repository)

- In the session's scratchpad, `/private/tmp/claude-501/s/285900822530/scratchpad/tele/probe/net/force2dev/fysix2/ai/`:
  - `ModerskeppenProbe.java` (the crewed and uncrewed Strid matches).
  - `RulesProbe.java` (the rule-set duels).
- Each is compiled against the worktree's `build/classes` and run from `ai/` so that it reads `../assets`.
- Outputs, a JSON line per match: `/private/tmp/claude-501/s/285900822530/scratchpad/tele/mod2/`, `.../tele/mod3/` and `.../tele/rules/` (`.../tele/mod/` is an earlier run with fewer fields). The scratchpad may be cleared, so the tables above are the record.
- The probe follows `TeamMatches.playGame`: the same seating, the first second of drawn controls, and the same seeds.
  - Its bots-only matches are therefore what the soak would give if Moderskeppen were in its list, except for the computer slots, which `playGame` lacks.
  - Setups run twice on the same build gave the same results.

## Round 2

Date: 2026-12-18. Reviewed: `w9b-gate` at `2bb08ee9`, in a detached worktree: round 1's `02a1e42a`, then the gate fixes `41fd894b` (code) and `7372a62a` (docs). Read: `git diff 02a1e42a 2bb08ee9` for `ai/`, `sim/src/main` and `0117`'s addendum. I changed no code, test, requirement or data file, and committed nothing. I planted two faults and reverted each; the tree is clean but for this report. My probes were compiled and kept outside the repository, against a copy of the build's classes (end of this section).

### Verdict, round 2

**0 Hinder, 1 Brist, 6 Noteringar.** Both round-1 Brister are closed. The fix for B2 leaves a narrower stall of its own (R2-B1): with a crew that holds still, in the game's seating, bots can shoot at a core that takes no damage until the clock runs out.

**The numbers still do not show whether the game is fun.** They show how bots attack a mother ship crewed by my scripts. They cannot show whether defending one is fun, or whether a person at the guns does better than my script.

### Round-1 Brister

| Round 1 | Closed? | What I checked |
|---|---|---|
| **B1:** no bot measurement plays Moderskeppen | **Closed** | Below, "B1" |
| **B2:** in `0117`'s "How to try it" setup the bots wait at their start for 180 s | **Closed**, with a narrower stall left (R2-B1) | Below, "B2" |

#### B1: Moderskeppen in the soak and the balance series (checked)

- **The list.** `TeamMatches.LEVELS` (`ai/src/test/java/net/force2dev/fysix2/ai/TeamMatches.java:45-52`) names Moderskeppen. `playGame` and `play` now pass the computer's classes and weapons for a level with mother ships, and fly the drones' slots with medium computer pilots (`computerShips`, `armed`, `computers`). For a level without mother ships, all three give nothing, so those matches play as before (read).
- **The tie test (planted).** `TeamBotsTest.theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel` lists `assets/levels`, keeps the files with a team mode, and compares that with the list. It is untagged, so it runs in `quick`. Planted: Moderskeppen removed from `LEVELS`. The test fails, and its message names `levels/moderskeppen.json` as missing. Reverted.
- **The soak's matches (checked, probe).** I called `SoakTest.teamMatch` itself, by reflection, for Moderskeppen: 20 seeds, both orders, 4 and 8 ships, 80 matches. This is the soak's own code, with its non-number and inside-wall checks. Result: 0 problems. The numbers equal `0117`'s table:

  | Ships | Team 0's share | First place's side | At the limit | Mean length | Points a match | Idle spells a match | Closest approach, median |
  |---|---|---|---|---|---|---|---|
  | 4 | 52.5 % | 52.5 % | 40 of 40 | 75 s | 4.13 | 0.05 | 29 e |
  | 8 | 65.0 % | 55.0 % | 40 of 40 | 40 s | 4.28 | 0.05 | 21 e |

  `OBJECT` deaths are 80 of 363 and 62 of 278 (22 %), and no mother ship was lost. Round 1's N1 stands: among bots, the carriers are hazards and not targets.
  - I did not run the full soak, because it runs in another worktree. So I have not seen the claim that the soak's other 3,600 lines and its 1,000 duels are W9b's line for line. From reading `DuelBot`: the new code reaches a match only through `crewedPart`, which returns null when no mother ship is crewed. `mayFire` gives the same answer as before when there is no part. The soak crews nothing.
- **The balance series (checked, run).** `./gradlew :ai:slowTest --tests '*TeamBalanceTest*' --rerun` passed in 987 s. `ai/build/bots/lag.md` has 16 rows:
  - Moderskeppen battle: 167 / 205 / 28, team 0's share **45.3 %** (interval 40.4–50.1 %), 400 with points, 355 at the limit. These are `0117`'s numbers.
  - The 15 other rows: 47.4–54.0 %, as in round 1.
  - My probe, which calls `TeamMatches.play` the way the test does, gives the same 167 / 205 / 28 (R2-N3).

#### B2: the bots and a crewed mother ship (checked, plant and probe)

- **The plant.** `crewedPart` made to return null. `CrewedMotherShipBotsTest` then fails at "seed 1: the bots of team 1 fired 0 shots, and Västra lost 0.0 in 30.0 s". Reverted. The test is untagged and runs in `quick`.
- **Round 1's "How to try it" probe, rerun.** Strid on Moderskeppen, 4 ships: people in seats 1 and 3 crew Västra, and bots sit in seats 2 and 4. 20 seeds, both orders. The crew are scripts:
  - "still": the helm holds still and the gunner aims at the nearest enemy and fires;
  - "goes": the helm flies round the planet toward the nearest enemy and the gunner leads its target.

  I ran each with two pairs of bots:
  - the soak's seating, which round 1 used: Gry in seat 2 and Frej in seat 4;
  - the game's seating: `DuelSetup.nameBots` gives each seat its own named opponent, in the order of `personalities.bots()`, so Bruno in seat 2 and Dag in seat 4 (read, `DuelSetup.java:312`, `GameFlow.java:920`).

| Seating, crew | At the clock, 0–0 | First harm to Västra | Västra lost | Crew won | Gunner's kills | `OBJECT` deaths |
|---|---|---|---|---|---|---|
| Round 1, soak seating, still | 40 of 40 | never | 0 | 0 | 0 | 0 |
| Round 1, soak seating, goes | 39 of 40 | – | 0 | 0 (1 won) | 0.03 a match | – |
| Soak seating, still | **0** | 8.6 s, every match | 40 of 40, median 56 s | 0 | 0 | 123, all Frej's (R2-N1) |
| Soak seating, goes | **0** | 8.3–8.4 s, every match | 40 of 40, median 48 s | 0 | 0 | 123 |
| Game seating, still | **9** | 15–17 s, every match | 31 of 40, median 61 s | 0 | 0 | 7 |
| Game seating, goes | **1** | 15–16 s, every match | 39 of 40, median 43 s | 0 | 0 | 0 |

- **Closed.** The bots no longer wait. In all 160 matches they reached Västra and hurt it within 17 s, as `0117`'s addendum says.
  - Västra's loss gives the other team two of its three points, one per crew member (`0117` question 4).
  - In my probe, the crew's fighters after the loss are left idle by the script. So "the crew won 0" is the script's doing after that point, not a measure of the game.
  - What is measured is how long Västra lasts against two medium bots with a scripted crew: about 45–60 s.
- **What is left** is R2-B1: 9 of the 40 "still" matches in the game's seating.

### R2-B1 (Brist): bots shoot a core that takes no damage

- **What (checked).** In the game's seating with a helm that holds still, 9 of 40 matches still end 0–0 at 180 s.
  - In each of the 9, the bots have broken 15–18 of Västra's 20 parts, including all 4 turrets. Then Västra stops losing anything, for 20–120 s (sampled every 20 s), until the clock runs out.
  - Every one of the 9 still has its shield generator (`kind` `shield`) and its core.
  - In seed 2 order 0 and seed 3 order 1, which I traced every 10 s, the two bots fire 71–105 shots every 10 s, and Västra loses 0. This lasts from 90 s and from 70 s to the end.
- **Why (read).**
  - `DuelBot.crewedPart` (`ai/src/main/java/net/force2dev/fysix2/ai/internal/DuelBot.java:1832`) targets the nearest standing turret, and when no turret is left, the core.
  - `MotherShips` says: "While a shield generator stands, the shield takes the damage of every part first … and the core takes no damage at all; when the last generator is lost … the core can be hurt" (`sim/src/main/java/net/force2dev/fysix2/sim/internal/MotherShips.java:45-48`).
  - So once the turrets are gone, a bot aims at the one part that cannot be hurt. It hits the generator only by chance.
- **Not covered by a test.** `CrewedMotherShipBotsTest` stops at the first harm, within 30 s. Nothing plays a crewed match to its end.
- **Why it matters.**
  - It is round 1's B2 again, narrower: the setup `0117` gives for trying it can still give the playtest a minute or two where the bots fire and nothing happens.
  - It needs a helm that holds still, which is a natural way to play a gun platform.
  - With a helm that moves, 1 of 40 matches stalled. With 8 ships, none did.
- **Severity: Brist**, for the customer to fix or accept. One fix: aim at the generator before the core, or at any part that "opens the way in". `0117` question 11 asks how bots should treat mother ships, and this is part of the answer.

### Noteringar, round 2

- **R2-N1: Frej flies into the crewed carrier (checked).**
  - In the soak's seating, every one of the 123 `OBJECT` deaths in the 40 "still" matches is Frej's: about three a match, which is all three lives in almost every match.
  - Each death is 15–185 e from Västra's centre, which has a radius of 180, and is booked on no one, so it scores nothing.
  - Gry, in the same matches, never dies that way. With Bruno and Dag it happens 7 times in 40 matches with a still helm, and 0 times with a moving one.
  - Frej is the most aggressive personality (aggression 1.0, which scales `closeIn` by 0.6 and `approachSpeed` by 1.5, `personalities.json`). I did not trace whether the carrier's pull or Frej's approach does it.
  - Frej is second in the team order, so he flies free places in larger team matches. The 8-ship crewed matches had 80 `OBJECT` deaths in 40.
  - For the playtest: a bot ramming the ship it attacks may look foolish.
- **R2-N2: the crewed side's numbers move (checked, probe, soak seating).** Round 1's N2 and N3 numbers no longer hold:
  - One person alone at the helm: the crew's share is 35.0 % (4 ships, still), 28.7 % (4, goes), 13.8 % (8, still) and 15.0 % (8, goes). In round 1 these were 15.0, 17.5, 22.5 and 27.5 %.
  - Two people: 7.5 % and 5.0 % with 8 ships, where round 1 had 10.0 and 5.0 %. Västra is now lost in 31–32 of 40 of those matches, where round 1 had 0.
  - My scripted gunner still destroyed 0 ships in all 240 crewed matches (N3 stands).
- **R2-N3: the Moderskeppen balance row sits at the band's edge by chance (checked, probe).**
  - Its share is 45.25 %, which is 0.25 points inside the band; `0117` rounds this to 0.3.
  - Over 1,200 matches (seeds 1–600, both orders), team 0's share is **47.5 %** (44.7–50.4 %). Seeds 201–600 alone give 48.7 %.
  - With the level's two mother ships listed in the other order, which is the same field, seeds 1–200 give 48.9 %.
  - So the row is inside the band. It may lean a little toward Östra, but seeds 1–200 are a low draw.
  - The series is seeded, so it will not fail by itself. But any change that alters these matches draws the row again. If the true share is about 47.5 %, about one draw in six would fall below 45 % (assumed, normal approximation).
  - Choices: more seeds for this row, or accept it.
- **R2-N4: a Javadoc names a test that does not exist (read).** `TeamMatches.LEVELS`'s Javadoc (`TeamMatches.java:42`) says "`TeamLevelsListTest` holds it". The test is `TeamBotsTest.theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel`.
- **R2-N5: the soak's checks skip the drones (read).**
  - `TeamMatches.playGame`'s non-number and inside-wall checks loop over the players' slots only (`for (int i = 0; i < n; i++)`).
  - A carrier's drone at a non-number would therefore not be reported. Moderskeppen has no walls, so only the non-number check is missing.
- **R2-N6: bots-only Moderskeppen is unchanged in kind (checked, probe).** In 80 bots-only matches, 0 mother ships were lost and 0.3 parts a match broken. `OBJECT` deaths were 1.9 a match with 4 ships and 1.6 with 8. Round 1's N1 stands.

### Questions for the playtest, round 2

These replace questions 1 and 3 of section 7. Questions 2, 4 and 5 stand.

1. Crewing Västra against two bots: they reach it in 10–20 s, and my scripted crew lost it in about a minute. Can two people hold it, and is defending it fun (R2-N2)?
2. Hold the helm still and let the turrets work. Do the bots end up firing at the ship to no effect? That would show R2-B1, if it is not fixed.
3. At the guns: my script still hits almost nothing. Can a person (N3)?

### How I checked, round 2

| What | How |
|---|---|
| Plants | `./gradlew :ai:test --tests …` for the tie test and `CrewedMotherShipBotsTest`, each with one planted fault, then `git checkout` of the file |
| Balance series | `./gradlew :ai:slowTest --tests '*TeamBalanceTest*' --rerun`, at `nice 10`; 987 s of test time, load average 50–80 |
| Probes | In `/private/tmp/claude-501/s/285900822530/scratchpad/tele2/probe/net/force2dev/fysix2/ai/`: `ModerskeppenProbe.java` (round 1's, now with `TeamMatches.computerShips`, `armed` and `computers`; time of first harm; `WHO` for the seating; death and stall traces), `BalanceProbe.java` (`TeamMatches.play` for the Moderskeppen row; `rev` lists the mother ships in the other order) and `SoakProbe.java` (`SoakTest.teamMatch` by reflection). Run from `ai/` against a copy of the build's classes in `.../tele2/snap/`. Outputs are in `.../tele2/out/`. The scratchpad may be cleared, so the tables above are the record. |
| Not run | `check`, the full soak and `perf`, which run in another worktree. |

## Round 3

Date: 2026-12-18. Reviewed: `65975c2f`, in a detached worktree: round 2's `4e4166c4`, then the gate fix `65975c2f`. Read: `git diff 4e4166c4 65975c2f` for `ai/`, and `0117`'s addendum, "Second round". I changed no code, test, requirement or data file, and committed nothing. I planted one fault and reverted it; the tree is clean but for this report. My probes were compiled and kept outside the repository, against a copy of the build's classes (end of this section).

### Verdict, round 3

**0 Hinder, 0 Brister, 5 Noteringar.** R2-B1 is closed: no match stalled in 680 crewed matches. At medium and hard, when Västra was the bots' only target, it never went 10 s without losing something. R2-N1 is closed for the mother ship the bots attack, with a small remainder (R3-N2). R2-N4 is closed. The soak and the slow series are unchanged, line for line and cell for cell, apart from their run times.

**The numbers still do not show whether the game is fun.** They show how bots attack a mother ship crewed by my scripts. My crew now loses Västra in about 35 s whatever it does (R3-N3). Whether two people can do better, and whether it is fun, is for the human check.

### Round-2 findings

| Round 2 | Closed? | What I checked |
|---|---|---|
| **R2-B1** (Brist): bots shoot a core that takes no damage | **Closed** | Plant and probe, below |
| **R2-N1**: Frej flies into the crewed carrier | **Closed** for the carrier being attacked. A remainder: 2 crashes in 40 matches in each of two setups, and 8 in 160 eight-ship matches (R3-N2) | Probe |
| **R2-N2**: the crewed side's numbers move | Superseded by R3-N3 | Probe |
| **R2-N3**: the Moderskeppen balance row sits at the band's edge | **Stands, unchanged** | `lag.md`, below |
| **R2-N4**: a Javadoc names a test that does not exist | **Closed** (read). `TeamMatches.LEVELS`'s Javadoc (`TeamMatches.java:41-44`) now names `TeamBotsTest.theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel` | Read |
| **R2-N5**: the soak's checks skip the drones | **Stands** (read). The loops at `TeamMatches.java:345` and `:382` still run over the players' slots only | Read |
| **R2-N6**: bots-only Moderskeppen unchanged in kind | **Stands.** My 80 bots-only probe matches equal round 2's on all 25 shared fields | Probe |

#### R2-B1: the bots break the generator, then the core (checked)

- **Read.** `DuelBot.crewedPart` (`ai/src/main/java/net/force2dev/fysix2/ai/internal/DuelBot.java:1888-1890`) aims at the nearest standing turret. With no turret left, it aims at the nearest shield generator, and then the core.
- **The plant (checked).** I swapped lines 1889 and 1890, so the core comes before the generator. I then ran `./gradlew :ai:test --tests '*CrewedMotherShipBotsTest*'`.
  - `theBotsBreakItsShieldGeneratorBeforeItsCoreAndBreakItUp` fails: "seed 1: Västra broken up at NaN s, its longest spell losing nothing 13.47 s". The other two tests pass.
  - I reverted the change with `git checkout`, and the three tests pass.
- **The same plant in my probe (checked).** The idle crew in the game's and the soak's seating, 80 matches:
  - 13 matches end with Västra standing at 180 s, with its shield generator and core intact;
  - 48 have a spell of 10 s or more in which Västra loses nothing, up to 114 s.
  
  So the test and the probe both see the round-2 fault.
- **The fix in my probe (checked).** Strid on Moderskeppen, 180 s, first to 3, seeds 1–20 in both team orders: 40 matches a row. The carriers' drones are flown by the computer, as `GameMatch` does. In `CrewedMotherShipBotsTest` they hold still. Two people crew Västra, and the bots are medium unless the row says otherwise.

| Seating (bots of the other team), crew | Västra broken up | Time to break-up, median (range) | Longest spell after first harm with no loss | Bots' `OBJECT` deaths at Västra | Shots from within 190 e of its centre |
|---|---|---|---|---|---|
| Round 2: game seating (Bruno, Dag), helm still, gunner fires | 31 of 40 (9 stalled 0–0) | 61 s (median of the 31) | 20–120 s in the 9 | 7 | – |
| Game seating, idle crew | 40 of 40 | 37.0 s (31.1–47.2) | 2.6 s | 0 | 0 of 8,669 |
| Game seating, helm still, gunner fires | 40 of 40 | 37.0 s (30.7–47.2) | 3.3 s | 0 | 3 of 8,706 |
| Game seating, helm flies to them, gunner leads | 40 of 40 | 39.3 s (28.7–52.4) | 8.1 s | 0 | 4 of 9,882 |
| Soak seating (Gry, Frej), idle crew | 40 of 40 | 36.0 s (31.4–43.9) | 3.5 s | 0 | 0 of 8,895 |
| Soak seating, helm still, gunner fires | 40 of 40 | 34.9 s (29.4–51.9) | 7.5 s | **2** | **8 of 8,784** |
| Soak seating, helm flies, gunner leads | 40 of 40 | 36.0 s (30.2–60.0) | 8.7 s | 0 | 0 of 8,970 |
| Frej and Ada, idle crew | 40 of 40 | 30.6 s (26.8–36.2) | 3.4 s | 0 | 0 |
| Frej and Ada, gunner fires | 40 of 40 | 30.3 s (25.6–36.2) | 3.0 s | 0 | 0 |
| Game seating, **hard** bots, idle crew | 40 of 40 | 29.5 s (27.5–37.7) | 3.6 s | 0 | 0 |
| Game seating, **hard** bots, gunner fires | 40 of 40 | 29.7 s (26.8–36.0) | 3.0 s | 0 | 0 |
| Game seating, **easy** bots, idle crew | 40 of 40 | 50.1 s (41.3–91.0) | **21.3 s** (3 matches over 10 s) | **2** | **22** (least 66 e) |

- **Closed.** In 440 matches with four ships, Västra broke up every time, 25.6–91.0 s into the match. No match ended 0–0 at the clock.
  - At medium and hard, no spell after the first harm lasted 10 s with no loss. The longest was 8.7 s.
  - The test's numbers hold in the game's conditions: first harm at 8.6–17.0 s, and break-up within 60 s at medium and hard.
  - At easy, 3 of 40 matches had a spell of 13–21 s. The bots of team 1 died 13 times in those 40 matches, and I did not trace whether the spells were bots waiting to come back. No easy match stalled: the latest break-up was at 91 s.
- **With eight ships** (game seating, idle crew or a gunner that fires; and the soak seating), Västra broke up in 30–38 of 40 matches.
  - The other matches ended at first to 3 within 70 s, with Västra standing.
  - Every match ended by points within 90 s. In the game seating's 80, which I measured for it, no 20 s passed without a hit or a death somewhere on the field: the longest such spell was 10.7 s.
  - Spells of up to 38.6 s with no loss to Västra are the bots fighting the crew's team-mates' fighters. They are not fire wasted on it.
- **One person alone at the helm** (four ships: the turrets aim themselves, and one bot fighter is on the crew's side):
  - Game seating: Västra broke up in 32 of 40 matches, median 84.6 s. 1 match was drawn.
  - Soak seating: 12 of 40, and the crew's side won 13.
  - The longest spell of the whole field without a hit or a death was 19.3 s. The carrier's longer spells (up to 62 s) are the bots busy with the team-mate's fighter.

#### R2-N1: the bots and the hull of the carrier they attack (checked)

- **Read.** `attackPart` (`DuelBot.java:1941`) holds the bot outside the mother ship's reach, with the room it needs to stop. `awayFromCrash` (`:1301`) sees the attacked mother ship's standing parts.
- **Checked.** With an idle crew, in the four rows at medium and hard (160 matches), the attacking bots died by `OBJECT` at Västra 0 times. In round 2 there were 123 such deaths in the soak seating's 40 matches. The least distance any bot fired from was 192 e from Västra's centre, and the median was 237–254 e.
- What is left is R3-N2.

#### The soak and the slow series (checked, run)

- **The soak.** `./gradlew soak :ai:slowTest --rerun`, at `nice 10`. The run took 1 h 29 min, with 3,697 s of soak test time, at a load average of 40–150. This is the full soak: 1,000 duels, and 20 seeds of the W8 part (3,680 lines).
  - Problems: 0 in both parts. Duels: 879 decided, 121 drawn, 335 at the limit, as in round 1.
  - `build/soak/matcher.jsonl` and `matcher-w8.jsonl` are byte for byte those of the soak at the round-1 fix, which the builder kept, and those in the `fysix2-w9b` worktree. I only read those files, and wrote nothing there.
  - The Moderskeppen rows are round 2's: 52.5 % and 65.0 %, 75 s and 40 s.
  - The builder's claim holds.
- **The slow series.** 14 tests in 6 classes, all passed.
  - `stege.md`, `slungor.md`, `klasser.md`, `klasser-neutral.md` and `lag.md` differ from the round-1 fix's reports only in the line that gives the run time. `fiender.md` and `personalities.md` are equal.
  - So `ai/build/bots/*.md` are unchanged, as claimed.

#### R2-N3: the Moderskeppen balance row (checked)

- `lag.md`: Moderskeppen battle, 400 matches, 167 / 205 / 28, team 0's share **45.3 %** (45.25 %), interval 40.4–50.1 %, 400 with points, 355 at the limit. These are round 2's numbers, and the band is still 50 ± 5 % (`TeamBalanceTest.java:90`).
- **How close it is.** A share moves 0.25 points per match. If one of the 400 matches went from team 0's win to team 1's, the row would sit at 45.0 %, on the edge. If two did, it would fail.
- The bots-only matches cannot move with this commit: my probe's bots-only matches are round 2's, and so is the soak. So R2-N3 stands as round 2 put it.
  - Over 1,200 matches the share was 47.5 %.
  - The next change that alters these matches draws the row again, with about one draw in six falling below 45 % (assumed, normal approximation).
  - The choice of more seeds or acceptance is still the customer's.

### Noteringar, round 3

- **R3-N1: bots fly into a mother ship they are not attacking (checked, probe, and read). This is how round 1's N1 happens.**
  - Bots-only Moderskeppen, 20 seeds, both orders:
    - four ships: 76 of 296 deaths are `OBJECT` (26 %). 45 are within 240 e of the dying bot's own carrier's centre, 31 of the enemy's, and none elsewhere;
    - eight ships: 62 of 248 (25 %). 33 are at the bot's own carrier and 29 at the enemy's.
  - **Traced:** Frej (team 1) came back at (5494, 2499) at 34.6 s. He flew west, speeding up to 420–440 e/s, straight through Östra, his own carrier, and died `OBJECT` 151 e from its centre at 37.6 s. He came back and did the same again at 42.8 s.
  - **Read:** `awayFromCrash` (`DuelBot.java:1240`) pushes away from bodies, walls, the edge and ships. Since this commit it also pushes away from the parts of the one mother ship the bot attacks (`:1301`). No other mother ship is seen. `crewedPart` is the only reader of `view.motherShips()` in `ai/src/main`.
  - **Why it matters.** Among bots, a quarter of all deaths on this level are bots ramming a carrier, half of them their own. In the playtest, the other team's bots may be seen flying into Östra: Frej did so twice after Västra broke up.
  - It predates this commit. One fix: let the crash check see every mother ship's standing parts, as it now sees the attacked one's.
- **R3-N2: the remainder of R2-N1 (checked, probe).** Bots still hit the crewed carrier, or fire from inside its reach, in three setups that `CrewedMotherShipBotsTest` does not play:
  - **A gunner that fires, soak seating:** 2 crashes, in seed 13 in both orders, and 8 shots of 8,784 from within 190 e. The least was 122 e.
    - Traced: Frej closed at about 150 e/s from 285 e to 157 e. His velocity then turned by about 90° in 0.15 s, and he died 57 e from Västra's centre at 35.3 s.
    - I did not establish the cause. The turn may be a hit, a contact or a dodge.
  - **Easy bots, idle crew:** 2 crashes, in seed 4 in both orders, and 22 shots from within 190 e. The least was 66 e. Easy bots react more slowly, and the stopping room uses the reaction time. This is assumed, not traced.
  - **Eight ships:** 8 `OBJECT` deaths at Västra in 160 matches. Some may be bots that are not attacking it at that moment, so their crash check does not see it (R3-N1). Not traced.
  - All three are rare: no more than 2 crashes per 40 matches, against round 2's three a match. The test plays medium, an idle crew and seeds 1–2.
- **R3-N3: Västra now falls in about 35 s whatever my crew does (checked, probe).**
  - In four-ship matches with two people aboard, Västra broke up in 320 of 320 matches, across 8 seatings and crews. My crew won 0.
  - A gunner that fires did not slow the bots: 37.0 s against 37.0 s for an idle crew in the game's seating, and 34.9 s against 36.0 s in the soak's.
  - My gunner hit 34–86 times in 40 matches and destroyed 0 ships in four-ship matches, and 2 in 40 eight-ship matches. Round 1's N3 stands: one aim for four spread turrets hits little in my script's hands.
  - In round 2, in the game's seating with a still helm, Västra lasted a median 61 s, and 9 of 40 matches stalled.
  - Whether two people can hold it longer, and whether 35 s against two medium bots is right, is `0117`'s question 11 and the playtest's.
- **R3-N4: what `CrewedMotherShipBotsTest` covers (read).** Seeds 1 and 2, medium, Ada and Bruno, an idle crew, and drones held still (`CrewedMotherShipBotsTest.java:40-49`). It catches the core-first plant, and `0117` reports that it catches the other two. It does not cover the remainders in R3-N2. Since this commit it carries no `@Krav`; that is for the requirement review.
- **R3-N5: R2-N5 stands (read).** The soak's non-number check still skips the carriers' drones (`TeamMatches.java:382`).

### Questions for the playtest, round 3

These replace round 2's questions 1 and 2. Round 2's question 3 and section 7's questions 2, 4 and 5 stand.

1. Crewing Västra against two bots: my scripted crew lost it in about 35 s every time, whether or not it fired back. Can two people make it last, and does it feel like a fight or a countdown (R3-N3)?
2. Watch the other team's bots near their own mother ship, especially as they come back after a death. Do they fly into it, and does it look foolish (R3-N1)?

### How I checked, round 3

| What | How |
|---|---|
| Soak and slow series | `./gradlew soak :ai:slowTest --rerun`, at `nice 10`. Outputs compared with `cmp` and `diff` against the round-1 fix's soak and bot reports, which the builder kept in the session's scratchpad (`r2/soak-r1`, `r2/bots-r1`), and against `fysix2-w9b/build/soak`, which I read |
| Plant | `crewedPart` with the core before the shield generator. `./gradlew :ai:test --tests '*CrewedMotherShipBotsTest*'` failed as above, then `git checkout` of `DuelBot.java`, and the three tests passed |
| Probes | `/private/tmp/claude-501/s/285900822530/scratchpad/tele3/probe/net/force2dev/fysix2/ai/ModerskeppenProbe.java`: round 2's probe, now with an idle crew (`idle`), the least firing distance, `OBJECT` deaths at the crewed ship, the time of break-up, the spells after first harm with no loss, the longest spell of the whole field with no hit or death, the bots' difficulty (`DIFF`), and death and position traces. Compiled against a copy of the build's classes in `.../tele3/snap/` and run from `ai/`. The planted run used a copy of `DuelBot.java` compiled outside the repository (`.../tele3/plant/`). Outputs are in `.../tele3/out/`, `out2/`, `out3/` and `out-plant/`. The scratchpad may be cleared, so the tables above are the record |
| Not run | `check` and `perf`. Neither is in my brief, and other worktrees were running theirs |

**What I could not verify:**
- Why Frej turned into the hull in R3-N2's crash with a gunner that fires.
- Whether the easy bots' longer spells are bots waiting to come back.
- How any of this feels to a person.
