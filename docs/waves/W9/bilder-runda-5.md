# W9 image review (bildgranskare), round 5: the radar and the map in the cockpit look

Commit `abb42c86` on `main`, "feat(client): the radar a round screen, the map framed with a legend". This round judges the 28 references that change because of it. The reasons are in `docs/adr/0127`. The customer's choice is in `docs/adr/0123`: sketch B "Cockpit" in `docs/waves/W9/utseende-2/`, where the mini-map is a round radar screen (`full/cockpit-battle.png`, `full/cockpit-split.png`). The display (HUD) was approved in round 4 (`bilder-runda-4.md`) and is installed as references in `c4c86e7b`.

## What was done

- **Rendered myself:** `./gradlew :client-gdx:renderProbe --rerun` in the clean, detached worktree of `abb42c86` (`scratchpad/wt-hud2`, `git status` empty), on this Mac (macos-aarch64). Exit code 0. The files were freshly written (time stamps 03:21–03:22).
  - All 88 PNG files and `game-map-bodies.txt` and `layout.txt` are **byte for byte the same** as the lead's `scratchpad/render-radar1/`. Only `timing.properties` and `timing-game.properties` differ, which hold times. The render is repeatable, and the files reviewed here are what the commit draws.
- **Compared all 56 references** with the render (`cmp`). 28 are identical, the menus and `game-team-results.png` among them. Exactly the 28 named below differ. The references on disk are those of round 4: `game-split.png` begins `b8dcaf23`, `game-map.png` begins `f1e7ce14`, as approved there.
- **Measured where they differ** (a small Java program reading both PNGs):
  - **In 24 single-camera images** every changed pixel lies in the box x 528–751, y 520–719 (`game-shared`: x 524–755). The radar's square is x 561–719, y 551–709. Outside the square, with 4–6 px to spare, no pixel changes by more than 6 to 16 per channel. That is the glow round the new rim. The display, the world and the edge arrows are unchanged.
  - **In the two split-screen images** (`game-split`, `game-mission-together`) the changes lie in two such boxes, one round each pane's radar (x 204–436 and 844–1075 in `game-split`), and nowhere else.
  - **In the two map images** (`game-map`, `game-door-map`) the whole picture changes. That is intended: `MapView.field` now fits the field above the room the legend keeps (`MapLook.below`), so every mark moves. In `game-map` the field keeps its scale and moves 18 px up (outline top from y 84 to 66). In `game-door-map` it is fitted by height now and is 6 % smaller (1112 → 1048 px wide). The same marks are on the map as before: in `game-map` two bodies, the platform, the goal and the own place; in `game-door-map` the body, the two door lines, the goal and the own place.
  - **The displays in the map images:** in an amplified difference of the panel (x 0–540, y 0–230), the only changes are the map frame's line across it (B2), its glow, and the field's faint outline moving under the panel's ground. The panel's own texts and dials are unchanged.
- **Looked:** at each old and new image as a whole picture, at sketch B, and at enlarged crops (2× to 8×):
  - every radar, new, in four 2× montages, and seven radars old against new;
  - both radars of `game-split` and `game-mission-together`, old and new, the latter's right one faded;
  - the legend of both maps at 4×;
  - the map frame where it meets player 1's panel, at 3× to 8×.
- **Measured contrast** of the legend's texts against their ground, with the brightest pixel of the text and the darkest of the ground, as in round 4: name "KARTA" (`SOLID`, heading face) 6.4 : 1; "Kropp", "Vägg", "Mål", "Du" (white, body face) 13.8 to 14.0 : 1. The same in both map images.
- **Measured** the legend's glyphs: the name's capitals stand at y 692–702 (11 px), the words' capitals at 692–699 (8 px). Nothing in it is cut, and no item touches another (gaps of about 16 px).
- **Read:**
  - `docs/adr/0127`.
  - `Radar.java` at `abb42c86`: `map` (the fit by the diagonal, `FILL` 0.9; the fade; the marks, unchanged) and the new `screen` (plate, two rings at a third and two thirds, cross, the sweep from `view.tick()`, twelve lines, the rim in `SOLID`, 36 marks inside it, every third longer).
  - `MapLook.java` (the frame 8 px out, the legend's sizes 0.9 and 0.8, its rows), `MapView.java` (`field`, `build`), the map branch of `GameView.java:1109–1155`, and `HudLook.joined`.
  - `PlayerLook.COLOURS`: player 1 is `MINT`.
  - `docs/krav/krav.yaml`: FX_R08.14, FX_R16.08, FX_R16.16, FX_R16.20, FX_R14.19, FX_R08.10.

## The 28 renders, one line each

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `editor-testplay.png` | approved | The round screen with rim, marks, rings, cross and sweep. Inside it the level's outline, the pane's frame, and the two ships (mint and yellow). Nothing else in the picture changed. | `667616a4d92073fc8dd4dc7bc9441e48db7a2c9ecafa65de2ca212a6acc1d408` |
| `game-atmosphere.png` | approved | The big planet of the world passes behind the plate and shows faintly through it, as through the old square. The radar's body and ships are clear on the plate. | `8639668f809bda684f2629a63b6685646c2c24b2d5791eb3a2f5c1afca9f1781` |
| `game-ball.png` | approved | The wide field with both goals (red and blue rings), the platforms, a white mark and the ships, all inside the rim. | `aa215355c27bd7bfc683001e4f6c1cd5e5044f483ace4a4027b13431c89e8ffe` |
| `game-battle.png` | approved | Four bodies and four ships (two red, mint, yellow), as before, now smaller (N12). Matches sketch B's radar but for the points in N13. | `c000dc8c11736f6995a1d223fe51f7194504aeb08be89d920cafdea81f1b31b4` |
| `game-classes.png` | approved | Four ships, four colours, in the pane's frame in the lower left of the field. Apart, though closer than before (N12). | `164299f6471ac71555f2ce2cd1a105c540597a9148b1be990e3f3f4cffb94cb9` |
| `game-collect.png` | approved | Square field: three bodies, six crystals, both bases and the ships. All there as in the old radar. | `6717d5d23af1d62a3e77e07cd50891f2ecd7d36b5106b0e5963934a9a409329f` |
| `game-crew.png` | approved | Bodies, the two red discs and the ships inside the rim. The three displays unchanged. | `f69a664bac68fc1588a298dfbb21e4a44a7d517e2b5ef182e5f3566fad2404f5` |
| `game-door-map.png` | **rejected** | The legend is whole and readable (6.4 and 13.8 : 1). The field is framed. But the frame runs across player 1's display: its top line through "FART 0", its left side through "målrutan" twice and through the energy dial. B2. | `b8bdac3cfee12dcd62354110d44b6ea72baa1f8ee86925f2b5624dbebe4fc163` |
| `game-door.png` | approved | The radar only; doors and display unchanged. | `6a58ecf91a6e0f055ab9388aaa15c64380b8da771cac622a65b404afffb03fe5` |
| `game-enemies.png` | approved | Square field, six ships in the pane's frame, each colour apart. | `7d2ab47bee188eaa2199d1c25c9371baff32da52b39d515a37b8676cb68489d7` |
| `game-flag.png` | approved | Bodies, both bases and the ships, all inside the rim. | `7f26b538716d713b506b1f7b707b53d0d8c9c78f425a97153f503596001f8b20` |
| `game-hold.png` | approved | The planet with its zone ring and the ships, clear on the plate. | `fe06743d2ba97ab7aedf4e3b569c8c41f2657c35e330db6d5bebb4fc47b0c20f` |
| `game-map.png` | **rejected** | The legend is whole and readable. The field is framed and the marks are as before. But the frame's top line crosses both dials and the foot of "Kanon (energi)", and its left side touches the "L" of "Liv 99" and the tip of ">". B2. | `b189236d43ff21e633fb693cac82d7deaa9ec8e0fc7d201ca57c88921a71ec35` |
| `game-marks.png` | approved | Square field, the ships and the marks in the pane's frame, apart. | `91b223ca87aeba5be29af3b723c09ee76e639e39682c0a4a33fc7979ad59748a` |
| `game-mission-together.png` | approved | Two round screens. The left at full strength with the ring of yellow goals round the body. The right faded to a quarter while a ship is under it, rim and sweep included, as in the old reference. | `6375dd67dc7c137a2fca4884d4b281ad922276d0dc6cc0f76535449a012d8b0f` |
| `game-mother-combat.png` | approved | The mother ship's red mark and the mint and yellow ships, clear on the plate. | `d69c5037f5f6ce3b78b3e2e0f5084498de17ae42e7bf3fb2ad1b7f5041ac0555` |
| `game-mother.png` | approved | The same at full strength. | `6e55a38a72fd90b9b3adf00a078ca3bc01f407e8b733117a840f4f9f198e549b` |
| `game-objects.png` | approved | Loose objects as grey dots and the ships, all inside the rim. | `95183ea69615f20db1be654ee1772b295e082e4472b162def2db26eeba57c991` |
| `game-race.png` | approved | The maze's walls in `SOLID`, the loose objects as grey dots, the next gate as the larger white mark beside the mint ship. All of the level inside the rim. | `259139814f990dfb7936a9ea71a9fab420e0b78f181a912f59cca78b994bae79` |
| `game-shared.png` | approved | The walls, both ships at the bottom corners, inside the rim. | `f0085eec8c1ae1d4a15e61e79fe489df832f5cc13444fad92ca12abd465b2db6` |
| `game-shield-parts.png` | approved | Four ships in the pane's frame. The display's shield arcs unchanged. | `fbb6eea988a5e1316b2d7507c8d598c79bbae57804e7407bb285c20a3adf9320` |
| `game-shield.png` | approved | As `game-shield-parts`. | `41206678681ece5df67de48a57801d7929aa5e94cd7f4540e1e9aa3a5957cd3e` |
| `game-split.png` | approved | One round screen per pane. Each shows the same field, and its own ship in the small frame of what its pane shows. Nothing outside the two radars changed. | `e20742dea6a582e34c080551bb37defc32b5f4bc733b0fe151e67ffb563abf1f` |
| `game-tether.png` | approved | Two ships in the pane's frame. | `68f994f93c58b67fc7564ccad7f3d68c55fe7df50345ef43579d4c72645fde57` |
| `game-tutorial.png` | approved | The wide field: two bodies, the platform, the ship and the goal at its left end. The 722 px panel unchanged. | `2601144516babd04d758c43f49e7c8ed46a9edded3f04745ad43a9916d1c650b` |
| `game-waves.png` | approved | The planet of the world passes behind the plate. The body, the three red ships and the two players are clear on it. | `2b721702e5ad4240a60f13c69cf0f50cac1a09dda47bab2fab448ea9e9babb41` |
| `game-wormhole.png` | approved | The body and both ships inside the rim. | `241be494856872e26dd1608f62a33ad6bcd3df007de31bcb939f4f37bbf90a7d` |
| `game-worn.png` | approved | The worn wall's marks and both ships in the pane's frame. | `3dd5e164a12d96d8fbe016cc4d6a89ce913a6729641c68e8f024769e0380863e` |

The approved files are the lead's `scratchpad/render-radar1/`, which my render reproduced exactly. The 26 approved can be installed in a `golden` commit with the SHA-256 above. `game-map.png` and `game-door-map.png` wait for B2.

## Checked in all 28

- **Whole, right way up, no black or broken areas:** yes in all 28.
- **The round screen of `0127`,** in all 26 images with a radar (two radars in the split images):
  - The plate is a dark disc filling the square.
  - There are two faint rings and a faint cross.
  - The sweep is a brighter mint line from the middle to the rim, with a fan of fainter lines behind it on the counter-clockwise side, which is behind it when it turns clockwise.
  - The rim is a circle in `SOLID`, with 36 marks inside it and every third longer.
  - The plate, rim and sweep fade together when the radar fades (`game-mission-together`, right pane).
- **The level inside the rim:** in every image the field's outline and every mark lie inside the rim and clear of its marks.
- **The marks are those of the old radar:** I compared seven radars old and new (`game-race`, `game-shared`, `game-flag`, `game-mother-combat`, `game-collect`, `game-tutorial`, `game-battle`) and the split images. I found every body, wall, loose object, base, zone, gate, goal, mother ship's mark and ship in both. The marks are drawn over the sweep, so the sweep hides none of them.
- **Ships told apart:** each ship's mark is in its player's colour, as before. In the panes with four ships (`game-classes`, `game-enemies`, `game-shield`) the marks stand apart. Own ship: see N11.
- **The world and the display:** nothing outside the radar's box changed in the 26 radar images. In the two map images the display is unchanged apart from the frame's line crossing it (B2).
- **The map's legend** (`game-map`, `game-door-map`):
  - It stands centred at the bottom: "KARTA" in the headings' face and `SOLID`, then a filled disc "Kropp", a line "Vägg", a yellow ring "Mål", a ring with a dot in the player's mint "Du".
  - Each mark is as the map draws it.
  - All text is whole, inside the picture, and clear of the frame: the frame's bottom is at y 625 and 656, the legend at y 691–705.
  - Contrast is 6.4 : 1 and higher.
- **Repeatable:** the sweep is turned by the match's tick, and two renders of the same commit are byte-identical.

## Findings

### B2. The map's frame is drawn across player 1's display. **Brist**

- **What:** the rounded frame round the field (`MapLook.draw`, `MapLook.java:98–106`) stands 8 px out from the field. Where the field lies under player 1's panel, the frame is drawn **over** the panel's ground, at full strength. Its lines run through the dials and next to and across the panel's texts. Measured in the render:
  - **`game-map.png`:**
    - The frame's top edge is at y ≈ 57–59. Inside the panel (x 36–532) it crosses both dials' outer rings near their tops, and runs along the foot of "Kanon (energi)" (y 49–59).
    - Its left edge is at x 27–28, from y ≈ 66 down. It tints the foot of the "L" in "Liv 99" (pixels (27–28, 148–149)) and lies on the tip of the ">" in "> Steg 1 av 6" (y 163–164). It runs 1 px beside the "[" of "[ ] Vrid och skjut".
  - **`game-door-map.png`:**
    - The frame's top edge is at y 27–28 and passes through the header's "FART 0" (glyphs at x 239–294, y 26–31).
    - Its left edge is at x 107. It crosses the outer ring of the energy dial, goes through the "å" of "målrutan" on both mission lines (e.g. (107, 175) between the letter's columns), and passes through "minut" on the line below.
  - In the old references the field's thin outline lies **under** the panel's ground, dimmed (round 4 accepted that). The new frame is in the display's line list, after the grounds (`0127`: "Their lines come after the displays' grounds"), so it is on top.
- **Why it matters:**
  - The review asks that nothing in the interface overlaps a text.
  - FX_R16.20 asks that text drawn over the game has a ground that keeps it readable over everything drawn under it. Here a bright line is drawn *between* the ground and the text, which defeats the ground.
  - The texts can still be read letter by letter, but a line through "FART 0" and through a mission line is the overlap round 4 kept the display free of.
- **What must change:** no line of the map's frame or legend may be drawn over a display's panel. Any of these would do:
  - draw the frame before the displays' grounds, so a panel covers it as it covers the field;
  - fit the field and its frame clear of the panels' rectangles;
  - leave out the part of the frame that a panel covers.

  Then render again. I will check `game-map.png` and `game-door-map.png` at the panel's edge, enlarged, and the legend again.

### N11. On the radar the own ship is told only by its colour and its pane's frame. **Notering**

- **What:**
  - Every ship's mark is the same square, 4 px at this size, in its player's colour (`Radar.java`, the last loop of `map`). The own ship is not larger or ringed, unlike on the map. In a split pane it is found by the small frame of what that pane shows (`game-split`). In a shared pane that frame holds every player.
  - Player 1's colour is `MINT`, and the sweep is drawn in `MINT` too (`0127`, "as in the sketch"). In `game-battle`, `game-race` and `game-classes` the mint ship stands beside or inside a mint fan, depending on where the sweep is.
- **Why it matters:** this is unchanged from the old radar, and `0127` does not change it. FX_R08.14 does not ask for the own ship to stand out. But the lead asked whether the own ship is clearly marked. In a still it is found by its colour. Whether player 1 finds their own mark at a glance while a mint sweep passes is for a person in play.

### N12. The level is smaller on the radar, wide levels too. **Notering**

- **What:** `0127` says a square level is drawn smaller and a wide one "about as wide".
  - Measured: a square level shrinks to about two thirds (`game-race`, about 160 → 108 px wide).
  - A 3 : 2 level shrinks to three quarters (`game-battle`'s outline, 159 → 119 px, x 560–719 → 580–699).
  - Only a level much wider than 3 : 2 is about as wide as before.
  - The marks keep their size, so groups of ships stand closer (`game-classes`, `game-enemies`).
- **Why it matters:** nothing is lost or merged in these pictures. The ADR's wording overstates how wide a wide level stays. Whether the smaller map still reads at a glance is for a person.

### N13. Where the radar differs from sketch B. **Notering (for the customer)**

- **What:** compared with `full/cockpit-battle.png`:
  - the rim is a thin line, where the sketch has a broad bright ring;
  - the 36 marks stand inside the rim, where the sketch has them outside it;
  - there is no "RADAR" label above it;
  - the trail is a fan of fine lines, where the sketch's is a fuller wedge;
  - the radius is about 79 px, the sketch's about 84 px.
  - The level's outline and the pane's frame are drawn as in the sketch.
- **Why it matters:** these are choices of look. `0127` does not ask for the sketch's details. Whether it is what the customer chose, and whether it is pretty, is the customer's call.

### N14. The legend's words stand a little high, and it names four marks. **Notering**

- **What:**
  - The words' capitals stand at y 692–699 and the name's at 692–702. Their tops are aligned, not their baselines, so the words sit 3 px higher than "KARTA" and a little above their marks' centres (y ≈ 698).
  - The legend names a body, a wall, a goal and the own place, as `0127` says. The map also draws other ships (smaller dots), orbits (faint grey rings) and doors (drawn as walls). The legend does not explain those, and neither picture shows an orbit or another ship.
- **Why it matters:** none of this is an error against `0127`. The alignment is a detail of the look for the customer. Whether the four words are enough is for the customer, given FX_R16.08's "kroppar, banor, mål och den egna positionen".

### N15. No picture shows the legend wrapped, in English, or in a split or low pane. **Notering**

- **What:** `0127` puts the legend's items on more rows when the pane is too narrow. Both map pictures are 1280 × 720, Swedish, at 100 % text, with one row. No reference shows the map in a split pane, in English ("Map Body Wall Goal You"), at a larger text size, or at 1024 × 640. Nor does any show the radar at a low height, where its marks are only a few pixels.
- **Why it matters:** this extends round 4's N3. `RadarAndMapLookTest` checks that the legend stands under the field. I have not seen it drawn wrapped. A person, or a probe image, should look at one.

### N16. The map's field lies partly under the display. **Notering**

- **What:**
  - In `game-map.png` the field now begins at y 66 instead of 84. So 18 px more of its top left lies under player 1's panel (x 36–532, y 66–201).
  - In `game-door-map.png` the field's top left (x 116–294, y 36–219) lies under it, as before.
  - The panel's ground dims what is under it. Neither level has a mark there.
- **Why it matters:** this was so before this commit. A body or goal in that corner of a level would be hard to see on the map. A fix for B2 that fits the field clear of the panels would answer this too.

### Motion

The sweep turns once in four seconds of the match. I cannot judge motion: whether it is calm or restless, and whether the fade in and out of the round screen as a ship passes under it is pleasant, is for a person in play.

## Round 4's open notes

- **N3** stands and is extended by N15.
- **N8** is met for this round: the files are rendered from commit `abb42c86` in a clean worktree, and the SHA-256 values above are of that render.
- **N2, N4, N5, N6, N7, N9 and N10** are about the display. None of the 28 pictures changes the display outside the radar's box, nor in the map images outside B2's line. They are not judged again here and stand as round 4 left them.

## What only a person can judge

- Whether the round radar and the framed map look good, and are what the customer chose in sketch B (FX_R16.16, `grindrapport.md`, N13).
- Whether the radar reads at a glance in play: the own ship among the others with a mint sweep passing (N11), and the smaller map of a square level (N12).
- The sweep's turning and the radar's fading, which are motion.
- The legend wrapped, in English, in a split pane or a low window (N15).

## Verdict

26 of the 28 new renders are approved for installation, with the SHA-256 values in the table: every image whose only change is the radar. The radar is a round screen as `0127` says. It has the plate, two rings, a cross, a sweep, and a rim with marks. The whole level and all of its marks are inside the rim, and nothing else in those pictures changed.

`game-map.png` and `game-door-map.png` are rejected for B2. Their legend is whole and readable, and the field is framed. But the frame is drawn over player 1's display, through its dials, "FART 0" and the mission lines. Render them again after the fix and have them reviewed.

No Hinder.

## Re-review, 2026-12-20: commit `b139f6ae` (B2)

`b139f6ae` ("fix(client): the map's frame under the displays' grounds") answers B2. The reasons are in the addendum at the end of `docs/adr/0127`.

- `MapLook.draw` now puts the frame in the first list, the grounds' place (`MapLook.java`, the new `under` list).
- `GameView` joins the map's drawing *before* the displays' (`HudLook.joined(MapLook.draw(…), HudLook.draw(…))`). So the frame is drawn first and the panels' grounds go over it.
- The legend's marks stay in the lines' place.

The 26 radar images approved above were installed in `ed117fe7`.

### What was done

- **Rendered myself:** `./gradlew :client-gdx:renderProbe --rerun` in the clean worktree `scratchpad/wt-hud2`, detached at `b139f6ae` with `git status` empty. Exit code 0, files freshly written (03:37).
  - My render is byte for byte the same as the lead's `scratchpad/render-map2/` in every file but the two `timing*.properties`.
- **Compared all 56 references** on `main` (now including `ed117fe7`) with my render. 54 are identical. Exactly `game-map.png` and `game-door-map.png` differ.
  - I also checked the 26 installed references against round 5's render (`render-radar1`): all 26 are identical, so the installed files are the ones approved above.
- **Measured what the fix changed** against round 5's rejected renders (`render-radar1`):
  - `game-map.png`: all changes lie in x 0–565, y 6–237, round player 1's panel. Outside the panel's rectangle (x 0–540, y 0–230) no pixel changes by more than 1 per channel.
  - `game-door-map.png`: all changes lie in x 58–329, y 0–245. Outside x 0–300, y 0–230 no pixel changes by more than 2 per channel.
  - Below y 670, where the legend stands, **not one pixel** changed in either image. The field, its marks and the frame outside the panel are as reviewed above.
- **Looked** at both panels' edges enlarged, 3× to 8×, at the same places as B2. I also looked at the legend at 4×.
- **Measured pixels** at the places B2 named, and contrast as before.

### B2 against the pictures

- **`game-map.png`:**
  - The frame's top and left lines no longer show inside the panel at full strength. Under the panel's ground they are a faint line, dimmed like the field's own outline under it. At (27–28, 145) the frame reads `384053`/`3a4155` against the ground's `363a4a` beside it, where round 5 had `2d5f8a`.
  - The dials' rings and "Kanon (energi)" are clear of it.
  - The foot of the "L" in "Liv 99" is white again (`e0e5f4` at (23–28, 149), with no blue tint). So is the tip of ">".
  - Where the panel ends at x 532 the frame continues bright to the right, as before.
- **`game-door-map.png`:**
  - "FART 0" has no line through it. At (250, 27–28) the pixels between the letters' strokes are `5f6576`/`2e3649`, the dimmed frame under the ground. Round 5 had `6185a5`/`2a5b85`.
  - "FART 0" stands at 9.3 : 1 against the darkest ground near it.
  - The left side at x 107 is a faint dimmed line under the panel. The "å" of "målrutan" on both lines and "minut" read as in round 4's reference.
  - The energy dial's ring is clear.
- **The legend** is unchanged and whole: "KARTA" 6.4 : 1, the words 13.8 : 1, nothing cut or overlapping.
- **The panels' texts and dials** are whole in both images, and no line of the interface runs over any of them.

### Verdicts

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `game-door-map.png` | approved | The frame lies under player 1's panel, dimmed like the field. "FART 0", the mission's lines and the dial are clear of it. The legend is whole and readable. | `b62de7dace706bbdc3ef01a2ebf7b03f87323b44cea4e6ed4891425b05b3a3c6` |
| `game-map.png` | approved | The frame lies under the panel. The dials, "Kanon (energi)", "Liv 99" and "> Steg" are clear of it. The legend is whole and readable. | `233ec93613e1e6959fe1c05a72d6bfbca0baa9ac12472a626ed3d69ffb2cc685` |

### Still open

- **B2 is closed** in the pictures.
- **N16 stands.** The field and the frame's top left corner are under the panel. They are dimmed there, not hidden, and neither level has a mark in that corner. Whether the map should be fitted clear of the display is for the customer.
- **N11 to N15 stand** as written above.

### Verdict

Both map renders from `b139f6ae` are approved for installation with the SHA-256 values above. With the 26 installed in `ed117fe7`, all 28 images of this round are approved. No Hinder and no Brist remain from this round.
