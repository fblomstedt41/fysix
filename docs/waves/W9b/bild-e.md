# W9b part E: image review (bildgranskare)

Commit `1a713498` (detached worktree), docs/adr/0116 "The picture".

How I worked:
- I rendered the probe images myself with `./gradlew :client-gdx:renderProbe --rerun`. All 90 images in `client-gdx/build/render` were written between 00:16:01 and 00:16:47, after the commit, so none was stale.
- I ran `./gradlew :client-gdx:renderTest`.
- I compared every rendered image with `client-gdx/src/test/resources/golden/macos-aarch64/` byte for byte with `cmp`.
- I measured `game-worn.png` per pixel (ffmpeg to raw RGB, numpy). I looked at it at 1:1 and in ×4, ×8 and ×16 crops. The crops are in the scratchpad, not in the repo.
- I read the code behind the picture: `WornMarks` and its use in `SceneBuilder`, `MapView` and `Radar`, the `BrokeOff` case in `GameView`, `WornMarks.standing` in `Particles`, `Dust` and `AutoZoom`, `WallIndex.use`, `RenderProbe.renderWorn`, the probe level `probe/worn.json` and the key bindings in `assets/data/settings.json`.

## Verdict

| Image | Verdict | Reason |
|---|---|---|
| `game-worn.png` (new) | **approved** | The wall that wears (`nötbar`) has a notch shot into each side at the players' height. Each notch is one piece tall and two pieces deep, and each hole is drawn by its own three sides. A faint dot sits in each of the 104 pieces left, and there is none in the 4 pieces broken off. The rock that does not wear (`klippa`, above it) has the same blue outline and no dots, so the two can be told apart. Red and grey dust lies in and just outside both notches, and none of it is inside the wall left. The radar shows the wall with its notches. The picture is upright and complete, with no black or broken areas, and both HUDs are whole and legible. |

All 53 other reference images are byte-identical to their new renderings. That includes all 8 editor images (`editor.png`, `editor-atmosphere.png`, `editor-campaign.png`, `editor-campaign-long.png`, `editor-mission.png`, `editor-mother.png`, `editor-team.png`, `editor-testplay.png`), as well as `game-map.png`, `game-marks.png` and every game image that uses a shipped level. The shipped levels were rewritten with `toughness: 0`, and the walls on them are drawn exactly as before.

`renderTest`: 80 tests, 1 failed. The failure is `GameRenderTest.aWallThatWearsShowsTheHolesShotIntoItWithItsGrainAndDust`: "no reference image /golden/macos-aarch64/game-worn.png".

**For the golden commit: only `game-worn.png`.** No editor image changed. The new `Seghet` field is shown only when a wall's material is in the panel. No editor probe image selects a wall: `editor.png`, for example, shows the body `lillmånen`.

## What I checked

- **Scale.** The worn wall is 192 e × 144 e and spans x 541–738, y 282–429. That is 1.026 px/e, so a piece of 16 e is about 16.4 px.
- **The outline of what is left.** The wall is drawn by its edges in play, one line per edge (`WornMarks.addEdges`).
  - The top edge (row 282) is a single-pixel line, (51, 153, 225), which is `Palette.SOLID`. Its brightness is 427–429 along its whole length, so the 11 piece boundaries along it leave no seams, gaps or brighter dots.
  - At ×16 the corner is closed, just as the rock's corner is.
  - The rock's edges lie on half pixels and spread over two rows, at (48, 144, 210) and (45, 136, 200). It is the same colour drawn the same way.
- **The holes.**
  - The left notch is at x 541–574, y 347–364, and the right one at x 705–738, the same rows. Each is 33 px deep (two pieces) and 16–17 px tall (one piece).
  - Both are in piece row 4 of 9, counted from the bottom (world y 1296–1312). That is the row of the players' line of fire, y 1300.
  - Each hole is closed by three lines: two along the cut faces and one across the inner end (col 574, and col 705). These are the neighbours' edges that came into play.
- **The grain.** I measured at the centre of each of the 108 pieces.
  - The 104 standing pieces each have a 1-px dot of about (19, 51, 82), with a channel sum of 146–160 against a local background of 24–67. The 4 broken pieces have none.
  - The dot is `SOLID` at strength 0.3, as the ADR says. At 1:1 it reads as a faint, even grid, and it is the only thing that tells the worn wall from the rock.
- **The dust.** I found 84 red pixels (R up to 213, e.g. (111, 38, 33)) and about 29 grey ones (e.g. (42, 45, 65)), all within about 30 px of the two notches. None is anywhere else in the picture, and none is inside the standing wall. That fits sparks that bounce off the pieces left and do not pass through them (`Particles` uses `WornMarks.standing`).
  - The sparks are in their red and grey phase. The image is 8 frames (0.13 s) after the fire stops, so the white and wall-coloured phases do not show. `GameViewTest` covers the colour turning to the wall's.
- **Radar.** The radar (bottom centre, 0.04 px/e) draws the worn wall at strength 0.8, the same as the rock. At ×4 both of its sides are broken where the notches are. At this scale a piece is 0.64 px, so the holes show as a break in a line, not as a shape.
- **The rest of the picture.**
  - Both ships are drawn as arrows pointing toward the wall. Player 1's is green on the left and player 2's yellow on the right, matching the HUD names.
  - Four shots (two green, two yellow) are in flight toward the notches.
  - All six HUD lines are whole and inside the picture for both players.
  - The rock above has no grain and no change.
- **The code.**
  - `SceneBuilder` skips a worn wall's polygon and draws it through `WornMarks.add`.
  - `MapView` and `Radar` do the same through `WornMarks.addEdges`.
  - `GameView` turns `BrokeOff` into a spark burst scaled by `size / explosionFlashRadius`, with no flash and no smoke, and with `Palette.SOLID` as the hot colour.
  - The grain is left out when a piece is narrower than 5 × scale px (`WornMarks.java:125`).

## Findings

1. **Notering: the golden commit needs only `game-worn.png`.** The editor images did not change, because none of them shows a wall's material panel. As a result, the new `Seghet` / `Toughness` field (with its help text) appears in no reference image. `WornWallEditorTest` covers it at the model level only.
2. **Notering: the probe fires guns only, no bombs.** `RenderProbe.renderWorn` holds only FIRE (`.` and `L-Shift`, `assets/data/settings.json` lines 11 and 30). Both HUDs still read `Bomber 4`. So the image shows wear by shots, one piece row deep, and not the crater a blast wears (ADR "A blast ... wears a crater into it"). Wear by a blast, a beam or a crash is shown by tests (`WornWallTest`) and in the lab, but in no picture.
3. **Notering: a worn wall's sparks are blue-hot even when the wall is red.** `GameView` gives the `BrokeOff` burst `Palette.SOLID` always. `WornMarks.addEdges` draws a wall with `damage > 1` in `Palette.RED`. The ADR says the sparks are "hot in the wall's colour", so a red wall that wears would throw out blue-hot sparks. This is from the code; no image shows a red wall that wears.
4. **Notering: on the map and the radar, a red wall that wears is red, but a red rock is blue.** `MapView` and `Radar` draw every wall that does not wear in `SOLID`. But they call `WornMarks.addEdges`, which colours by damage. So on the map and radar, a hurting wall that wears looks different from a hurting wall that does not. This is from the code; not seen in any image.
5. **Notering: at far zoom, a wall that wears looks like rock until it is holed.** The grain is the only mark, and it is dropped when a piece is under 5 px on the screen (`WornMarks.java:125`). That happens at about 0.31 px/e on a 720-px screen, which is near the zoom of `game-wormhole.png`. The ADR and `WornMarksTest` ("far out, no grain") intend this. Whether a player can still find the walls worth shooting is for the human check.
6. **Notering: the grain is faint.** At 1:1 the dots are 1 px at about a third of the edge's brightness. They are visible on a dark screen, but easily lost near the background grid lines or on a level with nebula decor. This matches the ADR's "faint dot, strength 0.3".
7. **Notering: the map (`N`) with a worn wall is in no image.** `MapView`'s new path is read but not seen. `game-map.png` uses a level without walls that wear and is unchanged.
8. **Notering (code, not measured): each frame compares the standing walls in full.** `WornMarks.standing` builds a new list every call. `WallIndex.use` then compares it with `equals` against the last list, piece by piece, in both `Particles.update` and `Dust`. It does not rebuild the index, but on a level near the 16 384-piece limit this is a deep comparison every frame. ADR 0116 lists frame time under "Not checked". This is not a picture fault.
9. **Notering: the brief had the walls the other way round.** The brief described `nötbar` as above `klippa`. With y up, `klippa` (y 1472–1568) is above `nötbar` (y 1232–1376), which matches both the image and the ADR. This is only noted so that nobody "fixes" the image.

No Hinder (blocker) and no Brist (defect).

## What I cannot judge from a still

- Whether a piece breaking off reads as a piece breaking off in motion: the burst, the hole opening in the same frame, the dust bouncing in the notch. Also whether the sparks' white, then blue, then red phases read at play speed.
- Whether the grain makes a wall that wears recognisable while flying and zooming, and whether players see that they can shoot through it.
- How a blast crater looks, and how a wall worn ragged by many pieces looks (many short edges, a sparse grain).
- How the worn wall's line looks while the camera moves. Its edges are drawn as separate lines, and each joint is closed in this still.

These belong in the W9b human check.
