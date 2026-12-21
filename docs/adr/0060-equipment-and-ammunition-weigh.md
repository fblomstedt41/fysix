# 0060 Equipment and ammunition weigh

**Status:** in force. 2026-12-01. Wave W5. Changes `sim.api`:
- `Pilot` gets its rounds;
- `ShipStatus` gets the equipment, the rounds, the mass and the acceleration;
- `SimEvent` gets `EquipmentChanged`;
- `Ability` names its piece of equipment.

Changes the ship class format to version 3, and lets a weapon take ammunition. Written in English at the customer's request.

## Context

The requirements:
- **FX_R03.02:** a ship's acceleration is its engine's force over its total mass, the sum of hull, equipment, ammunition, fuel and cargo.
- **FX_R03.06:** equipment and ammunition weigh, so that the choice of load is a trade-off against agility.
- **FX_R03.07:** equipment is chosen before the match and can be changed while the ship stands landed on a pad.
- **FX_R02.12 and FX_R07.03.08:** a landed ship on a pad is refuelled, repaired and can change its equipment.
- **FX_R03.05:** the HUD shows the mass and the ratio of engine force to mass.

Until now:
- **What weighed:** only the hull and the fuel.
- **Equipment:** the afterburner or the brake, chosen before the match, weighed nothing.
- **Ammunition:** no weapon took any. The weapon format had the field `ammoCost`, which had to be 0.
- **Equipment pads:** a level could not have one; `LevelChecks` refused them until now.

## Decisions

### The ship class file, format 3

Version 3 adds two fields:
- **`equipment`:** the pieces of equipment the class can carry, by name (`afterburner`, `brake`), each with the mass it adds.
- **`magazines`:** the most rounds the class carries, by weapon id.

A version 2 file is carried over: it gets both pieces at mass 0 and no magazines, so it flies as before. A sample of version 2 is kept in the format's test files.

### Ammunition

- **A weapon's `ammoCost`** is now the whole rounds one shot takes. A weapon with a cost fires only while rounds are left; a weapon without one fires as before.
- **A round weighs what its shot weighs** (`shotMass`), so no new value is needed. The shot that leaves takes its mass with it, and the recoil acts on the lighter ship.

### The pilot

- **`Pilot`** carries its rounds: one number per weapon mount, from 0 to the class's magazine. The older constructors give the full magazines.
- **Equipment the class does not carry,** or more rounds than fit, is refused.
- **A ship comes back** with the rounds its pilot chose.

### Mass

**A ship's mass** is the hull, the fuel, the equipment carried, and every round left. The acceleration, the brake and the recoil all use it.

### Equipment pads

- **Swapping.** A ship landed on a pad that serves its team and offers `equipment` swaps its equipment with a new press of the ability button. It goes to the next piece the class carries, then to none, and round again. The press is spent on the change and does not fire the ability. The step gives an `EquipmentChanged` event.
- **Filling.** The pad fills the rounds up to the load the pilot chose, not to the full magazine. On a pad without `equipment`, the ability fires as anywhere else.

### Ship status

`ShipStatus` gives the equipment carried, the rounds left per mount, the total mass and the acceleration, for the HUD. The flight lab's ship reports 0 for both, like its other values.

### The shipped fighter

- **Equipment:** an afterburner of 0.5 and a brake of 0.3.
- **The bomb:** takes one round, and the fighter's magazine holds 4. A bomb's shot weighs 0.5, so a full magazine weighs 2.
- **Speed:** bare, with a full tank, the fighter weighs 11 and reaches 200 e/s². With the afterburner and four bombs it weighs 13.5, about 163 e/s², 19 % slower.
- **The cannon** takes no ammunition.

## Consequences

- **The lab and the fighter.** The flight lab's ship is still the fighter with a full tank and nothing else on board. The test that compares the two now flies a bare fighter.
- **The duel's reference sum changes** (`MatchDeterminismTest`), because the shipped fighter is heavier. The flight lab's sum does not change.
- **Still to come in the client:**
  - choosing the rounds and the equipment in the setup menu (offering only what the class carries);
  - the HUD's mass, acceleration and rounds left (FX_R03.05);
  - showing the change on a pad.

  Until then FX_R03.06, FX_R03.07 and FX_R03.05 are in progress.
- **Cargo (FX_R03.02)** comes with the objects a ship can carry, in a later wave.
- **The masses are the builder's choice** and a question for the customer: 0.5, 0.3, four bombs, and a bomb that has a round at all. Before, the bomb was limited only by its energy, its rate and two in the air.

## Addendum, 2026-12-01: chosen in the menu, and recorded

- **The setup menu** has four rows per player: who plays, lives, the equipment (what the class carries, then none), and the bombs carried, from none to the magazine. Every player starts with a full magazine and the first piece the class carries.
- **A recording's setup line** gives each pilot as `lives:ABILITY:rounds`, the rounds one number per mount, separated by commas (`3:BRAKE:0,2`). A line without rounds, from before, is read as full magazines.

## Addendum, 2026-12-02: the start check weighs the load (W5 gate, flight lab B5)

The check that the engine can lift a ship off every start point (FX_R07.09) used the bare hull with a full tank: 200 e/s² for the Fighter. A start point pulling 173 e/s² passed, yet the Fighter as the menu starts it, laden at 163 e/s², could not leave it.

- **The game's check** now uses each pilot's ship as it starts: hull, full tank, the chosen equipment, and the chosen rounds, each weighing its weapon's shot mass.
- **The editor's check** uses the heaviest load a player may choose: full magazines and the heaviest equipment the class carries, which comes to 163 e/s² for the Fighter.

**Still at the bare 200 e/s²:**

- the editor's aids: the circle within which a pull beats the engine, and the readings;
- the flight lab's scene "Banans värld".

These wait for the customer's answer to what the Fighter flies by default. A pilot who swaps to heavier equipment on a pad, and then comes back at a start point, is not covered either: the check uses what the pilot starts with.
