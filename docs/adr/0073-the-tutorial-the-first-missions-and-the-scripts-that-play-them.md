# 0073 The tutorial, the first campaign missions, and the scripts that play them

**Status:** in force. 2026-12-03. Wave W7, part C, first half: the shipped tutorial, the first three campaign missions, the shipped campaign, and the harness that plays every shipped mission through. No `api` package and no file format changes. Written in English at the customer's request.

## Context

The plan for W7: "Övningsuppdrag och en kampanj på tio uppdrag ur idélistan." Its automatic proof: "Varje medföljande uppdrag spelas igenom av ett skript. En kaoskörning som knuffar runt allt hittar inga låsta uppdrag." Its human check: "En nybörjare klarar övningsuppdraget utan hjälp."

- **FX_R02.16:** a tutorial mission teaches rotation, thrust, brake, hovering, an orbit round a planet and a sling, one step at a time.
- **FX_R09.16:** the game ships with a tutorial and a campaign of at least ten missions, built in its own editor. This part builds the tutorial and three missions; seven more come after it, on its pattern.
- **FX_R01.09:** the game can be played alone, against computer ships and in missions.

The rule for this part: a mission needs no code of its own, only the mission format and the level format as they are. Where a mission could not be built without a new goal type, trigger or action, another design was chosen, and what was missing is said below.

## Decisions

### The game offers the missions its campaigns list

- **`GameData.MISSIONS` is gone.** The game read its missions from a list in the code and its campaigns from another (`0067`, `0070`). Now it has one list, `GameData.CAMPAIGNS`, and offers the missions those campaigns list, in the campaigns' order, each read and checked as before. A campaign that names a mission the game lacks stops the game at start, naming the campaign's file, as before. So **a mission ships by lying under `assets/missions` and being listed in the campaign**: no code is changed to add one. The editor lists the same missions (`EditorModel`).
- **The shipped campaign is `campaigns/stjarnvagen.json`, "Stjärnvägen":** the tutorial first, open from the start, then the missions, each opened by the one before. The file is written one mission a line, so that the next builder adds a line.

### The test missions are test files (`0070`'s question 4)

- `campaigns/prov.json`, `missions/prov.json`, `missions/provflygning.json` and `levels/uppdragsprov.json` shipped to show the mission system and a campaign in the game until the real ones came. Nothing shipped needs them now. They are moved, unchanged, to the test kit (`testkit/src/main/resources/net/force2dev/fysix2/testkit/files/`, read by `TestFiles.bytes`), and are no longer among the game's files.
- **The tests of the mission system, the campaign and the editor still play them, under the same paths.** The tests' game (`GameSessionTest.Game`, `GameSessionTest.data`) has the test campaign in place of the shipped one, and finds a file the game lacks among the test files (`GameSessionTest.file`). A test that plays the game as it ships asks for it (`GameSessionTest.shipped()`). So those tests are as they were, but for the few that read the files from disk or name the campaign's file.
- The probe (`RenderProbe`) renders the shipped game: its mission screens now show the tutorial.

### The scripted pilot

- **A pilot holds the keys of player 1** (`MissionPilot`, `Flight`): turn left, turn right, the engine, fire, the equipment's key (the brake, since the addendum below), the tether. It is asked once a frame, sees the world through `GameSession.view()`, and chooses the keys to hold. Everything a script does a person at the keyboard can do, but for the timing.
- **Manoeuvres are rules from the world to keys, not key frames:** turn to a heading (held while the nose is far off, let go so early that it stops there); ask the engine for an acceleration (the nose turned its way, the engine on in the frames that add up to the share asked for); steer to a velocity; fly to a place, braking to come there at a speed, round bodies and walls; hold an orbit at the speed gravity bends into a circle; sling past a body, still or in orbit, to a place beyond it (`Sling`); press the tether's key. They read the ship's own acceleration and the tuning values in force, so a script flies on when a value moves.
- **A script chooses its manoeuvre from the goal the player is shown next and from the world** (`MissionScripts`), and each manoeuvre flies from wherever the ship is. So a script wins from the start, and goes on from wherever the chaos run leaves things.
- **Played from the menu** (`MissionRun.fromMenu`): the main menu, the mode Mission, the mission chosen in its row, the briefing, then the pilot's keys frame by frame until the results. It tells whether the mission was won, with how many stars, the time, the fuel and the damage, the results' lines, and the stars kept in the player's files.
- **Played in a match of its own** (`MissionRun.Match`), for the tests that look closer or send commands: set up as the game sets it up (`ShippedMatches`), with the same keys through the game's own mapper of keys (`InputMapper`), and the computer's pilots seated as the game seats them.

### The walks and the chaos run

- **Every file under `assets/missions`** (`ShippedMissionsTest`) is offered by the game, has a script, and is won by it with at least a star; and nothing has a script that does not ship. A mission file without a script fails the test, naming the file.
- **Every shipped mission is what the editor makes:** it opens in the editor's document with its level (`LevelDocument.open`), the editor's check (`LevelCheck.check` with the mission, under every rule set) lists nothing, and what the editor saves is the mission's file and the level's file, byte for byte. Its level names the mode Mission alone.
- **The chaos run over the shipped missions** (`ShippedMissionChaosTest`; the mission system's own is `MissionChaosTest`, `0067`): each mission is played with random controls, the tether's key among them, while an explosion near the ship every two seconds pushes everything about and a stone is thrown past it every four; then the mission's own script takes over. After every frame the mission must not stand still (a required goal failed, every required goal reached, or the player out of lives, and the mission going on; or a cargo gone for more than 30 s). At the end it must be over: within its own time, or, for a mission without a clock, won by the script within ten minutes. A failure names the mission and the seed. Three seeds of 20 s of chaos run with every commit, a hundred of 60 s in `slowTest`. The script must win at least once after the chaos in each mission that does not limit the fuel; random thrust burns what Snålskjuts allows, and it is then lost by its own rule, which is an end.
- **What the run found on this part's files:** no lock. After 20 s of chaos the script won 3 of 3 runs of Övningen, 2 of 3 of Budet, 1 of 3 of Slungan and none of Snålskjuts; after 60 s, 100, 41, 42 and 0 of 100. Every other run ended lost by the mission's own rules: its clock, its lives, its fuel or its cargo's damage. **In Snålskjuts the script never gets to take over:** the mission is one fall of 35 s past the giant, and the chaos burns its fuel or lets it fall in. For that mission the run shows only that it always ends. The first run of the tutorial did fail, on the script and not on the mission: with the ship thrown across the level, the script fired at a target a shot cannot reach. It now flies back to the start first.
- `client-core`'s `slowTest` is given the game's files (`fysix.assets`), as its `test` is.

### How the next mission is added

1. Build the level and the mission (in the editor, or as files and then opened and saved in the editor, so that they are in the form it writes); put them under `assets/levels` and `assets/missions`. The level names the mode `mission` alone.
2. Add a line for it last in `assets/campaigns/stjarnvagen.json`, opened by the mission before it.
3. Add a line for both files in `docs/material.md`.
4. Give it a script in `MissionScripts` (`SCRIPTS`, by the mission's file): a `MissionPilot` put together from `Flight`'s manoeuvres.
5. Give it a test class of its own beside `SlunganTest`: the playthrough from the menu (`MissionRun.fromMenu(FILE, seconds)`: won, the stars, the optional goals), and what the mission is there to show (what must not be enough is not enough; a failure is an end and no lock).
6. Run `./gradlew spotlessApply quick` and `./gradlew :client-core:slowTest`: the walks and the chaos run take the new file up by themselves. Plant a fault in it and see a test fail.

### The tutorial, Övningen

- **Its level, Övningsfältet** (`levels/ovningsfaltet.json`, 11 400 by 5 200 e, a soft edge, no drag, fuel that never runs out): a hall without gravity with a target, a ring and a square to stop in; a floor with a pad, a field of gravity over it (70 e/s² down) and a square to hover in; the planet Klotet (radius 220, surface gravity 80, range 1 300); and the heavy Järnklotet (radius 280, surface gravity 130, range 1 700, sling bonus 15 %) with the speed gate behind it.
- **Six steps, one at a time.** Each is a required goal, hidden until an event shows it when the step before is done; the event also shows the step's text on the board ("Steg 3 av 6, bromsa: …") and saves a checkpoint.
  1. *Vrid:* destroy the target, which the cannon hits only with the nose turned at it.
  2. *Gasa:* reach the ring.
  3. *Bromsa:* be in the square at 10 e/s or less.
  4. *Sväva:* hold the square over the pad for 4 s, where the field pulls down.
  5. *Bana:* aerobatics, one lap round Klotet.
  6. *Slunga:* pass the gate at 500 e/s or more, which the engine alone, capped at `speed.softCap` in open space, cannot give.
- **Why the first step is a target.** The mission format has no goal and no trigger that sees the ship's heading. Rotation alone changes nothing in the world but where the engine pushes and where the cannon fires; the step uses the cannon, so that turning is done without moving. It also teaches firing, which FX_R02.16 does not ask for. A question below.
- **A step failed or abandoned does not lock it:** the ship has 99 lives and the mission no clock; the fuel never runs out; the edge is soft; nothing in the level pulls harder than the engine, so a ship that lands on Klotet or Järnklotet can lift; the target is anchored, and one lost any other way counts as destroyed (`0067`); a lost ship comes back at the checkpoint of the step it is on.
- **The ship flies with the brake** as its equipment, so that the third step can be done with it or by turning round.
- **The briefing names the keys player 1 has in the shipped settings.** The board cannot name the keys a player has bound. A question below.
- **The steps' texts are short.** The display shows a mission's text on one line and does not wrap it, as the briefing's board does. The texts are at most 125 characters, which the probe image shows fit a pane 1 280 pixels wide; a longer text or a narrower pane is cut off. A question below.

### Slungan (the idea table: "Nå en port i en viss minsta fart; motorn räcker inte, så månen måste användas")

- **Its level, Månporten** (`levels/manporten.json`, 7 000 by 5 000 e, a soft edge): the small planet Fyrklotet (radius 120, surface gravity 20, range 500), the moon Månen in orbit round it (radius 170, surface gravity 260, range 900; orbit radius 1 300, 70 s a lap, so 117 e/s; no sling bonus), and the gate outside the moon's orbit, which the moon's pull reaches as it passes.
- **Goals:** pass the gate at 540 e/s or more (required); a sling past the moon (optional). **The constraint** is the clock, 240 s: the moon passes the gate once in 70 s. Three lives.
- **Events:** the first text; a text when the sling is flown; a hint after 60 s; a text when the ship is lost.
- **Why the moon is needed.** In open space the engine gives `speed.softCap`, 450 e/s. Within a body's pull it gives that plus the escape speed there (FX_R04.15), and what is left of it outside the pull is at most √(450² + 2 · 450 · the escape speed). For Fyrklotet's surface that is less than the gate asks; a test works it out from the level and asks for 15 e/s to spare. The moon pulls thirteen times harder: the script's run reaches 644 e/s beside it and passes the gate at 604. Passed behind in its direction of travel, its own speed comes along too. Flown straight for the gate with the moon away, the ship comes through at the engine's 450 to 480 e/s, and a test shows that it is too slow.
- **No checkpoint:** a try is some twenty seconds from the start. A ship that comes to rest on the moon cannot lift (260 e/s² against the engine's 165); the clock ends the mission.

### Snålskjuts (the idea table: "Ta dig till målet med nästan inget bränsle")

- **Its level, Jätten** (`levels/jatten.json`, 12 400 by 11 600 e, a soft edge): the giant Jätten (radius 700, surface gravity 400, range 5 000), the start 3 800 e west of its centre, where it pulls at 14 e/s², and the lane Fyrleden along the north edge, outside the pull.
- **Goals:** be in the lane at 450 e/s or more, having burnt at most 2.5 units of fuel (required; the goal's fuel limit); round the giant at close range (optional, a sling past it). **The constraints** are the fuel and the clock, 150 s. One life.
- **Events:** the first text; a text when the ship comes into the square round the giant; a text when the giant is rounded.
- **Why the giant is needed.** 2.5 units of fuel are 2.5 s of thrust, about 410 e/s of speed for the Fighter: less than the lane asks for, wherever it is burnt with nothing to help. The script burns 0.9 units for a push sideways, falls for 25 s, and burns the rest nearest the giant, where the ship already goes at 500 e/s; it comes into the lane at 554 e/s. A test burns it all straight for the lane and comes there too slow.
- **The player reads the limit off the tank:** the display shows the fuel as a whole number, and the texts say that it must not show less than 98 of 100. The display does not show a goal's fuel limit. A question below.
- **No checkpoint:** the flight is 35 s. A ship that burns more than the goal allows loses the mission at once; one that burns nothing circles until the clock ends it.

### Budet (the idea table: "Bär en skör last i vajer från en station till en annan, förbi en planet")

- **Its level, Budvägen** (`levels/budvagen.json`, 6 400 by 3 600 e, a soft edge): two stations, each a wall with a pad, 5 300 e apart, the planet Stenklotet between them (radius 260, surface gravity 90, range 1 400), and the cargo Lådan (radius 8, mass 5, fragility 1.5) by the first.
- **Goals:** leave the cargo in the zone at the far station with at most 60 points of damage (required, Deliver); leave it there with at most 5 (optional). **The constraint** is the clock, 180 s. Three lives.
- **Events:** the first text; a text when the cargo leaves the quay on the tether; a text when the ship comes near the planet with the cargo; a text each time the cargo is lost and put back.
- **What it uses:** the cargo's mass slows the ship (13 becomes 18); it trails and swings on the tether, and goes on when the ship brakes; the planet lies in the straight way and pulls at both. A cargo let go of at speed above the planet breaks on it, and the mission is lost; a test shows it.
- **No checkpoint:** the carry is 40 s, and a ship lost lets go of the cargo, which a checkpoint would not bring along.

### Events that would not be seen were left out

A text shown by the step that ends the mission (the cargo delivered, the fuel limit broken, the last life lost) is never read: the results take over, and the mission's summary says it. And an event "the player lands on the moon" would not happen: nothing can land softly on a body that pulls harder than the engine.

### Stars

One star for winning, two and three by the limits below. The three-star limits are set from the scripted pilot's run with about a third to spare, so three stars are reachable: a script that holds only player 1's keys earns them, and each mission's test says so.

| Mission | Two stars | Three stars | The scripted run |
|---|---|---|---|
| Övningen | 300 s, damage 100 | 120 s, damage 30 | 73 s, no damage: three stars (75 s before the script used the brake) |
| Slungan | 100 s, damage 60 | 30 s, fuel 14, damage 10 | 22 s, fuel 10.7, no damage: three stars |
| Snålskjuts | 80 s, damage 50 | 45 s, damage 20 | 35 s, fuel 2.4, no damage: three stars |
| Budet | 100 s, damage 60 | 55 s, fuel 9, damage 10 | 41 s, fuel 6.5, no damage: three stars |

Övningen's level never runs out of fuel, and then none is counted as burnt: it has no fuel limit. Snålskjuts' fuel is limited by its goal.

## Consequences

- **What the tests show** (`client-core`: `OvningenTest`, `SlunganTest`, `SnalskjutsTest`, `BudetTest`, `ShippedMissionsTest`, `ShippedMissionChaosTest`):
  - the tutorial is won from the menu under the rule set Modern; the player is never shown two steps; the six steps come in order, and half a second into each the board is typing "Steg n av 6" and the step's word; the win is kept in the player's files with its stars;
  - each step is reached only by doing it: firing without turning, turning without thrust, flying through the stop square at speed, flying and falling through the hover square, half a lap and away, and the gate at the engine's own top speed each leave the step to do, and the tutorial is then still won; each step is told as it comes, and five checkpoints are saved;
  - a ship lost in the last step comes back at that step's checkpoint, past the planet and outside the heavy body's pull, with the step still to do, and the tutorial is won;
  - Slungan, Snålskjuts and Budet are each won from the menu with their optional goals; Slungan's gate asks more than the engine gives alone or with the planet, a pass without the moon is too slow, a missed try is won on a later lap, and a player who does nothing loses when the time is up; Snålskjuts' fuel gives less speed than the lane asks, all of it burnt straight for the lane comes too slow and the clock ends it, and burning more loses at once; Budet's cargo is carried through the planet's pull, breaks when thrown at the planet, which loses the mission, and one let go of on the way is fetched and delivered;
  - the walks and the chaos run, as above.
- **FX_R02.16** and **FX_R01.09** are set to done; **FX_R09.16** is in progress: four of eleven missions are there, and whether they are "built in its own editor" is a question below. FX_R01.09's parts: alone (a race from the menu, and each mission), against computer ships (a duel against the bot, the waves), in missions (the four playthroughs).
- **Not shown by a test, and not to be judged by the builder:** whether a beginner understands the tutorial and completes it without help (the wave's human check); whether the missions are fun, fair or too hard for a person; whether the star limits are fair; how the levels look; sound. The scripts' timing is a machine's: that a script can do it shows that the keys can, not that a person will.
- **Probe images for the image review** (no reference image installed): `editor-mission.png` (the mission tool on the tutorial, its goal to hover in hand), `game-campaign.png` (the tutorial's setup with Stjärnvägen), `game-briefing.png` (the tutorial's briefing), `game-map.png` (the map of Övningsfältet) and, new, `game-tutorial.png` (the tutorial's first step).

## Questions for the customer

1. **"Built in its own editor" (FX_R09.16).** The four missions and their levels were written as files by their builder, who cannot work the editor's window, and are in the form the editor saves: each opens in the editor, its check finds nothing, and saving gives the same bytes. Does that count, or shall a person build or rebuild them in the window?
2. **The tutorial's first step** shows rotation by a target to hit, since the mission format sees no heading. Is that right for "rotation", or shall the format get a goal or a trigger for the ship's heading?
3. **The tutorial's briefing names the shipped keys of player 1.** With other keys, another seat or a gamepad it is wrong. Shall a mission's text be able to name the keys the player has (a placeholder the board fills in)?
4. **A mission can be started under either rule set.** Under Klassisk there is no soft cap, so the engine alone reaches any speed, and the gates of Slungan and of the tutorial's last step ask nothing of the moon; walls kill; there is no path prediction. Shall a mission fix its rule set, or the setup offer no choice for a mission? The mission format has no field for it. The independent audit measured it (`docs/waves/W7/krav-oberoende-a.md`, D1 c): with Modern's soft cap turned off, its stand-in for Klassisk, the tutorial's ship comes to the gate at 879 e/s on the engine alone, and Slungan's gate is passed with the moon away; it did not play a mission under Klassisk itself.
5. **A goal's fuel limit and time limit are not on the display.** Snålskjuts tells the player to read the tank. Shall the display show what a goal has left?
6. **A ship that cannot lift is not brought back in a mission** (dry, or at rest on a body that pulls harder than its engine), as it is in the race and the waves. The three missions have clocks. Shall the mission mode bring it back at its checkpoint, or is "every mission with fuel or a heavy body has a clock" the rule for builders?
7. **The missions' texts are in Swedish only**, as the shipped levels' descriptions are; the mission format has one text per name. With the interface in English they stay Swedish. Shall missions carry both languages?
8. **The star limits** are the builder's, from a script's runs. Are they fair once flown? And is a tutorial of 75 s for a script the right length for a beginner?
9. **The display does not wrap a mission's text.** A text longer than the pane is wide is cut off, so the shipped texts are kept short. Shall the display wrap it, as the briefing is wrapped?
10. **The names:** the campaign Stjärnvägen; the levels Övningsfältet, Månporten, Jätten and Budvägen; the bodies Klotet, Järnklotet, Fyrklotet, Månen, Jätten and Stenklotet. The mission Snålskjuts' level is not the race level Snålskjutsen.

## Planted faults

Each fault was planted alone in a shipped file, as text, so that the file kept its form; the tests named above were run with their results cleared; and the file was put back. A fault counts as caught only when a test failed.

| Fault planted | Caught by |
|---|---|
| O1 the tutorial's last checkpoint removed | `OvningenTest` (`eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`, `aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon`) |
| O2 the tutorial's gate asks a speed no sling gives (900) | `OvningenTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| O3 the tutorial's second step shown from the start | `OvningenTest` (`theTutorialIsWonFromTheMenuOneStepAtATimeEachToldOnTheBoard`, `eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| O4 no pull over the tutorial's pad | `OvningenTest` (`eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| O5 the tutorial's gate asks a speed the engine gives (400) | `OvningenTest` (`eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| O6 the tutorial has one life | `OvningenTest` (`aShipLostInAStepComesBackAtThatStepAndTheTutorialIsStillWon`) |
| O7 the tutorial's stop square takes any speed | `OvningenTest` (`eachStepIsReachedOnlyByDoingItAndAStepDoneWrongIsStillThereToDo`) |
| O8 the tutorial's lap is no lap (count 0) | the mission format, which refuses a goal that asks for nothing: the game does not start, and every test of the six classes fails |
| S1 Slungan's gate asks a speed the moon does not give (700) | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `SlunganTest` (3 tests) |
| S2 Slungan's gate asks a speed the engine gives (440) | `SlunganTest` (`aGateMissedIsNoLockTheMoonComesRoundAgainAndTheClockEndsItOtherwise`, `theGateAsksForMoreSpeedThanTheEngineGivesAloneOrWithThePlanetAndTheMoonGivesIt`) |
| S3 Slungan has no clock | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `SlunganTest` (`aGateMissedIsNoLockTheMoonComesRoundAgainAndTheClockEndsItOtherwise`) |
| S4 Slungan's moon pulls as weakly as its planet | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `SlunganTest` (3 tests) |
| N1 Snålskjuts limits no fuel | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `SnalskjutsTest` (`snalskjutsIsWonFromTheMenuOnTheFuelItAllows`, `burningMoreThanTheGoalAllowsLosesTheMission`) |
| N2 Snålskjuts' lane asks a speed its fuel cannot give (700) | `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`); `SnalskjutsTest` (`snalskjutsIsWonFromTheMenuOnTheFuelItAllows`) |
| N3 Snålskjuts has no clock | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `SnalskjutsTest` (`allTheFuelBurntStraightForTheLaneComesThereTooSlowAndTheMissionEndsLost`) |
| N4 Snålskjuts allows fuel enough to go straight (4) | `SnalskjutsTest` (`allTheFuelBurntStraightForTheLaneComesThereTooSlowAndTheMissionEndsLost`) |
| B1 Budet's cargo is to be left where it starts | `BudetTest` (`aCargoLeftShortOfTheStationIsNotDeliveredAndCanBeFetchedAgain`, `budetIsWonFromTheMenuWithTheCargoCarriedOnTheTetherPastThePlanet`); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| B2 Budet's cargo cannot be hurt | `BudetTest` (`theCargoIsFragileThrownAtThePlanetItBreaksAndTheMissionIsLost`) |
| B3 Budet's cargo lies under the quay, out of the tether's sight | `BudetTest` (3 tests); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| B4 Budet takes a cargo however damaged | `BudetTest` (`theCargoIsFragileThrownAtThePlanetItBreaksAndTheMissionIsLost`) |
| B5 Budet's cargo is too heavy to carry there in time (mass 400) | `BudetTest` (3 tests); `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`everyShippedMissionHasAScriptThatPlaysItThrough`) |
| W1 a mission file added without a script or a place in the campaign | `ShippedMissionChaosTest` (`everyShippedMissionPushedAboutAtRandomCanStillBeFinished`); `ShippedMissionsTest` (`theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByTheOneBefore`, `everyShippedMissionHasAScriptThatPlaysItThrough`) |
| W2 the campaign's second mission open from the start | `ShippedMissionsTest` (`theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByTheOneBefore`) |
| W3 a level file written another way than the editor writes it | `ShippedMissionsTest` (`everyShippedMissionOpensInTheEditorWithoutAProblemAndIsSavedBackAsItsFiles`) |

**The count.** 24 faults were planted, and every one was caught. Two tests were made stronger before their faults were planted, since reading them showed that the fault would pass: for O1, a ship that comes back at an earlier checkpoint also comes back "at the checkpoint saved last", so the test now asks where that is; for O4, nothing asked that hovering needs the engine, so the test now lets the ship fall through the square with the engine off. O2, S1, S4, B1 and B5 are the "goal that can no longer be reached" kind: the playthrough fails, and so does the chaos run, whose script can no longer win. W1 is a mission shipped unplayed. No fault was planted in the simulation: this part changes none of it.

## Addendum 2026-12-03: what the independent requirements audit found of the tutorial

From `docs/waves/W7/krav-oberoende-a.md`, finding D1: FX_R02.16 was set to done on a script's word where its text asks more. The requirement was set back to in progress with the audit (`70af34b`), and **it stays in progress**: where this note says above that it is set to done, that no longer holds.

- **D1 a, "lära ut".** Whether the tutorial teaches is the wave's human check, "En nybörjare klarar övningsuppdraget utan hjälp". No test shows it and none can. Nothing is changed for it.
- **D1 b, the brake.** The third step's text says "Använd bromsen, eller vänd nosen bakåt och gasa", and the briefing that the comma key brakes. The scripted pilot never held that key: it stopped by turning round, and with the brake taken off the tutorial's ship every test passed.
  - **The mission format cannot ask for the brake, and the step does not.** The brake is the engine's force turned against the way the ship flies (`Abilities.brake`); a ship that turns its nose backward and burns gets the same force the same way. A mission sees where the ship is and how fast, not its heading, its keys or its equipment (the first step is a target for the same reason). So no zone, speed or time limit tells a stop with the brake from a stop by turning round and burning; what the brake saves is the turn, a little over half a second, which a pilot takes before coming to the square. The one thing the brake adds that the format could ask for is more than the engine's force: the nose backward, the engine and the brake held together, whose pushes the simulation adds (`World.moveShip`; read in the code, no test of this part shows it). A square too short for either alone would teach that trick and not the brake, and a beginner would not make it. **So the third step can be made without the brake, as its text says, and it is left so.** Whether the step should ask for the brake alone, which needs a trigger or a goal for the equipment's use in the mission format, is a question for the customer (below).
  - **The script now uses the brake.** In the third step it flies to the square nose first, comes into it at close to 300 e/s, and holds the equipment's key and nothing else until the ship stands still; where it is going another way than to the square, it takes that off with the brake too (`MissionScripts.ovningen`, `Flight.brake`). The scripted run is 73 s (75 before), still three stars. After the long chaos run the script wins 100 of 100 runs of the tutorial, as before; the other missions' counts are unchanged (41, 42 and 0), and their scripts are untouched.
  - **What the tests show now** (`OvningenTest`): `theScriptStopsInTheThirdStepWithTheBrakeAloneAndWithoutABrakeItDoesNotStop`: in the script's run the brake comes on with the ship at more than 200 e/s (295 in the run) and its nose within 30° of its way, the engine's key is not held and the engine is not on from then until the ship is at rest in the square with the step done; and in the same mission with the brake taken off its ship, the script holds the same key, nothing brakes, the ship goes through the square at more than 200 e/s and the step is still to do after 40 s. `theThirdStepIsAlsoMadeWithoutABrakeByTurningRoundAndBurning`, not tagged with the requirement: on the ship without a brake, flying to the square and stopping there by turning round makes the step. So the tests show that the tutorial's ship has a brake that stops it, that the scripted playthrough rests on it, and that the step does not need it.
  - **The audit's fault T7, planted again** (the tutorial's ship without the brake, `"ability" : ""` in `assets/missions/ovningen.json`): caught by all five tests of `OvningenTest` (the untagged one because it takes the brake off the ship itself and finds none to take), by `ShippedMissionsTest.everyShippedMissionHasAScriptThatPlaysItThrough` and by `ShippedMissionChaosTest.everyShippedMissionPushedAboutAtRandomCanStillBeFinished`. A second fault, the script never pressing the brake's key (`Flight.brake` emptied), is caught by `OvningenTest` too.
- **D1 c, the rule set Klassisk.** Left as the open question 4 above, which now carries the audit's measurement. No test fixes what a tutorial started under Klassisk does, and the setup still offers the row.
- **D1 d, rotation.** Left as the open question 2: turning is needed for the first step and is not shown alone.
- **N3.** `ShippedMissionsTest`'s message pointed the next builder at a class that does not exist; it now points at a test class of the mission's own beside `SlunganTest`, as "How the next mission is added" says. No test asks for ten missions yet; one must when FX_R09.16 is set to done.

**A question for the customer, added:**

11. **The third step can be made without the brake**, by turning round and burning, and its text says so. Shall the step ask for the brake alone? That needs something new in the mission format: a trigger or a goal that sees the equipment used.

**Not shown by a test, and for a person:** whether a beginner finds the comma key and understands what the brake does; the scripted pilot holds it in the frame it comes into the square.

## Addendum 2026-12-03: after the mission review

The mission review at the W7 gate (`docs/waves/W7/banor.md`) and what was done about it are in `docs/adr/0077-the-missions-after-the-mission-review.md`. Where this note and `0077` differ, `0077` holds. What no longer holds above:

- **Two statements the review saw otherwise (its N8).**
  - "Nothing can land softly on a body that pulls harder than the engine": a ship does come to rest on such a body. It stood landed on Slungan's moon and on Krökta skott's planet after a knock it lived through.
  - "A ship that comes to rest on the moon cannot lift (260 e/s² against the engine's 165); the clock ends the mission": with the afterburner pressed anew for burst after burst it lifts, at 330 e/s², and leaves the moon's pull. Slungan's fuel no longer runs out, so that it always can.
- **"Why the moon is needed", Slungan.** "Passed behind in its direction of travel, its own speed comes along too" says more than is so: the physics review measured 650.7 e/s past the moon in orbit against 639.3 past the same moon held still. The speed is the engine's, let through by the moon's pull. The mission's texts now say that.
- **The tables "Stars" and the missions' numbers:** the clocks, the limits and the scripted runs are in `0077`'s table. Slungan's moon first passes the gate at 45 s, not 22 s; Slungan's and the tutorial's ships carry no bombs; no weapon fires in Snålskjuts, or east of the hall in the tutorial; Budet has two belts that close the way round its planet.
- **The tutorial's texts:** the fifth step's hint, the keys in the steps, and the Down arrow's words in the briefing are new.
- **The campaign** is not a chain: it branches after Budet. The walk's test is `ShippedMissionsTest.theShippedCampaignStartsWithTheTutorialAndEachMissionIsOpenedByOneBeforeIt`; where this note and its table of faults name `…IsOpenedByTheOneBefore`, that is the test meant.
- **The chaos run** counts a win for the script only when the mission was still going on when the script took over, fails on a ship held down on a body it cannot lift from, and plays a short push as well as the long one. The counts given above (3, 2, 1 and 0 of 3; 100, 41, 42 and 0 of 100) were of every win, the harness's own among them, on the files as they were; `0077` has the counts on the files as they are.
- **The planted faults** of the table above were planted again on the changed files; `0077` has the table.
- **Question 6** (a ship that cannot lift is not brought back) is still open. The grounds of three bodies now take a ship, in data.
