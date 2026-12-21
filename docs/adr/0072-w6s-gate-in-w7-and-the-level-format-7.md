# 0072 W6's gate brought into W7, and the level format 7

**Status:** in force. 2026-12-03. Wave W7. Written in English at the customer's request. This note records the merge of W6's gate commit (`4c7f4c2`) into W7 (`eb78675`). The level format 7 that `0069` asks for is its addendum of the same day.

## Context

W7 branched from W6 before W6's gate. W6 then fixed what its gate's reviews found (`docs/waves/W6/grindrapport.md`) and froze what `0069` lists. Among the fixes: a ship coming in pushes into room; a player stranded dry in the Waves comes back; the bots' fixes; mines laid behind their motion; a turret leads for drag; every reader refuses a null and names it (`JsonCodec`, `NullsTest`); unreadable bytes are refused; both checks name a null level field and a missing tuning value and never throw; and the check judges a place against the walls of play, built in one place (`Edges.inPlay`). W7 had built missions (`0067`), doors, cargo, the tether and objects put back (`0068`), and stars, campaigns, progress, the board, the map and aerobatics (`0070`). The merge keeps every fix of W6 and every feature of W7.

## Decisions

### Conflicts, and how each was resolved

- **`World`:** W6 took its walls from `Edges.inPlay`; W7 built the level's walls, pads and frame, then added its doors last. Now both come from `Edges.inPlay` (below). W7's mission, groups and computer slots are kept, and W6's `EnemyWaves` gets its tuning (the stranded rule).
- **`LevelRules`:** W6's `wallsInPlay` and W7's `Doors.placing` were two lists. There is one now (below). W6's missing-tuning check comes first, and W7's mission groups are kept.
- **`Simulations`:** both Javadoc lists are kept. The line on walls now names the doors.
- **`granssnitt.md`, `moduler.md`:** each row keeps both sides. `MatchSetup` keeps W6's freeze and W7's `mission` and `difficulty`. The lab has thirteen scenes: W6's twelve and W7's tether. The recording covers missions too. **`matris.md`** was generated again, not merged by hand.

### One list of walls of play, every door closed among them

`Edges.inPlay` gives every wall a ship meets in play: the level's own, the pads' slabs, the wall round the field, and last, each door's slab as it stands closed (FX_R07.03.06).

- **The world** builds its walls from that list. The last walls are the doors, which move; `WorldView.walls()` lists the rest.
- **The checks** take the whole list, every door closed, through `LevelRules.wallsInPlay`, which the level's check, the match's check and the mission's places all use. `Doors.placing` is gone.
- **What this adds to each side:** the match's check now judges a computer ship's place, and the room round it for a ship pushed aside, against the doors. A mission's checkpoint is now judged against the pads' slabs and the wall round the field. Before, neither was.
- `LevelRulesTest.aStartPointInTheWallRoundTheFieldOrInAPadIsAnError` and `ComputerShipTest.aComputerShipsPlaceInTheWallRoundTheFieldOrInAPadIsAProblem` pass unchanged.
- `DoorTest.everyCheckJudgesAPlaceAgainstTheWallsOfPlayWithEveryDoorClosedAmongThem` shows the rest:
  - a computer ship inside a door that starts open is refused;
  - one whose room reaches into it is refused;
  - one clear of it passes;
  - a mission's checkpoint in the frame or in a pad's slab is refused, and one above the pad passes.

### A door holds only what is in it as far as it is out

W6 leads a circle whose middle lies inside a wall out of it (`Mover.leaveWall`, flight lab N4). It asked the wall's polygon. A door's polygon is its slab closed, so a stone lying where a closing door was coming was led sideways out of a door not yet there, and the door closed past it. `DoorTest.aClosingDoorWaitsForWhatIsInItsWayAndNeverClosesOnIt` failed on the merge. The lead-out now asks `Walls.inWall`: a wall's polygon, or a door's slab as far as it is out, as `Walls.contains` already did.

### Nulls

- **No field is added to `JsonCodec.MAY_BE_NULL`.** No field of W7's formats is null by its Javadoc. These records say "empty" where they take none, never null:
  - `DoorDef` and `CargoDef`;
  - `anchored` and `resets`, which are truth values;
  - the mission format (`MissionDef` and its records);
  - `CampaignDef` and `ProgressDef`.
- **The null walk covers W7's files:**
  - `NullsTest` now reads the missions, the campaigns and the progress, and reads the mission tests' level `missions/level.json` as a level;
  - a sample of the progress format joins the samples (`format/src/test/resources/progress/v1/framsteg.json`), since no progress file is shipped;
  - every null in a field of W7's records is refused and named;
  - the doors and cargo are walked in the editor's defaults and in `uppdragsprov.json`.
- **`NullFieldTest`** walks the levels in memory, the editor's defaults with a door and a cargo among them. Both checks name a door's or a cargo's null name.

### Tuning

`TuningV5ToV6` is W6's, unchanged. The tuning format 7 holds **109 names**: W6's 95 and the 14 W7 adds through `TuningV6ToV7`:
- the five of `0068`: `tether.length`, `tether.stiffness`, `tether.damping`, `tether.breakForce`, `cargo.hull`;
- the nine of `0070`: `board.charsPerSecond`, `feat.nearPass`, `feat.curveDegrees`, `feat.slingPoints`, `feat.nearPassPoints`, `feat.lapPoints`, `feat.curvedShotPoints`, `feat.movingLandingPoints`, `feat.shownSeconds`.

### The reference sums

- **W6's fixes did not change them.** At `4c7f4c2` they are the values of W7's base:
  - `DeterminismTest`: `0x65c6a854a2ff43c4`;
  - `MatchDeterminismTest`: `0x766e050950472185`;
  - the version 1 recording sample ends in `888995d5acb68770`.
- **The check on the merge.** The sum was changed in a copy to leave out W7's new state:
  - the seven tuning names of the simulation that W7 adds;
  - `Feats`;
  - the way each shot was fired;
  - the fragility W7 adds for every object but a stone;
  - the mission, the doors, what waits to be put back, and the tethers.

  With that change, all three tests passed at W6's values. With the sum as it is, they pass at W7's: `0x0acdee8adce132c5`, `0xb7ca0e6fb7ca6af2` and `4c1345d61a85079d`.
- **So no reference value changes in this merge.** Nothing W6 changed moves the world of these three tests, and what W7 adds to them is only the state it sums.

### W6's samples under W7's version 6

W7's branch let version 6 carry its level fields until the level format 7 (`0068`, last addendum). In this commit, two of W6's files of version 6 get them:
- the level sample `levels/v6/everything.json`: empty `doors` and `cargo`, and `anchored` and `resets` false on its containers;
- the probe level `probe/enemies.json`: empty `doors` and `cargo`.

The next commit puts both back as W6 has them.

### Tests extended

`ExtremeNumbersTest` (W6) places one object of every kind the editor has. It now has places for W7's door and cargo, so its sweep of extreme numbers covers their fields.

## Consequences

**Planted faults.** Each was planted alone in the working tree in a form that compiles, the tests named were run, and the file was put back.

| Fault planted | Caught by |
|---|---|
| M1 the checks' walls leave out the doors | `DoorTest.everyCheckJudgesAPlaceAgainstTheWallsOfPlayWithEveryDoorClosedAmongThem`, `DoorTest.nothingMayStartWhereADoorCanComeAndADoorLiesInTheField` |
| M2 a mission's places judged against the level's walls and doors only, as `Doors.placing` did | `DoorTest.everyCheckJudgesAPlaceAgainstTheWallsOfPlayWithEveryDoorClosedAmongThem` |
| M3 the lead-out asks a door's closed polygon | `DoorTest.aClosingDoorWaitsForWhatIsInItsWayAndNeverClosesOnIt` |
| N1 a goal's `place` may be null | `NullsTest.everyFieldOfEveryShippedAndSampleFileGivenAsNullIsRefusedNamingItUnlessNullByDesign` |
| N2 a progress entry's `player` may be null | **not caught**: the progress check refuses the same null, naming `won[0].player` (W7's own guard); nothing changes |
| N3 a campaign's `description` may be null | **not caught**, for the same reason: `description: must be given, maybe empty` |
| N4 a door with a null name passes the level's check in memory | `NullFieldTest.aLevelMadeInMemoryWithAFieldGivenAsNullIsNamedByBothChecksAndNeitherThrows` |
| N5 a cargo with a null name passes it | the same |

**Not settled here:** `0069` freezes level format 6 as W6 has it, and in this commit W7's level fields still stand in version 6. The next commit moves them to version 7.

## Addendum, 2026-12-03: the level format moves to 7

Changes `format.api`: `FormatVersion.LEVEL` is 7; the Javadoc of `LevelDef`, `FreeBodyDef`, `ContainerDef`, `FormatVersion` and `Formats` says which fields are version 7's. A new migration, `LevelV6ToV7`, in `format.internal`. Per `0069`, level format 6 stays as W6's gate froze it, and what W7 adds to a level is version 7.

**What moved from version 6 to version 7:**
- the mode `mission` in `LevelDef.MODES` (`0067`);
- the lists `doors` (`DoorDef`) and `cargo` (`CargoDef`) (`0068`);
- `anchored` and `resets` on `FreeBodyDef` and `ContainerDef` (`0068`).

No record changes its shape: the fields were already there, written under version 6 on W7's branch.

**The migration** (`LevelV6ToV7`):
- **What it adds.** A level of version 6 gets empty `doors` and `cargo`, and `anchored` and `resets` false on each loose object and container. It plays exactly as it did.
- **What it refuses**, naming the field and version 6:
  - a version 6 file that already holds one of these fields;
  - a version 6 file that names the mode `mission`, since version 6 had no missions.
- **`LevelV5ToV6`** is back to exactly what it is at `4c7f4c2`. W7's change to it gave a version 5 file's loose objects `anchored` and `resets`; they now come from `LevelV6ToV7`, which a version 5 file passes through after `LevelV5ToV6`.

**The samples and the files:**
- **Version 6 samples.** `format/src/test/resources/levels/v6/minimal.json` and `everything.json` are W6's, byte for byte as at `4c7f4c2`.
- **Version 7 samples** (`levels/v7/`):
  - `minimal.json` is W7's former version 6 sample: a container that is put back, empty doors and cargo;
  - `everything.json` holds one object of every kind W6 and W7 added: an anchored stone that is put back, an anchored container that is put back, a door, a cargo and the mode `mission`. The number sweep (`NumbersTest`) and the null walk (`NullsTest`) read it.
- **Written in version 7:**
  - the shipped levels of version 6, `levels/vagbrytaren.json` and `levels/uppdragsprov.json`;
  - the editor's defaults, `data/editor/defaults.json`;
  - the mission tests' level, `missions/level.json`;
  - the probe level with doors and cargo, `client-gdx/src/test/resources/probe/objects.json`.
- **Left in their old versions:**
  - the shipped levels of version 5, which the game has always read through the migrations;
  - the probe level `probe/enemies.json` and the Waves test's own level (`WavesGameTest`), which are W6's version 6 files again, read through `LevelV6ToV7`.
- **Unchanged checksums.** Rewriting the version 5 levels would change the checksum a recording binds them by, the flight lab's version 1 sample among them.

**What the tests show** (`FormatsTest.aLevelOfVersionSixGetsNoDoorsNorCargoAndNothingAnchoredOrPutBack`, written before the migration and seen to fail):
- each version 6 sample, read through the migration, has no doors and no cargo, and no loose object or container in it is anchored or put back;
- W6's minimal sample is, field for field, the current sample with its container not put back;
- a version 6 file with `doors`, `cargo`, a loose object's `anchored` or a container's `resets` is refused, naming the field and version 6;
- so is one that names the mode `mission`.

**Planted faults.** Each was planted alone in the working tree, in a form that compiles, with the tests named run and the file put back. Every one was caught:

| Fault planted | Caught by |
|---|---|
| L1 the migration puts every object back (`resets` true) | `FormatsTest.aLevelOfVersionSixGetsNoDoorsNorCargoAndNothingAnchoredOrPutBack`, and the tests of versions 1, 2 and 5 |
| L2 a version 6 file may name the mode `mission` | `FormatsTest.aLevelOfVersionSixGetsNoDoorsNorCargoAndNothingAnchoredOrPutBack` |
| L3 a version 6 file may hold an empty `doors` | the same |
| L4 a version 6 file may hold `anchored` false | the same |
| L5 no migration from version 6 | the same, `FormatsTest.theShippedDataFilesAreValid`, the tests of versions 1 to 5, and `NullsTest` |
