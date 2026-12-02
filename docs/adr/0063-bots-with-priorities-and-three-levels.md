# 0063 Bots with priorities and three difficulty levels

**Status:** in force. 2026-12-02. Wave W6. Changes `ai.api` (`Bots.duel` replaces `Bots.simple`) and `sim.api` (`WorldView.pads`), and adds a file format to `format.api`: the bots' data (`BotsDef`, version 1). Written in English at the customer's request.

## Context

The requirements:
- **FX_R12.02:** the behaviour is chosen in priority order: avoid a crash, avoid shots, refuel or repair when needed, do the task or attack, otherwise patrol.
- **FX_R12.03:** computer ships use the predicted path (FX_R04.21) so as not to fall into bodies or fly into walls, and can hover and hold an orbit.
- **FX_R12.04:** at least three difficulty levels, differing in reaction time, aim error, eagerness to attack, and whether the aim allows for gravity.

The plan's automatic proof for W6: a harder bot beats an easier one in more than half the matches at every step; bots die of planets and walls in at most a set share of matches; a bot does not shoot at a protected ship. The W4 telemetry report left one flaw for the bots, B1: two bots that touch stop fighting.

The enemy types (FX_R12.06), behaviours chosen in the editor (FX_R12.07) and the Waves mode are not part of this decision.

## Decisions

### One bot that fights, in place of the simple bot

`Bots.duel(bots, level, ship, weapon, seed)` makes the duel bot. It replaces `Bots.simple`, which is removed: the game, the soak and the tests now fly the duel bot. `Bots.racer` is unchanged and still flies races.

The bot is given the ship class it flies (for a whole hull and shield), the weapon it fires (for the lead and how long a shot lives), and a seed for its aim error. It learns its full tank as the most fuel it has seen, because on a level with scarce fuel the tank holds less than the class (FX_R03.09).

### The priority order (FX_R12.02)

Each time the bot thinks, it takes the first of these that applies:

1. **Avoid a crash.**
   - It works out the path it would coast along with the engine off (`WorldView.predictPath`).
   - It looks as far ahead as `lookAhead` (1.5 s), plus its reaction time, plus the time its engine needs to stop it from the speed it has.
   - Danger is a body the path runs into, a wall or the field's edge closer than `margin` (55 e) beyond its radius, a ship it touches, and a ship it will hit within `dodgeTime`.
   - Each danger pushes it away: from a body, from the edge toward the middle, from a wall along the wall's outward normal where the path comes near it. It thrusts along the sum.
2. **Avoid shots.**
   - Only when its shield is below `dodgeBelow` (half) of a full one; above that it lets the shield take the shot and keeps fighting.
   - It dodges the shot of another team that will come within reach soonest within `dodgeTime`, across the shot's line, never toward a wall or the edge.
   - Without this condition two bots dodged each other's fire for minutes: 7 % of shots hit and matches did not end.
3. **Refuel or repair.**
   - Below `refuelBelow` (a quarter) of its tank, or `repairBelow` (40 %) of its hull, it goes to the nearest pad of its team that gives what it lacks.
   - It flies round a wall in the way, sinks onto the pad upright, coasts the last bit with the engine off so that it lands, and sits there until it has `serviceUntil` (95 %).
   - A trip that has not ended on the pad after `serviceGiveUp` (25 s) is given up, and it tries no more in that life. Under the pushing shields of Bastionerna a bot otherwise burned its whole tank trying.
   - `WorldView.pads()` gives the level's pads, as `gates()` gives a race's gates.
4. **Task or attack.**
   - In a duel there is no task, so the bot attacks the nearest ship of another team.
   - It closes in until it is within `closeIn` of its firing range.
   - It goes round a wall that hides the target, as the simple bot did.
   - A landed target it attacks from above: it climbs to `standoff` (300 e) over it, against the pull there, and lets its nose come down. Shots from the side fall short.
   - Tasks come with the editor's behaviours (FX_R12.07) and the missions (W7).
5. **Patrol.** With no one to fight:
   - near a body that pulls harder than `orbitPull`, it holds an orbit round it at the height it found itself, in the sense it was already going;
   - elsewhere it hovers where it was, making up for gravity (FX_R12.03).

**Firing.**
- Whatever it does, it fires when its nose lies within `aimed` of its aim at the target, the target is in its firing range, and no wall is in the way.
- It never fires at a ship that is protected after coming back: the protection is checked every step (FX_R12.10).

### The three levels (FX_R12.04)

| | Easy | Medium | Hard |
|---|---|---|---|
| Reaction time: how often it thinks again; between times it keeps to its plan | 0.30 s | 0.15 s | 0.05 s |
| Aim error: the most its aim is off, drawn anew each time it thinks | 0.045 rad | 0.025 rad | 0 |
| Eagerness: the share of the firing range (1 000 e) it fires within, and of the approach speed (250 e/s) it closes in at | 0.5 | 0.75 | 1 |
| Aim and gravity | straight: leaves gravity out | local: the pull where the target and the shot's midpoint are, as if constant | path: follows the shot's and the target's predicted paths |

- **Today's bot is not kept as the middle level.** The W3 bot thought every 0.05 s, had no aim error, fired out to 1 000 e, and allowed for gravity against a landed target. That is the hard level's reaction, aim and reach without its path aim. Calling it medium would have made "hard" superhuman.
- **The easy level was first slower and less exact** (0.35 s, 0.06 rad). That easy bot could not finish a ship sitting landed in Gruvan or on Månringen's planet in four minutes, and ran out of fuel trying. At 0.30 s and 0.045 rad it can.

### The bots' data file

- **`data/bots.json`, format `BotsDef` version 1:** the values every bot flies by (`behaviour`) and the levels (`levels`, easiest first).
- **Read strictly,** as the other data files are: an unknown or missing field, a value of the wrong kind or out of its range, fewer than three levels, an id given twice, or an aim other than `straight`, `local` or `path` is refused, naming the file and the field.
- **The game checks at start** that the file has the three levels the setup offers.
- **The file is not among a recording's checksums.** A bot's controls are recorded as a person's are, so a recording plays back without the bots. A change to the bots must not make old recordings unplayable.

### The setup menu

- **A bot's seat cycles easy, medium and hard,** as a person's seat cycles through the profiles (`docs/adr/0061`): a guest, each free profile, `bot, lätt`, `bot, medel`, `bot, svår`, no one, and round. No row is added.
- **In a race** a bot's seat is the one racing bot and reads `bot`. Back in the duel the seat has its level again.
- **The texts** are in `assets/text/sv.json` and `en.json` (`setup.botEasy`, `setup.botMedium`, `setup.botHard`).
- **The bot's seed is its slot.**

### The recording

Each slot in a recording's setup line gets a fourth field: who flew it, `person`, the bot's level, or `racer`. For example: `duel levels/tvillingarna.json data/rules/modern.json 3:AFTERBURNER:0,4:easy 3:AFTERBURNER:0,4:hard`. A recording from before W6, without the field, still plays.

### Telemetry B1

- **Two bots that touch pull apart:** a ship within `contactGap` (8 e) of another pushes the bot away, as part of avoiding a crash.
- **Firing is no longer tied to attacking:** a bot that escapes the floor still fires when its nose comes round onto the other ship.
- **Shown by** `BotFlightTest.twoBotsTouchingAboveTheCaveFloorPullApartAndFightOn`. Bots of every level start touching at three places above Grottan's floor, under Klassisk; they must touch for less than a second and one must shoot the other down within a minute.

### The long measurement

- **A new test tag, `slow`,** has its own task, `slowTest`, in `build-logic/` (`docs/adr/0008`). It runs in `check`, not in `quick`.
- **`BotLadderTest`** plays 40 duels for each pair of levels: five duel levels, two rule sets, both start places, two seeds, a first second of seeded random controls as in the soak, at most 180 s. That makes 240 matches in about 75 s, reported in `ai/build/bots/stege.md`.
  - **A harder bot must win more than half** of its 40 matches against the next easier one.
  - **Planets and walls:** for each level, ships of that level may die of a planet or a wall, whoever pushed them, in at most 7.5 % of its matches. The W3 bot came to about one match in thirteen: 77 such deaths in the thousand soak matches at the W4 gate (`docs/waves/W4/telemetri.md`). The W6 bots should do better at every level.
- **The soak** flies bots of all three levels, a slot's level taken in turn from the match number.

## Consequences

- **The reference state** after a minute of a bot duel (`MatchDeterminismTest`) is recorded again: the simulation is the same, the bot is not.
- **The first measurement, 2026-12-02:**
  - medium beat easy 38 of 40, with 1 lost and 1 drawn;
  - hard beat medium 36 of 40, with 1 lost and 3 drawn;
  - hard beat easy 40 of 40;
  - matches with a death by planet or wall: easy 6 of 120 (5.0 %), medium 3 (2.5 %), hard 2 (1.7 %).
- **Matches between bots of the same level are long.** Two easy bots reach the 180 s limit in about half their matches, two medium in about 40 %. The shipped rules have no time limit.
- **No reference image changes.** The setup's image shows no bot seat.
- **Only a person can judge** whether the bots are fair, and whether one can win against the easy one and lose against the hard one. That is the wave's human check.
