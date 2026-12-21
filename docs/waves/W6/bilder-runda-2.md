# Image review, wave W6, gate round 2: `game-waves.png` and `game-enemies.png` at commit fa526c3

Reviewer: `bildgranskare`. Date: 2026-12-02. Platform: macOS 26.2, Apple M1 (`macos-aarch64`).

Round 1 is `docs/waves/W6/bilder-grind.md`. It rejected `game-waves.png` for three Defects:

- B1: no computer ship is shown.
- B2: the players crash on arrival at Vågbrytaren.
- B3: the shared pad is drawn in player 2's colour.

This round judges two images:

- `game-waves.png`, rendered again after bc7bcb3.
- `game-enemies.png`, new in 4a98d5e.

**Setup**

- I made a `git clone --shared` of `w6` at `fa526c3` in my own scratch folder. All rendering and testing was done there.
- Nothing was built in the w6 worktree, nothing was committed, and no image was copied into the repository.
- `git status` in the clone was empty at the end.
- The only file I wrote in the worktree is this report.
- **The branch moved on while I worked.** The w6 worktree is now at `9299d37`, one commit after `fa526c3`. I read its diff:
  - In `ai/src/main` and `sim/src/main` it changes only comment lines (`Bots.java`, `SimEvent.java`, `Simulations.java`).
  - The rest is tests, a test level and documents.
  - So I expect the same two sums at `9299d37`, but **I rendered only at `fa526c3`**.

**Verdict: 0 Obstacles (*Hinder*), 0 Defects (*Brister*), 7 new Notes (*Noteringar*). Both images are approved. B1, B2 and B3 are closed in the pictures.**

| Image | Verdict | SHA-256 |
|---|---|---|
| `game-enemies.png` (new): one computer ship of each class beside the two players | **Approved** (N10–N12 are seen in it) | `dfd01d873bc365e2febbf66f4ed3837adba203a9d2fcfe17ba3cf40cd15eec38` |
| `game-waves.png` (re-shot): Waves on Vågbrytaren, 2 s into wave 1 | **Approved** (B2 and B3 are fixed in it; B1 is moved to `game-enemies.png`) | `3c19f2265648c871a3d1622e0f2d21e0bfdcdd451d01686718ce57de99f7513a` |

## How to install them

- **One commit.** Copy both images by name into `client-gdx/src/test/resources/golden/macos-aarch64/` in one commit of type `golden`.
- **Exact sums.** Each image must have exactly the sum above. An image with any other sum needs a new review.
- **The sums belong to `fa526c3`.**
  - I ran `./gradlew :client-gdx:renderProbe --rerun` twice in the clone. All 28 PNG files came out byte-identical both times.
  - Both sums are the ones the builder gave: `3c19f226…` and `dfd01d87…`.
- **Tests.** Neither image has a test yet. Add one for each in the same commit, named after what it shows, for example:
  - `eachEnemyClassIsDrawnInItsOwnOutlineBesideThePlayers`
  - `theWavesShowTheWaveLinesAndTheEnemiesOnTheRadarAndAtTheEdge`
- **Comments.** Update the comments in `RenderProbe.java` in the same commit (N15).

## The image tests

`./gradlew :client-gdx:renderTest --rerun --continue` in the clone ran 34 tests: 0 failed and 0 were skipped.

- This includes the three references installed in `fa526c3`: `editor.png`, `lab-screen.png` and `game-objects.png`. Their sums in the clone are the ones I approved in round 1.
- It also includes `game-marks.png`, `game-shared.png`, `game-split.png` and `game-race.png`. So B3's fix in `LevelMarks` changed no approved image.

`./gradlew :client-core:test --tests '*WavesGameTest*' --rerun` passed its 6 tests. One of them is the new `onTheWaveLevelThePlayersStartOnThePlanetUnhurtAndTheirSharedPadIsNoOnesColour` (see N16).

## `game-enemies.png`: approved

**The scene** (`RenderProbe.java` lines 570–584; `client-gdx/src/test/resources/probe/enemies.json`):

- A duel at 1280 × 720 after 30 frames.
- The two players at the same spawns as in `objects.json`.
- Four computer ships of team 1, behaviour `flee`.

**The camera** is the one of `game-objects.png`:

- Player 1's ring is centred on (509, 359.5) and player 2's on (770.5, 359.5).
- That gives 0.6525 px per e, with x 1200 at column 639.5.
- The pixels round both players (x 495–534 and 745–784, rows 345–372) are identical to those in the approved `game-objects.png`.

| Ship (file) | Computed | Seen (pixels I looked at in 3×–20× crops) |
|---|---|---|
| Drone (1050, 1260), radius 4 | (541.6, 189.4) | Ember ring and arrow pointing up. Outline: a notched arrowhead at x 539–544, rows 186–192 (6 × 7 px; FX_R08.10's least 6 px). An exhaust flame below it. |
| Fighter (1350, 1260), radius 6 | (737.4, 189.4) | Ember ring and arrow pointing up-right. Outline: a swept dart with a notch at x 733–741, rows 187–195. A flame at the lower left. |
| Bomber (1050, 740), radius 9 | (541.6, 528.6) | Ember ring. Arrow to the right and down, about −27°. Outline: a broad six-point shape at x 536–547, rows 523–532 (N11). |
| Minelayer (1350, 740), radius 8 | (737.4, 528.6) | Ember ring and arrow pointing right. Outline: a blunt pentagon with its flat nose at x 742, rows 527–531, and its tail point at x 732. Its own anchored mine lies just behind it (N10). |
| Player 1 (1000, 1000), heading 0° | (509, 359) | Green ring and arrow to the right; the fighter's notched arrowhead |
| Player 2 (1400, 1000), heading 180° | (770, 359) | Pale yellow ring and arrow to the left; the arrowhead with player 2's dot |

**Do the arrows agree with the AI?** Each enemy has turned in the half second to flee player 1, the only ship of another team (N12):

- The drone points up and the fighter up-right. These are their directions away from player 1.
- The bomber and the minelayer are still turning clockwise from 90° toward about −80° and −37°.

**The radar** (backing x 560–719, rows 551–710) shows:

- four ember squares at x 600–603 and 612–615, rows 658–661 and 679–682;
- player 1 in green at x 598–601, rows 668–671;
- player 2 in yellow at x 614–617, rows 668–671;
- the view frame at x 569–648, rows 648–692.

These agree with the file at 0.04 px per e. No edge arrow is drawn, since every enemy is in view.

**Against the checklist:**

- **Right way up and complete.** The drone and fighter (y 1260) are above the players and the bomber and minelayer (y 740) below, as y-up requires. There are no black or broken areas.
- **FX_R08.10.** Both players have the 10-px ring and the 9-px arrow. Every computer ship is under 12 px, so each has them too, in ember.
- **FX_R14.19.**
  - Players and enemies differ by colour: green and pale yellow against ember.
  - They also differ by shape: the four class outlines are four different shapes, and the players have the fighter's arrowhead and their marks.
  - The drone's shape is of the same family as the players' fighter (N11). Player 4's ember is still the computer's (round-1 N3).
- **FX_R14.17.** The two exhaust flames run under the drone's and the fighter's rings. Where the drone's ring crosses its flame, the pixel is a blend with the ring on top: (540, 199) = (255, 181, 103), against the flame's (255, 255, 168) one row up. Neither outline is covered by a flame.
- **FX_R14.03.** There are no fronts in this frame, so the image cannot show it.
- **Text.** Both displays are whole and readable down to "Liv 3   Mål: sista skepp kvar". A background star shows over player 2's "Kanon" (round-1 N8).

**What it guards:** the outline of each enemy class, at the size the game draws it at play zoom; the ember colour of computer ships, their rings and arrows; and enemies on the radar.

**What it does not show:**

- a turret (it is in `game-objects.png`);
- enemies firing or bombing;
- a mine going off;
- a computer ship larger than 12 px, where it has no ring.

## `game-waves.png`: approved

**The scene** is unchanged in code (`RenderProbe.java` lines 610–628): the setup with "Läge" set to Vågor, two players, 420 frames, so 2 s into wave 1. Only its comment changed: it now says that the image shows the wave display and the enemies on the radar and at the edge, and that the class outlines are in `game-enemies.png`. The image shows exactly that.

**The camera.** The planet's rim runs from x 478 to x 801 and has its top at row 350. That gives a centre of (639.5, 511.5) and 0.359 px per e.

**B2: closed in the image.**

- The new spawns (3829, 3427) and (4171, 3427) are 460 e from the centre of `kärnan`, 10 e above its surface. They point at 111.8° and 68.2°, which is outward along the normal.
- Computed on screen: (578.1, 358.3) and (700.9, 358.3).
- Seen: player 1's ring is centred on about (579, 359) and player 2's on (700.5, 359). Each rests on the rim.
- Player 1's arrow tip is at about (572, 342), which is 111.5° from the ring's centre. Player 2's is its mirror image.
- Both displays read "Skrov 100   Sköld 50" and "Fart 0". In round 1 they read "Skrov 82   Sköld 0".
- The red ring that marks a path into a body is gone. I found no red-dominant pixel in x 555–724, rows 320–379.
- The new test asserts both ships landed and at hull 100 after 4 s, and it passed.

**B3: closed in the image.**

- The pad's top line, row 345, x 604–675, is white: 66 pixels at (255, 255, 255) and anti-aliased ends at (249–252, 255, 255). In round 1 it was (255, 255, 183), player 2's FLAME.
- `LevelMarks.teamColour` (lines 358–372) now gives a team's own colour only when that team has exactly one ship, and LIGHT otherwise. The pad uses it at line 383 and the turret at line 206.
- See N13 for what white means with three players.

**B1: closed by the split.**

- No computer ship is in this pane, and the comment no longer says one is.
- The three drones of wave 1 are shown as three 4 × 4 ember squares on the radar, at x 567–570 / rows 589–592, x 573–576 / rows 628–631 and x 571–574 / rows 665–668.
- An ember arrow (255, 89, 38) at the left edge, x 10–26, rows 423–431, points at the nearest of them. `Radar.java` line 18 says one arrow points at the nearest enemy of each team.
- The class outlines are now in `game-enemies.png`.

**The displays,** read line by line on both sides:

- Spelare 1 / 2
- Skrov 100   Sköld 50
- Energi 100   Bränsle 100
- Fart 0   Kanon (energi)
- Massa 13.5   Acceleration 163
- Efterbrännare   Bomber 4
- Liv 3   Överlev vågorna
- Våg 1 av 6   Fiender kvar 3
- Våg 1 av 6 är här!   Fiender 3

Every glyph is whole. Background stars still show next to words: "100." on player 1's side and "0 ·Kanon" on player 2's (round-1 N8).

**Against round 1's image.** I compared the new image with round 1's render (`81e8eb35…`) in 80-px blocks. Everything that changed is explained:

- the hull and shield digits;
- the ships and their arrows;
- the pad's line;
- the radar marks and the edge arrow, since the drones hunt landed ships now;
- a shift of about a pixel in the planet's rim and the stars, from the slightly moved camera.

**Against the checklist:**

- **Right way up and complete:** yes. The pad is on the planet's top and the HUD is in the corners. There are no black or broken areas.
- **FX_R08.10:** both ships have their ring and an arrow along the surface normal.
- **FX_R14.19:** green and pale yellow, with player 2's dot.
- **FX_R14.17 and FX_R14.03:** there are no particles and no fronts, so the image cannot show either.
- **The radar** still hides the planet's lower part (round-1 N9).

## Findings

There are no Obstacles and no Defects. The new Notes continue round 1's numbering.

### N10 (Note): in `game-enemies.png` the minelayer's own mine is drawn against it

- **What.**
  - Within the first half second the minelayer lays an anchored mine behind it (`DuelBot.layMine`, FX_R06.04.06). The mine's centre is at about (737.5, 538.5), 15 e behind the ship.
  - Its spikes reach up to row 533, touching the minelayer's outline, which ends at row 532.5. Its foot reaches row 547.
  - Its faint trigger ring (radius about 26 px) encloses the minelayer.
- **Effect.** At 1× the pentagon, the spiked ball and the foot read as one figure. The outline itself is whole and in its computed place, which is why this is no Defect.
- **Also.** The comment at `RenderProbe.java` lines 570–571 does not mention the mine.
- **Why it matters.** It is the class a person learns least from this image. In play a minelayer will usually trail mines like this.
- **For the builder (optional).** Render the outline clear of its mine, or say in the comment that the mine is meant.

### N11 (Note): at play zoom two outlines are hard to read

These outlines are 6–11 px across.

- **The bomber** (`assets/data/ships/enemy-bomber.json`) has wingtips at (−6, ±8) and its nose at (8, 0). At its heading of about −27°, the drawn shape (x 536–547, rows 523–532) reads as a triangle with its apex up. That apex is a wingtip. The nose is a small bump at the lower right, and only the ring's arrow says where the ship points.
- **The drone** (`enemy-drone.json`) is a notched arrowhead like the players' fighter (`fighter.json`), about four fifths of its size. It differs from the players by colour, but from player 4 (also ember, round-1 N3) only by size and player 4's tail.

A person should judge both in play.

### N12 (Note): the probe level puts the enemies on player 2's team

- **What.** `enemies.json` lines 62, 75, 88 and 101 give each enemy team 1. In a duel, player 2 flies for team 1 (`GameMatch.java` line 91, `together ? 0 : slot`).
- **Effects.** The four enemies are player 2's allies. They flee only from player 1, which is why the drone and fighter point away from player 1. Their mine would not go off for player 2.
- **Why it is only a Note.** Nothing drawn depends on it today: a computer ship is ember whatever its team (`GameScene.java` lines 97–106).
- **Why it matters.** If the drawing ever shows team, this reference would show the enemies as player 2's. Team 2 would keep them apart from both players.

### N13 (Note): white, the shared pad's new colour, is also player 3's colour

- **What.**
  - `PlayerLook.java` line 15 gives player 3 LIGHT. LIGHT is also the colour of a pad open to all (W5).
  - It is now also the colour of a pad or turret of a team several ships share.
  - With three or four players in Waves, player 3 may read Vågbrytaren's pad as theirs.
- **The pad's service marks.** They are a pale yellow square (fuel, FLAME = player 2) and a green one (repair, SHIP = player 1), at x 632–636 and 642–646, rows 333–337 (`LevelMarks.java` lines 393–394). That is W5's design, and it extends round-1 N5.
- **My round-1 advice.** I suggested white for B3 in round 1 and did not see this then. With eight colours (FX_R14.19) there is no spare one.
- **Why it is only a Note.** In Waves the pad really is every player's, so "open" is the right reading.

### N14 (Note): both new images depend on the bots

- **`game-enemies.png`** freezes the first half second of four `flee` bots: their turns, their thrust flames and a mine laid.
- **`game-waves.png`** freezes 2 s of three hunting drones: their places on the radar and the edge arrow.
- **Why it matters.** A change to `DuelBot`, the bot values or mine laying will change these references, even with no change to drawing. When that happens, the change has to be told apart from a fault in drawing.
- **For comparison.** `game-race.png` already works this way. `game-objects.png` does not.

### N15 (Note): stale comments in `RenderProbe.java`

- Line 554 says `game-objects.png` is "without a reference yet", but it was installed in `fa526c3`.
- Lines 84, 87 and 570 say the same of the two images approved here, and become stale when they are installed.
- The Javadoc of `renderGame` (line 511) still lists only the W3/W4 screens (round 1 said so too).

### N16 (Note, outside image review, for `kravrevisor`): a requirement mark on the new test

`WavesGameTest.java` lines 287–288 mark `onTheWaveLevelThePlayersStartOnThePlanetUnhurtAndTheirSharedPadIsNoOnesColour` with FX_R07.09.

- FX_R07.09's text is about the check made when a level loads: a spawn inside a wall or body, or in a pull stronger than the Fighter's acceleration, must give an error.
- The test shows that the shipped level's spawns are playable. It does not show the check.

I did not judge this further.

### Round 1's Notes

| Note | Status now |
|---|---|
| N1 | Stands: the banner is the ninth line, same size and colour. |
| N2 | No longer seen in `game-waves.png`, since the ships are landed. The rule behind it, a resting unlanded ship keeps its ring, is unchanged. |
| N3 | Stands, and N11 adds to it. |
| N8 | Stands, in both images. |
| N9 | Stands, in both images. |
| N4–N7 | Concern images not reviewed here. |

## What a person must check in play

1. **Waves on Vågbrytaren, start and do nothing:**
   - Do both ships stay landed and whole until the drones come?
   - With four players, do players 3 and 4 also rest unhurt, on the underside, pointing down?
   - After losing a life, does a ship start landed again? (I did not check a respawn.)
   - Is it meant that the players start beside the pad, not on it?
2. **With three players in Waves:** does player 3 take the white pad as theirs? (N13)
3. **The four enemy classes in flight, at play zoom:**
   - Can one tell drone, fighter, bomber and minelayer apart?
   - Can one see where a bomber points? (N11)
   - Can one see a minelayer among its own mines? (N10)
   - Can one tell a drone from player 4? (N3, N11)
4. **Does one notice a new wave:** the line, and the sound I cannot hear? (N1)
5. **Motion, which a still cannot show:**
   - enemies fleeing, hunting and escorting;
   - mines being laid and going off;
   - ships and shots staying on top of flames and smoke (FX_R14.17);
   - the displays staying straight while a front passes (FX_R14.03).

## What I checked, and what I did not

**Checked (run, read or looked at):**

- **Renders.** Both renders in a clone of `fa526c3` (28 PNGs, byte-identical twice) and the two sums.
- **Tests.**
  - The 34 image tests, all passing.
  - The 6 `WavesGameTest` tests, all passing.
  - The sums of the three references installed in `fa526c3`.
- **Images.**
  - Both images at 1× and in 3× to 20× crops: every ship, the pad, both displays, both radars and the edge arrow.
  - Pixel values of the pad's line, the service marks, the radar marks, the edge arrow, and the ring over the drone's flame.
  - The new `game-waves.png` against round 1's render, in 80-px blocks.
  - The players in `game-enemies.png` against `game-objects.png`.
- **Places.** The place of every ship against `enemies.json` and `vagbrytaren.json`.
- **Code and data.**
  - The diffs of `bc7bcb3` and `4a98d5e`.
  - `GameScene` (ship drawing, outlines, colours), `PlayerLook`, `LevelMarks` (pads, turrets, service marks), `SceneBuilder` (mines), `Radar`'s arrow rule, and `DuelBot` (flee, mine laying).
  - The team of each pilot in `GameMatch`.
  - The five ship classes' outlines and radii.

**Not checked:**

- motion and sound;
- other platforms and screen sizes;
- a respawn on Vågbrytaren;
- three or four players in Waves;
- the 26 other probe images, beyond their tests passing.
