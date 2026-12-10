# 0094 The levels review's fixes at the W8 gate

**Status:** in force. 2026-12-10, wave W8, the gate's fix round. Answers the second round of the gate's level and mission review (`gate8/reports/banor-runda-2.md`, reviewed at `cf3bc71`): its two defects, B1 (Belägringen) and B2 (the team setup's limit of points). Adds to `0091` (Belägringen's order of parts) and `0081` (the team modes' setup). No `api` package and no file format changes: one mission file (`assets/missions/belagringen.json`, mission format 1 as before) and the setup's table of limits (`client-core`, `DuelSetup`). The values of B2 are the builder's choice, open to the customer (below). Written in English at the customer's request; the game's texts stay Swedish.

## Context

`0091` made Belägringen's order binding: the core blown up while the aft turret or the engine still stands ends the mission lost (`kärnan för tidigt`, with the counter `utslagna`), and it rewrote the text told when the engine goes (`motor`) to send the player to the core from astern. The reviewer read that the event telling `motor` had no condition, so the same text came when the engine went **before** the turret, and following it loses the mission (B1).

`0092` made the bots hold zones and carry crystals. At the setup's one default for every team mode, first to 3 points, Håll zonen (a point a second a team holds a zone alone) and Samlarkamp (a point a crystal brought home) are then over within seconds of the first arrival: on Månkarusellen in 10–24 s (B2).

## Decisions

### B1 Belägringen: the texts follow what is knocked out

**What was wrong.** `motorn tyst` (trigger: the goal `motorn` done) told `motor` ("Kärnan ligger öppen bakifrån … skjut den därifrån") whatever stood. A player who stops Härskaren first, as the goal "Slå ut motorn innan Härskaren når stationen" invites, was sent to the core while the turret stood, and the core then lost the mission as `för tidigt`. `tornet tyst` likewise told `torn` ("Motorn sitter i aktern: skjut den …") when the engine was already gone.

**The order in a step, checked by reading `sim.internal.Mission.step`.** The world's destructions are noted, then the goals are judged (`judgeGoals`; a settled goal queues a signal), then each event whose trigger came in the step is fired in file order (`tornet utslaget` and `motorn utslagen` raise `utslagna` here), and last the queued signals are followed (`follow`), which fires the events triggered by a goal. So an event on the goal `motorn` done sees the counter already raised by the engine's own destruction in the same step: 1 if the turret stands, 2 if it is gone. The mission format's counter condition is enough; no rule changed.

**The data (`missions/belagringen.json`).** Each of the two events is split by the counter:

| Event | Trigger | Condition | Text |
|---|---|---|---|
| `tornet tyst` | goal `tornet` done | `utslagna` < 2 | `torn`, unchanged: to the engine |
| `tornet sist` (new) | goal `tornet` done | `utslagna` ≥ 2 | `torn sist` (new): "Tornet är tyst, och motorn är redan utslagen. Kärnan ligger öppen bakifrån, i luckan där motorn satt: skjut den därifrån." |
| `motorn tyst` | goal `motorn` done | `utslagna` ≥ 2 (new) | `motor`, unchanged: to the core |
| `motorn först` (new) | goal `motorn` done | `utslagna` < 2 | `motor först` (new): "Motorn är utslagen. Slå ut aktertornet på babordssidan, ovanifrån, innan kärnan: går kärnan först är uppdraget förlorat." |

Both new texts are within the board's 125 characters (`ShippedMissionsTest`). The briefing, the goals, the loss rule and the summaries are unchanged.

**Tests** (`client-core`, `BelagringenTest`, both FX_R09.16, which stays `pågår`):

- **New:** `anEngineKnockedOutBeforeTheTurretSendsThePlayerToTheTurretNotTheCore`. A `Siege` pilot with its own plan flies hangar, bow and generator from ahead, then the engine from astern, the turret from 120°, and the core from astern. It asserts that the engine went first, that the text told in the engine's step names the turret and does not send the player to the core, that the text told in the turret's step names the core and "bakifrån" and not the engine, and that the mission is won. **Seen failing on the shipped file before the change:** "sent to the turret: Motorn är utslagen och Härskaren står still. Kärnan ligger öppen bakifrån … skjut den därifrån." After: won at 126.5 s (engine 99.5 s, turret 110.2 s, core 126.5 s; told `start`, `sköld`, `igen`, `motor först`, `torn sist`; one star, as the pilot lost a ship on the way).
- **Added to** `theTextAfterTheEngineSendsThePlayerToTheSideTheCoreIsOpenFrom` (the turret-first order): the text told in the turret's step is `torn` and in the engine's step `motor`, and nothing else.

**Faults planted** (each in the mission file, run, then restored):

| Fault | Caught by |
|---|---|
| F1: the two engine events' conditions swapped | both tests: the turret-first order told `motor först`, the engine-first order `motor` |
| F2: the two turret events' conditions swapped | the new test ("then to the core, from astern: Tornet är tyst. Motorn sitter i aktern …"); before the addition above the turret-first test did **not** catch it, so the addition was made and F2 run again: caught ("told when the turret went: expected [torn] but was [torn sist]") |

**The review's N6 is not fixed here.** A lost run still shows the turret and the engine goals ticked beside `för tidigt`. In the core's step those goals are settled done by `judgeGoals` before `kärnan för tidigt` fires, and `Mission.settle` never changes a settled goal; no event in the file can undo it. Fixing it needs a rule in `sim.internal.Mission`, which this fix of texts did not take on. It stays for the play test, as the review graded it.

**Not changed, seen while reading.** The counter is raised by the parts' `destroyed` triggers only; a part lost another way (caught in a body) would settle its goal without raising it, and the texts would then take the "still stands" branch. Belägringen's level has no body since `0091`, so this cannot happen on the shipped level. The texts also do not look at the shield generator: a player who takes the turret and the engine before the generator is sent to the core while it takes no damage. That loses nothing, but the text is then early; a counter for the generator would fix it in data if a person finds it matters.

### B2 Each team mode its own limits of points

**What was wrong.** `DuelSetup.GOALS = {0, 3, 5, 10}` with the default at index 1, one list for every team mode.

**Measured** (probe outside the repository: a temporary test class in `ai` beside `TeamMatches`, removed before the commit). The game's bots (`GameBots`: fighters with their kit, medium, the eight named personalities turning with the seed, teams alternating by place as the setup makes them), every team mode on each of its shipped levels, two against two and four against four, 8 seeds each played with the teams in both orders (16 matches a row), **180 s (the setup's default length) with no limit**, each team's score recorded step by step. No bot reads the limit (`ai/src/main` never names it), so the step at which any team first reaches N is exactly when a match with the limit N would have ended. Rows of the five modes (2v2 / 4v4):

| Mode | Level | Winner's points at 180 s, median | First to 3 ends at, median | Proposed default ends at, median (reached in) |
|---|---|---|---|---|
| Samlarkamp | Brunnarna | 28 / 36 | 24 / 16 s | first to 20: 125 / 93 s (16/16, 16/16) |
| Samlarkamp | Månkarusellen | 24 / 38 | 22 / 22 s | first to 20: 151 / 97 s (16/16, 16/16) |
| Samlarkamp | Vågskålen | 31 / 38 | 16 / 17 s | first to 20: 107 / 98 s (16/16, 16/16) |
| Håll zonen | Fyrklövern | 68 / 64 | 29 / 34 s | first to 60: 154 / 148 s (13/16, 9/16) |
| Håll zonen | Månkarusellen | 173 / 174 | 10 / 9 s | first to 60: 67 / 66 s (16/16, 16/16) |
| Håll zonen | Vågskålen | 10 / 5 | 33 / 84 s (9/16, 12/16) | first to 60: never; the most points decide at 180 s (6 and 1 of 16 drawn) |
| Strid | Dubbelstjärnan, Fyrklövern, Månkarusellen | 6–8 / 12–14 | 64–86 / 31–41 s | unchanged |
| Erövra flaggan | Brunnarna, Dubbelstjärnan, Vågskålen | 1–2 / 0–1 | reached in 6 of 48 / 0 of 48 | unchanged |
| Boll | Brunnarna, Dubbelstjärnan, Fyrklövern | 1 / 0 | reached in 4 of 48 / 1 of 48 | unchanged |

Samlarkamp brings home about 8–13 crystals a minute for the leading team; in Håll zonen a team holding its zone alone gets a point a second, so on a contested level (Fyrklövern) the leader has 64–68 in three minutes, on Vågskålen hardly anyone holds alone (5–10), and on Månkarusellen each team holds its own moon's zone apart from the other (`0092` D1) and both reach about 173.

**The values (the builder's choice, open to the customer):**

| Mode | Offered | Default | Why |
|---|---|---|---|
| Strid | most points, 3, 5, 10 | first to 3 | a kill a point: ended by play after about a minute (2v2) or 35 s (4v4) |
| Erövra flaggan | most points, 3, 5, 10 | first to 3 | kept as the task asked: three captures are rarely reached, so the time decides |
| Samlarkamp | most points, 10, 20, 30 | first to 20 | about two loads home a minute a team: 20 ends a three-minute match at 1.5–2.5 min on every level, never in its first minute; 30 is often not reached at 2v2 in three minutes (Brunnarna 3 of 16, Månkarusellen 0 of 16) |
| Boll | most points, 3, 5, 10 | first to 3 | kept as the task asked: goals are rare |
| Håll zonen | most points, 30, 60, 100 | first to 60 | a point a second: a minute held alone of the three. On Fyrklövern the stronger team ends it in the last minute or the time does; on Vågskålen the time decides; on Månkarusellen it ends at about 67 s (below) |

The default length (3 minutes) is unchanged. Each mode keeps its own choice of limit in the setup: a limit chosen in one mode does not change another's.

**Månkarusellen's Håll zonen is not solved by a limit.** Each team holds the zone nearest it and the two never meet (`0092` D1): with no limit both teams reach about 173 points and 12 of 16 matches (2v2) are drawn; with first to 60 the team that arrived first wins at about 67 s. Which limit and length, and whether bots should contest the other team's zone, is `0092`'s question 3 and stays the customer's.

**Where the values live.** In `DuelSetup`, next to `MINUTES` and `SERIES`, as the old `GOALS` was: a table of the limits each team mode offers (`GOALS`, one row per team mode in the menu's order) and each mode's default (`DEFAULT_GOAL`). No data file holds them without a format change. The rule set format (`RuleSet`) has no limit of points and is versioned; the tuning file (`TuningSet`, version 8) holds single numbers, and a list of offered choices per mode would be four keys per mode added to `TuningV7ToV8` and to the client's tuning check, for values that are the menu's choices, not the simulation's or the display's tuning. They join the other choices of the menu in code.

**The setup's text.** The row reads "först till {0} poäng" (`setup.firstToPoints`) and the display "{0} s kvar, först till {1}" (`hud.timeToPoints`). Both read right for each mode, since every mode counts its score in points: Samlarkamp's a point a crystal, Håll zonen's a point a second. No text changed.

**Recordings.** A team match's recording names its limit in its setup line (`DuelRecording.teamMode`: `hold/60/180`), and playback reads the limit from the line and does not check it against the setup's offered limits. So a recording made at the old default (`hold/3/180`, `collect/3/180`) still plays back at its own limit.

**Test** (`client-core`, `TeamGameTest`, FX_R16.04, which stays `pågår`): `eachTeamModeOffersLimitsOfPointsScaledToHowItScoresAndKeepsItsOwnChoice`. From the menu it goes to each team mode and reads the row "Mål" from its default round through every offered limit; it shows that a choice in Håll zonen is kept there and does not change Samlarkamp's; it starts Håll zonen at its default and finds the match's limit 60 and the recording's line `hold/60/180`, which plays back; and it plays the same recording with the line rewritten to the old `hold/3/`, which plays back to the same end (the match was left before any point, so the limit did not decide it). **Seen failing before the change:** "Samlarkamp, from its default: expected [först till 20 poäng, …] but was [först till 3 poäng, …]".

It is not marked FX_R09.10. That requirement asks for named rule sets with a standard per mode (lives, time, weapons, damage, gravity, fuel), which the rule set files' `standardFor` shows. A limit of points is not part of a rule set, so a test of the setup's per-mode limits shows no part of it.

**Faults planted** (in `DuelSetup`, run, then restored):

| Fault | Caught |
|---|---|
| P1: one choice of limit shared by all team modes (each mode's list, but the index of the first) | yes: "Samlarkamp, from its default: expected [först till 20 poäng, …] but was [först till 10 poäng, …]" |
| P2: Håll zonen's default at its lowest limit (30) | yes: "Håll zonen, from its default: expected [först till 60 poäng, …] but was [först till 30 poäng, …]" |

## Consequences

- **The soak and `TeamBalanceTest` still play every team mode at first to 3**, as the setup did (`SoakTest.TEAM_LIMIT`, and `TeamBalanceTest`'s 120 s at first to 3). Their Håll zonen and Samlarkamp rows now measure matches shorter than the setup's default. They were not changed here: the endurance run in progress uses the soak as it is, and `TeamBalanceTest` is the plan's proof of the team sides. Whether their limits should follow the setup is the lead's call.
- **Rendered images that may move** (not rendered here; for `bildgranskare`):
  - `game-collect.png` (Samlarkamp on Månkarusellen, 12 s in) and `game-hold.png` (Håll zonen on Vågskålen, 20 s in): the display's line "… s kvar, först till 3" now reads "först till 20" and "först till 60". The play is the same up to the picture: the limit enters no bot's decision and the state's sum, and at those seconds no team had reached 3 in the probe's matches on those levels (first point at about 19 s and 27 s), but the probe's matches are not the picture's.
  - `game-team-setup.png` and `game-team-results.png` (Strid): Strid's default is unchanged, so they should not move.
  - `editor-mother.png` (Belägringen in the editor, Härskaren chosen): the panel shows the mother ship, not the mission's events or texts, so it should not move; it would if the editor shows the mission's rows beside it.
- **`0081`'s setup sentence** ("most points, or first to 3, 5 or 10") now holds for Strid, Erövra flaggan and Boll only; Samlarkamp and Håll zonen offer their own, as above.

## Open, the customer's

1. **The limits and defaults of Samlarkamp and Håll zonen** (above) are the builder's choice from the probe. Whether Samlarkamp should rather default to the most points (FX_R09.01.07 says "flest kristaller hemburna"), and whether Strid at 4v4 (over in about 35 s at first to 3) should default higher.
2. **`0092`'s question 3** on Håll zonen on Månkarusellen: which limit and length, and whether bots should contest the other team's zone.

## What only a person can judge

- Whether a player who takes the engine first reads `motor först` in time and understands why the core must wait; and whether "ovanifrån" and "babordssidan" are understood (the review's N6 and its note on those words).
- Whether a lost Belägringen run with the turret and the engine ticked is understood (N6, unchanged).
- Whether first to 20 crystals and first to 60 seconds held make Samlarkamp and Håll zonen feel like matches against these bots, and whether a draw at the time limit feels fair.
- Sound.
