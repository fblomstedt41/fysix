# W6 gate, round 2: requirement audit

**Auditor:** kravrevisor, 2026-12-03.

**Commit reviewed:** `f09a0e5` ("golden: the four enemy classes beside the players, approved"). Round 1 is `docs/waves/W6/krav.md`, at `9a6a186`.

**Scope, as the caller set it:**

1. Every `@Krav` added, changed or removed in `git diff 9299d37 f09a0e5 -- '*.java'`: 18 tests, with 24 added test–requirement pairs and one tag removed.
2. Whether FX_R12.02 can stay `klar` after the telemetry review's D1.
3. Whether FX_R07.09 is still shown whole after `31938e3` removed one of its tags.
4. The new render test against the approved `game-enemies.png`.
5. The state of round 1's two Brister and nine Noteringar.
6. The ADR addenda dated 2026-12-03 (`0065`, and `0062`'s one) and `docs/waves/W6/omfang.md`.

**How.** I made my own `git clone --shared` of the `w6` worktree, checked out `f09a0e5`, and ran Gradle and planted faults only there. Each fault was planted alone, the module's whole test task was run (`:sim:test`, `:ai:test`, `:format:test`, `:client-core:test`, or `:client-gdx:renderTest`), and the file was restored with `git checkout`. "Caught" means a test failed and I read the failure. "Survived" means the test task was executed (not taken from the cache) and passed. 43 runs with a planted fault, all listed in the appendix. The clone was clean (`git status` empty) at the end.

I changed nothing in the `w6` worktree or the main checkout. This file is the only file I wrote there, and it is untracked.

**The worktree moved on while I worked.** It is now at `9908d19`, which installs `game-waves.png` and adds a render test tagged FX_R09.01.04. I did not review that commit.

## Verdict

- **No Hinder.** Every `klar` requirement these tags name is still shown whole: FX_R12.02, FX_R12.06, FX_R12.07, FX_R09.01.04, FX_R06.04.06, FX_R07.03.07, FX_R07.09 and FX_R19.05. `krav.yaml` did not change between `9299d37` and `f09a0e5`, so no status moved.
- **Three Brister.**
  - **B1:** two tags name a requirement that their test does not show (CLAUDE.md rule 1):
    - FX_R07.09 on `ComputerShipTest.aPathsPointOutsideThePlayingFieldIsAProblem`;
    - FX_R12.06 on `ComputerShipTest.aComputerShipsPlaceNeedsRoomForAShipItPushesAsideWhenItComesIn`.
  - **B2:** ADR `0065`'s physics addendum says the new `RespawnTest` fails with the old push. At `f09a0e5` it does not.
  - **B3:** `omfang.md` says the priority order is shown "for every task". For ships that flee it is not.
- **Of the 24 added pairs, 21 are shown, 1 is partly shown and 2 are not shown.** In every pair I judged shown or partly shown, at least one planted fault was caught by that test.
- **FX_R12.02 can stay `klar`.** The case of a pad that stands on a planet is now shown, and both faults I planted there were caught. The new test is weaker than its name, though (N1).
- **FX_R07.09 is shown whole without the removed tag.** Its three conditions and the refusal to start were each caught by tests tagged FX_R07.09.
- **The new render test catches both faults I planted:** an enemy drawn with the player's outline, and an enemy drawn in another colour.
- **Round 1:** both Brister are fixed. Five of the nine Noteringar are still open, and none of those five is listed as open anywhere yet (N2).
- **For the gate:** the three Brister are quick to fix. The gate also waits on the customer's signed human check, which no test replaces.

## 1. The tags added or changed since `9299d37`

What the verdicts mean:

- **shown:** the test shows a part of the requirement, and a fault planted in that part was caught by the test.
- **partly shown:** the test touches the requirement, but shows less of it than its name, or the documents, say.
- **not shown:** the test shows no part of the requirement's text. Such a tag breaks rule 1.

| Test | Requirement | Verdict | Faults planted (appendix) and result |
|---|---|---|---|
| `BotFlightTest.aBotLowOnFuelLandsOnAPadThatStandsOnAPlanetAndFillsUp` | FX_R12.02 | **shown** (see N1) | PAD1 (the exemption for a pad on a body removed): **caught**, "easy: it filled up on the pad". SERV0 (a bot never wants fuel): **caught**. |
| `ComputerShipsTest.aDroneFarAboveALandedShipComesWithinReachOfItsGun` | FX_R12.06 | **shown** | REACH1 (it holds still at any distance again): **caught**, "medium: came no nearer than 2378.87". The test flies the shipped drone (`BotWorlds` reads `data/ships/enemy-drone.json`), and shows it able to reach a landed target. The code it guards is the attack shared by every ship, so FX_R12.07's "jaga" would fit the test as well. |
| `WavesGameTest.onTheWaveLevelThePlayersStartOnThePlanetUnhurtAndTheirSharedPadIsNoOnesColour` | FX_R07.09 removed; FX_R09.01.04 kept | **The removal is right.** The test shows that the shipped level's start points are playable, not the check that FX_R07.09 asks for. | BANNER (round 1's fault: the wave's line never fades): **caught** by this test. |
| `GameRenderTest.eachEnemyClassIsDrawnInItsOwnOutlineInTheEmbersColourBesideThePlayers` | FX_R12.06 | **shown** | RENDER1 (every computer ship drawn with the player's outline): **caught**, 338 pixels differ. |
| same | FX_R14.19 | **shown** | RENDER1: **caught**. RENDER2 (computer ships drawn in LIGHT, not EMBER): **caught**, 1,984 pixels differ. |
| `FormatsTest.aWeaponWithoutANameIsRefusedNamingItsId` | FX_R19.05 | **shown** | WID1 (the format's id check removed): **caught**. Without it, a weapon file with `"id": null` is read without a word. |
| `FormatsTest.aListOrAnEntryOfOneGivenAsNullIsRefusedNamingIt` | FX_R19.05 | **shown** | NULL1 (the walker sees no fields): **caught**. Without it the message names the record `LevelDef`, not the field: "Cannot construct instance of `LevelDef` … "coll" is null". |
| `ComputerShipTest.aPathsPointOutsideThePlayingFieldIsAProblem` | FX_R12.07 | **shown** (thin) | PATHPT1 (a point left of the field accepted): **caught**. A path is what the behaviour "följ en väg" names. Refusing a point that no ship can reach belongs with the check `whatAComputerShipOrAWaveNamesMustBeThereAndBeItsBehavioursOwn`, which round 1 accepted under the same tag. |
| same | FX_R07.09 | **not shown** (B1) | FX_R07.09 is about start points. A path's point is not a start point; no ship starts or comes back there. |
| `ComputerShipTest.aPlayerLandedWithAnEmptyTankInTheWavesComesBackAtItsStartWithItsLives` | FX_R09.01.04 | **shown** | DRY1 (the Waves' rule not called): **caught**, "never came back". DRY2 (the rule off for players): **caught**. |
| `ComputerShipTest.whatLiesWhereAShipOfAWaveComesInIsPushedAsideIntoRoomNeverIntoAWall` | FX_R09.01.04 | **shown** | ROOM1, ROOM2 and ROOM3 (below) are all caught. The test is about a wave's ship coming in. |
| same | FX_R04.19 | **shown** | ROOM1 (the old straight push): **caught**, "the stone touches the wall at x 1000.0". ROOM2 (touching a wall counts as room): **caught**, x 999.52. ROOM3 (only the straight way is tried): **caught**. |
| `ComputerShipTest.aComputerShipsPlaceNeedsRoomForAShipItPushesAsideWhenItComesIn` | FX_R12.06 | **not shown** (B1) | EROOM1 (the room check off) and EROOM2 (room for the ship's own class only): both **caught**, but not as FX_R12.06. The test checks where any computer ship may be placed. It uses `TestWorlds.shipClass("enemy-drone", …)` and a made-up "enemy-big", so it would pass with no enemy type in the game. |
| same | FX_R19.05 | **shown** (thin) | The same two catches. The check names the field (`enemies[e] (room for a ship pushed aside)`) and does not throw. That is the reading under which round 1 accepted `aMatchIsRefusedWhenAComputerShipCannotFlyThere`. |
| `ComputerShipTest.aShipMovingBackwardLaysItsAnchoredMineBehindItsMotionAndDoesNotRunIntoIt` | FX_R06.04.06 | **shown** | MINEB1 (an anchored mine laid behind the nose again): **caught**, "behind its motion: 1871.6 at 1886.9". |
| `ComputerShipTest.anAnchoredMineIsNotLaidWhereAMovingBodyWouldPassThroughIt` | FX_R06.04.06 | **shown** | MOON1 (the rule applied to free mines, not anchored ones): **caught**. MOON2 (`Bodies.inPathOf` never true): **caught** by this test and by three tests of the level's check, as the ADR says. |
| same | FX_R04.18 | **shown** (thin) | MOON1 and MOON2. It shows one guard: an anchored object is never laid where a body would pass through it. The other tests of that guard are tagged FX_R06.04.06 and FX_R07.03.07, not FX_R04.18. |
| `ComputerShipTest.aMineNotYetArmedTakesNoHarmFromWhatRunsIntoItAndGoesOffOnceArmed` | FX_R06.04.06 | **shown** | MINEARM1 (an unarmed mine takes harm from a ram): **caught**. |
| `LevelRulesTest.aMatchWithAWeaponWithoutANameIsRefusedNamingItAndTheCheckDoesNotThrow` | FX_R19.05 | **shown** | WNAME1 (the match's id check off): **caught**. The check then throws a `NullPointerException` in `Ships.shotMass` (`LevelRules.laden`). The weapon is made in memory; the file case is the `FormatsTest` above. |
| `RespawnTest.aShipPushedOffAStartPointBesideAWallGoesWhereThereIsRoomNotIntoTheWall` | FX_R07.14 | **shown** | SPAWN1 (with none free, the next start point is used): **caught**, "at its own start point, with none free". PUSH0 (nothing is pushed aside) is **not** caught by this test, only by the older `aTakenStartPointGivesWayToTheNextFreeOneAndWithNoneFreeTheWayIsCleared`. |
| same | FX_R04.19 | **partly shown** (B2) | The outcome is shown: the pushed ship never touches the wall. But ROOM1 (the old push) alone **survives** this test, and MOVER1 (no lead-out) alone survives it too. Only the two together are caught ("x 1006.0"). The test's name and ADR `0065` say it guards the push into room. |
| `TurretTest.itLeadsForTheLevelsDragOnItsShotAndHitsAShipThatHoldsItsSpeed` | FX_R06.10 | **shown** | TURDRAG1 (the lead without drag): **caught**, "expected 44 but was 0". |
| `TurretTest.aTurretGivenAWeaponThatLaysMinesIsRefusedAndEveryOtherShippedWeaponIsTaken` | FX_R07.03.07 | **shown** | TURMINE1 (a mine-laying weapon accepted): **caught**, for 'mine'. The test is about the turret's property "vapen". |
| same | FX_R07.04 | **shown** | TURMINE1. A field value that would have no effect is refused. |
| `MoverTest.aCircleWhoseMiddleIsInsideAWallIsLedOutOfItNotDeeperIn` | FX_R04.19 | **shown** | MOVER1 (no lead-out): **caught**, x 1006 for 994. MOVER2 (the velocity into the wall kept): **caught**, "still going in at 30.0". |

That is 24 added pairs: 21 shown, 1 partly shown, 2 not shown. Two test changes carry no tag change:

- **`EnemyLadderTest`** (`6b61634`) changed how a Waves match is counted. Its tags and its assertion on scores are unchanged.
- **`ExtremeNumbersTest`** (`e4588b3`) moved its path point inside the field. That is test data, made so the new path check does not refuse the sweep's level.

## 2. FX_R12.02: does `klar` stand after telemetry D1?

**Yes.**

**The requirement.** FX_R12.02's order is shown rung against rung, at every level: crash, then shots, then refuel or repair, then task or attack, then patrol. Round 1 found that, and the tests still pass at `f09a0e5`.

**D1's case: a pad that stands on a planet.**

- The new test runs on Vågbrytaren made a duel's, at each difficulty.
- It catches the fault that brings D1 back (PAD1). It also catches a bot that never goes for fuel (SERV0).
- So it is not an accident of falling: the bot goes for the pad because it is low, and it stays on the pad until it is full.

**What the test does not show (N1).** It burns fuel ten times as fast as the shipped rate. With that, my probe showed the bot running dry before it reaches the pad, at every difficulty:

- it chose the pad at 23.8–25.0 fuel (of 100);
- it ran dry 46–184 e above the pad, 6–14 s later;
- it then fell onto the pad and was filled.

So the test would pass for a bot that hovers over the pad until dry. That was the first half of D1. The second half was bouncing off the pad, and that is what the test shows gone.

**My probe** (a throwaway test in my clone, never committed; numbers checked):

| Burn rate | Level | Chose the pad at | Ran dry before landing? | Fuel when filled | Left the pad after filling |
|---|---|---|---|---|---|
| ×10 | easy, medium, hard | 16.2, 17.4, 19.1 s | yes, all three | 0 | yes: up to 737, 1,110 and 1,251 e away |
| ×4 | easy, medium | 48.0, 47.9 s | yes, both | 0 | yes: 585 and 1,286 e |
| ×2 | easy, medium | 93.9, 95.0 s | **no**: 6.1 and 11.5 left | — | yes: 540 and 1,152 e |
| ×4, ×2 | hard | never ran low in 240 s | — | — | — |

At the shipped rate (×1), the bot should arrive with more left than at ×2. That is my assumption from the trend; I did not run ×1. The bot leaving the pad after filling is the third half of D1's proposed test ("and takes off"), and it holds in every run.

## 3. FX_R07.09 without the `WavesGameTest` tag

**The requirement:** start points are checked when a level loads. A start point inside a wall, inside a body, or where the pull beats the Fighter's acceleration gives an error, not an unplayable level.

**It is shown whole.** Each part has a planted fault caught by a test tagged FX_R07.09:

- **inside a wall:** SPWALL, caught by `LevelRulesTest.aStartPointInsideOrTouchingAWallIsAnError`, `MatchTest.aMatchIsCheckedForEveryShipClassBeforeItStarts` and five more;
- **inside a body:** SPBODY, caught by `aStartPointInsideABodyIsAnError`;
- **the pull beats the engine:** SPPULL, caught by `aStartPointWhereGravityBeatsTheEngineIsAnError`, `EquipmentTest.aStartPointIsCheckedForTheEngineWithTheLoadThePilotCarries`, `MatchTest…` and `aRaceGateNeeds…`;
- **an error, not an unplayable level:** SPLOAD (`Simulations.create` no longer refuses), caught by ten tests, five of them tagged FX_R07.09 (`aStartPointInsideOrTouchingAWall…`, `aStartPointWhereGravityBeats…`, `aStartPointInTheWayOfAMovingBody…`, `aStartPointOutsideTheField…`, `aRaceGateNeeds…`). Their helper asserts that creating the level throws.

The editor's side (`CheckTest.theStartPointsAreJudgedWithTheHeaviestLoadAPlayerMayChoose`) and the shipped level (`LabTest.theShippedLevelIsPlayable`) are tagged too; I did not plant faults against those two.

**The matrix row** (`docs/krav/matris.md:72`) still lists `ComputerShipTest.aPathsPointOutsideThePlayingFieldIsAProblem`, which does not belong there (B1).

## 4. The render test and `game-enemies.png`

**The image.**

- The installed reference's SHA-256 is `dfd01d87…ec38`. That is the sum `bildgranskare` approved (`bilder-runda-2.md:31`).
- My render at `f09a0e5` is byte-identical to it (`cmp`).

**What I saw in it, enlarged:**

- four computer ships in the embers' colour, each with an outline of its own: a small notched arrowhead, a dart, a triangle, and a bulky shape trailing a mine with its faint trigger ring;
- the two players in green and yellow, with their marks.

**The test.**

- `./gradlew :client-gdx:renderTest --tests '*GameRenderTest*'` ran 9 tests, with 0 failures, and the probe was rendered anew.
- Both faults I planted were caught by `eachEnemyClassIsDrawnInItsOwnOutlineInTheEmbersColourBesideThePlayers` alone (RENDER1, RENDER2).

**Its tags.**

- **FX_R12.06:** four of the five types are drawn; the turret is in `game-objects.png`.
- **FX_R14.19:** the computer's side is told from the players by both colour and shape.
- FX_R14.19 stays `pågår`, rightly. `bilder-runda-2.md` N11 notes that the drone and player 4 share the embers' colour and differ only in size and tail.

## 5. Round 1's findings at `f09a0e5`

| Round 1 | Now | Listed as open? |
|---|---|---|
| **B1:** no scope document; FX_R06.10's turret difficulty not recorded | **Fixed.** `omfang.md` has a row for each of the three `pågår` Ska requirements, including the turret difficulty that `0062` promised. `0062:45` itself still says "Higher difficulties come with the bots' difficulties of W6"; the `omfang` row now says that this was not built. | – |
| **B2:** the README describes the removed bot and has no W6 row | **Fixed.** The W3 row now says the simple bot was replaced. I checked the four W6 rows against the evidence (see section 6); each is shown. | – |
| N1: the priority order for guards and escorts | **Fixed.** PRIO4 and PRIO5 are now caught by `ComputerShipsTest.aGuardAndAnEscortDodgeFireAndGoForRepairBeforeTheirTask` (`d59a30c`). The same faults for ships that flee survive (PRIO6, PRIO7; B3). | – |
| N2: an escort defending the ship it escorts | **Open.** BEH2 survives `:ai:test`. ADR `0065:112` still says "within `notice` of itself or of that ship". | No |
| N3: "lätta" enemies flying at medium | **Fixed.** WAVE5 is caught by `WavesGameTest.theEnemiesDifficultyChosenInTheSetupIsTheOneTheirPilotsFlyAt`. | – |
| N4: the path's arrow; the wave's line fading | **The line: fixed.** BANNER is caught. **The arrow: open.** EPATH2 survives `:client-core:test` and all 34 render tests. | No |
| N5: the wall margin caught only by a repair test | Not replanted. | – |
| N6: crash shares | **In my slow run:** duels 4.2, 2.5 and 1.7 %; Waves 0 of 636 ships that came in. The crowded soak I did not run. | – |
| N7: ADR `0066` behind | **Open.** `0066:110` still says "No probe image was added; none shows … a computer ship". Two such images now exist. | No |
| N8: older notes in the code | **Open.** `ComputerShipTest.java:816` still says "laid again once one was gone or set off". | No |
| N9: the slow ladders only in `check` | **Run again at `f09a0e5`:** `:ai:slowTest --rerun` passed in 1 min 50 s, and `fiender.md` equals ADR `0065`'s table cell for cell. | – |

`omfang.md:20` says that open findings "are listed as open in the gate report". No gate report exists yet, so the open ones above are listed nowhere yet (N2).

## 6. ADR addenda of 2026-12-03, `omfang.md` and the README

### ADR `0065`

| Claim | Checked | Result |
|---|---|---|
| H1 push: "Both fail with the old push. A planted fault that takes every place as having room is caught by both" (`0065:217`) | ROOM1 at `f09a0e5`; ROOM1 at `cf24d12` | **True at `cf24d12`, where the fix was made: both failed. False at `f09a0e5`:** only `ComputerShipTest` fails, because the lead-out of `7977413` now rescues the `RespawnTest` case (B2). |
| "one that forgets that a place may touch a wall is caught by the second" | ROOM2 | True. |
| "A planted fault that forgets a wall between … is caught by none" | ROOM4 | True. It survived, as disclosed. |
| H1 room: the test "fails without the rule" | EROOM1, EROOM2 | True. |
| N4 lead-out: fails with the old push-out; keeping the velocity into the wall is caught | MOVER1, MOVER2 | True. |
| B1 mines: each test "fails with the old rule" | MINEB1, MINEARM1 | True. |
| B3: the anchored mine's test fails with the old rule; a shared rule that finds no way is caught "by it and by three tests of the level's check" | MOON1, MOON2 | True: the same three tests. |
| N5: the three tests "each fail without its change" | WID1, NULL1, WNAME1 | True. |
| N1 turret and N3 path: each test "fails without the rule" | TURMINE1, PATHPT1 | True. |
| N3: "The editor shows the problem on the path" | Read `editor-core/…/Checks.java:34`, which maps `kind[id]` to an object | **Not tested.** No editor test has a path problem. Assumed from the generic mapping, not checked. |
| Level H1: the test fails "without the rule, and with the rule turned off in the Waves" | DRY1, DRY2 | True. |
| Level B1: the test "fails with the old exception" | PAD1 | True. The test passes on a dry fall (N1). |
| Level B2: the test fails without the change; at medium the drone came no nearer than 2,379 e | REACH1 | True: 2,378.87 e. |
| Level N7 and the measured table; "Medium scored more than easy in 7 of 8 seeds, hard more than medium in 8 of 8"; the duels 40, 36, 37, 39 | `:ai:slowTest --rerun` | True, cell for cell. |
| The minelayer's own mines, 23 of 67 deaths before and 2 of 76 now (`WavesProbe`) | – | **Not checked.** It is the telemetry analyst's program. |
| "a nameless ship class made in memory can still make the check throw" | – | A disclosed limit; not checked. |

**Uses of "decided".** "(decided)" and "(decided: refused)" (`0065:227, 230, 245, 246`) are the builder's decisions, as "decided here" is elsewhere in these ADRs. Questions 2–4 put three of them to the customer. Nowhere is the customer said to have decided, so this does not touch rule 1.

### ADR `0062`

"With the old lead none of its 44 shots hit; now every shot hits": **true** (TURDRAG1, "expected 44 but was 0").

### `omfang.md`

- **"the priority order at every level and for every task"** (`omfang.md:16`) claims more than is shown. Ships that flee are not covered: PRIO6 and PRIO7 survive (B3).
- **The rows "What was built" and "What is larger than the wave"** claim nothing beyond the tests. The escort row says only "escort", which is shown by the escort keeping by its ship.
- **The table stops at `4a98d5e`.** The twelve fix commits after `9299d37` are not in it. Nothing is claimed for them, so this is incomplete, not wrong (N4).

### README

The four W6 rows (`README.md:43-46`) claim only what the tests show:

- **row 1:** the objects; containers and mines setting each other off;
- **row 2:** the order, the three levels, the harder beating the easier in more than half of the matches (`stege.md`: 38, 36 and 40 of 40), and no fire at a protected ship;
- **row 3:** the five behaviours, the four types and the mode;
- **row 4:** the editor's tools. The open FX_R11.22 part is events, which the row does not claim.

## Findings

### Hinder

None.

### B1. Two tags name a requirement their test does not show. **Brist**

**What.**

- **`sim/src/test/java/net/force2dev/fysix2/sim/ComputerShipTest.java:235`:** `@Krav({"FX_R12.07", "FX_R07.09"})` on `aPathsPointOutsideThePlayingFieldIsAProblem`. FX_R07.09 is about start points: inside a wall or body, or in too strong a pull, checked when the level loads. The test is about a path's waypoint outside the field, which is no start point.
- **`ComputerShipTest.java:531`:** `@Krav({"FX_R12.06", "FX_R19.05"})` on `aComputerShipsPlaceNeedsRoomForAShipItPushesAsideWhenItComesIn`. FX_R12.06 says the enemy types drone, fighter, bomber, minelayer and cannon turret shall exist. The test checks the room round any computer ship's place, with a test-made "enemy-drone" and "enemy-big". It would pass with no enemy type in the game.

**Why it matters.**

- CLAUDE.md rule 1: "Märk bara ett test med krav som det visar en del av."
- The matrix lists both tests as evidence: FX_R07.09 at `matris.md:72`, FX_R12.06 at `matris.md:292`. So the matrix shows more evidence for these two requirements than there is.
- Both requirements are still shown whole by their other tests, so no status changes.
- `31938e3` removed FX_R07.09 from a test for exactly this reason (`bilder-runda-2.md` N16). The tag on the path test came in at the same time (`e4588b3`).

**Fix.** Remove FX_R07.09 from the first test and FX_R12.06 from the second, then run `./gradlew kravGenerate`. A tag that fits the path test is FX_R12.07, which it already has.

### B2. ADR `0065` says the new `RespawnTest` fails with the old push; at `f09a0e5` it does not. **Brist**

**What.**

- **The claim.** `docs/adr/0065-computer-ships-their-behaviours-and-the-mode-waves.md:217`: "Both fail with the old push. A planted fault that takes every place as having room is caught by both."
- **At `f09a0e5`.** ROOM1 makes `Respawns.aside` (`Respawns.java:224`) take the straight place always, which is the old push. With it:
  - `RespawnTest.aShipPushedOffAStartPointBesideAWallGoesWhereThereIsRoomNotIntoTheWall` **passes**;
  - only `ComputerShipTest.whatLies…` fails.
- **Why.** The ship pushed 3 e into the wall is led out in the same step by `Mover.leaveWall`, added in `7977413` after the push fix (`cf24d12`).
- **When it fails.** Only with both reverted (ROOM1 and MOVER1): "the second ship touches the wall at x 1006.0".
- **At `cf24d12`** the claim was true: ROOM1 failed both tests.
- **The test misses another fault too.** It does not catch PUSH0 (nothing pushed aside at all); the older test does.

**Why it matters.**

- The ADR and the test's name say that this test guards the push into room. It guards only the outcome. That is FX_R04.19, so the tag is right, but the push itself is not.
- A later change that broke the push beside a start point would be caught only by the Waves test, whose geometry is different.

**Fix.** Either correct the sentence (the `RespawnTest` is caught only with both faults; the Waves test catches the push), or make the test show the push. For example, assert that right after the respawn the second ship is off the line through the two start points (y ≠ 2000), which the old push never gives.

### B3. `omfang.md` says the order is shown "for every task"; it is not shown for ships that flee. **Brist**

**What.**

- **The claim.** `docs/waves/W6/omfang.md:16`: "Tests the gate's reviews asked for: the priority order at every level and for every task".
- **The faults.** PRIO6 (no refuelling or repair for a ship that flees, `DuelBot.java:300`) and PRIO7 (no dodging for it, `DuelBot.java:295`) each survive all 54 `ai` tests.
- **What is covered.** Path (`a346f8d`), guard and escort (`d59a30c`), and hunting (`BotPriorityTest`). Flee is the fifth behaviour in `DuelBot.task`.

**Why it matters.** Rule 1: no document may say more is shown than is. FX_R12.02 itself stays shown, since every rung is shown against the next.

**Fix.** Write "for paths, guards, escorts and hunting", or add flee to `aGuardAndAnEscortDodgeFireAndGoForRepairBeforeTheirTask`.

### N1. The new FX_R12.02 test passes on a dry fall onto the pad. **Notering**

**What.** At the test's ×10 burn rate, the bot runs dry 46–184 e above the pad at every difficulty, then falls onto it and is filled (section 2). So the test shows that the bounce of D1 is gone. It does not show that the bot reaches a planet pad under power.

**My probe at ×2:** easy and medium landed with 6.1 and 11.5 fuel left. Every bot left the pad after filling.

**Suggestion.** Run the same test at ×2 and assert that the fuel never reaches 0 before the bot is filled.

### N2. Five of round 1's notes are still open, and none is listed as open. **Notering**

The five are:

- **N2:** BEH2 survives, and `0065:112` still claims the defence of the escorted ship;
- **N4, half:** EPATH2 survives the quick tests and all render tests;
- **N7:** `0066:110` is stale;
- **N8:** `ComputerShipTest.java:816`;
- `0062:45`'s promise, though `omfang.md` now discloses that it was not kept.

`omfang.md:20` refers them to a gate report that does not exist yet. They need to be in it.

### N3. The check that a computer ship can lift off from its place has no test. **Notering**

**What.** ENEMYPULL (`LevelRules.java:294`, `pull > engine` made `pull > engine * 1000`) survives all 302 `sim` tests.

**What claims it.** The Javadoc of `Simulations.check(MatchSetup)` and ADR `0065` say that a computer ship's place must "let its engine lift off, as a start point's (FX_R12.06)". `aMatchIsRefusedWhenAComputerShipCannotFlyThere` tests the wall, the class and the weapons, but not the pull.

This is outside this round's diff. It is a documented rule with no test. FX_R12.06's text does not need it.

### N4. `omfang.md` does not list the gate's fixes. **Notering**

The table "What was built" ends at `4a98d5e`. The twelve fix commits from `cf24d12` to `6b61634` are recorded only in the ADR addenda. Among them are the stranded player in the Waves, which is new behaviour of the mode, and the turret's lead under drag.

### N5. Most Waves matches on Vågbrytaren have not ended at 300 s, and no test shows that one ends. **Notering**

**What.** In my slow run, 17 of the 24 matches were still on at 300 s: easy 6, medium 8, hard 3. The players won 2 and lost 5.

**What is reported.** ADR `0065` says this openly and leaves the question to the telemetry review. FX_R09.01.04's text does not require a match to end. The level review's H1 had four causes; the stranded player is fixed (DRY1, DRY2). Whether the ring ships still hold a match open is for `banor` round 2 and the playtest.

### N6. An older tag of the same kind as B1. **Notering**

`ComputerShipTest.java:123`, `aMatchIsRefusedWhenAComputerShipCannotFlyThere`, is tagged FX_R12.06. Its claim to that requirement is thin in the same way as B1's second test. It shows that a computer ship's class must be among the match's classes, which is at least about the types being present in a match. Round 1 accepted it without comment. I note it for consistency and ask for no change.

## What I did not check

- **The rest of `./gradlew check`:** `labb`, `soak` and `perf` I did not run. Of the render tests I ran only `GameRenderTest`, and once all 34 (in the EPATH2 run).
- **`9908d19`:** its `game-waves.png` and its FX_R09.01.04 render test.
- **The telemetry analyst's `WavesProbe` numbers in ADR `0065`.**
- **Anything only a person can judge:** whether the bots are fair, whether the Waves grow harder for a player, how the enemies read in play, the sound. That is the wave's human check (`docs/genomforandeplan.md`, W6).

## Appendix: the planted faults

"Task" is the module test task run; each run built the module from the planted source.

| ID | Against | File and line | Fault | Task | Result | Caught by |
|---|---|---|---|---|---|---|
| PAD1 | FX_R12.02 | `ai/…/DuelBot.java:578` | the exemption for a pad on a body never applies | `:ai:test` | caught | `BotFlightTest.aBotLowOnFuelLandsOnAPad…` only |
| SERV0 | FX_R12.02 | `DuelBot.java:773` | never low on fuel | `:ai:test` | caught | the same; `BotPriorityTest.aBotLowOnFuelLandsOnAFuelPad…` |
| REACH1 | FX_R12.06 | `DuelBot.java:896` | gun's reach ×1000 | `:ai:test` | caught | `ComputerShipsTest.aDroneFarAbove…` |
| PRIO4 | round 1 N1 | `DuelBot.java:300` | no service for guards and escorts | `:ai:test` | caught | `ComputerShipsTest.aGuardAndAnEscortDodge…` |
| PRIO5 | round 1 N1 | `DuelBot.java:295` | no dodge for guards and escorts | `:ai:test` | caught | the same |
| PRIO6 | omfang claim | `DuelBot.java:300` | no service for a ship that flees | `:ai:test` | **survived** | – |
| PRIO7 | omfang claim | `DuelBot.java:295` | no dodge for a ship that flees | `:ai:test` | **survived** | – |
| BEH2 | round 1 N2 | `DuelBot.java:371` | an escort ignores its ship's attacker | `:ai:test` | **survived** | – |
| RENDER1 | FX_R12.06, FX_R14.19 | `client-core/…/GameScene.java:170` | a computer ship's class outline never found | `:client-gdx:renderTest` (GameRenderTest) | caught | `GameRenderTest.eachEnemyClass…`, 338 px |
| RENDER2 | FX_R14.19 | `GameScene.java:164` | computer ships in LIGHT | the same | caught | the same, 1,984 px |
| WAVE5 | round 1 N3 | `DuelSetup.java:68` | "lätta" flies medium | `:client-core:test` | caught | `WavesGameTest.theEnemiesDifficultyChosen…` |
| BANNER | round 1 N4 | `GameView.java:221` | the wave's line never fades | `:client-core:test` | caught | `WavesGameTest.onTheWaveLevelThePlayersStart…` |
| EPATH2 | round 1 N4 | `EditorCanvas.java:459-462` | the path's arrow reversed | `:client-core:test`, `:client-gdx:renderTest` (all) | **survived** | – |
| WID1 | FX_R19.05 | `format/…/DataChecks.java:94` | no id check | `:format:test` | caught | `FormatsTest.aWeaponWithoutAName…` |
| NULL1 | FX_R19.05 | `JsonCodec.java:90` | the null walker given `Object.class` | `:format:test` | caught | `FormatsTest.aListOrAnEntry…` |
| PATHPT1 | FX_R12.07 | `sim/…/LevelRules.java:175` | `x < 0` made `x < -1e300` | `:sim:test` | caught | `ComputerShipTest.aPathsPointOutside…` |
| SPWALL | FX_R07.09 | `LevelRules.java:637` | no wall check in `placement` | `:sim:test` | caught | 7 tests, among them `LevelRulesTest.aStartPointInsideOrTouchingAWall…`, `MatchTest.aMatchIsChecked…` |
| SPBODY | FX_R07.09 | `LevelRules.java:644` | no body check | `:sim:test` | caught | `LevelRulesTest.aStartPointInsideABody…` |
| SPPULL | FX_R07.09 | `LevelRules.java:605` | pull ×1000 at a start point | `:sim:test` | caught | `aStartPointWhereGravityBeats…`, `EquipmentTest…`, `MatchTest…`, `aRaceGateNeeds…` |
| SPLOAD | FX_R07.09 | `Simulations.java:144` | creating a level never refuses | `:sim:test` | caught | 10 tests, 5 of them tagged FX_R07.09 |
| ENEMYPULL | FX_R12.06 (Javadoc) | `LevelRules.java:294` | pull ×1000 at a computer ship's place | `:sim:test` | **survived** | – |
| DRY1 | FX_R09.01.04 | `World.java:365` | the Waves' dry rule not called | `:sim:test` | caught | `ComputerShipTest.aPlayerLandedWithAnEmptyTank…` |
| DRY2 | FX_R09.01.04 | `EnemyWaves.java:115` | the rule off for players | `:sim:test` | caught | the same |
| DRY3 | ADR claim | `EnemyWaves.java:115` | the rule on for the computer's ships | `:sim:test`, `:ai:test` | crashed (`ArrayIndexOutOfBoundsException`, 23 tests) | the structure forbids it |
| ROOM1 | FX_R04.19, FX_R09.01.04 | `Respawns.java:224` | the straight place always taken (the old push) | `:sim:test` | caught | `ComputerShipTest.whatLies…` only |
| ROOM2 | FX_R04.19 | `Respawns.java:239` | touching a wall counts as room | `:sim:test` | caught | `ComputerShipTest.whatLies…` only |
| ROOM3 | FX_R04.19 | `Respawns.java:216` | only one direction tried | `:sim:test` | caught | `ComputerShipTest.whatLies…` only |
| ROOM4 | ADR claim | `Respawns.java:240` | a wall between the place and the spot ignored | `:sim:test` | **survived** (as disclosed) | – |
| ROOM1+MOVER1 | FX_R04.19 | both files | the old push and no lead-out | `:sim:test` | caught | `MoverTest`, `ComputerShipTest.whatLies…`, `RespawnTest.aShipPushedOff…` |
| ROOM1 at `cf24d12` | ADR claim | `Respawns.java` | the old push, before `7977413` | `:sim:test` (two classes) | caught | both tests |
| PUSH0 | FX_R07.14 | `Respawns.java:87` | nothing pushed aside on a taken start point | `:sim:test` | caught | only the older `RespawnTest.aTakenStartPointGivesWay…` |
| SPAWN1 | FX_R07.14 | `Respawns.java:86` | with none free, the next start point used | `:sim:test` | caught | `RespawnTest.aShipPushedOff…` and the older test |
| MOVER1 | FX_R04.19 | `Mover.java:319` | no lead-out of a wall | `:sim:test` | caught | `MoverTest` only |
| MOVER2 | FX_R04.19 | `Mover.java:475` | the velocity into the wall kept | `:sim:test` | caught | `MoverTest` |
| EROOM1 | FX_R12.06, FX_R19.05 | `LevelRules.java:275` | no room check round a computer ship | `:sim:test` | caught | `ComputerShipTest.aComputerShipsPlaceNeedsRoom…` |
| EROOM2 | the same | `LevelRules.java:284` | room for its own class only | `:sim:test` | caught | the same |
| MINEB1 | FX_R06.04.06 | `Combat.java:189-190` | anchored mine behind the nose | `:sim:test` | caught | `ComputerShipTest.aShipMovingBackward…` |
| MOON1 | FX_R06.04.06, FX_R04.18 | `Combat.java:224` | the moon rule for free mines, not anchored | `:sim:test` | caught | `ComputerShipTest.anAnchoredMineIsNotLaid…` |
| MOON2 | the same | `Bodies.java:133` | `inPathOf` never true | `:sim:test` | caught | that test, `ExplosiveTest…`, `LevelRulesTest.aStartPointInTheWayOfAMovingBody…`, `TurretTest…` |
| MINEARM1 | FX_R06.04.06 | `LooseCollisions.java:269` | an unarmed mine harmed by a ram | `:sim:test` | caught | `ComputerShipTest.aMineNotYetArmed…` |
| TURDRAG1 | FX_R06.10 | `Turrets.java:183` | lead without drag | `:sim:test` | caught | `TurretTest.itLeadsForTheLevelsDrag…`, 0 of 44 hit |
| TURMINE1 | FX_R07.03.07, FX_R07.04 | `LevelRules.java:95` | a mine-laying weapon accepted on a turret | `:sim:test` | caught | `TurretTest.aTurretGivenAWeaponThatLaysMines…` |
| WNAME1 | FX_R19.05 | `LevelRules.java:57` | no check of a weapon's id in the match | `:sim:test` | caught | `LevelRulesTest.aMatchWithAWeaponWithoutAName…` (NPE in `Ships.shotMass`) |

**Unmutated runs at `f09a0e5`.**

- `./gradlew quick`: BUILD SUCCESSFUL; kravCheck "409 requirements, 145 done, 221 cited by tests".
- `:client-gdx:renderTest --tests '*GameRenderTest*'`: 9 tests, 0 failed.
- `:ai:slowTest --rerun`: BUILD SUCCESSFUL in 1 min 50 s.

**Probes, never committed.** In my clone only, I ran a throwaway test of the bot on Vågbrytaren's pad at three burn rates (section 2). I deleted it after each run.
