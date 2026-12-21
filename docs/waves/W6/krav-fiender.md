# W6 requirement audit: computer ships, laid mines and the mode Waves (`3c6d363`, `4ec9061`, `e9e233c`)

**Auditor:** kravrevisor, 2026-12-02.

**Scope:** the three commits on top of `877ce13` on `worktree-agent-af4c5e3237b617030`, at `e9e233c`:

- set to `klar`: FX_R12.06, FX_R06.04.06 and FX_R09.01.04;
- set to `pågår`: FX_R12.07, FX_R11.22 and FX_R11.23;
- left at `pågår`: FX_R12.02.

The decision note is `docs/adr/0065-computer-ships-their-behaviours-and-the-mode-waves.md`.

This is an audit only. I changed no code, test, data file or requirement in the worktree, and committed nothing. This file is the only file I wrote in the worktree.

## Verdict

- **No Hinder.** There are two Brister and five Noteringar.
- **Shown:** FX_R12.06 and FX_R06.04.06.
- **Shown in part:** FX_R09.01.04. No test shows that the game puts the players on one team (finding 1).
- **The game's drawing of the computer's ships:** no test shows it, and the ADR's list of what is not shown leaves it out (finding 2).
- **The four `pågår` statuses are right.**

## What I ran and read

### Ran (checked)

- **`./gradlew quick` in the worktree.** BUILD SUCCESSFUL.
  - Every test task was up to date. The results are therefore the builder's, from 10:27–10:28 UTC, on the same inputs.
  - kravCheck reported "409 requirements, 142 done, 219 cited by tests".
- **A copy of `e9e233c`.** I made it with `git archive` into my session's scratch folder, outside the worktree.
  - Its `sim`, `ai`, `format` and `client-core` sources are identical to the worktree's (`diff -r`).
  - In it I ran these tests, with 0 failures, at 10:38 UTC: `ComputerShipTest` (11), `ExplosiveTest` (7), `ComputerShipsTest` (13), `WavesGameTest` (3), `FormatsTest` (42) and `BotsFormatTest` (4).
- **Three mutations in that copy.** I reverted each one before the next.
  - **M1.** `GameMatch.java:91` changed so that each seat in the Waves gets its own team. The change is `together && slot < 0 ? 0 : slot`, because error-prone refuses an unused variable. All 269 `client-core` tests pass.
  - **M2.** `DuelSetup.enemyLevel()` (line 68) always gives the middle level. All 269 `client-core` tests pass.
  - **M3.** `GameScene.java:79` skips every slot after the players', so no computer ship is drawn. All 269 `client-core` tests and the 10 quick `client-gdx` tests pass.

### Not run

I ran neither `check`, the render tests nor the slow tests, as asked. For `EnemyLadderTest` I read what the builder's run left behind:

- **`ai/build/test-results/slowTest/TEST-net.force2dev.fysix2.ai.EnemyLadderTest.xml`:** 3 tests, 0 failures, started 10:23:19 UTC, 37.6 s. `BotLadderTest` in the same run: 2 tests, 0 failures.
- **`ai/build/bots/fiender.md` and `ai/build/bots/stege.md`:** both written at 11:23:56 local time.
- **File times:**
  - `assets/levels/vagbrytaren.json` was last written at 11:21:12, and `EnemyLadderTest.java` at 11:22:13. Both are before the run.
  - No file under `ai`, `sim`, `format` or `assets` changed after 11:23:00, outside `build`.
  - `4ec9061..e9e233c` changes only two `client-core` tests and two documents.
- **Assumed** from these times, not from a rerun: the slow result is of this code.

### Read (checked)

- **The requirements.**
  - The diff of `krav.yaml` from `877ce13` holds six status changes and no change of text.
  - The matrix's W6 row (15 / 9 / 13 / 0) agrees with `krav.yaml`.
- **The tests.**
  - The six cited test files in full.
  - `ExplosiveTest`'s mine tests.
- **The code.**
  - `EnemyWaves.java` and `GameMatch.java` in full.
  - The diffs of `Mines.java`, `FreeBodies.java`, `DuelRecording.java` and `GameView.java`.
  - The ship loop of `GameScene.java`.
  - `DuelSetup.enemyLevel`, `Simulations.create`, `Ships.hash`, `BotsV1ToV2` and `editorcore/internal/Checks.matches`.
- **The documents.**
  - ADR `0065` in full.
  - The diffs of `granssnitt.md`, `moduler.md` and `material.md`.
  - The W6 section of `genomforandeplan.md`.
  - `README.md`, the section "Det här fungerar".
- **The data.**
  - The four enemy ship files and `data/weapons/mine.json`.
  - `levels/vagbrytaren.json`. I summed its waves with a short Python script that only reads the file.

### Not checked

- **The human check.** I did not judge whether the enemies are fair or fun, or whether the waves feel harder and harder. That is the wave's human check. No human check is recorded, and none of these requirements names a `manuell:` document.
- **Render images.** I looked at none.
- **Other mutations.** I know nothing that a mutation other than M1–M3 would show.

## Judgements

| Requirement | Status | Judgement | How it is shown, and what is missing |
|---|---|---|---|
| FX_R12.06: the enemy types drone, fighter, bomber, minelayer and cannon turret | klar | **shown** | Each type acts with the shipped data:<br>• The drone and the fighter fire their cannons and shoot a player down (`ComputerShipsTest.java:159-177`).<br>• The bomber's bomb blast hurts a landed player (`:297-326`).<br>• The minelayer lays at least three mines, apart and of its team (`:335-369`).<br>• The turret fires on its own (`:371-388`).<br><br>The game loads all four classes. `WavesGameTest.java:145-196` starts a match on Vågbrytaren, whose waves name all four. `Simulations.create` refuses a match that lacks a class (`Simulations.java:67-76`; shown at `ComputerShipTest.java:139-148`).<br><br>The slow run flies the drone and the fighter in duels at each level, and every type in the waves.<br><br>Missing: no test shows that the game draws them (finding 2). |
| FX_R06.04.06: mines are laid, fall or are anchored, and are set off by nearness | klar | **shown** | • **Laid:** a ship lays a mine behind it, and a round leaves the magazine (`ComputerShipTest.java:445-461`). The minelayer lays them along its path.<br>• **Falls:** a laid mine that is not anchored is below 1 990 e after a second. Without gravity it would stay near 2 000 e (`:491-500`).<br>• **Anchored:** a laid mine sets the same flag as a level's mine (`FreeBodies.java:199`). `ExplosiveTest.java:163-187` shows that this flag holds a mine against gravity and against a blast.<br>• **Nearness:** the mine does not go off before it is armed. Then a foe 35 e away sets it off, and the blast is booked on the layer (`ComputerShipTest.java:462-474`). Ships of the layer's team pass for two seconds (`:477-489`). For a level's mines: `ExplosiveTest.java:189-`. |
| FX_R09.01.04: the mode Waves, 1–4 players together, survive harder and harder attacks | klar | **shown in part** | • **1 to 4 players:** one player at `WavesGameTest.java:78-81`; four seats at `:145-175`.<br>• **The waves:** they come in order with their pauses. The players win at the last wave or when the time is up, and lose when none of them is left (`ComputerShipTest.java:261-369`).<br>• **Harder and harder:** the shipped level's waves send 75, 240, 315, 365, 595 and 810 of hull plus shield. I recomputed these numbers (`WavesGameTest.java:114-143`).<br>• **The slow run:** it played 24 whole matches of the Waves with four bots on one team.<br>• **Display, results and recording:** `WavesGameTest.java:52-112` and `:176-195`.<br><br>**Missing:** that the game puts the players on one team. M1 survives (finding 1). |
| FX_R12.07: the builder gives each ship a behaviour in the editor | pågår | shown in part; status right | Shown: the data, the simulation's check of what a ship names, and the five behaviours flown by bots. The editor offers the behaviour as a choice. Path, zone and escort are typed as text, and no tool draws paths (ADR line 133). `pågår` is right. |
| FX_R11.22: an editor tool for groups of ships | pågår | not shown; status right | There is no tool and no test. Only the data exists (`group` and `WaveDef`). |
| FX_R11.23: an editor tool for drawing paths | pågår | not shown; status right | There is no tool and no test. Only the data exists (`PathDef`). |
| FX_R12.02: the priority order | pågår | shown in part; status right | "Do the task" is now shown. Path, guard and escort fly as tasks, and a path through a planet gives way to crash avoidance (`ComputerShipsTest.java:390-630`). The pairs that are still missing are those the builder names. I did not look further. |

**Tags.** Every tagged test shows a part of the requirement it names, and no test is tagged in advance. Four tags are thin; see finding 6.

## Findings

### 1. Nothing shows that the game puts the players of the Waves on one team. **Brist**

**What.**

- **The code:** `GameMatch.java:78-91` puts every seat on team 0 in the Waves, and `DuelRecording.java:137` does the same for playback.
- **The client tests:** none reads a team. A search for `team()` in `client-core/src/test` finds nothing.
- **The mutation:** M1 gives each seat its own team, and all 269 `client-core` tests still pass. Among them is `WavesGameTest.fourSeatsFlyTheWavesTogetherAndTheMatchPlaysBack`, whose name says "together".
- **The playback check:** it does not catch the change either. I found no team in the state sum (`Ships.java:432-477`). With the players doing nothing for 13 seconds, the live run and the playback did not diverge.
- **The simulation test:** its "one team" assertion (`ComputerShipTest.java:315-317`) checks teams that its own helper set (`:48`). It shows that the simulation plays four players on one team, not that the game puts them there.
- **The ADR:** line 142 says that the client test shows "four seats flying the waves together".

**Why it matters.** "Tillsammans" is part of the requirement's text. Suppose each player had a team of its own: seat 2 would then be on team 1, the computer's team. The enemies would leave that player alone, and a bot in a player's seat would hunt its fellow players. No test would notice.

**Fix.** Add one assertion to `fourSeatsFlyTheWavesTogetherAndTheMatchPlaysBack`: slots 0–3 have the same team, and slot 4 (the first wave's ship) has another.

### 2. No test shows how the game draws the computer's ships, and the ADR does not list this as unshown. **Brist**

**What.**

- **The code:** `GameScene.java:86-94` draws a computer's ship with the outline of its class, in `COMPUTER` (the embers' colour, `:151-154`). `GameView.java:247-253` gives it exhaust. Both places cite FX_R12.06.
- **The mutation:** in M3 no computer ship is drawn at all. The 269 `client-core` tests and the 10 quick `client-gdx` tests still pass.
- **A search:** no test names `GameScene`, `COMPUTER` or `shapeOf`.
- **The probe level:** `client-gdx/src/test/resources/probe/objects.json` has `"enemies" : [ ]`, so the render tests in `check` draw no computer ship either. I checked this by reading and did not run them.
- **The ADR:** line 121 describes the drawing. Line 143, "Not shown by a test here", names the colour of the shots and the editor's drawing, but not the ship itself.

**Why it matters.**

- A player meets the enemy types only on the screen.
- A list of what is not shown tells the reader that everything else is shown. CLAUDE.md rule 1 forbids a document to say that something works when it is not shown.
- I judge FX_R12.06 shown because its text asks that the types exist, and the simulation and bot tests show that for all five. Whether that is enough for `klar` while no test shows that the enemies can be seen is a fair question for the gate.

**Fix.** Do one of the following:

- Add a test: in a match of the Waves, once the first wave is in, a pane holds a ship polygon in `Palette.EMBER` with the drone's four vertices.
- Or add "the drawing of a computer ship" to line 143 of the ADR.

### 3. Nothing shows that the enemies' difficulty chosen in the setup reaches their ships. **Notering**

- **The mutation:** M2 survives (`DuelSetup.java:67-69`, `GameMatch.java:121`).
- **What the test shows:** `WavesGameTest.java:70-77` shows only that the row offers medel, svåra and lätta.
- **What the ADR says:**
  - Line 120 says that the row "chooses how hard the computer's ships fly".
  - Line 142 counts "the enemies' difficulty chosen in the setup" among what the test shows. That is true of the choosing, but not of its effect.
- **The recording:** it does not carry the enemies' level. The playback does not need it.
- **Which requirement it bears on:** FX_R12.04, which has been `klar` since `0063` and is outside this audit.
- **Suggestion:** after "svåra" is chosen, assert the level of the `ComputerBot` pilots, or let the recording's header name it.

### 4. "Harder and harder" is a property of the shipped level, measured by hull and shield. **Notering**

- **The mode:** `EnemyWaves.java:65-87` sends a level's waves in the order given and does not make them harder. A builder's level may send weaker waves later. Neither the format, the simulation's check nor the editor says so.
- **The measure:** `WavesGameTest.java:114-143` sums hull and shield and leaves out weapons. Wave 4's bomber counts with its 240 of hull and shield, not with its bombs.
- **The ADR:** it says this openly (line 102) and asks the customer about an endless mode (question 1).
- **The human check:** whether the waves feel harder is for the human check to judge.

### 5. The limit on enemy deaths by planets and walls counts ships, but the plan counts matches. **Notering**

- **The plan:** its proof for W6 is "Botar dör av planeter och väggar i högst en angiven andel av matcherna" (`genomforandeplan.md:304`).
- **The test:** `EnemyLadderTest` holds the waves to 2.5 % of the ships that came in (`:78`).
- **Counted by the plan's unit**, `fiender.md` gives:
  - 4 of 8 matches with such a death at easy;
  - 1 of 8 at medium;
  - 2 of 8 at hard.
- **The ADR:** line 153 explains the choice.
- **To decide:** the customer should confirm both the unit and the 2.5 %.
- **Which requirement it bears on:** mostly FX_R12.03, which is tagged on the same test as FX_R12.06.

### 6. Four assertions or tags claim a little more than they check. **Notering**

- **`ComputerShipTest.java:511-512`.**
  - The assertion `laid >= 1` carries the message "laid again once one was gone or set off". With `maxLive` at 2 and one mine lying, the second mine alone meets it.
  - By my reading, no mine is gone or set off in that loop. I did not instrument it.
  - The requirement does not need this. Correct the message, or assert a third mine after one is gone.
- **`ComputerShipsTest.java:374`.**
  - It compares `BotWorlds.ENEMY_TYPES` with the ids read from files named after the same list. It fails only if a file is missing or has the wrong id.
  - That the game has the classes is better shown by `WavesGameTest` starting Vågbrytaren.
- **`ComputerShipTest.aComputerShipNeitherWinsNorLosesTheDuel` and `aMatchIsRefusedWhenAComputerShipCannotFlyThere`.** Both are tagged FX_R12.06. They show rules for computer ships, not an enemy type. That is a thin but fair part.
- **`EnemyLadderTest.harderEnemiesTakeMoreFromThePlayersOfTheWavesThanEasierOnesAtEachStep`.**
  - It is tagged FX_R09.01.04, but it measures the difficulty levels, not "harder and harder" within one match.
  - What it does show of FX_R09.01.04 is whole matches of the Waves with four players on one team. That is a fair part.

### 7. A point to check before FX_R12.07 is set to `klar`. **Notering**

- **The test:** `aGuardGoesIntoItsZoneAndTakesOnOnlyAShipInsideIt` (`ComputerShipsTest.java:492-540`).
- **The set-up:** the player outside the zone sits about 600 e from the guard's straight way into it. That is the edge of `notice`, which is 600 e.
- **What it tells apart:** a guard from a hunter, yes. But it may not tell "only inside the zone" from "inside the zone or within notice".
- **Not checked:** I did not test this with a mutation.

## What I checked and found in order

- **ADR `0065`.**
  - The class table matches the four ship files: radius, hull and shield, turn rate and weapons. The acceleration at full load is within the stated "about".
  - The shipped mine matches `mine.json`, and the six waves match `vagbrytaren.json`.
  - The measurement table and the ladder numbers from `0063` (38 and 36 of 40) match `fiender.md` and `stege.md`.
  - "No reference sum changed" holds: no determinism test and no replay sample changed between `877ce13` and `e9e233c`.
  - What line 143 says is not shown is true as far as it goes. The ADR says more than the tests show only where findings 1 and 2 say.
- **`granssnitt.md`, `moduler.md` and `material.md`.** They describe the parts and make no claim that anything works.
- **README.** The section "Det här fungerar" has no W6 row and makes no claim about W6, so there is nothing to strike.
- **`docs/waves/W6/`.** It holds only the earlier reviews of the bots. No document there claims that the Waves work.
