# Image review, wave W6, gate round 3: `game-waves.png` at commit f09a0e5

Reviewer: `bildgranskare`. Date: 2026-12-03. Platform: macOS 26.2, Apple M1 (`macos-aarch64`).

Round 2 is `docs/waves/W6/bilder-runda-2.md`. It approved:

- `game-waves.png`, sha-256 `3c19f226…7513a`, rendered at `fa526c3`;
- `game-enemies.png`, sha-256 `dfd01d87…5eec38`, also rendered at `fa526c3`.

Since then the gate's fixes (`git log 9299d37..f09a0e5`) changed the bots, the Waves, mines and the push aside when a ship comes back. `game-enemies.png` was installed in `f09a0e5`. `game-waves.png` renders differently now, so it comes back for this round.

**Setup**

- I made a `git clone --shared` of `w6` at `f09a0e5` in my own scratch folder (`bild-w6r3`). All rendering and testing was done there.
- Nothing was built in the w6 worktree, nothing was committed, and no image was copied into the repository.
- `git status` was empty at the end, both in the clone and in the w6 worktree. The w6 worktree is still at `f09a0e5`.
- The only file I wrote in the worktree is this report.

**Verdict: 0 Obstacles (*Hinder*), 0 Defects (*Brister*), 2 new Notes (*Noteringar*). `game-waves.png` is approved. The installed `game-enemies.png` has the sum approved in round 2.**

| Image | Verdict | SHA-256 |
|---|---|---|
| `game-waves.png` (re-rendered): Waves on Vågbrytaren, 2 s into wave 1 | **Approved.** It shows what the probe's comment says. B1–B3 are still closed. The one change is the intended effect of `4fd88e3`. | `b86ce6d4e06a8c0e63cfec651aa5b8b91d2e45c1609b50aed4ebf94bd4fe47f3` |
| `game-enemies.png` (installed in `f09a0e5`) | **The sum is confirmed.** The installed file and the render at `f09a0e5` both have the sum approved in round 2. | `dfd01d873bc365e2febbf66f4ed3837adba203a9d2fcfe17ba3cf40cd15eec38` |

## Renders and tests

**Renders.**

- I ran `caffeinate -d -i ./gradlew :client-gdx:renderProbe --rerun` twice at `f09a0e5`. Both times the log shows the task `:client-gdx:renderProbe` running.
- All 28 PNG files came out byte-identical both times.
- `game-waves.png` = `b86ce6d4…f3`, the sum the builder gave.
- `game-enemies.png` = `dfd01d87…eec38`.

**The installed `game-enemies.png`.**

- `client-gdx/src/test/resources/golden/macos-aarch64/game-enemies.png` has `shasum -a 256` = `dfd01d873bc365e2febbf66f4ed3837adba203a9d2fcfe17ba3cf40cd15eec38`.
- The blob in commit `f09a0e5` (`git show f09a0e5:…/game-enemies.png`) has the same sum.
- It is the sum I approved in round 2.

**Image tests.**

- `./gradlew :client-gdx:renderTest --rerun --continue` ran 35 tests: 0 failed and 0 were skipped.
- That is the 34 earlier tests and the new `GameRenderTest.eachEnemyClassIsDrawnInItsOwnOutlineInTheEmbersColourBesideThePlayers`, which compares against the installed `game-enemies.png`.
- `./gradlew :client-core:test --tests '*WavesGameTest*' --rerun` passed its 6 tests.

## What changed from the approved image, and why

**The difference, pixel by pixel.** I compared the new render with round 2's file (`bild-r2/…/game-waves.png`, `3c19f226…`).

- Exactly 32 pixels differ, all inside x 567–575, rows 589–594, on the radar.
- One ember radar mark (255, 89, 38), a 4 × 4 square, has moved:
  - round 2: x 567–570, rows 589–592;
  - now: x 572–575, rows 591–594.
- Every other pixel of the image is identical: both ships, the pad, the planet, the stars, both displays, the other two radar marks and the edge arrow.

**Which commit made it.** I rendered in the clone at two commits of the merged branch:

| Commit | `game-waves.png` | `game-enemies.png` |
|---|---|---|
| `c0e47ea` (every gate fix up to the bot landing on a planet's pad) | `3c19f226…` (round 2's) | `dfd01d87…` |
| `4fd88e3` ("beyond any pull, a ship above a landed target comes in range") | `b86ce6d4…` (this round's) | `dfd01d87…` |

So the following leave this frame unchanged:

- the mine fixes (`925825e`, `08c478a`);
- the push into room (`cf24d12`, `b435315`);
- the way out of a wall (`7977413`);
- the dry player in the Waves (`2260ac6`);
- the bot landing on a planet's pad (`c0e47ea`).

That fits the scene:

- wave 1 has no minelayer;
- nothing comes back and nothing is pushed aside in the first 7 s;
- Vågbrytaren has no walls;
- both players have full tanks.

The whole change comes from `4fd88e3`.

**Which ship moved.** The radar maps the 8000 × 6000 field at 0.02 px per e, with x 0 at column 560 and y 0 at row 690 (`Radar.map`). Checked against player 1's mark: (3829, 3427) gives (636.6, 621.5), and the mark is centred on (637, 622).

The three marks read as follows, to about ±25 e:

| Drone, entry point | Round 2 (mark centre → world) | Now |
|---|---|---|
| `drönare-3`, (400, 5000) | (569, 591) → about (450, 4950): about 70 e from its entry point | (574, 593) → about (700, 4850): about 335 e in |
| `drönare-2`, (400, 3000) | (575, 630) → about (750, 3000) | unchanged |
| `drönare-1`, (400, 1000) | (573, 667) → about (650, 1150) | unchanged |

**Why, from the code.**

- `DuelBot.attack` (`ai/…/DuelBot.java` lines 878–901): above a landed target, a ship inside a 45° cone over it used to hold still and only aim, at any distance.
- `4fd88e3` adds `outOfReach`: where the pull at the ship is zero, it holds only within muzzle speed × shot life (1800 e for the drone's cannon). Farther off, it steers to the point over the target.
- At its entry point, `drönare-3` is 4118 e from the planet's centre, beyond `kärnan`'s range of 3000, so it feels no pull.
- **My computation:** toward player 1 at (3829, 3427), its nearest target, it is 2734 e "high" and 2600 e "aside", inside the cone. So it held.
  - The level review gives 43.5° off start 1's outward direction (`banor.md` line 358).
  - `drönare-1` and `drönare-2` lie below the cone, so they were already steering in round 2.
- That is the level review's B2 (`docs/waves/W6/banor.md` lines 348–363), and round 2's image froze it (N18).
- Now all three drones have come in from the left edge by roughly 250–350 e in their 2 s. That is the intended difference.

**The edge arrow is unchanged, and still right.** By the radar, `drönare-2` is still the nearest enemy to both players (about 3,100 e from player 1, against about 3,440 e for the moved `drönare-3`). The 40 ember pixels at x 10–26, rows 423–431 are identical to round 2's.

## Does it still show what the probe's comment says?

The comment, at `RenderProbe.java` lines 613–615, says: "The mode Waves on Vågbrytaren, two players together, two seconds after the first wave came in: the wave display, the computer ships on the radar and pointed out at the edge. Their class outlines are game-enemies.png's."

- **Vågbrytaren:** `kärnan` (rim x 478–801, top at row 350) with the pad `verkstaden` on its top.
- **Two players together:** player 1 green and player 2 pale yellow, both on team 0. Both displays read "Överlev vågorna".
- **Two seconds into wave 1:** 420 frames is 7 s, and wave 1's pause is 5 s (`vagbrytaren.json`). Both displays read:
  - "Våg 1 av 6   Fiender kvar 3";
  - "Våg 1 av 6 är här!   Fiender 3".
- **The computer ships on the radar:** three ember 4 × 4 marks, at x 572–575 / rows 591–594, x 573–576 / rows 628–631 and x 571–574 / rows 665–668. The image has 48 ember pixels on the radar, three times 16.
- **Pointed out at the edge:** the ember arrow at the left edge. Ember appears nowhere else in the image: 88 ember pixels in all, 40 in the arrow and 48 on the radar.
- **Class outlines elsewhere:** no computer ship is in the pane. Their outlines are in `game-enemies.png`, now installed with a test.

## B1–B3 in the new image

The whole region round the players and the pad is byte-identical with round 2's approved image. So every measurement of round 2 holds unchanged. I re-measured these in the new image:

- **B1 (no computer ship shown): still closed by the split.** The radar marks and the edge arrow are described above. The outlines are in `game-enemies.png`, whose installed sum is the approved one.
- **B2 (players crash on arrival): still closed.**
  - Both rings rest on the rim, at about (579, 359) and (700.5, 359), each with its arrow along the outward normal.
  - Both displays read "Skrov 100   Sköld 50" and "Fart 0".
  - There is no ember (red) pixel in x 555–724, rows 320–379. So there is no ring warning of a path into a body.
- **B3 (shared pad in player 2's colour): still closed.**
  - The pad's top line at row 345, x 604–675, is white: 66 pixels at (255, 255, 255) and 6 anti-aliased end pixels at (249–252, 255, 255).

## Against the checklist

- **Right way up and complete:** yes. The pad is on the planet's top and the HUD is in the upper corners. There are no black or broken areas.
- **FX_R08.10:** both ships have their ring and an arrow.
- **FX_R14.19:** the players are green and pale yellow, and player 2 has a dot. Enemies are ember on the radar and at the edge.
- **FX_R14.17 and FX_R14.03:** there are no particles and no fronts in this frame, so the image cannot show either.
- **Text:** all 18 lines on both sides are whole and inside the picture. They are the same as round 2's. Background stars still show next to words (round-1 N8): "100." on player 1's side, and "0 ·Kanon" and a star under "Fiender 3" on player 2's.

## Findings

There are no Obstacles and no Defects. The new Notes continue round 2's numbering.

### N17 (Note): the image test's allowance cannot tell this image from round 2's

- **What.**
  - `GameRenderTest.java` line 20 allows a share of 0.00005 of the pixels to differ, which is 46 of 921,600. `RenderChainTest.java` line 29 sets the channel tolerance to 8.
  - The whole change from round 2 is 32 pixels.
  - I ran the project's own `ImageDiff.compare` with those values on the two renders: 32 pixels differ, a share of 3.47 × 10⁻⁵, and `matches` is **true**.
- **Effect.**
  - A test of `game-waves.png` will pass whichever of the two images is installed.
  - It will also pass if the drones hang at the edge again: one radar mark moving anywhere is 32 pixels.
  - Even a mark that disappears is only 16 pixels.
- **Why it matters.**
  - N14 said this reference depends on the bots. In fact a bot change that moves the radar marks will not even show in its test.
  - Today the hanging drone is guarded by `ComputerShipsTest.aDroneFarAboveALandedShipComesWithinReachOfItsGun` (`4fd88e3`), not by this image.
  - Installing the exact sum still matters, since the next review compares against the installed file.
- **For the builder (optional).** Either say in the test's comment that the radar marks are under the allowance, or give this image a smaller allowance. The render was byte-stable here twice. I did not check how stable it is on other drivers.

### N18 (Note): round 2's approved image showed the level review's B2, and I did not see it

- **What.** In round 2 I listed the three radar marks and checked that they were ember and on the radar. I did not compare them with the drones' entry points.
  - Had I done so, the top mark was within about 70 e of `drönare-3`'s entry point after 2 s, while the other two drones had come 250–350 e in.
  - That is the hanging drone of the level review's B2, found the same day by measurement (`banor.md` line 37).
- **Why it matters.** A still can show a ship that does not move, if its place is compared with where it started. The reference I approved froze a defect.
- **What I did this round.** I compared every radar mark with its entry point (table above).

### Round 2's Notes

| Note | Status now |
|---|---|
| N10–N12 (`game-enemies.png`) | Stand: the installed image is byte-identical with the approved one. |
| N13 (white pad and player 3) | Stands: the pad's line is unchanged. |
| N14 (both images depend on the bots) | Stands, and is now seen. A bot fix changed `game-waves.png` (see N17 on what the test can see). |
| N15 (stale comments in `RenderProbe.java`) | Mostly done in `f09a0e5`. Lines 81–84, 511–514 and 557 are updated. Lines 86–87 still say `game-waves.png` has "no reference image yet", which is true until it is installed. Update them in the `golden` commit. |
| N16 (`@Krav` on the Waves start test) | Done in `31938e3`: the test now carries only FX_R09.01.04. |

## How to install it

- **One commit** of type `golden`. Copy `game-waves.png` into `client-gdx/src/test/resources/golden/macos-aarch64/`.
- **Exact sum.** The file must have sha-256 `b86ce6d4e06a8c0e63cfec651aa5b8b91d2e45c1609b50aed4ebf94bd4fe47f3`. Any other sum needs a new review, even one that the test's allowance would accept (N17).
- **A test, in the same commit.** For example, `theWavesShowTheWaveLinesAndTheEnemiesOnTheRadarAndAtTheEdge`.
- **The comment** at `RenderProbe.java` lines 86–87, in the same commit (N15).

## What a person must check in play

1. **Waves on Vågbrytaren, two players sitting on their starts:**
   - Do all three drones of wave 1 come in, with none left at the left edge?
   - How long does the first one take to reach them?
   - With three or four players, the same for the drones above starts 3 and 4: `drönare-1` lies in start 3's cone (`banor.md` line 358).
2. **The open points of round 2,** items 1–5 of its last list: four players, a respawn on the planet, player 3 and the white pad, the enemy outlines in flight, a new wave noticed, and motion. They are not changed by this round.

I cannot judge motion or sound from a still. Whether the drones' approach looks purposeful, and how fast it feels, is for the playtest.

## What I checked, and what I did not

**Checked (run, read or looked at):**

- **Renders.**
  - Two renders at `f09a0e5`: 28 PNGs, byte-identical both times.
  - One render each at `c0e47ea` and `4fd88e3`, and the two images' sums at each.
- **Tests.**
  - The 35 image tests, all passing.
  - The 6 `WavesGameTest` tests, all passing.
  - The project's `ImageDiff` on old against new `game-waves.png`, with `GameRenderTest`'s allowance.
- **Images.**
  - The new `game-waves.png` at 1× and in 4×–10× crops: the radar, the ships and pad, the edge arrow and both displays.
  - Its pixel-by-pixel difference from round 2's image.
  - The pixel values of the moved mark, all three ember marks, the edge arrow and the pad's line.
  - A count of ember pixels over the whole image, and of red pixels round the ships.
- **The installed `game-enemies.png`:** its sum, both on disk and in `f09a0e5`.
- **Code and data.**
  - The diffs of `9299d37..f09a0e5` in `ai`, `sim` and `client-gdx`.
  - `DuelBot.attack`.
  - `Radar` (the map, its marks, the arrow and the nearest enemy).
  - `ImageDiff`, and the allowances in `GameRenderTest` and `RenderChainTest`.
  - `vagbrytaren.json`, `enemy-drone.json` and the test added in `4fd88e3`.
  - The level review's B2 in `banor.md`.

**Not checked:**

- motion and sound;
- other platforms and drivers, including how stable this render is there;
- the commits between `c0e47ea` and `4fd88e3` one by one: there are none, since `4fd88e3` follows `c0e47ea` directly;
- the 26 other probe images, beyond their tests passing.

**Computed, not seen:** which player each drone targets, and its height and offset relative to that player's cone. I worked these out from the code and the level's coordinates, not from the running bot.
