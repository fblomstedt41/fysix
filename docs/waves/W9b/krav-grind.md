# W9b gate: requirements audit (kravrevisor)

Audited on 2026-12-18 at `02a1e42a` ("Merge W9b part H"), with parts A–H merged into `w9b`. I worked in a detached worktree. Written in English at the customer's request. Requirement IDs, statuses, file names and the game's words are given as the repository has them.

## Verdict

**No Hinder. The statuses are right. All eight requirements are Kan, so none of them holds the gate by its status.**

- **The three `klar` requirements are shown by their tagged tests at the merged commit:** FX_R03.14 (side thrusters), FX_R06.11 (shield in directions) and FX_R06.12 (laser only, one hit). Each passes, and each fails when I plant a fault in the merged code.
- **The five `pågår` requirements are rightly `pågår`:** FX_R03.13, FX_R07.03.15, FX_R07.07, FX_R11.20 and FX_R12.05. Four of them have the plan's automatic proof in full and wait only for the signed human check. FX_R12.05 also lacks part of the plan's automatic proof: curved hits round a body in a measured series. Its question 5 asks the customer whether a stand-in may count.
- **Four Brister should be mended, or carried as open points, before the customer signs:**
  - B1: `0113` asks the customer nothing.
  - B2: wormholes cannot be tried in a duel as the human check says.
  - B3: one of the plan's format proofs is not met for the shield in directions.
  - B4: three part notes still defer work to part H, and part H did not do it.
- **Seven Noteringar.**

Every Brist and Notering in the part audits is closed at `02a1e42a`, except those listed under N6.

## What I did

- **Read:**
  - my role file and `CLAUDE.md`;
  - the plan's W9b section (`docs/genomforandeplan.md` lines 340–371);
  - `docs/adr/0111`–`0119` in full;
  - the eight part audits `docs/waves/W9b/krav-a.md` … `krav-h.md` (verdicts, findings and round 2 of each);
  - the W9b section of `docs/krav/matris.md`, and the eight entries and the cross-wave entries in `docs/krav/krav.yaml`;
  - the verdict tables of `bild-c.md`, `bild-d.md`, `bild-e.md`, `bild-f.md` and `bild-g.md`;
  - `README.md`'s headings and its "Det här fungerar" section;
  - the `vaggrind` skill.
- **`./gradlew kravCheck`:** exit 0. It reported `414 requirements, 273 done, 369 cited by tests`.
  - The check includes that `matris.md` and the tables of `kravspecifikation.md` are what `kravGenerate` makes.
  - The W9b row reads 8 / 3 / 8 / 0.
- **The `klar` requirements' tests, unfaulted at `02a1e42a`:** 0 failures and 0 skipped in all of these:
  - `sim`: `SideThrustersTest` (13), `DirectionalShieldTest` (12), `ShieldPartsSumTest` (1), `LaserOnlyTest` (7);
  - `format`: `SideThrustersFormatTest` (3), `DirectionalShieldRulesFormatTest` (4), `LaserOnlyRulesFormatTest` (6);
  - `client-core`: `InputMapperTest` (11), `GameViewTest` (56), `LaserOnlyInTheGameTest` (2).

  This matters for FX_R06.12 in particular. `LaserOnlyInTheGameTest` plays two `hard` bots, and part H changed the bots after part B was audited (`0119`, "LaserOnlyInTheGameTest").
- **Faults planted in the merged code**, all three at once, then reverted with `git checkout -- sim`. The tree was clean afterwards.

  | # | Fault | Caught by |
  |---|---|---|
  | P1 | `Ships.sectorFacing` always returns the front part | 6 of the 7 tagged `DirectionalShieldTest` tests; the tagged `GameViewTest.theLeftPartIsDrawnAndToldOnTheShipsLeftAndTurnsWithIt` |
  | P2 | `Rules.oneHit` always false | the tagged `LaserOnlyTest.underLaserOnly…OneHitDestroys…`; the tagged `LaserOnlyInTheGameTest.inALaserOnlyMatch…`; three untagged tests |
  | P3 | The side thrusters' torque is 0 (`Ships.java` line 446) | all 4 tagged `SideThrustersTest` tests and 2 untagged ones |

  The tagged tests that P1 did not fail need no fault of their own here: one is the computer's-ships test, and the rest are the format tests.
- **Searches in the tree at `02a1e42a`:**
  - the reference images: all six new ones are under `client-gdx/src/test/resources/golden/macos-aarch64/`, from `golden` commits `165a3aa0`, `4860f461`, `1523d242`, `bf3854c2` and `b819537b`;
  - `@Disabled` and assumptions in the test files W9b changed: none;
  - `@Krav` tags added since the base `f6249d33`: every one listed in the table of other waves' requirements below, and none removed;
  - pinned state sums: one added (`0x3f354362c124d271L`, part F), none changed;
  - the samples: rules v1, bots v4, ships v5 and level v10 were added, and level v9 was already there;
  - wormholes in the 31 shipped levels: none have any;
  - `shieldsInDirections` and `onlyWeapon` in `editor-core` and `client-core`'s main code: no hits;
  - "godkänt av" in W9b's documents: none.

## The eight requirements

| ID | Status | Verdict | The plan's automatic proof | Missing before `klar` |
|---|---|---|---|---|
| FX_R03.14 side thrusters | klar | **shown** | Met: `sim` tests of push and turn, ahead of, behind and through the centre (P3 caught); the shipped scout; a key for each side and each player. No flight-lab scene, with the reason in `0112`. No reference sum moved. | Nothing. If the customer's answer to `0112` question 1 (FX_R02.01's "som förval") or question 2 (the scout's values) changes the behaviour, the tests change and this must be audited again. |
| FX_R06.11 shield in directions | klar | **shown** | Met for `sim`, the rule format (v2, `RulesV1ToV2`, v1 sample) and the image (`game-shield-parts.png`, approved and installed). **Not met:** "editorn läser och skriver fälten" for "sköld per riktning" (B3). That is not in the requirement's text. | Nothing for the text. B3 for the wave. Re-audit if `0114` question 1 (a class rather than a rule set) or question 2 (the whole shield per part) is answered otherwise. |
| FX_R06.12 laser only, one hit | klar | **shown**, under the builder's reading of "alla" as all the players | Met: the rule set is played in match tests in which one hit destroys (P2 caught), at the merged commit and after part H's bot changes. | Nothing for the text as read. The reading of "alla" has never been put to the customer (B1). |
| FX_R03.13 mother ship for two | pågår | shown automatically | Met: in `CrewedMotherShipGameTest`, two players' controls steer one mother ship, one at the helm and the other at the guns, and the recording plays back to the same end. | The signed human check: "Två personer flyger ett moderskepp tillsammans". `0117` has questions 1–9 and "How to try it". |
| FX_R07.03.15 wormholes | pågår | shown automatically | Met: `sim` (velocity kept, the same passage the same each time); level format 10 with migration and sample; the editor reads and writes the fields; the flight lab's world scene judged by `flyglabb-domare`; `game-wormhole.png` approved and installed. | The signed human check. As things stand it cannot be done as the plan words it: no shipped level has a wormhole, and `0115` gives no way to try one (B2). |
| FX_R07.07 worn terrain | pågår | shown automatically | Met: `sim` (it wears the same in two runs, among others); level format 10; the editor reads and writes the toughness; the lab scene; `game-worn.png` approved and installed. | The signed human check. `0116` has "How to try it" and questions 1–5. |
| FX_R11.20 ship editor | pågår | shown automatically | Met: `editor-core` builds, saves, reads and flies a shape and a class; the format refuses a faulty outline by name; `editor-ship.png` approved and installed. | The signed human check, "En skeppsform byggs i skeppseditorn och flygs". Question 1 of `0118` must be answered before format 6 freezes at this gate (N2). |
| FX_R12.05 bots sling and bend their shots | pågår | partly shown | The sling, and "lower levels do not", are met in the measured series (`BotTricksSeriesTest`, 16 seeds). **Not met:** "träffar med krökta skott i en uppmätt serie". The series has 2 grazing hits round a body in 64 duels, not asserted. Its asserted count of hits while the bot aims by its search also passes with the found heading thrown away (`krav-h.md` round 2, plant S1), and `0119` now says only that. Hits round a body are shown only in `BotTricksTest`'s purpose-built scene. | (1) The signed human check, and (2) either a series that shows curved hits round a body, or the customer's "yes" to `0119` question 5. The signature on the human check must not by itself be read as that "yes" (N1). |

None of the eight has a `manuell:` line, and none needs one yet (N1).

## Other waves' requirements that W9b touches

| ID (wave, status) | What W9b did | Verdict |
|---|---|---|
| FX_R02.01 (W1, klar) | The scout's turn from its side thrusters dies away over 0.5 s, not 0.05 s. A class without thrusters is unchanged. | Stands for the pilot's own turn: `krav-a.md` ran `ShipControlTest` unchanged and planted against it. I did not re-run it. Whether "som förval" allows the thrusters' turn is `0112` question 1, rightly asked. |
| FX_R02.05 (W3, pågår) | `InputMapperTest.theSideThrustersHaveAKeyOfTheirOwn…` is tagged with it | Acceptable: the side keys can be remapped per player |
| FX_R03.04 (W8, klar) | The class balance under "Riktad sköld" is outside 35–65 %. Under the modern rules, part H moved the asserted row's figures, and they stay inside the band. | The balance is not asserted under the new rule set, and `0114` question 1 says so. The figures after part H are the builder's measurements (`0119`). I did not re-run them. |
| FX_R07.09 (W1, klar) | Tag on `WormholeTest.aMouthWithoutRoomForAShipRoundItIsAnError` | A stretch, with precedent (`krav-d.md` N4). The false tag on the pair test was removed (`krav-d.md` B2, closed). |
| FX_R11.04 (W5, klar) | Tag on `WormholeEditorTest.theSecondMouthPlaced…` | Right: a mouth is placed and moved. The false tag on the rename test was removed. |
| FX_R11.14 (W1, klar) | Tags on the level v9 → v10 tests for wormholes and toughness | Right: an older version is read and brought over, and the new field is refused in the old version, by name |
| FX_R18.07 (W1, pågår) | Tag on `BotsFormatTest.aFileOfVersionFourGetsTheTricksValues…` | Right, as for versions 2 and 3 |
| FX_R18.23 (W1, klar) | Tag on `EditorShipTest.aDuelInAnOwnClassPlaysBackAndIsRefusedByItsDataOnceTheClassHasChanged` | Right: the recording is refused by its data checksum once the own class has changed (`krav-g.md` round 2, P4 and P6) |
| FX_R19.05 (W1, klar) | Tags on the format tests of wormholes and toughness, and on two `BotsFormatTest` tests | Right: each asserts the field's path (for example `walls[golv].material.toughness`, `behaviour.curveHeadings`), and the file comes from `FormatException` |
| FX_R19.10 (W5, klar) | Tag on `EditorShipTest.ownShipFilesTheGameCannotTake…` | Borderline (N6): the test asserts that the file is left alone, where the text says "sparas undan". The requirement stays `klar` on its fourteen other tests. |

## Findings

### B1 (Brist): `0113` puts no question to the customer, though `FX_R06.12`'s `klar` rests on readings the customer has not seen

- **What.** Every other part note of W9b ends with "Questions for the customer, at W9b's human check"; `0113` has none (its sections are Context, Decision, Tests, Not checked, Requirements, Reviews). Yet `0113` says its choices are "the builder's (`0111`), for the customer to change", and several of them shape what the customer will meet:
  - **"alla" means all the players** (`0113` line 22): the computer's ships and the level's turrets keep their weapons. `klar` rests on this reading.
  - **One hit holds for every ship, the computer's too** (line 24). The setup offers the rules row in every mode but the mission (`DuelSetup.java` lines 550 and 887). So Waves under "Bara laser" gives the player the laser alone, while every enemy keeps its own weapons and destroys the player with one shot.
  - **A mission is flown under Modern** (line 22), and the setup still offers a number of bombs that do nothing.
  - **The hardest duel bot hesitates with the laser** (line 32): 3 to 14 shots in two minutes, and on Tvillingarna no one was shot down. Part H did not change this (B4).
- **Why it matters.** The customer accepted the plan section without his own check (`0111`). The human check, "läget med bara laser", is his only chance to change these choices, and the questions are how he learns of them. A requirement set `klar` on an unasked reading of its key word is exactly what the gate's questions exist to bring out.
- **Fix.** Add "Questions for the customer, at W9b's human check" to `0113`:
  - Is "alla" the players only, or the computer's ships and turrets too?
  - Should Waves offer "Bara laser" at all, and if so with the enemies on the laser too?
  - Is the hesitant bot acceptable for now?
  - Should a mission be flyable under the rule set?

### B2 (Brist): the wormholes cannot be tried "i en duell" as the human check says, and `0115` gives no way to do it

- **What.**
  - The plan's human check: "En spelare provar … maskhålen … i en duell".
  - None of the 31 levels in `assets/levels/` has a wormhole. The 14 that have the field have an empty list.
  - `0115` has no "How to try it", and none of its questions asks whether a shipped level should have one.
  - Part E had the same gap for worn walls (`krav-e.md` B3, Brist). It was answered with "How to try it" and question 1 in `0116`; part D was not given the same.
- **Why it matters.** The person doing the human check must find out alone that a level has to be built in the editor: place two mouths with "." and keep each clear of walls, bodies and the field's edge by the largest ship, or the check refuses it. Without that, the check of FX_R07.03.15 either is not done or is done on a level nobody has checked can be played.
- **Fix.**
  - Add "How to try it" to `0115`: open the editor, place two mouths in a duel level, save it under its own name, and choose it in the duel's list of levels.
  - Add a question: should a shipped duel level have a pair?
  - Or ship such a level.

### B3 (Brist): the plan's "editorn läser och skriver fälten" is not met for "sköld per riktning", and `0114` says it no longer applies

- **What.**
  - The plan's automatic proof for the formats names "nya fält för … sköld per riktning … : versionsbyte med migration och exempelfil, och editorn läser och skriver fälten".
  - The shield in directions became a field of rule format 2 (`RuleSet.shieldsInDirections`). No code writes a rule file, and no editor reads one: `shieldsInDirections` does not occur in `editor-core` or `client-core`'s main code.
  - `0114` line 112 answers `krav-c.md` N5 with "No longer applies: the field is in the rules".
  - `krav-c.md` round 2 disputed that answer and left it "to the W9b gate, not to FX_R06.11's text". It is still open at `02a1e42a`.
- **Why it matters.**
  - The plan's proof is the gate's criterion, and `0111` says the plan section is built "as it stands". A departure from it is the customer's to accept, not the builder's to declare void.
  - The version change, the migration and the sample are met (rules v2, `RulesV1ToV2`, `format/src/test/resources/data/v1/rules/modern.json`). Only the editor's part is not.
- **Fix.** In `0114`, and as an open point in the gate report:
  - say that the plan's editor proof is not met for this field, because rule sets have no editor;
  - ask the customer whether that is acceptable.

  This can go with question 1: as a class's field, the shield would come under part G's ship editor.

### B4 (Brist): three part notes defer work to part H, and part H did not do it

- **What.**
  - `0113` line 32, on the hesitant laser bot: "Part H (FX_R12.05, the bots) is where the bot's aim is changed".
  - `0116` line 33, on bots and holes in worn walls: "a bot does not fly through a hole or shoot at a wall to open it (part H, `0111`)". Line 72: "The computer's pilots do not know walls wear (part H)".
  - `0117` line 101, on bots and a crewed mother ship: "they are not taught that it is crewed (part H)".
  - `0119` changes none of these: it adds the sling and the curved aim only, and mentions neither the laser bot, nor worn walls, nor crews. Part H is merged, so these pointers now lead nowhere.
- **Why it matters.** A reader of `0113`, `0116` or `0117` is told that W9b deals with these in part H. It does not. That is a document saying more than the code does, if only about the future. Only `0117` question 5 puts one of them to the customer.
- **Fix.**
  - Reword the four places to say that W9b does not do it.
  - Where it is a choice, ask: `0113` (B1) and `0116` (should bots use the holes in worn walls?).

### N1 (Notering): the human check's signature lines and the `manuell:` pointers are still to be made, and FX_R12.05 needs more than a signature

- **What.**
  - None of the five `pågår` requirements has `manuell:` in `krav.yaml`.
  - In W9, the requirements that waited for the human check point to `docs/waves/W9/grindrapport.md`. W9b has no `grindrapport.md` yet.
- **Why it matters.**
  - When the gate report is written, it needs one line per requirement for the customer's "FX_R…: godkänt av <namn> <datum>". `krav.yaml` must then point to it, as W9 does.
  - For FX_R12.05, the line must say that the signature covers the human check only. The plan's series proof is still missing unless the customer answers `0119` question 5 with yes (`0119`, "Requirements"), and a bare signature must not be read as that answer (`CLAUDE.md` rule 1, `0009`).
- **Fix.** None now. This is for the gate report.

### N2 (Notering): some of the customer's questions bear on formats that freeze at this gate

- **What.** Four formats freeze at W9b's gate: level format 10, rule format 2, ship format 6 and bots format 5 (`0112`, `0113`, `0115`, `0118`, `0119`). Three questions bear on them:
  - `0118` question 1 (the outline's reach and its 24 corners) says itself that "the answer is wanted before the W9b gate".
  - `0114` question 1: if the answer is "a class's", it needs a field in ship format 6.
  - `0112` question 2 (the scout's values) changes only data, not a format.
- **Why it matters.** Once a format is frozen, a change to it needs a new version with its migration. The gate report should ask the format questions before the signature, not after.
- **Fix.** None now. This is for the gate report.

### N3 (Notering): `0112`'s questions leave out one behaviour that the note itself leaves to the human check

- **What.**
  - `0112` line 100 (its "Reviews" section) says: a 0.1 s tap of the turn key, with the thrusters' turn on, leaves about 16°/s, "which builds up again over about a second". It says this is "left to the human check, with the alternative of capping only the turn applied".
  - Questions 1 and 2 do not mention it.
- **Why it matters.** The customer reads the questions. He is not likely to find a choice placed among the review answers.
- **Fix.** Add it as question 3.

### N4 (Notering): the line between `klar` and `pågår` is drawn differently in different parts

- **What.**
  - Parts A, B and C set `klar` on tests. Their requirements' texts are behaviours that can be measured, and the plan's human check still plays them.
  - Parts D, E, F and G held `pågår` for the human check, though their automatic proof was complete.
- **Why it matters.**
  - Both follow `CLAUDE.md` rule 1. The second is stricter, and A, B and C have precedent (FX_R03.12 in W8, `krav-a.md`).
  - The gate report should still say that the human check covers all eight requirements, three of them already `klar`.
  - If an answer to `0112` questions 1–2 or `0114` questions 1–2 changes behaviour, FX_R03.14 or FX_R06.11 must be audited again.
- **Fix.** None needed.

### N5 (Notering): a doubled phrase in `0119`'s "How to try it"

- **What.** `0119` line 154 reads "… as the requirements audit's second round measured them (`docs/waves/W9b/krav-h.md`), as the requirements audit measured; …".
- **Why it matters.** This is the paragraph that guides the human check. The figures in it are right.
- **Fix.** Drop the second "as the requirements audit measured".

### N6 (Notering): Noteringar carried open from the part audits

All of these are acceptable as open points. None touches a requirement's text.

- **B N1.** That the menu offers "Bara laser" is shown by reading the code only. No test steps the rules row.
- **D N6, E N6, E R2-N4.** `LabTest` does not assert the world scene `varlden`. The lab's measurements of wormholes and worn walls are held by `./gradlew labb` alone, as those of three other scenes are.
- **E N1.** No `client-core` test holds that the map and the radar draw a wall that wears. The image holds the radar.
- **E R2-N3.** Giving every wall of Grottan a toughness goes over the cap of 16 384 squares. "How to try it" uses one wall.
- **F N1, N3, R2-N1.**
  - The camera is held by no test.
  - The second team's crew is tested but not asked about.
  - "som ett skydd" is the level's label, not a fact any test judges.
- **G N5.** FX_R19.10 is tagged on `ownShipFilesTheGameCannotTake…`, a test that asserts the file is left alone, where the text says "sparas undan och ersättas med förval". It follows the precedent of `GameSessionTest.anOwnLevelThatCannotBeReadIsNamed…`, which carries the same gap.
- **H R2-N2.** The series' two hits round a body are grazes, 5–12 e deep. They are reported and not asserted.

### N7 (Notering): `README.md` says nothing of W9b

- **What.** Neither the opening paragraph nor "Det här fungerar" mentions W9b. Nothing in the README claims more than is shown.
- **Why it matters.** Step 7 of the gate updates the README. For W9b it may claim only what `check` or a person has shown. In particular:
  - curved hits round a body are not shown in a measured series;
  - "Riktad sköld" is not in balance;
  - no shipped level has wormholes or walls that wear.
- **Fix.** None now. This is for the gate.

## Not checked

- **Not run:**
  - `./gradlew quick` or `check`, which another worktree is running for the gate, so the render tests and the `golden` images at the merged commit are its to show;
  - `labb`, `soak` and `perf`;
  - the slow `BotTricksSeriesTest`;
  - the tests of the five `pågår` requirements;
  - `ShipControlTest`, `ClassBalanceTest` and `BotLadderTest`.
- **Taken from the part audits and not repeated:** the figures in `0112`–`0119` (balance tables, bot series, cost bounds), and the round-1 and round-2 fault plants. I checked at `02a1e42a` that each Brist they name is answered in the note or the test list, and planted again only P1–P3 above.
- **Not looked at:** whether the frozen interfaces and formats changed in W9b were changed properly (`PlayerInput`, `ShipState`, `SimEvent.Destroyed`, the outline check on ship versions 2–5). That is `arkitekturvakt`'s.
- **Not done:** I did not play the game. How any of the eight plays, looks or feels is for the human check.
- **Assumed, not checked:** that the quoted answer in `0111` is the customer's words.

## Round 2

Audited on 2026-12-18 at `2bb08ee9` (branch `w9b-gate`): `w9b` at `02a1e42a`, then the gate fixes `41fd894b` (code) and `7372a62a` (docs), and the gate reports. I worked in a detached worktree and read `git diff 02a1e42a 2bb08ee9` in full for `docs/adr/0112`–`0119`, `docs/krav/matris.md`, `docs/arkitektur/granssnitt.md`, the test files, `Jets.java`, `DataChecks.java`, `ShipDef.java` and `DuelBot.java`.

### Verdict, round 2

**No Hinder. Round 1's four Brister are closed, B4 with a small residue (R2-N1). One new Brist (R2-B1): two of the new tests carry a requirement they do not show. Two Noteringar.**

No status changed: `krav.yaml` is not in the diff. `./gradlew kravCheck`: exit 0, `414 requirements, 273 done, 369 cited by tests`, as in round 1.

### Round 1's findings

| Finding | Closed? | What I checked |
|---|---|---|
| B1: `0113` asks nothing | **Closed** | `0113` now has "How to try it" and "Questions for the customer" 1–5. They cover all four of my questions, and add the bomb row. I checked the claims against the code: only the players' pilots are armed by the rule set (`World.java` line 233, `Pilot.armedBy`), so computer ships and mother-ship fighters keep their weapons, as question 1 says. The rule sets are listed as `modern`, `klassisk`, `bara-laser`, `riktad-skold` (`GameData.java` lines 127–130) and the row wraps (`DuelSetup.java` line 1075). So "Right twice … to `Bara laser`" and `0114`'s "Left once … to `Riktad sköld`" are right. `bot {0}, {1}` and Bruno exist (`assets/text/sv.json` line 1440, `personalities.json`). Line 32 no longer says that part H will change the bot, and an addendum says it did not. |
| B2: no way to try wormholes in a duel | **Closed** | `0115` has "How to try it" and question 5. I ran the route through the editor's own code: a throwaway test opened `assets/levels/grottan.json` with `LevelDocument.open`, placed `ObjectKind.WORMHOLE` at (2400, 800) and (4600, 2200), and ran `LevelCheck.check` with `Shipped.play()`. The mouths came out as `maskhål-1` and `maskhål-2`, paired, `Radie` 40. There were no problems before or after, and the level keeps the name `Grottan`. Then I deleted the test. The key `.` is the 28th in `TOOL_KEYS`, which is `WORMHOLE` (`EditorModel.java` line 93). `saveAsOwn` renames only a level that still has the new level's name (lines 1399–1410), so the duel lists the copy as `Grottan (egen)` (`setup.ownLevel`). The UI words are in `sv.json`. Not checked in the running game: the clicks, F5, and the duel's `Bana` row. |
| B3: the editor proof for "sköld per riktning" | **Closed in the note** | `0114` question 3 says the plan's proof is not met for this field, asks whether that is acceptable, and links it to question 1. N5 in `0114`'s review list is reworded. The gate report must still list it as an open point (see N1 and N2 below). |
| B4: deferrals to part H that part H did not do | **Closed, with a residue (R2-N1)** | `0113` line 32 is reworded, with an addendum and question 4. `0116` lines 33 and 72 are reworded, with an addendum and question 6. `0114` and `0115` got addenda for their "does not yet" and "yet". `0119` lists all five under "What part H did not take up". I searched for "part H" in `0111`–`0118`, `docs/arkitektur`, the plan, `README.md` and `krav.yaml`. No other text still says part H will do something. `0117` line 101 is only half reworded (R2-N1). |
| N1: signature lines, `manuell:`, FX_R12.05 | Open, for the gate report | Unchanged. No `manuell:` line yet, and no `docs/waves/W9b/grindrapport.md`. |
| N2: format questions before the freeze | **Answered in the notes** | These questions are now marked "wanted before the W9b gate": `0112` Q4 (the order of the W9 and W9b gates), `0114` Q1, `0115` Q4, `0116` Q2, `0117` Q1, `0118` Q6 and Q9, and `0119` Q1 and Q3. The gate report must put them to the customer before the signature. |
| N3: `0112`'s cap on the thrusters' turn | **Closed** | `0112` Q3. |
| N4 | No change needed | Unchanged. |
| N5: doubled phrase in `0119` | **Closed** | Removed. |
| N6 | Carried, unchanged | — |
| N7: README | Open, for the gate | Unchanged. |

### The gate fixes' tests

Each was run unplanted at `2bb08ee9`, with 0 failures and 0 skipped: `CrewedMotherShipTest` (13), `JetTest` (6), `ShipBoundsFormatTest` (3), `ShipDocumentTest` (5), `CrewedMotherShipBotsTest` (1) and `TeamBotsTest` (11). I then planted faults in the fixed code, ran the tests, and reverted each with `git checkout HEAD -- <file>`.

| Test | Tag | Verdict | Plant, and what caught it |
|---|---|---|---|
| `CrewedMotherShipTest.theHelmGetsTheShipOutOfACornerOfTheFieldItWasDrivenInto` | FX_R03.13 | Right: the helm steers the ship out of a corner, which is part of "en som styr" | `MotherShips.java` put back to `02a1e42a`. Fails: "out of the south-west corner: 0.0 e". |
| `CrewedMotherShipTest.underTheRuleSetsAMotherShipKeepsItsTurretsWeaponsItsPartsHullsAndItsOneShield` | FX_R03.13 | Right, but borderline: the gunner's turret firing its own cannon on command is part of "en som sköter vapnen". The rest of the test (one hit, one shield) holds the builder's choice in `0117` Q10, which no requirement's text covers. | Turrets on a mother ship stay silent under a rule set with one weapon (`Turrets.java` line 265). Fails: "the turret fires its own weapon: []". |
| `CrewedMotherShipBotsTest.theOtherTeamsBotsGoAfterAMotherShipThatPeopleCrewAndHurtIt` | FX_R03.13 | **Wrong tag (R2-B1)** | `DuelBot.java` put back to `02a1e42a`. Fails: "fired 0 shots, and Västra lost 0.0 in 30.0 s". The test is sound; only its tag is wrong. |
| `ShipBoundsFormatTest.eachBoundRefusesAValueBeyondItByName` | FX_R11.20 | Right: the format refuses a class by the value's name, and the editor shows these messages, as `ShipShapeFormatTest` does under the same tag | `bounds()` skipped. Fails at the first case: the radius 1.9 is refused by the outline's reach check, not by the expected message, so the assertion on the message catches it. |
| `ShipBoundsFormatTest.aValueAtItsBoundIsRead` | FX_R11.20 | Acceptable, as `ShipShapeFormatTest.aClassWrittenIsInTheCurrentVersion…` | `atMost` made exclusive (`<`). Fails: "radius: at most 400.0, not 400.0". It reads 6 of the 16 bounds at their limit. All 16 go through the same `atMost` or `require`, so the claim "each bound is inclusive" holds. |
| `ShipBoundsFormatTest.everyShippedClassAndSampleLiesWellInsideTheBounds` | FX_R11.20 | **Wrong tag (R2-B1)** | Not a check of behaviour. It passed with `bounds()` skipped, as a test of data does. |
| `ShipDocumentTest.aClassBeyondTheFormatsBoundsIsNamedAndNotSaved` | FX_R11.20 | Right: the editor names the fault and does not save | `bounds()` skipped. Fails: "expected [engineForce: at most 10000.0, not 220000.0] but was []". |
| `JetTest.whatTheJetPushesIsHeldToTheHardCap` | FX_R05.05, FX_R04.15 | Right. For FX_R04.15, the hard cap now holds for what a jet pushes. For FX_R05.05, the jet pushes a ship and a stone. | `Jets.java` put back to `02a1e42a`. Fails: "expected 1500.0 but was 757575.2". |
| `TeamBotsTest.theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel` | none | Right to have none | Not planted. |

I also checked that the eight W9b requirements still stand after the gate's code changes (`DuelBot`, `MotherShips`, `Jets`, `DataChecks`). I re-ran these with 0 failures: `SideThrustersTest` (13), `DirectionalShieldTest` (12), `LaserOnlyTest` (7), `WormholeTest` (16), `WornWallTest` (12), `ShipShapeFormatTest` (4), `SideThrustersFormatTest` (3), `LaserOnlyRulesFormatTest` (6), `DirectionalShieldRulesFormatTest` (4), `BotTricksTest` (6), `LaserOnlyInTheGameTest` (2, two `hard` bots), `CrewedMotherShipGameTest` (3), `EditorShipTest` (11) and `InputMapperTest` (11). `CrewedMotherShipTest.aMatchWithoutCrewsSumsAsBeforeThem` passes, so the sum `0x3f354362c124d271` holds. The round-1 verdicts on all eight requirements stand.

### R2-B1 (Brist): two of the new tests carry a requirement they do not show

- **What.**
  - `ai/src/test/java/net/force2dev/fysix2/ai/CrewedMotherShipBotsTest.java` line 135 tags `theOtherTeamsBotsGoAfterAMotherShipThatPeopleCrewAndHurtIt` with FX_R03.13: "Ett moderskepp ska kunna flygas av två spelare, en som styr och en som sköter vapnen". In the test, the two people "touch nothing". It asserts only that the other team's bots fire and that Västra loses shield or hull. That is the bots' behaviour, which the requirement's text does not cover.
  - `format/src/test/java/net/force2dev/fysix2/format/ShipBoundsFormatTest.java` line 123 tags `everyShippedClassAndSampleLiesWellInsideTheBounds` with FX_R11.20, "En editor för skeppsformer och skeppsklasser". The test checks that the shipped data lies inside the bounds. It runs no editor and no refusal, and it passed with the bounds check switched off.
- **Why it matters.**
  - `CLAUDE.md` rule 1 says: "Märk bara ett test med krav som det visar en del av". `matris.md` now cites both tests as evidence for these requirements.
  - Both requirements are `pågår`, so no status rests on these tests today. But once the customer signs, FX_R03.13 and FX_R11.20 become `klar` with these tests cited.
  - This is the same kind of finding as `krav-d.md` B2, which was a Brist.
- **Fix.** Drop both tags and run `./gradlew kravGenerate`. The tests stay, untagged, like `TeamBotsTest.theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel`. If the bots test is to carry a requirement, FX_R12.02 ("utför uppgift eller anfall") is the nearest, but only in part. I would leave it untagged.

### R2-N1 (Notering): `0117` line 101 still says that the bots are not taught about a crewed ship

- **What.** The line reads: "The other team's bots, turrets and missiles hunt only the crewed mother ship's parts that they hunted before; they are not taught that it is crewed (part H). Part H did not take this up; the addendum of the W9b gate teaches the bots, not the turrets or the missiles." The first sentence is now false for the bots. The second corrects it.
- **Why it matters.** `0117`'s "Not checked" list is what the human check reads. The addendum and question 11 say it correctly.
- **Fix.** Reword: "The other team's turrets and missiles are not taught that the mother ship is crewed. Part H did not take this up. Since the W9b gate the bots go after it (addendum)."

### R2-N2 (Notering): `0118`'s addendum cites FX_R04.15's "every object", but shots are still not held to the hard cap

- **What.** `0118` line 153 says: "FX_R04.15 calls the cap a safety limit for every object … `Jets.push` holds each ship and loose object it pushes to the hard cap". The jet still pushes shots without a cap (`Jets.java` lines 85–95). No `SpeedLimits.cap` is applied to shots anywhere in `sim` (the cap is used in `World.java` lines 948 and 1007, `Jets.java` and `Prediction.java`).
- **Why it matters.** The sentence is accurate about what it mends, but a reader may take it to mean that FX_R04.15's cap now holds everywhere. FX_R04.15 is `pågår`, and this audit does not judge it. The gap with shots is older than W9b.
- **Fix.** Add "Shots are not held, as they are nowhere" to the sentence, or leave it for FX_R04.15's own audit.

### Not checked in round 2

- **Not run:**
  - `check`, `labb`, `soak` and `perf`, which another worktree runs for the gate;
  - the slow `TeamBalanceTest`, `BotTricksSeriesTest` and `SharedFramingTest`;
  - `MatchDeterminismTest`, `ShipControlTest` and `BotLadderTest`.
- **Taken from the builder, not measured by me:**
  - `0117`'s figures for Moderskeppen in the soak and the balance series. Team 0's share is 45.3 %, 0.3 points inside the edge of the band, so that row may be sensitive to later bot changes.
  - The "line for line" soak comparison.
  - The corner measurements made by a probe outside the repository.
  - `0118`'s figures for the jet's reach.
  - `0112`'s "more than half a round" in a second. As a rough check, the scout's figures (force 650, offset 1, mass 6, radius 5, cap 360°/s) give about 230° if fuel and equipment are left out. I did not run it.
- **Not done:** I did not start the game. The "How to try it" routes were read in the code, and the `0115` route was run through `editor-core`, not clicked.
- **Not looked at:** whether ship format 6's new bounds and constants were added to the frozen interfaces properly. That is `arkitekturvakt`'s.

The worktree is clean apart from this section: every plant and the throwaway route test were reverted or deleted. I checked with `git status`.

### Verdict

**No Hinder.** B1, B2 and B3 are closed. B4 is closed, with the residue in R2-N1. One new Brist, R2-B1: drop two tags and regenerate the matrix. Two new Noteringar. N1, N2 and N7 are still open, for the gate report. The statuses of all eight W9b requirements stand.

## Round 3

Audited on 2026-12-18 at `65975c2f` ("fix: W9b gate round 2: helm slides, bots stand off, side bounds"), on top of `4e4166c4`. I worked in a detached worktree. I read `git show 65975c2f` in full for the test files, `MotherShips.java`, `DataChecks.java`, `ShipDef.java`, `docs/adr/0113`, `0115`, `0117`, `0118`, `docs/arkitektur/granssnitt.md`, `moduler.md` and `docs/krav/matris.md`. I read the `DuelBot.java` diff only far enough to see that the new behaviour is gated on a crewed mother ship's part. I also read `docs/waves/W9b/spelprov.md` parts 6, 8 and 9 and its round 2.

### Verdict, round 3

**No Hinder. R2-B1, R2-N1 and R2-N2 are closed. One new Brist (R3-B1): the playtest protocol was not updated for this commit, so it describes the old helm and the old bots, and it leaves out the new things the human check must judge. One new Notering (R3-N1).**

The statuses are right: 3 `klar` (FX_R03.14, FX_R06.11, FX_R06.12) and 5 `pågår` (FX_R03.13, FX_R07.03.15, FX_R07.07, FX_R11.20, FX_R12.05). `krav.yaml` is not changed since round 2 (`git diff 4e4166c4 65975c2f -- docs/krav/krav.yaml` is empty). None of the eight has a `manuell:` line, and none is `klar` on a human check. The three `klar` ones rest on their tagged tests, which round 1 planted, and which pass at `65975c2f`.

### Runs

- **`./gradlew quick kravGenerate kravCheck` at `65975c2f`:** BUILD SUCCESSFUL, exit 0.
  - `kravCheck`: `414 requirements, 273 done, 369 cited by tests`, as in rounds 1 and 2.
  - `kravGenerate` left `docs/krav/matris.md` as committed: `git status` was clean after the run. So the matrix matches the tags.
- **Unplanted:**
  - `CrewedMotherShipTest`: 15 tests, 0 failures;
  - `CrewedMotherShipBotsTest`: 3 tests, 0 failures;
  - `ShipBoundsFormatTest`: 3 tests, 0 failures.
- **The matrix diff:** I compared the evidence lists of the two changed rows, test by test.
  - FX_R03.13 lost `CrewedMotherShipBotsTest.theOtherTeamsBotsGoAfterAMotherShipThatPeopleCrewAndHurtIt`. It gained `CrewedMotherShipTest.theGamesCarrierDrivenIntoACornerAtAnAngleKeepsItsRoomAndGetsOut` and `CrewedMotherShipTest.atTheHelmTheShipSlidesAlongAWallOrTheEdgeItLeansToward`.
  - FX_R11.20 lost `ShipBoundsFormatTest.everyShippedClassAndSampleLiesWellInsideTheBounds` and gained nothing.
  - No other row changed.

### Round 2's findings

| Finding | Closed? | What I checked |
|---|---|---|
| R2-B1: two tags on tests that do not show their requirement | **Closed** | `CrewedMotherShipBotsTest` has no `@Krav` and no `Krav` import. Its class Javadoc no longer names FX_R03.13. Its two new tests are untagged too, which is right: they show the bots' behaviour. `everyShippedClassAndSampleLiesWellInsideTheBounds` has no tag. Both are gone from the matrix (above). `0117` and `0118` say why each is untagged, and cite R2-B1. |
| R2-N1: `0117` line 101 | **Closed** | Line 101 now reads: "The other team's turrets and missiles are not taught that the mother ship is crewed. Part H did not take this up. Since the W9b gate the bots go after it (addendum)." That is round 2's wording, and it agrees with the code. |
| R2-N2: `0118` and shots under the hard cap | **Closed in `0118`, with a residue in `moduler.md` (R3-N1)** | `0118`'s paragraph now says "now mended for ships and loose objects" and "Shots are not held … That gap is older than W9b, and is left for FX_R04.15's own audit (`krav-grind.md` R2-N2)". |
| N1, N2, N7 (round 1) | Open, for the gate report | Unchanged. There is still no `docs/waves/W9b/grindrapport.md` and no `manuell:` line. `0118` Q9 is wider now (below), and it is one of the questions wanted before the freeze. |

### The tags added or kept in this commit

After each plant I reverted with `git checkout HEAD -- <file>`. The worktree is clean.

| Test | Tag | Verdict | Plant, and what caught it |
|---|---|---|---|
| `CrewedMotherShipTest.theGamesCarrierDrivenIntoACornerAtAnAngleKeepsItsRoomAndGetsOut` (new) | FX_R03.13 | Right. The helm steers the game's carrier along the edge and out of a corner, which is part of "en som styr". It is the same kind of test as round 2's `theHelmGetsTheShipOutOfACornerOfTheFieldItWasDrivenInto`. | `MotherShips.slides` made to return `false` at once (no slide). Fails: "it slid along the edge into the corner: … x=5608.399…, y=3821.99…". |
| `CrewedMotherShipTest.atTheHelmTheShipSlidesAlongAWallOrTheEdgeItLeansToward` (new) | FX_R03.13 | Right, for the same reason: the helm's steering along a wall and along the field's edge. | The same plant. Fails: "along the wall, leaning 10.0: 5.555555553601344E-4 e". |
| `CrewedMotherShipTest.theHelmGetsTheShipOutOfACornerOfTheFieldItWasDrivenInto` (kept) | FX_R03.13 | Right, as in round 2. "It stands where it was stopped" is now within 1e-3 e, not 1e-9, and `0117` says why. That assertion is a precondition, not what the test shows. | Passes with the slide disabled, as it should: it tests the room and the getting away. I did not rerun round 2's plant of it. `0117` reports that "no getting away" still fails it. |
| `ShipBoundsFormatTest.eachBoundRefusesAValueBeyondItByName` (kept; two cases added) | FX_R11.20 | Right, as in round 2. The new cases are the side thrusters' force over the mass and their `settle`. | (a) The force-over-mass check loosened ×10⁹ in `DataChecks.sideThrusters`. Fails at line 89, the 6 001 case: "Expected … FormatException to be thrown, but nothing was thrown". (b) `settle`'s bound loosened ×10⁹. Fails at line 93, the `settle` 10.5 case. Each case catches its own check. |
| `ShipBoundsFormatTest.aValueAtItsBoundIsRead` (kept; two asserts added) | FX_R11.20 | Acceptable, as in round 2. It now also reads the side force at exactly 1 000 × the mass 6, and `settle` at `MOST_SETTLE`. | Not planted again. Round 2's plant of the shared `atMost` holds for `settle`. The force-over-mass check is a `<=` of its own, and I did not plant it separately. |
| `CrewedMotherShipBotsTest`, all three | none | Right to have none | Not planted. The builder's plants are in `0117`. |
| `ShipBoundsFormatTest.everyShippedClassAndSampleLiesWellInsideTheBounds` | none (dropped) | Right to have none | — |

One point about the two new format cases, which I leave without a finding: `0118` says that the ship editor shows no side thrusters. So a player meets these two refusals only through a hand-edited own ship file. `EditorShipTest.ownShipFilesTheGameCannotTakeAreNamedInTheMainMenuAndTheGameGoesOn` shows that such a file is named. Under the tag, the cases show the same part of FX_R11.20 as the other bounds: the format's refusal by name, which the editor reports.

No test in the commit is tagged in advance. Every `@Krav` in the three changed test files shows a part of its requirement.

### The notes' wording

- **`0117`, "Second round" and "Tests".** I compared each test's description with its code: the 24.4° line into the north-east corner, the 90 s drive, the asserts of "over 150°" and "over 300 e", the leans of 10°, 30° and 60°, and "at least half as far as its top speed along the face would take it". The `ai` tests' 190 e, 60 s and 10 s match the constants. The design text matches `MotherShips.slides` and `takes`: x alone or y alone, the larger first, then turns of 3° up to 87°, shortened by the cosine. The slide is taken only when `steered`. That supports "These changes act only on a steered mother ship". "Not checked" now lists the slide's feel and a crew that fights back.
  - **Taken from the builder:** the probe tables (`GateHelmProbeTest` and the 24-match bot probe), which were "run in this worktree and then removed", and the rerun soak, `:ai:slowTest`, balance series and sums. The note marks the probes as removed, so it claims no proof in the repository for them. I did not reproduce them.
- **`0118`.** The two new table rows match `DataChecks.sideThrusters` and `ShipDef.MOST_SETTLE`. "What is not bounded" matches `DataChecks` lines 358–401: `maxSpeed`, `sight`, `standoff`, `launchEvery`, `pull` and `pullRange` have only a sign check, and `launchMost` and `launchTotal` are bounded. Q9 now asks whether these may freeze unbounded. The test list says which test is untagged and why.
- **`0113` Q1 and `0115`'s format paragraph.**
  - `0113` Q1 now names the mother ship's turrets. That agrees with `underTheRuleSetsAMotherShipKeepsItsTurretsWeaponsItsPartsHullsAndItsOneShield`.
  - `0115` points to `0112`'s addendum of 2026-12-18 and its question 4, and both exist.
- **`granssnitt.md`.** The `ShipDef` row names the two new bounds and the unbounded values, as `0118` does. The `LevelDef` row points to `0112`'s addendum. Whether these rows are frozen properly is `arkitekturvakt`'s.

### R3-B1 (Brist): the playtest protocol still describes the helm and the bots as they were before this commit

- **What.** `docs/waves/W9b/spelprov.md` was last changed in `4e4166c4`, and `65975c2f` does not touch it. Three of its texts are now wrong or incomplete.
  - **Part 6, "The helm and the edges"** (line 245) says that the carrier "driven at an edge or a corner … stops where it still has that room". Since this commit, a helm steered at a heading that leans toward a wall, the edge or the planet slides along it, and slides into a corner (`0117`, "It slides along what it meets"). The protocol does not mention the slide. The form's line (`out of a corner … stops short of the edge, odd: …`) does not ask about it. `0117`'s new "Not checked" line hands exactly this to the human check: "How the slide along a wall feels at the helm, and whether a carrier that follows a wall or slides round the planet does what a person means. That is the W9b human check."
  - **Part 6, "What is new"** (line 232) and **decision F11** (line 351) say that the bots go after "its core when no turret is left". They now go after the shield generators first, then the core. Neither text says that the bots stand off outside the carrier's reach. Neither gives the builder's figure that two medium bots break up an idle crew's carrier in 30–48 s (`0117` Q11). That figure bears on 1 e ("too soon / right / too late") and on F11.
  - **Decision G9** (line 365) asks only whether the bounds are right. `0118` Q9 now also asks whether a mother ship's motion, fighters and parts, and a side thruster's offset, may freeze unbounded. G9 is marked "before the gate", so the customer would answer the narrower question.
- **Why it matters.** The protocol is what the customer plays from and signs against. If it describes the old helm, a person who sees the carrier slide along a wall may take that as a fault. Or they may never try the slide, which is the one new helm behaviour the notes leave to them. If the decision table carries the old question, a freeze could be agreed without the new question being asked.
- **Fix.** The protocol's author updates part 6, the form's helm line, F11 and G9 against `65975c2f`, in a round 3 of `spelprov.md`. Nothing in the code needs to change.

### R3-N1 (Notering): `moduler.md` still says that "what a jet pushes is held to the hard speed cap"

- **What.** The `sim` row in `docs/arkitektur/moduler.md`, which this commit edits, keeps "and what a jet pushes is held to the hard speed cap (`0118`, addendum)". `0118` now says that shots are not held.
- **Why it matters.** It is the same over-reach as R2-N2, in a second place. It is small, because `0118` is the note the row points to.
- **Fix.** "and the ships and loose objects a jet pushes are held to the hard speed cap".

### Not checked in round 3

- **Not run:**
  - `check`, `labb`, `soak`, `perf` and the slow tests;
  - the builder's plants on the bots (`0117`), and round 2's plant on `theHelmGetsTheShipOutOfACornerOfTheFieldItWasDrivenInto`.
- **Taken from the builder, not measured by me:**
  - every figure in `0117`'s "Second round" tables;
  - the rerun soak, balance and ladder results, and the sums.
- **Not done:** I did not start the game.
- **Not looked at:** `DuelBot`'s new code in detail, beyond its gating; that is `flyglabb-domare`'s. The freeze of the new bounds is `arkitekturvakt`'s.

The worktree is clean apart from this section: every plant was reverted, and I checked with `git status`.

### Verdict

**No Hinder.** R2-B1 is closed: the two tags are dropped and the matrix is regenerated. R2-N1 and R2-N2 are closed. One new Brist, R3-B1: `spelprov.md` must be brought up to `65975c2f` (the helm's slide, the bots' order and stand-off, G9) before the customer plays. One new Notering, R3-N1. N1, N2 and N7 are still open, for the gate report. The statuses of all eight W9b requirements stand: 3 `klar`, 5 `pågår`.

## Round 4

Audited on 2026-12-18 at `e0312b79` ("fix: W9b gate round 3: two helms no longer hold each other"), on top of `f692d493` and `9b09345a`. I worked in a detached worktree. I read `git diff 65975c2f e0312b79` in full for `CrewedMotherShipTest.java`, `CrewedMotherShipBotsTest.java`, `MotherShips.java`, `DuelBot.java`, `docs/krav/matris.md`, `docs/adr/0117` (addendum: "Tests", "Third round", "Not checked", "How to try it", "Questions for the customer"), `0118`, `granssnitt.md`, `moduler.md` and `docs/waves/W9b/spelprov.md`. I also read the commit messages of the three commits.

### Verdict, round 4

**No Hinder. R3-B1 and R3-N1 are closed. The three new FX_R03.13 tags are right, none is in advance, and the matrix is in step. One new Brist (R4-B1): `0117` hands the feel of the new "draw apart" step to the W9b human check, but neither the playtest protocol nor `0117`'s "How to try it" gives a way to meet it, and the protocol was not checked against `e0312b79`. Three new Noteringar.**

The statuses are right: 3 `klar` (FX_R03.14, FX_R06.11, FX_R06.12) and 5 `pågår` (FX_R03.13, FX_R07.03.15, FX_R07.07, FX_R11.20, FX_R12.05). `git diff 65975c2f e0312b79 -- docs/krav/krav.yaml` is empty. None of the eight has a `manuell:` line, and none is `klar` on a human check. FX_R03.13 gains three tests but stays `pågår` for the signed human check, which is right.

### Runs

- **`./gradlew quick kravGenerate kravCheck` at `e0312b79`:** BUILD SUCCESSFUL, exit 0, in 2 min 50 s on the loaded machine.
  - `kravCheck`: `414 requirements, 273 done, 369 cited by tests`. That is the same as round 3, as it should be: FX_R03.13 was already cited.
  - `git status` was clean after `kravGenerate`. So `matris.md` matches the tags.
  - In that run `:sim:test` and `:ai:test` came from the build cache, so I ran both suites myself, below.
- **Unplanted, run by me with `--no-build-cache`:**
  - `CrewedMotherShipTest`: 18 tests, 0 failures, 23.0 s;
  - `CrewedMotherShipBotsTest`: 4 tests, 0 failures.
- **The matrix diff.** Only the FX_R03.13 row changed. It gained exactly the three tests named in the task, and lost none. No other row changed in `f692d493` or `e0312b79`.

### Round 3's findings, and the open round-1 notes

| Finding | Closed? | What I checked |
|---|---|---|
| R3-B1: `spelprov.md` behind `65975c2f` | **Closed for `65975c2f`** | `f692d493` adds a "Round 3" to `spelprov.md`. Part 6 now describes the slide ("Driven at an edge, a wall or the planet at a slant, it slides along it instead of stopping; head on, it stops with that room kept"). The form's helm line asks "the slide along an edge, as meant". "What is new" and F11 give the order turrets, shield generators, core, the stand-off, and the 30–48 s. G9 carries both halves of `0118` Q9. The protocol is now behind `e0312b79` instead (R4-B1). |
| R3-N1: `moduler.md` and the jet | **Closed** | The `sim` row now reads "the ships and loose objects a jet pushes are held to the hard speed cap". |
| N1: signature lines, `manuell:`, FX_R12.05 | **Open, for the gate report** | Unchanged. There is no `docs/waves/W9b/grindrapport.md`, and none of the five `pågår` requirements has `manuell:`. When the gate report is written, it needs one line per requirement for the customer's own "FX_R…: godkänt av …". For FX_R12.05 the line must say that a signature covers the human check only. The series proof of curved hits round a body is still missing unless the customer answers `0119` question 5 (in the protocol, 4 b or 4 c and decision H5) with yes. A bare signature must not be read as that answer. |
| N2: questions that bear on formats that freeze at this gate | **Open, for the gate report** | The questions are marked "before the gate" in the notes and in `spelprov.md` section 9, among them G6 and G9 (ship format 6). None is answered yet. The gate report must put them to the customer before the signature, not after. |
| N7: `README.md` says nothing of W9b | **Open, for the gate** | `git diff 65975c2f e0312b79 -- README.md` is empty. Step 7 of the gate may claim for W9b only what `check` or a person has shown. In particular, curved hits round a body are not shown in a measured series, "Riktad sköld" is not in balance, and no shipped level has wormholes or walls that wear. |

### The tags added in these commits

After each plant I reverted with `git checkout HEAD -- <file>`, and checked with `git status`.

| Test | Tag | Verdict | Plant, and what caught it |
|---|---|---|---|
| `CrewedMotherShipTest.atTheHelmTheGamesCarrierSlidesAlongASlantedFaceAndRoundABodyEitherWay` (`f692d493`) | FX_R03.13 | **Right.** The helm steers the game's carrier along a 45° face and round Moderskeppen's planet, both ways, at leans of 30° and 60°. It is the same kind of test as round 2's slide along an axis wall: part of "en som styr". It asserts the distance (over half of 25 e/s × cos(lean) × 30 s; 25 e/s is `enemy-carrier.json`'s `maxSpeed`) and the room kept (least gap ≥ reach). | P1: `MotherShips.slides` made to stop at the first step that fits, so that a fitting step along an axis wins, as in round 2 (`if (kept <= best)` → `if (best > 0)`). Fails: "along the slanted face, north-east, leaning 30.0: 188.6411844257524 e". That is `0117`'s figure. The planet half fails later in the same loop, so this plant does not reach it. I did not plant it separately. |
| `CrewedMotherShipTest.twoCarriersAtTheHelmHeldSideOnByEachOtherGetApartByEitherHelmAlone` (`e0312b79`) | FX_R03.13 | **Right.** Either helm alone gets its carrier out of a lock with the other crewed carrier: over 300 e away and turned over 150° with throttle, turned over 150° without. Each step it also asserts that no part lies in the other's or outside the field. It is part of "en som styr": a helm that can steer. | P2: `drawsApart` made to return `false` at once. Fails: "Västra turning right with throttle went 0.025000000000414642 e". That is `0117`'s "0.025 e". |
| `CrewedMotherShipTest.aCarrierPressedAgainstTheEdgeByTheOtherDrawsApartNoFartherThanTheEdge` (`e0312b79`) | FX_R03.13 | **Right, as a guard.** Three controls of Västra's helm, pinned against the north edge by Östra, keep it in the field and out of Östra's parts. That the helm keeps its ship within the field's rules is part of "en som styr", as round 2's corner tests are. It asserts nothing about drawing apart: `apart`'s return value is dropped. `0117` says so ("It passed before the rule too, so it guards only the rule's check whether the step fits"). See R4-N2 for its name. | P2 (rule off): **passes**, as `0117` says. P3: `drawsApart` without its `fits` check (the room check kept). Fails: "Västra left the field at tick 6". That is `0117`'s figure. The other 17 tests passed under P3. |
| `CrewedMotherShipBotsTest.aBotKeepsOutOfTheWayOfEveryCrewedMotherShipNotOnlyTheOneItAttacks` (`e0312b79`) | none | **Right to have none.** It shows the bots' crash check, which FX_R03.13's text does not cover (R2-B1). No other W9b requirement is about it. | P4: `DuelBot.awayFromCrash` made to skip every mother ship but the one whose part the bot attacks (by `id`), as in round 2. Fails: "seed 3: the bots flew into a carrier's parts ==> expected: <[]> but was: <[5: Östra.aktertorn-babord]>". That is `0117`'s figure. The other three bot tests passed. |

No test in `f692d493` or `e0312b79` is tagged in advance. Each of the three tags shows behaviour that the code has at that commit and that a plant in the code breaks (the guard test by its own plant).

### The notes' wording

- **`0117`, addendum, "Tests".** I compared the four new entries with the code. These match: the leans, the "at least half as far" bound, the reach, the 300 e / 150° / 300 e asserts, the three controls of the pinned test, the seats and seeds of the bot test, and the planted figures (P1–P4 above).
- **`0117`, "Third round".**
  - The rule's description matches `MotherShips.drawsApart`:
    - it is tried after the move, the slide and the turn in place, and before getting away (`move`, the `drawsApart(…) || getsAway(…)` branch);
    - it acts only when `steered`;
    - it looks only at other mother ships' anchored parts, the sum of unit directions, with no turn;
    - its velocity changes by `accel × DT` at most, and it moves only where the ship fits and, with `keepRoom`, keeps its room.
  - The slide's description matches `slides`: the best of the axis steps and the first turned step that keeps more.
  - The "touch" distance of 0.41 e agrees with 25 e/s and a reach near the protocol's "about 180 e" at 8°/s. I did not compute the exact reach.
  - "It passed before the rule too" and "a step away from the nearest touching part alone … passes the test too" are honest limits. I reproduced the first (P2), not the second.
  - **Taken from the builder, not measured by me:**
    - the 14-control table, the edge-pin figures (0.3 e) and the "8 of 12 drive times";
    - the bot probe table (51/48/27 → 1/1/1) and the "96–99.6 %" diagnostic;
    - the soak, `:ai:slowTest`, balance, lab and sum results.
    The probes are marked as removed, so the note claims no proof in the repository for them.
- **`0117`, "Not checked".** It lists the lock reproduced by placing, not by driving, the unsearched lock shapes, and the feel of the step apart. That is right, but see R4-B1.
- **`spelprov.md`.** Round 3 is "Read, not played", against `9b09345a`. It does not cover `e0312b79` (R4-B1).
- **The commit trailer of `e0312b79`** (R4-N1).

### R4-B1 (Brist): the feel of the step apart is handed to the human check, but the human check has no way to meet it

- **What.**
  - `0117`, addendum, "Not checked", third bullet of "Third round": "How the step apart feels at the helm: the carrier moves sideways, up to its top speed, while the helm asks for a turn. That is for the W9b human check."
  - `0117`, addendum, "How to try it" says only "The route above stands", and that route crews one carrier.
  - `spelprov.md` was last changed in `f692d493`. Its round 3 says it was checked against `9b09345a`, and its "What you need" says "`9b09345a` or later … If you play a later build, ask the builder first to check this protocol against it". Part 6 crews Västra only, and Östra is the computer's. Nothing in it tells the players that their carrier may step sideways when it is held by another mother ship. No step asks them to drive Västra against Östra, and no line of the form asks about it.
  - By reading the code, `drawsApart` acts against any other mother ship's anchored parts, crewed or not. So in part 6 it can arise only if Västra's helm drives it against Östra. I did not play it.
- **Why it matters.** It is the same gap as R3-B1, for the next commit. A note hands a new behaviour to the human check, but the protocol the customer plays and signs from neither describes it nor asks about it. A player who meets it may take the sideways step for a fault. If no one meets it, the "not checked" stays unchecked under a signature that seems to cover it.
- **Fix.** The protocol's author adds a round 4 to `spelprov.md` against `e0312b79`. It should either:
  - add an optional step to part 6 (drive Västra against Östra, then turn away) and a line on the form; or
  - say plainly that the step apart is not tried in this protocol. Then `0117` "Not checked" should say it stays unconfirmed, not that the human check covers it.

  Either way, the protocol should name the bots' change (they keep clear of every crewed carrier, their own team's too) as not met in part 6, where no bot shares Västra's team. Nothing in the code needs to change.

### R4-N1 (Notering): `e0312b79`'s trailer names FX_R11.20, which the commit does not touch

- **What.** `e0312b79`'s message ends "Krav: FX_R03.13, FX_R11.20". FX_R11.20 is "En editor för skeppsformer och skeppsklasser." The commit changes `MotherShips.java` (the helm), `DuelBot.java` (the bots' crash check), the two crewed-mother-ship test classes, `0117`, `matris.md` (FX_R03.13's row only) and `telemetri-grind.md`. Nothing in it touches the ship editor, `editor-core`, ship format 6 or `0118`. Neither `0117` nor `telemetri-grind.md` mentions FX_R11.20. The bots' change concerns the bots against crewed mother ships. As far as a requirement is touched, that is FX_R03.13, already in the trailer. R2-B1 found that FX_R03.13's text does not cover the bots' behaviour itself.
- **Judgement.** The trailer is wrong. It should have been "Krav: FX_R03.13". The `commit-msg` hook checks only that the IDs exist, and nothing builds the matrix from trailers. So no status and no row of `matris.md` is affected. It does mislead anyone who traces FX_R11.20 through `git log --grep`.
- **Fix.** Do not rewrite the history for it. Say it in the gate report, or in the next commit's message ("`e0312b79`'s trailer should have read `Krav: FX_R03.13`; it does not touch FX_R11.20").

### R4-N2 (Notering): the pinned test's name says more than it shows

- **What.** `aCarrierPressedAgainstTheEdgeByTheOtherDrawsApartNoFartherThanTheEdge` (`CrewedMotherShipTest`, line 817 onward) asserts only, through `apart`, that the carriers stay in the field and out of each other's parts. It drops `apart`'s distances. With `drawsApart` switched off it passes (P2). So nothing in it shows that the carrier "draws apart". `0117` says this correctly, and the tag is right (above).
- **Why it matters.** `CLAUDE.md`: "Ett test visar ett beteende och heter efter det." A reader of the matrix sees a test name that claims the step apart near the edge.
- **Fix.** A name like `aCarrierPressedAgainstTheEdgeByTheOtherStaysInTheFieldWhateverItsHelmDoes`, and `kravGenerate`.

### R4-N3 (Notering): a choice about the bots is "left open for the customer's gate" but not asked

- **What.** `0117`, "Third round": "A mother ship no one crews is still not seen. Seeing every mother ship would also mend the telemetry review's bots-only crashes, but it would move the soak, … and the balance series … So it is left open for the customer's gate." Question 11 of the addendum, and F11 in `spelprov.md`, do not ask it. Q11 still says only "keeps out of the way of its parts", without "of every crewed one" and without the uncrewed case.
- **Why it matters.** It is the same pattern as round 1's N3. The customer reads the questions, and a choice placed in the body of a note is easy to miss.
- **Fix.** Add it to Q11 and F11: "Should the bots also keep clear of a mother ship no one crews? It would mend bots-only crashes, and it would move the soak and the balance series."

### Not checked in round 4

- **Not run:** `check`, `labb`, `soak`, `perf` and the slow tests. I did not plant the planet half of the slanted-face test separately, nor the "nearest part alone" variant of `drawsApart`.
- **Taken from the builder, not measured by me:** every figure in `0117`'s "Third round" tables and lists that no test asserts (listed above).
- **Not done:** I did not start the game.
- **Not looked at, and not mine:**
  - `DuelBot`'s change beyond its gating and the loop over mother ships (that is `flyglabb-domare`'s);
  - whether `moduler.md`'s `sim` row should name the step apart (`arkitekturvakt`'s);
  - `quick`'s time budget with `CrewedMotherShipTest` at about 23–31 s and the new bot test at up to about 21 s on this loaded machine (`arkitekturvakt`'s).

The worktree is clean apart from this section: every plant was reverted, and I checked with `git status`.

### Verdict

**No Hinder.**
- R3-B1 and R3-N1 are closed.
- The three new FX_R03.13 tags each show part of the requirement, and each fails under a plant in the code. The third is a guard, and `0117` says so. None is tagged in advance. The untagged bot test is rightly untagged. `matris.md` is in step.
- One new Brist, R4-B1: `spelprov.md` and `0117` must agree on whether the human check covers the step apart. If it does, the protocol needs a round 4 against `e0312b79`.
- Three new Noteringar:
  - R4-N1: `e0312b79`'s trailer wrongly names FX_R11.20;
  - R4-N2: the pinned test's name;
  - R4-N3: the uncrewed-carrier choice is not asked.
- N1, N2 and N7 are still open, for the gate report.
- The statuses of all eight W9b requirements stand: 3 `klar`, 5 `pågår`.

## Round 5

Audited on 2026-12-19 at `ee12fb25` ("docs: W9b playtest protocol checked against 332fa502"), on top of `3bcb180f` and `332fa502`. I worked in a detached worktree. I read `git diff e0312b79 ee12fb25` in full for `CrewedMotherShipTest.java`, `MotherShips.java`, `Bodies.java`, `Walls.java`, `docs/krav/matris.md`, `docs/adr/0117` (addendum: "Tests", "Fourth round", "Not checked"), `moduler.md` and `docs/waves/W9b/spelprov.md`. I also read the commit messages of the three commits, `spelprov.md` sections 1, 6, 8, 10, 12 and 13 as they now stand, and `0117`'s "How to try it" and question 11 as they now stand.

### Verdict, round 5

**No Hinder. R4-B1 is closed: `spelprov.md` now describes the step away and gives a way to try it, and it was checked against `332fa502`. R4-N1, R4-N2 and R4-N3 are closed, R4-N3 in the protocol only. The three new FX_R03.13 tags are right, none is in advance, and the matrix is in step. No new Brist. Two new Noteringar (R5-N1, R5-N2).**

The statuses are right: 3 `klar` (FX_R03.14, FX_R06.11, FX_R06.12) and 5 `pågår` (FX_R03.13, FX_R07.03.15, FX_R07.07, FX_R11.20, FX_R12.05). `git diff e0312b79 ee12fb25 -- docs/krav/krav.yaml` is empty. None of the eight has a `manuell:` line, and none is `klar` on a human check. FX_R03.13 gains three tests but stays `pågår` for the signed human check, which is right. `spelprov.md` section 13 still reads "**Not signed.** Nothing in this protocol is approved."

### Runs

- **`./gradlew quick kravGenerate kravCheck` at `ee12fb25`:** BUILD SUCCESSFUL, exit 0, in 8 min 6 s on the loaded machine.
  - `kravCheck`: `414 requirements, 273 done, 369 cited by tests`. That is the same as round 4, as it should be: FX_R03.13 was already cited.
  - `git status` was clean after `kravGenerate`. So `matris.md` matches the tags.
  - In that run `:sim:test` and `:ai:test` came from the build cache, so I ran the suite myself, below.
- **Unplanted, run by me with `--no-build-cache --rerun`:** `CrewedMotherShipTest`: 21 tests, 0 failures, 0 skipped, 17.8 s for the suite (the longest test, the press against the planet, 17.8 s).
- **The matrix diff.** Only the FX_R03.13 row changed. `…DrawsApartNoFartherThanTheEdge` became `…StaysInTheFieldWhateverItsHelmDoes`, and the row gained exactly the three new tests below. It lost none. No other row changed.

### Round 4's findings, and the open round-1 notes

| Finding | Closed? | What I checked |
|---|---|---|
| R4-B1: the feel of the step apart has no way into the human check | **Closed** | `ee12fb25` adds a "Round 4" to `spelprov.md`, against `332fa502`. Its note at the top and "What you need" now name `332fa502` or later, and what each older build lacks. Part 6 step 3 describes the step away ("Where the helm can neither move, slide nor turn, held by the other carrier, the planet, a wall or an edge, Västra steps straight away from what holds it, sideways if need be, though you only asked to turn") and asks whether it reads "as the ship working itself free, or as being pushed". That agrees with the code: `drawsApart` comes after the move, the slide and the turn in place, and steps from the field's bounds, walls, bodies, a moon's path and anchored objects. Step 5, which seats one person at each carrier's helm, gains a one-minute try: the two carriers side on, each getting away with the other idle, then one pushed against the planet. The box gains "The step away: as meant / pushed / not seen   two carriers side on, each got away alone: …   off the planet: …". So each case `0117` hands to the human check now has a step and a line. The bots: the protocol now says they keep clear of every crewed carrier, "its own team's too", and asks whether they fly into the uncrewed Östra. It does not say that in the main match no bot shares Västra's team; step 5, where each team has a bot and a crewed carrier, is where that case can arise. The bots' crash check is outside FX_R03.13's text (R2-B1), so this does not touch a requirement. Its code is unchanged since `e0312b79`, and `ee12fb25` changes only `spelprov.md`, so `332fa502` is the right build to check against. |
| R4-N1: `e0312b79`'s trailer names FX_R11.20 | **Closed** | `3bcb180f`'s message says "The previous commit's FX_R11.20 should have read FX_R03.13 alone", as proposed. The trailers of the three new commits read `Krav: FX_R03.13`. Each touches FX_R03.13's tests, code or human check, and nothing else of a requirement. |
| R4-N2: the pinned test's name | **Closed** | Renamed `aCarrierPressedAgainstTheEdgeByTheOtherStaysInTheFieldWhateverItsHelmDoes`. `0117` names the old name and the reason, and the matrix is regenerated. No code or note but the reports still uses the old name. |
| R4-N3: the uncrewed-carrier choice not asked | **Closed in the protocol; residue in `0117` (R5-N1)** | `spelprov.md` F11 now asks "Should the bots also keep clear of a mother ship no one crews, as they now keep clear of crewed ones?", with the soak and the balance series named. `0117` question 11 is not changed. |
| N1: signature lines, `manuell:`, FX_R12.05 | **Open, for the gate report** | Unchanged. There is no `docs/waves/W9b/grindrapport.md`, and none of the five `pågår` requirements has `manuell:`. FX_R12.05 still needs `0119` question 5 (in the protocol, 4 b or 4 c and H5) answered yes, or the series proof. A bare signature must not be read as that answer. |
| N2: questions that bear on formats that freeze at this gate | **Open, for the gate report** | `spelprov.md` section 12 lists the eleven "before the gate". None is answered. |
| N7: `README.md` says nothing of W9b | **Open, for the gate** | `git diff e0312b79 ee12fb25 -- README.md` is empty. |

### The tags added in these commits

I planted each fault in `MotherShips.java` and ran the three new tests and the two two-carrier tests (`--tests '*CrewedMotherShipTest.aCarrier*' --tests '*CrewedMotherShipTest.twoCarriers*'`, `--no-build-cache --rerun`). After each plant I reverted with `git checkout HEAD -- <file>`, and checked with `git status`.

| Test | Tag | Verdict |
|---|---|---|
| `CrewedMotherShipTest.aCarrierWedgedAgainstThePlanetGetsAwayByItsHelmAlone` (`332fa502`) | FX_R03.13 | **Right.** Each of seven controls of Östra's helm, wedged as the levels review found it, takes it over 50 e and turns it over 60° in 30 s. Through `apart`, every step keeps both carriers in the field, out of the planet and out of each other, and holds the speed bound. Part of "en som styr": a helm that can steer its ship off what holds it. |
| `CrewedMotherShipTest.aCarrierPressedAgainstThePlanetByTheOtherGetsAwayByItsHelmAloneOnceTheOtherIsIdle` (`332fa502`) | FX_R03.13 | **Right.** The press is driven, not placed, for 40 s with no overlap and nothing in the planet. Then each of four turns of Östra's helm takes it over 40 e and turns it over 45°. Same part of the requirement. |
| `CrewedMotherShipTest.aCarrierWedgedInACornerOrAgainstAPathOrAnAnchoredObjectGetsAwayByItsHelmAlone` (`332fa502`) | FX_R03.13 | **Right.** Four things that hold the carrier (a soft field's corner, two walls, a moon's path, an anchored object), four turns each. Each gets it over 40 e away and turns it over 120°. Every step, no standing part lies in what holds it, and the speed bound holds. Same part of the requirement. |
| `twoCarriersAtTheHelmHeldSideOnByEachOtherGetApartByEitherHelmAlone` and the renamed edge test (`3bcb180f`: the speed bound added to `apart`) | FX_R03.13, kept | **Right.** The new asserts hold the helm to its class's acceleration and top speed, which is part of steering the ship as its class allows. |

| Plant in `drawsApart` | What caught it |
|---|---|
| PB: without the field's edge | The corner test: "a soft field's corner, PlayerInput[turn=1.0, thrust=1.0, …] moved it 0.013888888888998419 e and turned it 0.0 deg". 4 of 5 passed. |
| PC: without the walls | The corner test: "two walls, … moved it 0.013888888888998419 e and turned it 0.0 deg". |
| PD: without the bodies that do not circle a still centre | The wedge test: "PlayerInput[turn=0.0, thrust=1.0, buttons=0, aimAngle=1.8804153] moved it 0.056111111111413335 e and turned it 0.0 deg". The press test: "… moved it 0.0 e and turned it 0.0 deg from 357.67233778774795 e from the planet's centre". |
| PE: without the path of a body circling a still centre | The corner test: "a moon's path, … moved it 0.056111111111413335 e and turned it 0.0 deg". |
| PF: anchored objects limited to other mother ships' parts, as in the third round | The corner test: "an anchored object, … moved it 0.056111111111413335 e and turned it 0.0 deg". |
| PG: `drawsApart` without its limit on the change of velocity (`if (change > most)` never true) | Four of five: the wedge test ("Östra's speed grew by 24.453690018345146 e/s at tick 0, at most 0.06666666666666667"), the corner test ("its speed grew by 10.683095826822004 e/s at tick 10"), the press test (by distance: "moved it 0.008571481971972182 e … from 302.2734874642018 e") and the two-carrier test ("Västra's speed grew by 5.203809543426322 e/s at tick 19"). |

PB to PF give `0117`'s planted figures to the last digit. PG is my own plant. `0117`'s figure ("24.999999999999996 e/s at tick 0") is for a plant it describes only as "drawing apart without it", so the two figures need not agree.

No test in these commits is tagged in advance. Each tag shows behaviour that the code has at `332fa502`, and each kind of thing the step steps away from is held by a plant that fails a tagged test.

### The notes' wording

- **`0117`, "Tests".** The three new entries match the tests: the poses (heading 197.3°, gaps 0.01 e, 300.23 e; 420 e and 260 e, 45° in, 40 s), the controls, the bounds (50 e and 60°; 40 e and 45°; 40 e and 120°), and the planted figures (above).
- **`0117`, "Fourth round".**
  - The rule's description matches `drawsApart`: the five kinds of thing, the sum of unit directions, the "touch" distance, the velocity limit, the `fits` and `keepRoom` check, and the place after the turn in place and before getting away. The `steered` gate is unchanged.
  - "Where only another mother ship touches, the code adds the same directions in the same order": the new terms add zero there, and the two-carrier tests pass unchanged. I did not compare sums bit for bit beyond what `aMatchWithoutCrewsSumsAsBeforeThem` holds.
  - The 28 of 144 presses that still hold Östra one way, and R4-N4's overlap, are honest limits.
  - **Taken from the builder, not measured by me:** the 144 presses and 504 other presses, the measured table, the 28 holds and the traced one, and the lab and sum results. The soak was not run. `0117` says so ("shown by reading the code, not by a run").
- **`0117`, "Not checked".** Each of its three bullets on the human check now has a step in the protocol, but see R5-N2.
- **`moduler.md`.** The `sim` row now names drawing apart "from whatever holds its parts", and the `ai` row the crash check for every crewed mother ship. That is `arkitekturvakt`'s to judge; I checked only that it claims nothing the code lacks.
- **`spelprov.md`.** "Read, not played", against `332fa502`. "Pressed against the other carrier, a helm that keeps pressing may shiver very slightly" rests on the levels review's jitter (`banor-grind.md` R4-N2), not on a test. That is fine for a protocol, which only tells the players what they may see.

### R5-N1 (Notering): `0117` question 11 and "How to try it" lag the protocol

- **What.**
  - `0117` question 11 (line 440 onward) still says only that a bot "keeps out of the way of its parts". It does not ask the uncrewed-carrier question that `spelprov.md` F11 now asks.
  - `0117`'s addendum "How to try it" (line 433) says "The route above stands". It does not point to the step away or to the protocol's step 5.
- **Why it matters.** `spelprov.md` section 9 says its table holds "every question the decision notes `0111`–`0119` leave to you". F11 now asks more than its source. The customer answers from the protocol, so nothing is lost. But anyone who reads `0117` alone, or traces F11's answer back to it, sees a narrower question.
- **Fix.** One line in `0117` question 11 and in "How to try it", at the next commit that touches `0117`. Or the gate report says that `spelprov.md` F11 governs.

### R5-N2 (Notering): step 5 tells the players the way out, so it cannot show whether they find it

- **What.** `0117`, "Not checked", fourth round, second bullet: "Whether a person at the helm finds the other way, and how it feels, is for the W9b human check." `spelprov.md` part 6 step 5 tells the players beforehand: "Turning one way may still hold it while the other carrier stands against it …; try the other way."
- **Why it matters.** Step 5 shows that the other way works by hand, and how it feels. It does not show whether a player who has not been told finds it. That can only show in the main match, if the case arises there. A signature on question 1 should not be read as an answer to "finds it".
- **Fix.** None in the protocol is needed. The gate report should carry "whether an untold player finds the other way" as unconfirmed, unless the customer reports meeting the hold in the main match.

### Not checked in round 5

- **Not run:** `check`, `labb`, `soak`, `perf` and the slow tests. `CrewedMotherShipBotsTest` came from the build cache in `quick`, and its code is unchanged since round 4. I did not run it again.
- **Not planted:** a step away from the nearest touching thing alone, in place of the sum. `0117` says it was not searched.
- **Taken from the builder, not measured by me:** every figure in `0117`'s "Fourth round" that no test asserts (listed above).
- **Not done:** I did not start the game, and I did not play the protocol's new steps.
- **Not looked at, and not mine:**
  - the levels review's R4-N4 (two mother ships placed overlapping freeze), which `0117` leaves open; no requirement's text turns on it;
  - `quick`'s time budget, with `CrewedMotherShipTest` at 17.8 s for the suite and 8 min 6 s for the whole run on this loaded machine (`arkitekturvakt`'s).

The worktree is clean apart from this section: every plant was reverted, and I checked with `git status`.

### Verdict

**No Hinder.**
- R4-B1 is closed: the protocol describes the step away, gives a step and a form line for each case `0117` hands to the human check, and was checked against `332fa502`.
- R4-N1 and R4-N2 are closed. R4-N3 is closed in the protocol, with a residue in `0117` (R5-N1).
- The three new FX_R03.13 tags each show part of the requirement, and each kind of thing the step steps away from is held by a plant that fails a tagged test. The speed bound is held too. None is tagged in advance. `matris.md` is in step.
- Two new Noteringar:
  - R5-N1: `0117` question 11 and "How to try it" lag the protocol;
  - R5-N2: step 5 tells the players the way out, so "finds the other way" stays unconfirmed.
- The statuses of all eight W9b requirements stand: 3 `klar`, 5 `pågår`. None is `klar` on a human check, and nothing is signed.

**Still open across all rounds, for the gate:**
- **N1:** the customer's own signature line per requirement, the `manuell:` pointers, and for FX_R12.05 an explicit answer to `0119` question 5, or the series proof. A bare signature must not count as that answer.
- **N2:** the eleven questions wanted before the formats freeze, put to the customer before the signature.
- **N7:** `README.md` updated for W9b at step 7 of the gate, claiming only what `check` or a person has shown.
- **R5-N1** and **R5-N2** (above).
- Carried and accepted, no action needed: **N4** (the line between `klar` and `pågår`; the gate report should say the human check covers all eight) and **N6** (the part audits' Noteringar).

Every Brist of every round (B1–B4, R2-B1, R3-B1, R4-B1) is closed.

## Round 6

Audited on 2026-12-19 at `27526346` ("docs(waves): the W9b gate report; the gate waits for the customer"), on top of `9425d1de`, `c8f60651` and `ee12fb25`. I worked in a detached worktree. I read `docs/waves/W9b/grindrapport.md` in full, and `git show 27526346` for `README.md`, `docs/krav/krav.yaml` and `docs/krav/matris.md`. I also read `git diff 332fa502 9425d1de` for `0117` and `spelprov.md`; `spelprov.md`'s "Decided in advance" and sections 8, 9 (H), 10, 11, 12 and 13 as they now stand; the plan's W9b section; `0112`'s addendum on the freeze; `0119` question 5; the verdicts and open findings of every round of the six other gate reviews; and `docs/waves/W9/grindrapport.md`'s signature section, for precedent.

### Verdict, round 6

**No Hinder. The statuses are right: 3 `klar`, 5 `pågår`, and the five `manuell:` lines move nothing by themselves. The report's account of FX_R12.05 and of H5 matches N1. R5-N1 is closed and R5-N2 is carried. One new Brist (R6-B1): the signature block has one "Result" for everything, with no row per requirement and no place for H5, which is what N1 asked for. Five new Noteringar.**

The statuses are those of round 5. `git diff 9425d1de 27526346 -- docs/krav/krav.yaml` adds only the five `manuell: docs/waves/W9b/grindrapport.md` lines, to FX_R03.13, FX_R07.03.15, FX_R07.07, FX_R11.20 and FX_R12.05. No `status:` line changed. The three `klar` requirements have no `manuell:`, which is right, because they rest on their tests. The report's "Signature" is empty. `spelprov.md` section 13 still reads "**Not signed.**"

### Runs

- **`./gradlew kravCheck` at `27526346`:** exit 0, `414 requirements, 273 done, 369 cited by tests`. That is the report's figure for `9425d1de`, and it is the same as in rounds 1–5. `kravCheck` includes the check that `matris.md` is what `kravGenerate` makes. So the five rows' new "Mänsklig kontroll" cells are in step with `krav.yaml`.
- **Counted in the tree, not run:** the test methods tagged `render` in `client-gdx` (11 + 48 + 5 + 1 + 16 + 1 = 82), tagged `slow` (18) and tagged `timed` (5). These agree with the report's 82, 18 and 5. I did not count the 1,944 fast tests or the 2,049 in all, which come from a build output I do not have.
- **No code has changed since round 5.** `git diff --stat 332fa502 9425d1de` touches only `0117`, `spelprov.md` and the review reports, and `27526346` only documents. So I ran no tests.

### Round 5's findings, and the open round-1 notes

| Finding | Closed? | What I checked |
|---|---|---|
| R5-N1: `0117` Q11 and "How to try it" lag the protocol | **Closed** | `c8f60651` adds to `0117` Q11 the bullet "every bot keeps clear of the parts of every crewed mother ship, its own team's too, but it does not see a mother ship no one crews", and the question "Should the bots also keep clear of a mother ship no one crews? … is the protocol's decision F11". "How to try it" points to part 6, steps 3 and 5, and says "that protocol governs where it and this note differ". The report's krav row says "fixed in `c8f60651`", which is right. |
| R5-N2: "finds the other way" unconfirmed | **Carried** | Open point 2: "Whether a person finds the way out without being told is unconfirmed: step 5 of the protocol tells the players (requirements R5-N2), so only the main match can show it." The protocol's round 5 says the same. |
| N1: signature lines, `manuell:`, FX_R12.05 | **Mostly met; R6-B1** | The `manuell:` lines are there and point at the report, as W9's do. The FX_R12.05 row (line 49) says what N1 asked: "the human check below (question 4, with 4 b or 4 c "yes"), **and** either a series that shows curved hits round a body or the customer's "yes" to decision H5. A signature on the human check is not by itself that "yes"". Open point 1 and the plan table's "Partly met" agree. That matches `0119` question 5 (H5), the protocol's "FX_R12.05 needs more" and section 10. What is missing is a row per requirement where the customer signs (R6-B1). |
| N2: questions before the freeze | **Met** | Line 96 lists the eleven, P2, C1, D4, E2, F1, G1, G4, G6, G9, H1 and H3, the same as `spelprov.md` "Decided in advance" and section 12's form, and asks for them before the gate. |
| N4: the human check covers all eight | **Met** | Line 41: the three `klar` ones "are still part of the plan's human check … a "no" on question 2 a, 2 b or 2 e would leave a done requirement with a failed check". |
| N6: the part audits' Noteringar | **Left out; acceptable** | I called them "carried and accepted, no action needed" in round 5. None bears on a requirement's text or on a question to the customer. See R6-N3 for those that do. |
| N7: README | **Met, with R6-N4 and R6-N5** | Five W9b rows (`README.md` lines 60–64). Each claims only what `check` shows, but two rows have small gaps. |

### The gate report, claim by claim

"Checked" means that I read it against the source named. "Not checked" means that it is the builder's run, and I had no way to check it.

| Place | Claim | Verdict |
|---|---|---|
| Line 3 | The code at `9425d1de` is `332fa502`'s | **Checked** (`git diff --stat`) |
| Line 5 | Every Brist fixed and checked again; no Hinder; no person has seen W9b | **Checked** against each review's rounds: every Brist was closed by the review that raised it in a later round |
| Lines 9–19 | The runs, the load, the figures for `check`, `labb`, `soak`, `perf` and the smoke test | **Not checked**, except as follows. The counts 82, 18 and 5 match the tree. The lab's 103 / 6 / `0x1e14f245d0ef8b0a` and the soak's headline (1,000 duels, 17,104,104 steps, 879 / 121 / 335, 3,680 W8 lines) match the flight lab's round 5 and the telemetry review's round 4, which ran the same code. Time, perf and smoke figures are the builder's alone. |
| Line 21 | No mother ship, wormhole or wall that wears drawn in the real window | Agrees with the smoke row (a duel between two bots) and with `README.md`'s W3 row. Not re-read in the code. |
| Lines 27–35 | The plan's automatic proof | **Checked** against the plan's W9b section, row by row. "Met, **except** the shield in directions" (C3) and FX_R12.05's "**Partly met**" are the honest verdicts of rounds 1–5. `EditorShipTest` is in `client-core`, and the plan asks for `editor-core`, but `ShipDocumentTest` (in `editor-core`) builds, saves, reads and flies, so the row stands. |
| Lines 39–53 | 3 done, 5 in progress; what each lacks; `manuell:`; `kravCheck` | **Checked** (`krav.yaml`, `kravCheck`). Line 51's "so that a signature here can move them" is too broad for FX_R12.05 (R6-B1). |
| Line 57 | The five rounds and their commits | **Checked** for this review. |
| Lines 61–66 | Each review's verdicts, Brister and new Noteringar | **Checked** against the reports' verdicts and findings. The architecture, image, flight-lab, levels and telemetry rows give the right IDs and figures, among them 213 wedges (levels round 5), 155 → 2 in 160 (telemetry round 4) and 0.0006 e (flight lab R5-N1, 0.00056 e). |
| Line 67 | The protocol's rounds 3–5 "checked … against the code" by the requirements and levels reviews of round 5 | **Says more than was done** (R6-N1) |
| Lines 71–75 | Fixed after the reviews, with commits | **Checked** against the commit list and `0117` / `0118`'s addenda |
| Line 79 | What freezes, and the W9 versions frozen if W9b's gate is first | **Checked** against `0112`'s addendum (level 9, tuning 9, settings 3, records 2, profiles 2) |
| Lines 83–92 | Open points | **Checked** against each review's open findings. Points 1–10 are each sourced correctly. What is left out: see R6-N3. |
| Line 96 | The eleven; "**H5** decides FX_R12.05's status" | The eleven are right. The H5 sentence is short of line 49 (R6-B1). |
| Lines 100–111 | The plan's check, the protocol's conditions 1–4, its times, and what a builder cannot verify | **Checked**, word for word, against the plan and "Decided in advance" |
| Lines 113–123 | Signature | R6-B1 |

### README's W9b rows

| Row | Claim | Verdict |
|---|---|---|
| Line 60 | Side thrusters; `Riktad sköld` in four parts; `Bara laser` "där alla spelare bara har laser och en träff förstör ett skepp" | Shown by the tests named, for the players' own ships. **Too broad** for a mother ship and its gunner (R6-N4). It does not claim balance under `Riktad sköld`, which is right. |
| Line 61 | Wormholes keep the speed; walls worn by shots, blasts and ships; level format 10 and the editor; no shipped level has them | **Shown** (`WormholeTest`, `WornWallTest`, the format, editor and lab tests). It says that no one has flown them. |
| Line 62 | A mother ship for two in Strid on Moderskeppen; the other team's bots go after it; it plays back | **Shown** (`CrewedMotherShipTest`, `CrewedMotherShipGameTest`, and the untagged `CrewedMotherShipBotsTest` in `ai`, rightly cited as a test and not as a requirement's evidence). It says less than `0117`, where any team mode on a level with mother ships crews it, which is fine. |
| Line 63 | The ship editor: shape, values and bounds in format 6; saved, read and flown | **Shown** (`EditorShipTest`, `ShipDocumentTest`, `ShipBoundsFormatTest`, `ShipShapeFormatTest`) |
| Line 64 | Bots sling and aim past or round a planet; lower levels do not; curved hits only in a scene | **Shown, as worded.** The evidence column names the gap, as N7 asked. The row lacks the "no person has seen it" line the other four rows carry (R6-N5). |

### R6-B1 (Brist): the signature block has one "Result" for everything, and no place for H5

- **What.**
  - `grindrapport.md` lines 117–123: one table with "Played by", "Date", "Build (commit)", "Result" and "Signature of the customer". There is no row per requirement and no row for decision H5. W9's gate report has the same table, so this follows a precedent.
  - N1 asked, in every round since round 1, for "one line per requirement for the customer's 'FX_R…: godkänt av <namn> <datum>'", and that for FX_R12.05 "the line must say that the signature covers the human check only".
  - Line 49 says this for FX_R12.05 in the requirements table. But line 51 then says "so that a signature here can move them", and line 96 says "**H5** decides FX_R12.05's status". Neither is quite line 49: a signature alone cannot move FX_R12.05, and H5 alone cannot decide it.
  - The protocol foresees a partial result: "A thing not tried (for example no second person): that sentence of the check stays open, and only that part is played later." A single "Result" cell cannot record that, for example, part 6 was not played while parts 2–5 passed.
- **Why it matters.** All five `manuell:` lines now point at this one signature. `CLAUDE.md` rule 1 lets a requirement become `klar` on "en mänsklig kontroll som en person har skrivit under i dokumentet som `manuell:` pekar på". A builder who later reads "Result: passed" and a signature could set all five `klar`, FX_R12.05 too, with H5 unanswered. Or they could set FX_R03.13 `klar` after a sitting without a second person. Each requirement needs its own row, so that the signature says what it covers.
- **Fix.** These are the exact sentences to change in `grindrapport.md`:
  - Line 51: "The five now have `manuell: docs/waves/W9b/grindrapport.md`, so that a signature here can move them." → "The five now have `manuell: docs/waves/W9b/grindrapport.md`, so that the customer's signature of their own row under "Signature" can move them; FX_R12.05 moves only if H5 is also answered "yes" or a series shows curved hits round a body."
  - Line 96: "**H5** decides FX_R12.05's status." → "**H5** is needed, beside question 4 and the signature, before FX_R12.05 can be `klar`."
  - Line 115, after "None yet.": add "A requirement moves to `klar` only on its own row below. A row left empty, "not tried" or "not passed" moves nothing. A signature in `spelprov.md` section 13 is copied here, word for word."
  - In the table, replace the row "| Result | |" with:
    - "| FX_R03.13, question 1 (passed / not passed / not tried) | |"
    - "| FX_R07.03.15, question 2 c | |"
    - "| FX_R07.07, question 2 d | |"
    - "| FX_R11.20, question 3 | |"
    - "| FX_R12.05, question 4, with 4 b or 4 c "yes" | |"
    - "| FX_R12.05, decision H5 (yes / no / not answered; without "yes", FX_R12.05 stays `pågår` whatever is signed) | |"
    - "| FX_R03.14, FX_R06.11, FX_R06.12 (already `klar`), questions 2 a, 2 b, 2 e | |"
    - "| Must change before W10 | |"

### R6-N1 (Notering): line 67 says that the reviews checked the protocol's round 5, and no review did

- **What.** Line 67: "Rounds 3, 4 and 5 were checked by the builder against `9b09345a`, `332fa502` and `ee12fb25` … the requirements and levels reviews of round 5 checked those rounds' text against the code."
  - My round 4 read the protocol's round 3 (R3-B1 closed).
  - My round 5 and the levels review's round 5 read its round 4, which `ee12fb25` added.
  - Its round 5 came in `c8f60651` and `9425d1de`, after those reviews. No review has read it.
- **What I checked now.** I read the round-5 changes in this round. Step 5's "about 3 min" and "the other helm drives off" agree with `0117`'s fifth round and with `banor-grind.md` R5-N1 and R5-N2 (first touch at 59.4 s, all 7 controls free once the other moves). Step 3's shiver, "far less than a pixel", agrees with `flyglabb-grind.md` R5-N1 (at most 0.00056 e). The code did not change. So there is nothing wrong in the protocol's text. Only the report's sentence about who checked it is wrong.
- **Fix.** Line 67: "the requirements and levels reviews of round 5 checked those rounds' text against the code." → "the requirements review's rounds 4 and 5 and the levels review's round 5 checked rounds 3 and 4 against the code; round 5, text only, was read by the requirements review's round 6."

### R6-N2 (Notering): the protocol still says that no requirement has a `manuell:` line

- **What.** `27526346` adds the `manuell:` lines but does not touch `spelprov.md`.
  - `spelprov.md` line 52 still says "None of the eight has a `manuell:` line yet (section 11, N4)".
  - Section 10 (lines 386–393) still lists "and a `manuell:` line" as missing for the five.
  - Line 7 says "What changed in rounds 2 to 4 is listed at the end", though a round 5 is there. It also does not name `ee12fb25` among the builds it was checked against.
- **Why it matters.** It is the customer's text. It now says less than is true, not more, so nothing is claimed without proof. But the customer reads that something is still to be done that has been done.
- **Fix.**
  - Line 52: "None of the eight has a `manuell:` line yet (section 11, N4)." → "The five in progress point their human check at `docs/waves/W9b/grindrapport.md` (`manuell:`), where your signature is copied."
  - Section 10: drop ", and a `manuell:` line" from the five rows.
  - Line 7: "and round 4 at `332fa502`: …" add ", and round 5 at `ee12fb25`, text only"; and "rounds 2 to 4" → "rounds 2 to 5" (adding ", "Round 5"" to the list).

### R6-N3 (Notering): two open findings that bear on the customer's answers are not in the open points

- **What.** Every review's open Noteringar are in the report or summarised there, with two exceptions that bear on questions the customer answers:
  - **A scripted crew loses its carrier in about 30–40 s, whatever it does** (`telemetri-grind.md` R3-N3, "Stands" in round 4: "The crew won 0 of 360 four-ship matches with two people aboard"; `flyglabb-grind.md` R3-N2, open "for the human check"). The report gives only "no crewed match stalled in 800". The protocol gives 30–48 s for an idle crew, but not that a crew that steers and fires does no better. That bears on question 1 e and F11.
  - **The Moderskeppen row of the balance series sits 0.25 points inside its band** (`telemetri-grind.md` R2-N3, "Stands, unchanged" in round 4). Open point 4 says that seeing every mother ship "would move the soak's and the balance series' figures". It does not say that the row could then leave its band. That bears on F11.
- **Rightly left out, in my judgement:**
  - my N6 and the architecture review's part notes, which the report summarises as "the parts' carried notes";
  - the flight lab's round-1 N2 and N4 and the levels review's round-1 notes, which the protocol covers or which touch no question;
  - the image review's N1–N3 (the side exhaust and a hard bot's shots are in no image). These are for the human check, which line 111 covers in general terms.
- **Fix.** Add to open point 4: "In the telemetry review's probes, a scripted crew, idle, still or steering, lost its carrier in about 30–40 s and won none of 360 matches (R3-N3; flight lab R3-N2). Moderskeppen's row in the balance series is 0.25 points inside its band (R2-N3), so a "yes" to F11 could take it out."

### R6-N4 (Notering): README's `Bara laser` row is too broad for a mother ship

- **What.** `README.md` line 60: "regeluppsättningen `Bara laser` där alla spelare bara har laser och en träff förstör ett skepp". Under the rule set, a mother ship keeps its turrets' weapons and its parts' hulls (`0117`, "What the rule sets do to a mother ship"; `CrewedMotherShipTest.underTheRuleSetsAMotherShipKeepsItsTurretsWeaponsItsPartsHullsAndItsOneShield`). So a player at the guns fires the carrier's own weapons (`flyglabb-grind.md` N3), and one hit does not destroy a mother ship.
- **Why it matters.** It is a small case, and it is decision F10 for the customer. But the README is the one place that says "det här fungerar".
- **Fix.** "regeluppsättningen `Bara laser` där alla spelare bara har laser och en träff förstör ett skepp" → "regeluppsättningen `Bara laser` där varje spelares eget skepp bara har laser och en träff förstör det; ett moderskepp och dess torn följer inte regeluppsättningen (`docs/adr/0117`)".

### R6-N5 (Notering): README's bots row does not say that no person has seen it, and "Läget just nu" stops at W8

- **What.**
  - `README.md` line 64 ends "… inte i serien (`docs/waves/W9b/grindrapport.md`)". Rows 60–63 each say what no person has tried. Row 64 does not.
  - Line 5, "Läget just nu", lists W2–W8 as waiting for the customer, and names neither W9 nor W9b. That was so before this commit too, for W9.
- **Why it matters.** Neither claims too much. But a reader of row 64 alone may take it that the sling has been seen, and a reader of line 5 does not learn that W9b exists or waits.
- **Fix.**
  - Line 64: add, after "inte i serien": ". Ingen människa har sett boten slunga sig eller sikta runt en planet".
  - Line 5: after "… och W8 (lag, lägen och skepp)", add "; W9 (ljud, paket, Flykten) och W9b (de åtta Kan-kraven) är byggda och granskade och väntar likaså", and change "Ingen människa har sett W2 till W8 i rörelse" to "W2 till W9b".

### Not checked in round 6

- **Not run:** `quick`, `check`, `labb`, `soak`, `perf`, the smoke test and any test. The builder's figures for these at `9425d1de` (2,049 tests and 1,944 fast, the times, the perf and smoke figures, and the load) are taken as written. I checked only the counts 82, 18 and 5 in the tree, and those figures that the reviews measured on the same code.
- **Not re-read in the code:** that the smoke test draws no mother ship, wormhole or worn wall (line 21).
- **Not mine:** the soundness of the other reviews' own measurements. I checked only that the report quotes them correctly.
- **Not done:** I did not start the game.

The worktree is clean apart from this section. I checked with `git status`.

### Verdict

**No Hinder.**
- The statuses stand: 3 `klar` (FX_R03.14, FX_R06.11, FX_R06.12) on their tests, and 5 `pågår` (FX_R03.13, FX_R07.03.15, FX_R07.07, FX_R11.20, FX_R12.05). The five `manuell:` lines point at the report. Nothing is signed, so they move nothing. `kravCheck` is green, and the matrix is in step.
- The report's account of FX_R12.05 and H5 (lines 34, 49 and 83) matches N1 and `0119` question 5. R5-N1 is closed and R5-N2 is carried. N2 and N4 are met, and N7 is met with two small gaps.
- One new Brist, R6-B1: give each requirement, and H5, its own row in the signature block, and bring lines 51 and 96 into line with line 49. It should be fixed before the customer signs.
- Five new Noteringar:
  - R6-N1: line 67 credits the reviews with reading the protocol's round 5;
  - R6-N2: the protocol still says that there are no `manuell:` lines;
  - R6-N3: two telemetry and flight-lab notes that bear on 1 e and F11 are not in the open points;
  - R6-N4: README's `Bara laser` row and the mother ship;
  - R6-N5: README's bots row and "Läget just nu".
- Every Brist of rounds 1–5 is closed.
