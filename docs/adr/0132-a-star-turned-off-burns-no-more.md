# 0132 A star a mission turns off burns no more but is still a body to pass; a mother ship may not overlap another or a moon's sweep

**Status:** in force. 2026-12-21, release 1.0 (stream A). Written in English. It adds a sentence to the Javadoc of `MissionDef.Action.GRAVITY`'s `value` (format.api) and changes no type, field or file format. It adds two refusals to the simulation's level check (`LevelRules.motherShips`), which is `sim.internal`.

## Context

In Flykten the star Novan explodes. Until now the mission's explosion pushed and hurt, but the star went on pulling and burning after it had blown up: its heat and its deadly surface came from the level's `star` block alone, and the mission's `gravity` action only scaled the pull. A star that has exploded and still burns is what a player notices.

The level check refused a mother ship over a body's surface where the body stood at the start, but not two mother ships placed over each other, nor a mother ship placed where a moon whose centre moves (a moon of a planet that itself orbits) can come.

## Decision

1. **A star's heat and surface follow its strength.** The `gravity` action already sets the strength a source's pull is multiplied by (0 to 4). For a star the same factor now scales its heat (`BodyState.heat`, the heat a ship takes near it), and at 0 the star is no star any more: its surface no longer destroys what touches it, and a ship may land on it as on any body. `BodyState.star` is true while the star burns. No file format changes: Flykten's file adds a `gravity` action with `value` 0 on Novan after the explosion.
2. **A body turned off is still a body to pass.** The soft cap takes nothing within a body's range whatever strength a mission has given it (`Bodies.reaches`, `inAnyRange`; the path prediction the same). Before, a body turned off counted as open space, so that the ships fleeing Novan at twice the soft cap were braked the moment it exploded, and the wave caught the late wins of `FlyktenTest`. FX_R04.15 says the cap must not lower the speed during a passage past a body, and a dead star is still a body. A gravity point turned off is open space as before: it is no body. The engine's own limit, the soft cap plus the escape speed where the ship is, follows the pull as before, so a ship cannot thrust past the cap beside a body that pulls nothing.
3. **Two mother ships may not overlap.** `Simulations.check` refuses a mother ship whose parts, placed at the start, overlap another mother ship's: `motherShips[second]: overlaps the mother ship 'first'`, once per pair.
4. **A mother ship may not stand in a body's sweep.** Each part is checked against the band every body's centre can sweep, the chain of its orbits around the still body at its root, widened by the body's radius and the part's: `motherShips[ship].part: in the sweep of the body 'name'`. A body that stands still sweeps only its own place, as before.

## Consequences

- A mission maker who turns a star off gets a dead star, not a cold pull with a burning surface. A star turned to 2 burns twice as hot.
- Levels that passed the check may now be refused. None of the game's levels is: the shipped levels and missions are all loaded by the tests.
- Flykten after the explosion is a little easier than before: a ship is no longer held back by the pull as it flees. A held run started 3.4 s in, aimed 500 e past the star, still wins with the front passing it during the end; one started at 3.5 s, or at 4 s, loses (`FlyktenTest`).
- The view's star heat is what burns now, so a bot or the display reading `BodyState.heat` sees the star go out.
