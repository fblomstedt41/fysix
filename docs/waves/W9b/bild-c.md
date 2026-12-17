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
