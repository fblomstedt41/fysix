# 0115 W9b part D: wormholes

**Status:** in force. 2026-12-17, wave W9b, part D (`0111`). Written in English at the customer's request. Changes `format.api` (`WormholeDef`, `LevelDef.wormholes`, level format 10), `sim.api` (`SimEvent.WentThrough`), `editorcore.api` (`ObjectKind.WORMHOLE`) and `clientcore.api` (`EditorSession.Tool.WORMHOLE`). The customer answered question 4 on 2026-12-19 (`0121`; addendum last).

## Context

FX_R07.03.15 (Kan, FS-2007): "Föremålet maskhål ska finnas: par som flyttar föremål med bibehållen hastighet. Egenskaper: par, radie." The requirement does not say what passes, where in the other mouth something comes out, what happens to a tether, or how a pair is made in the editor. Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**A mouth is an object, and names its pair.** `WormholeDef(id, x, y, radius, pair)`: a circle, and the name of the other mouth. Two mouths that name each other make a wormhole. A record per mouth, not per pair, because the editor places, moves, lists and names objects that have one place each. A level may hold any number of pairs.

**Level format 10, one version for W9b.** Level format 9 was W9's one version, and is frozen at W9's gate. Which comes first, W9's gate or W9b's freeze, is set out in `0112`'s addendum of 2026-12-18 and asked there in question 4. W9b's additions to a level go in version 10, as one version for the wave, on the same two conditions as rule format 2 (`0113`): it is not frozen until W9b's gate, and nothing ships from `w9b` before it. `LevelV9ToV10` gives a level of version 9 no wormholes, and refuses a version 9 file that names the field. A later part of W9b adds its field to the same migration, and then rewrites every file of version 10 in the tree with it: the shipped levels, the editor's defaults, the format's sample and the probe levels. A level or a block that an editor built from `w9b` saved among a player's own files before that part is refused after it; nothing ships from `w9b`, so no player has one. The shipped levels the editor wrote, and the editor's defaults, are moved to version 10 so that the editor saves them back as they are; the hand-written ones stay at their versions and are migrated when read.

**What the format checks, and what the simulation checks.** The format checks that each mouth's name is unique among the level's objects and that its radius is positive. Whether its pair is another mouth that names it back is the simulation's check (`LevelRules`), as for every name of another object, such as a computer ship's path. So a level being built may hold a mouth not yet paired, and the editor can save it. The simulation's check also refuses a mouth without room round it: its radius and the largest ship's must be clear of every wall, every body and the path of every body that circles a still centre, as for an anchored object, and inside the field, so that nothing comes out over its edge or across a wrapping field's seam. In a wrapping field the margin is one step more, the longest step anything takes: a shot's at the hard speed cap plus the largest muzzle speed of the match. An object is judged before it wraps, so what comes over the seam in a step must not land inside a mouth, which it would then never pass. `Simulations.check` says so.

**What passes.** A ship, a shot and a loose object pass. A destroyed or landed ship does not, nor a mother ship or its parts, which move together. A shot fired in the step has not flown yet, and does not pass in it: it is fired after the shots move, and judged from behind the gun it would seem to have reached a mouth it never touched. An anchored object never moves, so it never reaches a mouth. A beam does not bend through a wormhole: it is drawn and hits in the one step. A carried flag, ball or crystal is out of the world while carried, and travels with its ship.

**When something passes.** Nothing is remembered between steps. After everything has moved and fired in a step, and before the edge wraps it, each object's path in the step is taken back from where it is by its velocity. It passes when that path comes to a mouth's circle from outside, at the first mouth the path reaches, whatever the order of the level's list. An object that began the step inside a mouth's circle does not pass that mouth.

**Where it comes out.** At the pair's rim, where its straight line would have left the first mouth's circle on the far side, scaled to the pair's size. From there it goes on as far as it had left to go in the step, if no wall is in the way and the place fits it; otherwise it stays at the rim, and meets the wall in the next step. Its velocity is kept: its speed and its direction. So it flies through the two circles as through one hole, comes out moving away from the pair's centre, and is not taken back in the next step. A stone 20 e off the centre line of a mouth of radius 50 comes out 10 e off the centre line of a pair of radius 25. If the rim itself is in a wall or a body, which the level's check leaves only to a body that circles a moving one, the object does not pass and flies on.

**It did not fly the way.** A ship that went through has passed no body on the way, flown no aerobatics and no mission's lap or sling on it, and the step's start is where it came out, as after a jump: what follows its path forgets the step's way and begins anew where it came out. So a pair on either side of a sling body gives no sling for flying straight in at one and out at the other; only what the ship flies round the body after it came out counts. A loose object's step needs no such telling: where it began the step is read only before the wormholes, while the loose objects collide.

**A tether does not reach through.** A ship that goes through snaps its tether, and the tether of a ship that tows it, each with its `TetherReleased` as broken. A loose object that goes through snaps the tether that holds it. A tether across a mouth would otherwise pull its ends across the field at once.

**What the rest of the game sees.** `SimEvent.WentThrough` tells of a ship or a loose object that went through: which, its radius, the mouth it went in at and the one it came out at, and where it was and is. The radius is in the event because the index of a loose object may have changed by the end of the frame, which runs two steps. A shot passes without an event. Nothing is added to the state sum, since nothing is remembered: the lab's sum is still `0x1e14f245d0ef8b0a`. The computer's pilots know nothing of wormholes yet: their predictions of a flight take no mouth into account. W9b does not teach them (the addendum of 2026-12-18, and question 3). The editor's physics aids (the probe and the passes) leave the wormholes out.

**The picture.** A mouth is three white rings: the outer at its edge, strength 0.7, and two inside at two thirds and one third of its radius, at 0.4 and 0.2. The outer ring is never less than 6 pixels in radius at the reference height, so that the three do not run together. White, so that it is no player's colour and no warning's. Something that goes through flashes at both mouths, as a jump does (`0080`): a flash as large as two and a half of its radius, under the setting for flashes.

**The editor.** A tool places a mouth (key `.`; every letter and digit is taken). A mouth placed is paired with the first of the level's mouths that has no pair, which is paired with it back. With none such, it waits with an empty pair for the next mouth, and the check names it. A mouth renamed is renamed in its pair, as every name of an object is (`References`). The panel shows the mouth's name, place, radius and pair, and offers the level's mouths for the pair.

## Tests

- `WormholeFormatTest` (`format`), tagged FX_R07.03.15: the sample of version 10 holds two mouths and is written and read back the same; a level of version 9 has none, and a version 9 file that names the field is refused; a mouth without a positive radius, or with another object's name, is refused by name, and a mouth not yet paired is read.
- `FormatsTest` and the other format tests read the sample of version 10.
- `WormholeTest` (`sim`), tagged FX_R07.03.15:
  - A stone that reaches a mouth comes out at its pair with its velocity, at the place the rule above says, and goes on; once, and not back. One that goes in at a slant comes out on its line, at the pair's size.
  - A stone that starts in a mouth leaves it without passing.
  - The same passage comes out the same each time, to the state sum.
  - A ship that flies into a mouth comes out at its pair at the speed it had.
  - A shot passes too, with no event.
  - A tether does not reach through: it snaps, with its event, in the step the ship goes through.
  - A mouth without room for a ship round it is an error, by a wall and by a body; a mouth that leads nowhere, to itself, or to a mouth that does not lead back is an error that names it.
- `WormholeTest`, untagged: a stone held by a tether snaps it as it goes through; a stone at 1500 e/s comes out at a pair beside a wall, at its rim; a shot fired at a mouth's rim does not pass as it is fired; a mouth over any of the field's four edges is an error, where it is a wall and where it wraps, and a mouth a ship's room from the edge is allowed by a wall but not by a wrapping seam; a straight flight through a pair round a sling body gives no sling and no aerobatics, nor a mission's sling or lap; a mission's gate on the straight line between two mouths is not passed by going through them.
- `WormholeRulesTest` (`sim`, internal), untagged: what a level the check takes seldom or never meets. A destroyed or landed ship and a mother ship's part do not pass; a rim with no room leaves the object where it was, and a way on that is not clear, or ends where the object would overlap a wall, leaves it at the rim; a shot fired in the step does not pass, and passes once it has flown a step; the first mouth reached takes it, in either order of the list; the world is told of each ship that went through, and of no loose object; the event carries the radius.
- `WormholeEditorTest` (`editor-core`), tagged FX_R07.03.15: the second mouth placed is paired with the first, a third waits for a fourth; a lone mouth is saved and the check names it; the fields change in the panel; a level saved reads back the same; a mouth renamed is renamed in its pair. `TransformTest`, `ExtremeNumbersTest` and `SchemaTest` take the new kind.
- `GameViewTest` (`client-core`), tagged FX_R07.03.15: the two mouths are drawn as three rings each round its own centre, fainter inward and as large as each mouth, and a ship that flies through flashes at the rim of each, as large as a jump's flash. Mouths of one e keep their rings at 6, 4 and 2 pixels. `TextWalkTest` reaches the tool's and the fields' texts.
- The lab's world scene measures a stone through a mouth: its speed out, where it comes out, and that it passes once.
- Reference image `game-wormhole.png` (new, tagged FX_R07.03.15): a probe level with a mouth above player 1 and its pair to the right, a few frames after player 1 came out at the pair. The editor's tool changes seven editor images, each by its button `Maskhål` and `. maskhål` in the help line: `editor.png`, `editor-atmosphere.png`, `editor-campaign.png`, `editor-campaign-long.png`, `editor-mission.png`, `editor-mother.png` and `editor-team.png`. All eight go in one `golden` commit after the image review.

## Not checked

- How a wormhole plays: whether a pilot sees where it leads, and whether coming out at the far side reads as flying through. That is the W9b human check.
- A level with wormholes in the team modes or in Waves, and a mission beyond its sling, lap and gate goals; and a recording of a match with them played back.
- Loose objects, turrets and ships at a pair's rim: the place out is judged against walls and bodies only, and the level's check keeps no object, start point, gate or mother ship's path clear of a mouth. Contact separates what overlaps.
- A mission gate crossed in the same step just before a mouth does not count, and a mine laid in the step at a mouth may pass from behind the gun (flight-lab review, round 2, R2-N1 and R2-N4).
- A loose object larger than the largest ship never passes at a mouth that lies as near a wall as the check allows: there is no room for it at the pair's rim (R2-N5).
- Two pairs in a row make a loop, and a pair stacked in gravity speeds a stone up without end but for the speed's soft cap. That follows from keeping the velocity.

## Questions for the customer, at W9b's human check

1. Should something come out at the far side of the pair, as built, or at the near side, as if the pair were the same mouth seen from the other end?
2. Should a tether snap at a mouth, as built, or go through with its ends?
3. Should the computer's pilots use wormholes? Today they fly as if there were none.
4. Should a level show which mouth leads to which? Today nothing does, and mouths are not on the map. The answer is wanted before the W9b gate: a mark chosen per mouth would be a field of `WormholeDef` in level format 10, which freezes there.
5. No shipped level has a wormhole, so a player meets one only on a level built in the editor (see "How to try it"). Should a shipped duel level have a pair? (Added at the W9b gate, 2026-12-18, from the gate's requirements audit, B2, and levels review, B2.)

## How to try it

Added at the W9b gate, 2026-12-18, from the route of the playtest protocol. No shipped level has a wormhole (question 5), so a pair is placed in a copy of a duel level:

1. `Editor` in the main menu.
2. In the list at the top right, choose `levels/grottan.json`, and click `Öppna`.
3. Take the tool `Maskhål` (its button, or the key `.`). Click once in open space low on the west side of the pillar, at about x 2400, y 800. Click once in open space east of the pillar, above its top, at about x 4600, y 2200. The second mouth pairs itself with the first: the panel's `Par` names the other. Each has `Radie` 40. `x` and `y` can be typed in the panel instead.
4. Look at `Fel och varningar`. A mouth with too little room round it, clear of walls, bodies and the field's edge by its radius and the largest ship's, or a mouth without a pair, is named there. Move it until nothing is named.
5. Type a name, `prov` say, in the field beside `Spara som egen`, and click `Spara som egen`. The status line should end `Spelet erbjuder den nu.`
6. F5 (`Provspela`) flies it alone. For a duel: Esc to the main menu, Spela, Läge: Duell, Bana: Right until `Grottan (egen)`.

A copy of a shipped level keeps the shipped level's name. The name typed is only the file's (`banor/prov.json` among the player's own files), and the duel's list shows the copy as `Grottan (egen)`.

Each mouth is three white rings. Fly into one: the ship flashes at both mouths and comes out of the other on its far side, moving the same way at the same speed. A shot passes too. The bots ignore the mouths (question 3), so the duel is best played against a second person.

## Requirements

FX_R07.03.15 is shown by `WormholeFormatTest`, `WormholeTest`, `WormholeEditorTest`, `GameViewTest` and the image `game-wormhole.png`. It is `pågår` until the image review has approved the image and the human check has been signed.

## Reviews of part D

Round 1 reviewed `41be91c1`. The reports are `docs/waves/W9b/flyglabb-d.md`, `arkitektur-d.md`, `krav-d.md` and `bild-d.md`. No review found a Hinder.

- **The flight lab (`flyglabb-domare`):**
  - **B1:** a pair on either side of a sling body gave the whole sling for a straight flight. Answered by "It did not fly the way" above.
  - **B2:** a fast object did not pass where the pair lies as near a wall as the check allows. Answered by coming out at the rim and going on only where the way is clear.
  - **B3:** a mouth over a wrapping field's seam. Answered by the check that a mouth lies inside the field.
  - **B4:** a shot fired in the step passed from behind its gun. Answered: it does not pass in that step.
  - **B5:** rules no test held. Answered by the tests above, each planted against.
  - **N1, N2:** taken into "Not checked". **N3:** the first mouth reached now takes it.
- **The architecture review (`arkitekturvakt`):**
  - **B1:** the flash looked up a loose object by an index that may have moved. Answered by the radius in the event.
  - **B2:** `Simulations.check` did not say it judges wormholes. Answered.
  - **N1:** the format's documentation of the pair. Answered. **N2:** a mouth without a pair is skipped in the simulation too. **N3:** the files of version 10 a later part rewrites. Answered above. **N4:** the images wait for the `golden` commit.
- **The requirements audit (`kravrevisor`):**
  - **B1:** the seven editor images were not named. Answered above.
  - **B2:** two tags named requirements their tests do not show (FX_R07.09 on the pair's names, FX_R11.04 on a rename). Removed.
  - **N1:** rules no test held. Answered for what the wormholes do, as the flight lab's B5; what the world does after a ship went through is round 2's. **N2:** the tag FX_R04.24 on the tether's snap, a builder's choice. Removed. **N3:** the flashes' places and the rings' size. Answered in `GameViewTest`. **N5:** a slanted entry. Answered. **N6:** the lab's measurements are held by `labb` alone, as four of the seventeen scenes' are; `LabTest` asserts the other thirteen. Left open.
- **The image review (`bildgranskare`)** approved `game-wormhole.png` and the seven editor images, with notes:
  - **A4:** a small mouth's rings ran together. Answered by the least size above.
  - **A2, A3, A5–A8:** the pair and a ship just out stack at far zoom; the exit's flash lies under the ship; nothing shows which mouth leads where; no mouth on the map; the `.` key is easy to miss; no image of a mouth in the editor. Left to the human check, and question 4.

Round 2 reviewed `dae81d04`, appended to the same reports. No review found a Hinder.

- **The flight lab:** round 1's five Brister are answered, re-measured. Two new ones:
  - **R2-B1:** in a wrapping field, a fast object that came over the seam landed inside a mouth at the check's least margin, and never passed. Answered by the step more of margin above.
  - **R2-B2:** four rules no test held: forgetting the aerobatics, forgetting the mission's sling and lap, the step's start at the exit, and that the place after the rim must fit. Answered by the tests above, each planted against. The first-mouth test now takes both orders, and the edge test all four edges.
  - **R2-N1:** a mission gate crossed in the same step just before a mouth does not count. **R2-N2:** a sling or lap flown before going in is lost, as the rule says; for the customer's list with question 1. **R2-N4:** a mine laid in the step may pass from behind the gun, read from the code only. **R2-N5:** a loose object larger than the largest ship never passes at a mouth at the least wall distance. Taken into "Not checked".
  - **R2-N3:** as the architecture review's R2-B1.
- **The architecture review:** round 1 is answered. **R2-B1:** telling the loose objects' collisions that an object went through changed nothing, since nothing reads its start after the wormholes. Removed, with the sentence that claimed it.
- **The requirements audit:** no Hinder and no Brist; round 1's B1 and B2 are closed, and `pågår` stays right until the images' `golden` commit and the human check. **N7:** only the sling passage of "It did not fly the way" was held by a test. Answered, as the flight lab's R2-B2. **N8:** the rings' least size and the flash's size rested on the image. Answered in `GameViewTest`, planted against. **N9:** two lines of this section overstated. Corrected.

## Addendum, 2026-12-18: the bots and wormholes were not taken up by part H (the W9b gate)

"What the rest of the game sees" above says the computer's pilots know nothing of wormholes "yet". That was left to part H, the bots (`0111`). Part H (`0119`) did not take it up. Today a bot predicts every flight, its own, its target's and its shots', as if there were no mouth: the sling's path and the curved aim follow no mouth either. A bot that flies into a mouth by chance goes through, as any ship does. Nothing in W9b changes that. It is open, and question 3 puts it to the customer. `0119` lists it with the other things left to part H.

## Addendum, 2026-12-19: the customer's answers

The customer answered question 4 of "Questions for the customer" in the chat, each to keep what is built. `0121` records each question and answer word for word, and what they do and do not decide. Nothing in this note's decision changes.
