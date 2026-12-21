# Fysix 2 – handbook

Fysix 2 is a space game where you fly a ship by rotation and thrust under inertia, in a world of planets, moons and walls. Gravity is both obstacle and tool. Up to four play at the same computer, against each other, together or against the computer.

## Before you start

- **Computer:** a Mac with Apple silicon (M1 or later). The game does not run on a Mac with an Intel processor, and there is no version for Windows or Linux yet.
- **No Java needed.** The game carries its own Java runtime.
- **Gamepads** are supported, but no gamepad has been tried with real hardware. The keyboard is the safe choice.

## Starting the game the first time

1. Unpack the zip file (double-click it). You may move `Fysix2.app` to your Applications folder.
2. Double-click `Fysix2.app`.

The game is not signed with a developer certificate from Apple and not checked (notarised) by Apple. The first time, macOS therefore says it cannot verify that the app is free of malware, and does not open it. To open it anyway, once:

1. Try to open `Fysix2.app` and click **Done** (or **OK**) in the box that appears.
2. Open **System Settings → Privacy & Security**.
3. Near the bottom it says that "Fysix2" was blocked. Click **Open Anyway** and confirm with your password or Touch ID.

On macOS 14 and earlier you can also right-click (or Control-click) the app, choose **Open**, then **Open** in the box. After the first time the game starts as usual.

## The menus

The menus are steered with the **arrow keys**, **Enter** selects and **Esc** goes back. The line at the bottom of the screen says which keys apply there. With a gamepad: the left stick chooses, **A** selects and **Start** goes back.

The main menu: **Play**, **Tournament**, **Flight lab**, **Editor**, **Settings**, **Profiles**, **Credits** and **Quit**. Behind it, two bots fly a duel, dimmed and silent.

## The keys

Players 1 and 2 share the keyboard. Everything can be changed under **Settings → Controls**, where there is also a key tester that shows which keys work together.

| Action | Player 1 | Player 2 |
|---|---|---|
| Turn left / right | ← / → | A / D |
| Thrust | ↑ | W |
| Turn against travel | ↓ | S |
| Fire | . (full stop) | left Shift |
| Second weapon (bomb) | - (minus) | R |
| Ability (afterburner) | , (comma) | Q |
| Tether | Enter | F |
| Side thrust left / right | O / P | Z / C |
| Zoom in / out | L / K | 2 / 1 |
| Full zoom out | M | E |
| Map | N | Tab |

**Esc** pauses a match. On a Swedish keyboard, minus may be on the key marked +; that has not been tried. Players 3 and 4 have a gamepad each by default.

## Play

Under **Play** you choose the **Mode**, the level, the rules, the players (human, bot or none) and each ship with its load, then **Start**.

- **Duel:** two to four ships against each other, with lives and series ("first to …").
- **Race** and **Race, first past the post:** fly through the gates in order, against the clock or against the others. The best times are kept for each level and set of rules.
- **Waves:** hold out against the computer's ships, which come in waves.
- **Mission:** see below.
- **Team games:** **Battle**, **Capture the flag**, **Collect**, **Ball** and **Hold the zone**, for two to sixteen ships (Collect and Hold the zone up to eight), with bots in the free places.

The ship classes are scout, fighter, bomber and defender, with different speed, turning, weapons and abilities. The sets of rules change the conditions, for example **Classic**, **Directional shields** and **Laser only**.

## Missions and the campaign

Choose the mode **Mission** under **Play**. The campaign **Stjärnvägen** has thirteen missions, with **Övningen**, the practice, first; a mission opens when the one before it is won. Each mission gives up to three stars for time, fuel and damage, and a briefing before the start says what to do. The pause menu can start the mission again. Progress is kept for each profile. With English chosen, the missions' names, briefings and texts are in English too.

## Tournament and profiles

**Tournament** plays a round in which everyone meets everyone once, with a table. Under **Profiles** you make a profile with a name and a colour; it gathers statistics, stars and aerobatics, unlocks new looks for the ship, and has a place on the **Ranking**.

## The flight lab

The **Flight lab** is a place to try flying and feel the physics. The arrow keys steer, **Z/X** zoom, **H** turns on the flight aid, **1** drops an object, **2** makes an explosion, **Tab** shows the controls for the physics' values, **R** starts again, **F** toggles full screen and **Esc** goes back to the menu.

## The editor

In the **Editor** you build your own levels, missions, campaigns and ship classes. The line at the bottom lists the tools and their keys, for example **W** wall, **B** planet, **S** start and **F5** test play. **Ctrl+Z** undoes and **Ctrl+Y** redoes. A level of your own that is free of errors can then be chosen under **Play**.

## Settings

Under **Settings** are **Sound** (volumes), **Picture** (window size, full screen, v-sync, distortion, screen shake, flashes, particles), **Camera** (predicted path, auto zoom, zoom level, split screen at start), **Reading and language** (text size, colour vision, fewer flashes, Swedish or English), **Play** (thrust and ability held or toggled, ghost in races, background grid) and **Controls** for each player, keys and gamepad buttons alike.

## Where your files are

The game keeps everything of yours in the folder `.fysix2` in your home folder (`~/.fysix2`): settings, profiles, best times, progress, ranking, your own levels, missions, campaigns, ships and building blocks. It also holds:

- `flygningar/`: a recording of every match and every flight in the flight lab;
- `logs/`: the game's log, `fysix2.0.log` for the latest start and the ones before in `fysix2.1.log` and on.

A file that cannot be read is moved aside with the ending `.trasig`, and the game says so in the main menu.

Finder hides the folder by default. Choose **Go → Go to Folder…** (Shift-Cmd-G) and type `~/.fysix2`.

**Starting over:** quit the game and move the folder `~/.fysix2` to the Bin. The next time the game starts, everything is as the first time. Removing `Fysix2.app` does not remove your files.

## If something goes wrong

Start the game again. If the window never opens: is the display asleep? Wake it and try again. The log in `~/.fysix2/logs/` says what happened.
