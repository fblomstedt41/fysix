# 0117 W9b part F: a mother ship flown by two

**Status:** in force. 2026-12-18, wave W9b, part F (`0111`). Written in English at the customer's request. Changes `sim.api` (`Crew`, `MatchSetup.crews` and `withCrews`, `MotherShipState.helm`, `gunner`, `aim` and `aboard`). No file format changes.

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
- A ship with no gunner aims its turrets itself, as before. One with no one at the helm keeps its behaviour (guard, patrol or path).

**The crew go down with the ship.** When the ship breaks up:
- each crew member loses a life, as if their own ship were destroyed by the one who destroyed the core;
- each is put back at the ship's centre, and comes back in a ship of their own after the usual wait, if lives are left.

**The game crews by itself.** In a team mode on a level with mother ships, the first two people of each mother ship's team, in slot order, crew it: the first at the helm, the second at the guns. Bots never crew. A team with one person on it puts that person at the helm. A mother ship of a team with no people is the computer's, as before. There is no row in the setup for it (question 1).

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
  - one at the helm flies the ship by engine and rudder while the other aims and fires its turrets;
  - without a gunner its turrets aim themselves, and without a helm it keeps its behaviour;
  - when the ship is destroyed, its crew each lose a life and come back in ships of their own;
  - a crewed match runs to the same state twice;
  - the check names each crew it cannot seat.
- `CrewedMotherShipGameTest` (`client-core`), tagged FX_R03.13:
  - in Strid on Moderskeppen with people in seats 1 and 3 and a bot in seat 2, the two people crew Västra;
  - the keys of player 1 move and turn it, and the stick and fire of player 3's gamepad aim a turret and make it fire;
  - the display names both posts;
  - the recording plays back to the same end;
  - bots never crew, and one person takes the helm alone.
- Planted against: a gunner's fire held and ignored fails the game test.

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

Spelare 1 (arrows, "." to fire) is at Västra's helm. Spelare 3 is at its guns, by default on gamepad 1. A third person on the keyboard can take player 3's controls in the settings (keyboard, turn steering): they then turn the aim with their turn keys.

## Questions for the customer, at W9b's human check

1. Should the crew be chosen in the setup, rather than the first two people of a team taking the posts by themselves?
2. Should the helm's thrust be a throttle, as now, or a push, as a fighter's?
3. Should the gunner aim all turrets as one, as now, or each turret by turns?
4. What should losing a crewed mother ship score: a life each, as now, or a point to the other team?
5. Should the other team's bots and missiles go after a crewed mother ship first?
6. Should a crew member be able to leave the ship in a fighter of their own?
7. Team places alternate between the teams, so two people share a team's ship from seats 1 and 3. Is that clear enough, or should the setup group the seats by team?

## Requirements

FX_R03.13 stays `pågår` until the W9b human check: whether a mother ship flown by two plays right is a person's judgement.
