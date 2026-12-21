# Image review, wave W8, gate: the probe images at commit a67ae68

Reviewer: `bildgranskare`. Date: 2026-12-09. Platform: macOS 26.2, Apple M1 (`macos-aarch64`; the renderer "Apple M1" in `timing.properties`).

**Setup**

- Commit `a67ae68` (tip of `w8`), in the detached worktree `rev-img` in the session's scratch folder. This report is the only file I wrote there. Nothing was committed, and no reference image was installed, copied or changed. `git status` in the worktree was empty before I wrote this report.
- **I did not render.** The machine is short of memory and disk, and the coordinator asked me not to. The images are the ones the gate's `check` rendered. The coordinator copied them to the scratch folder's `gate8/render/`, with `layout.txt`, `timing.properties` and the `renderTest` report.
  - `gate8/commit.txt` reads `a67ae68`. `gate8/check.log` shows `renderProbe` and `renderTest` running (in the copy `w8m`).
  - That the images are of `a67ae68` is the coordinator's word. What I checked: every W8 scene that `RenderProbe` at `a67ae68` sets up is in them, and each agrees with its setup.
  - Since I made no render of my own, I could not check that two renders are byte-identical. W7 did check that.
- The references are the 30 files in `client-gdx/src/test/resources/golden/macos-aarch64/` at `a67ae68`.
- My crops, a contact sheet and a small pixel tool are in the scratch folder, outside the worktree.

**Verdict: no Obstacle, 4 Defects, 15 Notes. Of the 19 images, 17 are approved and 2 are rejected: `game-flag.png` and `game-ball.png` (D1).**

- All seven changed images are approved. Each change is one that W8 meant, and nothing in them is cut, overlapping or unreadable.
- Of the twelve new images, ten are approved.
- The main finding is D1. In the team modes' shared view, the display and the radar lie over the things that matter: a person's own ship, the flag and the ball.

## The images

| Image | Verdict | What it shows | What is wrong | SHA-256 |
|---|---|---|---|---|
| `lab-screen.png` (changed) | **Approve as reference** | The lab's screen. The panel's last line now reads "(93 till nedanför)" | Nothing. N14 | `d74771be26633d08d31bc9fa9ebe22cf4a9432e780e41c71334a2a0935202b0b` |
| `editor.png` (changed) | **Approve as reference** | W7's editor on Tvillingarna, with six new tools in the bar (Flagga, Boll, Kristall, Bas, Håll-zon, Moderskepp) and the new row "Atmosfär" for the chosen moon | Nothing that holds it back. N9, N10 | `9a1506252f2dfbf0475fed20584bd34430f6183a9fd398a0422591d422a291d5` |
| `editor-mission.png` (changed) | **Approve as reference** | W7's mission tool. Only the tool bar changed | Nothing | `05d092c8458176c7e3dd59b9244235f62ef9ae93807933223203e328c1ab2945` |
| `editor-campaign.png` (changed) | **Approve as reference** | W7's campaign tool. The tool bar changed, and each "Öppnas av" has a twelfth box, "12: Belägringen" | Nothing | `f0f37828bf0bc6d891e26c1bebdd90631ccb8aa1cd6eff4b0885cff5b3ec9a80` |
| `editor-campaign-long.png` (changed) | **Approve as reference** | W7's forty-mission campaign. Only the tool bar changed | Nothing | `3e72b5b08b81eb423f6947d7471f54b6d8a8aad6dcecd2e6e9e94737e4aa01b3` |
| `game-menu.png` (changed) | **Approve as reference** | The main menu, with a seventh row "Turnering" after "Spela" | Nothing | `9b98165e67961cf8bbd3512c392b5f219e6e3a93a46c53dac3260b5c0370846f` |
| `game-campaign.png` (changed) | **Approve as reference** | The mission's setup. New: the row "Antal spelare" (1, greyed), the campaign's description on two lines, and twelve missions down to "12. Belägringen" | Nothing | `a9f2ae2a2d6e1c81f94e3e6ce015a0d3439d0006f89dc8d7e42f2fa1326f80d6` |
| `game-classes.png` (new) | **Approve as first reference** | The four classes in a shared view: a defender firing its laser, a scout firing its spreader and a missile, and bots in a bomber (with a mine laid) and a fighter | Nothing that holds it back. N1, N8 | `e1e55abafacc945c30966df6f432bc81a9740fd575faec834e1788baca14684e` |
| `game-battle.png` (new) | **Approve as first reference** | Strid on Fyrklövern, 25 s in: four ships with team rings, "Röda 1 - Blå 0", "155 s kvar, först till 3" | Player 2's own ship lies under its display (D1). N2 | `684c4771d318dcd6b416bc1540670765f7ab16eedef9e91e2a59e80290423555` |
| `game-flag.png` (new) | **Reject** | Erövra flaggan on Dubbelstjärnan, 25 s in: a blue-team bot carrying the red flag; "Er flagga är tagen" / "Er flagga står hemma" | The only flag in view, and its carrier, lie inside the radar's square. No base and no flag at home are in view (D1) | not approved; for identification: `e59d71f7…7f5f6` |
| `game-collect.png` (new) | **Approve as first reference** | Samlarkamp on Månkarusellen, 12 s in: six crystals, the two bases for every team, team rings, the score | Nothing that holds it back. N2, N3 | `dbc6eb26c4b017afcd9e332d9432deb9c8778c46570129488b17ee05f67540ed` |
| `game-ball.png` (new) | **Reject** | Boll on Brunnarna, 20 s in: the red and the blue goal, two persons resting on the floor, two bots | The ball lies inside the radar's square, just above its frame line and the radar's own mark of the ball, with a bot in the square too (D1). N5 | not approved; for identification: `a3a39726…679b8b` |
| `game-hold.png` (new) | **Approve as first reference** | Håll zonen on Vågskålen, 20 s in: the zone's two white rings round the planet, with one ship of each team inside it, so no team holds it | Nothing. N2, N4 | `a87f437b2b6f11890fe3b4000c2fbee18922dce1c50ad7cdfb7af5e649e79b8b` |
| `game-ranking.png` (new) | **Approve as first reference** | "Ranglista": the Elo sentence and four profiles, two of them sharing third place | Nothing. N11 | `4d17c396941adddda38359fd36c081cd2ca663517bba2294a555523c6d676fc5` |
| `game-tournament.png` (new) | **Approve as first reference** | "Turnering": three rows, the rules on two lines, the table of five after four matches, and "Match 5 av 10" | Nothing. N11 | `b06a47dd7240040e944697b3a50d45e6fcd00562a290b0ef4009251a84d3d817` |
| `game-mother.png` (new) | **Approve as first reference** | Härskaren whole in a zoomed-out view: its outline, every part by its kind, and its shield ring. Both displays name its parts | Nothing that holds it back. N8 | `77489557507c6ce6dcf3a17730374a0d168046b106a5f35682c59f580e4b8d3c` |
| `game-mother-combat.png` (new) | **Approve as first reference** | Six seconds later: the shield gone, the bow section lost, player 1's stream of shots, and player 2 hurt | Smoke lies over the lost bow section (D2). N6 | `ce8ad97bf6379a058bd3232c232399f2b0afdb7bf20a997b5a190f6ddce766cb` |
| `game-atmosphere.png` (new) | **Approve as first reference** | A planet with a faint shell of air, a moon without one, player 1 and a stone inside the shell, and player 2 outside it | Nothing that holds it back. N7 | `ae83cc0c4e077e388b17c4c8879609279ee38356d5608ba32f8d5fecd5d157d6` |
| `game-mission-together.png` (new) | **Approve as first reference** | Samlaren flown by two people in a split screen, 2 s in. Each pane has its display with the step being typed and the shared goals | Nothing that holds it back. N8, N12, N13 | `2db1b1d2b82ce90b1ecec6fbc51a9be23c1a908e75096aa810a02d9b38553f94` |

**How to install.**

- Copy the seven changed images, by name, into `client-gdx/src/test/resources/golden/macos-aarch64/` in one commit of type `golden`. Each must have the sum above. An image with another sum needs a new review.
- The ten approved new images may go in the same commit. `RenderProbe` calls them "not a reference", so whether they become references is the builder's and the customer's choice. If they do, each must have the sum above, needs a test of its own in the same commit, named after what it shows, and needs `RenderProbe`'s comment changed where it says "not a reference" (N15).
- Do not copy `game-flag.png` or `game-ball.png`.
- Approving `game-battle.png` and `game-mother-combat.png` does not settle D1 or D2. If either is fixed in the camera, the display, the radar or the drawing order, the images it touches will move and come back for review: `game-battle.png`, `game-mother-combat.png`, `game-mother.png`, and possibly `game-collect.png`, `game-hold.png` and `game-classes.png`.

**Other probe images without a reference.** There are ten, all older than W8: `distorted.png`, `norings.png`, `lab-dense.png`, `lab-start-dense.png`, `lab-liftoff.png`, `lab-failure.png`, `lab-object-before.png`, `lab-object.png`, `lab-blast.png` and `lab-blast-flat.png`.

- I looked at them on a contact sheet at reduced size. None is black, broken or upside down.
- `lab-failure.png` shows its red failure text.
- The log's "levels/flyglabb.json: the file is missing" is that scene's own setup.
- I propose no reference for them (as W7's N16).

## Renders and tests

**The image tests.** From the gate's `renderTest` report: 49 tests, 7 failed, 0 ignored. The seven failures are the seven changed images, and there are no others:

| Test | Image | The test's numbers (tolerance 8) | My count with no tolerance |
|---|---|---|---|
| `FlightLabRenderTest.theLabScreenWithMeasurementsAndPanelMatchesItsReference` | `lab-screen.png` | 111 pixels, largest channel difference 229 | 135 |
| `GameRenderTest.theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties` | `editor.png` | 26,859, 255 | 27,767 |
| `GameRenderTest.theEditorsMissionToolShowsTheMissionsPartsAndTheGoalInHandWithItsZoneRinged` | `editor-mission.png` | 10,131, 255 | 10,487 |
| `GameRenderTest.theEditorsCampaignToolShowsEachMissionWithWhatOpensItInsideThePanel` | `editor-campaign.png` | 11,701, 255 | 12,517 |
| `GameRenderTest.aCampaignOfFortyMissionsWithLongNamesStaysInsideThePanel` | `editor-campaign-long.png` | 10,060, 255 | 10,462 |
| `GameRenderTest.theMainMenuAndTheDuelSetupMatchTheirReferences` | `game-menu.png` | 2,594, 253 | 3,318 |
| `GameRenderTest.theMissionsSetupShowsTheCampaignWithItsLocksAndTheStarsLimitsBesideTheRows` | `game-campaign.png` | 56,481, 251 | 72,737 |

**Unchanged images.** The other 23 images that have a reference are byte-identical to it (`cmp`): `chain`, `screen`, `world`, `lab`, `lab-wide`, `lab-start`, `game-setup`, `game-split`, `game-pause`, `game-shared`, `game-marks`, `game-objects`, `game-enemies`, `game-race`, `game-waves`, `game-briefing`, `game-map`, `game-tutorial`, `game-door`, `game-door-map`, `game-tether`, `game-results` and `editor-testplay`. So W8 moved no image of a duel, an older object or a W7 mission. That `game-setup.png` did not move agrees with `0080` (the Fighter's texts kept). I did not open these 23.

**`layout.txt`** has eight lines, each "nothing cut": four editor windows at 1280 × 720 and at 1024 × 640.

## The seven changed images

Each was compared with its reference by laying the old image over the new and counting by region, with no tolerance. I also looked at both side by side at 2× to 4×.

### `lab-screen.png`: approved

- **What changed:** 135 pixels, all in rows 592–603, columns 33–48. These are the two digits of "(85 till nedanför)", which now reads "(93 till nedanför)". I looked at old and new at 4×, and the digits are whole.
- **Why:** tuning format 8 adds eight values (`git diff ee4ac97 a67ae68 -- assets/data/tuning.json`): `jump.distance`, `jump.charge`, the three `shieldPulse.*`, `mode.reach`, `collect.carry` and `camera.fightDistance`. 85 + 8 = 93. The file holds 117 values besides `formatVersion`, and 24 shown + 93 = 117.
- **Not in the image:** the plan's sixteenth lab scene (`MotherShipScene`). It belongs to the `lab` module's report, not to the flight lab's screen. No probe image shows it.

### `editor.png`: approved

| Part | Change |
|---|---|
| Title, command bar, canvas, overview map, status line and help, rows 0–51 and 96–720 left of the panel | None: identical |
| Tool bar, rows 52–95 | Still three rows. Row 2 now runs from [Välj] to **Flagga Boll Kristall Bas**; its last label ends at x 1204. Row 3 is **Håll-zon Moderskepp** Grupp Uppdrag Kampanj Provkropp Provspela här. Every label is whole |
| Side panel, rows 548–566 | A new row, "Atmosfär", with an unticked box, under "Stjärna" |
| Side panel, rows 570–635 | The object list is 23 px lower. It now shows one row, "ram-nere (vägg)", and a sliver (N10) |
| Scrollbar, rows 430–437 | The thumb is shorter: the page is longer |

- **Explained by the notes:** the five team tools by `0081` (line 53: "a tool for each (keys 2 to 6)"), Moderskepp by `0084` (key 7), and the row "Atmosfär" by `0086` (`fieldHelp.bodyDef.atmosphere`). Nothing changed that a note does not name.
- **Not changed:** the help's three lines, which name none of the six new keys (N9).

### `editor-mission.png` and `editor-campaign-long.png`: approved

- Only rows 52–95 changed: the tool bar.
- With "Gravitationsfält" not in brackets on row 1, row 2 here runs to Håll-zon, which ends at x 1266, 14 px inside the window. Row 3 is Moderskepp to Provspela här.
- In `editor-mission.png` the tool [Uppdrag] is marked. In `editor-campaign-long.png` it is [Kampanj]. Every other pixel is the reference's.

### `editor-campaign.png`: approved

- Rows 52–95 changed as above.
- Rows 347–362 and 513–528, columns 974–1093: in the "Öppnas av" of missions 1 and 2, a box "12: Belägringen" after "11: Tjuven", on the same fourth line.
- Rows 199–205: the scrollbar's thumb, since the page is longer.
- This is `0084`'s twelfth mission. The boxes stay inside the panel, and `layout.txt` says nothing is cut at either window size.

### `game-menu.png`: approved

- Rows 107–208 changed. A row "Turnering" stands after "Spela" (`0082`), and Flyglabb, Editor, Inställningar, Profiler and Avsluta stand one row (18 px) lower.
- The title and the help did not move. The seven rows end at row 208, far above the help at row 672.

### `game-campaign.png`: approved

What changed, top to bottom:

- **Rows.** A row "Antal spelare" with the value "1", both greyed, stands under "Svårighetsgrad" (`0086`: Övningen's level has one start point). Every row below stands 18 px lower. "Starta" is at rows 467–477.
- **The campaign beside the rows:**
  - The description is now two lines: "… Efter Budet öppnas två vägar: vajerns och vapnens," / "och vapnens slutar med Belägringen." The first line ends at x 1213, inside the window.
  - The list runs to "12. Belägringen  låst: vinn först Tjuven" (rows 340–354).
  - The stars' limits stand at rows 377–424.
- **The briefing under the rows** is 18 px lower and ends at row 600. The help is at rows 672–685, so there are 72 px between them.

Read in code: the list beside the rows can no longer run past the rows (`ScreenLayout.Menu.linesBeside`, `GameFlow.campaignLines` line 1108), so W7's H1 cannot come back with a longer campaign. Nothing overlaps.

## The twelve new images

### `game-classes.png`: approved

The shared view of four, zoomed out so that all four ships are in it.

| Seat | Class (display) | Where | Drawn as (seen at 10× and 16×) |
|---|---|---|---|
| Player 1, green | Defender: "Laser (energi)", "Bomber 4", Massa 35.3 | about (553, 431) | A blunt seven-sided outline, about 13 × 12 px, with a flat stern and a pointed nose to the right. It has no ring, being over 12 px. A green beam runs from it to the scout's ring at x about 716 |
| Player 2, yellow | Scout: "Spridare (energi)", "Missiler 5" | about (727, 431) | A blob about 7 × 6 px inside the small-ship ring, with the ring's arrow pointing left. A white arc on the ring's left side marks the laser's hit. Five spreader shots fan out at x 608–616, rows about 392–470. A missile's dart with its tail is at about (650, 422) |
| Cleo (bot), white | Bomber: "Raket (energi)", "Minor 1" | about (560, 290) | A wide notched delta, about 11 × 11 px, in the ring, with its arrow pointing up and right and an exhaust flame astern. A mine it laid (an orange spiked ball on a foot, with its faint ring) is just to its left |
| Dag (bot), ember | Fighter: "Kanon (energi)", "Bomber 3" | about (720, 289) | A notched arrow, about 7 × 10 px with its tail mark, in the ring, pointing down. Its cannon shot is at (720, 346) |

- **The four classes can be told apart by outline,** at the magnification I looked at them. The defender (no ring) and the bomber (wide) also stand out at 1×. At 1× the scout and the fighter differ mostly by size and colour (N1).
- **Weapons seen:** the laser's beam, the spreader's fan, the missile's dart, a mine and a cannon shot. No rocket is in flight in this frame. The probe's comment says the bots "fire at the nearest", and the bomber has laid a mine.
- **FX_R08.10:** each ship under 12 px has its ring and arrow, and none is drawn under 6 px.
- **FX_R14.17:** the bomber's hull is drawn whole over its own exhaust.

### `game-battle.png`: approved, with D1

- **The display** in both corners reads "Röda 1 - Blå 0" and "155 s kvar, först till 3". 25 s into a 180 s match agrees with 155 s.
- **The teams.** Every ship has a team ring inside its small-ship ring:
  - player 1: green, with a red ring;
  - player 2: yellow, with a blue ring;
  - a bot with a blue ring at about (380, 488);
  - a bot with a red ring at about (490, 467). Its two rings are both ember (N2).
- **The radar** shows the four planets and the ships.
- **What is wrong:** player 2's ship, at about (1172, 101), lies between its display's rows 87–96 and 104–114. Its ring and arrow are under "Bomber 4" (D1). At 4× I can find it. At 1× it is lost among the letters.

### `game-flag.png`: rejected

- **What reads:**
  - player 1's display: "Röda 0 - Blå 0", "155 s kvar, först till 3", "Er flagga är tagen";
  - player 2's display: "Tillbaka om 0.6 s" and "Er flagga står hemma";
  - player 1 with a red team ring;
  - a bot with a blue ring carrying the red flag (a red pennant on a white pole over it).

  These agree with each other: the red team's flag is taken by a blue ship, and the blue flag is at home.
- **Why it is rejected:** the carrier and the flag are at about columns 585–615, rows 640–685. That is inside the radar's square (columns 560–719, rows 552–709), across the field's frame line on the radar and beside the frame of the view. The exhaust trail runs through the radar too.
  - No base and no flag at home are in the world view. The red base's faint ring is on the radar at about (573, 630), just below the frame of the view, where the level's `röda-basen` (400, 1500) falls on the radar.
  - So the image does not show what the mode's objects look like. It shows them mixed with the radar's marks (D1).
- **What would close it:** a frame in which a base with its flag at home, and a carried flag, both lie clear of the radar. Render again after D1's question is settled.

### `game-collect.png`: approved

- **Six crystals,** white diamonds about 4 × 8 px, at (400, 120), (300, 280), (400, 360), (880, 360), (980, 440) and (880, 600). I can tell them from the stars at 1×.
- **The two bases for every team** (`team` −1) are white rings with a faint fill, at the top left and the bottom right. Each is half outside the window (N3). On the radar they are white rings.
- **Teams:** player 1 has a red team ring and player 2 a blue one. The two bots are at the window's top and bottom edges, half out of view.
- **The display:** "Röda 0 - Blå 0", "168 s kvar, först till 3".
- **Not in the image:** a carried crystal (the small diamonds beside a carrier). After 12 s nobody has one.

### `game-ball.png`: rejected

- **What reads:**
  - the red goal at the left and the blue goal at the right, each a ring in its team's colour with a faint fill;
  - the field's walls and two platforms;
  - both persons resting on the floor, with their team rings;
  - the score "Röda 0 - Blå 0" and "160 s kvar, först till 3".
- **Why it is rejected:** the ball, a white disc with a ring about 10 px across at about (636, 661), lies inside the radar's square (columns 560–719, rows 552–709).
  - It lies just above the radar's frame line (row 670) and the radar's own grey mark of the ball at (638–642, 668–671), 1 px apart.
  - A bot with a blue ring (columns 654–679, rows 594–622) is inside the square too.
  - At 1× I took the ball for one of the radar's marks.
  - This is not chance. Brunnarna's ball has its home at (2400, 40), the bottom middle of the level. When the view holds the whole field, the bottom middle is where the radar is (D1).
- **What would close it:** a frame in which the ball and the ships lie clear of the radar. Render again after D1's question is settled.

### `game-hold.png`: approved

- **The zone** `banan` is two white rings, about 112 and 166 px from the planet's centre (420 and 620 e).
- **Two bots are inside the zone,** one with a blue team ring at about (540, 251) and one with a red ring at about (738, 468). So no team holds the zone. It is not filled, and the score is 0–0. That agrees with `0081`: a zone with ships of two teams is held by none.
- **Both persons** are clear of the displays and of the radar.
- **Not in the image:** a zone filled in its holder's colour (N4).

### `game-ranking.png`: approved

- **What reads:**
  - the title "Ranglista";
  - "> Tillbaka";
  - "Betyget räknas som Elo: alla börjar på 1000, och en vinst mot den som har högre betyg ger mer.";
  - a table with the headings betyg, matcher, vunna, oavgjorda and förlorade.
- **Checked against the probe's `ranglista.json`:** Anna 1043, 8 matches (5, 1, 2); Cecilia 1021, 5 (3, 0, 2); Bertil 968, 7 (2, 1, 4); David 968, 4 (1, 0, 3). The places are 1, 2, 3 and 3. Each row's matches are its wins, draws and losses added together.
- **Layout:** the table ends at x 432. Every glyph is whole. The columns are right-aligned to within 1–3 px (N11).

### `game-tournament.png`: approved

- **What reads:**
  - the rows "Spela nästa match", "Till menyn, turneringen sparas" and "Avbryt turneringen";
  - "Alla möter alla en gång: vinst 3 poäng, oavgjort 1.";
  - "Den som står först flyger med spelare 1:s tangenter, den andra med spelare 2:s.";
  - a table with the headings spelade, vunna, oavgjorda, förlorade and poäng;
  - "Match 5 av 10: Gäst 4 mot Gäst 2".
- **Checked against the probe's `turnering.json`** (entrants Anna, a guest, Ada, a guest and Frej; four matches played):

| Entrant | Played | Won | Drawn | Lost | Points | In the image |
|---|---|---|---|---|---|---|
| Frej (bot) | 2 | 2 | 0 | 0 | 6 | 1. ✓ |
| Anna | 1 | 1 | 0 | 0 | 3 | 2. ✓ |
| Ada (bot) | 2 | 0 | 1 | 1 | 1 | 3. ✓ |
| Gäst 4 | 2 | 0 | 1 | 1 | 1 | 3. ✓ |
| Gäst 2 | 1 | 0 | 0 | 1 | 0 | 5. ✓ |

- Five entrants play ten matches, so "Match 5 av 10" is right.
- **Layout:** the table ends at x 434. Everything is inside the window and whole (N11).

### `game-mother.png`: approved

**The camera has zoomed out on the whole ship.** The shield's ring spans columns 318–491 and rows 389–562, with margin on every side. Player 1 is at the right, before the bow, facing it. Player 2 is above, within a turret's reach, with two ember shots between it and the ship (x about 440).

**Every part is told by its kind** (seen at 4×), as `0084` and `MotherMarks` say:

- the hull sections (the display counts twelve), each a faint ring;
- the core, a filled disc in the middle;
- four turrets, each a small ring with its barrel, at the hull's corners;
- the shield generator, two white rings, forward;
- the hangar, a ring with a bar, below;
- the engine, a ring with a yellow flame astern;
- the class's outline round them all, and the shield's faint grey ring round the whole ship.

**Both displays** have three lines: "Härskaren: sköld 200" / "Kärna 100 %, motor 100 %" / "Torn 4/4, skrov 12/12, hangar 4". Player 2's longest line ends at x 1235, inside the window. At 1× a star over "Kärna" makes it read "Kårna" (N8).

### `game-mother-combat.png`: approved, with D2

- **The displays:** "Härskaren: sköld 0" and "skrov 11/12". The shield's ring is gone.
- **The bow section is lost.** It is drawn as a faint ring with a cross, at about columns 437–452 and rows 455–475, under a cloud of grey smoke (D2).
- **Player 1's shots** are a stream of green dots from x 466 to 840 at row 468.
- **Player 2's display** reads "Skrov 24 Sköld 0". No turret shot is in flight in this frame (N6).
- The camera is a little further out than in `game-mother.png`. Player 1 is moving ("Fart 80", its path line pointing away from the ship), and the whole ship is still in view.

### `game-atmosphere.png`: approved

- **The planet** has a shell of air: a faint grey disc (22, 24, 26) to about 185 px from its centre, with a slightly brighter edge. The planet itself has a radius of about 98 px. Stars shine through the shell.
- **The moon** at the top right has no shell, only its faint ring of pull.
- **Player 1** is inside the shell, with its predicted path down to the planet marked by a red ring. **Player 2** is outside it. **The stone** at about (618, 467) is in the air.
- **What tells it apart:** the shell is a filled disc, and every pull's edge is a hollow line, so it cannot be taken for a pull's edge.
- **The radar's square** covers the shell's lower right part (N7).
- This agrees with `0086` and `SceneBuilder.addAir`.

### `game-mission-together.png`: approved

- **Two panes** of 640 px, with the divider at column 640. Each pane holds its own player at mid-height, and both ships are in each pane, inside a small zone near the level's west edge.
- **Each display,** whole and inside its pane:
  - Spelare N, the status lines and "Liv 3   Tid kvar 148 s";
  - "> Kristallerna ligger i en ring tätt intill Dimjätten. Flyg dit, men inte rakt på:", typed 2 s in at 40 characters a second (the full text, 102 characters, goes on "sikta bredvid jätten.");
  - "[ ] Ta hem sex kristaller till basen (0/6)";
  - "( ) Flyg ett helt varv runt Dimjätten (0/1) (valfritt)".

  The step's line ends at x 480 in the left pane and at x 1120 in the right one.
- **The goals are shared** (0/6 in both).
- **Each pane has its own radar,** with the ring of crystals round the planet.
- The zone's edge runs under the step's text in the left pane (N13).

## Findings

### D1 (Defect): in the team modes' shared view, the display and the radar lie over the things that matter

- **What.** In three of the five team-mode images, a thing a player must see lies under the interface:
  - `game-battle.png`: player 2's own ship, at about (1172, 101), lies under its display, between the lines "Massa 13.5 Acceleration 163" and "Efterbrännare Bomber 4".
  - `game-flag.png`: the only flag in view, and the bot carrying it, lie inside the radar's square, at columns 585–615, rows 640–685.
  - `game-ball.png`: the ball, at its home, lies inside the radar's square, just above the radar's frame line and next to the radar's mark of the ball. A bot is in the square too.
- **Why it happens (seen and read; how often is assumed).**
  - Seen: player 1 has a red team ring in all five team-mode images. Player 2 has a blue one in the four where it is in view (in `game-flag.png` it is waiting to come back).
  - Read: each team starts at its own end of the level (the levels' `spawns`: `team` 0 in the west, or the south-west on Månkarusellen, and `team` 1 at the opposite end).
  - Seen: the shared camera frames both persons. In `game-battle.png`, `game-ball.png` and `game-hold.png` it has zoomed out until they stand near the window's edges. That is where the displays are, at the top corners, and the radar, at the bottom middle.
  - In `game-ball.png` and `game-collect.png` the view holds about the whole field, so the radar sits over the field's bottom middle. That is exactly where Brunnarna has the ball's home.
  - I have seen one frame of each. How often it happens in play I have not seen.
- **Why it matters.** FX_R08.10 (`klar`) asks that the own ship be seen. The modes' requirements (FX_R09.01.06 and .08, `klar`) rest on seeing the flag and the ball. Assumed, not seen: a ball whose home is under the radar is under it again after every goal, whenever the persons are far apart.
- **What would close it.** This is the builder's and the customer's choice. Options: the shared camera keeps the persons' ships clear of the displays and the radar (a margin for them); the radar steps aside or fades over things beneath it; or the team modes split the screen when the persons are on different teams. Then render again, and choose probe frames in which the flag, its base and the ball lie clear.
- **Not affected:** this is not a colour question, so direction B does not answer it.

### D2 (Defect): a mother ship is drawn under smoke and sparks

- **What (read in code).** `GameView` (lines 717–723) puts `MotherMarks.add` and `TeamMarks.add` into the `level` layer. `GameScene.build` draws that layer at line 50, before the predicted paths, and draws the particles at line 68. So particles and smoke are drawn over a mother ship's outline and parts, and over a carried flag and a ship's team ring. Ordinary ships and shots are drawn after the particles, as FX_R14.17 asks.
- **What (seen).** In `game-mother-combat.png` the grey smoke at the lost bow section, at about columns 437–452 and rows 455–475, covers most of that section's faint ring and cross. The standing parts and the outline were whole in this frame.
- **Why it matters.** FX_R14.17 (`klar`): "Skepp och skott ska alltid ritas ovanpå partiklar och rök och aldrig döljas av effekter." A mother ship is a ship (FX_R12.08). When it is under fire its bow is where the smoke is, and its parts' state is what the player reads.
- **What would close it.** Draw the mother ship after the particles and before the small ships. The carried flag and the team rings should probably move the same way. Then render `game-mother.png` and `game-mother-combat.png` again.

### D3 (Defect): no image shows W8's objects in the editor

- **What.** The editor images show the new tool buttons and the unticked row "Atmosfär". No image shows any of the following, though `0081` says "The editor draws the placed objects alike" and `0084` says "the canvas draws its outline and parts where it stands":
  - a flag, a ball, a crystal, a base or a zone to hold, placed in the canvas;
  - a mother ship placed in the canvas (`MotherMarks.addPlaced`);
  - a body with its air ticked, with the rows for height and drag;
  - the panel of any of these objects, such as a mother ship's class, behaviour and path, or a zone's body, inner and outer radius.
- **Why it matters.** As W7's B1: these are `klar` (FX_R07.03.13, FX_R12.07, FX_R04.30), and how they look in the editor rests on no picture anyone has looked at. The panel is where W7 found H2.
- **What would close it.** One probe image of the editor on a team level (Vågskålen has flags, crystals, bases for teams and for all, and a zone to hold), with a mother ship's panel open or a body's air ticked.

### D4 (Defect): no image shows W8's new menu pages

- **What.** No image shows any of these:
  - a team mode's setup, with its rows for the limit, the length, the ships and the teams, up to 16 ships;
  - the setup with another class chosen (only the Fighter's texts are in `game-setup.png`);
  - a team match's results, whose title names the winning team and the points (`0081`);
  - the tournament's own setup (choosing the entrants) and a tournament played to its end.
- **Why it matters.** As W7's B2: menus that grow with W8's choices are where W7 found H1. `game-campaign.png` shows that the setup now has one more row.
- **What would close it.** Probe images of a team mode's setup with the most rows, of a team match's results, and of the tournament's setup.

### Notes

**Seen in the team modes' images**

- **N1: at the zoom of a shared view of four, three of the classes are a small outline inside the small-ship ring.**
  - In `game-classes.png` the scout is about 7 × 6 px and the fighter about 7 × 10 px. At 1× they differ mostly by size and colour.
  - The defender's heading is told by its blunt outline alone, and here also by its beam.
  - The display names the weapons, not the class.
  - A person should judge the classes at play zoom, alone in a pane and in a shared view.
- **N2: a team is told by the colour of a ring, not by its shape** (FX_R14.19, `pågår`).
  - Team 0 is EMBER, the colour of every computer ship and of player 4. Team 1 is the walls' blue (`TeamMarks.colour`). So a red-team bot is an ember ship in two ember rings (`game-battle.png`, about (490, 467)), and one reads its team as "not blue".
  - This is direction B's to solve (colour), and it does not make a team unreadable now.
- **N3: the base for every team reads like a grey moon.** It is a white ring with a faint white fill, and at the window's edge in `game-collect.png` I first took it for a body. Both bases there are half outside the window, since the camera frames only the persons. A person should judge whether a base is found at a glance.
- **N4: no image shows a zone held.** In `game-hold.png` both teams are in the zone, so it is not filled. A zone filled in its holder's colour, and the fill's change as the holder changes, are for a person in play.
- **N5: the predicted path runs through the floor.** In `game-ball.png` both persons rest on the floor wall (row 664), and each has its faint path line from the ship straight down through the wall to the window's bottom (player 1 at column 106, player 2 at 1173). The path marks only where it meets a body (`SceneBuilder.addPath`). The line is older than W8 (Övningen's briefing names it), and this is the first image with a ship at rest on a floor.

**Seen in the other new images**

- **N6: `game-mother-combat.png` has no turret shot in flight.** Player 2's display ("Skrov 24 Sköld 0") shows the turret's work. The probe's comment says "a turret firing at player 2", and `game-mother.png` has the shots.
- **N7: the shell of air is a faint grey disc, and the radar covers its lower right part.** Whether it reads as air at a glance, and against a busy sky, is for a person. Its look is W9's (B).
- **N8: background stars show through the display's text** (W6's N8, W7's N13):
  - in `game-mother.png`, a star over "Kärna" in player 1's display makes it read "Kårna" at 1×;
  - "Fart 0˚" in `game-classes.png`;
  - "varv" and "Dimjätten·" in the right pane of `game-mission-together.png`.
- **N11: the tables' columns are right-aligned to within 1–3 px.** In `game-ranking.png`, "968" ends 2 px right of "1043". The tables read well. It comes of padding with spaces in a proportional font.
- **N12: the step's text in a split pane has room, but not much.**
  - Measured: the step's line takes 5.6 px a character (83 characters in 466 px).
  - Estimated from that: Samlaren's longest text, 102 characters with its "> ", takes about 590 px. The left pane has 626 px from the margin.
  - Read: Samlaren is the only shipped mission with more than one start point (its level has four). The missions with texts of up to 125 characters (about 710 px) have one start point each, so they cannot be flown in a pane of 640.
  - The display does not wrap (W7's N15).
  - Not seen: three or four people, and a larger text size (FX_R16.15).
- **N13: the zone's edge runs under the step's text.** In the left pane of `game-mission-together.png`, the rectangle's left edge (column 434) crosses the line between "inte" and "rakt". The text still reads. This is the same kind of thing as W7's N9.

**Seen in the editor's images**

- **N9: the editor's help names none of W8's six new keys.**
  - `EditorModel.TOOL_KEYS` (line 92) gives Flagga, Boll, Kristall, Bas, Håll-zon and Moderskepp the keys 2 to 7, and `0081` and `0084` name them.
  - The help (`editor.help`, line 333 of `sv.json` and of `en.json`) still ends its tool keys with "1 kampanj  Q provkropp  T provspela här", and `editor.png` shows it so.
  - FX_R11.17 asks for shortcuts for the most used tools, not for a full list, so this is a Note.
- **N10: the object list shrinks again.** The row "Atmosfär" takes 23 px from it. In `editor.png` it shows one row and a sliver, where W7 showed two (W7's N4).

**About the notes**

- **N14: `0084` says two things about the lab's panel.** Line 115 says `camera.fightDistance` is "not in the flight lab's panel". Line 156 says the panel "lists [it] with the rest". The image agrees with line 156: 24 + 93 = 117, every value in the file. Line 115 should be put right.
- **N15: `RenderProbe`'s class comment needs changing for the `golden` commit.** It says "not a reference" of `game-classes.png`, `game-ranking.png`, `game-tournament.png`, `game-mother.png` and `game-mother-combat.png`, and of the team modes, the atmosphere and the mission together in their methods' comments. Change it for those that become references.

## What a person must check in play

I cannot judge motion, sound or feel. A person should see:

1. **A team mode in a shared screen,** two people on different teams (Strid on Fyrklövern, Erövra flaggan on Dubbelstjärnan, Boll on Brunnarna): does the own ship come under its display, and the ball or the flag under the radar? Should the team modes split the screen? (D1)
2. **A mother ship under fire:** does smoke hide its parts? Can one read which part is lost as it goes? Is the camera's zoom-out within 1,200 e a help or a jolt? (D2, `0084`)
3. **The four classes at play zoom,** alone in a pane and four in a shared view: can one tell the scout from the fighter, and see the defender's heading? (N1)
4. **The new weapons in motion:** the spreader's fan, the missile's turn and its fall in gravity, the rocket's blast, the laser's fade (0.25 s), the jump's flash and the shield pulse. Only the beam, the fan, a dart and a mine are in a still.
5. **The teams:** a red-team computer ship beside a blue one. Can one see one's teammates at a glance? (N2)
6. **The team objects:** a base for every team (N3); a flag at home in its base and over its carrier; a carrier's crystals beside it; a zone filling in its holder's colour (N4). And "först till 3" in Håll zonen, where a point is a second held: is that the intended limit?
7. **The editor:** place each W8 object, a mother ship, and a body's air, and read their panels and the keys 2 to 7. (D3, N9)
8. **The menus:** a team mode's setup with 16 ships, a team match's results, a tournament set up, played and finished, and the ranking after a match. (D4)
9. **Samlaren by two, three and four people:** do the step's texts fit their panes? (N12)
10. **The shell of air:** does it read as air, and does flying through it feel like braking? (N7)

## What I checked, and what I did not

**Looked at with my own eyes** (at 1×, and in crops of 2× to 16×):

- The seven changed images and their references: whole, and old over new in the changed regions. For `lab-screen.png`, the changed line. For the editor images, the tool bar's left and right halves and the panel's lower part.
- The twelve new images, whole, and in crops:
  - each ship of `game-classes.png`;
  - the scene, the bots, player 2 and the display of `game-battle.png`;
  - the radar and the carrier of `game-flag.png`;
  - a base, a crystal and player 2 of `game-collect.png`;
  - the radar, the ball and player 1 of `game-ball.png`;
  - the tables of `game-ranking.png` and `game-tournament.png`;
  - the ship and the display of `game-mother.png`;
  - the bow of `game-mother-combat.png`;
  - the step's line and the zone's edge of `game-mission-together.png`.
- The ten older images without a reference, on a contact sheet at reduced size.

**Compared by numbers only:**

- The 23 unchanged images against their references, byte by byte. I did not open them.
- The changed regions, by pixel count and bounding box with no tolerance.
- Text lines and objects, by their bright pixels' extent.
- Colours, as pixel values.

**Read:**

- `RenderProbe.java` (the W8 scenes and the class comment), `GameRenderTest.java`, and `FlightLabRenderTest.java` where it names `lab-screen.png`.
- `GameScene` (draw order, ships, beams, darts), `GameView` (the level layer), `TeamMarks` (head and bases), `MotherMarks` (head), `SceneBuilder` (air, mines, the predicted path), `PlayerLook.MARKS`, `Palette`, `EditorModel.TOOL_KEYS`, `ScreenLayout.Menu.linesBeside` and `GameFlow.campaignLines`.
- The shipped levels Fyrklövern, Dubbelstjärnan, Månkarusellen, Brunnarna and Vågskålen (their objects and start points); the ship files of the four classes; every shipped mission's longest text and its level's start points; the tuning file's change since `ee4ac97`; and the editor's help in both languages.
- The notes `0080` to `0087` where they speak of images, drawing and the display; W7's `bilder-grind.md` whole and the head of `bilder-runda-3.md`; and the requirements FX_R03.04, FX_R04.30, FX_R07.03.13, FX_R08.10, FX_R09.01.06, FX_R09.01.08, FX_R11.17, FX_R12.07–.09, FX_R13.10–.12, FX_R14.17, FX_R14.19 and FX_R16.15.
- The gate's `renderTest` report (its seven failures) and `check.log` (where `renderProbe` and `renderTest` ran).

**Not checked:**

- A render of my own, and whether two renders agree.
- Motion, sound and feel.
- Other platforms, other window sizes and other text sizes.
- Anything that needs a hand on the window.
- D2's order is read from code. It is seen in one place only.
- The 0.6 s respawn line and the bots' behaviour are as the images show them. I did not check them against the simulation.
