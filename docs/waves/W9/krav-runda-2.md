# W9 gate: requirements audit (kravrevisor), round 2

Audited on branch `w9` at `853f5bf4`, 2026-12-11, in the worktree `fysix2-w9`. Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them. Round 1 is `docs/waves/W9/krav.md` (at `f37d628d`). This round covers only what changed since then: `git log f37d628..w9`, 15 commits.

## What I did

- `./gradlew quick` on `853f5bf4`: green in 15 s, most tasks up to date. `kravCheck`: `414 requirements, 270 done, 361 cited by tests`. These are the same counts as in round 1.
- `git diff f37d628..w9 -- docs/krav/krav.yaml` is empty. No requirement's text, status, wave or `manuell:` changed in this round.
- I read the word diff of `docs/krav/matris.md`. Eight test citations were added and none was removed. They touch six requirements: FX_R07.03.18, FX_R07.11, FX_R04.25, FX_R09.09, FX_R12.09 and FX_R14.19.
- I read every newly tagged test whole, and the production code each one guards: `GameScene` and `DecorMarks`; `TeamTasks.contests`, `boldRank`, `bolder` and `collectTask`; `GameMatch`'s crew; `LooseCollisions.settle`; and `TeamMarks.teamMark`.
- I read the diffs of the tests that already carried tags and changed in this round:
  - `TeamBotsTest`: only a comment changed in the old hold test.
  - `GameViewTest`: the predicate of the effects-order test now accepts the blue team's square. Its meaning is unchanged.
  - `DeterminismTest`: the reference hash moved. The reason is given in the comment and in `0104`'s addendum.
  - `TeamMatches.playGame`: it now tells the bots the crew. Every test that calls it passes in `quick`.
- I read `docs/adr/0108` against `docs/adr/0009`. I also read `0109`, the `0104` addendum "a heap at rest stops turning" and the `0100` addendum of 2026-12-11.
- `README.md` and `docs/waves/W9/grindrapport.md` are unchanged since `f37d628d` (`git diff --quiet`).
- I planted faults in a detached worktree at `853f5bf4` under my scratchpad, so the shared worktree was never touched. I planted one fault at a time, ran the named tests, and reverted with `git checkout -- .`. Before removing the worktree, `git status` there was empty. I then removed it and pruned. In `fysix2-w9`, `git status` shows only this report and `arkitektur-runda-2.md`, which is another reviewer's untracked file.

### Faults planted

| # | Fault (production code, scratch worktree) | Requirement | Result |
|---|---|---|---|
| 1 | `GameScene`: front decor drawn with `DecorMarks.addPlaced` (fixed to the field) | FX_R07.11, FX_R07.03.18 | **Caught**: `DecorTest.inAMatchDecorMoves…`, "the girder in front, expected −234.0 but was −180.0" |
| 2 | `GameScene`: back decor drawn with `addPlaced` | FX_R07.11, FX_R07.03.18 | **Caught**: the same test, "the nebula behind, expected −72.0 but was −180.0" |
| 3 | `DecorMarks.lines`: `carried = d.speed()` in place of `1 - d.speed()` | FX_R07.11, FX_R07.03.18 | **Caught**: the new test and two older helper tests |
| 4 | `TeamTasks.bolder`: the **most** cautious ranks first (line 692, `<` to `>`) | FX_R09.09, FX_R12.09 | **Caught only by chance**: `TeamBotsTest.inHoldTheZoneTheBoldest…` failed on seed 1. With its loop changed to seeds 2–6 it **passed all five**. `TeamTasksInTheGameTest` **passed**. See N1. |
| 5 | `TeamTasks.collectTask`: no ship chases a carrier (`carrier = -1`) | FX_R09.09 | **Caught**: `TeamBotsTest.inCollectOnTheMoon…`, "seed 1: … nearest 2440 e" |
| 6 | `GameMatch`: the bots are given a crew of nulls (no personalities known) | FX_R09.09, FX_R12.09 | **Caught**: `TeamTasksInTheGameTest`, "Bruno contests the zone Ada holds: … [södra-banan, norra-banan, norra-banan, södra-banan]" |
| 7 | `LooseCollisions.settle`: nothing is ever at rest (`drift < 0`) | FX_R04.25 | **Caught**: `TurningObjectsTest.aHeapManyStonesDeep…`, "Property failed for seed 5" |
| 8 | `LooseCollisions.settle`: spin stopped, but the angle not put back | FX_R04.25 | **Caught**: the same test, "39 of 40 lie still; s0 … moved 0,001 e and turned 0,252 rad; …" |
| 9 | `LooseCollisions.settle`: the "touched something" condition ignored | FX_R04.25 | **Not caught**: all 65 test classes of `:sim:test` passed. See N3. |
| 10 | `TeamMarks.teamMark`: blue drawn as a circle | FX_R14.19 (`pågår`) | **Caught**: `GameViewTest.theTwoTeamsMarks…`, "the blue team's mark is not a circle" |
| 11 | `TeamMarks.TEAM_GAP` = 0 | FX_R14.19 (`pågår`) | **Caught**: the same test, "the square at 10.0 round 10.0" |

Unfaulted, `TurningObjectsTest` ran 9 tests with none failing (the heap test took 8.2 s at a load average of 17). I did not run `soak`, `check`, `slowTest`, `TeamBalanceTest` or the render tests in this round; their results in `0109` are taken on the builder's word. The soak results in `fysix2-w9/ai/build/test-results/soakTest/` are from 09:49 UTC, before `fdfcf5f7`.

## Requirements whose evidence moved

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R07.03.18 | klar | W9 | **shown** (was partly shown) | Round 1's gap is closed. `DecorTest.inAMatchDecorMovesAgainstTheFieldAsTheCameraMovesBehindSlowerAndInFrontFaster` (line 227) plays two real match panes 300 e apart. It requires the nebula to move 0.4 and the girder 1.3 times as far as a wall corner in the same pane. Faults 1–3 are caught. "Without physics", the layers and the format were shown in round 1. |
| FX_R07.11 | klar | W9 | **shown** (was partly shown) | The same test shows that the game moves the layers against the camera at their own speeds, behind slower and in front faster. Faults 1 and 2 (the game's two `DecorMarks` calls) are caught. |
| FX_R04.25 | klar | W9 | shown | New: `aHeapManyStonesDeepComesToRestInTurningAsInPlace` (three heaps, four to six deep, settled 2 min and watched 30 s). Every object that moves < 0.1 e turns < 0.01 rad, ¾ of each heap lies that still, and the heap is > 52 e high. Faults 7 and 8 are caught. The requirement's own clauses ("can turn", "get spin from collisions") were shown in round 1, and those tests are unchanged and green. Two limits are N2 and N3. |
| FX_R09.09 | klar | W8 | shown | Three new tests. They show bots in the seats of Håll zonen and Samlarkamp playing the mode: the tasks split not by seat, and the two teams meeting in Samlarkamp. They add to what W8's audit accepted. The text ("free seats can be filled with bots") is shown by the W8 tests, which still pass. Faults 5 and 6 are caught. Fault 4 is not caught reliably (N1). |
| FX_R12.09 | klar | W8 | shown | Two new tests show that a bot's personality (caution) decides its team task, in `ai` and in the game's own `GameMatch`. That adds to the clause "personlighet (anfallslust, försiktighet)". Names and "remembers who last shot it down" are W8's tests, unchanged and green. Fault 6 (the game tells no personalities) is caught. Which way caution counts is not pinned down (N1), but the requirement does not set that direction. |
| FX_R14.19 | pågår | W1 | not graded (`pågår`) | The new `GameViewTest.theTwoTeamsMarksDifferInShapeAsWellAsColourAndStandClearOfThePlayersRing` shows the part it is tagged for: circle against square, and 4 px clear of the player's ring. Faults 10 and 11 are caught. The status rightly stays `pågår`: whether the marks read apart at play zoom is the gate's human check. |

### Did any `klar` requirement lose its proof?

No. `krav.yaml` is unchanged, the `kravCheck` counts are unchanged (270 done, 361 cited), and no citation left the matrix. The existing tagged tests whose bodies changed still assert what they did. `DeterminismTest`'s new reference value covers the new drift state, and `0104`'s addendum records that leaving the drift out of the hash gives the old value. `quick` is green.

### `docs/adr/0108` against `docs/adr/0009`

| `0009` condition | In `0108` | Verdict |
|---|---|---|
| 1. Question and answer word for word | Q, A ("All three now") and the text of the chosen option are quoted (lines 15–19) | Done as the rule asks. **Assumed, not checked:** that the words are the customer's. The session is not in the repository, and no commit can show who wrote a line. |
| 2. Nothing more than the answer covers | "Decides" names only the three changes. "Does not decide" lists how they are built, which personality holds, any win-share target and class balance (lines 25–28). | Done, with one small exception (N4). |
| 3. "Without own check" where the customer accepts something on the builder's account | The customer chose an option and accepted no result | Not applicable. |
| 4. The customer told where it is recorded | Line 31 | Stated. I cannot check that it happened. |
| Not a signature | Line 11: "This answer is not a signature. No human check is signed by it, no requirement is set to `klar` by it." | Holds. `krav.yaml` is unchanged, and the gate report has no new "godkänt av" line. |

`0109` keeps to the answer. It records its own choices as the builder's ("How each is built is the builder's choice"), sets no target for the win share, and lists in "What stays the customer's" the rule for who holds, the levels with one zone and Samlarkamp's pace.

## Findings

### Open from round 1

- **B2 (Brist), still open.** `docs/waves/W9/grindrapport.md` line 75 still cites `docs/waves/W9/krav-del-e.md`, a file that no commit has ever held, and still says FX_R07.03.18 and FX_R07.11 were "shown whole" at the time. The claim is now true, by `7b49db82`. The citation is still wrong. **Fix:** in the rewrite of the gate report, cite `krav.md` and this report, or the test `DecorTest.inAMatchDecorMoves…`.
- **B1 (Brist): closed.** See the table above and faults 1–3.
- **N1, N2 and N4 of round 1** (README's frame-time row, the sentence on answer 3, README silent on W9) are unchanged. `README.md` and `grindrapport.md` are untouched since round 1. N3 (package start time) I did not re-run.

### N1 (Notering): the two hold tests pin "by personality", not "the boldest holds"

- **What.** `TeamBotsTest.inHoldTheZoneTheBoldestBotOfATeamHoldsAndTheMoreCautiousGoesToContest` (`ai/src/test/java/net/force2dev/fysix2/ai/TeamBotsTest.java` lines 160–162) asserts three things:
  - Gry's most-visited zone equals Ada's.
  - Cleo's equals Holger's.
  - Gry's differs from Holger's.

  `TeamTasksInTheGameTest` (`client-core/…/internal/TeamTasksInTheGameTest.java` lines 120–122) asserts the same pattern for Ada, Bruno, Cleo and Dag. Swap holder and contester in both teams and each pattern still holds. The assertions tell the slot rule from a personality rule, but not the least cautious holding from the most cautious holding. Planted fault 4 (`TeamTasks.java` line 692, the most cautious first) failed the `ai` test only on seed 1, through the dynamics; seeds 2–6 all passed. The game test passed.
- **Why it matters.** The requirements are not hurt. The customer's answer (`0108`) is "by personality, not by seat", and both tests show that. The direction is the builder's choice in `0109`. But both test names, and the failure texts ("Bruno contests the zone Ada holds"), claim a direction that the assertions do not check. A later change that inverted the rule would most likely pass.
- **Fix (suggested).** Also assert which ship holds. For example, the holder's most-visited zone is the zone nearest its own start, and the contester's is not. Or assert that each team's holder spends more time in that zone than its teammate.

### N2 (Notering): the heap test is three chosen heaps, one seed each

`TurningObjectsTest` lines 446–448 call `Props.forAll(1, 5, …)`, `forAll(1, 5, …)` and `forAll(1, 2, …)`: one case each (seeds 5, 5 and 2). The test comment and `0104`'s addendum both say these seeds were chosen as heaps that have settled by two minutes. They also report that in a wider sweep outside the repository, 6 of 24 bins and 1 of 8 planet heaps were still sliding after six minutes. This is disclosed and does not hurt FX_R04.25's text ("can turn and get spin from collisions"). But the test does not show that heaps come to rest in general, only that these three do.

### N3 (Notering): "an object that touches nothing keeps its spin" is untested for slow objects

`LooseCollisions.settle` (`sim/src/main/java/net/force2dev/fysix2/sim/internal/LooseCollisions.java` line 407) stops spin only for an object that touched something in the step. `0104`'s addendum lists "an object that touches nothing keeps its spin" among the things that do not change. With that condition removed (fault 9), every `sim` test passed. So a stone turning in open space with a drift under 1 e/s would lose its spin and nothing would fail. That case is rare (a struck stone usually leaves faster than 1 e/s), and it lies within FX_R04.25 only at the edge.

### N4 (Notering): `0108`'s "Settles" says a little more than the answer covers

`docs/adr/0108` line 29 says the answer settles "the W9 telemetry review's D1". D1 (`docs/waves/W9/telemetri.md` line 105) has two parts:

- the proposals were never put to the customer;
- the soak could not see the team modes as the game plays them.

The answer settles the first part and orders work for the second. Whether that work closes D1 is for the telemetry review to say. `0109` also shows the Håll zonen lean that started D1 unchanged on Vågskålen and Fyrklövern (66.2 / 53.8 % and 75.0 / 77.5 %). Following `0009` point 2, the line would read better as "answers the question D1 found unasked". The option the customer chose also says it "needs new telemetry and bot reviews". At `853f5bf4`, I found no second-round telemetry report in `docs/waves/W9/`.

### N5 (Notering): the new tests are heavy for `quick`

The test results of the last `quick` in `fysix2-w9` give these times:

| Test | Time |
|---|---|
| `aHeapManyStonesDeep…` | 37.1 s |
| `TeamTasksInTheGameTest` | 20.5 s |
| `inCollectOnTheMoon…` | 11.4 s |
| `inHoldTheZoneTheBoldest…` | 9.7 s |

The machine was under load from other builds. `0109` gives 2.4, 2.5 and 4.1 s for the three bot tests at a load average of about 30, and my unloaded-ish run of the heap test took 8.2 s. These tests run in parallel across modules, and `quick` stays under 90 s with up-to-date tasks. But together they add about a minute of test time when `sim`, `ai` and `client-core` all change. That is for `arkitekturvakt` (the 90 s rule, `docs/adr/0008`), not a requirements matter.

## What I checked and found in order

- No newly tagged test is `@Disabled` or depends on an assumption (grep over the four files).
- Every new seeded test names its seed on failure. `TeamTasksInTheGameTest` plays the game's own fixed seed.
- The `0100` addendum claims its test "fails if the blue mark is a circle, and fails with the gap set to 0". Faults 10 and 11 confirm both.
- The `0109` table "Faults planted" claims three caught faults. Faults 5 and 6 confirm two of them, and fault 4 is a different fault from the one `0109` planted (by slot).
- `0109` "Not shown by these tests" (line 141) honestly lists four against four and the tie-break by aggression as untested.

## Verdict

**Not passed yet: no Hinder, and one Brist still open (round 1's B2, the gate report's citation of a missing audit file, to be closed in the gate report's rewrite). B1 is closed, every newly tagged test catches the faults it is meant to catch except N1's direction, and no `klar` requirement lost its proof.**
