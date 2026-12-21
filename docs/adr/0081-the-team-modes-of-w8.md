# 0081 The team modes of W8

**Status:** in force, with an addendum after the merge with part A (2026-12-09, `0083`). 2026-12-04. Wave W8, part B: the team modes. Written in English at the customer's request. Part A (ship classes, weapons, abilities) and the later part (ranking, tournament, the bots' personality) have notes of their own.

## Context

W8 brings "fler sätt att spela" (`docs/genomforandeplan.md`, W8): the modes Strid, Erövra flaggan, Samlarkamp, Boll and Håll zonen (FX_R09.01.05–.09), with teams and bots (FX_R09.09); flags, crystals and balls as objects of level A with mass (FX_R09.08, FX_R07.03.13); the flag rule of the functional specification (FX_R09.07, `docs/underlag/Fysix_fs_rev01p.txt` 3.4.3); objects of a mode put back when lost (FX_R07.13, the half W7 left); and three shipped levels for each team mode (FX_R09.17). The plan's automatic proof is the flag rule and a win share of 50 ± 5 % for each team on mirrored levels.

W7's gate froze level format 7 and tuning format 7 (`0079`). What W8 adds to a level comes as level format 8, and its tuning values as tuning format 8, each with a migration and a file in the old version.

## Decisions

The sections below say what is built.

### Level format 8

`LevelDef` gets five lists, last: `flags` (`FlagDef(id, x, y, radius, mass, team)`), `balls` (`BallDef(id, x, y, radius, mass)`), `crystals` (`CrystalDef(id, x, y, radius, mass)`), `bases` (`BaseDef(id, x, y, radius, team)`) and `holdZones` (`HoldZoneDef(id, x, y, body, inner, outer)`). `SpawnDef` gets `team`, last: the team whose ships start and come back there in a match of two teams, `-1` (`SpawnDef.ANY_TEAM`) for every team; its three-field constructor is kept. `LevelDef.MODES` gets `battle`, `flag`, `collect`, `ball` and `hold`, which `LevelDef.TEAM_MODES` lists. A constructor with the 32 fields of version 7 is kept.

`LevelV7ToV8` gives a version 7 file the five lists empty and every start point the team `-1`; a version 7 file that holds one of the new fields, a start point's team, or names a new mode is refused. The version 7 samples (`format/src/test/resources/levels/v7/`) stay as W7 left them; the current samples are `levels/v8/`.

`LevelChecks.structure` checks each new object (a unique name not beginning with `nr-`; radius and mass positive; a flag's team 0 or 1; a base's team from -1 to 15; a zone's body empty or a body of the level, its inner radius not negative and its outer beyond it; a start point's team from -1 to 15, and other than -1 only on a level for a team mode), that each object is for a mode the level names (flags for `flag`, balls for `ball`, crystals for `collect`, zones for `hold`, bases for `flag`, `collect` or `ball`; so every field has an effect, FX_R07.04), and what each mode needs: in `flag` a base of team 0 and of team 1, and one flag of each team standing in a base of its team; in `ball` those bases and one ball; in `collect` a crystal and a base; in `hold` a zone. `battle` needs nothing but start points. These checks come after the numbers' check, so that a number out of range is named first.

### Tuning format 8

The team modes add two names, together in `TuningV7ToV8`: `mode.reach` (4 e: how far beyond touching a ship's circle may be from a flag's or a crystal's and still take or return it; an object at home stands anchored, and a ship that bumps it is pushed off before the circles overlap) and `collect.carry` (3: the most crystals a ship carries). Part A adds its own names to tuning 8; the two are united at the merge. A version 7 sample is `format/src/test/resources/data/v7/tuning.json`.

The two values are in a match's state sum only when the match is of a team mode (`Tuning.TEAM_NAMES`): every other match sums as before W8.

### The simulation: the modes as built

`MatchSetup` gets the modes `BATTLE`, `FLAG`, `COLLECT`, `BALL` and `HOLD` (the level's names) and a field `scoreLimit`, last (0 for none; not negative; a ten-argument constructor of W7's fields is kept); `teamMode()` tells a team mode. `WorldView` gets `teams()` (`TeamStatus`: whether on, the mode, each team's points, the limit, the flags as `FlagStatus`, how many crystals each slot carries, the zones as `ZoneStatus`, whether the ships take their teams' start points) and `bases()`. `SimEvent` gets `ObjectTaken`, `ObjectDropped`, `FlagReturned` and `Scored` with `Score` (`KILL`, `CAPTURE`, `CRYSTAL`, `GOAL`, `HOLD`). `FreeBodyState.Kind` gets `FLAG`, `BALL` and `CRYSTAL`. All are additions as `0034` counts them.

**Every team mode** (`sim.internal.TeamPlay`): a ship has endless lives and comes back after the delay. A team at the limit of points wins at once; when the time is out the most points win, and even points are a draw (`MatchStatus.winner` -1). A match of a team mode needs a time limit (FX_R09.03), so that every match ends; `Simulations.check` refuses one without. The mode's objects are in the world only in a match of their mode.

**Teams and start points (FX_R07.03.16):** when the pilots are in two teams, 0 and 1, each ship starts at a start point of its team, in slot order, and those left over take the start points of every team (a ship its slot's own when free); it comes back at a start point that serves its team. Otherwise (alone, or in more teams) slot *i* starts at start point *i*, as before. The check refuses a match whose teams the start points cannot hold.

**Strid (FX_R09.01.05), 2 to 16:** a team scores a point for each ship of another team that its ships destroy (`SimEvent.Destroyed.by`). A ship lost to a wall, a body or its own shot gives no one a point and costs nothing.

**Erövra flaggan (FX_R09.01.06, FX_R09.07), two teams, 2 to 16:** each team's flag stands anchored at its home in its team's base. A ship of the other team that touches it (its circle within `mode.reach` of the flag's) takes it: the flag leaves the world and the carrier is heavier by its mass. A carrier whose centre is inside a base of its own team scores a point, and the flag goes home, but only while its own team's flag stands at home; while its own is away it scores nothing and keeps the flag. A destroyed carrier drops the flag where it was, with the velocity it had: a loose object that falls in gravity and can be pushed (it was inside the ship, so the blast that destroyed the ship and the ship's own explosion do not push it again). A dropped flag lies until a ship of the other team takes it, or a ship of its own team touches it, which returns it home (`FlagReturned`), or it is lost (caught inside a body, or beyond a soft edge), when it is put back at home (FX_R07.13). After a score both flags stand at home. Something put back at home waits while its place is taken (the rule of `0068`: no ship, loose object or body over it).

**Bases:** a base of every team (team -1) counts only in Samlarkamp; in Erövra flaggan and Boll it is no one's home or goal, and `WorldView.bases()` lists it only in Samlarkamp.

**Samlarkamp (FX_R09.01.07), 2 to 8, alone or in teams:** each crystal stands anchored at its home. A ship that touches one takes it, up to `collect.carry`, and is heavier by its mass. A carrier whose centre is inside a base of its team, or of every team (team -1), scores a point for each crystal it carries, and they go home. A destroyed carrier drops its crystals where it was, spread within its circle; a lost crystal goes home.

**Boll (FX_R09.01.08), two teams, 2 to 16:** the ball lies loose at its home, falls in gravity and is pushed. The tether hooks it as it hooks a cargo (FX_R04.24). When the ball's centre comes into a team's goal (its base), every other team scores a point, booked on the ship whose tether held it if that ship is of the scoring team; the ball goes home at rest and the tether lets go. A lost ball goes home.

**Håll zonen (FX_R09.01.09), 2 to 8, alone or in teams:** a zone is a ring between two radii round a place, or round a body's middle as the body goes round. A team that alone has ships in a zone holds it; for each whole second a team has held a zone so it scores a point. A zone with ships of two teams is held by none.

**The state sum:** nothing is added for a match of no team mode. In a team mode the points, the time held, where each object is and who carries it, the zones' holders and each ship's last velocity are added, and the two tuning values of tuning 8.

### The editor

`editorcore.api.ObjectKind` gets `FLAG`, `BALL`, `CRYSTAL`, `BASE` and `HOLD_ZONE`, and `clientcore.api.EditorSession.Tool` a tool for each (keys 2 to 6), as W6 and W7 added theirs: each is placed, moved, turned, scaled and edited field by field, labelled in both languages, and a level the editor saves reads back the same (`TeamObjectsEditorTest`). The modes are set in the level's settings as before. The editor's check judges a level for a team mode as the game plays it, the seats in two teams and the rule set given a time limit. `data/editor/defaults.json` is in level format 8 and holds a prototype of each new object; it names the modes `flag`, `collect`, `ball` and `hold` so that it may hold their objects, and a new level is for none of the modes that need objects of their own. The eleven shipped levels of missions are saved again in version 8, as the editor writes them (only the version, the start points' team and the five empty lists change).

### The bots (FX_R09.09, `0063`)

The duel bot plays the team modes; nothing new is chosen to make a bot of one. Its priorities stay `0063`'s: keep out of a crash, dodge fire, refuel or repair, the task or an attack, patrol. In a team mode the task is the mode's, in `ai.internal.TeamTasks`, a class of its own so that the duel bot's own code is touched in four places only (the coordinator's request, for the merge with part A): `DuelBot.decide` presses the tether's button when `TeamTasks.tetherPress` says so; `DuelBot.think` takes `TeamTasks.priorityTarget` as its target when there is one; `DuelBot.task`, in its default case, hands a team mode to `TeamTasks.task`; and a field `flier` lends `TeamTasks` the bot's own ways of flying (cruise, steer, keep by, attack, push). No other method of `DuelBot` changed.

- **The target first:** a ship of another team that carries the bot's team's flag, holds the ball on its tether, or carries crystals within notice.
- **Strid:** the nearest ship of another team, as the duel.
- **Erövra flaggan:** carrying the other team's flag, it goes into its own base and waits there until its flag is home; its own flag dropped, the nearest of its team flies to it and returns it; its own flag carried, it attacks the carrier; a teammate carrying, it keeps by the carrier and attacks what comes near; otherwise it fetches the other team's flag, and in a team of three or more every third ship by slot stays at home and guards the base.
- **Samlarkamp:** it flies to the nearest crystal, and brings what it carries home when it is full, or when the next crystal lies farther from home than it is.
- **Boll:** holding the ball, it pulls it past the other team's goal; the ball free, the nearest of its team waits within the tether's reach (above the ball where something pulls) and presses the tether's button; a teammate holding the ball, it keeps by it; an enemy holding it, it attacks; the others wait between the ball and their own goal.
- **Håll zonen:** to the nearest zone, a place midway between its radii; round a centre that stands still and pulls hard it holds an orbit, as patrolling does, since standing still there it would fall; in the zone it attacks a ship of another team within notice.

`TeamStatus` gives the bots the carry limit and the tether's length, which they need and cannot read elsewhere.

### The game (FX_R16.04, FX_R09.09)

The setup offers each team mode that has levels, after the mission: its rows are the limit of points (most points, or first to 3, 5 or 10), the length (2, 3, 5 or 10 minutes, so every match ends), the ships (2 to 16 in Strid, Erövra flaggan and Boll, 2 to 8 in Samlarkamp and Håll zonen, at most the level's start points) and the teams (two teams, or all against all; Erövra flaggan and Boll always two teams). The four seats are chosen as before; the places they leave free are flown by medium bots (`DuelSetup.PLACES`, 16). The places take turns between the teams; alone, each is a team of its own. Lives are endless and their row is empty. The match is played under the chosen rule set with the chosen length as its time limit.

The display gives each person's block the teams' points (red and blue, or the own and the best), the time left and the limit, what the ship carries (the flag, its crystals of the most, the ball), and in Erövra flaggan where the team's own flag is. Bases are rings in their team's colour (team 0 red, team 1 blue, every team's white); a flag is a pole with a pennant in its team's colour, also over its carrier; the ball a white disc with a ring; a crystal a white diamond, and a carrier's crystals small diamonds beside it; a zone two white rings, filled faintly in its holder's colour; in two teams a ring of the team's colour round every ship. The radar marks flags, the ball, crystals, bases and zones the same way. The editor draws the placed objects alike. The results' title names the winning team or player and the points.

A team mode's recording names the mode, its limit and its length (`flag/3/120`), and each slot its team; it plays back. Every other mode's recording is as before, word for word.

### The levels (FX_R09.17)

Five levels, each for three team modes, so that each mode has three. All are mirrored, so that no side is favoured: four by a half turn round the middle (a place (x, y) has its twin at (width − x, height − y), team 0's things at one, team 1's at the other), and Brunnarna left to right, since its pull is downward. Each has eight start points, four of each team, but Fyrklövern sixteen, eight of each, so that Strid can be played by sixteen.

| Level | Modes | Size (e) | How gravity matters |
|---|---|---|---|
| Dubbelstjärnan | Strid, Erövra flaggan, Boll | 5,000 × 3,000 | Two planets stand askew between the bases. A carrier, or a ship pulling the ball, slings round a planet to gain speed home; the ball lies in the middle, where the two pulls cancel, and falls toward the planet it is pushed toward. Role: sling. |
| Månkarusellen | Strid, Håll zonen, Samlarkamp | 4,400 × 4,400 | Two moons go round a planet, half a turn apart. Each zone to hold is an orbit round a moon and goes round with it: to hold it a ship must keep pace with the moon. Crystals lie where the planet pulls; two bases of every team. Role: obstacle. |
| Brunnarna | Erövra flaggan, Samlarkamp, Boll | 4,800 × 2,400 | A cave where everything falls (20 e/s² down). The bases hang high at the walls: a flag or crystals make the carrier heavy on the way up, and what is dropped falls to the bottom. The ball lies on the bottom between the two wells and must be lifted to the other team's base. A base of every team in the middle above. Role: obstacle. |
| Vågskålen | Erövra flaggan, Håll zonen, Samlarkamp | 5,000 × 3,200 | One heavy planet between the bases: the way across goes round it or slings past it, and the zone to hold is an orbit close to it, where a ship that stands still falls. Two bases of every team, above and below the planet. Role: sling. |
| Fyrklövern | Strid, Boll, Håll zonen | 6,000 × 4,000 | Four planets in a ring round the middle, where their pulls cancel: the ball and the zone lie in that saddle, where a ship stands still but the least push sends it out; round the planets ships sling toward the goals. Role: shelter. |

The levels' descriptions say this in Swedish, with the word of their role, as every shipped level's does (FX_R01.08).

### What the tests show

- **Level and tuning format 8** (`TeamFormatTest`, `FormatsTest`, `NumbersTest`): a level with every team object reads with each field in place and is written and read back the same; a version 7 file gets none of the objects and every start point every team's, and one that holds a field of version 8 or names a new mode is refused; each field of each object is checked and a wrong one named; a level holds only the objects of its modes and what each mode needs; a tuning file of version 7 gets the two values the game ships.
- **The flag rule** (`FlagRuleTest`): each team takes the other's flag by touch, and its carrier is heavier by the flag's mass and slower to speed up; a carrier blown up drops the flag as a loose object, not anchored; a team brings the other's flag into its base while its own is away and scores nothing; its ship touches its own dropped flag and returns it; then it scores, and both flags stand at home again, the carrier light again. A flag dropped by a moving carrier goes on with the carrier's velocity until a ship of its team touches it. A dropped flag gone beyond a soft edge is put back at home.
- **The other modes** (`TeamModesTest`): Strid scores a kill for the killer's team and ends at the limit before the clock, or at the time with the most points, even points a draw; a crystal brought home scores a point each and the carrier is heavier until then, and a ship takes no more than `collect.carry`; dropped crystals and the ball fall to the floor and lie there, and a blast pushes them; a ball pulled on the tether into the other team's goal scores for the pulling team, the ship's, and goes home at rest, the tether let go; a ball gone beyond a soft edge is put back and scores nothing; a team alone in a zone scores a point a second, a zone of two teams nothing; a zone round a moon goes round with it; in two teams each ship starts and comes back at its team's start points, lives endless; each mode is for its number of players and its teams, and refused without a time limit.
- **The bots** (`TeamBotsTest`): in four two-minute matches or fewer of two bots against two, bots score in every mode (a kill, a capture, crystals, a goal, a held second) and every match ends; a bot of team 0 flies to the other team's flag and takes it, and a bot of team 1 then closes on the carrier and fires at it.
- **The balance** (`TeamBalanceTest`, tag `slow`): below.
- **The game** (`TeamGameTest`, `TeamLevelsTest`, `TextWalkTest`): a flag match of one person and five bots, chosen in the setup, shows the points, the time and the team's flag, ends with the points in the results' title, and plays back from its recording; Strid on Fyrklövern all against all takes sixteen ships, each its own team, with a block on the display for each person only; each team mode ships with three levels or more, each playable by every number of ships its mode and start points allow, in teams and, where allowed, alone, and opening in the editor without a problem.
- **The editor** (`TeamObjectsEditorTest`, `CheckOfModesAndGoalsTest`, `SchemaTest`, `TransformTest`, `ExtremeNumbersTest`): it places each new object, changes each field, and saves a level that reads back the same; its check names what each mode lacks and a flag outside its base.

**Not shown by a test, for a person to judge:** whether the modes are fun, and whether the bots play them well enough to be worthy opponents; how the objects, the team rings and the display look in motion (the probe images `game-battle.png`, `game-flag.png`, `game-collect.png`, `game-ball.png` and `game-hold.png` are stills, not references); whether a team can be told at a glance.

### The balance (the plan's proof)

`TeamBalanceTest` (tag `slow`, in `slowTest`, part of `check`): every shipped level in each of its team modes, two medium bots against two flying the fighter, 200 seeds each played twice with the slots swapped (team 0 first in the slots, then team 1), so that the order the simulation takes the ships in favours neither; a second of controls drawn from the seed first, as the soak does, so that no two matches play alike. A match lasts at most two minutes and is won at three points. A draw counts half to each team. The test asserts that team 0's share is within 50 ± 5 % on every level and mode, that every match ends, and that most matches end with points scored; it writes `ai/build/bots/lag.md`. 6,000 matches; 610 s on the build machine.

| Level | Mode | Matches | Team 0 won | Team 1 won | Draws | Team 0's share | 95 % interval | With points | At the limit |
|---|---|---|---|---|---|---|---|---|---|
| Dubbelstjärnan | battle | 400 | 200 | 195 | 5 | 50.6 % | 45.7–55.5 % | 400 | 396 |
| Dubbelstjärnan | flag | 400 | 125 | 124 | 151 | 50.1 % | 45.2–55.0 % | 362 | 0 |
| Dubbelstjärnan | ball | 400 | 110 | 109 | 181 | 50.1 % | 45.2–55.0 % | 240 | 15 |
| Månkarusellen | battle | 400 | 196 | 199 | 5 | 49.6 % | 44.7–54.5 % | 400 | 397 |
| Månkarusellen | hold | 400 | 84 | 84 | 232 | 50.0 % | 45.1–54.9 % | 400 | 38 |
| Månkarusellen | collect | 400 | 200 | 200 | 0 | 50.0 % | 45.1–54.9 % | 400 | 400 |
| Brunnarna | flag | 400 | 110 | 115 | 175 | 49.4 % | 44.5–54.3 % | 317 | 4 |
| Brunnarna | collect | 400 | 203 | 195 | 2 | 51.0 % | 46.1–55.9 % | 400 | 400 |
| Brunnarna | ball | 400 | 41 | 54 | 305 | 48.4 % | 43.5–53.3 % | 97 | 0 |
| Vågskålen | flag | 400 | 113 | 114 | 173 | 49.9 % | 45.0–54.8 % | 306 | 0 |
| Vågskålen | hold | 400 | 163 | 147 | 90 | 52.0 % | 47.1–56.9 % | 316 | 287 |
| Vågskålen | collect | 400 | 198 | 200 | 2 | 49.8 % | 44.9–54.6 % | 400 | 400 |
| Fyrklövern | battle | 400 | 214 | 182 | 4 | 54.0 % | 49.1–58.9 % | 400 | 394 |
| Fyrklövern | ball | 400 | 116 | 110 | 174 | 50.7 % | 45.9–55.6 % | 276 | 13 |
| Fyrklövern | hold | 400 | 199 | 201 | 0 | 49.8 % | 44.9–54.6 % | 400 | 400 |

Every share lies between 48.4 and 54.0 %. The 95 % interval of a share is about ±5 points, so the test shows the levels fair to that precision. **Points:** in Strid, Samlarkamp and Håll zonen on Fyrklövern nearly every match ends at the limit; in Erövra flaggan 77–91 % of the matches have a capture, but none reaches three in two minutes on two of its levels; Boll is the hardest for the bots: a goal in 60 % of the matches on Dubbelstjärnan, 69 % on Fyrklövern, and 24 % on Brunnarna, where the ball must be lifted against the pull. Draws are many in Erövra flaggan, Boll and Håll zonen on Månkarusellen.

### Planted faults

Each fault was planted alone in the worktree, the named module's tests run, and the file put back. A fault that did not compile (an unused variable or method, or a constant condition, is an error here) was planted again in a form that compiles; only those are counted. 15 faults, at least one for each requirement set done; 15 caught.

| Fault | Requirement | Where | Caught by |
|---|---|---|---|
| F1 a capture scores while the own flag is away | FX_R09.07 | `TeamPlay.bringHome` | `FlagRuleTest.aTeamScoresOnlyWhenItsOwnFlagStandsAtHomeAndAfterAScoreBothFlagsAreHome` |
| F2 a team's ship does not return its dropped flag | FX_R09.07 | `TeamPlay.touch` | `FlagRuleTest`: the score test and `aDroppedFlagDriftsAsAnObjectUntilATeamShipTouchesItAndReturnsIt` |
| F3 a carrier is no heavier | FX_R09.08 | `TeamPlay.weigh` | `FlagRuleTest` (the score test), `TeamModesTest.aCrystalBroughtHomeScoresAndItsCarrierIsHeavierUntilThen` |
| F4 a dropped object is anchored | FX_R09.08 | `TeamPlay.drops` | three of `FlagRuleTest`, `TeamModesTest.droppedCrystalsAndTheBallFallInGravityAndArePushed` |
| F5 a kill scores for the victim's team | FX_R09.01.05 | `TeamPlay.kills` | `TeamModesTest`: the limit test and `whenTheTimeIsOutTheMostPointsWinAndEvenPointsAreADraw` |
| F6 a base of every team takes no crystals | FX_R09.01.07 | `TeamPlay.bringHome` | `TeamModesTest.aCrystalBroughtHomeScoresAndItsCarrierIsHeavierUntilThen` |
| F7 a goal scores for the goal's own team | FX_R09.01.08 | `TeamPlay.goals` | `TeamModesTest.aBallPulledOnTheTetherIntoTheOtherTeamsGoalScoresAndGoesHome` |
| F8 a zone of two teams is held | FX_R09.01.09 | `TeamPlay.hold` | `TeamModesTest.aTeamAloneInAZoneScoresAPointEachSecondAndAZoneOfTwoTeamsScoresNothing` |
| F9 a flag may stand outside its team's base | FX_R07.03.13 | `LevelChecks.teamObjects` | `TeamObjectsEditorTest.aFlagOutsideItsTeamsBaseIsAnErrorTheEditorNames` |
| F10 nothing beyond a soft edge is lost | FX_R07.13 | `TeamPlay.lost` | `FlagRuleTest.aDroppedFlagThatLeavesTheFieldIsPutBackAtHome`, `TeamModesTest.aBallThatLeavesTheFieldIsPutBackAtHome` |
| F11 the setup fills no free place | FX_R09.09 | `DuelSetup.players` | both of `TeamGameTest` |
| F12 a team level not shipped | FX_R09.17 | `GameData.LEVELS` | `TeamLevelsTest.everyTeamModeShipsWithThreeLevelsOrMoreThatArePlayedAndEdited` |
| F13 Samlarkamp and Håll zonen for sixteen | FX_R09.01.07 | `LevelRules` | `TeamModesTest.eachTeamModeIsForTheNumberOfPlayersAndTheTeamsItNames` |
| F14 a bot does not fetch the other team's flag | FX_R09.01.06 | `TeamTasks.flagTask` | both of `TeamBotsTest` |
| F15 the limit of points ends nothing | FX_R09.01.05 | `TeamPlay.check` | `TeamModesTest.inBattleEachShipDestroyedByAnotherTeamScoresAndTheFirstToTheLimitWins` |

**Statuses:** set to done: FX_R09.01.05–.09, FX_R09.07, FX_R09.08, FX_R07.03.13, FX_R07.13 (its last part, flags and balls, `docs/waves/W7/omfang.md`), FX_R09.09 and FX_R09.17. FX_R09.01 and FX_R07.03 stay in progress: their tables hold modes and objects not built yet (missions for several players, the mother ship, the wormhole).

### Reference sums and the modes of W6 and W7

**No reference sum moved.** `DeterminismTest` (sim) and `MatchDeterminismTest` (ai), which hold the reference sums, are unchanged since W7's gate (`ee4ac97`) and pass. What the team modes add is kept out of every other match's state sum: `TeamPlay.hash` adds nothing when the match is of no team mode; the two tuning values of tuning 8 are summed only in a team mode (`Tuning.TEAM_NAMES`); a ship's mass in a mode (`Ships.modeMass`) is 0 in every other mode, and added to the mass as 0 it changes no bit; the new kinds of loose object are in no other match's world. The duel bot asks `WorldView.teams()` and the tether's press only in a team mode. A recording of a match of W6's or W7's modes is written word for word as before; only a team mode's slots carry their team.

### Reference images that move

No reference image is changed here. `./gradlew :client-gdx:renderTest` finds five approved images moved by this part, each for a reason of its own, for `bildgranskare` to judge at the merge:

- `editor.png`, `editor-mission.png`, `editor-campaign.png` and `editor-campaign-long.png` (about 8,300 pixels each, all in the toolbar's rows, y 52 to 95): the toolbar has the five new tools.
- `lab-screen.png` (65 pixels, x 41 to 48, y 592 to 603): the flight lab's tuning panel reads "(87 till ovanför)" where it read "(85 till ovanför)": tuning 8's two names are two rows more. Part A's names of tuning 8 move it again.

The flight lab (`./gradlew labb`): 65 of 65 requirements met, 6 of 6 guide values within tolerance.

The soak (`./gradlew soak`, 8 min 34 s): 1,000 matches, 17,034,797 steps, 888 decided, 112 drawn, 321 at the time limit, 0 problems: W7's numbers (`docs/waves/W7/telemetri.md`), match for match in the headline. W7's `matcher.jsonl` was not at hand to compare byte for byte.

### Not built, and why

- **Ship classes, weapons and abilities in the team modes:** part A builds them; here every ship is the fighter, as in the duel's setup.
- **Ranking, tournament and the bots' names and personality** (FX_R13.07, FX_R13.11, FX_R12.09): the part after this one.
- **A choice of the free places' bots' difficulty:** they fly at medium; the seats that are bots keep their own level. One row more in the setup if the customer wants it.
- **The free places' bots in a look of their own:** they are drawn as the computer's ships are, in no player's colour; their team is shown by the team ring. A person must judge whether that is enough.
- **A point lost for a ship lost on its own in Strid**, and a delay before a crystal brought home comes back: not asked for, and questions below.
- **A replay of a team match from before this change:** there are none.
- **Mother ships, atmospheres, missions for several players, wormholes, destructible terrain:** not this part.

### Questions for the customer

1. **Returning a flag.** Here a ship that touches its team's dropped flag returns it home at once. The functional specification says the own flag "must be brought back"; should it instead be carried home, so that the returner is heavier on the way?
2. **Strid.** Should a ship lost to a wall, a body or its own shot cost its team a point?
3. **Håll zonen.** Here only a team alone in a zone scores. Should every team with ships in it score instead?
4. **Samlarkamp.** A ship carries at most three crystals (`collect.carry`), and a crystal brought home stands at its home again at once. Is that the game the customer wants?
5. **The balance proof.** Each level and mode is played 400 times; a draw counts half to each team. The 95 % interval of each share is about ±5 points, so the measured share's being within 45–55 % says the levels are fair to that precision, not finer. Is this the proof the plan means?

## Addendum 2026-12-09: merged with part A

Part A, the ship classes, weapons and abilities (`0080`), was merged with this part; `0083` records how. What it changes here:

- **Tuning format 8 has seven names:** part A's five (`jump.*`, `shieldPulse.*`) and this part's two, in one `TuningV7ToV8`. This part's two are still summed only in a team mode.
- **A team mode's slot in the recording** names its class fifth and its team sixth, not its team fifth as written above.
- **Not every ship is the fighter.** A seat chooses any class in a team mode as in the duel; the bots of the free places fly the fighter with its afterburner; every bot in the game flies part A's `Bots.duel`, with all its class carries. `TeamBalanceTest` still measures, as above, medium bots in the fighter with the cannon-only `Bots.duel`: its table is unchanged after the merge, but it is not a measure of the bot the game fields (`0083`).
- **The reference sums and the recordings of W6's and W7's modes:** this part alone moved neither; merged, the sums are part A's, which its tuning names moved, and each slot of a match's line carries its class.
- **`lab-screen.png`** reads "(92 till nedanför)", not "(87 till ovanför)".

## Addendum 2026-12-09: the gate's architecture review

The review (`docs/waves/W8/arkitektur.md`, D1 and D2) found that the contract said less than the code. Nothing in the code changed; the words now follow it:

- **`Simulations.check(MatchSetup)`'s Javadoc** names what a match of a team mode needs, as `LevelRules.teamMode` checks it: a time limit; two to sixteen players, or two to eight in Samlarkamp and Håll zonen; the teams 0 and 1 in Erövra flaggan and Boll; enough start points for each team when teams 0 and 1 play alone; a base for each player's team in Samlarkamp. A limit of points belongs to a team mode only.
- **`FormatVersion`'s comments** name the mother ships (`0084`) and a body's air (`0086`) in level format 8, and the camera's distance of a fight (`0084`) in tuning format 8; `JsonCodec`'s names every field that may be null.
- **`granssnitt.md` and `moduler.md`** give tuning 8's 117 names, the nine fields that may be null, parts C and E in the `format`, `client-core` and `editor-core` rows, and point W7's rows of `Simulations`, `WorldView`, `LevelDef` and the recording at W8's.
