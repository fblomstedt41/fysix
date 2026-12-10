# 0104 W9 part C1: the world wave, Flykten and objects that turn

**Status:** being written on branch `w9-c1`; in force when part C1 is merged into `w9`. 2026-12-10, wave W9, part C (`0099`), its first half; the visual effects of part C are C2's. Written in English at the customer's request. Changes `sim.api` (`FreeBodyState.angle` and `spin`, an addition as `0034` counts them, with the old constructor kept), `format.api` (`MissionDef.Action.WORLD_WAVE`, a new word of the action `explode` in mission format 1, `MissionFields`, `MissionChecks`), the tuning format within version 9 (three names), and the simulation. This note is written in steps with the part's commits: the physics; and the mission Flykten.

## Context

`0099` gives part C, among others, these requirements:

- **FX_R14.20** (Ska): "En världsvåg, som når hela banan, ska finnas och kunna utlösas av uppdrag." The specification's starting values (chapter 21) give the shockwave "Frontfart 800 e/s; radie 300 (liten), 1 000 (medel), 4 000 (stor), hela banan (världsvåg)".
- **FX_R14.06** (Bör): "Knuffen från en våg ska dämpas bakom väggar och fasta kroppar."
- **FX_R04.25** (Bör): "Fria föremål ska kunna rotera och få vridning av krockar."
- And the mission **Flykten** from the specification's list of missions: "Hinn ut ur systemet före en jättelik tryckvåg från en exploderande stjärna", with "Tryckvåg genom hela banan". W9's human check names it: "Uppdraget "Flykten" ser ut och känns som tänkt."

## Decisions

### The world wave (FX_R14.20)

- **A wave as the others are.** A world wave is a shockwave of the simulation (`Waves`), with the tuning's front speed (`wave.frontSpeed`, 800 e/s) and front width (`wave.frontWidth`, 60 e), its push falling evenly to nothing at its reach, once per object, over the object's mass (FX_R14.02), and hurting within the tuning's share of its reach (`wave.damageReach`, 0.25) by the tuning's rate (`wave.damagePerImpulse`), as a mission's explosion does. It needs no tuning value of its own.
- **Its reach is the whole level:** from its centre to the farthest corner of the level's field, worked out by the simulation when it starts (`Mission.farthestCorner`). Every point of the field is within it. Something beyond a soft edge, outside the field, may be beyond it.
- **A mission sets it off.** The mission action `explode` (FX_R10.04.27) gets a third option, `world` (`MissionDef.Action.WORLD_WAVE`), beside `explosion` and `wave`. The action's `x` and `y` are the centre and its `value` the impulse at the centre, as for the other two; its `reach` is not read, and the check (`MissionChecks`) does not ask for it. The editor offers the word with the others, "världsvåg" and "world wave" (`missionOption.world`); the help of the field `reach` says that a world wave reaches the whole level.
- **The mission format does not change its version.** Mission format 1 is not frozen (`0098`: "a change of meaning in these formats is recorded the same way and needs no version"). An added word of an action's option is such a change: a file that reads today reads the same; a file with `world` is refused by a game older than W9, as a file naming W8's mother ship was refused by W7's.
- The client draws a world wave's front as it draws any wave's, weakening to nothing at its reach (`WaveRings`); the sound of a passing wave (`0101`) is heard by its strength where it passes. How it looks is part C2's and the human check's.

### A wave damped behind walls and bodies (FX_R14.06)

- **What is behind.** A straight line from the wave's centre to the object, at the moment the front passes it: if it crosses a wall's edge or passes through a body, the object is behind it. The bodies are where they are at that step. A body the wave starts inside does not shade it (a star that explodes does not hide the field from its own wave). A wall crossed within 1 e of the centre does not shade either (`Waves.SHADOW_GRACE`): a bomb bursts on a wall's face, or a hair inside it, and that wall is not between the blast and its own side. Doors count while they stand; an open door does not.
- **How much.** Behind a wall or a body the push is the tuning's share of what it would be in the open: `wave.shadowShare`, **0.4**, a value from 0 (nothing gets through) to 1 (no shadow). One wall or several, the same share: the test is a line, not a thickness. 0.4 was chosen so that a wall is plainly felt (less than half the push) without making a bunker a perfect shelter; it is for the play test.
- **What is not damped.** What a wave hurts near its centre, and whether it sets off a container or a mine (FX_R05.10), are not damped: the requirement names the push, and W7's Rivningen is built on a blast that goes through the bunker's walls to the barrels (`0076`, question 7). The shadow is of the push of ships, loose objects and shots alike.

### Loose objects that turn (FX_R04.25)

- **State.** Each loose object has an angle and a spin (`FreeBodies.angle`, `spin`), both 0 when it comes into the world, and turns by its spin each step. An anchored object never turns. `FreeBodyState` carries both (`angle`, radians counter clockwise; `spin`, radians a second), an addition: its constructor of thirteen fields is kept and gives 0 and 0.
- **Inertia.** An object is a disc for turning: its moment of inertia is `spin.inertia` (**0.5**) times its mass times its radius squared.
- **At a wall or a body** (`Mover.slideAndTurn`). The friction of the contact, as much as before W9 (`wall.friction` or `body.friction` times what the contact pushes across the surface), acts where the object touches: first against the slip of that point, the speed along the surface less the spin times the radius, taking from the speed along the surface and giving to the spin, never more than stops the slip. What is left once the point no longer slips slows the rolling, as it slowed a sliding object before W9. So a stone that strikes a floor at a slant leaves it turning, a spinning stone that strikes it is driven along by its spin, and a stone lying on a planet is slowed as before and rolls as it stops. In the common cases its speed along the surface is what it was without the turn; it differs where a spin drives it.
- **Between two things that collide**, when at least one is a loose object that can turn (`LooseCollisions.rub`): a friction push along the contact against the slip of the two surfaces there, at most `object.friction` (**0.2**) of the impact's own push and never more than stops the slip. It turns each loose object by its torque; a ship takes only the push, since its heading is its pilot's. Momentum is kept, and between two loose objects the angular momentum too. An impact in which nothing can turn, a ship's against an anchored object, has no friction, as before W9.
- **Why the rolling is slowed by the friction left.** Without it a rolling object would roll on forever, and in a frame that moves, such as a probe lying on a comet in orbit, it would roll round the comet instead of staying where it lies (Kometen was won in 61.7 s with two stars in a first try without it, against 44.5 s and three stars before W9). The rolling is slowed far more than a real ball's would be; the game wants things to come to rest on planets as they did.
- **Drawn.** An asteroid's outline is drawn turned by its angle (`SceneBuilder`); a round stone is a disc and shows no turn.
- **No level field.** Nothing starts turning; the level format gets no field for a spin, since no level needs one.

### The values

Tuning format 9 is W9's one version (`0100`); its three new names are added within it, with `TuningV8ToV9`'s table and the shipped file:

| Name | Value | Meaning |
|---|---|---|
| `wave.shadowShare` | 0.4 | the share of a wave's push behind a wall or a body, 0 to 1 |
| `spin.inertia` | 0.5 | a loose object's moment of inertia over its mass times its radius squared, above 0 |
| `object.friction` | 0.2 | the friction of an impact with a loose object, 0 to 1 |

`Tuning.problem` refuses a share or a friction above 1 and an inertia of 0; the flight lab's panel stops at the last notch below 1, as for a gravity factor.

## The reference sums

The state sum covers every tuning value (`0023`), so the three new names move both reference sums:

| Sum | Before | After |
|---|---|---|
| `DeterminismTest` | `0xf4e9a937045e0a77` | `0x20df7e041f97854e` |
| `MatchDeterminismTest` | `0x67babce9189b0f90` | `0x258bcfd3d5d24b8d` |
| `ReplayTest`'s version 1 sample, `replay/v1/flight.replay` | `65d12372cebf7c6f` | `dfa1070746051082` |

| The flight lab's scripted flight after 120 s (`./gradlew labb`) | `0x3109249f7b185a09` | `0x7688be876f811834` |

**With the three names left out of the sum, every reference script gives the value before**, with the shadow and the turning on: the lab's script and the duel set off no wave that a wall shades and turn nothing. This was shown by a change made for the check and put back, not by a test, as W7 and W8 showed theirs (`0068`, `0080`): the three names left out of the loop in `World.stateHash`, `DeterminismTest` and `MatchDeterminismTest` run with their old values, both passing, and the lab run, whose scripted flight then summed to the gate's `0x3109249f7b185a09`. An object's angle and spin are summed only when one of them is not 0, so a world where nothing turns sums as it did. The replay sample's end state is recorded again as W8 recorded it (`866fa1b`).

## The flight lab

`./gradlew labb` on the part's physics: **98 of 98 requirements and 6 of 6 guide values**, as at the W8 gate (`0090`). Its scenes have no wall between a blast and what it pushes, and no loose object that strikes anything at a slant; the turning and the shadow are shown by the tests below, not by the lab. Its state sum moved with the names alone (above).

## Rivningen

Rivningen (`0076`, `0077`) is built on waves that go through walls: a bomb on the bunker's west wall sets off the first barrel inside, and each blast the next. **It still works and is won**, by its script with three stars, and every test of it holds, unchanged:

- setting off is not damped, so the chain goes as before, link by link as each front arrives;
- the reactor's wave still hurts the ship by the wall as before (damage is not damped), so staying there still loses;
- the ship is still thrown faster than its engine flies.

On the way it showed a fault of the first build, and the grace of 1 e above is its fix: the bomb bursts on the west wall's face, and the line from that point to the fleeing ship crossed the very wall the bomb burst on, so the bomb's own push on the ship was shaded. The ship fled slower, and a pilot who turns 1.5 s late, whom the mission review's rule spares (`RivningenTest.theWaveSparesAPilotWhoTurnsWithinASecondAndAHalf…`), was destroyed. With the grace, that test passes as it stands. No data of Rivningen changed.

## Tests

- `sim`:
  - `WorldWaveTest` (FX_R14.20): a mission's world wave reaches the farthest corner of the field and pushes an object by it by the impulse falling evenly to the reach; the tuning's front; it hurts near its centre as an explosion does; the format offers the word and the check does not ask for a reach.
  - `WaveShadowTest` (FX_R14.06): an object behind a wall pushed by the shadow's share of what one in the open gets; one behind a body shaded, and a body the wave starts in shading nothing; a wave that bursts on a wall's face, or a hair inside it, shading only what lies behind the wall; a ship's push shaded but not what the wave hurts, and a container behind a wall set off as in the open.
  - `TurningObjectsTest` (FX_R04.25): a stone that strikes a floor at a slant leaves it turning, its speed along it and its spin as the friction gives them; a stone lying on a floor turned until it rolls and slowed as before; two stones that meet off centre set each other turning the same way, with momentum and angular momentum kept, and turn on at their spin; a stone a ship meets off centre turns, and an anchored one never.
  - `SimApiContractTest`: 80 names, and the three values' limits.
- `client-core`: `CameraAndSceneTest.anAsteroidThatTurnsIsDrawnTurned`; `EditorMissionTest` and `LabSessionTest` follow the new word and the two shares.
- `format`: `LookTuningFormatTest` gives a file of version 8 the three values.

**Faults planted** in the code, one at a time or several in different places at once, each caught by the test named, and taken out again:

- the world wave reaching half the field (`WorldWaveTest`, both tests of the wave);
- no grace for the wall a wave bursts on (`aWaveThatBurstsOnAWallsFace…`);
- a body the wave starts inside shading it (`anObjectBehindABodyIsShaded…`);
- the shadow damping what a wave hurts (`aWallShadesTheShipsPush…`);
- the friction of an impact turning the second object the wrong way (`twoStonesThatMeetOffCentre…`, by the angular momentum);
- an anchored object turning (`aShipThatHitsAStoneOffCentre…`);
- no rolling resistance (`aStoneLyingOnTheFloor…`).

The tests of the shadow and of the world wave were run before the code and failed (the shadow's push was the open one's; the word `world` was refused); the tests of the turn failed to compile before `FreeBodyState` had its angle and spin.

## Requirements

- FX_R14.20, FX_R14.06 and FX_R04.25: `pågår` while the part is built.
