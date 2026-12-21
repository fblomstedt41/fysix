# W3 gate report: duel and first bot

Closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Date: 2026-11-30. The reviews were made at commit `974ce11`. What they found was fixed in `58efdfd`, and the suites below were run on that commit. Written by the builder, in English at the customer's request.

**The gate is not passed.** It passes when the customer has signed the human check at the end of this report. No reviewer found a blocker.

**Changed after the gate review.** The audit of every requirement on 2026-12-01 (`docs/krav/audit-2026-12-01.md`) moved 18 W3 requirements back from `klar` to `pågår`. The catch-up the same day gave each a test and set them back to `klar`. The requirements auditor's review of the catch-up (`krav-catch-up.md`) then found 12 of the 18 still only partly shown. Each got another test that fails on the auditor's fault. Its second review (`krav-catch-up-2.md`) found faults that passed in 8 of them (FX_R02.14, FX_R03.01, FX_R06.09, FX_R08.11, FX_R13.01, FX_R15.03, FX_R15.09, FX_R16.05); each now has a test that fails on them, and all 18 are `klar` again. Those last tests have not been reviewed again.

## The suites at `58efdfd`

| Suite | Result |
|---|---|
| `./gradlew check --rerun-tasks` | Green. 396 unit tests: `sim` 157, `client-core` 113, `format` 30, `session` 27, `archtest` 20, `kravtool` 13, `lab` 12, `ai` 12, `client-gdx` 9, `testkit` 3. Also 30 render tests. 0 failures. |
| `./gradlew labb` | 29 of 29 requirements and 5 of 5 targets met. State sum after 120 s: `0xddcbadfd2ac719dc`, the same as at every W3 review. |
| `./gradlew soak` | 1,000 bot matches: 616 decided, 384 drawn, 1 out of time, 0 problems. Run with the bot fix; `sim` and `ai` have not changed since. At `974ce11` it was 609, 391 and 34. |
| `./gradlew :desktop:smoke` | A 60 s duel between two bots in the real window: 7,609 frames, 74 sounds started by libGDX, 0 warnings or errors, 0 gamepads seen. |

At `974ce11`, before the fixes, `check --rerun-tasks` was also green: 389 unit tests and 30 render tests.

## The requirements matrix

W3 has 59 requirements: 38 are `klar` and 21 `pågår` (19 Must, 2 Should), as at the gate review. The two Should requirements are FX_R06.08 and FX_R16.15. Every `pågår` requirement is in the table in `omfang.md` with what remains and the wave it waits for.

**Moved back by the audit of 2026-12-01.** For each, a fault could be planted in what the requirement asks for without any test failing. The catch-up gave each a test that fails on that fault:
- FX_R02.07, FX_R02.14, FX_R03.01;
- FX_R06.02, FX_R06.04.10, FX_R06.09;
- FX_R08.11, FX_R08.12, FX_R08.16 (Should);
- FX_R09.04, FX_R09.10, FX_R13.01;
- FX_R15.01, FX_R15.03, FX_R15.08, FX_R15.09, FX_R15.10 (Should);
- FX_R16.05.

The requirements auditor's review (`krav-catch-up.md`) found other faults that passed in 12 of them: FX_R02.14, FX_R03.01, FX_R06.04.10, FX_R06.09, FX_R08.11, FX_R08.16, FX_R13.01, FX_R15.01, FX_R15.03, FX_R15.08, FX_R15.09, FX_R16.05. Each now has a test that fails on them. FX_R08.16 is built for the shared camera too, as the builder reads it (`0038`). Say if you meant a player's own camera only.

**The 19 Must requirements that were not `klar` at the gate review:**

- **Waiting for something in W3:**
  - FX_R01.04: the human check T1.
  - FX_R02.04: the human check T2.
  - FX_R02.06: the human checks T1 and T2.
  - FX_R15.12: the font's licence, which the builder has not checked against libGDX's source.
  - FX_R18.02: a test, or a signed human check. The architecture guard judges by reading that everything goes through libGDX, and proposes an `archtest` rule (its N10).
- **Waiting for a later wave:**
  - W4: FX_R03.03, FX_R04.20.
  - W4 and W7: FX_R03.02.
  - W4 to W8: FX_R15.02.
  - W5: FX_R03.08.
  - W5 and W7: FX_R02.10.
  - W5 and W9: FX_R16.06.
  - W7: FX_R13.02.
  - W8: FX_R07.14, FX_R16.04.
  - W9: FX_R02.05, FX_R02.13, FX_R15.07, FX_R15.11.

The gate's rule says every Must requirement in the wave should be `klar`. These 19 are not. The 14 that wait for later waves are what `omfang.md` lays out as bigger than the wave, and they need the customer's acceptance as open points.

## The reviewers

| Reviewer | Verdict at `974ce11` | After `58efdfd` | Report |
|---|---|---|---|
| Architecture guard (`arkitekturvakt`) | 0 blockers. Two earlier flaws were partly open, both text: B2 (b) and B5. 7 notes. | B2 (b) decided in `0036`: `RenderStage` stays a draft until W9. The stale lines of B5 are fixed in `granssnitt.md` and `moduler.md`. Not reviewed again. | `arkitektur.md` |
| Requirements auditor (`kravrevisor`) | 0 blockers, 7 flaws. Seven planted faults passed the whole suite, so five `klar` requirements were only partly shown. | Six of the seven faults are now caught by a new test. I checked each by planting the auditor's own fault. The seventh, P2b, is the auditor's note N11 for W8. The count in `omfang.md` is fixed. The texts in B12 rest on those tests now. Not reviewed again. | `krav.md` |
| Image reviewer (`bildgranskare`) | Passes. All twelve references match byte for byte. 0 flaws, 4 notes. | No client change since affects an image. | `bilder.md` |
| Flight-lab judge (`flyglabb-domare`) | Passes. H1 and B1–B6 are fixed, each with a test that fails without its fix. | Notes before the playtest: N7 is corrected in `0036`, N24 and N25 in `0035` and `omfang.md`, and N16 is fixed in the client. W2 N5 is in the protocol. | `flyglabb.md` |
| Telemetry analyst (`telemetrianalytiker`) | 0 blockers, 1 flaw (B4): the bot backed away without firing, and 34 soak matches ran out of time. B1 and B3 are fixed, B2 mostly. | B4 fixed: the bot backs away only from a landed target. The soak at the same seeds has 1 match out of time. Not reviewed again. | `telemetri.md` |
| Playtest leader (`spelprovsledare`) | The protocol is rewritten in English: about 35 minutes. One flaw, F1: a pile of ships took every sound voice. | F1 is fixed: quiet bumps and repeated landings are not heard. The protocol is updated for the fixes. | `spelprov-protokoll.md` |

**Not reviewed again.** The fixes in `58efdfd` have tests, and I verified each by planting its fault. None of the reviewers has seen them. A second round with the architecture guard, the requirements auditor and the telemetry analyst would confirm them; I have not run it.

## Open points

These need the customer's acceptance, or wait for a later wave.

1. **The 19 Must requirements above.** Five of them wait for something in W3.
2. **The customer's decisions** (the protocol's decisions A–L, and `omfang.md`, "Preciseringar"):
   - the shot speed cap of 2,100 e/s, above the ships' cap: in Classic, a head-on shot near the cap can kill a fighter in one hit (physics N14);
   - the values that differ from chapter 21. These are wall damage, shield, cannon, gravity, level width, the camera's zoom times and the fighter's mass, and their reasons are not written down;
   - the menu keys that cannot be changed;
   - text menus instead of scene2d.
3. **The game's text is Swedish only.** You have asked for English. The choice of language is planned for a later wave (FX_R16.06, FX_R16.09); the protocol translates what is on screen. If the game must be English sooner, that is your call (playtest F4).
4. **Open notes, none of them blocking:**
   - **Physics:**
     - N18: a ram against a ship at a wall is missed when the rammer bounces off the wall in the same step.
     - N21: the time to push ships apart grows with the number of wall edges. It matters before W4's step-time requirement or the level editor.
   - **Architecture:**
     - N10: no test for FX_R18.02.
     - N11: the duel's reference sum does not notice collision changes, and no test catches dropping the rule that ships meeting mid-step bounce from where they touched.
     - N12: the pre-commit hook does not guard frozen types outside `api`.
     - N13: decision notes have been edited after the fact.
     - N14: the rule for unknown settings is in no decision.
     - N15: the state sum leaves out ship class, weapon, team and ability.
     - N16: some constants and smoke-test methods live in code.
   - **Requirements:**
     - N11: crash damage is tested only between equal masses (W8).
     - N12: the smoke test fails only on a severe log line.
     - N15: no test fires a 2,100 e/s shot at a thin wall.
   - **Images:**
     - N9: the silent sound port logs false errors in tests and probes.
     - N10: no image shows the fixes since `dc3eca1`.
     - N11: three older visual notes in the shared view.
     - N12: the images will need new references when the game gets English.
   - **Telemetry:**
     - N11: two ships may stay touching for a long time, which the standoff used to hide. The soak does not measure it.
     - N12: per-match data the soak still lacks.
     - The four-player Grottan draws, and slot 1's advantage with three players. Both are older findings.
   - **New from the gate fixes (`0036`):** a ship at the bottom of a pile flips between landed and not landed in the simulation. Only the sound is held back. That is for the physics judge.

## What only a human can judge

You can't hear the sound or judge the feel from the tests or the reviews, and no one has yet seen the game in motion or tried a gamepad.

The protocol is `docs/waves/W3/spelprov-protokoll.md`: about 35 minutes, a little under 40 with a gamepad. Start with `./gradlew run`. In short:

1. **Start and controls** (2 min). The main menu, the setup and the keys for two players.
2. **Keyboard and text size** (3 min).
   - T1: which keys two players can hold at once. This is the plan's technical check, and it closes FX_R01.04.
   - T3: the text at 150 %, which closes FX_R16.15.
3. **Ten matches** (about 16 min): the Twins, the Cave and the Moon Ring under Modern, then two under Classic. Listen to every sound, and notice draws, crashes, how walls kill, and the bot.
4. **Pushing and piles** (5 min), T4. Do pushed ships move as expected? Does a pile of two or three stay put without shaking, and is it quiet until a real bump?
5. **Close to the bot** (3 min), T5. Does the bot finish a ship that has landed in the Cave? Does it fight when you sit on its tail?
6. **Gamepad** (3 min, if you have one), T2. This is the plan's second technical check, and it covers FX_R02.04 and FX_R02.06.
7. **Questions.** The deciding one is question 1: after ten matches, did you want to play an eleventh?

Answer in the chat or in `docs/waves/W3/spelprov-anteckningar.md`. Each answer is recorded as you give it (`docs/adr/0009`), and anything unanswered stays unconfirmed.

**The customer's signature**

The human check above is done, and the W3 gate is passed: ______________________ Date: __________

When this is signed, the tag `wave-3` is set, and the playtest leader turns your notes into results.
