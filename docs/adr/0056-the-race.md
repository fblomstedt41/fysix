# 0056 The race

**Status:** in force. 2026-12-01. Wave W5. Changes `sim.api`: `MatchSetup` gets a mode, `WorldView` a race status (`RaceStatus`), `SimEvent` a `GatePassed`. Allows gates in level format 5 (`0054`). Written in English at the customer's request.

## Context

FX_R09.01.02 asks for the race (1–4 players): through numbered gates on time, or first to the finish. FX_R09.05 asks that the gates are taken in order, that a destroyed ship comes back at its last gate with a time penalty, and that the best time per level is saved. FX_R07.03.10 describes the gate: a number, a direction and a width. FX_R09.02 asks that a level names the modes it supports and that the game offers only those.

## Decisions

- **`MatchSetup` has a mode:** `duel` or `race`. The old constructor makes a duel. A match is refused on a level that does not name its mode, and a race on a level without gates.
- **A gate** is a line of its width across its direction, centred on its place. A ship passes it when the ship's path in a step crosses the line moving the way the gate points. Only the next gate by number counts; a gate crossed out of turn or the wrong way does not.
- **Passing a gate** gives a `GatePassed` event with the gate's number, whether it was the last, and the ship's race time. Passing the last finishes the ship.
- **The race time** is the time since the start plus `race.respawnPenalty` (5 s) for each time the ship was destroyed. A finished ship's time stands.
- **A racer always comes back,** at the last gate it passed, pointing the gate's way; before the first gate, at its start point. Pads with a checkpoint and gates both set this place, so `Ships` keeps one place to come back at, which replaces the pad index of `0054`.
- **The race is over** when every ship has finished, or when the rule set's time runs out (FX_R09.03). The fastest finisher's team wins; with no finisher, nobody wins.
- **`WorldView.race(slot)`** gives the next gate's number, the number of gates, whether the ship has finished, and its time.
- **Tuning format 5** adds `race.respawnPenalty`. Both reference sums and the flight lab's version 1 sample change for the new value.

## Consequences

- **Not yet in the client:** the menu's choice of the race, gates drawn, the next gate on the display and an arrow toward it, the results with times, and saved best times (FX_R09.05, FX_R13.04). Until then FX_R09.01.02 and FX_R09.05 are in progress.
- **"First to the finish"** as its own way to end a race is not built: a race ends when all have finished. Whether that is enough is a question for the customer.

## Addendum, 2026-12-01: the race in the game

- **The setup menu's "Läge" row** switches between the duel and the race when a shipped level is made for races; the "Bana" row then offers only the levels of that mode (FX_R09.02). A race takes one player or more, a duel two.
- **A recording's setup line** begins with the mode, and a race plays back as a race.
- **On the screen:** the gates are drawn as lines across their direction with a chevron the way they point, the next gate of the pane's players brighter. The display shows "Port n av m   Tid t s", and at the finish "I mål på t s". The radar marks every gate and the next one larger, and an arrow at the edge points toward the next gate in white, besides the arrow toward the nearest rival (FX_R08.14: the goal is the next gate). The results say who won the race and in what time.
- **The first race level** is `levels/runt-planeten.json`, five gates round a planet with a sling bonus.
- **Not yet:** saving the best time per level (FX_R09.05, FX_R13.04), a bot that races, and four more race levels (FX_R09.11).

## Addendum, 2026-12-01: the racing bot

- **`WorldView.gates()`** (`sim.api`) gives the race's gates as the level has them, so that a bot, which sees the world only through the view, knows where the next gate is.
- **`Bots.racer()`** (`ai.api`) is a bot that races. It aims for a point before the next gate when it is on the wrong side or far off to the side, and through the gate when it is behind it and in its funnel. It keeps up to 260 e/s toward its target, makes up for gravity, and gives gas only when turned within half a radian of where it wants to push. It does not fire.
- **W5's proof that every race level can be finished:** `RaceBotTest` lets the racing bot fly every shipped level made for races, and it must finish within three minutes.
- The game's menu still seats the simple duel bot; a bot seat in a race comes with the bots of W6.

## Addendum, 2026-12-01: first to the finish

- **`MatchSetup.RACE_FIRST`** (`race-first`) is the race that ends when the first ship has passed the last gate, in that step; that ship's team wins. The race of `RACE` still ends when every ship has finished or the time is up. Both end when the rule set's time runs out.
- **Both are played on the levels made for races:** a level names only `race`, and `MatchSetup.levelMode` gives the mode a level must name for a match. `MatchSetup.race()` tells whether a match is a race of either kind.
- **The setup menu's choice between the two** comes with the client's next changes. Until then FX_R09.01.02 is in progress.

## Addendum, 2026-12-01: the menu's three modes, and a race that stops at its end

- **The setup menu's "Läge" row** offers the duel, the race on time and the race first to the finish. Both kinds of race keep one best time per level, under the mode `race`: the gates are the same.
- **Once a race is over, nothing more counts.** No gate is passed and no penalty added, and a racer still out keeps the time it had at the end. Before, the steps the game shows after the end could let a second racer finish a race first to the finish.

## Addendum, 2026-12-01: a dry racer is not left stuck

- **A racer whose tank has been empty** for as long as a destroyed ship waits to come back (`respawn.delay`) is brought back at its last gate, or at its start, with the race's penalty and the tank it started with. It is not destroyed. Before, a racer that ran dry where it could not glide on could never finish, and no rule set has a time limit (`docs/waves/W5/banor.md`, H2).
- This happens only where fuel is burnt: the rule set uses fuel and the level's fuel is not unlimited.

## Addendum, 2026-12-02: a lost racer comes back

- **A racer that has come no nearer its next gate for `race.lostTime` (12 s)** is brought back at its last gate, or its start, with the race's penalty, as a dry racer is. A racer swept past a gate by a wind or a current would otherwise never finish: on Solvinden the wind carries it to the field's far end, with unlimited fuel and a soft edge (`docs/waves/W5/banor-runda-2.md`, H3, and B7 in Kanalen).
- **"Nearer" counts both ways:** straight, and, where the edge wraps, across it. So both the long climb and the short fall through Brunnen's edge are progress. Passing a gate, being destroyed and being brought back each start the measure afresh. A racer may be as slow as it likes, as long as it comes nearer.
- **Tuning format 5 gains `race.lostTime`.** Both reference sums and the flight lab's version-1 sample are recorded again.
- **Kanalen's gate 7** moved into the mouth of the rapids and spans them bank to bank, like gates 8 and 9.

## Addendum, 2026-12-02: a gate's centre must have room for a racer (W5 gate, flight lab H1)

A racer that is destroyed, runs dry or is lost comes back at its last gate's centre. If that centre lies in a wall, the racer is put inside the wall every time, and the race never ends. The simulation's check now treats each gate of a level for races like a start point: its centre must lie inside the field, away from walls and bodies, with room for the largest ship ("gates[g1] (where a racer comes back): inside or touching a wall"). No shipped gate is refused.

## Addendum, 2026-12-02: a dry racer that glides flies on (W5 gate, flight lab B3)

The dry rule took a racer back 2 s after its tank ran dry, even while it was still gliding. In one case the racer was moving at 450 e/s, 691 e from the finish, and was sent 13,409 e back with 5 s added. A racer that ran dry above a fuel pad was taken back before it could fall onto the pad.

**A dry racer now counts as stuck only while it is landed.** One that glides or falls on an empty tank flies on, to its gate or to a pad. If it comes no nearer its next gate for `race.lostTime` (12 s), the lost-racer rule takes it back as before. So no racer can be stuck for good: one that sits landed and dry comes back after `respawn.delay`, and one that drifts comes back after `race.lostTime`. This also answers the level critic's question N10 (`banor-runda-2.md`), which had been left to the customer, in the builder's way. The customer may want it otherwise.

## Addendum, 2026-12-02 (third): a gate a racer can come back to (W5 gate, flight lab round 2, D2 and D3)

- **Room for two.** A racer who comes back at a gate where another sits pushes it two radii aside. A wall 7–12 e from the gate's centre then took the pushed racer inside it. A gate's centre must now have three radii of room and one e more, 19 e for the Fighter, as against the six asked before. Every shipped gate has at least 400 e.
- **An engine that can leave.** A gate's centre gets the start points' test, that the weakest laden engine beats the pull there. A gate 60 e above a sling body passed before, and its racer was brought back sixteen times without ever finishing.
