# 0132 A star a mission turns off burns no more but is still a body to pass

**Status:** in force. 2026-12-21, release 1.0 (stream A). Written in English. It adds a sentence to the Javadoc of `MissionDef.Action.GRAVITY`'s `value` (format.api) and changes no type, field or file format.

## Context

In Flykten the star Novan explodes. Until now the mission's explosion pushed and hurt, but the star went on pulling and burning after it had blown up: its heat and its deadly surface came from the level's `star` block alone, and the mission's `gravity` action only scaled the pull. A star that has exploded and still burns is what a player notices.

## Decision

1. **A star's heat and surface follow its strength.** The `gravity` action already sets the strength a source's pull is multiplied by (0 to 4). For a star the same factor now scales its heat (`BodyState.heat`, the heat a ship takes near it), and at 0 the star is no star any more: its surface no longer destroys what touches it, and a ship may land on it as on any body. `BodyState.star` is true while the star burns. No file format changes: Flykten's file adds a `gravity` action with `value` 0 on Novan after the explosion.
2. **A body turned off is still a body to pass.** The soft cap takes nothing within a body's range whatever strength a mission has given it (`Bodies.reaches`, `inAnyRange`; the path prediction the same). Before, a body turned off counted as open space, so that the ships fleeing Novan at twice the soft cap were braked the moment it exploded, and the wave caught the late wins of `FlyktenTest`. FX_R04.15 says the cap must not lower the speed during a passage past a body, and a dead star is still a body. A gravity point turned off is open space as before: it is no body. The engine's own limit, the soft cap plus the escape speed where the ship is, follows the pull as before, so a ship cannot thrust past the cap beside a body that pulls nothing.

## Consequences

- A mission maker who turns a star off gets a dead star, not a cold pull with a burning surface. A star turned to 2 burns twice as hot.
- Flykten after the explosion is a little easier than before: a ship is no longer held back by the pull as it flees. A held run started 3.4 s in, aimed 500 e past the star, still wins with the front passing it during the end; one started at 3.5 s, or at 4 s, loses (`FlyktenTest`).
- The view's star heat is what burns now, so a bot or the display reading `BodyState.heat` sees the star go out.
