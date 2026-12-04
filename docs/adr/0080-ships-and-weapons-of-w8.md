# 0080 The ships and weapons of W8

**Status:** in force. 2026-12-04. Wave W8, part A. Changes `format.api` (weapon format 4, ship format 4, tuning format 8; `SpreadDef`, `HomingDef`, `BeamDef`). Written in English at the customer's request.

## Context

W8's plan (`docs/genomforandeplan.md`, "W8 Lag, lägen och skepp") brings the ship classes Scout, Fighter, Bomber and Defender, the weapons spreader, rocket, homing missile and laser, and the abilities jump and shield pulse. Its automatic proof for this part: duels between ship classes lie within 35–65 %.

The requirements:
- **FX_R03.04:** the classes Scout, Fighter, Bomber and Defender are playable; between two classes the acceleration or the turn rate differs by at least 25 %.
- **FX_R06.04:** the weapons and abilities of chapter 6's table exist; of them W8 brings **FX_R06.04.02** (spreader: several shots in a fan, short range), **.03** (rocket: unguided, heavy, explodes with a small shockwave), **.04** (homing missile: turns toward its target at a limited rate, falls in gravity and can be led round a body), **.05** (laser: hits at once, draws much energy, long charge, not bent by gravity), **.11** (jump: moves the ship a short way along its nose, long charge) and **.12** (shield pulse: empties the shield in a small shockwave round the ship).
- **FX_R13.10:** in the multiplayer modes every ship and weapon is open from the start.
- **FX_R06.12** (Kan): a mode in which everyone has only the laser and one hit destroys.

The team modes, flags, balls, crystals and the level format 8 are W8's part B, built in parallel; ranking, tournament and the bots' personality come later.

## Decisions

### Weapon format 4

Version 4 adds three fields to a weapon, each null for a weapon that is not of its kind (`WeaponDef.spread`, `homing`, `beam`):

- **`spread`** (`SpreadDef(count, angle)`): one press fires `count` shots (2 to 16) spread evenly over `angle` degrees (above 0, at most 180), centred on the nose. The volley takes the weapon's energy and ammunition once, and fires only when all its shots fit under the weapon's most shots in the air.
- **`homing`** (`HomingDef(turnRate, seek, cone)`): in each step the shot turns its flight toward the nearest ship of another team it can see, by at most `turnRate` degrees per second (above 0, at most 1 080), keeping its speed; it falls in gravity by the weapon's gravity factor as any shot does. It sees a ship within `seek` e (above 0, at most 5 000), within `cone` degrees either way of its flight (above 0, at most 180), and with no wall or body between them. So a missile is led round a body: behind it the missile loses sight of its target, and flies on where it was going.
- **`beam`** (`BeamDef(range)`): the weapon fires a beam instead of a shot. It hits at once, in the step it is fired, the first wall, body, loose object or ship on a straight line from the ship's centre along the nose, within `range` e (above 0, at most 5 000). It is not bent by gravity, has no mass and pushes nothing. The fire rate is its charge.

**At most one of `mine`, `spread` and `beam`;** a mine or a beam does not seek; a beam does not explode (`blastImpulse` 0). The checks name the field.

A weapon of version 3 is read with the three fields null, and fires as it did; a version 3 file that holds one of them is refused (`WeaponV3ToV4`). The format 3 constructor of `WeaponDef` is kept. Sample: `format/src/test/resources/data/v3/weapons/mine.json`.

### Ship format 4

Version 4 lets a class carry the jump (`jump`) and the shield pulse (`shieldPulse`) among its equipment, each with its mass, as the afterburner and the brake (`ShipDef.EQUIPMENT`). A version 3 class carries what it did; a version 3 file that names either is refused (`ShipV3ToV4`). Sample: `data/v3/ships/fighter.json`.

### Tuning format 8: five names of this part

`TuningV7ToV8` adds, kept together in its list so that part B's names can join them at the merge:

| Name | Value | What it is |
|---|---|---|
| `jump.distance` | 120 | how far a jump moves the ship along its nose, in e |
| `jump.charge` | 6 | seconds after a jump before the next |
| `shieldPulse.impulsePerShield` | 15 | the pulse's impulse per point of shield it empties |
| `shieldPulse.reach` | 160 | how far its wave reaches, in e |
| `shieldPulse.damagePerImpulse` | 0.012 | what its wave does near its centre per unit of impulse, as the bomb's |

A version 7 file gets them with these values. Sample: `data/v7/tuning.json`. The simulation's `Tuning.NAMES` holds them at its end, so `Simulations.tuningNames()` gives them to the flight lab's panel.

### The reference sums

The state sum covers every tuning value (`World.stateHash`), so the five names moved every reference sum. Left out of the sum, each is the value before; recorded again:

| Sum | Before | After |
|---|---|---|
| `DeterminismTest` (the flight lab's world) | `0xe647ccfbd394ee05` | `0xf4e9a937045e0a77` |
| `MatchDeterminismTest` (a bot duel) | `0x9623fde489aaff52` | `0x67babce9189b0f90` |
| `flight.replay` (recording format 1) | `d1114fd9596a463d` | `65d12372cebf7c6f` |

## Consequences

- **Planted faults** (each caught, then put back): `TuningV7ToV8` left out of the migrations; the check of a weapon's kind left out; `ShipV3ToV4` letting a version 3 class name the jump. `ShipsAndWeaponsFormatTest` failed three of four tests.
