# Fysix 1.0.0 – release notes

Fysix is a space game for one to four players at one computer. You fly a ship by rotation and thrust under inertia among planets, moons and walls, and gravity is both what pulls you down and what slings you on. It is rebuilt from scratch after the original Fysix of 2007–2010, and 1.0 is its first complete version.

## What is in it

**Fly.** Every ship turns and thrusts under inertia in a world where every body pulls. Land on pads, sling round a planet for speed, ride a pressure wave or be crushed by it. A flight aid, a predicted path and an automatic zoom help when you want them.

**Fight.** Duels for two to four, with lives and series. Four ship classes (scout, fighter, bomber and defender), a cannon and a second weapon, among them bombs, mines, a spreader, rockets, homing missiles and a laser, and abilities such as afterburner, jump and shield pulse. Four sets of rules: Modern, Classic, Directional shields and Laser only.

**Race.** Through the gates in order, against the clock or first past the post, on five race levels, with the best times kept and a ghost of the best lap.

**Hold out.** Waves of the computer's drones, fighters, bombers and minelayers on the level Vågbrytaren.

**Play together.** Battle, Capture the flag, Collect, Ball and Hold the zone for two to sixteen ships, with named bots of three skills and their own personalities in the free places, and a mother ship that two can fly together, one at the helm and one at the turrets.

**The campaign.** Stjärnvägen: thirteen missions, starting with the practice; in one of them, Flykten, a star explodes and its wave chases you out. Each gives up to three stars for time, fuel and damage. The missions' names, briefings and texts are in Swedish and English.

**Tournament, profiles and ranking.** Everyone meets everyone once in a tournament; a profile keeps your statistics, stars and aerobatics, unlocks looks for your ship and has a place on the ranking.

**The editor.** Build levels, missions with goals and events, campaigns and ship classes of your own, test-play them, and find them in the game.

**The flight lab.** A place to fly freely and to try the physics with its values on a panel you can change as you fly.

**The main menu** has two bots flying a duel behind it, dimmed and silent.

**Settings.** Sound, picture and window size, camera, text size and colour vision, Swedish or English, and every key and gamepad button for every player. A gamepad reaches every action the keyboard has.

The handbook (`Handbok.html` in Swedish, `Handbook.html` in English, beside the app in the zip) tells how to start the game, the keys, the modes and where your files are.

## Known limitations

- **macOS on Apple silicon only.** The game runs on a Mac with an M1 or later chip. It does not run on a Mac with an Intel processor. There is no version for Windows or Linux yet.
- **Not signed and not notarised.** The app is not signed with an Apple developer certificate and not notarised by Apple. macOS stops it the first time; the handbook shows the one-time step (System Settings, Privacy & Security, "Open Anyway").
- **Gamepads not tried with real hardware.** Gamepads are supported in the code and tested without one, but no gamepad has been connected and played with.
- **No network play yet.** Playing over a network is planned for a later version.
- **No Windows or Linux build yet.**

## Known issues

Known and accepted for 1.0 (`docs/adr/0131`). None stops a match or loses a file.

- **Sounds not yet made.** A jump, the pulse, a capture, a goal and a dry return have no sound of their own.
- **Rare physics cases.**
  - A ram against a ship standing at a wall can miss when the rammer bounces.
  - A racer that runs dry can come back inside a moon.
  - Deep heaps of shaped stones can wedge or never quite come to rest, most of all on an orbiting moon. No shipped level has such a heap.
  - A moon circling a moving planet can pass into a mother ship; no shipped level has that.
- **Mother ships.**
  - With two carriers, one can be pinned against a planet by the other while that one's helm is idle; it gets free as soon as the other moves.
  - Bots do not attack a mother ship that no one crews.
- **The setup** offers bombs under the rule set Bara laser, where they do nothing.
- **Hold the zone:** the starting side wins somewhat more often (62–74 % on four of six measured setups).
- **Not judged by a person.** The customer approved the release without playing it (`docs/release/1.0/beslut.md`). How the ships feel in the hand, how the sounds and the music sound, how the game looks and reads, the editor, the tutorial for a beginner, several people playing together and gamepads: none of it has been tried by a person for this release. It is accepted on the tests and the reviews.
- **Built and tested on one Mac.** Every check of the release was run on the builder's Mac. A workflow on GitHub also runs the quick checks on macOS, Linux and Windows; on Windows it failed until after the release, because the requirement matrix came out in another order there (fixed on `main`).

There was no play session before the release; what players find is fixed in a later version.

## Download

The release is `Fysix-1.0.0-macos-arm64.zip`, built from the tag `v1.0.0`. Its SHA-256 cannot be written inside the zip itself; it is in the file `Fysix-1.0.0-macos-arm64.zip.sha256` beside it and in the README's final state of the release.

SHA-256 of the released zip (written after the tag, so not in the copy inside the zip): `402d228fb603fbaa0075c9f933d22502af979ed3bdbc5fe70894b8878359650b`

The zip holds `Fysix.app`, the handbook in Swedish and English, the game's licence (`LICENSE.txt`), the licences of the third-party software it is built with (`Licenses/`) and these notes.

© 2026 Fysix. All rights reserved. The third-party parts are under their own licences, listed in the package's licence folder.
