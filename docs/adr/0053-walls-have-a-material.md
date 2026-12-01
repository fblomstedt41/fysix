# 0053 Walls have a material

**Status:** in force. 2026-12-01. Wave W5. Changes `WallDef` in `format.api` and the level format, which is still version 5 while W5 is built (`0052`). Written in English at the customer's request.

## Context

FX_R07.06 asks that walls have a material that sets their bounce, friction and damage; FX_R07.03.05 lists the same, and destructible. Until now every wall bounced, rubbed and hurt by the same tuning values: `wall.restitution`, `wall.friction` and `damage.wallFactor`.

## Decisions

- **A wall's material is three factors on the tuning's wall values:** `bounce` times `wall.restitution`, `friction` times `wall.friction`, `damage` times `damage.wallFactor`. 1 for each is the standard wall, as walls were. Keeping the tuning values as the base lets the flight lab still tune walls as a whole; a level only says how its walls differ.
- **Nothing bounces back faster than it came, and no wall takes more than all the speed along it:** the products are capped at 1.
- **The damage threshold** (`damage.wallThreshold`) stays the same for every material. Only the damage above it is scaled.
- **In the file** each wall has `"material": { "bounce", "friction", "damage" }`; each must be a number of at least 0. Walls of level format 4 are given the standard material by the migration. The walls round a field (`0052`) are of the standard material.
- **Destructible walls** (FX_R07.03.05) are not part of this. They wait for doors and other walls that change in the mission system (W7), and FX_R07.03.05 stays in progress until then.

## Consequences

- A level can have ice, rubber or lava without new tuning values. Named materials to choose from in the editor are the editor's business (W5); the file stores the factors.
- No reference sum changes: every shipped wall is of the standard material.
