# 0113 W9b part B: the laser alone, and one hit

**Status:** in force. 2026-12-17, wave W9b, part B (`0111`). Written in English at the customer's request. Changes `format.api` (`RuleSet`, rule format 2) and `sim.api` (`Pilot.armedBy`).

## Context

FX_R06.12 (Kan, FS-2007): "Ett läge där alla bara har laser och en träff förstör skeppet." The plan's delivery 4 for W9b: "Ett läge där alla bara har laser och en träff förstör skeppet", proven by "en regeluppsättning som spelas i ett matchtest där en träff förstör".

The laser came in W8 (`0080`): a beam that hits at once, out to 1 200 e, for 40 damage and 50 energy. Only the defender class carries it. The requirement does not say whether the mode is a rule set or a game mode, what "alla" covers, or what "en träff" counts. Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**A rule set, not a game mode.** The plan asks for a rule set, and a rule set can be played in every mode the player chooses rules for: a duel, the team modes, a tournament. Rule format 2 adds two fields:

- `onlyWeapon`: the id of the one weapon every player's ship carries in place of its class's own; null for the class's own weapons.
- `oneHit`: true when one hit by a shot destroys a ship, whatever its shield and hull.

The two are apart, so that a rule set may have either without the other. The checks refuse a blank `onlyWeapon`. The simulation refuses a match whose rules name a weapon the match does not have. `RulesV1ToV2` gives a version 1 rule set neither, and refuses a version 1 file that names either. `modern.json` and `klassisk.json` stay at version 1 and are migrated as they are read; a copy of `modern.json` is the version 1 sample. The rule format is raised once for the wave, on the same two conditions as ship format 6 (`0112`): it is not frozen until W9b's gate, and nothing ships from `w9b` before it; a later part that changes it extends `RulesV1ToV2`. `RuleSet`'s constructor of format 1 stays, but the game's own code copies a rule set with the full constructor, so that a copy keeps the two fields (`GameMatch.timed`, and the editor's check).

**The shipped rule set "Bara laser"** (`data/rules/bara-laser.json`, "Laser only" in English): Modern's values, with `onlyWeapon` the laser and `oneHit` true. It is no mode's standard, so the player chooses it. The game offers it third, after Modern and Klassisk.

**Who has the laser alone.** Each player's ship, a bot's included: its class carries the laser in one mount and nothing else, with the class's magazine for it if it has one. Everything else about the class is kept: its hull, shield, energy, engine, equipment and ability. The second weapon's button then fires nothing. `Pilot.armedBy(RuleSet)` makes the armed pilot; the simulation arms every player's pilot with it as the match starts, and the game gives a bot the class armed the same way, so that the bot knows what it carries. The computer's ships (Waves, a mission's groups, a mother ship's fighters) and a level's turrets keep their weapons: "alla" is read as all the players. A mission is flown under the first rule set, Modern, as before (the setup offers no rules for it), so not under this one.

**What one hit is.** A hit by a shot or by a beam, from a ship or a turret: the hits whose cause is `SHOT`. It destroys the ship at once, as if its shield and hull had run out, and books the kill on whoever fired. A ramming, a wall, a body, a loose object, a blast's wave, a star or a zone hurts as before. An invulnerable ship and a ship a won mission spares are not destroyed.

**Energy.** The laser costs 50 energy a shot and every player class holds at least 100, so every class can fire it. Its rate (one shot each 2 s) and charge are the laser's own.

**The duel bot and the laser.** The duel bot fires a beam only when its nose lines up with the target (`DuelBot.beamWouldHit`, W8). Under "Bara laser", the hardest bots fired 3 to 14 times in two minutes on the shipped duel levels, against 166 to 471 under Modern. On Tvillingarna neither was shot down in two minutes; on the other four levels ships were (the builder's probe, not kept). The mode works, but a player meets a hesitant bot in it. Part H (FX_R12.05, the bots) is where the bot's aim is changed; this part does not change the bot.

## Tests

- `LaserOnlyTest` (`sim`), tagged FX_R06.12: under the rule set, a fighter whose class carries the cannon and the bomb fires the laser, and one hit destroys a ship with full shield and hull, either way round; the second mount fires nothing.
- `LaserOnlyTest`, untagged: the laser alone without the one hit hurts by its damage; the one hit with the classes' own weapons destroys by the cannon too, and a ramming is no shot; a match without the weapon the rules name is refused.
- `LaserOnlyRulesFormatTest` (`format`): the shipped rule set (tagged FX_R06.12); the other shipped rule sets have neither field; a version 1 rule set gets neither and one that names them is refused; a blank weapon is refused.
- `LaserOnlyInTheGameTest` (`client-core`), tagged FX_R06.12: the game's rule set played as the game plays it, two shipped fighters, which carry no laser, flown by the hardest bots on Månringen. Every ship fires the laser alone, a ship is shot down, and each hit on a ship destroys it in the same step.

## Not checked

- How the mode plays: whether one laser shot a kill is fun, and whether the laser's slow charge suits it. That is the W9b human check.
- A player against the hesitant bot.

## Requirements

FX_R06.12 is shown by `LaserOnlyTest`, `LaserOnlyRulesFormatTest` and `LaserOnlyInTheGameTest`.
