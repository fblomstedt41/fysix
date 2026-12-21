# Fysix

*[Svenska](README.sv.md)*

A 2D game where you fly a ship by rotation and thrust among planets, moons and walls, and where gravity is the main mechanic: it pulls, slings, shields and gets in the way. Up to four players at one computer, against each other or against bots. Written in Java 21 with libGDX. Rebuilt from scratch after the original Fysix of 2007–2010: this is the first complete version.

**Status:** release 1.0.0 is a release candidate. It is waiting for the customer's play session and sign-off at the release gate, `docs/release/1.0/grindrapport.md`. After that, the tag `v1.0.0` is set.

<!-- INTEGRATOR: write the release's final state on the line below (the gate's outcome, the sign-off, the tag v1.0.0, the zip's SHA-256). -->
**Final state of the release:** _filled in at the release gate._

## Screenshots

<table>
<tr><td width="50%"><img src="docs/images/game-menu.png" alt="The main menu"><br><sub>The main menu</sub></td><td width="50%"><img src="docs/images/game-setup.png" alt="Setting up a duel: mode, level, rules and players, with a picture of the level"><br><sub>Setting up a duel: mode, level, rules and players, with a picture of the level</sub></td></tr>
<tr><td width="50%"><img src="docs/images/game-battle.png" alt="Battle, a team mode: red against blue, with the radar at the bottom"><br><sub>Battle, a team mode: red against blue, with the radar at the bottom</sub></td><td width="50%"><img src="docs/images/game-mother-combat.png" alt="A mother ship, whose core, engine, turrets and hangar are knocked out one by one"><br><sub>A mother ship, whose core, engine, turrets and hangar are knocked out one by one</sub></td></tr>
<tr><td width="50%"><img src="docs/images/game-waves.png" alt="Waves: hold out against the computer's ships"><br><sub>Waves: hold out against the computer's ships</sub></td><td width="50%"><img src="docs/images/game-flag.png" alt="Capture the Flag, one of five team modes"><br><sub>Capture the Flag, one of five team modes</sub></td></tr>
<tr><td width="50%"><img src="docs/images/game-campaign.png" alt="The campaign Star Road: thirteen missions, each unlocked by the one before"><br><sub>The campaign Star Road: thirteen missions, each unlocked by the one before</sub></td><td width="50%"><img src="docs/images/game-tutorial.png" alt="Training, the first mission: learning to fly one step at a time"><br><sub>Training, the first mission: learning to fly one step at a time</sub></td></tr>
<tr><td width="50%"><img src="docs/images/editor.png" alt="The editor, here on the level The Twins"><br><sub>The editor, here on the level The Twins</sub></td><td width="50%"><img src="docs/images/lab-screen.png" alt="The flight lab, with the physics values on a panel you can change as you fly"><br><sub>The flight lab, with the physics values on a panel you can change as you fly</sub></td></tr>
</table>

The screenshots are drawn by the game's own rendering pipeline, the same one the image tests check on every full build, with English chosen in the settings. The game starts in Swedish; English is one setting away.

## The game in short

- **Flying:** rotation and thrust with inertia, gravity from planets and moons in orbits, slingshots around bodies, landing and refuelling on pads, and a soft speed cap that does not brake a slingshot.
- **Duel and race:** for one to four players, on five duel levels (two of them caves) and five race levels with gates, best times and a ghost of the best lap.
- **Waves:** hold out against the computer's drones, fighters, bombers and minelayers.
- **Team modes:** Battle, Capture the Flag, Collector, Ball and Hold the Zone, for two to sixteen ships. Named bots fill empty seats, and two players can fly a mother ship together.
- **The campaign Star Road:** thirteen missions with goals, events and up to three stars, starting with Training.
- **Ship classes and weapons:** Scout, Fighter, Bomber and Defender; cannon, spreader, rocket, homing missile, laser, bomb and mines; jump, shield pulse, afterburner and brake.
- **Tournaments, profiles and a ranking list.**
- **The editor:** your own levels, missions, campaigns and ship classes, with test play.
- **The flight lab:** fly freely and change the physics values while you fly.
- **Settings:** sound, picture and window size, camera, text size, colour vision, fewer flashes, Swedish or English, and every key and gamepad button for every player.

What has been shown, and how, is listed further down. How the game feels and sounds, and whether it is fun, is for a person playing it to judge: that is the customer's play session at the release gate (`docs/release/1.0/spelpass.md`).

## Download and play

Release 1.0 is a package for **macOS on Apple silicon** (M1 or later), `Fysix-1.0.0-macos-arm64.zip`. It holds the game with its own Java, a handbook in Swedish and English, the licences and the release notes. Unzip it and double-click `Fysix.app`.

The package is signed ad hoc but not notarised, so macOS stops it the first time. To open it, choose **System Settings → Privacy & Security → Open Anyway**.

- Handbook: `docs/handbok/handbook.md` (English), `docs/handbok/handbok.md` (Swedish).
- Known limitations: `docs/release/1.0/versionsanteckningar.md`.

Not in 1.0, by the customer's decision of 2026-12-21: network play (wave W10) and versions for Windows and Linux. No gamepad has been tried with real hardware.

The game's code and content: © 2026 Fysix, all rights reserved (`LICENSE`). The third-party parts have their own licences, in `desktop/licenses/`.

## Build and run

You need a Java installation that Gradle can start with (tried with Java 24). Java 21 for the build itself is downloaded if it is missing.

```
./gradlew run            start the game. Menus: arrow keys, Enter, Esc. In a duel,
                         player 1 flies with the arrow keys: period fires, minus drops a bomb,
                         comma is the afterburner. Player 2 flies with W A S D: left Shift
                         fires, R drops a bomb, Q is the afterburner. Esc pauses.
                         All keys can be changed under Settings.
                         The flight lab is on the main menu: arrows fly, Z/X zoom, H flight aid,
                         1 an object, 2 an explosion, Tab the tuning panel, R restarts,
                         F full screen, Esc back to the menu. Every flight is recorded in
                         flygningar/ (from the package in ~/.fysix/flygningar/, with the log
                         in ~/.fysix/logs/)
./gradlew labb           run the physics lab; report and charts in build/labb/
./gradlew :desktop:appImage      build the game with its own Java for this system in
                         desktop/build/package/image (on macOS Fysix.app); unsigned
./gradlew :desktop:packageCheck  start the package and check that the main menu is reached
                         within 5 s with no logged errors; report in
                         build/package-check/report.md (needs an awake screen)
./gradlew :desktop:releaseZip    make the release: desktop/build/release/Fysix-1.0.0-macos-arm64.zip
                         with the package, the handbook, the licences and the release notes,
                         and its SHA-256 beside it; unzips it and starts the game from it
                         (needs an awake screen)
./gradlew :desktop:frameTime     measure the frame time on the stress level (FX_R19.01) at
                         1920 × 1080 for a minute; report in build/frame-time/report.md
                         (awake screen, nothing else running)
./gradlew soak           1,000 bot matches; report in build/soak/rapport.md
./gradlew sounds         make the sound files from the parameter files in assets/sounds/
./gradlew quick          what every commit must pass: format, fast tests, architecture, requirements
./gradlew check          quick + slow tests + image tests (needs an awake screen)
./gradlew spotlessApply  format the code
./gradlew kravGenerate   update the requirement matrix and the tables in the specification
tools/hooks/install.sh   turn on the commit hooks (once after cloning)
tools/hooks/test-hooks.sh  show that the hooks reject what they should
```

## How it was built

The game was built in waves, W0 to W9b, against a specification of 416 requirements (`docs/krav/krav.yaml`). A requirement marked as done has a test tagged with it; one that only a person can judge is closed by the customer. Every commit runs formatting, the fast tests, the architecture rules and a requirement check. At the release candidate the full run had 2,203 tests, image tests included.

Review agents (`.claude/agents/`) review the requirements, the architecture, the images, the flight lab and the play tests; they do not build.

At the release candidate:

| Requirements | Count |
|---|---|
| Done | 345 |
| Waiting for the release gate's human check or a last measurement | 42 |
| Planned for later (network play, Windows and Linux) | 25 |
| Struck | 4 |

How the work was done: `docs/how-we-worked.md`. Most of the project's documents are in Swedish; the decision records (`docs/adr/`) and the release documents are in English.

## What has been shown

Only what a test run or a person has shown is listed here. The evidence is in `docs/krav/matris.md`, `docs/waves/` and `docs/release/1.0/`. The Swedish README has the full table, wave by wave.

| Area | What | Evidence |
|---|---|---|
| Build | Every commit is formatted and tested; requirements are traced to tests | `./gradlew check`; `tools/hooks/test-hooks.sh` |
| Simulation | Gravity, bodies in orbits, collisions without tunnelling, ship control, the same course from the same input; shock waves, explosions, shrapnel, loose objects; doors, cargo and tethers; wormholes and walls that wear away | The tests in `sim` |
| Physics lab | 18 set-up scenes measured against the starting values in chapter 21 of the specification: every measurement tied to a requirement holds; departures from guide values are reported | `./gradlew labb` writes `build/labb/rapport.md` |
| Formats | Levels, tuning, ships, weapons, rules, missions and settings as JSON, with errors that name the file and field; old versions are read and migrated | The tests in `format` |
| Recordings | Flights and matches are recorded and replay to the same end, and refuse another program version, level or data | The tests in `session`, `client-core` and `desktop` |
| Bots | Three difficulties: the harder beats the easier in more than half of the matches, and none fires at a protected ship. On the hardest level they slingshot around bodies and aim past or around a planet | The tests in `ai`; `./gradlew :ai:slowTest` |
| Matches | 1,000 bot duels and 1,760 team matches with no invalid number, no ship stuck in a wall, and every match ending by its time limit | `./gradlew soak` |
| Missions | Each of the thirteen missions is won with three stars by a scripted pilot; a chaos run finds no mission that locks up. Whether a person can win them, and whether Training teaches, is not tested | The tests in `client-core`; `./gradlew :client-core:slowTest` |
| Screens | Every screen fits at 1280 × 720 and 1024 × 640, in Swedish and English, at 100, 150 and 200 % text. With four players in one shared view at 1024 × 640 and 200 % text, the goal box covers a panel | The tests in `client-core`; image tests in `client-gdx`, against references approved by `bildgranskare` |
| Package | `Fysix.app` starts from an empty folder and reaches the main menu with no logged errors, within 5 s on the builder's Mac (2.95 s on 2026-12-19; 4.32 s at the release candidate). The start check of the release zip took 5.62 s at the release candidate while the machine was heavily loaded; it is to be run again on a quiet machine | `./gradlew :desktop:packageCheck`; `./gradlew :desktop:releaseZip` |
| Frame time | On the stress level at 1920 × 1080: 0.04 % of frames over 16.7 ms (limit 1 %), measured on the builder's M1 on 2026-12-19. One measurement, not a test. At the release candidate, with the machine heavily loaded by other programs, it went over the limit (2.30 % and 5.26 %); it is to be measured again on a quiet machine | `./gradlew :desktop:frameTime` |

Not shown by anyone yet:

- How the game feels and sounds, and whether it is fun. This is the customer's play session.
- Whether the new look is good-looking and easy to read.
- Whether a person can build a level, mission or ship class in the editor without help.
- Gamepads with real hardware.
- The package on any Mac but the builder's.

Everything has been tried on macOS with Apple M1 only. Windows and Linux are not tried.

## Finding your way

| If you want to | Read |
|---|---|
| know what the game should be | `docs/krav/kravspecifikation.md` |
| know the order it was built in and how it is verified | `docs/genomforandeplan.md` |
| see which requirements are done and which tests show them | `docs/krav/matris.md` |
| understand the modules and interfaces | `docs/arkitektur/` |
| know why something is as it is | `docs/adr/` |
| see what happened in a wave | `docs/waves/W<N>/` |
| play the game, or see what release 1.0 holds | `docs/handbok/`, `docs/release/1.0/` |
| work in the repository | `CLAUDE.md` |

## Structure

```
format/      data formats (plain Java)
sim/         the simulation (plain Java)
ai/          bots (plain Java)
session/     match loop, replay, statistics (plain Java)
client-core/ the game's flow, menus, camera, HUD, controls, sound direction, the editor window as logic (plain Java)
editor-core/ the level editor's logic without a window (plain Java)
testkit/     test help: requirement tags
kravtool/    requirement tracing: matrix and check
lab/         the physics lab: scenes that measure the simulation
archtest/    architecture rules
client-gdx/  rendering pipeline, drawing the draw list, text, sound, gamepads, the editor window in scene2d (libGDX)
desktop/     the program's window and the package (libGDX)
assets/      shaders, data, levels, missions and sounds
docs/        requirements, plan, decisions, architecture, wave reports, release, images
tools/hooks/ commit hooks
.claude/     review agents and the /vaggrind skill
```
