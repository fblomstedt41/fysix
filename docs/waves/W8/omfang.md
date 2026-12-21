# W8 Teams, modes and ships: scope

Written in English at the customer's request.

**Goal** (`docs/genomforandeplan.md`, W8 "Lag, lägen och skepp"): breadth, meaning more ways to play, more ships and more weapons. The plan's deliveries are:

- the modes Strid, Erövra flaggan, Samlarkamp, Boll and Håll zonen, with teams and bots;
- flags, crystals and balls as objects with mass;
- the ship classes Scout, Fighter, Bomber and Defender;
- the spreader, rocket, homing missile and laser, and the abilities jump and shield pulse;
- mother ships in parts, with a camera that zooms out for them;
- a local ranking list and a tournament;
- at least three levels for each team mode.

## What was built

| Part | Module | Commits | Decision |
|---|---|---|---|
| **Part A.** The four ship classes; the spreader, rocket, missile and laser; the jump and the shield pulse; the duel bot with all its kit; weapon format 4, ship format 4 and tuning format 8 | `format`, `sim`, `ai`, `client-core`, `lab` | `866fa1b`, `fb76a6c`, `8dd14da`, `210d077`, `c231fb5`, `d057491` | `docs/adr/0080` |
| **Part B.** The five team modes in the simulation; flags, balls, crystals, bases and zones to hold in level format 8; the team bots; the setup, display and recording of a team match; the editor's five tools; five mirrored levels, each for three team modes | `format`, `sim`, `ai`, `editor-core`, `client-core`, `assets` | merged in `8d6eec5` | `0081` |
| **Parts A and B joined.** One tuning format 8; class and team in a recording's slot; every class offered in every mode with players' choices (FX_R13.10) | all of A's and B's | `b8846c2`, `ead8dbb` | `0083` |
| **Part D.** The ranking list (Elo); the tournament, saved and resumed; named bots with a personality and a grudge; four new formats; `HomeFiles.delete` | `format`, `ai`, `client-core`, `desktop` | merged in `3570482`, then `66d3dca` | `0082`, `0085` |
| **Part C.** The mother ship in parts: ship format 5, the level's mother ships, its turrets, fighters and weak gravity; the camera that frames it; the editor's tool; the mission Belägringen; a lab scene | `format`, `sim`, `editor-core`, `client-core`, `lab`, `assets` | merged in `53392ea` | `0084` |
| **Part E.** Missions for one to four players together; a body's atmosphere, in the format, the simulation, the editor and a lab scene | `format`, `sim`, `editor-core`, `client-core`, `lab`, `assets` | merged in `32173c5` | `0086` |
| **The build.** `quick`'s fast tests run side by side, the timed ones last and alone; a body's escape-speed table made when first needed | `build-logic`, `sim`, `lab` | `4e73f61`, `001d653` | `0087` |
| **The gate's first fixes.** The interface documents and Javadoc follow parts C and E; a probe level's mother ships | `format`, `sim`, docs | `46a4392`, `a67ae68` | `0081`, addendum |
| **The requirement audits' clauses.** Tests for the jump, the shipped weapons, the hunt, the team objects, the bots' traits, the free places, the classes and the camera. A damaged recording refused. `collect.carry` taken only whole. The team bots' values moved to bots format 3. The second audit's five rule details | `format`, `sim`, `ai`, `client-core`, `lab` | `4b66b69`, `6840bea`, `40ff690`, `fc640e9`, `26794f0`, `028fc5e`, `eda0814`, `7b68419`, `ba2dd29`, `521e02b` | `0088` and its addendum |
| **The image review's fixes.** What is on a ship drawn over the effects. The shared camera frames what matters clear of the displays and the radar. W8's editor and menu images | `client-core`, `client-gdx` (the render probe), `assets` (the editor's help) | merged in `f597d3a` | `0089` |
| **W8's reference images**, approved by the image review in rounds 2 to 4: 20 new, 7 replaced. A missing reference now fails the render test | `client-gdx` | `9d6a873` (golden), `f7ac6c5` | `0089` |
| **The flight lab judge's fixes.** No shield pulse in a zone that forbids firing. A ship stranded on an empty tank in a team mode is brought back. A ship brought back dry in a race, the Waves or a team mode is not swept along the way home and forgets its passages. No taking through a wall. The Scout's engine. A lab scene for the jump, the pulse and a mother ship's pull | `format`, `sim`, `lab`, `ai` (tests) | merged in `dd13bf0`; `e978efa`, `a8c1520`, `be38afd` | `0090` and its addenda |
| **The level and mission review's fixes.** In a mission a ship's load is lost with it. Belägringen's order of parts, its text after the engine, and its planet taken away. Snålskjuts' top-up. The team levels' descriptions. A team's win reads "Röda laget" | `sim`, `client-core`, `assets` | merged in `2ef238b`; `32a54f4` | `0091` |
| **The telemetry review's fixes.** The proofs fly the game's bots. The bot's afterburner, bombs and fuel. The keep-away moved into the attack. The bots hold a zone that goes round a moon. A touch on a surface for the ball and a flag. A flag's carrier dodges. Bots format 4. The soak plays W8 | `format`, `ai`, `assets` | merged in `8d1a7ce`; `d4fbe8f`, `82402c1` | `0092` and its addenda |
| **The class balance against the game's neutral pilot.** Hull and shield of the Scout, the Bomber and the Defender | `ai` (tests), `assets` | merged in `cf3bc71` | `0093` |
| **A gamepad drives every action** | `client-core`, `client-gdx` | merged in `e7b8ff6` | `0095` |
| **The levels review's second round.** Belägringen's texts follow what is knocked out. Each team mode offers its own limits of points | `client-core`, `assets` | merged in `f298626` | `0094` |
| **Bots contest a zone; the team seats dealt by a team order.** Personalities format 2 | `format`, `ai`, `client-core`, `assets` | merged in `16a0993` | `0096` |
| **The architecture review's third round.** `slowTest` and `timedTest` stop after a time limit and get the fast tests' heap and collector. A test holds `granssnitt.md`'s format versions to the code | `build-logic`, `format`, `ai`, `client-core` | `60634db`, merged in `f9744ea` | `0087` and `0096`, addenda |
| **The full check's finding.** A goal to collect fails when too few pickups are left | `sim`, `format` (Javadoc) | `aa0eaa5` | `0097` |

What the gate freezes is in `0098`.

**Requirements closed in W8 that belong to earlier waves:**
- **FX_R09.01.03:** missions for two to four players (`0086`).
- **FX_R07.13:** its last part, flags and balls put back (`0081`).

## Reviews during the wave

**Parts A and B.** Their merge was reviewed independently at `b8846c2`:
- for the architecture (`arkitektur-merge.md`);
- for FX_R13.10, which the merge set to done (`kravrevision-merge.md`).

`0083` took in their findings and lists what it left for the wave.

**Parts C, D and E, and the build change.** None had a review of its own before the gate:
- `0082`, `0084`, `0085` and `0086` record the checks their builders ran, not reviews;
- `0087` says that `arkitekturvakt` and `flyglabb-domare` were not run, at the request of the one who asked for the change.

The gate's first round of reviews went over all of it at `a67ae68`. Its later rounds went over the fixes; the architecture review's fourth round (`docs/waves/W8/arkitektur-runda-4.md`) checked the four commits after its third round and the freeze note `0098`. The gate's own reviews, in up to four rounds, are listed in `grindrapport.md`.

## What is larger than the wave

W8 has 40 requirements:
- 30 are `klar`;
- 2 are `pågår`: FX_R07.03 and FX_R09.01;
- 8 are `planerad`: all of priority Kan, and none of them is among the plan's W8 deliveries.

**Of the eight planned:**
- Two have reasons: FX_R03.13 (`0084`) and FX_R06.12 (`0080`, `0086`).
- For three, `0080` says only "not this part's": FX_R03.14, FX_R06.11 and FX_R11.20.
- For two, `0081` says only "not this part": FX_R07.03.15 (wormholes) and FX_R07.07 (destructible terrain).
- No W8 note names FX_R12.05.
- No test cites any of the eight.

The requirements audit (part A, note 8) asked that the gate report list for the customer six of them: FX_R03.13, FX_R03.14, FX_R06.11, FX_R06.12, FX_R07.03.15 and FX_R07.07. FX_R11.20 and FX_R12.05 belong on the same list.

| Requirement | Prio, status | Built in W8 | What remains | Comes |
|---|---|---|---|---|
| FX_R07.03 | Ska, `pågår` | The table's W8 objects: flags, ball and crystals (FX_R07.03.13), and the mother ship (FX_R07.03.17) | The wormhole (FX_R07.03.15, W8 Kan, not built); decor (FX_R07.03.18, W9); rows of earlier waves still `pågår`: planet, wall, zone, pickup and start point (FX_R07.03.01, .05, .09, .11, .16) | Those rows' waves; W9 for decor |
| FX_R09.01 | Ska, `pågår` | The five team modes (FX_R09.01.05 to .09), and Mission for two to four (FX_R09.01.03) | The table's "Sandlåda, 1–4": the sandbox is the flight lab's, flown by one (FX_R09.13); the game's list of modes has none (`0086`, addendum) | The customer's answer: a sandbox for up to four in the game, or the row read as the lab's |
| FX_R03.13 | Kan, `planerad` | Nothing: the mother ship is moved by its behaviour, not flown | A slot that flies a mother ship, a helmsman's and a gunner's input, camera and display, and a setup (`0084`) | Not in the plan's deliveries; the customer's to place |
| FX_R03.14 | Kan, `planerad` | Nothing | Side engines whose force gives the ship a turn | Not in the plan's deliveries; no note gives a reason beyond "not this part's" (`0080`) |
| FX_R06.11 | Kan, `planerad` | Nothing | A shield by direction, each knocked out on its own | As FX_R03.14 |
| FX_R06.12 | Kan, `planerad` | Nothing | A rule set field, so rule set format 2; weapons set by the rule set over the class's; one hit's own path through the damage; a third rule set every check walks; bots for a laser-only match (`0080`, `0086`) | The customer's answer to `0086`'s question 7: a cheaper form, or later |
| FX_R07.03.15 | Kan, `planerad` | Nothing | Wormholes | Not in the plan's deliveries; no note gives a reason |
| FX_R07.07 | Kan, `planerad` | Nothing | Walls worn away by shots, explosions and ships. The customer's W1 answer 14 asked for walls that break from explosions and many shots (`docs/waves/W1/grindrapport.md`) | The customer's to place: their own answer weighs against its Kan |
| FX_R11.20 | Kan, `planerad` | Nothing: a mother ship's parts are edited in its ship file, not in the editor | An editor for ship shapes and classes | Not in the plan's deliveries; reason "not this part's" (`0080`) |
| FX_R12.05 | Kan, `planerad` | Nothing in W8 | Bots at the hardest level that use slings and curved shots | Not in the plan's deliveries; no W8 note names it. W6's play-test protocol expected W8 to build it (`docs/waves/W6/spelprov.md`, F8) |

### `klar` W8 requirements whose status rests on a reading open to the customer

Each of these has tests that pass. The reading the tests hold is the builder's, and the question stands in the note named.

| Requirement | The reading | Open in |
|---|---|---|
| FX_R03.04 | The plan's band of 35–65 % is held for the game's neutral pilot, Dag, alone. For the eight named personalities, 18 of 48 pairs lie outside it. The 25 % is read as the classes are flown, with each load. The Scout's acceleration is 316 e/s², against chapter 3's 280 | `0092`, D2; `0093`, questions 1 and 2; `0080`, question 1 and its addendum |
| FX_R03.12, FX_R12.08, FX_R07.03.17 | The core takes no damage while a shield generator stands. The hangar is a sixth kind of part. A turret with the spreader fires one shot. The carrier departs from chapter 3's mother-ship row in mass, acceleration, turn rate and its one shield | `0084`, questions 1, 2, 7 and 8 |
| FX_R08.04 | "Stridsavstånd" is a fixed 1,200 e from the mother ship's nearest part. "Five times longer" is its length against the ship's diameter | `0084`, question 4 |
| FX_R09.07 | A dropped flag is "återförd" by a touch of its own team, not carried home | `0081`, question 1 |
| FX_R09.01.05 | A ship lost to a wall, a body or its own shot costs its team nothing | `0081`, question 2 |
| FX_R09.01.07 | A ship carries at most three crystals. "Flest kristaller hemburna" is played to first-to-20 by default | `0081`, question 4; `0094`, question 1 |
| FX_R09.01.09 | Only a team alone in a zone scores. The bots go to contest the other team's zone | `0081`, question 3; `0092`, question 3; `0096` |
| FX_R09.09 | The free places fly medium bots in the fighter. The named bots are dealt to the teams by a team order. A bot that contests is counted as "filling" a place | `0081`; `0083`; `0096`; the requirements audit, round 4 |
| FX_R09.12 | Only Samlaren takes more than one player; the other eleven missions take one. "The player" means any of them. Each player has its own lives. Stars are judged on the players' sums against the limits times the players. Progress counts for the first seat. A loaded ship lost ends Samlaren for all | `0086`, questions 1 to 5; `0091`, question 1 |
| FX_R09.17 | The plan's 50 ± 5 % for each team is measured with the cannon-only `Bots.duel`, not the bots the game fields | `0081`, question 5; `0092` |
| FX_R12.09 | The race's bot is named but has no personality. A grudge lasts until it is avenged, within a match | `0082`, question 6; the requirements audit, part B, N4 |
| FX_R13.07 | Every tournament match is flown in the fighter, on one level, with the keys of the settings' players 1 and 2 | `0082`, questions 3 and 4 |
| FX_R13.10 | The equipment counts among "vapen". The free places and the tournament fly the fighter. A player's own level that a class cannot lift off is refused for that class | the requirements audit, round 2; `0083`; `0085` |
| FX_R13.11 | Elo, from 1000 and in steps of 32. A match against bots alone is not ranked | `0082`, questions 1 and 2 |
| FX_R06.04.11, FX_R06.04.12 | The jump stops short of a wall. The pulse needs any shield, is withheld in a zone that forbids firing, and pushes through walls as every pressure wave does | `0080`, questions 5 and 6; `0090`, B1 and N9 |
| FX_R04.30 | The air's drag is the same at every height of the shell | `0086`, question 6 |

## What a test cannot tell

**The plan's human check:** four people play every mode. Nobody has done so yet. These are its questions:

- **The modes:**
  - Whether the five team modes are fun.
  - Whether the bots are worthy opponents and teammates in them: the cautious ones as characters, a bot that leaves to contest a zone, and the default team for one person, which leans to the person's side in Håll zonen among bots.
  - Whether a team can be told at a glance.
  - Whether captures, goals and shield pulses need a sound. They have none of their own, and nor does the jump.
- **The classes:**
  - Whether each class feels different and is worth choosing.
  - Whether the Scout with its stronger engine is too strong.
  - Whether the classes are fair between people. Every balance figure is between bots.
- **The weapons:** whether the spreader, the missile and the laser are fun, and whether a person can lead a missile round a planet.
- **The mother ship and its camera:**
  - Whether the mother ship feels large and slow, and whether the zoom out before it helps or jolts.
  - Whether Belägringen is fair and understood, its `för tidigt` among them.
- **The shared camera:** whether its zoom out, and its raised picture in a team mode, read as help.
- **A ship brought back on an empty tank:** whether its return is understood. Nothing on the screen says why.
- **Missions together:** whether two to four people find a mission together fun, Samlaren's loss for all among it.
- **The air:** whether it reads as air.
- **The ranking and the tournament:** whether the ranking means something to players, and whether a tournament of eight on one keyboard works.
- **Gamepads:**
  - Whether the gamepad layout works on real pads. Nobody pressed one; `0095` lists what to check.
  - Whether four people can play at one computer with the shipped settings, two on gamepads.

These are for the playtest (`spelprov.md`).
