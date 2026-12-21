# Flight-lab judge, W9b gate (`/vaggrind W9b`)

Reviewed: `02a1e42a` (detached), the `w9b` branch with parts A to H merged, with `docs/adr/0111` to `0119` and the part reports `docs/waves/W9b/flyglabb-a.md` to `flyglabb-h.md`. Written in English, like the part reports.

## Verdict

**No Hinder. Three Brister.** The merged wave's physics holds together:

- The lab meets 103 of 103 requirement rows and 6 of 6 reference values.
- Its state sum is `0x1e14f245d0ef8b0a` in two runs, the same report line for line.
- Every pinned reference sum of the parts still holds after the merges.
- Part H's measured series reproduces at the merged head to the count.

The problems are in what the per-part reviews could not see, because they lie between parts:

- **B1.** A crewed mother ship meets no opposition. The other team's bots idle for the whole match, and the other mother ship's turrets hardly fire at it. That is the route `0117` gives for the human check. Part F left the bots to part H, and part H did not take them up.
- **B2.** Part H took up none of the five things that parts B, C, D, E and F left "to part H", and `0119` does not say so.
- **B3.** A player's own ship class (part G) sets the engine force without bound, and the engine's jet reaches and pushes in proportion to it. One own class blew a fighter 6 540 e away into the walls, at a reported speed of 619 232 e/s, 400 times the hard cap. This has to be settled before format 6 freezes at this gate.

## How it was checked

- **Read.**
  - `CLAUDE.md`, ADRs `0111`–`0119` and the seven part reports.
  - In code:
    - `DuelBot.think`, `curving` and `sling`; `GameMatch` (how bots are made); `Bots`, `Orders`, `RivalBot`.
    - `World.advance` (order of the step) and `moveShip`; `SpeedLimits`, `Jets`, `Ships` (side thrusters), `LevelRules` (wormhole room, start points).
    - `GameData` (`checkPlayable`, `unplayable`, `checkOwnClassPlays`), `GameFlow` (start of a match), `ShipDocument`, `DataChecks`.
    - `assets/levels/moderskeppen.json`, `enemy-carrier.json`, `spreader.json`, `tuning.json`.
  - `grep` for mother ships, crews, wormholes and worn walls in `ai/src/main`. There are none.
- **Run (all in the gate worktree).**
  - `./gradlew labb`, twice, the second time with `--rerun-tasks`.
  - `:format:test`, `:sim:test`, `:ai:test`, `:editor-core:test`, each with `--rerun --no-build-cache`. The first attempt came partly from the build cache, so I ran it again uncached.
  - `:ai:slowTest --tests '*BotTricksSeriesTest'`.
  - `:client-core:test` for `CrewedMotherShipGameTest`, `EditorShipTest`, `GameViewTest` and `LaserOnlyInTheGameTest`.
  - I did not run `check`, `BotLadderTest`, `ClassBalanceTest`, `PersonalityTest` or `TeamBalanceTest`; `check` runs in another worktree.
- **Probes.** I wrote one throwaway test class in `ai/src/test`, `GateProbeTest`, and deleted it afterwards; `git status` was then clean. It played matches through `Simulations.create` with the game's data and the game's `DuelBot`/`RivalBot`:
  1. Strid on Moderskeppen, four seats (teams 0, 1, 0, 1) plus the carriers' launched ships, 180 s or 240 s, seeds 1–4, bots at `medium` and `hard`. It ran in five ways:
     - no crews, four bots;
     - team 0's two seats crewing Västra (`Crew(0, 0, 2)`) and idle;
     - a gunner that aims at the nearest bot;
     - a helm driving at the bots;
     - a helm that flies round the planet to Östra while the gunner fires at it.
  2. Duels of own classes read through `Formats.readShip` in ship format 6, so the format accepts each one:
     - "tiny": radius 0.05, mass 0.01, engine 1e5;
     - "heavy": radius 9.9, mass 1e6, engine 1e9, hull 1e9;
     - "brute": radius 9.9, mass 100, engine 22 000.
     Each was flown against the shipped fighter, and in pairs, on Grottan, Tvillingarna, Gruvan and Månringen. They were flown by a script (full thrust, a fixed heading that changes every 2 s) and by `hard` bots. Each step the probe checked for NaN, for a ship's centre inside a wall polygon, for a ship outside the field, and for the fastest speed.
  - In both probes, the first seed of each kind was played twice and gave the same sum.

## Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: requirement rows / reference values | 103 of 103 / 6 of 6 | all | none |
| Lab: state sum after 120 s, two `labb` runs | `0x1e14f245d0ef8b0a` both; reports identical | `0x1e14f245d0ef8b0a` | none |
| Lab: checkpoints where the two runs differ; asteroid scene | 0; 0 | 0 | none |
| Passage at half / full escape speed: turn | 80.05° / 38.00° | about 85° / about 40° | within 20 % |
| Largest speed gain past the moon | 66.17 e/s | at most 2 × moon's speed (240) | none |
| Speed change past the same moon standing still | 9.87e-07 e/s | 0 | none |
| Cannon hit on a fighter at rest | 2.22 e/s | a little over 2 e/s | none |
| Circular orbit at 2 radii, 10 min: least / most distance | 599.5 / 600.5 e | within 5 % of 600 | none |
| Pull at the surface / at the range's end | 80 and 250 (= surface g) / 0 | at most surface g / 0 | none |
| Wormhole in the lab: speed out, offset at the pair, passages | 300 e/s, 10 e, 1 | 300, 10, 1 (`0115`) | none |
| Worn wall in the lab: pieces off at 400 / 70 e/s | 1 / 0 | 1 / 0 (`0116`) | none |
| `format` / `sim` / `ai` / `editor-core` quick tests, uncached | 175 / 648 / 91 / 131, 0 failures | green | none |
| Pinned sum of an uncrewed mother ship match (`CrewedMotherShipTest`, part F) | holds (`0x3f354362c124d271`) | holds after G, H | none |
| Medium duel's reference sum (`MatchDeterminismTest`), side thrusters unused (`SideThrustersTest`), the rule-set fields (`LaserOnlyTest`), shield parts (`ShieldPartsSumTest`), wormholes, worn walls | all green in the runs above | hold after the merges | none |
| `client-core`: `CrewedMotherShipGameTest` 3, `EditorShipTest` 11, `GameViewTest` 56, `LaserOnlyInTheGameTest` 2 | 0 failures | green | none |
| `BotTricksSeriesTest` at the merged head (slow, 127 s) | 4 of 4. `hard`, Tvillingarna: 127 slings, 115/111 while slinging, 3 259 searches, 237 aims found, 45 shots, 9 hits, 1 round a body. Månringen: 61, 43/44, 6 222, 483, 118, 24, 1. `easy`/`medium` as before, 0 tricks | `0119`'s table | none, to the count |
| Moderskeppen, four bots, no crews: hard bots' curve searches / aims found per match | 64–270 / 6–70; no hard bot died of a body or wall; medium 0 / 0 | not stated (N1) | N1 |
| Moderskeppen, team 0 crewing and idle: shots by the two enemy bots after the first second; their `Doing` | 0; `PATROL` 42 960 of 42 960 decisions, at their spawn points | they fight | **B1** |
| As above, helm driving at the bots | 0 shots; score 0–0 after 180 s; the carrier rests against the planet at (2654, 2137) | – | **B1** |
| Helm round the planet to Östra, gunner firing at it, 240 s | Östra loses 5 of 20 parts; Västra loses 0; Östra's turrets fire 0–9 shots in the whole match; the bots (Östra's team) `PATROL` 54 630–55 410 of about 57 300 decisions and shoot only Västra's drone | resistance | **B1** |
| Own class "heavy" (engine 1e9, mass 1e6, acceleration only 1 000 e/s²) behind a fighter 6 540 e away | the fighter's velocity goes from (116, 200) to (−445 271, 430 328) in one step with no event; it moves at the cap, hits walls, and loses three lives in 16.7 s (Tvillingarna). Grottan and Gruvan the same | the hard cap holds for every object (FX_R04.15); no field-wide push | **B3** |
| Own classes "tiny" and "heavy", script and bots: NaN / centre inside a wall / outside the field | none / 0 steps / 0 steps | none | none |

## Findings

### B1 — Brist: a crewed mother ship meets no opposition, and the other team's bots stand still

- **What.** The `ai` module knows nothing of mother ships: `grep` finds no reference to them, to crews or to `aboard` in `ai/src/main`. `DuelBot.think` takes as its target the nearest enemy *ship* that is not destroyed. A crew member's own ship is destroyed while aboard. So when one team's people crew its mother ship, the other team's bots have nothing to hunt. Measured on Moderskeppen, Strid:
  - With team 0's people aboard Västra and idle, both bots of team 1 chose `PATROL` in every one of their 42 960 decisions, at `medium` and at `hard`, in four seeds. They fired no shot after the first second of drawn controls, and stayed at their spawn points. The match ended 0–0 by the clock.
  - With a helm that flew round the planet to Östra and a gunner who fired at it, Västra knocked 5 of Östra's 20 parts off in 240 s. It lost none of its own. Östra's turrets fired 0 to 9 shots in the whole match. The two bots of Östra's team kept patrolling, and shot only at Västra's launched drone.
- **Where.**
  - `ai/src/main/java/net/force2dev/fysix2/ai/internal/DuelBot.java:509` (the target) and `:1786–1791` (enemies are ships).
  - `docs/adr/0117`:
    - line 101, "hunt only the crewed mother ship's parts that they hunted before";
    - question 5, "Should the other team's bots and missiles go after a crewed mother ship first?";
    - "How to try it": seats 1 and 3 people, seat 2 a bot.
- **Why it matters.**
  - The ADR's route for the human check is exactly this match. The person testing it will find a lone bot standing at the far edge and an enemy mother ship that does not shoot back. They have to fly the carrier, at its top speed of 25 e/s, about 3 000 e round the planet to find any fight. The spreader turrets reach about 450 e.
  - Question 5 presumes that bots go after a mother ship at all. Line 101 suggests they hunted its parts before. Measured, they never do.
  - Part F left the bots to part H (`0117` line 101, "(part H)"). Part H's note does not mention mother ships.
  - FX_R03.13 itself is met: two people do fly the ship. The flaw is in what the wave puts in front of the human check.
- **Suggested fix.** Choose one:
  - Teach the duel bot (and a computer mother ship's turrets) to engage an enemy mother ship's parts when no enemy ship is in play.
  - Or, before the human check, say what was measured in `0117` (line 101, question 5, "How to try it") and in `0119`. Give the human check a route with a bot that has something to fight, for example four people, or people on both teams.

### B2 — Brist: part H left five deferrals to it untaken, and its note does not say so

- **What.** Five parts sent a piece of bot behaviour "to part H". `0119` mentions none of them, and none was built:

  | Part | Where | What it left to part H | At the merged head |
  |---|---|---|---|
  | B | `0113` line 32 | the hesitant duel bot under "Bara laser" (3 to 14 laser shots in 2 min) | unchanged: `curving()` excludes the beam, and part H's diff does not touch `beamWouldHit` |
  | C | `0114` line 49 | the bot "does not yet" turn a strong shield side or aim at a weak one | unchanged |
  | D | `0115` line 266, question 3 | the bots "know nothing of wormholes yet" | unchanged: the sling's path and the curved aim follow no mouth |
  | E | `0116` lines 33 and 72 | "The computer's pilots see the walls as built … (part H, `0111`)" | unchanged: `WorldView.walls()` is the level as built, and the bot neither sees a hole nor flies through it |
  | F | `0117` line 101 | the other team's bots and the crewed mother ship | unchanged; see B1 |

- **Why it matters.** A reader of `0113`–`0117`, the customer at the human check among them, takes "(part H)" to mean that part H dealt with it. `0119`'s "Not checked" and its questions name only the sling and curved-shot matters.
- **Suggested fix.** In `0119`, add a short list of what part H leaves of these five. Point each earlier note's "(part H)" at it, or turn it into a question for the customer.

### B3 — Brist: an own class's engine force reaches across the field; settle it before format 6 freezes

- **What.** The engine's jet reaches `jet.range × engineForce / jet.referenceForce`: 60 e at the fighter's 2 200. It pushes what lies in it by `engineForce × share / mass` (`sim/.../internal/Jets.java:45` and `:57`). The ship format accepts any engine force that is not negative (`DataChecks.java:67`), and the ship editor sets it with no range (`0118`, question 4). The jets push after the ships have moved and been capped (`World.java:561` moves the ships, `:594` pushes the jets, `:948` caps). So a ship's reported velocity can stand above the hard cap until its next move.
- **Measured.**
  - The own class "heavy" (radius 9.9, mass 1e6, engine 1e9) accelerates itself at only 1 000 e/s². The format reads it.
  - Flown with its tail toward a fighter 6 540 e away, it changed the fighter's velocity from (116, 200) to (−445 271, 430 328) e/s in one step, with no event.
  - The fighter then moved at the hard cap, about 13 e a step, struck walls, and lost all three lives in 16.7 s. Grottan and Gruvan gave the same.
  - Its `ShipState` velocity stayed near 620 000 e/s, 400 times the cap of 1 500, for as long as it stayed in the jet.
- **Computed.** A class with the fighter's acceleration and ten times its mass and force (mass 100, engine 22 000) has a jet of 600 e. With 100 times (mass 1 000, engine 220 000), the jet reaches 6 000 e, the width of most duel levels. At 1 000 e it pushes a fighter (mass 13.5) at about 13 600 e/s², to the cap in a tenth of a second.
- **Bots.** Flown by a `hard` bot, "brute" (engine 22 000) did not dominate in 16 duels: the bot does not aim its tail. A person would.
- **Why it matters.**
  - `0118` question 4 asks whether own classes should be bounded "so that an own class cannot be far stronger than the game's". It does not say that the engine force alone gives a push that reaches the whole field, which the editor's page does not show.
  - FX_R04.15 calls the hard cap a safety limit for every object. The motion holds it, but `WorldView` reports far more, to the bots and the display.
  - Question 1 of `0118` already wants an answer before format 6 freezes at this gate. A bound in the format after the gate is a tightening that needs version 7.
  - With the shipped classes, the overshoot is at most about 8 e/s in one step (the minelayer's jet on a scout). It was harmless until players could write classes.
- **Suggested fix.**
  - Put the jet in `0118` question 4, with these numbers, and ask it before the gate.
  - Then either bound the engine force, the mass, or the force over the mass in the format (or in the editor, which needs no version), or cap the jet's reach.
  - Separately, cap a ship's velocity after the jets, or say why the report may exceed the cap.

### N1 — Notering: the curved aim works in the team modes, which `0119` does not say

`DuelBot.curving()` (`DuelBot.java:611`) asks `orders.tricks()`, and does not check `view.teams().on()`; the sling does (`:646`). In the team modes, the game's bots are `Bots.rival` (`GameMatch.java:217`), so `tricks` is true. A `hard` bot therefore bends shots, and holds its fire when it finds none, in every team mode.

Measured on Moderskeppen with four bots and 4 × 180 s:
- per match, 64 to 270 searches and 6 to 70 aims found;
- no hard bot died of a body or a wall;
- `medium` made 0 searches;
- the same sum twice.

`0119` says only that the sling stays out of the team modes. `TeamBalanceTest` plays `medium` bots, so no series measures `hard` in the team modes. I see no harm; it should be stated in `0119`, and asked about with question 1.

### N2 — Notering: an own class started from the scout keeps side thrusters that the editor neither shows nor edits

`ShipDocument.create` copies every field of the class it starts from (`ShipDocument.java:83`, `RecordFields.with`), `sideThrusters` included. `ShipDocument.VALUES` and the page do not include them. `0118` names only "weapons, equipment and magazines" as kept. With a radius set below 1 e, the format then refuses the class by `sideThrusters.offset`, which nothing on the page names. This is read from the code, not run. It is for `0118`'s list and question 3.

### N3 — Notering: under "Bara laser", a gunner fires the carrier's spreader, and each shot destroys

`0113` arms players' ships with the laser alone, and keeps every turret's weapon. `0117` makes a crewed turret's shots its gunner's. On Moderskeppen under "Bara laser", the gunner, a player, fires spreaders that one-hit kill, while every other player has only the laser. This is read from the code and the two notes, not run. It is a question for the customer.

### N4 — Notering: an own class against an own level is checked only when the match starts

An own level is judged with the first class only (`GameData.java:484`). An own class is judged against the shipped levels only (`GameData.java:537–550`). A wormhole's room is measured with the match's largest ship (`LevelRules.java:789–797`). So an own class larger than the fighter can make an own level with a mouth near a wall unplayable. That is found when the match starts, and the setup then says "cannot start" (`GameFlow.java:687–697`, from `0080`). This is read, not run. It is the same route as before part G, now reachable by own classes.

## What I could not judge

- Whether any of this plays well: the side thrusters, the one-hit laser, the shield in parts, wormholes, wearing walls, the crewed mother ship, a self-built class and the hard bot. That is the W9b human check.
- Missiles against a crewed mother ship. The seekers' choice of target was not probed.
- The slow class balance, ladder and team-balance series. They run in `check`, in the other worktree.

## Round 2

Reviewed: `2bb08ee9` (detached, branch `w9b-gate`): round 1's head `02a1e42a`, plus the gate fixes `41fd894b` (code) and `7372a62a` (docs), and the round-1 reports. Read with `git diff 02a1e42a 2bb08ee9`.

### Verdict, round 2

**No Hinder. All three round-1 Brister are closed. Two new Brister, both in the gate fix's own code.**

- **Round 1 B1 is closed.** The bots now go after a crewed mother ship. But they fly into it: R2-B1.
- **Round 1 B2 is closed.** `0119` now lists the five deferrals, and each of `0113`–`0117` points at that list.
- **Round 1 B3 is closed.** The format now bounds a class's values, and the jet's push is held to the hard cap. Planted faults are caught for both. A smaller gap is left for the side thrusters: R2-N1.
- **New: the room-to-turn rule makes walls sticky.** A steered mother ship within about 178 e of a wall, the field's edge or a body cannot move at any heading that leans toward it, even by 2°. Before the fix it could: R2-B2.
- **Determinism and the lab hold.** The lab's sum is `0x1e14f245d0ef8b0a`, with 103 of 103 rows and 6 of 6 reference values. The pinned sums hold.

### How it was checked

- **Read.**
  - The diff of `DuelBot` (`crewedPart`, `held`, `mayFire`, `task`), `MotherShips.move`, `getsAway`, `tryStep`, `roomToTurn` and `clear`, `Jets.push`, `SpeedLimits`, `Ships.turnBySideThrusters` and `sidePush`, `ShipDef`'s bounds and `DataChecks.bounds`.
  - The new tests: `CrewedMotherShipBotsTest`, `CrewedMotherShipTest`'s two new tests, `ShipBoundsFormatTest`, `JetTest.whatTheJetPushesIsHeldToTheHardCap` and `ShipDocumentTest`'s new test.
  - The addenda of `0113`–`0119`.
- **Run (in this worktree).**
  - `./gradlew labb --rerun-tasks`, twice.
  - `:format:test :sim:test :ai:test :editor-core:test --rerun --no-build-cache`: 178 / 651 / 93 / 132 tests, 0 failures. This includes `MatchDeterminismTest`, `CrewedMotherShipTest` (13), `CrewedMotherShipBotsTest`, `TeamBotsTest`, `JetTest` and `ShipBoundsFormatTest`.
  - I did not run `check`, the soak or the slow series. They run in the other worktree.
- **Planted faults, each reverted.**
  1. `Jets` without the cap: `JetTest` fails at "the fighter at the hard cap … expected 1500.0 but was 757575.2".
  2. The acceleration bound loosened a billionfold: `ShipBoundsFormatTest` fails ("Expected FormatException … nothing was thrown").
  3. `crewedPart` returning null: `CrewedMotherShipBotsTest` fails at "seed 1: the bots of team 1 fired 0 shots, and Västra lost 0.0 in 30.0 s".
  4. The room-keeping in `MotherShips.move` switched off (`keepRoom` always false), with `getsAway` kept: all 13 tests of `CrewedMotherShipTest` still pass. See R2-B2.
- **Probes.** I wrote three throwaway test classes and deleted them afterwards; `git status` was then clean but for this file:
  - `ai`: `GateProbe2Test`.
    - Strid on Moderskeppen with the game's data, four seats (teams 0, 1, 0, 1). One team's two people crew their carrier. The other team's two game bots play at `medium` or `hard`. The carriers' launched fighters are flown by `Bots.computer`, as the game flies them.
    - It ran 180 s, 120 s, or 50–70 s, with seeds 1–4.
    - The crew was idle, or the gunner fired at the nearest enemy bot, aiming straight at it with no lead. The crew sat on Västra or on Östra.
    - It counted bot shots, where they were fired from, the carrier's losses, bot deaths, their cause and place, `Collided` events, and turret shots.
  - `sim`: `GateHelmProbeTest`.
    - A 4000 × 4000 field holding a box wall, a wedge wall that makes a 50° notch with the bottom edge, and a planet. The shipped `enemy-carrier` (reach 178 e) is crewed.
    - The carrier was driven nose first for 4 minutes into the notch, a corner of the box, the box's face, the planet and a corner of the field. It was then given each of six controls for 90 s.
    - It also swept headings from a face and from an edge.
    - It drove random helm controls for 15 minutes on each of seeds 1–5.
    - Every step it checked each standing part against the field's edge, the walls and the planet, by my own geometry.
    - The same runs were repeated with the room-keeping switched off, and the sweep also with `MotherShips.java` from `02a1e42a`.
  - `format`: `GateSideProbeTest`. It read a scout with mass 2, engine 2 000 and side thrusters of 10 000 through `Formats.readShip`.
  - Each probe's first case was run twice and gave the same `stateHash`.

### Table, round 2

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: requirement rows / reference values | 103 of 103 / 6 of 6 | all | none |
| Lab: state sum after 120 s, two runs | `0x1e14f245d0ef8b0a` both. The reports are the same line for line, except the step-time lines (1.09 against 4.25 ms mean), a measurement under the load of the other worktree's gate suite | `0x1e14f245d0ef8b0a` | none |
| Passage at half / full escape speed; moon gain; standing moon; cannon hit; orbit at 2 radii | 80.05° / 38.00°; 66.17 e/s; 9.87e-07 e/s; 2.22 e/s; 599.5–600.5 e | as round 1 | none, unchanged |
| Pinned sums: medium duel (`MatchDeterminismTest`), uncrewed mother ship `0x3f354362c124d271`, side thrusters unused, rule-set fields, shield parts | all green, uncached | hold | none |
| `CrewedMotherShipBotsTest`, seeds 1–2 | passes. Planted: no part as target → 0 shots, 0 lost | bots hurt the crewed carrier | none |
| Idle crew on Västra, bots at `medium`, 180 s, seeds 1–4 | first bot shot at 7.8 s; 933–991 shots; Västra broken up at 36.4–63.8 s; bots of the other team dead 4–6 times, **every death `OBJECT`** | they fight | **R2-B1** |
| As above, `hard` | first shot 7.0 s; 987–1 076 shots; broken at 39.5–87.0 s; 1–4 `OBJECT` deaths (seed 4 also 1 `WAVE`) | they fight | **R2-B1** |
| Crew on Östra, `medium`, seeds 1–3 | the same picture mirrored: broken at 48.4–78.3 s; 4–6 deaths, all but one `OBJECT` | symmetric | none |
| The bots' deaths: `Collided` just before each | against `Västra.bog`, `.styrbord1`, `.babord1`–`5`, `.pansar` at an impact speed of 286–435 e/s, 33–182 e from the carrier's centre, all while it stands | no crashes into the target | **R2-B1** |
| Where the bots fire from (centre of the crewed carrier) | median 474–498 e at `medium`, 461–714 e at `hard`; up to 1 536 e | – | R2-N2 |
| Gunner firing at the nearest bot (`hard`, seeds 1–3) | 91–95 turret shots in 120 s (seeds 1–2), 4–42 damage dealt, 0 kills; the carrier broke up at the same second as with an idle gunner (39.5 / 39.5, 79.1 / 79.5, 39.5 / 39.5) | – | R2-N2 |
| Helm: driven into the 50° notch, a box corner, a box face, the planet, a field corner; then "point at the middle, full throttle" | gets out of the notch, the planet and the field corner (1 368–1 911 e). From the box corner and the box face it **does not move** (0 e): it only turns, by 89° and 62° | gets out | **R2-B2** |
| Helm, the same five places, full turn either way with throttle, or turn alone | out in every case (380–598 e), or a full turn where it stands | turns round | none |
| Helm sweep: stopped 178 e from a wall's face (heading 0, the wall east), then full throttle along a heading, 60 s | −30°, −60°, −80°, −88°: **0 e**; −92° and beyond: 1 057–1 180 e. At `02a1e42a`: 21, 67, 162 and 1 326 e at the first four | moves along the wall where its parts fit | **R2-B2** |
| Helm sweep at the field's west edge (centre at x = 178) | −30° … −88°: 973–1 180 e; −92°, −100°, −120°, 150°, 120°: **0 e**. At `02a1e42a`: 654, 162, 67, 21, 67 e at the last five | as above | **R2-B2** |
| Helm, random controls, 15 min × 5 seeds | no part ever overlaps an edge, wall or planet (worst −0.000 e); longest still spell 2.4–6.2 s; same hash twice | no overlap, never held | none |
| As above, room-keeping switched off | no overlap; longest still spell 2.6–4.5 s; every corner case gets out (77–1 847 e from "point at the middle") | – | R2-B2 |
| Format: scout with mass 2, engine 2 000, side force 10 000 | read. Engine 1 000 e/s² (at the bound); side thrusters **5 000 e/s²** | the class is not far stronger than the game's | R2-N1 |
| Bounds: jet's reach and push at the bounds | 60 × 10 000 / 2 200 = 273 e; 10 000 / 2 = 5 000 e/s² at the nozzle on the least mass | as `0118`'s addendum | none |

### Findings, round 2

#### R2-B1 — Brist: bots that attack a crewed mother ship fly into it and die

- **What.**
  - With the fix, a hunting bot targets a part of a crewed enemy mother ship: its nearest turret, or its core.
  - It attacks that part as it would a ship (`DuelBot.java:859`, `attack`). It closes in with thrust while farther than `closeIn × range` (`:1683`). Nearer, it coasts: it has no brake for a target that does not move.
  - The part sits inside a carrier of radius 180. The bot's way to it crosses the carrier's hull sections, and nothing in the bot treats a mother ship's parts as an obstacle.
- **Measured.**
  - On Moderskeppen with an idle crew, the bots of the other team died 1 to 6 times per match. Every death was `OBJECT`.
  - Each death followed a `Collided` with a part of Västra: the bow, the sides, the armour. The impact speeds were 286–435 e/s, 33–182 e from the carrier's centre, all while it stood.
  - The first crash came at 9.6–25.3 s, and at 9.6–9.9 s in three of the four runs logged by time.
  - `CrewedMotherShipBotsTest` ends at the first damage, 8.7 s (`WITHIN = 30`, stopping when Västra has lost something). So it ends before the first crash.
- **Why it matters.**
  - This is the human check's route (`0117`, "How to try it": "The other team's bot now flies to Västra and fires at its turrets").
  - The person testing it will see the bots ram the carrier and blow up, time after time, without the crew firing. The kills are nobody's (`by` is not the crew's).
  - It was not there in round 1, because the bots never came near a crewed carrier.
- **Suggested fix.**
  - Let the attack on a part keep a distance measured from the carrier's reach, not from the part, and brake inside it. For example, close in only to the carrier's radius plus a margin.
  - Or let the bot's crash check see the mother ships' standing parts as it sees walls.
  - Extend `CrewedMotherShipBotsTest`: play on for some seconds after the first hit and assert no bot death of cause `OBJECT` against the carrier.

#### R2-B2 — Brist: the room-to-turn rule holds a steered mother ship still at any heading that leans toward a wall

- **What.**
  - A steered mother ship that has room to turn may not move to a place where it would lack room (`MotherShips.java:569–570`, `roomToTurn` at `:714`). Room means the circle its standing parts sweep, 178 e for the shipped carrier.
  - So once its centre stands 178 e from a wall face, the field's edge or a body, every move with any part toward that thing is refused whole.
  - Moving off from rest, the first steps are short, a few hundredths of an e or less. Along a heading even 2° toward the thing, such a step always enters the circle. It is refused. Turning in place does not apply, because the nose is already on the heading. `getsAway` then tries the same heading (`turn == 0`) and gives up.
  - The ship stands still at full throttle, with no event. Nothing slides it along the wall.
- **Measured.**
  - Stopped 178 e from a wall's face, with the wall to its east, at full throttle for 60 s:
    - −30°, −60°, −80° and −88° gave 0 e;
    - −92° gave 1 180 e;
    - at `02a1e42a`, the same four headings gave 21, 67, 162 and 1 326 e.
  - At the field's west edge, the headings −92° to 120° gave 0 e. At `02a1e42a` they gave 654, 162, 67, 21 and 67 e.
  - From a box's corner and from its face, "point at the middle, full throttle" did not move it at all in 90 s. The headings were 88.7° and 62° from the wall's normal.
  - A planet's circle is checked by the same `clear`. I expect the same against Moderskeppen's planet, but I did not run that case.
- **Why it matters.**
  - A person at the helm who follows the edge, or steers past the planet at a grazing heading, finds the carrier stuck. It moves again only once its nose points more than 90° away from the obstacle. That is a regression from round 1, where it moved until a part touched.
  - The room-keeping is not held by any test. Switched off, with `getsAway` kept, all 13 tests of `CrewedMotherShipTest` pass. My probe then got out of every place above (notch, box corner, box face, planet, field corner), with no overlap and no still spell over 4.5 s in 75 minutes of random helm.
  - So in what I measured, `getsAway` alone frees the carrier, and the room rule costs the slide along walls.
  - `0117` ("What it costs", line 161) names the 178 e kept from the edge, but not this stop.
- **Suggested fix.** Choose one:
  - Drop the room-keeping and keep `getsAway`. The planted fault 4 shows that the tests do not need the room-keeping.
  - Or, when the move would leave the room, take its part along the room's edge (slide), so that only the part toward the obstacle is refused.

  Either way, add a test: a steered carrier stopped at a wall moves along it at a heading a few degrees toward it. Say the choice in `0117`.

#### R2-N1 — Notering: the side thrusters escape the acceleration bound

- `DataChecks.bounds` holds the engine to `MOST_ACCELERATION` (1 000 e/s²) over the mass. The side thrusters are held only to `MOST_SIDE_FORCE = MOST_ENGINE_FORCE` (10 000), not over the mass (`ShipDef.java:149`, `DataChecks.java:285`).
- A scout with mass 2, engine 2 000 and side thrusters of 10 000 is read by the format. Its side push is 10 000 / 2 = 5 000 e/s² (`Ships.sidePush`), five times the bound the engine is held to. The fighter's engine gives about 163 e/s².
- The push goes through the soft cap (`SpeedLimits.addThrust`), and the thrusters' turn is held to the class's turn rate, so nothing runs away. But it is a class "far stronger than the game's" sideways.
- The editor does not show the side thrusters (round 1 N2), so only a hand-edited file reaches this.
- The bound freezes with format 6, so `0118` question 9 should name it. If it is to be tightened, the fix is a side force over the mass at most `MOST_ACCELERATION`, or the side force at most the engine force.

#### R2-N2 — Notering: a crew cannot answer the bots' fire, and the carrier breaks in under a minute and a half

- Two bots break up an idle crew's carrier in 36–87 s (3 120 points of shield and hull).
- They fire from a median 461–714 e from its centre. The spreader reaches 450 e from a turret, and `0117` gives about 575 e from the centre.
- My gunner fired straight at the nearest bot, with no lead: 91–95 shots, 4–42 damage, 0 kills. The carrier fell at the same second as with an idle gunner.
- A person aims better than my script, and the helm can close in. Whether this is a fight a crew can win is a balance question for `0117` question 11 and the human check, with these numbers beside it.

### Round-1 findings: status

| Round 1 | Status at `2bb08ee9` | Evidence |
|---|---|---|
| **B1**, crewed mother ship meets no opposition | **Closed.** The bots now engage it: shots from 7–8 s, and the carrier is broken up within 36–87 s. New defect from the fix: R2-B1 | the probe; `CrewedMotherShipBotsTest` and its plant |
| **B2**, part H's five deferrals unrecorded | **Closed.** `0119` "What part H did not take up" lists all five. `0113`–`0116` each carry a dated addendum pointing to it, `0117` covers the mother ship, and questions are added (`0113` q4, `0115` q3, `0116` q6) | read |
| **B3**, own class's engine force and the jet | **Closed.** The bounds are in format 6 by name. The jet's reach is at most 273 e and its push at most 5 000 e/s². The jet's push is capped (`Jets.java`). `editor-core` refuses by name. Plants caught for the cap and for the acceleration bound. Remaining: R2-N1 | `ShipBoundsFormatTest`, `JetTest`, `ShipDocumentTest`; plants 1 and 2 |
| N1, curved aim in team modes | stated in `0119` (line 36) | read |
| N2, side thrusters kept but not shown by the editor | not taken up (Notering) | – |
| N3, the gunner under "Bara laser" | decided in `0117`'s addendum, with question 10, and held by a test | read; test green |
| N4, own class against own level checked at start | not taken up (Notering) | – |

### What I could not judge, round 2

- How the bots' attack and the helm feel to a person. That is the W9b human check.
- Missiles and the computer's turrets against a crewed carrier. `0117` says they are not taught, and I did not probe them.
- The soak and the team balance series with Moderskeppen. They run in the other worktree.

## Round 3

Reviewed: `65975c2f` (detached): round 2's head `4e4166c4` and the gate fix `65975c2f`. Read with `git show 65975c2f`.

### Verdict, round 3

**No Hinder. R2-B1 is closed. R2-B2 is closed for the field's edges and for walls along x or y, but not for slanted wall faces or the planet: R3-B1, a Brist. R2-N1 is closed.**

- **R2-B1 is closed.** In 47 matches the bots never died by flying into the crewed carrier. They fire from outside its reach and break it up within 26–43 s. One bot touched the hull once, while chasing a launched drone rather than a part: R3-N1.
- **R2-B2 is closed along the field's edges and along walls that run along x or y.** At every heading I flagged, the carrier slides at exactly the share of its top speed that runs along the face. At the 24.5° corner it slides into the corner and gets out.
- **New: against a slanted face or a body it still sticks (R3-B1).** The slide's x-only and y-only tries come first, and against a face that runs neither along x nor along y they keep the velocity from building along the face.
  - Against a 45° face, at a heading 30° off head-on, it moves 1 e in 60 s.
  - Rounding Moderskeppen's planet southward from its west side, it moves 2–13 e in 60 s at any heading from along the tangent to 60° into the planet.
  - No test holds this part of the slide.
- **The side thrusters are bounded (R2-N1).** A planted fault is caught.
- **Determinism and the lab hold.** The lab's sum is `0x1e14f245d0ef8b0a` in two runs, with 103 of 103 rows and 6 of 6 reference values. Every probe run twice gave the same hash.

### How it was checked, round 3

- **Read.**
  - `MotherShips.move`, `slides` (`MotherShips.java:638`), `takes` (`:662`), `getsAway`, `roomToTurn`.
  - `DuelBot`: `crewedPart`, `nearestPart`, `attackPart` (`DuelBot.java:1941`), `partAhead` (`:1350`) and its call in `awayFromCrash` (`:1301`).
  - `DataChecks.sideThrusters` and `ShipDef.MOST_SETTLE`.
  - The new and changed tests in `CrewedMotherShipTest`, `CrewedMotherShipBotsTest` and `ShipBoundsFormatTest`.
  - The addenda to `0117` ("Second round") and `0118`.
- **Run (in this worktree).**
  - `./gradlew labb --rerun-tasks`, twice.
  - `:format:test :sim:test :ai:test :editor-core:test --rerun --no-build-cache`: 178 / 653 / 95 / 132 tests, 0 failures.
  - I did not run `check`, the soak or the slow series.
- **Planted faults, each reverted.** `git status` showed only this file afterwards.
  1. The slide switched off in `move` (`MotherShips.java:589`). Two tests fail:
     - `atTheHelmTheShipSlidesAlongAWallOrTheEdgeItLeansToward` at "along the wall, leaning 10.0: 5.6E-4 e";
     - `theGamesCarrierDrivenIntoACornerAtAnAngleKeepsItsRoomAndGetsOut` at "it slid along the edge into the corner: … x=5608.4".
  2. The slide's x-only and y-only tries switched off, with the turned tries kept: all 15 tests of `CrewedMotherShipTest` pass.
  3. The turned tries switched off (`SLIDE_STEPS = 0`), with the x-only and y-only tries kept: all 15 pass. So the tests hold the slide only as a whole, and only against faces along x or y.
  4. The bot as in round 2: the part attacked as a ship, and `partAhead` not called. `CrewedMotherShipBotsTest.theBotsFireAtItFromOutsideItsReachAndDoNotFlyIntoIt` fails at "seed 1: the bots flew into an object in 36.5 s ==> expected: <0> but was: <3>".
  5. The side thrusters' force over the mass loosened a billionfold: `ShipBoundsFormatTest.eachBoundRefusesAValueBeyondItByName` fails ("Expected FormatException … nothing was thrown").
- **Probes.** I wrote two throwaway test classes, ran them, and deleted them.
  - `sim`: `R3HelmProbeTest`. The shipped `enemy-carrier` is crewed, and the probe checks every standing part against the field's edge, the walls and the planet each step, by my own geometry.
    - The R2 sweep: the carrier stopped 178 e from an east wall's face, and at the west edge, then steered along a heading for 60 s.
    - Slanted faces at 90°, 60°, 45°, 30° and 10° from the x-axis. The carrier is driven nose first into the face, then steered along it, leaning 1°, 2°, 10°, 30° or 60° toward it, each way.
    - Moderskeppen's field and planet: each of the four corners, driven in at 5°–80° off the long edge; and the planet, steered along its tangent leaning 0°–60° toward it, each way.
    - The R2 places (a box's corner and face, a 50° notch, a planet, a field corner), with four controls.
    - Thin walls 1 e thick, upright and slanted 3°, 20° and 60°.
    - Random helm, 15 minutes on each of seeds 1–5, each run twice.
    - The creep in the older test's three corner cases.
    - One diagnostic run with the x-only and y-only tries switched off, then reverted.
  - `ai`: `R3BotsProbeTest`. Strid on Moderskeppen, four seats. The launched fighters are flown by `Bots.computer`, as the game flies them, unlike in `CrewedMotherShipBotsTest`. Each match is played until the crewed carrier broke up, or 180 s.
    - An idle crew on Västra: medium and hard; seatings Ada and Bruno, Bruno and Dag, Gry and Frej; seeds 1–4 (24 matches).
    - The crew on Östra: medium and hard, seeds 1–3 (6 matches).
    - A helm driving at the other carrier or at random, with or without a gunner that fires straight at the nearest bot within 700 e, and the gunner alone (15 matches).
    - One of them run twice.
  - It counted the bots' shots and where each shot came from, their deaths by cause, their `Collided` events, the nearest a bot came to the carrier's centre, the first harm and the break-up.

### Table, round 3

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: requirement rows / reference values | 103 of 103 / 6 of 6 | all | none |
| Lab: state sum after 120 s, two runs | `0x1e14f245d0ef8b0a` both. The reports are the same line for line, but for the step-time lines | `0x1e14f245d0ef8b0a` | none |
| Passage at half / full escape speed; moon gain; standing moon; cannon hit; orbit at 2 radii | 80.05° / 38.00°; 66.17 e/s; 9.87e-07 e/s; 2.22 e/s; 599.5–600.5 e | as round 2 | none, unchanged |
| East wall's face, headings −30°, −60°, −80°, −88°, −89.5°, −92°, and 30°, 60°, 88°, 89.9° | 691, 1 176, 1 329, 1 347, 1 347, 1 347; 691, 1 176, 1 347, 1 348 e. Late speed 12.50, 21.64, 24.61, 24.98 … e/s, against 25·cos(lean) = 12.50, 21.65, 24.62, 24.98 | slides at the speed along the face | none (R2-B2 closed here) |
| West edge, headings −92°, −100°, −120°, 150°, 120°, ±178°, 91° | 1 347, 1 329, 1 176, 691, 1 176, 49.5, 1 347 e; each at 25·cos(lean) | as above | none |
| Moderskeppen corners, 4 corners × 7 angles (5°–80°, 24.5° among them) | each slides into the corner (5822, 3822) or its mirror. Pointed at the middle, it gets 1 909–2 018 e out and turns 141–176°. Least gap from a part to the edge 0.0000 e, never negative | gets into the corner and out | none |
| Slanted face, leaning 1°–2° toward it | 954–1 319 e in 60 s, 20.1–24.9 e/s against 25. It wanders up to 14 e off the face and back | slides | small |
| Slanted face (60°, 45°, 30°, 10°), leaning 10° / 30° / 60° | 10°: 1.3–1 266 e. 30°: 0.3–1 041 e (60° face, one way: 0.4 e; 30° face, one way: 0.3 e; 45° face: 465 e at 9.2 e/s, against 21.65). 60°: 0.1–474 e (45° face: 1.0 e both ways) | slides at 25·cos(lean) | **R3-B1** |
| The same, with the x-only and y-only tries switched off (diagnostic) | every face and lean: 663–1 320 e, at 96–99.6 % of 25·cos(lean), the same at every face angle | – | shows the cause |
| Moderskeppen's planet, stopped at its west side, then along its tangent leaning 0°, 2°, 10°, 30°, 60° | northward: 1 105–1 355 e. Southward: **1.7, 3.2, 5.5, 8.9, 13.1 e** | rounds the planet | **R3-B1** |
| R2 places, then pointed at the middle, 90 s | box corner 1 269 e, box face 1 255 e, notch 906 e, planet 1 619 e, field corner 1 677 e. A full turn either way with throttle: 363–584 e, turned 180°. Without throttle: a full turn where it stands | gets out | none |
| Random helm, 15 min × 5 seeds, twice each | no part ever overlaps (least gap 0.0000 e); longest still spell with throttle 0.01–3.12 s; the same hash twice for each seed | no overlap, never held | none |
| Jitter | At the box's corner, turning while pressed against the vertex: 140 reversals in 90 s, each step under 0.0003 e. Along an axis wall or edge: no reversals. Random helm: 1 561–9 914 reversals in 15 min, which I did not break down | nothing a person could see | none seen; see "could not judge" |
| Thin walls, 1 e thick: nose on for 120 s, at 2°, slanted 3°, 20°, 60° | no part crosses or overlaps (least gap 0.0005–52 e). Upright at 2°: slides along it, past its end and on. Head-on: stands | no tunnelling | none |
| The older test's "stands where stopped", tolerance now 1e-3 e over 5 s | (400, 400, −135°) and (3600, 3600, 45°): 0 e. (90, 300, −90°): 5.5e-6 e in 5 s, 7.1e-5 e in 65 s, at 1.09e-6 e/s along the edge | as the comment says, "a millionth of an e/s" | none. Justified, though 1e-4 would also hold |
| Bots, idle crew on Västra, 24 matches | 0 deaths, 0 `Collided` with the carrier. First harm 8.2–15.9 s; broken up at 26.3–41.8 s (every match). Least shot origin 186–293 e from its centre, median 387–590 e | they fight and do not crash | none (R2-B1 closed) |
| Bots, crew on Östra, 6 matches | 0 crashes; one bot death by `SHOT`; broken up at 27.4–38.2 s | symmetric | none |
| Bots against a steered carrier, a firing gunner, or both, 15 matches | no bot death by `OBJECT`. One `Collided` with `Västra.styrbord1` at 65 e/s (seed 3, medium, random helm): the bot came within 73 e of the centre, and survived. Broken up at 28.1–42.7 s, with or without my gunner (17–45 turret shots) | no crashes into the target | R3-N1 |
| Bots, same match twice | the same hash `d8c02694cd802535` | the same | none |
| Format: side force over mass, `settle` | refused beyond 1 000 e/s² and 10 s (tests green; plant 5 caught) | bounded | none (R2-N1 closed) |

### Findings, round 3

#### R3-B1 — Brist: against a slanted face or a body, the helm still sticks, because the x-only and y-only tries come first

- **What.**
  - `slides` (`MotherShips.java:638–651`) first tries the step's velocity along x alone, then along y alone, and only then turned by 3° at a time.
  - Against the field's edge or a wall that runs along x or y, the x-only or y-only try is exactly the slide, and it works perfectly (table).
  - Against any other face, the x-only or y-only part of the step often points slightly away from the face, so it fits and is taken. `takes` then sets the ship's velocity to that part alone (`:668–671`), and the other part is dropped. That other part carried most of the motion along the face.
  - Each step starts again from that cut velocity, so the speed along the face never builds. The ship trembles at the face, or creeps.
  - The turned tries, which would slide it, are reached only when both the x-only and the y-only parts point into the face.
- **Measured.**
  - Against slanted faces (table), after driving nose first into the face and then steering along it while leaning toward it:
    - 60° face, leaning 30°, one way: 0.4 e in 60 s.
    - 45° face, leaning 60°: 1.0 e both ways, with the gap to the face changing direction 2 986 times in 30 s.
    - 45° face, leaning 30°: 9.2 e/s instead of 21.6.
    - 10° face, leaning 10°, one way: 1.3 e.
  - **Moderskeppen's planet**, the human check's level. The carrier is driven at the planet from the west and stops on it at (2604, 2040), its centre 398 e from the planet's. Steered south along the tangent, leaning 0°, 2°, 10°, 30° or 60° into the planet, it moves 1.7, 3.2, 5.5, 8.9 and 13.1 e in 60 s. Steered north the same way, it moves 1 105–1 355 e.
  - Diagnostic: with the x-only and y-only tries switched off (plant 2), every slanted case slid at 96–99.6 % of 25·cos(lean), whatever the face's angle. All 15 tests of `CrewedMotherShipTest` still passed. That locates the cause.
- **Why it matters.**
  - `0117` (line 156) says the turned tries slide it "along a wall or round a body", and that a helm leaning toward a wall "follows the wall … and does not stop". That holds for the field's edges and for walls along x or y, and not otherwise.
  - On Moderskeppen the only obstacle besides the edges is the planet. A person steering round it finds the carrier stuck one way and free the other. That is R2-B2's complaint, now in half the directions round a body. It gets out by turning further away from the obstacle, as in round 2.
  - The shipped levels with mother ships, Moderskeppen and Belägringen, have no walls. A level that sets a crewed mother ship near a wall that runs along neither axis would meet the same. I did not check whether such a level can be made.
  - No test sees it. Both new tests use faces along x or y. Plants 2 and 3 show that the tests pass with either half of `slides` switched off.
- **Suggested fix.**
  - Take the step's part along the face, not along an axis. For example, drop the x-only and y-only tries (plant 2: a face along x or y then slides at 96–99.6 % of the ideal, and no test fails). Or try them only when the turned tries fail. Or keep, after a slide, the part of the velocity along the face.
  - Add a test against a slanted face and round a body, both ways round, at a heading that leans toward it.

#### R3-N1 — Notering: a bot that chases a ship near a crewed carrier is still blind to the carrier's parts

- `partAhead` is called only when the bot attacks a part (`DuelBot.java:1301`, `partOf != null`). `crewedPart` hands back no part when an enemy ship is nearer than the nearest part.
- In seed 3 (medium, the helm steering at random), bot 3 came in from Västra's starboard side at about 100 e/s relative, while a team-0 drone launched by Västra was 159–178 e from it. The drone was then gone.
- The bot touched `Västra.styrbord1` at 65 e/s and drifted to 73 e from the centre, through the gap of broken hull sections. It did not die.
- This was once in 47 matches, with no death. A ship near the carrier, a drone it launched or a person flying close by, draws a bot into the same blind spot that R2-B1 had.
- If it is to be closed: let `partAhead` see the standing parts of every crewed mother ship, or of every mother ship, whatever the bot attacks.

#### R3-N2 — Notering: the carrier now falls in about half a minute

- Two bots break up the crewed carrier in 26–43 s, whether the crew is idle, steering, or firing straight back with no lead. In round 2 it took 36–87 s. `0117`'s addendum gives 30–48 s at medium.
- My gunner fired 17–45 turret shots and killed nothing. The carrier fell within a few seconds of when it fell with an idle gunner.
- This carries R2-N2 forward: whether a crew can hold the carrier is `0117` question 11 and the human check.

### Round-2 findings: status

| Round 2 | Status at `65975c2f` | Evidence |
|---|---|---|
| **R2-B1**, bots fly into the crewed carrier | **Closed.** 0 `OBJECT` deaths in 47 matches played until the carrier broke up (26–43 s), well past 9.6 s. The one contact with the hull came while a bot chased a drone: R3-N1 | probe; `CrewedMotherShipBotsTest`; plant 4 |
| **R2-B2**, the room rule makes walls sticky | **Closed for the field's edges and for walls along x or y.** Every heading I flagged now slides at 25·cos(lean). Every corner, 24.5° among them, is entered and left. **Not closed for slanted faces or bodies: R3-B1** | probe; the two new tests; plant 1 |
| R2-N1, side thrusters escape the acceleration bound | **Closed.** Force over mass ≤ 1 000 e/s², `settle` ≤ 10 s, in format 6 by name | `ShipBoundsFormatTest`; plant 5 |
| R2-N2, the crew cannot answer the bots | open (Notering), now R3-N2 | probe |
| Round 1 B1–B3, N1, N3 | still closed or decided, as in round 2 | tests green |
| Round 1 N2, N4 | not taken up (Notering) | – |

The older test's tolerance, relaxed from 1e-9 to 1e-3 e over 5 s, is a justified change, not a weakened check. The ship does creep along the edge, at 1.09e-6 e/s, from the float heading, as its comment says. The new bound is about 180 times what it does; 1e-4 would hold too.

### What I could not judge, round 3

- How the slide feels at the helm. That includes whether the wander of up to 14 e off a slanted face, at a lean of 1°–2°, is noticeable. It is the W9b human check.
- Whether the reversals I counted under random helm (1 561–9 914 in 15 minutes) are all as small as the ones I broke down at the box's corner (each under 0.0003 e). I only diagnosed the corner.
- Missiles and the computer's turrets against a crewed carrier, the soak, and the slow series. I did not run them.
- Whether a bot's shot origins at 186 e (Gry and Frej, seed 1, medium) would break the test's 190 e floor. The test measures from the ship's centre, and I measured from the shot's origin.

## Round 4

Reviewed: `e0312b79` (detached), with `f692d493` before it: the gate fixes after round 3, read with `git diff 9b09345a f692d493` and `git diff f692d493 e0312b79`, and the addendum "Third round" in `0117`.

### Verdict, round 4

**No Hinder, no Brist. R3-B1 is closed. R3-N1 is closed for crewed mother ships. `drawsApart` holds the acceleration bound, the speed cap, the field, the walls, the planet and determinism in every run I made. Three Noteringar, two of them new.**

- **R3-B1 is closed.** Along slanted faces at 60°, 45°, 30° and 10°, leaning 1°–60°, both ways, the carrier slides at 96–100 % of 25·cos(lean). The figures are the same at every face angle. Round Moderskeppen's planet it now goes 1 023–1 316 e in 60 s southward. In round 3 it went 1.7–13 e.
- **`drawsApart` is sound as physics.**
  - The velocity change is clipped to `accel·DT`, measured from the velocity the carrier had. The target lies inside the top-speed circle, so the new speed can never pass 25 e/s.
  - The step is taken only if `fits` and the room rule allow it. `fits` checks the field, the walls, the bodies where they will be after the step, and every anchored object, including the parts of a third mother ship.
  - The derived touch distance, 0.4154 e for the game's carrier, is an upper bound on how far any part moves in one step. So every part of another mother ship that refused the step is counted.
  - It oscillates only while a helm presses into the other carrier, and then by at most 0.14 e.
- **R3-N1 is closed for crewed mother ships.** Over 20 matches with both carriers crewed, contacts fell from 51 to 1 and `OBJECT` deaths from 27 to 1. This is the same as `0117`'s table. For the carrier a bot attacks, the check now reads the carrier as it stands this step, not the copy `partOf` kept from when the bot chose. That too changes only matches with a crew. The bots still do not see a mother ship no one crews. In the human check's own setup, that is Östra: R4-N1.
- **The sums hold.** The lab gave `0x1e14f245d0ef8b0a` in two runs with `--rerun-tasks`, with 103 of 103 rows and 6 of 6 reference values. The reports are the same apart from the step-time lines. The uncrewed mother ship's `0x3f354362c124d271` and `MatchDeterminismTest` pass, and neither test was edited in `9b09345a..e0312b79`. Every probe run twice gave the same hash.

### How it was checked, round 4

- **Read.**
  - `MotherShips.move` (`MotherShips.java:588–610`), `drawsApart` (`:647–700`), `slides` (`:713`), `allows` (`:770`), `tryStep`, `fits`, `clear`, `reach`, `roomToTurn`, `lose`.
  - `DuelBot.awayFromCrash` (`DuelBot.java:1302–1312`).
  - The four new tests:
    - `CrewedMotherShipTest:698`, `:792` and `:817`;
    - `CrewedMotherShipBotsTest:259`.
  - The diff of the sum tests: none changed.
- **Run (in this worktree).**
  - `./gradlew labb` once from the cache, then `./gradlew labb --rerun-tasks` twice.
  - `:format:test :sim:test :ai:test --rerun --no-build-cache`: 178 / 656 / 96 tests, 0 failures, none skipped. No timed test failed under load.
  - I did not run `check`, the soak or the slow series.
- **Planted faults, each reverted.** I copied each file before planting and copied it back after. `git status` shows nothing of mine.
  1. `drawsApart` returns false at once. `twoCarriersAtTheHelmHeldSideOnByEachOtherGetApartByEitherHelmAlone` fails at "Västra turning right with throttle went 0.025 e".
  2. `drawsApart` without its `fits` check. `aCarrierPressedAgainstTheEdgeByTheOtherDrawsApartNoFartherThanTheEdge` fails at "Västra left the field at tick 6".
  3. `drawsApart`'s velocity change allowed to be `accel·DT·1e9`, so the carrier jumps to 25 e/s at once. **All 18 tests of `CrewedMotherShipTest` pass** (R4-N3).
  4. `SLIDE_STEPS = 0`, so only the axis tries remain. The slanted-face test fails at "along the slanted face, north-east, leaning 30.0: 189.7 e".
  5. Round 2's slide order: the turned tries run only when no axis try fits. The slanted-face test fails at "… 188.6 e". So R3-B1 is now held by a test.
  6. The bots' crash check limited to the mother ship whose part the bot attacks. `aBotKeepsOutOfTheWayOfEveryCrewedMotherShipNotOnlyTheOneItAttacks` fails at "seed 3: … [5: Östra.aktertorn-babord]".
- **Probes.** I wrote two throwaway test classes, ran them and deleted them.
  - `sim`: `R4DrawApartProbeTest`, on Moderskeppen's field and planet with the game's two carriers.
    - Each step, by my own geometry, it checked:
      - the least gap between the two carriers' standing parts;
      - every part's gap to the edge and to the planet;
      - each carrier's speed, and how much its speed grew in the step;
      - steps whose velocity change exceeded `a·DT`;
      - how often the gap turned while it was under 1 e, and by how much;
      - the longest spell in which a helm asking for a turn, throttle or a new heading neither moved nor turned.
    - Cases:
      - A: the review's held pose, side on. Each helm alone, the other idle, for 30 s, under 9 controls:
        - full right or full left, with throttle or without;
        - throttle alone;
        - point north without throttle;
        - point west or east with throttle;
        - point at the other carrier with throttle.
      - B: the held pose with both helms giving the same control.
      - C: head on from 2 000 e apart, offset 0, 50, 120 or 200 e. Both helms point at each other with throttle for 60 s; then Västra's alone.
      - D: Västra crewed against an uncrewed guard Östra at the held pose.
      - E: the edge pin of `0117` (R3-N2). Östra drives off after 5 s, under each of Västra's 9 controls.
      - F: random helms on both carriers for 10 minutes, seeds 1–6, from the held pose and from 500 e apart, each run twice.
      - Slanted faces: 4 face angles × leans of 1°, 10°, 30°, 60° × both ways, 30 s along the face. The planet: leans of 0°, 2°, 10°, 30°, 60°, north and south, 60 s.
  - `ai`: `R4BotsProbeTest`, Strid on Moderskeppen as `CrewedMotherShipBotsTest.bothCrewed` plays it, for 120 s, seeds 1–10:
    - with 6 and with 8 seats;
    - with both carriers crewed, and with Västra crewed alone (Östra the computer's, as in the human check);
    - once with this commit's `DuelBot`, and once with `f692d493`'s `DuelBot` swapped in, then restored.
    - It counted the bots' `Collided` with a carrier's part and their `Destroyed` by `OBJECT`. One match was run twice.

### Table, round 4

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: requirement rows / reference values | 103 of 103 / 6 of 6 | all | none |
| Lab: state sum after 120 s, two `--rerun-tasks` runs | `0x1e14f245d0ef8b0a` both; reports the same but for step times | `0x1e14f245d0ef8b0a` | none |
| Passage at half / full escape speed; moon gain; cannon hit; orbit at 2 radii | 80.05° / 38.00°; 66.17 e/s; 2.22 e/s; least 599.5 e | as round 3 | none, unchanged |
| Uncrewed mother ship's sum; `MatchDeterminismTest` | pass; the tests are unchanged since `9b09345a` | unchanged | none |
| Touch distance, game's carrier: (25 + 178·8°/s)·(1/120 s) | 0.4154 e. It bounds a part's move in one step, since speed ≤ 25 and turn ≤ 8°/s | ≥ any refused step | none |
| Speed growth per step, every probe run (A–F) | at most 0.066667 e/s, which is exactly `a·DT` = 8/120 | ≤ `a·DT` | none |
| Top speed, every probe run | at most 25.0000 e/s | ≤ 25 | none |
| Overlap of the carriers' parts, every probe run | least gap 0.000000 to 0.0015 e, never negative | ≥ 0 | none |
| Field's edge / planet, every probe run | least gap 0.000000 e / 0.0001 e, never negative | ≥ 0 | none |
| A: held pose, one helm, 9 controls × 2 helms | Every control but one moves its carrier 72–645 e, and every control that asks a turn turns it 44–180°. Östra driving straight into Västra presses against it: 0.9 e of path in 30 s, which is what that helm asks. Longest held spell 0.01 s | either helm alone gets out | none |
| A/B: pressing into the other | 58–2 678 turns of the gap within 1 e in 30 s. Each swing at most 0.14 e while pressing (0.018 e when driving straight in). Swings of up to 1.2 e come from draw apart, turn and touch again, which is progress | no build-up | none; R4-N2 for the feel |
| B: both helms at once, 9 controls | each ends 0.01–687 e apart or pressing as asked; never held more than 0.01 s | no lock | none |
| C: head on, both pressing, 4 offsets | they meet at up to 25 e/s each and stop; the gap stays ≥ 0; they press until the end | no pass-through | none |
| D: crewed against an uncrewed carrier | the same figures as A for Västra; `drawsApart` acts against any mother ship's parts | gets out | none |
| E: pinned against the north edge | in the field throughout (least gap 0.000000–0.00003 e). Once Östra drives off, Västra moves 24–58 e under each control | stays in the field and gets free | none |
| F: random helms, 12 runs × 10 min, twice each | the same hash twice in all 12; no overlap; longest held spell 0.02 s; speed ≤ 24.96 | deterministic, never held | none |
| Slanted faces 60°/45°/30°/10°, leaning 1°/10°/30°/60°, both ways, 30 s | 594–595 / 585–586 / 517–518 / 303–304 e. End speed 24.97–25.00 / 24.50–24.53 / 21.34–21.36 / 11.99–12.00, against 25 / 24.62 / 21.65 / 12.50 | 25·cos(lean) | ≤ 4 %; **R3-B1 closed** |
| Planet, leaning 0°–60°, 60 s | north 1 291–1 386 e, south 1 023–1 316 e (round 3: south 1.7–13 e) | rounds it both ways | none |
| Bots, both carriers crewed, 20 matches | `f692d493`: 51 contacts (48 with the bot's own team's carrier), 27 `OBJECT` deaths. Now: 1 contact (6 seats, seed 10, `Västra.framtorn-styrbord`), 1 `OBJECT` death | no crashes | **R3-N1 closed** |
| Bots, Västra crewed alone, 20 matches | `f692d493`: 68 contacts, 43 `OBJECT` deaths. Now: 1 contact with Västra; the rest are with Östra, among them one bot resting on its own Östra from 104 s to the end. 20 `OBJECT` deaths | – | R4-N1 |
| Bots, same match twice | the same hash `099ff1a848fcb379` | the same | none |

### Findings, round 4

#### R4-N1 — Notering: the bots still fly into the mother ship no one crews, which in the human check is Östra

- **What.** `awayFromCrash` skips a mother ship with neither helm nor gunner (`DuelBot.java:1306`). `0117` leaves this open on purpose: seeing it would move the soak and the balance series.
- **Measured.** I played 20 matches with Västra crewed alone, which is the human check's setup (`spelprov.md:230`).
  - Contacts with a carrier: 68 before this commit; now 1 with Västra and the rest with Östra.
  - `OBJECT` deaths: 43 before, 20 now.
  - In 6 seats, seed 4, bot 5 (Östra's team) lay against `Östra.styrbord5`, `motor` and `aktertorn-styrbord` from 104 s to the end of the 120 s, at two contacts a step, alive. Before the commit, that seed had no such rest.
- **Why it matters.**
  - The commit halves these deaths, but in the human check the other team's bots fly round their own uncrewed Östra.
  - A bot pressed against its own carrier for many seconds is something a person sees.
  - This is the telemetry review's R3-N1, which the human check is asked to watch for (`telemetri-grind.md`, question 2).
- **Left to the customer**, as `0117` says.

#### R4-N2 — Notering: `drawsApart` pushes the carrier sideways with engine force the helm did not ask for

- **What.** `drawsApart` runs whenever the move, the slide and the turn in place are all refused (`MotherShips.java:602–603`). The helm may have asked only a turn, with no throttle. It aims at the top speed straight away from the other carrier.
- **Measured.**
  - From the held pose, a turn with no throttle takes the carrier to 8.1–8.7 e/s sideways. It moves it 73–127 e in 30 s while it turns 158–172°.
  - With one helm pressing into the other carrier, the carrier shakes: up to 2 246 turns of the gap in 30 s, each under 0.14 e.
- **Why it matters.** It is within the acceleration bound, and it is what frees the two helms. Whether a sideways slip on a turn command, and a shake of a tenth of an e while pressing, read as natural is for the W9b human check. `0117` lists the slip under "Not checked".

#### R4-N3 — Notering: no test holds `drawsApart`'s acceleration bound, or that the sum is needed

- **What.**
  - With the velocity change uncapped (plant 3), the carrier jumps to 25 e/s in one step, and every test in `CrewedMotherShipTest` still passes.
  - `0117` notes that the nearest contact alone, in place of the sum, passes too.
- **Why it matters.** The code is right now; I measured the speed growth at exactly `a·DT` in every run. But a later change to the helm could break the bound unseen.
- **Suggested fix.** Assert, in the `apart` helper of the two new tests, that a carrier's speed never grows by more than `a·DT` in a step and never passes its top speed.

### Earlier findings: status

| Finding | Status at `e0312b79` | Evidence |
|---|---|---|
| **R3-B1**, slide sticks on slanted faces and round a body | **Closed.** 96–100 % of 25·cos(lean) at every face angle, and the planet rounded both ways | probe; `CrewedMotherShipTest:698`; plants 4 and 5 |
| R3-N1, a bot is blind to a crewed carrier it does not attack | **Closed for crewed mother ships**, 51 contacts → 1. Uncrewed ones: R4-N1 | probe; `CrewedMotherShipBotsTest:259`; plant 6 |
| Levels review R3-B2, two helms hold each other (checked as physics) | **Closed.** Either helm alone gets out under every control; never held more than 0.02 s in 10-minute random runs | probe A, B, F; plant 1 |
| Levels review R3-N2, pinned against the edge | stays in the field, and is freed when the other moves off | probe E; plant 2 |
| R3-N2, the carrier falls in about half a minute | open (Notering), for the human check | not run again |
| R2-B1, R2-B2, R2-N1 | still closed; tests green | tests |
| Round 1 N2, N4 | not taken up (Notering) | – |

### What I could not judge, round 4

- How the sideways step apart and the shake while pressing feel at the helm (R4-N2). That is the W9b human check.
- Locks other than two carriers side on and the edge pin, such as a part held between three others. I searched only by random helms near each other.
- The soak and the slow series. I did not run them. That they cannot move I took from reading: with no crew, the loop at `DuelBot.java:1302` skips every mother ship, as the old `partOf` test did, and `drawsApart` runs only at a crewed helm. The byte-for-byte claim in `0117` is the builder's.
- Missiles, the computer's turrets, and launched fighters flown by `Bots.computer` against a crewed carrier. My bot probe held the launched fighters still.

## Round 5

Reviewed: `ee12fb25` (detached), with the round's two code commits: `3bcb180f` (the speed bound held by a test) and `332fa502` (a carrier wedged at the planet gets away). Read with `git diff e0312b79 ee12fb25` and the addendum "Fourth round" in `0117`. `ee12fb25` itself changes only `spelprov.md`.

### Verdict, round 5

**No Hinder, no Brist. The step away from whatever holds a carrier is sound as physics in every run I made: the acceleration bound, the 25 e/s cap, no overlap, no push through anything, and determinism. The uncrewed and non-crew sums are untouched. R4-N3 is closed. Two Noteringar, both new; one of them is older than this commit.**

- **The step is bounded the same way as round 4's.**
  - The velocity change is clipped to `accel·DT` from the velocity the carrier had, toward a target on the top-speed circle, so the new speed cannot pass 25 e/s.
  - The step is taken only where `fits` and the room rule allow it. `drawsApart` reads the same things `clear` keeps parts from: the field's bounds, the walls, the bodies where they will be after the step, the ring of a body circling a still centre, and every anchored object. So it cannot step into anything `fits` knows about.
  - Measured in every probe run: speed growth at most 0.066667 e/s a step, exactly `a·DT`. Top speed at most 25.0000 e/s. The least gap from a part to the field, a wall, a body, an anchored object or the other carrier was 0.000000 e or more.
- **It frees what it was meant to free.**
  - Wedged across a corner, deep in a V notch, or between the planet and the idle other carrier: every turn of the helm, with throttle or without, frees it unless that turn drives it back into the wedge. The other way always frees it.
  - In 72 presses in the manner of `0117`, no carrier was held by all four turns. 25 were held by one or two turns, as `0117` reports (R4-N2 below).
- **The sums hold.**
  - The lab gave `0x1e14f245d0ef8b0a` in two `--rerun-tasks` runs, with 103 of 103 rows and 6 of 6 reference values. That is round 4's sum. The reports are the same but for the step-time lines.
  - The uncrewed mother ship's `0x3f354362c124d271`, `MatchDeterminismTest` and `CrewedMotherShipBotsTest` pass. No sum test and nothing in `ai` changed in `e0312b79..ee12fb25`.
  - Every probe I ran twice gave the same hash.
- **New:**
  - Within about 1° of head-on against a slanted wall, the step now makes the carrier shiver by 0.0006 e, where before it stood still (R5-N1).
  - A moon whose centre moves passes straight through a mother ship. That was the same before this commit (R5-N2).

### How it was checked, round 5

- **Read.**
  - `MotherShips.move` (`MotherShips.java:499–611`), `drawsApart` (`:653–712`), `addAway` (`:718`), `slides`, `allows`, `tryStep`, `fits`, `clear` (`:924`).
  - `Bodies.addAwayFromPath` (`Bodies.java:199–216`) against `inPathOf` (`:180`). `Walls.addAway` (`Walls.java:717–735`). `Edges.walls`, for how a wall-edged field gets its walls.
  - The three new tests and the changed `apart` helper in `CrewedMotherShipTest`, and `0117`'s fourth-round addendum.
- **Run (in this worktree).**
  - `./gradlew labb --rerun-tasks`, twice.
  - `:sim:test --tests CrewedMotherShipTest` and `:ai:test --tests MatchDeterminismTest --tests CrewedMotherShipBotsTest`, with `--rerun --no-build-cache`. 21, 2 and 4 tests, 0 failures.
  - I did not run `check`, the whole module suites, the soak or the slow series. The machine's load average was 34–54 throughout.
- **Planted fault, reverted.** I made `drawsApart`'s velocity change uncapped (`accel·DT·1e9`). Four tests of `CrewedMotherShipTest` fail, each on the speed bound. For example, `aCarrierWedgedAgainstThePlanetGetsAwayByItsHelmAlone` fails at "Östra's speed grew by 25.0 e/s at tick 0". In round 4 all 18 passed (R4-N3).
- **Comparison with the code before.** For the cases that looked new, I copied `e0312b79`'s `MotherShips.java` in, ran the same probes, and copied this commit's back. `Bodies` and `Walls` only gained methods, so the old file builds against them.
- **Probes.** I wrote three throwaway test classes in `sim`, ran them and deleted them. `git status` shows only this file.
  - Each step, by my own geometry, they checked:
    - every standing part's gap to the field, to every wall polygon (including the walls round a wall-edged field), to every body's disc, to an anchored object and to the other carrier;
    - speed, speed growth and the velocity change in a step;
    - velocity reversals;
    - the longest spell in which a helm asking for a turn neither moved nor turned.
  - Cases:
    - A, head-on presses for 60 s: the north edge, wall-edged and soft; an axis wall; a 45° wall; Moderskeppen's planet from the west and the south-west; an anchored object of the planet's size; a moon's ring from outside and from inside; a convex wall vertex.
    - B, corners, 0.01 e from both edges: a soft field, two walls, and a wall-edged field. 9 headings each, among them nose into the corner (45°) and the test's 135°. 6 controls each: the four turns, pointing at the middle, and pointing into the corner.
    - G, slanted faces at 10°, 30°, 45° and 60°, pressed at 0°, ±0.5°, ±1°, ±2°, ±2.9°, ±3.5° and ±10° from head-on. 30 s in, then 30 s measured.
    - H and I, a 50° V notch. The carrier was driven in nose first from three offsets and three headings, and placed deep in it with its parts 0.01 e from both faces, nose in and tail in. 6 controls.
    - C and L, lanes 186–300 e wide, against the carrier's beam of 184 e and length of 356 e. The lanes ran between a body and the field's edge (wall-edged and soft) or between two bodies. The carrier was driven in along the lane for 50 s, then given the four turns.
    - D and K, two carriers and Moderskeppen's planet.
      - D: 48 presses of my own.
      - K: 72 presses as in `0117`'s test, rotated to the planet's four sides, with Östra's port or starboard toward the planet, leaning 20°, 45° or 70° in, for 20, 40 or 60 s. Then Västra went idle and Östra's helm got each of its four turns.
      - Two of them traced for the shiver.
    - E, random helms on both carriers near the planet for 10 minutes, four seeds, from two starts, each run twice.
    - F, a moon circling a still point, passing a carrier pressed against its ring.
    - J, a moon circling a planet that itself circles, beside a carrier that was idle, turning or flying.

### Table, round 5

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: requirement rows / reference values | 103 of 103 / 6 of 6 | all | none |
| Lab: state sum after 120 s, two `--rerun-tasks` runs | `0x1e14f245d0ef8b0a` both; reports the same but for step times | `0x1e14f245d0ef8b0a` (round 4) | none |
| Passage at half / full escape speed; moon gain; standing moon; cannon hit; orbit at 2 radii | 80.05° / 38.00°; 66.17 e/s; 9.87e-07 e/s; 2.22 e/s; least 599.5 e | as round 4 | none, unchanged |
| Uncrewed mother ship's sum; `MatchDeterminismTest`; `CrewedMotherShipBotsTest` | pass; no sum test changed since `e0312b79` | unchanged | none |
| `drawsApart` uncapped (plant) | 4 of 21 tests fail on the speed bound | caught | none (R4-N3 closed) |
| Speed growth per step, every probe run | at most 0.066667 e/s | ≤ `a·DT` = 8/120 | none |
| Top speed, every probe run | at most 25.0000 e/s | ≤ 25 | none |
| Gap from a part to the field, walls, planet, anchored object, moon's disc (still centre), other carrier | least 0.000000 e, never negative, in A–I, K, L and E | ≥ 0 | none |
| A: head-on, edges and axis walls | stops; creeps at most 0.0005 e in the last 10 s; 0 reversals | stops | none |
| A: head-on, planet or anchored object | slides off round it, 101–122 e in the last 10 s; least gap 0.0003–0.001 e | no overlap | none |
| A/F: against a moon's ring as the moon passes | keeps 0.46–0.96 e from the moon's disc; slides along the ring; then turns free | no overlap | none |
| G: slanted face, lean 0°, −0.5°, −1° | moves 0.11–0.14 e in 30 s, as before; the motion across the face reverses 28–1 486 times, over at most 0.00056 e. At `e0312b79`: 0–4 times, over 0.00000 e | stands | **R5-N1** |
| G: lean +0.5° to ±10° | the same as at `e0312b79` to the last digit (5.2–117 e along the face) | unchanged | none |
| B: corners, 3 kinds × 9 headings × the four turns | each turn frees it: 48–402 e, turned 144–180°; least gap 0.0000–0.0008 e | gets out | none |
| B: pointing into the corner | turns into it and presses, as asked | presses | none |
| H/I: V notch, driven in or placed 0.01 e from both faces | each turn frees it: nose in 93–94 e, 70–72°; tail in 87–155 e, 74–180°. Pointing in presses, as asked | gets out | none |
| C/L: lanes 186–220 e wide | a turn with throttle one way leaves the lane (253–311 e, 180°). Turning round inside a lane narrower than the carrier's length is impossible by geometry. Where the turn jams, it stands still for the rest of the run (up to 26 s) and never overlaps. At `e0312b79` the same controls jammed, wobbling 0.15 e along its nose | no overlap; some way out | none |
| D: 48 presses of my own, then each of the four turns | none held | gets away | none |
| K: 72 presses as in `0117` | held by all four turns: 0. Held by one or two: 25 (24 at a 70° lean, both turns one way; 1 by one turn, still for 29 s). The other turn frees it: 49–259 e. `0117`: 0 and 28 of 144 | as `0117` says | R4-N2 |
| K: shiver while held | at most 0.05 e in 20 s; steps up to 0.00056 e; up to 1 200 reversals in 20 s | nothing a person sees | R4-N2 |
| E: random helms, 8 runs × 10 min, twice each | the same hash twice in all 8; least gap ≥ 0; longest hold while asking a turn 0.40 s | deterministic, never held | none |
| J: a moon of a circling planet passing the carrier | the moon's disc goes 79–90 e into the carrier, idle or at the helm. The same at `e0312b79` | no overlap | **R5-N2** (older) |

### Findings, round 5

#### R5-N1 — Notering: pressed within about 1° of head-on against a slanted wall, the carrier now shivers where it stood still

- **What.**
  - Within about 3° of head-on, none of the slide's turned tries, which go up to 87°, runs along the face. So the move, the slide and the turn in place all fail. `drawsApart` now finds the wall and steps away. The next tick the throttle takes the carrier back.
  - Against an edge or an axis wall this does not happen. There the axis try of `slides` takes a near-zero step along the face first (`MotherShips.java:739–750`).
- **Measured.**
  - At 0°, −0.5° and −1° from head-on, against faces at 10°, 30°, 45° and 60°, the motion across the face reverses 28 to 1 486 times in 30 s, over at most 0.00056 e. At `e0312b79` it reverses 0–4 times, over nothing.
  - Along the face it moves 0.11–0.14 e in 30 s, the same as before.
  - From +0.5° on, and from ±2° on, the runs are the same to the last digit as before.
  - The pin between the planet and the idle other carrier (R4-N2) shows the same kind of shiver: steps up to 0.00056 e, up to 1 200 reversals in 20 s.
- **Why it matters.**
  - It is a thousandth of an e, so no one should see it. The velocity the carrier reports flips between about ±0.07 e/s, and that reaches whatever reads the parts' velocity.
  - `spelprov.md` says "head on, it stops", and mentions a shiver only when pressing against the other carrier.
- **Suggested.** Nothing in the code. If the shiver is to go, `drawsApart` could skip a step back toward what the helm drives into. Whether the shiver shows on screen is for the W9b human check.

#### R5-N2 — Notering, older than this commit: a moon whose centre moves passes through a mother ship

- **What.**
  - `fits` and `drawsApart` treat a body that circles a still centre as its whole ring. Any other body, such as a moon of a planet that itself circles, they treat as its disc at the next step.
  - So a carrier never steps into such a moon, but nothing keeps the moon out of the carrier's way. The level check accepted a mother ship beside that moon's sweep.
- **Measured.** A planet circles (3000, 2000) at 1 200 e, and a moon of radius 60 circles it at 400 e. A carrier stands 1 560 e from the centre. The moon's disc goes 79–90 e into the carrier's parts:
  - idle;
  - turning without throttle (still for 2.7 s while the moon passes);
  - turning with throttle.

  With `e0312b79`'s `MotherShips` the figures are the same to the digit.
- **Why it matters.**
  - No shipped level has it. Moderskeppen and Belägringen each have one body, and it stands still.
  - A level made in the editor could have it. The moon would then go through a carrier, crewed or not, as through nothing.
  - It is outside this commit, and I did not check what the moon does to the parts it passes.
- **Suggested.** Have the match's check refuse a mother ship within reach of the sweep of a body whose centre moves, or treat that sweep as a ring as well.

### Earlier findings: status

| Finding | Status at `ee12fb25` | Evidence |
|---|---|---|
| R4-N3, no test holds `drawsApart`'s acceleration bound | **Closed.** `apart` and `freed` assert the speed growth and the cap each step. The plant fails four tests. They bound the growth of the speed, not the change of the velocity. That is enough here: the step apart starts at or near rest, so an uncapped step shows as growth (25.0 e/s at tick 0; 20.0 e/s at tick 229 in the press test) | plant; tests green |
| Levels review R4-B1, a carrier wedged at the planet (checked as physics) | **Closed.** The placed wedges at the planet, a moon's ring, an anchored object, field and wall corners and a V notch are all freed by every turn that does not drive back in. No press in 72 left a carrier held by all four turns | probes B, I, K; `CrewedMotherShipTest`; plant |
| R4-N2, the sideways step and the shake | open (Notering). The step now acts against walls, edges and bodies too, and the shake reaches a slanted wall (R5-N1). Held one way between the planet and the idle other carrier: 25 of 72 presses | probes G, K |
| R4-N1, the bots fly into an uncrewed Östra | open, left to the customer. `ai` is unchanged; `spelprov.md` now asks about it | read |
| R3-N2, the carrier falls in about half a minute | open (Notering), for the human check | not run again |
| R3-B1, R2-B1, R2-B2, R2-N1 | still closed; tests green | tests |
| Round 1 N2, N4 | not taken up (Notering) | – |

### What I could not judge, round 5

- How the step away feels at the helm. That covers the sideways slip, the shiver, and finding the "other way" out of the planet pin. It is the W9b human check, part 6, which now asks about it.
- Doors, walls that wear, and lock shapes with three or more things that stand still. I tried two contacts and the lanes.
- The soak, the balance series and the slow series. I did not run them. That they cannot move I took from reading: `drawsApart` is reached only when `steered`, which needs a helm and a standing engine (`MotherShips.java:587`, `:603–605`). The uncrewed sum's test passes.
- What a moon passing through a carrier does to its parts (R5-N2).
