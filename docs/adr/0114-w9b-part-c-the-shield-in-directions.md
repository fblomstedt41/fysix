# 0114 W9b part C: the shield in directions

**Status:** in force. 2026-12-17, wave W9b, part C (`0111`). Written in English at the customer's request. Changes `format.api` (`RuleSet.shieldsInDirections`, rule format 2) and `sim.api` (`ShipStatus.sectors`). The customer answered question 1 on 2026-12-19 (`0121`; addendum last).

## Context

FX_R06.11 (Kan, FS-2007): "Sköld i riktningar (fram, sidor, bak) som kan slås ut var för sig." The plan's delivery 3 for W9b says the same. It asks for "provbilder av riktad sköld … godkända av `bildgranskare`".

A ship's shield has so far been one number. It takes every hit before the hull, recharges `shieldRate` a second for energy once `shieldDelay` seconds have passed without a hit, and is emptied by destruction and by the shield pulse (`0080`). The requirement does not say how many parts there are, how large each is, who has them, or how a part recharges. Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**A rule set, not a class.** The first version of this part gave the shield in directions to the defender alone, through a field of ship format 6. The flight-lab review found that this broke the class balance that FX_R03.04 asserts: each pairing of classes must win 35–65 % of its duels with the neutral bot (`ClassBalanceTest`). The builder then measured the defender with the shield in parts at many values. Each row is 40 duels per pairing, with the defender's share against it as the attacker's:

| Defender: shield per part, hull, other | scout v defender | fighter v defender | bomber v defender |
|---|---|---|---|
| 85, 210 (the class's values) | 7.5 % | 8.8 % | 13.8 % |
| 30, 210 | 56.3 % | 60.0 % | 76.3 % |
| 38, 230 | 36.3 % | 42.5 % | 66.3 % |
| 38, 240 | 32.5 % | 40.0 % | 63.7 % |
| 39, 235 | 36.3 % | 40.0 % | 68.8 % |
| 42, 250, recharge 8 a second | 38.8 % | 23.8 % | 55.0 % |
| 38, 230, delay 1.5 s | 21.3 % | 36.3 % | 70.0 % |

The scout's steady fire and the bomber's heavy blows pull in opposite directions. A part large enough to stand the scout's stream is too large for the bomber to break, and the other way round. No value of the shield, the hull, the recharge rate or its delay brings all three pairings into the band. (The rows assume a blast strikes one part, as decided below.) Widening the band would weaken a verification rule, so it is not done.

So the shield in directions is a rule: the rule set **"Riktad sköld"** ("Directional shields" in English) lays every ship's shield in four parts. It has Modern's values in all else. It is no mode's standard, so the player chooses it, as "Bara laser" (`0113`). The classes, and the rule sets the balance is asserted under (Modern and Klassisk), are as they were. Under the rule set itself the classes are not in balance, and the band is not asserted there, as under "Bara laser". The flight-lab review measured 20 duels a pairing with the neutral pilot: the bomber took 17.5 % against the defender, the fighter 27.5 % against the bomber, and the scout 32.5 % against the defender. `ClassBalanceTest` gives exactly its earlier result: the scout takes 40.0 % against the defender.

**Four parts, each the class's shield.** The front lies within 45 degrees of the nose and the back within 45 degrees of the tail; the left and the right lie between them. The requirement's "sidor" are two parts, one to each side. Each part holds the class's `shield`, so a full shield in directions holds four times the class's shield. The ship's shield is the sum of its parts. A ship attacked from one side meets the shield a whole one of its class had; one attacked from two sides meets twice that.

**A hit is taken by the part on its side.** That part takes the shield's loss, up to what it holds, and the rest goes to the hull. The other parts keep theirs. A part at zero is knocked out: a hit on its side goes whole into the hull, while the other sides still hold. What "its side" is depends on what hits:

- **A shot:** where it struck the ship, measured from the ship's centre as the two met during the step.
- **A beam:** where it ended on the ship.
- **A wall or a body:** the side toward the surface, by the surface's normal where the ship touched it. A ship that strikes a wall at a slant takes the blow on the side that met the wall, not on the nose it flew with.
- **A ramming or a loose object:** the side toward the other's centre as they met.
- **A blast's wave** (a bomb, a wreck, a shield pulse): the side toward the blast's centre.

**Damage from no side is shared.** A zone and a star's heat surround the ship. Each of the four parts takes a quarter of such damage, as far as it holds, and the rest goes to the hull.

**Recharge, weakest first.** The recharge is the class's. It starts `shieldDelay` seconds after the last hit on any part, and adds `shieldRate` a second, for energy, to the whole shield. The amount goes to the weakest part first, up to the class's shield, then to the next. So a knocked-out part comes back first, as fast as a whole shield of the class would. A shield emptied on all four sides takes four times as long to fill.

**Emptied and filled whole.** A ship destroyed, by its hull running out or outright, loses every part. A ship that comes back has every part full. The shield pulse empties every part. Its impulse counts the sum of the parts over four, so a full ship pulses as hard as it does under other rules. The pulse thus spends four times the shield for the same push.

**Who has it.** Under the rules, every ship whose class has a shield: the players' ships and the computer's (Waves, a mission's groups, a mother ship's fighters), as one hit is for every ship under "Bara laser". A mother ship keeps its own shield, which is its parts' (`0084`). One hit (`0113`) still destroys a ship whatever its parts hold, in a rule set with both.

**Rule format 2, extended.** The field `shieldsInDirections` joins rule format 2, which part B opened for the wave (`0113`), on the same two conditions: it is not frozen until W9b's gate, and nothing ships from `w9b` before it. `RulesV1ToV2` gives a version 1 rule set false, and refuses a version 1 file that names the field. `bara-laser.json`, the one rule set already in version 2, gets the field false. The constructor of format 2 as part B left it stays, with false, and `withTimeLimit` carries the field. A recording names its rule set by its path, so the new file changes no other recording. A recording of a match under "Bara laser" sums a rule file that has changed, as recordings are bound to their build (`0050`).

**What the rest of the game sees.** `ShipStatus.sectors` gives the four parts in the order front, left, back, right. It is empty for a shield that is one whole, and `ShipStatus.shield` stays the sum. The constructor with W9's nineteen values stays, with no parts. The state sum takes the rule, and each ship's parts, only under rules that have it. Every other sum holds: the lab's is still `0x1e14f245d0ef8b0a`, and a test shows that two ships with the same sum of shield in different parts have different sums. The duel bot counts on its weakest part: it trades fire while that part holds its share, and dodges once a side is open. It does not yet turn a strong side to the enemy or aim at a weak one, and W9b does not teach it (the addendum of 2026-12-18).

**The display.** The ship's HUD line reads `Skrov 210   Sköld F 85 V 85 B 85 H 85` ("Hull … Shield F … L … B … R …" in English) in place of the one shield figure. In the picture each part is an arc around the ship, in its colour and turning with it. The arcs are 60 degrees wide with 30 degrees between them, and each is as bright as its part is full: from 0.15 for a part nearly spent to 0.6 for a full one. A part knocked out is not drawn, so the open side shows. The arcs keep outside the ring that a ship too small to read is drawn as (FX_R08.10), which would otherwise hide them. The hit's own mark on the shield (FX_R14.14) is unchanged.

## Tests

- `DirectionalShieldTest` (`sim`), tagged FX_R06.11:
  - Under the rule set, each of the four parts takes a laser hit on its side and the others keep theirs.
  - A part knocked out lets the next hit on its side go whole into the hull, while the others hold. The same ship, turned, takes the next hit on its back.
  - A cannon shot is taken by the part on the side it strikes.
  - A wall struck at a slant is taken by the side toward it, not the nose.
  - A blast is taken by the part facing it.
  - A ramming is taken by the part of each ship that faced the other.
  - The computer's ships have their shield in parts too.
- `DirectionalShieldTest`, untagged: a ship destroyed through one part keeps no shield in the others, and comes back with all four full; damage from no side (a zone) is shared; a knocked-out part comes back first; the pulse of a full shield in parts is as hard as the class's shield and empties every part; under Modern the shield is one whole and has no parts.
- `ShieldPartsSumTest` (`sim`): the parts are in the state sum.
- `DirectionalShieldRulesFormatTest` (`format`):
  - Tagged FX_R06.11: the shipped rule set has the field and Modern's values in all else.
  - Untagged: the other rule sets do not have the field; a timed copy keeps it; a version 1 rule set does not have it, and one that names it is refused.
- `GameViewTest` (`client-core`), tagged FX_R06.11:
  - The HUD line and four arcs, and a knocked-out front's arc missing.
  - The left part, worn, is told as V in the HUD and drawn on the ship's left, beside it, after the ship has turned, and above it once the ship points along x.
- Reference images: `game-shield.png` (new: the classes' probe match under the rule set, every ship's four arcs full) and `game-shield-parts.png` (new, tagged FX_R06.11: two seconds later, the defender's front and right worn, the scout's front and right knocked out, the ships drawn as rings). `game-classes.png` is as it was.

## Not checked

- Whether the arcs read in play, at speed and among effects, and whether a worn part is told apart from a full one at a glance. That is the W9b human check.
- How a match under the rule set plays, and the balance of the classes under it. That balance is not asserted.
- Waves and the team modes played under the rule set, and a recording of it played back.

## Questions for the customer, at W9b's human check

1. Should the shield in directions be a rule set, as built, or a class's? A class with it does not fit the band of FX_R03.04 at any value the builder found; see the table. Under the rule set the classes are out of balance (the bomber takes 17.5 % against the defender): should the band hold there too? The answer is wanted before the W9b gate: a class's shield in directions needs a field in ship format 6, and takes one out of rule format 2, and both formats freeze there.
2. Should each part hold the class's whole shield, as built, so that a shield in parts holds four times as much? Or should the class's shield be split over the parts?
3. The plan's automatic proof for the new formats says "editorn läser och skriver fälten", the shield in directions among them. For this field it is not met. The field is in the rule format, and no editor reads or writes a rule file: the game has no editor for rule sets. The version change, the migration and the sample are met (rule format 2, `RulesV1ToV2`, the version 1 sample). Is the field without an editor acceptable for this gate? If question 1 is answered "a class's", the field would come under part G's ship editor (`0118`), and the editor's part of the proof would be asked of it. (Added at the W9b gate, 2026-12-18, from the gate's requirements audit, B3.)

## How to try it

1. Spela. Läge: Duell. Bana: Tvillingarna.
2. Regler: Left once from `Modern`, to `Riktad sköld` (the list wraps).
3. Spelare 2: `människa` for a second person, or a bot.
4. Starta.

Four arcs lie round each ship, one per side, each as bright as its part is full. The HUD reads `Skrov … Sköld F … V … B … H …`: front, left, back, right. Let the other ship hit one side until that part is gone: its arc disappears, and the next hit there goes into the hull. Turn the full side toward the fire. A part that has been knocked out is the first to recharge. (Added at the W9b gate, 2026-12-18, from the route of the playtest protocol.)

## Requirements

FX_R06.11 is shown by `DirectionalShieldTest`, `DirectionalShieldRulesFormatTest`, `GameViewTest` and the image `game-shield-parts.png`.

## Reviews of part C

Round 1 reviewed `9cb87953`, in which the defender's class had the shield in directions. The reports are `docs/waves/W9b/flyglabb-c.md`, `arkitektur-c.md`, `krav-c.md` and `bild-c.md`.

- **The flight lab (`flyglabb-domare`):**
  - **H1:** the class balance broke. The scout took 16.3 % against the defender. Answered by the rule set above.
  - **B1:** a wall took the part ahead of the flight; and a ship touching a wall at the start of a step had the damage shared. Answered by the surface's normal, and by naming damage from no side by its cause.
  - **B2:** shots and rammings judged the side from the ship's centre at the end of the step. Answered by the contact's own geometry.
  - **B3:** a ship destroyed through its hull kept its other parts. Answered by emptying them.
  - **N4:** the bot judged its shield by the sum. Answered by its weakest part.
  - **N1–N3:** taken into the text above.
- **The architecture review (`arkitekturvakt`):** no Hinder or Brist.
  - **A1:** the parts were not shown to be in the state sum. Answered by a test.
  - **A2:** damage from no side was told by the centre's coordinates. Answered by its cause.
  - **A3:** the bot's literal 4. Removed.
  - **A4:** `FormatVersion`'s Javadoc. Answered.
  - **A5:** the recordings' sum and the uninstalled images. Answered above and by the `golden` commit.
- **The requirements audit (`kravrevisor`):**
  - **B1:** no test hit a side already knocked out. Answered.
  - **B2:** the image test fails until its reference is installed. Answered by the `golden` commit after the image review.
  - **N1:** no test of a shot's or a ramming's part. A cannon test was added.
  - **N2:** no test of the parts after respawn. Answered.
  - **N3:** the display's sides were not tested. Answered by the left-part test.
  - **N4:** the tag on the shared damage test. Removed.
  - **N5:** the editor writes no ship files. Answered at the time as no longer applying, as the field is in the rules. That answer was disputed in round 2: the plan's proof that the editor reads and writes the field is not met for it. Since the W9b gate it is question 3.
- **The image review (`bildgranskare`)** approved both images of round 1, with notes:
  - **A1:** no image showed a part knocked out. The new `game-shield-parts.png` shows two on the scout.
  - **A2–A6:** notes on how faint a worn part is, the arrow across the front arc at far zoom, and the full arcs looking like a dashed ring. These are left to the human check.
  - Round 1's `game-classes.png` is withdrawn; that image is unchanged.

Round 2 reviewed `14622e99`, the rule set. The round-2 sections of the same reports:

- **The flight lab:** every round-1 finding closed. The class balance is the parent's in every cell. A wall, a cannon shot and a ramming take the right part in every measured case. A ship destroyed keeps no shield. Every sum under other rules is the parent's.
  - **New Brist:** the text claimed no class gains under the rule set. The measured figures replace that claim above.
- **The architecture review:** no Hinder or Brist.
  - **A6:** no test of a ramming's part. Answered by a test.
  - **A7:** comments of the class-based design. Rewritten.
  - **A3:** the full part is still worked out in the bot and the picture apart from the simulation. Left as it is: all three take the class's shield.
- **The requirements audit:** the requirement shown; the images wait for the `golden` commit (B2).
  - **N7:** a ramming. Answered by a test.
  - **N8:** the computer's ships. Answered by a test.
  - **N9:** arcs mirrored top to bottom. Answered by the left part above the ship.
  - **N10:** the tag on the destroyed ship's test. Removed.
- **The image review:** both new images approved.
  - **A7:** the arcs turned with the heading without the turn the outline is drawn ahead by. Answered: they use the same heading. Rendered again with it, both images are byte for byte the ones approved, so they stand.
  - **A2–A6, A8:** left to the human check.

## Addendum, 2026-12-18: the bot and the shield's sides were not taken up by part H (the W9b gate)

"What the rest of the game sees" above says the duel bot "does not yet" turn a strong side to the enemy or aim at a weak one. That was left to part H, the bots (`0111`). Part H (`0119`) did not take it up. Today the duel bot counts on its weakest part: it trades fire while that part holds its share, and dodges once a side is open. It does not turn its strong side to the enemy, and it does not seek out the enemy's weak side. Nothing in W9b changes that. It is open, for the customer to raise at the human check if it matters. `0119` lists it with the other things left to part H.

## Addendum, 2026-12-19: the customer's answers

The customer answered question 1 of "Questions for the customer" in the chat, each to keep what is built. `0121` records each question and answer word for word, and what they do and do not decide. Nothing in this note's decision changes.
