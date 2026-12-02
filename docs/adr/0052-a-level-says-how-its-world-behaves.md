# 0052 A level says how its world behaves

**Status:** in force. 2026-12-01. Wave W5. Changes `LevelDef` in `format.api` and the level format, from version 4 to 5, and the tuning format, from version 4 to 5. Written in English at the customer's request.

## Context

FX_R07.01 asks that a level states its size, its edge, global gravity, global drag, its fuel, the modes it allows and what gravity is for. FX_R07.05 asks for three kinds of edge, FX_R04.16 for drag per level (and per zone), FX_R03.09 for unlimited, plenty or scarce fuel, FX_R03.15 for an engine that burns fuel, and FX_R08.07 for a closest and a farthest view per level. A level of format 4 had only its size and a uniform pull. Its edge did nothing, and the shipped levels drew their own frames. The engine burnt no fuel; only the afterburner did.

## Decisions

- **Level format 5** adds `description`, `builder`, `edge`, `drag`, `fuel`, `modes`, `gravityRole`, `minView` and `maxView`. The checks name a wrong one: edge, fuel and role from fixed lists; drag from 0 up to below 1; at least one mode from the modes the game knows (`duel`, `race`); a closest view above 0 and no farther than the farthest. `LevelDef` keeps a constructor with the fields of format 4.
- **The migration from version 4** gives the following, and a file of version 4 that already has one of these fields is refused. The sample in version 4 is `format/src/test/resources/levels/v4/minimal.json`:
  - no description or builder, a wall at the edge, no drag and a full tank;
  - the duel, no stated role for gravity;
  - the camera's limits as they were (160 and 2,400 e).
- **The edge (`Edges`, `World`):**
  - `wall`: four walls 200 e thick just outside the field. They are walls like any other, seen and hit as such, named `kant-nere`, `kant-uppe`, `kant-vänster` and `kant-höger`. A level's own walls may not use the prefix `kant-`.
  - `wrap`: what leaves the field on one side comes in on the other: ships, loose objects and shots. Gravity and contact do not reach across the seam.
  - `soft`: beyond the edge, a pull back grows with the distance, `edge.softPush` (2 e/s² per e), on ships and loose objects. The warning to the player is the client's and comes with the next change.
- **Drag** takes the share `1 − e^(−drag·dt)` of the speed of every ship in flight, loose object and shot each step. With no drag and no soft edge the pass does nothing at all, so a velocity of −0 stays −0 and old state sums hold.
- **Fuel:**
  - The engine burns `fuel.engineRate` (1 per second at full gas, and the same for the brake) when the rule set uses fuel and the level's fuel is not `unlimited`. So does the afterburner, as before.
  - A dry engine gives no push and no exhaust.
  - `scarce` fills the tank to `fuel.scarceShare` (0.3) of the class's tank, at the start and when the ship comes back.
  - Tests build their levels with unlimited fuel unless they test fuel, so that the engine's force over the mass stays what they expect.
- **Tuning format 5** adds `fuel.engineRate`, `fuel.scarceShare` and `edge.softPush`; a file of version 4 gets them with the shipped values. Version 5 grows while W5 is built and is fixed at its gate.
- **The shipped levels** are of version 5. Each duel level states what gravity is for (sling for the twins and the moon ring, an obstacle in the cave) and has a short description. All keep a wall at the edge, no drag and a full tank.

## Consequences

- **Reference sums change:** the simulation's (`DeterminismTest`, `0xa018737b97a8704e`) because the sum covers every tuning value, and the duel's (`MatchDeterminismTest`, `0xe3dee8b26db49c13`) because the engine now burns fuel as well. The flight lab's version 1 recording sample ends in a new state for the same reason, and its end line is recorded anew.
- **A ship can run dry in a duel:** 100 seconds of full gas empties the fighter's tank. Pads to refuel on come with the next changes of W5. Until then a long duel can leave a ship without an engine.
- **Not yet in the client:** the warning beyond a soft edge, the camera's limits per level, a seam for a wrapping edge, and offering only the modes a level allows. Until they come, FX_R07.01, FX_R07.05 and FX_R08.07 are in progress.

## Addendum, 2026-12-01: the client's part

- **The camera's limits come from the level:** in a duel the camera comes no closer than the level's `minView` and goes by itself no farther than its `maxView`; the full-zoom key shows `maxView`. The flight lab keeps the tuning values, so that they can still be tuned there. That a body which does not fit is shown by the radar (the rest of FX_R08.07) is not done.
- **Beyond a soft edge** the player's display says "Utanför banan – vänd tillbaka" until the ship is back in the field.
- **Only levels whose modes include the duel are offered for a duel** (FX_R09.02). The game's list of shipped levels is `GameData.LEVELS`; the duel's are those of them that name it.

## Addendum, 2026-12-02: numbers the game cannot hold (W5 gate, architecture D1)

The gate's architecture review found that format 5 accepted sizes and numbers the simulation cannot hold. An own level with `"width": 1e999` stopped the game from starting. A width of `1e20` typed in the editor crashed the program. A width of `1e9` ran the memory out. Refusing such values after format 5 is frozen would need format 6, so they are refused now:

- **Every file the game reads** (`JsonCodec`) refuses a number that no double can hold, such as `1e999`. A reader would otherwise take it as an infinity. The refusal names the field by its path, for example `walls[3].points[0].x`. It applies to every kind of file, not only levels.
- **A level's field** is at most **200,000 e wide and high**, which is twice the largest shipped level (Solvinden is 100,000 × 20,000 e). The simulation keeps a grid over the field, and a larger field would not fit in memory. The value is the builder's choice, and a question for the customer.
- **Every number of a level must be a number** (`LevelChecks.structure`). A file cannot hold anything else, but a level made in memory can.
- **`Simulations.check`** runs the format's check first. A malformed level is then listed as the format's one problem, instead of throwing from deep in the simulation (`IndexOutOfBoundsException`, `NegativeArraySizeException` or running out of memory). Its promise, "a list of problems", now holds for any level.
- **An own level whose reading throws anything** is a broken file: it is named in the main menu and logged, and the game goes on without it (`GameFlow.loadOwnLevels`, FX_R19.05).

**Shown by tests:**

- **`NumbersTest` (format):**
  - every number field of every shipped file, replaced in turn by `1e999`, is refused, and the field is named;
  - a field above 200,000 e is refused, while 200,000 e is read;
  - a NaN corner made in memory is refused and named.
- **`ExtremeNumbersTest` (editor-core):** sets every numeric field of the level and of each kind of object to `±1e20`, `1e9`, `0` and `−1` (whole-number fields to their extremes) in the editor: every field with every value, in a shuffled order whose seed a failure prints. Each value is either refused by the edit, or the editor's check, its physics aids and the simulation's checks answer within 3 s and throw nothing they do not promise.
- **In `client-core`:**
  - own levels with a width of `1e999` and of `1e9` are named in the menu and not offered;
  - an own level whose reading throws is named, and the game opens;
  - a width of `1e20`, `1e9` or 200,001 typed in the editor is listed as a problem, and the canvas, the map and the readings still answer.

**What was not done.** The reviewer also proposed letting the editor's check and aids catch any exception and show it in the status line. That was not done: after the fix nothing known reaches such a catch, and the sweep above guards the cause. A catch with nothing to catch would hide the next fault rather than show it.

**One test changed its world.** `CannonTest.aShotLeavesAShipThatIsAtTheHardCap` flew in a field of 1,000,000 × 100,000 e, so it now flies in one of 200,000 × 100,000 e. The ship covers about 11,000 e there. Two test levels in `client-core` the format would refuse (a zone with a current and no drag, a wall and a body with the same id) are made well formed.

## Addendum, 2026-12-02: a wrapping edge must not lead into a wall (W5 gate, flight lab H1)

The flight lab review found a level whose edge wraps, with a cave floor along its bottom edge. A fighter that flew out at the top came in 204.5 e deep inside the floor. A stone did the same and stayed inside for the whole run. Contact pushes an object out of a wall only when it is near a wall's edge, not deep inside, so FX_R04.19 broke.

**The simulation's check now refuses such a level** (`LevelRules`, which the game and the editor both use). Where the edge wraps, each place along a seam must be as open on one side as on the other, for an object of the ship's radius and of each loose object's radius. Places are tried half a radius apart. The first place on each side is named, for example "a ship: what leaves through the top at x = 0 comes in inside a wall at the bottom".

A shaft whose walls go on across the seam passes. So does any level whose edge does not wrap. No shipped level is refused: Brunnen wraps, and its walls pass.

**Not covered:** shots, which are smaller than ships. A shot that wraps into a wall is not checked.

## Addendum, 2026-12-02: the predicted path knows the level's world (W5 gate, flight lab B2)

The predicted path (`WorldView.predictPath`, FX_R04.21) followed gravity alone. Over its 6 s it was off by up to 2,296 e on Solvinden and 1,123 e on Kanalen. A fighter at rest at a gate in a current was shown a dot, but it drifted 1,180–4,778 e.

**It now does, step by step, what the simulation does to a ship after it has moved:** the level's drag, a soft edge's pull, the zones' drag toward their current, and then the wrap. A test compares the prediction with the path flown on a level of each kind, to a millionth of an e. Walls are still not considered. The editor's probe uses the same prediction and keeps the level's drag and edge, so it follows them too. `WorldView.predictPath`'s Javadoc says so; its signature is unchanged.

## Addendum, 2026-12-02 (later): every number bounded, and a quick seam check (W5 gate, architecture round 2, D3 and D4)

The second architecture review found two gaps the first fix left:

- **D3: a number whose square overflows.** A wall corner or a pad's width at about 1e155 passed both the format and the check, because it is a number. The ships then ended at NaN. In the game's editor, a pad width of 1e155 gave "Inga fel."; test play then crashed the program.
- **D4: a slow seam check.** On a 200,000 e wrapping level, the seam check asked every wall at every place, once for each size of loose object. With 50 walls and five sizes it took 15.7 s, on the editor's thread.

**Decisions:**

- **No number in a level may exceed 1,000,000 either way** (`LevelChecks`), in the same walk that refuses a number that is no number. This is ten times the largest number in any shipped level. Whole numbers are bounded too. The walk runs last, so a field's own check names it first where it has one. It names an entry of a list by its id, as the other checks do.
- **The seam check asks the wall grid** for the edges near a place. It asks whether the place is inside a wall only where an edge has come near. Between two places less than a radius apart with no edge near either, no edge can lie, so both are inside or both outside. *Corrected in the third round:* a case of 50 walls and loose objects of 5–25 e took 0.13 s, but the reviewer's case, with objects of 0.5–2 e, still took 2.6 s; the addendum below finishes it.

**Shown by tests:**

- every number of every shipped level, set in turn to `1e155` and to `-1,000,001`, is refused, naming the field or its entry;
- the editor's sweep tries `±1e155` too, and plays half a second of every level the checks accept, every ship at full gas and firing; no ship may end at NaN;
- the reviewer's slow case is checked within 2 s and still finds a floor along the seam;
- two walls that overlap the seam in part are each found.

## Addendum, 2026-12-02 (fourth): the edge holds back a wrap into a wall (W5 gate, flight lab round 2, D1 and D4)

The flight lab's second round fooled the seam check with a ceiling 6.5–12 e below a wrapping edge. Looking one radius in from the edge, the check saw that place closed on both sides. A ship or stone in the thin band above the ceiling still crossed the edge and came in deep inside the floor, where it stayed.

- **The simulation now refuses such a wrap itself.** An object, ship or loose object, that would come in inside or touching a wall is held at the edge on its own side, and its velocity across the edge is turned back. So FX_R04.19 holds in the step, not only by the level's check. The check still names the places it can see, so that the builder fixes the level. The test lets a stone rise across the edge above such a ceiling; it stays on its side and turns back. Shots are not held: a shot that wraps into a wall ends there, as at any wall.
- **A predicted path that wraps is drawn in pieces** (D4). A step longer than half the field is the wrap, not a flight across it, and is not drawn. This holds in the game, the flight lab and the editor's probe.

## Addendum, 2026-12-02 (third round): small numbers, long edges, small objects (W5 gate, architecture round 3, D6, D7, D4)

The third architecture round found the same kind of gap at the small end, a way to fill the wall grid, and the rest of the slow seam check:

- **D6: a number too small to divide by.** An orbit's period or a loose object's mass of `5e-324` passed both checks, and the ships ended at NaN. **Now a level's number must be 0, or at least 0.000001 either way.** The smallest number in a shipped level is 0.05. The reader also no longer cuts a fraction given for a whole number to its whole part: `"team": 5e-324` used to be read as team 0.
- **D7: the wall grid could exhaust memory.** An edge was listed in every grid cell of its bounding box. One wall of 400 corners zigzagging across a 200,000 e field, within every bound of the format, made each edge fill the whole grid: `Simulations.check` ran out of memory, and as an own level it stopped the game from starting. **Now an edge is listed only in the cells it passes through.** An edge within reach of an object has its nearest point inside the object's box, in a cell the edge passes through, so queries find what they found before. The state sums are unchanged. The zigzag wall is checked in 0.06 s.
- **D4, the rest: small objects.** The seam check carried "inside" from one place to the next only when the places were less than the object's radius apart. Objects of 1 e or less therefore asked every wall at every place. **Now it carries "inside" unless a wall edge crosses the step between the two places**, asked of the grid, whatever the object's size. The reviewer's slowest case is now 1,000 walls with objects of 0.5–25 e, checked in 0.29 s against a 2 s limit. With the full scan put back, the test fails.

**Shown by tests:**

- every number of every shipped level, set in turn to `1000001`, `5e-324` and `1e-307`, is refused, naming the field;
- the zigzag wall is checked within 5 s;
- an object of radius 1 is judged along the whole seam, also where it passes in and out of walls.

Planted faults against each new guard are caught: the bound of whole numbers, the small bound, a fraction cut to a whole number, a grid that lists each edge across whole columns, a carry across a crossing, and a full scan.

## Addendum, 2026-12-02 (sixth): the editor's tools round to zero (W5 gate, architecture round 4, D8)

The small bound of the third round refused numbers the editor's own tools compute. A wall drawn straight up from (0, 0) with snapping on had a corner at x = 6.1e-14; a quarter turn left 6e-16 in a velocity and 9e-15 in a corner. The editor then listed an error, and saving was refused.

- **The editor rounds what its tools compute** to zero where it lies closer to zero than the format allows. This covers the snapped corner, the move, turn, scale and mirror, and the orbit's placement. The rule is `editorcore.api.Snapping.tidy`, which reads `LevelChecks.SMALLEST_NUMBER`; that bound is now public, so the two cannot drift apart. What the builder types is not rounded, so a typed `5e-324` is still listed as an error.
- **The stricter reading of whole numbers** of the third round applies to every kind of file, not only levels. A fraction in a whole-number field, `lives: 3.5` or `3.0` alike, is refused where it used to be cut. No shipped file held one. `0064`'s weapon row says so.

**Shown by a test:** the reviewer's three cases come out as exact zeros, and the level is saved. A planted fault that turns the rounding off is caught. A format test also refuses `9e-7`, so a weakened small bound is caught as well.

**Left as notes** (`arkitektur-runda-4.md`):

- N20: the seam carry can be wrong at a rounding step when an edge runs along the seam line. The simulation holds back any wrap into a wall since `2f9d492`.
- N21: the grid's rounding margin and the query box of `edgeCrosses` are shown only by the reviewer's random probes, not by a test.
- N23: a very large own level, 5 MB, can still exhaust memory or stall the check.
- N24: the gate's room, `3 * radius + 1`, restates the push distance of `Respawns` without being tied to it.
