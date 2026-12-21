# 0118 W9b part G: the ship editor

**Status:** in force. 2026-12-18, wave W9b, part G (`0111`). Written in English at the customer's request. Changes `format.api` (`Formats.writeShip`, `ShipDef.MOST_CORNERS` and `MOST_REACH`, and a stricter check of a class's name and outline, in every ship version read), `editorcore.api` (`ShipDocument`, new) and `clientcore.api` (`EditorSession.Tool.SHIP`). No format version changes. The customer answered questions 1, 4, 6 and 9 on 2026-12-19 (`0121`; addendum last).

## Context

FX_R11.20 (Kan, Förslag): "En editor för skeppsformer och skeppsklasser." The plan asks for tests in `editor-core` where a shape and a class are built, saved, read and flown, and where the format's check refuses a faulty shape by name. Its human check: "En skeppsform byggs i skeppseditorn och flygs" (`docs/genomforandeplan.md`, W9b).

The requirement does not say:
- what of a class can be edited;
- where a player's own classes are kept, or where they can be flown;
- what makes an outline faulty.

Each choice below is the builder's (`0111`), for the customer to change.

A class's outline (`ShipDef.shape`) is drawn, not flown: the simulation hits and collides with the class's circle (`radius`). An outline therefore changes no state sum. The class's values do, as any class's.

## Decision

**A tool of the level editor.** The ship editor is a tool of the editor, `Tool.SHIP`, key ",", as the campaign is (`0074`): a document of its own beside the level. While the tool is in hand:
- the canvas shows the class large, instead of the level: its outline, the circle it collides with, the circle of the reach its outline may have, its centre and its nose (+x), each corner marked, a corner beyond the reach in red;
- the property panel shows the class's page;
- Undo, Redo, the title, the check's list and the warning of unsaved changes are the class's.

**What can be edited.** On the page:
- "Börja från": a class of the game (the fighter, the scout, the bomber, the defender), of which a new class is a copy, or one of the player's own, which is opened itself, so that saving it under its name writes over it;
- the name;
- the values `ShipDocument.VALUES`: radius, mass, engine force, turn rate, hull, shield and its delay and rate, energy and its rate, fuel and its mass;
- each corner of the outline, by x and y in e, the nose along x; a corner added halfway along the side after a corner; a corner removed, down to three.

A class keeps the weapons, equipment and magazines of the class it started from (question 3). A mother ship is no class to build: it is drawn and flown by its parts.

**The format judges the outline.** The ship format refuses, by name:
- a class without a name, or with a name of anything but letters, digits, '-' and '_' (a recording names a class by its name, and a space or ':' in it would break the recording);
- more than 24 corners (`ShipDef.MOST_CORNERS`);
- a corner where the one before it is;
- two sides that cross or touch;
- the centre of mass (0, 0) not inside the outline;
- a corner further from the centre than 1.5 times the radius (`ShipDef.MOST_REACH`).

The shipped classes reach at most 1.30 radii (the enemy fighter), and all pass. The check needs no new version: format 6 is W9b's and is not frozen before its gate, and no player has written a ship file before this part (`0112`). The check runs on every ship file read, after its migration to version 6, so it also tightens the frozen versions 2 to 5, as `0064` tightened every format's whole numbers. No shipped file and no sample of versions 2 to 5 is refused, and their tests still read them. A ship file written by hand before this part that the check now refuses is refused by name.

From this part on, players write ship files of version 6. A field added to version 6 later in W9b would make every own class saved before it unreadable; it would be named in the main menu, and the game would go on. Nothing ships before the W9b gate. The limits of 24 corners and 1.5 radii are frozen with format 6 at that gate: a looser one later is a widening, a tighter one needs version 7 (question 1).

`Formats.writeShip` writes a class in the current version after the check, so that a class saved reads back equal. `ShipDocument` holds the class being built, each change a step to undo, and gives the first thing the format refuses (`problems()`); the panel shows one fault at a time.

**A player's own classes.** Saving writes `skepp/<name>.json` among the player's own files, beside `banor`, `uppdrag` and `kampanjer`. Saving is refused, with the reason on the status line and nothing written, when the format refuses the class, it is the name of a class of the game or of the computer, another own class has the file, or one of the game's levels cannot be played with the class. The last names the ship's file, the class, the level and why: a class of radius 9.97 e or more does not fit Vågbrytaren's start points beside its body 'kärnan', so the editor refuses it when saving rather than the game leaving it out later (question 8).

At start, and when the player leaves the editor after saving a class, the game reads the own classes. Each comes after the game's classes, so the game's places in the list stay. A file the game cannot take is logged and named in the main menu, and the game goes on:
- a file the format refuses;
- a mother ship;
- a class with the name of one of the game's, of the computer's, or of another own class;
- a class one of the game's levels cannot be played with, named by the ship's file first.

**Flying it.** An own class is offered beside the game's in the setup of a duel and of the team modes, shown as "<name> (egen)", and is flown and recorded by its name as theirs are. A seat keeps its class by name when the own classes are read again, and falls back to the fighter when the class is gone. A recording's data checksum takes in the written form of each own class its seats fly, so a recording of a class changed since is refused by its data at the start, as a recording made with other tuning is; a match flown only in the game's classes keeps the checksum it had, and older recordings play. F5 with the ship tool in hand flies the class in hand on the level in hand; a class the format refuses is not flown, and the status line says why.

## Tests

- `ShipShapeFormatTest` (`format`), tagged FX_R11.20: a class written is in the current version and reads back equal, and one of another version is not written; the format refuses each faulty outline by name, written and read: too few corners, crossing sides, the centre outside, a corner beyond the reach, a corner where the one before is, 25 corners, no name; 24 corners, and a corner on the reach, pass; two sides that touch, the last corner where the first is, and the centre on a side are refused by name; a name of anything but letters, digits, '-' and '_' is refused, and "Pil-två_2ö" reads back equal.
- `ShipDocumentTest` (`editor-core`):
  - tagged FX_R11.20: a shape and a class are built (corners moved, added and removed, values set), saved, read back equal and flown in a duel, where it speeds up and turns as its values say; an outline the format refuses is named by the format's words and not saved; a mother ship is no class to build;
  - untagged: every change is undone and done again, the same value again is no step, and a refused change changes nothing.
- `EditorShipTest` (`client-core`), tagged FX_R11.20:
  - a ship is built in the panel, saved among the own files and flown by F5 at its own values;
  - Undo, New and leaving the editor are the ship's while the tool is in hand;
  - a faulty outline is listed in the format's words and is neither saved nor flown;
  - an own ship is offered in the setup, chosen and flown in a duel, and in the next game opened on the same files;
  - own ship files the game cannot take are named in the main menu, and the game goes on, among them a class of radius 12 that Vågbrytaren cannot start;
  - a name the game or a recording cannot take ("pil två", "pil:1", the computer's `enemy-fighter`) is refused when saving, and nothing is written;
  - a class of radius 12 is not saved, the refusal naming `levels/vagbrytaren.json`; at radius 9 it saves;
  - a save does not write over another own class, and an own class chosen in "Börja från" is opened and saved again;
  - a duel in an own class plays back to its end, and is refused by its data once the class's file has changed (also FX_R18.23);
  - the outline built is the outline drawn, found in the scene of an F5 test play and of a duel;
  - a seat keeps its own class when the own classes are read again, and falls back to the fighter when the class's file is gone.
- `EditorPanelFitTest`: the ship page fits the panel in both languages. `TextWalkTest` walks the page's words.
- Reference image `editor-ship.png` (new, `GameRenderTest`, tagged FX_R11.20): the ship tool in hand, the bomber as start with its nose pulled out. The editor's other images change by the toolbar's new button and the help line's new word. In a separate `golden` commit after the image review.

## Not checked

- How building a ship feels in the window, and how an own class flies against the game's. That is the W9b human check.
- Corners are moved by numbers in the panel, not by the mouse on the canvas (question 2).
- A mission's player flies the fighter, and the computer's ships fly the computer's classes, as before. A seat's class is chosen in the setup as for the game's classes, whoever sits in it.
- A recording of a match with an own class plays back only while the class is as it was; one changed since is refused at the start, and one removed is not found.
- A test play from a mission's checkpoint flies the fighter, not the class in hand: the checkpoint does not keep the class.
- That a match flown only in the game's classes keeps the checksum it had before this part is read in the code, not held by a test: the tests record and play back in one run.
- Own classes in the team modes' setup: it is the duel's list of classes, which the tests run in a duel only.

## How to try it

1. Open the editor from the main menu.
2. Take the tool Skepp (",", the last button of the toolbar).
3. Choose a class in "Börja från", give it a name, change its values and its corners in the panel; the canvas shows it. Keep the radius at 9.9 e or less, or the save is refused (question 8).
4. Press Esc to leave the field last typed in, then F5 to fly the class on the level in hand (or the "Provspela" button); Esc to come back.
5. Scroll to the end of the page and press "Spara skeppet", then leave the editor.
6. In a duel's setup, choose "<name> (egen)" as a player's ship.

## Questions for the customer, at W9b's human check

1. Is 1.5 times the radius the right reach for an outline, and 24 corners enough? Or should the radius follow the outline by itself? The answer is wanted before the W9b gate, when format 6 freezes.
2. Should corners also be moved with the mouse on the canvas?
3. Should a class's weapons, equipment and magazines be chosen in the ship editor too?
4. Should the editor bound the values to ranges of their own, beyond what the format refuses, so that an own class cannot be far stronger than the game's?
5. A bot in a seat flies the class chosen for it, own ones included. Should the bots of a team mode's free places, or the computer's ships, fly own classes too, and should own classes be offered in missions?
6. Is the name enough as the class's name in the menus, or should a class have a display name of its own? The answer is wanted before the W9b gate, when the formats freeze: it would change ship format 6, as a field.
7. A recording of a match with an own class that has since changed is refused. Should it rather be warned of and played?
8. A class of radius 9.97 e or more cannot start on Vågbrytaren, so the editor refuses to save it. Should it rather be saved and offered on the levels it can play, or should the levels make room?

## Reviews of part G

Round 1, at `bf71098e`. Reports: `docs/waves/W9b/arkitektur-g.md`, `krav-g.md`, `bild-g.md`. No reviewer found a **Hinder**.

- **The image review (`bildgranskare`):** `editor-ship.png` and the seven editor images changed by the new button and help word approved.
- **The architecture review (`arkitekturvakt`):** **B1:** the outline check runs on every version read. Answered: said in the decision and the `ShipDef` row. **B2:** an own class was outside the recording's data checksum. Answered: it is inside it, held by a test, planted against. **B3:** a name with a space or ':' broke recordings. Answered: the format refuses it, held by tests. **B4:** the refusal of a class a level cannot play had no test. Answered: held at saving and at reading, planted against. **N1:** tests for touching sides, the last corner on the first, the centre on a side. **N2:** said in the decision and question 1. **N3:** `problems()`'s Javadoc says it gives the first fault; the `ShipDef` row says "cross or touch"; `DataChecks`' copies of the limits are private. **N4:** a seat keeps its class by name, held by a test. **N5:** said under "Not checked". **N6:** the `golden` commit.
- **The requirements audit (`kravrevisor`):** `pågår` right. **B1:** a class of radius 10 or more was saved and then never offered. Answered: saving refuses it and names the level; question 8. **B2:** nothing showed the outline built is the one drawn. Answered: a test finds it in the scene of a test play and of a duel, planted against. **N1:** tests for each claim but the team modes' setup, which is under "Not checked". **N2:** "Börja från" opens an own class, now said. **N3:** question 5 reworded. **N4:** "How to try it" names "Spara skeppet" and Esc before F5. **N5, N6, N7:** noted, N6 with the architecture review's B1.

Round 2, at `33521322`. No reviewer found a **Hinder** or a **Brist**; every round-1 finding is closed but those noted.

- **The architecture review:** **R2-N1:** the checksum of a match in the game's classes only is not held by a test. Noted under "Not checked". **R2-N2:** the seat's fallback to the fighter is now held by the seat test. **R2-N3:** `ShipDef`'s `id` and `DataChecks.shape` now name the name rule and "cross or touch".
- **The requirements audit:** `pågår` right. **R2-N1:** the radius limit is 9.97 e, not 10; the decision, step 3 and question 8 now say so. **R2-N2:** the seat test is tagged FX_R11.20, as the list now says. **R2-N3:** answered with the architecture review's R2-N1 and R2-N2.

## Requirements

FX_R11.20 stays `pågår` until the W9b human check: whether the ship editor serves its purpose is a person's judgement.

## Addendum: the W9b gate (2026-12-18)

**The ship format bounds a class's values (flight-lab judge, `flyglabb-grind.md`, B3).** The format accepted any engine force that was not negative, and the editor set it with no range. The engine's jet reaches `jet.range × engineForce / jet.referenceForce` behind the ship (60 e for the fighter's 2 200), and pushes what lies in it by the engine's force over that thing's mass. The judge flew an own class of mass 1 000 000 and engine force 1 000 000 000. Its jet reached a fighter 6 540 e away and changed its velocity to (−445 271, 430 328) e/s in one step. Ship format 6 freezes at this gate, and a tighter check after it needs version 7, so the bounds come now.

The builder's choice: each value in the table below has bounds, public constants on `ShipDef` beside `MOST_CORNERS`. The values the table does not name are not bounded above; see "What is not bounded" below. The format's check (`DataChecks.ship`) refuses a class outside them by the value's name, for example "engineForce: at most 10000.0, not 220000.0". Each bound is inclusive. The bounds are wide enough that every shipped class and sample passes with room, at least half again inside each bound, which a test holds. They are tight enough that the jet reaches no more than 273 e and pushes no harder than 5 000 e/s² at the nozzle.

| Value | Bound | The shipped extreme |
|---|---|---|
| `radius` | 2 to 400 e (`LEAST_RADIUS`, `MOST_RADIUS`) | the drone's 4, the carrier's 180 |
| `mass` | 2 to 2 000 (`LEAST_MASS`, `MOST_MASS`) | the drone's 4, the carrier's 400 |
| `engineForce` | at most 10 000 (`MOST_ENGINE_FORCE`): with the shipped tuning a jet of at most 273 e, pushing a ship of the least mass by at most 5 000 e/s² at the nozzle | the minelayer's 6 000 |
| `engineForce` over `mass` | at most 1 000 e/s² (`MOST_ACCELERATION`) | the minelayer's 375 |
| `turnRate` | at most 1 080 °/s (`MOST_TURN_RATE`) | the drone's 420 |
| `hull` | at most 10 000 000 (`MOST_HULL`) | the stress level's ship's 1 000 000, a hull that does not run out (`0102`); of the game's classes, the carrier's 1 000 |
| `shield` | at most 10 000 (`MOST_SHIELD`) | the carrier's 200 |
| `shieldDelay` | at most 60 s (`MOST_SHIELD_DELAY`) | the carrier's 4 |
| `shieldRate` | at most 1 000 a second (`MOST_SHIELD_RATE`) | the carrier's 25 |
| `energy` | at most 10 000 (`MOST_ENERGY`) | the defender's 200 |
| `energyRate` | at most 1 000 a second (`MOST_ENERGY_RATE`) | the defender's 30 |
| `fuel` | at most 10 000 (`MOST_FUEL`) | the defender's 180 |
| `fuelMass` | at most 0.1 (`MOST_FUEL_MASS`) | every class's 0.01 |
| each piece of `equipment` | at most 10 (`MOST_EQUIPMENT_MASS`) | the defender's afterburner's 1.5 |
| `sideThrusters.force` | at most 10 000 (`MOST_SIDE_FORCE`, the engine's most) | the scout's 650 |
| `sideThrusters.force` over `mass` | at most 1 000 e/s² (`MOST_ACCELERATION`, as the engine's) | the scout's 108 |
| `sideThrusters.settle` | at most 10 s (`MOST_SETTLE`) | the scout's 0.5 |
| each of `magazines` | 1 to 1 000 rounds, as before part G | the computer's minelayer's 8 mines and bomber's 8 bombs |

The two side-thruster rows came in the gate's second round (`arkitektur-grind.md` R2-B2, `flyglabb-grind.md` R2-N1). Before them, a class of mass 2 with side thrusters of 10 000 and a `settle` of 10⁹ was read: a sideways push of 5 000 e/s², five times what its engine was allowed.

**What is not bounded.** These values are checked only as before part G (a number, positive or not negative, or within the class's radius), with no upper bound:

- a side thruster's `offset`, held within the class's radius, which is bounded;
- a mother ship's motion and fighters: `mother.maxSpeed`, `sight`, `standoff`, `launchEvery`, `pull` and `pullRange`. `launchMost` (1 to 16) and `launchTotal` (1 to 1 000) were bounded already;
- a mother ship's parts: how many there are (at least one), each part's `hull` and `directionDegrees`, and a turret's `turnRate` and `fieldOfViewDegrees` (above 0, at most 360). A part's place and radius lie within the class's radius, which is bounded, and a direction wraps.

The ship editor makes no mother ship and shows no side thrusters, so only a hand-edited file reaches these. They freeze with format 6 as they are: a bound on any of them later needs version 7. Question 9 covers them.

The lower bounds that were there stay: a positive radius, mass and hull, and nothing negative. The bounds hold for every class, mother ships too, and, as the outline's check does, for every ship version read, after its migration. No shipped file and no sample of any version breaks them. An own class saved since part G that breaks them is refused by name when the game reads the own classes, and the game goes on. Nothing has shipped, so only a tester's file can be such a class.

These are the format's bounds, frozen with format 6 at this gate: a looser bound later is a widening, a tighter one needs version 7. Question 4 asks whether the editor should hold an own class to narrower ranges of its own, nearer the game's classes. An answer to it is wanted before the freeze: if the customer wants the format itself to hold such ranges, they must be set now.

**The jet's push is held to the hard cap.** The jets push after the ships have moved and been capped (`World.advance`), so a ship's velocity could stand far above the hard cap until its next move. The judge saw about 620 000 e/s, 400 times the cap of 1 500, reported in `WorldView` to the bots and the display. FX_R04.15 calls the cap a safety limit for every object. This was a fault of the simulation, now mended for ships and loose objects: `Jets.push` holds each ship and loose object it pushes to the hard cap, as their move holds them. Shots are not held: the jet pushes a shot with no cap, and nothing in `sim` holds a shot to the hard cap. That gap is older than W9b, and is left for FX_R04.15's own audit (`krav-grind.md` R2-N2). A velocity below the cap is not touched, so with the shipped classes nothing changes. The lab's sum `0x1e14f245d0ef8b0a` holds, with 103 of 103 rows met. So do the medium duel's reference sum (`MatchDeterminismTest`) and the uncrewed mother ship's (`0x3f354362c124d271`).

### Tests

- `ShipBoundsFormatTest` (`format`), tagged FX_R11.20:
  - each bound refuses a value beyond it by name, read from a file: the radius and the mass at both ends, the engine force, the acceleration, the turn rate, the hull, the shield and its delay and rate, the energy and its rate, the fuel and its mass, a piece of equipment's mass, the side thrusters' force, their force over the mass, and their `settle`;
  - a value at its bound is read.
  - Planted: the bounds skipped fails at the first refusal. In the second round, the side thrusters' force over the mass loosened a billionfold fails, and so does `settle`'s bound loosened the same.
- `ShipBoundsFormatTest.everyShippedClassAndSampleLiesWellInsideTheBounds`, untagged since the second round, for it checks the data, not the format: every shipped class, the stress level's ship and every sample of every version lies at least half again inside each bound.
- `ShipDocumentTest.aClassBeyondTheFormatsBoundsIsNamedAndNotSaved` (`editor-core`), tagged FX_R11.20. A class with the judge's ten-times engine of 220 000 is refused by name, and not saved; so is one whose engine pushes its light hull at 1 500 e/s². Within both bounds it is saved.
- `JetTest.whatTheJetPushesIsHeldToTheHardCap` (`sim`), tagged FX_R05.05 and FX_R04.15. An engine of 1 000 000 000 on a mass of 1 000 000 pushes a fighter behind it to exactly the hard cap, and a stone to no more than the cap.
  - Planted: the old `Jets` fails at "the fighter at the hard cap … but was 757575.2".

### Questions for the customer

9. Are the format's bounds in the table above right for format 6, and may the values under "What is not bounded" (a mother ship's motion, fighters and parts, a side thruster's offset) freeze unbounded? Wanted before the W9b gate's freeze, with question 4.

## Addendum, 2026-12-19: the customer's answers

The customer answered questions 1, 4, 6 and 9 of "Questions for the customer" in the chat, each to keep what is built. `0121` records each question and answer word for word, and what they do and do not decide. Nothing in this note's decision changes.
