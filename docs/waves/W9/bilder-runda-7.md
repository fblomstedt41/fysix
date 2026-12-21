# W9 image review (bildgranskare), round 7: the picture beside the setup

Commit `54062671` on `main`, "feat(client): a picture of the level or the ship beside the setup". This round judges the three references that change because of it. The reasons are in `docs/adr/0129`. It builds the last part of the plan's step 3: "a box to the right with a picture of the level or the ship".

## What was done

- **Rendered myself:** `./gradlew :client-gdx:renderProbe --rerun` in the clean worktree `scratchpad/wt-hud2`, detached at `54062671` with `git status` empty. Exit code 0, files freshly written (04:31).
  - My render is byte for byte the same as the lead's `scratchpad/render-preview1/` in every file but the two `timing*.properties`, which hold times.
- **Compared all 56 references** on `main` (up to `42defb6c`) with my render. 53 are identical. Exactly the three below differ.
- **Measured where they differ** (a small Java program reading both PNGs, also on crops):
  - Every changed pixel lies in (412,282)–(869,595) in `game-setup` and `game-setup-bomber`, and in (398,254)–(869,567) in `game-team-setup`. The new panel is at x 443–836, y 333–564 (team: y 305–536).
  - Outside the panel, with 4 px to spare, no pixel changes by more than 12 or 13 per channel, and only within about 31 px of it. That is the panel's glow.
  - In the text of player 3's card just above it ("SPELARE 3 … ingen") no pixel changes by more than 1.
  - In the old references nothing was drawn under the players' cards in that column (no pixel above 60 below y 316 in x 420–860). The panel hides nothing.
- **Measured the panel's place:**
  - It is in the middle column, exactly as wide as the cards above it (x 443–836). It stands 17 px under player 3's card.
  - Its foot (y 564, team 536) is 47 px (team 75 px) above the Start button's top (y 611). The Start button is in the left column (x 33–255), so they do not share a column either. The panel is 103 px (team 131 px) above the key help (y 667–690).
  - In `game-team-setup` the left column's description text ends at about x 405, 38 px left of the panel.
- **Measured the level pictures against their files** (`assets/levels/tvillingarna.json`, `fyrklovern.json`). The field is drawn at x 508–771, 262 px wide.
  - **Tvillingarna** is 9000 × 6000 e. Drawn 262 × 175 px, ratio 1.50, which is 0.0291 px per e.
    - The bodies väster (2800, 3000) and öster (6200, 3000), radius 320, should stand at (590, 461) and (689, 461), 9.3 px in radius. Measured: centred at 590 and 689 on row 461, 19 px across.
    - lillmånen orbits öster at radius 1000, phase 90°, so it starts straight above it at (689, 432). Measured: a small disc at (689, 432), and the ring at x 660–718, a radius of 29 px.
    - The four start points (900, 5000), (8100, 1000), (900, 1000), (8100, 5000) should be at (535, 402), (745, 519), (535, 519), (745, 402). That is where the four dots are.
    - The bright rectangle at the field's edge is the four walls `ram-nere`, `ram-uppe`, `ram-vänster`, `ram-höger`. Each is 60 e (1.7 px) thick, from the field's edge inward, and drawn as a closed outline in `SOLID`. They merge into a band 3 px wide (x 508–511, 768–771). As the lead says, that is the level's walls and not a fault (see N26).
  - **Fyrklövern** is 6000 × 4000 e. Drawn 262 × 174 px, which is 0.0437 px per e. It has no walls, so its outline is the faint white field line (`7b7d8a`).
    - The four bodies at (2300 / 3700, 2800 / 1200), radius 180, should be at x 609 and 671, y 398 and 468, 7.9 px in radius. Measured: centred at 609 and 670 on row 398, 17 px across, and the same pair at y 468.
    - The 16 start points stand in four columns at x 530, 548, 731 and 749, as x 500, 900, 5100 and 5500 give. The first column is at y 419, 441, 463 and 485, as y 2300 … 800 give.
- **Measured the ship's outline against its class** (`assets/data/ships/bomber.json`, shape (8,0) (3,3) (−2,8) (−7,7) (−5,0) (−7,−7) (−2,−8) (3,−3)):
  - `SetupPreview.ship` turns it a quarter, (x, y) → (−y, x). That is a rotation, not a mirror, so the nose (8, 0) points up.
  - Drawn at 11.6 px per unit, it should have:
    - the nose at the top (640, 374);
    - the shoulders 35 px either side and 58 px lower (605 / 675, 432);
    - the wing tips at 547 / 733, y 490;
    - the feet at 559 / 722, y 548;
    - the notch at (640, 525).

    That is where the outline's corners are.
  - It is in mint, player 1's colour, and the chosen row is player 1's ship row.
- **Measured the captions:**
  - "TVILLINGARNA", "BOMBARE" and "FYRKLÖVERN" are in the headings' face in `SOLID`, as the group name "MATCH".
  - Their capitals are 9 px tall (y 347–355), the same as "MATCH" (y 115–123).
  - Contrast, brightest pixel of the text against the darkest ground as in the earlier rounds: 6.5 to 6.7 : 1. More strictly, the stroke (`339ae2`) against the median of the glow round it: 5.1 to 5.5 : 1. "MATCH" is 6.2 : 1 by the first measure.
- **Looked** at each old and new image whole, and at the captions enlarged 8×. Every letter is whole and apart, the I's of "TVILLINGARNA" and the dots of "Ö" included.
- **Read:**
  - `docs/adr/0129`;
  - `SetupPreview.java` at `54062671`;
  - the two levels' files and the bomber's file;
  - `docs/krav/krav.yaml`: FX_R16.04, FX_R16.16, FX_R16.18.

## The three renders, one line each

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `game-setup-bomber.png` | approved | Player 1's ship row is chosen ("bombare, efterbrännare"), so the picture is the bomber's outline, nose up, in mint. Its corners are where the class's file puts them. Caption "BOMBARE". | `44e9fa81c9d96829ace91ba2982663f157c6e301abf0658cc859ee977c947e13` |
| `game-setup.png` | approved | The picture of Tvillingarna. The walls round the edge, both planets, the moon on its ring at its start and the four start points stand where the file puts them. Caption "TVILLINGARNA". The panel is clear of the cards, Start and the key help. | `6f314df88161fad4793942912a116a07013588334092279cd58b26a0c44bcc9b` |
| `game-team-setup.png` | approved | The picture of Fyrklövern: the faint field line (no walls), the four planets and the 16 start points where the file puts them. Caption "FYRKLÖVERN". The panel stands 28 px higher, as the cards above it are shorter. | `8dfd61d3224e6ec7a9a145533188c734af6e4bae1aeb72d8da927c43addc0792` |

The approved files are the lead's `scratchpad/render-preview1/`, which my render reproduced exactly. All three can be installed in a `golden` commit with the SHA-256 above.

## Checked in all three

- **Whole, right way up, no black or broken areas:** yes.
- **The look of `0129`:**
  - The picture is a panel of its own, as wide as a column, framed like the cards.
  - Its caption is in the headings' face like a group's name.
  - The picture is fitted into the rest and centred: 65 px either side of a level, and 15 px under it to the frame.
  - The level is drawn as `0129` lists: the field's outline, the walls but not `kant-`, the bodies where they start, the orbit's ring and the start points.
  - The ship is drawn by its outline, nose up, in the player's colour.
- **Clear of everything else:** the panel touches no card, no text, the Start button or the key help. No text of the picture leaves its panel.
- **Readable:** the caption is at least 5.1 : 1 by the strict measure and 6.5 : 1 by the rounds' measure, at the size of the group name "MATCH".
- **Confined:** nothing outside the panel and its glow changed. The menu's rows, the cards, the description, Start and the key help are unchanged.

## Findings

No Hinder and no Brist.

### N22. The picture stands in the middle column, not to the right. **Notering (for the customer)**

- **What:** the plan said "a box to the right". `0129` puts the picture in the shortest column it fits in. The middle and right columns end at the same height under the player 3 and 4 cards, and the middle one is taken. The right column stays empty under player 4's card in all three pictures.
- **Why it matters:** it is as `0129` decides. Whether the picture is best under the first players' cards or at the right is the customer's call.

### N23. The team setup's picture shows no bases, ball or zones. **Notering (for the customer)**

- **What:** Fyrklövern is a team mode's level. The radar marks its bases, flags, ball and zones (round 5). The setup's picture draws only what `0129` lists: field, walls, bodies, orbits and start points.
- **Why it matters:** the picture matches its decision. Whether a team match's setup should also show where the bases and the ball are is for the customer.

### N24. The ship is drawn large and as one thin line. **Notering (for the customer)**

- **What:** the bomber fills the picture's box: 186 × 174 px, 11.6 px per unit, a single line in the player's colour. Nothing in the picture shows its weapon or equipment. Those stand in the card's row.
- **Why it matters:** `0129` leaves the size to the customer.

### N25. The start points are small dots with no key. **Notering (for the customer)**

- **What:** each start point is a 3 px dot. Fyrklövern shows 16 of them in two groups. Nothing on the screen says what they are. The map view's legend (round 5) does not name start points either.
- **Why it matters:** whether a player reads them as the teams' starts is for a person.

### N26. Tvillingarna's edge is bright and Fyrklövern's faint. **Notering**

- **What:**
  - Tvillingarna has its own frame walls `ram-*` along the inside of the field's edge. They are drawn in `SOLID` like any wall, a bright 3 px band.
  - Fyrklövern has none, so it shows only the faint field line.
  - The map view and the radar draw them the same way: the radar in `game-split` (round 5) shows a level with the same two planets and the moon above the eastern one, and draws its frame as a bright `SOLID` rectangle too. I take that level to be Tvillingarna from its marks; I did not check it in the probe's code.
- **Why it matters:** this is not a fault. It is what each level's file holds. The two pictures differ at the edge because the levels do.

### N27. Some cases are not seen in a picture. **Notering**

- **What:** none of the three pictures shows:
  - the fighter's, defender's or scout's outline;
  - player 2's colour;
  - a level with walls inside the field;
  - English;
  - a larger text size;
  - a window where the picture is left out.

  `SetupPreviewTest` covers the 1024 × 640 window and the class's outline, and `ScreenWalkFitTest` the fit with the picture. I have not seen them drawn.
- **Why it matters:** a person should change the class, the player and the level in the setup and see the picture follow. The change of picture is motion and is for play.

## Round 6's open notes

None of the three pictures shows a table, a radar, a map or a display, so N11 to N21 are not judged again and stand.

## What only a person can judge

- Whether the picture helps and looks good, and whether the setup is now less "bara en textlista, för mycket på en skärm" (FX_R16.04, FX_R16.16, `grindrapport.md`). This includes N22 to N25.
- The picture following the choice as the rows are moved through and the values changed (N27).

## Verdict

All three renders in `render-preview1` are approved for installation with the SHA-256 values in the table. The picture panel is clear of the cards, the Start button and the key help. Its caption is at least 5.1 : 1 at the group name's size. The level pictures put every wall, body, orbit and start point where the levels' files do, and the bomber's outline is its class's shape, nose up, in player 1's colour. Nothing outside the panel changed. No Hinder and no Brist.
