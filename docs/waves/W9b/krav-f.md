# W9b part F: requirements audit (kravrevisor)

Audited at `071c18a1` ("a mother ship flown by two, one at the helm, one at the guns") on 2026-12-18, in a detached scratch worktree (`rev-krav-f`). Written in English at the customer's request. Requirement IDs, statuses and file names are given as the repository has them. The audit covers one commit. That commit:

- sets FX_R03.13 to `pågår`;
- adds `docs/adr/0117`, the level `levels/moderskeppen.json`, and two claims for that level in `TeamLevelsTest`;
- tags eight tests with FX_R03.13.

**Verdict: the text of FX_R03.13 is shown, in `sim` and in the game. `pågår` is right.** Two people's own controls fly one mother ship in the game. One person steers it by engine and rudder. The other aims its turrets and fires them. The match plays back from its recording. No Hinder. Three Brist, five Notering.

- **B1.** The level's description says "Planeten i mitten skyddar mot tornens eld" (the planet in the middle shelters from the turrets' fire). The claim that checks this sentence only asks whether the planet stands on the line between the two mother ships. From where the ships start, no turret shot reaches within 600 e of the planet.
- **B2.** `0117` and question 4 say a lost crewed mother ship costs each crew member a life. The game crews ships only in Strid. There, lives are endless, and the crew's destructions score kill points for the other team. That can be two points of the three that win by default. Nothing tests this or says it.
- **B3.** The keyboard route in "How to try it" cannot be followed as written. In the shipped settings, player 3 has no keys at all, and a keyboard has no choice of steering.

## What I did

- **What I read.**
  - The whole diff of the commit in `sim`, `client-core`, `client-gdx`, `assets` and `docs`. In full: `Crews.java`, and `MotherShips.crew`, `steer`, `move` (the helm's branch) and `destroy` (the crew's part). Also the changes to `Turrets`, `Respawns`, `LevelRules.crews`, `GameView`, `MotherMarks`, `DuelRecording` and `GameMatch`.
  - Every test tagged FX_R03.13, in full: `CrewedMotherShipTest` (5 tests), `CrewedMotherShipGameTest` (2), `GameRenderTest.aMotherShipFlownByTwo…` and the probe `RenderProbe.renderCrew`. I also read `TeamLevelsTest` in full, both the new claims and the new `ShippedMatches.enemyShips` that both of its tests now use.
  - `0117` in full. The plan's W9b section (`genomforandeplan.md` lines 340–368): delivery 1, "Moderskepp för två" under "Automatiskt bevis", and "Mänsklig kontroll".
  - The menus that "How to try it" uses:
    - `DuelSetup`: the seats, `nextSeat`, `players`, `teamOf` and `rows`.
    - `GameMatch` lines 180–265. The team is `setup.teamOf(slot)`, where `slot` is the place's order among those who play.
    - `InputMapper`: `gamepad`, `input` and `keyFor`.
    - `SettingsEditor.controlRows`, `changeControls` and `withMissingKeys`.
    - `assets/data/settings.json`, and the texts in `assets/text/sv.json`.
  - For the description and for B2: `TeamPlay.kills` and line 211, `Turrets.aim`, `assets/data/ships/enemy-carrier.json` and `assets/data/weapons/spreader.json`.
  - README's "Det här fungerar". The commit does not touch it, and it says nothing about crews.
- **Unfaulted runs.**
  - `./gradlew quick`: passed (1 min 44 s, the whole build including the Gradle start).
  - `kravCheck`: `414 requirements, 273 done, 367 cited by tests`. That is one more cited than after part E (366). The generated documents are current:
    - FX_R03.13 is `pågår` in `krav.yaml` line 245, `kravspecifikation.md` line 179 and `matris.md` line 457.
    - The matrix row lists the eight tagged tests, and its "Mänsklig kontroll" column is "–".
    - The W9b row reads 8 / 3 / 6 / 0.
  - The tagged tests: `CrewedMotherShipTest` 5 of 5 and `CrewedMotherShipGameTest` 2 of 2 passed. `TeamLevelsTest` 2 of 2, and `EditorWindowTest` and `TextWalkTest`, passed.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'`: 47 tests, **1 failed**. It is `aMotherShipFlownByTwo…`, with "no reference image … game-crew.png", as expected before the `golden` commit. No other image changed.
  - I looked at `client-gdx/build/render/game-crew.png`. Västra's outline is green, in player 1's colour. A faint pink line runs upward from its centre, in player 3's colour. Red turret shots fly above it. The display reads "Rorsman på Västra, fart 16" for player 1 and "Skytt på Västra" for player 3. Östra is still red. Judging the picture is `bildgranskare`'s job.
- **Faults planted.** I planted one fault at a time with `perl`, and reverted each with `git checkout`. `git status` was clean after each, and is clean now.
  - Faults in `sim` ran `CrewedMotherShipTest`. S13 and S15 also ran every `*MotherShip*` test.
  - Faults in `client-core` ran `CrewedMotherShipGameTest`. C5 also ran `TeamLevelsTest`. C7–C10 ran all of `:client-core:test`.
  - For R7 and R8, I installed my unfaulted render as the `game-crew.png` reference for a moment. Unfaulted, the test then passed. I ran it under each fault, then deleted the reference. Nothing was left behind.
- **Not run.** `check`, `labb`, `soak` and the determinism suites. I did not play the game.

### Faults planted

| # | Fault | Where | Result |
|---|---|---|---|
| S1 | The gunner's trigger is never heard: a commanded turret never fires | `Turrets.java` line 270 | **Caught** by `oneAtTheHelmFlies…` |
| S1g | As S1, run against the game | the same | **Caught** by `twoPeopleOfATeam…` ("and fires as the gunner holds fire"). `0117` line 84's planted fault holds. |
| S2 | A commanded turret fires without the trigger | `Turrets.java` line 270 | **Caught** by `oneAtTheHelmFlies…` |
| S3 | The helm's turn is ignored | `MotherShips.java` line 490 | **Caught** |
| S4 | The helm's throttle is ignored | `MotherShips.java` line 496 | **Caught** |
| S5 | The throttle asks ten times the top speed | `MotherShips.java` line 496 | **Caught** ("along its nose") |
| S6 | A player aboard comes back after the usual wait | `Respawns.java` line 79 | **Caught** |
| S7 | The crew lose no life when the ship is lost | `MotherShips.java` line 762 | **Caught** by `whenItIsDestroyed…` |
| S8 | The gunner's aim is left out of the state sum | `MotherShips.java` line 1012 | **Not caught** (N2) |
| S9 | The check takes a player aboard two ships | `LevelRules.java` line 384 | **Not caught** (N2) |
| S10 | A turning gunner's aim turns the other way | `MotherShips.java` line 335, `-=` to `+=` | **Not caught** (N2) |
| S11 | The crew's own ships stay in play | `MotherShips.crew` | **Caught** by two tests |
| S12 | A pointing helm is not heard | `MotherShips.java` line 489 | **Not caught** (N2) |
| S13 | The helm steers with the engine part lost | `MotherShips.java` line 485 | **Not caught** in any `*MotherShip*` test (N2) |
| S14 | No crew in the state sum at all: helm, gunner and aim | `MotherShips.hash` | **Not caught** (N2) |
| S15 | The crew's destruction is booked on no one | `MotherShips.java` line 769, `by` to −1 | **Not caught** in any `*MotherShip*` test (B2) |
| C1 | Bots crew as people do | `Crews.java` line 44 | **Caught** by both game tests |
| C2 | No one goes to the guns | `Crews.java` line 51 | **Caught** |
| C3 | The playback crews no one | `DuelRecording.java` line 376 | **Caught**: the replay ends in another state |
| C4 | The game crews no one | `GameMatch.java` line 264 | **Caught** by both game tests |
| C5 | Only the level's first mother ship is crewed | `Crews.java` line 49 | **Not caught** (N3) |
| C6 | The gunner's display reads as the helm's | `GameView`, `hud.gunner` | **Caught** |
| C7 | The outline stays red when crewed | `MotherMarks.java` line 65 | **Not caught** in all `client-core` tests (N1) |
| C8 | No aim line | `MotherMarks.java` line 78 | **Not caught** in all `client-core` tests (N1) |
| C9 | The pane's camera follows the crew member's own wreck, not the mother ship | `GameView.panes` | **Not caught** in all `client-core` tests (N1) |
| C10 | No wider view aboard | `GameView`, the block "Aboard a mother ship, the view…" | **Not caught** in all `client-core` tests (N1) |
| R7 | As C7, against the image | `MotherMarks.java` line 65 | **Caught** |
| R8 | As C8, against the image | `MotherMarks.java` line 78 | **Caught**: 511 pixels differ |

## Requirement audited

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R03.13 | pågår | W9b | **shown**, in `sim` and in the game (`client-core`); image proof and human check pending | The text is "Ett moderskepp ska kunna flygas av två spelare, en som styr och en som sköter vapnen." (A mother ship shall be able to be flown by two players, one who steers and one who handles the weapons.) Its parts and their evidence: <br>• **"flygas av två spelare"** (flown by two players). In the game, Strid on Moderskeppen with people in seats 1 and 3 and a bot in seat 2 crews Västra with slots 0 and 2, and both of their own ships leave play (`twoPeopleOfATeam…` lines 66–73). C2 and C4 are caught. In `sim`, S11 and S6 are caught. <br>• **"en som styr"** (one who steers). Player 1's keys Up and Left move and turn the ship (lines 104–105). In `sim` the turn and the speed stay within the class's limits each step (`oneAtTheHelmFlies…` lines 161–185). S3, S4 and S5 are caught. <br>• **"en som sköter vapnen"** (one who handles the weapons). Player 3's gamepad stick sets the aim, a turret's barrel bears on it, and its turrets fire while player 3 holds fire (lines 106–114). In `sim` only the turret whose view holds the aim fires, and the helm's trigger fires nothing (lines 188–200). S1, S1g and S2 are caught. <br>• **The plan's proof** ("en inspelning spelas upp till samma läge", a recording is played back to the same state). The recording plays back to the same end hash (lines 123–127). C3 is caught. |

### Is `pågår` right, and what is needed for `klar`?

`pågår` is right. The tests show the text. `0117` line 114 holds the requirement until the W9b human check, which the plan asks for: "Två personer flyger ett moderskepp tillsammans." (Two people fly a mother ship together.)

Before `klar`:

1. `bildgranskare` approves `game-crew.png`. One `golden` commit then installs it, rendered from the code that was reviewed. After that, `:client-gdx:renderTest` is green.
2. "How to try it" works for the tester's equipment (B3).
3. The customer signs the W9b human check, and answers questions 1–7. Question 4 should first be put right (B2). If an answer changes behaviour, the tests that assert it change, and this audit has to be repeated for them.
4. B1–B3 are fixed in the wave. B1 does not touch FX_R03.13's verdict. B2 and B3 touch only the documents and the human check.

### Are the tags where they belong?

| Test | Tags | Judgement |
|---|---|---|
| `CrewedMotherShipTest.oneAtTheHelmFlies…AndTheOtherAimsAndFires…` | FX_R03.13 | Right. It is the text in the simulation. |
| `CrewedMotherShipTest.withoutAGunner…AndWithoutAHelm…` | FX_R03.13 | Right. Each post works alone, so the two roles really are split. |
| `CrewedMotherShipTest.whenItIsDestroyed…` | FX_R03.13 | Acceptable. It shows what becomes of the two players, which is the builder's choice (`0117` line 52). |
| `CrewedMotherShipTest.aCrewedMatchRunsToTheSameStateTwice` | FX_R03.13 | Right as far as its name goes. Its last assertion does not show what its comment says (N2). |
| `CrewedMotherShipTest.theCheckNamesEachCrewItCannotSeat` | FX_R03.13 | Acceptable. It holds the setup that seats the two, as part D's check tests did. |
| `CrewedMotherShipGameTest.twoPeopleOfATeam…` | FX_R03.13 | Right. It is the plan's automatic proof, end to end. |
| `CrewedMotherShipGameTest.botsNeverCrew…` | FX_R03.13 | Acceptable. It shows who the two players are. |
| `GameRenderTest.aMotherShipFlownByTwo…` | FX_R03.13 | Right. It is the picture of the two posts. It fails until the `golden` commit, as part E's did. |
| `TeamLevelsTest.eachTeamLevelsDescription…` | FX_R01.08 | Right to leave it without FX_R03.13. Its new claim on the planet does not show its words (B1). |

No test is tagged with FX_R03.13 in advance, and none shows a requirement other than the one it names.

### `0117`'s claims against what I saw

| Claim (`0117` line) | Checked how | Holds? |
|---|---|---|
| `MatchSetup.crews` and `withCrews`; the old constructor gives none (18–23) | read; every older test passes | Yes |
| The check names seven faults (25–32) | `theCheckNames…`; S9 | Six are tested. **"A player aboard two ships" is not** (N2). |
| The crew's ships leave play with lives kept, and do not come back while aboard (34–38) | S6, S11 | Yes, tested |
| The helm turns at the class's rate; a throttle; let go, it slows (41–42) | S3–S5 | Yes, tested |
| **"A pointing player's direction is turned toward instead"** (41) | S12 | **Not tested** (N2) |
| **"The mother ship's engine part must stand for the helm to steer"** (43) | S13 | **Not tested** (N2) |
| One aim; pointing sets it; turning turns it at the fastest turret's rate (46–48) | `oneAtTheHelm…` line 187; S10 | The rate is tested. **The direction of turning is not** (N2). |
| Each turret turns within its view and fires while the gunner holds fire (49) | S1, S2; port and starboard turrets | Yes, tested |
| No gunner, self-aiming; no helm, keeps its behaviour (50) | `withoutAGunner…` | Yes, tested |
| "Each crew member loses a life, as if their own ship were destroyed by the one who destroyed the core" (53) | S7, S15; read `TeamPlay` | The life is tested in a duel. **The booking is not tested, and in Strid it scores points** (B2). |
| They come back after the usual wait (54) | `whenItIsDestroyed…` | Yes, tested |
| The game crews by itself; bots never; one person takes the helm (56) | C1, C2, C4 | Yes, tested for the first team. **Not for the second** (N3). |
| Seats 1 and 3 share one team's ship (58) | `teamOf`, `GameMatch` line 201 | Only when seat 2 plays (B3) |
| The camera follows the mother ship, wide enough (61) | C9, C10 | **No test holds it** (N1) |
| The display lines (62) | C6 | Yes, tested |
| Outline in the helm's colour; aim line (63–64) | C7, C8, R7, R8 | Held by the image only, once it is installed (N1) |
| Moderskeppen, the last level of Strid (66) | `GameData.LEVELS`; `EditorWindowTest` | Yes |
| **Crews add their posts and the aim to the state sum** (68) | S8, S14 | **Not held** (N2) |
| "Planted against: a gunner's fire held and ignored fails the game test" (84) | S1g | Yes |
| "How to try it" (93–100) | read against the menus | The gamepad route holds. **The keyboard route does not** (B3). |

## Findings

No Hinder. Three Brist, five Notering.

### B1 (Brist): "the planet in the middle shelters from the turrets' fire" is checked by geometry that says nothing about fire

- **What.**
  - `moderskeppen.json` line 78 says "Planeten i mitten skyddar mot tornens eld."
  - The claim in `TeamLevelsTest.java` lines 247–262 judges that sentence. It passes when the planet's middle lies within its radius of the straight line between the two mother ships, somewhere between them.
  - Västra stands at x 1600 and Östra at x 4400. The planet is at x 3000 with radius 220, so 1180 e of open space lies between each ship's centre and the planet.
  - The turrets fire the `spreader`: 450 e/s for 1.0 s (`spreader.json`), about 450 e. `Turrets.aim` (lines 295–327) picks no target farther than a shot flies in its life.
  - So from where the ships start, no turret shot comes within about 600 e of the planet, and no turret aims past it. The planet's pull reaches 1100 e from its middle, to x 1900, so it does not reach the turrets either.
  - The planet can shelter something only once a helm has flown a ship well toward the middle. Nothing checks that.
- **Why it matters.** This test exists so that a team level's description says only what its file holds (the W8 gate's level review, N3–N5). Here the words pass on a fact that does not bear on them, and in the level as shipped the sentence is not so. The tester reads the description in the setup before the human check.
- **Fix.** Do one of these:
  - Reword the sentence to what holds, for example "en planet mellan dem" (a planet between them), and keep the geometric claim for those words.
  - Or give the claim a measure of fire: a turret's reach from each ship's start, against the planet's distance.

### B2 (Brist): question 4 and `0117` line 53 misdescribe what losing a crewed ship does in the one mode the game crews

- **What.**
  - `0117` line 53 says each crew member "loses a life". Question 4 asks: "What should losing a crewed mother ship score: a life each, as now, or a point to the other team?"
  - The game crews mother ships only in the team modes (`Crews.java` line 34), and Moderskeppen is played only in Strid. In every team mode, lives are `ENDLESS` (1 000 000; `TeamPlay.java` lines 42 and 211). A lost life there changes nothing.
  - `MotherShips.destroy` emits one `SimEvent.Destroyed` per crew member, booked on `by`, the one who destroyed the core (line 769). In Strid, `TeamPlay.kills` (lines 375–385) gives a point for each `Destroyed` whose `by` is a player or bot of another team.
  - So a crewed ship whose core a ship of the other team destroys gives that team two points. Strid's default limit is 3 (`DuelSetup` `DEFAULT_GOAL`).
  - I checked this by reading. No test holds the booking: S15 (`by` set to −1) passes every `*MotherShip*` test. The sim tests destroy the ship with `Command.Explode` in a duel.
- **Why it matters.** The customer is asked to choose between "a life each, as now" and "a point to the other team". The game already does the second, twice over, and the first is moot. An answer to the question as worded could leave the real rule unexamined. It also matters for play: one core destroyed can come close to deciding a match.
- **Fix.** Reword line 53 and question 4 to what Strid does now: lives are endless, and the other team scores a point per crew member when one of its ships destroys the core. Add a test of it in `TeamPlay`'s mode, or say in "Not checked" that it is untested.

### B3 (Brist): the keyboard route in "How to try it" does not work as written

- **What.**
  - `0117` line 100 says a third person can take player 3's controls in the settings "(keyboard, turn steering): they then turn the aim with their turn keys".
  - In `assets/data/settings.json` lines 42–44, player 3 has `"device" : "gamepad1"`, `"steering" : "point"` and `"keys" : { }`. Switched to the keyboard, player 3 has no key for any action. `keyFor` shows "–", and `withMissingKeys` fills in nothing, because the shipped player 3 has no keys to give. The tester has to bind at least turn left, turn right and fire, on keys that players 1 and 2 do not hold. `SettingsEditor.bind` refuses a key in use.
  - A keyboard has no choice of steering. The row "Styrsätt med handkontroll" (steering with gamepad) is closed for a keyboard (`SettingsEditor.java` line 314). A keyboard always turns, so "turn steering" is not something the tester can choose.
  - The steps also depend on seat 2 playing, though they do not say so. A place's team is its order among those who play (`GameMatch.java` line 201, `teamOf`). With seat 2 set to "ingen", seat 3 becomes the second place, on the other team, and takes Östra's helm alone. Step 3 sets seat 2 to a bot, so the steps work. But line 58 and question 7 state the rule as "seats 1 and 3" without that condition.
  - The gamepad route is right. Player 3 is on `gamepad1`, steering by pointing. Its stick sets the aim, and its A button and right bumper fire. `CrewedMotherShipGameTest` drives exactly this.
- **Why it matters.** The human check that FX_R03.13 waits on is "Två personer flyger ett moderskepp tillsammans". A tester without a gamepad follows the stated route and finds a gunner with no keys. It is the same kind of fault as part E's B3.
- **Fix.** Write the keyboard steps in full: open "Styrning, spelare 3", set Enhet to tangentbord, and bind turn left, turn right and fire to free keys. Drop "turn steering". Say in line 58 and question 7 that seats 1 and 3 share a ship when seat 2 plays.

### N1 (Notering): the camera, the outline colour and the aim line are held by no `client-core` test

- **What.** C7 (outline stays red), C8 (no aim line), C9 (the camera follows the crew member's own wreck) and C10 (no wider view aboard) each pass all `client-core` tests. With my render as the reference, the image catches C7 and C8: R8 changes 511 pixels. Nothing catches C9 or C10. The probe has one shared pane, which frames every ship and does not follow one.
  - `0117`'s "Tests" (lines 70–84) does not list `GameRenderTest`. "Not checked" (lines 86–91) does not say that the camera is untested.
- **Why it matters.** It matters little for the text. But lines 61–64 state four things the crew see, and only two of them will be held, by the image once it is installed. With split screen on, a crew member could watch an empty patch of space, and no test would notice.
- **Fix (optional).** Add one `GameViewTest` assertion that a crew member's pane centres on the mother ship, and list the image test under "Tests". Or say in "Not checked" that the camera is not held.

### N2 (Notering): six rules of `0117` fail no test when broken

- **What.**
  - **The turning gunner's direction** (S10). `oneAtTheHelm…` line 186 says the aim "turned right … a half turn in two s". After half a turn, right and left meet at the same angle, so line 187 cannot tell which way it turned. This is the route of B3's keyboard gunner.
  - **The pointing helm** (S12). The helm's turn is tested only for a keyboard (turning) helm. In the game, a seat on a gamepad steers by pointing by default, as seats 3 and 4 do.
  - **The helm without an engine** (S13). `0117` line 43 says this does not change. No crewed test loses the engine part.
  - **A crew in the state sum** (S8, S14). `aCrewedMatchRunsToTheSameStateTwice` lines 284–293 compare a match whose gunner fires with one whose gunner does not. The shots and barrels differ in any case, so the sums differ even with no crew in the sum. `0117` line 68 says the posts and the aim are in the sum.
  - **The check's "player aboard two ships"** (S9). The test level has one mother ship, so the case cannot arise.
  - **The booking of the crew's loss** (S15), in B2.
- **Why it matters.** Each is detail beside the text, and each is stated in `0117` as decided. The direction of turning and the pointing helm decide how the two posts feel at the human check.
- **Fix (optional).**
  - Assert the gunner's aim after one second (−90°).
  - Add a helm that points.
  - Compare two matches that differ only in a gunner who turns without firing.
  - Add a two-ship level to the check test.

### N3 (Notering): the second team's crew and the default seats are not tested or asked about

- **What.**
  - C5, which crews only the level's first mother ship, passes both game tests and `TeamLevelsTest`. Both game tests leave team 1 without people.
  - With the setup's default seats (people in seats 1 and 2, `DuelSetup.seats()`), Strid on Moderskeppen puts each person alone at the helm of their own team's mother ship. Neither has a ship of their own. I found this by reading `Crews` and `teamOf`; it is not tested.
  - In Strid "var för sig" (each alone; Strid may be played alone, `TeamLevelsTest` line 54), slots 0 and 1 are teams 0 and 1. They go aboard Västra and Östra, and everyone else flies alone.
  - The questions do not ask about either case. Question 1 asks only whether the crew should be chosen in the setup.
- **Why it matters.** The first match a tester is likely to start on Moderskeppen is the default one, and it is not the one "How to try it" describes.
- **Fix (optional).** Add a game test with a person on each team, and a question on the default seats and on Strid played alone.

### N4 (Notering): the description's sentence on boarding says "spelare" (players) where only people board

- **What.** `moderskeppen.json` line 78 says "lagets två första spelare går ombord … den första vid rodret, den andra vid kanonerna" (the team's first two players go aboard, the first at the helm, the second at the guns). The setup calls a bot's seat "Spelare N" too, but bots never board (`Crews.java` line 44, `botsNeverCrew…`). With a person in seat 1 and a bot in seat 3, team 0's first two players are a person and a bot, and only the person boards. `TeamLevelsTest` judges no claim on this sentence. Behaviour like it is tested for team 0 by `CrewedMotherShipGameTest`.
- **Why it matters.** It matters little, but this test exists to keep a level's description to what is true.
- **Fix (optional).** "lagets två första människor" (the team's first two people), or "de två första människorna i laget".

### N5 (Notering): the `sim` and game tests fail under each fault that removes a crew member's role

- **What.** S1–S7, S11 and C1–C4, C6 are each caught by a test that `0117` lines 72–84 name. That covers the trigger, the helm's turn and throttle, the crew out of their ships, the life, the bots, the gunner's post, the playback and the display. `0117` line 84's own planted fault holds (S1g).
- **Why it matters.** This is a record of what I checked, not a fault.
- **Fix.** None.

## Not checked

- How flying a mother ship by two plays and feels: the throttle, the one aim, the turn rate of 8°/s, the camera, and whether the outline and aim line read well. That is the W9b human check.
- A match actually played. I followed the menus by reading and through `CrewedMotherShipGameTest`.
- Whether a crewed carrier still launches its fighters, and how the other team's bots treat it (`0117` line 89).
- The picture beyond one look at `game-crew.png` (`bildgranskare`), and the interfaces (`arkitekturvakt`).
- `check`, `labb`, `soak` and the determinism suites.

## Round 2

Audited at `f02b093e` ("crew round 1: the gunner scores, crew losses said, rules tested") on 2026-12-18, in a detached scratch worktree (`rev2-krav-f`), against round 1 at `071c18a1`. The fixes are `git diff 071c18a1 f02b093e`. They are answered in "Reviews of part F" of `0117` (lines 130–137).

**Verdict: FX_R03.13 is still shown, in `sim` and in the game, and `pågår` is still right.** Round 1's B1 and B2 are closed. B3 is closed only in part: the keyboard route still leaves out one step. No Hinder. One Brist, three Notering.

### What I did

- **What I read.**
  - The whole diff in `sim`, `client-core`, `assets` and `docs`.
  - In full: the new and changed tests in `CrewedMotherShipTest`, and `0117` as it stands.
  - `Combat.slotOf` (the gunner's booking), `MotherShips.gunnerOf` and `LevelRules` lines 370–395.
  - The level's `gravityRole`, `LevelDef.GRAVITY_ROLES` and the editor's text for it.
  - `InputMapper` lines 180–184 and 520–545, and `SettingsEditor.controlRows` and `changeControls`.
- **Unfaulted runs.**
  - `./gradlew kravCheck`: `414 requirements, 273 done, 367 cited by tests`. That is the same count as round 1: no new requirement is cited.
  - FX_R03.13 is `pågår` in `krav.yaml` line 245 and in `kravspecifikation.md` line 179.
  - The `matris.md` row lists twelve tagged tests and has "–" for the human check. The twelve are:
    - nine in `CrewedMotherShipTest`;
    - two in `CrewedMotherShipGameTest`;
    - one in `GameRenderTest`.
  - The tagged tests passed:
    - `CrewedMotherShipTest`: 10 of 10, the nine tagged and the untagged `aMatchWithoutCrewsSumsAsBeforeThem`.
    - `CrewedMotherShipGameTest`: 2 of 2.
    - `TeamLevelsTest`: 2 of 2.
  - `:client-gdx:renderTest --tests '*GameRenderTest.aMotherShipFlownByTwo*'` fails only with "no reference image … game-crew.png", as expected at `f02b093e`.
    - The rendered `build/render/game-crew.png` has SHA-1 `cda9511a…`. That is byte-identical to the render in the main tree's `client-gdx/build/render/`.
    - `bild-f.md` approves it. At the time of writing, the main tree holds the `golden` commit `bf3854c2`. I did not audit that commit.
- **The reference sum, checked against the parent.** `aMatchWithoutCrewsSumsAsBeforeThem` pins `0x3f354362c124d271` and says the parent of part F gave it (`0117` line 87). I checked this as follows:
  - I took that test alone into a scratch test class.
  - I put `sim/src/main` back to `071c18a1^` (`ad56df15`) and set `CrewedMotherShipTest` aside, because it does not compile there.
  - The test passed: the parent gives the same sum.
  - I then restored everything. `git status` was clean.
- **Faults planted.** I planted one at a time with `perl` and reverted each with `git checkout`. After each I ran `:sim:test --tests '*MotherShip*'` and read the failing test names from fresh results. Three plants were first refused by Error Prone as unused code. I redid them as conditions that are never true but not constant, and those results are the ones below. `git status` is clean.

| # | Fault | Round 1 | Result at `f02b093e` |
|---|---|---|---|
| Q1 | The aim alone is left out of the state sum (`MotherShips.java` line 1017) | S8 | **Not caught** (R2-N2) |
| Q2 | Posts and aim are all left out of the state sum (lines 1015–1017) | S14 | Caught by `aCrewedMatchRunsToTheSameStateTwice` |
| Q3 | The check does not name a player aboard two ships (`LevelRules.java` line 389) | S9 | Caught by `theCheckNamesEachCrewItCannotSeat` |
| Q4 | A turning gunner's aim turns the other way (line 335) | S10 | Caught by `oneAtTheHelmFlies…` |
| Q5 | A pointing helm is not heard (line 326) | S12 | Caught by `theHelmPoints…` |
| Q6 | The helm steers with the engine part lost (line 490) | S13 | Caught by `theHelmPoints…` |
| Q7 | The crew's loss is booked on no one (line 774) | S15 | Caught by `inStridBreakingUp…` |
| Q8 | A gunner's kill is booked on no one (`Combat.java` line 867) | new | Caught by `inStridAShipTheGunnersTurrets…` |
| Q9 | A gunner's turret ignores `maxLive` (`Turrets.java` line 268) | new | Caught by `aGunnersTurretFiresNoMoreShots…` |
| Q10 | The crew come back after one step, not the respawn delay (line 770) | new | Caught by `whenItIsDestroyed…` |
| Q11 | The crew are not put where the ship was (line 772) | new | Caught by `whenItIsDestroyed…` |
| Q12 | The aim turns at the slowest turret's rate (line 335) | new | Caught by `oneAtTheHelmFlies…` |
| Q13 | Crews are summed in every match, crewed or not (line 1014) | new | Caught by `aMatchWithoutCrewsSumsAsBeforeThem` |
| Q14 | A pointing helm turns with no rate limit (lines 491–497) | new | Caught by `theHelmPoints…` |

- **Not run.** `check`, `labb`, `soak`, the determinism suites and the game. I did not replant the `client-core` faults of round 1 (C5, C7–C10), because the fixes do not touch them.

### Round 1's findings

| Round 1 | Status | Grounds |
|---|---|---|
| B1: the planet "shelters from the turrets' fire" | **Closed** | The level's description (`moderskeppen.json` line 78) now reads "Planeten i mitten står mellan skeppen som ett skydd." The claim in `TeamLevelsTest` (line 249) now judges "planeten i mitten står mellan skeppen", which its geometry shows. The words on the turrets' fire are gone. "som ett skydd" (as a shelter) is not judged (R2-N1). |
| B2: losing a crewed ship in Strid | **Closed** | `0117` lines 50, 54 and 57 and question 4 now say what Strid does. Lives are endless there. The other team scores a point per crew member. The computer's mother ship scores nothing. A crewed ship's turrets book their kills on the gunner. Each rule is held by a test (Q7, Q8). `inStridBreakingUp…` asserts [2, 0] for two crew, [1, 0] for a helm alone, and [0, 0] for the computer's ship. |
| B3: the keyboard route of "How to try it" | **Partly closed** (R2-B1) | "turn steering" is gone. Line 112 now says that seat 2 must be played. Question 8 asks about the default seats. The step of switching player 3 to the keyboard is still missing. |
| N1: camera, outline and aim line | Noted, as before | C9 and C10 are still held by no test. `0117`'s "Tests" still does not list `GameRenderTest` (R2-N3). |
| N2: six rules that fail no test | **Closed, but for one** | Q2–Q7 are now caught. The aim alone in the state sum is still not caught (Q1, R2-N2). |
| N3: the second team's crew; the default seats | Noted; question 8 added | C5 not replanted. The default-seat case at `0117` line 112 rests on reading, as in round 1. |
| N4: "spelare" for who boards | **Closed** | The description now says "lagets två första människor" (the team's first two people) and "Botarna och de andra flyger egna skepp" (the bots and the others fly ships of their own). |
| N5 | Record only | — |

### The tags

The four new tagged tests are all in `CrewedMotherShipTest`.

| Test | Judgement |
|---|---|
| `theHelmPointsAtItsClasssRateThrottlesAndBrakesAndSteersNothingWithoutAnEngine` | Right. It is "en som styr" (one who steers), for a pointing helm and an engine lost. Q5, Q6 and Q14 are caught. |
| `aGunnersTurretFiresNoMoreShotsAtOnceThanItsWeaponAllows` | Acceptable. It is a limit on "sköter vapnen" (handles the weapons). Q9 is caught. |
| `inStridAShipTheGunnersTurretsDestroyScoresForTheGunnersTeam` | Acceptable. It shows that the gunner's weapons count as the gunner's, which is the builder's choice (`0117` line 50). Q8 is caught. |
| `inStridBreakingUpACrewedMotherShipScoresAPointForEachOfItsCrew` | Acceptable, as `whenItIsDestroyed…` was in round 1. It shows what becomes of the two, which is the builder's choice. Q7 is caught. |
| `aMatchWithoutCrewsSumsAsBeforeThem` (untagged) | Right to leave untagged. It guards against a regression and does not show the requirement. |

The eight tags of round 1 are unchanged, and my round 1 judgements of them stand. No test is tagged in advance, and none shows a requirement other than the one it names.

### `0117`'s new claims

| Claim (`0117` line) | Holds? |
|---|---|
| A crewed ship's turrets book on the gunner and score in Strid; the computer's turrets book on no one (50) | The gunner's part is tested (Q8). For the computer's turrets, the test asserts only [0, 0] in a match where those turrets need not have destroyed anyone. That is not a test of it. |
| The crew lose a life where lives count; in Strid, a point each to the other team; the computer's ship scores nothing (54, 57) | Yes, tested (Q7, and `whenItIsDestroyed…`) |
| Put at the ship's centre; back after the usual wait (55) | Yes, tested (Q10, Q11) |
| A recording works the crews out again from its header (59) | Yes. C3 was caught in round 1, and `DuelRecording` is unchanged in behaviour. |
| **"Crews add their posts and the aim to the state sum"** (73) | The posts are tested (Q2). **The aim is not** (Q1, R2-N2). "Only in a match that has one" is tested (Q13). |
| "Tests" (77–94), including "each rule … the flight lab planted against in round 1 fails a test" (94) | Each listed test exists, is tagged as stated, and passes. Each of the flight lab's round 1 plants that I replanted (Q2–Q14) now fails a test. The reference sum is the parent's (checked above). |
| "How to try it" (105–112) | The gamepad route holds. **The keyboard route lacks a step** (R2-B1). Line 112 matches `teamOf` and `Crews` as I read them in round 1. No test holds it. |
| "Reviews of part F" (130–137) | The answers to `krav-f` match the diff, with two exceptions. "B3 … Answered" is only partly so (R2-B1). "N2: answered" leaves out the aim in the sum (R2-N2). |

### Is `pågår` right?

Yes. Every part of the text is shown by tests that fail when the part is removed. `0117` line 128 holds the requirement until the W9b human check, "Två personer flyger ett moderskepp tillsammans" (two people fly a mother ship together), as the plan asks.

Before `klar`:

1. The `golden` commit for `game-crew.png`.
2. R2-B1 fixed, so that a tester without a gamepad can follow the steps.
3. The customer's signed human check and answers to questions 1–9.

### Findings

No Hinder. One Brist, three Notering.

#### R2-B1 (Brist): the keyboard route still leaves out switching player 3 to the keyboard

- **What.**
  - `0117` line 110 says: "Without a gamepad, give player 3 keys of their own in the settings, for turn left, turn right and fire: they then turn the aim with the turn keys."
  - Player 3 ships on `gamepad1` (`assets/data/settings.json` lines 42–44).
  - While a player's device is a gamepad, the key rows of "Styrning, spelare 3" are closed. `SettingsEditor.controlRows` gives them `enabled = keyboard` (line 321), and shows the gamepad's controls there instead of keys.
  - `InputMapper` also ignores the keys of a player whose device is not `keyboard` (line 182).
  - So the step as written cannot be done. The tester must first set the row "Enhet" (device) to "tangentbord" (keyboard). With that one step added, the rest is right:
    - a keyboard always turns (`InputMapper` lines 543–546);
    - the turn direction is now held (Q4);
    - `SettingsEditor.bind` takes any key that players 1 and 2 do not hold.
- **Why it matters.** This is the route to the human check that FX_R03.13 waits on, for a tester without a gamepad. Round 1's B3 asked for this exact step.
- **Fix.** On line 110, say "set Enhet for player 3 to tangentbord, then bind turn left, turn right and fire to free keys".

#### R2-N1 (Notering): "som ett skydd" is the level's label, not a fact any test judges

- **What.**
  - The new sentence is "Planeten i mitten står mellan skeppen som ett skydd" (the planet in the middle stands between the ships as a shelter). The claim judges only "står mellan skeppen" (stands between the ships).
  - "som ett skydd" rests on the file's `"gravityRole": "shelter"` (line 86). That is a label from a fixed list (`LevelDef` line 209), which the editor shows as "skydd" (shelter). It is not a property the simulation acts on.
  - From where the ships start, nothing reaches the planet, as round 1's B1 showed.
- **Why it matters.** It matters little. The sentence no longer names the turrets' fire, and other levels with the role "shelter" use the word the same way. A tester may still read it as a promise.
- **Fix (optional).** Drop "som ett skydd", or leave it as the level's stated intent.

#### R2-N2 (Notering): the aim alone is not held in the state sum

- **What.**
  - Q1 removes `aim[m]` from `MotherShips.hash` (line 1017), and every `*MotherShip*` test passes.
  - The new part of `aCrewedMatchRunsToTheSameStateTwice` swaps the posts with equal aims, so it holds the posts only.
  - `0117` line 73 says the aim is in the sum. "Tests" line 84 claims only the posts, which is accurate.
  - "Reviews of part F" line 137 calls round 1's N2 answered, and that N2 included this (S8).
- **Why it matters.** An aim left out of the sum would let two replays drift apart unseen in a gunner's aim, until a shot shows it. Q2 shows the sum check works for the posts.
- **Fix (optional).** Compare two matches whose gunner turns the aim without firing, and leaves everything else equal. Or say in "Not checked" that the aim in the sum is not held.

#### R2-N3 (Notering): round 1's N1 and N3 remain as noted

- The camera aboard (C9, C10) and the second team's crew (C5) are still held by no test.
- `0117`'s "Tests" still does not list `GameRenderTest.aMotherShipFlownByTwo…`, although it is tagged FX_R03.13 and is in the matrix.
- These are recorded as noted in `0117` line 137. I agree that they do not touch the verdict.

### Not checked

- The `golden` commit `bf3854c2` and the working-tree changes in the main tree after `f02b093e`.
- How flying by two feels (the W9b human check), a match actually played, `check`, `labb`, `soak` and the determinism suites.
- The interfaces and Javadoc of `SimEvent.Destroyed` and `Simulations.check` beyond reading them (`arkitekturvakt`).
