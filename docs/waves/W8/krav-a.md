# W8 gate, the requirements audit, part A

Auditor: `kravrevisor`, 2026-12-09. Audited at `a67ae68` (the tip of `w8`), in a worktree of its own, detached at that commit. Part B, on the other W8 requirements, is another auditor's.

**Scope (set by the caller):**
- Set done in W8: FX_R03.04, FX_R03.12, FX_R04.30, FX_R06.04, FX_R06.04.02, .03, .04, .05, .11, .12, FX_R07.03.17, FX_R07.12, FX_R08.04, FX_R12.08 and FX_R09.12.
- From W7, set done in W8: FX_R09.01.03.
- Done before W8 and listed in W8: FX_R03.10.
- In progress: FX_R07.03, the parent.
- Planned: FX_R03.13, FX_R03.14, FX_R06.11, FX_R06.12, FX_R07.03.15 and FX_R07.07.
- The plan's automatic proof in this part: the class duels within 35–65 %, and the camera framing a mother ship within fighting distance.

Nothing was written in the worktree but this report. Every planted fault was put back with `git checkout` of its files, and `git status --short` was empty after each run.

**The verdict in a line:** no obstacle; three defects.
- **D1.** FX_R06.04.11: the jump going "along the nose" is shown only with the nose along +x. A jump that always goes along +x passes every test I ran, the slow class balance included.
- **D2.** FX_R06.04.05: "draws much energy" is asserted only on a copy of the laser in `TestWorlds`. The shipped laser can cost what a cannon shot costs (4 in place of 50) and every test passes, the slow balance included.
- **D3.** FX_R07.03.17: the mother ship's behaviour `hunt` has no test. A hunting mother ship that flees passes every test. `hunt` is one of the three behaviours the format and the editor offer.

The other fourteen requirements are shown. Of 29 faults I planted:
- 19 were caught by the module tests that `quick` runs;
- 4 more were caught only by the slow `ClassBalanceTest` (in `check`);
- 6 passed every test I ran.

## What was checked, and what was not

- **Run by me, at `a67ae68`:**
  - `./gradlew quick`: `BUILD SUCCESSFUL` in 3 min 47 s on a loaded machine. Its line: `kravCheck: 409 requirements, 251 done, 332 cited by tests`. `:lab:test`, `:client-core:test` and `:archtest:test` ran; the other test tasks came from the build cache for the same sources.
  - `./gradlew :ai:slowTest --tests '*ClassBalanceTest' --rerun`: passed. The test took 52 s; its report `ai/build/bots/klasser.md` is in section 4.
  - **29 faults planted**, in nine runs, each with `--rerun`. A run with several faults put each in a different place, aimed at a different test. A failure was assigned to a fault by the test's name and message. Where two faults could have touched the same test, I ran one of them again alone (F18 in run 4, F29 in run 9). Section 9 lists every fault.
  - Before the long runs, `df -h /System/Volumes/Data` showed 6.8 GB free, then 4.6 GB.
- **Read by me:**
  - the texts of every requirement in scope in `docs/krav/krav.yaml`, and the W8 section of `docs/krav/matris.md`;
  - in the specification: chapter 3's class table, chapter 6's weapon table, chapter 7's object table, and chapter 21;
  - the plan's W8 section (`docs/genomforandeplan.md:320`);
  - `0080`, `0084` and `0086` in full; the W8 rows of `docs/arkitektur/granssnitt.md`; the README's "Det här fungerar";
  - `docs/waves/W7/krav-runda-4.md`, for the form;
  - **tests, in full:** `ClassValuesTest`, `ClassBalanceTest`, `ClassesGameTest`, `ShipsAndWeaponsFormatTest`, `NewWeaponsTest`, `JumpAndPulseTest`, `DuelBotKitTest`, `MotherShipTest`, `MotherShipFormatTest`, `MotherShipCameraTest`, `MotherShipEditorTest`, `BelagringenTest`, `AtmosphereTest` and `MissionTogetherTest`;
  - **tests, in part:** `MissionPlayersTest` (whole, the last third by its assertions), `PickupTest`'s three FX_R03.10 tests, `ObjectMarksTest`'s two, and `LabTest`'s three scene tests;
  - **production code, in part:** `Abilities`, `Combat` (fire, beam, seek, a shot's blast), `MotherShips` (absorb, lose, move, addPull), `Turrets.step`, `Bodies.air`, `World`'s drag, `Ships.change` and `wearOff`, `MissionRules`, `AutoZoom`, `GameView`'s zoom call, `DuelSetup.shipOf`, `DuelRecording.playMission`, `GameData`'s lists, `LevelChecks.motherShips` and `Editor`'s path release;
  - the shipped data files of the four classes, the carrier and the weapons.
- **Not run:**
  - `check` as a whole, the render tests, `labb`, the soak and the ladder;
  - `:client-core:slowTest`, the forty-seed mission chaos run;
  - the slow balance with F13, F14 or F17 in place;
  - a window, sound or feel.
- **Not checked:** the W7 tests that cite FX_R09.01.03 (`MissionGameTest`, `MissionMatchTest`, `MissionFormatTest`), beyond their names. W7's rounds audited them.
- **Assumed, not seen:** what each passed fault would do in the window is told from the code.

## 1. The verdicts

| ID | Status | Verdict | Faults (section 9) |
|---|---|---|---|
| FX_R03.04 | klar | shown | F19, F20 caught; the balance passed (section 4) |
| FX_R03.10 | klar | shown | F06 caught |
| FX_R03.12 | klar | shown | F07 caught |
| FX_R04.30 | klar | shown | F05 caught |
| FX_R06.04 | klar | **partly shown**, through .05 and .11 (D1, D2) | F26 caught |
| FX_R06.04.02 | klar | shown (notes 1, 2) | F01, F15 caught; F25 caught only by the slow balance; F13 passed |
| FX_R06.04.03 | klar | shown (note 1) | F11 caught; F16, F27 caught only by the slow balance |
| FX_R06.04.04 | klar | shown | F02 caught |
| FX_R06.04.05 | klar | **partly shown (D2)** | F03 caught; F18 caught only by the slow balance; F28, F29 passed everything |
| FX_R06.04.11 | klar | **partly shown (D1)** | F12 passed everything |
| FX_R06.04.12 | klar | shown | F04 caught |
| FX_R07.03.17 | klar | **partly shown (D3)** | F23, F24 caught; F14 passed |
| FX_R07.12 | klar | shown | F09 caught |
| FX_R08.04 | klar | shown (note 3) | F21 caught; F17 passed |
| FX_R12.08 | klar | shown | F08 caught |
| FX_R09.12 | klar | shown (note 7) | F10, F22 caught |
| FX_R09.01.03 | klar | shown | F10, F22 caught; W7's tests as audited there |
| FX_R07.03 | pågår | the status is right (section 5) | – |
| FX_R03.13, FX_R03.14, FX_R06.11, FX_R06.12, FX_R07.03.15, FX_R07.07 | planerad | no test tagged; no doc claims them (section 6) | – |

No requirement in scope has a `manuell:` line, and none needs one for its text: each is logic. What only a person can judge is listed in `0080`, `0084` and `0086` ("What only a person can judge"). It belongs in the gate's human check ("Fyra personer spelar varje läge").

`krav.yaml` changed nothing but statuses for these IDs since the W7 base `ee4ac97`, as `git diff ee4ac97 HEAD -- docs/krav/krav.yaml` shows. No text changed under a test that cites it.

## 2. The requirements, clause by clause

### FX_R03.04: "Spelet ska ha minst klasserna Scout, Fighter, Bomber och Defender som spelbara. Mellan två klasser ska acceleration eller rotationsfart skilja minst 25 %."

**Clauses and evidence:**
1. **The four classes are playable.**
   - `ClassesGameTest` offers every class with every piece of equipment from the start, and starts a duel in each with its own radius and weapon line.
   - It flies a Bomber, fires a rocket, records the match and plays it back.
   - `ClassBalanceTest` flies all four in 240 bot duels.
2. **Between every two classes, acceleration or turn rate differs by 25 %.** `ClassValuesTest` reads the shipped files. It checks all six pairs, and the Fighter's 200 e/s² and 300 °/s.

**Faults:**
- F19, the Scout's engine at 1 500, failed `ClassValuesTest` (Scout and Fighter at 9 % and 17 %).
- F20, player 1 always given the Fighter whatever the menu says, failed `ClassesGameTest` ×3, `TeamClassesGameTest` ×2 and `TextWalkTest`.

**Verdict: shown.** The data departs from chapter 3's table; `0080` records it (section 8).

### FX_R03.10: "Plock i världen ska kunna ändra skeppets massa eller storlek tillfälligt (lättare, tyngre, mindre, större), med synlig förändring av skeppet."

**Evidence:**
- `PickupTest` shows heavier and larger, lighter and smaller, that the change ends after its time, and growing only where the circle fits.
- `ObjectMarksTest` draws each change: larger with a second outline, smaller with a faint halo.

**Fault:** F06, the size not restored when the change wears off (`Ships.java:305`), failed `PickupTest.aChangeOfMassAndSizeLastsItsTimeAndThenTheShipIsAsItWas`.

**Verdict: shown.**

### FX_R03.12: "Moderskepp ska bestå av delar (skrovsektioner, kanontorn, sköldgenerator, motor, kärna) med eget skrov, som kan förstöras var för sig."

**Evidence:**
- `MotherShipFormatTest.theShippedMotherShipIsAClassOfPartsWithExactlyOneCore` shows the shipped carrier has a part of each kind and exactly one core.
- `MotherShipTest` destroys the bow section with the other parts whole. It destroys the generator, and then the core with the rest, in another test, and the engine and the hangar by blasts.
- `BelagringenTest` destroys the generator, a turret, the engine and the core in order.

**Fault:** F07, a hull section's loss breaking up the whole ship (`MotherShips.java:341`), failed `MotherShipTest.itsPartsAreHitAndDestroyedOneByOne…` ("the core takes nothing…": 0).

**Verdict: shown.**

### FX_R04.30: "Kroppar ska kunna ha en atmosfär: ett skal med motstånd som bromsar."

**Evidence:**
- The format reads, writes and checks the field.
- The simulation slows a stone, a ship, a shot and a cargo in the shell, and nothing beyond its top. The air goes round with its body.
- The predicted path follows the air, and the view tells the shell.
- The editor gives a body air and scales it; the scene draws the shell.
- The lab measures the shell (`AtmosphereTest`, `AtmosphereFormatTest`, `AtmosphereEditorTest`, `TransformTest`, `AtmosphereSceneTest`, `LabTest`).

**Fault:** F05, the shell's top counted from the centre instead of the surface (`Bodies.java:88`), failed `AtmosphereTest` ×2.

**Verdict: shown.** No shipped level has air (`0086` says so).

### FX_R06.04.02: "Spridare ska finnas: Flera skott i solfjäder, kort räckvidd."

**Evidence:**
- `NewWeaponsTest` checks five shots on one press, at −20°, −10°, 0°, 10° and 20°, with the energy taken once. The shots are gone after their life, and several hit at close range.
- The range (≤ a quarter of the cannon's) is asserted on `TestWorlds.spreader()`, a copy.
- `DuelBotKitTest` has the Scout's bot fire only within the fan's reach.

**Faults:**
- F01, the fan half as wide, failed `NewWeaponsTest`.
- F15, the shipped spreader's life 4.0, so a reach of 1 800 e like the cannon's, failed only incidentally (note 1).
- F25, the fan centred on +x whatever the nose, passed `sim` and `ai` and was caught only by the slow balance (Scout 15 %, 2.5 %, 2.5 %).
- F13 passed (note 2).

**Verdict: shown** (notes 1 and 2).

### FX_R06.04.03: "Raket ska finnas: Ostyrd, tung, exploderar med liten tryckvåg."

**Evidence:**
- `NewWeaponsTest` shows the rocket keeps its line past a target 40 e aside, and explodes where it hits with its own impulse and reach.
- It pushes the target more than 20 e/s.
- "Heavy" (≥ 10 × the cannon's shot) and "small wave" (< the bomb's) are asserted on the copy `TestWorlds.rocket()`. That copy has already drifted: its damage is 25 (`TestWorlds.java:656`), the shipped file's 27 (`rocket.json:8`).

**Faults:**
- F11, every blast reaching four times as far, failed `NewWeaponsTest`.
- F16, the shipped rocket at a tenth of its mass with a reach of 1 000, and F27, the shipped rocket at mass 0.1, passed every module test. Only the slow balance caught them (the Bomber at 85 % to 0 %, and at 94 % to 5 %).

**Verdict: shown** (note 1).

### FX_R06.04.04: "Målsökande missil ska finnas: Svänger mot målet med begränsad rotationsfart; faller i gravitation och kan luras runt en kropp."

**Evidence:**
- `NewWeaponsTest` checks the turn at most `turnRate` × step, step by step, and the hit.
- It shows the fall in a pull of 50 e/s² with no one in sight, and that a body between the missile and its target stops the turn.
- The lab's scene `vapen-w8`, with the shipped missile, holds that it does not turn while a planet hides the target.

**Fault:** F02, the turn ten times as fast, failed `NewWeaponsTest`.

**Verdict: shown.**

### FX_R06.04.05: "Laser ska finnas: Träffar direkt, drar mycket energi, lång laddtid. Böjs inte av gravitation."

**Evidence:**
- `NewWeaponsTest` shows the hit in the step it is fired, a straight beam across a pull of 200 e/s², the stop at a wall and the range.
- "Much energy" (≥ 10 × the cannon's cost) and "long charge" (≥ 10 × its interval) are asserted on the copy `TestWorlds.laser()` (`NewWeaponsTest.java:265`–`:270`).
- `DuelBotKitTest` and the lab use the shipped laser, but assert neither.

**Faults:**
- F03, the beam taking no energy, failed `NewWeaponsTest`.
- F18, the shipped laser at 4 energy and six a second, passed every module test. Only the slow balance caught it.
- F28, the shipped laser at 20 energy, and **F29, at 4, the cannon's cost**, passed every module test and the slow balance. The balance table was the same as without the fault: in the bot duels the laser's energy is never what limits it (D2).

**Verdict: partly shown (D2).**

### FX_R06.04.11: "Hopp ska finnas: Flyttar skeppet en kort sträcka i nosens riktning, lång laddtid."

**Evidence:**
- `JumpAndPulseTest` shows 120 e at once, a charge of 6 s, the stop short of a wall, and no jump against one.
- In every test the ship's nose points along +x: `JumpAndPulseTest.java:70`, `:113` and `:125` (heading 0); `DuelBotKitTest.aBotJumpsTowardAFarTargetItsNoseIsOn` (heading 0, target along +x).

**Fault:** F12, the jump along +x whatever the nose (`Abilities.java:148`–`:149`), passed `sim`, `ai`, `lab`, `client-core`, `format`, `editor-core` and `session`, and the slow balance, where every bot flies the afterburner.

**Verdict: partly shown (D1).**

### FX_R06.04.12: "Sköldstöt ska finnas: Tömmer skölden i en liten tryckvåg runt skeppet."

**Evidence:**
- `JumpAndPulseTest` shows the shield at 0, a wave of 15 per point with a reach of 160 at the ship, and the other ship thrown and hurt. The own ship is not pushed or hurt, and an empty shield sends nothing.
- `DuelBotKitTest` has the bot pulse near a target and not far from one.

**Fault:** F04, the shield kept after the pulse, failed `JumpAndPulseTest`.

**Verdict: shown.**

### FX_R06.04: "Vapnen och förmågorna i tabellen ska finnas, i de milstolpar som anges."

All twelve rows of chapter 6's table are `klar`, each by its wave. Its own tests show every weapon file is the game's (`ShipsAndWeaponsFormatTest`), and that the four classes carry all of them but the shrapnel (`ClassesGameTest`).

**Fault:** F26, the missile left out of the game's weapons (`GameData.NEW_WEAPONS`), failed `ClassesGameTest` ×3 and `TeamClassesGameTest` ×4: after Enter, the setup's row `skepp och utrustning` is not on the screen (`GameSessionTest.java:150`). I did not trace why.

**Verdict: partly shown**, as far as its rows .05 and .11 are. No defect of its own.

### FX_R07.03.17: "Föremålet moderskepp ska finnas: stort skepp i delar. Egenskaper: delar, vapen, beteende."

**Evidence:**
- **The level object:** read, written, checked and named in a mission (`MotherShipFormatTest`); placed, changed and saved in the editor (`MotherShipEditorTest`); refused by the simulation's check when it cannot play (`MotherShipTest.theCheckRefusesAMotherShipItCannotPlay`).
- **Parts and weapons:** as FX_R03.12 and FX_R12.08.
- **Behaviour:** `guard` and `path` are flown in `MotherShipTest`, `MotherShipCameraTest`, `BelagringenTest` and the lab.
- **`hunt` is flown by no test.** `MotherShipDef.HUNT` appears in no test of `sim`, `lab`, `ai`, `client-core` or `editor-core`. The only `"hunt"` in `MotherShipTest` is the launched fighter's.

**Faults:**
- F23, a team of −1 accepted, failed `MotherShipFormatTest`.
- F24, the path kept when the behaviour becomes `hunt`, failed `MotherShipEditorTest`.
- F14, a hunting mother ship turning away from its target (`MotherShips.java:384`, `atan2(-dy, -dx)`), passed every module test.

**Verdict: partly shown (D3).**

### FX_R07.12: "Stora skepp ska kunna ha en egen svag gravitation."

**Evidence:** `MotherShipTest.aMotherShipPullsWeaklyNearItAndNotBeyondItsRange` checks 6 e/s² at the radius, 1.5 at twice it, none beyond the range, and none for a class without a pull.

**Fault:** F09, the pull reaching twice its range, failed it.

**Verdict: shown.** The shipped carrier pulls 6 e/s², 3 % of a Fighter's acceleration.

### FX_R08.04: "När ett fiendeskepp som är minst fem gånger längre än det egna är inom stridsavstånd ska kameran zooma ut så att hela det skeppet syns."

**Evidence:** `MotherShipCameraTest`, with the shipped carrier, works on `AutoZoom.wanted` directly:
- from three sides within 1 200 e, every part and the whole circle are framed;
- beyond that distance, for the own team, and for a ship not five times longer, the view stays open;
- the camera holds a quarter farther out.

**Faults:**
- F21, three lengths instead of five, failed `onlyALargeEnemyShipWithinFightingDistanceCounts`.
- F17, the game's camera given the slot number for the team (`GameView.java:399`), passed (note 3).

**Verdict: shown**, with note 3 on the game's wiring.

### FX_R12.08: "Ett moderskepp ska röra sig trögt, låta tornen sikta var för sig, kunna släppa jaktskepp, och ändra beteende när delar slås ut."

**Evidence:**
- **Sluggish:** acceleration, turn and top speed are bounded step by step (`itMovesSluggishly…`) and in the lab.
- **Turrets one by one:** two turrets aim at and hit two ships at once.
- **Fighters:** launched into its own slots after a launch's time, and none once the hangar is lost.
- **Parts knocked out:** the generator's loss drops the shield for good and opens the core; the engine's stops the ship and its turning; the hangar's stops launches; the core's breaks the ship up.
- **The rest:** it stops short of a body, and a match with it plays the same twice. `BelagringenTest` covers the order and the shortcut.

**Fault:** F08, the top speed four times as high, failed `itMovesSluggishly…` (100 e/s), and `aShipComesBackAtAnotherStartPoint…`.

**Verdict: shown.** A turret's loss silencing that turret is the level turret's code (`Turrets.java:226`), held by W6's `TurretTest`; no mother-ship test holds it.

### FX_R09.12: "Uppdrag ska kunna spelas av 2–4 spelare tillsammans." and FX_R09.01.03: "Läget Uppdrag ska finnas (1, senare 2–4 tillsammans) …"

**Evidence:**
- `MissionPlayersTest`:
  - the check takes one to four on a level of four start points, and refuses five, two on a level of one start point, another team, and other lives;
  - a goal is reached by player 2 of 3;
  - each player has its own lives;
  - fuel and damage are summed, and a star's limits are times the players;
  - a pickup is the team's, but brought home only by its holder;
  - a trigger is set off by player 2, and a checkpoint brings player 2 back.
- `MissionTogetherTest`:
  - Samlaren is won from the menu by two scripted pilots, each with its own seat's keys;
  - each has a block of the display, and the recording has two slot words and plays back;
  - the setup offers Övningen to one player only and Samlaren to one to four;
  - recordings of two on Övningen and of five are refused.

**Faults:**
- F10, the team check weakened to `<`, failed `MissionPlayersTest`.
- F22, the playback reading one player only, failed `MissionTogetherTest` ×2.

**Verdict: shown, both** (note 7).

## 3. FX_R07.03, the parent: what is built and what is missing

It stays `pågår`, rightly. Of its eighteen rows (chapter 7's table), by the matrix at `a67ae68`:

- **Done (11):**
  - .02 star, .03 gravity point, .04 asteroid, .06 door, .07 turret, .08 pad, .10 gate, .12 cargo and .14 container, from W4 to W7;
  - .13 flag, ball, crystal (W8, part B's);
  - .17 mother ship (W8).
- **In progress (5), all from earlier waves:**
  - **.01 planet and moon (W1):** its last named remainder, the atmosphere, is FX_R04.30, now done. No test cites .01 (note 9).
  - **.05 wall (W1):** destructible walls missing (`0053`), which is FX_R07.07.
  - **.09 zone (W5):** `0054` said "until triggers come in W7". I found no later note that says what is still missing.
  - **.11 pickup (W6):** "vapen" read as rounds; the question is in `0062:59`.
  - **.16 start point (W1):** a W8 test now cites it (`TeamModesTest.inTwoTeamsEachShipStartsAndComesBackAtAStartPointOfItsTeam`). I found no note on what is still missing.
- **Planned (2):**
  - .15 wormhole (W8, Kan): not built, with no note saying why (note 8);
  - .18 decor (W9).

So in W8 the parent cannot be done: .15 is unbuilt, .18 belongs to W9, and five rows of earlier waves are open.

## 4. The plan's automatic proof in this part

**The class duels within 35–65 %.** `ClassBalanceTest`, run once at `a67ae68`, passed in 52 s. Its report, `ai/build/bots/klasser.md`:

| A | B | Matches | A won | B won | Drawn | At the limit | A's share |
|---|---|---|---|---|---|---|---|
| scout | fighter | 40 | 15 | 19 | 6 | 11 | 45.0 % |
| scout | bomber | 40 | 16 | 19 | 5 | 7 | 46.3 % |
| scout | defender | 40 | 17 | 20 | 3 | 7 | 46.3 % |
| fighter | bomber | 40 | 14 | 18 | 8 | 16 | 45.0 % |
| fighter | defender | 40 | 22 | 14 | 4 | 8 | 60.0 % |
| bomber | defender | 40 | 18 | 17 | 5 | 11 | 51.2 % |

This is `0080`'s table, row for row. The test fails when it should: with F25, F16 + F18, and F27 in place, it failed (section 9).

Limits, as `0080` itself says:
- every bot flies the afterburner, so the jump, the brake and the pulse are not in the balance;
- the bots do not use the Scout's agility;
- with 40 matches a share's standard error is about 8 points.

**The camera framing a mother ship within fighting distance:** `MotherShipCameraTest`, in `quick`, passed. It holds `AutoZoom`; the game's call to it is note 3.

## 5. The planned requirements

- **No premature tags.** None of FX_R03.13, FX_R03.14, FX_R06.11, FX_R06.12, FX_R07.03.15 or FX_R07.07 is cited by a test (the matrix, and a search of the sources).
- **No claims.** No doc claims any of them built. They are named only in:
  - `0080` (FX_R06.12 not built, and why);
  - `0084` (FX_R03.13 not built, and why);
  - `0086` (FX_R06.12 looked at again);
  - `docs/krav/audit-2026-12-01`;
  - `docs/waves/W8/arkitektur-merge.md:124`.

## 6. Data and code against chapters 3, 6 and 21

- **The four classes:** `0080` gives the table's value in brackets wherever the data leaves it:
  - Bomber acceleration 151 (140); Defender 133 (100);
  - hulls and shields of the Scout, the Bomber and the Defender;
  - the Defender's radius 9.5 (11).
  - Masses are tenths and shields halves, as stated. The turn rates are the table's.
  - Question 1 of `0080` puts the departures to the customer.
- **The weapons:**
  - the spreader's reach is 450 e, a quarter of the cannon's 1 800;
  - the rocket is 10 × the cannon's shot mass, its wave 120 against the bomb's 250 (chapter 21's small wave is 300);
  - the laser costs 50 against the cannon's 4, every 2 s against every 1/6 s;
  - the missile turns 120 °/s and falls by its gravity factor 1;
  - the jump goes 120 e and charges for 6 s; the pulse gives 15 per point of shield over 160 e.
  - Each matches the text. None is held on the shipped file by a test (D2, note 1).
- **The mother ship against chapter 3's row "Moderskepp":** see note 4.

## 7. The documents

- **README:** "Det här fungerar" has no W8 row yet, so it claims nothing of this part.
- **`granssnitt.md`:** its W8 rows describe interfaces and point at `0080`, `0084` and `0086`. They claim no more than those.
- **`0080`:** its claims about the four classes, the balance table, the weapons and the duel bot match what I ran and read, with one exception: TestWorlds' rocket "as it ships" is not as it ships (note 1).
- **`0084`:**
  - "`hunt`, it turns toward the nearest ship of another team within its sight and closes to its standoff" has no test (D3).
  - "turrets of the spreader" fire one shot, not a fan, which it does not say (note 5).
  - It does not mention chapter 3's row (note 4).
  - Its 13 planted faults were not repeated. F07 to F09, F14, F17, F21, F23 and F24 are new faults in the same code.
- **`0086`:** its claims about atmospheres and missions for several players match the tests I read.

## Findings

### Obstacle

None. Every requirement in scope that is `klar` has tests that hold most of it. Each defect below is one clause, of three requirements and one parent, held by no test.

### Defect

**D1. FX_R06.04.11: the jump "in the nose's direction" is shown only with the nose along +x.**
- **What.** Every test of the jump starts the ship at heading 0, and the bot's test places its target along +x.
- **Where.**
  - `JumpAndPulseTest.java:70`, `:113`, `:125`; `DuelBotKitTest.aBotJumpsTowardAFarTargetItsNoseIsOn`.
  - With F12 planted (`Abilities.java:148`–`:149`, `cos(0 * heading)`, `sin(0 * heading)`), every module test passed: `format`, `sim`, `ai`, `lab`, `editor-core`, `session`, `client-core`. The slow balance passed too, where no bot carries the jump.
- **Why it matters.**
  - In the game every jump would go to the right of the screen, whatever way the ship faces.
  - Every class offers the jump from the start (`ClassesGameTest`).
  - The requirement's own words are "i nosens riktning".
- **Missing.** In `JumpAndPulseTest`, a jump with the nose at another heading (say 120°), with the landing point checked along it.
- **By rule 1**, FX_R06.04.11 should be `pågår` until then, or the assertion added before the gate report.

**D2. FX_R06.04.05: "drar mycket energi" holds for a copy of the laser, not for the laser the game ships.**
- **What.** `NewWeaponsTest` asserts the laser's cost (≥ 10 × the cannon's) and its charge (≥ 10 × the cannon's interval) on `TestWorlds.laser()` (`NewWeaponsTest.java:265`–`:270`). That is a copy in the test code. Nothing compares it with `assets/data/weapons/laser.json`. `ShipsAndWeaponsFormatTest` only asks that the shipped laser fires a beam.
- **Where.** With F29 planted (`laser.json:12`, `energyCost` 50 → 4, the cannon's), every module test passed, and so did the slow balance, with the very same table. F28 (20) did the same. In the bot duels the Defender's 200 energy and 30 a second never run short at one beam every 2 s, so the cost changes nothing the balance sees.
- **Why it matters.**
  - The shipped laser could cost as little as a cannon shot, the clause broken in the game, and no test would see it.
  - The copies are already drifting: `TestWorlds.rocket()` says "as it ships" with damage 25 (`TestWorlds.java:647`, `:656`), while `rocket.json:8` ships 27.
  - The same holds for the rocket's weight and wave and the spreader's reach, which only the slow balance or incidental tests hold today (note 1).
- **Missing.** One of:
  - a test that reads the shipped `laser.json`, `rocket.json` and `spreader.json` and asserts the qualities `NewWeaponsTest` asserts on the copies (in `format` or `ai`, which read `../assets`);
  - a test that the `TestWorlds` copies equal the shipped files, so the sim tests' assertions carry over.
- **By rule 1**, FX_R06.04.05 should be `pågår` until then.

**D3. FX_R07.03.17: the mother ship's behaviour `hunt` has no test.**
- **What.**
  - The format, the editor and the simulation offer three behaviours (`MotherShipDef.BEHAVIOURS`, `MotherShipDef.java:43`). `0084` and `granssnitt.md` describe `hunt`.
  - No test flies a mother ship with `hunt`. `guard` and `path` are flown, and the editor test only sets `hunt` to see the path let go.
- **Where.** With F14 planted (`MotherShips.java:384`, the hunter turning away from its target), every module test passed.
- **Why it matters.**
  - The requirement names "beteende" as a property, and `hunt` is one of the values a builder can choose.
  - A mother ship that flees, or never closes to its standoff, would go unseen. `MotherShips.move`'s `HUNT` branch (`:379`–`:387`) and its standoff braking are reached by no test.
  - No shipped level uses `hunt`, so it is the builder who would meet it.
- **Missing.** In `MotherShipTest`, a mother ship with `hunt` and a ship of another team within its sight: it turns toward the ship and stops near its standoff. With no ship in sight, it stays.
- **Alternative.** Offer only `guard` and `path` until it has a test.
- **By rule 1**, FX_R07.03.17 should be `pågår` until one of the two is done.

### Note

1. **The other W8 weapons' qualities on the shipped files are held only indirectly.**
   - **Spreader reach.** F15, a reach as long as the cannon's, failed:
     - `DuelBotKitTest.aScoutFiresItsSpreaderOnlyWithinTheFansShortReach`, only because the bot could not close 1 000 e in the test's 4 s;
     - `BelagringenTest` ×2, `ShippedMissionsTest` and `ShippedMissionChaosTest`, because Härskaren's turrets fire the spreader and its pilot stands 700 e off.

     No test asserts the shipped reach.
   - **Rocket.** F16 and F27, a light rocket, passed `quick`'s modules and were caught only by the slow balance (FX_R03.04).
   - **Spreader fan.** F25, the fan fixed along +x, was caught only by the slow balance.

   Each is held, but by tests of other requirements or in `check` only. The fix for D2 covers them.
2. **An assertion that never bites.** `NewWeaponsTest.java:126`–`:129` says "Three volleys of five fit under its fifteen in the air; a fourth waits for room". The test fires for 60 steps, two volleys at 2.5 a second, so ten shots, and the bound is never reached. F13, the volley checked as one shot against the most in the air (`Combat.java:140`), passed. The limit is FX_R06.03's, not this requirement's. Fire for 150 steps to make it bite.
3. **The game's camera call is not tested, only `AutoZoom`.**
   - F17, the slot number passed as the team (`GameView.java:399`), passed every `client-core` test.
   - It would matter for player 2 of a match where team 1 owns a mother ship.
   - No shipped level has that today: Belägringen has one start point, and no duel or team level has a mother ship.
   - `game-mother.png` is a probe image, not a reference.
4. **The shipped carrier leaves chapter 3's row without a word.** The row "Moderskepp" gives mass "5 000 och uppåt", acceleration 20 e/s², rotation 30 °/s and "Sköld: per del". `enemy-carrier.json` has:
   - mass 400, 4 000 by `0080`'s tenths;
   - 8 e/s² (3 200 / 400);
   - 8 °/s;
   - one shield for the whole ship while a generator stands.

   `0080` gives the table's values beside its own for the classes. `0084` does not mention the row. Its question 1 is near the shield point but does not name the table. Record the departures in `0084` and ask.
5. **A turret given the spreader fires one shot, not a fan** (`Turrets.java:245`–`:253` adds one shot). Härskaren's four turrets are spreaders. `0084` says "turrets of the spreader (450 e)" without saying so. That may be intended; it should be written.
6. **The class balance's limits** are `0080`'s own (section 4): the afterburner only, the Scout's agility unused, ±8 points.
7. **FX_R09.12 in the shipped game.**
   - Only Samlaren takes more than one player; the other ten missions take one (`0086`, question 1).
   - Four players are accepted by the check and offered by the setup. The simulation flies three, and the game flies two, from the menu.
   - What it is like for four people is the human check.
8. **Four planned Kan requirements of W8 have no note saying why they are left:** FX_R03.14 (side engines), FX_R06.11 (shields by direction), FX_R07.03.15 (wormhole) and FX_R07.07 (destructible terrain).
   - `0080` says "not this part's", `0081` "not this part", and `0084` names the wormhole as what keeps FX_R07.03 open.
   - FX_R07.07 has the customer's W1 answer 14 behind it (`docs/krav/audit-2026-12-01/chapters-07-08.md:37`).
   - FX_R03.13 and FX_R06.12 have their reasons (`0084`, `0080`, `0086`).
   - The gate report should list all six for the customer.
9. **FX_R07.03.01 is `pågår` with no test cited**, though the atmosphere, its last named remainder (`W1/omfang.md:56`), is now built and shown under FX_R04.30. A candidate to tag and close; no claim is wrong.
10. **`quick` took 3 min 47 s** on this machine while a `check`, `labb` and `soak` ran in another copy. Not judged here (`0087`).

## Counts

| | Planted | Caught by the module tests of `quick` | Caught only by the slow balance | Passed everything run |
|---|---|---|---|---|
| Aimed at the requirements' clauses (section 9) | 29 | 19 | 4 (F16, F18, F25, F27) | 6 (F12, F13, F14, F17, F28, F29) |

**Of the six that passed:**
- three change the shipped game, or what the editor offers, in a way the text forbids. They are the defects: F12 (D1), F29 with F28 (D2), F14 (D3);
- F13 is a limit of another requirement (note 2);
- F17 touches no shipped level (note 3).

The slow balance was not run with F13, F14 or F17.

## 9. Every fault planted

"Modules" means the whole test task of each named module, with `--rerun`. "Balance" means `:ai:slowTest --tests '*ClassBalanceTest' --rerun`. Every file was put back with `git checkout`, and `git status --short` was empty after each run.

| # | Requirement | Fault | Where | Run | Result |
|---|---|---|---|---|---|
| F01 | FX_R06.04.02 | the fan half as wide | `Combat.java:150` | 1: `:sim:test` on the seven classes concerned (49 tests) | caught: `NewWeaponsTest.theSpreaderFires…` (−10 for −20) |
| F02 | FX_R06.04.04 | the missile turns ten times as fast | `Combat.java:311` | 1 | caught: `NewWeaponsTest.theMissileTurnsToward…` |
| F03 | FX_R06.04.05 | the beam takes no energy | `Combat.java:190` | 1 | caught: `NewWeaponsTest.theLaserHitsAtOnce…` ("much energy") |
| F04 | FX_R06.04.12 | the pulse keeps the shield | `Abilities.java:233` | 1 | caught: `JumpAndPulseTest.theShieldPulseEmpties…` |
| F05 | FX_R04.30 | the shell's top counted from the centre | `Bodies.java:88` | 1 | caught: `AtmosphereTest` ×2 |
| F06 | FX_R03.10 | the size never wears off | `Ships.java:305` | 1 | caught: `PickupTest.aChangeOfMassAndSizeLastsItsTime…` |
| F07 | FX_R03.12 | a hull section's loss breaks the ship up | `MotherShips.java:341` | 1 | caught: `MotherShipTest.itsPartsAreHitAndDestroyedOneByOne…` |
| F08 | FX_R12.08 | top speed ×4 | `MotherShips.java` (move) | 1 | caught: `MotherShipTest.itMovesSluggishly…`, `…aShipComesBackAtAnotherStartPoint…` |
| F09 | FX_R07.12 | the pull reaches twice its range | `MotherShips.java` (addPull) | 1 | caught: `MotherShipTest.aMotherShipPullsWeakly…` |
| F10 | FX_R09.12, FX_R09.01.03 | a player on a higher team accepted (`!=` → `<`) | `MissionRules.java:54` | 1 | caught: `MissionPlayersTest.aMissionIsForOneToFourPlayers…` |
| F11 | FX_R06.04.03 | a shot's blast reaches four times as far | `Explosions.java:127` | 1 | caught: `NewWeaponsTest.theRocketFlies…` (480 for 120) |
| F12 | FX_R06.04.11 | the jump along +x whatever the nose | `Abilities.java:148`–`:149` | 2: modules `format`, `sim`, `ai`, `lab`, `editor-core`, `session`, `client-core`; 7: balance | **passed** both (D1) |
| F13 | FX_R06.04.02 (FX_R06.03) | a volley checked against the most in the air as one shot | `Combat.java:140` | 2 | **passed** (note 2) |
| F14 | FX_R07.03.17 | a hunting mother ship turns away from its target | `MotherShips.java:384` | 2 | **passed** (D3) |
| F15 | FX_R06.04.02 | the shipped spreader lives 4 s (reach 1 800 e) | `spreader.json:10` | 2, again in 3 | caught: `DuelBotKitTest.aScoutFiresItsSpreader…` ("and then fired"), `BelagringenTest` ×2, `ShippedMissionsTest`, `ShippedMissionChaosTest` (note 1) |
| F16 | FX_R06.04.03 | the shipped rocket at mass 0.05 with a reach of 1 000 | `rocket.json:6`, `:16` | 2; 7: balance | passed the modules; **caught by the balance** (Bomber pairs at 85 %, 90 % and 0 %) |
| F17 | FX_R08.04 | the game's camera given the slot as the team | `GameView.java:399` | 2 | **passed** (note 3) |
| F18 | FX_R06.04.05 | the shipped laser at 4 energy and 6 a second | `laser.json:5`, `:12` | 3; 4 alone: `ClassesGameTest`, `TeamClassesGameTest`, `TextWalkTest`; 7: balance | passed the modules; **caught by the balance** (Defender pairs at 0 %, 2.5 % and 0 %) |
| F19 | FX_R03.04 | the shipped Scout's engine 1 500 | `scout.json:7` | 3: modules `format`, `ai`, `lab`, `editor-core`, `client-core` | caught: `ClassValuesTest` (Scout and Fighter: 9 % and 17 %) |
| F20 | FX_R03.04 | player 1 always flies the Fighter | `DuelSetup.java:780` | 3 | caught: `ClassesGameTest` ×3, `TeamClassesGameTest` ×2, `TextWalkTest` |
| F21 | FX_R08.04 | three lengths for five | `AutoZoom.java:26` | 3 | caught: `MotherShipCameraTest.onlyALargeEnemyShip…` |
| F22 | FX_R09.12, FX_R09.01.03 | a mission's playback reads one player | `DuelRecording.java:245` | 3 | caught: `MissionTogetherTest` ×2 |
| F23 | FX_R07.03.17 | a mother ship of team −1 accepted | `LevelChecks.java:625` | 3 | caught: `MotherShipFormatTest.eachWrongFieldOfAMotherShipInALevelIsNamed` |
| F24 | FX_R07.03.17 | the path kept when the behaviour becomes `hunt` | `Editor.java:167` | 3 | caught: `MotherShipEditorTest` |
| F25 | FX_R06.04.02 | the fan centred on +x whatever the nose | `Combat.java:150` | 5: modules `sim`, `ai`; then balance | passed the modules; **caught by the balance** (Scout at 15 %, 2.5 % and 2.5 %) |
| F26 | FX_R06.04 | the missile left out of the game's weapons | `GameData.java:115` | 6: `client-core`, `*ClassesGameTest` (with `TeamClassesGameTest`) | caught: `ClassesGameTest` ×3, `TeamClassesGameTest` ×4 (the setup's row is not found) |
| F27 | FX_R06.04.03 | the shipped rocket at mass 0.1 | `rocket.json:6` | 8: modules `format`, `ai`, `lab`, `client-core`; then balance | passed the modules; **caught by the balance** (Bomber pairs at 94 %, 90 % and 5 %) |
| F28 | FX_R06.04.05 | the shipped laser at 20 energy | `laser.json:12` | 8, with F27 | **passed** the modules and the balance (the Defender's pairs unchanged) (D2) |
| F29 | FX_R06.04.05 | the shipped laser at 4 energy, the cannon's | `laser.json:12` | 9: modules `format`, `ai`, `lab`, `client-core`; then balance | **passed** both; the balance table the same as without it (D2) |

Runs 1 to 3 planted several faults at once, each in another place and aimed at another test. The failures were assigned by test name and message. In run 2, only F15 bears on the Belägringen and spreader tests that failed: Belägringen's mother ship follows a path and has one player, and its turrets fire single spreader shots. So F12, F13, F14, F16 and F17 passed unmasked. In run 3, F20 broke `ClassesGameTest`. F18 was therefore run again alone against those tests in run 4, and passed.
