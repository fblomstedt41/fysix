# Release 1.0, stream F: sounds, recordings, the goal box held to the game, the seam, eight rings

Stream F of release 1.0 (`docs/release/1.0/lage.md`). Built on branch `rel-f` from `main` `693c59f2`. Decisions on interfaces are in `docs/adr/0134`. This report says what was built and shown, what was planted to see each test fail, and what is left for people.

Commits, in order:

| Commit | What | Krav |
|---|---|---|
| `232fca21` | Own sounds for each weapon, pickups, refuelling, homing; team recordings named by mode; ADR 0134 | FX_R15.02, FX_R18.09 |
| `61609579` | Stunt points to the profile file; the goal box held to the game | FX_R13.12, FX_R13.05, FX_R10.07, FX_R10.08, FX_R16.01 |
| `babad3a2` | A faint seam where a wrapping edge goes round | none |
| the commit that adds this report | Eight rings at once in the render probe, and the painter's hand-off of them | FX_R14.03, FX_R14.04 |

## 1. A sound of its own for each event (FX_R15.02)

**Built.**

- Nine new sounds, each from a parameter file under `assets/sounds/`, made by `./gradlew sounds` and committed with the parameter files, as the others are:
  - a shot for each weapon that borrowed the cannon's: `shot-spreader`, `shot-rocket`, `shot-missile`, `shot-laser`, `shot-bomb`, `shot-mine`;
  - `pickup`, when a ship takes a pickup;
  - `refuel`, a tone while a landed ship's tank fills on a pad;
  - `flight-missile`, a tone while a homing missile flies and seeks.
- Each differs from every other by wave, pitch, sweep, noise and length (the table in `0134`). Running `./gradlew sounds` again left every existing file byte for byte as it was.
- `AudioDirector` wires them from what the game already gets:
  - `Fired` and `TurretFired` play the weapon's `shot-<weapon>`, or `SHOT` for a weapon without one (the cannon);
  - `PickedUp` plays `pickup` at the ship;
  - the tank's tone is read from the world, as the warnings are: a landed ship whose fuel rose since the previous frame, not by a pickup or a comeback;
  - the missile's tone plays while any shot of a weapon with a `flight-<weapon>` sound flies, from the loudest one, placed by its side.
  - The two tones play outside the 32 voices, only while heard. The simulation has no lock event, so the homing sound is the missile's flight.

**Tests** (`client-core`, `AudioTest`, marked FX_R15.02):

- `everyEventHasASoundOfItsOwn`: now with a pickup.
- `eachWeaponIsHeardWithAShotOfItsOwn`: every weapon file in `assets/data/weapons/` but shrapnel, fired by a ship and by a turret. The cannon plays `SHOT`, no other weapon does, and no two share a sound. Shrapnel is left out because only explosions make it.
- `aShipFillingItsTankOnAPadIsHeardUntilTheTankIsFull`: a fighter rises from a pad, comes down on it, and is heard filling up from the moment it stands there until the tank is full. The test uses a pad level written for it.
- `aHomingMissileIsHeardSeekingWhileItFlies`: a scout launches a missile at a fighter. The launch and the seeking are heard from the missile's side, while it flies and not after.

**Planted faults.**

| Fault in `AudioDirector` | Failed |
|---|---|
| The laser falls back to the cannon's shot | `eachWeaponIsHeardWithAShotOfItsOwn`: "laser borrows the cannon's shot: {…, laser=SHOT, …}" |
| A pickup plays `SHOT` | `everyEventHasASoundOfItsOwn`: "expected: <[…, WAVE, PICKUP]> but was: <[…, WAVE, SHOT]>" |
| Fuel that stays the same counts as filling (`>=` for `>`) | `aShipFillingItsTank…`: "heard until the tank is full ==> expected: <100.0> but was: <NaN>" |
| No shot's flight sound is found | `aHomingMissileIsHeard…`: "and its seeking: [ENGINE, ENGINE, SHOT_MISSILE]" |

**Not verified.** I cannot hear the sounds. Whether each sounds right, and whether they can be told apart by ear, is for the play session.

## 2. The stunt points reach the profile file (FX_R13.12)

**Built.** A test only.

`ProfilesTest.theStuntPointsAProfilesPlayerFliesInAMatchAreAddedToTheProfileFile`, marked FX_R13.12 and FX_R13.05:

- The first duel level is given a small moon that circles player 1's start every two seconds. Player 1 starts on its own, far from every pull, and goes a whole aerobatic lap round the moon each time. Player 2's start is moved near, so the bot ends the match within seconds.
- Player 1 is the profile Bertil.
- After the match, the results tell the points flown ("Flygkonst: spelare 1 800 p" in the run). The test reads them there and holds them to `stuntPoints` in the saved `profiler.json`.

**Planted fault.** `GameFlow.keepProfileStats` gives 0 in place of `match.picture.stuntPoints(slot)`. The test failed: "the points flown, in the profile file ==> expected: <800> but was: <0>".

## 3. The goal box held to the game (the requirements auditor's round 5: B2, F10, F11, F13)

**Built.** Tests, and a reader in the test helper `DrawnDisplay`:

- `DrawnDisplay.box` now joins a row that is not a goal across the lines it wraps onto at the box's left edge, as it already did for a goal.
- `DrawnDisplay.story` gives the mission's text in the box.

| Finding | Test | Mark | Planted in `GameView` | Failed |
|---|---|---|---|---|
| B2/F12: the mission's typed text missing from the box | `MissionGameTest.theMissionsTextsAreTypedOutOnTheDisplayWithASound` reads the box's text halfway and whole | FX_R10.07 (already) | the `STORY` row not added | "typed out in the goal box: [Tid kvar 599 s, [ ] Landa med …] ==> expected: <Hämta de tre kristal> but was: <>" |
| F11: the mission's time fixed | `MissionGameTest.theGoalsAreShownListedMarked…` compares the drawn seconds with `secondsLeft()`, within half a second | FX_R10.08 (already) | "Tid kvar 90 s" always | "the box shows 90 s, the match has 598.3166666666666 s left" |
| F10: the team mode's time fixed | `TeamGameTest.aFlagMatchOfOnePerson…`, the same check every second of the match | FX_R16.01 (already) | "120 s kvar" always | "the box shows 120 s, the match has 118.96666666666667 s left" |
| F13: the waves' lives fixed at 3 | `WavesGameTest.theLivesDrawnInTheWavesAreTheLivesTheShipHasLeft` (new): a level of the player's own where the burning zone lies on the start, read as two ships burn | FX_R16.01 | the waves' lives always 3 | "the lives drawn with 2 left ==> expected: <2> but was: <3>" |

`assertTimeLeft` lives in `MissionGameTest` and is shared by both time checks.

## 4. A team match's recording is named by its mode

**Built.** `FlightFiles.saveMatch` names the five team modes `strid-`, `flagga-`, `samlarkamp-`, `boll-` and `zon-`, and logs "Lagmatchen sparad i …" or "Lagmatchen kunde inte sparas i …". A team mode's setup begins `flag/3/120`, so the mode is read up to the first slash; that is why the old code named them all `duell-`. `archtest`'s list of Swedish literals allows the five prefixes. The decision is in `0134`.

**Tests** (`MatchFilesTest`):

- `eachTeamModesRecordingIsNamedByItsModeAndAnOldOnePlaysBack` (FX_R18.09):
  - plays and leaves each team mode and saves the five recordings;
  - checks the five names and the log;
  - writes the flag match under an old `duell-` name, reads it back, and plays it to the same end.
- `aTeamMatchsRecordingThatCannotBeSavedIsReportedAsATeamMatchs`: the log of a failed save.

**Planted fault.** The flag mode named `duell-`. The test failed: "expected: <[boll-…, flagga-20261221-2.replay, …]> but was: <[boll-…, duell-20261221-2.replay, …]>". Both tests failed before the change, too.

## 5. The seam where a wrapping edge goes round (Brunnen)

**Built.**

- `SceneBuilder.addSeam` draws the field's four sides as faint broken lines: dashes as long as the gaps, in the colour and strength of a body's reach (0.22), as `addReach` draws.
- Only the dashes on the screen are drawn, and they keep their place on the field as the camera moves.
- `GameView` draws it under everything that flies, for a level whose edge is `wrap`.

**Tests** (`client-core`, `WrapSeamTest`, not marked: FX_R07.05 asks for the wrapping edge, not for a seam):

- `aWrappingEdgeIsDrawnAsAFaintBrokenLineRoundTheField`: a 1600 × 1000 wrapping level shown whole. The dashes stand at two x and two y in the shape of the field, half of each side drawn.
- `aWallOrASoftEdgeHasNoSeam`.

**Planted faults.**

| Fault | Failed |
|---|---|
| The seam drawn on a soft edge in place of a wrapping one | Both tests: "the two sides: [] ==> expected: <2>", and a soft edge's dashes listed |
| Dashes with no gaps | "half the edge drawn: 1.0" |

**Render images that change:** none. No probe scene uses a wrapping level. Brunnen is a race level, and the race probe uses Runt planeten.

## 6. Two render tests (FX_R14.03, FX_R14.04)

**Built.** In `client-gdx`'s render probe and `RenderChainTest`:

- **Eight rings in the reference scene (FX_R14.03).**
  - The probe writes `distorted-eight.png`: the fixed scene through the world and distortion stages, with eight fronts at once in two rows of four (`RenderProbe.EIGHT_RINGS`).
  - `eachOfEightShockwavesAtOnceBendsTheImageAroundItsOwnCentre` (FX_R14.03, FX_R14.04): each changed pixel is given to its nearest front. Each front changes more than 100 pixels, and they centre on it within 12 pixels.
  - `eightShockwavesAtOnceMatchTheirReference` (FX_R14.03, FX_R14.04) compares the image with its reference.
- **The window's hand-off line (FX_R14.04).**
  - W4's C8 (`docs/waves/W4/krav.md`, finding 6) was the window's line that gave the image chain `List.of()` in place of the pane's rings. Since `0103` that hand-off is `ScreenPainter.paintMatch`, which passes `pane.frame()`, fronts and all, to the pane's chain; the program and the probe both paint through it.
  - The probe paints a shared pane of a duel in Grottan through `paintMatch` twice: with eight fronts in the pane (`game-eight-rings.png`) and without (`game-no-rings.png`).
  - `theGamesPainterHandsEachOfEightFrontsInAPaneToItsImageChain` (FX_R14.04) requires more than 100 pixels changed beyond the drivers' tolerance in each front's band.

**Planted faults.**

| Fault | Failed |
|---|---|
| `ScreenPainter.paintMatch` hands on only the pane's first front | `theGamesPainterHands…`: "front 2 of eight bent only 0 pixels: [7122, 0, 0, 0, 0, 0, 0, 0]" |
| `DistortionStage` takes only the first front | `eachOfEightShockwaves…`: "front 2 of eight changed only 41 pixels: [3390, 41, 0, 0, 3, 0, 0, 0]"; and `theGamesPainterHands…` as above |

**Reference images.**

- `distorted-eight.png` is **new**. It needs the image review and a `golden` commit under `client-gdx/src/test/resources/golden/macos-aarch64/`.
- Until then, `eightShockwavesAtOnceMatchTheirReference` fails, as expected: "no reference image /golden/macos-aarch64/distorted-eight.png".
- `game-eight-rings.png` and `game-no-rings.png` are only compared with each other and need no reference.
- No existing image changes.

## Last runs

- `client-core`: `AudioTest` (24 tests), `SoundCheckTest`, `MusicTest`, `SoundOfTheWorldTest`, `MatchFilesTest`, `ProfilesTest`, `MissionGameTest`, `TeamGameTest`, `WavesGameTest`, `GoalKindsTest`, `GameViewTest`, `TextWalkTest` and `WrapSeamTest` pass; `:archtest:test` passes.
- `client-gdx`: `RenderChainTest` runs 14 tests; only `eightShockwavesAtOnceMatchTheirReference` fails, for want of its reference.
- The commit hook's `quick` and `kravCheck` passed for every commit.
- Once, while five streams built at once (load average above 200), the hook's `quick` failed in `StartTimeTest` ("the main menu after 7.37 s", the limit is 5). The seam does not touch the start. The same commit, run again a minute later, passed. A timed test on a loaded machine says nothing; it should be read on a quiet one at the integration.

## What is left for people

- Listening to the nine new sounds in play (FX_R15.02).
- Reviewing and installing `distorted-eight.png`.
