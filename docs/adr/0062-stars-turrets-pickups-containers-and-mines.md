# 0062 Stars, turrets, pickups, containers and mines

**Status:** in force. 2026-12-02. Wave W6. Changes the level format from version 5 to 6: `BodyDef` gets `star` (`StarDef`), and `LevelDef` four lists, of `TurretDef`, `PickupDef`, `ContainerDef` and `MineDef`, in `format.api`; and the tuning format from 5 to 6. In `sim.api`: `DamageCause.STAR`, `SimEvent.TurretFired` and `PickedUp`, `TurretState`, `WorldView.turretCount`, `turret` and `pickups`, and new fields in `BodyState`, `FreeBodyState` and `ShipStatus`. The editor's `ObjectKind` gets the four kinds and `Unit` two units. Written in English at the customer's request.

## Context

Wave W6 brings the last objects of chapter 7 that the bots and the mode Waves need: the star (FX_R07.03.02), the cannon turret (FX_R07.03.07, FX_R06.10), the pickup (FX_R07.03.11), the explosive container (FX_R07.03.14) and the mine laid out on a level (FX_R06.04.06), with chain reactions between containers and mines (FX_R05.10). A level stores only what has an effect in the game and can be changed in the editor (FX_R07.04).

## Decisions

- **Level format 6.** A level of version 5 gets no star, turret, pickup, container or mine; every body stays a planet or moon (`LevelV5ToV6`). A file of version 5 that already has one of the new fields is refused. The sample in version 5 is `format/src/test/resources/levels/v5/minimal.json`. `LevelDef` and `BodyDef` keep constructors with the fields of version 5. Version 6 grows while W6 is built and is fixed at its gate.
- **A star is a body** with a `star` part: `heat`, what a ship at the surface loses per second, falling evenly to nothing at `reach`. It pulls, carries moons and gives a sling bonus as any body. A planet's `star` is null. The checks: a heat above 0, a reach beyond the surface and within the longest range of a body.
- **A turret** has a place, a `team` (−1 to aim at every ship), a `weapon` by id, a `directionDegrees` that is the middle of its field of view, a `fieldOfViewDegrees` (above 0, at most 360), a `turnRate` in degrees per second (above 0) and a `hull` (0 for one that cannot be destroyed). How far it reaches is its weapon's: the shot's speed times its life.
- **A pickup** holds any of `fuel`, `energy`, `rounds` of a `weapon`, and factors on the ship's `mass` and `size` for a while (FX_R03.10): the requirement lists these as its properties, and one field each keeps every field's effect its own. The checks: none negative; a weapon named exactly when it gives rounds; the mass factor within 0.25 to 4 and the size factor within 0.5 to 2, 1 for none; and at least something given.
- **A container** has a place, a `radius`, a `mass`, a `hull` (above 0) and a `strength`: the impulse of its blast's shockwave. **A mine** has a place, `anchored`, a `team` whose ships it lets pass (−1 for none), a `trigger` distance (above 0, at most 1,000 e) and a `strength`. A strength is above 0 and at most 20,000. The mine's size, mass and hull are tuning values, the same for every mine.
- **Names:** every object's id is unique in the level. Turrets, containers and mines may not begin with `nr-`, which the simulation keeps for the loose objects it makes.
- **In the editor** the four lists are kinds of object (`ObjectKind.TURRET`, `PICKUP`, `CONTAINER`, `MINE`), placed from the examples in `data/editor/defaults.json`, which also holds a star: a body is made a star with the template's first star (`EditorDefaults.star`). Moving and turning move a turret's direction; scaling scales a container's radius, a mine's trigger and a star's reach. `Unit` gets `DEGREES_PER_SECOND` and `IMPULSE`.
- **While each object was built,** the simulation refused a level that held one not yet in the game, with "not yet part of the game" (`LevelRules`), as W5 did with its objects (`0054`). All five now do what they say, and the refusals are gone.

## The star in the game

- **The surface:** a ship whose move touches a star is destroyed, with the new cause `DamageCause.STAR` in `sim.api`, and nothing lands on a star. A ship protected after coming back is not destroyed, but does not land either: it bounces off.
- **The heat:** each step a ship loses `heat × (1 − (d − radius) / (reach − radius))` per second, at its distance `d` from the centre: the whole heat at and inside the surface, nothing from the reach on. It is taken as other damage is, from the shield first, with the cause `STAR`. It hurts ships only; loose objects bounce off a star as off a planet.
- **The view:** `BodyState` gets `heat` and `heatReach` (0 for a planet) and `star()`.
- **Drawn:** a star is filled bright, with twelve rays round its rim, so that its shape and not only its colour tells it from a planet; a faint red ring shows where its heat ends.

## Containers and mines in the game

- **They are loose objects** (`FreeBodies`): they collide with ships, walls, bodies and each other, are hit by shots and pushed by shots, jets and waves, and count in level A. A container lies still at its place at the start and then falls and is pushed. A mine has the size, mass and hull of the tuning values `mine.radius` (5 e), `mine.mass` (2) and `mine.hull` (1).
- **An anchored object stays where it is:** gravity, drag, currents, a soft edge, shots, jets and waves do not move it, a ship coming back does not push it aside, and in a collision it gives way to nothing: the other bounces off it alone, and is hurt by the energy of the impact as against an object of its own mass.
- **Set off by damage:** a container or a mine whose hull runs out, from shots, impacts or a wave's damage near its centre, blows up and is gone. The blast is booked on whoever hurt it.
- **Set off by a shockwave:** a front that passes a container or a mine with an impulse there of at least `explosive.waveTrigger` (300) sets it off at once, before it is pushed or hurt. The blast is booked on the wave's player.
- **The blast** is one shockwave from where the object was, with an impulse of its `strength` and a reach of `strength × explosive.reachPerImpulse` (0.5), hurting near its centre as any wave does; no shrapnel. The front travels at the wave's speed, so a chain of containers and mines goes off one after the other as it reaches each (FX_R05.10). `ObjectDestroyed` and `Exploded` tell of it, as for an asteroid.
- **Nearness:** a mine goes off when the centre of a ship in play comes within its `trigger` of the mine's centre, unless the ship is of the mine's team. A level's mine is no one's: its blast is booked on no one.
- **The view:** `FreeBodyState` gets `kind` (`LOOSE`, `CONTAINER`, `MINE`), `anchored`, `team` and `trigger`, and keeps a constructor with the fields it had.
- **Not built:** the minelayer, the enemy type that lays mines in flight. A mine it lays will be a loose object of the kind `MINE`, added as the level's are; its owner, and an arming delay, come with it.
- **Tuning format 6** adds `mine.radius`, `mine.mass`, `mine.hull`, `explosive.reachPerImpulse` and `explosive.waveTrigger`; a file of version 5 gets them with the shipped values. The sample in version 5 is `format/src/test/resources/data/v5/tuning.json`.

## The turret in the game

- **Its body** is a loose object of the kind `TURRET`, anchored, of the tuning values' `turret.radius` (8 e) and `turret.mass` (20, which sizes its explosion as an asteroid's mass does). Ships bounce off it, shots and waves hurt it, and with a hull it is destroyed and explodes; it then neither aims nor fires. Its place is checked as a loose object's is, and it counts in level A.
- **Whom it aims at:** each step, of the ships in play that are not protected and not of its team (every ship for team −1), the one its shot would meet soonest, if the meeting point lies within its field of view, no wall lies on the straight way to it, and the shot gets there within its life.
- **How it aims (FX_R06.10):** at the point where a shot fired now along the barrel at the weapon's muzzle speed meets the ship if both fly on straight: the least positive root of `|p + v·t| = speed·t`. It leads for the shot's speed and the ship's velocity, not for gravity or drag; that is the lowest of the difficulties FX_R06.10 names, and the only one built. Higher difficulties come with the bots' difficulties of W6.
- **How it turns:** by at most `turnRate` a second; a turret that sees all round turns the short way, any other within its view, never across its back, so the barrel never leaves the view.
- **When it fires:** when its weapon is ready by the weapon's rate, the barrel points within `turret.aimTolerance` (2°) of the meeting point, the rules allow weapons, and it has fewer of its shots in the air than the weapon allows. The shot leaves the turret's middle along the barrel, without the turret's velocity (it has none), and does not hit the turret it leaves. A turret's ammunition and energy do not run out.
- **Its shots** carry an owner below −1 in the simulation; what they hit is booked on no one (`Damaged.by`, `ObjectDestroyed.by` and a blast's player are −1), and the view gives their owner as −1. They hurt a ship of the turret's team only when the rules let shots hurt teammates.
- **A turret is not a ship's slot:** the duel's and the race's rules count ships only, and a turret neither wins nor loses.
- **The view and the events:** `WorldView.turretCount()` and `turret(i)` give a `TurretState` per turret of the level, in level order: place, radius, barrel heading, team, the view's middle and width, and whether it is destroyed. `SimEvent.TurretFired` tells of a shot, with the turret's name.
- **A match is refused** when a turret fires a weapon the match does not have.
- **Tuning format 6** adds `turret.radius`, `turret.mass` and `turret.aimTolerance`.

## The pickup in the game

- **Taken** by the first ship of a class in play, by slot order, whose circle comes within `pickup.radius` (10 e) of the pickup's middle; then it is gone for the rest of the match, `WorldView.pickups()` no longer lists it, and `SimEvent.PickedUp` tells which ship took which. The flight lab's ship, made of the tuning values, takes none. Its place is checked: its middle in the field and not inside a wall or a body.
- **What it gives:** fuel up to what a full tank holds on the level (FX_R03.15); energy up to the class's most; rounds of its weapon up to the class's magazine, when the class carries the weapon, and none otherwise, though the rest is given; and, for `pickup.changeTime` (10 s), its factors on the ship's mass and size (FX_R03.10), in place of any change the ship had. A changed mass changes what the engine pushes, how collisions and waves move the ship, and its acceleration on the display; a changed size changes the circle the ship collides and is hit with. A ship that is landed when its size changes lets go, and settles anew. A ship that comes back is as its class is.
- **The view:** `ShipStatus` gets `massChange`, `sizeChange` and `changeLeft`, and keeps a constructor with the fields it had; `ShipState.radius` is the changed radius.
- **Tuning format 6** adds `pickup.radius` and `pickup.changeTime`.

## Drawn by what they do

Each object has a shape of its own, so that colour alone never tells two apart (`bildgranskare` W5), and all are drawn on the world, under everything that flies:

- **A container** is a yellow crate: a square with a cross. **A mine** is a red ring with six spikes, with a faint ring where a ship sets it off; an anchored mine stands on a foot, a line down and a bar across, so that it can be told from one that falls (`SceneBuilder`).
- **A turret** is a ring with a barrel along where it aims, in its team's colour, or red when it aims at every ship; faint lines mark the edges of a field of view narrower than all round. A destroyed turret is a faint ring with a cross (`LevelMarks`).
- **A pickup** is a white diamond with a mark for each thing it gives: a yellow dot for fuel, a white ring for energy, a red tick for rounds, an arrow for a change of mass (down for heavier, up for lighter) and a square for a change of size (`LevelMarks`).
- **A ship whose size a pickup changed** is drawn as much larger or smaller; **one whose mass it changed** gets a second outline, inside the first when heavier and a faint halo outside it when lighter (`GameScene`, FX_R03.10).
- The flight lab draws containers, mines and stars, but not turrets or pickups, as it draws no pads or zones.
- A turret's shot sounds as a ship's.
- **A probe picture without a reference,** `game-objects.png`, renders every object of W6 from the probe level `client-gdx/src/test/resources/probe/objects.json`; the image review judges it.

## Consequences

- The shipped levels stay of version 5 and are migrated when read.
- **Reference sums change** with the tuning values, which the sum covers: the simulation's (`DeterminismTest`, `0x6385c33fd02e415c`) and the duel's (`MatchDeterminismTest`, `0xbb06fec8122b984c`); the flight lab's version 1 recording sample ends in `c3a9684da8200388`.
- **The lab screen's reference image** (`golden/macos-aarch64/lab-screen.png`) shows the number of tuning values below the panel, which grows; it must be recorded anew, after the image review, in a commit of its own.
- The text walk pressed the panel's key down a hundred times, which with more values went round to the top; it now presses it forty times.
