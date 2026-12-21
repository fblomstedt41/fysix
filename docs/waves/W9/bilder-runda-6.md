# W9 image review (bildgranskare), round 6: the tables in columns

Commit `ea8de4ea` on `main`, "feat(client): the tables of the results and tournament in columns". This round judges the five references that change because of it. The reasons are in `docs/adr/0128`. It answers the customer's "bara en textlista" for the results, the tournament and the ranking (the plan's step 3). The architecture review of it is `docs/waves/W9/arkitektur-runda-3.md`.

## What was done

- **Rendered myself:** `./gradlew :client-gdx:renderProbe --rerun` in the clean worktree `scratchpad/wt-hud2`, detached at `ea8de4ea` with `git status` empty. Exit code 0, files freshly written (04:21).
  - My render is byte for byte the same as the lead's `scratchpad/render-tables1/` in every file but the two `timing*.properties`, which hold times.
- **Compared all 56 references** on `main` (up to `e5780741`) with my render. 51 are identical. Exactly the five below differ.
- **Measured where they differ** (a small Java program reading both PNGs, also on crops):
  - **`game-ranking`, `game-tournament`, `game-tournament-end`:** every changed pixel lies round the table.
    - The boxes are (16,150)–(484,319), (16,228)–(504,420) and (16,200)–(504,357).
    - Outside the table's rows, no pixel changes by more than 8 per channel, and only within about 40 px of it: that is the glow of the new blue heading and rule.
    - Beyond that, the title, the menu's rows, the text above and below and the key help are byte-identical.
  - **`game-results` and `game-team-results`:** the change reaches (16,32)–(747,697), for two reasons.
    - The table is wider: 48–713 px, where it was 48–611, because the columns are now 18 px apart.
    - The menu's dark backdrop is sized to the widest line, so its right edge moves from x ≈ 620 to x 720. The strip x 620–720 of the world is now dimmed under it, from the top of the backdrop to its foot.
    - Elsewhere in the backdrop no pixel changes by more than 9 (`game-results`) or 11 (`game-team-results`) per channel, within about 40 px of the table: that is the heading's glow.
    - To the right of x 760 not one pixel changed in either image.
- **Measured the columns:** I took the right edge of the ink of each heading word and each cell, row by row:
  - `game-results`: the heading ends at 158, 216, 305, 378, 451, 510, 576, 647, 712. The row ends at 158, 217, 306, 379, 452, 510, 575, 646, 713.
  - `game-team-results`: the same heading, and four rows within 0–3 px of it.
  - `game-ranking`: the heading ends at 161, 233, 290, 372, 449. The four rows end within 2 px of it.
  - `game-tournament` and `game-tournament-end`: the heading ends at 188, 245, 327, 404, 462. The rows end within 3 px of it.
  - Where a cell ends 2–3 px short of its heading, its last digit is a 1 or a 2. The digits have one width (FX_R16.17), and those glyphs' ink stops before their width does. So every cell is set against its column's right edge, as `0128` says. Its test holds this to half a pixel of the drawn advance.
- **Measured the rule and the gaps,** pixel by pixel:
  - **The rule** is two rows of faint blue (`16416a`, `174065`): at y 281–282 in `game-results`, 181–182 in `game-team-results`, 217–218 in `game-ranking`, 291–292 in `game-tournament`.
  - **Above the rule:** the heading's lowest ink, the descenders of "flygtid", "slungor" and "oavgjorda", ends one row higher (y 279 in `game-results`). So there is one blank row between descender and rule, with only glow in it, and no letter touches the rule.
  - **Below the rule:** the first row's ink begins two rows lower.
- **Measured contrast** of the heading in `SOLID` (stroke `3193d8`–`3297dd`):
  - Brightest pixel of the text against the darkest ground, as in rounds 4 and 5: 5.9 to 6.2 : 1 in all five.
  - More strictly, the stroke against the median of the box round the heading, which is the glow's halo (`072143`–`0c2442`): 4.7 to 4.9 : 1. Against the plain ground beside it (`0a0c1b`): 5.8 : 1.
  - The rows are white, as before.
- **Looked** at each old and new image as a whole picture. I also looked at enlarged crops (3× to 4×): both halves of the results table, the team results' last columns beside the planet, and the tournament's table.
- **Read:**
  - `docs/adr/0128`;
  - the commit's file list;
  - `docs/krav/krav.yaml`: FX_R16.16, FX_R16.17, FX_R16.18, FX_R16.20.

## The five renders, one line each

| Image | Verdict | Why | SHA-256 of the render |
|---|---|---|---|
| `game-ranking.png` | approved | Five columns, "betyg … förlorade", in `SOLID` over the rule. Each number stands under its heading's right edge. The names "1. Anna" … "3. David" from the left, all whole. Nothing else changed. | `70299d241d00ea530855ac66b7b5a1fcc9fb393adacfc2da33d6d06198747266` |
| `game-results.png` | approved | Nine columns from "skott" to "slungor", each number under its heading's right edge ("4 s" under "flygtid", "319" under "toppfart"). The backdrop is wider to hold the table (see above and N17). | `7e5a4efabc4ac2d2ce9b2c4dd31b05d82d5422872043511d3bde2d7333b60e10` |
| `game-team-results.png` | approved | The same nine columns, four rows (two players and two bots), all whole. The backdrop's edge moves to x 720, so more of the world is dimmed, and its edge now crosses the two planets (N17). The table's last digit is 7 px inside the backdrop. | `a1dcc7f59cb7af6a1b5a93e7c0fcb4e3f7eec0976e4001e3794157f27bdf9aea` |
| `game-tournament-end.png` | approved | Five columns, three rows, the closing line "Turneringen är slut. Ada (bot) vann." unchanged. | `f582a9507c2a031b239b65092f83700fc436750b2eec02a98763d2c76f3f5c98` |
| `game-tournament.png` | approved | Five columns, five rows ("3." twice, as the tie). The next match's line unchanged. | `5f9b2ddd636a2c82f11dedbf0ab9fa028073cd4c9d5818fe26a7ac261d2dd245` |

The approved files are the lead's `scratchpad/render-tables1/`, which my render reproduced exactly. All five can be installed in a `golden` commit with the SHA-256 above.

## Checked in all five

- **Whole, right way up, no black or broken areas:** yes.
- **The look of `0128`:**
  - The names are set from the left.
  - Every other cell is set against its column's right edge.
  - The columns are 18 px apart at the standard size. The gap from one heading's right edge to the next heading's left edge is 19 to 20 px of ink.
  - The heading is in `SOLID` over a faint rule as wide as the table.
  - There are no bands, and no tab is drawn as a mark.
- **Text whole, inside the picture, nothing overlapping:**
  - No cell is cut, and no "..." appears.
  - No cell touches its neighbour: the narrowest gap is between "2. Cecilia" and its first number in `game-ranking`, 26 px of ink (105 → 131).
  - The rule touches no letter.
  - The tables stay inside the backdrop, by 7 px in the results.
- **Readable:**
  - The heading is at least 4.7 : 1 by the strict measure and 5.9 : 1 by the rounds' measure, so it meets 4.5 : 1.
  - The rows are white text at the same size as before.
- **Confined:** the change is the table, its glow, and in the two results screens the backdrop's new width. The world outside the backdrop is unchanged. The menus' other parts are unchanged.

## Findings

No Hinder and no Brist.

### N17. The results' backdrop is wider and cuts across the world. **Notering (for the customer)**

- **What:**
  - The results table is now 665 px wide (x 48–713), where it was 563 px wide (48–611).
  - The menu's backdrop follows the widest line, so its right edge moves from x ≈ 620 to x 720. The results now cover 56 % of the window's width.
  - In `game-team-results` the edge at x 720/721 runs down through the two planets at (732, 255) and (732, 463). Their left rims are dimmed and the rest is bright.
  - The table's last column ("slungor") ends 7 px from that edge, and the planet's bright rim begins about 9 px beyond it.
- **Why it matters:** nothing overlaps and every text stays on the backdrop. Whether a half-dimmed planet beside the last column looks good is the customer's call. The same was true before at x 620 for the world's grid and walls.

### N18. The tables and the title's rule have different widths. **Notering (for the customer)**

- **What:** the title's rule is sized to the title, and the table's rule to the table, so the two seldom match. In `game-results` the title's rule ends at x 663 and the table at 713. In `game-team-results` they end at 478 and 713. In `game-ranking` they end at 277 and 450, and in the tournament at 277 and 462.
- **Why it matters:** this is a matter of look, not readability.

### N19. The heading has the least contrast of the menu's texts. **Notering**

- **What:** `SOLID` on the dark ground reaches 4.7 to 4.9 : 1 against the halo of its own glow, and 5.8 : 1 against the plain ground. That meets 4.5 : 1, but with less margin than the white rows or the display's dial names (round 4, 9.6 : 1). The heading's words are the body face at the standard size.
- **Why it matters:** at the standard size it passes. Over a brighter world (the results are drawn over the dimmed match) the margin is small. A person should read a results heading on a real screen, and over a bright part of a level.

### N20. The rule stands one pixel below the descenders. **Notering**

- **What:** in every table the heading's descenders (g, j, y) end one blank row above the rule, and the first row begins two rows below it.
- **Why it matters:** nothing touches, so the check passes. At other text sizes the rounding could close that one row. `ScreenWalkFitTest` measures where texts stand, not whether a rule touches a letter. No picture shows a table at 150 % or 200 % text (N21).

### N21. No picture shows a split table, a cut name, a heading kept on top, or English. **Notering**

- **What:** `0128` does several things that none of the five pictures draws:
  - it splits a table too wide into parts, one under the other;
  - it cuts a name too long with "...";
  - it keeps a table's heading on top while it is read through or scrolled among the rows;
  - it sends a menu in panels back to one list.

  The pictures are all Swedish, at 100 % text, 1280 × 720. `TableTest` and `ScreenWalkFitTest` cover those cases, as `0128` lists, but I have not seen them drawn.
- **Why it matters:** this is like rounds 4 and 5's N3 and N15. A person, or a probe image, should look at the results at 1024 × 640 in English and at the largest text size, read through.

## Round 5's open notes

None of the five pictures shows a radar, a map or a display, so N11 to N16 are not judged again and stand.

## What only a person can judge

- Whether the tables now look thought through and pretty, and answer "bara en textlista" (FX_R16.16, `grindrapport.md`). This includes N17 and N18.
- Whether the `SOLID` heading reads well on a real screen and over a bright level (N19).
- A table read through or scrolled with its heading on top, which is motion, and the split and cut cases (N21).

## Verdict

All five renders in `render-tables1` are approved for installation with the SHA-256 values in the table. The tables are drawn in columns as `0128` says:

- names from the left;
- each number under its heading's right edge;
- the heading in `SOLID` at no less than 4.7 : 1, over a rule that touches no letter;
- nothing cut or overlapping.

The change is confined to the tables, their glow and, in the two results screens, the backdrop that widens to hold them. No Hinder and no Brist.
