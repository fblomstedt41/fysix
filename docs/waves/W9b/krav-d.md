# W9b part D: requirements audit (kravrevisor)

Audited at `41be91c1` ("wormholes, mouths in pairs that keep the velocity"), 2026-12-17, in a detached scratch worktree (`rev-krav-d`). Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them. The audit covers one commit. It sets FX_R07.03.15 to `pågår`, adds `docs/adr/0115`, and tags tests with FX_R07.03.15 and with FX_R07.09, FX_R11.14, FX_R19.05, FX_R11.04 and FX_R04.24.

**Verdict: the text of FX_R07.03.15 is shown by the `sim`, `format` and `editor-core` tests. `pågår` is right.** No Hinder. Two Brist, six Notering.

- **B1.** The commit changes seven existing editor reference images, and `0115` does not say so. `renderTest` fails 8 of its 45 `GameRenderTest` tests, not 1.
- **B2.** Two tags name a requirement that the test shows nothing of: FX_R07.09 on the pair check, and FX_R11.04 on the rename test.

## What I did

- **What I read.**
  - The whole diff `41be91c1~1..41be91c1`, in `format`, `sim`, `editor-core`, `client-core`, `client-gdx`, `lab`, the assets and the docs.
  - The four tagged test classes in full. The commit's changes to `GameRenderTest`, `RenderProbe`, `TransformTest`, `ExtremeNumbersTest`, `TextWalkTest` and `DustFormatTest`.
  - `Wormholes.java`, the wormhole parts of `LevelRules`, `LevelChecks`, `Editor`, `References`, `Transforms`, `GameView` and `LevelMarks`.
  - `0115`, the plan's W9b section (`genomforandeplan.md` delivery 5, "Automatiskt bevis" and "Mänsklig kontroll"), and the `granssnitt.md` rows the commit changed.
  - The texts of every co-tagged requirement in `krav.yaml`, and the earlier tags on each of them (`matris.md`).
  - README's "Det här fungerar". It says nothing about wormholes.
- **Unfaulted runs.**
  - `./gradlew quick`: passed. `kravCheck`: `414 requirements, 273 done, 365 cited by tests`. That is one more cited than after part C (364).
  - `kravCheck` fails when `matris.md` or the tables in `kravspecifikation.md` are out of date (`KravTool.java` lines 118 and 124). It passed, so both are current.
    - The W9b row reads 8 / 3 / 4 / 0.
    - FX_R07.03.15 is `pågår` in `krav.yaml` line 808, in `kravspecifikation.md` line 386, and in `matris.md` line 461, with fourteen tests.
    - The matrix rows of FX_R07.09, FX_R11.14, FX_R19.05, FX_R11.04 and FX_R04.24 each gain the tests named below. FX_R14.08's row only follows the renaming of `DustFormatTest.everyShippedLevelOfVersionNineOrLaterGivesItsDust`.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'` (it renders the probe first): 45 tests, **8 failed**.
    - `aWormholesMouthsShowAsRings…` fails with "no reference image /golden/macos-aarch64/game-wormhole.png", as expected.
    - Seven editor images differ from their references: `editor.png`, `editor-atmosphere.png`, `editor-team.png` and `editor-mother.png` by 15,993 pixels; `editor-campaign.png` and `editor-campaign-long.png` by 16,138; and `editor-mission.png` by 16,194 (B1).
  - `./gradlew labb`: passed. The world scene's three wormhole measurements hold: 300 e/s out, 10 e off the pair's centre line, and 1 passage. The state sum after 120 s is `0x1e14f245d0ef8b0a`, as `0115` says.
- **Looked at.**
  - `client-gdx/build/render/editor.png` beside its reference. The only differences I saw are a new "Maskhål" button in the third tool row and ". maskhål" in the key line. Both move what follows them.
  - `client-gdx/build/render/game-wormhole.png`: two small three-ring mouths, a flash at the left mouth, and player 1 just above the right mouth. Judging the picture is `bildgranskare`'s job, not mine.
- **Faults planted.** I planted one fault at a time with `perl` and reverted each with `git checkout`. Faults F1–F7 ran `:sim:test --tests '*WormholeTest*'`, and F8 ran all of `:sim:test` (71 suites). Faults C1–C3 ran the tagged `GameViewTest`. E1, E2, D1 and D2 ran their own test class. `git status` was clean after each.
- **Not run.** No `check`, `soak` or determinism suites. The image tests were not run under any planted fault.

### Faults planted

| # | Fault | Where | Result |
|---|---|---|---|
| F1 | A ship that passes comes out at half its x speed | `Wormholes.step`, ship branch | **Caught** by `aShipThatFliesIntoAMouthComesOutAtItsPairAtTheSpeedItHad` |
| F2 | A loose object that passes comes out at half its x speed | `Wormholes.step`, loose-object branch | **Caught** by `aStoneThatReachesAMouth…` |
| F3 | The pair ignored: it comes out at the mouth it went in at | `Wormholes.passes` line 157 | **Caught** by the stone, ship and shot tests |
| F4 | The radius ratio ignored (scale 1) | `Wormholes.passes` line 158 | **Caught** by `aStoneThatReachesAMouth…` (y 2510, not 2505) |
| F5 | The mouth taken as twice its radius | `Wormholes.passes` line 152 | **Caught** by `aStoneThatReachesAMouth…` |
| F6 | Shots do not pass | `Wormholes.step` line 132 | **Caught** by `aShotPassesTooWithNoEvent` |
| F7 | A ship's tether does not snap | `Wormholes.step` line 100 | **Caught** by `aTetherDoesNotReachThroughAWormholeButSnaps` |
| F8 | Four at once: destroyed and landed ships pass; anchored objects and mother-ship parts pass; an object comes out even into a wall or a body; a loose object's tether does not snap | `Wormholes.java` lines 89, 107, 116 and 166 | **Not caught.** All 71 suites of `:sim:test` pass (N1). |
| C1 | Both flashes drawn at the mouth it came out at | `GameView.java` line 435 | **Not caught** (N3) |
| C2 | Rings of a fixed size, not the mouth's radius | `LevelMarks.java` line 200 | **Not caught** (N3) |
| C3 | One ring, not three | `LevelMarks` | **Caught** by `aWormholesMouthsAreDrawn…` |
| E1 | The editor does not pair a mouth when it is placed | `Editor.place` | **Caught** by both `WormholeEditorTest` tests |
| E2 | The pair is not in `References`, so a renamed mouth is not renamed in its pair | `References.java` | **Caught** by `aMouthRenamedIsRenamedInItsPair` |
| D1 | The format takes a radius of 0 or less | `LevelChecks.wormholes` | **Caught** by `aMouthWithoutRoomOrANameOfItsOwn…` |
| D2 | Two mouths with the same name are taken | `LevelChecks.wormholes` | **Caught**, same test |

## Requirement audited

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R07.03.15 | pågår | W9b | **shown** in `sim`, `format` and `editor-core`; image proof and human check pending | The text is "Föremålet maskhål ska finnas: par som flyttar föremål med bibehållen hastighet. Egenskaper: par, radie." Its parts and their evidence: <br>• **Moves objects.** A loose object (`aStoneThatReachesAMouth…`), a ship (`aShipThatFliesIntoAMouth…`) and a shot (`aShotPassesToo…`) come out at the pair. F3 and F6 are caught. <br>• **With the velocity kept.** The stone keeps (200, 0) while going into a mouth of half the size. The ship keeps both components. F1 and F2 are caught. Every tested passage is along an axis (N5). <br>• **Pair.** The format reads and writes `pair` (`WormholeFormatTest`), and the simulation's check refuses a mouth that leads nowhere, to itself, or to a mouth that does not lead back. The simulation sends an object to the named pair (F3). The editor pairs mouths as they are placed and renames the pair with its mouth (E1, E2). <br>• **Radius.** The format refuses a radius of 0 or less (D1). The simulation takes an object in at the radius and scales where it comes out to the pair's radius (F4, F5). The editor's panel sets it, and scaling scales it (`TransformTest`, which iterates every kind). <br>• **In the game ("ska finnas").** The mouths are drawn as three rings, fainter inward, and a passage flashes (`GameViewTest`; C3 is caught, C1 and C2 are not, N3). The plan's image proof waits for its reference (B1). |

### Is `pågår` right, and what is needed for `klar`?

`pågår` is right. Rule 1 in `CLAUDE.md` would let the `sim`, `format` and `editor-core` tests carry `klar`, since together they show the text. But `0115` line 61 sets a stricter condition: `pågår` until the image review has approved the image and the human check has been signed. The plan asks for both for W9b ("Bilder": "provbilder av … maskhål, godkända av `bildgranskare`"; "Mänsklig kontroll": a player tries the wormholes in a duel).

Before `klar`:

1. `bildgranskare` approves `game-wormhole.png` **and the seven changed editor images** (B1).
2. One `golden` commit installs all eight under `client-gdx/src/test/resources/golden/macos-aarch64/`, rendered from the code that was reviewed. After it, `:client-gdx:renderTest` is green.
3. The W9b human check is signed by the customer, as `0115` requires. Its questions 1 and 2 (far side or near side; does a tether snap) may change behaviour. If they do, the tests that assert it change, and this audit has to be repeated for them.
4. B2 is fixed in the wave. It does not block FX_R07.03.15, but it is a false citation on two requirements that are `klar`.

### Are the tags where they belong?

| Test | Tags | Judgement |
|---|---|---|
| `WormholeFormatTest.aLevelHoldsPairedMouths…` | FX_R07.03.15 | Right: pair and radius in the format |
| `WormholeFormatTest.aLevelOfVersionNineHasNoWormholes…` | FX_R07.03.15, FX_R11.14 | Right. FX_R11.14: an older version is read and brought over, and a field it does not know is refused by name ("wormholes"). This follows `DecorFormatTest` and `DustFormatTest`. |
| `WormholeFormatTest.aMouthWithoutRoomOrANameOfItsOwn…` | FX_R07.03.15, FX_R19.05 | Right. The field is asserted (`wormholes[in].radius`), and the file comes from `FormatException` (`source + ": "`). This follows `DecorFormatTest.java` line 129. |
| `WormholeTest` stone, same-each-time, ship and shot tests | FX_R07.03.15 | Right. "The same each time" shows determinism more than the text, but it is the plan's "visar varje beteende". |
| `WormholeTest.aTetherDoesNotReachThroughAWormholeButSnaps` | FX_R07.03.15, FX_R04.24 | The FX_R07.03.15 tag is acceptable. **FX_R04.24 is questionable** (N2). |
| `WormholeTest.aMouthWithoutRoomForAShipRoundItIsAnError` | FX_R07.03.15, FX_R07.09 | Acceptable, with precedent (N4) |
| `WormholeTest.aMouthThatLeadsNowhereOrNotBackIsAnErrorThatNamesIt` | FX_R07.03.15, FX_R07.09 | **FX_R07.09 is wrong** (B2) |
| `WormholeEditorTest.theSecondMouthPlacedIsPaired…` | FX_R07.03.15, FX_R11.04 | Right. FX_R11.04: a mouth is placed and moved (`SetField x`). |
| `WormholeEditorTest.aMouthRenamedIsRenamedInItsPair` | FX_R07.03.15, FX_R11.04 | **FX_R11.04 is wrong** (B2) |
| `GameViewTest.aWormholesMouthsAreDrawn…` | FX_R07.03.15 | Right, but it asserts less than its name (N3) |
| `GameRenderTest.aWormholesMouthsShowAsRings…` | FX_R07.03.15 | Right: the plan's image proof. It fails until the `golden` commit (B1). |

### `0115`'s claims against what I saw

| Claim (`0115` line) | Checked how | Holds? |
|---|---|---|
| A mouth names its pair; any number of pairs (11) | format and editor tests (four mouths in the editor) | Yes, tested |
| Level format 10; v9 gets none; a v9 file naming the field is refused (13) | `WormholeFormatTest`; `FormatsTest` reads the v10 sample | Yes, tested |
| The format checks the name and the radius; the simulation checks the pair (15) | D1, D2; the pair test | Yes, tested |
| Room round a mouth: clear of walls, bodies, **and the path of an orbiting body** (15) | wall and body tested; orbit read (`placement`, shared with anchored objects) | Walls and bodies tested; orbit paths read only (N1) |
| A ship, a shot and a loose object pass (17) | F1–F3, F6 | Yes, tested |
| **A destroyed or landed ship, an anchored object, a mother ship or its parts do not** (17) | F8 | The code does it (`Wormholes.java` lines 89 and 107), but **no test guards it** (N1) |
| Taken back by velocity; passes only from outside; once (19) | stone test ("once, and not back") | Yes, tested |
| Comes out at the far side, scaled, velocity kept (21) | stone test, F4; lab 20 → 10 e | Yes, tested, for passages along an axis (N5) |
| **If the place out is in a wall or a body, it does not pass** (21) | F8 | Read; **not guarded** (N1) |
| A ship's tether snaps with `TetherReleased` broken (23) | F7 | Yes, tested |
| **The tether of a ship that tows it, and a loose object's tether, snap** (23) | F8 (the loose object's) | Read; **not guarded** (N1) |
| `WentThrough` for a ship or a loose object; a shot without an event (25) | stone, ship and shot tests | Yes, tested |
| The lab's sum is still `0x1e14f245d0ef8b0a` (25) | `labb` | Yes, run by me |
| Three white rings at 1, 2/3 and 1/3 of the radius, at 0.7, 0.4 and 0.2; a flash at both mouths (27) | `GameViewTest`; C1, C2 | The ratios and "fainter inward" are tested. **The outer ring at the mouth's edge and the flash at each mouth are not** (N3). |
| Editor: key `.`; pairs with the first unpaired mouth; a rename follows; **the panel offers the level's mouths for the pair** (29) | E1, E2; the image shows the key line | Pairing and rename tested. The pair's choices: read only, and no test covers them for any kind but a ship's (`PathsAndGroupsTest` line 285) (N1). |
| "Tests": the lab's world scene measures a stone (44) | `labb` | Holds, but it is not a test: no `LabTest` asserts the scene `varlden` (N6) |
| "Reference image `game-wormhole.png` (new …)" (45); "shown by … and the image" (61) | `renderTest` | Not yet (B1). And it is not the only image the commit changes (B1). |

## Findings

No Hinder. Two Brist, six Notering.

### B1 (Brist): seven existing editor images change, and `0115` does not say so

- **What.**
  - The new tool adds a "Maskhål" button to the editor's third tool row, and ". maskhål" to the key line (`EditorModel.TOOL_KEYS`, `EditorSession.Tool.WORMHOLE`). Everything after them moves.
  - `renderTest` therefore fails seven tests that passed before: `editor.png`, `editor-atmosphere.png`, `editor-team.png`, `editor-mother.png`, `editor-campaign.png`, `editor-campaign-long.png` and `editor-mission.png`, each by about 16,000 pixels.
  - I compared `editor.png` by eye with its reference (`golden/macos-aarch64/editor.png`). I saw no change except the button and the key line.
  - `0115` names only the new `game-wormhole.png` (lines 45 and 61), and `RenderProbe` lists only that one.
- **Why it matters.** `check` is red in eight places, not one, until the `golden` commit. If only `game-wormhole.png` is reviewed and installed, `renderTest` stays red and the W9b gate is blocked. Seven changed references also need `bildgranskare`'s approval, and they need to be in the same `golden` commit (`CLAUDE.md`, "En referensbild …").
- **Fix.** In `0115`, say that the seven editor images change and why. Send all eight to `bildgranskare`, and install them in one `golden` commit.

### B2 (Brist): two tags name a requirement the test does not show

- **What.**
  - `WormholeTest.java` line 215 tags `aMouthThatLeadsNowhereOrNotBackIsAnErrorThatNamesIt` with FX_R07.09. FX_R07.09 is "Startpunkter ska kontrolleras när banan laddas: en startpunkt inne i en vägg eller kropp, eller där dragningen överstiger Fighterns acceleration, ska ge ett fel". The test is about a mouth's `pair` naming another mouth. It has no start point, no wall, no body and no gravity. The repository's precedent for a check of a name that must exist is `ComputerShipTest.java` line 189, tagged FX_R12.07, FX_R07.04 and FX_R19.05.
  - `WormholeEditorTest.java` line 84 tags `aMouthRenamedIsRenamedInItsPair` with FX_R11.04. FX_R11.04 is "placeras, flyttas, vridas, skalas, kopieras och tas bort". The test places two mouths only to set up, and asserts a rename. No other rename test in the repository carries FX_R11.04: those in `MissionDocumentTest` and `PathsAndGroupsTest` carry FX_R10.12, FX_R12.07 or FX_R11.22.
- **Why it matters.** Both requirements are `klar`, and the matrix now cites these tests as evidence for them. `CLAUDE.md` rule 1: "Märk bara ett test med krav som det visar en del av". The verdicts on FX_R07.09 and FX_R11.04 do not change, since their other tests carry them.
- **Fix.** Drop FX_R07.09 from line 215. If the pair check is to cite more than FX_R07.03.15, FX_R19.05 fits as in `ComputerShipTest`; but `Simulations.check` names the field and not the file, so even that is a stretch. Drop FX_R11.04 from line 84.

### N1 (Notering): several of `0115`'s rules are guarded by no test

- **What.** Fault F8 removed four rules at once from `Wormholes.java`, and all 71 suites of `:sim:test` passed:
  - line 89: a destroyed or landed ship does not pass;
  - line 107: an anchored object or a mother ship's part does not pass;
  - line 166: an object does not come out into a wall or a body, but flies on;
  - line 116: a loose object that goes through snaps the tether that holds it.
  - Also read and not tested: the room check against an orbiting body's path (`LevelRules`, shared `placement`); "the tether of a ship that tows it" (`Tethers.snap`); and the panel offering the level's mouths as the pair's choices.
- **Why it matters.** None of them is in the requirement's text, so the verdict does not rest on them. But `0115` states them as decisions, and line 166 protects against putting a ship inside a wall. A later change could break any of them silently.
- **Fix (optional).** One `sim` test each for a landed ship and an anchored object at a mouth, for a pair whose exit is blocked, and for a tethered cargo that goes through on its own.

### N2 (Notering): the FX_R04.24 tag on the tether test shows a builder's choice

- **What.** `WormholeTest.java` line 144 tags `aTetherDoesNotReachThroughAWormholeButSnaps` with FX_R04.24: "En vajer ska kunna koppla ihop skepp och last, med längd, styvhet och brottgräns, så att lasten svänger och drar i skeppet". The test shows that a wormhole snaps a tether. That is `0115`'s choice (line 23), and it is question 2 for the customer (line 56).
- **Why it matters.** It is the rule "märk bara ett test med krav som det visar en del av", and the same reasoning as part C's N4 and N10, which led to tags being removed. If the customer answers "go through with its ends", the test changes, and FX_R04.24's evidence changes with it for no reason in FX_R04.24's text.
- **Fix (optional).** Drop FX_R04.24 from line 144.

### N3 (Notering): `GameViewTest` asserts less than its name and `0115` say

- **What.** `aWormholesMouthsAreDrawnAsRingsAndAShipGoingThroughFlashesAtBoth` (`GameViewTest.java` lines 1273–1314):
  - It counts two filled white discs (line 1313), but not where they are. Fault C1 draws both at the mouth the ship came out at, and the test passes.
  - It checks the rings' ratios (line 1294) and that they fade inward. It does not check that the outer ring is the mouth's radius on screen. Fault C2 draws rings of a fixed 40 px, and the test passes.
- **Why it matters.** "At both", and the radius as the player sees it, are claimed by the test's name and by `0115` (lines 27 and 43). The image may catch both once its reference is in; I did not run it under these faults. The text's "radie" is shown in `sim`, so the verdict does not rest on this.
- **Fix (optional).** Assert that one flash lies at each mouth's screen place, and that the outer ring's radius is the mouth's radius times the zoom.

### N4 (Notering): FX_R07.09 on the room test is a stretch with precedent

- **What.** `WormholeTest.java` line 177 tags `aMouthWithoutRoomForAShipRoundItIsAnError` with FX_R07.09. A mouth is not a start point. But it is where a ship is put by the game, the check is the same `placement` (wall or body), and `LevelRulesTest.aRaceGateNeedsRoomForAPushedRacer…` and `DoorTest.everyCheckJudgesAPlace…` already carry FX_R07.09 on the same reasoning.
- **Why it matters.** Little; it follows the repository's reading of FX_R07.09. I note it so that the reading is a decision rather than a drift.
- **Fix.** None needed.

### N5 (Notering): every tested passage runs along an axis

- **What.** The stone and the ship fly east (`WormholeTest.java` lines 58 and 101). The tethered ship flies north (line 159). The `GameViewTest` ship and the lab's stone fly east. No test sends anything into a mouth at a slant. The exit-place formula (`Wormholes.java` lines 161–165) mirrors the rim point across a line square to the path. For a slanted path, its only check is reading.
- **Why it matters.** "Bibehållen hastighet" is shown: the velocity is never touched, and F1 and F2 are caught. Where something comes out on a slanted path is the builder's rule, and it is not tested.
- **Fix (optional).** One stone at 45 degrees, asserting its exit place and its unchanged velocity.

### N6 (Notering): the lab's wormhole measurements are guarded by `labb`, not by a test

- **What.** `0115` line 44 lists the world scene's measurement under "Tests". `LabTest` asserts thirteen scenes, but not `varlden` (`LabTest.java` lines 58–130). So `quick` and `check` would pass if the measurement failed. Only `./gradlew labb` fails, since the report says a requirement that does not hold fails the lab. I ran `labb`, and all three measurements hold.
- **Why it matters.** Little. It was so for the W5 measurements in the same scene before, and `flyglabb-domare` reads the report. But it is not the kind of evidence the matrix counts.
- **Fix (optional).** Add `assertRequirementsHold("varlden", n)` to `LabTest`, tagged FX_R07.03.15 among the scene's other requirements, or say in `0115` that it is a lab measurement.

## Not checked

- How a wormhole plays: whether a pilot sees where it leads, and whether coming out at the far side reads as flying through. That is the W9b human check, and `0115`'s questions 1–3.
- Wormholes in a mission, the team modes, Waves, a recording, or a wrapping field. `0115` lists these as not checked.
- The images beyond one look at `editor.png` and `game-wormhole.png`. Judging them is `bildgranskare`'s job.
- The format's raise to version 10 and the interfaces, beyond what the tests above show. That is `arkitekturvakt`'s job.
- `check`, `soak` and the determinism suites.

## Round 2

Audited at `dae81d04` ("wormhole review round 1, part D", on top of `41be91c1`), 2026-12-17, in the same detached scratch worktree (`rev-krav-d`). Nothing is committed. This section is my only change.

**Verdict: FX_R07.03.15 is shown by the `sim`, `format`, `editor-core` and `client-core` tests. `pågår` is still right.** No Hinder and no Brist. Round 1's B1 and B2 are closed. Of the Notering, N1, N2, N3 and N5 are answered, N4 needed nothing, and N6 is left as it was (one sentence of `0115` overstates it). There are three new Notering, N7–N9.

### What I did

- **What I read.**
  - The whole diff `41be91c1..dae81d04` in `sim`, `format`, `client-core`, `editor-core` and the docs.
  - The new `WormholeRulesTest` (`sim`, internal) and the eight new `WormholeTest` tests in full, and the rewritten wormhole test in `GameViewTest`.
  - `0115` as rewritten: the "Decision", "Tests" and "Reviews of part D" sections.
  - `docs/waves/W9b/bild-d.md` (the image review of part D).
- **Unfaulted runs.**
  - `./gradlew quick`: passed. `kravCheck`: `414 requirements, 273 done, 365 cited by tests`. It fails when the generated documents are stale, so `matris.md` and `kravspecifikation.md` are current.
  - In the matrix, FX_R07.03.15 now lists sixteen tests: the fourteen of round 1 and the two new tagged `WormholeTest` tests. No wormhole test remains on FX_R07.09's row except the room test (N4), none on FX_R11.04's row except the placing test, and none on FX_R04.24's row.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'`: 45 tests, 8 failed. They are the same eight as in round 1: `game-wormhole.png` has no reference, and the seven editor images differ.
  - All eight renders at `dae81d04` are byte-identical (`cmp`) to my renders at `41be91c1`. Those renders are in turn byte-identical to `client-gdx/build/render/game-wormhole.png` in the shared worktree `fysix2-w9b`. `bild-d.md` reviewed `41be91c1`, rendered with the same probe. So what was approved is what `dae81d04` draws. I did not have the image reviewer's own files, so this comparison runs through my `41be91c1` render.
  - `./gradlew labb`: passed. The three wormhole measurements hold, and the state sum is `0x1e14f245d0ef8b0a`.
- **Faults planted.** I used the same method as round 1: one fault at a time with `perl`, reverted each with `git checkout`, and checked that `git status` was clean after each.
  - Faults in `Wormholes.java` and `LevelRules.java` ran `:sim:test --tests '*Wormhole*'`, which runs both `WormholeTest` and `WormholeRulesTest` (20 tests).
  - Faults in `World.java` ran all of `:sim:test` (616 tests).
  - Faults in `client-core` ran the tagged `GameViewTest` test. C4 ran all of `GameViewTest`.

### Faults planted, round 2

| # | Fault | Where | Result |
|---|---|---|---|
| R1 | Destroyed and landed ships pass | `Wormholes.step` | **Caught** by `aDestroyedOrLandedShipDoesNotPass` |
| R2 | A mother ship's part passes | `Wormholes.step` | **Caught** by `aMotherShipsPartDoesNotPass…` |
| R3 | An object comes out even when the pair's rim has no room | `Wormholes.passes` | **Caught** by `aRimWithNoRoom…` |
| R4 | It goes on past the rim when the way is not clear | `Wormholes.passes` | **Caught** by `aRimWithNoRoom…` |
| R5 | A shot fired in the step passes | `Wormholes.step` | **Caught** by `aShotFiredInTheStep…` and `aShotFiredAtAMouthsRim…` |
| R6 | The first mouth in the list takes it, not the first one reached | `Wormholes.passes` | **Caught** by `theFirstMouthThePathReaches…` |
| R7 | A loose object's tether does not snap | `Wormholes.step` | **Caught** by `aStoneHeldByATetherSnaps…` |
| R8 | The event carries twice the radius | `Wormholes.step` | **Caught** by `aFlyingShipThatReachedTheMouth…` |
| S1 | The exit place mirrored wrongly on a slanted path, but rightly on an east–west one | `Wormholes.passes` | **Caught** by `aStoneThatGoesInAtASlant…` only |
| S3 | An object that began the step in a mouth passes | `Wormholes.passes` | **Caught** by `aStoneThatStartsInAMouth…` and `aShotFiredAtAMouthsRim…` |
| E6 | No check that a mouth lies inside the field | `LevelRules` | **Caught** by `aMouthThatReachesOverTheFieldsEdgeIsAnError` |
| W1 | `wentThrough` keeps the ship's sling passage | `World.java` line 622 | **Caught** by `aStraightFlightThroughAPairAroundABodyIsNoSling` |
| W2 | `wentThrough` keeps the ship's aerobatics | `World.java` line 623 | **Not caught** in 616 tests (N7) |
| W3 | `wentThrough` keeps the mission's laps and sling | `World.java` line 624 | **Not caught** (N7) |
| W4 | `wentThrough` keeps the step's start for the ship | `World.java` lines 620–621 | **Not caught** (N7) |
| W5 | A loose object's start is not moved to where it came out | `World.java` line 318 | **Not caught** (N7) |
| C1 | Both flashes drawn at the exit mouth (round 1's C1) | `GameView` | **Caught** |
| C2 | Rings of a fixed size (round 1's C2) | `LevelMarks` | **Caught** |
| C3 | One ring, not three | `LevelMarks` | **Caught** |
| C4 | The smallest mouth back at 2 px, not 6 | `LevelMarks` | **Not caught** by any `GameViewTest` test (N8) |
| C5 | The flash a tenth of its size | `GameView` | **Not caught** (N8) |
| C6 | Every mouth drawn 0.1 % higher in y (about 10 e in this test) | `LevelMarks` | Not caught. The test's tolerance is 0.5 px on the distance between the mouths. A shift this small and this even is not worth a test. |

### Round-1 findings

| Finding | Claimed in `0115` | Now |
|---|---|---|
| B1: seven editor images not named | "Answered above" | **Closed.** `0115` line 50 names all seven, and says that all eight images go in one `golden` commit. `bild-d.md` approves all eight. My renders at `dae81d04` are byte-identical to those at `41be91c1`. |
| B2: FX_R07.09 and FX_R11.04 tags | "Removed" | **Closed.** `WormholeTest.java` line 217 and `WormholeEditorTest.java` line 85 carry FX_R07.03.15 only. The matrix agrees. |
| N1: rules no test held | "Answered, as the flight lab's B5" | **Answered for what `Wormholes` does** (R1–R8 caught). The anchored-object rule was removed from the code. `0115` line 17 now says an anchored object never moves. I checked that by reading only: a laid anchored mine gets velocity 0 (`Combat.java` lines 354–355), and blasts and hits skip anchored objects (`Waves.java` line 232, `Combat.java` line 510). **What the world does once told is mostly not held** (N7). The pair's choices in the panel are still read only. |
| N2: FX_R04.24 tag | "Removed" | **Closed.** `WormholeTest.java` line 146. |
| N3: flash places and ring size | "Answered in `GameViewTest`" | **Closed.** C1 and C2 are now caught. The test also checks each mouth's centre, the 1.5 ratio of the two radii, and the 300 e between them. |
| N4: FX_R07.09 on the room test | not mentioned | Unchanged. As round 1 said, no fix was needed. |
| N5: slanted entry | "Answered" | **Closed.** `aStoneThatGoesInAtASlant…` (line 238). S1 is caught by it alone. |
| N6: the lab scene held by `labb` alone | "as the other scenes' are" | **Left, and the reason overstates.** `LabTest` asserts 13 of the 17 scenes. Only `fartak`, `stegtid`, `vapen` and `varlden` are not asserted. So it is not "as the other scenes' are" but "as three other scenes' are". This is small, but it is a claim without evidence. |

### Tags on the new tests

- **Tagged FX_R07.03.15.**
  - `aStoneThatGoesInAtASlant…` shows the velocity kept on any line. Right.
  - `aStoneThatStartsInAMouthLeavesItWithoutPassing` shows the builder's rule "only from outside", which keeps an object from being sent back and forth. It is like round 1's "once, and not back" in the stone test. Acceptable.
- **Untagged.** The five other new `WormholeTest` tests and all six `WormholeRulesTest` tests are left untagged. They show `0115`'s choices: rim, shot age, edge, sling, the tether of a loose object, and what does not pass. That is right by the rule, and it agrees with part C's handling.
- **Still tagged with other IDs.**
  - FX_R11.14 and FX_R19.05 on two format tests: right (round 1).
  - FX_R11.04 on `theSecondMouthPlaced…`: right (round 1).
  - FX_R07.09 on the room test: N4.

### Is `pågår` right, and what is needed for `klar`?

Yes, `pågår` is right. The conditions are round 1's, with one change: the image review is done.

1. One `golden` commit installs the eight approved images under `client-gdx/src/test/resources/golden/macos-aarch64/`, rendered from code that draws as `dae81d04` does. After it, `:client-gdx:renderTest` is green. If anything changes a picture before then, the images are rendered and reviewed again.
2. The customer signs the W9b human check, as `0115` line 68 requires. Questions 1, 2 and 4 may change behaviour or the picture. If they do, the tests that assert it change, and the tags are audited again.

### New findings, round 2

No Hinder. No Brist. Three Notering.

#### N7 (Notering): what the world forgets when a ship goes through is held only for the sling passage

- **What.** `0115` line 23 says a ship that went through has "flown no aerobatics and no mission's lap or sling on it", that "the step's start is where it came out", and that "a loose object's start is likewise where it came out". `World.wentThrough` (lines 619–625) and `looseCollisions.restart` (line 318) do this.
  - W1, which keeps the sling passage, is caught.
  - W2 (aerobatics), W3 (mission laps and sling), W4 (the ship's step start) and W5 (the loose object's start) each pass all 616 `sim` tests.
  - `WormholeRulesTest` shows only that `Wormholes` tells the world (`told`), not what the world then does.
  - I did not probe whether W4 and W5 change anything visible in a step. A wrong step start most likely matters to the sweep tests against walls and ships.
- **Why it matters.** It is not in the requirement's text, so the verdict does not rest on it. But `0115` states it as a decision. It answers the flight lab's B1 for missions and aerobatics too, and that answer is held for the free-flight sling alone. An aerobatics "full loop" or a mission lap for jumping through a pair would pass the tests.
- **Fix (optional).** Extend `aStraightFlightThroughAPairAroundABodyIsNoSling` to assert no `Aerobatics` event. Add one mission test with a lap or sling goal through a pair.

#### N8 (Notering): the smallest ring size and the flash's size rest on the image

- **What.** C4 (the smallest outer ring 2 px, as in round 1) and C5 (the flash a tenth of its size) pass all of `GameViewTest`. `game-wormhole.png` draws its mouths at about 10–13 px, above the 6 px floor, so C4 would most likely not change the image either. I did not run `renderTest` under C4 or C5.
- **Why it matters.** Little. The floor answers the image review's A4, which no image shows. It is a matter of the picture, not of the requirement's text.
- **Fix (optional).** One `GameViewTest` assertion that a mouth of a few e, at far zoom, is drawn with its outer ring at 6 px times the scale.

#### N9 (Notering): `0115`'s "Reviews" lines are mostly accurate, with two overstatements

- **What.**
  - The N6 line says "as the other scenes' are". Thirteen of the seventeen scenes are asserted by `LabTest`.
  - The N1 line says "Answered, as the flight lab's B5", and line 46 says "the world is told of each ship and loose object that went through". That is true of the telling. What the world does after it is held only for the sling (N7).
- **Why it matters.** The decision note is where the customer reads what is shown. The rest of the "Reviews" list matches the code and the tests as I saw them.
- **Fix (optional).** Reword the two lines.

### Not checked, round 2

- How a wormhole plays, and `0115`'s questions 1–4. That is the W9b human check.
- The images beyond the byte comparison. The image review is `bildgranskare`'s, and I did not look at its crops.
- `check`, `soak`, and the determinism and balance suites.
- `arkitektur-d.md` and `flyglabb-d.md` in full. I read only the answers `0115` gives to them.
