# W6 gate, round 3: requirement audit

**Auditor:** kravrevisor, 2026-12-03.

**Commit reviewed:** `825bc92`, the merge of the gate's fixes. Round 2 is `docs/waves/W6/krav-runda-2.md`, at `f09a0e5`.

**Scope, as the caller set it:**

1. Every `@Krav` added, changed or removed in `git diff f09a0e5 825bc92 -- '*.java'`:
   - 10 added test–requirement pairs;
   - 2 tags removed in `75f8ec1`;
   - 4 tagged tests whose assertions changed with no change to their tags.
2. Round 2's B1–B3, N3 and N5: are they fixed?
3. Round 2's N1, N2, N4 and N6, and round 1's open items: are they still open? (They go to the gate report.)
4. Do FX_R19.05 and FX_R19.10, both `klar`, still stand whole now that the readers and the stores changed?

**How I worked.**

- I made my own `git clone --shared` of the `w6` worktree, checked out `825bc92`, and ran Gradle there only.
- Every fault was planted in that clone with a script that does three things:
  1. replaces one exact piece of text, and stops if it is not found exactly once;
  2. clears the module's test results and runs the module's whole test task (or `--tests` where the table says so);
  3. lists every failed test with its message, then restores the file with `git checkout`.
- "Caught" means a test failed and I read why. "Survived" means the task ran its tests and none failed.
- There were 35 runs with a planted fault, and one throwaway probe test. All are listed in the appendix.
- `git status` in the clone was empty at the end.
- In the `w6` worktree and the main checkout I changed nothing. This file is the only file I wrote there, and it is untracked.

**Runs with nothing planted, at `825bc92`:**

- `./gradlew quick`: passed; kravCheck "409 requirements, 145 done, 221 cited by tests".
- `./gradlew kravGenerate`: the matrix did not change.
- `:ai:slowTest --tests '*EnemyLadderTest*' --rerun`: 4 tests, all passed, in 45 s.
- `:client-gdx:renderTest --tests '*GameRenderTest*' --rerun`: 10 tests, all passed.

`krav.yaml` did not change between `f09a0e5` and `825bc92`.

**The worktree has moved on.** `w6` is now at `183e4f0` ("the check names a missing tuning value; one list of walls"). I did not review that commit.

## Verdict

- **No Hinder and no Brist.**
- **Every one of the 10 added pairs is shown.** For each pair, a fault I planted in the code it guards was caught by that test. Two of them are thin: FX_R04.19 on the two wall-round-the-field tests (section 1).
- **Both removed tags were rightly removed** (round 2's B1). The matrix no longer lists either test as evidence.
- **Round 2's B1, B2, B3, N3 and N5 are fixed:**
  - B2: the respawn test now catches the old push on its own (ROOM1);
  - N3: the computer ship's lift-off rule is now caught (ENEMYPULL);
  - N5: a Waves match that cannot end now fails a test (WEND2, WEND3).
- **FX_R19.05 and FX_R19.10 still stand whole.**
  - The old tests still pass.
  - The new tests add the null cases, the unreadable cases and the cases of bytes that are no text.
  - For each of the three stores, a "set aside" that does not move the file is still caught (SA_SET, SA_PROF, SA_REC).
- **Four new Noteringar:**
  - **N1:** the Waves render test cannot see the edge arrow its name claims, and no test sees computer ships being left out of the arrows.
  - **N2:** ADR `0065` still describes the ladder as it was before `58f88d1`.
  - **N3:** a planted-fault count in ADR `0065` was overtaken by a later commit. The new null test of a player's file catches only the two fixes failing together.
  - **N4:** for FX_R04.19 later: at runtime, a ship whose centre lies deeper in a wall than its radius stays there.
- **Open points:** nine earlier points are still open (section 3). There is no W6 gate report yet that lists them.
- **For the gate:** nothing in this audit stops it. It still waits on the customer's signed human check, which no test replaces.

## 1. The tags added, removed or changed since `f09a0e5`

What the verdicts mean:

- **shown:** the test shows a part of the requirement, and a fault planted in that part was caught by the test.
- **partly shown:** the test shows less of the requirement than its name or the documents say.
- **not shown:** the test shows no part of the requirement's text.

### Added

| Test | Requirement | Verdict | Faults planted and result |
|---|---|---|---|
| `NullsTest.everyFieldOfEveryShippedAndSampleFileGivenAsNullIsRefusedNamingItUnlessNullByDesign` (`NullsTest.java:68`) | FX_R19.05 | **shown** | NUL_TEXT (a text or record given as null let through): **caught**, 220 of 3,522 cases fail. NUL_MAPENTRY (a null entry of a map let through): **caught**, 387. NUL_V1EFFECTS (v1 settings `effects: null` read as 0): **caught**, 1. NUL_EXTRA2 (`SettingsDef.language` made nullable): **caught**; the settings check throws an NPE. NUL_EXTRA (`LevelDef.name` made nullable): **survived**. That is not a gap: `LevelChecks.java:104` refuses the null name and names it. With that line removed as well, the test **caught** it, 20 failures (N3). |
| `FormatsTest.aFileWhoseBytesAreNoTextIsRefusedNamingTheFileInEveryReader` (`FormatsTest.java:528`) | FX_R19.05 | **shown** | CHARCONV (the `CharConversionException` catch removed, `JsonCodec.java:119`): **caught**, "expected FormatException but was UncheckedIOException". The test covers all 11 public readers of `Formats`. A file whose bytes are no text has no field, so naming the file is the whole of what can be named. |
| `GameSessionTest.aPlayersFileWithANullWhereItsFormatTakesNoneIsSetAsideAndTheGameStarts` (`:1188`) | FX_R19.10 | **shown** (guarded twice; N3) | CL_SET or CL_PROF alone (the store catches only `FormatException` again): this test **survived**. The reader's refusal still turns the null into a `FormatException`. CL_NULTEXT alone (the reader lets the null through): this test **survived**. The store's wider catch takes the NPE. With all three faults together: **caught**, "NullPointerException … `SettingsDef.language()` is null". The outcome FX_R19.10 asks for (set aside, defaults, a message) is shown for the review's case. |
| `GameSessionTest.aPlayersFileThatCannotBeReadAtAllIsSetAsideAndTheGameStartsWithTheDefaults` (`:1223`) | FX_R19.10 | **shown** | CL_SET, CL_PROF, CL_REC (each store catches only `FormatException` again, `SettingsStore.java:45`, `ProfileStore.java:40`, `BestTimes.java:38`): each **caught**, with an `UncheckedIOException` "the disk failed: …" for that file. The real `HomeDirectory.read` (`desktop/…/HomeDirectory.java:35-46`) never throws: it logs and returns no bytes. So this case comes from `MemoryHome` in the tests; in the game the wider catch is a guard for the unforeseen. |
| `EditorWindowTest.anOwnLevelWithANullEdgeOrThatCannotBeReadIsNamedWhenOpenedAndTheEditorGoesOn` (`:496`) | FX_R19.05 | **shown** | CL_ED (the editor's `RuntimeException` catch narrowed, `EditorModel.java:1043`): **caught**. CL_NULTEXT: **caught**, because the status then says "edge: must be one of [wall, wrap, soft]", not "edge: must not be null". File and field are named, and the editor does not crash. |
| `LevelRulesTest.aStartPointInTheWallRoundTheFieldOrInAPadIsAnError` (`:59`) | FX_R07.09 | **shown** | FRAME_LEVEL (the level's check uses the level's own walls again, `LevelRules.java:348`): **caught**. NOSLABS (no pad slabs, `LevelRules.java:690`): **caught**. A start point in the wall round the field or in a pad's slab is "inside a wall". |
| same | FX_R04.19 | **shown (thin)** | The same two faults. The test is about loading a level, not about a step. My probe shows the link to "never inside a wall after a step". With FRAME_LEVEL planted, a start point with its centre 10 e down in a pad's slab passes the check, and the ship stays inside the wall for 240 of 240 steps. 3 e deep, it is led out in the first step (N4). So this check is what keeps a deep start point out of a wall, and the test catches every fault I planted in it. The test's own cases are shallow, but they run through the same code. |
| `ComputerShipTest.aComputerShipsPlaceInTheWallRoundTheFieldOrInAPadIsAProblem` (`:604`) | FX_R04.19 | **shown (thin)** | FRAME_MATCH (the match's check uses the level's own walls again, `LevelRules.java:245`): **caught**. NOSLABS: **caught**. Unlike the start-point test, this one includes the case the flight lab measured staying in the slab, a bomber 10 e down. |
| `EnemyLadderTest.everyMatchOfTheWavesEndsWonOrLostWellBeforeTheLimit` (`:368`, slow) | FX_R09.01.04 | **shown** (see N2 on its name) | WEND3 (a wave is never counted beaten, `EnemyWaves.java:81`): **caught**, "easy enemies: still on at 3600 s with the seeds [0 … 7]". WEND2 (the players are never declared lost, `EnemyWaves.java:134`): **caught**, "medium enemies: still on at 3600 s with the seeds [0, 5]". This confirms the builder's claim in `58f88d1`. WEND1 (the win on the last wave removed): every ladder test **crashed** with `ArrayIndexOutOfBoundsException`. A test failed, but because of the crash, not because of the assertion. |
| `GameRenderTest.theWavesShowTheWaveItsEnemiesLeftAndWhereTheyAreOnTheRadarAndAtTheEdge` (`:133`) | FX_R09.01.04 | **shown**, though its name claims more (N1) | RW1 (the count of enemies left shown as 0, `GameView.java:734`): **caught**, 104 px. RW3 (computer ships left off the radar, `Radar.java:230`): **caught**, 48 px against an allowance of 46. RW2 (no edge arrow in the Waves, `Radar.java:80`): **survived**; 40 px differ (measured). RW4 (computer ships never chosen as the nearest enemy, `Radar.java:277`): **survived**. RW2 and RW4 also survived all 282 `client-core` tests. The reference's sum is `b86ce6d4…f3`, the one `bilder-runda-3.md` approved. |

### Removed in `75f8ec1` (round 2's B1)

| Test | Tag removed | Verdict |
|---|---|---|
| `ComputerShipTest.aPathsPointOutsideThePlayingFieldIsAProblem` (`:237`) | FX_R07.09 | **Right.** A path's point is no start point. It keeps FX_R12.07. The FX_R07.09 row of the matrix no longer lists it, and FX_R07.09 is shown whole without it (round 2, section 3). |
| `ComputerShipTest.aComputerShipsPlaceNeedsRoomForAShipItPushesAsideWhenItComesIn` (`:562`) | FX_R12.06 | **Right.** It keeps FX_R19.05, as round 2 judged ("shown, thin"). The FX_R12.06 row no longer lists it. |

### Changed assertions, tags unchanged

| Test | Requirement(s) | What changed | Result |
|---|---|---|---|
| `RespawnTest.aShipPushedOffAStartPointBesideAWallGoesWhereThereIsRoomNotIntoTheWall` (`:348-350`) | FX_R07.14, FX_R04.19 | It now asserts that the ship that came back stays on its start point, clear of the pushed one. | ROOM1 (the old straight push alone): **caught**, "on its start point: expected 990 but was 982". PUSH0 (nothing pushed aside): now also **caught** by this test. Round 2's "partly shown" for FX_R04.19 is now **shown**. |
| `FormatsTest.eachFieldOfAComputerShipAPathAndAWaveIsCheckedAndAWrongOneIsNamed` | FX_R19.05 | The expected text is now "enemies[0].behaviour: must not be null", where it was "enemies[vakt]…". | The field is still named, now by its index rather than its id. NUL_TEXT is caught here too. |
| `TextsFormatTest.aFileThatCannotBeTrustedIsRefusedNamingTheFileAndTheKey` | FX_R16.09 | "the text is missing" became "must not be null". | File and key are still named. NUL_MAPENTRY is caught here. |
| `EnemyLadderTest.harderEnemiesTakeMoreFromThePlayersOfTheWavesThanEasierOnesAtEachStep` | FX_R12.04, FX_R12.06, FX_R09.01.04 | The Waves are now played to 3,600 s, not 300 s (`WAVES_LIMIT`, `:64`). | It passes. Medium beat easy in 6 of 8 seeds, and hard beat medium in 7 of 8 (my run; the commit message says the same). |

## 2. Round 2's Brister and N3, N5

| Round 2 | Now | Evidence |
|---|---|---|
| **B1:** two tags their tests do not show | **Fixed** | `75f8ec1` removed both; `kravGenerate` gives the matrix unchanged. |
| **B2:** the respawn test did not catch the old push alone | **Fixed** | ROOM1 alone is caught by `RespawnTest` and by `ComputerShipTest.whatLies…`. So ADR `0065:217` ("Both fail with the old push") is true again. |
| **B3:** `omfang.md` claimed the order "for every task" | **Fixed** | `omfang.md:16` now says "for a ship on a path, a guard and an escort (not yet for a ship that flees)". The `ai` code and its tests are unchanged since `f09a0e5` (an empty `git diff --stat` for `ai/src/main`), so flee is still untested, as that row now says. |
| **N3:** the computer ship's lift-off rule had no test | **Fixed** | ENEMYPULL (`LevelRules.java:307`, pull ×1000) is **caught** by the new `ComputerShipTest.aComputerShipPlacedWhereGravityBeatsItsEngineIsAProblem` (`:532`), and by no other test. The test is untagged, which fits: FX_R12.06's text does not need the rule. |
| **N5:** most Waves matches had not ended at 300 s | **Fixed** | All 24 end before 3,600 s: easy 8 won and 0 lost, medium 6 and 2, hard 0 and 8, none undecided (`ai/build/bots/fiender.md` from my run). WEND2 and WEND3 are caught. |

## 3. Open points for the gate report

These are still open at `825bc92`. `omfang.md:20` says that open findings "are listed as open in the gate report". No W6 gate report exists yet, so for now these are listed nowhere but in the reviews.

| # | From | Open point | Checked this round |
|---|---|---|---|
| 1 | Round 1 N2 | An escort does not defend the ship it escorts. ADR `0065:112` still says it "attacks a ship of another team within `notice` of itself or of that ship". | BEH2 (`DuelBot.java:371`, `nearEscorted < values.notice()` made `< -1`) **survived** all 54 `ai` tests. |
| 2 | Round 1 N4 (half) | Nothing tests the direction of the arrow on a path in the editor. | EPATH2 (`EditorCanvas.java:461-464`, arrow reversed) **survived** all 282 `client-core` tests and all 36 render tests. |
| 3 | Round 1 N7 | ADR `0066:110` still says "No probe image was added; none shows a path or a computer ship". `game-enemies.png` and `game-waves.png` now show computer ships. | Read. |
| 4 | Round 1 N8 | A stale assertion message: "laid again once one was gone or set off", now at `ComputerShipTest.java:926`. | Read. |
| 5 | Round 1 (`0062`) | `0062:45` says "Higher difficulties come with the bots' difficulties of W6." That was not built; `omfang.md:26` says so. | Read. |
| 6 | Round 2 N1 | `BotFlightTest.aBotLowOnFuelLandsOnAPadThatStandsOnAPlanetAndFillsUp` passes on a dry fall onto the pad. | The test is unchanged since `f09a0e5` (empty diff). |
| 7 | Round 2 N4 | `omfang.md`'s table "What was built" still stops at `4a98d5e`. The gate's fixes (`cf24d12`…`6b61634`, `75f8ec1`, `58f88d1`, `2eee2f9`…`9dea5f3`) are recorded only in the ADR addenda and commit messages. | Read. |
| 8 | Round 2 N6 | `ComputerShipTest.java:124`, `aMatchIsRefusedWhenAComputerShipCannotFlyThere`, carries a thin FX_R12.06 tag. I asked for no change. | Read. |
| 9 | Round 2 B3 (disclosed) | The priority order of a ship that flees is untested. `omfang.md:16` now says so. | Not replanted; code and tests unchanged. |

Add this round's N1–N4 below.

## 4. FX_R19.05 and FX_R19.10 after the changes to the readers and stores

**FX_R19.05**, "Felaktiga datafiler ska ge ett felmeddelande som anger fil och fält, inte en krasch": **stands whole.**

- Every earlier FX_R19.05 test passes at `825bc92`.
- Before this round, a null in a text or a record could escape as an NPE: a crash, not a named field (architecture review round 2, D3). Now it is refused, naming the field, in every shipped file and sample, and the null walk guards that (NUL_TEXT, NUL_MAPENTRY, NUL_V1EFFECTS, NUL_EXTRA2).
- Bytes that are no text are refused in all 11 readers, naming the file (CHARCONV).
- The editor names the file and the field of an own level with a null (CL_NULTEXT, CL_ED).

**FX_R19.10**, "En trasig inställnings-, profil- eller sparfil ska sparas undan och ersättas med förval, med ett besked till spelaren": **stands whole.**

- The stores now catch any `RuntimeException` instead of only `FormatException`. The earlier tests still pass.
- I checked that "sparas undan" is still shown after the change. In each store, a `setAside` that only claims to move the file is caught by the earlier tests:
  - SA_SET by `GameSessionTest.aBrokenSettingsFile…`;
  - SA_PROF by `ProfilesTest.aBrokenProfilesFile…`;
  - SA_REC by `GameSessionTest.aBrokenRecordsFile…` and `BestTimesTest…`.
- The new tests add a file with a null (settings and profiles) and a file whose reading throws (all three).
- **Assumed, not proved: the game never writes a null that it now refuses.** By reading, `ProfileStore.add` always gives a colour (`ProfileStore.java:85-93`), and best times are made from the ids of loaded data. I did not search every path that writes.

## Findings

### Hinder

None.

### Brister

None.

### N1. The Waves render test cannot see the edge arrow its name claims, and no test sees computer ships being left out of the arrows. **Notering**

**What.**

- `GameRenderTest.theWavesShowTheWaveItsEnemiesLeftAndWhereTheyAreOnTheRadarAndAtTheEdge` (`GameRenderTest.java:133`) allows 0.00005 of the pixels to differ (`:20`): 46 of 921,600.
- The ember arrow at the left edge is 40 pixels. I measured it: x 10–26, rows 423–431, which matches `bilder-runda-3.md:102`.
- RW2 removed the arrow in the Waves, and the test **passed**.
- RW4 makes `Radar.nearestEnemy` skip every computer ship (`Radar.java:277`), so no computer ship is ever pointed out in any mode. It **survived** the 10 game render tests and all 282 `client-core` tests.

**Why it matters.**

- The test's name says it shows the enemies "at the edge". It does not.
- FX_R08.14 (`klar`, W4) says that the arrows point to the nearest enemy. In the Waves every enemy is a computer ship.
- `GameViewTest.anArrowAtTheEdgePointsTowardTheNearestEnemyOutsideThePicture` guards the duel case. Nothing guards the computer's ships.
- The arrow works today: `bildgranskare` saw it point at `drönare-2`. But a regression would go unseen.
- This extends `bilder-runda-3.md` N17, which found the same allowance blind to a radar mark that moves.

**Suggestion.** Either:

- add a `GameViewTest` case in which the arrow points at the nearest computer ship in the Waves; or
- take "AndAtTheEdge" out of the test's name.

### N2. ADR `0065` still describes the ladder as it was before `58f88d1`. **Notering**

**What the ADR still says.**

- `0065:262`: the ladder "stops at 300 s itself", and "an undecided match is reported, not failed".
- `0065:265-274`:
  - the 300 s table;
  - "Medium scored more than easy in 7 of 8 seeds, hard more than medium in 8 of 8";
  - "Most Waves matches are still on at 300 s … not measured here".

**What the code does at `825bc92`.**

- `WAVES_LIMIT` is 3,600 s (`EnemyLadderTest.java:64`).
- An undecided match fails a test (`:368`).
- My run:
  - all 24 matches end: 8/0, 6/2 and 0/8 won and lost;
  - medium beat easy in 6 of 8 seeds, and hard beat medium in 7 of 8.
- `58f88d1` changed only the test and the matrix.

**The test's name.** It says "WellBeforeTheLimit", but it asserts only "before 3,600 s". A match that ends at 3,599 s passes. The `WAVES_LIMIT` Javadoc cites 442 s from `banor-runda-2.md:29`; nothing asserts it.

**Why it matters.**

- The decision record says the opposite of what the test now does. A reader would conclude that the end of a match is untested.
- It claims less than is shown, so rule 1 is not touched.

**Suggestion.**

- Add a short addendum to `0065` with the new limit, the new test and the new numbers.
- Either drop "Well" from the name, or assert a bound, for example that every match ends within a fifth of the limit.

### N3. A planted-fault count in ADR `0065` was overtaken by a later commit; the null test of a player's file catches only the two fixes failing together. **Notering**

**The count.**

- `0065:294` says that NullsTest catches "a level's `name` added to the four (20)".
- That was true at `2eee2f9`. Since `6b05ade`, `LevelChecks.java:104` refuses a null name itself and names it. So at `825bc92` that fault **survives** NullsTest with 0 failures (NUL_EXTRA).
- With line 104 removed as well, NullsTest fails 20 times, as stated (NUL_EXTRA+NONAME).
- The behaviour is right either way: the file is refused, naming `name`.

**The null test of a player's file.**

- `GameSessionTest.aPlayersFileWithANullWhereItsFormatTakesNoneIsSetAsideAndTheGameStarts` fails only when both fixes are reverted: the reader's refusal and the store's wider catch.
- Each fix is caught alone by another test: the reader by NullsTest, the store by `aPlayersFileThatCannotBeReadAtAll…`.
- The ADR's sentence "Planted faults, each caught: each of the three stores and the editor's `open` catching only a format error" is true, through that other test.

**Why it matters.** Little. These are records of how strong a test is. They are worth getting right, because round 2's B2 was a claim of exactly this kind that a later commit had made false.

**Suggestion.** Write "(at `2eee2f9`; since `6b05ade` the level's check names it too)".

### N4. For FX_R04.19 later: at runtime, a ship whose centre lies deeper in a wall than its radius stays there. **Notering**

**What my probe did.** It was a throwaway test in my clone, with FRAME_LEVEL planted so that the check let the level through. It started a Fighter (radius 6) at (2000, 990), with its centre 10 e down in a pad's 20 e slab.

**What happened.**

- The ship stayed at (2000.00, 990.00), inside the wall, for 240 of 240 steps with no input.
- At 3 e deep (y 1003), and 3 e into the wall round the field, it was led out in the first step, to y 1006 and x 6.

**What it means.**

- The check now keeps such places out of a level, so this cannot happen at load.
- But FX_R04.19's "never inside a wall after a step" still does not hold for an object that ends up that deep some other way. ADR `0065` discloses this for the bomber ("stayed in the slab for 0.47 s").
- FX_R04.19 is `pågår`, rightly. This is for whoever later moves it to `klar`.

## What I did not check

- **`183e4f0`**, now the head of `w6`.
- **The rest of `./gradlew check`:**
  - I did not run `labb`, `soak` or `perf`;
  - of the slow tests I ran only `EnemyLadderTest`;
  - of the render tests I ran `GameRenderTest`, and all 36 once (EPATH2-render).
- **The untagged new tests:** `NullFieldTest`, `TurretsTest`, `ExtremeNumbersTest` and `ComputerShipTest.aShipOnAComputerShipsPlaceAsNearAWallAsTheCheckAllowsIsPushedStraightAway`, beyond running them in `quick`. ENEMYPULL above is the exception.
- **The ADR claims about those tests:** the 165 levels, the 242 cases, and the turret sweep of 300,000 cases.
- **Whether every path that writes a player's file avoids null** (section 4).
- **Anything only a person can judge:** how the Waves feel, whether the enemies read in play, and the sound. That is the wave's human check.

## Appendix: the planted faults

| ID | Against | File and line (at `825bc92`) | Fault | Task | Result | Caught by |
|---|---|---|---|---|---|---|
| ROOM1 | B2; FX_R04.19, FX_R07.14 | `sim/…/internal/Respawns.java:222` | always the straight place (the old push) | `:sim:test` (309) | caught | `RespawnTest.aShipPushedOff…` ("expected 990 but was 982"), `ComputerShipTest.whatLies…` |
| PUSH0 | FX_R07.14 | `Respawns.java:94` | nothing pushed aside | `:sim:test` | caught | `RespawnTest.aShipPushedOff…`, `RespawnTest.aTakenStartPointGivesWay…` |
| ROOM2b | FX_R04.19 | `Respawns.java:246` | room judged with half the radius | `:sim:test` | caught | `ComputerShipTest.whatLies…` only |
| ENEMYPULL | round 2 N3 | `sim/…/internal/LevelRules.java:307` | pull ×1000 at a computer ship's place | `:sim:test` | caught | `ComputerShipTest.aComputerShipPlacedWhereGravityBeats…` only |
| FRAME_MATCH | FX_R04.19 | `LevelRules.java:245` | the match's check sees only the level's walls | `:sim:test` | caught | `ComputerShipTest.aComputerShipsPlaceInTheWall…` |
| FRAME_LEVEL | FX_R07.09, FX_R04.19 | `LevelRules.java:348` | the level's check sees only the level's walls | `:sim:test` | caught | `LevelRulesTest.aStartPointInTheWallRound…` |
| NOSLABS | FX_R07.09, FX_R04.19 | `LevelRules.java:690` | no pad slabs in the walls of play | `:sim:test` | caught | both tests above |
| PROBE | FX_R04.19 (N4) | throwaway `ZzProbeTest`, with FRAME_LEVEL | a start point 10 e into a slab, 240 steps | `:sim:test --tests '*ZzProbe*'` | probe | inside for 240 of 240 steps; deleted afterwards |
| NUL_TEXT | FX_R19.05 | `format/…/internal/JsonCodec.java:225` | a null text or record let through | `:format:test` (64) | caught | `NullsTest` (220 of 3,522), `FormatsTest.eachFieldOfAComputerShip…` |
| NUL_MAPENTRY | FX_R19.05 | `JsonCodec.java:209` | a null entry of a map let through | `:format:test` | caught | `NullsTest` (387), `TextsFormatTest.aFileThatCannotBeTrusted…` |
| NUL_EXTRA | ADR count | `JsonCodec.java:162` | `LevelDef.name` added to the nullable fields | `:format:test` | **survived** | – (`LevelChecks.java:104` names it) |
| NUL_EXTRA+NONAME | ADR count | the same, and `LevelChecks.java:104` removed | both | `:format:test` | caught | `NullsTest` (20) |
| NUL_EXTRA2 | FX_R19.05 | `JsonCodec.java:162` | `SettingsDef.language` added to the nullable fields | `:format:test` | caught | `NullsTest` (2, NPE) |
| NUL_V1EFFECTS | FX_R19.05 | `format/…/internal/SettingsV1ToV2.java:32` | v1 `effects: null` read as 0 | `:format:test` | caught | `NullsTest` (1) |
| CHARCONV | FX_R19.05 | `JsonCodec.java:119-122` | the catch for bytes that are no text removed | `:format:test` | caught | `FormatsTest.aFileWhoseBytesAreNoText…` |
| CL_SET | FX_R19.10 | `client-core/…/internal/SettingsStore.java:45` | catch only `FormatException` | `:client-core:test` (282) | caught | `GameSessionTest.aPlayersFileThatCannotBeReadAtAll…` only |
| CL_PROF | FX_R19.10 | `ProfileStore.java:40` | the same | `:client-core:test` | caught | the same only |
| CL_REC | FX_R19.10 | `BestTimes.java:38` | the same | `:client-core:test` | caught | the same only |
| CL_ED | FX_R19.05 | `EditorModel.java:1043` | catch only `IllegalStateException` | `:client-core:test` | caught | `EditorWindowTest.anOwnLevelWithANullEdge…` |
| CL_NULTEXT | FX_R19.05, FX_R19.10 | `JsonCodec.java:225` | as NUL_TEXT | `:client-core:test` | caught | `EditorWindowTest.anOwnLevelWithANullEdge…` only; the null settings test passed |
| CL_SETPROF+NULTEXT | FX_R19.10 | `SettingsStore.java:45`, `ProfileStore.java:40`, `JsonCodec.java:225` | all three | `:client-core:test` | caught | `GameSessionTest.aPlayersFileWithANull…`, `…CannotBeReadAtAll…`, `EditorWindowTest…` |
| SA_SET | FX_R19.10 | `SettingsStore.java:48` | "set aside" without moving the file | `:client-core:test` | caught | `GameSessionTest.aBrokenSettingsFileIsSetAside…` |
| SA_PROF | FX_R19.10 | `ProfileStore.java:43` | the same | `:client-core:test` | caught | `ProfilesTest.aBrokenProfilesFileIsSetAside…` |
| SA_REC | FX_R19.10 | `BestTimes.java:41` | the same | `:client-core:test` | caught | `GameSessionTest.aBrokenRecordsFile…`, `BestTimesTest.aBrokenRecordsFile…` |
| WEND1 | FX_R09.01.04 | `sim/…/internal/EnemyWaves.java:136-137` | no win when the last wave is beaten | `:ai:slowTest --tests '*EnemyLadderTest*'` | crashed | all 4 ladder tests, `ArrayIndexOutOfBoundsException` |
| WEND2 | FX_R09.01.04 | `EnemyWaves.java:134` | the players never lose | the same | caught | `everyMatchOfTheWavesEnds…` (medium [0, 5]); `enemyShipsDieOf…` |
| WEND3 | FX_R09.01.04 | `EnemyWaves.java:81` | a wave is never counted beaten | the same | caught | `everyMatchOfTheWavesEnds…` (easy, all 8); `harderEnemiesTakeMore…` |
| RW1 | FX_R09.01.04 | `client-core/…/internal/GameView.java:734` | enemies left shown as 0 | `:client-gdx:renderTest --tests '*GameRenderTest*'` | caught | `theWavesShow…`, 104 px |
| RW2 | N1 | `Radar.java:80` | no edge arrow in the Waves | the same | **survived** | – (40 px differ) |
| RW2-core | N1 | the same | the same | `:client-core:test` | **survived** | – |
| RW3 | FX_R09.01.04 | `Radar.java:230` | computer ships left off the radar | `:client-gdx:renderTest --tests '*GameRenderTest*'` | caught | `theWavesShow…` (48 px), `eachEnemyClass…` (64 px) |
| RW4-core | N1, FX_R08.14 | `Radar.java:277` | computer ships never the nearest enemy | `:client-core:test` | **survived** | – |
| RW4-render | N1 | the same | the same | `:client-gdx:renderTest --tests '*GameRenderTest*'` | **survived** | – |
| BEH2 | open point 1 | `ai/…/internal/DuelBot.java:371` | an escort ignores its ship's attacker | `:ai:test` (54) | **survived** | – |
| EPATH2 | open point 2 | `EditorCanvas.java:461-464` | the path's arrow reversed | `:client-core:test` | **survived** | – |
| EPATH2-render | open point 2 | the same | the same | `:client-gdx:renderTest` (36) | **survived** | – |

One more run, NUL_TEXT with `if (false && …)`, was refused by the compiler (Error Prone, `ComplexBooleanConstant`). It is not counted; the fault was planted again in the form shown above.
