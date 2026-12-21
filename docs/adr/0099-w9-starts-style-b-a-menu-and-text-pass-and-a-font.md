# 0099 W9 starts: style B, a menu and text pass, and a font

**Status:** in force. 2026-12-10, wave W9. Written in English at the customer's request. Changes no `api` package and no file format; adds an origin to the requirement file (`Obekräftat`) and five requirements with it.

## Context

W9 in the plan (`docs/genomforandeplan.md`, "W9 Finslipning och paket") is the feel of the game and a game that can be handed over: glow in two steps, light, star dust drawn by gravity, a background grid that bends, the world wave, swirling particles, layered music, a gravity tone, decor layers, accessibility, the ghost of the best lap, looks to unlock, and a package with its own Java. Its automatic proof is the frame time of FX_R19.01 on the reference computer, sound files that pass the check, and a package that starts and reaches the menu in a scripted run. Its human check is "Ljud och känsla. Paketet går på en annan dator. Uppdraget "Flykten" ser ut och känns som tänkt."

The plan's W9 had no art direction and no pass over the menus and texts. On 2026-12-02 the customer asked whether any wave handles graphics, UX and layout; a visual proposal with three directions was prepared (`docs/waves/W9/visual-proposal/proposal.md`, commit `597f54f`): A, today's look tidied; B, made for the glow; C, a calm map with gauges. W7's gate report listed the choice as a question for the customer.

## The customer's answers

Recorded as given (`docs/adr/0009`). The questions were asked in the builder's session on 2026-12-09.

**1. The visual direction.** Question: "Which visual direction should W9 build its glow, light and effects on? The three looks are compared side by side in docs/waves/W9/visual-proposal/compare/ (A = today's look tidied, B = made for the glow, C = a calm map with gauges). All three keep the image reviews' fixes." Answer: "B: made for the glow (Recommended)". The builder had marked B as recommended.

**2. A menu and text pass.** Question: "W9 as planned has no pass over the menus and texts: no requirement covers menu layout, wording, typography or one consistent feel across screens. B's colours reach the menus and HUD, and the main menu gets line art behind it, but nothing more. Should I add a menu and text pass to W9?" Answer: "Yes, add it to W9 (Recommended)". The option chosen read: "Menus, HUD and editor panel drawn in B's style and through the glow. One walk through every screen for layout, wording and consistency in Swedish and English. The language setting, and English names for levels and rule sets. Added as new requirements marked as proposals for you to confirm."

**3. A font.** Written by the customer the same day, not in answer to a question: "JAg vill också att vi använder en lämplig font för text".

## Decisions

**W9 builds on direction B.** Its palette: ground #05040F; everything solid #3399E0; players mint #59F2A6, yellow #FFDB40, rose #F26B99, indigo #7366FF; enemies and warnings #FF4C26; shared things and text #EBF0FF. Eight colours, within FX_R14.19's "högst åtta grundfärger". The sketch is on branch `worktree-agent-a8ba1d63cae26bdc9-B` (`b8cece6`, `8bc87ba`, `d23fdf7`); its glow and grid pictures were sketches, not W9's effects, and W9's part A starts from it and makes it real.

**What the answer does not approve.** The customer chose a direction. Changes that B implies are the builder's reading of B, open to the customer, and each is named where it is built:
- planets and walls share one colour and are told apart by shape;
- the colour names a profile offers become mint, yellow, rose and indigo (FX_R13.09 names no colours, so its text does not change);
- lines 1.6 px wide and drawn smooth.

B's risks go to W9's play test: a planet and a wall told apart by shape only; indigo text dim on the dark ground; a busy grid; glow smearing small player marks at play zoom.

**The menu and text pass is part of W9**, with five new requirements whose origin is the new mark `Obekräftat`, "Förslag som väntar på beställarens besked": FX_R16.16 (menus, HUD, results and the editor's panel in the game's style and through the glow), FX_R16.17 (a bundled free font), FX_R16.18 (every screen gone through in both languages, fitting from 1024 × 640), FX_R16.19 (help lines naming the player's device's buttons; the W8 play test protocol found them naming only keys), FX_R16.20 (text over the world on a backdrop; W8's image review N27, N34). When the customer answers, each takes the mark the answer gives it, or is struck. The pass also builds what is open of FX_R16.06 (the language setting), FX_R16.09 (English names for levels and rule sets) and FX_R16.15 (text size); their waves stay as recorded.

**The font** (FX_R16.17): a font under a free licence such as the SIL Open Font License, with å, ä, ö and `²`, drawn sharp at every text size (FreeType at the sizes used, or a distance-field font), with digits of one width for the HUD. The customer named no font: the builder shows a sample sheet of the candidates in B's style, chooses, and records the choice as the builder's, open to the customer. `TextMetrics` in `client-core` follows the chosen font (`0070`'s addendum); every reference image moves, through the image review and a `golden` commit; the licence ships with the game and is named in the credits (FX_R16.13).

**Flykten** is built in W9. The requirement specification's list of missions gives it as "Hinn ut ur systemet före en jättelik tryckvåg från en exploderande stjärna", with the world wave (FX_R14.20). W7 did not need it (`0076`); W9's human check names it.

**The parts**, each with a decision note of its own:

| Part | What | Requirements |
|---|---|---|
| A | Style B, glow in two steps, light from engines, explosions and stars, smooth lines, a colour-vision setting and fewer flashes | FX_R14.12, FX_R14.19, FX_R16.10 |
| B | The font and the menu and text pass, language setting, text size, credits and a demo behind the main menu | FX_R16.16–16.20, FX_R16.06, FX_R16.09, FX_R16.15, FX_R16.13 |
| C | Star dust, the bending grid, the world wave and Flykten, particles against walls and bodies, waves damped behind walls, light bent near heavy bodies, speed lines, a short slowdown at huge explosions, free objects that turn | FX_R14.08, FX_R14.10, FX_R14.20, FX_R05.07, FX_R14.06, FX_R14.11, FX_R14.15, FX_R14.18, FX_R04.25 |
| D | Sound: the gravity tone, the thump of a passing wave, layered music chosen by the level and changed by missions | FX_R15.04, FX_R15.05, FX_R15.06, FX_R10.04.32 |
| E | Decor in layers in the level and the editor, building blocks in the editor, the ghost of the best lap, looks to unlock, split screens that join | FX_R07.03.18, FX_R07.11, FX_R11.18, FX_R11.13, FX_R09.06, FX_R13.12, FX_R08.17 |
| F | The package with its own Java, building on the three systems, and the frame time on the reference computer | FX_R19.08, FX_R18.26, FX_R19.01 |

A, D and F start together; B, C and E start when A is merged, since they draw in its style and through its glow.

## Consequences

- Nearly every reference image moves twice: once with A's style and glow, once with B's font. Each move goes through the image review and a `golden` commit of its own.
- Sound and music are made in code, as the specification says ("Ljud skapas med kod"); whether they sound good only a person can judge.
- FX_R18.26 asks the game to build and run on Windows and Linux too. This computer is a Mac and the project has no remote build; what can be shown here is a package for macOS and builds that do not depend on the system. That limit is said in part F's note and in the gate report.
- FX_R19.01's frame time needs the real window on the reference computer, awake and alone; it is measured, not asserted, in `quick`.
