# Requirements review of wave W4

Reviewer: `kravrevisor` (an agent, not a person). Date: 2026-12-01. Commit reviewed: `ae2b62c`. Written in English at the customer's request.

**Scope.**
- The 30 requirements of W4 in `docs/krav/krav.yaml`: 22 `klar` and 8 `pågår`.
- FX_R18.09, FX_R18.23, FX_R18.16 and FX_R02.07, from earlier waves, which W4 reopened and closed. FX_R01.03 is a W4 requirement and is counted with the wave.
- The fixes after my second review of the catch-up (`docs/waves/W3/krav-catch-up-2.md`). They are in `7a0c3a8` and later commits, and cover 13 requirements.
- README "Det här fungerar", `docs/waves/W4/omfang.md`, `natverksprov.md`, and ADRs 0039–0051.

**In short.** 0 Hinder, 18 Brister: 15 on requirements (findings 1–15, covering 18 requirements) and 3 on the documents and the build (findings 17–19).
- **The 22 `klar` W4 requirements:** 9 shown, 13 partly shown, 0 not shown.
- **The 4 earlier-wave requirements W4 closed:** 2 shown, 2 partly shown.
- **The 13 requirements of the fixes:** 10 shown, 3 partly shown.

Every partly shown requirement is `klar`, so each is a flaw (*Brist*). No `klar` requirement is wholly unshown, so there is no blocker.
- **The builder's fixes mostly hold.** I re-planted 21 faults from my second review. 17 now fail a test. R02, R03 and R04 still pass: the duel is drawn ahead between steps along x only. K01 passes too; the builder says so.
- **Where W4's own tests fall short.** Most of the faults that passed have the same shape: a test looks along x only, at heading 0, at one file of several, or at all settings moved together. Two more sit in lines of the window program that no test runs.
- **Readings the customer has not given.** Three klar requirements rest on a reading that differs from the text:
  - shots pushed by a wave as if they weighed at least 5 (FX_R05.08, FX_R14.02);
  - a step timed without the eight waves of FX_R19.01's load (FX_R19.02);
  - playability with every effect at 0, which the scope document itself calls a human check (FX_R14.16).
- **One real defect.** A player on a gamepad is shown "handkontroll 1" for four actions the gamepad cannot do, among them the new bomb (finding 15).
- **The scope document says level C feels waves.** It does not: particles feel only gravity.

## How I checked

- **My own clone** of `ae2b62c` in `/private/tmp/claude-501/kravrevisor-w4/repo`. I never planted or ran Gradle in the shared working tree.
  - After every fault the clone was restored with `git checkout -- .` and `git clean -fdq`.
  - `git status --porcelain` was empty after each batch and after each probe.
- **`./gradlew quick`** in the clone: green, "kravCheck: 409 requirements, 111 done, 154 cited by tests".
- **`./gradlew perf`** in the clone: green.
  - A step: 1.579 ms.
  - A frame of 20,000 particles: 1.215 ms.
  - Memory: −0.04 bytes per object and step.
  - Other agents were running Gradle at the same time.
- **`:client-gdx:renderTest`** at `ae2b62c`, with no fault: 30 tests, **3 fail** (finding 19).
- **52 planted faults**, each run alone with `./gradlew --no-build-cache --continue`. The tasks were the test tasks of the changed module and of every module that uses it, including `:archtest:test`. Results were read from the JUnit XML, and every run executed the expected number of tests.
  - 29 are new and 23 are re-plants: 21 from my second review, plus the audit's draw-time and controls-menu faults.
  - 30 failed a test of the requirement.
  - 2 failed only `MatchDeterminismTest`. That is the duel's reference sum, which any change to a duel's physics trips. The builder sets it anew with every such change (ADRs 0039–0042 and 0044 each give a new duel sum). The audit counted a catch by the reference sum as no test of the requirement (FX_R04.02 in `docs/krav/audit-2026-12-01.md`), and I do the same.
  - 20 passed every test.
- **Three probe tests**, added in the clone and deleted after use:
  - the step time with eight waves;
  - writing a duel's recording to its file;
  - the controls menu of a gamepad player.
- **Read** every W4 requirement and every test the matrix cites for it. Also the code those tests run, the scope document, the trial report, ADRs 0039–0051 and the README.
- **No requirement text changed during W4.** `git diff 4a83660 ae2b62c -- docs/krav/krav.yaml` changes statuses only, so no test cites a changed text.
- **Rule for the verdict:**
  - *Partly shown*: a fault planted in something the text asks for passes every test, or a part of the text has no test.
  - *Not shown*: no part has a test that would fail.
  - Faults outside the text are notes.

## Verdicts

### W4, `klar`

| ID | Verdict | Faults caught | Faults that passed, or what is missing |
|---|---|---|---|
| FX_R01.03 | Partly shown | – | LC1; S2 caught only by the reference sum; level C (finding 1) |
| FX_R05.04 | Partly shown | – | S1 caught only by the reference sum (finding 2) |
| FX_R05.05 | Partly shown | – | S3 (finding 3) |
| FX_R05.08 | Partly shown | S4 | The reading for shots; level C (finding 4) |
| FX_R05.09 | Shown | E4 | – |
| FX_R05.14 | Partly shown | – | S6 (finding 5) |
| FX_R05.16 | Shown | S7 | – (N1) |
| FX_R06.04.07 | Shown | S12 | – (N2) |
| FX_R06.07 | Shown | E1, E3 | – |
| FX_R07.03.04 | Shown | – | S9 (N3) |
| FX_R08.15 | Shown | F1 | – |
| FX_R14.01 | Shown | E3 | – |
| FX_R14.02 | Partly shown | S4 | The reading for shots; level C (finding 4) |
| FX_R14.03 | Partly shown | – | C8 (finding 6) |
| FX_R14.04 | Partly shown | – | SH1 (finding 7) |
| FX_R14.05 | Partly shown | E1 | S5 (finding 8) |
| FX_R14.13 | Partly shown | F3 | S5 (finding 8; N4) |
| FX_R14.14 | Partly shown | F4 | C3 (finding 9) |
| FX_R14.16 | Partly shown | – | C1, C2, C10; playability with all at 0 (finding 10) |
| FX_R14.17 | Shown | F2 | – (N5) |
| FX_R18.17 | Shown | S8 | – (N6) |
| FX_R19.02 | Partly shown | – | No waves in the load (finding 11) |

### W4, `pågår`

Each is partly shown, as its status says. What I found matters when it is closed.

| ID | What I found |
|---|---|
| FX_R05.01, .01.01, .01.02, .01.03 | `perf` green (figures above). The 60 frames a second in the window are not shown, as `omfang.md` says. |
| FX_R05.02 | Level C feels no wave (finding 17). `JetTest.theJetPushesAShotAsIfItWeighedAtLeastTheLeastMass` is tagged with it, but jets are not in its text (N10). |
| FX_R05.03 | S2, a hit that pushes along x only, is caught only by the reference sum. "At least 2 e/s with the start values" holds: `TestWorlds.cannon()` has the shipped cannon's 600 e/s and 0.05 (read against `assets/data/weapons/cannon.json`). |
| FX_R05.13 | LC1 passes (finding 1). |
| FX_R08.14 | No test looks for loose objects on the radar, though `omfang.md` lists them (N11). |

### Earlier requirements W4 reopened and closed

| ID | Wave | Verdict | Faults caught | Faults that passed |
|---|---|---|---|---|
| FX_R18.09 | W1 | Shown | – | RF1 (N7) |
| FX_R18.23 | W1 | Partly shown | – | RC1, RC2 (finding 12) |
| FX_R18.16 | W1 | Shown | T1 (the audit's fault) | – |
| FX_R02.07 | W3 | Partly shown | K1 (the audit's fault) | A real defect for gamepads (finding 15) |

### The fixes after my second review

| ID | Wave | Verdict | Re-plants caught | Faults that passed |
|---|---|---|---|---|
| FX_R04.01 | W1 | Partly shown | R01 | R02, R03, R04 (finding 13) |
| FX_R19.05 | W1 | Shown | D03, D04, D05 | – |
| FX_R03.01 | W3 | Shown | K02 | K01 (N8) |
| FX_R06.09 | W3 | Shown | O01 | – |
| FX_R13.01 | W3 | Shown | M01, M02 | – |
| FX_R02.14 | W3 | Shown | G01, G02 | – |
| FX_R08.11 | W3 | Shown | Z11 | – |
| FX_R16.05 | W3 | Partly shown | E01 | E01b (finding 6) |
| FX_R15.03 | W3 | Shown | A01 | – |
| FX_R15.09 | W3 | Shown | L15 | – |
| FX_R08.10 | W2 | Partly shown | W01 | W01b (finding 14) |
| FX_R18.24 | W1 | Shown | P01 | – |
| FX_R18.03 | W0 | Shown | X01 | – |

## Findings

### Flaws (*Brist*)

**1. FX_R01.03: a loose collision may drop half its vertical push, and level C is not in it.** *Brist.*
- **LC1:** `sim/.../internal/LooseCollisions.java:203`. The second object's velocity change is made without its `y` part. Green in every module.
  - Every test in `LooseCollisionTest` meets along the x axis, so `ny` is 0.
  - With the fault, a stone that strikes a ship from above passes on no vertical momentum to whichever one comes second.
- **S2:** `Combat.java:277`. A shot's push on a ship loses its `y` part. Only `MatchDeterminismTest` failed.
- **What the text asks.** "kunna påverka annat enligt kapitel 5". The chapter 5 table says level A affects everything, and that level C is affected by waves, jets and passing bodies.
  - Particles feel gravity only (`client-core/.../internal/Particles.java:188–210`, read). They have no mass.
  - The swirl round passing bodies is FX_R05.07 (W9). Waves on level C belong to FX_R05.02, which is `pågår`.
- **Why it matters.** The requirement is `klar` while the chapter it points to is partly built and partly tested.

**2. FX_R05.04: recoil is tested at heading 0 only.** *Brist.*
- **S1:** `Combat.java:139`. The recoil loses its `y` part, so a ship firing straight up gets no recoil at all.
- **Caught only by the reference sum.** `CannonTest.aHitPassesTheShotsMomentumOnAndTheGunRecoilsSoNoneIsMadeOrLost` fires along x.

**3. FX_R05.05: the jet is tested at heading 0 only.** *Brist.*
- **S3:** `Jets.java:45–46`. The cone always points to −x, whatever the ship's heading. Green.
- **Why no test notices.** Every jet test has the pushing ship at heading 0.
- **Effect.** A ship flying in any other direction pushes things that lie to its left, not those behind it. The text says "en kon bakom skeppet".

**4. FX_R05.08 and FX_R14.02: shots are pushed by a reading the customer has not given, and level C is not pushed.** *Brist.*
- **The reading.** Both texts say the push is divided by the object's mass ("i omvänd proportion till föremålets massa", "delas med föremålets massa").
  - Shots are pushed as if they weighed at least `wave.leastMass` = 5 (`Waves.java:172`).
  - ADR 0041 line 21 calls this "the builder's reading, for the customer and the flight-lab judge to judge". I found no answer from the customer.
  - The test `WaveTest.aWavePushesAShotAsIfItWeighedAtLeastTheLeastMass` is tagged FX_R14.02, and shows the behaviour that differs from the text.
- **Level C.** Chapter 5 calls particles "föremål" of level C, affected by waves. No particle is pushed by a wave (finding 1).
- **What holds.** Ships and loose objects are pushed by their own mass, once per wave, falling off with distance:
  - `SandboxTest` (mass 1 against 4) and `WaveTest`;
  - fault S4, the push on shots along x only, was caught.
- **Why it matters.** `CLAUDE.md` rule 1 says the builder's own judgement is not the customer's approval.

**5. FX_R05.14: "never removed for performance" has no test.** *Brist.*
- **S6:** `Combat.java:154`. With more than 1,500 shots, those more than 15,000 e from ship 0 are removed. Green.
- **What is tested.** `ParticlesTest` covers the first sentence, the oldest particle first. Nothing tests the second sentence.

**6. Two lines in the window program, which no test runs.** *Brist*, for FX_R14.03 and FX_R16.05.
- **C8:** `desktop/.../Game.java:149`. The image chain is given `List.of()` in place of `pane.rings()`. `desktop` and `archtest` are green.
  - Nothing in a duel would then bend in the real window.
  - `GameViewTest` shows that the rings exist. `RenderChainTest` shows that rings bend a probe image. Nothing joins the two.
- **E01b:** `Game.java:126`. The call `quitIfAsked(game::quitRequested, Gdx.app)` is removed. Green.
  - "Avsluta" would then never end the program.
  - The new `GameTest` tests the helper (`E01`, caught), not that the window calls it.
- **The same kind as before.** This is my second review's finding 8, one line further out.

**7. FX_R14.04: nothing shows that eight rings bend the image.** *Brist.*
- **SH1:** `assets/shaders/distortion.frag:22`. Only the first four rings bend the image. `renderTest` failed exactly the three tests it fails without the fault.
- **What the tests cover.**
  - `FrameContextTest` checks that a context holds eight rings.
  - `GameViewTest` checks that eight are made.
  - The only render with eight rings, `RenderChainTest.fullChainWithEightShockwavesIsMeasured`, times it and compares nothing.
- **The plan asks for more.** Its automatic proof for W4 asks for "Referensbilder med åtta vågor" (`docs/genomforandeplan.md`, W4). None exists.

**8. FX_R14.05 and FX_R14.13: an asteroid's explosion can ignore its mass.** *Brist.*
- **S5:** `Explosions.java:66`. An asteroid explodes as if its mass were 1: always the small wave and 4 pieces of shrapnel. Green.
- **Why no test notices.** The only destroyed asteroid in a test weighs 40, which is the small wave anyway (`AsteroidTest`, `LooseCollisionTest`).
- **What the texts ask.** Both speak of "det förstörda föremålets massa". Since `0043`, asteroids are destroyable objects.
- **Caught for ships.** E1 (`ExplosionTest`) and F3 (`GameViewTest`, smoke) were caught.

**9. FX_R14.14: the shield mark is tested from the left only.** *Brist* (a Bör requirement that is `klar`).
- **C3:** `GameView.java:204`. The direction to the hit is mirrored top to bottom. Green.
- **Why no test notices.** `aHitOnTheShieldShowsTheSideItCameFromAndFades` hits from the left only. A hit from above would be marked below.
- **Caught:** F4, sparks not following the speed.

**10. FX_R14.16: "var för sig" is not shown in the picture, and "fully playable at 0" is a human check.** *Brist.*
- **Each effect read from the wrong setting. Each passed:**
  - C1, `GameView.java:124`: the flashes read the particles setting;
  - C2, `GameView.java:122`: the distortion reads the flashes setting;
  - C10, `GameView.java:121`: the particles read the flashes setting.
- **What the tests set.**
  - `eachEffectAtHalfIsDrawnAtHalf` sets all four to 0.5, and `withEveryEffectAtNothing…` sets all four to 0.
  - Only the shake is varied alone (`theShakeThrowsTheCamera…`).
  - `GameSessionTest` shows the four menu rows are separate, not that the picture follows them.
- **Playability.** "Spelet ska vara fullt spelbart med allt på 0" is in the plan's human check for W4, and `omfang.md` line 47 lists it as something a test cannot tell. No human check is noted for it.

**11. FX_R19.02: the step is timed without the waves of the load.** *Brist.*
- **What the load is.** "vid samma last" points to FX_R19.01, the requirement just before it: 200 bodies, 2,000 light objects, 20,000 particles and **8 shockwaves**.
- **What the test claims.** The Javadoc of `StepTimeTest` (line 30) says "bodies, walls, jets and waves at work".
- **What my probe showed.** In its world, 0 waves were set off during the measured steps, and at most 0 were live.
- **It holds anyway.** With eight large waves kept going (7.99 live on average after a step), my probe measured 1.09–1.11 ms a step, against 1.12 ms without. So the requirement holds today; the test does not show it.

**12. FX_R18.23: the checksum covers six data files; the test changes two.** *Brist.*
- **Two faults in `DuelRecording.java`, each green in `client-core`, `client-gdx`, `desktop` and `archtest`:**
  - RC1 (line 28): `data/ships/fighter.json` left out of the data checksum;
  - RC2 (line 30): `data/weapons/bomb.json` left out.
- **What the test does.** `aDuelIsRecordedAndPlaysBack…` changes the tuning, the level and the rule set, and checks the version. It never changes the ship class or a weapon.
- **Effect.** A recording made with another fighter or another bomb would be played back without a word. It would be refused only if the end state happened to differ.
- **The same kind as before.** My second review's D03–D05 were a second file of the same kind.

**13. FX_R04.01: the duel is still not shown to be drawn ahead along y.** *Brist.*
- **Re-planted, and green again:**
  - R02, `GameView.java:414`: the shared camera's centre without `velocityY · between`;
  - R03, `GameScene.java:158`: the ship's y not drawn ahead;
  - R04, `GameScene.java:67`: the shots' y not drawn ahead.
- **What was fixed.** R01, the game drawing at alpha 0, is now caught by `GameSessionTest.betweenStepsTheGameDrawsTheShipsFurtherAlong`.
- **Why R02–R04 still pass.** That test, like the three in `GameViewTest`, moves along x.
- **The commit says otherwise.** My second review named R02–R04 in finding 1. Commit `7a0c3a8` says "Each fails on the auditor's fault, but one". That is not so for these three.

**14. FX_R08.10: the duel's ring arrow is tested at heading 0 only.** *Brist.*
- **W01b:** `GameScene.java:169–172`. The arrow's y ignores the heading. Green.
- **What the new test checks.** `inADuelTheRingsArrowPointsTheWayTheShipPoints` checks a ship pointing right, so a ship pointing up would get an arrow pointing right.
- **Caught:** W01, the arrow pointing backwards.

**15. FX_R02.07: a gamepad player's controls menu shows controls that do not exist.** *Brist*; a defect in the code, not only in the tests.
- **What the menu shows.** `InputMapper.keyFor` (`InputMapper.java:315–321`) gives "handkontroll N" for every action of a gamepad player.
- **What the gamepad can do.** A gamepad holds only `FIRE`, `ABILITY` and `ZOOM_FULL` (`InputMapper.java:229–231`), and steers and throttles through its stick and trigger.
- **My probe.** Player 3 on `gamepad1` in the shipped settings, with every button held, the stick pushed and full throttle. The menu said "handkontroll 1" for all ten actions, but these four were not held:
  - "Vänd mot färden";
  - "Andra vapnet", the bomb;
  - "Zooma in";
  - "Zooma ut".
- **What the test checks.** `aPlayerWithAGamepadIsShownItsGamepadForEveryAction` checks "Skjut" and "Gas" only.
- **The bomb is new.** ADR 0044 says "Gamepads have no button for it yet". The menu says they have.

### Notes

- **N1. FX_R05.16.**
  - The lab logs a refused object with its reason (`LabSession.java:288`). Only the reason "inside the body" is tested (`LabSessionTest:756`), not "the world already holds 200".
  - No weapon or event makes a level A object in W4, so "från vapen och händelser" is not yet put to the test.
  - The requirement's B rule, that the oldest gives way, is itself a removal at a cap. It sits awkwardly beside FX_R05.14's "never for performance".
- **N2. FX_R06.04.07.**
  - "Stor tryckvåg": the bomb's wave (reach 1,200, impulse 6,000) lies between the medium (1,000 / 2,000) and the large (4,000 / 8,000). Whether that is "stor" is the customer's reading.
  - A gamepad player cannot drop a bomb (finding 15).
- **N3. FX_R07.03.04.**
  - S9: asteroids (hull > 0) feel no gravity (`World.java:294`). Green.
  - No test puts an asteroid in a gravity field. Stones go through the same code, and `GravityTest` covers them. The fault needs a branch on the hull, so I count it as a note.
- **N4. FX_R14.13.** The client sizes flash, sparks, smoke, sound and shake by the wave, so they follow the mass in three steps.
  - ADR 0048 says two ships of different mass in the same step look and sound the same, and calls it "the builder's reading".
  - The customer has not confirmed it.
- **N5. FX_R14.17.** The order of drawing is tested; F2 was caught. "Aldrig döljas av effekter" also meets the plan's human check, "Går striden att läsa under explosioner?", which is not done.
- **N6. FX_R18.17.**
  - In my run, four ships alone allocated 1,630 bytes a step and the full world 1,537: −0.04 bytes per object. The baseline is noisy.
  - A fault of one 32-byte array per shot and step (S8) was still caught.
- **N7. FX_R18.09.** The text holds without files.
  - RF1: the line that writes a duel's recording in `FlightFiles.saveDuel` (`FlightFiles.java:67`) deleted. Green.
  - My probe showed that today's code writes the file, 3,646 characters, the same as `Replay.write()`.
  - `omfang.md` line 21 says "Duels recorded to files", and no test shows that.
- **N8. FX_R03.01, K01.**
  - The fault: energy refilled to 100 in place of the class's own (`Ships.java:209`). It still passes.
  - The builder says it is capped "in the same step, so nothing outside can see it".
  - By reading `World.advance`, the step brings a ship back (line 191) before it fires (line 230) and before energy is capped. A ship that fires in the step it comes back spends from 100.
  - That is one step, so it is a note. I read this; I did not run it.
- **N9. The W3 gate report, line 7,** says each of the 8 W3 requirements "now has a test that fails on them". K01 is not caught, and the builder's own commit says so.
- **N10. Test names and tags.**
  - `WaveTest.aWaveHurtsAShipNearItsCentreAndPushesShotsToo` checks that a shot outside the reach is *not* pushed.
  - `JetTest.theJetPushesAShotAsIfItWeighedAtLeastTheLeastMass` is tagged FX_R05.02, whose text names gravity, waves and zones, not jets.
- **N11. FX_R08.14.** `Radar.java:110` draws loose objects, and `omfang.md` line 43 lists them as built. No test looks for them (read: no radar test has a loose object).

## README and the wave's documents

**N12. `omfang.md`, line 47, pointed to a file that did not exist at `ae2b62c`.** *Notering.*
- **The line:** "These are in the playtest protocol, `spelprov.md`".
- **At the commit.** `git ls-files` has `spelprov-protokoll.md` for W1–W3 only, and no W4 protocol.
- **While I worked,** an untracked `docs/waves/W4/spelprov.md` appeared in the working tree, written by another agent. I have not read it. Once it is committed, the line holds.
- **What hangs on it.** The human checks of FX_R14.16, FX_R14.17, FX_R08.14 and the 60 frames a second. No such check is signed, so finding 10 stands either way.

**17. `omfang.md`, line 40, claims more than is built.** *Brist.*
- **The claim.** FX_R05.02, "Gravity and waves act on all three levels".
- **What is built.** Level C feels gravity only (`Particles.java:188–210`, read).
- **What it should say.** The row should say waves act on levels A and B, and list waves on level C under what remains.

**18. README.** *Brist* for what it claims; *Notering* for what it has not caught up with.
- **Line 5, "våg W0 och W1 är klara".** FX_R04.01 (W1) is still partly shown (finding 13). *Brist*, as in my second review.
- **Line 31, W3, "… tangentval per spelare … genom en skriptad körning från start till avslut".** *Brist.*
  - A gamepad player's controls menu is wrong (finding 15).
  - "Till avslut" stops at the helper; the window's call is untested (finding 6).
- **Lines 21 and 32 rest on render tests that fail at `ae2b62c`** (finding 19).
- **What it has not caught up with.** *Notering.*
  - **Line 9** says 33 of the audit's 40 are shown again and "Sju väntar på W4". At `ae2b62c`, 36 of the 40 are `klar` and 4 `pågår`: FX_R04.18, FX_R04.22, FX_R08.03 and FX_R18.11.
  - **Line 18** still says "Etiketten sätts för hand, och en duell går inte att spela in före W4".
  - **The keys under "Bygga och köra"** do not name the bomb's keys, minus and R.
  - **W4 has no rows.** That is right until something of it is shown in full.

**19. `./gradlew check` is red at `ae2b62c`.** *Brist.*
- **Three render tests fail with no fault planted:**
  - `lab-screen.png`, 123 pixels differ;
  - `game-shared.png`, 2,953 pixels;
  - `game-split.png`, 2,891 pixels.
- **The builder expected this.** The new tuning rows (ADR 0048) and the radar (ADR 0049) change them, and the ADRs say the new images go to the image reviewer.
- **What that means for the README.** Until reviewed references are installed, its rows that cite the render tests rest on a run that fails.
- **Not mine to judge.** Whether the new images are right is for `bildgranskare`.

**`natverksprov.md`.** The trial says what the test does.
- **What I read.** Two sides exchange controls three steps ahead over a seeded network that delivers in 1–6 steps. The state sums are compared after every one of 7,200 steps, and the test asserts that each side waited.
- **Its run time.** I measured 0.875 s (`session` test XML) against "0.4 s", with other builds running. That depends on the machine.
- **What it does not claim.** It claims no real network, and says so.

**ADRs 0039–0051.** I found no claim that a test contradicts. These claims checked out:
- the reference sums are only reported;
- the 0.97 ms and 1.16 ms are the builder's figures, and mine were 1.1–1.6 ms;
- "a planted copy … was caught" in 0045 matches my S8;
- the 75 and 77 values in 0048 match the failing `lab-screen.png`.

ADRs 0041 and 0048 mark their readings as the builder's. Those readings belong in findings 4 and N4, not in a `klar`.

## What should change

You asked me to list these and not make them.

1. **Back to `pågår` in `krav.yaml`**, unless closed in the wave: 18 requirements.
   - W4: FX_R01.03, FX_R05.04, FX_R05.05, FX_R05.08, FX_R05.14, FX_R14.02, FX_R14.03, FX_R14.04, FX_R14.05, FX_R14.13, FX_R14.14, FX_R14.16, FX_R19.02.
   - Earlier waves: FX_R18.23, FX_R02.07, FX_R04.01, FX_R08.10, FX_R16.05.
   - Then `./gradlew kravGenerate`.
2. **Tests that fail on the faults that passed:**
   - recoil and a hit's push at a heading off the x axis (S1, S2);
   - a jet at heading 90° (S3);
   - a loose collision at an angle, momentum in both axes (LC1);
   - an asteroid of mass ≥ 50 and ≥ 500 exploding medium and large, with more shrapnel (S5);
   - level B full of long-lived shots far from every ship, none removed but by life or a hit (S6);
   - each effect setting varied alone (C1, C2, C10);
   - a shield hit from above or below (C3);
   - the duel drawn ahead while moving along y (R02–R04);
   - the duel's ring arrow at heading 90° (W01b);
   - a recording refused for a changed fighter and each changed weapon (RC1, RC2);
   - the step time with eight live waves (finding 11);
   - an image, or a pixel check, with eight rings each bending (SH1);
   - the window's two lines, put where a test can reach them as `quitIfAsked` was, and called by the test through the window's own path (C8, E01b).
3. **A fix in the code** for finding 15: show "–", or the real button, for actions a gamepad cannot do. Then a test over every action.
4. **Questions for the customer**, with the answers quoted in the gate report (`docs/adr/0009`):
   - shots pushed by waves as if they weighed at least 5 (FX_R05.08, FX_R14.02);
   - whether "alla föremål" and FX_R01.03 include level C, and if so in which wave;
   - whether FX_R19.02's load includes the eight waves of FX_R19.01;
   - explosions sized in three steps (N4);
   - whether the bomb's wave is "stor" (N2).
5. **Documents:**
   - `omfang.md` line 40 (finding 17), and line 47 if the protocol is not committed under that name (N12);
   - line 21 and line 43, or tests for them (N7, N11);
   - the Javadoc of `StepTimeTest` line 30;
   - the README lines in finding 18;
   - the W4 playtest protocol to hold the checks of FX_R14.16 and FX_R14.17;
   - the W3 gate report, line 7 (N9).

## What I did not check

- **Not heard or seen:**
  - sound as heard;
  - the picture in the real window;
  - whether the radar reads at a glance;
  - whether the battle reads under explosions.
  The W4 playtest protocol was not in the commit I reviewed (N12).
- **Not run:**
  - `check` as a whole; I ran `renderTest` and `perf`, and the test tasks above;
  - `:desktop:smoke`, `labb` and `soak`.
- **Not judged:** whether the three changed images are right (`bildgranskare`), and whether the physics values feel right (`flyglabb-domare`).
- **Faults not re-planted:** of my second review, none of the green ones was skipped. I did not re-plant the notes D01, D02, B01, BR6, E02, V01 and L01.
- **Other systems:** Windows and Linux.

## Every fault planted

"Green" means every executed test passed with the fault. "Reference sum" means only `MatchDeterminismTest` failed. Line numbers are at `ae2b62c`; paths are shortened to the file.

| Fault | Requirement | Where | Change | Result |
|---|---|---|---|---|
| S1 | FX_R05.04 | `Combat.java:139` | Recoil without its y part | Reference sum |
| S2 | FX_R05.03, FX_R01.03 | `Combat.java:277` | A hit pushes a ship along x only | Reference sum |
| S3 | FX_R05.05 | `Jets.java:45–46` | Jet always toward −x | Green |
| S4 | FX_R05.08, FX_R14.02 | `Waves.java:174` | Shots pushed along x only | Caught: `WaveTest.aWavePushesAShotAsIfItWeighedAtLeastTheLeastMass` |
| S5 | FX_R14.05, FX_R14.13 | `Explosions.java:66` | An asteroid explodes as mass 1 | Green |
| S6 | FX_R05.14 | `Combat.java:154` | Over 1,500 shots, far ones removed | Green |
| S7 | FX_R05.16 | `Shots.java:44` | Shot 0 gives way, not the oldest | Caught: `CapTest.whenLevelBIsFull…` |
| S8 | FX_R18.17 | `Shots.java:22`, `Combat.java:254` | A new array per shot per step | Caught: `StepTimeTest.aStepAllocatesNothing…` (`:sim:perfTest`) |
| S9 | FX_R07.03.04 | `World.java:294–295` | Asteroids feel no gravity | Green (N3) |
| S12 | FX_R06.04.07 | `Waves.java:105` | The bomb hurts at the ships' rate | Caught: `BombTest.aBombGoesOffWhereItHits…` |
| LC1 | FX_R01.03, FX_R05.13 | `LooseCollisions.java:203` | Second object's impulse without y | Green |
| E1 | FX_R06.07, FX_R14.05 | `Explosions.java:96` | Large only from twice the large mass | Caught: `ExplosionTest.aDestroyedShipExplodes…` |
| E3 | FX_R14.01 | `Explosions.java:101` | The small wave set off twice | Caught: `ExplosionTest`, `AsteroidTest`, `LooseCollisionTest` |
| E4 | FX_R05.09 | `Combat.java:329` | Shrapnel does no damage | Caught: `ExplosionTest.theExplosionThrowsShrapnel…` |
| C1 | FX_R14.16 | `GameView.java:124` | Flashes read the particles setting | Green |
| C2 | FX_R14.16 | `GameView.java:122` | Distortion reads the flashes setting | Green |
| C10 | FX_R14.16 | `GameView.java:121` | Particles read the flashes setting | Green |
| C3 | FX_R14.14 | `GameView.java:204` | Shield mark mirrored top to bottom | Green |
| C8 | FX_R14.03 | `desktop` `Game.java:149` | No rings given to the image chain | Green |
| F1 | FX_R08.15 | `GameView.java:179` | The shake never dies away | Caught: `GameViewTest.theShakeThrowsTheCamera…` |
| F2 | FX_R14.17 | `GameScene.java:99` | Flashes drawn again over ships | Caught: `GameViewTest.shipsAndShotsAreDrawnAfter…` |
| F3 | FX_R14.13 | `GameView.java:301` | Smoke not scaled by size | Caught: `GameViewTest.aLargerExplosion…` |
| F4 | FX_R14.14 | `GameView.java:196` | Sparks as for 100 e/s always | Caught: `GameViewTest.aShipsContactThrowsSparks…` |
| SH1 | FX_R14.04 | `distortion.frag:22` | Only the first four rings bend | Green (`renderTest`: the same 3 failures as without it) |
| RC1 | FX_R18.23 | `DuelRecording.java:28` | Fighter's file out of the checksum | Green |
| RC2 | FX_R18.23 | `DuelRecording.java:30` | Bomb's file out of the checksum | Green |
| RF1 | FX_R18.09 | `FlightFiles.java:67` | A duel's recording never written | Green (N7) |
| T1 | FX_R18.16 | `LabMode.java:103` | Re-plant: draw time × 0 | Caught: `LabModeTest.theTimeDrawingAFrame…` |
| K1 | FX_R02.07 | `SettingsEditor.java:148` | Re-plant: menu reads the settings | Caught: `GameSessionTest.aPlayerWithAGamepad…` |
| R01 | FX_R04.01 | `GameMatch.java:127` | Re-plant: duel drawn at alpha 0 | Caught: `GameSessionTest.betweenStepsTheGameDraws…` |
| R02 | FX_R04.01 | `GameView.java:414` | Re-plant: shared centre's y not ahead | Green |
| R03 | FX_R04.01 | `GameScene.java:158` | Re-plant: ship's y not ahead | Green |
| R04 | FX_R04.01 | `GameScene.java:67` | Re-plant: shots' y not ahead | Green |
| D03 | FX_R19.05 | `GameData.java:57` | Re-plant: cannon under the fighter's name | Caught: `GameSessionTest.everyBrokenDataFile…` |
| D04 | FX_R19.05 | `GameData.java:62` | Re-plant: rules as `data/rules` | Caught: the same |
| D05 | FX_R19.05 | `GameData.java:88` | Re-plant: sounds as `sounds` | Caught: the same |
| K01 | FX_R03.01 | `Ships.java:209` | Re-plant: energy 100 on refill | Green (N8) |
| K02 | FX_R03.01 | `Ships.java:210` | Re-plant: fuel 100 on refill | Caught: `ShipControlTest.aShipClassFires…` |
| O01 | FX_R06.09 | `GameFlow.java:488` | Re-plant: results by slot | Caught: `GameSessionTest.theResultsName…` |
| M01 | FX_R13.01 | `MatchStats.java:91–94` | Re-plant: last fuel kept when it falls | Caught: `DuelSessionTest.topSpeedIs…` |
| M02 | FX_R13.01 | `GameMatch.java:84` | Re-plant: statistics get no input | Caught: `GameSessionTest.theResultsName…` |
| G01 | FX_R02.14 | `InputMapper.java:218` | Re-plant: stick down every frame | Caught: `InputMapperTest.aGamepadsBackButton…` |
| G02 | FX_R02.14 | `InputMapper.java:221` | Re-plant: stick right every frame | Caught: the same |
| Z11 | FX_R08.11 | `GameView.java:227` | Re-plant: hand zoom only with auto zoom | Caught: `GameViewTest.theZoomByHandWorks…` |
| E01 | FX_R16.05 | `Game.java:203` | Re-plant: `quitIfAsked` does not exit | Caught: `GameTest.theWindowEndsTheProgram…` |
| E01b | FX_R16.05 | `Game.java:126` | The window never asks to quit | Green |
| A01 | FX_R15.03 | `GameView.java:350` | Re-plant: listeners at ship 0 | Caught: `GameViewTest.withASplitScreen…` |
| L15 | FX_R15.09 | `AudioDirector.java:386` | Re-plant: only the first failure logged | Caught: `AudioTest.eachSoundThatFails…` |
| W01 | FX_R08.10 | `GameScene.java:169–172` | Re-plant: arrow points backwards | Caught: `GameViewTest.inADuelTheRingsArrow…` |
| W01b | FX_R08.10 | `GameScene.java:170, 172` | Arrow's y ignores the heading | Green |
| P01 | FX_R18.24 | `WaveRings.java:58–59` | Re-plant: front centre as `float` | Caught: `GameViewTest.farFromTheOriginAnExplosions…` |
| X01 | FX_R18.03 | `format/build.gradle.kts`, `JsonCodec.java:30` | Re-plant: jlayer in `format` | Caught: `ArchitectureTest.theBotTheMatchAndTheClientLogic…` |

| Probe | Requirement | What it did | Result |
|---|---|---|---|
| P1 | FX_R19.02 | `StepTimeTest`'s world as it is, then with eight large waves kept live | 0 waves in the measured steps, 1.12 ms; with eight, 1.09–1.11 ms |
| P2 | FX_R18.09 | `FlightFiles.saveDuel` to a temporary folder | File written, equal to `Replay.write()` |
| P3 | FX_R02.07 | Player 3 on `gamepad1`, every button held | Menu "handkontroll 1" for all ten actions; four never held |

The clone was clean after the last fault and the last probe. In the repository I wrote nothing but this file. `docs/waves/W4/bilder.md`, untracked, is another agent's, and I did not touch it.
