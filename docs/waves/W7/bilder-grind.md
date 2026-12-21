# Image review, wave W7, gate: the probe images at commit b99de43

Reviewer: `bildgranskare`. Date: 2026-12-03. Platform: macOS 26.2, Apple M1 (`macos-aarch64`, renderer "Apple M1").

**Setup**

- Commit `b99de43` (tip of `w7`), in the worktree `w7-bild` in the session's scratch folder. I rendered and tested there only.
- Nothing was committed, and no reference image was copied or changed. `git status` in the worktree was empty before this report was written. This report is the only file I wrote there.
- My own crops and a small pixel-compare tool lie outside the worktree, in the scratch folder.

**Verdict: 2 Obstacles, 2 Defects, 16 Notes. Seven images are approved as references; `game-campaign.png` and `editor-campaign.png` are rejected (H1, H2).**

## The images

| Image | Verdict | What it shows | What is wrong | SHA-256 |
|---|---|---|---|---|
| `editor.png` (changed) | **Approve as reference** | The editor on Tvillingarna, gravity field shown, the moon chosen; the tool bar with Dörr, Last, Uppdrag and Kampanj on two rows and a third; the help on three lines | Nothing that holds it back. N4, N5 | `53afbc25493520e7850f5e4b6a4de9900dca2b1929d69d3347a1df2e808688e4` |
| `lab-screen.png` (changed) | **Approve as reference** | The lab's screen; the panel's last line now "(85 till nedanför)" | Nothing | `cf10506f4611470c326ca613349c5c3d79cc8f95a413d937f1cf31c7bc3c68b7` |
| `game-objects.png` (changed) | **Approve as reference** | W6's objects, plus a closed door, an open door and a cargo at rest | The lower half of both doors lies under the radar (N1). N2, N3 | `26177e848e67ed7fd62e7fad0ff90698f3d969c97723b5bc0fd78372bc0de898` |
| `editor-mission.png` (new) | **Approve as first reference** | The mission tool on Övningen: the goal "sväva" in hand, its rows, and its zone `svävrutan` ringed in the canvas | Nothing that holds it back. N6, N7 | `0c369e32ee836dfb82ac6bafba4d5fb05b2f2e2669077f7c7f9cd3aa5f6965eb` |
| `editor-campaign.png` (new) | **Reject** | The campaign tool on Stjärnvägen: missions 1–4 of eleven in view | "Öppnas av" is cut at the panel's edge after two or three of ten boxes; mission names cut (H2) | not approved; for identification: `3671fb67…b94bead5` |
| `game-campaign.png` (new) | **Reject** | The setup in the mode Uppdrag with Övningen's briefing and the campaign's list | The help line is printed through mission 5; mission 7 is cut by the window's bottom; missions 8–11 are outside the window (H1) | not approved; for identification: `080ab42c…df98c0e7` |
| `game-briefing.png` (new) | **Approve as first reference** | "Genomgång: Övningen", the row "Starta uppdraget", the first 39 characters of the briefing, the key help | Nothing. N8 | `d1c6fb0f848cbbb5ef0a3719e17a2cb673b303e0f4c12aa2e250517517688e13` |
| `game-map.png` (new) | **Approve as first reference** | The map of Övningsfältet: the field's frame, both planets, the pad and its floor, the goal ringed, the own ship ringed in green; the display on top | The frame runs through the display's text (N9). N10, N11 | `afff0a32606f08be45adf917eb6db93c0137b5fdba94bf6783c4b9bf9176b90d` |
| `game-tutorial.png` (new) | **Approve as first reference** | Six seconds into Övningen: the first step's text and goal line whole in the display, the ship, the target ringed, the radar with the goal | Nothing that holds it back. N11, N12, N13 | `947508a536675719c7bcc74fb16ada1ab2998ae9ad1ae7bf77ed19a2ccd1d359` |

**How to install.** Copy exactly the seven approved images by name into `client-gdx/src/test/resources/golden/macos-aarch64/` in one commit of type `golden`. Each must have the sum above; an image with another sum needs a new review. Do not copy `game-campaign.png` or `editor-campaign.png`. The four new references have no test: add one for each in the same commit, named after what it shows. After H1 and H2 are fixed, render again: any approved image whose sum has changed comes back for review (H1's fix is in the menu's layout and may move `game-briefing.png`, `game-setup.png` and `game-menu.png`).

**Other probe images without a reference.** Ten, all older than W7 and all checked by tests that compare them with each other or measure them, not with a reference: `distorted.png`, `norings.png`, `lab-dense.png`, `lab-start-dense.png`, `lab-liftoff.png`, `lab-failure.png`, `lab-object-before.png`, `lab-object.png`, `lab-blast.png`, `lab-blast-flat.png`. I propose no reference for them (N16).

## Renders and tests

- `./gradlew :client-gdx:renderProbe --rerun` twice. The log shows the task running. All 34 PNG files came out byte-identical both times.
- `./gradlew :client-gdx:renderTest --rerun --continue` (the task `check` uses; tag `render`): 36 tests, 3 failed, 33 passed. All three failures are the expected ones:

| Test | Image | The test's numbers (tolerance 8) | My count with no tolerance |
|---|---|---|---|
| `FlightLabRenderTest.theLabScreenWithMeasurementsAndPanelMatchesItsReference` | `lab-screen.png` | 144 pixels, largest channel difference 229 | 151 |
| `GameRenderTest.aStarTurretsPickupsContainersAndMinesAreDrawnByWhatTheyAre` | `game-objects.png` | 1,698 pixels, 255 | 4,479 |
| `GameRenderTest.theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties` | `editor.png` | 111,171 pixels, 255 | 122,735 |

- **Unchanged images (step 5).** The other fifteen images that have a reference are byte-identical to it (`cmp`): `chain`, `screen`, `world`, `lab`, `lab-wide`, `lab-start`, `game-menu`, `game-setup`, `game-split`, `game-pause`, `game-shared`, `game-marks`, `game-race`, `game-enemies`, `game-waves`. So no image of an older level or of a W6 screen changed. There is no finding under step 5.

## The three changed images

### `lab-screen.png`: approved

- **What changed.** 151 pixels, all in rows 592–603, columns 33–48: the two digits of "(71 till nedanför)", now "(85 till nedanför)". I looked at both at 5×; the digits are whole.
- **Explained.** `TuningV6ToV7` adds 14 values: four of the tether and `cargo.hull` (`0068`), and `board.charsPerSecond` and eight `feat.*` (`0070`). 71 + 14 = 85, and 24 shown + 85 = 109, the number of values in `assets/data/tuning.json`. `0070` names the 85.

### `game-objects.png`: approved

- **What changed.** Three boxes and one radar dot; every other pixel is the W6 reference's (counted region by region, no tolerance):
  - columns 437–451, rows 545–562: the cargo;
  - columns 565–584, rows 487–619: the open door;
  - columns 695–714, rows 487–623: the closed door;
  - columns 595–596, rows 681–682: a grey dot on the radar, where the cargo is.
- **Explained.** `0068` line 59 names all three; the probe level `objects.json` gained the doors `stängd` and `öppen` and the cargo `last`.
- **Places** (W6's camera: 0.6525 px per e, x 1200 at column 639.5, y 600 at row 620):

| Object (file) | Computed | Seen (5× and 16× crops) |
|---|---|---|
| Door `stängd`, (1300, 600) to (1300, 800), width 20, closed | columns 698–711, rows 490–620 | A bright blue box (71, 157, 255) at columns 698–712, rows 490–620, with pale yellow stripes slanting across it: two above the radar, three more dimmed under it |
| Door `öppen`, (1100, 600) to (1100, 800), open | columns 568–581, rows 490–620 | A faint dark-blue outline (17, 38, 66) at columns 568–582, with no stripes |
| Cargo `last`, (900, 700), radius 8 | (443.7, 554.6) | A sand-coloured crate (242, 187, 105), 9 px wide, with a band across it and a small ring on top; columns 440–448, rows 548–559 |

- **It agrees with the code.** `DoorMarks`: where a door can come is an outline at a quarter strength; the part that is out is a wall with yellow stripes. `CargoMarks`: a crate with a band and a ring. Five stripes at 40 e apart on 200 e is what the code gives.
- **FX_R14.19.** The closed door is told from a fixed wall by its stripes, not by colour alone. The cargo is told from the container's yellow crossed crate by colour (sand against pale yellow) and by the band and ring (N3).
- **What it does not show:** a door moving, a tether, a cargo carried (B1).

### `editor.png`: approved

**What changed, measured by moving the old image over the new:**

| Part | Change |
|---|---|
| Title and command bar, rows 0–51 | None: identical |
| Tool bar | Was one row ending at x 1181. Now a first row from Välj to Kampanj ending at x 1215, with **Dörr** and **Last** after Fiende and **Uppdrag** and **Kampanj** after Grupp, and a second row with Provkropp and Provspela här |
| Side panel | The same pixels, 23 px lower; only the scrollbar's thumb differs. The object list now shows two rows and a sliver of a third, where it showed four and part of a fifth |
| Canvas | 41 px lower in height. The level is drawn at 0.91 of its old size (its frame is 554 px wide, was 610). The gravity arrows stand at other points, since they are sampled on the screen's grid |
| Overview map and status line | The same pixels, 18 px higher |
| Help | Three lines, was two. New keys: D dörr, X last, J uppdrag, 1 kampanj |

**Explained by the notes:**

- Dörr, Last and the keys D and X: `0068`.
- Uppdrag, the key J, the tool bar going on to a new row and the help's three lines: `0071`, lines 105 and 166.
- Kampanj, the key 1, and Provkropp moved to the last row: `0074`, lines 219–220.
- Nothing changed that a note does not name.

**Does it still read?** I looked at both bars and the help at 2×.

- Every label is whole. No button reaches the window's edge.
- The help's lines end at x 1227, 1271 and 173, and its last line's letters end at row 709. All of it is inside the window.
- The panel's rows are whole, as in W6.
- The wrapped tool bar closes W6's N7 (the bar could not wrap).

## The new images

### `editor-mission.png`: approved

- **Title:** "Editor: levels/ovningsfaltet.json, missions/ovningen.json". The tool Uppdrag is marked as chosen.
- **The page,** every row whole and inside the panel: Del "mål: sväva"; the buttons Nytt mål and Ny händelse; Namn "sväva"; Mål "hålla en zon"; Text "Sväva över plattan"; Obligatoriskt and Dolt ticked; Tidsgräns 0 s; Bränslegräns 0; Zon "svävrutan"; Sekunder 4 s; Ta bort; "Klick i banan väljer: Zon". The unit "s" ends at x 1255, just before the scrollbar. The object list shows four rows and part of a fifth.
- **The canvas:** the whole of Övningsfältet: the target, the start point, the zones `ringen` and `stopprutan`, the floor with its pad and the two zones above it, the two planets with the reach of their pull, and the gate. A pale yellow ring is drawn round `svävrutan`, the zone the goal names. It encloses the zone and nothing else.
- **It shows what the probe's comment says:** the goal to hover in hand, and its zone ringed.
- Seen in it: N6 and N7.

### `game-briefing.png`: approved

- The title "Genomgång: Övningen" in the menus' title size; the row "> Starta uppdraget" in yellow; the text "Här lär du dig flyga, ett steg i taget:"; the help "Enter startar uppdraget   Esc tillbaka".
- The text is 39 characters and a space. At `board.charsPerSecond` 40, that is what one second types.
- Every glyph is whole, with å, ä and Ö drawn. Nothing overlaps.
- Seen in it: N8.

### `game-map.png`: approved

- **The scale,** from the frame (columns 35–1243, rows 85–635 for 11,400 × 5,200 e): 0.106 px per e.
- **What is on it,** each where the level has it:
  - the two planets as filled discs at columns 608 and 958;
  - the floor `golvet` with the pad on it, in blue, at columns 380–443;
  - the goal as a pale yellow ring of 7 px round the target, at (78, 360);
  - the own ship as a green square in a green ring of 9 px, at (131, 360).
- **What is off, as `0070` decides:** the radar and the background stars. The display stays.
- **The display over the map:** the frame's top line runs between the display's fourth and fifth rows, and its left line runs down through "Massa", "Broms", "Liv 99", the step's text and the goal line. Every word still reads (N9).
- **Against FX_R16.08** (bodies, orbits, goals, own position): bodies, goal and own position are shown. This level has no body in orbit and no door, so the image shows neither (N10).

### `game-tutorial.png`: approved

- **The display,** whole and inside the image (its longest line ends at x 522 of 1280):
  - Spelare 1 / Skrov 100 Sköld 50 / Energi 100 Bränsle 100 / Fart 0 Kanon (energi) / Massa 13.3 Acceleration 165 / Broms Bomber 4 / Liv 99
  - "> Steg 1 av 6, vrid: styr åt vänster tills nosen pekar på måltavlan, och skjut den."
  - "[ ] Vrid och skjut måltavlan (0/1)"
- **The world** (1.045 px per e, from the zone `ringen` at the right edge): the ship at the centre, nose up, 10 × 13 px; the target's place ringed in pale yellow, radius 42 px, at column 118, where x 400 falls.
- **The radar:** the field's frame, the two planets, the floor, the gate as a grey dot, the own ship as a green square and the goal as a pale yellow square, inside the view's frame.
- **FX_R10.08** asks for the goal on the screen, in the world and on the radar. All three are in the image.
- Seen in it: N11, N12, N13.

### `game-campaign.png`: rejected

- **What reads:** the title "Uppdrag"; the rows Läge "Uppdrag", Uppdrag "Övningen", Regler "Modern", Svårighetsgrad "medel", Spelare 1 "människa"; the dimmed rows of a setup; Starta; the briefing on four lines; "Kampanjen Stjärnvägen"; its description; missions 1–4.
- **What does not:** see H1.

### `editor-campaign.png`: rejected

- **What reads:** the tool Kampanj marked as chosen; "Kampanj: Stjärnvägen"; Fil; Namn; Beskrivning (its first twenty letters); for each of missions 1–4 the name, and the buttons Flytta upp, Flytta ned and Ta bort.
- **What does not:** see H2.

## Findings

### H1 (Obstacle): in the setup, the campaign's list is printed over by the key help and runs out of the window

- **What.** With eleven missions the text under the setup's rows is longer than the window. The lines are 18 px apart from "Kampanjen Stjärnvägen" at rows 569–582. The key help stands at rows 672–685.
  - Mission 4 ("Budet") is the last that reads.
  - Mission 5 ("Bogseringen låst: vinn först Budet") and the help ("Upp och ned väljer rad, vänster och höger ändrar   Enter väljer   Esc tillbaka") are printed through each other. Neither reads.
  - Mission 6 reads. Mission 7 is cut through by the window's bottom edge.
  - Missions 8–11 are outside the window.
- **Where.** `game-campaign.png`, columns 48–537, rows 664–719. `MenuPainter.paint` (lines 56–57) draws all of `menu.lines()` downward from the rows and the help at a fixed place, with no limit and no scrolling. `GameFlow.campaignLines` (lines 811–836) always lists every mission.
- **Why it matters.**
  - FX_R13.06 says the campaign shows the stars, and FX_R10.11 that missions are ordered in a campaign. Both are `klar`. On the screen a player sees neither the stars nor the state of missions 8–11, whichever mission is chosen.
  - The image is there to show the setup with the shipped campaign, and it shows that it does not fit.
  - A longer briefing pushes the list further down.
- **Not seen:** the same list at a larger text size (FX_R16.15), where it starts lower still.
- **What would close it.** The list must fit or scroll with the chosen mission, and never share rows with the help. Then render again.

### H2 (Obstacle): in the campaign tool, "Öppnas av" is cut at the panel's edge and most of its boxes cannot be reached

- **What.** Each mission's row "Öppnas av" holds one box for each other mission of the campaign, all on one line: ten boxes for Stjärnvägen. The panel is 400 px wide and shows two or three.
  - Mission 1: "2: Slungan", "3: Snålskjuts", a box and the "4" cut in half at x 1257.
  - Mission 4: "1: Övningen", "2: Slungan", then the ticked box of "3:" with its name cut off.
  - From mission 5 on, the box that is ticked (the mission before it) is outside the panel. What opens the mission cannot be read.
  - The mission's name with its file is cut too: "Övningen (missions/ovningen.json" and "Snålskjuts (missions/snalskjuts.jso".
- **Where.** `editor-campaign.png`, columns 1035–1257, rows 269–283, 356–371, 467–482 and 578–593. `PropertyPanel` puts every box of a `CHOICES` row in one line (lines 95–98 and 141–150).
- **Read in code, not tried by hand:** both scroll panes have sideways scrolling turned off (`PropertyPanel` line 55, `EditorScreen` line 187), and the panel's width is fixed (`PANEL_WIDTH` 400). So the boxes beyond the edge can be neither seen nor clicked in a window of any width.
- **Why it matters.**
  - FX_R11.19 (order, unlocking and texts put together in the editor) is `klar`. Its tests go through `EditorSession`, not the window. In the window, the unlocking of the shipped campaign can be set for the first two or three missions only.
  - `0074` line 82 says the page fits "for the shipped campaign of two missions". It now has eleven, and `0076` says the probe images were not made again.
- **What would close it.** The boxes on as many lines as the panel's width needs, or a list. Then render again.

### B1 (Defect): no image shows a tether or a moving door

- **What.** `game-objects.png` shows a closed door, an open door and a cargo at rest. No probe image shows:
  - a door on its way, with the yellow chevron at its end (`DoorMarks` from line 70);
  - a tether: slack and sagging in faint grey, or taut in white, yellow from half its breaking pull, red near the break (`CargoMarks.addTether`);
  - a cargo carried under a ship;
  - a door or a cargo placed in the editor's canvas, or a door on the map.
- **Why it matters.** FX_R04.24 (the tether), FX_R07.03.06 (the door) and FX_R07.03.12 (the cargo) are `klar`. How a tether and a moving door look rests on tests of the shapes handed to the painter (`CargoDrawingTest`, `DoorDrawingTest`), and on no picture anyone has looked at. The tether's three colours are players 3, 2 and 4's colours.
- **What would close it.** A probe image of its own, as `game-enemies.png` was for the enemies, so that the approved `game-objects.png` stays as it is: a door half out and moving, and a ship with a cargo on a taut tether and another on a slack one, all clear of the radar (N1).

### B2 (Defect): the test play's panel, the summary and the stars earned are in no image

- **What.** No probe image shows:
  - the test play's panel (`TestPanel`, FX_R11.21 and FX_R11.16): a block in the display's upper right corner that lists every goal, the counters, the flags, the timers and the latest eight events;
  - the results of a mission with its summary typed out and the line of stars;
  - a star earned (`*`): the only stars in any image are the three dots after "1. Övningen";
  - the aerobatics line ("Slunga! +100").
- **Why it matters.** I was asked whether these have W6's problems: text cut at an edge, rows over each other, things outside the window. I cannot say; I have not seen them. H1 and H2 show that the two lists that grow with the shipped data did not fit. The test play's panel grows with a mission's goals, counters and events in the same way, and the tutorial has six steps.
- **What would close it.** A probe image of a test play of Övningen with its panel, and one of a won mission's results.

### Notes

**Seen in `game-objects.png`**

- **N1: both doors stand half under the radar.** The doors are at columns 568–582 and 698–712, and the radar's backing covers columns 560–720 from row 552 down. So rows 552–620 of each door, a little over half, are dimmed, and three of the closed door's five stripes are barely seen. The upper halves show what a closed and an open door look like. Move the doors when the probe level is next changed.
- **N2: an open door is very faint.** Its outline is (17, 38, 66) on black. At 1× I could just make it out. A person should judge in play whether one sees where a door will come before it closes.
- **N3: the cargo is small.** The crate is 9 × 12 px at this zoom, beside containers of 11 px. Band and ring against cross tell them apart at 16×; a person should judge at play zoom. On the radar the cargo is a grey dot, as pickups, containers and mines are.

**Seen in the editor's images**

- **N4: each row of tools takes from the canvas and from the object list.** In `editor.png` the canvas is 41 px lower than in W6, and the object list shows two rows. The problem list, the readings and the time slider are below the fold, as in W6. The W9 proposal lists the panel as its to solve.
- **N5: the help is three lines and wraps between a key and its action:** "J" ends the first line and "uppdrag" begins the second (W6's N6, at a new place).
- **N6: the file box names another file than the one open.** In `editor-mission.png` and `editor-campaign.png` the box at the top of the panel reads "levels/tvillingarna.json". The title is right in the mission image. In the campaign image the title reads "Editor: ny bana" and the canvas shows an empty new level, while the campaign is named only in the panel's heading and the status line. `0074` line 82 names the box. In the probe it comes of opening through the session and not the box; a person should see what the box shows after a real click.
- **N7: in `editor-mission.png` the overview map has one yellow line across it** (row 518, columns 6–205). It is the top edge of the frame of what the canvas shows, which here is larger than the map. The other three edges fall outside it. It reads as a stray line, not as a frame.

**Seen in the game's images**

- **N8: the board has no look of its own.** `game-briefing.png` is a menu screen with text under one row. Whether it reads as a message board is for a person, and the look is W9's. The image has only the first line; the whole text wrapped, as the setup shows it on four lines, is not in it. I cannot hear the typing sound.
- **N9: the map's frame runs through the display.** In `game-map.png` the frame's left line (column 35) crosses five rows of the display's text, and its top line (row 85) runs between two rows. On a level with something in its upper left corner, the display would lie over it.
- **N10: on the map the planets are the brightest things, and near the goal ring's colour.** The planets are filled discs at (255, 227, 128) after the glow; the goal's ring is (255, 245, 168). They differ by shape: filled against hollow. In play a planet is a dim disc (56, 43, 32) with a sand edge. The own ship's mark shows no heading. The target, the zones and the gate are not drawn, as `0070` decides. A person should judge whether the map reads at a glance. No image shows an orbit or a door on the map.
- **N11: a goal is marked in player 2's colour.** The ring in the world, the ring on the map and the square on the radar are pale yellow (FLAME). On the radar the goal is a square of 5 px beside the own ship's of 4 px, which is how a second player looks there. In a mission for one player nothing else is yellow. The W9 proposal lists shared things in a player's colour as its to solve.
- **N12: in `game-tutorial.png` the target cannot be told from its ring.** The goal's ring is 40 e, and the target's radius is 40 e. I see one pale yellow circle and no outline of the target apart from it. The first step says to shoot the target; a person should judge whether one sees that there is a thing there to hit.
- **N13: background stars show through the display's text** (W6's N8, unchanged): "styr·åt" and a dot under "måltavlan" in `game-tutorial.png`.
- **N14: the stars not yet earned are three small dots** after "1. Övningen" in `game-campaign.png`. They read at 3×; at 1× they are faint. No image shows an earned star (B2).
- **N15: the tutorial's text fits here with room to spare.** The step's line is 83 characters and ends at x 522. `0073` says no text is over 125 characters; by this image's width per character that is about 770 px, inside a pane of 1,280. I did not see the longest text. The display does not wrap, so a narrower pane would cut it.

**About the probe**

- **N16: the ten older images without a reference were not compared with W6's.** There is no earlier render of them in the worktree. Their tests pass. I looked at each at reduced size: none is black, broken or upside down.
- **For the `golden` commit:** `RenderProbe`'s class comment still says of `game-objects.png` "W5's and W6's objects" (it now has W7's doors and cargo), and says "no reference image yet" of the four images approved here.

## What a person must check in play

I cannot judge motion, sound or feel. A person should see:

1. **The setup in the mode Uppdrag,** with each of the eleven missions chosen in turn: is the campaign's list readable to its end? (H1)
2. **The campaign tool** on Stjärnvägen: can one set what opens mission 5 and later? (H2)
3. **A door opening and closing** in a mission: is the chevron seen, and does one see where an open door will come? (B1, N2)
4. **A cargo on the tether** (Budet, Bogseringen): the slack line, the taut line, and its change to yellow and red before it breaks. (B1)
5. **A test play of a mission in the editor:** does the panel fit, and does it lie clear of the display? (B2)
6. **A mission won:** the summary typed out, the stars, and the stars in the campaign's list afterwards. (B2, N14)
7. **The briefing:** the whole text typed out, its wrapping, the typing sound, and whether 40 characters a second reads well. (N8)
8. **The map,** held in flight, also on a level with a moon and one with doors: found at a glance? (N9, N10)
9. **The tutorial's first step:** does one see the target as a thing to shoot? (N12)
10. **The editor's file box** after opening a mission and a campaign by hand. (N6)

## What I checked, and what I did not

**Looked at with my own eyes** (at 1×, and in crops of 2× to 16×):

- `editor.png` and its reference, whole and in crops of the tool bar, the help, the canvas, the panel and a corner of the level's frame.
- `game-objects.png` and its reference, whole; the doors, the cargo and the radar in crops.
- `lab-screen.png`: the changed line, old above new.
- `editor-mission.png`: whole; the canvas, the ringed zone, the panel and the overview map in crops.
- `editor-campaign.png`: whole; the panel and its right edge in crops.
- `game-campaign.png`: whole; its lower part in a crop.
- `game-briefing.png`: whole; its top in a crop, beside the top of the approved `game-setup.png`.
- `game-map.png`: whole; the display, the two marks, the pad and the planets in crops.
- `game-tutorial.png`: whole; the display, the radar, the ship and the target in crops.
- The ten older images without a reference, on contact sheets at reduced size.

**Compared by numbers only:**

- The fifteen unchanged images against their references, byte by byte. I did not open them.
- The two renders against each other, by SHA-256.
- The changed regions of the three changed images, by pixel count and bounding box, and the moved parts of `editor.png`, by laying the old over the new.
- Colours, as pixel values.

**Read:** `RenderProbe.java`; `DoorMarks`, `CargoMarks`, `MapView`, `MissionMarks` (its head), `MenuPainter`, `PropertyPanel`, `EditorScreen` (layout), `EditorCanvas.overview`, `GameFlow.campaignLines`; the level `ovningsfaltet.json`, the campaign `stjarnvagen.json`, the probe level `objects.json` and the tuning file, each with its change since `597f54f`; the notes `0068`, `0070`, `0071` and `0074` where they speak of images and of what each tool shows; W6's `bilder-grind.md` whole and the heads of its rounds 2 and 3; the W9 visual proposal.

**Not checked:** motion, sound, other platforms, windows of other sizes, other text sizes, and anything that needs a hand on the window. H2's "cannot be clicked" is read from the code.
