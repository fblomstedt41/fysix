# 0062 Stars, turrets, pickups, containers and mines

**Status:** in force. 2026-12-02. Wave W6. Changes the level format from version 5 to 6: `BodyDef` gets `star` (`StarDef`), and `LevelDef` four lists, of `TurretDef`, `PickupDef`, `ContainerDef` and `MineDef`, in `format.api`. The editor's `ObjectKind` gets the four kinds and `Unit` two units. Written in English at the customer's request.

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
- **Until each object does what it says in the game,** the simulation refuses a level that holds one, with "not yet part of the game" (`LevelRules`), as W5 did with its objects (`0054`).

## The star in the game

- **The surface:** a ship whose move touches a star is destroyed, with the new cause `DamageCause.STAR` in `sim.api`, and nothing lands on a star. A ship protected after coming back is not destroyed, but does not land either: it bounces off.
- **The heat:** each step a ship loses `heat × (1 − (d − radius) / (reach − radius))` per second, at its distance `d` from the centre: the whole heat at and inside the surface, nothing from the reach on. It is taken as other damage is, from the shield first, with the cause `STAR`. It hurts ships only; loose objects bounce off a star as off a planet.
- **The view:** `BodyState` gets `heat` and `heatReach` (0 for a planet) and `star()`.
- **Drawn:** a star is filled bright, with twelve rays round its rim, so that its shape and not only its colour tells it from a planet; a faint red ring shows where its heat ends.

## Consequences

- No reference sum changes with the format alone: no shipped level holds a new object.
- The shipped levels stay of version 5 and are migrated when read.
