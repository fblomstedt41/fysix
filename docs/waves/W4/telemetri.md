# Telemetry analyst's report, W4

Date: 2026-12-01. Reviewed commit: `ae2b62c`. Written by the review agent `telemetrianalytiker`, in English at the customer's request. I have not changed code, tests, requirements or data, and I have not committed. This file is the only thing I wrote in the repository. During the review other agents added `arkitektur.md`, `bilder.md`, `flyglabb.md` and `spelprov.md` to this folder; they are not mine, and I have not read or judged them.

Labels: **Blocker** (the gate must not pass), **Flaw** (to be fixed in the wave, or accepted by the customer), **Note**. The numbering is new for this report; findings from W3 are named "W3 B4", "W3 N11" and so on (`docs/waves/W3/telemetri.md`).

**Outcome: 0 Blockers, 1 Flaw, 9 Notes.**

**Telemetry has no Blocker for the gate.** All 1,000 soak matches end, and none has a failed step, a NaN, a ship inside a wall or outside the field. The same holds for the 8,793 other matches I ran. The caller asked three questions:

- **Do explosions chain through Grottan?** No. 61 of the soak's 8,043 deaths (0.8 %) were caused by an explosion's wave or shrapnel. Not one of the ships killed that way went on to kill another ship with its own explosion. The same holds in 890 extra Grottan matches and in 221 Grottan matches where every bot drops bombs (N1).
- **Why did four-player Grottan change?** Explosions are not the cause. The momentum of shots is: the recoil and the push of a hit. Before W4 the two ships on each side of the cave killed each other at nearly the same moment, three times over. Now one of them often survives. With recoil alone the lower start points win, and with the push alone the upper ones do. With both, the lower start points win 58 of the 69 decided matches (N2).
- **Does start place 1 still win three-player matches?** Yes, as at W3 (W3 N3). Slot 1 starts alone on its side of Grottan and Tvillingarna. It wins 106 of the 110 decided three-player matches in Grottan and 88 of 104 in Tvillingarna. In Månringen it wins 31 of 100.

**Nothing in W4 locks a match.** The soak's one time-out is two bots touching that stop fighting (B1). The W3 gate predicted it (W3 N11), and it is already in the code at the end of W3 (`58efdfd`). W4 neither causes it nor breaks it up. Without the time limit, that match lasted 1,004 s.

**The numbers do not show whether the game is fun.** They show how simple bots play each other. They do not show how explosions, recoil and the bomb feel, or how people use them; that is for the playtest (section 8).

## 1. How I checked

| What | How |
|---|---|
| The soak at `ae2b62c` | The caller's run: `build/soak/rapport.md` and `matcher.jsonl`, read in full. I did not run `./gradlew soak` myself, so as not to disturb the other agents' Gradle runs. |
| My replay of the soak (checked) | A program outside the repository (`SoakProbe4`) built from `git archive ae2b62c` of `format`, `sim`, `ai` and `assets`. It follows `SoakTest`'s schedule exactly: levels, rules, player counts, seeds, the random first second, and the weapons cannon, bomb and shrapnel. **It reproduces all 1,000 rows of `matcher.jsonl`**: steps, winner, time-out, and the shot, ram and own counts, with 10,368,943 steps in total. For each match it also writes every kill, hit (with the weapon, matched to the shots in flight), shot, explosion, sling passage, contact between ships, respawn and landing, plus speeds, controls and stillness per ship. |
| W3 end as the baseline (checked) | The same schedule on `58efdfd`, the W3 gate fix, with the probe I used at W3. Its result is 616 decided, 384 drawn and 1 time-out. |
| Attribution (checked) | The soak's 1,000 matches at `ae2b62c`, each time with one W4 effect switched off: waves (the three impulses set to 0 in a copy of `tuning.json`), the jet (`jet.range` 0), shrapnel (left out of the match's weapons), recoil, and the push of a hit. The last two need a scratch copy of `Combat.java` (lines 136 and 272) with a switch; the repository is untouched. **With all five off, `ae2b62c` plays the 1,000 matches exactly like `58efdfd`:** the same steps, winners and every kill. So every change in the soak comes from these five effects. |
| Extra Grottan matches (checked) | 890 matches with three and four players, seeds 1,000–4,999, the soak's schedule filtered to Grottan. |
| Bomb (checked) | A scratch bot (`Bomber`): the shipped bot that also holds the bomb button when an enemy is within 400 e. 240 duels against the shipped bot, all levels and rules, each bot in slot 0 for half of the matches (seeds 30,000–30,239). Then 221 three- and four-player Grottan matches where every bot is a `Bomber`. |
| Bot against a stationary ship (checked) | As at W3. 70 matches: Grottan with Modern 20 seeds × 2 slots, the rest 3 seeds × 2 slots. Limit 600 s. |
| Traces (checked) | Soak match 430 at 0.05–20 s resolution, and again without the limit. Extra match 1432. Soak matches 34, 52 and 70 compared across variants. |
| Read | `SimpleBot`, `SoakTest`, `BotWorlds`, `DuelLevelsTest`; in `sim`: `Combat`, `Waves`, `Explosions`, `Jets`, `Shots`, `Tuning`, `SimEvent`; `MatchStats`; the pause and results parts of `GameFlow`; `docs/adr/0039`, `0040`, `0041`; the weapon, ship, rule and tuning files; `omfang.md`; the plan's section on W4. |

In total 9,793 replayed matches, about 209 hours of game time, plus 70 against a stationary ship. All of it ran outside the repository (section 10).

Words as before: **checked** (I ran or traced it), **read** (in the code or a document), **assumed**.

## 2. Key figures

From the soak (1,000 matches) unless stated otherwise. The column "W3 end" is my run of `58efdfd`. At the W3 gate (`974ce11`) the figures were 609 / 391 / 34 time-outs. In the earlier W3 report (`dc3eca1`) they were 614 / 386 / 0.

| Measure | W3 end (`58efdfd`) | W4 (`ae2b62c`) | Limit or comparison | Assessment |
|---|---|---|---|---|
| Lock-ups: failed step, NaN, ship in a wall or outside the field | 0 | 0; and 0 in 8,793 more | 0 (plan, W3) | **Holds** |
| Matches ending on the soak's 180 s limit | 1: Tvillingarna, Klassisk, duel; two ships stuck together | 1: Grottan, Klassisk, four players; the same | Shipped rules have no time limit | **B1** |
| Decided / drawn | 616 / 384 | 679 / 321 | – | Most of the change is four-player Grottan (N2) |
| Duels drawn: Grottan / Månringen / Tvillingarna | 103 / 61 / 79 of 112 | 109 / 61 / 74 of 112 | – | W3 N1, N2 stand |
| Duel deaths in the same step as the opponent's | 66.9 % | 66.8 % | – | W3 N1 stands |
| Duels: one-sided kills by slot 0 | 48.3–50.8 % per level | 47.7–51.8 % per level; 50.0 ± 3.9 % overall (95 %) | 50 ± 5 % (plan, W8) | **Holds** |
| Three players: wins by the slot that starts alone (slot 1), of decided, Grottan / Tvillingarna | 111/111, 84/104 | 106/110, 88/104; extra Grottan runs 433/441 | 33 % would be even | W3 N3 stands |
| Three players, Månringen, slots 0/1/2 | 27/41/34 | 43/31/26 | 33 % each | Chaos between runs, about ±10 points |
| Four players, Grottan: decided; wins by slot | 12 of 110; 0/0/8/4 | 69 of 110; 32/26/4/7. Extra runs: 268 of 445; 104/124/18/22 | 25 % each | **N2** |
| Four players, Tvillingarna / Månringen, wins by slot | 30/28/18/22, 24/20/27/25 | 26/22/27/28, 25/23/27/26 | 25 % each | Even |
| Mean length: duels G / M / T; Grottan with 3–4 | 72 / 95 / 120 s; 24 s | 72 / 95–105 / 121–122 s; 39–44 s | – | N2 |
| Time to first kill, duels, median G / M / T | 23.6 / 27.5 / 37.0 s | 23.6 / 29.1 / 40.0 s | – | Unchanged |
| Duels with 60 s or more without a kill | Månringen 6, Tvillingarna 1 (stuck pair) of 112 each | Månringen 11 of 112; longest 75.5 s | – | W3 N6 stands |
| Deaths: shot / ram / wall / planet / explosion | 90.7 / 8.6 / 0.2 / 0.5 / – % | 87.7 / 10.6 / 0.56 / 0.40 / 0.76 % | – | N1, N3 |
| Explosions | – | 8,043, one per destroyed ship | One per explosion (FX_R14.01) | Holds |
| Explosions that hurt another ship; damage per ship hurt | – | 8.5 %; median 7.3, at most 48.8 | A fresh fighter has 150 | N1 |
| Chains (an explosion death that causes another) | – | 0 of 61 | – | **None** (N1) |
| Shots per cannon hit, all / duels G, T, M | 3.02 / 1.75, 2.42, 3.38 | 3.19 / 1.78, 2.52, 3.28 | – | N5 |
| Seconds with a hit, 2 / 3 / 4 players | 8.6 / 22.2 / 28.4 % | 8.7 / 23.0 / 28.9 % | – | Unchanged |
| Sling bonuses per match, Modern: Tvillingarna, Månringen | 3.66, 2.83 | 3.72, 2.69 | – | Unchanged; bots do not seek slings |
| Top speed; share of time above 450 e/s | 811 e/s; 0–1.65 % | 859 e/s; 0–1.62 %. With bombs: 1,143 e/s | Hard cap 1,500 | Holds |
| Most shots / waves at once | 48 / – | 74, with up to 44 pieces of shrapnel / 4. With bombs: 10 waves | 2,048 / 64 | Holds |
| Respawns | 5,546, all after exactly 240 steps | 5,594, the same | 2 s | Holds |
| Ships overlapping after a step; jump beyond the speed | 0.0 e; jump not measured the same way | 0.0 e; at most 0.017 e | 0.1 e | Holds |
| Matches with resting contact between ships | 2 | 3 | – | B1 |
| Bombs dropped | – | **0** | – | N6 |
| Engine / trigger, share of time in play | 19.5 / 16.5 % | 21.7 / 16.6 % | – | – |
| Bot against a stationary ship, Grottan, Modern | 55–70 s (W3 gate) | 59–98 s, 40 of 40 finished, 3 kills each. Tvillingarna and Månringen 55–69 s; Grottan under Klassisk 13.3 s, as at W3 (W3 N10) | – | Holds |
| Difficulty steps | Cannot be measured: one bot | Same | From W6 | – |

## 3. What W4 changed in the soak, and why

Each row is the full soak schedule (1,000 matches) on `ae2b62c`, with the W4 effects named switched off. G3 and G4 are Grottan with three and four players.

| Variant | Decided / drawn / time-outs | G3: length; slot 1 wins | G4: decided; wins by slot | Rams / wall deaths | Explosion deaths | Shots per hit |
|---|---|---|---|---|---|---|
| `58efdfd` (W3 end) | 616 / 384 / 1 | 24.0 s; 111/111 | 12; 0/0/8/4 | 691 / 16 | – | 3.02 |
| `ae2b62c`, all five off | **identical to `58efdfd`, match by match** | | | | | |
| no waves | 673 / 327 / 0 | 42.4 s; 111/111 | 59; 24/20/5/10 | 817 / 35 | 22 | 3.25 |
| no jet | 679 / 321 / 0 | 40.8 s; 105/109 | 69; 33/26/4/6 | 841 / 50 | 55 | 3.21 |
| no shrapnel | 677 / 323 / 1 | 41.7 s; 107/110 | 70; 30/27/5/8 | 833 / 53 | 36 | 3.23 |
| **no recoil** | 700 / 300 / 0 | **24.5 s; 111/111** | **104; 0/0/58/46** | 676 / 7 | 41 | 2.97 |
| **no push of a hit** | 741 / 259 / 0 | **24.2 s; 111/111** | **105; 47/55/1/2** | 545 / 7 | 37 | 3.15 |
| `ae2b62c` as shipped | 679 / 321 / 1 | 41.4 s; 106/110 | 69; 32/26/4/7 | 854 / 45 | 61 | 3.19 |

- **Waves, the jet and shrapnel each change the course of many matches.** Compared with the shipped code, switching off the waves changes 630 matches, shrapnel 379 and the jet 277. None of them changes the totals much.
- **Recoil and the push of a hit decide the totals.** Each one alone breaks the mirror in four-player Grottan: one ship on each side often comes out of the side fight with a life left. Which side wins depends on which effect is on. Recoil alone favours the lower start points (slots 0 and 1, y = 300); the push alone favours the upper ones (slots 2 and 3, y = 1,900). With both, Grottan becomes a longer, mixed match.
- **In the soak, explosions decide little.** They cause under 1 % of deaths (N1).

## 4. Flaw

### B1. Two bots that touch stop fighting, and the match stands still

- **What (checked).** Soak match 430 (Grottan, Klassisk, four players):
  - At 65.6 s slots 0 and 1, the last two ships with one life each, crash at 131 e/s.
  - From then on they stay touching, 11–13 e apart (12 e is the sum of their radii), about 90 e above the cave floor. Neither fires a single shot.
  - The match ends as a draw on the soak's 180 s limit, after 7,410 contacts below 5 e/s.
  - **Without the limit it ended after 1,004 s**, when slot 0 finally shot slot 1. The ships stayed stuck together for about 938 s.
- **The same elsewhere (checked).**
  - At `58efdfd` it was soak match 561 (Tvillingarna, Klassisk, duel, 8,273 contacts, time-out).
  - In my extra runs, match 1432 (Grottan, Klassisk, three players) was stuck in the same way from about 64 s to the limit; it was decided on lives left.
  - Shorter episodes of resting contact happened in soak matches 280 and 367, and in five other extra matches (3–1,479 contacts each).
  - **Rate:** at the limit in 1 of 1,000 soak matches, and in 1 of 890 extra Grottan matches. All three cases at the limit were under Klassisk; I do not know why.
- **Why (read and traced; one step assumed).**
  - The trace of match 430 from 100 to 103 s, at 0.05 s, shows a cycle of about 0.75 s. Slot 0's nose swings from 85° down to −4° and back, toward the other ship and away from it.
  - Over 70–180 s I took 2,201 samples, 0.05 s apart. Slot 0's nose lay within 4.6° of the other ship 245 times, which is the bot's firing tolerance of 0.08 rad (`SimpleBot.java:47`). In 220 of those it was thrusting. Slot 1 shows the same, 209 of 241.
  - At 12 e this bot thrusts only when its safety rule has taken over; otherwise it thrusts only toward a target more than 600 e away (`:100–103`, `:126`). The safety rule never fires (`:102`). So when the nose comes round, the bot is mostly escaping the floor rather than aiming. In the other 25 samples it did not fire either. I assume the plan it made up to six steps earlier still held.
  - **Assumed:** the floor's danger rule takes over just as the aim settles, and since most thrusts start with the nose toward the other ship, the two push against each other and stay together. I have not instrumented the bot.
  - This is what W3 N11 described, with the backing-off rule narrowed to landed targets in `58efdfd` (W3 B4). The W4 jet does not separate the ships: each ship's jet points away from the other.
- **Why it matters.**
  - Modern and Klassisk have no time limit, and the duel menu lets every seat be a bot (W3 B4). Such a match can stand still for a quarter of an hour. It can be left through the pause menu (`GameFlow.java:290–298`, read).
  - **Assumed:** a person who parks against the bot's side near a floor may never be shot at. Only the playtest can show that (question 1).
  - In the soak, a time-out from a stuck pair looks the same as a real lock-up that ends on the limit. Only a trace tells them apart.
- **Severity: Flaw.** It is not a Blocker: every match ends, the soak's checks pass, and the behaviour is already in the code at the end of W3. It should be fixed or accepted by the customer before the playtest judges the bot (FX_R12.13). Two ways to show a fix:
  - a test with two bots started touching above Grottan's floor that must exchange a kill within a set time;
  - "matches with resting contact" in the soak's per-match row.

## 5. Notes

### N1. Explosions do not chain, and do little between bots

- **Measured (checked).** All 8,043 destroyed ships exploded.
  - 685 of the explosions (8.5 %) hurt another ship.
  - A ship hurt by an explosion lost 7.3 in the median, 14.1 at the 90th percentile and 48.8 at most. A fresh fighter has 150.
  - **61 deaths (0.76 %) came from an explosion:**
    - 30 by shrapnel;
    - 31 by the wave: 28 of them booked on the dying ship itself (N4), 2 on no one, 1 on another ship.
  - I count as a **chain** a death by a wave or shrapnel whose own explosion then kills another ship by wave or shrapnel. **There was not one**: not in the soak, not among the 89 explosion deaths in the extra Grottan runs, and not among the 59 when every bot dropped bombs.
  - Bursts of four deaths within one second are as common in four-player Grottan as before W4 (106 and 104 of 110). They are the two side fights ending at nearly the same time, not chains.
- **In Grottan with four players** explosions matter most, and still little. 21 of 1,247 deaths came from an explosion. In 10 of the 69 decided matches the winner was a ship whose explosion killed its killer, after it had itself been destroyed with lives left.
- **Why (read).** A fighter's wave reaches 300 e and hurts only within 75 e, with at most 12 damage (`tuning.json`: `wave.smallImpulse` 600, `wave.damageReach` 0.25, `wave.damagePerImpulse` 0.02). Its 10–11 pieces of shrapnel (one per unit of mass) do about 4.5 each (`shrapnel.json`). Bots rarely end up that close to a dying ship unless they rammed it.
- **Assessment.** That explosions rarely kill fits a fighter's small wave. Whether they feel strong enough is for the playtest (question 2).

### N2. In Grottan with three or four, momentum breaks the mirror, and the lower start points now win

- **Measured (checked, section 3).**
  - **Four players.** Before W4, the two ships on each side of the cave killed each other at nearly the same moment, three times, and 98 of 110 matches ended with all four gone after 24 s.
    - Now one ship often survives its side's fight and meets the survivor from the other side: 69 of 110 are decided, in 41.7 s on average.
    - The lower start points (slots 0 and 1) win 58 of 69: 84 %. In the 890 extra matches it is 228 of 268, 85 %.
    - Grottan's 333 matches now have 126 different courses (who kills whom, in what order), against 47 at W3 end.
  - **Three players.** Matches last 39–44 s instead of 24 s. The slot that starts alone still wins 106 of 110, as in W3 N3.
- **Why (checked).**
  - Recoil and the push of a hit each break the mirror on their own (section 3).
  - The cannon moves a fighter 2.7 e/s per shot, either way (`docs/adr/0039`). Over a burst at 6 shots a second that comes to about 16 e/s per second.
  - The bot aims as if neither it nor the target is pushed (`SimpleBot.java:251`). I assume that is why it misses the ship whose motion the momentum changes. Which ship survives therefore follows from small, mirrored differences, not from anything a person could see.
- **Assessment.** It is a property of identical, predictable bots more than of the cave. The earlier caution stands: Grottan with three or four players looks unfair by start point among bots (W3 N3, playtest question 5). The soak is now much better at finding lock-ups in Grottan, because Grottan's matches are no longer copies of each other.

### N3. The new play in Grottan brings rams, and deaths against the floor

- **Measured (checked).**
  - Rams killed 2 ships in Grottan with three or four players before W4, and 247 now.
  - Deaths against a wall rose from 16 to 45, 40 of them in Grottan (38 under Klassisk, where walls kill).
  - 31 of the 45 came within 1.5 s of a crash between ships, and 22 of these also within 400 e of another ship's explosion. Most of the other 14 were in Grottan under Klassisk, shortly after cannon hits.
  - Example, soak match 34: slots 0 and 2 crash at 310 e/s at y = 211, and slot 0 is destroyed. Slot 2 hits the floor 0.7 s later.
  - Rams fell in Månringen (579 to 537) and in Tvillingarna (110 to 70).
- **Why (checked in part).**
  - The survivors of the side fights now meet low in the middle of the cave.
  - A crash at 300 e/s, then the explosion's push of up to 55 e/s, throws the survivor at the floor.
  - Without waves, wall deaths fall from 45 to 35, so most of them do not need the wave.
- **Assessment.** Under Klassisk this is how walls should work. Whether a crash next to the floor should so often take both ships is for the playtest (question 2).

### N4. The wave of a destroyed ship is booked on the ship that destroyed it, so dying from it counts as your own crash

- **What (read).**
  - A destroyed ship's wave carries the destroyer's slot (`Combat.java:403`, `Explosions.java:97–101`). The wave books its damage on that slot (`Waves.java:136`; `docs/adr/0040`: "booked on whoever set it off").
  - When the wave kills the destroyer, the event says the destroyer destroyed itself. `MatchStats.java:73` then counts it as the destroyer's own crash, and the dead ship gets no kill.
  - Shrapnel is booked the other way, on the wreck's player. `0041` moved it there because, booked on the destroyer, "the destroyer was hurt by 'its own' shrapnel".
  - Shrapnel hits also count as hits for the dead ship (`MatchStats.java:65`) without any shot fired.
- **Measured (checked).**
  - 28 deaths in the soak were a destroyer killed by its victim's wave, all counted as own crashes. 365 of the 377 wave hits landed on the ship booked as their cause.
  - 662 hits were shrapnel, 0.9 % of all hits, and 600 of them struck the destroyer.
  - The soak report lists the 28 as "wave (egen)".
- **Why it matters.** The results screen shows crashes and hits per player (`GameFlow.java:479`; FX_R13.01). A player who dies from the blast of the ship they just shot sees an own crash, and their opponent gets no kill. The two booking rules disagree with each other.
- **Assessment: Note.** It is a documented choice in `0040` and the numbers are small. Which booking the customer wants is a question of design (question 2).

### N5. The bot does not know about recoil, and in duels it does not matter (`0039` asks)

`docs/adr/0039` leaves to this review whether the bot needs to know about recoil.

- **Duels (checked).** Shots per cannon hit:

  | Level | No recoil | With recoil |
  |---|---|---|
  | Grottan | 1.77 | 1.78 |
  | Tvillingarna | 2.42 | 2.52 |
  | Månringen | 3.40 | 3.28 |

  These are within ±4 %. Without recoil they are within 0.02 of W3 end.
- **Grottan with three or four (checked).** Shots per hit went from 1.78 to 2.16. Without recoil, but with everything else, it is 1.76; with recoil but no push, 1.81. So the drop comes from the new kind of play (N2), not from the bot's aim.
- **Assessment.** Telemetry gives no reason to teach this bot about recoil. Recoil does decide who wins the mirrored fights in Grottan (N2).

### N6. The soak never uses the bomb; a scratch bomber shows no dominant weapon, but bombs kill through walls

- **What (read).**
  - The shipped bot never presses the second weapon (`SimpleBot.java`: only `BUTTON_FIRE`).
  - The soak's random first second presses only fire (`SoakTest.java:123`). So **not one bomb was dropped in the soak**, and the soak says nothing about the bomb.
- **Scratch bomber against the shipped bot (checked; 240 duels).**
  - The bomber won 35, the shipped bot 74, and 131 were drawn.
  - The bomber killed itself with its own bomb 15 times. Its bomb killed the other ship directly 6 times.
  - Per level: in Grottan all 80 but one were drawn. In Månringen the bomber lost 24 to 52; in Tvillingarna it lost 11 to 21.
  - This is one crude way to use the bomb, not how people will use it.
- **Every bot bombing in Grottan (checked; 221 matches).**
  - 237 of 1,965 deaths were against a wall, and 216 of these came within 1.5 s and 1,200 e of a bomb blast, under Modern as well as Klassisk.
  - The blast pushes a fighter by up to 545 e/s at its centre (`bomb.json`: impulse 6,000; mass 11). The highest speed seen was 1,143 e/s.
  - Explosions still did not chain, no ship ended up in a wall or outside the field, and no step failed.
- **Assessment.** No sign of a degenerate weapon among bots, and no lock-up. But the soak cannot show either until something in it uses the bomb. Whether the bomb is worth using, and whether it throws ships into walls too easily, is for the playtest (question 3).

### N7. What the soak's data still lacks (W3 B2 and N12, continued)

`matcher.jsonl` still has one row per match with three death counts.

- **What it cannot show.** Who killed whom and when; shots, hits and their weapon; explosions; resting contact between ships; the longest stretch without a kill; speeds. For this review I replayed the whole schedule eight times with my own program.
- **Its cause labels are now misleading.** "nedskjuten av annan" includes 30 shrapnel kills and 1 wave kill. "wave (egen)" means killed by the wave of the ship one destroyed (N4), not by one's own weapon.
- **What it would need.** From W6, when bots and weapons change, every gate will need the per-kill data and the contacts per match. "Bombs dropped" should also be in the row.

### N8. What I looked for and did not find

In the 9,793 replayed matches:

- no failed step, NaN, ship inside a wall or ship outside the field;
- no pair of ships in play overlapping after a step (largest 0.0 e);
- no ship moving further in a step than its speed allows (at most 0.017 e beyond it);
- every one of the 55,008 respawns after exactly 240 steps, at its own start point, and no ship with lives left failed to come back;
- no speed above 1,143 e/s, against a hard cap of 1,500;
- at most 74 shots and 10 waves at once, against caps of 2,048 and 64;
- no ship landed or crushed, so the soak does not exercise landing.

The duel levels have no loose objects, so the soak does not exercise the collisions of loose objects with ships (`0051`) either. That every ship explodes exactly once (FX_R14.01) holds: 8,043 explosions for 8,043 deaths.

### N9. W3 notes that stand at this commit

| W3 finding | Status at `ae2b62c` |
|---|---|
| W3 B4, the bot backed away below 300 e | **Fixed** in `58efdfd` (checked): no Månringen match times out (34 at the W3 gate, 0 now), and its duels last 95–105 s on average |
| W3 N1, same-step kills | Stands: 66.8 % of duel deaths |
| W3 N2, Grottan plays alike | Duels: still 109 of 112 drawn, at 72 s. With three or four players much less alike now (N2) |
| W3 N3, the lone start wins with three | Stands (section 2) |
| W3 N5, slow bot | Stands: engine on 22 %, trigger 17 % of the time in play; one bot stood still for 25 s (soak match 675) |
| W3 N6, the planet in between | Stands: 11 of 112 Månringen duels have 60 s or more without a kill; one ship hovered within 150 e of one spot for 40 s (match 653) |
| W3 N11, ships stuck together | **Back with the shipped bot**: now B1 |
| W3 N12, soak data | Stands: N7 |

## 6. What I could not check

- Whether the game is fun. How explosions, recoil, the jet and the bomb feel. Whether the fight can be read under explosions.
- How people use the bomb and the jet. The jet's effect on other ships appears only indirectly (277 matches change course without it).
- Whether a person touching the bot is never shot at (B1); I assume so from the bot's rules.
- Why all three stuck pairs at the limit were under Klassisk.
- Whether the lone start in Grottan with three still wins when the start points are reordered. I showed that at W3 (W3 N3) and did not repeat it.
- The client's effects, the radar, the recording and the network trial: I read no client code beyond the pause menu and the results columns, and I did not run `quick` or `check`.

## 7. Verdict

No Blocker from telemetry. B1 (stuck pairs) should be fixed, or accepted by the customer, before the playtest judges the bot. The notes need no action for this gate; N4 needs a decision on design, and N6 and N7 matter from W6.

## 8. Questions for the playtest

1. **Touching the bot (B1).** Fly up beside the bot and stay touching it, once in the open and once just above Grottan's floor. Does it stop shooting? Can you win by staying there? Then set up a bot-against-bot duel in Grottan under Klassisk: does it ever stand still with the two ships stuck together?
2. **Explosions up close (N1, N3, N4).** Shoot or ram an opponent at close range. Do you notice its blast and shrapnel hurting and pushing you? When a crash next to the floor kills you as well, does that feel fair? If the blast kills you, the results show an own crash and your opponent gets no kill. Does that feel right, and can you tell who killed whom?
3. **The bomb (N6).** Use it against the bot and against a person, in Grottan and in the open. Is it worth using? Does it throw ships into walls too easily? Among bots, 216 of 237 wall deaths in Grottan followed a bomb blast. How often do you blow yourself up?
4. **Recoil and the push of hits (N2, N5).** Do you feel the recoil, about 16 e/s for each second of firing, and the push when you are hit? Does a long burst drift you somewhere you did not want, such as into Grottan's floor or a planet?
5. **Three or four in Grottan (N2, W3 N3).** Among bots in Grottan, the lone start wins 98 % of the decided three-player matches, and the two lower starts win 85 % of the decided four-player matches. Do people see anything like that? Does a four-player match in Grottan end, and how long does it take?

## 9. Reproducing the numbers

The replay reproduces `build/soak/matcher.jsonl` row for row (section 1). To check a single match, run it with `SoakProbe4` or `Trace4` and the match number as the seed. Both follow `SoakTest`'s schedule: level `n % 3`, rules `(n / 3) % 2`, players `2 + (n / 6) % 3`.

## 10. Programs and data

All in the scratchpad, outside the repository. It may be emptied on restart: `/private/tmp/claude-501/-Users-fredrikblomstedt-development-fysix-26-fysix2/dca4489f-94b4-450b-a9ef-9bc27250693b/scratchpad/tele-w4/`.

- **Sources and classes.**
  - `git archive` of `ae2b62c` in `src/`, compiled to `classes/`;
  - the scratch copy with the recoil and push switches in `varsrc/` and `classes-var/`;
  - `58efdfd` in `b58/`;
  - the variant data files in `assets-nowave/`, `assets-nojet/` and `assets-none/`.
- **Probes.** `SoakProbe4.java`, `SoakProbe5.java` (with `Bomber`), `Trace4.java` and `PassiveProbe4.java`. The scripts `run.sh` and `run5.sh` run them.
- **Data, one row per match, in `out/`:**
  - `cur`, `b58`, `alloff`, `nowave`, `nojet`, `noshrap`, `norecoil` and `nopush.jsonl`;
  - `g-norecoil`, `g-nopush`, `g-extra`, `bomb-duel` and `bomb-grottan.jsonl`;
  - `passive.txt`;
  - the traces `trace430*.txt` and `trace1432.txt`.
- **Analysis.** `an.py`, `chain.py`, `table.py` and `verify.py`; `verify.py` compares my replay with `matcher.jsonl`.
