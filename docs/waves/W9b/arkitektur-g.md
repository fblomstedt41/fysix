# W9b part G: architecture review (the ship editor, FX_R11.20)

Reviewer: `arkitekturvakt`. Reviewed: commit `bf71098e` (merged as `6c68f73a`) against `80285cde`, in a detached worktree, with `docs/adr/0118`. Written in English at the customer's request.

## Verdict

No Hinder. Four Brister, six Noteringar.

- **B1:** the stricter outline check runs on every ship file read, including the frozen versions 2 to 5. `0118` and the `ShipDef` row say it is "in format 6".
- **B2:** an own class is not covered by the recording's data checksum (FX_R18.23). If the class changes after a match, the recording passes the header check and is only refused at its end hash. I ran this.
- **B3:** a class name with a space or a colon makes every recording of a match with that class unplayable. The format and the editor both accept such a name. I ran this.
- **B4:** the ADR says an own class that a shipped level cannot be played with is refused. No test holds this: with the check removed, the whole `client-core` suite passes.
- N1 to N6: three outline rules that no test holds; `0112`'s one-version condition now that players write ship files, and the limits that freeze at the gate; three small accuracy points; the setup's choice by index when the own classes are read again; a checkpoint test play that forgets the class; the reference images that are not yet in the tree.

The interface changes follow the existing patterns:

- `Formats.writeShip` is an addition to a type frozen since W1. `0064` counts a new method as an addition.
- `ShipDef.MOST_CORNERS` and `MOST_REACH` are added to a record whose version 6 is not frozen (`0112`).
- `ShipDocument` is new and is marked not frozen.
- `EditorSession.Tool.SHIP` is added as the last constant. Its key `,` is appended to `TOOL_KEYS`.
- The ADR and the four `granssnitt.md` rows are in the same commit (FX_R18.25).

Module boundaries hold:

- `client-gdx` gains only test code (`RenderProbe`, `GameRenderTest`, `EditorLayoutRenderTest`).
- The tool, the own classes and the test play are all in `client-core/internal`. The document is in `editor-core`, and the outline check is in `format/internal`.
- No module dependency changed.

`./gradlew quick` passes.

## State per module

| Module | What changed | State |
|---|---|---|
| `format` | `Formats.writeShip` (api); `ShipDef.MOST_CORNERS`, `MOST_REACH` (api); `DataChecks.shape` with `cross`, `side`, `on`, `inside` (internal) | Deterministic: only `StrictMath` and plain arithmetic, a `List`, no static state. The check runs for every class read, mother ships included. Every shipped class and every sample (`data/v2`–`v5`) passes. By my count the greatest reach is the enemy fighter's 1.302 radii, as the ADR says. See B1, B3, N1, N3. |
| `editor-core` | `ShipDocument` (api, new) | Uses `RecordFields` (internal) and the format's reader and writer. Undo and redo use two `ArrayDeque`s capped at `LevelDocument.UNDO_STEPS`. `create` and `open` refuse a mother ship. All public members have Javadoc. See N3. |
| `client-core` | `EditorSession.Tool.SHIP` (api); `ShipTool` (new); `EditorModel` routes Undo, Redo, title, panel, canvas, check list, unsaved warning and F5 to it; `GameData.addOwnClass`, `dropOwnClasses`, `isGameClass`, `checkPlayable` split; `GameFlow.loadOwnShips`, `reloadOwnShips`, folder `skepp`; `GameMatch` test play takes a class; `DuelSetup.className` shows "(own)"; texts | Everything is under `internal` apart from the enum constant and Javadoc. `Math` appears only here, where it is allowed. The class's outline is not read by `sim` (`grep` finds only free bodies' shapes), so it changes no state sum, as the ADR says. See B2, B3, B4, N4, N5. |
| `client-gdx` | Test sources only | Still thin. No main code changed. See N6. |
| `archtest` | `SwedishLiterals`: one exemption for the folder name `skepp` in `GameFlow.java` | Narrow, with its reason, and the same as `banor` and `uppdrag`. No rule is turned off or weakened. The Swedish log line in `loadOwnShips` is allowed by the rule's own text, as for own levels. |
| `sim`, `ai`, `session`, `lab`, `desktop`, build | Unchanged | No file under `build-logic/` and no `*.gradle.kts` is in the diff. `moduler.md` needs no change. |
| Documents | `0118`; `granssnitt.md` (`ShipDef`, `Formats`, `EditorSession`, new `ShipDocument`); `krav.yaml` (FX_R11.20 `pågår`); generated tables | FX_R11.20 is `pågår` and waits for the human check, as rule 1 requires. See B1, N3. |

## Findings

### B1 (Brist): the outline check also applies to the frozen ship formats 2 to 5, and the ADR does not say so

**What.** `Formats.readShip` migrates a file of any version to version 6 and then calls `DataChecks.ship` (`Formats.java:160-163`). That call now ends with `shape(ship, source)` (`DataChecks.java:106`, `:122-162`). So the new limits apply to every ship file read, whatever its version:

- at most 24 corners;
- no repeated corner;
- no sides that cross or touch;
- the centre inside;
- no corner beyond 1.5 radii.

But the text says otherwise:

- `0118` says "The check is in format 6 without a new version". It names only "a ship file of version 6 written by hand before this part" as one that may now be refused.
- The `ShipDef` row says "since W9b part G the check of format 6 judges the outline".

Ship format 5 was frozen at the W8 gate (`0098`, "Ship format 5 … A later change: ship format 6").

**Scenario.** A version 5 class written by hand at W8 reads without error at the W8 gate. Examples: a fighter with a 30-corner outline, or a nose at 2 radii. It is now refused with `shape: at most 24 corners, not 30` or `shape[0]: … more than 1.5 times the radius`. That is a changed meaning of a frozen version, and no decision note names it as one.

**Why it matters.** There is a precedent for tightening every version at once (`0064`, whole-number fields). It was decided as such and justified: "No shipped file held one." Here the reader of `0118` is told that frozen versions are untouched. Nothing in the repository is refused: I checked the shipped classes and the `v2`–`v5` samples (reach at most 1.30, at most 9 corners). So the fix is in the text, not the code.

**Fix.** In `0118` and in the `ShipDef` row, say that the outline is checked in every version a file is read in, after migration. Say that this tightens the frozen versions 2 to 5, as `0064` did for whole numbers, and that no shipped file and no sample is refused. Optionally, add a test that the version 2–5 samples still read.

### B2 (Brist): an own class is not in the recording's data checksum (FX_R18.23)

**What.** A duel's header carries a checksum of the files in `DuelRecording.DATA` (`DuelRecording.java:32-51`): the tuning, the game's nine classes and the weapons. A slot names its class by id (`:205`). Playback finds the class by id among `data.classes` (`:213-218`, `:321-326`), and that list now includes the player's own. The own class's bytes are in no checksum.

FX_R18.23 is `Ska` and `klar`: "En inspelad match ska bära programversion och kontrollsummor för bana och datafiler, och vägra spelas upp när de inte stämmer." Own levels are covered, because the level checksum is of the level's own file. Own classes are not.

**Run.** I wrote a temporary test (deleted afterwards; the tree is clean). It records a duel in an own class `pil` with `engineForce` 3000, then plays it back with `GameData` holding `pil` at 5000. The header is accepted, and the match is played to the end. It is then refused with "the replayed match ended in another state than the recorded one". With the class unchanged, it plays back to the recorded end hash.

**Why it matters.** The data the match depended on changed, and the checksum did not catch it. A requirement marked `klar` no longer holds for every file that decides a match. `0118` lists this under "Not checked" and asks question 7 ("refused, or warned of?"). But FX_R18.23 already gives the answer: refuse by checksum. The open question is only whether to warn as well.

**Fix.** Add to the data checksum the bytes of each own class the setup line names. For example, `data(data, rules)` could append `Formats.writeShip` of each slot's class when it is not one of `CLASSES`. Then add a test where a changed own class is refused by the header. Then strike the bullet in "Not checked" and reword question 7.

### B3 (Brist): a class name with a space or a colon makes every recording of it unplayable

**What.**
- The format requires only a non-blank `id` (`DataChecks.java:123`).
- `ShipTool.enter` strips the name and passes it on as it is (`ShipTool.java:481`).
- `EditorModel.ownFile` makes a valid file name from any name with a letter.

So the format, the editor and `GameData.addOwnClass` all accept "pil två" or "pil:1". The setup line, however, is split on spaces into words (`DuelRecording.words`, `:72-84`, which rejoins only a level path), and each slot word is split on `:` (`:322`).

**Run.** With the same temporary test, own classes named `pil två` and `pil:1` are offered, flown and recorded. The headers read `…:person:pil två 3:…` and `…:person:pil:1 3:…`. Both playbacks are refused with "the recording names a ship class this game lacks", although the game has the class.

In a team mode, a name such as `fighter:0` is not one of the game's names, so it is accepted. It would be read back as the fighter, with its team taken from the name (`pilot[5]`). I did not run that case.

**Why it matters.** Every match flown in such a class leaves a recording that cannot be played back (FX_R18.09), with a misleading reason. The name is free text typed in the panel, so a player will type a space.

**Fix.** Format 6 is not frozen, so the format can limit `id` to what the setup line can carry: for example letters, digits, `-` and `_`, the characters `ownFile` keeps. Refuse other names by name, and test it in `ShipShapeFormatTest` and in a recorded game. The alternative is to quote the class in the setup line, but that changes the recording's content.

### B4 (Brist): "a class one of the game's levels cannot be played with" is refused by code no test holds

**What.** `0118` lists four reasons an own class file is refused at start. The last is "a class one of the game's levels cannot be played with". `GameData.addOwnClass` does this check by playing the class on every shipped level under every rule set (`GameData.java:511-513`). `ownShipFilesTheGameCannotTakeAreNamedInTheMainMenuAndTheGameGoesOn` covers the other three reasons and a broken file, but not this one.

**Planted fault.** I removed the three-line loop and ran the whole `:client-core:test`. Everything passed. I then restored the file with `git checkout`.

**Why it matters.** This is the check that keeps a too-large or otherwise unplayable class out of the setup. Without it, the class is offered, and the match fails only when a player chooses it on the wrong level. A stated rule with no test can be lost in a refactoring.

**Fix.** Add a fifth file to that test that the format accepts but a shipped level cannot seat, for example a radius large enough that a start point lies in a wall. Assert its notice, naming the level and the rule set.

### N1 (Notering): three outline rules that no test holds

With the control plant caught, I planted three faults in `DataChecks` one at a time. I ran `:format:test` (all) and `ShipDocumentTest`, and restored the file after each.

- **Touching sides not refused** (`cross` returns false for the collinear cases, `:182-185`): all pass.
- **The repeated-corner check skips the wrap from the last corner to the first** (`:146`): all pass.
- **A centre on a side counted as inside** (the early `return false`, `:208-210`, removed): all pass.
- **Control:** reach compared with `<` instead of `<=`: `ShipShapeFormatTest` fails, as it should.

The ADR names "cross or touch", so the touching case is a stated rule. **Suggestion:** add three cases to `theFormatsCheckRefusesAFaultyOutlineByName`:

- a corner lying on a non-adjacent side;
- the last corner equal to the first;
- the centre exactly on a side.

### N2 (Notering): `0112`'s one-version condition, and the limits that freeze at the gate

- **`0112` allows one ship version for the wave** on the condition that a later W9b part "extends `ShipV5ToV6` and rewrites the version 6 files in the repository". It adds: "No player writes a ship file before part G's editor." From part G on, players do write version 6 files, in `skepp/`, which no rewrite reaches. If a later W9b part adds a field to version 6, every own class saved before it is refused at the next start, because the codec refuses a missing field. It is named in the main menu, so nothing crashes. Nothing ships from `w9b` before the gate, so this only affects builds made during the wave. **Suggestion:** one line in `0118` saying that, from now on, a ship field added within W9b breaks own classes saved earlier in the wave.
- **The limits `MOST_CORNERS = 24` and `MOST_REACH = 1.5` become part of frozen format 6 at the W9b gate.** Question 1 asks whether they are right, or whether "the radius should follow the outline by itself". After the gate, a looser limit is a widening, but a tighter one, or a radius derived from the outline, needs version 7. **Suggestion:** say in question 1 that the answer is wanted before the gate.

### N3 (Notering): three small accuracy points

- **`ShipDocument.problems()` returns at most one problem.** It is the format's first, since `writeShip` throws on the first fault. The ADR says it "lists what the format refuses", and the panel shows one fault at a time. That is acceptable, but the Javadoc could say "the first thing the format refuses".
- **The `ShipDef` row says "no sides that cross"**, while the code and the ADR also refuse sides that touch.
- **`DataChecks` declares `public static final MOST_CORNERS` and `MOST_REACH`** (`:111`, `:114`). These are public aliases, in an internal class, of `ShipDef`'s constants. Only `shape` uses them. They could be private, or `shape` could use `ShipDef.MOST_*` directly.

### N4 (Notering): the setup keeps a player's class by its place, and the own classes are read again in alphabetical order

`reloadOwnShips` drops the own classes, reads `skepp/` again in alphabetical order (`HomeFiles.list`), and calls `setup.carry(data.classes)` (`GameFlow.java:871-877`). `carry` keeps each player's choice by its index whenever the index is still valid (`DuelSetup.java:790-796`).

**Scenario.** I found this by reading; I did not run it.

1. Player 1 has chosen the own class `zeta` (index 4).
2. The player saves a new class `alpha` in the editor and leaves.
3. `alpha` is now index 4, and `zeta` is 5. Player 1's seat now silently flies `alpha`.

**Suggestion:** `carry` keeps the choice by class id, or falls back to the fighter when the id at that index has changed.

### N5 (Notering): a checkpoint test play forgets the class

`GameMatch.Checkpoint` holds the start point, the difficulty and the steps, not the class (`GameMatch.java:112`). `EditorModel.takeTestShip` is filled only by F5 with the ship tool in hand.

**Scenario.** I found this by reading; I did not run it.

1. On a mission level, F5 with the ship tool flies an own class, which saves a checkpoint.
2. "From the checkpoint" on the mission page (`MissionRows.java:876`) winds the steps forward in the fighter.
3. The checkpoint is then likely not reached, and the play is refused with `editor.checkpointRefused`.

**Suggestion:** carry the class in `Checkpoint`, or list this under "Not checked" in `0118`.

### N6 (Notering): the reference images are not in the tree

The commit adds no PNG:

- `GameRenderTest.theEditorsShipToolShows…` asserts `editor-ship.png`, which does not exist;
- the commit message and the ADR say seven other editor images change, because of the new toolbar button and help word.

`check` will fail on these until the `golden` commit after `bildgranskare`. That is CLAUDE.md's order, as in parts D to F.

### Smaller points, not counted as findings

- The broken-files test is tagged `FX_R19.10`, which is about moving a broken file aside. It asserts that the player's file is left alone. That follows the own-levels precedent (`GameSessionTest.java:1163`); FX_R19.05 fits better. This is for `kravrevisor`.
- `ShipTool`'s drawing constants (`REACH_SHARE`, `MARK`, `CROSS`, `NOSE`, `HEAD`) are presentation constants. They sit beside the module's other named mark constants, as part F's N5 noted for `MotherMarks`.
- The default class name is taken from the texts (`editor.shipNewId`: "mitt-skepp" or "my-ship"), so the first name differs by language. It is harmless, since the player renames it.

## What I checked

- **The diff `80285cde..6c68f73a`.** I read every main-code hunk: `Formats`, `ShipDef`, `DataChecks`, `ShipDocument`, `EditorSession`, `ShipTool` (whole), `EditorModel`, `GameData`, `GameFlow`, `GameMatch`, `DuelSetup`, and the `SwedishLiterals` exemption. I also read `ShipShapeFormatTest`, `ShipDocumentTest` and `EditorShipTest`.
- **ADR and `granssnitt.md` against the code.** Apart from B1 and N3, `0118` matches the code:
  - the six outline faults and their words;
  - `writeShip` refusing another version;
  - `ShipDocument`'s values, the corner editing and the three-corner minimum;
  - mother ships refused in `create`, `open` and `addOwnClass`;
  - the four refusals when saving (format, file name, game or computer class name, file taken);
  - the own classes read at start and after a save, appended after the game's;
  - "(egen)" in the setup;
  - F5 refused for a faulty class;
  - Undo, Redo, title, check list and unsaved warning routed to the class while the tool is in hand.
  The four rows match, with the "touch" wording of N3.
- **Frozen interfaces.**
  - `Formats` (frozen since W1): one method added.
  - `ShipDef`: two constants added, with no component or constructor change.
  - `EditorSession.Tool`: a constant added last. No `switch` over `Tool` outside `client-core` needed a change; `client-gdx` main is untouched.
  - The frozen ship versions 2 to 5: see B1.
- **The outline does not reach the simulation.** `grep` for `.shape()` in `sim`, `ai` and `session` main code finds only free bodies, so changing an outline moves no state sum.
- **Determinism.** The diff adds no `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, threads or non-final statics to `format` or `editor-core`. `Math` appears only in `client-core`. The own classes are read in `HomeFiles.list`'s alphabetical order. Recordings name a class by id. See B2 and B3 for where that breaks.
- **Error handling of own files.**
  - A broken, refused, mother-ship or duplicate file is named in the main menu, logged, and left in place.
  - `ShipTool.open` catches `FormatException` and `IllegalArgumentException`, and logs anything else.
  - A save writes nothing when refused, and reports a failed write.
- **Planted faults** (each restored with `git checkout`; `git status` clean at the end):
  - three in `DataChecks` (N1): all survived;
  - one control plant in `DataChecks`: caught;
  - the playable check in `addOwnClass` (B4): survived the whole `client-core` suite;
  - the test play's class in `GameMatch`: caught by `EditorShipTest`.
- **A temporary probe test** in `client-core` (B2, B3), deleted afterwards. It recorded duels in own classes and played them back through `DuelRecording.play`.
- **`./gradlew quick`** in the worktree: exit 0, `kravCheck: 414 requirements, 273 done, 368 cited by tests`, `BUILD SUCCESSFUL in 3m 11s`. Other work ran on the machine, so the time says nothing about the 90 s limit.

## Not checked

- The render tests and the images (`check`, `renderProbe`). They belong to `bildgranskare` after the `golden` commit.
- N4 and N5 come from reading the code. I did not run them.
- The `fighter:0` team-mode misreading in B3. I did not run it.
- How building and flying an own class feels. That belongs to the W9b human check.

## Round 2

Reviewed: commit `33521322` (`fix: ship editor round 1`) against `6c68f73a`, in a detached worktree, with `0118`'s "Reviews of part G" section.

### Verdict

No Hinder, no Brist. Every round-1 finding is closed or properly noted. Three new Noteringar (R2-N1 to R2-N3), all small.

`./gradlew quick` passes: exit 0, `kravCheck: 414 requirements, 273 done, 368 cited by tests`, `BUILD SUCCESSFUL in 2m 7s` (other work ran on the machine, so the time says nothing about the 90 s limit). The fix touches no file under `build-logic/`, no `*.gradle.kts` and nothing in `archtest`; no rule is turned off or weakened.

### Round-1 findings

| Finding | State | What I checked |
|---|---|---|
| B1 | Closed | `0118`'s status line and decision now say the check runs "on every ship file read, after its migration to version 6", that it tightens the frozen versions 2 to 5 as `0064` did, and that no shipped file or sample is refused. The `ShipDef` row in `granssnitt.md` says the same and now covers the name rule too. The `v2`–`v5` ship samples (`format/src/test/resources/data/v2`–`v5`) are read by `FormatsTest`, `ShipsAndWeaponsFormatTest`, `MotherShipFormatTest` and `SideThrustersFormatTest`, all green in `quick`. |
| B2 | Closed | `DuelRecording.ownClasses` (`DuelRecording.java:189-198`) appends `Formats.writeShip` of each own class the slots fly, once each, in slot order, to the data bytes. `header` is used both when recording and when playing back, with the same pilots in the same order, so the two sides agree. At recording, `GameMatch` passes the unarmed pilots (`setup.shipOf`), and at playback `data.classes.get(c)`, so a rule set with `onlyWeapon` does not make the two sides write different classes (the simulation arms its pilots itself, `Pilot.armedBy`). **Plant:** own classes left out (`>= data.classes.size()`, never true): `aDuelInAnOwnClassPlaysBackAndIsRefusedByItsDataOnceTheClassHasChanged` fails. See R2-N1 for the other half of the claim. |
| B3 | Closed | `DataChecks.CLASS_NAME` (`DataChecks.java:120`) is `[\p{L}\p{N}_-]+`, checked after the non-blank check. It refuses a space, ':', ',', '/' and '.', so a class word can no longer split a slot word or be taken for a rule-set path in `DuelRecording.words`. The team-mode misreading (`fighter:0`) is gone with ':'. Every shipped class id, and every mother-ship part id, matches. A name the format takes always gives `EditorModel.ownFile` a file name unless it has no letter or digit (`--`), which `ShipTool.save` still refuses by its own message; the test walks that case. **Plant:** the pattern widened to `(?s).+`: `aClassNameIsLettersDigitsDashesAndUnderscoresSoThatARecordingCarriesIt` (`format`) fails, and so do two `EditorShipTest` tests. |
| B4 | Closed | `GameData.unplayable` (`GameData.java:445`) is split out of `checkPlayable`, which keeps its old message. `checkOwnClassPlays` (`:537`) is called from `addOwnClass` (`:524`) and from `ShipTool.save` (`ShipTool.java:167`) before anything is written; it throws `FormatException`, which `save` catches. **Plants:** the call removed from `save`: `aClassOneOfTheGamesLevelsCannotBePlayedWithIsNotSaved` fails; removed from `addOwnClass`: `ownShipFilesTheGameCannotTakeAreNamedInTheMainMenuAndTheGameGoesOn` fails. |
| N1 | Closed | I repeated my three round-1 plants in `DataChecks`: touching sides not refused, the repeated-corner check skipping the wrap, a centre on a side counted as inside. Each now fails `sidesThatTouchALastCornerOnTheFirstAndACentreOnASideAreRefusedByName`. |
| N2 | Noted | `0118` says a field added to version 6 later in W9b makes own classes saved before it unreadable, named in the main menu; question 1 says the answer is wanted before the gate, when format 6 freezes. |
| N3 | Closed | `ShipDocument.problems()`'s Javadoc says it gives the first fault; the `ShipDef` row says "cross or touch"; `DataChecks.MOST_CORNERS` and `MOST_REACH` are private. One leftover wording, see R2-N3. |
| N4 | Closed | `DuelSetup.carry` (`DuelSetup.java:780-804`) maps each seat to its class by id; an id no longer offered becomes -1, which no `Loadout` holds, so the seat falls back to the first loadout (the fighter). **Plant:** the old index kept: `aSeatKeepsItsOwnClassWhenTheOwnClassesAreReadAgain` fails. See R2-N2 for the fallback. |
| N5 | Noted | Under "Not checked" in `0118`: a test play from a mission's checkpoint flies the fighter. |
| N6 | Noted | Still no PNG in the tree (`editor-ship.png` is not tracked). `0118` records the image review's approval; the `golden` commit is to follow, as CLAUDE.md orders. |

### New findings

#### R2-N1 (Notering): "a match flown only in the game's classes keeps the checksum it had" is held by no test

**What.** `0118` says "a match flown only in the game's classes keeps the checksum it had, and older recordings play", and `ownClasses`' Javadoc says the same. The condition that makes it so is `classIndex(...) >= GameData.CLASSES.size()` (`DuelRecording.java:193`).

**Plant.** I changed it to `>= 0`, so that every class flown, the game's too, is appended to the data bytes. The whole `:client-core:test` passed. Recording and playback both go through `header`, so a change to what the checksum covers is invisible to any test that records and plays back in the same run; no recording of a duel is stored in the tree (only `session/src/test/resources/replay/v1/flight.replay`).

**Why it matters, and why only a Notering.** The stakes are small: `Replay.requireMatches` refuses a recording from another program version before it compares checksums, so the promise only matters within one build. But the sentence is a stated compatibility claim with nothing behind it.

**Suggestion.** One assertion: the header of a duel flown in the game's classes has as its data checksum `Replay.checksum` of the `DATA` files and the rule set, concatenated; or the `0118` sentence is reduced to what the code does.

#### R2-N2 (Notering): a seat's fallback to the fighter when its class is gone is held by no test

**What.** `0118` says a seat "falls back to the fighter when the class is gone". The code does this through -1 and `loadouts.contains` (`DuelSetup.java:785`, `:799-801`).

**Plant.** For a gone class I kept the old index (clamped to the list), so that the seat silently flies whatever class now has that place, which is round 1's N4 again in another case. The whole `:client-core:test` passed.

**Why it matters.** A class can be gone after `reloadOwnShips` when its file was removed or broken outside the game while it ran. The case is rare, and the present code is right by reading.

**Suggestion.** Extend `aSeatKeepsItsOwnClassWhenTheOwnClassesAreReadAgain`: remove `skepp/zeta.json` from the `MemoryHome` before the next save, and assert the seat shows the fighter.

#### R2-N3 (Notering): the name rule is not in the `api` Javadoc, and one internal wording lags

- `ShipDef`'s `@param id name of the ship class` (`ShipDef.java:13`, and the constructors at `:104`, `:170`, `:234`) does not say the format takes only letters, digits, '-' and '_'. `granssnitt.md` does, but `ShipDef` is the published type, and a reader of `format.api` alone would not learn why "pil två" is refused. The same holds for `Formats.readShip`/`writeShip`, whose Javadoc says only that the format may refuse the class.
- `DataChecks.shape`'s Javadoc (`DataChecks.java:125`) still says "no two sides that cross"; the code, `0118` and the `ShipDef` row say "cross or touch". It is internal.

### Smaller points, not counted as findings

- `DuelSetup.carry` sets every seat's rounds back to a full magazine (`DuelSetup.java:803`). That was so in round 1, but `carry` is now called after every save in the editor (`GameFlow.reloadOwnShips`), so a player who chose fewer bombs and then saves a class finds them full again. The class and the equipment are kept. Harmless; the comment "keeps the players' choices where it can" covers it.
- A recording refused because an own class changed says "the recording was made with other tuning data" (`Replay.java:103`). No production code calls `DuelRecording.play`, so only tests see the text today.
- `OwnClasses` is a public helper in the test sources' `clientcore.internal` package, used only to reach `GameData.addOwnClass` from a test. It follows the existing pattern of test helpers that reach `internal` from the same package.

### What I checked in round 2

- **The diff `6c68f73a..33521322`, every hunk:** `DuelRecording`, `DuelSetup`, `GameData`, `ShipTool`, `DataChecks`, `ShipDocument`, `ShipShapeFormatTest`, `EditorShipTest`, `TextWalkTest`, the new `OwnClasses`, `0118` and the `ShipDef` row.
- **The checksum's two sides:** `GameMatch`'s recording path (`setup.shipOf`, unarmed pilots, `header`) against `DuelRecording.play` (`data.classes.get(c)`, the same `header`). Missions fly the fighter and are not touched.
- **The name rule against the setup line:** `DuelRecording.words` splits at spaces and looks for a rule-set path; `play` splits slot words at ':' and rounds at ','. None of these characters, nor '/' and '.', can be in a class id now.
- **The ids** of every tracked ship file, mother-ship parts included, against `CLASS_NAME`.
- **Determinism:** the fix adds no `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, threads or non-final statics to `format`. `Pattern` was already imported in `DataChecks` and is `static final`.
- **Planted faults**, each restored with `git checkout`, `git status` clean at the end:
  - name pattern widened: caught (`format` and `client-core`);
  - own classes left out of the checksum: caught;
  - every class in the checksum: survived the whole `client-core` suite (R2-N1);
  - `carry` by index: caught;
  - gone class keeps a stale index: survived the whole `client-core` suite (R2-N2);
  - level check removed from `save`: caught;
  - level check removed from `addOwnClass`: caught;
  - round 1's three outline plants: all caught.
  Two first attempts did not compile (Error Prone's unused-field and unused-parameter checks); I replaced them with the plants above.
- **`./gradlew quick`** on the clean tree: passes (see the verdict).

### Not checked in round 2

- The render tests and the images. They belong to `bildgranskare` and the `golden` commit.
- R2-N2's case run end to end in the game. I ran only the plant.
- How building and flying an own class feels. That belongs to the W9b human check.
