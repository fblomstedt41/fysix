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

The checks refuse a force or a settling time that is not positive, an offset outside the ship's radius, and side thrusters on a mother ship. `ShipV5ToV6` gives a class of version 5 none, and refuses a version 5 file that names the field. The shipped classes stay at their versions and are migrated as they are read. Only `scout.json` is written in version 6. The ship format is raised once for the wave: a later part of W9b that changes a class adds to version 6. That holds on two conditions. First, version 6 is not frozen until W9b's gate, and nothing is shipped from `w9b` before it: W9's playtest build comes from `w9`. Second, as the codec refuses a missing field, a later part extends `ShipV5ToV6` and rewrites the version 6 files in the repository; it does not add `ShipV6ToV7`. No player writes a ship file before part G's editor.

**Two buttons.** `PlayerInput` gets `BUTTON_SIDE_LEFT` (bit 4) and `BUTTON_SIDE_RIGHT` (bit 5). Held, they push the ship to its left or to its right, square to its nose. Both together push neither way. The replay stores the buttons as one number: that field is unchanged, and bits 4 and 5 are new values in it. A recording made before W9b still parses, but its playback is refused, as `scout.json`, which every duel recording counts in its data checksum (`DuelRecording`), has changed. A class without side thrusters takes no notice of the buttons, so FX_R02.01 holds for it unchanged.

**The push.** While a side is held, the thrusters add the acceleration `force / mass` to the left or the right, in the same step and through the same speed limits as the engine's push. The mass is the ship's whole mass at that moment, laden as the engine's is.

**The turn.** The force acts `offset` ahead of the centre, so it turns the ship by the torque `force × offset`. The moment of inertia is that of a disc of the ship's radius and its whole mass, `mass × radius² / 2`. A push to the left ahead of the centre turns the ship to the left, counter-clockwise; behind it, to the right. The point of action scales with the ship's size, as its radius does, so a pickup that shrinks a ship does not make it spin faster than its shape would. The turn is held in its own value, `sideSpin`, and is added to the turn the pilot steers. The two together are never faster than the class's full turn rate: the thrusters' turn is cut to what the pilot's leaves. Once the thrusters stop, the stabiliser takes it away at the full turn rate over `settle` seconds. The pilot's own steering is unchanged: it ramps and stops as FX_R02.01 says, and the turn from the thrusters lies on top of it. Aim steering (the gamepad's) asks for the turn to the aim less the thrusters' turn, so that the nose stays on the aim while they push. Its own share may then pass the class's rate while the thrusters' share, cut to what it leaves, turns the other way and dies away only as the nose nears the aim, more slowly than `settle`; the whole turn stays within the class's rate, and the nose comes to rest on the aim without passing it. Holding the pilot's share at the class's rate instead was tried, and made the nose pass the aim.

This is the builder's reading of "vridning som bieffekt": the turn is a side effect the pilot sees and corrects, and it does not stay. Without a stabiliser a short push would leave the ship spinning for good, which FX_R02.01's direct steering does not allow for. With the stabiliser acting while the thrusters push, a weak offset would never turn the ship at all.

**Fuel.** The thrusters burn fuel by their force's share of the engine's, as the engine burns by its throttle, and during an afterburner burst as well, on top of the burst's own rate. On an empty tank they push no more, as the engine does not.

**A landed ship.** Its side thrusters do nothing and burn no fuel, and it keeps no turn from them, until the engine gives gas. It lifts off by its engine, as before.

**Touching down and being seen.** Only the engine's push stops a ship from landing, as before. A ship that touches down softly while its side thrusters push lands, and the push stops in the next step. A mission's guard sees a ship by its engine or its afterburner, not by the side thrusters' exhaust. Both are the builder's choices: the side thrusters are small, and a guard that saw them would make them a beacon.

**What is reported.** `ShipState.turnRate` is the whole turn, the pilot's and the thrusters'. `ShipState` gets the component `side`: the thrusters' push in the latest step as a share of the engine's full force, positive to the left. The constructors of eight and nine values stay, with `side` 0.

**The state sum.** `side` and `sideSpin` enter a ship's part of the sum only while either is not zero, that is while the thrusters push or their turn has not died away. So a match in which no one uses them sums as before W9b, a match with a scout included, and every recorded reference sum holds. The flight lab's ship has no class, and its figures do not move.

**The scout.** It is the only shipped class with side thrusters: force 650, offset 1 e ahead of the centre, settle 0.5 s. With hull and fuel only (mass 6.8) that gives it about 96 e/s² sideways and a turn of about 7.7 rad/s² while they push; fully laden (mass 9.5), 68 e/s² and 5.5 rad/s². A tap of 0.1 s turns the nose about 2° and gives 7 to 10 e/s sideways, by the load. Held long enough to move the ship one hull width, about half a second, the push turns it about 56°, and a full second between about 215° and 225°, unless the pilot steers against it (the reviewers' measurements). The values are the builder's, chosen so that the turn is felt but does not take over. No one has flown them. The bots do not use the thrusters.

**The controls.** `Action` gets `SIDE_LEFT` and `SIDE_RIGHT`, named "Side thrust left/right" and "Sidomotor vänster/höger". The shipped keys are O and P for player 1 and Z and C for player 2. The gamepad takes the d-pad's left and right, which `PadControl` gets as `DPAD_LEFT` and `DPAD_RIGHT`. The keys are the builder's choice. A player's settings file from before W9b gets them through `SettingsEditor.withMissingKeys`, as the bomb's key came, when no player already uses them. The settings format does not change: it maps action names to keys.

**The picture.** The thrusters blow exhaust out of the ship's side away from their push, at the ship's radius, square to its nose, in the engine's colours. The amount is in proportion to their force, as the engine's exhaust is to its throttle (`Particles.emitSideExhaust`). No engine light or sound is added for them.

**Frozen interfaces.** `PlayerInput`, `ShipState` and `Action` are frozen. The new constants of `Action` are additions in the sense of `0034`. `0034`'s rule is for `Action`; `PlayerInput`, frozen since W1, gets its two button bits by the same reasoning, decided here: no constant or method that was there changes, but its constructor now accepts bits 4 and 5, which it refused before. The component `side` of `ShipState` is a changed shape, decided here (`0098`): the old constructors of eight and nine values stay, so code built on them compiles and runs as before, but a record pattern written against the nine components would not compile. No such pattern exists in the repository. `ShipState.turnRate` keeps its name and now says in its Javadoc that it is the whole turn. `ShipDef` gets a component, a changed shape too, and its constructor of format 5 stays, as format 5's did when format 5 came. A network codec for `sim.api` records in W10 must name its fields, never rely on their positions, and must carry `side`.

**No flight-lab scene.** The plan asks for flight-lab scenes for W9b's new objects. Side thrusters are no new object: they act on a ship in the step as the engine does, and `SideThrustersTest` measures each figure against its formula. The builder adds no scene; the human check is where they are flown.

## Tests

- `SideThrustersTest` (`sim`), tagged FX_R03.14, for what its text asks, a push off the centre of mass that turns the ship as a side effect:
  - the push and the turn in one step, against the force, the mass, the offset and the radius, and `ShipState.side` reporting the push;
  - an offset behind the centre turns the other way, one through it not at all, the right side mirrors the left, and both sides together do nothing;
  - the stabiliser stops the turn at the full turn rate over the settling time, and then the ship turns no more;
  - the thrusters' turn alone is never faster than the class's full turn rate.
- `SideThrustersTest`, untagged, for the builder's choices around it:
  - with the pilot's own turn the same way, the whole turn is never faster than the class's rate: while the thrusters build their turn, while the pilot joins it, and while it dies away after they are let go;
  - a landed ship's thrusters neither move it nor burn fuel;
  - a ship that touches down while their turn is on keeps none of it from the step after, nor after lift-off;
  - they burn fuel by their share of the engine, in an afterburner burst too, and push no more on an empty tank;
  - unused, they leave the state sum as a class without them has it, step by step;
  - a class without side thrusters takes no notice of the buttons;
  - with aim steering, the nose stays on the aim while they push, and once they stop it comes to rest on the aim without passing it.
- `SideThrustersFormatTest` (`format`): the shipped scout's thrusters; a version 5 class has none, and one that names them is refused; each wrong value is refused and named.
- `InputMapperTest.theSideThrustersHaveAKeyOfTheirOwnForEachSideAndEachPlayer` and the gamepad's every action (`client-core`).
- `ParticlesTest.sideThrustersBlowOutOfTheSideAwayFromTheirPushInProportionToTheirForce` (`client-core`), untagged: it shows the picture, which FX_R03.14's text does not ask for.

## Not checked

- How the thrusters feel to fly, whether the turn is too much or too little, and whether the exhaust reads as a push. That is the W9b human check.
- The gamepad's d-pad on a real gamepad.
- Whether O, P, Z and C suit the players' keyboards.
- A shrinking pickup with side thrusters: no shipped pickup changes a ship's size, and no test does it.

## Questions for the customer, at W9b's human check

1. FX_R02.01 says the turn stops within 0.05 s once the key is released, with no rotational inertia by default. With side thrusters, the turn they gave stops over the scout's 0.5 s once they are released; the pilot's own turn still stops in 0.05 s. The builder reads "som förval" as allowing this, as the turn comes only when the side buttons are used. Is that the customer's reading?
2. Are the scout's values (force 650, offset 1 e, settle 0.5 s) right in the hand?

## Requirements

FX_R03.14 is shown by `SideThrustersTest`, `SideThrustersFormatTest` and `InputMapperTest`.

## Reviews of part A

`flyglabb-domare` (`docs/waves/W9b/flyglabb-a.md`), `arkitekturvakt` (`docs/waves/W9b/arkitektur-a.md`) and `kravrevisor` (`docs/waves/W9b/krav-a.md`) read part A as first committed. None found a hindrance. What changed after them:

- The whole turn was capped at the class's rate; before, the pilot's turn and the thrusters' could add to twice it. New test.
- A landed ship burned fuel for thrusters that did nothing; now it does not. New test.
- The thrusters burned no fuel during an afterburner burst; now they do. New test.
- Aim steering left the nose 22° off the aim while the thrusters pushed; now it aims for what the thrusters leave. New test.
- The point of action now scales with the ship's size.
- The state sum took `side` and `sideSpin` for every scout, so a match with a scout summed differently though nothing moved. Now they enter only while not zero.
- This note: the loaded figures, the replay, the frozen interfaces, the conditions for one ship version, landing and guards, the flight lab, the tags and the questions for the customer.
- `ShipState.turnRate`'s Javadoc and the `PadControl` and `ShipDef` rows of `granssnitt.md`.
- The settings test strips the new keys from the shipped file as JSON, not through reflection.
- The fuel test empties the tank with an offset of 0, switching sides, so that its last leg does not rest on the spin.
- Round 2 of `arkitekturvakt`: the wording on `PlayerInput`'s bits (N7) and how the thrusters' turn dies away under aim steering (N8), with a guard test for it. The W10 section of the plan says that its codec names the fields of `sim.api`'s records and carries `side`.
- Round 2 of `kravrevisor`: the landing test did not catch fault S9, as its ship landed with no turn; a new test touches down with the turn on, and fails under S9 (B4). The scout's figures are given as the reviewers measured them (N7). The tests of the builder's choices (fuel, landing, the afterburner, the whole turn's cap) no longer carry FX_R03.14's tag (N8).
- Round 2 of `flyglabb-domare`: the cap test now builds the thrusters' turn first, and fails when the cap holds only while they push (B3). A test shows that unused thrusters leave the state sum as it was (N7). The cut the cap makes to the thrusters' turn stays when the pilot's turn ends (N8): a 0.1 s tap of the turn key the same way leaves about 16°/s, which builds up again over about a second. That is left to the human check, with the alternative of capping only the turn applied.
