# 0079 What the W7 gate freezes

**Status:** in force once the customer signs the W7 gate. 2026-12-04. Wave W7, after the gate's reviews (`docs/waves/W7/`). Written in English at the customer's request.

## Context

The gate's architecture review listed what a W7 freeze has to cover, from the code, and what should wait for the customer (`docs/waves/W7/arkitektur-runda-2.md`, "Freeze list"). This note follows that list, as `0069` followed W6's.

W6's freeze (`0069`) held through W7. The architecture review checked it twice:

- Level format 6, `LevelV5ToV6`, the version 6 samples and the eleven shipped version 5 levels are unchanged, byte for byte. W7's additions came as level format 7, as `0069` chose.
- Tuning 6's 95 names are all kept with their values; version 7 adds names and changes none.
- Weapon format 3, the `Bot` interface and `ai`'s production code are unchanged.
- `Simulations.check` still returns its problems and never throws, with a mission in the match too (3,806 calls with missions made in memory with nulls; 18,114 matches made and played from mission variants).
- The 1,000 matches of the soak are W6's own, match for match (`telemetri.md`), and 88 matches of W6's modes are identical step for step on W6's and W7's builds but for the new aerobatics events (`arkitektur-oberoende.md`).

Two things W6 froze were added to, each an addition as `0034` counts them: `MatchSetup` got `mission` and `difficulty` and kept its eight-argument constructor, and `FreeBodyState.Kind` got `CARGO` (`0067`, `0068`).

## Decisions

**Frozen at this gate**, once the customer signs it. A later wave changes a frozen item only by a new version, with a migration and a file in the old version, or by what `0034` counts as additions.

### Level format 7

**What is frozen:** every field as at the gate. Over version 6 (`LevelV6ToV7`), W7 added:

- `doors`: `DoorDef(id, x, y, toX, toY, width, open, speed)`. The far end lies away from the frame end; the width is above 0 and at most 1,000; the speed is positive.
- `cargo`: `CargoDef(id, x, y, radius, mass, fragility)`. Radius and mass are positive; fragility is at least 0.
- `anchored` and `resets` for loose objects and containers. The W6 constructors are kept.
- the mode `mission`: `LevelDef.MODES` is duel, race, waves, mission.

A version 6 file is read with no doors, no cargo, and nothing anchored or put back; a version 6 file that holds a version 7 field or the mode `mission` is refused. The fields that may be null are W6's: `BodyDef.orbit`, `BodyDef.star`, `OrbitDef.around` (and `WeaponDef.mine` in the weapon format). Samples by version: `levels/v1` to `levels/v7`.

**A later change:** a new field, or a new value in a list, means level format 8, with a migration and a version 7 sample.

### Tuning format 7

**What is frozen:** its 109 names. These are the 95 of version 6, plus the tether's length, stiffness, damping and breaking strain and the cargo's hull (`0068`), how fast the message board types (`board.charsPerSecond`, `0070`), when a pass is near and a shot curved (`feat.nearPass`, `feat.curveDegrees`), and what each of the five stunts is worth (`0070`). Sample: `data/v6`, read through `TuningV6ToV7`.

**A later change:** version 8.

**Not frozen within it:** the `feat.*` names and the stunts they belong to, until the customer has answered how a sling and a near pass are to be judged (`0070`, question 6).

### `sim.api`: W7's additions

**What is frozen:**

- `MatchSetup.mission` (which may be null) and `.difficulty`, `MatchSetup.MISSION`, `MatchSetup.mission(…)`, `isMission()`; `Pilot.forMission`.
- `WorldView.mission()`, `doorCount()`, `door(i)`, `tethers()`.
- `MissionStatus(seconds, goals, counters, flags, timers, held, fuel, damage, over, won, stars, checkpoint)` with `NONE`; `GoalStatus(id, state, shown, amount, needed)` with the states PENDING, DONE, FAILED; `DoorState(id, x, y, toX, toY, width, out, closing, moving)`; `TetherState(slot, cargo, towed, x, y, length, tension)`; `FreeBodyState.Kind.CARGO`.
- The events `EventFired`, `MissionText`, `GoalChanged`, `CameraMoved`, `MissionSound`, `CheckpointSaved`, `ObjectReset`, `TetherReleased`.
- **The slot order:** the players; then the computer ships in play from the start; then, in the Waves, as many as the largest wave; then one for each ship of each group a mission sends, the groups in the order the mission first names them. A mission has one player, in slot 0.
- **The contract of `Simulations.check`** with a mission: as W6 froze it; a mission that names what the level or the mission lacks is listed and never played.

**A later change:** new modes, events and queries are additions. A changed shape is a decision of its own.

**Not frozen:**

- `Command.SetOffEvent`: only the editor's test play sends it, and a recording refuses it (`0071`); FX_R18.20 is in progress.
- `SimEvent.Aerobatics` and `Stunt` (`0070`, question 6).
- What `MissionStatus.checkpoint` means for where the ship starts (`0067`, question 2; `0071`, questions 3 and 4), and what counts as damage for a star (`0070`, question 1).

### The mission, campaign and progress formats

These three are new in W7, each at version 1. **They are not frozen at this gate, beyond this: a file that reads today will read after the freeze.** Every later change to them comes as an addition or as a new version with a migration and an old-version sample, as for a frozen format, but their shapes stay open to the customer's answers, since more than twenty open questions would change them (below).

- **Mission 1:** `MissionDef(formatVersion, name, level, briefing, start, timeLimit, counters, flags, timers, texts, goals, events, stars, summaryWon, summaryLost)`, with nine goal types (reach, destroy, protect, deliver, collect, survive, hold, aerobatics, unseen), fourteen triggers, six conditions with six comparisons, and eighteen actions, as `MissionFields` lists them; three difficulties.
- **Campaign 1:** `CampaignDef(formatVersion, name, description, missions)` with `Entry(mission, after)`.
- **Progress 1:** `ProgressDef(formatVersion, won)` with `Entry(player, mission, stars)`, in the player's file `framsteg.json`.

Before either of the first two is frozen it needs a sample file by version in `format`'s tests; today the mission format has one sample that lies in no version folder and the campaign format has none (architecture review, round 2, N9). The progress format has `progress/v1`.

### The recording of a mission

**What is frozen:** recording format 2 keeps its version (`0055`). A mission's setup line is `mission <mission path> <rule set path> <difficulty> <lives>:<ABILITY>:<rounds>:<who>`; the path may hold spaces and is everything before the first word that is one of the game's rule sets. The level's checksum is the mission's level's; the data's covers the ten data files, the rule set's file and the mission's file. A test play is not recorded.

**Not frozen:** the files' names (`duell-`, `lopp-`, `vagor-`, `uppdrag-`; `0078`, question 7). Nothing reads a recording by its name. A recording is bound to the program that made it (`0050`): the state sum moved twice in W7, so no recording from before this gate plays back in a build of it, which is the binding doing its work.

### The player's files

**What is frozen:** `HomeFiles`' four methods, unchanged since W5.

**Not frozen:** the folders `banor/`, `uppdrag/` and `kampanjer/` (`0078`, question 1), and where progress lives (`0070`, question 3). No one outside the project has files from W7 yet.

### Not frozen

- **`clientcore.api`'s W7 additions:** `ScreenLayout`, `TextMetrics`, `MenuScreen.side`, `GameSession.menu(width, height)` and the smallest window wait for the visual direction before W9 and for `0070`, questions 9 to 11. `Action.TETHER`, `Action.MAP` and `Sound.TYPE` are additions to frozen types (`0034`).
- **`editorcore.api` and `EditorSession`:** the mission forms and the campaign tool (`0071`, `0074`); nine questions on the campaign tool's face are open.
- **`GameSession`, its `Environment`, `LabSession`, `FlightFiles`**, as before.
- **`Bots`:** as `0069` left it.

## Consequences

**Questions for the customer that would change a format this gate freezes or leaves open:**

1. **Level format 8** would follow from a yes to: cargo that starts with a velocity, or a pickup in orbit (`0075`, questions 3 and 4); a turret that jams (`0076`, question 3); and W6's two (`0069`, question 2).
2. **Mission format 2** would follow from a yes to: a mission that names its own rule set (`0073`, question 4; `0078`, question 2; today every mission is flown under Modern, as the builder's choice); texts in two languages (`0073`, question 7); a text that names the key bound (`0073`, question 3); a goal or trigger that sees the ship's heading (`0073`, question 2) or the brake alone (`0073`, question 11); Reach that takes a body, and a trigger for a tether breaking (`0075`, questions 5 and 6); a goal for an object in a zone (`0076`, question 2); the guards' field of view, and the mission kept in the level's file (`0067`, questions 5 and 1).
3. **The campaign's unlocking rule** ("one or more" built as "all of them"): `0070`, question 2; `0074`, questions 4, 7 and 8.
4. **Where progress is kept, and by what name:** `0070`, question 3; and what an older game does with a newer game's progress file (`0070`, question 14).

**Known limits, listed in the gate report as open:**

- The interface's font is named in three places, so a painter given another font would not fail the test that holds `TextMetrics` to it; and the window's size is written in several places (architecture review, round 2, N1 and N2). To settle with the visual direction before W9.
- `EditorScreen.cut()` and `PropertyPanel.cut()` are called by tests only, as `0074` decided.
- `CampaignCheck.check` lists a line twice for a hand-made campaign whose `after` names a mission twice.
- The check that a mission file's numbers are in bounds keeps copies of two of the level check's bounds (`MissionChecks.MAX_NUMBER`, `MAX_BLAST`).
- A sling and a lap are still counted by two walks, in `Mission` and in `Feats`.
