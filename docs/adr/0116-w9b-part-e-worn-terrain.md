# 0116 W9b part E: walls that wear

**Status:** in force. 2026-12-18, wave W9b, part E (`0111`). Written in English at the customer's request. Changes `format.api` (`WallDef.Material.toughness`, level format 10) and `sim.api` (`WornWall`, `WorldView.wornWalls()`, `SimEvent.BrokeOff`).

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

**The check bounds the pieces.** The boxes of a level's walls that wear may cover at most 16 384 squares of 16 e in all, as many as a block of about 2 000 e by 2 000 e; the check names how many they cover. Each piece is followed through play and listed in the view.

**What the rest of the game sees.** `WorldView.walls()` is still the level's walls as built. `WorldView.wornWalls()` gives each wall that wears as it stands: its pieces left, each as a wall of the wall's name and material, and its edges in play. The same list is given until a piece breaks off, so that a picture of it can be kept until then. The computer's pilots see the walls as built: a bot does not fly through a hole or shoot at a wall to open it (part H, `0111`).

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
  - The hull left in a wall is part of the state sum: one shot into walls of toughness 25 and 26, breaking nothing, leaves two different sums.
- `WornWallTest`, untagged: walls that wear over more than 16 384 squares are an error, at 16 384 not.
- `WallsTest` (`sim`, internal), tagged FX_R07.07: a hollow wall is cut into pieces whose edges in play are its outline, with no edge where cutting left one along a square's side, and a point is inside it where it is inside the polygon; a piece that breaks off opens its square and brings its neighbours' four edges into play; the piece under a notch narrower than a square breaks off and the prongs above it are closed below, the notch open.
- `WornWallEditorTest` (`editor-core`), tagged FX_R07.07: a wall given a toughness in the panel is saved and read back with it, the field in points and saying what it does; a toughness below 0 is named by the check. `TransformTest` keeps the toughness under scaling.
- `WornMarksTest` (`client-core`, internal), tagged FX_R07.07: a wall that wears is drawn by its edges in play, its outline whole, and a grain dot to a piece; with a piece shot out, the hole's three sides are drawn and a dot fewer; far out, no grain. What bounces in the picture meets its pieces. A springy wall that hurts is drawn red and dotted along its edges in play in the game, its pieces' sparks red, and in one colour without dots on the map and the radar.
- `GameViewTest` (`client-core`), tagged FX_R07.07: in a match, a wall that wears is not drawn as its whole outline but by a line for each edge in play; a piece that breaks off throws out sparks that a wall that does not wear, shot as long, does not, and they turn the wall's colour.
- The lab's world scene: a stone of mass 50 at 400 e/s breaks one piece off a wall of toughness 25, one at 70 e/s none; how many a blast of push 2500 and reach 250 at its face breaks off (8).
- Reference image `game-worn.png` (new, tagged FX_R07.07): a probe level with a wall that wears between the two players, who have each shot a hole into it from their side, and rock that does not wear above it. In a separate `golden` commit after the image review.
- Each rule of the simulation and the picture above was planted against, and a test fails without it, but one: that the particles, the star dust and the camera meet the pieces left. No test holds it; what it changes is only seen.

## Not checked

- How worn terrain plays: whether 16 e pieces and the shipped weapons' damage make a wall wear at a pace that is fun, and whether a wall that wears is read as one in play. That is the W9b human check.
- Walls that wear in a mission, in the team modes, in Waves, or in a recording played back.
- Doors, pads and the walls round the field never wear: their materials are the standard.
- A loose object that lies in a wall's square when the piece in front of it breaks is not moved; contact separates what overlaps.
- The computer's pilots do not know walls wear (part H).
- The time a frame takes with a level whose walls wear over the most squares allowed.

## How to try it

No shipped level has a wall that wears (question 1). To try one in a duel: open the editor, open a duel level (Grottan, say), select a wall, give it a `Seghet` of 25 in its panel, save the level under a name of its own, and choose it in the duel's list of levels, where the player's own levels are marked as such. Test play in the editor (F5) flies it alone.

## Questions for the customer, at W9b's human check

1. Should every wall of a shipped level wear, some, or none? This part makes none of the shipped levels' walls wear; a level chooses wall by wall.
2. Is a piece of 16 e the right grain, or should holes be coarser or finer?
3. Should a blast be shaded by the wall's own face, so that it wears only what it sees, or wear a crater as now?
4. Should the wall's damage factor make it harder to wear, or is toughness alone right?

## Requirements

FX_R07.07 stays `pågår` until the W9b human check: whether walls that wear play and look right is a person's judgement.
