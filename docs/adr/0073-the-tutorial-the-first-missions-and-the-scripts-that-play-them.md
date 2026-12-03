# 0073 The tutorial, the first campaign missions, and the scripts that play them

**Status:** in force. 2026-12-03. Wave W7, part C, first half: the shipped tutorial, the shipped campaign, and the harness that plays every shipped mission through; the first three campaign missions come next, with a section each. No `api` package and no file format changes. Written in English at the customer's request.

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

- **A pilot holds the keys of player 1** (`MissionPilot`, `Flight`): turn left, turn right, the engine, fire, the tether. It is asked once a frame, sees the world through `GameSession.view()`, and chooses the keys to hold. Everything a script does a person at the keyboard can do, but for the timing.
- **Manoeuvres are rules from the world to keys, not key frames:** turn to a heading (held while the nose is far off, let go so early that it stops there); ask the engine for an acceleration (the nose turned its way, the engine on in the frames that add up to the share asked for); steer to a velocity; fly to a place, braking to come there at a speed, round bodies and walls; hold an orbit at the speed gravity bends into a circle; sling past a body, still or in orbit, to a place beyond it (`Sling`); press the tether's key. They read the ship's own acceleration and the tuning values in force, so a script flies on when a value moves.
- **A script chooses its manoeuvre from the goal the player is shown next and from the world** (`MissionScripts`), and each manoeuvre flies from wherever the ship is. So a script wins from the start, and goes on from wherever a test leaves things.
- **Played from the menu** (`MissionRun.fromMenu`): the main menu, the mode Mission, the mission chosen in its row, the briefing, then the pilot's keys frame by frame until the results. It tells whether the mission was won, with how many stars, the time, the fuel and the damage, the results' lines, and the stars kept in the player's files.
- **Played in a match of its own** (`MissionRun.Match`), for the tests that look closer or send commands: set up as the game sets it up (`ShippedMatches`), with the same keys through the game's own mapper of keys (`InputMapper`), and the computer's pilots seated as the game seats them.

### The walks

- **Every file under `assets/missions`** (`ShippedMissionsTest`) is offered by the game, has a script, and is won by it with at least a star; and nothing has a script that does not ship. A mission file without a script fails the test, naming the file.
- **Every shipped mission is what the editor makes:** it opens in the editor's document with its level (`LevelDocument.open`), the editor's check (`LevelCheck.check` with the mission, under every rule set) lists nothing, and what the editor saves is the mission's file and the level's file, byte for byte. Its level names the mode Mission alone.

### How the next mission is added

1. Build the level and the mission (in the editor, or as files and then opened and saved in the editor, so that they are in the form it writes); put them under `assets/levels` and `assets/missions`. The level names the mode `mission` alone.
2. Add a line for it last in `assets/campaigns/stjarnvagen.json`, opened by the mission before it.
3. Add a line for both files in `docs/material.md`.
4. Give it a script in `MissionScripts` (`SCRIPTS`, by the mission's file): a `MissionPilot` put together from `Flight`'s manoeuvres.
5. Give it a test class of its own beside `OvningenTest`: the playthrough from the menu (`MissionRun.fromMenu(FILE, seconds)`: won, the stars, the optional goals), and what the mission is there to show (what must not be enough is not enough; a failure is an end and no lock).
6. Run `./gradlew spotlessApply quick`: the walks take the new file up by themselves. Plant a fault in it and see a test fail.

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

### Stars

One star for winning, two and three by the limits below. The three-star limits are set from the scripted pilot's run with about a third to spare, so three stars are reachable: a script that holds only player 1's keys earns them, and the mission's test says so.

| Mission | Two stars | Three stars | The scripted run |
|---|---|---|---|
| Övningen | 300 s, damage 100 | 120 s, damage 30 | 75 s, no damage: three stars |

Övningen's level never runs out of fuel, and then none is counted as burnt: it has no fuel limit.

## Consequences

- **What the tests show** (`client-core`: `OvningenTest`, `ShippedMissionsTest`):
  - the tutorial is won from the menu under the rule set Modern; the player is never shown two steps; the six steps come in order, and half a second into each the board is typing "Steg n av 6" and the step's word; the win is kept in the player's files with its stars;
  - each step is reached only by doing it: firing without turning, turning without thrust, flying through the stop square at speed, flying and falling through the hover square, half a lap and away, and the gate at the engine's own top speed each leave the step to do, and the tutorial is then still won; each step is told as it comes, and five checkpoints are saved;
  - a ship lost in the last step comes back at that step's checkpoint, past the planet and outside the heavy body's pull, with the step still to do, and the tutorial is won;
  - the walks, as above.
- **FX_R02.16** and **FX_R01.09** are set to done; **FX_R09.16** is in progress: the tutorial is there and the campaign's missions are not yet, and whether it is "built in its own editor" is a question below. FX_R01.09's parts: alone (a race from the menu, and each mission), against computer ships (a duel against the bot, the waves), in missions (the tutorial's playthrough).
- **Not shown by a test, and not to be judged by the builder:** whether a beginner understands the tutorial and completes it without help (the wave's human check); whether the star limits are fair; how the levels look; sound. The scripts' timing is a machine's: that a script can do it shows that the keys can, not that a person will.
- **Probe images for the image review** (no reference image installed): `editor-mission.png` (the mission tool on the tutorial, its goal to hover in hand), `game-campaign.png` (the tutorial's setup with Stjärnvägen), `game-briefing.png` (the tutorial's briefing), `game-map.png` (the map of Övningsfältet) and, new, `game-tutorial.png` (the tutorial's first step).

## Questions for the customer

1. **"Built in its own editor" (FX_R09.16).** The tutorial and its level were written as files by their builder, who cannot work the editor's window, and are in the form the editor saves: they open in the editor, its check finds nothing, and saving gives the same bytes. Does that count, or shall a person build or rebuild them in the window?
2. **The tutorial's first step** shows rotation by a target to hit, since the mission format sees no heading. Is that right for "rotation", or shall the format get a goal or a trigger for the ship's heading?
3. **The tutorial's briefing names the shipped keys of player 1.** With other keys, another seat or a gamepad it is wrong. Shall a mission's text be able to name the keys the player has (a placeholder the board fills in)?
4. **The missions' texts are in Swedish only**, as the shipped levels' descriptions are; the mission format has one text per name. With the interface in English they stay Swedish. Shall missions carry both languages?
5. **The star limits** are the builder's, from a script's runs. Are they fair once flown? And is a tutorial of 75 s for a script the right length for a beginner?
6. **The display does not wrap a mission's text.** A text longer than the pane is wide is cut off, so the shipped texts are kept short. Shall the display wrap it, as the briefing is wrapped?
