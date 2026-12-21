# 0077 The missions after the mission review

**Status:** in force. 2026-12-03. Wave W7, part C: the shipped tutorial and the ten campaign missions, changed after the mission review at the W7 gate (`docs/waves/W7/banor.md`), the playtest protocol's findings P1, P7 and P14 (`docs/waves/W7/spelprov.md`, section 13) and the telemetry and physics reviews' findings passed on by the coordinator. It adds to `0073`, `0075` and `0076`, whose tables it corrects by addenda that point here. No `api` package, no file format, no code of the game and nothing in the simulation changes: mission files, level files, the campaign file, the scripted pilots, the tests, and one line of `client-core`'s build file for the chaos run's report. Written in English at the customer's request.

## Context

The mission review won five of the ten campaign missions by a shortcut that leaves out what the mission is there to show (its obstacles H1 to H5), and found ten defects (B1 to B10) and twelve notes. Its probes were temporary and are not in the repository; its report gives each probe's rule and numbers.

The rule for this part:

- **Every obstacle is first a test.** The reviewer's shortcut is written as a permanent test that plays it with player 1's keys through the game's own mapper of keys (`MissionRun.Match`, `Flight`) and expects the mission not to be won that way. It is run and seen to fail, the shortcut winning, before the mission is changed.
- **The missions are fixed as data,** in the form the editor saves; the walk in `ShippedMissionsTest` checks that byte for byte.
- **The same family of shortcuts is then tried against every mission:** recoil as an engine, a blast as a push, ramming, shooting the thing instead of flying the manoeuvre, the equipment where the mission's sum assumes the engine, a life lost on purpose, the way round outside the pull.
- **FX_R09.16 stays in progress.** "Built in its own editor" is still `0073`'s first question, and whether the missions are fun, fair and of the right difficulty is the playtest's.

## Decisions

### What a shot, a blast and a wreck do, and what the missions now do about it

Three rules of the simulation make most of the shortcuts. They are not changed here; whether they should be is among the questions.

- **A shot's recoil is not the engine.** It burns no fuel, costs energy that comes back by itself, and is not held by the limit on the engine's push (the soft cap plus the escape speed where the ship is, FX_R04.15). In open space, speed above the soft cap falls back with a time constant of three seconds, so the cannon alone holds a ship some 30 e/s above the cap. Within a body's range nothing falls back: there the cannon is an engine of 10 e/s² without a limit.
- **A bomb's blast pushes a ship** by up to 190 e/s, and that is not the engine's push either.
- **A ship that is destroyed throws shrapnel** on along its own way, which hurts what it meets.

Against them the missions use what the level format has: **a zone that forbids fire** (`ZoneDef.noFire`; no weapon of a ship inside it fires, the bomb neither), **the rounds the mission's ship starts with**, and **a zone that damages** (ships only). A zone over a whole level with a soft edge reaches 1 200 e beyond the field on every side: at the fastest anything flies, the hard cap of 1 500 e/s, a ship comes 1 061 e beyond a soft edge before the edge's pull has turned it.

### H1 Snålskjuts: the cannon's recoil

- **The shortcut, as a test** (`SnalskjutsTest.theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`): all the fuel allowed burnt straight for the lane and then the nose against the flight with the fire key held; and no fuel at all, the fire key held from the start.
- **Before:** won in 13.5 s with three stars, 48 shots, 470 e/s; and won in 73.0 s with two stars, 300 shots and 0.00 fuel burnt. (The reviewer's own pilot: 13.3 s and 57.8 s.)
- **What was done:** a no-fire zone over the whole of `levels/jatten.json` and 1 200 e beyond its edges (`vapenlåset`). The briefing says that the weapons are locked. The ship keeps its bombs: the zone forbids them too.
- **After:** no shot is fired in either run, and neither is won.

### H5 Slungan and the tutorial's last step: a bomb's blast, and recoil

- **The shortcut, as tests.**
  - `SlunganTest.aBombsBlastBehindTheShipIsNoMoonTheGateIsNotPassedOnIt`: with the moon on the far side of its planet, from rest 800 e before the gate, a bomb let go at 100 or 120 e/s with the nose 4°, 6° or 8° off the line, passed at full thrust, its blast behind the ship.
  - `SlunganTest.neitherTheCannonsRecoilNorTheAfterburnerTakesTheShipThroughTheGateWithTheMoonAway`: recoil all the way from the engine's top speed, and the afterburner pressed anew for burst after burst.
  - `OvningenTest.theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast`: the same two at the tutorial's gate, from the step's own start and from the hall in the west.
- **Before, Slungan:** six of six runs with a bomb won, at 553 to 580 e/s for the 540 asked. (The reviewer won three of sixteen with the nose kept off the line; with the nose turned for the bomb only, it is no narrow thing.) Recoil alone comes through at less than 510 e/s, and the afterburner at the engine's 450: those two tests passed from the start, and are kept.
- **Before, the tutorial:** a bomb before the gate made the step at 561 to 583 e/s for the 500 asked; a bomb let go in the hall, 7 600 e away, with the engine off from the blast on, at 545 to 551 e/s, since what a blast gives is kept through both bodies' ranges; recoil from the hall through both ranges at 529 e/s. Recoil from the step's own start came to 491 to 497 e/s.
- **What was done:** Slungan's ship and the tutorial's start with no bombs (`"rounds" : [ 0, 0 ]`). The tutorial's level has a no-fire zone from the fifth step's planet eastward (`vapenlåset`, from x 3 900), so the cannon fires only in the hall, where the first step needs it.
- **After:** no bomb is let go; in the tutorial no shot is fired within a body's range, and the step is not made.

### H2 Tjuven: the guards shot

- **The shortcut, as a test** (`TjuvenTest.theGuardsAreNotShotFromWhereTheyNeitherSeeNorHearSoThatTheEngineCouldBeUsedFreely`): a run-up along the north edge, the engine let go before the western guard hears it, a glide with the fire key held at the western and the northern guard, the same along the east edge for the third, and then into the vault with the engine.
- **Before:** won at 60.9 s with two stars, three guards shot with 124 shots, the goal not to be heard reached. (The reviewer: 38.6 s.)
- **What was done:** a no-fire zone over the whole of `levels/sparren.json`. It also takes away steering a glide by recoil.
- **After:** no shot is fired, every guard stands, and the glide with the fire key held goes on into the first guard's sight, which loses the mission.
- The guards cannot fire either. A ship that a guard would fire at is within its sight, and the mission is then lost already.

### H3 Bärgning: the capsules never fell

- **The shortcut, as a test** (`BargningTest.aCapsuleShotOutOfTheLinersZoneFromOutsideSendsThemAllIntoTheStarsPull`): round the liner's zone, three single shots west along the liner, the capsule that drifts out of the zone hooked from outside it and taken to the sick bay, and then the mission's own script.
- **Before:** won at 168.5 s with one star; the event that sends the capsules out never happened, and no capsule was ever nearer the star than 2 806 e, 300 e outside its pull. (The reviewer: 113.8 s.)
- **What was done:** the capsules are sent into the pull when the ship comes to the liner **or when a capsule leaves the liner's zone**, whichever comes first, and once: a flag (`ute`) takes the place of the counter in the condition. A capsule cannot come to the sick bay without leaving the liner's zone.
- **After:** the capsule that drifts out sends all three into the pull before any is brought in, and the star's order and times count.
- **A clock was not added** (the reviewer's third trigger, "a time, say 25 s"). With one, the capsules fall from the 25th second whatever the player does, the first is lost after 61 s, and the mission can never be won after the chaos run's 60 s: `0075`'s reason for sending them out on arrival.

### H4 Krökta skott: the turret rammed

- **The shortcut, as a test** (`KroktaSkottTest.theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere`): over the planet's rim, 165 to 215 e from its middle, above and below, and then straight at the turret at 450 or 600 e/s, every life of the three; 24 runs.
- **Before:** two of 24 runs won without a shot, one at 4.1 s on the first life. (The reviewer: 9 of 44 with steps of 5 e.)
- **What was done:** a damaging zone round the turret and its mast (`närförsvaret`, sixteen corners 260 e from the turret, 3 000 points a second): a ship at the fastest it can come there is lost before it has come half the way in. A text tells of it when a ship comes into the zone.
- **After:** none of the 24 runs is won, and every ship is lost on the way in.
- **What is left: the wreck's shrapnel.** A wreck's ten pieces fly on along its way, evenly spread, and from where they are thrown, 200 e or more from the turret, the builder's sum is that at most one of them meets it. A piece did about 10 points. In the 24 runs, when measured, the turret's hull of 60 was at its least 42 after three wrecks. The test asks that it stays above half. A mission cannot be won on wrecks: three lives are three wrecks, and the third ends it.
- **Found on the way, and closed: the turret shot its own mast.** A turret's shots hurt what stands in their way (`0076`'s question 4). A ship that stood beyond the mast as the turret sees it had the mast shot down in eight seconds, unhurt itself, and the optional goal with it. The mast now stands where every line from the turret that touches it ends on the planet (`KroktaSkottTest.theTurretsOwnFireIsNotDrawnThroughItsMastByAShipThatStandsBehindIt`: worked out from the level, and flown at three places round the turret).

### B1 and B9, and the telemetry's D1: the stranded ship and the dry ship

A ship that cannot lift, or has an empty tank, is not brought back in a mission (`0073`'s question 6, which stays the customer's). In data:

- **The ground of a body that holds a ship down takes the ship.** Svartklotet (Krökta skott), Smygklotet (Tjuven) and Jätten (Snålskjuts) each have a damaging zone on their ground, sixteen corners a few e above it, 60 points a second, as Samlaren's atmosphere has. A ship that comes to rest there is lost in under three seconds and comes back, or, with one life, the mission ends.
  - `KroktaSkottTest.aShipThatComesToRestOnThePlanetIsLostAndComesBackAndDoesNotStandThereToTheClock` flies the reviewer's probe from three heights. Before: the ship stood from 9 s to the clock at 180 s.
  - `ShippedMissionsTest.theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere` works it out for every body of every mission: where the pull at the ground is more than the mission's ship can lift against (the afterburner's burst counted for a ship that carries it), a star's heat or a damaging zone takes a landed ship all the way round. It holds for five bodies, which it lists.
- **Slungan's moon cannot have such a zone:** it moves, and a zone does not. The mission's ship lifts from it on the afterburner (330 e/s² against the moon's 260), and Slungan's fuel no longer runs out, so that it always can. The same test asks that.
- **Slungan's fuel does not run out** (`levels/manporten.json`, `"fuel" : "unlimited"`). The telemetry found the tank empty in 86 of 98 runs after 60 s of chaos, and 54 of 100 runs then drifting dry to the clock, 223 s at the median: a burst of the afterburner burns a fifth of the tank a second, on the key the tutorial taught as the brake, in the first mission after the tutorial. A pad was weighed and not built: a dry ship cannot fly to it. Fuel that does not run out is not counted, so Slungan's third star no longer limits fuel.
- **Krökta skott's ship has the brake,** not the afterburner. The afterburner had no use there (nothing lifts from Svartklotet), and the brake helps a ship stand still where it aims from. The tank was empty in 9 of 12 runs handed to the script; now in none of 85.
- **Tjuven and Rivningen keep the afterburner.** Rivningen now needs it (below). In Tjuven it has no use but to be heard; taking it away, and fuel that does not run out, were both tried and both left, because the glide's script then no longer found its glide: it is tuned to the ship's mass to within the weight of the equipment. That is a weakness of the script, said here and not mended.
- **The clocks are shorter:** 2.5 to 4.5 times the scripted run, where they were 3 to 11 times. The table below has them.
- **Slungan's moon first passes the gate at 45 s,** not 22 s (its phase is 130°, not 250°), and again at 115 s, both within the clock of 125 s. The third star, 61 s, no longer asks the player to start the run ten seconds into the mission.
- **The chaos run has a rule for a stranded ship** (below). On the final files it found none, and it is a weak eye for this: see "Planted faults".

### B2 Samlaren: won by a ship the giant took

- **The shortcut, as a test** (`SamlarenTest.aShipTakenByTheGiantWithTheCrystalsOnBoardIsNoWayHomeTheMissionIsLost`): the script's orbit until the ship holds six crystals, and then the brake's key and nothing else.
- **Before:** the ship sank, was lost, came back at the base with the crystals, and the mission was won at 30.2 s with one star and two lives left, sooner than the scripted run and without the way out of the ring.
- **What was done:** a counter (`ombord`) counts what has been taken since the ship was last at the base. **A ship lost with crystals on board loses the mission; an empty one costs a life.** The briefing and the text for a lost ship say so.
- **After:** lost. `SamlarenTest.anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock` flies the other cases: an empty ship lost and the mission then won; three crystals on board and the mission lost with lives left; two crystals brought home, and the ship then lost empty, which costs a life only.
- One life was the other way. It would also end the mission for a ship lost on the way in, with nothing taken.

### B3 Rivningen: "get clear of the wave" asked nothing

- **The shortcut, as a test** (`RivningenTest.aShipThatStaysByTheWallIsTakenByTheReactorsWaveAndThatLosesTheMission`): the script as far as its bomb, and then toward the wall, 160 e from it; and, a second time, staying where the bomb was let go.
- **Before:** won both times with two stars, 54 and 48 points of damage, the goal reached.
- **What was done:**
  - the reactor's blast is stronger (strength 16 000, was 9 000): by the tuning's values its wave destroys a fighter within some 1 060 e of it and hurts within 2 000 e, so a ship that is still where it bombed from, 820 e away, is lost;
  - a flag is set when the reactor goes, and a ship lost from then on ends the mission lost, with a life left or not;
  - the goal lasts six seconds, not four, so that the wave has the time to come to a ship that flew.
- **After:** both ships are destroyed, and the mission is lost.
- **The script now flees on the afterburner,** as the briefing tells the player to: flown with the engine alone, as before, it was caught by the stronger wave and took 69 points of damage. A pilot who turns and flies on the engine alone lives and wins with fewer stars; one who stays is lost.
- **Found on the way, and closed: the reactor's wave won the optional goal.** A wave hurts a turret as it hurts a ship, and the guard turret stands 740 e from the reactor. A pilot who bombed from beside what the turret sees, and never fired at it, had the goal for the turret reached by the reactor's blast (won at 39.3 s). The goal is now failed when the reactor goes while the turret stands, and its text says "innan reaktorn går" (`RivningenTest.theReactorsWaveDoesNotWinTheOptionalGoalForAPilotWhoLeftTheGuardTurretStanding`).

### B4 Budet: the way round outside the pull

- **The shortcut, as a test** (`BudetTest.theWayRoundOutsideThePlanetsPullIsClosedTheBoxIsCarriedWhereThePlanetPullsAtIt`): hooked as the script hooks it, and then by way of the field's north side, and its south.
- **Before:** won by the north side in 51.9 s with three stars and the most pull on the box 0.00 e/s²; by the south side with one star.
- **What was done:** two damaging zones, `norra strålbältet` and `södra strålbältet`, 1 000 e wide and 100 points a second, from 900 e north and south of the planet's middle to 1 200 e beyond the field's edges. The briefing tells of them, and a text when a ship comes into one.
- **After:** the ship is lost in the belt before it is round the planet. The test also works out, from the level, that wherever a ship can cross from the one side of the planet to the other outside the belts, the planet pulls at it by more than a twentieth of what the engine gives with the box in tow.

### B5 Bogseringen: the pull where the wreck is hooked

- **The measurement, as a test** (`BogseringenTest.bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`): the pull on the wreck where the script hooks it must be more than 15 % of what the engine gives in tow.
- **Before:** hooked at 14.8 s where the planet pulls at the wreck with 2.26 e/s², at the most 2.48 while in tow, of the 50.8 e/s² the engine gives in tow.
- **What was done:** the planet's pull falls off more slowly (`"falloff" : 1.5`, was 2). At the ground it is as it was, 110 e/s², so the ship alone still lifts.
- **After:** hooked at 14.8 s where the pull is 8.24 e/s², at the most 9.71 in tow: 16 to 19 %.
- **What it costs:** the wreck falls faster. Left alone it passes the line where the tow cannot hold after 24 s (36 s before). And it holds for the pilot who goes at once: a wreck that has struck is put back where it started, 2 150 e out, where the pull at rest is about 3 e/s².
- **A bomb as a tow was tried** (`BogseringenTest.theWreckIsNotBlownToTheYardByTwoBombsAsFlownHere`): two bombs let go at the wreck from the side away from the yard. As flown it does not work: the wreck is lost over the field's edge and put back. The test is kept so that a change that makes it work is seen. Nothing in the level forbids it.

### B6 The tutorial's fifth step

- **The text** was "Sikta bredvid planeten, så böjer den banan", and a ship that did that and coasted made the lap in 1 flight of the reviewer's 24.
- **It is now** "Håll farten under 100 och styr runt med korta gaspådrag."
- **The test** (`OvningenTest.theOrbitStepsHintWorksWhenFollowedAndCoastingAloneAsTheOldHintSaidDoesNot`) reads the text, and flies a pilot that does what it says: the brake's key above 100 e/s; otherwise the nose toward what is lacking of a velocity along the way round, of 50, 70 or 90 e/s, leaning outward when nearer the planet than 400, 600, 800 or 1 000 e and inward when farther; the engine in bursts of a sixth of a second with a third between. Both ways round: 24 flights, and all 24 make the lap. The old hint's pilot is flown for the contrast, and makes the lap in fewer than a quarter of its 24.
- A person's "short bursts" are not this pilot's. That a beginner makes the step is the wave's human check.

### B7, P7 and P1: the keys

- **The tutorial's steps name their keys:** the first the arrows and the full stop, the second the Up arrow, the third the comma and the Down arrow. The briefing says that the steps name player 1's keys as they are unless changed, names the map's key (N) and the faint line from the ship that shows where it is going, and says that the weapons work only in the hall.
- **P1:** the briefing says `nedåtpil vänder nosen bakåt, mot färden`.
- **The bomb's key** is named in Rivningen's briefing and in two of its texts (`minus`), with the reservation the cargo missions use ("om tangenterna inte är ändrade").
- **What the comma key is** is said in each briefing where it matters: the afterburner in Slungan ("där övningen hade bromsen"), Rivningen and Tjuven; the brake beside Enter in Budet, Bogseringen, Bärgning and Kometen, in Krökta skott, and in Samlaren, where the briefing says that braking at the ring sinks the ship.
- **The map** is named in Slungan, Snålskjuts, Tjuven and Kometen; **the line from the ship** in Snålskjuts and Tjuven.
- Every text is 125 characters or fewer. The board still cannot name the keys a player has bound (`0073`'s question 3).

### P14 and the notes

- **P14:** the planet of Krökta skott's level is **Svartklotet**. Blyklotet is Bogseringen's.
- **N9:** Snålskjuts starts the ship with its nose south, the way of the first push.
- **N10:** Kristallringen's `gravityRole` is `resource`, as its description says.
- **N8:** `0073` is corrected by an addendum: a ship does land on a body that pulls harder than its engine, and one on Slungan's moon lifts on the afterburner.
- **N11, a thing put back inside a body:** the simulation's rule for it is changed by another part on `w7` (an object is no longer put back while a body lies over its place); nothing was done here and no test was added.
- **Slungan's texts and the moon's motion.** The physics review measured 650.7 e/s past the moon in orbit against 639.3 past the same moon held still: the speed is the engine's, let through by the pull (FX_R04.15), and the moon's own motion adds little. The briefing now says "nära en tung kropp, i dess drag, ger motorn mer", the summary "I Månens drag orkade den mer", and the level's description that the moon's own speed "ger lite till".

### B8 The campaign's order

The reviewer's proposal is taken: **Övningen, Slungan, Snålskjuts, Budet, and then two branches from Budet: Bogseringen, Kometen, Bärgning, Samlaren; and Rivningen, Krökta skott, Tjuven.** The file lists the first branch and then the second, which is the order the menu offers them in.

- **Why:** the shipped chain put Krökta skott, whose aim is 0.65° wide by the reviewer's measurement, fifth, with no way round it. In two branches no mission stands between a player and all the rest, and each branch rises by the reviewer's estimate. No probe of this part says otherwise; whether it rises for a person is the playtest's.
- **How the game shows a branch.** The setup's lines name, for a locked mission, the missions still to win before it opens (`campaign.locked`: "låst: vinn först Budet"), whichever line they stand on, and the mission's own row says "(låst)". So a branch is told rightly by what the game has. `ShippedMissionsTest.theGameKeepsEachBranchOfTheShippedCampaignShutUntilItsOwnOpenerIsWon` plays it through the menu: with Budet not won both branches are shut; Budet opens the first mission of each and no more; Rivningen opens Krökta skott and nothing of the other branch. It reads the mission's row and the start row, not the campaign's lines, which another part is changing.
- **The walk** is now `theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByOneBeforeIt`: the tutorial first and open; every other mission opened by exactly one mission listed before it, so every mission is reached from the tutorial; at least ten after the tutorial; and the campaign branches after Budet and nowhere else.

### The chaos run counts the script's own wins (the telemetry's D2)

`ShippedMissionChaosTest` credited the script with wins made during the chaos by the harness's own explosions: in Rivningen 40 of 60.

- **A win counts as the script's only when the mission was still going on when the script took over,** and "won at least once" is asserted on that count.
- **A ship held down fails the run,** with its seed: landed for more than eight seconds, with fuel in its tank, on a body that pulls harder there than the ship can lift against. An empty tank is counted and not failed: it is a dead engine anywhere, and no data mends it.
- **A short push and a long one.** The slow run plays 40 seeds of 5 s of chaos and 100 of 60 s. After the short push the script must win every mission but the one that limits the fuel. After the long one, a mission in which the engine must not be heard is an exception too: random thrust is seen, which is an end by the mission's own rule, as random thrust burns Snålskjuts' fuel.
- **The counts are written to `client-core/build/chaos/uppdrag.md`** by the slow run (the property `fysix.chaos.report`, set in `client-core/build.gradle.kts`): for each mission, the runs over during the chaos and how, the runs handed to the script, how many of those had an empty tank, the runs the script won, the runs lost after and how, and the median wait for the clock.

## The missions as they are now

Goals in brackets are optional. Every scripted run earns three stars and every optional goal; `ShippedMissionsTest.everyShippedMissionHasAScriptThatPlaysItThrough` asks that, and at least a quarter to spare on the third star's time and fuel.

| Mission | Goals | Clock, lives, equipment | Two stars | Three stars | The scripted run |
|---|---|---|---|---|---|
| Övningen | the six steps | none, 99, brake; no bombs | 300 s, damage 100 | 120 s, damage 30 | 72.0 s, no damage |
| Slungan | the gate at 540 e/s; [a sling past the moon] | 125 s, 3, afterburner; no bombs; fuel that does not run out | 120 s, damage 60 | 61 s, damage 10 | 45.8 s, no damage |
| Snålskjuts | the lane at 450 e/s on 2.5 fuel; [round the giant] | 90 s, 1, brake; no weapon fires | 80 s, damage 50 | 45 s, damage 20 | 34.2 s, fuel 2.4, no damage |
| Budet | the box left with at most 60 damage; [with at most 5] | 130 s, 3, brake | 100 s, damage 60 | 55 s, fuel 9, damage 10 | 40.5 s, fuel 6.5, no damage |
| Bogseringen | the wreck left in the yard; [never struck, not hurt] | 130 s, 3, brake | 100 s, damage 60 | 44 s, fuel 21, damage 10 | 32.5 s, fuel 15.8, no damage |
| Kometen | landed on the comet; the probe left at the drop; [landed within 40 s] | 180 s, 3, brake | 150 s, damage 60 | 62 s, fuel 19, damage 10 | 44.4 s, fuel 13.6, no damage |
| Bärgning | three capsules left in the sick bay; [none hurt] | 150 s, 3, brake | 130 s, damage 80 | 82 s, fuel 41, damage 20 | 58.7 s, fuel 29.5, no damage |
| Samlaren | six crystals home, and no ship lost with crystals on board; [a lap round the giant] | 150 s, 3, brake | 120 s, damage 60 | 54 s, fuel 12, damage 10 | 38.8 s, fuel 8.0, no damage |
| Rivningen | the reactor and the store destroyed; no ship lost for six seconds after the reactor; [the turret before the reactor] | 110 s, 2, afterburner; three bombs | 90 s, damage 60 | 46 s, fuel 52, damage 10 | 34.4 s, fuel 39.4, no damage |
| Krökta skott | the turret destroyed; [the mast first] | 120 s, 3, brake | 75 s, damage 60 | 43 s, fuel 7, damage 10 | 31.9 s, fuel 5.1, no damage |
| Tjuven | in the vault; not seen or heard; [a sling past the planet] | 120 s, 3, afterburner; no weapon fires | 75 s, damage 60 | 37 s, fuel 3.5, damage 10 | 26.9 s, fuel 2.4, no damage |

- **Krökta skott's scripted run was 15.4 s** and is 31.9 s with the brake's ship, which is 0.2 mass units lighter: the script finds its stand and its aim less quickly. The limits follow the run. It says how much a machine's time for this mission hangs on small things; the reviewer's N3 and N6 already say that its stars are out of a person's reach.
- **Rivningen's fuel** is the afterburner's: three bursts of the flight from the wave.

## The shortcuts tried, mission by mission

"Closed" means: a test plays it, it won before the change, and it does not win now. "Does not work" means: a test plays it, and it did not win before either. "Not flown" means reasoned about only; nothing is claimed of it.

| Mission | Shortcut | Result | Test |
|---|---|---|---|
| Övningen | a bomb's blast at the gate, and from the hall | closed | `OvningenTest.theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast` |
| Övningen | recoil through both bodies' ranges | closed | the same |
| Övningen | the gate round the heavy body's pull at the engine's top speed | does not work | `OvningenTest.eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo` (`0073`) |
| Övningen | a life lost on purpose, to be put back past a step | does not work: the ship comes back at the step it is on | `OvningenTest.aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon` (`0073`) |
| Slungan | a bomb's blast | closed | `SlunganTest.aBombsBlastBehindTheShipIsNoMoonTheGateIsNotPassedOnIt` |
| Slungan | recoil; the afterburner | does not work | `SlunganTest.neitherTheCannonsRecoilNorTheAfterburnerTakesTheShipThroughTheGateWithTheMoonAway` |
| Slungan | straight for the gate with the moon away | does not work | `SlunganTest.theGateAsksForMoreSpeedThanTheEngineGivesAloneOrWithThePlanetAndTheMoonGivesIt` (`0073`) |
| Snålskjuts | recoil, with the fuel burnt first and with none burnt | closed | `SnalskjutsTest.theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll` |
| Snålskjuts | a bomb's blast | not flown: the zone forbids the bomb as it forbids the cannon | |
| Snålskjuts | the brake | not flown: it is the engine turned against the flight, and burns the same fuel | |
| Budet | the way round outside the pull | closed | `BudetTest.theWayRoundOutsideThePlanetsPullIsClosedTheBoxIsCarriedWhereThePlanetPullsAtIt` |
| Budet | the box thrown at the planet | does not work: it breaks | `BudetTest.theCargoIsFragileThrownAtThePlanetItBreaksAndTheMissionIsLost` (`0073`) |
| Budet | the box thrown across by a bomb's blast | not flown | |
| Bogseringen | the wreck thrown to the yard by bombs | does not work as flown | `BogseringenTest.theWreckIsNotBlownToTheYardByTwoBombsAsFlownHere` |
| Bogseringen | hooked late and pulled straight out | does not work | `BogseringenTest.withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt` (`0075`) |
| Kometen | the probe taken without landing | does not work | `KometenTest.aProbeFetchedWithoutLandingDoesNotCountUntilTheShipHasStoodOnTheComet` (`0075`) |
| Kometen | the comet waited for at rest | does not work | `KometenTest` (`0075`) |
| Kometen | the probe thrown off the comet by a bomb | not flown; the landing is asked for whatever happens to the probe | |
| Bärgning | a capsule shot out of the liner's zone | closed | `BargningTest.aCapsuleShotOutOfTheLinersZoneFromOutsideSendsThemAllIntoTheStarsPull` |
| Bärgning | the last to fall fetched first | does not work | `BargningTest.eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst` (`0075`) |
| Bärgning | a falling capsule held up or driven out by shots or a bomb | **not flown, and plausible:** a shot pushes a capsule by 7.5 e/s and takes 3 of its 100 points | |
| Samlaren | a ship lost on purpose with the crystals | closed | `SamlarenTest.aShipTakenByTheGiantWithTheCrystalsOnBoardIsNoWayHomeTheMissionIsLost` |
| Samlaren | stopping for a crystal | does not work | `SamlarenTest.atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip` (`0075`) |
| Samlaren | a bomb's blast for the way out of the ring | not flown | |
| Rivningen | staying by the wall | closed | `RivningenTest.aShipThatStaysByTheWallIsTakenByTheReactorsWaveAndThatLosesTheMission` |
| Rivningen | the wave taking the turret for the optional goal | closed | `RivningenTest.theReactorsWaveDoesNotWinTheOptionalGoalForAPilotWhoLeftTheGuardTurretStanding` |
| Rivningen | the cannon and every bomb at the wall nearest the reactor | does not work | `RivningenTest.cannonAndBombsStraightAtTheBunkerLeaveItStandingAndTheClockEndsTheMission` (`0076`) |
| Krökta skott | the turret rammed | closed | `KroktaSkottTest.theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere` |
| Krökta skott | the turret's fire drawn through its mast | closed | `KroktaSkottTest.theTurretsOwnFireIsNotDrawnThroughItsMastByAShipThatStandsBehindIt` |
| Krökta skott | wrecks' shrapnel | does not win; at most 18 of the turret's 60 points in three wrecks | the ramming test |
| Krökta skott | straight fire; fire from where the turret sees | does not work | `KroktaSkottTest` (`0076`) |
| Krökta skott | a bomb lobbed round the planet | not flown; a bomb that is bent onto the turret is the mission's own idea | |
| Tjuven | the guards shot | closed | `TjuvenTest.theGuardsAreNotShotFromWhereTheyNeitherSeeNorHearSoThatTheEngineCouldBeUsedFreely` |
| Tjuven | a glide steered by recoil | not flown: no weapon fires | |
| Tjuven | a straight glide; the engine where it is heard | does not work | `TjuvenTest` (`0076`) |

**What each mission's tests now rule out,** where its own "the shortcut is not enough" test ruled out one thing:

- **Övningen:** each step done wrong; now also a bomb and recoil at the sling step.
- **Slungan:** the engine straight for the gate with the moon away; now also the afterburner, recoil and a bomb.
- **Snålskjuts:** the fuel burnt straight for the lane; now also recoil, with the fuel burnt and with none.
- **Budet:** the box thrown at the planet; now also the way round outside the pull.
- **Bogseringen:** the wreck hooked late; now also two bombs as a tow, as flown.
- **Kometen:** as it was: the comet waited for at rest, and the probe taken without a landing.
- **Bärgning:** the wrong order; now also a capsule shot out of the liner's zone before the ship comes.
- **Samlaren:** stopping for a crystal; now also a ship lost on purpose with the crystals.
- **Rivningen:** the cannon and the bombs at the wall; now also staying by the wall, and the wave taking the turret.
- **Krökta skott:** straight fire; now also ramming, three wrecks' shrapnel, and the turret's fire drawn through its mast.
- **Tjuven:** a straight glide and an engine heard; now also the guards shot.

## The chaos run's counts

From the committed test, as the slow run wrote them to `client-core/build/chaos/uppdrag.md` on the final files.

**100 seeds from 9000, 60 s of chaos each, and then the mission's own script:**

| Mission | Over during the chaos | Handed to the script | Tank empty then | Won by the script | Lost after | Wait for the clock, median | The same, tank empty at the end |
|---|---|---|---|---|---|---|---|
| bargning | 11: 2 lost: the event borta, 5 lost: the event i Härden kapsel-1, 4 lost: the event i Härden kapsel-2 | 89 | 0 | 60 | 29: 5 lost: the event borta, 17 lost: the event i Härden kapsel-1, 7 lost: the event i Härden kapsel-2 | none | none |
| bogseringen | none | 100 | 0 | 100 | none | none | none |
| budet | 51: 51 lost: cargo | 49 | 0 | 26 | 23: 6 lost: cargo, 17 lost: clock | 70 s (17 runs) | none |
| kometen | none | 100 | 0 | 100 | none | none | none |
| krokta-skott | 15: 7 lost: lives, 8 won | 85 | 0 | 65 | 20: 20 lost: clock | 60 s (20 runs) | none |
| ovningen | none | 100 | 0 | 100 | none | none | none |
| rivningen | 54: 15 lost: lives, 26 lost: the event tagen av vågen, 13 won | 46 | 38 | 13 | 33: 24 lost: clock, 9 lost: lives | 50 s (24 runs) | 50 s (20 runs) |
| samlaren | 36: 24 lost: lives, 12 lost: the event lasten förlorad | 64 | 0 | 59 | 5: 2 lost: lives, 3 lost: the event lasten förlorad | none | none |
| slungan | 1: 1 lost: lives | 99 | 0 | 93 | 6: 5 lost: clock, 1 lost: lives | 65 s (5 runs) | none |
| snalskjuts | 100: 100 lost: fuel goal | 0 | 0 | 0 | none | none | none |
| tjuven | 92: 24 lost: lives, 68 lost: seen | 8 | 6 | 0 | 8: 7 lost: clock, 1 lost: seen | 60 s (7 runs) | 60 s (3 runs) |

**40 seeds from 5000, 5 s of chaos each, and then the mission's own script:**

| Mission | Over during the chaos | Handed to the script | Tank empty then | Won by the script | Lost after | Wait for the clock, median | The same, tank empty at the end |
|---|---|---|---|---|---|---|---|
| bargning | none | 40 | 0 | 40 | none | none | none |
| bogseringen | none | 40 | 0 | 40 | none | none | none |
| budet | 3: 3 lost: cargo | 37 | 0 | 28 | 9: 7 lost: cargo, 2 lost: clock | 125 s (2 runs) | none |
| kometen | none | 40 | 0 | 39 | 1: 1 lost: clock | 175 s (1 runs) | none |
| krokta-skott | none | 40 | 0 | 39 | 1: 1 lost: clock | 115 s (1 runs) | none |
| ovningen | none | 40 | 0 | 40 | none | none | none |
| rivningen | none | 40 | 0 | 40 | none | none | none |
| samlaren | none | 40 | 0 | 40 | none | none | none |
| slungan | none | 40 | 0 | 40 | none | none | none |
| snalskjuts | 23: 23 lost: fuel goal | 17 | 0 | 1 | 16: 6 lost: clock, 10 lost: lives | 85 s (6 runs) | none |
| tjuven | 5: 5 lost: seen | 35 | 0 | 22 | 13: 12 lost: clock, 1 lost: seen | 115 s (12 runs) | none |

- **What the stranded rule found:** nothing on the final files, in either run; and nothing with two grounds made harmless either (under "Planted faults"). It is a weak eye: random flight seldom leaves a ship standing.
- **The dead wait.** A run lost on the clock after 60 s of chaos waited the clock less the 60 s, by the nature of the run. The medians are in the table; before this part the telemetry measured 223 s in Slungan, 150 s in Krökta skott, 106 s in Rivningen and 93 s in Tjuven.
- **Rivningen's tank** is still empty in most runs handed to the script after 60 s of random bursts, and those drift to the clock. Its fuel was left as it is for the reason given above.
- **In Tjuven** nothing is left for the script after 60 s: the chaos is seen or loses the ships. After 5 s the script wins about half of what it is handed; the rest are glides that miss and then wait, with the engine unusable, for the clock. A person ends such a wait by pressing the engine's key, which loses at once.

## Planted faults

Each fault was planted alone in a shipped file, in the form the editor writes, so that the file kept its form; the mission's test class, `ShippedMissionsTest` and `ShippedMissionChaosTest` (its three quick seeds) were run; and the file was put back. A fault counts as caught only when a test failed. The faults of `0073`, `0075` and `0076` were planted again for every mission, since every mission's files changed; the rows `77.` are the new guards.

| Fault planted | Caught by |
|---|---|
| 73.O1 the tutorial's last checkpoint removed | `OvningenTest` (`eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`, `aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon`) |
| 73.O2 the tutorial's gate asks a speed no sling gives (900) | `OvningenTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.O3 the tutorial's second step shown from the start | `OvningenTest` (`theTutorialIsWonFromTheMenuOneStepAtATimeEachToldOnTheBoard`, `eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| 73.O4 no pull over the tutorial's pad | `OvningenTest` (`eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| 73.O5 the tutorial's gate asks a speed the engine gives (400) | `OvningenTest` (`theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast`, `eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| 73.O6 the tutorial has one life | `OvningenTest` (`aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon`) |
| 73.O7 the tutorial's stop square takes any speed | `OvningenTest` (`theScriptStopsInTheThirdStepWithTheBrakeAloneAndWithoutABrakeItDoesNotStop`, `eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| 73.O8 the tutorial's lap is no lap (count 0) | `OvningenTest` (7 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (5 tests) |
| 73.T7 the tutorial's ship without the brake | `OvningenTest` (7 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.S1 Slungan's gate asks a speed the moon does not give (700) | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `SlunganTest` (3 tests) |
| 73.S2 Slungan's gate asks a speed the engine gives (440) | `SlunganTest` (4 tests) |
| 73.S3 Slungan has no clock | `SlunganTest` (`aGateMissedIsNoLockTheMoonComesRoundAgainAndTheClockEndsItOtherwise`) |
| 73.S4 Slungan's moon pulls as weakly as its planet | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `SlunganTest` (3 tests) |
| 73.N1 Snålskjuts limits no fuel | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `SnalskjutsTest` (`snalskjutsIsWonFromTheMenuOnTheFuelItAllows`, `burningMoreThanTheGoalAllowsLosesTheMission`) |
| 73.N2 Snålskjuts' lane asks a speed its fuel cannot give (700) | `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `SnalskjutsTest` (`snalskjutsIsWonFromTheMenuOnTheFuelItAllows`) |
| 73.N3 Snålskjuts has no clock | `SnalskjutsTest` (`allTheFuelBurntStraightForTheLaneComesThereTooSlowAndTheMissionEndsLost`) |
| 73.N4 Snålskjuts allows fuel enough to go straight (4) | `SnalskjutsTest` (`theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`, `allTheFuelBurntStraightForTheLaneComesThereTooSlowAndTheMissionEndsLost`) |
| 73.B1 Budet's cargo is to be left where it starts | `BudetTest` (`aCargoLeftShortOfTheStationIsNotDeliveredAndCanBeFetchedAgain`, `budetIsWonFromTheMenuWithTheCargoCarriedOnTheTetherPastThePlanet`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.B2 Budet's cargo cannot be hurt | `BudetTest` (`theCargoIsFragileThrownAtThePlanetItBreaksAndTheMissionIsLost`) |
| 73.B3 Budet's cargo lies under the quay, out of the tether's sight | `BudetTest` (4 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.B4 Budet takes a cargo however damaged | `BudetTest` (`theCargoIsFragileThrownAtThePlanetItBreaksAndTheMissionIsLost`) |
| 73.B5 Budet's cargo is too heavy to carry there in time (mass 400) | `BudetTest` (4 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.W1 a mission file added without a script or a place in the campaign | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (3 tests) |
| 73.W2 the campaign's second mission open from the start | `ShippedMissionsTest` (`theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByOneBeforeIt`) |
| 73.W3 a level file written another way than the editor writes it | `ShippedMissionsTest` (`everyShippedMissionOpensInTheEditorWithoutAProblemAndIsSavedBackAsItsFiles`) |
| 75.G1 Bogseringen's wreck is too heavy to tow there in time (mass 400) | `BogseringenTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.G2 Bogseringen's wreck is lighter than the ship (mass 3) | `BogseringenTest` (`withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`, `bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`) |
| 75.G3 Bogseringen has no clock | `BogseringenTest` (3 tests) |
| 75.G4 Bogseringen's planet hardly pulls (surface gravity 1) | `BogseringenTest` (`withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`, `bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`) |
| 75.G5 Bogseringen's wreck is not put back when it strikes | `BogseringenTest` (`hookedInPassingAtSpeedTheRopeBreaksOnTheHeavyWreckWhichIsThenFetchedAgain`, `withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`) |
| 75.G6 Bogseringen's wreck starts outside the planet's pull and never falls | `BogseringenTest` (3 tests) |
| 75.G7 Bogseringen's wreck is to be left on the planet's ground | `BogseringenTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.A1 Samlaren asks for more crystals than there are (17) | `SamlarenTest` (4 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.A2 Samlaren asks for one crystal | `SamlarenTest` (`atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`, `anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock`) |
| 75.A3 Samlaren has no clock | `SamlarenTest` (`atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`, `anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock`) |
| 75.A4 Samlaren's giant pulls less than the engine gives at the ring (surface gravity 150) | `SamlarenTest` (`aShipTakenByTheGiantWithTheCrystalsOnBoardIsNoWayHomeTheMissionIsLost`, `atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 75.A5 Samlaren's atmosphere does no harm | `SamlarenTest` (3 tests); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 75.B1 Bärgning's capsules are too heavy to tow in time (mass 400) | `BargningTest` (5 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.B2 Bärgning's capsules are never sent out | `BargningTest` (`aCapsuleShotOutOfTheLinersZoneFromOutsideSendsThemAllIntoTheStarsPull`, `eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.B3 Bärgning has no clock | `BargningTest` (3 tests) |
| 75.B4 Bärgning's star hardly pulls (surface gravity 5) | `BargningTest` (`eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 75.B5 In Bärgning a capsule that falls into the star ends the mission won | `BargningTest` (`eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`) |
| 75.B6 In Bärgning the events for a capsule at the star's ground watch the liner's zone | `BargningTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.B7 In Bärgning the event for a capsule lost watches the third capsule only | `BargningTest` (`aCapsuleLostOverTheFieldsEdgeEndsTheMissionAtOnce`) |
| 75.K1 Kometen's comet goes faster than a ship can fly (6 s a lap) | `KometenTest` (4 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.K2 Kometen's comet goes slower than a landing allows (600 s a lap) | `KometenTest` (`theCometGoesFasterThanALandingAllowsAndItsOwnPullCarriesTheProbeAlong`, `kometenIsWonFromTheMenuByLandingOnTheMovingCometAndLiftingWithTheProbe`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.K3 Kometen has no clock | `KometenTest` (`aProbeLostIsPutBackInTheCometsWayAndTakenUpAgainAndAnIdlePlayerLosesByTheClock`) |
| 75.K4 Kometen's comet hardly pulls (surface gravity 1) | `KometenTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.K5 Kometen's first goal asks for no landing | `KometenTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.K6 Kometen's goal for the probe is shown from the start | `KometenTest` (`theCometGoesFasterThanALandingAllowsAndItsOwnPullCarriesTheProbeAlong`, `aProbeFetchedWithoutLandingDoesNotCountUntilTheShipHasStoodOnTheComet`) |
| 76.K1 the turret takes more hits than the clock gives time for (hull 100 000) | `KroktaSkottTest` (`theMissionEndsWhenItsTimeIsUpAndAShipLostComesBackInTheShadow`, `kroktaSkottIsWonFromTheMenuByShotsBentRoundThePlanet`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K2 a jammed zone does not jam (the north one) | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`, `whereTheTurretSeesTheShipItCannotFireAndTheTurretDoes`) |
| 76.K3 Krökta skott has no clock | `KroktaSkottTest` (`theMissionEndsWhenItsTimeIsUpAndAShipLostComesBackInTheShadow`) |
| 76.K4 the planet hardly pulls (surface gravity 5) | `KroktaSkottTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`, `everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K5 the turret stands beside the planet's shadow | `KroktaSkottTest` (5 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K6 a soft edge, beyond which nothing is jammed | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`) |
| 76.K7 a smaller planet (radius 110), which hides less | `KroktaSkottTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K8 the mast cannot be destroyed (hull 0) | `KroktaSkottTest` (7 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (5 tests) |
| 76.R1 the second barrel stands out of the first one's reach | `RivningenTest` (5 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.R2 the reactor stands by the north wall, within a bomb's reach from outside | `RivningenTest` (6 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.R3 Rivningen has no clock | `RivningenTest` (`cannonAndBombsStraightAtTheBunkerLeaveItStandingAndTheClockEndsTheMission`) |
| 76.R4 the first barrel stands too deep for a bomb on the wall | `RivningenTest` (5 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.R5 the reactor's blast is a barrel's (strength 900) | `RivningenTest` (`aShipThatStaysByTheWallIsTakenByTheReactorsWaveAndThatLosesTheMission`, `rivningenIsWonFromTheMenuByOneBombAndAChainOfExplosions`) |
| 76.R6 a gap in the bunker's east wall | `RivningenTest` (`noShotAndNoBombReachesTheReactorFromOutsideAndTheChainDoes`) |
| 76.R7 the guard turret sees all round | `RivningenTest` (5 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.R8 the barrels are weak (strength 320) | `RivningenTest` (5 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.R9 the mission is won when the bunker goes, with no wave to get clear of | `RivningenTest` (`aShipThatStaysByTheWallIsTakenByTheReactorsWaveAndThatLosesTheMission`, `rivningenIsWonFromTheMenuByOneBombAndAChainOfExplosions`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.T1 the planet hardly pulls (surface gravity 80) | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`, `everyShippedMissionHasAScriptThatPlaysItThrough`); `TjuvenTest` (`tjuvenIsWonFromTheMenuByAGlideThatThePlanetBendsIntoTheVault`, `aGlideThatMissesIsNoLockAndTheGuardsFlyTheSameEveryTime`) |
| 76.T2 the wall is short (its end at y 600) | `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `TjuvenTest` (`noStraightGlideReachesTheVaultFromAnywhereTheEngineMayBurn`, `tjuvenIsWonFromTheMenuByAGlideThatThePlanetBendsIntoTheVault`) |
| 76.T3 Tjuven has no clock | `TjuvenTest` (`theGuardsAreNotShotFromWhereTheyNeitherSeeNorHearSoThatTheEngineCouldBeUsedFreely`, `aGlideThatMissesIsNoLockAndTheGuardsFlyTheSameEveryTime`) |
| 76.T4 the guards hear an engine no farther than they see a ship (engine sight 600) | `TjuvenTest` (3 tests) |
| 76.T5 being heard costs nothing (the goal Unseen is optional) | `TjuvenTest` (`noStraightGlideReachesTheVaultFromAnywhereTheEngineMayBurn`, `anEngineBurntWhereAGuardHearsItLosesTheMissionAtOnce`) |
| 76.T6 the west guard stands far off in the west | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `TjuvenTest` (`tjuvenIsWonFromTheMenuByAGlideThatThePlanetBendsIntoTheVault`, `aGlideThatMissesIsNoLockAndTheGuardsFlyTheSameEveryTime`) |
| 76.T7 a soft edge, which a ship can pass | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `TjuvenTest` (`noStraightGlideReachesTheVaultFromAnywhereTheEngineMayBurn`) |
| 76.T8 the guards see a gliding ship as far as they hear an engine (sight 1 800) | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `TjuvenTest` (3 tests) |
| 77.H1 Snålskjuts' no-fire zone does not forbid fire | `SnalskjutsTest` (`theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`) |
| 77.H1b Snålskjuts' no-fire zone ends at the field's edge | `SnalskjutsTest` (`theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`) |
| 77.H5 Slungan's ship carries its bombs again | `SlunganTest` (`aBombsBlastBehindTheShipIsNoMoonTheGateIsNotPassedOnIt`) |
| 77.H5o the tutorial's ship carries its bombs again | `OvningenTest` (`theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast`) |
| 77.H1o the tutorial's no-fire zone does not forbid fire | `OvningenTest` (`theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast`) |
| 77.H2 Tjuven's no-fire zone does not forbid fire | `TjuvenTest` (`theGuardsAreNotShotFromWhereTheyNeitherSeeNorHearSoThatTheEngineCouldBeUsedFreely`) |
| 77.H3 Bärgning's capsules are sent out only when the ship comes to the liner | `BargningTest` (`aCapsuleShotOutOfTheLinersZoneFromOutsideSendsThemAllIntoTheStarsPull`) |
| 77.H3b Bärgning's capsules are sent out by the counter again, not the flag | `BargningTest` (`aCapsuleShotOutOfTheLinersZoneFromOutsideSendsThemAllIntoTheStarsPull`) |
| 77.H4 the turret's close defence does no harm | `KroktaSkottTest` (`theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere`) |
| 77.H4b the turret's close defence is weak (60 a second) | `KroktaSkottTest` (`theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere`) |
| 77.M1 the radar mast stands beside the turret again | `KroktaSkottTest` (`theTurretsOwnFireIsNotDrawnThroughItsMastByAShipThatStandsBehindIt`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 77.B1k Svartklotet's ground does no harm | `KroktaSkottTest` (`aShipThatComesToRestOnThePlanetIsLostAndComesBackAndDoesNotStandThereToTheClock`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 77.B1t Smygklotet's ground does no harm | `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 77.B1j Jätten's ground does no harm | `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 77.B1s Slungan's fuel runs out again | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`); `SlunganTest` (`neitherTheCannonsRecoilNorTheAfterburnerTakesTheShipThroughTheGateWithTheMoonAway`) |
| 77.B2 In Samlaren a ship lost with crystals on board costs a life only | `SamlarenTest` (3 tests) |
| 77.B2b In Samlaren what is on board is not forgotten at the base | `SamlarenTest` (`anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock`) |
| 77.B3 Rivningen's reactor is as weak as it was (strength 9 000) | `RivningenTest` (`aShipThatStaysByTheWallIsTakenByTheReactorsWaveAndThatLosesTheMission`) |
| 77.B3b In Rivningen a ship the wave takes costs a life only | `RivningenTest` (`aShipThatStaysByTheWallIsTakenByTheReactorsWaveAndThatLosesTheMission`) |
| 77.B3c In Rivningen the reactor's wave wins the goal for the turret | `RivningenTest` (`theReactorsWaveDoesNotWinTheOptionalGoalForAPilotWhoLeftTheGuardTurretStanding`) |
| 77.B4 Budet's belts do no harm | `BudetTest` (`theWayRoundOutsideThePlanetsPullIsClosedTheBoxIsCarriedWhereThePlanetPullsAtIt`) |
| 77.B4b Budet's belts end at the field's edge | `BudetTest` (`theWayRoundOutsideThePlanetsPullIsClosedTheBoxIsCarriedWhereThePlanetPullsAtIt`) |
| 77.B5 Bogseringen's planet pulls by the square of the distance again | `BogseringenTest` (`bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`) |
| 77.B6 the tutorial's fifth step has its old hint | `OvningenTest` (`theOrbitStepsHintWorksWhenFollowedAndCoastingAloneAsTheOldHintSaidDoesNot`) |
| 77.B8 the campaign is one chain again: Rivningen is opened by Samlaren | `ShippedMissionsTest` (`theGameKeepsEachBranchOfTheShippedCampaignShutUntilItsOwnOpenerIsWon`, `theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByOneBeforeIt`) |
| 77.B8b a mission of the one branch is opened by a mission of the other | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (5 tests) |

**The count.** 101 faults were planted, and every one was caught: the 25 of `0073` (its 24 and the audit's T7), the 25 of `0075`, the 25 of `0076`, and 26 for the new guards.

- **Three are refused before any test flies:** a lap of no laps (73.O8), a mast that cannot be destroyed (76.K8) and a mission opened by one listed after it (77.B8b) are refused when the game's files are read, and every test of the classes run fails.
- **A missing clock** is caught by the mission's own test and not by the quick chaos run (73.S3, 73.N3, 75.G3, 75.A3, 75.B3, 75.K3, 76.K3, 76.R3, 76.T3), as `0076` found.
- **The grounds of Smygklotet and Jätten** (77.B1t, 77.B1j) are caught by the walk that works every body's ground out, and by no flight: a ship was set down by hand on Svartklotet only (77.B1k, caught by both).
- **The chaos run's stranded rule did not see the grounds made harmless.** With Svartklotet's and Smygklotet's grounds both harmless, the slow run passed: in 140 seeds a mission its random flight never left a ship standing on either planet for eight seconds. The rule itself is shown by `ShippedMissionChaosTest.theRunsRuleSeesAShipLeftStandingOnAPlanetWhoseGroundDoesItNoHarm`, which plants that fault in a copy of the level, flies the reviewer's probe, and has the rule report it; on the shipped level the same flight loses a life and the rule says nothing.
- **A zone that ends at the field's edge** (77.H1b) is caught because the recoil test's ship flies on past the lane and fires beyond the edge.
- **The table was made before the test of the stranded rule was added;** that test reads Svartklotet's ground from the shipped level and would fail on 77.B1k as well.
- **Not planted:** "the turret's hull back to 60", since the hull was not changed; and nothing in the simulation or in `Flight`, which this part does not change but for one manoeuvre added (the afterburner's key, pressed anew for each burst).

## What could not be fixed as data, and why

- **A ship with an empty tank** drifts to the clock (B1, D1). No trigger sees the fuel, and a pad cannot be reached without an engine. Slungan's fuel was made endless; Rivningen's and Tjuven's were not, since their scripts no longer flew as tuned.
- **Slungan's moon holds a ship down** and cannot carry a damaging zone, since a zone does not move. The ship lifts from it on the afterburner.
- **A wreck's shrapnel** reaches Krökta skott's turret: at most a third of its hull in three wrecks.
- **Bogseringen's pull after a strike** is weak again where the wreck is put back.
- **B10, the rule set Klassisk.** Not a matter for data: the mission format has no field for the rule set (`0073`'s question 4). While this part was built it was decided elsewhere on `w7` (`0078`: a mission is flown under Modern, and the setup's rule row is fixed). Nothing here was flown under Klassisk.
- **The keys a player has bound** cannot be named by a text (`0073`'s question 3). The texts name the shipped keys of player 1 with a reservation.
- **Tjuven's script is tuned to the ship's mass.** With another piece of equipment, or fuel that does not run out, it finds no glide. It is a weakness of the test's pilot, not of the mission, and it kept two changes out of Tjuven.

## Consequences

- **Tests added** (`client-core`): eighteen, named above, in the missions' own test classes, the walks and the chaos run; one of Samlaren's was rewritten and the campaign's walk renamed. They add about 6.5 s to `quick` on the builder's machine (the sum of their own times; `quick` took 73 s in all).
- **The slow run** takes about three and a half minutes on the builder's machine, where it took one: its long push as before, and a short one of 40 seeds, in which Tjuven's script waits out the clock after a glide that missed.
- **`game-tutorial.png`** (a probe image, no reference image) may move: the tutorial's first step has a new text, which the first six seconds show. Nothing else that those seconds show was changed; the tutorial's no-fire zone begins 3 000 e east of where the ship starts.
- **How the levels look** has changed and was not looked at: an outline round each level whose weapons are locked, 1 200 e outside the field; ember-coloured zones round Krökta skott's turret, on three planets' grounds and north and south of Budet's planet.
- **Not shown by a test, and not to be judged by the builder:** whether a beginner makes the tutorial's fifth step with the new hint, or reads the Down arrow's words rightly; whether the texts are understood, and fit the board when shown; whether the branches rise for a person; whether the new clocks give a person time enough; whether Rivningen's flight from the wave is fair by hand; whether the star limits are fair; how the zones look; sound. Nothing was flown under the rule set Klassisk.

## Questions for the customer

1. **Shall a shot's recoil be held by the soft cap, or cost something?** Within a body's range the cannon is an engine without a limit. Three levels now forbid fire to keep it out.
2. **Shall a bomb's blast push the ship that let the bomb go** above what its engine may give? Slungan and the tutorial start without bombs to keep it out.
3. **Shall a turret be rammable,** and shall a wreck's shrapnel hurt what the wreck was flown at? Krökta skott's turret has a zone round it that takes a ship.
4. **Shall a turret's shots hurt its own side's things** (`0076`'s question 4)? The mast was moved so that it cannot be used.
5. **Shall a wave hurt turrets?** Rivningen's optional goal is failed by an event when the reactor goes, to keep the wave from winning it.
6. **Samlaren:** a ship lost with crystals on board loses the mission, an empty one costs a life. Is that the meaning wanted for "utan att sugas in", or one life, or as it was?
7. **Rivningen:** staying where one bombed from is now the end, and a clean flight needs the afterburner. Is that the mission wanted?
8. **Slungan's fuel does not run out,** and the afterburner there costs nothing. Shall the afterburner missions have a pad, a tank that fills by itself, or a ship brought back when it is dry (`0073`'s question 6)?
9. **Krökta skott's ship has the brake.** Is that right, or shall every mission of the weapons' branch have the afterburner?
10. **The clocks** are now 2.5 to 4.5 times the scripted runs. Are they long enough by hand?
11. **The campaign branches after Budet.** Is that the order wanted?
12. **Krökta skott never gives the curved-shot stunt** (the telemetry's N5): only a hit on a ship counts, and its shots turn at most 27.7° of the 30° asked. Shall a hit on a turret count, or the angle be less?
13. **Budet's belts and the locked weapons** are told in the briefings and by an outline on the screen. Is that fiction good enough?
14. **The names:** Svartklotet; the zones vapenlåset, närförsvaret, strålbältena.

## Addendum 2026-12-04: merged onto the menus of `0078`

This note's work was built beside `0078` (a mission's menus) and the layout guards of `0070`. At the merge:

- **The tutorial's briefing is longer** (it names the keys, the map and the path line), and in the smallest window the setup shows four of its six lines and counts the other two. `SetupFitTest`'s test of a low window had the old length written in; it now takes the length from the briefing itself.
- **Every word of a briefing is on the board before the mission starts.** New test `SetupFitTest.withTheTestersProgressFileEveryShippedMissionStartsAndItsBriefingIsOnTheBoardWhole`: for each of the eleven shipped missions the board, typed to its end, holds the whole briefing, in both windows the layout is measured for, with nothing cut or left out. So the setup may leave lines of a long briefing out, and the board does not.
- **A progress file for a tester**, `tools/playtest/framsteg-alla-oppna.json`: one win, with one star, of every mission of the shipped campaign for the player without a profile. Copied into the game's folder as `framsteg.json` it opens every mission (the playtest protocol's P2). The same test holds it to the campaign: it names exactly the campaign's missions, and with it every mission's start row can be chosen. It is no part of the game.
- `./gradlew quick` and `./gradlew :client-core:slowTest` pass on the merged files (the slow run in 3 min 8 s).

## Addendum 2026-12-04: after the second mission review

The mission review's second round (`docs/waves/W7/banor-runda-2.md`) found no obstacle, three new defects (D1–D3) and fourteen notes (M1–M14). The physics review's second round (`docs/waves/W7/flyglabb-runda-2.md`) added N12, N14 and N15, and the playtest protocol's section 13 P22 and a list of texts that were no longer true. This addendum says what was done with each. As before: mission and level files in the form the editor saves (`ShippedMissionsTest` checks it byte for byte), the scripted pilots and the tests; no `api` package, no file format, no code of the game and nothing in the simulation changes. **FX_R09.16 stays in progress.**

The rule of this part is the rule above, kept: a shortcut is first the reviewer's flight as a permanent test that expects the mission not to be won that way, run on the shipped files and seen to fail, and then the fix. A text is first a test that reads it, or the board, seen to fail. Every number below was read from a test or from a temporary probe run on the final files; probes are not in the repository.

### D3 Bärgning: the capsules shot home

- **The shortcut, as a test** (`BargningTest.theCapsulesAreNotShotHomeInTheStarsOrderOrTheReverseNoShotIsFiredAndNoneComesHome`): to the liner, so that the capsules are sent out; for each capsule a stand 130 e beyond it as the sick bay sees it, and single aimed shots until it flies homeward at 70 e/s; then the mission's own script, which only catches them on their way. The capsule nearest the star first, and the reverse order.
- **Before (the shipped files):** nearest first, **won at 68.6 s with three stars**, 33 shots, nothing towed against the star's pull (the reviewer: 70.9 s). The reverse order was lost at 42.6 s (91 shots; the capsule nearest the star fell in while the others were pushed).
- **What was done:** a no-fire zone over the whole of `levels/harden.json` and 1 200 e beyond its edges (`vapenlåset`), as in Snålskjuts and Tjuven. The briefing says that the weapons are locked "för kapslarnas skull". A limit on damage in the required goal was weighed and not taken: a capsule takes 3 points a shot, and a gentler push than the reviewer's needs fewer shots; the lock closes the family.
- **After:** no shot is fired in either order, neither flight is won, and no capsule comes home without being towed. Nor beyond the field's east edge, from where a shot, which flies 1 800 e, could still reach a capsule falling into the star 1 400 e inside it (`BargningTest.theWeaponsAreLockedBeyondTheFieldsEdgeTooWhereTheCannonStillReachesTheStar`).
- **H3's test, rewritten** (`noCapsuleIsShotOutOfTheLinersZoneAndOnePushedOutOfItSendsThemAllIntoTheStarsPull`): from east of the liner the fire key, pressed three times, and the bomb's key, held, fire nothing (on the shipped files: 11 shots), and the capsules lie where they lay. **Ramming from outside cannot push a capsule out:** they lie 370 e or more inside the liner's zone and the tether reaches 80 e, and a ship flown at one comes into the zone, which sends them out, when it is still more than 250 e from any of them (flown). So the event that sends the capsules out when one leaves the zone (`ute kapsel-1` to `-3`) is kept as a guard for what is left, an explosion such as the chaos run sets off: flown with one beside the capsules and the ship away, all three are sent into the star's pull before any is brought in, and the script then wins. And they are sent out once: a ship that comes back to the liner after they have fallen a while does not put them back (`BargningTest.theCapsulesAreSentOutOnceAndAShipBackAtTheLinerDoesNotPutThemBack`).

### D1 Rivningen: the tank of ten bursts

- **The probe, as a test** (`RivningenTest.theAfterburnerPressedBurstAfterBurstLeavesNoShipDryAndAdriftTheScriptWinsFromThere`): the reviewer's G3, the nose north, the engine on and the afterburner pressed anew for each burst, for 20 s; then the mission's own script.
- **Before:** the tank was empty after **10 bursts** (the test failed there), and a dry ship drifted to the clock.
- **What was done:** `"fuel" : "unlimited"` in `levels/depan.json`, as Slungan's level. Fuel that does not run out is not counted, so the third star no longer limits fuel (it asked 52). The briefing now says to let the bomb go at a distance and turn away at once ("efterbrännaren förlåter en sekunds tvekan") and that the fuel does not run out here.
- **After:** after 20 s of bursts the tank is as full as at the start, no fuel is counted, and the script wins from there.
- **The family flown against it** (`fuelThatDoesNotRunOutIsNoWayPastTheGuardTurretAndOutrunsNoWaveFromByTheWall`): straight from the start to the bombing place west of the wall on the afterburner, at 300 and at 450 e/s, to be there before the turret has turned: the turret takes every ship and no bomb is let go. From where the bomb was let go, waiting until the reactor goes and then due west on the afterburner: the wave takes the ship. The afterburner does not take a ship past the engine's speed in open space (Slungan's test of it), so fuel without end gives no speed. **It opens nothing, and is kept.**
- **Also changed:** the summary of a lost mission said "Depån står kvar", which is untrue when the reactor's wave took the ship; it now names both ends. The text for a lost ship is no longer told when the wave takes it (`RivningenTest.aShipTheTurretTakesIsToldToComeFromTheNorthAndOneTheWaveTakesIsToldSoInTheSummary`). A ship lost to a blast before the reactor goes was looked for and not found: 40 e from the west wall, the bomb's and the barrels' blasts did not take the ship; the reactor's did, and that ends the mission.

### N14 and M5: the flight from the wave, and question 7 corrected

The script as far as its bomb, then no key for a while, then the nose due west and the engine on, with or without the afterburner (`RivningenTest.theWaveSparesAPilotWhoTurnsWithinASecondAndAHalfAndTakesOneTwoSecondsLateAfterburnerOrNot`, which asserts the outcome by the wait; the numbers from a probe of the same flight on the final files):

| Wait before turning | Engine alone | With the afterburner |
|---|---|---|
| 0 s | won, no damage, three stars | won, no damage, three stars |
| 0.5 s | won, 27 damage, two stars | won, no damage, three stars |
| 1.0 s | won, 97 damage, one star | won, 7 damage, three stars |
| 1.5 s | won, 146 damage, one star | won, 80 damage, one star |
| 2.0 s | lost | lost |

- The reviewer's table (on the old files) is borne out: a turn within 1.5 s is survived, 2.0 s is lost. On the old files the afterburner from 2.0 s late was won with 138 of 150 damage; on the final files it is lost. The test holds what is true now.
- **Correction:** the decision above says that the script "flown with the engine alone, as before, was caught by the stronger wave and took 69 points of damage", and question 7 says that "a clean flight needs the afterburner". The first holds for the old script's flight, which turned late; the second is wrong as written. A pilot who turns due west in the frame the bomb is let go is clear on the engine alone, unhurt, with every star; the afterburner forgives a second's delay. Question 7 now reads as below.

### D2 Krökta skott: each loss told by its cause

- **The test** (`KroktaSkottTest.eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`): from the menu, three pilots that lose every ship one way: over the planet's rim and at the turret (the close defence), at rest west of the planet and then no key (the ground), and at a stand in the turret's sight outside its close defence (the turret's fire). The display's board is read frame by frame, from each loss until three seconds have passed or the next ship is in play, whichever comes first (`MissionRun.lossesOnTheBoard`); the board must show that cause's text all through, typed on from its first letter.
- **Before:** after the close defence and after the ground, the board showed "Skeppet gick förlorat. Håll dig i skuggan, där tornet inte ser dig." (the reviewer: the close defence's own text stood 0.04 s).
- **What was done:** two flags, `i närförsvaret` and `på ytan`, set when the ship comes into the zone and cleared when it leaves it; the events for a lost ship come before the events that clear the flags, since a destroyed ship leaves its zones in the step it is lost. Three texts for a lost ship: `bränd` (the close defence), `nedfallen` (the ground, when not in the close defence) and `igen` (any other, its words unchanged). A text `ytan` when the ship comes onto the ground zone. The text `störd` said "Här ser tornet dig" also where the planet hides the ship (the jamming zone starts 100 e west of the planet's face); it now says that the turret jams the weapons here and where the cannon works. The briefing names the close defence and says that the ground burns the hull.
- **After:** after each loss, in each of the three flights, the board shows that cause's text until the next ship is in play (two seconds, the tuning's respawn delay), and nothing replaces it. A ship lost in the close defence leaves no mark on how the next is told lost: the first ship into it, the next to the turret's stand, told `bränd` and then `igen` (`KroktaSkottTest.aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost`).

### N15: the shrapnel, and the turret's hull

- **The numbers.** The decision above gives "at most 18 of the turret's 60 points in three wrecks". That holds for the builder's lines. The ramming test now also flies the physics review's lines (rims up to 300 e from the planet's middle, the engine let go past the rim), 48 runs: three wrecks took at most **18** of the turret's hull. A wider probe of 496 lines (rims 150 to 330 e by 6, 300 to 650 e/s, the engine on or let go) found at most **22**. The physics review counted wrecks to the turret's end with 40 lives in a copy, seven and nine on four of its lines: **8.6 to 10 a wreck** on average, which would be **26 to 30 in three** if each wreck took the average. It did not read the hull after three.
- **The margin was thin:** with a hull of 60, the test's bound (above half, 30) was 8 above the worst I found and 0 to 4 above the review's count. **The turret's hull is now 90** (`levels/skuggsidan.json`): half is 45, 23 above the worst found and at least 15 above the review's count. The cannon takes 10 a hit, so the turret wants nine hits where it wanted six.
- **The mission's own way still wins with three stars:** the script at 32.2 s (was 31.9 s), fuel 5.1, no damage; its hits come fast once the aim is found. Three wrecks still cannot win it: three lives are three wrecks, and the third ends it.

### M2 and M1: Slungan's clock, and a ship on the moon

- **The test** (`SlunganTest.theClockGivesThreePassesOfTheMoonAScriptHeldBackPastTheSecondStillWinsOnTheThird`): the script held back, with no key, 0, 40 and 110 s. **Before:** won at 45.8 s with three stars and at 115.8 s with two; held back 110 s, lost on the clock at 125.0 s.
- **What was done:** the clock is **195 s**, as the reviewer proposed. **After:** held back 0, 40 and 110 s, the script wins at 45.8 s with three stars, at 115.8 s with two and at **185.8 s with one**, 9.2 s inside the clock. The two-star limit (120 s) is unchanged, so the third pass earns one star.
- **A dead wait reopened?** A ship that stands on the moon without the afterburner waits longer now, to 195 s. That is why the text below was added; fuel does not run out, so the afterburner always lifts it.
- **The moon's text** (`SlunganTest.aShipStandingOnTheMoonIsToldThatTheAfterburnerLiftsItAndItDoes`): an event on landing on the moon, with a delay of three seconds, shows `månen`: "Står skeppet på Månen? Där drar den hårdare än motorn orkar: efterbrännaren (komma) lyfter dig." Flown: landed on the moon at 11.8 s, the text told at 14.8 s with the ship still standing, and on the afterburner, pressed anew for each burst, out of the moon's pull 2.6 s later (the reviewer: 2.7 s). **The triggers do not allow "still standing":** no trigger sees a ship lift off, and the moon moves, so no zone can follow it. The text is therefore shown three seconds after any landing on the moon and asks rather than tells.

### The texts that were not true or did not say what was needed

| Where | Was | Now | Test |
|---|---|---|---|
| Samlaren's briefing | a ship that stops at the ring "sjunker ner i atmosfären och blir kvar" | "…sjunker ner i atmosfären, och den tar skeppet" | `SamlarenTest.aShipTakenByTheGiantWithTheCrystalsOnBoardIsNoWayHomeTheMissionIsLost` |
| Samlaren's summary of a loss | did not name the rule | begins "Ett skepp som jätten tar med kristaller ombord förlorar uppdraget." The summary is one for every loss, and the mission ends by that rule at once, so the summary is what the player reads | the same |
| Kometen's `borta` (N12) | "Kometen tar upp den på nästa varv" | "Sonden kom bort och är tillbaka i kometens bana, där den satt. Kartan (N) visar var kometen och sonden är." The pick-up is no longer promised; a probe put back just behind the comet is dragged off (the physics review), and that was not changed | none: the words only |
| The tutorial's step 5 (M8) | did not say where the lap counts | "Steg 5 av 6, bana: ett varv inom Klotets svaga ring, utan att landa. Håll farten under 100 och styr runt med korta gaspådrag." The faint ring is the edge of Klotet's pull, 1 300 e, which the display draws, and the lap counts only inside it | `OvningenTest.theOrbitStepSaysThatTheLapCountsOnlyInsideTheFaintRingAndALapOutsideItDoesNot`: a pilot that circles the planet at 1 550 e makes a whole turn and no lap; at 1 050 e it makes the lap |
| The tether's key (M9) | named in the briefings only; `Börja om uppdraget` skips the briefing | named, with the briefings' reservation, in the last text the board shows before the cargo is first hooked: Budet's new `vajern` when the ship comes to the quay; Kometen's `landad`; Bärgning's `ute`; Bogseringen's `start` | `ShippedMissionsTest.everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked`: each mission with cargo flown by its script to the first hook |
| Snålskjuts' goal (P22) | "på högst 2,5 bränsle" | "2.5", as the display writes decimals (`Texts.number`) | `ShippedMissionsTest.everyShippedMissionsTextFitsTheBoardAndWritesItsDecimalsAsTheDisplayDoes`, which also holds every text to 125 characters |
| Kometen's text for a lost ship | "Kometen går fortare än en landning tål" whatever took the ship | three texts by where the ship was: on the comet's way (`igen`, the comet's words), in Glöden's heat (`glöden`), elsewhere (`förlorat`, no cause named). A zone `Glödens hetta`, sixteen corners 440 e from the star's middle, just outside its heat's reach of 420, and two flags, as in Krökta skott; a text `hettan` when the ship comes into it | `KometenTest.aShipLostToTheCometOrToTheStarsHeatIsToldWhatTookItAndOneLostElsewhereIsToldNoCause`: flown at the comet and at Glöden; elsewhere nothing found by flight takes a ship (the station's wall struck at the engine's top speed does not), so that case is an explosion of the chaos run's kind |
| Rivningen's text for a lost ship | "Kom norrifrån…" whatever took the ship, the wave too | not told when the wave takes the ship, which ends the mission; the summary names the wave | `RivningenTest.aShipTheTurretTakesIsToldToComeFromTheNorthAndOneTheWaveTakesIsToldSoInTheSummary` |

- **Bogseringen** names the key in its first text, `start`: the wreck falls, a zone does not move, and no trigger sees a ship near a thing that moves, so "when the ship first comes near the cargo" cannot be told there. The test holds the property that matters to a player who skipped the briefing: the key is on the board before it is needed.
- **The tutorial's briefing, its first step's text and anything its first six seconds show** were not changed; the probe images below confirm it.

### M6, B4's remainder: Budet's box thrown through the belt

- **A watch test** (`BudetTest.theBoxThrownThroughTheBeltAndCaughtBeyondItEarnsNoThirdStar`): hooked as the script hooks it, towed north to y 3 150, 3 250 or 3 350, let go eastward at 150 or 170 e/s before the north belt, the ship round by the gap between the belt and the planet, the box hooked again beyond the belt and carried in by the script.
- **As flown:** won in **4 of 6**, at 47.0 to 96.3 s, **each with two stars**, fuel 14.5 to 18.9 against the third star's 9, no damage. Zones hurt ships only, so the belt lets the box through. It is harder than the mission's way and earns no third star; the test fails if it ever does. Not closed: closing it needs belts that hurt cargo, a change of the simulation's zones.

### M12: the chaos run's script failures

- **The report** `client-core/build/chaos/uppdrag.md` now lists, under each table, the seed of every run lost on the clock after the script took over, with the fuel in the tank and the lives left at the end.
- **Mended, cheap:** `Flight.land` took a ship landed anywhere for one landed on the body asked for; it now asks that the ship stands on that body, and a ship landed elsewhere lifts and flies there (`KometenTest.aShipSetDownOnTheStationIsFlownToTheCometByTheScriptAndTheMissionWon`: set down on the station's pad by hand; before, lost on the clock at 180 s). Budet's script waited for a box that swings round a ship at rest for good to slow under 40 e/s; it now lets go once the box has hung over the drop for a second and a half with the ship at rest, as a person would. `ShippedMissionChaosTest.theScriptWinsTheRunsTheMissionReviewFoundItWaitingInForTheClock` plays Kometen's seed 5003 and Budet's 5009 and 5032 after the short push: each lost on the clock before, each won now.
- **Left:** Krökta skott's seed 5013 (a stone of the harness on the planet's rim in the shots' way) and Tjuven's twelve (the glide's script creeps or stands). Both are script failures, not states of the missions, by the reviewer's reading; mending them is not cheap (the curved fire would have to see a stone, the glide to be searched anew from wherever the chaos leaves the ship).

### M4: Tjuven, corrected

The decision above says that taking the afterburner away from Tjuven, and fuel that does not run out, "were both tried and both left, because the glide's script then no longer found its glide". **The first half could not be reproduced by the reviewer:** with the brake in the afterburner's place the shipped script won, at 26.4 s with three stars; with fuel that does not run out it lost on the clock; with both it won at 32.8 s. The sentence is corrected to that. **Tjuven's equipment is not changed**, for the reviewer's other reason: the guards hear `thrust` and `burst` only, so a brake would be silent and would trim the glide's speed, which is what the window is narrow in. "What could not be fixed as data" above should be read with this: it is the script that small differences tip over, not the mission (25 of 915 nose-and-burn pairs glide in either way).

### The changed missions as they are now

Rows that changed in the table above; goals as there. Every scripted run earns three stars and every optional goal with at least a quarter to spare (the walk asserts it).

| Mission | Clock, lives, equipment | Two stars | Three stars | The scripted run |
|---|---|---|---|---|
| Slungan | **195 s**, 3, afterburner; no bombs; fuel that does not run out | 120 s, damage 60 | 61 s, damage 10 | 45.8 s, no damage |
| Bärgning | 150 s, 3, brake; **no weapon fires** | 130 s, damage 80 | 82 s, fuel 41, damage 20 | 58.7 s, fuel 29.5, no damage |
| Rivningen | 110 s, 2, afterburner; three bombs; **fuel that does not run out** | 90 s, damage 60 | 46 s, damage 10 (**no fuel limit**; was 52) | 34.7 s, no damage, fuel not counted |
| Krökta skott | 120 s, 3, brake; **the turret's hull 90** | 75 s, damage 60 | 43 s, fuel 7, damage 10 | 32.2 s, fuel 5.1, no damage |

Övningen, Budet, Bogseringen, Kometen, Samlaren and Snålskjuts changed in their texts and events only; their numbers are as in the table above (scripted runs 72.0, 40.5, 32.5, 44.4, 38.8 and 34.2 s, read again on the final files). Tjuven did not change.

### The shortcut table: new and corrected rows

| Mission | Shortcut | Result | Test |
|---|---|---|---|
| Bärgning | the capsules shot home, the star's order and the reverse | **closed** (won at 68.6 s with three stars before) | `BargningTest.theCapsulesAreNotShotHomeInTheStarsOrderOrTheReverseNoShotIsFiredAndNoneComesHome` |
| Bärgning | a falling capsule held up or driven out by shots or a bomb | **closed**: no weapon fires (was "not flown, and plausible") | the same |
| Bärgning | a capsule shot out of the liner's zone | closed, now by the lock as well | `BargningTest.noCapsuleIsShotOutOfTheLinersZoneAndOnePushedOutOfItSendsThemAllIntoTheStarsPull` |
| Bärgning | a capsule rammed out of the liner's zone from outside | does not work: the ship is in the zone, and the capsules sent out, before it is near one | the same |
| Rivningen | the afterburner without end: to the bombing place before the turret turns; outrunning the wave after it went | does not work | `RivningenTest.fuelThatDoesNotRunOutIsNoWayPastTheGuardTurretAndOutrunsNoWaveFromByTheWall` |
| Rivningen | the engine alone, turned at once | wins with three stars: the mission's way, not a shortcut | `RivningenTest.theWaveSparesAPilotWhoTurnsWithinASecondAndAHalfAndTakesOneTwoSecondsLateAfterburnerOrNot` |
| Krökta skott | wrecks' shrapnel | does not win; three wrecks take at most 18 of 90 in the test's 48 runs, 22 in a wider probe, 26 to 30 by the physics review's count (corrects "at most 18 of 60") | `KroktaSkottTest.theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere` |
| Budet | the box thrown through the belt and caught beyond it | wins with two stars as flown (4 of 6), never three | `BudetTest.theBoxThrownThroughTheBeltAndCaughtBeyondItEarnsNoThirdStar` |
| Slungan | waiting for a later pass of the moon | wins on any of three passes, fewer stars the later: the mission's way | `SlunganTest.theClockGivesThreePassesOfTheMoonAScriptHeldBackPastTheSecondStillWinsOnTheThird` |

### The chaos run's counts

From the committed test, as the slow run wrote them to `client-core/build/chaos/uppdrag.md` on the final files (3 min 28 s).

**100 seeds from 9000, 60 s of chaos each, and then the mission's own script:**

| Mission | Over during the chaos | Handed to the script | Tank empty then | Won by the script | Lost after | Wait for the clock, median | The same, tank empty at the end |
|---|---|---|---|---|---|---|---|
| bargning | 13: 4 lost: the event borta, 5 lost: the event i Härden kapsel-1, 4 lost: the event i Härden kapsel-2 | 87 | 0 | 58 | 29: 5 lost: the event borta, 17 lost: the event i Härden kapsel-1, 6 lost: the event i Härden kapsel-2, 1 lost: the event i Härden kapsel-3 | none | none |
| bogseringen | none | 100 | 0 | 100 | none | none | none |
| budet | 51: 51 lost: cargo | 49 | 0 | 36 | 13: 6 lost: cargo, 7 lost: clock | 70 s (7 runs) | none |
| kometen | none | 100 | 0 | 100 | none | none | none |
| krokta-skott | 14: 7 lost: lives, 7 won | 86 | 0 | 66 | 20: 20 lost: clock | 60 s (20 runs) | none |
| ovningen | none | 100 | 0 | 100 | none | none | none |
| rivningen | 55: 7 lost: lives, 19 lost: the event tagen av vågen, 29 won | 45 | 0 | 34 | 11: 2 lost: clock, 8 lost: lives, 1 lost: the event tagen av vågen | 50 s (2 runs) | none |
| samlaren | 36: 24 lost: lives, 12 lost: the event lasten förlorad | 64 | 0 | 59 | 5: 2 lost: lives, 3 lost: the event lasten förlorad | none | none |
| slungan | 1: 1 lost: lives | 99 | 0 | 96 | 3: 2 lost: clock, 1 lost: lives | 135 s (2 runs) | none |
| snalskjuts | 100: 100 lost: fuel goal | 0 | 0 | 0 | none | none | none |
| tjuven | 92: 24 lost: lives, 68 lost: seen | 8 | 6 | 0 | 8: 7 lost: clock, 1 lost: seen | 60 s (7 runs) | 60 s (3 runs) |

Lost on the clock after the script took over (seed, fuel in the tank, lives left): budet 9005 (97, 2), 9009 (6, 3), 9012 (56, 3), 9013 (4, 3), 9042 (61, 3), 9058 (81, 2), 9091 (72, 2); krokta-skott 9000 (62, 3), 9001 (63, 3), 9007 (75, 2), 9014 (59, 3), 9017 (79, 2), 9018 (84, 2), 9019 (93, 2), 9021 (76, 2), 9029 (65, 3), 9033 (82, 1), 9042 (71, 2), 9049 (62, 3), 9051 (69, 3), 9059 (66, 2), 9061 (79, 2), 9070 (76, 1), 9073 (71, 2), 9077 (62, 3), 9097 (92, 1), 9098 (94, 1); rivningen 9005 (100, 2), 9037 (100, 2); slungan 9013 (100, 2), 9049 (100, 2); tjuven 9011 (98, 1), 9014 (77, 1), 9045 (0, 3), 9052 (98, 2), 9055 (7, 1), 9063 (0, 3), 9083 (0, 3). None else.

**40 seeds from 5000, 5 s of chaos each, and then the mission's own script:**

| Mission | Over during the chaos | Handed to the script | Tank empty then | Won by the script | Lost after | Wait for the clock, median | The same, tank empty at the end |
|---|---|---|---|---|---|---|---|
| bargning | none | 40 | 0 | 40 | none | none | none |
| bogseringen | none | 40 | 0 | 40 | none | none | none |
| budet | 3: 3 lost: cargo | 37 | 0 | 30 | 7: 7 lost: cargo | none | none |
| kometen | none | 40 | 0 | 40 | none | none | none |
| krokta-skott | none | 40 | 0 | 39 | 1: 1 lost: clock | 115 s (1 runs) | none |
| ovningen | none | 40 | 0 | 40 | none | none | none |
| rivningen | none | 40 | 0 | 40 | none | none | none |
| samlaren | none | 40 | 0 | 40 | none | none | none |
| slungan | none | 40 | 0 | 40 | none | none | none |
| snalskjuts | 23: 23 lost: fuel goal | 17 | 0 | 1 | 16: 6 lost: clock, 10 lost: lives | 85 s (6 runs) | none |
| tjuven | 5: 5 lost: seen | 35 | 0 | 22 | 13: 12 lost: clock, 1 lost: seen | 115 s (12 runs) | none |

Lost on the clock after the script took over: krokta-skott 5013 (92, 3); snalskjuts 5001, 5009, 5019, 5020, 5031, 5039 (each 98, 1); tjuven 5010 (58, 3), 5012 (57, 3), 5019 (64, 3), 5020 (85, 3), 5021 (76, 3), 5025 (57, 3), 5027 (67, 3), 5030 (57, 3), 5031 (87, 3), 5032 (67, 3), 5034 (74, 3), 5038 (47, 3). None else.

- **What moved since the table above:** Kometen's short run 40 of 40 (was 39; seed 5003); Budet's short run no run lost on the clock (was 2; seeds 5009 and 5032), 30 won (was 28); Rivningen's long run no tank empty (was 38 of 46), 34 won by the script of 45 (was 13 of 46), 2 lost on the clock (was 24); Budet's long run 7 lost on the clock (was 17); Slungan's long run 2 lost on the clock, waiting 135 s at the median, since its clock is longer.
- **Not looked into:** Snålskjuts' six short runs lost on the clock with one life and the meter at 98: the chaos burnt part of what the goal allows, and the script, with less than it needs, waited 85 s. Whether a player who burnt too much on the way can see that the mission is lost before the clock is for the next look at Snålskjuts. Nor the long run's seeds: after 60 s of chaos a mission can stand anywhere.

### Planted faults

Each fault was planted alone in a shipped file, in the form the editor writes, by a script outside the repository that reads the file, changes the one value and writes it back as the editor does; the mission's test class, `ShippedMissionsTest` and `ShippedMissionChaosTest` (its quick seeds and the seeds of M12) were run, the failing tests read from their results, and the file put back. The faults of `0073`, `0075`, `0076` and this note's table above were planted again for every mission whose files changed here, that is all but Tjuven; the campaign's (73.W1–W3, 77.B8, 77.B8b) and Tjuven's (76.T1–T8, 77.H2, 77.B1t) were not, since neither the campaign's nor Tjuven's files changed. The rows `78.` are the new guards.

| Fault planted | Caught by |
|---|---|
| 73.O1 the tutorial's last checkpoint removed | `OvningenTest` (`eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`, `aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon`) |
| 73.O2 the tutorial's gate asks a speed no sling gives (900) | `OvningenTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 73.O3 the tutorial's second step shown from the start | `OvningenTest` (`theTutorialIsWonFromTheMenuOneStepAtATimeEachToldOnTheBoard`, `eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| 73.O4 no pull over the tutorial's pad | `OvningenTest` (`eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| 73.O5 the tutorial's gate asks a speed the engine gives (400) | `OvningenTest` (`theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast`, `eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| 73.O6 the tutorial has one life | `OvningenTest` (`aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon`) |
| 73.O7 the tutorial's stop square takes any speed | `OvningenTest` (`theScriptStopsInTheThirdStepWithTheBrakeAloneAndWithoutABrakeItDoesNotStop`, `eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| 73.O8 the tutorial's lap is no lap (count 0) | `OvningenTest` (8 tests); `ShippedMissionsTest` (7 tests); `ShippedMissionChaosTest` (3 tests) |
| 73.T7 the tutorial's ship without the brake | `OvningenTest` (8 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 77.H5o the tutorial's ship carries its bombs again | `OvningenTest` (`theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast`) |
| 77.H1o the tutorial's no-fire zone does not forbid fire | `OvningenTest` (`theSlingStepIsNotMadeOnTheCannonsRecoilOrABombsBlast`) |
| 77.B6 the tutorial's fifth step has its old hint | `OvningenTest` (`theOrbitStepsHintWorksWhenFollowedAndCoastingAloneAsTheOldHintSaidDoesNot`, `theOrbitStepSaysThatTheLapCountsOnlyInsideTheFaintRingAndALapOutsideItDoesNot`) |
| 78.O1 the tutorial's fifth step does not name the ring (0077's text) | `OvningenTest` (`theOrbitStepSaysThatTheLapCountsOnlyInsideTheFaintRingAndALapOutsideItDoesNot`) |
| 73.S1 Slungan's gate asks a speed the moon does not give (700) | `SlunganTest` (4 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 73.S2 Slungan's gate asks a speed the engine gives (440) | `SlunganTest` (4 tests) |
| 73.S3 Slungan has no clock | `SlunganTest` (`aGateMissedIsNoLockTheMoonComesRoundAgainAndTheClockEndsItOtherwise`, `theClockGivesThreePassesOfTheMoonAScriptHeldBackPastTheSecondStillWinsOnTheThird`) |
| 73.S4 Slungan's moon pulls as weakly as its planet | `SlunganTest` (4 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 77.H5 Slungan's ship carries its bombs again | `SlunganTest` (`aBombsBlastBehindTheShipIsNoMoonTheGateIsNotPassedOnIt`) |
| 77.B1s Slungan's fuel runs out again | `SlunganTest` (`neitherTheCannonsRecoilNorTheAfterburnerTakesTheShipThroughTheGateWithTheMoonAway`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 78.S1 Slungan's clock is 125 s again | `SlunganTest` (`theClockGivesThreePassesOfTheMoonAScriptHeldBackPastTheSecondStillWinsOnTheThird`) |
| 78.S2 no text for a ship that stands on the moon | `SlunganTest` (`aShipStandingOnTheMoonIsToldThatTheAfterburnerLiftsItAndItDoes`) |
| 73.N1 Snålskjuts limits no fuel | `SnalskjutsTest` (`snalskjutsIsWonFromTheMenuOnTheFuelItAllows`, `burningMoreThanTheGoalAllowsLosesTheMission`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 73.N2 Snålskjuts' lane asks a speed its fuel cannot give (700) | `SnalskjutsTest` (`snalskjutsIsWonFromTheMenuOnTheFuelItAllows`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.N3 Snålskjuts has no clock | `SnalskjutsTest` (`allTheFuelBurntStraightForTheLaneComesThereTooSlowAndTheMissionEndsLost`) |
| 73.N4 Snålskjuts allows fuel enough to go straight (4) | `SnalskjutsTest` (`theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`, `allTheFuelBurntStraightForTheLaneComesThereTooSlowAndTheMissionEndsLost`) |
| 77.H1 Snålskjuts' no-fire zone does not forbid fire | `SnalskjutsTest` (`theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`) |
| 77.H1b Snålskjuts' no-fire zone ends at the field's edge | `SnalskjutsTest` (`theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`) |
| 77.B1j Jätten's ground does no harm | `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 78.N1 Snålskjuts' goal writes 2,5 again | `ShippedMissionsTest` (`everyShippedMissionsTextFitsTheBoardAndWritesItsDecimalsAsTheDisplayDoes`) |
| 73.B1 Budet's cargo is to be left where it starts | `BudetTest` (`aCargoLeftShortOfTheStationIsNotDeliveredAndCanBeFetchedAgain`, `budetIsWonFromTheMenuWithTheCargoCarriedOnTheTetherPastThePlanet`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`, `theScriptWinsTheRunsTheMissionReviewFoundItWaitingInForTheClock`) |
| 73.B2 Budet's cargo cannot be hurt | `BudetTest` (`theCargoIsFragileThrownAtThePlanetItBreaksAndTheMissionIsLost`) |
| 73.B3 Budet's cargo lies under the quay, out of the tether's sight | `BudetTest` (4 tests); `ShippedMissionsTest` (`everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked`, `everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`theScriptWinsTheRunsTheMissionReviewFoundItWaitingInForTheClock`) |
| 73.B4 Budet takes a cargo however damaged | `BudetTest` (`theCargoIsFragileThrownAtThePlanetItBreaksAndTheMissionIsLost`) |
| 73.B5 Budet's cargo is too heavy to carry there in time (mass 400) | `BudetTest` (4 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`, `theScriptWinsTheRunsTheMissionReviewFoundItWaitingInForTheClock`) |
| 77.B4 Budet's belts do no harm | `BudetTest` (`theWayRoundOutsideThePlanetsPullIsClosedTheBoxIsCarriedWhereThePlanetPullsAtIt`) |
| 77.B4b Budet's belts end at the field's edge | `BudetTest` (`theWayRoundOutsideThePlanetsPullIsClosedTheBoxIsCarriedWhereThePlanetPullsAtIt`) |
| 78.B1 Budet's board names no tether key at the quay | `ShippedMissionsTest` (`everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked`) |
| 78.B2 Budet's third star allows 20 units of fuel | `BudetTest` (`theBoxThrownThroughTheBeltAndCaughtBeyondItEarnsNoThirdStar`) |
| 75.G1 Bogseringen's wreck is too heavy to tow there in time (mass 400) | `BogseringenTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 75.G2 Bogseringen's wreck is lighter than the ship (mass 3) | `BogseringenTest` (`withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`, `bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`) |
| 75.G3 Bogseringen has no clock | `BogseringenTest` (3 tests) |
| 75.G4 Bogseringen's planet hardly pulls (surface gravity 1) | `BogseringenTest` (`withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`, `bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`) |
| 75.G5 Bogseringen's wreck is not put back when it strikes | `BogseringenTest` (`hookedInPassingAtSpeedTheRopeBreaksOnTheHeavyWreckWhichIsThenFetchedAgain`, `withTheWreckOnTheTetherTheEngineIsTooWeakNearThePlanetAndAPilotWhoWaitsCannotStopIt`) |
| 75.G6 Bogseringen's wreck starts outside the planet's pull and never falls | `BogseringenTest` (4 tests); `ShippedMissionsTest` (`everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked`) |
| 75.G7 Bogseringen's wreck is to be left on the planet's ground | `BogseringenTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 77.B5 Bogseringen's planet pulls by the square of the distance again | `BogseringenTest` (`bogseringenIsWonFromTheMenuWithTheWreckTowedOutOfThePlanetsPull`) |
| 78.G1 Bogseringen's start text names no tether key (its old text) | `ShippedMissionsTest` (`everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked`) |
| 75.A1 Samlaren asks for more crystals than there are (17) | `SamlarenTest` (4 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 75.A2 Samlaren asks for one crystal | `SamlarenTest` (`atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`, `anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock`) |
| 75.A3 Samlaren has no clock | `SamlarenTest` (`atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`, `anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock`) |
| 75.A4 Samlaren's giant pulls less than the engine gives at the ring (150) | `SamlarenTest` (`aShipTakenByTheGiantWithTheCrystalsOnBoardIsNoWayHomeTheMissionIsLost`, `atTheRingTheGiantPullsHarderThanTheEngineGivesAndStoppingForACrystalCostsTheShip`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 75.A5 Samlaren's atmosphere does no harm | `SamlarenTest` (3 tests); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 77.B2 In Samlaren a ship lost with crystals on board costs a life only | `SamlarenTest` (3 tests) |
| 77.B2b In Samlaren what is on board is not forgotten at the base | `SamlarenTest` (`anEmptyShipLostComesBackOneLostWithCrystalsEndsItAndOneThatKeepsAwayLosesByTheClock`) |
| 78.A1 Samlaren's summary does not name the rule (its old words) | `SamlarenTest` (`aShipTakenByTheGiantWithTheCrystalsOnBoardIsNoWayHomeTheMissionIsLost`) |
| 75.B1 Bärgning's capsules are too heavy to tow in time (mass 400) | `BargningTest` (5 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 75.B2 Bärgning's capsules are never sent out | `BargningTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.B3 Bärgning has no clock | `BargningTest` (`eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`, `twoCapsulesInTheSickBayAndTheThirdHeldInSafetyButNeverLeftEndsWithTheClock`) |
| 75.B4 Bärgning's star hardly pulls (surface gravity 5) | `BargningTest` (`eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`, `theCapsulesAreSentOutOnceAndAShipBackAtTheLinerDoesNotPutThemBack`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 75.B5 In Bärgning a capsule that falls into the star ends the mission won | `BargningTest` (`theCapsulesAreNotShotHomeInTheStarsOrderOrTheReverseNoShotIsFiredAndNoneComesHome`, `eachCapsuleFallsIntoTheStarOnItsOwnTimeAndTheLastToFallFetchedFirstLosesTheFirst`) |
| 75.B6 In Bärgning the events for a capsule at the star's ground watch the liner's zone | `BargningTest` (4 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 75.B7 In Bärgning the event for a capsule lost watches the third capsule only | `BargningTest` (`aCapsuleLostOverTheFieldsEdgeEndsTheMissionAtOnce`) |
| 77.H3 Bärgning's capsules are sent out only when the ship comes to the liner | `BargningTest` (`noCapsuleIsShotOutOfTheLinersZoneAndOnePushedOutOfItSendsThemAllIntoTheStarsPull`) |
| 77.H3b Bärgning's capsules are sent out by the counter again, not the flag | `BargningTest` (`theCapsulesAreSentOutOnceAndAShipBackAtTheLinerDoesNotPutThemBack`) |
| 78.R1 Bärgning's no-fire zone does not forbid fire | `BargningTest` (3 tests) |
| 78.R2 Bärgning's no-fire zone ends at the field's edge | `BargningTest` (`theWeaponsAreLockedBeyondTheFieldsEdgeTooWhereTheCannonStillReachesTheStar`) |
| 75.K1 Kometen's comet goes faster than a ship can fly (6 s a lap) | `KometenTest` (6 tests); `ShippedMissionsTest` (`everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked`, `everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`, `theScriptWinsTheRunsTheMissionReviewFoundItWaitingInForTheClock`) |
| 75.K2 Kometen's comet goes slower than a landing allows (600 s a lap) | `KometenTest` (`theCometGoesFasterThanALandingAllowsAndItsOwnPullCarriesTheProbeAlong`, `kometenIsWonFromTheMenuByLandingOnTheMovingCometAndLiftingWithTheProbe`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.K3 Kometen has no clock | `KometenTest` (`aProbeLostIsPutBackInTheCometsWayAndTakenUpAgainAndAnIdlePlayerLosesByTheClock`) |
| 75.K4 Kometen's comet hardly pulls (surface gravity 1) | `KometenTest` (4 tests); `ShippedMissionsTest` (`everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked`, `everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.K5 Kometen's first goal asks for no landing | `KometenTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 75.K6 Kometen's goal for the probe is shown from the start | `KometenTest` (`theCometGoesFasterThanALandingAllowsAndItsOwnPullCarriesTheProbeAlong`, `aProbeFetchedWithoutLandingDoesNotCountUntilTheShipHasStoodOnTheComet`) |
| 78.K1 Kometen's star takes a ship and the comet's text is told | `KometenTest` (`aShipLostToTheCometOrToTheStarsHeatIsToldWhatTookItAndOneLostElsewhereIsToldNoCause`) |
| 78.K2 Kometen's flag for the comet's way is never set | `KometenTest` (`aShipLostToTheCometOrToTheStarsHeatIsToldWhatTookItAndOneLostElsewhereIsToldNoCause`) |
| 78.K3 Kometen's landing text names no tether key (its old words) | `ShippedMissionsTest` (`everyCargoMissionNamesTheTethersKeyOnTheBoardBeforeTheCargoIsFirstHooked`) |
| 76.K1 the turret takes more hits than the clock gives time for (hull 100 000) | `KroktaSkottTest` (`theMissionEndsWhenItsTimeIsUpAndAShipLostComesBackInTheShadow`, `kroktaSkottIsWonFromTheMenuByShotsBentRoundThePlanet`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.K2 a jammed zone does not jam (the north one) | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`, `whereTheTurretSeesTheShipItCannotFireAndTheTurretDoes`) |
| 76.K3 Krökta skott has no clock | `KroktaSkottTest` (`theMissionEndsWhenItsTimeIsUpAndAShipLostComesBackInTheShadow`) |
| 76.K4 the planet hardly pulls (surface gravity 5) | `KroktaSkottTest` (3 tests); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`, `everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`theRunsRuleSeesAShipLeftStandingOnAPlanetWhoseGroundDoesItNoHarm`, `everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.K5 the turret stands beside the planet's shadow | `KroktaSkottTest` (5 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.K6 a soft edge, beyond which nothing is jammed | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`) |
| 76.K7 a smaller planet (radius 110), which hides less | `KroktaSkottTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K8 the mast cannot be destroyed (hull 0) | `KroktaSkottTest` (9 tests); `ShippedMissionsTest` (6 tests); `ShippedMissionChaosTest` (3 tests) |
| 77.H4 the turret's close defence does no harm | `KroktaSkottTest` (`eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`, `theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere`) |
| 77.H4b the turret's close defence is weak (60 a second) | `KroktaSkottTest` (`eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`, `aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost`) |
| 77.M1 the radar mast stands beside the turret again | `KroktaSkottTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 77.B1k Svartklotet's ground does no harm | `KroktaSkottTest` (`aShipThatComesToRestOnThePlanetIsLostAndComesBackAndDoesNotStandThereToTheClock`, `eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`); `ShippedMissionChaosTest` (`theRunsRuleSeesAShipLeftStandingOnAPlanetWhoseGroundDoesItNoHarm`) |
| 78.K4 a ship lost in the close defence is told the turret's text | `KroktaSkottTest` (`eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`, `aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost`) |
| 78.K5 the flag for the ground is never set | `KroktaSkottTest` (`eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`) |
| 78.K6 the flag for the close defence is never cleared | `KroktaSkottTest` (`aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost`) |
| 78.K7 the turret's hull is 60 again | **not caught** |
| 76.R1 the second barrel stands out of the first one's reach | `RivningenTest` (9 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.R2 the reactor stands by the north wall, within a bomb's reach from outside | `RivningenTest` (10 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.R3 Rivningen has no clock | `RivningenTest` (`cannonAndBombsStraightAtTheBunkerLeaveItStandingAndTheClockEndsTheMission`, `fuelThatDoesNotRunOutIsNoWayPastTheGuardTurretAndOutrunsNoWaveFromByTheWall`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.R4 the first barrel stands too deep for a bomb on the wall | `RivningenTest` (9 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.R5 the reactor's blast is a barrel's (strength 900) | `RivningenTest` (5 tests) |
| 76.R6 a gap in the bunker's east wall | `RivningenTest` (`noShotAndNoBombReachesTheReactorFromOutsideAndTheChainDoes`) |
| 76.R7 the guard turret sees all round | `RivningenTest` (9 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.R8 the barrels are weak (strength 320) | `RivningenTest` (9 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`) |
| 76.R9 the mission is won when the bunker goes, with no wave to get clear of | `RivningenTest` (5 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 77.B3 Rivningen's reactor is as weak as it was (strength 9 000) | `RivningenTest` (4 tests) |
| 77.B3b In Rivningen a ship the wave takes costs a life only | `RivningenTest` (4 tests) |
| 77.B3c In Rivningen the reactor's wave wins the goal for the turret | `RivningenTest` (`theReactorsWaveDoesNotWinTheOptionalGoalForAPilotWhoLeftTheGuardTurretStanding`) |
| 78.V1 Rivningen's fuel runs out again | `RivningenTest` (`theAfterburnerPressedBurstAfterBurstLeavesNoShipDryAndAdriftTheScriptWinsFromThere`, `theWaveSparesAPilotWhoTurnsWithinASecondAndAHalfAndTakesOneTwoSecondsLateAfterburnerOrNot`) |
| 78.V2 Rivningen's text for a lost ship is told when the wave takes it | `RivningenTest` (`aShipTheTurretTakesIsToldToComeFromTheNorthAndOneTheWaveTakesIsToldSoInTheSummary`) |
| 78.V3 Rivningen's summary says the depot stands (its old words) | `RivningenTest` (`aShipTheTurretTakesIsToldToComeFromTheNorthAndOneTheWaveTakesIsToldSoInTheSummary`) |

**The count.** 106 faults were planted: 86 of the earlier tables and 20 for the new guards. 105 were caught.

- **Not caught: 78.K7, the turret's hull back at 60.** No test asks for 90: three wrecks leave more than half of 60 too in every run measured. The 90 is a margin against the physics review's count, not a guard; it is said here so that nobody takes it for one.
- **Three faults were not caught at first** and a test was added for each, then planted again and caught: 77.H3b (the capsules sent out by the counter: a ship that came back to the liner before bringing a capsule in put them back where they were sent out from; `BargningTest.theCapsulesAreSentOutOnceAndAShipBackAtTheLinerDoesNotPutThemBack`), 78.R2 (Bärgning's lock ending at the field's edge: a shot flies 1 800 e and the star stands 1 400 e from the east edge; `BargningTest.theWeaponsAreLockedBeyondTheFieldsEdgeTooWhereTheCannonStillReachesTheStar`), 78.K6 (the flag for the close defence never cleared: every later ship told it was burnt there; `KroktaSkottTest.aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost`). Bärgning's and Krökta skott's faults were then all planted again with the final tests; their rows are from that run.
- **Three are refused before any test flies,** as before: 73.O8, 76.K8, and, not planted here, 77.B8b.
- **The script's own faults** were not planted: `Flight.land` and Budet's letting go were each seen failing in their tests (the station's pad; seeds 5003, 5009 and 5032) before they were mended.

### What was not fixed, and why

- **Budet's box through the belt** (M6): watched, not closed; it needs zones that hurt cargo, a change of the simulation.
- **Krökta skott's seed 5013 and Tjuven's twelve seeds:** script failures, not cheap to mend (above).
- **"Still standing on the moon"** cannot be told: no trigger sees a ship lift off, and no zone follows a moon.
- **Bogseringen's key** is in the first text, not in one shown when the ship comes near the wreck: no trigger sees a ship near a thing that moves.
- **Kometen's probe put back just behind the comet** is still dragged off (N12); only the text was changed. A put-back that waits while its place lies in a moving body's pull is a new rule of the simulation.
- **The turret's hull at 90 is a margin, not a guard:** no test fails with it back at 60 (planted, 78.K7), since every measured three wrecks leave more than half of 60 too. The reason for it is the physics review's count.
- **A ship lost on Krökta skott's walls** is told `igen`, whose words name no cause ("Skeppet gick förlorat. Håll dig i skuggan…").

### Consequences

- **Tests added** (`client-core`): eighteen, named above; two rewritten (Bärgning's H3, the ramming test's lines), one moved (Rivningen's loss text into `MissionRun.toldAtTheLoss`). `quick` took 68 s on the builder's machine with them; the slow run 3 min 28 s.
- **Probe images:** `./gradlew :client-gdx:renderProbe` was run on the final files, and the six approved images named for this part (`editor-mission.png`, `game-campaign.png`, `game-briefing.png`, `game-map.png`, `game-tutorial.png`, `editor-campaign.png`) have the sums they had: none moved.
- **How the levels look** has changed and was not looked at: Bärgning's level has the outline of a locked level 1 200 e outside the field; Kometen's has a plain outline round Glöden, just outside its own ring of heat.
- **Not shown by a test, and not to be judged by the builder:** whether the new texts are read in time and understood; whether the faint ring is seen; whether a beginner finds the afterburner on the moon from the text; whether nine hits on the turret are too many by hand; whether Bärgning without weapons is fun; how the wave's push feels; sound.

### Questions for the customer, new and corrected

- **Question 7, corrected:** Rivningen: staying where one bombed from is the end. A pilot who turns away in the moment the bomb is let go is clear on the engine alone, unhurt and with every star; the afterburner forgives a second's delay; from two seconds late nothing gets clear. The wave throws a ship that got away out of the field at some 800 to 1 070 e/s (the physics review's N14). Is that the mission wanted? And its fuel now does not run out either: two of the three afterburner missions have fuel without end (question 8).
- **15. A decimal comma or a point on screen?** The display writes numbers with decimals with a point (`bränsle 3.5`, `tid 1.3 s`), and the missions' texts now do too (P22). Shall the Swedish interface write a comma?
- **16. Bärgning's weapons are locked over the whole level**, so that no shot can push a capsule home. Is a rescue mission without weapons the one wanted, or a limit on the capsules' damage, or capsules that shots do not push?
- **17. Krökta skott's turret takes nine hits** (hull 90, was 60), so that three wrecks leave more than half of it. Or shall a wreck's shrapnel not hurt a turret at all (question 3)?
- **18. Slungan's clock is 195 s:** three passes of the moon, the third for one star. Long enough, or too long for the first mission after the tutorial?
- **19. Budet's box thrown through the belt** wins with two stars. Leave it, or shall the belts hurt cargo as they hurt ships?

## Addendum 2026-12-04: after the third mission review

The mission review's third round (`docs/waves/W7/banor-runda-3.md`) found no obstacle and no lock, three defects (D4–D6) and five notes (M15–M19). This addendum says what was done with each. As before: mission and level files in the form the editor saves (`ShippedMissionsTest` checks it byte for byte), and the tests; no `api` package, no file format, no code of the game, no scripted pilot and nothing in the simulation changes. One line of the playtest protocol is corrected (below). **FX_R09.16 stays in progress.**

The rule is the rule above: the reviewer's flight first, as a permanent test run on the shipped files, and then the fix. Every number below was read from a test or from a temporary probe on the files named; probes are not in the repository.

### D4 Bärgning: capsules rammed home. Not closed: the format cannot tell a towed capsule from a pushed one

- **The flight, as a test** (`BargningTest.capsulesRammedHomeUnhurtWinInTheStarsOrderTheFormatCannotTellThemFromTowedOnes`): to the liner, so that the capsules are sent out; then for each capsule in turn a point 70 e behind it on the side away from the sick bay, at its own velocity, and from there straight at it, faster than it by 50, 70 or 95 e/s, until it flies homeward; then the mission's own script, which catches them on their way and lets them go in the sick bay. In the star's order, and at 95 in the reverse. And once more at 95 with each capsule hooked as soon as it is struck and towed in before the next. (The reviewer went to a point on the star's side; this pilot comes from where the sick bay is not. Same family, other numbers.)
- **On the shipped files** (Bärgning's files did not change, so this is also after):

  | Rammed | Result | Capsules' hull | Shots |
  |---|---|---|---|
  | 50 e/s faster, the star's order | won at 75.7 s, **three stars** | 100, 100, 100 | 0 |
  | 70 e/s faster, the star's order | won at 61.2 s, **three stars** | 100, 100, 100 | 0 |
  | 95 e/s faster, the star's order | won at 85.1 s, two stars | 100, 100, 100 | 0 |
  | 95 e/s faster, the reverse | lost at 40.6 s | | 0 |
  | 95 e/s faster, each hooked at once and towed in | won at 73.7 s, **three stars** | 100, 100, 100 | 0 |

  The script wins at 58.7 s. The test asserts these outcomes, so that a change to them is seen; it is a watch, not a guard.
- **What the format can see.** A cargo is delivered only when the tether's key lets it go in the zone (`0068`), so the reviewer's "a capsule delivered while not held does not count" is already the rule, and does not close this: the rammed capsules are caught and let go with the tether. Nor is the sick bay reached by drifting. What the format can say is whether a capsule is on the tether *at a moment*: a zone trigger may name a capsule, the condition "has" holds while the tether holds it, and a flag set by one event and read by the next gives its negation. So "a capsule that leaves the star's pull not on the tether loses the mission" can be written in data.
- **Weighed and not built.** In a probe that logged each capsule's crossing of the pull's edge (2 500 e from the star), the first two capsules rammed loose crossed it off the tether (the third was hooked by the script before it crossed), so such an event would end the reviewer's flight. But the flight that hooks each capsule as soon as it is struck crossed the edge on the tether every time and wins with three stars (73.7 s): the format sees whether a capsule is held, not how it got its speed. And the capsules are sent out 40 to 250 e inside the pull's edge (`kapsel-3` at 2 460 e of 2 500), so a capsule nudged across it, by a bump or the ship's jet, would lose the mission with nothing done wrong. It would trade a narrow shortcut for an unfair loss and leave the family open. Not built; and, as asked, nothing was made up in data that the format cannot tell. The guard was reasoned from the logged crossings, not flown.
- **Corrected.** The second addendum's D3 says that the weapons' lock "closes the family" and that "no capsule comes home without being towed". Both are wrong: the lock closes shots and bombs; the ship's hull still pushes a capsule home, unhurt below about 114 e/s of closing speed (the reviewer's sum from `LooseCollisions`; flown here at 120 e/s faster, one capsule took 13 points). The shortcut table's row for Bärgning gets the row below. Question 16 is corrected below, and question 20 is new.
- **Seen on the way, not fixed:** the counter `räddade` counts every let-go in the sick bay, not each capsule. When the script, after the rams, hooked a capsule lying in the bay and let it go again, "Två i säkerhet" was told with one capsule in. A person would seldom do that; the texts `en` and `två` would need a counter per capsule.

### D5 Slungan: the moon's text started again at every landing

- **The test** (`SlunganTest.aPilotWhoTapsTheEngineOnTheMoonSeesTheMoonsTextTypedOutWholeOnTheBoard`): from the menu, landed on the moon, then the engine outward for 20 frames of every 60 for 25 s, the board read every frame; then off the moon on the afterburner, and the script.
- **Before:** 25 landings; the text was begun 26 times and never stood whole (0.00 s); the most shown was "Står skeppet på Månen? Där drar den hår". (The reviewer: begun 26 times, never past about 40 characters.)
- **What was done:** the event `på månen` no longer repeats: the text is told once per mission, three seconds after the first landing on the moon. Nothing sees a ship leave the moon (no trigger for it, and no zone follows a moving body), so "once per stay" cannot be said in data.
- **After:** 25 landings; the text was begun once and stood whole on the board for 22.4 s.
- **M16:** the text still comes three seconds after a landing the ship has already left, once now. Harmless, as the reviewer said. **Not fixed:** `tips` at 70 s replaces the moon's text, so a player still standing on the moon then reads "Flyg tillbaka, vänta in den". Nothing sees that the ship stands on the moon at 70 s.

### D6 Snålskjuts: a missed sling ran silently to the clock

- **The tests.** `SnalskjutsTest.aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy` flies the reviewer's N1: the script's own push south, then the rest of what the goal allows burnt along the flight from a fixed time *t* = 8, 9 … 40 s instead of at the nearest point, until 2.4 is burnt. Each try must be won, or end before the clock: the ship strikes the giant (one life; the summary names it), or the board's last text is one that says why the try is over and stood at least five seconds before the end. The text `runt` may be told only to a ship at 450 or more. `aShipThatComesIntoTheLaneTooSlowIsToldSoAndTheTryEnds` flies the burn from 16 s, which comes out of the pull at 455 e/s, and holds the brake in front of the lane until the allowance is spent.
- **Before (the shipped files):** 15 won (*t* 16–30 s, at 33.8–62.0 s); 4 struck the giant (12, 13, 33, 34 s); **14 lost on the clock** at 90 s (8–11, 14, 15, 31, 32, 35–40 s); `runt` told at 324 to 351 e/s in 9 tries (32–40 s). (The reviewer's own pilot: 15, 6 and 12; this one is a copy of the recipe, and a burn time moves an outcome by a second.)
- **What was done** (`levels/jatten.json` and `missions/snalskjuts.json`):
  - **Open space as zones.** `utanför draget i norr` and `utanför draget i söder` together cover the field and 1 200 e beyond it outside a 32-cornered circle 5 030 e round Jätten, whose every side lies outside the pull's range of 5 000 e. There nothing pulls, so a ship's speed above the soft cap falls back to 450 and no lower, and the engine does not raise it above 450 (FX_R04.15: the cap plus the escape speed, which is 0 there). Two more zones, `inre draget` (4 000 e) and `nära Jätten` (3 000 e), sixteen corners each.
  - **Out of the pull too slow** (`sakta`): a ship that comes into open space below 450 is told "Ute ur Jättens drag i under 450. Här ute ger motorn inte mer än 450, och fyrleden kräver minst det. Försöket är över." The speed is judged by a speed trigger on the same zone and step: one event sets a flag at 450 or more, and the next, on entering the zone, reads it. Going back into the pull clears the flag, so each exit is judged.
  - **Back toward the giant after the pass** (`tillbaka`): once the ship has gone out from within 3 000 e of the giant (its pass is made), coming back within 4 000 e from beyond it, or within 3 000 e, is told "Skeppet missade fyrleden och faller tillbaka mot Jätten. Ett försök är ett varv förbi Jätten: det här är över."
  - **Into the lane too slow** (`leden`): "In i fyrleden i under 450: för sakta. Försöket är över. Bränn resten när du är som närmast Jätten." Judged as above, by a speed trigger on the lane.
  - **Each of the three** sets a flag that keeps the others quiet and starts a timer; six seconds later an event ends the mission lost. The text, at most 117 characters, is typed in under three seconds at the board's 40 a second, and stands three more before the results. A loss at once would put the summary over it unread.
  - **`runt`** is told the first time the ship comes into open space at 450 or more, no longer at the sling: "Ute ur Jättens drag i minst 450! Här ute sjunker farten inte under det: går banan mot fyrleden räcker den." The sling is still the optional goal, ticked in the list of goals.
  - **The meter** (the reviewer's 98): the text at the burn, `djupet`, ends "Mätaren får visa 98, inte 97." The tank starts at 100, the display writes it in whole numbers rounding half up, and what the goal allows leaves 97.5, which shows as 98, while anything less shows as 97 (the table test asserts this from `Texts.number`).
  - **The summary of a loss** names the speed, the meter and the giant: "Ut ur Jättens drag och in i fyrleden krävs minst 450, och mätaren får inte gå under 98. Knuffa kort söderut, fall under Jätten, sikta bredvid den, inte på den, och gasa först när du är som närmast den." **The briefing** ends: "Ett försök är ett varv förbi Jätten: lämnar skeppet dess drag under 450, eller faller tillbaka mot den, är försöket över."
- **After:** 15 won, at the same times; 14 told `sakta` (8–15 and 35–40 s), ended at 30.9–53.4 s; 3 told `tillbaka` (31–33 s), ended at 59.9–61.7 s; the burn from 34 s, out of the pull at 450.4 e/s, struck the giant at 60.3 s. None on the clock; `runt` only at 450 or more. The braked try came into the lane at 439 e/s with 2.47 burnt, was told `leden`, and ended at 55.2 s.
- **How far the texts are true.**
  - `sakta`: "Här ute ger motorn inte mer än 450" is the soft cap. The lane asks *at least* 450, and the engine can bring a ship to the cap itself: a ship out of the pull at, say, 446 with some of the allowance left might top up to exactly 450 in open space. The rule ends that try all the same. Not flown.
  - `tillbaka` is a rule, not physics: a ship that came out at the lane's speed and falls back keeps that speed out of the pull, and could in principle come out toward the lane on a later pass, or off the soft edge. The briefing says that a try is one pass. Two winners went back into the pull after leaving it (the burns from 16 and 30 s, to 4 638 and 4 882 e from the middle); 4 000 e leaves them alone.
  - A ship on a closed orbit that after its pass neither goes out beyond 4 000 e nor comes back within 3 000 e is not ended before the clock. None was flown.
- **The chaos run's six seeds** (the reviewer's task 4): with the rule as first built (back toward the giant only after coming out of the pull fast), the slow run ended five of them by `sakta`; seed 5019 still went to the clock: a closed orbit out to 4 204 e and back, never leaving the pull. The rule was then widened to the pass as above. **A test now flies the six** with the chaos run's own rule (`ShippedMissionChaosTest.noTryOfSnalskjutsLeftByTheShortPushWaitsForTheClock`): on the files before this change all six were lost on the clock with the meter at 98; now each ends by the event `slut`: 5001, 5009, 5020, 5031 and 5039 told `sakta` and ended at 42.7, 49.8, 17.5, 23.2 and 45.1 s, and 5019 told `tillbaka` and ended at 74.2 s (a probe's numbers). The final slow run is below.
- **The premise of `sakta`, as a test** (`SnalskjutsTest.theZonesOfOpenSpaceLieWhereTheGiantDoesNotPullAndCoverTheFieldBeyondItsPull`): every side of the two zones lies outside the giant's range, and every place of the field beyond the range, but for a strip of 50 e along it, lies in one of them (a grid of 100 e).

### M15: the turret's hull, corrected

The second addendum's N15 says "the cannon takes 10 a hit, so the turret wants nine hits where it wanted six", and question 17 "takes nine hits". A hit takes **15**: the cannon's 10 and about 5 of the shot's impact at 630 e/s (the reviewer measured it on the script: 90 → 75 → 60 → 45 → 30 → 15 → gone). **Hull 90 is six hits, where hull 60 was four.** The margin against wrecks, which is what the 90 is for, is as that addendum says. Question 17 is corrected below.

### M18: Krökta skott's hint and its summary

- **The hint waits** (`KroktaSkottTest.theHintAtFortySecondsWaitsUntilALossTextHasStoodLongEnoughToBeRead`): a ship flown into the turret's sight so that it is lost a little before 40 s, and the next kept at the start. **Before:** lost at 38.51 s, the hint told at 39.99 s, 1.48 s after `igen`. **What was done:** a ship lost sets a flag and starts a timer of five seconds that clears it; `tips` is judged every whole second from 40 s and told once the flag is clear. **After:** the hint at 43.99 s, 5.48 s after the loss; with no ship lost, at 40 s as before. A loss text is still replaced by `störd` when the next ship flies into a jamming zone, which is the pilot's own doing.
- **The summary** (`theSummaryOfALostMissionNamesEveryWayItIsLost`): the third ship lost ends the mission at once, so the summary is what the player reads after it. It is one text for every loss and cannot know which took the last ship, so it names each: "Tornet står kvar. Antingen tog tiden slut, eller gick alla tre skeppen förlorade: i närförsvaret, mot Svartklotets yta, i tornets eld eller mot banans kant. Stanna i skuggan, sikta strax utanför planetens kant och låt gravitationen böja skotten." From the menu, three ships lost on the ground, the results with the summary typed out fit both windows.

### M16, M17 and M19

M16 is under D5. M17 (the chaos seeds of Krökta skott and Tjuven) names script failures and the harness's own stones, not states of the missions; nothing was done. M19: every text of the eleven missions is still 125 characters or fewer (the walk asserts it); the longest new one is `djupet`, 121.

### The playtest protocol

`docs/waves/W7/spelprov.md` line 464 said of Snålskjuts "One life: every failure ends the try", which the reviewer found untrue. It now says what ends a try (the allowance, the giant, and the three texts above, six seconds after the text), and that a ship on a wide closed orbit can still wait for the clock; and that the text before the burn names the meter's 98. Nothing else in `docs/waves/` was changed.

### The changed missions as they are now

| Mission | Clock, lives, equipment | Two stars | Three stars | The scripted run |
|---|---|---|---|---|
| Slungan | 195 s, 3, afterburner; no bombs; fuel that does not run out | 120 s, damage 60 | 61 s, damage 10 | 45.8 s, no damage |
| Snålskjuts | 90 s, 1, brake; no weapon fires; **a try ends six seconds after the board says why it is over** | 80 s, damage 50 | 45 s, damage 20 | 34.3 s, fuel 2.4, no damage |
| Krökta skott | 120 s, 3, brake; the turret's hull 90 (six hits) | 75 s, damage 60 | 43 s, fuel 7, damage 10 | 32.2 s, fuel 5.1, no damage |

Snålskjuts' scripted run was 34.2 s in the tables above; read on the files before this change it is 34.3 s too, so the change did not move it. Its script's `runt` comes at 34.0 s, out of the pull, where it came at 28.8 s, at the sling. Bärgning did not change: 58.7 s, fuel 29.5, no damage. Every scripted run still wins with three stars and every optional goal, a quarter or more to spare (the walk asserts it).

### The shortcut table: new and corrected rows

| Mission | Shortcut | Result | Test |
|---|---|---|---|
| Bärgning | the capsules rammed home with the hull, below the speed at which a strike hurts | **open, watched**: wins with three stars in the star's order, loose or hooked at once; the reverse order loses (corrects "closed" for the family of D3) | `BargningTest.capsulesRammedHomeUnhurtWinInTheStarsOrderTheFormatCannotTellThemFromTowedOnes` |
| Snålskjuts | the rest burnt at the wrong time, 8 to 40 s | not a shortcut; every try is won or ends before the clock, told why | `SnalskjutsTest.aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy` |

### The chaos run's counts

From the committed test, as the slow run wrote them to `client-core/build/chaos/uppdrag.md` on the final files (it passed). Every row of both tables is as in the second addendum's, but one:

| Mission | Over during the chaos | Handed to the script | Tank empty then | Won by the script | Lost after | Wait for the clock, median | The same, tank empty at the end |
|---|---|---|---|---|---|---|---|
| snalskjuts, 5 s of chaos | 23: 23 lost: fuel goal | 17 | 0 | 1 | 16: 7 lost: lives, 9 lost: the event slut | none | none |
| (was) | 23: 23 lost: fuel goal | 17 | 0 | 1 | 16: 6 lost: clock, 10 lost: lives | 85 s (6 runs) | none |

- **No Snålskjuts run is lost on the clock any more** (the six seeds 5001, 5009, 5019, 5020, 5031 and 5039 were); nine end by the event `slut`, six seconds after one of the three texts, and seven by the ship lost (two fewer, since two that struck the giant are now ended before they reach it).
- **After 60 s of chaos** every Snålskjuts run is still lost during the chaos, on the fuel goal: random thrust burns the allowance. That is the mission's own rule, as before.
- **Lost on the clock after the script took over,** unchanged: Krökta skott 5013 and the long run's twenty, Tjuven's twelve and seven, Budet's seven, Rivningen's and Slungan's two each; none of these missions' rules was meant to change that, and the reviewer reads them as script failures (M17).

### Planted faults

Each fault was planted alone in a copy of the committed tree (`git archive`), in a shipped file, by a script outside the repository that reads the file, changes the one value or event and writes it back as the editor does; the mission's test class, `ShippedMissionsTest` and `ShippedMissionChaosTest` (its quick tests) were run, the failing tests read from their results, and the file put back. The three missions whose files changed here were planted again with every fault of the tables above that concerns them, and the rows `79.` are the new guards. Bärgning's files did not change, and D4 added no guard to plant. Snålskjuts' rows are from a second run, made after its last two tests were added. Before the faults, all three classes passed in the copy.

| Fault planted | Caught by |
|---|---|
| 73.S1 Slungan's gate asks a speed the moon does not give (700) | `SlunganTest` (4 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.S2 Slungan's gate asks a speed the engine gives (440) | `SlunganTest` (4 tests) |
| 73.S3 Slungan has no clock | `SlunganTest` (`aGateMissedIsNoLockTheMoonComesRoundAgainAndTheClockEndsItOtherwise`, `theClockGivesThreePassesOfTheMoonAScriptHeldBackPastTheSecondStillWinsOnTheThird`) |
| 73.S4 Slungan's moon pulls as weakly as its planet | `SlunganTest` (5 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 77.H5 Slungan's ship carries its bombs again | `SlunganTest` (`aBombsBlastBehindTheShipIsNoMoonTheGateIsNotPassedOnIt`) |
| 77.B1s Slungan's fuel runs out again | `SlunganTest` (`neitherTheCannonsRecoilNorTheAfterburnerTakesTheShipThroughTheGateWithTheMoonAway`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 78.S1 Slungan's clock is 125 s again | `SlunganTest` (`theClockGivesThreePassesOfTheMoonAScriptHeldBackPastTheSecondStillWinsOnTheThird`) |
| 78.S2 no text for a ship that stands on the moon | `SlunganTest` (`aShipStandingOnTheMoonIsToldThatTheAfterburnerLiftsItAndItDoes`, `aPilotWhoTapsTheEngineOnTheMoonSeesTheMoonsTextTypedOutWholeOnTheBoard`) |
| 79.S1 Slungan's moon text is told at every landing again | `SlunganTest` (`aPilotWhoTapsTheEngineOnTheMoonSeesTheMoonsTextTypedOutWholeOnTheBoard`) |
| 73.N1 Snålskjuts limits no fuel | `SnalskjutsTest` (4 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`, `noTryOfSnalskjutsLeftByTheShortPushWaitsForTheClock`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.N2 Snålskjuts' lane asks a speed its fuel cannot give (700) | `SnalskjutsTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 73.N3 Snålskjuts has no clock | `SnalskjutsTest` (3 tests); `ShippedMissionChaosTest` (`noTryOfSnalskjutsLeftByTheShortPushWaitsForTheClock`) |
| 73.N4 Snålskjuts allows fuel enough to go straight (4) | `SnalskjutsTest` (4 tests); `ShippedMissionChaosTest` (`noTryOfSnalskjutsLeftByTheShortPushWaitsForTheClock`) |
| 77.H1 Snålskjuts' no-fire zone does not forbid fire | `SnalskjutsTest` (`theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`); `ShippedMissionChaosTest` (`noTryOfSnalskjutsLeftByTheShortPushWaitsForTheClock`) |
| 77.H1b Snålskjuts' no-fire zone ends at the field's edge | `SnalskjutsTest` (`theCannonsRecoilIsNoWayRoundTheFuelLimitWithTheFuelBurntFirstOrWithNoneBurntAtAll`) |
| 77.B1j Jätten's ground does no harm | `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 78.N1 Snålskjuts' goal writes 2,5 again | `ShippedMissionsTest` (`everyShippedMissionsTextFitsTheBoardAndWritesItsDecimalsAsTheDisplayDoes`) |
| 79.N1 out of the pull, 400 counts as the lane's speed | `SnalskjutsTest` (`aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy`) |
| 79.N2 nothing ends a try that falls back toward the giant | `SnalskjutsTest` (`aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy`); `ShippedMissionChaosTest` (`noTryOfSnalskjutsLeftByTheShortPushWaitsForTheClock`) |
| 79.N2b a try that falls back is ended only near the giant (3 000 e) | **not caught** |
| 79.N3 the try ends at once, before its text is read (0.1 s) | `SnalskjutsTest` (`aShipThatComesIntoTheLaneTooSlowIsToldSoAndTheTryEnds`, `aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy`) |
| 79.N4 runt is told at the sling again | `SnalskjutsTest` (`aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy`) |
| 79.N5 no text for a ship into the lane too slow | `SnalskjutsTest` (`aShipThatComesIntoTheLaneTooSlowIsToldSoAndTheTryEnds`) |
| 79.N6 the text at the burn does not name the meter (its old words) | `SnalskjutsTest` (`aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy`) |
| 79.N7 the zones out of the pull lie inside it (4 800 e) | `SnalskjutsTest` (`theZonesOfOpenSpaceLieWhereTheGiantDoesNotPullAndCoverTheFieldBeyondItsPull`) |
| 79.N8 Snålskjuts' summary names no speed (its old words) | `SnalskjutsTest` (`aBurnMadeTooEarlyOrTooLateEndsTheTryBeforeTheClockAndTheBoardSaysWhy`) |
| 76.K1 the turret takes more hits than the clock gives time for (hull 100 000) | `KroktaSkottTest` (`theMissionEndsWhenItsTimeIsUpAndAShipLostComesBackInTheShadow`, `kroktaSkottIsWonFromTheMenuByShotsBentRoundThePlanet`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K2 a jammed zone does not jam (the north one) | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`, `whereTheTurretSeesTheShipItCannotFireAndTheTurretDoes`) |
| 76.K3 Krökta skott has no clock | `KroktaSkottTest` (`theMissionEndsWhenItsTimeIsUpAndAShipLostComesBackInTheShadow`, `theSummaryOfALostMissionNamesEveryWayItIsLost`) |
| 76.K4 the planet hardly pulls (surface gravity 5) | `KroktaSkottTest` (3 tests); `ShippedMissionChaosTest` (`theRunsRuleSeesAShipLeftStandingOnAPlanetWhoseGroundDoesItNoHarm`, `everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`, `everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K5 the turret stands beside the planet's shadow (400 e north) | `KroktaSkottTest` (5 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K6 a soft edge, beyond which nothing is jammed | `KroktaSkottTest` (`noStraightShotReachesTheTurretFromAnywhereTheCannonCanBeFired`) |
| 76.K7 a smaller planet (radius 110), which hides less | `KroktaSkottTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| 76.K8 the mast cannot be destroyed (hull 0) | `KroktaSkottTest` (11 tests); `ShippedMissionChaosTest` (3 tests); `ShippedMissionsTest` (6 tests) |
| 77.H4 the turret's close defence does no harm | `KroktaSkottTest` (`eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`, `theTurretIsNotRammedAShipFlownAtItIsLostBeforeItComesThere`) |
| 77.H4b the turret's close defence is weak (60 a second) | `KroktaSkottTest` (`eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`, `aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost`) |
| 77.M1 the radar mast stands beside the turret (100 e north of it) | `KroktaSkottTest` (3 tests) |
| 77.B1k Svartklotet's ground does no harm | `KroktaSkottTest` (3 tests); `ShippedMissionChaosTest` (`theRunsRuleSeesAShipLeftStandingOnAPlanetWhoseGroundDoesItNoHarm`); `ShippedMissionsTest` (`theGroundOfEveryBodyAShipCannotLiftFromTakesTheShipSoThatNoneStandsStrandedThere`) |
| 78.K4 a ship lost in the close defence is told the turret's text | `KroktaSkottTest` (`eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`, `aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost`) |
| 78.K5 the flag for the ground is never set | `KroktaSkottTest` (`eachWayOfLosingAShipIsToldOnTheBoardByItsOwnTextUntilTheNextShipComes`) |
| 78.K6 the flag for the close defence is never cleared | `KroktaSkottTest` (`aShipLostInTheCloseDefenceLeavesNoMarkOnHowTheNextIsToldLost`) |
| 78.K7 the turret's hull is 60 again | **not caught** |
| 79.K1 the hint comes at a fixed 40 s again | `KroktaSkottTest` (`theHintAtFortySecondsWaitsUntilALossTextHasStoodLongEnoughToBeRead`) |
| 79.K2 the flag for a ship just lost is never cleared | `KroktaSkottTest` (`theHintAtFortySecondsWaitsUntilALossTextHasStoodLongEnoughToBeRead`) |
| 79.K3 the hint waits one second after a loss, not five | `KroktaSkottTest` (`theHintAtFortySecondsWaitsUntilALossTextHasStoodLongEnoughToBeRead`) |
| 79.K4 Krökta skott's summary names no cause (its old words) | `KroktaSkottTest` (`theSummaryOfALostMissionNamesEveryWayItIsLost`) |

**The count.** 46 faults were planted; 44 were caught. Not caught: 79.N2b, 78.K7.

- **Not caught: 79.N2b, the 4 000 e zone's event taken away.** The 3 000 e zone alone still ends every try flown before the clock: seed 5019, on its closed orbit, comes back within 3 000 e at about 77 s and would end at about 83 s instead of 74 s (read from the probe's track, not flown with the fault). The 4 000 e zone ends such a try sooner; it is a quickener, not a guard, and is said here so that nobody takes it for one.
- **Not caught: 78.K7, the turret's hull back at 60**, as in the second addendum: a margin, not a guard.
- **Caught only after a test was added:** 79.N7 (the zones of open space drawn inside the pull, so that the speed out of it is judged where the giant still pulls) was not caught in the first run, and is caught by the test of the zones' premise. Snålskjuts' faults were then all planted again with the final tests, the six chaos seeds' test among them; its rows are from that run.
- **Refused before any test flies:** 76.K8, as before.
- **77.M1 and 76.K5** were planted as the mast 100 e north of the turret and the turret 400 e north, since the files do not keep where the mast stood before the second review.

### What was not fixed, and why

- **Bärgning's rammed capsules** (D4): the format sees whether a capsule is on the tether, not how it got its speed. A guard that ends the mission for a capsule leaving the star's pull off the tether would stop the reviewer's flight, not the one that hooks at once, and would lose the mission for a capsule nudged across the pull's edge. Question 20.
- **Bärgning's counter** counts let-goes, not capsules (above).
- **Slungan's `tips` at 70 s** replaces the moon's text for a ship still on the moon: nothing sees a ship standing on a moving body.
- **Snålskjuts:** a ship out of the pull just under 450 could in principle top up to exactly the cap and be taken by the lane, and is ended; a ship that came out fast and falls back is ended by rule, not because it cannot win; a wide closed orbit can still wait for the clock.
- **Krökta skott's hint** comes at the first whole second after five quiet seconds, so up to six seconds late.
- **`quick`** took 81 s on the final files with every test run again and no build cache, at a load average of 11 to 17 from other work on the machine; earlier, at a load average near 40, it took 82 to 92 s. The tests added here take about five seconds by their own times. Near the limit of 90 s; nothing here was made faster.

### Consequences

- **Tests added** (`client-core`): eight, named above: one in `BargningTest`, one in `SlunganTest`, three in `SnalskjutsTest`, two in `KroktaSkottTest` and one in `ShippedMissionChaosTest`. By their own times they take about five seconds; the table of Snålskjuts flies its 33 tries in about a second, since its pilot predicts the path only during the push.
- **How Snålskjuts' level looks** has changed and was not looked at: plain outlines of a circle 5 030 e round Jätten, just outside the faint ring of its pull, with a line out from it to the west and one to the east at the giant's height, to 1 200 e beyond the field, and two more circles, 4 000 and 3 000 e. No probe image shows this level.
- **Probe images:** `./gradlew :client-gdx:renderTest` was run on the final files with the display awake and passed: 49 tests in four classes, the reference images among them. No image moved.
- **Not shown by a test, and not to be judged by the builder:** whether a player reads the six seconds' text and understands why the try is over; whether "one pass per try" feels fair; whether the outlines round Jätten help or clutter; whether the moon's text, told once, is enough for a player stuck there; whether ramming capsules feels like cheating; sound.

### Questions for the customer, new and corrected

- **16, corrected. Bärgning's weapons are locked over the whole level**, so that no shot or bomb can push a capsule home. The ship's hull still can: a strike below about 114 e/s of closing speed does a capsule no harm, and rammed home in the star's order the capsules are won with three stars. Is a rescue mission without weapons the one wanted?
- **17, corrected. Krökta skott's turret takes six hits** (hull 90, was 60 and four hits), so that three wrecks leave more than half of it. Or shall a wreck's shrapnel not hurt a turret at all (question 3)?
- **20. Bärgning: shall a capsule pushed home by the hull count as rescued?** If not: shall the mission format be able to see whether a cargo is towed (for example a condition "towed out of a zone", or a Deliver goal that asks the cargo to have been on the tether since it left a zone), or shall a strike hurt a capsule at a lower speed than it hurts a ship?
- **21. Snålskjuts: one pass per try.** A ship that comes out of the giant's pull below 450, falls back toward it after its pass, or comes into the lane too slow is told so, and the try ends six seconds later. Is that the rule wanted, or shall a try go on to the clock while it might in principle still win?
- **22. Slungan's moon text is told once per mission.** Enough, or shall it come again after a while for a player still standing there?

## Addendum 2026-12-10: B2 by a rule (`0091`)

Samlaren's guard against B2 is no longer the counter `ombord`, which could not tell one player's crystals from another's when several fly together. What a player's ship holds and has not brought home is now lost with that ship (a rule of the simulation), and Samlaren ends lost when a crystal is lost (the trigger `lost`). A lone player's mission is played as above; `SamlarenTest` passes unchanged. `0091` has the reasons and the flights.
