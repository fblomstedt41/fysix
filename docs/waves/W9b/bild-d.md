# W9b part D: image review (bildgranskare)

Commit `41be91c1` (detached worktree), docs/adr/0115 "The picture". I rendered the probe images myself with `./gradlew :client-gdx:renderProbe --rerun`, then ran `./gradlew :client-gdx:renderTest`. I compared every rendered image with `client-gdx/src/test/resources/golden/macos-aarch64/` byte for byte with `cmp`. I measured the images that differ per pixel (ffmpeg to raw RGB, numpy). I looked at the new image at 1:1 and in ×8 crops. The crops are in the scratchpad, not in the repo. I read the code behind the picture: `LevelMarks.addFixed` (the three rings), `GameView` (the `WentThrough` flash), `RenderProbe.renderWormhole` and the probe level `probe/wormholes.json`.

## Verdict

| Image | Verdict | Reason |
|---|---|---|
| `game-wormhole.png` (new) | **approved** | Both mouths show as three concentric white rings that get fainter inward. A flash shows at both mouths, at the point where player 1 went in (the bottom edge of the first mouth) and where it came out (the top edge of the pair). Player 1 is drawn just above the pair, moving up. The picture is upright and complete, and the HUD text is whole and legible. |
| `editor.png` (changed) | **approved** | The only change is the intended one: a new toolbar button `Maskhål` after `Dekor fram för`, and `. maskhål` in the key help, which shifts the rest of the help line. |
| `editor-atmosphere.png` (changed) | **approved** | Same change as `editor.png`, and nothing else. |
| `editor-campaign.png` (changed) | **approved** | Same change. `[Kampanj]` is still the marked tool, now one place to the right. |
| `editor-campaign-long.png` (changed) | **approved** | Same change as `editor-campaign.png`. |
| `editor-mission.png` (changed) | **approved** | Same change. `[Uppdrag]` is still the marked tool. |
| `editor-mother.png` (changed) | **approved** | Same change as `editor.png`. |
| `editor-team.png` (changed) | **approved** | Same change as `editor.png`. |

Every other reference image is byte-identical to its new rendering. That covers all 44 other images under `golden/macos-aarch64/`, including `game-marks.png`, `game-shared.png`, `game-objects.png` and `editor-testplay.png`. As expected, the wormhole marks change nothing on levels that have no wormholes.

**Important for the golden commit:** it is not true that "nothing else changed". `renderTest` fails 8 tests, not 1. Seven are the editor images above, each differing in about 16,000 pixels (max channel difference 240). The editor got a new tool in this commit, so its toolbar and key help changed. All eight images (`game-wormhole.png` plus the seven editor images) need to go into the `golden` commit, or `renderTest` will stay red.

## What I checked

- **Where the editor images changed.** In all seven, the changed pixels are confined to two bands, and not one pixel differs outside them:
  - y 87–111, x 359–845 (856 for campaign and mission): toolbar row 3, from the inserted `Maskhål` button to the end of the row.
  - y 677–711, x 6–1257: the key help, the second and third lines.

  I looked at old and new crops of the toolbar and the help. The buttons after `Dekor fram för` have moved one place to the right. The marked tool (`[Kampanj]`, `[Uppdrag]`) is still the right one. The help still fits on three lines, inside the picture. Row 3 now ends at x 845–856. The panel's first field starts below it, at y 113, so nothing overlaps.
- **The rings (`game-wormhole.png`).** Measured through the centre of the entry mouth at (538, 279), which has a radius of 40 e, at about 0.32 px/e:
  - Outer ring: about 13 px out, peak 140–170 on a background of 30–45.
  - Middle ring: about 8.5 px out, peak about 110.
  - Inner ring: about 4.5 px out, peak 62–68.

  Above the background, that gives 1 : 0.6 : 0.27, against the code's 0.7 : 0.4 : 0.2 (1 : 0.57 : 0.29). The pair at (925, 447) has a radius of 30 e (outer ring about 10 px). It shows the same three rings, at 192–203, 121–139 and 109–112 on a background raised to about 73 by the ship's glow. The colour is a cool white, (138, 141, 156) on the ring, which is `Palette.WHITE` 0xEBF0FF faded. It is not a player colour (green, yellow, pink, purple) and not the warning red. `ColourVision` passes `WHITE` through unchanged.
- **The flash.** At the entry mouth there is a warm white disc, (255, 247, 204) at its peak, about 10 px across, centred on the bottom edge of the outer ring at y 288–297. That is where player 1, flying up from below, went in. A red exhaust trail is left below it, which helps to read "it went in here". At the pair there is a smaller visible disc, (255, 228–238, 121–150), at y 435–441, on the pair's top edge, where the ship came out. Player 2 is the comparison: it flies the same way with no passage, and has no such disc. So both discs are the passage's flashes.
- **Draw order (FX_R14.17).** Player 1's hull and location ring are drawn over the flash and over the pair's top ring: the green ring passes over the flash at rows 441–442.
- **Heading and zoom (FX_R08.10).** The camera holds both players about 1,200 e apart, which is close to the level's `maxView`. This is about the farthest zoom the level allows, so it is the worst case for reading the rings. Both ships are far-zoomed (location ring plus arrow), and both arrows point up and read clearly.
- **Telling it apart from other marks.** I compared it with `game-marks.png`:
  - A gravity point is one ring in `SOLID` blue (red if negative) with a large faint reach ring.
  - A pickup is a white diamond.
  - Zones are squares.

  A mouth is three concentric white rings with no reach ring, so it differs from each of them in form, and from the gravity point in colour too.
- **General.** The picture is upright and complete, with no black or broken areas. All seven HUD lines are whole for both players and inside the picture.

## Findings

1. **Notering: the golden commit must include the seven editor images.** See above. This is the intended effect of the new editor tool (docs/adr/0115 "The editor"), not a regression. But `renderTest` fails on `editor.png`, `editor-atmosphere.png`, `editor-campaign.png`, `editor-campaign-long.png`, `editor-mission.png`, `editor-mother.png` and `editor-team.png` (GameRenderTest), as well as on the missing `game-wormhole.png`. All eight are approved.
2. **Notering: at far zoom, the pair and a ship that has just come out look like a "snowman".** In `game-wormhole.png` the pair's outer ring (about 10 px) is almost the size of a far-zoomed ship's location ring (about 10 px). The two sit stacked just after the passage. They are told apart by colour (white against the player's colour), by the three rings, and by the arrow only the ship has. So it reads in the still image. Whether it reads in motion is for the human check.
3. **Notering: the flash at the exit is half hidden by the ship.** At the pair the flash lies under player 1's hull and ring. It is visible but smaller and less distinct than the entry flash, and its colour is tinted toward yellow (blue channel 121–150 against 190–204 at the entry). That is the right draw order (FX_R14.17), and the flash is plainly there. Note that the flash's size follows the ship's radius × 2.5 (`GameView`, `JUMP_FLASH`), not the mouth's. It is about 10 px across at this zoom, which is smaller than the entry mouth.
4. **Notering (from the code, not seen): a small mouth collapses to a dot.** `LevelMarks.addFixed` clamps only the outer ring, to at least 2 × scale px. The inner rings are then at 2/3 and 1/3 of that. A mouth of, say, 10 e at this zoom (about 3 px) would show its three rings as one blob. The format allows any positive radius. No image shows a small mouth, so this is unconfirmed.
5. **Notering: nothing in the picture shows which mouth leads to which.** The two mouths look the same, and no line or matching mark joins them. With one pair that does not matter. With several pairs, a player cannot tell from the picture where a mouth leads. ADR 0115 "Not checked" names this ("whether a pilot sees where it leads") for the human check.
6. **Notering: the wormholes are not on the minimap.** The minimap in `game-wormhole.png` shows the planet and both players, but no mouths. Neither the ADR nor the requirement asks for that, so this is a question, not a fault.
7. **Notering: the key `.` is hard to see in the help.** In the editor's key help, `. maskhål` starts with a single-pixel dot. It is easy to miss at 1:1 (see the crop of y 650–720 in `editor.png`). The ADR explains why `.` was chosen (every letter and digit is taken).
8. **Notering: no image shows a mouth in the editor.** The editor's drawing of a mouth, and its panel (name, place, radius, pair), appear in no reference image. Only the toolbar button and the help text do. `WormholeEditorTest` covers the panel at the model level.

No Hinder (blocker) and no Brist (defect).

## What I cannot judge from a still

- Whether the passage reads as flying through one hole when the ship vanishes at one mouth and appears at the other. Also whether the two flashes (0.25 s, `explosion.flashLife`) are long and bright enough to draw the eye to the exit, especially when the exit is far off or off screen.
- Whether the three rings read as a "hole" and not as a target or a gravity point, at play speed and with several ships about.
- How it looks when a shot or a loose object goes through (a shot gives no event, so no flash), and when several things pass at once.
- How the rings look while the camera zooms between `minView` and `maxView`.

These belong in the W9b human check.
