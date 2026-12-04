# 0075 Four more campaign missions: Bogseringen, Samlaren, Bärgning and Kometen

**Status:** in force. 2026-12-03. Wave W7, part C, second half: four of the seven campaign missions that follow the first three (`0073`), from the idea table's tether, cargo and orbit ideas. Another builder adds three others in `0074`. No `api` package and no file format changes. Written in English at the customer's request.

## Context

- **FX_R09.16:** the game ships with a tutorial and a campaign of at least ten missions, built in its own editor. `0073` built the tutorial and three missions and set the pattern: a level and a mission in the form the editor saves, a line in the campaign, a scripted pilot, a test class, the walks and the chaos run.
- The four ideas given to this part (chapter 9's table "Idéer till uppdrag"): **Bärgning** ("Hämta räddningskapslar innan de faller in i stjärnan"), **Bogseringen** ("Dra ett skadat skepp till en station innan dess bana förfaller"), **Kometen** ("Landa på en liten kropp i snabb bana och lyft igen med lasten") and **Samlaren** ("Plocka kristaller som går i bana runt en gasjätte utan att sugas in"). The fallback, Stjärnfall, was not needed.
- The rules for this part: a mission has no code of its own; gravity or mass does real work, and a test works out from the level and the tuning in force that the shortcut is not enough; a mission cannot lock, so each has a clock, a failure is an end, and a lost cargo is put back or ends the mission; a text is at most 125 characters (`0073`); three stars are within reach of the scripted pilot with about a third to spare; each asks for more than Budet, and they rise.

## Decisions

### The order

Budet, then **Bogseringen, Samlaren, Bärgning, Kometen**: each opened by the one before, as lines of `campaigns/stjarnvagen.json`. (The other builder's three also start from Budet; the lines are joined when the parts are merged.)

- Bogseringen comes first: it is Budet's own hands (the tether, a mass) with two things added, a thing that moves and a mass heavier than the ship.
- Samlaren asks for a new way of flying: an orbit, held where the engine cannot hold the ship.
- Bärgning asks for three fetches of things that fall, in an order the player must read off the star, each against its own time.
- Kometen asks for the most exact flying: the same velocity as a body on a circle at 157 e/s, set down upright, within the landing's limits.

This order is the builder's reasoning from what each asks of the scripted pilot's rules. Whether it rises for a person is not shown and is a question below.

### Bogseringen

- **Its level, Blyklotet** (`levels/blyklotet.json`, 6 000 by 5 200 e, a soft edge): the heavy planet Blyklotet (radius 300, surface gravity 110, range 2 400); the yard, a zone 800 e square at the west edge, outside the pull, whose drag (1.5 a second) stops what is left there; and the wreck Vraket, a cargo (radius 12, mass 30, fragility 1.2) at rest 2 150 e from the planet's centre, where the planet pulls at 1.1 e/s². The planet's ground is also a zone (`marken`, sixteen corners 345 e from the centre).
- **Goals:** leave the wreck in the yard (required, Deliver, whatever damage it has); let it neither strike the planet nor take new damage (optional, Protect with a least hull of 95, and set failed by the event below). **The constraint** is the clock, 180 s. Three lives.
- **Events:** the first text; a text when the wreck is first on the tether (asked every half second); a text when the wreck comes within 900 e of the planet; a hint after 15 s if it is not hooked yet; and, every time the wreck comes to the ground, it is put back where it started, at rest, the optional goal is failed, and a text says so.
- **Why mass is needed, and gravity.** The ship alone is given 165 e/s² by its engine and lifts from anywhere on the planet (110 e/s² at the ground), so the ship is never stuck. With the wreck on the tether the same engine gives 51 e/s², less than a third, and that is less than the planet's pull within 441 e of its centre, 141 e above the ground. The wreck falls there in 38 s. A pilot who keeps beside it all the way down, hooks it 200 e above that line and pulls straight out at full thrust cannot stop it; it strikes, and is put back. A rope hooked in passing, at more than 150 e/s, breaks on the wreck.
- **A wreck that strikes is put back and does not end the mission.** See "The chaos run's rule shaped two missions" below. A try costs the time to fly back up to it, and the mission's clock runs.
- **No checkpoint:** the scripted run is 32 s, and a ship lost comes back at the yard, 2 200 e from where the wreck starts.

### Samlaren

- **Its level, Kristallringen** (`levels/kristallringen.json`, 8 200 by 7 000 e, a soft edge): the gas giant Dimjätten (radius 800, surface gravity 400, range 3 400, sling bonus 10 %); sixteen crystals, pickups of 10 units of energy each, in a ring: eight 1 125 e from the centre, four at 1 075 and four at 1 175; the base, a zone 800 e square round the start, 3 100 e west of the centre, where the giant pulls at 11 e/s²; and the atmosphere, a zone of sixteen corners 900 e from the centre, which costs a ship 60 points a second.
- **Goals:** bring six crystals home to the base (required, Collect with a base); fly a whole lap round the giant (optional, aerobatics). **The constraint** is the clock, 180 s. Three lives.
- **Events:** the first text; a text when the ship comes near the giant; a text each time it comes into the atmosphere; a count of the crystals taken, and a text at six; a text when a ship is lost, saying that the crystals taken are still held (they are: a Collect goal keeps what the player has taken through a lost ship).
- **Why gravity is needed.** Where the crystals lie the giant pulls at 185 to 222 e/s², more than the engine's 165: no ship can stop or hover there. The speed that the pull bends into a circle there is 467 to 488 e/s, more than the 450 e/s the engine reaches in open space (`speed.softCap`); the ship holds it because within a body's pull the engine may give more (FX_R04.15). A pilot who flies to a crystal to stop there, as at a pad, takes it and sinks into the atmosphere: every life is lost that way, for fewer crystals than the six asked for.
- **The atmosphere is there so that a ship pulled in is lost, not stuck.** A ship at rest on a body that pulls harder than its engine is not brought back in a mission (`0073`, question 6). At 60 points a second the zone takes a fighter's shield and hull, 150 points, in under three seconds, and the ship comes back at the base.
- **A ship left alone falls toward the giant.** The start lies within the giant's pull, as Snålskjuts' does. No test flies an idle ship here; the clock is shown with a ship that keeps to a wide orbit.
- **No checkpoint:** the scripted run is 39 s, and the crystals a lost ship had taken are kept.

### Bärgning

- **Its level, Härden** (`levels/harden.json`, 5 400 by 5 600 e, a soft edge): the star Härden (radius 260, surface gravity 200, range 2 500; heat 30 points a second at the surface, reaching 900 e); the liner Aurora, a wall 300 by 60 e, 2 900 e from the star and outside its pull; three capsules, cargo (radius 8, mass 4, fragility 0.3), lying along the liner; the sick bay, a zone 700 e square with a drag of 1.5 a second, with the start in it, 1 500 e from the liner. The star's ground is also a zone (`ytan`, sixteen corners 300 e from the centre).
- **Goals:** leave all three capsules in the sick bay (required, Deliver); let no capsule take damage (optional, Protect with a least hull of 95). **The constraint** after the capsules are out is the star: 36, 57 and 91 s. The clock is 180 s. Three lives.
- **Events:** the first text; when the ship comes to the liner (the zone `vid Aurora`) and no capsule has been brought in yet, each capsule is moved to where its fall starts, at rest, 2 250, 2 400 and 2 460 e from the star, and a text says so; a count of the capsules left in the sick bay, with a text at one and at two; a text when the ship comes into the heat; a capsule that comes to the star's ground ends the mission lost, and so does a capsule lost any other way.
- **Why gravity is needed.** The star is the clock, and it sets the order. Each capsule falls from rest, slowly at first where the pull fades in (1.3, 0.2 and 0.04 e/s² where they start) and then faster; a test works the three times out from the star's pull along the way. Flown with the script's own hands but the last to fall first, there is time to bring that one in and not for the first: it falls in, and the mission is lost.
- **Why the capsules are sent out when the ship comes.** See the next section.
- **A capsule sent out is not sent out again.** The event asks that no capsule has been left in the sick bay. Without that, a capsule brought in before the ship first came to the liner (pushed away from it by an explosion, as in the chaos run) was moved out again with the others.
- **No checkpoint:** the scripted run is 59 s. A tether lets go when its ship is destroyed (`0068`), so a checkpoint would not bring a capsule along; no test here loses a ship.

### Kometen

- **Its level, Kometbanan** (`levels/kometbanan.json`, 6 400 by 5 200 e, a soft edge): the small star Glöden (radius 160, surface gravity 60, range 800; heat 25, reaching 420 e); the comet Kometen (radius 90, surface gravity 80, range 500) in orbit round the same point, 1 500 e out, 60 s a lap, so 157 e/s; the probe Sonden, a cargo (radius 8, mass 5, fragility 0), which lies in the comet's way 110 e ahead of where the comet starts; a station, a wall with a pad, and beside it the drop, a zone with a drag of 1 a second; and the zone `kometens bana`, a square that holds the comet's whole way round and nothing else that can be landed on.
- **Goals:** land on the comet (required: Reach the zone, landed); leave the probe at the drop (required, Deliver, hidden until the first is reached); stand on the comet within 40 s (optional: the same Reach with a time limit). **The constraint** is the clock, 240 s. Three lives.
- **Events:** the first text; when the landing is done, the probe's goal is shown, with a text; a text when the probe leaves the comet's zone on the tether; a text each time the probe is lost and put back; a text when a ship is lost.
- **How "land on the comet" is asked.** A Reach goal takes a zone, a gate or a pad, not a body, and a pad does not move. The goal asks to be landed inside a zone, and the zone holds only the comet to land on: no wall lies in it, and the star in it destroys what touches it. A test asks that of the level.
- **The probe rides the comet by the comet's own pull.** A cargo starts at rest where the level puts it. It is put in the comet's way; the comet runs into it in the first tenth of a second and carries it from then on. A probe that is lost (taken out over the field's edge, say) is put back in the same place, and the comet takes it up on its next lap. That holds because the comet's pull at its ground, 80 e/s², is more than what its turning asks of a thing that rides on it, 16 e/s²; with the first value tried, 45, the probe was thrown clear at the first bounce.
- **Why gravity is needed, and the comet's motion.** The comet goes at more than twice the speed a landing allows (`landing.maxSpeed`, 60 e/s): a ship that waits at rest in its way is run into at more than 100 e/s and hurt, not landed. The probe is not where the level put it by the time a ship could be there. The comet's pull is what sets the ship down, with the engine off, and what holds the probe; it is less than the 120 e/s² the engine gives with the probe in tow, so the ship lifts.
- **A probe taken without landing does not count:** its goal is not judged before it is shown. The script, and a test, then land and leave it again.
- **No checkpoint:** the scripted run is 44 s. A goal reached stays reached (`0067`), so a ship that comes back after the landing does not have to land again; no test here loses a ship after the landing.

### The chaos run's rule shaped two missions

`0073`'s chaos run asks that the script wins at least once after 60 s of random play in every mission that does not limit the fuel. Two of the ideas are about a thing that falls from the start, and a mission lost by its own rule before the chaos is over can never be won after it.

- **Bärgning as first built** let the capsules fall from the mission's start and lost the mission when one fell in, after 36 s. The chaos run could not be met. Three ways were tried or weighed: capsules that last longer than the chaos (then the order no longer matters, and the star does no work); capsules put back when they fall in (a test then showed that the wrong order costs nothing, since the capsule put back is easy to fetch); and the way built, in which the capsules are sent out when the ship comes to the liner, so that the star's times count from then and a capsule that falls in is the end.
- **Bogseringen** has one wreck, which falls from the start. There the put-back does not empty the mission: a wreck that is deep cannot be saved whenever it is hooked, so each fall must be met early. It is put back by an event at the planet's ground, which is a zone, rather than by breaking. By the sum of a knock, a fall from where it starts (232 e/s at the ground, 91 points with its fragility, against a hull of 100) would not break it; it would lie on the ground, where the tow cannot lift it. That was worked out, not flown.

### Not built as the idea says, and what was missing

- **Nothing in these missions is in an orbit that decays.** A cargo has no velocity to start with (`CargoDef`), so the wreck and the capsules fall straight from rest. Bärgning's "Banor" is therefore not shown: its fetches are straight flights. A loose object can start with a velocity, but the tether hooks only cargo and ships.
- **The damaged ship is a cargo.** The tether tows ships too, but the only other ships in a mission are the computer's.
- **The crystals do not go in orbit.** A pickup has a place only. They lie still in the ring, and it is the ship that must orbit.
- **The capsules are moved, not thrown, out of the liner:** the action `move` puts an object at a place at rest. To the eye they are gone from the liner and are where they fall from.
- **The tether breaking is not told to the player.** No trigger sees it. The briefing and a text warn of it.

### Manoeuvres added to the scripted pilot (`Flight`)

Each is a rule from the world to keys, flies from wherever the ship is, and reads the tuning in force.

- **`meet`:** fly to a place that moves, to be there at its velocity. `flyTo` is now the same rule for a place that stands still; the earlier scripts fly as before (the chaos run's counts for the first four missions are unchanged).
- **`land`:** land on a body, still or in orbit, at a spot: to a place 14 e above it at rest against the body, then down with the nose away from the ground and the engine off, braking only against a fall faster than 35 e/s.
- **`hook`:** come beside a loose thing at its velocity, and press the tether's key once within reach and slow against it. **`holds`** tells whether the tether holds a cargo.
- **`mind`:** with a thing on the tether, the engine is held back while the rope is slack and the ship already pulls away as fast as the rope can take coming taut, worked out from the tether's values and the two masses.
- **`goal`** by name, and **`tether`** now tells whether the key was pressed.
- `MissionScripts.fetch` is the shared rule of Bogseringen and Bärgning: the cargo nearest a body first, hooked, hauled to a zone, let go of well inside it.

### Stars

One star for winning; two and three by the limits below, the third set from the scripted run with about a third to spare.

| Mission | Two stars | Three stars | The scripted run |
|---|---|---|---|
| Bogseringen | 100 s, damage 60 | 44 s, fuel 20, damage 10 | 32 s, fuel 14.3, no damage: three stars |
| Samlaren | 120 s, damage 60 | 54 s, fuel 12, damage 10 | 39 s, fuel 8.0, no damage: three stars |
| Bärgning | 130 s, damage 80 | 82 s, fuel 41, damage 20 | 59 s, fuel 29.5, no damage: three stars |
| Kometen | 150 s, damage 60 | 62 s, fuel 19, damage 10 | 44 s, fuel 13.6, no damage: three stars |

Each scripted run also reaches its mission's optional goal.

## Consequences

- **What the tests show** (`client-core`: `BogseringenTest`, `SamlarenTest`, `BargningTest`, `KometenTest`, and `0073`'s `ShippedMissionsTest` and `ShippedMissionChaosTest`, which take the new files up by themselves):
  - each of the four is won from the menu by its script with three stars and its optional goal, and the win is kept in the player's files;
  - Bogseringen: the wreck is hooked within the planet's pull; the sums above from the level and the tuning; left alone the wreck passes the line after more than 25 s, strikes, is put back with the optional goal failed, and the clock ends the mission; hooked 200 e above the line and pulled straight out, it still strikes, and the script then fetches it and wins; hooked in passing at more than 150 e/s the rope breaks, and the script fetches the wreck again and wins; towed out of the pull and held there, never left, the clock ends it;
  - Samlaren: the ship held at least the crystals asked for, went faster than the engine's own top speed, and never came into the atmosphere; the sums above for every crystal; stopping for a crystal costs every life for fewer crystals than asked; a ship lost comes back with its crystals and the mission is won; a ship in a wide orbit that fetches nothing loses by the clock;
  - Bärgning: the capsules are hooked within the star's pull in the star's order; by the liner they lie outside the pull and are sent into it; the three times from the star's pull, at least 15 s apart; nobody fetching, the mission is lost when the first falls in, to the second and a half; the last to fall fetched first loses the mission then too, with a capsule brought in; a capsule taken out over the field's edge ends the mission at once; two brought in and the third held outside the pull ends with the clock; nobody coming to the liner ends with the clock;
  - Kometen: the ship stood landed on something moving at more than twice the landing speed, hooked the probe from the ground and lifted with it; the sums above; the zone holds the comet's whole way and nothing else to land on; the probe is out of the tether's reach of where it started from the fifth second on, and stays on the comet for three quarters of a lap; a ship waiting in the comet's way is run into and not landed; a probe left at the drop without a landing does not count, and the script then lands and wins; a probe lost over the edge is put back where it started and fetched from the comet again; an idle player loses by the clock;
  - the walks: each file opens in the editor without a problem and is saved back byte for byte; the campaign's order; a script for every file.
- **The chaos run** found no lock in these four. After 20 s of chaos (3 seeds, with every commit) the script won 3 of 3 runs of each of the four; after 60 s (100 seeds, `slowTest`) it won 100 of 100 runs of Bogseringen and of Kometen, 69 of Samlaren and 55 of Bärgning. Every other run ended lost by the mission's own rules: its clock, its lives, or a capsule fallen in. The counts of the first four missions are as `0073` gives them.
- **What the chaos run found, and what was done:**
  - *The mission, Bärgning:* a capsule already in the sick bay was sent out again (above). The event now has its condition.
  - *The script:* with a capsule lying in the sick bay that had not been left there (its rope broke at the zone's edge), the script hooked and left the same wrong capsule for ever; it now tries them in turn. It showed as a mission not over 600 s after the chaos when the "no clock" fault was planted; with the clock it was a run lost that could have been won.
- **FX_R09.16** stays in progress: with this part eight of eleven missions are there, and "built in its own editor" is still `0073`'s first question.
- **Not shown by a test, and not to be judged by the builder:** whether the missions are fun, fair or too hard for a person; whether a person can hold the ring's orbit or land on the comet at all (the script's timing is a machine's); whether the order rises; whether the star limits are fair; how the levels look (the liner is a plain wall; the capsules jump from it; the atmosphere and the two grounds are zones of sixteen corners); sound. Nothing here was flown under the rule set Klassisk, where the engine has no soft cap and walls kill; the game checks that each mission can be set up under it, no more. That the capsules are not sent out once one has been brought in was seen in a trace of the chaos run's seed, not asserted by a test.
- **No probe image** was rendered and no reference image changed.

## Questions for the customer

1. **Bärgning's capsules are sent out when the ship comes to the liner,** so that the star's times count from then. They jump to where they fall from. Is that right, or shall they fall from the mission's start, lost for good after 36 s? Then the chaos run's rule ("the script wins once after 60 s of chaos") cannot hold for it, as it does not for Snålskjuts.
2. **Bogseringen's wreck is put back when it strikes the planet,** as Budet's box is when it breaks, and the mission goes on to its clock. Shall a wreck that strikes end the mission instead? The same rule of the chaos run then cannot hold.
3. **A cargo cannot start with a velocity,** so nothing falls in a decaying orbit and Bärgning shows no orbits. Shall cargo get a velocity to start with (a change of the level format)?
4. **A pickup cannot go in orbit.** Samlaren's crystals lie still. Shall a pickup be able to follow an orbit, as a body does?
5. **A goal to land on a body** is asked here as "landed, inside a zone that holds only that body". Shall Reach take a body?
6. **The tether breaking** is seen by no trigger, so no text can tell the player. Shall there be one?
7. **Samlaren's atmosphere** destroys a ship that sinks into the giant, so that it comes back rather than sits there till the clock is out. Is that the right answer to `0073`'s question 6 for this mission?
8. **The order** (Bogseringen, Samlaren, Bärgning, Kometen) and **the star limits** are the builder's, from a script's runs. Do they rise, and are they fair, once flown?
9. **The names:** the levels Blyklotet, Kristallringen, Härden and Kometbanan; the bodies Blyklotet, Dimjätten, Härden, Glöden and Kometen; the liner Aurora.
10. **The briefings name Enter** as the tether's key for player 1, as Budet's does (`0073`, question 3).

## Planted faults

Each fault was planted alone in a shipped file, as text, so that the file kept its form; the mission's test class, the walks and the 20 s chaos run were run with their results cleared; and the file was put back. A fault counts as caught only when a test failed.

| Fault planted | Caught by |
|---|---|
| G1 Bogseringen's wreck is too heavy to tow there in time (mass 400) | `BogseringenTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| G2 Bogseringen's wreck is lighter than the ship (mass 3) | `BogseringenTest` (`hookedInPassingAtSpeedTheRopeBreaksOnTheHeavyWreckWhichIsThenFetchedAgain`, `withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`) |
| G3 Bogseringen has no clock | `BogseringenTest` (`withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`, `aWreckTowedToSafetyButNeverLeftInTheYardEndsWithTheClock`) |
| G4 Bogseringen's planet hardly pulls (surface gravity 1) | `BogseringenTest` (`withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`) |
| G5 Bogseringen's wreck is not put back when it strikes (the place to move it to is inside the planet) | `BogseringenTest` (`withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`) |
| G6 Bogseringen's wreck starts outside the planet's pull and never falls | `BogseringenTest` (`withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`, `bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`) |
| G7 Bogseringen's wreck is to be left on the planet's ground, where it is put back from | `BogseringenTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| A1 Samlaren asks for more crystals than there are (17) | `SamlarenTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| A2 Samlaren asks for one crystal | `SamlarenTest` (`atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`) |
| A3 Samlaren has no clock | `SamlarenTest` (`aShipLostToTheGiantComesBackWithItsCrystalsAndOneThatKeepsAwayLosesByTheClock`, `atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`) |
| A4 Samlaren's giant pulls less than the engine gives at the ring (surface gravity 150) | `SamlarenTest` (`atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`) |
| A5 Samlaren's atmosphere does no harm | `SamlarenTest` (`aShipLostToTheGiantComesBackWithItsCrystalsAndOneThatKeepsAwayLosesByTheClock`, `atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`) |
| B1 Bärgning's capsules are too heavy to tow in time (mass 400) | `BargningTest` (4 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| B2 Bärgning's capsules are never sent out: they stay by the liner, outside the pull | `BargningTest` (`eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`) |
| B3 Bärgning has no clock | `BargningTest` (`eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`, `twoCapsulesInTheSickBayAndTheThirdHeldInSafetyButNeverLeftEndsWithTheClock`) |
| B4 Bärgning's star hardly pulls (surface gravity 5) | `BargningTest` (`eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`) |
| B5 In Bärgning a capsule that falls into the star ends the mission won | `BargningTest` (`eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`, `aCapsuleLostOverTheFieldsEdgeEndsTheMissionAtOnce`) |
| B6 In Bärgning the events for a capsule at the star's ground are off (they watch the liner's zone) | `BargningTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| B7 In Bärgning the event for a capsule lost watches the third capsule only | `BargningTest` (`aCapsuleLostOverTheFieldsEdgeEndsTheMissionAtOnce`) |
| K1 Kometen's comet goes faster than a ship can fly (6 s a lap) | `KometenTest` (4 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| K2 Kometen's comet goes slower than a landing allows (600 s a lap) | `KometenTest` (`theCometGoesFasterThanALandingAllowsAndItsOwnPullCarriesTheProbeAlong`, `kometenIsWonFromTheMenuByLandingOnTheMovingCometAndLiftingWithTheProbe`) |
| K3 Kometen has no clock | `KometenTest` (`aProbeLostIsPutBackInTheCometsWayAndTakenUpAgainAndAnIdlePlayerLosesByTheClock`) |
| K4 Kometen's comet hardly pulls (surface gravity 1) | `KometenTest` (3 tests) |
| K5 Kometen's first goal asks for no landing: to be in the comet's zone is enough | `KometenTest` (3 tests) |
| K6 Kometen's goal for the probe is shown from the start | `KometenTest` (`theCometGoesFasterThanALandingAllowsAndItsOwnPullCarriesTheProbeAlong`, `aProbeFetchedWithoutLandingDoesNotCountUntilTheShipHasStoodOnTheComet`) |

**The count.** 25 faults were planted, and every one was caught. Of the kinds asked for: a goal that can no longer be reached (G7, A1, B1, K1; G1 only makes it slow, and is caught by the three stars, the clock and the chaos run's count), a goal reached too easily (G2, G6, A2, B2, K2, K5, K6), no clock (G3, A3, B3, K3), and what the mission shows switched off (G4, G5, A4, A5, B4, B5, B6, B7, K4).

- **A test was added before its fault was planted:** nothing flew a capsule lost any other way than to the star, so `aCapsuleLostOverTheFieldsEdgeEndsTheMissionAtOnce` came before B7.
- **A mission was changed before its fault was planted:** with the capsules as fragile as first built (1.5) a capsule in free fall also broke on the star, and the event for a capsule lost ended the mission as well; the events at the star's ground switched off (B6) would then have changed nothing in any run flown. The capsules are now sturdy (0.3), so that it is the star's ground that ends the mission, and B6 is caught. As planted, B6 also ends the mission when a capsule is towed back past the liner; the test that asks when the mission ends (`eachCapsuleFalls…`) is the one that shows the fault meant.
- **B3 found a fault of the script's** through the chaos run (above), which was then put right.
- No fault was planted in the simulation or in `Flight`: this part changes none of the simulation, and the pilot's hands are shown by the playthroughs.

## Addendum 2026-12-03: after the mission review

The mission review at the W7 gate (`docs/waves/W7/banor.md`) and what was done about it are in `docs/adr/0077-the-missions-after-the-mission-review.md`. Where this note and `0077` differ, `0077` holds. What no longer holds above:

- **The order.** The campaign branches after Budet: Bogseringen, Kometen, Bärgning, Samlaren on the one branch; Rivningen, Krökta skott, Tjuven on the other.
- **Bogseringen.** The planet's pull falls off by the power 1.5 of the distance, not 2. So: where the wreck starts the pull is about 3 e/s², not 1.1; the tow cannot hold within about 500 e of the planet's centre, not 441; the wreck passes that line after 24 s, not 38 s; and the scripted pilot hooks it where the pull is 8.2 e/s², not 2.3.
- **Samlaren.** "A ship lost comes back with its crystals and the mission is won" was the review's defect B2. A ship lost with crystals on board now loses the mission; an empty one costs a life. The test `aShipLostToTheGiantComesBackWithItsCrystalsAndOneThatKeepsAwayLosesByTheClock` is `anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock`, and "stopping for a crystal costs every life" is now "costs the mission at the first ship". The level's `gravityRole` is `resource`.
- **Bärgning.** "When the ship comes to the liner and no capsule has been brought in yet" was the review's obstacle H3. The capsules are sent out when the ship comes or when a capsule leaves the liner's zone, once, by a flag.
- **The table "Stars", the clocks and the scripted runs** are in `0077`'s table.
- **The chaos run's counts** (100, 100, 69 and 55 of 100) were of every win on the files as they were; `0077` has the counts on the files as they are, and of the script's own wins.
- **The planted faults** of the table above were planted again on the changed files; `0077` has the table.
- **Kometen's probe put back inside the comet** (the review's N11) is being changed in the simulation by another part; nothing in the mission was changed for it.
