# W5: review of the shipped levels, second round

**Reviewer:** level and mission critic (`banor`). **Date:** 2026-12-02. **Reviewed:** commit `e854ee2` (`main`), in a clone of my own. **Platform:** macOS 26.2, arm64, OpenJDK 24.0.1. **First round:** `docs/waves/W5/banor.md` (at `e393311`).

Severity: **Obstacle** (Hinder: the gate must not be passed), **Defect** (Brist: to be fixed in the wave), **Note** (Notering).

## Verdict

**1 Obstacle, 2 Defects, 9 Notes.**

All of the first round's fixes hold, and none of them breaks its level. The racing bot finishes all five races under both rule sets, alone and four at a time, without being destroyed once. The editor's check passes all eleven level files. A dry racer is now always brought back.

There is one **Obstacle**. **A race on Solvinden can still lock up (H3).** A racer that passes beside gate 5, or reaches the end of the wind with a gate still to take, is never brought back:

- the fuel is unlimited, so H2's rule for a dry tank never applies;
- the edge is soft, so nothing destroys the racer;
- neither rule set has a time limit.

The racing bot then waits at the wind's end for ever. In a race on time with a bot in it, the match never ends, and the human's best time is never kept. The B5 fix opened the gap the bot slipped through. A human can get back, but only by a detour of 75–90 s that nothing in the game points to.

The two **Defects**:

- **B7 (what is left of H1). Kanalen's gate 7 is a trap.** A racer who keeps to the inside of the west bend never crosses it, and is carried into the rapids. The race now always ends, but only after a crash, or after the player has burnt the tank against the current. That costs 34–79 s. A ship pinned at the end that stops pressing stays there for ever.
- **B1 (open). The camp on Bastionerna.** Leaving it to the playtest is right, but only on the conditions given under B1.

## How I checked

**Checked** (run, read or looked at by me):

- **Reading.**
  - The diffs of the five level files changed since `e393311`. Only `kanalen.json`, `runt-planeten.json`, `solvinden.json` and `flyglabb.json` changed, plus the new `data/editor/defaults.json`.
  - The fix commits `a8f6702`, `1693bd3`, `059eec4` and `e23f9f5`, and the addenda to ADR 0054 and 0056.
  - The code: `Race`, `World.step` and `servePads`, `Abilities.dry`, `Respawns.comeBack`, `SlingPassages`, `RacingBot`, `Radar.nearest`, `GameMatch` (which bot a race gets) and `GameFlow` (when a best time is kept).
  - The new tests in `ShippedLevelsTest`, `GravityRolesTest`, `RaceTest` and `LevelWorldTest`.
- **Code since the first round.** `git diff e393311 e854ee2` shows that the simulation changed only in `Race`, `Respawns`, `Ships` and `World` (the dry return, the pad's fill and the end of a race). No duel level changed. So I did not run the first round's duel measurements again; the inputs they depend on are unchanged.
- **The builder's tests.** In my clone, with `--rerun --no-build-cache`, every one passes:
  - `RaceBotTest`, `GravityRolesTest` (7), `DuelLevelsTest` and `WideLevelTest`;
  - `ShippedLevelsTest` (3), `GameSessionTest` (42) and `GameViewTest` (49);
  - `CheckTest` (13), `RaceTest` (8) and `LevelWorldTest` (15).
- **The editor's check.** `LevelCheck.check` gives 0 problems for each of the eleven files under `assets/levels`, each opened with `LevelDocument.open`. That includes the flight lab's own level. I did not open the editor's window.
- **The game's start check.** `Simulations.check` gives "no problems" for all 70 combinations: every level, both rule sets, its mode, and 2–4 duellists or 1–4 racers.
- **Probes.** I wrote probe tests in the clone. They are not in the repository. They lie in the session scratchpad, under `banor-r2/repo/ai/src/test/java/net/force2dev/fysix2/ai/ZzR2*.java` and `banor-r2/repo/editor-core/src/test/.../ZzR2Check.java`, and their output is in `banor-r2/out/`. They cover:
  - the racing bot on every race, both rule sets, with 1 and 4 racers (`races.txt`);
  - 30 runs per race and rule set of random input for 1–25 s, then the bot, with a 600 s limit (`flail.txt`);
  - 40 runs per race and rule set of the bot knocked off its line once, by 0.5–4 s of full thrust in a random direction at a random time (`disturbed.txt`);
  - 20 runs per fuelled race and rule set of a tank run dry at low speed somewhere on the course (`dry-slow.txt`);
  - Kanalen's gate 7 cut on the inside and then flown four ways, and the same ship pinned and then let go (`canal7.txt`, `canal-pinned.txt`);
  - Solvinden passed beside gates 2, 3 and 5, then either the bot or a scripted way back (`wind.txt`, `wind-east2.txt`), and the disturbed run that stuck, traced (`trace10.txt`);
  - Runt planeten with the shipped planet, with its bonus off, and with no pull (`sling.txt`);
  - Snålskjutsen's pad, after 6 units had been burnt (`pad.txt`).
- **Pictures.** I looked at the reference images `game-setup.png` (the description under the menu) and `game-marks.png` (the wall materials).

**Inferred, not run:**

- Passing beside Solvinden's gate 4 in the 100 e gap next to `ringen`, or beside the finish, ends in the same lock as gate 5. My one scripted try at the finish did not get the ship outside the gate.
- That a newcomer would cut Kanalen's corner, or miss a Solvinden gate, is an assumption. No person flew any level.

## The first round's findings, one by one

| Finding | Fix | Holds? | Evidence |
|---|---|---|---|
| H1 Kanalen | The start gate and gates 2, 8 and 9 are now 1,600 e wide | **Yes, for those four.** Each spans its channel from bank to bank. **Gate 7 was not changed and is still a trap (B7).** | `kanalen.json` lines 338–408. The bot's race is 105.5 s, as before. |
| H2 dry racer | A racer whose tank has been empty for `respawn.delay` (2 s) comes back at its last gate with the 5 s penalty and the tank it started with | **Yes.** It covers every dry case I made. It does not cover a racer that is stuck with fuel in the tank (H3, B7). | In `dry-slow.txt`, every dry ship came back 1.99 s after its tank emptied (8–20 per level and rule set), and all 160 runs finished afterwards. In `flail.txt` there were 186 dry returns, and every run on the four fuelled levels finished. |
| B2 Brunnen | The arrow points the short way across a wrapping edge | **Yes.** From gate 4 (y = 3,500), gate 5 lies 7,500 e up or 4,500 e down, so the arrow points down. | `Radar.nearest`; `GameViewTest.whereTheEdgeWrapsTheArrowPointsTheShortWayAcrossIt` passes. The camera's jump remains (N12). |
| B3 Runt planeten | Gates 2–4 moved to 800 e from the planet's centre, inside its near zone (900 e) | **Yes, as asked.** The bot earns the sling bonus. The bonus is small in effect (N11). | `sling.txt`: one bonus of 37.9 e/s, 180° swept, at 27.0 s. |
| B4 Snålskjutsen | A pad fills a scarce tank to its share | **Yes.** On the real pad, 24.00 → 30.00 within 1 s, and it stays at 30.00, under both rule sets. Whether 30 is scarce enough is the customer's question. | `pad.txt`. The bot ends with 16.3 (Modern) or 17.0 (Klassisk) of 30, without landing. |
| B5 Solvinden | Gate 5 moved up 200 e, so it ends 100 e clear of `jätten` | **Yes, as asked, but it opened a 100 e gap under the gate.** A bot slipped through it and was locked (H3). | `solvinden.json` lines 162–166. `ShippedLevelsTest.noGateOfARaceLevelReachesIntoABody` passes. |
| B6 description | The setup shows the chosen level's description | **Yes.** It is shown under the menu, wrapped at 80 characters. It is in Swedish whatever the interface language (N13). | `GameFlow.setupLines()`; `GameSessionTest.theSetupShowsTheChosenLevelsDescription…` passes; I looked at `game-setup.png`. |
| N6 wall materials | Sharp walls (damage > 1) are red, springy walls (bounce > 1) dotted | **Yes**, on all three levels that have them: Gruvan's spikes and rubber, Kanalen's bends, and Brunnen's islands. | `SceneBuilder`; `GameViewTest.aSharpWallIsRed…` passes. In `game-marks.png` the dots are faint, and the red wall is close in colour to a shield's red core. |
| B1 Bastionerna | Left to the playtest | **Open.** See B1. | — |

## Each level

**Tvillingarna** (duel, sling). *Notes only, carried over.* The file and the duel code have not changed since the first round. Its role is still only implied by the description (N8).

**Grottan** (duel, cave, obstacle). *Notes only, carried over.* Unchanged.

**Månringen** (duel, sling). *Notes only, carried over.* Unchanged.

**Gruvan** (duel, cave, obstacle). *Notes N1 and N2, carried over.* Unchanged. The spikes are now drawn red and the rubber dotted, which closes the first round's N6 for this level.

**Bastionerna** (duel, shelter). *Defect B1 (open); Notes N4 and N9, carried over.* Unchanged. See B1.

**Runt planeten** (race, sling). *Note N11.*
- The bot finishes in 35.9 s (Modern) or 36.1 s (Klassisk), on 7 of 100 units, in 1 and 4 racers, with no deaths.
- It comes within 645 e of the centre (345 e above the surface). The strongest pull it feels is 17.3 e/s², about 11 % of its 163 e/s².
- Disturbed or flailing, all 140 runs finished.

**Snålskjutsen** (race, scarce fuel, sling). *Note N10.*
- The bot finishes in 81.6 s (Modern) or 82.2 s (Klassisk), with no landing and no dry return. Under Modern it earns 4 sling bonuses (225 e/s).
- Every disturbed and flailing run finished. The slowest took 129 s, with dry returns along the way.
- The pad fills to 30.

**Kanalen** (race, no gravity). *Defect B7.*
- The bot finishes in 105.5 s on 49 of 100 units, unchanged.
- Every run finished, with 42 dry returns in the flailing runs: 30/30 flailing and 40/40 disturbed, under each rule set.
- Gates 1, 2, 8 and 9 hold. Gate 7 does not.

**Brunnen** (race, resource, wrapping edge). *Note N12.*
- The bot finishes in 131.5 s, unchanged.
- Every disturbed and flailing run finished.
- The arrow now points down the fall.

**Solvinden** (race, 100,000 e, obstacle). *Obstacle H3; Note N3, carried over.*
- The undisturbed bot finishes in 111.3 s (Modern) or 109.7 s (Klassisk), alone and four at a time.
- Knocked off its line, it was locked in 1 of 40 runs under each rule set. After random input, it was locked in 3 of 60 runs.

**Missions.** None ship before W7. The race gates still run 1…n without gaps on all five race levels. FX_R07.13 still does not apply, since no level has a loose object.

## Findings

### H3 — Obstacle. Solvinden: a racer past the last planet with a gate still to take is never brought back, so a race with a bot in it can stay unfinished for ever

- **What.**
  - The wind (zone `solvinden`, `solvinden.json` line 96) blows at 1,200 e/s. Its band runs y 8,000–12,000 and x 2,000–97,000.
  - Gates 2–5 are 1,600 e wide in that 4,000 e band, so each leaves open water beside it. Gate 5 (`förbi-jätten`, line 162) spans y 9,400–11,000, which leaves 1,000 e above it and, since the B5 fix, 100 e between its lower end and the surface of `jätten` (y 9,300).
  - A racer that passes beside gate 5, or beside gate 4 in the 100 e gap next to `ringen` (inferred), meets no planet downstream to be destroyed on. It is carried to the wind's end at x = 97,000.
  - Nothing then brings it back. The fuel is unlimited (line 85), so the dry rule never fires (`Abilities.dry` is false when the level's fuel is unlimited). The edge is `soft` (line 83). Neither rule set has a time limit.
- **Measured, Modern and Klassisk alike.**
  - **Scripted past gate 5 on its north side** (x = 80,300, y = 11,368), then given to the bot. The bot stayed at (97,000, 10,200), next gate 5, from 194 s to the 900 s limit. It flies straight at the gate, into the wind, and is blown back.
  - **Knocked off its line once.** In seed 10 of `disturbed.txt`, 3.7 s of thrust toward 306° at 66.7 s left the bot low. It took gate 4, then crossed x = 80,000 at about y = 9,340: below the gate's end (9,400) and above the planet (9,300), interpolated between samples at 92 s and 94 s. It ended at (97,000, 10,197) and was still there at 600 s. That was 1 of 40 disturbed runs per rule set.
  - **After random input in the first 1–25 s.** 1 of 30 runs under Modern and 2 of 30 under Klassisk ended at x ≈ 97,000, with next gate 1 or 2.
  - **A way back exists.** I scripted it: out of the wind past its east end, west at y ≈ 17,000 above the planets, and back into the wind at x ≈ 74,000. Then the bot took gate 5 and the finish. The race took 201.8 s (Modern) or 184.7 s (Klassisk), against 110.3 s and 108.7 s without the miss. The bot never does this.
  - Missing gates 2 or 3 was recovered every time I tried, but by accident. The ship was blown into the next planet, destroyed, and brought back at its last gate (`wind.txt`).
- **Why it matters.**
  - The menu gives a race's bot seats the racing bot (`GameMatch.java` lines 86–90). A race on time ends only when every racer has finished (`Race.check`). The best time is kept only when the match ends (`GameFlow.java` line 311).
  - So a bot that passes beside gate 5 stops the race for good. The human can only use "Avbryt matchen", and loses the time.
  - A human alone can get back, but nothing shows the way. A newcomer who does not find it is stuck until they abort.
  - By this agent's rule, a race that can lock up is an Obstacle. The trigger is a disturbance, such as a ram, a collision between bots, or a racer pulled under gate 5 by the planet, which is the level's stated role.
- **Possible fixes** (any one ends the lock; the first covers every level):
  - Widen H2's rule. Bring back a racer that has passed no gate for some time, or that is outside the course, not only one whose tank is dry. Then the bot and the human are both covered on every level, Kanalen included (B7).
  - Make Solvinden's gates span the wind band from the planet's surface to the band's far edge. For gate 5 that is y 9,300 + ε to 12,000. Then no racer can pass a gate inside the wind, which is the principle H1 applied to Kanalen.
  - A time limit for races, or a key to go back to the last gate, together with a bot that goes back by itself when it makes no progress.

### B7 — Defect. Kanalen: the inside line of the west bend never crosses gate 7 and leads into the rapids (what is left of H1)

- **What.**
  - Gate 7 (`västra-utfarten`, `kanalen.json` lines 386–391) is a line at x = 1,100, y 700–2,100, to be crossed eastward. The west bend is 1,200 e wide (x 400–1,600), and gate 6 spans x 450–1,550.
  - A racer who takes gate 6 east of x = 1,100 and keeps to the inside of the turn, toward the corner at (1,600, 2,200), never crosses gate 7's line.
  - That racer enters the rapids (`forsen`, 450 e/s, drag 1.0), which the engine cannot beat.
  - The first round named gate 7 in H1. The fix widened gates 1, 2, 8 and 9 only.
  - The new test `inTheCanalEveryGateInACurrentSpansItFromBankToBank` checks only gates inside a current's box. Gate 7 lies 500 e before the rapids' box, so the test passes.
- **Measured.** The bot took gate 6 at x = 1,357, then I steered it down at x ≈ 1,350 and east into the rapids at (1,901, 2,144). It never crossed x = 1,100 eastward. After that:

  | Then | Modern | Klassisk |
  |---|---|---|
  | idle | carried to the east end at full current speed, destroyed by the wall 17.5 s later, back at gate 6; race 139.9 s | the same; 139.9 s |
  | the bot, or full thrust west | pinned at (8,994, …) burning fuel; tank empty 61.6 s later, back 1.99 s after that; race 184.0 s | destroyed at the deadly end wall after 27.6 s; race 150.0 s |
  | thrust west until pinned, then let go | **still pinned at (8,994, 2,144) with 33.6 units after 300 s idle** | destroyed at the wall |

  The bot's normal race is 105.5 s, so the trap costs 34–79 s.
- **Why it matters.**
  - H2's rule means the race always *can* end now. But under Modern a player who fights the current loses over a minute.
  - A player who gives up pressing while pinned stays there until they press again. That is the "stuck with fuel" case H2's rule does not reach.
  - The inside of a bend is where a racer naturally flies. The bot avoids the trap only because it always aims at a point west of the gate.
- **Fix.** Move gate 7 to the mouth of the rapids, spanning it from bank to bank (x ≈ 1,650, y 600–2,200), like gates 8 and 9. Or make it span the bend across its width, as a line every route from gate 6 to the rapids must cross. Widening H2's rule (H3) would also limit the cost. The test should then take gate 7 in, for example by asking that every route between two gates crosses the gate.

### B1 — Defect, open. Bastionerna: the camp under a shield (left to the playtest)

- **Status.** The level and the duel code are unchanged since the first round, so its measurement stands. I did not run it again. A ship on a pad under a shield took 0–3 hits in 300 s of a simple bot's hunting and was never destroyed. The same ship in the open was destroyed within 23–38 s.
- **Is leaving it to the playtest right?** **Yes**, because only people can find out whether ramming or bombs thrown from outside the no-fire zone break a camp. The bot's side is already settled: it cannot. The playtest draft in the working tree (`docs/waves/W5/spelprov.md`, uncommitted when I read it, part 5) has exactly this test: two people, three minutes, by fire, bombs or ramming. Three conditions:
  1. **It needs two people.** The draft says "Alone, skip the camp". If it is skipped, B1 stays open; it is not closed by silence.
  2. **Agree in advance what a failure means.** I suggest: if neither of two tries destroys the camper within three minutes, B1 becomes an Obstacle. Then a remedy is needed before the gate: pads that refuel but do not repair, a smaller no-fire zone, or a time-limit row in the setup.
  3. **Against the bot it cannot stall a match on its own.** The bot never camps. Only a human who leads can sit on a pad, and that is their own choice. So the risk is between two people, which is what the playtest tests.

### N10 — Note. The dry rule also takes back a racer that is still gliding

`Race.stillDry` looks only at the tank. Two seconds after the tank empties, the racer is moved back to its last gate, at rest, with 5 s added, even while it is coasting toward the next gate. At the bot's 260 e/s that is 520 e of glide. On Snålskjutsen, where there is no drag and the description promises "fart gratis", coasting on an empty tank on slings is therefore impossible beyond 2 s. That makes scarce fuel stricter, not looser. It is a choice for the customer, with decision F (FX_R03.09). A rule that fires on "no progress" rather than "dry" (H3) would leave a glider alone.

### N11 — Note. Runt planeten: the sling bonus is earned, but gravity barely changes the race

- **The race times** (the bot caps its speed at 260 e/s):

  | Planet | Race time |
  |---|---|
  | Shipped (Modern) | 35.93 s |
  | Bonus off | 36.07 s |
  | No pull and no bonus | 35.73 s |

  So the bonus is worth 0.14 s, and the planet otherwise costs the bot 0.2–0.3 s.
- **The numbers behind them.**
  - The pull at the gate centres is 11.2 e/s², and 28.8 e/s² at their inner ends.
  - The escape speed at the near zone's edge is 73 e/s.
  - The single bonus of 37.9 e/s is worth about 0.23 s of the engine, on a level with plenty of fuel.
  - The gates' outer 200 e (900–1,100 e from the centre) lie outside the near zone, so a racer can still take every gate without a bonus.
- **Judgement.** B3 is fixed as the first round asked, so I close it. Whether the planet should be stronger, for the role to be felt, is for the playtest (part 4 of the draft) and the customer.
- **The text.** The description's "tar med sig dess fart" is still wrong for a planet that stands still (first round, N8).

### N12 — Note. Brunnen: the arrow is right; the camera and the bot are as before

The arrow now shows the fall. The camera still stops at the edge and jumps 12,000 e on a wrap, with no seam drawn. The bot still climbs: 131.5 s, against 106–111 s by the fall in the first round. A human who falls beats it, and that is fine for a bot that is a proof of finishing. Whether a player can follow their ship across the wrap is for the playtest.

### N13 — Note. The description is shown in Swedish whatever the interface language

`GameFlow.setupLines()` shows `LevelDef.description()`, and a level has one description. `assets/text/en.json` exists, so a player with the English interface reads the role in Swedish. This is acceptable if Swedish level texts are the agreed state, but it should be decided rather than found.

### N14 — Note. The new tests guard the letter of the fixes, not the traps behind them

- `inTheCanalEveryGateInACurrentSpansItFromBankToBank` is limited to Kanalen, and to gates inside a current's bounding box at 0° or 180°. It does not see gate 7 (B7).
- `noGateOfARaceLevelReachesIntoABody` rewards a gap between a gate and a body. On Solvinden that gap is exactly what let the bot pass gate 5 by (H3).
- `roundThePlanetTheRacingBotGetsTheSlingBonusOnTheCourse` shows that the bonus is given, not that it pays (N11).

A test that the racing bot finishes after being knocked off its line, like my `disturbed` probe, would have caught H3.

### Carried over from the first round, unchanged and not run again

- **N1, N2 (Gruvan), N4, N9 (Bastionerna), N5 (Kanalen's currents look alike), N7 (no pads on the W3 duel levels).** Their files and code are unchanged.
- **N3 (Solvinden: nobody can fly upwind; the wind's arrow is drawn once; the radar is coarse).** Upwind is now part of H3.
- **N8 (texts).** Unchanged, apart from what N11 and N13 add.

## Requirements touched

| Krav | Verdict |
|---|---|
| FX_R01.08 | **`pågår` is right.** The role is now shown before play (B6 fixed). It is real on nine levels and small on Runt planeten (N11). Whether players feel it is for the playtest. |
| FX_R03.09 | **`pågår` is right.** The pad now keeps the tank scarce. Whether 30 units are scarce enough, and how N10 fits, is the customer's. |
| FX_R09.05 | **`klar` holds** for what it says. The dry return is an addition, and it works (H2). |
| FX_R09.11 | **The counts and the check are met.** All ten levels open as `LevelDocument`s and pass `LevelCheck`. I did not open them in the editor's window. |
| FX_R09.01.02 | **`klar` holds** for the mode. The bot finishes every race when left alone. H3 is a fault of one level and of the rescue rule, not of the mode. |

## What only a playtest can decide

- Whether two people can break a camp on a Bastionerna pad (B1, part 5 of the draft). Skipped is not passed.
- On Kanalen, whether a player cuts the inside of the west bend and misses gate 7, and how it feels to be pinned in the rapids (B7). I suggest adding it to part 4.
- On Solvinden, whether a player who misses a gate finds the way back, and how long it takes (H3). The draft asks "what a missed gate cost". It should warn that a missed gate 5 has no automatic way back, and that a bot in a race on time can lock the race.
- Whether scarce fuel feels scarce, and whether being taken back 2 s after the tank empties is fair (N10).
- Whether Runt planeten's planet feels like a sling (N11).
- Whether sharp and springy walls can be told apart from a shield's red core and a current's outline (N6 closed; legibility open).
- What cannot be measured at all: whether anything is fun, readable or fair to a human. I cannot judge that.
