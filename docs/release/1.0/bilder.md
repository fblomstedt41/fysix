# Release 1.0 image review (bildgranskare): the own ship's ring, ship-sized radar marks, the legend, eight fronts

`main` at `1ef6050e`, "docs(release): the play session, and docs caught up with stream B". This review judges the 27 references that change between the last `golden` commit (`edfc7568`) and the release, and one new reference, `distorted-eight.png`. The changes come from:

- stream B: the radar rings the own ship (`536ed305`, FX_R08.14) and the map's legend names orbits, doors and other ships (`b2ad23fc`, FX_R16.08);
- stream C: the radar's ship marks grow with ship size (`266ad2f9`, `Radar.SHIP` = 4, `Radar.LARGEST` = 2, FX_R03.03, `docs/adr/0135`);
- stream F: the wrap seam (`babad3a2`) and the eight fronts (`aad37845`, FX_R14.03, FX_R14.04).

The reports are `docs/release/1.0/stream-b.md`, `stream-f.md` and `omrevision.md`.

Written in English, as rounds 4 to 8 are.

## What was done

- **The render judged** is the integrator's. `main` at `1ef6050e` was rendered twice in a clean worktree, and the two runs were byte-identical. The integrator gathered it in `scratchpad/bild-rel/`:
  - `old/` holds 27 files;
  - `new/` holds the same 27 plus `distorted-eight.png`;
  - `sha256.txt` holds the checksums.
- **Checked the files themselves:**
  - `shasum -a 256` of `new/` matches `sha256.txt` in all 28 lines.
  - All 27 files in `old/` are byte for byte the references in `client-gdx/src/test/resources/golden/macos-aarch64/` on `main`.
  - None of the 27 is the same in `old/` and `new/`.
- **Rendered myself, to trace a change the list does not explain (`game-flag`, N38):** `./gradlew :client-gdx:renderProbe --rerun-tasks` in a clean worktree of my own (`git status` empty, removed afterwards), at three commits. Each run exited 0 and ran 29 tasks.
  - **`bfc6a2b6`**, the merge of stream B. This is `1ef6050e` without stream A.
    - 27 of the 28 files are byte for byte the integrator's `new/`: `distorted-eight.png` and every changed reference but `game-flag.png`.
    - The 29 unchanged references are byte for byte this render, `game-menu.png` among them.
    - This render's `game-flag.png` differs from the old reference only in the radar, x 540–731, y 546–689.
  - **`6f3dd851`**, stream A's first commit (a crushed ship destroyed): `game-flag.png` is byte for byte the old reference.
  - **`78974aaa`**, stream A's `damage.wallThreshold` 80 → 60:
    - `game-flag.png` differs from the integrator's new one only in the radar, x 540–730, y 558–676. That is stream B's ring, which this branch does not have.
    - `game-battle.png` is byte for byte the old reference.
- **Measured where each image changes** with a small Java program that reads both PNGs. It gives the changed pixels, their bounding box and the regions they cluster in. The results are in the table below.
- **Looked:**
  - at each old and new image, or its changed region, side by side;
  - enlarged 2× to 10×:
    - every radar;
    - the own-ship marks in both panes of `game-mission-together` and `game-split`;
    - the four-ship clusters of `game-classes` and `game-enemies`;
    - both map legends;
    - `game-flag`'s base and radar;
  - at `distorted-eight.png` beside the `world.png` reference, and at a map of where they differ, with the eight fronts' radii drawn over it.
- **Measured in `distorted-eight.png`:**
  - the changed pixels against `world.png`, by nearest front;
  - the largest change at a given distance from every front's radius.
- **Read:**
  - `Radar.java`: `SHIP`, `LARGEST`, `OWN_RING_GAP` at `:49–59`; the ship marks and rings at `:379–413`;
  - `RenderProbe.java`:
    - `renderImages` at `:313–322`;
    - `EIGHT_RINGS` and `eightRings` at `:568–596`;
    - the team probes at `:1775–1785`;
    - the door probe at `:2320–2442`;
  - `RenderChainTest.java:240–340`;
  - stream A's report;
  - the commits between `edfc7568` and `1ef6050e`, and their changed files;
  - FX_R03.03, FX_R08.14, FX_R14.03, FX_R14.04 and FX_R16.08 in `docs/krav/krav.yaml`.

## Where each image changed

| Image | Changed pixels | Region |
|---|---|---|
| `editor-testplay` | 4,178 | the radar, x 554–653, y 580–680 |
| `game-atmosphere` | 5,920 | the radar, x 587–716, y 568–671 |
| `game-ball` | 2,102, at most 61 per channel | the faded radar, x 561–718, y 631–685 |
| `game-battle` | 8,745 | the radar, x 541–732, y 557–704 |
| `game-classes` | 5,907 | the radar, x 566–669, y 603–709 |
| `game-collect` | 8,829 | the radar, x 551–719, y 547–715 |
| `game-door-map` | 12,327 | the legend, x 463–816, y 648–719 |
| `game-door` | 4,325 | the radar, x 554–664, y 575–680 |
| `game-enemies` | 6,084 | the radar, x 566–685, y 599–709 |
| `game-flag` | 730,710 | **the whole picture** (N38) |
| `game-hold` | 8,849 | the radar, x 545–734, y 571–688 |
| `game-map` | 2,795 | the legend's wall mark, x 595–684, y 656–719 |
| `game-marks` | 5,681 | the radar, x 566–685, y 599–705 |
| `game-mission-together` | 5,773 | the two radars, x 235–339 and x 880–968 |
| `game-mother-combat` | 6,415 | the radar, x 591–716, y 578–671 |
| `game-mother` | 6,107 | the radar, x 598–708, y 580–680 |
| `game-objects` | 5,716 | the radar, x 567–684, y 605–711 |
| `game-race` | 3,766 | the radar, x 546–652, y 552–652 |
| `game-shared` | 8,325 | the radar, x 543–732, y 610–719 |
| `game-shield-parts` | 6,154 | the radar, x 558–665, y 598–709 |
| `game-shield` | 5,907 | the radar, x 566–669, y 603–709 |
| `game-split` | 8,840 | the two radars, x 225–339 and x 940–1052 |
| `game-tether` | 5,040 | the radar, x 572–668, y 607–709 |
| `game-tutorial` | 4,040 | the radar, x 537–629, y 582–676 |
| `game-waves` | 5,630 | the radar, x 584–693, y 573–668 |
| `game-wormhole` | 5,988 | the radar, x 600–709, y 578–688 |
| `game-worn` | 5,919 | the radar, x 582–700, y 582–680 |

- In every image but `game-flag`, `game-map` and `game-door-map`, the change lies inside the radar's round screen and nowhere else. The panels, strips, goal boxes, texts and world are untouched.
- In the two maps, only the legend changes.

## The 28 renders, one line each

| Image | Verdict | What differs, and why | SHA-256 of the render |
|---|---|---|---|
| `distorted-eight.png` | approved (new) | The world through the distortion with eight fronts, two rows of four, no glow. Every front bends the grid round its own centre. All eight are whole and inside the picture, and none touches another. See "The new reference". | `2f4171a15fd1a8137ffc72d485998cbb973f28d152e9b3fa2a96cb147d371b6b` |
| `editor-testplay.png` | approved | The test pilot's mark is ringed in green on the radar. The yellow goal mark beside it is not a ship and has no ring. | `4d1191f515a0879abcb0a49eafab0b034b516a1ec7bcbd56a40306c0c8da3392` |
| `game-atmosphere.png` | approved | A shared duel: both people's marks are ringed, each in its own colour. | `1a38892c69d70c865fc433adcb9cf6007e80e47f4541a20f71c3eb644e3c1e98` |
| `game-ball.png` | approved | The two people's rings are drawn faded with the radar, which the ball lies under (round 8's N29). The red bots have no ring. | `e37152ccf5958f311dfc18633888b4c031f86e3a5484c6fc6fbb90d9e7cbc844` |
| `game-battle.png` | approved | Green and yellow are ringed. The red bots are not. | `57fe1dd26a465563e5a06f72917f2dde1458c14a52b2a895809d01b97a187168` |
| `game-classes.png` | approved | The marks now follow the class. The scout (yellow) stays the smallest, at 4 px; the bomber, fighter and defender are larger. Players 1 and 2 are ringed, and the bots in seats 3 and 4 are not. The two rings overlap each other and the bots' marks (N39). | `90b9e3b8a8c2b18fc05483b73d938938f2704fe1f8f46973620eb945cf95e815` |
| `game-collect.png` | approved | Green and yellow are ringed, at opposite corners of the level. The bots, crystals and bases are as before. | `16383256fdf1178ead2acc48d98cf296c90dad05467eb3274861ee7f741003f2` |
| `game-door-map.png` | approved | The legend reads "Kropp, Dörr, Mål, Du". "Vägg" is gone and "Dörr" is new, drawn as the map draws the two doors: a short upright line. The probe level has no other wall. The map itself is unchanged. | `1665908df871fdf351f4534120bd0cdaa74e50b502c1a603fdc387eafa07288c` |
| `game-door.png` | approved | The own mark is ringed in green. | `435309d2fb8b5ec68faab6d87093ecff8716a4277e988e8074367a96cf828cb0` |
| `game-enemies.png` | approved | Both people are ringed, and the four enemies' marks are larger than the players'. The marks of the cluster now touch, and the rings cross the enemies' marks (N39). | `c1204d0dbc2d166cdcd9623168e387c01d7d329d5cd5b9281df55b730e876f0e` |
| `game-flag.png` | approved | The radar's rings, as in the other team modes. **Also the whole match differs: not from the list, but from stream A's `damage.wallThreshold` 80 → 60, shown by my renders (N38).** Player 2 now stands at "FART 0" with hull 100 and shield 50, above its base and not on it, with no tether line. The camera frames a little closer. Every seat's ship is in the picture and clear of the interface. Player 1 at (107, 215) is about 20 px under its strip, against about 25 px in round 8. | `2e12c8614c7b2ca82f632ff9a07e9c65888b42a52c4cbeb3ac85febd51be373f` |
| `game-hold.png` | approved | Green and yellow are ringed. The two bots in the zone are not. | `9ad420264798c3b798abfcfff51e389f7a541f41a4fb8c4b8a28cf61c3ce2239` |
| `game-map.png` | approved | The legend's wall mark is now a small wall outline, as the map draws the tutorial's platform, in place of a diagonal stroke. The kinds are the same: "Kropp, Vägg, Mål, Du". The tutorial has no orbit, door or other ship, so none is listed. | `4fe66f2c3136ac2d4d678ffde4a20eaf1c61aa0e45062ffc4ed12db0c182d851` |
| `game-marks.png` | approved | Both people are ringed. The rings overlap (N39). | `f51ea806ca012baf94cc7531f7d73976cbe99bbd2a05c8a6edd13e84817fec0b` |
| `game-mission-together.png` | approved | Split panes. Player 1's radar rings only the green mark, and player 2's faded radar rings only the yellow one. In each, the other player's mark stands beside the ring, unringed. | `a1c911abe191b197657e5843a9acbf53331dc425755f71c95285c9a61159c68f` |
| `game-mother-combat.png` | approved | Both people are ringed. The mother ship's red disc is unchanged. | `4bd79ebe018331537986df5b1c485b435fe4bfce76675ca44073fe7653ac619b` |
| `game-mother.png` | approved | As above. | `a2fd1aaeed5bdd6b759a3b4c46fbd8fb6a5949859ab039fd1a2966bddde63c84` |
| `game-objects.png` | approved | Both people are ringed. The rings overlap each other (N39). The stone and turret marks are unchanged. | `26d94557c8508ecd6684d96b7cfb74b9b6ada1f62d84627f2395e91080fe867f` |
| `game-race.png` | approved | The one person's mark is ringed. The white mark beside it, which is not a ship, is not. | `01a795c84c86d17cacb3c0f6869f027a7759e3a5bdb7117faf4c467d8db8f087` |
| `game-shared.png` | approved | Both people are ringed, at the level's two lower corners. | `232bcf24f401997dec04a2fe4aecd5610eb670f8c075982079a4d41efa663689` |
| `game-shield-parts.png` | approved | As `game-classes`: the marks are sized by class, two rings, no ring on the bots (N39). | `6679410ff8944536eaa7c5e6a2f4d4d971b25b5538787a104d91331ac5d95e99` |
| `game-shield.png` | approved | As `game-classes`. | `dcd0059e6effc2eabb132874095954de633c21ec76134903e844f4c98c697ca7` |
| `game-split.png` | approved | Each pane's radar rings its own ship: green on the left, yellow on the right. | `a61e5d9d7a0cffb46aca4efd6e7c03bef065b92ecce558070cc5994af7ee7239` |
| `game-tether.png` | approved | Both people are ringed. The two rings overlap almost wholly (N39). | `2b33d70c6cf82a11cf5c590ea30927a85e8c18a9aa29335ce403a9e52787fdb0` |
| `game-tutorial.png` | approved | The own mark is ringed. The yellow target mark is not a ship. | `cf92e5764ff2b9f8f9068c459023dafb6ab501f76e1beddb5693889000a1c2e8` |
| `game-waves.png` | approved | Both people are ringed, on the planet's mark. The waves' red enemies are not ringed (N39). | `7d3a2467b3b568c565c797fd4688f9dc3fe6e0985680e3c6919b02dd26a40378` |
| `game-wormhole.png` | approved | Both people are ringed. | `163b3d6f5d51ffce1812cd1389b9bf967f9b7d6d27ff9ec0f4fa757128dfe08f` |
| `game-worn.png` | approved | Both people are ringed, on either side of the worn block. | `c64441225e26b4d39a7a7ba45a0965ca3ae0c4846350c224e6262d991f116318` |

All 28 are approved. They are the integrator's files with the SHA-256 values above, and they can be installed in a `golden` commit. `distorted-eight.png` goes to `client-gdx/src/test/resources/golden/macos-aarch64/` as a new file.

## Checked in all 28

- **Whole, right way up, no black or broken areas:** yes.
- **The own ship's ring (FX_R08.14):**
  - It is a thin circle in the player's colour, about 7 px out from the centre of a 4 px mark. That matches `OWN_RING_GAP` = 3 outside `SHIP` = 4.
  - **A shared pane** rings every person's ship: the duels, the team modes, the missions of one pane.
  - **A split pane** rings only its own: `game-split`, and `game-mission-together`, where the other player's mark stands unringed beside the ring.
  - **No ring** on:
    - a bot (the team modes, `game-classes`, `game-shield`, `game-shield-parts`);
    - an enemy (`game-enemies`, `game-waves`);
    - the mother ship (`game-mother`, `game-mother-combat`);
    - a goal, gate or base mark.
  - **Under a faded radar** (`game-ball`, player 2's pane in `game-mission-together`) the ring fades with it.
  - The ring is told by its shape as well as its colour (FX_R14.19).
- **The marks by ship size (FX_R03.03):**
  - The 4 px mark is the smallest ship's in each picture.
  - Where all ships are of one class (the duels), the marks are 4 px as before.
  - In `game-classes`, `game-shield` and `game-shield-parts` the marks differ by class, the scout the smallest.
  - In `game-enemies` the enemies' marks are larger than the players'.
  - No mark is larger than twice the smallest.
- **The legend (FX_R16.08):**
  - It names only the kinds the level has, each drawn as the map draws it.
  - `game-map`: body, wall, goal, you. `game-door-map`: body, door, goal, you.
  - The text is whole and in the picture, in one row under the map.
- **The wrap seam (stream F):** it is in none of the 28. No probe scene uses a wrapping level, as `stream-f.md` says (N41).
- **Nothing else moved:** outside the radar and the legend no pixel changed in 26 of the 28 images. The exception is `game-flag` (N38).
- **Text:** no text changed except the legends' words, and those are whole and readable at 4×.
- **Ships in play (FX_R08.10):** every seat's own ship is in the picture and clear of the panels, strips and box in all match images, `game-flag`'s new frame included.

## The new reference: `distorted-eight.png`

- **What it is:**
  - the fixed probe scene (`ProbeScene`: the grid, a green square, a green triangle), 640 × 360;
  - drawn through `WorldStage` and `DistortionStage` only;
  - with `RenderProbe.EIGHT_RINGS`: eight fronts of radius 50, width 18 and strength 10, centred in the eighths of the picture (x 80, 240, 400, 560; y 90 and 270 from the bottom);
  - no glow, as the task says.
- **Eight fronts, each whole:**
  - Against `world.png` (the reference, unchanged), 25,423 pixels change.
  - By nearest front they are 3,043, 3,259, 3,209, 3,035, 3,383, 3,252, 3,202 and 3,040: an even share for each.
  - On the difference map each front bends the grid's lines into the same lens shape round its own centre. The square (in front 1's band) and the triangle (between fronts 2, 3, 6 and 7) are bent where a band crosses them.
- **None broken:**
  - A front reaches at most 78 px from its centre (radius + width + strength). The centres are 160 px apart across and 180 px down, so no two bands meet.
  - The nearest edge is 80 px from the outer columns' centres and 90 px from the rows'. So no band is cut by the picture's edge.
  - Every front's lens is whole on the map.
- **The bend's reach:**
  - Beyond 28 px from every radius, changes fall off fast. Between 28 and 40 px the largest is 160 per channel, at the triangle's edge (372, 165). From 40 px out it is at most 26, and beyond 60 px nothing changes.
  - So the bend fades a few pixels past width + strength, and does not spread through the picture.
- **The world bends, the interface does not (FX_R14.03):**
  - Everything in this picture is world, and all of it bends: the grid, the square and the triangle.
  - This picture has **no interface layer**, so it does not show the interface staying straight under eight fronts. That is shown for one front in `chain.png`, and it is not judged here (N40).
- **Look:** right way up, whole, no black or broken area. The grid's lines stay continuous through every band, and there is no tear or seam between neighbouring fronts.

## Findings

### N38. `game-flag` changes as a whole, from stream A's wall damage, and no report says so. **Notering**

- **What:**
  - In `game-flag` the match itself is different, not only the radar:
    - player 2 went from hull 9, shield 14, "FART 82", on its base towing a line, to hull 100, shield 50, "FART 0", above its base with no line;
    - the red bot near it has moved;
    - the shared camera frames a little closer.
  - **Kontrollerat** by rendering at three commits (see "What was done"):
    - at stream A's first commit `6f3dd851` the flag picture is the old reference byte for byte;
    - at `78974aaa`, `damage.wallThreshold` 80 → 60 in `assets/data/tuning.json`, it is the new picture except stream B's ring;
    - without stream A (`bfc6a2b6`) it is the old picture plus the ring.
  - In between are only:
    - `30be24f8`, which changes `GameMatch`'s end-of-match count, and the flag match does not end;
    - two commits that add tests.
  - So the lower wall-damage threshold changes this match's course.
  - **Antaget, not traced:** player 2's new state (full hull, no speed, beside its base) looks like a ship destroyed and back at its start point. I did not step the match to see where it hit a wall.
  - The other team modes keep their course: `game-battle` at `78974aaa` is the old reference byte for byte, and in `new/` only the radars of `game-battle`, `game-ball`, `game-collect` and `game-hold` changed.
  - `docs/release/1.0/stream-a.md`, item 2, names `MatchDeterminismTest` as re-recorded, but no render image. The integrator's list did not name it either.
- **Why it matters:**
  - The picture is right and I approve it. Its difference is the intended effect of an intended tuning change, the same rule in play.
  - But a reference changed for a reason no report gave. The next time a tuning value changes, the team-mode probes should be expected to move.
- **Suggested:** a line in stream A's report or the release notes that `game-flag.png` changes with `damage.wallThreshold`.

### N39. In a crowded radar the rings overlap each other and other marks. **Notering (for the customer)**

- **What:**
  - Where the people's ships are close, the two rings, about 14 px across, overlap, and they cross other ships' marks. Seen in:
    - `game-tether` (almost one over the other);
    - `game-classes`, `game-shield` and `game-shield-parts` (four ships in a 10 px cluster);
    - `game-enemies` (two rings over four enemy marks that now touch, since they grew);
    - `game-objects`, `game-marks` and `game-waves`;
    - `game-flag` (player 2's ring over a red bot's mark and its base).
  - The rings are hollow and 1 px wide, and every mark stays visible inside them, enlarged 10×.
- **Why it matters:** which ring belongs to which mark is clear by colour when the ships are apart. In a cluster it rests on colour more than on place. Whether that reads at a glance in play is for a person.

### N40. `distorted-eight.png` shows the world bending, not the interface staying straight. **Notering**

- **What:**
  - The probe draws it with `WorldStage` and `DistortionStage` only (`RenderProbe.java:319–322`). No interface is drawn.
  - FX_R14.03's second sentence, "Gränssnittet ska inte förvrängas", is shown by `chain.png` with one front.
  - `game-eight-rings.png` and `game-no-rings.png` (eight fronts in a real pane) are compared only with each other and have no reference (`stream-f.md:137`).
- **Why it matters:** no reference image shows the interface over eight fronts at once. The image test of FX_R14.04 is about the world, as its name says.

### N41. Some of this release's changes are in no picture. **Notering**

- **What:** none of the 56 references shows:
  - **the wrap seam** (`SceneBuilder.addSeam`). No probe scene uses a wrapping level. Brunnen is a race level, and the race probe uses Runt planeten (`stream-f.md:111`);
  - **the legend's "orbit" and "other ship" kinds.** The tutorial and the door probe have neither. `RadarAndMapLookTest` covers them;
  - **a door in a shipped level's legend.** No shipped level has a door (`stream-b.md:26`). The door is seen only on the probe's level;
  - **a mother ship's crew marked on the radar.** In `game-crew` (unchanged) players 1 and 3 fly aboard Västra. Their ships are not on the radar, and nothing there marks which of the two red mother ships is theirs. `Radar` rings a player's own ship's slot, and the ship aboard is not drawn. Whether FX_R08.14's "det egna skeppet märkt" should cover a crew's mother ship is for the customer.
- **Why it matters:** each should be seen once in play: the seam on Brunnen, the legend on a level with orbits and two ships, and the radar aboard a mother ship.

## Earlier rounds' open notes

- Round 8's **N29** stands:
  - In `game-ball` the ball and its carrier still lie under the faded radar. The new rings fade with it.
  - In `game-collect` the arrow on the box's corner is unchanged.
- Round 8's **N30, N31, N33, N35 and N36** are not touched by this change and stand.
- Round 5's **B2** holds: in `game-door-map` and `game-map` nothing above the legend changed.

## What only a person can judge

- **The ring in play:** whether your own ship is found at once on the radar, the ring in a cluster included (N39). Question 3.2 of `docs/release/1.0/spelpass.md`.
- **The marks by size:** whether a bomber's larger mark reads as a larger ship.
- **The legend:** whether it helps (spelpass 3.2).
- **The wrap seam** on Brunnen: whether it reads as an edge that goes round (N41).
- **A mother ship's crew:** whether they miss a ring on the radar (N41).

## Verdict

- **Approved:** all 28 renders, with the SHA-256 values above: 27 changed references and the new `distorted-eight.png`. They can be installed in a `golden` commit.
- **Rejected:** none.
- **Explained by the list:** the radar's rings and ship-sized marks in 25 images, the legend in 2, and the new reference.
- **Not explained by the list:** `game-flag`'s whole match. It is shown to come from stream A's `damage.wallThreshold` (N38).
- **New notes:** N38 to N41, all Notering.
- **No Hinder and no Brist.**


## Release candidate: lab-screen.png


`main` at `0216bdc0`, clean worktree run by the integrator. One reference changes: `lab-screen.png`.

- old: `/private/tmp/claude-501/s/847755036103/scratchpad/bild-lab/old-lab-screen.png`
- new: `/private/tmp/claude-501/s/847755036103/scratchpad/bild-lab/new-lab-screen.png`
- SHA-256 of new (checked with `shasum -a 256`): `8acea81572e2200f60f74dd747e0d887bbc1028371e2d0acefa5e5b90d506e8d`

## Verdict

| Image | Verdict | Reason |
|---|---|---|
| lab-screen.png | Approved | The only visible change is "(147 till nedanför)" → "(153 till nedanför)", the intended one. |

## Checked

- **Looked at both images** (Read). Upright, whole, no black or broken areas. The ship, its green outline and velocity arrow, the exhaust, the stars, the HUD lines, the 24 panel rows and the bottom help line are the same in both. Text is whole, inside the picture and readable. I did not measure pixels myself; "nothing else differs" is by eye, and the integrator's diff (127 pixels, x 37–52, y 592–603) is taken as given and fits what I saw.
- **Where the number comes from:** `sv.json:340` `lab.below` = "({0} till nedanför)". `LabHud.panel` (`LabHud.java:109`) fills it with `panel.size() - last`, where `last = first + PANEL_ROWS` and `PANEL_ROWS` = 24. `LabTuning.java:43` builds the `TuningPanel` from the tuning values.
- **The arithmetic:** `assets/data/tuning.json` has 177 values now, and 171 before `80b8172b`, the first of the two stream G commits. 171 − 24 = 147 (old picture), 177 − 24 = 153 (new picture). I counted the 24 rows shown in the picture; there are 24.
- **The six added names**, from the diffs of `80b8172b` and `037d7dba`: `camera.sharedMargin`, `camera.zoomKeySeconds`, `camera.classicFactor`, `shake.fadeViews` (`80b8172b`), `camera.ownMargin`, `camera.wallViewPerFree` (`037d7dba`). 153 − 147 = 6 matches.

## Findings

- **Notering:** the values shown in the visible window (`ship.radius` … `camera.baseView`) are unchanged, so the picture does not show any of the six new rows. That is expected, since they sit at the end of the list below the window.
- Nothing here can be judged in motion; no moving behaviour is claimed. Whether the six camera values feel right is for a human in play, not this image.
- The reference may be replaced only in its own commit of type `golden`, after this approval.

## The name Fysix: game-menu.png

2026-12-22, at `f1a9c60c` (`docs/adr/0138`: the game is named Fysix). Reviewer: `bildgranskare`. In a clean worktree, `:client-gdx:renderTest --rerun-tasks` failed on `game-menu.png` alone (1,640 of 921,600 pixels, the test's own count, greatest channel difference 238). All probe pictures were drawn again (`:client-gdx:renderProbe`) and compared byte for byte with their references: the other 56 are identical.

## Verdict

**Approved** for a `golden` commit of `game-menu.png`.

## Checked

- **Looked at both images.** Old: the heading "FYSIX 2", its underline ending in a dot at about x 228. New: "FYSIX", the same yellow segment and blue line, the dot at about x 197: the line follows the text's width, as before. The heading is whole, sharp and at the same place; the panel, the chosen row "SPELA", the other rows, the help line, the planet, its orbits and the ship are unchanged.
- **Measured.** Every differing pixel lies in x 91–265, y 12–130: the title, its underline and their glow. Under it, at y 112–130, 208 pixels differ by at most 1 in a channel (glow only, invisible). Counting every pixel that differs in any channel gives 10,592, all in that box; the test counts 1,640 with its tolerance.

## Findings

- None that block. Stills only: nothing in motion is judged.
