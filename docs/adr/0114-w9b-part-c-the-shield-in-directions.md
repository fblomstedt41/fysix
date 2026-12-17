# 0114 W9b part C: the shield in directions

**Status:** in force. 2026-12-17, wave W9b, part C (`0111`). Written in English at the customer's request. Changes `format.api` (`ShipDef.directionalShield`, ship format 6) and `sim.api` (`ShipStatus.sectors`).

## Context

FX_R06.11 (Kan, FS-2007): "Sköld i riktningar (fram, sidor, bak) som kan slås ut var för sig." The plan's delivery 3 for W9b says the same, and asks for "provbilder av riktad sköld … godkända av `bildgranskare`".

A ship's shield has so far been one number: it takes every hit before the hull, recharges after `shieldDelay` seconds without a hit at `shieldRate` a second for energy, and is emptied by destruction and by the shield pulse (`0080`). The requirement does not say how many parts there are, how large each is, which classes have them, or how a part recharges. Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**Four parts, each the class's shield.** A class with `directionalShield` has four parts: the front within 45 degrees of the nose, the back within 45 degrees of the tail, and the left and the right between them. The requirement's "sidor" are two parts, one to each side. Each part holds the class's `shield`, so a full shield in directions holds four times the class's shield, and the ship's shield is the sum of its parts. A ship attacked from one side meets the shield of a whole ship of its class, as before; one attacked from two sides meets twice as much.

**A hit is taken by the part that faces it.** The point a hit is told at (where a shot or a beam struck, where two ships or a ship and an object touched, where a ship struck a wall) decides the part: the part facing that point from the ship's centre takes the shield's loss, up to what it holds, and the rest goes to the hull. The other parts keep theirs. A part at zero is knocked out: a hit on its side goes into the hull, while the other sides still hold.

**Damage from no side is shared.** A zone, a star's heat and a blast's wave are told at the ship's own centre. Such damage comes from no one side, so each of the four parts takes a quarter of it, as far as it holds, and the rest goes to the hull.

**Recharge, weakest first.** The recharge is the class's: it starts `shieldDelay` seconds after the last hit on any part, and adds `shieldRate` a second, for energy, to the whole shield. The amount goes to the weakest part first, up to the class's shield, then to the next. So a knocked-out part comes back first, as fast as a whole shield of the class would, and a shield emptied on all four sides takes four times as long to fill.

**Emptied and filled whole.** Destruction empties every part, and a ship that comes back has every part full. The shield pulse empties every part. Its impulse counts the sum of the parts over four, so a full defender pulses as hard as it did before it had parts, and a half-spent one as hard as half a full shield; without this the defender's pulse would be four times as strong.

**One hit still destroys.** Under rules with `oneHit` (`0113`) a shot destroys a ship whatever its parts hold.

**The defender alone.** The format's checks refuse the field on a mother ship (its shield is its own parts', `0084`) and on a class with no shield. Of the shipped classes only the defender has it; it was the class with the heaviest shield and the laser. Its file goes from version 4 to 6, with `mother` and `sideThrusters` null. Its values do not change: hull 210, shield 85, `shieldDelay` 3 s, `shieldRate` 15 a second, energy 200. It now holds 85 on each side, 340 in all, and an emptied shield takes about 23 s to fill where it took about 6.

**Ship format 6, extended.** The field `directionalShield` joins ship format 6, which part A opened for the wave (`0112`), on the same two conditions: it is not frozen until W9b's gate, and nothing ships from `w9b` before it. `ShipV5ToV6` gives a version 5 class false, and refuses a version 5 file that names the field. `scout.json`, the one class already in version 6, gets the field false. The constructor of format 6 as it stood after part A stays, with false. `ShipDef.withWeapons` (`0113`) carries the field.

**What the rest of the game sees.** `ShipStatus.sectors` gives the four parts in the order front, left, back, right; it is empty for a shield that is one whole, and `ShipStatus.shield` stays the sum. The constructor with W9's nineteen values stays, with no parts. The state sum takes the parts only for a ship whose shield is in directions, so every other sum holds (the lab's is still `0x1e14f245d0ef8b0a`). The duel bot judges its shield against the four parts' full sum; it does not yet turn a strong side to the enemy or aim at a weak one.

**The display.** The ship's HUD line reads `Skrov 210   Sköld F 85 V 85 B 85 H 85` ("Hull … Shield F … L … B … R …" in English) in place of the one shield figure. In the picture each part is an arc around the ship in its colour, turning with it, 60 degrees wide with 30 degrees between the arcs, as bright as the part is full: from 0.15 for a part nearly spent to 0.6 for a full one. A part knocked out is not drawn, so the open side shows. The arcs keep outside the ring a ship too small to read is drawn as (FX_R08.10), which would otherwise hide them. The hit's own mark on the shield (FX_R14.14) is unchanged.

## Tests

- `DirectionalShieldTest` (`sim`), tagged FX_R06.11: each of the four parts takes a hit on its side and the others keep theirs; a part knocked out lets its side's hit through to the hull while the others hold, and the same ship, turned, takes the next hit on its back; damage from no side (a zone) is shared by the four parts. Untagged: a knocked-out part comes back first; the pulse of a full shield in directions is as hard as the class's shield and empties every part; a shield that is one whole has no parts.
- `DirectionalShieldFormatTest` (`format`), tagged FX_R06.11: the shipped defender has the shield in directions and no other class has it; a version 5 class has none and one that names the field is refused; the field is refused on a mother ship and on a class without a shield.
- `GameViewTest.aShieldInDirectionsIsShownInFourPartsAndAPartKnockedOutIsNot` (`client-core`), tagged FX_R06.11: the HUD line, and four arcs of which a knocked-out part's is missing.
- Reference images: `game-classes.png` (changed: the defender's four arcs, full) and `game-shield-parts.png` (new, tagged FX_R06.11: two seconds later in the same match, the front and the right worn down, the arcs outside the ring of a ship too small to read).

## Not checked

- Whether the arcs read in play, at speed and among effects, and whether a worn part is told apart from a full one at a glance. That is the W9b human check.
- Whether the defender is now too strong, and whether a quarter-shared zone or star is fair to it.
- A defender in Waves or in a team mode; a recording of a match with one played back.

## Questions for the customer, at W9b's human check

1. Four parts, each of the class's shield, so that the defender holds 340 in all: is that the shield the customer meant, or should the class's shield be split over the parts (21.25 each)?
2. Should more classes than the defender have it, or should it be a piece of equipment to choose?

## Requirements

FX_R06.11 is shown by `DirectionalShieldTest`, `DirectionalShieldFormatTest`, `GameViewTest` and the image `game-shield-parts.png`.
