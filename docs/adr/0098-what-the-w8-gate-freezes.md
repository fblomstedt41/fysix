# 0098 What the W8 gate freezes

**Status:** in force once the customer signs the W8 gate. 2026-12-10. Wave W8, after the gate's reviews (`docs/waves/W8/`). Written in English at the customer's request.

## Context

W7's gate review listed what its freeze had to cover; W8's architecture review did not write such a list. This note takes its list from what the review's first three rounds checked (`docs/waves/W8/arkitektur.md`, `arkitektur-runda-2.md`, `arkitektur-runda-3.md`):

- round 1's D1 asked that `Simulations.check`'s Javadoc state the team modes' refusals, because this note would freeze that contract and the network layer of W10 will build setups from it;
- every round checked each api and format commit for its note and its `granssnitt.md` row, since the gate freezes against `granssnitt.md`;
- round 3's N1 led to `FormatVersionRowTest`, which holds `granssnitt.md`'s `FormatVersion` row to the constants (`0096`, addendum).

The review's fourth round (`docs/waves/W8/arkitektur-runda-4.md`) checked a draft of this note sentence by sentence against the code at `aa0eaa5`. It also checked the four commits after round 3 (`60634db`, `9d6a873`, `f7ac6c5`, `aa0eaa5`), which no earlier round had reviewed. Its corrections are taken in, and `granssnitt.md`'s status column now says what this note says.

The note follows `0079`'s form. Every name, version and count below was read from the code at `aa0eaa5`.

### W7's freeze through W8

What `0079` froze is kept, with three changes made on purpose and recorded where they were made.

W7's gate is not signed (`docs/waves/W7/grindrapport.md`: "the gate is not passed"), so `0079` is not in force. W8 changed what it froze only where listed here, as `0069` did with W6's tightening.

**Kept.** The architecture review checked it at `a67ae68`, and the files have not changed since:

- **Level format 7.** `LevelV6ToV7`, the version 7 samples and every older sample are unchanged byte for byte (`git diff ee4ac97..aa0eaa5` is empty for them). W8's additions came as level format 8, as `0079` chose.
- **Tuning format 7.** Its 109 names are all in tuning 8 with their values. Version 8 adds nine names and changes none.
- **W7's `sim.api` shapes.** `MissionStatus`'s components, `GoalStatus`, `DoorState`, `TetherState`, `Pilot.forMission` and `MatchSetup.mission(…, Pilot, …)` are unchanged apart from Javadoc. The slot order keeps its four parts and gains a fifth. A mission's players are one to four (`0086`), and `MissionStatus.held`, `fuel` and `damage` are theirs together, as `0079` left W8 to decide. The mission's setup line gains a slot word per player, as `0079` foresaw.
- **The reference sums.** With W8's simulation tuning names left out of `World.stateHash`, `a67ae68` gave W7's three sums:
  - `DeterminismTest`: `0xe647ccfbd394ee05`;
  - `MatchDeterminismTest`: `0x9623fde489aaff52`;
  - `flight.replay`: `d1114fd9596a463d`.
  Builds of W7's and W8's `format`, `sim` and `ai` also gave the same sums at every point over 448 runs. The runs covered W7's 23 shipped levels in each of their modes and its 11 missions, with seeded random controls and then with W7's own bots (`arkitektur.md`, N1).

  This was shown by a change made for the check and put back. No test holds W7's values (round 1's N1; its build rule is not built). The three tests that hold W8's sums, and `flight.replay`, are unchanged since `a67ae68`, and `quick` asserts them. So W7's three values should still hold with W8's names left out. That is reasoned, and has not been shown again.
- **The soak's thousand duels** give W7's numbers: 1,000 matches, 17,034,797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems (W7's gate report). Each later run's `matcher.jsonl` is byte for byte the gate's first run at `a67ae68` (`0092`, D3). W7's own file was not kept to compare.

**Changed on purpose since `a67ae68`:**

1. **A ship brought back on an empty tank, in a race and in the Waves** (`0090`, B2 and N12). All three dry rules (race, Waves and the team modes) now go through `World.bringBackDry`. It sets the ship's recorded start to where it is put, lets go of its tethers, and forgets its passages and aerobatics.
   - **Before:** the step's shots and loose objects met the ship along the straight line from where it was to its start point.
   - **Effect:** round 1's comparison with W7 would now differ wherever a racer or a Waves player is brought back dry. Round 2 says so and did not repeat the comparison.
   - **The sums:** neither reference script brings a ship back dry, so they did not move.
2. **A pickup is lost with the ship that holds it** (`0091`, D1). In a mission, a pickup that a destroyed ship holds and has not brought home is lost. It leaves `MissionStatus.held`, counts for no goal, and sets off the trigger `lost`. In W7 it stayed held and came home with the ship.
   - `0097` completes the rule: a goal to collect fails once too few pickups are left to reach it.
   - This changes what a file of mission format 1 means, without a new version. `0079` asked for a new version for every later change of the mission format. It is not in force, since W7's gate is not signed, and the change is recorded in `0086`, `0091` and `0097`.
   - Samlaren, W7's only shipped mission with pickups, was rewritten for the rule.
3. **W7's shipped missions and their levels changed:**
   - W7's eleven mission levels were saved again in level format 8;
   - Kristallringen has four start points, since moved out of the giant's pull (`0086`, `0091`);
   - Samlaren and Snålskjuts changed (`0091`, D1 and D6);
   - four mission levels' descriptions now name their role (`0091`, addendum; commit `eda0814`).

   The eleven version 5 levels, the flight lab's among them, and Vågbrytaren (version 7) are unchanged files.

### What W8 added to what W7 froze

Each item is an addition as `0034` and `0069` count them, or a decision recorded in W8's own notes.

**`MatchSetup`:**
- `scoreLimit`;
- the five team modes, `teamMode()` and `MOST_MISSION_PLAYERS`;
- `mission(…, List<Pilot>, …)` for one to four players.

It keeps its constructors of ten, eight, seven and six arguments.

**`sim.api` types and queries:**
- `Ability`: `JUMP` and `SHIELD_PULSE`.
- `ShipStatus`: `abilityCharge`.
- `BodyState`: `atmosphereReach`, `atmosphereDrag` and `atmosphere()`.
- `FreeBodyState.Kind`: `FLAG`, `BALL`, `CRYSTAL` and `PART`.
- `WorldView`: `teams()`, `bases()` and `motherShips()`.
- New types: `TeamStatus`, `FlagStatus`, `ZoneStatus` and `MotherShipState`.
- `SimEvent`: seven events and `Score`.
- The slot order: a fifth part.

**`ai.api`:**
- `Bots.duel` with the kit;
- `Bots.rival`;
- `Rival`.

**`clientcore.api`:**
- `HomeFiles.delete`;
- `InputMapper.gamepadControls` and `heldPadControls`;
- `EditorSession.Tool`: six tools;
- `PadControl`;
- `GamepadState`, given a new shape.

**`editorcore.api`:**
- `ObjectKind`: six kinds;
- `EditorDefaults.atmosphere()`.

## Decisions

**Frozen at this gate**, once the customer signs it. A later wave changes a frozen item only by a new version, with a migration and a file in the old version, or by what `0034` counts as additions.

A frozen signature may name a type that is not frozen: `TeamStatus`'s flags and zones, `WorldView.motherShips()`, and `InputMapper`'s gamepad methods. The signature is frozen; the named type's shape is not.

### Level format 8

**What is frozen:** every field as at the gate. Over version 7 (`LevelV7ToV8`), W8 added:

**Five lists of objects, for the team modes** (`0081`):
- `flags`: `FlagDef(id, x, y, radius, mass, team)`;
- `balls`: `BallDef(id, x, y, radius, mass)`;
- `crystals`: `CrystalDef(id, x, y, radius, mass)`;
- `bases`: `BaseDef(id, x, y, radius, team)`;
- `holdZones`: `HoldZoneDef(id, x, y, body, inner, outer)`.

A base's team is `-1` (`BaseDef.ANY_TEAM`) for a base of every team, which counts only in Samlarkamp. A flag's team is 0 or 1.

**Mother ships** (`0084`):
- `motherShips`: `MotherShipDef(id, ship, x, y, headingDegrees, team, behaviour, path)`;
- the behaviours are `MotherShipDef.BEHAVIOURS`: `guard`, `path` and `hunt`.

**A start point's team** (`0081`):
- `SpawnDef.team` is `-1` (`SpawnDef.ANY_TEAM`) for every team, otherwise 0 to 15 (`LevelChecks.MAX_TEAMS` is 16);
- it may be other than -1 only on a level for a team mode.

**A body's air** (`0086`):
- `BodyDef.atmosphere` is an `AtmosphereDef(height, drag)`, or null for a body without air;
- the height is positive, and the shell's top lies no farther than 100,000 e from the centre;
- the drag is above 0 and at most 10 per second;
- the drag is the same at every height in the shell (`AtmosphereDef`'s Javadoc). That meaning is frozen with the field. Air that thins with height is open to the customer (`0086`, question 6): as a field it means level format 9; as a fixed rule it would change what level 8's `drag` means, so it too needs level format 9.

**Five modes:**
- `LevelDef.MODES` is duel, race, waves, mission, battle, flag, collect, ball and hold;
- `LevelDef.TEAM_MODES` is the last five.

`LevelDef` now has 38 components. Its earlier constructors are kept: among them the 37-field one of version 8 before mother ships, and the 32-field one of version 7. `BodyDef` keeps its nine- and ten-field constructors, and `SpawnDef` its three-field one.

**A version 7 file** is read with:
- the five lists and `motherShips` empty;
- every start point's team -1;
- every body's `atmosphere` null.

A version 7 file that holds any of these fields, or names one of the five modes, is refused.

**What each object needs is checked in two places:**
- **The level's check (`LevelChecks`):** an object only for a mode the level names. Erövra flaggan needs a base of each of teams 0 and 1, and one flag of each team standing in a base of its team. Boll needs those bases and one ball, Samlarkamp a crystal and a base, and Håll zonen a zone.
- **The simulation's check:** what a mother ship names (`0084`).

**Fields that may be null:** nine, listed in `JsonCodec.MAY_BE_NULL`:
- `BodyDef.orbit`, `BodyDef.star` and `BodyDef.atmosphere`;
- `OrbitDef.around`;
- `WeaponDef.mine`, `spread`, `homing` and `beam` (weapon format);
- `ShipDef.mother` (ship format).

W7 had four of them: `BodyDef.orbit` and `star`, `OrbitDef.around` and `WeaponDef.mine`.

**Samples by version:** `levels/v1` to `levels/v8`. `levels/v8/everything.json` holds every team object, one mother ship and one body with air.

**A later change:** a new field, or a new value in a list, means level format 9, with a migration and a version 8 sample.

### Tuning format 8

**What is frozen:** its 118 names. These are tuning 7's 109, with their values unchanged, and nine more. `TuningV7ToV8` gives them in this order:

| Name | Value | Note |
|---|---|---|
| `jump.distance` | 120 | `0080` |
| `jump.charge` | 6 | `0080` |
| `shieldPulse.impulsePerShield` | 15 | `0080` |
| `shieldPulse.reach` | 160 | `0080` |
| `shieldPulse.damagePerImpulse` | 0.012 | `0080` |
| `mode.reach` | 4 | `0081` |
| `collect.carry` | 3 | `0081` |
| `camera.fightDistance` | 1,200 | `0084` |
| `mode.dryTime` | 10 | `0090` |

It is one version for the whole wave (`0083`).

- **The simulation names 77 of them** (`Simulations.tuningNames()`, held by `SimApiContractTest`): W7's 69 and eight of the nine.
- **`camera.fightDistance` is the client's** (`ClientTuning`) and is in no state sum.
- **Three are summed only in a team mode** (`Tuning.TEAM_NAMES`): `mode.reach`, `collect.carry` and `mode.dryTime`.
- **`collect.carry` must be a whole number** (`0088`). `0081`'s question 4 is answered by a value: a carry without limit is `collect.carry` set high, and `TeamStatus.carry` says so. So the name stays whatever the answer.

Sample: `data/v7/tuning.json`, W7's shipped file byte for byte.

**A later change:** version 9.

**Not frozen within it:**
- the `feat.*` names, as `0079` left them (`0070`, question 6);
- `camera.fightDistance`: `0084`'s question 4 asks whether the fighting distance should be a weapon's reach instead, which would take the name away;
- `mode.dryTime`: `0090` asks whether the customer wants unlimited fuel on the team levels, or a pad at each base, "as well, or instead" of the dry rule.

### Ship format 5

**What is frozen:** ship format 3 was frozen at W5 (`0064`), which said that W8's equipment would be version 4. W8 made two versions.

**Version 4** (`ShipV3ToV4`, `0080`):
- a class may carry `jump` and `shieldPulse` among its equipment, each with its mass;
- `ShipDef.EQUIPMENT` is afterburner, brake, jump and shieldPulse.

**Version 5** (`ShipV4ToV5`, `0084`):
- `ShipDef.mother` is a `MotherDef`, or null for a ship of one piece;
- `MotherDef(parts, maxSpeed, sight, standoff, launchShip, launchEvery, launchMost, launchTotal, pull, pullRange)`;
- `PartDef(id, kind, x, y, radius, hull, weapon, directionDegrees, fieldOfViewDegrees, turnRate)`;
- the kinds are `PartDef.KINDS`: hull, turret, shield, engine, core and hangar;
- a mother ship has exactly one core, and `launchMost` is at most 16 (`DataChecks.MOST_LAUNCHED`).

The 20- and 16-field constructors of `ShipDef` are kept.

**Samples:**
- `data/v3/ships/fighter.json`: W7's shipped fighter, byte for byte;
- `data/v4/ships/scout.json`: the shipped scout before part C, byte for byte.

**A later change:** ship format 6.

### Weapon format 4

**What is frozen:** `WeaponV3ToV4` (`0080`) adds three fields. Each is null for a weapon that is not of its kind:

| Field | Record | Bounds |
|---|---|---|
| `spread` | `SpreadDef(count, angle)` | 2 to 16 shots; angle above 0 and at most 180° |
| `homing` | `HomingDef(turnRate, seek, cone)` | turn above 0 and at most 1,080 °/s; seek above 0 and at most 5,000 e; cone above 0 and at most 180° |
| `beam` | `BeamDef(range)` | range above 0 and at most 5,000 e |

- A weapon has at most one of `mine`, `spread` and `beam`.
- A mine or a beam does not seek.
- A beam does not explode.

The version 3 constructor of `WeaponDef` is kept. Sample: `data/v3/weapons/mine.json`, W7's shipped mine, byte for byte.

**A later change:** version 5.

### `sim.api`: W8's additions

**What is frozen:**

**`MatchSetup`:**
- `scoreLimit`: 0 for none, never negative, and 0 in any mode but a team mode;
- `BATTLE`, `FLAG`, `COLLECT`, `BALL` and `HOLD`, which take their values from the `LevelDef.MODE_*` constants;
- `teamMode()` and `MOST_MISSION_PLAYERS` (4);
- `mission(level, tuning, rules, weapons, List<Pilot>, seed, ships, mission, difficulty)`;
- the Javadoc's start points for two teams. In a match of teams 0 and 1, each ship starts at a start point of its team, in slot order.

**The shapes the game reads:**
- `Ability.JUMP` and `Ability.SHIELD_PULSE`.
- `ShipStatus.abilityCharge`. W6's 18-value constructor is kept and gives 0.
- `BodyState.atmosphereReach`, `atmosphereDrag` and `atmosphere()`. W7's ten-field constructor is kept.
- `FreeBodyState.Kind`: `FLAG`, `BALL`, `CRYSTAL` and `PART`.

**What the view tells:**
- `WorldView.teams()`, which is `TeamStatus.NONE` outside a team mode;
- `WorldView.bases()`: the bases of Erövra flaggan, Samlarkamp and Boll, in the level's order; a base of every team only in Samlarkamp; empty in any other match;
- `WorldView.motherShips()`.
- `TeamStatus(on, mode, scores, scoreLimit, flags, crystals, zones, byTeam, carry, tether)`, with `NONE`.

**The events.** They are `Beamed`, `Jumped`, `ShieldPulsed`, `ObjectTaken`, `ObjectDropped`, `FlagReturned` and `Scored(tick, team, slot, points, how)`. `Score` is `KILL`, `CAPTURE`, `CRYSTAL`, `GOAL` or `HOLD`.

`TetherReleased`'s Javadoc now says that a tether also goes without the event when its ship is brought back on an empty tank (`0090`).

**The slot order:**
1. the players;
2. the computer ships in play from the start, in the level's order;
3. in the Waves, as many as the largest wave sends in;
4. in a mission, one for each ship of each group the mission's `send` actions send in, as `0079` froze it;
5. for each of the level's mother ships, in the level's order, as many as its class's `launchMost`: its fighters in play at once (`0084`).

A level without mother ships has the slots it had. In a mission the players are one to four, all first. `Simulations.create` and `WorldView.enemy` give this order in their Javadoc.

The parts themselves are no slots: they are loose objects of the kind `PART`. A mother ship's turrets are among its parts, not among `WorldView.turret(i)` (`WorldView.motherShips()`'s Javadoc).

**The contract of `Simulations.check`,** as its Javadoc states it at the gate. It never throws, and adds to W7's:

- **A team mode needs:**
  - a time limit;
  - two to sixteen players, or two to eight in Samlarkamp and Håll zonen;
  - teams 0 and 1 in Erövra flaggan and Boll;
  - when teams 0 and 1 alone play, enough start points of each team and of every team;
  - in Samlarkamp, a base of each player's team or of every team.

  A limit of points belongs to a team mode only.
- **A mother ship needs:**
  - a class of the match with parts;
  - turrets of weapons the match has that fire shots;
  - fighters of a class of one piece;
  - a path of the level for the behaviour `path`;
  - every part clear at the start of the walls, the bodies and a moving body's path.

  No part may have another object's name. A mission may name only parts the class has. The parts and the fighters' slots fit level A with the rest.
- **A mission needs:** one to four players on one team, each flying what the mission starts the players with, and a start point for each.

**A later change:** new modes, events and queries are additions (`0069`), and so are new constants of an enum (`0034`: `Action`, `Sound`; `0064`: `DamageCause.ZONE`). A changed shape is a decision of its own.

**Not frozen:**
- **`MotherShipState`, with `Part`.** `0084`'s question 7 asks for a shield per part, as chapter 3's row says; question 1 whether the generator's shield guards every part alike; question 2 whether the hangar stays a kind. A shield per part would put a shield on `Part` and change what `shield` and `fullShield` mean.
- **`FlagStatus` and `ZoneStatus`.**
  - `0081`'s question 1 asks whether a team's dropped flag should be carried home rather than returned by a touch. `FlagStatus.Where.CARRIED`'s "carried by a ship of the other team" would not cover that.
  - Its question 3 asks whether every team with ships in a zone should score. `ZoneStatus.holder`, one team or -1, could not say that.
- **What `MissionStatus.fuel` and `damage` mean.** Their shape is W7's, frozen by `0079`. W8 decided that they are the players' sums, held to the mission's limits times the number of players (`0086`). `0086`'s question 4 asks whether each player should instead be held to the mission's own limits.

### `ai.api`

**What is frozen:** `Bot.decide(WorldView, int slot)`, as `0069` froze it.

**Not frozen:** `Bots` and `Rival`, as `0069` left `Bots`. `Bots` has five factories. W8 added two:

- `Bots.duel(bots, level, ship, weapons, seed)`, the bot with all its kit;
- `Bots.rival(bots, level, ship, weapons, seed, personalities, who)`.

W6's `Bots.duel(bots, level, ship, weapon, seed)` and `Bots.computer`, and W5's `Bots.racer`, are unchanged.

`Rival` adds `name()`, `personality()` and `shotDownBy()` to `Bot` and `EventSink`.

**The game is the only caller:**
- production code calls `Bots.rival`, `Bots.racer` and `Bots.computer` (`GameMatch`);
- both `Bots.duel` overloads are now measuring tools for tests;
- `Rival.personality()` was added for a test (round 2's N2).

**Open questions that may change them:** `0082`'s question 6, a grudge through a series or a tournament: a rival that outlives a match, and perhaps the grudge in the tournament's file. `0082`'s question 5 and `0092`'s D2(b) change the setup and the bots' data, not `ai.api`.

### `clientcore.api`

**What is frozen:**

**`HomeFiles`'** five methods: W5's `read`, `write`, `list` and `setAside`, and W8's `delete` (`0082`). `delete` is an abstract method added to an interface `0079` froze at four. By `0064`'s rule for `HomeFiles` ("A new method is an addition; a changed meaning is not") it is an addition, and it is recorded (`granssnitt.md`).

**`InputMapper` and `Action`,** as `0034` froze them:
- W8 added the queries `gamepadControls(player, action)` and `heldPadControls(pad)`;
- `gamepadDrives(player, action)` keeps its contract: true when the player is on a gamepad and the gamepad has a control for the action. With `0095`'s layout that is every action. The layout is not frozen (below);
- `Action` is unchanged since W7: twelve actions.

**A later change:** as `0034` counts it.

**Not frozen:**
- **`GamepadState`, `PadControl` and the layout (`InputMapper.PAD_LAYOUT`).** `0034` never froze `GamepadState`. W8 gave it a new shape, `GamepadState(stickX, stickY, leftTrigger, rightTrigger, buttons)`. The layout is the builder's choice, open to the customer (`0095`). Buttons chosen in the settings are the rest of FX_R02.05 (`0034` places it in W9; the requirement is W3's, `pågår`).
- **`editorcore.api` and `EditorSession`,** as `0079` left them. W8 added:
  - `ObjectKind`: `FLAG`, `BALL`, `CRYSTAL`, `BASE`, `HOLD_ZONE` and `MOTHER_SHIP`;
  - `EditorSession.Tool`: the same six;
  - `EditorDefaults.atmosphere()`.
- **`GameSession`, its `Environment`, `LabSession` and `FlightFiles`,** as before.

### The recording

**What is frozen:** recording format 2 keeps its version (`fysix2-replay 2`, `0055`).

**A match's setup line:**
- The form is `<mode> <level path> <rule set path> <slot> …`.
- Each slot word is `lives:ABILITY:rounds:who:class` (`0080`). In a team mode `:team` follows the class (`0083`).
- A team mode's first word is `mode/limit/seconds`, for example `flag/3/120` or `hold/60/180` (`0081`, `0094`).
- A slot word without a class is read as the fighter. One without a team is on its own team (in the Waves, team 0). So a line of W7's form is read as it was.
- A slashed first word is taken only for a team mode. The setup is checked before the simulation is made, and a refusal is a `ReplayException` (`0088`).

**A mission's setup line:**
- The form is `mission <mission path> <rule set path> <difficulty> <slot> …`.
- It holds one to four slot words, each `lives:ABILITY:rounds:who`, with no class: a mission's players fly what it starts them with (`0086`). Playback takes each player's lives, equipment and rounds from the mission (`Pilot.forMission`), and only `who` from the word.
- A line of more than four slots, or of more players than the mission's level has start points for, is refused.

**The data checksum** covers:
- the 18 files of `DuelRecording.DATA`: the tuning, the nine ship classes and the eight weapons;
- the rule set's file;
- for a mission, the mission's file.

A recording is bound to the program that made it (`0050`). The data changed in W8, so no recording from before this gate plays back in a build of it.

**Not frozen:**
- **The files' names** (`0078`, question 7). `FlightFiles.prefix` knows no team mode, so a team match's recording is saved as `duell-…`, and the log line of a save, made or failed, names a duel (read, not tested). Nothing reads a recording by its name.
- **The limits each mode offers.** Playback reads a match's limit from its line and does not check it against the offered limits (`0094`). A line with a limit no longer offered, such as the old default `hold/3/180`, is read and played to its own limit; `TeamGameTest` rewrites a line to show it. A recording made by an older build is refused anyway, by its program version (`0050`).

### The player's files

**What is frozen:** `HomeFiles` (above).

**Not frozen:** `ranglista.json` (ranking format 1) and `turnering.json` (tournament format 1), which lie beside `profiler.json`. They join the folders and `framsteg.json` that `0079` left open. No one outside the project has them yet, so they may still be renamed without a migration, until the play test writes them; after it, a rename needs a migration.

### Formats this gate does not freeze

These are not frozen. A file that reads today will read after the freeze, and a change of shape comes as a new version, with a migration and an old-version sample. Their shapes stay open to the questions named.

W8 changed what a field means within a version three times, each recorded in its note: `0086`, `0091` and `0097` for mission 1, `0092` for personalities 1, and `0096` for bots 4. After this gate, a change of meaning in these formats is recorded the same way and needs no version.

**Bots format 4** (`BotsDef`, `data/bots.json`), the game's own file, not frozen by `0069`:
- **Version 3** (`BotsV2ToV3`, `0088`) adds `defendEvery`, `ballWait`, `ballGuard` and `hookReach`.
- **Version 4** (`BotsV3ToV4`, `0092`) adds `burstAbove`.
- **`BotsDef.Behaviour`** has 36 components and keeps constructors of 35 and 31. Neither has a caller (round 2's N2).
- **Samples:** `data/v1`, `v2` and `v3/bots.json`. The v2 and v3 samples are the shipped files before each change, byte for byte.
- **Why it stays open:**
  - versions 3 and 4 were both made in the gate's fix round (round 2's N1);
  - `defendEvery`'s meaning was widened to Håll zonen within version 4 (`0096`);
  - `0092`'s D2, choice (b), would add values.

**Personalities format 2** (`PersonalitiesDef(formatVersion, keepAway, effects, bots, teamOrder)`, `data/personalities.json`):
- **Version 2** adds `teamOrder` (`PersonalitiesV1ToV2`, `0096`).
- **`keepAway`'s meaning changed within version 1:** it became a share of the distance a bot closes in to (`0092`).
- **Sample:** `data/v1/personalities.json`.
- **Open:**
  - `0082`'s question 5: which bot sits where;
  - `0092`'s question 2 (the cautious bots) and D2;
  - `0096`'s seating rule.

**Standings format 1** (`StandingsDef(formatVersion, startRating, ratingStep, ratingSpread, winPoints, drawPoints)`, `data/standings.json`):
- **Open:** `0082`'s question 1. Bots of fixed ratings per level would need values here.
- **Sample:** only the shipped file.

**Ranking format 1** (`RankingDef(formatVersion, players)`, with `Entry(name, rating, matches, wins, draws, losses)`):
- **Sample:** `ranking/v1`.
- **Open:** `0082`'s questions 1 and 2.

**Tournament format 1** (`TournamentDef(formatVersion, level, rules, botLevel, entrants, played)`, with `Entrant(kind, name)` and `Result(first, second, winner)`):
- **Sample:** `tournament/v1`.
- **Open:** `0082`'s question 4. A level for each round would make `level` a list.

**Mission 1, campaign 1 and progress 1,** as `0079` left them. W8 changed what a mission file means without a version:
- "the player" is any of one to four players (`0086`);
- a mother ship and its parts may be named among what moves, can be destroyed or is a thing (`MissionFields.isPart`, `0084`);
- a pickup is lost with its ship (`0091`), and a goal to collect fails when too few are left (`0097`).

`MissionDef`'s Javadoc of `Goal.COLLECT`, `Trigger.LOST` and `Condition.HAS` says so. The mission format still has its samples in no version folder, and the campaign format has none (`0079`; W7's architecture review, round 2, N9; unchanged).

**Rule set format 1,** unchanged since W3 and not frozen (`0069`):
- Its 18 components are copied by hand in `GameMatch.timed` and in the editor's `Checks.timed`.
- A field added in rule set format 2 (FX_R06.12 would add one) would compile against the copy and be dropped silently in every team match, the game's check, the playback and the editor's check (round 1's N3).
- Fix the copies when the format is next opened.

### Kept

**Settings format 2** stays frozen as `0055` froze it, unchanged in W8. Gamepad buttons chosen in the settings (FX_R02.05) would make it version 3 (`0034`, `0095`).

### Other things not frozen

- **The limits of points each team mode offers, and its default** (`DuelSetup.GOALS` and `DEFAULT_GOAL`, `0094`):
  - Strid, Erövra flaggan and Boll offer the most points, or first to 3, 5 or 10; first to 3 by default;
  - Samlarkamp offers the most points, or first to 10, 20 or 30; first to 20 by default;
  - Håll zonen offers the most points, or first to 30, 60 or 100; first to 60 by default.

  These are the builder's values and are kept in code, which the architecture review judged defensible for the gate (round 3's N2). If they move to data, the setup's choices (`MINUTES`, `SERIES`, `GOALS`, `DEFAULT_GOAL`) move together, with a note.

## Consequences

**Questions for the customer that would change a format this gate freezes or leaves open:**

1. **Level format 9** would follow from a yes to:
   - air that thins with height (`0086`, question 6). As a field it means level format 9. As a fixed rule it would change what level 8's `drag` means, which is frozen as "the same at every height", so it too needs level format 9;
   - the earlier questions `0079` listed for level format 8 (`0075`, questions 3 and 4; `0076`, question 3; `0069`, question 2), which W8 did not answer.

   A lower cap on an atmosphere's drag (`0090`, N7: "cap the drag lower") would refuse files that read today. A warning in the editor would not.
2. **Ship format 6** would follow from a yes to:
   - a shield per part (`0084`, questions 1 and 7);
   - a mother ship without the hangar kind (question 2);
   - perhaps a player choosing the weapons (`0080`, question 3), if the class's file is to say what may be carried. A yes also needs the weapons in `Pilot`, which `sim.api` froze at W5 (`0064`), and in the recording's slot word.
3. **`sim.api` shapes:**
   - `FlagStatus` (`0081`, question 1);
   - `ZoneStatus` (question 3);
   - `MotherShipState` (`0084`, questions 1, 2 and 7);
   - what `MissionStatus.fuel` and `damage` mean (`0086`, question 4);
   - shared lives in a mission (`0086`, question 3): what each pilot's `lives` means in `MatchSetup.mission(…, List<Pilot>, …)` and in the check's mission contract, and perhaps a count in `MissionStatus`, an addition; a field in the mission's file only if the mission is to set them;
   - the weapons in `Pilot` (`0080`, question 3; item 2).

   A point lost for a ship lost on its own (`0081`, question 2) would be an addition.
4. **Mission format 2** would follow from a yes to:
   - a goal for every player (`0086`, question 2);
   - a lost load put back in the ring (`0091`, question 1), by the mission's file. As a rule of the simulation, it changes the meaning `0091` and `0097` gave mission 1 instead;
   - the questions `0079` listed.
5. **Rule set format 2:** FX_R06.12, the laser and one hit (`0080`; `0086`, question 7).
6. **Standings format 2 or tournament format 2:**
   - bots of fixed ratings (`0082`, question 1);
   - a level for each round (question 4).
7. **The bots' and the personalities' formats:**
   - `0092`'s D2, choice (b);
   - the seating and contest rules of `0096`.
8. **Settings format 3:** the gamepad's buttons in the settings (`0095`, FX_R02.05).

**Known limits, listed in the gate report as open:**

- **W7's reference sums with W8's names left out** were shown at `a67ae68` by a change made for the check and put back, not by a test. The cross-build task the review proposed was not built (round 1's N1).
- **The rule set is copied by hand in two places,** and the team modes' player counts are restated in `DuelSetup` (round 1's N3).
- **`DuelRecording.DATA` restates `GameData`'s 18 paths by hand** (round 1's N9).
- **Probe files are read only by the render probe** (round 1's N2):
  - `ProbeLevelsTest` reads the probe levels but does not play them;
  - it does not read `probe*/data/*`.
- **The proofs fly copies of the game's bots:**
  - `TeamBalanceTest` flies the cannon-only `Bots.duel`, not the bots the game fields (round 1's N5, `0092`);
  - `GameBots` copies `GameMatch`'s bot assembly by hand. `SoakTest`'s seating departs from `DuelSetup`'s on purpose and copies only the free places' rule (round 2's N6, round 3's N3; `SoakTest`'s comment).
- **Five events have no consumer in the game:** `ObjectTaken`, `ObjectDropped`, `FlagReturned`, `Scored` and `ShieldPulsed` (round 1's N8; the physics lab reads `ShieldPulsed`).
- **Two checks of a line of fire disagree:**
  - `TeamTasks.clearOfBodies` checks bodies and not walls;
  - `DuelBot`'s own line of sight checks walls and not bodies (round 3's N4).
- **`SharedFrame.clear`'s loop** has no bound of its own (`SharedFrame.java:147`, round 2's N7).
- **`0090`'s status line** still reads "being written", which `docs/adr/README.md` does not allow (round 2's N8).
- **Clock limits in fast tests:**
  - `ExtremeNumbersTest`'s processor-time limit never binds on a JVM without thread processor time;
  - no `archtest` rule asks that a fast test with a clock limit be tagged `timed` (round 2's N9).
- **`ClassBalanceTest.theClassDuelsOfEveryNamedPersonalityAreReported`** is a five-minute report inside `check` (round 3's N5).
- **Where parts C and E meet is recorded nowhere** (round 1's N12).
- **`MotherShips.DOOR_GAP`** (4 e) stays in code as a clearance (`0088`).
- **The text `pad.start`** is never shown (`0095`).
- **A team match's recording is saved under a duel's name** (above).
