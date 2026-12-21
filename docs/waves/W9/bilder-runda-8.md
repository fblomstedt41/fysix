# W9 image review (bildgranskare), round 8: the display as marks, a strip and one goal box

Commit `1788ee55` on `main`, "feat(client): the display as marks, a strip and one goal box". This round judges the 29 references that change because of it. The reasons are in `docs/adr/0130`. The customer chose "Ikonerna med den smalare panelen och listen under": sketch C's layout with sketch A's marks, in `docs/waves/W9/utseende-3/` (`jamfor-split.png`, `jamfor-battle.png`, `jamfor-mission-together.png`, `full/`).

Written in English, as rounds 4 to 7 are, at the customer's request (`docs/how-we-worked.md`).

## What was done

- **Rendered myself:** `./gradlew :client-gdx:renderProbe --rerun-tasks` in the clean worktree `scratchpad/wt-hud3`, detached at `1788ee55` with `git status` empty. Exit code 0, 29 tasks run, files freshly written (23:09; the run started 23:07).
  - My render is byte for byte the same as the lead's `scratchpad/render-a/` in all 90 PNG files. Only the two `timing*.properties` differ, and they hold times.
- **Compared all 56 references** in `wt-hud3/client-gdx/src/test/resources/golden/macos-aarch64/` (the same as `main`) with the render (`cmp`). 27 are identical. Exactly the 29 named here differ.
- **Measured where they differ** (a small Java program reading both PNGs):
  - In 20 images every changed pixel lies round the displays. In the duels it is the top 208 rows: for example `game-shared` (0,0)–(1279,207), `game-split` (0,0)–(1191,212), `game-race` (0,0)–(407,227). With text under the dials it is deeper: `game-mother` (0,0)–(1279,263). The world is unchanged there.
  - `game-classes`, `game-shield` and `game-shield-parts` change at the bottom too, where Cleo's and Dag's displays are. `game-crew` changes down to y 685.
  - In `game-battle`, `game-ball`, `game-collect`, `game-flag` and `game-team-results` the whole picture changes. The shared camera frames the world anew (`0130`, "The shared camera").
  - In `game-team-results`, inside the menu's texts no pixel changes by more than 24 per channel:
    - the title and its row, x 40–420, y 40–140;
    - the table, x 40–715, y 160–255;
    - the key help, x 40–300, y 660–690.

    That is the dimmed world under the backdrop.
- **Looked:**
  - at each old and new image whole, beside the chosen sketches;
  - at enlarged crops, 2× to 12×, of:
    - a full panel and strip (`game-split` P1, `game-shared` P2);
    - the four crowded displays of `game-classes`;
    - Bruno's panel in `game-crew`;
    - every goal box;
    - the marks one by one (weapon, bomb, missile, mine, weight, arrow);
    - the speed in the header;
    - the ships nearest the interface (`game-mission-together`, `game-collect`, `game-ball`);
    - the map's frame under the panel, the strip and the box (`game-map`, `game-door-map`).
- **Measured:**
  - **the panels' widths** along row 90;
  - **the gaps between letters** in "155 S KVAR", "VÅG 1 AV 6 FIENDER KVAR 3" and the headers;
  - **the name's width** in three headers;
  - **contrast** of the new texts, the brightest pixel of the text against the darkest of its ground, as in the earlier rounds.
- **Read:**
  - `docs/adr/0130`, and the sketches' `README.md`;
  - `HudLook.java` at `1788ee55`: the constants at `:40–118`, `frame` and `header` at `:379–443`, the goal box's rows at `:671–690`, `wrap` at `:723–741`, the header's drawing at `:775–812`;
  - the diff of `SharedFrame.java`;
  - `assets/text/sv.json:280–284, 303, 1439`.

## The 29 renders, one line each

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `editor-testplay.png` | approved | Player 1's narrow panel with three lives; a strip of three chips, as the ship has no equipment (N33). The goal box stands between the panel and "PROVSPEL", centred on the room (x 524–729). The test play's panel is unchanged. | `246a3d3c2fa66f69e207a439b9a930cb637e0ac2f54d9dcd4bdc5e88626dcb2a` |
| `game-atmosphere.png` | approved | Two panels and strips, "MÅL / SISTA SKEPP KVAR" once at the top. The world is unchanged. | `8de46b111238396fcc6c176a66bd9fdc1dacdd10fc7795564fbf899c8e2096ad` |
| `game-ball.png` | **rejected** | The layout is as `0130` says, but "160 S KVAR" reads as a number (B3). The camera now lowers the picture, and the ball and its carrier lie under the faded radar (N29). | `7a25ec61343ae47be21245d55ea9da0ec065b26004637d6ec9efabaf53af4826` |
| `game-battle.png` | **rejected** | As `jamfor-battle.png` C with A's marks, but "155 S KVAR" reads "1555 KVAR" or "155 5 KVAR" (B3). The camera frames closer and the top wall runs under the box (N29, N30). | `5bfe2fa1fc40abb8f25995463023c0645b337606f818c07bd61c8f407f6eb392` |
| `game-classes.png` | approved | Four crowded displays in four colours, with strips under the top panels and over the bottom ones. The rounds' marks differ by shape: a bomb, a missile and a mine. The counts are as before: missiles 5 of 6, Cleo's mines one lit and one hollow. Player 2's shield 10 runs red. | `7c6c3deb70500508c635d567cd58e35a51db2acef98c832b0d67274be5e793eb` |
| `game-collect.png` | **rejected** | "168 S KVAR" (B3). A red bot is now mostly out of the picture at the top, and the arrow pointing to it lies on the box's top left corner (N29). | `6373ce01a3047aeea01560f2ddb4b2476c62cf8a4ab7ef05a9c3d8d248ab074b` |
| `game-crew.png` | **rejected** | The two players aboard Västra keep their text panels. Bruno has dials, a strip and his ship's lines. The score and time stand once, in the box, in the crowded size. "178 S KVAR" (B3). | `58f80025227b8b029e16ac92d7f74f2496262302be5ce81304d8ab15956da6ea` |
| `game-door-map.png` | approved | The panel, strip and goal box lie over the map. The map's frame passes under the panel's, the chips' and the box's grounds, dimmed, as round 5's B2 asks. The goals have a box and a ring. | `6a07979642a3ae4b59e521d5716257c5707712e3e02e42938f1215628641f839` |
| `game-door.png` | approved | The same over the level. The ring replaces "(valfritt)", and the story line has no mark. The doors and chevrons are unchanged. | `da44474a65b3c421bb98c5f62f9171af52bfd30aba815fa5938435b4ccc872f7` |
| `game-enemies.png` | approved | Two panels and strips. The enemies (y ≈ 405) are clear of them and unchanged. | `35f7ee0963010a87fdf2d402a7080b34eeef98f72a7f18e3b2476b2a238b8b89` |
| `game-flag.png` | **rejected** | Player 2's hull 9 runs red. "Er flagga är tagen / står hemma" stays text in each panel, as `0130` lists. "155 S KVAR" (B3). The camera frames much closer (N29). | `d313b23eda822202cf5b3cfd55ee7f7e10f4fc6d3772b1ee5e18d2528c6d0a1e` |
| `game-hold.png` | **rejected** | A team mode, so no lives. The world is unchanged. "160 S KVAR, FÖRST TILL 60" (B3). | `f8be1d3a52b001c1747b1803ab77d10da87e9d9e82cf90086f30f0a3d2a7858e` |
| `game-map.png` | approved | 99 lives are one ship and "99". The brake is two bars and "REDO". The bombs at 0 are four hollow rings (N31). The mission text is still being typed out, as in the old reference. The map's frame lies under the box. | `da8cd405665ae9677202fc93d2405bd213dd462493265433512b35c58bc78d89` |
| `game-marks.png` | approved | Two panels and strips. The world's marks below are clear of them. | `f40b985354ce4f9abf9b8c24166196d0609140d5b148fd709b8ad22d2810c3d5` |
| `game-mission-together.png` | **rejected** | Split screen, a box in each half with the time, the story broken at words, a box mark and a ring mark. Player 2's ship stands on player 1's load chip, drawn on top. "TID KVAR 148 S" (B3). | `a9d2a88fe5d24a163f76021eb219136511d61087b2d3a22b78344d3074019037` |
| `game-mother-combat.png` | approved | Player 2's hull 24 runs red, and its shield 0 has no arc. The mother ship's three lines stay text in the panel, and the strip stands under them. | `108858de8a41b96211db51d3e3288add9943cff4d9fd79716fe2cae9c2638c2c` |
| `game-mother.png` | approved | The same panels at full strength. | `8334ee905da1ad3e52243899b51595e51a27eb872ee6a517434d831eb693e9d3` |
| `game-objects.png` | approved | The goal box stands just above the sun and covers the top 8 px of its red ring (N30). The sun, the stone and the turret are unchanged. | `01837fd77670ffb47674970a14255343f0b26f835dbf3ef0742d130e6f5541db` |
| `game-race.png` | approved | No lives and no goal box, as `0130`'s table says for a race. "Port 1 av 9  Tid 1.5 s" stays in the panel. The panel is 206 px. | `d421dbc65fa6ee1f989a75e7b79d64baca96e83aed347471c0daa1ad0474b8ed` |
| `game-shared.png` | approved | As `jamfor-shared.png` C. Player 2's strip ends at its panel's right edge. The world is unchanged. | `904168e334157d6a60379ad4fa42024610a5789ed494abda02e5870fc2b40851` |
| `game-shield-parts.png` | approved | Four crowded displays. The counts are as before: missiles 4 of 6, Cleo's mines both hollow. The ships are clear of the interface. | `0111dd2d841180b0402d96b3db1f8dfdcd7c6371e4f613a99a59016215eddcf9` |
| `game-shield.png` | approved | The same four displays with the shields in directions. | `ce1142629fb176a6e18f6a14f835f6066a9db902f7a1e6f49d531be826e813fc` |
| `game-split.png` | approved | As `jamfor-split.png` C with A's "REDO": a box in each half, "SISTA SKEPP KVAR". | `77d6934566cb406636316ee4bb7bf2f2fefb3fd9bd2a0dc54e0ecb34e77f564e` |
| `game-team-results.png` | approved | The results' texts are unchanged. Only the dimmed world behind changed, framed as in `game-battle`. If B3's fix changes the battle's framing, this one comes back. | `902e594a15fe75bb4c8e08b0d83debba37611c86d62f3824789175a3e6b9eaf7` |
| `game-tether.png` | approved | Two panels. Player 2's name is smaller than player 1's because its speed has three figures (B4). | `6965b9c94fe0c15a84c0cfabf03072560826536073cc1d07b046ef0839e72403` |
| `game-tutorial.png` | approved | "▷99", the brake's bars. The whole step text stands in one row of the box, 723 px wide, and is not cut. | `e189e1bd39273fcf1443951a9d83586a74c394161309f848f931040435da1f49` |
| `game-waves.png` | **rejected** | "ÖVERLEV VÅGORNA" and the wave in the box, in capitals. "VÅG 1 AV 6 FIENDER KVAR 3" has lost the gap between its two parts (B3). | `89e2a4d7ef7f993319235248a5d38c5fc71bdb8299acce5dc3258a994ff0571c` |
| `game-wormhole.png` | approved | Both speeds have three figures ("FART 251"), so both names are at their smallest (B4). The trails run behind player 2's strip. | `a9226cffc2d6a0c86c12dd2d07b2d44b19eb7c5cc3fa36af526cd652e8718429` |
| `game-worn.png` | approved | Two panels. The worn block under the box is clear of it (the box ends at y 61, the block begins at y 85). | `5eaa533049a567a3595b6e395f630a60a2e47dcec81dc8c353b31bd9c4b21bc0` |

21 are approved and 8 rejected. All approved files are the lead's `scratchpad/render-a/`, which my render reproduced exactly. They can be installed in a `golden` commit with the SHA-256 values above. B4 may change most of them again; see B4.

## Checked in all 29

- **Whole, right way up, no black or broken areas:** yes.
- **The look of `0130`:**
  - **The panel:** the name, the lives as small ships nose to the right, the speed at the right, and the two dials with their names.
    - 99 lives are one ship and "99".
    - No team mode shows lives.
  - **The strip:**
    - It stands under the panel at the top and over it at the bottom.
    - On the right it ends at the panel's right edge.
    - Each chip is framed in the player's colour.
    - The weapon has a mark and its name.
    - The equipment has a mark and "REDO": two chevrons for the afterburner, two bars for the brake.
    - The rounds have a mark and a dot each, hollow when spent.
    - The load is a weight's mark with the mass and an arrow's with the acceleration.
  - **No words are left from the old column:** "Kanon (energi)", "Efterbrännare", "Massa", "Acceleration" and "Liv 3" are gone from every display.
  - **The goal box:**
    - It stands once per pane, under the heading "MÅL".
    - Headlines are in capitals in the headings' face; a mission's text and goals are in the body's face.
    - A goal has a drawn box, and a goal that may be left has a ring.
    - "(valfritt)", "[ ]" and "( )" are gone.
  - **The numbers are kept:** every number the old references showed (hull, shield, energy, fuel, speed, rounds, mass, acceleration, score, time) stands in the new ones with the same value.
- **Text:**
  - Every text is whole and inside the picture.
  - No text of the interface overlaps another, nor a line of the map's frame.
  - Contrast by the rounds' measure:

    | Text | Contrast |
    |---|---|
    | Chip texts | 10.5 to 15.0 : 1 |
    | Box headlines | 15.3 : 1 |
    | Story line | 9.1 : 1 |
    | Optional goal | 11.2 : 1 |
    | The heading "MÅL" | 4.5 to 4.6 : 1 (N32) |
- **Interface parts apart:** no panel, chip or goal box lies over another in any image. The only overlap is the edge arrow on the box's corner in `game-collect` (N29).
- **Ships in play:**
  - Every seat's own ship is in the picture and clear of the panels, strips and box (FX_R08.10).
  - The nearest are about 25 px clear:
    - `game-battle` player 2 at (1043, 202), under its strip;
    - `game-flag` player 1 at (129, 219).
  - Where a ship meets a chip (`game-mission-together`, player 2's ship on player 1's load chip at (320, 151)), the ship is drawn over the chip (FX_R14.17).
- **The map's frame** (round 5's B2) lies under the grounds of the panel, the chips and the box in `game-map` and `game-door-map`. Its lines show dimmed there and bright outside.
- **The marks are told by their shape**, enlarged 12×:
  - the weapon: a square with a barrel;
  - the bomb: a ring with a fuse;
  - the missile: a shaft with fins;
  - the mine: a square with spikes at the corners;
  - the weight: a bell;
  - the arrow: a diagonal arrow;
  - the goals: a box and a ring;
  - the equipment: two chevrons and two bars.

  No two of these are alike in shape. They are seen in `game-classes` and `game-map`.

## Findings

### B3. The goal box's capitals lose what told a line's parts apart. **Brist**

- **What:**
  - **(a) The unit "s" becomes an "S" that is drawn like a "5".**
    - The team modes' time ("{0} s kvar", `sv.json:1439`) and a mission's ("Tid kvar {0} s", `sv.json:284`) are headlines, so the box draws them in capitals in the headings' face. In that face, at the box's size, "S" and "5" have the same strokes.
    - In `game-battle` at (548–600, 49–62), "155 S" is:

      | Glyph | Columns | Width |
      |---|---|---|
      | "1" | 550–551 | |
      | "5" | 559–566 | |
      | "5" | 570–576 | 7 px |
      | "S" | 584–591 | 8 px |

      The pixel rows of the last "5" and the "S" are the same shape.
    - The gaps are 7 px after the "1", 3 px between the fives, 7 px before the "S" and 5 px before "KVAR".
    - So the time reads "1 55 S KVAR", "1555 KVAR" or "155 5 KVAR".
    - The same holds in `game-ball` (160), `game-collect` (168), `game-flag` (155), `game-hold` (160), `game-crew` (178) and `game-mission-together` ("TID KVAR 148 S").
  - **(b) The gap between a line's two parts is gone.**
    - "Våg {0} av {1}   Fiender kvar {2}" (`sv.json:303`) has three spaces between its parts. In the old reference that gap is 11 px, against 4–5 px between words.
    - The box breaks a headline at its words with `text.strip().split(" +")` (`HudLook.java:726`). That joins the parts with one space.
    - In `game-waves` the gap before "FIENDER" is 6 px, against 7–8 px between the other words. "VÅG 1 AV 6 FIENDER KVAR 3" reads as "6 fiender".
- **Why it matters:**
  - The review's rule is that text is whole and readable.
  - The match's time is what the box is for (FX_R16.01, `0130`'s table). A time that can be read as another number is a wrong value, as round 4's B1 counted "190" for 180.
- **What must change:** the time and its unit, and a wave's two parts, must read apart in the box. Any of these would do:
  - the unit in the body's face, or left out where "KVAR" says it;
  - a unit the headings' face does not confuse with a digit;
  - keep a line's own wider gaps when breaking it at words.

  Then render again. I will check every box with a time and `game-waves` enlarged.
- **For the images:** the fix changes the boxes of the 8 rejected images, and perhaps the framing of the team modes. So I do not approve those 8 now. `game-team-results` comes back if its framing changes.

### B4. The name, and the lives after it, change size with the speed's number of figures. **Brist**

- **What:**
  - `header` (`HudLook.java:419–434`) sizes the panel for the speed with three figures ("000").
  - The drawing (`HudLook.java:779–798`) fits the name to the room the speed **as it is** leaves.
  - So the same name is drawn at three sizes, and the lives move with it. "SPELARE 1", measured:

    | Image | Speed | The name's width | The lives begin at |
    |---|---|---|---|
    | `game-split` | "FART 0" | 87 px (x 23–109) | x 122 |
    | `game-shared` | "FART 61" | 77 px (x 23–99) | x 112 |
    | `game-wormhole` | "FART 251" | 68 px (x 23–90) | x 102 |

  - In `game-tether` the two players' names stand at different sizes in one picture: player 1 at "FART 0", player 2 at "FART 116".
- **Why it matters:**
  - **Kontrollerat:** a ship's speed passes 10 and 100 all the time in play.
  - **Antaget, not seen:** each time it does, the name shrinks or grows and the lives jump sideways. I cannot see motion, but the pictures and the code show that the header depends on the speed.
  - `0130` describes a header of name, lives and speed. It does not describe a name that changes size with the speed. The panel's width is already sized for three figures, which suggests a steady header was meant.
- **What must change:** the name's size should not depend on the speed's current figures. For example, fit it to the room a three-figure speed leaves, as `header` does.
- **For the images:** such a fix would change the header in most of the 21 approved images, those with a speed under 100. I approve them as they stand, because each shows its own frame's header whole and readable, and B4 is about the change between frames. Whatever the fix changes comes back for review.

### N28. The panel is 220 px with lives, not 206. **Notering**

- **What:**
  - With lives in the header, a standard panel is 220 px wide (x 13–233 in `game-split`, `game-shared` and the other duels and missions).
  - Without lives it is 206 px (x 13–220 in `game-race`, `game-battle`), as `0130` says.
  - With "▷99" it is 210 px (`game-map`).

  `0130` says the panel is wider only when the name at its least size, the lives and a three-figure speed do not fit. It gives "BRUNO (BOT)" at the crowded size as the case. In fact "SPELARE 1" with three lives does not fit 206 at the standard size either. Right of the dials about 60 px of the panel stays empty in every display with dials. Sketch C shows the same.
- **Why it matters:** the image matches the rule. The ADR's description of when the panel widens is narrower than what happens.

### N29. The shared camera now frames the team modes differently. **Notering (for the customer)**

- **What:**
  - **`game-battle`:** closer. The top wall runs under the goal box and the bottom wall is out of the picture.
  - **`game-flag`:** much closer than before. The arena's walls are out of the picture, and the two bases are still in it.
  - **`game-ball`:**
    - The picture is lowered by about 130 px.
    - The ball, and the red bot towing it, now lie under the radar, which fades.
    - In the old reference both were clear of it.
    - `0130` counts an object under the radar as clear. Why the unlowered view lost I did not find out; I did not run `SharedFrame`.
  - **`game-collect`:**
    - A red bot carrying crystals is now mostly out of the picture at the top.
    - The arrow that points to it (x 541–550, y 16–27) lies on the goal box's top left corner, over its frame. It is the only place where two parts of the interface meet.
    - The box's ground there is not faded: its average 9/16/33 is the same as in `game-battle`. An arrow is not a ship, shot or object, so that is as `0130` says.

  Every seat's own ship is in the picture in all four.
- **Why it matters:** these are the camera choices `0130` describes. Whether a ball game is better with the ball inside the faded radar, and an arrow on the box, is for a person to judge in play.

### N30. The goal box stands over parts of the world. **Notering**

- **What:**
  - In `game-objects` the box (x 559–720, y 14–61) covers the top 8 px of the sun's red ring (top at y ≈ 53) and part of its dashed orbit.
  - In `game-battle` and `game-ball` the level's top wall runs under the box.
  - In `game-mission-together` a level line runs under player 1's box.

  None of these is a ship, shot or team object, so the box's ground does not fade there, as `0130` says.
- **Why it matters:** nothing that moves is hidden. A person should see whether the box over the sun's ring matters in play.

### N31. Four marks may be read as something else. **Notering (for the customer)**

- **What:**
  - **The weapon's mark is the same for every weapon.** "KANON", "LASER", "SPRIDARE" and "RAKET" in `game-classes` share one mark. `0130` lets a strip too long for one row leave out the weapon's name first, and then nothing tells the weapons apart. No picture shows that.
  - **The bomb's mark** is a ring with a fuse to the upper right. Enlarged, it is the ♂ sign.
  - **The brake's mark** is two upright bars, like a pause sign (`game-map`, `game-tutorial`, `game-mission-together`).
  - **The spent rounds** are hollow rings:
    - four of them read like "0000" (`game-map`, `game-tutorial`);
    - they stand at 3.1 : 1 (`game-map`) and 2.7 : 1 (Cleo's mines, `game-classes`) against their ground.
- **Why it matters:** the marks are told apart by shape (checked above). Whether a player reads them as meant is not shown, as `0130`'s consequences say.

### N32. "MÅL" is the faintest text of the display. **Notering**

- **What:**
  - The heading stands at 4.6 : 1 (`game-split`) and 4.5 : 1 (crowded, `game-classes`). That is the lowest of the display's texts by the rounds' measure. Every other text is 9.1 : 1 or more.
  - Its Å has a 2 px ring that sits on the A's top.
- **Why it matters:** it is readable and whole. It is the weakest text on screen, and it is the one that names the box.

### N33. A ship with no equipment shows no chip for it. **Notering (for the customer)**

- **What:** the old panel said "Ingen utrustning". Now the strip leaves the chip out and has three chips (`game-door`, `game-door-map`, `editor-testplay`). Nothing says that the ship has none.
- **Why it matters:** this is consistent with marks over words. Whether a player misses being told is for the customer.

### N34. The box stands right of the middle in a one-player view. **Notering (for the customer)**

- **What:** the box stands in the middle of the room between the panels, not of the pane:
  - with one panel on the left it is centred at x 756 (`game-door`, `game-door-map`);
  - with the test play's panel it is centred at x 626 (`editor-testplay`);
  - with a long text, at x 751 (`game-tutorial`).
- **Why it matters:** it is `0130`'s rule. The customer chose "Överst i mitten", and with one player "the middle" is not the screen's middle.

### N35. Some cases are not seen in any picture. **Notering**

- **What:** none of the 29 shows:
  - the jump's arc or its seconds, or the shield pulse's two rings;
  - a done goal's ticked box, a failed goal's red crossed box, or "(n mål till)";
  - no lives (the faint ship), or a destroyed player's board;
  - **a faded goal box: the customer's answer.** No ship, shot or object lies under a box in any image;
  - a faded panel or chip over a team object;
  - a strip shortened (the weapon's name or the equipment's word left out) or broken into rows;
  - 150 % or 200 % text, the window of 1024 × 640, the four-player limit `0130` writes into its test;
  - English ("SPEED", "READY", "GOAL");
  - the colour-vision modes with the new marks.

  `HudLookTest` and `SharedFramingTest` cover several of these. I have not seen them drawn.
- **Why it matters:** each should be seen once, in a picture or in play.

## Earlier rounds' open notes

- **Round 5's B2** holds: the map's frame lies under the new grounds too.
- **N16** (the map's field under the display) stands. The frame's top now also passes under the goal box.
- **N11 to N15 and N17 to N27** are not touched by this change and stand.

## What only a person can judge

- **B4 in play:** whether the name and lives jumping as the speed passes 10 and 100 shows, and disturbs.
- **The marks:** whether a player learns the marks, and whether the bomb, the brake and the hollow rings read as meant (N31). A first match does not explain them (`0130`).
- **FX_R03.05:** whether the mass and the acceleration as numbers after a mark, with no words, are what the requirement asks. `0130` leaves that to the W9 play test.
- **The team modes' framing (N29):** the ball under the radar, a bot at the top edge.
- **The goal box fading** over a crystal on Månkarusellen, which no picture shows (N35).

## Verdict

- **Approved:** 21 of the 29 renders, with the SHA-256 values above.
- **Rejected:** 8 of them for B3: `game-ball`, `game-battle`, `game-collect`, `game-crew`, `game-flag`, `game-hold`, `game-mission-together` and `game-waves`. They come back once B3 is fixed and they are rendered again.
- **B4 should be fixed in the wave.** Its fix will likely change most of the approved headers, and what changes comes back.
- **No Hinder.**

## Re-review, 2026-12-20: commit `96dc32dd` (B3, B4, N32, N34)

`96dc32dd` ("fix(client): the goal box's headlines as written, the header steady") answers B3 and B4, and changes what N32 and N34 describe. The reasons are in `docs/adr/0130`, as amended by that commit. The commit also holds this report as round 8 wrote it, unchanged.

- **B3:** a headline is drawn as written, not in capitals (`HudLook.java`, the goal box's rows). `wrap` keeps each word with the spaces before it, so a line keeps its wider gaps.
- **B4:** the name's room in the header is laid out for a three-figure speed, whatever the speed is.
- **N32:** the heading "MÅL" is drawn at full strength (1 in place of 0.8).
- **N34:** the box stands in the middle of the screen when that place is clear of every panel, chip and the radar. Otherwise it stands in the middle of the room between the panels, as before.

### What was done

- **Rendered myself:** `./gradlew :client-gdx:renderProbe --rerun-tasks` in the clean worktree `scratchpad/wt-hud4`, detached at `96dc32dd` with `git status` empty. Exit code 0, 29 tasks run, files freshly written (23:30; the run started 23:29).
  - My render is byte for byte the same as the lead's `scratchpad/render-c/` in all 90 PNG files. Only the two `timing*.properties` differ.
- **Compared with the references** (unchanged since round 8): the same 29 images differ, and the other 27 are identical.
- **Compared with round 8's render** (`render-a`):
  - **27 of the 29 differ.** `game-race.png` and `game-team-results.png` are byte for byte the same as in round 8. So the lead's "all 29 differ from render-a" does not hold for those two. Their SHA-256 values are the ones approved in round 8.
  - In `game-battle`, `game-ball`, `game-flag`, `game-hold` and `game-crew`, every changed pixel lies round the goal box, inside x 492–787, y 0–107.
  - In `game-collect`, outside x 490–790, y 0–110, 3 pixels change, by 1 per channel.
  - **The shared camera frames the team modes as in round 8.** B3's fix did not change the framing, and `game-team-results`, whose world is `game-battle`'s, is unchanged.
  - In the duels and missions the changes lie in the top 96 to 135 rows: the header and the box. In `game-classes`, `game-shield` and `game-shield-parts` they also lie in the bottom panels' headers.
- **Measured:**
  - **the goal box's frame** on row 40 of each image, to find where it stands;
  - **the gaps** in "155 s kvar", "178 s kvar, först till 3" (crowded) and "Våg 1 av 6   Fiender kvar 3";
  - **the name's columns** in 14 headers;
  - **contrast**, as before.
- **Looked:**
  - at each of the 29 whole, or at its changed rows stacked;
  - enlarged, 4× to 8×, at the boxes of `game-battle`, `game-crew`, `game-classes`, `game-waves` and `game-mission-together`;
  - at `game-split` player 1's header.
- **Read:** the diff of `96dc32dd` in `HudLook.java` and `docs/adr/0130`.

### B3 against the pictures

**(a) The time's unit.**

- "155 s kvar, först till 3" (`game-battle`) is now in the headings' face as written.
- The "s" is a small letter, about half a digit's height. It no longer looks like a 5.
- On rows 50–62 the glyphs run "1" 568–570, "5" 576–583, "5" 587–594, "s" 601–606. The gap before the "s" is 7 px, against 3 px between the fives. The "s" is also a different shape and height. So "155" and "s" read apart.
- The same is true in `game-ball` (160), `game-collect` (168), `game-flag` (155), `game-hold` (160) and `game-mission-together` ("Tid kvar 148 s").
- **In the crowded size** (`game-crew`), "178 s kvar, först till 3" is whole. Its words stand 4–5 px apart, against 1–2 px between letters. The three strokes of "ill" in "till" are 1 px each, with a blank column between them (N36).

**(b) The wave's two parts.**

- In `game-waves`, "Våg 1 av 6   Fiender kvar 3" has a 15 px gap before "Fiender" (x 620 → 635), against 7–9 px between the other words. "Våg 1 av 6 är här!   Fiender 3" has the same gap.
- The two parts read apart, as in the old reference's body face.

**Contrast:** the headlines are 15.9 : 1 (`game-battle`) and 16.1 : 1 (`game-crew`).

**B3 is closed in the pictures.**

### B4 against the pictures

With lives in the header, the name "SPELARE 1" now stands at x 23–90 and the lives begin at x 102, at every speed:

| Image | Speed | "SPELARE 1" | The lives begin at |
|---|---|---|---|
| `game-split`, `game-tether`, `game-door` | "FART 0" | x 23–90 | x 102 |
| `game-atmosphere` | "FART 11" | x 23–90 | x 102 |
| `game-shared` | "FART 61" | x 23–90 | x 102 |
| `game-mother-combat` | "FART 80" | x 23–90 | x 102 |
| `game-wormhole` | "FART 251" | x 23–90 | x 102 |

- In `game-tether`, player 2 at "FART 116" has "SPELARE 2" at x 1056–1125, and its lives begin at x 1135. That is the same size as player 1's at "FART 0".
- **Without lives** (`game-battle` "FART 0", `game-flag` "FART 169") the name is the same, at x 23–109.
- **In the crowded size:**
  - Cleo's name is the same at "FART 0" (`game-classes`) and at "FART 104" (`game-shield-parts`), at x 21–131.
  - Player 1's name at the top is the same in both.
- **Size:** with lives, the name is now always at its least size, 68 px wide with capitals 8 px high, where round 8's "FART 0" showed it at 87 px. It is whole and readable at 8× (`game-split`).

**B4 is closed in the pictures.** That the header stays steady while the speed changes is motion, and a person should see it once in play.

### N32 and N34 against the pictures

- **N32:** "MÅL" now stands at 6.4 : 1, in both the standard (`game-split`) and the crowded size (`game-classes`). Round 8 measured 4.6 and 4.5 : 1. It is no longer the faintest text of the display. **N32 is closed.**
- **N34:** the box now stands where it is clear, at the screen's middle (x 639.5) or a half's middle:

  | Images | The box | Its middle |
  |---|---|---|
  | `game-door`, `game-door-map`, `editor-testplay` | x 537–742 | x 639.5 |
  | `game-map` | x 380–899 | x 639.5 |
  | `game-tutorial` | x 278–1001 | x 639.5 |
  | the duels | x 571–708 | x 639.5 |
  | the crowded duels | x 578–701 | x 639.5 |
  | the team modes | x 549–730 | x 639.5 |
  | `game-split`, player 1's half | x 251–388 | x 319.5 |
  | `game-split`, player 2's half | x 891–1028 | x 959.5 |

  - In `game-mission-together` the box keeps its place between the panels (x 258–615 and 898–1255). Each half's middle is taken by the long text.
  - In no image does the box touch a panel, a chip or the radar. The nearest is `game-split`: 18 px from player 1's panel (x 233 to 251), and 18 px from player 2's (x 873 to 891).
  - **N34 is closed**, as the customer's "Överst i mitten" is now met where it is free.

### Still open from round 8

- **N29** stands:
  - In `game-ball` the ball and its carrier lie under the faded radar.
  - In `game-collect` the arrow to the red bot (x 541–550, y 16–27) still lies on the box's top left corner. The box now begins at x 544.
- **N30** stands. In `game-objects` the box is at the same place as in round 8 and still covers the top of the sun's red ring.
- **N28, N31, N33 and N35** stand. The marks, the strips, the panels' widths and the cases not seen are unchanged.

### New findings

#### N36. The goal box's headlines are now in the headings' face in small letters. **Notering**

- **What:**
  - The box's headlines ("Sista skepp kvar", "Röda 0 - Blå 1", "155 s kvar, först till 3", "Överlev vågorna") are now Audiowide in small letters.
  - `0126` once left Audiowide's small letters out of the display because they run together at small sizes (round 4's B1).
  - Enlarged 8×, every letter here is whole and apart, the crowded size included (`game-crew`, `game-classes`). The narrowest spot is "till" in the crowded box: three 1 px strokes each with a blank column between them.
  - Audiowide's "v" is a sharp check mark ("kvar", "Överlev vågorna").
- **Why it matters:** it passes the review's rule. At 150 % and 200 % text, and in English, no picture shows it (N35).

#### N37. Two rows of `0130`'s test table are not indented. **Notering**

- **What:**
  - In `docs/adr/0130` at `96dc32dd`, the table of `HudLookTest` stands under a list item, its rows indented two spaces.
  - The two new rows have no indent:
    - `theNameKeepsItsSizeAsTheSpeedGainsFigures`, line 111;
    - `aHeadlineKeepsItsCaseAndItsGaps`, line 112.
- **Why it matters:** in a Markdown viewer the table likely breaks at those rows (*antaget*, not looked at in a viewer). It is a document's form, not an image.

### Verdicts

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `editor-testplay.png` | approved | The box in the screen's middle, clear of the panel and of "PROVSPEL"; the name steady. | `9c6a064c639325484a12cd9b8130c918d8551f64ad51ba6937c4ca5dbf4277b2` |
| `game-atmosphere.png` | approved | "Sista skepp kvar" as written, "MÅL" at full strength; the names steady. | `a6530561c88aae6e23a3305fcb063924e8460db2d445d9b9b7f5d26a3e71643b` |
| `game-ball.png` | approved | "160 s kvar, först till 3" reads apart (B3 closed). The framing is as in round 8 (N29). | `ae6b7d2dc2b60e3d1fe1ce6c26101446f509194d762fead8b85ad952a5f6edce` |
| `game-battle.png` | approved | "155 s kvar": the "s" is a small letter 7 px after the number. The framing is as in round 8. | `b4f7cbbf908a1444555e2796097eb484328403867e9b6fbd33694e5ed7b3438e` |
| `game-classes.png` | approved | Four crowded displays; the names steady; the box in the middle, "MÅL" 6.4 : 1. | `a03ffff1153b6b9964f67f0e11bd2fab3e62fbe2b6ac2e6457ae93529f808366` |
| `game-collect.png` | approved | "168 s kvar, först till 20" (B3). The arrow on the box's corner stands (N29). | `75beeb75d0eba6c0819c83226fd8aeea1eaf06f761b1445b41eabbba1e64f968` |
| `game-crew.png` | approved | "178 s kvar, först till 3" whole in the crowded size (N36). | `4f3e5430045347ca3f5dc30e4ad01d533f45c62e9f7a896ebaaa662c1f5660e5` |
| `game-door-map.png` | approved | The box in the screen's middle over the map; the map's frame under its ground. | `4c9ca4b038f95c4a0404a6f6b7d5fccb0b9fd5d39de5ab4c53380ed3080ce0c1` |
| `game-door.png` | approved | The box in the screen's middle (N34). | `c6b25c5e583095d6a777aee0379f572e7aeaa91f80cf85e165c8234d9e153ed7` |
| `game-enemies.png` | approved | As the other duels. | `da9a878433dbed799b74e06716f22e7c19f4b343e8ad3436e666c7b89ec9e65e` |
| `game-flag.png` | approved | "155 s kvar" (B3); the name the same at "FART 169" as at "FART 0" without lives. | `e8671b7cfe36cf4d0ade7a32d82a95e3701da76f5033697d143a575246be2d33` |
| `game-hold.png` | approved | "160 s kvar, först till 60" (B3). | `8176330800cd7e25f635cd7f91c78034d9cd124ddfb865c34c29af2c95b19057` |
| `game-map.png` | approved | The box in the screen's middle; the typed text as before; "▷99" with the name at its least size. | `fa6abe2d0dda6dbe3c69eb95f479eead508f8e70068fe9710e088bf36fe5bfd9` |
| `game-marks.png` | approved | As the other duels. | `d060d73ffc81cf13a7ab384d4c0a5cc4c324ab2670b45f5b558598efaf76306b` |
| `game-mission-together.png` | approved | "Tid kvar 148 s" (B3); each box keeps its place between the panels. | `a9cf87be771d1470bcb4e1173f816e658a1fe648065cc59d82ce4f9643a1e19e` |
| `game-mother-combat.png` | approved | The name steady at "FART 80" and "FART 7". | `fff54cf9e5ee4875858dedb1b474e5712f8173ef5a362a6867fbbdc01b3f06b4` |
| `game-mother.png` | approved | As above. | `746e915bc8455fed2865d88a0486795c3aca13b3b7be93da1ead774772345dfe` |
| `game-objects.png` | approved | As in round 8; N30 stands. | `d1c1555702234738381fb7729222040a41ad48d9568bb44bc4a5695e0d330772` |
| `game-race.png` | approved | Unchanged from round 8 (byte for byte), approved there. | `d421dbc65fa6ee1f989a75e7b79d64baca96e83aed347471c0daa1ad0474b8ed` |
| `game-shared.png` | approved | The name steady at "FART 61". | `997108da0abc8ce35df906d53fd8fe5c53a00fdd317c79df7d1595f428d27d9e` |
| `game-shield-parts.png` | approved | Cleo's name the same at "FART 104" as in `game-classes` at "FART 0". | `31e21b96b9cc075b7abd509bc6d2c26894517316327e526f47d86add851b54e7` |
| `game-shield.png` | approved | As `game-classes`. | `fd991277cf042f89ffd085a063f5061134d14cfd093d04f440e5f917d5022406` |
| `game-split.png` | approved | A box in the middle of each half, 18 px clear of the panels. | `26037dfc91661f896ca0889a02bf53a05373b2d0b5f79cb8e9e2e0e043998efd` |
| `game-team-results.png` | approved | Unchanged from round 8 (byte for byte). B3's fix did not change the battle's framing, so round 8's approval stands. | `902e594a15fe75bb4c8e08b0d83debba37611c86d62f3824789175a3e6b9eaf7` |
| `game-tether.png` | approved | Both names the same size, at "FART 0" and "FART 116" (B4). | `38abb454632093da37fa60514877698cdb82d78197c8129b422fdd863060027d` |
| `game-tutorial.png` | approved | The box in the screen's middle, the whole step text whole. | `1bc6b962b3f3fa1ffb1b9dde8892420f31d56c35003c55832d565462baf0cbbb` |
| `game-waves.png` | approved | "Våg 1 av 6   Fiender kvar 3" with its 15 px gap (B3). | `4a155610a70897779e1cc69857029ca9d0fc0ef5e8f2b70ec3980a6c2c1c5abf` |
| `game-wormhole.png` | approved | The names the same at "FART 251" as at "FART 0". | `285805c351127bd4e9d43962f224ae764836f46ad26d07f834d1e34bd8d27416` |
| `game-worn.png` | approved | As the other duels. | `f3f63bc7b1cd74b3dcb2c0938e8cc3f583229f088699a695545775e78c9733bd` |

### Verdict

- **Approved:** all 29 renders from `96dc32dd`, with the SHA-256 values above. They supersede round 8's values, except for `game-race` and `game-team-results`, which are the same files. They can be installed in a `golden` commit.
- **Closed:** B3, B4, N32 and N34, in the pictures.
- **Still open:** N28 to N31, N33 and N35, all Notering.
- **New:** N36 and N37, both Notering.
- **No Hinder and no Brist remain** from this round.
- **For a person in play:**
  - the header staying steady as the speed changes;
  - the marks;
  - FX_R03.05;
  - the team modes' framing;
  - the goal box fading.
