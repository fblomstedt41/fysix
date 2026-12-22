# Fysix

*[Svenska](README.sv.md)*

![Battle, a team mode: red against blue among four planets, with the radar at the bottom](docs/images/game-battle.png)

A 2D space game in Java where gravity is both obstacle and tool. You fly a ship by rotation and thrust, with inertia, among planets, moons and walls. Everything in the world falls in the same field: ships, shots, wreckage, exhaust and star dust. You orbit, fall, and slingshot past heavy bodies to gain speed. Up to four players share one computer, against each other, together, or against bots.

Fysix is rebuilt from scratch after the original Fysix of 2007–2010, and 1.0 is its first complete version. It has duels, races, waves of computer ships, five team modes for up to sixteen ships, a campaign of thirteen missions, tournaments, and an editor for levels, missions, campaigns and ship classes.

Every sound effect and all three pieces of music are synthesised by the project's own code from parameter files; nothing is recorded. The picture is neon line art on black: lines glow, stars give light, a shock wave bends the picture as it passes, and dust and exhaust drift in the gravity. The only material from outside the project is the two fonts, Audiowide and Titillium Web, both under the SIL Open Font License. Written in Java 21 with libGDX.

## Screenshots

<table>
<tr>
<td width="50%"><img src="docs/images/game-menu.png" alt="The main menu: Play, Tournament, Flight lab, Editor, Settings, Profiles, Credits, Quit, beside a planet with a moon and a ship"><br><b>The main menu.</b></td>
<td width="50%"><img src="docs/images/game-setup.png" alt="The duel setup: mode, level, rules and series, two players' panels, and a picture of the level The Twins"><br><b>The setup.</b> Mode, level, rules and each player's ship, with a picture of the level chosen.</td>
</tr>
<tr>
<td><img src="docs/images/game-flag.png" alt="Capture the Flag: red and blue bases, the score and time at the top, each player's display in a corner"><br><b>Capture the Flag.</b> One of five team modes, with bots in the free seats.</td>
<td><img src="docs/images/game-mother-combat.png" alt="Player 1 fires at the bow of a red mother ship; the display lists its shield, core, engine, turrets, hull and hangar"><br><b>A mother ship.</b> Its core, engine, turrets and hangar are knocked out one by one.</td>
</tr>
<tr>
<td><img src="docs/images/game-waves.png" alt="Waves: two players together on a planet, with the goal Survive the waves, wave 1 of 6"><br><b>Waves.</b> Hold out together against the computer's drones, fighters, bombers and minelayers.</td>
<td><img src="docs/images/game-race.png" alt="A race in the level The Canal: the display shows gate 1 of 9 and the time, the radar shows the course"><br><b>A race.</b> Gates in order against the clock, alone or up to four.</td>
</tr>
<tr>
<td><img src="docs/images/game-classes.png" alt="Four ships of four classes on one level, each display naming its weapon: laser, spreader, rocket and cannon; player 1's laser beam shows"><br><b>Ship classes.</b> Defender, Scout, Bomber and Fighter, each with its own weapon; here a laser beam.</td>
<td><img src="docs/images/game-mission-together.png" alt="The mission The Collector for two players in split screen, with the goal to bring six crystals home to the base"><br><b>Missions for two.</b> The Collector in split screen: six crystals from around the Mist Giant.</td>
</tr>
<tr>
<td><img src="docs/images/game-campaign.png" alt="The mission menu with the campaign Star Road: thirteen missions, each unlocked by the one before, and the stars' limits"><br><b>The campaign Star Road.</b> Thirteen missions, each opened by the one before, with up to three stars each.</td>
<td><img src="docs/images/game-tutorial.png" alt="Training, step 1 of 6: turn with the arrow keys and shoot the target on the left"><br><b>Training.</b> The first mission teaches flying one step at a time.</td>
</tr>
<tr>
<td><img src="docs/images/game-team-results.png" alt="Red team won 3 to 2: a table of shots, hits, kills, deaths, crashes, air time, fuel, top speed and slings for two players and two bots"><br><b>Results.</b> What each player and bot did in the match.</td>
<td><img src="docs/images/lab-screen.png" alt="The flight lab: a ship climbing with its exhaust, and a panel of physics values on the left"><br><b>The flight lab.</b> Fly freely and change the physics while you fly.</td>
</tr>
<tr>
<td><img src="docs/images/editor.png" alt="The level editor on The Twins: tools along the top, the level in the middle, a small map, and the chosen body's properties on the right"><br><b>Level editor.</b> Bodies, walls, gates, pads, enemies and the rest, with every field explained.</td>
<td><img src="docs/images/editor-ship.png" alt="The ship editor: a new ship drawn as an outline, started from the bomber, with its values on the right"><br><b>Ship editor.</b> Draw a ship class of your own and set its values within the game's limits.</td>
</tr>
</table>

The screenshots are drawn by the game's own rendering pipeline, the same one the image tests check, with English chosen in the settings. Some show the shipped levels; others show small levels set up for the image tests. The game starts in Swedish; English is one setting away.

## Download and play

Release 1.0 is a package for **macOS on Apple silicon** (M1 or later): `Fysix-1.0.0-macos-arm64.zip`, with the game and its own Java, a handbook in Swedish and English, the licences and the release notes. There is no download page yet; build it from the tag with `git checkout v1.0.0` and `./gradlew :desktop:releaseZip` (a zip built again holds the same program, but its SHA-256 can differ from the released one's).

1. Unzip it and double-click `Fysix.app`.
2. The package is signed ad hoc but not notarised, so macOS stops it the first time. Choose **System Settings → Privacy & Security → Open Anyway**.

Your settings, profiles, best times, progress and your own levels go in `~/.fysix/`, and the log in `~/.fysix/logs/`. The handbook tells the rest: [English](docs/handbok/handbook.md), [Swedish](docs/handbok/handbok.md).

Not in 1.0: network play, and versions for Windows and Linux.

## Running from source

Requires a Java that Gradle can start with (tried with Java 24). The build fetches Java 21 for itself if it is missing.

```
./gradlew run
```

| Command | Effect |
|---|---|
| `./gradlew run` | Starts the game. |
| `./gradlew :desktop:appImage` | Builds `Fysix.app` with its own Java in `desktop/build/package/image`. |
| `./gradlew :desktop:releaseZip` | Builds the release zip and its SHA-256 in `desktop/build/release`, then unpacks it and starts the game from it. |
| `./gradlew sounds` | Synthesises the sound files from their parameter files in `assets/sounds/`. |
| `./gradlew labb` | Runs the physics lab: measured scenes, with a report and charts in `build/labb/`. |

## Controls

Every key can be changed under Settings, and a gamepad reaches every action the keyboard has.

| Action | Player 1 | Player 2 |
|---|---|---|
| Turn | ← → | A D |
| Thrust | ↑ | W |
| Turn the nose against your travel | ↓ | S |
| Fire | `.` | Left Shift |
| Bomb or second weapon | `-` | R |
| Ability: brake, afterburner, jump or shield pulse, by ship | `,` | Q |
| Side thrusters | O P | Z C |
| Hook or drop cargo | Enter | F |
| Map (hold) | N | Tab |
| Zoom in, out, all the way out | L, K, M | 2, 1, E |

In the menus: arrow keys, Enter, and Esc to go back. Esc pauses a match.

In the flight lab: arrow keys fly, Z/X zoom, H turns the flight aid on and off, 1 drops an object, 2 sets off an explosion, Tab opens the panel of physics values, R starts over, F is full screen and Esc goes back to the menu.

## The game in brief

- **Gravity is everywhere.** Each planet and moon pulls, and its pull fades to nothing at the edge of its range. Moons move in their orbits, and the faint line ahead of your ship shows where you are heading.
- **Speed has a soft cap.** Above it the ship slows gently, but a slingshot past a heavy body is not braked: that is how you go fastest.
- **Land softly.** A pad refuels a ship that touches down slowly enough. Hitting a wall too hard costs hull.
- **Shield, hull and energy.** The shield takes hits first and recharges. Weapons and abilities draw energy. When the hull is gone the ship explodes, its wreckage falling in the same field, and it comes back with a moment's protection while its lives last.
- **Ship classes.** Scout, Fighter, Bomber and Defender differ in acceleration, turning and weapons. The weapons: cannon, spreader, rocket, homing missile, laser, bombs and mines.
- **Modes.** Duel, Race and Waves for one to four; the team modes Battle, Capture the Flag, Collector, Ball and Hold the Zone for two to sixteen; the campaign Star Road; tournaments with a ranking list.
- **Rule sets.** Modern and Classic; Directional shields, with a shield in four parts; and Laser only, where a single hit destroys a ship.
- **Bots** in three difficulties, and named bots with personalities of their own. On the hardest level they slingshot around planets and aim past or around them.

## Level editor

Choose Editor in the main menu. It edits levels, missions, campaigns and ship classes, the shipped ones as a start for your own, and saves yours in `~/.fysix/`.

- **Levels.** Planets and moons in orbits, walls, gates, pads, zones, turrets, mines, enemies, doors, cargo, wormholes and decor, each placed with a tool. Every field shows its unit, its default and what it does. The editor shows the gravity field and a predicted path, mirrors a level, and checks it for faults. 500 steps of undo.
- **Missions.** Goals, events with triggers, conditions and actions, counters, timers and checkpoints, tried with test play from any checkpoint.
- **Campaigns** chain missions, each unlocked by the one before.
- **Ship classes.** Draw the outline and set the values, within the game's limits.

F5 test-plays what you are editing.

## Testing

```
./gradlew quick    # what every commit must pass: format, fast tests, architecture, requirements
./gradlew check    # everything, including slow tests and image tests (needs an awake screen)
```

The tests run the same game as the window, without a window: menus are walked by key presses, matches and missions are played by scripted pilots and bots, and every screen is drawn and compared with a reference image. A commit hook runs `quick`; a push hook runs `check`.

| Command | What it does |
|---|---|
| `./gradlew labb` | The physics lab: 18 set-up scenes measured against the starting values of the specification. |
| `./gradlew soak` | 1,000 bot duels and the team matches, looking for broken numbers, ships in walls and matches that never end. |
| `./gradlew perf` | The simulation's step time and memory at full load. |
| `./gradlew :desktop:smoke` | A bot duel for a minute in the real window, with sound. |
| `./gradlew :desktop:packageCheck` | Starts the built package from an empty home folder and times the way to the main menu. |
| `./gradlew :desktop:frameTime` | The frame time on a stress level at 1920 × 1080 for a minute. |

## What has been tested, and what has not

Tested by automated tests (about 2,200; at the release candidate all green apart from one reference image, which was reviewed and replaced):

- the simulation: gravity, orbits, collisions without tunnelling, landing, damage, shock waves, explosions, wreckage, tethers, doors and wormholes; the same input gives the same match, so recordings replay to the same end;
- that each of the thirteen missions is won with three stars by a scripted pilot, and that a chaos run finds none that locks up;
- that the harder bots beat the easier in more than half of their matches; that each pair of ship classes wins 35–65 % of their duels against each other; and that 1,000 bot duels and 1,760 team matches end without a broken number or a ship stuck in a wall;
- that every screen fits at 1280 × 720 and 1024 × 640, in Swedish and English, at 100, 150 and 200 % text;
- that every screen is drawn as its reviewed reference image;
- the editor's tools, checks, undo and test play, through its logic without a window;
- the physics lab's measurements, for every requirement they belong to.

Tested in the real window and the built package:

- a bot duel for a minute with sound, at 53–65 frames a second, with no logged errors;
- that the game starts from an empty home folder and reaches the main menu within 5 s on the builder's Mac (4.24 s, 2026-12-22), with no logged errors;
- the frame time on the stress level: 0.18 % of frames over 16.7 ms (the limit is 1 %), measured on 2026-12-22 on the M1 with other programs running. A run minutes before, at a higher load, went over the limit (2.06 %); both are in the gate report.

Not tested by a person:

- **The feel.** How the controls, camera, sound and music come across, and whether the game is fun. The customer approved the release without playing it, on the builder's account.
- **The look.** Whether it is good-looking and easy to read.
- **The editor.** Whether a person can build a level, mission or ship class without help.
- **Other machines.** Gamepads with real hardware, any Mac but the builder's, and Windows and Linux.

## Status

Release 1.0.0 passed its gate on 2026-12-22 ([docs/release/1.0/grindrapport.md](docs/release/1.0/grindrapport.md)). The customer approved what only a person can judge without a play session, "utan egen kontroll" ([docs/release/1.0/beslut.md](docs/release/1.0/beslut.md)).

**Final state of the release:** the gate passed on 2026-12-22, approved by the customer without a play session, "utan egen kontroll". Tagged `v1.0.0` (`f6493eb0`). `Fysix-1.0.0-macos-arm64.zip`, built from the tag: 47.3 MB, SHA-256 `402d228fb603fbaa0075c9f933d22502af979ed3bdbc5fe70894b8878359650b`; its own start check from the unpacked zip passed, the main menu at 4.73 s.

The game was built in waves against a specification of 416 requirements, each traced to the tests that show it. At the release 387 are done (41 of them on the customer's approval at the gate), 25 are planned for later (network play, Windows and Linux) and 4 are struck.

The game's code and content: © 2026 Fysix, all rights reserved ([LICENSE](LICENSE)). The third-party parts have their own licences, in [desktop/licenses/](desktop/licenses/).

## Further reading

Most of the project's documents are in Swedish; the decision records and the release documents are in English.

- [docs/handbok/handbook.md](docs/handbok/handbook.md): the player's handbook (and [in Swedish](docs/handbok/handbok.md))
- [docs/release/1.0/versionsanteckningar.md](docs/release/1.0/versionsanteckningar.md): the release notes and known limitations
- [docs/how-we-worked.md](docs/how-we-worked.md): how the game was built
- [docs/krav/kravspecifikation.md](docs/krav/kravspecifikation.md): what the game should be, and [docs/krav/matris.md](docs/krav/matris.md): which tests show each requirement
- [docs/genomforandeplan.md](docs/genomforandeplan.md): the plan the build followed, wave by wave
- [docs/arkitektur/](docs/arkitektur/): the modules and their interfaces
- [docs/adr/](docs/adr/): why things are as they are
- [docs/material.md](docs/material.md): every sound, picture, font and library, with its source and licence
- [docs/waves/](docs/waves/): what happened in each wave
- [CLAUDE.md](CLAUDE.md): the rules for working in the repository
