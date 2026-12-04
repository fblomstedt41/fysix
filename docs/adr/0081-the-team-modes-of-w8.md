# 0081 The team modes of W8

**Status:** in force. 2026-12-04. Wave W8, part B: the team modes. Written in English at the customer's request. Part A (ship classes, weapons, abilities) and the later part (ranking, tournament, the bots' personality) have notes of their own.

## Context

W8 brings "fler sätt att spela" (`docs/genomforandeplan.md`, W8): the modes Strid, Erövra flaggan, Samlarkamp, Boll and Håll zonen (FX_R09.01.05–.09), with teams and bots (FX_R09.09); flags, crystals and balls as objects of level A with mass (FX_R09.08, FX_R07.03.13); the flag rule of the functional specification (FX_R09.07, `docs/underlag/Fysix_fs_rev01p.txt` 3.4.3); objects of a mode put back when lost (FX_R07.13, the half W7 left); and three shipped levels for each team mode (FX_R09.17). The plan's automatic proof is the flag rule and a win share of 50 ± 5 % for each team on mirrored levels.

W7's gate froze level format 7 and tuning format 7 (`0079`). What W8 adds to a level comes as level format 8, and its tuning values as tuning format 8, each with a migration and a file in the old version.

## Decisions

This note is filled in slice by slice; the sections below say what is built so far.

### Level format 8

`LevelDef` gets five lists, last: `flags` (`FlagDef(id, x, y, radius, mass, team)`), `balls` (`BallDef(id, x, y, radius, mass)`), `crystals` (`CrystalDef(id, x, y, radius, mass)`), `bases` (`BaseDef(id, x, y, radius, team)`) and `holdZones` (`HoldZoneDef(id, x, y, body, inner, outer)`). `SpawnDef` gets `team`, last: the team whose ships start and come back there in a match of two teams, `-1` (`SpawnDef.ANY_TEAM`) for every team; its three-field constructor is kept. `LevelDef.MODES` gets `battle`, `flag`, `collect`, `ball` and `hold`, which `LevelDef.TEAM_MODES` lists. A constructor with the 32 fields of version 7 is kept.

`LevelV7ToV8` gives a version 7 file the five lists empty and every start point the team `-1`; a version 7 file that holds one of the new fields, a start point's team, or names a new mode is refused. The version 7 samples (`format/src/test/resources/levels/v7/`) stay as W7 left them; the current samples are `levels/v8/`.

`LevelChecks.structure` checks each new object (a unique name not beginning with `nr-`; radius and mass positive; a flag's team 0 or 1; a base's team from -1 to 15; a zone's body empty or a body of the level, its inner radius not negative and its outer beyond it; a start point's team from -1 to 15, and other than -1 only on a level for a team mode), that each object is for a mode the level names (flags for `flag`, balls for `ball`, crystals for `collect`, zones for `hold`, bases for `flag`, `collect` or `ball`; so every field has an effect, FX_R07.04), and what each mode needs: in `flag` a base of team 0 and of team 1, and one flag of each team standing in a base of its team; in `ball` those bases and one ball; in `collect` a crystal and a base; in `hold` a zone. `battle` needs nothing but start points. These checks come after the numbers' check, so that a number out of range is named first.

### Tuning format 8

The team modes add two names, together in `TuningV7ToV8`: `mode.reach` (4 e: how far beyond touching a ship's circle may be from a flag's or a crystal's and still take or return it; an object at home stands anchored, and a ship that bumps it is pushed off before the circles overlap) and `collect.carry` (3: the most crystals a ship carries). Part A adds its own names to tuning 8; the two are united at the merge. A version 7 sample is `format/src/test/resources/data/v7/tuning.json`.

The two values are in a match's state sum only when the match is of a team mode (`Tuning.TEAM_NAMES`): every other match sums as before W8.

### The simulation: the modes as built

`MatchSetup` gets the modes `BATTLE`, `FLAG`, `COLLECT`, `BALL` and `HOLD` (the level's names) and a field `scoreLimit`, last (0 for none; not negative; a ten-argument constructor of W7's fields is kept); `teamMode()` tells a team mode. `WorldView` gets `teams()` (`TeamStatus`: whether on, the mode, each team's points, the limit, the flags as `FlagStatus`, how many crystals each slot carries, the zones as `ZoneStatus`, whether the ships take their teams' start points) and `bases()`. `SimEvent` gets `ObjectTaken`, `ObjectDropped`, `FlagReturned` and `Scored` with `Score` (`KILL`, `CAPTURE`, `CRYSTAL`, `GOAL`, `HOLD`). `FreeBodyState.Kind` gets `FLAG`, `BALL` and `CRYSTAL`. All are additions as `0034` counts them.

**Every team mode** (`sim.internal.TeamPlay`): a ship has endless lives and comes back after the delay. A team at the limit of points wins at once; when the time is out the most points win, and even points are a draw (`MatchStatus.winner` -1). A match of a team mode needs a time limit (FX_R09.03), so that every match ends; `Simulations.check` refuses one without. The mode's objects are in the world only in a match of their mode.

**Teams and start points (FX_R07.03.16):** when the pilots are in two teams, 0 and 1, each ship starts at a start point of its team, in slot order, and those left over take the start points of every team (a ship its slot's own when free); it comes back at a start point that serves its team. Otherwise (alone, or in more teams) slot *i* starts at start point *i*, as before. The check refuses a match whose teams the start points cannot hold.

**Strid (FX_R09.01.05), 2 to 16:** a team scores a point for each ship of another team that its ships destroy (`SimEvent.Destroyed.by`). A ship lost to a wall, a body or its own shot gives no one a point and costs nothing.

**Erövra flaggan (FX_R09.01.06, FX_R09.07), two teams, 2 to 16:** each team's flag stands anchored at its home in its team's base. A ship of the other team that touches it (its circle within `mode.reach` of the flag's) takes it: the flag leaves the world and the carrier is heavier by its mass. A carrier whose centre is inside a base of its own team scores a point, and the flag goes home, but only while its own team's flag stands at home; while its own is away it scores nothing and keeps the flag. A destroyed carrier drops the flag where it was, with the velocity it had: a loose object that falls in gravity and can be pushed (it was inside the ship, so the blast that destroyed the ship and the ship's own explosion do not push it again). A dropped flag lies until a ship of the other team takes it, or a ship of its own team touches it, which returns it home (`FlagReturned`), or it is lost (caught inside a body, or beyond a soft edge), when it is put back at home (FX_R07.13). After a score both flags stand at home. Something put back at home waits while its place is taken (the rule of `0068`: no ship, loose object or body over it).

**Samlarkamp (FX_R09.01.07), 2 to 8, alone or in teams:** each crystal stands anchored at its home. A ship that touches one takes it, up to `collect.carry`, and is heavier by its mass. A carrier whose centre is inside a base of its team, or of every team (team -1), scores a point for each crystal it carries, and they go home. A destroyed carrier drops its crystals where it was, spread within its circle; a lost crystal goes home.

**Boll (FX_R09.01.08), two teams, 2 to 16:** the ball lies loose at its home, falls in gravity and is pushed. The tether hooks it as it hooks a cargo (FX_R04.24). When the ball's centre comes into a team's goal (its base), every other team scores a point, booked on the ship whose tether held it if that ship is of the scoring team; the ball goes home at rest and the tether lets go. A lost ball goes home.

**Håll zonen (FX_R09.01.09), 2 to 8, alone or in teams:** a zone is a ring between two radii round a place, or round a body's middle as the body goes round. A team that alone has ships in a zone holds it; for each whole second a team has held a zone so it scores a point. A zone with ships of two teams is held by none.

**The state sum:** nothing is added for a match of no team mode. In a team mode the points, the time held, where each object is and who carries it, the zones' holders and each ship's last velocity are added, and the two tuning values of tuning 8.

### The editor

`editorcore.api.ObjectKind` gets `FLAG`, `BALL`, `CRYSTAL`, `BASE` and `HOLD_ZONE`, and `clientcore.api.EditorSession.Tool` a tool for each (keys 2 to 6), as W6 and W7 added theirs: each is placed, moved, turned, scaled and edited field by field, labelled in both languages, and a level the editor saves reads back the same (`TeamObjectsEditorTest`). The modes are set in the level's settings as before. The editor's check judges a level for a team mode as the game plays it, the seats in two teams and the rule set given a time limit. `data/editor/defaults.json` is in level format 8 and holds a prototype of each new object; it names the modes `flag`, `collect`, `ball` and `hold` so that it may hold their objects, and a new level is for none of the modes that need objects of their own. The eleven shipped levels of missions are saved again in version 8, as the editor writes them (only the version, the start points' team and the five empty lists change).
