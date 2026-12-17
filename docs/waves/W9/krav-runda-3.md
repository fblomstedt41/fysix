# W9 gate: requirements audit (kravrevisor), round 3

Audited on branch `w9` at `226b2d88`, 2026-12-17, in the worktree `fysix2-w9`. Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them. Round 1 is `docs/waves/W9/krav.md` (at `f37d628d`), and round 2 is `docs/waves/W9/krav-runda-2.md` (at `853f5bf4`). This round covers two things:

- what changed since round 2 (`git log 853f5bf4..226b2d88`, 8 commits);
- the rewritten gate report, `docs/waves/W9/grindrapport.md`. It is uncommitted in the worktree and is a draft. Its `{{…}}` placeholders are suite results that were still running, and I did not treat them as findings.

## What I did

- **The changes since round 2.** `git diff --stat 853f5bf4..226b2d88`: 14 files.
  - Source and test changes are in `f908772e` only: `FreeBodies`, `LooseCollisions`, `Mission`, `World` and `TurningObjectsTest`.
  - Every other commit is documents: five review reports, `0104`'s addendum "a heap near a moving moon", and `0110`.
  - `docs/krav/krav.yaml` is unchanged (`git diff --quiet`).
  - In `docs/krav/matris.md` one row changed: FX_R04.25 gains `TurningObjectsTest.deepHeapsOfEverySeedInARangeThatComeToRestDoNotTurn`, and no citation was removed.
- **What I read.**
  - The whole diff of `f908772e`, and `0104`'s new addendum.
  - `0110` against `0009`.
  - `flyglabb-runda-3.md` and `telemetri-runda-2.md`, and the verdicts of the other round 2 reports.
  - The gate report draft line by line.
  - The diff of `spelprov.md`, only where the gate report cites it.
- **A scratch worktree.** I made a detached worktree at `226b2d88` under my scratchpad, so the shared worktree was never touched. I planted one fault at a time and reverted each with `git checkout -- .`. `git status` there was empty before I removed the worktree and pruned. In `fysix2-w9`, `git status` shows only the two draft files and this report.
- **Unfaulted runs.**
  - `./gradlew kravCheck`: `414 requirements, 270 done, 361 cited by tests`. These are the counts of rounds 1 and 2.
  - `:sim:test --tests '*TurningObjectsTest'`: 9 tests, 0 failures. The heap test took 10.4 s.
- **Not run.** No `check`, `soak`, `perf`, `smoke`, `frameTime` or `packageCheck`. I did not run the slow test unfaulted: `flyglabb-runda-3.md` line 20 reports that it passed in 126 s, which I take on the flight lab's word.

### Faults planted

All faults were planted in `sim/src/main/java/net/force2dev/fysix2/sim/internal/LooseCollisions.java` at `226b2d88`.

| # | Fault | What it undoes | Ran | Result |
|---|---|---|---|---|
| A | The old frame put back: the drift is measured against the nearest body within its reach (`frame()` restored, `restsOn` unused) | R2-B1's fix | `TurningObjectsTest` and its slow test | **Caught by both.** Quick: "Property failed for seed 5 … 17 of 40 lie still, the fastest s27 at 229.0 e/s; … s26 … turned 256.157 rad". Slow: "still stones turn in heaps at rest" in six moon heaps, 33 to 40 turning still stones each, up to 30.2 rad. That matches `0104`'s "33 to 40 … up to 30 rad". `0104` gives the quick test's worst turn as "16.9 rad", but my run printed 256 rad, so `0104` understates it. |
| B | No spread through the pairs that met (`boolean spread = false`): an object that touched only other objects never takes what they lie on | "down through the heap" | All of `:sim:test` (64 classes, 561 tests), and the slow test | **Not caught.** See N4. |
| C | The touched body ignored: every contact counts as the level (`found[f] = FreeBodies.LEVEL`) | "the body it touched" | All of `:sim:test` (64 classes, 561 tests) | **Not caught.** See N4. |

My Gradle runs went from 11:39 to 11:49 local time. They overlapped the gate's `soak --rerun` (started 11:36:44), and not `perf`, which had not started at 11:50. See N6.

## Requirements whose evidence moved

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R04.25 | klar | W9 | shown | The text ("Fria föremål ska kunna rotera och få vridning av krockar") is shown by the eight tests that round 1 accepted, which are unchanged and green. The heap test now takes a bin under a covering moon (seed 5), a bin under a passing moon (seed 8) and the planet heap (seed 2), each watched a minute. The bins without a moon moved to the new slow test, which runs in `check` through `slowTest` (`build-logic/…/fysix.java-base.gradle.kts` lines 71–88). Fault A is caught by both tests. Faults B and C are caught by neither (N4). That does not touch the requirement's text, only `0104`'s addendum on how a heap comes to rest. |

### Did any `klar` requirement lose its proof?

No.

- `krav.yaml` is unchanged.
- The `kravCheck` counts are unchanged.
- The matrix only gained a citation.
- `TurningObjectsTest`'s other eight tagged tests are unchanged and pass.
- The heap test's change moves cases to the slow test; it drops none outright. The bins under gravity 35 and 80 are now checked only in `check`, not at every commit. `0104` says so.

### Does the matrix agree?

Yes.

- The W9 section lists 30 requirements, 15 `klar` and 15 `pågår`, with the same statuses as `krav.yaml`.
- The per-wave table gives W9 30 / 15 / 28 and W9b 8 / 0 / 0.
- The new slow test is cited under FX_R04.25 and is tagged `@Krav("FX_R04.25")` (`TurningObjectsTest.java` line 533).

### `docs/adr/0110` against `docs/adr/0009`

| `0009` condition | In `0110` | Verdict |
|---|---|---|
| 1. Question and answer word for word | Q, A and the option's text are quoted (lines 15–19) | Done as the rule asks. **Assumed, not checked:** that the words are the customer's. |
| 2. Nothing more than the answer covers | "Decides": nothing is built, Strid's order stays, and the lean is an open point. All of that is in the option text ("Keep it as it is and carry it in the gate report"). "Does not decide": whether the lean is acceptable, the start side's lean, and Samlarkamp's pace (lines 22–25). "Settles … D1, as an open point" is qualified by that "as an open point". | Holds. One sentence of context generalises a figure (N2). |
| 3. "Without own check" | The customer accepted no result; they chose to defer | Not applicable. |
| 4. The customer told | Line 28 | Stated. I cannot check that it happened. |
| Not a signature | Line 11 | Holds. `krav.yaml` is unchanged, and the gate report has no "godkänt av" line. |

## The gate report draft

### Statuses and counts against `krav.yaml` and the matrix

All of these hold:

- **Line 27:** 30 requirements, 15 done, 15 in progress, 0 planned; W9b's eight are planned.
- **Line 29:** the fifteen `klar` requirements.
- **Lines 33–37:** the three Ska requirements in progress: FX_R18.26, FX_R19.01 and FX_R19.08. Only FX_R19.08 of the three has a `manuell:` line.
- **Lines 41–47:** the twelve other requirements in progress.
  - Every one with the human check as its missing piece has `manuell: docs/waves/W9/grindrapport.md`.
  - FX_R16.13 has no `manuell:` line, and the report does not claim one.
- **Line 49:** FX_R14.19 (W1, Ska, `pågår`, `manuell:` here); FX_R16.15 and FX_R16.09 `pågår` without `manuell:`.
- **Line 130:** the origin of FX_R16.16–16.20 is `Önskemål`.
- **Line 35:** "the repository has no remote". `git remote` is empty.

### Round 2's B2 and round 1's N2

- **B2: closed.**
  - Line 178 now cites `docs/waves/W9/krav.md`, `krav-runda-2.md` and the test `DecorTest.inAMatchDecorMovesAgainstTheFieldAsTheCameraMovesBehindSlowerAndInFrontFaster`.
  - `krav-del-e.md` is gone from the report (grep).
  - "Shown by tests" is now true, by round 2.
  - Line 60 describes B2 truly. Its claim "fixed in this rewrite" holds once the draft is committed.
- **Round 1's N2: closed.**
  - Line 190 marks the shared ghost for people without a profile as "the builder's choice (`0106`'s addendum), not the answer's (protocol question 12.16)". That is what `0107` answer 3 says it does not decide.
  - "The best times stay the computer's" is said as a fact, not as part of the answer, and `0107` says the same.

### Readings of the customer's answers

Each place the report cites an answer keeps to what the answer covers:

- line 130 (`0107` answer 1);
- line 132 (answer 2);
- line 147 (answer 4);
- line 152 (answer 11): the 6.5 s is not attributed to the customer;
- line 162 (answer 10);
- line 170 (`0110`);
- line 190 (answer 3).

One figure is generalised (N2).

### Signatures

Nothing in the draft reads as a signature or as "godkänt av".

- Line 5: "the gate is not passed".
- Line 197: "None yet".
- Lines 199–205: an empty form.
- "Approved" appears only for the image reviewer's references (lines 61, 69).
- "Answered by the customer" (lines 147, 190) is always followed by what the answer did not settle.

### The other reviewers' verdicts (lines 59–65)

Each verdict matches the report's own verdict line:

- `arkitektur.md` line 110 and `arkitektur-runda-2.md` line 126;
- `bilder.md` line 153 and `bilder-runda-2.md` line 101;
- `flyglabb-runda-3.md` line 226;
- `telemetri-runda-2.md` lines 13 and 317;
- `banor.md` line 193 and `banor-runda-2.md` line 218.

The protocol's cited changes are in the `spelprov.md` diff:

- the recheck against `226b2d88`;
- part 8 E;
- decision 12.18;
- N6–N8.

The commits between the two checks change nothing under `assets/`, `desktop/` or `tools/`, and in `client-gdx` only six reference images (`git diff --stat f37d628..226b2d88`). Line 65's "no key, menu row, text or level changed" holds as far as file changes show.

## Findings

No Hinder and no Brist.

### N1 (Notering): line 152 cites a levels review that the repository does not hold

- **What.** `grindrapport.md` line 152 has two citations to a levels review:
  - "a ship that has won is not destroyed while the end is shown (the gate's levels review, D1)";
  - "the levels review measured 2 044 e".

  The levels reviews in the repository are `banor.md` and `banor-runda-2.md`. Neither has a D1, and line 64 gives round 1 as "passes … 5 notes". The D1 meant is that of an earlier gate run's review, `scratchpad/w9-reports/banor-grind.md` at `644e0d53`, which `0104` line 285 says is "not in the repository".
- **Why it matters.** It is the same kind of citation as B2. Unlike B2, the claim is true and has a test: `FlyktenTest.aShipThatHasWonIsWholeWhileTheEndIsShownThoughTheWavePassesIt` (`client-core/…/FlyktenTest.java` line 313, `@Krav` FX_R09.16 and FX_R14.20). That is why this is a note and not a Brist.
- **Fix (suggested).** Cite the test and `0104`'s addendum "the W9 gate's levels review". For example: "(`FlyktenTest.aShipThatHasWonIsWhole…`; `0104`, addendum 2026-12-11, D1 of an earlier levels review not in the repository)".

### N2 (Notering): "the person's side wins 62–74 %" holds on four rows of six

- **What.** Line 77 says "when one person plays with bots, the person's side wins 62–74 % of Håll zonen among bots". Line 170 says the same, then lists "Fyrklövern 74 %, Vågskålen 62 %, Månkarusellen four against four 66 %". The source table, `telemetri-runda-2.md` lines 145–150, has six rows:

  | Level | Two against two | Four against four |
  |---|---|---|
  | Fyrklövern | 74.2 % | 67.1 % |
  | Vågskålen | 61.7 % | 54.6 % |
  | Månkarusellen | 50.0 % | 65.8 % |

  So the 62–74 % range holds on four of the six rows. Månkarusellen two against two is even, and Vågskålen four against four is 54.6 %. The 74 % and 62 % are two against two, which line 170 does not say. `0110` line 7 carries the same generalisation, and so does the question put to the customer (line 15). The question is quoted word for word and must stay as it is.
- **Why it matters.** The report claims the lean for every one-person game of Håll zonen, where it was measured on four rows. The playtest's part 8 E plays Fyrklövern two against two, where it holds.
- **Fix (suggested).** In lines 77 and 170: "on four of the six level and size rows, 62–74 % (Fyrklövern 74 % two against two and 67 % four against four, Vågskålen 62 % two against two, Månkarusellen 66 % four against four); Månkarusellen two against two is even (50 %)". `0110`'s context could say the same.

### N3 (Notering): the slow test's seeds are unpicked, but its bound is not

- **What.** Line 79 says the heap test takes chosen seeds "beside the slow test's unpicked seeds". That is true of the seeds. But the slow test only judges heaps "at rest", meaning three quarters still and no stone over 20 e/s. That bound is "read off this range, not derived" (`TurningObjectsTest.java` lines 535–541; `0104`'s addendum). It sits just below the one heap in the range where a still stone turns: the bin under gravity 80, seed 6, whose fastest stone reaches 25.2 e/s and whose still stone turns 0.084 rad. My fault A run printed the same row, and `0104` says that bin is the same in both builds.
- **Why it matters.** Both `0104` and the test disclose it. But the slow test does not show "no still stone in a settled heap turns". It shows that for heaps whose stones stay under a bound chosen to leave out the counterexample, which is R2-N1.
- **Fix (suggested).** Add to line 79: "and its bound for a heap at rest, 20 e/s, is read off those seeds; it leaves out the one heap in the range whose still stone turns (R2-N1)."

### N4 (Notering): two of the fix's three rules have no test

- **What.** `0104`'s addendum gives three ways an object finds what it lies on:
  - the body it touched;
  - the level, for a wall;
  - what the objects it met lie on, "down through the heap".

  Faults B (no spread through the heap) and C (every touched body taken as the level) pass all 561 tests of `:sim:test`, and B also passes the slow test. Every heap in the tests lies either on walls (where the level is right whatever is found) or on a planet that stands still (where the level and the planet give the same drift). No test has an object at rest on a moving body. Before `f908772e`, the reach-based frame covered a stone on an orbiting moon. Now `touched(f, body)` does, and nothing tests it.
- **Why it matters.** This does not touch FX_R04.25's text. But line 72 and `0104` say a heap at rest stops turning "judged by how it drifts against what it lies on". With fault C, a stone lying still on an orbiting moon would be judged against the level, never count as at rest, and would turn as before. R2-N3 (deep heaps on an orbiting moon never rest) does not cover one layer, which `0104`'s first heap addendum says rests.
- **Fix (suggested).** Add a quick test: one layer of stones on a moon in orbit, settled and watched, in which no still stone turns. It should fail with fault C. A second layer on it would fail with fault B, if such a heap can be made to rest.

### N5 (Notering): line 78 names five flight-lab notes and describes four

- **What.** Line 78 lists "R2-N1 to R2-N3, R3-N1, R3-N2" but describes only four of them. R3-N1 has no description: after a change of what an object lies on, its drift keeps the old frame for a few steps, so spin is stopped on stones scraped between a moving body and a wall (`flyglabb-runda-3.md` line 174).
- **Fix (suggested).** Add "a stone scraped between a moving moon and a wall loses its turn for a few steps after its frame changes (R3-N1)".

### N6 (Notering): "run alone" and the dates

- **What.** Line 9 says the suites "were run alone, one after the other". My scratch-worktree Gradle runs (11:39–11:49 local time, two to three JVMs, load average up to 25.6) overlapped the gate's `soak --rerun`, which started at 11:36:44. They did not overlap `perf`, which had not started at 11:50. Line 3 dates the report 2026-12-16, but the suites are running on 2026-12-17. `spelprov.md` says "checked again on 2026-12-16".
- **Why it matters.** The soak has no time limits that load could breach, as far as I know (assumed, not checked). But the sentence should say what happened.
- **Fix (suggested).** When the placeholders are filled, say that a review ran targeted tests in another worktree during the soak, and give the suites' date.

### Round 2's open notes

- **N1** (the hold tests pin "by personality", not which way) is unchanged, and line 79 carries it.
- **N2** (the heap test's seeds) is partly answered by the slow test (see N3 above).
- **N3** ("an object that touches nothing keeps its spin" is untested) is unchanged: the line is the same, and I did not plant it again. Line 79 carries it.
- **N4** (`0108`'s "Settles") is settled by `telemetri-runda-2.md` line 135.
- **N5** (`quick`'s time) is carried at line 80.

Round 1's N1, N3 and N4 concern README and the package's start time. README is unchanged since round 1. Line 3 says the next commit adds README's W9 rows. I have not seen them.

### Seen in passing, outside this audit's scope

`spelprov.md` part 8 E says "a team's least cautious bot holds the zone". That is `0109`'s choice, and round 2's N1 found that no test pins its direction. The gate report does not cite the sentence.

## What I did not check

- Any suite result: the `{{…}}` placeholders, `frameTime`, `SoundCheckTest`, `packageCheck`, `soak`, `perf` and `smoke`.
- The slow test unfaulted (taken from `flyglabb-runda-3.md`).
- README's W9 rows, which are not written yet.
- That any answer in `0107` or `0110` is the customer's own, or that the customer was told.
- `spelprov.md` beyond the lines the gate report cites.
- The other reviewers' figures, beyond matching their verdict lines.

## Verdict

**From the requirements' side the gate report may go forward: no Hinder and no Brist.** B2 and round 1's N2 are closed by the draft. No `klar` requirement lost its proof, and the matrix agrees with `krav.yaml`. The new heap tests catch the fault they were written for (A). Six notes remain, all of them fixes in wording or a missing test:

- N1: a citation to a review the repository does not hold;
- N2: the Håll zonen figure generalised;
- N3: the slow test's bound read off its own seeds;
- N4: two of the fix's three rules untested;
- N5: R3-N1 not described;
- N6: "run alone" and the dates.

This is not a signature; the gate still waits for the customer.
