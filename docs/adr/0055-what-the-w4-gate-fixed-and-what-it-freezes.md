# 0055 What the W4 gate fixed, and what it freezes

**Status:** in force. 2026-12-01. Wave W4, after the gate's reviews (`docs/waves/W4/`). Changes shipped data (`bomb.json`, `tuning.json`) and the simulation; no `api` signature changes. Written in English at the customer's request.

## Context

The six reviews of W4 found no blocker but several flaws. Four were in the physics:

- the shot walk at a full level B (architecture review, F1);
- a bomb that throws its own thrower (flight-lab review, B1);
- waves that turn a ship's own shots back on it (flight-lab review, B2);
- a jet that misses what does not have its centre in the cone (flight-lab review, B3).

The architecture review also asked for decisions on what freezes at this gate (F2), on the sound numbers that `0038` promised to move (F4), and on the comparison of state sums between platforms that `0034` placed in W4 (F5).

## Decisions

- **Shots added during the walk of the shots wait until it is over.** A shot that destroys a ship at a full level B then ends where it hit, and all of the wreck's shrapnel flies (FX_R05.16).
- **The bomb is a close weapon.** Its push is 2,500 and its reach 250 e (were 6,000 and 1,200), and its damage is 0.012 per unit of push (was 0.005), so the most it does at the centre stays 30. A bomb that goes off on its fuse, some 300 e out, leaves its thrower alone; one that goes off on a ship close in front still throws the thrower back.
- **A wave and a jet push a shot as if it weighed at least 50** (was 5; `wave.leastMass`). A large wave gives a shot at most 160 e/s, against a muzzle speed of 600, so it nudges shots aside and does not turn them back.
- **The jet pushes what reaches into its cone:** an object counts when the angle to its centre is within the half angle plus the angle the object fills. Its share of the force falls off by its nearest point, so a large rock touching the jet is pushed, and a ship 4 e off the axis is too.
- **Frozen at this gate**, once the customer signs it:
  - tuning format 4, with its 64 names as at `ae2b62c` (the 48 of format 3, the 17 that `TuningV3ToV4` adds, less `blast.frontSpeed`), plus the 13 client values of `0048`;
  - level format 4; weapon format 2; settings format 2; recording format 2;
  - `SimEvent` and `WorldView` as they are at this gate.
  Later waves change them only by a new version with a migration, or by additions that `0034` counts as additions.
- **The sound's numbers stay in `AudioDirector` for now.** These are the quietest contact heard, the warning levels for hull and fuel, and how soon a landing is heard again. Moving them to the tuning file adds four values to the lab's panel and changes its reference image a third time in the wave. They move with the sound's next change (W9). This breaks the promise of `0038`; the customer may want it kept.
- **State sums are not compared between platforms in W4.** Only one platform (macOS on Apple M1) is at hand. The comparison moves to W10, where a second machine is needed anyway. This changes `0034`.

## Consequences

- **Both reference sums are recorded anew:** the simulation's (`0x5d4122d24dc3bbaa`), whose sum covers the tuning values, and the duel's (`0xb0789de347d9fc98`).
- **New tests:** a full level B with a kill; the bomb's thrower left alone; a ship that shoots a heavy asteroid apart and is not hit by its own shots; a large rock and an off-axis stone pushed by the jet.
- **Not done here, and listed in the gate report as open:**
  - lab scenes for W4's physics (flight-lab review, B4);
  - the bot that stops fighting when it touches another ship (telemetry, B1, also in W3);
  - who a destroyed ship's wave is booked on (telemetry, N4);
  - wave damage ignoring the self-hit and friendly-fire rules (flight-lab review, N4).

## Addendum, 2026-12-01: the client's fixes

- **`InputMapper.keyFor`** (`clientcore.api`) gives a gamepad player "handkontroll N" only for what a gamepad drives: turning, gas, fire, the ability and full zoom. For the turn against travel, the second weapon and zooming in or out it gives "–", since a gamepad has no input for them (FX_R02.07). The signature is unchanged.
- **Keys missing from the settings:** a keyboard player whose settings lack a key for an action gets the shipped key, when no player uses it already. A settings file from before the bomb thus gets the bomb's key (FX_R02.05).
- **The edge arrow** is half as wide as it is long, and the radar fades to a quarter while a ship is under it (FX_R08.14). `game-split.png` changes and goes to the image reviewer again.
