# W9 image review (bildgranskare), round 4: the display in the cockpit look

Branch `main`, HEAD `ee0f14b3`, with the display's change **not yet committed**: it is in the working tree (`git diff HEAD` with SHA-256 starting `65791706747d5739`, plus the new files `HudLook.java`, `Strokes.java`, `HudLookTest.java`, `HudLooks.java` and `docs/adr/0126`). This round judges the 29 references that change because of it. The reasons are in `docs/adr/0126`. The customer's choice is in `docs/adr/0123`, and the chosen sketch is sketch B in `docs/waves/W9/utseende-2/`, above all `jamfor-split.png` and `jamfor-battle.png`.

## What was done

- **Rendered myself:** `./gradlew :client-gdx:renderProbe --rerun` in a clean worktree of `ee0f14b3` with the working tree's diff and new files laid on it (in the scratchpad, removed afterwards), on this Mac (macos-aarch64). Exit code 0.
  - My first try copied the tree while it was being edited: `GameView.HUD_GAUGE_LINES` was 4, not 5. That render wrote "Efterbrännare Bomber 4" out as text under the dials as well, and all 37 match images differed from the lead's. I did not judge that render.
  - My second render, from the tree as it stood after that edit, is **byte for byte the same** as the lead's `scratchpad/render-hud1/` in all 88 PNG files. The render is repeatable, and the files reviewed here are what the tree draws.
- **Compared all 56 references** with the render (`cmp`). 27 are identical. Exactly the 29 named here differ. The menus are among the 27 identical ones.
- **Measured where they differ** (a small Java program reading both PNGs):
  - In 20 images every changed pixel lies in the top 260 rows, round the displays. Examples: `game-split` (0,0)–(967,212), `game-door` (0,0)–(327,259), `game-map` (0,0)–(563,243), `game-tutorial` (0,0)–(767,243). In `editor-testplay` they reach y 463, the foot of the test play's panel. The world under and beside the panels is unchanged.
  - The images with four displays in the corners change at the bottom too: `game-classes`, `game-shield`, `game-shield-parts` and `game-crew`.
  - In the team modes (`game-battle`, `game-flag`, `game-collect`, `game-team-results`) the whole picture changes, because the shared camera frames the world anew, clear of the larger rectangles.
  - In `game-team-results`, inside the menu's texts (title and row x 40–420, y 40–140; table x 40–615, y 160–255; key help y 660–690) no pixel changes by more than 22 per channel. That is the dimmed world under the backdrop. The texts themselves did not move.
- **Looked:** at each old and new image as a whole picture, at the two sketches, and at enlarged crops (4× to 20×):
  - a full panel (`game-split` P1, `game-battle` P2, `game-flag` P2);
  - the crowded panels (`game-classes` P2 and Cleo, `game-crew` P1 and Bruno);
  - the shield in directions (`game-shield` and `game-shield-parts` P1 and P2);
  - the ships closest to the panels (`game-battle`, `game-collect`, `game-flag`);
  - the faded ground under a ship (`game-mission-together`);
  - the dial names, the side texts, the load line and the inner numbers, letter by letter.
- **Measured contrast** of each kind of text against its ground, with the brightest pixel of the text and the darkest of the ground. At the standard size (`game-split` P1): dial name 8.5 : 1, inner name (`SOLID`) 5.7 : 1, load line 6.6 : 1, rounds' name 6.4 : 1, body line 15.4 : 1. In the crowded size (`game-classes` P2): 13.2, 6.0, 7.8, 8.6 : 1.
- **Read:**
  - `HudLook.java:46, 64–71, 212`: the panel's width, and the crowded size and when it applies.
  - `HudLook.java:276–293, 357–379, 414–438, 489, 505`: the texts' sizes.
  - `InterfaceFont.java:55–72, 78–110`: a size is rounded to whole pixels, and the letters are placed by `TextMetrics`'s advances.
  - `TextMetrics.java:38, 55, 217–235`: `SIZE` = 15, and the cut "...".
  - `GameMatch.java:642–680`: the test play's panel.
  - `GameView.java:216–222, 1460`: the mission text is typed out.
  - `assets/data/ships/*.json`: each class's most of hull, shield, energy and fuel.
  - `docs/krav/krav.yaml`: FX_R16.01, .15, .16, .17, .20.

## The 29 renders, one line each

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `editor-testplay.png` | **rejected** | Player 1's panel as `0126` says. "INGEN UTRUSTNING" in place of the equipment. The test play's panel "PROVSPEL" is framed, header and rule, its lines whole except for one cut on purpose (N1). Rejected for the dial name "ENERGI", see B1. | `1796450cf0996ec03296cf0e818d7f23eda59b68d8ff40aa80214548f5f628f7` |
| `game-atmosphere.png` | **rejected** | Two full panels, the world unchanged. B1. | `fc589b7ad134da026860fa64382368cf723c7d075c26208201e2ae3ee88e9731` |
| `game-ball.png` | **rejected** | Two panels with the score and time as text. The camera's frame is clear of them. B1. | `7922cfce04267ee22e6e05285d1a903268f2646a61dab434b597104e6cb986d1` |
| `game-battle.png` | **rejected** | As `jamfor-battle.png` B, except for the radar, which this round leaves as it is. The camera frames closer. Player 2's ship at (965, 203) is about 6 px clear of its panel. B1. | `9b133a1274c1a2d2aac0c67e6a8d2b86a61c1abe5ec1cd36c3c280630c8a4e7f` |
| `game-classes.png` | **rejected** | Four crowded panels, in four colours. Player 2's shield 10 of 50 runs red. Cleo's mines are one mark lit and one hollow. In the crowded size letters and digits are lost: "MSSLER 5", and player 1's fuel 180 reads "190". See B1. | `0fd0ba7b6c0f7376531062c8a7ae6ae9f29d3e440bec88de516fc135ec298115` |
| `game-collect.png` | **rejected** | Two panels. Player 2's ship is about 4 px clear of its panel. See N6 on the red ships at the edges. B1. | `0c68df301db4ac002c7c1229aa1ac60abc94b71f6b316adf0d1d95381af4f1b3` |
| `game-crew.png` | **rejected** | Three displays, so crowded. The two players aboard Västra have no dials: header and lines, as `0126` says. Bruno's panel has dials. B1 (crowded). | `acdc9af0f9ed09658075f5f89b32faa50ad3f0128179776ecd559f6a30649db1` |
| `game-door-map.png` | **rejected** | Panel with dials over the map view, the mission's lines whole. B1. | `c318359a5fb9b5df8ee612fdbd831dabc2d98db58cffeadc4cca3ae7daf2f938` |
| `game-door.png` | **rejected** | The same panel over the level. Doors and chevrons unchanged. B1. | `42bd9d1105e68d05872cd2dca2e1fc5e3660977a723c8cd8392f6660a482e4e2` |
| `game-enemies.png` | **rejected** | Two panels, enemies unchanged. B1. | `001ad06e4e5f91c51e73c9e6d786abbfab14ffba32df85f4a5222a3c9078bfc9` |
| `game-flag.png` | **rejected** | Player 2's hull 9 of 100 runs red, its number "9" whole. Player 1's ship at (318, 185) is clear of its panel. B1. | `fe50ac628f177a036126edb875486358de3dd3df6da7eb9f6d44d4d247add48c` |
| `game-hold.png` | **rejected** | Two panels, the planet and its rings unchanged. B1. | `516ab545258d35b4a95a8831ef7946b6ca33cc1c7833c9f7e8cfa83aae40a1a8` |
| `game-map.png` | **rejected** | The panel over the map. The line "… Peka på måltavlan till v" is the mission text part way through being typed out, as in the old reference. It is not cut (N2). Bombs 0 are four hollow marks. B1. | `d97c56a85154bd0c0fd55588ef35c0a42c962a45940926a8a421a95f6171a43f` |
| `game-marks.png` | **rejected** | Two panels. The marks' squares are all clear of them; the red one ends at x 980, and the panel begins at 986. B1. | `e6a8f3c123f16fb8797d91943a82633cbdb4ea1a684878fc201a2bfe256e8cef` |
| `game-mission-together.png` | **rejected** | Split screen, two wide panels (the line about the crystals needs 492 px). Player 2's ship stands on player 1's panel at (320, 151), and the ground there is thinner, so the fade of `0126` is seen. B1. | `0349e7857697fef94339b0749489c4a9c37f79e96fbba82c07b14fe00af6bb56` |
| `game-mother-combat.png` | **rejected** | Player 2's hull 24 runs red, and its shield 0 has no arc. The mother ship's lines are text under the dials. B1. | `6b47562e428d0ac491b56c12f2bcd14ee46fe8ec3aa1599f50f7d44eb9e89225` |
| `game-mother.png` | **rejected** | The same panels at full strength. B1. | `4eb36b8e78a975ceba4c96fb2093cc8e930784e791689b2d32e644421a97f570` |
| `game-objects.png` | **rejected** | Two panels. No object lies under them; the sun, the stones and the turret are unchanged. B1. | `64becae26a301b01aea35d1a28dbbc900a910d137d2197b9e97654d8c15a50d2` |
| `game-race.png` | **rejected** | One panel, "Port 1 av 9 Tid 1.5 s" as text. B1. | `8dda1478547d06315e7ba47c88ff8ca3b9ba391856edebd4c4aaf05eadb6e6be` |
| `game-shared.png` | **rejected** | Two panels in the shared view, the level unchanged. B1. | `de66d792afeb498ce6852b0b9e43484970e98c7dc3fbb0e63696d2996c8701f0` |
| `game-shield-parts.png` | **rejected** | The shield in directions as four arcs. Player 1's front is nearly gone (a short red arc at the top) and its right is shorter, as the probe says. Its number 61 is the mean. Player 2's front and right show no arc. B1, including fuel "190" for 180. | `79db6477c5f8704f6977f8c5470bf96e2307b27a78f13a213043d382d1f166a3` |
| `game-shield.png` | **rejected** | Every ship's shield as four full arcs, the front up. B1, as `game-classes`. | `f79ecfd74f13bd6a113a0f377ae594dd0079c3c12898f5861d6027e8c6719820` |
| `game-split.png` | **rejected** | As `jamfor-split.png` B, except for the radar, and "LIV 3" is a line under the dials rather than in the header (N7). Header, rule, two dials with full rings (the fighter's most is 100 / 50 / 100 / 100), names under them, weapon, equipment, four bomb marks, load line, body line. B1: "ENERGI" reads "ENERG". | `e5e154fb781da9c82b183e0eeb8bd0366fcfaaf1b198d7d994c7cecf89b5b192` |
| `game-team-results.png` | approved | No display under the menu. The world behind is framed anew, as the battle's camera now frames, and the menu's texts are unchanged (no pixel more than 22 per channel, which is the dimmed world under the backdrop). | `e1a8e2a072ac72183d610f88263d345957c56901f888a24ed1986d9e4899d11a` |
| `game-tether.png` | **rejected** | Two panels, the tethers unchanged. B1. | `63d864630f307c8ffb23963b9a241b10e6bf5d68227a863495d8c492748f9df1` |
| `game-tutorial.png` | **rejected** | The panel is 722 px wide, because the step's line is long (N2). All text whole. B1. | `bb285e8b83743e3dd0a133a5b803bd6f385aa1dc4a4caf7e156d5fba5af41606` |
| `game-waves.png` | **rejected** | Two panels, three lines of the mode under the dials. B1. | `479eb3e9d069591d39e12663df0096d8a663efc7f3bcaa30823cf2a9763cb45a` |
| `game-wormhole.png` | **rejected** | Two panels. The trails from the top pass beside them, not under. B1. | `148180f7682bc50b715303842a3c1f5ddd449c51a72445b7735369141377fbef` |
| `game-worn.png` | **rejected** | Two panels, the wall and its dust unchanged. B1. | `a322d1346d0244c49caac6cd728bbd585ab97a21b23004197b184c43f20e4a1e` |

The approved file is the one the lead rendered to `scratchpad/render-hud1/`, which my render reproduced exactly. `game-team-results.png` can be installed in a `golden` commit with the SHA-256 above. The 28 others wait for B1.

## Checked in all 29

- **Whole, right way up, no black or broken areas:** yes in all 29.
- **The look of `0126` and sketch B:**
  - Each display is a rounded panel in its corner, 14 px from the pane's edges, framed in the player's colour.
  - The header has the name in capitals in Audiowide, in the player's colour, the speed at the right, and a rule under them.
  - There are two dials with the outer ring in the player's colour and the inner in `SOLID`, each lit as far as it is full of the class's most. I checked the fighter, defender and scout against `assets/data/ships/`.
  - Each dial's number is in the middle and the inner number under it, and the two names stand under each dial.
  - Weapon, equipment and rounds stand beside the dials, the rounds as marks in the player's colour, hollow when spent. The mass and acceleration are small under the dials, and the other lines are body text below.
  - Panels with dials are 280 px wide (224 crowded), wider when a line needs it. Displays without dials (`game-crew`) are the header and lines.
  - The crowded size (0.8) is used in exactly the panes with three or four displays (`game-classes`, `game-shield`, `game-shield-parts`, `game-crew`). Their body lines keep the text's size.
- **Red under a quarter:** seen on a hull (`game-flag` 9, `game-mother-combat` 24), on a shield (`game-classes` 10 of 50) and on one shield part (`game-shield-parts`). Each red ring is still named under its dial.
- **The dials' lines are not written out again:** in no image does "Skrov … Sköld …" or "Efterbrännare Bomber 4" stand as text as well. That holds for the tree as reviewed, not for my first copy taken mid-edit.
- **Text inside, no overlap:** no text passes a panel's frame or the picture's edge, and no text lies over another. The only cut is the test play's event name with "..." (N1).
- **Contrast:** every kind of text is at least 5.7 : 1 against its ground (above). The problem in B1 is the letters' shape, not their contrast.
- **The world:**
  - In the single-camera images nothing that was visible before is now hidden under the larger panels.
  - The shared camera keeps every ship clear of the panels, by 4 to 6 px at the closest (`game-collect`, `game-battle`).
  - In the single-camera images, ships, shots and the interface are unchanged where the panels are not. Players are still told apart by colour and by their ships' shapes (FX_R14.19), and now also by the panel's frame colour.
- **The radar and the menus:** unchanged, as the round intends. The radar is drawn as before, and in the single-camera images its pixels are unchanged. In the team modes its view follows the camera's new frame. All 27 other references, the menus among them, are byte-identical.

## Findings

### B1. The smallest texts of the display lose letters and digits. **Brist**

- **What:**
  - At the standard size, the dial name **"ENERGI" reads "ENERG"**. The I runs into the G with no blank column between them, so the last letter looks like a B or a G. This is in every image with dials, under the second dial, for example `game-split.png` at (116–152, 110–117). The same word in the weapon's line, "KANON (ENERGI)", which is larger, is whole.
  - In the crowded size it is worse:
    - "MISSILER 5" reads **"MSSLER 5"**, because both I's are gone (`game-classes.png`, `game-shield.png`, `game-shield-parts.png` at about (1175, 75)).
    - Player 1's fuel **180 reads "190"**: the 8 loses its lower left stroke (`game-classes.png` and `game-shield.png` at about (100–120, 72–78); `game-shield-parts.png` the same).
    - The S of "SKROV", "SKÖLD" and "BRÄNSLE" looks like a 9, and "BRÄNSLE" has a gap after N ("BRÄN SLE").
  - Lesser, at the standard size:
    - "KA NON" and "EFT ERBRÄNNARE" are unevenly spaced.
    - In the load line, "Massa13.5" has almost no space, and in "163" the 6 and 3 touch.
- **Where:** the sizes are fractions of the text size, and `InterfaceFont.at` (`:61`) rounds them to whole pixels of `TextMetrics.SIZE` = 15:

  | Text | Fraction | Standard size | Crowded size |
  |---|---|---|---|
  | Dial names (`HudLook.java:432`) | 0.55 | 8 px | 7 px |
  | Rounds' name (`:505`) | 0.5 | 8 px | 6 px |
  | Equipment (`:366`) | 0.56 | 8 px | 7 px |
  | Inner number (`:489`) | 0.6 | 9 px | 7 px |
  | Load line (`:379`) | 0.7 | 11 px | 8 px |

  Audiowide's I is one pixel wide at these sizes. *Assumed, not measured:* `InterfaceFont.place` (`:78–110`) puts each letter at `TextMetrics`'s advance scaled down from 15 px. At 6–8 px the hinted letters are relatively wider than those advances, so neighbours collide.
- **Why it matters:**
  - The bildgranskare's rule is that text is whole and readable.
  - FX_R16.17 asks for the font to be "skarpt i varje textstorlek".
  - FX_R16.01 asks the display to show the fuel. "190" for 180 is a wrong value, not only an ugly one.
  - The dial names are what tells the rings apart when one runs red (`0126`, FX_R16.10), so a name that cannot be read loses that.
- **What must change:** every text of the display must have each letter and digit whole and apart at both sizes. Any of these would do:
  - no heading-face text under about 10 px;
  - the smallest texts (dial names, rounds' name, inner number, load line) in the body face, or at a larger fraction;
  - at small sizes, placing letters by the made font's own advances.

  Then render again. I will check "ENERGI", "MISSILER", "SKÖLD", "BRÄNSLE" and an inner "180" at 1:1 and enlarged, in a standard and a crowded panel.
- **For the images:** the fix changes all 28 pictures with dials, so I do not approve them now (as with B1 in round 3).

### N1. The test play's panel now cuts an event's name. **Notering**

- **What:** `editor-testplay.png`, "3.6 s aldrig-av-sig-s... (för hand)". The old reference showed "aldrig-av-sig-själv (för hand)" whole.
- **Why:** the panel's inside is 16 px narrower than the old backdrop's room (`HudLook.room`, `GameMatch.java:655–656`), and `TextMetrics.fit` cuts with "...". That is the fitting `0126` decides. The full name stands two lines lower ("F8 utlöser: aldrig-av-sig-själv"), so nothing is lost on this screen. A longer name in another test play could be cut with no full copy.

### N2. A mission's panel grows while its text is typed out, and can be wide. **Notering**

- **What:** in `game-map.png` the step's line is part way typed out and the panel is 518 px wide. In `game-tutorial.png` the line is whole and the panel is 722 px wide, 56 % of the window. "Wider if a line of text needs it" (`0126`) means the frame widens letter by letter as the text types.
- **Why it matters:** a frame that grows while you fly may be restless. The old backdrop did the same, but less visibly. I cannot judge motion: a person should see a mission's step text being typed in play.

### N3. No picture shows a low window, larger text or English. **Notering**

- **What:** `0126` makes a pane crowded when it is lower than 680 px, too. No reference is rendered below 720 px, at 150 % text or in English, and none shows a destroyed ship's display. `HudLookTest` and `ScreenFit` cover where those texts stand, but I have not seen them drawn.
- **Why it matters:** B1's lost letters will be worst there. The re-render after B1 should be checked in at least one of these by a person, or by a probe image.

### N4. The team's score stands in each display. **Notering**

- **What:** "Röda 0 - Blå 1" and the time stand in both panels of `game-battle`, `game-flag`, `game-collect`, `game-ball` and `game-hold`. Sketch B puts them once, in a panel at the top middle.
- **Why it matters:** `0126` says so under "Consequences". It is a known step not yet taken, so it is not a fault of this round.

### N5. The fade under a ship is seen in one picture. **Notering**

- **What:** in `game-mission-together.png` player 2's ship stands on player 1's panel at (320, 151). The panel's ground there lets the grid through, while the same place in player 2's panel is dark. That is the W9 review's D1, kept.
- **Why it matters:** how the fade looks when a ship passes behind a panel is motion, for a person in play.

### N6. In `game-collect` two red ships stand at the picture's edges. **Notering**

- **What:** one red bot at (540, 0–28) is cut by the top edge, and one at (738, 692–720) by the bottom.
- **Why it matters:** the old reference has both too, at (535, 0–25) and (743, 700–720), so it is not from this change. The shared camera's room is smaller with the larger panels, so whether it frames all ships often enough is for a person in play.

### N7. Lives stand under the dials, not in the header. **Notering**

- **What:** sketch B has "SPELARE 1 LIV 3 FART 0" in the header. The render has "SPELARE 1 … FART 0" and "Liv 3" as the first body line.
- **Why it matters:** `0126` decides the header as the name and the speed, and lives as body text, so this is the intended difference. Whether it is what the customer chose is the customer's call.

### N8. The review was of an uncommitted, changing tree. **Notering**

- **What:** while I reviewed, `GameView.HUD_GAUGE_LINES` changed from 4 to 5 in the working tree. A copy taken then drew different pictures. The approved SHA-256 above, and those of the next round, hold only for the tree that drew them.
- **Why it matters:** the `golden` commit should install files rendered from the committed code, and the lead should compare their SHA-256 with the approved ones before installing.

## What only a person can judge

- Whether the display now looks thought through and good, and whether it is what the customer chose in sketch B (FX_R16.04, FX_R16.16, `grindrapport.md`). The radar is still to come.
- Whether the dials read at a glance in play: the hull and shield, the energy and fuel, a ring running red, and a shield part worn.
- The crowded panels at a real screen's distance, after B1 is fixed.
- The mission panel widening as its text types (N2), the fade under a passing ship (N5), and whether the shared camera's tighter frame keeps every ship in view (N6).
- A low window, larger text and English, which no picture shows (N3).

## Verdict

1 of the 29 new renders is approved for installation: `game-team-results.png`, with the SHA-256 above. The other 28 show the intended change: the cockpit look of `0126`, as sketch B, with the panels inside the picture, no text overlapping, and the world kept clear. They are rejected until B1 is fixed, because "ENERGI" lacks its I in every one of them and, in the crowded size, letters and a digit are lost ("MSSLER", "190" for 180). Render them again after the fix and have them reviewed. No Hinder.

## Re-review, 2026-12-20: commits `673c9734` and `20fecb5e` (B1)

`673c9734` ("the display's small texts whole and apart, as the review") and `20fecb5e` ("a shield in directions has its number in white") answer B1, and also N1. The reasons are in the addendum of `docs/adr/0126`.

The lead rendered from commit `20fecb5e` in a clean worktree, twice, byte-identical, to `scratchpad/render-hud3/`. I did not render them again myself. The working tree on `main` holds an uncommitted radar change, which is not part of this review.

### What was done

- **Compared** all 56 references with `render-hud3` (`cmp`). The same 29 differ as in round 4, and the other 27 are byte-identical. I also compared `render-hud3` with round 4's `render-hud1`: 50 PNG files are identical, and every image with a display differs.
- **`game-team-results.png` is not byte-identical to the file approved above.**
  - Its SHA-256 is now `2fa9fa44…`, where round 4 approved `e1a8e2a0…`. The panels' heights changed, so the shared camera behind the results frames the world a little differently again.
  - Inside the menu's texts (the same three rectangles as in round 4) no pixel changes by more than 21 per channel against `render-hud1`. That is the dimmed world under the backdrop, so the texts did not move.
  - I therefore judge it again below. Round 4's SHA-256 for it no longer applies.
- **Measured where they differ from round 4:**
  - In the single-camera images only the panels changed. Every changed pixel lies in the top 260 rows, and to y 463 in `editor-testplay`.
  - The four-corner images changed at their bottom panels too.
  - `game-flag` changed in the whole picture: its camera reframed slightly.
- **Looked** at all 29 images whole, and at enlarged crops (4× to 20×):
  - the full panel in `game-split`;
  - the crowded panels in `game-classes` (P1, P2) and `game-crew` (Bruno);
  - the shield in directions in `game-shield-parts` (P1, P2);
  - the test play's panel in `editor-testplay`;
  - the ship on the panel in `game-mission-together`.
- **Measured contrast** of the new texts against their ground, with the brightest pixel of the text and the darkest of the ground:
  - side texts in the body face: weapon 15.3 : 1, mass 6.5 : 1, acceleration 7.7 : 1 (standard); 7.2 and 7.4 : 1 (crowded);
  - dial names: 9.6 : 1, inner names 5.6 : 1 (standard); 5.0 : 1 (crowded).

### B1 against the pictures

- **"ENERGI" is whole**, at both sizes. Each of its six letters stands with a blank column between it and the next (`game-split.png` at about (110–165, 110–118), enlarged 10×).
- **The texts beside the dials are now in the body face, as written:** "Kanon (energi)", "Efterbrännare" or "Ingen utrustning" or "Broms", "Bomber ●●●●", "Massa 13.5", "Acceleration 163". "Missiler 5" is whole (`game-classes.png`, `game-shield.png`, `game-shield-parts.png`). The load line under the dials is gone, as the addendum says.
- **The defender's fuel reads "180"**: the 8 has both lower strokes (`game-classes.png` at about (95–125, 72–82), enlarged 20×). The same holds in `game-shield.png` and `game-shield-parts.png`.
- **The S of "SKROV", "SKÖLD" and "BRÄNSLE" is an S** at the crowded size, no longer a 9.
- **The shield in directions' number is white:** "61" and "25" in `game-shield-parts.png` read clearly over the back's arc that runs under them.
- **N1 is answered:** the test play's panel shows "3.6 s aldrig-av-sig-själv (för hand)" whole, and no line in it is cut.

### Verdicts

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `editor-testplay.png` | approved | Player 1's panel with the side column, "Ingen utrustning", "Massa 13.0", "Acceleration 169". The test play's panel is 246 px wide and has every line whole (N1 closed). | `8ec4ce9b4dd7499964131866ba8861e54c73e5bbcbe9175e5122a418ae8d1697` |
| `game-atmosphere.png` | approved | Two panels, all text whole. The world is unchanged. | `ba515f60c3f68dcd4e306f0dd31217cc42a5cf5069eb851318fba2f5971d25d6` |
| `game-ball.png` | approved | Two panels with the score and time as text. The frame is clear of them. | `42616103101d79e9b6672f875f01948684caa0507e6afcc6924fbcebc3032287` |
| `game-battle.png` | approved | As round 4, with the new column. Player 2's ship at (965, 203) is clear of its panel, which now ends at y ≈ 183. | `4bdaf3333770e76417e6512a34724d14ac6549b3eca36bfff3d3672d4528de56` |
| `game-classes.png` | approved | Four crowded panels. "Missiler 5" and "Minor ●○" are whole, the fuel reads "180", and player 2's shield 10 runs red. See N9 and N10. | `0af4cd2452a73fb5fc48287e514afda814ccf4af753f6e903c7e292c7708757b` |
| `game-collect.png` | approved | Two panels. Player 2's ship is about 4 px clear, as before. N6 stands. | `c6111310f138a680cd15de1d9e990841dba4a6ae564a5c2b89ad306fd29a9c3e` |
| `game-crew.png` | approved | Three displays, so crowded. Players 1 and 3 have no dials; their panels are 244 px wide, header and lines. Bruno's panel has dials and the column, all whole. | `896b832239e4438f69949440da2e4844b93afe726e803a88a687eb56ef51a71e` |
| `game-door-map.png` | approved | Panel over the map, "Ingen utrustning", the mission's lines whole. | `90ecb26c41628afbad7129c531b477b8cc4ad1e55c3f645ed81f2d6a417835a0` |
| `game-door.png` | approved | The same panel over the level. Doors unchanged. | `5e0e46dd4221ab0a909795b1f6287d0f50df8c8a5df3095cf3edbb42bbc87a9e` |
| `game-enemies.png` | approved | Two panels, enemies unchanged. | `ebdaba5e5aee4a5251b6a18f165653227b491edc1913b96d5bd335e470e7c67f` |
| `game-flag.png` | approved | Player 2's hull 9 runs red and its "9" is whole. Both flag lines are whole. Player 1's ship at (318, 185) is clear of its panel. | `cc6706c64bf1bc8cce8ecdb1c7eecf17f630db0392a0fb1a9fd6ec7cbdc66e0a` |
| `game-hold.png` | approved | Two panels, the planet unchanged. | `45174dd150e94272c3fb96f52965c6d37d7210cef8f9ea4b9ee6225f02621a29` |
| `game-map.png` | approved | The line part way typed out, as before (N2). "Bomber ○○○○" hollow. | `f1e7ce146b28836bd50ac7e4efba9b4583efd81f1e1e1b4450123053b316b147` |
| `game-marks.png` | approved | Two panels. All marks are clear of them. | `2c85acfb4c7ddac7bba651b9d10dc02b64a5b4a89925de585cd0190c6bfbabf8` |
| `game-mission-together.png` | approved | Two wide panels, all lines whole. Player 2's ship stands on player 1's faded ground just above "Dimjätten", not on a letter. | `e2364fcd7f1e9287b78c4372a57ac914fec36ea7c93fee09e67b09f8ed5c1dc1` |
| `game-mother-combat.png` | approved | Hull 24 runs red, and shield 0 has no arc. The mother ship's four lines are whole. | `9fdeaba3d280ce22b097fbe620b9f96e93e08480d1f95ba45cbc6ba76175fb18` |
| `game-mother.png` | approved | The same panels at full strength. | `e5dc550c512c94ef762cd1e6dcfd025082857e45c73097d0423fedeaac1633a2` |
| `game-objects.png` | approved | Two panels. No object is under them. | `cc8c786968afcf2bc11d05002dc29a778dc6f89b6e123490943f147f3e866b1a` |
| `game-race.png` | approved | One panel, "Port 1 av 9 Tid 1.5 s". | `8b1f9911338c3378bdfd3062c744cbb5da021b6715fd0ffc41112a23b989db1f` |
| `game-shared.png` | approved | Two panels, the level unchanged. | `2ac6e7b9b9871f5337a55ad5a3c75bad5ff778d0a00bf1e3dd15cc15845629d3` |
| `game-shield-parts.png` | approved | Four arcs. Player 1's front is nearly gone (short red arc) and its right is shorter. Its mean "61" is in white and reads over the back's arc. Player 2's "25" the same. | `2d87036da16f714d9caa029630b9082d005e76027885beecea1c57eb58b269d4` |
| `game-shield.png` | approved | Every ship's shield in four full arcs, and the numbers in white. | `a33ab998044a2fc37945c94b92ad614c6f76d6d91fd99613842000be99c934db` |
| `game-split.png` | approved | As sketch B, apart from the radar and the lives (N7). "ENERGI" is whole. | `b8dcaf23f5082cd6873dd14e91a8813403d46fc1dfbc69b58c676cbb5d90b3d1` |
| `game-team-results.png` | approved | No display. The world behind is framed anew and the menu's texts are unchanged (see above). Install this one, not round 4's file. | `2fa9fa443623bbc2e25e096c7f593a2f61049a9656bad4481f3852a0f73565c1` |
| `game-tether.png` | approved | Two panels, the tethers unchanged. | `12855623c31691e9c19f53cf5e9488a73ff3a810790cad879e5cb3291d96ffb7` |
| `game-tutorial.png` | approved | The panel is 722 px wide for the step's line (N2). All text whole. | `0e7738d5a8d2145eb7eb3d4a1cc38e1c379bc6785ee0ed990bfe3d03a4557522` |
| `game-waves.png` | approved | Two panels, three lines of the mode, all whole. | `2a5946df97dd887fa29977aea8db9421cc84808b46935c7b5e95f4c5065cbb84` |
| `game-wormhole.png` | approved | Two panels. The trails pass beside them. | `5123f7b5f0c589e4e25079bf17ccda7cb0a9f98221162b3c849d17082591debb` |
| `game-worn.png` | approved | Two panels, the wall unchanged. | `92a3ca281a7c5a6a7f1869567fca5a263d38964c050e3ebaf1576550d4e9f2d7` |

### New notes

#### N9. The dials' numbers touch the inner ring. **Notering**

- **What:** the numbers are now at least 10.8 px, so they nearly fill the dial.
  - At the standard size, the outer number's last digit touches the inner ring's right side, and the inner number has one pixel or so to the ring's ends (`game-split.png` at (101–165, 44–100), enlarged 16×).
  - At the crowded size, the outer number runs onto the inner ring on both sides. The inner number's first and last digits stand on the ring's ends (`game-classes.png` P1 "152 / 180", `game-crew.png` Bruno "100 / 50"). The inner number is in the ring's own blue, except in a shield in directions.
- **Why it matters:** every digit is whole and reads right, enlarged and at 1:1, so B1 is answered. But a ring's end beside a "1" could be read as part of the number at a glance. A slightly smaller ring gap, or a slightly larger dial in the crowded size, would give the digits room. Whether it matters on a real screen is for a person.

#### N10. The heading face's letter spacing is uneven at 10.8 px. **Notering**

- **What:** "EN ERGI" and "BRÄN SLE" have a wider gap after the N than between the other letters, at both sizes. In the crowded size the speed in the header ("FART 22") is drawn about as large as the player's name.
- **Why it matters:** no letter is lost or touches another, so this is not B1. It is the same placement by advances that B1 suspected, now at a size where it shows only as spacing.

### Still open

- **B1 is closed in the pictures. N1 is closed.**
- **N2, N3, N5, N6, N7 and N8 stand.** N8 is met for this round: the files are rendered from commit `20fecb5e`.
- **N4** is unchanged, a step `0126` names as not yet taken.

### Verdict

All 29 renders in `render-hud3` are approved for installation with the SHA-256 values in the table above. That includes `game-team-results.png` with its new value `2fa9fa44…`; round 4's `e1a8e2a0…` is superseded. The change is the intended one: the cockpit look of `0126` and its addendum. Every letter and digit of the display is whole, no text passes a frame or overlaps another, and the world is kept clear. No Hinder and no Brist remain from this round.
