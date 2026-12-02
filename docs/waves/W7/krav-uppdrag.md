# W7, the mission system: audit of the requirements set to done

Requirement auditor (kravrevisor), 2026-12-02. Commits audited: 573104e and ca438e5. Compared against 328fa54.

## What was checked

- **Checked:** `./gradlew quick` passes (`kravCheck: 409 requirements, 190 done, 275 cited by tests`).
- **Checked:** `git diff 328fa54 HEAD -- docs/krav/krav.yaml` changes only `status:` lines. No requirement text changed, so every test still cites the text it was written against.
- **Read:** the text of each requirement now marked done, and every test that cites it: `MissionFormatTest`, `MissionGoalTest`, `MissionEventTest`, `MissionActionTest`, `MissionMatchTest`, `MissionChaosTest`, `MissionGameTest`, and the mission parts of `AudioTest` and `TextWalkTest`. I also read `MissionKit` and the code those tests exercise in `Mission.java`, `MissionMarks.java`, `Radar.java` and `GameView.java`.
- **Checked by planting faults.** I exported HEAD with `git archive` to a scratch copy outside the repo, planted one fault at a time there, and ran the cited test classes. Nothing in the worktree was changed. A control fault (Hold never counts) failed a test, so the method works. Results:

| # | Fault planted (scratch copy only) | Where | Result |
|---|---|---|---|
| M1 | Hold resets its time when the ship leaves the zone, so it counts unbroken time, not total time | `Mission.java:569-574` | **survives**: all 70 mission tests pass |
| M2 | The mission counts as won as soon as any one required goal is reached | `Mission.java:1094` (`wonByGoals`) | **survives**: all 70 mission tests pass |
| M3 | Unseen treats every computer ship as a guard and ignores the goal's list of guards | `Mission.java:661` | **survives**: all 70 mission tests pass |
| M5 | The client ignores `CameraMoved` | `GameView.java:246` | caught by `MissionGameTest` |
| M6 | The camera never comes back | `GameView.java:246` | caught by `MissionGameTest` |
| M7 | Hidden and settled goals are ringed and dotted too | `MissionMarks.java:47` | **survives**: `MissionGameTest` passes |
| M8 | No goal dots on the radar | `Radar.java` (goal loop) | caught by `MissionGameTest` |

- **Not checked:** how missions look, sound or feel to play. Only a person can judge that.

## Requirements marked done

| Requirement | Verdict |
|---|---|
| FX_R10.02.07 Hold | **partly shown** (finding 1) |
| FX_R10.02.09 Unseen | **partly shown** (finding 2) |
| FX_R10.03 won / lost | **partly shown** (finding 3) |
| FX_R10.09 checkpoints | **partly shown** (finding 4) |
| FX_R10.08 goals on screen, world, radar | shown (note 6) |
| FX_R08.13, FX_R10.04.31 camera | shown (note 7) |
| FX_R10.04.34 move an object | shown (note 8) |
| FX_R10.02.01, .02.02, .02.03, .02.05, .02.06, .02.08 | shown |
| FX_R10.04.01–.05, .07–.16, .18–.23, .25–.30, .33, .35–.37 | shown |
| FX_R10.05, FX_R10.06, FX_R10.13 | shown |

## Findings

1. **FX_R10.02.07: "total time" is not shown.** Severity: **Brist**.
   - The requirement says the ship has been in the zone for a total time ("en sammanlagd tid").
   - `MissionGoalTest.holdCountsTheTimeInTheZoneInAll` (lines 295-312) only tests one unbroken stay, and one stay that ends early.
   - Fault M1 survives. A Hold goal that starts over each time the ship leaves would pass.
   - **Missing:** a test where the ship goes in, out and in again, and the goal is reached only because the stays add up.

2. **FX_R10.02.09: the setting "which guards" is not shown.** Severity: **Brist**.
   - Both cited tests (`MissionGoalTest.java:414-443`) have a level with only one computer ship.
   - Fault M3 survives. A goal that ignores the list of guards would pass.
   - **Missing:** a test with a computer ship that is not on the list. It sees the player, and the goal must not fail.

3. **FX_R10.03: "won when all required goals are reached" is not shown.** Severity: **Brist**.
   - Every winning case in the cited tests has only one required goal that can be reached. `protectKeptToTheEndIsReachedWhenTheMissionIsWon` has two, but the Protect goal only holds, so it does not test this either.
   - Fault M2 survives across all 14 cited tests, the chaos run included. The chaos run only checks that missions do not get stuck. It never checks a mission that wins too early.
   - **Missing:** two required goals. When one is reached and the other is still pending, the mission must still be running.

4. **FX_R10.09: marked done although its meaning is still an open question.** Severity: **Brist**.
   - `MissionActionTest.aCheckpointSavesTheMissionAndTheShipComesBackThere` shows two things: a copy of the mission's state is taken (only the counters are asserted), and the ship comes back at the checkpoint.
   - Nothing in play ever uses the saved copy. ADR 0067 says so (line 74) and asks the customer whether the mission's state should go back to it (question 2).
   - FX_R10.01 was left as in progress because of its own open question. FX_R10.09 should be treated the same way: either record the customer's answer, or set it back to in progress.

5. **ADR 0067 claims more than the tests show.** Severity: **Brist**.
   - Line 87 says 80 planted faults covered "every goal … winning and losing", and that every fault that changes behaviour failed a test. Faults M1, M2 and M3 change behaviour and pass every mission test.
   - The same line promises an addendum listing "which test catches which" with the client part. The client addendum (lines 98-110) does not have it.
   - Lines 51, 53 and 58 describe Hold as total time, Unseen as counting only the named guards, and winning as needing all required goals. These are true of the code, but no test shows them.
   - **Fix:** narrow the claim, or add the tests from findings 1-3.

6. **FX_R10.08: the test does not check that only current goals are marked.** Severity: **Notering**.
   - The list on screen correctly leaves out the hidden goal.
   - The rings and radar dots are only counted (`>= 4`, `MissionGameTest.java:96,101`). Fault M7, which marks hidden and settled goals too, survives.

7. **FX_R08.13 / FX_R10.04.31: the length of the camera move is not checked.** Severity: **Notering**.
   - The test checks that the camera moves away and is back after 4 s (faults M5 and M6 are caught).
   - It does not check that the camera stays for the seconds the event gives.

8. **FX_R10.04.34: only a loose rock is moved in the test.** Severity: **Notering**.
   - ADR 0067 line 73 also claims containers and mines can be moved. No test moves one, and no test moves an object into a body or outside the field.

## Requirements left in progress

These are fairly left in progress: each has a part that is either not built or waiting for the customer.

| Requirement | Why it is not done yet |
|---|---|
| FX_R09.01.03 | Mission mode exists for one player only; 2–4 players together come later, and missions are not recorded yet |
| FX_R10.01 | It says missions are stored in the level file; they are in a file of their own, and the customer has not answered |
| FX_R10.02 | The goal type Deliver (FX_R10.02.04) is not built |
| FX_R10.04 | The door action and the "cargo delivered" trigger are not built |
| FX_R10.04.17 | The cargo half is not built |
| FX_R10.04.32 | Music waits for W9, and sound can only be judged by hearing it |
| FX_R10.12 | Renaming and warnings happen in the editor, which is not built |
| FX_R10.14 | The editor's forms are not built |

`README.md` "Det här fungerar" makes no claim about missions, and there is no other W7 wave document yet.
