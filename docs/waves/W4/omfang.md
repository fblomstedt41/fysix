# W4 Everything affects everything: scope

Goal (`docs/genomforandeplan.md`, W4): the game's signature. Shots, shrapnel, the engine's jet and shockwaves move things, and explosions show across the whole picture. Written in English at the customer's request.

## What was built

| Part | Module | Commit | Decision |
|---|---|---|---|
| A hit passes the shot's momentum on; the gun recoils | `sim` | b86962c | `docs/adr/0039` |
| The shockwave as a simulation event: it travels, pushes once by mass, hurts near its centre | `sim` | 22a2faf | `0040` |
| A destroyed ship explodes with a wave sized by its mass, and shrapnel | `sim` | de734d0 | `0041` |
| The engine's jet: a cone behind a thrusting ship that pushes what lies in it | `sim` | 79b00fa | `0042` |
| Asteroids with a hull and an outline, worn down by shots and waves, exploding | `sim`, `format` | 1524f6c | `0043` |
| The bomb, the fighter's second weapon on its own key | `sim`, `format`, `client-core` | 3cc3265 | `0044` |
| Caps of 200 objects in level A and 2,048 in level B; `./gradlew perf` | `sim`, build | 8456867 | `0045` |
| The picture bends around the simulation's own waves, up to eight | `client-core` | 86d3a20 | `0046` |
| Settings v2: distortion, shake, flashes and particles each on its own | `format`, `client-core` | 2d6605d | `0047` |
| Explosions with flash, sparks, smoke, sound and screen shake, sized by the wave | `client-core` | 6a7c833 | `0048` |
| The radar and the arrows at the edge toward the nearest enemy | `client-core`, `client-gdx`, `desktop` | 6523432 | `0049` |
| Ships and shots drawn after every effect | `client-core` | 79c0e27 | – |
| Duels recorded to files; the program version from git | `session`, `client-core`, `desktop` | 9a915c5 | `0050` |
| The lab's draw time tested; the controls menu shows the keys through the input mapper | `desktop`, `client-core` | 9aa007b, df3d690 | – |
| A frame of 20,000 particles measured | `client-core` | 366019a | `0045` (addendum) |
| Loose objects collide with ships and with each other | `sim` | 40eda63 | `0051` |
| Contact sparks by impact speed; marks of shield hits | `client-core` | b7e5f3a | `0048` (addendum) |
| The memory a step allocates per object measured | `sim` | 81e39d2 | `0045` (addendum) |
| The technical trial: two simulations that only exchange controls | `session` (test) | ae2b62c, see `natverksprov.md` | – |
| After the gate's reviews: a kill at full level B; the bomb as a close weapon; shots in a wave weigh at least 50; the jet reaches what reaches into it | `sim`, `assets` | a504f7f, 63e2e60 | `0055` |
| After the gate's reviews: narrow edge arrows, a radar that fades over a ship, gamepad rows, missing keys filled in | `client-core` | 5af7162 | `0055` (addendum) |

Before W4 the audit catch-up ran (`docs/krav/audit-2026-12-01.md`, `docs/adr/0038`); its commits are in the W3 folder's reviews.

## The requirements of the wave

30 requirements. The current status and tests are in `docs/krav/matris.md`, section W4. W4 also worked on four requirements of earlier waves that the audit found short: FX_R18.09 and FX_R18.23 (recording and version), FX_R18.16 (draw time) and FX_R02.07 (the keys in force). The requirements review at the gate (`krav.md`) found 18 requirements marked done only partly shown, among them FX_R18.23; they went back to in progress (12b49ce), and the gate report lists what each still lacks.

**Larger than the wave.** The part that belongs to W4 is built; the rest comes in the wave given.

| Requirement | Built in W4 | What remains | Comes |
|---|---|---|---|
| FX_R05.01, FX_R05.01.01–.03 | Caps for levels A, B and C; the simulation's step and the client's particle frame measured | 60 frames a second in the real window with all three full | Human check |
| FX_R05.02 | Gravity acts on all three levels; waves on levels A and B | Waves on level C (particles feel no wave); drag of zones | W5, W9 |
| FX_R05.03 | Shots and shrapnel pass their momentum on | Missiles and scrap | W8 |
| FX_R05.13 | Loose objects moved by shots, jets, waves and impacts; they hurt what they hit | Whether they work as a weapon or a tool | Human check |
| FX_R08.14 | Radar with bodies, walls, loose objects, ships; arrow to the nearest enemy | Goals on the radar and an arrow to the nearest goal | W5, W7 |

## What a test cannot tell

Sound, feel and fun; whether the battle can be read under explosions; whether the game is as playable with every effect at 0 % (FX_R14.16 is in progress until a person has said so); whether the radar is readable at a glance; gamepads; the frame rate in the real window. These are in the playtest protocol, `spelprov.md`.
