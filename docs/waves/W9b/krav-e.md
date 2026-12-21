# W9b part E: requirements audit (kravrevisor)

Audited at `1a713498` ("walls with a toughness wear away piece by piece"), 2026-12-18, in a detached scratch worktree (`rev-krav-e`). Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them. The audit covers one commit. It keeps FX_R07.07 at `pågår`, adds `docs/adr/0116`, and tags tests with FX_R07.07 and with FX_R11.14, FX_R19.05 and FX_R11.04.

**Verdict: the text of FX_R07.07 is shown by the `sim` tests, and its parts in the level file, the editor and the picture by the `format`, `editor-core` and `client-core` tests. `pågår` is right.** No Hinder. Three Brist, six Notering.

- **B1.** `WornWallTest.theHullLeftInAWallIsPartOfTheStateSum` shows neither wear nor what its name says. It passes when shots do not wear, and it passes when the hull is left out of the state sum.
- **B2.** Two tags on `WornWallEditorTest` name a requirement that the test does not show: FX_R11.04 and FX_R19.05.
- **B3.** The human check cannot be done as the plan words it with what ships. No shipped level has a wall that wears, and `0116` does not tell the tester how to get one.

## What I did

- **What I read.**
  - The commit's diff in `format`, `sim`, `editor-core`, `client-core`, `client-gdx`, `lab` and the docs. I read `Terrain.java` in full. In `Walls.java` I read `breakOff`, `contains` and `standing`; in `Combat`, `Waves`, `World` and `Mover` the parts that wear a wall. I also read `WornMarks.java`, and the commit's changes to `GameView`, `SceneBuilder`, `MapView`, `Radar`, `Particles`, `Dust` and `AutoZoom`.
  - Every test tagged FX_R07.07, in full: `WornWallTest` (8 tagged and 1 untagged), the two new `WallsTest` tests, `WornWallFormatTest` (3), `WornWallEditorTest` (2), `WornMarksTest` (1), the new `GameViewTest` test, and the new `GameRenderTest` test.
  - `0116`. The plan's W9b section (`genomforandeplan.md` lines 341–369): delivery 6, "Automatiskt bevis" and "Mänsklig kontroll".
  - The texts of FX_R07.07 and of the co-tagged FX_R11.14, FX_R19.05 and FX_R11.04 in `krav.yaml`, and their rows in `matris.md`.
  - README's "Det här fungerar". It says nothing about walls that wear.
- **Unfaulted runs.**
  - `./gradlew quick`: passed. `kravCheck`: `414 requirements, 273 done, 366 cited by tests`. That is one more cited than after part D (365). `kravCheck` fails when the generated documents are stale, so `matris.md` and `kravspecifikation.md` are current.
    - FX_R07.07 is `pågår` in `krav.yaml` line 850, in `kravspecifikation.md` line 393, and in `matris.md` line 462. The matrix row lists the eighteen tagged tests, and the "Mänsklig kontroll" column is "–", as for FX_R07.03.15.
    - The W9b row reads 8 / 3 / 5 / 0.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'`: 46 tests, **1 failed**. It is `aWallThatWearsShows…`, which fails with "no reference image … game-worn.png", as expected. Unlike part D, no existing image changes.
  - I looked at `client-gdx/build/render/game-worn.png`. It shows a rock block above a block that wears. Each player has shot a notch into the block that wears from their own side, and the faint grain and a few dust sparks show. Judging the picture is `bildgranskare`'s job, not mine.
- **Faults planted.** I planted one fault at a time with `perl`, and reverted each with `git checkout`. `git status` was clean after each.
  - Faults in `sim` ran `:sim:test --tests '*Wall*'` (75 tests, including `WornWallTest` and `WallsTest`).
  - Faults in `format` ran all of `:format:test` (169 tests). E1 and E2 ran `WornWallEditorTest`.
  - C1 ran `WornMarksTest`, and C2–C4 ran `GameViewTest`. C5 and C6 ran all of `:client-core:test` (731 tests).
  - For R6 and R7, I installed my unfaulted render as the `game-worn.png` reference for a moment. Unfaulted, the test then passed. I ran it under each fault, and then deleted the reference. Nothing was left behind.
- **Not run.** `check`, `soak`, `labb`, and the determinism suites.

### Faults planted

| # | Fault | Where | Result |
|---|---|---|---|
| F1 | A shot that strikes a wall does not wear it | `Combat.java`, shot branch | **Caught** by `shotsWear…` and `whatIsWornAwayIsOpen…` |
| F2 | A beam does not wear | `Combat.java`, beam branch | **Caught** by `aBeamWears…` |
| F3 | A blast does not wear | `Waves.java` line 162 | **Caught** by `aBlastWears…` and `aWornWallWearsTheSameInTwoRuns` |
| F4 | A ship's crash does not wear | `World.java`, ship contact | **Caught** by `aShipThatHitsAWallHardWearsIt` |
| F5 | A loose object's crash does not wear | `World.java`, loose-object contact | **Caught** by `aBeamWears…AndAStone…` |
| F6 | A crash wears below the threshold | `Terrain.java` line 52 | **Caught** by `aBeamWears…AndAStone…` (the 70 e/s stone) |
| F7 | A blast wears over its whole reach, not `wave.damageReach` of it | `Terrain.java` line 78 | **Caught** by `aBlastWears…` |
| F8 | The state sum mixes the piece's number, not its hull | `Terrain.java` line 119 | **Not caught** (B1) |
| F9 | Breaking off does not bring the neighbours' edges into play | `Walls.breakOff` | **Caught** by `WallsTest.aPieceThatBreaksOff…` and `shotsWear…` |
| F10 | A piece's own edges stay in play when it breaks | `Walls.breakOff` | **Caught** by `whatIsWornAwayIsOpen…` and `shotsWear…` |
| F11 | `contains` ignores pieces that are gone | `Walls.standing` line 467 | **Caught** by `WallsTest.aPieceThatBreaksOff…` |
| F12 | A shot wears the next piece, not the one it struck | `Terrain.struck` | **Caught** by three `WornWallTest` tests |
| F13 | A piece breaks at hull 5, so two shots of 10 break 25 | `Terrain.java` line 98 | **Caught** by `aBlastWears…` only. `shotsWear…` passes (N2). |
| F14 | A piece breaks at hull −10, so 35 is needed and not 25 | `Terrain.java` line 98 | **Not caught** (N2) |
| F15 | Each piece gets twice the toughness | `Terrain.java` line 27 | **Caught** by three `WornWallTest` tests |
| G1 | Migration gives a version 9 wall toughness 25 | `LevelV9ToV10` | **Caught** by `WornWallFormatTest` and five `FormatsTest` tests |
| G2 | Migration drops a version 9 `toughness` and does not refuse it | `LevelV9ToV10` | **Caught** by `aWallOfVersionNine…` |
| G3 | The format takes a negative toughness | `LevelChecks.java` line 153 | **Caught** by `aNegativeToughness…` |
| E1 | As G3, run against the editor | `LevelChecks.java` line 153 | **Caught** by `aToughnessBelowZeroIsNamedByTheCheck` |
| E2 | The panel's field is a factor, not points | `FieldTexts.java` | **Caught** by `aWallGivenAToughness…` |
| C1 | No grain dots | `WornMarks.java` line 134 | **Caught** by `WornMarksTest` |
| C2 | A wall that wears is drawn as its whole outline too | `SceneBuilder` | **Caught** by the new `GameViewTest` test |
| C3 | A piece that breaks off throws no sparks | `GameView.java` line 437 | **Caught** by the new `GameViewTest` test |
| C4 | The sparks are white, not the wall's colour | `GameView.java` line 449 | **Caught** by the new `GameViewTest` test |
| C5 | The map leaves out a wall that wears | `MapView.java` line 80 | **Not caught** in 731 tests (N1) |
| C6 | The radar leaves out a wall that wears | `Radar.java` line 246 | **Not caught** in 731 tests (N1). Caught by the image (R6). |
| R6 | As C6, against the image | `Radar.java` line 246 | **Caught**: 173 pixels differ; 46 are allowed |
| R7 | Particles bounce off the walls as built, not the pieces left | `Particles.java` line 323 | **Caught**: 281 pixels differ (N3) |

## Requirement audited

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R07.07 | pågår | W9b | **shown** in `sim`, with the file, the editor and the picture in `format`, `editor-core` and `client-core`; image proof and human check pending | The text is "Förstörbar terräng: väggar som nöts bort av skott, explosioner och skepp." Its parts and their evidence: <br>• **By shots.** A cannon shot wears the piece it strikes, then the one behind (`shotsWear…`). A beam wears where it ends (`aBeamWears…`). F1, F2 and F12 are caught. <br>• **By explosions.** A blast wears the pieces within the reach it hurts in, and none beyond (`aBlastWears…`). F3 and F7 are caught. The test blasts with `Command.Explode`. Bombs, missiles and destroyed ships start their waves through the same `Waves.start` (N5). <br>• **By ships.** A ship that hits hard wears the wall, and a standard wall is not worn (`aShipThatHitsAWallHardWearsIt`). F4 is caught. Loose objects wear it too, and a soft knock does not (F5, F6). <br>• **Worn away ("nöts bort").** A piece breaks off, and what was behind it is open. A ship flies through the hole and touches no wall, and without the hole it is stopped (`whatIsWornAwayIsOpen…`). `WallsTest` holds the edges and the inside (F9–F11). <br>• **Terrain in the game ("förstörbar terräng").** The level file holds the toughness, and version 9 walls get none (G1–G3). The editor sets it (E1, E2). The picture draws the wall as it stands, with grain and dust (C1–C4). The plan's image proof waits for its reference. |

### Is `pågår` right, and what is needed for `klar`?

`pågår` is right. Rule 1 in `CLAUDE.md` would let the tests carry `klar`, since together they show the text. But `0116` line 75 sets a stricter condition: `pågår` until the W9b human check. The plan asks for that check, and for an image approved by `bildgranskare` ("Bilder": "provbilder av … nött terräng").

Before `klar`:

1. `bildgranskare` approves `game-worn.png`. No other image changes.
2. One `golden` commit installs it under `client-gdx/src/test/resources/golden/macos-aarch64/`, rendered from the code that was reviewed. After it, `:client-gdx:renderTest` is green.
3. The tester gets a way to try a wall that wears in a duel (B3).
4. The customer signs the W9b human check, as `0116` line 75 requires. Questions 1–4 (`0116` lines 68–71) may change behaviour. If they do, the tests that assert it change, and this audit has to be repeated for them.
5. B1 and B2 are fixed in the wave. They do not block FX_R07.07's verdict.

### Are the tags where they belong?

| Test | Tags | Judgement |
|---|---|---|
| `WornWallTest.shotsWear…`, `aBlastWears…`, `aShipThatHits…`, `whatIsWornAwayIsOpen…`, `aBeamWears…` | FX_R07.07 | Right: each shows a part of the text |
| `WornWallTest.aWornWallWearsTheSameInTwoRuns` | FX_R07.07 | Right. It is the plan's "en nött vägg nöts lika i två körningar". |
| `WornWallTest.aWallThatWearsPlaysAsItsOutline…` | FX_R07.07 | Acceptable. It shows that cutting a wall into pieces changes nothing until a piece breaks off. |
| `WornWallTest.theHullLeftInAWallIsPartOfTheStateSum` | FX_R07.07 | **Shows nothing of the text** (B1) |
| `WornWallTest.wallsThatWearOverTooManySquares…` | none | Right to leave it untagged: it is the builder's limit |
| `WallsTest`, both new tests | FX_R07.07 | Right: a piece that breaks off opens its square |
| `WornWallFormatTest.aWallsToughness…` | FX_R07.07 | Right |
| `WornWallFormatTest.aWallOfVersionNine…` | FX_R07.07, FX_R11.14 | Right. An older version is read and brought over, and a field it does not know is refused by name. This follows `WormholeFormatTest`. |
| `WornWallFormatTest.aNegativeToughness…` | FX_R07.07, FX_R19.05 | Right. This follows part D: `FormatException` names the file (`source + ": "`), and the test asserts the field. |
| `WornWallEditorTest.aWallGivenAToughness…` | FX_R07.07, **FX_R11.04** | FX_R07.07 is right. **FX_R11.04 is wrong** (B2). |
| `WornWallEditorTest.aToughnessBelowZero…` | FX_R07.07, **FX_R19.05** | FX_R07.07 is right. **FX_R19.05 is wrong** (B2). |
| `WornMarksTest`, `GameViewTest` new test | FX_R07.07 | Right: worn terrain in the game's picture |
| `GameRenderTest.aWallThatWearsShows…` | FX_R07.07 | Right: the plan's image proof. It fails until the `golden` commit, as part D's did. |

### `0116`'s claims against what I saw

| Claim (`0116` line) | Checked how | Holds? |
|---|---|---|
| Toughness in the material; 0 does not wear (11) | G1, E2; `aShipThatHits…` (standard wall) | Yes, tested |
| Format 10; v9 gets 0; a v9 file that names it is refused; blocks too; negative refused (13) | G1–G3; the block loop in `WornWallFormatTest` lines 71–75 | Yes, tested |
| Cut into 16 e pieces; outline edges in play; shared edges come in when the neighbour goes; a hollow cut's stray edge dropped (15) | `WallsTest`, F9–F11 | Yes, tested |
| Plays as its outline until a piece is gone (15) | `aWallThatWearsPlaysAsItsOutline…` | Yes, tested to the bit |
| Shot, beam, blast and crash wear as a ship is hurt (19–23) | F1–F7 | Yes, tested. How much is held only within a factor of two (N2). |
| The wall's own damage factor does not count (23) | read, `Terrain.hit` | Read only. Every test wall has damage 1. |
| A piece whose hull runs out breaks off with `BrokeOff` (25) | every `WornWallTest` test | Yes, tested |
| **The hull of each piece is in the state sum** (25) | F8 | **Not held** (B1) |
| At most 16 384 squares (27) | untagged test | Yes, tested |
| `wornWalls()`; the same list until a piece breaks (29) | `World.wornWalls`, read | The list is tested. The caching is read only. |
| Drawn by its edges in play, with grain at 5 px; sparks scaled to the piece (31) | C1–C4; `WornMarksTest` far zoom | Yes, tested |
| **Sparks and grain "in the colour its material gives"** (31) | read | Not for a red wall (N4) |
| **Map and radar draw it by its edges in play** (31) | C5, C6, R6 | **No client-core test.** The image holds the radar (N1). |
| Particles, dust and camera meet the pieces left; "no test holds it" (31, 55) | R7 | The image holds the particles once it is installed (N3) |
| Editor: `Seghet` in points; a scaled level keeps it (33) | E2; `TransformTest` | Yes, tested |
| "Three of 10 break a piece of 25" (40) | F13, F14 | **Not asserted** (N2) |
| The lab's world scene (53) | not run; `LabTest` read | Not a test: `LabTest` does not assert `varlden` (N6) |
| "Each rule … was planted against, and a test fails without it, but one" (55) | F8, F14, C5, C6 | **Overstated** (B1, N1, N2) |

## Findings

No Hinder. Three Brist, six Notering.

### B1 (Brist): the state-sum test shows neither wear nor the hull in the sum

- **What.**
  - `WornWallTest.java` lines 282–296 fire one shot at a wall of toughness 25 and at a standard wall. They then assert that the two state sums differ.
  - The sums differ for a reason that has nothing to do with wear. `Terrain.hash` (line 116) mixes one value per piece, and a standard wall has no pieces. So the two sums always differ.
  - F1 (shots do not wear) passes this test. F8 (the sum mixes the piece's number in place of its hull) passes all 75 tests.
  - The test is tagged FX_R07.07. `0116` line 47 lists it as "the hull left in a wall is part of the state sum", and line 55 says every rule has a test that fails without it.
- **Why it matters.** `CLAUDE.md` rule 1 says "Märk bara ett test med krav som det visar en del av". This test shows no part of the text. It also does not show what its name says. If the hull falls out of the sum, a replay or a network game can drift silently. That is the plan's concern in "nöts lika i två körningar". `aWornWallWearsTheSameInTwoRuns` compares two runs of the same code, so it cannot see this either.
- **Fix.** Compare two walls that differ only in toughness, for example 25 and 26. Hit each with one shot that breaks nothing. Then the hull is the only difference, and the sums must differ. F8 then fails. Alternatively, drop the tag and the claim.

### B2 (Brist): two editor tags name a requirement the test does not show

- **What.**
  - `WornWallEditorTest.java` line 60 tags `aWallGivenAToughnessInThePanelIsSavedAndReadBackWithIt` with FX_R11.04: "placeras, flyttas, vridas, skalas, kopieras och tas bort". The test places a wall only to set up. Then it asserts a field set in the panel, the save, and the field's unit. Nothing is moved, turned, scaled, copied or deleted. The precedent that holds FX_R11.04, `MotherShipEditorTest.aMotherShipIsPlacedChangedAndSavedAsItIs`, asserts the placed object and a move (line 90). Walls being placed is already shown by `CommandsTest.everyKindOfObjectCanBePlaced…`.
  - `WornWallEditorTest.java` line 79 tags `aToughnessBelowZeroIsNamedByTheCheck` with FX_R19.05: "Felaktiga datafiler ska ge ett felmeddelande som anger fil och fält". The test checks a level being edited in memory, not a data file. The editor's check passes the source `"level"` (`Checks.java` line 33), not a file name. The test asserts the field only. No other `editor-core` test carries FX_R19.05.
- **Why it matters.** Both requirements are `klar`, and the matrix now cites these tests as their evidence (`matris.md` lines 95 and 253). This is the same kind of fault as part D's B2, which was fixed by removing the tags. The verdicts on FX_R11.04 and FX_R19.05 do not change, since their other tests carry them.
- **Fix.** Drop FX_R11.04 from line 60 and FX_R19.05 from line 79. `WornWallFormatTest.aNegativeToughness…` already carries FX_R19.05 rightly.

### B3 (Brist): the human check has no wall that wears to try

- **What.**
  - The plan's human check (`genomforandeplan.md` line 369) says "En spelare provar … den förstörbara terrängen i en duell". FX_R07.07 waits only on that check (`0116` line 75).
  - Every wall in the shipped levels and in the editor's defaults has `"toughness" : 0` (`assets/levels/budvagen.json` line 25, and five other levels). `0116` line 68 says so.
  - The only level with a wall that wears is the probe `client-gdx/src/test/resources/probe/worn.json`, a test resource the game does not offer.
  - `0116` does not say how the tester gets a wall that wears into a duel. The tools exist: the editor sets `Seghet`, and an own level can be played from the game. But nothing tells the tester to use them.
- **Why it matters.** The customer cannot sign the check without a way to do it. A tester who plays the shipped levels sees no destructible terrain at all, and the gate stalls on a question the document never answers.
- **Fix.** Before the gate, either ship a level, or a wall in one, that wears, or write the steps in `0116` or the W9b human-check list. For example: "in the editor, give a wall Seghet 25, save it as your own level, and play a duel on it".

### N1 (Notering): no `client-core` test holds the map or the radar

- **What.** C5 (the map leaves out a wall that wears, `MapView.java` line 80) and C6 (the radar leaves it out, `Radar.java` line 246) each pass all 731 `client-core` tests. With my render installed as the reference, R6 (the same as C6) changes 173 pixels, so the image catches it. No image shows the full map.
- **Why it matters.** It is not in the text of the requirement. But `0116` line 31 states it, and line 55 claims every picture rule but one is held. On the map, a wall that wears could vanish and no test would notice.
- **Fix (optional).** One `client-core` assertion that the map and the radar draw a line for each edge in play. Otherwise, narrow `0116` line 55.

### N2 (Notering): how much a piece takes is held only loosely

- **What.**
  - `0116` line 40 says "three of 10 break a piece of 25". `WornWallTest.java` line 86 asserts only `shotsBefore >= 3`. That counts `Fired` events before the break, and shots still in flight count too.
  - F13 (a piece breaks after two shots) passes `shotsWear…`. Only the blast test catches it.
  - F14 (a piece needs 35, not 25) passes all 75 tests. F15 (twice the toughness) is caught.
- **Why it matters.** Little for the text. But toughness is the one thing a level builder sets, and `0116` line 33 says it is "what each piece … takes before it breaks off". A wear off by 40 % would go unseen.
- **Fix (optional).** Assert that the piece breaks on the third shot's `Hit` or wall strike, not the second or the fourth. Or assert the hull left after one beam of 40 against a toughness of 50.

### N3 (Notering): the image holds more than `0116` says

- **What.** `0116` line 55 says that particles, dust and the camera meeting the pieces left is held by no test, and that what it changes "is only seen". R7 (particles bounce off the walls as built) changes 281 pixels of `game-worn.png`. So the reference image will catch it once it is installed. I did not try dust or the camera.
- **Why it matters.** It is good news, but the decision note understates what is held.
- **Fix (optional).** Say in `0116` that the image holds the particles.

### N4 (Notering): a red wall that wears throws blue sparks and grain

- **What.** `0116` line 31 says the edges are drawn "in the colour its material gives", and that the sparks are "hot in the wall's colour".
  - The edges follow the material: red when damage is above 1 (`WornMarks.addEdges`).
  - The sparks are always `Palette.SOLID` (`GameView.java` line 449), and so is the grain (`WornMarks.java` line 134).
  - `GameViewTest` uses a wall of damage 1 only.
- **Why it matters.** Little. It is picture detail, not part of the text. But `0116` says otherwise for a red wall.
- **Fix (optional).** Take the colour from the wall's material, or reword line 31.

### N5 (Notering): every tested blast is a sandbox `Command.Explode`

- **What.** `aBlastWears…` and `aWornWallWearsTheSameInTwoRuns` blast with `Command.Explode` (`World.java` lines 519–520). Bombs, missiles, destroyed ships and mother ships start their waves through the same `Waves.start`: `Explosions.java` lines 84–149, `MotherShips.java` line 618. I checked that by reading only.
- **Why it matters.** Little. "Explosioner" is shown through the one path all blasts share, and F3 is caught. A blast from a weapon is not tested against a wall that wears.
- **Fix (optional).** One test where a bomb, dropped or shot, breaks a piece.

### N6 (Notering): the lab's measurements of walls that wear are held by `labb`, not by a test

- **What.** `0116` line 53 lists the world scene's measurements under "Tests". `LabTest` asserts thirteen scenes, and `varlden` is not one of them (`LabTest.java` lines 58–130). This is the same as part D's N6. I did not run `labb`.
- **Why it matters.** Little. `flyglabb-domare` reads the report. But the matrix does not count the scene as evidence, and `quick` and `check` would pass if it failed.
- **Fix (optional).** As part D's N6.

## Not checked

- How walls that wear play and look: the pace of wear with the shipped weapons, whether a wall that wears is read as one in play, the 16 e grain, and `0116`'s questions 1–4. That is the W9b human check.
- Walls that wear in a mission, the team modes, Waves, or a recording. `0116` lines 60–64 list these as not checked.
- The picture beyond one look at `game-worn.png`. Judging it is `bildgranskare`'s job.
- The format change and the interfaces, beyond what the tests above show. That is `arkitekturvakt`'s job.
- `labb`, `check`, `soak` and the determinism suites. The dust and camera faults.

## Round 2

Audited at `3cf62855` ("flight-lab review of part E, round 1"), 2026-12-18, in a detached scratch worktree (`rev-krav-e2`). Round 1 audited `1a713498`; its report above is kept as it was. This round reads `git diff 1a713498 3cf62855` (two commits, `2154054e` and `3cf62855`) and `0116`'s sections "Tests", "How to try it" and "Reviews of part E".

**Verdict: `pågår` is still right for FX_R07.07, and its text is still shown.** Round 1's B1, B2 and B3 are answered, and I checked each answer. N2 and the flight lab's new rules are held by new tests, and each test fails under its fault. No Hinder. One Brist and four Notering.

- **R2-B1.** `0116` says two tests show that a broken piece's sparks take a red wall's colour. Neither test shows it. If the sparks are made white again, all 732 `client-core` tests pass.

### What I did

- **What I read.**
  - The whole diff of both commits in `sim`, `format`, `editor-core`, `client-core` and the docs. That includes `Landing.groundIsGone`, `Walls.split` and the cut that uses it, the changes to `Terrain` and `Combat`, `WornMarks` in full, and the `BrokeOff` case in `GameView`.
  - Every new or changed test tagged FX_R07.07, in full. In `WornWallTest`: `twoShotsOfTen…`, `aShotStoppedByABody…`, `aShipLandedOnAPiece…`, the rewritten `aBlastWears…` and `theHullLeft…`. In `WallsTest`: `aPieceUnderANarrowNotch…` and `roughRoundWalls…`. In `WornMarksTest`: `aWallThatWearsKeepsItsMaterialsMarks…`. I also read the spark lines of `GameViewTest.aWallThatWearsIsDrawnAsItStands…` (lines 1420–1461).
  - `0116` in full, and the steps of "How to try it" against the code. Saving is in `EditorModel.open`, `saveAsOwn` and `write` (lines 1210–1420). The game reads own levels in `GameFlow.reloadOwnLevels` and `loadOwnLevels` (lines 863–870, 2128–2146). Own levels are added in `GameData.addOwnLevel` and `checkPlayable`, and offered in `DuelSetup.ownFrom`. F5 is bound in `EditorModel` line 599, and the field's texts are in `assets/text/sv.json` and `en.json` lines 545–546.
- **Unfaulted runs.**
  - `./gradlew quick kravCheck`: passed. `kravCheck` reports `414 requirements, 273 done, 366 cited by tests`, the same as round 1, so the generated documents are current.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'`: 46 tests and 1 failed, `aWallThatWearsShows…`, which has no reference image yet. That is the same as round 1.
  - I converted the new `game-worn.png` to raw RGB and compared it with `cmp` to the `worn.rgb` the image review measured at `1a713498` (scratchpad `bild-e-crops/worn.rgb`). The two are byte-identical. So the code changes since the approval do not change the approved image. I assume from its name, date and size that `worn.rgb` is the whole approved image.
- **Faults planted.** I planted one fault at a time with `perl` and reverted each with `git checkout`. `git status` was clean after each. Faults in `sim` ran `:sim:test --tests '*Wall*'` (80 tests). K2–K4 ran `WornMarksTest`, and K1, K5 and K6 ran all of `:client-core:test` (732 tests).
- **Not run.** `check`, `labb`, `soak`, and the determinism suites. I planted no faults in the dust or the camera.

| # | Fault | Where | Result |
|---|---|---|---|
| S1 | The state sum mixes the piece's number, not its hull (round 1's F8) | `Terrain.java` line 119 | **Caught** by `theHullLeftInAWallIsPartOfTheStateSum` |
| S2 | A piece breaks at hull 5 (round 1's F13) | `Terrain.java` line 98 | **Caught** by `twoShotsOfTen…` and `aBlastWears…` |
| S3 | A piece breaks at hull −10 (round 1's F14) | `Terrain.java` line 98 | **Caught** by `twoShotsOfTen…` and `aBlastWears…` |
| S4 | A hull worn to exactly 0 does not break | `Terrain.java` line 98, `<=` to `<` | **Caught** by `twoShotsOfTen…` (the piece of 20) |
| S5 | A shot stopped by a body still wears the wall behind it | `Combat.java` line 538, `first == wallFirst` to `wallFirst <= 1` | **Caught** by `aShotStoppedByABodyBeforeTheWallDoesNotWearIt` |
| S6 | A blast is measured to the middle of the square | `Terrain.java` line 77, `half` = 0 | **Caught** by `aBlastWears…` |
| S7 | A landed ship never asks whether its ground is gone | `Landing.java` line 37 | **Caught** by `aShipLandedOnAPieceThatBreaksOffFalls` |
| S8 | An edge along a square's side is not split, so it is judged whole as before | `Walls.java` line 336 | **Caught** by `aPieceUnderANarrowNotch…` and `roughRoundWalls…` |
| K1 | A piece's sparks are `Palette.SOLID`, not the wall's colour | `GameView.java` line 449 | **Not caught** in 732 tests (R2-B1) |
| K2 | A wall that wears is drawn in `SOLID` in the game even when it hurts | `WornMarks.java`, `addEdges` | **Caught** by `aWallThatWearsKeepsItsMaterialsMarks…` |
| K3 | The map and the radar draw it in the material's colour | `WornMarks.java`, `addEdges` | **Caught** by the same test |
| K4 | A springy wall that wears loses its dots | `WornMarks.java`, `bounce() > 1` to `> 9` | **Caught** by the same test |
| K5 | The map leaves out a wall that wears (round 1's C5) | `MapView.java` line 80 | **Not caught** in 732 tests (R2-N1) |
| K6 | The radar leaves out a wall that wears (round 1's C6) | `Radar.java` line 246 | **Not caught** in 732 tests (R2-N1). Round 1's R6 showed the image catches it. |

### Round 1's findings

| Round 1 | Answer at `3cf62855` | Checked how | Holds? |
|---|---|---|---|
| B1: the state-sum test shows neither wear nor the sum | `WornWallTest.java` line 375 now compares walls of toughness 25 and 26 after one shot that breaks nothing | S1 | **Yes.** The test fails when the hull leaves the sum. It shows the plan's "nöts lika i två körningar" (plays the same in two runs) as far as the sum goes. The tag is right. |
| B2: FX_R11.04 and FX_R19.05 on `WornWallEditorTest` | Both tags removed (`WornWallEditorTest.java` lines 60 and 79) | `matris.md`: the rows for FX_R11.04 and FX_R19.05 no longer cite the test. Both are still `klar`, on 20 and 67 other tests. | **Yes** |
| B3: no way to try a wall that wears in a duel | `0116` lines 78–80, "How to try it" | Read against the editor and the duel setup. See below. | **Yes**. See R2-N3 for a limit. |
| N1: the map and the radar are not held | "Left" (`0116` line 111) | K5, K6 | Still open (R2-N1) |
| N2: "three of 10 break a piece of 25" not asserted | `twoShotsOfTen…`, line 104 | S2–S4 | **Yes** |
| N3: the image holds more than `0116` says | Listed without an answer (`0116` line 111) | Line 64 is unchanged | Still open (R2-N1) |
| N4: a red wall's sparks and grain | The code was changed: the sparks now take the wall's colour (`GameView.java` line 449) | K1 | The code holds. **The test that is cited does not** (R2-B1). |
| N5: every blast tested is the sandbox's | Listed without an answer | – | Unchanged. It is a Notering, and I do not raise it again. |
| N6: the lab's world scene is under "Tests" | "Left open" | `0116` line 62 | Unchanged (R2-N4) |

**"How to try it", step by step, by reading:**

1. "Open the editor, open a duel level (Grottan, say)". `EditorModel.levels()` lists the shipped levels first, `levels/grottan.json` among them (`GameData.LEVELS`). `open` reads it through `data.read`. Grottan is a duel level of format 5, and it is brought to version 10 with toughness 0.
2. "Select a wall, give it a `Seghet` of 25 in its panel". The field is `Material.toughness`, in points, labelled `Seghet` or `Toughness` (`EditorTexts.java` lines 82–87). `WornWallEditorTest` line 61 sets it through the same `SetField` path.
3. "Save the level under a name of its own". A shipped level is not its own file (`own == false`), so `save()` asks for "save as own" first. `saveAsOwn` writes `banor/<name>.json` and sets `savedOwn`. The level keeps the name "Grottan", because only a level still named as a new level is renamed (`EditorModel.java` lines 1338–1351).
4. "Choose it in the duel's list of levels, where the player's own levels are marked as such". When the editor is left after a save, `GameFlow` lines 389–391 call `reloadOwnLevels`. That reads `banor/` again, judges each level with the fighter (`GameData.checkPlayable`, which runs `Simulations.check`, the cap of 16 384 squares included), and gives the setup the new lists and `ownFrom`. The copy is listed after the shipped levels as "Grottan (egen)" (`setup.ownLevel`, `sv.json` line 84). `EditorWindowTest.aLevelBuiltWithTheMouseAndKeysIsSavedAsOwnAndPlayedFromTheGamesMenu`, which passed in `quick`, holds this path for a level with no wall that wears.
5. "Test play in the editor (F5) flies it alone". F5 is `Command.TEST_PLAY` (`EditorModel.java` line 599).

So a level saved from the editor can be chosen in a duel. I checked this by reading and by the existing test. I did not play it.

### Do the documents agree?

- `krav.yaml` line 850, `kravspecifikation.md` line 393 and `matris.md` line 462 all have FX_R07.07 at `pågår`. The matrix row lists 24 tests, the same 24 that carry `@Krav("FX_R07.07")`: 11 in `WornWallTest`, 4 in `WallsTest`, 3 in `WornWallFormatTest`, 2 in `WornWallEditorTest`, 2 in `WornMarksTest`, and 1 each in `GameViewTest` and `GameRenderTest`. `kravCheck` passed.
- `0116` "Tests" (lines 41–64) matches the tests for every rule of the simulation and the editor. The exceptions are the picture lines 60, 61 and 64 (R2-B1, R2-N1) and line 62 (R2-N4).
- `0116` line 29 ("within 1 e of its radius", "not asked" until a piece is gone) matches `Landing.java` lines 34–43. Line 27 matches `Walls.split`.
- `0116` line 96 says the image review approved `game-worn.png`. That approval was at `1a713498`. The render at `3cf62855` is byte-identical to it, so the approval still covers the image the `golden` commit would install.
- README's "Det här fungerar" says nothing about walls that wear. Neither commit touches README.

### Findings

No Hinder. One Brist and four Notering.

#### R2-B1 (Brist): no test holds that a broken piece's sparks take the wall's colour, though `0116` says two do

- **What.**
  - Round 1's N4, and the architecture review's B2, said a red wall's sparks were never red. `2154054e` fixed the code: `GameView.java` line 449 now passes `WornMarks.colour(view, piece.wall())`.
  - `0116` line 60 says `WornMarksTest` shows "its pieces' sparks red". `WornMarksTest.java` line 172 only asserts what the helper `WornMarks.colour` returns. It does not check that `GameView` uses the helper.
  - `0116` line 61 says `GameViewTest` shows the sparks "turn the wall's colour". That test's wall has damage 1 (`GameViewTest.java` line 1430), so the wall's colour is `Palette.SOLID`, the same as the colour the fault puts back.
  - Under K1 (`Palette.SOLID` put back at line 449), all 732 `client-core` tests pass. The reference image cannot catch it either, because its worn wall is blue. Lines 105 and 111 record the finding as "Answered", and line 64 says every rule of the picture but one was planted against.
- **Why it matters.** It is picture detail, not the text of FX_R07.07. But this is the kind of claim this audit exists to stop: a document that names a test as evidence for something the test does not show. The fix for a review finding is recorded as held when nothing holds it.
- **Fix.** Do one of these:
  - Give the spark check in `GameViewTest` a wall that hurts (damage > 1), and assert that the sparks turn `Palette.RED`.
  - Or narrow lines 60, 61 and 64 to what the tests hold.

#### R2-N1 (Notering): the map, the radar and the particles are still described wrongly in `0116` line 64

- **What.**
  - K5 (`MapView.java` line 80 removed) and K6 (`Radar.java` line 246 removed) each pass all 732 `client-core` tests, as in round 1.
  - The new test's name ends in `…OneColourOnTheMapAndRadar` (`WornMarksTest.java` line 155), but it calls `WornMarks.addEdges` directly. It holds the helper, not that the map or the radar calls it.
  - `0116` line 64 still says that every rule of the picture but one is held, and that the particles are "only seen". Round 1's R7 showed the image holds the particles once it is installed.
- **Why it matters.** It matters little, and round 1 found the same (N1, N3). The decision note still overstates the map and the radar and understates the image.
- **Fix (optional).** Reword line 64: the map is held by no test, the radar and the particles by the image only. Or add one assertion through `MapView` and `Radar`.

#### R2-N2 (Notering): every new simulation test fails without its rule

- **What.** S1–S8 are each caught, by the test that `0116` lines 45, 52–56 and 58 name for that rule. The seeded test of rough walls names its seed when it fails (`WallsTest.java`, "seed " + seed).
- **Why it matters.** This is a record of what I checked, not a fault. The flight lab's B2 and B3 and round 1's N2 are now held by tests. Each test is tagged FX_R07.07 and shows a part of "nöts bort av skott, explosioner och skepp" (worn away by shots, explosions and ships), or of the hole being open.
- **Fix.** None.

#### R2-N3 (Notering): "How to try it" works for one wall, but not for every wall of Grottan

- **What.**
  - The steps hold, as shown above. But Grottan's ten walls have bounding boxes that cover about 17 700 squares of 16 e together. I worked that out from `assets/levels/grottan.json` and did not run it. The cap is 16 384 (`LevelRules`, `0116` line 31).
  - A tester who gives every wall a `Seghet` would see the editor's check name the excess. The game would then leave the level out and name it in the main menu (`GameFlow.loadOwnLevels`).
  - The saved copy is also called "Grottan", so the duel's list shows "Grottan" and "Grottan (egen)" side by side.
- **Why it matters.** It matters little. The steps say "a wall", and the refusal names its cause. But the tester may want more than one wall that wears, and the human check depends on these steps.
- **Fix (optional).** Add to line 80: "one or a few walls; the frame walls count too", and suggest renaming the level before saving.

#### R2-N4 (Notering): the lab's world scene is still listed under "Tests"

- **What.** `0116` line 62 lists the world scene's measurements among the tests. `LabTest` still does not assert `varlden`. This is round 1's N6, "left open" (line 111).
- **Why it matters.** As in round 1.
- **Fix (optional).** As in round 1.

### Is `pågår` right, and what is still needed for `klar`?

`pågår` is right, and the list from round 1 still applies. Its item 3 (B3) is done and item 5 (B1, B2) is done.

What is left:

1. The `golden` commit of `game-worn.png`. It may come from this code, since the render at `3cf62855` is the image that was approved.
2. The customer's human check of W9b, which can now be done by the steps in "How to try it".
3. A repeat of this audit for any test that the answers to `0116`'s questions 1–5 change.

R2-B1 should be fixed in the wave. It does not block FX_R07.07.

### Not checked (round 2)

- How walls that wear play and look, and a duel actually flown on an own level that has one. I read the path and did not play it.
- Whether a ship that falls from a broken piece looks and feels right.
- Dust and camera faults, `labb`, `check`, `soak`, and the determinism suites.
- The architecture and the picture beyond the faults above. Those are `arkitekturvakt`'s and `bildgranskare`'s jobs.
