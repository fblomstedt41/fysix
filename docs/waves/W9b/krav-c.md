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

## Round 2

Audited at `14622e99` ("shield in directions as a rule set, each hit on its own side", on top of `9cb87953`, branch `w9b-c`), 2026-12-17, in a detached scratch worktree (`rev-krav-c2`). That worktree was removed and pruned afterwards. Nothing was built in the shared worktree, and this section is the only change I made there.

**Verdict: FX_R06.11 is shown by the `sim`, `format` and `client-core` tests. The plan's image proof is still waiting for its `golden` commit.** No Hinder. One Brist is still open, and there are four new Notering.

- **Round-1 B1 is closed.** A third shot at the open front now goes wholly into the hull, and the test asserts it. Both faults that let an open side be covered are caught.
- **Round-1 B2 is still open, as planned.** Two images have no reference yet: the tagged `game-shield-parts.png` and the untagged `game-shield.png`. So `GameRenderTest` fails 2 of its 44 tests, and `check` stays red until the `golden` commit.
- `klar` may stand on the conditions below.

### What I did

- **What I read.**
  - The whole diff `9cb87953..14622e99` in `sim`, `ai`, `format`, `client-core` and the assets.
  - All of `DirectionalShieldTest` and `DirectionalShieldRulesFormatTest`, the two tagged `GameViewTest` tests, the `GameRenderTest` and `RenderProbe` changes, and `riktad-skold.json`.
  - `0114` as rewritten, and the plan's W9b proof lines (`genomforandeplan.md` lines 362 and 367).
  - The image reviewer's round 2 in `bild-c.md`. It is uncommitted in the shared worktree, and I read it only for its verdict.
- **Unfaulted runs.**
  - `./gradlew quick`: passed. `kravCheck`: `414 requirements, 273 done, 364 cited by tests`, the same as round 1.
  - `kravGenerate` left `git status` empty, so the matrix is current. FX_R06.11 lists ten tagged tests: six in `DirectionalShieldTest`, one in `DirectionalShieldRulesFormatTest`, two in `GameViewTest` and one in `GameRenderTest`.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'`: 44 tests, 2 failed, both with "no reference image" (`game-shield-parts.png`, `game-shield.png`). `game-classes.png` passes, so it is unchanged, as `0114` says.
  - My two rendered images are byte-identical (`cmp`) to the ones in the shared worktree's `client-gdx/build/render/`, which the image review looked at.
- **Faults planted.** I planted one fault at a time with a script and reverted each with `git checkout`.
  - A `sim` fault ran all of `:sim:test`. A fault that `sim` did not catch also ran all of `:client-core:test`.
  - A display fault ran all of `:client-core:test`. The asset fault ran `:format:test`, `:sim:test` and `:client-core:test`.
  - Three faults also ran `GameRenderTest`. For those runs only, the two rendered images were copied in as references and removed afterwards.
  - One probe test (`ZzProbeTest`, a ramming) was written and deleted in the scratch worktree.
- **Not run.** No `check`, `labb`, `soak`, determinism or `ClassBalanceTest` run. I did not check the class-balance table in `0114`; that is `flyglabb-domare`'s.

### Faults planted, round 2

| # | Fault | Where | Result |
|---|---|---|---|
| S1 | Every hit goes to the front part | `Ships.sectorFacing` | **Caught** by five tagged tests (each part, knocked out, cannon, wall, blast) |
| S2 | An open part still absorbs: the hit is taken from the shield's sum | `Combat.hurt` | **Caught**: `aPartKnockedOut…` "all 40 into the hull: expected 30 but was 70" |
| S2b | The strongest part covers an open side (round 1's F2) | `Combat.hurt` | **Caught**, same assertion |
| S3 | Left and right swapped in the simulation | `Ships.sectorFacing` | **Caught** by `eachPart…`, `aCannonShot…` and `aWall…` |
| S4 | A ship that comes back has its sum filled, not its parts (round 1's F13) | `Ships.refill` | **Caught** by `aShipDestroyed…` |
| S4b | A wreck keeps its other parts | `Combat.wreck` | **Caught** by `aShipDestroyed…` (150, not 0) |
| S5a | The rule not applied to the computer's ships (slot ≥ players) | `Ships.directional` | **Not caught** by `sim`, `client-core` or `GameRenderTest`. See N8. |
| S5b | The rule not applied to the scout | `Ships.directional` | Not caught by `sim` or `client-core`. **Caught by both new images** once they are references. See N8. |
| S6 | A wall is taken on the side ahead of the flight | `Combat.impact` | **Caught** by `aWall…` |
| S7 | A ramming always goes to the front part | `ShipCollisions` | **Not caught** by `sim` or `client-core`. My probe failed under it and passed without it (target's left 50 → 10.4, rammer's front 50 → 10.4). See N7. |
| S8 | A blast always goes to the front part | `Waves` | **Caught** by `aBlast…` |
| S9 | A projectile always goes to the front part (round 1's F8) | `Combat` shot path | **Caught** by `aCannonShot…` |
| S10 | The simulation ignores the rule's field | `Rules` | **Caught** by every tagged `sim` test |
| D1 | The shipped `riktad-skold.json` has the field false | asset | **Caught** by the tagged format test and both tagged `GameViewTest` tests |
| C1 | The HUD's L and R figures swapped (round 1's C5) | `GameView` | **Caught** by `theLeftPart…` |
| C2 | Arcs mirrored about the ship's axis: left drawn on the right (round 1's C3) | `GameScene.shieldParts` | **Caught** by `theLeftPart…` |
| C3 | Arcs that do not turn with the ship (round 1's C4) | `GameScene.shieldParts` | **Caught** by `theLeftPart…` |
| C4 | Arcs mirrored across the screen's x axis (sine negated) | `GameScene.shieldParts` | Not caught by `client-core`. **Caught by both new images** once they are references. See N9. |
| C5 | A knocked-out part still drawn | `GameScene.shieldParts` | **Caught** by `aShieldInDirectionsIsShown…` |

### Requirement audited, round 2

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R06.11 | klar | W9b | **shown** (image proof pending) | <br>• **Front, two sides, back:** `eachPart…` (laser), `aCannonShot…`, `aWall…`, `aBlast…`. S1, S3, S6, S8 and S9 are caught. <br>• **Knocked out:** `aPartKnockedOut…` now hits the open front again and asserts the whole 40 in the hull and the other three at 50. S2 and S2b are caught. <br>• **Each on its own:** the same test, turned, shows the full back taking the next hit, and every side test asserts that the other three keep theirs. <br>• **In the game:** the shipped rule set has it (`DirectionalShieldRulesFormatTest`; D1 is caught). The HUD and arcs show each part on its side, and a knocked-out part is not drawn (`GameViewTest`; C1, C2, C3 and C5 are caught). <br>• **Image proof (plan, "Bilder"):** approved by the image review in round 2, but not installed (B2). |

### Round-1 findings

| Finding | Now |
|---|---|
| B1: no hit on an open side | **Closed.** `DirectionalShieldTest.java` lines 125–129. S2 and S2b are caught. |
| B2: tagged image test fails until the golden commit | **Open, as planned.** It is the same situation, now with two images (`game-shield.png` too). See the conditions below. |
| N1: which part takes a hit, tested for the beam only | **Mostly closed.** The cannon, wall and blast are now tested (S6, S8, S9 caught). A ramming and a loose object are not (N7). |
| N2: parts after respawn not guarded | **Closed.** S4 is caught. |
| N3: display sides not checked | **Closed** for the HUD, a mirror about the ship and a missing turn (C1, C2, C3). A mirror across the screen's x axis rests on the images (N9). |
| N4: tag on the shared-damage test | **Closed.** The tag is removed. The same point now applies to another test (N10). |
| N5: the editor does not write the field | **Still open, in a new place.** `0114` says it "no longer applies: the field is in the rules". But the plan's line 362 asks the editor to read and write the new fields, "sköld per riktning" among them. No code writes a rule file either (no `writeRules`). This belongs to the W9b gate, not to FX_R06.11's text. |
| N6: uncommitted changes not audited | **Closed.** They are in `14622e99` and audited here. |

### May `klar` stand before the golden commit?

Yes. The requirement's text rests on the `sim` tests, and the display rests on `GameViewTest`. These must still hold:

1. The image review's round 2 (`bild-c.md`) is committed. It approves `game-shield.png` and `game-shield-parts.png`, and it is uncommitted in the shared worktree today.
2. One `golden` commit installs exactly those two images under `client-gdx/src/test/resources/golden/macos-aarch64/`, rendered from `14622e99`'s drawing code. My renders are byte-identical to the reviewed ones.
3. After it, `:client-gdx:renderTest` is green. I saw `GameRenderTest` pass 44 of 44 with the two images in place (in the S5a run, which changed neither image). I did not run the rest of `renderTest` that way.
4. If anything changes either picture before it is installed, the images are rendered and reviewed again.
5. If the `golden` commit does not come, the tag on `GameRenderTest` stays on a failing test, and the W9b gate is blocked.

### Are the tags where they belong?

Nine of the ten are right.

- **The text itself:** `eachPart…`, `aPartKnockedOut…`, `aCannonShot…`, `aWall…` and `aBlast…`. Which side a wall or blast strikes is the plain meaning of "its side".
- **The shipped game:** the tagged format test.
- **The display:** the two `GameViewTest` tests and the image the plan asks for.
- **Rightly untagged:** shared damage, recharge, pulse, one whole, the state sum and the other format tests.
- **Questionable:** `aShipDestroyedThroughOnePartKeepsNoShieldInTheOthers` (N10).

### New findings, round 2

No Hinder. No new Brist. Four Notering.

#### N7 (Notering): which part takes a ramming or a loose object is not tested

- **What.** S7 sends every ramming to the front part. It passes all of `:sim:test` and `:client-core:test`.
  - My probe shows that the committed code is right: a fighter rams a target's left, and the target's left part and the rammer's front part take it.
  - `LooseCollisions` (the same `-nx, -ny` pattern) was read, not run or faulted.
- **Why it matters.** `0114` claims "a ramming or a loose object: the side toward the other's centre". The requirement does not name the cause, and four other causes are tested, so the verdict does not rest on this.
- **Fix (optional).** Add a ramming from one side to `DirectionalShieldTest`.

#### N8 (Notering): that the rule reaches every ship is not guarded for the computer's ships

- **What.** S5a lays the shield in parts only for the players' slots. It passes `sim`, `client-core` and `GameRenderTest`. No test runs a computer ship (Waves, a mission's group, a mother ship's fighter) under the rule set.
  - S5b, which leaves out one class (the scout), is caught only by the two images. So it is guarded only once they are installed.
- **Why it matters.** `0114`, "Who has it", says the rule covers the players' ships and the computer's. A Waves match under "Riktad sköld" where the enemies' shields were whole would pass every test. It is not in the requirement's text.
- **Fix (optional).** A sim test of a Waves enemy under the rule set, with four parts.

#### N9 (Notering): one mirror of the arcs is guarded only by the images

- **What.** C4 negates the arcs' y offset. For a ship that points along x, that draws the left arc on the right.
  - `GameViewTest` does not catch it. Its turned ship points along −y, where this mirror leaves the left arc where it was, and the first test checks only that nothing lies ahead of the nose.
  - Both images catch it (793 and 114 pixels differ).
- **Why it matters.** Little, once the `golden` commit is in. Until then nothing guards it.
- **Fix.** None needed beyond the `golden` commit (condition 2).

#### N10 (Notering): the tag on `aShipDestroyedThroughOnePartKeepsNoShieldInTheOthers` shows the builder's choice

- **What.** The test shows two things: a wreck empties every part, and a ship that comes back has four full parts. Both are `0114`'s "Emptied and filled whole", answering the flight lab's B3 and my N2. The requirement's text says nothing about destruction or respawn.
- **Why it matters.** It is the rule "märk bara ett test med krav som det visar en del av", and the same reasoning that removed N4's tag. The test itself is good (S4 and S4b are caught).
- **Fix (optional).** Remove the tag, or say in `0114` why it is a part of FX_R06.11.

### `0114` against what I saw

- **Holds.**
  - The "Tests" list matches the code, the tags and the matrix.
  - "`game-classes.png` is as it was": its render test passes.
- **Overstated.** The "Reviews" entries:
  - "N1: … A cannon test was added" is accurate, but ramming is still untested (N7).
  - "N5: No longer applies" is not quite so (see above).
  - "B2: Answered by the `golden` commit" is still in the future.

### Not checked, round 2

- How the rule set plays, and whether the arcs read at speed. That is the W9b human check, and `0114`'s questions 1 and 2 for the customer.
- `ClassBalanceTest` and the class-balance table in `0114`, the lab's state sum, and the duel bot's weakest-part rule. I read the bot's rule but did not run it.
- A match under the rule set in Waves, a team mode or a recording.
