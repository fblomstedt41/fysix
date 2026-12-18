# Flight-lab judge, W9b part F: a mother ship flown by two (FX_R03.13)

Reviewed: commit `071c18a1` (detached), against its parent, with `docs/adr/0117`. Written in English, like the earlier W9b reports.

**Verdict.** The helm and the gunner work as the ADR describes for the cases I ran:

- The helm turns the ship at its class's rate, also when pointing, and takes the short way. The throttle asks a speed along the nose.
- The gunner's aim turns its turrets within their views. They fire only while the trigger is held and the barrel is on the aim.
- The crew's own ships stay out of play with their lives kept. Each crew member loses one life when the ship breaks up, and comes back after it.

The code is deterministic: `StrictMath`, arrays in a fixed order, no hash collections. The lab's state sum is unchanged at `0x1e14f245d0ef8b0a`, and every `krav` row is `uppfyllt`. A mother ship with no crew sums to the bit as before. I checked that against the parent commit, because the lab has no mother ship and cannot show it.

I found no **Hinder**. I found three **Brister**:

- **B1.** In Strid, losing a crewed mother ship gives the other team two points, one for each crew member. An uncrewed one gives none. The ADR's question 4 describes the present rule as something else.
- **B2.** In Strid, the gunner's kills score nothing. A team whose two people crew its mother ship can lose points by it but cannot win any.
- **B3.** Nine of the part's rules have no test that fails when the rule is removed. Among them are three things the ADR states outright: the helm loses control with the engine part, a pointing helm, and the wait before the crew come back.

## How it was checked

- **Code read.**
  - The whole diff in `sim`: `Crew`, `MatchSetup`, `MotherShipState`, and `MotherShips` (`crew`, `aboard`, `steer`, `fastestTurret`, the helm's branch of `move`, `breakUp`, `states`, `hash`).
  - `Turrets` (`command`, `bears`, `step`, `turn`), `Respawns`, `World` (the constructor's order, and `advance`), `LevelRules.crews`.
  - In context:
    - `Combat.fire`, `wreck` and `canHit`;
    - `TeamPlay` (the constructor's `ENDLESS`, `kills`, `drops`), `Duel`, `Ships.inMatch`, `Race`'s constructor and `step`;
    - every caller of `Respawns.comeBack`, and every place that sets `ships.destroyed` back to false.
  - In `client-core`: `Crews`, and the `withCrews` calls in `GameMatch` and `DuelRecording`. I read them only to see which matches are crewed.
- **Lab.** `./gradlew labb` at `071c18a1`, exit 0. 103 of 103 `krav` rows were `uppfyllt`.
- **Sim tests.** `./gradlew :sim:test --rerun` at `071c18a1`: 642 tests, 0 failures.
- **Probes.** I wrote throwaway tests in `sim/src/test/.../sim/`: `CrewProbeTest`, `CrewHashProbeTest`, `CrewProbeShips` and `CrewCheckProbeTest`.
  - They use the carrier of `CrewedMotherShipTest`, in places with a weak core (hull 10, no shield part) or a slower port turret.
  - For the hash comparison, I ran `CrewHashProbeTest` twice: once as committed, and once with `sim/src/main` checked out from `071c18a1~1`. Then I restored it with `git checkout 071c18a1 -- sim/src/main`.
- **Planted faults.** I made 22 changes to `MotherShips`, `Turrets`, `Respawns` and `LevelRules`, one at a time.
  - After each I ran `./gradlew :sim:test --tests '*CrewedMotherShipTest' :client-core:test --tests '*CrewedMotherShipGameTest'`. For one plant I ran the full `:sim:test` instead.
  - I cleared the test results before each run and read the failing test's name from them. Then I restored the file with `git checkout -- <file>`.
  - Three plants were first refused by Error Prone, a compile check, as constant conditions (`if (false && …)`). I redid them as conditions that are never true but not constant, and those results are the ones below.
- **Clean-up.** The probe files have been removed. `git status` in the review worktree is clean.

## Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: state sum after 120 s | 0x1e14f245d0ef8b0a | 0x1e14f245d0ef8b0a (`0117`) | none |
| Lab: `krav` rows | 103 of 103 `uppfyllt` | all | none |
| `:sim:test` | 642 run, 0 failed | 0 failed | none |
| Uncrewed mother ship (guard and hunt), three ships firing and turning by a fixed script, 2400 steps: state sum at the parent and at `071c18a1` | guard `d2c70ceb1a9c34e7` both; hunt `aa2f6124ef444111` both | equal | none. No test holds this (B3, P14). |
| Helm points at 90° from heading 0 with full throttle, class turn rate 8°/s, top speed 25 | largest turn in a step: 8.000°/s. Ends at heading 1.5707963705 (π/2 as a `float`, the input's type), speed 25.0 along the nose | at most 8°/s, then on the point | none |
| Helm then points at −90° + 0.001 rad (almost straight behind) | turns the short way, clockwise | the short way | none |
| Gunner turns right, with turrets of 90°/s and 30°/s | aim at −45.0° after 0.5 s | the fastest turret's rate (`0117`) | none. The 30°/s turret lags behind the aim, as the ADR says. |
| Duel, 1 life each, crew of team 1 on the ship; the core is blasted | crew lives 0 and 0; `MatchOver` winner team 0 at tick 437 | team 0 wins | none |
| **Strid**, enemy fighter (team 0) shoots the core (hull 10) of team 1's mother ship, uncrewed | scores [0, 0] | – | – |
| **Strid**, the same with crew (0, 1) aboard | **scores [2, 0]**: two `Destroyed` (slots 0 and 1, by 2, cause WAVE) and two `Scored` KILL for slot 2 | per `0117` question 4: "a life each, as now", not points | **B1** |
| **Strid**, the gunner points down and fires at an enemy fighter 300 e below, 1200 steps | enemy destroyed twice, `Destroyed.by = −1`; **scores [0, 0]** | – (the ADR is silent) | **B2** |
| Check: crew (0, 2, 2), with slot 2 on the wrong team | "one player at both the helm and the guns", then **"the player 2 is not on the mother ship's team 1" twice** | each problem once | N2 |
| Check: slot 1 at two mother ships | "crews[1]: the player 1 is aboard another mother ship" | named | none (but no test, B3) |
| Check: helm −7 | "crews[0]: no player's slot −7" | named | none |

### Planted faults

| Fault | Caught? |
|---|---|
| P1 A crew member's ship counts down and comes back while aboard (`Respawns.java:79`) | yes: both test classes |
| P2 Crew lose no life when the ship breaks up (`MotherShips.java:762`) | yes |
| P4 Crew lose a life when they board | yes |
| P10 A gunner's turret fires off its aim (no aim tolerance) | yes |
| P12 A gunner's turret fires without the trigger | yes |
| P16 No `Destroyed` for the crew | yes |
| P18 The gunner's pointing ignored | yes: both test classes |
| P19 The check accepts a crew member of the wrong team | yes |
| P20 The helm's turn reversed | yes: both test classes |
| **P3 The crew come back at once, with no wait** (`MotherShips.java:763-766`) | **no** |
| **P5 The helm steers with the engine part lost** (`MotherShips.java:485`, `standing(m, ENGINE) &&` dropped) | **no** |
| **P6 A pointing helm turns to the point at once, with no turn-rate limit** (`:489-495`) | **no** |
| **P7 A helm's pointing ignored** (`:326`) | **no** |
| **P8 Throttle as a push that keeps the speed when let go** (`:496`) | **no** |
| **P9 The aim turns at the slowest turret's rate** (`:352`) | **no** |
| **P11 A gunner's turret ignores the weapon's `maxLive`** (`Turrets.java:274`) | **no** |
| **P13 Crew and aim not in the state sum** (`MotherShips.java:1009`) | **no** |
| **P14 Crew summed in every match, crewed or not** (`:1009`, full `:sim:test`) | **no** |
| **P15 The check does not name a player aboard two ships** (`LevelRules.java:384`) | **no** |
| P17 Crew not put at the ship's centre on break-up (`MotherShips.java:767-768`) | no (minor) |

## Findings

### B1 — Brist: in Strid a crewed mother ship's loss gives the other team two points, and the ADR says otherwise

- **Where.**
  - `MotherShips.breakUp` (`MotherShips.java:757-770`) adds a `SimEvent.Destroyed` for each crew member, booked on the one who destroyed the core.
  - `TeamPlay.kills` (`TeamPlay.java:375-384`) gives a point for every `Destroyed` of a player booked on a player of another team.
  - In a team mode every ship has `ENDLESS` lives (`TeamPlay.java:42`, `:209-212`). So "loses a life" means nothing there, and the kill is what counts.
  - `0117`, question 4: "What should losing a crewed mother ship score: a life each, as now, or a point to the other team?"
- **Scenario (run).**
  - Setup: Strid, team 1 = slots 0 and 1 and the mother ship; team 0 = slot 2, a fighter 150 e under the core, holding fire.
  - Uncrewed: the core breaks at tick 28, and the scores stay [0, 0].
  - Crewed (0 at the helm, 1 at the guns): the core breaks at tick 28. Two `Destroyed` (slots 0 and 1, `by=2`, cause WAVE) and two `Scored` KILL for slot 2 follow. The scores become [2, 0].
- **Why it matters.**
  - Strid on Moderskeppen is the one match the game crews by itself.
  - There, the core of a crewed ship is worth two kills to whoever breaks it, bots included, while the other team's uncrewed one is worth nothing.
  - The ADR's question gives the customer a choice between "as now" and "a point to the other team". In fact the other team already gets two points. The customer would decide on a false picture.
- **Suggested fix.**
  - Decide the rule and state it in the ADR. Rewrite question 4 to describe what happens now.
  - Add a team-mode test: Strid, a crewed ship's core broken by a player of the other team, with the scores asserted.
  - The sim test of the break-up runs a Duel with `Command.Explode` (`by = −1`), so it cannot see this.

### B2 — Brist: in Strid the gunner's kills score nothing

- **Where.** A turret's shot carries the turret as owner (`Turrets.owner`, `Turrets.java:148-150`). A ship it destroys is told of with `by = −1`. `TeamPlay.kills` scores only `by >= 0` (`TeamPlay.java:379`). The helm has no weapon.
- **Scenario (run).** Strid, the same setup with crew (0, 1); the enemy fighter of slot 2 is 300 e below the ship. The gunner points down and holds fire for 1200 steps. The starboard turret destroys slot 2 twice (`Destroyed`, `by=-1`, cause SHOT). The scores stay [0, 0].
- **Why it matters.**
  - Together with B1, crewing is only a cost in Strid. The two people of a team cannot score while aboard, and their ship is a target worth two points.
  - On Moderskeppen people sit in seats 1 and 3, so in a match of two people against bots, the people's team cannot score at all until its mother ship is lost.
  - The requirement gives the second player the weapons. That the weapons' results do not count is a play rule nobody has chosen. The ADR does not mention it.
- **Suggested fix.**
  - Either credit a crewed turret's kill to the gunner's slot, which needs `by` to carry the gunner, or put the question to the customer in `0117`.
  - Either way, test it in Strid.

### B3 — Brist: nine of the part's rules have no test that fails when they are removed

Each plant below left `CrewedMotherShipTest` and `CrewedMotherShipGameTest` green (see the table above).

- **P5. "The mother ship's engine part must stand for the helm to steer"** (`0117`, Decision). No test breaks the engine of a crewed ship. Removing the check lets a helm fly a ship with no engine.
- **P6, P7. "A pointing player's direction is turned toward instead, as fast."**
  - Both tests steer the helm by turning. The game test's player 1 is on the keyboard.
  - Removing the pointing, or its rate limit, goes unseen. A pointing helm would then snap the 400-mass carrier round in one step.
  - My probe shows it right today (table).
- **P8. "Let go, the ship slows to a stop at its class's acceleration."** The test asserts only that the speed is less, two seconds after letting go, than when it let go. A throttle planted as a push that holds its speed still passes, because the velocity swinging onto the nose shortens it slightly.
- **P3. "Comes back in a ship of their own after the usual wait."** The test waits 600 steps and asserts that the crew came back. Coming back in the very next step passes too.
- **P9. "At the rate of the fastest turret."** Both turrets of the test's carrier turn at 90°/s.
- **P11.** A gunner's turret firing past its weapon's `maxLive`.
- **P13, P14. The state sum.**
  - The test that "a crew is in the sum" compares two runs whose turret headings differ too. So removing the crew from the sum passes (P13).
  - Nothing holds "only in a match that has one" (P14). The lab has no mother ship, so its unchanged sum says nothing about this. My probe shows it holds today.
- **P15.** The check's "is aboard another mother ship" has no case. The test level has one mother ship.

**Suggested fix.** Add cases for these to `CrewedMotherShipTest`:

- a crewed ship whose engine part is destroyed, with the helm still on full throttle;
- a pointing helm, with each step's turn asserted to be at most the rate;
- a let-go with the speed asserted step by step to fall by `ACCEL·DT`, to zero;
- a crew member still destroyed one step after the break-up, and back after `respawn.delay`;
- turrets of two rates;
- an uncrewed mother-ship match's sum, pinned as a number, so that P14 fails;
- the two-ship check.

### N1 — Not: the sim accepts crews in every mode, but only team modes are crewed and tried

- **Where.** `LevelRules.crews` (`LevelRules.java:355-396`) does not look at the mode. `Crews.of` in `client-core` crews only team modes, and the ADR lists "Crews in Waves, missions and the race modes" as not checked.
- **By reading, not run.**
  - In a race, a crew member never reaches a gate. They are out of play until the mother ship breaks up, and `Race.step` charges the respawn penalty on that `Destroyed`.
  - In a mission, the crew's `Destroyed` reaches `Mission`'s player-lost checks (`Mission.java:488`, `:1060`).
- **Suggested fix.** Either refuse crews outside the team modes and the duel in the check, with a message, or test each mode that may have them. The sim is an API, and the check is where `0117` says crews are refused.

### N2 — Not: one wrong-team player at both posts is named twice

`LevelRules.java:375-392`. With crew (0, 2, 2), where slot 2 is of the other team, the check gives "one player at both the helm and the guns" and then "the player 2 is not on the mother ship's team 1" twice (run). The loop checks the team for each post, and here both posts are the same slot.

### N3 — Not: `Turrets.bears` is unused

`Turrets.java:231-235` adds `bears(t, aim)`, and nothing calls it (grep over the repo). CLAUDE.md: "Inget i förväg".

### N4 — Not: the aim turns at the fastest turret's rate, lost turrets included

`MotherShips.fastestTurret` (`MotherShips.java:348-356`) walks the class's parts, not the ones standing. By reading: once the fastest turret is shot off, a turning gunner's aim still turns at its rate. The remaining turrets then lag further behind the aim. It is small, and it belongs with the ADR's question 3.

### N5 — Not: the crew's `Destroyed` says WAVE

`MotherShips.java:769`. The crew are told of as destroyed by a wave, at the ship's centre. Nothing in `sim` reads the cause for a player, but a client that shows or sounds a death by its cause will call it a wave. There is no cause for "went down with the mother ship". If the customer wants it told apart, this is where.

## Not checked

- What the crew see (camera, display lines, outline in the helm's colour, the aim line). The image and game reviews cover that. I read the client only to see which matches are crewed.
- How flying a mother ship by two feels, and whether the throttle and the one aim are right: the W9b human check.
- Crews in Waves, missions and races, beyond reading (N1).
- The other team's bots and missiles, which the ADR leaves to part H.
