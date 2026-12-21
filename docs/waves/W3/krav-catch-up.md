# Requirements review of the catch-up after the audit of 2026-12-01

Reviewer: `kravrevisor` (an agent, not a person). Date: 2026-12-01. Commit reviewed: `5257b6d`. Written in English at the customer's request.

**Scope.** The 33 requirements that the catch-up commits `b43730f`, `c5c73c1`, `7e2ec9d`, `4540cc8`, `38af1e5`, `fc0cd57` and `5257b6d` set back from `pågår` to `klar`, after `docs/krav/audit-2026-12-01.md` had moved them to `pågår`. Also README "Det här fungerar" and the matrix section of `docs/waves/W3/grindrapport.md`.

**In short.** 14 shown, 19 partly shown, 0 not shown. Two of the 19 are **blockers**: the code at `5257b6d` contradicts part of the requirement (FX_R04.01, the shared camera is not smoothed between steps; FX_R19.05, a wrong value in `data/tuning.json` is reported under a level file). The other 17 are flaws: a fault I planted in what the requirement names passed every test. README claims more than is shown in four places.

## How I checked

- **My own clone** of `5257b6d`, restored with `git checkout -- .` after every fault. I ran only narrow test tasks (`:sim:test`, `:client-core:test` and so on), never `quick` or `check`, as asked. Every result below is from the Gradle console of that run; a task marked `FROM-CACHE` or `UP-TO-DATE` was not counted as a run of the fault.
- **Read** each requirement's text in `docs/krav/krav.yaml`, the tests tagged with it in `docs/krav/matris.md`, and the code the tests exercise.
- **Planted 68 faults that compile** (two more did not compile under ErrorProne and are not counted; each was replaced or dropped). 62 are my own; 6 are the audit's, re-planted to check the builder's claim that the new tests catch them. 34 faults were caught, 34 passed every test.
- **Two probe tests** in the clone, deleted afterwards: one measures the shared camera between steps, one opens the game with an out-of-range simulation value in `data/tuning.json`.
- **`./gradlew kravCheck`** in the clone: green. Between `b1aba2f` and `5257b6d` the only change to `krav.yaml` is 33 lines `status: pågår` → `status: klar`; no text changed, so no test cites a changed text.
- **Rule for the verdict.** *Partly shown*: a single, realistic fault in something the requirement names (a property, a player, a menu, a sound's side or distance) passes every test, or the code contradicts a part. *Notering* only: the fault hits a detail inside a part that is otherwise tested (a boundary's last tenth, a polygon's closing edge).

## Verdicts

| ID | Wave | Verdict | My faults caught | Faults that passed every test, or probe |
|---|---|---|---|---|
| FX_R19.05 | W1 | Partly shown, **blocker** | Audit's fault (client values not checked) | Probe P2: an out-of-range simulation value in `data/tuning.json` is reported as `levels/tvillingarna.json: …` (finding 2) |
| FX_R02.02 | W1 | Shown | S01 | – |
| FX_R03.01 | W3 | Partly shown | – | S02, S03, S04 (finding 3) |
| FX_R04.02 | W1 | Shown | S05 | – |
| FX_R04.05 | W1 | Shown | – | S06, a boundary detail (N1) |
| FX_R04.14 | W2 | Partly shown | – | S07 (finding 4) |
| FX_R04.27 | W2 | Shown | S08 | – |
| FX_R06.02 | W3 | Shown | S09, S10 | – (N3 on tags) |
| FX_R06.04.10 | W3 | Partly shown | – | S11 (finding 5) |
| FX_R06.09 | W3 | Partly shown | – | S12 (finding 6) |
| FX_R02.07 | W3 | Shown | C52, C53 | – |
| FX_R02.14 | W3 | Partly shown | S15 | C02, C03 (finding 7) |
| FX_R02.15 | W2 | Shown | Audit's fault | C06, a setting owned by FX_R16.06 (N5) |
| FX_R08.11 | W3 | Partly shown | C15 | C13, C14 (finding 8) |
| FX_R08.12 | W3 | Shown | C16, C17 | – |
| FX_R16.05 | W3 | Partly shown | C08, C10 | C09 (finding 9) |
| FX_R09.04 | W3 | Shown | C11, audit's fault | – |
| FX_R09.10 | W3 | Shown | C12 | – (N4 on `standardFor`) |
| FX_R13.01 | W3 | Partly shown | – | S13, S14 (finding 10) |
| FX_R15.01 | W3 | Partly shown | C41, C42 | C43, C46 (finding 11) |
| FX_R15.03 | W3 | Partly shown | – | C40b, C44, C47, C48 (finding 12) |
| FX_R15.08 | W3 | Partly shown | C45, audit's fault | D1 (finding 13) |
| FX_R15.09 | W3 | Partly shown | C50 (caught by `archtest`) | C49 (finding 14) |
| FX_R15.10 | W3 | Shown | C51 | – |
| FX_R04.01 | W1 | Partly shown, **blocker** | C37 | Probe P1, the code (finding 1); C36 |
| FX_R08.05 | W2 | Shown | – | C22, a geometry detail (N2) |
| FX_R08.08 | W2 | Shown | C24 | – |
| FX_R08.10 | W2 | Partly shown | – | C27, C28 (finding 15) |
| FX_R14.07 | W1 | Shown | C29, C30, C54 | – |
| FX_R18.24 | W1 | Partly shown | C34 | C31, C32, C33 (finding 16) |
| FX_R18.03 | W0 | Partly shown | A3, audit's fault (ImageIO) | A4 (finding 17) |
| FX_R18.10 | W1 | Partly shown | C50 | A1 (finding 18); A2 (N6) |
| FX_R08.16 | W3 | Partly shown | Audit's fault (shared camera not slowed) | C19 (finding 8) |

**By wave.** W0: 0 shown, 1 partly. W1: 4 shown, 4 partly. W2: 4 shown, 2 partly. W3: 6 shown, 12 partly.

**The audit's faults.** I re-planted six of them: FX_R02.15 (retro aims forwards), FX_R09.04 (`lives[slot]`), FX_R15.08 (priority reversed), FX_R18.03 (`ImageIO` in `Starfield`), FX_R19.05 (`ClientTuning.check` removed from `GameData`) and FX_R08.16 (shared camera not slowed). Each was caught by the new test the builder names. The builder's claim holds for these six. I did not re-plant the other 27.

## Findings

### Blockers

**1. FX_R04.01: the shared camera is not smoothed between steps.** *Hinder.*
- **What:** in a duel's shared pane the camera's centre is the middle of the ships at the last step, without `alpha`. The ships are drawn ahead by `velocity · alpha/120`, but the camera, and so every wall, body and star, moves only once per step.
- **Where:** `client-core/.../internal/GameView.java:324` (`sharedCentre(view)` in `panes`, no `alpha`); compare `Camera.follow(state, alpha, …)` for split panes a few lines further down.
- **Probe P1, run:** two ships 600 e apart flying right side by side at 201.7 e/s, one shared pane. Ship 1's nose on screen: 380.88 px at `alpha` 0, 381.62 px at `alpha` 0.5, 380.88 px at the next step's `alpha` 0. A smoothed camera would hold it still; here it creeps 0.74 px and jumps back every step. At 60 Hz with two steps per frame `alpha` stays put and nothing shows; at other refresh rates, or with uneven frame times, the world jitters by `speed/120` e per step. How visible that is on a real screen I cannot judge.
- **Also not caught:** C36, the duel's ship heading drawn without `turnRate · ahead` (`GameScene.java:99`). The lab's copy of the same line is tested; the duel's is not.
- **Why it matters:** "utjämnad ritning mellan stegen" is not met in the duel's most common view. The new test `GameViewTest.betweenStepsAShotIsDrawnFurtherAlongItsWay` keeps both ships still, as its own comment says, so the camera's motion never enters it.

**2. FX_R19.05: a wrong simulation value in `data/tuning.json` is reported under a level file.** *Hinder.*
- **What:** probe P2 opens the game with `"gravity.shipFactor" : 3` in `data/tuning.json`. The game does not crash and shows "Spelet kan inte startas", but the line is `levels/tvillingarna.json: cannot be played under Modern: [tuning value 'gravity.shipFactor' must be within 0 to 2 (FX_R04.06): 3.0]`. The field is right; the file is wrong.
- **Where:** `ClientTuning.check` (called at `GameData.java:43`) checks the names of all values but the ranges of the client's values only. The simulation's ranges are first checked in `LevelRules` (`sim/.../LevelRules.java:76`) through `Simulations.check`, and `GameData.java:66` wraps that result under the level's name.
- **Why it matters:** the requirement says the message names file and field. A player who opens `tvillingarna.json` will not find the value. README's W1 row says the same as the requirement (see README below).

### Flaws (partly shown)

**3. FX_R03.01: a class's hull, energy and weapon mount reach only part of the game.**
- **S02**, `sim/.../Ships.java:203`: `refill` sets `hull[i] = 100`. A ship that comes back has hull 100 whatever its class.
- **S03**, `Combat.java:330`: energy recharges up to 100, not up to the class's energy.
- **S04**, `Combat.java:72`: the primary weapon is the match's first weapon, not the one on the ship's first mount.
- Each passed `sim`, `session`, `ai`, `lab` and `client-core`. The new `ShipControlTest.aShipClassUnlikeTheFighterFliesByTheValuesInItsOwnFile` checks the values at the start only, and a mount list that is empty. No test respawns, recharges or mounts anything but the fighter and the cannon. This is the audit's finding again, in other places.

**4. FX_R04.14: the bonus's direction is not shown.**
- **S07**, `SlingPassages.java:85–86`: the bonus pushed straight out from the body, not along the ship's travel. Green in `sim`.
- `SlingBonusTest.java:70` compares the course with and without the bonus within 0.2 rad (11°). A 15 % bonus pushed outward stays inside that.

**5. FX_R06.04.10: the brake's force is not shown to be the ship's engine.**
- **S11**, `Abilities.java:76`: the brake fixed at 200 e/s², the fighter's engine with its fuel. Green. Every brake test flies the fighter, so "motorkraft" is shown for one class only.

**6. FX_R06.09: a shot can change owner.**
- **S12**, `Shots.java:47`: the line `owner[i] = owner[count];` deleted. When a shot ends while a later shot of another ship is in the air, that later shot takes the ended shot's owner; its hit, the kill and its colour then go to the wrong player. Green in `sim`, `session`, `ai`, `lab`, `client-core`.
- The tests have one player firing at a time (`CannonTest.hitsAndTheShipDestroyedAreBookedOnTheSecondPlayerWhenItShoots`, `DuelSessionTest.whenTheSecondPlayerShoots…`). None has both ships' shots in the air together.

**7. FX_R02.14: a held gamepad button or stick repeats every frame.**
- **C02**, `InputMapper.java:208`: the gamepad's confirm counts every frame it is held. Every menu choice repeats at frame rate.
- **C03**, `InputMapper.java:215`: the stick held up moves the menu every frame.
- Both green. The builder's new test covers the gamepad's back button only (`aGamepadsBackButtonHeldDownPausesOnce`); confirm and the stick have the same code shape and no test.

**8. FX_R08.11 and FX_R08.16: a person in a seat after an empty one, and the shared pane.**
- **C13**, `GameView.java:186–187`: the hand-zoom keys read by slot instead of player. Green.
- **C19**, `GameView.java:197`: firing read by slot instead of player. Green.
- In both, player 3 in slot 2 behind an empty seat 2 zooms, and is slowed, by player 2's keys. This is the shape of the audit's FX_R09.04 fault. Every zoom and firing test has players 1 and 2 in slots 1 and 2.
- **C14**, `GameView.java:278`: the shared camera ignores each player's own zoom factor. Zooming out by hand then does nothing in a shared pane. Green. `zoomingByHandChangesThePictureInAPlayersOwnPane` uses split panes; `aKeyZoomsAllTheWayOut…` checks the factor, not the picture.

**9. FX_R16.05: Esc can fail to leave the key tester.**
- **C09**, `GameFlow.java:340`: `KEY_TEST` taken out of `back()`. The key tester has no rows, so Esc is its only way out, and the player is stuck. Green.
- `escapeGoesBackFromEveryMenuAndTheProgramEndsFromTheMainMenu` covers the setup and the settings. The controls menu (C08) and pause (C10) are caught by other tests; the key tester is not.

**10. FX_R13.01: hits and own crashes are not shown apart from rams and self-kills.**
- **S13**, `MatchStats.java:62`: a ship-to-ship ram counted as a hit. Green.
- **S14**, `MatchStats.java:70`: a ship destroyed by its own shot counted as its own kill, not as an own crash. Green.
- Both are also in the results screen. The new test covers top speed in any direction and the full tank of a new ship, which the audit named.

**11. FX_R15.01: the engine's "continuous" and its pitch in the real program are not shown.**
- **C43**, `AudioDirector.java:321`: sounds started without looping. The engine plays once and falls silent, while the director keeps sending it changes. Green.
- **C46**, `client-gdx/.../GdxAudio.java:49`: `setPitch` removed. In the program the engine's tone never follows the throttle. Green in `:client-gdx:test`.
- The audit's fault and C41 and C42 (volume, pitch in the director) are caught.

**12. FX_R15.03: distance and side are shown along x only, and not through the adapter.**
- **C44**, `AudioDirector.java:280`: the distance taken as `|dx|`. A sound far above or below the camera plays at full volume. Green. Every reach and pan test in `AudioTest` puts the sound at `y = 0`.
- **C40b**, `AudioDirector.java:219`: the engine's pan sent as 0 on every update. Green. The new test covers one-shot sounds.
- **C47**, `GdxAudio.java:50`, and **C48**, `GdxAudio.java:30`: libGDX given pan 0 on update and on play. Green. `GdxAudioTest` counts loads and frees, not arguments.

**13. FX_R15.08: nothing shows that the program can play 32 sounds at once.**
- **D1**, `desktop/.../DesktopLauncher.java:36`: `setAudioConfig(48, …)` → `16`. Green in `desktop`, `client-gdx` and `archtest`.
- The smoke run sets its own copy of the value (`SmokeRun.java:68`), so even `:desktop:smoke` would not see it. With 16 sources the director's 32 voices would get "no voice" from libGDX, which is logged.

**14. FX_R15.09: an error while changing a playing sound can be logged out of sight.**
- **C49**, `AudioDirector.java:221`: the engine update's error logged at `TRACE`, without the error. Green in `client-core` and `archtest`.
- The new test asserts `ERROR` for a failed play only. I found no logging configuration in the repository, so `System.Logger` would use the JDK's default (INFO and above). That `TRACE` is then not shown is read, not run.

**15. FX_R08.10: the duel's own ring and smallest size are not tested.**
- **C27**, `GameScene.java:107`: the duel's ring below 6 pixels instead of 12. **C28**, `GameScene.java:123`: the duel's ship never smaller than 3 pixels instead of 6. Both green, the render tests not run.
- Commit `38af1e5` says the duel "now uses the lab's" ring thresholds, "which the lab's tests cover". It shares the constants only; the comparison and the enlargement are still a copy in `GameScene.addShip`. `GameViewTest.aShipTooSmallToReadHasARingAndAnArrowInItsPlayersColour` checks that a ring exists, not where it starts.

**16. FX_R18.24: particles and the duel's ships and shots can be placed in single precision.**
- **C31**, `SceneBuilder.java:176–177`: particles cast to `float` before the camera transform. **C32**, `GameScene.java:129–130`: the duel's ship outline. **C33**, `GameScene.java:52–53`: the duel's shots. All three green.
- The new test covers bodies and walls (`bodiesAndWallsFarOutAreDrawnAsExactlyAsNearTheOrigin`). C34, the lab's ship outline, is caught, but by a smoothing test.

**17. FX_R18.03: a sound library outside the banned list passes the build.**
- **A4:** `implementation("com.badlogicgames.jlayer:jlayer:1.0.1-gdx")` added to `client-core/build.gradle.kts` (it was in the Gradle cache), and `SoundFiles.main` given a use of `javazoom.jl.decoder.Header`. `client-core` compiled, and `archtest` was green.
- `ArchitectureRules.java:224–231` bans six package prefixes, and `fysix.pure-module.gradle.kts:10` rejects two artifact groups. Any other graphics or sound library, such as this MP3 decoder or JavaFX, passes both. The audit named JavaFX; `fc0cd57` added `javax.imageio` only.
- The module table holds: **A3**, `:lab` given a dependency on `:session`, stops the build with "Module :lab must not depend on :session".

**18. FX_R18.10: a catch block can log out of sight.**
- **A1**, `desktop/.../SettingsFile.java:36`: the `WARNING` with the error replaced by `LOG.log(Level.TRACE, "settings")`. Green in `archtest` and `desktop`.
- `CatchBlocks.java:21–22` accepts any `.log(` call. No production code logs at `TRACE` or `DEBUG` today, so the rule could demand `WARNING` or above without a false alarm.

### Notes

- **N1. FX_R04.05:** `LevelChecks.java:58` with `<= 3.9` is green (S06). The upper bound is tested at 4 only.
- **N2. FX_R08.05:** `AutoZoom.java:144` with the polygon's closing edge skipped is green (C22). Near that edge of a wall the camera would not close in.
- **N3. FX_R06.02:** muzzle speed fixed at 600 (S09) and gravity factor fixed at 1 (S10) are caught, but only by `CannonTest` tests tagged FX_R05.11 and FX_R06.08, not by any test tagged FX_R06.02.
- **N4. FX_R09.10:** `RuleSet.standardFor` is read from the files but used by no production code. The standard for duel is the first entry of `GameData.RULE_SETS` (`GameData.java:30`). Editing the files cannot change it.
- **N5. FX_R02.15:**
  - The duel's predicted-path setting can be ignored (C06, `GameView.java:99`) with no test failing. That is FX_R16.06's (`pågår`); the lab's toggle is tested.
  - A gamepad has no turn-against-travel button (`GamepadState`). The text says "tangent".
- **N6. FX_R18.10:** a catch block whose body is the comment `// no throw here` and `assert e != null;` passes (A2). The rule reads comments as code.
- **N7. FX_R08.16:** the shared view closes half the gap per frame (`GameView.java:216`), not per second. How fast it settles depends on the frame rate. Whether the shared camera is meant at all is still the customer's question from the audit (blocker 2). The builder's commit says the reading "is listed for the customer"; the only listing I found is the audit's own.
- **N8. C07 and C40** did not compile (ErrorProne `UnusedVariable` and `IntLiteralCast`). C40 was re-planted as C40b; C07 was dropped.

## README "Det här fungerar" and the W3 gate report

**README claims more than is shown.** *Brist* (`CLAUDE.md` rule 1).
- **W1, "Banor och avstämningsvärden i JSON, med fel som anger fil och fält."** `b43730f` removed the caveat. Probe P2 shows a value in `data/tuning.json` reported under a level file (finding 2).
- **W3, "Paus, spelhastighet, statistik per spelare, serier".** `7e2ec9d` removed "(bränsle och toppfart bara delvis prövade)". Hits and own crashes are partly shown (finding 10).
- **W3, "… delad och gemensam kamera …".** The shared camera is not smoothed (finding 1), and the hand zoom in it is not tested (finding 8).
- **W3, "… ljudstyrning".** Looping, distance on y and the engine's side are not shown (findings 11, 12, 14).

**README is stale, claims less.** *Notering.*
- The status line still says the 40 requirements "är åter pågår". 33 of them are `klar` again.
- The W3 row "Att spelet använder varje värde i vapnets och skeppsklassens filer är inte visat" is still there, while the matrix has FX_R03.01 and FX_R06.02 `klar`. For the ship class, README is the more accurate of the two (finding 3).

**The gate report's matrix section is stale, claims less.** *Notering.*
- `grindrapport.md:22` says W3 has 20 `klar` and 39 `pågår`; the matrix at `5257b6d` has 38 and 21.
- Line 36 says each of the 18 "needs a test" and that FX_R08.16 needs the customer's decision.
- It claims no more than is shown. After this review, 12 of those 18 are partly shown again, so the matrix, not the gate report, is the document that over-claims.

## What I did not check

- **Not heard or seen.** Sound as heard and how visible the shared-camera jitter is on a real display. The playtest is unanswered.
- **Not run:**
  - `quick`, `check`, the render tests, `:desktop:smoke`, `labb` and `soak`.
  - None of my faults needed a render test to be caught. For C27 and C28 the render tests might have seen a change; I did not run them.
- **Faults I did not re-plant.** The audit's faults for the other 27 requirements. I relied on the commit messages.
- **Other systems.** Windows and Linux.

## Every fault planted

Tasks, unless noted: S-faults `:sim:test :session:test :ai:test :lab:test :client-core:test`; C-faults `:client-core:test`. "Green" means every executed test passed with the fault in place.

| Fault | Requirement | Where (at `5257b6d`) | Change | Result |
|---|---|---|---|---|
| S01 | FX_R02.02 | `SpeedLimits.java`, `addThrust` | Above the soft cap, velocity set along the push | Caught: `DeterminismTest`, `ShipControlTest.inOpenSpaceTheEngineTakesTheShipToTheSoftCapAndNoFurther` |
| S02 | FX_R03.01 | `Ships.java:203` | `hull[i] = 100` on refill | Green |
| S03 | FX_R03.01 | `Combat.java:330` | Energy recharges to 100 | Green |
| S04 | FX_R03.01 | `Combat.java:72` | Primary weapon = match's first weapon | Green |
| S05 | FX_R04.02 | `World.java`, `moveFreeBody` | Loose objects move with the old velocity | Caught: `ContactTest` ×2, `DeterminismTest`, `GravityTest`, `LabTest` ×4 |
| S06 | FX_R04.05 | `LevelChecks.java:58` | Falloff accepted up to 3.9 (`:format:test :sim:test :client-core:test`) | Green |
| S07 | FX_R04.14 | `SlingPassages.java:85–86` | Bonus pushed radially | Green |
| S08 | FX_R04.27 | `Landing.java:76` | Landed ship sinks slowly | Caught: `LandingTest` ×2 |
| S09 | FX_R06.02 | `Combat.java`, `fire` | Muzzle speed fixed at 600 | Caught: `CannonTest` ×2 (tagged FX_R05.11, FX_R06.08) |
| S10 | FX_R06.02 | `Combat.java`, `moveShots` | Gravity factor fixed at 1 | Caught: `CannonTest.shotsFallInGravity…` (FX_R05.11) |
| S11 | FX_R06.04.10 | `Abilities.java:76` | Brake fixed at 200 e/s² | Green |
| S12 | FX_R06.09 | `Shots.java:47` | Owner not moved when a shot is removed | Green |
| S13 | FX_R13.01 | `MatchStats.java:62` | Any damage by another ship is a hit (`:session:test :client-core:test`) | Green |
| S14 | FX_R13.01 | `MatchStats.java:70` | A self-kill is a kill (`:session:test :client-core:test`) | Green |
| S15 | FX_R02.14 | `Abilities.java` | Afterburner restarts while held | Caught: `AbilityTest`, `DuelSessionTest` ×2 |
| C02 | FX_R02.14 | `InputMapper.java:208` | Gamepad confirm every frame | Green |
| C03 | FX_R02.14 | `InputMapper.java:215` | Stick up every frame | Green |
| C06 | FX_R02.15 | `GameView.java:99` | Predicted-path setting ignored | Green |
| C07 | FX_R02.15 | `InputMapper.java`, `input` | Retro by player's ship | Did not compile; dropped |
| C08 | FX_R16.05 | `GameFlow.java:340` | Esc in the controls menu does nothing | Caught: `GameSessionTest.theSettingsChangeAtOnce…` |
| C09 | FX_R16.05 | `GameFlow.java:340` | Esc in the key tester does nothing | Green |
| C10 | FX_R16.05 | `GameFlow.java`, `back` | Esc in pause does nothing | Caught: `escapePausesAndWhilePausedNoGameTimePasses` |
| C11 | FX_R09.04 | `Ships.java:131` | Every slot gets pilot 0's lives (`:sim:test :client-core:test`) | Caught: `GameSessionTest` ×2, `RespawnTest` |
| C12 | FX_R09.10 | `Rules.java:60` | Time limit ignored (`:sim:test :session:test :client-core:test`) | Caught: `GameSessionTest`, `RespawnTest` |
| C13 | FX_R08.11 | `GameView.java:186–187` | Zoom keys read by slot | Green |
| C14 | FX_R08.11 | `GameView.java:278` | Shared camera ignores own zoom | Green |
| C15 | FX_R08.11 | `GameView.java` | Auto-zoom setting ignored | Caught: `aKeyZoomsAllTheWayOut…` |
| C16 | FX_R08.12 | `GameView.java`, `sharedTarget` | Horizontal spread halved | Caught: `GameViewTest` ×2 |
| C17 | FX_R08.12 | `GameView.java` | Split only beyond twice the largest view | Caught: `GameViewTest` ×3 |
| C19 | FX_R08.16 | `GameView.java:197` | Firing read by slot | Green |
| C22 | FX_R08.05 | `AutoZoom.java:144` | Closing edge skipped | Green |
| C24 | FX_R08.08 | `AutoZoom.java:38` | Done within 5 % instead of 1 % | Caught: `AutoZoomTest` ×2 |
| C27 | FX_R08.10 | `GameScene.java:107` | Duel ring below 6 px | Green |
| C28 | FX_R08.10 | `GameScene.java:123` | Duel ship never below 3 px | Green |
| C29 | FX_R14.07 | `Particles.java`, `ageFraction` | Age measured against twice the life | Caught: `CameraAndSceneTest.everyExhaustParticle…` |
| C30 | FX_R14.07 | `SceneBuilder.java:180` | Particles drawn at full strength | Caught: `CameraAndSceneTest`, `GameViewTest.theExhaustInADuel…` |
| C31 | FX_R18.24 | `SceneBuilder.java:176–177` | Particles cast to `float` | Green |
| C32 | FX_R18.24 | `GameScene.java:129–130` | Duel ship cast to `float` | Green |
| C33 | FX_R18.24 | `GameScene.java:52–53` | Duel shots cast to `float` | Green |
| C34 | FX_R18.24 | `SceneBuilder.java:337–338` | Lab ship cast to `float` | Caught: `CameraAndSceneTest.betweenStepsEverythingThatMoves…` |
| C36 | FX_R04.01 | `GameScene.java:99` | Duel heading not smoothed | Green |
| C37 | FX_R04.01 | `SceneBuilder.java`, `addWorld` | Loose objects not smoothed | Caught: `CameraAndSceneTest.betweenStepsEverythingThatMoves…` |
| C40 | FX_R15.03 | `AudioDirector.java:219` | `(float) 0` | Did not compile; re-planted as C40b |
| C40b | FX_R15.03 | `AudioDirector.java:219` | Engine pan `0f` on update | Green |
| C41 | FX_R15.01 | `AudioDirector.java`, `engines` | Volume ignores throttle | Caught: `everyShipHasAnEngine…` |
| C42 | FX_R15.01 | `AudioDirector.java`, `engines` | Pitch ignores throttle | Caught: `everyShipHasAnEngine…` |
| C43 | FX_R15.01 | `AudioDirector.java:321` | Never looped | Green |
| C44 | FX_R15.03 | `AudioDirector.java:280` | Distance along x only | Green |
| C45 | FX_R15.08 | `AudioDirector.java`, `update` | Ended sounds never free their voice | Caught: `thirtyTwoSoundsPlayAtOnce…` |
| C46 | FX_R15.01 | `GdxAudio.java:49` | `setPitch` removed (`:client-gdx:test`) | Green |
| C47 | FX_R15.03 | `GdxAudio.java:50` | Pan 0 on update (`:client-gdx:test`) | Green |
| C48 | FX_R15.03 | `GdxAudio.java:30` | Pan 0 on play (`:client-gdx:test`) | Green |
| C49 | FX_R15.09 | `AudioDirector.java:221` | Update error at `TRACE` (`:client-core:test :archtest:test`) | Green |
| C50 | FX_R15.09 | `AudioDirector.java`, `stop` | Stop error swallowed (`:client-core:test :archtest:test`) | Caught: `ArchitectureTest.noCatchBlockInTheProgramSwallowsItsError` |
| C51 | FX_R15.10 | `Sound.java` | Two sounds share one file (`:client-core:test :client-gdx:test :format:test`) | Caught: `AudioTest.everyEventHasASoundOfItsOwn` |
| C52 | FX_R02.07 | `GameFlow.java:371` | Rebinding always for player 1 | Caught: `eachPlayersControlsMenu…` |
| C53 | FX_R02.07 | `GameFlow.java`, `applyControls` | Mapper not rebuilt | Caught: `GameSessionTest` ×2 |
| C54 | FX_R14.07 | `SceneBuilder.java`, `addParticles` | Colour at half the age | Caught: `CameraAndSceneTest.everyExhaustParticle…` |
| D1 | FX_R15.08 | `DesktopLauncher.java:36` | 16 audio sources (`:desktop:test :client-gdx:test :archtest:test`) | Green |
| A1 | FX_R18.10 | `SettingsFile.java:36` | `TRACE`, without the error (`:archtest:test :desktop:test`) | Green |
| A2 | FX_R18.10 | `SettingsFile.java:36` | Comment "no throw here" and `assert` (`:archtest:test :desktop:test`) | Green |
| A3 | FX_R18.03 | `lab/build.gradle.kts` | `:lab` depends on `:session` (`:lab:test`) | Caught: the build stops at configuration |
| A4 | FX_R18.03 | `client-core/build.gradle.kts`, `SoundFiles.java` | jlayer MP3 decoder used in `client-core` (`:client-core:test :archtest:test`) | Green |
| Audit ×6 | FX_R02.15, 09.04, 15.08, 18.03, 19.05, 08.16 | As in the audit | See "The audit's faults" | All caught |
| P1 | FX_R04.01 | Probe test, deleted | Shared pane at `alpha` 0, 0.5 and the next step | Fails: the camera does not move between steps |
| P2 | FX_R19.05 | Probe test, deleted | `gravity.shipFactor` 3 in `data/tuning.json` | Fails: message names `levels/tvillingarna.json` |

The clone was clean (`git status` empty) after the last fault and after the probes. Nothing was written to the repository except this file.
