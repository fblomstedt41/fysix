# W9 gate: requirements audit (kravrevisor), round 1

Audited on branch `w9` at `f37d628d`, 2026-12-11, in the worktree `fysix2-w9`. Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them.

## What I did

- `./gradlew quick` on `f37d628d`: green, `kravCheck: 414 requirements, 270 done, 361 cited by tests`. Most tasks were up to date from the earlier gate run.
- Read section "## W9" of `docs/krav/matris.md` (30 requirements: 15 `klar`, 15 `pågår`), the W9 entries of `docs/krav/krav.yaml`, plan section W9 (`docs/genomforandeplan.md` line 330), `docs/adr/0107`, `docs/waves/W9/grindrapport.md`, and README's "Det här fungerar".
- Read every test cited for the 15 `klar` requirements (those in `client-gdx` only as far as needed) and compared each with the requirement text, clause by clause.
- Checked the render tests' results from the gate run, `client-gdx/build/test-results/renderTest/`: `GlowAndLightRenderTest` ran 5 tests and `RenderChainTest` 11, none skipped and none failed (timestamp 2026-12-11 10:11 UTC).
- Planted faults to see whether the tests catch them. I did this in a separate detached worktree at `f37d628d` under my scratchpad, so that the shared worktree stayed untouched. I reverted every fault and removed the worktree afterwards; `git status` in `fysix2-w9` shows only the reports.
- Ran `./gradlew :desktop:packageCheck` myself in that scratch worktree, to check README's package row.
- Compared `krav.yaml` at the W8 base (`0e3e6201`) with `w9`, to find every requirement whose status, wave, origin or `manuell` changed on this branch.

### Faults planted

| # | Fault (production code) | Requirement | Caught by |
|---|---|---|---|
| 1 | `Dust.update`: swirl set to 0 | FX_R14.08 | `DustTest.aGrainIsDrawnTowardABodyAndSwirlsRoundIt`, `EffectsInAMatchTest.aMatchsDustFallsTowardItsPlanet…` |
| 2 | `Particles.update`: particles never die inside a body | FX_R05.07 | `ParticlesAtWallsTest.aParticleThatReachesAFixedBodyDies` |
| 3 | `Waves.shade`: bodies never shade | FX_R14.06 | `WaveShadowTest.anObjectBehindABodyIsShaded…`, `…aMovingMoonShadesFromBothItsFaces…` |
| 4 | `Slowdown`: "fewer flashes" ignored | FX_R14.18 | `SlowdownInTheGameTest.neverWithTwoPeopleAtTheScreenNorWithFewerFlashes` |
| 5 | `GameFlow.help`: always the keyboard's wording | FX_R16.19 | 4 of 6 `HelpLinesTest` tests |
| 6 | `GameScene`: the match draws decor with `DecorMarks.addPlaced` (fixed to the field, no parallax) in place of `DecorMarks.add` | FX_R07.11, FX_R07.03.18 | **nothing**: all of `:client-core:test` and `:editor-core:test` stayed green (2 min 42 s) |
| 7 | `GameScene`: lens strength 0 in a match | FX_R14.11 | `BentLightTest.aMatchShowsTheStarsBentNearItsPlanet` |
| 8 | `Lights`: engine light at full whatever the thrust | FX_R14.12 | `LightsTest.anEngineLightsAtItsNozzleOnlyWhileItThrustsAndAsMuchAsItThrusts` |

## The `klar` requirements of W9

| ID | Prio | Verdict | Grounds |
|---|---|---|---|
| FX_R04.25 | Bör | shown | Angle and spin exist (0 at the start). Spin comes from friction against a wall, a planet, another stone and a ship; the numbers are checked against the disc's inertia; angular momentum is kept. An anchored object never turns; heaps and cradles come to rest; spin is capped. `CameraAndSceneTest` draws a turned asteroid. |
| FX_R05.07 | Bör | shown | A spark bounces off a wall keeping 0.4 of its speed across it. A particle dies in a fixed body. Smoke swirls aside for a ship, a loose rock and a moving moon. The same `Particles.update` is called by `GameView` (line 518). Fault 2 caught. |
| FX_R07.03.18 | Bör | **partly shown** | "Without physics" is shown (`theSimulationNeverSees…`: same state hash). Layer behind and in front is shown in a match pane, and so is the format. The property "parallax" is shown only on `DecorMarks.add` called directly; in a match it is checked only with the camera at the field's middle, where parallax has no effect. Fault 6 went uncaught (finding B1). |
| FX_R07.11 | Bör | **partly shown** | Layers moving at their own speed against the camera are shown on the helper alone (`eachLayerMoves…`, `layersOfTheSameSide…`). Nothing shows the game moving them: fault 6 went uncaught (B1). |
| FX_R08.17 | Kan | shown | Hysteresis between two thresholds read from data. Through a real duel, the panes join as the ships approach and split again farther apart. |
| FX_R09.06 | Bör | shown | The lap is kept, stored and drawn faint in the player's colour, shown or hidden by the setting, through the game from the menu. Since answer 3 of `0107` it is per profile: `eachProfileRacesTheGhostOfItsOwnBestLap` tells Ada's ghost from Bo's, so a shared or swapped ghost would fail it. Rename and delete are covered. |
| FX_R11.13 | Bör | shown | A selection is saved as a block among the player's files and listed in a new level and in a new run. One click puts it in, at the click, with its own names, in one undo step. Format round trip and migration are covered. |
| FX_R11.18 | Bör | shown | Editor tools 8 and 9 draw decor behind and in front of the field. On the canvas it lies under or over the walls. It is edited in the panel and undone, and the check names decor the format refuses. |
| FX_R14.06 | Bör | shown | The push behind a wall or a body is the share `wave.shadowShare`, for objects, ships and shots. Damage and setting things off are not shaded. The wave's own wall face and the body the wave starts in do not shade; a moving moon shades from both faces. Fault 3 caught. |
| FX_R14.08 | Ska | shown | All clauses are covered: grains drawn toward a body and swirling round it; pushed by a ship, by an engine jet (scaled by thrust, within its cone) and by a wave front; density per level, read from the level in a match (Dubbelstjärnan 45/km², a format-5 level 30). The simulation is untouched. Fault 1 caught. |
| FX_R14.11 | Kan | shown | Stars are pushed out along their own line by the lens formula, more by a heavier body (lens grows with √mass), near each of two bodies, and in a match. Fault 7 caught. |
| FX_R14.12 | Bör | shown | Glow in two steps, and light added by the falloff and not beyond its reach, both on rendered images, compared with the scene without the stage. Engines light only while thrusting and in proportion to thrust; suns give steady light and planets none; explosions light up and go out. The pane's frame carries the lights to the renderer. Fault 8 caught. |
| FX_R14.18 | Kan | shown | Through `GameMatch`: fewer steps after a size-3.5 explosion with one person and a bot, and none with two people or with fewer flashes. The pace curve comes from data, and the recording replays to the same state. The reading of "enspelarläge" is the customer's answer 4 (`0107`); fault 4 caught. Note: the test feeds the explosion event by hand; per `0105`, `MissionMenusTest` follows a real mission explosion of size 5.8. I did not run that one separately. |
| FX_R14.20 | Ska | shown | A world wave set off by a mission event reaches the farthest corner, from any quarter; it pushes and hurts as a wave does, and the mission format offers it. Flykten's tests go beyond the text. |
| FX_R16.19 | Bör | shown | Help lines name the gamepad's buttons once the pad is used, and the keys again after a key, in both languages. Checked on the main menu, setup, settings, controls, key tester, profiles, a profile's page, credits, tournament, pause, briefing and results. Every help line names only controls that work. Fault 5 caught. |

The 15 `pågår` requirements were not graded; they claim nothing. I checked that each has either a `manuell:` pointing to the W9 gate report or an open reason recorded in its ADR:

- FX_R13.12: the link from stunt points to the profile is untested (`grindrapport.md` line 86).
- FX_R16.13: the demo is not built (`0103` line 90).
- FX_R18.26: Windows and Linux are neither built nor run.
- FX_R19.01: the frame time.
- FX_R19.08: the other computer.

### Requirements of other waves changed on `w9`

The diff of `krav.yaml` against the W8 base found four requirements outside W9 set from `pågår` to `klar` on this branch. All four came with part D's music:

| ID | Wave | Verdict | Grounds |
|---|---|---|---|
| FX_R10.04 | W7 | shown (the new part) | The missing piece was the action "play a sound or change the music". `MusicTest.aMissionChangesTheMusic…` and `MissionActionTest.playASoundOrChangeTheMusicIsTold` show it. I did not re-audit the rest of the requirement (W7's gate audited it). |
| FX_R10.04.32 | W7 | shown | The simulation tells it (`MissionActionTest`). Music changes with a fade, "none" silences, a sound plays once and a loop is refused. A mission naming a sound or piece the game lacks stops the game at the start (`MissionNamesTest`). |
| FX_R15.07 | W3 | shown | Volumes for all, effects and interface (`AudioTest`), and for music only (`MusicTest.theVolumeOfTheMusicSetsTheMusicAndOnlyTheMusic`: music at a quarter, engine unchanged, a change heard at once). |
| FX_R15.11 | W3 | shown | `AudioTest.everySoundIsAFileMadeFromItsParameterFile` runs over every `Sound`, music layers included, and compares the shipped file with what its parameters make. `SoundCheckTest` checks every music layer. |

The other changes on `w9` are:

- eight W8 requirements moved to `W9b` (answer 9);
- five new requirements, FX_R16.16 to FX_R16.20, with origin `Önskemål` (answer 1);
- `manuell:` added to FX_R14.19, which stays `pågår`.

No requirement text that existed before was changed.

### Against `docs/adr/0107` (rule 1, `0009`)

- No `godkänt av` line exists in `krav.yaml` or the W9 gate report, and the signatures section says "None yet."
- The origins of FX_R16.16–16.20 are `Önskemål`, as answer 1 decides. Their statuses did not change: FX_R16.19 is `klar` on its tests, and the other four are `pågår` with `manuell:`.
- FX_R16.17 stays `pågår`, as answer 2 says.
- FX_R14.18 stays `klar` on its tests. Answer 4 confirms the reading only.
- FX_R09.06 is `klar` on tests built after answer 3.
- No requirement is set to `klar` on the strength of an answer. One sentence in the gate report reads more into answer 3 than it covers (N2).

## Findings

### B1 (Brist): the game's decor parallax is untested; FX_R07.11 and FX_R07.03.18 are only partly shown

- **What.** A match draws decor through `GameScene`, which calls `DecorMarks.add(decor, layer, view.width(), view.height(), camera, …)`. I replaced both calls with `DecorMarks.addPlaced(decor, layer, camera, …)`, which is the editor's placement: decor fixed to the field, every layer moving at the field's speed, no parallax. With that change, every test in `:client-core:test` and `:editor-core:test` still passed.
- **Where.**
  - Production code: `client-core/src/main/java/net/force2dev/fysix2/clientcore/internal/GameScene.java` lines 71–72 and 193.
  - The cited tests: `client-core/src/test/java/net/force2dev/fysix2/clientcore/DecorTest.java` lines 84–108 and 110–158 call `DecorMarks.add` directly. Lines 171–206 and 224–268 check a match pane only with the camera at the field's middle, where `add` and `addPlaced` give the same picture.
  - The probe picture `game-decor.png` has no reference image, so the render tests do not catch it either.
- **Why it matters.** FX_R07.11 is about layers moving at different speeds against the camera in the game, and FX_R07.03.18 names parallax as a property of decor. A regression that removes parallax from the game passes every test, so the tests do not show that the game does it, only that a helper it calls can.
- **Fix.** In `DecorTest`, a test where a match pane's camera moves away from the middle (the ship flies, or the shared camera is moved) and the decor's screen position moves by `speed` times the field's movement, against a wall in the same pane. Until that test exists, FX_R07.11 and FX_R07.03.18 should be `pågår`.
- **Also affected.** `grindrapport.md` line 75 says these two "are `klar`: their texts are shown whole by tests". That sentence must be corrected with them; see B2.

### B2 (Brist): the gate report cites an audit file that does not exist in the repository

- **What.** `docs/waves/W9/grindrapport.md` line 75 gives `docs/waves/W9/krav-del-e.md` ("the requirements audit of part E, N1") as the authority that FX_R07.03.18, FX_R07.11 and FX_R11.18 are shown whole. `git log --all -- docs/waves/W9/krav-del-e.md` finds no commit that ever held the file. The `0106` addendum names the same audit as `w9-reports/krav-del-e.md` in the coordinator's scratchpad, which is outside the repository.
- **Why it matters.** The gate report is the document the customer signs. It points to evidence that cannot be read, and the claim it supports is partly wrong (B1).
- **Fix.** Cite this report, or the tests, in place of the missing file. Say that FX_R07.11 and FX_R07.03.18 wait for B1's test, and that FX_R11.18 is shown.

### N1 (Notering): README's frame time row gives the oldest measurement, and none is recorded for `f37d628d`

- README line 58 gives 0.03 % of frames over 16.7 ms, "före W9:s glöd, ljus, stjärnstoft och nät". `docs/adr/0105` line 224 records a later run at `a839665`, with the dust and the grid on: 0.09 %, 99.9th percentile 16.29 ms.
- I found no measurement after part B or after the gate fixes. The gate's `perf` suite does not run `:desktop:frameTime`: `build/perf` holds the step time, particle time and memory only.
- I did not run `frameTime` myself. Other builds were loading the machine, which would distort it.
- The README row does not claim more than was measured, and FX_R19.01 is `pågår`. But the plan's automatic proof for W9 is "Bildtiden enligt FX_R19.01 på referensdatorn", so the gate report needs a run on the gate's commit.

### N2 (Notering): one gate report sentence reads more into answer 3 than it covers

`grindrapport.md` line 87 says "answered by the customer … : the ghost … is now kept and shown per profile, each player racing their own; the people without a profile share one." `0107` answer 3 says explicitly that what a person without a profile sees is not decided by the answer: "That is the builder's choice, recorded in `0106`'s addendum". Following `0009`, the last clause should be marked as the builder's choice.

### N3 (Notering): the package starts close to FX_R19.04's limit

My `./gradlew :desktop:packageCheck` on `f37d628d`, in the scratch worktree:

- It passed: `Fysix2.app` is 67.1 MB, of which Java 51.4 MB, and only macOS arm64 native code is inside (all 12 planted others were named).
- The main menu was drawn **4.82 s** after start (limit 5 s), with 0 warnings or errors logged.

This matches README line 57 ("2,9–4,9 s första gången efter bygget"). A first start this close to the limit is a risk for FX_R19.04 on a slower machine; it is not a W9 requirement.

### N4 (Notering): README does not mention W9

The status sentence at the top of README (line 5) lists W2 to W8 as built and waiting for the customer, and says nothing of W9. "Det här fungerar" has three W9 rows: package, frame time, and world wave/Flykten. I checked those against the tests and my own run, and they claim nothing unshown. The other twelve `klar` W9 requirements (decor, ghost, blocks, dust, light, bent stars, joined panes, help lines and so on) are not listed. That is an omission, not an overclaim.

### What I checked and found in order

- README lines 57–59: package size, start time, unsigned and Mac only (my run); world wave, wave shadow and turning objects; Flykten last in the tether branch (`assets/campaigns`); the star at 6.5 s (`FlyktenTest` line 42 and line 158); three stars for the scripted pilot (line 142); and the way round, waiting and riding the wave all losing (lines 204 and 237).
- The gate report's numbers for Flykten (8.4 s, 6.5 s, warning at 2 s) and Belägringen (51 s, 439), against `FlyktenTest` and `0091` line 207.
- No cited test for a `klar` W9 requirement is `@Disabled` or depends on an assumption. `RenderChainTest` assumes only where a platform's references are missing, and it ran 11 tests and skipped none.

## Verdict

**Not passed as it stands:** two Brister (B1: FX_R07.11 and FX_R07.03.18 are only partly shown, because the game's decor parallax is untested; B2: the gate report cites an audit file that never existed in the repository) and no Hinder. The other 13 `klar` W9 requirements and the four changed requirements of other waves are shown.
