# 0049 A radar and arrows, drawn as interface

**Status:** in force. 2026-12-01. Wave W4. Changes `GamePane` in `clientcore.api` (new in W3, frozen at the W3 gate only for what `0034` lists). Written in English at the customer's request.

## Context

FX_R08.14 asks for a radar that shows bodies, walls, ships and goals outside the picture, and for arrows at the edge of the picture that point to the nearest goal and the nearest enemy. Both are interface: they must not bend with the shockwaves (FX_R14.03) or shake with the camera (`0048`). A pane had a world scene, which is bent, and text lines for the heads-up display, which are not; it had no way to draw shapes that are not bent.

## Decisions

- **`GamePane` gets an `overlay`:** a `DrawList` in the pane's own pixels, drawn in the interface step of the chain, after every world stage and before the text. The window program draws it with a new `OverlayPainter` in `client-gdx`, which sets the pane's pixels as its projection and hands the list to the same `DrawListPainter` the world uses.
- **The radar** (`Radar`, `client-core`) sits at the bottom of each pane, in the middle, 22 % of the pane's height on a side. The level's longer side fills it. It shows the level's edge, the walls, the bodies, the loose objects, the ships in play in their players' colours, and a frame round what the pane shows. It is built from the camera before the shake, so it stays still.
- **An arrow** just inside the edge of the picture points toward the nearest enemy in play of each player the pane is for (the pane's player when split, every person in the shared pane), when that enemy is outside the picture. It is drawn in the enemy's colour, on the line from the middle of the pane toward the enemy.
- **While a menu covers the match**, the panes have no overlay, as they have no heads-up display.

## Consequences

- **Goals are not there yet.** A duel has no goal to point at or to mark; goals come with the missions (W5). FX_R08.14 stays in progress until the radar marks the goals and an arrow points to the nearest.
- **The game's reference images change:** the panes of `game-shared.png` and `game-split.png` now have the radar, and the split panes an arrow. They go to the image reviewer with the other images W4 changes.
- **The radar's size and margins are layout constants in the code,** as the heads-up display's are; they are not tuning values.
- **What a test cannot tell:** whether the radar can be read in play at a glance, and whether it covers something the player needs to see. That is for the playtest.
