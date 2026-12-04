# 0080 The ships and weapons of W8

**Status:** in force. 2026-12-04. Wave W8, part A. Changes `format.api` (weapon format 4, ship format 4, tuning format 8; `SpreadDef`, `HomingDef`, `BeamDef`) and `sim.api` (`Ability.JUMP`, `Ability.SHIELD_PULSE`; `SimEvent.Beamed`, `Jumped`, `ShieldPulsed`; `ShipStatus.abilityCharge`), and adds to `ai.api` a second `Bots.duel`. Written in English at the customer's request.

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

### In the simulation

- **The spreader** (`Combat.fireOne`): one volley of `count` shots, each a shot of the weapon. Each shot recoils the ship by its own momentum. A weapon of one shot fires exactly as before: the same headings, the same recoil, in the same order of operations, so the Fighter's duels are unchanged step for step.
- **The rocket** needs no code of its own: it is a heavy shot (0.5, ten times the cannon's) that explodes where it hits or where its life ends, with a small wave (800 at the centre, reach 120, against the bomb's 2 500 and 250).
- **The homing missile** (`Combat.seek`): before gravity in each step, a shot whose weapon seeks turns toward the nearest ship of another team than its owner's that it sees (within `seek`, inside `cone` of its flight, no wall or body crossing the line). Its turn is at most `turnRate` × the step; its speed is kept; gravity then acts on it by its factor. A turret's shot never seeks. A missile's hit is no aerobatics: the curve is its own, not gravity's.
- **The laser** (`Combat.beam`): one ray from the ship's centre along the nose, to the first wall edge, body, loose object or ship of another team (any ship when teammates may hurt each other), within its range. It hurts by the weapon's damage alone and pushes nothing. Events: `Fired`, then `Beamed(slot, weaponId, from, to, hit)`, then the damage.
- **The jump** (`Abilities.jump`): on a new press, with no charge left, the ship moves along its nose by `jump.distance`, tried in steps of half its radius; it stops at the last place where its circle is in no wall, at least its radius from every wall edge, and clear of every body, loose object and other ship. A jump that finds no room moves nothing and spends no charge. The ship keeps its velocity and lets go of what it sat on; its charge is `jump.charge` (`ShipStatus.abilityCharge` counts it down). The step's shots and collisions are measured from where it lands (`Combat.startX/startY` are reset), so the jump itself is not swept: shots, a race's gates and a mission's zones are not tested along it. Event: `Jumped(slot, from, to)`.
- **The shield pulse** (`Abilities.pulse`): on a new press, with any shield, the whole shield goes into a wave at the ship of `shield × shieldPulse.impulsePerShield`, reach `shieldPulse.reach`, hurting by `shieldPulse.damagePerImpulse` within the waves' share of the reach that hurts (`wave.damageReach`, a quarter). Its own ship is spared: the wave's bit is set on it as the wave starts (`Waves.spare`), so it is neither pushed nor hurt. The shield is empty and recharges after its pause, as after a hit; the pulse ends the protection of a ship that came back, as firing does, and is not sent where the rules let no weapon fire. Events: `Exploded`, then `ShieldPulsed(slot, x, y, impulse)`.
- **The state sum:** `Ability.JUMP` and `SHIELD_PULSE` are numbered 3 and 4 in `Ships.hash`; a ship's charge is added only when it carries the jump or has a charge, so the sum of every ship that does neither is what it was.
- **`ShipStatus`** gets `abilityCharge`; its constructor of W6's eighteen values is kept, giving 0.

### The duel bot with all its kit

`Bots.duel(bots, level, ship, weapons, seed)` is new: the duel bot of `0063`, with its priorities unchanged, that uses everything its class carries and its pilot's piece of equipment (`Orders.duel(ship, weapons)`, `DuelBot.equipment`). The old `Bots.duel(bots, level, ship, weapon, seed)` is kept and flies exactly as before, with the gun alone: its orders say not to use the equipment, and every new rule is behind that. The game's bots fly the new one; the soak, the ladder and `MatchDeterminismTest` keep the old one, so their numbers are W7's.

| Kit | What the bot does |
|---|---|
| Cannon, spreader, rocket in the first mount | fires at its lead as before, but no farther than the gun reaches (a shot's speed × its life, or a beam's range), and closes in to its share of that: the spreader's bot comes to within 0.6 × 450 e |
| Laser | aims straight at the target, with no lead and no gravity; fires only when the beam along its nose would pass within the target's radius |
| Bomb, rocket in the second mount | lets it go when its predicted path meets the target's within `bombMiss`, as a computer ship does, but does not come at the target from above for it (`Orders.fromAbove` is false): the Fighter's approach is that of the gun |
| Homing missile | fires when the target is in sight, within the missile's `seek` and within half its cone of the nose |
| Mine | lays it only when the target follows it: within `notice` and more than a right angle off the nose |
| Afterburner | lights it while attacking a target beyond its range, in sight, the nose within `aligned` of it, with more than half its tank |
| Brake | holds it while it keeps out of a crash at more than its `approachSpeed` |
| Jump | when charged: along a dodge its nose already lies on (within `aligned`), or toward a target beyond its range with the nose within `aimed` of it |
| Shield pulse | when the target is in play, within half its `standoff` (150 e), and its shield is at least `dodgeBelow` of a full one |

The bot presses the ability button only in the step it thinks, so each press is a new one; the brake it holds until it thinks again. No new value in the bots' data: each rule uses one the bot already flies by.

### The classes and weapons, and the balance

The values come from chapter 3's table and chapter 21, with the masses divided by ten, as the Fighter's 100 is its 10, and the shields by two, as the Fighter's 100 is its 50; acceleration is the bare class with a full tank, as the Fighter's 200. They were then tuned in the data files until each pair of classes lay within 35–65 % (`ClassBalanceTest`). Where a value left the table, the table's is in brackets.

| Class | Mass | Radius | Accel. (e/s²) | Turn (°/s) | Hull | Shield | Energy, per s | Weapons | Magazine |
|---|---|---|---|---|---|---|---|---|---|
| Scout | 6 | 5 | 280 (1 900 / 6.8) | 360 | 90 (60) | 60 (20) | 100, 20 | spreader, missile | 6 missiles |
| Fighter | 10 | 6 | 200 | 300 | 100 | 50 | 100, 20 | cannon, bomb | 4 bombs |
| Bomber | 18 | 8 | 140 (2 720 / 19.4) | 220 | 200 (160) | 80 (60) | 120, 20 | rocket, mine | 3 mines |
| Defender | 30 | 11 | 100 (3 180 / 31.8) | 160 | 270 (300) | 125 | 200, 30 | laser, bomb | 4 bombs |

Every class may carry each of the four pieces of equipment; their masses scale with the class: the Fighter's afterburner 0.5, brake 0.3, jump 0.5, shield pulse 0.4, and the others by the class's mass over 10.

| Weapon | Speed | Rate /s | Shot mass | Damage | Life s | Energy | Rounds | Most live | Kind |
|---|---|---|---|---|---|---|---|---|---|
| Spreader | 450 | 2.5 | 0.04 | 12 a shot | 1.0 | 10 a volley | – | 15 | 5 shots over 40° |
| Rocket | 350 | 1.5 | 0.5 | 25 | 3 | 15 | – | 3 | wave 800, reach 120, 0.02 per impulse |
| Missile | 300 | 0.75 | 0.4 | 40 | 5 | – | 1 | 2 | turns 120°/s, sees 800 e, cone 90° |
| Laser | – | 0.5 | – | 40 | – | 50 | – | – | beam 1 200 e |

**FX_R03.04's 25 %:** between every two classes the acceleration differs by at least 25 % of the larger: 280, 200, 140 and 100 e/s² (the turn rates 360, 300, 220 and 160 differ by at least 17 %). `ClassValuesTest` in `ai` holds the shipped classes to it.

**The balance** (`ClassBalanceTest`, tag `slow`): each pair of classes 40 duels: five duel levels, Modern and Klassisk with a 180 s limit, both start places, two seeds, one with both bots at medium and one at hard; each class with its first piece of equipment (the afterburner) and full magazines; a draw counts half.

| A | B | Matches | A won | B won | Drawn | A's share |
|---|---|---|---|---|---|---|
| Scout | Fighter | 40 | 15 | 19 | 6 | 45.0 % |
| Scout | Bomber | 40 | 15 | 19 | 6 | 45.0 % |
| Scout | Defender | 40 | 17 | 20 | 3 | 46.3 % |
| Fighter | Bomber | 40 | 13 | 16 | 11 | 46.3 % |
| Fighter | Defender | 40 | 19 | 15 | 6 | 55.0 % |
| Bomber | Defender | 40 | 12 | 20 | 8 | 40.0 % |

How it got there, in five rounds: at the first values the Fighter won 95–98 % against the Bomber and the Defender and 94 % against the Scout. The Bomber's rockets took rounds, six a life, and then it had nothing to fire: the rocket now takes energy. The laser bot fired on its angle and missed most beams: it now fires when the beam would hit, and then the Defender won everything until its laser was brought to 40 every two seconds and its hull to 270. The Scout, whose agility the bots do not use, got the Fighter's toughness and a stronger fan.

## Consequences

- **Planted faults** (each caught, then put back):
  - in the formats: `TuningV7ToV8` left out of the migrations; the check of a weapon's kind left out; `ShipV3ToV4` letting a version 3 class name the jump. `ShipsAndWeaponsFormatTest` failed three of four tests.
  - in the classes: the Bomber's engine at 2 400 and its turn at 200, so that it differs from the Defender by under a quarter in both. `ClassValuesTest` failed.
  - in the duel bot, all at once: no equipment used; the laser fired on its angle; the gun's reach left out of its range; a mine laid when the target does not follow. `DuelBotKitTest` failed seven of nine tests.
  - in the simulation, all at once: the spreader's shots all straight ahead; the missile never seeking; the beam reaching ten times its range; a rocket that hurts not exploding where it hits; the jump measuring no distance to a wall edge; the pulse sparing the other ship instead of its own. `NewWeaponsTest` and `JumpAndPulseTest` failed seven of eleven tests, each fault at least once.
