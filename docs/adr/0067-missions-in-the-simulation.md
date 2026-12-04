# 0067 Missions in the simulation

**Status:** in force. 2026-12-02. Wave W7, first part. A new file format, the mission format version 1 (`MissionDef`, `MissionChecks`, `Formats.readMission`, `FormatVersion.MISSION`), and a new level mode, `mission` (`LevelDef.MODE_MISSION`), in the level format 6, which is not yet frozen. In `sim.api`: `MatchSetup.MISSION` with the components `mission` and `difficulty`, `MatchSetup.mission(...)` and `isMission()`; `Pilot.forMission`; `WorldView.mission()` with `MissionStatus` and `GoalStatus`; the events `SimEvent.EventFired`, `MissionText`, `GoalChanged`, `CameraMoved`, `MissionSound` and `CheckpointSaved`. Written in English at the customer's request.

## Context

The plan for W7: "Uppdragssystemet byggs först och editorns formulär sedan, så att systemet kan testas utan gränssnitt." This part builds the system:

- **FX_R10.01:** a mission is a level, goals, events, starting equipment and texts.
- **FX_R10.02:** the nine goal types, each with its settings; every goal can be required, optional or hidden until shown, and have a time and a fuel limit.
- **FX_R10.03:** won when every required goal is reached; lost when one fails or the player has no life left.
- **FX_R10.04:** events of the form when–if–do, with several conditions that must all hold, once or every time, with a delay; the triggers, conditions and actions of chapter 10's table, and FX_R10.04.37.
- **FX_R10.05, FX_R10.06, FX_R10.09, FX_R10.12, FX_R10.13, FX_R10.14:** counters, flags and timers; events that change gravity and set off shockwaves; checkpoints; references by name; logic in the simulation, deterministic; nothing to program.
- **FX_R09.01.03:** the mode Mission, for one player now.

Another builder is at work on W6's editor tools at the same time, so this part keeps out of the editor and does not add fields to the level format.

## Decisions

### The mission format, version 1

- **A file of its own**, `missions/<name>.json`, read by `Formats.readMission`. It names its level by the level's path among the game's files (`level`, such as `levels/uppdragsprov.json`). FX_R10.01 says "lagrat i banfilen", stored in the level file; that is a question for the customer (below). A file of its own lets one level carry several missions and keeps the level format and the editor's schema as they are.
- **What it holds** (`MissionDef`): `name`, `level`, `briefing`, `start` (ship class, piece of equipment, rounds or empty for full magazines, lives 1–99), `timeLimit` (0 for none), the names of its `counters`, `flags` and `timers`, its `texts` by name, its `goals` and its `events`.
- **Flat records with a type.** A goal, trigger, condition and action is one record each: a `type` and every field any type uses. A field the type does not use must be empty, zero or false, and the format refuses it otherwise, so that every field written has an effect (as FX_R07.04 asks of a level). This keeps the reader strict, as every file of the game is: every field present, no field unknown. The cost is a longer file; the editor's forms will write it.
- **The level mode `mission`.** A level played as a mission names the mode, as FX_R09.02 asks; the game then offers it only for missions. The editor's word for it is in both languages' texts (`choice.mode.mission`); the editor's files needed only that: one line in `EditorTexts` naming the word, and the fourth mode in `EditorSessionTest`'s list of modes. A level that names it is checked with its mission, not alone: the editor's check of matches passes it over, as it passes over every mode it does not know.

### What is checked, and where

- **The format checks the mission by itself** (`MissionChecks.structure`, run by `Formats.readMission`): every value of meaning; names unique in each list; a name of the mission's own (a counter, flag, timer, goal or text) that is there; whole numbers for counters; every number within 1,000,000 and either 0 or at least 0.000001, as a level's (ADR 0052's addenda); and two locks found before play:
  - **a mission that can never be won:** no required goal that happens (one that holds counts only with a time limit), no time limit, and no event that ends it won;
  - **a required goal hidden and shown by no event:** it is never judged.
- **The format checks what the mission names in its level** (`MissionChecks.references`, FX_R10.12's data half): each name is there, and of a kind the field takes: a place to reach is a zone, gate or pad; an object to destroy can be destroyed; a guard is a computer ship; an orbit to stop is a body that has one; a group has ships; and so on. It returns problems and never throws.
- **The simulation checks the match** (`Simulations.check(MatchSetup)`, never throwing): the mission is there; the difficulty is easy, medium or hard; one player; the player flies the class, equipment, rounds and lives the mission starts it with; the names, as above, prefixed `mission:`; a checkpoint is a place a ship can come back at, as a start point (in the field, not in a wall or a body or a moving body's path, gravity weaker than its engine); an explosion, the camera's place and a place to move an object to are inside the field.
- **A group sent by the mission is sent.** ADR 0065 refused a computer ship whose group no wave sends; that rule now reads "by some wave or by the mission played". The level checked alone, as the editor checks it, still names such a ship, until the editor's forms know the missions.

### The mission in the simulation (FX_R10.13)

- **`Mission` in `sim.internal`** runs last in each step, after everything in the world has moved and fired, and sees the step's events and the world as the step leaves it. It reads no clock and no chance; everything it holds is part of the state sum, which takes nothing from a match that is no mission. **No reference sum changed.**
- **Each step:** the mission's time goes on; the timers count down; the goals are judged; the events whose delay is over are carried out; the events whose trigger came are set off, in the mission's order; and then what the mission itself did (a counter changed, a goal settled, a timer run out) sets off the events that wait for it, in the same step. At most 256 of those are followed in a step; the rest wait for the next, so that an event that sets itself off cannot hold a step for ever.
- **An event** is set off when its trigger comes and every condition holds then. An event that happens once is spent from then on; one that happens every time is not. With a delay, its actions are done that many seconds later; at most eight runs of one event wait at once, and more are not kept. `SimEvent.EventFired` tells of it when it is set off.
- **The mission is for one player**, in slot 0. A mission match with more is refused; 2–4 together come with FX_R09.12.

### The goals

- **Pending, reached or failed.** A hidden goal is not judged until an event first shows it; its time and fuel limits count from then. Hiding a goal again only hides it from the list.
- **Reach (FX_R10.02.01):** the player is in the zone, passes the gate the way it points in the step, or stands landed on the pad; at a speed within the least and the most; and, when the goal asks, landed.
- **Destroy (FX_R10.02.02):** each object named is destroyed; of a group, the number asked for (every destruction counts), or, for 0, every ship of it at least once. **An object lost otherwise counts as destroyed:** caught inside a body or beyond a soft edge, it can be destroyed no more, and the goal would never be reached (the chaos run below).
- **Protect (FX_R10.02.03):** fails when an object named is destroyed or lost, or its hull goes below the least. It holds rather than happens: it is reached when its time limit is up, or when the mission is won.
- **Collect (FX_R10.02.05):** the pickups the player holds; with a base, a zone or a pad, those brought home: held while the player is in the zone or landed on the pad. **In a mission only the player takes pickups:** a computer ship that took one would lock a goal that needs it, and the chaos run found that it does.
- **Survive (FX_R10.02.06):** the time has passed since it was shown, with the player still in the match.
- **Hold (FX_R10.02.07):** the player has been in the zone for the time, in all.
- **Aerobatics (FX_R10.02.08):** every part asked for, each at some moment: a speed; whole laps round a body, counted from the angle round it while the ship flies within its range, begun again when it leaves the range, lands or is destroyed; a sling: the ship goes at least a quarter of a turn round a body within three of its radii, the near zone of FX_R04.14, without touching it. A body that moves counts as it moves: going round is measured against the body.
- **Unseen (FX_R10.02.09), how a guard detects:** the guards are computer ships (all of them, or those the goal names), flown by `Bots.computer` with their behaviour. A guard in play sees the player when the player is within the goal's `sight` of it, or within its `engineSight` while the engine or the afterburner burns, and no wall and no body stands on the straight line between them. A guard sees all round; it has no field of view. Seen, the goal fails; unseen, it holds as Protect does. The sight is the mission's to set, per goal: a tuning value for every mission would have changed the tuning format.

### Winning and losing (FX_R10.03)

- **Lost** when a required goal fails, when the player is out of the match (no life left), or when an event ends it lost.
- **Won** when every required goal is reached, or is one that holds, is judged and has no time limit; and at least one required goal is reached. Then the goals that hold are reached too.
- **The time limit**, the mission's or the rule set's, the shorter: when it is up the mission is won if no required goal is left that must happen, and lost otherwise. So a mission of goals that hold can be won by lasting.
- **An optional goal** neither holds back nor loses the mission.
- `SimEvent.MatchOver` tells of the end, with the player's team for a win and -1 for a loss; `WorldView.match()` gives the time left by the mission's limit.

### The triggers

- **start:** the first step. **time:** every so many seconds of the mission's time, or when a timer named runs out. **zone:** the player (an empty name), a computer ship or a loose object goes into or out of a zone; what is inside at the start has not gone in. **destroyed:** a loose object, container, mine, turret or computer ship of the name is destroyed. **hull:** the hull of the player, a computer ship or an object goes below a value, once each time it goes below; one destroyed has none. **pickup:** the player takes a pickup of the name, or any. **counter:** an action makes a counter equal a value. **goal:** a goal is reached or fails. **landed:** the player lands on a pad, wall or body of the name, or anywhere. **playerDestroyed:** the player's ship is destroyed. **speed:** the player in a zone reaches a speed, once each time. **shockwave:** the front of a shockwave comes to a zone in the step (the zone's nearest point, or its inside). **lost (FX_R10.04.37):** an object of the name, or any the mission needs (one a goal protects or a condition asks for), is destroyed, caught inside a body or gone beyond a soft edge.

### The conditions

- **counter** compared with a value (`<`, `<=`, `=`, `!=`, `>=`, `>`); **flag** set or cleared; **exists:** a computer ship in play, a loose object in the world, a pickup still lying; **has:** the player holds a pickup, carried or brought home; **time:** the mission's time compared with a value; **difficulty:** the level of difficulty played, from `MatchSetup.difficulty`.

### The actions

- **text, showGoal, setGoal:** told as `MissionText` and `GoalChanged`; a goal set reached or failed is settled as if it had happened. **send:** each ship of the group not in play comes in at its place, protected as a ship that comes back is, in the group's own slots; a ship of it still in play stays. **gravity:** a body's or gravity point's strength is multiplied by 0 (off) to 4; 1 is the level's. **orbit:** stops or starts a body's orbit; a body keeps its own time on its orbit, stopped while it stands, so its place is still a pure function of the tick (FX_R04.12) and it goes on from where it stood; the predicted path keeps it where it stands. **explode:** an explosion, which also hurts near its centre as a ship's blast does, or a shockwave that only pushes. **pickup:** give, which takes the pickup from where it lies and gives its contents, once, and holds it; or take, which holds it no more. **counter:** set or add, kept within ±1,000,000,000. **flag:** set, clear or toggle. **timer:** starts, or starts again. **camera, sound:** told as `CameraMoved` and `MissionSound` for the game to carry out. **checkpoint:** saves the mission's state (`MissionStatus.checkpoint`) and gives the player a place to come back at, pointing a way; a destroyed ship comes back there (FX_R10.09). **move:** a loose object, container or mine is moved to a place, at rest; a place in or touching a wall, inside a body or outside the field leaves it where it is. **turret:** a turret's team changes; it no longer aims at its new team's ships. **end:** won or lost.
- **What a checkpoint does not do:** a destroyed ship comes back there, but the mission's counters, flags, timers and goals do not go back to what was saved; the world does not either. The saved state is what the view shows and what FX_R11.28's test play from a checkpoint will start from. Whether the customer wants the mission's state to go back when the ship is destroyed is a question.

### Not built here, left for later parts of W7

- Doors (FX_R07.03.06) and the action that opens and closes them (FX_R10.04.24); cargo and the tether (FX_R07.03.12, FX_R04.24, FX_R06.04.08), the goal Deliver (FX_R10.02.04) and the trigger "a cargo is delivered" (FX_R10.04.06), and the cargo half of the condition "has" (FX_R10.04.17); mission objects that are put back (FX_R07.13, FX_R07.15).
- The editor's forms and test-play panel (FX_R01.11, FX_R11.11, .16, .19, .21, .28) and the rename half of FX_R10.12; the message board's typing effect (FX_R10.07); stars (FX_R10.10, FX_R13.06); campaigns and their saved progress (FX_R10.11); the map view (FX_R16.08); aerobatics points (FX_R13.05); the tutorial and the ten missions (FX_R02.16, FX_R09.16).

## Consequences

- **What the tests show** (`format`: `MissionFormatTest`; `sim`: `MissionGoalTest`, `MissionEventTest`, `MissionActionTest`, `MissionMatchTest`, `MissionChaosTest`):
  - the format: a file with every type read; a wrong value named with the file and the field; a field its type does not use refused; the two locks refused; each name looked up in the level by kind, and the look-up never throwing;
  - one test per goal type, per trigger, per condition and per action of this part; winning and losing; hidden goals; time and fuel limits; several conditions; once and every time; a delay; the match's check and its never throwing; determinism and the state sum.
- **The chaos run** (`MissionChaosTest`): three missions without a time limit, on a level of walls, a planet with a moon, asteroids, containers, pickups and computer ships, are played with random controls while explosions push everything about every half second and stones are thrown in every two; after every step the mission must not be locked: not still going with every required goal settled, a required goal failed or the player out; and no required goal to destroy or collect with fewer objects or pickups left than it needs. A failure names the seed. Four seeds of 45 s run with every commit, forty of 180 s in `slowTest`. Before the rule that only the player takes pickups, it found a lock in its first seed, after 86 steps: a computer ship took a crystal the mission needed.
- **Planted faults:** eighty faults were planted against the rules of this part, one at a time (in `Mission`, `Computers`, `Bodies`, `Turrets` and `World`): every goal, trigger, condition and action, winning and losing, hidden goals, the limits, once and every time, the delay, the state sum, and the two rules the chaos run asked for. Every one that changes what the system does failed at least one of the mission tests. Three were caught only after their tests were made stronger: a goal trigger that ignored "done" or "failed", a group sent again that brought back the ships still in play, and a sling that was not spoilt by touching the body. One changed nothing (counting an object destroyed only when it is lost: every destroyed object is lost). Which test catches which is in an addendum to come with the client part.
- **Not shown by a test:** that the game carries out the camera, the sound and the music (the game's part comes with the client); how a mission feels to fly. Only a person can judge whether missions are clear and fair.

## Questions for the customer

1. FX_R10.01 says the mission is stored in the level file. It is in a file of its own that names its level, so that a level can carry several missions and the level format stays as it is. May the requirement read so, or should missions move into the level file?
2. Should a destroyed ship that comes back at a checkpoint also take the mission back to the state saved there (counters, flags, timers, goals), or only its place, as built?
3. A destroy goal counts an object caught inside a body or gone beyond a soft edge as destroyed, so that it cannot lock. Is that wanted, or should such an object be put back (FX_R07.13, a later part) and the goal wait for it?
4. In a mission only the player takes pickups. Should computer ships take them, as they do in the duel and the waves, at the risk of a mission that can no longer be won?
5. A guard of the goal Unseen sees all round, at a sight the mission sets, farther when the engine burns. Should guards have a field of view in the way they point?

## Addendum, 2026-12-02: the client's part

What the game needs to show a mission, kept small; no interface in `clientcore.api` changed.

- **The shipped mission**, `missions/prov.json`, "Provuppdraget", on its own level `levels/uppdragsprov.json`, made for missions only: three crystals to bring home to a pad (required), a boulder at a lookout to destroy (required, hidden until the player reaches the lookout), a fuel store to spare, a gate to pass fast and a guard not to be seen by (optional). Its texts are in Swedish, as every shipped level's description is. It is a test of the system, not the tutorial or a campaign mission.
- **The game reads its missions at start** (`GameData.MISSIONS`): each with its level, what it names checked against the level (`MissionChecks.references`), and the match checked with the fighter under every rule set and every level of difficulty; a mission that cannot be played stops the game at start, naming its file, as a level does. A level made for missions is not checked alone.
- **The setup:** the mode Mission comes after the waves when the game has a mission; the level's row chooses the mission and is called "Uppdrag", the series' row chooses the level of difficulty, which is also how hard its computer ships fly, and the mission's briefing stands under the menu. The first seat that plays flies it, with what the mission starts it with; the other seats have nothing to choose.
- **The display (FX_R10.08):** the player's block shows the lives and the time left, the mission's latest text, and each goal shown, with a mark for required, optional, reached and failed, and how far a counted goal has come. The goals still to reach are ringed in the world and dotted on the radar, and the radar's arrow points to the nearest.
- **The camera (FX_R10.04.31, FX_R08.13)** goes to the place an event names for its seconds, and then back to the player. **A mission's sound** is played by its name when the game has a sound of that name; a change of music waits for the music of W9.
- **The results** say whether the mission was won or lost, and list the goals the player was shown.
- **A mission is not recorded yet:** a recording would need its header to name the mission and its difficulty, and its playback to set them up. That is left for a later part.
- **What the tests show** (`MissionGameTest`, `AudioTest`, `TextWalkTest`): the mode, the mission, its difficulty and briefing chosen in the setup; the first text, the goals with their marks and progress, a hidden goal not listed, the rings in the world and the dots on the radar, the camera at the planet for its three seconds and back with the player; a mission lost when its time is up, with its results; a mission's sound heard by its name and music not; and every new text reached in both languages by the walk, through a mission lost with a goal reached and one failed, and one won by an event.
- **Not shown by a test:** how it looks and sounds, and whether the shipped mission can be won by a person (no script plays it through yet). The probe images were not made again: no reference image has a mission.

## Addendum, 2026-12-02 (later): what the first reviews found, and the planted faults counted again

`arkitekturvakt` (`docs/waves/W7/arkitektur-uppdrag.md`) and `kravrevisor` (`docs/waves/W7/krav-uppdrag.md`) reviewed `573104e` and `ca438e5`.

**Done:**
- **`Simulations.check` threw on a null difficulty.** It is now a problem named `difficulty`, and a test shows it.
- **A mission given to a match of another mode** was ignored without a word; the check now names it.
- **Three rules were not shown by a test,** and a fault planted in each passed every test: Hold counting its time in all (a test now flies through a band and back), the guards an Unseen goal names (a test now has a computer ship that sees the player and is no guard), and a mission with two required goals not won by one (a test now shows it going on). Each fault is now caught.
- **A mission's sound the game lacks** is refused at start, naming the file and the action, rather than being silent; **the setup's levels of difficulty are the mission's** (a test asks that the two lists are one).
- **Smaller:** the sling's near zone is `SlingPassages`' own constant, not a copy; `MissionStatus.shownGoals` and `MissionDef.MODE`, which only tests used, are gone; `Computers.send` for a group returns nothing; the results list only the goals the player was shown; `granssnitt.md`'s status column names W7.
- **The view follows a mission's gravity:** `gravityAt`, `escapeSpeedAt`, `pullFrom` and `predictPath` count a body's or gravity point's changed strength, and a stopped body standing where it stopped. Their signatures are unchanged.

**Changed back:**
- **FX_R10.09 is in progress again,** not done: the saved state is shown and the ship comes back at the checkpoint, but whether the mission's state should go back too is question 2, and until it is answered the requirement is not shown whole.

**The planted faults, counted again.** The first count above was wrong: its script read test results left over from the fault before, and fifteen faults that did not compile (an unused method or variable is an error here) were counted as caught. They were planted again in a form that compiles, with the results cleared before each run. The list below is that count.

**Still open, or a note:**
- The checks of a mission (`MissionChecks`) and of a level (`LevelChecks`) each have their own walk over the numbers, with the same bounds; one shared walk is for a later part.
- The rings and dots of FX_R10.08 are counted in the test, not matched to their goals; how long the camera stays is not measured; of the objects an event may move, only a loose stone is moved in a test.

82 of 83 faults were caught; the one left changes nothing.

| Fault planted | Caught by |
|---|---|
| G.01 reach zone ignored | `MissionGoalTest.reachAsksForItsSpeedsAndALanding`, `MissionGoalTest.reachIsDoneInTheZoneAndWinsTheMission` |
| G.01 gate either way | `MissionGoalTest.reachIsAGatePassedTheWayItPointsOrAPadLandedOn` |
| G.01 landing not asked | `MissionGoalTest.reachAsksForItsSpeedsAndALanding` |
| G.01 speeds not asked | `MissionGoalTest.reachAsksForItsSpeedsAndALanding` |
| G.01 pad not asked | `MissionGoalTest.reachIsAGatePassedTheWayItPointsOrAPadLandedOn` |
| G.02 equivalent | not caught: it changes nothing, since every destroyed object is also lost |
| G.02 objects not counted (no lost either) | `MissionChaosTest.missionsPushedAboutAtRandomNeverLock`, `MissionGoalTest.anObjectToDestroyThatIsLostOtherwiseCountsAsDestroyed`, `MissionGoalTest.destroyIsDoneWhenTheObjectsNamedAreDestroyed` |
| G.02 lost not counted | `MissionGoalTest.anObjectToDestroyThatIsLostOtherwiseCountsAsDestroyed` |
| G.02 group not counted | `MissionGoalTest.destroyCountsTheShipsOfAGroup` |
| G.03 protect never fails | `MissionGoalTest.protectFailsWhenItsObjectIsDestroyedAndTheMissionIsLost`, `MissionGoalTest.protectKeptToTheEndIsReachedWhenTheMissionIsWon` |
| G.03 least hull ignored | `MissionGoalTest.protectKeptToTheEndIsReachedWhenTheMissionIsWon` |
| G.05 base ignored | `MissionGoalTest.collectWithABaseCountsOnlyWhatIsBroughtHome` |
| G.05 computer ships take pickups | `MissionChaosTest.missionsPushedAboutAtRandomNeverLock`, `MissionGoalTest.inAMissionOnlyThePlayerTakesPickups` |
| G.06 survive twice as long | `MissionEventTest.aGoalReachedOrFailedSetsAnEventOff`, `MissionGoalTest.aHiddenGoalIsNotJudgedUntilShownAndItsLimitsCountFromThen`, `MissionGoalTest.anOptionalGoalNeitherHoldsBackNorLosesTheMission`, `MissionGoalTest.protectKeptToTheEndIsReachedWhenTheMissionIsWon`, `MissionGoalTest.surviveIsDoneWhenItsTimeHasPassed` |
| G.07 hold counts outside | `MissionGoalTest.holdCountsTheTimeInTheZoneInAll` |
| G.08 speed never reached | `MissionGoalTest.aerobaticsIsASpeedReached` |
| G.08 laps not counted | `MissionGoalTest.aerobaticsCountsLapsRoundABody` |
| G.08 sling never | `MissionGoalTest.aerobaticsIsASlingPastABody` |
| G.08 sling touching allowed | `MissionGoalTest.aerobaticsIsASlingPastABody` |
| G.09 engine not seen farther | `MissionGoalTest.unseenFailsWhenAGuardSeesTheShipAndItsEngineIsSeenFarther` |
| G.09 walls do not hide | `MissionGoalTest.unseenFailsWhenAGuardSeesTheShipAndItsEngineIsSeenFarther` |
| G.09 unseen never fails | `MissionGoalTest.onlyTheGuardsTheGoalNamesKeepWatch`, `MissionGoalTest.unseenFailsWhenAGuardSeesTheShipAndItsEngineIsSeenFarther` |
| R.03 never won | `MissionActionTest.setAGoalReachedOrFailed`, `MissionGoalTest.anOptionalGoalNeitherHoldsBackNorLosesTheMission`, `MissionGoalTest.protectKeptToTheEndIsReachedWhenTheMissionIsWon`, `MissionGoalTest.reachIsDoneInTheZoneAndWinsTheMission`, `MissionGoalTest.surviveIsDoneWhenItsTimeHasPassed`, `MissionGoalTest.unseenWithATimeLimitIsReachedWhenTheTimeIsUpUnseen` |
| R.03 failure does not lose | `MissionActionTest.setAGoalReachedOrFailed`, `MissionChaosTest.missionsPushedAboutAtRandomNeverLock`, `MissionGoalTest.protectFailsWhenItsObjectIsDestroyedAndTheMissionIsLost`, `MissionGoalTest.unseenFailsWhenAGuardSeesTheShipAndItsEngineIsSeenFarther` |
| R.03 no lives does not lose | `MissionGoalTest.theMissionIsLostWhenThePlayerHasNoLifeLeft` |
| R.03 optional failing loses | `MissionEventTest.aGoalReachedOrFailedSetsAnEventOff`, `MissionGoalTest.anOptionalGoalNeitherHoldsBackNorLosesTheMission` |
| R.03 time up wins anyway | `MissionGoalTest.whenItsTimeIsUpTheMissionIsLostWithARequiredGoalStillToReach` |
| R.02 hidden goal judged | `MissionGoalTest.aHiddenGoalIsNotJudgedUntilShownAndItsLimitsCountFromThen` |
| R.02 time limit ignored | `MissionEventTest.aGoalReachedOrFailedSetsAnEventOff`, `MissionGoalTest.aGoalFailsWhenItsTimeOrItsFuelRunsOut`, `MissionGoalTest.anOptionalGoalNeitherHoldsBackNorLosesTheMission`, `MissionGoalTest.unseenWithATimeLimitIsReachedWhenTheTimeIsUpUnseen` |
| R.02 fuel limit ignored | `MissionGoalTest.aGoalFailsWhenItsTimeOrItsFuelRunsOut` |
| T.01 start late | `MissionActionTest.aCheckpointSavesTheMissionAndTheShipComesBackThere`, `MissionActionTest.anObjectIsMovedToAPlaceAtRestUnlessThePlaceIsInAWall`, `MissionActionTest.endTheMissionWonOrLost`, `MissionActionTest.moveTheCameraIsToldWithThePlaceAndTheTime`, `MissionActionTest.playASoundOrChangeTheMusicIsTold`, `MissionActionTest.showTextToldWithItsWords`, `MissionEventTest.aShockwaveReachingAZoneSetsAnEventOff`, `MissionEventTest.aTimerStartedByAnEventRunsOutAfterItsTime`, `MissionEventTest.anEventWithADelayDoesItsActionsAfterIt`, `MissionEventTest.startHappensInTheFirstStepOnly` |
| T.02 time off by one | `MissionActionTest.aBodysOrbitIsStoppedAndStartedFromWhereItStood`, `MissionActionTest.aCounterIsSetOrAddedToAndAFlagSetClearedOrToggled`, `MissionActionTest.aGravitySourceIsTurnedOffUpAndOn`, `MissionActionTest.aPickupIsGivenAndTakenAway`, `MissionActionTest.showOrHideAGoalChangesTheGoalsShown`, `MissionEventTest.aCounterComparedWithAValueHoldsOrNot`, `MissionEventTest.aCounterReachingAValueSetsAnEventOffInTheSameStep`, `MissionEventTest.aFlagSetHoldsOnlyOnceAnEventHasSetIt`, `MissionEventTest.aTimeHappensEveryTimeItHasPassedOrOnlyOnce`, `MissionEventTest.anObjectStillThereHoldsUntilItIsGone`, `MissionEventTest.everyConditionMustHoldAndASpentEventWaitsNoMore`, `MissionEventTest.thePlayerHoldingAPickupHolds`, `MissionEventTest.theTimeBeforeOrAfterALimitHolds`, `MissionGoalTest.aHiddenGoalIsNotJudgedUntilShownAndItsLimitsCountFromThen`, `MissionMatchTest.theMissionsStateIsPartOfTheStateSum` |
| T.02 timer never rings | `MissionEventTest.aTimerStartedByAnEventRunsOutAfterItsTime` |
| T.03 enter and leave swapped | `MissionEventTest.aShipGoingIntoAZoneAndAnObjectLeavingOneSetEventsOff` |
| T.04 destroyed never | `MissionActionTest.sendInAGroupBringsItsShipsInAndOnlyThoseNotInPlay`, `MissionEventTest.anObjectDestroyedSetsAnEventOff` |
| T.05 hull above | `MissionEventTest.aHullGoingBelowALimitSetsAnEventOffOnce` |
| T.07 any pickup | `MissionEventTest.aPickupTakenSetsAnEventOff` |
| T.08 counter any value | `MissionEventTest.aCounterReachingAValueSetsAnEventOffInTheSameStep` |
| T.09 goal either way | `MissionEventTest.aGoalReachedOrFailedSetsAnEventOff` |
| T.10 any surface | `MissionEventTest.thePlayerLandingSetsAnEventOff` |
| T.11 other ships | `MissionEventTest.thePlayerDestroyedSetsAnEventOff` |
| T.12 any speed | `MissionEventTest.aSpeedReachedInAZoneSetsAnEventOff` |
| T.13 every step | `MissionEventTest.aShockwaveReachingAZoneSetsAnEventOff` |
| T.37 never lost | `MissionEventTest.anObjectCaughtInABodyOrBeyondASoftEdgeIsLost`, `MissionEventTest.anObjectTheMissionNeedsLostSetsAnEventOff` |
| T.37 soft edge not lost | `MissionEventTest.anObjectCaughtInABodyOrBeyondASoftEdgeIsLost`, `MissionGoalTest.anObjectToDestroyThatIsLostOtherwiseCountsAsDestroyed` |
| C.14 compare | `MissionEventTest.aCounterComparedWithAValueHoldsOrNot`, `MissionEventTest.theTimeBeforeOrAfterALimitHolds` |
| C.15 flag inverted | `MissionEventTest.aFlagSetHoldsOnlyOnceAnEventHasSetIt`, `MissionEventTest.everyConditionMustHoldAndASpentEventWaitsNoMore` |
| C.16 always there | `MissionEventTest.anObjectStillThereHoldsUntilItIsGone` |
| C.17 always held | `MissionActionTest.aPickupIsGivenAndTakenAway`, `MissionEventTest.thePlayerHoldingAPickupHolds` |
| C.18 time late | `MissionEventTest.theTimeBeforeOrAfterALimitHolds` |
| C.19 any difficulty | `MissionEventTest.theLevelOfDifficultyHoldsWhenItIsTheOnePlayed` |
| E one condition enough | `MissionEventTest.everyConditionMustHoldAndASpentEventWaitsNoMore` |
| E once is every time | `MissionActionTest.aCounterIsSetOrAddedToAndAFlagSetClearedOrToggled`, `MissionActionTest.sendInAGroupBringsItsShipsInAndOnlyThoseNotInPlay`, `MissionEventTest.aTimeHappensEveryTimeItHasPassedOrOnlyOnce`, `MissionEventTest.everyConditionMustHoldAndASpentEventWaitsNoMore` |
| E delay ignored | `MissionActionTest.sendInAGroupBringsItsShipsInAndOnlyThoseNotInPlay`, `MissionEventTest.anEventWithADelayDoesItsActionsAfterIt` |
| E actions go on after the end | `MissionActionTest.theActionsOfAnEventAreDoneInOrderAndStopWhenOneEndsTheMission` |
| A.20 no words | `MissionActionTest.showTextToldWithItsWords` |
| A.21 show ignored | `MissionActionTest.showOrHideAGoalChangesTheGoalsShown`, `MissionGoalTest.aHiddenGoalIsNotJudgedUntilShownAndItsLimitsCountFromThen` |
| A.22 set ignored | `MissionActionTest.setAGoalReachedOrFailed` |
| A.23 send ignored | `MissionActionTest.sendInAGroupBringsItsShipsInAndOnlyThoseNotInPlay`, `MissionGoalTest.destroyCountsTheShipsOfAGroup` |
| A.23 sends ships in play again | `MissionActionTest.sendInAGroupBringsItsShipsInAndOnlyThoseNotInPlay` |
| A.25 body strength ignored | `MissionActionTest.aGravitySourceIsTurnedOffUpAndOn` |
| A.25 point strength ignored | `MissionActionTest.aGravitySourceIsTurnedOffUpAndOn` |
| A.26 orbit not stopped | `MissionActionTest.aBodysOrbitIsStoppedAndStartedFromWhereItStood` |
| A.26 restart jumps | `MissionActionTest.aBodysOrbitIsStoppedAndStartedFromWhereItStood` |
| A.27 wave hurts | `MissionActionTest.anExplosionHurtsNearItsCentreAndAShockwaveOnlyPushes` |
| A.28 take ignored | `MissionActionTest.aPickupIsGivenAndTakenAway` |
| A.28 give gives nothing | `MissionActionTest.aPickupIsGivenAndTakenAway` |
| A.29 add is set | `MissionActionTest.aCounterIsSetOrAddedToAndAFlagSetClearedOrToggled`, `MissionActionTest.aPickupIsGivenAndTakenAway`, `MissionActionTest.theActionsOfAnEventAreDoneInOrderAndStopWhenOneEndsTheMission`, `MissionEventTest.aCounterComparedWithAValueHoldsOrNot`, `MissionEventTest.aCounterReachingAValueSetsAnEventOffInTheSameStep` |
| A.29 toggle is set | `MissionActionTest.aCounterIsSetOrAddedToAndAFlagSetClearedOrToggled` |
| A.30 timer short | `MissionEventTest.aTimerStartedByAnEventRunsOutAfterItsTime` |
| A.31 camera swapped | `MissionActionTest.moveTheCameraIsToldWithThePlaceAndTheTime` |
| A.32 music inverted | `MissionActionTest.playASoundOrChangeTheMusicIsTold` |
| A.33 no place to come back | `MissionActionTest.aCheckpointSavesTheMissionAndTheShipComesBackThere` |
| A.33 nothing saved | `MissionActionTest.aCheckpointSavesTheMissionAndTheShipComesBackThere` |
| A.34 moved keeps its speed | `MissionActionTest.anObjectIsMovedToAPlaceAtRestUnlessThePlaceIsInAWall` |
| A.34 moved into a wall | `MissionActionTest.anObjectIsMovedToAPlaceAtRestUnlessThePlaceIsInAWall` |
| A.35 team kept | `MissionActionTest.aTurretChangesTeamAndSparesItsNewTeam` |
| A.35 aim ignores new team | `MissionActionTest.aTurretChangesTeamAndSparesItsNewTeam` |
| A.36 won is lost | `MissionActionTest.endTheMissionWonOrLost` |
| 13 state not summed | `MissionMatchTest.theMissionsStateIsPartOfTheStateSum` |
| G.07 hold starts over on each entry | `MissionGoalTest.holdCountsTheTimeInTheZoneInAll` |
| G.09 every computer ship a guard | `MissionGoalTest.onlyTheGuardsTheGoalNamesKeepWatch` |
| R.03 won by any one required goal | `MissionGoalTest.oneRequiredGoalReachedOfTwoDoesNotWinTheMission` |

## Addendum, 2026-12-03: the mode Mission is level format 7's

Where this note says that the mode `mission` was added to level format 6, that no longer holds: W6's gate froze level format 6 without it (`0069`). The mode `mission` is a value of level format 7. A file of version 6 that names it is refused, and `LevelV6ToV7` gives a version 6 file nothing else (`0072`, addendum 2026-12-03). The shipped level made for missions, `levels/uppdragsprov.json`, and the mission tests' level are now written in version 7. The mission format 1 is not affected.

## Addendum, 2026-12-03 (later): the shipped mission is a test file

`missions/prov.json` and its level `levels/uppdragsprov.json` are no longer shipped: the game ships a tutorial and a campaign (`0073`), and Provuppdraget is a test file in the test kit, which the tests of this note play under the same path. `GameData.MISSIONS` is gone: the game reads the missions its campaigns list. "Whether the shipped mission can be won by a person (no script plays it through yet)" no longer stands for what ships: a script plays every shipped mission through.

## Addendum, 2026-12-03 (later still): what the independent audit found in the mission lines, and what was done

The independent audit of the requirements (`docs/waves/W7/krav-oberoende-b.md`) planted a fault or more in each line of chapter 10 and dropped each rule of the format's check of a mission, one at a time. It found no obstacle. Of what it found, three defects and three notes are this note's:

- **"Spelaren" was not shown** (FX_R10.04.10, FX_R10.04.11): each test had the player's ship alone, so a trigger set off by any ship landing, or any ship destroyed, passed.
- **Read by name was not shown** (FX_R10.05, FX_R10.04.08, FX_R10.04.14): the counter or timer an event read was always the first or the only one, so a trigger set off by any counter reaching the value, a condition that read the first counter, and a timer that told of the first timer each passed.
- **The format's check had no refused case for most rules:** 34 of the 41 rules dropped passed every test. Two of them guard a place in the simulation's lists that is -1 for a name the mission lacks (a condition's counter, an action's counter).
- **Notes:** a goal's least speed shown only by tests that do not cite it; "which one" not told apart where a test had one thing (an object destroyed, a group sent, a needed object lost, several protected objects, a turret's team); and choices no test took (a flag asked for cleared, a gravity point turned up or on again, a counter set when it is not 0, a hidden goal's fuel limit).

**No code of the simulation or the format changed.** Every fault was planted in code that is right: the simulation asks for the player's slot, looks a counter, a flag and a timer up by the name the event holds, and the check has the rules. What was missing was a test that tells a right game from a wrong one. Only tests were added, so the simulation's behaviour is what it was; the lab was not run for this.

**Tests added:**

- *The player, and no other ship* (`MissionEventTest`): `aComputerShipLandingSetsNoEventOffThatWaitsForThePlayerToLand` (the player lands on its pad, a computer ship later on another; the events of the player's pad and of any surface happen once, at the player's landing, and the event of the other pad never); `aComputerShipDestroyedSetsNoEventOffThatWaitsForThePlayerToBe` (both fall on a deadly floor, the computer's ship first; the event happens at the player's loss only).
- *Read by name* (`MissionEventTest`): `ofTwoCountersAnEventWaitsForTheValueOfTheOneItNames`, `ofTwoCountersAConditionReadsTheOneItNames`, `ofTwoTimersEachRunsItsOwnTimeAndSetsOffTheEventThatNamesIt`; and `MissionActionTest.aCounterSetTakesTheValueWhateverItHeldAndOnlyTheCounterNamed`. In each the one read is not the first of the mission's list.
- *Which one* : `MissionEventTest.ofTwoObjectsDestroyedEachSetsOffOnlyTheEventThatNamesIt`, `ofTwoObjectsTheMissionNeedsAnEventThatNamesOneWaitsForThatOne`; `MissionActionTest.ofTwoGroupsOnlyTheOneSentComesIn`, `aTurretMovedToAThirdTeamIsOfThatTeamAndStillFiresAtThePlayer`; `MissionGoalTest.protectFailsWhenAnyOfItsObjectsGoesBelowTheLeastHull`.
- *Choices not taken before:* `MissionEventTest.aFlagAskedForClearedHoldsUntilAnEventSetsIt`; `MissionActionTest.aGravityPointIsTurnedOffUpAndOnAgain`; `MissionGoalTest.aHiddenGoalsFuelLimitCountsTheFuelBurntSinceItWasShown`; and a ship too slow for a goal's least speed in `MissionGoalTest.reachAsksForItsSpeedsAndALanding`.
- *The check, a rule at a time* (`MissionFormatTest.eachRuleOfTheCheckOfAMissionsPartsRefusesItsOwnCaseAndNamesTheField`): a table of 86 rows, one for each rule of the check of a goal (25), a trigger and an event's delay (16), a condition (11) and an action (34). Each row changes the sample mission, which the check lets through, in one part, and the refusal must begin with the file and that rule's field and words. A rule dropped lets its row's mission through; a rule that answers for another's case gives other words.
- *A name of its own the mission lacks is never played* (`MissionMatchTest.aCounterFlagOrTimerTheMissionLacksIsListedByTheCheckAndNeverPlayed`): for a counter, a flag and a timer named by a trigger, a condition and an action, `Simulations.check` lists the format's refusal as its one problem and throws nothing, and `Simulations.create` refuses the match with those words. The simulation's look-up of a name the mission lacks is so never reached.

**Planted again.** Each fault of the audit that passed was planted again, alone, with the audit's own text (`spec_sim1.py`, `spec_fmt.py`), the named tests run, and the file put back: 15 faults of the simulation against the mission tests of `sim`, and the 41 rules of the check with the one the audit could not compile, 42 in all, against `MissionFormatTest` and `MissionMatchTest`. **All 57 are caught.**

| Fault | Where | Caught by |
|---|---|---|
| any ship landing sets the event off | `Mission.triggered`, landed | `MissionEventTest.aComputerShipLandingSetsNoEventOffThatWaitsForThePlayerToLand` |
| any ship destroyed sets the event off | `Mission.triggered`, player destroyed | `MissionEventTest.aComputerShipDestroyedSetsNoEventOffThatWaitsForThePlayerToBe` |
| any counter reaching the value | `Mission.answers` | `MissionEventTest.ofTwoCountersAnEventWaitsForTheValueOfTheOneItNames` |
| a condition reads the first counter | `Mission.holds` | `MissionEventTest.ofTwoCountersAConditionReadsTheOneItNames` |
| a timer that runs out tells of the first timer | `Mission.countTimers` | `MissionEventTest.ofTwoTimersEachRunsItsOwnTimeAndSetsOffTheEventThatNamesIt` |
| any object destroyed sets the event off | `Mission.triggered`, destroyed | `MissionEventTest.ofTwoObjectsDestroyedEachSetsOffOnlyTheEventThatNamesIt` |
| a trigger that names one object set off by any needed object lost | `Mission.triggered`, lost | `MissionEventTest.ofTwoObjectsTheMissionNeedsAnEventThatNamesOneWaitsForThatOne` |
| a flag asked for cleared always holds | `Mission.holds` | `MissionEventTest.aFlagAskedForClearedHoldsUntilAnEventSetsIt` |
| every group's ships sent | `Computers.send` | `MissionActionTest.ofTwoGroupsOnlyTheOneSentComesIn` |
| a gravity point only ever turned off | `Mission.act`, gravity | `MissionActionTest.aGravityPointIsTurnedOffUpAndOnAgain` |
| "set" adds to the counter | `Mission.act`, counter | `MissionActionTest.aCounterSetTakesTheValueWhateverItHeldAndOnlyTheCounterNamed` |
| a turret always moved to team 0 | `Mission.act`, turret | `MissionActionTest.aTurretMovedToAThirdTeamIsOfThatTeamAndStillFiresAtThePlayer` |
| only the first protected object's hull judged | `Mission`, protect | `MissionGoalTest.protectFailsWhenAnyOfItsObjectsGoesBelowTheLeastHull` |
| a hidden goal's fuel counted from the start | `Mission.judgeGoals` | `MissionGoalTest.aHiddenGoalsFuelLimitCountsTheFuelBurntSinceItWasShown` |
| a goal's least speed ignored | `Mission`, reach | `MissionGoalTest.reachAsksForItsSpeedsAndALanding` |
| each of 42 rules of the check dropped (goals 10, triggers 9, conditions 6, actions 17) | `MissionChecks.Structure` | `MissionFormatTest.eachRuleOfTheCheckOfAMissionsPartsRefusesItsOwnCaseAndNamesTheField`, each; four also by `aValueWithNoMeaningIsNamedWithTheFileAndTheField`, as before; the five that guard a counter's or a flag's name also by `MissionMatchTest.aCounterFlagOrTimerTheMissionLacksIsListedByTheCheckAndNeverPlayed` |

**Requirements.** FX_R10.04.08, FX_R10.04.10, FX_R10.04.11, FX_R10.04.14 and FX_R10.05, set back to `pågår` after the audit, are `klar` again: each has a test in which another ship, counter or timer is there to be taken for the one named, and is not.

**Tags removed** (the audit's note 8), from tests that show no clause of the requirement: FX_R07.03.06, FX_R07.03.12 and FX_R07.15 from `FormatsTest.aLevelOfVersionSixGetsNoDoorsNorCargoAndNothingAnchoredOrPutBack`, and FX_R04.24 from `FormatsTest.aTuningFileFromWaveSixGetsTheTethersAndTheCargosValues`: both show what an old file gets (FX_R11.14), not a door, a cargo, an anchored object or a tether. Each of the four keeps the tests that play it.

**Not done here:** the editor's side of the audit is `0071`'s addendum of the same day.

## Addendum, 2026-12-03: the second audit, the mission lines

The second requirements audit at the W7 gate (`docs/waves/W7/krav-runda-2.md`) planted ten new faults in the mission lines that passed every test: its defects D4, D5 and D6 and its note 3. **No code of the simulation changed.** Every fault was planted in code that is right; what was missing was a test that tells a right game from a wrong one. Only tests were added, all in `MissionEventTest`, so the simulation's behaviour is what it was: the lab was not run for this, and no reference sum moved.

- **"A counter reaches a value" (FX_R10.04.08, D4).** The triggers' line above decides it: "an action makes a counter equal a value". The way there does not matter: counted up, counted down or set. Shown now for the two ways no test took:
  - `aCounterCountedDownToAValueSetsTheEventOffThatWaitsForIt`: three at the start and one fewer each half second; the event for 2 happens at the first half second and the event for 0 at a second and a half, and not at the start, when the counter was 0 without an action having made it so;
  - `aCounterSetToAValueFromBelowOrFromAboveSetsTheEventOffThatWaitsForIt`: one counter set from 0 to 5 and one from 9 to 5, each setting off its own event in the step it is set.
- **"The player lands" (FX_R10.04.10, D5).** The triggers' line above says "on a pad, wall or body of the name, or anywhere". Shown now on a body: `thePlayerLandingOnABodySetsOffTheEventThatNamesTheBodyAndTheOneForAnySurface`. The planet is not the level's first body, and the event that names the other body does not happen.
  - **A ship does not land on a loose object.** `Landing` lands a ship on a wall, which a pad is, or on a body; a ship that meets a loose object bounces off it (`LooseCollisions`). There is no such landing for an event to wait for, and so no test of one. The audit's fault, "only a landing on a wall counts", is caught by the landing on the body.
- **The second time (FX_R10.04.10, FX_R10.04.11, D5).** What holds today: an event that happens every time is set off by each landing and by each loss of the player, and one that happens once by the first only.
  - `thePlayerLandingASecondTimeSetsOffAgainAnEventThatHappensEveryTime`: the ship lifts off the planet with a short burn and the planet takes it down again.
  - `thePlayerDestroyedASecondTimeSetsOffAgainAnEventThatHappensEveryTime`: a deadly floor, and the ship back at its start point in between.
  - Each test cites its trigger's requirement only. "Varje gång" is FX_R10.04's, which stays `pågår`; it is not cited on these two, and nothing here sets it done.
- **The six comparisons (FX_R10.04.14, D6).** `eachOfTheSixComparisonsHoldsOnItsOwnSideOfTheValueAndAtItOrNot`: a counter that is 1, 2, 3, 4 and 5 at five half seconds, and six events that ask it against 3, one for each of `<`, `<=`, `=`, `!=`, `>=` and `>`. Each happens at exactly the half seconds where its comparison holds, so each is played below the value, at it and above it.
- **A timer started while it runs (FX_R10.05, note 3).** The actions' line above says "starts, or starts again" and no more. **Nothing is decided here.** What the code does today is shown by `aTimerStartedWhileItRunsStartsItsTimeAgainAndRingsOnceWhenThatIsOut`: the timer takes the new time whole, from the step of the action; it rings neither at once nor when the time it was first given is out; it rings once, when the new time is out. Whether that is wanted is question 6.

**Question for the customer, 6** (after the five above). An event starts a timer that is already running. Today the timer starts its time again from then and what was left is forgotten: a timer of a second, started again at half a second, rings once, at a second and a half. Is that wanted, or should a running timer be left to run out, or ring before it starts again?

**Planted again.** Each of the ten with the audit's own text (its `sim1.py`), alone, `:sim:test --tests '*MissionEventTest*'` run, and the file put back by writing its text again. **All ten are caught.**

| The audit's fault | Where | Caught by |
|---|---|---|
| S08b no word of a counter that comes down to the value | `Mission.act`, counter | `MissionEventTest.aCounterCountedDownToAValueSetsTheEventOffThatWaitsForIt`, and `aCounterSetToAValueFromBelowOrFromAboveSetsTheEventOffThatWaitsForIt` |
| S08c no word of a counter set to the value | `Mission.act`, counter | `MissionEventTest.aCounterSetToAValueFromBelowOrFromAboveSetsTheEventOffThatWaitsForIt` |
| S10a only a landing on a wall counts | `Mission.triggered`, landed | `MissionEventTest.thePlayerLandingOnABodySetsOffTheEventThatNamesTheBodyAndTheOneForAnySurface`, and `thePlayerLandingASecondTimeSetsOffAgainAnEventThatHappensEveryTime` |
| S10b only the first landing of the match | `Mission.triggered`, landed | `MissionEventTest.thePlayerLandingASecondTimeSetsOffAgainAnEventThatHappensEveryTime` |
| S11a only the first loss of the match | `Mission.triggered`, player destroyed | `MissionEventTest.thePlayerDestroyedASecondTimeSetsOffAgainAnEventThatHappensEveryTime` |
| S14b `!=` taken as `=` | `Mission.compare` | `MissionEventTest.eachOfTheSixComparisonsHoldsOnItsOwnSideOfTheValueAndAtItOrNot` |
| S14c `>` taken as `>=` | `Mission.compare` | the same |
| S14d `<=` taken as `<` | `Mission.compare` | the same |
| S05b a running timer is not started again | `Mission.act`, timer | `MissionEventTest.aTimerStartedWhileItRunsStartsItsTimeAgainAndRingsOnceWhenThatIsOut` |
| S05c a timer started again rings at once | `Mission.act`, timer | the same |

**Requirements.** FX_R10.04.08, FX_R10.04.10, FX_R10.04.11, FX_R10.04.14 and FX_R10.05 were `klar` and stay so; the audit judged each shown as its text reads. FX_R10.04 stays `pågår`.

**Elsewhere.** The landing on a moving body (D8) is in `0070`'s addendum of the same day, the put-back (note 4) in `0068`'s, the play side in `0070` and `0078`, and the editor's side in `0071` and `0074`.

## Addendum, 2026-12-04: the third audit, round 2's note 9 in the mission lines (FX_R10.04.11, FX_R10.05)

The third requirements audit at the W7 gate (`docs/waves/W7/krav-runda-3.md`, section 5) found two faults of round 2's note 9 in the mission lines still caught only by tests that cite another requirement. Each was planted again in a form of my own, alone, with all of `:sim:test` run, and the file put back.

- **S11b, "the player is destroyed" set off only by a loss against a wall** (`Mission.triggered`): passed all of `:sim:test`. Every test of FX_R10.04.11 lost the player on a deadly floor. Added, `MissionEventTest.thePlayerLostInADamagingZoneSetsTheEventOffAsALossAgainstAWallDoes` (FX_R10.04.11): no wall is deadly and nothing falls; the player hangs in a zone that burns 400 a second. The ship is lost once, told as lost to the zone, and the event happens in the step of the loss.
- **S05a, the flag action writes the first flag of the mission** (`Mission.act`): caught only by `everyConditionMustHoldAndASpentEventWaitsNoMore`, which cites FX_R10.04. Added, `MissionEventTest.ofTwoFlagsEachActionChangesTheOneItNamesAndAConditionReadsTheOneItNames` (FX_R10.05), beside the tests of two counters and two timers: of the flags `still` and `f`, `f` is set at a second, toggled off at two and on again at three. The event that asks for `f` set happens at 1, 1.5, 3 and 3.5 s; the one that asks for `still` set never; the one that asks for it clear at each second; at the end `f` is set and `still` is not.

With the two tests in place, both faults are caught by them: S11b by the first, S05a by the second and by the test of FX_R10.04 as before. **No code of the simulation changed;** the lab was not run, and no reference sum moved.

The same audit's goals on the screen (FX_R10.08) are this note's next addendum; the editor's side of round 2's notes is `0071`'s.

## Addendum, 2026-12-04: the third audit, the goals on the screen (FX_R10.08)

The third requirements audit at the W7 gate (`docs/waves/W7/krav-runda-3.md`, D3) found FX_R10.08 still partly shown: a goal reached listed as pending on the display (G08a) and in the results (G08d), a crystal taken keeping its marks (G08b), and the place a cargo is to be left at unmarked (G08c) each passed every test; and the shipped kinds deliver, hold and aerobatics had no test that reads a mark. As in `0070`'s addendum of the same day, **the test is written from the requirement's clauses and the kinds the format and the shipped missions have**, not from the list of faults.

Clauses: (1) the current goals are shown on the screen: each goal the player is shown, in the mission's order, none that is hidden, pending with its count, reached or failed told so, on the display and in the results; (2) marked in the world; (3) marked on the radar. The map's rings (FX_R16.08) are read with them.

Kinds: every goal type of the format (reach, destroy, protect, deliver, collect, survive, hold, aerobatics, unseen) and a goal to destroy a group; every state (hidden, shown and pending, reached, failed; hidden then shown); required and optional; for the places a gate, a zone and a pad; for the objects a loose object, a turret, a computer ship by its name, a container, a mine, a cargo and the ships of a group; a body to fly round and one to sling round; and the world changing under a pending goal: a crystal taken, objects and ships destroyed, a group sent in after its goal is shown.

- `GoalPicture` says the table once: which line each state gives, and which places each type marks while it is shown and pending, and none otherwise. It reads the display's goal lines, the rings in the world (placed by the radar's frame of the view), the dots on the radar and the rings on the map.
- `GoalKindsTest.everyKindOfGoalIsListedAndMarkedWhileShownAndPendingAndToldReachedOrFailedWithoutAMark` (FX_R10.08, FX_R16.08): a level and two missions made in the test, with a goal of each kind, all hidden at the start, besides one always shown and one never shown. Events open a door, show the goals one by one, send a group in, take a crystal and blow up a boulder (whose blast throws the guard named by the goal to destroy against the roof), let the first ship of the group burn in a zone it guards, and settle the goals one by one: reached in the one mission, which is won, failed in the other, where they are optional, which is lost. After each event the screen is read whole and compared with the table, and the map with it; the results list each goal shown as it ended. The places of the kinds that stand still are asserted as the level has them, and the counts of the goals counted.
- `ShippedGoalsOnScreenTest` (FX_R10.08, FX_R16.08), on the shipped files through the game's menus and each mission's scripted pilot, reading the screen three times a second and the map in the frame after: `inTheTutorialEachStepsGoalIsListedAndMarkedWhenItIsShownTheHoldAndTheLapsAmongThem` (hidden, then pending and marked, then reached, the hold and the laps among them); `inKometenTheCargoIsMarkedWhereItIsCarriedAndTheMapHasTheCometsOrbitRoundItsFixedPoint` (the goal to deliver marks its cargo and the place to leave it, and the cargo's mark goes with it; the comet's orbit on the map round its fixed point); `inSamlarenEachCrystalTakenLosesItsMarkWhileTheGoalWaitsForTheRest`. The goals are found by their type, not their place in the file.

**A fault in the game, and its fix.** The test fails on the game as it was (X08f below, the fix taken back): **a goal to destroy a group put no mark in the world, on the radar or on the map**, since `MissionMarks` marked the objects a goal names and not the ships of its group. It now marks each ship of the group that is in play, where it is, until it is destroyed (`MissionMarks.group`). No shipped mission has such a goal; the format has.

**Planted**, each alone; the five new test classes of `0070`'s addendum run, and the file put back by writing its text again. **All are caught.** Those marked * were written by the builder who began this work and planted again here against the finished tests; one form that the compiler refused (an unused method) was written again so that it compiles.

| Fault | Where | Caught by |
|---|---|---|
| G08a (audit) a goal reached listed as pending on the display | `GameView.goalLines` | `GoalKindsTest`, the three of `ShippedGoalsOnScreenTest` |
| G08d (audit) the same in the results | `GameFlow`, the results' lines | `GoalKindsTest`, the three of `ShippedGoalsOnScreenTest` |
| G08b (audit) the marks of a goal to collect are the level's pickups, not those left | `MissionMarks.of` | `GoalKindsTest`, `ShippedGoalsOnScreenTest` (Samlaren) |
| G08c (audit) a goal to deliver marks its cargo and not its place | `MissionMarks.of` | `GoalKindsTest`, `ShippedGoalsOnScreenTest` (Kometen) |
| N08a* a hidden goal listed on the display | `GameView.goalLines` | `GoalKindsTest`, `ShippedGoalsOnScreenTest` |
| N08b* a failed goal keeps its marks | `MissionMarks.of` | `GoalKindsTest` |
| N08c* an aerobatics goal marks the body to fly round and not the one to sling round | `MissionMarks.of` | `GoalKindsTest` |
| N08d* a hold goal's place not marked | `MissionMarks.of` | `GoalKindsTest`, `ShippedGoalsOnScreenTest` (the tutorial) |
| N08k* of several objects named, only the first marked | `MissionMarks.of` | `GoalKindsTest` |
| N08m* a goal's pad not marked | `MissionMarks.place` | `GoalKindsTest` |
| N08r* the radar dots the first place only | `Radar` | `GoalKindsTest`, `ShippedGoalsOnScreenTest` |
| N08g* the results list a failed goal as pending | `GameFlow`, the results' lines | `GoalKindsTest` |
| N08q* the ships of a group marked whether in play or not | `MissionMarks.group` | `GoalKindsTest` |
| N08h* a counted goal's count left out while it is nought | `GameView.goalLines` | `GoalKindsTest`, the three of `ShippedGoalsOnScreenTest` |
| X08f a goal to destroy a group marks none of its ships (the fix taken back) | `MissionMarks.of` | `GoalKindsTest` |
| N08n a computer ship named by a goal is still marked after it is destroyed | `MissionMarks.object` | `GoalKindsTest` |
| N08o optional goals listed and not marked | `MissionMarks.of` | `GoalKindsTest`, `ShippedGoalsOnScreenTest` (Samlaren) |
| N08x the world rings the first place only | `MissionMarks.draw` | `GoalKindsTest`, `ShippedGoalsOnScreenTest` |

**Requirements.** FX_R10.08 is `klar` again: each clause over each kind above. **Not shown by a test**, and for the gate's human check: that the list, the rings and the dots are seen and understood while flying. No image was looked at or changed for this.
