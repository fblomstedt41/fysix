# 0118 W9b part G: the ship editor

**Status:** in force. 2026-12-18, wave W9b, part G (`0111`). Written in English at the customer's request. Changes `format.api` (`Formats.writeShip`, `ShipDef.MOST_CORNERS` and `MOST_REACH`, and a stricter check of a class's outline in ship format 6), `editorcore.api` (`ShipDocument`, new) and `clientcore.api` (`EditorSession.Tool.SHIP`). No format version changes.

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
- "Börja från": a class of the game (the fighter, the scout, the bomber, the defender) or one of the player's own; a new class is a copy of it;
- the name;
- the values `ShipDocument.VALUES`: radius, mass, engine force, turn rate, hull, shield and its delay and rate, energy and its rate, fuel and its mass;
- each corner of the outline, by x and y in e, the nose along x; a corner added halfway along the side after a corner; a corner removed, down to three.

A class keeps the weapons, equipment and magazines of the class it started from (question 3). A mother ship is no class to build: it is drawn and flown by its parts.

**The format judges the outline.** Ship format 6 refuses, by name:
- a class without a name;
- more than 24 corners (`ShipDef.MOST_CORNERS`);
- a corner where the one before it is;
- two sides that cross or touch;
- the centre of mass (0, 0) not inside the outline;
- a corner further from the centre than 1.5 times the radius (`ShipDef.MOST_REACH`).

The shipped classes reach at most 1.30 radii (the enemy fighter), and all pass. The check is in format 6 without a new version: format 6 is W9b's and is not frozen before its gate, and no player has written a ship file before this part (`0112`). A ship file of version 6 written by hand before this part that the check now refuses is refused by name.

`Formats.writeShip` writes a class in the current version after the check, so that a class saved reads back equal. `ShipDocument` holds the class being built, each change a step to undo, and lists what the format refuses (`problems()`).

**A player's own classes.** Saving writes `skepp/<name>.json` among the player's own files, beside `banor`, `uppdrag` and `kampanjer`. Saving is refused, with the reason on the status line and nothing written, when the format refuses the class, its name makes no file name, it is the name of a class of the game or of the computer, or another own class has the file.

At start, and when the player leaves the editor after saving a class, the game reads the own classes. Each comes after the game's classes, so the game's places in the list stay. A file the game cannot take is logged and named in the main menu, and the game goes on:
- a file the format refuses;
- a mother ship;
- a class with the name of one of the game's, of the computer's, or of another own class;
- a class one of the game's levels cannot be played with.

**Flying it.** An own class is offered beside the game's in the setup of a duel and of the team modes, shown as "<name> (egen)", and is flown and recorded by its name as theirs are. F5 with the ship tool in hand flies the class in hand on the level in hand; a class the format refuses is not flown, and the status line says why.

## Tests

- `ShipShapeFormatTest` (`format`), tagged FX_R11.20: a class written is in the current version and reads back equal, and one of another version is not written; the format refuses each faulty outline by name, written and read: too few corners, crossing sides, the centre outside, a corner beyond the reach, a corner where the one before is, 25 corners, no name; 24 corners, and a corner on the reach, pass.
- `ShipDocumentTest` (`editor-core`):
  - tagged FX_R11.20: a shape and a class are built (corners moved, added and removed, values set), saved, read back equal and flown in a duel, where it speeds up and turns as its values say; an outline the format refuses is named by the format's words and not saved; a mother ship is no class to build;
  - untagged: every change is undone and done again, the same value again is no step, and a refused change changes nothing.
- `EditorShipTest` (`client-core`), tagged FX_R11.20:
  - a ship is built in the panel, saved among the own files and flown by F5 at its own values;
  - Undo, New and leaving the editor are the ship's while the tool is in hand;
  - a faulty outline is listed in the format's words and is neither saved nor flown;
  - an own ship is offered in the setup, chosen and flown in a duel, and in the next game opened on the same files;
  - own ship files the game cannot take are named in the main menu, and the game goes on.
- `EditorPanelFitTest`: the ship page fits the panel in both languages. `TextWalkTest` walks the page's words.
- Reference image `editor-ship.png` (new, `GameRenderTest`, tagged FX_R11.20): the ship tool in hand, the bomber as start with its nose pulled out. The editor's other images change by the toolbar's new button and the help line's new word. In a separate `golden` commit after the image review.

## Not checked

- How building a ship feels in the window, and how an own class flies against the game's. That is the W9b human check.
- Corners are moved by numbers in the panel, not by the mouse on the canvas (question 2).
- A mission's player flies the fighter, and the computer's ships fly the computer's classes, as before. A seat's class is chosen in the setup as for the game's classes, whoever sits in it.
- A recording of a match with an own class plays back only while the class is as it was; a class changed or removed since makes a recording that does not play back to its end.

## How to try it

1. Open the editor from the main menu.
2. Take the tool Skepp (",", the last button of the toolbar).
3. Choose a class in "Börja från", give it a name, change its values and its corners in the panel; the canvas shows it.
4. Press F5 to fly it on the level in hand, Esc to come back.
5. Press "Spara" on the page, and leave the editor.
6. In a duel's setup, choose "<name> (egen)" as a player's ship.

## Questions for the customer, at W9b's human check

1. Is 1.5 times the radius the right reach for an outline, and 24 corners enough? Or should the radius follow the outline by itself?
2. Should corners also be moved with the mouse on the canvas?
3. Should a class's weapons, equipment and magazines be chosen in the ship editor too?
4. Should the editor bound the values to ranges of their own, beyond what the format refuses, so that an own class cannot be far stronger than the game's?
5. Should bots fly own classes, and should own classes be offered in missions?
6. Is the name enough as the class's name in the menus, or should a class have a display name of its own?
7. Should a recording of a match with an own class that has since changed be refused, or warned of?

## Requirements

FX_R11.20 stays `pågår` until the W9b human check: whether the ship editor serves its purpose is a person's judgement.
