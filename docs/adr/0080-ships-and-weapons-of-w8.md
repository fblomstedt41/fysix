# 0080 The ships and weapons of W8

**Status:** in force, with an addendum after the merge with part B (2026-12-09, `0083`), one on the Scout's engine (2026-12-10, `0090`) and one on hulls and shields (2026-12-10, `0093`). 2026-12-04. Wave W8, part A. Changes `format.api` (weapon format 4, ship format 4, tuning format 8; `SpreadDef`, `HomingDef`, `BeamDef`) and `sim.api` (`Ability.JUMP`, `Ability.SHIELD_PULSE`; `SimEvent.Beamed`, `Jumped`, `ShieldPulsed`; `ShipStatus.abilityCharge`), and adds to `ai.api` a second `Bots.duel`. Written in English at the customer's request.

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

The values come from chapter 3's table and chapter 21, with the masses divided by ten, as the Fighter's 100 is its 10, and the shields by two, as the Fighter's 100 is its 50; acceleration is the bare class with a full tank, as the Fighter's 200. They were then tuned in the data files until each pair of classes lay within 35–65 % (`ClassBalanceTest`), under one more rule: every class must lift off every start point of every shipped level with its heaviest load (below). Where a value left the table, the table's is in brackets.

| Class | Mass | Radius | Engine | Accel. bare (e/s²) | Accel. heaviest load | Turn (°/s) | Hull | Shield | Energy, per s | Weapons | Magazine |
|---|---|---|---|---|---|---|---|---|---|---|---|
| Scout | 6 | 5 (5) | 1 900 | 279 (280) | 200 | 360 | 90 (60) | 60 (20) | 100, 20 | spreader, missile | 6 missiles |
| Fighter | 10 | 6 (6) | 2 200 | 200 | 163 | 300 | 100 | 50 | 100, 20 | cannon, bomb | 4 bombs |
| Bomber | 18 | 8 (8) | 2 920 | 151 (140) | 120 | 220 | 180 (160) | 70 (60) | 120, 20 | rocket, mine | 2 mines |
| Defender | 30 | 9.5 (11) | 4 240 | 133 (100) | 120 | 160 | 180 (300) | 85 (125) | 200, 30 | laser, bomb | 4 bombs |

The table's lengths, 10, 12, 16 and 22 e, are read as diameters; the Defender's circle is 9.5, not 11, because Vågbrytaren's start points stand 10 e above its core, and a larger ship would start inside it. Its outline is drawn to 9.5 along the nose and 7.5 across.

Every class may carry each of the four pieces of equipment; their masses scale with the class: the Fighter's afterburner 0.5, brake 0.3, jump 0.5, shield pulse 0.4, and the others' by roughly the class's mass over 10 (the Scout's 0.3, 0.2, 0.3, 0.3; the Bomber's 0.9, 0.5, 0.9, 0.7; the Defender's 1.5, 0.9, 1.5, 1.2).

| Weapon | Speed | Rate /s | Shot mass | Damage | Life s | Energy | Rounds | Most live | Kind |
|---|---|---|---|---|---|---|---|---|---|
| Spreader | 450 | 2.5 | 0.04 | 12 a shot | 1.0 | 10 a volley | – | 15 | 5 shots over 40°: reach 450 e, a quarter of the cannon's |
| Rocket | 350 | 1.5 | 0.5 | 27 | 3 | 15 | – | 3 | wave 800 at the centre, reach 120, 0.02 per impulse |
| Missile | 300 | 0.75 | 0.4 | 40 | 5 | – | 1 | 2 | turns 120°/s, sees 800 e, cone 90° either way |
| Laser | – | 0.5 | – | 40 | – | 50 | – | – | beam of 1 200 e every 2 s |

**FX_R03.04's 25 %:** between every two classes the acceleration or the turn rate differs by at least 25 % of the larger. The accelerations, bare with a full tank, are 279, 200, 151 and 133 e/s²; the turn rates 360, 300, 220 and 160 °/s. The Scout and the Fighter differ by 28 % in acceleration; the Fighter and the Bomber by 27 % in turn rate (25 % less a hair in acceleration); the Bomber and the Defender by 27 % in turn rate; the rest by more. `ClassValuesTest` in `ai` holds the shipped classes to it.

**Every class lifts off every shipped start point.** A start point is checked against the weakest engine among the pilots as they start (`0060`, addendum). The strongest pull at a shipped start point is Vågbrytaren's, 115 e/s². The Bomber and the Defender were first at 2 720 and 3 180, 107 and 94 e/s² with their heaviest load, and the game refused to open: `GameData` judges every shipped level with four ships of every class. Their engines were raised until the heaviest load gives 120, and the Bomber carries two mines, not three, each weighing 2. A player's own level is judged with the Fighter alone, as before W8 (the editor judges a level with the Fighter's heaviest load), so a level that played before still opens; if a class chosen cannot play it, the setup stays and says so (`setup.cannotStart`) instead of starting.

**The balance** (`ClassBalanceTest`, tag `slow`, about 30–55 s on this machine): each pair of classes 40 duels: the five duel levels, Modern and Klassisk with a 180 s limit, both start places, two seeds, one with both bots at medium and one at hard; each class with its first piece of equipment (the afterburner) and full magazines; the first second of each match on controls drawn from its seed, as in the soak; a draw counts half. The report goes to `ai/build/bots/klasser.md`.

| A | B | Matches | A won | B won | Drawn | A's share |
|---|---|---|---|---|---|---|
| Scout | Fighter | 40 | 15 | 19 | 6 | 45.0 % |
| Scout | Bomber | 40 | 16 | 19 | 5 | 46.3 % |
| Scout | Defender | 40 | 17 | 20 | 3 | 46.3 % |
| Fighter | Bomber | 40 | 14 | 18 | 8 | 45.0 % |
| Fighter | Defender | 40 | 22 | 14 | 4 | 60.0 % |
| Bomber | Defender | 40 | 18 | 17 | 5 | 51.2 % |

With 40 matches a share's standard error is about 8 points, so the test shows that no pair is lopsided, not that each is even. The equipment was not varied: every bot flew with the afterburner.

How it got there, in eleven rounds: at the first values the Fighter won 95–98 % against the Bomber and the Defender and 94 % against the Scout. The Bomber's rockets took rounds, six a life, and then it had nothing to fire: the rocket now takes energy. The laser bot fired on its angle and missed most beams: it now fires when the beam would hit, and then the Defender won everything until its laser came down to 40 every two seconds. The Scout, whose agility the bots do not use, got the Fighter's toughness and a stronger fan. Then the start points: the stronger engines made the Bomber and the Defender win 70 % against the Fighter, and the Defender's smaller circle made it win 83 % against the Scout; their hulls and shields came down until the table above.

### In the game

- **The classes in `GameData`:** `GameData.CLASSES` lists the four ship files, the Fighter first; `weapons()` gives every match the cannon, the bomb, the mine and the shrapnel as before, and the spreader, the rocket, the missile and the laser after them. Adding weapons to a match's list changes nothing for a Fighter duel: a weapon is found by its id.
- **Every ship and weapon open from the start (FX_R13.10):** the setup's row "skepp och utrustning" cycles every class with each of its pieces of equipment and none: "jagare, efterbrännare", … "försvarare, ingen utrustning", and round. Nothing is locked: no profile, progress or rank opens a class. The four classes carry every weapon of the game but the shrapnel. The row is offered in every mode with players' choices (duel, race, waves); a mission's player flies what the mission gives it, the Fighter. Part B's team modes use the same setup; they are not in this branch, so FX_R13.10 stays in progress until they are, with the row.
- **The row of rounds** is named by the class's second weapon: "bomber" for the Fighter and the Defender, "missiler" for the Scout, "minor" for the Bomber; another class starts with its magazine full. The Fighter with its afterburner is first, and its texts are unchanged ("jagare, efterbrännare", "bomber 4"), so the approved `game-setup.png` does not move: the two strings are now made of `setup.loadout` "{0}, {1}", `class.fighter` and `setup.afterburner`, which give the same words.
- **The display:** the weapon line names each slot's first weapon (Kanon, Spridare, Raket, Laser, each with "(energi)" or "(ammunition)"); the kit line names the equipment, a jump's charge while it charges ("Hopp om 4 s"), and the rounds left of the second weapon by its name ("Bomber 4", "Missiler 6", "Minor 2"). The Fighter's lines are as before.
- **Drawn:** each player's slot in its class's outline (`GameView.classes`, `GameScene`); a rocket or a missile as a dart with a tail along its flight, four times its radius; a laser's beam as a line in the player's colour from the ship to where it ended, fading over an explosion's flash time (`explosion.flashLife`, 0.25 s); a jump as a flash at both ends, 2.5 times the ship's radius; the shield pulse as the shockwave it is, with its rings and flash.
- **Sounds:** every weapon's shot sounds as the cannon's (`Sound.SHOT`, on `Fired`), the laser too; the shield pulse sounds as a small explosion (its wave's `Exploded`). **The jump has no sound**: no existing sound fits it, and this part makes no new sound files.
- **The bots in the game** fly the new `Bots.duel`, with the class and equipment chosen for their seat.
- **The recording:** each slot of a match's setup line gets a fifth field, the class it flew: `duel levels/tvillingarna.json data/rules/modern.json 3:AFTERBURNER:0,4:person:fighter 3:AFTERBURNER:0,2:easy:bomber`. A line without it is read as the Fighter. A mission's line is as W7 froze it (`0079`): its player flies the Fighter. `DuelRecording.DATA` lists the three new ship files and the four new weapon files, so their checksums bind a recording.
- **A player's own level** that a class chosen cannot play: the setup logs the problem as a warning and shows `setup.cannotStart`, "Ett av de valda skeppen kan inte spelas på den här banan", instead of starting.
- **The flight lab:** a scene, "Missilen runt en kropp och lasern i ett starkt drag" (`MissileAndLaserScene`, id `vapen-w8`). A Scout fires a missile past a planet that hides its target: in the 3.2 s the planet hides the target, the missile turns at most 0.06 of its turn rate in a step, which is the pull bending it, not the missile seeking; it passes 106 e above the surface and, in this setup, does not find the target again before its life ends. A Defender fires the laser across a pull of 100 e/s² at a target 1 000 e away: the beam ends level with where it began, and hurts the target by 40 in the step it is fired, where a cannon shot would have fallen 139 e. `LabTest` holds the three requirements.
- **The probe image** `game-classes.png` (`RenderProbe`, on the probe level `probe/classes.json`): player 1 a Defender just after its laser, player 2 a Scout holding both triggers, and bots in a Bomber and a Fighter. It is written to `client-gdx/build/render`, not installed as a reference.

## Consequences

- **Planted faults** (each caught, then put back):
  - in the formats: `TuningV7ToV8` left out of the migrations; the check of a weapon's kind left out; `ShipV3ToV4` letting a version 3 class name the jump. `ShipsAndWeaponsFormatTest` failed three of four tests.
  - in the classes: the Bomber's engine at 2 400 and its turn at 200, so that it differs from the Defender by under a quarter in both. `ClassValuesTest` failed.
  - in the duel bot, all at once: no equipment used; the laser fired on its angle; the gun's reach left out of its range; a mine laid when the target does not follow. `DuelBotKitTest` failed seven of nine tests.
  - in the simulation, all at once: the spreader's shots all straight ahead; the missile never seeking; the beam reaching ten times its range; a rocket that hurts not exploding where it hits; the jump measuring no distance to a wall edge; the pulse sparing the other ship instead of its own. `NewWeaponsTest` and `JumpAndPulseTest` failed seven of eleven tests, each fault at least once.
  - in the game, at once: the setup offering the first class only, and the Defender carrying the cannon in place of the laser. `ClassesGameTest` failed all three of its tests.
- **A reference image moves:** `lab-screen.png` differs from its approved reference in 135 pixels of one line, the tuning panel's "(85 till nedanför)", now "(90 till nedanför)": the panel lists every tuning value, and tuning 8 adds five. As at every earlier gain of tuning values, the reference must be approved anew (`bildgranskare`, a `golden` commit); this part does not change it, and part B's names will move the same line again, so it is best approved once after the merge. Every other reference image matches, `game-setup.png` included.
- **The soak and the ladder** keep the old `Bots.duel` and the Fighter: their matches are W7's, step for step. The ladder (`BotLadderTest`, run in `slowTest` with the rest, 86 s) gave `0063`'s numbers again: medium beat easy 38 of 40, hard beat medium 36, hard beat easy 40. The soak, run at `c231fb5` (`./gradlew soak`, 9 min 55 s), gave W7's headline again: 1 000 matches, 17 034 797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems. Its `matcher.jsonl` was not compared byte for byte with W7's, which this worktree does not hold. `MatchDeterminismTest`, which plays a minute of a bot duel and compares its state sum, passes with the old bot and only the tuning sum recorded again.
- **Statuses:** done: FX_R03.04, FX_R06.04, FX_R06.04.02, .03, .04, .05, .11 and .12. In progress: FX_R13.10, until the team modes are in (above). Planned, not built here: FX_R06.12 (below), and FX_R03.14, FX_R06.11 and FX_R11.20, which are not this part's.

### Not built, and why

- **FX_R06.12, the laser-only mode where one hit destroys** (Kan): it needs a rule set to say which weapon every ship carries and that one hit destroys, a new field of the rule set format and so its version 2 with a migration and a sample, and a setup that hides the class row under it. Not cheap next to the rest; left planned.
- **The editor** still judges a level with the Fighter alone; it does not say that a start point is too steep for the Bomber or the Defender.
- **Varied equipment in the balance:** every bot in `ClassBalanceTest` flies with the afterburner. The jump, the brake and the shield pulse are each shown at work in `DuelBotKitTest`, not in the balance.
- **The other classes' displays** (the Scout's missiles, the Defender's laser line, a jump charging) are drawn by the same code as the Bomber's, which `ClassesGameTest` shows; the text walk does not reach them, and `TextWalkTest` lists them as not reached.

### Questions for the customer

1. **The table's values versus balance.** To make the duels even between bots, the Scout got 90 hull and 60 shield (the table: 60 and 40 at our halved shields, 20), the Bomber 180 and 70 (160, 60), the Defender 180 and 85 (300, 125), and the Bomber and the Defender stronger engines (bare 151 and 133 e/s² against the table's 140 and 100) so that they lift off Vågbrytaren. Should the classes keep the table's character (a weak Scout, a very tough Defender) and the balance come from elsewhere, or is this acceptable?
2. **Lengths as diameters:** the table's lengths (10, 12, 16, 22 e) are read as the collision circle's diameter, and the Defender's circle is 9.5, not 11, to fit Vågbrytaren's start points. Or should Vågbrytaren's start points move?
3. **Which weapons a class carries** is the builder's choice: Scout spreader and missile, Fighter cannon and bomb, Bomber rocket and mine, Defender laser and bomb. Should a player choose the weapons too, or the class decide?
4. **The rocket takes energy, not rounds,** so that the Bomber always has something to fire; the missile takes rounds, six for the Scout. Is that the intended split?
5. **The jump stops short of walls** and does not pass through them. Should it pass through a thin wall, as a teleport would?
6. **The shield pulse** hurts only within a quarter of its reach, as every shockwave does, and needs any shield at all. Should it need a full shield, or hurt more?
7. **A jump has no sound.** Should one be made in W9 with the other sounds?

### What only a person can judge

Whether each class feels different to fly and is worth choosing; whether the spreader, the missile and the laser are fun; whether a missile can be led round a planet by a person as the lab shows a bot's missile losing sight; whether the beam and the darts read on screen; whether the jump's charge and the shield pulse are worth their equipment slot. That is the wave's human check: four people play every mode.


## Addendum 2026-12-09: merged with part B

Part B, the team modes (`0081`), was merged onto this part; `0083` records how. What it changes here:

- **FX_R13.10 is done.** The row "skepp och utrustning" is offered in every mode with players' choices, the five team modes too, and `TeamClassesGameTest` shows it in each; the bots in a team mode's free places fly the fighter with its afterburner (`0083`).
- **Tuning format 8 has seven names:** these five and part B's `mode.reach` and `collect.carry`, in one `TuningV7ToV8`. The reference sums are this note's: part B's two are summed only in a team mode.
- **The recording:** a slot of a team mode's line names its team after its class, as a sixth field.
- **`lab-screen.png`** reads "(92 till nedanför)", not "(90 till nedanför)": seven names more than W7's.

## Addendum, 2026-12-10: the Scout's engine is `0090`'s

The W8 gate's requirements audit, round 2 (N9), found that this note's class table still gives the Scout's engine as 1 900 and its acceleration as 279, with no pointer to the change after it.

- **The Scout's engine is 2 150, not 1 900,** since `0090` (N5): FX_R03.04's 25 % is read there as the classes are flown, with full magazines and each piece of equipment, and the Scout and the Fighter missed it with the old engine. `0090`'s table is the current one for the Scout: bare with a full tank **316.2 e/s²**, as it starts 226.3–233.7 e/s², turn rate 360 °/s unchanged. The other classes are as in the table above, and so is the balance table's "before" column; `0090` has the balance after.
- **The Scout now departs further from chapter 3.** Chapter 3's class table (`kravspecifikation.md`) gives the Scout 280 e/s² empty. This note's table gave 279 (280), within a hair of it; the Scout now has 316, 13 % above. `0090` does not mention chapter 3's table.
- **Question for the customer,** added to this note's first question: the Scout's acceleration bare is now 316 e/s² against chapter 3's 280, so that it differs from the Fighter by a quarter as the two are flown. Is that acceptable, or should the 25 % come from elsewhere (`0090` tried the turn rate, 400 °/s, and it broke the duel balance against the Defender)?

## Addendum, 2026-12-10: hulls and shields are `0093`'s

At the W8 gate the balance was retuned against the game's neutral pilot (`0093`). The class table above changes in four values: the Scout's hull 90 → **80** and shield 60 → **50**, the Bomber's hull 180 → **165**, the Defender's hull 180 → **210**. No mass, engine or turn rate moved, so the accelerations, the 25 % and every start point's lift-off are as above (with the Scout's engine of `0090`). This note's balance table was flown with the duel bot of this note, before `0092`'s fixes; `0093` has the game's neutral pilot before and after.
