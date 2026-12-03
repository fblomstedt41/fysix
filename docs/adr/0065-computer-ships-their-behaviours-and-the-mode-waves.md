# 0065 Computer ships, their behaviours, and the mode Waves

**Status:** in force. 2026-12-02. Wave W6. Changes the level format 6 (not yet frozen): `LevelDef` gets `enemies` (`EnemyDef`), `paths` (`PathDef`) and `waves` (`WaveDef`), and `MODES` the mode `waves`. Changes the weapon format from version 2 to 3 (`WeaponDef.mine`, `LaidMineDef`) and the bots' data format from version 1 to 2 (five values in `BotsDef.Behaviour`). In `sim.api`: `MatchSetup.WAVES` and `MatchSetup.ships`, `WorldView.enemy` and `waves` with `WavesStatus`, and `SimEvent.WaveBegan`. In `ai.api`: `Bots.computer`. In `editorcore.api`: `ObjectKind.ENEMY` and `PlayData.ships`. Written in English at the customer's request. What it left for W6's last part, the editor's tools for paths, groups and waves and the choice of a behaviour in the window, is built in `0066`, which also takes up the addendum's open points on the enemies' difficulty and the drawing of computer ships.

## Context

The requirements:
- **FX_R12.06:** the enemy types drone, fighter, bomber, minelayer and cannon turret.
- **FX_R12.07:** the builder gives each ship a behaviour in the editor: follow a path, guard a zone, escort, hunt, flee.
- **FX_R12.02:** the priority order of a bot, whose fourth step is "do the task or attack". The duel bot of `0063` had no task.
- **FX_R11.22, FX_R11.23:** editor tools for groups of ships that an event can send in, and for paths ships can follow.
- **FX_R09.01.04:** the mode Waves, 1–4 players together against harder and harder attacks.
- **FX_R06.04.06:** mines are laid out, fall in gravity or are anchored, and go off when a ship comes near. The level's mines of `0062` are not laid by anyone.

The cannon turret exists (`0062`). **Turrets on mother ships (FX_R06.10) wait for the mother ships of W8**; nothing of them is built here.

## Decisions

### The level format: computer ships, paths and waves

- **`EnemyDef`** is a ship the computer flies: `id`, `ship` (a ship class by id), `x`, `y`, `headingDegrees`, `team` (0 or more), `behaviour`, `path`, `zone`, `escort` and `group`.
- **The behaviours** are `path`, `guard`, `escort`, `hunt` and `flee` (`EnemyDef.BEHAVIOURS`), the five of FX_R12.07.
- **A guarded zone is a zone of the level** (`ZoneDef`). A zone with no gravity, drag, current, damage or ban on fire is an area and nothing else; the editor already draws zones.
- **`group`:** empty for a ship in play from the start; otherwise the name of the group it comes in with. A group is the ships that carry its name: there is no list of groups of its own. The editor's later tool composes a group by giving ships the name.
- **`PathDef`:** `id`, `points` (at least two) and `loop`. A ship on a path that is not a loop turns at each end.
- **`WaveDef`:** `groups` (by name; a group named twice comes in twice) and `pause`, 0 to 600 s.
- **What the format checks** is the form: names unique among all the level's objects, a class named, a team of 0 or more, a behaviour among the five, the reference fields given (maybe empty), a path of at least two points, a wave of at least one group, a pause within bounds, and waves on a level for the mode `waves` and only there.
- **What the simulation checks** (`Simulations.check`, so that the editor lists it) is what the fields name:
  - `path`, `zone` and `escort` name a path, a zone or another computer ship of the level, and only for the behaviour that uses them. Empty is allowed: a ship told to follow a path, or guard a zone, before one is chosen patrols where it is; one told to escort no ship hunts.
  - a ship's group must be sent in by some wave, and every group a wave sends must have ships.
  - **Why not in the format:** the editor saves through the format's reader. A level whose ship is to follow a path not yet drawn must be savable, as a level with a start point in a wall is (FX_R07.04 asks that each field can be changed in the editor; `SchemaTest` changes them one at a time).
- **A path no ship follows is allowed:** a path is drawn before ships are given it.
- **Group names and W7:** a group no wave sends would never come in, so it is a problem; W7's events will also send groups, and the rule will then read "by some wave or event".
- **The migration from version 5** gives a level none of the three; a version 5 file that has one of them is refused. Version 6 is still not frozen; files of version 6 written before these fields came need them added. The shipped levels of version 5 are migrated when read; the editor's defaults and the test samples of version 6 were given the fields.

### The weapon format 3: a weapon that lays mines

- **`WeaponDef.mine`** (`LaidMineDef`): `trigger`, `anchored` and `arming`, or null for a weapon that fires shots. Version 2 weapons get null (`WeaponV2ToV3`); the sample in version 2 is `format/src/test/resources/data/v2/weapons/cannon.json`.
- **For a weapon that lays mines** the other fields mean:
  - `life`: how long a laid mine lies before it is gone, without a blast;
  - `maxLive`: how many of one ship's mines may lie at once;
  - `muzzleSpeed`: how fast a mine that is not anchored leaves the ship, backward; it pushes the ship forward as a shot pushes it back;
  - the blast fields: the mine's blast;
  - `fireRate`, `energyCost`, `ammoCost` and `shotMass` as for a shot.
- **A mine hurts by its blast alone:** a weapon that lays mines must explode, and its `damage` and `impactDamage` must be 0. `explodes()` is false for it.
- **The shipped weapon `mine`** (`data/weapons/mine.json`, version 3): anchored, a trigger of 40 e, armed after 1 s, lying 45 s, at most six at once.
- **`gravityFactor` and `shotRadius` have no effect on a laid mine.** It falls as loose objects do, and its size, mass and hull are the tuning values of every mine (`0062`). A known gap against FX_R07.04's spirit, for weapons; a separate record per kind of weapon was more than this part needed.
- **The shipped weapons stay of version 2** and are migrated when read.

### The bots' data format 2

- **Five values** in `BotsDef.Behaviour`, each read by the bot (FX_R01.07):
  - `notice` (600 e): within this distance a computer ship on a path, guarding or escorting takes on a ship of another team, and a fleeing one keeps away;
  - `waypoint` (60 e): how near a point of its path counts as reached;
  - `escortDistance` (80 e): how far behind the escorted ship it keeps;
  - `mineSpacing` (120 e): how far from a mine of its team the next one must lie;
  - `bombMiss` (50 e): how near the bomb's predicted path must pass the target for it to let a bomb go.
- **A file of version 1** gets the shipped values (`BotsV1ToV2`); the sample in version 1 is `format/src/test/resources/data/v1/bots.json`.

### The enemy types (FX_R12.06)

- **Four ship classes in data**, `data/ships/enemy-drone.json`, `enemy-fighter.json`, `enemy-bomber.json` and `enemy-minelayer.json`. The prefix keeps them apart from the player classes of W8 (Scout, Fighter, Bomber, Defender).

| | Drone | Fighter | Bomber | Minelayer |
|---|---|---|---|---|
| Radius, e | 4 | 6 | 9 | 8 |
| Hull + shield | 25 + 0 | 80 + 40 | 180 + 60 | 120 + 40 |
| Acceleration, full load, e/s² | about 240 | 200 | about 160 | about 180 |
| Turn rate, °/s | 420 | 300 | 240 | 200 |
| Weapons | cannon | cannon | cannon, 8 bombs | 8 mines |

- **The cannon turret** is the turret of `0062`.
- **How a class is flown** follows from what it carries, not from a table: a gun in the first mount is fired as the duel bot fires it; a weapon whose shots explode in the second mount is dropped as bombs; a weapon that lays mines is laid. So a new enemy class needs no code, only a file.
- **The bomber** comes at its target from above, as the duel bot comes at a landed one, and lets a bomb go when the bomb's predicted path passes within `bombMiss` of the target's, at the same moment. Its turn rate was raised from 160 to 240 °/s while building: slower, it could not bring its nose down before its crash avoidance lifted it again, and never bombed in a cave.
- **The minelayer** lays a mine when the place behind it lies `mineSpacing` from every mine of its team, while it flies and has mines left.

### Computer ships in the simulation

- **Slots after the players'.** A match has, after the pilots' slots, one slot for each computer ship in play from the start, and in the mode Waves as many more as the largest wave sends in (`Computers`). A wave's ships fill the waves' slots anew; a slot may fly a drone in one wave and a bomber in the next.
- **They are ships like any other:** they move, collide, fire, land, take pads of their team and pickups, and are hurt as the players' ships are. Their controls come through `TickInput` like a player's (FX_R12.01), so a recording holds them and plays back without the bots.
- **One life each.** A ship in play from the start comes in unprotected, as the players do at the start; a wave's ship comes in with the protection of a ship that comes back, and pushes aside what stands on its place.
- **`MatchSetup.ships`** gives the classes they may fly. A match is refused when a computer ship flies a class the match lacks, carries a weapon it lacks, starts in a wall, a body or a moving body's path, or where gravity beats its engine, or when the ships and loose objects together exceed level A.
- **They neither win nor lose a duel or a race:** the duel counts the players' teams, and the race the players' ships, as for turrets.
- **The view:** `WorldView.enemy(slot)` gives the level's `EnemyDef` a slot flies, or null for a player's slot; that is what a bot reads to learn its class and its task.
- **The flight lab has none:** its world is made without pilots, and a level's computer ships are left out.

### Laid mines

- **A ship lays a mine** of a weapon that lays mines with that weapon's button: just behind it, clear of its circle, if it fits there, touching no wall, body or loose object, while level A has room and the ship has fewer of the weapon's mines lying than `maxLive`. A mine not laid takes nothing.
- **It is a mine as a level's** (kind `MINE`, the tuning values' size, mass and hull), with the team of its layer, which passes, its weapon's trigger, and its weapon's blast. Laying ends the protection of a ship that came back, as firing does.
- **Nearness sets it off only once it is armed**, after `arming`. Its blast is booked on the slot that laid it. When its time to lie is over it is gone without a blast or an event.
- **The state sum** takes a mine's layer, arming and time left only for a laid mine, so that a level's mines sum as they did.

### The mode Waves (FX_R09.01.04)

- **`MatchSetup.WAVES`** and the level mode `waves`. The players fly for one team, which the caller gives each of them: the client gives every seat team 0.
- **The waves come in order** (`EnemyWaves`). Each after its pause, counted from the start for the first and from the step its wave before was beaten for the others: when none of the ships it sent in is left. `SimEvent.WaveBegan` tells of each, with how many ships it sent.
- **The match ends:**
  - the players win when the last wave is beaten;
  - they also win when the rule set's time is up with one of them still in the match: they survived;
  - they lose when none of them is left.
- **Harder and harder** is the level's to say: its waves send more and stronger groups. The waves are finite; after the last the match is won. Whether the customer wants an endless mode is a question (below).
- **`WorldView.waves()`** with `WavesStatus`: the wave under way or coming, how many there are, the seconds until the next comes, the ships of the wave still in play, and the waves beaten. Not to be confused with `WaveState`, a shockwave.

### The bots (`ai`)

- **`Bots.computer`** makes the pilot of a computer's slot (`ComputerBot`). Each time a ship comes into play in the slot it reads `WorldView.enemy` and flies the ship as a `DuelBot` of the difficulty level, with the class, its weapons and its behaviour; the seed of each new ship of a slot is spread from the slot's.
- **The duel bot's fourth priority is now "task or attack"** (FX_R12.02). Its `Doing` gets `TASK`, of the same rank as `ATTACK`. The duel bot's task is to hunt, and it flies exactly as before: the reference sum of a bot duel did not change.
- **The behaviours as tasks:**
  - **path:** it flies its path at the cruise speed, through each point within `waypoint` and on, round on a loop and back at each end of a line, starting at the nearest point and going round a wall in the way. A ship of another team within `notice` it attacks, and then goes back to its path.
  - **guard:** it attacks the nearest intruder in its zone, even before a nearer ship outside; with no intruder it goes back into the zone and patrols there.
  - **escort:** it keeps `escortDistance` behind the ship it escorts, moving with it, and attacks a ship of another team within `notice` of itself or of that ship. With that ship gone it hunts.
  - **hunt:** the duel bot's attack, wherever the target is.
  - **flee:** it flies straight away from a ship of another team within `notice`; with none near it patrols.
- **Above the task**, as for the duel bot: keep out of a crash, dodge fire, refuel or repair.
- **It never fires or bombs at a ship that is protected** after coming back (FX_R12.10): the aim is not set for one, and both the gun and the bomb are checked every step.

### The client

- **The setup:** the mode cycles duel, race on time, race first past the post and waves, offering only a mode with levels. In the waves the row of the series chooses how hard the computer's ships fly (easy, medium, hard), and the match is one; one player is enough; a bot's seat flies a duel bot of its level on the players' team. Elsewhere the computer's ships fly at medium, as in a test play from the editor.
- **The display:** a computer ship is drawn with its class's outline in the embers' colour, and its shots in the same; player 4 shares the colour but has the fighter's outline and its mark. Each player's display shows its lives and the wave: "Wave 2 of 6 in 8 s", then "Wave 2 of 6   Enemies left 5".
- **The results:** every wave beaten, or after how many the players fell; the players' rows only; and the waves beaten and the enemies shot down.
- **The recording:** a match of the waves is recorded and played back as a duel is; its header counts the computer's slots among its slots, and its checksums cover the enemy classes and the mine weapon.
- **The shipped level:** `levels/vagbrytaren.json`, "Vågbrytaren": a planet in the middle that shelters the players (gravity role shelter), a pad on its top that fills and mends team 0, and six waves, each stronger than the one before by the hull and shield it sends in: drones; fighters; both; the bomber with two escorting drones and the drones; the minelayer with a fighter on a ring path round the planet, the fighters and the drones; and the bomber, the fighters and the minelayer. Its description is in Swedish, as every shipped level's is.

### The editor

- **The schema and the texts:** every new field has a description and a unit in `FieldTexts`, and a label and a help line in both languages in `EditorTexts`; the behaviours and the mode `waves` have words as choices.
- **`ObjectKind.ENEMY`** with the tool **Enemy** (key H) places a computer ship from the example in `data/editor/defaults.json` (an enemy fighter that hunts). It is moved, turned (its heading) and mirrored as a start point is, and drawn on the canvas as a ring with an arrow the way it points, fainter when it belongs to a group. Its panel shows every field: the behaviour as a choice, the path, zone, escort and group as text.
- **`PlayData.ships`:** the editor's check judges the computer ships with the game's enemy classes, and the mode Waves with the players on one team.
- **Not typed in the panel:** a list of records of the level is placed or drawn, never typed as a field. That was true of the object kinds; it now holds by rule for every such list, so `paths` and `waves` are not rows of the level's panel.
- **A record no tool makes yet starts empty** in the schema (`RecordFields.blank`): a path or a wave has no example in the editor's defaults until its tool comes.
- **Not built, left for W6's last part:** the tools that draw paths (FX_R11.23), compose groups and waves (FX_R11.22), and choose a ship's behaviour with what it names in the window rather than as text (FX_R12.07). Until then FX_R07.04 is not met for `paths` and `waves`, which `SchemaTest` names as awaiting their tools.

## Consequences

- **What the tests show:**
  - the formats: every new field read; each wrong value refused and named; the migrations from level 5, weapon 2 and bots 1;
  - the simulation (`ComputerShipTest`): a computer ship in a slot after the players', flying by its slot's controls; not part of the duel; a match refused for a class it lacks, a weapon it lacks, or a place in a wall; what a ship or wave names; waves one after another with their pauses, won when the last is beaten, won when the time is up, lost when no player is left; a mine laid behind its layer, armed after a second, set off by another team only, booked on its layer, gone when its time is over, falling when not anchored, and no more lying than the weapon allows;
  - the bots (`ComputerShipsTest`): the drone and the fighter hunting with their guns, the bomber bombing a landed ship, the minelayer laying its mines apart along its path, the turret firing; a looped path flown in order and a line turned at its ends, never patrolling while there is a path; a path left for a ship that comes near, and only then; a guard going into its zone and taking on only a ship inside it; an escort keeping by its ship and taking on a ship near it; a ship that flees never coming nearer; a path through a planet left to keep clear of it; no gun fired and no bomb dropped at a protected ship;
  - the simulation also shows four players on one team, the match going on while one of them is left;
  - the client (`WavesGameTest`): the mode, its level and the enemies' difficulty chosen in the setup, the wave on the display, the results of a won match, and the recording's header; four seats flying the waves together, and the recording of such a match, the computer's ships' controls with the players', playing back to the same end without the bots; and each wave of the shipped level stronger than the one before, by the hull and shield it sends in; the text walk plays a lost match of the waves in both languages.
- **Not shown by a test here:** the per-step check of a bomb against protection (the aim is already not set for a protected target, so the step check is a second guard that no test can tell from the first); the shot colour of a computer ship; the editor's drawing of an enemy (no probe image was made).
- **No reference sum changed:** the simulation of every match without computer ships and every duel bot flies as before (`DeterminismTest`, `MatchDeterminismTest` and the replay sample are untouched).
- **Only a person can judge** whether the enemies are fair and fun, and whether the waves feel harder and harder. That is the wave's human check.

## The long measurement (`EnemyLadderTest`, tagged slow)

The plan's automatic proofs for W6, for the enemies. It runs in `check`, about 40 s, and writes `ai/build/bots/fiender.md`.

- **The ladder in the waves:** Vågbrytaren, four duel bots at medium as the players with three lives each, the computer's ships at each level, eight seeds, at most 300 s. The enemies' score is the players' lives they took and ten for each wave not beaten. **A harder level must score more than the easier one in more than half of the seeds, at each step.** Every enemy type flies here, the bomber and the minelayer too.
- **The ladder in duels:** the drone and the fighter, the types that fight with a gun alone, flown as the duel bot flies them against their own type at the next level: five duel levels, both rule sets, both start places, two seeds, 40 matches a step. **The harder must win more than half.** The bomber and the minelayer do not duel; their ladder is the waves'.
- **Planets and walls:** in the waves, at most **2.5 % of the computer's ships that came into play** may die of a body, a wall or a star, whoever pushed them; in the duels, at most 7.5 % of the matches may have such a death, the bound of `0063`. A share of matches would not do for the waves: a match sends in some thirty ships, and nearly every match with one such death would count. The duels' 7.5 % of matches of two ships allows up to about 3.75 % of ships; the waves' bound holds the enemies below that.
- **The first measurement, 2026-12-02:**

| Enemies | Score per seed | Waves beaten | Players won | Ships in | Died of a body or wall |
|---|---|---|---|---|---|
| easy | 13, 8, 13, 11, 3, 5, 5, 13 | 44 | 8 | 240 | 4 (1.7 %) |
| medium | 10, 17, 19, 28, 19, 32, 16, 17 | 39 | 7 | 226 | 1 (0.4 %) |
| hard | 42, 42, 42, 42, 52, 32, 32, 32 | 26 | 0 | 143 | 2 (1.4 %) |

  - medium over easy in 7 of 8 seeds, hard over medium in 7 of 8;
  - in duels: the drone at medium beat easy 40 of 40, at hard beat medium 36 of 40; the fighter 37 and 39 of 40;
  - duels with a death by a body or wall: drone 0 of 80, fighter 2 of 80 (2.5 %).
- **The shipped waves were made gentler while measuring.** At first two medium duel bots fell in the second wave against easy enemies in half the seeds, and the medium and hard enemies both took every life, so the ladder could not tell them apart. The waves now start with three drones, then two fighters, and grow by strength to the bomber, the fighters and the minelayer together; the pauses grew from 5–10 s to 5–15 s, time to land on the pad. Whether this is right for people is the playtest's to say.
- **The existing ladder of `0063` is unchanged** by this part: medium beat easy 38 of 40, hard beat medium 36 of 40.

## Questions for the customer

1. Should the mode Waves end when the level's last wave is beaten, as built, or go on without end, each round harder?
2. The enemy types are separate ship classes with the prefix `enemy-`. Should W8's player Fighter and Bomber be the same classes as the enemy fighter and bomber instead?
3. A ship of a wave comes in protected for as long as a ship that comes back. Is that wanted, or should it come in unprotected?

## Addendum, 2026-12-02: what the reviews found

`arkitekturvakt` (`docs/waves/W6/arkitektur-fiender.md`) and `kravrevisor` (`docs/waves/W6/krav-fiender.md`) reviewed `3c6d363`, `4ec9061` and `e9e233c`.

**Done:**
- **A `null` behaviour** made the level reader, and so `Simulations.check`, throw instead of naming the field. It is now refused with `enemies[…].behaviour` named, and a test shows the check does not throw.
- **A wave with a pause of 0** could come in the same step as the wave before was beaten, so that a slot's pilot never saw its ship gone and flew the new ship with the old class and orders. A wave after another now comes at least one step after the one before is beaten; a test shows it, and fails with the old rule.
- **The players of the Waves on different teams** are refused by the simulation's check of a match; the winner is the first player's team.
- **No ship comes back once the waves are over,** as none does once a duel is over.
- **"Player slot"** in the Javadoc of `TickInput`, `Simulation.step`, `WorldView`, `Match`, `ReplayHeader` and `MatchStats` now says "slot", the players' and the computer's; `granssnitt.md` and `moduler.md` follow.
- **The constructor of `Ships` that no one called** is gone.
- **The players of the Waves on one team in the game** is now asserted by `WavesGameTest` (slots 0 to 3 on one team, the computer's slot 4 on another); a planted fault giving each seat its own team was not caught before.

**Still open, or a note:**
- **`MatchSetup` was frozen at W5** (`0064`), where new modes are additions. The new component `ships` changes the record's canonical constructor and its equality; the constructors of W5 are kept, so no caller had to change. It is a change to a frozen type, decided here.
- **Not shown by a test:** how the game draws a computer ship (its class's outline in the embers' colour; no probe image has one), and that the enemies' difficulty chosen in the setup reaches their pilots (a planted fault flying them always at medium passed every test). Both are for the playtest, and the image review when a probe is made.
- **The plan counts the deaths by planets and walls in matches;** the waves are bounded per ship. By matches, `fiender.md` gives 4 of 8 at easy, 1 of 8 at medium and 2 of 8 at hard. The unit is a question for the customer.
- **"Harder and harder"** is the shipped level's, measured by the hull and shield each wave sends; the mode does not make a builder's waves harder by itself.
- **Small numbers still in code:** `Combat.MINE_GAP` (1 e behind the ship) and the bot's factors carried over from `0063`.
- **`SimEvent.WaveBegan` has no consumer in the game yet;** a sound or a banner for it is for W9.

## Addendum, 2026-12-03: what the W6 gate's architecture review found (D1, D2)

- **D1, Javadoc.** `Simulations.check` (both forms), `Simulations.create`, `SimEvent.MatchOver` and `Bots.computer` now say what W6 made them do:
  - which names a computer ship may use (`EnemyDef.uses`), and its checks;
  - that the players of the Waves share one team;
  - that the computer's ships take the slots after the players';
  - that `MatchOver`'s winner −1 is the players' loss in the Waves;
  - when the computer's bot throws.
- **D2, number guards that did not reach W6.**
  - The editor's sweep over extreme numbers (`ExtremeNumbersTest`) never played a level: its base level put every object on one spot, so the check refused each case. Now each object has a place of its own, the planet is a star, a computer ship comes in with a wave, and the match has the enemies' ship classes. Duels, races and the Waves are played, and the test asserts that more than a quarter of its cases were played.
  - The format's walk over numbers (`NumbersTest`) also reads a test level with every W6 object, a computer ship on a path and a wave.
  - Planted faults are caught: a play that always fails, and a walk that skips turrets.

## Addendum, 2026-12-03: what the W6 gate's physics review found

The review is `docs/waves/W6/flyglabb.md`, of `9a6a186`.

- **H1, what a ship coming in pushes aside goes into room.**
  - **Before:** a ship of a wave, a computer ship at the start, and a ship that comes back to a taken start point or place all push aside what stands where they come in (`Respawns`). The push went straight away from the place, whatever lay there. A player or another ship of the wave could so end with its middle in a wall, and stay there. Under Modern a wave with such a ship was never beaten.
  - **Now:** each ship and loose object in the way goes 1 e clear of the incoming ship, as before. It goes straight away from the place if it has room there, and otherwise in the nearest of 32 directions round the place that has room: touching no wall and no body, with no wall between it and the place.
  - **With room in no direction** it stays where it is. The collisions then push the two apart as they push any two ships that overlap: along walls, never into them.
  - **Nothing else moves differently:** when the straight way has room, the push is the same to the bit, so no reference sum changed.
  - **Tests:** `RespawnTest.aShipPushedOffAStartPointBesideAWallGoesWhereThereIsRoomNotIntoTheWall` and `ComputerShipTest.whatLiesWhereAShipOfAWaveComesInIsPushedAsideIntoRoomNeverIntoAWall`. Both fail with the old push. A planted fault that takes every place as having room is caught by both; one that forgets that a place may touch a wall is caught by the second. A planted fault that forgets a wall between the place and the new spot is caught by none: such a wall must fit in the 1 e between the two circles.
- **H1, room round a computer ship's place.** A match is refused when a computer ship's place, which fits the ship, leaves no room for a ship it pushes aside when it comes in. The room is the ship's radius and twice the largest ship's, a player's or the computer's, plus 1 e, clear of walls and bodies, as a race's gate has had since W5 (`LevelRules.computerShips`, the problem `enemies[…] (room for a ship pushed aside): …`). So on a level the check passes, a ship pushed aside goes straight away and has room. Loose objects may be larger than any ship; for them the push into room above is the guard.
  - **Not refused:** two places of one wave that overlap. With the room, the second ship pushes the first aside into room, as it would a player.
  - **Test:** `ComputerShipTest.aComputerShipsPlaceNeedsRoomForAShipItPushesAsideWhenItComesIn`, which fails without the rule. `Simulations.check(MatchSetup)`'s Javadoc says it.
- **W5's open note N4, the push-out from inside a wall, is fixed.** At the end of a move, `Mover` pushed a circle away from the nearest point of each wall edge it overlapped. With its middle inside the wall, that drove it deeper in, to a radius deep, where it counts as only touching and stays: H1's burial lasted because of it.
  - **Now** a circle that touches or overlaps a wall edge whose wall holds its middle is first led out across that wall's nearest edge, to a radius outside, and loses its velocity into the wall.
  - **Its reach:** only walls with an edge within the radius are asked, so a middle deeper in than the radius is not found. It is asked only of a circle that touches a wall, and no shipped run has a middle inside a wall, so no reference sum changed.
  - **Test:** `MoverTest.aCircleWhoseMiddleIsInsideAWallIsLedOutOfItNotDeeperIn` (middles 0.5, 3 and 5.5 e inside, still and moving in), which fails with the old push-out. A planted fault that keeps the velocity into the wall is caught.
- **B1, the minelayer ran into its own fresh mines.** A mine was laid just behind the nose, whatever way the ship moved, and the impact of a ship set off a mine not yet armed: its hull is 1. In the reviewer's 48 matches the minelayer's own mines took 19 of its 58 deaths.
  - **Where a mine is laid:** an anchored mine is now laid behind the ship's motion, 1 e clear of its circle, so the ship moves away from it whichever way its nose points; behind the nose only when the ship is still. A mine that is not anchored is laid behind the nose as before: it leaves backward along the nose at the muzzle speed, and so moves away from the ship from there.
  - **What a mine not yet armed does when touched (decided):** it is solid and nothing more. What runs into it bounces off it, and is hurt by the impact as by any anchored or loose object, but the mine takes no harm from the impact. A shot, a blast's damage near its centre and a strong enough shockwave still set it off, as they do an armed mine: only touching is made safe. Once armed it is as before.
  - **Not changed:** a ship of the mine's team that runs into an armed mine still sets it off by the impact; only nearness lets the team pass. The ring guard that flies the minelayer's path rammed its team's mines 17 times in the review. Whether "lets its team pass" should also cover a ram is a question below. The bot still measures its spacing behind its nose; when it moves backward its anchored mine now lies on the other side of it, about two radii from where it measured.
  - **Tests:** `ComputerShipTest.aShipMovingBackwardLaysItsAnchoredMineBehindItsMotionAndDoesNotRunIntoIt` and `aMineNotYetArmedTakesNoHarmFromWhatRunsIntoItAndGoesOffOnceArmed`; each fails with the old rule.
- **B3, a moon passed through an anchored laid mine (decided: it is not laid there).** Nothing moves an anchored mine, and a body on its circle does not push it aside, so a level may not place one in a moving body's way (`0062`); laying skipped that rule.
  - **Now** an anchored mine is not laid where it would lie in the way of a body that circles a centre that stands still, by the same rule as the level's check, which the two now share (`Bodies.inPathOf`). As for any mine that is not laid, the ship keeps its round. A mine that is not anchored may be laid there: the moon pushes it aside, as any loose object.
  - **Why not let the body set it off:** the rule already holds for the level's own mines and turrets, and a blast set off by a moon would be booked on the layer at a time the layer did not choose.
  - **Not covered, as in the level's check:** a moon of a body that itself moves sweeps no fixed ring. Both check only where such a moon is now. No shipped level has one.
  - **Test:** `ComputerShipTest.anAnchoredMineIsNotLaidWhereAMovingBodyWouldPassThroughIt`, which fails with the old rule. A planted fault that makes the shared rule find no way is caught by it and by three tests of the level's check.

## Addendum, 2026-12-03: the W6 gate architecture review's notes N1, N3 and N5

The review is `docs/waves/W6/arkitektur.md`, of `9a6a186`. Weapon format 3 and level format 6 are not yet frozen, so these are settled before they are.

- **N5, a weapon without a name, and a list given as null.**
  - **A weapon's `id`** must now be given and not blank (`DataChecks.weapon`, `id: must not be empty`). A file with `"id": null` was read, and the match's check then threw in `Ships.shotMass`. This holds for a weapon file of any version, as it is checked after the migration; a weapon of version 2 without a name could not be used either, since ships and turrets name their weapons. The match's check also names such a weapon made in memory, `weapons[i].id: must not be empty`, and judges nothing more, so it does not throw. Other data files with an id, the ship class among them, are frozen at W5 and keep their rules; a nameless ship class made in memory can still make the check throw.
  - **A list or a map given as null, and an entry of a list given as null,** are refused in every file as before, but now named: `walls: must be a list, not null`, `paths[0].points[1]: must not be null` (`JsonCodec`). The reader walks the document along the record type it is to become, before the library builds it, so every format is covered alike. Nothing that was read before is refused now: the records copy their lists and maps, which never took null.
  - **Not done:** number bounds for weapons, which the review also raised. A weapon is the game's own file; its values are the game's tuning, checked to be meaningful, not bounded as a builder's level is.
  - **Tests:** `FormatsTest.aWeaponWithoutANameIsRefusedNamingItsId`, `FormatsTest.aListOrAnEntryOfOneGivenAsNullIsRefusedNamingIt` and `LevelRulesTest.aMatchWithAWeaponWithoutANameIsRefusedNamingItAndTheCheckDoesNotThrow`; each fails without its change.
- **N1, a turret given a weapon that lays mines (decided: refused).** A turret fires a shot of its weapon; of a weapon that lays mines, that shot did no damage, never went off and lived 45 s, so the field had no useful effect (FX_R07.04). The match's check now refuses it, `turrets[…].weapon: '…' lays mines, and a turret fires shots`. A turret that lays mines is not built; if one is wanted, it is a new decision. Test: `TurretTest.aTurretGivenAWeaponThatLaysMinesIsRefusedAndEveryOtherShippedWeaponIsTaken`, which tries every shipped weapon and fails without the rule.
- **N3, a path's points outside the field (decided: refused).** A ship sent to such a point flies into the edge. The level's check now names each, `paths[…].points[i]: outside the playing field`; a point on the edge is in the field, as for every other placed thing. The editor shows the problem on the path. A point inside a wall is not refused: a ship reaches a point when it comes within `waypoint` (60 e) of it, so a point just inside a wall can still be reached, and how deep is too deep depends on the wall. Test: `ComputerShipTest.aPathsPointOutsideThePlayingFieldIsAProblem`, which fails without the rule. The editor's sweep over extreme numbers had its path half outside the field; it is placed inside now.

## Addendum, 2026-12-03: what the W6 gate's level review found

The level review is `docs/waves/W6/banor.md`.

- **H1, a stranded player could lock the Waves.** Both shipped rule sets have no time limit, and the rule that brings back a ship landed with an empty tank ran only in races. A player that landed dry off a pad could neither lift off nor be reached when the enemies left never came near, and the match never ended.
  - **Now, in the Waves,** a player's ship that has sat landed with an empty tank, in a match where fuel is burnt, for as long as a destroyed ship waits to come back (`respawn.delay`, as in the race) comes back as a destroyed ship does (`Respawns.comeBack`): at its own start point, or a checkpoint pad's place, at rest, fuelled and mended, protected for its while, and with its lives kept. There is no time penalty: the race's is about race time. The computer's ships are not brought back. A bot's seat is a player's, so it comes back too.
  - **The count** is a small shared helper, `Stranded`, which the race now uses as well, with its state sum as before. In the Waves the counts are part of the state sum, so a Waves match's sum changes; no test held one.
  - **The duel is unchanged:** a dry, landed duellist stays, as W5's telemetry review (D1) left for the customer.
  - **Test:** `ComputerShipTest.aPlayerLandedWithAnEmptyTankInTheWavesComesBackAtItsStartWithItsLives`, the reviewer's case: a dry, landed player and one enemy left that never comes near. It fails without the rule, and with the rule turned off in the Waves.
- **B1, a bot could not refuel on Vågbrytaren's pad.** The pad stands 15 e above the planet, so the coasting path of a bot sinking onto it ends on the planet, and the bot's crash avoidance thrusted it up on every landing. Its exception for the pad it wants covered walls only. Now, sinking onto that pad, a path that ends on a body in the column under the pad is no danger either: the pad comes first. A pad on a flat floor flies as before, and the reference sum of a bot duel did not change. Test: `BotFlightTest.aBotLowOnFuelLandsOnAPadThatStandsOnAPlanetAndFillsUp`, on Vågbrytaren made a duel's with a burn rate ten times the shipped one, at each difficulty: the bot runs low, lands on the pad and fills up. It fails with the old exception.
- **B2, a ship above a landed target hung still at any distance.** Within 45° of a landed target's "up" a ship stops thrusting and only aims, so that its shots fall on the target. In a pull that is falling toward the target; beyond every body's range nothing pulls, and two drones of Vågbrytaren's first wave hung so for half an hour without a shot.
  - **Now,** where nothing pulls the ship, it holds only within its gun's reach, its weapon's muzzle speed times the shot's life (1,800 e for the cannon), and farther off it flies to its standoff point above the target, as it does when it is not above. In a pull it holds as before.
  - **Why not the reach everywhere:** tried first, it changed how a bot falls on a landed target in a uniform pull, where holding already brings it nearer, and the easy bot on Gruvan no longer finished a ship that sat still within the four minutes `DuelLevelsTest` allows; it had taken 230 s before.
  - **Test:** `ComputerShipsTest.aDroneFarAboveALandedShipComesWithinReachOfItsGun`: a drone 2,500 e above a landed player, beyond the planet's pull, comes within its gun's reach at every difficulty. It fails without the change (at medium the drone came no nearer than 2,379 e). The reference sum of a bot duel and the other bot tests are unchanged.
- **N7, the long measurement counted survival as a win.** `EnemyLadderTest` played the Waves under a rule set limited to 300 s, so a match still on then was won by the rule for the time, and a match that could not end looked like a win. It now plays under the shipped rule set, which has no time limit, and stops at 300 s itself. `fiender.md` counts a win only when the last wave was beaten, a loss when no player was left, and lists the seeds of the matches still on at the limit apart. The enemies' score per seed is as before, so the ladder's comparison is unchanged. Telling a match that cannot end from one that is merely slow is not cheap, so an undecided match is reported, not failed.
- **Measured after the fixes** (`./gradlew :ai:slowTest` on `6b61634`, 2026-12-03; both ladders pass):
  - `BotLadderTest`, the duel bots of `0063`: unchanged. Medium beat easy 38 of 40, hard beat medium 36 of 40, hard beat easy 40 of 40; matches with a death by a body or wall: easy 5 of 120, medium 3, hard 2.
  - `EnemyLadderTest`, the Waves on Vågbrytaren, 8 seeds a level, stopped at 300 s:

| Enemies | Score per seed | Waves beaten | Players won | Players lost | Still on at 300 s (seeds) | Ships in | Died of a body or wall |
|---|---|---|---|---|---|---|---|
| easy | 11, 2, 11, 12, 12, 1, 12, 14 | 42 | 2 | 0 | 6 (0, 2, 3, 4, 6, 7) | 233 | 0 |
| medium | 17, 30, 18, 16, 15, 21, 17, 13 | 39 | 0 | 0 | 8 (all) | 233 | 0 |
| hard | 32, 42, 32, 30, 42, 30, 32, 27 | 30 | 0 | 5 | 3 (3, 5, 7) | 170 | 0 |

  - Medium scored more than easy in 7 of 8 seeds, hard more than medium in 8 of 8. The duels of the drone and the fighter: 40, 36, 37 and 39 of 40.
  - **Most Waves matches are still on at 300 s.** They were counted as won before. Whether they would end, and how, is not measured here; the telemetry review's longer runs are the place for that.
  - **The minelayer's own mines,** in the telemetry review's runs with four medium players, both rule sets, the three enemy levels and seeds 0–9, up to 1,800 s (60 matches, its `WavesProbe` run against this branch): before, 23 of the minelayer's 67 deaths involved its own mines (19 rams, 4 blasts of its own side); now 2 of 76 (no rams, 2 blasts of its own side). It laid 665 mines against 580.

### Questions for the customer, from the W6 gate's fixes

1. **A dry player in the Waves:** should a player stranded on an empty tank come back at its start with its lives, as built, lose a life, or stay where it is?
2. **A mine and its own team:** a mine lets a ship of its team pass when it comes near, but a ship of its team that runs into an armed mine still sets it off. Should "lets its team pass" cover a ram as well?
3. **A mine not yet armed** is now solid and harmless to touch, though a shot or a blast still sets it off. Is that what arming should mean?
4. **A turret that lays mines** is refused. Is such a turret wanted, as a new kind of object?
5. **A turret's lead** now knows the level's drag but not a zone's drag or current, nor gravity. Should a higher difficulty of turret lead for those?

## Addendum, 2026-12-03: the W6 gate's second architecture review: D3 and notes

The review is `docs/waves/W6/arkitektur-runda-2.md`, of `f09a0e5`. Its D3: a value given as null in a text or record field escaped the readers as a `NullPointerException`, and levels made in memory with such a field made both `Simulations.check` methods throw. It is older than W6.

- **D3, the readers.** Every reader now refuses a value given as null, naming its field: `edge: must not be null`, `players[0].keys.FIRE: must not be null`. This holds for a text, a record, and an entry of a list or a map alike, as it held for lists since the addendum on N5 (`JsonCodec.nulls`). A number or a truth value given as null was refused before, by the library, which names it.
  - **Null by design, and so read as before:** `BodyDef.orbit` (a body that stands still), `BodyDef.star` (a planet or moon), `OrbitDef.around` (an orbit round a fixed point) and `WeaponDef.mine` (a weapon that fires shots). These are the only fields whose Javadoc says they may be null. The shipped files hold null in the first three, and a weapon of version 2 gets a null `mine` from its migration. Every other field the Javadoc describes is given in every file: the computer ship's `path`, `zone`, `escort` and `group` and the pickup's `weapon` are empty when unused, not null, and the level's `description` and `builder` were already refused as null. `JsonCodec.MAY_BE_NULL` lists the four; a fifth needs a decision note.
  - **What was read before and is refused now:** a level's `name`; the `id` of a ship class, a rule set or a sound; a tuning value; a key of the settings or of a profile (`keys.FIRE`); and, in a settings file of version 1, `effects`, which the migration read as a share of 0. Everything else the walk sets to null was already refused or threw.
  - **Why no format gets a new version,** though ship format 3, profiles format 1 and the settings are frozen (`0064`): the game never writes such a file, and none could be used whole. A null tuning value made the check throw where it was looked up. A nameless ship class could not be named by a computer ship, and made the match's check throw. A nameless rule set could not hold a best time, which needs its id. A null key stood for no key, which the format writes by leaving the action out. This is the kind of tightening `0064` recorded for whole numbers and this note's addendum on N5 for a weapon's id. It reverses that addendum's sentence that the ship class keeps its rules, for a null id; a blank id is still read.
  - **A player's file** with such a null (settings, profiles, best times) is set aside and replaced with the defaults, as any broken file is (FX_R19.10).
  - **Test:** `NullsTest.everyFieldOfEveryShippedAndSampleFileGivenAsNullIsRefusedNamingItUnlessNullByDesign`. For each of the 64 shipped and sample files (every format and every old version kept as a sample, a sample of the profiles among them), it sets to null every field, one of each, and the first entry of every list: 3,522 cases. Each must be refused naming the field, or be one of the four and read; any other exception, and any other null that is read, fails it. A field a migration drops may hold anything. A new file or field is walked without a change to the test. Planted faults, each caught by it: the codec's refusal of a null field switched off (288 failures), a level's `name` added to the four (20), the refusal of a null entry of a map switched off (387), and the version 1 settings' `effects` taken as before (1).
- **Found while fixing D3: bytes that are no text.** A file whose first bytes look like UTF-32 and that then holds no character (twelve bytes, such as a file broken on the disk) made every reader throw an `UncheckedIOException` from the library's decoder: not a `FormatException`, so a player's settings file of that kind stopped the game. Every reader now refuses it, naming the file: `settings.json: not valid text: …`. An error of the disk itself is still an `UncheckedIOException`, as before. Test: `FormatsTest.aFileWhoseBytesAreNoTextIsRefusedNamingTheFileInEveryReader`, over all eleven readers, which failed before the change.
- **D3, the checks of a level or a match made in memory.**
  - **A level:** `LevelChecks.structure`, which both `Simulations.check` methods run first, now names a level's `name`, `edge`, `fuel` and `gravityRole`, and a zone's `gravity` and `current`, given as null (`name: must be given`, `edge: must be one of …`, `zones[…].gravity: must be given; (0, 0) for none`). The value lists took no null and threw, as did a zone's pull. Every other field already had a check of its own, or the record's constructor takes no null.
  - **A match:** `check(MatchSetup)` names a ship class of `MatchSetup.ships` whose id is null or blank, `ships[i].id: must not be empty`, and judges nothing more, as it does a weapon without a name. A computer ship names its class by that id, and the search threw (`Computers.classOf`). A player's class is not named by anything, and is not judged.
  - **Tests:** `NullFieldTest.aLevelMadeInMemoryWithAFieldGivenAsNullIsNamedByBothChecksAndNeitherThrows` walks every field that holds no number, one of each, through every shipped level and the editor's start level. 165 levels result that the records' constructors take; each is run through `check(level)` and through `check(MatchSetup)` in each mode the level names, with the shipped ship classes and weapons. No check may throw, and both must name every field but the three that may be null. `NullFieldTest.aMatchWhoseComputerShipClassHasNoNameNamesItAloneAndTheCheckDoesNotThrow` gives an enemy class of the Waves on Vågbrytaren the id null, empty and blank. Planted faults, each caught: a null edge let through to the value list (26 throws), a zone's null pull let through, a level's null name let through (named by neither check), and the class's id left unread (the check throws).
- **D3, what a player met.** The settings, the profiles and the best times are read by stores that caught only a `FormatException`, and the editor's `open` likewise. Now each catches any error from reading the file, the player's directory's own read among it, and reports it as a format error: a store sets the file aside, starts with the defaults, logs it and says so in the main menu (FX_R19.10); the editor names the file and the reason in its status line and logs the cause, and the level open before stays open. This is what the game's own-level loading already did. With the readers fixed, a file's content no longer throws anything but a `FormatException` there; the guard is for what is not foreseen.
  - **Tests:** `GameSessionTest.aPlayersFileWithANullWhereItsFormatTakesNoneIsSetAsideAndTheGameStarts` (the review's case, a settings file with `"language": null`, and a profile with a null colour), `GameSessionTest.aPlayersFileThatCannotBeReadAtAllIsSetAsideAndTheGameStartsWithTheDefaults` (settings, profiles and best times whose reading throws) and `EditorWindowTest.anOwnLevelWithANullEdgeOrThatCannotBeReadIsNamedWhenOpenedAndTheEditorGoesOn`. Planted faults, each caught: each of the three stores and the editor's `open` catching only a format error, as before.
- **N1, the Javadoc.** `Simulations.check(MatchSetup)` now names the two checks it left out: a race on a level without a gate, and the level's loose objects, containers, mines and turrets with the players' ships and the computer's slots against level A (one slot for each computer ship in play from the start and, in the Waves, as many as the largest wave sends in). `SimEvent.MatchOver` says how a race ends: when every racer has finished, when the first has in `race-first`, or when the time is up, the winner being the team of the fastest finished time, −1 when none finished. `LevelRules.problems(MatchSetup)`'s own Javadoc lists what it checks, in its order. No behaviour changed.
- **N2, the sweep over extreme numbers counts each mode.** `ExtremeNumbersTest` asserted only that more than a quarter of its 625 cases were played, over all modes; with the Waves dead, 182 would still have passed. It now also asserts that each of duel, race and the Waves plays more than a tenth (91 each today). Planted fault: the Waves' players put on two teams, so that the check refuses every match of the mode; the test fails with "waves: 0 of 625 played", and the old assertion alone passed it.
- **N3, the push's gap is one value.** What a ship coming in pushes aside goes 1 e clear of it; the match's check asks for the same 1 e in its room round a race's gate and a computer ship's place. The three literals are now one constant, `Respawns.GAP`, used by the push and by both rules of `LevelRules`. Nothing moves differently. Test: `ComputerShipTest.aShipOnAComputerShipsPlaceAsNearAWallAsTheCheckAllowsIsPushedStraightAway` finds the place nearest a wall that the check allows (983 e, for a drone among Fighters beside a face at 1,000 e), puts a Fighter on it, and asserts that the wave's drone pushes it straight away, 11 e. A planted fault that widens the push's gap alone is caught by it, and by no other test of `ComputerShipTest`, `RespawnTest` and `RaceTest`.
- **The documents that lagged (round 1's N7).** `moduler.md` now counts the lab's twelve scenes (`Lab.scenes()`; the objects of W6 were the twelfth), and its `session` row and `granssnitt.md`'s `Replay` row say that the game records the lab and its matches in every mode, duel, race and the Waves, as `GameMatch` does for each match it plays.

## Addendum, 2026-12-03: the W6 gate's second physics review: B4 and N2

The review is `docs/waves/W6/flyglabb-runda-2.md`, of `f09a0e5`.

- **B4, the check sees the walls of play.** Both `Simulations.check` methods built their walls from the level's own only. The game also has the slab under each pad (20 e deep) and, where the edge is a wall, the wall round the field (`Edges.walls`). A start point 3 e into the wall round the field (so since W1), a bomber placed 4 e into it, a bomber 4 e into a pad, and a bomber with its middle 10 e down in a pad's slab all passed; in play the last stayed in the slab for 0.47 s.
  - **Now** `LevelRules` judges every place against the walls `World` builds: a start point, a race's gate, a loose object, a container, a turret, a pickup, a mine, a computer ship's place, the room round it and round a gate, and the seams of a wrapping edge. A place outside the field is named once, as outside the field, not also as inside the wall round it.
  - **The sentence of the addendum on H1,** "on a level the check passes, a ship pushed aside goes straight away and has room", now holds beside the wall round the field and beside a pad too.
  - **Every shipped level and sample still passes as before.** Both checks were run, before and after, on the twelve shipped levels, the editor's start level and the format's seven level samples, with each of their modes (`race` also as `race-first`), both shipped rule sets, and one to four players: 242 cases, the same result in each. The editor's start level has one problem in both, its fourth start point touching its own wall; it is a template, and the editor's new level is checked to have none (`CheckTest`).
  - **Tests:** `LevelRulesTest.aStartPointInTheWallRoundTheFieldOrInAPadIsAnError` (3 e into the wall round the field, 3 e into a pad; a radius off, standing on the pad, and a wrapping or soft edge pass) and `ComputerShipTest.aComputerShipsPlaceInTheWallRoundTheFieldOrInAPadIsAProblem` (a bomber 4 e into the wall round the field, without room at 20 e and with room at 28 e; 4 e into a pad, 10 e down in its slab, without room at 20 e above it and with room at 28 e). Both fail with the old wall list planted back.
- **N2, the turret's meeting under drag no longer gives up near the root.** Near the root, rounding left the shot's way about an ulp of the distance short of the ship's (−1e-13 e), and each of Newton's steps then moved the time by one ulp; after 32 rounds it returned no meeting, and the turret passed over that ship for a step. The review counted 35 in 300,000 cases. A shot that falls short by less than a trillionth of the distance (`Turrets.CLOSE_ENOUGH`, 1e-12) now meets the ship; the meeting moves by about a picosecond. Run again with the review's sweep (seed 20261203, 300,000 cases, the drag drawn from 0.0001 to 1): 138,133 meetings found and none missed. Test: `TurretsTest.theMeetingUnderDragIsFoundWhereRoundingLeavesAGapNewtonsStepsCannotClose`, the first six cases the sweep missed, two of them the review's traced ones, given to the bit; each gave no meeting before the change, and must now give the one a scan and halving find, to a billionth. Without drag the turret's aim is unchanged.
- **The lab** (`./gradlew labb`, after these changes): its numbers and its five plots are byte for byte those of the second physics review at `f09a0e5`; only the three step times differ.

## Addendum, 2026-12-03: the W6 gate's third architecture and physics reviews

The reviews are `docs/waves/W6/arkitektur-runda-3.md` and `flyglabb-runda-3.md`, of `825bc92`. Neither found an Obstacle; the physics review found no Defect.

- **N7, a tuning set without a value.** A tuning set made in memory that lacked one of the simulation's values, or held null for it, made both `Simulations.check` methods throw, from `TuningSet.value`. Both now name each such value first and alone, `tuning: missing value 'ship.radius'`, and judge nothing more, as the match's check does a weapon without a name. So the check never throws, whatever the level, the match's classes and weapons, or the tuning set hold. The game's own tuning is checked for every name when it is read, so only a set made in memory met this. Test: `NullFieldTest.aTuningSetThatLacksAValueOrHoldsNullForItIsNamedByBothChecksAndNeitherThrows`, both ways and through both checks; a planted check that sees only a missing set, not a missing value, is caught.
- **N8, one place for the walls of play.** `Edges.inPlay(level)` gives the level's own walls, its pads' slabs and the walls round the field; the world and the check both take their walls from it. Nothing moves differently. W7's doors are to be added there, so that the check judges places against them too.
- **N9, N10 and the physics' N11:** the comments on a version 1 settings file's `effects`, and on how far `Turrets.CLOSE_ENOUGH` moves a meeting, now say what the code does ("about a picosecond" above is loose: the shift is a distance over the speed at which the shot gains, well under a nanosecond in the review's sweeps). The editor names the kind of error when a file cannot be opened and the error carries no message. `granssnitt.md` says that `MatchSetup` and `ShipStatus` were frozen at W5 and changed in W6.
- **D5, the freeze draft's three false sentences,** are corrected in `0069` as the review gave them.
- **What the third requirements review found** (`krav-runda-3.md`), no Obstacle and no Defect:
  - **The enemy ladder as described in the addendum on the level review** (a 300 s limit, "an undecided match is reported, not failed", 7 and 8 of 8 seeds) is overtaken by `58f88d1`. The ladder now plays each Waves match on to 3,600 s, a match still on there fails `EnemyLadderTest.everyMatchOfTheWavesEndsWonOrLostBeforeTheLimit`, and harder enemies took more in 6 and 7 of 8 seeds. All 24 matches ended: the players won 8 and lost 0 against easy enemies, won 6 and lost 2 against medium, and lost 8 against hard.
  - **The count "a level's `name` added to the four (20)"** in the addendum on D3 was overtaken by `6b05ade`: the level check now names a null name too, so that planted fault is caught by the check's tests rather than by `NullsTest` alone.
  - **The Waves' render test** compares the whole image within the tolerance of every render test (46 pixels at 1280 × 720). It sees the wave's line and the radar's marks, but not the edge arrow, which changes 40 pixels. It is named for what it shows. That the edge arrow points at a computer ship in the Waves is not tested (FX_R08.14 is shown for duels); this is an open point of the gate.

