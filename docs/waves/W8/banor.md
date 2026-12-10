# W8: level and mission review (the team levels, Belägringen, Samlaren for several players, atmospheres; W7 round 3's defects again)

Reviewed: commit `46a4392` (tip of `w8`), 2026-12-10, in a worktree of its own. Reviewer: the level and mission critic. The only thing I wrote in the repository is this report. The probes were two temporary test classes, one beside the team tests in `ai` and one beside the mission tests in `client-core`. I ran them with Gradle and then moved them out of the worktree, so `git status --short` shows only this file. Their sources and outputs are in the session's scratch folder and are not kept.

## Verdict

**The gate must not be passed as the team modes stand.** On all five team levels, a ship whose tank runs dry stays dry until another ship destroys it:
- the levels have `"fuel": "plenty"` and no pad;
- the rule that brings back a stranded ship belongs to the race and the Waves only.

In ten-minute matches, the game's own bots ran dry after 2½ to 4 minutes in Samlarkamp and Erövra flaggan, and sat still for up to 7 minutes. On Månkarusellen in Samlarkamp, all four ran dry and none was ever destroyed. This is the stranded-ship obstacle of W5 (H2) and W6 (H1) again: **H1**.

Belägringen and Samlaren ended in every flight I made: I found no lock. But both are weaker than they say:
- **Samlaren for several players** (D1). The mission keeps one shared counter of crystals "on board" for all players. So an empty player's crash loses the mission for everyone. And once a teammate enters the base, the loss rule is off: a loaded ship that the giant takes brings its crystals home when it comes back. I won that way.
- **Belägringen**:
  - It is won with three stars without shooting the turret or the engine, which are two of its four required goals (D2).
  - Its text after the engine sends the player to the armoured face of the core (D3).
  - The planet named as its shelter is more than twice the turrets' reach from their path (D4).
- **Boll on Brunnarna** is almost goalless with the game's own bots, and the balance proof passes there on draws (D5).

W7's three defects:
- **D5 is closed.**
- **D4 is open**, as the W7 gate report says: it is watched, and the question is the customer's.
- **D6 is closed for the clock, with one exception.** But its fix ends tries that the engine could still win, and the board then says two opposite things within a second (D6 here).

| Grade | Count |
|---|---|
| Obstacle | 1 (H1) |
| Defect | 6 (D1–D6) |
| Note | 7 (N1–N7) |

## What was run, what was read, what only a person can judge

**Run, in the worktree:**

- **Existing tests:** `./gradlew :client-core:test` for `ShippedMissionsTest`, `TeamLevelsTest`, `ShippedLevelsTest`, `BelagringenTest`, `MissionTogetherTest`, `SamlarenTest`, `SlunganTest`, `SnalskjutsTest`, `BargningTest` and `ShippedMissionChaosTest`, and `:ai:test` for `TeamBotsTest`. All 51 tests in the 11 classes passed. Among them is the editor's check:
  - `LevelCheck.check` of every mission's level with its mission, saved back byte for byte (`ShippedMissionsTest`);
  - `LevelCheck.check` of each of the five team levels, and `Simulations.check` for every number of ships its modes allow (`TeamLevelsTest`).

  Both list nothing. `ShippedLevelsTest` checks that each description contains its role's word (FX_R01.08).
- **Not run:** `TeamBalanceTest` (610 s on a quiet machine; the load average here was 20–29) and the slow chaos run. For the balance I use `0081`'s table and my probe P1, which plays the same harness for 40 seeds.
- **Probes of my own** (recipes in the last section):
  - **P1:** Boll on its three levels, 480 bot matches, with the ball's state read every step.
  - **P2:** a ball lifted off a planet, 16 flights.
  - **P3:** ten-minute matches on every team level and mode, 30 matches.
  - **M1:** Belägringen, the script and six pilots of my own.
  - **M2:** Samlaren from the menu for one to four players, each seat with its own keys through the game's key mapper.
  - **M3:** Snålskjuts, the fixer's own try pilot at the 35 half-second burn times its test does not fly.
  - **M4:** Snålskjuts, a top-up in open space.
  - **A Python script on the files:** every object, body, wall and start point of the five team levels checked against its mirror twin, and the pulls, orbital speeds and escape speeds the findings quote.

**Read, not run:**
- The five team levels, `belagringen.json` (level and mission), `data/ships/enemy-carrier.json`, `kristallringen.json` and `samlaren.json`.
- The diff of every other shipped level since `ee4ac97`.
- `0081`, `0084`, `0086`, and `0077`'s third addendum.
- In `sim/internal`:
  - `TeamPlay` (what is lost, what is put back);
  - `Mission` (`inside`: the players as one in a zone; `collected`; `reached`; `fastIn`);
  - `World` 494–503 (the stranded rule);
  - `Abilities` (fuel, the afterburner);
  - `Bodies.pull` and the header of `Tethers`.
- `GameMatch.timed` and `DuelSetup`'s lengths and defaults; the `Siege` pilot; `data/editor/defaults.json`.

**The task said older levels now name team modes. None does.** Only the five new levels name `battle`, `flag`, `collect`, `ball` or `hold`. The eleven mission levels were re-saved in format 8, and nothing else in them changed, with one exception: Kristallringen got three more start points. The other changes are the start points' team (-1), the empty new lists and `atmosphere: null`. The duel, race and Waves levels are untouched.

**Not done:**
- I rendered no image and looked at none, so I have no picture of Brunnarna's shape and none of the team colours.
- I flew no pilot of my own in Erövra flaggan or Håll zonen; bots only.
- I did not fly a loaded bomber or defender onto Vågskålen's planet (computed only).
- I did not fly a ship hiding from the fighters behind Belägringen's planet.
- I did not fly Belägringen for several players: its level has one start point.

**Only a person can judge:**
- whether the team modes are fun;
- whether a person burns a tank in a match as the bots do (H1 rests on bots and on the tank's size);
- whether a person drags a ball off a planet;
- whether two to four people fly Samlaren as the scripts do;
- whether "babord", "akter" and "ovanifrån" are understood;
- whether the mother ship and its parts read on screen;
- sound.

Every remark below about what a person would do is an estimate, and is marked as one.

## A row per level and mission

| Level / mission | Role (field) | Is the role real? | Mirrored / fair | Bots | Stuck | Findings |
|---|---|---|---|---|---|---|
| Dubbelstjärnan | sling | Partly. The straight way between the bases feels at most 5.5 e/s². The ball in the middle falls toward a planet (0.55 e/s² at 50 e, 4.3 at 300 e) and settles there | Exact half turn, every object; start points mirrored slot by slot | Boll: a goal in 47 of 80 matches (balance test's bots), 44 of 80 (the game's kit) | Dry ships (H1). A ball on a planet cannot be lifted straight out (N2) | H1, N2, N5 |
| Månkarusellen | obstacle | For Håll zonen, yes: the zone goes round at 85 e/s, with 3–13 e/s² of pull in it. For Samlarkamp, no: six of ten crystals lie in no pull at all (N3) | Exact | Samlarkamp: all four dry by 212 s, none ever destroyed. Håll zonen: 6 points in 10 minutes | Dry ships (H1) | H1, N3 |
| Brunnarna | obstacle | Yes: 20 e/s² everywhere. A loaded carrier still climbs (at least 96 e/s² with three crystals, 38 with the ball) | Exact left to right | Boll: a goal in 25 of 80 (balance bots), **8 of 80 (the game's kit)** | Dry ships fall to the floor (H1) | H1, D5, N5 |
| Vågskålen | sling (the description says obstacle and resource) | Yes: the planet lies on the straight way, and the zone at 420–620 e pulls 19–42 e/s² | Exact | Every mode scores | Dry ships (H1). The planet's surface traps a loaded bomber or defender (computed, N4) | H1, N4 |
| Fyrklövern | shelter | Cover in Strid; slings optional. The saddle pulls at most 2.9 e/s² in the zone | Exact, 16 start points | Boll: a goal in 53 of 80 and 38 of 80 | Dry ships (H1). Ball on a planet (N2) | H1, N2, N5 |
| Belägringen | shelter | **No, for the turrets** (D4) | One start point | Script: won at 94.7 s, three stars | None | D2, D3, D4, N6 |
| Samlaren, 2–4 players | resource | As in W7 | Star limits for fuel and damage scale with the players | Won with three stars by one to four scripted pilots | An idle ship falls into the giant in 13.6 s | D1, N7 |

## Each level and mission

**Dubbelstjärnan** (Strid, Erövra flaggan, Boll):
- **Mirroring.** Every object, body and start point has its twin under a half turn round (2 500, 1 500). Team 1's start points follow team 0's slot by slot, with headings 0 and 180.
- **The role.** The bases, flags and start points lie outside both planets' 1 300 e range, or at most 2.9 e/s² inside it. The straight line between the bases passes 650 e from each planet's middle, at 5.5 e/s². So the sling is a choice, not a need: whether it pays is for a person (N5).
- **The ball** lies where the pulls cancel. It drifts off slowly, and in 32–38 of 80 matches it came to rest on a planet for 3 s or more. With the ball, a fighter manages 41 e/s². The ball's pull at the surface is 68 e/s². So no ship lifts it straight out on its engine alone, but dragged sideways it comes off (P2, N2).
- **The balance.** `0081`'s shares are 50.6 / 50.1 / 50.1 %. Erövra flaggan never reached three points in two minutes (0 of 400).
- **H1** applies: in a ten-minute Erövra flaggan match, three of four bots ran dry.

**Månkarusellen** (Strid, Håll zonen, Samlarkamp):
- **Mirroring:** exact. The moons go round in the same sense, which a half turn keeps.
- **The zones** ring each moon from 110 to 280 e. Their nearest approach to the planet's surface is 450 e, so no zone sweeps through a body.
- **The role is honest for Håll zonen.** A ship must keep pace with a moon going round at 85 e/s, and the pull in the ring (planet and moon together) is 3–13 e/s². That is a moving target more than a pull: 2–8 % of a fighter's engine. The bots hardly manage it: 6 points in ten minutes in P3, and draws in 232 of 400 matches in `0081`.
- **For Samlarkamp the description is wrong** ("kristallerna ligger där planeten drar"):
  - kristall 1–4, 7 and 8 lie beyond every range;
  - kristall 5 and 6 feel 1.3 e/s², and 9 and 10 feel 3.0;
  - the two bases of every team lie in no pull.

  Every match of `0081` ended at the limit, and in P3 all four bots ran dry by 212 s with none ever destroyed (H1, N3).

**Brunnarna** (Erövra flaggan, Samlarkamp, Boll):
- **Mirroring:** exact, left to right, including the two slabs.
- **The role is real.** 20 e/s² pulls everywhere. A fighter with three crystals manages 113–116 e/s², the slowest class loaded about 96, and with the ball any class manages 38–58. So a load is heavy but nothing is stuck.
- **The description says more than the file** (N5). "Två brunnar" and "lagens baser högt uppe vid väggarna": the file holds two slabs hanging at y 1 500–1 600, and the team bases sit at y 900 of 2 400, lower than half the start points (1 250). I did not look at a picture.
- **Boll here is almost goalless with bots (D5).** The ball lay on the floor for 67 % of the time with the balance test's bots and 29 % with the game's kit. With the kit, only 8 of 80 two-minute matches had a goal.
- **A dry ship falls to the floor and stays** (H1).

**Vågskålen** (Erövra flaggan, Håll zonen, Samlarkamp):
- **Mirroring:** exact.
- **The role is real.** The planet (110 e/s² at its surface, escape speed 220 e/s) stands on the straight way between the flags. The zone, 420–620 e from its middle, pulls 42–19 e/s², and a ship holds it at 110–133 e/s of orbit, so a ship that stands still falls, as the description says.
- **The neutral bases** for Samlarkamp lie 990 e above the surface, at 4.8 e/s².
- **The role field says `sling`; the description says "både hinder och resurs".** It contains "slunga", so the test passes, but a reader is told two other roles (N4).
- **The planet's surface traps a heavy loaded ship** (computed, N4).
- **H1** applies in Erövra flaggan and Samlarkamp.

**Fyrklövern** (Strid, Boll, Håll zonen):
- **Mirroring:** exact, with sixteen start points.
- **The planets stand between the goals and the saddle.** They are cover against fire in Strid. Whether that matters is for a person.
- **The saddle:** the ball and the zone (260 e) lie where four pulls cancel. The pull there grows from 0.3 e/s² at 50 e to 2.9 at the zone's edge. "Knuffas ut av minsta stöt" overstates it: a ship holds the zone with a touch of the engine (N5).
- **The ball** came to rest on a planet in 30–42 of 80 matches, as on Dubbelstjärnan (N2).
- **The balance.** Strid's 54.0 % is the largest deviation in `0081`, within its ±5.

**Belägringen** (mission, opened by Tjuven):
- **The level.**
  - The mother ship Härskaren runs along y = 2 000 from x 800, at 25 e/s at most. It enters the station at x 4 600, about 152 s after the start if untouched (computed).
  - The planet Skyddet's surface lies 1 080 e north of the path. No part of the ship comes near a body, so it cannot be stuck on one.
  - The start point is 700 e north of the path.
  - The fuel does not run out.
- **The mission ends in every flight I made** (M1): won, lost on lives, or lost at the station by rule. I found no lock:
  - the core is always reachable from astern once the engine is gone, and from the side once a hull section is gone;
  - the hangar's goal is optional, and its four drones run out;
  - with no keys at all, three lives were lost and the mission ended at 87.2 s. I assume the launched fighters did it: the turrets were out of reach.
- **It cannot be won without the generator first.** The core took nothing in any plan until the generator went: the script's test, and my plans A–E.
- **But two of the four required goals are done by the core's loss** (D2). Its text after the engine is wrong (D3). Its gravity role is hollow for the turrets (D4).
- **The texts:**
  - its board texts are 26–104 characters;
  - the briefing is about 650 characters, as long as Samlaren's;
  - "babord", "akter" and "ovanifrån" (true only while it heads east) are for a person to judge (N6).
- **FX_R07.13:** the parts are anchored to the ship; nothing the mission needs can leave the field.

**Samlaren for two to four players** (Kristallringen's four start points):
- **Winnable:** one to four scripted pilots, each flying with its own keys, won at 38.7–38.8 s with three stars. Fuel together was 8.0, 15.7, 23.4 and 30.4 against limits of 12, 24, 36 and 48, with no damage. The scaled limits held them to the one-player star.
- **Not fair.** Its events were written for one ship, and their shared counter `ombord` makes a teammate's crash or homecoming decide for the others (D1).
- **An idle ship falls into the giant in 13.6 s.** Three of the four start points lie in 10.6–11.0 e/s² of the giant's pull; the fourth, (1 300, 3 500), in 1.4. With the shipped settings, players 3 and 4 fly gamepads. A seat that has not yet moved its pad is swallowed twice in 30 s, and the second time it ends the mission for all (D1).

**Atmospheres:** no shipped level gives a body air. All 29 level files have `atmosphere: null` or are of a format before 8. Samlaren's "atmosfären" is the damage zone of W7, unchanged. The editor's default moon carries the default shell, but a body placed in the editor is made from the default planet, which has none (`EditorDefaults` 81–99, read). Nothing shipped is trapped or helped by air.

## W7 round 3's defects, again

| Defect | State | Evidence |
|---|---|---|
| **D4** Bärgning: capsules rammed home | **Open, watched** (W7 gate, open point 2; `0077` question 20) | `BargningTest.capsulesRammedHomeUnhurtWinInTheStarsOrderTheFormatCannotTellThemFromTowedOnes` passed on this commit. It asserts the outcomes, so the ram still wins with three stars. Bärgning's files did not change in W8 |
| **D5** Slungan: the moon's text restarted at each landing | **Closed** | `på månen` now does not repeat (`slungan.json`). `SlunganTest.aPilotWhoTapsTheEngineOnTheMoonSeesTheMoonsTextTypedOutWholeOnTheBoard` passed. The remainder that `0077` names (`tips` at 70 s replaces it) stands |
| **D6** Snålskjuts: a missed sling ran silently to the clock | **Closed but for one burn time (N1)**; the fix adds **D6** below | M3 and M4 |

**M3, the half seconds.** The fixer's test flies burns from 8, 9 … 40 s. I flew 7.5, 8.5 … 41.5 s with the same pilot, called by reflection, and the same judge (`ended`). Of the 35 tries:
- **14 won** (burns from 16.5 to 29.5 s).
- **17 were told `sakta`** and ended 6 s later, at 30.1–54.8 s.
- **2 were told `tillbaka`** and ended at 59.8 and 60.5 s.
- **1 struck the giant.**
- **1 ran to the clock** (N1).

`runt` was never told below 450.

## Findings

### Obstacle

**H1. In the team modes a ship whose tank runs dry is out of the match until another ship destroys it.**
- **What:**
  - All five team levels give a full tank and no way to fill it: `"fuel": "plenty"` and `"pads": []` (`dubbelstjarnan.json` 95/105, `mankarusellen.json` 122/132, `brunnarna.json` 121/131, `vagskalen.json` 82/92, `fyrklovern.json` 169/179).
  - The game plays a team match under the chosen rule set with fuel burnt (`GameMatch.timed`). Both Modern and Klassisk burn fuel.
  - A dry ship that is not destroyed is brought back only in the race and the Waves (`World.java` 500: `race.stillDry(i, dry) || enemyWaves.stillDry(i, dry)`).
  - A fighter's tank is 100 s of full thrust. The setup offers 2, 3, 5 and 10 minutes.
- **Measured (P3):** ten-minute matches, two against two, medium bots flying the game's kit (the fighter with its afterburner, `Bots.duel` with the weapons list), seeds 1 and 2. Per ship:

  | Level, mode | Ships destroyed | First dry | Dry in all | Dry and still (< 5 e/s) |
  |---|---|---|---|---|
  | Månkarusellen, Samlarkamp | 0 of 4, both seeds | 203–212 s, every ship | 388–397 s | 109–298 s |
  | Brunnarna, Samlarkamp | 0–2 deaths per ship | 149–295 s, every ship | 121–451 s | 66–410 s |
  | Vågskålen, Samlarkamp | 0–4 deaths per ship | 171–349 s, every ship | 52–421 s | 0–399 s |
  | Vågskålen, Erövra flaggan | | 135–488 s | up to 430 s | up to 324 s |
  | Dubbelstjärnan, Erövra flaggan, seed 2 | | 3 of 4 ships, from 145 s | 52, 257, 455 s | 49, 213, 432 s |
  | Brunnarna, Erövra flaggan | | | up to 233 s | up to 199 s |
  | Brunnarna and Fyrklövern, Boll, seed 2 | | the longest one ship each | 256 and 268 s | 212 and 265 s |
  | Strid (three levels) | ships die often and come back full | | at most 35 s | |
  | Håll zonen | | none dry | | |

  The setup's default is three minutes and first to three. In P3 (no limit) a ship on Dubbelstjärnan in Erövra flaggan ran dry at 118 s, inside those three minutes, and that mode rarely reaches three points (`0081`: 0 of 400 on two of its levels).
- **Why it matters:**
  - A seat sits dead for minutes. In Samlarkamp, where nobody need die, the whole match goes dead.
  - On Brunnarna a dry ship falls to the floor and stays.
  - This is the family W5 (H2, the race) and W6 (H1, the Waves) judged Obstacles, closed there by the stranded rule that the team modes lack.
  - The bots' fuel use is not a person's, but the tank is the same 100 s.
- **Proposal, data first:** give the five team levels `"fuel": "unlimited"`, or a pad in each base. Otherwise, let the stranded rule bring a dry ship back in the team modes too, and decide what "still" means away from a body.

### Defects

**D1. Samlaren for several players: one shared counter "on board" decides for every player.**
- **What:** the three events below share the counter `ombord`. A zone trigger of "the player" sees the players as one: "enter" fires when the first player comes into a zone that held none (`Mission.inside`, `0086`). A pickup held by a destroyed player stays held, and is brought home when that player comes back at its start point, which lies in the base (`Mission.collected`).

  | Event | Line | Trigger and condition | Action |
  |---|---|---|---|
  | `hemma` | 202 | any player enters `basen` | `ombord` set to 0 |
  | `slukad` | 225 | a player is destroyed, `ombord` = 0 | text: "det var tomt" |
  | `lasten förlorad` | 254 | a player is destroyed, `ombord` > 0 | mission lost |
- **Flown from the menu (M2):**
  - **S1, an empty player's crash loses the mission.** Player 2 held no keys at first. It fell into the giant from its start point at 13.6 s and came back in the base at 15.6 s. That entry set `ombord` to 0 while player 1 held a crystal. Then it was flown into the giant, carrying nothing. It was lost at 22.1 s while player 1 held four: **the mission was lost.**
  - **S3, a teammate who stays in the base keeps the counter stale.** Player 2 held its ship still in the base. Player 1 brought three crystals home (24.5 s, goal 3/6), but `ombord` stayed 3, because nobody "entered". Player 1 was then lost empty at 36.4 s: **the mission was lost.** The same flight alone reset `ombord` at 24.5 s; the empty loss cost a life and the mission went on.
  - **S2, the giant brings a loaded ship's crystals home.** Player 1 took six crystals by 24.9 s. Player 2 stepped out of the base and back in, which set `ombord` from 6 to 0 at 25.6 s. Player 1 then flew into the giant with all six, was lost at 28.2 s, and came back in the base at 30.2 s. **The goal counted six home and the mission was won**, with one star for the dive's damage. By the events this is told `slukad` ("det var tomt"); I read that, I did not see it on the board.
  - **S4, players 3 and 4 as the shipped settings give them, on gamepads my keys cannot press.** Player 3 fell into the giant at 13.6 s and again at 29.2 s, while the others carried: **lost at 29.2 s.** With four players, player 4 fell at 24.0 s: **lost at 24.0 s.**
  - **S4 with every seat flown, players 3 and 4 put on the keyboard in the probe:** won at 38.7 s with three stars.
- **Why it matters:**
  - Samlaren is the only mission the game offers to more than one player, and FX_R09.12 is set done on it.
  - Played together, its rule ends the mission for an empty teammate's crash: the first crash of a beginner, or a pad not yet touched.
  - A teammate's homecoming (or respawn) switches off the rule against a loaded ship lost, and that reopens W7's B2 (the giant brings the load home).
  - The briefing ("ett tomt skepp kostar bara ett liv") and `slukad` say the opposite of what happens.
  - It is not a lock: each case ends. So it is a defect, but it should be fixed before the customer's four-player check.
- **Proposal:** what is right is a rule, not data. A destroyed player's held pickups could go back to the field instead of staying held, which closes B2 by rule and needs no `ombord` at all. Or Samlaren takes one player until the format can count per player (`0086` question 1). Either way, move the start points out of the giant's pull, or say in the briefing that a ship left alone falls.

**D2. Belägringen is won with three stars without its turret and engine goals.**
- **What:** when the core goes, every part left breaks up and is told as destroyed (`0084`). The Destroy goals `tornet` (`belagringen.json` 58) and `motorn` (80) are then done in the same step.
- **Flown (M1), my pilot keeping out of every turret's reach and fighting the drones as `Siege` does:**

  | Plan | Result | Stars | Damage | Note |
  |---|---|---|---|---|
  | **B:** hangar, bow, generator, then the hull section `babord3` and the core from port | **Won at 81.8 s** | **3** | 15 | Faster than the script; turret and engine never shot, both goals ticked |
  | **A:** hangar, bow, generator, then the engine and the core from astern | Won at 107.3 s | 1 | 239 | Turret never shot |
  | The script | Won at 94.7 s | 3 | 29 | |

  In B the texts `torn` ("Motorn sitter i aktern: skjut den bakifrån") and `motor` were told at the moment of the win.
- **Why it matters:**
  - The briefing asks for "sköldgeneratorn, aktertornet …, motorn innan Härskaren når stationen, och sist kärnan". The goal list shows four required goals, but two of them can be left for the core to tick.
  - What FX_R12.08 shows here, the ship stopping when its engine goes, is never seen on the fastest way.
  - The point of the mission, generator before core, holds: the core took nothing before the generator went in any plan.
- **Proposal:** decide which is meant:
  - make `tornet` and `motorn` optional, and the order a recommendation in the briefing; or
  - a rule (customer's question) that parts broken by the core's loss do not count as destroyed for the player.

**D3. Belägringen's text after the engine sends the player to the armoured face of the core.**
- **What:** `motor` (`belagringen.json` 27) says "Kärnan ligger öppen bakom generatorn: skjut den framifrån". Between the generator (102, 0) and the core (15, 0) lies the armour `pansar` (62, 0) with a hull of 500, and the hull sections cover the rest from ahead. From astern the gap where the engine was is open.
- **Flown (M1):**
  - Following the texts (plan C), the core went 58.4 s after the engine (87.0 → 145.4 s), after `babord1`, `pansar` and `styrbord1`. The mission was won at 145.4 s with one star and 178 damage.
  - From astern (the script), the core went 7.7 s after the engine: won at 94.7 s with three stars.
- **Why it matters:** the last step's only advice is the slowest way, by about 50 s and two stars. The script's own comment says the same thing ("the core from ahead"), while its code fires from astern.
- **Proposal:** "Kärnan ligger öppen bakifrån, i luckan där motorn satt: skjut den därifrån."

**D4. Belägringen's planet shelters from no turret.**
- **What:**
  - The level's role is `shelter` (`belagringen.json` 38). Its description (32) and the briefing say "ett torn skjuter inte genom en kropp" and "inget torn skjuter genom den".
  - The spreaders reach 450 e (450 e/s for 1 s).
  - The turrets ride at y ≤ 2 092. Skyddet's surface is at y 3 080, 988 e away.
  - So no ship within a turret's reach ever has the planet between itself and that turret.
- **The rest of the role:**
  - The planet can stand between a ship and the drones, whose cannon reaches 1 800 e. I did not fly that.
  - The mother ship's own pull is 6 e/s² at 180 e and nothing beyond 700 e from its middle. A stand 700 e from a part feels a fraction of one e/s² at most (computed).
  - No plan of mine, and not the script, ever went near the planet.
- **Why it matters:** FX_R01.08 asks for a role that is real. As W7's B4 (Budet) found, a stated role nobody needs is a defect.
- **Proposal:** words ("ett skydd mot jaktskeppen"), or a path that takes the turrets within reach of the planet. That needs `LevelRules`' check of a body's nearness.

**D5. Boll on Brunnarna is almost goalless with the game's bots, and the balance proof passes there on draws.**
- **What:**
  - `0081`'s table has Brunnarna Boll at 41 won, 54 won and 305 draws of 400: points in 97 matches, a share of 48.4 %.
  - In P1, the balance test's bots (fighter, no ability, cannon-only `Bots.duel`) scored in 25 of 80 matches. The ball lay on the floor for 67 % of the time.
  - The game's own free places fly the fighter with its afterburner and the duel bot with all its kit. They scored in **8 of 80** matches (10 goals), with the ball on the floor 29 % of the time.
  - The physics allows it: with the ball, a fighter manages 41 e/s² against 20.
  - On Dubbelstjärnan and Fyrklövern the kit's bots also scored less: 44 against 47, and 38 against 53, of 80.
- **Why it matters:**
  - The plan's proof (50 ± 5 %) passes for a level and mode where nine matches in ten end 0–0 against the bots the player meets. This is the weakness a later audit named.
  - FX_R09.17's third level for Boll then works only between people.
- **Proposal:**
  - Count a share only over matches with points, or ask for points in most matches of each level and mode, not of all together.
  - Measure with the bot the game fields (`0081`'s addendum says it does not).
  - Teach the bot to lift the ball, or ease Brunnarna's ball (a lower home or goals, less pull).

**D6. Snålskjuts: `sakta` ends tries the engine could still win, and `runt` then contradicts it.**
- **What:** `sakta` (`snalskjuts.json` 26–27) says "Här ute ger motorn inte mer än 450, och fyrleden kräver minst det. Försöket är över." The soft cap does let the engine bring a ship to exactly 450 in open space. The goal counts 450 (`Mission.reached` refuses only a speed under the minimum), and the speed trigger at 450 fires at 450.00 (`fastIn`, ≥).
- **Flown (M4):** the fixer's try pilot, burning from 14.5–15.5 or 34.0–35.5 s and keeping back 0.1 or 0.3 of the allowance, then burning the rest along the flight once out of the pull.
  - Eleven of the twelve tries came out at 401–449.8 e/s and were told `sakta` at once.
  - Nine of those eleven then reached **450.00 e/s** in open space, within the allowance (2.483 of 2.5 burnt). They were told **`runt` 0.1–0.6 s after `sakta`** ("Ute ur Jättens drag i minst 450! … går banan mot fyrleden räcker den").
  - All eleven ended lost 6 s after `sakta`.
  - I did not fly whether their paths led into the lane: the rule ended them. The burns from 15.0–15.5 s are within 1.5 s of the burn from 16.5 s, which won.
- **Why it matters:**
  - The fix ends a try that the physics has not lost, which is the case `0077` marked "Not flown".
  - A player who fiddles with the last of the allowance reads "over", then "enough", then loses. By my estimate, that is a likely thing for a person to do with fuel left.
- **Proposal:** let reaching 450 in open space clear `över` and stop the timer `slut`, if the format can stop a timer. Otherwise, say in `sakta` "gasa nu om du har kvar: här ute når motorn 450", and judge only once the allowance is spent.

### Notes

- **N1. Snålskjuts: one burn time still waits for the clock.**
  - The burn from 30.5 s: `runt` at 38.9 s, `tillbaka` only at 84.7 s, lost on the clock at 90.0 s. At the end the ship was 3 174 e from the giant at 489 e/s, with 2.40 burnt.
  - It waited 46 s with nothing said. The neighbours: 30.25 s won at 85.9 s; 30.75 s was told `tillbaka` at 56.5 s.
  - This is the wide loop `0077` says the rule does not catch. It is narrow (1 of 35).
- **N2. A ball on a planet** (Dubbelstjärnan, Fyrklövern).
  - **Straight out, no ship lifts it on its engine.** The ball's weight at the surface is 40 × 68 = 2 730. The fighter's force is 2 200, and the ship's own weight comes on top. In P2, engine alone, straight out, it rose at most 5 e in 20 s.
  - **Dragged sideways, it comes off.** Tilted 30–80° from straight out, it was 19–77 e up at 5 s and 699–1 054 e at 10 s. With the afterburner straight out, it was 536–547 e up at 5 s.
  - **The bots** left a ball resting on a planet 7.5–12.4 % of the match time. In 24 of 38 and 21 of 32 cases (Dubbelstjärnan), and 21 of 30 and 33 of 42 (Fyrklövern), it later came off. It was still on a planet at the end of 5–14 of 80 matches.
  - Not a lock. Whether a person finds the sideways pull is for the playtest.
- **N3. Månkarusellen.**
  - "Kristallerna ligger där planeten drar" is true of four of ten crystals, at 1.3–3.0 e/s². Six lie in no pull, and so do both bases. Samlarkamp here is gravity-free.
  - The moon zones' pull is 3–13 e/s²: what makes them hard is keeping pace at 85 e/s, not gravity.
  - The bots scored 6 points of Håll zonen in ten minutes (P3), and drew 58 % of `0081`'s matches.
- **N4. Vågskålen.**
  - **The role words:** the role field is `sling`, while the description states "både hinder och resurs".
  - **Computed, not flown: the planet traps a heavy loaded ship.** Vikten pulls 110 e/s² at its surface, more than these loaded classes manage:

    | Class, load | Manages (e/s²) |
    |---|---|
    | Bomber, three crystals | 96–99 |
    | Bomber, a flag | 103–107 |
    | Defender, three crystals | 103–107 |
    | Defender, a flag | 108–112 |

    One that touches down there leaves only by the afterburner, the jump, or a slide round the surface. With the brake or the shield pulse it may be stuck until shot. The bots fly the fighter (113–126 loaded).
- **N5. Descriptions that say more than the files.**
  - **Brunnarna:** "brunnar" and bases "högt uppe vid väggarna", where the file has two slabs and bases at 37 % of the height.
  - **Dubbelstjärnan:** "tar fart runt en planet", but the straight way between the bases feels at most 5.5 e/s².
  - **Fyrklövern:** "knuffas ut av minsta stöt", for a pull of 0.3–2.9 e/s² in the saddle's zone.

  A person should look at the levels before the descriptions are kept.
- **N6. Belägringen's words for a beginner.**
  - The goal names "aktertornet på babordssidan". The `sköld` text says to shoot it "ovanifrån", which is true only while the ship heads east (it does on this path).
  - Whether a beginner knows port from starboard, and can tell that turret from the other three on screen, only a person can say.
  - The `torn` and `motor` texts can come at the win itself (D2).
- **N7. Samlaren's texts count the team.** `fullt` ("Sex kristaller ombord") fires when the players together have taken six, which may be three in each of two ships (read from the event `fullt`, trigger: the counter `kristaller` reaches 6).

## Probe recipes

All on the shipped data at `46a4392`. A frame of the missions is two steps; the team probes step the simulation directly, as `TeamMatches.play` does.

| Probe | Where | Rule | Result |
|---|---|---|---|
| P1 | Boll on Dubbelstjärnan, Fyrklövern, Brunnarna | `TeamMatches.play`'s harness: seeds 1–40, teams 0011 and 1100, 120 s, first to 3, a second of random controls first. (a) fighter, `Ability.NONE`, `BotWorlds.bot("medium")`; (b) fighter with `AFTERBURNER`, `Bots.duel(…, BotWorlds.weapons(), …)`. Ball "at rest on a body": its surface within 3 e of a body's, below 15 e/s, for 3 s; "left it": later more than 40 e above every body. Floor: within 3 e of y 0 | D5, N2 |
| P2 | Dubbelstjärnan (`västra`), Fyrklövern (`nordväst`) | The level copied in memory with the ball's home 1 e above the planet's top and start point 0 above it at 70 e; 1 v 1. Tether pressed in step 1; from step 30 the engine held, nose outward from the planet's middle tilted 0/30/60/80°; afterburner pressed every other step or not. 20 s | N2 |
| P3 | Every team level and mode | 600 s, no limit, seeds 1 and 2, teams 0011, the kit's bots (as P1 b) from the first step. Per ship: deaths, time with fuel 0 while in play, and of it below 5 e/s | H1 |
| M1 | Belägringen | `MissionRun.Match`; the script, and a pilot copied from `Siege` (stand 700 e, lead by the ship's motion, out of 520 e of every standing turret, drones fought by the hard duel bot) with a plan of parts and sides (degrees from the nose): A hangar −100, bow 0, generator 0, engine 180, core 180; B the same to the generator, then `babord3` 90, core 90; C hangar, bow, generator, `aktertorn-babord` 120, engine 180, core 0; D as C with the core at 180; E as D without the hangar; F no keys | D2, D3 |
| M2 | Samlaren | From the menu, every other mission won in the profile, the row "Antal spelare" set, each seat a person with its own keys through `InputMapper`. Settings as shipped, or (S4 three and four) with players 3 and 4 given keyboard keys. S1: player 1 the script, player 2 no keys until a crystal is taken, then `flyTo` the giant's middle. S2: player 1 the script; once three are taken, player 2 flies to (700, 3 500) and back into the base, then player 1 flies into the giant, then the script. S3: player 1 the script to three crystals, home the script's own way, then once into the giant; player 2 held still at (1 500, 3 700), or absent. S4: one to four seats, each the script | D1, N7 |
| M3 | Snålskjuts | `SnalskjutsTest.burnFrom(t, false)` and `ended` by reflection, t = 7.5 … 41.5 s by 1, and 30.0–31.0 by 0.25 | N1 |
| M4 | Snålskjuts | `burnFrom`'s pilot copied, the burn stopped 0.1 or 0.3 short of the allowance, then outside the giant's range the rest burnt along the flight until 450 or the allowance less 0.03; t = 14.5, 15.0, 15.5, 34.0, 34.5, 35.5 s | D6 |
