# 0044 The bomb

**Status:** in force. 2026-12-01. Wave W4. Changes the weapon format to version 2 and adds an action to `client-core.api`. Written in English at the customer's request.

## Context

A bomb should explode with a large shockwave that pushes more than it hurts (FX_R06.04.07). Until now a weapon's shot only hit, and a ship could fire one weapon.

## Decisions

- **The weapon format is version 2.** A weapon gains `blastImpulse`, `blastReach` and `blastDamagePerImpulse`.
  - A weapon with a blast sets off a shockwave (`0040`) where its shot ends: on a hit, or when its life, the fuse, runs out.
  - Its wave hurts near the centre by its own damage per impulse, so a bomb can push more than it hurts.
  - A version 1 file gets no blast (`WeaponV1ToV2`), and the version 1 cannon stays as the example.
- **The bomb** (`data/weapons/bomb.json`):
  - lobbed at 150 e/s, with a fuse of 2 s;
  - mass 0.5, costs 30 energy, at most 2 in the air;
  - blast impulse 6,000 and reach 1,200;
  - damage 0.005 per unit of impulse, a quarter of a ship's explosion: at most 30 near the centre, while a fighter there is thrown at some 540 e/s.
  These are the builder's first values, for the flight-lab judge and the customer.
- **A ship class's second weapon fires with the secondary button,** with its own cooldown.
- **The fighter carries the bomb as its second weapon.** It is the only class until W8, so this is how the bomb can be tried. This is the builder's choice, listed for the customer.
- **The client has a new action, `SECONDARY` ("Andra vapnet").** Its default keys are minus for player 1 and R for player 2. Settings without a key for it leave it without one. Gamepads have no button for it yet.
- **Every match gets the cannon, the bomb and the shrapnel,** and every test helper that builds a match from the shipped fighter does too.
- **The duel's reference sum** is now `0x5d2564028bee6645`, since the duel's matches now have shrapnel and the state holds the second cooldown.

## Consequences

- The bot does not use the bomb.
- A bomb thrown at a ship close by throws the thrower as well, if it is within the reach.
