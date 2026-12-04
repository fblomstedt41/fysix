# Image review, wave W7, gate, round 2: the probe images at commit 0559eb2

Reviewer: `bildgranskare`. Date: 2026-12-04. Platform: macOS 26.2, Apple M1 (`macos-aarch64`, renderer "Apple M1").

Round 1 is `docs/waves/W7/bilder-grind.md` (at `b99de43`): seven images approved, two rejected (H1, H2), two defects (B1, B2), sixteen notes.

**Setup**

- Commit `0559eb2` (tip of `w7`, detached), in the worktree `w7-bild2` in the session's scratch folder. I rendered and tested there only.
- Nothing was committed, and no reference image was installed, copied or changed. `git status` in the worktree was empty before this report was written. This report is the only file I wrote there.
- My crops, a small pixel tool and copies of the renders lie outside the worktree, in the scratch folder (`w7-bild2-work`).
- **The base I compared against** is round 1's render of `b99de43`, which was still in the scratch folder (`w7-render-b99de43`). I checked that its nine W7 images have the SHA-256 sums round 1's report gives before I used it.

**Verdict: no Obstacle. H1 and H2 are closed. 2 Defects, both in new images. Fourteen images are approved as references; `game-tether.png` is not (D1).**

## The images

| Image | Verdict | What it shows | What is wrong | SHA-256 |
|---|---|---|---|---|
| `game-campaign.png` (rejected in round 1) | **Approve as first reference** | The tutorial's setup: the rows; beside them the campaign's name, description and all eleven missions, the first chosen, the others each with its lock; under the list the star limits; under the rows the briefing on six lines; the key help | Nothing. H1 is closed. N14, N28 | `e2f39951300069d461e6746a7ba0dfec79bbda7edaa55089c5cd791e9b2733ac` |
| `editor-campaign.png` (rejected in round 1) | **Approve as first reference** | The campaign tool on Stjärnvägen: title and file box name the campaign; missions 1 and 2 whole, each with its ten boxes on four lines under "Öppnas av" and its buttons; mission 3's heading | Nothing that holds it back. H2 is closed. N19 | `e510fbf1e62f345e473084b5d8ea311526cc682382a0ba41bc59889ced0d6299` |
| `editor-campaign-long.png` (new) | **Approve as first reference** | The campaign tool on forty missions with long file names that are not there: the first mission's name on three lines, and seventeen of its boxes, one to a line, each ending in `...` | Acceptable as the extreme case. N20, N21 | `bba09d15abf91b43246be34defdf8dc088cb54f27ed76c4eb7d996df33ec6c7e` |
| `editor.png` (approved in round 1, moved) | **Approve as reference** | As in round 1; the help's three lines broken anew | Nothing. N4 | `4faae20fee2a4cadad7341c948d25c3f8203da5ba995e033fc3171c8d4777253` |
| `editor-mission.png` (approved in round 1, moved) | **Approve as first reference** | As in round 1; the file box names the mission, the help is broken anew, and the level's new no-fire zone is in the canvas | Nothing that holds it back. N7, N18 | `3950daebc96ac38be97fce76368eccf820d43f8f538aa8e1aed587d5b1f303e8` |
| `game-tutorial.png` (approved in round 1, moved) | **Approve as first reference** | As in round 1; the first step's new text whole, and the ship without bombs | Nothing that holds it back. N11, N12, N13 | `7b8f95b41006135187ee499269a316c13494061d965f1959883c73cad8942627` |
| `game-map.png` (approved in round 1, moved) | **Approve as first reference** | As in round 1; the display's values without bombs, and the first step's new text 81 characters into being typed | Nothing that holds it back. N9, N10, N17 | `2ee5c23a57ebe6a5f882e5cb5c56e43fc92fa0c4910a1ff40caa36826c07d868` |
| `game-briefing.png` (approved in round 1, unchanged) | **Approval stands** | As in round 1 | Nothing. N8 | `d1c6fb0f848cbbb5ef0a3719e17a2cb673b303e0f4c12aa2e250517517688e13` |
| `game-objects.png` (approved in round 1, unchanged) | **Approval stands** | As in round 1 | N1, N2, N3 | `26177e848e67ed7fd62e7fad0ff90698f3d969c97723b5bc0fd78372bc0de898` |
| `lab-screen.png` (approved in round 1, unchanged) | **Approval stands** | As in round 1 | Nothing | `cf10506f4611470c326ca613349c5c3d79cc8f95a413d937f1cf31c7bc3c68b7` |
| `game-door.png` (new) | **Approve as first reference** | Two seconds into the probe's mission: a door half out and closing, its chevron pointing down, the way its end goes; a door half in and opening, its chevron pointing up; both clear of the radar; the display with the mission's text and two goals | Nothing. N2, N11 | `9758b6b90b22d637540fa28df1b45156c1a2c6315606d882fbf557ca0825c7f7` |
| `game-door-map.png` (new) | **Approve as first reference** | The same moment on the map: the field's frame, the body, the own ship ringed in green, the goal ringed, and each door as a blue line as long as the door is out | Nothing that holds it back. N9, N10, N25 | `b4436bc6bb384a3c917a47fc4cc3668e4efbb68a4e7946418af057bb5ecb7bcf` |
| `game-results.png` (new) | **Approve as first reference** | The won mission's results: title, the rows "Flyg igen" and "Till menyn", the summary on three lines, the table with each number under its heading, two stars of three with what they were earned with, what the third asks, two goals, the aerobatics line, the key help | The picture is whole and right. What its numbers say is D2. N13, N22, N23 | `64395a1a1c0e6574e261ddf40db7aa3a04280de0d4001e7e8c1cec4a03c8cd97` |
| `editor-testplay.png` (new) | **Approve as first reference** | A test play 3.7 s in: the player's display at the left; at the right the panel with three goals (one "dolt"), a counter, a flag, a timer, six events (the last "för hand"), and the event F8 sets off next on its own line; both doors near their ends with chevrons | Nothing. N13, N23 | `f105c82c701e21e0547fb9b2f010ed5a49c96f87b90cf2f11b8d727334cca831` |
| `game-tether.png` (new) | **Not approved: change the scene first** | Player 1 at rest with a cargo straight above it on a faint grey line; player 2 under thrust with a cargo carried behind and below it on a white line; both cargoes on the radar | The slack tether's sag cannot be seen, so slack and taut differ by colour only in the image that is to say how a tether looks (D1). N24 | not approved; for identification: `cbfe3909…ebfd74f7c` |

**How to install.** Copy exactly the fourteen approved images by name into `client-gdx/src/test/resources/golden/macos-aarch64/` in one commit of type `golden`. Each must have the sum above; an image with another sum needs a new review. Do not copy `game-tether.png`. Three of the fourteen replace or already have a test (`editor.png`, `game-objects.png`, `lab-screen.png`); the other eleven are new references and guard nothing until a test compares each with its reference (N27). If D2 is mended, `game-results.png` moves and comes back with `game-tether.png`.

## Renders and tests

- **Two renders.** `./gradlew :client-gdx:renderProbe --rerun`, twice; the log shows the task running both times. All 40 PNG files and `layout.txt` are byte-identical between the two (SHA-256 of each, and `cmp`). `timing.properties` differs, as a measurement does (mean frame 0.657 ms the second time). The image tests then ran on the second render (`renderProbe UP-TO-DATE`).
- **The image tests.** `./gradlew :client-gdx:renderTest --rerun --continue`: 37 tests, 3 failed, 34 passed. The 37th is the new `EditorLayoutRenderTest`, which passes. The three failures are the three references that round 1 approved and that are not installed yet; no other test fails.

| Test | Image | The test's numbers (tolerance 8) | My count with no tolerance |
|---|---|---|---|
| `FlightLabRenderTest.theLabScreenWithMeasurementsAndPanelMatchesItsReference` | `lab-screen.png` | 144 pixels, largest channel difference 229 | 151 |
| `GameRenderTest.aStarTurretsPickupsContainersAndMinesAreDrawnByWhatTheyAre` | `game-objects.png` | 1,698 pixels, 255 | 4,479 |
| `GameRenderTest.theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties` | `editor.png` | 111,068 pixels, 255 | 122,521 |

- **`layout.txt`** has eight lines, and each says "nothing cut": the pages "Egenskaper: lillmånen (kropp)", "Uppdrag: Övningen", "Kampanj: Stjärnvägen" and "Kampanj: En lång kampanj", each in 1280 by 720 and in 1024 by 640. What it measures (read in `PropertyPanel.cut`): whether the right edge of any widget or label of the page passes the panel's edge, for the whole page, also the part scrolled out of view. It does not look at the picture, and it does not say whether a word inside a widget is shortened (N21).

### Unchanged references (step 7)

The fifteen images whose reference was not to change are byte-identical to it (`cmp`); none was opened this round.

| Image | SHA-256 of render and reference |
|---|---|
| `chain.png` | `075db16b0c9e2d05d6824ef4f40106918ef97c9252423d46bf264a240ba90661` |
| `screen.png` | `4ace1b6e70af0b1e4199d98ad67c6df4dba584866a023f061039d3b610da54f6` |
| `world.png` | `af41e511f835aefd6124e740c9291102281f0985485c3d6a332beab04a920b04` |
| `lab.png` | `69e1cce06a720dacd694b1f6932ebb0027557468a309b85fc2e68497f0d4c9e5` |
| `lab-wide.png` | `97aec5b2691d9f0ac795399a3ec745592fd0abc1ac5829620ee287d7e6c4ad07` |
| `lab-start.png` | `de81edffc1ceee549b3e513586b5351d8c2b47024c35201a0b61e6855a91711c` |
| `game-menu.png` | `19fee7a84f2595bd1d2cebb66c6de267d826878f598dae7a42d3550a6d19d65e` |
| `game-setup.png` | `522de35813d43f3c09a97cd7161932328943e8aac7d5350960eda95c83469b82` |
| `game-split.png` | `77e6d77c77bb6b6c20eca999a4fac884b646194a8c6a67bd6cc0169908241e33` |
| `game-pause.png` | `bbbc93f2133c531c92b93e4ca6f026d095ca29b468eb1ba6aebfcc3dee29d382` |
| `game-shared.png` | `88c910f22a9108f28822e1981f62f2c5410a5d89684ae77e37a8e9f6c9d4ac36` |
| `game-marks.png` | `fc490b53d3277f4c470026856f6792e46c44612131dcfd6c0539152dd5db8b95` |
| `game-race.png` | `0e1ac12318c98e3dd0020a6473cf5026a0c9effb860b63132daee168ebcf30d8` |
| `game-enemies.png` | `dfd01d873bc365e2febbf66f4ed3837adba203a9d2fcfe17ba3cf40cd15eec38` |
| `game-waves.png` | `b86ce6d4e06a8c0e63cfec651aa5b8b91d2e45c1609b50aed4ebf94bd4fe47f3` |

So the moved menu painters (`ScreenLayout`) changed no menu of an older wave. The ten older images without a reference (`distorted`, `norings`, `lab-dense`, `lab-start-dense`, `lab-liftoff`, `lab-failure`, `lab-object-before`, `lab-object`, `lab-blast`, `lab-blast-flat`) are byte-identical to round 1's render.

**Which images moved since round 1:** `editor.png`, `editor-mission.png`, `editor-campaign.png`, `game-campaign.png`, `game-tutorial.png` and, though it was not expected to, `game-map.png`. `game-briefing.png`, `game-objects.png` and `lab-screen.png` have the sums I approved.

## The two rejected images

### `game-campaign.png`: H1 is closed

Looked at whole at 1×, the campaign's column at 2×, the stars and the limits at 6×.

- **Every mission is in view.** The column beside the rows (x 528 to 1213, rows 89 to 389) holds "Kampanjen Stjärnvägen", the description on one line, and the eleven missions, one to a line, 18 px apart. "> 1. Övningen" is marked as chosen and has its three dots; missions 2 to 11 each read "låst: vinn först" and a name. Every glyph is whole.
- **The branches read.** "5. Bogseringen  låst: vinn först Budet" and "9. Rivningen  låst: vinn först Budet" both name Budet; 6 to 8 follow Bogseringen and 10 to 11 follow Rivningen. That agrees with `assets/campaigns/stjarnvagen.json`. The description's last sentence says it in words: "Efter Budet öppnas två vägar: vajerns och vapnens." The list itself is flat and numbered; nothing but each lock's words shows which missions make a way.
- **The star limits read:** an empty line, "Stjärnornas gränser (högst):", "**·  tid 300 s, skada 100", "***  tid 120 s, skada 30". The numbers are `0077`'s for Övningen.
- **The briefing reads:** six lines under the rows (x 48 to 561, rows 478 to 582), every word whole. Its third line passes the column's left edge (528), but the column ended 89 rows higher.
- **The key help is clear:** rows 672 to 685, x 48 to 538, with 89 empty rows above it.
- **The rule row** reads "Regler  Modern", dimmed as the rows that cannot be chosen (`0078`).
- **Nothing overlaps and nothing is outside the window.** The widest line ends at x 1213; the margin is at 1232.
- **Not seen:** the list with a mission other than the first chosen; a campaign longer than the room, with its counting lines; the setup in the smallest window (N28); another text size. `SetupFitTest` measures the first three by the font's numbers (read in `0070`; not run apart from the build).

### `editor-campaign.png`: H2 is closed

Looked at whole at 1×, the panel at 3×, one block of boxes at 5×.

- **Every box of a mission is in the panel, with its name whole:** under "Uppdrag 1: Öppnas av" stand ten boxes on four lines (three, three, three, one), from "2: Slungan" to "11: Tjuven". The widest line ends at x 1225; the scroll bar begins at 1257.
- **The ticked one is in view:** mission 2 has "1: Övningen" ticked, first on its first line.
- **The mission's name and file stand whole on one line:** "Övningen (missions/ovningen.json)", "Slungan (missions/slungan.json)", "Snålskjuts (missions/snalskjuts.json)".
- **The title and the file box name the campaign** (N6): "Editor: kampanjen Stjärnvägen, campaigns/stjarnvagen.json" and "campaigns/stjarnvagen.json (kampanj)".
- **What the image cannot show:** missions 4 to 11. A mission's block is 166 px high and the panel shows two. Round 1's fault was at missions 5 and later, where the ticked box was outside the panel sideways. Those blocks are laid out by the same rule with the same ten words, and `layout.txt` reports no widget of the page past the panel's edge in either window. I take the fault as closed on the image for missions 1 and 2 and on that measure for the rest. A person should scroll to mission 11 and tick a box (the list of checks below).

### `editor-campaign-long.png`: acceptable as the extreme case

Looked at whole at 1× and the panel at 3×.

- The first mission's name is broken onto three lines and reads whole: "uppdrag/ett-uppdrag-med-ett-mycket-lan / gt-filnamn-nummer-0.json (filen finns / inte)".
- Its boxes stand one to a line: "2: uppdrag/ett-uppdrag-med-ett-mycket-langt-filnam..." and so on. Seventeen are in view and part of an eighteenth. Every line ends in `...` at x 1248 or before, clear of the scroll bar.
- **Only the number tells the boxes apart**, as the builder says: the names differ in their last characters, and the cut keeps the first.
- **Why I accept it:** the number is the mission's place in this campaign, it is never cut, and the row "Uppdrag n" of each mission gives that number's name whole. Nothing is lost and nothing is out of reach. It is slow to work with: to learn which mission "17:" is, one scrolls to its block, and the page is very long (the scroll bar's thumb is 8 px of 540). That is a Note (N20), and `0074`'s question 10 to the customer covers the remedy.

## The approved images that moved

### `editor.png`: approved

- **What changed:** 20,613 pixels, all in rows 661 to 713: the help's three lines. Every pixel above row 661 is round 1's.
- **Now:** line 1 ends "U grupp" (x 1215), line 2 begins "J uppdrag" and ends "Ctrl+Y gör om" (x 1179), line 3 is "Ctrl+D kopiera  Delete ta bort  Esc tillbaka" (x 277, last row 712). No key stands apart from what it does. Looked at at 2×.
- **Explained:** `0074`'s addendum on the panel, "The help line keeps a key with what it does" (N5).

### `editor-mission.png`: approved

**What changed:** 23,734 pixels, in six places; everything else is round 1's.

| Place | Change | Explained by |
|---|---|---|
| The file box, rows 100 to 118 | "missions/ovningen.json (uppdrag)", was "levels/tvillingarna.json" | `0074`'s addendum (N6) |
| The help, rows 661 to 713 | The same three lines as `editor.png` | `0074`'s addendum (N5) |
| The canvas, column 314 from row 96 to 559, and row 559 from column 314 to the panel | Two edges of a new zone in light grey (79, 81, 92); its other edges are outside the canvas | `0077`: the level's no-fire zone `vapenlåset`, from x 3,900 eastward and 1,200 e beyond the field |
| The canvas, a cross of 15 px at (610, 301) | The mark of a no-fire zone at the zone's middle (`LevelMarks.addZone`) | The same zone |
| The list "Zon", columns 1096 to 1097 | One pixel wider | The list holds one more name, `vapenlåset` |
| The object list's scroll thumb, rows 607 to 610 | Four rows shorter | The list holds one more object |

- **Not named by the caller, but explained:** the zone, its cross and the two small changes that follow from it. The addendum of `0074` says "Nothing else of them moves"; that was written before `0077` changed the level.
- **Does it still read?** Yes. The goal's ring round `svävrutan`, the panel's rows and the tool bar are as approved. The zone's cross is N18.

### `game-tutorial.png`: approved

- **What changed:** 5,127 pixels, all in the display (rows 86 to 154): "Massa 11.3  Acceleration 195" (was 13.3 and 165), "Bomber 0" (was 4), and the step's text. The world, the ring round the target and the radar are round 1's, pixel for pixel.
- **The text now:** "> Steg 1 av 6, vrid: vänsterpil och högerpil vrider nosen. Peka på måltavlan till vänster och skjut den med punkt." It is whole, 112 characters, and ends at x 729 of 1280. Looked at at 2×.
- **Explained:** `0077` gives the tutorial's ship no bombs (`"rounds" : [ 0, 0 ]`), which takes four bombs' mass off the ship and raises its acceleration; the text is the mission file's new one. The level's no-fire zone begins at x 3,900, far outside this view, so nothing of it is in the image.

### `game-map.png`: approved, though it was not on the list of images that moved

- **Its sum is not the one I approved** (`afff0a32…`): it is `2ee5c23a…`.
- **What changed:** 4,024 pixels, all in the display: the same mass, acceleration and bombs as above, and the step's text. The map itself (frame, planets, floor and pad, goal ring, own ship) is round 1's, pixel for pixel. The no-fire zone is not on the map; zones are not drawn there (`0070`).
- **The text ends in the middle of a word:** "> Steg 1 av 6, vrid: vänsterpil och högerpil vrider nosen. Peka på måltavlan till v". The probe takes the map two seconds into the mission, and the text is typed at 40 characters a second: 81 characters are out. The old text was 81 characters long, so in round 1 it happened to be whole at that moment. Four seconds later `game-tutorial.png` has all of it. So it is the typing and not a cut (N17).
- **Explained** by `0077` (the text and the bombs) and `0070` (the typing).

## The new images

### `game-door.png`: approved

Looked at whole at 1×, the scene at 3×, the doors at 7×.

- **Which door is which** (the probe level `probe/mission.json`): `stängs` runs from (700, 660) down to (700, 500) and is closing; `öppnas` runs from (800, 660) down to (800, 500) and is opening. Each is half out, so each has its upper half as a bright blue slab with two yellow stripes and its lower half as the faint outline of where it can come.
- **The chevrons point the way each door's end goes.** The left door's end is on its way down: its chevron hangs under the end with its tip down, in the empty part of the track. The right door's end is on its way up: its chevron stands on the end with its tip up, inside the slab. I see the two as opposite at 1×; at 7× the tip and both arms are whole.
- **Clear of the radar:** the doors span rows 386 to 490; the radar begins at row 584.
- **The display:** "> Flyg in i målrutan rakt fram.", "[ ] Flyg in i målrutan", "( ) Håll ut en minut (2/60) (valfritt)". The hidden goal is not listed. The goal is ringed in the zone, and it is a square on the radar.
- **It shows what the probe's comment says.**
- **`editor-testplay.png` shows the same doors 1.7 s later,** one nearly closed with five stripes and its chevron at the bottom, one nearly open with its chevron at the top. The two images agree.

### `game-door-map.png`: approved

Looked at whole at 1×, the marks at 6×, the display at 3×.

- **Scale,** from the frame (columns 85 to 1195 for 2,400 e): 0.4625 px per e.
- **Each thing is where the level has it:** the doors at columns 408 and 455 (computed 408.8 and 455.0), each a blue line from row 378 to 415 (computed 379.8 to 416.8 for a door out from y 660 to 580); the body as a filled disc of radius 18 px at (362, 385); the own ship as a green square in a green ring at (362, 360); the goal as a pale yellow ring at (524, 360), the zone's middle.
- **A door is drawn as far as it is out,** as the comment says: both lines are half the door's length.
- Seen in it: N9 (the frame's top line now runs through "Sköld 50"), N10, N25.

### `game-results.png`: approved; D2 is about what its numbers say

Looked at whole at 1×, the text at 2×, the stars line at 5×; the columns measured.

- **Every part the comment names is there:** the title "Provflygningen: uppdraget klart"; the rows "> Flyg igen" and "Till menyn"; the summary on three lines; the table; "Stjärnor **·   tid 4 s, bränsle 2, skada 0"; "För *** krävs högst: tid 1 s"; "[x] Flyg in i målrutan: klart" and "[ ] Håll ut en minut"; "Flygkonst: spelare 1 50 p"; the key help. The hidden goal is not listed.
- **The columns stand under their headings.** Each number ends within two pixels of where its heading ends:

| Heading | Heading ends at x | Number | Number ends at x |
|---|---|---|---|
| skott | 174 | 0 | 173 |
| träffar | 220 | 0 | 221 |
| nedskjutna | 298 | 0 | 297 |
| förluster | 359 | 0 | 361 |
| krascher | 424 | 0 | 425 |
| flygtid | 468 | 6 s | 468 |
| bränsle | 525 | 4 | 525 |
| toppfart | 582 | 450 | 581 |
| slungor | 638 | 0 | 637 |

- **The results lie over the stopped match:** the body, the doors (one closed, one open), the zone, the field's walls and the ship with its exhaust at the far right. Here none of it is under a line of text (N23).

### `editor-testplay.png`: approved

Looked at whole at 1×, the panel at 3×, the doors at 7×.

- **The panel,** upper right, x 1036 to 1262 of 1280, rows 14 to 405, every line whole: "Provspel"; "Tid 3.7 s  Bränsle 0"; "Toppfart 0 e/s  Skada 0"; "Mål:" with "målrutan: pågår", "uthållig: pågår (4 av 60)", "hemlig: pågår, dolt"; "Räknare:" with "sekunder = 3"; "Flaggor:" with "larm: nollställd"; "Tidräknare:" with "nedräkning: 26.4 s kvar"; "Utlösta händelser:" with six lines from "0.0 s  början" to "3.6 s  aldrig-av-sig-själv (för hand)"; "F6 F7 väljer, F8 utlöser:" and under it "aldrig-av-sig-själv".
- **It agrees with itself:** three seconds counted at 3.7 s; the flag set at 3.0 s and cleared by the event set off by hand at 3.6 s; the timer of 30 s at 26.4.
- **It lies clear of the player's display,** which ends at x 226.
- **It shows what the probe's comment says.** It does not show a panel that has to cut its lists; `ListsFitTest` measures that (read in `0070`).

### `game-tether.png`: not approved (D1)

Looked at whole at 1×, the scene at 2× and 6×, the radar at 5×; colours as pixel values.

- **What is right in it:**
  - Player 2 (pale yellow, heading west under thrust, its exhaust behind it) carries a cargo behind and below it on a **white** line, 1 px, (247, 252, 255), straight from the ship to the crate. It is clear at 1×.
  - Both cargoes are sand-coloured crates with a band and a ring on top, 9 px wide, and grey dots on the radar.
  - Both ships are ringed with a heading arrow, on top of the exhaust.
- **What is not:** player 1's tether. See D1.

## Findings

### D1 (Defect): the image of the tether does not show a slack tether's shape

- **What.** In `game-tether.png` player 1's tether is a straight grey line, 1 px, (100, 100, 110), from the cargo at row 322 down through the ship's middle at row 358 to row 362, four pixels out the other side. It does not sag.
- **Why it looks so** (read in `CargoMarks.addTether`, lines 94 to 105, and the probe level `client-gdx/src/test/resources/probe/tether.json`): a slack tether is drawn with a drop downward in the world, most at its middle. The probe's slack cargo, `slak`, stands straight above the ship (60 e above, on a tether of 80 e). A drop along an upright line stays on the line: the sag lengthens the line past the ship and bends nothing.
- **Why it matters.**
  - The class comment says how the two are told apart: "slack, it sags, faint; taut, it is straight". In the image both are straight, and they differ by colour and brightness only. The image that is to be the reference for how a tether looks does not show the one shape that says slack.
  - B1 asked for a slack tether in an image. A pixel test against this image would not see the sag go.
- **The builder's two remarks.** The slack line is faint, but I could find it at 1× without being told where; that is a Note (N24), for a person in play. That no yellow or red is shown is true, and stays on the list of what is in no image (N26).
- **What would close it.** Put the slack cargo beside the ship and not above it (say 60 e to the side at the ship's height), so that the sag hangs clear of the straight line; render; the image comes back. The taut half of the scene can stay as it is.
- **Seen through it, for a person in play:** a cargo that hangs straight under a ship on a slack tether is drawn the same way, as a straight line. Whether slack and taut are then told apart by grey against white alone is a person's to judge (the list of checks below).

### D2 (Defect): the results give two times and two fuels for one flight

- **What.** In `game-results.png`, four lines apart: the table says "flygtid 6 s" and "bränsle 4"; the stars line says "tid 4 s, bränsle 2"; the next line says "För *** krävs högst: tid 1 s".
- **Why** (the builder's account; I did not trace it in the code): the table counts the two seconds the match goes on after the win, and rounds to the nearest; the stars line stops at the win and rounds up (`0078`).
- **How it reads to a player.** As the same two measures with two values each. Nothing on the screen says that one clock stopped at the win and the other went on. The table's number stands under the word "flygtid" among the statistics and looks like the measured one; the stars line then looks like it was reckoned from something else.
  - In a real mission it bites at a limit. A player who reads "flygtid 47 s" in the table, and a third star earned for "högst 46 s", sees a star the table says was missed. A player who reads the stars line first and the table after sees the reverse.
  - The fuel is worse than the time: "bränsle 4" against "bränsle 2" is twice as much, because the probe held the engine on until the results came, as a player may.
- **Why it matters.** FX_R13.06 is about showing what the stars were earned with, and the limits are now shown so that a player can fly against them. Two numbers for the measure a limit is set on undo that.
- **What would close it.** Either the table's time and fuel of a mission stop at the win, or the customer says the two are wanted as they are; in the second case this becomes a Note. Mending it moves `game-results.png`, which then comes back.
- **The image is approved all the same:** it is a whole and readable picture of the results as `0078` decides them, and its columns are right.

### B1 and B2 of round 1

**B1 (no image of a tether or a moving door): closed but for D1.**

| Asked for | Now |
|---|---|
| A door on its way, with its chevron | `game-door.png`, both ways; `editor-testplay.png` near the ends |
| A door on the map | `game-door-map.png` |
| A taut tether, and a cargo carried | In `game-tether.png`, and right; the image is held back for its other half |
| A slack tether | In `game-tether.png` without its sag (D1) |
| A tether in yellow and in red | In no image |
| A door or a cargo in the editor's canvas | In no image |

**B2 (the test play's panel, the results with stars, an earned star, the aerobatics line): closed.**

| Asked for | Now |
|---|---|
| The test play's panel | `editor-testplay.png` |
| A mission's results with the summary and the stars | `game-results.png` |
| An earned star | `game-results.png`: "**·" and "***" |
| The aerobatics line | The results' line, "Flygkonst: spelare 1 50 p", in `game-results.png`. The line shown on the display in play when a stunt is made is still in no image |

Round 1 asked whether these lists have W6's faults (text cut at an edge, rows over each other, things outside the window). In the two images: no.

### The sixteen notes of round 1

| Note | Now | What I saw |
|---|---|---|
| N1 both doors half under the radar in `game-objects.png` | **Unchanged** | The image has the same sum. A door clear of the radar is now in `game-door.png` |
| N2 an open door is very faint | **Unchanged** | The track in `game-door.png` is the same (17, 38, 66). For a person in play |
| N3 the cargo is small | **Unchanged** | 9 px wide in `game-tether.png` too |
| N4 each row of tools takes from the canvas and the object list | **Unchanged** | W9's, by the proposal |
| N5 the help wraps between a key and its action | **Fixed** | "U grupp" ends line 1, "J uppdrag" begins line 2 |
| N6 the file box names another file | **Fixed** | Both editor images name the file in hand, and the campaign's title names the campaign. After a real click: still a person's |
| N7 one yellow line across the overview map in `editor-mission.png` | **Unchanged** | The same pixels |
| N8 the board has no look of its own | **Unchanged** | `game-briefing.png` has the same sum. W9's |
| N9 the map's frame runs through the display | **Unchanged, and seen worse** | In `game-door-map.png` the frame's top line runs through the words "Sköld 50" like a line struck through them. They still read |
| N10 on the map the planets are the brightest things; no orbit, no door | **Partly fixed** | A door is on the map now. The rest is unchanged; an orbit is in no image |
| N11 a goal is marked in player 2's colour | **Unchanged** | Seen again in `game-door.png` and `game-door-map.png`. W9's, by the proposal |
| N12 the target cannot be told from its ring | **Unchanged** | One pale yellow circle, at 5× |
| N13 background stars show through the display's text | **Unchanged** | Now also in the results (a star after "toppfart") and in the test play's panel (a star against the F of "F7") |
| N14 the stars not yet earned are three small dots | **Unchanged** | "···" after "1. Övningen". The same dot is the third mark of "**·", in the limits and in the results; at 1× it reads as a full stop |
| N15 the tutorial's text fits with room to spare | **Unchanged, with a longer text** | 112 characters end at x 729. That a wider text is cut to the pane is `0070`'s; no image shows it |
| N16 the ten older images without a reference were not compared | **Partly fixed** | They are byte-identical to round 1's render. Still not compared with W6's. The probe's comment on `game-objects.png` is corrected |

No note is worse in a way that changes a verdict.

### New notes

**The moved images**

- **N17: `game-map.png` shows the step's text half typed.** It ends "till v" in the middle of the line, which looks like a cut at first sight. When the probe is next changed, take the map a second later, or after the text is out.
- **N18: the no-fire zone's cross stands beside Järnklotet in `editor-mission.png`.** The zone's middle falls 31 px left of the planet's, so the cross reads as a mark on the planet. The zone's two edges in view are a light grey line down the canvas and one along its bottom, a little fainter than the field's frame, and read as a second frame. In play the same marks are drawn in the world (`LevelMarks`): whether a player sees where the hall's weapons stop is a person's, and it is in no image.

**The editor's campaign pages**

- **N19: in `editor-campaign.png` a box stands as near the word before it as its own word** (4 px against 5 px): "Bogseringen▢ 6: Kometen". It reads, since every word begins with a number. The row "Beskrivning" shows the first 21 characters of 103 in a field of one line. The canvas behind the page is an empty new level.
- **N20: in a long campaign only the number tells the boxes apart,** and the page grows with the square of the campaign (forty missions make a page nearly seventy panels high, by the scroll bar's thumb). Accepted as the extreme case above. A cut that kept the end of a file's name would keep the part that differs. `0074`'s question 10 is the customer's.
- **N21: "nothing cut" in `layout.txt` means no widget passes the panel's edge.** For "Kampanj: En lång kampanj" it says so while every box's word in the image ends in `...`, and the probe's comment says "with their words cut". Both are true; the file would be clearer if it said what it measures.

**The results and the test play**

- **N22: "Flygkonst: spelare 1 50 p" reads as 150 p at a glance.** A colon or a dash after the player would part the two numbers.
- **N23: the results and the test play's panel are text straight on the world, with no backing.** In `game-results.png` the body, the doors and the zone lie just below and beside the text and none is under it; that is where the probe's flight ended, not a rule. The same holds for the panel's corner. It is N13's kind, and W9's by the proposal.

**The tether and the doors**

- **N24: seen in `game-tether.png` beside D1.** The slack line is faint but found at 1×. Each tether ends at the middle of its crate and not at the ring drawn on top "to hook it by". The display says nothing of a tether being hooked.
- **N25: on the map a door is a line 1 px wide in the walls' blue,** with no width, no stripes and no sign that it moves. A door half out cannot be told from a short wall. The map is small; a person should judge whether more is needed.

**What is still in no image**

- **N26:** a tether in yellow or red; a door or a cargo in the editor's canvas; an orbit on the map; the stunt's line on the display in play; a lost mission's results; a mission's pause menu with "Börja om uppdraget"; the campaign's list with stars earned, or with another mission than the first chosen; a no-fire zone in play.

**For the `golden` commit**

- **N27:**
  - Eleven of the fourteen images are new references. No test compares them with a reference yet (`GameRenderTest` has ten tests, none of the mission's screens). Add a test for each in the same commit, named after what it shows.
  - `RenderProbe`'s class comment says of `game-briefing.png`, `game-map.png` and `game-tutorial.png` "approved at the W7 gate's image review; their references are installed by a commit of their own". The last two have moved since; the sums to install are this report's.
  - The comment says "no reference image" of each of the six new images and of `game-campaign.png` and `editor-campaign.png`.
  - `0074`'s addendum says of `editor-mission.png` "Nothing else of them moves". Since `0077` the canvas has the new zone.

**Not seen**

- **N28: the setup in the smallest window.** The tutorial's briefing is six lines since `0077`. By `ScreenLayout`'s numbers there is room for six lines under the rows at 640 pixels of height (reckoned by me from `linesUnder`, not rendered), so it fits with no line to spare. `0070` says "the longest shipped briefing is five" and `0078` "the tutorial's briefing is four"; both are stale. No probe image is 1024 by 640.

## What a person must check in play

I cannot judge motion, sound or feel. A person should see:

1. **The setup in the mode Uppdrag,** each of the eleven missions chosen in turn, also in a window dragged to its smallest: does the list follow, and is the briefing whole? (H1, N28)
2. **The campaign tool** on Stjärnvägen: scroll to mission 11 and tick and untick a box of "Öppnas av". (H2)
3. **A cargo on the tether** (Budet, Bogseringen): the slack line when the cargo hangs straight under the ship; the taut line; its change to yellow and red before it breaks. (D1, N24, N26)
4. **A mission won:** do the two times and the two fuels confuse? Then the stars in the campaign's list afterwards. (D2, N14)
5. **A door opening and closing** in a mission: is the chevron seen in flight, and does one see where an open door will come? (N2)
6. **The map** on a level with doors and one with a moon: is a door found, and told from a wall? (N10, N25)
7. **The tutorial:** does one see the target as a thing to shoot, and where the weapons stop working? (N12, N18)
8. **A test play** of a shipped mission with many goals and events: does the panel stay readable over what lies in the upper right corner? (N23)
9. **The briefing:** the whole text typed out, the typing sound, and whether 40 characters a second reads well. (N8)

## What I checked, and what I did not

**Looked at with my own eyes:**

- `game-campaign.png`: whole at 1×; the campaign's column at 2×; the stars after mission 1 and the limits at 6×.
- `editor-campaign.png`: whole at 1×; the panel in two crops at 3×; one block of boxes at 5×.
- `editor-campaign-long.png`: whole at 1×; the panel's top at 3×.
- `editor.png`: whole at 1×; the help at 2×.
- `editor-mission.png`, new and round 1's: both whole at 1×; the cross at 6×.
- `game-tutorial.png`: whole at 1×; the display at 2×, new and round 1's; the target at 5×.
- `game-map.png`: whole at 1×; the display at 2×, new and round 1's.
- `game-tether.png`: whole at 1×; the scene at 2× and 6×; the radar at 5×.
- `game-door.png`: whole at 1×; the scene at 3×; the doors at 7×.
- `game-door-map.png`: whole at 1×; the marks at 6×; the display at 3×.
- `game-results.png`: whole at 1×; the text in two crops at 2×; the stars line at 5×.
- `editor-testplay.png`: whole at 1×; the panel at 3×; the doors at 7×.

**Compared by numbers only:**

- The two renders against each other, and each image against round 1's render, by SHA-256 and `cmp`.
- The fifteen unchanged references, byte by byte. I did not open them.
- `game-briefing.png`, `game-objects.png` and `lab-screen.png`: by SHA-256 against the sums I approved. I did not open them again.
- The ten older images without a reference: byte by byte against round 1's render. I did not open them.
- What changed in the four moved images: by pixel count, rows and columns, against round 1's render.
- The results' columns, the places on the door map, the extents of text, and all colours: as pixel positions and values.

**Read:** `RenderProbe.java` (its class comment and the code of the mission, tether, door, results and test play images); `CargoMarks`, `DoorMarks`, `LevelMarks.addZone`, `MapView` (the doors), `ScreenLayout.Menu`, `PropertyPanel.cut`, `EditorLayoutRenderTest`; the probe levels `tether.json` and `mission.json`; `assets/campaigns/stjarnvagen.json`; the changes since `b99de43` to `ovningen.json` and `ovningsfaltet.json`; `0070`'s addenda from "the setup's campaign list fits its window" on, `0074`'s images and its addendum on the panel, `0077` where it speaks of the tutorial, `0078`'s results, star limits and images; round 1's report.

**Taken from the builder and not checked by me:** that the table's time and fuel count the two seconds after the win (D2). I saw the numbers; I did not trace the cause.

**Not checked:** motion, sound, other platforms, windows of other sizes (none is rendered), other text sizes, and anything that needs a hand on the window. That boxes of missions 4 to 11 can be ticked rests on `layout.txt` and on the code, not on a click.
