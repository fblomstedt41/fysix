# 0117 W9b part F: a mother ship flown by two

**Status:** in force. 2026-12-18, wave W9b, part F (`0111`). Written in English at the customer's request. Changes `sim.api` (`Crew`, `MatchSetup.crews` and `withCrews`, `MotherShipState.helm`, `gunner`, `aim` and `aboard`; `SimEvent.Destroyed` also tells of a crew lost with their ship, and a crewed mother ship's turrets book on its gunner, the `by` of `Damaged`, `Destroyed` and `ObjectDestroyed`) and `session.api` (`MatchStats` counts those turrets' shots as the gunner's). No file format changes.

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
- The other team's bots, turrets and missiles hunt only the crewed mother ship's parts that they hunted before; they are not taught that it is crewed (part H).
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

1. Should the crew be chosen in the setup, rather than the first two people of a team taking the posts by themselves?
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

