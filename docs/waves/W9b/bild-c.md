# W9b part C: image review (bildgranskare)

Commit `9cb87953` (branch `w9b-c`), docs/adr/0114 "The display". I looked at the images the probe had already rendered for this commit in `client-gdx/build/render/` and did not render them again. I compared them by eye, through zoomed crops and through pixel values read with ffmpeg. The crops are in the scratchpad, not in the repo.

## Verdict

| Image | Verdict | Reason |
|---|---|---|
| `game-classes.png` (changed) | **approved** | The only real change is the one intended: the defender (player 1) has four full arcs, and its HUD line reads `Sköld F 85 V 85 B 85 H 85` with a panel widened to fit. The rest of the picture matches the reference to within 1 grey level. |
| `game-shield-parts.png` (new) | **approved** | The HUD reads `Sköld F 4 V 85 B 85 H 71`. The defender is far-zoomed (location ring plus arrow), and its four arcs sit outside the ring, each as bright as the HUD says. The arrow still reads. Text is whole and the picture is complete. |

Both can be installed in a separate `golden` commit. The findings below are remarks only. None of them stops this.

## What I checked

- **Difference from the reference (`game-classes.png`).** I took the per-pixel difference between the new image and `src/test/resources/golden/macos-aarch64/game-classes.png`. Two areas really changed: the top-left HUD panel (x < 270, y < 150), and the defender's area (x 520–585, y 400–462). Elsewhere 1,783 pixels differ, all by at most 1 grey level (round-off at the edges of the panel and the glow). That cannot be seen. The other ships, the shots, the laser, the HUD panels of players 2–4 and the minimap are the same as before.
- **Arcs at near zoom (`game-classes.png`, crop 60×60 at 522,401, ×8).** There are four arcs about 60° wide, with clear gaps between them, all equally bright (full). They sit well outside the hull. The laser beam runs out to the right across the front arc. It does not hide the arc, and the colour is the same, so nothing clashes.
- **Arcs at far zoom (`game-shield-parts.png`, crop 60×60 at 542,437, ×8; green channel read from a 44×44 crop at 550,445).** These are measured peak values. The location ring is at about 10 px (155). The arcs are at about 14 px, about 4 px outside the ring, so they do not merge with it. The left arc (on the screen, the top) is 153. The back arc (the screen's left) is 154. The right arc (the screen's bottom) is 137–138. The front arc (the screen's right) is 59–78 on a background of 19–45. That gives right/full = 0.89 against the 0.877 the code predicts ((0.15 + 0.45·71/85)/0.6), and front/full is about 0.3 against 0.285 predicted. The arcs point the right way for a ship facing right, as the ADR says: front to the right, left above, right below.
- **Heading (FX_R08.10).** The arrow (mint, 0.9) runs from the ring out to about 19 px, past the arcs, and its head is clearly visible beyond them.
- **Colours.** The arcs are in player 1's green. The other ships are yellow, pink, purple and the computer's red, and no arc is near a ship of another colour. One yellow shot lies just to the lower right of the defender (about 17 px from its middle), clear of the arcs.
- **Hit mark (FX_R14.14).** There is no white mark at the defender in either image: the red channel shows nothing near it, and no shot is touching it. So I could not see the arcs and the mark together. See A4.
- **General.** Both images are upright and complete, with no black or broken areas. The ships are drawn above the particles. The HUD text is whole, legible and inside the picture in both images, and the panel widened for the longer shield line does not reach anything.

## Findings

**A1 (Anmärkning). No image shows a knocked-out part.** In `game-shield-parts.png` the front part is at 4/85, drawn at about 0.17. It is very faint but present, so the open side of a part that is fully knocked out is not shown in any reference. Whether the shield "reads as open" can therefore only be guessed from the image of an almost spent part. `GameViewTest.aShieldInDirectionsIsShownInFourPartsAndAPartKnockedOutIsNot` covers it at the draw-list level (the arc is missing), and drawing nothing is not hard to get right. That is why I grade it as a remark and not a defect. It is a gap in the image evidence for FX_R06.11, and it belongs in the W9b human check.

**A2 (Anmärkning). Moderate wear is hard to see, and an almost spent part looks much like a missing one.** Brightness runs in a straight line from 0.15 to 0.6. A part at 71/85 is only about 11 % dimmer than a full one (137 against 155). In the ×8 zoom you can just tell. At 1:1 I cannot tell it apart from the full arcs. At the other end, a part at 0.15–0.2 is barely visible at 1:1 on the dark background, so "almost spent" and "knocked out" look much the same in a still. This is a design choice in the ADR (`PART_FAINTEST`, `PART_RANGE` in `client-core/.../GameScene.java`, lines 222–225), not a fault in the drawing. Whether it is good enough at a glance has to be judged in play, as the ADR already says under "Not checked".

**A3 (Anmärkning). At far zoom the arrow runs through the middle of the front arc.** The arrow goes from the ring (10 px) to 19 px. The arcs are at 14 px (`GameScene.shieldParts`, radius `RING_RADIUS + PART_CLEARANCE`), so the front arc is always cut in two by the brighter arrow. In this image the front arc can be seen only as two short faint stubs above and below the arrow. The front part is the one the player most needs to read, and it is the hardest to read when far-zoomed. The arrow itself still reads well, so FX_R08.10 holds.

**A4 (Anmärkning; from the code, not seen). At far zoom the hit mark and the arcs lie at different radii.** At near zoom both are at 1.7 × the ship's radius, so the white mark lands on the arc on the side that was hit. At far zoom the arcs move out to `RING_RADIUS + 4` (14 px), but the mark stays at `MARK_LEAST_PIXELS` (9 px, `GameScene.shieldMark`), which is just inside the location ring. Neither image has a hit mark, so I cannot say how this looks. The ADR states that the mark is unchanged, so this is not a fault in part C, but the human check should look at a far-zoomed defender taking hits.

**A5 (Anmärkning). At far zoom the full arcs look like a second ring.** The full arcs have the same colour and brightness as the location ring (both about (57,155,111)), 4 px outside it. At 1:1 a defender with a full shield looks like two rings, one solid and one dashed, like a target. Once you know the sign it reads, and worn arcs show up as dimmer. Whether a player takes the dashed ring for a shield without being told is for the human check.

**A6 (Anmärkning). Small artefact in the polyline.** In the middle of the top arc at far zoom there is a one-pixel dip (44 against about 150 next to it, row 7, column 22 of the crop). This is where the line segments of the polyline join. It cannot be seen at 1:1 and is not worth changing.

Outside this change: in `game-shield-parts.png` a faint green line runs from the defender's ring about 11 px to the left. It is not part of the arcs, and I have not worked out what it is (the predicted path or the exhaust, I assume). The same match also shows player 2 destroyed ("Tillbaka om 1.8 s"). I have not checked that against the probe's intent, but nothing in the picture is broken.

## What I cannot judge from a still

- Whether the arcs turn smoothly with the ship, and whether they flicker or tear while it turns fast.
- Whether a worn part can be told from a full one at a glance, at speed and among the effects (sparks, smoke, the star's glow), and at the zoom the camera really chooses in play.
- How the arcs, the location ring and the hit mark look together when a far-zoomed defender is hit, and how the arcs look while the ship blinks after respawn (`strength` is passed on to the arcs, but I have not seen it).
- How a part that is knocked out and then comes back looks over time (A1).
- Whether the full arcs at far zoom make the screen busier when there are several defenders.

These belong in the W9b human check.

## Round 2

Commit `14622e99`: the shield in directions is now the rule set Riktad sköld for every ship, not the defender's class. I looked at the images the probe had already rendered for this commit in `client-gdx/build/render/` and did not render them again. Probe: `RenderProbe.renderShieldParts()` and `classesMatch(3)` (lines 1802–1855), which I read. I used the drawing code `GameScene.shieldParts` (lines 241–275) to work out which arc is which. I checked the images by eye, in ×8 crops, and by reading pixel values along rays from each ship's centre (green channel unless I say otherwise). The crops are in the scratchpad, not in the repo.

`game-classes.png` is byte-identical to `src/test/resources/golden/macos-aarch64/game-classes.png` (checked with `cmp`). Round 1's changed version of it is withdrawn, so its verdict above no longer applies.

### Verdict

| Image | Verdict | Reason |
|---|---|---|
| `game-shield.png` (new) | **approved** | It is the classes' probe match at the same moment, and every ship has four arcs. The defender, the pink bomber and the purple fighter have four full arcs. The scout's front is faint, matching its HUD line `Sköld F 10 V 50 B 50 H 50`. Outside the four ships and the four HUD panels, the picture is the same as `game-classes.png`. All four HUD lines are whole and inside the picture. |
| `game-shield-parts.png` (new) | **approved** | The scout's front and right are open, and its back and left are drawn full. The defender's arcs match `F 4 V 85 B 85 H 71`. Every ship's arcs are on the correct sides for the heading its arrow shows. The picture is complete and the text is whole. |

Both can be installed in a separate `golden` commit. None of the findings below stops this.

### What I checked

- **Difference from `game-classes.png` (`game-shield.png`).** I took the per-pixel difference, counted in 40×40 cells. The differences above 2 grey levels lie only in the four HUD panels (the longer shield lines, and panels widened to fit) and in the four ships' surroundings (x 520–599 and 680–759, y 240–319 and 400–479). There are 39,619 further pixels that differ by 1–2 levels. All of them are in the same areas, where the arcs' glow and the wider panels' shading spread. That cannot be seen. The sky, the shots, the laser, the minimap and the rest of the text are unchanged.
- **Sides, worked out from the arrow.** The game's angles turn anticlockwise with y up. So a ship's left is 90° anticlockwise from its arrow on the screen, and the code draws part 0 at the heading, then left, back and right (`ship.heading() + part·π/2`). The arrow uses the same heading, apart from A7.
  - The scout in `game-shield-parts.png` points left, so its left is at the bottom of the screen and its right at the top.
  - The defender points right, so its left is at the top and its right at the bottom.
  - Because the two ships face opposite ways, a mirrored or shifted order of parts would put a wrong side on at least one of them.
- **Scout, `game-shield-parts.png` (crop 60×60 at 737,450; rays from about (766.5,478)).**
  - The location ring is at r ≈ 9–10 px (137–158). The arcs are at r ≈ 13–14 px.
  - Back (screen right): 139. Left (screen bottom): 137. These are as bright as the ring, which is full (0.6), and the HUD reads 50/50.
  - Right (screen top, 60°–120°): 16–22 at r 13–14, falling smoothly outward with no peak. That is background, so the part is open.
  - Front (screen left, 150° and 210°, beside the arrow): 23–29, flat to falling with no peak. That is open too. The values are a little higher than at the top only because of the arrow's glow.
  - A part drawn at the faintest (0.15) would show as a clear peak, as the defender's front does (below). So nothing is drawn on the scout's front, which also shows that the HUD's `F 0` is not a small value rounded down.
- **Defender, `game-shield-parts.png` (crop at 493,434; rays from 523,464).**
  - Left (top): about 151–153. Back (screen left): about 152–154. Right (bottom): 136–138. Front: 67–77, as two faint stubs on either side of the arrow.
  - Right/full is about 0.90, against 0.877 predicted for 71/85. These are the same values I measured in round 1, so the defender's drawing has not changed.
- **Scout, `game-shield.png` (crop at 697,401).**
  - Top, bottom and back arcs: 138–153.
  - The front is faint: about 75 on a background of about 25, so (75−25)/(138−25) ≈ 0.44, against 0.24/0.6 = 0.40 predicted for 10/50.
  - The hit mark is white (blue channel 222–224) at r ≈ 9 px on the front side of the ring. See A4.
- **The other ships.** The pink bomber and the purple fighter show four equally bright arcs in both images, with the front arc cut by the arrow (A3). Their HUD lines say all four parts are full (70 and 50). Since all four parts are equal, the stills cannot show their sides were placed correctly; the defender and the scout show that. In `game-shield.png` a red computer ship overlaps the pink bomber's arcs on the back-left. They are told apart by colour and shape, and the red ship was in the same place in `game-classes.png`.
- **Heading (FX_R08.10).** Every ship's arrow reaches past its arcs, and its head can be seen clearly in both images.
- **General.** Both images are upright and complete, with no black or broken areas. Ships are drawn over the particles (the pink bomber's exhaust in `game-shield-parts.png`). The HUD text is whole and legible in all four panels (×3 crop of the top-right panel). The widest line, `Skrov 80   Sköld F 10 V 50 B 50 H 50`, ends about 21 px from the right edge.

### Round-1 findings, re-checked

- **A1 (no image shows a knocked-out part): resolved.** `game-shield-parts.png` now shows the scout with two parts knocked out, and both sides are open (measured above). The reference images now hold the image evidence for "a part knocked out is not drawn".
- **A2 (moderate wear hard to see; almost spent looks like missing): still applies, and is now shown.** In `game-shield-parts.png`, the defender's front at 4/85 and the scout's front at 0 sit next to each other. At ×8 the defender's two faint stubs can be seen. At 1:1 the two fronts look almost the same, because the arrow crosses the front in both. The defender's 71/85 is still only about 10 % dimmer than full. This remains a design question for the human check.
- **A3 (at far zoom the arrow cuts the front arc in two): still applies, now on every ship.** It is seen on all four ships in both images, wherever a ship is drawn as a ring. The defender in `game-shield.png` is near-zoomed, and its laser beam crosses its front arc in the same way.
- **A4 (hit mark and arcs at different radii): now seen, still a remark.** In `game-shield.png` the scout is drawn as a ring and has just been hit by the laser on its front. The white mark is on the location ring (about 9 px), and the faint front arc is outside it (about 14 px). Both are on the front side, so they read together as "hit from the front". The two radii do not clash in this still. Whether the mark and an arc that is dimming read well together while hits keep coming is still for the human check.
- **A5 (full arcs at far zoom look like a second, dashed ring): still applies, and weighs more now.** Every ship now carries the arcs. In `game-shield-parts.png` all four ships look like small targets: a solid ring with a dashed ring outside it. Round 1 asked whether several ships with arcs make the screen busy. This picture shows four of them at once, and in a still it is not cluttered, but in play it is for the human check.
- **A6 (one-pixel dip where the polyline's segments join): not measured again.** The drawing code is unchanged, so I assume it still applies. It cannot be seen at 1:1.

### New findings

**A7 (Remark; from the code, not seen). The arcs do not follow the in-between-frame turn that the hull and arrow follow.** `GameScene.addShip` (line 345) draws the hull and the arrow at `ship.heading() + ship.turnRate() * ahead`. `GameScene.shieldParts` (line 265) uses `ship.heading()` alone. `ahead` is less than one step (`alpha * TICK_SECONDS`, line 58), so while a ship turns, its arcs can lag its hull and arrow by up to the turn rate times one step, and then catch up at each step. In a still the gap is at most a few degrees and cannot be seen. In motion it could show as the arcs shaking slightly against the ship while it turns fast. That is for the human check; using the same heading would remove it.

**A8 (Remark). The shield line's parts run close together.** `Sköld F 10 V 50 B 50 H 50` puts one narrow space between a number and the next letter, while the fields of the HUD are three spaces apart. At ×3 it reads correctly. At 1:1 "10 V 50 B" reads a little like "10V 50B". The text is legible, so this is a matter of taste.

Outside this change: the faint green line to the left of the defender in `game-shield-parts.png`, noted in round 1, is still there and still not explained by me. It crosses the defender's back arc (183 against 152 at the crossing) but does not hide it.

### What a still cannot show

- Whether the arcs turn smoothly with the ship, and whether they shake against the hull while it turns (A7).
- Whether a worn part, an almost spent part and a missing part can be told apart at a glance, at speed and among the effects, when every ship on the screen carries arcs (A2, A5).
- How the mark and the dimming arc look together while a series of hits lands on one side, and how the arcs look while a ship blinks after it respawns.
- How a part comes back after it has been knocked out: the open side filling in again over time.
- Whether players understand the four arcs as a shield in directions without being told, under a rule set they chose in the setup.

These belong in the W9b human check.
