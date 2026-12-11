# 0105 W9 part C2: star dust, the bending grid and the effects

**Status:** in force since part C2 was merged into `w9` (`a68f8c85`); changed by the addenda at the end, of 2026-12-10. 2026-12-10, wave W9. Written in English at the customer's request. Changes the tuning format (version 9, W9's one version: new names) the level format (version 9, W9's one version: `dust`, a line of `LevelV8ToV9`'s table; `format.api.LevelDef`) the settings format (version 3, W9's one version: `grid`; `format.api.SettingsDef`) and adds `Match.setSlowdown` to `session.api`.

## Context

Part C of W9 (`0099`) is built in two halves: C1 the simulation's side (the world wave, waves damped behind walls, turning objects, Flykten) and C2, this note, what is only seen: star dust (FX_R14.08), the bending grid (FX_R14.10), starlight bent near heavy bodies (FX_R14.11), speed lines (the visual half of FX_R14.15), particles at walls and bodies (FX_R05.07), and a short slowdown at huge explosions (FX_R14.18). All of it is drawn in style B through part A's chain (`0100`), and none of it may change what happens in a match: the particles and the dust are not simulation (FX_R05.15).

This note was written in steps with the part's commits.

## Decisions

### Particles at walls and bodies (FX_R05.07)

- A particle (exhaust, spark, smoke) that crosses a wall's edge in a frame **bounces**: it is put back just off the edge on the side it came from, its speed across the edge turned round and kept by `particle.bounce` (0.4), its speed along the edge kept. The edges are kept in a grid of cells of 128 e (`WallIndex`), built once for the world's list of walls, so that a particle tries only the edges near it.
- A particle that reaches a **fixed body** (a planet, a moon, a sun) **dies**, as it did since W1. The requirement asks for one or the other; the builder chose bouncing at walls, where a spray of sparks off rock reads well, and dying at bodies, whose round surface would send bounced exhaust in every direction.
- **Swirling aside** (`Wakes`): every ship in play, every loose object that moves and every moving body pushes the particles it comes toward aside and a little along with it: within `particle.wakeReach` (4) of its radii, the push is its speed against the particle times (1 − distance / reach) times `particle.wakePush` (8) per second, never more than that speed in one frame; aside across its way, and half as much along it. A particle the body moves away from is not pushed, so a ship's own exhaust leaves it as before. The particles are sorted into a grid of cells each frame (at least 64 e, at most 65 536 cells), so that each body tries only the particles near it.
- **A particle outside its pane is no longer drawn** (`SceneBuilder.addParticles`): it cost a shape in every frame for nothing.

### Star dust (FX_R14.08)

- **Where:** `Dust` in `client-core`, one store per match (`GameView`), spread over the level the first frame and drawn in each pane after the world and before the level's marks (`SceneBuilder.addDust`): small faint white grains, 1.5 px at 720 px height, at strength 0.45; a grain that moves is drawn as a streak back along its way, as long as it moves in a quarter of a second and at most 14 px, so that its fall and swirl show and it is told from the still stars. The first probe pictures drew every grain as a dot, and the dust could not be told from the stars.
- **How thick:** the level's new field `dust`, in grains per square of 1000 e by 1000 e, times the player's share of particles (FX_R14.16), and at most `dust.most` (4000) whatever the level's size. At the standard 30 a duel level of 7000 × 4500 e holds 945 grains, and a view at play zoom some 30 to 100 of them. A level larger than about 133 million square e gets fewer than it asks for (Solvinden, 100 000 × 20 000 e, about 2 a square).
- **Drawn toward the bodies and swirling round them:** each grain is pulled by `dust.gravity` (0.6) of the world's pull where it is (`WorldView.gravityAt`) and driven across the pull, counterclockwise, by `dust.swirl` (0.5) of it, and loses `dust.drag` (0.4) of its speed a second, so that it spirals in and does not race. A grain that reaches a body, or leaves the level, comes back at a random place in the level outside the bodies and walls, unseen, and fades in over a second; so the dust stays as thick as the level says, and is thicker near the bodies, where it falls.
- **Pushed by ships:** as the particles are (`Wakes`, above).
- **Pushed by engine jets:** a thrusting engine pushes the grains in a cone behind its nozzle (twice `exhaust.spread`, 24° each way) out to `dust.jetReach` (220 e) times its thrust, by `dust.jetPush` (1200 e/s²) times its thrust, falling to nothing at the end of the jet.
- **Pushed by pressure waves:** a wave's front that passes a grain in a frame throws it outward at `dust.wavePush` (150 e/s) times what is left of the wave (1 − front / reach).
- **Walls:** a grain bounces off them as a particle does.
- **Not simulation:** the dust reads `WorldView` and changes nothing; with the same steps a match with dust and one without end in the same state (FX_R05.15).

### The level format: `dust`

Level format 9 is W9's one version (`0101`). Part C2 adds **`dust`**, a number: grains per square of 1000 e by 1000 e, 0 for none, at most 500 (`LevelDef.MOST_DUST`); the level's check refuses another, naming the field (FX_R19.05). It is one line of `LevelV8ToV9`'s table: a level of version 8 or older gets **30** (`LevelDef.DUST_DEFAULT`), and a version 8 file that names `dust` is refused. `LevelDef`'s constructor of version 8 gives 30 too. The 17 shipped levels of version 9 name their dust: 30, but Dubbelstjärnan 45 (its two suns in a dusty field), Jätten 40 and Härden 20; the version 9 sample (`levels/v9/minimal.json`) has 30, the standard, so that it equals the older samples brought up to version 9 in `FormatsTest`. The editor offers the field among the level's properties ("Stjärnstoft", "Star dust").

### The bending grid (FX_R14.10)

- **What:** faint lines of the solid colour (#3399E0 at 0.12), square in the world, drawn over the stars and under the bodies (`BendingGrid`, through a hook of `SceneBuilder.addWorld` that the game's panes use). A square's side is a power of two in e, so that on the screen it is from once to twice `grid.spacing` (64 px at 720 px height); the lines are fixed in the world and move with it. Each line is drawn in three pieces a square.
- **Bent toward the bodies in proportion to the pull:** each point of a line is moved by the world's pull there (`WorldView.gravityAt`, every body, gravity point and zone) times `grid.bend` (1.5 e per e/s²): at the surface of a planet pulling 80 e/s², 120 e. It is never moved more than 0.8 of its way to the nearest body's middle, so a line never passes through a body's middle. Since the pull grows toward a body, nearer points move further and the lines never cross.
- **Rippled by pressure waves:** where a wave's front is, within twice its width on either side, a point is moved outward by `grid.ripple` (40 e) times what is left of the wave, in a smooth bump ((1 − u²)², u the distance from the front in those widths).
- **Fewer flashes:** the ripple is kept at `flash.calm` (0.3); the bend, which does not flash, stays.
- **Turned on and off in the settings:** a new row "Bakgrundsnät" ("Background grid") after "Färre blixtar", on by default. The grid is not drawn in the flight lab, on the map, in the menus or in the editor.

### The settings format: `grid`

Settings format 3 is W9's one version (`0100`). Part C2 adds **`grid`**, true or false. `SettingsV2ToV3` gives a version 2 file `true` and refuses one that names it; `SettingsDef`'s constructor of the twenty fields before it gives `true`. The shipped settings name it. The rows that open the controls move one down (`SettingsEditor.CONTROLS_FIRST` is 18).

### Starlight bent near heavy bodies (FX_R14.11)

- **Where:** in `client-core`, on the stars' places (`Starfield`), not as a stage of the render chain. A stage bends everything drawn; the requirement asks for the stars' light alone, behind the bodies, and a stage would also bend the planet that does the bending. Done on the stars' places it is pure and is tested without a window.
- **How:** each body is a lens. A star seen r pixels from a body's middle is seen at (r + √(r² + 4E²)) / 2 along the same line, as through a gravitational lens (its outer image); E, the body's lens, is `lens.strength` (0.5) times its radius times √(surface pull / 100 e/s²), so it grows with the root of the body's mass (surface pull times radius squared), and with the zoom. A star near a heavy body is pushed out from it, a star far from it hardly moves: at r ≫ E it moves about E² / r. A lens that would move a star less than 0.25 px is passed over. The flight lab's planet Hemma (radius 300, pull 80) has a lens of 134 e; the giant Jätten (500, 250) 395 e.
- The first value, 0.8, gave Jätten a lens larger than its radius: a ring round it with no stars in it, and a sky moved by tens of pixels at the far side of the screen. 0.5 keeps every shipped body's lens within its radius.
- Only the game's panes bend the light; the flight lab draws its stars straight.

### Speed lines (FX_R14.15, the visual half)

- **When:** a player's ship that gets a sling's bonus (`SimEvent.SlingBonus`) shows speed lines for `speedLines.seconds` (0.8 s), fading; a ship faster than the soft limit of the rules (`speed.softCap`, when the rule set has one) shows them as long as it is, growing to full at `speedLines.fullOver` (400 e/s) over the limit. The stronger of the two counts. Under rules without a soft limit only the sling shows them. The computer's ships show none.
- **What:** up to eight short faint white lines (`SpeedLines`) along the ship's way, each 23 to 46 px long at 720 px height, within 2.2 of the ship's drawn length across its way and 3 along it, streaming backward past it 2.5 times a second; as many of the eight, and as strong (0.55 at full), as the share. Drawn over the effects and under the ships (FX_R14.17).
- The sound half, the rising tone, is part D's (`0101`).

### A short slowdown at huge explosions (FX_R14.18)

- **When:** an explosion of size `slowdown.size` (3.5) or more (the size of `0055`: the root of its push over the reference push; a large wave's push of 8000, of a thing of 500 mass or more, is 3.65, a medium wave's 1.8). The first value, 3, slowed the test plays of the editor at a mine made as strong as 6000 (3.16), which two tests of the panel's time caught; 3.5 leaves only the largest, in a match with **one person at the screen** (bots may play). Never with two or more people: in a shared screen one player's moment would be forced on the others, and the game has no network play. Never with **fewer flashes** (FX_R16.10): like the shake, it is a sudden change of the picture, and the setting turns those off. The builder's reading, open to the customer.
- **How much:** the match runs at `slowdown.pace` (0.35) of its speed at once, and comes back to full over `slowdown.seconds` (0.6 s of real time) along (1 − 0.35) · t² + 0.35, flat at first so the moment lingers. A second huge explosion starts it again.
- **Where:** the decision and the curve in `client-core` (`Slowdown`, owned by `GameView`, which sees the explosions and knows the seats and the settings); the pace in the match loop, `session`'s `Match.setSlowdown(share)`, 0.1 to 1 of the game speed, on top of the rule set's speed (FX_R09.15). `GameMatch.frame` sets it before each frame's steps and runs the picture's clocks at the same pace. The simulation is not touched: it takes the same steps, fewer of them a second.
- **Recordings:** a recording holds the steps and their input, not the pace, so a slowed match is recorded step for step and plays back to the same state; played back, it is not slowed, since a recording is played without a picture. The game has no viewer of recordings that would show the moment again.

### The values, in the tuning file

Client values in `assets/data/tuning.json`, tuning format 9 (W9's one version, `0100`); `TuningV8ToV9` gives a version 8 file the same values.

| Name | Value | Meaning |
|---|---|---|
| `particle.bounce` | 0.4 | the share of its speed across a wall a particle keeps |
| `particle.wakeReach` | 4 | how far a passing body pushes, in its radii |
| `particle.wakePush` | 8 /s | how hard it pushes |
| `dust.most` | 4000 | the most grains of dust in a level |
| `dust.gravity` | 0.6 | how much of the pull acts on the dust |
| `dust.swirl` | 0.5 | how strongly it is driven round the bodies, as a share of the pull |
| `dust.drag` | 0.4 /s | the share of its speed a grain loses a second |
| `dust.jetReach` | 220 e | how far an engine at full thrust pushes the dust |
| `dust.jetPush` | 1200 e/s² | how hard, at the nozzle |
| `dust.wavePush` | 150 e/s | the speed a wave's front gives the dust as it passes, at the wave's start |
| `grid.spacing` | 64 px | the least side of a square of the grid on the screen, at 720 px height |
| `grid.bend` | 1.5 e per e/s² | how far the grid is moved toward the bodies |
| `grid.ripple` | 40 e | how far a wave's front ripples it, at the wave's start |
| `lens.strength` | 0.5 | a body's lens as a share of its radius, at a surface pull of 100 e/s² |
| `speedLines.seconds` | 0.8 s | how long a sling's speed lines show, fading |
| `speedLines.fullOver` | 400 e/s | how far over the soft limit the lines are at full |
| `slowdown.size` | 3.5 | how large an explosion slows a game of one player |
| `slowdown.pace` | 0.35 | the share of its speed the match runs at just after it |
| `slowdown.seconds` | 0.6 s | how long, in real time, it takes to come back to full |

### Frame time (FX_R19.01)

The stress level (`0102`, format 5) gets the standard dust: 30 grains a square over 12 000 × 8 000 e, 2 880 grains; and the grid is on, as the game ships. `caffeinate -d -i ./gradlew :desktop:frameTime` on the builder's M1, 60 s after 10 s of warm-up, at 1920 × 1080:

| Run | At | Mean | 50th | 99th | 99.9th | Longest | Over 16.7 ms | Load average |
|---|---|---|---|---|---|---|---|---|
| 1 | `1d94676`, all of C2 as first built | 11.48 ms | 11.02 ms | 21.31 ms | 32.48 ms | 50.52 ms | **2.07 %** | 42 to 91 |
| 2 | the dust and the grid made cheaper (below) | 6.02 ms | 6.16 ms | 10.57 ms | 18.79 ms | 24.80 ms | **0.13 %** | 24 to 47 |
| 3 | `249d465`, as committed: moving grains drawn as streaks | 5.95 ms | 6.08 ms | 10.33 ms | 23.65 ms | 234.79 ms | **0.40 %** | 116 to 127 |

Run 1 was over the limit. A sampling of the stress match's frames without a window showed why: the dust and the grid asked the world for its waves (`WorldView.wave`, which sorts the live waves anew on each call), its ships and their status once for every grain and every point of the grid, some 25 000 calls a frame; and `Math.hypot`, which is careful and slow, in their inner loops. They now read the waves, the jets and the bodies once a frame, and take a plain square root. The grid's lines are drawn in three pieces a square, not four. Measured the same way without a window, in two rounds, the frame's own work with all of C2 was then 4.6 to 5.2 ms against 4.0 to 4.3 ms with the dust, the grid and the wakes turned off; the rest of C2's cost, most of it the pull asked at each grain and each point of the grid (`WorldView.gravityAt`), is under a millisecond. Of run 3's mean frame: 3.07 ms the match and the picture moved on, 0.49 ms the panes made into shapes, 1.55 ms the drawing calls, 0.84 ms the rest. Run 3 held 200 bodies, 2 047 shots on average, 20 000 particles and 8 live waves, as part F's did.

All three runs were made on a machine loaded by the other builders of W9 (load averages of 24 to 127 on eight cores), which lengthens the frames; part F's runs were made at 34 to 63. The gate's measurement, on the M1 awake and alone, is still to be made (`0102`).

## Tests

`ParticlesAtWallsTest` in `client-core` (FX_R05.07): a spark bounces off the lower edge of a wall, keeping 0.4 of its speed across it and its speed along it; a particle that reaches the planet dies and one far from it lives; still smoke ahead of a passing ship is pushed up above its way and down below it and a little along, while smoke behind it and out of its reach is not; a rock flying through smoke pushes it aside, and a thrusting ship's own exhaust still leaves it backward. A particle outside the pane is left out of the draw list.

| Fault planted | Caught by |
|---|---|
| a body pushes the particles it moves away from too | `particlesSwirlAsideForAShipPassingThroughThem` |
| a particle keeps all its speed across a wall | `aSparkBouncesOffAWall…` |
| particles never die in a body | `aParticleThatReachesAFixedBodyDies` |
| particles outside the pane drawn | `particlesOutsideThePaneAreLeftOutOfTheDrawList` |

`DustTest` in `client-core` (FX_R14.08): the level's density over its area, times the settings' share, at most `dust.most`, none in a body; a grain 800 e from the fixtures' planet comes nearer in two seconds and goes round it counterclockwise; a passing ship pushes it aside; a thrusting engine blows the grains behind it backward, not those ahead or outside its cone, and half thrust does not reach as far; a wave's front throws a grain it has just passed outward at 150 e/s times what is left of the wave, and not one ahead of it or one it passed long ago; a grain that reaches the planet comes back elsewhere, unseen, and fades in over a second; the dust leaves the simulation untouched (FX_R05.15); a match spreads its level's dust (Grottan, of format 5, the standard 945 grains; Dubbelstjärnan its own 45 a square, 675) and draws every grain in its pane; a moving grain is a streak 10 px back along its way when it moves 10 px in a quarter of a second, and a grain at rest a dot. `DustFormatTest` in `format`: a level's dust written and read back; a level of version 8 gets 30 and one naming `dust` is refused; below 0 or above 500 refused, naming the field; every shipped level of version 9 names its dust.

| Fault planted | Caught by |
|---|---|
| no swirl | `aGrainIsDrawnTowardABodyAndSwirlsRoundIt` |
| the swirl clockwise | `aGrainIsDrawnTowardABodyAndSwirlsRoundIt` |
| no pull | `aGrainIsDrawnTowardABodyAndSwirlsRoundIt` |
| the jet without its cone | `anEngineJetBlowsTheDustBehindTheShipAway` |
| the jet as long at any thrust | `anEngineJetBlowsTheDustBehindTheShipAway` |
| a wave pushing every grain inside its front | `aPressureWaveThrowsTheDustOutward…` |
| the settings' share ignored | `theLevelSaysHowThickTheDustLies…` |
| a grain coming back fully seen | `aGrainThatReachesABodyComesBackElsewhereFadingIn` |
| the match ignoring the level's density | `aMatchTakesHowThickTheDustLiesFromItsLevel` |
| the dust not drawn | `aMatchSpreadsTheLevelsDustAndDrawsTheGrainsInItsPane` |
| every grain a dot, moving or not | `aMovingGrainIsDrawnAsAStreakBackAlongItsWay` |

Two plants proved nothing at first and the tests were made sharper: a wave pushing every grain inside its front passed until a grain the front had passed long ago was added; a jet as long at half thrust passed until a grain beyond half the jet's reach was added. A first plant of "no swirl" left half the swirl in and proved nothing; planted whole it was caught.

`BendingGridTest` in `client-core` (FX_R14.10): a point 700, 1000 and 1400 e from the fixtures' planet is moved toward it by 1.5 times the pull there at each distance, and not at all beyond its reach; a point never more than 0.8 of its way to the body's middle, however strong the pull; a wave's front moves a point on it outward by 40 e times what is left of the wave, less off the front, and nothing before the front or after it; with fewer flashes 0.3 of that; a match draws the grid bent near the flight lab's planet, and none with the setting off; the settings row turns it off and keeps it. `AccessibilitySettingsFormatTest` in `format`: a version 2 file gets the grid, and one naming `grid` is refused.

`BentLightTest` in `client-core` (FX_R14.11): with a lens of 80 px every star is seen at (r + √(r² + 4E²)) / 2 along its own line, moved more than 20 px within 200 px and under 11 px beyond 600 px; a heavier lens moves every star more and a lens of 4 px less than a pixel; a body's lens is `lens.strength` times its radius times the root of its pull over 100, and four times the pull gives twice the lens; a match draws its stars where its bodies' lenses show them, some of them moved.

`GameViewTest.farFromTheOriginADuelIsDrawnExactlyAsNearIt` (FX_R18.24) leaves the grid out: its squares lie fixed in the world, so the level moved by an offset that is no whole number of squares shows them elsewhere.

| Fault planted | Caught by |
|---|---|
| the bend by the root of the pull | `theGridIsMovedTowardABodyInProportionToThePull` |
| no limit to the bend | `nearABodyThePointNeverPassesItsMiddle` |
| the ripple as strong all the wave's way | `theFrontOfAPressureWaveRipplesTheGridOutward`, `withFewerFlashes…` |
| fewer flashes ignored by the ripple | `withFewerFlashesTheRippleIsCalmer` |
| the grid drawn whatever the setting | `aMatchDrawsTheGridBent…` |
| the settings row not changing the grid | `theGridIsTurnedOnAndOffInTheSettings` |
| the lens growing with the mass, not its root | `aBodysLensGrowsWithTheRootOfItsMass` |
| a star moved out by E, not as through a lens | `aStarIsSeenPushedOut…`, `aHeavierBodyBends…` |
| the match's stars not bent | `aMatchShowsTheStarsBentNearItsPlanet` |

`SpeedLinesTest` in `client-core` (FX_R14.15): a sling shows the lines at full, for the slinging player's ship only, at half after 0.4 s and none after 0.8 s; under the limit none, 100 e/s over it a quarter (two lines), at least 400 over it all eight, and none under rules without a limit; every line lies along the ship's way, pointing backward, and most of them move backward between two frames; a match draws a player's sling's eight lines.

`SlowdownInTheGameTest` in `client-core` (FX_R14.18), on a duel of the game's own match (`GameMatch`): after an explosion of size 3.5 with one person and a bot, half a second of real time holds fewer than 45 of its 60 steps, and after a small one all 60; the pace is 0.35 at once, 0.5125 after 0.3 s and 1 after 0.6 s, and an explosion of 3.4 slows nothing; with two people, and with fewer flashes, never; a slowed match is recorded step for step and the game plays its recording back to the same state (FX_R18.09). `MissionMenusTest.aMissionStartedAgainFromThePauseMenu…` follows the slowdown: its mission sets off an explosion of 20 000 (size 5.8), so after 3.5 s of real time the mission's clock shows 3.25 s, and the second try is played 0.3 s longer before its text is typed out. `DuelSessionTest.aShortSlowdownTakesFewerStepsASecond…` in `session`: a match slowed to 0.35 for half a second takes under 25 steps where one at full speed takes 60, ends in the same state step for step, and its recording plays back to it; a share below 0.1 or above 1 is refused.

| Fault planted | Caught by |
|---|---|
| the slingshot's event ignored by the picture | `aMatchDrawsTheLinesOfAPlayersSling` |
| the soft limit fixed, whatever the rules | `speedOverTheSoftLimitShows…` |
| the lines streaming forward | `theLinesLieAlongTheShipsWay…` (after a first plant passed: it compared the sum of the lines' moves, which the lines starting again could outweigh; now it counts them) |
| the match loop ignoring the slowdown | `aShortSlowdownTakesFewerSteps…`, `aHugeExplosionSlowsAGameOfOnePlayer…` |
| a slowdown with two people | `neverWithTwoPeople…` |
| a slowdown with fewer flashes | `neverWithTwoPeople…` |

## The probe's pictures

`RenderProbe` draws three new pictures through the game's own chain (`renderEffects`), on a probe level of version 9, `probe/effects.json` (a heavy planet, radius 260 and pull 300, in dust of 120 a square, and a block of wall), and on part A's light level:

- `game-dust.png`: six seconds after the start, the dust's streaks falling toward the planet and turning round it counterclockwise, the grid bent toward it, the stars seen through its lens;
- `game-speedlines.png`: player 1, started 1300 e above the planet's left side heading down, diving past it at full thrust until it flies over 700 e/s (the engine may push past the soft limit within a body's pull, and the fall adds; FX_R04.15), with its speed lines;
- `game-grid-wave.png`: 18 frames after the start on the light's level, the mine's wave rippling the grid.

All the probe's pictures, 71 of them, were rendered at the end and looked at by the builder (in the coordinator's scratchpad, `w9c2-render/`). Every picture of a match now shows the grid and the dust, so every reference image of a match moves; this branch installs none, and the render tests fail against the old references until the image review approves new ones in a `golden` commit.

## Requirements

- `klar`: **FX_R05.07** (particles bounce off walls, die at fixed bodies, swirl aside for passing bodies), **FX_R14.08** (the star dust, drawn toward the bodies, swirling, pushed by ships, jets and waves, its density per level), **FX_R14.11** (starlight bent near heavy bodies), **FX_R14.18** (a short slowdown at very large explosions in a game of one player): the tests above show each as its text reads.
- `pågår`, with `manuell: docs/waves/W9/grindrapport.md`: **FX_R14.10**, whose text asks for a grid "så att gravitationen syns": the tests show the grid bending in proportion to the pull and rippling with the waves, and that it can be turned off; whether it makes gravity seen, and is not too busy, only a person can say. **FX_R14.15**: both halves are built (the sound in part D); whether the sling and the speed are seen and heard only a person can say. The questions are in the gate report.
- **FX_R19.01** stays `pågår` (`0102`): measured within the limit after C2, on a loaded machine; the gate's measurement is to be made alone.

## What only a person can judge

How all of it looks and feels in motion: whether the dust reads as dust drawn by gravity or as noise, and whether 30 grains a square is sparse enough; whether its streaks and the speed lines can be told apart; whether the grid shows gravity or crowds the picture, in B's colours and through the glow (B's risk of "a busy grid", `0099`); whether the bent stars are noticed at all, and whether they look like bending light or like a fault; whether the particles' bouncing and swirling aside look natural; and whether the slowdown at a huge explosion feels like a moment of weight or like the game stuttering. The values are in `assets/data/tuning.json` and the level files.

## Consequences

- Three formats changed within W9's versions: level format 9 gains `dust`, settings format 3 gains `grid`, tuning format 9 gains nineteen client values. Parts B, C1 and E change the same versions; whoever merges keeps the lines of all (`LevelV8ToV9`'s table, `SettingsV2ToV3`, `TuningV8ToV9`), and a version 9 level or a version 3 settings file saved between parts is refused once a part adds a field it lacks (`0101`).
- `GameScene.build` takes the dust, the lens strength and a hook for the background; `SceneBuilder.addWorld` has a form with the lens and the hook. `Match` gains `setSlowdown` and `LEAST_SLOWDOWN`.
- The settings menu has a row more; the rows that open the controls are one further down.
- The flight lab draws no dust, no grid and no bent light; its levels are drawn as before but for the particles, which now bounce off its walls.

## Addendum 2026-12-10: the architecture review

The architecture review of part C2 (in the coordinator's scratchpad, `w9-reports/arkitektur-del-c2.md`) found two defects and some notes. This addendum records what was done; the text above stands as written.

- **D1, the look in data.** The sentence under "What only a person can judge", that the values are in the tuning file, was not true of the look itself. Eight more client values move to tuning format 9 (`TuningV8ToV9`, `assets/data/tuning.json`): `grid.strength` 0.12, `dust.strength` 0.45, `dust.size` 1.5 px, `dust.streak` 0.25 s, `dust.longestStreak` 14 px, `speedLines.count` 8, `speedLines.strength` 0.55, `speedLines.length` 46 px. The speed lines' place round the ship (2.2 and 3 of its lengths) and their pace (2.5 passes a second) stay in code as the shape of the effect. `GameViewTest.farFromTheOrigin…` leaves the grid out by the shipped `grid.strength`, not a written number. Part C2 now has 27 client values in tuning format 9.
- **D2.** `Slowdown.allowed()`, which nothing called, is removed; the rule is applied where an explosion is taken (`Slowdown.explosion`).
- **N1, bounds.** `ClientTuning.ceiling(name)` and `floor(name)` give each client name's bounds, and `problem` refuses a value outside them: at most 1 for the shares `particle.bounce`, `flash.calm`, `light.haze`, `grid.strength`, `dust.strength`, `speedLines.strength` and `slowdown.pace`; at most 20 000 for `dust.most`; at most 32 for `speedLines.count` (taken to the nearest whole number, since the flight lab's panel moves it in fractions); at least 0.1, the match loop's floor (`Match.LEAST_SLOWDOWN`), for `slowdown.pace`; and above 0 for `dust.size`. The other client names keep the bounds they had (not negative; above zero where listed). The review's proposal of a table for every name, with a test that each has a row, is left to the coordinator.
- **N2, bodies once a frame.** The particles and the dust ask the world for its bodies once a frame (`BodyDiscs`), not once for every particle and body; `Particles.inBody` is gone.
- **N3.** The lens loop takes a plain square root, and a lens that cannot move a star in the pane by a quarter of a pixel is passed over once, before the stars (`Starfield.within`).
- **N4.** `Dust.put`, `GameView.dust()`, `BendingGrid.displacement` and `Starfield.draw` without lenses are named in their Javadoc as the tests' specification; the claim that the render probe uses the first two was wrong and is gone.
- **N6, doors.** The particles and the dust bounce off the level's fixed walls (`WorldView.walls()`), not off its doors, open or shut: exhaust and dust pass through a closed door. The builder's choice for now: a door's shape changes as it moves, and the index of edges is built once for the walls. Whether it shows is for the play test.
- **N9.** `RenderProbe`'s Javadoc of the speed lines' picture now says what the probe does: a dive past the planet on the same level.
- **D4, the background's order (the coordinator's decision).** Behind the play field the order is: the stars, with their light bent by the bodies; then part E's back decor; then the grid; then the world (bodies, walls, loose objects). At the merge with part E, `SceneBuilder.addWorld` keeps one background hook, which draws the back decor and then the grid, after the bent stars.
- **D3 (the coordinator's decision).** The settings format stays at version 3 for W9; `grid` stays a line of `SettingsV2ToV3`.

Tests: `LookValuesTest` (`client-core`, internal) changes each of the eight values and sees the grid's strength, the dust's size, strength and streak, and the speed lines' count, strength and length change with them. `ClientTuningBoundsTest` (FX_R19.05) refuses each bound and takes every shipped value. `LookTuningFormatTest` names three of the new values. `LabSessionTest.noAmountOfPressingInThePanel…` no longer expects a value with a bound to be back where it started after its notches up and down, as it already did not for the simulation's gravity factors: it stops at its ceiling going up, or at its floor going down.

Faults planted, each caught:

| Fault | Caught by |
|---|---|
| the grid's strength fixed at 0.12 | `LookValuesTest` |
| the dust's size fixed | `LookValuesTest` |
| the speed lines' count fixed | `LookValuesTest` |
| no ceiling on shares | `ClientTuningBoundsTest` |
| a body's disc compared by its radius, not its square | `ParticlesAtWallsTest`, `DustTest` |
| every lens passed over | `BentLightTest` |

The bounds test was seen to fail before the bounds were written; the look test could not compile before the values existed.

Frame time after these fixes, at `a839665`, `caffeinate -d -i ./gradlew :desktop:frameTime` on the M1 at 1920 × 1080: mean 5.63 ms, 50th percentile 5.89 ms, 99th 8.61 ms, 99.9th 16.29 ms, longest 55.44 ms, **0.09 %** of the frames over 16.7 ms, with the full load held (200 bodies, 20 000 particles, 8 waves); the match and the picture moved on in 2.79 ms of the mean frame. Load average 72 to 66, again from the other builders.

## Addendum 2026-12-10: the requirements audit

The requirements audit of part C2 (in the coordinator's scratchpad, `w9-reports/krav-del-c2.md`) planted 24 faults. Six were not caught, and three sentences above claimed more than the tests showed. This addendum records the tests added; the text above stands as written, read with these corrections.

- **FX_R14.08, in the game (D1).** The section "Requirements" above set FX_R14.08 `klar` with "the tests above show each as its text reads". For the dust's movement that held for `Dust` alone: no test failed if the match never moved its dust (the audit's plant d1, `GameView`'s `dust.update` with 0 s). `EffectsInAMatchTest.aMatchsDustFallsTowardItsPlanet…` now runs a match of the flight lab's level for two seconds. Eight grains put at rest 800 e round the planet Hemma come nearer it and turn counterclockwise round it. With plant d1 the test fails. FX_R14.08 is `klar` with this test; until it was written the status was not shown for the game.
- **The particles' share for the dust (N6; "How thick" above).** `theParticlesSettingThinsAMatchsDust` runs a match at 100 %, 50 % and 0 % particles: 945, 472 and no grains. Caught: plant d4.
- **Moving bodies (N1; "Swirling aside" above).** `ParticlesAtWallsTest.aMovingMoonPassingThroughSmokePushesItAside`: a moon flying through smoke pushes it aside and along. Caught: plant p2, moving bodies push nothing.
- **Fewer flashes and the grid in a match (N4; "Fewer flashes" under the grid above).** `withFewerFlashesAMatchsGridRipplesLess` draws a match's pane with a wave under way: with fewer flashes the grid moves 0.3 as far. Caught: plant g3, the match ignoring fewer flashes for the grid.
- **Speed over the soft limit in a match (N5).** `aMatchShowsSpeedLinesWhileAShipFliesOverTheSoftLimitOfItsRules`: at 900 e/s all eight lines under the modern rules, none under the classic rules, which have no soft limit. Caught: plant v1, the match ignoring the rules' limit. FX_R14.15 stays `pågår` for the human check.
- **Two bodies bend the light (N2).** `BentLightTest` now asserts a lens for each of the flight lab's three bodies. `eachOfTwoHeavyBodiesBendsTheLightNearIt` draws stars through two lenses and sees each push out the stars near it. Caught: the plant "only the first body is a lens", in the lenses and in the drawing.
- **The gate report (N3).** Its part C2 section now asks the customer about the reading of "enspelarläge" for the slowdown, whether the bent starlight is noticed, and how the slowdown feels. FX_R14.18 stays `klar`: the tests show the reading as written, and the customer's answer may change the reading.

## Addendum 2026-12-10: merged with parts C1 and E

Part C2 was merged with `w9` after parts C1 and E (`0104`, `0106`). What the merge decided:

- **Level format 9:** E's `decor` and C2's `dust` are two lines of `LevelV8ToV9`'s table, `decor` first; `LevelDef` ends with `music`, `decor`, `dust`, and its constructor of version 8 gives no decor and the standard dust. Every level of version 9 names both, in that order: the 17 shipped before, C1's Flykten (`novan.json`), the editor's defaults, the version 9 sample, E's probe levels (`looks`, `decor`, `join`), and C2's own probe level (`effects`), which gains `decor`. E's building block sample (`blocks/v1/port.json`) names it too, and `BlockFormatTest` takes it out with the music and the decor where it makes the block's level one of version 8. Novan gets **40** grains a square: a system with a star at its middle (`0104`), as Jätten has; the builder's choice, open to the customer.
- **Settings format 3:** E's `ghost` and C2's `grid` are two lines of `SettingsV2ToV3`'s table, `ghost` first; `SettingsDef` ends with `fewerFlashes`, `ghost`, `grid`, and keeps one constructor of the twenty fields before them, which gives both `true`. The settings menu's rows: "Färre blixtar" 16, the ghost 17, the grid 18; the rows that open the controls begin at 19.
- **Tuning format 9:** part A's later values, C1's, E's and C2's, in that order in `TuningV8ToV9`. The client's bounds are one: `ceiling` covers E's shares and its two values below 1 (`ghost.strength` 0.5, `camera.joinShare`, which `problem` keeps below 1), and C2's. `LabSessionTest` counts fourteen client values with a ceiling: part A's five shares, E's two and C2's seven, and holds each within its own ceiling, not within 1.
- **The background (the coordinator's decision, D4 of the architecture review):** `SceneBuilder.addWorld` has one hook. `GameScene` draws, behind the play field: the stars, their light bent by the bodies; the level's decor behind the field (`DecorMarks`, `DecorDef.BACK`); the grid; then the field.
