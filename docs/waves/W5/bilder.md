# Image review, wave W5: the game's images at commit 4cc48b6

Reviewer: `bildgranskare`. Date: 2026-12-01. Platform: macOS 26.2, Apple M1 (`macos-aarch64`). Commit `4cc48b6`, on `main`. `git status` was empty when I started and when I finished. In between, another agent's untracked `docs/waves/W5/banor.md` appeared and went away again. It is a document and cannot affect the images. The earlier W5 review of `lab-screen.png` alone is in `bilder-lab-screen.md`.

**Verdict: 0 Obstacles (*Hinder*), 2 Defects (*Brister*), 8 Notes (*Noteringar*). Four images are approved and one is rejected.**

| Image | Verdict | SHA-256 |
|---|---|---|
| `game-setup.png`, with a "bomber" row per player | **Approved** | `a535af7a6d13fedb0afa1e8348e91f4ac2fe64c5cc384676cb0fd3669e3d2906` |
| `game-split.png`, two new display lines | **Approved** | `77e6d77c77bb6b6c20eca999a4fac884b646194a8c6a67bd6cc0169908241e33` |
| `game-shared.png`, two new display lines | **Approved** | `88c910f22a9108f28822e1981f62f2c5410a5d89684ae77e37a8e9f6c9d4ac36` |
| `game-race.png` (new) | **Approved** | `f525d97b81410dcb35ee1da74b193edb41c166146b0d62622233509ff1fdb346` |
| `game-bastions.png` (new) | **Rejected** (B1) | (`b831b7bc70ad85c848121039897e7f754a09ecc9526174336d169163988ac326`, for traceability only) |

**How to install them.**

- Copy the four approved images in their own commit of type `golden`. Each must have exactly the sum above; an image with any other sum needs a new review.
- The sums belong to `4cc48b6`. Two renders gave the same 24 sums: one in the repository and one from a `git archive` export of `4cc48b6` outside it.
- `game-race.png` protects nothing until a test compares it. `GameRenderTest` compares only the five game images it already knows (N2).

**The image test.** In the export, `renderTest --rerun --continue` ran 30 tests, and 3 failed:

| Image | `differingPixels` |
|---|---|
| `game-shared.png` | 6,109 |
| `game-setup.png` | 10,099 |
| `game-split.png` | 6,088 |

These are the same counts as my own count of pixels above 8 levels. Installing the three approved images is the intended fix. The other 27 tests passed, `RenderChainTest.interfaceIsDrawnLastAndIsNotDistorted` among them.

## The three changed references

### `game-setup.png`

- **What changed:** against the reference (`b2bd1ca9…`), 13,105 pixels differ, all in x 60–444, rows 215–460.
- **Only four rows were added; everything else is the old image.** I compared each band of rows with the reference shifted by whole rows (18 px a row). Every band matched with 0 differing pixels:

  | Band | Shift against the reference |
  |---|---|
  | Rows 0–211, the title to player 1's "skepp och utrustning" | 0 |
  | Spelare 2's three old rows | 18 px |
  | Spelare 3's three old rows | 36 px |
  | Spelare 4's three old rows | 54 px |
  | "Starta" | 72 px |
  | Rows 464–719, with the help row | 0 |

  So every old text is the same pixels, and the Swedish texts are unchanged.
- **The new rows:**
  - "bomber 4" for players 1 and 2 (rows 215–226 and 287–298). They are white like the other active rows, with the value in the value column (x 309).
  - "bomber" without a value for players 3 and 4, who do not play. They are dimmed to `#5b5d68`, the same as their "liv" rows.
  - There are now 21 rows; "Starta" ends at row 463. I looked at them at 3× enlargement: all whole and readable.
- **It agrees with the code and data:**
  - `DuelSetup.rows` (058ced9) gives four rows per player, and shows bombs only when the player plays and the class has a magazine.
  - `fighter.json` has a magazine of 4 bombs.
  - The equipment value "jagare, efterbrännare" is the class's first piece, as the ADR 0060 addendum says.
- **What one image cannot show:** the other values of the mode row ("Lopp", "Lopp, först i mål") and of the equipment row ("jagare, broms", "jagare, ingen utrustning"). Only `GameSessionTest` reads the value "jagare, ingen utrustning". I have not seen any of them drawn.

### `game-split.png` and `game-shared.png`

- **What changed:**
  - `game-split.png`: 6,390 pixels differ, all in rows 84–136, x 14–846.
  - `game-shared.png`: 6,463 pixels differ, all in rows 84–136, x 14–1228.
  - Rows 0–83 and 137–719 are bit for bit as approved at the W4 gate: the ships, rings, radars, arrows, walls and the divider.
- **The display has two new lines:** "Massa 13.5   Acceleration 163" and "Efterbrännare   Bomber 4". "Liv 3   Mål: sista skepp kvar" moved down two lines (36 px).
- **The "Liv" line moved unchanged.** I compared its old place (rows 84–101) with the new one shifted 36 px:
  - In both left-hand blocks, 0 pixels differ.
  - In the right-hand blocks, 72 pixels differ in `game-split.png` and 111 in `game-shared.png`. All of them are where a star or the faint world behind the text differs between the two places. For example, the star `#a3a6b5` at (1172, 136) is there in both images.
- **The numbers are right:**
  - Mass: the fighter's 10, plus fuel 100 × 0.01, the afterburner 0.5 and four bombs × 0.5 (`bomb.json`, `shotMass`), gives 13.5.
  - Acceleration: `engineForce` 2200 / 13.5 = 163.0.
  - The unit test's other two cases fit the same sums: brake and 2 bombs give 12.3 and 179; no equipment and 4 bombs give 13.0 and 169.
- **The text is whole and readable.**
  - I looked at both blocks at 4×. The blocks are at x 15–205 (left) and x 1036–1227 (right), rows 14–135.
  - The right block's widest line ends 39 px inside the 230 px that `HudPainter` allows a block (`BLOCK_WIDTH`, line 13). It ends 17 px short of Grottan's inner frame line (x 1244).
  - In `game-shared.png`, the frame lines at x 17 and 35 cross the first letter of every line, as they did before. "Massa" and "Efterbrännare" still read at 1×.
- **Nothing a player needs lies under the new lines:** only stars. In `game-shared.png` the hanging pillars begin at x 302 and 924, clear of both blocks.

### Nothing else changed

- **The comparison:** I exported `84c3810`, the commit of my last image review, rendered it, and compared all images.
  - 19 images are byte-identical with `4cc48b6`. That includes `game-menu`, `game-pause`, every lab image and the 10 images without references.
  - The three that differ are the three above. At `84c3810` they equal the current references.
- **What that rules out:** these commits changed no pixel in these images except the rows described above:
  - pads, zones and gravity points drawn (`f10d206`);
  - wall materials (`e23f9f5`);
  - texts from files (`d3db81d`, `cc95e8d`);
  - the shipped levels (`3048e6d`);
  - weighing (`3391c9d`).
- **That is what the level files lead one to expect.** Tvillingarna and Grottan have no pads, zones, gravity points, or sharp or springy walls; I read both files.
- **The Swedish texts are unchanged,** in the menu, the pause, the setup, the display and the lab.

## The two new images

### `game-race.png`: approved

**How the probe gets there (`fb11651`):**

1. "Läge" → "Lopp" (the race on time).
2. "Bana" → the third race level. In `GameData.LEVELS` order that is Kanalen.
3. "Spelare 2" → "ingen".
4. Start, then 90 frames.

**Where things should be, and where they are.** I derived the camera from two features:

- the gate line at column 1228;
- the current's edge at column 234.

That gives 0.904 px per e and a centre at (849, 6200). The ship has drifted 149 e in the current from its start at (700, 6200). Computed and seen:

| Item | Computed | Seen |
|---|---|---|
| Gate 1, "start", the next gate. Line at x 1500, y 5900–7300, full strength | column 1228, rows −724 to 631 | column 1228, rows 0–631, `#ffffff` |
| Its chevron, lower arm from (1325, 6425) to the tip at (1500, 6600) | (1069, 156) to (1228, −1) | (1071, 155) to (1228, 0) |
| The white edge arrow toward the gate's middle (`Radar.arrow`) | tip (1197.0, 17.6); base corners (1181.3, 22.6) and (1185.5, 29.4) | x 1181–1197, rows 17–29, `#e5eaff` |
| Current zone "medströmmen", left edge at x 400, grey | column 230 | column 234, `#313137` |
| No-fire zone "startfreden", cross at its middle (1000, 6600), arms 10 px | middle at (776, −1) | its lower half, x 766–785, rows 0–8 |
| Radar: nine gate marks, the next one larger and white | gate 1 at (587, 585) | a 5 × 5 `#e5eaff` square at (587, 585), and eight grey 3 × 3 `#727481` squares along the course |

**The rest of the image:**

- **The display:** seven lines. The last is "Port 1 av 9   Tid 1.5 s": 90 frames are 1.5 s.
- **The ship:** green, in ring mode, with its arrow pointing right (heading 0°). Its predicted path runs to the right edge.
- **The radar:** right way up. The upper channel is at the top, and the view's frame sits around the ship's dot at the upper left. The canal's openings to the field's edge show as the grey field frame, at the left of the top channel and the right of the bottom channel.

**Why approved:** the image shows the race display, the next gate drawn bright, the gate marks on the radar, and the arrow toward the next gate. Everything in it lands where the level and the code put it.

**What it does not show** is in N1 and N3:

- a whole chevron;
- a gate that is not the next one, drawn at 0.4 strength;
- a current's arrow. Medströmmen's middle (4500, 6600) would be drawn at about x 3940, some 2,660 px beyond the right edge;
- the no-fire zone's outline. All four sides are outside the picture; the bottom misses by 1 px;
- the springy walls;
- the canal's walls themselves. The lower one lies 1–2 px below the picture.

### `game-bastions.png`: rejected (B1)

**What it shows.** I derived the camera from the ships: 0.381 px per e, with the centre at (5000, 3600).

- **The two ships** are at their starts, (106, 360) and (1173, 360). They are in ring mode, with arrows pointing up and right, and up and left (start headings 45° and 135°).
- **The middle rock** "klippan-syd" is at (640, 245), as computed.
- **The faint red reach circles of two pushing gravity points:**
  - Skölden-sv: computed rightmost point (106, 665); seen at column 106.
  - Skölden-so: computed leftmost point (1174, 665); seen at 1173.
  - Their colour is `#2a0e07`–`#2d0f07`.
- **The radar** shows the walls, the view's frame and the two ships. By design it draws no pads, zones or gravity points (`Radar.map`).

Nothing in the image is wrong. **What it is for is not in it:**

| Object | Where it would be drawn | In the picture? |
|---|---|---|
| Pad "platta-sv" (2000, 2020) | about (−504, 963) | no |
| No-fire zone "freden-sv", nearest edge at x 2831 | column −187 | no |
| Gravity point cores, x 1600–2400 and 7600–8400 | columns −352 to −51, and 1331 to 1632 | no |

The other three bases are farther away still. See B1.

## One line per image

"Unchanged" means byte-identical to the render of `84c3810`. I reviewed those images there, and at the W4 gate. I measured all 24 images:

- **Size:** 1280 × 720, except `lab-dense` and `lab-start-dense` (2560 × 1440) and the five chain images `chain`, `screen`, `world`, `norings` and `distorted` (640 × 360).
- **Alpha:** 255 in every pixel of every image.
- **Right way up:** checked by eye for the five game images; the others are unchanged.

| Image | Reference? | Verdict | Reason |
|---|---|---|---|
| `game-setup.png` | yes, changes | **Approved** | Four "bomber" rows added; every other row is the old pixels. |
| `game-split.png` | yes, changes | **Approved** | Two display lines added in each pane; nothing else changed. |
| `game-shared.png` | yes, changes | **Approved** | The same, in the shared pane. |
| `game-race.png` | no, new | **Approved** | The race display, the next gate, the gate marks on the radar and the arrow toward the gate, all where they belong. Partial coverage: N1, N3. |
| `game-bastions.png` | no, new | **Rejected** | Shows no pad, no zone and no gravity core (B1). |
| `game-menu.png` | yes | Approved | Unchanged and equal to its reference. |
| `game-pause.png` | yes | Approved | Unchanged and equal to its reference. |
| `lab-screen.png` | yes | Approved | Unchanged and equal to its reference (`c3513904…`). |
| `lab.png`, `lab-wide.png`, `lab-start.png` | yes | Approved | Unchanged and equal to their references. |
| `chain.png`, `screen.png`, `world.png` | yes | Approved | Unchanged and equal to their references. |
| `norings.png`, `distorted.png`, `lab-dense.png`, `lab-start-dense.png`, `lab-liftoff.png`, `lab-object-before.png`, `lab-object.png`, `lab-failure.png`, `lab-blast.png`, `lab-blast-flat.png` | no | Approved | Unchanged. My W4 judgements stand. |

## Checklist (chapters 8, 14 and 16), for the five game images

| Question | Result |
|---|---|
| Right way up, complete, no black or broken areas | Yes, in all five. Each radar matches its level's layout. |
| Own ship and its heading visible (FX_R08.10) | **Split and shared:** unchanged from W4. **Race and bastions:** each ship is in ring mode, with an arrow along its nose. None of the five is at the least zoom of its level: Kanalen 1600, Bastionerna 2400 e. |
| Players and teams told apart by colour and shape (FX_R14.19) | **Bastions:** green hollow against yellow filled, which is weak at ring size (W3 N3). The race has one ship. Two new colour-only cases are in B2 and N5. |
| Ships and shots above particles and smoke (FX_R14.17) | **In these frames:** no particles or smoke. **In general:** level marks and gates are drawn *after* ships and shots (B2). In `game-race.png`, the gate line covers the predicted path at (1228, 360). |
| Interface undistorted when the world is distorted (FX_R14.03) | No wave in any of the five. `RenderChainTest` passed. |
| Text whole, inside the image, readable | Yes. The race display line is whole, and all seven display lines are inside the 230 px block width. |

## Findings

| Finding | Severity |
|---|---|
| B1. `game-bastions.png` does not show what it is for | Defect (*Brist*) |
| B2. Pads, zones, gravity points and gates are drawn over ships and shots | Defect (*Brist*) |
| N1. N4 of `bilder-lab-screen.md` is partly answered; what is still missing | Note |
| N2. No test compares `game-race.png` | Note |
| N3. `game-race.png` hangs on 1.4 px | Note |
| N4. A no-fire zone and a current differ only in how light their grey is | Note |
| N5. The arrow toward the next gate has player 3's colour and the rival arrow's shape | Note |
| N6. The display is two lines taller (W4 N2 and N3 updated) | Note |
| N7. The game images read the shipped level files | Note |
| N8. A pushing point's reach is barely visible, and one dash of it is brighter | Note |

### B1. `game-bastions.png` does not show what it is for (Defect)

- **What:** `fb11651` says the image shows "pads, pushing gravity points and no-fire zones". At 1.5 s after the start, the shared camera frames the two ships at their starts and the southern middle rock. Every base lies outside the picture (table above). What the image does show of W5 is the reach circles of two pushing points, 15 % strong.
- **Why it matters:**
  - This image was to answer N4 of my last review. Without it, no probe image shows a pad, a zone's outline or a gravity core.
  - So I cannot judge from any image whether a pad, its service marks, a no-fire zone and a pushing point can be told apart and read (FX_R07.03.03, FX_R07.03.08, FX_R07.03.09, FX_R07.08).
  - A reference of this frame would guard almost nothing of what it is named for.
- **Action:**
  - Pick a frame that holds a base. For example, a ship that has flown to or starts on a pad, or a split pane zoomed out toward the level's widest view.
  - Fix B2 first. Otherwise the new reference will lock in a landed ship covered by its pad's marks.
  - Then render again for review.

### B2. Pads, zones, gravity points and gates are drawn over ships and shots (Defect)

- **What:** `GameView.pane` adds `LevelMarks.add` (line 553) and `addGates` (line 554) after `GameScene.build` (line 541). The last things `GameScene.build` adds are the shots and the ships (`GameScene.java` lines 62–98). A `DrawList` is drawn in order: "later shapes cover earlier ones" (`DrawList.java` line 8). So every pad line and service mark, zone outline and cross, gravity disc, gate and chevron lies on top of the ships and shots.
- **Seen in a scratch render, not in a committed image.** I copied the export of `4cc48b6` to a scratch directory outside the repository and moved three start points:
  - Bastionerna's first start onto pad "platta-sv", at (2000, 2026), heading 90°;
  - its second to (3000, 2300);
  - Kanalen's first to (1349, 6300).

  Then I rendered the probe there.
  - **On the pad,** the landed ship (ring mode, near (123, 485)) has two 5 × 5 squares drawn over its wings. The left is yellow `#ffffc3`, x 116–120, the fuel mark; the right is green `#73ffb5`, x 126–130, the repair mark. Both are at rows 479–484. The pad's white top line (row 492) crosses its ring and tail. The marks sit 10 px above the pad (`LevelMarks.java` line 170), in screen pixels, so they fall on a landed ship at any ordinary zoom.
  - **At the gate,** the gate's full-strength white line (column 641) runs through the middle of the ship's hull. Beside the line, at (640, 360), the hull is `#3e965b`; on the line, at (641, 360), it is `#ffffff`.
- **Why it matters:**
  - Landing on a pad to refuel, repair or change equipment is W5's main new action. The ship stays there while it is served.
  - The marks use the player colours: fuel is `FLAME`, player 2's yellow; repair is `SHIP`, player 1's green (`LevelMarks.java` lines 173–174; `PlayerLook.COLOURS`, line 15). So player 1's ship on a pad wears a patch of player 2's colour. That works against FX_R14.19 and the own ship's readability (FX_R08.10).
  - FX_R14.17 names particles and smoke. A 5 px dot in `FLAME` on a ship looks just like one.
  - `GameViewTest.shipsAndShotsAreDrawnAfterEveryParticleFlashAndPuffOfSmoke` uses a level without pads, so it cannot catch this.
- **Action:** add the level's marks and gates before the ships and shots, for example right after the walls. Add a test on a level with a pad that a landed ship's outline comes after the pad's marks.

### N1. N4 of `bilder-lab-screen.md` is partly answered; what is still missing (Note)

**Now seen in an image:**

- the race display "Port 1 av 9   Tid 1.5 s";
- the next gate's line and half its chevron;
- the gate marks on the radar, with the next one larger and white;
- the white edge arrow toward the next gate;
- a current zone's grey edge;
- the faint red reach of a pushing gravity point;
- the display's mass, acceleration, equipment and bombs;
- the setup menu's bomb rows.

**Still in no committed image:**

- **Level objects (B1):**
  - a pad, its service marks, and a team's pad against an open one;
  - any zone's whole outline, and the colour of a damaging zone (red) or a pulling one (sand);
  - a current's arrow;
  - a gravity point's core, and a pulling point (sand). No shipped level has a pulling point.
- **Gates:** a gate that is not the next one, at 0.4 strength in the main view; a whole chevron; the finish line "I mål på … s".
- **Walls:** sharp walls (red) and springy walls (dotted), `e23f9f5`. Only Gruvan has sharp walls. Springy walls are in Gruvan, Brunnen and Kanalen, but are outside the race frame.
- **Edges:** the soft edge's warning "Utanför banan – vänd tillbaka", the wrapping edge, and the `kant-*` walls (N1 of `bilder-lab-screen.md`).
- **Menu values:** "Lopp, först i mål", "jagare, broms" and "jagare, ingen utrustning".
- **English:** no image shows the interface in English (FX_R16.09 is `pågår`). English texts of other lengths, such as "Race, first past the post", are unseen.
- **The editor:** there is no `editor-core` module at `4cc48b6`, so there is no image of it.
- **From W4:**
  - **B3, eight bending fronts:** still no image. The eight-front frame is drawn only to time it (`timing.properties`, `rings=8`). FX_R14.04 is now `pågår`, so it no longer rests on this missing proof.
  - **N4:** an explosion's parts, contact sparks, shield marks and the shake. Still in no image.

### N2. No test compares `game-race.png` (Note)

- **What:** `GameRenderTest` calls `assertMatchesReference` for `game-menu`, `game-setup`, `game-split`, `game-pause` and `game-shared` only (lines 73–104). No test reads the whole golden folder.
- **Why it matters:** an installed `game-race.png` would be compared by nothing.
- **Action:** in a commit of its own, add a test that compares it, named after what it shows. Do the same for the bastions image when one is approved.

### N3. `game-race.png` hangs on 1.4 px (Note)

- **What:** gate 1's middle, where the chevron's tip is and where the edge arrow points, lies 1.4 px above the picture (computed −1.4). So in this frame:
  - the arrow is drawn although most of the gate is in view;
  - only the lower arm of the chevron is in view. One arm does not show the direction.
- **Why it matters:** any change to the camera, the drift or the frame count can remove the arrow or complete the chevron. The image would then change in more than one way, and the next reviewer should know this is why.
- **Related, for play:** a gate (1,100–1,400 e) is longer than the race view is high (about 797 e). A ship passing near one end of a gate sees the line without its chevron, and must rely on the arrow toward the gate.

### N4. A no-fire zone and a current differ only in how light their grey is (Note)

- **What:** at strength 0.35, a no-fire outline is drawn `#585b63` (seen in the scratch render) and a current's outline `#313137` (seen in `game-race.png`). Both are neutral grey. The cross and the arrows that tell them apart are drawn only at the zone's middle.
- **Where:** in `game-race.png` the racer is inside the no-fire zone "startfreden" (0–2000 × 5800–7400). Nothing in the picture says so except the tip of a cross at the top edge. Both zones are larger than the view.
- **Why it matters:** a player may not see that firing is barred, or which edge is which. Derived from the colours and the scratch render; to be judged in play.

### N5. The arrow toward the next gate has player 3's colour and the rival arrow's shape (Note)

- **What:** the gate arrow is `Palette.LIGHT` (`Radar.java` line 68). That is player 3's colour (`PlayerLook.COLOURS`). In a race the nearest rival also gets an arrow of the same shape in its own colour (line 73).
- **Why it matters:** in a race with a third player, two white arrows can mean "the next gate" or "player 3". The open pad's line and the equipment mark are also `LIGHT`.
- **Checked how:** derived from the code; not rendered.

### N6. The display is two lines taller (W4 N2 and N3 updated) (Note)

- **What:** each block is now seven lines (rows 14–135 at 720 px), and up to nine when outside the field and under protection.
- **Where it can matter:**
  - With four players in a 640 × 360 quarter pane, a block covers about 39 % of the pane's height on its left side.
  - The strip along the left edge where an edge arrow lands under the text grows from rows ≤ 100 to ≤ 136. That is W4 N2.
- **Checked how:** measured in the images; four-player panes not rendered.

### N7. The game images read the shipped level files (Note)

- **What:** `RenderProbe.openGame` reads `assets/` as the game does. Any change to Tvillingarna, Grottan, Bastionerna or Kanalen changes a reference.
- **Why it matters:** W5 is the wave where levels get edited. A changed game image may be a level change rather than a drawing change, and the review must check which.

### N8. A pushing point's reach is barely visible, and one dash of it is brighter (Note)

- **What:** in `game-bastions.png` the reach circles are `#2a0e07`–`#2d0f07`, about 16 % of `EMBER`. They are hard to see at 1× and are the only W5 mark in that frame.
- **The dash:** a 13 px dash at x 106, rows 651–663, is `#6e2611`, about 2.5 times as bright. The circle's 0° point is computed at row 665. One of its 240 segments (radius 610 px) is 16 px long. So the dash is probably the first segment drawn twice where the outline closes. I have not traced it in `DrawListPainter`.
- **Action:** none for these images. The reach is meant to be faint (`LevelMarks.REACH`); whether a player notices it is for the playtest.

## What I checked

**Run:**

- `caffeinate -dimsu ./gradlew :client-gdx:renderProbe --rerun` in the repository at `4cc48b6`, clean tree, exit code 0 (22:57). 24 images were written.
- `git archive 4cc48b6` into a scratch directory, then the same render there, exit code 0. All 24 SHA-256 sums are equal to the repository's.
- In that export, `./gradlew :client-gdx:renderTest --rerun --continue`: 30 tests, 3 failed (counts above).
- `git archive 84c3810` into a scratch directory, and the same render there. I compared all images by SHA-256.
- The scratch render for B2 and N4: a copy of the `4cc48b6` export with three start points moved (B2). It is not a candidate reference.
- The log's "levels/flyglabb.json: the file is missing" and the "ljud" lines appear in every render. They are the intended failure scene (`lab-failure.png`) and the probe's missing audio device.

**Measured** with my own Java programs, outside the repository:

- pixel differences by region, and band-by-band comparisons with shifted rows;
- alpha and size of the five game images;
- the colours of the marks, outlines, arcs and display text;
- the positions computed from the level files and `Radar.java`, `GameView.java` and `LevelMarks.java`, against the image.

**Looked at:**

- all five game images, new and old, at full size;
- enlargements: the setup rows (3×); the display blocks (4×); the race radar (5×); the gate, arrow and cross (4–10×); the bastions radar (5×) and ships (8×); the reach arc (3× and 10×);
- the scratch images, with the landed ship (10×) and the ship in the gate (12×).

**Read:**

- the diffs of `058ced9`, `4cc48b6`, `fb11651` and `e23f9f5`;
- `DuelSetup.java` (diff), `GameView.java` lines 455–710, `GameScene.java` lines 25–100, `LevelMarks.java`, `Radar.java`, `HudPainter.java`;
- `DrawListPainter.java` lines 54–99, `DrawList.java` line 8, `Palette.java`, `PlayerLook.java` line 15;
- `RenderProbe.java` lines 380–550, `GameRenderTest.java` lines 70–105, `GameData.java` lines 28–42;
- `sv.json` and `en.json` (the display and setup keys);
- `fighter.json`, `bomb.json`, the level files of Bastionerna and Kanalen, and the special walls and objects of all eleven levels;
- the ADR 0056 and 0060 addenda, ADR 0054 line 44;
- the W5 part of `genomforandeplan.md`;
- the requirements FX_R03.05, FX_R03.07, FX_R07.03.03/.08/.09/.10, FX_R07.05, FX_R07.06, FX_R07.08, FX_R08.10, FX_R08.14, FX_R09.01.02, FX_R09.05, FX_R14.04, FX_R14.19, FX_R16.04 and FX_R16.09;
- my reports `W4/bilder.md`, `W4/bilder-runda-2.md`, `W4/bilder-lab-screen.md` and `W5/bilder-lab-screen.md`.

**Assumed, not checked:** that the probe renders the same on other `macos-aarch64` machines.

**Not done:** I did not run `check` or `run`. I changed no file in the repository except this report, copied no image into the golden folder, and made no commit.

## What a person must see in play

A still image cannot show motion, and the probe shows none of the following.

1. **Land on a pad** in a duel on Bastionerna:
   - Can you see your ship, its colour and its nose while the fuel and repair marks sit on it (B2)?
   - Can you tell the pad, the no-fire zone and the red pushing core apart at a glance?
   - Can you see where the no-fire zone ends (N4)?
2. **Fly Kanalen:**
   - Do the gates read: which one is next, which way to pass, and the chevron when you are near one end of a gate (N3)?
   - Do you notice the currents' edges, and that you start inside a no-fire zone (N4)?
   - Does the arrow toward the next gate help?
   - With three players, can you tell the white gate arrow from player 3's arrow (N5)?
3. **The display:**
   - Is "Massa … Acceleration …" useful when you load bombs or swap equipment, and does it change when a pad swaps your equipment?
   - Is seven lines too much in four-player quarter panes (N6)?
4. **The setup menu:** step through "Läge" (Duell, Lopp, Lopp, först i mål), the equipment (efterbrännare, broms, ingen) and the bombs (0–4). Check that each value reads whole.
5. **English:** switch the language in the settings, and check the menu, the display and the race display for cut or overlapping text.
6. **The points left from earlier reviews:** a field edge with its `kant-*` walls (N1 of `bilder-lab-screen.md`), and W4 N4 (explosions, sparks, shield marks, the shake).
