# W9b part G: requirements audit (kravrevisor)

Audited at `6c68f73a` (the merge of `bf71098e`, "a ship editor for ship outlines and classes") on 2026-12-18, in a detached scratch worktree (`rev-krav-g`). Written in English at the customer's request. Requirement IDs, statuses, file names and the game's words are given as the repository has them. The audit covers one commit. That commit:

- sets FX_R11.20 to `pågår`;
- adds `docs/adr/0118`, `ShipDocument` (`editor-core`), `ShipTool` (`client-core`), `Formats.writeShip` and the outline check in `DataChecks`;
- tags eleven tests with FX_R11.20. One of them, `EditorShipTest.ownShipFiles…`, is also tagged FX_R19.10.

**Verdict: `pågår` is right, and the plan's automatic proof holds in its letter.** In `editor-core`, a shape and a class are built, saved, read back equal and flown in a duel. The format refuses a faulty outline by name. In the game, the class is built in the panel, saved among the player's own files, test-flown by F5, and offered and flown in a duel's setup. No Hinder. Two Brist, seven Notering.

- **B1.** Any own class with a radius of 10 e or more is saved with "Skeppet är sparat som …" and flies by F5. Then the game never offers it. Vågbrytaren's start points lie 459.97 e from the middle of its body 'kärnan' (radius 450), so four ships of radius 10 do not fit. The editor says nothing about this. The main menu then says "Ett eget skepp gick inte att läsa: levels/vagbrytaren.json …". The tests' Pil has radius 9, just under the limit. No question to the customer mentions it.
- **B2.** Nothing shows that the outline the player built is what the game draws in flight. All of FX_R11.20's tests still pass when every own class is drawn with the fighter's outline. The outline changes nothing in the simulation (`0118` line 16), so being drawn is all that "a shape is flown" can mean. That is exactly the human check: "En skeppsform byggs i skeppseditorn och flygs."

## What I did

- **What I read.**
  - `CLAUDE.md`, my role file, the plan's W9b section (`genomforandeplan.md` lines 340–369), and `0118` in full.
  - The whole diff of `bf71098e`. In full: `ShipDocument`, `ShipTool` and `DataChecks.shape`, with `cross`, `side`, `on` and `inside`. Also the changes to `GameData` (`addOwnClass`, `checkPlayable`, `isGameClass`), `GameFlow` (`loadOwnShips`, `reloadOwnShips`, the test play's class), `GameMatch`, `EditorModel`, `DuelSetup.className`, `RenderProbe.renderShipEditor` and `granssnitt.md`.
  - Every test tagged FX_R11.20, in full: `ShipShapeFormatTest` (2), `ShipDocumentTest` (3 tagged, 1 untagged), `EditorShipTest` (5) and `GameRenderTest.theEditorsShipToolShows…`. Also the ship part of `TextWalkTest` (`walkTheShip`), and the earlier tests tagged FX_R19.10.
  - For "How to try it": `assets/text/sv.json`; the editor window's toolbar, side panel and key handling (`EditorScreen.java` lines 100–151 and 209–222); the order of the ship page's rows (`ShipTool.java` lines 337–340); and the setup's ship row (`DuelSetup.java` lines 965–978).
  - For B1: `LevelRules` lines 1190–1211, and `assets/levels/vagbrytaren.json` (the body 'kärnan' and the start points).
  - For the claim "the shipped classes reach at most 1.30 radii": I computed every shipped class's largest corner distance over its radius. The enemy fighter's is 1.302 and the bomber's 1.237. The claim holds.
- **Unfaulted runs.**
  - `./gradlew quick`: passed, 4 min 24 s for the whole build including the Gradle start. Part F's run took 1 min 44 s. I did not look into the difference.
  - `kravCheck`: `414 requirements, 273 done, 368 cited by tests`. That is one more cited than after part F (367).
  - The generated documents are current. FX_R11.20 is `pågår` in `krav.yaml` line 1648, `kravspecifikation.md` line 648 and `matris.md` line 463. The matrix row lists the eleven tagged tests, and its "Mänsklig kontroll" column is "–".
  - The tagged tests passed: `ShipShapeFormatTest` 2/2, `ShipDocumentTest` 4/4 and `EditorShipTest` 5/5. So did `EditorPanelFitTest` 3/3, `TextWalkTest`, `ClassesGameTest` 3/3 and `TeamClassesGameTest` 6/6.
  - `:client-gdx:renderTest --tests '*GameRenderTest*' --tests '*EditorLayoutRenderTest*'`: 49 tests, **8 failed**, all as `0118` line 68 says they would:
    - `editor-ship.png` has no reference image.
    - Seven other editor images each differ by exactly 4 603 pixels, from the new toolbar button and help word: `editor.png`, `-atmosphere`, `-campaign`, `-campaign-long`, `-team`, `-mother` and `-mission`.
    - `EditorLayoutRenderTest` passed.
  - I looked at `client-gdx/build/render/editor-ship.png`. It shows the bomber's outline with the nose drawn out to 11 e (yellow corner), the white collision circle, the yellow reach circle, the centre cross and the nose arrow, with the page in the panel. Judging the picture is `bildgranskare`'s job.
- **Faults planted.** I planted one fault at a time with `perl` and reverted each with `git checkout`. `git status` was clean after each, and is clean now. When a plant broke compilation (Error Prone), I planted it again in a form that compiles; the table lists only the plants that ran.
- **A probe.** I copied a test class that I wrote outside the worktree into `client-core`, ran it, and deleted it. It builds a class from the fighter in the editor with radius 9, 10, 11, 12, 14, 16, 20, 40, 60 and 100. For each radius it saves the class, presses F5, leaves the editor and reads the main menu.
- **Not run.** `check`, `labb`, the determinism suites. I did not play the game.

### Faults planted

| # | Fault | Where | Result |
|---|---|---|---|
| F1 | Two sides that touch without crossing are let through | `DataChecks.cross`, the four `on` clauses made unreachable | **Not caught** (N1) |
| F2 | The centre lying on the outline counts as inside | `DataChecks.inside`, the boundary test made unreachable | **Not caught** (N1) |
| F3 | The outline is never checked | `DataChecks.ship`, `shape(…)` not called | **Caught** in `format`, `editor-core` and `client-core` |
| F4 | A corner exactly on the reach is refused | `reach <=` to `<` | **Caught** ("a corner on the reach … pass") |
| F5 | A corner where the one before is, let through | `DataChecks.shape` | **Caught** |
| F6 | 25 corners let through | `MOST_CORNERS + 1` | **Caught** |
| F7 | A blank name let through | `DataChecks.shape`, `isBlank` dropped | **Caught** in `format` and `client-core` |
| E1 | A corner is added before the corner, not after | `ShipDocument.addCorner` | **Caught** in `editor-core` and `client-core` |
| E2 | A mother ship can be built from | `ShipDocument.create` | **Caught** |
| C1 | An own class is drawn in flight with the fighter's outline | `GameView.shapes()` line 1265 | **Not caught** by `EditorShipTest` or `ClassesGameTest` (B2) |
| C2 | A class may take the name of one of the computer's | `GameData.isGameClass` line 537 | **Not caught** (N1) |
| C3 | An own class is not tried on the game's levels | `GameData.addOwnClass` line 512 | **Not caught** (N1, and see B1) |
| C4 | A recording finds only the game's classes | `DuelRecording.classIndex` line 213 | **Not caught** (N1) |
| C5 | Saving overwrites another own class's file | `ShipTool.save` line 160 | **Not caught** (N1) |
| C6 | F5 flies the fighter, not the class in hand | `GameFlow.java` line 829 | **Caught** |
| C7 | The own classes are not read again after a save | `GameFlow.java` line 394 | **Caught** |
| C8 | Opening an own class from "Börja från" always fails | `ShipTool.open` | **Not caught** by `EditorShipTest` or `TextWalkTest` (N1) |

### The probe (B1)

| Radius (e) | Editor's problems | Save | F5 | Main menu after leaving the editor |
|---|---|---|---|---|
| 9 | "Inga fel." | "Skeppet är sparat som skepp/stor9.json." | flies | nothing; the class is offered |
| 10, 11, 12, 14, 16, 20, 40, 60 | "Inga fel." | "Skeppet är sparat som …" | flies | "Ett eget skepp gick inte att läsa: levels/vagbrytaren.json (with data/tuning.json and skepp/stor10.json): cannot be played under Modern: [spawns[0]: inside the body 'kärnan', …]" |
| 100 | "Inga fel." | saved | flies | the same, for `levels/gruvan.json`: "spawns[2]: inside or touching a wall" |

## Requirement audited

| ID | Status | Wave | Verdict | Grounds |
|---|---|---|---|---|
| FX_R11.20 | pågår | W9b | **shown**, in `format`, `editor-core` and the game (`client-core`); image and human check pending; one gap in what "flown" shows (B2) | The text is "En editor för skeppsformer och skeppsklasser." (An editor for ship shapes and ship classes.) Its parts and their evidence: <br>• **"skeppsformer"** (ship shapes). Corners are moved, added halfway along a side, and removed, in `ShipDocument` (`aShapeAndAClass…`) and in the panel (`aShipIsBuiltInThePanel…`, lines 171–186). The canvas draws the outline, the radius and the reach (lines 191–209). E1 is caught. <br>• **"skeppsklasser"** (ship classes). Values are set in both places, and the class flies by them. In `sim` it turns at half the fighter's rate and speeds up more. In the game, twice the engine gives twice the speed (lines 240–246). C6 is caught. <br>• **"En editor"** (an editor). It is a tool of the editor, with its own Undo, Redo, title, list of faults and warning of unsaved changes (`undoNewAndLeaving…`). Saving goes among the player's own files, and the class is offered in the setup and in the next game (`anOwnShipIsOffered…`). C7 is caught. <br>• **The plan's proof** ("en form och en klass byggs, sparas, läses och flygs, och där formatets kontroll avvisar en felaktig form med namn"; a shape and a class are built, saved, read and flown, and the format's check refuses a faulty shape by name). Built, saved, read and flown: `ShipDocumentTest.aShapeAndAClass…`. Refused by name: `anOutlineTheFormatRefuses…`, and `ShipShapeFormatTest`, both written and read. F3–F7 are caught. "Flown" holds for the class. For the shape it holds only in that the class carrying it flies (B2). |

### Is `pågår` right, and what is needed for `klar`?

`pågår` is right. The plan's human check, "En skeppsform byggs i skeppseditorn och flygs", is not done, and `0118` line 98 holds the requirement until it is.

Before `klar`:

1. `bildgranskare` approves `editor-ship.png` and the seven changed editor images. One `golden` commit then installs them, rendered from the code that was reviewed. After that, `:client-gdx:renderTest` is green.
2. B1 and B2 are fixed in the wave.
3. The customer signs the W9b human check and answers the questions, with B1's question added and question 5 reworded (N3). If an answer changes behaviour, the tests that assert it change, and this audit has to be repeated for them.

### Are the tags where they belong?

| Test | Tags | Judgement |
|---|---|---|
| `ShipShapeFormatTest.aClassWrittenIsInTheCurrentVersionAndReadsBackEqual` | FX_R11.20 | Right. It is "sparas, läses" (saved, read) in the format. |
| `ShipShapeFormatTest.theFormatsCheckRefusesAFaultyOutlineByName` | FX_R11.20 | Right. It is the plan's "avvisar en felaktig form med namn" (refuses a faulty shape by name). |
| `ShipDocumentTest.aShapeAndAClassAreBuiltSavedReadAndFlown` | FX_R11.20 | Right. It is the plan's proof in `editor-core`. |
| `ShipDocumentTest.anOutlineTheFormatRefusesIsNamedAndNotSaved` | FX_R11.20 | Right. |
| `ShipDocumentTest.aMotherShipIsNoClassToBuild` | FX_R11.20 | Acceptable. It is a bound the builder chose (`0118` line 31). |
| `ShipDocumentTest.everyChangeIsUndone…` | none | Right to leave it untagged. It shows the editor's mechanics, not the requirement. |
| `EditorShipTest`, the first four tests | FX_R11.20 | Right. They are the editor in the game, end to end. |
| `EditorShipTest.ownShipFilesTheGameCannotTake…` | FX_R11.20, FX_R19.10 | FX_R11.20 is right. FX_R19.10 is borderline (N5). |
| `GameRenderTest.theEditorsShipToolShows…` | FX_R11.20 | Right. It is the picture of the editor. It fails until the `golden` commit, as parts E's and F's did. |

No test is tagged with FX_R11.20 in advance.

### `0118`'s claims against what I saw

| Claim (`0118` line) | Checked how | Holds? |
|---|---|---|
| An outline changes no state sum: the simulation uses the radius (16) | `grep` of `sim`, `ai` and `session` for `.shape()`: only free bodies use it | Yes |
| Tool `SHIP`, key ","; the canvas shows outline, both circles, centre and nose, corners beyond the reach in red (20–21) | `aShipIsBuiltInThePanel…`, `aFaultyOutline…` line 312; the rendered image | Yes. The centre and nose are held by the image only. |
| Undo, Redo, title, check's list and unsaved warning are the class's (23) | `undoNewAndLeaving…` | Yes |
| "Börja från" … or one of the player's own; "a new class is a copy of it" (26) | read `ShipTool.open`; C8 | **Not so for an own class**: it is opened, not copied (N2). **Opening is not tested** (N1). |
| Values `VALUES`; corners by x and y; added halfway; removed down to three (28–29) | tests; E1 | Yes |
| The format refuses six faults by name (33–39) | F3–F7 | Five are tested. **"Touch"** (F1) and the centre on the outline (F2) are not (N1). |
| Shipped classes reach at most 1.30 radii, and all pass (41) | computed; `quick` passes | Yes |
| The check is in format 6 without a new version (41) | read `Formats.readShip` | The check runs on files of every version after migration, not only 6 (N6) |
| `writeShip` writes the current version after the check (43) | `aClassWritten…` | Yes |
| Saving refused, nothing written: format, no file name, a game's name, **a computer's name**, **another own class's file** (45) | `aFaultyOutline…`; C2, C5 | The first three are tested. **The computer's name and the file taken are not** (N1). **A class the game will refuse is saved** (B1). |
| Read at start and after a save; after the game's classes (47) | C7; `anOwnShipIsOffered…` | Yes |
| Refused at load and named: format, mother ship, name taken, **a level it cannot play** (48–51) | `ownShipFiles…`; C3; the probe | The first three are tested. **The fourth is not**, and it refuses every class of radius 10 or more (B1, N1). |
| Offered in a duel's setup **and the team modes'**; "recorded by its name as theirs are" (53) | read `DuelSetup` lines 965–978; C4 | The duel is tested. **The team modes and the recording are not** (N1). |
| F5 flies the class in hand; a refused class is not flown (53) | C6; `aFaultyOutline…` lines 307–310 | Yes |
| The tests section (57–68) | read every test | Yes, as written |
| "A seat's class is chosen in the setup … whoever sits in it" (74) | read `GameMatch.java` line 186 | Yes. A bot's seat flies an own class too (N3). |
| "How to try it" (79–84) | read against `sv.json` and `EditorScreen` | It can be followed, with two snags (N4). Step 6 fails for any class of radius 10 or more (B1). |

## Findings

No Hinder. Two Brist, seven Notering.

### B1 (Brist): a class of radius 10 e or more is saved as if the game will offer it, and the game never does

- **What.**
  - `GameData.addOwnClass` (line 512) plays each own class on every shipped level under every rule set, as `0118` line 51 says. A class that fails is left out of the setup and named in the main menu.
  - `ShipTool.save` (lines 143–176) does not make that check. Its refusals are the format, the file name, a game's or computer's name, and a taken file. Then it says "Skeppet är sparat som …". The button's help says "Sparar skeppsklassen bland dina egna filer, så att spelet erbjuder den" (so that the game offers it).
  - On Vågbrytaren, the start points (3829, 3427) and (4171, 3427) lie 459.97 e from the middle of 'kärnan', which has radius 450. A ship of radius r fits only if 450 + r < 459.97. The game's largest class, the defender, has radius 9.5.
  - The probe confirms it: radius 9 is offered. Radius 10, 11, 12, 14, 16, 20, 40 and 60 are each saved without a word and fly by F5. Then they are refused at the main menu with "Ett eget skepp gick inte att läsa: levels/vagbrytaren.json (with data/tuning.json and skepp/stor10.json): cannot be played under Modern: …". The notice names the level's file before the ship's, and says the ship "could not be read".
  - The tests' Pil has radius 9 (`EditorShipTest` line 100), one under the limit. C3 (no level check at load) passes every test.
- **Why it matters.** A larger ship is one of the first things a person building a ship tries. They are told it is saved and that the game will offer it. Then step 6 of "How to try it" fails, and the reason is a level they did not choose. The human check stands on exactly this route. Questions 1 and 4 ask about the reach and the bounds of values without saying that the radius is in effect capped below 10 e.
- **Fix.** Do any of these:
  - Make the same check when saving. Then either refuse with the reason, or save and say which levels the class cannot play, as the level editor's "Sparad som {0}. Spelet erbjuder den när felen är rättade." does.
  - Or offer the class on the levels it can play, and leave it out only of the others.
  - Either way, add a test with a radius the levels refuse, and put the limit to the customer as a question.

### B2 (Brist): no test shows that the shape built is the shape flown

- **What.**
  - `0118` line 16 says the outline "is drawn, not flown". The simulation uses only the radius. So when the plan's proof says a shape is "flygs" (flown), and the human check says "En skeppsform byggs i skeppseditorn och flygs", the only thing the shape can do in flight is be drawn.
  - `ShipDocumentTest.aShapeAndAClass…` flies the class in `sim`, where the outline has no effect. `EditorShipTest` checks the flown class's radius, weapons in the display, and speed. It never checks the outline the game draws. `editor-ship.png` is the editor's canvas, not a match.
  - C1 draws every own class in flight with the fighter's outline (`GameView.shapes()` line 1265). It passes all of FX_R11.20's tests and `ClassesGameTest`.
- **Why it matters.** The requirement is first of all an editor for ship shapes. A fault that flies the right values in the wrong shape would reach the human check unseen by the tests, and the plan's "flygs" would be true only of the values.
- **Fix.** In `EditorShipTest`, after F5 and after choosing Pil in the duel, find ship 0's outline in the match's `DrawList` and assert that it has Pil's nine corners, the nose at 13 e. Or add a render image of Pil in flight.

### N1 (Notering): claims in `0118` that no test holds

Each of these is in the code, as far as I read it. Each fault I planted passed every tagged test:

- two sides that **touch** (F1), and the centre **on** the outline (F2);
- the computer's class names refused for an own class (C2);
- a class the game's levels cannot play, refused at load (C3, see B1);
- a recording of a match with an own class that finds it by its name (C4);
- saving refused when another own class has the file (C5). This guard is all that keeps a player's earlier class from being overwritten;
- opening an own class from "Börja från" (C8). Only the broken file is walked, untagged, in `TextWalkTest`;
- own classes in the **team modes'** setup. I read that `DuelSetup` uses one list of classes for every mode (lines 965–978), but nothing runs it.

None is the plan's proof. C5 and C8 are the ones a player meets first. I suggest a test for each, or a line under "Not checked".

### N2 (Notering): "a new class is a copy of it" is not so for the player's own classes

`0118` line 26 says a new class from "Börja från" is a copy. For a game's class that is true: `ShipTool.start` makes "mitt-skepp" with no file. For an own class, `ShipTool.open` (lines 119–137) opens that file itself, and "Spara skeppet" writes over it while the name is unchanged. The game's help text says it rightly ("eller öppnar en av dina egna"). Only the ADR is off.

### N3 (Notering): question 5 asks whether bots should fly own classes, and they already can

`DuelSetup` offers the ship row to every seat that plays, a bot's included (line 978). `GameMatch` line 186 gives each seat the class chosen for it. So a bot in a duel's seat flies "pil (egen)" if it is chosen. `0118` line 74 says this, but under "Not checked". Question 5 reads as if bots never do. I suggest: "A bot in a seat flies the class chosen for it, own ones included. Should the bots of a team mode's free places, or the computer's ships, fly own classes too, and should own classes be offered in missions?"

### N4 (Notering): two snags in "How to try it"

- **Step 5** says to press "Spara" on the page. The page's button is "Spara skeppet", the last row but one, after four rows per corner (the bomber has eight corners, so the panel must be scrolled). The only button that reads "Spara" is the level's, in the command bar, and it is greyed in the rendered image.
- **Step 4**, "Press F5": after step 3, the text field last typed in still has the keyboard. While a field has it, the window ignores every key but Escape (`EditorScreen.java` lines 214–221), so F5 does nothing until the tester presses Esc or clicks the canvas. The level editor has always worked this way, but this route is all typing. I suggest "press Esc to leave the field, then F5", or the "Provspela" button.

### N5 (Notering): `ownShipFilesTheGameCannotTake…` is also tagged FX_R19.10

FX_R19.10 is "En trasig inställnings-, profil- eller sparfil ska sparas undan och ersättas med förval, med ett besked till spelaren." (A broken settings, profile or save file shall be set aside and replaced with defaults, with a notice to the player.) An own ship file is none of those, and the test asserts the opposite of setting it aside: "the player's file is left alone" (line 453). The pair follows the precedent of `GameSessionTest.anOwnLevelThatCannotBeReadIsNamed…`, which is tagged the same way. I note it, and do not ask for a change beyond what that precedent gets.

### N6 (Notering): the outline check applies to every version of the ship format, not only 6

`0118` line 41 says the check is in format 6, and that a version 6 file written by hand that the check now refuses is refused by name. `Formats.readShip` migrates first and checks after, so a file of version 2 to 5 is judged too. Version 5 was frozen at the W8 gate. No player can have such a file, since `skepp/` is new in this part, and every shipped class passes. So this changes nothing in practice, but the sentence is narrower than the code. Whether this is a frozen format changed is `arkitekturvakt`'s call.

### N7 (Notering): the render task fails in eight images until the `golden` commit

- `editor-ship.png` has no reference image.
- Seven editor images differ from theirs by 4 603 pixels each, from the new toolbar button "Skepp" and the help line's ", skepp". `0118` line 68 says so.

This is not a fault in the commit. It is a reminder that the `golden` commit must carry all eight images, not one.

## The customer's questions

Questions 1–4, 6 and 7 are sound as worded. Question 5 needs the rewording in N3. One question is missing, from B1: "An own class of radius 10 e or more cannot start on Vågbrytaren, and so is not offered at all. Should the editor refuse it when saving, should the class be offered on the levels it can play, or should the levels make room?"

## Round 2

Audited at `33521322` ("fix: ship editor round 1: names, checksum, levels, drawn outline") on 2026-12-18, in a detached scratch worktree (`rev-krav-g2`). I read the whole of `git diff 6c68f73a 33521322`, `0118` in full again (its decision, tests, "Not checked", "How to try it", questions 1–8 and "Reviews of part G"), the new and changed tests in full, and the game's words for the ship page in `assets/text/sv.json` (lines 1200–1262).

**Verdict: `pågår` is still right. Both Brist from round 1 are closed, and each Notering is closed or properly noted.** No Hinder, no Brist, three Notering. FX_R11.20 now has nineteen tagged tests. Each new one fails when the thing it claims is broken.

### What I ran

- **`./gradlew quick kravCheck`:** passed, 1 min 52 s in all. `kravCheck`: `414 requirements, 273 done, 368 cited by tests`, the same as in round 1. FX_R18.23 was already cited.
- **`kravGenerate`:** it left the tree clean, so the generated documents are current. The matrix row of FX_R11.20 lists the six new `EditorShipTest` tests and the two new `ShipShapeFormatTest` tests. FX_R18.23's row lists `EditorShipTest.aDuelInAnOwnClassPlaysBack…`.
- **Faults planted.** I planted one fault at a time with `perl`, ran the test class named, and reverted it with `git checkout`. `git status` was clean after each, and is clean now. P11 did not compile in its first form (Error Prone, `OperatorPrecedence`). I planted it again in a form that compiles, and the table lists that form.
- **A probe.** I copied a test class that I wrote outside the worktree into `client-core`, ran it, and deleted it. It saves a class built from the fighter at radius 9.5, 9.9, 9.95, 9.96, 9.97, 9.98 and 9.99, and reads the status line.
- **Not run:** `check`, `:client-core:renderTest`, `labb` and the determinism suites. I did not play the game. The fix changes no drawing code (`ShipTool` changes only in `save`), so I assume the images `bildgranskare` approved at `6c68f73a` are still the ones rendered. I did not check this.

| # | Fault | Where | Caught by |
|---|---|---|---|
| P1 | Saving does not try the class on the game's levels | `ShipTool.save`, the `checkOwnClassPlays` call removed | `aClassOneOfTheGamesLevelsCannotBePlayedWithIsNotSaved` |
| P2 | Loading does not try an own class on the levels (round 1's C3) | `GameData.addOwnClass`, the call removed | `ownShipFilesTheGameCannotTake…` |
| P3 | An own class "pil" is drawn with the fighter's outline (round 1's C1) | `GameView.shapes()` | `theOutlineBuiltIsTheOutlineDrawn…`, at the duel (line 701) |
| P3b | A nine-corner outline is drawn with eight corners | `GameScene`, the outline's `points` (line 531) | the same test, at the test play (line 691) |
| P4 | The own classes are left out of the recording's data checksum | `DuelRecording.ownClasses`, the condition made never true | `aDuelInAnOwnClassPlaysBack…` ("Expected ReplayException") |
| P5 | The game's classes are added to every recording's data checksum too | `DuelRecording.ownClasses`, `>= CLASSES.size()` to `>= 0` | **Not caught** by any `client-core` test (R2-N3) |
| P6 | A recording finds only the game's classes (round 1's C4) | `DuelRecording.classIndex` | `aDuelInAnOwnClassPlaysBack…` ("names a ship class this game lacks") |
| P7 | Saving writes over another own class's file (round 1's C5) | `ShipTool.save` | `aSaveDoesNotWriteOverAnotherOwnClass…` |
| P8 | Opening an own class from "Börja från" always fails (round 1's C8) | `ShipTool.open` | `aSaveDoesNotWriteOverAnotherOwnClass…` |
| P9 | The computer's class names are let through (round 1's C2) | `GameData.isGameClass` | `aNameTheGameOrARecordingCannotTake…` |
| P10 | Any name is let through | `DataChecks.CLASS_NAME` to `.+` | `ShipShapeFormatTest.aClassNameIs…`, and `EditorShipTest`'s `aNameTheGame…` and `aFaultyOutline…` |
| P11 | Two sides that touch are let through (round 1's F1) | `DataChecks.cross`, the four `on` clauses replaced by `false` | `sidesThatTouchALastCornerOnTheFirst…` |
| P12 | The centre on the outline counts as inside (round 1's F2) | `DataChecks.inside`, the boundary test made unreachable | `sidesThatTouchALastCornerOnTheFirst…` |
| P13 | A seat does not keep its class by name when the own classes are read again | `DuelSetup.carry`, the remap made unreachable | `aSeatKeepsItsOwnClassWhenTheOwnClassesAreReadAgain` |

P3 is caught only by the duel half of the outline test. A test play gives `GameView` the class in hand as its own class, so P3's swap draws Pil there anyway. P3b shows that the test play half catches an outline drawn wrong.

The probe: radius 9.5, 9.9, 9.95 and 9.96 save with "Skeppet är sparat som skepp/stor.json." Radius 9.97, 9.98 and 9.99 are refused with "Skeppet kan inte sparas: skepp/stor.json: the class 'stor' cannot be played on levels/vagbrytaren.json under Modern: [spawns[0]: inside the body 'kärnan', …]".

### Round 1's findings

| Round 1 | Answer at `33521322` | Checked how | Closed? |
|---|---|---|---|
| **B1** A class of radius 10 or more was saved, then never offered | `ShipTool.save` calls `GameData.checkOwnClassPlays`, the check loading makes. The refusal names the ship's file, the class, the level and why. Question 8 asks the customer. | P1, P2, the probe, and `aClassOneOfTheGamesLevels…` (radius 12 refused naming `levels/vagbrytaren.json` and 'kärnan'; nothing written; the title still "inte sparat (ändrat)"; radius 9 saves) | **Closed.** The limit is 9.97 e, not 10 (R2-N1). |
| **B2** Nothing showed that the outline built is the one drawn | `theOutlineBuiltIsTheOutlineDrawnInATestPlayAndInADuel` looks in the scene for a closed polyline with Pil's nine corners, its sides in Pil's proportions. It looks after F5 and in a duel, and checks that the fighter is not in the test play and is in the duel. | P3, P3b; read `drawsOutline` | **Closed** |
| **N1** Claims in `0118` with no test | Touching sides, the centre on a side, the last corner on the first, the computer's names, the level check at load, a recording finding an own class, a taken file, and opening from "Börja från" each have a test now. The team modes' setup is under "Not checked" (line 85). | P2, P6–P12 | **Closed** |
| **N2** "A new class is a copy" was not so for own classes | `0118` line 26 says an own class "is opened itself, so that saving it under its name writes over it". | read; `aSaveDoesNotWriteOver…` opens `skepp/pil.json` and saves it again | **Closed** |
| **N3** Question 5 | Reworded as I suggested (line 102). | read | **Closed** |
| **N4** "How to try it" | Step 4 says Esc, then F5 or "Provspela". Step 5 says to scroll to the end and press "Spara skeppet". Both words are in `sv.json` (lines 399, 1248). | read | **Closed** |
| **N5** FX_R19.10 on `ownShipFiles…` | Unchanged, as the precedent | read | Noted |
| **N6** The check applies to every version | `0118` lines 3 and 41 now say so, with the architecture review's B1. `quick` reads the samples of versions 2 to 5. | read; `quick` | **Closed** |
| **N7** The `golden` commit must carry eight images | `bild-g.md` approves `editor-ship.png` and the seven changed images. The `golden` commit is not made yet. | read | Noted, still open until that commit |
| **The missing question** (B1) | Question 8 | read | **Closed**, with R2-N1's number |

### The new tests: do they show what they claim?

| Test | Tags | Judgement |
|---|---|---|
| `ShipShapeFormatTest.sidesThatTouchALastCornerOnTheFirstAndACentreOnASideAreRefusedByName` | FX_R11.20 | Right. P11 and P12 are caught. Touching sides are refused with the words "sides 0 and 3 cross"; `0118` line 37 says "cross or touch". |
| `ShipShapeFormatTest.aClassNameIsLettersDigitsDashesAndUnderscoresSoThatARecordingCarriesIt` | FX_R11.20 | Right. P10 is caught. "Pil-två_2ö" reads back equal. |
| `EditorShipTest.aNameTheGameOrARecordingCannotTakeIsRefusedWhenSaving` | FX_R11.20 | Right. P9 and P10 are caught. Nothing is written under `skepp/`. |
| `EditorShipTest.aClassOneOfTheGamesLevelsCannotBePlayedWithIsNotSaved` | FX_R11.20 | Right. P1 is caught. |
| `EditorShipTest.aSaveDoesNotWriteOverAnotherOwnClassWhichIsOpenedFromStartFromAndSavedAgain` | FX_R11.20 | Right. P7 and P8 are caught. The file is byte-equal after the refused save, and after the second save only `skepp/pil.json` exists. |
| `EditorShipTest.aDuelInAnOwnClassPlaysBackAndIsRefusedByItsDataOnceTheClassHasChanged` | FX_R11.20, FX_R18.23 | Right on both. FX_R18.23 is "En inspelad match ska bära … kontrollsummor för … datafiler, och vägra spelas upp när de inte stämmer". The test plays a recording back to its recorded end with the class as it was, and has it refused once the class's file changes. P4 and P6 are caught. |
| `EditorShipTest.theOutlineBuiltIsTheOutlineDrawnInATestPlayAndInADuel` | FX_R11.20 | Right. It is the shape "flygs" that round 1 found missing. P3 and P3b are caught. |
| `EditorShipTest.aSeatKeepsItsOwnClassWhenTheOwnClassesAreReadAgain` | FX_R11.20 | The tag is acceptable, since it shows an own class staying offered and flown. P13 is caught. `0118` line 74 calls the test untagged (R2-N2). |
| `EditorShipTest.ownShipFilesTheGameCannotTake…`, changed | FX_R11.20, FX_R19.10 | Right. It now holds the level check at load: "skepp/g-stor.json: the class 'stor' cannot be played on levels/vagbrytaren.json under …", ship's file first. P2 is caught. |

No test is tagged in advance. `OwnClasses` is a test helper in `client-core`'s test sources that calls `GameData.addOwnClass` as the game does.

### `0118` against the code and the game's words

- **Decision (lines 20–55).** It matches what I read and what the plants show, except R2-N1's number and the two untested claims in R2-N3.
- **Tests (57–76).** They match, except line 74 (R2-N2).
- **"Not checked" (78–85).** Lines 83 and 85 are true as written.
- **"How to try it" (87–94).** It can be followed with the words of `sv.json`. Step 3's "Keep the radius under 10 e" lets 9.97 to 9.99 through, and the game refuses those (R2-N1).
- **Questions 1–8 (98–105).** They are sound and match the code. Question 5 is as suggested in round 1. Question 7 matches the test: a changed class's recording is refused. Question 8 is the missing question, with R2-N1's number.
- **"Reviews of part G" (107–113).** It reports round 1's findings and answers as the reports have them.

### Findings, round 2

No Hinder, no Brist, three Notering.

#### R2-N1 (Notering): the radius limit is 9.97 e, not 10

- **What.** `0118` line 47 and question 8 say "a class of radius 10 e or more" cannot start on Vågbrytaren. "How to try it" step 3 says "Keep the radius under 10 e". Vågbrytaren's start points lie 459.97 e from the middle of 'kärnan' (radius 450). In the probe, 9.96 saves and 9.97, 9.98 and 9.99 are refused. `EditorShipTest`'s comment on `TOO_SMALL_LEVEL` says it right: "less than 10 e outside".
- **Why it matters.** A tester who follows step 3 to the letter and tries 9.98 is refused. The customer answers question 8 about a limit that is not quite the one the game has.
- **Fix.** Say "9.97 e or more" in line 47 and question 8, and "9.9 e at most" in step 3.

#### R2-N2 (Notering): `0118` calls a tagged test untagged

- **What.** `0118` line 74 says "`EditorShipTest`, untagged: a seat keeps its own class when the own classes are read again". `EditorShipTest.java` line 706 tags it `@Krav("FX_R11.20")`, and the matrix row lists it.
- **Why it matters.** It is a small mismatch between the ADR and the matrix. The tag itself is acceptable.
- **Fix.** Move it into line 63's tagged list, or drop the tag.

#### R2-N3 (Notering): two claims of line 55 that no test holds

- **What.**
  - "A match flown only in the game's classes keeps the checksum it had, and older recordings play." P5 adds the game's classes to every recording's checksum, and it passes every `client-core` test. Only `session/src/test/resources/replay/v1/flight.replay` is a stored recording, and `DuelRecording` does not read it.
  - "A seat … falls back to the fighter when the class is gone." I read the fallback in `DuelSetup.carry` (line 799: a loadout not offered goes to the first). Nothing runs it with an own class gone. A class can go, for example, when an own class "pil" is opened and saved as "Pil": `EditorModel.ownFile` gives the same file, so the class "pil" no longer exists.
- **Why it matters.** Neither is the plan's proof. The first matters for recordings made before part G, which nothing has shipped yet. The second is a path a player can reach.
- **Fix.** A test for each, or a line under "Not checked".

### Is `pågår` right, and what is needed for `klar`?

`pågår` is right. Before `klar`:

1. The `golden` commit installs `editor-ship.png` and the seven changed editor images, rendered from the reviewed code. After that, `:client-gdx:renderTest` is green.
2. The customer signs the W9b human check, "En skeppsform byggs i skeppseditorn och flygs", and answers questions 1–8. If an answer changes behaviour, the tests that assert it change, and this audit has to be repeated for them.

R2-N1 to R2-N3 can be dealt with in the wave and do not hold the requirement.
