# W9 image review (bildgranskare), gate round 1

Branch `w9`, commit `f37d628d`, worktree `fysix2-w9`. Written in English at the customer's request. An earlier gate round's image reports were lost in a restart; every image below is judged afresh, and no earlier approval is relied on.

## What was done

- **Rendered:** `./gradlew :client-gdx:renderProbe --rerun` at 11:06 on 2026-12-11, on this Mac (macos-aarch64), with the screen awake. 83 PNG files were written to `client-gdx/build/render/`. The audio errors in the log ("ljudsystemet gav ingen röst") come from the hidden window having no sound device. They do not affect the pictures.
- **Compared:** each of the 50 references in `client-gdx/src/test/resources/golden/macos-aarch64/` is **byte for byte identical** to this render (`cmp`). The references are therefore what the code draws now.
- **Tested:** `./gradlew :client-gdx:renderTest --rerun` passed: 76 tests, 0 failures, 0 errors, 0 skipped.
- **Looked at:** every one of the 50 references, as a whole picture. Where a ship, ring, mark or line of text was small, I also enlarged it (crops scaled 3 to 10 times with `sips`).
- **Changed references:** for the references changed after W9's install (`45d320b8`, `0ae6078f`), I compared the old picture (from git) with the new one. I did the same for W8's `game-classes.png` and `game-mission-together.png`.
- **Measured:** pixel colours read from the PNG data with a small script: the map's bodies and player 1's mark.
- **Probes without a reference:** of the 33 probe images that have no reference, I looked at 28 (listed below). I did not open `chain-flat.png`, `chain-unlit.png`, `glow-tight.png`, `norings.png` or `lab-blast-flat.png`. They are stage variants that the render tests compare by numbers.

## The references, one line each

| Image | Verdict | Why |
|---|---|---|
| `chain.png` | approved | Right side up (the orientation square is top left). The grid bends round the front, the lights fall on it and the glow is on. Nothing black or broken. |
| `screen.png` | approved | The interface's magenta square sits over a bent world and is itself square and undistorted (FX_R14.03). |
| `world.png` | approved | The plain world: grid, ship triangle and orientation square, right side up. |
| `game-menu.png` | approved | Title, eight rows (the chosen row in yellow) and the help line are whole and read well through the glow. The menu art (planet, moon, ship with exhaust) does not touch the text. |
| `game-briefing.png` | approved | Only "Här lär du dig flyga, ett steg i taget:" shows. That is by design: the probe takes the frame 1 s into the typing (FX_R10.07), and the full text is seen in `game-campaign.png` (N6). |
| `game-campaign.png` | approved | Rows, values, the campaign's list of 13 missions, the star limits, the description and the help line are all whole and inside the picture. |
| `game-setup.png` | approved | Duel setup: rows, values, greyed rows for absent players, a description of two lines and the help line, all whole. |
| `game-setup-bomber.png` | approved | As above, with the bomber chosen: "minor 2" replaces "bomber 4". Whole. |
| `game-team-setup.png` | approved | 16 ships and two teams. The five-line description sits below the rows, whole. |
| `game-tournament-setup.png` | approved | Eight participant rows and the start row; whole. |
| `game-tournament.png` | approved | Table of five; the match line and the three choices are whole. |
| `game-tournament-end.png` | approved | Final table and the winner line; whole. |
| `game-ranking.png` | approved | Elo table; readable. The right edges of the columns are a little ragged (N4). |
| `game-pause.png` | approved | The pause panel dims player 1's pane, and player 2's pane is untouched. Text whole. |
| `game-results.png` | approved | The result panel's text, the stats table (nine columns, ends at x≈611, inside the panel), the stars and the stunt score are whole. Player 1's ship lies over its exhaust, right of the panel. |
| `game-team-results.png` | approved | The team result "Röda laget vann 3 - 2" and a table of four, whole. |
| `game-battle.png` | approved | Four ships, each in its small-ship ring with a direction arrow (FX_R08.10) and its team ring. Ships lie over the exhaust and sparks (FX_R14.17). The displays are whole. Teams differ by ring colour only (B1). |
| `game-shared.png` | approved | Shared screen; both ships with ring and arrow at the bottom; walls as closed outlines. |
| `game-split.png` | approved | Split screen. Each pane's own ship is about 14 px, and its nose and direction can be read. Player 2's mark (dot) differs from player 1's (plain) in shape as well as colour. Radars are whole. |
| `game-atmosphere.png` | approved | The planet's atmosphere is a faint filled disc. Both ships have ring and arrow, and the landing mark is red. Text whole. |
| `game-ball.png` | approved | Two bases (red, blue), the ball on its tether to a red bot, four ships with arrows. Text whole. |
| `game-flag.png` | approved | Bases, flags and team rings under the ships (player 1 red, player 2 blue, seen enlarged). The "Er flagga är tagen / står hemma" lines are whole. |
| `game-hold.png` | approved | The zone's two white rings round the planet; red bots over their exhaust. Text whole. |
| `game-collect.png` | approved | Crystals as white diamonds; the planets have pull edges. A red ship cut by the top and bottom edges is out of the picture in play too. |
| `game-classes.png` | approved | Four classes. The defender (player 1, about 13 px) gets no ring and reads nearly round (N1). The laser beam, Cleo (rose) and Dag (indigo) are distinct, and the four displays are whole. |
| `game-enemies.png` | approved | The four enemy classes, in the computer's red with their own shapes, beside the two players. |
| `game-marks.png` | approved | The level's marks: walls of different kinds, a field with an arrow, a crossed box, platforms with a flag. Each is clear. |
| `game-objects.png` | approved | Sun with rays and its heat ring; mines, crates, pads, cannon turrets and a door, each with its own shape. The radar lies over part of the door, as an interface does. |
| `game-door.png` | approved | The door's hatched leaves, the target box and the ship with ring and arrow. Mission lines whole. |
| `game-door-map.png` | approved | The map: bodies filled blue (#2F90D5, not the cyan refused in round A), the door drawn as far as it is out, and player 1's mint mark (#59F2A6). |
| `game-map.png` | approved | Map bodies #3091D6/#3092D7 (blue). The step line ends "…till v" because the step is still being typed at this frame (N6). The full line is in `game-tutorial.png`. |
| `game-tutorial.png` | approved | The step line is whole ("…skjut den med punkt.") and the target ring is yellow. The ship (about 12 px) shows its nose. |
| `game-mission-together.png` | approved | Two-player mission. The display's backdrop now gives way over player 2's ship (left pane, x≈320, y≈150), so the ship is seen. It covers the full stop after "Dimjätten" (N5). A yellow goal arrow shares player 2's colour (N7). Replaces W8's look; same scene. |
| `game-mother.png` | approved | The mother ship's hull, turrets, core and shield ring; two ships with rings and arrows; eleven display lines each, whole. |
| `game-mother-combat.png` | approved | As above in combat: player 1's shots (mint dots) and the shield down to 0. The ships stay over the sparks. |
| `game-race.png` | approved | Race: the ship with ring and arrow, the gates as white lines, the next-gate arrow and the race radar. |
| `game-tether.png` | approved | Slack tether (player 1), taut tether with cargo (player 2), engine light round player 2 over its exhaust. |
| `game-waves.png` | approved | Waves mode: a bent grid round the planet, star dust and an edge arrow to an enemy (red). Text whole. |
| `lab.png` | approved | The flight lab: the ship (green) is drawn over its exhaust under the engine light; speed line. |
| `lab-screen.png` | approved | Same with the tuning panel. The only change since `644e0d53` is "(146 till nedanför)" → "(147 till nedanför)", as intended (one new tuning value). |
| `lab-start.png` | approved | Landed: the ship with ring and arrow on the planet's rim; gravity arrow; text whole. |
| `lab-wide.png` | approved | The smallest zoom: the ship is a few pixels, but its ring and direction arrow show it and its heading (FX_R08.10, seen enlarged). |
| `editor.png` | approved | Editor of Tvillingarna: toolbar of three rows, canvas, small map, the properties panel with units and the key help. Whole. |
| `editor-atmosphere.png` | approved | The atmosphere's fields are in the panel, and the planet is selected in yellow. |
| `editor-campaign.png` | approved | The campaign panel with "Öppnas av" checkboxes. The description field shows its start, as a text field does. |
| `editor-campaign-long.png` | approved | Long file names wrap in the "Uppdrag 1" row and end in "…" in the checkbox rows. Nothing runs off the picture. |
| `editor-mission.png` | approved | The mission panel, with the zone chosen and the link line to it. Whole. |
| `editor-mother.png` | approved | Since `644e0d53`: the moon Klippan on the canvas (x≈402, y≈330), its dot on the small map and its row in the list, as intended. The list's last row is now half cut by the list's scroll area (N2). |
| `editor-team.png` | approved | The team level with bases, flags, crystals and zone. The error line is in English (N3). |
| `editor-testplay.png` | approved | Test play: mission lines on the left and the test panel on the right, ending at x≈1262, inside the picture. |

**Changes since W8.** All 50 references changed in `644e0d53` from W8's look to style B. They now have dark ground, line art with glow, Titillium Web, star dust and the grid. That is the intended change (`docs/adr/0099`, `0100`, `0103`, `0105`). The scenes themselves are the same as W8's in the pairs I compared (`game-classes`, `game-mission-together`, `editor-team`, `lab-screen`). The two later goldens change only what their commits say: the moon in `editor-mother.png`, and in `lab-screen.png` one more value counted. `game-mission-together.png` changed from W8's look to W9's, with the display's backdrop giving way over player 2's ship.

## Probe images without a reference, looked at

All of these are right side up and whole, with nothing black or broken:

- `game-light.png`: player 2 is seen inside the mine's flash (FX_R14.17).
- `flash.png`: the ship is seen on the flash's white disc.
- `game-dust.png`, `game-grid-wave.png`, `game-speedlines.png`: the bending grid, the dust and the speed lines lie behind the ships. The ships with their rings sit on top.
- `game-looks.png`: Ada's green exhaust, a personal look.
- `game-ghost.png`: a faint ghost ship.
- `game-decor.png`: decor behind and in front of the field.
- `game-joined.png`.
- `game-enemies-redGreen.png`: red-green colour choice; the enemies stay red, and mint and yellow stay apart.
- `colours-normal.png`, `colours-redGreen.png`, `colours-blueYellow.png`: five discs, clearly different from each other in each set.
- `interface-glow.png`: the disc at (200, 210) from the top, matching y = 150 from the bottom, so right side up.
- `glow-wide.png`, `lit.png`, `distorted.png`, `chain-noglow.png`.
- `editor-decor.png`, `editor-block.png`.
- `lab-blast.png`, `lab-liftoff.png`, `lab-object.png`, `lab-object-before.png`, `lab-dense.png`, `lab-start-dense.png`: the dense versions are 2560 × 1440, with text sharp and the same layout.
- `lab-failure.png`: an English message (N3).

## Findings

### B1. Red and blue teams differ by colour only, not shape (FX_R14.19). **Brist**

- **What:** in the team modes each ship gets a team ring, red for team 0 and blue for team 1 (`client-core/.../TeamMarks.java:18–25`). The two teams' marks are the same shape, a ring, and differ only in colour.
- **Where:**
  - `game-flag.png`, enlarged: player 1 at (265, 157) has a red inner ring and player 2 at (1052, 365) a blue one.
  - `game-battle.png`: player 2 at (1020, 177).
  - At normal size, the team ring lies 1–2 px inside the small-ship ring in the player's own colour. Player 2's blue ring is hard to see inside its yellow one.
- **Why it matters:** FX_R14.19 asks that players *and teams* be told apart by both colour and shape. The players' marks do differ in shape; the teams' do not. The gate report's question ("each player's mark, and the team's ring", `grindrapport.md:29`) assumes a shape for the team that the picture does not have. Asked as written, it cannot be answered yes for the teams. The colour-vision probes show red and blue staying apart, so most players will manage by colour. But the requirement says both.
- **Grade:** Brist against FX_R14.19, which is `pågår`. It does not refuse any reference, since the references show what the code draws. Either give the teams different shapes (new references, back to this review), or let the customer accept colour alone for teams and record the answer. FX_R14.19 cannot be `klar` until then.

### N1. The defender has neither a ring nor a nose that can be read (FX_R08.10). **Notering**

- **What:** the defender's hull (`assets/data/ships/defender.json`, a blunt heptagon of radius 9.5) is about 13 px across in `game-classes.png` (player 1 at 552, 431). That is just above `SceneBuilder.RING_BELOW` = 12 px, so it gets no ring and no arrow. At that size the hull reads as nearly round. In this frame only the laser beam shows its heading.
- **Why it matters:** FX_R08.10 asks that the own ship's direction be seen at the smallest zoom. The lighter classes either get the ring or have a clear nose.
- **What to check:** whether a defender at play zoom, and smaller, shows its heading without firing. That is for the person in play.

### N2. The editor's object list cuts its last row in half. **Notering**

- **What:** in `editor-mother.png`, the moon's row makes the list five rows long. The scroll area shows four and a half, so the chosen row "Härskaren (moderskepp)" (x 874–1240, y 563–582) loses the lower part of its letters "pp".
- **Why it matters:** the list scrolls, so nothing is lost, but the chosen row should be shown whole. `layout.txt` reports "nothing cut" for the properties panel. That check does not cover this list.

### N3. English machine messages in the Swedish interface (FX_R16.18). **Notering**

- **What:**
  - `editor-team.png` shows "Fel: balls: the level is not for the mode 'ball'" (from `format/.../LevelChecks.java:401`).
  - `lab-failure.png` shows "levels/flyglabb.json: the file is missing".
- **Why it matters:** these were already in W8's references, so this is not new in W9. It belongs with the gate report's wording question.

### N4. The ranking's columns are not quite straight. **Notering**

- **What:** in `game-ranking.png` the right edges of the numbers wander by up to about 3 px. For example, the "betyg" column ends at x≈161 for 1043 and 1021, at 162 for Bertil's 968 and at 164 for David's 968. It reads well.

### N5. Player 2's ship covers a full stop in the display. **Notering**

- **What:** in `game-mission-together.png`, left pane, player 2's ship at (320, 150) lies on the end of "…tätt intill Dimjätten." and hides the full stop. The ship and the words are both readable. This is the intended result of the backdrop giving way over a ship.

### N6. Two references show text that is still being typed. **Notering**

- **What:** `game-briefing.png` (1 s into the briefing) and `game-map.png` (2 s into the first step, ending "till v") show text in the middle of being typed out (FX_R10.07). That is by design and not cut text. The whole texts are in `game-campaign.png` and `game-tutorial.png`. This note is here so that no later reviewer refuses them as cut.

### N7. The mission's goal arrow is player 2's yellow. **Notering**

- **What:** in a mission the arrow at the edge to the nearest goal is `Palette.YELLOW` (`client-core/.../Radar.java:86–92`). That is the same colour as player 2, and as player 2's arrow in a duel.
- **Where:** in `game-mission-together.png`, player 1's pane holds two yellow triangles: player 2's ship at (320, 150) and the goal arrow at (620, 272). The arrow is a flat, open triangle; the ship has a nose and a dot. They differ in shape, but not by much at this size.
- **Why it matters:** in a two-player mission, a player could take the goal arrow for the partner, or the other way round. This was already the case in W8. For the person in play.

## What only a person in play can judge

I cannot see motion, so none of the following is judged here:

- The glow, the dust, the bending grid, the bent starlight, the speed lines and the particles while moving. Whether any of it flickers, smears or tires the eye.
- Whether the teams' rings and the players' marks can be told apart at play zoom while moving, under the glow (B1, and `grindrapport.md:29`).
- Whether a defender's heading is seen while turning (N1).
- Whether the typing of the briefing and the steps reads at a comfortable pace.
- Whether the goal arrow is mistaken for player 2 (N7).
- Whether the text over the world reads over bright explosions and suns as they flash.
- Whether Titillium Web is sharp on the screen it is played on.

These are the gate report's questions, and the person who signs it has to answer them.

## Verdict

All 50 references are approved: each matches today's render byte for byte, and no image is upside down, black, broken, or has text cut or outside the picture. The one Brist (B1, teams told apart by colour only) is against FX_R14.19, which is `pågår`. It refuses no reference, but must be fixed, or accepted by the customer, before FX_R14.19 can be `klar`.
