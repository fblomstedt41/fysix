# 0084 The mother ship of W8

**Status:** in force, with an addendum after the gate's reviews (2026-12-10, `0088`). 2026-12-09. Wave W8, part C. Changes `format.api` (ship format 5: `ShipDef.mother`, `MotherDef`, `PartDef`; level format 8: `LevelDef.motherShips`, `MotherShipDef`; tuning format 8: `camera.fightDistance`; `MissionFields.isPart`), `sim.api` (`WorldView.motherShips()`, `MotherShipState`, `FreeBodyState.Kind.PART`), `editorcore.api` (`ObjectKind.MOTHER_SHIP`) and `clientcore.api` (`EditorSession.Tool.MOTHER_SHIP`). All are additions as `0034` counts them, but for ship format 5, a new version. Written in English at the customer's request.

## Context

W8's plan (`docs/genomforandeplan.md`, "W8 Lag, lägen och skepp") brings "moderskepp i delar, med kameran som zoomar ut inför det", and as its automatic proof for it: the camera frames a mother ship within fighting distance. The requirements:

- **FX_R03.12:** a mother ship of parts (hull sections, turrets, shield generator, engine, core), each with its own hull, destroyed one by one.
- **FX_R07.03.17**, a row of FX_R07.03: the mother ship as a level object, with parts, weapons and behaviour.
- **FX_R12.08:** it moves sluggishly, its turrets aim one by one, it can launch fighters, and it changes behaviour as parts are knocked out.
- **FX_R08.04:** when an enemy ship at least five times longer than one's own is within fighting distance, the camera zooms out to show all of it.
- **FX_R07.12** (Kan): a large ship may have a weak gravity of its own.
- **FX_R03.13** (Kan): a mother ship flown by two players.

It is built on what exists: the turrets of `0062`, the computer ships and their slots of `0065` and `0079`, the loose objects and their collisions, the shockwaves of `0048`, and the camera of `0015` and `0017`.

## Decisions

### One rigid body whose parts are anchored loose objects

A mother ship is one rigid body: a place, a heading and a velocity, moved by the simulation itself as a door is, and flown by no slot. **Its parts are circles fixed in its frame, and each is a loose object of the new kind `PART` while it stands:** anchored, with the hull its class gives it, moved each step by its ship to where the ship's pose puts it, with the ship's velocity at that point (the ship's velocity and its turn). So everything that already meets an anchored loose object meets a part, and nothing new was needed for most of it:

| What | How it meets a mother ship |
|---|---|
| A ship | bounces off a part as off an anchored object, by their velocities relative to each other (the part's is the ship's there); the impact hurts both above the threshold, as between ships; the mother ship gives way to nothing |
| A loose object | the same |
| A shot | stops at the first part on its way and hurts it by its damage and the energy of the hit, as an asteroid |
| A beam | the same, as it stops at the first loose object |
| A homing missile | hits a part as any shot does; **it does not seek a mother ship**, which is no ship of a slot (below) |
| A shockwave | hurts the parts near its centre, as loose objects; it pushes none, as none is pushed that is anchored |
| A body | the mother ship never moves to where a part would touch a body where it will be after the step, or lie in the path of a body circling a still centre; the check refuses one that starts there (below) |
| A wall, the field's edge, another anchored object | the mother ship never moves to where a part would touch one; it turns where it stands if that fits, and stops |
| A door | a door is a wall where it stands: the mother ship does not move into it. A door that closes onto a mother ship is not handled; no shipped level has one |

The alternative, a shape of its own that every kind of hit must learn, would have touched every collision in the simulation. The parts as loose objects touched four: `Combat.hurtObject` lets the mother ship take the damage through its shield; `Combat.setOff` tells it of a part lost; `Combat`'s shot walk lets no shot of a mother ship's turret hit a part of its own ship; and `Explosions` explodes a part as an object of its mass with no shrapnel, its wave sparing the rest of its ship.

### Ship format 5: what makes a class a mother ship

`ShipDef` gets `mother` (`MotherDef`), last, null for a ship of one piece. A version 4 file is a ship of one piece; one that holds the field is refused (`ShipV4ToV5`; sample `format/src/test/resources/data/v4/ships/scout.json`). The format 4 constructor is kept. `MotherDef`:

| Field | What it is |
|---|---|
| `parts` | its parts (`PartDef`): a name, a kind, a place in the ship's frame, a radius and a hull; a turret also its weapon, the middle of its view, its view and its turn rate; a hangar its door's direction. Exactly one core; each within the class's radius; no field set that its kind does not use |
| `maxSpeed` | its top speed |
| `sight` | how far it sees a ship of another team: one it hunts, and it launches only while one is within this |
| `standoff` | how near it comes to the ship it hunts |
| `launchShip`, `launchEvery`, `launchMost`, `launchTotal` | the class of its fighters, the seconds between launches, the most in play at once (at most 16), and how many its hangar holds; a ship that launches needs a hangar |
| `pull`, `pullRange` | its own weak gravity at its radius, and how far it reaches (FX_R07.12) |

Of the class's own fields it uses the outline, the radius (how far its farthest part reaches), the mass and the engine's force (its acceleration), the turn rate, the shield, its pause and its rate, and the weapons (those its turrets fire). **The hull, the energy, the fuel and the equipment of a class with parts are not read:** each part has its own hull, and a mother ship needs no energy or fuel. A class with parts carries no equipment and no magazines. The check of a class is `DataChecks.mother`.

**Why the ship format and not a file of its own:** the classes already reach the simulation through `MatchSetup.ships`, the game's data through `GameData.ENEMY_SHIPS`, the editor's check through `PlayData.ships`, and a recording's checksums through `DuelRecording.DATA`. A new format would have needed each of these again.

### The shipped mother ship: `data/ships/enemy-carrier.json`

349 e from stern to bow, 29 fighter lengths; radius 180; mass 400; engine 3 200 (8 e/s²); turn 8 °/s; top speed 25 e/s; shield 200, recharging at 25 a second after 4 s without damage; sight 2 000 e, standoff 500 e; turrets of the spreader (450 e); fighters: up to 4 drones, one at a time, every 20 s; pull 6 e/s² at its radius, reaching 700 e.

| Part | Kind | Place (x, y), e | Radius | Hull |
|---|---|---|---|---|
| `bog` | hull | 150, 0 | 28 | 150 |
| `babord1`–`5`, `styrbord1`–`5` | hull | 115, 60, 5, −50, −105 along x; ±42 | 32 | 120 |
| `sköld` | shield | 102, 0 | 20 | 150 |
| `pansar` | hull | 62, 0 | 20 | 500 |
| `kärna` | core | 15, 0 | 24 | 300 |
| `hangar` | hangar, door to starboard | −40, −66 | 18 | 100 |
| `motor` | engine | −150, 0 | 26 | 200 |
| `framtorn-babord`, `-styrbord` | turret, spreader, view 220° centred 60° to its side, 90 °/s | 75, ±82 | 10 | 80 |
| `aktertorn-babord`, `-styrbord` | the same, centred 120° to its side | −95, ±82 | 10 | 80 |

So the core lies deep: the bow, the shield generator and the armour cover it from ahead, the hull sections from the sides, and the engine from astern, where a gap of 20 e between the sections opens on it once the engine is gone.

### What each part's loss does (FX_R12.08)

| Lost | What it does |
|---|---|
| A hull section | it is gone from the shape: what it covered is open to fire |
| A turret | that turret aims and fires no more; the others go on |
| The last shield generator | the shield is gone for good. **While a generator stands, the shield takes the damage of every part first, and the core takes none at all**; what the shield cannot take of a hit on the core is lost |
| The last engine | the ship brakes to a halt at its acceleration and moves and turns no more |
| The last hangar | it launches no more fighters |
| The core | the whole ship is destroyed: every part left breaks up, each told of as destroyed (`ObjectDestroyed`, booked on the one who destroyed the core), and the ship explodes at its centre as an object of its class's mass (a medium wave for the shipped one); the ship itself is told of as destroyed by its own name |

A part lost explodes as an object of its mass (its share of the class's by its area), with no shrapnel, and its wave spares the rest of its ship, so that one part's loss does not take its neighbours. Ships of the mother ship's own team do not hurt its parts unless the rules let teammates hurt each other.

### How it moves, aims and launches (FX_R12.08)

- **Behaviours** (`MotherShipDef.BEHAVIOURS`): `guard`, it stays where it is, keeping its heading; `path`, it follows a path of the level, round on a loop and back at each end of a line, taking the next point within its radius of the one it flies to; `hunt`, it turns toward the nearest ship of another team within its sight and closes to its standoff.
- **Sluggish:** it turns at most its turn rate; its velocity changes by at most its acceleration toward the speed its behaviour asks along its nose, as far as its nose faces the way, slowing to stop at its standoff, up to its top speed. Gravity, waves, shots and collisions do not move it: it holds its course by its engine. The lab measures it (below).
- **Turrets one by one:** each turret is a turret of `0062`, mounted: the match's turrets are the level's, then the mother ships' in the order of the ships and their parts. Each step the ship moves it with its part, turns the middle of its view with the ship's heading and turns its barrel by as much as the ship turned. It picks its own target as any turret does, leads it by the ship's velocity relative to its own, fires within its own view, and gives its shot the ship's velocity at the turret. So two turrets aim at two ships at once. `WorldView.turretCount()` counts the level's turrets alone; a mother ship's are in `WorldView.motherShips()`.
- **Fighters:** while a hangar stands and fighters are left, the hangar readies one in `launchEvery` seconds of seeing a ship of another team within its sight, and launches it when fewer of its fighters are in play than `launchMost`: out of the first standing hangar's door, its fighter's radius and 4 e clear of the hangar, with the mother ship's velocity, unprotected, into the first free slot of the mother ship's. So the first comes a launch's time after the ship first sees an enemy. A launched fighter is no ship of the level: `WorldView.enemy` gives it a made `EnemyDef`, of the launch class, the mother ship's team, the behaviour `hunt`, named after the ship and its number (`Härskaren-1`); the bots fly it as they fly a computer ship.

### The slot order: its fifth part

`0079` froze four parts: the players; the computer ships in play from the start, in the level's order; in the Waves, as many as the largest wave sends in; and one for each ship of each group a mission's `send` actions send in. **The mother ships' fighters come fifth:** for each mother ship of the level, in the level's order, as many slots as its class's `launchMost`. A level without mother ships has the slots it had. `Computers.slots` counts them from the match's classes; the flight lab, with no pilots, has none, and its world has no mother ships at all, as it has no computer ships.

### Its own weak gravity (FX_R07.12)

A class with a `pull` pulls as a gravity point does (`0054`): its pull at its radius, falling with the square of the distance beyond it, fading to nothing at `pullRange`. It is added to the pull of the bodies and the gravity points (`Gravity.finish`), so ships, loose objects, shots and the predicted path feel it, and the soft cap does not brake within it. A destroyed ship pulls no more. It does not pull its own parts, which are anchored, nor itself. The shipped one pulls 6 e/s² at 180 e; at 360 e, 1.5.

### Level format 8: `motherShips`

`LevelDef` gets `motherShips` (`MotherShipDef`: `id`, `ship`, `x`, `y`, `headingDegrees`, `team`, `behaviour`, `path`), last; a 37-field constructor is kept. `LevelV7ToV8` gives a version 7 file none and refuses one that holds the field. The version 8 samples hold it (`everything.json` one mother ship), and every shipped level of version 8 and the editor's defaults were given the list (the defaults a prototype of the shipped carrier, guarding, team 1). `LevelChecks` checks the form: a unique name not beginning with `nr-`, a class named, a team of 0 or more, one of the behaviours, a path given. **What the names point at is the simulation's check** (`Simulations.check`, `LevelRules.motherShips`), as for a computer ship: a class of the match with parts; turrets of weapons the match has that fire shots; fighters of a class of the match of one piece, whose weapons the match has; the path one of the level's, only for `path`; every part at the start in the field, clear of the walls, the bodies and a moving body's path, as an anchored object must be; no part named as another object; a mission naming no part its class lacks; and the parts and the fighters' slots fitting level A with the rest.

### A mission names a mother ship and its parts

A mission names a mother ship by its name, as any object, and a part by the ship's name, a full stop and the part's name (`MotherShipDef.partName`: `Härskaren.kärna`). **The smallest thing added:** `MissionFields.Among.MOVERS` and `DESTRUCTIBLE` (and so `THINGS`) list the mother ships, and `MissionFields.isPart` takes a part's name in a field that names what moves, exists or can be destroyed, since the format cannot list a class's parts; `MissionChecks` accepts it, and the simulation's check refuses a part the class lacks. In the simulation the parts are loose objects by their names, so a goal Destroy, the triggers Destroyed, Hull and Zone and the condition Exists work for them unchanged; for the whole ship `Mission` learned its name: it exists until its core is lost, is in a zone when its centre is, and its hull is its core's. The mission format is unchanged.

### The camera (FX_R08.04, the plan's proof)

`AutoZoom` gets a fourth thing to show, after the walls, the speed and the bodies: **a mother ship of another team than the player's ship, at least five times as long as the ship (its length against the ship's diameter), whose nearest standing part is within the fighting distance of the ship, is shown whole**: the circle of its radius round its centre, which holds every part and its outline, is in the view, with the margin, up to the farthest view. It stops counting a quarter farther out, as a body does (FX_R08.09). The fighting distance is a client tuning value, `camera.fightDistance`, 1 200 e from the nearest part: beyond the turrets' reach and the cannon's, within the ship's sight. Each player's own zoom knows its ship's team. Only mother ships are judged: no ship of a slot is five times another's length (the classes run from 10 to 19 e). Test: `MotherShipCameraTest`, with the shipped carrier: from three sides within the fighting distance every part and the ship's circle are in the view; beyond it, of the own team, or before a ship whose length is not five times the mother ship's, the view is the open one; and the hold a quarter farther out.

### Tuning format 8: `camera.fightDistance`

`TuningV7ToV8` gives a version 7 file the eighth name of version 8, after part A's five and part B's two: `camera.fightDistance` 1 200. It is the client's, not the simulation's (`ClientTuning`), so it is in no state sum and not in the flight lab's panel.

### In the game

- **Drawn** (`MotherMarks`): its class's outline in the computer's colour; each standing part by its kind (a hull section a faint ring, a turret a ring with its barrel, the shield generator two light rings, the engine a ring with a flame astern, the core a filled disc, the hangar a ring with a bar), brighter the more hull it has left; a lost part a faint ring with a cross; and while it has a shield, a faint light ring round it, brighter the fuller. Its parts are not drawn as loose objects.
- **The display**, while a mother ship's nearest part is within the fighting distance of the player's ship: three short lines, "Härskaren: sköld 120" ("sköld borta" once the generator is lost), "Kärna 100 %, motor 85 %" and "Torn 3/4, skrov 11/12, hangar 2", the last the fighters its hangar has left (in both languages, `hud.motherShip`, `hud.motherCore`, `hud.motherParts`, `hud.shieldDown`). The probe image first showed two long lines, which ran off the screen in player 2's corner; they were cut into three.
- **The radar:** one large mark, a filled ring of its radius, at least 5 pixels across; its parts are no marks of their own.
- **The editor:** the tool Moderskepp (key 7) places the defaults' carrier; its panel shows every field, the class chosen among the game's classes with parts, the behaviour among its three, and the path among the level's paths; another behaviour than `path` lets go of the path in the same step; it is moved, turned and mirrored as a computer ship; the canvas draws its outline and parts where it stands. `MotherShipEditorTest`.
- **Sounds:** none of its own. A turret's shot sounds as a turret's, a part's explosion as an explosion.
- **The recording:** `DuelRecording.DATA` lists the carrier's file.
- **The bots** do not attack a mother ship: they fight ships. Its fighters are flown by the computer's bots. In the Waves and the team modes a mother ship would play, as on any level of those modes, but no shipped level of them has one.

### The shipped mission: Belägringen

The eleventh mission of Stjärnvägen, opened by Tjuven at the end of the weapons' branch, on the pattern of `0073`. The level `levels/belagringen.json`, "Belägringen" (6 000 × 4 000, gravity role shelter): the mother ship Härskaren follows the path Anfallet along the field's middle toward the station in the east, a zone; the planet Skyddet north of its way shelters a ship from its turrets. The mission: shield generator, the port stern turret, the engine "innan Härskaren når stationen", and the core, all required, and the hangar optional; Härskaren reaching the station loses it; 300 s, three lives, the fighter with the afterburner and four bombs; the third star 140 s and 60 damage.

- **The scripted pilot** (`Siege`, in `MissionScripts`): it keeps station with the mother ship at a stand 700 e from the part it fires at, out of every turret's reach, on the side the part is open to, and fires with the lead of the ship's motion: the hangar first from below, so that no fighter comes; the bow and the shield generator from ahead; the turret from above and astern; the engine from astern; the core from astern through the engine's gap. Within 520 e of a standing turret it flies straight away. A fighter within 650 e it fights with the game's own duel bot at its hardest, the bot's aim, engine and fire given as the pilot's keys: a scripted stand is no way to meet a fighter, and the duel bot's is the game's own dogfighting.
- **`BelagringenTest`:** won from the menu with three stars (93 s, 15 damage); every required goal done, the parts lost in the order generator, turret, engine, core, the core first hurt after the generator went, the ship stopped by the engine's loss and never at the station, and the display naming the mother ship's parts on the way. **The shortcut is not enough:** a pilot that fires only at the core, from astern, destroys the engine in the way and stops the ship, but in 150 s the core takes nothing while the generator stands, and the mission is not won.
- **The walks:** `ShippedMissionsTest` plays it through with its script and opens it in the editor without a problem, saved back byte for byte; the chaos run of three seeds hands it to the script after 20 s of random controls, explosions and stones, and the script wins all three.

### The flight lab: a scene of its own

"Moderskeppet: trög rörelse, träffad del och en krock med ett jaktskepp" (`MotherShipScene`, `moderskepp`), with the shipped carrier, eight requirements: along a path with a right angle it goes no faster than 25 e/s, speeds up by no more than 8 e/s² and turns no faster than 8 °/s; a fighter firing at the bow from ahead finds the shield taking the hits first (the bow whole when the shield is down) and the core hurt by nothing; a fighter at rest in its way, of its own team, is pushed ahead, never overlapping a part by more than 0.5 e, and the mother ship does not slow. `LabTest` holds them.

**What the lab found:** in a first form of the scene the fighter was of another team; the turrets destroyed it, and it came back at its start point after the mother ship had come over it, between its parts, inside its hull. **A start point a mother ship lies over is now taken** when a ship comes back (`Respawns.avoid`): it comes back at the next free one. `MotherShipTest.aShipComesBackAtAnotherStartPointWhenAMotherShipLiesOverItsOwn` shows it.

### Probe images

`RenderProbe` writes, not as references, on the probe level `probe/mother.json` (a duel, the carrier guarding mid-field, team 2): `game-mother.png`, a second in, player 1 800 e before the bow, the camera zoomed out on the whole ship and the display naming its parts; and `game-mother-combat.png`, six seconds later, player 1 firing at the bow through the shield and the port bow turret firing at player 2.

## Consequences

### The reference sums and the soak

**No reference sum moved.** `DeterminismTest` (`0xf4e9a937045e0a77`), `MatchDeterminismTest` (`0x67babce9189b0f90`) and the flight lab's recording `flight.replay` (`65d12372cebf7c6f`) pass unchanged: nothing of the mother ship is summed on a level without one. `MotherShips.hash` adds nothing for none; the parts are loose objects only where there are mother ships, and the new kind's number (8), its ship and part are summed only for a part; the mounted turrets are in `Turrets.hash` only where they exist; the fighters' slots exist only where a mother ship launches; the mother ships' pull is added to gravity only where one pulls; and `camera.fightDistance` is the client's, in no state sum. A recording made before this part is refused by its data checksum, as at every change of the data (`DuelRecording.DATA` lists the carrier's file).

**The soak** (`./gradlew soak`, 11 min 1 s, run at `7b2bf36`): 1 000 matches, 17 034 797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems: W7's headline, as `0080` and `0083` found it. No shipped level of the soak has a mother ship. Its `matcher.jsonl` was not compared byte for byte with W7's.

### The images and `quick`

- **`./gradlew :client-gdx:renderTest`** (after `renderProbe`): 49 tests, 6 failed, each an approved image that moved. No reference is changed here; the moved ones are for `bildgranskare`:
  - the five that already failed on this part's base (`0083`): `lab-screen.png`, now 111 pixels, where the tuning panel's last line reads "(93 till nedanför)", one row more for `camera.fightDistance`, the client's name of tuning 8 that the panel lists with the rest; and `editor.png` (10 089 pixels), `editor-mission.png` (10 131), `editor-campaign.png` (11 701) and `editor-campaign-long.png` (10 060), whose toolbar now holds the tool Moderskepp too and wraps one place further;
  - one more: **`game-campaign.png`** (24 296 pixels): the campaign beside the mission's setup lists Belägringen, its twelfth mission.
  - New probe images, not references: `game-mother.png` and `game-mother-combat.png`. Looked at by the builder: the first shows the whole mother ship in the shared view and both displays' three lines; the second the bow lost and the shield gone, player 1's stream of shots, and player 2 hurt by the turret.
- **`quick`**, every test run again and nothing taken from the build cache (`cleanTest quick --no-build-cache`): 3 min 4 s on this machine while another builder worked on it, against `0083`'s 2 min 4 s for `cleanTest quick`; the commit hooks of this part took about 2 min 10 s. This part's tests in it: `BelagringenTest` 11 s, `MotherShipTest` under a second, `MotherShipCameraTest`, `MotherShipFormatTest` and `MotherShipEditorTest` well under one, and the mission's share of `ShippedMissionsTest` and the chaos run (11 s together with the other missions); the lab's new scene runs in `LabTest`. No test was put in `slowTest`.

### Planted faults

Each fault was planted alone, the named module's tests run, and the file put back. A fault that did not compile (a constant condition or an unused variable is an error here) was planted again in a form that compiles; only those are counted. 13 faults, at least one for each requirement set done; 13 caught. Three were caught only after their tests were made stronger, which is told in the table.

| Fault | Requirement | Where | Caught by |
|---|---|---|---|
| F1 a part takes no damage | FX_R03.12 | `Combat.hurtObject` | five of `MotherShipTest`, among them `itsPartsAreHitAndDestroyedOneByOneAndTheShieldTakesTheDamageFirst` |
| F2 the engine's loss does not stop it | FX_R12.08 | `MotherShips.move` | `MotherShipTest.itMovesSluggishlyAndTheEnginesLossStopsIt` |
| F3 the core is open while a generator stands (a hull section shielded instead) | FX_R12.08 | `MotherShips.absorb` | `MotherShipTest.itsPartsAreHitAndDestroyedOneByOne…` |
| F4 a lost hangar still launches | FX_R12.08 | `MotherShips.launch` | `MotherShipTest.itLaunchesFightersIntoItsOwnSlotsUntilItsHangarIsLost`. First planted as the removal of the check of a standing hangar alone, which the loop over the hangars repeats, so it changed nothing and was not caught; planted again without both, and the test made to watch the slots after the loss instead of the count of fighters left |
| F5 it speeds up ten times as hard | FX_R12.08 | `MotherShips.move` | `MotherShipTest.itMovesSluggishlyAndTheEnginesLossStopsIt`, after the test got a start along its nose: starting across its path, its turning limited its speed-up and the fault did not show |
| F6 a mother ship's turrets never aim | FX_R12.08 | `Turrets.step` | `MotherShipTest.itsTurretsAimOneByOneAtTheShipOnTheirSide` |
| F7 the camera frames a mother ship of its own team | FX_R08.04 | `AutoZoom.largeShips` | `MotherShipCameraTest.onlyALargeEnemyShipWithinFightingDistanceCounts` |
| F8 the camera shows the near half only | FX_R08.04 | `AutoZoom.largeShips` | `MotherShipCameraTest.theCameraFramesAMotherShipWithinFightingDistance` |
| F9 a version 7 level may hold mother ships | FX_R07.03.17 | `LevelV7ToV8` | `MotherShipFormatTest.aLevelOfVersion7HasNoMotherShipsAndOneThatHoldsTheFieldIsRefused` |
| F10 any behaviour is taken | FX_R07.03.17 | `LevelChecks.motherShips` | `MotherShipFormatTest.eachWrongFieldOfAMotherShipInALevelIsNamed` |
| F11 the editor does not move a mother ship | FX_R07.03.17 | `Transforms` | `MotherShipEditorTest`, `TransformTest.eachKindOfObjectIsScaledAndTurnedAsItsFieldsSay` |
| F12 its pull falls with the distance, not its square | FX_R07.12 | `MotherShips.addPull` | `MotherShipTest.aMotherShipPullsWeaklyNearItAndNotBeyondItsRange` |
| F13 a ship comes back inside a mother ship | FX_R03.12 | `Respawns.comeBack` | `MotherShipTest.aShipComesBackAtAnotherStartPointWhenAMotherShipLiesOverItsOwn`, after its start point was put between the parts at the moment of the return: under a part's circle, the old rule already took it |

### Statuses

Set to done: **FX_R03.12** (`MotherShipTest`, `BelagringenTest`, `MotherShipFormatTest`, the lab), **FX_R07.03.17** (`MotherShipFormatTest`, `MotherShipEditorTest`, `MotherShipTest.theCheckRefusesAMotherShipItCannotPlay`, `BelagringenTest`), **FX_R12.08** (`MotherShipTest`, `BelagringenTest`, the lab), **FX_R08.04** (`MotherShipCameraTest`) and **FX_R07.12** (`MotherShipTest.aMotherShipPullsWeaklyNearItAndNotBeyondItsRange`). **FX_R07.03** stays in progress: its table still holds the wormhole and the objects of later waves. **FX_R03.13** stays planned (below).

**The flight lab** (`./gradlew labb`): 76 of 76 requirements met (68 before, and the mother ship's 8), 6 of 6 guide values within tolerance. The shipped carrier goes at most 25.00 e/s, speeds up by at most 8.00 e/s² and turns at most 8.00 °/s; under a fighter's cannon its shield is gone in 3.4 s with the bow whole (149.8 of 150), the bow in 5.5 s, and the core untouched; a fighter of its own team in its way is pushed ahead at its 25 e/s, overlapping no part.

### Not built, and why

- **FX_R03.13, a mother ship flown by two players** (Kan): the mother ship is moved by the simulation itself, by its behaviour; to let a player steer it and another fire its turrets needs a slot that flies a mother ship, input for a helmsman and a gunner, a camera and a display for each, and a setup to choose them. Not cheap next to the rest; left planned.
- **The bots do not fight a mother ship.** They fight ships; a bot in the Waves or a team mode on a level with one neither attacks it nor keeps out of its turrets' reach, beyond its own crash avoidance of bodies and walls. No shipped level of those modes has a mother ship.
- **A homing missile does not seek a mother ship**, and a turret of the level does not aim at one: both aim at ships. A missile still hits its parts.
- **A door closing onto a mother ship**, and a moving body that does not circle a still centre meeting one, are not handled: the mother ship keeps out of their way only where they are and will be in the step. The check refuses a mother ship that starts in a body's path; no shipped level has either.
- **The fighter a mother ship pins against a wall:** the mother ship does not slow for a ship; the collisions push the ship out where there is room, and where there is none it stays overlapping, as two ships do.
- **Its parts' own damage events:** a part hit tells of nothing, a ship's shield is told of; the display shows the shield and the parts.
- **A sound of its own**, for a launch or a part lost: none was made; a part's loss sounds as an explosion.
- **The display names the mother ship by its level name** ("Härskaren"), not by a word of the class.
- **The camera judges only mother ships** against the five lengths: no class of a slot is five times another's.

### Questions for the customer

1. **The core is untouchable while a shield generator stands.** That makes the order part by part (the mission's "shortcut is not enough"), but it is a rule of its own beside the shield. Should the generator's shield instead protect every part alike, and the order come from the armour alone?
2. **What each part's loss does** is the builder's choice (the table above): is a hangar, a sixth kind beside the five of FX_R03.12, wanted, and should the engine's loss also stop its turning?
3. **The mother ship is not moved by gravity, waves, shots or collisions.** Should a heavy enough blow push it, or a planet's pull bend its course?
4. **The fighting distance** of the camera is a fixed 1 200 e from the nearest part. Should it be the reach of its weapons, or of the player's?
5. **The hangar's first fighter** comes 20 s after it first sees an enemy, one at a time, four in all, and a player who takes the hangar first meets none. Is Belägringen then too easy, and should the fighters be more, or the hangar better covered?
6. **The scripted pilot borrows the duel bot for its dogfights.** A person is no bot; whether a person meets the launched drones well is for the playtest.

### What only a person can judge

Whether the mother ship feels large and slow, and whether knocking it out part by part is fun; whether its parts and their state read on screen and on the display; whether the camera's zoom out before it is a help or a jolt; whether Belägringen is fair, too easy or too hard, and whether its station, its planet and its time leave room for more than one way to win; whether its turrets' fire and its fighters are a threat worth the name. The probe images `game-mother.png` and `game-mother-combat.png` are stills, not references, for `bildgranskare`.

## Addendum, 2026-12-10: the gate's reviews

The W8 gate's requirement audit (part A, notes 4 and 5) and its image review (N14) found three things this note does not say, or says wrongly. What stands above is not changed; this adds to it and corrects it. `0088` records the round.

- **The shipped carrier departs from chapter 3's row "Moderskepp"** (`docs/krav/kravspecifikation.md`, the class table), which gives mass "5 000 och uppåt", length 150–400 e, acceleration 20 e/s², rotation 30 °/s and "Sköld: per del". `data/ships/enemy-carrier.json` has:
  - mass 400, which by `0080`'s scale (the data's masses are tenths of the table's) is 4 000, below the row's 5 000;
  - acceleration 8 e/s² (3 200 / 400), against 20;
  - rotation 8 °/s, against 30;
  - one shield for the whole ship while a generator stands, against a shield per part;
  - length 349 e, within the row's 150–400.

  This note gave no reason for the departures, and none was put to the customer against the row. The one shield is the rule of question 1 above.
- **A turret given the spreader fires one shot, not a fan.** `Turrets.step` adds one shot of the turret's weapon each time it fires (`Turrets.java:245`–`:253`), so a turret fires the spreader's single shot, with its speed, life and reach (450 e), not its five over 40°. Härskaren's four turrets are spreaders. "Turrets of the spreader (450 e)" above means that.
- **Correction: `camera.fightDistance` is in the flight lab's tuning panel.** "Tuning format 8" above says it is "not in the flight lab's panel". That is wrong: the panel lists the client's names of `ClientTuning` with the simulation's, `camera.fightDistance` among them, as "The images and `quick`" above says (`lab-screen.png`'s panel reads "(93 till nedanför)", 24 shown and 93 below, 117 values). What holds is that it is the client's and in no state sum.
- **`hunt` is now flown by a test:** `MotherShipTest.aHuntingMotherShipTurnsTowardAShipInSightAndStopsAtItsStandoffAndElseStays` (`0088`).

### Questions for the customer, added

7. **Chapter 3's mother-ship row:** should the shipped carrier meet the row (mass 5 000 or more, 20 e/s², 30 °/s, a shield per part), or should the row be changed to what the game ships (4 000, 8 e/s², 8 °/s, one shield held up by the generator)?
8. **A turret with the spreader:** should it fire the spreader's whole fan, as a ship does, instead of one shot?

## Addendum 2026-12-10: Belägringen after the W8 gate's mission review (`0091`)

- **The order holds.** Blowing up the core before the aft turret and the engine broke them up and ticked their goals; the mission now ends lost when the core goes first, and says why.
- **The text after the engine** names the core's open side, astern, where it said ahead.
- **The planet Skyddet is gone.** It lay 998 e from the turrets' track against their 450 e reach and sheltered from nothing; the level's gravity role is now `none`.

`0091` has the reasons, the tests and the flights.
