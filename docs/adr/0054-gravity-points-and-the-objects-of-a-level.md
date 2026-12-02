# 0054 Gravity points, and the objects a level will hold

**Status:** in force. 2026-12-01. Wave W5. Adds `GravityPointDef`, `PadDef`, `ZoneDef` and `GateDef` to `format.api` and four lists to `LevelDef`, in level format 5 (still growing in W5, `0052`). Written in English at the customer's request.

## Context

Chapter 7 lists the objects a level can hold. W5 brings four of them: the gravity point (FX_R07.03.03), the pad or station (FX_R07.03.08), the zone (FX_R07.03.09) and the gate (FX_R07.03.10). Adding a list to `LevelDef` changes every place that builds one in full, so the four come into the format together. They are built one after the other.

## Decisions

- **Level format 5 has four more lists:** `gravityPoints`, `pads`, `zones` and `gates`. The migration from version 4 gives each level empty lists.
- **A gravity point** has an id, a place, a core radius, a strength and a range. It pulls toward itself, or pushes away when the strength is negative, with:
  - the full strength within the core, so the pull never grows without bound;
  - falling off with the square of the distance beyond the core;
  - fading to zero over the last fifth of the range, as a body's pull does (FX_R04.08).
  It has no surface: nothing hits it or lands on it. It counts in every pull the simulation computes: moving, the predicted path, and the checks of a level's start points. The strength is checked to within 1,000 e/s² either way, and the range must lie beyond the core.
- **Pads, zones and gates are refused by the checks until each has its effect in the game**, with the message "not yet part of the game". A level can therefore never store one of them without it doing anything (FX_R07.04).
- **The soft speed cap ignores gravity points:** it holds back only outside the range of a body. A gravity point's pull therefore cannot carry a ship past the cap. Whether it should is left for the customer.

## Consequences

- No reference sum changes: no shipped level has a gravity point.
- The editor (W5) will place gravity points like any object; the flight lab cannot yet show one.

## Addendum, 2026-12-01: pads

- **A pad is a slab of wall** 20 e thick under its top, named as the pad, which ships hit and land on as on any wall. It is never deadly, even where the rules make walls deadly.
- **A ship of a class that stands landed on a pad** that serves its team (or every team, with team −1, FX_R07.08) gets, each step:
  - fuel at `pad.fuelRate` (25 per second) up to its class's full tank;
  - hull at `pad.repairRate` (20 per second) up to its class's hull;
  - on a checkpoint pad, that pad as where it comes back. It comes back just above the pad's top, nose up, and the `Respawned` event gives start point −1.
- **Changing equipment** (the fourth service) waits for the equipment ships carry; the checks refuse it until then. FX_R07.03.08 and FX_R02.12 stay in progress until it comes.
- Tuning format 5 adds `pad.fuelRate` and `pad.repairRate`.

## Addendum, 2026-12-01: zones

- **A zone** is a polygon (at least three corners). What lies inside it feels:
  - its pull in a fixed direction, added to every other pull, also in the predicted path;
  - its drag, added after the level's, which draws the velocity of ships in flight, loose objects and shots toward the zone's current. A current therefore needs a drag to act; a zone with a current and no drag is refused;
  - its damage: a ship inside loses that much per second, with the new cause `DamageCause.ZONE` in `sim.api`;
  - its ban on firing: no weapon fires from a ship inside.
- **Triggers** (the sixth property in chapter 7) belong to the mission system and come with it in W7; FX_R07.03.09 stays in progress until then.
- **Checks:** a zone's pull within the level's limit for a uniform pull, its drag from 0 to 10 per second, and its damage not negative.
- **Not yet in the client:** zones, pads and gravity points are not drawn; that comes with the editor's look of a level.

## Addendum, 2026-12-01: a pad fills the level's tank

A pad fills a ship's tank to what a full tank holds on the level: the class's tank, or on a level with scarce fuel its share (`fuel.scarceShare`). Before, it filled a scarce tank to the class's whole tank, so that scarce fuel was scarce only until the first landing (`docs/waves/W5/banor.md`, B4).

## Addendum, 2026-12-02: the soft cap spares what the level moves (W5 gate, flight lab B1)

The soft cap brakes speed above 450 e/s in open space, but never within a body's range, so that a passage is never braked (FX_R04.15). Gravity points and zones were not spared, so the cap braked what they gave. Solvinden's 1,200 e/s wind carried at about 898 e/s wherever no planet was in range. A fast pass by a gravity point lost up to 112 e/s, and a slow one could be caught into orbit.

**The cap now spares an object within a gravity point's range, and in a zone that pulls or carries** (a gravity, or a current with drag). The path prediction spares the same places. A current therefore carries at its own speed, and a pass by a gravity point is not braked. Outside them, speed above the cap falls back as before.

Solvinden's wind now carries at its own 1,200 e/s, so its race is faster than before. Whether the level is still fair with that wind is a question for the playtest.
