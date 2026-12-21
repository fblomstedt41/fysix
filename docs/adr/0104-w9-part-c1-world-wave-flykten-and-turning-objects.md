# 0104 W9 part C1: the world wave, Flykten and objects that turn

**Status:** in force since part C1 was merged into `w9` (`5e70def2`); changed by the addenda at the end, of 2026-12-10 and 2026-12-11. 2026-12-10, wave W9, part C (`0099`), its first half; the visual effects of part C are C2's. Written in English at the customer's request. Changes `sim.api` (`FreeBodyState.angle` and `spin`, an addition as `0034` counts them, with the old constructor kept), `format.api` (`MissionDef.Action.WORLD_WAVE`, a new word of the action `explode` in mission format 1, `MissionFields`, `MissionChecks`), the tuning format within version 9 (three names), and the simulation. This note was written in steps with the part's commits: the physics; and the mission Flykten, with a new level and its place in the campaign.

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

## Addendum 2026-12-10: the reviews of part C1

The part's four reviews (`scratchpad/w9-reports/`, not in the repository): missions (`banor-del-c1.md`, D1–D3, N1–N6), requirements (`krav-del-c1.md`, D1–D2, N1–N5), physics (`flyglabb-del-c1.md`, D1–D2, N1–N7) and architecture (`arkitektur-del-c1.md`, D1–D2, N1–N8). What is above stands as written; where this addendum differs, this addendum holds.

### Flykten, made again (missions D1–D3, N1–N3)

The first Flykten did not play as it said. Holding the throttle round the star 1 000–1 350 e out won with three stars, since inside Novan's range of 7 000 e the engine may go to the soft cap plus the escape speed and nothing falls back (D1). The star exploded at 10 s, after a typical win at 7.6 s, so the wave was seen mostly in losses, and the win's summary told of a wave that had not come (D2). Every loss was told as the wave's, also a dive into the star at 3.5 s (D3). The warning at 6 s came after the pass (N2), and the script passed the star 454 e from its centre, not 560 (N3).

**The new design.** The star goes **5.5 s** after the start, before any ship can be out, and its wave chases every flight to the edge.
- **Novan's range is 2 500 e** (was 7 000). Within it the engine's higher limit and the star's sling bonus give a run past the flank its speed; a way round outside it is held near the soft cap and falls back to it. What makes the way round lose is the early explosion and the farther edge: with the range planted back at 7 000, the test's sweep of ways round still loses, but the reviewer's way by (2 000, 6 400) is then lost at the edge instead of being taken by the wave.
- **The field is 32 000 × 9 000** (was 24 000), and the system's edge, the zone `systemgränsen`, lies **3 500 e** east of the star (x 6 500 to 7 500, was 6 000 to 7 000). The wave's reach is now 29 347 e; it hurts within a quarter of that, and at the edge's nearest point it does 209 points, more than the fighter's 150, so a ship it catches inside the edge is still destroyed. It comes to the edge at 5.5 + 3 500 / 800 = 9.875 s.
- **The events:** at the start "Novan exploderar strax! Full gas mot dess norra flank!"; at 2.5 s "Tre sekunder! Tätt förbi Novan, sedan österut.", before any run passes the star (the script passes at 3.9 s); at 5.5 s the flag, the world wave and "Novan exploderade! Vågen jagar dig: ut över gränsen!"; when the wave comes to the edge "Tryckvågen nådde systemgränsen före dig." and the mission lost.
- **Each loss told by its cause** (D3): a ship destroyed before the star goes is told "Novans hetta eller yta tog skeppet. Passera tätt, men utanför hettan."; one destroyed after it, "Tryckvågen hann ikapp skeppet. Dyk mot Novans flank genast."; the wave at the edge, as above. A ship that the star destroys after 5.5 s is told it was the wave; the wave reaches any ship that close within half a second. The summary of a loss names every end: the star's heat, its surface, its wave and the wave at the edge, with the one advice that fits them all. The summary of a win, a wave sweeping out behind the ship, is now always true: every win comes after 5.5 s. The 40 s clock still stands behind it all and is never reached.
- **The briefing** says what is true: the star goes in five and a half seconds, the way round outside its pull is too long and the wave takes a ship there, and a run past the flank close but outside the heat is the way out.
- **The script** (`MissionScripts.flykten`) no longer uses `Sling`: from wherever the ship is, it holds the throttle with the nose at a point beside the star's flank on the ship's side, 700 e from its centre (1.75 times the heat's reach), until past the star, and then at the middle of the edge. It wins in **8.36 s** with three stars, 8.4 units of fuel and no damage, passing the star **482 e** from its centre (the heat reaches 400) with the sling bonus; when the star goes it is 1 444 e out, and the front is some 1 200 e behind it when it crosses the edge. The third star asks for 11 s and 10 damage.

**How the way round was shown to lose** (D1). With the reviewer's way of flying (the throttle held, the nose at a waypoint until past the star, then at the edge), `FlyktenTest.theWayRoundOutsideTheStarsPullIsCaughtByTheWave…` flies the reviewer's two ways, aiming at (2 000, 6 400) and (2 000, 5 200), and a sweep of sixteen waypoints from x 1 000 to 4 000 and 1 300 to 3 400 e above the star; every flight that keeps 1 000 e or more from the star is lost (the wave takes them, at 7.3 and 9.7 s for the reviewer's two). A probe that flew 63 waypoints (x 1 000 to 4 000, 500 to 4 000 e above the star) found no win that kept 800 e out.

**How a person's time was judged** (the probe's grid, not in the repository): the same held throttle, with a wait of 0 to 3 s before it and the nose at a point 300 to 1 400 e above the star. It wins after a wait of up to 2 s aimed 500–600 e out, up to 1.5 s aimed 500–800 e out, up to 1 s aimed 500–1 000 e out, and with no wait aimed 400–1 200 e out (28 of 72 flights); aimed 300 e out it meets the star, and after 3 s every flight is lost. The briefing is read before the start, the start's text takes about 1.4 s to type at the board's 40 characters a second, and the warning comes at 2.5 s. Whether that is fair for a first try is the human check's (`grindrapport.md`); `FlyktenTest` keeps the six flights aimed 500 and 600 e out after 0, 1 and 2 s as wins.

**The chaos runs.** The quick run's 20 s of chaos always outlast Flykten, which is over by 9.9 s whatever is flown; no script can then win, so the exception stays. It now says only what its comment says (missions N1, requirements N2, architecture N3): `ShippedMissionChaosTest.ownWorldWave`, a mission that sets off a world wave of its own at a time and is lost when a wave comes to a zone. `theRunsExceptionForAWaveIsOnlyForAMissionsOwnWorldWaveSetOffAtATime` shows it false for Flykten with the wave set off at the start, with an explosion in place of the world wave, and with the wave at the edge winning instead. The script now flies from wherever the ship is, so after a short chaos it can win; the slow run's counts are below.

**N4 (the end of the tether branch)** and **N5 (Rivningen's reactor throws the ship at 40% of before, top speed 1 265 to 776 e/s)** are left to the customer and the human check. **N6 (cargo that turns is not drawn turned)** is a question in `grindrapport.md`.

### Physics (physics D1–D2, N1–N4)

- **A heap comes to rest** (D1). Three stones heaped on a planet jittered for ever and the top one turned, about 0.6 rad in 30 s; the object friction held the heap and turned the old jitter of its contacts into a turn. Two changes:
  - the friction of an impact between objects (`LooseCollisions.rub`) acts only when they close faster than gravity presses them together in a step, `Mover.RESTING_FACTOR` (2) times the step times the stronger pull either feels; things that lie on each other meet without friction, as before W9;
  - an object that lies on a wall or a body (a resting contact, as `Mover` has always told them) and slides slower than `Mover.REPORT_SPEED` (1 e/s) is at rest: it is slowed as before W9 and its spin is 0.
  
  `TurningObjectsTest.aHeapOfStonesComesToRestOnAPlanetOnAFloorAndInANotch`: three stones on a planet and on a floor of more friction and less bounce than the standard wall, and two stones in a notch of walls at 45°, settled 30 s and watched 30 s: none moves 0.01 e or turns 0.01 rad; on the planet and the floor none goes faster than 0.05 e/s. In the notch the speed still jitters below 0.5 e/s, as it did before W9 (the reviewer measured 0.53–0.68 e/s on `f007847f`), though nothing moves.
- **A moving body's shadow** (D2): the bodies are now taken where they stood when the wave started (`Waves.bodyX`, `bodyY`, `inside`, kept per wave and summed with it), and a body the wave started inside does not shade it. A moon at 120 e/s that moved over a blast 2 e off its leading face stopped shading; now `WaveShadowTest.aMovingMoonShadesFromBothItsFacesAsItStoodWhenTheBlastCame` gives 0.4 through the moon from both faces and the full push on the blast's own side.
- **The grace is a tuning value** (N2): `wave.shadowGrace`, 1 e, in tuning 9 (`TuningV8ToV9`). Its two edges: a wave whose centre lies deeper than the grace inside a wall shades everything, its own side too; and a wall no thicker than the grace does not shade a blast on its face. No shipped wall is that thin (the reviewer's estimate: 30 e or more over all 79).
- **The most spin** (N4): `spin.most`, 25 rad/s, about a quarter of a turn a frame at 60 frames a second; what a contact would add beyond it is lost. `TurningObjectsTest.noObjectTurnsFasterThanTheTuningsMostSpin`.
- **What else moved** (N1), measured on the scripts: Kometen 44.53 s and 13.55 fuel before W9, 43.93 s and 13.32 now; Bärgning 58.66 s and 29.54 before, 58.68 s and 29.68 now; the lab's pendulum 6.92 s before, 6.93 s now (7.01 ± 0.21); all three stars and every requirement as before. The other ten missions are unchanged.
- **Not changed:** the small energy rise of one resting two-stone contact (N3) and speeds above the hard cap after object impacts (N5), both from before W9; shots and waves give no spin, only contacts (N7).

### Requirements (requirements D1–D2, N1, N3–N5)

- **D1:** `WorldWaveTest.fromTheUpperRightQuarterAWorldWaveReachesTheLowerLeftCorner`: from (5 000, 2 500) of a field of 6 000 by 3 000 the reach is to (0, 0), and an object by that corner is pushed toward it by the right impulse. With the reach planted to the upper right corner it fails. FX_R14.20 was only partly shown until this commit; with it, it stays `klar`.
- **D2:** `TurningObjectsTest.aStoneThatStrikesAPlanetAtASlantLeavesItTurning`: a stone onto a planet's top at 45°, its speed along the surface and its spin as `body.friction` gives them. Planted, no turning at bodies, it fails.
- **N1:** `WaveShadowTest.aShotBehindAWallIsPushedByTheShadowsShare`. Planted, shots unshaded, it fails.
- **N3:** the README's row no longer names the lab as its evidence.
- **N4:** `FlyktenTest` pins the explosion at 5.5 s and the warning at 2.5 s.
- **N5:** the sentence above that "a spinning stone that strikes it is driven along by its spin" is read from the code, not shown by a test.

### Architecture (D2, N1, N2, N7, N8)

- **D2:** `granssnitt.md`'s `TuningSet` row has a dated addendum on version 9: 82 simulation names.
- **N1:** `SimApiContractTest.aLooseObjectsStateMadeWithTheConstructorOfBeforeW9HasNotTurned`.
- **N2:** every loose object that is not anchored turns: stones and asteroids, cargo, containers and mines that are not anchored, and the team modes' ball, flags and crystals when loose. Only asteroids are drawn turned. The question is in `grindrapport.md`.
- **N7:** a world wave's `reach` must be 0 (`MissionChecks`), so the field stays free; `WorldWaveTest` shows one with a reach of 500 refused.
- **N8:** `FreeBodyState.angle`'s Javadoc says it is not wrapped.
- **D1** (merging: the four conflicting files, `novan.json` saved again in the merged level 9 with C2's and E's fields, the generated documents) is the merge's, as the coordinator asked; nothing was merged here.

### The reference sums

Two more names (`wave.shadowGrace`, `spin.most`) and, in a scene with a wave and a body, the bodies' places kept per wave are summed now:

| Sum | Before W9 | Part C1 | After the review fixes |
|---|---|---|---|
| `DeterminismTest` | `0xf4e9a937045e0a77` | `0x20df7e041f97854e` | `0x3dc6b311882869e2` |
| `MatchDeterminismTest` | `0x67babce9189b0f90` | `0x258bcfd3d5d24b8d` | `0x4ba26170f03cd841` |
| Replay v1 sample's end | `65d12372cebf7c6f` | `dfa1070746051082` | `af15a76ba4d009e6` |
| The lab's flight after 120 s | `0x3109249f7b185a09` | `0x7688be876f811834` | `0x2b919ad11f9020d8` |

With the five new names left out of the loop in `World.stateHash` (a change made for the check and put back), all four gave the values before W9: `0xf4e9a937045e0a77`, `0x67babce9189b0f90`, `65d12372cebf7c6f` and `0x3109249f7b185a09`. None of the four scripts sets off a wave beside a body, turns anything, or heaps anything.

`./gradlew labb`: 98 of 98 requirements and 6 of 6 guide values.

### Tests and faults

New or changed: `TurningObjectsTest` (the heap, a planet's turn, the most spin), `WaveShadowTest` (a moving moon, a shot), `WorldWaveTest` (the upper right quarter, a world wave's reach refused), `SimApiContractTest` (82 names, the two values' limits, the old constructor), `LookTuningFormatTest`, `FlyktenTest` (made again for the new design), `ShippedMissionChaosTest` (the narrowed exception and its test).

**Faults planted**, one at a time or in different places at once, each caught by the test named and taken out again:
- the reach always to the upper right corner (`fromTheUpperRightQuarter…`);
- shots unshaded (`aShotBehindAWall…`);
- the shadow from the bodies where they are when the front arrives, the old rule (`aMovingMoonShades…`);
- no turning at bodies (`aStoneThatStrikesAPlanet…`);
- no most spin (`noObjectTurns…`);
- the object friction in every contact, and the still contact turned (`aHeapOfStones…`, which failed with each before its fix: 0.59 rad on the planet, then 1.65 rad in the notch);
- in Flykten's files: the star's range back to 7 000 e (`eachLossIsToldByWhatCausedIt`: the way round is lost at the edge, not taken by the wave; the sweep still loses); the wave's impulse 8 000 (the edge no longer deadly: `theStarExplodesBeforeAnyShip…`, `aShipThatWaitsForTheWave…` and `eachLossIsTold…`); and the texts of the star's loss and the wave's swapped (`eachLossIsTold…`).

**The slow chaos run**, alone under `nice` (`./gradlew :client-core:slowTest --tests '*ShippedMissionChaosTest*'`, 4.5 minutes; a first try was ended when its Gradle daemon was killed from outside and was run again): passes, no mission locked. Flykten: after 60 s of chaos all 100 runs were over during the chaos (lost with the ship); after 5 s, 38 of 40 were handed to the script and it won none. The script now flies from wherever the ship is, but 5 s of random flight leave 4.9 s before the wave comes to the edge, which no flight from there makes; the exception, narrowed, still carries the rule for Flykten. Every other mission's counts are as before this round.

## Addendum, 2026-12-11: a stone at rest on stones stops turning (the W9 gate's flight-lab review, D1 and N4)

The W9 gate's flight-lab review (`w9-reports/flyglabb-grind.md`, on `w9` at `644e0d53`) found one defect in the fix of C1's D1.

**What was wrong (D1).** The fix had two parts:

- (a) A contact between loose objects pressed together by no more than gravity in a step gets no friction (`LooseCollisions.collide`, the gate before `rub`).
- (b) An object lying still on a wall or a body stops turning (`Mover.bounce`, the "still" rule).

Part (a) took away the one thing that changed a spin in an object contact. Part (b) covers walls and bodies only. So a stone that came to rest touching only other stones kept the spin it had when it stopped, for ever. In the judge's probes:

- all 45 of 45 stones that ended still in a cradle of two stones kept turning, at up to 0.075 rad/s;
- in random bins, 11 of 458 still stones turned, the worst 33.7 rad in ten minutes.

**What was done.** A gated contact between loose objects now has the still rule of walls and bodies (`LooseCollisions.rest`). When the two slide along each other at less than `Mover.REPORT_SPEED` (1 e/s), measured from their velocities without their spin, each of the two that can turn stops turning. This is the judge's second suggestion. A contact harder than the gate keeps its friction, as before. Like the wall's rule, it only takes spin away, so it adds no energy; the angular momentum of the spin it stops is lost, as at a wall.

**Test.** `TurningObjectsTest.aStoneDroppedTurningIntoACradleOfStonesStopsTurningWhenItComesToRest` (FX_R04.25):

- A small stone is thrown across two large ones lying on a floor, from fourteen places and speeds, under gravity 35 and 80.
- It comes in turning, at up to 7 rad/s.
- At least 10 of the 14 come to rest in the cradle (all 14 do), and each of them has a spin of exactly 0 and turns less than 0.01 rad in 30 s.
- Without the change it fails: the first drop turned 0.69 rad in 30 s while lying still.

**The judge's probes, run again on this build** (`PCradle`, `PBin`, `PPyr`, compiled against it in the session's folder, not in the repository):

| Probe | Before | After |
|---|---|---|
| Cradle, 315 drops | 45 still in the cradle, 45 turning, up to 0.074 rad/s | 45 still in the cradle, 0 turning |
| Bins of 24 stones, g 20/35/50/80, 5 seeds | 11 of 458 still stones turned more than 0.01 rad in 60 s | 2 of 451 |
| Ten-stone pyramid, r 25, g 35 and 80 | one stone at 0.040 / 0.156 rad/s while the pyramid creeps | no stone turns; the creep of 0.4 to 2 e a minute is as before, and at g 80 the pyramid falls at minute 9 and then rests |

Of the two bin stones that still count:

- **g 20, seed 4:** a stone between two stones turned 0.031 rad and then stopped. Its spin is 0 at the end.
- **g 35, seed 5:** a stone lying on the floor, pressed by two stones, turns at 0.0105 rad/s. A contact pressed by others' weight is not "resting" by `Mover`'s test, so this is the review's N1, not D1. N1 is left as the review left it.

**The reference sums do not move:** `DeterminismTest` `0x3dc6b311882869e2`, `MatchDeterminismTest` `0x4ba26170f03cd841`, and the lab's flight after 120 s `0x2b919ad11f9020d8`. `./gradlew labb` gives 98 of 98 requirements and 6 of 6 guide values. None of the three scripts has loose objects lying still on each other.

**N4: what `spin.most` is.** In the addendum of 2026-12-10, "Physics", 25 rad/s is said to be "about a quarter of a turn a frame at 60 frames a second". That is wrong. 25 / 60 = 0.417 rad a frame, which is 24°, or **1/15 of a turn a frame**. The value is unchanged.

**What only a person can judge** is unchanged: whether 25 rad/s looks like spinning or like flicker, and whether a stone that stops turning at rest looks right.


## Addendum 2026-12-11: the W9 gate's levels review, and Flykten made a little easier

The W9 gate's levels review (`scratchpad/w9-reports/banor-grind.md`, on `w9` at `644e0d53`, not in the repository) found one defect, D1, and five notes, N1–N5. On 2026-12-11 the customer answered the gate's question on Flykten (recorded word for word in `0107`): "Flykten (the star that explodes) is now tight: a player must start within about 2 s and aim 250–550 e above the star's surface; 28 of 72 test flights won. Make it easier now, or judge it in the play test?" — "Make it a little easier (Recommended)", whose option read "E.g. the star explodes a second later and the warning comes before the last chance to start; the sling must still be the only way out." What is above stands as written; where this addendum differs, this addendum holds.

### A ship that has won is hurt no more (D1)

**What was wrong.** The game shows the world for 2 s after a match's end (`GameMatch.END_SECONDS`), and the world goes on in that time. In Flykten the wave is still deadly just past the edge (at the zone's far side, 4 500 e from the star, it does some 155, more than the fighter's 150), and it runs at 800 e/s where a ship past the star's range falls back to the soft cap. The reviewer's held-throttle flights won 28 times, and in 12 of them the wave destroyed the ship 0.7–2 s after the win: the board had said "uppdraget klart", and the results counted "förluster 1, krascher 1". Two of the six wins `FlyktenTest` keeps were among them.

**The fix, a rule of the simulation's missions.** Once a mission is won, nothing hurts a player's ship: `Combat.hurt` and `Combat.destroy` pass over a ship that `Mission.spares`, which is a player's ship (the first slots, one per player) of a mission that is over and won. A wave still throws it, a body still stops it; it takes no damage and is not destroyed, by a wave, a shot, a crash, a star or anything else. A lost mission spares nothing, and the computer's ships are hurt as before.

**Why this one.** The reviewer named three ways; this is the first.
- **It is general.** Any mission whose world goes on after a win can do it: a wave, a turret, a mine, a star. A ship that has won and is then destroyed on the screen, with a loss in its results, is wrong in every one of them, so the rule belongs to missions, not to Flykten's data.
- **The other two only mend Flykten.** A wave weaker past the edge, or an edge so far that the front cannot catch a winner in 2 s, would hold for this level and this impulse, and each change of Flykten's timing (below) would have to be checked against it again.
- **The game cannot do it alone.** The only way into the simulation is `Simulation.step`. The game could stop the world at the end, but then the wave would stand still in the very picture `summaryWon` describes ("Bakom dig sveper Novans tryckvåg ut genom systemet").
- **What the results count is unchanged otherwise.** Stars, time, fuel and damage were already fixed at the end; the table's losses and crashes now hold none after a win.

**Tests.** Each was run before the rule and failed:
- `MissionMatchTest.aPlayersShipIsNotHurtOnceTheMissionIsWonButTheComputersShipsStillAre` (`sim`): a world wave set off at the start, 1 000 e from the player's ship and from a computer's ship, where it takes 180. Won at 3 s, after the wave came: the ship was destroyed on the way. Won at 0.5 s: the player's ship takes nothing, the computer's is destroyed. Lost at 0.5 s: the player's ship is destroyed. Before the rule the won run's ship was hurt.
- `FlyktenTest.aShipThatHasWonIsWholeWhileTheEndIsShownThoughTheWavePassesIt` (`client-core`): a held-throttle run that starts late and still wins, played from the menu through the end display to the results. The front comes to the ship after the win and throws it, the ship stays whole, and the results row of player 1 shows 0 losses and 0 crashes. Before the rule the ship was destroyed while the end was shown.

- `TestPlayPanelTest.aMissionsPanelShowsTheTimeFuelAndDamageItsStarsAreJudgedBy` asked that a blast set off before a test mission's win hurt the ship after it, to show that the editor's panel leaves that damage out. The blast now does not hurt the ship; the test asks that, and the panel still shows the damage the mission judges.

**The reference sums do not move.** `DeterminismTest` (`0x3dc6b311882869e2`) and `MatchDeterminismTest` (`0x4ba26170f03cd841`) pass as they stand: neither plays a mission, and the rule keeps no state of its own; it reads the mission's end, which was summed already.

**Faults planted** in `Mission.spares`, one at a time, each caught by the `sim` test and taken out again: every ship spared, the computer's too ("the computer's ship is taken as before"); a lost mission sparing too ("lost before the wave came: the wave takes the ship").

### Flykten a little easier (the customer's answer; the review's N1)

**What was tight.** The reviewer measured that a held-throttle run had to start by about 2.1 s (2.0 s turning first, 1.5 s with a feathered throttle), aimed 250–550 e above the star's surface, and that the warning at 2.5 s ("Tre sekunder!") came after the last chance to start. 28 of the 72 held flights of the addendum above won.

**The change, in data** (`missions/flykten.json`; the level is unchanged):
- **The star explodes at 6.5 s** (was 5.5). The wave comes to the edge at 6.5 + 3 500 / 800 = 10.875 s.
- **The warning comes at 2 s** (was 2.5) and says to start: "Starta nu! Full gas tätt förbi Novans norra flank, sedan österut." Its first words are on the board at about 2.25 s, a second before the last held start that wins (3.3 s). The old text counted three seconds, which no longer fits, and a count is no use to a player who has not started.
- **The briefing** says "sex och en halv sekund". The start text, the loss texts and the summaries are unchanged; they name no time.
- The stars are unchanged (the third: 11 s and 10 damage). The script still wins in 8.36 s with three stars, passing 482 e from the star's centre; later and wider wins now often earn two.

**Why a second, and not the edge too.** With a probe that flies the reviewer's hands from the files changed in memory (scratch code, not in the repository), five variants were measured. The latest start is the latest wait, in steps of 0.1 s from 1 s, after which a run aimed 300–1 500 e above the star's centre (steps of 50) still wins; "of 72" is the reviewer's grid (waits 0–2.5 s by 0.5, aims 300–1 400 e by 100); "keeping 1 000 out" counts the wins, among 323 held waypoint flights (x 500–4 500, 300–4 000 e above the star) and 110 arcs (a heading of 20–120° for 0.5–5 s, then the edge), that never came within 1 000 e of the star's centre.

| Variant | Latest start: held / turn first / 70 % throttle | Held wins of 72 | Wins keeping 1 000 out (widest win) | The script |
|---|---|---|---|---|
| 5.5 s (the gate) | 2.0 s / 1.9 s / none | 28 | 0 (853 e) | 8.36 s, 3 stars |
| **6.5 s (chosen)** | **3.3 s / 3.2 s / 2.0 s** | **51** | **2 (1 099 e)** | **8.36 s, 3 stars** |
| 6.5 s, the edge 500 e farther | 3.3 s / 3.1 s / 1.9 s | 46 | 1 (1 011 e) | 9.16 s: the third star's 11 s would have to grow |
| 7.0 s, the edge 500 e farther | 4.0 s / 3.7 s / 2.5 s | 54 | 3 (1 114 e) | 9.16 s |

The chosen variant widens the window by more than a second for every hand and nearly doubles the held wins, as the customer's option said, and changes one number. A farther edge gave no later start and needed a new third star.

The held grid after the change (as the reviewer's: columns aim 300…1 500 e out in steps of 100; a digit is a win with that many stars; `S` the star took the ship, `w` the wave, `e` lost at the edge):

```
held wait 0.0: S233333333333
held wait 0.5: SS33333333333
held wait 1.0: SS333333333ee
held wait 1.5: SS33333333eee
held wait 2.0: SS2333333eeww
held wait 2.5: SS233333ewwww
held wait 3.0: SS2333ewwwwww
held wait 3.5: SSwwwwwwwwwww
```

A player who reads the start text first and starts at 1.5 s now wins aimed 500–1 200 e out (250–950 e above the surface), where the gate's files allowed 500–800 e.

**The sling is still the only way out.** Every win the probes saw passes within 1 100 e of the star's centre, deep in its pull (2 500 e range), where the engine's higher limit and the sling bonus give the speed. The reviewer's two ways round, aiming at (2 000, 6 400) and (2 000, 5 200), are taken by the wave at 10.57 s and 8.12 s (1 309 and 1 098 e from the star at their nearest). The test's sweep of sixteen waypoints loses every flight that keeps 1 000 e out, as before. What widened is the corridor of the sling: wins keeping 800 e out went from 1 waypoint flight and 2 arcs to 26 and 13, and two flights won keeping just over 1 000 e (the widest 1 099 e). Planted at 8 s, the explosion lets the way round win (the sweep's waypoint (3 000, 6 500) won 1 011 e out, and a run started at 4 s won): the window cannot be widened by the clock alone much further.

**Tests** (`FlyktenTest`; each run on the gate's files and seen to fail first):
- `theStarExplodesBeforeAnyShipIsOutAndItsWaveIsDeadlyAsFarAsTheEdge` pins the explosion at 6.5 s and the warning at 2 s (`NOVA`, `WARNING`).
- `aRunStartedOneSecondAfterTheWarningStillWinsAndOneStartedAtFourSecondsDoesNot`: held runs started at 3 s aimed 500 and 600 e out win; held runs started at 4 s lose at every aim from 300 to 1 500 e. On the gate's files the first run started at 3 s was taken by the wave.
- `aShipThatHasWonIsWholeWhileTheEndIsShownThoughTheWavePassesIt` (D1) now flies a run started at 3.2 s, aimed 600 e out: it wins, the front throws it after the win, and it is whole.
- The other tests stand as they were: the way round and the sweep lose, the six flank runs after 0–2 s win, each loss is told by its cause, the script wins from the menu with three stars. `ShippedMissionChaosTest`'s planted variants of Flykten now look for the explosion at 6.5 s.

**Faults planted** in the mission's file, one at a time, each caught and taken out again: the explosion back at 5.5 s with the warning at 2 s (the run started at 3 s, aimed 500 e out, is taken by the wave at 5.95 s); the explosion at 8 s (a run started at 4 s wins, and the sweep's way round by (3 000, 6 500) wins).

**What only a person can judge.** Whether 6.5 s and a warning to start at 2 s feel fair for a first try; whether "Starta nu!" is read in time; whether a run that wins late, with the wave throwing the ship past the edge after the win, looks like an escape; and whether two stars for a late or wide win is right.

### The slow chaos run

`./gradlew :client-core:slowTest --tests '*ShippedMissionChaosTest*'`, alone under `nice` (5 min 11 s, on `45d320b8`, with the rule of D1, the later star and Belägringen's moon): passes, no mission locked. Flykten: after 60 s of chaos all 100 runs were over during the chaos (lost on its one life); after 5 s, 38 of 40 were handed to the script and it won none (38 lost on lives), as before this addendum: 5 s of random flight still leave no flight that beats the wave, and the narrowed exception carries the rule for Flykten. Every other mission ended or was won by the script; their counts are in `client-core/build/chaos/uppdrag.md` of that run.

### A note on the render tests

`./gradlew :client-gdx:renderTest` on these commits failed three tests before the new reference: `editor-mother.png` (this round's moon; replaced in its own `golden` commit after the image review approved it), and two others: `game-mission-together.png`, whose reference is still W8's look (it was not among the 49 references W9 installed in `644e0d53`), so it fails without this round too; and `FlightLabRenderTest.theFirstViewShowsTheShipStandingOnThePlanetWithReadableText` ("the gravity arrow points down into the planet: 6 pixels"), which shows the flight lab's level, not a mission, and so cannot meet the rule of D1. I did not render the commit before this round to show the second fails there too. Both are left to the image review.

## Addendum 2026-12-11, later: the wave seen in every win (the W9 gate's levels review, round 2)

The levels review's second round (`scratchpad/w9-reports/banor-grind-runda-2.md`, on `w9` at `83bd8af0`, not in the repository) found one defect, D1, and among its notes N2 on Flykten. What is above stands as written; where this addendum differs, this addendum holds.

### What was wrong (D1)

With the star going at 6.5 s, a run that starts at once and passes close is some 2 200 e ahead of the star when it explodes. The camera follows the ship at 0.45–0.65 px per e, so a 1 280 × 720 pane shows 1 050–1 430 e to each side. The reviewer measured that the wave's ring never crossed the pane in 6 of 103 wins from the menu (the script among them), and crossed it for at most 0.5 s in 5 more. The run the briefing teaches was the one that never saw the chaser. `FlyktenTest` said otherwise: it counted the front "within the camera's widest view" when it was less than 2 400 e behind, but 2 400 e is `camera.maxView`, the most the camera can show, not what it showed.

### What was done: the camera goes to the star when it explodes

The event `novan` now also moves the camera (the action `camera`, `0067`, FX_R08.13) to the star's centre (3 000, 4 500) for 1.5 s. It is data only, in `missions/flykten.json`. The game already carries the action out: the shared camera looks at the place for the seconds given, at the zoom it had, and then goes back to the player. The simulation only tells it (`SimEvent.CameraMoved`), so no flight changes. The script's run is the same as before (from the menu it wins at 8.35 s with three stars), and every other test of the mission passes unchanged.

**Why this, and not a marker at the edge.**
- The review asked that the wave be *seen*. A marker at the pane's edge would point at the front, but the ring, the flash and the bent grid would still be off the picture.
- The action was made for this ("Ett uppdrag ska kunna styra kameran till en plats en stund och sedan lämna tillbaka den", FX_R08.13), and no shipped mission used it yet. A marker would be new client code that only one mission needs.
- Centred on the star, the pane shows the flash and the ring from its start until it passes the pane's corners, whatever the run. A camera that frames both the star and the ship would need a new meaning for the action, which `MissionGameTest` pins as "the camera goes to the place".
- Both together were not needed: the cut shows every win the explosion and the wave starting out, and the board says "Vågen jagar dig" at the same moment.

**Why it does not make the mission harder.** I measured this with a probe flown from the menu (scratch code, deleted after):
- **A run that is near the star at 6.5 s keeps its ship in the picture all the time.** These are the late starts (held, waits 2.5–3.3 s, 258–691 e from the star's centre at the explosion), which still have the heat to pass. The camera on the star's centre shows a ship that close.
- **A run already past the star loses its ship from the picture for up to the 1.5 s.** These are the fast starts (wait 0, some 2 260 e out; wait 1.5, 1 209 e out, 0.7 s off the picture; wait 2, 872 e out, 0.2 s). They are past the heat and in open space, nose east, with nothing to meet before the edge.
- Whether that cut is a help or a nuisance to a person is the human check's.

### Tests and faults

- **New: `FlyktenTest.everyWinSeesTheStarExplodeAndItsWaveCrossThePicture`.** It plays from the menu, as the game draws it at 1 280 × 720, and measures each frame whether a ring of the pane (`GamePane.rings`, in the pane's pixels) passes through the pane. It counts that time from the start to the results. It flies the script; held runs started at once aimed 400, 600 and 800 e above the star's centre (the review's runs that never saw the wave); and later held runs (2 s at 600 e, 3.2 s at 500 e). Each must win, and in each the ring must be in the picture for 1 s or more.
  - Measured: 1.77 s in the script's run and in the three started at once; 5.53 s and 6.42 s in the later ones.
  - Before the camera move, the script's run had 0.00 s and the test failed. That run is the fault planted: the mission without the move.
- **Changed: `theStarExplodesBeforeAnyShipIsOut…`.** It no longer counts "ahead < 2 400" as seen. It asks only that the ship is out ahead of the front, and names the new test for what the pane shows.
- **New: `FlyktenTest.theWholeWarningIsTypedBeforeTheLastStartThatWins`** (the review's N2, below). The board, from the menu, has typed the whole warning by 3.12 s on the mission's clock. Before the change it took until 3.62 s, and the test failed.

### The warning shortened (N2)

The warning was "Starta nu! Full gas tätt förbi Novans norra flank, sedan österut." (65 characters). "Starta nu!" was on the board by 2.23 s, but at the board's 40 characters a second the whole was typed only at 3.60 s. That is after the last held start that wins (3.3 s held, 3.2 s turning first), so a player who read to the end before acting had lost. It is now **"Starta nu! Tätt norr om Novan, sedan österut!"** (45 characters), typed by 3.12 s. "Full gas" went: the start text has just said it ("Full gas mot dess norra flank!"), and "Starta nu!" asks for the same. The way (close, north of the star, then east) is kept.

### Corrections

- **Two stars come from the heat, not from a late or wide pass.** The addendum above says "later and wider wins now often earn two", and asks whether "two stars for a late or wide win" is right. That was wrong. In the reviewer's flights (N2) every two-star win passed within the heat and took 10–20 damage. All 99 wins that kept 900 e or more from the star's centre earned three (10.0–10.9 s, no damage). The third star asks for 11 s and at most 10 damage, so grazing the heat is what costs it. These figures are the reviewer's; I did not fly them again.
- **The front at the script's win.** The addendum of 2026-12-10 says the front is "some 1 200 e behind" the script's ship when it crosses the edge. That was true with the star at 5.5 s. With 6.5 s the reviewer measured 2 044 e. `docs/waves/W9/grindrapport.md` is corrected.

### What only a person can judge

- Does the cut to the star read as "the star exploded, the wave is coming", and is the jump back to the ship clear, or jarring?
- Does a fast run, whose ship is out of the picture for 1.5 s in open space, feel any less in control?
- Is the shorter warning clear enough without "Full gas"?
- Whether the flash, the sound and the short slowdown add to it, I cannot see or hear.

## Addendum 2026-12-11, latest: a heap at rest stops turning (the W9 gate's flight-lab review, round 1, B1)

The W9 gate's flight-lab review (`docs/waves/W9/flyglabb.md`, B1) found that stones and asteroids lying still in a heap two or more deep keep turning for ever. In its flat bins of 40 stones, 20 to 34 turned while none moved 0.5 e, the worst 15.5 rad a minute; on a planet, asteroids that had not moved 0.02 e in ten minutes turned up to about 380° a minute.

### The cause

The reviewer's reading holds, with one addition.

- **The gate.** In a heap the weight of the stones above makes every contact jitter: the speeds of the stones swing by several e/s from one step to the next, though they go nowhere. So most contacts between objects close faster than the gate of `LooseCollisions.collide` (2 · g / 120 a step). They get the friction of `rub`, which turns the jitter into spin, and never reach the still rule, `rest`.
- **The addition: the floor too.** The bottom row's contacts with the floor or the planet are pressed by the same weight, so `Mover` does not find them resting, and its still rule (`Mover.bounce`, "still") does not hold either. The friction of `Mover.slideAndTurn` then turns the bottom stones by the jitter of their speed along the floor. In my first trials, after the stones touching only stones were stopped, it was the bottom row and the stones against the side walls that still turned.
- **Even the gated contacts.** Two in three of the contacts below the gate slide along each other at 1 e/s or more by their speeds, which is too fast for `rest`.

Measured in a settled bin of 40 stones under gravity 80 (seed 2 below), over 10 s after two minutes: 62 % of 54 734 contacts between objects were above the gate, and 64 % of 17 340 contacts with a wall were not resting. In those 10 s no stone moved 0.1 e.

So a rule that reads the speeds of one step can seldom tell a stone at rest in a heap. I did not run the review's first suggestion, the still rule for every contact by its slide alone: in the count above only one contact in four slid slower than 1 e/s. I tried these, each on the bins and planet heaps below:

- the still rule judged by where two that met had moved in the step, instead of their speeds; and the same for walls and bodies, with the step's turn undone;
- no bounce for contacts below the gate, or for contacts already closed when the step began;
- speeds taken out where the separation pushes two apart.

Each left stones turning in most of the bins under gravity 50 and 80: 6 to 40 of 40 in each, up to tens of radians a minute. The last two did not quiet the jitter either: it comes from settling one contact at a time, once a step, not from the bounce.

### What was done: an object is judged by its drift

Each loose object now has a **drift** (`FreeBodies.driftX`, `driftY`): how far it moved in each step, smoothed over half a second (`LooseCollisions.DRIFT_TIME`, 0.5 s; each step adds 1/60 of the new value). The movement is measured against the body nearest the object within that body's reach, so a stone on a moon in orbit drifts as the moon does not; where no body reaches, it is measured against the level. Over a few steps the jitter cancels: a stone that goes nowhere has a drift of a small fraction of an e/s, while the speed of one step may be 10 e/s.

At the end of each step, after the impacts and the separation (`LooseCollisions.settle`), an object that touched anything in the step and whose drift is under `Mover.REPORT_SPEED` (1 e/s, the speed of the other still rules) is at rest. "Anything" means a wall, a body, a ship or another object. An object at rest:

- stops turning: its spin is 0;
- does not turn in the step: its angle is put back to what it was before it moved.

The second part matters for the bottom row. The floor's friction gives such a stone a spin during its move, and it turns by that spin in the same step. With only the spin stopped at the end of the step, the bottom row of a planet heap still turned, one asteroid by 7.8 rad a minute.

Like the other still rules, this only takes spin away, so it adds no energy. Nothing else changes:

- The two still rules of a contact (`rest`, `Mover`'s "still"), the gate and the friction stay as they were.
- An object that touches nothing keeps its spin, in open space or in a resisting medium (the review's N3 is unchanged).
- An anchored object has no drift.
- `Mission`'s move of an object to a place, at rest, sets its drift to 0.

**Why 0.5 s, and why in the code.** With 1/16 of the new value each step (about 0.07 s), the heaps still turned. With 0.5 s none of the eight heaps below turned. With 1 s, two stones in one settled bin turned 0.9 rad in a minute, and the lag was twice as long. The cost of the lag is that a stone at rest that is struck starts to turn a few steps late: one set moving at 30 e/s passes 1 e/s of drift in its third step, and one at 3 e/s after about 0.2 s. `DRIFT_TIME` is a constant of the contact rules, like `Mover.RESTING_FACTOR` and `REPORT_SPEED`, not a value of play. So it is in the code, not in `tuning.json`.

**A moving moon.** I checked the frame only on a single layer of ten stones on a moon in orbit at 42 e/s. They lie still and do not turn, before the change and after it. I did not build a heap two deep on a moving body, since walls cannot ride a body.

### Test

`TurningObjectsTest.aHeapManyStonesDeepComesToRestInTurningAsInPlace` (FX_R04.25, in `quick`). It uses three heaps:

- two bins 200 e wide, with 40 stones of radius 8 to 12 dropped in rows of seven, under gravity 35 and 80;
- 30 shaped asteroids of radius 8 to 13 in a notch between two walls on top of a planet (radius 300, surface gravity 80).

The stones lie four to six deep. Each heap settles two minutes and is watched half a minute. Then:

- three quarters of the heap moves less than 0.1 e (all of each does);
- every object that moves less than 0.1 e turns less than 0.01 rad;
- the heap is more than two of its largest stones high.

The seeds (`Props`; a failure names its seed) are ones whose heaps have settled by two minutes. Without the change the test fails on its first heap (seed 5, gravity 35): the stones of the bottom row turned up to 0.39 rad in the half minute, and those above them too.

### Before and after

The judge's probes are scratch programs not in the repository, so I built my own of the same kinds (a scratch test, run on this build and on the build before it, and not committed):

- bins 200 e wide with walls 1 200 e high, the heap five or six deep;
- the planet heap of the test above, three or four deep.

Each settled, then was watched one minute. "Turning" counts objects that moved less than 0.5 e in that minute and turned more than 0.01 rad, as the review counted.

| Heap | Before: still, turning, worst | After: still, turning, worst |
|---|---|---|
| Bin, g 50, seed 5, after 5 min | 40, 38, 44.6 rad | 40, 0, 0 |
| Bin, g 80, seed 2, after 5 min | 40, 40, 33.9 rad | 40, 0, 0 |
| Bin, g 80, seed 6, after 5 min | 40, 36, 30.5 rad | 40, 0, 0 |
| Bin, g 35, seed 1, after 5 min | 40, 39, 4.3 rad | 40, 0, 0 |
| Planet, seed 1, after 3 min / 10 min | 30, 23, 1.48 rad / 30, 23, 1.48 rad | 30, 0, 0 / 30, 0, 0 |
| Planet, seed 2, after 3 min / 10 min | 30, 21, 9.42 rad / 30, 20, 9.39 rad | 30, 0, 0 / 30, 0, 0 |

**A wider sweep:** 24 bins (g 35, 50 and 80, seeds 1 to 8) and 8 planet heaps (seeds 1 to 8), each watched minute by minute for six minutes. Before the change:

- in the last minute, every heap that lay all still had 21 or more objects turning;
- the worst stone turned 155 rad in the minute.

After the change, in the last minute:

- 18 of the 24 bins and 7 of the 8 planet heaps lay all still. In none of those bins did a stone turn. In two of those planet heaps one asteroid each turned, 0.011 and 0.12 rad.
- In the heaps that were still sliding, stones that moved less than 0.5 e could turn: up to 14 of 40, at most 3.5 rad. A stone carried along by a slide turns with it.

**Coming to rest in place** is about the same before and after. The heaps are chaotic, so any change to them sends each heap a different way.

| In the last minute of six | Before | After |
|---|---|---|
| Bins lying all still | 20 of 24 | 18 of 24 |
| Planet heaps lying all still | 5 of 8 | 7 of 8 |
| Stone-minutes lying still, bins | 873 of 960 | 848 of 960 |
| Stone-minutes lying still, planet heaps | 224 of 240 | 239 of 240 |

In both builds a few heaps still slide or throw out a stone after five minutes. The fastest stone in a sliding bin reached 162 e/s after the change, against 50 e/s at most before it. I cannot tell whether that is the change or chance. The drift only takes spin away, but a heap without spin settles differently. The judge may want to look at it.

**What it does not do:** a stone that still hops on top of a heap that has not settled (it moves a tenth of an e in half a minute) can pick up a little turn whenever its drift passes 1 e/s. In the gravity 80 bin of seed 6, the top stone turned 0.17 rad in the half minute after three minutes. After five minutes it lay still and did not turn.

### The reference sums

The drift is state, and it is summed once it is not 0 (`FreeBodies.hash`). A world in which no loose object ever moves sums as before.

| Sum | Before | After |
|---|---|---|
| `DeterminismTest` | `0x3dc6b311882869e2` | `0xd6ecf9de551e44a8` |
| `MatchDeterminismTest` | `0x4ba26170f03cd841` | `0x4ba26170f03cd841` (unchanged) |
| Replay v1 sample's end, `replay/v1/flight.replay` | `af15a76ba4d009e6` | `dd92c0fad2e95663` |
| The lab's flight after 120 s | `0x2b919ad11f9020d8` | `0x1e14f245d0ef8b0a` |

**Why three moved and one did not.** Their scripts have loose objects that move, so a drift appears in the sum. The duel of `MatchDeterminismTest` has no loose object that moves.

**No course moved.** With the drift left out of the sum (a change made for the check and put back), all four gave the values before:

- `DeterminismTest` and `MatchDeterminismTest` passed with their old values;
- `ReplayTest` passed against the old `end` line (15 tests);
- `./gradlew labb` summed its flight to `0x2b919ad11f9020d8`.

None of the scripts has an object lying at rest and turning, so the rule finds nothing to stop. The replay sample's `end` line is recorded again, as before.

`./gradlew labb` gives 98 of 98 requirements and 6 of 6 guide values. Its measurements are the same, line for line, as with the drift left out of the sum. The only differences are the sum and the machine's step times; the pendulum still gives 6.925 s.

### A correction: the review's N1 was not "2 of 451"

The addendum "a stone at rest on stones stops turning" (2026-12-11) counted the remaining turning as "2 of 451" still stones and called it the review's N1. That held only for one-layer bins of 24 stones. In heaps two or more deep it was most of the stones: 20 to 34 of 40 in the judge's bins, and 36 to 40 of 40 in mine (above). That addendum's tests heaped two or three stones, too few to see it. The text above stands as written; this corrects it.

### What only a person can judge

- Whether a heap that has come to rest looks at rest: asteroids are drawn turned, so a turning one was visible.
- Whether a stone that is struck and starts to turn a few steps late looks right.

## Addendum 2026-12-11, last: a heap near a moving moon (the W9 gate's flight-lab review, round 2, R2-B1 and R2-N4)

The second round of the flight-lab review (`docs/waves/W9/flyglabb-runda-2.md`, R2-B1) found that the addendum above does nothing for a heap on walls inside the reach of a moon in orbit. In a bin of walls under a moon going round at 60 e/s, 32 of 40 still stones turned, up to 25 rad a minute, bit for bit as before the fix. With a moon passing in and out of reach, 36 to 38 of 40 turned while it was in reach.

### The cause

The reviewer's reading holds. The drift was measured against "the body nearest the object within that body's reach" (`LooseCollisions.frame`). A stone lying on walls inside a moon's reach was measured against the moon, which it does not touch. So a stone lying still had the moon's speed as its drift, and the rule's `drift < Mover.REPORT_SPEED` never held. The addendum above checked the frame only on one layer of stones lying on a moon, and noted that it had built no heap near one.

### What was done: the drift is measured against what an object lies on

Each loose object now has what it lies on (`FreeBodies.restsOn`): a body by its index, or the level (`FreeBodies.LEVEL`). Its contacts in each step find it (`LooseCollisions.settle`):

- an object that touched a body as it moved lies on that body;
- one that touched a wall lies on the level, since walls do not move;
- one that touched only other loose objects lies on what they lie on, found down through the heap by the pairs that met in the step;
- one that touched nothing, or only objects for which nothing was found, keeps what it lay on before.

The drift is then measured as before, against that body's speed, or against nothing for the level. `LooseCollisions.frame` is gone: a body's reach no longer matters to the drift. Nothing else changed. The rule, `DRIFT_TIME`, the still rules, the gate and the friction stay as the addendum above has them. `Mission`'s move of an object to a place sets what it lies on to the level, as it sets the drift to 0. A world's bodies are never removed or reordered, so a body's index stays valid.

This is the reviewer's first direction ("the velocity of a touched body, 0 for a wall, or the frame its supports have").

### Tests

**In `quick`:** `TurningObjectsTest.aHeapManyStonesDeepComesToRestInTurningAsInPlace` (FX_R04.25) now takes three heaps, each settled two minutes and watched one (half a minute before):

- the bin of 40 stones under gravity 80 with a moon going round above it at 60 e/s, 1 400 to 3 400 e away, whose reach (4 000 e) covers the bin all the way round (seed 5);
- the same bin with the moon's reach 2 000 e, so that it covers the bin for 36 s of each 105 s turn. It comes into reach 4 s into the watched minute and leaves 32 s later (seed 8);
- the planet heap of before (seed 2).

The moons have surface gravity 1: their pull on the bin is at most 0.005 e/s². What the test is about is their reach, and a stronger pull stirs the heaps. With the passing moon at surface gravity 60, only 2 of 8 seeds settled in two minutes. The bins under gravity 35 and 80 without a moon left the quick test: the slow test below takes them over, and a bin under a moon covers the same rule. The test's checks are as before: three quarters of the heap lies still (moves less than 0.1 e), no still object turns 0.01 rad, and the heap is more than two stones high.

Without the change, the quick test fails on its first heap: 17 of 40 lie still, and stones turn up to 16.9 rad in the minute.

**Slow, for R2-N4:** `TurningObjectsTest.deepHeapsOfEverySeedInARangeThatComeToRestDoNotTurn` (FX_R04.25, tagged `slow`, in `check` by way of `slowTest`, `docs/adr/0008`). The quick test picks its seeds. This one takes seeds 1 to 8 of five kinds of heap, none picked: the bins under gravity 35 and 80, the bin under the covering moon, the bin under the passing moon, and the planet heap. Each settles two minutes and is watched one.

A heap is **at rest** when three quarters of it lie still and no stone in it goes faster than 20 e/s while watched. In every heap at rest, no still stone may turn 0.01 rad. At least two heaps of each kind must be at rest, so that the test cannot pass by finding none. It takes about two minutes.

**The 20 e/s is read off this range, not derived.** The reviewer's sweep found no still stone turning in a heap whose fastest stone stayed under 26 e/s. In this range one does:

- In the bin under gravity 80 of seed 6, all 40 stones lie still. Even so, two of them (`s18`, `s38`) reach 22 to 25 e/s every second without moving 0.1 e in the minute. This is the stored speed of R2-N1.
- The top stone `s38` turned 0.084 rad over two seconds of it.
- The fastest heap at rest in which no still stone turns reaches 19.8 e/s (bin under gravity 35, seed 3).

So the bound sits between the two, and a heap whose stones store more than 20 e/s is left to R2-N1. Without the change, the slow test fails: in the six moon heaps at rest, 33 to 40 still stones turn, up to 30 rad in the minute.

### Before and after

**The slow test's 40 heaps**, run on this build and on the build before it, as printed by the test. "Still" means moved less than 0.1 e in the watched minute; "turning" means still and turned 0.01 rad or more.

| Heaps | Before: still, turning, worst | After: still, turning, worst |
|---|---|---|
| Bins under gravity 35 and 80, 16 seeds | the same figures, seed by seed, in both builds | |
| Planet heaps, 8 seeds | the same figures, seed by seed, in both builds | |
| Bin under the covering moon, 8 seeds | 255 still, 245 turning, worst 256 rad | 288 still, 6 turning, worst 0.20 rad |
| Bin under the passing moon, 8 seeds | 189 still, 183 turning, worst 23.4 rad | 209 still, 4 turning, worst 0.42 rad |

In the bins without a moon and the planet heaps, the drift was measured against the level or the still planet before, and it is now. After the change the 10 turning still stones all lie in moon heaps that are not at rest: their fastest stone goes 23 to 174 e/s. Those are the moon-over heap of seed 7 and the passing-moon heaps of seeds 3, 4 and 5. In the bins and planet heaps the turning stones are the same as before: bin g 35 seed 6, bin g 80 seeds 3, 4 and 6, and planet seed 5. Of those, only bin g 80 seed 6 counts as at rest by the reviewer's 26 e/s (see above), and its stone turned the same before the change.

**The reviewer's kinds of moon**, in a scratch probe of my own (not committed): the bin under gravity 80, settled three minutes, then three minutes watched minute by minute. "Still" here is the reviewer's: moved less than 0.5 e in the minute. The figures are still stone-minutes that turned more than 0.01 rad.

| Moon | Before: turning of still, worst | After: turning, worst |
|---|---|---|
| Covering (60 e/s, surface gravity 1, reach 4 000), seeds 1 to 4 | 102 of 102, 117 of 120, 105 of 119, 119 of 120; worst 33.8 rad | 0, 5, 0, 0; worst 0.18 rad |
| Passing (60 e/s, surface gravity 60, reach 2 000), seeds 1 to 4 | 65 of 69, 105 of 105, 112 of 120, 43 of 52; worst 21.0 rad | 0, 0, 0, 24; worst 0.69 rad |
| Passing (120 e/s, surface gravity 120, reach 2 000), seeds 1 to 4 | 112 of 117, 109 of 120, 117 of 120, 74 of 75; worst 48.9 rad | 0, 0, 0, 1; worst 0.03 rad |

The reviewer's passing moon had reach 1 500; mine has 2 000, so that it covers the bin longer. I did not run 1 500.

**The 24 stone-minutes of the passing moon's seed 4 are not this finding.** The same bin with no moon, watched in ten-second spans, has the same stone (`s21`, on the floor) reaching 125 to 165 e/s every ten seconds without leaving its place. The same neighbours (`s8`, `s20`, `s34`) turn up to 0.27 rad in ten seconds, with the moon and without it. That is R2-N1, a wedged stone that keeps firing.

**A heap on a moon (R2-N3).** Three rings of 99 stones on a moon, settled three minutes and watched three, seeds 1 to 4:

- **on a still moon:** no still stone turned, before or after;
- **on a moon in orbit at 42 e/s:** the heaps still slide over the moon, as R2-N3 says, so few stone-minutes are still. Turning still stone-minutes before: 4 (worst 0.03 rad), 0, 7 (0.05 rad), 0. After: 0, 0, 7 (0.04 rad), 0.

Stones lying on the moon are measured against it, as before. Those lying on them are now measured against the moon too, through their contacts, where before it was through the moon's reach. I did not try to make these heaps come to rest; R2-N3 is unchanged.

### The reference sums

What an object lies on is state, and it is summed when it is a body (`FreeBodies.hash`). An object that has lain only on walls, or on nothing, sums as before. No sum moved:

| Sum | Value |
|---|---|
| `DeterminismTest` | `0xd6ecf9de551e44a8` (unchanged) |
| `MatchDeterminismTest` | `0x4ba26170f03cd841` (unchanged) |
| Replay v1 sample's end, `replay/v1/flight.replay` | `dd92c0fad2e95663` (unchanged; `ReplayTest`, 15 tests) |
| The lab's flight after 120 s | `0x1e14f245d0ef8b0a` (unchanged) |

Since what an object lies on is in the sum when it is a body, an unchanged sum says two things: no object lay on a body when the sum was taken, and every position, speed, spin and drift came out bit for bit as before. `./gradlew labb` gives 98 of 98 requirements and 6 of 6 guide values; the pendulum gives 6.93 s.

### What was not checked

- Heaps on a body that is itself moved by something other than its orbit, and objects that touch both a wall and a body in one step (the body is taken). No test has them.
- An object that touches only a ship keeps what it lay on before.
- R2-N1 (wedged stones store speed and throw it), R2-N2 (a struck stone at rest loses the hit's turn) and R2-N3 (deep heaps slide on a moon in orbit) are unchanged. The slow test leaves heaps with a stone faster than 20 e/s to R2-N1.
- The sums on other machines than this one (macOS, aarch64).

### What only a person can judge

- Whether a heap near a moon's path looks at rest while the moon goes by.

## Addendum 2026-12-17: what an object lies on, tested (the W9 gate's requirements audit, round 3, N4)

The audit (`docs/waves/W9/krav-runda-3.md`, N4) planted two faults in the rules above, one at a time: an object that touched only other objects never takes what they lie on (B), and every touched body counts as the level (C). Both passed all of `:sim:test`, and B also passed the slow test. No test had an object at rest on a moving body.

**No behaviour shows the two rules today.** In a probe of my own (not committed), a moon of radius 150 and surface gravity 80 carried one, two or three rings of stones, seeds 1 to 3, on an orbit of radius 1 000 at 42 e/s and on orbits of radius 100 000 at 42 and 120 e/s, almost straight. Each heap settled two minutes and was watched one, in the moon's frame:

- One ring lies still on the moon and no stone turns, with the code as it is and with B or with C: the contact's own still rules hold for one layer.
- Two and three rings slide over the moon on every orbit, the almost straight ones too, so it is not the orbit's turning that moves them (R2-N3). Only a few stones lie still in them, and some of those turn with the code as it is (up to 0.96 rad in the minute), and with B or C (up to 3.5 rad).
- So no heap on a moving body comes to rest in which the two rules decide whether a still stone turns.

**Tests.** Both are in `quick` and tagged FX_R04.25.

- `TurningObjectsTest.stonesLyingOnAMoonInOrbitLieStillOnItAndDoNotTurn`: ten stones on a moon going round at 42 e/s, settled two minutes and watched one in the moon's frame. None moves 0.1 e against the moon, and none turns 0.01 rad. It shows what one layer does, and it passes with B and with C.
- `internal.WhatAnObjectLiesOnTest.stonesOnAMoonInOrbitLieOnTheMoonThoughTheTopOneTouchesOnlyStones` reads the rules' result. What an object lies on is not in the view, so the test reads the world's loose objects past its interface. Sixty stones of radius 11 lie round the same moon in a ring, all but touching, so that none can roll off the curve, and one lies on two of them. After 10 s every ring stone and the top stone lie on the moon, and each drifts less than 1 e/s against it. With C it fails on the first ring stone; with B on the top stone, 229.6 e from the moon's centre, which lies on the level.

A first try with heaps of three, two stones side by side and one on them, failed to catch B: on a round moon the two lower stones roll apart and the top one comes down onto the moon.

Nothing in `sim`'s main code changed, so the gate's suites at `226b2d8` stand.
