# 0134 Release 1.0, stream F: a sound for each weapon and event, and recordings named by their mode

**Status:** in force. 2026-12-21, release 1.0, stream F (`docs/release/1.0/stream-f.md`). Written in English, as the release's documents are. It adds constants to `clientcore.api`'s `Sound` (additions as `0034` counts them; `AudioPort` is unchanged) and changes what `clientcore.api`'s `FlightFiles.saveMatch` names a team match's file. No file format changes.

## Context

FX_R15.02 (Ska): "Varje händelse ska ha ett eget ljud: skott, sköldträff, skrovträff, väggkontakt, explosion i varje storlek, plock, landning, tankning, målsökning och varningar för lågt bränsle och skrov. Inga två ska dela ljud."

Before this note:

- every weapon's shot played `SHOT`, the cannon's, though W8 added the spreader, the rocket, the homing missile and the laser, and W6 the bomb and the mine;
- a pickup (`SimEvent.PickedUp`, since W6) was not heard;
- a tank filling on a pad had no sound, and the simulation tells no event for it;
- a homing missile's seeking had no sound, and the simulation tells no event for that either.

`FlightFiles.saveMatch` named every mode but race, waves and mission `duell-…`, and its log said "Duellen sparad", so a team match's recording was saved and logged as a duel's (`0078` came before the team modes of W8).

## Decision

### The new sounds

Nine sounds, each from its own parameter file under `assets/sounds/`, made by `./gradlew sounds` as `0032` makes the others:

| `Sound` | Id | Heard when | How it differs |
|---|---|---|---|
| `PICKUP` | `pickup` | a ship takes a pickup (`PickedUp`), at the ship | a short rising sine chirp, 990 to 1480 Hz |
| `REFUEL` | `refuel` | a landed ship's tank fills | a loop, a noisy square at 147 Hz |
| `MISSILE_FLIGHT` | `flight-missile` | a homing missile flies | a loop, a thin saw at 1250 Hz |
| `SHOT_SPREADER` | `shot-spreader` | the spreader fires | a noisy square falling 620 to 310 Hz, 0.14 s |
| `SHOT_ROCKET` | `shot-rocket` | a rocket is fired | a noisy saw falling 240 to 110 Hz, 0.35 s |
| `SHOT_MISSILE` | `shot-missile` | a homing missile is launched | a saw rising 220 to 660 Hz, 0.45 s |
| `SHOT_LASER` | `shot-laser` | the laser fires | a sine falling 2200 to 600 Hz, 0.2 s |
| `SHOT_BOMB` | `shot-bomb` | a bomb is dropped | a low sine thud, 180 to 120 Hz |
| `SHOT_MINE` | `shot-mine` | a mine is laid | a short square blip at 260 Hz, 0.09 s |

Each stays above the engine's top (FX_R15.01), and no two files are alike (`AudioTest.everyEventHasASoundOfItsOwn`).

### How they are named and wired

- **A weapon's shot is `shot-<weapon>`.** `AudioDirector` plays a `Fired` or `TurretFired` event's weapon's own shot when the game has one, and `SHOT` when it has none. The cannon has none: `SHOT` is its sound. A new weapon without a sound of its own is heard as the cannon; `AudioTest.eachWeaponIsHeardWithAShotOfItsOwn` reads `assets/data/weapons/` and fails for it. Shrapnel is the one weapon file left out: it is the pieces an explosion throws out, which no ship and no turret fires.
- **A weapon's sound in flight is `flight-<weapon>`.** While any shot of such a weapon flies within hearing, its tone plays from the loudest of them, placed by its side. Only the homing missile has one. The simulation tells no lock, so the tone is the missile's flight, which is when it seeks.
- **The tank filling is read from the world**, as the warnings are: a ship that stands landed, is not destroyed, and has more fuel than in the previous frame is filling. A pickup or a comeback in the same frame fills a tank at once and is not counted. The tone plays from the loudest such ship.
- **The two tones play only while they are heard.** They play outside the 32 voices of the effects, as the gravity tone does, but they are started when first heard and stopped when no longer heard, so a match without them plays no extra voices. A passing wave lowers them as it lowers the rest.

The sound's tests use the shipped files: a pad level of their own for the tank, and a scout firing at a fighter for the missile.

### A team match's recording

`FlightFiles.saveMatch` names a team match's file by its mode: `strid-`, `flagga-`, `samlarkamp-`, `boll-` or `zon-`, for `battle`, `flag`, `collect`, `ball` and `hold`. Its log says "Lagmatchen sparad i …" or "Lagmatchen kunde inte sparas i …". A team mode's setup begins with its mode, points and time joined by slashes (`flag/3/120`), so the mode is the first word up to a slash. Any other mode is still named as before, and an unknown one as a duel's.

The name is only for the reader. A recording is read and played by its content, so one saved under `duell-` before this note plays back as it did (`MatchFilesTest`).

### Not decided here

Whether the sounds sound good, and whether they can be told apart by ear, is for the human check. The builder cannot hear them.

## Consequences

- A weapon added later is heard as the cannon until it gets a `shot-<weapon>` sound; the test of the weapons says so.
- `Sound` has nine constants more, so the game loads nine files more. The window program loads every `Sound` (`GdxAudio`), as before.
- A mission may play the new one-shot sounds by name, as it may any other that plays once (FX_R10.04.32); the two tones loop and are not offered.
- The tank's tone follows the fuel the world shows, not an event of the simulation. A tank that fills for another reason while the ship stands landed would be heard too; the game has no such reason today.
