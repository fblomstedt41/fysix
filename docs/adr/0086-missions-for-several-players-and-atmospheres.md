# 0086 Missions for several players, and atmospheres

**Status:** in force, with an addendum after the gate's reviews (2026-12-10, `0088`). 2026-12-09. Wave W8, part E. Changes `format.api` (level format 8 gets a body's atmosphere), `sim.api` (missions for one to four players, the view of a body's air), `editorcore.api` (the editor's default atmosphere) and the recording's setup line of a mission. Written in English at the customer's request. Part C (the mother ship, `0084`) is built at the same time on its own branch; both add to level format 8, which is W8's and not frozen, and both touch the mission scripts' tests, so a merge is expected there.

## Context

Part E brings two requirements of W8 (`docs/genomforandeplan.md`, W8) and looks at a third:

- **FX_R09.12** (Bör): "Uppdrag ska kunna spelas av 2–4 spelare tillsammans", with what remained of **FX_R09.01.03** (Ska, in progress since W7: "Läget Uppdrag ska finnas (1, senare 2–4 tillsammans)").
- **FX_R04.30** (Bör): "Kroppar ska kunna ha en atmosfär: ett skal med motstånd som bromsar."
- **FX_R06.12** (Kan): "Ett läge där alla bara har laser och en träff förstör skeppet", only if cheap.

W7's freeze (`0079`) said what FX_R09.12 touches: the one-player rule and the check's refusal of more; the players' slots stay first; a slot word for each player in a mission's setup line is an addition to the recording; and whether `MissionStatus.held`, `fuel` and `damage` become the players' together or each player's is W8's own decision. Samlaren's "atmosphere" (a zone that hurts, `kristallringen.json`) is left as it is.

## Decisions

### Missions for two to four players (FX_R09.12, FX_R09.01.03)

**Who plays.** A mission is flown by one to four players together. Their slots come first, in seat order, each at its own start point (slot *i* at start point *i*, as before); they share one team, the first player's; the computer's slots follow as `0079` froze them. Each player flies what the mission starts the players with: the same class, equipment, rounds and lives.

**How many a mission takes.** Every mission takes as many players as its level has start points, at most four. The mission does not say it in its own file: that would have been mission format 2, and the number of start points is already the level's answer to "how many ships can start here" (FX_R07.09 checks each). So **the check refuses** a mission's match of no player or more than four ("a mission is flown by one to four players together"), more players than the level has start points (the level's own check, as for every mode), a player on another team than the first ("the players of a mission share one team"), and a player who does not fly what the mission starts the players with (`pilots[i]: …`). Of the eleven shipped missions, Samlaren's level, Kristallringen, now has four start points in its base; the others keep their one and are for one player. Which of them should take more is a question below.

**"The player" in a goal, trigger, condition or action means any of the players** (the players together), decided so because the players are on one team against the mission, and a mission written for one must stay playable and winnable by several without a word changed:

- **Reach, Hold, Collect, Aerobatics:** reached when any player meets it. Hold counts the seconds some player was in the zone (a step with two there counts once). Aerobatics: each part may be flown by any player, but a lap and a sling are each one player's (a lap is not two halves by two ships).
- **Collect** counts the pickups the players hold together (`MissionStatus.held` is theirs together); **a pickup is brought home by the player who holds it**, being in the base: a ship cannot bring home what another carries.
- **Survive:** while any player is in the match. **Protect, Destroy, Deliver:** as before; a cargo let go by any player is delivered.
- **Unseen:** a guard that sees any player has seen the players.
- **Triggers:** the zone, speed, pickup, landed, player destroyed, delivered and hull triggers of "the player" are set off by any player. A zone trigger of the player sees the players as one: "enter" when the first goes in, "leave" when the last comes out. The hull of the player is the weakest hull of the players in play.
- **Conditions:** "has" holds when any player holds the pickup or tows the cargo.
- **Actions:** a pickup given goes to the first player still in the match; a checkpoint is every player's place to come back at.

**Lives and the end.** Each player has its own lives, as in Vågor. The mission is lost when a required goal fails, when an event ends it lost, or when **no player is left** (every player out of lives); a player out of lives watches the others go on. It is won as before; `MatchOver` names the players' team.

**The status fields and the stars.** `MissionStatus` keeps its shape; it is the players' together: one clock (`seconds`), one set of goals, counters, flags and timers; `held` the pickups the players hold or brought home; **`fuel` the sum of the fuel the players burnt, `damage` the sum of the damage their ships took**. A star's limit on time is the mission's time; **its limits on fuel and damage are the mission's times the number of players.** Decided so because a sum is what the team spent, and the limit grows with the team so that each player has, on average, the budget the mission gives one: two players who each burn what one would are held to the same star. With one player every sum and limit is what it was. The setup's star limits and the results' "next star" show the limits as they apply, times the players.

**Progress** of a mission flown together is the first seat's, whose campaign the setup shows (`0070`), as before.

**The setup.** The mode Mission gets a row **"Antal spelare" / "Number of players"** after the difficulty: how many of the seats that play fly the mission together, from one to the most the mission takes; it cannot be changed for a mission of one start point. With more than one, a seat that does not play may be chosen on its row while fewer play than the row asks. Each seat flies with its own keys (`InputMapper`, the seat's), a person or a bot (a bot seat flies the racing bot, as in W7). The screen is shared while the ships are near each other and split when they part, as in every match of several people (FX_R08.12); each person has a block of the display. The row's default is one, so a mission started as before is played exactly as before.

**The recording.** A mission's setup line is W7's, `mission <path> <rules> <difficulty> <slot>`, with **one slot word more for each player after the first**, each `lives:ABILITY:rounds:who`. A line of one slot is read as before. The playback refuses a line of more than four slots, and one whose players the mission's level cannot take, with a `ReplayException`.

**What is in the state sum.** Nothing new for a mission of one player: each player's lap and sling under way and each player's fuel are summed in slot order, the first player's first, which for one player is the order and the values W7 summed; who holds each pickup is summed only when there are two players or more. **No reference sum moved** (below).

### Atmospheres (FX_R04.30)

**The format.** `BodyDef` gets `atmosphere`, last: an `AtmosphereDef(height, drag)` or null for a body without air. `height` is how far the shell reaches above the surface, in e (positive; the shell's top not beyond 100 000 e from the centre); `drag` is how hard the air slows, per second (above 0, at most 10, as a zone's drag). The field is in level format 8 (W8's, not frozen): `LevelV7ToV8` gives every body of a version 7 file `atmosphere: null` and refuses a version 7 file that names it; every version 8 file names it, null or not. `BodyDef` keeps its constructors of nine and ten fields.

**The simulation.** Inside the shell, from the surface to its top, a ship that flies (not one landed), a shot, and a loose object that is not anchored (a stone, a container, a mine, a cargo, a flag, a ball, a crystal) keeps `e^(-drag·Δt)` of its velocity against the body each step. **The air goes round with its body:** what moves with the body is not slowed, and what stands still in the shell of a moving body is carried along. The drag is the same at every height of the shell (decided for a shell a player can learn and the lab can measure; thinning with height is a question below). It acts after the level's drag and a zone's, in the same place of the step; the predicted path follows it as the step does (`PredictedPath`). A body's air is no state: nothing is added to the state sum, and a level without air steps as before, bit for bit, since the step looks for air only when a body has some. A turret's lead does not reckon with air, as it does not with a zone's drag.

**The view.** `BodyState` gets `atmosphereReach` (the shell's top from the centre) and `atmosphereDrag`, 0 for none, and `atmosphere()`; it keeps its ten-field constructor.

**Shown in the world** as a faint shell: a pale disc to the shell's top, filled at 7 % and edged at 22 %, under the body, so the stars shine through the air and the body hides the shell's middle. The editor draws it the same way.

**The editor.** A body's fields get "Atmosfär" (a flag that gives the body the defaults' shell or takes it away), "Atmosfärens höjd" and "Luftmotstånd", in both languages; a body scaled has its shell's height scaled and its drag kept; the editor's check names a wrong height or drag as the format does. `data/editor/defaults.json` holds the shell a body is given (its moon: 40 e, 0.6 per second; `EditorDefaults.atmosphere()`).

**The lab** has a fifteenth scene, `atmosfar` (below).

### FX_R06.12, the laser and one hit: not built

Part A judged that it needs a field of the rule set, so rule format 2 with a migration and a version 1 sample. Looked at again, it is not cheap: besides the format, a ship's weapons would have to be set by the rule set over its class's mounts (the class, the pickups and the equipment pads all assume a class's own weapons), one hit would need a path of its own through the damage, a third shipped rule set would join every list of rule sets the game, the editor's check and the tests walk (each shipped level and mission is judged under every rule set), and the bots would have to be taught a laser-only match. It stays `planerad`. A cheaper form is a question below.

## Format changes

- **Level format 8:** `BodyDef.atmosphere` (`AtmosphereDef(height, drag)` or null). Samples: `format/src/test/resources/levels/v8/everything.json` has a body with air, `minimal.json` and every version 8 file the game ships name `atmosphere: null`; the version 7 samples are unchanged and read with no air. `JsonCodec` allows null for this field (as for `star`).
- **Kristallringen** (`assets/levels/kristallringen.json`) has four start points, three added in its base beside the first.
- **The recording's setup line of a mission:** a slot word for each player; recording format 2 keeps its version (an addition, as `0079` foresaw).
- No other format changes. The mission, campaign and progress formats are unchanged.

## What the tests show

- **Missions for several players** (`sim`: `MissionPlayersTest`, `MissionMatchTest`): the check takes one to four players on a level with four start points, and refuses five, two on a level of one start point, a player on another team and a player with other lives; a goal to reach is reached by the second of three players and wins the mission for all, `MatchOver` naming the players' team; with one life each, the first player lost leaves the mission going and the second lost ends it lost; two players' fuel is their sum and earns a star whose limit one player's would break, while one player burning as much alone earns none; their damage is the sum of what both took, within the star's limit for two; a pickup taken by one player is the players' and is not brought home by the other passing the base, but by the one who holds it; a trigger "player destroyed" is set off by the second player; a checkpoint brings the second player back there.
- **A shipped mission flown by two scripted pilots** (`client-core`: `MissionTogetherTest`): from the game's menu, the mode Mission, Samlaren, the row "Antal spelare" at 2, both seats people, each scripted pilot flying Samlaren's own script (`MissionScripts.samlaren`) with its own seat's keys through the game's key mapper: the two ships fly out to the crystals' ring, more than 1,000 e from their start points each, and the mission is won together; the display has a block for each; the recording's line has two slot words and plays back to the same end. The setup offers Övningen (one start point) to one player only, its row not to be changed, and Samlaren to one to four; the playback refuses a recording of two players on Övningen and one of five.
- **One player as before:** every shipped mission's scripted run, its walks, its chaos run (`ShippedMissionChaosTest`, four seeds in `quick`, forty in `slowTest`) and the shortcut tests pass unchanged; the row's default is one player, so the menu's way into a mission is the same. `DeterminismTest`, `MatchDeterminismTest` and `flight.replay` give W8's sums.
- **Atmospheres** (`format`: `AtmosphereFormatTest`, `NullsTest`; `sim`: `AtmosphereTest`, `NullFieldTest`; `editor-core`: `AtmosphereEditorTest`, `TransformTest`, `SchemaTest`; `client-core`: `AtmosphereSceneTest`, `TextWalkTest`; `lab`: `LabTest`): the field read, written and read back; a version 7 body without air and a version 7 file that names it refused; a wrong height or drag named; a stone along the shell keeps `e^(-drag·t)` of its speed and one beyond the top all of it; a ship, its shot and a cargo pushed by a blast are each slower in the shell than without it; a stone at rest in a moving moon's shell is carried along toward the moon's velocity by `1 - e^(-drag·t)`; the predicted path through a moving body's air is the path flown, to a millionth of an e; the view tells the shell's top and drag; the editor gives a body air, changes its fields, takes it away, scales its height with the body, and its check names a drag beyond the bound; the scene draws a faint shell to the top, under the body, and none for a body without air.

## The lab's scene

`./gradlew labb`, scene `atmosfar` ("Atmosfär"): a planet of chapter 21's size without pull, its shell 200 e high with a drag of 0.6 per second.

| Measure | Value | Against |
|---|---|---|
| A probe 100 e above the surface, 200 e/s along the shell: speed after a second | 109.8 e/s | 200·e^(-0.6) = 109.8 ± 0.01 (requirement) |
| A probe 100 e beyond the shell's top: speed lost in a second | 0 e/s | 0 ± 10⁻⁹ (requirement) |
| A probe at rest in the shell of a moon going round at 31.42 e/s: speed with the moon after a second | 14.17 e/s | 31.42·(1 − e^(-0.6)) = 14.17 ± 0.63 (requirement) |
| Free fall from 800 e above the planet with its pull, no air: speed at the surface | 184.2 e/s | (measure) |
| The same through 400 e of air at 0.6 per second | 81.76 e/s | at most 0.8 of the fall without air (requirement) |

The lab: 72 of 72 requirements met (68 before, and this scene's four), 6 of 6 guide values within tolerance.

## Planted faults

Each fault was planted alone in the worktree, the named tests run, and the file put back (`git checkout`). Three faults first planted as a constant condition or an unused variable did not compile (warnings are errors here) and were planted again in a form that compiles; only those are counted. 14 faults, 14 caught.

| Fault | Requirement | Where | Caught by |
|---|---|---|---|
| P1 a shot is not slowed by the air | FX_R04.30 | `World.dragAndSoftEdge` | `AtmosphereTest.aShipAShotAndACargoAreSlowedInTheShell` |
| P2 the air stands still instead of going round with its body | FX_R04.30 | `Bodies.air` | `AtmosphereTest.theAirGoesRoundWithItsBodyAndDragsWhatStandsStillInIt`; `LabTest.anAtmosphereBrakesByItsDragInsideItsShellAndNothingOutside` and `theLabRunsWithoutGraphicsAndEveryRequirementItChecksHolds` |
| P3 the predicted path ignores the air | FX_R04.30 | `Prediction.path` | `AtmosphereTest.thePredictedPathFollowsAMovingBodysAir` |
| P4 a body scaled keeps its shell's height | FX_R04.30 | `Transforms` (editor) | `TransformTest.aBodysAirReachesAsHighAgainWhenItsBodyIsScaledTwiceAndItsDragStays` |
| P5 the shell is not drawn | FX_R04.30 | `SceneBuilder.addWorld` | `AtmosphereSceneTest.aBodysAirIsAFaintShellToItsTopDrawnUnderTheBodyAndABodyWithoutHasNone` |
| P6 a goal to reach is the first player's only | FX_R09.12 | `Mission.reached` | `MissionPlayersTest.aGoalOfThePlayerIsReachedByAnyOfThePlayersAndWinsTheMissionForAll` |
| P7 the mission is lost when the first player is out | FX_R09.12 | `Mission.check` | `MissionPlayersTest.eachPlayerHasItsOwnLivesAndTheMissionIsLostWhenNoneIsLeft` |
| P8 a star's limits on fuel and damage are not times the players | FX_R09.12 | `Mission.starsEarned` | `MissionPlayersTest.theFuelIsThePlayersTogether…` and `theDamageIsThePlayersTogether…` |
| P9 a pickup is brought home by any player in the base | FX_R09.12 | `Mission.collected` | `MissionPlayersTest.aPickupIsTheTeamsAndIsBroughtHomeOnlyByThePlayerWhoHoldsIt` |
| P10 the trigger "player destroyed" is the first player's only | FX_R09.12 | `Mission.triggered` | `MissionPlayersTest.aTriggerOfThePlayerIsSetOffByAnyOfThem` |
| P11 the check takes five players | FX_R09.01.03 | `MissionRules.problems` | `MissionPlayersTest.aMissionIsForOneToFourPlayers…`, `MissionMatchTest.theCheckRefusesAMissionThatCannotBePlayed` |
| P12 the recording names the first player's slot only | FX_R09.12 | `DuelRecording.missionHeader` | `MissionTogetherTest.samlarenIsWonByTwoScriptedPilotsFlyingTogetherEachWithItsOwnKeys` |
| P13 the setup flies the first seat alone, whatever the row of players | FX_R09.12 | `DuelSetup.players` | `MissionTogetherTest.samlarenIsWonByTwoScriptedPilotsFlyingTogetherEachWithItsOwnKeys` |
| P14 the setup offers four players whatever the level's start points | FX_R09.12 | `GameFlow.makeSetup` | `MissionTogetherTest.theSetupOffersAMissionToNoMorePlayersThanItsLevelHasStartPointsFor` |

## Consequences

**Statuses:** FX_R09.12, FX_R09.01.03 and FX_R04.30 are done. FX_R09.01 (the table of modes) stays in progress: every mode of its table but the mother ship's is now done, and that one is part C's. FX_R06.12 stays planned.

**What changed for the other tests.** `MissionMatchTest`'s case of two players, which asserted W7's refusal of "one player", now asserts the refusal of two players on a level of one start point, and of five; `SetupFitTest` finds the lowest window with room for two lines of the briefing, since the mission's setup has one row more (it was 570 high).

## Not built, and why

- **FX_R06.12** (the laser and one hit): above; not cheap, left planned.
- **More shipped missions for several players.** Only Samlaren's level got start points: the others were written for one ship, their events say "the player", and which of them play well together is a question for the customer, not a mechanical change. Each takes more players once its level has more start points; nothing else is needed.
- **A goal for every player** ("all of you must reach the exit"), **a shared pool of lives**, and **a mission that names its own count of players**: each would be mission format 2; not asked for.
- **A teammate bot that flies a mission's goals.** A seat that is a bot flies the racing bot, as in W7; it does not pursue the mission's goals.
- **Progress for each player.** A mission won together is saved for the first seat's profile only.
- **A shipped level with an atmosphere.** None was given one: every shipped level plays as before, and the soak's levels are untouched. The editor gives air to a body, and the probe level `client-gdx/src/test/resources/probe/atmosphere.json` shows it.
- **Air that thins with height, heats or lifts; a turret's lead or a bot's aim that reckons with air.** The air slows, the same at every height; a turret aims as through empty space (as through a zone's drag, `0062`).

## Questions for the customer

1. **Which missions should be for several players?** Today Samlaren takes one to four (Kristallringen got three start points more); the other ten take one. Should the campaign's missions all be playable together, each with start points added and its events looked over for two?
2. **"The player" is any of the players.** A goal to reach is reached when one gets there, a crystal held by one counts for all. Should a mission be able to ask for all of them instead (all through the gate, all landed), which needs a field in the mission format (version 2)?
3. **Lives.** Each player has its own, as in Vågor, and the mission is lost when none has any left. Or should the players share the mission's lives?
4. **Stars.** The fuel and the damage are the players' sums, held to the mission's limits times the number of players. Or should each player be held to the mission's own limits, so that the worst decides?
5. **Progress.** A mission won together counts for the first seat's profile only. Should it count for every profile that flew it?
6. **The atmosphere's drag is the same at every height of the shell.** Should it be densest at the surface and thin out to nothing at the top, as a planet's air does? That would be a field or a fixed rule, and the lab would measure it at heights.
7. **FX_R06.12.** Would a cheaper form do: a rule set field that makes every weapon's hit destroy a ship, with each class keeping its own weapons, or a "laser only" choice in the setup rather than a rule set? Or leave it for later?

## What only a person can judge

Whether two to four people flying Samlaren together is fun and fair, and whether the shared camera that splits when the ships part works for a mission; whether the faint shell reads as air at a glance and against the stars (`game-atmosphere.png` is a still); whether a drag of the editor's default (0.6 per second) feels like air or like glue; how the setup's row of players reads.

## Reference sums, the soak and the other checks

- **No reference sum moved:** `DeterminismTest` `f4e9a937045e0a77`, `MatchDeterminismTest` `67babce9189b0f90` and `flight.replay` `65d12372cebf7c6f` pass unchanged. None of their matches is a mission or has a body with air; a mission of one player sums what W7 summed, in the same order (above), and a level without air steps bit for bit as before. No state was left out of a sum to show it: nothing of these matches changed.
- **The soak** (`./gradlew soak`, 9 min 50 s): 1,000 matches, 17,034,797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems: W7's headline. Its levels are the duel's, none changed.
- **The mission chaos run** (`./gradlew :client-core:slowTest`, 3 min 34 s; the test 211 s): passes, every shipped mission played by one player as before, Samlaren on its level of four start points among them.
- **The flight lab** (`./gradlew labb`): 72 of 72 requirements met, 6 of 6 guide values within tolerance.

## Images

No reference image is changed here. `./gradlew :client-gdx:renderTest` (after `renderProbe`): 49 tests, 7 failed, each an approved image that moved:

- The six that moved before this part, by W8's earlier parts (`0083`, `0085`): `lab-screen.png` (127 pixels), `editor-mission.png` (8,381), `editor-campaign.png` (8,417), `editor-campaign-long.png` (8,417), `game-menu.png` (2,594), the same counts as before; and `editor.png`, which moved further: 25,022 pixels where it was 8,252, since the chosen moon's fields now have the row "Atmosfär" under "Stjärna", and the list of objects below them stands a row lower.
- **`game-campaign.png`** (32,185 pixels), new to move: the mission's setup has the row "Antal spelare" (here "1", greyed, since Övningen's level has one start point) under "Svårighetsgrad", and every row below it stands a row lower.

New probe images, not references, in `client-gdx/build/render`: **`game-atmosphere.png`** (a duel on the probe level `probe/atmosphere.json`: a planet with its faint shell of air and a stone in it, a moon without, a ship in the shell and one outside) and **`game-mission-together.png`** (Samlaren flown by two people, the setup's row of players at two, the screen split from the start as the settings may ask, each half with its player's block and the mission's goals). They are for `bildgranskare` and a person to judge, with the two that moved.

## `quick`

`./gradlew cleanTest quick --no-build-cache` with nothing to compile: 3 min 21 s and, again, 3 min 14 s on this machine, both measured while another builder's build ran beside it (load averages 12 to 18); `0085` measured 2 min 13 s on a quieter machine. A measure without the other build is still to be taken. This part's new fast tests take about 9 s of test time together, spread over five modules: `AtmosphereFormatTest` 3.1 s, `MissionTogetherTest` 2.7 s (one shipped mission flown to its end from the menu), `AtmosphereEditorTest` 1.4 s, the lab's new scene about a second of `LabTest`, and `MissionPlayersTest`, `AtmosphereTest` and `AtmosphereSceneTest` under half a second each. Nothing long was added to `quick`; the forty-seed chaos run stays in `slowTest`. `quick` was over its 90 s before this part and still is.

## Addendum, 2026-12-10: the gate's reviews

**Correction (requirement audit part B, N5).** "Consequences" above says FX_R09.01 stays in progress because "every mode of its table but the mother ship's is now done, and that one is part C's". Chapter 9's table has no mode of the mother ship. What keeps FX_R09.01 in progress is the table's "Sandlåda, 1–4": the sandbox is the flight lab's, flown by one (FX_R09.13), and the game's list of modes has none. The status is unchanged; only its reason was wrong. `0088` records the round.

## Addendum 2026-12-10: a ship's load is its own (`0091`)

"Collect counts the pickups the players hold together" stands, with one change: a pickup that a player's ship holds and has not brought home is lost when that ship is destroyed. It leaves `MissionStatus.held`, counts for no goal, and is told to the trigger `lost`. So Samlaren's rule (a ship lost with crystals on board loses the mission, an empty one costs a life) holds for each ship of two to four, and a seat nobody flies stands where nothing pulls. `0091` has the reasons and the flights.
