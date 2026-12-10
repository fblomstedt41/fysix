# Image review, wave W8, gate round 4: six probe images at commit 16a0993

Reviewer: `bildgranskare`. Date: 2026-12-10. Platform: macOS, Apple M1 (`macos-aarch64`).

## Setup

- **The images** are the builder's render in `gate8/render-r4/`. Its `commit.txt` reads `16a0993`, and the worktree `w8m` is at `16a0993`.
  - I did not render, and I did not run Gradle. I changed nothing in `w8m` (`git status` is clean). I installed, copied and changed no reference.
  - What I wrote: this report, plus crops in `scratchpad/r4crops/`.
- **The render log** (`render-r4.log`) ends "BUILD SUCCESSFUL". Its errors are what the probes set up:
  - the lab's missing level (`levels/flyglabb.json`), for `lab-failure.png`;
  - no audio voice, 7 times;
  - VisUI's libGDX version warning.
- **Sums.** `render-r4/` checks against `render-r4.sha256`, and `render-r3/` against `render-r3.sha256` (`shasum -c`, no failure).
- **What moved.** I joined `render-r3.sha256` with `render-r4.sha256`. Exactly six files differ, as the brief says: `game-battle`, `game-flag`, `game-collect`, `game-ball`, `game-hold` and `game-team-results`. The other 55 are byte-identical.
- **The installed references** in `w8m`'s `golden/macos-aarch64/` (30 files):
  - 23 are byte-identical to the r4 render.
  - 7 differ: `game-menu`, `game-campaign`, `editor`, `editor-mission`, `editor-campaign`, `editor-campaign-long` and `lab-screen`. These are the approved replacements not yet installed, as in round 3.
  - So no installed reference moved.
- **What changed in the code since round 3** (`git log cf3bc71..16a0993`; `git diff --stat` on `client-gdx` and `assets`):
  - `personalities.json` gains `teamOrder` `[Gry, Frej, Holger, Ada, Bruno, Dag, Esme, Cleo]` (`0096`).
  - `DuelSetup.GOALS` and `DEFAULT_GOAL` give first to 3 in Strid, Erövra flaggan and Boll, 20 in Samlarkamp and 60 in Håll zonen (`0094`).
  - The `ai` hold task (`0096` part 1).
  - `be38afd` (sim).
  - Gamepad texts in `sv.json` and `en.json`, which no probe image shows.
  - `belagringen.json` (missions).
  - Nothing in the drawing code beyond `GdxGamepads`.

**Verdict: no Obstacle, no Defect. All six images are approved.**

- Every change I traced is one the brief names.
- There are 4 new Notes, N33 to N36.
- Round 3's N31 "worse" half (the raised picture not in any still) is undone: `game-ball.png` shows the raise again.

## The six images

All are 1280 × 720. Pixel counts are against round 3's approved image with no tolerance (`imgtool diff`).

| Image | Verdict | What changed, and why | What is wrong | SHA-256 |
|---|---|---|---|---|
| `game-battle.png` | **Approve** | 5,328 px. The bots moved from the top to the left, by player 1. The score is "Röda 0 - Blå 1". Cause: `0096`, the free-place bots are now Gry and Frej | Nothing that holds it back. N2 as before | `cf4e7eea3c1c3bef34fecf2b77d76c97bc321b4d08f597c8cb027dc95c198512` |
| `game-flag.png` | **Approve** | A new frame (150,372 px). Now the red flag is carried by a blue bot and the blue flag is at home with player 2 on it. Cause: `0096` | Nothing that holds it back. N18 again (N35) | `d09d75ba351e24f7234f63987591b90bfc00dbf1758a4b2f8f0e86611b2126eb` |
| `game-collect.png` | **Approve** | 996 px: "först till 20" in both displays (`0094`); the two edge bots moved a few pixels (`0096`); two radar marks | Nothing. N3 as before | `792c2df140794fd2f9b3c2cd427bac8dc0ca08d813bcdcdc8953e7aac163d6e4` |
| `game-ball.png` | **Approve** | A new frame (140,912 px). The picture is raised again, and a blue bot tows the ball above the floor. Cause: `0096` | Nothing that holds it back. N5, N18, N21 seen again | `76f947eadb55aa2b5371eef170329e062c8ed03e84dac0ad328bf85d2cce5579` |
| `game-hold.png` | **Approve** | 4,565 px: "först till 60" (`0094`). The two bots are now both on the zone's upper arc, closing on each other (`0096` rule 1). Score 0–0 | Nothing | `0f9b8c8e90797ebbe321e6e7ef570ad922484a0bbee20249dd0fc5307b810c85` |
| `game-team-results.png` | **Approve** | A new frame (178,430 px): "Röda laget vann  3 - 2", with Gry and Frej in the table. The match is ended by the limit at 95 s. Cause: `0096` | Nothing that holds it back. N27 now strikes the title (N34); an idle person moved (N33) | `47f2f786699ae0c95bbff777ed7db259b582080c11ada11a281e87fc8f3170bc` |

### `game-battle.png`: approved

- **The probe:** `teamProbe("Strid", "Fyrklövern", 25, …)`. The test: `aBattleOfTwoTeamsShowsEachShipsTeamRingAndThePointsWithEveryOwnShipClearOfTheDisplays`.
- **What moved (5,328 px).** Only the bots, their shots and exhaust, their radar marks and one character of the score line (rows 122–133, both displays). The level, the planets, both people and every other display line are pixel for pixel round 3's.
- **The bots (5×).**
  - An ember ship with a **blue** ring sits at about (238, 540), just left of player 1, nose right, with its shot between the two. Its trail of red exhaust dots runs down to about (290, 645).
  - An ember ship with a **red** ring is at about (260, 470), heading down-left.
  - By `0096`, Gry is on the first person's (red) team and Frej on the second's (blue). So the blue bot by player 1 is Frej. Read, not seen: the display shows no bot's name.
- **The score** reads "Röda 0 - Blå 1" in both displays, 155 s left, first to 3. A blue point at 25 s fits a blue bot in the red side's start area. Which kill made it is not in the still.
- **Clearances.**
  - Player 1 (green, red ring) at (259, 542) and player 2 (yellow, blue ring) at (1020, 177) are unchanged and clear of the displays and the radar.
  - The blue bot's ring touches player 1's ring. At 5× the two are told apart: an ember outline with a blue ring, and a green outline with a red ring. At 1× they read as a pair of ships.
- **What the test needs:** all four team rings are visible, both displays show the points, and both own ships are clear of the displays. Met.

### `game-flag.png`: approved

- **The probe:** `teamProbe("Erövra flaggan", "Dubbelstjärnan", 25, …)`. The test: `aFlagMatchShowsACarriedFlagClearOfTheRadarAndWhereEachTeamsFlagIs`.
- **A new frame.** The shared camera is zoomed out further than in round 3. The level's double wall stands at x 119/157 and 1122/1160, y 32/70 and 649/687.
- **What is drawn (5× and 6×):**
  - **The red base** at about (235, 360), empty.
  - **The red flag** is carried, at about (369, 350), by an ember bot with a **blue** ring heading down-left: a red pennant on a white pole over the ship. By `0096` this is Frej.
  - **The blue base** at about (1045, 360), with the **blue flag** at home in it: a blue pennant on a white pole. Player 2 (yellow, blue ring) sits on it, nose left.
  - An ember bot with a **red** ring (Gry, by `0096`) at about (990, 337), nose left, just outside the blue base.
  - **Player 1** (green, red ring) at about (265, 157), nose right. Its faint green predicted path runs straight up off the picture, through the level's top wall (N5).
  - **Player 2**'s pale yellow predicted path runs down-left from it to about (960, 390).
- **The displays agree with the world.**
  - Player 1: "Er flagga är tagen", Skrov 98, Sköld 34, Fart 169.
  - Player 2: "Er flagga står hemma", Skrov 9, Sköld 14, Fart 82.
  - Score "Röda 0 - Blå 0", 155 s, first to 3.
- **Clearances.**
  - Player 1 is about 110 px right of its display's text at its row (the text ends at column 145 there).
  - Player 2 is about 190 px below its display (rows 14–170).
  - The carried flag is about 190 px left of, and 230 px above, the radar (columns 560–720, rows 583–679).
- **The radar** shows the red base's ring, the carrier, the bot by the blue base, the blue base with player 2, the two planets and player 1.
- **What the test needs:** a carried flag clear of the radar, and where each team's flag is (one carried, one at home). Met. This frame shows the carried flag over a bot and the home flag in its base, as round 3's did, with the colours exchanged.
- **N18 again (N35).** The level's walls now cross player 1's display. The lines at y 32 and 70 and at x 119 and 157 run through "Sköld 34", "Kanon (energi)", "Acceleration", "Bomber 4", "först till" and "tagen". Every word reads at 1× and at 4×.

### `game-collect.png`: approved

- **The probe:** `teamProbe("Samlarkamp", "Månkarusellen", 12, …)`. The test: `aCollectingMatchShowsTheCrystalsTheBasesForEveryTeamAndThePoints`.
- **What moved (996 px; 407 at a tolerance of 30), in five places only:**
  - rows 140–151: the display line, now "168 s kvar, först till 20" in both displays (4×). This is `0094`'s default for Samlarkamp, and agrees with `DuelSetup.GOALS` at `16a0993`.
  - rows 0–26, columns 524–551: the blue-ringed bot at the top edge, a few pixels lower.
  - rows 693–719, columns 730–756: the red-ringed bot at the bottom edge, a few pixels higher.
  - two radar marks (rows 563 and 567, 4 px each).
- **What did not move:** the six crystals, both bases for every team, both people, the planets and the moons, and every other display line.
- **Clearances.** Player 1's "20" ends at about column 157, 2 px short of the level's wall line at x 159. It is whole and clear. Player 2's line has the wall lines at x 1079 and 1119 through "kvar" and "först", as in round 3 (N18). It reads.
- **What the test needs:** the crystals, the bases for every team, and the points. Met as in rounds 1–3.
- The two bots are still half out of the window at its top and bottom edges. The camera frames people only (`0089`), as in every earlier round.

### `game-ball.png`: approved

- **The probe:** `teamProbe("Boll", "Brunnarna", 20, …)`. The test: `aBallMatchShowsTheBallAndBothGoalsClearOfTheRadar`.
- **A new frame. The picture is raised again.**
  - The floor's top line is at row 532 and the floor wall's bottom line at row 583.
  - The two platforms are at rows 124–151. The red goal is at about (145, 304) and the blue goal at about (1135, 304).
  - The ceiling is above the picture, and the space below the floor (rows 584–720) is empty but for the radar.
  - This is `0089`'s raise: with the ball low in the middle of the field, the camera lifts the field so that the radar sits under the floor.
- **The ball (4×).** A white disc at about (612, 514), 18 px above the floor and about 77 px above the radar's top (row 591).
  - A **blue**-ringed bot (Frej, by `0096`) at about (605, 494) tows it on a short white line.
  - A **red**-ringed bot (Gry) is at about (523, 487), nose right, toward them.
- **The radar.** Its dark backdrop (rows ~551–710) dims the floor's bottom line under it to (14, 31, 54). I sampled it; the same dimming is seen under the radar in the approved `game-battle.png` (row 695), so it is not new.
  - The radar is drawn at full strength: nothing the rule frames lies under it.
  - It shows both goals, the platforms, both people, the bots and the ball.
- **The people** rest on the floor at about (106, 529) and (1173, 529), clear of the displays and the radar. Their predicted paths run down through the floor (N5).
- **The displays** read "Röda 0 - Blå 0", "160 s kvar, först till 3" (Boll's default is unchanged). The side walls at x 30 and 1249 run through the displays' left and right parts (N18). Both read at 1×.
- **What the test needs:** "the ball and both goals clear of the radar". Met.
- **Better than round 3 (N36).** The still again shows the case `0089`'s raise was made for: the ball low in the field's middle, the picture raised over the radar.

### `game-hold.png`: approved

- **The probe:** `teamProbe("Håll zonen", "Vågskålen", 20, …)`. The test: `aHoldMatchShowsTheZoneToHoldAsTwoRingsWithTheShipsInIt`.
- **What moved (4,565 px):**
  - rows 140–151: "160 s kvar, först till 60" in both displays (4×). This is `0094`'s default for Håll zonen.
  - rows 218–354, 455–487: the two bots and their trails.
  - two radar marks.
- **What did not move:** the planet, the zone's two white rings, both people, the pull's ring and every other display line.
- **The bots (4×).**
  - A **blue**-ringed bot at about (526, 286), nose up, with its exhaust trailing below it.
  - A **red**-ringed bot at about (722, 235), nose up-left, with its exhaust trailing down-right.
  - Both are between the rings: about 136 px and 150 px from the planet's centre, against rings at about 112 and 166 px. So both are in the zone.
  - They are on the zone's upper arc, each flying toward the other round the ring. In round 3 they sat on opposite sides, at about (540, 251) and (738, 468). That is `0096` rule 1, seen in a still: each goes round the shorter way to its rival.
- **The score** is 0–0: a zone with both teams in it is held by none (`0081`), so it is not filled.
- **Both people** are clear of the displays and the radar. The radar shows the zone with both bots on it.
- **What the test needs:** the zone as two rings with ships in it. Met.
- The red ring on the right bot is weak against its ember hull (round 1's N2, W9).

### `game-team-results.png`: approved

- **The probe:** `renderW8Menus`, Strid on Fyrklövern, 4 ships, 2 minutes, two idle people. The test: `aTeamMatchsResultsNameTheWinningTeamAndThePoints`.
- **The title** reads "Röda laget vann  3 - 2". The match ended at the limit of 3: both people show flygtid 95 s (`GameMatch`'s 2 s end included), not the clock's 122 s.
- **The table, checked (2×):**

  | Row | skott | träffar | nedskjutna | förluster | krascher | flygtid | bränsle | toppfart | slungor |
  |---|---|---|---|---|---|---|---|---|---|
  | Spelare 1 | 0 | 0 | 0 | 0 | 0 | 95 s | 0 | **154** | 0 |
  | Spelare 2 | 0 | 0 | 0 | 0 | 0 | 95 s | 0 | 0 | 0 |
  | Gry (bot) | 170 | 32 | 3 | 2 | 0 | 91 s | 102 | 411 | 2 |
  | Frej (bot) | 251 | 39 | 2 | 3 | 0 | 89 s | 113 | 546 | 5 |

  - Kills and losses both add up to 5. Nobody crashed.
  - By `0096`, Gry is red and Frej blue (read, not seen: the table shows no colour). Red's 3 are Gry's 3 kills, and blue's 2 are Frej's 2. Title, table and score agree.
  - The names Gry and Frej are what `0096` says the free places now take. This table is the only place in these six images where a bot's name is shown (see N33).
- **What reads:** the title, "> Till menyn", the nine headings, the four rows, and the help "Upp och ned väljer rad   Enter väljer". Every glyph is whole and inside the picture.
- **What crosses the text** (N27 as before; N34 for what is new):
  - The level's top wall line (row 60) runs through the lower half of "vann  3 - 2" in the title, and the line at x 190 through "laget".
  - The lines at x 160 and 190 run through the skott column ("170", "251") and the "0" of träffar.
  - The bottom wall's frame passes round "Enter väljer" in the help.
  - Everything reads at 1×.
- **The world behind:**
  - Player 1 (green, red ring) is at about (507, 473), against the left edge of the bottom-left planet, nose into it.
  - Player 2 is at its start, at about (1015, 179).
  - A red-ringed bot is at about (413, 524). The other bot is not in view.
  - Player 1's toppfart is 154 and it is no longer at its start (N33).
- **N28 no longer shows** in this frame: red is first in team order, so the winner's 3 comes first. The rule is unchanged.
- **N32 eased.** The match now ends at 95 s, 35 s short of the probe's 130 s wait.
- **Why I approve it.**
  - What the test is named for, "the results name the winning team and the points", is right, consistent and readable.
  - What crosses the text is how the results are drawn over the world since W7. It is W9's to change, as in round 3.

## Findings

No Obstacle. No Defect.

### N33: in the team results an idle person has moved, at up to 154 e/s, to a planet's edge

- **What.**
  - In `game-team-results.png` player 1, who never steers, shows toppfart 154 and lies against the bottom-left planet of Fyrklövern, nose into it, at about (507, 473).
  - It shows no loss and no crash. The ring's centre is about 29 px from the planet's centre, against a radius of about 27 px, so the ship is at the surface.
  - In round 3's frame player 1 had toppfart 0 and was at its start.
  - In `game-battle.png` (same level and mode, 25 s in), the blue bot Frej sits next to player 1 at its start and fires at it.
  - I assume, and did not see, that Frej's fire pushed player 1 into the planet's pull, and that it came to rest on the planet. Whether a ship nose-first against a planet counts as landed is the simulation's; I did not trace it.
- **Why it matters.** It is not a fault of the image: the display, the table and the world agree. But it is new behaviour of an idle person's ship under the new seating, and a person resting nose-down on a planet looks odd.
- **Grade:** Note, for play. Does a person who is being shot at without moving drift onto a planet and stay there unharmed? Is that what a landing should look like?

### N34: N27 now strikes the team results' title

- **What.** In `game-team-results.png` the level's top wall line (row 60) runs through "vann  3 - 2", the words that say who won and the score. A vertical wall line passes through "laget". In round 3 the struck line was the help.
- **Why it matters.** The world's lines fall wherever the frame puts them, and in this frame they hit the result itself. It still reads at 1×.
- **Grade:** Note, as N27. A backdrop or a dimmed world behind the results (W9's menu and text pass) would end it in every frame.

### N35: N18 seen again in `game-flag.png`

- **What.** At this frame's zoom the level's double wall runs through player 1's display. The lines at y 32 and 70 and at x 119 and 157 cross "Sköld 34", "Kanon (energi)", "Acceleration 163", "Bomber 4", "först till 3" and "tagen". Every word reads at 1×.
- **Grade:** Note, as N18 (the displays have no backdrop; W9).

### N36: round 3's N31 is partly undone

- **What.** `game-ball.png` again shows `0089`'s raised picture: the ball low in the middle, the floor lifted above the radar, the space below the floor empty. Round 3's N31 said no still held this case.
- **Also seen again:** round 2's N21 (the ceiling out of view, empty space below the floor).
- **Not seen:** the radar faded over a ship. Round 3's `game-ball.png` showed that, and this frame does not. No still now shows the radar faded over a ship in a team mode; `game-mission-together.png` shows it in a split screen.
- **Grade:** Note. The image is right for its name. Which moments the stills hold changes with every bot change; `SharedFramingTest` holds the camera rule regardless (read in round 2, not run).

### Round 2 and 3's open Notes

- N2 (red ring on an ember hull) is seen again in `game-battle.png` and `game-hold.png`.
- N3 (bases read as moons) as before in `game-collect.png`.
- N5 (predicted paths through walls and floors) in `game-flag.png` and `game-ball.png`.
- N17 is not visible in this frame of the results: kills and points agree.
- N18 in `game-flag.png` (N35), `game-ball.png` and `game-collect.png`.
- N27 in `game-team-results.png`, now on the title (N34).
- N28 does not show in this frame (red won).
- N31 is partly undone (N36).
- N32 is eased: 35 s of margin.
- The rest are untouched.

## Install list

When the `golden` commit is made, take these **27** W8 files from the render at `16a0993` (`gate8/render-r4/`) into `client-gdx/src/test/resources/golden/macos-aarch64/`.

- Each must have the sum given. A file with another sum needs a new review.
- The six of this round replace round 3's sums for those six names. Those six from `render-r3/` must **not** be installed.

**The six of this round:**

```
cf4e7eea3c1c3bef34fecf2b77d76c97bc321b4d08f597c8cb027dc95c198512  game-battle.png
d09d75ba351e24f7234f63987591b90bfc00dbf1758a4b2f8f0e86611b2126eb  game-flag.png
792c2df140794fd2f9b3c2cd427bac8dc0ca08d813bcdcdc8953e7aac163d6e4  game-collect.png
76f947eadb55aa2b5371eef170329e062c8ed03e84dac0ad328bf85d2cce5579  game-ball.png
0f9b8c8e90797ebbe321e6e7ef570ad922484a0bbee20249dd0fc5307b810c85  game-hold.png
47f2f786699ae0c95bbff777ed7db259b582080c11ada11a281e87fc8f3170bc  game-team-results.png
```

**The 21 approved earlier that did not move.** I checked them against both `render-r3/` and `render-r4/`: 21 of 21 OK in each.

```
af8bf00772e1b0eb7ac7e7eb443fa8cf5456623b6d540160b073f7c38e4bdb51  lab-screen.png
c119f849751a2e6f4a99b965917d241fdfd1b6abe13376e44058642738ecbe7f  editor-mother.png
55a824e1724fe58de121cac71bcf1189d9cf511e39b3e5691698b5e4a87778b4  game-classes.png
0f3a5ea02f9cf69c6f41096f5c295ad3dcd1b5dca266d5ac97ed958e426a8408  game-team-setup.png
bfc9c74c2610c225ab4c49417b458915b8af20d15c358fab333eae9c669eb467  game-mission-together.png
9b98165e67961cf8bbd3512c392b5f219e6e3a93a46c53dac3260b5c0370846f  game-menu.png
a9f2ae2a2d6e1c81f94e3e6ce015a0d3439d0006f89dc8d7e42f2fa1326f80d6  game-campaign.png
15b908ff14c97456f6b7e04e05c5408bea71919ba135dd64042ad5496e41dd77  editor.png
9388b55baaa3161695d6d75c81f24e16394d391d4ebeabd08e617d72d1a14e58  editor-mission.png
22688eec7e0a996cd301e6ed91b3e3beaac5c2aa28680d11927addb68062542c  editor-campaign.png
4bb20cb8f359b111ea1c03e5767c20ca361dbd98883d6372bff64f5c5837954c  editor-campaign-long.png
4d17c396941adddda38359fd36c081cd2ca663517bba2294a555523c6d676fc5  game-ranking.png
b06a47dd7240040e944697b3a50d45e6fcd00562a290b0ef4009251a84d3d817  game-tournament.png
77489557507c6ce6dcf3a17730374a0d168046b106a5f35682c59f580e4b8d3c  game-mother.png
dd995bee1229df9ea59d4791242847d60e75d24b8bd6a9a992939ddc9f92bad4  game-mother-combat.png
ae83cc0c4e077e388b17c4c8879609279ee38356d5608ba32f8d5fecd5d157d6  game-atmosphere.png
f195323c1c12558a1dd117a47015c9f95ddce237ffd1b339ee95ace1a17c2dca  editor-team.png
f815551c6c1bfb263b56147d9aed8a1ba21995d4127a6aead20b9dec0dad2e8c  editor-atmosphere.png
5c11f1f3e937deac3d8b217665400ba1b4aefb78a4003340a7adb521683c26d3  game-setup-bomber.png
55533f46861efde23ee38941ec6935bf1b45d951d8d8d0ade983a252930d5c2d  game-tournament-setup.png
ede6e9726e736a9c3f301c96cd2b1476c2c8f878eacdcae2746be5e50055c6b8  game-tournament-end.png
```

- **Of the 27:**
  - 7 replace installed references: `game-menu`, `game-campaign`, `editor`, `editor-mission`, `editor-campaign`, `editor-campaign-long` and `lab-screen`.
  - The rest are byte-identical to an installed reference, or new.
- **After copying,** run `shasum -a 256 -c` in the target folder on the 27 lines above.
- **Expected after installing (assumed, not seen):** every W8 image test runs and passes on `macos-aarch64`, and none is left skipped.

## What a person must check in play

I cannot judge motion, sound or feel. In addition to round 3's list, a person should look at:

1. **Strid with one or two people and bots** (`0096`):
   - Does a person standing still get pushed off their start and onto a planet by a bot's fire? Does it look like a landing? (N33)
   - Do the new teammates (Frej with the first person when alone) feel like a fair side?
2. **Håll zonen on Vågskålen:**
   - Do two bots on the ring go round toward each other and fight, as the still suggests?
   - Does the zone then fill in its holder's colour when one team is left (N4)?
   - Does "först till 60" read as seconds held?
3. **Samlarkamp:** does "först till 20" read as crystals?
4. **Boll:**
   - Does the picture rise when the ball is low in the middle, and fall when it is lifted?
   - Can a bot towing the ball be told from one fighting?
5. **The team results:** can the title be read when a wall line runs through it? (N34)

## What I checked, and what I did not

**Looked at with my own eyes:**

- All six images whole at 1×, each beside round 3's.
- In crops of 2× to 8×:
  - the bots, player 1 and the score line of `game-battle.png`;
  - player 1's display, the red base and carrier, and the blue base with player 2 in `game-flag.png`;
  - the two edge bots (old over new) and both limit lines of `game-collect.png`;
  - the ball, the towing bot, the floor and the radar of `game-ball.png`;
  - the two bots in the zone, both limit lines and the radar of `game-hold.png`;
  - the title, the table, the help, the skott column and player 1 at the planet in `game-team-results.png`.

**Compared by numbers:**

- The sums of all 61 files, r3 against r4.
- The 30 installed references against r4.
- The 21 unmoved approved files against r3 and r4.
- Each of the six against round 3: pixel count and bands; `game-collect` also at a tolerance of 30.
- Sampled the floor line under the radar in `game-ball` and `game-battle`.
- Measured the ring radii in `game-hold` and player 1's distance to the planet in `game-team-results`.

**Read:**

- `0096` whole.
- In `0094`: the limits and the images it names.
- `DuelSetup.GOALS` and `DEFAULT_GOAL`.
- `RenderProbe.teamProbe` and `renderW8Menus`.
- The six test names in `GameRenderTest`.
- `teamOrder` in `personalities.json`.
- The commit list `cf3bc71..16a0993`, and the diff of `sv.json`.
- The render log's errors.

**Not done:**

- I did not render or run any test, and I did not see the `golden` commit or the tests run on it.
- Which bot is Gry and which is Frej is read from `0096`, not seen. Why player 1 moved in the team results is assumed (N33).
- `be38afd` moved no image I can tell; I did not trace it.
- Motion, sound and feel are for a person.
