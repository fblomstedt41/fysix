# W5: review of the shipped levels

**Reviewer:** level and mission critic (`banor`). **Date:** 2026-12-01. **Reviewed:** commit `e393311` (main when the review began). Since then main has moved on (`e23f9f5` draws sharp and springy walls, `fb11651` probe images, `d3db81d`, `cc95e8d`, `058ced9`, `4cc48b6`). I have not reviewed those commits. Where one may touch a finding, I say so.

Severity: **Obstacle** (Hinder: the gate must not be passed), **Defect** (Brist: to be fixed in the wave), **Note** (Notering).

## Summary

The game ships the ten levels FX_R09.11 asks for: five duel levels, two of them caves with uniform gravity (Grottan −40, Gruvan −50 e/s²), and five race levels. Every level is accepted by the game's start check under both rule sets, for every allowed number of players (2–4 in a duel, 1–4 in a race). The racing bot finishes all five races under both rule sets, alone and four at a time, without being destroyed once. Every description names a role, and on nine of the ten levels the role really shapes the flying.

There are two **Obstacles**. Both are races that can lock up: nothing ends them, and the only way out is "Avbryt matchen".

- **Kanalen:** a racer who passes beside gate 2, 7, 8 or 9 can never get back to it. The current is stronger than the engine from bank to bank. I measured it at gate 2 and in the rapids; gates 7–9 follow from the geometry.
- **Any race with fuel (most likely Snålskjutsen):** a ship that runs dry under Modern stays stuck in 75–96 % of the cases I tried (33–56 of 44–60 per level).

There are six **Defects**:

- Bastionerna lets a leader camp safely on a pad.
- Brunnen's route through the bottom is hidden by the arrow, the bot and the camera.
- Runt planeten's gates lie outside the planet's pull.
- Snålskjutsen's fuel is not scarce in practice, and its pads fill a scarce tank to 100.
- Solvinden's gate 5 cuts into a planet.
- The game never shows a level's description.

## How I checked

Kontrollerat, i.e. seen or run by me:

- **Reading.** I read all ten level files at `e393311`, ADRs 0052, 0053, 0054 and 0056, `GameData`, `RacingBot`, `LevelMarks`, `Radar`, `Camera`, `World.servePads`/`wrap`, `SlingPassages`, `SpeedLimits` and the builder's new tests.
- **Static numbers.** A script computes pulls, escape speeds and gate distances from the files, using the formulas in `Bodies`/`GravityPoints`. A second script checks the mirror symmetry of walls, bodies, pads, zones, gravity points and start points.
- **Start check.** There is no editor validator at `e393311` (no `editor-core` module). Instead I ran the game's own start check, `Simulations.check`, on every level × both rule sets × its mode × 1–4 fighters, with the client's default load (afterburner, four bombs). The result was "no problems" for all of them.
- **The builder's tests.** I ran them in a separate clone at `e393311`, and all pass: `RaceBotTest`, `GravityRolesTest`, `WideLevelTest` and `DuelLevelsTest`, plus `ShippedLevelsTest` and `GameSessionTest` (run with `--rerun --no-build-cache`).
- **Flight lab.** I ran `./gradlew labb` in the clone. "Banans värld" gives 200 e/s per fuel unit, 6,000 e/s for a scarce tank, and 66.17 e/s from a sling, worth 0.33 units.
- **Probes.** I wrote probe tests in the clone. They are not in the repository; they are under the session scratchpad, `banor-review/repo/ai/src/test/java/net/force2dev/fysix2/ai/ZzBanor*.java`, and their output is in `banor-review/out/`. They cover:
  - the racing bot on each race level under Modern and Klassisk, with one and four racers;
  - 300 simple-bot duels (5 levels × 2 rule sets × 2–4 players × 10 seeds, with a random first second as in `SoakTest` and a 180 s limit);
  - a ship sitting on a Bastionerna pad while a simple bot hunts it;
  - dry ships dropped at 60 random places on each fuelled race level;
  - Brunnen flown through the bottom;
  - full gas upstream in Kanalen and upwind in Solvinden;
  - a ship left idle at each cave start point;
  - coasting slings and a pad stop on Snålskjutsen;
  - a top-down map of each level, drawn from the file.

Not done: no person flew any level. I did not see the new levels drawn by the game, because the probe images of Bastionerna and Kanalen came after `e393311`. Whether anything is fun, readable or fair to a human is left for the playtest (see the end).

## The requirements asked about

| Krav | Verdict | Evidence |
|---|---|---|
| FX_R09.11 | **The counts are met.** Five duel levels (two caves with uniform gravity) and five race levels. "Openable in the editor" cannot be shown, because there is no editor at `e393311`. `pågår` is right. | `GameData.LEVELS`; `GameSessionTest.theGameOffersFiveDuelLevelsTwoOfThemCavesAndFiveRaceLevels` passes; I read the files. |
| FX_R01.08 | **Mostly met in the files, not yet for the player.** Every description names its role, and the roles are real except on Runt planeten (B3). The game never shows a description (B6). `pågår` is right. | `ShippedLevelsTest` passes; the per-level paragraphs below. |
| FX_R07.02 | **The simulation part is shown; the "plays the same" part is for the playtest.** A ship at x = 98,500 moves exactly as on a one-screen level. Ship coordinates up to 100,000 e reach the screen through doubles. The radar is 11× coarser and the wind's arrow is drawn once (N3). | `WideLevelTest` passes; `Starfield`/`CameraState` keep doubles until the final cast. |
| FX_R03.09 | **Not met in practice.** It should stay `pågår` until the customer decides (B4). | Probe numbers in B4. |

## Each level

**Tvillingarna** (duel, sling) — *Note.*

- Two planets 3,400 e apart, each with a reach of 2,600 e and a sling bonus of 0.1, and a small moon round the eastern one.
- The walls, the planets and the 2-player start points (0 ↔ 1) are point-mirrored. The moon breaks the symmetry; the W3 telemetry found no start-place skew (`docs/waves/W3/telemetri.md`), and I did not measure it again.
- The role is only implied ("den som slungar sig"), unlike the other nine, which say "Gravitationen är …".
- In my 60 bot duels, 6 ships died against the frame under Klassisk and none under Modern.

**Grottan** (duel, cave, obstacle) — *Note.*

- Exactly mirrored left–right, with uniform −40 e/s².
- Under Klassisk, a ship left idle at any start point falls and is destroyed at 3.12 s, 1.1 s after its respawn protection ends.
- 3 own-wall deaths in 60 bot duels.

**Månringen** (duel, sling) — *Note.*

- Two moons on one orbit (209 e/s, sling bonus 0.05) give a real assist, since the moons move. The description says so correctly.
- The level is point-mirrored, moons included, so the 2-player starts are equivalent.

**Gruvan** (duel, cave, obstacle) — *Note* (N1, N2, N6).

- Exactly mirrored left–right, starts 0 ↔ 1 and 2 ↔ 3.
- The uniform −50 e/s² is 31 % of the loaded fighter's 163 e/s², and keeping height costs fuel; `GravityRolesTest` shows it. The pads on the ledges refuel and repair.
- I found no place a ship cannot leave with its engine.
- The higher crash rate under Klassisk is explained in N1. It comes mostly from the bot, together with the ledge-to-floor drop.

**Bastionerna** (duel, shelter) — *Defect* (B1), *Note* (N4, N9).

- Mirrored left–right. The shelter is real: the push at the pad is 80 e/s², and in the core it is 300 e/s², more than the engine.
- A ship can always leave the pad sideways. Straight up it stalls 378 e below the shield's centre and falls back.
- The shelter is so good that a camper cannot be dislodged by the bot (B1).

**Runt planeten** (race, sling) — *Defect* (B3), and the dry-ship lock (H2) applies.

- The racing bot finishes in 49.9 s on 9 of 100 fuel, under both rule sets.
- Gravity hardly touches the route the gates lay out.

**Snålskjutsen** (race, scarce fuel, sling) — *Obstacle* (H2 is most likely here), *Defect* (B4).

- The bot finishes in 81.6 s (Modern) or 82.2 s (Klassisk), burning 13–14 of its 30 units, and never lands.
- Under Modern it earns 4 sling bonuses (225 e/s in all); under Klassisk it earns none.

**Kanalen** (race, no gravity) — *Obstacle* (H1), and H2 applies.

- There is no pull anywhere (`GravityRolesTest`). The bot finishes in 105.5 s on 49 of 100 units.
- The upper channel and the rapids cannot be flown upstream (H1).

**Brunnen** (race, resource, wrapping edge) — *Defect* (B2), and H2 applies.

- The fall is a real resource. Flown through the bottom, gate 5 takes 11–15 s instead of the bot's 36 s, and the race takes 106–111 s instead of 131.5 s.
- The game points the player the other way (B2).
- A racer who misses a gate falls through the bottom and comes round to it again, so a miss never locks the race here.

**Solvinden** (race, 100,000 e, obstacle) — *Defect* (B5), *Note* (N3).

- The planets beside gates 2–4 pull at 71 e/s² at the gate's centre and 136 e/s² at its top end, 100 e from the surface. Without steering, a ship is pulled in (`GravityRolesTest`).
- The bot finishes in 111.3 s (Modern) or 109.7 s (Klassisk), at up to 934 e/s.
- Nobody can fly upwind in the wind (N3).

**Missions.** No missions ship at `e393311`; they come in W7. I judged the races' gate sequences as a mission would be judged:

- Gate numbers run 1…n without gaps on all five race levels.
- Ids are unique within each file, every orbit names a body that exists, and no level wall uses the reserved `kant-` prefix.
- FX_R07.13: nothing a race or a duel needs can be pushed away, destroyed or lost. None of the ten levels has a loose object. Gates, pads, zones and gravity points are fixed, pads are slabs of wall, and walls cannot be destroyed yet (ADR 0053).

## Findings

### H1 — Obstacle. Kanalen: a racer who passes beside gate 2, 7, 8 or 9 can never pass it, and the race never ends

- **What.** Gates 2, 8 and 9 span 1,400 e of a 1,600 e channel, which leaves 100 e strips along each bank (`assets/levels/kanalen.json`, gates `norra-rännan`, `forsporten`, `mål`). Their channels are filled bank to bank by currents the engine cannot beat: zones `medströmmen` (300 e/s, drag 0.6) and `forsen` (450 e/s, drag 1.0). Gate 7 (x = 1,100) lies before the rapids' mouth. A racer who passes it above y = 2,100 and drifts east into the rapids is caught the same way.
- **Measured (Modern).**
  - Full gas west in the upper channel for 20 s leaves the ship still drifting east at 22 e/s. In the rapids it is pinned at the east edge (x = 8,994).
  - A racing bot steered past gate 2 along the north bank and then left to race was, after 300 s, still facing gate 2. It was at rest against the east rubber wall (8,594, 6,602) with an empty tank.
  - Gates 7, 8 and 9 I did not fly. That they lock the same way follows from the rapids measurement and the gate geometry (inferred).
- **Why it matters.** Under Modern, the standard for races, nothing destroys the racer and the race has no time limit. A single-player race can only be aborted. In a race of several, the others' results never come either, because the match ends only when everyone has finished.
- **What I did not run.** Under Klassisk I expect the deadly bank to destroy the racer and bring it back at its last gate, but I did not run that case.
- **Fix.** Within the level: gates that span the channel from bank to bank, gate 7 moved to the rapids' mouth (x = 1,600, y 600–2,200), or currents the engine can beat. H2's remedies would also cover this case.

### H2 — Obstacle. A ship that runs dry in a race cannot finish, and nothing ends the race

- **Where.** Every race level with fuel: Runt planeten, Kanalen and Brunnen (`plenty`, 100 units) and Snålskjutsen (`scarce`, 30 units). Solvinden's fuel is unlimited.
- **The mechanism.** The engine gives nothing when dry (ADR 0052). Both shipped rule sets have `timeLimit: 0`, and the setup menu offers no time limit (`DuelSetup.rows()`, `e393311` line 121 ff.). A race ends only when every ship has finished (`Race.check`). There is no key to give up or reset, and the pause menu offers only "Fortsätt" and "Avbryt matchen" (`GameFlow` line 419).
- **Measured.** I placed 60 ships at random places, each given a burst worth 0–400 e/s and then left dry, and followed them for 300 s. No ship reached a pad. The table counts the cases left without an exit:

  | Level | Modern: stuck | Klassisk: stuck |
  |---|---|---|
  | Snålskjutsen | 55 of 60 (39 at rest in the open, 5 landed off a pad, 11 still drifting or orbiting) | 15 of 60 |
  | Brunnen | 43 of 45 (falling forever through the wrap in one shaft) | 4 of 45 |
  | Kanalen | 33 of 44 (stopped by the drag or pinned by a current) | 9 of 44 |
  | Runt planeten | 56 of 59 | 6 of 59 |

  Under Klassisk, most dry ships hit a deadly wall and come back at their last gate.
- **How likely running dry is.** The racing bot uses 14 of 30 units on Snålskjutsen, and 9, 44 and 49 of 100 on the others. A newcomer who uses twice the bot's fuel, or misses a gate, runs dry on Snålskjutsen. That this is likely is an assumption; I did not see a human do it. Making fuel scarcer to meet FX_R03.09 (B4) makes this more likely.
- **Fix.** This cannot be fixed in the level files alone, except by making fuel unlimited. Possible fixes:
  - a time limit for races in the race rule set or the menu (the simulation supports one, FX_R09.03);
  - a ship that is dry, or still for some seconds, being returned to its last gate with the time penalty;
  - a key to give up the leg.
- **Later commits.** `058ced9` (not reviewed) adds "first to the finish" to the menu. That would end a multi-player race when one ship finishes, but not a race flown alone.

### B1 — Defect. Bastionerna: a ship on a pad under a shield cannot be dislodged by the bot, so a leader can stall the duel for ever

- **Measured (Modern, 300 s each, a simple bot hunting from three different starts).**
  - A ship sitting on the south-west pad took 0, 0 and 3 hits (46 points in all, repaired) and was never destroyed.
  - On the north-west pad: 0, 0 and 2 hits, never destroyed.
  - The same ship sitting in the open was destroyed three times within 30–38 s (at spawn 0) or 23–24 s (at the centre).
- **Why it matters.** Repair at 20 per second wipes out any hit that does land. Nobody can fire inside the no-fire zone. Neither rule set has a time limit and the menu offers none. A player who is ahead in lives can sit on a pad, and the match need not end. The bot, which is the menu's only bot, can never break it. This is the builder's concern, confirmed for the bot.
- **What is open.** Whether a human can break a camp by ramming (both ships take damage) or by bombs thrown in from outside the no-fire zone (four per life, no re-arming on these pads) is for the playtest. If a human cannot, this becomes an Obstacle.
- **Possible remedies.** Pads that refuel but do not repair, a shorter-ranged shelter or a smaller no-fire zone, or a duel time limit.

### B2 — Defect. Brunnen: the route through the bottom, which is the level's idea, is hidden from the player

- **What.** After gate 4 (y = 3,500), gate 5 `varvet` lies at y = 11,000 (`brunnen.json` line 215).
  - The radar's arrow to the next gate points straight at it, upward, because nothing in the client knows about the wrap (`Radar.java` line 68; no `wrap` in `client-core` or `client-gdx` at `e393311`).
  - The racing bot does the same (`RacingBot.java` lines 64–65). It flies 7,500 e up against gravity, never wraps (0 wraps), and takes 36.3 s from gate 4 to gate 5.
  - The camera stops at the edge (`Camera.java` line 85) and then jumps 12,000 e when the ship wraps, with no seam drawn (the builder's own concern, confirmed in the code).
- **Measured.** Falling through the bottom instead, under both rule sets, takes gate 5 in 10.9–15.5 s and finishes in 106.1–110.6 s (the bot's route: 131.5 s), on 36–37 units of fuel instead of 44.
- **Why it matters.** The resource role is real, but a newcomer who follows the arrow never finds it.
- **Remedies.** An arrow through the seam, a drawn seam, or a camera that wraps.

### B3 — Defect. Runt planeten: the gates lie outside the planet's pull, so the stated sling is optional

- **What.** The planet's reach is 1,500 e (`runt-planeten.json` line 120), and the pull fades from 1,200 e. Gates 2–4 lie 1,700, 1,900 and 1,700 e from its centre, with their inner ends at 1,400–1,600 e. The sling zone ends at 900 e.
- **Measured.** The racing bot felt at most 5.7 e/s², 3.5 % of its engine. It came no closer than 1,123 e, got no sling bonus, and finished in 49.9 s under both rule sets.
- **Why it matters.** FX_R01.08 asks that a level is built for its role. Here a racer can ignore gravity. Under Klassisk there is no bonus and the planet stands still, so it can only bend a path. The description's "tar med sig dess fart" ("takes its speed along") is wrong for a planet that does not move.
- **Not measured.** Whether a dive to 900 e pays over a 90° arc is for a measurement or the playtest.
- **Remedies.** Gates closer to the planet (about 1,000–1,200 e), or a larger reach.

### B4 — Defect. Snålskjutsen and FX_R03.09: fuel is not scarce in practice, and the sling is worth little

1. **The scarcity does not bind.** The racing bot finishes with 16 of 30 units without landing, under both rule sets.
2. **The sling is worth about half a unit per pass.**
   - A coasting pass at 260 e/s gains 54–80 e/s; at 450 e/s it gains 64–135 e/s (Modern).
   - Reaching 260 e/s from rest costs 1.54 units. On this level the loaded fighter does 172 e/s² (12.8 mass), so one unit is about 172 e/s, and a sling is worth 0.3–0.8 units of a 30-unit tank.
   - The lab's "6,000 e/s per scarce tank" uses `ship.thrustAccel` (200). With the fighter's real mass it is about 5,200 e/s. The conclusion is the same.
3. **A pad fills a scarce tank to the class's 100, not to 30.** Measured: 30 → 44 → 69 → 94 → 100 over 4 s on `tanken-väster`. The cause is `World.java` line 325, `min(classes[i].fuel(), …)`, while the share applies only at start and on return (`Ships.java` line 291). After one stop the tank is 3.3 times the scarce tank.
4. **Under Klassisk the sling gives no speed at all.** There is no bonus and no body moves. A coast at 260 or 450 e/s leaves at 257–260 or 448–449 e/s. The description's "får fart gratis" is then false.

- **Why it matters.** The literal sentence of FX_R03.09 holds under Modern, because the sling costs no fuel. Its intent, that scarce fuel makes the sling the way to race, is not met.
- **What the customer must decide** (the builder's own question):
  - the tuning (`fuel.engineRate`, `fuel.scarceShare`);
  - pads that fill only to the level's share;
  - a moving body for a real assist under Klassisk.
- **Caution.** Tightening the fuel without fixing H2 makes races lock more often.

### B5 — Defect. Solvinden: gate 5 cuts into the planet beside it

- **What.** Gate `förbi-jätten` (`solvinden.json` line 162) spans y 9,200–10,800 at x = 80,000. The surface of `jätten` (line 42: centre y 6,800, radius 2,500) reaches y 9,300. The gate's lowest 100 e are inside the planet, as the map drawn from the file shows. For the other three planets the gate's end stops 100 e short of the surface.
- **Why it matters.** It is a data error: part of the gate is drawn where no ship can be. The usable width is about 1,494 e. The checks do not look for a gate that overlaps a body.
- **Remedy.** Move `jätten` 300 e down, or narrow the gate.

### B6 — Defect. The game never shows a level's description

- **What.** Nothing in `client-core`, `client-gdx` or `desktop` reads `LevelDef.description()` or `gravityRole()` at `e393311`. I found none at main `4cc48b6` either; that is by search only, not reviewed.
- **Why it matters.** FX_R01.08's "angiven i banans beskrivning" holds in the files, but no player learns the role. At `e393311` the descriptions are also the only place that tells which walls are rubber or sharp (Gruvan, Kanalen, Brunnen; see N6).
- **Status.** The builder lists "level description in the setup menu (FX_R01.08)" as still to come. FX_R01.08 should not be set to `klar` before it is shown.

### N1 — Note. Gruvan under Klassisk: why the bots crash there (the builder's concern)

- **Measured.** In 30 bot duels per rule set:

  | | Klassisk | Modern |
  |---|---|---|
  | Gruvan, own-wall deaths | 91 (floor 77, threshold 13, middle block 1) | 14 (all floor impacts) |
  | Grottan, own-wall deaths | 3 | 0 |

- **Where they happen.** 89 of the 91 came in 3–4-player matches. 84 were ships from the ledge starts (spawns 2 and 3), dying 10–16 s after each (re)spawn.
- **Why.** A trace shows the bot leaving the ledge and diving at an enemy on the floor. It starts to brake about 650 e above the floor while falling at 405 e/s. With 163 − 50 = 113 e/s² to brake with, it needs about 730 e. After turning round it hits the floor at 169 e/s.
- **Judgement.** This is mostly the simple bot not allowing for a strong pull (W6). It also shows that a dive from the ledges is unforgiving under Klassisk.
- **Idle at the floor starts.** A ship left idle there under Klassisk is destroyed at 2.48 s, 0.48 s after its protection ends (Grottan: 3.12 s). Both 2-player starts in Gruvan are floor starts. Whether that is too harsh for newcomers is for the playtest.
- Gruvan duels reached the 180 s limit 2 times in 30 under each rule set; no other level did.

### N2 — Note. Gruvan: the ledge starts are 80 e above their pads

A ship left idle at spawn 2 or 3 hits its pad at 86 e/s, above the 60 e/s landing limit. It bounces, loses 2.9 shield, and lands at 3.43 s. A start about 30 e above the pad would land cleanly.

### N3 — Note. Solvinden: nobody can fly upwind, and the wind is hard to see

- **Upwind.** Full gas west in the wind for 20 s leaves the ship moving east at 831 e/s. So the gates lying on one line follows from the wind, not only from the bot's limits (the builder's concern).
- **A missed gate.** It can only be recovered by leaving the wind (calculated: about 326 e/s across it at full gas), flying back outside it and re-entering upstream. I estimated this; I did not fly it. The racing bot cannot recover, so its finish proves only the ideal line.
- **Lifting off.** A planet's surface pull is 150 e/s² against the loaded fighter's 163, so a ship landed on a planet lifts off with 13 e/s² to spare.
- **What the player sees.**
  - The wind's arrow is drawn once, at the zone's centre near x = 49,500 (`LevelMarks.java` lines 102–106). For most of the race only the two faint edge lines show.
  - The radar maps 100,000 e onto its side (`Radar.java` line 123), so on Solvinden it is about 11 times coarser than on a 9,000 e level.
  - Whether ~930 e/s with a 4,000 e view and that radar "plays the same" (FX_R07.02) is for the playtest.

### N4 — Note. Bastionerna with 3–4 players: the north and south starts are not equivalent

The level is mirrored left–right only. All four pads face +y with their shields above them. The south bases' pads face the centre, while the north bases' pads face the map edge, so starts 2 and 3 are not equivalent to 0 and 1. This does not matter for two players.

### N5 — Note. Kanalen: the three currents look alike

The three currents run at 150, 300 and 450 e/s. Each is drawn as a faint grey outline with a fixed-length arrow (`LevelMarks.java` lines 87–106), so a player learns their strength only by feel, including that two of them cannot be flown against (H1).

### N6 — Note. Wall materials (the builder's question)

At `e393311` all walls are drawn alike. The material matters only under Modern; under Klassisk every wall is deadly and the material is irrelevant. Under Modern it matters on three levels:

- **Gruvan:** the red-tipped spikes do 2.5 times the damage. The keel under the middle block and the walls under the ledges return all speed (bounce 2 × 0.5 = 1). This matters most for a dive at the floor (N1).
- **Brunnen:** the three islands are perfectly elastic. A fall at about 500 e/s onto one comes back up at the same speed.
- **Kanalen:** the rubber walls in the bends.

Main's later `e23f9f5` ("sharp walls are red and springy walls dotted") is meant to address this. I have not reviewed it.

### N7 — Note. The three W3 duel levels have no pads

Tvillingarna, Grottan and Månringen have no pads. A long duel can leave both ships dry, and with no time limit a stalemate out of shooting range cannot end. I judge this unlikely, since each ship would have to burn 100 units without being destroyed, and I did not measure it.

### N8 — Note. The texts

- Grottan, Månringen and Tvillingarna are short and clear.
- Runt planeten's "tar med sig dess fart" is wrong for a planet that stands still (B3).
- Snålskjutsen's "får fart gratis" is false under Klassisk (B4).
- Solvinden says "hundratusen e", but a newcomer does not know the unit e, and "österut" is a compass word for "to the right".
- Bastionerna (49 words) and Kanalen (43 words) are long for a menu.
- The Flight lab's own level (`flyglabb.json`, not one of the game's levels) names no role in its description.

### N9 — Note. Bastionerna bot duels end in draws

16 of 30 bot duels under Modern, and 15 under Klassisk, ended without a winner. Rams cause about 24 % of the deaths (Tvillingarna: 3 %). A draw without the time running out means the last ships died in the same step. This is bot behaviour, not a level fault.

## What only a playtest can decide

- Whether a human can break a camp on a Bastionerna pad (B1).
- Whether newcomers run dry on Snålskjutsen (H2), and whether the sling feels worth taking (B4).
- Whether players find Brunnen's route through the bottom, and how the camera's jump at the seam feels (B2).
- Whether diving to Runt planeten's sling zone pays (B3).
- Whether Solvinden at ~930 e/s with a 4,000 e view and a coarse radar plays like a small level, and what a missed gate costs (N3, FX_R07.02).
- Whether Gruvan's 50 e/s² cave, with floor starts that kill an idle ship 0.48 s after protection under Klassisk, is fair and fun (N1).
- Whether players can read Kanalen's currents and keep off the banks at gates 2, 7, 8 and 9 (H1, N5).
- Whether rubber and sharp walls can be told apart once they are drawn (N6), and whether the descriptions are understood once shown (B6, N8).
