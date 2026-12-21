# W4 Everything affects everything: gate report

Closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Date: 2026-12-01. Commit: `6a21e9f` for `check`; the other suites ran on the same code (the main code has not changed since `5af7162`). Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is not passed.** The wave is built and reviewed. It waits for the customer's playtest and signature at the end of this report. No person has seen, heard or played W4. The customer has asked that W4 to W9 be built before the human checks (`docs/adr/0037`); W2's and W3's gates are not signed either.

## Suites

Run after the fixes that followed the reviews.

| Suite | Result |
|---|---|
| `./gradlew quick` | Green at every commit (the commit hook runs it). |
| `./gradlew check` | Green at `6a21e9f`: 552 tests, none skipped or failed, the 40 of `client-gdx` with the 30 render tests among them. |
| `./gradlew labb` | 29 of 29 requirements, 5 of 5 guide values within tolerance (`build/labb/rapport.md`). |
| `./gradlew soak` | 1,000 bot matches, 10,368,265 steps (24 hours of game time): 681 decided, 319 drawn, none out of time; no problem (no NaN, no ship in a wall, no failed respawn). |
| `./gradlew perf` | A step with 200 objects in level A and 2,048 in level B: 1.131 ms on average (at most 4 ms). A frame of 20,000 particles: well under 4 ms. Memory: no bytes allocated per object and step. |
| `./gradlew :desktop:smoke` | A duel between two bots in the real window for 60 s: 39,178 frames in 67.8 s (578 a second, with few objects; not the full load of FX_R05.01), 74 sounds started, no gamepad seen, no warning or error logged. |

## The requirements of the wave

30 requirements: **14 done, 16 in progress.** The matrix is `docs/krav/matris.md`, section W4; the scope, with what remains of each requirement larger than the wave, is `omfang.md`.

The requirements review (`krav.md`) found 18 requirements marked done only partly shown, among them five of earlier waves. All 18 went back to in progress (`12b49ce`). New tests then closed eight of them:

- `159cfda`: FX_R05.04, FX_R05.05 and FX_R14.05;
- `077a4f6`: FX_R14.14 and FX_R18.23;
- the test of a full level B that loses no shot for performance: FX_R05.14;
- `5af7162`: FX_R02.07, after its defect was fixed.

These W4 requirements are in progress, and why:

| Requirement | What is missing |
|---|---|
| FX_R01.03 | Whether particles (level C) are part of "everything that moves"; the customer's answer (question 2) |
| FX_R05.01, .01.01–.03 | 60 frames a second in the real window with all three levels full: a human check |
| FX_R05.02 | Waves on level C, drag of zones (zones come in W5) |
| FX_R05.03 | Missiles and scrap (W8) |
| FX_R05.08, FX_R14.02 | The customer's answer on the least mass of shots in a wave (question 1), and whether level C feels waves (question 2) |
| FX_R05.13 | Whether asteroids work as a weapon or a tool: a human check; no shipped level has asteroids yet |
| FX_R08.14 | Goals on the radar and an arrow to the nearest goal (W5, W7) |
| FX_R14.03, FX_R14.04 | That eight rings each bend the picture is not shown by an image (images B3, review SH1); the window's line that hands the rings to the image chain is untested (review C8) |
| FX_R14.13 | Explosions sized in three steps of mass, not by the mass itself: the customer's answer (question 4) |
| FX_R14.16 | "Fully playable with every effect at 0": a human check (protocol part 4); each setting varied alone, crossed with another (review C1, C2, C10) |
| FX_R19.02 | Whether the step-time load includes eight live waves (question 3); the test has none |

Earlier waves: FX_R04.01 (the duel drawn ahead when moving along y; review R02–R04), FX_R08.10 (the ring's arrow at heading 90°; W01b) and FX_R16.05 (quitting through the window's own path; E01b) are in progress for missing tests.

## Reviews

| Reviewer | Report | Verdict |
|---|---|---|
| `bildgranskare` | `bilder.md`, `bilder-runda-2.md` | 0 Obstacles, 3 Defects, 7 Notes. `lab-screen.png` and `game-shared.png` approved and installed (`c0bc4ac`). `game-split.png` rejected for its arrows (B1); after the fix approved in the second round and installed (`6a21e9f`); B2 answered for a ship under the radar. Open: B3 (no reference image with eight bending waves) and new notes N8–N10 (a shot under the radar is not faded; the fade looks at the ship's centre; it may flicker) |
| `spelprovsledare` | `spelprov.md` | The protocol for the playtest, about 40 minutes with a 15-minute short version; no Obstacle, 3 Defects, 8 Notes |
| `arkitekturvakt` | `arkitektur.md` | 0 Obstacles, 5 Defects, 11 Notes. F1 fixed (`a504f7f`); F2, F4 and F5 decided in `docs/adr/0055`; F3 corrected (`5ad2bf2`) |
| `flyglabb-domare` | `flyglabb.md` | 0 Obstacles, 4 Defects, 10 Notes. B1–B3 fixed (`63e2e60`); B4 (lab scenes for W4's physics) is open |
| `telemetrianalytiker` | `telemetri.md` | 0 Obstacles, 1 Defect, 9 Notes. Explosions do not chain; nothing in W4 locks a match. B1 (two bots touching stop fighting, also in W3) is open |
| `kravrevisor` | `krav.md` | 0 Obstacles, 18 Defects. 18 requirements back to in progress; 8 closed again with new tests; the gamepad menu fixed; documents corrected |

## Fixed after the reviews

- **A shot that destroys a ship at a full level B ends there**, and all the wreck's shrapnel flies (`a504f7f`).
- **The bomb is a close weapon** (push 2,500, reach 250): it no longer throws its own thrower. Waves and jets push a shot as if it weighed at least 50 (was 5), so a ship's own shots are no longer turned back on it. The jet pushes whatever part of an object reaches into it (`63e2e60`, `docs/adr/0055`).
- **Narrow edge arrows; a radar that fades while a ship is under it; a gamepad player's menu that shows only what a gamepad drives; a settings file from before the bomb gets the bomb's key** (`5af7162`).
- **Tests along other axes than x** for recoil, a hit, the jet, loose collisions, asteroid sizes, the shield mark and the recording's files (`159cfda`, `077a4f6`).
- **Documents** that had fallen behind (`5ad2bf2`, and the README).

## Open points

1. **Lab scenes for W4's physics** (flight lab B4): shot momentum, waves by size, the bomb's thrower, the jet, loose collisions, determinism with weapons, asteroids. The unit tests cover these; the lab does not yet show them.
2. **The bot stops fighting when it touches another ship** (telemetry B1; also W3). It decides the playtest's verdict on the bot.
3. **Tests still due** from the requirements review: the step time with eight waves, an image with eight bending rings, the window's two untested lines (C8, E01b). *Added during W5, 2026-12-01:* R02–R04, W01b and C1/C2/C10 now each fail a test (`test(client): the duel drawn ahead along y and each effect on its own`); FX_R04.01 and FX_R08.10 are done again. FX_R14.16 still waits for the human check with every effect at 0 %.
4. **No shipped level has asteroids.** The playtest cannot try them; W5's levels will.
5. **Notes kept for later waves:** wave damage ignores the self-hit and friendly-fire rules (flight lab N4); an event's index for a loose object may point at another after the step (architecture N1); `GameView` is large (N9).

## Questions for the customer

Answers are written into this report with the question and the answer word for word (`docs/adr/0009`).

1. **Shots in a wave or a jet are pushed as if they weighed at least 50.** It was 5 until the gate; at 5, a ship's own shots came back and destroyed it. Is 50 right?
2. **Is level C (exhaust, sparks, smoke) part of "everything that moves" in FX_R01.03 and FX_R05.08?** Today particles feel gravity but not waves.
3. **Should the step-time test (FX_R19.02) include eight live waves, as FX_R19.01's load does?** A probe measured about 1.1 ms with eight. *Added during W5, 2026-12-01:* `./gradlew perf` now reports the same load with eight live waves beside the requirement: 1.15 ms against 1.19 ms without them.
4. **Explosions are sized in the three steps of FX_R14.05 (small, medium, large by mass); only the shrapnel follows the mass itself.** Is that enough for "scaled by the mass" in FX_R14.13?
5. **Is the bomb's wave "large"?** Its push (2,500) lies between a medium and a large wave.
6. **A destroyed ship's wave is booked on its destroyer.** A destroyer killed by that wave is counted as its own crash (telemetry N4). Which booking do you want?
7. **Two promises moved** (`docs/adr/0055`): the sound's numbers go to the tuning file in W9, not W4; the comparison of state sums between platforms moves to W10. Is that acceptable?

The builder's choices listed for you earlier still stand: the explosion's pitch falling to 95 Hz, the shared camera's pace while firing, the fighter carrying the bomb, asteroid shrapnel belonging to no one, and the energy note on K01 (`docs/waves/W3/krav-catch-up-2.md`).

## What only a person can judge

Sound, feel and fun; whether the battle reads under explosions; whether the game is as playable with every effect at 0 %; whether the radar reads at a glance; gamepads; the frame rate in the real window; Windows and Linux. The protocol for all of it is `spelprov.md`.

## The human check

What to try: `spelprov.md`, parts 1–6 (part 7, asteroids, cannot be tried in this build). The two questions of the plan decide the check: can the battle be read under explosions, and is the game as playable with every effect at 0 %?

Customer's signature, date and answers:

- Signed: ______________________ Date: __________
