# 0076 Three more campaign missions: Krökta skott, Rivningen and Tjuven

**Status:** in force. 2026-12-03. Wave W7, part C, second half: three of the seven campaign missions that were left after `0073`, on its pattern. No `api` package and no file format changes; no code of the game changes. Written in English at the customer's request.

## Context

**FX_R09.16:** the game ships with a tutorial and a campaign of at least ten missions, built in its own editor. `0073` built the tutorial and three missions and said how the next is added. This part adds three from the idea table of chapter 9 ("Idéer till uppdrag"), from its rows on weapons, enemies and "everything affects everything". Another builder adds four others at the same time.

The rules for a mission here are `0073`'s, made sharper:

- **No code of its own:** a level file (level format 7, mode `mission` only) and a mission file, in the form the editor saves, with the goal types, triggers and actions there are.
- **The game's own physics does real work,** and a test works out, from the level and the tuning values in force, that the shortcut is not enough.
- **It cannot lock:** every mission has a clock. Failure is an end.
- **Texts** of 125 characters or fewer, since the display does not wrap them (`0073`, question 9).
- **Stars** such that the scripted run earns three with about a third to spare.

The order of preference given was Krökta skott, Rivningen, Vakten, and then the fallbacks Gruvan, Eskort, Tjuven and Flykten.

## Decisions

### Which ideas were built, and which were not

- **Built:** Krökta skott, Rivningen and Tjuven.
- **Vakten was not built** ("Håll en zon mot vågor av fiender med begränsad ammunition"; pads, reloading under pressure). The idea rests on ammunition that runs out, and in the game as it is none that matters does:
  - the cannon, the only weapon that destroys ships, takes no rounds: it draws energy (4 a shot of 100), which comes back by itself everywhere (20 a second), so it fires five shots a second for ever;
  - the only rounds are the bombs (four in the magazine), and a bomb does at most 30 points of damage, within 62 e of where it bursts; a pad that offers `equipment` fills up bombs and nothing else.
  So no test could work out that "the ammunition on board does not last the waves without the pad": it does last. **A design within the idea was tried on paper and given up:** hold a zone that pulls downward, on a level with scarce fuel, so that the fuel on board does not last the time without the pad. The sum does not hold either: a surface under the zone gives momentum back for nothing (a ship that falls out and lands or bounces is sent up again for a fraction of what hovering costs), so "the tank is not enough" could not be worked out from the level without forbidding every surface near the zone, the pad among them. What is missing is in question 1.
- **Gruvan was passed over** ("Knuffa asteroider in i en uppsamlare"). The mission format has no goal that sees a loose object in a zone: Deliver is for a cargo let go from the tether, and Reach and Hold are for the player. An event can see it (the trigger `zone` with an object) and end the mission won, but then the goal the player is shown would have to be of another type than what it says (a goal that never happens by itself, set reached by the event). That is not the format used as it is meant. Question 2.
- **Eskort was passed over, and not because it was shown to be impossible.** It needs a freighter that the mission protects, flown by the game's own pilot along a path, and its "left alone it is lost" could only be flown, not worked out: it hangs on how that pilot steers among asteroids. Of the two fallbacks the format carries as it is, Tjuven was taken, since what must not be enough there can be worked out from the level. This is a departure from the order given, and it is the builder's choice.
- **Flykten** was not needed.

### What a scripted pilot can now do

The scripts hold player 1's keys and fly by rules from the world, as in `0073`. New manoeuvres in `Flight`, each general:

- **`aim` and `bestShot`: aiming a shot that falls in gravity** (FX_R05.11). The heading from which a shot fired from a place, at the weapon's muzzle speed on top of the ship's velocity, passes nearest a target within its life: a sweep of headings, then a narrowing. The shot's flight is worked out from the pull the world has now (`WorldView.gravityAt`), a frame at a time; bodies are taken to stand still for the shot's life, and walls are not considered. **The world's own predicted path was tried first and is wrong for a shot:** it is a ship's path, and brakes whatever goes faster than the soft cap, as a ship is braked; a cannon shot leaves at 600 e/s and is not.
- **`turnFine`: the nose brought nearer than a held key leaves it,** by taps of one frame. A tap moves the Fighter's nose 0.6°, worked out from the tuning values; a held key cannot stop it nearer than about 0.7°, which is 11 e at 900 e.
- **`fireSecond`, `thrust`, `rounds`:** the second weapon's key, the engine's key held for a frame, and the rounds left.

And four helpers beside `Sling`, put together from them:

- **`FireStand`:** fly to a stand, stop, aim, fire while a shot fired now would hit, and come back when the recoil has carried the ship off.
- **`CurvedFire`:** stands in a body's shadow, near the shadow's edge, where the ship may fire and rests, and from which a shot's flight comes to the target; `FireStand` from there.
- **`Sights`:** whether a straight way crosses a wall; where the turrets that stand can fire; a way to a place that keeps out of their fire; a stand beside a turret's field of view.
- **`Glide`:** where no guard would see the engine burn, a run-up along a heading until the path the world predicts for the ship, with the engine off, ends in a zone without passing a wall, a body or a guard's sight; and then no key at all. This one does use `WorldView.predictPath`, which is the ship's own.

### Krökta skott (the idea table: "Slå ut ett torn som inte kan ses, genom att skjuta runt planeten")

- **Its level, Skuggsidan** (`levels/skuggsidan.json`, 4 200 by 3 000 e, the edge a wall): the heavy planet Blyklotet (radius 150, surface gravity 700, range 560); behind it, 300 e from its centre, the cannon turret Tornet (hull 60, sees all round), and beside that its radar mast (an anchored loose object, hull 30). Four zones that forbid fire cover everything but a pocket west of the planet, 2 050 e long, which lies inside the planet's shadow as seen from both, two degrees in from the shadow's edges.
- **Goals:** destroy the turret (required); destroy the mast (optional; it must be done first, since the mission is over when the turret falls, and its text says so). **The constraint** is the clock, 180 s. Three lives.
- **Events:** the first text; a text each time the ship comes into a jammed zone; a hint after 40 s; a text when the mast is gone; a text when the ship is lost.
- **Why gravity is needed.** The ship cannot leave the field, and wherever in it the cannon fires, the straight line to the turret and to the mast goes through the planet. A shot aimed 7° to 9° outside the straight line passes the planet's rim and is bent onto the target; the window is about 0.8° wide at 900 e. Outside the pocket the ship cannot fire, and the turret can.
- **The jamming is a zone that forbids fire** (`ZoneDef.noFire`), not something the turret does: the mission format has nothing that ties a zone to a turret. If the turret is destroyed the zones stay, and the mission is then over. Question 3.
- **A second turret was taken out of the design.** With two turrets side by side, a ship flown round them drew one turret's fire through the other: a turret's shots hurt another turret, and the main one could be destroyed without a shot bent. The mast is a thing that does not fire. Question 4.
- **No checkpoint:** the ship comes back where it started, in the pocket, some seconds from a stand. A ship at rest on the planet cannot lift (700 e/s² against the engine's 165); the clock ends the mission.

### Rivningen (the idea table: "Spräng en bas genom att få containrar att explodera i kedja")

- **Its level, Depån** (`levels/depan.json`, 6 400 by 3 600 e, a soft edge, nothing that pulls): a closed bunker of four walls, 1 200 by 800 e. Inside, in a row from the west wall: two barrels (strength 900), the reactor (strength 9 000) and the store (strength 2 500), all anchored. On the bunker's north-west corner, outside, the guard turret (hull 40), which sees 90° to the west and south-west.
- **Goals:** destroy the reactor and the store (required); stay in the match for 4 s after the reactor has gone (required, hidden until then); destroy the guard turret (optional). **The constraints** are three bombs, with no pad and no pickup to get more, and the clock, 150 s. Two lives.
- **Events:** the first text; a text when the turret is gone; the last goal shown, with a text, when the reactor goes; a hint after 50 s; a text when the ship is lost.
- **Why the chain is needed.** No shot passes a wall, and the bunker is closed. A bomb's blast sets an explosive off within 220 e (where its wave still has the impulse `explosive.waveTrigger`); the reactor, the store and the second barrel are all farther than that from anywhere a bomb can burst. Only the first barrel, 160 e inside the west wall's outer face, is within reach of a bomb that bursts on that wall. A pressure wave is not stopped by a wall (`Waves`), and each blast sets off the next: a barrel reaches 300 e and the next stands 220 e on; none reaches the one after the next.
- **Why the mission goes on after the reactor.** A mission is over the step its last required goal is reached, and the reactor's wave would then never arrive. With the last goal the wave does: 9 000 units of impulse falling to nothing at 4 500 e, hurting within 1 125 e. The scripted run is thrown from 240 to 660 e/s.
- **The turret** covers the way to the west wall, and can be fired at from the north, where it does not see. The script does that. A pilot who does not is fired at while it bombs.
- **No checkpoint:** a try is half a minute.

### Tjuven (the idea table: "Glid förbi vakterna utan motor")

- **Its level, Spärren** (`levels/sparren.json`, 4 200 by 3 150 e, the edge a wall): a wall from the south edge 1 800 e up; the planet Smygklotet east of its end (radius 195, surface gravity 800, range 1 125); the vault, a zone behind the wall's foot; and three guards, computer ships of the class `enemy-fighter` that guard a post each (a zone 120 e square), north of the planet, south-east of it and north-west of it.
- **Goals:** be in the vault (required); not be seen (required: the goal Unseen, with a sight of 600 e and an engine sight of 1 800 e, every guard counting); sling past the planet (optional). **The constraint** is the clock, 120 s. Three lives.
- **Events:** the first text; a text when the ship comes into the zone Hörhållet, which is drawn round the western guard 250 e before its engine sight begins; a hint after 45 s; a text when the ship is lost.
- **Why gravity is needed.** Where a guard would see the engine burn it cannot be used, and that is everywhere east of the wall, the gap north of it, and a wide sector west of the gap. A ship let go where the engine may burn flies straight unless something pulls; and from no such place is the straight line to any part of the vault open and out of the guards' sight. The planet bends a glide at about 200 e/s round the wall's end and down into the vault: the spread of headings that do it is 2.5° to 4° wide, by the builder's own sums.
- **The guards stand still.** A computer ship that guards a zone attacks a ship inside the zone and otherwise patrols, which away from every body's pull is to hover where it began. The posts lie outside the planet's range and far from the glide. The test asks that no guard left its post during the playthrough.
- **Three guards, not two.** With two, a strip of the planet's west side was hidden from both behind the planet itself, and there the engine could burn unseen, close to the surface. The third sees that side.
- **No checkpoint:** a try is half a minute. A glide that misses drifts where the engine may not be used; the edge is a wall, and the clock ends the mission.

### Stars

One star for winning; the two- and three-star limits below. The three-star limits are the scripted run's numbers with about a third to spare.

| Mission | Two stars | Three stars | The scripted run |
|---|---|---|---|
| Krökta skott | 60 s, damage 60 | 23 s, fuel 5, damage 10 | 15.4 s, fuel 3.2, no damage: three stars |
| Rivningen | 90 s, damage 60 | 45 s, fuel 15, damage 10 | 32.4 s, fuel 10.7, no damage: three stars |
| Tjuven | 75 s, damage 60 | 37 s, fuel 3.5, damage 10 | 26.9 s, fuel 2.4, no damage: three stars |

The script's time is a machine's: it finds the aim and the glide in one try. Question 5.

### The campaign

The three are listed after Budet in `campaigns/stjarnvagen.json`, each opened by the one before: Krökta skott, Rivningen, Tjuven. The other builder's four also start from Budet; the order of all eleven is set where the branches meet.

## Consequences

- **What the tests show** (`client-core`: `KroktaSkottTest`, `RivningenTest`, `TjuvenTest`, and the walks and the chaos run of `0073`, which took the three files up by themselves):
  - **Krökta skott:** won from the menu with three stars and the mast, every shot fired from where the straight line to both targets is cut by the planet; worked out on a grid of 10 e over the whole field that wherever the cannon fires, the straight line to each target passes the planet's middle nearer than its radius less two shot widths, and that the pocket is there and the ship starts in it; eight seconds of fire straight at the turret hurt neither target; a ship flown round the planet with the fire key held fires nowhere it has a free line, and the turret fires at it and hits; the clock ends an idle mission lost; a ship lost on the planet comes back and the script wins.
  - **Rivningen:** won from the menu with three stars, the turret, and one bomb of the three, the ship thrown faster than its engine flies and not hurt; worked out, from everywhere the ship can come (a flood over a grid of 20 e from where it starts), that no straight line to an explosive is free of walls and that no bomb bursts near enough to the reactor, the store or the second barrel, while the first barrel is within a bomb's reach; that each link sets off the next by the strengths and the tuning values, and that neither barrel reaches past its neighbour; the links go off in order, each when the wave before has had the time to arrive, within a tenth of a second; the script is never fired at; the cannon and all three bombs at the wall nearest the reactor leave everything standing, and the clock then ends the mission lost; flown straight in from the start, the ship is fired at and hit.
  - **Tjuven:** won from the menu with three stars and the sling, the engine never on where a guard would see it, the path turned by more than 100° with the engine off, and no guard off its post; worked out on a grid of 30 e, with each guard anywhere on its post, that from no place where the engine may burn is a straight glide to any of 25 places in the vault open and unseen, that the engine is seen everywhere in the vault and a glider nowhere in it; a glide straight for the vault ends on the wall; the engine held on toward the gap loses the mission at the edge of the first guard's engine sight; the clock ends an idle mission lost; after a glide that misses the script takes the next try and wins, and two such runs end in the same state sum at the same step.
- **The chaos run** (`ShippedMissionChaosTest`, `0073`) found no lock in the three. After 20 s of chaos the script won 3 of 3 runs of Krökta skott, 2 of 3 of Rivningen and 2 of 3 of Tjuven. After 60 s: 8, 60 and 3 of 100. Every other run ended lost by the mission's own rules. In Krökta skott the chaos flies the ship into the turret's sight or onto the planet until its lives are gone; in Tjuven random thrust is seen, as random thrust burns Snålskjuts' fuel. The counts were taken with a counting copy of the chaos run's own play, not committed.
- **A fault found on the way, in the script and not in a mission:** the first glide planner looked through every place again whenever it found none, which made a mission that cannot be won (a planted fault) take minutes to lose. It now looks at six places at a time and waits ten seconds between.
- **FX_R09.16 stays in progress:** seven of eleven missions are there with this part. Whether files written by a builder and saved in the editor's form are "built in its own editor" is `0073`'s question 1, still open.
- **`quick`:** the three test classes took about 3, 7 and 5 s on the builder's machine, most of it spent reading and checking the game's files anew for every match: `MissionRun.shipped()` did that on each call, and its cost grows with every mission shipped. The tests of the shipped missions now read the shipped data once in a run. With that the three classes take about a second each, the four of `0073` are faster than they were, and the tests of `client-core` together take 37 s where they took 53 s before this part (sums of the test classes' own times, on a machine other builds were loading).
- **Not shown by a test, and not to be judged by the builder:** whether the missions are fun, fair or too hard for a person; whether a person finds the aim in Krökta skott or the glide in Tjuven, which the script finds by working them out; whether the star limits are fair; how the levels, the jammed zones and the guards' posts look; sound. The texts are 125 characters or fewer by count; they were not looked at on the display, and the probe images were not made again.

## Questions for the customer

1. **Ammunition that runs out.** The cannon runs on energy that comes back by itself; the only rounds are bombs, which push more than they hurt; a pad fills up bombs only. Vakten, and FX_R03.06's "fires only while the rounds last", then have little to bite on. Shall a weapon that destroys ships take rounds, or a level be able to limit the energy, so that a pad matters in a fight?
2. **A goal for an object brought to a zone.** Deliver sees a cargo let go from the tether. Gruvan needs "this loose object is in that zone". Shall Deliver count any named object that comes to rest in the zone, or the format get a goal for it?
3. **The jammed zones of Krökta skott** are zones that forbid fire, laid where the turret sees. Is that fiction good enough, or shall a turret be able to jam what it sees?
4. **A turret's shots destroy another turret.** Found while building: a ship can draw one turret's fire through another. Is that wanted?
5. **The star limits are a machine's.** Three stars in Krökta skott asks for 23 s; the script needs 15 s because it works the aim out. Shall the limits be set from a person's play instead, at the play test?
6. **The predicted path is 6 s long** (`assist.pathSeconds`); Tjuven's glide is about 20 s from where the engine must be let go. The player cannot see where the glide ends when it is committed to. Shall a mission or a level be able to ask for a longer path, or is finding it by trying the point?
7. **Pressure waves go through walls.** Rivningen is built on it: in the simulation a wave's front pushes, hurts and sets off whatever lies within its radius, with a wall between or not (`Waves`). No requirement and no decision note says so in words (FX_R14.02 speaks of what the front passes). Is that the physics wanted, or shall a wall shelter what is behind it? If walls come to shelter, Rivningen must be built anew.
8. **What the guards see is not on the display.** Tjuven draws a zone a little outside the western guard's engine sight and tells of it; the real limits are in the mission's goal. Shall the display show a guard's sight?
9. **Survive counts a ship that is lost and has a life left** (`0067`: "still in the match"). In Rivningen a ship destroyed by the reactor's wave with a life to spare still wins. Is that right for "get clear of the wave"?
10. **Either rule set** (`0073`'s question 4): under Klassisk walls kill and there is no predicted path, which makes Tjuven and the field's edge in Krökta skott much harder. Still open.
11. **The names:** the levels Skuggsidan, Depån and Spärren; the planets Blyklotet and Smygklotet; Tornet, Radarmasten, Vakttornet, Reaktorn, Förrådet, Valvet, Hörhållet.

## Planted faults

Each fault was planted alone in a shipped file, as text, so that the file kept its form; the mission's test class, `ShippedMissionsTest` and `ShippedMissionChaosTest` (its three quick seeds) were run with their results cleared; and the file was put back. A fault counts as caught only when a test failed. Every fault was planted twice: while its mission was built, and again when the scripts and the tests were as they are committed; the tests that failed were the same both times.

| Fault planted | Caught by |
|---|---|
| K1 the turret takes more hits than the clock gives time for (hull 100 000) | `KroktaSkottTest` (2 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| K2 a jammed zone does not jam (the north one) | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`, `whereTheTurretSeesTheShipItCannotFireAndTheTurretDoes`) |
| K3 Krökta skott has no clock | `KroktaSkottTest` (`theMissionEndsWhenItsTimeIsUpAndAShipLostComesBackInTheShadow`) |
| K4 the planet hardly pulls (surface gravity 5): shots do not bend | `KroktaSkottTest` (2 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |
| K5 the turret stands beside the planet's shadow | `KroktaSkottTest` (4 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |
| K6 a soft edge, beyond which nothing is jammed | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`) |
| K7 a smaller planet (radius 110), which hides less | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`, `whereTheTurretSeesTheShipItCannotFireAndTheTurretDoes`) |
| K8 the mast cannot be destroyed (hull 0) | the mission format, which refuses a goal to destroy what cannot be: the game does not start, and 8 of the 9 tests fail |
| R1 the second barrel stands out of the first one's reach | `RivningenTest` (3 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |
| R2 the reactor stands by the north wall, within a bomb's reach from outside | `RivningenTest` (4 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |
| R3 Rivningen has no clock | `RivningenTest` (`cannonAndBombsStraightAtTheBunkerLeaveItStandingAndTheClockEndsTheMission`) |
| R4 the first barrel stands too deep for a bomb on the wall | `RivningenTest` (3 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |
| R5 the reactor's blast is a barrel's (strength 900) | `RivningenTest` (`rivningenIsWonFromTheMenuByOneBombAndAChainOfExplosions`: the ship is not thrown) |
| R6 a gap in the bunker's east wall | `RivningenTest` (`noShotAndNoBombReachesTheReactorFromOutsideAndTheChainDoes`) |
| R7 the guard turret sees all round | `RivningenTest` (3 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |
| R8 the barrels are weak (strength 320): a barrel's wave does not set off the next | `RivningenTest` (3 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |
| R9 the mission is won when the bunker goes, with no wave to get clear of | `RivningenTest` (`rivningenIsWonFromTheMenuByOneBombAndAChainOfExplosions`) |
| T1 the planet hardly pulls (surface gravity 80): no glide is bent into the vault | `TjuvenTest` (2 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |
| T2 the wall is short (its end at y 600): a straight glide passes it | `TjuvenTest` (`noStraightGlideReachesTheVaultFromAnywhereTheEngineMayBurn`; and the playthrough, whose glide no longer rounds the planet) |
| T3 Tjuven has no clock | `TjuvenTest` (`aGlideThatMissesIsNoLockAndTheGuardsFlyTheSameEveryTime`); `ShippedMissionChaosTest` (lost without a clock and with lives left) |
| T4 the guards hear an engine no farther than they see a ship (engine sight 600) | `TjuvenTest` (3 tests) |
| T5 being heard costs nothing (the goal Unseen is optional) | `TjuvenTest` (`noStraightGlideReachesTheVaultFromAnywhereTheEngineMayBurn`, `anEngineBurntWhereAGuardHearsItLosesTheMissionAtOnce`) |
| T6 the west guard stands far off in the west: the planet's west side is unwatched | `TjuvenTest` (3 tests); `ShippedMissionsTest` (the playthrough) |
| T7 a soft edge, which a ship can pass | `TjuvenTest` (`noStraightGlideReachesTheVaultFromAnywhereTheEngineMayBurn`); `ShippedMissionChaosTest` |
| T8 the guards see a gliding ship as far as they hear an engine (sight 1 800): no glide gets by | `TjuvenTest` (3 tests); `ShippedMissionChaosTest`; `ShippedMissionsTest` (the playthrough) |

**The count.** 25 faults were planted, and every one was caught; no test had to be made stronger after a fault. K1, K4, R1, R4, R8, T1 and T8 are the "goal that can no longer be reached" kind; K2, K5, K6, K7, R2, R6, T2, T4, T6 and T7 the "reached without what the mission is there to show" kind, each caught by the test that works it out from the level; K3, R3 and T3 take the clock away; K4, R5, R8, R9, T1 and T5 switch off the thing the mission shows. **The quick chaos run does not catch a missing clock by itself** in Krökta skott and Rivningen (its three seeds end otherwise); each mission's own test does. T5 was planted a second time: the first time a file of the script was being changed while the tests were built, and nothing ran.

**Three holes were found while the missions were built, by the tests that work the level out, and closed in the levels:** a second turret in Krökta skott that could be made to shoot the first (a mast took its place); a strip by Smygklotet's west side hidden from two guards behind the planet, where the engine could burn unseen (a third guard sees it); and the east end of Tjuven's vault, which lay within a guard's sight when the guard stood at the near corner of its post (the vault was made 75 e narrower). No fault was planted in the simulation: this part changes none of it.

## Addendum 2026-12-03: merged with the four of `0075`; the campaign's order

This part and `0075` were built side by side, each opening its first mission after Budet. At the merge the campaign Stjärnvägen holds the tutorial and ten missions, each opened by the one before, in this order: Övningen, Slungan, Snålskjuts, Budet, Bogseringen, Krökta skott, Samlaren, Rivningen, Bärgning, Tjuven, Kometen. The order alternates the tether missions of `0075` with this note's, each builder's own rising order kept. It is the merger's choice, made without playing them: whether the difficulty rises for a person is a question for the mission review at the W7 gate and for the customer's playtest.

`ShippedMissionsTest.theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByTheOneBefore` now also asks for at least ten missions after the tutorial. FX_R09.16 stays in progress: "byggda i den egna editorn" is `0073`'s question 1, and the missions have not been through the mission review.

The scripted pilot's helper `Flight` holds the manoeuvres of both parts and the brake of the tutorial's third step.

## Addendum 2026-12-03: after the mission review

The mission review at the W7 gate (`docs/waves/W7/banor.md`) and what was done about it are in `docs/adr/0077-the-missions-after-the-mission-review.md`. Where this note and `0077` differ, `0077` holds. What no longer holds above:

- **The planet of Krökta skott's level is Svartklotet.** Two planets were called Blyklotet (the playtest protocol's P14); Bogseringen's keeps the name.
- **Krökta skott.** The turret has a damaging zone round it, which takes a ship before it comes there (the review's H4: the turret was rammed down). The mast stands west of the turret, between it and the planet, not beside it: the turret's own shots were drawn through it. A ship at rest on the planet does not wait for the clock: the ground takes it. The mission's ship has the brake, not the afterburner, and the scripted run is 31.9 s, not 15.4 s.
- **Rivningen.** The reactor's strength is 16 000, not 9 000: its wave destroys a ship still by the wall. The last goal lasts six seconds, not four, and a ship lost after the reactor has gone loses the mission (question 9 above is answered in data, until the customer says otherwise). The optional goal for the turret is failed when the reactor goes while the turret stands. The scripted pilot flees on the afterburner. The briefing names the bomb's key.
- **Tjuven.** No weapon fires on the level (the review's H2: the guards were shot). The planet's ground takes a ship that comes to rest on it.
- **The table "Stars", the clocks and the scripted runs** are in `0077`'s table.
- **The campaign's order** in the addendum above is replaced by `0077`'s: two branches after Budet. The walk's test is `ShippedMissionsTest.theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByOneBeforeIt`.
- **The chaos run's counts** (8, 60 and 3 of 100) were of every win, the harness's own among them: the telemetry review found that 4 of Krökta skott's 8 and 40 of Rivningen's 60 were won during the chaos. `0077` has the counts of the script's own wins on the files as they are.
- **The planted faults** of the table above were planted again on the changed files; `0077` has the table.
