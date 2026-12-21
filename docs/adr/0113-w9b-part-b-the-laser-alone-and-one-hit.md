# 0113 W9b part B: the laser alone, and one hit

**Status:** in force. 2026-12-17, wave W9b, part B (`0111`). Written in English at the customer's request. Changes `format.api` (`RuleSet`, rule format 2, and `RuleSet.withTimeLimit`; `ShipDef.withWeapons`) and `sim.api` (`Pilot.armedBy`, and what `MatchSetup`, `Simulations.create` and `Simulations.check` say of the rules).

## Context

FX_R06.12 (Kan, FS-2007): "Ett läge där alla bara har laser och en träff förstör skeppet." The plan's delivery 4 for W9b: "Ett läge där alla bara har laser och en träff förstör skeppet", proven by "en regeluppsättning som spelas i ett matchtest där en träff förstör".

The laser came in W8 (`0080`): a beam that hits at once, out to 1 200 e, for 40 damage and 50 energy. Only the defender class carries it. The requirement does not say whether the mode is a rule set or a game mode, what "alla" covers, or what "en träff" counts. Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**A rule set, not a game mode.** The plan asks for a rule set, and a rule set can be played in every mode the player chooses rules for: a duel, the team modes, a tournament. Rule format 2 adds two fields:

- `onlyWeapon`: the id of the one weapon every player's ship carries in place of its class's own; null for the class's own weapons.
- `oneHit`: true when one hit by a shot destroys a ship, whatever its shield and hull.

The two are apart, so that a rule set may have either without the other. The checks refuse a blank `onlyWeapon`. The simulation refuses a match whose rules name a weapon the match does not have. `RulesV1ToV2` gives a version 1 rule set neither, and refuses a version 1 file that names either. `modern.json` and `klassisk.json` stay at version 1 and are migrated as they are read; a copy of `modern.json` is the version 1 sample. The rule format is raised once for the wave, on the same two conditions as ship format 6 (`0112`): it is not frozen until W9b's gate, and nothing ships from `w9b` before it; a later part that changes it extends `RulesV1ToV2` and rewrites `bara-laser.json`. `RuleSet`'s constructor of format 1 stays. The game's own code copies a rule set only by `RuleSet.withTimeLimit`, which sits in the record and carries every field, so that a copy keeps the two (`GameMatch.timed`, and the editor's check).

**The shipped rule set "Bara laser"** (`data/rules/bara-laser.json`, "Laser only" in English): Modern's values, with `onlyWeapon` the laser and `oneHit` true. It is no mode's standard, so the player chooses it. The game offers it third, after Modern and Klassisk.

**Who has the laser alone.** Each player's ship, a bot's included: its class carries the laser in one mount and nothing else, with the class's magazine for it if it has one. Everything else about the class is kept: its hull, shield, energy, engine, equipment and ability. The second weapon's button then fires nothing. Without its other weapons' rounds a class is lighter: the fighter's mass falls from 13.5 to 11.5 and its acceleration rises about 17 %, from 163 to 191 e/s² (`flyglabb-domare`'s measurement). The setup still offers the number of bombs, which then does nothing. `Pilot.armedBy(RuleSet)` makes the armed pilot, through `ShipDef.withWeapons`, which sits in the record and carries every field of the class. The simulation arms every player's pilot with it as the match starts, and the game gives a bot and the display the class armed the same way, so that the bot knows what it carries and the display names the laser. The setup's check (`LevelRules`) judges the pilots as they were set up, before they are armed; for the laser, with no rounds, that is stricter than the truth. The computer's ships (Waves, a mission's groups, a mother ship's fighters) and a level's turrets keep their weapons: "alla" is read as all the players. A mission is flown under the first rule set, Modern, as before (the setup offers no rules for it), so not under this one.

**What one hit is.** A hit by a shot or by a beam, from a ship or a turret. It destroys the ship at once, as if its shield and hull had run out, and books the kill on whoever fired. It holds for every ship, the computer's too: in Waves one laser shot destroys an enemy, and one enemy shot a player. Shrapnel is no hit in this sense: a wreck's or a rock's pieces hurt by their damage, as before, so that a ship that shoots another down near it is not killed by the wreck, nor the kill booked on the dead ship. A ramming, a wall, a body, a loose object, a blast's wave, a star or a zone hurts as before. An invulnerable ship and a ship a won mission spares are not destroyed.

**The state sum.** `oneHit` and `onlyWeapon` enter the rules' part of the sum, each only when it is set, so every sum of a match under rules without them holds.

**Recordings.** `modern.json` and `klassisk.json` do not change, so a recording's data checksum under them does not move, and the new file comes last among the rule sets, so the index a recording names still means the same rule set. A recording under "Bara laser" stores the pilots as set up, and its playback arms them as the match did (`arkitekturvakt` played one back to the same end sum; no test does).

**Energy.** The laser costs 50 energy a shot and every player class holds at least 100, so every class can fire it. Its rate (one shot each 2 s) and charge are the laser's own.

**The duel bot and the laser.** The duel bot fires a beam only when its nose lines up with the target (`DuelBot.beamWouldHit`, W8). Under "Bara laser", the hardest bots fired 3 to 14 times in two minutes on the shipped duel levels, against 166 to 471 under Modern. On Tvillingarna neither was shot down in two minutes; on the other four levels ships were (the builder's probe, not kept). The mode works, but a player meets a hesitant bot in it. This part does not change the bot. It left the bot's aim to part H (FX_R12.05, the bots), which did not change it either (the addendum of 2026-12-18, and question 4).

## Tests

- `LaserOnlyTest` (`sim`), tagged FX_R06.12: under the rule set, a fighter whose class carries the cannon and the bomb fires the laser, and one hit destroys a ship with full shield and hull, either way round; the second mount fires nothing.
- `LaserOnlyTest`, untagged: the laser alone without the one hit hurts by its damage; the one hit with the classes' own weapons destroys by the cannon too, and a ramming is no shot: its first blow hurts by its damage; a wreck's shrapnel hurts the ship beside it but does not destroy it; the two fields enter the state sum only when set; a match without the weapon the rules name is refused.
- `LaserOnlyRulesFormatTest` (`format`): the shipped rule set (tagged FX_R06.12); a timed copy keeps both fields; the other shipped rule sets have neither field; a version 1 rule set gets neither and one that names them is refused; a blank weapon is refused.
- `LaserOnlyInTheGameTest` (`client-core`), tagged FX_R06.12: the game's rule set played as the game plays it, two shipped fighters, which carry no laser, flown by the hardest bots on Månringen. Each player's display names the laser and not the class's cannon, every ship fires, and fires the laser alone, a ship is shot down, and each hit on a ship destroys it in the same step. A second test, also tagged, takes the rule set as a team mode plays it, with a time limit, and arms every class a player may fly: each carries the laser alone, keeps its hull, shield, engine and side thrusters, and has the energy to fire it.

## Not checked

- How the mode plays: whether one laser shot a kill is fun, and whether the laser's slow charge suits it. That is the W9b human check.
- A player against the hesitant bot.
- Waves and the team modes played under the rule set, and a recording of it played back.

## How to try it

1. Spela. Läge: Duell. Bana: Tvillingarna.
2. Regler: Right twice from `Modern`, to `Bara laser`.
3. Spelare 2: `människa` for a second person, or step the row to `bot Bruno, svår`.
4. Starta.

Every ship carries the laser alone, whatever its class, and one hit by a shot destroys it. The laser fires once every two seconds, and the HUD names it. The `bomber` row is still offered and does nothing (question 5). A ramming, a wall or a planet hurts as before. Against the bot, expect it to hesitate: it fires only when its nose lines up with you (question 4).

The rules row is shared by every mode but the mission, so a rule set chosen in a duel stays chosen in the next mode until it is changed.

## Questions for the customer, at W9b's human check

Added at the W9b gate (2026-12-18, the gate's requirements audit, B1). The choices below were the builder's, and no one had asked about them.

1. "Alla" is read as all the players: each player's ship, a bot's included, carries the laser alone. The computer's ships (Waves, a mission's groups, a mother ship's fighters) and a level's turrets keep their own weapons. So do a mother ship's turrets, its gunner's included: see `0117`, addendum of the W9b gate, and its question 10. Is that the reading, or should they carry the laser alone too? FX_R06.12 is `klar` on this reading.
2. One hit holds for every ship, the computer's too. The setup offers the rule set in every mode but the mission, Waves included. So in Waves under "Bara laser" the player has the laser alone, while every enemy keeps its own weapons and destroys the player with one shot. Should Waves offer "Bara laser" at all? If so, should the enemies carry the laser too, or should the one hit not hold for their shots?
3. A mission is flown under its own rule set, Modern, and the setup offers no other. Should a mission be flyable under "Bara laser"?
4. The hardest duel bot hesitates with the laser: 3 to 14 shots in two minutes on the shipped duel levels, and on Tvillingarna no one was shot down. Part H did not change this (see the addendum below). Is that acceptable for now, or should the bot's aim with the laser be changed before this mode is judged?
5. The setup still offers a number of bombs under "Bara laser", which then does nothing. Should the row be hidden under a rule set with one weapon?

## Requirements

FX_R06.12 is shown by `LaserOnlyTest`, `LaserOnlyRulesFormatTest` and `LaserOnlyInTheGameTest`.

## Reviews of part B

`flyglabb-domare` (`docs/waves/W9b/flyglabb-b.md`) and `arkitekturvakt` (`docs/waves/W9b/arkitektur-b.md`) found no hindrance. What changed after them:

- A wreck's shrapnel destroyed a ship by one hit, and booked the kill on the wreck; now shrapnel hurts by its damage. New test.
- The display named the class's own weapon; now it is given the armed class. The match test reads the display.
- The two fields did not enter the state sum; now they do, when set. New test.
- `sim.api` and `granssnitt.md` say that a match arms its pilots and that the check refuses a weapon the match lacks.
- The hand copies of a rule set and a ship class became `RuleSet.withTimeLimit` and `ShipDef.withWeapons`, in the records.
- This note: the lighter ship, the computer's ships under the one hit, recordings, the setup's check, and that a later part rewrites `bara-laser.json`.

`kravrevisor` (`docs/waves/W9b/krav-b.md`) found `klar` earned, with one shortcoming: nothing guarded the team mode's timed copy, so a copy that dropped the two fields went unseen. Now a format test and the game's test take the timed rule set. Its notes: every ship of the match test must fire, every class a player may fly is armed in a test, and the ramming test fails when a ramming destroys at once. That the menu offers the rule set is shown by the game's list of rule sets (`GameDataTest`), which the setup's rules row steps through; no test moves the row.

Round 2 of the three reviews (in the same reports) found nothing left to mend in part B. After it: the state-sum test also shows the one weapon in the sum for ships the arming does not change, and a format test shows that `ShipDef.withWeapons` with a class's own weapons gives the class as it was, for every shipped class.

## Addendum, 2026-12-18: the hesitant laser bot was not taken up by part H (the W9b gate)

"The duel bot and the laser" above says that part H is where the bot's aim is changed. Part H (`0119`) did not change it. It added the sling and the curved aim, and the curved aim leaves a bot that carries a beam out (`DuelBot.curving`). The bot still fires the laser only when its nose lines up with the target (`DuelBot.beamWouldHit`), as in W8. So under "Bara laser" a player still meets a hesitant bot. Nothing in W9b changes that. It is open, and question 4 puts it to the customer. `0119` lists it with the other things left to part H.
