# W6 gate: requirement audit

**Auditor:** kravrevisor, 2026-12-02.

**Scope:** the W6 gate, at commit `9a6a186` on branch `w6` ("build: the audit's priority test into W6").

- Every requirement with `vag: W6` in `docs/krav/krav.yaml`: 15. Twelve are `klar` and three are `pågår`.
- Every other requirement whose status W6 changed. I compared `krav.yaml` at `fdbd3c4` (the W5 gate report on `main`) with `9a6a186`. Two such requirements exist:
  - FX_R03.10 (W8, Kan), from `planerad` to `klar`;
  - FX_R03.15 (W5), from `pågår` to `klar`.
- The README section "Det här fungerar", the W6 ADRs (`0062`, `0063`, `0065`, `0066`) and the earlier W6 audits (`krav-botar.md`, `krav-fiender.md`, `krav-verktyg.md`). I checked the audits' findings against the current code.

This is an audit only. I changed no code, test, data file, requirement or status, and I committed nothing. I ran Gradle and planted faults only in two `git clone --shared` copies at `9a6a186`, in the session scratchpad. Both copies were clean after the last run (`git status` empty). This file is the only file I wrote in the repository.

## Verdict

- **No Hinder.** I found two Brister and nine Noteringar.
- **All 14 `klar` requirements in scope are shown.** That is the 12 of W6, plus FX_R03.10 and FX_R03.15.
  - For each one, at least one planted fault in the code it names was caught by a test tagged with it.
  - Six faults survived. Each touches a detail beyond the requirement's text (Noteringar N1–N5).
- **The three `pågår` statuses are right** (FX_R06.10, FX_R07.03.11, FX_R11.22).
  - No W6 scope document exists to say what remains (B1).
  - For FX_R06.10, the ADRs do not record all of what remains (B1).
  - All three are Ska. By the plan's gate criterion 2 (`genomforandeplan.md:59`), the gate needs them `klar`, or the customer's decision to move what remains.
- **The README makes no W6 claim.** It still describes the simple bot that W6 removed (B2).
- **The plan's three automatic proofs for W6 hold at `9a6a186`.** I ran them, and each one fails when I plant a fault against it:
  - a harder bot or enemy beats an easier one at each step;
  - bots and enemies die of planets and walls within the stated share;
  - no bot fires at a protected ship.

## What I ran, read and looked at

### Ran (checked)

- **`./gradlew quick` at `9a6a186`.**
  - Result: BUILD SUCCESSFUL in 20 s, with many tasks from the build cache.
  - kravCheck: "409 requirements, 145 done, 221 cited by tests".
- **`./gradlew kravGenerate`:** BUILD SUCCESSFUL. The matrix and the specification's tables came out unchanged (`git status` empty).
- **The requirement file.** I diffed `krav.yaml` from `fdbd3c4` to `9a6a186`.
  - It holds 17 status changes and nothing else: no text, priority or wave changed.
  - The matrix's W6 row (15 / 12 / 15 / 0) and W8 row (40 / 1 / 1 / 0) agree with it.
  - No W6 requirement has a `manuell:` line, so there was no human sign-off to examine.
- **Planted faults: 44, in 45 runs.**
  - One plant, PATH3, did not compile (errorprone `OperatorPrecedence`). I planted it again as PATH3b, which compiled.
  - How each run worked:
    - one fault in production code;
    - the module's whole quick test task (`:sim:test`, `:ai:test` or `:client-core:test`), or `:ai:slowTest` for the two ladder faults;
    - then `git checkout` of the file.
  - "Caught" means at least one test failed, and I read the failure in the log. "Survived" means BUILD SUCCESSFUL with the test task executed, not taken from the cache.
  - Results: 38 caught, 6 survived. The full table is in the appendix.
- **The slow ladders, unmutated.** I ran `./gradlew :ai:slowTest` at `9a6a186`.
  - Result: BUILD SUCCESSFUL in 1 min 40 s, with 0 failures in `BotLadderTest` (2 tests) and `EnemyLadderTest` (3 tests).
  - `stege.md`:
    - medium beat easy 38 of 40, hard beat medium 36 of 40, and hard beat easy 40 of 40;
    - matches with a death by a body or a wall: easy 5 of 120 (4.2 %), medium 3 (2.5 %), hard 2 (1.7 %).
  - `fiender.md` gives exactly the table in ADR `0065:154-163`.

### Read, not run by me

- **The caller's gate run** in the `w6` worktree at `9a6a186` (clean tree): `build/soak/rapport.md`, written at 22:46. It reports 1,000 matches with "Problem: 0". Matches with a ship destroyed by a body or a wall:
  - 2 players: 13 of 340 (3.8 %);
  - 3 players: 23 of 330 (7.0 %);
  - 4 players: 40 of 330 (12.1 %).

### Read (checked)

- **The requirements.** The texts of the 17 requirements in `krav.yaml`.
- **The cited tests.**
  - `sim`: `StarTest`, `TurretTest`, `ExplosiveTest`, `PickupTest` and `ComputerShipTest`.
  - `ai`: `ComputerShipsTest` and `BotPriorityTest`. Also `BotFlightTest`, `BotLevelsTest`, the FX_R12.03 tests of `DuelBotTest`, and the assertions of `BotLadderTest` and `EnemyLadderTest`.
  - `client-core`: `WavesGameTest`, `EditorShipsTest` and `ObjectMarksTest`.
  - `editor-core`: the test list and the path tests of `PathsAndGroupsTest`.
  - `lab`: the W6 scene test in `LabTest`, and the FX_R06.10 measurements of `ObjectsScene`.
- **The code the faults went into.** `DuelBot.think`, `task`, `escort`, `flee`, `awayFromCrash`, `dodge` and `mayFire`; `Turrets`, `Mines`, `Pickups` and `EnemyWaves`; the star in `World` and `Bodies`; `GameMatch:78-95` and `DuelSetup.enemyLevel`; `EditorCanvas.pathLine` and `GroupRows.click` and `inHand`.
- **The documents.**
  - ADRs `0062`, `0063`, `0065` and `0066` in full.
  - The W6 diffs of `moduler.md` and `material.md`.
  - `genomforandeplan.md`: §2, the gate, and the W6 section.
  - `README.md`.
  - `docs/waves/W5/omfang.md` and `grindrapport.md`, for what was carried to W6.
  - The three earlier W6 audits.

### Not checked

- **`./gradlew check`.** I ran neither the render tests, the probe images, `labb`, `soak` nor `perf`. In particular:
  - I did not run the render tests with EPATH2 (the path's arrow reversed) or BANNER (the wave's line never fading) in place;
  - `game-waves.png` (`c060901`) has no reference, and is for `bildgranskare`.
- **The human check.** I did not judge anything only a person can: whether the bots and enemies are fair, whether one can beat the easy bot and lose to the hard one, whether the waves feel harder, how the wave's sound sounds, and whether the editor's tools are understood. That is the wave's human check (`genomforandeplan.md:306`).

## Verdicts

"Partly shown" on a `klar` requirement would be a Brist, and "not shown" a Hinder. None of the 14 is either. The fault IDs refer to the appendix.

| Requirement | Status | Verdict | Evidence: tests, faults planted, results |
|---|---|---|---|
| FX_R05.10 Mines, fuel containers and other explosives set off by damage and shockwaves, so that chains arise | klar | **shown** | **Tests:** `ExplosiveTest` shows each way an explosive goes off:<br>• damage (container `:61-102`, mine by a shot `:228-245`);<br>• a shockwave over the trigger, and none under it (`:104-130`);<br>• a chain a→b→c(mine)→d, one after another at the front's speed, with e out of reach (`:132-159`).<br><br>**Faults:**<br>• CONT1 (blast at half strength): **caught**, "expected [a, b, c, d] but was [a]";<br>• CHAIN1 (waves never set one off): **caught**, chain empty;<br>• CHAIN2 (damage never sets one off): **caught** by the container test and the mine-by-shot test. |
| FX_R06.04.06 Mines laid, fall or anchored, set off by nearness | klar | **shown** | **Laid:** behind the layer, one round used, armed after 1 s, booked on the layer (`ComputerShipTest:497-527`). The minelayer lays mines along its path (`ComputerShipsTest:338-372`).<br>**Falls or is anchored:** `ExplosiveTest:161-187` and `ComputerShipTest:543-565`.<br>**Nearness, and the team passes:** `ExplosiveTest:189-226` and `ComputerShipTest:529-541`.<br><br>**Faults:**<br>• MINE1 (the team does not pass): **caught** by 2 tests;<br>• MINE2 (never armed late): **caught**, "not yet armed";<br>• MINE3 (an anchored mine falls): **caught**, y 1974.8 against 2000;<br>• MINE4 (trigger at half its distance): **caught** by 2 tests;<br>• ENEMY2 (the minelayer never lays): **caught**, "laid mines: 0". |
| FX_R07.03.02 Star: strong source, deadly surface, shines; as a planet plus damage nearby | klar | **shown** | **Tests:**<br>• it pulls exactly as a planet, and the predicted path falls onto it (`StarTest:48-64`);<br>• its surface destroys where a planet would let the ship land (`:66-93`);<br>• the heat is full at the surface and falls evenly to nothing at the reach (`:95-116`);<br>• it is drawn filled and bright, with 12 rays (`ObjectMarksTest:117-158`).<br><br>**Faults:**<br>• STAR1 (no death at the surface): **caught**, "nothing lands";<br>• STAR2 (heat even to the reach): **caught**;<br>• STAR3 (not filled): **caught**, "a star is filled bright". |
| FX_R07.03.07 Cannon turret: a fixed weapon that aims itself; weapon, field of view, team | klar | **shown** | **Tests** (`TurretTest`):<br>• weapon: it fires the weapon it names, and a match without that weapon is refused (`:322-363`);<br>• field of view: it fires only within its view, and the barrel never leaves it (`:243-268`);<br>• team: it never aims at its own team or through a wall (`:270-288`), nor through a planet (`:365-392`);<br>• a turret with a hull is destroyed (`:290-320`).<br><br>**Faults:**<br>• TUR1 (aims at its own team): **caught**, 12 shots in variant 0;<br>• TUR2 (sees all round): **caught**, "nor a turn". |
| FX_R07.03.14 Explosive container: blown up by damage or a shockwave; strength | klar | **shown** | **Tests:** the blast's impulse equals the strength, and its reach is half of it (`ExplosiveTest:98-99`). The rest is as for FX_R05.10.<br>**Faults:** CONT1, CHAIN1 and CHAIN2 **caught**. |
| FX_R09.01.04 The mode Waves (1–4 together): survive harder and harder attacks | klar | **shown**, see N3 and N6 | **Tests:**<br>• the waves come in order, each after its pause from the one before; the players win at the last wave or when time is up, and lose when none of them is left (`ComputerShipTest:243-421`);<br>• one player (`WavesGameTest:54-115`);<br>• four seats on one team, the computer's ships on another, and playback (`:300-360`);<br>• each shipped wave is stronger than the one before (`:269-298`);<br>• whole matches, in the slow `EnemyLadderTest`.<br><br>**Caught:**<br>• WAVE1 (won one wave early): 3 tests;<br>• WAVE2 (never lost): "the computer's attacks won";<br>• WAVE3 (no pause after a wave is beaten);<br>• WAVE4 (each seat on its own team): the match is refused.<br><br>**Survived:**<br>• WAVE5 ("lätta" enemies fly at medium, N3);<br>• BANNER (the wave's line never fades, N4). |
| FX_R11.23 An editor tool to draw paths that ships can follow | klar | **shown**, see N4 | **Tests:**<br>• with the mouse: open, or as a loop; listed; points edited and undone (`EditorShipsTest:78-133`);<br>• a ship given the drawn loop flies it in order and round again in a test play (`:135-174`);<br>• the logic (`PathsAndGroupsTest:60-118`, `:352`).<br><br>**Faults:**<br>• EPATH1 (points stored in reverse): **caught** by both editor tests;<br>• EPATH2 (the arrow points backwards): **survived** the quick tests (N4). |
| FX_R12.02 Priority order: crash, shots, refuel or repair, task or attack, patrol | klar | **shown**, see N1 | **Each rung against the next, at every level:**<br>• crash over shots (`BotPriorityTest:109-150`);<br>• shots over service (`:152-175`);<br>• service over attack (`:337-380`);<br>• shots and service over a task (`ComputerShipsTest:636-722`, new in `a346f8d`);<br>• a task over patrol (`:393-433`).<br><br>**Caught:**<br>• PRIO1 (dodge before crash): "expected AVOID_CRASH but was AVOID_SHOT";<br>• PRIO2 (only hunters refuel or repair): "repair before the path";<br>• PRIO3 (only hunters dodge): "fire before the path".<br><br>**Survived:** PRIO4 and PRIO5, the same faults for guards and escorts only (N1). |
| FX_R12.03 Use the predicted path not to fall into bodies or fly into walls; hover and hold an orbit | klar | **shown**, see N5 and N6 | **Tests:**<br>• a bot coasts at 200 e/s toward a wall with its target alongside, and brakes; without the bot the ship hits the wall (`DuelBotTest:161-249`);<br>• a planet (`:134-160`, `BotPriorityTest:44-85`);<br>• hover and orbit, each with a control run (`BotFlightTest:30-109`);<br>• the crash shares in the slow ladders.<br><br>**Faults:**<br>• PATH1 (look-ahead one path step): **caught** by 7 tests, among them the wall test ("medium: the bot never touched the wall") and the planet test;<br>• PATH3b (walls ignored): **caught** by the wall test;<br>• PATH2 (no wall margin): caught only by a test tagged FX_R12.02 (N5). |
| FX_R12.04 At least three levels, differing in reaction time, aim error, eagerness, gravity in the aim | klar | **shown**, see N3 | **Tests:**<br>• each of the four ways, level against level (`BotLevelsTest:34-182`);<br>• the shipped file and its refusal of fewer than three levels (`BotsFormatTest`);<br>• the ladders (slow).<br><br>**Caught:**<br>• LVL1 (no aim error): "easy: and its error shows: 0.0";<br>• LVL2 (eagerness ignored): "first shot at 965 e, its range 500";<br>• LADDER1 (every duel bot flies medium): "medium won 15 of 40 against easy";<br>• LADDER2 (every enemy flies medium): "medium over easy: more in 0 of 8".<br><br>**Survived:** WAVE5 (N3). |
| FX_R12.06 The enemy types drone, fighter, bomber, minelayer and cannon turret | klar | **shown** | **Tests:**<br>• drone and fighter hunt with their guns (`ComputerShipsTest:162-180`);<br>• the bomber bombs a landed ship (`:300-329`);<br>• the minelayer lays mines (`:338-372`);<br>• the turret fires (`:374-391`);<br>• a computer ship is drawn with its class's outline in the embers' colour (`WavesGameTest:247-267`);<br>• the enemy ladder (slow).<br><br>**Caught:**<br>• ENEMY1 (the bomber never bombs): 2 tests;<br>• ENEMY2 (the minelayer never lays);<br>• LADDER2. |
| FX_R12.07 The builder gives each ship a behaviour in the editor: path, guard, escort, hunt, flee | klar | **shown**, see N2 | **The editor:** each of the five is chosen in the panel, with what it names chosen among the level's objects (`EditorShipsTest:176-251`). The path is flown end to end from the editor (`:135-174`).<br>**Flown:** all five (`ComputerShipsTest:393-604`).<br><br>**Faults:**<br>• BEH1 (a ship that flees flies toward the threat): **caught**, "easy: it never came nearer: 21.7";<br>• EPATH1: **caught** in the test play;<br>• BEH2 (an escort ignores ships near the ship it escorts): **survived** (N2). |
| FX_R03.10 Pickups change the ship's mass or size for a while, visibly | klar | **shown** | **Tests:**<br>• heavier and larger, lighter and smaller, each for its time and then as before (`PickupTest:175-234`);<br>• the ship grows only where it fits (`:236-280`);<br>• drawn larger with an inner outline, or smaller with a faint halo (`ObjectMarksTest:160-237`).<br><br>**Faults:**<br>• PICK3 (the change lasts 1,000 times as long): **caught**;<br>• PICK4 (no halo when lighter): **caught**, "expected 2 but was 1". |
| FX_R03.15 Fuel, burnt by the engine, filled on a pad or picked up | klar | **shown** | **Tests:** burning and pads since W5 (`LevelWorldTest`). Picked up up to the tank, once (`PickupTest:120-154`). The W5 scope said only the pickup remained (`W5/omfang.md:33`).<br>**Fault:** PICK2 (a pickup gives no fuel): **caught** by 2 tests. |
| FX_R06.10 Turrets on levels and on mother ships aim themselves, with limited turn rate and view, allowing for the shot's speed but not gravity at the lowest difficulty | pågår | parts shown; **status right**; what remains is not fully recorded (B1) | **Shown, for turrets on levels:**<br>• the lead for the shot's speed and not for gravity (`TurretTest:95-191`);<br>• the turn rate (`:215-241`);<br>• the view (`:243-268`).<br><br>**Faults:**<br>• TUR3 (no lead): **caught**, 0 of 24 hit;<br>• TUR4 (turn rate times 100): **caught**, 37.5° in a step;<br>• TUR2: **caught**.<br><br>**Not built:**<br>• turrets on mother ships (W8);<br>• a turret difficulty above the lowest, which would allow for gravity. |
| FX_R07.03.11 Pickup: fuel, energy, weapon, change of mass or size | pågår | parts shown; **status right** | **Shown:**<br>• fuel, energy and rounds up to what the ship holds, once, to the first ship to touch it;<br>• rounds of a weapon not carried are not given (`PickupTest`);<br>• the change of mass or size.<br><br>**Fault:** PICK1 (no energy given): **caught**.<br><br>**Remaining:** "vapen" is read as rounds of a carried weapon. ADR `0062:59` leaves it to the customer whether a pickup should give a weapon the ship does not carry. |
| FX_R11.22 An editor tool for groups of ships "som en händelse kan skicka in" | pågår | parts shown; **status right** | **Shown:**<br>• the group tool;<br>• the waves' rows;<br>• a group composed with the tool comes in with its wave in a test play (`EditorShipsTest:253-384`, `PathsAndGroupsTest:238-349`).<br><br>**Fault:** GRP1 (every ship with no group ringed as in hand): **caught**, "expected 1 but was 3".<br><br>**Remaining:** the events, in W7. ADR `0066:116` asks the customer whether a wave counts as one. |

**Tags.** In the tests I read, every tag names a requirement whose part the test shows. Every catch in the appendix was made by a test tagged with the requirement the fault was planted against. The exceptions are PATH2 (N5) and FIREPROT, which is FX_R12.10 (W3), for the plan's proof.

## Findings

### Hinder

None.

### B1. W6 has no scope document; what remains of its three `pågår` Ska requirements is recorded only in ADRs, and for FX_R06.10 incompletely. **Brist**

**What.**

- **No scope document.** At `9a6a186`, `docs/waves/W6/` holds only the six review reports. There is no `omfang.md`, as W5 had (`docs/waves/W5/omfang.md`, "What is larger than the wave"), and no gate report.
- **Three Ska requirements of W6 are `pågår`.**
  - **FX_R07.03.11:** the reason is in ADR `0062:59`, "until then FX_R07.03.11 stays in progress". `0062` has no "Questions for the customer" section, so the question appears in no list of questions.
  - **FX_R11.22:** the reason is in ADR `0066:63`, and the question is `0066:116`, question 1.
  - **FX_R06.10:** the reason is in ADR `0065:15`, "Turrets on mother ships (FX_R06.10) wait for the mother ships of W8". The requirement also asks that turrets allow for gravity above the lowest difficulty.
- **ADR `0062:45` promises more than W6 built.** It says of the turret's aim: "that is the lowest of the difficulties FX_R06.10 names, and the only one built. Higher difficulties come with the bots' difficulties of W6."
  - W6 built the bots' difficulties.
  - `Turrets.java` has no difficulty: its aim leaves gravity out always (`Turrets.java:155-186`).
  - No ADR says that this part has moved, or where.

**Why it matters.**

- The plan's gate criterion 2 (`genomforandeplan.md:59`) requires every Ska requirement of the wave to be `klar`. The three can stay `pågår` only by the customer's decision.
- That decision needs to be put to the customer with what remains for each, in one place. For FX_R06.10, half of what remains (the turret difficulty) is in no document, and one ADR says it was due in W6.

**Fix.** Write `docs/waves/W6/omfang.md`, as W5's, with a row per `pågår` requirement:

- **FX_R06.10:** turrets on mother ships (W8), and turret difficulty above the lowest (a wave to be named);
- **FX_R07.03.11:** a pickup that gives a weapon (the customer's question);
- **FX_R11.22:** events (W7, or the customer's answer to `0066` question 1).

Also correct `0062:45`, and put the pickup question with the others for the customer.

### B2. README: "Det här fungerar" still describes the simple bot that W6 removed, and has no W6 row. **Brist**

**What.**

- **`README.md:30`:** "En enkel bot som undviker kroppar och skjuter (att den håller avstånd till väggar visar inget test) … | Testerna i `ai`; `./gradlew soak` …".
  - `Bots.simple` is gone since `4e3f5b1` (ADR `0063`, "One bot that fights, in place of the simple bot").
  - The `ai` tests and the soak now fly the duel bot.
  - The duel bot's keeping away from walls is now shown (PATH1 and PATH3b caught by `DuelBotTest:161-249`), so the row's caveat no longer describes the game either.
- **`README.md:5` and the table:** neither mentions W6. That is correct while the gate waits.
- **The earlier audit:** `krav-botar.md` note 8 raised this. It is still open.

**Why it matters.**

- The README says that a bot works which is not in the game, and it cites as evidence tests that now show another bot.
- The plan's gate criterion 5 (`genomforandeplan.md:62`) asks for the section to be updated at the gate. CLAUDE.md rule 1 forbids the README to claim more than is shown.

**Fix.** At the gate, replace the row with the duel bot and what its tests show. Then add the W6 rows, each limited to the `klar` requirements and verdicts above.

### N1. The priority order is shown for hunting and for a path, not for guards, escorts or ships that flee. **Notering**

**What.**

- **PRIO4** (no service for guards and escorts) and **PRIO5** (no dodging for guards and escorts) each survive all quick `ai` tests. They are planted at `DuelBot.java:300` and `:295`.
- The order sits once in `DuelBot.think` (`:290-311`), above the `switch` of `task`, so it applies to every behaviour. A fault must single out behaviours to slip past the tests.
- `krav-verktyg.md` B1 asked for the path case, and `a346f8d` added it. With that test, PRIO2 and PRIO3 (the same faults, for every ship but hunters) are caught.

**Why it matters.** Vågbrytaren sends two escorts (`vagbrytaren.json:166-183`). A regression that let escorts fly through fire or skip the pad would go unseen. I judge FX_R12.02 shown, because every rung is shown against the next, with a task standing for rung 4.

**Suggestion.** Run `aShipOnItsPathDodgesFireAndGoesForRepairBeforeGoingOn` for each behaviour.

### N2. An escort's taking on a ship near the ship it escorts is not told apart from its taking on one near itself. **Notering**

**What.**

- **BEH2** (`DuelBot.java:371`, `|| nearEscorted < values.notice()` made never true) survives all quick `ai` tests.
- In `ComputerShipsTest:572-580`, the escort keeps within 250 e of its ship. So the waiting player comes within `notice` (600 e) of the escort as soon as it does of the escorted ship.
- This is the same pattern `krav-fiender.md` N7 found in the guard test, which was fixed.

**Why it matters.** ADR `0065` ("escort … attacks a ship of another team within notice of itself or of that ship") and the test's name claim a defence of the escorted ship that no test shows. The requirement names only "eskortera", which is shown by the escort keeping by its ship.

**Suggestion.** Put the player where it is within notice of the escorted ship but beyond notice of the escort.

### N3. "Lätta" enemies chosen in the Waves setup could fly at medium unnoticed. This is the third audit to find it. **Notering**

**What.**

- **WAVE5** (`DuelSetup.java:68`, the "lätta" choice mapped to medium) survives all quick `client-core` tests.
- `WavesGameTest:205-216` chooses only "svåra" and "medel".
- Raised before as `krav-fiender.md` N3 and `krav-verktyg.md` N2.

**Why it matters.** The easy choice is how a beginner meets the mode. FX_R12.04's text is shown by other tests, so this is a gap in the client, not in the requirement.

**Suggestion.** A third run in the same test, with bots' data where the easy level thinks slowly.

### N4. Two display details survive the quick tests: the path's arrow, and the wave's line fading. **Notering**

**What.**

- **EPATH2** (the arrow along a path's first side reversed, `EditorCanvas.java:461-464`) survives all quick `client-core` tests. The arrow is how the builder sees which way a ship flies the path.
- **BANNER** (`GameView.java:221`, the wave's line never fades) survives too. `WavesGameTest:99` shows that the line appears, not that it goes after `waves.bannerSeconds`.
- I did not run the render tests with either fault in place.
- ADR `0066` claims neither as tested, so nothing is overclaimed.

### N5. The wall margin's effect is caught only by a repair test. **Notering**

**What.** PATH2 (`DuelBot.java:591`: a wall counts only when the path enters it, not within `margin`) is caught only by `BotPriorityTest.aBotWithItsHullLowLandsOnARepairPadAndIsMendedBeforeItAttacks`, which is tagged FX_R12.02.

**Why it does not change the verdict.** The requirement asks that the bot not fly into walls, and PATH3b (walls ignored) is caught by the FX_R12.03 wall test. The margin is the ADR's design (`0063`, "closer than `margin` (55 e)"), not the requirement's.

### N6. The plan's proof on deaths by planets and walls is met in duels and waves; crowded matches stay unbounded. **Notering**

**The plan.** Its proof is "Botar dör av planeter och väggar i högst en angiven andel av matcherna" (`genomforandeplan.md:304`).

**What holds at `9a6a186`, in my run:**

- **Duels:** at most 7.5 % of matches (easy 4.2 %, medium 2.5 %, hard 1.7 %).
- **Waves:** at most 2.5 % of the enemy ships that came in (1.7 %, 0.4 % and 1.4 %).

**What is not bounded:**

- The soak gives 7.0 % of three-player and 12.1 % of four-player matches with such a death.
- The ADR (`0063`, addendum) says this openly.
- The unit (matches against ships) is a question for the customer (`0065`, addendum).

**A small difference in the numbers.** ADR `0063:108` and its addendum give easy 6 of 120 (5.0 %). My run gave 5 of 120 (4.2 %). The ADR calls its numbers the first measurement, so it does not claim them for this commit.

### N7. ADR `0066` is behind the last two commits. **Notering**

- **The order.** `0066:25` says "the whole order is shown, one step against the next" and sets FX_R12.02 to `klar`. When that was written, it was not true (`krav-verktyg.md` B1). Since `a346f8d` it is true for the path task. The ADR does not mention the test that made it so.
- **The images.** `0066:110` says "No probe image was added; none shows a path or a computer ship". `c060901` added `game-waves.png`, with computer ships.

### N8. Earlier notes still open in the code. **Notering**

- **`ComputerShipTest.java:564`.** The message is still "laid again once one was gone or set off". The assertion `laid >= 1` is met by the second mine alone (`krav-fiender.md` N6).
- **Harder and harder.** It is still a property of the shipped level, measured by hull and shield (`WavesGameTest:269-298`). The mode does not make a builder's waves harder (`krav-fiender.md` N4).
- **End to end.** Only the path behaviour is played from the editor into a match (`krav-verktyg.md` N4).

### N9. The slow ladders ran only in `check`. **Notering**

- **Their place.** They are the plan's proofs for FX_R12.04, FX_R12.06 and FX_R12.03, and they run in `:ai:slowTest` only.
- **The caller's results.** In the `w6` worktree they date from 22:35–22:37. That is before the merge `9a6a186` (22:47), whose only change over `c060901` is a test and two documents.
- **My run.** I ran them again at `9a6a186`; they pass with the same tables. So the result is checked, not assumed.
- **The other `check` tasks.** For the render tests, `labb`, `soak` and `perf`, I have only the caller's output, and I read only the soak's.

## The earlier W6 audits, against the current code

| Audit and finding | Now |
|---|---|
| `krav-botar` 1: the only ladder result was a failing run | **Resolved.** My unmutated run passes, and LADDER1 fails it. |
| `krav-botar` 2: FX_R12.03, the path not shown at work | **Resolved.** The coasting test catches PATH1 and PATH3b. The floor test is no longer tagged FX_R12.03 (`DuelBotTest:251`). |
| `krav-botar` 3: the touching test counted any death | **Resolved.** It counts only a shot by the other bot (`BotFlightTest:136-144`), and caught PRIO1 and PATH1. |
| `krav-botar` 4: the crash-share comparison | **Reworded in the ADR.** The crowded matches are still unbounded (N6). |
| `krav-botar` 5–7 | 5: now `klar` (see FX_R12.02). 6: the dodge above half is now tested (`BotPriorityTest:245-248`), and the rest is still listed as untested in the ADR. 7: the comment now says 0.3 s (`:307`). |
| `krav-botar` 8: the README describes the removed bot | **Open** (B2). |
| `krav-fiender` 1: the Waves' players not shown on one team | **Resolved.** WAVE4 is caught. |
| `krav-fiender` 2: the drawing of a computer ship not shown | **Resolved** by `WavesGameTest:247-267`, which I read. I did not replant the builder's three faults. |
| `krav-fiender` 3: the enemies' difficulty | Medium and hard: resolved. Easy: **open** (N3). |
| `krav-fiender` 4–6 | **Open** as notes (N6, N8). |
| `krav-fiender` 7: the guard test | Resolved, per `krav-verktyg` (P5). I did not replant it. |
| `krav-verktyg` B1: the order above a task | **Resolved for path** (PRIO2 and PRIO3 caught). Open for guards and escorts (N1). |
| `krav-verktyg` N2: "lätta" | **Open** (N3). |
| `krav-verktyg` N4–N6 | **Open** (N4, N8). N6, the thin tag on `groupsAreComposedByClickingShipsAndTheWavesSendThem`, is unchanged. |

## Summary

- **Every `klar` requirement in scope is shown.** That is the 12 of W6, plus FX_R03.10 and FX_R03.15. Each catches at least one fault planted in the code its text names, with a test tagged for it.
- **The plan's three automatic proofs pass at `9a6a186`** and fail when faulted.
- **The three `pågår` statuses are right.** The gate cannot pass them as they stand: they are Ska, and only the customer can move what remains. B1 asks for the one place where that is set out. It also asks for the correction of ADR `0062:45`, which promised turret difficulty in W6.
- **The README must lose the removed bot** before W6 rows are added (B2).
- **The six surviving faults are details below the requirements' texts** (N1–N5). They are worth tests before W7 builds on escorts, guards and the Waves setup.

## Appendix: the planted faults

Each fault was planted alone, the task run, and the file restored. "Module" is the quick test task of that module, or `:ai:slowTest` filtered to the class named.

| ID | Requirement | File and line | Fault | Module | Result | Caught by |
|---|---|---|---|---|---|---|
| STAR1 | FX_R07.03.02 | `sim/…/World.java:680` | touching a star never destroys | sim | caught | `StarTest.aShipThatTouchesAStar…` |
| STAR2 | FX_R07.03.02 | `Bodies.java:138` | full heat to the reach | sim | caught | `StarTest.theHeatIsFull…` |
| STAR3 | FX_R07.03.02 | `client-core/…/SceneBuilder.java:359` | the star not filled | client-core | caught | `ObjectMarksTest.eachObjectIsDrawn…` |
| TUR1 | FX_R07.03.07 | `Turrets.java:169` | aims at its own team | sim | caught | `TurretTest.itNeverAimsAtAShipOfItsOwnTeam…` |
| TUR2 | FX_R07.03.07, FX_R06.10 | `Turrets.java:222` | everything in view | sim | caught | `TurretTest.itFiresOnlyAtAShipWithinItsFieldOfView…` |
| TUR3 | FX_R06.10 | `Turrets.java:180` | no lead in x | sim | caught | `TurretTest.everyShotItFiresHits…` |
| TUR4 | FX_R06.10 | `Turrets.java:260` | turn rate ×100 | sim | caught | `TurretTest.itsBarrelTurnsNoFasterThanItsRate` |
| CONT1 | FX_R07.03.14, FX_R05.10 | `Explosions.java:76` | blast at half strength | sim | caught | 3 `ExplosiveTest` tests |
| CHAIN1 | FX_R05.10 | `Waves.java:151` | trigger ×1000 | sim | caught | `ExplosiveTest` shockwave and chain |
| CHAIN2 | FX_R05.10 | `Combat.java:391` | damage never sets off an explosive | sim | caught | `ExplosiveTest` container and mine by shot |
| MINE1 | FX_R06.04.06 | `Mines.java:46` | the team does not pass | sim | caught | `ExplosiveTest`, `ComputerShipTest` |
| MINE2 | FX_R06.04.06 | `Mines.java:40` | never waits to arm | sim | caught | `ComputerShipTest.aShipLaysAMine…` |
| MINE3 | FX_R06.04.06 | `World.java:699` | an anchored mine moves | sim | caught | `ExplosiveTest.aMineFallsInGravity…` |
| MINE4 | FX_R06.04.06 | `Mines.java:51` | trigger at half distance | sim | caught | `ExplosiveTest`, `ComputerShipTest` |
| PICK1 | FX_R07.03.11 | `Pickups.java:58` | no energy given | sim | caught | `PickupTest.fuelEnergyAndRounds…` |
| PICK2 | FX_R03.15 | `Pickups.java:57` | no fuel given | sim | caught | 2 `PickupTest` tests |
| PICK3 | FX_R03.10 | `Pickups.java:72` | change lasts ×1000 | sim | caught | `PickupTest.aChangeOfMassAndSizeLastsItsTime…` |
| PICK4 | FX_R03.10 | `GameScene.java:242` | no halo when lighter | client-core | caught | `ObjectMarksTest.aShipMadeLighter…` |
| WAVE1 | FX_R09.01.04 | `EnemyWaves.java:100` | won a wave early | sim | caught | 3 `ComputerShipTest` tests |
| WAVE2 | FX_R09.01.04 | `EnemyWaves.java:98` | never lost | sim | caught | `ComputerShipTest.thePlayersLose…` |
| WAVE3 | FX_R09.01.04 | `EnemyWaves.java:80` | no pause after a wave | sim | caught | `ComputerShipTest.wavesComeOneAfterAnother…` |
| WAVE4 | FX_R09.01.04 | `GameMatch.java:91` | each seat its own team | client-core | caught | `WavesGameTest.fourSeatsFly…` |
| WAVE5 | FX_R12.04, FX_R09.01.04 | `DuelSetup.java:68` | "lätta" flies medium | client-core | **survived** | – |
| BANNER | FX_R09.01.04 | `GameView.java:221` | the wave's line never fades | client-core | **survived** | – |
| ENEMY1 | FX_R12.06 | `DuelBot.java:283` | never bombs | ai | caught | 2 `ComputerShipsTest` bomber tests |
| ENEMY2 | FX_R12.06, FX_R06.04.06 | `DuelBot.java:216` | never lays mines | ai | caught | `ComputerShipsTest.theMinelayerLays…` |
| BEH1 | FX_R12.07 | `DuelBot.java:382` | flees toward the threat | ai | caught | `ComputerShipsTest.aShipThatFlees…` |
| BEH2 | FX_R12.07 | `DuelBot.java:371` | escort ignores its ship's attacker | ai | **survived** | – |
| PRIO1 | FX_R12.02 | `DuelBot.java:290-299` | dodge before crash | ai | caught | `BotPriorityTest.keepingOutOfACrash…`, `BotFlightTest`, `MatchDeterminismTest` |
| PRIO2 | FX_R12.02 | `DuelBot.java:300` | service only for hunters | ai | caught | `ComputerShipsTest.aShipOnItsPathDodges…` |
| PRIO3 | FX_R12.02 | `DuelBot.java:295` | dodging only for hunters | ai | caught | the same |
| PRIO4 | FX_R12.02 | `DuelBot.java:300` | no service for guards and escorts | ai | **survived** | – |
| PRIO5 | FX_R12.02 | `DuelBot.java:295` | no dodging for guards and escorts | ai | **survived** | – |
| PATH1 | FX_R12.03 | `DuelBot.java:564` | look-ahead one path step | ai | caught | `DuelBotTest` wall and planet tests, and 5 more |
| PATH2 | FX_R12.03 | `DuelBot.java:591` | no wall margin | ai | caught | only `BotPriorityTest.aBotWithItsHullLow…` (FX_R12.02) |
| PATH3 | FX_R12.03 | `DuelBot.java:591` | walls ignored | ai | did not compile | – |
| PATH3b | FX_R12.03 | `DuelBot.java:591` | walls ignored, with parentheses | ai | caught | `DuelBotTest.aBotCoastingTowardAWall…`, `BotFlightTest`, `DuelLevelsTest` |
| LVL1 | FX_R12.04 | `DuelBot.java:261` | no aim error | ai | caught | `BotLevelsTest.aBotsAimIsOff…` |
| LVL2 | FX_R12.04 | `DuelBot.java:279` | eagerness ignored | ai | caught | `BotLevelsTest.aMoreEagerBot…` |
| LADDER1 | FX_R12.04 | `ai/…/api/Bots.java:38` | every duel bot medium | `:ai:slowTest` (`BotLadderTest`) | caught | "medium won 15 of 40 against easy" |
| LADDER2 | FX_R12.04, FX_R12.06 | `Bots.java:68` | every enemy medium | `:ai:slowTest` (`EnemyLadderTest`) | caught | "medium over easy: more in 0 of 8" |
| FIREPROT | plan proof (FX_R12.10) | `DuelBot.java:246, 281` | fire at a protected ship | ai | caught | `DuelBotTest.noBotFires…`, `ComputerShipsTest.noComputerShipFires…` |
| EPATH1 | FX_R11.23, FX_R12.07 | `EditorPointer.java:297` | path stored reversed | client-core | caught | 2 `EditorShipsTest` tests |
| EPATH2 | FX_R11.23 | `EditorCanvas.java:461-464` | the arrow backwards | client-core | **survived** | – |
| GRP1 | FX_R11.22 | `GroupRows.java:241` | every ship with no group ringed as in hand | client-core | caught | `EditorShipsTest.groupsAreComposed…` |
