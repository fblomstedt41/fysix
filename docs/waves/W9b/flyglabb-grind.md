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
