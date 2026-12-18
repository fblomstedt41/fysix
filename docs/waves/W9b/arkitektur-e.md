# W9b part E: architecture review (worn terrain, FX_R07.07)

Reviewer: `arkitekturvakt`. Reviewed: commit `1a713498` against its parent `c4887f34` (detached worktree), with `docs/adr/0116`. Written in English at the customer's request.

## Verdict

No Hinder. Two Brister, five Noteringar.

- **B1:** a concave wall's piece whose part of a square is in two pieces loses its edge along the square's side. When the piece next to it breaks off, nothing closes the hole, and an object passes into standing wall. I ran this.
- **B2:** the picture of a wall that wears drops a material mark. A springy wall loses its dots, and the sparks of a piece breaking off are always the standard blue. The ADR says they are in the wall's colour.
- N1 to N5: the reason given for 16 e being a constant; the Javadoc of `LevelV9ToV10` and of `Simulations.check`; the client rebuilding the "same list" each frame; a comment split in `LevelRules`; the reference image that is not yet in the tree.

The format change follows the pattern of parts A to D:

- the ADR is in the same commit, and `granssnitt.md` is updated;
- the migration gives 0 and refuses the field in version 9;
- the version 9 sample is kept;
- the three-factor constructor is kept.

All 17 level files of version 10 in the tree have been rewritten. Module boundaries and the determinism rules hold. `./gradlew quick` passes.

## State per module

| Module | What changed | State |
|---|---|---|
| `format` | `WallDef.Material.toughness` (api) as the last component; a kept three-factor constructor that gives 0; `Material.wears()`; `LevelChecks` refuses a negative toughness by name; `LevelV9ToV10` adds `toughness: 0` to every wall's material, and refuses one already named | Correct. `FormatVersion.LEVEL` stays 10, as `0115` said (one version for W9b). `levels/v9/minimal.json` is still version 9 and is read through the migration (`WornWallFormatTest:64-80`). So is `blocks/v1/port.json`, whose level 9 parts gain it too. I checked with `jq` that every `formatVersion: 10` file in the tree gives every wall material a `toughness`: the 13 shipped levels, `defaults.json`, the v10 sample and both probe levels. The Javadoc is complete, but see N2. |
| `sim` | `WornWall`, `WorldView.wornWalls()`, `SimEvent.BrokeOff` (api); `Terrain`; `Walls` cut into pieces, with a growable grid; `Geometry.clipToBox`, `area`; `Combat` remembers the edge struck; `Mover.contactEdge`; `Waves` wears at a wave's start; `LevelRules` caps the squares; `World` wires it, sums the hulls and caches the view's list | Deterministic. No `Math`, hashing or new static state. Pieces are walked in index order, and an edge is added to the grid in the order in which pieces break, which is the same in every run. `Terrain.hash` adds nothing without pieces. The only way in is still `Simulation.step`. `Walls` built by `LevelRules` (`wear` false) judges whole walls, as the ADR says. See B1. |
| `client-core` | `WornMarks` (internal); `SceneBuilder`, `MapView` and `Radar` draw worn walls by their edges; `Particles`, `Dust` and `AutoZoom` meet `WornMarks.standing`; `GameView` sparks on `BrokeOff`; `EditorTexts` | Logic sits in a pure module, under `internal`. `Math` is allowed here. Its drawing constants `GRAIN` and `GRAIN_GAP` sit beside the module's other mark constants, as in part D. See B2 and N3. |
| `editor-core` | The help text in `FieldTexts` (`Unit.POINTS`) | No logic. The panel edits the record component generically. `Transforms` does not construct `Material`, so scaling keeps the toughness (`TransformTest`). |
| `client-gdx` | Only test sources: a probe level, `RenderProbe.renderWorn`, `GameRenderTest` | Still thin. No main code changed. |
| `ai` | Only the test `AlteredView` | Bots read `walls()` as built, as the ADR says (part H). No main code in `ai` calls `wornWalls`. |
| `lab` | Three measurements in `WorldScene` | A tool, outside the game. |
| `session`, `desktop`, build, `archtest` | Unchanged | No file under `archtest/`, `build-logic/` or any `*.gradle.kts` is in the diff. No rule is turned off or weakened. `moduler.md` needs no change, because no dependency was added. |

## Findings

### B1 (Brist): a square that cuts a concave wall into two parts loses the edge between them and the square beside it

**What.** `Walls.cut` treats each edge of a clipped piece by the one point just off its middle (`sim/.../internal/Walls.java:338-371`).

- Suppose the wall's part in a square is two separate regions, for example the two prongs either side of a notch narrower than 16 e. `Geometry.clipToBox` then returns one outline joined along the square's side (as its Javadoc says).
- The edge along that side then runs under the first prong, across the notch and under the second prong.
- If its middle lies in the notch, `inHere` is false and the whole edge is dropped (`:366`). That includes the parts under the prongs, which are real boundaries against the square beside it.
- If its middle lies under a prong, the whole edge is kept. Once the neighbour is gone, it closes the notch with a wall that is not there.

The ADR says only "an edge with no wall on either side; it is dropped" (`0116`, "A wall that wears is cut into pieces"). The code drops an edge that has wall on part of it.

**Run.** I wrote a probe in the scratchpad. It is compiled against `sim/build/classes`, and it uses `WallsTest`'s own U (`WallsTest.java`, `cutU`: a notch 8 e wide, x 36 to 44, from y 20 up). The probe is not in the repository.

- Square A is (32..48, 32..48). Its piece has six edges. The one along y 32, (32,32)→(48,32), is absent: its middle (40,32) is in the notch.
- Square B, (32..48, 16..32), is the piece below it. After `breakOff(B)`, A's only edges in play are the two notch sides x 36 and x 44. No edge lies under the prongs at y 32.
- `contains(34, 33)` is true, but `edgeCrosses(34,25 → 34,79)` is **false**. So a path from the hole goes 47 e up through standing wall and meets no edge. Only `(34,25 → 34,85)`, which reaches the U's top outline at y 80, crosses one.

`WallsTest.aWallThatWearsIsCutIntoPiecesWhoseEdgesInPlayAreItsOutline` passes because nothing is broken. `aPieceThatBreaksOff…` breaks the square at (72, 40), away from the notch.

**Consequence.** Suppose a level gives a toughness to a wall with a notch, a slot or prongs narrower than a square. That is ordinary cave drawing. When the piece beside such a square breaks:

- a shot or a beam passes through the wall;
- a ship or a stone enters solid wall. `contains` says it is inside, but `Mover` finds no edge.

The same dropped edges also cut corners off the piece outlines that `World.wornNow` rebuilds from its kept edges (`World.java:144`, starting points only). So `WornWall.pieces` is not "together, the part of the wall that is left" (`WornWall.java` Javadoc) for such a piece. The particles, the dust and the camera then meet a polygon that is wrong.

**Fix.** Split an edge along the square's side where the wall's outline crosses that side, and classify each part on its own. Alternatively, clip so that the two parts of a square stay separate. Then extend the `cutU` test: break the piece below the notch, and check that a path from the hole into either prong crosses an edge, and that none crosses the notch. That is a machine check of the rule.

### B2 (Brist): a wall that wears loses its material's marks in the picture

**What.**
- `SceneBuilder` now skips a wall that wears (`SceneBuilder.java:345-350`). `WornMarks.add` draws its edges in red or blue (`WornMarks.java:78-80`), but never calls `SceneBuilder.addSpringDots` (`:688`). A wall with `bounce > 1` that wears therefore loses the dotted edge that tells rubber from rock (`SceneBuilder.java:359-366`, FX_R07.06, `klar`).
- `GameView` throws a broken piece's sparks in `Palette.SOLID` always (`GameView.java:437-449`). `0116` ("The picture") says "Its sparks are hot in the wall's colour". For a wall with `damage > 1`, whose edges `WornMarks` draws red, they are blue.

**Consequence.** Take a springy, harmful wall that wears. It looks like an ordinary red wall, and its debris looks like rock. The ADR and the code disagree about the sparks. No test catches either: `WornMarksTest` and `GameViewTest` use the standard material.

**Fix.** Call `addSpringDots` on the edges in play of a worn wall whose bounce is above 1. Colour the burst from the wall's material: look up `BrokeOff.wall` among `view.walls()`, or let the event carry the colour's input. Alternatively, write in `0116` that a worn wall shows only its colour.

### N1 (Notering): the reason given for 16 e not being a tuning value is not backed by a decision

`Walls.WEAR_CELL = 16.0` (`Walls.java:39`) sets the size of every hole and whether a ship fits through one. `0116`'s question 2 asks the customer to judge it as play. The ADR keeps it in code because, among other reasons, "tuning format 9 is W9's and is not changed in W9b". I find no decision that says so:

- `0111` to `0115` do not mention the tuning format;
- `granssnitt.md`'s `TuningSet` row calls version 9 "W9's one version", but W9's gate has not passed;
- the plan's W9b section allows a new version with migration and sample.

The other argument, that it is a resolution fixed when `Walls` is built (it cannot be changed by `SetTuning` in play, as `CELL` cannot), is sound in itself. But CLAUDE.md says "Avstämningsvärden i datafiler". If the customer answers question 2 with another size, the change is a code change. **Suggestion:** drop the claim about tuning format 9, or cite where it is decided. State plainly that 16 e is the builder's choice of a constant, open to the customer.

### N2 (Notering): two Javadocs say less, or other, than the code

- `LevelV9ToV10`'s class Javadoc still says "Each field W9b adds is one line of `ADDED`" (`LevelV9ToV10.java:11`), and `ADDED`'s Javadoc says "A later part of W9b adds its field here". Part E's field is nested in each wall and is added by a separate loop (`:48-57`). The added sentence describes the loop. The first sentence is now wrong.
- `Simulations.check` (`Simulations.java:45-46`) says it refuses walls whose boxes cover "more squares of their pieces than are followed". It gives neither the number (16 384) nor the side (16 e). An editor author cannot learn the limit without reading `LevelRules.MAX_WEAR_SQUARES`, although the problem text names it. One clause fixes it.

### N3 (Notering): the client rebuilds the "same list" each frame

`WorldView.wornWalls()` promises "The same list is given until a piece breaks off, so that a picture of it can be kept until then", and `World` caches it (`World.java:1346-1351`). But `WornMarks.standing` builds a new `ArrayList` on every call (`WornMarks.java:46-61`). `Particles.update` and both `Dust` methods call it each frame, and so does `AutoZoom` for each ship.

So `WallIndex.use` must deep-compare every piece's `WallDef` and points to learn that nothing changed (`WallIndex.java:47-50`). `AutoZoom.distanceToNearestWall` measures every edge of every piece. At the cap of 16 384 squares that is tens of thousands of segments a frame for each pane.

It is correct, and `0116` lists the frame time as not checked. If it shows in the W9b frame-time run, keep the standing list in `WornMarks`, keyed on the identity of `view.wornWalls()`.

### N4 (Notering): the wear check splits the wormhole comment from its code

In `LevelRules.problems` the new block (`LevelRules.java:791-807`) is placed between the comment "What goes through a wormhole comes out at its pair's rim … (FX_R07.03.15)" (`:789-790`) and the wormhole code it describes (`:808` onward). That comment now sits above the wall check. Move the block above the comment.

### N5 (Notering): the reference image is not in the tree

`GameRenderTest.aWallThatWearsShowsTheHolesShotIntoItWithItsGrainAndDust` asserts `game-worn.png`, which is not in the commit or the tree (`find` gives nothing). `check` fails until the `golden` commit after `bildgranskare`. That is CLAUDE.md's order, as in part D (N4).

## What I checked and found in order

- **ADR and documents.** The ADR is in the same commit as the change to `api` and the format (FX_R18.25). `granssnitt.md` updates the rows for `SimEvent`, `WorldView`, the level format and `FormatVersion`, and adds a row for `WallDef.Material.toughness`, `WornWall`, `WorldView.wornWalls()` and `SimEvent.BrokeOff`. Apart from B1 and B2, what the ADR says matches the code:
  - a beam ending on a wall wears it (`Combat.java:232-235`);
  - a shot wears only when a wall was first (`first == wallFirst`, `:538`);
  - a blast wears every standing piece within `wave.damageReach` of its reach, unshaded, at the wave's start (`Terrain.blast`, `Waves.java:160-163`). This also covers a shield pulse, a mine, a mission's `explode` and a mother ship's end, which all start waves;
  - a contact wears by speed over `damage.wallThreshold` times `damage.wallFactor`, without the wall's own damage factor (`Terrain.hit`);
  - `Mover.contactEdge` is set just before the only `listener.contact` call (`Mover.java:341`);
  - a door edge has `pieceOf == -1` and is never worn;
  - the hulls are summed;
  - `wornWalls()` follows `walls()`'s order and index.
- **One version for the wave.** Level 10 holds both D's and E's fields. The migration refuses `toughness` in version 9, and a v9 sample and a block of v9 parts are read through it.
- **Backwards compatibility.** The three-factor `Material` constructor is kept with Javadoc (nine uses remain, in tests and the lab). `SimEvent` only gains a permitted record. `WorldView` gains an abstract method, as at earlier additions. Its only other implementation, `ai`'s test `AlteredView`, follows it.
- **Public Javadoc.** `WornWall`, its compact constructor, `wornWalls()`, `BrokeOff`, `Material`'s new constructor and `wears()` are all documented and readable without the implementation. N2 lists the exceptions.
- **Nothing in advance.** Every new api member and internal method is used:
  - `Terrain.hull(int)` only by tests, as an internal reader;
  - `Walls.piecesOf` and `edgesOf` by `World.wornNow`;
  - the `wear` flag by `World` (true) and `LevelRules` (false).
- **Data in code.** `WEAR_CELL` (see N1) and `MAX_WEAR_SQUARES`, a limit like the other `MOST_*`. The wear amounts are existing tuning values. The spark sizes scale existing `explosion.*` client values.
- **Searching the diff.** I looked for `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, `System.out`, threads and `@Disabled`. In main code they appear only in `client-core` (`Math`, allowed). Nothing in `session`, `client-core`, `client-gdx`, `desktop` or `ai` main code starts a thread, so the view's cache in `World` (`worn`, `wornAt`) is not read concurrently. It is not part of the state.
- **`./gradlew quick`** in the worktree: exit 0, `kravCheck: 414 requirements, 273 done, 366 cited by tests`, 2 min (partly from cache, so this says nothing about the 90 s limit).
- **B1** was run, as described, with a probe outside the repository. Everything else here is from reading.

## Not checked

- The lab's state sum `0x1e14f245d0ef8b0a`, which `0116` says is unchanged. I did not run `./gradlew labb`.
- That a test fails for each rule the ADR says was planted against.
- The frame time at the cap of 16 384 squares (see N3).
- How worn terrain plays or looks. That belongs to `flyglabb-domare`, `bildgranskare` and the W9b human check.

## Round 2

Reviewer: `arkitekturvakt`. Reviewed: commit `3cf62855` (detached worktree) against round 1's `1a713498`: the two commits `2154054e` and `3cf62855`, and the section "Reviews of part E" in `docs/adr/0116`. I also looked at `1523d242`, the `golden` commit that follows them on `w9b-e`.

### Verdict

No Hinder. One Brist, three Noteringar.

- **B2 is closed.** **B1 is closed for play**: what moves in the world meets the edges correctly, and I ran this. One consequence that round 1 named under B1 is still open, in what the view gives the client. That is **R2-B1**.
- N1, N2 and N4 are answered. N5 is answered by `1523d242`. N3 is left, as the ADR says.
- The new code keeps the rules:
  - `Walls.split`, `Landing.groundIsGone` and the client's colour and spring dots are all under `internal`;
  - no `api` type changed, only the Javadoc of `Simulations.check`, and the ADR is in the same commit;
  - `sim` uses `StrictMath` and lists and has no new static state;
  - no build file, `archtest` rule or `@Disabled` is in the diff.

### Round 1 findings, one by one

| Round 1 | Answer | State |
|---|---|---|
| **B1** the cut along a square's side | `Walls.cut` now splits an edge along a square's side where the wall's outline meets the side's line, and judges each stretch on its own (`Walls.java:333-343`, `split` at `:397-437`). There are two new tests: `WallsTest.aPieceUnderANarrowNotchBreaksOff…` and `roughRoundWalls…` (40 seeds, judged by a ray's crossings). The ADR has a new paragraph, "A piece is cut along the squares' lines…". | **Closed for play.** I reran round 1's probe against `3cf62855` (in the scratchpad, not in the repository). With the `cutU` notch (x 36..44) and the piece below it broken off, `edgeCrosses(34,25→34,79)` and `(46,25→46,79)` are now **true**, and the path up the notch `(40,…)` crosses nothing. I also tried a notch whose square-side middle lies under a prong (x 42..46), which the old code would have closed: both prongs are closed and the notch is open. A notch along x, which tests a vertical side, gives the same result. **Still open:** the piece outlines in the view. See R2-B1. |
| **B2** a worn wall's spring dots and spark colour | `WornMarks.addEdges` draws the game's edges in the material's colour and dots springy edges (`WornMarks.java:98-127`, dots `:129-166`). The map and the radar call the four-argument `addEdges`, which draws in `Palette.SOLID` without dots, as they draw every other wall (`MapView.java:80`, `Radar.java:246`). `GameView` colours the sparks by `WornMarks.colour(view, piece.wall())` (`GameView.java:449`). `BrokeOff.wall` is the wall's id, unique within the level by `LevelChecks.java:136`. The ADR's "The picture" says all three. | **Closed.** The test `WornMarksTest.aWallThatWearsKeepsItsMaterialsMarksInTheGameAndOneColourOnTheMapAndRadar` holds it, and it passes when rerun. The spacing of the dots is right: `CameraState.zoom` is pixels per e, so `SPRING_GAP * scale / zoom` (`WornMarks.java:186`) is the screen gap in world units. See R2-N1 for how the code is split. |
| **N1** 16 e and tuning format 9 | Reworded (`0116`, "16 e is a resolution…"). It now says no part of W9b changed tuning format 9, which is true (`FormatVersion.TUNING = 9`), and that a tuning value would cost a version 10 for one number. | Answered. It is still the builder's choice and open to the customer through question 2, as the ADR says. |
| **N2** two Javadocs | `LevelV9ToV10` now separates the level's fields in `ADDED` from the wall material's field given by hand (`LevelV9ToV10.java:9-17`). `Simulations.check` names "16 384 squares of 16 e" (`Simulations.java:45-47`). | Answered. |
| **N3** the client rebuilds the list each frame | Left; the frame time is in "Not checked", with the flight lab's measurements of the simulation. | As recorded. |
| **N4** the wormhole comment | Moved below the wear check (`LevelRules.java:807-808`). | Answered. |
| **N5** the reference image | `1523d242` adds only `game-worn.png` (type `golden`). Its probe level's worn wall has the standard material, so B2's change does not alter it. | Answered, in the commit after the one reviewed. |

### Findings

#### R2-B1 (Brist): the view's pieces still cover a notch where a square holds two slivers

**What.** `World.wornNow` builds each standing piece's polygon from the start points of the piece's own edges (`World.java:141-152`). Since the split, an edge stretch over open ground along a square's side is dropped and never stored (`Walls.java:381-384`). The start points therefore skip the stretch's ends. For a square holding two prongs, the polygon jumps straight across the notch.

**Run.** I wrote a probe in the scratchpad against `sim/build/classes`. For `cutU`'s piece at (40, 40):
- the rebuilt outline has area **192**, while the wall in that square is 128;
- `inPolygon(outline, 40, 40)`, a point in the notch, is **true**.

With the notch at x 42..46, the area is 224 against 192, and the notch point is again inside.

**Why it matters.**
- `WornWall.pieces` promises "together, the part of the wall that is left" (`WornWall.java:13-14`, `api`). For such a square, it holds air.
- `WornMarks.standing` hands these polygons to `Particles` (`:323`), both `Dust` methods (`:83`, `:148`) and `AutoZoom` (`:176`). So sparks and star dust bounce off empty space in a narrow notch, and the camera keeps clear of it. This happens from the first frame, before any piece breaks, because every piece is listed while it stands.
- The grain dot is the mean of the polygon's corners (`WornMarks.java:190-206`), so it can sit in the notch.
- Round 1's B1 named this consequence ("cut corners off the piece outlines that `World.wornNow` rebuilds"). The ADR records arkitektur B1 as "Answered there", but the split only fixes the edges. The simulation is not affected: `contains` uses the wall's polygon and the piece's square.

**Fix.** Keep the clipped outline that `Walls.cut` already has for each piece (`outlines`, `Walls.java:307-317`), and give that to the view. Its connector along the square's side has no width, so even–odd tests and the area come out right. Alternatively, rebuild the outline from all stretches, the dropped ones included. Then add a test on `cutU`: the pieces' areas sum to the wall's area, and no piece contains a point in the notch. That is the machine check of the Javadoc's promise.

#### R2-N1 (Notering): the material's marks are split across two classes, and the dot is drawn in two places

- The colour rule of FX_R07.06 now lives in `WornMarks.colour(Material)` (`WornMarks.java:68-70`), and `SceneBuilder` calls it for every wall that does not wear (`SceneBuilder.java:362`). The spring dots of a wall that does not wear stay in `SceneBuilder` (`:684-716`).
- The look of a spring dot (radius `2 * scale`, `Palette.SOLID`, strength 0.8) is written twice: `SceneBuilder.java:709-714` and `WornMarks.java:159-164`.
- `SceneBuilder`'s new private per-edge `addSpringDots` (`:700-716`) has only the one caller it was split out for. `WornMarks` does not use it, because it places dots on world steps.

All of this is correct and within `internal`. But a change to how a springy or harmful wall looks now has to be made in two places. **Suggestion:** move the material's marks (colour and one dot) into one small place that both use, or let `SceneBuilder` own `colour` and a `springDot(x, y, scale)` that `WornMarks` calls.

#### R2-N2 (Notering): the falling test does not hold that a ship on intact ground stays landed

`Landing.groundIsGone` (`Landing.java:30-43`) is asked for every ship landed on a wall once any piece is gone. Whether a landed ship stays put depends on `GROUND_REACH` = 1 e (`:43`) being wider than the gap `Mover` leaves at touch-down. `WornWallTest.aShipLandedOnAPieceThatBreaksOffFalls` (`:249-271`) asserts only that player 1 falls. Player 2 sits on the standard shelf in the same match.

I ran the test's level in a probe: player 2 stays landed for all 60 steps after both breaks. So the rule holds today, but nothing in the tree says so. **Suggestion:** assert `ship(1).landed()` at the end of that test. It is one line, and it catches a `GROUND_REACH` too small, or a change in `Mover`, that would make every landed ship hop once a wall has worn.

`GROUND_REACH` itself is a contact tolerance, like `Mover.CRUSH_DEPTH` (`Mover.java:49`), not a value to tune play by, and the ADR states it ("within 1 e of its radius"). It is declared below the method that uses it. Other files differ on where constants go, so I do not count that as a finding.

#### R2-N3 (Notering): a cut along a square's side can be found twice in `split`

In `Walls.split`, an outline vertex on the side's line is counted once as `pa == line`. The segment ending at it is skipped because `(pa-line)*(qa-line)` is 0, so the vertex is not counted twice. A segment lying along the line adds its start only. Duplicate cuts are removed by `end != start` (`Walls.java:430`), and stretches under 1e-9 e by the existing guard (`:350`). I found no error.

The cut's `at` is computed by a formula of its own and may differ in the last bits from the vertex `clipToBox` made at the same crossing. That leaves a stretch of nearly zero length, which the 1e-9 guard drops. The ADR already lists, under "Not checked", that the lab's cross-platform sum flies no wall that wears. This arithmetic is part of that, and it is deterministic on one platform (`StrictMath`, sorting by value). This is only a note on where to look if the rough-wall test ever fails on another platform.

### What I checked

- **Diff.** `git diff 1a713498 3cf62855`: 19 files. Main code changed in `GameView`, `SceneBuilder` and `WornMarks` (client-core, internal), `LevelV9ToV10` (format, internal), `Simulations` (sim api, Javadoc only), and `Landing`, `LevelRules`, `Walls` and `World` (sim, internal). Both commits touch `docs/adr/0116`. No `api` signature changed, so `granssnitt.md` needs no change, and its rows for part E still describe the code.
- **Determinism.** `Walls.split` uses `StrictMath`, an `ArrayList<Double>` sorted by value, and no hashing or static state. `Landing.scratch` is a buffer, not state, and is sized to the final `Walls.edgeCount` (`Walls.java:44`), which matches the Javadoc of `edgeWithin` (`:604`). `groundIsGone` is gated on `goneCount() > 0`, so a level with no worn piece steps as before.
- **Tuning in data.** The only new number in `sim` is `GROUND_REACH` (see R2-N2). In `client-core`, `SPRING_GAP` is the existing constant, now package-private.
- **Nothing ahead of need.** Every new method has a caller. See R2-N1 for `SceneBuilder`'s private overload.
- **The ADR against the code.**
  - "A piece is cut along the squares' lines…" matches `Walls.java:333-343`.
  - "A ship landed on a wall falls…" matches `Landing.java:30-43` and `World.java:550-552`.
  - "The picture" matches `WornMarks` and `GameView:449`.
  - The test list matches the tests in the tree.
  - "Reviews of part E" records the answers. For arkitektur B1 it overstates them; see R2-B1.
- **Runs.**
  - `./gradlew quick` in the worktree: exit 0, `kravCheck: 414 requirements, 273 done, 366 cited by tests`.
  - `:sim:test` (`WallsTest` 9, `WornWallTest` 12) and `:client-core:test` (`WornMarksTest` 2, `GameViewTest` 55) with `--rerun`: all pass.
  - Three probes in the scratchpad, none in the repository: round 1's B1 case and two variants of it (all pass), the piece outline (R2-B1), and the landed ship on the shelf (R2-N2).

### Not checked

- `./gradlew labb` and the lab's sum after `3cf62855`. The flight lab's report says it is unchanged.
- The frame time near the cap (round 1 N3).
- How the dots and sparks look on screen. That belongs to `bildgranskare` and the W9b human check.
