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
