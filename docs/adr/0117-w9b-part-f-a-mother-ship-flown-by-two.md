# 0117 W9b part F: a mother ship flown by two

**Status:** in force. 2026-12-18, wave W9b, part F (`0111`). Written in English at the customer's request. Changes `sim.api` (`Crew`, `MatchSetup.crews` and `withCrews`, `MotherShipState.helm`, `gunner`, `aim` and `aboard`; `SimEvent.Destroyed` also tells of a crew lost with their ship, and a crewed mother ship's turrets book on its gunner, the `by` of `Damaged`, `Destroyed` and `ObjectDestroyed`) and `session.api` (`MatchStats` counts those turrets' shots as the gunner's). No file format changes. The customer answered question 1 on 2026-12-19 (`0121`; addendum last).

## Context

FX_R03.13 (Kan, FS-2007): "Ett moderskepp ska kunna flygas av två spelare, en som styr och en som sköter vapnen." Until now a mother ship was the computer's: it guarded, patrolled or followed a path, and its turrets aimed themselves at the nearest enemy (`0084`). The requirement does not say:
- in which modes players crew one;
- how the crew are chosen;
- how the helm steers;
- how the gunner aims many turrets;
- what happens to the crew when the ship is lost.

Each choice below is the builder's (`0111`), for the customer to change.

## Decision

**A match names its crews.** `MatchSetup` gains a list of `Crew`. Each crew is:
- a mother ship, by its index in the level;
- the slot at its helm;
- the slot at its guns.

Either post may be empty (`Crew.NONE`), but not both. `withCrews` gives the setup with crews; the constructor of eleven fields is kept and gives none.

`Simulations.check` names each crew it cannot seat:
- a mother ship the level does not have;
- a mother ship with two crews;
- a crew with no one aboard;
- one player at both posts;
- a slot that is no player's;
- a player aboard two ships;
- a player not on the mother ship's team.

**The crew leave their own ships.** As the match starts, each crew slot's ship is out of play:
- destroyed, with no wait to come back;
- with its lives kept.

It does not come back while its player is aboard. `MotherShipState` tells who is at each post, and `aboard(slot)` whether a slot is aboard.

**The helm flies by its own controls.**
- Turning: the turn of the helm's input turns the ship at most at its class's rate. A pointing player's direction is turned toward instead, as fast.
- Speed: the thrust sets the speed along the nose, as a share of the class's top speed: a throttle, not a push. Held, the engine flies the ship at its top speed; let go, the ship slows to a stop at its class's acceleration.
- What does not change: the mother ship's engine part must stand for the helm to steer (`0084`). Lost, the ship drifts to a stop as before. Walls, bodies and the field's edge hold it as before.

**The gunner aims all the turrets at once.**
- There is one aim, a direction in the world.
- A pointing gunner sets it with their direction.
- A turning gunner turns it with the turn, at the rate of the fastest turret.
- Each turret turns its barrel toward the aim within its view, and fires while the gunner holds fire, when its barrel is within the turret's aim tolerance.
- What a crewed ship's turrets do is the gunner's: their shots count as the gunner's in the match's statistics, what they hit and destroy is booked on the gunner, and in Strid a ship they destroy scores a point for the gunner's team. A turret of the computer's books on no one, as before. A turret's shot still in the air when its ship breaks up is no one's.
- A ship with no gunner aims its turrets itself, as before. One with no one at the helm keeps its behaviour (guard, patrol or path).

**The crew go down with the ship.** When the ship breaks up:
- each crew member's own ship counts as destroyed by the one who destroyed the core: it loses a life where lives count (a team mode's are endless), and in Strid scores as a ship destroyed (below);
- each is put back at the ship's centre, and comes back in a ship of their own after the usual wait, if lives are left.

Each crew member's loss is told as `SimEvent.Destroyed`, a widening of an event frozen at the W4 gate: the player's own ship, out of play, is told of as destroyed where the mother ship was, by the one who destroyed its core, by its wave. In Strid it therefore scores as a ship destroyed: a point to the other team for each crew member, as for their own ships. A mother ship of the computer's scores nothing, as before (question 4).

**The game crews by itself.** A recording does not name the crews: playing it back works them out again from what its header holds (the level, the mode and the seats), with the same rule. If the crews are ever chosen in the setup (question 1), they must be written into the recording.

**Who crews.** In a team mode on a level with mother ships, the first two people of each mother ship's team, in slot order, crew it: the first at the helm, the second at the guns. Bots never crew. A team with one person on it puts that person at the helm. A mother ship of a team with no people is the computer's, as before. There is no row in the setup for it (question 1).

Because team places alternate between the teams, two people share one team's mother ship when they sit in seats 1 and 3.

**What the crew see.**
- The camera follows the mother ship, wide enough to see its turrets' reach.
- The display says "Rorsman på X, fart N" or "Skytt på X", with the mother ship's own lines below.
- The ship's outline is drawn in the helm's colour.
- The gunner's aim is a line from the ship's centre past its edge.

**A level to try it on.** `levels/moderskeppen.json`, "Moderskeppen", is a battle level with two mother ships of the class `enemy-carrier`, one for each team, on either side of a body in the middle. It is shipped as the last level of Strid.

**The state sum.** Crews add their posts and the aim to the state sum only in a match that has one. The lab's sum is unchanged.

## Tests

- `CrewedMotherShipTest` (`sim`), tagged FX_R03.13:
  - one at the helm flies the ship by engine and rudder while the other aims and fires its turrets, the aim turning at the fastest turret's rate;
  - the helm points at the class's turn rate and stops on the point, speeds up and slows by the class's acceleration, and steers nothing with the engine part shot off;
  - a gunner's turret keeps no more shots in the air than its weapon allows;
  - in Strid, a ship the gunner's turrets destroy scores for the gunner's team;
  - without a gunner its turrets aim themselves, and without a helm it keeps its behaviour;
  - when the ship is destroyed, its crew each lose a life, are put where it was and come back in ships of their own after the respawn delay;
  - a crewed match runs to the same state twice, and the posts and the aim are each in the state sum by themselves;
  - in Strid, breaking up a crewed mother ship scores a point to the other team for each of its crew, and one of the computer's none;
  - the check names each crew it cannot seat, a player at both posts once.
- `CrewedMotherShipTest`, untagged: a match with a mother ship and no crews gives the state sum the parent of part F gave (`0x3f354362c124d271`).
- `CrewedMotherShipGameTest` (`client-core`), tagged FX_R03.13:
  - in Strid on Moderskeppen with people in seats 1 and 3 and a bot in seat 2, the two people crew Västra;
  - the keys of player 1 move and turn it, and the stick and fire of player 3's gamepad aim a turret and make it fire;
  - the display names both posts;
  - the recording plays back to the same end;
  - bots never crew, and one person takes the helm alone;
  - the gunner's statistics count the shots of the ship's turrets as theirs.
- `GameRenderTest.aMotherShipFlownByTwoShowsItsHelmsColourAndItsGunnersAim` (`client-gdx`), tagged FX_R03.13: the reference image `game-crew.png`, the outline in the helm's colour and the gunner's aim line.
- Planted against: a gunner's fire held and ignored fails the game test; each rule of the simulation the flight lab planted against in round 1 fails a test of `CrewedMotherShipTest`.

## Not checked

- How flying a mother ship by two feels, and whether the throttle and the one aim are right. That is the W9b human check.
- The other team's turrets and missiles are not taught that the mother ship is crewed. Part H did not take this up. Since the W9b gate the bots go after it (addendum).
- Crews in Waves, missions and the race modes: the game crews only in team modes.
- A crew member cannot leave the ship during the match.

## How to try it

1. Start Strid.
2. Choose two teams and the level Moderskeppen.
3. Set Spelare 2 to a bot and Spelare 3 to människa.
4. Start the match.

Spelare 1 (arrows, "." to fire) is at Västra's helm. Spelare 3 is at its guns, by default on gamepad 1, whose stick points the aim and whose A button fires. Without a gamepad, in the settings set player 3's "Enhet" to "tangentbord" and give them keys of their own for turn left, turn right and fire: they then turn the aim with the turn keys.

Seats 1 and 3 share a ship only when seat 2 is played, by a person or a bot. With two people in seats 1 and 2, as the setup starts, each is alone at the helm of their own team's mother ship, and neither has a ship of their own (question 8).

## Questions for the customer, at W9b's human check

1. Should the crew be chosen in the setup, rather than the first two people of a team taking the posts by themselves? The answer is wanted before the W9b gate, when the formats freeze: it would change the recording and `Crew`.
2. Should the helm's thrust be a throttle, as now, or a push, as a fighter's?
3. Should the gunner aim all turrets as one, as now, or each turret by turns?
4. What should losing a crewed mother ship score? Now each crew member's own ship counts as destroyed: in Strid the other team scores a point for each of them; the computer's mother ship scores nothing. Should it score one point for the ship instead, or more?
5. Should the other team's bots and missiles go after a crewed mother ship first?
6. Should a crew member be able to leave the ship in a fighter of their own?
7. Team places alternate between the teams, so two people share a team's ship from seats 1 and 3. Is that clear enough, or should the setup group the seats by team?
8. On a level with mother ships, should one person alone on a team go aboard at all, or fly a ship of their own and leave the mother ship to the computer?
9. A crewed ship's turrets fire in the computer's red, and the radar shows it as any mother ship. Should the crew's shots and ship be marked in their colours?

## Requirements

FX_R03.13 stays `pågår` until the W9b human check: whether a mother ship flown by two plays right is a person's judgement.

## Reviews of part F

Round 1, at `071c18a1`. Reports: `docs/waves/W9b/flyglabb-f.md`, `arkitektur-f.md`, `krav-f.md`, `bild-f.md`. No reviewer found a **Hinder**.

- **The image review (`bildgranskare`):** `game-crew.png` approved. Its notes 1 and 3 (the crew's shots and ship on the radar in the computer's red) are question 9.
- **The flight lab (`flyglabb-domare`):** 103 of 103 rows met, the sum unchanged; a match with an uncrewed mother ship gives the parent's sum. **B1:** a crewed ship lost gave the other team a point per crew member, which the question about scoring did not say. Answered: it is the rule, said in the decision and question 4, and held by a test. **B2:** a gunner's kills scored nothing, booked on no one. Answered: a crewed ship's turrets book on its gunner, held by a test, planted against. **B3:** nine rules no test held. Answered: tests for the helm's pointing and rate, its throttle and brake, its engine, the respawn delay, the aim's rate, `maxLive`, the posts in the sum, a match without crews summing as before (a reference sum), and a player aboard two ships; each plant now fails a test. **N2:** a player at both posts was named twice; now once. **N3:** `Turrets.bears` removed. **N1, N4, N5:** noted.
- **The architecture review (`arkitekturvakt`):** **B1:** the crew checks are now in `Simulations.check`'s Javadoc and the `Simulations` row. **B2:** `SimEvent.Destroyed`'s widening is now in its Javadoc, the `SimEvent` row and this note. **B3:** `Turrets.bears` removed. **N1:** that a recording does not name the crews is now said here and in `DuelRecording`. **N2, N3, N5, N6:** noted. **N4:** answered with the flight lab's B3.
- **The requirements audit (`kravrevisor`):** `pågår` right. **B1:** Moderskeppen's description said its planet shelters from the turrets' fire, which nothing holds. Answered: it now says the planet stands between the ships, which the claim checks, as a shelter, the role its file gives its gravity, and "människor" for who goes aboard (N4). **B2:** the loss of a life in a team mode. Answered in the decision and question 4. **B3:** the keyboard route of "How to try it". Answered: player 3 is given keys in the settings; seat 2 must be played; question 8 for two people in seats 1 and 2. **N2:** answered with the flight lab's B3, and the aim's direction of turning is now held. **N1, N3, N5:** noted.

Round 2, at `f02b093e`. No reviewer found a **Hinder**; every round-1 finding is closed but those noted.

- **The flight lab:** 103 of 103 rows met, the sum unchanged; the pinned sum also holds at the parent. **R2-B1:** a gunner's results showed hits but no shots. Answered: `MatchStats` counts a crewed ship's turrets' shots as its gunner's, held by a test, planted against. **R2-N1:** the aim alone in the sum is now held by a test with both turrets shot off, planted against. **R2-N2:** a crewed ship's blasts spare its own team's mother ships, as a player's do; an uncrewed one's do not. Noted. **R2-N3:** now said in the decision.
- **The architecture review:** **R2-B1:** the `by` of `Damaged`, `Destroyed` and `ObjectDestroyed`, and `TurretFired`, now say a crewed turret's shots are its gunner's, and so does the `SimEvent` row. **R2-B2:** the flight lab's R2-B1, answered there; the `MatchStats` row says so. **R2-N1:** the status line now names the widening. **R2-N2, R2-N3:** noted.
- **The requirements audit:** `pågår` right. **R2-B1:** the keyboard route now sets player 3's device to the keyboard first. **R2-N2:** answered with the flight lab's R2-N1. **R2-N3:** the image test is now listed. **R2-N1:** "som ett skydd" rests on the level's gravity role, which `ShippedLevelsTest` holds the description to name. Noted.
- `SharedFramingTest` (slow) is given the mother ships' classes and inputs for their fighters' slots, which the new level needs.

## Addendum: the W9b gate (2026-12-18)

Three findings of the W9b gate's reviews, and one of its telemetry review, are mended here. Each choice is the builder's (`0111`), for the customer to change. Reports: the gate's `banor-grind.md` (B1), `flyglabb-grind.md` (B1, N3), `arkitektur-grind.md` (B2) and `telemetri-grind.md` (B1, B2). The gate's second round found faults in two of these mends; "Second round" below says what changed, and the text above it is as it now stands.

**A mother ship at the helm can no longer be held in a corner (levels review, B1).** Before, when the move with the turn did not fit, a mother ship turned where it stood if that fitted, and otherwise stopped. With its bow nestled in a corner of the field, every turn pushed the bow into one of the walls and every move went into the corner, so a crewed carrier stuck for good. The review measured it on Moderskeppen: driven into the south-west corner, Västra stopped at (142.8, 144.1) and moved 0.1 e in 180 s of every control.

Now, in `MotherShips.move`:
- **A helm keeps its room to turn.** A mother ship at the helm that has room to turn round where it stands does not move to where it would not. It has that room where the circle its standing parts sweep as it turns, about its centre, lies as clear as each part must: in the field, clear of the walls, of the bodies (where they will be after the step, or the path of one circling a still centre) and of every other anchored object. So it can always turn where it stands, point away and fly off.
- **It slides along what it meets (second and third rounds).** Where its step would not fit, or would take it out of its room to turn, it takes, of the steps that fit, the one that keeps most of the step's velocity along its way. The steps tried are the velocity along x alone and along y alone, which slides it exactly along the field's edge or a wall along an axis, and the velocity turned from its way by 3° at a time, either way, up to 87°, and shortened by the cosine of the angle, which slides it along a slanted face or round a body. Of two that keep as much, the one tried first. Each keeps the room. In the second round the step along x or y alone was taken whenever it fitted, which held the carrier against a slanted face or one side of a body (third round). So a helm steered at a heading that leans toward a wall follows the wall at the part of its speed that runs along it, and does not stop.
- **It gets away when it is held all the same.** That can happen when it starts without the room, or when something that moves holds it. When neither the move with the turn nor the turn where it stands fits:
  - unless it is backing, it goes on along its nose without the turn;
  - asked to turn, it makes room by moving at up to its top speed, back along its tail, or, when that has no room or it is already moving ahead, on along its nose; each with the turn if that fits, and without it if not.
- **A mother ship no one steers moves as before.** A match without crews keeps its sum: `0x3f354362c124d271` holds, and so does the lab's.

What it costs: the shipped carrier's centre now keeps about 178 e from the field's edge, its farthest part's reach, while it is steered. It keeps 398 e from the centre of Moderskeppen's planet, and as far from the other carrier's parts. Its bow still reaches the edge head on. Its guns reach about 575 e, so it can still fight across that gap.

Measured on Moderskeppen with the shipped carrier, by a probe outside the repository, in the first round: Västra was driven 240 s at full throttle toward each of (0, 0), (6000, 4000), (0, 400) and (300, 0), then given each control for 90 s. Pointing at the middle with full throttle, it got 1 786–1 886 e away and turned 165–175°. A full turn either way with full throttle took it 394–598 e away and turned it 180°. A full turn without throttle turned it 180° where it stood. The second round's figures, with the slide, are below.

**The other team's bots go after a crewed mother ship (flight-lab judge, B1; telemetry review, B2).** Before, a bot took as its target only a ship of another team in play. With a team's people aboard its mother ship, their own ships are out of play, so the other team's bots found nothing to hunt and waited at their start. On Moderskeppen, Strid with an idle crew ended 0–0.

Now, in `DuelBot`, in a team mode, a hunting bot also looks at the mother ships of other teams that have someone aboard. Hunting bots are the game's bots in the team modes and the fighters a mother ship launches. It takes such a ship's part as its target when the part is nearer than the ship it would otherwise attack, or when there is no such ship:
- the target is the nearest standing turret of such a mother ship; of one with no turret left, its nearest standing shield generator, for while one stands the core takes no damage (second round); of one with neither, its core;
- it attacks the part from outside the mother ship's reach, and its crash check sees that mother ship's standing parts (second round, below);
- a team mode's priority target, a ship carrying what is the team's to keep, still comes first;
- a mode's own task (flag, ball, zone, crystals) still comes first; the part is attacked when that task has nothing to do;
- it aims at the part as at a ship that moves straight and that gravity does not pull, and fires when its nose lies on the aim;
- it drops no bomb and fires no seeker at a part.

A mother ship no one crews is left alone, as before. So nothing moves in a match without crews: the soak's other rows, the balance series, the ladder and the reference sums.

The computer's turrets and missiles are not taught this. A crewed ship's crew have no ship in play, so the enemy turrets still have no target in it.

**What the rule sets do to a mother ship (architecture review, B2; flight-lab judge, N3).** Before, this was decided nowhere. Decided now: a mother ship is the level's, and keeps its turrets' weapons and its damage rules under every rule set. `onlyWeapon`, `oneHit` and the shield in directions are rules for ships:
- under "Bara laser", a crewed mother ship's turrets fire their own weapons, and its gunner with them;
- one hit does not destroy a part, which loses the shot's damage as before;
- its shield is one shield, whatever the rules give the ships;
- a turret's shot that hits a ship under one hit destroys it, as any shot does.

This is how the code already was. It is now held by a test (question 10).

**Moderskeppen is in the soak and the balance series (telemetry review, B1).** `TeamMatches.LEVELS` now has Moderskeppen, and a test holds the list to the shipped levels of the team modes. `TeamMatches.play` and `playGame` give a level with mother ships the computer's classes and weapons, and fly the slots of the fighters its mother ships launch with the computer's pilots, as the game does. A level without mother ships plays as before. The bots play it without crews, as in the game when no person sits in it.

### Tests

- `CrewedMotherShipTest.theHelmGetsTheShipOutOfACornerOfTheFieldItWasDrivenInto` (`sim`), tagged FX_R03.13. The test's carrier is driven nose first into the south-west and the north-east corners, where it stands (within 0.001 e in 5 s since the second round: a nose heading that is a float leaves a millionth of an e/s along the edge, which it now slides at), then pointed at the middle with full throttle: within a minute it has turned round and got over 300 e away. A full turn either way with full throttle turns it round and takes it over 200 e away; a full turn without throttle turns it round. A carrier that starts 90 e from the west edge, less than its reach of 100 e, is driven down against the south edge; turning right, which swings its bow into the west edge, it turns round all the same.
  - Planted: the old rule, with no room kept and no getting away, fails at "out of the south-west corner: 0.0 e". Getting away alone switched off fails at "from the edge, … turned it 46.9 degrees".
- `CrewedMotherShipTest.theGamesCarrierDrivenIntoACornerAtAnAngleKeepsItsRoomAndGetsOut` (`sim`, second round), tagged FX_R03.13. Moderskeppen's field and planet, with the game's carrier crewed on Västra's line from its start into the north-east corner, 24.4° off the long edge. Driven there for 90 s, it slides along the edge into the corner. Its centre stays at least its reach from every edge, the whole time. Then for 60 s it is pointed at the middle with full throttle, or given a full turn either way with throttle, or a full turn without throttle. Each turns it over 150°. Each with throttle takes it over 300 e away, still keeping its room.
- `CrewedMotherShipTest.atTheHelmTheGamesCarrierSlidesAlongASlantedFaceAndRoundABodyEitherWay` (`sim`, third round), tagged FX_R03.13. The game's carrier is driven at a face along x = y, and at Moderskeppen's planet from the west. It is then steered for 30 s along either way, leaning 30° or 60° toward it. Each time it goes at least half as far as its top speed along the face would take it, and keeps its reach from the face or the planet. Planted, the second round's order (a turned step only when neither step along an axis fits) fails at "along the slanted face, north-east, leaning 30.0: 188.6 e".
- `CrewedMotherShipTest.twoCarriersAtTheHelmHeldSideOnByEachOtherGetApartByEitherHelmAlone` (`sim`, third round, R3-B2), tagged FX_R03.13. Moderskeppen's field and planet, with the game's carrier as Västra and as Östra, both crewed. They are placed side on at the levels review's resting poses, 0.015 e apart at their nearest parts. Each helm alone, the other idle, is steered for 30 s:
  - a full turn right with throttle takes its carrier over 300 e away, turns it over 150°, and leaves the two over 300 e apart;
  - a full turn right without throttle turns it over 150°.
  - Every step, no standing part of either lies in one of the other's or outside the field, and neither carrier's speed grows by more than its class's acceleration allows in a step (8/120 e/s for the game's carrier) or passes its top speed. That bound was added in the gate's fourth round (flight lab R4-N3); planted, drawing apart without it fails at "Västra's speed grew by 24.999999999999996 e/s at tick 0". The edge test below checks the same bound.
  - Against the code before this round it fails at "Västra turning right with throttle went 0.025 e". Planted, each reverted: the rule switched off fails the same way; the rule tried after getting away fails the same way.
- `CrewedMotherShipTest.aCarrierPressedAgainstTheEdgeByTheOtherStaysInTheFieldWhateverItsHelmDoes` (`sim`, third round; named `…DrawsApartNoFartherThanTheEdge` until the fourth round, requirements R4-N2), tagged FX_R03.13. Västra is pinned against the north edge by Östra, as above. Turning right with throttle, turning left without throttle, or pointing west with throttle, for 30 s each, it stays in the field and out of Östra's parts. It passed before the rule too, so it guards only the rule's check whether the step fits. Planted, drawing apart without that check fails at "Västra left the field at tick 6".
- `CrewedMotherShipTest.aCarrierWedgedAgainstThePlanetGetsAwayByItsHelmAlone` (`sim`, fourth round, R4-B1), tagged FX_R03.13. Östra is placed where the levels review found it wedged: heading 197.3°, its hangar and fore starboard turret each 0.01 e from Moderskeppen's planet, its centre 300.23 e from the planet's centre. Västra stands idle at its start. Each of the review's seven controls of Östra's helm, for 30 s, takes it over 50 e and turns it over 60°. The two-carrier check (`apart`) now also checks, every step, that no standing part of either carrier lies in the planet. Against the code before this round it fails at "PlayerInput[turn=0.0, thrust=1.0, buttons=0, aimAngle=1.8804153] moved it 0.056111111111413335 e and turned it 0.0 deg" (pointing at the middle).
- `CrewedMotherShipTest.aCarrierPressedAgainstThePlanetByTheOtherGetsAwayByItsHelmAloneOnceTheOtherIsIdle` (`sim`, fourth round, R4-B1), tagged FX_R03.13. Östra starts 420 e east of the planet, heading south, its starboard side toward it. Västra starts 260 e farther east and points at Östra's centre at full throttle, while Östra's helm steers 45° in from along the planet. After 40 s Östra stands 357.7 e from the planet's centre, against it, with Västra against its other side. Then Västra's helm goes idle, and each of four turns of Östra's helm (right or left, with throttle or without) takes it over 40 e and turns it over 45° in 30 s. No part lies in the planet or in the other carrier at any step, the press included. Against the code before this round it fails at "PlayerInput[turn=1.0, thrust=1.0, buttons=0, aimAngle=NaN] moved it 0.0 e and turned it 0.0 deg from 357.67233778774795 e from the planet's centre".
- `CrewedMotherShipTest.aCarrierWedgedInACornerOrAgainstAPathOrAnAnchoredObjectGetsAwayByItsHelmAlone` (`sim`, fourth round, R4-B1), tagged FX_R03.13. The game's carrier is wedged by two parts, each 0.01 e from what holds it, in four places:
  - across the north-east corner of a field with a soft edge, heading 135°: its foremost starboard hull section on the north edge and its aftmost on the east edge. A field whose edge is a wall has walls round it, so only a soft or wrapping edge leaves the field's bounds alone to hold it;
  - across the same corner made by two walls;
  - against the path of a moon circling a still point, at R4-B1's pose;
  - against an anchored object of the planet's size, at R4-B1's pose.

  Each of four turns of its helm, for 30 s, takes it over 40 e and turns it over 120°. Every step, no standing part lies in what holds it, and its speed grows by no more than its acceleration allows in a step and stays within its top speed. Against the code before this round it fails at "a soft field's corner, PlayerInput[turn=1.0, thrust=1.0, buttons=0, aimAngle=NaN] moved it 0.013888888888998419 e and turned it 0.0 deg".
- Planted in the fourth round, one for each kind of thing the step apart now steps away from, each reverted:
  - without the field's edge: "a soft field's corner, … moved it 0.013888888888998419 e and turned it 0.0 deg";
  - without the walls: "two walls, … moved it 0.013888888888998419 e and turned it 0.0 deg";
  - without the bodies that do not circle a still centre: the wedge test at "… aimAngle=1.8804153] moved it 0.056111111111413335 e and turned it 0.0 deg", and the press test at "… moved it 0.0 e and turned it 0.0 deg from 357.67233778774795 e from the planet's centre";
  - without the path of a body circling a still centre: "a moon's path, … moved it 0.056111111111413335 e and turned it 0.0 deg";
  - with the other mother ships' parts only, as in the third round, among the anchored objects: "an anchored object, … moved it 0.056111111111413335 e and turned it 0.0 deg".
- `CrewedMotherShipTest.atTheHelmTheShipSlidesAlongAWallOrTheEdgeItLeansToward` (`sim`, second round), tagged FX_R03.13. The test's carrier is driven against a wall's face, and against the field's west edge. It is then steered for 30 s along a heading that leans toward the face by 10°, 30° or 60° from along it: 80°, 60° or 30° from straight at it. Each time it slides along the face, at least half as far as its top speed along the face would take it. Its centre keeps its reach from the face.
- `CrewedMotherShipBotsTest` (`ai`), untagged since the second round: it shows the bots' behaviour, which FX_R03.13's text does not cover (`krav-grind.md` R2-B1). Strid on Moderskeppen, four seats, teams 0, 1, 0 and 1. Team 0's people are at Västra's helm and guns, touching nothing; team 1's two seats are the game's medium bots, the first two named. The carriers' launched fighters hold still, and Östra's turrets do not reach Västra, so only the bots can hurt it. Seeds 1 and 2 are played until Västra breaks up, or for 60 s. Three tests:
  - within 30 s the bots fire at Västra and hurt it (first harm at 8.7 s);
  - no bot dies by flying into an object, and none fires from within 190 e of Västra's centre (the carrier's reach of 178 e, and a fighter's radius);
  - Västra breaks up within 60 s, and after its first harm it never goes 10 s without losing something.
  - Planted:
    - bots that look at no mother ship fire 0 shots, and Västra loses nothing in 60 s;
    - a crash check blind to the parts: seed 1's bots fly into Västra twice;
    - a part attacked as a ship: seed 2's bot fires from 156 e;
    - the core before the shield generator: seed 1's Västra stands after 60 s, after a spell of 13.5 s losing nothing.
  - Third round, a fourth test, `aBotKeepsOutOfTheWayOfEveryCrewedMotherShipNotOnlyTheOneItAttacks`. Six seats, Västra crewed by seats 1 and 3 and Östra by 2 and 4, the first two named medium bots in seats 5 and 6. Seeds 3 and 4 are played for 120 s, and no bot touches a part of either carrier. Planted, the crash check of the second round (only the attacked carrier) fails at "seed 3: … [5: Östra.aktertorn-babord]": the team-1 bot hit its own carrier. The test was written after the change and seen to fail on the second round's code.
- `CrewedMotherShipTest.underTheRuleSetsAMotherShipKeepsItsTurretsWeaponsItsPartsHullsAndItsOneShield` (`sim`), tagged FX_R03.13. Strid on the test's crewed level under "Bara laser" with one hit:
  - player 3 fires the laser, and the turret it hits loses the laser's 40 of its 60 and stands;
  - the gunner's turret fires its own cannon, not the laser, and destroys player 3's ship by one hit;
  - with the shield in directions as well, the carrier's one shield takes the laser whole.
  - Planted: one hit made to destroy a mother ship's part fails at "the laser hurts the part it hits: expected 20.0 but was 0.0".
- `TeamBotsTest.theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel` (`ai`). Planted: Moderskeppen left out of the list fails, naming it.

### Measured: Moderskeppen in the soak and the balance series

The soak (`./gradlew :ai:soakTest`) and the balance series (`TeamBalanceTest` in `:ai:slowTest`) now play Moderskeppen. `TeamMatches.LEVELS` names it, each match carries the mother ships' classes, and the carriers' drone slots get a medium bot's input, as `SharedFramingTest` already did. `TeamBotsTest.theSoakAndTheBalanceSeriesPlayEveryShippedTeamLevel` ties the list to the team levels the game ships.

Moderskeppen, battle, fighters, medium, 20 seeds in both orders, 180 s, won at 3 points:

| Seating | Ships | Matches | Team 0's share | The first place's side | At the limit | Mean length (s) | Points a match | First point (s) | Shot down a match | Wall or body a match | Idle spells a match | Nearest approach, median (e) |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| soak | 4 | 40 | 52.5 % | 52.5 % | 40 | 75 | 4.13 | 22 | 6.73 | 0.08 | 0.05 | 28 |
| soak | 8 | 40 | 65.0 % | 55.0 % | 40 | 40 | 4.28 | 11 | 4.88 | 0.00 | 0.05 | 21 |

The soak found no problems. Every match reached the limit. The soak's W8 part counts only matches that fail, so there was no level limit to check or change. Its other 3600 lines and its 1000 duels are the same, line for line, as the gate's run.

The balance series: 400 matches, 167 won by team 0, 205 by team 1, 28 drawn. Team 0's share is 45.3 % (95 % interval 40.4–50.1 %), 400 with points, 355 at the limit. That is inside the test's band of 50 % ± 5, but only 0.3 points from its edge. The band was not widened. The 15 other rows are unchanged.

### Second round

The gate's second round found two faults in these mends, and a third in the bots' choice of part. Reports: `flyglabb-grind.md` (R2-B1, R2-B2), `banor-grind.md` (R2-B1), `telemetri-grind.md` (R2-B1, R2-N1) and `krav-grind.md` (R2-B1, R2-N1).

**Walls were sticky (flight-lab judge R2-B2; levels review R2-B1).** With the room kept, a carrier at the helm within its reach of a wall, the edge or a body did not move at any heading that leaned toward it, even by 2°. Its first step from rest entered the room's edge and was refused whole. The judge measured it 178 e from a wall's face to its east, at full throttle for 60 s: headings −30°, −60°, −80° and −88° moved it 0 e. At `02a1e42a` they had moved it 21, 67, 162 and 1 326 e. And without the room kept, the levels review found the game's carrier wedged again in Moderskeppen's north-east corner, coming in at 24.5°; the first round's test drove in at exactly 45° and caught neither.

The choice: keep the room, and slide along its edge (above). Measured with the judge's probe (`GateHelmProbeTest`, run in this worktree and then removed):

| Case | After the first round's mend | Now |
|---|---|---|
| 178 e from a wall's face to the east, full throttle 60 s at −30°, −60°, −80°, −88° | 0, 0, 0, 0 e | 839, 1 269, 1 340, 1 347 e |
| At the field's west edge, at −92°, −100°, −120°, 150°, 120° | 0 e each | 1 347, 1 329, 1 176, 691, 1 176 e |
| Driven at a box's corner, a box's face, a 50° notch, a planet, a field's corner; then pointed at the middle, 90 s | box corner and box face 0 e | 854–1 902 e, turned 180° |
| The same, a full turn either way with throttle | 380–598 e | 362–438 e, turned 180° |
| Random helm, 15 min each, seeds 1–5 | no overlap; longest still spell 2.4–6.2 s | no overlap; longest still spell 2.3–6.1 s; the same hash twice |
| Moderskeppen, driven at (6000, 4000), (6000, 0) and (0, 0); then pointed at the middle, 90 s | it stopped 178 e from the edges, short of the corner, and got out | it slides into the corner, (5822, 3822) and its mirrors, and gets 1 930 e out, turned 170° |

At 24.5°, the carrier now slides along the north edge into the corner. That is the case the levels review found wedged. Pointed at the middle, it turns round and gets 1 930 e away. Its centre keeps its reach from the edges the whole time.

Planted, each reverted:
- room not kept: the corner test fails at "driven in, it keeps its room to turn from the edge: … x=5608.5, y=3822.05"; the slide test fails at "its room kept from the wall: 46.9";
- no slide: the slide test fails at "along the wall, leaning 10.0: 0.00056 e", and the corner test at "it slid along the edge into the corner: … x=5608.4";
- no getting away: the first round's test fails at "from the edge, … turned it 40.1 degrees".

**The bots flew into the carrier (flight-lab judge R2-B1; telemetry review R2-N1).** A bot attacked a part as it attacks a ship: it closed in with thrust while farther than its share of the firing range from the part, and nearer it coasted. Nothing braked it, and its crash check did not see a mother ship's parts. With an idle crew, the other team's bots died 1–6 times a match, every time `OBJECT`, against Västra's hull at 286–435 e/s; the first crash came at 9.6 s.

Now, in `DuelBot`:
- **It attacks a part from outside the mother ship's reach.** It comes no nearer the mother ship's centre than the reach of the ship's standing parts, plus its own radius and its margin (`margin`, 55 e). It also keeps the room it needs to stop: its reaction time at the speed it closes at, then braking at its engine's acceleration. Nearer than that, it flies back out, to its share of its firing range (`closeIn`) from the centre, or to twice its margin outside the reach, the farther. Out there it closes in as on a ship while the part is beyond that share of its firing range, and otherwise holds and fires.
- **Its crash check sees the parts of the mother ship it attacks.** Its coming path, as for walls and bodies, is checked against each standing part where the mother ship will have carried it by then. Where the path comes within its radius and margin of a part, it pushes away.

**The bots fired at a core that took no damage (telemetry review R2-B1).** With the turrets gone, a bot aimed at the core. While a shield generator stands, the core takes no damage. In 9 of 40 matches in the game's seating with a still helm, the bots fired at Västra for 20–120 s to no effect, until the clock ran out. Now a bot aims at the turrets, then the shield generators, then the core.

Measured, with a probe in this worktree, later removed. Strid on Moderskeppen, an idle crew on Västra, two bots of team 1, 180 s, seeds 1–4. Three seatings: the test's Ada and Bruno, the game's Bruno and Dag, and the soak's Gry and Frej. 12 matches at medium and 12 at hard:

| | Round 2 (reviewers) | Now |
|---|---|---|
| Bots' deaths by flying into an object | 1–6 a match, all `OBJECT` (medium); 1–4 (hard) | 0 in all 24 |
| Västra broken up | 36.4–63.8 s (medium), 39.5–87.0 s (hard); in the game's seating 9 of 40 not at all | 30.2–48.2 s (medium), 26.3–31.7 s (hard); every match |
| Longest spell losing nothing, after the first harm | 20–120 s in the 9 stalled matches | at most 6.0 s |
| Where the bots fire from, from Västra's centre (medium) | median 474–498 e | least 232–293 e, median 389–479 e |
| First harm | 8.3–8.6 s (the soak's seating), 15–17 s (the game's) | 8.6–15.9 s (medium), 8.2–12.5 s (hard) |

Planted in this probe: with the part attacked as a ship, but the crash check seeing the parts, there were no crashes either, and the bots fired from as near as 130 e. With the crash check blind to the parts, Ada and Bruno flew in twice in each of three of the four seeds at medium. With the core before the generator, Västra broke up at 30.1–123.1 s, with spells of up to 62.6 s losing nothing.

So the carrier now falls sooner to two bots than in the second round: they no longer die on its hull, and they no longer waste fire on the core. Whether a crew can hold it against them is question 11 and the human check.

Nothing else moved. These changes act only on a steered mother ship, and on a bot that attacks a crewed one. The soak, the balance series and the ladder crew no one. Rerun after the second round:
- the soak: its 1 000 duels and its 3 680 W8 lines are the same, line for line, as the first round's run, with no problems;
- `:ai:slowTest`: every report's table is the same as the first round's (`fiender`, `klasser`, `klasser-neutral`, `lag`, `personalities`, `slungor`, `steg0`, `stege`);
- the balance series' Moderskeppen row is still 167 / 205 / 28, team 0's share 45.25 %, 0.25 points inside the band;
- the client-core slow tests (`SharedFramingTest`, `ShippedMissionChaosTest`) pass;
- the lab's sum `0x1e14f245d0ef8b0a`, the medium duel's reference sum and the uncrewed mother ship's `0x3f354362c124d271` hold.

### Third round

**The slide held on a slanted face and on one side of the planet (flight-lab judge R3-B1).** The second round tried the step along x alone and along y alone first, and took the first that fitted. Against a face along neither axis, one of them usually fitted, pointing a little away from the face, and the rest of the velocity, most of what ran along the face, was dropped. The judge measured 1 e in 60 s along a 45° face, leaning 60°, and 1.7–13 e in 60 s round Moderskeppen's planet southward, against 1 105–1 355 e northward. Now the slide takes, of all the steps that fit, the one that keeps most of the velocity along its way; along the field's edge and walls along an axis that is still the step along the axis, so the second round's figures there stand. The new test above holds a slanted face and the planet, both ways. The judge's diagnostic with only the turned steps slid at 96–99.6 % of the speed along the face at every face angle.

**Two helms held each other (levels review R3-B2).** The room to turn is kept only from what stands still. A carrier that moves can therefore come into another carrier's room from outside. In the review's probe, Västra's fore port turret ended up wedged between Östra's fore port turret and the hull section behind Östra's bow, each carrier inside the other's room. There, every step either helm tried was refused by the other carrier's parts: the move, the slide, the turn in place and getting away. The review's 14 controls, seven for each helm alone, each moved its carrier 0.0 e and turned it 0.0°.

What I saw first: placed at the review's resting poses, 0.015 e apart, each of the 14 controls moved its carrier at most 0.03 e in 30 s. That small movement was getting away going on along the nose and backing along the tail, between two contacts, without ever making room for the turn. So the new rule must come before getting away, not after it.

The rule, `MotherShips.drawsApart`. A carrier at the helm tries it when the move, the slide and the turn in place have all failed, before getting away:
- It finds the parts of other mother ships that touch its own. A part touches when the gap is less than the carrier's farthest part moves in one step, at its top speed and its turn rate: 0.41 e for the game's carrier.
- It steps straight away from them, without turning. The direction is the sum of the directions from each touching part's centre to the centre of its own part it touches.
- The step goes toward its top speed, and its velocity changes by its acceleration at most, as every step does.
- The step is taken only where the carrier then fits, and keeps its room to turn when it has it.

Using the sum, not only the nearest contact, is meant for a part wedged between two others. The test does not tell the two apart (below).

It acts only for a steered carrier, and only next to another mother ship. So an uncrewed mother ship and a match without two mother ships in contact move as before. The sums hold (below).

Measured from the review's resting poses (Moderskeppen's field and planet, both crewed, 30 s, the other helm idle). For each control: how far the carrier got, how far it turned, and the gap at the end.

| Control | Västra | Östra |
|---|---|---|
| Point at the middle, throttle | 612 e, 81°, 504 e | 132 e, 74°, 0 e (it turns until Västra lies straight ahead, then presses against it) |
| Full right, throttle | 388 e, 180°, 347 e | 362 e, 180°, 366 e |
| Full left, throttle | 225 e, 155°, 25 e | 131 e, 180°, 97 e |
| Full right, no throttle | 103 e, 158°, 33 e | 73 e, 172°, 36 e |
| Full left, no throttle | 127 e, 159°, 63 e | 109 e, 171°, 85 e |
| Point home, throttle | 405 e, 180°, 374 e | 131 e, 93°, 24 e |
| Point at its own side, throttle | 226 e, 134°, 0.6 e | 131 e, 111°, 65 e |

The parts never overlapped: the least gap was 0 to 0.00007 e. A turn without throttle also moves the carrier, up to about 130 e. Each time the turn is refused, it draws apart at up to its top speed, then turns until it touches again.

**A pin against the edge stays (levels review R3-N2).** Västra was placed along the north edge, 0.01 e from it, with Östra along its south side, the other way, 0.01 e from it, their starboard turrets each against the other's hull. Every control of Västra's moved it at most 0.3 e in 30 s, and it stayed in the field. Straight away from Östra is across the edge, and along the edge the turrets hold it. As the review found, Östra's helm can let it go by moving off. Without the check whether the step fits, drawing apart took Västra 0.67 e past the edge.

**The bots' crash check saw only the carrier they attacked (flight-lab judge R3-N1; telemetry review R3-N1).** `DuelBot.awayFromCrash` now checks the coming path against the standing parts of every mother ship that people crew, its own team's too, whatever the bot attacks. Before, it checked only the one whose part it attacked. A mother ship no one crews is still not seen. Seeing every mother ship would also mend the telemetry review's bots-only crashes, but it would move the soak, `ai/build/bots/*.md` and the balance series, whose Moderskeppen row sits 0.25 points inside its band. So it is left open for the customer's gate.

Measured with a probe, later removed. Strid on Moderskeppen, both carriers crewed by people touching nothing (seats 1–4), two or four medium bots of the game's named ones in the remaining seats, the launched fighters held still. 120 s, seeds 1–10, with six and with eight seats:

| | Bots' contacts with a carrier's part | Of them, with their own team's | Bots' deaths by `OBJECT` |
|---|---|---|---|
| Before | 51 | 48 | 27 |
| Now | 1 | 1 | 1 |

The one left is six seats, seed 10. I did not trace it.

Nothing else moved. Both changes act only where a mother ship is crewed, and the soak, the balance series and the ladder crew no one. `:ai:slowTest --rerun` and `:ai:soakTest --rerun` were run just before the bots' change (with the helm's rule already in) and again after it:
- the soak's `matcher.jsonl` and `matcher-w8.jsonl` are the same, byte for byte, with no problems; `rapport.md` differs only in its run time;
- the seven reports `:ai:slowTest` writes to `ai/build/bots/` (`fiender`, `klasser`, `klasser-neutral`, `lag`, `personalities`, `slungor`, `stege`) differ only in the run time on their first lines. These runs did not write `steg0.md`;
- the run just before the change was also the same as the second round's, apart from run times. So the helm's rule moved none of these either;
- the balance series' Moderskeppen row is still 167 / 205 / 28, team 0's share 45.3 %;
- the lab is 103 of 103, with its sum `0x1e14f245d0ef8b0a`; the medium duel's reference sum (`MatchDeterminismTest`) and the uncrewed mother ship's `0x3f354362c124d271` hold.

### Fourth round

**A carrier wedged against the planet alone (levels review R4-B1).** The review found Östra at rest with its centre 300.22 e from the centre of Moderskeppen's planet, heading 197.3°. Its hangar and its fore starboard turret were against the planet, Västra was 104 e away and not touching, and no control of either helm moved it.

Reproduced first, in `sim`. Östra was placed at that heading with the two parts each 0.01 e from the planet, its centre 300.23 e from the planet's centre, and Västra idle at its start. Each of the review's seven controls of Östra's helm moved it 0.056 e and turned it 0.0° in 60 s. It closed the two gaps and stopped. The cause is the review's:
- inside the planet's room to turn, it keeps no room;
- each move along its nose or tail, and each turn, drives one of the two parts into the convex planet;
- no rule stepped it straight away from a body, a wall or the edge. The step apart looked only at other mother ships.

The way in, reproduced by pressing (a probe, later removed). Östra started 420 e from the planet's centre, south, east, north or west of it, its port or starboard side toward it. Västra started 260 e farther out and pointed at Östra's centre at full throttle. Östra's helm steered round the planet, leaning 20°, 45° or 70° in, one way or the other. After 20, 40 or 60 s Västra's helm went idle, and each of Östra's four turns (right or left, with throttle or without) was tried for 30 s. Of these 144 presses, the code before this round left Östra held by all four turns (under 5 e and 5°) in 17. In each of these, Östra was against the planet with Västra against its other side, inside the planet's room, 328–384 e from its centre. That is the review's first two steps: Västra within Östra's room to turn takes away its room from the planet, and the two carriers pressed together take Östra in. In 504 other presses, where Västra drove off after the press, no carrier was left held; R4-B1's lone wedge against two parts, once Västra had gone, I did not reach by pressing.

**The rule: the step apart from whatever holds it.** `MotherShips.drawsApart` is no longer only for other mother ships. A carrier at the helm whose move, slide and turn in place have all failed steps straight away from everything that touches its parts, as it did from another mother ship's. That is everything `clear` keeps its parts from:
- the field's bounds;
- the walls, from each edge's nearest point (a field whose edge is a wall has walls round it, and these count as walls);
- a body, from where it will be after the step;
- the path of a body circling a still centre: out from the centre beyond its circle, in toward it within;
- every other anchored object, the parts of other mother ships among them.

As before:
- the way is the sum of the directions, one for each part and each thing that touches it;
- a part touches when the gap is less than its farthest part moves in a step, 0.41 e for the game's carrier;
- the velocity goes toward the top speed and changes by the acceleration at most;
- the step is taken only where the carrier then fits, and keeps its room to turn when it has it;
- it comes after the turn in place and before getting away along the nose or tail;
- it acts only for a carrier at the helm, so a mother ship no one steers moves as before.

Where only another mother ship touches, the code adds the same directions in the same order as the third round's, so the step is the same.

Why this rule, and not the review's other choice: keeping the room from what stands still only, whatever the other carrier does.
- That choice would not free a carrier already inside the room, whether a level put it there or something else took it in. This rule frees it however it got there.
- It would change how two carriers keep room from each other. Today a carrier that has room keeps it from the other's parts as well, so every figure of the third round would move.
- In the 144 presses, this rule alone left no carrier held by all four turns.

So the carrier may still come inside the planet's room when pressed, as before, but it gets out again.

Measured, the test's carriers, 30 s each, how far it got and how far it turned:

| Wedged as R4-B1 (Västra idle at its start) | | Pressed against the planet, then Västra idle | |
|---|---|---|---|
| Point at the middle, throttle | 214 e, 89.6° | Full right, throttle | 259 e, 125° |
| Full right, throttle | 131 e, 180° | Full left, throttle | 369 e, 180° |
| Full left, throttle | 398 e, 180° | Full right, no throttle | 127 e, 89.6° |
| Full right, no throttle | 100 e, 147° | Full left, no throttle | 45.5 e, 54.1° |
| Full left, no throttle | 98.3 e, 146° | | |
| Point home, throttle | 454 e, 175° | | |
| Point at its own side, throttle | 483 e, 163° | | |

Before this round, each of these moved it 0.0–0.06 e and turned it 0.0°. Against a moon's path or an anchored object at R4-B1's pose, the figures are the wedge's. Wedged across a corner of the field or of two walls, the four turns took it 51–365 e and turned it 144–180°, where before they moved it 0.014 e.

With the rule, in the same 144 presses, none left Östra held by all four turns, but 28 left it held by some (24 by both turns one way, with throttle and without, 4 by one). In each, Östra lay between the planet and the idle Västra, within 0.34 e of both. I traced one: east of the planet, leaning 20° in, pressed for 40 s. Its fore starboard turret lay against the planet and its aft port turret against Västra. Turning right drives both turrets in, and along its nose and its tail it meets one or the other. Västra's two nearest parts were 0.19 e and 0.26 e off, and the sum of the three contacts then points into the planet, so the step does not fit. Turning the other way frees it: turning right moved it 1.0 e, and turning left with throttle 418 e and 180°. So does Västra's helm moving off. That is R3-N2's pin by the other carrier, not a lock, and it is left for the playtest.

**Two mother ships placed overlapping (levels review R4-N4).** Not mended. Two placed overlapping still both freeze: a part of one lies in a part of the other, and the step apart, like every step, is taken only where the ship then fits, and no step of one tick clears the overlap. The rule above does not change that. Checked with it: at R3-B2's poses as the review rounded them, where the carriers overlap by 0.0088 e, turning right with throttle for 30 s moved either carrier 0.0 e and turned it 0.0°. The way to mend it is for the match's check to refuse such a level, as it refuses a mother ship inside a body. That is a change to the check, left open.

Nothing else moved:
- a mother ship no one steers never reaches the rule, so a match without crews keeps its sum: `0x3f354362c124d271` holds (`CrewedMotherShipTest.aMatchWithoutCrewsSumsAsBeforeThem`), and so do the medium duel's reference sum (`MatchDeterminismTest`) and the lab, 103 of 103 and 6 of 6, with its sum `0x1e14f245d0ef8b0a`;
- `./gradlew spotlessApply quick labb` passes; `CrewedMotherShipBotsTest`'s four tests pass;
- every earlier test that crews a mother ship still passes, the third round's two-carrier tests among them;
- the soak, the balance series and the ladder crew no one, so by the code they cannot reach the rule. I started `:ai:soakTest --rerun` to show it, but the machine was too loaded (load average over 100) for it to finish, and I stopped it. So that part is shown by reading the code, not by a run.

### Not checked

- How the bots' coming feels to a crew, and whether the bots now come too soon or too readily. That is the W9b human check.
- How the slide along a wall feels at the helm, and whether a carrier that follows a wall or slides round the planet does what a person means. That is the W9b human check.
- A crew that fights back. In the probes the crew is idle; the reviewers' scripted gunners hit almost nothing.
- Missiles and the computer's turrets against a crewed mother ship.
- A level where a mother ship starts without its room to turn. No shipped level has one: Västra and Östra start far from every edge and from the planet.
- Third round:
  - The two-helm lock was reproduced by placing the carriers at the review's resting poses, not by driving them into it. A drive like the review's left Västra held while Östra was free, in 8 of 12 drive times. That is the case of R3-N2, which the rule also frees. None left both held.
  - Other lock shapes, such as a part held between three others, were not searched for. Planted, a step away from the nearest touching part alone, in place of the sum, passes the test too. So the test does not show that the sum is needed.
  - How the step apart feels at the helm: the carrier moves sideways, up to its top speed, while the helm asks for a turn. That is for the W9b human check.
- Fourth round:
  - R4-B1's lone wedge, two parts against the planet with the other carrier gone, was reproduced by placing the carrier, not by driving it there. The way in that I reproduced by driving is a carrier pressed against the planet by the other, which then stands idle against it.
  - Between the planet and the idle other carrier, a carrier at the helm can still be held when it turns one way (28 of 144 presses), until it turns the other way or the other helm moves off. Whether a person at the helm finds the other way, and how it feels, is for the W9b human check.
  - How it feels when a carrier at the helm without its room steps sideways off a planet, a wall or the edge while the helm asks for a turn. That is for the W9b human check.
  - Not tried: a carrier wedged inside the ring of a moon's path, against a door, or against a wall that wears, and lock shapes with three or more contacts against things that stand still.
  - R4-N4 is not mended: two mother ships placed overlapping still freeze.
  - The soak and the slow bot runs were not run this round (above).

### How to try it

The route above stands. The other team's bot now flies to Västra and fires at its turrets. A match with an idle crew is therefore no longer a wait, but the crew must fight it off. The step away from what holds a carrier (third and fourth rounds) is tried in the W9b playtest protocol, part 6, steps 3 and 5 (`docs/waves/W9b/spelprov.md`); that protocol governs where it and this note differ.

### Fifth round: what the gate's reviews found (2026-12-19)

The levels review's round 5 (`docs/waves/W9b/banor-grind.md`, R5-N1) found what the fourth round says it did not reach: a carrier held by every one of its controls while the other carrier stands idle against it at the planet, in 3 of the review's 160 presses, once in its random-helm runs, and at R4-B1's pose with the other carrier placed 0.05 e off. Each time it got out with every control once the other helm moved off. So it is R3-N2's pin, not a lock, as above; the claim that none of the 144 presses left Östra held by all four turns holds only for those presses. The protocol now says that if neither way frees it, the other helm drives off. No code changed.

### Questions for the customer

10. Should a mother ship's turrets follow the rule set? For example, should they fire the laser under "Bara laser", or should a part of a mother ship be destroyed by one hit? Now neither does; the mother ship is the level's.
11. How should the bots treat mother ships? Now:
    - a bot in a team mode goes after a crewed enemy mother ship's turrets, then its shield generators, then its core, when that is nearer than any enemy ship, or when there is none;
    - it fires from outside the mother ship's reach and keeps out of the way of its parts; two medium bots then break up an idle crew's carrier in 30–48 s;
    - it leaves the computer's mother ships alone;
    - it fires no seeker at them;
    - the computer's turrets do not aim at a crewed enemy mother ship;
    - every bot keeps clear of the parts of every crewed mother ship, its own team's too, but it does not see a mother ship no one crews, and may fly into it.

    Should the bots go after a crewed mother ship first, before nearer ships? Should they also break the computer's? Should missiles and turrets go after one? Should the bots also keep clear of a mother ship no one crews? This answers question 5 for the bots, and is the protocol's decision F11.

## Addendum, 2026-12-19: the customer's answers

The customer answered question 1 of "Questions for the customer" in the chat, each to keep what is built. `0121` records each question and answer word for word, and what they do and do not decide. Nothing in this note's decision changes.
