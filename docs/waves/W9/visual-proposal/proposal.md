# Fysix 2: a visual direction before W9

W9 adds glow, light, star dust, a bending background grid, the world wave and swirling particles. Each of these takes the colours and line weights it is given, so the look should be chosen first. Below are today's look and three directions to choose from. **A is the closest to today's look.** All four were rendered by the game's own picture probe, from the same scenes, at 1280 × 720. The folder `compare/` puts the four side by side for each screen.

All three directions stay within the style rule (FX_R14.19): line graphics on a dark ground and no more than eight base colours. B and C also give every player a colour that no enemy and nothing shared has; A does not. In all of them a player is also told apart by shape: by the player's mark (none, a dot, a bar or a tail) and by the ring round a small ship. All three also carry the fixes the image reviews asked for:

- Shared things (an open or shared pad, a shared turret, race gates and the arrow to the next gate) no longer have a player's colour.
- Computer ships have a ring broken into four brackets, so they are told from players by shape even at play zoom. They are drawn at least 12 px long, and the drone, bomber and minelayer have new outlines: a diamond, a cross-shaped plane and a fork.
- The editor's panel fits the window. The error list comes first, the properties scroll in their own box, and the cursor readings and the time slider are in view.

## Today (for reference)

The eight colours are near-black ground, blue walls, sand planets, green, pale yellow, white, red-orange and grey. Players 1–4 are green, pale yellow, white and red. The problem is that white is also the colour of everything shared, and red is also the colour of every enemy. For a red-green colour-blind player, green and pale yellow are almost the same colour (see "Colour vision" below).

## A: today's look, tidied

**What changes.** Only the review fixes above. Shared things turn grey, which no player uses. The eight colours stay as they are, and so do the HUD (seven lines of text in the player's colour, radar at the bottom middle), the main menu, the planets (sand discs with a faint ring where the pull ends), the suns and the stars. The editor gets the panel fix.

**Palette.** #000005 ground, #408CF2 walls, #CC9E59 planets, players #59FF8C / #FFF299 / #E6EBFF / #FF5926, enemies #FF5926, shared #80808C, warnings #FF5926.

**What it costs W9.** Least work now, but more later. Pale yellow and white blow out to plain white under a strong glow, so players 2 and 3 would lose their colour unless the glow is held back. The colour-blind setting (FX_R16.10) would need a whole second palette.

**Requirements touched.** FX_R14.19 improves but is not met for player 4, who still shares the enemies' colour and is told apart only by shape. It also touches FX_R07.08 (shared pads), FX_R08.14 (the arrow to the gate), and the editor's FX_R11.08, FX_R11.12 and FX_R11.25.

**Risks.** Players 1 and 2 are nearly identical for red-green colour blindness. Player 4 and the enemies differ only by the brackets and the outline.

## B: made for the glow

**What changes and why.** A deep blue-black ground and saturated colours of middle brightness. Under glow these keep their colour as a halo instead of burning to white.

- **Planets and walls:** everything solid is one cyan blue. That frees two colours, so all four players and the enemies get colours of their own. A planet has a soft atmosphere of three fading rings and a dashed line where its pull ends.
- **Lines:** a little heavier (1.6 px), so that the glow has something to bloom from.
- **HUD:** the same lines as today. The name is in the player's colour and the numbers in white.
- **Stars and suns:** the background stars stay as today. A sun stays yellow with its rays and glows strongly.
- **Menu:** line art behind the main menu: a planet with its atmosphere, a moon, a few lines of the bending grid, and a ship. The menu is not yet drawn through the glow.
- **Editor:** the canvas takes the new colours; the panel is as in A.
- **Glow and grid:** the pictures include a still sketch of the bending grid and a rough two-step glow, so you can judge the colours under them. These sketches are not W9's effects.

**Palette.** #05040F ground, #3399E0 everything solid, players #59F2A6 mint / #FFDB40 yellow / #F26B99 rose / #7366FF indigo, enemies and warnings #FF4C26, shared and text #EBF0FF, grey = faint white.

**What it costs W9.** A little more than A: one colour table, and tests that follow the new roles of the colours (about thirty test checks changed in the sketch). It suits glow, light, the bending grid and the world wave best of the three. It would need smoother lines, because 1.6 px lines are jagged without them.

**Requirements touched.** FX_R14.19 is met: four player colours, none shared with the enemies or with shared things. It previews FX_R14.10 and FX_R14.12. FX_R14.07 still holds: the exhaust fades from yellow over red to a faint grey. The colour names a profile offers change to mint, yellow, rose and indigo (FX_R13.09).

**Risks.**

- A planet and a wall now share a colour and differ only by shape.
- Indigo text ("Spelare 4") is dim on the dark ground.
- The grid makes busy scenes busier.
- Glow can smear the small player marks at play zoom.

## C: a calm map with gauges

**What changes and why.** The world is drawn like a chart: a night-blue ground, thin 1 px lines, little glow and dimmer stars.

- **Planets and walls:** everything solid is one pencil grey, so only what moves is in colour. A planet is drawn as contour lines out to the dashed edge of its pull, over a straight grid.
- **HUD:** each display shows hull, shield, energy and fuel as ten-segment gauges. Hull and fuel turn red when low.
- **Radar:** in a split screen it moves to the lower left corner, away from the middle of the play.
- **Stars and suns:** the background stars are dimmer. A sun is amber with its rays.
- **Menu:** drawn as a map legend: thin rules, a bar beside the chosen row, and a chart of a planet with its contour lines behind it.
- **Editor:** the canvas takes the new colours; the panel is as in A.

**Palette.** #0B111A ground, #8F8778 everything solid, players #59E69E green / #FFD147 amber / #739EFF blue / #F273BF pink, enemies and warnings #FF542E, shared and text #F0EBDB, grey = faint white.

**What it costs W9.** B's work plus the gauges and the radar move, which are already sketched. W9's effects would be kept quiet. The grid would bend only gently, and the glow and world wave would stay low, so less of W9's spectacle shows.

**Requirements touched.**

- FX_R14.19 and FX_R14.07 as in B; the profile colours become green, amber, blue and pink (FX_R13.09).
- FX_R16.01: the HUD shows the same facts, laid out differently. The display is two lines taller: nine lines instead of seven.
- FX_R08.14: the radar moves.
- FX_R14.10 would be a straight or gently bending grid.

**Risks.**

- It may feel flat in play.
- Thin lines can flicker when moving.
- The taller display covers more of a quarter screen with four players.
- Grey walls are quieter, so hazards rely on red.

## Colour vision: how each palette was checked

The colours that must be told apart are players 1–4, the enemies and the shared colour. I checked them with a standard simulation (Machado 2009, full strength) of the three common kinds of colour blindness. Then I measured how far apart the colours are (CIEDE2000):

- about 2–5 means "looks the same";
- above about 20 means "clearly different".

| Weakest pair | Normal | Red-weak (protan) | Green-weak (deutan, most common) | Blue-weak (tritan, rare) |
|---|---|---|---|---|
| Today | P3/shared **0**, P4/enemy **0** | **0**, and P1/P2 **2** | **0**, and P1/P2 **5** | **0**, and P2/P3 **6** |
| A | P4/enemy **0** | **0**, and P1/P2 **2** | **0**, and P1/P2 **5** | **0**, and P2/P3 **6** |
| B | P1/shared 15 | P1/P2 13 | P1/P3 14 | P1/shared 12 |
| C | P1/shared 13 | P3/P4 10 | P1/shared 10 | P2/shared 11 |

No eight-colour palette keeps four players, the enemies and the shared colour clearly apart for every kind of colour vision. A computer search for the best set, with white, yellow and red fixed, reached about 12 at best. So shape must still do the work, and today's player marks are small at play zoom. The simulated pictures are in `colour-vision/`.

## Images

- `compare/`: each screen with the four looks side by side. The ones to look at first:
  - `game-four.png`: four players, all four enemy classes and a shared pad;
  - `game-split.png`: a split duel with its HUD and radar;
  - `game-menu.png`: the main menu;
  - `game-objects.png`: sun, turrets, pickups, crates and mines;
  - `game-enemies.png`: the enemy outlines at play zoom;
  - `game-waves.png`: a planet up close, with the Waves HUD;
  - `editor.png` and `lab-screen.png`: the editor and the flight lab's screen;
  - also `game-marks.png` and `game-race.png`.
- `colour-vision/<look>-game-four.png`: normal vision and the three simulations.

The full sets (29 pictures per look) are not kept here; each can be rendered again from its branch (last line).

## What a still picture cannot show

Motion and feel cannot be judged here:

- glow building and fading, and the grid rippling;
- thin lines flickering, or heavy lines looking jagged, when they move;
- whether the gauges are read in the heat of play;
- how each look feels to play.

The glow and grid in B, and the grid in C, are rough stand-ins. The pictures were checked on one Mac screen only.

## Question

Which direction should W9 build its effects on: A (today's look, tidied), B (made for the glow), C (a calm map with gauges), or a mix, for example B's world with C's gauges and corner radar?

---
*To render again (`./gradlew :client-gdx:renderProbe`): today `2686869` (branch `worktree-agent-a8ba1d63cae26bdc9-today`); A `ffe1d99` (`worktree-agent-a8ba1d63cae26bdc9`); B `d23fdf7` (`…-B`); C `4305ec1` (`…-C`). None of these is merged. Prepared 2026-12-03 from the W6 gate commit `4c7f4c2`. The customer has chosen nothing yet.*
