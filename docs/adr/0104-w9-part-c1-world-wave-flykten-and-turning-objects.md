# 0104 W9 part C1: the world wave, Flykten and objects that turn

**Status:** written on branch `w9-c1`; in force when part C1 is merged into `w9`. 2026-12-10, wave W9, part C (`0099`), its first half; the visual effects of part C are C2's. Written in English at the customer's request. Changes `sim.api` (`FreeBodyState.angle` and `spin`, an addition as `0034` counts them, with the old constructor kept), `format.api` (`MissionDef.Action.WORLD_WAVE`, a new word of the action `explode` in mission format 1, `MissionFields`, `MissionChecks`), the tuning format within version 9 (three names), and the simulation. This note was written in steps with the part's commits: the physics; and the mission Flykten, with a new level and its place in the campaign.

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

- **What is behind.** A straight line from the wave's centre to the object, at the moment the front passes it: if it crosses a wall's edge or passes through a body, the object is behind it. The bodies are where they are at that step. A body the wave starts inside does not shade it (a star that explodes does not hide the field from its own wave). A wall crossed within 1 e of the centre does not shade either (`Waves.SHADOW_GRACE`): a bomb bursts on a wall's face, or a hair inside it, and that wall is not between the blast and its own side. A door shades as far as the walls' grid holds its edges; an open door's edges are left out of the grid, so it does not (not tested here).
- **How much.** Behind a wall or a body the push is the tuning's share of what it would be in the open: `wave.shadowShare`, **0.4**, a value from 0 (nothing gets through) to 1 (no shadow). One wall or several, the same share: the test is a line, not a thickness. 0.4 was chosen so that a wall is plainly felt (less than half the push) without making a bunker a perfect shelter; it is for the play test.
- **What is not damped.** What a wave hurts near its centre, and whether it sets off a container or a mine (FX_R05.10), are not damped: the requirement names the push, and W7's Rivningen is built on a blast that goes through the bunker's walls to the barrels (`0076`, question 7). The shadow is of the push of ships, loose objects and shots alike.

### Loose objects that turn (FX_R04.25)

- **State.** Each loose object has an angle and a spin (`FreeBodies.angle`, `spin`), both 0 when it comes into the world, and turns by its spin each step. An anchored object never turns. `FreeBodyState` carries both (`angle`, radians counter clockwise; `spin`, radians a second), an addition: its constructor of thirteen fields is kept and gives 0 and 0.
- **Inertia.** An object is a disc for turning: its moment of inertia is `spin.inertia` (**0.5**) times its mass times its radius squared.
- **At a wall or a body** (`Mover.slideAndTurn`). The friction of the contact, as much as before W9 (`wall.friction` or `body.friction` times what the contact pushes across the surface), acts where the object touches: first against the slip of that point, the speed along the surface less the spin times the radius, taking from the speed along the surface and giving to the spin, never more than stops the slip. What is left once the point no longer slips slows the rolling, as it slowed a sliding object before W9. So a stone that strikes a floor at a slant leaves it turning, a spinning stone that strikes it is driven along by its spin, and a stone lying on a planet is slowed as before and rolls as it stops. In the common cases its speed along the surface is what it was without the turn; it differs where a spin drives it.
- **Between two things that collide**, when at least one is a loose object that can turn (`LooseCollisions.rub`): a friction push along the contact against the slip of the two surfaces there, at most `object.friction` (**0.2**) of the impact's own push and never more than stops the slip. It turns each loose object by its torque; a ship takes only the push, since its heading is its pilot's. Momentum is kept, and between two loose objects the angular momentum too. An impact in which nothing can turn, a ship's against an anchored object, has no friction, as before W9.
- **Why the rolling is slowed by the friction left.** Without it a rolling object would roll on forever, and in a frame that moves, such as a probe lying on a comet in orbit, it would roll round the comet instead of staying where it lies (Kometen's script won in 61.7 s with two stars in a first try without it, against 44.5 s and three stars before W9, and 43.8 s and three stars with it). The rolling is slowed far more than a real ball's would be; the game wants things to come to rest on planets as they did.
- **Drawn.** An asteroid's outline is drawn turned by its angle (`SceneBuilder`); a round stone is a disc and shows no turn.
- **No level field.** Nothing starts turning; the level format gets no field for a spin, since no level needs one.

### Flykten

**The idea.** The star Novan is about to explode. Ten seconds after the start its world wave goes out through the whole level, and it destroys what it catches inside the system's edge in the east. The star stands between the ship and the edge. The engine alone, round the star outside its strong pull, is too slow; a sling past the star's flank with the engine on gets out in time. The level's role for gravity is `sling` (FX_R01.08).

**Why the sling is faster.** Near a body the engine may take a ship to the soft cap plus the escape speed where it is (FX_R04.15), and within a body's range speed above the soft cap does not fall back. So a dive at the star's flank with the engine on reaches some 900 e/s, where open space allows 450, and the star's pull, which the ship climbs out of, takes less than the dive gave (the Oberth effect). Novan also gives the game's sling bonus (`slingBonus` 0.2, FX_R04.14): a ship that swings round it, coming in fast enough and not touching it, gains a share of its speed by how far round it went. The script's pass swings 121° and gains 108 e/s.

**The level, `levels/novan.json`** (level format 9, the music `pursuit`):

- a field of 24 000 × 9 000 e with a soft edge; Novan at (3 000, 4 500), radius 250, surface gravity 900, falloff 2, range 7 000, a star's heat of 40 a second within 400 e of its centre (FX_R07.03.02), sling bonus 0.2;
- the ship starts at rest 1 500 e west of the star's centre, nose east; the pull there is 25 e/s², and a ship that does nothing falls into the star in 8 s;
- the zone `systemgränsen`, the system's edge: x 6 000 to 7 000, y 1 500 to 7 500, 3 000 e east of the star at its nearest;
- the zone `vapenlåset` over the field and 1 200 e beyond, where no weapon fires (`ZoneDef.noFire`), as in Bärgning: no recoil as an engine and no bomb as a push (`0077`).

The field is long so that the world wave, with the mission's largest impulse (20 000, `MissionChecks`' most), is deadly as far as the edge: its reach is 21 477 e, it hurts within a quarter of that, and at the edge's nearest point it does 177 points to a ship, more than the fighter's hull and shield together (150). Beyond the edge the wave throws what it meets and sweeps on to the far corner, 27 s after it started.

**The mission, `missions/flykten.json`** (mission format 1): the fighter with no equipment, its weapons locked by the zone, one life, a clock of 40 s that never comes into play. The events: the start's text; at 6 s "Fyra sekunder kvar!"; at 10 s the flag `novan gick`, the world wave from the star's centre with impulse 20 000, and its text; and when the wave comes to `systemgränsen`, the text "Tryckvågen nådde systemgränsen före dig." and the mission lost. The one goal, `ut`: reach `systemgränsen`. Stars: the second asks for at most 60 damage, the third for at most 11 s and 10 damage (the star's heat). The texts are in Swedish, as every shipped mission's; missions have no text keys, and English names of missions and levels are part B's (FX_R16.09).

**How it is lost.** By the wave coming to the edge before the ship (at 13.75 s), whatever the ship is doing; by a ship destroyed, by the wave, the star's surface or its heat, since it has one life. A ship the wave catches inside the edge is destroyed, so none is thrown over the edge by the wave that caught it; a ship far off, which the wave does not harm, has lost when the wave comes to the edge.

**In the campaign.** After Samlaren, as the last mission of the branch of the tether and of flight (Bogseringen, Kometen, Bärgning, Samlaren); the other branch ends with Belägringen's battle. It asks for a sling past a body that stands still, harder than Slungan's, under a clock, and a pilot who has come that far has flown every manoeuvre it needs. The campaign's description says so. Each mission is still opened by one (`0077`).

**Proven by the scripted pilot** (`MissionScripts.flykten`): from the start, at once, `Sling` past the star's flank 560 e from its centre (1.4 times the heat's reach), engine on, toward the middle of the edge. It wins in 7.6 s, with 7.1 units of fuel and no damage, with three stars, before the wave is set off; its fastest is 907 e/s. From the menu (`FlyktenTest.flyktenIsWonFromTheMenu…`) and in `ShippedMissionsTest`, the editor's check and its saving the files byte for byte among them.

### The values

Tuning format 9 is W9's one version (`0100`); its three new names are added within it, with `TuningV8ToV9`'s table and the shipped file:

| Name | Value | Meaning |
|---|---|---|
| `wave.shadowShare` | 0.4 | the share of a wave's push behind a wall or a body, 0 to 1 |
| `spin.inertia` | 0.5 | a loose object's moment of inertia over its mass times its radius squared, above 0 |
| `object.friction` | 0.2 | the friction of an impact with a loose object, 0 to 1 |

`Tuning.problem` refuses a share or a friction above 1 and an inertia of 0; the flight lab's panel stops at the last notch below 1, as for a gravity factor.

## The reference sums

The state sum covers every tuning value (`0023`), so the three new names move the reference sums:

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

### Flykten's tests

- `FlyktenTest`:
  - won from the menu by the script with three stars, before the wave is set off;
  - the wave is a world wave from the star's centre, told at 10 s with the farthest corner for its reach, and where it first comes to the edge it does more than the fighter's hull and shield;
  - the shortcut of riding the wave: a ship that waits just inside the edge, at two places, is destroyed, and one far off to the north-west is unharmed and has lost as the wave comes to the edge, at 13.75 s, told why on the board;
  - the way round outside the star's pull, with the engine alone at 500, 700 and 900 e/s, never nearer than 1 000 e, is not won; a pilot who does nothing falls into the star; the script's sling passes within 600 e, faster than the soft cap by 300 e/s, gets the star's sling bonus and takes no damage.
- `ShippedMissionsTest`: the script's three stars and the limits' margins, the editor's check and files, the campaign's order, and Novan among the bodies a ship cannot lift from, whose heat takes it.
- `ShippedMissionChaosTest` (quick, three seeds of 20 s): never locked. The run's rule that the script must win one run in each mission has a third exception, beside a limit on fuel and a guard who hears: a mission that a wave of its own ends lost when the wave comes to a zone. Random flight while the wave comes loses Flykten, which is an end and no lock; in the quick run it is over before the script takes over. The slow run, alone (`./gradlew :client-core:slowTest --tests '*ShippedMissionChaosTest*'`, 12 minutes), passes and finds no mission locked. Its counts for Flykten: after 60 s of chaos, every one of 100 runs was over during the chaos (90 lost with the ship, 9 lost as the wave came to the edge, and 1 won by the random flight and the harness's explosions); after 5 s of chaos, 38 of 40 runs were handed to the script and **the script won none**: it flies back to where the ship starts and waits there at rest before its sling, and from wherever 5 s of random flight leaves the ship that is too late; the ship falls into the star or is caught. The mission is a race against a clock of ten seconds; a pilot who wastes the first five has lost it, and the script does not try to save such a run.
- `SetupFitTest`, `AudioTest`'s inventory (`docs/material.md`) and the tester's progress file (`tools/playtest/framsteg-alla-oppna.json`) name the new files.

**Faults planted** in the mission's file, one at a time, each caught: the wave's impulse 8 000 (the edge is no longer deadly: the test of the edge, and the ship waiting by it, which is not destroyed); the loss tied to the weapon lock's zone, which the wave reaches at once (the ship far off loses at 10 s, not as the wave comes to the edge); the star exploding at 30 s (the way round wins).

### What only a person can judge of Flykten

- Whether ten seconds and the two texts are enough for a player who has just read the briefing to understand what to do, and whether the sling feels like the way out or like a trick. The script's 7.6 s leaves 6 s to the wave's coming to the edge; a person will be slower and less exact.
- Whether a player who is a little late sees the wave coming and feels chased by it, and whether one who wins before 10 s, as the script does, misses the explosion; the wave is not seen by a pilot who has left already. Moving the explosion earlier makes the mission harder; it is one number in the mission's file.
- Whether being destroyed by a wave one has not seen yet, inside the edge, is fair.
- How the explosion and the wave look (part C2's effects, W9's human check), and the star's heat near the pass.

## Reference images

Nothing was rendered for this part. Pictures that may move, for the image review to see at the next render run: any scene in which a shaped asteroid has struck something (it is drawn turned now), such as the stress level's asteroids in `RenderProbe` and the frame-time pictures; any scene in which a wave's push on a ship or an object is shaded by a wall or a body, so that it lies elsewhere a moment later (`GameRenderTest`'s scenes of the mode Waves and of explosions near walls, `FlightLabRenderTest.anExplosionInTheSandbox…` if a body lies between); and any in which loose objects strike each other or a ship off centre, whose friction now changes how they part. No reference was changed.

## Requirements

- **FX_R14.20** `klar`: `WorldWaveTest` shows the world wave reaching the whole level and set off by a mission, and `FlyktenTest` a shipped mission setting it off. How it looks is the human check's, for Flykten.
- **FX_R14.06** `klar`: `WaveShadowTest`, the push damped behind walls and bodies.
- **FX_R04.25** `klar`: `TurningObjectsTest`, loose objects that turn and get their spin from walls, bodies, objects and ships; `CameraAndSceneTest`, an asteroid drawn turned.
- FX_R09.16 stays `pågår`, as `0077` left it.
