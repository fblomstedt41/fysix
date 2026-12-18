# W9b part G: image review (bildgranskare)

Commit `6c68f73a` (detached worktree; part G is `bf71098e`), docs/adr/0118 "The ship editor".

How I worked:
- I rendered the probe images myself with `./gradlew :client-gdx:renderProbe --rerun`. The build succeeded. All images in `client-gdx/build/render` were written between 04:00:39 and 04:01:17, after the commit, so none was stale.
- I compared my eleven editor renders byte for byte (`cmp`) with the builder's copies in `scratchpad/g-render/`. All eleven are identical. That gives two separate runs with the same pictures, `editor-ship.png` included.
- I compared every rendered image with `client-gdx/src/test/resources/golden/macos-aarch64/` byte for byte. All 55 references have a rendering.
- I measured the seven changed images per pixel against their references (ffmpeg to raw RGB, numpy). I found the bands of differing pixels and looked at old and new crops side by side.
- I measured `editor-ship.png` per pixel along the centre row and column, and by colour. I looked at it at 1:1 and in ×2 and ×3 crops of the canvas, the panel and the overview map. The crops are in the scratchpad, not in the repo.
- I compared it with `editor.png` and `editor-campaign.png`.
- I read the code behind the picture:
  - `ShipTool.draw` (the canvas) and its constants;
  - `RenderProbe.renderShipEditor` and its list entry;
  - the new test in `GameRenderTest` and the new page in `EditorLayoutRenderTest`;
  - `EditorScreen.cut` and `PropertyPanel.cut`, which write `layout.txt`;
  - `EditorCanvas.overview`;
  - the bomber's class `assets/data/ships/bomber.json`;
  - the `editor.ship*`, `tool.ship` and `editor.help` texts in `sv.json`.
- I ran `./gradlew :client-gdx:renderTest --rerun`.

## Verdict

| Image | Verdict | Reason |
|---|---|---|
| `editor-ship.png` (new) | **approved** | The ship tool is in hand, and the toolbar shows "[Skepp]" marked as chosen. The canvas shows the bomber's outline large and centred, with its nose pulled out to x = 11. The picture has the white-grey radius circle, the dim yellow reach circle at 1.5 × the radius, the centre cross and the nose arrow along +x past the reach. It has eight corner marks: the nose in yellow, the rest in mint, none in red. The panel shows the page "Skepp: mitt-skepp". It has "Fil", "Börja från: bombare", "Namn", the eleven values with their units, and "Hörn 1: x = 11". The title reads "Editor: skeppet mitt-skepp, inte sparat (ändrat)". The picture is upright and complete, with no black or broken areas, and all text is whole and legible. |
| `editor.png` | **approved** | It differs only by the new "Skepp" button at the end of the third toolbar row and by ", skepp" in the second help line. |
| `editor-mission.png` | **approved** | The same two changes, and nothing else. |
| `editor-campaign.png` | **approved** | The same two changes, and nothing else. |
| `editor-campaign-long.png` | **approved** | The same two changes, and nothing else. |
| `editor-team.png` | **approved** | The same two changes, and nothing else. |
| `editor-mother.png` | **approved** | The same two changes, and nothing else. |
| `editor-atmosphere.png` | **approved** | The same two changes, and nothing else. |

All 48 other reference images are byte-identical to their new renderings. `editor-testplay.png` is among them, because the test play's screen has no toolbar or help line.

`renderTest`: 82 tests, 8 failed, all in `GameRenderTest`:
- the seven changed editor images, each with "differs from its reference image" and 4,603 differing pixels (under the test's own threshold);
- `theEditorsShipToolShowsTheShipLargeWithItsRadiusReachCentreAndNoseBesideItsPage`, with "no reference image /golden/macos-aarch64/editor-ship.png".

`EditorLayoutRenderTest` passed.

**For the golden commit: `editor-ship.png` (new) and the seven changed images, all eight from `client-gdx/build/render/` at `6c68f73a`.** No other reference changes.

## What I checked

- **The seven changed images.**
  - Each has 4,782 differing pixels of 921,600 (0.519 %), in exactly two bands. Nothing else in any of them differs.
  - Toolbar band, y 87–111, 1,150 pixels:
    - x 849–894 in `editor`, `editor-team`, `editor-mother` and `editor-atmosphere`;
    - x 858–903 in `editor-mission`, and x 860–905 in both campaign images.
    - That is the new "Skepp" button after "Provspela här". It sits 9–11 px further right in the mission and campaign images, because there the chosen tool's name is in brackets ("[Uppdrag]", "[Kampanj]") and widens the row. The panel starts at y 113, below the row, so the button covers nothing.
  - Help band, y 679–692, 3,632 pixels, x 763–1259. That is the second help line from ", skepp" onwards: the word is inserted after "1 kampanj", and the rest of the line moves right.
    - The line now ends with "N fästning" at x 1259 of 1280.
    - The first and third help lines are unchanged, so the help still wraps at the same places.
  - Old and new crops side by side show nothing else.
- **`layout.txt`.** Every page reads "nothing cut" in both 1280 × 720 and 1024 × 640, the new "Skepp: mitt-skepp" included. The check covers:
  - every toolbar button, the title, the status line and the help, against the window's edge (`EditorScreen.cut`);
  - every row's widget, label and unit, against the panel's edge (`PropertyPanel.cut`).

  So the longer toolbar and help line fit in the smallest window too.
- **The ship's geometry.** The canvas centre is at (436, 369.5).
  - The reach circle spans x 230–643 and y 163–576, a radius of 206.5 px. The radius circle spans y 232–507, a radius of 137.5 px. The ratio is 1.502, so the reach circle is at 1.5 × the radius.
  - That makes 17.2 px per e, with the reach of 12 e at 0.8 of half the canvas height, as `REACH_SHARE` says.
  - The yellow nose mark's centre is at x 625.7, i.e. 11.0 e ahead of the centre. The probe's `shape.0.x = 11` landed.
  - The tail corner (−5, 0) is at x 349 (−5.1 e).
  - Corner (3, 3) is drawn above the centre. So +y is up, to the nose's left, as the panel's help for y says ("åt vänster … tvärs nosen") and as `docs/adr/0004` has it.
  - The nose arrow runs along y 369–370 from the centre to its head at x 664, 21.5 px past the reach circle (`NOSE` × the canvas's scale).
  - The cross's arms are about ±7 px.
  - All eight corners are inside the reach (11 < 12), so no red mark is expected, and the colour count finds no red pixel. A corner beyond the reach being red is shown by `EditorShipTest` (`Palette.RED`, line 315), not by this picture.
- **Colours.**
  - The nose mark is (255, 219, 64), yellow.
  - The other marks are (89, 242, 166), mint. The outline is the same mint, antialiased to (42, 108, 81)–(77, 208, 144) on its slanted sides.
  - The radius circle is (131–139, 133–141, 146–154).
  - The reach circle is (102, 87, 34), yellow at 0.45 on the background (5, 4, 15). It is dim but clearly visible at 1:1.
- **The page and the toolbar.**
  - The toolbar is the editor's usual three rows. "Ångra" is on, because the nose change is one step. "Spara", "Gör om", "Kopiera" and "Ta bort" are greyed out.
  - The values are those of `bomber.json`, with units: Radie 8 e, Massa 18, Motorkraft 2920, Svängfart 220, Skrov 165, Sköld 70, Sköldens väntan 3, Sköldens laddning 10, Energi 120, Energins laddning 20, Bränsle 140 (no unit), Bränslets massa 0.01.
  - The panel's scroll bar shows that the page goes on below "Hörn 1: x".
- **Consistency with the other editor images.**
  - The layout matches the other images: toolbar, canvas, overview map in the lower left, panel with the level's file chooser on top, help at the bottom.
  - The overview map is the same as in `editor-campaign.png`: the editor's new level, with its four starts as mint dots, in a grey frame. As with the campaign tool, the canvas shows the tool's own picture, not the level.
- **Determinism.** The builder's run and mine gave the same file byte for byte.

## Findings

1. **Notering: no corner beyond the reach is in the reference.** The picture shows the nose pulled out, but still inside the reach (11 of 12 e), so the red mark for a corner beyond it never appears. `EditorShipTest` checks the red disc in the draw list, so this is covered, though not as a picture. Pulling the nose to 13 would show the red state, if the customer wants that in a picture.
2. **Notering: the corner rows are mostly below the fold.** At 1280 × 720 the page shows only "Hörn 1: x" at its bottom. The other corners' rows, and the buttons "Lägg till hörn efter", "Ta bort", "Spara skeppet" and "Nytt skepp", are below, and need scrolling. The reference does not show them. `layout.txt` says they fit the panel's width. Whether the long page is comfortable to work in is for the human check.
3. **Notering: the level's file controls stay above the ship's page.** The top of the panel still shows "levels/tvillingarna.json", "Öppna" and "Spara som egen". These act on levels, not on the ship. The same is true for the campaign tool. A player may read "Spara som egen" as saving the ship, which is saved by "Spara skeppet" lower on the page. The file chooser shows the first level in the list, although the level in hand is the new one (overview map). This was already so before part G.
4. **Notering: the overview map shows the level while the canvas shows the ship.** In the lower left, the map shows the new level's four starts, unrelated to the ship on the canvas. It does not cover the ship (the reach circle's nearest point is about 57 px from the map's corner). This matches `editor-campaign.png`.
5. **Notering: the reach circle is faint.** At (102, 87, 34) on a near-black background it is visible but the weakest line on the canvas. It is the boundary the format enforces (`ShipDef.MOST_REACH`). Whether it is easy enough to see when moving a corner towards it is for the human check.
6. **Notering: units sit flush against the scroll bar.** "massenheter" (the units of Massa and Bränslets massa) ends at x 1256, and the scroll bar starts at x 1257. The last letter is whole, and `layout.txt` reports nothing cut. Other editor references (for example "grader" in `editor.png`) end the same way.
7. **Notering: the golden commit needs eight images.** These are `editor-ship.png` and the seven changed editor images. No other reference changed.

No Hinder (blocker) and no Brist (defect).

## What I cannot judge from a still

- Whether building a ship by typing corner numbers is workable, and whether the canvas follows each change clearly. ADR 0118 question 2 asks whether corners should also be dragged with the mouse.
- Whether the yellow first corner, the faint reach circle and a red corner beyond it read clearly while editing.
- Whether a ship built here flies as its values say when flown with F5, and whether its outline in play matches what the canvas showed.
- How the page reads in English, and whether the scrolling page is comfortable (finding 2).

These belong in the W9b human check.
