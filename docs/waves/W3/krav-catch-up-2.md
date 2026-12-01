# Second requirements review of the catch-up after the audit of 2026-12-01

Reviewer: `kravrevisor` (an agent, not a person). Date: 2026-12-01. Commit reviewed: `4a83660`. Written in English at the customer's request.

**Scope.** The 19 requirements that my first review (`krav-catch-up.md`, at `5257b6d`) found partly shown, and that commits `9635374`, `461f9cf`, `c245352`, `a05aab5`, `5ca6bf7` and `af84fff` set back to `klar`. Also README "Det här fungerar" and `docs/waves/W3/grindrapport.md` as they stand at `4a83660`. The main branch has moved on since (`22a2faf`, W4 work); README and the gate report have not changed after `4a83660`.

**In short.** 6 shown, 13 partly shown, 0 not shown. **No blocker.** Today's code does what these 13 requirements ask, as far as my probes reached. In each of them, though, a fault I planted in something the text names passed every test. By the method that makes each a flaw (*Brist*).
- **The builder's fixes hold:** I re-planted 16 of my earlier faults, and each now fails a test.
- **Where my new faults passed:** nearly all of them are in places the new tests do not reach. Examples are the wiring between the parts of the game, a second direction or a second file of the same kind, and the program around `client-core`.

## How I checked

- **My own clone** of `4a83660` (`scratchpad/kravrevisor-catchup2`), restored with `git checkout -- .` and `git clean -fdq` after every fault; `git status` was empty after each batch.
  - **What I ran.** Every run was `./gradlew --no-build-cache --continue` with the nine test tasks `:format:test :sim:test :session:test :ai:test :lab:test :client-core:test :client-gdx:test :desktop:test :archtest:test`. I never ran `quick` or `check`.
  - **How I counted.** Results are read from the Gradle console. A test task that did not execute was not counted as a run of the fault.
- **Read** each requirement's text in `docs/krav/krav.yaml`, the tests tagged with it in `docs/krav/matris.md`, the six commits, and the code the tests exercise.
- **49 planted faults that compile.**
  - **Mine:** 33 are new. 5 were caught and 28 passed every test.
  - **Re-planted:** 16 are my own faults from the first review. All 16 were caught.
  - **Did not compile:** two plants failed with a plain `javac` error, because `jlayer`'s `Header()` is not public. I replaced them with a use of `Bitstream.readFrame()`; these are X01 and A4 in the table.
- **Three probe tests** in the clone, deleted afterwards (`ProbeKr2Test`):
  - the messages the game shows for eight broken data files;
  - Esc on the results screen;
  - the engines when 32 sounds start in one frame.
- **`./gradlew kravCheck`** in the clone: green, "409 requirements, 87 done, 130 cited by tests".
  - **Texts unchanged.** Between `5257b6d` and `4a83660`, no text in `krav.yaml` changed. Only statuses changed: the 19 went to `pågår` and back, and FX_R05.03, 05.04 and 05.13 (W4) changed. So no test cites a changed text.
- **Rule for the verdict**, as asked:
  - *Partly shown*: a planted fault breaks something the requirement's text asks for, and every test passes.
  - Faults outside the text are notes.

## Verdicts

| ID | Wave | Verdict | Faults caught | Faults that passed every test |
|---|---|---|---|---|
| FX_R04.01 | W1 | Partly shown | C36 (re-plant) | R01, R02, R03, R04 (finding 1) |
| FX_R19.05 | W1 | Partly shown | – | D03, D04, D05 (finding 2); D01, D02 (N1) |
| FX_R03.01 | W3 | Partly shown | K03, K04, S02 (re-plant) | K01, K02 (finding 3) |
| FX_R04.14 | W2 | Shown | B02, B03 | B01 (N2) |
| FX_R06.04.10 | W3 | Shown | S11 (re-plant) | BR6 (N3) |
| FX_R06.09 | W3 | Partly shown | S12 (re-plant) | O01 (finding 4) |
| FX_R13.01 | W3 | Partly shown | S13 (re-plant) | M01, M02 (finding 5) |
| FX_R02.14 | W3 | Partly shown | C03 (re-plant) | G01, G02 (finding 6) |
| FX_R08.11 | W3 | Partly shown | C14 (re-plant) | Z11 (finding 7) |
| FX_R08.16 | W3 | Shown | C19 (re-plant) | – (N4) |
| FX_R16.05 | W3 | Partly shown | C09 (re-plant) | E01 (finding 8); E02 (N5); probe P16a (N6) |
| FX_R15.01 | W3 | Shown | C43, C46 (re-plants) | – (N7, probe P15a) |
| FX_R15.03 | W3 | Partly shown | C44 (re-plant) | A01 (finding 9) |
| FX_R15.08 | W3 | Shown | D1 (re-plant) | V01 (N8) |
| FX_R15.09 | W3 | Partly shown | C49 (re-plant) | L15 (finding 10) |
| FX_R08.10 | W2 | Partly shown | – | W01 (finding 11) |
| FX_R18.24 | W1 | Partly shown | P02 | P01 (finding 12) |
| FX_R18.03 | W0 | Partly shown | A4 (re-plant) | X01 (finding 13) |
| FX_R18.10 | W1 | Shown | A1 (re-plant) | L01 (N9) |

**By wave.** W0: 0 shown, 1 partly. W1: 1 shown, 3 partly. W2: 1 shown, 1 partly. W3: 4 shown, 8 partly.

**The builder's claim.** The claim is that every fault from my first report is now caught. I re-planted 16 of them, at least one for each of the 19 requirements except FX_R04.14, FX_R08.10, FX_R18.24 and FX_R19.05:
- S02, S11, S12, S13;
- C03, C09, C14, C19, C36, C43, C44, C46, C49;
- D1, A1, A4.

Each failed the test the builder names. For FX_R19.05 my old probe P2 is answered by `aTuningValueThatMakesALevelUnplayableIsNamedWithItsFile`, though not the way the commit says (N1). I did not re-plant the other faults of the first report.

## Findings

### Flaws (partly shown)

**1. FX_R04.01: nothing shows that the game itself draws the duel between steps.** *Brist.*
- **R01**, `client-core/.../internal/GameMatch.java:102`: `match.alpha()` replaced by `0`. This is the only path from the game to the duel's picture (`GameSession.panes` → `GameMatch.panes`). With the fault, nothing in a duel is drawn between steps, and every test passes.
- **The new tests skip that path.** They call `GameView.panes(view, alpha, …)` directly with a chosen `alpha`:
  - `betweenStepsTheSharedCameraMovesOnWithTheShipsItFrames`;
  - `betweenStepsAShotIsDrawnFurtherAlongItsWay`;
  - `betweenStepsATurningShipIsDrawnTurnedFurther`.
- **For the lab**, the same wiring is tested (`LabSessionTest.betweenStepsTheLabDrawsTheShipFurtherAlong`).
- **R02, R03 and R04 also passed.** Each drops the `y` part of the step ahead:
  - R02: the shared camera's centre (`GameView.java:308`);
  - R03: the duel's ship (`GameScene.java:103`);
  - R04: the duel's shots (`GameScene.java:53`).
  Every duel test of drawing between steps moves along x only, so in a duel nothing that moves up or down is shown to be drawn ahead.
- **Why it matters:** "utjämnad ritning mellan stegen" was my first blocker. It is fixed in `GameView`, but no test would notice if the game stopped using it.

**2. FX_R19.05: three of the six kinds of data file are never opened broken by the game in a test.** *Brist.*
- **D03**, `GameData.java:45–46`: the cannon read under the name `data/ships/fighter.json`.
- **D04**, `GameData.java:48`: each rule set read under the name `data/rules`.
- **D05**, `GameData.java:75`: each sound read under the name `sounds`.
- All three passed. A broken weapon, rules or sound file would then be reported under a wrong or incomplete file name.
- **Today's code is right.** Probe P19 opened the game with:
  - `"damage" : "ten"` in `cannon.json`: "data/weapons/cannon.json: damage: the value is of the wrong kind";
  - `"lives" : -2` in `modern.json`: "data/rules/modern.json: lives: must be 1 to 99";
  - `"priority": "high"` in `shot.json`: "sounds/shot.json: priority: the value is of the wrong kind".
- **No test pins those names.** `Formats` is tested to name the source it is given. Only the tuning file and the ship file are opened broken through the game (`GameSessionTest`).

**3. FX_R03.01: a ship that comes back gets the fighter's energy and fuel.** *Brist.*
- **K01**, `sim/.../Ships.java:205`: `energy[i] = 100` on refill.
- **K02**, `Ships.java:206`: `fuel[i] = 100` on refill.
- Both passed `sim`, `session`, `ai`, `lab` and `client-core`. A ship of a class with energy 40 and a 60-unit tank then comes back with 100 of each, more than its class holds.
- **What the new test checks after a respawn.** `ShipControlTest.aShipClassFiresItsOwnWeaponRechargesToItsOwnEnergyAndComesBackWithItsOwnHull` checks hull and shield, but not energy or fuel. Energy is checked only after recharging. The shipped fighter has 100 of both, so no other test can tell.
- **Caught:** K03 (shield recharging to 50) and K04 (the fighter's mass in collisions, by `DamageTest.shipsBounceApartByMassAndTheHeavyOneIsMovedLess`).

**4. FX_R06.09: the results screen can book a player's numbers on another player.** *Brist.*
- **O01**, `client-core/.../internal/GameFlow.java:481`: the results table labels each row `slot + 1` instead of `match.players.get(slot) + 1`. Green.
- **Effect.** Seat 2 empty and player 3 playing: player 3's shots, hits and kills are shown as "Spelare 2". The title still says "Spelare 3 vann".
- **The same shape as before.** This is the slot-or-player mix-up of the audit's FX_R09.04 fault. `livesAndBotsFollowTheirPlayerWhenASeatBeforeThemIsEmpty` sets up exactly that seating, but does not look at the results.
- **Correct in `sim` and `session`:** the counting is per slot there, and is shown by the new `CannonTest.aShotKeepsItsOwnerWhenAnotherShotEndsBeforeIt`. The fault is in which player the counted numbers are given to, which is what the text asks.

**5. FX_R13.01: fuel after a new ship, and three counters in the game itself.** *Brist.*
- **M01**, `session/.../MatchStats.java:91–94`: the last fuel level is remembered only when it goes down. After a refill, fuel burnt is not counted until the tank is below the level it had when the ship was destroyed. Green.
  - `topSpeedIsTheSpeedInAnyDirectionAndFuelUsedSurvivesTheFullTankOfANewShip` checks that a full tank is not counted, but burns nothing after it.
- **M02**, `client-core/.../internal/GameMatch.java:68`: `match.addInputListener(stats)` deleted. Green.
  - Effect: in the game, flight time, fuel and top speed then stay 0 for every player, and the results screen shows that.
  - `session`'s tests register the listener themselves. No `client-core` test reads those three numbers after a duel.

**6. FX_R02.14: the stick held down, left or right repeats every frame.** *Brist.*
- **G01**, `InputMapper.java:218`: the stick held down moves the menu every frame. Green.
- **G02**, `InputMapper.java:221`: the stick held right changes a value every frame. Green.
- **What the new test covers.** The new loop in `InputMapperTest.aGamepadsBackButtonHeldDownPausesOnce` covers the confirm button and the stick's up direction; my old C03 is now caught. The three other directions are the same code shape and have no test.
- **Is the stick in scope?** The text says "tangenten". The builder's own test treats the stick as in scope, so I do too.

**7. FX_R08.11: the hand zoom is shown only with the automatic zoom on.** *Brist.*
- **Z11**, `GameView.java:190`: `if (direction != 0 && autoZoom)`. Green.
- **Effect.** With the setting off, or under Classic rules, which have no automatic zoom, the player cannot adjust the zoom by hand.
- **What the tests do.** `aKeyZoomsAllTheWayOutKeysZoomByHandAndTheAutomaticZoomCanBeOff` zooms by hand with the automatic zoom on, and checks only the view of the `manual` duel. The code today lets the hand zoom work either way (read).

**8. FX_R16.05: nothing shows that "Avsluta" ends the program.** *Brist.*
- **E01**, `desktop/.../Game.java:120`: `Gdx.app.exit()` deleted. Green in `desktop`, `client-gdx` and `archtest`. The window would stay open after "Avsluta".
- **Where the tests stop.** `escapeGoesBackFromEveryMenuAndTheProgramEndsFromTheMainMenu` stops at `quitRequested()`. The smoke run ends the window by itself (`SmokeRun.java:127`), not through the menu.
- **Same kind as before.** This is an adapter line, like the `GdxAudio` lines of my first review, which the builder then tested.

**9. FX_R15.03: in split panes, sounds can be weighed against the wrong camera.** *Brist.*
- **A01**, `GameView.java:244`: every split-pane listener placed at player 1's ship. Green.
- **Effect.** A shot or explosion beside player 2 is then made quieter by its distance from player 1's camera, and may not be heard at all.
- **What the tests cover.** `AudioTest` sets the listeners by hand, or uses a shared pane (`grottan`). `GameView.listeners` for split panes is never compared with the panes' cameras.

**10. FX_R15.09: a second sound's failure can be silenced.** *Brist.*
- **L15**, `AudioDirector.java:354`: `if (failed.isEmpty() && failed.add(sound))`. Only the first sound that ever fails is logged, and every later failure of another sound is silent. Green.
- **Why no test notices.** Each of the three tests of FX_R15.09 has a single failing sound, so none can tell "once per sound" from "once in all".

**11. FX_R08.10: the duel's direction arrow can point the wrong way.** *Brist.*
- **W01**, `GameScene.java:113–117`: the arrow drawn on the far side of the ring, pointing backwards. Green.
- **What the tests check.**
  - `aShipTooSmallToReadHasARingAndAnArrowInItsPlayersColour` checks that a five-point line exists.
  - The new `inADuelARingShowsBelowTwelvePixelsAndTheShipIsNeverDrawnBelowSix` checks the ring and the size, not the arrow.
  - The lab's arrow is checked for direction (`LabSessionTest`, line 513–516), but the duel's is a separate copy.

**12. FX_R18.24: explosion fronts can be placed in single precision.** *Brist.*
- **P01**, `client-core/.../internal/Blasts.java:96–97`: the front's centre cast to `float` before the camera transform. Green.
- **Why the new test misses it.** `GameViewTest.farFromTheOriginADuelIsDrawnExactlyAsNearIt` compares the draw list only. Its own fault P02, the predicted path, is caught. The fronts go to the image chain as `GamePane.rings()`, outside the draw list, and no ship is destroyed in that test.
- **Size.** A `float` near 90 000 e is spaced 0.008 e apart, and near 1 000 000 e 0.06 e. `LevelChecks` sets no upper bound on a level's size. Whether a sub-pixel error in a moving front can be seen, I cannot judge.

**13. FX_R18.03: `format` can take in sound code without the build stopping it.** *Brist.*
- **X01:**
  - the MP3 decoder `com.badlogicgames.jlayer:jlayer:1.0.1-gdx` added to `format/build.gradle.kts`;
  - `JsonCodec` given a method that uses `javazoom.jl.decoder.Bitstream` and `Header`.
  `format` compiled, `format`'s and `archtest`'s tests ran, and all passed.
- **Where the rule applies.** `af84fff` applies "no library from outside the game" to `ai`, `session` and `client-core` (A4, re-planted, is now caught), and `sim` has it from FX_R18.04. `format` keeps only the six banned package prefixes (`ArchitectureRules.java:224–231`), because it uses Jackson.
- **Why it matters.** `format` is a game module without libGDX (`moduler.md`), and the text says the build shall stop such a module from depending on sound code. The build does not do that for `format`.

### Notes

- **N1. FX_R19.05, messages that name a combination.**
  - **D01**, the fix of my old blocker 2 removed (`ClientTuning.java:115–120`), passes. The new test `aTuningValueThatMakesALevelUnplayableIsNamedWithItsFile` (`GameSessionTest.java:439`) then still finds "data/tuning.json" and "gravity.shipFactor". The cause is that `GameData.java:68` now lists the tuning and ship files beside the level. The message still names the right file among three and the field, so the text holds either way.
  - **D02**, the tuning value removed from `LevelRules`' message, passes too. Its test comment speaks of an unplayable level, but the value 3 it uses is out of range and is caught earlier.
  - **Probe P19b:** `gravity.shipFactor` at 2, the top of its range, leaves every shipped level playable.
  - **Probes P19a and P19h:** an `engineForce` of 300 or a `radius` of 400 in `fighter.json` names the three files and the start points, but not the field `engineForce` or `radius`.
- **N2. FX_R04.14:** B01, the entry speed measured absolutely, not against a moving body, passes (`SlingPassages.java:72–73`). Every sling test has a body at rest. The text does not say against what the speed is measured.
- **N3. FX_R06.04.10:** BR6, the brake staying on once pressed (`Abilities.java:44`, `|=`), passes. A ship that braked once could then never speed up again until it is destroyed. The text does not say when the brake acts, so this is a note. It is a serious gap in the tests of the ability all the same.
- **N4. FX_R08.16:** the hand zoom keys change the zoom at full speed while the player fires (`GameView.java:190–196`, read). Whether "zoomen" includes the hand zoom is the customer's reading. My old question about the shared camera (`0038`) is still open in the gate report.
- **N5. FX_R16.05:** E02 passes: Esc while choosing a new key binds Escape to the action instead of cancelling (`GameFlow.java:368`). The menu still goes back to the controls, so the text holds.
- **N6. FX_R16.05:**
  - **What the probe showed.** Probe P16a: on the results screen ("Spelare 2 vann", one row "Till menyn"), Esc does nothing. The title is the same after Esc and 30 frames.
  - **In the code.** `GameFlow.back()` has no case for the results, and their help line offers no Esc (`HELP_CHOOSE`).
  - Whether the results screen is a menu in the sense of the text is the customer's call.
- **N7. FX_R15.01:**
  - **What the probe showed.** Probe P15a: 32 shots started in one frame stop both engines, and neither is playing afterwards.
  - **Why.** The engine has the lowest priority of all sounds (4, `assets/sounds/engine.json`), so when every voice is taken it gives way first. It cannot come back while 32 more important sounds play.
  - **The two requirements meet here.** "Oavbrutet" (FX_R15.01) and the stated priority order (FX_R15.08) give way to each other at this point, and the data file decides which wins. With 2–4 ships it may never happen. That is not shown either way.
- **N8. FX_R15.08:**
  - **The fault.** V01, `audio.dispose()` deleted from `desktop/.../Game.java:184`, passes.
  - **What the tests cover.** `GdxAudioTest` frees the sounds itself, so nothing tests that the program does.
  - **Effect not checked.** I did not check whether libGDX frees them anyway when the window closes; that is assumed, not checked.
- **N9. FX_R18.10:** L01 passes the catch-block rule: a catch in `SettingsFile.java:36` that logs at DEBUG, without the error, with the word "throw" in its message. `CatchBlocks` removes comments but reads text in strings as code. This is the same kind of fault as my old A2, which the builder fixed for comments.

## README "Det här fungerar" and the W3 gate report

**README claims more than is shown.** *Brist* (`CLAUDE.md` rule 1).
- **Line 9:** "är 33 av dem visade igen". By this review, 13 of the 33 are partly shown again.
- **Line 5:** "våg W0 och W1 är klara". FX_R18.03 (W0) and FX_R04.01, FX_R19.05, FX_R18.24 (W1) are partly shown. These are the gates the customer signed. The requirements under them are no longer shown in full.
- **Line 29, W3, "statistik per spelare", evidence "Testerna i session":**
  - M01 is a fault in `session` that passes;
  - M02 leaves three of the nine counters at 0 in the game.
- **Line 31, W3, "… resultat, … delad och gemensam kamera, HUD, ljudstyrning | … genom en skriptad körning från start till avslut":**
  - the duel's drawing between steps in the game is not tested (finding 1);
  - the results can name the wrong player (finding 4);
  - split-pane sound and a second failing sound are not tested (findings 9, 10);
  - "till avslut" stops at `quitRequested()` (finding 8).

**README claims less, as before.** *Notering.* Line 26 still says "Att spelet använder varje värde i vapnets och skeppsklassens filer är inte visat", while the matrix has FX_R03.01 `klar`. For the ship class, K01 and K02 bear README out.

**The gate report.** *Brist.*
- **What holds.** Line 7 and line 32 say each of my earlier faults "now has a test that fails on them". For the 16 I re-planted that is true. Line 22's count, "38 are `klar` and 21 `pågår`", matches the matrix at `4a83660`.
- **What goes too far.**
  - Line 7 says "all 18 are `klar` again" as a result.
  - Open point 1 (line 72) lists only the 19 Must requirements of the gate review.
  - By this review, 8 W3 requirements are partly shown again: FX_R02.14, FX_R03.01, FX_R06.09, FX_R08.11, FX_R13.01, FX_R15.03, FX_R15.09, FX_R16.05. The gate report should list them as open.

## What I did not check

- **Not heard or seen:**
  - sound as heard;
  - the jitter finding 1 would cause, and how visible a front off by a fraction of a pixel is;
  - whether the window really stays open in E01.
  The playtest is unanswered.
- **Not run:**
  - `quick`, `check`, the render tests, `:desktop:smoke`, `labb` and `soak`.
  - None of my faults touched a reference image. Render tests might have seen W01; I did not run them.
- **Faults I did not re-plant:**
  - S03, S04, S07, S14;
  - C02, C13, C27, C28, C31–C33, C40b, C47, C48;
  - A2.
  I relied on the commit messages for them.
- **Other systems.** Windows and Linux.

## Every fault planted

The tasks are the nine test tasks named above, with `--no-build-cache --continue`. "Green" means every executed test passed with the fault in place. Line numbers are at `4a83660`. Paths are shortened to the module and file.

| Fault | Requirement | Where | Change | Result |
|---|---|---|---|---|
| R01 | FX_R04.01 | `client-core` `GameMatch.java:102` | `match.alpha()` → `0` | Green |
| R02 | FX_R04.01 | `client-core` `GameView.java:308` | Shared camera centre without `velocityY · between` | Green |
| R03 | FX_R04.01 | `client-core` `GameScene.java:103` | Duel ship's y not drawn ahead | Green |
| R04 | FX_R04.01 | `client-core` `GameScene.java:53` | Duel shot's y not drawn ahead | Green |
| C36 | FX_R04.01 | `client-core` `GameScene.java:99` | Re-plant: heading not drawn ahead | Caught: `GameViewTest.betweenStepsATurningShipIsDrawnTurnedFurther` |
| D01 | FX_R19.05 | `client-core` `ClientTuning.java:115–120` | Simulation ranges not checked at start | Green (N1) |
| D02 | FX_R19.05 | `sim` `LevelRules.java:135–137` | Tuning value dropped from the message | Green (N1) |
| D03 | FX_R19.05 | `client-core` `GameData.java:45–46` | Cannon read as `data/ships/fighter.json` | Green |
| D04 | FX_R19.05 | `client-core` `GameData.java:48` | Rule sets read as `data/rules` | Green |
| D05 | FX_R19.05 | `client-core` `GameData.java:75` | Sounds read as `sounds` | Green |
| K01 | FX_R03.01 | `sim` `Ships.java:205` | Energy 100 on refill | Green |
| K02 | FX_R03.01 | `sim` `Ships.java:206` | Fuel 100 on refill | Green |
| K03 | FX_R03.01 | `sim` `Combat.java:364, 368` | Shield recharges to 50 | Caught: `ShipControlTest.aShipClassFiresItsOwnWeapon…` |
| K04 | FX_R03.01 | `sim` `Ships.java:159` | Mass of the fighter in collisions | Caught: `DamageTest.shipsBounceApartByMassAndTheHeavyOneIsMovedLess` |
| S02 | FX_R03.01 | `sim` `Ships.java:203` | Re-plant: hull 100 on refill | Caught: `ShipControlTest.aShipClassFiresItsOwnWeapon…` |
| B01 | FX_R04.14 | `sim` `SlingPassages.java:72–73` | Entry speed not against the body | Green (N2) |
| B02 | FX_R04.14 | `format` `LevelChecks.java:63` | Bonus up to 1.0 accepted | Caught: `FormatsTest.aSlingshotBonusOutsideZeroToAHalfIsRejected` |
| B03 | FX_R04.14 | `format` `LevelV1ToV2.java:30` | Version 1 bodies get 0.1 | Caught: `FormatsTest.aLevelWrittenInVersionOneIsRead…` |
| S11 | FX_R06.04.10 | `sim` `Abilities.java:76` | Re-plant: brake at 200 e/s² | Caught: `AbilityTest.theBrakePushesWithTheShipsOwnEngine` |
| BR6 | FX_R06.04.10 | `sim` `Abilities.java:44` | Brake stays on once pressed | Green (N3) |
| S12 | FX_R06.09 | `sim` `Shots.java:47` | Re-plant: owner not moved | Caught: `CannonTest.aShotKeepsItsOwnerWhenAnotherShotEndsBeforeIt` |
| O01 | FX_R06.09 | `client-core` `GameFlow.java:481` | Results rows labelled by slot | Green |
| M01 | FX_R13.01 | `session` `MatchStats.java:91–94` | Last fuel kept only when it falls | Green |
| M02 | FX_R13.01 | `client-core` `GameMatch.java:68` | Statistics not given the steps | Green |
| S13 | FX_R13.01 | `session` `MatchStats.java:62` | Re-plant: a ram is a hit | Caught: `DuelSessionTest.aRamIsNoHitAndAShipThatDestroysItselfMakesNoKill` |
| G01 | FX_R02.14 | `client-core` `InputMapper.java:218` | Stick down every frame | Green |
| G02 | FX_R02.14 | `client-core` `InputMapper.java:221` | Stick right every frame | Green |
| C03 | FX_R02.14 | `client-core` `InputMapper.java:215` | Re-plant: stick up every frame | Caught: `InputMapperTest.aGamepadsBackButtonHeldDownPausesOnce` |
| Z11 | FX_R08.11 | `client-core` `GameView.java:190` | Hand zoom only with auto zoom on | Green |
| C14 | FX_R08.11 | `client-core` `GameView.java:281` | Re-plant: shared camera ignores own zoom | Caught: `GameViewTest.zoomingOutByHandWidensTheSharedCameraToo` |
| C19 | FX_R08.16 | `client-core` `GameView.java:198` | Re-plant: firing read by slot | Caught: `GameViewTest.theZoomAndFireKeysActOnTheSlotTheirPlayerFlies` |
| E01 | FX_R16.05 | `desktop` `Game.java:120` | `Gdx.app.exit()` deleted | Green |
| E02 | FX_R16.05 | `client-core` `GameFlow.java:368` | Esc while rebinding binds Escape | Green (N5) |
| C09 | FX_R16.05 | `client-core` `GameFlow.java:340` | Re-plant: Esc in the key tester does nothing | Caught: `GameSessionTest.escapeGoesBackFromEveryMenu…` |
| C43 | FX_R15.01 | `client-core` `AudioDirector.java:321` | Re-plant: never looped | Caught: `AudioTest.theEngineLoopsWithoutABreak…` |
| C46 | FX_R15.01 | `client-gdx` `GdxAudio.java:49` | Re-plant: `setPitch` deleted | Caught: `GdxAudioTest.everySoundIsLoadedOnce…` |
| A01 | FX_R15.03 | `client-core` `GameView.java:244` | Split-pane listeners at ship 0 | Green |
| C44 | FX_R15.03 | `client-core` `AudioDirector.java:280` | Re-plant: distance along x only | Caught: `AudioTest.aSoundFarAboveOrBelowTheCameraIsQuieterToo` |
| D1 | FX_R15.08 | `desktop` `DesktopLauncher.java:32` | Re-plant: 16 sources | Caught: `DesktopLauncherTest.theWindowHasMoreSoundSourcesThanTheGameHasVoices` |
| V01 | FX_R15.08 | `desktop` `Game.java:184` | `audio.dispose()` deleted | Green (N8) |
| C49 | FX_R15.09 | `client-core` `AudioDirector.java:221` | Re-plant: engine error at TRACE | Caught: `AudioTest.anEngineThatCannotBeChangedIsLoggedAsAnError`, `ArchitectureTest.noCatchBlockInTheProgramSwallowsItsError` |
| L15 | FX_R15.09 | `client-core` `AudioDirector.java:354` | Only the first failing sound logged | Green |
| W01 | FX_R08.10 | `client-core` `GameScene.java:113–117` | Duel arrow points backwards | Green |
| P01 | FX_R18.24 | `client-core` `Blasts.java:96–97` | Front centre cast to `float` | Green |
| P02 | FX_R18.24 | `client-core` `SceneBuilder.java:259–260` | Predicted path cast to `float` | Caught: `GameViewTest.farFromTheOriginADuelIsDrawnExactlyAsNearIt` |
| X01 | FX_R18.03 | `format` `build.gradle.kts`, `JsonCodec.java` | jlayer used in `format` | Green |
| A4 | FX_R18.03 | `client-core` `build.gradle.kts`, `GameData.java` | Re-plant: jlayer used in `client-core` | Caught: `ArchitectureTest.theBotTheMatchAndTheClientLogicUseNoLibraryFromOutsideTheGame` |
| A1 | FX_R18.10 | `desktop` `SettingsFile.java:36` | Re-plant: TRACE without the error | Caught: `ArchitectureTest.noCatchBlockInTheProgramSwallowsItsError` |
| L01 | FX_R18.10 | `desktop` `SettingsFile.java:36` | DEBUG, no error, "throw" in the message | Green (N9) |
| P15a | FX_R15.01 | Probe, deleted | 32 shots in one frame | Both engines stopped (N7) |
| P16a | FX_R16.05 | Probe, deleted | Esc on the results screen | Nothing happens (N6) |
| P19a–h | FX_R19.05 | Probe, deleted | Eight broken data files | Messages as quoted in finding 2 and N1 |

The clone was clean after the last fault and after the probes. Nothing was written to the repository except this file.
