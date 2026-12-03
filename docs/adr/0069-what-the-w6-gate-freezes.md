# 0069 What the W6 gate freezes

**Status:** in force once the customer signs the W6 gate. 2026-12-03. Wave W6, after the gate's reviews (`docs/waves/W6/`). Written in English at the customer's request.

## Context

The gate's architecture review proposed what this gate freezes, as `0064` did for W5 (`docs/waves/W6/arkitektur.md`), and checked the proposal against the code in its second round (`arkitektur-runda-2.md`). Its third round (`arkitektur-runda-3.md`) checked the fixes of D3, and this note, against `825bc92`; its corrections are taken in, and the one gap it found in the check's contract (N7) is fixed in `183e4f0`.

- **Round 1's conditions** were D1 (Javadoc behind the code) and D2 (number guards that did not reach W6's objects). Both were fixed in `9299d37`.
- **Round 2's conditions** were D3 (a null in a text or record field made the readers and `Simulations.check` throw) and D4 (this note's first draft misstated W7). D3 was fixed in `2eee2f9` to `6b05ade` and `4493923`, merged in `825bc92`. D4 is answered below.

W5's freeze held through W6, with these changes, each decided in a note:

- **New versions, with migrations and old-version samples:** level format 5, tuning 5 and weapon 2.
- **Weapon files must name their weapon.** A weapon file of any version, version 2 among them, must give `id` and not leave it blank (`0065`, addendum 2026-12-03). That refuses only files no ship, turret or pickup could name, as `0064` recorded for whole numbers.
- **`MatchSetup`** gained `ships` (`0065`).
- **`ShipStatus`** gained `massChange`, `sizeChange` and `changeLeft` (`0062`).
- **The view records frozen at W4** (`0055`):
  - `BodyState` gained `heat`, `heatReach` and `star()`;
  - `FreeBodyState` gained `kind`, `anchored`, `team` and `trigger` (`0062`).
- **`ShotState.owner`** −1 now also means a turret's shot.
- **Null values:** every reader now refuses a field given as null, and a list, or an entry of a list or a map, given as null, and names it (`JsonCodec`, `0065` addenda of 2026-12-03). The fields that may be null by design are the exceptions: `BodyDef.orbit`, `BodyDef.star`, `OrbitDef.around` and `WeaponDef.mine` (`JsonCodec.MAY_BE_NULL`, as `Formats` says). A file is judged after its migration, so every older version is tightened too. Files with a null in the following fields were read before and are refused now:
  - a level's `name` (level 4, frozen by `0055`; level 5, by `0064`);
  - the `id` of a ship class (ship 3, frozen by `0064`, and the older versions), of a rule set or of a sound (neither frozen);
  - a tuning value (tuning 4, frozen by `0055`; tuning 5, by `0064`);
  - a key of a player's controls, in the settings (settings 2, frozen by `0055`) or in a profile (profiles 1, frozen by `0064`);
  - `effects` in version 1 settings, given as anything but a number: a null or a word was read as a share of 0, `true` as 1, and a number in quotes as that number.

  The game writes none of these. The editor gives a text field an empty text, never null. A key is bound only from a key pressed. The rest are the game's own files. Some of these nulls made the check throw later: a null tuning value, and a ship class without a name in the Waves. Others did no harm: a null key stood for no key, and a null `effects` for a share of 0. A player's file refused for one of them is set aside and replaced with the defaults, with a word to the player (FX_R19.10).

  `0064` says that tightening a frozen format later needs a new version. This tightening comes before any of these freezes takes force, since the gates of W2 to W5 are not signed (`docs/waves/W5/grindrapport.md`). It is recorded here, as `0064` recorded whole numbers in weapon format 2. Whether it may stand is question 3 below.
- **Unreadable bytes:** a file whose bytes are no text is refused by every reader, naming the file, where it made the reader throw.
- **Unchanged:** records 1 and `HomeFiles`. Ship 3 and profiles 1 keep their fields; the null rule above is their only change.

## Decisions

**Frozen at this gate**, once the customer signs it. A later wave changes a frozen item only by a new version, with a migration and a file in the old version, or by what `0034` counts as additions.

### Level format 6

**What is frozen:** every field as at the gate. W6 added:
- stars (`BodyDef.star`, with `StarDef`'s `heat` and `reach`);
- turrets, pickups, containers and mines;
- computer ships (`EnemyDef`), paths and waves;
- the mode `waves`.

The value lists are frozen: `EDGES`, `FUELS`, `MODES` (duel, race, waves), `ROLES`, `PadDef.SERVICES`, `EnemyDef.BEHAVIOURS`. So is the field in which a behaviour names its object (`EnemyDef.uses`, `NAMING_FIELDS`), and so are the bounds of `LevelChecks`. So is which of its fields may be null: `BodyDef.orbit`, `BodyDef.star` and `OrbitDef.around`. Any other field given as null is refused.

**A later change:** a new field, or a new value in a list, means level format 7, with a migration and a version 6 sample.

**W7.** W7's branches already add these to level format 6 without a version:
- the mode `mission`;
- the lists `doors` and `cargo`;
- `anchored` and `resets` for loose objects and containers;
- a change to `LevelV5ToV6`.

Brought in after this gate, they come as level format 7, and `LevelV5ToV6` stays as it is here. The merge keeps every fix of this gate. This is the builder's choice of the review's two options (question 1 below). They are described in W7's decision notes on missions, and on doors, cargo and the tether, which are on the W7 branches. W7's note on doors already says so (`0068`, addendum 2026-12-03). The merge also keeps the walls this gate's check judges places against, the pads' slabs and the wall round the field (`530f342`), now built in one place, `Edges.inPlay` (`183e4f0`). W7's `Doors.placing` adds its doors to the level's own walls only; its closed doors belong in `Edges.inPlay`. `LevelRulesTest.aStartPointInTheWallRoundTheFieldOrInAPadIsAnError` and `ComputerShipTest.aComputerShipsPlaceInTheWallRoundTheFieldOrInAPadIsAProblem` fail if the merge drops the pads or the frame.

### Tuning format 6

**What is frozen:** its 95 names. These are the 84 of version 5, plus:
- `mine.radius`, `mine.mass`, `mine.hull`;
- `explosive.reachPerImpulse`, `explosive.waveTrigger`;
- `turret.radius`, `turret.mass`, `turret.aimTolerance`;
- `pickup.radius`, `pickup.changeTime`;
- `waves.bannerSeconds`.

**A later change:** version 7.

### Weapon format 3

**What is frozen:**
- **`mine`** is required in version 3. It is null for a weapon that fires shots, or a `LaidMineDef`:
  - `trigger` above 0 and at most 1,000 e;
  - `anchored`;
  - `arming` 0 to 60 s.
- **A weapon that lays mines:**
  - `blastImpulse` is above 0, and `damage` and `impactDamage` are 0;
  - `life` means how long a mine lies;
  - `maxLive` means how many of one ship's may lie at once;
  - `muzzleSpeed` means how fast a mine that is not anchored leaves the ship (`WeaponDef`, `0065`).
- **`id`** must be given and not blank, in a file of any version.
- **Turrets:** a turret may not carry a weapon that lays mines (`Simulations.check(MatchSetup)`).

**A later change:** version 4.

### `sim.api`: W6's additions

**What is frozen:**
- **`MatchSetup`:** `WAVES`, `ships` and `waves()`. The seven- and six-argument constructors are kept (they take no computer classes).
- **`WorldView`:** `enemy`, `waves` with `WavesStatus`, `pads`, `turretCount`/`turret` with `TurretState`, and `pickups`.
- **`BodyState`:** `heat`, `heatReach` and `star()`.
- **`FreeBodyState`:** `anchored`, `team`, `trigger`, and `kind`, whose `Kind` is `LOOSE`, `CONTAINER`, `MINE` or `TURRET`.
- **`ShotState.owner`:** −1 for shrapnel and for a turret's shot.
- **`SimEvent`:** `WaveBegan`, `TurretFired`, `PickedUp` and `DamageCause.STAR`. `MatchOver.winner` is −1 in the Waves when the players lose.
- **The order of the slots** (`Computers`):
  - the players' slots first;
  - then one slot for each computer ship without a group, in the level's order;
  - then, in the mode Waves, as many slots as the largest wave sends in. Each wave fills them anew, group by group, each group in the level's order.

  `WorldView.enemy(slot)` says which ship a slot flies, and is null for a player's slot. `TickInput` carries one `PlayerInput` per slot, the computer's included.

**A later change:** new modes, events and queries are additions.

### The shapes W6 changed

**What is frozen:** the present shapes of these records:
- `MatchSetup` (it gained `ships`);
- `ShipStatus` (it gained `massChange`, `sizeChange` and `changeLeft`; its old canonical constructor was not kept);
- `BodyState` and `FreeBodyState`, as listed above.

**W7.** W7's branches give `MatchSetup` `mission` and `difficulty`, and `FreeBodyState.Kind` `CARGO`, and keep the eight-component constructor. Each is a decision of W7's own notes.

**A later change:** a changed shape is a decision of its own.

### The contract of `Simulations.check`

**What is frozen:** it returns a list of problems and does not throw, whatever the level, the tuning set, or a ship class or weapon of the match holds, read from a file or made in memory. A value of `Simulations.tuningNames()` that the tuning set lacks, or holds null for, is named first and alone (`183e4f0`). A place is judged against the walls of play: the level's own, the pads' slabs, and the wall round a field whose edge is a wall. It lists what W6 added:
- the computer ships' path, zone and escort, and which field their behaviour uses;
- a group no wave sends in, and a wave's group with no ships;
- a path's point outside the field;
- a computer ship's class among `MatchSetup.ships`, its weapons, its place, its engine against gravity there, and room round the place for a ship it pushes aside;
- level A with the computer's slots;
- the Waves' players on one team;
- a turret given a weapon that lays mines;
- a weapon without a name, or a ship class without one, reported alone;
- a field of the level given as null, other than the three that may be null;
- a tuning value the set lacks.

### The `Bot` interface

**What is frozen:** `decide(WorldView, int slot)`.

**A later change:** a changed signature.

**Not frozen:**

- **`Bots`:** its factories may still change. The bots' data format (`BotsDef` 2) is the game's own file, not the player's.
- **`editorcore.api` and `EditorSession`:** W7 adds the mission forms.
- **`GameSession`, its `Environment`, and `LabSession`.**
- **The recording:** recording format 2 (frozen at W4, `0055`) keeps its version. Since W6, its setup line names each slot's pilot, and its slot count includes the computer's slots (`0063`, `0065`). A recording is bound to the program that made it (`0050`).
- **`Sound.WAVE`:** an addition to the frozen `Sound` (`0034`).

## Consequences

**Questions for the customer that touch the frozen formats:**
1. **Level format 6 now, or at W7?** As built, this note freezes level format 6 at this gate, and W7's additions come as level format 7 (above). The other choice is to leave level format 6, `MatchSetup` and `FreeBodyState.Kind` open until the W7 gate. Which do you want?
2. **Two open questions would change the level format if answered yes,** and would then come with level format 7:
   - `0065`, question 1: whether the Waves go on without end;
   - `0066`, question 3: groups as "a class and a count" that the game places itself.
3. **The null tightening.** A null in a field that takes none is now refused in every format, frozen ones among them, without a new version (above), and so is a version 1 settings file whose `effects` is not a number. Was such a file ever meant to be read? If you want old files with such nulls read, they need a migration that fills each field in.

**Known limits, listed in the gate report as open:**
- **From the physics review:** the minelayer and turret notes that were not fixed. The mass pickup's bounds and what a mine does to the ship that sets it off are the customer's to decide (`flyglabb.md` N3, N6).
- **From the architecture review:**
  - a pickup's weapon is not checked against the match's weapons;
  - the seam check's radii do not include containers, mines or the computer's classes;
  - the check's cost with very many computer ships (round 1, N12), and the cost of leading an object out of a wall each step (round 2, N4), are for `./gradlew perf`;
  - there is no hook on a merge without conflicts;
  - nothing stops the game from writing a null its reader refuses, though no writer does today (round 3, N6);
  - the list of fields that may be null is kept three times: in `JsonCodec`, in the editor's `RecordFields` and in `NullsTest` (round 3, N10).
