# 0068 Doors, cargo, the tether and objects put back

**Status:** in force. 2026-12-02. Wave W7, second part: the physical objects missions need. Written in English at the customer's request. This note decides the doors; the rest of the part comes in its addenda, as it is built. Its fields of the level format move to level format 7 in a later slice (ADR 0069; see the last addendum).

## Context

ADR 0067 built the mission system and left out what needs new objects in the world: doors and locks (FX_R07.03.06) and the action that opens and closes them (FX_R10.04.24); cargo (FX_R07.03.12) and the tether (FX_R04.24, FX_R06.04.08), with the goal Deliver (FX_R10.02.04), the trigger "a cargo is delivered" (FX_R10.04.06) and the cargo half of the condition "has" (FX_R10.04.17); and objects that a mode or mission needs, put back where they started (FX_R07.13), with the properties anchored and resets (FX_R07.15). The level format 6 is not frozen yet, and the mission format 1 is new in this wave; both grow here.

## Doors (FX_R07.03.06, FX_R10.04.24)

Changes: `format.api` gets `DoorDef`, and `LevelDef` the list `doors`, last; a constructor with the fields of W6 is kept. `MissionDef.Action.DOOR` is a new action; `MissionChecks` checks it. `sim.api` gets `DoorState` and `WorldView.doorCount()` and `door(int)`; `WorldView.walls()` no longer lists what moves. `editorcore.api` gets `ObjectKind.DOOR`; `clientcore.api` gets `EditorSession.Tool.DOOR`.

- **What a door is.** A straight slab of wall from a frame end (`x`, `y`) to a far end (`toX`, `toY`), `width` thick, of the standard material. Its state is open or closed, as the level starts it (`open`), and its speed is how fast its end moves (`speed`, e/s). The requirement names these two properties; nothing else is stored.
- **How it moves.** Opening, the slab draws back into its frame end until nothing is left of it; closing, it comes out again to its far end. A sliding slab would need a wall to slide into; one that draws back into its frame needs none, and reads the same in play. A door that is fully open has no edges at all: nothing touches a frame end of zero length.
- **It never closes on anything.** A closing door stops while a ship or a loose object would lie in the place it comes out to, deeper than a millionth of an e, and goes on when the way is clear. Something resting against its side does not hold it. So nothing is ever caught inside a door (FX_R04.19) and a door never crushes; FX_R04.28's crushing stays the moving bodies'. A ship landed on or against a door that opens lets go and falls.
- **In the simulation.** A door is four wall edges that change as it moves, the last edges of the wall grid (`Walls`), listed in every cell of the box round the door closed, so that every query that finds walls finds the door as far as it is out: ships, loose objects, shots, turrets' sight, an Unseen goal's sight, and the mission's move action. The doors move first in each step, so that everything moves against them as they stand. Collisions with a door are told as collisions with a wall of the door's name; a level with deadly walls has deadly doors.
- **Where things may be.** The level's check treats every door as a wall, closed, whether it starts open or not: no start point, loose object, container, turret, pickup, mine or checkpoint may lie where a door can come. A door's two ends must lie in the field.
- **The action** `door` names a door (`object`) and `open` or `close` (`option`); the door goes that way from the next step at its speed. The format checks that the door is there and of that kind (`MissionChecks.references`).
- **The view.** `DoorState` gives the door's ends, width, how much of it is out (1 closed, 0 open), whether it is closing, and whether it moved in the latest step. `walls()` lists the walls that do not move: the computer's ships read it, and do not see doors yet (below).
- **The state sum** takes each door's place and way, and nothing on a level without doors: no reference sum changed.
- **Drawn** (`DoorMarks`): where the door can come is a faint outline; the part that is out is a wall with yellow stripes across it, told from a fixed wall by its shape and not by colour alone; while it moves, a yellow chevron at its end points the way it goes. The editor draws a door as it starts, closed or open.
- **In the editor**, a door is placed with its own tool, from the example in `data/editor/defaults.json`; moving and turning move both its ends, scaling scales its length and keeps its width. Every field has a label and a help line in both languages.
- **Not done:** the computer's ships do not know doors; one may fly into a closed door and bounce off it as off any wall. A door has no sound.

## Consequences

- **What the tests show** (`DoorTest`, `MissionFormatTest`, `DoorDrawingTest`, `TransformTest`, `SchemaTest`, `TextWalkTest`): a closed door stops a ship and an open one lets it through; an event opens and closes a door at its speed, half way after half the time; a closing door stops where it touches a stone in its way, does not push it, and closes once the stone is moved away; a ship landed on a door that opens falls; nothing may start where a door can come, and a door must lie in the field; a door's state is part of the state sum; the action's door is looked up in the level; a door is drawn closed, open and moving; and the editor places, moves, turns, scales and edits a door, with every field labelled in both languages.
- **Not shown by a test:** how a door looks and reads to a player.

## Addendum, 2026-12-02: anchored objects, and objects put back (FX_R07.15, FX_R07.13)

Changes: `FreeBodyDef` and `ContainerDef` in `format.api` get `anchored` and `resets`, last, with constructors of their old fields kept; a level of version 5 gets neither for its loose objects (`LevelV5ToV6`). `sim.api` gets the event `SimEvent.ObjectReset`.

- **Anchored** (FX_R07.15): a loose object or a container may be anchored, as a mine could already be. It is then what an anchored mine is (ADR 0062): gravity, drag, currents, a soft edge, shots, jets and waves do not move it, and in a collision it gives way to nothing. The level's check refuses an anchored object that starts with a velocity, which would have no effect (FX_R07.04), and one in the path of a moving body, as for an anchored mine. That check is the simulation's, not the format's, so that the editor can hold the level while the builder sets the velocity to 0.
- **Resets** (FX_R07.15, FX_R07.13): a loose object or a container may be put back. When it is destroyed, caught inside a body, or gone beyond a soft edge, it is taken out of the world, and put back where it started, at rest and whole, as soon as no ship and no loose object lies in its place; `SimEvent.ObjectReset` tells of it. A container that resets comes back after it has blown up. Leaving the field is going beyond a soft edge; on a level whose edge is a wall nothing leaves, and on one that wraps what leaves comes in on the other side.
- **The mission sees the loss first.** An object comes back at the earliest in the step after it was lost, and the put-back runs before the mission in a step. So the trigger "an object the mission needs is lost" (FX_R10.04.37) and a goal to destroy or protect see it lost; once it is back, the mission no longer counts it destroyed or lost, and it can be lost again, which sets the trigger off again.
- **What a mission needs** is put back by the rule of FX_R07.13 when the builder marks it `resets`. The requirement lists flags, balls, cargo and mission objects: cargo comes with the next addendum, flags and balls with W8's modes. Whether every object a mission names should reset without being marked is a question (below).
- **The state sum** takes what waits to be put back and which object is which, and nothing on a level without objects that reset: no reference sum changed.
- **In the editor** the two fields are on a loose object's and a container's panel, labelled in both languages. Nothing in the game's picture shows them yet.

**What the tests show** (`ResetTest`, `DoorTest`, `SchemaTest`, `FormatsTest`): an anchored stone and container are neither pushed by a wave nor pulled by gravity, while one not anchored is both; an anchored object that starts moving, or lies in a moving body's path, is refused; an asteroid that resets is back where it started, at rest and whole, the step after it was shot to pieces, while one that does not reset stays gone; a container that resets is back after it blew up; a stone gone beyond a soft edge waits while its place is taken and comes back once a wave has cleared it; a stone put back and lost again sets off the mission's trigger each time. Not shown by a test: an object caught inside a body and put back (the rule is the mission's own, read from the code); an anchored object against a ship's collision (the rule of ADR 0062, shared with mines).

**A question for the customer:** FX_R07.13 says the objects a mission needs shall be put back. Here a builder marks an object to be put back; cargo, which comes next, is always put back. Should every object a mission names, other than one it asks to destroy or protect, be put back without being marked?

## Addendum, 2026-12-03: cargo and the tether (FX_R07.03.12, FX_R04.24, FX_R06.04.08)

Changes: `format.api` gets `CargoDef`, and `LevelDef` the list `cargo`, last. The tuning format goes from version 6 to 7 (`TuningV6ToV7`, sample `format/src/test/resources/data/v6/tuning.json`) with five values. `sim.api` gets `TetherState`, `WorldView.tethers()`, `SimEvent.TetherReleased` and `FreeBodyState.Kind.CARGO`. `clientcore.api` gets `Action.TETHER`, and `EditorSession.Tool.CARGO`; `editorcore.api` gets `ObjectKind.CARGO`.

- **A cargo** has a place, where it lies at rest at the start, a `radius`, a `mass` and a `fragility`: the two properties the requirement names, and what a body needs to collide. It falls, is pushed and collides as a loose object does. Its hull is the same for every cargo, the tuning value `cargo.hull` (100); every damage it takes, from a knock against a wall or a body (as a ship's: the speed over `damage.wallThreshold` times `damage.wallFactor` and the wall's material), from an impact with a ship or an object, a shot or a wave, is multiplied by its fragility. When the hull is used up the cargo breaks: it is destroyed without a blast, and is put back where it started (FX_R07.13): a cargo is always put back, since a mode or mission that has one needs it.
- **The tether has a key of its own**, not the ability button. Chapter 2's table of controls gives "Vajer / dragstråle" its own key, and `PlayerInput.BUTTON_TETHER` has been reserved for it since W1; with its own key a ship can carry a cargo and still use its afterburner or brake, which a heavy cargo needs. The new action `TETHER` has the default keys Enter for player 1, as the table suggests, and F for player 2, since E is player 2's zoom in the shipped settings. A settings file without a key for it leaves it without one, as for `SECONDARY` (ADR 0044). **Gamepads have no button for it yet**: `GamepadState` has no Y button.
- **Hooking and letting go:** a press of the key hooks the nearest cargo, or other ship with a class, whose centre is within the tether's length of the ship's centre; the next press lets go. Holding the key does nothing more. A ship holds one thing; a ship is towed by one ship at most, and two ships do not tow each other. The tether lets go when either end is destroyed or the cargo is put back. `SimEvent.TetherReleased` tells of a let-go and of a break, with where the other end was; hooking is seen in the view.
- **The physics:** the tether is a rope of `tether.length` (80 e). Slack, it does nothing. Stretched, it pulls both ends together with `tether.stiffness` (800 per e of stretch) and a damping of `tether.damping` (0.3) of the critical, given as a change of velocity before anything moves, by each end's mass; a ship that stands landed is held by what it stands on, and only the other end moves. So a cargo swings under the ship as a pendulum of the tether's length, and drags the ship by their masses together. When the stretch alone pulls harder than `tether.breakForce` (8 000), the tether breaks. Its stiffness and damping are held below what the lighter end can follow in a step, so that no mass makes the rope ring itself apart. Across a wrapping edge the two ends are as near as the shorter way round.
- **The values:** the length is beyond the engine's jet (`jet.range`, 60 e), so that a ship's own jet does not blow away the cargo hanging under it or trailing behind it; the first choice, 60 e, did, and a dragged cargo pulled the ship back. A stiffness of 2 500 broke the tether on almost every pick-up with any slack, since a jerk pulls with about the speed times √(stiffness × mass); at 800, with the limit at 8 000, a fighter can take up 30 e of slack at full thrust with a cargo of 5, and a cargo of 20 breaks the tether with 65 e. A cargo hanging still stretches it by its weight over the stiffness, 0.5 e for a cargo of 5 under 80 e/s². These are first values for the flight lab and the play test.
- **In every mode:** a ship can tow another in a duel or a race too; no bot uses the tether.
- **The view:** `WorldView.tethers()` gives each tether that holds something: the ship, the cargo's name or the towed ship, where the other end is, the length, and how hard the stretch pulled as a share of the breaking pull.
- **Drawn** (`CargoMarks`): a cargo is a sand crate with a band and a ring on top, told from the yellow crossed container by its shape; a tether is a line from the ship to what it holds that sags while slack and is straight while it pulls, white, yellow from half the breaking pull, red near the break. The editor draws a cargo where it is placed.
- **In the editor** a cargo is placed with its own tool; moving and turning move it, scaling scales its radius; every field is labelled in both languages.
- **The state sum** takes the tethers only once a tether's key has been pressed in the match, so that a match without them sums as before; a cargo's fragility is in it as for W6's objects. **The reference sums changed** because the sum takes every tuning value and five are new: the simulation's (`DeterminismTest`) is now `0x7f32d4426c473cf7`, the duel's (`MatchDeterminismTest`) `0x88dd3744ab0d7c36`, and the flight lab's version 1 recording sample ends in `a9ff942ef4285b3b`. With the five new names left out of the sum, both reference tests pass with their old values, so nothing else in a match changed.
- **Probe images that change** (not rendered here, no reference installed): `game-objects.png`, whose level now has a closed door, an open door and a cargo; and the lab screen (`golden/macos-aarch64/lab-screen.png`), which shows the number of tuning values below its panel. The image review must judge them.

**What the tests show** (`TetherTest`, `CargoTest`, `CargoDrawingTest`, `InputMapperTest`, `FormatsTest`, `SchemaTest`, `TransformTest`, `TextWalkTest`): the key hooks the nearest cargo within the tether's length and not one beyond, holding it does nothing more, the next press lets go and tells of it; a cargo hangs still at the length stretched by its weight over the stiffness, and its pull is its weight; it swings under the ship with the period of a pendulum of the tether's length for the width of its swing; dragged, the ship and the cargo go at the speed the engine gives their masses together; a yank breaks the tether and a gentle pull does not; a ship tows another; the tether is in the state sum; a cargo is hurt by a knock times its fragility, not at all at 0, breaks without a blast at 2, and is put back; a cargo and a slack and a taut tether are drawn; the tether has a key for each player; a tuning file of version 6 gets the new values; the editor places, moves, scales and edits a cargo, every field labelled. **Not shown:** how a cargo flies, swings and breaks to the hand and the eye, which the flight lab's measurements and the play test must judge; the tether's colours by eye.

## Addendum, 2026-12-03: what a mission does with cargo (FX_R10.02.04, FX_R10.04.06, FX_R10.04.17, FX_R10.04.37)

Changes: the mission format 1, new in this wave and not frozen, gets the goal type `deliver` and the field `Goal.maxDamage`, last, which every goal now writes (0 for any type but Deliver); and the trigger type `delivered`. Every mission file of the repository is written anew with the field.

- **"Left" is let go of with the tether.** A cargo is left when the player lets go of it with the tether's key, not when the tether breaks: a cargo that is yanked loose has not been delivered. Where it is left is where its centre is then.
- **Deliver (FX_R10.02.04)** names one or more cargo (`objects`), the zone to leave them in (`place`) and the most damage each may have taken (`maxDamage`, in points of the cargo's hull, 0 for any). It is reached when each cargo it names has been left in the zone, with no more damage than that, while the goal is shown; and it fails as soon as one has taken more, which a cargo that breaks has, all of its hull. With no limit a broken cargo is only put back where it started (FX_R07.13), and the player tries again. Its progress on the display is the cargo left of those named. The game rings the cargo and the zone in the world as it does the places of other goals.
- **The trigger "a cargo is left" (FX_R10.04.06)** names the cargo, or none for any, and the zone, or none for anywhere.
- **The condition "the player has" (FX_R10.04.17)** now also names a cargo: it holds while the player's tether holds that cargo. The format looks the name up among the level's pickups and cargo.
- **A cargo a mission needs** is one a Deliver goal names or a "has" condition asks for; the trigger "an object the mission needs is lost" (FX_R10.04.37) with no name is set off when it is lost, and it comes back where it started. A cargo can be destroyed and moved by events, and named by the triggers for an object, like any loose object.
- **The state sum** takes which cargo each Deliver goal has had left.

**What the tests show** (`MissionCargoTest`, `MissionFormatTest`): a cargo carried through the zone is not delivered until it is let go of there, and then the goal is reached and the mission won, while a goal to leave it elsewhere is not; a goal whose cargo has taken more damage than it allows fails and loses the mission, and one that allows that damage does not; the trigger is set off where the event asks and not by a tether that breaks; "has" holds while the tether holds the cargo and not after; a cargo the mission needs, lost beyond a soft edge, sets off the trigger and comes back; the format refuses a Deliver goal without its zone or with a negative limit, and names a cargo, zone or condition that the level does not have. **Not shown by a test:** the rings round the cargo and the zone on the display.

## Addendum, 2026-12-03: the chaos run and the flight lab

- **The chaos run** (`MissionChaosTest`, ADR 0067) has two doors and two cargo on its level, and a fourth mission: deliver one cargo (required, any damage) and another optional with a limit, while its events open and close both doors over and over, count every cargo left, held and lost, and send the raid. The player presses the tether's key at random. After every step no mission may lock; a cargo to deliver must not be gone for more than 30 s (it waits only for its place to clear); and no ship or loose object may lie more than a hundredth of an e inside a door. The run must have let go of a tether, moved a door and pushed a cargo, or it fails. Four seeds of 45 s run with every commit (about 1.5 s); the forty seeds of 180 s in `slowTest` were run once on this part and found no lock, in 8 355 s on a machine shared with other builds.
- **The flight lab's scene "Vajern och lasten"** (`TetherScene`, `./gradlew labb`) measures with the shipped fighter (mass 13) and values: a cargo of 5 hanging still stretches the tether 0.50 e (its weight over the stiffness) and pulls 0.05 of the breaking limit; swinging 66° either way, its period is 6.91 s against 6.85 s for a pendulum of 80 e at that width; dragged for 2 s, the laden ship goes at 0.72 of the speed of one alone, as 13 / (13 + 5); at full thrust a fighter takes up all of 65 e of slack with a cargo of 5, and 45 e with a cargo of 20, beyond which the yank breaks the tether. The scene's requirements hold, and the lab passes. Whether these values feel right is for the flight-lab review and the play test.

## Addendum, 2026-12-03: what the reviews of this part found

`arkitekturvakt` (`docs/waves/W7/arkitektur-foremal.md`), `kravrevisor` (`docs/waves/W7/krav-foremal.md`) and `flyglabb-domare` (`docs/waves/W7/flyglabb-vajer.md`) reviewed the part up to `d68af2d`. None found a Hinder.

**Done:**
- **A cargo's knock went to another object.** The knocks against walls were hurt after the impacts, by indices that an object breaking in the impacts had moved. They are now added to the impacts' damage and hurt in the same pass, from the last index down.
- **A door filled the grid.** A door was listed in every cell of the box round it; a long slanting door on a wide field took hundreds of megabytes when the match was made, which the level's check never sees. It is now listed only in the cells its slab covers, column by column, and a door is at most 1 000 e thick. A test makes a match on a field 200 000 e wide with 24 slanting doors 1 000 e thick.
- **The tether hooked through walls and closed doors.** It now hooks only what is in sight: no wall edge, nor a closed door's, between the two centres. Once hooked, the rope still goes through walls.
- **A ship standing beside a door that opened let go and landed again, step after step**, setting off the mission's trigger "landed" each time. A ship now lets go only when the door draws back from under it: when the door, as far out as it goes in the step, is farther from the ship than it was.
- **The view across a wrapping edge** gives the tethered end where it is the shorter way round from the ship, so that the tether is not drawn across the field; `WorldView.tethers()` is a list that cannot be changed; `TetherReleased`'s Javadoc says that a destroyed end or a lost cargo ends a tether without it; `Simulations.check`'s Javadoc lists the new refusals; an anchored stone's flag is in the state sum (only for an anchored one, so that no sum changed); `moduler.md` is up to date; the migration's note no longer says version 6 was fixed at W6's gate. **A version 6 level file written before this part is refused**, since it lacks the new fields; no shipped file is, and the format is not frozen.
- **Claims the tests did not show,** now shown: a door's speed (a door at half the speed is half as far); an anchored stone and container against a ship that runs into them; the cargo a Deliver goal names, and each of them; a limit of 0 as none; "has" for the cargo and the pickup named and no other; the nearest of two cargo hooked, and none behind a wall; an object back exactly the step after it was lost; a mission's checkpoint where a door can come refused.
- **FX_R10.04 is in progress again,** not done: the table's choice "play a sound or change the music" waits for the music of W9 (FX_R10.04.32).
- **The flight lab** hooks the hanging and swinging cargo through a gap between two beams, since the tether no longer hooks through the beam under the ship; the swing's period still matches a pendulum's (6.92 s against 7.01 s at 75°). It now also measures the slack the afterburner takes up without breaking the tether: 40 e for a cargo of 5, 20 e for a cargo of 20; the cargo lies behind the ship there, so the jet pushes it too.

**Left, as notes:** the rope goes through walls once hooked, and a landed ship holds its cargo whatever it weighs; the damping's pull is not counted towards the break, so a step can pull more than the limit while the shown tension reads less; a cargo larger than 14 e in radius hangs in the fighter's jet; a towed ship can break free only by a dash; the swing dies down slowly (60° to 51° in ten minutes); `Mission.damage` uses the tuning's cargo hull as it is now, so a change of it during a match changes what a Deliver goal counts; a gamepad has no button for the tether (FX_R02.05, FX_R02.06); a closing door holding for a ship, rather than a stone, is not tested; the W6 constructor of `LevelDef` is used only by tests.

## Addendum, 2026-12-03: the level format, and the planted faults counted

**The level format.** Where this note says that level format 6 "is not frozen yet" (Context) and that its fields are added to version 6, that no longer holds: the W6 gate's freeze (ADR 0069) freezes level format 6 as it stands on branch `w6`. The level fields of this part, `doors` (`DoorDef`), `cargo` (`CargoDef`), and `anchored` and `resets` on `FreeBodyDef` and `ContainerDef`, together with ADR 0067's mode `mission` and this part's change to `LevelV5ToV6`, join **level format 7** in a later slice, with a migration `LevelV6ToV7` and a sample in version 6, per ADR 0069. That slice is not part of this one; until it is made, the files of this branch carry the fields under version 6. The mission format 1 and the tuning format 7 are not affected.

**Planted faults.** Each fault below was planted alone in a copy of the tree (`git archive`), the named tests run with their results cleared, and the copy put back. A fault that did not compile (an unused variable or a constant condition is an error here) was planted again in a form that compiles; only those are counted. 61 faults; 59 caught, 2 not. Several were caught only after the tests were made stronger, as the reviews asked: D9, D13–D16, T4, T11, T12, C5, M6, M7 and M9–M12.

| Fault planted | Caught by |
|---|---|
| D1 an open door still blocks | `DoorTest.aClosedDoorIsAWallAndAnOpenOneLetsAShipThrough` |
| D2 a closing door ignores what is in its way | `DoorTest.aClosingDoorWaitsForWhatIsInItsWayAndNeverClosesOnIt` (the chaos run alone does not catch it: the step pushes what a door closes on out of it) |
| D3 a door moves at twice its speed | `DoorTest.anEventOpensAndClosesADoorAtItsSpeed` |
| D4 a landed ship does not let go of an opening door | `DoorTest.aShipLandedOnADoorThatOpensFalls` |
| D5 the action always opens | `DoorTest.anEventOpensAndClosesADoorAtItsSpeed`, `DoorTest.aClosingDoorWaitsForWhatIsInItsWayAndNeverClosesOnIt` |
| D6 doors not in the state sum | `DoorTest.aDoorsStateIsPartOfTheStateSum` |
| D7 placement ignores doors | `DoorTest.nothingMayStartWhereADoorCanComeAndADoorLiesInTheField` |
| D8 a door whose far end is outside the field passes | `DoorTest.nothingMayStartWhereADoorCanComeAndADoorLiesInTheField` |
| D9 inside a door is not inside a wall | `DoorTest.nothingIsMovedIntoAClosedDoorButItsPlaceOpenIsFree` |
| D10 no stripes | `DoorDrawingTest.aDoorIsDrawnClosedOpenAndMovingSoThatItsStateCanBeRead` |
| D11 no chevron | `DoorDrawingTest.aDoorIsDrawnClosedOpenAndMovingSoThatItsStateCanBeRead` |
| D12 the action's door is not looked up | `MissionFormatTest.whatTheMissionNamesIsFoundInItsLevelByNameAndKind` |
| D13 a door moves at a fixed speed | `DoorTest.anEventOpensAndClosesADoorAtItsSpeed` |
| D14 every landed ship near an opening door lets go | `DoorTest.aShipLandedBesideADoorThatOpensStaysLanded` |
| D15 a door is listed in every cell of its box | `WallsTest.aSlantingDoorIsListedOnlyInTheCellsItCovers` |
| D16 a door may be any thickness | `DoorTest.nothingMayStartWhereADoorCanComeAndADoorLiesInTheField` |
| R1 a loose object is never anchored | `ResetTest.anAnchoredObjectIsNotPushedNorPulledAndOneNotAnchoredIs` |
| R2 a container is never anchored | `ResetTest.anAnchoredObjectIsNotPushedNorPulledAndOneNotAnchoredIs` |
| R3 an anchored object may start moving | `ResetTest.anAnchoredObjectStartsAtRestAndOutOfAMovingBodysPath` |
| R4 an anchored object may lie in a body's path | `ResetTest.anAnchoredObjectStartsAtRestAndOutOfAMovingBodysPath` |
| R5 nothing is put back | `ResetTest.aContainerThatResetsIsBackAfterItBlowsUp` and three more of `ResetTest` |
| R6 put back in the step it was lost | `ResetTest.anObjectThatResetsIsPutBackWhereItStartedWhenItIsDestroyed`, `ResetTest.anObjectPutBackCanBeLostAgainAndTheMissionSeesItEachTime` |
| R7 put back where its place is taken | `ResetTest.anObjectGoneBeyondASoftEdgeIsPutBackWhenItsPlaceIsClear` |
| R8 put back with its velocity | `ResetTest.anObjectGoneBeyondASoftEdgeIsPutBackWhenItsPlaceIsClear` |
| R9 beyond a soft edge is not lost | `ResetTest.anObjectGoneBeyondASoftEdgeIsPutBackWhenItsPlaceIsClear`, `ResetTest.anObjectPutBackCanBeLostAgainAndTheMissionSeesItEachTime` |
| R10 the mission keeps a returned object lost | `ResetTest.anObjectPutBackCanBeLostAgainAndTheMissionSeesItEachTime` |
| R11 what waits to be put back is not in the state sum | **not caught**: it changes nothing, since what waits is which object is missing from the world, and the sum takes each object's home |
| T1 hooks beyond the length | `TetherTest.nothingBeyondTheTethersLengthIsHooked` |
| T2 a press while holding does not let go | `TetherTest.thePlayerHooksTheNearestCargoWithinReachWithTheButtonAndLetsGoWithTheNextPress` |
| T3 holding the key presses again each step | `TetherTest.thePlayerHooksTheNearestCargoWithinReachWithTheButtonAndLetsGoWithTheNextPress` |
| T4 a slack rope pulls when its ends part | `TetherTest.aSlackTetherNeitherPullsNorPushes` |
| T5 twice the stiffness | `TetherTest.aCargoHangsStillAtTheTethersLengthStretchedByItsWeightOverTheStiffness` |
| T6 never breaks | `TetherTest.aYankBreaksTheTetherAndAGentlePullDoesNot` |
| T7 the ship is not pulled | `TetherTest.aCargoDragsTheShipAsTheirMassesTogether`, `TetherTest.thePlayerHooksTheNearestCargoWithinReachWithTheButtonAndLetsGoWithTheNextPress` |
| T8 a landed ship is pulled | **not caught**: a landed ship's velocity is set to its surface's each step, so the pull moves nothing; it changes only the damping's reduced mass, how soon a bounce dies |
| T9 ships are never towed | `TetherTest.aShipTowsAnotherShip` |
| T10 tethers not in the state sum | `TetherTest.aTethersStateIsPartOfTheStateSum` |
| T11 the first cargo in reach, not the nearest | `TetherTest.ofTwoCargoWithinReachTheNearestIsHookedAndNoneBehindAWall` |
| T12 hooks through walls | `TetherTest.ofTwoCargoWithinReachTheNearestIsHookedAndNoneBehindAWall` |
| C1 fragility ignored | `CargoTest.aCargoIsHurtByItsKnocksTimesItsFragilityAndPutBackWhenItBreaks` |
| C2 a cargo explodes when it breaks | `CargoTest.aCargoIsHurtByItsKnocksTimesItsFragilityAndPutBackWhenItBreaks` |
| C3 a cargo is not knocked by walls | `CargoTest.aCargoIsHurtByItsKnocksTimesItsFragilityAndPutBackWhenItBreaks` |
| C4 a cargo is not put back | `CargoTest.aCargoIsHurtByItsKnocksTimesItsFragilityAndPutBackWhenItBreaks` |
| C5 a knock given to another index | `CargoTest.aCargoIsHurtByItsKnocksTimesItsFragilityAndPutBackWhenItBreaks` |
| K1 no key for the tether | `InputMapperTest.theTetherHasAKeyOfItsOwnForEachPlayer` |
| K2 a slack tether drawn straight | `CargoDrawingTest.aCargoIsACrateAndTheTetherSagsSlackAndIsStraightOnceItPulls` |
| M1 delivered anywhere | `MissionCargoTest.deliverIsReachedWhenTheCargoIsLeftInItsZone` |
| M2 damage never fails a delivery | `MissionCargoTest.deliverFailsWhenTheCargoHasTakenMoreDamageThanItAllows` |
| M3 a broken tether delivers | `MissionCargoTest.aCargoLeftSetsAnEventOffWhereTheEventAsksAndNotWhenItBreaks` |
| M4 carried through counts as delivered | `MissionCargoTest.deliverIsReachedWhenTheCargoIsLeftInItsZone` |
| M5 the trigger ignores its zone | `MissionCargoTest.aCargoLeftSetsAnEventOffWhereTheEventAsksAndNotWhenItBreaks` |
| M6 the trigger ignores its cargo | `MissionCargoTest.aCargoLeftSetsAnEventOffWhereTheEventAsksAndNotWhenItBreaks` |
| M7 "has" holds for any cargo held | `MissionCargoTest.thePlayerHasOnlyTheCargoAndThePickupNamed` |
| M8 a cargo to deliver is not needed | `MissionCargoTest.aCargoTheMissionNeedsLostSetsTheTriggerOffAndComesBack` |
| M9 "has" holds for any pickup held | `MissionCargoTest.thePlayerHasOnlyTheCargoAndThePickupNamed` |
| M10 Deliver takes any cargo left | `MissionCargoTest.deliverAsksForTheCargoItNamesAndEachOfThem` |
| M11 Deliver is reached by one of its cargo | `MissionCargoTest.deliverAsksForTheCargoItNamesAndEachOfThem` |
| M12 a limit of 0 allows no damage | `MissionCargoTest.deliverFailsWhenTheCargoHasTakenMoreDamageThanItAllows` |
| F1 a Deliver goal names any loose object | `MissionFormatTest.whatTheMissionNamesIsFoundInItsLevelByNameAndKind` |
| F2 the trigger's cargo is not looked up | `MissionFormatTest.whatTheMissionNamesIsFoundInItsLevelByNameAndKind` |
| F3 a Deliver goal without a zone passes | `MissionFormatTest.aValueWithNoMeaningIsNamedWithTheFileAndTheField` |

## Addendum, 2026-12-03: the level fields are level format 7's

The slice the last addendum foresaw is made (`0072`, addendum 2026-12-03). This part's level fields are level format 7's, not version 6's:
- `doors` (`DoorDef`) and `cargo` (`CargoDef`);
- `anchored` and `resets` on `FreeBodyDef` and `ContainerDef`.

**The migration.** `LevelV6ToV7` gives a version 6 file empty `doors` and `cargo`, and `anchored` and `resets` false on every loose object and container. A version 6 file that already holds one of these fields is refused.

**`LevelV5ToV6`** is again as W6's gate left it: this part's change to it is undone, and a version 5 file gets the two fields from `LevelV6ToV7`.

**The samples.** The version 6 samples are W6's, unchanged. This part's richer samples are version 7's (`format/src/test/resources/levels/v7/`).

**So "a version 6 level file written before this part is refused" no longer holds.** A version 6 file is read, through the migration.

## Addendum 2026-12-03: nothing is put back while a body lies over its place

The physics review at the W7 gate (`docs/waves/W7/flyglabb.md`, B2) found that an object was put back without looking at the bodies: Kometen's probe has its place in the comet's way, and put back while the comet was over the place it lay up to 88.9 e inside the comet, and was thrown out the far side or carried off.

- **Decision.** A place is clear when no ship, no loose object and no body lies over it. For a body both where it is in this step and where it is after it are asked, so the object waits until the body has passed (`Resets.clear`).
- **Test.** `ResetTest.anObjectIsNotPutBackWhileABodyLiesOverItsPlace`: a stone that resets is lost while a body in orbit has its middle on the stone's place, and comes back when the two no longer touch; before the change it came back 0.4 e from the body's middle.
- No shipped level's start is changed by this, and no reference sum: the three reference matches have nothing that is put back.

## Addendum, 2026-12-03: the second audit, the put-back (FX_R07.15, FX_R07.13)

The second requirements audit at the W7 gate (`docs/waves/W7/krav-runda-2.md`, note 4) planted two faults in `Resets.clear` that passed every test: the place asked for only where each body is now, not where it is after the step; and only the level's first body asked for. The test had one body, which was leaving the place. **No code changed:** the rule above stands as written, and two tests were added to `ResetTest`. The lab was not run and no reference sum moved.

- `anObjectIsNotPutBackInTheStepThatBringsABodyOverItsPlace`: the body comes toward the place. The stone is lost in the step before the one that brings the body within its radius and the stone's of the place; the next step starts with the body clear of the place and ends with the body on it, and the stone is not put back in that step. It comes back when the body has passed.
- `anObjectIsNotPutBackWhileABodyThatIsNotTheLevelsFirstLiesOverItsPlace`: the test of the addendum above, on a level where a still body far off is listed before the body in orbit.

**Planted again**, each alone with the audit's own text (its `scope3.py`), `:sim:test --tests '*ResetTest*'` run, and the file put back. Both are caught, and the one the audit saw caught is caught still.

| The audit's fault | Where | Caught by |
|---|---|---|
| R07a only where the body is now | `Resets.clear` | `ResetTest.anObjectIsNotPutBackInTheStepThatBringsABodyOverItsPlace` |
| R07c only the level's first body | `Resets.clear` | `ResetTest.anObjectIsNotPutBackWhileABodyThatIsNotTheLevelsFirstLiesOverItsPlace` |
| R07d the object's own size not counted | `Resets.clear` | all three tests of a body over the place |
