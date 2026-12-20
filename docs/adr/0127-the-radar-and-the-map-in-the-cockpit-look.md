# 0127 The radar and the map in the cockpit look

**Status:** in force. 2026-12-20, wave W9, before its gate. Written in English at the customer's request. It changes no `api`. It builds the radar and map part of the customer's choice in `0123`, after the menus (`0125`) and the display (`0126`).

## Context

On 2026-12-20 the customer said the mini-map is "inte snygg". They chose the cockpit look, sketch B in `docs/waves/W9/utseende-2/`, where the mini-map is a round radar screen with a sweep.

The radar (`clientcore.internal.Radar`, FX_R08.14) was a square: a dark square plate at the bottom middle of the pane with the level fitted into it. The map view (`MapView`, FX_R16.08) was the level fitted into the pane, with a thin outline of the field and nothing to say what its marks mean.

## Decision

### The radar is a round screen

The radar keeps its place and size: the square at the bottom middle, its side 0.22 of the pane's height (`Radar.square`). The shared camera still keeps clear of that square. In it, the radar is now drawn as a round screen, in the overlay as before:

- **The plate** is a filled disc in the ground's colour, filling the square. It fades as before while a ship or a team mode's object is under it.
- **Two faint rings of range**, at a third and two thirds of the radius, and a faint cross through the middle.
- **The sweep** turns clockwise once in four seconds of the match, a bright line with a fading trail of eleven lines behind it. It is in `MINT`, as in the sketch. It is turned by the match's tick, so a picture of the same step is the same picture.
- **The rim** is a circle in `SOLID`, with 36 marks inside it, every third one longer.
- **The level is fitted inside the round screen**, its diagonal across 0.9 of it, so no corner of the field passes the rim. The marks are the same as before:
  - bodies, walls and loose objects;
  - the bases, flags and zones of the team modes;
  - a mother ship's mark;
  - the gates;
  - a mission's goals;
  - the ships;
  - the frame round what the pane shows.

  A square level is drawn smaller than before; a wide one about as wide.

### The map view is framed, with a legend

- **The legend** stands at the pane's bottom, centred. It has:
  - the map's name in capitals in the headings' face;
  - then each mark the map draws, drawn as the map draws it: a body, a wall, a goal and the player's own place, ringed in the player's colour;
  - each mark followed by its word in the body's face.

  Where the pane is too narrow for one row, the items go on as many rows as needed.
- **The field is fitted above the legend.** `MapView.build` takes the room to keep below (`MapLook.below`), and `MapView.field` says where the field stands.
- **A rounded frame in `SOLID`** stands 8 px out from the field.
- **Where it is drawn.** The frame and the legend are in the pane's display (`GamePane.display`, `0126`), joined to the displays' drawing (`HudLook.joined`). The frame is drawn before the displays' grounds and lies under them, as the field does; the legend's marks come after the grounds (addendum 2026-12-20). The scene of the map is unchanged but for where the field stands.
- New texts, in both languages: `map.name`, `map.body`, `map.wall`, `map.goal` and `map.you`.

### Not changed

The arrows at the edge of the pane keep their form, narrow triangles in the colour of what they point at. Whether they need more in the new look is for the customer to say.

## Tests

- **`RadarAndMapLookTest`, new.** Three planted faults each make their test fail:
  - a sweep that does not turn;
  - the level fitted to the square as before;
  - a map without its legend.

  | Test | Shows |
  |---|---|
  | `theRadarIsARoundScreenWithItsRimRingsOfRangeAndASweepThatTurns` (FX_R16.16, FX_R08.14) | the plate, the rim, the two rings, the sweep from the middle to the rim, a quarter turn in a second |
  | `theWholeLevelStandsInsideTheRoundScreen` (FX_R16.16, FX_R08.14) | every corner of the field inside the rim |
  | `theMapIsFramedWithItsNameAndWhatItsMarksMeanUnderIt` (FX_R16.16, FX_R16.08) | the legend's words under the field, and the rounded frame round it |

- **The tests that read the radar's plate** read the filled disc now: `GameViewTest`'s fading radar, and `SharedFramingTest`'s square under the radar.
- **`GameViewTest`'s large planet** takes the first filled disc in `SOLID`, since the rim is a circle in `SOLID` too.
- **`TextWalkTest`** holds the map key for a frame in each match it plays, and so reads the legend.

## Consequences

- Every reference image with a radar or a map changes. They are rendered again, reviewed by `bildgranskare` and committed as `golden`.
- A square level is smaller on the radar than before.
- Whether the radar and the map look good and read at a glance is for the customer to judge (`docs/waves/W9/grindrapport.md`).

## Addendum 2026-12-20: the frame under the displays

The image review's round 5 (`docs/waves/W9/bilder-runda-5.md`, B2) rejected the two map images. The frame was drawn after the displays' grounds, so its top and left lines ran across player 1's display at full strength: through "FART 0", the dials' rings and the mission's text. A line between a panel's ground and its text also goes against FX_R16.20.

Now `MapLook.draw` puts the frame in the place of the grounds, and `GameView` joins the map's drawing before the displays' (`HudLook.joined(MapLook.draw(…), HudLook.draw(…))`). The frame is drawn first and the grounds over it, as the field in the scene lies under them. The legend's marks stay in the place of the lines; they stand at the pane's bottom, under the field.

`RadarAndMapLookTest.theMapsFrameLiesUnderTheDisplaysGroundsSoNoLineOfItCrossesTheirText` holds the order: the frame comes before the first ground among the display's shapes. With the old order the test fails: "the frame, shape 11, drawn before the first ground, shape 0".

