# W8: architecture review of the merge of parts A and B

Reviewer: `arkitekturvakt`. Date: 2026-12-09. Tree reviewed: `b8846c2` (merge `8d6eec5` of part A `d057491` and part B `c9757d0`, then the tests in `b8846c2`). Base of both parts: `ee4ac97` (W7's gate).

Scope, as asked: where the two parts meet. That covers tuning format 8, the recording's setup line, `sim.api` `SimEvent`, the rows of `docs/arkitektur/granssnitt.md` and `moduler.md` they touch, and whether `client-core`'s merged classes hold game rules or cross a module boundary.

Severity: **Brist (must-fix)** means it should be fixed in the wave. **Notering (note)** means record it or fix it when convenient. No finding is a **Hinder** today. Finding M1 becomes one if the gate is reached without the decision note.

## What was done, and what was not

**Checked (read or diffed myself):**
- `git show --cc 8d6eec5`: every hunk the merge resolved differently from both parents (21 files). I read the hunks in `format`, `sim`, `ai`, `client-core`, the test fixtures and the two architecture documents.
- `git diff ee4ac97 HEAD` over `build.gradle.kts`, `settings.gradle.kts`, `build-logic/`, `archtest/`, `tools/` and every module's `build.gradle.kts`: **empty**. In W8 no build rule, archtest rule or hook was changed, weakened or switched off.
- Full reads: `TuningV7ToV8`, the name lists and checks in `Tuning`, `World.stateHash`, `DuelRecording`, `SimEvent`'s header, `MatchSetup`'s changes, and the team and class parts of `DuelSetup`, `GameMatch`, `GameScene` and `GameView`. Also `docs/adr/0080`, `docs/adr/0081` and `docs/adr/README.md`.
- Searches:
  - imports of another module's `internal` in `client-core`, `ai`, `editor-core` and `session` main code: none;
  - `HashMap`, `HashSet`, `Math.`, threads, parallel streams, clock reads and non-final statics in `TeamPlay`, `Abilities`, `Combat` and `TeamTasks`: none;
  - every reference to `0082`/`0083`;
  - every consumer of the seven new `SimEvent` records.

**Not done:**
- `./gradlew quick` and every other Gradle task were **not run**, because the caller said a soak run is using the build.
- So I have not seen the merged tree compile or pass. I have not seen the reference sums of `0080` hold after the merge, and I have not seen `TeamClassesGameTest`, `TeamKitTest` or `TeamBalanceTest` pass.
- Wherever this report says "antaget" (assumed), it is reasoning from the code, not a run.

## State per module

| Module | State after the merge |
|---|---|
| `format` | Consistent. `FormatVersion` gives level 8, tuning 8, ship 4 and weapon 4 (`FormatVersion.java:26,36,43,50`). `Formats` lists `LevelV7ToV8`, `WeaponV3ToV4` and `ShipV3ToV4`. `TuningV7ToV8` adds seven names, part A's five and then part B's two, with values equal to the shipped file's (120, 6, 15, 160, 0.012, 4, 3). The v7 sample `data/v7/tuning.json` is byte for byte W7's shipped `assets/data/tuning.json` (`git diff ee4ac97:assets/data/tuning.json HEAD:format/src/test/resources/data/v7/tuning.json` is empty), so it really is a version 7 file. The shipped file is version 8 with 116 values, matching `granssnitt.md:17`. The only problem: the decision behind "one version" is in a note that does not exist (M1). |
| `sim` | Consistent. `Tuning.NAMES` holds 76 names, A's five then B's two (`Tuning.java:245–325`), and `TEAM_NAMES ⊂ NAMES` (`:330`). `get`, `set` and `problem` cover all seven. `World.stateHash` (`World.java:905–909`) sums A's five always and B's two only when `teamPlay.on`, which is final and comes from `setup.teamMode()`. That is what `0080` (sums moved) and `0081` (team names only in a team mode) each say. `SimEvent` permits 33 records, A's `Beamed`, `Jumped` and `ShieldPulsed` and B's `ObjectTaken`, `ObjectDropped`, `FlagReturned` and `Scored`, all with Javadoc. Stale Javadoc: M4. Undecided interplay between the parts: N5. |
| `ai` | `Bots.duel` has two overloads: the cannon-only one of W7 and the kit one of `0080`. The game's bots, team modes included, use the kit one (`GameMatch.java:188`). The team balance proof uses the cannon-only one (M3). `TeamTasks` touches `DuelBot` only through its four agreed points; the merged `DuelBot.decide` ORs the tether button after the ability button. |
| `session` | No main code changed in W8. The recording's format stays inspelningsformat 2; the setup line's grammar is `client-core`'s. |
| `client-core` | Slots are written as `lives:ABILITY:rounds:who:class`, with `:team` after the class in a team mode (`DuelRecording.java:187–203`). Old lines with 2, 3 and 4 fields read as before: fighter, and team `0` in Waves or else the slot. A mission line is W7's four fields (`:161`). A part B line from before the merge (team as the fifth field) is refused cleanly, because the team number is not a class id (`:297–299`). The places after the seats fly the fighter (`DuelSetup.java:343–349`) and are drawn in their class's outline in no player's colour (`GameScene.java:132–142`, `GameView.java:787–797`). The team display and results read `WorldView.teams()` and `MatchStatus.winner`. No boundary is crossed. Rules repeated from `sim`: N4. Parser laxness: N3. |
| `editor-core` | Outside this scope. Part B only; nothing the merge resolved. |
| Documents | `granssnitt.md` and `moduler.md` were merged by hand. Both cite `0083` six times. Part B's api additions sit in three malformed rows rather than in the rows of the types they change (N1). The lab row is out of date (N2). |

## Findings

### M1 — The merge's decisions cite `docs/adr/0083`, which does not exist. **Brist (must-fix)**

- **What:** `docs/adr/` ends at `0081` (`git ls-tree HEAD docs/adr/`). There is no `0082` or `0083`, yet `0083` is cited 16 times:
  - `format/.../api/FormatVersion.java:34`
  - `format/.../internal/TuningV7ToV8.java:8`
  - `client-core/.../internal/DuelRecording.java:185,201,314`
  - `DuelSetup.java:347,774`
  - `GameScene.java:133`
  - `GameView.java:789`
  - `docs/arkitektur/granssnitt.md:17,29,47`
  - `docs/arkitektur/moduler.md:25,27,29`
  - the tests `ai/.../TeamKitTest.java:28` and `client-core/.../TeamClassesGameTest.java:25`
- **Decisions recorded nowhere:**
  1. Tuning format 8 is one version of seven names, in the order A then B. Its state-sum rule is not the same for the two parts: A's names are always summed, B's only in a team mode.
  2. The recording slot `…:who:class:team`. On its own branch, part B wrote the team as the fifth field. The merge moved it to the sixth, which is a change to a file format.
  3. The places after the seats fly the fighter and are drawn in their own class.
  4. Every class is offered in the team modes, which completes FX_R13.10.
  5. The team modes' bots fly with their class's kit.
- **Why it matters:** FX_R18.25 and `CLAUDE.md` require a decision note with every change to an api package or file format. The pre-commit hook (`tools/hooks/pre-commit:23–30`) only checks that *some* file under `docs/adr/` is staged. In the merge that file was `0081`, which arrived from part B, so the hook could not catch this.
- **Fix:** Write `0083`, or dated addenda to `0080` and `0081` as `docs/adr/README.md` allows, with the five decisions above, the reconciliations in M2, and the pending `lab-screen.png` approval (`0080:151` and `0081:159` each predict a different number, and neither holds after the merge).
- **Build rule (machine-checkable):** add a source rule in `archtest`, or a `kravCheck` step. Every `docs/adr/NNNN` in source, and every backticked four-digit `NNNN` in `docs/arkitektur/*.md`, must name an existing `docs/adr/NNNN-*.md`. Plant one fault: a reference to a missing number.

### M2 — `0080` and `0081` say things the merge has made untrue, with no addendum. **Brist (must-fix)**

- **What:**
  - `0081:152`: "A recording of a match of W6's or W7's modes is written word for word as before." Since the merge every match slot carries `:class` (`DuelRecording.java:113` passes `withClass = true` for every match; `0080:138`).
  - `0081:152`: "No reference sum moved." After the merge, part A's five names moved every sum (`0080:51–57`).
  - `0081:74`: "each slot its team". It now comes after the class.
  - `0081:104`: the balance "flying the fighter". That was with the only bot part B had, and the game no longer fields it (M3).
  - `0081:167`: "here every ship is the fighter". Superseded.
  - `0080:132` and `:153`: FX_R13.10 "stays in progress until they [the team modes] are". `b8846c2` has set it done.
- **Why it matters:** a reader of the notes in force gets the recording format, the reference sums and the team modes' classes wrong. The rule in `docs/adr/README.md`: an old note is not edited; it gets an addendum, or a new note that replaces it, with its status line pointing there.
- **Fix:** resolve these in the same `0083` or in addenda (M1).

### M3 — The team balance proof measures a bot the game does not field. **Brist (must-fix)**

- **What:** `TeamBalanceTest` (tagged `slow`; marked `@Krav` FX_R09.01.05–.09 at `TeamBalanceTest.java:54`; the plan's proof of 50 ± 5 %) plays bots made by `TeamMatches.java:100`. That calls `BotWorlds.bot` (`BotWorlds.java:107`), which is `Bots.duel(bots, level, fighter(), cannon(), seed)`, the cannon-only overload. In the game, every bot of a team match, free places included, is `Bots.duel(data.bots, level, ship, data.weapons(), slot)` (`GameMatch.java:188`), the kit overload: the fighter's bomb and its afterburner. `TeamKitTest` (`b8846c2`) shows kit bots taking flags and scoring in Strid, but it measures no share, and it covers neither Samlarkamp, Boll nor Håll zonen.
- **Why it matters:** the automatic proof of the wave is about bots that are not the game's. The levels are mirrored and the slots swapped, so the share probably stays near 50 % with the kit bot. That is *antaget*: I have not shown it.
- **Fix:** either run `TeamBalanceTest` with the kit overload and record the new table, or record in `0083` why the cannon-only measure stands.
- **Build rule:** make the team tests get their bots from one fixture that calls the same `Bots.duel(…, List<WeaponDef>, …)` overload as `GameMatch`, so the two cannot drift apart again.

### M4 — `MatchSetup`'s Javadoc states a start rule the code no longer keeps. **Brist (must-fix)**

- **What:** `sim/src/main/java/net/force2dev/fysix2/sim/api/MatchSetup.java:19`: "`@param pilots` … slot i starts at the level's start point i". In a match of two teams each ship starts at a start point of its own team, in slot order (FX_R07.03.16; `0081:35`; `World.java:236` → `TeamPlay.starts`).
- **Why it matters:** the Javadoc of `sim.api` is the source of truth (`granssnitt.md:3`). Someone writing the network layer in W10 from that contract would place ships wrongly.
- **Fix:** one sentence in the Javadoc: "in two teams, 0 and 1, at a start point of its team (see `SpawnDef.team`)".

### N1 — `granssnitt.md`: part B's additions are in three malformed rows, and the rows of the types they change are stale. **Notering (note)**

- **What:**
  - Rows `granssnitt.md:30–32` have three cells in a four-column table: the "Syfte" text sits in the "Status" cell, and the fourth cell is empty.
  - Rows not updated for part B:
    - `:8` `Simulations.check` now refuses a team match without a time limit, with too many players, with the wrong teams, or with too few start points per team.
    - `:9` `MatchSetup`: the five modes, `scoreLimit` and `teamMode()`.
    - `:12` `SimEvent`: B's four records appear only in row 30.
    - `:13` `WorldView`: `teams()` and `bases()`, and `FreeBodyState.Kind` `FLAG`, `BALL` and `CRYSTAL`. Its status still reads "tillägg i W5, W6 och W7".
    - `:15` `LevelDef`: the status stops at version 7, and `FlagDef` and the other new records appear only in row 31.
    - `:43` `ReplayHeader`: the setup line's W8 class and team. Row 47 has them.
  - Rows 9, 12 and 17 (`MatchSetup`, `SimEvent`, `TuningSet`) were merged correctly for part A.
- **Why it matters:** this table is what the gate freezes against. A type's W8 changes are spread over two rows.
- **Build rule:** a markdown check in `kravtool` or `archtest`: every table row in `docs/arkitektur/*.md` has as many cells as its header. Plant one row that is a cell short.

### N2 — `moduler.md`'s lab row is part A's oversight. **Notering (note)**

`docs/arkitektur/moduler.md:33` says "Tretton scener" and lists W7's. `lab/.../Lab.java:20–33` has fourteen: `MissileAndLaserScene` (id `vapen-w8`, `0080:140`) is missing from the row. The rows for format, sim, ai and client-core (`:25–29`) match the code except for the `0083` citations (M1).

### N3 — The recording's parser decides "team" by counting fields, not from the mode word. **Notering (note)**

- **What:**
  - `DuelRecording.java:315–317` reads a sixth field as the team in *any* mode. Writing it depends on the mode word containing `/` (`:113`).
  - `:278–281` accepts a mode word like `duel/3/120`: the mode is a known non-team mode, and the slash parts are not checked against it. It then passes limit 3 to `Simulations.create` (`:339`), whose check refuses that with an `IllegalArgumentException` ("a limit of points is for the team modes").
  - A team line whose teams the check refuses also escapes as `IllegalArgumentException`.
  - Both contradict the method's contract, which promises a `ReplayException` (`:267–268`).
  - No main code calls `DuelRecording.play` today (searched: tests only), so no player is affected.
- **Why it matters:** the recording's grammar is now a file format shared by two parts, and in W10 the network will add a third reader.
- **Fix:** take the team field only when `team.length == 3`, and require exactly six fields then. Refuse a slashed word for a non-team mode. Wrap `create`'s `IllegalArgumentException` in a `ReplayException`. Add a test with one planted line per case.

### N4 — Team-mode rules are restated in `client-core` and `format.internal`. **Notering (note)**

- **What:**
  - `DuelSetup.java:110–117` (`mostShips`: 8 in Samlarkamp and Håll zonen, else 16; `twoTeamsOnly`: Erövra flaggan and Boll) restates the private rules in `sim/.../internal/LevelRules.java:192–211,248`.
  - `GameData.java:352` (`CHECKED_SECONDS = 120`) restates `DuelSetup.MINUTES[0]`.
  - `DuelSetup.java:75` (`FIRST_TEAM = 5`) restates `LevelDef.TEAM_MODES` by its index.
  - `format/.../internal/LevelV7ToV8.java:24` repeats `LevelDef.TEAM_MODES`.
  - `GameMatch.java:281–301` (`timed`) copies all 18 fields of `RuleSet` by hand. The next field of the rule-set format (FX_R06.12 would add one, `0080:157`) would be dropped silently in every team match, and in `GameData`'s check and `DuelRecording`'s playback, which use it too.
  - `LevelRules.java:195` uses `LevelChecks.MAX_TEAMS` (16, the team numbers −1…15) as "the most players" of Strid, Erövra flaggan and Boll: the same number with a different meaning.
- **Why it matters:** `client-core` is a pure module and may hold logic. The risk is drift: the setup could offer counts the simulation refuses, or the reverse.
- **Fix:** let `sim.api` answer these (for example `MatchSetup.mostPlayers(mode)` and `MatchSetup.twoTeamsOnly(mode)`), and add `RuleSet.withTimeLimit(seconds)` in `format.api`.
- **Build rule:** a test that walks every ship count and team choice `DuelSetup` offers in each team mode and requires `Simulations.check` to accept it on a level with enough start points.

### N5 — The two parts' features meet in places neither note decides, and no test covers them. **Notering (note)**

- **What:**
  - **The jump and the tether.** `Abilities.jump` (`sim/.../internal/Abilities.java:147–173`) moves the ship up to `jump.distance` (120 e) without regard to a tether. `Tethers` (`Tethers.java:212–227`) pulls in proportion to the stretch beyond `tether.length` (80) and breaks above its limit. So a jump while pulling the ball in Boll probably snaps the tether (*antaget*: not run). The kit bot may press the jump while `TeamTasks` holds the ball.
  - **The laser and the team objects.** The beam stops at the first loose object of any kind (`Combat.java:198–204`). A flag or crystal at home (hull 0, indestructible) therefore shields what is behind it. That is consistent with shots, but not decided anywhere.
  - **Tests.** `JUMP` and `SHIELD_PULSE` appear only in `JumpAndPulseTest`, `DuelBotKitTest` and `GameSessionTest`, never in a team mode.
- **Why it matters:** these are rules of play that came from neither part's decision.
- **Fix:** decide them in `0083`, add a sim test of a jump while towing, and list them for the human check.

### N6 — `collect.carry` is a count, but the format accepts a fraction and the two uses disagree. **Notering (note)**

- **What:** `Tuning.problem` refuses 0 (`Tuning.java:381`) but not 2.5. With 2.5:
  - `TeamPlay.java:454` (`carrying < tuning.collectCarry`) lets a ship take three crystals;
  - `TeamPlay.java:761` publishes `(int) 2.5 = 2` as `TeamStatus.carry`, which the display (`GameView.java:1142`) and the bots read.
- **Fix:** `Tuning.problem` refuses a value of `collect.carry` that is not whole, with a planted fault.

### N7 — The tuning file's order, and two tests that assert the same thing. **Notering (note)**

- **What:** in `assets/data/tuning.json` part A's five names stand among the simulation's values (`:73–77`), but part B's two stand after the client's (`:118–119`). The flight lab's panel lists values in file order (`TuningPanel.java:37–47`), so `mode.reach` and `collect.carry` appear after `feat.shownSeconds`. Nothing depends on the order: the tests compare maps.
- **Duplicate tests:** `TeamFormatTest.java:211–228` and `ShipsAndWeaponsFormatTest.java:116–135` each assert the whole v7→v8 migration (`assertEquals(shipped.values(), old.values())`). After the merge one of them is enough.

### N8 — Part B's events have no consumer in the game. **Notering (note)**

`ObjectTaken`, `ObjectDropped`, `FlagReturned` and `Scored` are used only by tests: no sound, flash or line in `GameView.update`, whose `switch` handles `Beamed` and `Jumped` (`GameView.java:296–330`). The display reads `TeamStatus` instead, which is allowed. Whether a capture or a goal should be heard or seen is for the human check, not for me.

### N9 — The recording's data list repeats `GameData`'s file lists by hand. **Notering (note)**

`DuelRecording.DATA` (`DuelRecording.java:32–50`) repeats `GameData.CLASSES`, `ENEMY_SHIPS` and the weapon paths (`GameData.java:86–110`). The merge kept them in step; I checked by reading. A class or weapon added to `GameData` but not to `DATA` would not bind a recording's checksum.

- **Build rule:** build `DATA` from `GameData`'s lists, or add a test that `DATA` contains every path `GameData` reads from `data/ships/` and `data/weapons/`.

## Checked and found in order (no finding)

- `TuningV7ToV8` and `Tuning.NAMES` agree on the seven names and their order. The migration's values equal the shipped file's, and a version 7 file keeps a value it already has, as `TuningV6ToV7` does.
- `World.stateHash` follows both notes: the two team names are summed only in a team mode; part A's five are always summed.
- `SimEvent` permits both parts' records. `granssnitt.md:29` (`FormatVersion`: level 8, tuning 8, ship 4, weapon 4) matches the code, and `:17` (116 names) matches the shipped file.
- The setup line: a match slot is `lives:equipment:rounds:who:class`, with `:team` after the class in a team mode, and old lines read as before. This is by reading; `TeamClassesGameTest.aDuelsLineFromBeforeTheClassesIsReadAsTheFighter` exists, but I did not run it.
- No `internal` package of another module is used from `client-core`, `ai`, `editor-core` or `session`.
- No determinism hazard of the kinds the rules list in the merged `TeamPlay`, `Abilities`, `Combat` and `TeamTasks`. `archtest` covers the rest; it was not run.
- No build or archtest rule is changed in W8; checked by diff, not by run.

## For the human check

I cannot judge these:
- whether a jump that snaps the tether in Boll feels like a rule or a bug (N5);
- whether a home flag blocking lasers reads as fair (N5);
- whether captures and goals need a sound (N8).
