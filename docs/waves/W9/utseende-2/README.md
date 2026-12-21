# A second look: the font, the menus, the display and the radar

Written in English at the customer's request. 2026-12-20. These are sketches for the customer to choose from. Nothing in the game has changed.

## Why

The customer started the game after W9 and W9b and said "wow! snyggt!". They also named three problems:

- the font is not good, and they want a cool, slightly retro space font;
- the menus are not thought through and are not pretty;
- the heads-up display and the mini-map are not pretty.

The customer then answered four questions in the chat:

- **The font:** show candidates.
- **Where it goes:** headings and menus. Long texts get an easy-to-read font.
- **The display and radar:** sketches of two directions.
- **What is wrong with the menus:** they are only a list of text, there is too much on one screen, and it is hard to see what is selected.

The plan is in [`plan.md`](plan.md), step 1: a verbatim copy of the plan as the customer approved it.

## How they were made

Every picture was drawn by the game's own render probe at 1280 × 720, with the glow on, from the same scenes as the reference images. The work was done in a scratch copy of `main` at `a01a9410`. The code changes for the sketches were never committed.

Those changes:

- **Two fonts.** The heading font is used for titles, menu rows and the display, and Titillium Web for the long texts and the key help.
- **A sketch painter.** It draws the menus, the display and the radar's frame in either look.
- **The radar.** It is drawn round in the cockpit sketch.

The widths of each font's letters were worked out by a small tool. Run on Titillium, the tool gives exactly the table in `TextMetrics`.

**Limits of the sketches:**

- **The meters show made-up values,** so that a part-full meter can be seen. For example, player 1 shows hull 72 and shield 18; in the scene every ship is full.
- **The scenes are the probe's.** A duel's setup, a team match on Fyrklövern and a split duel.
- **Other screens are not sketched.** The pause menu, results, settings, tournament and the editor are not drawn in the new looks.
- **Nothing here was played.**

## 1. The font: `typsnitt.png`

The sheet has seven rows: today's font and six candidates. Each row shows the duel's setup and the display. All six candidates are free under the SIL Open Font License 1.1, so they may ship with the game. The image the customer sent, "Drippy Space", is not among them: the builder found no licence for it, and the image shows no digits and no å, ä, ö.

| | Font | Look | Lacks | Digits of one width |
|---|---|---|---|---|
| 1 | Orbitron | classic space, geometric | `²` and `·` (taken from Titillium) | no; the game sets them equal |
| 2 | Michroma | wide and square, retro | — | almost |
| 3 | Turret Road | thin and sharp, the closest to the customer's image | — | no; the game sets them equal |
| 4 | Oxanium | angular, easy to read | — | yes |
| 5 | Audiowide | rounded, 1980s | — | no; the game sets them equal |
| 6 | Tektur | angular, modern | — | no; the game sets them equal |

**Width.** Michroma is the widest. In the display, its lines run past the block they stand in, so it would need shorter texts or a wider block. The sketches of the two directions below use Orbitron, only so that they can be compared with each other. The font is chosen separately.

## 2. Two directions: `jamfor-*.png`

Each picture shows the same screen three times: today, A and B. Full-size pictures are in `full/`.

**A, vector arcade:**

- panels with two corners cut, thin neon lines;
- the display: four bars of ten segments for hull, shield, energy and fuel, each with its number;
- the radar: a square with a frame, corner marks and a grid.

**B, cockpit:**

- panels with rounded corners;
- the display: two dials, hull outside shield and energy outside fuel, the number in the middle;
- the radar: round, with rings, a scale and a sweep.

Both directions do the same for the menus:

- **A title with a rule under it.** The rows stand in a panel.
- **The selected row is a lit bar.** A row whose value can be changed shows arrows round the value.
- **The duel's setup is split.** The match is in a box on the left. Each player has a card, and a player who is "ingen" takes one line.
- **Starta is a button.**
- **The key help is shown as keys.**

In the display of both:

- the score and the time that all players share stand once, at the top middle;
- a meter under a quarter turns red;
- the bombs are marks;
- mass and acceleration stay, small (FX_R03.05).

## What the customer is asked

1. **Which font:** 1–6, or none of them. Then more candidates are sought.
2. **Which direction:** A, B, or a mix. For example, A's display with B's round radar.

The answers are recorded word for word in a decision note. They replace answer 2 of `docs/adr/0107` ("Keep Titillium Web"). The work then goes on with step 2 of the plan.
