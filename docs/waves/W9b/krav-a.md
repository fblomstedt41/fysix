# W9b part A: requirements audit (kravrevisor)

Audited on branch `w9b-a` at `6cf2b6bd`, 2026-12-17, in the worktree `fysix2-w9b`. Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them. This audit covers two commits:

- `5bd2d566`: `docs/adr/0111` records the customer's answer "ja, bygg W9b", and the plan's section "W9b De åtta Kan-kraven" is edited.
- `6cf2b6bd`: side thrusters (`docs/adr/0112`), and FX_R03.14 set to `klar`.

## What I did

- **What I read.**
  - The whole diff of `6cf2b6bd` in `sim`, `format`, `client-core` and the assets, and the four test classes that cite FX_R03.14.
  - `0111`, `0112`, the plan's W9b section and its diff, `0107` answers 8 and 9, and `0009`.
  - The rows of FX_R03.14, FX_R02.01 and FX_R02.05 in `krav.yaml` and `matris.md`.
- **FX_R02.01's evidence.**
  - `git diff f6249d33 6cf2b6bd -- sim/src/test/java/net/force2dev/fysix2/sim/ShipControlTest.java` is empty, so its three tagged tests are unchanged.
  - The matrix row only gains `SideThrustersTest.aClassWithoutSideThrustersTakesNoNoticeOfTheirButtons`.
- **A scratch worktree.**
  - I made a detached worktree at `6cf2b6bd` under my scratchpad (`wt-krav-a`), so the shared worktree was never built in.
  - I planted one fault at a time and reverted each with `git checkout -- .`.
  - `git status` there was empty before I removed the worktree and pruned.
- **Unfaulted runs.**
  - `:sim:test` `SideThrustersTest` (6 tests) and `ShipControlTest` (16): 0 failures.
  - `:format:test` `SideThrustersFormatTest` (3): 0 failures.
  - `:client-core:test` `InputMapperTest` (11) and `ParticlesTest` (9): 0 failures.
  - `./gradlew kravCheck`: `414 requirements, 271 done, 362 cited by tests`. That is one more done and one more cited than at `226b2d88` (W9 round 3: 270 and 361).
  - `./gradlew kravGenerate` left `git status` empty. The committed matrix is what the tool makes from `krav.yaml` and the tags.
- **A probe.** I wrote a scratch test, `SideProbeTest`, and deleted it after the run; it was never in the shared worktree. Its results are under B3 and N1.
- **Not run.** No `check`, `quick`, `soak`, `labb` or `--rerun-tasks`. I did not run `MatchDeterminismTest` or `DeterminismTest`.

### Faults planted

Every fault ran against the test classes named in the last column but one.

| # | Fault | File | Ran | Result |
|---|---|---|---|---|
| S1 | No torque (`turn = 0`) | `Ships.java` | `SideThrustersTest`, `ShipControlTest` | **Caught**: 5 of 6, among them "a turn to the left … expected 0.0842 but was 0.0" |
| S2 | The offset's sign inverted | `Ships.java` | same | **Caught**: 4 of 6, "expected 0.0842 but was -0.0842" |
| S3 | No stabiliser (`stop = 0`) | `Ships.java` | same | **Caught** by the stabiliser test |
| S4 | No cap on the turn | `Ships.java` | same | **Caught**: "expected 5.236 but was 60.6" |
| S5 | No fuel burned by the thrusters | `Abilities.java` | same | **Caught**: "expected 99.9958 but was 100.0" |
| S6 | A class without thrusters pushes sideways at 0.3 of its engine | `Ships.java`, `Abilities.java` | same | **Caught** by `aClassWithoutSideThrustersTakesNoNoticeOfTheirButtons` ("expected 0.0 but was 30.0") |
| S7 | An empty tank does not stop the thrusters | `Abilities.java` | same | **Caught**: "an empty tank pushes no more" |
| S8 | Moment of inertia twice too large | `Ships.java` | same | **Caught**: "expected 0.0842 but was 0.0421" |
| S9 | A landed ship keeps its side state and spin (`World.java` lines 475–476 removed) | `World.java` | the same two, plus `*Landing*` | **Not caught.** All 42 tests in 7 classes pass. See B3. |
| S10 | The push goes the wrong way | `Ships.java` | same | **Caught** by 2 tests |
| S11 | The turn moves the heading but is not reported in `turnRate` | `Ships.java` | same | **Caught** by 4 tests |
| S12 | The stabiliser takes twice as long | `Ships.java` | same | **Caught**: "expected 0.9228 but was 0.9665" |
| C1 | Key `SIDE_LEFT` does not reach `BUTTON_SIDE_LEFT` | `InputMapper.java` | `InputMapperTest` | **Caught** by 2 tests |
| C2 | Exhaust out of the wrong side | `Particles.java` | `ParticlesTest` | **Caught**: "born at the right side" |
| C3 | Exhaust not in proportion to the push | `Particles.java` | `ParticlesTest` | **Caught**: "expected 60 but was 120" |
| D1 | Offset check dropped | `DataChecks.java` | `SideThrustersFormatTest` | **Caught** |
| D2 | Mother-ship check dropped | `DataChecks.java` | `SideThrustersFormatTest` | **Caught** |

In every run where `ShipControlTest` ran (S1–S12), its 16 tests passed. That is expected: they fly classes without side thrusters.

## Requirements audited

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R03.14 | klar | W9b | shown | The text is "Sidomotorer vars kraft inte går genom masscentrum ska kunna ge skeppet vridning som bieffekt". Its parts and their evidence: <br>• A force off the centre of mass turns the ship, by the right amount and in the right direction: `SideThrustersTest` lines 87–105 and 109–126; faults S1, S2, S8 and S11 are caught. <br>• Through the centre it does not turn the ship: lines 116–121. <br>• The turn is a side effect of a sideways push: lines 97–99, 114 and 121; S10 is caught. <br>• "Ska kunna" means a player can do it: the shipped scout has the thrusters (`SideThrustersFormatTest` lines 51–60), and each player has keys and gamepad buttons for them (`InputMapperTest` line 130 and its gamepad test; C1 is caught). <br>The stabiliser, the cap and the fuel are the builder's reading (`0112`), not the requirement's text. Each is tested, and its fault is caught. |
| FX_R02.01 | klar | W1 | shown, unchanged | The three `ShipControlTest` tests are byte-for-byte unchanged, and they pass. For a class without side thrusters the code adds nothing to the turn (`Ships.java` lines 394 and 408–410), and S6 shows that the new test guards it. For the scout, see N1. |

### Should FX_R03.14 have stayed `pågår` with a `manuell:` line?

No.

- Rule 1 allows `klar` on "ett test märkt `@Krav` som visar hela kravet". The requirement's text is a behaviour that can be measured, and the tests above show all of it.
- The plan's human check ("En spelare provar sidomotorerna …", `docs/genomforandeplan.md` line 369) is a gate check of the wave. It is not the only evidence for this requirement.
- The repository's practice agrees. The plan has the customer sign "de … krav i vågen som inget test kan visa" (line 206). In W7 and W8, requirements that the wave's human check plays were set `klar` on tests: for example FX_R03.12, with W8's check "Fyra personer spelar varje läge".
- How the thrusters feel, and whether the builder's stabiliser is the reading the customer wants, stay with the W9b human check. `0112` says so under "Not checked".

### Does the matrix agree with `krav.yaml`?

Yes.

- `kravGenerate` changes nothing.
- The W9b row reads 8 / 1 / 1 / 0.
- FX_R03.14 is `klar` in `krav.yaml` (line 256), in `kravspecifikation.md` and in the matrix.
- FX_R02.05 stays `pågår`, and only gains the `InputMapperTest` citation.

### `docs/adr/0111` against `docs/adr/0009`

| `0009` condition | In `0111` | Verdict |
|---|---|---|
| 1. Question and answer word for word | Q and A quoted (lines 15–17) | The question is quoted. **But** what makes the answer cover "now, before W9's gate, on a branch" is the builder's proposal, and line 9 gives that only in paraphrase (B1). **Assumed, not checked:** that the words are the customer's. |
| 2. Nothing more than the answer covers | "Decides" (line 19) adds "now" and "on the branch `w9b` from `w9`". Neither is in the quoted question. The section that the question names said "Den byggs efter W9:s grind", and `0107` records that as the customer's choice. | Over-reads (B1). |
| 3. "Without own check" | The customer accepted building "enligt planens förslag". Nothing shows that he has read the section, which `0107` line 120 says he had not seen. The plan's edit drops that sentence. | Not marked (B2). |
| 4. The customer told | Line 42 | Stated. I cannot check that it happened. |
| Not a signature | Line 11 | Holds. No requirement is set to `klar` by the answer, and no "godkänt av" is written from it. |

## Findings

No Hinder. Three Brist, six Notering.

### B1 (Brist): `0111` and the plan reverse `0107`'s "after W9's gate" without quoting the words that decide it

- **What.**
  - `0107` lines 112–116 record the customer's answer 9, whose option text is "A new wave after W9's gate and before W10". Its decision is "after W9's gate and before W10". Line 122 adds "Anything of W9's gate, which still comes first".
  - The plan's W9b section, the one that the question "enligt planens förslag" points at, said "Den byggs efter W9:s grind" before `5bd2d566`.
  - `0111` line 19 decides "W9b is built now, on the branch `w9b` from `w9`". The plan (`docs/genomforandeplan.md` line 342) now reads "Den byggs före W10", and the clause about W9's gate is gone.
  - The quoted question asks only "Ska jag börja bygga W9b enligt planens förslag?". What made "now, meanwhile, on its own branch" part of the question is the builder's proposal. `0111` line 9 paraphrases it ("the builder proposed in the session to build W9b meanwhile …") and does not quote it.
  - Neither `0111` nor the plan says that this changes something `0107` recorded as the customer's choice. `0107` has no pointer to `0111`.
- **Why it matters.** `0009` condition 1 asks for the question the customer answered, word for word. Here the operative part of that question is the proposal, and it is paraphrased. Condition 2 asks that nothing more than the answer is entered, and the quoted words alone do not cover reversing the order of a decision recorded as the customer's. "Börja" does suggest now, but the section it names says after the gate. A later reader of the plan sees "före W10" and cannot tell that the customer once chose "after W9's gate".
- **Fix.**
  - In `0111`, quote the builder's message that proposed building W9b while W9's gate waits, on its own branch, word for word.
  - Say plainly that this departs from `0107` answer 9's "after W9's gate", and that the departure rests on that proposal and the answer.
  - Add a one-line pointer to `0111` under `0107`'s answer 9.
  - Keep the plan's sentence saying that W9's gate had been meant to come first, and why it no longer does.

### B2 (Brist): the plan's edit drops "har beställaren inte sett" without putting anything in its place

- **What.** Before `5bd2d566`, `docs/genomforandeplan.md` line 342 said: "målet, leveranserna, bevisen och den mänskliga kontrollen nedan har beställaren inte sett". It now says: "Svaret avgör att vågen byggs som avsnittet står". `0111` line 19 lists "its goal, its eight deliveries, its proof for each kind, and its human check" as decided.
- **Why it matters.** The answer is "ja, bygg W9b". Nothing in the record shows that the customer has read the section. `0009` condition 3 asks that acceptance without the customer's own check is written on the line. As edited, the plan reads as if the customer has endorsed the section's content. `0111` line 23 takes this back only for the human check.
- **Fix.** In the plan and in `0111`'s "Decides", add that the customer accepted the section without saying that he had read it, "utan egen kontroll" in `0009`'s words. Or have him confirm that he has read it, and quote that.

### B3 (Brist): "A landed ship. Its side thrusters do nothing" is not what the code does, and no test covers it

- **What.**
  - `0112` line 31 says a landed ship's side thrusters "do nothing".
  - In `World.java`, `abilities.use` (line 461) burns the thrusters' fuel (`Abilities.java` lines 101–105). Only after that, in the landed branch, does the step zero `side` and `sideSpin` (lines 475–476).
  - My probe landed a fighter with thrusters (force 1 100) on a floor and held the left side button for 120 steps. The ship stayed landed and did not move or turn. Fuel went from 100.0 to 99.5: the full share for a second, burned for nothing.
  - Fault S9 removes lines 475–476. Every test of `SideThrustersTest`, `ShipControlTest` and `*Landing*` still passes.
- **Why it matters.** The decision note claims a behaviour that is not the code's behaviour and is not shown. A player resting on a pad who touches O or P loses fuel without any effect. This is no part of FX_R03.14's text, so the requirement's verdict stands.
- **Fix.** Either zero `side` for a landed ship before the burn, for example in `Ships.steer` or before the burn in `Abilities.use`, or change the note to say the thrusters burn but do not push. Either way, add a test that a landed ship holding a side button neither moves, turns nor burns, or burns by the stated share.

### N1 (Notering): with the scout, the whole turn reaches twice the class's rate, and takes 0.5 s to stop

- **What.**
  - `Ships.state` reports `turnRate[i] + sideSpin[i]` (`Ships.java` line 501), and only `sideSpin` is capped (line 418).
  - In my probe, a fighter class with thrusters (offset 6) steered left and held the left side button for two seconds. The whole turn was 10.472 rad/s, against the class's 5.236. After both were let go, the turn took 60 steps (0.5 s) to fall under 1 % of the class's rate.
  - FX_R02.01 says: "vinkelhastigheten når skeppsklassens maxvärde inom 0,1 s och upphör inom 0,05 s när tangenten släpps. Ingen rotationströghet som förval". The scout is a shipped class.
  - `0112` line 25 says the pilot's steering is unchanged and "the turn from the thrusters lies on top of it". It does not say that the sum can be twice the class's rate.
- **Why it matters.** FX_R02.01's tests use classes without thrusters, so they still hold. Whether the scout's whole turn may exceed "skeppsklassens maxvärde" and keep turning after the key is released is a reading of FX_R02.01. Neither the customer nor a test has settled that reading.
- **Fix.** Say it in `0112` with the figures, and put it to the customer at W9b's human check. Or cap the whole turn at the class's rate.

### N2 (Notering): during an afterburner burst the side thrusters burn no fuel

- **What.** The burn is inside `if (burns && ships.burst[i] == 0)` (`Abilities.java` line 101), so while a burst burns, the side thrusters' share is not burned. The scout carries an afterburner. `0112` line 29 says they burn "by their force's share of the engine's", with no exception. I read this; I did not run it.
- **Fix.** Burn the side share outside the burst condition, or state the exception in `0112`.

### N3 (Notering): two tags cite requirements whose text the test does not show

- **What.**
  - `ParticlesTest.sideThrustersBlowOutOfTheSideAwayFromTheirPushInProportionToTheirForce` (`ParticlesTest.java` line 54) is tagged FX_R03.14. It shows where the exhaust is drawn, and FX_R03.14's text says nothing about exhaust or the picture.
  - `SideThrustersTest.aClassWithoutSideThrustersTakesNoNoticeOfTheirButtons` (line 161) is tagged FX_R02.01. It shows that the new buttons leave a class without thrusters alone. That is a guard of FX_R02.01, not a part of its text.
- **Why it matters.** Rule 1: "Märk bara ett test med krav som det visar en del av". Neither tag makes a requirement look more done than it is: FX_R03.14 is shown without the particles test, and FX_R02.01 by its own three tests.
- **Fix.** Drop the FX_R03.14 tag from the particles test, or tag it with the picture's requirement if there is one. The FX_R02.01 tag on the guard can stay if the builder says in `0112` that it is a guard.

### N4 (Notering): `0112` names fewer tests than the matrix cites

- **What.** `0112` line 67 says "FX_R03.14 is shown by `SideThrustersTest` and `SideThrustersFormatTest`". The matrix also cites `InputMapperTest` and `ParticlesTest` for it, as the note's own list under "Tests" (lines 45–58) does.
- **Fix.** Name all four classes in line 67, or three if N3's tag is dropped.

### N5 (Notering): "every sum of before W9b holds" and "a recording … reads as it did" say more than is shown

- **What.**
  - `0112` line 35: `side` and `sideSpin` enter the sum for every ship of a class with thrusters, whether or not the buttons are used (`Ships.java` lines 521–525). So every sum of a match with a scout changes. The recorded reference sums still hold only because, as far as I can see, none of them flies a scout. I did not run those tests.
  - Line 21: a recording made before W9b parses as before. But `DuelRecording` (line 36) puts `data/ships/scout.json` in the data checksum, and that file changed. So `Playback` refuses such a recording as made with other data. I read this; I did not run it.
- **Fix.** Write "every recorded reference sum holds, as none flies a scout; a match with a scout sums differently". For the recording, say that its buttons read as before, but the changed data refuses its playback.

### N6 (Notering): the fuel test's empty-tank leg depends on the ship spinning

- **What.** Under fault S1 (no torque), `theThrustersBurnFuelByTheirShareOfTheEngineAndAreDeadOnAnEmptyTank` failed at line 181 with 57.67 fuel left, not at its burn check. Without the spin, the ship's push over 200 s does not average out and takes it toward the edge of the level, and the tank does not empty in the computed number of steps. The test is right as it stands. But a later change to the spin could make it fail for a reason that has nothing to do with fuel.
- **Fix (optional).** Run the empty-tank leg with offset 0, so that the ship goes straight sideways, or empty the tank with the engine first.

## Not checked

- How the thrusters feel, whether the scout's values (650, 1 e, 0.5 s) are right, and whether the exhaust reads as a push. That is the W9b human check, and only a person can judge it.
- The gamepad's d-pad on a real gamepad, `GdxGamepads`, and `GameView`'s call of `emitSideExhaust` in a running game.
- `SettingsEditor.withMissingKeys` giving the new keys to an old settings file. The code is generic and older than this part, and no test names the side keys. I did not run it.
- `MatchDeterminismTest`, `DeterminismTest`, the flight lab, and whether the plan's "flyglabbets scener för de nya föremålen" (`docs/genomforandeplan.md` line 361) applies to side thrusters. That is the flight lab judge's call (`docs/waves/W9b/flyglabb-a.md`).
- The format migration `ShipV5ToV6`, and the frozen interfaces, beyond what `SideThrustersFormatTest` and `NullsTest` show. That is `arkitekturvakt`'s.
- That the customer's words in `0111` are his, and that he was told.
