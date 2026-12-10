# Image review, wave W8, gate round 3: nine probe images at commit cf3bc71

Reviewer: `bildgranskare`. Date: 2026-12-10. Platform: macOS 26.2, Apple M1 (`macos-aarch64`).

## Setup

- **The images.** The builder's render is in `gate8/render-r3/`. Its `commit.txt` reads `cf3bc71`, the tip of `w8`. The worktree `w8m` is at `cf3bc71`.
  - I did not render, and I did not run Gradle.
  - `render-r3.log` ends "BUILD SUCCESSFUL". Its logged errors are what the probe sets up: the lab's missing level for `lab-failure.png`, and no audio voice, 126 times.
- **What I wrote.** Only this report, plus crops in `scratchpad/r3crops/`. I changed nothing in `w8m`. I installed, copied and changed no reference.
- **Round 2's 26 approved images.** I joined `approved-r2.sha256` with `render-r3.sha256`:
  - 18 are byte-identical, as the brief says. They need no new look.
  - 8 moved: `editor-mother`, `game-ball`, `game-battle`, `game-classes`, `game-flag`, `game-mission-together`, `game-team-setup` and `lab-screen`.
  - `approved-render-r2/` still checks against `approved-r2.sha256` (`shasum -c`, no failure).
- **The installed references** in `w8m`'s `golden/macos-aarch64/` (30 files):
  - 23 are byte-identical to the r3 render.
  - 7 differ. They are round 2's seven "changed references", which are not installed yet. Six of them are byte-identical to round 2's approved files. The seventh is `lab-screen.png`, which moved again (below).
  - So no older reference moved.
- **The ten images without a reference** (`distorted`, `norings`, `world`, `screen`, `chain`, `editor-testplay`, the `lab-*` images) are byte-identical to round 1's render.

**Verdict: no Obstacle, no Defect. All nine images are approved, `game-team-results.png` included.**

- Round 2's D5 is closed: the title now reads "Blå laget vann  1 - 2".
- There are 6 new Notes, N27 to N32.
- Two of the brief's reasons for the changes are not what moved the images (N30). Every change I traced is intended.

## The nine images

All are 1280 × 720. Pixel counts are against round 2's image with no tolerance (my `imgtool diff`).

| Image | Verdict | What changed, and why | What is wrong | SHA-256 |
|---|---|---|---|---|
| `lab-screen.png` | **Approve** | 78 px, only columns 41–48 and rows 592–603: "(93" became "(94 till nedanför)" | Nothing | `af8bf00772e1b0eb7ac7e7eb443fa8cf5456623b6d540160b073f7c38e4bdb51` |
| `editor-mother.png` | **Approve** | Skyddet and its ring gone from the canvas, the list and the overview map | Nothing | `c119f849751a2e6f4a99b965917d241fdfd1b6abe13376e44058642738ecbe7f` |
| `game-classes.png` | **Approve** | New hull and shield numbers, the Scout's acceleration, and the bots' moment | Nothing that holds it back. N24 as before | `55a824e1724fe58de121cac71bcf1189d9cf511e39b3e5691698b5e4a87778b4` |
| `game-battle.png` | **Approve** | The two bots moved to the top; the score is 0–0 | Nothing that holds it back. N18 as before | `3f618a7f80f1dca7e85547fd9f24c55fb9d69606dda14684eeedbfcbb7ad50df` |
| `game-flag.png` | **Approve** | A new frame: the red flag at home in its base, and the blue flag carried | Nothing that holds it back. N31 | `d4b90bf3f00881c3a20e4139fe8d89345d1e21c745bd11351318db649992635d` |
| `game-ball.png` | **Approve** | A new frame: a bot tows the ball, and the picture is no longer raised | Nothing that holds it back. N31, N18 | `028d13bf86e706d7997117e2196d32ea720535001d5b06dc0e4b3b7abb2426d5` |
| `game-team-setup.png` | **Approve** | Only Fyrklövern's description, rows 549–616 | Nothing | `0f3a5ea02f9cf69c6f41096f5c295ad3dcd1b5dca266d5ac97ed958e426a8408` |
| `game-mission-together.png` | **Approve** | New start points: the ships stand in the base at rest, at close zoom | Nothing that holds it back. N29 | `bfc9c74c2610c225ab4c49417b458915b8af20d15c358fab333eae9c669eb467` |
| `game-team-results.png` (first approval) | **Approve** | "Blå laget vann  1 - 2", a match played to the clock | Nothing that holds it back. N27, N28 | `83d3886fda908ca9958f43d5f36ffcb7ca95be12c28437574d122052bb3977e7` |

### `lab-screen.png`: approved

- **Old and new at 4×, one over the other.** Only the "3" became a "4". Every other pixel is round 2's.
- **The count is right.** The panel shows 24 rows, from `ship.radius` to `camera.baseView`, and 24 + 94 = 118.
  - `assets/data/tuning.json` has 118 values, `mode.dryTime` among them (line 120).
  - `granssnitt.md` gives version 8 as 118 names.

### `editor-mother.png`: approved

- **What moved: 19,995 px, in four places only.**
  - Rows 96–282, columns 363–566: the planet Skyddet and its pull's ring are gone from the canvas. The space they left is clean.
  - Rows 421–511: the object list lost "Skyddet (kropp)", and the rest moved up one row. The list is now "spawns[0] (startpunkt)", "stationen (zon)", "anfallet (väg)" and "Härskaren (moderskepp)", with the last one chosen.
  - Rows 522–535, columns 109–122: the planet's dot is gone from the overview map.
- **What did not move:**
  - Härskaren, its path `anfallet` with its arrow and end mark, the zone `stationen` and the start point;
  - the panel's fields (enemy-carrier, x 800, y 2000, 0 grader, Lag 1, "följ väg", "anfallet");
  - "Inga fel."
- **The cause.** This agrees with `levels/belagringen.json` at `cf3bc71`: `"bodies" : [ ]` and `gravityRole` "none" (commit `612893d`).
- The test's name, "the editor draws a mother ship where the level places it with its panel", is still met in full.

### `game-classes.png`: approved

- **The displays** (who flies what is from `RenderProbe.renderClasses` and `0093`):

  | Seat | Class | Now | Round 2 | Why |
  |---|---|---|---|---|
  | Spelare 1 | Defender | Skrov **210**, Sköld 85 | 180, 85 | `0093`: hull 180 → 210 |
  | Spelare 2 | Scout | Skrov **80**, Sköld **10**, Acceleration **236** | 90, 20, 209 | `0093`: hull 90 → 80 and shield 60 → 50. Player 1's laser takes 40 in both frames (60 → 20, now 50 → 10). `0090`: the engine is 1 900 → 2 150, and 2 150 / 9.1 = 236 |
  | Cleo (bot) | Bomber | Skrov **165**, Fart 0 | 180, Fart 47 | `0093`: hull 180 → 165. It now rests (`0092`) |
  | Dag (bot) | Fighter | Skrov 100, Sköld 50, Energi 99, Massa 13.5, Bomber 4 | Energi 69, Massa 13.0, Bomber 3 | Unchanged class. In round 2 it had dropped a bomb; here it has not |

  - The Scout's acceleration is not in the brief. It comes from `0090` (commit `3f88da3`), and it is intended (N30).
- **The world (3× and 8×):**
  - Player 1's green laser runs to player 2's ring.
  - Player 2's yellow spread shots and its missile are in the air.
  - Dag fires a red cannon shot under it.
  - Cleo, white, rests with its laid mine at its left side. The mine is an orange spiked ring with its large faint red ring. In round 2 Cleo was flying away from the mine with its exhaust behind it.
- **What still holds:**
  - The four outlines and their heading arrows are told apart at 3×.
  - Every ship is clear of the four displays and of the radar.
- **N24 as before.** No rocket is in flight: Cleo's energy is 120 in both frames. So the bomber's only "weapon" in the still is its mine.

### `game-battle.png`: approved

- **What moved: 5,794 px.**
  - The two bots left the middle (rows 410–491) for the top of the level. At 5×:
    - an ember ship with a blue ring at about (850, 85), heading right;
    - an ember ship with a red ring at about (937, 87), heading down and left;
    - shots and exhaust round both.
  - The score line reads "Röda 0 - Blå 0" in both displays (it was 1–0).
  - The radar's marks moved with the bots.
- **The people's ships, the level, the planets and both displays' other lines are pixel for pixel round 2's.**
- **Clearances:**
  - The bot at x 937 ends about 80 px left of player 2's display, whose text begins at column 1030.
  - Every ship is clear of the radar.
- **What the test needs.** The name asks for "each ship's team ring and the points with every own ship clear of the displays". All four rings are visible, and the points are on both displays.
- The red ring on an ember ship is weak in contrast (round 1's N2, a W9 matter).

### `game-flag.png`: approved

- **A new frame.** The shared camera now shows almost all of Dubbelstjärnan.
- **What is drawn (6× and 4×):**
  - The red base at the left, about (103, 332). The red flag, a red pennant on a white pole, stands at home in its middle. Player 1 (green, red ring) is just left of the flag, and its nose arrow crosses the pole.
  - The blue base at the right, about (1188, 332), empty.
  - The carrier: an ember bot with a red ring at about (1008, 338), with the blue flag (a blue pennant on a white pole) over it.
  - Another bot (blue ring) at about (70, 478). Player 2 (yellow, blue ring) at about (1150, 606).
- **The displays agree with the world.** Player 1's reads "Er flagga står hemma" and player 2's "Er flagga är tagen".
- **Every ship and both flags are clear** of the displays (rows 14–170) and of the radar (columns 560–720, rows 583–679).
- **The radar** shows the carrier with its flag, the empty blue base, and both people.
- **What the test needs.** "A carried flag clear of the radar and where each team's flag is" is met better than in round 2: the world view now holds both flags, one at home and one carried. This shows round 2's N19 in a match still (N31).

### `game-ball.png`: approved

- **A new frame.** The picture is no longer raised.
  - The ceiling is at row 42, the floor's top line at row 651, and the floor wall's bottom at row 703.
  - Two platforms are at rows 245–270. The goals are red at about (145, 423) and blue at about (1135, 423).
- **The ball (4×).** It is a white disc at about (751, 617), in the air. A red-ringed bot at about (760, 598) tows it on a white line. This is the bots hooking a grounded ball (`0092`, commit `142ba19`).
  - The radar's right edge is at column 720, so the ball is 31 px clear of it.
  - Both goals are clear of the radar and of the displays.
- **The radar is drawn faded.** A blue-ringed bot, with its exhaust, is under it at about (636, 624), and is plainly visible through it. Bots are not what `0089`'s rule frames, so this is the rule working. It is the first still that shows the radar faded, over a ship (see N31).
- **The people** rest on the floor at about (106, 648) and (1173, 648), clear of everything. Their predicted paths run down through the floor (N5).
- **N18 again.** The ceiling line at row 42 runs along the bottom of the displays' second line, "Skrov 100   Sköld 50", at the baseline. The side wall at x 30 runs through the left display. Both read at 1×.
- **What the test needs.** "The ball and both goals clear of the radar" is met. The case that `0089`'s raise was made for, the ball at home on the floor over the radar, is no longer in the still (N31).

### `game-team-setup.png`: approved

- **What moved: only rows 549–616, columns 48–546,** the level's description.
- **The new text** is the one in `levels/fyrklovern.json` at `cf3bc71` (commit `4c0df3f`): "Fyra planeter i en ring kring mitten, … och runt planeterna kan man ta fart mot målen."
  - It is now five lines and ends at row 616.
  - The help is at row 672, so nothing overlaps. Every line ends by column 546, and every glyph is whole (2×).
- **Every row above it** is round 2's, pixel for pixel: "Strid", the limit, the length, 16 ships and two teams.
- **The cause** is not the bots or the class values, as the brief says (N30).

### `game-mission-together.png`: approved

- **Why it moved.** `0091` moved Kristallringen's start points from x 1 300–1 500 to x 1 150, y 3 200–3 800 (`levels/kristallringen.json`). They are now inside the base and beyond Dimjätten's range of 3 400 e. `0091` line 146 foresaw this image moving.
  - As a result both ships are at rest ("Fart 0"; it was 23 and 22).
  - Each pane's camera is at close zoom, and no crystal and no planet is in either pane's world view.
  - This is not the bots or the class values (N30).
- **What each pane shows,** checked against the level's coordinates (about 1.04 px per e):
  - The pane's own ship in the middle: player 1 green at (320, 360), player 2 yellow at (960, 360).
  - The partner 200 e away.
  - The base `basen`'s left and lower edges, at x 1 100 and y 3 100 in player 1's pane, and its corner at x 1 100, y 3 900 in player 2's pane.
  - The edge of Dimjätten's pull, the curved line at about x 1 200.
  - A pale yellow arrow at the pane's right edge. It is the mission's goal arrow (`Radar`, lines 82–94, `Palette.FLAME`), pointing to the middle of the base, (1 500, 3 500), which is just outside each pane. I checked its place on that line in both panes.
- **The radars.** Player 1's radar is at full strength. Player 2's is faded, because player 1's ship lies under it at about (960, 568). Each radar shows Dimjätten with its ring of crystals, the base and both ships.
- **Text.** Both panes carry the display, the step ("> Kristallerna ligger i en ring tätt intill Dimjätten. Flyg dit, men inte rakt på:") and the two shared goals, (0/6) and (0/1) (valfritt). Every line is whole.
- **What the test needs.** "A pane each with the step and the shared goals" is met.
- **What the still shows less of** is Samlaren itself: the crystals and the giant are on the radar only. That is the start of this mission as it now is, so I do not hold it against the image.
- See N29: in player 1's pane, player 2's ship lies under the step's text.

### `game-team-results.png`: approved (first approval; D5 closed)

- **The title** reads "Blå laget vann  1 - 2". That is good Swedish, and it is the text of `sv.json` line 1233, `"{0} laget vann  {1}"` (commit `32a54f4`). D5 is closed.
- **The frame is new.** The match no longer ends 3–0 at 67 s. It runs to the clock: 2 min, and both people show flygtid 122 s (`GameMatch`'s 2 s end included).
- **The table, checked:**

  | Row | skott | träffar | nedskjutna | förluster | flygtid |
  |---|---|---|---|---|---|
  | Spelare 1 | 0 | 0 | 0 | 0 | 122 s |
  | Spelare 2 | 0 | 0 | 0 | 0 | 122 s |
  | Ada (bot) | 326 | 37 | 1 | 2 | 118 s |
  | Bruno (bot) | 311 | 42 | 2 | 1 | 120 s |

  - Kills and losses both add up to 3. Nobody crashed.
  - Read, as in round 2, not seen: seats alternate teams, so Ada is red and Bruno is blue.
  - Red's 1 is Ada's one kill, and blue's 2 are Bruno's two, so this frame's table and score agree. Round 2's N17 is not visible here. Its rule has not changed, so it stays open as a question for play.
- **What reads:** "> Till menyn", the headings, the four rows and the help "Upp och ned väljer rad   Enter väljer".
- **What crosses the text** (N27; it extends N18):
  - The level's bottom wall line runs through the help.
  - Two bots and their shots lie on the heading "nedskjutna".
  - Wall lines pass by the title and the first column.
  - Everything still reads at 1×.
- **The score's order** is a wording question (N28).
- **Why I approve it.**
  - What the test is named for, "the results name the winning team and the points", is right and readable.
  - What crosses the text is how the results are drawn over the world, as in the approved `game-results.png` (W7). It is not a fault of this frame, and a reference will hold it until W9 changes it.

## Findings

No Obstacle. No Defect. Round 2's D5 is closed.

### N27: the team results are drawn over the world with nothing behind the text, and here the world crosses it

- **What.** In `game-team-results.png`:
  - The level's bottom wall line (row 680, colour about (71, 157, 255)) runs through the lower half of the help "Upp och ned väljer rad   Enter väljer", from column 128 on. At 1× it reads as a line struck through the text.
  - Ada and Bruno, ember ships with red and blue rings, lie with their shots and exhaust on the heading "nedskjutna", at columns about 230–300 and rows 112–140.
  - The wall lines at x 128 and x 160 pass beside "Till menyn" and through the title's "laget", and the one at x 160 touches the "3" of 326 and 311.
- **Why it matters.** It is the first screen after every team match. It reads at 1×, but less easily than a menu does. Round 2's frame showed the same thing more mildly (N18).
- **Grade:** Note. It is the results' look since W7, and it belongs to W9's menu and text pass. A backdrop behind the results' text, or a dimmed world behind it, would end it.

### N28: the winning team's score comes second

- **What.** "Blå laget vann  1 - 2". `GameFlow.resultTitle` (lines 1768–1779) joins the scores in team order, red then blue, as the display does ("Röda {0} - Blå {1}").
- **Why it matters.** Read alone, "Blå laget vann  1 - 2" puts the winner's 2 last. In English, "Blue team won  1 - 2" does the same.
- **Grade:** Note. It is the builder's and the customer's choice; it is consistent and not wrong. Two possible wordings:
  - the winner's score first, "Blå laget vann  2 - 1";
  - the teams named, "Blå laget vann  (Röda 1 - Blå 2)".

  Either would move only the title's rows.

### N29: in a split screen, the partner's ship can lie under the step's text, and the goal arrow is in player 2's colour

- **What.** Both are in `game-mission-together.png`.
  - **The partner under the text.** In player 1's pane, player 2's ship, about (320, 150), lies under "Dimjätten. Flyg dit" of the step's line, and the text is drawn over it.
    - `0089`'s rule keeps each pane's own ship clear of its displays, not the partner's.
    - The partner is 200 e away at this pane's zoom of about 1.04 px per e, which puts it under the text.
  - **The arrow's colour.** The mission's goal arrow is `Palette.FLAME`, sampled (255, 242, 153). Player 2's ship is (255, 255, 181). In both panes the arrow is pale yellow like player 2.
  - **What the arrow points at.** It points to the base's middle, where both ships already stand, while the step says to fly to the crystals. Read: `Radar.nearestGoal` takes the goal's place, and for a collect goal that is the base. This is older than W8, and it shows now only because the base's middle is just off each pane.
- **Why it matters.**
  - FX_R14.19 asks that players be told apart by colour and shape. The arrow differs in shape, but a player can read a yellow arrow as "player 2 is there".
  - An arrow toward where one already is may not help.
- **Grade:** Note, for a person to judge in play. None of it is a fault of this image.

### N30: two of the brief's reasons are not what moved the images; one change is not in the brief

- **What.**
  - **`game-team-setup.png`** moved only in the description's rows. The cause is Fyrklövern's new description (commit `4c0df3f`), not the bots or the class values: the rows of the setup did not move at all.
  - **`game-mission-together.png`** moved because `0091` moved Kristallringen's start points (`0091` line 32; it foresees the image at line 146). Samlaren has no bots, and its two fighters' values did not change.
  - **`game-classes.png`** also shows the Scout's acceleration 209 → 236, from `0090`'s engine (commit `3f88da3`). The brief names only `0093`.
- **Why it matters.** A review should know what moved an image. All three causes are intended and recorded in an ADR, so nothing here is a fault.
- **Grade:** Note.

### N31: what the stills hold has moved, for better and for worse

- **Better.**
  - `game-flag.png` now shows a flag at home in its base in a match: the red flag in the red base. This answers round 2's N19 in the stills. The moment of taking it is still for play.
  - `game-ball.png` now shows the radar faded over a ship. Round 2's N20 was about the radar fading over a team object (a crystal or the ball), and no still shows that yet.
- **Worse.**
  - No still now shows `0089`'s raised picture: the ball at home on the floor under the radar, which was round 1's D1 for `game-ball.png`. In this frame a bot has already lifted the ball.
  - The raise is held only by `SharedFramingTest`. I read its statement in round 2 and did not run it.
  - Round 2's N21 (space below the floor, the ceiling hidden) is therefore no longer seen in any still.
- **Why it matters.** The image reference no longer guards the camera rule's hardest case. Because the bots changed, it now shows a different moment.
- **Grade:** Note. If the builder wants the raise held by an image, the probe could photograph Boll earlier, before a bot reaches the ball, or add a frame. That is the builder's choice; the present image is right for its name.

### N32: the team results' probe now runs close to its limit

- **What.** `RenderProbe.renderW8Menus` waits at most 60 × 130 frames for the results. The match now ends at the clock, 122 s, so 8 s are left.
- **Why it matters.** A longer end would make the probe throw ("the match of Strid did not end with its points"). That would fail loudly, not draw a wrong image. It is worth knowing if the time or the end's wait changes.
- **Grade:** Note.

### Round 2's open Notes

N16 to N26 are not touched by this round, except as said above:

- N17 is not visible in this frame.
- N18 is seen again in `game-ball.png` and, more strongly, in `game-team-results.png` (N27).
- N19 is answered in a still (N31).
- N21 is no longer seen (N31).
- N24 is as before.

## Install list

When the `golden` commit is made, take these 27 W8 files from the render at `cf3bc71` (`gate8/render-r3/`) into `client-gdx/src/test/resources/golden/macos-aarch64/`.

- Each must have the sum given. A file with another sum needs a new review.
- **The nine of this round:**

```
af8bf00772e1b0eb7ac7e7eb443fa8cf5456623b6d540160b073f7c38e4bdb51  lab-screen.png
c119f849751a2e6f4a99b965917d241fdfd1b6abe13376e44058642738ecbe7f  editor-mother.png
55a824e1724fe58de121cac71bcf1189d9cf511e39b3e5691698b5e4a87778b4  game-classes.png
3f618a7f80f1dca7e85547fd9f24c55fb9d69606dda14684eeedbfcbb7ad50df  game-battle.png
d4b90bf3f00881c3a20e4139fe8d89345d1e21c745bd11351318db649992635d  game-flag.png
028d13bf86e706d7997117e2196d32ea720535001d5b06dc0e4b3b7abb2426d5  game-ball.png
0f3a5ea02f9cf69c6f41096f5c295ad3dcd1b5dca266d5ac97ed958e426a8408  game-team-setup.png
bfc9c74c2610c225ab4c49417b458915b8af20d15c358fab333eae9c669eb467  game-mission-together.png
83d3886fda908ca9958f43d5f36ffcb7ca95be12c28437574d122052bb3977e7  game-team-results.png
```

- **The other 18.** Use round 2's sums for them, as listed in `gate8/approved-r2.sha256`. They are byte-identical in `render-r3/`.
  - 6 replace references: `game-menu`, `game-campaign`, `editor`, `editor-mission`, `editor-campaign` and `editor-campaign-long`.
  - 12 are first references: `game-collect`, `game-hold`, `game-ranking`, `game-tournament`, `game-mother`, `game-mother-combat`, `game-atmosphere`, `editor-team`, `editor-atmosphere`, `game-setup-bomber`, `game-tournament-setup` and `game-tournament-end`.
- **After copying,** run `shasum -a 256 -c` in the target folder on the nine lines above and on `approved-r2.sha256` without its 8 moved lines. That checks all 27.
- **Expected after installing (assumed, not seen):** `aTeamMatchsResultsNameTheWinningTeamAndThePoints` runs and passes too, and no W8 image test is left skipped.

## What a person must check in play

I cannot judge motion, sound or feel. In addition to round 2's list, a person should look at:

1. **A team match's results:**
   - Can the table and the help be read with the world's walls and ships behind them? (N27)
   - Is "Blå laget vann  1 - 2" clear? (N28)
   - Do the kills and the score agree when a kill comes in the last two seconds? (N17)
2. **Samlaren flown by two in a split screen:**
   - Is the partner's ship hidden under the other pane's text when the two fly close? (N29)
   - Is the yellow goal arrow taken for player 2?
   - Does an arrow toward the base, before any crystal is taken, help or mislead?
3. **Boll on Brunnarna from the start:**
   - Does the picture rise while the ball lies on the floor under the radar, and fall again when a bot lifts it? No still shows this now. (N31)
   - Can a bot towing the ball be told from one fighting?
4. **Erövra flaggan:**
   - Can the flag at home be seen when a ship sits on it, as player 1 does here?
   - Watch the moment it is taken. (N19, N31)
5. **The classes:**
   - Does the Scout at 80 hull, 50 shield and 236 e/s² feel quick and worth choosing, or fragile, or too strong?
   - Does the Defender at 210 feel tough enough? (`0093`, `0090`)
   - Does a bomber laying a mine and then resting on it look intended?
6. **Belägringen in the editor and in play:** does it look the poorer without Skyddet? (`0091`'s question)

## What I checked, and what I did not

**Looked at with my own eyes:**

- All nine images whole at 1×.
- Round 2's image beside each of the eight that had one.
- In crops of 2× to 10×:
  - Cleo and its mine (8×) and the middle of `game-classes.png` (3×), old over new;
  - the bots in `game-battle.png` (5×);
  - the red base and the carrier in `game-flag.png`;
  - the radar and the ball, and the left display, in `game-ball.png`;
  - the description in `game-team-setup.png`, old over new;
  - the tail of the tuning list in `lab-screen.png`, old over new;
  - player 1's pane, the two goal arrows and player 2's radar in `game-mission-together.png`;
  - the title, the table and the help of `game-team-results.png`.

**Compared by numbers:**

- The SHA-256 sums of the 26 round-2 files against the r3 render; of the 30 installed references against it; and of the ten images without a reference against round 1's render.
- Each of the nine against round 2's image: pixel count and rows. `game-team-results.png` was compared against round 2's rejected image.
- Colours sampled: the arrow, player 2's ship, and the wall line under the help.

**Read:**

- `0093` whole. In `0090`, the Scout's engine and `mode.dryTime`. In `0091`, its parts on Kristallringen, the descriptions and the images.
- The diffs `5a1aaac..cf3bc71` of the ship files, Belägringen, Brunnarna, Dubbelstjärnan, Fyrklövern, Kristallringen, Samlaren, `sv.json` and the tuning panel.
- In `RenderProbe`: `renderClasses`, `teamProbe`, `renderW8Menus` and the scene of `game-mission-together.png`.
- The test names in `GameRenderTest`, `GameFlow.resultTitle` and `Radar`'s arrows and `nearestEnemy`.
- The tail of `render-r3.log`.

**Not done:**

- I did not render or run any test, and I did not see the `golden` commit or the tests run on it.
- Who sits on which team in the results is read from `0081`, not seen.
- Motion, sound and feel are for a person.
