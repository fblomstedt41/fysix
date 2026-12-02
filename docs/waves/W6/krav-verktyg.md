# W6 requirement audit: the editor's paths, groups and waves, and the priority order (`328fa54..49a0c52`)

**Auditor:** kravrevisor, 2026-12-02.

**Scope:** the six commits `b94901d`, `4e58784`, `12ebba9`, `b9906c8`, `f1c6a63` and `49a0c52` on `worktree-agent-a4fa280e827097282`, on top of `328fa54`.

- **Set to `klar`:** FX_R12.02, FX_R11.23 and FX_R12.07.
- **Left at `pågår`:** FX_R11.22.
- **Newly tagged:**
  - FX_R12.04, FX_R09.01.04, FX_R12.06 and FX_R14.19 in `WavesGameTest`;
  - FX_R15.02 in `AudioTest`, through its changed content;
  - FX_R07.04 and FX_R11.06 in `SchemaTest`, through its changed content;
  - FX_R09.01.04 on the two group tests in `EditorShipsTest`.

The decision note is `docs/adr/0066-the-editors-paths-groups-waves-and-behaviours.md`, together with its addendum.

This is an audit only. I changed no code, test, data file or requirement in the worktree, and I committed nothing. This file is the only file I wrote in the worktree. My run was cut short, so some planned checks were not made. They are listed under "Not run".

## Verdict

- **No Hinder.** I found one Brist and five Noteringar.
- **FX_R12.02 is shown in part (finding 1).**
  - Shown: the order between the rungs, with "attack" standing for rung 4.
  - Not shown: that keeping out of fire and refuelling or repairing come before a computer ship's **task**.
  - Two faults that break those pairs survive every quick `ai` test. One of them also survives the slow enemy ladder.
  - The ADR's sentence "the whole order is shown" says more than the tests show.
- **Shown:** FX_R11.23 and FX_R12.07.
- **FX_R11.22 is right at `pågår`.**
- **Findings 2, 3 and 7 of `krav-fiender.md` are taken up.**
  - Finding 7 is resolved. I checked it with a mutation.
  - Finding 2 is resolved. I checked it by reading.
  - Finding 3 is resolved for "hard" and "medium", but not for "easy" (finding 2 below).

## What I ran and read

### Ran (checked)

- **`./gradlew quick` in the worktree, 17:11 UTC.**
  - Result: BUILD SUCCESSFUL. Every test task was up to date, so the results are the builder's, on the same inputs.
  - kravCheck: "409 requirements, 145 done, 221 cited by tests".
- **A copy of `49a0c52`.**
  - Made with `git archive` into my session's scratch folder, outside the worktree.
  - Its `ai`, `sim`, `format`, `editor-core`, `client-core`, `session`, `testkit`, `assets` and `client-gdx` are identical to the worktree's (`diff -r`, without `build`).
  - In it, at 17:11–17:12 UTC, these tests ran with 0 failures:
    - `BotPriorityTest` (6);
    - `ComputerShipsTest` (13);
    - `PathsAndGroupsTest` (11);
    - `SchemaTest` (4);
    - `AudioTest` (21);
    - `EditorShipsTest` (5);
    - `TextWalkTest` (1);
    - `WavesGameTest` (5).
  - The `editor-core` results came from the build cache. Gradle stores them under a key made from the inputs, so they are of the same inputs.
- **Mutations in that copy.** I planted each fault alone and put the file back after each run (checked with `cmp`).

| # | Fault planted | Where | Run | Result |
|---|---|---|---|---|
| P1 | Dodging is checked before keeping out of a crash | `DuelBot.think`, lines 290–299 | `BotPriorityTest`, `ComputerShipsTest` | **caught**: `keepingOutOfACrashWinsOverDodgingFire`, "easy at step 192 expected AVOID_CRASH but was AVOID_SHOT" |
| P2 | Service is checked before dodging | `DuelBot.think`, lines 295–304 | same | **caught**: `dodgingFireWinsOverGoingToAPadForRepair`, "easy expected AVOID_SHOT but was SERVICE" |
| P3 | Only a hunter refuels or repairs; a ship with a task never does | `DuelBot.think`, line 300 | all 50 quick `ai` tests; slow `EnemyLadderTest` | **survives both** |
| P4 | Only a hunter dodges fire; a ship with a task never does | `DuelBot.think`, line 295 | all 50 quick `ai` tests; slow `EnemyLadderTest` | **survives the quick tests**; the slow ladder fails "medium over easy: more in 4 of 8" |
| P3+P4 | Both together | – | slow `EnemyLadderTest` | the same ladder failure |
| P5 | A guard also attacks a ship within notice outside its zone | `DuelBot.guard`, line 357 | `ComputerShipsTest` | **caught** by the sharpened test ("in its zone: 10641.7, 10112.7"); **survives** with the player put back at the old place `(11_200, 10_600)` |

- **The unmutated slow `EnemyLadderTest`:** 3 tests, 0 failures (17:17 UTC, 50.7 s). So the ladder failures under P4 come from P4.

### Not run (my run was cut short)

- **Client mutations I had prepared:**
  - C1: the path's arrow reversed in `EditorCanvas.pathLine`.
  - C2: "lätta" enemies flying at medium (`DuelSetup.enemyLevel`).
  - C3: the wave's line never fading (`GameView`).
  - C4: `krav-fiender.md`'s M1 again, each seat of the Waves on a team of its own (`GameMatch.java:91`).
  - Findings 2 and 5 rest on reading for these.
- **The builder's planted faults:** I did not rerun the editor's twelve, the three against the drawing of a computer ship, or the two against the wave's line and sound. The two priority faults I did rerun (P1 and P2).
- **Builds:** I ran neither `check`, the render tests nor `./gradlew labb`. The ADR's "59 of 59", "6 of 6" and the two failing render images are its own word.

### Read (checked)

- **The requirements.**
  - The diff of `krav.yaml` holds three status changes (FX_R11.23, FX_R12.02 and FX_R12.07, from `pågår` to `klar`) and no change of text.
  - The matrix's W6 row (15 / 12 / 15 / 0) agrees.
- **The tests.**
  - `BotPriorityTest` and `AlteredView` in full.
  - The behaviour tests of `ComputerShipsTest` (lines 390–640).
  - `EditorShipsTest` and `PathsAndGroupsTest` in full.
  - The diffs of `WavesGameTest`, `AudioTest`, `SchemaTest`, `TransformTest` and `ClientFixtures`.
- **The code.**
  - `DuelBot.decide`, `think`, `task`, `guard`, `escort` and `service`.
  - `Orders.duel`, where a duel bot's behaviour is `hunt`.
  - `DuelSetup.enemyLevel` and its row.
  - The diffs of `EditorCanvas` and `GameView`.
  - `GameMatch.java:75-95`.
- **The documents.**
  - ADR `0066` with its addendum.
  - The diffs of `0065`, `granssnitt.md`, `moduler.md` and `material.md`.
  - `README.md`, the section "Det här fungerar".
- **The data.** The shipped level `vagbrytaren.json`, read by a script that only reads it:
  - 6 ship hunters, 2 ships on the path `ringen`, 2 escorts;
  - one pad.

### Not checked

- **The human check.** I did not judge how the window feels, whether the group tool is understood, whether a path's arrow is clear, or how the wave's sound sounds. No human check is recorded, and none of these requirements names a `manuell:` document.
- **Render images.** I looked at none.

## Judgements

| Requirement | Status | Judgement | How it is shown, and what is missing |
|---|---|---|---|
| FX_R12.02: the priority order (crash, shots, refuel or repair, task or attack, patrol) | klar | **shown in part** | **Shown, one rung against the next, at every level:**<br>• crash over shots (`BotPriorityTest.java:109-150`; P1 caught);<br>• shots over service (`:152-175`; P2 caught);<br>• service over attack (`:337-380`, from `0063`);<br>• a task over patrol (`ComputerShipsTest.java:412-428`).<br><br>**Also shown:**<br>• crash over attack (`BotPriorityTest.java:44-85`);<br>• shots over attack (`:235-254`);<br>• crash over a task (`ComputerShipsTest.java:604-630`).<br><br>**Missing:** shots over a task, and service over a task. P3 and P4 survive the quick suite (finding 1). |
| FX_R11.23: an editor tool to draw paths that ships can follow | klar | **shown** | **The tool** (`EditorShipsTest.java:78-133`):<br>• key Y takes it;<br>• one point is refused with a word;<br>• Enter ends the path open, and a click on the first point ends it as a loop;<br>• the path is drawn in the computer's colour, open or closed, and is in the object list;<br>• its points are dragged, added on a side (but not on the open side back to the first point) and removed, and undone.<br><br>**Followed:** a loop drawn with the mouse, and a ship told in the panel to follow it, are flown point after point in order and round again in a test play (`:135-174`).<br><br>**The logic** (`PathsAndGroupsTest.java:59-118`, `:351-379`):<br>• edits;<br>• saving and reading back;<br>• the object list;<br>• the mirror image keeping the order of its points;<br>• the fewest points equal to the format's. |
| FX_R12.07: the builder gives each ship a behaviour: path, guard, escort, hunt, flee | klar | **shown** | **The editor** (`EditorShipsTest.java:176-251`):<br>• "jaga" is a new ship's behaviour, and it names nothing;<br>• "följ väg", "vakta zon", "eskortera" and "fly" are each chosen in the panel;<br>• what a behaviour names is chosen among the level's paths, zones and other ships;<br>• a change of behaviour lets the old name go, and undo brings it back;<br>• the check lists a missing path and goes to the ship.<br><br>**The rule, editor and check together** (`PathsAndGroupsTest.java:146-219`, `:283-325`):<br>• rename and copy carry the names;<br>• the editor and the check agree on which field each behaviour names.<br><br>**The five behaviours flown:** `ComputerShipsTest.java:390-602`. The guard test now tells "only inside the zone" from "within notice" (P5).<br><br>**From the editor into play:** the path, end to end. The other four reach play through the same `EnemyDef` field (finding 4). |
| FX_R11.22: an editor tool to compose groups of ships "som en händelse kan skicka in" | pågår | shown in part; **status right** | **Shown:**<br>• the group tool (U);<br>• adding a ship and taking it out;<br>• the ring round the group in hand;<br>• the group's panel, its rename (`RenameGroup`) and its waves;<br>• the level's wave rows with their order;<br>• a group composed with the tool comes in with its wave in a test play (`EditorShipsTest.java:253-384`; `PathsAndGroupsTest.java:237-281`, `:327-349`).<br><br>**Not shown:** that an event sends a group. Events come in W7, and the ADR asks the customer whether a wave counts as one (question 1). |

**Tags on requirements that are not `klar` in this part, or were `klar` before it:**

- **FX_R12.04 and FX_R09.01.04: `theEnemiesDifficultyChosenInTheSetupIsTheOneTheirPilotsFlyAt`.** A fair part. It tells "svåra" from "medel". It does not choose "lätta" (finding 2).
- **FX_R12.06 and FX_R14.19: `aComputerShipIsDrawnWithItsClassesOutlineInTheEmbersColour`.**
  - A fair part. Before the wave, no outline is in the embers' colour. With the drone in play, exactly one is, with the drone's side ratios within 0.01.
  - This answers `krav-fiender.md` finding 2. I checked it by reading only; I did not rerun the builder's three mutations.
- **FX_R09.01.04: the line "Våg 1 av 1 är här!   Fiender 1"** (`WavesGameTest.java:99`). It shows that the line appears. It does not show that the line goes after `waves.bannerSeconds` (finding 5).
- **FX_R15.02: `AudioTest.everyEventHasASoundOfItsOwn`.** The wave is heard as `Sound.WAVE`, with pan 0 and the sound's own volume, and no two sounds share a file. A fair part; the requirement stays `pågår`.
- **FX_R07.04 and FX_R11.06: `SchemaTest`.**
  - The "awaiting tools" exception is gone.
  - `PathDef.points`, `PathDef.loop`, `LevelDef.waves`, `waves.0.groups` and `waves.0.pause` are changed and read back from the saved file.
  - Both requirements stay `pågår`, which is right.
- **FX_R09.01.04: the two group tests in `EditorShipsTest`.** `aGroupComposedInTheEditorComesInWithItsWaveInATestPlay` shows a wave sending its group into play, which is a fair part. `groupsAreComposedByClickingShipsAndTheWavesSendThem` is the editor's work only, and its part is thin (finding 6).

## Findings

### 1. The order is not shown for a computer ship's task: neither shots before the task, nor refuelling or repair before it. **Brist**

**What.**

- **The requirement:** FX_R12.02's fourth rung is "utför uppgift eller anfall". `DuelBot.think` (lines 290–311) checks crash, then shots, then service, then `task(...)`, which holds both the attack and the tasks of path, guard, escort and flee, and last patrol.
- **What the tests set against rung 4:** the rungs above it are set against the attack only (`BotPriorityTest`), and against a task only for the crash (`ComputerShipsTest.aShipWhosePathCrossesAPlanetKeepsClearOfIt`).
- **P3:** service only for hunters. A ship on a path, a guard, an escort or one that flees then never refuels or repairs. It survives all 50 quick `ai` tests and the slow `EnemyLadderTest`.
- **P4:** dodging only for hunters. Such a ship then flies on through fire. It survives all 50 quick `ai` tests. Only the slow ladder notices it, through its statistical assertion "medium over easy: more in 4 of 8". That test is not tagged FX_R12.02 and does not show the order. The unmutated ladder passes.
- **The ADR** (section "The priority order", last point) says that "the whole order is shown, one step against the next".

**Why it matters.**

- The task is what computer ships fly. The shipped level Vågbrytaren has two ships on a path, two escorts and a pad.
- A regression that let those ships ignore fire or skip repair would not be caught by any test of the requirement.
- Under rule 1, a requirement is `klar` only when the whole of it is shown.

**Fix.** Add two tests to `BotPriorityTest`, in the manner of the two new ones, with a computer ship whose behaviour is `path`, made with `Bots.computer` or through `Orders.of`:

- shown `AlteredView` with its shield gone and a shot coming, it chooses `AVOID_SHOT` rather than `TASK`;
- with its hull set low in the cave with a repair pad, it chooses `SERVICE` rather than `TASK`.

Until then, put FX_R12.02 back to `pågår`, or narrow the ADR's claim.

### 2. The test of the enemies' difficulty does not choose "lätta". **Notering**

- **The test:** `WavesGameTest.java:206-217` plays "svåra" and "medel".
- **The code:** `DuelSetup.enemyLevel()` (`DuelSetup.java:67-68`) maps the row's index into `BOT_LEVELS`. The row's text is chosen by a separate `switch` (`:393-397`).
- **The fault:** a mapping that flies "lätta" at medium would not be caught by this test. I assume this from reading; I did not run C2.
- **Which requirement it bears on:** FX_R12.04, which is shown by other tests. `krav-fiender.md`'s finding 3 is answered for two of the three levels.
- **Suggestion:** a third run with "lätta", where the bots' data make the easy level think slowly instead.

### 3. `krav-fiender.md` finding 7 is resolved. **Notering**

- **Before:** P5 passed the guard test with the player at its old place.
- **Now:** P5 fails the test as it now stands: the guard leaves its zone after the player 350 e from its way in (`ComputerShipsTest.java:497-502`).
- **The ADR:** what it says of this is what I found.

### 4. Only the path is played from the editor end to end. **Notering**

- **What is played:** a path chosen in the panel is flown in a test play (`EditorShipsTest.java:135-174`).
- **What is not:** "vakta zon", "eskortera", "jaga" and "fly" chosen in the panel are shown to set `EnemyDef` (`:176-251`), and the `ai` tests fly those behaviours from an `EnemyDef` (`ComputerShipsTest`). Nothing between the editor's level and the pilot is specific to one behaviour. So I judge the chain shown, by composition.
- **Suggestion:** a test play with a guard, if the gate wants the chain shown directly.

### 5. Two things the ADR builds are described but not shown, and not listed as unshown. **Notering**

- **The path's arrow.** The ADR's "The path tool" says the canvas draws "an arrow along its first side the way it is flown" (`EditorCanvas.java`, `pathLine`). `EditorShipsTest` checks the path's line and closedness, not the arrow. A search of the tests finds `HeadedLine` or `arrow` only in older test files, which I did not read for a path's arrow. I prepared a mutation reversing it (C1) but did not run it.
  - Why it matters: the arrow is how the builder sees which way a ship flies the path, which is part of "vägar som skepp kan följa". The ADR's "Not judged" names whether the arrow is *clear*, not that no test shows it is drawn or which way it points.
- **The wave's line lasting `waves.bannerSeconds`.** The test asserts that the line appears (`WavesGameTest.java:99`), not that it goes. The ADR's "What the tests show" says only "the display's line while the wave comes in". That is accurate, but the 3 s is not shown. I did not run C3.

### 6. One FX_R09.01.04 tag is thin. **Notering**

- `EditorShipsTest.groupsAreComposedByClickingShipsAndTheWavesSendThem` shows the editor's group tool and wave rows. It shows no match of the mode Waves.
- The editor's waves are a part of the mode only in that a level for it can be built. That is a thin but defensible part. The test beside it, which plays the wave, carries the tag better.

## What I checked and found in order

- **ADR `0066`.**
  - The priority faults it lists were caught when I planted them (P1, P2), and so was the guard's (P5).
  - "Two pairs at every level" holds: both tests loop over `BotWorlds.LEVELS`.
  - The editor's behaviour, path and group sections match what `EditorShipsTest` and `PathsAndGroupsTest` assert.
  - "FX_R11.22 stays `pågår`" matches `krav.yaml`.
  - It says more than the tests show only where findings 1 and 5 say.
- **"No reference sum changed."** No determinism test and no replay sample is among the changed files. `MatchDeterminismTest` passed in my runs. The only `sim` change is `LevelRules.java`, the check of a level's names.
- **`granssnitt.md`, `moduler.md`, `material.md` and the `0065` status line.** They describe the parts and claim nothing works.
- **README.** "Det här fungerar" has no W6 row and was not changed in this part. There is nothing to strike.
- **`krav-fiender.md` finding 1** (the Waves' players on one team). It was fixed in `54c0a99`, before this part, by the simulation refusing such a match. I did not rerun its mutation here (C4).
