# Image review, wave W5, gate: the game's images at commit e854ee2

Reviewer: `bildgranskare`. Date: 2026-12-02. Platform: macOS 26.2, Apple M1 (`macos-aarch64`). Commit `e854ee2`, on `main`. `git status` was empty when I started and when I finished. My earlier W5 rounds are `bilder.md` (at `4cc48b6`) and `bilder-runda-2.md` (at `ae56872`).

**Verdict: 0 Obstacles (*Hinder*), 1 Defect (*Brist*), 17 Notes (*Noteringar*). Both images are approved: the changed `game-menu.png` and the new `editor.png`. B1 is new and is seen in `editor.png`. N14–N18 are new. Of the earlier Notes, N2 is closed, N12 is halved and the rest stand.**

| Image | Verdict | SHA-256 |
|---|---|---|
| `game-menu.png`, with "Profiler" and an enabled "Editor" | **Approved** | `19fee7a84f2595bd1d2cebb66c6de267d826878f598dae7a42d3550a6d19d65e` |
| `editor.png` (new), the editor's window | **Approved** as a reference (B1 is seen in it) | `c7c96dfdb107c383b9af6aab8a78c540da3aefeb77484841e1037d2361a30b89` |

**How to install them.**

- Copy the two images by name in one commit of type `golden`. Each must have exactly the sum above. An image with any other sum needs a new review.
- The sums belong to `e854ee2`. Two renders gave the same 25 sums: one in the repository and one from a `git archive` export of `e854ee2` outside it.
- **Do not copy `game-bastions.png`.** It is still in the repository's render folder (N13).
- **The test for `editor.png`** belongs in the same commit. Name it after what the image shows, for example `theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties`. The Javadoc of `RenderProbe.renderEditor` (line 393) says "with the level given a name and a mode", which the method no longer does. The class Javadoc (lines 76–77) is right.
- **B1's fix will change `editor.png`**, and the new image needs another review. I recommend fixing B1 before the golden commit, so that the image is installed once. Installing it now is also acceptable, because it guards everything else it shows.

**The image test.** In the export, `renderTest --rerun --continue` ran 32 tests, and 1 failed:

- **The failure:** `GameRenderTest.theMainMenuAndTheDuelSetupMatchTheirReferences`, with `game-menu.png` at `differingPixels=1335`, `maxChannelDifference=253`. My own count of pixels above 8 levels against the reference (`324c78ec…`) is also 1,335. Installing the approved image is the intended fix.
- **`game-setup.png` was not compared** in that run, because the test stops at the menu's assertion (`GameRenderTest.java` lines 73–74). Today's render of it is byte-identical to its reference.
- **The other 31 passed.** They include the new comparisons of `game-race.png` and `game-marks.png` (round 2's N2) and `RenderChainTest.interfaceIsDrawnLastAndIsNotDistorted`.

## `game-menu.png`: approved

**What changed.** 1,738 pixels differ from the reference, 1,335 of them by more than 8 levels. They lie in three bands:

| Rows | Columns | What |
|---|---|---|
| 125–136 | 61–411 | "Editor" goes from grey to the rows' white, and "kommer senare" at x 308–411 is gone |
| 161–172 | 59–106 | "Avsluta" is replaced by "Profiler" |
| 179–190 | 59–106 | "Avsluta", one row lower |

**Everything else is the old image:**

- In rows 0–157, the only differing pixels are the 936 in the "Editor" band.
- Rows 176–194 are the reference's rows 158–176 moved down 18 px, with 0 differing pixels.
- The title and the help row (rows 672–685) are unchanged.

**The rows:**

- All six rows have the same brightest colour, `#e5eaff`. In the reference, "Editor" had `#5c5e69` at most.
- The rows start at y 89, 107, 125, 143, 161 and 179, so they are 18 px apart.
- I looked at the rows at 4×. Every glyph is whole, including the "ä" in "Inställningar".

**It agrees with the code and data:**

- `GameFlow.java` lines 771–776 list six enabled rows: play, lab, editor, settings, profiles and quit.
- In `sv.json`, `main.profiles` is "Profiler".
- FX_R16.04's four main-menu rows (Spela, Editor, Inställningar, Avsluta) are all there, and "Editor" now leads somewhere.

**Why approved:** one row was added and one row was enabled. Both are whole, readable and in the right place, and nothing else moved.

## `editor.png`: approved as a reference

**How the probe gets there** (`RenderProbe.renderEditor`, lines 394–439):

1. The game's main menu, then "Editor" and Enter.
2. It opens `levels/tvillingarna.json`, turns the gravity field on, searches for "lillm", goes to the first hit and clears the search.
3. It renders one frame, then "Hela banan" (fit), puts the mouse at (300, 300) of the canvas and renders again.

The image is 1280 × 720, with alpha 255 in every pixel. Two renders gave the same sum. A level always opens at this fitted view (`EditorModel.java` lines 561–562 and 870), so this is the first view a person gets of any level.

**The canvas, against `tvillingarna.json`.** I derived the camera from the frame walls:

- x 0 is at column 49 and x 9000 at column 825.
- y 6000 is at row 104 and y 0 at row 621.
- That gives 0.0862 px per e, with (4500, 3000) at (437.5, 362.5). That is the fit: 0.9 of the canvas's width, which is about 862 px.

| Object | Computed | Seen |
|---|---|---|
| `väster`, (2800, 3000), radius 320 | centre (290.9, 362.5), radius 27.6 | sand disc, x 262–318, rows 336–390 |
| `öster`, (6200, 3000) | centre (584.1, 362.5) | sand disc centred on column 583 |
| `lillmånen`: radius 90, a 1,000 e orbit round `öster`, phase 90° | at (6200, 4000): (584.1, 276.3), radius 7.8 | sand disc, x 575–591, rows 269–285 |
| The chosen moon | a box round it | pale box `#e5d98a`, x 567–599, rows 261–293 |
| The moon's orbit | a circle of 86 px round `öster` | a faint sand circle through the moon's centre |
| Reach | 2,600 e is 224 px for the planets; 700 e is 60 px for the moon | grey circles of those sizes |
| The four start points and their headings | (900, 5000) at −30°, (8100, 1000) at 150°, (900, 1000) at 30°, (8100, 5000) at −150° | green noses at (127, 190), (747, 536), (127, 536) and (747, 190); the first points down and to the right |
| Field arrows | 24 across, pointing at the pull | sand arrows round both planets and the moon, all pointing in |
| Engine boundary, and red arrows | none: the surface pull is 120 e/s² for the planets and 40 e/s² for the moon, below the Fighter's 200 (`ship.thrustAccel`, `gravity.shipFactor` 1) | none |
| Grid | not drawn: snapping is on, but the lines would be closer than 12 px (`EditorCanvas.grid`) | none |

**The overview map** (x 8–203, rows 524–653):

- It shows the frame walls, the two planets at (69, 588) and (143, 588), the moon at (143, 566), and four start dots, for example at (27, 545) and (184, 632).
- Each is within a pixel of my computation at 0.0217 px per e.
- The canvas's view frame is not in it. At this view the canvas shows about −500 to 9,500 e across and −370 to 6,370 e up. That is more than the level, so the frame falls about 8 px outside every edge of the map. This is computed, not seen.

**The panels:**

- **Properties:** "Egenskaper: lillmånen (kropp)", with 15 rows. Every value is the file's: Namn lillmånen; x 0 e; y 0 e; Radie 90 e; Gravitation vid ytan 40 e/s2; Avtagande 2; Räckvidd 700 e; Går i bana ✓; Runt öster; Mitt x 0 e; Mitt y 0 e; Banans radie 1000 e; Varvtid 45 s; Läge 90 grader; Slungbonus 0.
- **Objects:** "Föremål" with an empty "Sök" field. Six rows show, from "ram-nere (vägg)" to "öster (kropp)". The last row is cut by the list's own scroll area, and the list has a scrollbar.
- **Problems:** "Fel och varningar", then "Inga fel."

**The bars and lines:**

- **The command bar:** Ny, Spara, Ångra, Gör om, Kopiera, Ta bort, [Fästning], Spegel: ingen, [Gravitationsfält], Hela banan, Provspela, Lämna. Spara, Ångra and Gör om are grey. Brackets mark what is on.
- **The tool bar:** [Välj], Vrid, Skala, Vägg, Zon, Planet, Löst föremål, Startpunkt, Gravitationspunkt, Platta, Port, Provkropp, Provspela här.
- **The title** "Editor: levels/tvillingarna.json" and **the status** "Öppnade levels/tvillingarna.json.".
- **The help:** two lines that end at row 712.

**The text is whole, inside the picture and readable.** I looked at every text at 2× to 4×:

- "å", "ä" and "ö" are drawn everywhere they occur.
- The longest unit, "grader", ends at x 1255. The panel's scrollbar starts at x 1257.
- The disabled buttons' text is `#515151` on `#333333`. It is faint, but I could read it.

**What it guards:**

- the window's layout;
- the canvas drawing the level exactly as its file says, with the field, the orbit, the reach circles and the chosen box;
- the property panel made from the schema;
- the map;
- the Swedish texts of the bars and panels.

**What it does not show:**

- the engine boundary and red field arrows;
- a wall being drawn, corners, the grid, the mirror lines or the probe's path;
- zones, pads, gates, gravity points or loose objects on the editor's canvas;
- the readings, the time slider, and the open and save rows (N14);
- a listed error, several chosen objects, test play, the tooltip with the default, or English.

**Why approved:**

- The image is the right way up: the start point at y 5000 is near the top, and the moon at phase 90° is above its planet.
- It is complete and whole, with nothing black or broken.
- Every object is within a pixel of where the file puts it.
- All its text is readable.
- It renders the same twice.

B1 is a defect in what it shows, and its fix will change the image.

## Nothing else changed

- **With references:** 13 of the 14 references are byte-identical to today's render: `chain`, `game-marks`, `game-pause`, `game-race`, `game-setup`, `game-shared`, `game-split`, `lab-screen`, `lab-start`, `lab-wide`, `lab`, `screen` and `world`. The fourteenth, `game-menu`, is the approved change above.
  - The three references installed in `1369ee9` have exactly the sums I approved in round 2.
- **Without references:** the ten images without one have the same SHA-256 as in round 2's export of `ae56872`. They are `distorted`, `norings`, `lab-dense`, `lab-start-dense`, `lab-liftoff`, `lab-object-before`, `lab-object`, `lab-failure`, `lab-blast` and `lab-blast-flat`.
- **New:** `editor.png`.
- **Every image:** all 25 have alpha 255 in every pixel. They are 1280 × 720, except `lab-dense` and `lab-start-dense` (2560 × 1440) and `chain`, `screen`, `world`, `norings` and `distorted` (640 × 360).

## One line per image

| Image | Reference? | Verdict | Reason |
|---|---|---|---|
| `game-menu.png` | yes, changes | **Approved** | The "Profiler" row is added and "Editor" is enabled; nothing else moved. |
| `editor.png` | no, new | **Approved** | The window, whole and readable. The canvas and map agree with the level file to a pixel. B1 is seen in it. |
| `game-setup.png`, `game-race.png`, `game-marks.png`, `game-pause.png`, `game-split.png`, `game-shared.png` | yes | Approved | Equal to their references. |
| `lab-screen.png`, `lab.png`, `lab-wide.png`, `lab-start.png` | yes | Approved | Equal to their references. |
| `chain.png`, `screen.png`, `world.png` | yes | Approved | Equal to their references. |
| `norings.png`, `distorted.png`, `lab-dense.png`, `lab-start-dense.png`, `lab-liftoff.png`, `lab-object-before.png`, `lab-object.png`, `lab-failure.png`, `lab-blast.png`, `lab-blast-flat.png` | no | Approved | Unchanged since round 2; my earlier judgements stand. |

## Checklist (chapters 8, 14 and 16), for the two images

| Question | Result |
|---|---|
| Right way up, complete, no black or broken areas | Yes. In `editor.png`, y points up and angles turn counter-clockwise, as above. Nothing is black or broken. In the map's corner, two drawings lie on top of each other (B1). |
| Own ship and its heading visible (FX_R08.10) | No ship in either image. The editor's start points show their heading. |
| Players and teams told apart by colour and shape (FX_R14.19) | No players. Profiles now choose a colour, and the marks follow the colours (`docs/adr/0061` line 45). No image shows that (see "Still missing"). |
| Ships and shots above particles and smoke (FX_R14.17) | Not applicable. |
| Interface undistorted when the world is distorted (FX_R14.03) | No wave in either image. `RenderChainTest` passed. |
| Text whole, inside the image, readable | Yes. One help item in `editor.png` is split across two lines (N15). |

## Findings

### Earlier findings

| Finding | Now |
|---|---|
| N1. What no image shows | **Stands.** The editor is now partly seen. See "N1 now" below. |
| N2. No test compares `game-race.png` (and `game-marks.png`) | **Closed.** `1369ee9` added both comparisons (`GameRenderTest.java` lines 110 and 116), and both passed. A comparison of `editor.png` is due in the golden commit. |
| N3. `game-race.png` hangs on about 1.5 px | **Stands.** The image is unchanged. |
| N4. A no-fire zone and a current differ only in their grey | **Stands.** |
| N5. The gate arrow has player 3's colour and the rival arrow's shape | **Stands.** `1693bd3` changed where the radar's arrows point across a wrapping edge, not their colours or shapes. |
| N6. The display is seven lines tall | **Stands.** Profiles now put a name of up to 16 characters in the display (`docs/adr/0061` lines 19 and 45). No image shows a long one. |
| N7. The game images read the shipped level files | **Stands.** `editor.png` reads `tvillingarna.json` too, so any change to that level changes it. |
| N8. A pushing point's reach is faint, with one brighter dash | **Stands.** |
| N9. A ship on a pad shows the pad's marks through its outline | **Stands.** |
| N10. No test guards the gates' and service marks' place in the order | **Stands.** `GameViewTest` gained only the wrapping arrows (`1693bd3`). |
| N11. Several marks are told apart by colour alone | **Stands.** |
| N12. Setup title, and an untranslated description | **Halved.** The title now follows the mode, "Lopp" for a race (`387b293`, `GameFlow.java` lines 829–830). I read that in the code; it is in no image. The description is still the level's one Swedish text. |
| N13. A stale `game-bastions.png` in the render folder | **Stands.** It is still there (1 December, 22:57, `b831b7bc…`). `1369ee9` did not install it. |

### B1. The overview map is drawn over the canvas with no ground of its own (Defect)

- **What is seen in `editor.png`:** inside the map's frame (x 8–203, rows 524–653), the canvas shows through:
  - the level's frame walls, as a double blue line at columns 49–54 and rows 616–622;
  - the start point at (900, 1000), as a green nose at (127, 536);
  - an arc of `väster`'s reach circle.

  They are mixed with the map's own frame, planets and start dots. The map's frame is the walls' blue (`#4e8ce1`), almost the canvas frame's `#3f8cf2`. The map reads as a second, smaller level laid over the first.
- **Why it happens (code):** `EditorScreen.render` draws the canvas and then the map into the canvas's lower left corner (lines 318–324). `EditorCanvas.overview` (line 357 on) draws no ground.
- **Why it matters (derived from the code, not seen in use):**
  - Every level opens at this fitted view (`EditorModel.java` lines 561–562 and 870). There, the map always covers the level's lower left corner. In Tvillingarna that is about 1,800 × 1,100 e.
  - A press there goes to the map, not to the canvas (`EditorScreen.java` line 224). So at this view, the start point at (900, 1000) cannot be chosen by clicking it. The same holds for anything in that corner of any level.
  - The person must pan or zoom first, or pick the object from the list.
  - This is the overview map of FX_R11.17, which is `pågår`.
- **Action:** give the map an opaque ground and a frame of its own colour. Or let the fit leave the map's corner free, or put the map outside the canvas. Any of these changes `editor.png`, which then comes back for review.

### N14. At the window's default size, half of what the right panel holds is out of sight (Note)

- **What:** the window opens at 1280 × 720 (`DesktopLauncher.java` line 28), as the probe draws it. The panel's scrollbar thumb spans rows 73–478 of 73–653, so about 70% of the panel is in view. These are below it (`EditorScreen.java` lines 138–176):
  - the problems list after its first line;
  - "Vid markören", the readings (FX_R11.25);
  - the pass's speed;
  - "Speltid (s)", the time slider (FX_R11.08);
  - the level choice with "Öppna";
  - the name field with "Spara som egen".
- **The save button:** with a shipped level open, "Spara" is grey. So no button that saves it is in view.
- **The chosen object:** its row in the object list (lillmånen, the seventh) is also out of view, because the list shows six rows and does not scroll to it.
- **Why it matters:**
  - FX_R11.25 asks for the readings "vid markören". They are shown in a panel the person has to scroll.
  - Opening, and saving a shipped level as one's own (FX_R11.02, FX_R11.26), are W5's basic file actions.
  - None of these is in any image.
- **Action:** the human check decides whether this is acceptable. If not, there are several fixes: put "Öppna" and "Spara som egen" in the command bar; put the readings next to the cursor or first in the panel; make the list scroll to the chosen row. Each changes `editor.png`.

### N15. The help line breaks inside an item and leaves out two of the keys it is said to list (Note)

- **The break:** the help is one long line, wrapped at spaces. In `editor.png` it breaks between "Home hela" and "banan" (rows 679–712). Each item could be kept whole with non-breaking spaces.
- **Missing keys:** `docs/adr/0058` line 124 says the help line lists Ctrl+N, Ctrl+S, plus and minus among the keys. The line in `sv.json` (line 236), and in the image, has none of them.
- **Smaller things seen in the image:**
  - The title and the status name the file ("levels/tvillingarna.json"), not the level ("Tvillingarna").
  - The acceleration unit is written "e/s2" (`EditorSkin.printable`).
  - The disabled buttons are faint (above).

### N16. An orbiting body's panel shows a place it is not at (Note)

- **What:** lillmånen is drawn at (6200, 4000), on its orbit. The panel shows "x 0 e" and "y 0 e", as the file does. It also shows "Mitt x 0" and "Mitt y 0", although "Runt öster" sets the centre.
- **Why it matters:** a person may type a place into fields that, while the body orbits, move nothing.
- **Action:** decide in the human check. The fields could be greyed out or explained while "Går i bana" is ticked.

### N17. The field's arrows are mostly ticks, and lie across the planets (Note)

- **What (seen):**
  - Away from the planets, most arrows are 1 to 5 px long.
  - The four sample points nearest each planet's centre lie inside its disc. Their arrows cross the planet in an X and meet at its centre.
  - The scale is 0.25 px per e/s² (`EditorCanvas.java` line 40).
- **Not in any image:** the red engine boundary and red arrows (FX_R11.07). Tvillingarna's bodies never pull harder than the Fighter's engine. A level whose surface pull is above 200 e/s² would show them.
- **Action:** in the human check, judge whether the field can be read at the fitted view.

### N18. The editor's text has one fixed size (Note)

Derived from the code; not seen.

- **What:** the editor's widgets use libGDX's built-in bitmap font, unscaled (`EditorSkin.java` lines 36–37). The game's own text is scaled (`TextPainter.java` line 30).
- **Why it matters:** the text-size setting (FX_R16.15, `pågår`) does not reach the editor. On a dense screen, the editor's text is drawn at its 15 px size, enlarged.
- **Action:** look at the editor on the Retina screen and at a larger text size in the human check.

## N1 now: what no image shows

| Missing in round 2 | Now |
|---|---|
| The sand of a pulling zone, and a whole zone that only drags or flows | Not seen |
| A gate that is not the next one (0.4 strength), a whole chevron, "I mål på … s" | Not seen |
| The soft edge's warning, the wrapping edge (now with arrows the short way, `1693bd3`), the `kant-*` walls | Not seen |
| The editor | **Partly seen** in `editor.png`: one level, the field, an orbit and a chosen moon. For what it lacks, see "What it does not show" above. |
| The main menu's new rows | **Seen** (`game-menu.png`) |
| Menu values, English, W4 B3, W4 N4 | Not seen; see below |

Since round 2, one item of N1 has been partly answered: the editor. The main menu's new rows are now seen too. Nothing else in N1 has moved.

## Still missing for the gate's human check

From the images' side, a person must see these, because no image shows them:

1. **English screens.**
   - No probe image is in English, and FX_R16.09 is `pågår`.
   - Since round 2, 275 texts have been added in each language: about 20 for the profiles and the rest for the editor.
   - The English editor's help line ("… Home whole level  arrow keys and wheel pan and zoom …") and its units ("mass units", "points/s") are unseen. So are round 2's longer English values.
   - The level descriptions stay Swedish (N12).
2. **The eight rings of W4 (W4 B3).**
   - Still no image with eight bending fronts.
   - The probe draws eight only to time them: `rings=8` at 1920 × 1080. That took 0.800 ms a frame in the repository's render and 0.821 ms in the export's, on Apple M1.
   - FX_R14.03 and FX_R14.04 are `pågår`.
   - W4 N4 is also still in no image: explosion parts, sparks, shield marks and the shake.
3. **The menu values.** None of these is in an image:
   - the modes "Lopp" and "Lopp, först i mål", and the race setup's new title "Lopp" (`387b293`);
   - the equipment "jagare, broms" and "jagare, ingen utrustning";
   - 0–3 bombs;
   - Kanalen's four-line description;
   - own levels, "{0} (egen)", and the notice "En egen bana gick inte att läsa: {0}";
   - from the profiles: a seat that cycles through the profiles, the clash "Spelare {0} och {1} har samma tangent: {2}", and the notice "Profilerna gick inte att läsa och är sparade som {0}.".
4. **The profile screens.**
   - No image at all of the list, a profile's page or name entry (`docs/adr/0061`). FX_R13.09 is `pågår`.
   - Also unseen: a duel where a profile's colour moves another player to the next colour and mark, and a 16-character name in the display and the setup.
5. **The editor screens.** `editor.png` is one still of one state. To be seen in use:
   - drawing a wall corner by corner with snapping, and each place tool;
   - choosing, moving, turning, scaling, copying and deleting several objects;
   - the mirror's lines and images;
   - the probe's path and the time slider moving the moon;
   - the readings at the cursor (N14);
   - a level with errors listed, and a click on one;
   - test play from F5 and from a clicked place, and back (FX_R11.01, under two seconds);
   - "Spara som egen", then the level in the game's setup;
   - the map at other zooms, with its view frame (B1);
   - the whole editor in English.

The gate also needs the human check, signed by the client.

## What I checked

**Run:**

- `caffeinate -dimsu ./gradlew :client-gdx:renderProbe --rerun` in the repository at `e854ee2`, clean tree: exit code 0 (02:29), 25 images written.
- `git archive e854ee2` into a scratch directory, then the same render there: exit code 0. All 25 SHA-256 sums are equal to the repository's.
- In that export, `./gradlew :client-gdx:renderTest --rerun --continue`: 32 tests, 1 failed (above).
- The 14 references, byte-compared with today's render. The 10 images without a reference, against the sums I kept from round 2's export of `ae56872`.
- **In the log:**
  - "levels/flyglabb.json: the file is missing" and the "ljud" lines appear in every render. They are the intended failure scene (`lab-failure.png`) and the probe's missing audio device.
  - VisUI warns that it was built for libGDX 1.14.1 and finds 1.14.2. I saw no effect on the image. Whether it matters is for `arkitekturvakt`.

**Measured** with my own Java program, outside the repository:

- the pixel differences of `game-menu.png` against its reference, with and without the 8-level tolerance, and its rows against the reference moved down 18 px;
- in `editor.png`: the colours and extents of the planets, the moon, the box, the walls, the map, the scrollbars and the text;
- the positions computed from `tvillingarna.json`, `tuning.json`, `fighter.json` and the drawing code, against the image;
- size and alpha of all 25 images.

**Looked at:**

- both images at full size, and the menu's reference beside its new image;
- enlargements of the menu's rows (4×), and of `editor.png`'s bars (3×), panel (2×), lists (3×), help (2×), map (4×), moon (4×), `väster` (5×), a start point (10×) and "grader" against the scrollbar (12×).

**Read:**

- the commits since `ae56872`, with the diffs of `71e3363`, `387b293`, `13c5559`, `f5c9123`, `07eae66`, `0f7d380`, `54f23b7`, `1693bd3` and `1369ee9` in the parts that draw;
- `RenderProbe.java` (the editor and the game screens), `EditorScreen.java`, `EditorSkin.java`, `PropertyPanel.java`, `EditorCanvas.java`, and the fit and open code of `EditorModel.java`;
- `GameFlow.java` lines 771–776 and 826–830, and `GameRenderTest.java`;
- `docs/adr/0058` (the addenda of 2026-12-01 and 2026-12-02) and `docs/adr/0061`;
- `sv.json` and `en.json` (main menu, editor, units);
- the requirements FX_R11.01–FX_R11.28, FX_R13.09, FX_R14.03, FX_R14.04, FX_R16.04, FX_R16.09, FX_R16.15, FX_R19.09 and FX_R19.10;
- my rounds 1 and 2.

**Assumed, not checked:**

- that the probe renders the same on other `macos-aarch64` machines;
- that the editor looks the same in the game's own window as in the probe's frame buffer. The probe sets `HdpiMode.Pixels` while it draws.

**Not done:** I did not run `check` or `run`, and did not open the editor by hand. I changed no file in the repository except this report, copied no image into the golden folder, and made no commit.

## What a person must see in play

A still image cannot show motion or handling. Round 2's list (`bilder-runda-2.md`, "What a person must see in play") still applies. These are new:

1. **The editor at its default size:**
   - Open a shipped level. Can you read the overview map, and can you click the start point in the lower left corner (B1)?
   - Find "Spara som egen", "Öppna", the readings and the time slider without being told where they are (N14).
2. **The editor's aids:**
   - Does the field read as a field (N17)?
   - In a level with a strong body, are the red engine boundary and the red arrows clear?
   - Does the moon move along its circle with the slider?
3. **An orbiting body:** change "x" and "Mitt x" while it orbits, and see whether the panel misleads (N16).
4. **Text:** look at the editor on the Retina screen, and with a larger text size (N18). Then do it all again in English.
5. **Profiles:** make two profiles, pick the same colour for both, and start a duel. Do the ships keep distinct colours and marks? Does a 16-character name fit the display and the setup?
