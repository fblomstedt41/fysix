# W9b part C: requirements audit (kravrevisor)

Audited on branch `w9b-c` at `9cb87953`, 2026-12-17, in the worktree `fysix2-w9b`. Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them. The audit covers one commit: `9cb87953`, "the defender's shield lies in four parts, each hit apart". It sets FX_R06.11 to `klar` and adds `docs/adr/0114`.

**Verdict: FX_R06.11 is partly shown.** No Hinder. There are two Brist and six Notering.

- **B1.** The tests show the hit that knocks a part out. They never show a later hit on the side that is already open. A fault where another part covers that side passes every tagged test.
- **B2.** The tagged image test fails on this platform. It is not skipped, so `check` is red until the `golden` commit.

`klar` may stand while B1 and B2 are fixed in the wave. The conditions are under "May `klar` stand before the golden commit?".

## What I did

- **What I read.**
  - The whole diff of `9cb87953` in `format`, `sim`, `ai`, `client-core`, `client-gdx` and the assets.
  - The four tagged test classes and the commit's changes to `TextWalkTest` and `RenderProbe`.
  - `0114`, and the plan's W9b section (`docs/genomforandeplan.md`, delivery 3 and "Automatiskt bevis": "Simuleringen", "Formaten" and "Bilder").
  - FX_R06.11's rows in `krav.yaml` (line 689), `kravspecifikation.md` (line 337) and `matris.md` (line 459).
  - `Combat.hurt` and `Combat.hit`, the beam's hit, the projectile's hit point (`Combat.java` lines 480–502), `ShipCollisions` (contact point), `Combat.impact` (walls), and the zone, star and wave callers.
  - `Ships.sectorFacing`, `fillShield`, `emptyShield` and `refill`, `Abilities` (the pulse), `GameScene.shieldParts`, `GameView`'s HUD line, and `RenderChainTest.reference`.
  - The image reviewer's untracked `bild-c.md` in the shared worktree, as context for B2.
- **A scratch worktree.**
  - A detached worktree at `9cb87953` under my scratchpad (`rev-krav-c`), so the shared worktree was never built in.
  - I planted one fault at a time with a script and reverted each with `git checkout`.
  - One probe test class (`ZzProbeTest`, three tests) ran there and was deleted before I removed the worktree and pruned. It was never in the shared worktree.
- **Unfaulted runs.**
  - `./gradlew quick`: passed. `kravCheck`: `414 requirements, 273 done, 364 cited by tests`. That is one more done and one more cited than after part B (272, 363).
  - `./gradlew kravGenerate` left `git status` empty, so the committed `matris.md` is current. The W9b row reads 8 / 3 / 3 / 0, and FX_R06.11 lists its six tagged tests.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'` (it renders the probe first): 43 tests, **2 failed** (B2).
- **The probes, against the unfaulted code.**
  - A third laser hit on a front already at 0 goes wholly into the hull: hull 100 → 70 → 30, parts `[0, 50, 50, 50]`.
  - A cannon shot from each side is taken by that side's part: 50 → 35.5 for front, left, back and right in turn.
  - A ramming on the left is taken by the left part: `[50, 0, 50, 50]`, hull 60.6.
  - So the code does what `0114` says for these three. The committed tests show only the first of them, and only for the hit that knocks the part out.
- **Looked at.** `client-gdx/build/render/game-shield-parts.png`, rendered by my run, whole and in an 8× crop of the defender. The HUD reads `Sköld F 4 V 85 B 85 H 71`. The front arc is faint, the right one a little dimmer than the left and the back, and the ship points right. Judging the picture is `bildgranskare`'s job, not mine.
- **Not run.** No `check`, `labb`, `soak` or `--rerun-tasks`. No `MatchDeterminismTest` or `DeterminismTest`. The image tests were not run under any planted fault.

### Faults planted

| # | Fault | File | Ran | Result |
|---|---|---|---|---|
| F1 | Every hit goes to the front part | `Ships.sectorFacing` | all of `:sim:test` (68 suites) | **Caught** by both tagged sim tests ("part 1, side 0: expected 50 but was 10"; "the back took it all") |
| F2 | A knocked-out part's side is covered by the strongest other part | `Combat.hurt` line 709 | all of `:sim:test` and all of `:client-core:test` | **Not caught by any committed test.** Only my probe failed (hull 70, not 30: the left part took the hit). See B1. |
| F3 | The right side ignored: right hits go to the left part | `Ships.sectorFacing` | `:sim:test` | **Caught** by `eachPartOfTheShield…` ("part 3, side 1") |
| F3b | The right part never absorbs | `Combat.hurt` | `:sim:test` | **Caught** by `eachPartOfTheShield…` ("part 3, side 3: expected 10 but was 50") |
| F4 | Left and right swapped | `Ships.sectorFacing` | `:sim:test` | **Caught** by `eachPartOfTheShield…` |
| F5 | Back hits go to the front part | `Ships.sectorFacing` | `:sim:test` | **Caught** by both tagged sim tests |
| F6 | What a part cannot hold spills into the other parts before the hull | `Combat.hurt` | `:sim:test` | **Caught** by `aPartKnockedOut…` ("expected 70 but was 100") and by the untagged recharge test |
| F7 | Damage from no side goes to one part, not shared | `Combat.hurt` | `:sim:test` | **Caught** by `damageFromNoSide…` ("part 0: 40, expected 47.5") |
| F8 | A projectile's hit always goes to the front part (the beam's is still right) | `Combat.hit` | `:sim:test` | **Not caught.** My cannon probe confirmed the fault takes effect: every side's shot went to the front. See N1. |
| F9 | A ramming always goes to the front part | `ShipCollisions` line 135 | `:sim:test` | **Not caught** by a committed test. My ramming probe failed (left part untouched, front emptied). See N1. |
| F10 | When one part hits zero, the whole shield collapses | `Combat.hurt` | `:sim:test` | **Caught** by `aPartKnockedOut…` and the untagged recharge test |
| F12 | The parts are never lowered; only the sum is | `Combat.hurt` | `:sim:test` | **Caught** by both tagged tests and the untagged recharge test |
| F13 | A ship that comes back gets its sum filled but not its parts | `Ships.refill` | `:sim:test` | **Not caught.** See N2. |
| C1 | The HUD shows the sum in place of the parts | `GameView` | all of `:client-core:test` | **Caught** by the tagged `GameViewTest` |
| C2 | A knocked-out part is still drawn, faint | `GameScene.shieldParts` | same | **Caught** by the tagged `GameViewTest` ("expected 3 but was 4") |
| C3 | The arcs mirrored: left drawn on the right | `GameScene` line 265 | same | **Not caught.** See N3. |
| C4 | The arcs do not turn with the ship | `GameScene` line 265 | same | **Not caught.** See N3. |
| C5 | The HUD's L and R figures swapped | `GameView` | same | **Not caught.** See N3. |
| D1 | The shipped `defender.json` has `"directionalShield" : false` | asset | `:format:test`, `:sim:test`, `:client-core:test` | **Caught** by the tagged format test and by `GameViewTest` |

## Requirements audited

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R06.11 | klar | W9b | **partly shown** | The text is "Sköld i riktningar (fram, sidor, bak) som kan slås ut var för sig". Its parts and their evidence: <br>• **A shield in directions: front, sides (two), back.** `eachPartOfTheShieldTakesWhatHitsItsSideAndTheOthersKeepTheirs` turns each of the four sides to a laser in turn. It asserts that only that part drops, from 50 to 10, that the other three keep 50, and that the hull is untouched. F1, F3, F3b, F4, F5 and F12 are caught. Shown, for a beam's hit (N1). <br>• **Knocked out.** `aPartKnockedOutLetsItsSidesHitsThroughWhileTheOtherPartsStillHold` empties the front with two shots. It asserts the front at 0, the hit's 30 left over in the hull, and the other parts at 50. F6 and F10 are caught. **No test then hits the open side again** (B1). <br>• **Each on its own.** The same test turns the ship with its front out and shows the full back taking the next hit. The first test shows each side taking hits apart from the others. Shown. <br>• **In the game.** The shipped defender has it (`DirectionalShieldFormatTest`; D1 is caught). The HUD shows the four parts, and a knocked-out part's arc is not drawn (`GameViewTest`; C1 and C2 are caught). Which arc is which is not checked (N3). <br>• **The plan's image proof.** "provbilder av riktad sköld … godkända av `bildgranskare`": `game-shield-parts.png` is rendered, but its reference is not installed (B2). |

### Are the tags where they belong?

Mostly. One tag is open to question.

- `eachPartOfTheShield…` and `aPartKnockedOut…` show the text itself.
- `DirectionalShieldFormatTest.theShippedDefenderHasItsShieldInDirectionsAndNoOtherClassHas` shows that the game ships the shield, not only that the format has the field. A small gap: its name says "no other class", but it checks four of the eight other files. I read the rest: `enemy-bomber`, `enemy-carrier`, `enemy-drone` and `enemy-minelayer` are older versions without the field, so the migration gives them false.
- `GameViewTest.aShieldInDirectionsIsShownInFourPartsAndAPartKnockedOutIsNot` and `GameRenderTest.aShieldInDirectionsShowsEachPart…` show the requirement to the player. The plan asks for the image.
- `damageFromNoSideIsSharedByTheFourParts` shows the builder's reading of damage that has no side (`0114`, "Damage from no side is shared"), not a part of the text. In part B the audit agreed with leaving such readings untagged: the shrapnel, ramming and state-sum tests (`krav-b.md`, round 2). See N4.
- The untagged tests (recharge, pulse, one whole) show other things. That is right.

### May `klar` stand before the golden commit?

Yes. The requirement's text rests on the `sim` tests, and the display rests on `GameViewTest`. The image is the plan's proof for the wave, not a part of FX_R06.11's text.

These must hold:

1. B1 is fixed in the wave: a test hits a side that is already knocked out.
2. `bildgranskare` approves `game-shield-parts.png` and the changed `game-classes.png`. The untracked `bild-c.md` in the shared worktree says both are approved. Its author must still commit it; I have not audited it.
3. One `golden` commit installs both images under `client-gdx/src/test/resources/golden/macos-aarch64/`, rendered from the same code as was reviewed. After it, `:client-gdx:renderTest` is green.
4. If anything changes the picture before the images are installed (the uncommitted changes in N6 touch the simulation), the images are rendered again and reviewed again.
5. If the image review turns either image down, the tag on `GameRenderTest` stays on a failing test, and the W9b gate is blocked until it is fixed.

### Does the matrix agree with `krav.yaml`?

Yes.

- `kravGenerate` changes nothing.
- FX_R06.11 is `klar` in `krav.yaml`, `kravspecifikation.md` and `matris.md`, with six tests.
- One of the six, `GameRenderTest.aShieldInDirections…`, fails today (B2).

### `0114`'s claims against the code and the tests

| Claim | Checked how | Holds? |
|---|---|---|
| Four parts, each the class's shield; the shield is their sum | first tagged test (50 each, sum 200) | Yes, tested |
| A hit is taken by the part facing the point where a shot or beam struck, two ships touched, or a ship struck a wall | beam: tagged test. Cannon and ramming: my probes. Wall: read. | The code does it. Tested for the beam only (N1). |
| A part at zero lets a hit on its side into the hull | tagged test for the knocking hit; my probe for the next hit | The code does it. The next hit is not tested (B1). |
| Damage from no side is shared by the four parts | F7 | Yes, tested (for a zone; a star and a wave use the same path, read) |
| Recharge: weakest first, `shieldRate` to the whole | untagged test; read | Yes for "the knocked-out part comes back first". I planted no fault in the recharge. |
| Destruction empties every part; a ship that comes back has every part full | read; F13 | Emptying: read. Refilling: the code does it, but no test guards it (N2). |
| The pulse counts the sum over four and empties every part | untagged test (impulse 750, parts all 0) | Yes, tested |
| One hit still destroys | `Combat.hurt` returns before the parts (lines 689–693) | Yes, read; not tested with a defender |
| The defender alone; refused on a mother ship and on a class without a shield | format tests; D1 | Yes, tested |
| `ShipV5ToV6` gives false and refuses a version 5 file that names the field | untagged format test | Yes, tested |
| The state sum takes the parts only for a shield in directions; the lab's sum is unchanged | read | Not run by me (no `labb`) |
| The duel bot judges against the four parts' full sum | `DuelBot` line 222 | Yes, read |
| HUD line `Skrov 210   Sköld F 85 V 85 B 85 H 85` | `GameViewTest`; C1 | Yes, tested |
| Arcs turn with the ship, 60 degrees wide, as bright as the part is full; a knocked-out part not drawn | `GameViewTest` (count, missing part); C2, C3, C4 | Missing part: tested. Turning and side: not tested (N3). Brightness: the image only (B2). |
| "FX_R06.11 is shown by … and the image `game-shield-parts.png`" (`0114`, Requirements) | renderTest | Not yet: the reference is missing (B2) |

## Findings

No Hinder. Two Brist, six Notering.

### B1 (Brist): no test hits a side that is already knocked out

- **What.**
  - `aPartKnockedOutLetsItsSidesHitsThroughWhileTheOtherPartsStillHold` (`DirectionalShieldTest.java` lines 109–130) fires two shots at the front: 50 → 10 → 0, with 30 into the hull. The 30 is only what that one part could not hold, so the shot that knocks the part out is the only hit the test makes on the open side. The second half turns the ship, and the shot lands on the full back.
  - `GameViewTest` fires three shots, 85 → 45 → 5 → 0. Its last shot also lands on a part that still holds something.
  - Fault F2 covers a knocked-out side with the strongest other part. That is a shield that is "knocked out" in name only. All 68 suites of `:sim:test` and all of `:client-core:test` pass. My probe catches it: with the code as committed, a third shot on the open front takes the hull from 70 to 30 and leaves the other parts at 50. Under F2 the hull stays at 70 and the left part drops to 10.
- **Why it matters.** "Kan slås ut" means that once a part is out, its side is open. The test's name says so ("lets its side's hits through"), but its assertions show only the overflow of the knocking hit. By the role's rule, "partly shown" on a requirement set to `klar` is a Brist.
- **Fix.** In `aPartKnockedOut…`, fire once more at the open front before the shield can recharge. Assert that the hull takes the whole 40 and that the other three parts stay at 50. That is four lines; my probe did just this.

### B2 (Brist): the tagged image test fails, it is not skipped, and `check` is red until the golden commit

- **What.**
  - `RenderChainTest.reference` (lines 61–80) uses `assumeTrue`, which skips, only when the platform has no golden folder. `golden/macos-aarch64/` exists, so a missing image is an `assertTrue` failure.
  - My `renderTest` run: `GameRenderTest.aShieldInDirectionsShowsEachPart…` failed with "no reference image /golden/macos-aarch64/game-shield-parts.png". `theFourClassesAreToldApart…` failed with "game-classes.png differs from its reference image: 4463 differing pixels". That second change is intended (`0114`: the defender's four arcs), but its reference is not updated either.
  - So the premise that the new test is skipped until the golden commit does not hold on this machine. `check` is red at `9cb87953`, and the matrix cites a failing test as evidence.
- **Why it matters.** It follows the repository's practice: references come in their own `golden` commit after review, as at W7, W8 and W9. But until that commit, one of the six tagged tests fails, and the plan's image proof is not in place.
- **Fix.** The conditions under "May `klar` stand before the golden commit?". A note in `0114` that the two references await their `golden` commit would keep the note from claiming more than the tree shows.

### N1 (Notering): which part takes a hit is tested only for a beam

- **What.** Every tagged hit is a laser beam, whose hit point is the end of the beam (`Combat.java` line 228).
  - The projectile path computes its own hit point (lines 496–502). Fault F8 sends every projectile hit to the front part, and no committed test fails.
  - The ramming path passes the contact point (`ShipCollisions.java` lines 135–136). Fault F9 sends every ramming to the front, and no committed test fails.
  - My probes show that the committed code is right for both.
  - A related point, read and not measured: ships move before shots in a step (`World.java` lines 487 and 527). A projectile's hit point is where it met the ship during the step. `sectorFacing` measures that point from the ship's centre and heading at the end of the step. For a fast ship, a hit near a 45-degree boundary can therefore be given to the neighbouring part.
- **Why it matters.** The cannon, the rocket and the spreader fire projectiles, and most of the shots a defender takes will be projectiles. The requirement names no weapon, so the verdict rests on the beam. But `0114` claims shots, ramming and walls.
- **Fix (optional).** Run `eachPartOfTheShield…` with a cannon as well as the laser, and add one ramming from a side. The boundary question is for `flyglabb-domare`.

### N2 (Notering): "a ship that comes back has every part full" is not guarded

- **What.** Fault F13 makes `Ships.refill` fill the sum but leave the parts at 0. All of `:sim:test` passes.
- **Why it matters.** Read, not run: under that fault a defender that has died once would show a full shield of 340, but every part would be 0. `hurt` would then send every hit to the hull. `fillWeakestFirst` would never run, because the sum already reads full. The shield in directions would be gone for the rest of the match, and nothing would say so. It is not in the requirement's text, but `0114` claims it.
- **Fix (optional).** Destroy a defender, let it come back, and assert four full parts.

### N3 (Notering): the display is not checked for which arc and which figure is which side

- **What.**
  - `GameViewTest` counts the arcs (4, then 3) and checks that none lies ahead of the nose. Its ship points along x, with three equal parts left.
  - Fault C3 draws the arcs mirrored (left on the right), and C4 does not turn them with the ship. Both pass all of `:client-core:test`.
  - The HUD is checked only with the side figures all 85, so C5, which swaps L and R, passes too.
  - The image test might catch C3 or C4 once its reference is installed. I did not run it under those faults.
- **Why it matters.** A player who reads the wrong side of their own shield is misled. The simulation is right in each case, so the verdict does not rest on this.
- **Fix (optional).** In `GameViewTest`, wear the left part down and check that the HUD's L figure and the arc on the ship's left both show it. Turn the ship and check that the arcs turn.

### N4 (Notering): the tag on `damageFromNoSideIsSharedByTheFourParts` shows the builder's reading, not the text

- **What.** The requirement says nothing about damage that has no side. Sharing it by four is a choice in `0114`. In part B the builder's readings were left untagged, and that audit agreed.
- **Why it matters.** Little. The test is good (F7 is caught), and the other tests carry the requirement. It is a question of consistency with the rule "märk bara ett test med krav som det visar en del av".
- **Fix (optional).** Remove the tag, or say in `0114` why sharing is a part of FX_R06.11.

### N5 (Notering): the plan's "editorn läser och skriver fälten" is open for the shield in directions

- **What.** The plan's proof for the formats asks that the editor read and write the new fields, the shield per direction among them. No ship editor exists yet (FX_R11.20 is `planerad`), and I found no code that writes a ship file. `directionalShield` can only be set by hand in JSON.
- **Why it matters.** It is not FX_R06.11's text. It belongs to FX_R11.20 and to the W9b gate.
- **Fix.** When the ship editor is built, include `directionalShield`.

### N6 (Notering): the shared worktree has uncommitted changes to this part that I have not audited

- **What.** While I worked, `w9b-c` gained uncommitted changes:
  - Changed: `Combat.java`, `Ships.java`, `ShipCollisions.java`, `LooseCollisions.java`, `Mover.java`, `World.java`, `DuelBot.java`, `defender.json`, `DirectionalShieldTest.java` and `MoverTest.java`.
  - New: `ShieldPartsSumTest.java`, and the untracked reports `arkitektur-c.md`, `bild-c.md` and `flyglabb-c.md`.
  - `DirectionalShieldTest` gains two tests tagged FX_R06.11: `aWallIsTakenByThePartThatStruckItNotByThePartAheadOfTheFlight` and `aShipDestroyedThroughOnePartKeepsNoShieldInTheOthers`.
  - They appear to answer the other reviews of part C. The wall test may answer a part of N1.
- **Why it matters.** This audit is of `9cb87953` only. New tagged tests need this audit's check again. Changes to the simulation may change `game-shield-parts.png` before it is installed (B2, condition 4).

## Not checked

- How the shield in directions plays: whether a worn or open side reads at speed, and whether the defender is now too strong. That is the W9b human check, and `0114`'s questions 1 and 2 for the customer.
- A defender in Waves, a team mode or a recording.
- The state sum and the flight lab (`labb` not run), and `MatchDeterminismTest`.
- The images beyond one look at `game-shield-parts.png`. That is `bildgranskare`'s job.
- The format's raise and the frozen interfaces beyond what the tests above show. That is `arkitekturvakt`'s.
