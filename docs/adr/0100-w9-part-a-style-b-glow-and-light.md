# 0100 W9 part A: style B, glow and light

**Status:** being written on branch `w9-a`; in force when part A is merged into `w9`. 2026-12-10, wave W9. Written in English at the customer's request. Changes `clientcore.api` (`Palette`, `HudBlock`, `GameSession.menuArt`, `Light`, `Glow`, `FrameContext`, `GamePane`, `LabSession.frame`), `client-gdx`'s `RenderStage` and standard chain, the tuning format (version 9) and the Javadoc of `format.api.ProfilesDef`.

## Context

The customer chose visual direction B, "made for the glow", for W9 (`0099`). Part A makes it real: B's palette and its roles, the planets' look, smooth lines 1.6 px wide, the display's colours, line art behind the main menu, the editor's canvas in the new colours; the glow in two steps and light from engines, explosions and suns (FX_R14.12); and the visual part of accessibility, a colour choice for impaired colour vision and fewer flashes (FX_R16.10). B's sketch (`worktree-agent-a8ba1d63cae26bdc9-B`, `8bc87ba`, `d23fdf7`) drew today's eight constants in B's colours through a switch in the painters (`ProposalLook`). That switch is not taken: the palette itself changes.

This note is written in steps with the part's commits: the style, then the glow, the light and the smooth lines.

## Decisions

### The palette and its roles

`Palette` keeps eight constants, now named for their colours, each with its roles:

| Constant | Colour | Roles |
|---|---|---|
| `BACKGROUND` | #05040F | the ground: a deep blue-black, a little above black, so that a glow has a ground to lie on |
| `SOLID` | #3399E0 | everything solid: walls, planets, moons; the pull's arrows and the gravity points that pull |
| `MINT` | #59F2A6 | player 1 |
| `YELLOW` | #FFDB40 | player 2; fresh exhaust; suns; explosive containers; fuel pads; the chosen row of a menu |
| `ROSE` | #F26B99 | player 3 |
| `INDIGO` | #7366FF | player 4 |
| `RED` | #FF4C26 | the computer's ships and shots; danger and warnings (mines, walls that hurt, a path's end on a body, zones that hurt); cooling exhaust |
| `WHITE` | #EBF0FF | text; stars; everything shared (a pad open to all, a shared turret, cargo); drawn faint (`Palette.GREY`, 0.55 of its strength) it is the grey of old exhaust, smoke, loose rock and zones that slow or carry |

The old names map as `WALL`, `BODY` → `SOLID`; `SHIP` → `MINT`; `FLAME` → `YELLOW`; `EMBER` → `RED`; `LIGHT`, `SMOKE` → `WHITE` (grey drawn faint). `Palette.rgb()` gives the colour as one number; `red()`, `green()` and `blue()` remain. The players are mint, yellow, rose and indigo (`PlayerLook.COLOURS`); the computer is red (`GameScene.COMPUTER`). No player's colour is the computer's, the shared white, the solid blue or the ground. The pads' marks of their kind keep their colours: fuel yellow, repair mint, equipment white. The teams of the team modes keep their colours, red, blue (the solid colour) and white: B names no team colours, and the teams are told apart by their rings as well.

The palette stays one colour table in `client-core`, as it was; the project keeps no colours in a data file, and this note does not start one.

### The exhaust keeps white at the nozzle

FX_R14.07 asks the exhaust to go "från vitt och gult vid munstycket över rött till grått". B's yellow is a deep yellow, not a white one, so the exhaust is now white-hot for the first 8 % of its life, yellow until 25 %, red until 60 %, and then grey, white drawn faint. Sparks age the same way. The sketch went straight from yellow; the white step keeps the requirement's words true.

### Planets, walls and lines

- **Planets and walls share `SOLID`** and differ by shape: a planet is a circle, a wall a closed outline. A planet is filled faintly (0.07), has a **soft rim of three rings** just outside its outline, 2.5 px (and 1.2 % of the radius) apart at 720 px height, each fainter (0.4, 0.2, 0.13), and the **edge of its pull is a dashed circle** (dashes 10 px long with gaps as long, strength 0.22). A sun keeps its yellow fill and rays and its red ring where its heat ends; its pull's edge is dashed too.
- B calls the rim "an atmosphere". Since W8 some bodies have real air (FX_R04.30), drawn as a white shell to its top; the rim lies close to every planet's outline so that it is not taken for that air, and the air keeps its shell.
- **The world's lines are 1.6 px wide** at 720 px height, and wider in proportion on larger screens (`SceneBuilder.LINE`). The radar, the map and the editor's canvas keep their lines.

### The display and the menus

- **The display (HUD)** keeps its lines; the first, the player's name, is in the player's colour and the rest in white (`HudBlock.lineColour`).
- **Line art behind the main menu**, built in `client-core` (`MenuArt`) and drawn by `client-gdx` under the menu's text: a planet with its rim and the dashed edge of its pull, a moon on its orbit, and player 1's ship slinging past with its exhaust. `GameSession.menuArt(width, height)` gives it; behind any other menu it is empty. It is not drawn through the glow; drawing the menus through the glow is part B's (FX_R16.16).
- The window and every target of the render chain are cleared to the ground colour.

### Smooth lines

`DrawListPainter` draws every line, outline and the edge of every filled circle as filled triangles: a strip of full strength as wide as the list's lines less one pixel, and on either side an edge one pixel wide that fades to nothing. A slanted line then has no steps. Dots stay squares. This is drawing technique and lives in `client-gdx`; the width is the list's (`DrawList.lineWidth`). The overlay (radar, arrows) and the editor's canvas are drawn smooth too, through the same painter.

### The glow in two steps (FX_R14.12)

`GlowStage` replaces W0's single-pass stand-in. Before the pipeline binds its target (`RenderStage.prepare`, new), it copies the picture's bright parts at half size: four pixels averaged, less the threshold, so that the ground does not glow (`glow-bright.frag`). That copy is blurred across and then up and down with a bell curve of nine samples read as five (`glow-blur.frag`): the **tight step**, about 6 px each way. The tight copy is copied again at a quarter size and blurred 1.6 times as wide, twice: the **wide step**, about 30 px each way. Then `glow.frag` adds both to the picture, each as much as the frame says. The sizes are shares of the picture, so the glow looks the same on any screen.

### Light (FX_R14.12)

**What lights what, and how much, is decided in `client-core`** (`Lights`); `LightStage` and `light.frag` only draw it:

- an **engine under thrust** lights at its nozzle, 1.2 ship radii behind the ship's middle, as strong as its thrust (an afterburner counts as its factor), in yellow;
- an **explosion** lights as bright as its flash and fades with it, yellow for the first 40 % of the flash's life and then red, reaching 2.5 flash radii; it goes out with the flash;
- a **sun** shines steadily, in yellow, out to five of its radii;
- planets, walls, shots, loose objects and the background stars give **no light**.

A light brightens whatever is drawn in the world near it: each channel of the picture times one plus the light's colour times its strength times the falloff, (1 − (d / reach)²)², which is 1 at the centre and falls smoothly to nothing at the reach (`Light.falloff`). A little of each light (the haze) shows on the empty ground too, so that a light reads where nothing is drawn. Light falls on the world only: the interface, the radar and the menus are drawn after the chain and are never lit. A pane has at most sixteen lights (`FrameContext.MAX_LIGHTS`), the strongest; a light whose reach does not touch the pane is left out. The flight lab has engines and suns but no flashes, so no light of explosions.

The chain is now world, light, distortion, glow: light falls on the world before the shockwaves bend it, so what is lit bends with it, and the glow comes last, so lit lines glow more. `GamePane` carries its lights and glow, and `GamePane.frame()` gives the whole `FrameContext`; `LabSession.frame(width, height)` does the same for the lab. `FrameContext(width, height, rings)` keeps its meaning: no light and no glow, for the interface and for tests of a single stage.

### The values, in the tuning file

The glow and light values are client values in `assets/data/tuning.json`, read by `ClientTuning`, as the other client values are. That is a new tuning format, **version 9**; `TuningV8ToV9` gives a version 8 file the values below, and `format/src/test/resources/data/v8/tuning.json` is a version 8 sample.

| Name | Value | Meaning |
|---|---|---|
| `glow.tight` | 0.9 | how much of the tight halo is added |
| `glow.wide` | 0.8 | how much of the wide halo is added |
| `glow.threshold` | 0.08 | how bright a part of the picture must be to glow (above 1, nothing glows) |
| `light.engine` | 0.9 | an engine at full thrust: how much it brightens what lies at its nozzle (1 doubles it) |
| `light.engineReach` | 70 e | how far an engine's light reaches |
| `light.explosion` | 1.0 | an explosion at its first brightness |
| `light.explosionReach` | 2.5 | how far an explosion's light reaches, in radii of its flash |
| `light.star` | 0.7 | a sun |
| `light.starReach` | 5 | how far a sun's light reaches, in its radii |
| `light.haze` | 0.1 | how much of a light shows on the empty ground |

They are the builder's first values, set by looking at still pictures; the play test will judge them in motion.

### Frame cost

The probe's timing (`timing.properties`, `RenderProbe.measureFullChain`) runs the whole chain at 1920 × 1080 on this Apple M1, with the fixed W0 scene, eight fronts, sixteen lights and the shipped glow: **2.4 ms** a frame (mean of 120). Before part A the same measure, with eight fronts and the single-pass glow, gave 0.66 ms. So the light stage and the glow in two steps cost about 1.7 ms a frame at most. The world's drawing on the processor (the triangles of the smooth lines) is not in that number: the probe's scene is drawn with lines of its own. FX_R19.01's frame time is part F's measurement.

### The editor's canvas

The canvas takes the new colours through the same constants; its grid and loose objects are faint white. The editor's panel (VisUI) is unchanged.

### Profile colours

The colours a profile offers are named mint, yellow, rose and indigo (`colour.mint`, `colour.yellow`, `colour.rose`, `colour.indigo` in `assets/text`). The profile file keeps its words, `green`, `yellow`, `white` and `red`, which now stand for players 1 to 4's colours, so no profile file changes and the profile format does not change. FX_R13.09 names no colours; its text does not change.

## The builder's reading of B and of FX_R14.12

The customer chose a direction (`0099`). These are the builder's reading of it, open to the customer:

- planets and walls one colour, told apart by shape;
- the profile colours' names mint, yellow, rose and indigo;
- lines 1.6 px wide;
- the white-hot start of the exhaust, kept for FX_R14.07;
- the rim drawn on every planet and moon, close to its outline, and not as the air of FX_R04.30;
- loose rock, cargo's tether when slack, and zones that slow or carry drawn as faint white (grey), cargo itself white as a shared thing;
- the teams' colours kept: red, the solid blue and white;
- what lights (engines, explosions, suns) and what does not (planets, walls, shots, background stars); FX_R14.12 names "motorer, explosioner, stjärnor", read as engines, explosions and suns;
- light falls on everything drawn in the world, players and enemies alike, and never on the interface;
- the glow's and the light's values.

## Tests

`StyleTest` and `PlayerColoursTest` in `client-core`:

- the palette is B's eight colours (`thePaletteIsStyleBsEightColours`, FX_R14.19);
- every player's colour is its own, and none is the computer's, the shared white, the solid blue or the ground; the four marks differ (`everyPlayerHasAColourThatNoOtherPlayerNoEnemyAndNothingSharedHas`, FX_R14.19);
- planets and walls share `SOLID` and differ by shape (FX_R14.19);
- a planet's rim of three fading rings close to the outline, and the dashed edge of its pull: on the circle of the reach, the dashes covering half of it;
- the world's lines are 1.6 px; the display's name line in the player's colour and the rest white; the main menu's art stands to the right of the rows, and no other menu has art.

About thirty existing checks follow the new roles. Each changed for one of four reasons: a constant was renamed (`WALL` → `SOLID` and so on); planets and walls now share a colour, so a test that told them apart by colour tells them apart by shape (a circle against a closed outline; the dashes of the reach are open lines); young exhaust, sparks and stars are all white, so tests that counted sparks or smoke by colour now count them in the particle store (`GameView.particles()`); and the player colours are new (player 3's arrow is rose, a profile's "red" is indigo, the first free colour is mint). The line width checks are 1.6 and 3.2 instead of 1 and 2.

Faults planted, one at a time, each caught by the test named:

| Fault | Caught by |
|---|---|
| player 4 drawn red | `everyPlayerHasAColour…` |
| two rim rings instead of three | `aPlanetHasASoftRim…` |
| dashes as long as the circle, no gaps | `aPlanetHasASoftRim…` |
| the display's lines all in the player's colour | `theDisplayNamesThePlayer…` |
| art behind every menu | `theMainMenuHasLineArt…` |
| rose one step off | `thePaletteIsStyleBsEightColours` |

`LightsTest` in `client-core` (FX_R14.12):

- the falloff is 1 at the centre, 0.5625 halfway, 0 at the reach and beyond, and falls all the way;
- an engine lights at its nozzle only while it thrusts, as much as it thrusts, 70 e out; a planet gives no light;
- a sun shines steadily as far as five radii, and lights nothing in a pane its light does not reach;
- an explosion lights as bright as its flash, yellow and then red, fading every frame, and goes out with it (also FX_R14.13);
- a pane keeps the sixteen strongest lights, strongest first; a frame with seventeen is refused;
- a pane's frame carries its lights and the glow of the tuning values, in two steps.

`LookTuningFormatTest` in `format`: a version 8 tuning file gets the glow and light values the game ships, and keeps its own.

`GlowAndLightRenderTest` in `client-gdx` (tag `render`, FX_R14.12), on the probe's fixed scene, with no reference image: every pixel of `lit.png` is the world's pixel brightened by exactly the falloff `client-core` computes, within three levels of 255, and unchanged beyond the reach; in `glow-tight.png` and `glow-wide.png` both steps add light just outside the bright beacon, only the wide step reaches 20 px out, and the ground far from anything bright, and the grid below the threshold, do not glow.

| Fault | Caught by |
|---|---|
| an idle engine lights at a third of its strength | `anEngineLights…`, and two others |
| a planet gives light | `aSunShines…`, `anEngineLights…` |
| no limit of sixteen lights | `aPaneKeepsTheSixteenStrongest…` |
| an explosion's light never turns red | `anExplosionLights…` |
| the falloff (1 − d²) instead of (1 − d²)² | `lightFallsOffSmoothly…` |
| an engine as bright at half thrust as at full | `anEngineLights…` |
| the shader's falloff (1 − d²) | `aLightBrightens…` (render) |
| the wide step no wider than the tight | `theGlowHasATightStep…` (render) |
| the wide step added as much as the tight step says | `theGlowHasATightStep…` (render) |
| the threshold all but ignored | `theGlowHasATightStep…` (render) |

Two plants proved nothing and were replaced: dropping the check that an engine thrusts changed nothing, since a light of no strength is left out anyway; and dropping a uniform from a shader stopped the probe, since a shader with an unused uniform is refused.

## Consequences

- Every reference image moves. The render tests fail against the old references until the image review approves new ones and a `golden` commit installs them; this branch installs none.
- `FrameContext` and `RenderStage` were frozen at the W3 gate or drafts for W9 (`0034`, `0036`); this note adds the lights and the glow to the one and `prepare` to the other.
- Two builders bumping the tuning format at once would both take version 9; part D's sound values, if any, go into the same version 9 when the parts are merged, as W8's parts did (`0083`).
- `Palette` was frozen at the W3 gate (`0031`, `0034`); this note changes it. Its constants are renamed, so any code outside this repository that named them would not compile; there is none.
- B's risks for the play test (`0099`): a planet and a wall told apart by shape only; indigo text ("Spelare 4") dim on the dark ground; glow smearing small player marks at play zoom. Only a person can judge them.
- An explosion's flash, a filled white disc, is lit by its own light and glows: close up it is a white disc that covers what is under it for a moment (`game-light.png`). Whether that is too much is for the play test; fewer flashes softens it.
- Only a person can judge how the glow and the light look in motion: whether the glow pulses or smears as things move, whether a light reads as light, and whether any of it tires the eye.
