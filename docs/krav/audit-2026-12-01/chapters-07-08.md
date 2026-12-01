# Chapters FX_R07–R08

Audited at `c8a08f5` in my own clone (`clone-4`), following `.claude/agents/kravrevisor.md`. I did not run `quick`. Each planted fault was run alone, with the narrowest test task. I judged each result from the Gradle console and then restored the code with `git checkout -- .`. Two scratch tests (temporary files, deleted afterwards) measured things no existing test reports. The game's render tests (`:client-gdx:renderTest --tests '*GameRenderTest'`) ran three times: once clean as a baseline, and once each with two planted faults. **Checked** means I ran it or read the code myself. **Assumed** means I did neither, and I say so wherever it applies.

Counts: 51 requirements: 11 `klar`, 6 `pågår`, 1 `struken`, 33 `planerad`. None of the 51 has a `manuell:` line, so no customer signature is needed for any `klar` status here.

Verdicts on the 11 `klar` requirements: **shown 4, partly shown 7, not shown 0**. One blocker: FX_R08.16, whose code goes against the requirement in the shared camera.

## Table

| ID | Prio | Wave | Status | Verdict | Evidence |
|---|---|---|---|---|---|
| FX_R07.01 | Ska | W5 | planerad | partly built already | `LevelDef` has width, height, `uniformGravity` and `deadlyWalls` (`format/.../api/LevelDef.java:20-30`). Missing: edge behaviour, global drag, fuel mode (fuel is in the rule set, `assets/data/rules/*.json`), allowed modes, gravity's role. |
| FX_R07.02 | Ska | W5 | planerad | partly built already | The simulation runs a 100 000 × 100 000 world (`ClientFixtures.simulation`; the FX_R18.24 tests in `CameraAndSceneTest`). "Played the same way regardless of size" has no definition and no test (unclear what to measure). |
| FX_R07.03 | Ska | W8 | planerad | partly built already | 3 of the 18 objects partly exist (planet, wall, start point). This umbrella requirement is W8, but its child FX_R07.03.18 is W9 (finding 14). |
| FX_R07.03.01 | Ska | W1 | pågår | built except atmosphere | `BodyDef`: radius, surfaceGravity, falloff, range, orbit, slingBonus (`BodyDef.java:21-30`). Atmosphere is missing (FX_R04.30, W8). No test carries the tag. `W1/omfang.md:56` still lists sling bonus as remaining, but it was built in W2 (`adr/0019`). |
| FX_R07.03.02 | Ska | W6 | planerad | not started | No lethal bodies (only walls can be deadly, `sim/.../Rules.java:46,58`). |
| FX_R07.03.03 | Ska | W5 | planerad | not started | No gravity source without a body. The wave disagrees with FX_R04.07's remainder in `W1/omfang.md` ("sources without a solid surface, with core radius: W4") (finding 14). |
| FX_R07.03.04 | Ska | W4 | planerad | partly built already | `FreeBodyDef`: mass, radius (circle only), start velocity (`FreeBodyDef.java:15-22`). Free bodies orbit in gravity (the stone in `LevelRulesTest.theShippedFlightLabLevelIsPlayableWithTheShippedTuning`). Shots do not push them (`adr/0023`). No shape, no hull. |
| FX_R07.03.05 | Ska | W1 | pågår | built: fixed polygon; rest missing | `WallDef(id, points)`. Bounce, friction and wall damage are global (`tuning.json` `wall.*`, `damage.wall*`, damage since W3), plus a per-level `deadlyWalls` flag. Missing: material per wall, and destructible walls. `W1/omfang.md:57` says "material, damage, destructible: W5"; damage now partly exists, globally. |
| FX_R07.03.06 | Ska | W7 | planerad | not started | No doors. |
| FX_R07.03.07 | Ska | W6 | planerad | not started | No turrets. |
| FX_R07.03.08 | Ska | W5 | planerad | not started | No pads. Landing works on any wall or body. |
| FX_R07.03.09 | Ska | W5 | planerad | not started | No zones. |
| FX_R07.03.10 | Ska | W5 | planerad | not started | No gates. |
| FX_R07.03.11 | Ska | W6 | planerad | not started | No pickups. |
| FX_R07.03.12 | Ska | W7 | planerad | not started | No cargo. |
| FX_R07.03.13 | Ska | W8 | planerad | not started | No flag, ball or crystal. |
| FX_R07.03.14 | Ska | W6 | planerad | not started | No explosive containers. Blasts exist only as sandbox commands. |
| FX_R07.03.15 | Kan | W8 | planerad | not started | No wormholes. |
| FX_R07.03.16 | Ska | W1 | pågår | built except team | `SpawnDef(x, y, headingDegrees)`. Ships start at start points and come back to them (`sim/.../Respawns.java:42-70`). Missing: team. The omfang line is out of date (finding 8). |
| FX_R07.03.17 | Ska | W8 | planerad | not started | No mothership. |
| FX_R07.03.18 | Bör | W9 | planerad | not started | There are no decor objects in levels. The generated starfield's three parallax layers (`client-core/.../Starfield.java:16`) are not level decor. |
| FX_R07.04 | Ska | W5 | planerad | **contradicted** | The format reads fields it then ignores: `BodyDef` x/y when the body has an orbit, and `OrbitDef` centerX/centerY when `around` is set (`BodyDef.java:11-12`, `OrbitDef.java:7-10`). The shipped levels contain them: `flyglabb` "slungan", the two moons in `manringen`, "lillmånen" in `tvillingarna` (finding 14). |
| FX_R07.05 | Ska | W5 | planerad | not started; text conflicts | No edge behaviour. Every shipped level is closed by frame walls. A wrap-around or soft edge would conflict with FX_R08.18, under which the view stops at the outer edge (finding 14). |
| FX_R07.06 | Ska | W5 | planerad | partly built already | Bounce, friction and damage are global tuning values; there is no material per wall. |
| FX_R07.07 | Kan | W8 | planerad | not started; priority unclear | The customer's W1 answer 14 asks for walls that break from explosions and many shots (`W1/grindrapport.md:155`, which places that in W5). The requirement is still Kan/W8 (finding 14). |
| FX_R07.08 | Ska | W5 | planerad | not started | No pads. |
| FX_R07.09 | Ska | W1 | klar | **shown** | 10 tagged tests (`LevelRulesTest` ×8, `LabTest`, `MatchTest`). F1: `LevelRules.java:130` `pull > engine` → `pull > engine * 1.2`: caught by `aStartPointWhereGravityBeatsTheEngineIsAnError`. F2: `:168` `< radius` → `< radius / 3`: caught by `aStartPointInsideOrTouchingAWallIsAnError` and `MatchTest.aMatchIsCheckedForEveryShipClassBeforeItStarts`. F3: `:176` `< reach` → `< reach - body.radius()`: caught by `aStartPointInsideABodyIsAnError`. The game checks every duel level under every rule set when it opens (`GameData.java:54-65`). One tag is wrong (finding 9). |
| FX_R07.10 | Ska | W1 | pågår | partly built | Lab: a missing, broken or unplayable level stops the lab with the file's name and the error, and nothing is drawn in its place (`LabSessionTest.aMissingOrBrokenFileStopsTheLabWithItsNameAndNoStandInLevel`). Game: a missing level gives "Spelet kan inte startas" with the file's name, and Enter **quits** (`GameSessionTest.aMissingLevelIsNamedAndTheGameCanOnlyBeLeft`). "Back to the menu" is missing for the game. The omfang line is out of date (finding 8), and one tag is wrong (finding 9). |
| FX_R07.11 | Bör | W9 | planerad | not started | No level decor. The starfield parallax is related but generated, not placed (see FX_R07.03.18). |
| FX_R07.12 | Kan | W8 | planerad | not started | — |
| FX_R07.13 | Ska | W7 | planerad | not started | — |
| FX_R07.14 | Ska | W3 | pågår | built except per team | `Respawns.java:42-54`: next free start point from the slot's own; with none free, what is in the way is pushed aside. `RespawnTest.aTakenStartPointGivesWayToTheNextFreeOneAndWithNoneFreeTheWayIsCleared`. What remains (per team, W8) matches `W3/omfang.md:46`. The tag is not premature. See finding 17. |
| FX_R07.15 | Ska | W7 | planerad | not started | — |
| FX_R08.01 | Ska | W1 | struken | nothing claims it | No code or test; `camera.lookAhead*` is gone from `tuning.json`. `adr/0011:34` still describes the look-ahead cap as current, and its status line does not say 0015 replaced that part (finding 15). |
| FX_R08.02 | Ska | W2 | pågår | partly built | Built: nearest wall, speed, large bodies near, 15 % margin, a cap (`AutoZoom.java:103-137`). Missing: large enemy ships, locked target or nearest threat, mission points. The omfang line is out of date (finding 8). The tags are not premature. |
| FX_R08.03 | Ska | W2 | klar | **partly shown** | F4: `AutoZoom.java:132` `dy + body.radius()` → `dy + body.radius() * 0.5`: caught by 3 `AutoZoomTest` tests and `LabSessionTest.theCameraShowsTheWholePlanet…`. F5: `:129` threshold ×1.5: caught by `aStrongPullMakesABodyCountEvenFromFartherAway` and `theLimitsForABodysPull…`. Scratch measurement with the shipped `tuning.json` on the shipped level `manringen`: at 1 500 and 1 700 e above the surface of "mitten" (r = 600), inside 3 radii, the far edge of the body is 45 and 75 px **below** the bottom of a 1280×720 screen; beside the body in a two-player split pane, it is off screen from 1 000 e (finding 4). |
| FX_R08.04 | Ska | W8 | planerad | not started | `AutoZoom` looks at walls, speed and bodies only. |
| FX_R08.05 | Ska | W2 | klar | **partly shown** | F6: `AutoZoom.java:111` `Math.min(openView, free * WALL_VIEW)` → `Math.max(...)`: caught by `closeToAWallTheViewIsTheClosestAndInOpenSpaceItOpensUp` and 7 others. F7 (data): `tuning.json:33` `camera.baseView` 160 → 300 (= openView, so the shipped game never zooms in at a wall): **not caught** (`:client-core:test`, 113 tests green) (finding 5). |
| FX_R08.06 | Bör | W2 | klar | **shown** | F8 (data): `tuning.json:36` `camera.speedSeconds` 0.3 → 0.0: caught by `LabSessionTest.withTheShippedValuesTheCameraShowsMoreAtFlyingSpeedsThanWhenSlow` and `GameViewTest.whileAPlayerFiresItsZoomChangesAtMostHalfAsFast`. The mechanism fault from the W2 re-audit was caught then; I did not repeat it. Shared view: see finding 11. |
| FX_R08.07 | Ska | W5 | planerad | partly built already | There is a global floor and cap (`camera.baseView`, `camera.maxView` in `tuning.json`; clamp at `AutoZoom.java:136`, locked by `AutoZoomTest.theViewNeverGrowsBeyondTheLargestTheTuningAllows`). No values per level, and no radar. FX_R08.12's split decision uses the global value (finding 14). |
| FX_R08.08 | Ska | W2 | klar | **partly shown** | F9: `AutoZoom.java:86` in and out times swapped: caught by `aZoomOutIsDoneInHalfASecondAndAZoomInInTwoWithoutOvershoot`. F10 (data): `tuning.json:38-39` `camera.zoomOutTime` 0.5 → 1.5 and `camera.zoomInTime` 2.0 → 5.0: **not caught** (`:client-core:test`, all green). The test uses `ClientFixtures` values, which only happen to equal the shipped ones (finding 5). |
| FX_R08.09 | Ska | W2 | klar | **shown** | F11: `AutoZoom.java:27` `LEAVE_FARTHER` 1.25 → 1.15 (a gap under 20 %): caught by `whatMakesABodyCountAndWhatMakesItStopAreAtLeastAFifthApart`. The W2 re-audit caught the pull gap. The test the requirement asks for (zoom lying still on a limit) is weak (finding 10). |
| FX_R08.10 | Ska | W2 | klar | **partly shown** | The lab path (`SceneBuilder.java:27,30`) was locked by the W2 re-audit. The game path (`GameScene.java:21-22`, its own copy of the constants): F12 `RING_BELOW` 12 → 4: **not caught** by `:client-core:test` nor by `GameRenderTest`. F13 `SMALLEST_SHIP` 6 → 2: not caught by `:client-core:test`; caught only by the image comparison in `GameRenderTest.aSharedDuelShowsBothPlayersInTheirColoursInOnePane` (180 pixels differ; that test is tagged FX_R08.12/FX_R14.19). Baseline render run green (finding 2). |
| FX_R08.11 | Ska | W3 | klar | **partly shown** | F14: `GameView.java:95` the setting made ineffective: caught by `aKeyZoomsAllTheWayOutKeysZoomByHandAndTheAutomaticZoomCanBeOff` ("the setting has effect"). F15: `GameView.java:326` split-pane camera given factor `1.0` instead of `factor[slot]` (the hand zoom no longer reaches the picture): **not caught**. F16: `SettingsEditor.java:95` `autoZoom = !autoZoom` → `autoZoom = true` (the menu cannot turn the automatic zoom off): **not caught**. The full-zoom key is not full when the player's own zoom is not 1 (finding 3). |
| FX_R08.12 | Ska | W3 | klar | **partly shown** | F17: `GameView.java:207` split threshold `> maxView` → `> 1.5 * maxView`: caught by `oneCameraFramesEveryone…` and `theSharedCameraFramesEveryShipNotJustTheFirst`. F18: `SettingsEditor.java:97` `split = !split` → `split = false` (split from the start cannot be chosen in the menu): **not caught** (finding 6). The W3 audit's P6 (centre on player 1) is still caught, per W3 `krav.md`; I did not repeat it. |
| FX_R08.13 | Bör | W7 | planerad | not started | — |
| FX_R08.14 | Ska | W4 | planerad | not started | No radar, and no arrows at the screen edge. |
| FX_R08.15 | Ska | W4 | planerad | not started | No screen shake. |
| FX_R08.16 | Bör | W3 | klar | **partly shown; code contradicts it in the shared view** | F19: `AutoZoom.java:89` pace applied only to zoom-outs (`view > before ? pace : 1.0`): **not caught** (`:client-core:test`, all green). Scratch measurement in the shared view on `grottan`, both ships flying toward each other: the shared view changes by the same amount with fire held as without (ratio 1.000 at frames 30, 60 and 90) (finding 1). |
| FX_R08.17 | Kan | W9 | planerad | partly built already; text unclear | The panes already join into one view when the players come close (`GameView.java:205-211`, `JOIN` 0.8). This is tested under FX_R08.12 (`theSharedCameraFramesEveryShipNotJustTheFirst`) (finding 14). |
| FX_R08.18 | Ska | W1 | klar | **shown** | F20: `Camera.java:85` lower clamp `halfView` → `halfView * 0.5`: caught by `atTheEdgeOfTheWorld…` and `aWorldSmallerThanTheView…`. F21: `Camera.java:53` look-ahead of +0.05 s: caught by `inOpenSpaceTheShipIsAlwaysInTheMiddle…`, `atTheEdgeOfTheWorld…` and `LabSessionTest.theFlightAidShows…`. The game's split panes and the lab use the same `Camera.follow` (`GameView.java:326`, `LabSession.java:408-417`). |

## Findings

1. **Blocker: FX_R08.16 does not hold in the shared camera.**
   - **What:** in local play with one shared pane, the zoom is `max(each player's own view / factor, spread of the ships × 1.2)`. That is computed fresh every frame, with no smoothing and no slowdown while firing (`GameView.java:239-264`, used at `:302`). Only each player's own view gets the half pace (`:197`). When the spread is the larger term, firing has no effect.
   - **How found:** a scratch test on `grottan` with both ships thrusting toward each other. The shared view (half-width read from `GameView.listeners`) changed by −1.40, −3.28 and −5.16 e per frame both with and without fire held: ratio 1.000.
   - **Why it matters:** the shared pane is what two players see whenever they are close, which is when they fight. The requirement has no exception for it. FX_R08.16 is a Bör, but it is `klar`. `GameViewTest.whileAPlayerFiresItsZoomChangesAtMostHalfAsFast` only tests split panes on `tvillingarna`.
   - **Remedy:** either slow the shared view as well, or have the customer narrow the requirement to a player's own camera.

2. **Flaw: FX_R08.10 is not locked in the game; only the flight lab is.**
   - **What:** W3 copied the ring and minimum-size constants into `GameScene.java:21-24` instead of reusing `SceneBuilder`'s. The tests that lock 12 px and 6 px (`LabSessionTest`) cover only the lab. The game's only test with the tag, `GameViewTest.aShipTooSmallToReadHasARingAndAnArrowInItsPlayersColour`, checks that a ring and an arrow exist on ships about 2 px long.
   - **How found:** `RING_BELOW` 12 → 4 was caught by nothing, render tests included. `SMALLEST_SHIP` 6 → 2 was caught only by a reference-image comparison under another requirement's tag.
   - **Why it matters:** the requirement is about the player's own ship in the game too. The W3 audit did not re-check FX_R08.10 after `GameScene` was added.
   - **Minor:** `GameScene.java:120` takes the ship's length as 2 × radius, which is correct only for outlines exactly that long (the fighter is).

3. **Flaw: FX_R08.11 is partly shown, and the full-zoom key is not always full.**
   - **What is untested** (both confirmed by planted faults): (a) that the hand zoom changes the picture; the test reads `view.factor(0)`, not the camera (F15). (b) That the automatic zoom can be turned off *in the settings menu*; the test builds a `SettingsDef` directly (F16).
   - **What the code does** (by reading; checked): holding the full-zoom key sets the view to `camera.maxView`, and the camera then still multiplies it by the player's own zoom factor (`GameView.java:200`, `:254`, `:326`; `Camera.java:109`). With an own zoom of 2 the key shows 1 200 e, not 2 400. With 8 it shows 300. The test runs only at factor 1.
   - **Shared view** (by reading, with the spread measured in finding 1: about 2 016 e on `grottan`): the hand zoom only changes the player's own view (≤ 345/0.25 ≈ 1 380 e), so it has no visible effect there.

4. **Flaw: FX_R08.03 is shown only for a body that always fits.**
   - **What:** the tests use a planet of radius 300. The view is capped at `camera.maxView` 2 400 e (`AutoZoom.java:136`). At the edge of the 3-radii zone, a body fits only if 5r ≤ 2 400, so r ≤ 480.
   - **Shipped content:** `manringen`'s "mitten" has r = 600. Measured with the shipped tuning: inside the zone the body is cut, by up to about 590 e at 1 790 e; in a two-player split pane it is cut from about 1 000 e. On `flyglabb`, "jätten" (r = 500) escapes only because the world edge shifts the view.
   - **Why it matters:** chapter 8's prose allows "or as much as the minimum zoom allows", and FX_R08.07 gives the exception, but that is `planerad` (per-level zoom limits and a radar). Read on its own, the `klar` text is not met near the duel level's central planet. If the customer reads it literally, this is a blocker.

5. **Flaw: the shipped camera values that make FX_R08.05 and FX_R08.08 true are unguarded.**
   - **What:** `AutoZoomTest` uses `ClientFixtures` values (240/480/0.5 and the same 0.5/2.0 times). With `camera.baseView` = `camera.openView` in `tuning.json`, the game never zooms in at a wall (F7). With zoom times of 1.5 s and 5 s, the game breaks both limits of FX_R08.08 (F10). All client-core tests stay green in both cases.
   - **Precedent:** W2's B3 fixed the same gap for FX_R08.06 with a test on the shipped values (F8 is caught).
   - **Margin:** the shipped times sit exactly on the limits. "Done" means within 1 % at 0.5 s and 2 s (`DONE = ln 100`, `AutoZoom.java:38`). Chapter 21 proposes 0.4 s and 1.5 s. The deviation is disclosed in `W3/omfang.md` ("the reasons are not written down").

6. **Flaw: FX_R08.12's "fixed split screen can also be chosen from the start" is shown only from a `SettingsDef`.**
   - **What:** the menu row "Delad skärm från början" could be stuck off and no test fails (F18). The camera side of the requirement is well shown (F17 caught; P6 caught in W3).

7. **Flaw: FX_R08.16 is tested only for zoom-outs.**
   - **What:** the test thrusts in open space, so the view only grows. If firing slows only zoom-outs, nothing fails (F19). The requirement says "changes", in either direction. The W3 audit's "shown" did not cover this.

8. **Flaw: four `pågår` requirements have out-of-date "what remains" lines.**
   - **FX_R07.03.16:** `W1/omfang.md:58` says team and respawning come in W3. W3 built respawning but not team, and `W3/omfang.md` has no row for it. The team remainder now appears only under FX_R07.14 (W8).
   - **FX_R07.10:** `W1/omfang.md:59` says "back to the menu: W3". W3 built a game error screen that quits, and no W3 document says what remains or when.
   - **FX_R08.02:** `W2/omfang.md:36` says ships, target and mission points come in W3, W7 and W8. W3 added nothing to the zoom, and `W3/omfang.md` has no row.
   - **Minor:** FX_R07.03.01 (sling bonus listed as remaining, but built in W2) and FX_R07.03.05 (wall damage now exists globally).

9. **Flaw: two wrong tags.**
   - `GameSessionTest.aShipClassWithAWeaponTheGameHasNotIsFoundWhenTheGameOpens` (`:392`) is tagged FX_R07.10, but it breaks a *ship* file and asserts no file name. It shows no part of "a level file missing or broken".
   - `LevelRulesTest.aLooseObjectStartingInsideAWallIsAnError` (`:95`) is tagged FX_R07.09, but it checks loose objects, not start points.

10. **Note: the FX_R08.09 test of a ship lying still on a limit cannot fail for a pure function.**
    - **What:** the "still" half of `lyingOnALimitTheZoomDoesNotSwingBackAndForth` starts with the view at its goal (`update(..., 0)`) and keeps the input unchanged. Any implementation whose wanted view depends only on the position passes, with or without hysteresis. It catches only state that flips under an unchanged input.
    - **What carries the gap:** the 20 % gap is held by the other two tests and by the wobbling half (F11 caught). `turns < 600` (`:197`) and `1125.0 / 900.0 >= 1.2` (`:214`) still assert nothing, as W2's N17 said.

11. **Note: FX_R08.06 in the shared view.**
    - By reading (checked), with the spread measured in finding 1: while the spread of the ships is the larger term, speed does not change the shared view. On `grottan` that holds at any speed under the hard cap, because the speed term reaches about 2 016 e only near 4 800 e/s.
    - The requirement does not say which camera it covers. Same question as finding 1.

12. **Note: tuning values as numbers in code.**
    - `AutoZoom.java:27-35` (`LEAVE_FARTHER` 1.25, `LEAVE_WEAKER` 0.8, `MARGIN` 1.15, `WALL_VIEW` 1.5).
    - `GameView.java:31-36` (`JOIN` 0.8, `MARGIN` 1.2, `ZOOM_DOUBLING_SECONDS` 0.6).
    - The ring sizes in `SceneBuilder.java:27-33` and `GameScene.java:21-24`.
    - CLAUDE.md says tuning values belong in data files. `NEAR_RADII` 3 and the 12/6 px are fixed by requirement text, so they are fine in code. `W1/omfang.md` (FX_R01.07) already lists "the zoom keys' speed" as left to move.

13. **Note: FX_R07.09's gravity test allows up to about 10 % slack.**
    - The only error case is 220 against an engine of 200. `pull > engine * 1.1` would still pass it. F1 at ×1.2 was caught.

14. **Note: planned requirements that are contradicted, unclear or already partly built.**
    - **FX_R07.04** is contradicted by the format and shipped files: fields are read and ignored.
    - **FX_R07.05** (wrap-around or soft edge) conflicts with FX_R08.18 (the view stops at the outer edge, and the ship can pass a soft edge). One of them must say how they combine.
    - **FX_R07.07** is Kan/W8, while the customer's W1 answer 14 wants breakable walls, and the W1 gate report says W5.
    - **FX_R07.03** (W8) cannot be done before its child FX_R07.03.18 (W9).
    - **FX_R07.03.03** is W5, but FX_R04.07's remainder says core-radius sources come in W4.
    - **FX_R08.07:** when per-level zoom limits come, FX_R08.12's split rule (`GameView.java:207`, the global `camera.maxView`) must follow them.
    - **FX_R08.17** already behaves as written, abruptly (panes join at 0.8 of the largest view) and untagged. If "join" is meant to be smooth, the text should say so.

15. **Note: the dropped FX_R08.01 is still described in an ADR whose status was not updated.**
    - `adr/0011:34` describes the look-ahead cap, and `:36` describes a start zoom of 2.0, both as current. Its status line says "gäller som utkast" and does not say 0015 replaced the camera part.
    - `docs/adr/README.md` asks for "ersatt av NNNN" in the status. Nothing in code, tests or README claims FX_R08.01.

16. **Note: FX_R08.18 interpretation.**
    - "Always in the middle" literally conflicts with FX_R08.12's shared camera, which centres between the ships. The intent is clear, but the text is not.
    - That "edge" means the level's outer edge is the builder's reading of the customer's words (`adr/0015`). It is still unconfirmed (`W2/spelprov-protokoll.md:72`).

17. **Note: FX_R07.14's push-aside ignores walls** (by reading). `Respawns.java:102-135` moves objects straight away from the start point by radius + 1, with no wall check, so a stone next to a wall could be put inside it. No test covers this.

18. **Note: FX_R08.10 "12 pixels" means reference pixels.** That is 12 × screen height / 720 (`adr/0011`, `adr/0017`; `LabSessionTest` asserts 20 px rings at 1440). The customer's answer on the screen scale is still pending (`W2/omfang.md`, question 15 b).

## Not checked

- **Feel:** whether the camera feels right near planets, in narrow passages, in duels, or when the screen splits and joins. I cannot judge that. It belongs to the customer's playtest, which is not signed for W2 or W3.
- **The window:** the real window (`./gradlew run`) and the desktop adapter's way back from a stopped flight lab to the menu (`desktop/.../LabMode.java`, `Game.java:123`). Assumed from reading, not run.
- **Other render tests:** I ran only `GameRenderTest`. `FlightLabRenderTest` (tagged FX_R07.10) was not run; that requirement is `pågår`.
- **Settings file:** that the desktop settings file saves and loads `autoZoom` and `splitScreen`. Not checked.
- **Three or four players:** the three-player pane layout and the four-player shared camera. Read only; the tests use two and four players in split view.
- **Gamepad:** the full-zoom button on a gamepad (`InputMapper.java:231`). Not run.
- **Other ship classes:** ships other than the fighter, for the ring's length rule. Only the fighter exists.
- **Other platforms:** Windows and Linux. Everything ran on macOS, Apple M1.
- **The lab module and determinism:** I did not run `./gradlew labb` or `quick`. Determinism rules belong to chapter 18's auditor.
- **Earlier audits:** for faults I did not repeat (W2's for FX_R08.06, FX_R08.09, FX_R08.10 lab path and FX_R08.18; W3's P6 and P11), I rely on their reports.
