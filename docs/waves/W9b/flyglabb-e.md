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

# Round 2

Reviewed: commit `3cf62855` (detached), against `1a713498`, with the section "Reviews of part E" of `docs/adr/0116`. The answers are in `Walls.cut`/`split`, `Landing.groundIsGone`, `World.java:550`, `WornWallTest` and `WallsTest`. The uncommitted changes in the main worktree were not reviewed.

**Verdict.** All three round 1 findings are closed for the cases they named.

- **B1.** The ship of round 1's scene now falls.
- **B2.** The cut now leaves the outline after a break: in round 1's spot, on rough round walls, and on rectilinear walls with corners on the squares' lines.
- **B3.** Each of the four planted faults now fails a test.

The lab's sum is unchanged at `0x1e14f245d0ef8b0a`. Levels with no wall that wears play as before. I found no **Hinder**. I found two new **Brister**:

- **R2-B1.** The new rule for a landed ship is "no edge within 1 e of its radius", not "nothing under it". A ship landed within 1 e of a standing wall still hangs in the air when the floor under it breaks off.
- **R2-B2.** No test holds the branch of `split` that cuts where a corner of the outline lies exactly on a square's line. Without that branch the cut is wrong on most walls whose corners lie on a grid. The editor's grid snapping makes such walls.

## How it was checked (round 2)

- **Code read.**
  - The whole diff `1a713498..3cf62855` in `sim` and `format`.
  - In context: `Walls.cut`, `split`, `edgeWithin` and `contains`; `Geometry.clipToBox`; `Landing`; the landed branch of `World.step`; `Doors.letGo`; `Terrain.blast`/`wear`; `Combat.moveShots`; `WornMarks.addEdges` (only to see how `WornWall.edges()` is drawn); `Snapping.toGrid`.
- **Lab.** I ran `./gradlew labb` at `3cf62855`. It exited 0, and 103 of 103 `krav` rows were `uppfyllt`.
- **Sim tests.** I ran `./gradlew :sim:test --rerun` at `3cf62855`: 635 tests, 0 failures. The slowest new test is `roughRoundWallsWithPiecesBrokenOffAreClosedByTheirEdgesInPlay`, at 2.5 s.
- **Probes.** I wrote two throwaway tests:
  - `R2GeomProbeTest` in `sim/.../internal/`. For each wall it broke one piece at a time, every piece on the outline, in a fresh `Walls`. Around each hole it then checked three things:
    - each edge in play has remaining wall on exactly one side, sampled at 9 points, 0.001 e off the edge;
    - no two edges in play overlap on one line;
    - inside/outside by crossings of the edges in play, with rays along x and along y, agrees with "in the outline and not in a gone square", on a 1.3 e grid.
  - `R2LandProbeTest` in `sim/`: the landing scenes in the table.
- **Planted faults.** I planted 11 faults, one at a time. After each I ran `./gradlew :sim:test --tests '*WornWallTest' --tests '*.internal.WallsTest'`, then restored the file with `git checkout -- <file>`. For one plant I ran the full `:sim:test` and the lab instead (see the table).
- **Clean-up.** The probe files have been removed. `git status` in the review worktree is clean.

## Table (round 2)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: state sum after 120 s | 0x1e14f245d0ef8b0a | 0x1e14f245d0ef8b0a | none |
| Lab: checkpoints where the two runs differ; four shooting ships, seconds that differ | 0 of 120; 0 | 0; 0 | none |
| Lab: wear rows (stone at 400 e/s, 70 e/s, blast) | 1, 0, 8 pieces | as in round 1 | none |
| `:sim:test` | 635 run, 0 failed | 0 failed | none |
| Round 1's B2 spot: seed 21, ± 2 %, 80 corners, piece (392, 472) broken; path (388, 479.875) → (383, 479.875) | crosses an edge: **true**. Start outside the wall, end inside. | crosses | none (was false in round 1) |
| Rough round walls, single breaks, 40 seeds each: ± 0 % (64 corners), ± 2 % (80), ± 5 % (50), ± 30 % (50) | parity mismatches: 0 at every point. Overlapping edges: 0. Edges with wall on both sides: 0. Edges with wall on neither side: at most 0.0032 e per piece, at 2, 3 and 3 pieces of 2 390, 2 462 and 4 038 | 0 | none at play scale. I did not trace these slivers. They are near the size of the probe's 0.001 e offset. |
| Rectilinear "skyline" walls, corners on a grid of 8 (60 seeds) and of 4 offset by 2 (60 seeds), single breaks | 0 bad of 1 037 and of 562 pieces | 0 | none |
| Round 1's hand-made arch over a finger (finger at x 7–9 or at x 10–12), each square broken in turn | no phantom, nothing missing. **The finger's top is listed three times** when the square above or below it breaks. | once | R2-N1 |
| Edges in play before any break, against the outline's length (240 round walls) | worst 2.7e-4 e longer | equal | unchanged from round 1 (N3) |
| Round 1's B1 scene: ship landed on a floor of toughness 25; stone breaks the piece under it at tick 172 | **falls**: y 363 and falling at tick 599 | falls | none |
| Ship landed on standard rock that ends at x 592; the two pieces x 592–624 of a wear floor beside it are broken. Ship's centre at x 586, 590, 593, 595, 596, 598, 600 | stays landed at 586–595 and falls at 596 and beyond | stays on the rock, falls over the hole | none. The limit, 3.6 e past the corner, is √(2r + 1) for r = 6: what "within 1 e" gives. |
| Ship landed on standard rock; the 8 e piece of a wear floor beside it is broken (a hole narrower than the ship) | stays landed at x 590–603 and 606–610. At x 604 it lets go and comes to rest wedged in the notch, at y 996.47 | – | none |
| Ship landed on a pad, and another on a rock box, while a piece breaks 600 e away | both stay landed for 427 steps | stay | none |
| Ship landed on a wear floor **0.3 or 0.9 e from a standing wall** (one wall, or a shaft); the piece under it is broken at tick 165 | **`landed = true` at (600, 982), velocity 0, until tick 599**, over an open 16 e square | falls | **R2-B1** |
| The same with a gap of 1.5 or 3 e | falls | falls | none |
| `groundIsGone` asked on every level (the guard `goneCount() > 0` planted to `>= 0`): full `:sim:test` and the lab | 635 of 635 green; sum still 0x1e14f245d0ef8b0a | – | none. No landed ship in the suite (pads, doors, bodies, slopes) was let go wrongly. |

### Planted faults (round 2)

| Fault | Caught? |
|---|---|
| B3: a shot wears with twice its damage (`Combat.java:540`) | yes: `twoShotsOfTenLeaveAPieceOf25StandingAndTheThirdBreaksIt` |
| B3: a blast measured to the square's centre (`Terrain.java:84-85`) | yes: `aBlastWearsThePiecesWithinTheReachItHurtsIn` |
| B3: a shot stopped by a body still wears the wall (`Combat.java:538`, `==` → `<=`) | yes: `aShotStoppedByABodyBeforeTheWallDoesNotWearIt` |
| B3: a piece breaks only below 0 (`Terrain.java:98`) | yes: `twoShotsOfTen…` |
| B1: `groundIsGone` never true (`Landing.java:37`) | yes: `aShipLandedOnAPieceThatBreaksOffFalls` |
| B2: `split` makes no cut (`Walls.java:420`) | yes: both new `WallsTest` cases |
| **`split` does not cut at a corner lying exactly on the side's line** (`Walls.java:413`, `pa == line` branch off) | **no** (R2-B2) |
| **`GROUND_REACH` 1 → 10** (`Landing.java:43`) | **no** (R2-N2) |

## Findings (round 2)

### R2-B1 — Brist: a ship landed next to a standing wall still hangs in the air when the floor under it breaks off

- **Where.**
  - `Landing.java:35-39`: a ship lets go only when *no* edge in play lies within its radius + 1 e (`GROUND_REACH`, `:43`).
  - `World.java:550`.
  - The ADR says the same, in its rule at `0116:29`.
  - The test of B1 (`WornWallTest.java:249`) lands the ship on a free-standing pillar, with nothing else near.
- **Scenario (run).**
  - Setup: uniform gravity 100 e/s² down. A floor of toughness 25 at x 560–640, y 960–976. A standard wall at x 540–593.7, y 976–1100, standing on that floor. A fighter (radius 6) starts at (600, 990), nose up, and lands at (600, 982), 0.3 e from the wall's face. A stone of radius 5 and mass 50 rises from (600, 500) at 400 e/s.
  - At tick 165 the stone breaks the piece (600, 968), the whole square x 592–608 under the ship.
  - Result: the ship stays `landed = true` at (600, 982), velocity 0, until the run ends at tick 599. Under it is an open square 16 e wide, and the ship is 12 e wide.
  - The same happens with a gap of 0.9 e, and in a shaft with walls on both sides. With a gap of 1.5 e it falls.
- **Why it matters.**
  - This is round 1's B1 in a narrower setting: a ship parked tight against a cliff or in a nook.
  - Landing in a nook to hide is natural, and shooting the floor away from under it is the use B1 was about.
  - "An edge within reach" is a proxy for "ground under me". A side wall satisfies the proxy but holds nothing up.
- **Suggested fix.** Ask about the ground, not about any edge. Either option will do:
  - remember the touch normal at landing, and count only edges in play whose nearest point lies against that normal, below the ship;
  - or remember the edges the ship stands on, and let go when they are all out of play.
  - Add the scene above as a test, with the gap under 1 e.
  - If the customer accepts it as built, say so in the ADR's rule, which now promises that the ship falls.

### R2-B2 — Brist: the cut at a corner lying exactly on a square's line has no test, and that is the case a snapped wall makes

- **Where.**
  - `Walls.java:413-414`: `if (pa == line) { at = pb; }` in `split`. It cuts an edge along a square's side at a corner of the outline that lies on the side's line.
  - The crossing test after it (`(pa - line) * (qa - line) < 0`) never fires for such a corner.
  - The new tests are `WallsTest.java:168` and `:209`. The U's notch is at x 36 and 44, off the squares' lines. The rough round walls' corners have random coordinates. No test has a corner of the outline on a square's line where it matters.
- **Scenario (run).**
  - I planted `pa == line` → never true. `WornWallTest` and `WallsTest` stayed green.
  - My probe of rectilinear walls was clean at `3cf62855`, but with this plant:
    - corners on a grid of 8: 33 of 60 walls and 44 of 1 037 pieces wrong after a single break;
    - corners on a grid of 4: 43 of 60 walls and 71 of 562 pieces wrong, with up to 6.2 e of edge where no wall is.
  - `Snapping.toGrid` (`editor-core`, FX_R11.03) puts every corner a level maker draws on such a grid, so that is the common case in hand-made levels.
- **Why it matters.** The branch is right today. Nothing stops a later change to `split` from bringing B2 back for exactly the walls players will meet.
- **Suggested fix.** Add a seeded `WallsTest` case of rectilinear walls with corners on a grid of 8 or 16: a skyline of columns of random height, every piece broken in turn, held by the existing `insideEdges` check. Plant the branch off and see the test fail.

### R2-N1 — Not: in a square of three slivers, an edge in play can be listed more than once

- **Where.** In `Walls.java:336-339`, `clipToBox`'s bridges along a square's side can pass over the same stretch more than once. `split` keeps every pass that has wall under it.
- **Scenario (run).** Round 1's arch over a finger, all in one 16 e column (legs x 1–3 and 13–15, finger x 7–9). When the square above or below the finger's row breaks, the finger's 2 e top is in play three times, twice in one direction and once in the other. The legs' tops are in play once each. Nothing is phantom or missing.
- **Why it matters (little).**
  - Collisions take the earliest contact, so a copy changes nothing there.
  - `WornWall.edges()` hands all three copies to the client, which draws each one (`WornMarks.java:110`). A faint line may show brighter where it is blended.
  - The ray check in `roughRoundWallsWith…` would count an even number of copies on an edge across its ray as none. Here the copies are odd in number and level, so it would not notice.
  - I saw no copies on the rough round or rectilinear walls, only in this hand-made case.

### R2-N2 — Not: the test of B1 does not hold the 1 e reach

- **Where.** `Landing.java:43`, `GROUND_REACH = 1`, and `WornWallTest.java:249-272`.
- **What happens.** With the reach planted to 10 e, every test stays green. The test's pillar stands alone, so any reach below about 170 e passes.
- **Why it matters.**
  - The reach decides the most common case: a ship centred over a single broken square in a wide floor.
  - The hole's corners there lie √(8² + 6²) = 10 e from the ship's centre, so a reach of 4 e or more would leave the ship hanging.
  - I checked that it falls at the reach of 1, in round 1's scene.
- **Suggested fix.** If R2-B1 changes the rule, the test for it can hold this too: land the ship in the middle of a wide floor, not on a pillar.

## Not checked (round 2)

- The client-side changes (`WornMarks`, `SceneBuilder`): the image and architecture reviews cover them.
- Round 1's N1, N2, N4 and N5. The ADR leaves them as built, and I did not measure them again.
- Wear in missions, team modes, Waves or a played-back recording.
- How it feels in play: the W9b human check.
