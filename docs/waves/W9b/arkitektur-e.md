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
