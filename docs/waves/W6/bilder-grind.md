# Image review, wave W6, gate: four images at commit 9a6a186

Reviewer: `bildgranskare`. Date: 2026-12-02. Platform: macOS 26.2, Apple M1 (`macos-aarch64`, renderer "Apple M1").

**Setup**

- Commit `9a6a186` on branch `w6`, checked out in a `git clone --shared` in my own scratch folder.
- I rendered and tested there only. Nothing was built in the repository's working tree, nothing was committed, and no image was copied into the repository.
- `git status` in the clone was empty at the start and at the end.
- I added one throwaway test file to the clone to trace the Waves start (B2), ran it, and deleted it before the second render.

**Verdict: 0 Obstacles (*Hinder*), 3 Defects (*Brister*), 9 Notes (*Noteringar*). Three of the four images are approved: `editor.png`, `lab-screen.png` and `game-objects.png`. `game-waves.png` is rejected as a reference (B1, B2).**

| Image | Verdict | SHA-256 |
|---|---|---|
| `editor.png` (changed): the editor with W6's tools | **Approved** | `74dea72814ebe1ff63c925d9017ed5fa84ad788271b8f7cc4db189838db126c3` |
| `lab-screen.png` (changed): "(71 till nedanför)" | **Approved** | `11be9e49d13371d453b27b87996ba1840040de28f360b2e33e3dbb2cd3a1114e` |
| `game-objects.png` (new): W6's objects | **Approved** as a reference (N4 and N5 are seen in it) | `698f0657551bfee4c3c787a5ca44118126e65415e1b8da4579336866ce3a2ff5` |
| `game-waves.png` (new): Waves on Vågbrytaren | **Rejected** as a reference (B1, B2; B3 is seen in it) | not approved; for identification only: `81e8eb3592ad5884d8ca337e2f855b2a7653a2a2d6efea294c221d906f206ac5` |

**How to install them**

- Copy the three approved images by name in one commit of type `golden`. Each must have exactly the sum above. An image with any other sum needs a new review.
- The sums belong to `9a6a186`. I ran `./gradlew :client-gdx:renderProbe --rerun` twice. All 27 PNG files came out byte-identical both times.
- **Do not copy `game-waves.png`.**
- `game-objects.png` has no test yet; add one in the same commit, named after what it shows (for example `aStarTurretsPickupsContainersAndMinesAreDrawnByWhatTheyAre`).
- The class Javadoc of `RenderProbe` (lines 54–80) lists neither `game-objects.png` nor the other `game-*` images except `game-waves.png`. The Javadoc of `renderGame` (line 503) still lists only the W3/W4 screens.
- B3's fix, if it applies only to teams shared by several players, does not change the three approved images:
  - In `game-objects.png` the team-0 turret's team has one player.
  - `game-marks.png` is a duel.
- B2's fix is in the level, and it changes only `game-waves.png`.

**The image tests.** `./gradlew :client-gdx:renderTest --rerun --continue` in the clone ran 33 tests, and 2 failed. Both were expected:

- `FlightLabRenderTest.theLabScreenWithMeasurementsAndPanelMatchesItsReference`: `lab-screen.png`, `differingPixels=147`, `maxChannelDifference=229`.
- `GameRenderTest.theEditorShowsTheLevelItsGravityFieldAndTheChosenMoonsProperties`: `editor.png`, `differingPixels=48372`, `maxChannelDifference=255`.
- My own count above the test's tolerance of 8 levels gives the same numbers: 147 and 48,372. With no tolerance I count 151 and 54,181.
- The other 31 passed. That includes `RenderChainTest.interfaceIsDrawnLastAndIsNotDistorted` and the comparisons of `game-marks.png`, `game-race.png`, `game-split.png` and `game-shared.png`.
- No test reads `game-objects.png` or `game-waves.png`.

## `lab-screen.png`: approved

**What changed.** 151 pixels differ, all in one box: rows 592–603, columns 33–48. That is the two digits of the panel's last line, which goes from "(60 till nedanför)" to "(71 till nedanför)". Every other pixel is the W5 reference's.

**It agrees with the code and data:**

- `TuningV5ToV6` adds 11 values (`mine.radius` … `waves.bannerSeconds`), and 60 + 11 = 71.
- The panel lists every value of the set (`TuningPanel`, constructor). It shows 24 values on screen, from `ship.radius` to `camera.baseView`. 24 + 71 = 95, which is the number of values in the shipped `assets/data/tuning.json`.

**Why approved:** the change is the intended one, the digits are whole and readable, and nothing else moved.

## `editor.png`: approved

**What changed** (counted with no tolerance, by row band):

| Rows | Columns | What |
|---|---|---|
| 52–72 | 211–1181 | The tool bar. After "Väg" (new) come Planet … Port as before, then the new tools Kanontorn, Plock, Behållare, Mina, Fiende and Grupp, then Provkropp and Provspela här. |
| 469–478 | 1262–1268 | The side panel's scrollbar thumb is 10 px shorter (rows 73–468, was 73–478), because the panel is one row longer. |
| 504–522 | 874–1017 | **A new property row, "Stjärna"**, with an empty check box. |
| 526–653 | 874–1256 | "Föremål", "Sök" and the object list, 21 px lower. Now 4 rows and part of a fifth show, where 5 and part of a sixth did. |
| 679–713 | 7–1235 | The help text, with the seven new keys: Y väg, K kanontorn, L plock, C behållare, I mina, H fiende, U grupp. |

**Unchanged:** the canvas (rows 73–503 outside the panel), the overview map, the title, the command bar and the status line.

**Two corrections to the expected causes:**

- **The help text was already two lines in W5** (W5's ended "Home hela / banan"). What changed is its content, and where it wraps (N6).
- **The "Stjärna" row was not among the expected causes.** It is W6's star flag on bodies (FX_R07.03.02). It is right for the chosen moon: `lillmånen` has `star: null` in `assets/levels/tvillingarna.json`, and the box is empty.

**Does the tool bar still read?** Yes. I looked at both bars and the help at 2×:

- Every label is whole, with "å", "ä" and "ö" drawn: "Behållare", "Löst föremål", "Väg", "Vägg".
- The second row ends at x 1181, inside the window. It ends 2 px above the panel's file box, which starts at row 74, and does not overlap it.
- The help's two lines end at x 1225 and x 1211 and at row 712, inside the picture.

**Does the panel still read?** Yes. Every property row of W5 is there with the same values, plus "Stjärna". The longest unit, "grader", ends at x 1256, and the panel's scrollbar starts at x 1258.

**Why approved:** the changes are W6's tools and its star field. The text is whole and readable, and nothing outside the bars, the panel and the help moved. N6 and N7 are seen in this image, and neither is a reason to hold it back.

## `game-objects.png`: approved as a reference

**The scene** is the probe level `client-gdx/src/test/resources/probe/objects.json`, as a duel at 1280 × 720, after 30 frames. Both ships share one pane.

**The camera,** derived from the wall `golv`:

- x 600 is at column 248 and x 1800 at column 1031.
- y 600 is at row 620 and y 560 at row 646.
- That gives 0.6525 px per e, with x 1200 at column 639.5.

| Object (file) | Computed | Seen |
|---|---|---|
| Player 1, (1000, 1000), heading 0° | (509.0, 358.9) | green ring centred on (509, 359), arrow to the right, "Spelare 1" in green |
| Player 2, (1400, 1000), heading 180° | (770.0, 358.9) | pale yellow ring centred on (770.5, 359), arrow to the left |
| Star `sol`, (1200, 1350), radius 40; heat reach 120, range 200 | (639.5, 130.6); radii 26, 78 and 130 px | filled pale-yellow disc with 12 rays; a faint red ring of radius 78 and a faint sand ring of radius 130 |
| Turret `egen`, (800, 610), team 0, field of view 120° | (378.5, 613.4) | green ring and barrel, with two faint green edges of its view: it is player 1's team |
| Turret `allas`, (1600, 610), team −1, 360° | (900.5, 613.4) | red ring and barrel aimed up-left, with no view edges; two red shots at (861, 531) and (888, 590) on its line to player 2 |
| Pickup `allt`, (1200, 800): fuel, energy, rounds, size 1.5 | (639.5, 489.4) | white diamond x 631–648, rows 481–498, with a yellow dot, a white ring, a red tick and a grey square (N4) |
| Pickup `lätt`, (1500, 1300): mass 0.5 | (835.3, 163.2) | white diamond centred on (835, 164) with a small grey up-arrow |
| Containers `fat` (1700, 1100) and `fat2` (1740, 1140), radius 10 | (965.8, 293.7) and (991.9, 267.6) | yellow crosses in boxes centred on (965.5, 294.5) and (991.5, 268) |
| Mine `fri`, free, (650, 1150), trigger 40 | (280.6, 261.1); ring of 26 px | red spiked ball centred on (281, 261.5), faint ring of 26 px |
| Mine `ankrad`, anchored, (700, 900) | (313.3, 424.2) | red spiked ball at x 313.5, with a foot below it down to row 433 and a faint ring |

Every object is within a pixel of its computed place.

**Against the checklist:**

- **Right way up and complete.** The star is at the top and the wall at the bottom, as the file has them (y up). There are no black or broken areas.
- **FX_R08.10.** Each ship is under 12 px at this zoom. Each has the 10-px ring and a 9-px arrow the way its nose points.
- **FX_R14.19.**
  - The players differ by colour: green against pale yellow.
  - The turret of player 1's team takes player 1's green, and the turret that aims at all ships is red.
  - Containers, the star and the mines share colours with players (N5), but their shapes differ.
- **FX_R14.17 and FX_R14.03.** There are no particles and no fronts in this frame, so the image cannot show either.
- **Text.** Both displays are whole and readable. Background stars show through the text in places (N8).

**What it guards:** where and how each of W6's level objects is drawn; the colour of a team turret; and the free mine against the anchored one.

**What it does not show:** anything moving or exploding, a destroyed turret, or a pickup being taken.

## `game-waves.png`: rejected as a reference

**The scene** (`RenderProbe.java` lines 586–603):

- The setup with "Läge" set to Vågor, which opens Vågbrytaren with two players.
- 420 frames after Enter, which is 7 s. The first wave's pause is 5 s, so this is 2 s into wave 1.

**What I see:**

- **One shared pane.** The planet `kärnan` is a sand disc centred on about (640, 512) with a radius of about 159 px, so 0.354 px per e.
- **The pad `verkstaden`** sits on the planet's top. It is a blue box at x 604–676, rows 346–352. Its top line, at row 345, is pale yellow (255, 255, 183), and above it are a yellow fuel mark and a green repair mark.
- **The two ships** rest on the surface on either side of the pad, at about (579, 360) and (700, 360). Each has:
  - the FX_R08.10 ring in its player's colour;
  - an arrow pointing straight up;
  - a red ring of radius 5 px round the ship (B2, N2).
- **No computer ship is in view.** The three drones of wave 1 appear only as three red squares on the radar (x 572–577, rows 593–671) and as one red edge pointer at the left edge (x 10–26, rows 450–458). The pointer's colour is (255, 89, 38), the computer's (EMBER).
- **The radar** (x 560–720) shows the planet, the pad, the two players in green and yellow at (636, 621) and (642, 621), the three drones and the view frame. Its square backing shows as a dark band at rows 552–570 above the 4:3 map frame, where it lies over the planet (N9).
- **Both displays read, line by line:**
  - Spelare 1 / 2
  - Skrov 82   Sköld 0
  - Energi 100   Bränsle 100
  - Fart 0   Kanon (energi)
  - Massa 13.5   Acceleration 163
  - Efterbrännare   Bomber 4
  - Liv 3   Överlev vågorna
  - Våg 1 av 6   Fiender kvar 3
  - Våg 1 av 6 är här!   Fiender 3

  Every glyph is whole. Background stars show between words (N8).

**The two wave lines, as the builder asked.**

- Both lines are there in both displays, and both are intended:
  - `GameView.java` lines 727–739 add the wave line ("hud.wave"), and, while `waves.bannerSeconds` (3 in `assets/data/tuning.json` line 98) runs after a wave begins, the line "hud.waveBegan".
  - `WavesGameTest` asserts both strings.
- They agree with each other and with the level: wave 1 is the group `drönare`, three drones; six waves; and three red squares on the radar.
- They say the same thing twice. The "banner" is the ninth line of each display, in the same size and colour as the others, so it does not stand out as an announcement (N1).

**"Skrov 82" after seven seconds.** The ships were not standing still: they fell and crashed. See B2.

**Why rejected:**

- It does not show what it is for (B1).
- It freezes a crash on arrival, which I take to be a fault (B2). It will change when B2 is fixed.
- B3 is visible in it.
- Everything it does show is drawn correctly and is readable. Re-shoot it after B2 and B3, at a moment when computer ships of more than one class are in view.

## Findings

### B1 (Defect): `game-waves.png` shows no computer ship, and no image shows one

- **What.** `RenderProbe.java` lines 586–587 say the image shows "the computer ships in their class outlines".
  - None is in view. The three drones are about 3,000 e away, beyond the pane's edge.
  - They show only as radar squares and one edge pointer.
  - No other probe image draws a computer ship. The outlines by class (`GameScene.java` lines 97–104, FX_R12.06) are not in any image.
- **Where.** `game-waves.png`, the whole pane; the radar at x 572–577, rows 593–671; the pointer at x 10–26, rows 450–458.
- **Why it matters.** As a reference this image would guard the HUD and the radar, but nothing of how an enemy looks or is told from a player (FX_R12.06, FX_R14.19).
- **What would close it.** Either of these:
  - Render later, when the drones are near.
  - Better, a probe level of its own, as `objects.json` is for the objects, with a drone, a fighter, a bomber and a minelayer near the players.

### B2 (Defect): on Vågbrytaren the players crash on arrival

- **What.** With no input, both ships fall from their spawn points onto `kärnan` and crash.
  - **Seen in the image:** both displays read "Skrov 82   Sköld 0". The ships rest on the surface off the pad, each with the red "runs into a body" ring of the predicted path.
  - **Traced (my throwaway test in the clone, frames of 1/60 s from the start of the match):**
    - Speed climbs to 215 e/s.
    - At t = 4.00 s both go from "Skrov 100 Sköld 50" to "Skrov 82 Sköld 0".
    - Speed is 0 from t ≈ 5.6 s.
- **Cause, from the level** (`assets/levels/vagbrytaren.json`):
  - The spawns at (3700, 3750) and (4300, 3750) are about 358 e above the surface of a body of radius 450 with surface gravity 120 at (4000, 3000).
  - The spawns point up at 90°.
  - The first wave comes at 5 s.
- **Why the ships are not landed** (computed from the image and the tuning, not read from the simulation):
  - They lie at about 112° and 68° round the planet, but point at 90°. That is 22° off the surface normal, more than `landing.maxTilt` 20.
  - This is consistent with the ring: `GameView.java` line 556 predicts a path only for a ship that is not landed, and `SceneBuilder.java` lines 406–415 draw the red ring where a path runs into a body.
  - The ships also lie outside the pad's ±100 e.
- **Why it matters.**
  - A player who has not yet touched the controls loses the whole shield and 18 hull before the first enemy arrives.
  - The level's own description says the pad "tankar och lagar den som landar", but the ships start in the air and come to rest beside it, unlanded.
- **Assumed, not verified:** that a respawn falls the same way. The fall takes 4 s, and `respawn.invulnerable` is 2 s.
- **Severity.** Defect, as a fault of the level. If the customer says the fall is meant, it becomes a Note, but the probe image should still not freeze it. This is for `flyglabb-domare` and the customer to judge.

### B3 (Defect): the shared team's pad is drawn in player 2's colour

- **What.** In Waves all players fly for one team (`GameMatch.java` lines 78–79). `LevelMarks.addPad` (lines 371–374) colours a pad's top with the colour of the last slot on its team, so Vågbrytaren's team-0 pad gets player 2's pale yellow.
- **Where.** `game-waves.png`, row 345, x 604–676: (255, 255, 183). That is yellow, not player 1's green and not the white of a pad open to all. Player 2's text peaks at (243, 231, 146).
- **The same rule for turrets.** `addTurret` (lines 205–209) colours a team turret the same way. Vågbrytaren has no turret, so this is not seen.
- **Why it matters.**
  - The pad belongs to both players, but player 1 reads it as player 2's pad.
  - The colour of a player is their identity (FX_R14.19), and a pad's colour tells whose it is (FX_R07.08).
  - With four players, it would be player 4's red, the computer's colour.
- **What would close it.** A team with more than one player needs a mark that does not name one of them, for example white or a team colour of its own.

### N1 (Note): the wave's announcement does not stand out

The line "Våg 1 av 6 är här!   Fiender 3" repeats the line above it, and it is the ninth line of a corner display in the same size and colour (`game-waves.png`, rows 157–172 on both sides). This is the code's intent (`GameView.java` lines 735–739). A person should judge in play whether a new wave is noticed. I cannot hear the "wave" sound.

### N2 (Note): a resting ship that is not landed carries a red "you will hit" ring

- In `game-waves.png` the red ring of radius 5 px sits tight round both ships, between the ship and the player's ring.
- Next to player 2's pale yellow, the red ring is close in hue to the ship.
- In the lab, a landed ship shows no path and no ring (`lab-start.png`; `LabSession.java` line 396, "A landed ship is going nowhere").
- The game follows the same rule, but a ship resting tilted more than 20° is not landed, so it keeps the ring.
- In this scene B2's fix would remove it. A person should judge whether the ring confuses on a ship at rest.

### N3 (Note, read in code, not seen): player 4 and the computer's ships share a colour

`GameScene.java` lines 160–164 and `PlayerLook.java` lines 14–15 give player 4 and every computer ship EMBER. In Waves with four players, player 4's ship and the enemies are told apart by outline only. FX_R14.19 (status `pågår`) asks for both colour and shape. No image has four players in Waves. A person should look.

### N4 (Note): a pickup's marks are small and crowded

- In `game-objects.png`, `allt` (diamond x 631–648, rows 481–498) holds four marks:
  - The white energy ring runs into the glow of the yellow fuel dot, so it does not read as a ring.
  - The grey size square (x 640–648, rows 486–493) crosses the diamond's right edges.
- `lätt` shows only a grey arrow about 5 px tall.
- FX_R07.03.11 is `pågår`. A person should judge at play zoom whether one can tell what a pickup gives.

### N5 (Note): objects in players' colours

In `game-objects.png`:

- The containers and the star are FLAME, player 2's colour.
- The mines, the turret that aims at all ships and its shots are EMBER, player 4's and the computer's colour.

The shapes differ: a crate with a cross, a filled disc with rays, a ball with spikes and a foot. A person should judge whether they are ever taken for ships.

### N6 (Note): the editor's help wraps between a key and its action

In `editor.png` the first help line ends with "T", and "provspela här" starts the second line (rows 680–712). W5's wrap split "hela / banan".

### N7 (Note): the editor's tool bar is one row, now 1,175 px wide

- The tool bar is a single row (`EditorScreen.java` lines 102–106), from x 6 to x 1181. It fits at 1280. It cannot wrap in a narrower window, which I did not see.
- "Väg" (path) stands next to "Zon" and two buttons after "Vägg" (wall). The two words differ by one letter.

A person should open the editor in a smaller window, and judge the two words.

### N8 (Note, unchanged since W5): background stars show through the displays' text

Examples:

- In `game-waves.png`: "Skrov 82 .Sköld 0" (player 1) and "Fart 0 ·Kanon" (player 2).
- In `game-objects.png`: player 2's "Kanon".
- In `lab-screen.png`: "0:200" in the panel, which is unchanged from the reference.

Readable, but a dot can look like punctuation.

### N9 (Note): the radar covers the world under it

- In `game-waves.png` the radar hides the lower part of the planet (rows 552–690). Its square backing darkens a band above the map frame (rows 552–570).
- In `game-objects.png` it hides 160 px of the wall.

This is the placement approved in earlier waves.

## What a person must check in play

1. **Waves on Vågbrytaren, start and do nothing.** Does the ship fall and crash at about 4 s? Does it again after losing a life? Is that meant? (B2)
2. **Does one notice a wave coming in:** the line, the sound? (N1; I cannot hear.)
3. **The four enemy classes in flight.** Can one tell drone, fighter, bomber and minelayer apart, and from the players, also with four players? (B1, N3)
4. **The pad on Vågbrytaren.** Does player 1 take it as theirs? (B3)
5. **At play zoom:** can one tell what a pickup gives, a container from player 2's ship, and a free mine from an anchored one? Does the free mine fall? (N4, N5)
6. **Motion and effects, which I cannot judge from a still:**
   - turrets turning and firing;
   - mines arming and going off;
   - containers bursting;
   - the star's heat;
   - ships and shots staying on top of smoke and sparks (FX_R14.17);
   - the displays staying straight while a front passes (FX_R14.03).
7. **The editor:** the new tools at work, the editor in a window narrower than about 1,190 px, and "Väg" against "Vägg". (N7)

## What I checked, and what I did not

**Checked (run, read or looked at):**

- Both renders and their sums.
- The image tests and their two expected failures, with my own pixel counts at the test's tolerance.
- Every changed band of `editor.png` and `lab-screen.png` against its reference.
- All four images at 1× and in 2× to 12× crops.
- The place of every object in `game-objects.png` against `objects.json`.
- The colours of the pad, pointer, radar marks, containers, mines and shots, as pixel values.
- The HUD and banner code in `GameView`.
- The pad, turret and pickup code in `LevelMarks`.
- The path and explosive code in `SceneBuilder` and `GameScene`.
- The tuning migration `TuningV5ToV6`.
- The levels `vagbrytaren.json` and `tvillingarna.json`.
- The Waves start, traced over 7 s of frames.

**Not checked:**

- Motion, sound, other platforms, and screens of other sizes.
- A respawn on Vågbrytaren.
- Four players in Waves.
- The 23 other probe images, beyond their tests passing.
