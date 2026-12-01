# Image review, wave W4 gate, round 2: `game-split.png`

Reviewer: `bildgranskare`. Date: 2026-12-01. Platform: macOS, Apple M1 (`macos-aarch64`). Under review: commit `5af7162` (the narrower arrow and the fading radar), with `c0bc4ac` on top (golden files only). Round 1 is in `bilder.md`.

**Verdict: `game-split.png` is approved. B1 is answered. B2 is answered for the case it named: your own ship under the radar. 0 Obstacles (*Hinder*), 0 Defects (*Brister*), 4 new Notes (N8–N11). I also updated N2 and N3.**

| Image | Verdict | SHA-256 approved |
|---|---|---|
| `game-split.png` | **Approved** | `062a258fc7991b4675365a3eb2d5a807b5ef52eba9ef0af968db2e3b80130cbc` |

**How to install it:** copy exactly this file in its own commit of type `golden`. A file with any other sum needs a new review. I got this sum from five renders, and all five gave the same 22 sums:

- the coordinator's render;
- mine in the repository at `c0bc4ac`;
- mine in the repository at `53fce6d`;
- a clean `git archive` export of `5af7162`;
- a clean `git archive` export of `c0bc4ac`.

The other 21 probe images did not change. The 12 that have references, `game-shared.png` (`9798abe9…`) and `lab-screen.png` (`f2385c9d…`) among them, are byte-identical to the references installed in `c0bc4ac`.

## What changed in the image

- **Against the image I rejected in round 1** (`e624ecbd…`): 134 pixels differ, all inside the two arrows (x 612–627, rows 518–531; x 652–667, rows 188–201). The radars, the HUDs, the ships and the divider are bit for bit what I approved in round 1.
- **Against the current reference** (`f29fe13f…`, from before the radar): 50,418 pixels differ:
  - 25,176 in each radar (x 240–399 and 880–1039, rows 552–709);
  - 33 in each arrow;
  - none anywhere else.
  - 2,877 of them are above the test's tolerance.
- **The image test:** at `c0bc4ac`, `renderTest` ran 30 tests and only `aSplitDuelHasAPaneForEachPlayerWithADividerAndTheirDisplays` failed, on `game-split.png` with `differingPixels=2877`. Installing the approved file is the intended fix.
- **The rest of the image**, checked against the criteria:
  - It is right way up and 1280 × 720, with alpha 255 in every pixel.
  - Both ships show their noses.
  - The HUD text is whole and readable.
  - The arrows lie inside their panes, 12 px clear of the divider, and clear of the HUD block.
  - No wave or particle is in this frame.

## B1: the arrow's shape (answered)

**The geometry is as the addendum says.** `Radar.java` lines 28–32 and 253 make the arrow 16 px long with a base 8 px wide. That gives a 28° angle at the tip and 76° at the two base corners. I computed the corners for player 1's arrow from the code and compared them with the image:

| Corner | Computed | Seen |
|---|---|---|
| Tip | (628.0, 530.8) | (627, 530) |
| Base corner | (615.9, 519.5) | (615.5, 520) |
| Base corner | (612.1, 526.5) | (612, 526) |

- Player 2's arrow is the same shape turned half a turn. Its tip is at (652, 189).
- The colours are the enemy's: `#fff299` in player 1's pane and `#59ff8c` in player 2's.

**What I saw.** I looked at both arrows at 1×, 2×, 4× and 16×. Each is a narrow wedge with one sharp end, and the sharp end is the one nearest the enemy:

- player 1's arrow reads as pointing down and to the right;
- player 2's arrow reads as pointing up and to the left.

The old shapes, enlarged side by side, read as "△" and "▽", as in round 1. The new ones do not.

**Other angles, from scratch renders.** I measured the direction from the shape's centre to its farthest pixel. In each render the farthest pixel was the sharp end, and that end was on the enemy's side:

| Render | Arrow | Tip, direction | Reads as |
|---|---|---|---|
| Probe | player 1 | (627, 530), −26° | down-right |
| Probe | player 2 | (652, 189), 154° | up-left |
| Scratch 1: the round-1 case that read "▽" | player 1 | (626, 145), 36° | up-right |
| Scratch 1 | player 2 | (653, 578), −147° | down-left |
| Scratch 3 | player 1 | (439, 11), 69° | up, slightly right |
| Scratch 3 | player 2 | (840, 708), −111° | down |
| Scratch 4 | player 2 | (1265, 660), −44° | down-right |
| Scratch 5: one long side exactly level, the worst case for this shape | player 1 | (629, 289), 14° | right |
| Scratch 5 | player 2 | (650, 430), −166° | left |

Scratch 5 is the case where my round-1 reasoning ("the eye reads a triangle by its flattest side") could still bite. With one long side level, the shape looks more like a doorstop than an arrow. But the only sharp corner is plainly at the enemy's end, and it no longer reads as pointing the other way.

**The test:** `GameViewTest.anArrowAtTheEdgePointsTowardTheNearestEnemyOutsideThePicture` now also asserts that the arrow is half as wide as it is long (line 1345). It passed.

## B2: the radar over your own ship (answered for that case)

**The scratch render.** I set Tvillingarna's first start point to (1200, 75), 15 e above the floor: the round-1 case, which I call scratch 1. I rendered it from a scratch copy of `5af7162`. In player 1's pane:

- **The ship:** its outline (x 311–328, rows 560–582) lies inside the radar's square and is drawn at `#4dcd7b`, about 80 % of its colour in open space. In round 1 it was `#133222`, 20 %.
- **The radar is faded:**
  - its map frame is `#1c2c42` (it is `#4280d4` unfaded);
  - the plate lets about 80 % of the world through;
  - the bodies and the dots are still faintly visible.
- **The nose and wings read plainly.** The radar's top line crosses the ship's tail at rows 578–579, at that dim strength.
- **Player 2's pane is not faded.** No ship is under its radar.

**In the probe image the fade does not apply.** No ship is under either radar, and the radars are bit-identical to round 1. The same holds for `game-shared.png`: its sum did not change.

**The test:** `GameViewTest.theRadarFadesWhileAShipIsUnderIt` (line 1489) checks the plate's strength over the low ship and over the other one. It passed.

What the fix leaves open is in N8–N10.

## Findings

| Finding | Severity |
|---|---|
| N8. Shots are not counted: a shot under the radar is still dimmed to 20 % | Note |
| N9. The fade looks at a ship's centre, not at the ship as drawn | Note |
| N10. The fade switches on and off at once | Note |
| N11. Commits landed during the review | Note |
| N2, updated. The arrow under the HUD, seen again | Note |
| N3, updated. Four players: half-size arrows, now seen | Note |

### N8. Shots are not counted: a shot under the radar is still dimmed to 20 % (Note)

- **What:** the fade loop (`Radar.java` lines 88–103) looks only at ships.
- **Why it matters:** the radar sits at the bottom middle of the pane, which is on the line from an enemy straight below to your own ship. Fire from below therefore crosses about half its visible path under an unfaded plate. FX_R14.17 says ships and shots must not be hidden by effects. The radar is not an effect, but the harm is the same.
- **Checked how:** derived from the code; not rendered.
- **Action:** check in the playtest. If it matters, count shots in the loop too.

### N9. The fade looks at a ship's centre, not at the ship as drawn (Note)

- **What:** the fade starts when a ship's centre is within 10 reference pixels of the radar's square (`Radar.java` lines 90–100). At the zoom in these images, a ship reaches about 11 px from its centre, so at most a pixel of it can lie under the unfaded plate.
- **Where it can matter:** the player's own zoom goes up to 8× (`GameView.java` lines 228–232). There, an enemy ship whose centre is just outside the zone can have its nose under the full plate.
- **Checked how:** derived from the code; not rendered.
- **Action:** none needed now. Scale the margin with the drawn ship if the playtest shows it.

### N10. The fade switches on and off at once (Note)

- **What:** the radar goes between full and quarter strength from one frame to the next, with no transition in between.
- **Where it can matter:** a ship moving along the edge of the zone, or bobbing on a landing pad under it, may make the radar flicker.
- **Checked how:** I cannot see motion. This needs a person in play.

### N11. Commits landed during the review (Note)

`5ad2bf2`, `159cfda`, `077a4f6` and `53fce6d` came after `c0bc4ac` while I worked. Between them they change:

- tests and documents;
- in production code, only Javadoc in `FormatVersion.java` and `ReplayHeader.java`.

I rendered again in the repository at `53fce6d`, on a clean tree, and all 22 sums were unchanged. The approved sum therefore holds at `5af7162`, `c0bc4ac` and `53fce6d`.

### N2, updated. The arrow under the HUD, seen again (Note)

- **Full pane height (scratch 4):** the enemy is up and to the left, at about 135°. The yellow arrow (x 15–30, rows 57–70) lies under "Energi" and "Fart", and the text is drawn over it. This is unchanged from round 1.
- **Half pane height (scratch 6):** the whole window was 1280 × 360. At the probe's own start points, player 2's arrow touches the "S" of "Spelare 2". The HUD text keeps its size, so it covers a larger share of a smaller pane.

### N3, updated. Four players: half-size arrows, now seen (Note)

- **What:** scratch 6 gives each pane 640 × 360, the size of a quarter in a 2 × 2 split.
  - The radar is 79 px.
  - The arrow is 8 px long with a base of 4 px. Its tip is visible only at 16× enlargement; at 1× the arrow is an 8 × 6 px speck.
- **Why it matters:** with four players, the arrows may not be readable at all.
- **Action:** if the playtest confirms that, give the arrow a smallest size.

**Not re-examined in this round:** round-1 B3 (no reference image with eight waves) and N1 and N4–N7. They are as `bilder.md` left them.

## What I checked

**Run:**

- `./gradlew :client-gdx:renderProbe --rerun`, six times, all with exit code 0:
  - in the repository at `c0bc4ac`. Someone else's Javadoc-only edits to `format` and `session` were in the working tree; the sums were the same as from clean trees;
  - in the repository at `53fce6d`, clean tree;
  - in `git archive` exports of `5af7162` and of `c0bc4ac`;
  - in a copy of the `5af7162` export with `RenderProbe.java` changed to draw the split at 1280 × 360 (scratch 6).
- `./gradlew :client-gdx:renderTest --rerun --continue`, in the exports:
  - at `c0bc4ac`: 30 tests, 1 failed, `game-split.png` with 2,877;
  - at `5af7162`, before the `golden` commit: 3 failed, as expected.
- `./gradlew :client-core:test --tests '*GameViewTest*' --rerun` at `c0bc4ac`: 38 tests, 0 failures.
- Five scratch renders from copies of the `5af7162` export, with Tvillingarna's first two start points moved:
  - scratch 1: (1200, 75) and (8100, 5000);
  - scratch 2: (1500, 1500) and (8000, 3100). The game chose a shared pane, so there were no arrows;
  - scratch 3: (3000, 800) and (4500, 5200);
  - scratch 4: (8400, 600) and (3097, 5880);
  - scratch 5: (300, 1200) and (8700, 3100).

**Measured** with my own Java programs, outside the repository:

- the differences against round 1 and against the reference, by region;
- the arrow corners, pixel by pixel, against the corners computed from `Radar.java`;
- the arrows' tips and directions;
- the ship's and the radar's colours, faded and not faded.

**Looked at:**

- the new `game-split.png` at full size;
- both arrows at 1×, 2×, 4× and 16×, old and new side by side;
- the faded radar over the ship at 4×;
- all six scratch renders, with their arrows at 16×.

**Read:**

- the diff of `5af7162` for `Radar.java`, `GameViewTest.java` and the addendum to ADR 0055;
- all of `Radar.java`;
- `GameView.java` lines 205–250;
- `RenderProbe.java` lines 412–437;
- the diff `c0bc4ac..53fce6d` for production code and assets.

**Not done:**

- I did not run `./gradlew run` or `check`.
- I changed no file in the repository except this report, copied no image into the golden folder, and made no commits.
- No other platform has references.

## What a person must see in play

1. **The arrows while turning and moving.** Can a player tell their direction at a glance, also when one long side is level (the scratch 5 angle)?
2. **The radar's fade.**
   - Does it help when landing or flying low over a floor?
   - Does it flicker when a ship moves along the edge of the zone (N10)?
   - Does fire coming from below stay visible under the radar (N8)?
3. **Four players.** Are the 8 px arrows and the 79 px radar usable (N3)?
4. **The points from round 1** ("What a person must see in play" in `bilder.md`). They still apply.
