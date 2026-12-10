# W8 gate, the requirements audit, round 2

Auditor: `kravrevisor`, 2026-12-10. Audited at `e978efa` (branch `w8`, with the gate's fix rounds merged), in a detached worktree of its own. Round 1's reports (`krav-a.md`, `krav-b.md`, at `a67ae68`) were read for reference. Written in English at the customer's request.

**Scope, as the caller set it:**
- round 1's nine Defects and their notes (A: D1, D2 with note 1, D3, notes 2 and 3; B: D1–D6, N1, N2, N3/K2, N6);
- every test tagged `@Krav` in the fix rounds (`git log a67ae68..e978efa`);
- the rule changes of the fix rounds, against the requirement texts;
- `0088`–`0091` (with `0090`'s addendum), `granssnitt.md` and `moduler.md`.

**Left out, as the caller asked:** branch `w8-bots` is not merged. FX_R12.03, FX_R12.04, FX_R09.09's team bots and FX_R12.09's personality effects in play are for the audit after it. Where I saw something there, it is only noted (N1).

**Verdict in a line:** no obstacle; two defects.
- **D1.** FX_R06.04.11: the jump "i nosens riktning" is now shown at two headings, but only for a ship at rest. A jump that goes along the ship's velocity whenever it moves passes every test I ran.
- **D2.** `0091` says the new description test covers "all 29 shipped levels". It reads the 16 levels of `GameData.LEVELS`, and none of the 13 mission levels. Belägringen's role, the one changed in this round, is outside it. FX_R01.08 is `pågår`, so no status rests on it, but the record claims more than the test shows.

Every other round 1 defect is closed: each fault I planted again was caught by a test of its requirement, and so was at least one new fault from another side.

**Faults planted:**
- 20 of round 1's faults planted again: all 20 caught.
- 30 new faults: 17 caught by the module tests that `quick` runs, 1 more only by the slow `PersonalityTest`, and 12 passed every test I ran.
- Of the 12 that passed, one is D1 and two are D2. The other nine are notes. Each of the nine touches a rule detail, a record's claim, a requirement in progress, or nothing a shipped level has.

## What was checked, and what was not

- **Run by me, at `e978efa`:**
  - `./gradlew quick`: `BUILD SUCCESSFUL in 1m 1s`, `kravCheck: 409 requirements, 251 done, 332 cited by tests`. Load average about 21–25 from another builder's work; 4.8 GB free on the data volume, the same at the end.
  - **50 faults, in 13 runs**, each run with `--rerun` (section 6). A run with several faults put each in another place, aimed at another test, and each failure was matched to its fault by the test's name and message. Every fault that passed was in a run where no test of its clause failed for another reason. The three faults that passed in run S2 (K01, K02, K06) were run again on their own in run S3, against `sim`, `lab`, `ai`, `client-core`, `session` and `editor-core`.
  - `:ai:slowTest --tests '*PersonalityTest'` once, with K19 alone (9 s).
- **Not run:**
  - `check` as a whole, the render tests, `labb`;
  - `TeamBalanceTest`, `ClassBalanceTest` and `SharedFramingTest`'s slow half (`0088`'s and `0090`'s runs are read, not repeated);
  - `:client-core:slowTest`, a window, sound, feel.
- **Read by me:**
  - `0088`, `0089`, `0090` (with its addendum) and `0091` in full;
  - the diffs of `granssnitt.md`, `moduler.md` and `matris.md` since `a67ae68`, and the README's "Det här fungerar";
  - the requirement texts of every ID below in `krav.yaml`, and chapter 3's class table;
  - every test added or changed with `@Krav` in the range (section 3);
  - the production code each fault went into.
- **`krav.yaml`:** `git diff a67ae68 e978efa -- docs/krav/krav.yaml` is empty. No text and no status changed. In the matrix only the lists of tests grew.
- **Worktree:** every fault was put back with `git checkout` of its files. `git status --short` showed only the two round 1 reports the caller had put there, and then this report as well.
- **Assumed, not seen:** what each passed fault would do in a window is told from the code.

## 1. Verdicts

### Round 1's defects and notes

| Finding | Requirement (status) | New test | Round 1 fault planted again | New fault | Verdict |
|---|---|---|---|---|---|
| A D1 | FX_R06.04.11 (klar) | `JumpAndPulseTest.theJumpGoesAlongTheNoseWhicheverWayTheNosePoints` (`:111`) | F12 caught | K01 **passed** | **partly shown (D1)** |
| A D2 | FX_R06.04.05 (klar) | `NewWeaponsTest.theWeaponsTheseTestsFireAreTheWeaponsTheGameShips` | F18, F28, F29 caught | K08 caught | shown |
| A note 1 | FX_R06.04.02, .03 (klar) | the same, and the fan at 120° | F15, F16, F25, F27 caught | – | shown |
| A note 2 | FX_R06.03, in .02's test | the volley with room for 12 | F13 caught | – | holds now |
| A D3 | FX_R07.03.17 (klar) | `MotherShipTest.aHuntingMotherShip…` (`:508`) | F14 caught | K02 passed (N10) | shown |
| A note 3 | FX_R08.04 (klar) | `MotherShipCameraTest.theGamesCameraFrames…ByThatPlayersTeam` | F17 caught | K21 caught | shown |
| B D1 | FX_R09.07 (klar) | `FlagRuleTest.aDroppedFlagIsTakenAgain…` | B1 caught | K03 caught | shown |
| B D2 | FX_R09.08 (klar) | `FlagRuleTest.aDroppedFlagFallsInGravityAndABlastPushesIt` | B2 caught | K07 caught | shown |
| B D3 | FX_R09.01.09 (klar) | `TeamModesTest.aZoneRoundAMoonScoresWhereTheMoonIs…` | B3 caught | K04 caught | shown |
| B D4 | FX_R09.01.07 (klar) | `TeamModesTest.crystalsScoreInABaseOfTheCarriersTeam…` | B6 caught | K05 caught | shown |
| B D5 | FX_R07.13 (klar) | `TeamModesTest.aBallCrushedByAMovingBody…` | B4 caught | K06 passed (N3) | shown |
| B D6 | FX_R12.09 (klar) | `RivalsInTheGameTest`, both, through `Rival.personality()` | B12 caught | K19 caught only by the slow `PersonalityTest` (N1) | shown for this round's scope |
| B N1 | FX_R09.09 (klar) | `TeamGameTest.aFlagMatchOfOnePerson…`: each free place thrusts, turns and fires | B11 caught, now by its own test too | – | closed |
| B N2 | the plan's balance proof | `TeamBalanceTest`'s floor per row | not run by me | – | closed by reading (N12) |
| B N3/K2 | FX_R13.10 (klar) | `TeamClassesGameTest.everyModeWithPlayersChoicesFliesTheClassChosen` | B13 caught | K20 passed (N2) | shown |
| B N6 | FX_R09.01.05–.09 (klar) | `TeamBotsTest` reads its column of kinds | the fault of `0088` (crystals as captures) caught | – | closed |

### Tests newly tagged in the fix rounds

| Requirement (status) | Test(s) | Faults | Shows a part? |
|---|---|---|---|
| FX_R03.04 (klar) | `ClassesAsFlownTest` (`ai`) | K16 caught; K12 not by it (N9) | yes: every pair of classes and loads as a match starts |
| FX_R09.01.05–.09 (klar) | `StrandedInTeamModesTest` ×2; `BroughtBackDryTest` (.05, .07, .08) | K10 caught; K23, K24 passed (N4, N6) | yes: a mode with fuel and no pad plays to its time. These tests show the dry rule, not the modes' own clauses (N13) |
| FX_R09.05, FX_R09.01.04, FX_R06.04.08 (klar) | `BroughtBackDryTest` (race, Waves, tow) | the same | a thin part, as W5's dry tests were tagged (N13) |
| FX_R04.18 (pågår) | `TakingObjectsTest`; `LabTest`'s new scene | K09 passed (N5) | yes, for taking |
| FX_R07.03.09 (pågår) | `JumpAndPulseTest`'s pulse in a zone with no fire | K22 caught | yes |
| FX_R06.04.11, .12, FX_R07.12 (klar) | `LabTest.theJumpThePulseAndAMotherShipsPull…` | K30 caught by the lab only (N14) | yes |
| FX_R08.12 (klar) | `SharedFramingTest` ×2 | K15 passed (N8) | yes: every seat's ship framed clear of the displays |
| FX_R14.17 (klar) | `GameViewTest.shipsShotsMotherShipsTeamRingsAndCarriedFlags…` | K13 caught | yes |
| FX_R16.04 (pågår) | `TeamGameTest.aTeamModesSetupIsTitledByItsMode…` | K14 caught | yes |
| FX_R09.12, FX_R10.02.05, FX_R10.04.37 (klar) | `SamlarenTogetherTest` ×4, `MissionPlayersTest.whatAShipHoldsIsLostWithIt…` | K11, K29 caught; K25, K26 passed (N7) | yes |
| FX_R12.08 (klar) | `BelagringenTest.theTurretAndTheEngineAreNotKnockedOut…` | – | yes: the turret and the engine break up with the core (`:176`–`:177`) |
| FX_R01.08 (pågår) | `ShippedLevelsTest.everyLevelsDescriptionNamesNoRole…`, `TeamLevelsTest.eachTeamLevelsDescription…`, `BelagringenTest.theLevelCallsItsGravityAShelter…` | K27, K28 caught; K17, K18 passed (D2) | yes, for the 16 game levels |

No requirement set `klar` rests on a test that shows less than the record says, with two exceptions: FX_R06.04.11 (D1), and FX_R12.09's chain in `quick` (N1).

## 2. The rule changes against the requirement texts

- **A team-mode ship stranded dry comes back, its load left where it was and its tethers let go** (`0090` H1, B2).
  - No requirement text forbids it. The mode texts (FX_R09.01.05–.09) ask that each mode be playable, and a mode with fuel and no pad now plays to its time.
  - FX_R06.04.08 (the tether) is not contradicted: the tether lets go as a destroyed ship's does.
  - What the tests hold: a landed ship comes back after 2 s and a drifting one after `mode.dryTime`, nothing scores, and the load lies or drifts on with the ship's velocity (K10 caught). In Boll, the ball is let go with the tether.
  - What they do not hold: the way home is reset only along x (N4), and a pad's refuel does not reset the count (N6).
- **Taking needs a clear line** (`0090` N6). This tightens FX_R09.07 and FX_R09.01.07 and contradicts neither. Taking is held. Returning one's own flag through a wall is not (N5).
- **The Scout's engine, 1 900 → 2 150** (`0090` N5). FX_R03.04's 25 % now holds as the classes are flown. This is shown by `ClassesAsFlownTest`, and I saw it bite (K16). The Scout now departs further from chapter 3's acceleration of 280, and no record says so or asks about it (N9).
- **A mission ship's load is lost with it** (`0091` D1). This holds FX_R09.12 for Samlaren played by two to four, and it is shown (K11, K29 caught). One part of the rule is untested: a lost load no longer counts for a goal to collect that has no base. That part also reads FX_R10.02.05's "har tagits" more narrowly (N7). No shipped mission has such a goal.
- **Belägringen's planet removed; its role `none`** (`0091` D4).
  - FX_R01.08 lists "ingen" among the roles, and the description says "Gravitationen spelar ingen roll här: ingen kropp drar, och moderskeppets egen dragning är svag och når bara 700 e ut". The level meets the requirement's words.
  - The only test that guards the role is `BelagringenTest`'s shelter check, which asks only "shelter or not". `ShippedLevelsTest`'s rule that nothing pulls on a level whose role is none never sees this level (D2).
- **Snålskjuts' threshold 449.5** (`0091` D6).
  - The game writes the speed with `Texts.number(…, 0)`, which is `String.format("%.0f")`, rounding half up (`Texts.java:200`). So 449.5 is the least speed the display shows as 450, as `0091` says.
  - The texts keep "minst 450", which is what the player sees, as `0077` did with the fuel meter's 98.
  - FX_R09.16 is `pågår`. No finding.

## 3. The documents

- **README:** "Det här fungerar" has no W8 row. Nothing to strike.
- **`0088`:** every row of its two tables I could plant again was caught as it says (section 1).
  - Its balance table and the floor's catch of B3 are read, not run by me.
  - "read the traits the game gave a bot" is true of `GameMatch`. `Rival.personality()` returns what `Bots.rival` was handed, not what the duel bot inside flies with (N1).
- **`0089`:**
  - Its D2 claim about the drawing order holds (K13).
  - Its account of the safe area, "the pane less the rectangles the displays and the radar take", is built. The test does not hold the radar's half (N8).
- **`0090`:**
  - H1, B1, N5, N6 and N8 hold as far as its tests go.
  - "It holds for every touch of `TeamPlay`: taking a flag or a crystal, and returning one's own dropped flag": the return is not tested (N5).
  - "a pad fills the tank and ends the count": not tested (N6).
  - The addendum's "sets the ship's recorded start to where it is put": the y half is not tested (N4).
  - Its own remark that `JumpAndPulseTest` does not hold the pulse's sparing of its own ship is right (K30, N14).
- **`0091`:**
  - "(all 29 shipped levels)" for `ShippedLevelsTest`'s new test is wrong: 16 (D2).
  - "ShippedLevelsTest asks that nothing pulls on a level whose role is none", in the paragraph on Belägringen, is true of the 16 game levels and not of Belägringen (D2).
  - "does not count for a goal to collect" is held only for a goal with a base (N7).
  - The rest holds against the tests.
- **`granssnitt.md`:** names `Rival.personality()`, bots format 3, `mode.dryTime` with 118 names, and `TetherReleased`'s new sentence. It claims no tests. No finding.
- **`moduler.md`:** the `lab` row says "Scenerna i `Lab.scenes()`" and lists them, but leaves out the new `AbilitiesScene` ("formagor-w8", `Lab.java:35`) (N11).

## Findings

### Obstacle

None. No requirement set `klar` is shown by nothing, and no record claims that something not shown works.

### Defect

**D1. FX_R06.04.11: the jump along the nose is shown only for a ship at rest.**
- **What.**
  - The new test turns the nose to 120° and checks the landing along it (`JumpAndPulseTest.java:111`). Round 1's fault (F12, along +x) is caught.
  - Every jump in every test starts from rest, so a jump that follows the ship's travel rather than its nose cannot be told from a correct one.
- **Where.**
  - K01, in `Abilities.jump` (`Abilities.java:148`–`:149`): with the ship moving faster than 1 e/s, `cos`/`sin` are taken from its velocity instead of its heading.
  - It passed `sim`, `lab`, `ai`, `client-core`, `session` and `editor-core` (runs S2 and S3). The lab's row "angle off the nose" is measured from rest too.
- **Why it matters.**
  - A ship that jumps in flight would land along its path, not where its nose points: that is how the jump is used in a fight, turning across one's own drift.
  - "i nosens riktning" is the clause round 1 found unshown, and it is still shown only for the case where nose and travel cannot differ.
- **Missing.** A jump from a ship moving across its nose (say heading 120°, velocity along +x), with the landing checked along the nose.
- **By rule 1**, FX_R06.04.11 should go back to `pågår`, or the assertion should be added before the gate report.

**D2. `0091` says the new description test covers all 29 shipped levels; it covers the 16 game levels, and no mission level.**
- **What.** `ShippedLevelsTest.levels()` reads `GameData.LEVELS` (`ShippedLevelsTest.java:37`): the 16 levels of the duel, race, Waves and team modes. `0091` says "(all 29 shipped levels)", and its paragraph on Belägringen leans on the rule that nothing pulls on a level whose role is none, which this test applies.
- **Where.**
  - K17: Belägringen's `gravityRole` changed to `sling`, with the description still saying "ingen roll" and no body to sling round. It passed all of `client-core`. `BelagringenTest` only asks "shelter or not".
  - K18: "en slunga" added to Kristallringen's description, whose role is resource. It passed all of `client-core`.
  - The same fault in a game level's text (K27, Fyrklövern) was caught at once.
- **Why it matters.**
  - The role Belägringen was given in this very round is guarded by nothing beyond the shelter check.
  - Thirteen mission levels can say one role and carry another, and the record says a test would see it.
  - FX_R01.08 is `pågår`, so no status is wrong. But this is the kind of claim the gate is to catch.
- **Missing.** Either the two `ShippedLevelsTest` tests read the mission levels too (`GameData`'s mission levels, as `ShippedMatches` reaches them), or an addendum to `0091` corrects "29" to 16 and says that the mission levels' roles are not tested.

### Note

**N1. FX_R12.09 (D6): the game's half is in `quick`; the bot's half only in the slow test.**
- `RivalsInTheGameTest` now reads `Rival.personality()`, which shows that `GameMatch` hands each rival its named bot's traits (B12 caught).
- `RivalBot.personality()` returns the personality `Bots.rival` was handed, not what its duel bot flies with. K19, `Bots.rival` building the duel bot and the keep-away from `NEUTRAL` while keeping `who` (`Bots.java:97`–`:101`), passed all of `ai`'s and `client-core`'s fast tests. Only `PersonalityTest.overSeededDuelsACautiousBotKeepsMoreDistance…` (slow) caught it.
- Held, then, but in `check` only. This belongs to the audit after `w8-bots` (personality effects in play).

**N2. FX_R13.10 (K2): the chosen class is flown in every mode; the chosen equipment in the team modes is not shown.**
- `everyModeWithPlayersChoicesFliesTheClassChosen` chooses "bombare, efterbrännare", the first equipment, and asserts the radius (`TeamClassesGameTest.java:105`–`:109`).
- K20, every team mode flying the afterburner whatever is chosen (`GameMatch`'s `Pilot`), passed all of `client-core`.
- Whether the equipment is one of FX_R13.10's "vapen" is a reading. Chapter 6 lists the jump and the pulse with the weapons. Choosing the second equipment in that test would close it.

**N3. FX_R07.13: a crushed object put back is shown for the ball only.**
- K06, the crushed branch taken only for the ball (`TeamPlay.lost`, `:670`), passed all of `sim`.
- `0088` argues that the flag takes the same branch, which the code bears out today. The requirement names "flagga" first.

**N4. `0090`'s B2 fix is held along x only.**
- K23, `combat.startY` not reset in `World.bringBackDry` (`World.java:563`–`:567`), passed all of `sim` and `client-core`.
- In each of `BroughtBackDryTest`'s six tests the way home is level with the start point (`HOME_Y`, `FLOOR_Y`). A ship brought back from above or below its start would still be swept along the y half of its way.
- No requirement text names the sweep. FX_R09.01.05, .07 and .08 cite the tests.

**N5. `0090` says the clear line holds for returning one's own dropped flag; no test returns one.**
- K09, the wall check skipped when a ship touches its own team's flag (`TeamPlay.touch`, `:486`), passed `sim`, `lab`, `ai` and `client-core`.
- FX_R04.18 is `pågår`.

**N6. "A pad fills the tank and ends the count" (`0090`) has no test.** K24, the flying-dry count not reset when the tank is filled (`TeamPlay.stillDry`), passed `sim` and `client-core`. No shipped team level has a pad, but a player's own level may.

**N7. A load lost with its ship no longer counts for a goal to collect without a base: untested, and a narrower reading of FX_R10.02.05.**
- K26, `Mission.collected` counting a lost pickup again for a goal with no place (`Mission.java:780`–`:793`), passed `sim` and `client-core`. So did K25, the same in the status count.
- FX_R10.02.05 says "uppfyllt när ett antal plock har tagits eller burits hem". A pickup taken and then lost has been taken.
- Only Samlaren ships a goal to collect, and it has a base, so the shipped game is untouched. A builder's mission may meet it, and the customer may want to decide.

**N8. FX_R08.12: the radar's part of the safe area is not held.**
- K15, the radar's rectangle left out of `SharedFrame.covered` (`:81`–`:83`), passed `SharedFramingTest` and all of `client-core`. The test accepts anything under a radar that fades, and the radar fades over a ship and over a mode's object.
- The requirement's words, every player framed, hold either way. `0089`'s account of the safe area is what is unheld.

**N9. FX_R03.04: two things beside the test.**
- **What the test reads.** `ClassesAsFlownTest` takes the acceleration from the ship's status (the same `Ships.acceleration` the engine uses), not from motion.
  - K12, the engine's thrust capped at 200 e/s² in `World` while the status kept saying 233, passed it.
  - It was caught by `AbilityTest`, `ShipControlTest`, `LabTest` and `LabSessionTest`, whose ships accelerate faster than 200.
  - Held, but not by this test.
- **Chapter 3's table.** The Scout's acceleration bare with a full tank is now 316 e/s² (`0090`'s table). Chapter 3's table gives 280 (`kravspecifikation.md:157`).
  - `0080` gave the table's value in brackets for every departure and put them to the customer. `0090` does not mention the table.
  - `0080`'s class table still shows 1 900 and 279, with no addendum pointing to `0090`.
  - Add the departure to the customer's questions.

**N10. FX_R07.03.17: hunting "a ship of another team" is not held.** K02, the hunting mother ship taking the nearest ship of any team (`MotherShips.java:379`), passed every module. `MotherShipTest`'s hunt has no ship of the mother ship's own team in sight. `0084` says "of another team". The requirement says only "beteende".

**N11. `moduler.md`'s `lab` row omits `AbilitiesScene`** (`Lab.java:35`), though it now says it lists `Lab.scenes()`.

**N12. The balance proof (round 1 B N2): read, not run.**
- `TeamBalanceTest` now asks that a fifth of each row's matches end with points (`SCORED_FLOOR`). `0088` records the run with B3 caught by it.
- The share still counts a draw as half, as `0088` says. Brunnarna's Boll, 97 of 400 with points, is decided 41 to 54.

**N13. Thin tags.** `BroughtBackDryTest`'s race and Waves tests cite FX_R09.05 and FX_R09.01.04, and its towing test FX_R06.04.08.
- What they show is the dry rule's sweep, not the gates, the respawn at the last gate, the waves or the coupling.
- This follows W5's practice (`RaceTest.aDryRacerGlidingTowardItsNextGateFliesOnAndFinishes` cites FX_R09.05). None of these requirements rests on them.

**N14. FX_R06.04.12: the pulse sparing its own ship is held only by the lab.** K30, the pulse not sparing its sender, passed all of `sim` and was caught by `LabTest`'s new scene, as `0090` says. `LabTest` runs in `quick`. Sparing the sender is not in the requirement text.

## 4. What I cannot verify

Whether a jump in flight feels right, whether coming back after 10 s dry is fair, whether the stronger Scout is too strong, whether the shared camera's extra zoom reads as help, and whether two to four people find Samlaren fair. These are for the gate's human check.

## 5. Counts

| | Planted | Caught by the module tests of `quick` | Caught only by a slow test | Passed everything run |
|---|---|---|---|---|
| Round 1's faults planted again | 20 | 20 | 0 | 0 |
| New faults | 30 | 17 | 1 (K19) | 12 |
| **All** | **50** | **37** | **1** | **12** |

The 12 that passed:
- K01 is D1. K17 and K18 are D2.
- K02, K06, K09, K15, K20, K23, K24, K25 and K26 are notes N10, N3, N5, N8, N2, N4, N6, N7 and N7.

## 6. Every fault planted

"Caught" names the test that failed and its message. Each run used `--rerun` on the modules named. Every file was put back with `git checkout` after its run.

**Runs:**
- S1: `:sim:test`.
- S2: `:sim:test`.
- S3: `sim`, `lab`, `ai`, `client-core`, `session`, `editor-core`.
- S4: `sim`, `lab`, `ai`, `client-core`.
- S5 and S6: `sim`; S6 with `client-core`.
- C1: `ai`, `client-core`, `format`, `editor-core`.
- C2: `:ai:slowTest --tests '*PersonalityTest'`, with `RivalsInTheGameTest` and `TournamentGameTest`.
- C3: `client-core`.
- C4: `client-core`.
- L: `:sim:test --tests '*NewWeaponsTest'`, three times.
- P: `sim`, `lab`.

### Round 1's faults, planted again

| # | Requirement | Fault | Where | Run | Result |
|---|---|---|---|---|---|
| F12 | FX_R06.04.11 | the jump along +x | `Abilities.java:148`–`:149` | S1 | caught: `theJumpGoesAlongTheNose…` (−60 expected, 120) |
| F25 | FX_R06.04.02 | the fan centred on +x | `Combat.java:149` | S1 | caught: `theSpreaderFires…` ([100…140] expected, [−20…20]) |
| F15 | FX_R06.04.02 | shipped spreader life 4.0 | `spreader.json` | S1 | caught: `theWeaponsTheseTestsFire…` ("spreader") |
| F13 | FX_R06.03 | a volley checked as one shot | `Combat.java:139` | S2 | caught: `theSpreaderFires…` (10 expected, 15) |
| F16 | FX_R06.04.03 | shipped rocket mass 0.05, reach 1 000 | `rocket.json` | S2 | caught: `theWeaponsTheseTestsFire…` ("rocket") |
| F27 | FX_R06.04.03 | shipped rocket mass 0.1 | `rocket.json` | S4 | caught: the same |
| F29 | FX_R06.04.05 | shipped laser energy 4 | `laser.json:12` | L | caught: the same ("laser", energyCost 4.0) |
| F28 | FX_R06.04.05 | shipped laser energy 20 | `laser.json:12` | L | caught: the same |
| F18 | FX_R06.04.05 | shipped laser energy 4, six a second | `laser.json:5`, `:12` | L | caught: the same |
| F14 | FX_R07.03.17 | the hunter turns away | `MotherShips.java:384` | S1 | caught: `aHuntingMotherShip…` (180° off) |
| F17 | FX_R08.04 | the slot passed as the team | `GameView.java:415` | C1 | caught: `theGamesCameraFrames…` (552 e) |
| B1 | FX_R09.07 | only a flag at home can be taken | `TeamPlay.java:497` | S1 | caught: `aDroppedFlagIsTakenAgain…` |
| B2 | FX_R09.08 | a loose flag takes no gravity | `World.moveFreeBody` | S1 | caught: `aDroppedFlagFalls…` ("it fell": 999.99 to 987.49) |
| B3 | FX_R09.01.09 | the score round the file's place | `TeamPlay.hold` | S1 | caught: `aZoneRoundAMoonScores…` ([0, 4] for [4, 0]) |
| B6 | FX_R09.01.07 | any base takes crystals in Samlarkamp | `TeamPlay.inBase` | S1 | caught: `crystalsScoreInABase…`; also `StrandedInTeamModesTest` ×2 ("collect: nothing scored by coming back") |
| B4 | FX_R07.13 | a crushed object is not lost | `TeamPlay.lost` | S1 | caught: `aBallCrushedByAMovingBody…` |
| B12 | FX_R12.09 | traits ½ and ½ under each name | `GameMatch.character` | C1 | caught: `RivalsInTheGameTest` ×2 |
| B13 | FX_R13.10 | Håll zonen flies the fighter | `GameMatch.java:173` | C1 | caught: `everyModeWithPlayersChoices…` ("Håll zonen": radius 8 expected, 6) |
| B11 | FX_R09.09 | a free place's ship gets no controls | `GameMatch.java:219`–`:222` | C3 | caught: `TeamGameTest.aFlagMatchOfOnePerson…` ("free place 1 was flown"), `RivalsInTheGameTest` |
| (B N6) | FX_R09.01.07 | crystals scored as captures (`0088`'s fault) | `TeamPlay.bringHome` | S4 | caught: `TeamBotsTest` ([CRYSTAL] expected, [CAPTURE]); `TeamModesTest` ×2 |

### New faults

| # | Requirement | Fault | Where | Run | Result |
|---|---|---|---|---|---|
| K01 | FX_R06.04.11 | the jump along the velocity when moving | `Abilities.jump` | S2, S3 | **passed** every module (D1) |
| K02 | FX_R07.03.17 | the hunter takes the nearest ship of any team | `MotherShips.move`, `HUNT` | S2, S3 | **passed** (N10) |
| K03 | FX_R09.07 | a dropped flag at rest goes home by itself | `TeamPlay.step` | S2 | caught: `FlagRuleTest` ×3 (DROPPED expected, AWAY) |
| K04 | FX_R09.01.09 | a zone stays where its moon was at the start | `TeamPlay.zones` | S2 | caught: `aZoneRoundAMoonScores…` ([4, 0] expected, [10, 0]), `aZoneRoundAMoonGoesRoundWithIt` |
| K05 | FX_R09.01.07 | one point for a delivery, whatever it holds | `TeamPlay.bringHome` | S2 | caught: `aCrystalBroughtHomeScores…` (2 expected, 1) |
| K06 | FX_R07.13 | a crushed object lost only if it is the ball | `TeamPlay.lost` | S2, S3 | **passed** (N3) |
| K07 | FX_R09.08 | a blast does not push a flag | `Waves.java:183` | S4 | caught: `aDroppedFlagFalls…` ("the blast pushed it") |
| K08 | FX_R06.04.05 | a beam weapon has no charge time | `Combat.fire` | S4 | caught: `theLaserHitsAtOnce…` (0 expected, 3) |
| K09 | FX_R04.18 | a wall does not stop a ship returning its own flag | `TeamPlay.touch` | S4 | **passed** (N5) |
| K10 | FX_R09.01.05–.09 | a ship brought back dry drops its load at rest | `TeamPlay.stillDry` | S4 | caught: `StrandedInTeamModesTest` (drifting), `BroughtBackDryTest` (crystals) |
| K11 | FX_R09.12 | every player's load lost with any ship | `Mission.loseLoad` | S4 | caught: `MissionPlayersTest`, `SamlarenTogetherTest.anEmptyTeammateLost…` |
| K12 | FX_R03.04 | thrust capped at 200 e/s² | `World.java:830` | S4 | caught by `AbilityTest`, `ShipControlTest` ×2, `LabTest`, `LabSessionTest`; **not** by `ClassesAsFlownTest` (N9) |
| K13 | FX_R14.17 | mother ships, carried flags and rings drawn before the effects | `GameScene` | C1 | caught: `GameViewTest.shipsShotsMotherShips…` (part at 157, effect at 588) |
| K14 | FX_R16.04 | a team mode's setup titled "Lopp" | `GameFlow.java:1499` | C1 | caught: `aTeamModesSetupIsTitled…` |
| K15 | FX_R08.12 | the radar left out of the safe area | `SharedFrame.covered` | C1, C3 | **passed** (N8) |
| K16 | FX_R03.04 | the Scout's jump weighs 1.0 | `scout.json:21` | C1 | caught: `ClassesAsFlownTest` |
| K17 | FX_R01.08 | Belägringen's role `sling` | `belagringen.json:26` | C1 | **passed** (D2) |
| K18 | FX_R01.08 | "en slunga" in Kristallringen's description | `kristallringen.json:47` | C1 | **passed** (D2) |
| K19 | FX_R12.09 | `Bots.rival` flies `NEUTRAL`, keeps the name and traits | `Bots.java:97`–`:101` | C1, C2 | passed `ai` and `client-core`; **caught only by the slow** `PersonalityTest` (N1) |
| K20 | FX_R13.10 | the team modes fly the afterburner whatever is chosen | `GameMatch` (`Pilot`) | C3 | **passed** (N2) |
| K21 | FX_R08.04 | every pane's zoom asked with player 1's ship | `GameView.java:381` | C3 | caught: `theGamesCameraFrames…`, `GameViewTest.theZoomAndFireKeys…` |
| K22 | FX_R07.03.09 | the pulse ignores the zone's ban (`0090`'s fault) | `Abilities.pulse` | S5 | caught: `theShieldPulseIsNotSentInsideAZone…` |
| K23 | FX_R09.01.05–.08 | the recorded start reset along x only | `World.bringBackDry` | S5, S6 | **passed** `sim`, `client-core` (N4) |
| K24 | FX_R09.01.05–.09 | the flying-dry count not reset by a full tank | `TeamPlay.stillDry` | S5, S6 | **passed** (N6) |
| K25 | FX_R09.12 | the status counts a lost load for a goal without a base | `Mission.countCollected` | S5 | **passed** (N7) |
| K26 | FX_R09.12, FX_R10.02.05 | the goal counts a lost load when it has no base | `Mission.collected` | S6 | **passed** (N7) |
| K27 | FX_R01.08 | "en slunga" in Fyrklövern's description | `fyrklovern.json:165` | C4 | caught: `ShippedLevelsTest.everyLevelsDescriptionNamesNoRole…` |
| K28 | FX_R01.08 | Brunnarna's old description | `brunnarna.json` | C4 | caught: `TeamLevelsTest.eachTeamLevelsDescription…` ("högt uppe vid väggarna") |
| K29 | FX_R09.12 | Kristallringen's old start points | `kristallringen.json` | C4 | caught: `SamlarenTogetherTest.aSeatThatNeverMoves…` (player 3 of 3 lost twice) |
| K30 | FX_R06.04.12 | the pulse spares no one (`0090`'s fault) | `Abilities.pulse` | P | passed `sim`; caught by `LabTest` ×2 (N14) |
