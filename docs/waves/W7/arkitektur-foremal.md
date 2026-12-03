# W7, doors, cargo, the tether and objects put back: architecture review

Reviewer: `arkitekturvakt`, 2026-12-03. Commits `1ebb86c..d68af2d`:

- `9411803`: doors.
- `fd4079a`: anchored objects and objects that are put back.
- `3f6d67e`: cargo and the tether.
- `bc648a6`: Deliver, "delivered" and cargo in "has".
- `b9fd414`: the chaos run.
- `d68af2d`: the flight lab's tether scene.

I checked them against `docs/adr/0068` and its addenda, `docs/arkitektur/granssnitt.md`, `docs/arkitektur/moduler.md` and `CLAUDE.md`. I read the code and ran the probes listed below in a copy made with `git archive HEAD`, outside the repository. I changed no file except this report.

## State per module

- **format:**
  - `DoorDef` and `CargoDef` are new in `api`, with Javadoc on every component. `LevelDef.doors`/`cargo`, `FreeBodyDef` and `ContainerDef` `anchored`/`resets`, and `MissionDef` `deliver`/`delivered`/`maxDamage` come last, and the old constructors are kept.
  - The tuning format goes to 7 with `TuningV6ToV7` and a version-6 sample (`format/src/test/resources/data/v6/tuning.json`).
  - `LevelChecks.finite` and `MissionChecks.numbers` walk every record by reflection, so the new numbers are bounded to ±1,000,000 and must be 0 or at least 0.000001.
  - The level format stays at 6 and grows in place. ADR 0068 says so, but a W6-era file is now refused (note 3).
  - **In order, with notes.**
- **sim:**
  - All new logic is in `internal`: `Doors`, `Resets`, `Tethers`, and the changes in `Walls`, `FreeBodies`, `LooseCollisions`, `Mission`, `LevelRules`, `MissionRules` and `World`. I found no `Math`, `Random`, hash collection, `Set.of`/`Map.of`, thread, clock or non-final static field in them.
  - The new state is in the sum: a door's `out` and `closing` (`Doors.hash`), `waiting` and `home` (`Resets.hash`), `towing`, `held` and `tetheredBy` once a tether key has been pressed (`Tethers.hash`), a cargo's kind and fragility (`FreeBodies.hash`), and `Mission.delivered`.
  - Each of these sums adds nothing when its feature is absent. I confirmed that leaving the five new tuning names out gives back the old reference sums (below).
  - **Two defects:**
    - A cargo's knock damage can be lost, or be given to another object.
    - The door grid brings back W5's D7 in `Simulations.create`.
- **client-core:**
  - `CargoMarks` and `DoorMarks` only draw from `WorldView`. `Action.TETHER` maps to the reserved `BUTTON_TETHER`, and the editor gets two tools.
  - No game rule is decided in the client. `DoorState` and `TetherState` are immutable records.
  - **In order.** One drawing gap is in note 6.
- **editor-core:** Doors and cargo are placed, moved and scaled in `internal`. `ObjectKind` gains `DOOR` and `CARGO` at the end. **In order.** `moduler.md` is behind (note 10).
- **ai, session, client-gdx, desktop, build, archtest:**
  - Only test files and test resources changed. The changes are `AlteredView`, the reference sums, and the version-1 replay sample.
  - No build file, rule or hook changed. No rule is turned off or weakened.

## Findings

### Hinder

None.

### Brist

1. **A cargo's knock damage is lost, or given to another object, when an impact destroys an object in the same step.**
   - Where: `sim/.../internal/LooseCollisions.java:111–125`.
   - What goes wrong:
     - The impact loop calls `combat.hurtObject`, which can `setOff` → `free.remove(f)`. That moves the last object into slot `f`.
     - The knock loop then reads `knocks[f]` by the old indices. `knocks` is not moved with `FreeBodies.remove` (`FreeBodies.java:267–291` moves every per-object array except this one, which lives in `LooseCollisions`).
     - The comment at line 111 describes the very hazard that the second loop runs into.
   - Checked (probe `ProbeW7Test.cargoKnockAndImpactInOneStep`). The level was `CargoTest`'s: a cargo of fragility 1 drops 100 e onto a floor under 200 e/s². I added an asteroid, `freeBodies[0]`, that falls the same 100 e onto an anchored stone. Both hit at tick 119.
     - With the asteroid indestructible (hull 0), the cargo's hull ends at 40.0, as `CargoTest` expects.
     - With hull 1, the asteroid is destroyed at tick 119 and the cargo's hull stays at **100.0**. The cargo moved into slot 0 and read the asteroid's `knocks[0] = 0`.
     - I tried four start offsets, and all gave the same result.
   - The other path, read from the code and not run: if the knocked cargo itself breaks on an impact, the object moved into its slot takes the cargo's knock times its own fragility. That object may be a container, which then blows up.
   - Why it matters:
     - Damage ends up on the wrong object, though the run is still deterministic (no state-sum gap: `knocks` is scratch for one step).
     - It can let a Deliver goal pass with too much damage, or fail a goal that should pass (FX_R10.02.04, FX_R07.03.12).
   - Fix: hurt each object's impact and knock in one downward loop. Read `knocks[f]` before the impact, and apply it only if slot `f` still holds the same object. Another way is to move `knocks` with `remove`.
   - Rule to add: this probe as a test. A cargo knocked in the same step as a lower-index asteroid is destroyed by impact keeps its knock damage. A second case: a cargo broken by impact while knocked does not pass the knock on.

2. **Doors bring back W5's D7: every door's four edges are listed in every grid cell of its bounding box, so `Simulations.create` runs out of memory on a level that `Simulations.check` accepts.**
   - Where:
     - `sim/.../internal/Walls.java:120–141` lists the door edges by the box.
     - `World.java:215` uses it.
     - The class's own Javadoc (`Walls.java:14`) gives the rule this breaks: "Listing an edge only where it passes, not in every cell of its bounding box … (architecture review W5, round 3, D7)".
   - What lets it through:
     - The check builds its walls with `Doors.placing` (`Doors.java:96`) as ordinary walls, so it never builds the box grid.
     - Nothing bounds the number of doors, and a door's width may be up to 1,000,000 e.
   - Checked (probe `ProbeW7Test.diagonalDoorsGridMemory`): a 200,000 e field with diagonal doors from near one corner to the other, at the test JVM's 536 MB heap.

     | Doors | `check` | `create` |
     |---|---|---|
     | 1 | `[]` | 247 ms, 22 MB retained |
     | 4 | `[]` | 344 ms, 52 MB |
     | 16 | `[]` | 1,115 ms, 169 MB |
     | 24 | `[]` | **`OutOfMemoryError` after 3.2 s** |
     | 32, 64 | (not printed) | **`OutOfMemoryError`** |

   - Why it matters:
     - Each such door is about 100 bytes of JSON.
     - An own level or a level passed between players (FX_R11.15) is listed as playable. Starting a match or test play on it ends in an `Error`, which no caller catches (W5 round 3 D7, ADR 0052 addendum).
     - `Simulations.create`'s contract is to throw only `IllegalArgumentException` when `check` finds problems.
   - Fix: list a door's edges in the cells that the closed slab's polygon covers, edges and inside, rather than its box. The moving end edge always lies inside the slab. An alternative is to bound door length × width, or the number of doors, in the format.
   - Rule to add:
     - Extend `LevelRulesTest.aWallOfLongSlantingEdgesAcrossTheLargestFieldIsCheckedWithoutFillingTheGrid` (`LevelRulesTest.java:283`). Let it also call `Simulations.create`, and add a case with field-wide diagonal doors and one with a field-wide door width, under the same time limit.
     - Better: a test on `Walls` that the total number of grid entries is at most a constant times (edges + Σ edge length / `CELL`).

### Notering

3. **Version 6 of the level format changed in place, so a file written by W6's build is now refused.**
   - Checked (probe `ProbeOldV6Test`): the W6-era sample from `1ebb86c` (`format/src/test/resources/levels/v6/minimal.json`), read by `Formats.readLevel` at HEAD, fails with "freeBodies[0].anchored: the field is missing".
   - The repository's sample was rewritten in place, so no sample of that shape is left.
   - ADR 0068 says that version 6 "is not frozen yet". The W6 gate has not been passed, so this is within the decision.
   - Two loose ends:
     - The ADR does not say what this means for anyone who saved a level with the W6 editor.
     - `LevelV5ToV6`'s Javadoc still says that version 6 "grows while wave W6 is built and is fixed at its gate" (`LevelV5ToV6.java:11`), while W7 grows it.
   - Suggestion: say it in ADR 0068, and fix the Javadoc. Or freeze version 6 at the W6 gate and give W7's fields a version 7 with a migration.

4. **`Simulations.check`'s Javadoc does not list the new refusals** (`sim/.../api/Simulations.java:15–33`):
   - a door end outside the field;
   - anything that starts where a door can come;
   - cargo inside a wall or a body;
   - an anchored loose object that starts with a velocity;
   - an anchored loose object or container in the path of a moving body.

   The interface is frozen, and its Javadoc is the list a caller reads.

5. **`Simulations.check` throws when its `TuningSet` lacks a name.**
   - Where: `LevelRules.java:284` calls `tuningSet.value(name)`, which throws `FormatException` for a missing name.
   - Checked (probe `ProbeTuningTest`): a set of the version-6 names, built in memory, gives `FormatException: tuning: missing tuning value 'tether.length'` from `check`.
   - Shipped callers read tuning through the format's migration, so none is affected. The mechanism dates from W1; this part only adds five names.
   - The contract says that `check(MatchSetup)` never throws.
   - Rule to add: the reflection test proposed in `arkitektur-uppdrag.md` (each `MatchSetup` component null in turn), extended with a `TuningSet` that lacks each name in turn.

6. **The tether's public description has two gaps.**
   - Across a wrapping seam, `TetherState.x/y` is the other end's real place.
     - The Javadoc (`TetherState.java:10`) does not say so.
     - `CargoMarks.addTether` (`CargoMarks.java:72–120`) draws a straight line between the two places.
     - Checked (probe `cargoAtWrapSeamTether`): a ship at x = 30 hooked a cargo at x = 3,990 across the seam of a 4,000 e field, 40 e away the short way. The view gives x = 3,990.
     - Read from the code, not looked at: the line is drawn across the whole field.
   - `SimEvent.TetherReleased` is sent only for a press or a break. When an end is destroyed, or the cargo is lost or put back, the tether ends in silence:
     - `Tethers.java:65–75`;
     - `free.remove` in `Resets.step`;
     - `Combat.setOff`.

     ADR 0068 says so, but the event's Javadoc (`SimEvent.java:388`) does not. A listener, such as a later sound, cannot learn of every let-go from the events.

7. **The anchored flag of a plain loose object is not in the state sum.**
   - Where: `FreeBodies.hash` adds `anchored` only for kinds other than `LOOSE` (`FreeBodies.java:333`, `:347`). Since W7, a loose object can be anchored.
   - The flag is fixed for each object and moves with it, so only two otherwise identical objects that swap places could hide a difference. This is a gap in completeness, not a known divergence.
   - Rule to add: a reflection test over `FreeBodies`' per-object arrays. It changes one value of one object and requires the sum to change, for each array. It would also catch the next array added.

8. **The mission's damage of a cargo depends on the tuning value being unchanged** (`Mission.java:386–393`).
   - `damage = tuning.cargoHull - free.hull[f]` uses today's `cargo.hull`, while the cargo's hull was set from the value when it was made.
   - A `Command.SetTuning("cargo.hull", …)` during a match would give a wrong damage. A mission takes commands like any match.
   - Storing each cargo's starting hull, or its damage, removes the coupling.

9. **`WorldView.tethers()` returns a mutable `ArrayList`** (`Tethers.java:255–256`).
   - The other lists of the view are unmodifiable: `pickups()` through `List.copyOf`, and `walls()`.
   - It is a fresh copy, so the client cannot reach the simulation through it. But the view is described as read-only snapshots.
   - Rule to add: a contract test in `sim` that every `List` that `WorldView` returns throws on `add`.

10. **`moduler.md` is behind for two modules.**
    - The `editor-core` row (line 30) does not name `ObjectKind.DOOR`/`CARGO`, or that a door's transform keeps its width.
    - The `lab` row (line 33) says "Elva scener". `Lab.java:20–32` has thirteen, and neither the objects scene nor the tether scene is named.

11. **Small things under FX_R18.11.**
    - The W6 constructor of `LevelDef` (`LevelDef.java:389`) is used only by tests. I removed it in the copy, and all production code compiled; `ai`'s `ComputerShipsTest` uses it.
    - `TetherScene` repeats its gravity 80 as a literal four times (`TetherScene.java:169, 183, 197, 224`). It has its own `DT = 1.0 / 120` (`:40`) instead of `SimConstants.TICK_SECONDS`. That is allowed in the lab, but one constant would keep the expected values tied to the scene.

## What I checked

- **Decision notes (FX_R18.25):**
  - Every commit that touches an `api` package or a file format changes `docs/adr/0068` in the same commit: `9411803`, `fd4079a`, `3f6d67e`, `bc648a6` and `d68af2d`.
  - `b9fd414` changes tests only.
  - `granssnitt.md` is updated in `9411803`, `fd4079a`, `3f6d67e` and `bc648a6`, and `moduler.md` in the first three. No module dependency is new.
- **Determinism:** I searched every changed production file in `sim`, `format` and `session` for:
  - `Math.`, `Random`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, `parallel`;
  - threads, the clock and non-final static fields;
  - `System.out`/`err`, `printStackTrace` and `hashCode`.

  The only hit is `Mission.java:1590` (`String.hashCode`), from `573104e`, which the earlier report judged. Other points:
  - Swap-removal keeps the order deterministic.
  - `Tethers.hook` breaks ties by index.
  - Wrap distance uses `StrictMath.rint`.
- **State sum:**
  - I read `Doors.hash`, `Resets.hash`, `Tethers.hash`, `FreeBodies.hash` and `Mission.hash`. The rest is scratch or recomputed each step: `Doors.moved`, `Tethers.tension`, `Resets.present` and `LooseCollisions.knocks`.
  - The door edges in `Walls` follow from `out`.
  - **Probe:** with the five new tuning names left out of `World.stateHash`, three tests passed: `DeterminismTest` with its old reference `0x65c6a854a2ff43c4`, `MatchDeterminismTest` with `0x766e050950472185`, and `ReplayTest` with the replay sample's old end `888995d5acb68770`. This confirms ADR 0068's claim that nothing else in a match changed.
- **`Simulations.check` never throwing (probe `checkNeverThrows`):**
  - I ran 14 levels. Each gave problems and none threw:
    - doors of zero length, of NaN width, with a null id, with an end outside the field, a millionth of an e long, over a spawn, and of speed 0;
    - cargo with a null id, of NaN mass, and inside a door;
    - an anchored stone with a velocity;
    - an anchored container that resets;
    - a door sharing a name with a cargo or a wall.
  - Two exceptions are noted above: the missing tuning name (note 5), and the memory of `create` (Brist 2).
- **Bounds:**
  - Doors, cargo and `maxDamage` go through the reflection walks.
  - The tether's stiffness and damping are capped by the reduced mass (`Tethers.java:206–209`). Its `tension` is divided by a `breakForce` above 0.
  - `tether.length`, `tether.stiffness`, `tether.breakForce` and `cargo.hull` must be above 0 (`Tuning.problem`).
- **The client and TickInput:**
  - The new client code reads `WorldView` and its records only.
  - `InputMapper` sets `BUTTON_TETHER`, and the replay writes the whole button mask (`Replay.java:126`).
  - Nothing outside `sim` can change the world except through `TickInput`.
- **Javadoc:** I read the Javadoc of every new public type and member. `quick` passes the build's Javadoc rule.
- **Build:**
  - `./gradlew quick` gives BUILD SUCCESSFUL. 83 of 85 tasks were up to date, so the wall time (4 s) says nothing about the 90 s limit.
  - The test results on disk show the new `sim` suites under 0.1 s each, and `MissionChaosTest` at 1.2 s.
- **Not checked:**
  - I did not run `check`, `labb` or the render tests, and I did not look at any picture.
  - How the doors, the cargo and the tether look and feel is for the image review and the play test.
  - I did not run the forty long chaos seeds.
