# Requirements review of the W8 merge: FX_R13.10

**Reviewer:** kravrevisor (agent). **Date:** 2026-12-09. **Commit reviewed:** `b8846c2` ("test: every class in the team modes, recorded; FX_R13.10 done"), on top of the merge `8d6eec5` (W8 part B onto part A). Working tree clean.

**Scope, as asked:** FX_R13.10, which `b8846c2` set to `klar` (`docs/krav/krav.yaml:1829-1834`). Also whether the other tags in `TeamClassesGameTest` and `ai/.../TeamKitTest.java` (FX_R18.09, FX_R09.09, FX_R16.04) each show a part of what they cite, and whether the docs claim more than the tests show.

**What I did and did not do.** I did **not** run Gradle: the build was busy with a soak run, and the caller asked me not to run it. So there is no `./gradlew quick` run of my own. All I did was read the code, the tests, the docs and the result XML of the run that is already there:

- `client-core/build/test-results/test/TEST-...TeamClassesGameTest.xml`: 4 tests, 0 failures, 0 errors, 0 skipped, timestamp 2026-12-09T17:33:21Z.
- `TEST-...ClassesGameTest.xml`: 3 tests, all pass, 17:33:36Z.
- `ai/build/test-results/test/TEST-...TeamKitTest.xml`: 2 tests, all pass, 17:33:21Z.

Those timestamps fall just after `b8846c2` was made (17:33:12Z), and the test sources have not changed since then. That these results came from exactly `b8846c2` is **assumed**; I did not confirm it.

Where this report says "checked", I read it. Where it says "reasoned", I worked it out from the code; I did not plant the fault and run the tests. I change no code, so I planted no faults.

## Verdict

| Requirement | Status | Tests that cite it | Verdict |
|---|---|---|---|
| FX_R13.10 "I flerspelarlägen ska alla skepp och vapen vara tillgängliga från början." | klar | `ClassesGameTest.everyClassWithEveryPieceOfEquipmentAndEveryWeaponIsOfferedFromTheStart`; `TeamClassesGameTest.everyModeWithPlayersChoicesOffersEveryClassWithAllItsEquipmentFromTheStart`; `TeamClassesGameTest.aTeamMatchOfMixedClassesIsRecordedWithEachSlotsClassAndTeamAndPlaysBack` | **shown** (with notes K2–K4) |

### FX_R13.10, part by part

| Part of the requirement | Assertion | Checked |
|---|---|---|
| **In the multiplayer modes.** These are all ten modes except Uppdrag, which one seat flies alone (`DuelSetup.java:519-525`). | The test walks all ten modes and checks every one except Uppdrag. It also asserts that the ten modes are exactly the game's: `TeamClassesGameTest.java:63-98`. | Read. The Mission exclusion matches the code: a mission's player flies the mission's ship (`GameMatch.java:158-159, 169-171`). |
| **All ships.** The four classes are each offered with all their equipment, in each of those nine modes. | The 20 options of player 1's class row ("jagare, efterbrännare" through "försvarare, ingen utrustning"), and the 21st press wraps back to the first: `TeamClassesGameTest.java:70-80`. The same for the duel: `ClassesGameTest.java:52-69`. | Read. The expected list matches the data: all four ship files carry afterburner, brake, jump and shieldPulse, and `DuelSetup.carry` (`DuelSetup.java:601-620`) builds the rows from the classes' `equipment()`. |
| **And the chosen class is flown.** | In a flag match, player 1 flies a scout (radius 5) and player 2 a defender (9.5), not the fighter (6): `TeamClassesGameTest.java:118-132`. The recording names each slot's class and plays back to the same end hash: lines 136-146. | Read. The radii in `assets/data/ships/*.json` are 6, 5, 8 and 9.5, so this assertion can tell the classes apart. |
| **All weapons.** | Together, the classes offered carry every weapon file except `shrapnel`: `ClassesGameTest.java:71-85`. | Read. Fighter: cannon and bomb. Scout: spreader and missile. Bomber: rocket and mine. Defender: laser and bomb. Both rule sets have `"weapons": true` (`assets/data/rules/*.json:8`), and the simulation does not limit weapons by mode (`Combat.java:135, 183, 331` check only `rules.weapons`). |
| **From the start.** | Both menu tests open a game with an empty `MemoryHome`: no profile, progress or settings (`TeamClassesGameTest.java:53-54`, `ClassesGameTest.java:50`). | Read. `DuelSetup.carry` is called once, in `GameFlow.makeSetup` (`GameFlow.java:193`), with all of `data.classes`. No profile, progress or rank reaches it. |

**Would the tests fail if the function were missing or wrong?** Reasoned, not planted:

- The setup offers fewer classes, or locks one: both menu tests compare all 20 options, so both fail.
- The class row is hidden or does nothing in a team mode: `selectNth` cannot reach the row (`GameSessionTest.java:138-151`), or its value never changes, so the 20-option assertion fails.
- `GameMatch` flies the fighter whatever is chosen in a team mode: the radius assertion at `TeamClassesGameTest.java:128` fails.
- A weapon no class carries: `ClassesGameTest.java:85` fails.

ADR `0080:150` records that part A planted "the setup offering the first class only" and that `ClassesGameTest` caught it. No planted faults are on record for the merge's new tests (see K1).

### The other tags in the tests under review

| Test | Tag | Shows a part? | Why |
|---|---|---|---|
| `TeamClassesGameTest.everyModeWithPlayersChoices…` (`:50`) | FX_R16.04 (in progress) | yes | FX_R16.04 includes choosing mode, ship and equipment. The test shows mode and ship/equipment chosen in every mode. |
| `TeamClassesGameTest.aTeamMatchOfMixedClasses…` (`:102`) | FX_R18.09 | yes | A team match is recorded with each slot's class and team (`:138-142`) and plays back to the same end hash (`:143-146`). |
| same | FX_R09.09 | yes | Four ships with two persons. The two free places are filled by medium bots (`:127, :131-132, :141-142`). |
| `TeamClassesGameTest.aBotInAFreePlaceIsDrawnInItsOwnClass…` (`:179`) | FX_R09.09 | yes | Strid for two ships with seat 2 empty. A bot fills the free place and is seen, drawn in the fighter's outline, within a minute (`:191-219`). If the place were not filled, `seen` stays null and the test fails. |
| `TeamClassesGameTest.aDuelsLineFromBeforeTheClassesIsReadAsTheFighter` (`:223`) | FX_R18.09 | yes | A setup line without the class field plays back to the same end hash (`:240-258`). The line is made by removing `:fighter` from the current line; ADR `0080:138` describes the W7 line the same way. |
| `TeamKitTest.inATeamModeEachClassesBotFightsWithItsOwnWeapons` (`:70`) | FX_R09.09 | weakly; see K6 | In Strid, bots of each class fire their class's weapons and score. Nothing in the test fills a free place. |
| `TeamKitTest.botsOfEveryClassFetchTheOtherTeamsFlag` (`:98`) | FX_R09.09 | weakly; see K5, K6 | Shows that both teams' bots took the other team's flag. It does not show that every class did. |

FX_R09.09 and FX_R18.09 were `klar` before this commit and have other tests: `TeamGameTest` for the fill, and `ReplayTest` and others for recording. Neither tag above weakens those statuses.

## Findings

### K1. Brist: the decision the status rests on cites `docs/adr/0083`, which does not exist, and the ADRs that do exist still say FX_R13.10 is not done

- **What:** Ten places cite `docs/adr/0083` for how the team modes treat classes:
  - `TeamClassesGameTest.java:25`
  - `TeamKitTest.java:28`
  - `DuelSetup.java:347` and `:774`
  - `DuelRecording.java:185`, `:201` and `:314`
  - `GameView.java:789`
  - `GameScene.java:133`
  - `docs/arkitektur/moduler.md:25` and `:27`

  The decisions they cite are: the seats choose their class in every mode, the free places' bots fly the fighter, and a slot's team comes after its class in the recording. No `0082` or `0083` exists in the worktree or on any branch (`git log --all -- 'docs/adr/0082*' 'docs/adr/0083*'` is empty). The ADRs that do exist say the opposite of the new status:
  - `docs/adr/0080-ships-and-weapons-of-w8.md:132`: "FX_R13.10 stays in progress until they are"
  - `0080:153`: "In progress: FX_R13.10, until the team modes are in"
  - `docs/adr/0081-the-team-modes-of-w8.md:167`: "here every ship is the fighter"
- **Where:** as listed above.
- **Why it matters:** No existing document records that FX_R13.10 is now done, how it was done, or which faults were planted against the merge's new tests. Two ADRs marked "in force" contradict the status and the code. The recording's slot format (class, then team) is a change to the recording format, and CLAUDE.md asks for a decision note for that. Nothing here claims *more* than the tests show. The problem is that the record is missing and the ADRs that exist are out of date.
- **What to do:** write `0083`, or remove the citations. Record the merge's decisions, the planted faults for `TeamClassesGameTest` and `TeamKitTest`, and the status change. Add a dated note to `0080` and `0081` that their FX_R13.10 status lines and their "every ship is the fighter" line are superseded.

### K2. Notering: the chosen class being flown is tested only in the duel and in Erövra flaggan

- **What:** For the other seven multiplayer modes (race, race first to the finish, waves, Strid, Samlarkamp, Boll, Håll zonen), the tests show only that the menu *offers* every class (`TeamClassesGameTest.java:70-80`). No test starts one of those modes in a class other than the fighter. In code, the same line picks the class for every mode except Mission (`GameMatch.java:158-159`), and the simulation takes it with no branch per mode (`Ships.java:219`). On load, `GameData.checkPlayable` (`GameData.java:363-392`) refuses to open the game unless four ships of every class can play every shipped level in every mode the level has. Every test that opens the game therefore guards that each class can start every shipped level. Checked by reading.
- **Why it matters:** If someone later made `GameMatch` fly the fighter in, say, the race whatever is chosen, the class would be offered but not available, and no FX_R13.10 test would fail. Today the code has no such branch, so the requirement holds. The gap is only in what the tests guard.
- **Suggestion:** in the mode loop of `everyModeWithPlayersChoices…`, start each mode with player 1 in a non-fighter class and assert `view().ship(0).radius()`.

### K3. Notering: "all weapons" is read as "every weapon is carried by some class", and the customer has an open question on exactly that

- **What:** A player gets a weapon only by choosing the class that carries it. `docs/adr/0080:166`, question 3 to the customer, is unanswered: "Should a player choose the weapons too, or the class decide?" I found no answer in the docs.
- **Why it matters:** The `klar` status depends on this reading. If the customer answers that players choose weapons, the "vapen" part of FX_R13.10 must be looked at again. This is unconfirmed, not wrong.

### K4. Notering: on a player's own level a chosen class can be refused, and the refusal is not tested

- **What:** A player's own level is judged with the fighter alone (`GameData.java:355-358`). If a chosen class cannot play it, the setup shows `setup.cannotStart` instead of starting (`GameFlow.java:530-540`; `docs/adr/0080:112, 139`). `TextWalkTest.java:1015-1016` lists that text as reached by no walk.
- **Why it matters:** This is a limit set by physics on a level the player built, not a progression lock, so it does not contradict "från början". But the matrix and FX_R13.10's code comments (`DuelSetup.java:13-14`, `GameData.java:94`) say every class is open, without this exception. The exception is written down only in `0080`, and the path that handles it has never run in a test.

### K5. Notering: the name `TeamKitTest.botsOfEveryClassFetchTheOtherTeamsFlag` says more than the test asserts

- **What:** The test collects only the ids of the flags taken and asserts that both were taken (`TeamKitTest.java:103-109`). `SimEvent.ObjectTaken` carries the taker's slot (`SimEvent.java:511`), but the test never checks it. With team 0 a scout and a bomber, and team 1 a defender and a fighter, it shows that one ship of each team took a flag. It does not show that every class did.
- **Why it matters:** CLAUDE.md says a test is named for the behaviour it shows. Either rename the test or assert the takers' classes.

### K6. Notering: `TeamKitTest`'s FX_R09.09 tags touch no free place

- **What:** FX_R09.09 asks that free places can be filled with computer-controlled ships. In the game a free place always flies the fighter (`DuelSetup.java:346-349`; the bots get `ships[i] = 0` and `AFTERBURNER`). The scout, bomber and defender bots in `TeamKitTest` therefore match seats that a person set to "bot", not free places. Neither test touches the setup or the fill.
- **Why it matters:** The tags hold only if a seat set to bot counts as a filled place. What they really show is that the duel bot plays the team modes with every class's kit (FX_R09.01.05/.06 behaviour, `0081:55`). The fill itself is shown by `TeamGameTest` and the two `TeamClassesGameTest` tests above. FX_R09.09 is not left short either way.

## README and the wave's documents

- `README.md` "Det här fungerar" (lines 7-50) has no W8 row, so it makes no claim about FX_R13.10 or the team modes. Nothing to strike.
- `docs/krav/matris.md:422`, the row for FX_R13.10, lists the three tests above. No manual check is cited, and none is needed: the requirement is shown by tests.
- `docs/waves/W8/` had no documents before this report.
- The text of FX_R13.10 has not changed since `936b5ac` (2026-11-28). `b8846c2` changed only its status (`git show b8846c2 -- docs/krav/krav.yaml`), so the tests and the requirement text still agree.

## What I cannot verify

Whether choosing a class in the team modes feels fair or makes sense in play, and whether a team made of mixed classes is balanced. `TeamBalanceTest` flies only fighters (`0081:104`). These need a person.
