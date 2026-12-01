# Chapters FX_R15, R16, R19

Audited at commit `c8a08f5` in my own clone (`scratchpad/audit/clone-6`). Method: `.claude/agents/kravrevisor.md`. I read every requirement in the three chapters, the tests tagged with them (`docs/krav/matris.md`), the code and data they rest on, the W1–W3 scope documents, the W3 gate report, the earlier W3 audit (`docs/waves/W3/krav.md`) and the playtest protocol. Every planted fault was put in on its own, run with the narrowest test task, and undone with `git checkout -- .`. Runs were `./gradlew :client-core:test` (113 tests), `:format:test` (30), `:archtest:test`, `:client-gdx:test`, `:desktop:test`. For three faults I also ran `:client-gdx:renderTest` with the display awake. I did not run `quick` or `check` as a whole.

Totals: 37 requirements. 12 are `klar`: 5 shown, 7 partly shown, 0 not shown. 11 are `pågår` and 14 `planerad`. None is `struken`.

## Requirements

| ID | Prio | Wave | Status | Verdict | Evidence |
|---|---|---|---|---|---|
| FX_R15.01 | Ska | W3 | klar | **partly shown** | `AudioTest.everyShipHasAnEngineThatFollowsTheThrottleAndIsTheDeepestSound` checks: one engine per ship, louder and higher with the throttle, a looping file, and a 55 Hz base frequency below every other *parameter file*. "Deepest" is never checked on the pitch the engine is actually played at. **Fault:** `AudioDirector.java:208`, engine pitch `0.8 + 0.5*throttle` → `0.8 + 2.5*throttle` (about 180 Hz at full throttle, above contact, hull hit and explosion): **not caught** (`:client-core:test`, 113/113 green). "Uninterrupted" is not tested either: the engine has the lowest priority (4, `engine.json`), so it is the first voice to go when all 32 are taken (F1 in the protocol). |
| FX_R15.02 | Ska | W3 | pågår | built: 11 event sounds; missing: pickup, refuelling, homing, more explosion sizes. Matches `omfang.md` | `everyEventHasASoundOfItsOwn` (events → sounds; the wav files are all different), `aHullOrATankRunningLowIsWarnedOfOnce`. Probe: `AudioDirector.java:179`, `fuel < WARN_FUEL` → `fuel < -WARN_FUEL` (the low-fuel warning never sounds): **not caught**. The test name says "or a tank", but it checks only the hull. |
| FX_R15.03 | Ska | W3 | klar | **partly shown** | `soundsArePlacedLeftOrRightAndAreQuieterFarFromTheCamera` tests the static functions `pan`/`reach` through `AudioDirectorProbe`. No test checks that a sound played by the director uses them. **Faults:** `AudioDirector.java:246`, `pan(x, y, listeners)` → `0` (every event sound centred): **not caught**. Same line, `start(sound, reach, …)` → `start(sound, 1, …)` (no fade with distance): **not caught**. |
| FX_R15.04 | Bör | W9 | planerad | not started | No gravity sound in `AudioDirector` or `Sound`. |
| FX_R15.05 | Bör | W9 | planerad | not started | `SimEvent.Exploded` is ignored by `AudioDirector.update` (the `default` case). |
| FX_R15.06 | Bör | W9 | planerad | not started | No music. Only hooks exist: the `music` category in `SoundDef` and `volumeMusic` in the settings. |
| FX_R15.07 | Ska | W3 | pågår | built: volumes for everything, effects, music and interface; the music has nothing to act on. Matches `omfang.md` | `effectsAndInterfaceHaveVolumesOfTheirOwn`, `theVolumeOfEverythingScalesEverySound`. Tags fine. |
| FX_R15.08 | Ska | W3 | klar | **partly shown** | `thirtyTwoSoundsPlayAtOnceAndTheLeastImportantGivesWay`: 32 voices, and an explosion replaces a shot. But all 32 voices are shots of the same priority, so *which* voice gives way is never tested. **Fault:** `AudioDirector.java:311`, `voice.priority < least.priority` → `>` (the *most* important voice is picked, and a hull hit is then dropped while an explosion plays): **not caught** (`:client-core:test`). "Not loaded or created in the game loop", and freeing the libGDX sounds, rest on reading `GdxAudio`. **Fault:** `GdxAudio.java:29`, `sounds.get(sound)` → `Gdx.audio.newSound(…)` on every play: **not caught** (`:client-gdx:test :desktop:test :archtest:test`). Data matches the prose: 48 sources (`DesktopLauncher.java:36`), `VOICES = 32`. |
| FX_R15.09 | Ska | W3 | klar | **partly shown** | `aFailingSoundIsLoggedAndTheGameGoesOn` (a throw: logged once at ERROR, other sounds still play) and `aSoundTheSystemRefusesWithoutThrowingIsLoggedToo` (−1 is logged, but the level is not checked). **Fault:** `AudioDirector.java:357`, `Level.ERROR` → `Level.TRACE` for a refused sound (hidden by the default log setup): **not caught**. A failure from `port.change` (the engine) or `port.stop` is never tested. |
| FX_R15.10 | Bör | W3 | klar | **partly shown** | `everySoundIsAFileMadeFromItsParameterFile` checks that each wav exists and equals its synthesised bytes. That the game *plays those files*, so that replacing one changes the sound, rests on reading `GdxAudio`. **Fault:** `GdxAudio.java:23`, every sound loaded from `sounds/engine.wav`: **not caught** (`:client-gdx:test :desktop:test`). The smoke run only counts sounds started (`SmokeRun.java:153`), so it would not catch it either (read, not run). |
| FX_R15.11 | Ska | W3 | pågår | built: the effects come from parameter files; missing: music (W9). Matches `omfang.md` | Same test as FX_R15.10. Tag fine. |
| FX_R15.12 | Ska | W3 | pågår | built: `docs/material.md` lists all 41 files under `assets/` plus the font; missing: the font's licence. Matches `omfang.md`, but see finding 13 on scope | `theInventoryListsEveryFileTheGameShipsWith` checks only that each file name is in the list, not its source or licence. Font, checked: libGDX 1.14.2 `BitmapFont.java` (sources jar) says "the default 15pt Liberation Sans font"; `lsans-15.fnt` header `face="LSans"`; no font licence text in the jar or the sources jar; the POM gives Apache 2.0 for the library. |
| FX_R16.01 | Ska | W3 | klar | shown (W3 scope) | `GameViewTest`: `theHeadsUpDisplayShows…`, `…AsItChanges` (hull, shield, energy after hits; "Kanon (energi)" from the file), `…FuelBurntAndTheLivesLost`. **Fault P18c re-run:** `GameView.java:406`, lives always 3: **caught** by `theDisplayShowsTheFuelBurntAndTheLivesLost`. **Fault:** `GameView.java:404`, speed × 0: green in `client-core`; **caught** only by `GameRenderTest.aSharedDuelShowsBothPlayersInTheirColoursInOnePane` (1,662 pixels), which is tagged FX_R08.12/FX_R14.19, not FX_R16.01. The test that is tagged, `aSplitDuel…`, stayed green. Weapon "with ammunition" and "current goal" are a precision the customer has not accepted (see finding 14). |
| FX_R16.02 | Ska | W2 | klar | shown | `LabSessionTest.theFlightAidShows…`, `theArrowsAreAsLongAsTheSpeedAndThePullAreLarge` (two arrows, lengths 0.2 px per e/s and 0.6 px per e/s², up and down signs). **Fault:** `SceneBuilder.java:273`, the arrows mirrored left–right: green in `client-core`; **caught** by `FlightLabRenderTest` (lab.png, lab-wide.png, lab-screen.png), whose tests are tagged FX_R18.06 (one also FX_R16.11). Wrong tag: `GameViewTest.thePredictedPathIsDrawnUnderModernRulesAndNeverUnderClassic` is tagged FX_R16.02 but tests the path (FX_R16.03). The arrows exist only in the flight lab, not in a duel. |
| FX_R16.03 | Ska | W2 | pågår | built, apparently complete; status and tag out of date | The W2 `omfang.md` line 37 leaves "the rule set decides whether it is allowed" to W3. That is built (`GameView.java:96`; `modern.json` `predictedPath: true`, `klassisk.json` `false`) and tested by `GameViewTest.thePredictedPathIs…`, but that test is tagged FX_R16.02 and FX_R09.14, not FX_R16.03. Neither the W3 `omfang.md` nor the gate report mentions FX_R16.03. |
| FX_R16.04 | Ska | W3 | pågår | built: main menu (plus `Flyglabb`), mode, level, rules, equipment, pause, results; missing: choosing a ship. Matches `omfang.md` | `GameSessionTest.theMenusLead…`, `GameRenderTest.theMainMenuAndTheDuelSetup…`. |
| FX_R16.05 | Ska | W3 | klar | **partly shown** | `escapePausesAndWhilePausedNoGameTimePasses` (Esc pauses and resumes); Esc out of the controls and settings menus is exercised in `theSettingsChange…` (tagged FX_R16.06); quitting from the main menu sets `quitRequested`. **Fault:** `GameFlow.java:333`, `case SETUP -> go(State.MAIN)` → `case SETUP -> {}` (Esc in the duel setup does nothing): **not caught**. Esc on the results screen does nothing (`GameFlow.back` has no case for it; earlier N8). `Gdx.app.exit()` (`Game.java:120`) is read, not run. |
| FX_R16.06 | Ska | W3 | pågår | built: fullscreen, vsync, effects, the four volumes, controls, flight aid, text size; missing: resolution, language. Mostly matches `omfang.md` | The `Ljud: musik` row has no effect yet; `omfang.md` notes the music only under FX_R15.07. The `Språk` row can be chosen but does nothing (`SettingsEditor.java:56, 99`). |
| FX_R16.07 | Ska | W1 | pågår | waiting for the human check | `docs/waves/W1/grindrapport.md` line 169: question 7 (fullscreen) unanswered. Code keeps the display's own mode (`Window.java:24`, read). Consistent. |
| FX_R16.08 | Bör | W7 | planerad | not started | No map view. |
| FX_R16.09 | Ska | W5 | planerad | not started | Every text is in Java (`GameFlow`, `SettingsEditor`, `GameView`, `LabHud`); there is only a `language` field ("sv"). The customer has asked for English (gate report, open point 3). |
| FX_R16.10 | Bör | W9 | planerad | not started | No colour choices, flash reduction, or hold/toggle option. |
| FX_R16.11 | Ska | W1 | klar | shown | `ControlsAndPanelTest` (48 rows, 5 % steps, readout), `LabSessionTest`. **Fault:** `LabHud.java:56–57`, free-object and body counts swapped: green in `ControlsAndPanelTest` (both are 1 there); **caught** by `LabSessionTest.stepTimeIsMeasuredAndTheMeasurementsAreLoggedEveryTenSeconds` (tagged FX_R18.16 only). **Fault:** `LabHud.java:58`, particle count × 0: green in `client-core`; **caught** by `FlightLabRenderTest.theLabScreenWithMeasurementsAndPanelMatchesItsReference` (tagged FX_R16.11). |
| FX_R16.12 | Bör | W10 | planerad | not started | — |
| FX_R16.13 | Kan | W9 | planerad | not started | The text has no verb ("En förevisning … samt eftertexter."); its meaning is clear enough. |
| FX_R16.14 | Bör | W3 | klar | shown (logic) | `GameSessionTest.theKeyTesterListsTheKeysHeldTogether` (exact line), `InputMapperTest.theKeyTesterSeesEveryKeyHeldAtOnce`. **Fault:** `InputMapper.java:178`, released keys stay held: **caught** by both tests (and nine others). What the hardware can hold is the human check T1. |
| FX_R16.15 | Bör | W3 | pågår | built: `textScale` setting used by the painters (read); no test; waiting for T3. Matches `omfang.md` | — |
| FX_R19.01 | Ska | W9 | planerad | not started | Note: today's caps are below the stress level: `SimConstants.MAX_SHOTS = 1024` and `MAX_FREE_BODIES = 400`, against "2 000 lätta föremål". `MAX_RINGS = 8` and the 20,000-particle cap (`GameView.java:37`) match. |
| FX_R19.02 | Ska | W4 | planerad | not started | The step time is measured (FX_R18.16); there is no stress level. |
| FX_R19.03 | Ska | W1 | pågår | built per a precision the customer has not answered (W1 `omfang.md` line 38) | Tags fine. |
| FX_R19.04 | Bör | W5 | planerad | not started | Not measured. |
| FX_R19.05 | Ska | W1 | klar | **partly shown; contradicted on one path (blocker)** | Many `FormatsTest`, `LabSessionTest` and `GameSessionTest` cases. **Probe** (temporary test, deleted): the game opened with a `data/tuning.json` that lacks `exhaust.life` shows the main menu as normal; starting a duel then throws `FormatException: tuning: missing tuning value 'exhaust.life'` out of `GameSession.frame`. Nothing catches it in `GameFlow` or `Game.render`, and libGDX re-throws (`Lwjgl3Application` line 155), so the window program ends through `DesktopLauncher.java:51–59`. **Fault:** `DataChecks.java:163`, the sound `priority` check always passes: **not caught** (`:format:test :client-core:test`, 143 green). No test reads a broken sound file. |
| FX_R19.06 | Ska | W1 | pågår | flight lab: logged once and shown, Esc to the menu. Duel: no error handling. The remainder is not recorded | The W1 `omfang.md` line 66 leaves "Tillbaka till menyn" to W3. There is no `catch` in `GameFlow`, `GameMatch`, `GameSession.frame` or `Game.render`, so any error in a duel ends the program (see the probe above). The W3 `omfang.md` and the gate report do not mention FX_R19.06. |
| FX_R19.07 | Ska | W1 | klar | shown | `ArchitectureTest.nothingInTheGameUsesTheNetwork` and the planted-violation test. **Fault:** `SettingsFile.java:27`, uses `java.net.URI.create(…)`: **caught** ("Method SettingsFile.path() calls method java.net.URI.create"). This is a static check of the game's own code, standing in for "plays offline". |
| FX_R19.08 | Ska | W9 | planerad | not started | No jlink/jpackage set-up in the build. |
| FX_R19.09 | Ska | W5 | planerad | partly built already | The settings are kept in `~/.fysix2/settings.json` (`SettingsFile.java:27`). There are no profiles, records, progress or custom levels yet. |
| FX_R19.10 | Ska | W5 | planerad | partly built already; today's behaviour runs against it | A broken settings file is logged at WARNING and the shipped defaults are used (`SettingsFile.java:35–40`). It is not saved aside, and the player is not told. The next save from the settings menu overwrites it (`SettingsFile.java:47`), so the broken file is lost. |

## Findings

1. **Blocker: FX_R19.05 (klar). A faulty tuning file crashes the game when a duel starts.**
   - **What and where:**
     - `GameData` (`GameData.java:40–72`) checks levels, rules, ships and sounds when the game opens. It never checks the client's tuning values.
     - `ClientTuning`'s constructor (`ClientTuning.java:95–115`) reads them only when `GameView` is built, in `GameFlow.startMatch` (`GameFlow.java:358`).
     - A `tuning.json` without `exhaust.life` (or any other client value) opens the main menu as usual. Choosing `Starta` then throws `FormatException: tuning: missing tuning value 'exhaust.life'`.
     - Nothing in `GameFlow` or `Game.render` catches it. `Lwjgl3Application` re-throws it, and `DesktopLauncher` logs "Programmet stannade på ett fel. Om fönstret aldrig öppnades: är skärmen i viloläge?" and exits with 1.
     - The message names `tuning`, not the file `data/tuning.json` (`TuningSet.java:31`).
     - The flight lab handles the same file correctly through `LabFiles` (`aTuningFileWithAnUnusedOrMissingValue…`). In the game, an unused value is accepted silently, and so is an out-of-range client value; I read the latter, I did not run it.
   - **Why it matters:** the requirement says a faulty data file gives a message naming file and field, "not a crash". `GameData`'s own comment (lines 51–53) promises that such problems are found at open, not when a duel starts.
   - **How I found it:** reading, then a temporary probe test against `GameSession` with the shipped files and one changed tuning file. Its output: menu "Fysix 2", then the exception on `Starta`. The probe is deleted.

2. **Flaw: FX_R19.05 (klar) is only partly shown for sound files.**
   - **What and where:** the range checks in `DataChecks.sound` (`DataChecks.java:158–189`) have no test. No test anywhere reads a broken `sounds/*.json`.
   - **Planted fault:** `DataChecks.java:163`, `&&` → `||` (any priority accepted). It passed `:format:test :client-core:test`.
   - **Also:** `README.md` line 26 gives "ljudparametrar som datafiler" with "Testerna i `format`" as proof, but `format` has no sound test at all. It is a document claim without that proof.

3. **Flaw: FX_R15.08 (klar) is partly shown.**
   - **Priority order:** in the test, every voice has the same priority, so the order is never exercised.
     - The planted fault `AudioDirector.java:311` `<` → `>` passed. With it, a hull hit would be dropped while 31 shots and an explosion play, instead of replacing a shot.
     - Suggested test: fill the voices with mixed priorities and check that the lowest one is stopped.
   - **No loading in the game loop, and freeing:** these rest on `GdxAudio` alone, which no test runs. The planted fault (load a new `Sound` on every `play`, `GdxAudio.java:29`) passed every unit-test task.

4. **Flaw: FX_R15.03 (klar) is partly shown.**
   - **What and where:** the test calls `AudioDirector.reach`/`pan` directly. Nothing checks that `at()` and `engines()` use them.
   - **Planted faults:** two faults on `AudioDirector.java:246` passed `:client-core:test`, one with the pan always centred, one with no fade.
   - **Suggested test:** play a `Fired` event at x = ±500 with a `Recorder`, and check the recorded `pan` and `volume`.

5. **Flaw: FX_R15.01 (klar) is partly shown.**
   - **"Deepest":** this is checked on the parameter files, not on the engine as played.
     - The pitch can rise to 1.6 (afterburner), which is 88 Hz. That is above the explosion's tail of 60 Hz (`explosion.json` `frequencyEnd`).
     - A far larger slope (the planted fault at `AudioDirector.java:208`) passed.
     - `docs/adr/0032` line 15 says "inget annat ljud går så lågt", which holds only for the base frequency.
   - **"Uninterrupted":** this is not tested. The engine has the lowest priority, so it is the first voice dropped under load (the protocol's F1 measured four engines going silent).

6. **Flaw: FX_R15.10 (klar) is partly shown.**
   - **What:** that the game plays the files under `sounds/`, so that they can be replaced, is shown by no test.
   - **Planted fault:** `GdxAudio.java:23`, every sound loaded from `engine.wav`. No task caught it.
   - **Also:** a replaced or broken wav makes `GdxAudio`'s constructor throw in `Game.create`, and the program exits with the "is the display asleep?" message (`DesktopLauncher.java:54–58`). I read this; I did not run it.

7. **Flaw: FX_R15.09 (klar) is partly shown.**
   - **What:** for a sound the system refuses, the test checks only that a line mentions the sound, not its level.
   - **Planted fault:** logging it at TRACE (`AudioDirector.java:357`) passed. Under the default logging setup, a TRACE line is not shown at all.
   - **Also untested:** failures in `change` and `stop`.

8. **Flaw: FX_R16.05 (klar) is partly shown.**
   - **What:** Esc from the duel setup back to the main menu is not tested.
   - **Planted fault:** `GameFlow.java:333`, the setup's back case emptied. It passed.
   - **Also:**
     - Esc on the results screen does nothing (the earlier audit's N8, still open).
     - Quitting reaches `Gdx.app.exit()` only by reading `Game.java:119–121`.

9. **Flaw: wrong tag, and FX_R16.03 left `pågår`.**
   - **The tag:** `GameViewTest.thePredictedPathIsDrawnUnderModernRulesAndNeverUnderClassic` (`GameViewTest.java:270`) is tagged FX_R16.02 (the arrows). It tests only the predicted path, which is FX_R16.03.
   - **The status:** FX_R16.03's remainder, "the rule set decides", was due in W3 (W2 `omfang.md` line 37). It is built and tested by that test, yet the requirement is still `pågår`, and no W3 document mentions it.
   - **Why it matters:** the matrix credits FX_R16.02 with a test that does not show it, and keeps FX_R16.03 open without a stated remainder.

10. **Flaw: FX_R19.06 (`pågår`) has a remainder that no document carries.**
    - **What:** the W1 `omfang.md` line 66 put "Tillbaka till menyn" in W3. In a duel, nothing catches an error: no `catch` in `GameFlow`, `GameMatch`, `GameSession.frame` or `Game.render`. An error therefore ends the program, as finding 1 shows.
    - **Where it is missing:** the W3 `omfang.md` and the gate report do not list FX_R19.06.
    - **The tagged tests:** they cover only the flight lab, and that much is accurate.

11. **Flaw: a test name claims more than the test shows (FX_R15.02, `pågår`).**
    - **What:** `aHullOrATankRunningLowIsWarnedOfOnce` (`AudioTest.java:248`) checks only the hull.
    - **Planted fault:** the low-fuel warning switched off (`AudioDirector.java:179`). It passed.

12. **Note: images catch some faults under other requirements' tags.**
    - **The faults:**
      - The HUD speed (FX_R16.01) is caught only by `GameRenderTest.aSharedDuel…`, tagged FX_R08.12/FX_R14.19.
      - The arrows' left–right direction (FX_R16.02) is caught only by `FlightLabRenderTest` lab images, tagged FX_R18.06.
      - The object counts (FX_R16.11) are caught by `LabSessionTest.stepTimeIsMeasured…`, tagged FX_R18.16.
    - **Why it matters:** a new reference image approved for another reason would hide them. A logic assertion would be sturdier: for example, read `Fart <n>` in the HUD after the afterburner, and check the arrow's x sign while the ship moves sideways.

13. **Note: the inventory's scope is narrower than FX_R15.12's text (`pågår`).**
    - **What:** `docs/material.md` line 3 limits the list to what the game ships with. The requirement says "Projektet ska ha en förteckning över allt … material".
    - **Not listed:** the 12 reference images under `client-gdx/src/test/resources/golden/macos-aarch64/`, which contain renderings of the libGDX font, and the probe resources.
    - **The test:** it checks only that each file name appears (`AudioTest.java:406–418`), not that source and licence are filled in.
    - **The font's licence:** still unknown.
      - libGDX's source names the font Liberation Sans.
      - Liberation Sans is GPLv2 with a font exception before version 2, and SIL OFL 1.1 from version 2 on.
      - Which version libGDX's bitmap came from is not recorded anywhere I could find.
    - **For the customer:** whether test images count as project material.

14. **Note: the FX_R16.01 interpretation is not accepted.**
    - **What:** the HUD shows the weapon's name with "(energi)", not an ammunition count, and the goal is the fixed text "Mål: sista skepp kvar" (`GameView.java:382, 406`).
    - **Status:** both are listed as precisions for the customer in the W3 `omfang.md` ("I HUD kommer vapnets namn ur datan; målet är fast text för Duell"). The gate is not signed, so they are unaccepted.

15. **Note: chapter 15's prose and FX_R15.03.** The prose says "dämpning" means lower volume *and pitch*. The distance fade lowers only the volume: the pitch stays at 1 in `at()` (`AudioDirector.java:246`).

16. **Note: tuning values for sound are written as numbers in code.**
    - **What:** `QUIET_CONTACT = 20`, `LANDING_AGAIN = 1`, `WARN_HULL = 30`, `WARN_FUEL = 20`, and the engine curve 0.25/0.75/0.8/0.5/0.3 (`AudioDirector.java:31–42, 206–208`) are all in code.
    - **Why it matters:** CLAUDE.md says "Avstämningsvärden i datafiler, aldrig som tal i koden". It overlaps the architecture guard's N16.

17. **Note: FX_R16.02 exists only in the flight lab.** A duel has no speed or gravity arrows, and no setting for them. "ska kunna visa" is met by the lab; whether the duel needs them is for the customer.

18. **Note: FX_R16.06's music volume.** `Ljud: musik` has no effect until W9. The FX_R16.06 row in `omfang.md` does not say so, though "Varje inställning ska ha verkan" is part of the requirement.

19. **Note: FX_R19.01/FX_R19.02 (planned) clash with today's caps.** `MAX_SHOTS = 1024` and `MAX_FREE_BODIES = 400` (`SimConstants.java:13–16`) are below the stress level's 2,000 light objects. W4 must raise or split them.

20. **Note: FX_R19.10 (planned).** Today a broken settings file is overwritten at the next save (`SettingsFile.java:43–52`) rather than saved aside, and the player is not told.

## Not checked

- **Sound as heard:** checked by no one. I cannot hear, so I cannot judge the engine's tone, whether the sounds can be told apart, the left–right placement or the volumes. The W3 playtest (`spelprov-protokoll.md` questions 2–3, T4c) is unanswered: there is no `spelprov-anteckningar.md`.
- **Feel, readability and the window:**
  - I have not seen the game in motion, nor judged whether the text is readable at 150 % (T3) or whether fullscreen keeps the resolution (FX_R16.07).
  - I did not run `./gradlew run` or `:desktop:smoke`.
  - Everything about `Game.java`, `Window.java`, `GdxAudio.java` and `DesktopLauncher.java` is **read, not run**. That includes `Gdx.app.exit()`, a broken wav crashing the program, and the 48 sources.
- **Gamepads and keyboard rollover:** not checked (T1, T2).
- **Render tests:** checked only for three faults: the HUD speed, the mirrored arrows and the particle count. Each time I ran `:client-gdx:renderTest` with the display awake. The other faults I judged on unit tests only, and I say so in each row.
- **Assumed:** the libGDX exception path from `render` to `DesktopLauncher`. I read it in the `gdx-backend-lwjgl3` 1.14.2 sources; I did not run it in a window.
- **The font licence:** not settled (finding 13). I am not able to judge the licence question in law.
- **Windows and Linux:** not checked.
- **Whole suites:** not run, neither `quick` nor `check`.
- **Final state of my clone:** `git status --short` is empty; every fault and the probe test are removed.
