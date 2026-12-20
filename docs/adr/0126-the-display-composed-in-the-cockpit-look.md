# 0126 The display composed in the cockpit look

**Status:** in force. 2026-12-20, wave W9, before its gate. Written in English at the customer's request. It changes `clientcore.api`: `GamePane` gets a component, `display`, and `ScreenLayout.Hud` loses `left` and `top` and makes `MARGIN` public. It retires `client-gdx`'s `HudPainter`. It builds the display part of the customer's choice in `0123`, as `0125` built the menus. The radar follows in a note of its own. `0130` changes the display's layout: a narrow panel, a strip of marks under it and one goal box at the top.

## Context

On 2026-12-20 the customer said the heads-up display (HUD) and the mini-map are "inte snygga". They chose the cockpit look, sketch B in `docs/waves/W9/utseende-2/` (`0123`): round dials, the mini-map as a round radar screen.

The display was text. `GameView.hud` wrote a `HudBlock` per player: the name, then lines such as "Skrov 100   Sköld 50", "Energi 100   Bränsle 100", "Fart 0   Kanon (energi)", "Massa 13.5   Acceleration 163" and the equipment with the rounds, then the mode's lines. `client-gdx`'s `HudPainter` placed them in the pane's corners, where `ScreenLayout.Hud` says. `Backdrops.under` laid a panel under each block as the first shapes of the pane's overlay. The shared camera kept the ships clear of the blocks' rectangles (`SharedFrame.covered`).

Many tests read the display's lines: the modes, the missions, the walk over every text, the fit tests.

## Decision

### The logic composes the display, and the painter draws it

- **`GamePane.display`**, an `InterfaceDrawing` (`0125`): the pane's displays as they are to be drawn, in the pane's own pixels. The painter draws its shapes first, then the overlay (the radar and the arrows), then its texts. So the radar and the arrows stand over the displays' grounds, as they stood over the backdrops before.
- **`GamePane.hud` stays**, the `HudBlock`s with their lines. They say what the display says, and the tests that read the lines read them as before.
- **The composer** is `clientcore.internal.HudLook`. `GameView` gives it each block and, for a ship in play, what its dials read (`HudLook.Gauges`): the hull, shield, energy and fuel with the class's most of each, the shield's four parts, the speed, the weapon, the equipment, the second weapon's rounds and magazine, and the line of the mass and acceleration. The class's most comes from its `ShipDef`.
- **`HudPainter` is gone.** `ScreenPainter` draws the display through `OverlayPainter` and `TextPainter.text`, as it draws a menu.
- **`Backdrops.under` is gone, and `ScreenLayout.Hud.left` and `top`.** The composer lays the panels out; only the logic reads `ScreenLayout.Hud` now, for the text's size, how many lines a pane holds and how wide a line may be. Each panel is its own ground. It fades as the radar fades where a ship or a shot is under it (the W9 image review's D1), as the backdrop did.

### The look

Each display is a rounded panel in its corner, framed in the player's colour:

- **A header:** the name in capitals in the headings' face, in the player's colour; the speed at the right; a rule under them.
- **Two dials:**
  - the hull on the outer ring and the shield on the inner;
  - the energy on the outer ring and the fuel on the inner.

  The outer ring is in the player's colour and the inner in `SOLID`, each lit as far as it is full. The outer number is in the middle and the inner number under it. Under each dial stand its two names, the outer's in white over the inner's in `SOLID`. A ring under a quarter runs red. It is still told by its place and its name, not only its colour (FX_R16.10).
- **A shield in directions** (FX_R06.11, `0114`) is four arcs on the inner ring, the front up, the left to the left. Each is lit out from its middle as far as its part is full. The number under the dial is the parts' mean.
- **Beside the dials:**
  - the weapon;
  - the equipment, or a jump's charge;
  - the second weapon's rounds, as a mark for each in the player's colour, hollow when spent; more than ten, or too wide, are told as a number.
- **Under the dials, small:** the mass and the acceleration (FX_R03.05).
- **Under them, as text:** the block's other lines in the body's face at the text's size: lives, goals, the mode's numbers, the mission's lines, the mother ship's lines, the stunts.

A display without dials (a ship destroyed, aboard a mother ship, or a test play's panel) is the header and its lines.

### Sizes

| What | At the standard size |
|---|---|
| A panel with dials | 280 px wide; wider if a line of text needs it |
| A panel without dials | 230 px wide, as before |
| From the pane's edge | 14 px, as before |
| Room inside the panel | 8 px |
| The header | 24 px high |
| The dials' part | 102 px high |
| A dial's radius | 27 px outer; the inner ring 8 px in |

**A crowded pane** has its panels and dials at 0.8 of that size. Its lines of text keep the text's size (FX_R16.15). A pane is crowded when:

- it is lower than 680 px at the standard size, so a window lower than the standard 720 px; or
- it has three displays or more, as in the shared view of three or four, and the panes of four players in a split screen.

In the window of 1024 × 640 at the standard size, a panel of the full size left the shared camera no view with every ship clear of the displays.

**Fitting the lines.** A mission's lines are fitted to the panel's inner room (`HudLook.room`: the layout's room less the panel's inside). Two lines fewer are counted for the frame (`HudLook.FRAME_LINES`). The test play's panel is fitted the same way.

### Where the camera keeps clear

`SharedFrame.covered` takes each display's rectangle from the composer (`HudLook.boxes`), with the radar's square as before.

### Texts

New, in both languages: `hud.gauge.hull`, `hud.gauge.shield`, `hud.gauge.energy`, `hud.gauge.fuel` and `hud.gauge.speed`.

### The shapes the looks share

The rounded frames and grounds, the lines and the arcs are in `clientcore.internal.Strokes`, used by `MenuLook` and `HudLook`.

## Tests

- **`ScreenFit.faults(panes)` measures what is drawn.** A fault is:
  - a panel that passes the pane's edge;
  - a text that passes the pane's edge;
  - two texts of the display over each other.

  Every test that measured the displays through it now measures the composed ones: the missions, the modes and the walk over every screen in both languages and every text size.
- **`TextBackdropTest`.** Each text of a display lies on its panel's ground. The grounds are the display's first list of shapes, all panels, and no ground comes later. The test play's panel too. A text is covered by one panel, or by the strips of a rounded ground together.
- **`SharedFramingTest`** takes the displays' rectangles from their grounds.
- **`GameViewTest`'s faded backdrop** reads the display's grounds.
- **`TextWalkTest`** also reads the drawn display, its names in capitals, back to their keys. On every screen it walks, each line of a display is drawn as it is (the name in capitals) unless the dials say it, and then it is not written out as well. This holds `GameView`'s count of the lines its dials say (five) to the lines `hud` writes: with four or six, the walk fails.
- **`HudLookTest`, new.** Three planted faults: no crowded size, a shield in directions drawn as one whole, and no red under a quarter. Each makes its test fail.

  | Test | Shows |
  |---|---|
  | `aShipInPlayIsReadOffTwoDialsWithTheirNamesAndItsOtherLinesStayText` (FX_R16.16) | the header, the dials, their names, the weapon, the equipment, the bombs as marks, the load, the rest as text, and the dials' lines not written out as well |
  | `aDialUnderAQuarterRunsRedAndIsToldByItsNameNotOnlyItsColour` (FX_R16.16) | red under a quarter |
  | `aShieldInDirectionsIsFourArcsRoundTheDialsMiddleTheFrontUp` (FX_R06.11) | the four parts, a part gone shows no arc |
  | `aShipWithoutDialsShowsItsNameAndItsLines` (FX_R16.16) | a display without dials |
  | `aCrowdedPaneHasSmallerPanelsButItsLinesKeepTheTextSize` (FX_R16.16) | the crowded size |

## Consequences

- Every reference image of a match changes. They are rendered again, reviewed by `bildgranskare` and committed as `golden`.
- The lines shared by every display of the shared view, such as a team score, still stand in each display. They are not yet gathered in one place.
- The radar and the map view are not changed here. They follow in the plan's step 5.
- FX_R16.01 is unchanged: the display still shows all it names. The lines it names are no longer drawn for a ship in play; the dials and the column are. So `GameViewTest.theDrawnDisplayReadsTheShipsHullShieldEnergyFuelSpeedMassAndAcceleration` reads the drawn display of a real duel, after fuel burnt, energy spent and the hull hit. It also covers FX_R03.05's mass and acceleration. `aShieldInDirectionsIsShownInFourPartsAndAPartKnockedOutIsNot` reads the dial's arcs of a shield in directions, four and then three (the requirements auditor's round 4, B1 and N6). Whether it reads well in play, and looks good, is the customer's to judge (`docs/waves/W9/grindrapport.md`).

## Addendum, 2026-12-20: the image review's B1

The image review of this change (`docs/waves/W9/bilder-runda-4.md`) rejected 28 of the 29 changed images, all for one finding, B1. The display's smallest texts stood at 6 to 9 px, where letters and digits ran into each other. "ENERGI" read "ENERG", and at the crowded size a fuel of 180 read "190". The review approved `game-team-results`, which has no display.

What changes:

- **No text of a display is smaller than 0.72 of the text's size** (`HudLook.LEAST`), about 10.8 px at the standard size, at the crowded size too. Texts too wide for their place at that size are made no smaller.
- **The texts beside the dials are in the body's face**, which keeps small letters apart, and as written, not in capitals:
  - the weapon;
  - the equipment;
  - the rounds with their marks;
  - the mass;
  - the acceleration.

  The dials' names and numbers stay in the headings' face, at 0.72 of the text's size or more.
- **The mass and the acceleration stand on lines of their own beside the dials**, not as one line under them. So a crowded panel is no higher than before. The line `hud.load` is said by the dials' part now, as the other five are, and is not written out. New texts, in both languages: `hud.gauge.mass` and `hud.gauge.acceleration`.
- **The dials' part is laid out from its texts' sizes** (`HudLook.Dials`). Its height is whichever is higher: the dials with their two names, or the five lines beside them.
  - At the standard size it is about 93 px.
  - At the crowded size it is about 80 px.
- **In a shield in directions the number under the dial is in white**: the back's arc runs under it.
- **A mission's lines leave three lines for the frame** (`FRAME_LINES`), not two.
- **On the right, a line may be as wide as the layout's room**, 230 px, and a panel without dials is that wide plus its inside. So the test play's panel cuts no more than before. The review's N1 had found an event name cut in it.

`HudLookTest` reads the column's texts as they are now written. `TextWalkTest` counts `hud.load` among the lines the dials say.
