# 0129 A picture of the level or the ship in the setup

**Status:** in force. 2026-12-20, wave W9, before its gate. Written in English at the customer's request. It changes no `api`. It builds the last part of the plan's step 3: "a box to the right with a picture of the level or the ship".

## Context

On 2026-12-20 the customer said the menus are not thought through and not pretty: "bara en textlista, för mycket på en skärm". The approved plan answers with, among other things, a box beside the setup with a picture of the level or the ship. The level is drawn with what the map view already has (`MapView`), and the ship with its class's outline.

Since `0125` the setup is shown in panels side by side where the window has room: the match's panel, then a card for each player. The column under the players' cards was empty.

## Decision

### What the picture shows

- **The level chosen** is drawn from its file before the match, as the map view draws it in the match (`SetupPreview.level`):
  - the field's outline, faint;
  - its walls, in `SOLID`, but not the walls round the field (`kant-`), which lie just outside it;
  - its bodies where they start, filled, at least a small disc each;
  - the ring each orbiting body follows, faint;
  - its start points, as small dots.

  The caption is the level's name.
- **While a player's ship row is chosen**, the picture is that player's class instead: its outline from the class's file, its nose up, in the player's colour (`SetupPreview.ship`). The caption is the class's name.
- Away from the ship rows, the picture shows the level again.
- A mission's setup has no picture: its campaign stands beside the rows (`0070`).

### Where it stands

`MenuLook.draw` takes the picture where the logic gives one (`GameFlow.menuDrawing`). In the panels side by side it is a panel of its own, with its caption in the headings' face like a group's name and the shapes fitted into the rest:
- It is as wide as a column. Its box is at most 190 px high at the standard size, and 0.6 of the column's width.
- It stands in the shortest column it fits in, above the floor of the key help. Where no column has room, it is left out.
- The menu shown as one list, in a small window or at a large text size, has no picture.

The menu's rows and their keys are unchanged. The picture follows the choice: it changes when the level or the class changes, and when the choice moves onto or off a ship row.

## Tests

- `SetupPreviewTest` (FX_R16.16, and FX_R16.18 for the menu that still fits):
  - the duel's setup shows a picture named by the level chosen, with its three bodies, and another picture when the level changes;
  - while player 1's ship row is chosen, the picture is named by the class and holds an outline in the player's colour, and with the choice back on the level, the level's picture again;
  - at 1024 × 640 there is no picture, and the menu fits.
- Planted faults: with no picture, the first two fail. With the ship's branch never taken, the second fails.
- `ScreenWalkFitTest` (FX_R16.18) now measures the drawing the game shows (`GameSession.menuDrawing`), with the picture, and not only the menu composed without it. It passes in both languages at every text size.

## Consequences

- The reference images of the setup change: `game-setup`, `game-setup-bomber` and `game-team-setup`.
- Whether the picture helps, and whether the ship should be drawn larger or smaller, is for the customer.
- The editor's and the lab's panels are unchanged.
