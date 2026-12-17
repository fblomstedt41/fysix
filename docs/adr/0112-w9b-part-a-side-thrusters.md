# 0112 W9b part A: side thrusters

**Status:** in force. 2026-12-17, wave W9b, part A (`0111`). Written in English at the customer's request. Changes `sim.api` (`PlayerInput`, `ShipState`), `format.api` (`ShipDef`, the new `SideThrustersDef`, ship format 6), and `clientcore.api` (`Action`, `PadControl`).

## Context

FX_R03.14 (Kan, FS-2007): "Sidomotorer vars kraft inte går genom masscentrum ska kunna ge skeppet vridning som bieffekt." The plan's delivery 2 for W9b: "Sidomotorer vars kraft inte går genom masscentrum och därför vrider skeppet". FX_R02.01 holds for every ship: rotation is steered directly, and there is "ingen rotationströghet som förval".

The requirement does not say how a player fires side thrusters, which classes have them, how strong they are, or what stops the turn they give. Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**A class may have side thrusters.** Ship format 6 adds the field `sideThrusters` to a class, null for a class without them:

- `force`: in the unit of the engine's force. Over the ship's mass it is the sideways acceleration.
- `offset`: where along the nose the force acts, in e from the centre of mass. Positive is ahead of the centre, negative behind it, 0 through it.
- `settle`: the seconds the stabiliser takes to stop a turn from the thrusters as fast as the class's full turn rate.

The checks refuse a force or a settling time that is not positive, an offset outside the ship's radius, and side thrusters on a mother ship. `ShipV5ToV6` gives a class of version 5 none, and refuses a version 5 file that names the field. The shipped classes stay at their versions and are migrated as they are read. Only `scout.json` is written in version 6. The ship format is raised once for the wave: a later part of W9b that changes a class adds to version 6.

**Two buttons.** `PlayerInput` gets `BUTTON_SIDE_LEFT` (bit 4) and `BUTTON_SIDE_RIGHT` (bit 5). Held, they push the ship to its left or to its right, square to its nose. Both together push neither way. The replay stores the buttons as one number, so a recording of before W9b reads as it did. A class without side thrusters takes no notice of the buttons, so FX_R02.01 holds for it unchanged.

**The push.** While a side is held, the thrusters add the acceleration `force / mass` to the left or the right, in the same step and through the same speed limits as the engine's push. The mass is the ship's whole mass at that moment, laden as the engine's is.

**The turn.** The force acts `offset` ahead of the centre, so it turns the ship by the torque `force × offset`. The moment of inertia is that of a disc of the ship's radius and its whole mass, `mass × radius² / 2`. A push to the left ahead of the centre turns the ship to the left, counter-clockwise; behind it, to the right. The turn is held in its own value, `sideSpin`, and is added to the turn the pilot steers. It is never faster than the class's full turn rate. Once the thrusters stop, the stabiliser takes it away at the full turn rate over `settle` seconds. The pilot's own steering is unchanged: it ramps and stops as FX_R02.01 says, and the turn from the thrusters lies on top of it.

This is the builder's reading of "vridning som bieffekt": the turn is a side effect the pilot sees and corrects, and it does not stay. Without a stabiliser a short push would leave the ship spinning for good, which FX_R02.01's direct steering does not allow for. With the stabiliser acting while the thrusters push, a weak offset would never turn the ship at all.

**Fuel.** The thrusters burn fuel by their force's share of the engine's, as the engine burns by its throttle. On an empty tank they push no more, as the engine does not.

**A landed ship.** Its side thrusters do nothing, and it keeps no turn from them. It lifts off by its engine, as before.

**What is reported.** `ShipState.turnRate` is the whole turn, the pilot's and the thrusters'. `ShipState` gets the component `side`: the thrusters' push in the latest step as a share of the engine's full force, positive to the left. The constructors of eight and nine values stay, with `side` 0.

**The state sum.** `side` and `sideSpin` enter a ship's part of the sum only for a class with side thrusters, so every sum of before W9b holds. The flight lab's ship has no class, and its figures do not move.

**The scout.** It is the only shipped class with side thrusters: force 650, offset 1 e ahead of the centre, settle 0.5 s. That gives it about 90 e/s² sideways, against about 300 e/s² from its engine, and a turn of about 8 rad/s² while they push. The values are the builder's, chosen so that the turn is felt but does not take over. No one has flown them. The bots do not use the thrusters.

**The controls.** `Action` gets `SIDE_LEFT` and `SIDE_RIGHT`, named "Side thrust left/right" and "Sidomotor vänster/höger". The shipped keys are O and P for player 1 and Z and C for player 2. The gamepad takes the d-pad's left and right, which `PadControl` gets as `DPAD_LEFT` and `DPAD_RIGHT`. The keys are the builder's choice. A player's settings file from before W9b gets them through `SettingsEditor.withMissingKeys`, as the bomb's key came, when no player already uses them. The settings format does not change: it maps action names to keys.

**The picture.** The thrusters blow exhaust out of the ship's side away from their push, at the ship's radius, square to its nose, in the engine's colours. The amount is in proportion to their force, as the engine's exhaust is to its throttle (`Particles.emitSideExhaust`). No engine light or sound is added for them.

**Frozen interfaces.** `PlayerInput`, `ShipState` and `Action` are frozen. New constants and the new component are counted as additions in the sense of `0034`: nothing that was there changes meaning, and the old constructors stay. `ShipDef` gets a component, and its constructor of format 5 stays, as format 5's did when format 5 came.

## Tests

- `SideThrustersTest` (`sim`, FX_R03.14):
  - the push and the turn in one step, against the force, the mass, the offset and the radius;
  - an offset behind the centre turns the other way, one through it not at all, the right side mirrors the left, and both sides together do nothing;
  - the stabiliser stops the turn at the full turn rate over the settling time, and then the ship turns no more;
  - the turn is never faster than the class's full turn rate;
  - a class without side thrusters takes no notice of the buttons (also FX_R02.01);
  - the thrusters burn fuel by their share of the engine, and push no more on an empty tank;
  - `ShipState.side` reports the push.
- `SideThrustersFormatTest` (`format`): the shipped scout's thrusters; a version 5 class has none, and one that names them is refused; each wrong value is refused and named.
- `InputMapperTest.theSideThrustersHaveAKeyOfTheirOwnForEachSideAndEachPlayer` and the gamepad's every action (`client-core`).
- `ParticlesTest.sideThrustersBlowOutOfTheSideAwayFromTheirPushInProportionToTheirForce` (`client-core`).

## Not checked

- How the thrusters feel to fly, whether the turn is too much or too little, and whether the exhaust reads as a push. That is the W9b human check.
- The gamepad's d-pad on a real gamepad.
- Whether O, P, Z and C suit the players' keyboards.

## Requirements

FX_R03.14 is shown by `SideThrustersTest` and `SideThrustersFormatTest`.
