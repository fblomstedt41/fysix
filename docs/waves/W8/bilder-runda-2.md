# Image review, wave W8, gate round 2: the probe images at commit 5a1aaac

Reviewer: `bildgranskare`. Date: 2026-12-10. Platform: macOS 26.2, Apple M1 (`macos-aarch64`; `timing.properties` names the renderer "Apple M1").

**Setup**

- **Commit and worktree.** Commit `5a1aaac`, the tip of `w8-images`, in the detached worktree `rev-img2` in the session's scratch folder.
  - This report is the only file I wrote there. Nothing was committed, and no reference image was installed, copied or changed.
  - Before I wrote it, `git status` showed only `docs/waves/W8/bilder.md`, my round 1 report, which the coordinator had copied in. I did not change it.
- **I did not render.** The images are the builder's render, copied to the scratch folder's `w8img-render/`.
  - Its `commit.txt` reads `75bc149`. `git diff --stat 75bc149 5a1aaac` lists one file, `docs/adr/0089-the-w8-gate-image-fixes.md`, so the code that drew them is the code at `5a1aaac`.
  - That the files come from that render is the builder's word. What I checked: every scene that `RenderProbe` at `5a1aaac` sets up is in the folder, and each image agrees with its setup.
  - Round 1's renders, of `a67ae68`, are in `gate8/render/`. Their sums are the ones in my round 1 report.
  - There were 4.9 GB free on the data volume. Nothing needed a render of my own to confirm.
- **The references.** `git diff a67ae68 5a1aaac -- client-gdx/src/test/resources/golden` is empty. The references are the same 30 files as in round 1.
- **My tools.** Crops, a small pixel tool and a checksum script are in the scratch folder (`r2crops/`, `imgtool/`, `r2tools/`), outside the worktree.

**Verdict: no Obstacle, 1 Defect (D5), 11 new Notes. Of the 27 W8 images, 26 are approved and 1 is rejected: `game-team-results.png` (D5).**

- All of round 1's Defects (D1 to D4) are closed in the stills. Both of its rejections are lifted: `game-flag.png` and `game-ball.png` are approved.
- The one new Defect is the team results' title, "Röda lag vann  3 - 0". It is wrong Swedish, it is W8's own text, and the fix is one line. Rejecting the image keeps a known-wrong title out of a first reference.
- How the new camera moves can only be judged in play: the zoom-outs, the raised picture, and the radar fading.

## Round 1's findings

| Finding | Now | Why |
|---|---|---|
| **D1** (Defect): the display and the radar lay over the own ship, the flag and the ball | **Closed in the stills** | `game-battle.png`: player 2's ship is clear of its display. `game-flag.png`: the carrier and the red flag are clear of the radar. `game-ball.png`: the ball and both goals are clear of the radar. Seen; see below. The rule's motion is for a person, and the customer's question in `0089` is still open |
| **D2** (Defect): a mother ship was drawn under smoke | **Closed** | Read: `GameScene.build` calls the new `overEffects` hook after particles, flashes, shots and beams, and before the small ships, and `GameView` puts `MotherMarks.add` and `TeamMarks.addCarried` in it. Seen: in `game-mother-combat.png` the lost bow section's ring and cross now lie over the smoke. The mark is faint (N22), and the reference test cannot see the change (N23) |
| **D3** (Defect): no image showed W8's objects in the editor | **Closed** | `editor-team.png`, `editor-mother.png` and `editor-atmosphere.png` show every item round 1 listed |
| **D4** (Defect): no image showed W8's new menu pages | **Closed** | `game-team-setup.png`, `game-setup-bomber.png`, `game-team-results.png`, `game-tournament-setup.png` and `game-tournament-end.png` show every page round 1 listed. Making them found the "Lopp" title, now fixed (seen: "Strid"). They also show D5 |
| Rejection of `game-flag.png` | **Lifted: approved** | The carried flag and its carrier are clear of the radar. Still no base with its flag at home is in the world view. Read: the editor and the match draw a flag and a base with the same routines (`TeamMarks.flag` and `TeamMarks.base`), and `editor-team.png` shows both flags at home in their bases. In this frame the radar shows the blue flag at home. What is left is N19 |
| Rejection of `game-ball.png` | **Lifted: approved** | The ball, at its home on the floor, is about 17 px above the radar's square. Both goals are clear. The radar stands over empty space below the floor (N21) |
| **N9** (Note): the help named none of the keys 2 to 7 | **Closed** | Seen in all seven editor images: "… X last  2 flagga  3 boll / 4 kristall  5 bas  6 håll-zon  7 moderskepp  U grupp …" |
| **N15** (Note): `RenderProbe` called W8's images "not a reference" | **Closed** | `grep` finds neither "not a reference" nor "no reference" in `RenderProbe.java`. The class comment lists the eight new images |
| N1 to N8, N10 to N14 | **Open, as Notes** | Not touched, as `0089` says. N3 and N7 are seen again in the editor images (see N25). N14 (`0084` line 115) still stands |

## The images

All are 1280 × 720. "r1" means byte for byte the file I approved in round 1.

| Image | Verdict | What it shows | What is wrong | SHA-256 |
|---|---|---|---|---|
| `lab-screen.png` (changed) | **Approve** (r1) | The lab's screen, "(93 till nedanför)" | Nothing | `d74771be26633d08d31bc9fa9ebe22cf4a9432e780e41c71334a2a0935202b0b` |
| `game-menu.png` (changed) | **Approve** (r1) | The main menu with "Turnering" | Nothing | `9b98165e67961cf8bbd3512c392b5f219e6e3a93a46c53dac3260b5c0370846f` |
| `game-campaign.png` (changed) | **Approve** (r1) | The mission's setup with twelve missions | Nothing | `a9f2ae2a2d6e1c81f94e3e6ce015a0d3439d0006f89dc8d7e42f2fa1326f80d6` |
| `editor.png` (changed, moved) | **Approve** | Round 1's image with the new help | Nothing | `15b908ff14c97456f6b7e04e05c5408bea71919ba135dd64042ad5496e41dd77` |
| `editor-mission.png` (changed, moved) | **Approve** | The same | Nothing | `9388b55baaa3161695d6d75c81f24e16394d391d4ebeabd08e617d72d1a14e58` |
| `editor-campaign.png` (changed, moved) | **Approve** | The same | Nothing | `22688eec7e0a996cd301e6ed91b3e3beaac5c2aa28680d11927addb68062542c` |
| `editor-campaign-long.png` (changed, moved) | **Approve** | The same | Nothing | `4bb20cb8f359b111ea1c03e5767c20ca361dbd98883d6372bff64f5c5837954c` |
| `game-classes.png` | **Approve** (r1) | The four classes firing | Nothing that holds it back. N1, N24 | `e1e55abafacc945c30966df6f432bc81a9740fd575faec834e1788baca14684e` |
| `game-battle.png` (moved) | **Approve** | Strid on all of Fyrklövern; every ship clear of the interface | Nothing that holds it back. N18 | `c1cc0a00b8197541229e67809dfe15e932dec80e939f9ed8033a2a7bd023db84` |
| `game-flag.png` (moved) | **Approve** | A carrier with the red flag left of the radar; the red base's edge; the blue flag at home on the radar | Nothing that holds it back. N19, N24 | `478eddc89758370272649504c24c1d36326775c3bfd15d3b3128ab4a0ecd4a49` |
| `game-collect.png` | **Approve** (r1) | Crystals, bases for every team, the points | Nothing that holds it back | `dbc6eb26c4b017afcd9e332d9432deb9c8778c46570129488b17ee05f67540ed` |
| `game-ball.png` (moved) | **Approve** | Brunnarna raised: the ball on the floor and both goals clear of the radar | Nothing that holds it back. N21 | `58cb423cd7a1d16dc3d63b63d3db43b4825df0c10eeb5cfdb58d37176373cda1` |
| `game-hold.png` | **Approve** (r1) | The zone as two rings, with two ships in it | Nothing | `a87f437b2b6f11890fe3b4000c2fbee18922dce1c50ad7cdfb7af5e649e79b8b` |
| `game-ranking.png` | **Approve** (r1) | The ranking list | Nothing | `4d17c396941adddda38359fd36c081cd2ca663517bba2294a555523c6d676fc5` |
| `game-tournament.png` | **Approve** (r1) | A tournament's table after four matches | Nothing | `b06a47dd7240040e944697b3a50d45e6fcd00562a290b0ef4009251a84d3d817` |
| `game-mother.png` | **Approve** (r1) | Härskaren whole, each part by its kind | Nothing | `77489557507c6ce6dcf3a17730374a0d168046b106a5f35682c59f580e4b8d3c` |
| `game-mother-combat.png` (moved) | **Approve** | The lost bow section's ring and cross over the smoke; the shield gone | Nothing that holds it back. N22, N23 | `dd995bee1229df9ea59d4791242847d60e75d24b8bd6a9a992939ddc9f92bad4` |
| `game-atmosphere.png` | **Approve** (r1) | A planet's shell of air, a moon without | Nothing | `ae83cc0c4e077e388b17c4c8879609279ee38356d5608ba32f8d5fecd5d157d6` |
| `game-mission-together.png` | **Approve** (r1) | Samlaren in two panes | Nothing | `2db1b1d2b82ce90b1ecec6fbc51a9be23c1a908e75096aa810a02d9b38553f94` |
| `editor-team.png` (new) | **Approve** | Vågskålen's flags at home, bases, crystals and zone, a placed ball, the zone's panel | Nothing that holds it back. N16, N25 | `f195323c1c12558a1dd117a47015c9f95ddce237ffd1b339ee95ace1a17c2dca` |
| `editor-mother.png` (new) | **Approve** | Härskaren in Belägringen's canvas with its path, and its panel | Nothing | `b5e3fd14bd6429bc89d93165d5b7f5bf92df856b1c9fde4b0f1b1d503e1039c1` |
| `editor-atmosphere.png` (new) | **Approve** | The western planet's shell of air in the canvas; the air's rows in the panel | Nothing that holds it back. N25 | `f815551c6c1bfb263b56147d9aed8a1ba21995d4127a6aead20b9dec0dad2e8c` |
| `game-team-setup.png` (new) | **Approve** | "Strid" with its limit, length, 16 ships and two teams | Nothing | `db7dcabedd03fa51c444059722282bfbdb9c4162ce0577ad1b3a0612c03279d7` |
| `game-team-results.png` (new) | **Reject** | The results of a match of Strid, 3–0 | The title reads "Röda lag vann  3 - 0" (D5). N17, N18 | not approved; for identification: `97b1c28663549965eb7acf7e12f5794a7233e1542eba4d68dab957496ab70bac` |
| `game-setup-bomber.png` (new) | **Approve** | The duel's setup with player 1 in the bomber, "minor 2" | Nothing | `5c11f1f3e937deac3d8b217665400ba1b4aefb78a4003340a7adb521683c26d3` |
| `game-tournament-setup.png` (new) | **Approve** | "Ny turnering": a profile, a guest and a named bot | Nothing | `55533f46861efde23ee38941ec6935bf1b45d951d8d8d0ade983a252930d5c2d` |
| `game-tournament-end.png` (new) | **Approve** | A tournament of three at its end; "Ada (bot) vann" under the table | Nothing. N11 as before | `ede6e9726e736a9c3f301c96cd2b1476c2c8f878eacdcae2746be5e50055c6b8` |

## Checksums: what moved and what did not

I computed SHA-256 for every file in `w8img-render/` and `gate8/render/`, and for the 30 references. I used `shasum -a 256`, and cross-checked with a script.

- **Round 1's approved images that did not move: 11, byte-identical.** `lab-screen`, `game-menu`, `game-campaign`, `game-classes`, `game-collect`, `game-hold`, `game-ranking`, `game-tournament`, `game-mother`, `game-atmosphere` and `game-mission-together`. Each sum equals the one in round 1's table, so they need no new look.
  - The builder's "eight of the twelve" counts only the new W8 images. The other three are round 1's changed images: `lab-screen`, `game-menu` and `game-campaign`.
- **The older references: 23, byte-identical** to their files in `golden/macos-aarch64/`. They are the same 23 as round 1, `game-shared.png` and `game-split.png` among them. So the new camera rule moved no duel, race, waves or W7 frame of the probe.
- **The 10 older images without a reference** (`distorted`, `norings`, the eight `lab-*`) are byte-identical to round 1's.
- **Moved: 8.** Compared with round 1's renders, with no tolerance:

| Image | Pixels | Where |
|---|---|---|
| `editor.png`, `editor-mission.png`, `editor-campaign.png`, `editor-campaign-long.png` | 16,717 each | Only rows 663–713, columns 6–1258: the help. Cut out, the help's rows are identical in all four images |
| `game-battle.png` | 174,121 | The whole picture (a new zoom) |
| `game-flag.png` | 66,679 | The whole picture (a new zoom) |
| `game-ball.png` | 149,816 | The whole picture (raised) |
| `game-mother-combat.png` | 180 | Only columns 421–452, rows 459–474: the bow |

These numbers agree with `0089`'s table.

## The moved images

### The four editor images: approved

- **What changed.** The help is still three lines.
  - Line 1 now ends "… X last  2 flagga  3 boll", at x 1256, 24 px inside the window.
  - Line 2 begins "4 kristall  5 bas  6 håll-zon  7 moderskepp  U grupp …".
  - Line 3 ends "Esc tillbaka" at x 722.
  - I looked at both ends of each line at 3×. Every glyph is whole.
- **Why it cannot be cut at the small window.** The help is a wrapping label (`EditorScreen` lines 121–122). Each key is kept on the line of what it does (`keptTogether`, line 447). The layout check (line 323 on) counts the help as cut if it passes the window. `layout.txt` has 14 lines, all "nothing cut", both sizes included.
- Everything else is round 1's approved image, pixel for pixel.

### `game-battle.png`: approved

- **The view is all of Fyrklövern.** The level's frame runs from x 152 to 1127 and from row 24 to 695, with the four planets inside it.
- **Player 2** is a yellow ship with a blue team ring, at about columns 1010–1031 and rows 167–187 (seen at 4×). That is 4 px left of its display's left edge (x 1035) and about 13 px below its last line (row 154). Its arrow points left, away from the display.
- **Player 1** is green with a red ring, at about (259, 542).
- **The bots** are an ember ship with a blue ring at about (455, 452) and one with a red ring at about (533, 437). Their shots and exhaust are behind them.
- **Every ship is clear** of both displays and of the radar (columns 560–719, rows 578–684 and its backdrop).
- **The displays** read "Röda 1 - Blå 0" and "155 s kvar, först till 3", as before.
- **FX_R08.10:** both people's ships keep their small-ship rings and arrows at this zoom.
- **New in this frame:** the level's corner walls run behind both displays' text (N18). Every line still reads at 1× and at 3×.
- This is what the test's name asks: "… each ship's team ring and the points with every own ship clear of the displays".

### `game-flag.png`: approved

- **The carrier,** an ember bot with a blue team ring, and the red flag over it (a red pennant on a white pole), are at columns 522–553 and rows 601–652. That is 7 px left of the radar's square, which begins at column 560 (sampled: column 559 is black, column 560 is the frame).
  - Its exhaust trail runs up and to the left, away from the radar.
  - The radar is drawn at full strength, since nothing is under it.
- **Player 1** (red ring) is at about (150, 360). Its display reads "Er flagga är tagen".
- **Player 2's display** reads "Tillbaka om 0.6 s" and "Er flagga står hemma".
- **The red base.** A red arc with a dark red fill at the bottom edge, columns about 300–520, is the top of `röda-basen` (400, 1500), radius 170.
  - I worked this out from the radar's frame of the view (columns 560–600, rows 604–626). It puts the view at about x 0–1250 and y 1656–2344 of the level, so the base's top edge (y 1670) is just inside it.
  - The base's middle is below the picture, so the rule does not have to hold it clear.
- **The radar** shows the red base empty, and the blue base with the blue flag in it, at the right.
- **What the image does not show:** a flag at home in its base in a match (N19).
- The test's name, "… a carried flag clear of the radar and where each team's flag is", is met: the carried flag in the world, the flag at home on the radar and in the display.

### `game-ball.png`: approved

- **The picture is raised by about 132 px.** The floor's top line is now at row 532 (it was at 664). The floor wall's bottom line is at row 583. Below that is space outside the level.
- **The ball,** a white disc with a ring, rests on the floor at columns 630–641 and rows 523–535. The radar's square, sampled, begins at row 552, so the ball is about 17 px clear of it.
- **The goals,** red at the left and blue at the right (each a ring in its team's colour with a faint fill), are at rows about 248–360. They are clear of the displays, which end at row 154, and of the radar.
- **The ceiling** is now above the picture.
- **The people:** both rest on the floor, at about (106, 529) and (1173, 529), clear of the displays.
- **The bots:** an ember bot with a blue ring at about (665, 474), and one with a red ring at about (747, 492).
- **The radar** stands over the empty space, with its own marks: both goals, the platforms, the ball's mark at the floor, and the ships.
- **The predicted paths** run from the people's ships down through the floor into the empty space (N5, N21).
- This is what the test's name asks: "the ball and both goals clear of the radar".

### `game-mother-combat.png`: approved

- **What changed.** Only 180 pixels moved, all in the bow, columns 421–452 and rows 459–474.
- **Old and new at 8×, one over the other:**
  - In the new image, the lost bow section's faint ring and the arms of its cross run over the grey smoke. In round 1 the smoke covered them.
  - The shield generator's two white rings next to it are drawn the same in both.
- **The rest** is round 1's image: "Härskaren: sköld 0", "skrov 11/12", player 1's stream of shots, and player 2 hurt.
- **What is left.**
  - The cross is drawn at 0.3 strength and stays faint against the smoke at 1× (N22, as `0089` says).
  - At the test's tolerance, the change is too small for the reference test to see (N23).

## The new images

### `editor-team.png`: approved

- **The canvas,** Vågskålen fitted: everything checked against `levels/vagskalen.json`.

  | Object | Where | Drawn as |
  |---|---|---|
  | `röda-basen` (350, 1600) | (188, 300) | A red ring with a dark red fill, the red flag (pennant and pole) in its middle |
  | `blå-basen` (4650, 1600) | (685, 300) | A blue ring with a dark blue fill, the blue flag in its middle |
  | `norra-basen` and `södra-basen` (team −1) | Top and bottom middle | White rings with a grey fill |
  | The eight crystals | At the eight places of the file | Small white diamonds |
  | The zone `banan` (inner 420, outer 620) | Round the planet `vikten` | Two grey rings |
  | The ball placed with the ball's tool | At (321, 370), which is (1500, 1000) as the probe clicks | A light grey disc |
  | The start points | Four of each team | Green arrows |

- **The chosen zone** is marked by a 17 px square at its middle, which is also the planet's middle (N25).
- **The panel:**
  - "Egenskaper: banan (zon att hålla)", with Namn banan, x 2500, y 1600, Kropp empty, Inre radie 420 e and Yttre radie 620 e. The file gives the zone `"body": ""`, so an empty Kropp is right.
  - The object list begins "vikten (kropp)".
  - "Fel och varningar" reads "Fel: balls: the level is not for the mode 'ball'" (N16). That is right for a level whose modes are flag, hold and collect.
- **The title** reads "(ändrad)".
- **The help** has keys 2 to 7.
- **Layout.** Every text is whole. `layout.txt` has "Egenskaper: banan (zon att hålla)" at both sizes, "nothing cut".
- This is what the test's name asks.

### `editor-mother.png`: approved

- **The canvas:**
  - Härskaren at the left, about 34 × 16 px. At 10× its class outline and its hull rings can be told apart, with the selection square over its middle.
  - Its path `anfallet`, a faint line with an arrow, running right to its end mark at x 603.
  - The zone `stationen` as a thin rectangle at the right.
  - The planet `Skyddet` with its pull's ring.
  - One start point.
- **The panel:**
  - Namn Härskaren, Skeppsklass "enemy-carrier", x 800, y 2000, Riktning 0 grader, Lag 1, Beteende "följ väg", Väg "anfallet".
  - The class is shown by its file's name, as an enemy's class is (`fieldHelp.enemyDef.ship`).
  - The list has "Härskaren (moderskepp)" chosen. "Inga fel."
- **The overview map** draws neither the mother ship nor the zone. In every editor image it shows only bodies, walls and start points. I did not check whether that is by design.
- This is what the test's name asks: class, place, heading, team, behaviour and path.

### `editor-atmosphere.png`: approved

- **The canvas.** "väster" is chosen, with the selection square round it. Round the planet (radius about 20 px) is a faint grey disc (14, 15, 21) to about 39 px, with a slightly brighter edge (61, 63, 73). It reads as a shell, not as a pull's ring.
- **The panel:** "Atmosfär" ticked, "Atmosfärens höjd 320 e", "Luftmotstånd 0.6 /s". "e/s2" ends 1 px before the scrollbar, and `layout.txt` says "Egenskaper: väster (kropp)", "nothing cut", at both sizes.
- **The title** reads "(ändrad)".
- This is what the test's name asks.

### `game-team-setup.png`: approved

- **The title is "Strid".** The rows are:
  - Läge Strid, Bana Fyrklövern, Regler Modern, Mål "först till 3 poäng", Tid "3 min", "> Skepp 16" and Lag "två lag";
  - Spelare 1 and 2 "människa" with an empty, greyed "liv" (`0081`: endless lives), "jagare, efterbrännare" and "bomber 4";
  - Spelare 3 and 4 "ingen";
  - Starta.
- **The level's description** is four lines and ends at row 600. The help is at row 672.
- **Nothing is cut or overlapping.**
- This is what the test's name asks: the mode's title, limit, length, teams and sixteen ships.

### `game-setup-bomber.png`: approved

- **Against `game-setup.png`,** 3,661 pixels differ, in three places only:
  - the pointer, which has left "Läge" (rows 89–103);
  - the chosen row "skepp och utrustning: bombare, efterbrännare", in yellow (rows 197–211);
  - the row under it, now "minor 2" instead of "bomber 4" (rows 215–226).
- This is what the test's name asks.

### `game-tournament-setup.png`: approved

- **The title is "Ny turnering".** The rows are:
  - Bana Tvillingarna, Regler Modern, Botarnas nivå "medel";
  - Deltagare 1 "Anna", Deltagare 2 "gäst", "> Deltagare 3" "Bruno (bot)";
  - Deltagare 4 to 8 "ingen";
  - "Starta turneringen".
- Each row is whole.
- This is what the test's name asks: a profile, a guest and a named bot.

### `game-tournament-end.png`: approved

- **Checked against the probe's `turnering.json`:**
  - The entrants are Anna, a guest and Ada (a bot).
  - The matches: Ada beat the guest, Ada beat Anna, and Anna beat the guest.

  | Entrant | Played | Won | Drawn | Lost | Points | In the image |
  |---|---|---|---|---|---|---|
  | Ada (bot) | 2 | 2 | 0 | 0 | 6 | 1. ✓ |
  | Anna | 2 | 1 | 0 | 1 | 3 | 2. ✓ |
  | Gäst 2 | 2 | 0 | 0 | 2 | 0 | 3. ✓ |

- **Under the table** is "Turneringen är slut. Ada (bot) vann.", at rows 281–294.
- **The rows** are "> Avsluta turneringen" and "Till menyn, turneringen sparas".
- The columns are right-aligned to within 1–3 px, as round 1's N11 says.
- This is what the test's name asks.

### `game-team-results.png`: rejected (D5)

- **What reads:**
  - the title "Röda lag vann  3 - 0";
  - "> Till menyn";
  - the table, with the headings skott, träffar, nedskjutna, förluster, krascher, flygtid, bränsle, toppfart and slungor;
  - four rows: Spelare 1 and 2 (no shots, 67 s), Ada (bot) (145 shots, 26 hits, 3 kills, 1 loss) and Bruno (bot) (104, 14, 1, 3);
  - the help "Upp och ned väljer rad   Enter väljer".
- **Behind it,** Fyrklövern is drawn as in `game-results.png` (W7's results over the world).
- **Checked:**
  - Kills and losses both add up to 4.
  - Read, not seen: the places take turns between the teams (`0081` line 70), so Ada is red and Bruno blue. Ada's three kills then give red's 3.
  - Bruno's one kill is not in blue's 0 (N17).
- **Seen:** the level's frame lines cross the title and the first column (N18). Everything reads.
- **Why it is rejected:** only the title (D5). After the fix I expect only the title's rows to move, and that is a short review.

## The two things the builder saw and did not change

| What | Grade | Why |
|---|---|---|
| The team results' title, "Röda lag vann  3 - 0" | **Defect (D5)**; `game-team-results.png` rejected until it is fixed | See D5 |
| The editor's problem list shows the level check's English in the Swedish interface: "Fel: balls: the level is not for the mode 'ball'" | **Note (N16)**; `editor-team.png` approved | See N16. It is older than W8, it falls under FX_R16.09 (W5, `pågår`), and it is not W8's to fix. It should be recorded against FX_R16.09 |

## Findings

### D5 (Defect): the team results' title is wrong Swedish

- **What.** `assets/text/sv.json` line 1233, `"results.teamWon" : "{0} lag vann  {1}"`, with `team.red` "Röda" and `team.blue` "Blå" (lines 1235–1236). `GameFlow.resultTitle` (line 1779) fills it in, and gives "Röda lag vann  3 - 0" in `game-team-results.png`, or "Blå lag vann …".
  - Without the definite form, "röda lag" reads as the plural, "red teams won".
  - The singular would be "rött lag".
  - Swedish says "Röda laget vann" and "Blå laget vann".
  - The English, "Red team won  3 - 0", is fine.
- **Why it matters.** It is the title of every team match's results, W8's own text, and it is the first thing read when a match ends. Installed as a first reference, it would pin a text known to be wrong.
- **What would close it.** For example "{0} laget vann  {1}". Then render `game-team-results.png` again for review. Only the title should move. Another wording, such as "Röda vann  3 - 0", like the display's "Röda 1 - Blå 0", is the builder's and the customer's choice.

### New Notes

- **N16: the level check's English in the Swedish editor.**
  - What: in `editor-team.png` the problem list shows "Fel: balls: the level is not for the mode 'ball'". `EditorModel.problems` (lines 1609–1616) puts `LevelCheck`'s message as it is into the Swedish frame "Fel: {0}". So every check message has been English in the Swedish editor since the list came. This is the first image to show one.
  - Why: FX_R16.09 (W5, `pågår`) asks for the interface in Swedish and English.
  - What it means for the reference: `editor-team.png` pins the English line. It will move when the messages are translated.
  - Grade: a Note for W8.
- **N17: a kill after the end is in the table, not in the points.**
  - What: in `game-team-results.png` Bruno (blue) has one kill and blue has 0 points.
  - Read, and not proven for this frame: `TeamPlay` stops scoring once the match is decided (`TeamPlay.java` line 312). `GameMatch.finished` waits `END_SECONDS` (2.0 s, line 622) before the results. `MatchStats` counts kills until then. A kill in those two seconds would explain it.
  - Why: a reader may find the table and the score at odds. Whether the table should stop at the deciding moment is for a person to judge.
- **N18: the level's frame lines run behind the display's text** (like N8).
  - In `game-battle.png` the zoom-out puts the level's corner walls under both displays. For example, the line at row 24 runs under "Spelare 2", and a wall line runs beside the "0" of "Blå 0".
  - In `game-team-results.png` the walls cross the title and the column "skott": the "1" of Bruno's "104" touches a wall line.
  - All of it reads at 1×. Whether it is tiring in play is for a person.
- **N19: no match image shows a flag at home in its base.**
  - Its look is held by `editor-team.png`. Read: the editor and the match draw it with the same routines, `TeamMarks.flag` and `TeamMarks.base`.
  - It is held at the editor's zoom only.
  - A person should see a flag at home, and the moment it is taken, in play.
- **N20: no image shows the radar fading over a team object.**
  - `0089` says the radar fades where no view clears everything: a crystal near Månkarusellen's bottom middle.
  - The fade is held by `SharedFramingTest`. I read that test's statement; I did not run it.
- **N21: the raised picture shows space outside the level and hides the ceiling.**
  - In `game-ball.png` rows 583–720 are outside the level, with the radar over them. The ceiling, visible in round 1, is above the picture.
  - The predicted paths run on into the space below the floor (N5).
  - This is the cost `0089` names. Whether it reads as help or as a jolt, and how it moves as the ball rises, is for a person.
- **N22: the lost section's mark is faint over the smoke.** At 1×, in `game-mother-combat.png`, the lost bow section's cross (0.3 strength) is a faint orange X on grey smoke. It is over the smoke now, but it is hard to read which part is lost. This is the look, W9's (visual direction).
- **N23: the reference test for `game-mother-combat.png` cannot see D2.**
  - Measured: with the tests' channel tolerance of 8 (`RenderChainTest` line 29), round 1's image and the new one differ in 12 pixels. `GameRenderTest` allows 0.00005 of 921,600, which is 46 pixels.
  - So `aMotherShipUnderFireShowsItsLostSectionOverTheSmokeAndItsShieldGone` would pass on the image from before the fix.
  - The order itself is held by `GameViewTest.shipsShotsMotherShipsTeamRingsAndCarriedFlagsAreDrawnAfterEveryEffect` (`@Krav("FX_R14.17")`). I read it; I did not run it.
  - The image test's name promises more than it can catch.
- **N24: test names that say more than the still shows.**
  - `theFourClassesAreToldApartByTheirOutlinesEachFiringItsWeapons`: at 1× the scout and the fighter differ mostly by size and colour (N1). No rocket and no bomb is in flight.
  - `aFlagMatchShowsACarriedFlagClearOfTheRadarAndWhereEachTeamsFlagIs`: the blue flag is shown only by the radar and the display's line.
  - `game-mother-combat`'s test: see N23.
  - The images are right. The names could say less, or the `golden` commit could leave them as they are.
- **N25: in the editor, three things share one look, and a chosen zone is marked at its middle.**
  - The base for every team (`editor-team.png`, a white ring with a grey fill) and the shell of air (`editor-atmosphere.png`, a dimmer ring with a grey fill) look alike, and both look like a grey moon (round 1's N3 and N7). The look is W9's.
  - The chosen zone `banan` is marked by a 17 px square at its middle. Here that is inside the planet, so the canvas alone does not tell the zone from the planet as chosen. The panel and the list do.
  - The same colour of square (232, 220, 139) is drawn round a chosen body in `editor-atmosphere.png`.
- **N26: an error in round 1's report.** For identification, round 1 gave `game-flag.png` as `e59d71f7…7f5f6` and `game-ball.png` as `a3a39726…679b8b`. The full sums of those files in `gate8/render/` end in `…077bdd5f6` and `…078cdeb1a`; the beginnings are right. Neither file was to be installed, so it has no effect. Every sum in round 1's install table matches its file.

## Install list

Copy these 26 files by name from the render at `5a1aaac` (the builder's `w8img-render/`) into `client-gdx/src/test/resources/golden/macos-aarch64/`, in one commit of type `golden`.

- Each must have the sum below. A file with another sum needs a new review.
- **7 changed references** (each replaces the file of the same name):

```
d74771be26633d08d31bc9fa9ebe22cf4a9432e780e41c71334a2a0935202b0b  lab-screen.png
9b98165e67961cf8bbd3512c392b5f219e6e3a93a46c53dac3260b5c0370846f  game-menu.png
a9f2ae2a2d6e1c81f94e3e6ce015a0d3439d0006f89dc8d7e42f2fa1326f80d6  game-campaign.png
15b908ff14c97456f6b7e04e05c5408bea71919ba135dd64042ad5496e41dd77  editor.png
9388b55baaa3161695d6d75c81f24e16394d391d4ebeabd08e617d72d1a14e58  editor-mission.png
22688eec7e0a996cd301e6ed91b3e3beaac5c2aa28680d11927addb68062542c  editor-campaign.png
4bb20cb8f359b111ea1c03e5767c20ca361dbd98883d6372bff64f5c5837954c  editor-campaign-long.png
```

- **19 first references:**

```
e1e55abafacc945c30966df6f432bc81a9740fd575faec834e1788baca14684e  game-classes.png
c1cc0a00b8197541229e67809dfe15e932dec80e939f9ed8033a2a7bd023db84  game-battle.png
478eddc89758370272649504c24c1d36326775c3bfd15d3b3128ab4a0ecd4a49  game-flag.png
dbc6eb26c4b017afcd9e332d9432deb9c8778c46570129488b17ee05f67540ed  game-collect.png
58cb423cd7a1d16dc3d63b63d3db43b4825df0c10eeb5cfdb58d37176373cda1  game-ball.png
a87f437b2b6f11890fe3b4000c2fbee18922dce1c50ad7cdfb7af5e649e79b8b  game-hold.png
4d17c396941adddda38359fd36c081cd2ca663517bba2294a555523c6d676fc5  game-ranking.png
b06a47dd7240040e944697b3a50d45e6fcd00562a290b0ef4009251a84d3d817  game-tournament.png
77489557507c6ce6dcf3a17730374a0d168046b106a5f35682c59f580e4b8d3c  game-mother.png
dd995bee1229df9ea59d4791242847d60e75d24b8bd6a9a992939ddc9f92bad4  game-mother-combat.png
ae83cc0c4e077e388b17c4c8879609279ee38356d5608ba32f8d5fecd5d157d6  game-atmosphere.png
2db1b1d2b82ce90b1ecec6fbc51a9be23c1a908e75096aa810a02d9b38553f94  game-mission-together.png
f195323c1c12558a1dd117a47015c9f95ddce237ffd1b339ee95ace1a17c2dca  editor-team.png
b5e3fd14bd6429bc89d93165d5b7f5bf92df856b1c9fde4b0f1b1d503e1039c1  editor-mother.png
f815551c6c1bfb263b56147d9aed8a1ba21995d4127a6aead20b9dec0dad2e8c  editor-atmosphere.png
db7dcabedd03fa51c444059722282bfbdb9c4162ce0577ad1b3a0612c03279d7  game-team-setup.png
5c11f1f3e937deac3d8b217665400ba1b4aefb78a4003340a7adb521683c26d3  game-setup-bomber.png
55533f46861efde23ee38941ec6935bf1b45d951d8d8d0ade983a252930d5c2d  game-tournament-setup.png
ede6e9726e736a9c3f301c96cd2b1476c2c8f878eacdcae2746be5e50055c6b8  game-tournament-end.png
```

- **Do not copy `game-team-results.png`** (D5). Its test stays skipped until a reference is approved.
- `shasum -a 256 -c` on the lines above, run in the target folder after copying, checks them all.
- **Expected after installing:** all 19 W8 tests that were skipped run and pass. The 7 failures `0089` reports go away. Only `aTeamMatchsResultsNameTheWinningTeamAndThePoints` stays skipped. This is assumed from `0089`'s count (69 tests, 7 failed, 20 skipped); I did not see that report.

## What a person must check in play

I cannot judge motion, sound or feel. A person should see:

1. **The shared camera's new moves** (D1, `0089`). Play a team mode with two people on different teams: Strid on Fyrklövern, Erövra flaggan on Dubbelstjärnan, Boll on Brunnarna, Samlarkamp on Månkarusellen.
   - When a ship nears a display or the radar, the view zooms out (within 0.5 s) and comes back in (within 2 s). Does that read as help or as a jolt?
   - On Brunnarna, does the picture rising, with the floor up, empty space below it and the ceiling gone, and then falling again, feel right? (N21)
   - Does the same rule feel right in a shared duel, a race, the waves and a mission flown together? Their probe frames did not move.
   - Then answer `0089`'s question: this rule, the radar stepping aside, a split screen, or a smaller interface.
2. **The radar fading** over a crystal or the ball under it: is it enough to see the object? (N20)
3. **The flag mode's objects:** a flag at home in its base, the moment it is taken, a carried flag over smoke and sparks, and its return. (N19)
4. **A mother ship under fire:** can one read which part is lost while the smoke is on it? (N22)
5. **A team match's results:** the title after D5's fix. Do the table's kills and the score agree when a kill comes in the last two seconds? (N17) Also the level's walls behind the results' text. (N18)
6. **The editor:** place every W8 object, choose a zone round a body and a mother ship, tick a body's air, and use the keys 2 to 7. Can one see what is chosen? (N25) Read the problem list. (N16)
7. **The menus:** step every team mode's setup through its rows, "Lag" with all against all included; a tournament of eight set up, played and finished.
8. **Round 1's points that remain:** the classes at play zoom (N1), the teams' colours (N2), the base for every team (N3), a zone held (N4), the weapons in motion, Samlaren by three and four (N12), and the shell of air (N7).

## What I checked, and what I did not

**Looked at with my own eyes** (at 1×, and in crops of 2× to 10×):

- The eight moved images, whole.
  - For the editor images, the help at 3×, and old and new one over the other.
  - In `game-battle.png`: player 2 by its display, the bots, player 1, and both displays.
  - In `game-flag.png`: the carrier and the radar, and the red base's edge.
  - In `game-ball.png`: the ball, the radar and player 1.
  - In `game-mother-combat.png`: the bow, old and new one over the other at 8×.
- The eight new images, whole.
  - In `editor-team.png`: the red base, the zone, the ball, the north base and the overview map.
  - In `editor-mother.png`: the mother ship at 10×, and the overview map.
  - In `editor-atmosphere.png`: the shell, and the panel's units.
  - In `game-team-results.png`: the title and the table at 2×.
- `game-collect.png` again (unchanged): to see that nothing the new rule frames lies under the interface in it.
- `game-results.png` and `game-setup.png` (unchanged), for comparison.

**Compared by numbers:**

- The SHA-256 of every image in both renders and of every reference.
- The moved images against round 1's, by pixel count and region, with no tolerance and, for `game-mother-combat.png`, with the tests' tolerance of 8.
- `game-setup-bomber.png` against `game-setup.png`.
- Text lines by their bright pixels' extent, and colours and edges as pixel values.

**Read:**

- `0089` whole.
- The diff `46a4392..5a1aaac` of `GameScene`, `GameView`, `TeamMarks`, `Radar`, `GameFlow` and the two help texts, and the new tests in `GameRenderTest`.
- In `RenderProbe`, the class comment and the scenes of the eight new images.
- `RenderChainTest`'s tolerances and skip rule, and `EditorScreen`'s help layout.
- `EditorModel.problems`, `TeamMarks.addPlaced`, `SceneBuilder` where it draws a flag, `MatchStats.accept`, `TeamPlay.kills` and line 312, and `GameMatch.finished`.
- The levels Dubbelstjärnan and Vågskålen, and the texts `results.teamWon`, `team.red` and `team.blue` in both languages.
- The requirements FX_R08.10, FX_R08.12, FX_R14.17, FX_R16.04, FX_R16.09 and FX_R11.17.
- The statements of `SharedFramingTest`, `GameViewTest`'s FX_R14.17 test, `TeamGameTest`'s title test and `EditorSessionTest`'s help test (names and tags only).

**Not checked:**

- A render of my own, and whether two renders agree.
- The `renderTest` report of `0089` (69 tests, 7 failed, 20 skipped).
- Any test run: `SharedFramingTest`, `GameViewTest` and the others are read, not run.
- Motion, sound and feel.
- Other platforms, window sizes, text sizes, and English screens.
- Whether the bots' play and the 3–0 match are what the simulation should give.
- N17's cause is read from code, not shown for this frame.
