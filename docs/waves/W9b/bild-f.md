# W9b part F: image review (bildgranskare)

Commit `071c18a1` (detached worktree), docs/adr/0117 "A mother ship flown by two".

How I worked:
- I rendered the probe images myself with `./gradlew :client-gdx:renderProbe --rerun`. All images in `client-gdx/build/render` were written between 02:30:11 and 02:30:44, after the commit, so none was stale.
- My `game-crew.png` is byte-identical to the one handed to me (`scratchpad/game-crew-071c18a1.png`). Two separate runs gave the same picture.
- I ran `./gradlew :client-gdx:renderTest --rerun`.
- I compared every rendered image with `client-gdx/src/test/resources/golden/macos-aarch64/` byte for byte with `cmp`.
- I measured `game-crew.png` per pixel (ffmpeg to raw RGB, numpy). I looked at it at 1:1 and in ×3 and ×4 crops of Västra, Östra, the two fighters on the right, and the radar. The crops are in the scratchpad, not in the repo.
- I compared it with `game-mother.png`, `game-mother-combat.png` and `game-battle.png`.
- I read the code behind the picture:
  - the diff to `MotherMarks` (`add`, `outline`, `radar`) and to `GameView` (`aboard`, `focus`, the camera width aboard, the HUD lines);
  - `Crews`;
  - `RenderProbe.renderCrew` and its list entry;
  - `CrewedMotherShipGameTest`;
  - the level `assets/levels/moderskeppen.json`;
  - the `hud.helm` and `hud.gunner` texts in `sv.json` and `en.json`.

## Verdict

| Image | Verdict | Reason |
|---|---|---|
| `game-crew.png` (new) | **approved** | The picture shows Strid on Moderskeppen with the body in the middle. Västra is on the left and Östra on the right. Västra's outline is green, in player 1's colour, and Östra's is the computer's red. A pink line, in player 3's colour, runs from Västra's centre straight up, past its shield. Six turret shots climb straight up from Västra's two upper turrets. Västra is turned about 14° to the left, moving at 16. Player 1's display reads "Rorsman på Västra, fart 16" and player 3's reads "Skytt på Västra", each with Västra's own lines below. The picture is upright and complete, with no black or broken areas. All three displays are whole, inside the picture and legible. |

All 54 other reference images are byte-identical to their new renderings, the menu and setup images included. Moderskeppen is the last level of Strid, and no probe menu image reaches it.

`renderTest`: 81 tests, 1 failed. The failure is `GameRenderTest.aMotherShipFlownByTwoShowsItsHelmsColourAndItsGunnersAim`: "no reference image /golden/macos-aarch64/game-crew.png".

**For the golden commit: only `game-crew.png`.**

## What I checked

- **Scale and placement.**
  - The body (x 3000) is drawn at x 487 px. Västra is at 109 px and Östra at about 870 px, so the scale is 0.271 px/e.
  - From that, Västra stands at about world x 1606, against 1600 in the level. That fits a heavy ship two seconds into its throttle.
  - The dashed circle round the body has a radius of about 300 px, which is the body's range of 1100 e.
- **The helm's colour.**
  - Västra's outline has 235 green pixels, with a median of (88, 214, 147). Player 1's name in the display is at most (85, 232, 160), the same colour.
  - Östra, which has no crew, keeps its red outline, as in `game-mother.png`.
  - Where Västra's red part circles cross the outline near the nose, the blend gives some yellow-orange pixels, e.g. (176, 165, 106) at (154, 404). At 1:1 the outline still reads as green all round.
- **The gunner's aim.**
  - The line is a single column at x 107–108, from y 346 to y 404. Below that, the ship's parts are drawn over it.
  - The ship's centre is at about (109, 430), taken from the centre of the shield circle. So the line starts at the centre and points straight up, at π/2. That is what the stick held up gives, and what `CrewedMotherShipGameTest` asserts.
  - Its colour is (127, 57, 87), which is player 3's (232, 102, 147) at half strength (`MotherMarks.add`, alpha 0.5).
  - It reaches 84 px from the centre, about 26 px past the shield circle. That fits the ship's radius plus `AIM_REACH` = 120 e.
- **The turret shots.**
  - There are six shots, each a 2–3 px square of (255, 76, 38).
  - They form two vertical columns, at x 76 (y 306, 355, 404) and x 121 (y 291, 340, 389), about 49 px apart in each column.
  - They come from the two turrets on Västra's upper side. The two lower turrets do not fire, because up is outside their view.
  - The shots are drawn over the shield circle and over the dark sky, and are clearly visible.
- **The helm's input.**
  - The outline's top and bottom edges lean 13.3° and 14.9° counter-clockwise. The level has Västra at heading 0, so it has turned left.
  - The display gives the speed as 16.
- **The displays.**
  - Player 1 (top left, green): "Spelare 1 / Rorsman på Västra, fart 16 / Röda 0 - Blå 0 / 178 s kvar, först till 3 / Västra: sköld 200 / Kärna 100 %, motor 100 % / Torn 4/4, skrov 12/12, hangar 4".
  - Player 3 (bottom left, pink) shows the same lines, with "Skytt på Västra" and no speed.
  - Neither crew display shows a fighter's lines (hull, shield, energy and so on). That fits the crew having left their own ships (ADR 0117).
  - Bruno (top right, yellow) has his fighter's lines and Östra's.
  - The bottom-right corner is empty. Seat 4 is a free place, whose bot has no display, as in `game-battle.png`.
- **The rest of the picture.**
  - Both mother ships have their grey shield circle.
  - The other team's two fighters are on the right, each in a blue square, the team Blå mark. Bruno is yellow; the free place's bot is red, the computer's look (ADR 0081).
  - The radar (bottom centre) shows the body in blue, both mother ships as red discs, and the two fighters.
  - The background grid bends round the body, as in other images with a body.
- **Determinism.** A second probe run gave the same file byte for byte.

## Findings

1. **Notering: the turret shots are the computer's red, not the gunner's colour.** All six shots are (255, 76, 38), the same red that an enemy mother ship's turrets fire. The ADR says nothing about the shots' colour, so this follows the ADR. In play, though, the crew may not tell their own turret fire from Östra's by colour. This is for the human check.
2. **Notering: only the outline is in the helm's colour.** Västra's hull cells, turrets, core and hangar stay red (`MotherMarks.addPart`, red throughout). The ADR asks only for the outline, so this is as intended. At ×4 the red circles tint the green outline yellow-orange where they cross it near the nose. At 1:1 it reads as a green ship with red insides.
3. **Notering: on the radar, a crewed mother ship is red like any other.** `MotherMarks.radar` (`MotherMarks.java:313–314`) draws every mother ship in `Palette.RED`. In this picture the two discs on the radar look the same, so the crew cannot find their own ship on the radar. The ADR does not ask for it on the radar.
4. **Notering: in a team mode, a mother ship carries no team mark.** Östra is team Blå's ship but is drawn in red, the same red as team Röda's name in the display. Neither mother ship has the ring or square that the fighters carry for their team (here a blue square). This predates part F. It is first seen here because this is the first reference image with mother ships in a team mode. Whether players and teams are told apart by colour and form (FX_R14.19, `pågår`, human check in W9) needs a person to judge with mother ships in play.
5. **Notering: the still does not show the engine held.**
   - The yellow tick at Västra's stern is the engine part. `MotherMarks.java:198` draws it on every mother ship, and the uncrewed Östra has it too.
   - There is no flame or trail. What the helm does shows only as the speed in the display (16) and the 14° turn.
   - This is enough for a reference image. Whether the helm's throttle reads in motion is for the human check.
6. **Notering: the other team's two fighters face away from the fight.**
   - Bruno (1172, 291) and the free place's bot (1172, 565) both point right. Their spawns (`moderskeppen.json`, team 1, 5500/2500 and 5500/1500) face 180°. Bruno's display reads "Fart 0".
   - So the bots have turned round in two seconds and are not moving. Presumably this is because no enemy fighter is in play: the enemy's two people are aboard Västra. ADR 0117 says bots are not taught that a mother ship is crewed (part H).
   - This is bot behaviour, not a picture fault. I did not check its cause.
7. **Notering: the aim line is faint.** It is 1 px wide at half strength and reaches only 26 px beyond the shield circle. On this dark background it is clearly visible at 1:1. It would be easy to lose over the bent grid near a body, or over decor. This matches the ADR's "a faint line" (`MotherMarks.add` Javadoc).
8. **Notering: the golden commit needs only `game-crew.png`.** No other image changed.

No Hinder (blocker) and no Brist (defect).

## What I cannot judge from a still

- Whether flying Västra by throttle and rudder, and aiming all its turrets as one, reads and feels right in motion. This includes whether the turn and the speed are visible without looking at the display.
- Whether the aim line follows the stick smoothly, and whether the line and the red shots together tell the gunner where they are firing.
- Whether the camera, which holds the whole ship and some of its fighting distance (`GameView`, aboard), leaves enough room to see enemies coming. It also follows both crew members to one ship; whether that is clear on a shared screen and in split screen is not checked.
- What the crew see when the ship breaks up and they come back in ships of their own.
- Whether the crew can tell their own turrets' fire and their own mother ship (on screen and on the radar) from the enemy's (findings 1, 3 and 4).

These belong in the W9b human check.
