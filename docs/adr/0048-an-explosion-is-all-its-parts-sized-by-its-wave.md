# 0048 An explosion is all its parts, sized by its wave

**Status:** in force. 2026-12-01. Wave W4. Adds client values to the tuning format, which is still version 4 while W4 is built (`0040`). No `api` package changes. Written in English at the customer's request.

## Context

FX_R14.13 asks that an explosion consists of a flash, shrapnel, sparks, smoke, a shockwave, a sound and a screen shake, all scaled by the mass of what was destroyed. FX_R08.15 asks that the screen shake is put on the camera as an offset that dies away in time, scaled by a setting from 0 to 100 %. Since `0041` and `0043`, the simulation sets off one wave per explosion, small, medium or large by the mass (FX_R14.05), and throws out shrapnel in proportion to the mass (`0041`). The client drew 80 sparks and played one sound for a destroyed ship, whatever its size, and nothing for an asteroid or a bomb.

## Decisions

- **The client shows an explosion from the simulation's `Exploded` event**, not from `Destroyed`. So a destroyed ship, an exploding asteroid and a bomb's blast all look and sound like explosions.
- **One size for the client's parts:** the square root of the wave's push over a reference push (`explosion.referenceImpulse`, 600, the push of the small wave a fighter sets off). A wave sixteen times as strong is four times as large. The push follows the mass in the three sizes of FX_R14.05, so the client's parts follow the mass in the same three steps. The shrapnel follows the mass itself, one piece per unit of mass between 4 and 64.
- **The parts, each multiplied by the size:**
  - a flash: a filled disc that fades over `explosion.flashLife`, with radius `explosion.flashRadius` times the size, and brightness from the flashes setting. It is drawn under the shots and ships (FX_R14.17);
  - sparks: `explosion.sparks` times the size, at up to `explosion.sparkSpeed` times the size, which turn from yellow over red to grey as exhaust does;
  - smoke: `explosion.smoke` puffs times the size, at up to `explosion.smokeSpeed` times the size, grey and fainter, living up to `explosion.smokeLife`. The particles setting scales both the sparks and the smoke;
  - the sound: the explosion sound, at full volume up to three times as far as a sound of the reference size (one camera view, falling to nothing at three), times the size. Its pitch is the reciprocal of the square root of the size, so a larger explosion is deeper. The pitch stays between 0.5 and 2, the range the sound system plays;
  - the shake: each camera that sees the explosion is thrown about by `shake.amplitude` times the size, times how near the explosion is (full within its view, nothing beyond three times as far, as for sound), times the shake setting. A new explosion takes the larger of what is left and what it brings, so that shakes do not pile up. The shake falls by a factor e every `shake.seconds`, and stops below a ten-thousandth of the view. The camera is moved in a new direction each frame. The heads-up display does not shake.
- **The new values are client values in the tuning file:** `explosion.referenceImpulse`, `explosion.sparks`, `explosion.sparkSpeed`, `explosion.sparkLife`, `explosion.smoke`, `explosion.smokeSpeed`, `explosion.smokeLife`, `explosion.flashRadius`, `explosion.flashLife`, `shake.amplitude` and `shake.seconds`. The migration from tuning version 3 adds them with the shipped values. The simulation never reads them.

## Consequences

- **The flight lab's panel has 75 values** (64 before). Its reference image `lab-screen.png` says "(51 till nedanför)" and must be reviewed again; it will be put to the image reviewer together with the other images that W4 changes.
- **Sizes within a step are the same:** two ships of different mass within the small step explode with the same flash, sparks, smoke, sound and shake; only their shrapnel differs. This is the builder's reading of "scaled by mass", with the steps of FX_R14.05. A size that follows the mass itself would need the mass in the `Exploded` event.
- **What a test cannot tell:** whether the flash, the smoke and the shake look right, and whether the deeper sound sounds right. That is for the playtest.

## Addendum, 2026-12-01: contact sparks and shield marks (FX_R14.14)

- **A ship's contact** with a wall, a body or a loose object (a `Collided` event with the ship as mover) throws out sparks: `contact.sparksPerSpeed` (0.1) per e/s of impact speed, at up to the impact speed, scaled by the particles setting.
- **A hit on the shield** (a `Damaged` event with a shield loss) draws an arc of 80° round the ship, 1.7 times its radius out and never closer than 9 reference pixels, centred on the side the hit came from. It fades over `shield.markLife` (0.35 s); a later hit replaces it. A hit on the hull alone leaves no mark.
- The two values join the client's values in tuning version 4. The flight lab's panel has 77 values.
