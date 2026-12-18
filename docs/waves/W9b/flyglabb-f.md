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

## Round 2

Reviewed: commit `f02b093e` (detached), against round 1's `071c18a1` and part F's parent `ad56df15`, with the section "Reviews of part F" of `docs/adr/0117`.

**Verdict.** Every round-1 finding of mine is closed or answered:

- B1 and B2 are now the stated rule, with tests in Strid.
- B3's plants are all caught.
- N2 and N3 are fixed. N1, N4 and N5 are noted, as the ADR says.

The lab's sum is unchanged, and every `krav` row is met. A match with an uncrewed mother ship still sums to the bit as at the parent, in Duel and in Strid.

The new `Combat.slotOf` has one side effect that a player sees. A gunner's hits and kills now reach `MatchStats`, but their shots do not. The results and the profile therefore show a gunner with 0 shots fired and dozens of hits.

I found no **Hinder**, one **Brist** (R2-B1) and three **Noteringar**.

### How it was checked

- **Code read.**
  - The diff `071c18a1..f02b093e` in `sim`, `client-core` and the ADR.
  - Every use of a `by` that `slotOf` now feeds:
    - in `Combat`: `hurt`, `hurtFrom`, `wreck`/`destroy` → `Explosions.ship`, `hurtObject` → `MotherShips.absorb`, `setOff` → `Explosions.object`, `MotherShips.lose` → `breakUp`, and `explosions.blast`;
    - `Waves` (ships and objects);
    - `Feats.hit` (reads the shot's owner, not `by`).
  - Every reader of `SimEvent.Damaged.by()` / `Destroyed.by()` in the repo: `TeamPlay.kills`, `session` `MatchStats`, `ai` `RivalBot`, with `DuelBot.grudged`. `Mission` and `Race` read only `slot()`. `client-core` reads no `by`.
- **Lab.** `./gradlew labb` at `f02b093e`, exit 0. The state sum after 120 s is `0x1e14f245d0ef8b0a`, and 103 of 103 `krav` rows are `uppfyllt`.
- **Sim tests.** `./gradlew :sim:test --rerun`: 647 tests, 0 failures, 0 skipped.
- **Reference sum (run).** I ran a throwaway probe with the pinned test's exact scenario (Duel, hunt, 1200 steps), at `f02b093e` and with `sim/src/main` checked out from `ad56df15`. Both give `0x3f354362c124d271`, the pinned value.
  - The same probe over 2400 steps also gave equal sums at both commits for Duel/hunt `c275cda3580a5bdc`, Duel/guard `3febf625a8b35daf`, Strid/guard `bd517552c97a2c16` and Strid/hunt `241f99d85ee1fd9`.
  - So a mother ship without crews adds nothing to the sum in a team mode either. The pinned test covers Duel only.
- **Gunner's events (run).** In Strid, with crew (0, 1), the gunner pointed down and held fire for 30 s at the enemy fighter 300 e below, as in `inStridAShipTheGunnersTurretsDestroyScoresForTheGunnersTeam`. The run gave:
  - `Fired` with slot 1: **0**;
  - `TurretFired`: 150;
  - `Damaged` with cause SHOT and `by` 1: **58**;
  - `Destroyed` with `by` 1: 5;
  - scores [0, 5].
- **Planted faults.** I made 16 plants, one at a time, through a script. After each I cleared the test results, ran `:sim:test --tests '*CrewedMotherShipTest' :client-core:test --tests '*CrewedMotherShipGameTest'`, read the failing tests from the result files, and restored the file with `git checkout f02b093e -- <file>`. The plants are the ten that round 1 left uncaught (P3, P5–P9, P11, P13–P15, plus P17 as P24), P13 split into two (P13b), and four new ones (P21–P23, P25).
- **Clean-up.** The probe files are removed. `git status` in the review worktree is clean.

### Round-1 findings

| Round 1 | State at `f02b093e` | How I checked |
|---|---|---|
| B1: losing a crewed ship gives 2 points, and the ADR says otherwise | **Closed.** The rule is stated in the Decision, in `SimEvent.Destroyed`'s Javadoc and in question 4. `inStridBreakingUpACrewedMotherShipScoresAPointForEachOfItsCrew` asserts [2,0], [1,0] for a helm alone, and [0,0] uncrewed. | read; P22 caught |
| B2: the gunner's kills score nothing | **Closed.** `slotOf` books a crewed turret's shot on `gunnerOf(carrier)`. The test asserts `Destroyed.by == 1` and [0,1]. My probe: 5 kills, scores [0,5]. | run; P21 caught |
| B3: nine rules no test held | **Closed** for every plant of round 1 (table below). | plants |
| N1: crews accepted in every mode | Noted, unchanged. | read |
| N2: a wrong-team player at both posts named twice | **Closed.** Judged once, and the test asserts the two-line list. | P23 caught |
| N3: `Turrets.bears` unused | **Closed.** Removed, and no caller is left (grep). | read |
| N4: the aim's rate counts lost turrets | Noted, unchanged (`fastestTurret` walks the class's parts). | read |
| N5: the crew's `Destroyed` says WAVE | Noted, unchanged. Now documented in `SimEvent.Destroyed`. | read |

### Planted faults, round 2

| Fault | Caught by |
|---|---|
| P3 The crew come back after 1 step, not the respawn delay | `whenItIsDestroyed…ComeBackInShipsOfTheirOwn` |
| P5 The helm steers with the engine part lost | `theHelmPointsAtItsClasssRate…SteersNothingWithoutAnEngine` |
| P6 A pointing helm turns with no rate limit | the same |
| P7 A helm's pointing ignored | the same |
| P8 Throttle let go holds the speed (a push) | the same |
| P9 The aim turns at the slowest turret's rate | `oneAtTheHelmFliesIt…AimsAndFiresItsTurrets` (aim at t = 119) |
| P11 A gunner's turret ignores `maxLive` | `aGunnersTurretFiresNoMoreShotsAtOnceThanItsWeaponAllows` |
| P13 Helm and gunner not in the sum | `aCrewedMatchRunsToTheSameStateTwice` (posts swapped) |
| **P13b The aim alone not in the sum** (`MotherShips.java:1017` removed) | **no** (R2-N1) |
| P14 Crew summed in every match | `aMatchWithoutCrewsSumsAsBeforeThem` |
| P15 The check does not name a player aboard two ships | `theCheckNamesEachCrewItCannotSeat` |
| P21 `slotOf` books a crewed turret on no one, as before | `inStridAShipTheGunnersTurretsDestroyScores…` |
| P22 The crew's `Destroyed` booked on no one | `inStridBreakingUpACrewedMotherShip…` |
| P23 A player at both posts judged twice again | `theCheckNamesEachCrewItCannotSeat` |
| P24 (round 1's P17) Crew not put at the ship's centre | `whenItIsDestroyed…` |
| P25 A crew member with no lives left gets a respawn delay | no. This plant is equivalent: `Respawns.step` brings back only a ship with lives > 0. Not a finding. |

### Side effects of `slotOf`

These are by reading, except where a run is cited.

- **Self-hits: none possible.** The gunner's own ship is destroyed while aboard, so `canHit` and `hurt` skip it. `breakUp` sets `gunner[m] = NONE` (`MotherShips.java:777`), so a shot that lands after the break-up books on no one. `by == slot` cannot arise from a turret.
- **Kill credits.** `TeamPlay.kills` scores a crewed turret's kill for the gunner's team, as intended (run). A wreck's wave from such a kill (`Combat.java:924` → `Explosions.ship`) and the waves of a core broken by a gunner are booked on the gunner too. Its chain kills score for the gunner, as a fighter's do.
- **Mother-ship parts.** `MotherShips.absorb` (`MotherShips.java:435-439`) spares parts of the gunner's own team when `by` is the gunner. A crewed turret's blast, or the wreck wave of its kill, therefore no longer hurts its own or a teammate's mother ship. The same from an uncrewed ship still does (R2-N2).
- **Teammates.** `Waves` hurt any ship, whoever `by` is. With friendly fire off, a turret's direct shot does not hit its team (`canHit`, by the turret's team). Nothing changed here.
- **Missions, races.** They read `Destroyed.slot()` only, so they are not affected.
- **Bots.** `RivalBot` now holds a grudge against a gunner who shot it down. `DuelBot.grudged` falls back to the nearest enemy while that ship is destroyed, which it is while aboard. No stuck target.
- **Stats.** See R2-B1.

### R2-B1 — Brist: a gunner's results show hits but no shots

- **Where.**
  - `session` `MatchStats.accept` (`MatchStats.java:64-78`) counts `Fired.slot()` as shots, and `Damaged.by()` with cause SHOT as hits.
  - A turret's shot is told as `SimEvent.TurretFired` (`Turrets.java:280`), with a turret id and no slot. So the gunner's shots are never counted.
  - Since `f02b093e` their hits are: `Combat.slotOf`, `Combat.java:861`.
  - `GameFlow` shows both in the results table (`GameFlow.java:2472-2473`) and adds them to the profile (`GameFlow.java:1083-1084`), which `profile.stats2` shows as "shots, hits".
- **Scenario (run).** Strid, crew (0, 1). The gunner points at the enemy fighter and holds fire for 30 s. The events give 0 `Fired` for slot 1, 150 `TurretFired`, 58 SHOT `Damaged` by slot 1, and 5 kills. `MatchStats` would therefore show the gunner with 0 shots, 58 hits and 5 kills. That part is read, not run, because `MatchStats` sits in `session`.
- **Why it matters.**
  - This is the one match the game crews by itself.
  - Every crewed Strid shows a person with more hits than shots. The profile keeps that for good, so any later hit rate in a profile is skewed.
  - Before round 2 the gunner simply had nothing, which was consistent. The fix for B2 made it inconsistent.
- **Suggested fix.** Count a crewed turret's shot as the gunner's shot. One way is to give `TurretFired` the slot it books on, or emit `Fired` for it. The other is to keep turret hits out of `hits`. Test it in `session`, or in the game test, with a crewed Strid.

### R2-N1 — Not: the aim alone is not held in the sum

`MotherShips.java:1017` mixes the gunner's aim into the sum. Removing just that line (P13b) leaves all tests green.

- `aCrewedMatchRunsToTheSameStateTwice` catches the posts (P13).
- Its first half compares runs whose turret headings differ too, so the aim is not seen there.

The aim is state carried from step to step. A turning gunner adds to it, and while it lies outside every turret's view the barrels do not show it. A desync of the aim alone would then pass unseen until the aim came back into view.

Suggested test: the same match, with the gunner turning the aim in one run and holding still in the other, while the aim stays outside both turrets' views. The ship's state must be the same and the sums different.

### R2-N2 — Not: a crewed and an uncrewed ship's turrets differ toward their own team's mother-ship parts

- **By reading.** `absorb` spares a part when `by` is of its team (`MotherShips.java:437`).
  - A crewed turret's blast (an explosive turret weapon), or the wave of a ship it destroys, is booked on the gunner. It no longer hurts its own or a teammate's mother ship.
  - An uncrewed ship's turret books on −1, so the same still hurts it.
- **Why only a note.** Today's `enemy-carrier` turrets fire `spreader`, which has no blast. The wreck wave of a fighter killed near the ship is the one case in the shipped game. The new behaviour matches a fighter's, so it is arguably the right one.
- **Suggested fix.** If the customer wants one rule, say it in `0117`'s decision.

### R2-N3 — Not: a crewed turret's shot in flight when its ship breaks up scores for no one

- **By reading.** `breakUp` sets `gunner[m] = NONE` (`MotherShips.java:777`). A turret shot fired before the break-up that destroys a ship after it is booked on −1. That ship scores nothing in Strid and counts nothing in `MatchStats`.
- **Why only a note.** It is rare, it is the safe side (no self-credit after respawn), and a fighter's shot in flight still books on its slot after the fighter dies. If it should match that, the turret would need to remember its last gunner. Worth a line in `0117` if kept.

### Not checked

- `MatchStats` was read, not run (R2-B1). The event counts it would see were run.
- Explosive turret weapons on a crewed ship (R2-N2), beyond reading. No shipped class has one.
- Everything round 1 listed as not checked: what the crew see, the feel of flying by two, crews outside team modes and the duel, and the other team's bots and missiles.
