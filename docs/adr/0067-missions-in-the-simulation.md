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
