# 0116 W9b part E: walls that wear

**Status:** in force. 2026-12-18, wave W9b, part E (`0111`). Written in English at the customer's request. Changes `format.api` (`WallDef.Material.toughness`, level format 10) and `sim.api` (`WornWall`, `WorldView.wornWalls()`, `SimEvent.BrokeOff`). The customer answered question 2 on 2026-12-19 (`0121`; addendum last).

## Context

FX_R07.07 (Kan, Förebild): "Förstörbar terräng: väggar som nöts bort av skott, explosioner och skepp." The plan asks for a test that a worn wall wears the same in two runs, a format version with migration and sample, the editor reading and writing the field, and a probe image of worn terrain (`docs/genomforandeplan.md`, W9b). The requirement does not say which walls wear, how fast, in what pieces, or how a worn wall looks. Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**A wall's material says whether it wears.** `WallDef.Material` gains `toughness`: the hull of each piece of the wall. 0 is a wall that does not wear, as every wall was. A level chooses its walls that wear, wall by wall, in the editor's panel for the material, where it already chooses how a wall bounces, rubs and hurts (FX_R07.06). The constructor of three factors is kept, and makes a wall that does not wear; `Material.wears()` tells whether it does.

**Level format 10, as part D said.** The toughness goes in version 10, W9b's one version for the level (`0115`). `LevelV9ToV10` gives every wall of version 9 the toughness 0, and refuses a version 9 file whose material names it. A block's parts are a level of their own version, and gain it the same way. As `0115` said it would, this part rewrites every file of version 10 in the tree with the field: the six shipped levels the editor wrote that have walls, the editor's defaults and the format's sample, whose wall now wears at 25. A level of version 10 from `w9b` saved before this part is refused; nothing ships from `w9b`. The format refuses a toughness below 0 by name.

**A wall that wears is cut into pieces.** The squares of a grid of 16 e, fixed to the field's origin, cut the wall's polygon into pieces, each the part of the wall in one square. A piece's edges on the wall's outline are in play while the piece stands. An edge it shares with a neighbouring piece comes into play only when the neighbour is gone, and leaves when the piece itself goes. So a wall that wears plays exactly as its polygon until a piece is gone: a stone that bounces off it, across the line between two pieces, takes the same path to the last bit as off a wall that does not. A hollow wall cut along a square's side can leave an edge with no wall on either side; it is dropped. Only edges in play are listed in the grid that finds the edges near a moving object, each as it first comes into play, so that a wall cut into many pieces costs a search no more than its outline does. A point is inside a wall that wears when it is inside its polygon and its square's piece stands.

**16 e is a resolution, not a value to tune play by.** It is the least piece a shot breaks out, larger than a ship's radius of 6 e and smaller than a ship's width of 12 e, so that a hole of one piece lets a ship through only straight. It is a constant of the simulation, as the 256 e of the grid that finds edges is (`Walls.CELL`), and not a tuning value: no part of W9b has changed tuning format 9 (W9's), a tuning value would take a version 10 of it with its migration for this one number, and a change of it would change every level's play. How fast a wall wears is the level's, through the toughness.

**A wall wears as a ship is hurt.** No new value is tuned: each wear is the harm the same thing does a ship.
- A shot that strikes the wall: the weapon's damage, to the piece of the edge it strikes. A bomb, whose damage is 0, wears by its blast.
- A beam that ends on the wall: the weapon's damage, as a shot.
- A blast, as its wave starts: each piece within the reach a wave hurts in, `wave.damageReach` of its reach, loses the harm a ship standing at its nearest point would take, falling to nothing at that reach. Nothing shades a piece: a blast against a wall wears a crater into it, not only its face.
- A ship or a loose object that hits the wall: its speed toward the wall over `damage.wallThreshold`, times `damage.wallFactor`, to the piece it hit, as a standard wall hurts a ship. The wall's own `damage` factor is how hard the wall hurts, not how hard it is hurt, and does not count.

**A piece whose hull runs out breaks off.** Its edges leave play, its neighbours' edges against it come in, and `SimEvent.BrokeOff` tells of it: the wall, the middle of the square and its side. The hull of each piece is in the state sum; a level with no wall that wears adds nothing, and the lab's sum is still `0x1e14f245d0ef8b0a`.

**A piece is cut along the squares' lines where the wall's outline crosses them.** Cutting a rough wall can leave two slivers in one square, and the clipped piece then has an edge along the square's side that runs partly under wall and partly over open ground. Each such edge is split where the wall's outline meets the side's line, and each stretch is judged on its own: under wall, it is an edge against the neighbour, in play once the neighbour breaks off; over open ground, it is dropped.

**A ship landed on a wall falls when the ground under it breaks off.** A ship landed on a wall keeps the normal of the wall where it touched down. Once any piece has broken off, it lets go when the point 1 e beyond its touch, against that normal, is no longer inside a wall, and falls from rest; a wall beside it does not hold it up. The normals are in the state sum on a level with a wall that wears. On a level whose walls have lost no piece the rule is not asked, so it plays as it did.

**The check bounds the pieces.** The boxes of a level's walls that wear may cover at most 16 384 squares of 16 e in all, as many as a block of about 2 000 e by 2 000 e; the check names how many they cover. Each piece is followed through play and listed in the view.

**What the rest of the game sees.** `WorldView.walls()` is still the level's walls as built. `WorldView.wornWalls()` gives each wall that wears as it stands: its pieces left, each as a wall of the wall's name and material, and its edges in play. The same list is given until a piece breaks off, so that a picture of it can be kept until then. The computer's pilots see the walls as built: a bot does not fly through a hole or shoot at a wall to open it. This was left to part H (`0111`), which did not take it up (the addendum of 2026-12-18).

**The picture.** A wall that wears is drawn by its edges in play, in the colour its material gives (red for one that hurts more than the standard), dotted along those edges where it bounces more than the standard, as any wall is (FX_R07.06), with a faint dot in each piece left, strength 0.3, where the pieces are at least 5 pixels apart at the reference height. So it is told from rock, and its holes show their own sides. A piece that breaks off throws out sparks as a small explosion would whose flash is as wide as the piece: `explosion.sparks`, `explosion.sparkSpeed` and `explosion.sparkLife` scaled by the piece's side over `explosion.flashRadius`, with no flash. Its sparks are hot in the wall's colour: white at first, then the wall's colour, then red and grey, as every spark. The map and the radar draw it by its edges in play, in the one colour they draw every wall in. The particles and the star dust bounce off, and the camera keeps clear of, the pieces left. There is no sound of its own.

**The editor.** The panel of a wall's material shows `Seghet` (`Toughness`), in points, as a turret's hull: what each piece of 16 e square takes before it breaks off; zero for a wall that does not wear. A wall drawn new does not wear. A level scaled keeps its toughness: the pieces are 16 e whatever the scale.

## Tests

- `WornWallFormatTest` (`format`), tagged FX_R07.07: the sample's wall wears at 25 and is written and read back the same; a wall of version 9 does not wear, nor a block's wall of version 9, and a version 9 file whose material names the toughness is refused; a toughness below 0 is refused by name.
- `FormatsTest` and the other format tests read the sample of version 10.
- `WornWallTest` (`sim`), tagged FX_R07.07:
  - Shots wear the piece they strike until it breaks off, and then the one behind it, on the line of fire.
  - Two shots of 10 leave a piece of 25 standing, and the third breaks it.
  - A worn wall wears the same in two runs: shots, a blast and a crash, the same pieces broken off in the same steps, and the same state sum.
  - A blast wears the pieces within the reach it hurts in, and none beyond.
  - A ship that hits a wall hard wears it; a wall that does not wear is not worn.
  - What is worn away is open: a ship shoots a piece out of a wall one piece thick and flies through the hole, touching no wall; without the hole it is stopped.
  - A wall that wears plays as its outline until a piece is gone: a stone's path off it is the same, to the last bit, as off a wall that does not wear.
  - A beam wears the wall it ends on; a stone that hits it at 400 e/s breaks a piece, and one at 70 e/s, under the threshold, none.
  - A shot stopped by a body before the wall, in the same step, does not wear it.
  - A blast wears exactly the pieces whose square's nearest point lies within the reach it hurts in, among them some whose middle lies beyond.
  - A piece of 20 is broken by the second shot of 10, which wears it to nothing.
  - A ship landed on a piece that breaks off falls, also with rock half an e beside it, and the other ship stays landed on whole ground.
  - The hull left in a wall is part of the state sum: one shot into walls of toughness 25 and 26, breaking nothing, leaves two different sums.
- `WornWallTest`, untagged: walls that wear over more than 16 384 squares are an error, at 16 384 not.
- `WallsTest` (`sim`, internal), tagged FX_R07.07: the pieces' outlines together are the wall, and none covers a notch; a hollow wall is cut into pieces whose edges in play are its outline, with no edge where cutting left one along a square's side, and a point is inside it where it is inside the polygon; a piece that breaks off opens its square and brings its neighbours' four edges into play; the piece under a notch narrower than a square breaks off and the prongs above it are closed below, the notch open; and rough round walls (40 seeds, bumps of 2 % and 5 % on 80 corners), and skylines whose corners lie on a grid of 8 or 4 as the editor's snapping lays them (40 seeds), with three pieces of ten broken off are closed by their edges in play exactly where wall is left, judged by a ray's crossings from points 3 e apart.
- `WornWallEditorTest` (`editor-core`), tagged FX_R07.07: a wall given a toughness in the panel is saved and read back with it, the field in points and saying what it does; a toughness below 0 is named by the check. `TransformTest` keeps the toughness under scaling.
- `WornMarksTest` (`client-core`, internal), tagged FX_R07.07: a wall that wears is drawn by its edges in play, its outline whole, and a grain dot to a piece; with a piece shot out, the hole's three sides are drawn and a dot fewer; far out, no grain. What bounces in the picture meets its pieces. A springy wall that hurts is drawn red and dotted along its edges in play in the game, and the helper the map and the radar draw it with gives one colour and no dots.
- `GameViewTest` (`client-core`), tagged FX_R07.07: in a match, a wall that wears is not drawn as its whole outline but by a line for each edge in play; a piece that breaks off throws out sparks that a wall that does not wear, shot as long, does not, and they turn the wall's colour; a piece of a wall that hurts falls to red dust, none of it blue.
- The lab's world scene, measured by `labb` and not asserted by `LabTest`: a stone of mass 50 at 400 e/s breaks one piece off a wall of toughness 25, one at 70 e/s none; how many a blast of push 2500 and reach 250 at its face breaks off (8).
- Reference image `game-worn.png` (new, tagged FX_R07.07): a probe level with a wall that wears between the two players, who have each shot a hole into it from their side, and rock that does not wear above it. In a separate `golden` commit after the image review.
- Each rule of the simulation and the picture above was planted against, and a test fails without it, but these: that the particles, the star dust and the camera meet the pieces left, and that the map and the radar draw a wall that wears at all. No `client-core` test holds them; the image holds the radar's and the particles' (it changes when either is left out).

## Not checked

- How worn terrain plays: whether 16 e pieces and the shipped weapons' damage make a wall wear at a pace that is fun, and whether a wall that wears is read as one in play. That is the W9b human check.
- Walls that wear in a mission, in the team modes, in Waves, or in a recording played back.
- Doors, pads and the walls round the field never wear: their materials are the standard.
- A loose object that lies in a wall's square when the piece in front of it breaks is not moved; contact separates what overlaps.
- The computer's pilots do not know walls wear. Left to part H, which did not take it up (the addendum of 2026-12-18).
- The time a frame takes with a level whose walls wear over the most squares allowed. The flight lab measured the simulation near the cap: 12 516 pieces built in 110–200 ms, 600 steps in 47–133 ms, a rebuild of the worn walls' view in about 0.8 ms.
- What breaks a piece still bounces off it: the contact is resolved before the wear (question 5).
- A long thin wall that wears, laid diagonally, is counted by its bounding box and may be refused though it has few pieces.
- The lab's cross-platform state sum flies no level with a wall that wears, so the cutting's arithmetic has no check on another platform.

## How to try it

No shipped level has a wall that wears (question 1). To try one in a duel: open the editor, open a duel level (Grottan, say), select a wall, give it a `Seghet` of 25 in its panel, save it with `Spara som egen`, and choose it in the duel's list of levels, where the player's own levels are marked as such. Test play in the editor (F5) flies it alone.

A copy of a shipped level keeps the shipped level's name: the name typed beside `Spara som egen` is only the file's, among the player's own files. So a copy of Grottan is listed in the duel as `Grottan (egen)`, whatever was typed. Only a level still called by the new level's name takes the name typed. (Corrected at the W9b gate, 2026-12-18, from the playtest protocol's N2; this section said before that the level is saved "under a name of its own".)

## Questions for the customer, at W9b's human check

1. Should every wall of a shipped level wear, some, or none? This part makes none of the shipped levels' walls wear; a level chooses wall by wall.
2. Is a piece of 16 e the right grain, or should holes be coarser or finer? The answer is wanted before the W9b gate: a grain made a tuning value takes tuning format 10 ("16 e is a resolution" above), best decided with the formats that freeze there.
3. Should a blast be shaded by the wall's own face, so that it wears only what it sees, or wear a crater as now?
4. Should the wall's damage factor make it harder to wear, or is toughness alone right?
5. Should a ship or a stone that breaks a piece go on through where it was, rather than bounce off it as now?
6. Should the computer's pilots know that walls wear: fly through the holes, and shoot a wall open? Today they see the walls as built (see the addendum of 2026-12-18). (Added at the W9b gate, 2026-12-18.)

## Requirements

FX_R07.07 stays `pågår` until the W9b human check: whether walls that wear play and look right is a person's judgement.

## Reviews of part E

Round 1 reviewed `1a713498`. The reports are `docs/waves/W9b/flyglabb-e.md`, `arkitektur-e.md`, `krav-e.md` and `bild-e.md`. No review found a Hinder. The image review approved `game-worn.png`, the only image that changed.

- **The flight lab (`flyglabb-domare`):** 103 of 103 rows met, the lab's sum unchanged.
  - **B1:** a ship landed on a piece that broke off stayed landed in the air. Answered: it falls ("A ship landed on a wall falls" above).
  - **B2:** cutting judged an edge along a square's side by its middle alone, losing real edges and keeping false ones where a square holds two slivers. Answered by the split above, held by the notch test and the rough walls' test of 40 seeds.
  - **B3:** four rules no test held: a shot wearing twice its damage, a blast measured to the square's middle, a shot stopped by a body wearing the wall behind, and a hull worn to exactly nothing. Answered by the tests above, each planted against.
  - **N1:** what breaks a piece bounces off it. Question 5. **N2:** a blast measures to the square, not the piece; for a sliver that is up to about 22.6 e nearer. Left as built. **N3:** a stone rolling across the joints drifts by 8.2e-9 e; the claim of the last bit holds for the bounce tested. **N4:** the 16 e square in code, and the box count. Left as built, in "Not checked". **N5:** the cost near the cap. In "Not checked".
- **The architecture review (`arkitekturvakt`):**
  - **B1:** the same cut as the flight lab's B2. Answered there.
  - **B2:** a springy wall that wears lost its dots, and a piece's sparks were never the wall's red. Answered: drawn as any wall in the game, its sparks in the wall's colour, one colour on the map and radar.
  - **N1:** "tuning format 9 is not changed in W9b" was not a decision. Reworded. **N2:** two Javadocs. Answered. **N3:** `WornMarks.standing` builds a list each frame. Left; the frame time is not checked. **N4:** a comment out of place. Moved. **N5:** the image waits for the `golden` commit.
- **The requirements audit (`kravrevisor`):** `pågår` is right.
  - **B1:** the state-sum test showed neither wear nor the sum. Answered: two walls of 25 and 26.
  - **B2:** tags FX_R11.04 and FX_R19.05 on the editor's tests, which do not show them. Removed.
  - **B3:** no way to try a wall that wears in a duel. Answered by "How to try it".
  - **N1:** no `client-core` test catches the map or radar dropping a worn wall; the image catches the radar. Left. **N2:** "three of 10 break a piece of 25" not asserted. Answered. **N3:** the image holds more than the list says. **N4:** the sparks' colour, as the architecture review's B2. Answered. **N5:** every blast tested is the sandbox's; a weapon's goes through the same `Waves.start`. **N6:** `LabTest` does not assert the world scene, as part D's N6. Left open.

Round 2 reviewed `3cf62855`; the reports' "Round 2" sections. No Hinder.

- **The architecture review:** round 1's findings closed. **R2-B1:** the view's pieces were built from their kept edges, so a piece of two prongs covered the notch between them. Answered: each piece is the wall clipped to its square, whose joining stretches enclose nothing; `WallsTest` holds that the pieces add up to the wall and none covers the notch. **R2-N1:** a wall's colour and its spring dot now each live once, in `SceneBuilder`. **R2-N2:** the landing test now holds that the other ship stays landed on whole ground. **R2-N3:** noted.
- **The flight lab:** 103 of 103 rows met, the sum unchanged; round 1's findings closed. **R2-B1:** a ship landed within 1 e of a wall beside it hung in the air when the floor under it broke. Answered: the ground is looked for against the normal it landed on. **R2-B2:** no test held the cut at a corner on a square's line. Answered by the skylines' test, planted against. **R2-N1:** in a square of three slivers, an edge can be in play three times over; collisions are not changed, and the client draws it thrice. Left. **R2-N2:** the depth the ground is looked for at is not held by a test; it decides only how thin a floor still holds a ship.
- **The requirements audit:** round 1's findings closed; `pågår` right. **R2-B1:** no test held a wall that hurts falling to red dust. Answered in `GameViewTest`, planted against. **R2-N1:** the map and the radar; the list above now says what holds them. **R2-N3:** every wall of Grottan given a toughness covers more squares than the cap; the steps give one wall. **R2-N4:** the lab's scene; the list now says so.

## Addendum, 2026-12-18: the bots and walls that wear were not taken up by part H (the W9b gate)

This note left the bots and walls that wear to part H, the bots (`0111`), in two places. Part H (`0119`) did not take it up. Today the bots read `WorldView.walls()`, the level's walls as built, not `WorldView.wornWalls()`. So a bot neither shoots through a hole nor flies through one, does not shoot at a wall to open it, and steers clear of rock that is already gone. Nothing in W9b changes that. It is open, and question 6 puts it to the customer, alongside question 3 of `0115` on wormholes. `0119` lists it with the other things left to part H.

## Addendum, 2026-12-19: the customer's answers

The customer answered question 2 of "Questions for the customer" in the chat, each to keep what is built. `0121` records each question and answer word for word, and what they do and do not decide. Nothing in this note's decision changes.
