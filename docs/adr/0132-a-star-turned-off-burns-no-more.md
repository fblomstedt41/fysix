# 0132 A star a mission turns off burns no more but is still a body to pass; a mother ship may not overlap another or a moon's sweep

**Status:** in force. 2026-12-21, release 1.0 (stream A). Written in English. It adds a sentence to the Javadoc of `MissionDef.Action.GRAVITY`'s `value` (format.api) and changes no type, field or file format. It adds two refusals to the simulation's level check (`LevelRules.motherShips`), which is `sim.internal`.

## Context

In Flykten the star Novan explodes. Until now the mission's explosion pushed and hurt, but the star went on pulling and burning after it had blown up: its heat and its deadly surface came from the level's `star` block alone, and the mission's `gravity` action only scaled the pull. A star that has exploded and still burns is what a player notices.

The level check refused a mother ship over a body's surface where the body stood at the start, but not two mother ships placed over each other, nor a mother ship placed where a moon whose centre moves (a moon of a planet that itself orbits) can come.

## Decision

1. **A star's heat and surface follow its strength.** The `gravity` action already sets the strength a source's pull is multiplied by (0 to 4). For a star the same factor now scales its heat (`BodyState.heat`, the heat a ship takes near it), and at 0 the star is no star any more: its surface no longer destroys what touches it, and a ship may land on it as on any body. `BodyState.star` is true while the star burns. No file format changes: Flykten's file adds a `gravity` action with `value` 0 on Novan after the explosion.
2. **A body turned off is still a body to pass.** The soft cap takes nothing within a body's range whatever strength a mission has given it (`Bodies.reaches`, `inAnyRange`; the path prediction the same). Before, a body turned off counted as open space, so that the ships fleeing Novan at twice the soft cap were braked the moment it exploded, and the wave caught the late wins of `FlyktenTest`. FX_R04.15 says the cap must not lower the speed during a passage past a body, and a dead star is still a body. A gravity point turned off is open space as before: it is no body. The engine's own limit, the soft cap plus the escape speed where the ship is, follows the pull as before, so a ship cannot thrust past the cap beside a body that pulls nothing.
3. **Two mother ships may not overlap.** `Simulations.check` refuses a mother ship whose parts, placed at the start, overlap another mother ship's: `motherShips[second]: overlaps the mother ship 'first'`, once per second ship: a ship is reported against the first one it overlaps.
4. **A mother ship may not stand in a body's sweep.** Each part is checked against the band every body's centre can sweep, the chain of its orbits around the still body at its root, widened by the body's radius and the part's: `motherShips[ship].part: in the sweep of the body 'name'`. A body that stands still sweeps only its own place, as before.

## Consequences

- A mission maker who turns a star off gets a dead star, not a cold pull with a burning surface. A star turned to 2 burns twice as hot.
- Levels that passed the check may now be refused. None of the game's levels is: the shipped levels and missions are all loaded by the tests.
- Flykten after the explosion is a little easier than before: a ship is no longer held back by the pull as it flees. A held run started 3.4 s in, aimed 500 e past the star, still wins with the front passing it during the end; one started at 3.5 s, or at 4 s, loses (`FlyktenTest`).
- The view's star heat is what burns now, so a bot or the display reading `BodyState.heat` sees the star go out.

## Addendum, 2026-12-21: the release's fix round (stream H)

From the flight lab's review of release 1.0 (`docs/release/1.0/flyglabb.md`):

- **A ship landed on a star turned off lets go when the star is lit again** (N4). A landed ship is not moved, so the star's surface and the rule that nothing lands on a star never saw it, and a mission that set the star's gravity back above 0 left it sitting on a burning star. Now, as beside `placeIsTaken` and `groundIsGone`, a ship whose body burns again lets go with the body's velocity and is moved like anything else in that step: the burning surface it touches destroys it, as it would any ship (`0035`). `MissionActionTest.aShipLandedOnAStarTurnedOffLetsGoWhenAMissionLightsItAgainAndItsSurfaceDestroysIt`. No shipped mission lights a star again, so no shipped match changes.
- **The lab's reference sum for release 1.0** (N1). The lab flight's state sum after 120 s is `0xf15ccf92e1b63418`, where it was `0x1e14f245d0ef8b0a` from W9 round 2 to the W9b gate. Only `damage.wallThreshold` 80 → 60 (FX_R02.11, `docs/release/1.0/stream-a.md` point 2) moved it: with 80 the old sum comes back, and the flight hits the same things, some of them now between 60 and 80 e/s. Later reviews compare against `0xf15ccf92e1b63418`.
- **The lab guards the meeting point** (N3). The scene `krafter-w4` drops the fighter onto a floor a little under and a little over the landing's limit: under it, it lands at the first contact and loses nothing; over it, it does not land and loses `damage.wallFactor` times the speed over the limit. Four rows, FX_R02.11.
- **The jet's cone is measured at its edge** (N5). The stone beside the jet lies one degree outside the cone's edge, the half angle widened by the angle the stone fills (17.9° for a stone of radius 1 at half the jet's length), not at 30°, so a cone a degree wider fails the row. The fighter's speed after a stone hits it is a row: `(1 + ship.restitution)` × the stone's momentum over the two masses, 357.1 e/s.
- **The test world keeps 80** (N2). `TestWorlds.tuning()` in `sim`'s tests keeps the old threshold on purpose: at 60, the pinned sums of `DeterminismTest` and `CrewedMotherShipTest` and the expected numbers of `DamageTest` and `CargoTest` change. The meeting point is tested with the shipped values, in `LandingTest` and the lab. Chapter 21 of the requirement specification gives the start value as 60 now, with the reason.
