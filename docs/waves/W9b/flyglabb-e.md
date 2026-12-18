# Flight-lab judge, W9b part E: walls that wear (FX_R07.07)

Reviewed: commit `1a713498` (detached), against its parent, with `docs/adr/0116`. Written in English, like the earlier W9b reports.

**Verdict.** Wear works as the ADR describes for the cases it tests. Shots, beams, blasts and hard contacts wear the piece they reach. A piece whose hull runs out breaks off, and the wall behind it opens. The code is deterministic: `StrictMath`, arrays in a fixed order, no hash collections. The lab's state sum is unchanged at `0x1e14f245d0ef8b0a`, and every `krav` row is `uppfyllt`. I found no **Hinder**. I found three **Brister**:

- **Landed ship.** A ship landed on a piece that breaks off stays landed in mid-air over the hole.
- **Cutting.** The cutting into squares loses real edges and invents edges that are not there, wherever one square holds two separate parts of a wall. Any bumpy outline does this. After a neighbour breaks off, things can then fly into the wall or bounce off empty space.
- **Tests.** Four of the wear rules have no test that fails when they are removed. Among them is the ADR's own "three shots of 10 break a piece of 25".

## How it was checked

- **Code read.** I read the diff (`sim`, `lab`) and, in context:
  - `Walls` (cutting, `breakOff`, `standing`, `query`);
  - `Geometry.clipToBox`;
  - `Terrain`;
  - `Combat.fire`/`blocked`/`moveShots`;
  - `Waves.start`/`step`/`shade`;
  - `Mover.move`/`findEarliestContact`/`bounce`/`pushOutOfOverlaps`;
  - `World` (contact listeners, landed ships, `wornNow`, `stateHash`);
  - `Landing`;
  - `LevelRules` (the cap);
  - every caller of `Walls.query`, `contains` and `distanceToNearestEdge`. All of them see only edges in play.
- **Lab.** `./gradlew labb` at `1a713498`, exit 0. 103 of 103 `krav` rows were `uppfyllt`.
- **Sim tests.** `./gradlew :sim:test` at `1a713498`: 630 tests, 0 failures.
- **Probes.** I wrote throwaway tests:
  - `WornProbeTest` in `sim/src/test/.../sim/`;
  - `WornGeomProbeTest`, a fuzz test and a gap test in `sim/src/test/.../sim/internal/`.
  - They ran the scenes in the table with the shipped tuning, plus a geometry fuzz: random rough round walls of radius 120, each piece broken in turn, with every side of the hole sampled.
- **Planted faults.** I made 19 changes to `Terrain`, `Combat`, `Mover`, `World`, `Walls`, `LevelRules` and `Waves`, one at a time. After each I ran `./gradlew :sim:test --tests '*WornWallTest' --tests '*.internal.WallsTest'`, then restored the file with `git checkout -- <file>`.
- **Clean-up.** The probe files have been removed. `git status` in the review worktree is clean.

## Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: state sum after 120 s | 0x1e14f245d0ef8b0a | 0x1e14f245d0ef8b0a (`0116`) | none |
| Lab: checkpoints where the two runs differ | 0 of 120 | 0 (FX_R04.03) | none |
| Lab: pieces broken by a stone of mass 50 at 400 e/s, toughness 25 | 1 | 1; my own count: (400 − 80) · 0.5 = 160 ≥ 25 | none |
| Lab: pieces broken by the same stone at 70 e/s | 0 | 0 (under the threshold of 80) | none |
| Lab: pieces broken by a blast of push 2500, reach 250, 8 e from the face | 8 | 8: hand count of squares with 50 · (1 − d/62.5) ≥ 25, i.e. d ≤ 31.25 | none |
| `:sim:test` | 630 run, 0 failed | 0 failed | none |
| Ship landed on a wear floor (toughness 25); the piece under it broken from below at tick 172 | **`landed = true` at y 998.0 with velocity 0 until the run ends at tick 599**, in gravity 100 e/s² | falls through the hole | see B1 |
| Fighter rams a wall of toughness 1, 16 e thick, at 398 e/s | destroyed by the crash; its death blast breaks 9 pieces; before that the hull bounced it back at −199 e/s off the piece it broke | – | see N1 |
| Rough round walls, radius 120 ± 30 %, 50 corners: walls with a wrong side after one piece breaks | 60 of 60; 1 378 of 13 876 pieces; worst 14.75 e of a side wrong | 0 | see B2 |
| Same, ± 5 %, 50 corners | 35 of 60; 62 of 12 473 pieces; worst 8.5 e | 0 | see B2 |
| Same, ± 2 %, 80 corners | 4 of 60; 7 of 12 486 pieces; worst 7.5 e | 0 | see B2 |
| Same, ± 0 % (a regular 64-gon) | 0 of 60 | 0 | none |
| Arch over a finger, all in one 16 e column (hand-made) | phantom edges of 14 e and 10 e across open space; 4 to 6 e of real edge missing | outline only | see B2 |
| Edges in play before any piece breaks, against the outline's length | equal in 239 of 240 fuzz walls; one 64-gon was **2.7e-4 e longer** | equal | see N3 |
| Stone rolling 600 steps across 16 e joints, wear wall (toughness 1e5) against a standard one | first different at step 22, **largest gap 8.2e-9 e** | "exactly as its polygon" (`0116`) | see N3 |
| Ship sliding to rest on the same floors | identical to the bit | same | none |
| A 64-gon of radius 1000 that wears: 12 516 pieces (15 625 squares in its box) | built in 110–200 ms; 600 steps, firing, a blast every 10 steps, 65 pieces broken: 47–133 ms; `wornWalls()` rebuilt 65 times: 53 ms | – | see N5 |

### Planted faults

| Fault | Caught? |
|---|---|
| Contact wear ignores the threshold | yes |
| Blast hurts over its whole reach, not `damageReach` of it | yes |
| Blast without falloff | yes |
| Blast does not wear | yes |
| Beam does not wear | yes |
| `contactEdge` never set | yes |
| Ship contact does not wear | yes |
| Loose-object contact does not wear | yes |
| Hull not in the state sum | yes |
| Neighbours' edges stay out of play | yes |
| Neighbours' edges not listed in the grid | yes |
| A gone piece is still inside the wall | yes |
| Edges with no wall on their own side kept | yes |
| Cap off by one (`>=`) | yes |
| **Shot wears with double its damage** (`Combat.java:540`) | **no** |
| **Blast measured to the square's centre, not its nearest point** (`Terrain.java:84-85`) | **no** |
| **A shot that hits a body first still wears the wall behind** (`Combat.java:538`, `first == wallFirst` → always true) | **no** |
| **A piece breaks only below 0, not at 0** (`Terrain.java:98`) | **no** |

## Findings

### B1 — Brist: a ship landed on a piece that breaks off stays landed in mid-air

- **Where.**
  - `World.java:540-555`: a landed ship is not moved. It lets go only on thrust, or when `landing.placeIsTaken(i)` says so.
  - `Landing.java:62-64`: for a ship on a wall that check always returns false, with the comment "A ship on a wall touches that wall". Before this part that was always true. Now it is not.
  - `Terrain.wear` (`Terrain.java:93-107`) breaks the piece and tells no ship.
- **Scenario (run).**
  - Setup: uniform gravity 100 e/s² down. A floor of toughness 25 at x 400–800, y 976–992: one row of squares. A fighter starts at (600, 1010) with its nose up and lands at tick 58. A stone of radius 5 and mass 50 rises from (600, 500) at 400 e/s.
  - At tick 172 the stone strikes the floor from below and breaks the piece (600, 984). That is the square right under the ship (x 592–608).
  - Result: the ship stays `landed = true` at y 998.0, velocity 0, for the remaining 427 steps, over open space.
- **By reading.**
  - The same happens when the floor is broken by the other player's cannon or laser, or by a stone.
  - A blast does not cause it, because its wave lets go of every landed ship it passes (`Waves.java`, `landedOn = NOT_LANDED`).
  - While it hovers, the ship is still served by a pad and can change equipment (`World.java:735`, `:778`). This only matters if a pad sits over a wall that wears.
- **Why it matters.** Shooting the ground out from under a landed enemy is the most natural use of terrain that wears. Here it does nothing, and the ship sits on air until its pilot thrusts. No test lands a ship on a wall that wears.
- **Suggested fix.**
  - Option 1: when a piece breaks off, let go of every ship landed `ON_WALL` within its radius of the square (`landedOn = NOT_LANDED`, velocity 0), so it falls in that step.
  - Option 2: in `placeIsTaken`, also let go when no edge in play is within the radius plus a hair (`walls.edgeWithin`).
  - Either way, add a test: land a ship, break its piece, and require it to fall.

### B2 — Brist: cutting a bumpy wall loses real edges and invents false ones along the squares' sides

- **Where.**
  - `Walls.java:313` cuts each square with `Geometry.clipToBox` (`Geometry.java:35-80`), which is Sutherland and Hodgman clipping.
  - `Walls.java:340-372` classifies each resulting edge that lies on a square's side by its middle alone. It is either a neighbour edge, kept whole, or dropped whole.
- **What goes wrong.** For a concave outline, the clipper joins the separate parts of a wall in one square by "bridge" edges along the square's sides. Such an edge can run partly through wall and partly through open space. Judged by its middle:
  - **Kept** (middle in wall): when the neighbouring piece breaks, the whole edge comes into play. The part over open space is a **phantom edge** that shots, stones and ships bounce off.
  - **Dropped** (middle in open space): the real part of the side is lost too. When the neighbour breaks, there is a **hole in the outline**. An object can fly into the remaining wall, after which `pushOutOfOverlaps` must dig it out.
  - Before anything breaks, all these edges are out of play, so the wall plays as its outline. That is why `aWallThatWearsPlaysAsItsOutlineUntilAPieceIsGone` and the U of `WallsTest` pass. The U's notch is the one concave case where the bridges are pure open space.
- **Scenarios (run).**
  - **Mild bumps.** A round wall of radius 120 with ± 2 % bumps (80 corners, seed 21). Break the piece at (392, 472). Then a straight path from (388, 479.875) to (383, 479.875), from the hole into the wall, crosses no edge (`edgeCrosses` false), and its end is inside the wall (`contains` true). 7.5 e of the hole's left side is missing.
  - **Phantom.** Seeds 17 and 34 (± 2 %) give the opposite case at (392, 520). A path wholly outside the wall crosses an edge. 3.25 e and 2.5 e of phantom.
  - **Hand-made, phantom.** An arch over a finger in one 16 e column: legs x 1–3 and 13–15, finger x 7–9. After the square above y 0 breaks, the edges from x 15 to 1 and from 3 to 13 at y 0 come into play. 28 and 40 of 50 samples on them have open space on both sides.
  - **Hand-made, missing.** The same with the finger at x 10–12 drops the legs' and the finger's tops instead.
- **How common.** See the fuzz rows in the table: 4 of 60 walls even at ± 2 % bumps, and 35 of 60 at ± 5 %. It happens wherever an outline runs close along a square line and wiggles across it, so that one square holds two slivers. A hand-drawn rock does that.
- **Why it matters.** The ADR promises that what is left plays as its outline. Here a shot or a stone can pass into rock, and a stone can bounce off nothing in a hole. Both happen at the spots where the cut is finest, which is where play happens once a wall is shot up.
- **Suggested fix.**
  - Option 1: split every edge on a square's side at every point where the wall's outline crosses that side, then classify each part by its own middle. The crossings are the outline's intersections with the line, which the clipper already computes.
  - Option 2: build the side edges from the cell's inside test along the side: the intervals of the side that are inside the polygon.
  - Either way, add a `WallsTest` case with two slivers in one square, and a fuzz test with a seed (CLAUDE.md, "Slumpade fall görs med frö"): after each single break, each side of the hole has an edge exactly where the remaining wall is.

### B3 — Brist: four of the wear rules are untested

Each of these plants left `WornWallTest` and `WallsTest` green (see the table above).

- **"Three shots of 10 break a piece of 25"** (`0116`, Tests). With every shot's wear doubled, two shots break the piece, and `shotsWearThePieceTheyStrikeUntilItBreaksOffAndThenTheOneBehind` still passes. It counts shots *fired* before the break, and the third is in the air by then. Count shots that *struck*: a `Damaged` or `BrokeOff` per hit, or the hull via the state sum. Or fire single shots.
- **"The harm a ship standing at its nearest point would take"** (`Terrain.java:84-85`). Measuring to the square's centre instead passes the blast test, whose bound is loose.
- **A shot stopped by a body does not wear a wall beyond it** (`Combat.java:538`, `first == wallFirst`). No test has a body in front of a wall.
- **The `<=` at `Terrain.java:98`.** It matters only for a hull that runs out exactly; it is the least of the four.

### N1 — Not: what breaks a piece still bounces off it as if it stood

`World.java:964-967` and `:1018-1021` wear from inside the contact listener. `Mover.bounce` has already reflected the velocity (`Mover.java:310-351`).

- The stone in B1 broke the floor at about 270 e/s, then flew back down at half that speed off a piece that was gone.
- A ship that rams a wall of toughness 1 at 398 e/s bounces back at −199 e/s, though it broke the piece. Here it was killed by the crash anyway.

This may be what the customer wants, since the wall "takes" the blow. It belongs among the questions at the W9b human check: should something that breaks through keep part of its speed?

### N2 — Not: a blast measures the square, not the piece

`Terrain.java:83-86` measures the distance to the 16 e square. The ADR says "its nearest point", meaning the piece's. For a sliver piece in a square that is mostly open, the square can be up to 16·√2 ≈ 22.6 e nearer than the rock. Such a piece is worn as if the blast were that much closer. This is small, but it is not what the ADR says, and no test tells the two apart (B3).

### N3 — Not: "plays exactly as its polygon" holds for the tested bounce, not to the bit in general

- **Rolling stone.** A stone that rolls along a floor that wears drifts from the same roll on a standard floor by 8.2e-9 e within 600 steps. The first difference comes at step 22. The cause is the corner sweep at the 16 e joints (`Mover.sweepAgainstCorner`).
- **Fuzz wall.** One fuzz wall, a regular 64-gon with a 0.01 e jitter, had 2.7e-4 e more edge in play than its outline before anything broke. That is a tiny spurious edge. I did not find its origin.

Neither matters for play. But the ADR's sentence is broader than its test, which checks one bounce.

### N4 — Not: the 16 e square is a play value kept in code, and the cap counts boxes, not pieces

- **The square size.** `Walls.WEAR_CELL` (`Walls.java:39`) sets how big a hole a shot makes, and whether a ship fits through one (the ADR reasons from the ship's 12 e width). The ADR's question 2 asks the customer to judge it. CLAUDE.md puts tuning values in data files. The ADR's reason is that tuning format 9 is frozen in W9b. That is defensible, but an answer other than "16" to question 2 means a code change.
- **The cap.** `LevelRules.java:642-665`, `:791-808` counts the squares of each wall's *box*. So a diagonal wall 16 e thick from (0, 0) to (2100, 2100) is refused (17 161 squares), though it has only a few hundred pieces. A block of 2000 by 2000 passes.

### N5 — Not: cost and cross-platform check

- **Cost.** At about the cap (12 516 pieces in 15 625 squares), the costs measured on this machine (table) are small next to a 1/120 s step. Two costs grow with the pieces:
  - `Walls.distanceToNearestEdge` (`Walls.java:626`) walks every edge. A ship riding a body calls it every step (`Landing.java:64`), and so do respawns and mother ships.
  - `Terrain.blast` walks every piece per blast.
  - Neither showed in the measurement. I did not measure the client's frame.
- **Cross-platform.** The lab's 120 s state sum, the one compared across operating systems, flies a level without a wall that wears. So the cutting's arithmetic, plain doubles in `clipToBox`, has no cross-platform check. The lab's wear rows are compared only on one machine. Java's doubles are strict, so I expect no difference, but that is assumed, not checked.

## Not checked

- Walls that wear in missions, team modes, Waves, or a played-back recording (as the ADR says).
- What the client draws from `WornWall.pieces()`, for example grain dots and particle bounces, when B2 has given a piece a wrong outline.
- How wear feels and looks in play: the W9b human check.
