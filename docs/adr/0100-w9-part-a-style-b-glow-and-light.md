# 0100 W9 part A: style B, glow and light

**Status:** in force since part A was merged into `w9`; changed by the addenda at the end: of 2026-12-10, the reviews of part A, and of 2026-12-11, the gate's requirements audit. 2026-12-10, wave W9. Written in English at the customer's request. Changes `clientcore.api` (`Palette`, `HudBlock`, `GameSession.menuArt` and `colours`, `Light`, `Glow`, `ColourVision`, `FrameContext`, `GamePane`, `LabSession.frame`), `client-gdx`'s `RenderStage`, standard chain and painters, the tuning format (version 9), the settings format (version 3, `SettingsDef`) and the Javadoc of `format.api.ProfilesDef`.

## Context

The customer chose visual direction B, "made for the glow", for W9 (`0099`). Part A makes it real: B's palette and its roles, the planets' look, smooth lines 1.6 px wide, the display's colours, line art behind the main menu, the editor's canvas in the new colours; the glow in two steps and light from engines, explosions and suns (FX_R14.12); and the visual part of accessibility, a colour choice for impaired colour vision and fewer flashes (FX_R16.10). B's sketch (`worktree-agent-a8ba1d63cae26bdc9-B`, `8bc87ba`, `d23fdf7`) drew today's eight constants in B's colours through a switch in the painters (`ProposalLook`). That switch is not taken: the palette itself changes.

This note is written in steps with the part's commits: the style; the glow, the light and the smooth lines; and the visual part of accessibility.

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

A light brightens whatever is drawn in the world near it: each channel of the picture times one plus the light's colour times its strength times the falloff, (1 − (d / reach)²)², which is 1 at the centre and falls smoothly to nothing at the reach (`Light.falloff`). If that would take the brightest channel past full, the whole colour is scaled back until it is just full (`Light.brighten`): a light brightens faint lines, fills and rims, but never washes a colour to white. Without that rule the first pictures showed player 1's ship washed white by its own engine, which would undo telling the players apart by colour. A little of each light (the haze) shows on the empty ground too, so that a light reads where nothing is drawn. Light falls on the world only: the interface, the radar and the menus are drawn after the chain and are never lit. A pane has at most sixteen lights (`FrameContext.MAX_LIGHTS`), the strongest; a light whose reach does not touch the pane is left out. The flight lab has engines and suns but no flashes, so no light of explosions.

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
| `flash.calm` | 0.3 | how much of a flash, and of its light, is kept with fewer flashes (FX_R16.10) |

They are the builder's first values, set by looking at still pictures; the play test will judge them in motion.

### Frame cost

Measured by the render probe on this Apple M1 at 1920 × 1080, the mean of 120 frames, in a hidden window:

- **The whole chain** (`timing.properties`, `RenderProbe.measureFullChain`): the fixed W0 scene with eight fronts, sixteen lights and the shipped glow took **2.4 to 4.3 ms** a frame over four runs. Before part A the same measure, with eight fronts and the single-pass glow, gave 0.66 ms. So the light stage and the glow in two steps cost about 2 to 3.5 ms a frame at most.
- **A game's frame** (`timing-game.properties`): the light probe's scene of 435 shapes with three lights, painted with smooth lines by the program's painter and through the standard chain, took **1.9 to 3.5 ms** over three runs. Building the scene and the simulation are not in it.

The numbers varied from run to run by up to a factor of two; why was not found (other work on the computer, or the graphics card's clock, may vary). Either way they leave most of the 16.7 ms of a frame at 60 frames a second. FX_R19.01's frame time, in its stress level with 20 000 particles and 200 bodies, is part F's measurement; the smooth lines draw six triangles where a wide line drew two, which matters most where much is drawn, and only that measurement can show whether it is too much.

### Colours for impaired colour vision (FX_R16.10)

A new setting, **Färgseende** (colour vision): *normalt*, *rött-grönt* or *blått-gult*. Each is a column of the colour table (`ColourVision`): the four players' colours and the red move, the ground, the solid blue and the white stay. Each moved colour stays within about 20° of hue of style B's, so mint stays a green and indigo a blue-violet, and the profile's colour names stay true.

| Role | normal (B) | red-green | blue-yellow |
|---|---|---|---|
| player 1, mint | #59F2A6 | #69E3AC | #1EC844 |
| player 2, yellow | #FFDB40 | #FFFF40 | #F5DB00 |
| player 3, rose | #F26B99 | #E7037E | #FF6ACD |
| player 4, indigo | #7366FF | #4368FF | #726ECF |
| enemies and warnings, red | #FF4C26 | #F1130D | #EF0000 |

**How they were checked and chosen.** As the proposal did (`docs/waves/W9/visual-proposal/proposal.md`, "Colour vision"): each colour as normal vision and the three common kinds of colour blindness see it, by the simulation of Machado, Oliveira and Fernandes (2009) at full strength on linear sRGB, and the CIEDE2000 difference of each pair in CIE Lab (D65). The six colours that must be told apart are the four players', the red and the shared white; each player's is also compared with the solid blue. The builder searched by computer (hill-climbing from B's colours, several seeds) for the colours that keep the weakest pair farthest apart for the kinds each choice is for, with each colour's hue kept within 20° of B's, its lightness at least 50 and its chroma at least 45, so that it shows on the dark ground and keeps its colour under the glow; then each found colour was rounded to the hex above.

| Weakest pair (CIEDE2000) | normal | red-weak (protan) | green-weak (deutan) | blue-weak (tritan) | against the solid blue |
|---|---|---|---|---|---|
| B's own colours | 25.8 | 13.8 | 15.2 | 11.4 | 7.6 (deutan) |
| red-green, over normal, protan and deutan | | 20.3 | | | 9.9 |
| blue-yellow, over normal and tritan | | | | 24.4 | 12.4 |

About 2 to 5 looks the same and above about 20 is clearly different. So the red-green choice keeps the six clearly apart for both red-green kinds, where B's own colours were at 13.8; the blue-yellow choice raises 11.4 to 24.4. A player against the walls stays weaker (about 10 to 12): walls and players are told apart by shape as well. These figures are the builder's own computation; the proposal's figures for B (15, 13, 14, 12) were made by a method its notes do not record, and this computation does not reproduce them exactly.

The choice reaches everything drawn: the panes (`GamePane.colours`, carried in `FrameContext.colours` to the painter and the light stage), the radar and arrows (`OverlayPainter`), the menus, displays and texts (`TextPainter.colours`), the main menu's art, the editor's canvas (`EditorScreen.colours`) and the flight lab (`LabMode`). The marks that tell the players apart by shape are unchanged in every choice.

### Fewer flashes (FX_R16.10)

A new setting, **Färre blixtar** (fewer flashes), on or off. With it on:

- the picture does not **shake** at explosions;
- the **flash** of an explosion or a jump is 0.3 as bright (`flash.calm`, in the tuning file), and so is its **light**, which follows the flash; the glow, which grows from what is bright, is dimmed with them;
- a **protected ship does not blink** five times a second; it is drawn steadily at 0.55 of its strength.

The settings "Skärmskak" and "Blixtar" keep their sliders; fewer flashes acts on top of them. The builder reads FX_R16.10's "möjlighet att minska blixtar" as this one switch: one place to turn the flashing down, as accessibility settings commonly have. That no pattern of the game still flashes three or more times a second when it is on is not shown: only the sources above were gone through.

### The settings file, version 3

The settings file gains `colourVision` (`normal`, `redGreen` or `blueYellow`, `SettingsDef.COLOUR_VISIONS`) and `fewerFlashes`. That is settings format **version 3**; `SettingsV2ToV3` gives a version 2 file style B's own colours and every flash, as the game had them, and refuses a version 2 file that already names either field; `format/src/test/resources/data/v2/settings.json` is a version 2 sample (the shipped settings of W8). A colour vision the game does not have is refused, naming the file and the field (FX_R19.05). The settings menu has the two rows after "Textstorlek"; the rows that open the controls move two down. FX_R16.10's choice between holding and toggling for thrust and abilities is part B's.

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
- the glow's and the light's values;
- the colour-vision choices, how they were searched for, and that the profile's colour names stay the same in each;
- fewer flashes as one switch with those three effects.

## Tests

`StyleTest` and `PlayerColoursTest` in `client-core`:

- the palette is B's eight colours (`thePaletteIsStyleBsEightColours`, FX_R14.19);
- every player's colour is its own, and none is the computer's, the shared white, the solid blue or the ground; the four marks differ (`everyPlayerHasAColourThatNoOtherPlayerNoEnemyAndNothingSharedHas`, FX_R14.19);
- planets and walls share `SOLID` and differ by shape (FX_R14.19);
- a planet's rim of three fading rings close to the outline, and the dashed edge of its pull: on the circle of the reach, the dashes covering half of it;
- the world's lines are 1.6 px; the display's name line in the player's colour and the rest white; the main menu's art stands to the right of the rows, and no other menu has art.

About thirty existing checks in `client-core` follow the new roles. Each changed for one of four reasons: a constant was renamed (`WALL` → `SOLID` and so on); planets and walls now share a colour, so a test that told them apart by colour tells them apart by shape (a circle against a closed outline; the dashes of the reach are open lines); young exhaust, sparks and stars are all white, so tests that counted sparks or smoke by colour now count them in the particle store (`GameView.particles()`); and the player colours are new (player 3's arrow is rose, a profile's "red" is indigo, the first free colour is mint). The line width checks are 1.6 and 3.2 instead of 1 and 2.

Some render tests check properties of the pictures without a reference image, and they too follow the new look, each for a stated reason (in the test's comment):

- `RenderChainTest`: the empty corner is the ground's #05040F, not black;
- `GameRenderTest`: a display's name line is in the player's colour (more than 80 pixels) and its numbers white (more than 1000), where the whole display was in the player's colour (more than 300);
- `FlightLabRenderTest`: player 1's mint is told by its hue, since the smooth lines' edge pixels fade into the ground; an outline is under 180 such pixels, where it was under 120, since the lines are heavier; fresh exhaust is yellow or a warm white, not the old pale yellow; old exhaust is told by red well above green and blue, since near the engine its light and the glow turn it orange, and a second of lift-off needs 10 such pixels below the ship's middle, where it needed 20 below its box; the planet's tint is the solid blue at 0.07, about (8, 13, 42), not the sand colour's fifth.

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
- a light doubles a faint grey line, keeps player 1's mint mint by its own engine's yellow light (green full, red and blue well below), and adds its haze on the empty ground;
- an engine lights at its nozzle only while it thrusts, as much as it thrusts, 70 e out; a planet gives no light;
- a sun shines steadily as far as five radii, and lights nothing in a pane its light does not reach;
- an explosion lights as bright as its flash, yellow and then red, fading every frame, and goes out with it (also FX_R14.13);
- a pane keeps the sixteen strongest lights, strongest first; a frame with seventeen is refused;
- a pane's frame carries its lights and the glow of the tuning values, in two steps.

`ColourVisionTest` in `client-core` (FX_R16.10), with the simulation and CIEDE2000 in a test helper, `ColourDifference`, whose CIEDE2000 gives Sharma's test values: the red-green choice keeps the six colours at least 20 apart for normal, protan and deutan vision, more than 5 better than B's, and the players at least 9.5 from the solid blue and better than B's; the blue-yellow choice at least 24 for normal and tritan vision, more than 10 better than B's, and 12 from the blue; B's own colours above 11 for every kind; every choice keeps each colour within 21° of B's hue and the ground, blue and white unchanged, and its words are the settings file's.

`ColourVisionSettingTest` in `client-core` (FX_R16.10, FX_R16.06): the menu row cycles normal, red-green, blue-yellow and back, the game's colours change at once and are saved; the panes' frames carry the choice; fewer flashes is a row that is saved; with it an explosion shakes nothing and its flash and light are 0.3 of what they are without; a protected ship blinks without it and is steadily 0.55 with it.

`AccessibilitySettingsFormatTest` in `format`: a version 2 file gets normal colours and every flash, and equals the shipped settings otherwise; a version 2 file naming `fewerFlashes` is refused; each colour vision is read and an unknown one refused naming the file and the field (FX_R19.05).

`ColoursRenderTest` in `client-gdx` (tag `render`, FX_R16.10): the probe draws a disc of each player's colour and the red in each choice's colours (`colours-normal.png`, `colours-redGreen.png`, `colours-blueYellow.png`), and the middle of each disc is the colour the choice gives its role, within two levels of 255.

`LookTuningFormatTest` in `format`: a version 8 tuning file gets the glow and light values the game ships, and keeps its own.

`GlowAndLightRenderTest` in `client-gdx` (tag `render`, FX_R14.12), on the probe's fixed scene, with no reference image: every pixel of `lit.png` is the world's pixel brightened as `Light.brighten` and the falloff in `client-core` say, within three levels of 255, and unchanged beyond the reach; in `glow-tight.png` and `glow-wide.png` both steps add light just outside the bright beacon, only the wide step reaches 20 px out, and the ground far from anything bright, and the grid below the threshold, do not glow.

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
| a light may wash a colour to white, in `Light.brighten` | `aLightBrightensAFaintLine…` |
| the same in the shader | `aLightBrightens…` (render), whose second light falls on the bright nose of the scene's ship |
| the picture shakes with fewer flashes | `withFewerFlashesAnExplosion…` |
| flashes as bright with fewer flashes | `withFewerFlashesAnExplosion…` |
| a protected ship blinks with fewer flashes | `withFewerFlashesAProtectedShip…` |
| the row of fewer flashes only turns it off | `fewerFlashesIsChosenInTheSettings` |
| a pane's frame drops its colours | `theColoursForColourVision…` |
| the red-green indigo back to B's | `theRedGreenColours…` |
| the blue-yellow red back to B's | `theBlueYellowColours…` |
| the painter ignores the frame's colours | `eachColourVisionsSwatches…` (render) |
| a version 2 file gets fewer flashes | `aVersionTwoSettingsFile…` |
| any colour vision word accepted | `aColourVisionTheGameDoesNotHave…` |

Three plants proved nothing and were replaced: dropping the check that an engine thrusts changed nothing, since a light of no strength is left out anyway; dropping a uniform from a shader stopped the probe, since a shader with an unused uniform is refused; and a protected ship's steady branch made unreachable with `&& false` did not compile.

## Consequences

- Every reference image moves. The render tests fail against the old references until the image review approves new ones and a `golden` commit installs them; this branch installs none.
- `FrameContext` and `RenderStage` were frozen at the W3 gate or drafts for W9 (`0034`, `0036`); this note adds the lights and the glow to the one and `prepare` to the other.
- Two builders bumping the tuning format at once would both take version 9; part D's sound values, if any, go into the same version 9 when the parts are merged, as W8's parts did (`0083`).
- `Palette` was frozen at the W3 gate (`0031`, `0034`); this note changes it. Its constants are renamed, so any code outside this repository that named them would not compile; there is none.
- B's risks for the play test (`0099`): a planet and a wall told apart by shape only; indigo text ("Spelare 4") dim on the dark ground; glow smearing small player marks at play zoom. Only a person can judge them.
- An explosion's flash, a filled white disc, is lit by its own light and glows: close up it is a white disc that covers what is under it for a moment (`game-light.png`). Whether that is too much is for the play test; fewer flashes softens it.
- Two builders changing the settings format at once would both take version 3; part B's hold-or-toggle choice belongs in the same version when the parts are merged.
- Whether the colour-vision choices work for people with impaired colour vision is computed, not seen: the simulation is a model, and only such players can say. Whether fewer flashes is enough for players sensitive to flashing only they can say.
- Only a person can judge how the glow and the light look in motion: whether the glow pulses or smears as things move, whether a light reads as light, and whether any of it tires the eye.

## Addendum, 2026-12-10: the reviews of part A

Answers the image review of part A (`bildgranskare`, at `5f638a1`: O1, D1, D2) and the architecture review (`arkitekturvakt`, at `5f638a1`: D2, D3 and notes N4 to N7 and N10 to N12). Built on branch `w9-afix` from `w9` at `f007847`. The text above stands as it was decided; where this addendum changes it, this addendum holds.

### A glow or a haze never washes a colour past its own full strength (O1, D1)

The image review refused `game-light.png`: the flash of a mine close up was a disc of pure white in which player 2, alive, could not be seen (FX_R14.17, which is done). It refused `game-map.png` and `game-door-map.png`: the map's filled bodies came out cyan, #51FFFF to #57FFFF, not the solid #3399E0, and player 1's mark #74FFFF (FX_R14.19, at most eight colours). Both had one cause, as the review inferred: `glow.frag` added the two halos to the picture and cut each channel at full. Inside a large bright shape the halo is the shape's own bright part, 1.7 times over with the shipped steps (0.9 + 0.8), so every channel there went to full: white over a flash, cyan over the blue.

The rule is now the one `Light.brighten` already kept for the light itself: **what the glow and the haze add to a point is in proportion to the room the point has left below its own full strength, (1 − its brightest channel)²**, and a sum past full is scaled back as a whole (`Glow.add`, new, and `Light.brighten`'s haze; `glow.frag` and `light.frag` compute the same). On the dark ground (#05040F) the room is 0.89, so the halo round a line and the haze round a light show nearly whole; on a colour at full strength the room is 0, so a ship's outline on a flash, a sun's body or a filled shape keep their colour. The square, not the room itself, keeps a filled body in the solid blue within a few levels of 255 (the plain room would have brightened it to #37ADFF); the glow on the ground is a tenth weaker than before.

What changes in the pictures: a flash is no longer white but takes the colour of its own light, a warm cream while its light is yellow and a pink-grey when it turns red, because the light brightens and tints it and the glow no longer drives it to white. A ship on it keeps its colour: player 2's yellow, lit by the flash's yellow light and its own engine at the shipped values, is a saturated yellow-orange on a pale cream. That is told apart by saturation rather than by hue, the weakest case, and a person at the screen must judge whether it is enough in motion.

Tests, each seen to fail before the change:

- `LightsTest.theGlowAddsAHaloOnTheGroundButNeverWashesAColourPastItsOwnFullStrength` (FX_R14.12, FX_R14.17, FX_R14.19): player 2's yellow under the halo of a white flash at the shipped glow is exactly its yellow; the solid blue under its own halo stays within 6 levels; the ground takes more than 0.8 of a halo; a halo past full keeps its hue. Against the old rule (add, then cut at full) it failed on the yellow's green channel.
- `LightsTest.theHazeOfALightDoesNotWashAColourAtItsFullStrength` (FX_R14.12, FX_R14.17): with the old haze it failed.
- `GlowAndLightRenderTest.aShipOnTheLargestFlashKeepsItsColourThroughTheLightAndTheGlow` (render, FX_R14.17, FX_R14.12): the probe draws `flash.png`, a white flash 150 px in radius, larger than the 108 px of `game-light.png`, at its first brightness, with player 2's outline on its middle, through the standard chain with the explosion's light, the engine's and the glow at the shipped values. At least 60 pixels in the ship's box are in reach of player 2's yellow (hue within 15°, saturation and brightness at least 0.6), and the flash 40 px round it is not. With the old shaders: 0 pixels.
- `GlowAndLightRenderTest.theMapsFilledBodiesKeepTheSolidBlueThroughTheGlow` (render, FX_R14.19, FX_R14.12): the probe writes where `game-map.png`'s filled bodies lie (`game-map-bodies.txt`), and each is the solid blue as strongly as the map draws it on the ground, within 16 levels. With the old shaders: #53FFFF where #2E8ACB was expected.

### The haze is the light's (architecture N6)

`LightStage` read the haze from the frame's `Glow`, so a frame without glow lit without haze: turning the glow off changed the light stage. The haze is now a component of each `Light` (`Light.haze`, from `light.haze`, set by `Lights` on every light it makes), and `Glow` no longer has one. `Light(x, y, reach, colour, strength)` keeps its meaning as a light with no haze. `Light.brighten` takes the haze falling on a point as a colour, each light's colour times its strength there times its haze, as `light.frag` sums it per light (`u_hazes`). `FrameContext` and `GamePane` are unchanged.

### The light's and the flashes' last values in the tuning file (architecture D3)

Five values that the play test may want to move were numbers in code beside their siblings in the tuning file. They are now in tuning format 9, which is still W9's one version: `TuningV8ToV9` gives a version 8 file them with the values below, the shipped file has them, and `LookTuningFormatTest` checks them on the version 8 sample.

| Name | Value | Meaning | Was |
|---|---|---|---|
| `glow.tightSpread` | 1.0 | how far apart the tight step's blur samples lie, in pixels of its half-size copy | `GlowStage.TIGHT_SPREAD` |
| `glow.wideSpread` | 1.6 | the same for the wide step, in pixels of its quarter-size copy | `GlowStage.WIDE_SPREAD` |
| `light.nozzle` | 1.2 | where an engine's light sits, in ship radii behind the ship's middle | `Lights.NOZZLE` |
| `light.explosionYellow` | 0.4 | for how much of its flash's life an explosion's light is yellow before it turns red | `Lights.YELLOW_SHARE` |
| `flash.calmProtected` | 0.55 | how strongly a protected ship is drawn, steadily, with fewer flashes (FX_R16.10) | `GameScene.PROTECTED_CALM` |

The spreads travel to `GlowStage` in the frame's `Glow`, which is now `Glow(tight, wide, threshold, tightSpread, wideSpread)`. The values are the same as before, so no picture moves by this. The style constants (`SceneBuilder.LINE`, the rim's rings, the dash, `BODY_FILL`, `Palette.GREY`) stay in code, as the review accepts, by `0100`'s decision that the look's colours and line widths are code.

### Upper bounds on the new values (architecture N12)

`ClientTuning.problem` now also refuses a share above 1: `glow.threshold`, `light.haze`, `light.explosionYellow`, `flash.calm` and `flash.calmProtected`, so that fewer flashes cannot make a flash brighter. A tuning file with one is refused naming the file and the value (FX_R19.05), and the lab's panel does not take it. `Lights.glow` no longer cuts the threshold at 1, since a file cannot give more. The two spreads must be greater than zero. The amounts of the glow and the strengths of the lights keep no upper bound: more than 1 has a meaning for them. `LabSessionTest.noAmountOfPressingInThePanelStopsTheLabAndStepsBackAreExact` changed with it, for that reason: the five shares now stop at the last notch below 1, as the gravity factors stop below 2, so they no longer come back exactly to where they started; the test names them by asking `ClientTuning.problem`, checks that they stay at most 1, and counts them among the values that end away from their start.

Tests, each seen to fail first: `LookTuningFormatTest` (the five on the version 8 sample: `missing tuning value 'light.nozzle'` before the migration had them); `LightsTest`: the engine's light sits `light.nozzle` radii back and carries `light.haze`, an explosion's light is yellow for `light.explosionYellow` of its frames give or take one, a pane's frame carries the glow's spreads and its lights the haze, and `aShareOfTheLightsOrOfTheFlashesAboveWholeIsRefusedAndABlurMustSpread`; `ColourVisionSettingTest`: a protected ship is drawn steadily at `flash.calmProtected`.

### The full chain's probe shows every stage (image review D2)

`chain.png` and `screen.png` were drawn with `FrameContext(width, height, rings)`, which since part A means no light and no glow, so `chain.png` was byte for byte `distorted.png`, and `RenderChainTest.aShockwaveAndGlowVisiblyChangeTheImage` passed on the distortion alone. The probe now draws them through the standard chain with the front, the two lights of `lit.png` with the shipped haze, and the shipped glow, and also writes the same frame without its front (`chain-flat.png`), without its lights (`chain-unlit.png`) and without its glow (`chain-noglow.png`). The old test is renamed for what it shows, `theFullChainLooksDifferentFromThePlainWorldImage`, and `RenderChainTest.eachStageOfTheFullChainChangesTheImage` (render, FX_R14.12) asks that `chain.png` differ from each of the three in more than 0.2 % of its pixels by more than 8 levels. With the old frame it failed: `chain-unlit.png` was the same as `chain.png` to the last pixel. `RenderProbe`'s Javadoc names the four stages. `chain.png` and `screen.png` therefore move and return to the image review; this branch installs no reference.

### The lab's frame takes the colour vision (architecture N4)

`LabMode` in `desktop` took `LabSession.frame(width, height)` and rebuilt the `FrameContext` to put the colours for the player's colour vision in, so the decision of which colours the lab draws in sat in `desktop`. `LabSession.frame(width, height, colours)` now takes them and returns the whole frame, and `LabMode` renders it as it is; a stopped lab gives `FrameContext.plain` in those colours. `desktop` no longer calls a `FrameContext` constructor, which the review's proposed build rule (its D1) needs first; the rule itself is not added here. Test: `LabSessionTest.theLabsFrameIsDrawnInTheColoursForThePlayersColourVision` (FX_R16.10), each colour vision on the frame with the engine's light, and on a stopped lab's; it did not compile before the change.

### Smaller notes of the architecture review

- **N5, `Light.falloff`, `Light.brighten`, `Light.at` and now `Glow.add`** are public but not called by production code. They are deliberate: they are the specification of what `light.frag` and `glow.frag` compute, written once in `client-core` where a fast test can hold them, and the render tests (`GlowAndLightRenderTest`) hold the shaders to them pixel by pixel (`lit.png`) or by the property they promise (`flash.png`, the map's bodies). A later sweep for unused public code (FX_R18.11) must not remove them.
- **N7, four Javadoc comments that did not match the code:** `GlowStage` now says the wide step's samples lie as far apart as the frame's glow says, 1.6 pixels of its copy as shipped, not "twice as wide"; `DrawListPainter` says the full-strength strip is the line's width less one pixel; `GamePane.frame()` names the colours it carries; and `SettingsDef`'s constructor in version 1's shape says it gives style B's own colours and every flash.
- **N10, the `FormatVersion` row of `granssnitt.md`:** it now reads "avstämning 9 (one version for W9: the glow, the light and fewer flashes, …; version 8 was W8's one version: …)", where it read as if 9 were W8's one version. `FormatVersionRowTest` reads the numbers outside the parentheses and still passes.
- **N11, the word `"normal"`** is written once, `SettingsDef.NORMAL_COLOURS` (new, `format.api`), the first of `COLOUR_VISIONS`; `SettingsDef`'s constructor in version 1's shape, `SettingsStore`, `SettingsV2ToV3` and `ColourVision.NORMAL` use it. Nothing behaves differently, so no test was added; `ColourVisionTest` and `AccessibilitySettingsFormatTest` still pass.

**Left as they are**, as the review allows: D1, the merge hazard with part F, is a note for the merge, which has been done (`f007847`): `Game.drawMatch` renders `pane.frame()` and paints the overlay in `pane.colours()`, read in the source, not run; its proposed archtest rule against `FrameContext` constructors in `desktop` and `client-gdx` main is not added (N4 makes it possible; `OverlayPainter` and `EditorScreen` use `FrameContext.plain`, which the rule would allow). N1 (frozen items changed by decision, and `0036`'s question answered by `RenderStage.prepare`: yes, a stage may own targets of its own) and N2 (`moduler.md` in a later commit) are process, recorded here. N3 (`GameView.particles()`) was the merge's. N8 (the two migrations' policies for a new name in an old file) and N9 (the format tests that compare with the whole shipped file, which part B's and the play test's changes will break) are left for whoever changes those files next. The proposed build rules 2 and 3 (that `ColourVision` keeps the ground, blue and white, which `ColourVisionTest` already asks; and an archtest rule on `Palette.red/green/blue`) are not added.

**What these changes do to the pictures:** every game image moves a little, since the glow on the ground is about a tenth weaker and full-strength colours no longer take a halo; the flashes, the map's bodies, the suns' bodies and `chain.png` and `screen.png` move most. No reference is installed on this branch; all return to the image review.


## Addendum, 2026-12-11: the gate's requirements audit (O1, D1)

The W9 gate's requirements audit (`docs/waves/W9/krav-grind.md` when the reports are copied in) found one obstacle and one defect that touch this part.

### O1: the flight lab's arrow test asked for the colour of before style B

`FlightLabRenderTest.theFirstViewShowsTheShipStandingOnThePlanetWithReadableText` (FX_R03.11, `klar`) failed against the reference installed at the gate. It looked for the gravity arrow under the landed ship as pixels whose blue is above 150.

- **The arrow is drawn as its role says.** It is drawn in `Palette.SOLID` (0x3399E0, the bodies' blue since this part) at an arrow's strength, 0.7 (`SceneBuilder.addArrow`), over the planet's tint.
- **What the image holds.** In the approved `lab-start.png` (`golden/macos-aarch64/`) and in this build's rendering alike:
  - the shaft is (32, 96, 147), about 0.66 of the solid blue;
  - the head, where its lines overlap, is up to (50, 150, 220);
  - the tint is about (9, 27, 60).
  
  So 150 was a threshold from the old colours, not the arrow's role. The arrow is not drawn too faint, and its drawing is not changed. No image moves.
- **The test now finds the arrow by its role.** A pixel of the arrow is one with at least half the solid blue's green and blue, and blue over green over red, as the solid blue is. Neither the tint nor the ship's mint passes.
- **What it asks.** From 4 px under the ship's ring, past the planet's outline the ship stands on, it asks for at least 15 rows with such pixels. The widest row, the head, must be at least 4 px across and lie in the far half of the arrow, so that the arrow points down into the planet. In the reference: 40 rows, the head 6 px across at its lower end.
- **Fault planted:** the arrow drawn against the pull (`SceneBuilder`, `-pull`). The test failed with "the gravity arrow under the ship: 0 rows", and the reference comparisons of `lab-start.png` and `lab-screen.png` failed too. The fault was taken out.

**`./gradlew :client-gdx:renderTest`**, run once, alone, under `caffeinate -d -i nice`, on this branch after the commits of 2026-12-11 (`4de46314` and this one): 76 tests, 2 failed.

- `game-mission-together.png` against W8's reference. This was expected: its new reference was refused at the gate's image review.
- `lab-screen.png`: 74 pixels in one place, the lab panel's line "(146 till nedanför)", which now reads "(147 till nedanför)".
  - The cause is the client value `dry.noticeSeconds` that `0090`'s addendum of 2026-12-11 adds, one more row in the tuning panel.
  - The picture is otherwise the same. Its reference moves only in a `golden` commit after the image review, which this round has not done.

The arrow test and every other test of `FlightLabRenderTest` passed, apart from the lab-screen comparison.

### D1: what waits for a person, and FX_R14.12

- **FX_R14.12** ("Linjegrafiken ska ha glöd, och ljuskällor … ska lysa upp det som är nära") is `klar`. `LightsTest` and the render tests `GlowAndLightRenderTest` (5 of 5) and `RenderChainTest` (11 of 11) passed in that run, and they show its whole text, as the audit judged. How the glow and the light look in motion, which this note leaves to a person above, is a question for the play test. It is not a condition of the requirement's text.
- **FX_R14.19** gets `manuell: docs/waves/W9/grindrapport.md` and stays `pågår`. Telling players and teams apart by colour and shape at play zoom under the glow is B's named risk. The gate report asks it, and its decor questions belong to it.

## Addendum, 2026-12-11: the teams told apart by shape (the gate's image review, B1)

The W9 gate's image review, run again after the computer restarted (`docs/waves/W9/bilder.md`, B1, on `w9` at `f37d628`), found that the two teams differed by colour only: each ship had a ring of the same shape in its team's red or blue, and at play zoom that ring lay 1–2 px inside the ring a small ship's player gets (`game-flag.png`, `game-battle.png`). FX_R14.19 asks for players and teams to be told apart by colour *and* shape. This note's "the teams are told apart by their rings as well" did not meet that.

**Decided (builder's choice; the customer has not been asked).** A team's mark is a circle for the red team and a square for the blue (`TeamMarks.teamMark`). Its radius, or the square's half side, is at least 4 px (at the reference height) outside the player's ring of 10 px, so the two read as two marks; a large ship's mark stays at 1.8 times its radius. Teams beyond two, which no team mode has, keep the circle.

**Shown by.** `GameViewTest.theTwoTeamsMarksDifferInShapeAsWellAsColourAndStandClearOfThePlayersRing`, tagged FX_R14.19 for that part: it fails if the blue mark is a circle, and fails with the gap set to 0. FX_R14.19 stays `pågår`: whether the marks can be told apart at play zoom under the glow is still the gate report's question for a person. The team scenes' references change and go back to the image review before they are installed.
