# Flight-lab judge, W9b part A: side thrusters (FX_R03.14)

Reviewed: commit `6cf2b6bd` on `w9b` (`5bd2d566`), with `docs/adr/0112`. Written in English at the customer's request.

**Verdict.** The physics does what the ADR says, with two exceptions. The ADR says the turn is capped at the class's turn rate, but the pilot's turn and the thrusters' turn add up to twice that. And a landed ship burns fuel for side thrusters that do nothing. The rest is sound: the push goes through the speed limits, the tank and respawn work as they should, the lab's state sum is unchanged and the run is deterministic. Whether the scout's values feel right is for the W9b human check. The figures below suggest that a sustained push turns the ship more than "felt but does not take over".

## How it was checked

- I read `Ships.steer`, `turnBySideThrusters`, `sidePush`, `state` and `hash`, `World.advance` (the landed branch) and `moveShip`, `Abilities.use`, `brake` and `thrustShare`, `Respawns.place`, `Combat.wreck`, `Landing.landIfTouchingDownSoftly`, `GameView` (the exhaust), `DataChecks.sideThrusters` and `SideThrustersTest`.
- In a detached scratch worktree at `6cf2b6bd` I ran `./gradlew labb`, `:sim:test --tests '*SideThrusters*' --tests '*DeterminismTest*'` and `:ai:test --tests '*MatchDeterminism*'`. All passed.
- I also wrote a throwaway probe test there. It flies the shipped `scout.json` with the shipped `tuning.json`, the afterburner or the brake and a full load, in open space and landed on a floor. Afterwards I deleted the probe, checked that `git status` in the scratch tree was clean, and removed the worktree. All values in the table marked *measured* come from that probe.

## Table

| Point | Measured / computed | Expected | Deviation |
|---|---|---|---|
| Lab: requirements / reference values | 98 of 98 / 6 of 6 (measured) | 98/98, 6/6 | none |
| Lab: state sum after 120 s | 0x1e14f245d0ef8b0a (measured) | 0x1e14f245d0ef8b0a | none |
| Lab: checkpoints where two runs differ | 0 (measured) | 0 | none |
| Scout mass, full load (afterburner, 6 missiles, full tank) | 9.50 (measured) | – | – |
| Engine acceleration, full load / hull and tank only (6.8) | 226 / 316 e/s² | about 300 (ADR) | ADR figure is for a light ship |
| Sideways acceleration, full load / light | 68.4 / 95.6 e/s² (measured / computed) | about 90 (ADR) | ADR figure is for a light ship; ratio to engine 0.30 in both |
| Angular acceleration from the thrusters, full load / light | 5.47 / 7.65 rad/s² (313° / 438° per s²) | about 8 rad/s² (ADR) | 8 would need a mass of 6.5, less than hull plus full tank (6.8) |
| Time to reach the class rate (360°/s) while held, full load / light | 1.15 s / 0.82 s (computed) | – | – |
| Tap 0.05 s: nose turns in all / sideways speed | 0.6° / 3.4 e/s, moved 0.10 e (measured) | small | – |
| Tap 0.10 s | 2.3° / 6.8 e/s, 0.37 e (measured) | small | – |
| Tap 0.25 s | 14.1° / 17.1 e/s, 2.2 e (measured) | – | – |
| Tap 0.50 s | 56.3° / 33.5 e/s, 8.6 e (measured) | "does not take over" | see N1 |
| Held 1.0 s | 158° while held, 225° in all (measured) | – | see N1 |
| Settling after release, from full side spin | 61 steps (0.51 s) (measured) | 0.5 s (settle) | none |
| Pilot full left and thrusters left: largest turn rate | **720°/s** (measured) | class rate 360°/s (ADR: "never faster than the class's full turn rate") | **2×**, see B1 |
| Everything released after that: turn stops after | 0.51 s (measured) | FX_R02.01: 0.05 s for the pilot's key | by design (ADR); see N2 |
| Pilot full right against thrusters left, 2 s | net −189°, then 0°/s (measured) | the pilot can cancel the turn | none |
| Aim steering (gamepad) at 0° with thrusters held 2 s | nose stays 22.2° off the aim (measured) | – | see N3 |
| Aim steering, thrusters let go | back on aim in 61 steps, no overshoot (measured) | no overshoot | none |
| Landed, thrusters held 1 s: moves / turns / fuel | 0 e / 0° / **0.302 used** (measured) | no effect, no fuel | see B2 |
| Lift-off with gas and thrusters, 0.25 s | lifts off, nose turns 10° (measured) | lifts off by the engine | none |
| Brake and thrusters together 0.1 s: fuel | 0.1302 (measured) | (1 + 650/2150) × 0.1 = 0.1302 | none |
| Afterburner 0.5 s with and without thrusters: fuel | 10.000 and 10.000 (measured) | thrusters would add 0.151 | see N4 |
| Gas and thrusters for 20 s: top speed | 450 e/s (measured) | soft cap 450 | none |
| Same scripted 10 s scout run twice (gas, turn, brake, both sides) | same state sum (measured) | same | none |
| Respawn, coming back dry, team come-back | all go through `Respawns.place`, which zeroes `side` and `sideSpin` (read) | zeroed | none |
| Destroyed while thrusting | `side` and `sideSpin` stay until respawn; the client draws no exhaust for a destroyed ship (read) | – | harmless |

## Findings

### B1. Brist: the pilot's turn and the thrusters' turn add up to twice the class's turn rate

- **What:** `sideSpin` is capped at the class's turn rate (`sim/src/main/java/net/force2dev/fysix2/sim/internal/Ships.java:418`), and the pilot's `turnRate` is capped there too. Their sum is not capped: it is what turns the ship and what is reported (`Ships.java:426`, `Ships.java:501`). When the pilot steers fully left with the thrusters pushing left, the scout turns at 720°/s (measured).
- **Why it matters:** the turn rate is a balance value of each class. FX_R02.01 says the angular velocity reaches "skeppsklassens maxvärde". The ADR (`docs/adr/0112-w9b-part-a-side-thrusters.md:25`) and the test list (`:51`) say the turn "is never faster than the class's full turn rate". That is true only of the thrusters' share. A scout pilot who holds a side button for about a second gets twice the scout's turn rate, faster than every shipped class including the drone (420°/s). That is an edge in a duel, and no table of class values shows it.
- **Fix:** clamp the sum. In `turnBySideThrusters`, keep `sideSpin` within `[-most - turnRate[i], most - turnRate[i]]` as well as `[-most, most]`, so that `|turnRate + sideSpin| <= most`. Add a test that holds the turn key and the side button in the same direction. If the customer wants the doubled rate, say so in the ADR at line 25 and correct the test name at line 51 instead.

### B2. Brist: a landed ship burns fuel for side thrusters that do nothing

- **What:** `Abilities.use` burns fuel for the thrusters whenever `side[i] != 0` (`sim/src/main/java/net/force2dev/fysix2/sim/internal/Abilities.java:101-105`). It runs before the landed branch clears `side` (`sim/src/main/java/net/force2dev/fysix2/sim/internal/World.java:474-476`). A landed scout holding a side button stays still and does not turn, but uses 0.302 fuel a second (measured).
- **Why it matters:** the ADR says a landed ship's thrusters "do nothing". Here they drain the tank. A landed ship with an empty tank is "dry" (`World.java`, the `stillDry` loop), and a race, the Waves or a team mode then brings it back. A player resting on the d-pad or the O/P keys while landed loses fuel with no exhaust or other sign that anything is happening.
- **Fix:** do not set `side` for a landed ship that is not lifting off. For example, at the end of `Ships.steer` (`Ships.java:393-397`), set it only when `!landed(i) || thrust[i] > 0`. Alternatively, leave the side share out of the burn in `Abilities.use` while the ship is landed. Add a test: landed, side held, fuel unchanged.

### N1. Notering: a sustained push turns the scout far; the ADR's figures are for a light ship

- **What:** a tap of 0.1 s turns the nose 2° and gives 7 e/s sideways. That is sensible next to the engine and a 360°/s pilot turn. But to move the ship one hull width (10 e) sideways takes about half a second, and that turns it 56°. One second turns it 225° (measured, full load). The ADR's "about 90 e/s²" and "about 8 rad/s²" (`docs/adr/0112-w9b-part-a-side-thrusters.md:37`) hold for a scout with no load. The fullest scout gets 68 e/s² and 5.5 rad/s². A light scout turns about 40 % faster than a laden one.
- **Why it matters:** whether this "is felt but does not take over" is for the human check. As tuned, the thrusters are a weak strafe and a strong slow turn. A player who wants to dodge sideways while keeping the nose on target has to counter-steer from about 0.25 s onward.
- **Suggestion:** give the human check these figures. Write the laden values in the ADR. If the strafe is meant to come first, an `offset` of 0.3 to 0.5 gives a third to a half of the turn for the same push.

### N2. Notering: with the thrusters, a released turn stops in 0.5 s, not 0.05 s

- **What:** once all keys are released after a push, the ship keeps turning for up to `settle` = 0.5 s (measured 0.51 s). FX_R02.01 says the turn "upphör inom 0,05 s när tangenten släpps" and that there is "ingen rotationströghet som förval".
- **Why it matters:** the ADR explains the choice (line 27): the pilot's own key still stops within 0.05 s, and the stabiliser stops only the thrusters' turn. I read that as consistent with "som förval", because the turn appears only when the side buttons are used. But FX_R02.01 is `klar`, and the scout is a shipped class, so the customer should confirm this reading at the W9b human check.

### N3. Notering: with aim steering, the nose sits 22° off the aim while the thrusters are held

- **What:** the gamepad steers by aim (`InputMapper.java:536`). The aim controller in `Ships.steer` (`Ships.java:378-380`) asks for full turn rate only once the nose is 0.39 rad (22°) or more off the aim. While the thrusters are held long enough, `sideSpin` sits at the cap, so the nose rests 22° off the stick (measured). When they are released, it comes back to the aim in 0.5 s without overshoot (measured).
- **Why it matters:** a gamepad player who strafes with the d-pad for more than about a second shoots 22° off where the stick points. That may be an acceptable "side effect the pilot sees", but it differs from the keyboard, where the pilot can cancel the turn fully.
- **Suggestion:** leave it to the human check with a gamepad. If it is unwanted, the aim controller can aim for `target - sideSpin`.

### N4. Notering: the thrusters burn no fuel while the afterburner burns

- **What:** the engine's burn, and the thrusters' share added to it, run only when `burst == 0` (`Abilities.java:101`). The afterburner's own rate stands in for the engine's, but the side push still acts during the burst. A 0.5 s burst uses 10.000 fuel with or without the thrusters (measured). The thrusters alone would use 0.151 in that time.
- **Why it matters:** this is small (1.5 % of the burst's cost), but the side push is free for as long as the burst lasts.
- **Suggestion:** add the side share to the burn outside the `burst == 0` condition, or record in the ADR that the burst pays for it.

### N5. Notering: the point of action does not scale with a pickup's change of size

- **What:** `turnBySideThrusters` uses the scaled radius and mass for the inertia, but the unscaled `offset` (`Ships.java:416-417`). A ship shrunk to a fraction `s` turns `1/(massFactor·s²)` times as fast, instead of `1/(massFactor·s)`. Below `s = offset / radius` (0.2 for the scout), the point of action lies outside the hull. `DataChecks` (`format/.../DataChecks.java:117-120`) checks the offset only against the unscaled radius.
- **Why it matters:** no shipped pickup changes size (all have size 1), so nothing changes today. A level with a shrink pickup would get a scout that spins four times as fast at half size.
- **Suggestion:** multiply `offset` by `sizeFactor[i]` in `turnBySideThrusters`.

### N6. Notering: touching down and being seen do not count the side thrusters

- **What:** `Landing.landIfTouchingDownSoftly` refuses to land a ship only for engine thrust (`sim/src/main/java/net/force2dev/fysix2/sim/internal/Landing.java:92`). A ship pushing sideways at touchdown lands, and the push is dropped in the next step. A mission guard sees a ship at its engine range only for the engine or the burst (`Mission.java:937`), not for side exhaust.
- **Why it matters:** both are defensible readings, but neither is written down in the ADR.
- **Suggestion:** one sentence each in 0112.

## Not checked

- How the thrusters feel to fly, whether the exhaust reads as a push, and the keys and the d-pad on real hardware. These are for the W9b human check, which no one has signed.
- A ship destroyed in the step it thrusts, and a pickup changing a scout's size or mass. I judged these by reading the code, not by running them.
- A scout landed on a moving or turning body with the thrusters held. I tested only a still floor.
- The state sum across operating systems. Only macOS was run.
- The format migration (`ShipV5ToV6`), the settings migration of the keys, and `Particles.emitSideExhaust`, beyond reading that the client draws no exhaust for a destroyed ship.
- `./gradlew check` and `soak`, which the instructions excluded.

## Round 2 (441bfe4e)

Reviewed: commit `441bfe4e` ("side thrusters answer the reviews of part A"), against my findings above and the "Reviews of part A" section of `docs/adr/0112`. The working tree of `w9b-a` holds uncommitted changes to `0112`, `SideThrustersTest` and two other review reports, made by someone else while I worked. I did not review them; everything below is about the commit.

**Verdict.** Both Brister are fixed, and so is every Notering that asked for a change in the code or the ADR. I measured each fix on the shipped scout. No hindrance. One new Brist: the new cap test does not cover the case the ADR says it covers, the thrusters' turn dying away. A mutation that leaves the turn uncapped while it dies away passes the test and turns the scout at 648°/s. Two new Noteringar.

### How it was checked

- I read the diff of `441bfe4e` in `Ships.steer`, `Ships.turnBySideThrusters`, `Ships.hash`, `Abilities.use`, `ShipState` and `0112`, and the new tests in `SideThrustersTest`.
- In detached scratch worktrees at `441bfe4e`, `6cf2b6bd` and `5bd2d566` I ran `./gradlew labb`, `:sim:test --tests '*SideThrusters*' --tests '*DeterminismTest*'` and `:ai:test --tests '*MatchDeterminism*'` at `441bfe4e`. All passed.
- I wrote a throwaway probe test (`sim`). It flies the shipped `scout.json` with the shipped `tuning.json`, `modern.json` and the scout's weapons, carrying the afterburner, six missiles and a full tank (mass 9.5). A second probe (`ai`) plays three matches for 60 s on `dubbelstjarnan` and prints the state sum, at all three commits.
- To check the tests, I mutated the production code at `441bfe4e`, one fault at a time, and ran `SideThrustersTest`. Each mutation put back one of the faults from the first round.
- Afterwards I removed the probes and the scratch worktrees and pruned them. I did not change any file in `w9b-a` except this report.

### Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: requirements / reference values / state sum | 98 of 98 / 6 of 6 / 0x1e14f245d0ef8b0a | unchanged | none |
| Pilot full left and thrusters left, 2 s: largest turn, reported and from heading per step | 360.0°/s / 360.0°/s | 360°/s | none (was 720) |
| Then thrusters let go, pilot still full left, 1 s | 360.0°/s at most, ends at 360 | 360 | none |
| Thrusters alone 1.5 s (spin at cap), then pilot full left the same way for 1 s while it dies away | 360.0°/s at most | 360 | none |
| Thrusters left at cap, pilot full right | whole turn 0°/s; once the thrusters are released, −360°/s | pilot can cancel | none |
| Random input for 3,000 segments (keyboard, half-turns, aim steering, either or both sides, 1–90 steps each, seed 42) | largest turn 360.0°/s, reported and from heading | ≤ 360 | none |
| Landed, side held 1 s: fuel / moved / turned / `side` | 0.0 / 0 e / 0° / 0 | 0 | none (was 0.302 fuel) |
| Landed, aim steering and side held 1 s | 0.0 fuel, nose stays at 90.000° | 0 | none |
| Lift-off with gas and side, 0.25 s | lifts off, nose turns 10.1° | lifts off by the engine | none |
| Afterburner 0.5 s without / with side held | 10.000 / 10.151 fuel | +0.151 (side alone 0.5 s: 0.151) | none (was +0) |
| Aim steering at 0°, side held 2 s | nose at most 0.022° off, 0.000° at the end | on the aim | none (was 22.2°) |
| Aim steering, side let go | stays within 0.05° of the aim, settles at rate 0 | no overshoot | none |
| Aim jumps 170° away while side pushes the other way | reached in 65 steps, largest turn 360°/s; after release, within 0.05° | ≤ 360, no swing | none |
| Angular acceleration at size 1 / size 0.5 (pickup, mass factor 1, mass 9.2) | 5.652 / 11.304 rad/s² | ratio 1/s = 2 | none (was 4) |
| State sum, 60 s, 2 scouts + 2 fighters (bots, BATTLE) | 0x4adb245ab2b2a346 at `5bd2d566` and at `441bfe4e`; 0xba4809c4d0e3a306 at `6cf2b6bd` | as before W9b | none |
| State sum, 60 s, a scripted scout (turn, gas, fire, afterburner, no side buttons) against a bot scout | 0x892657d89305f385 at `5bd2d566` and `441bfe4e`; 0xc6c9015b61b805 at `6cf2b6bd` | as before W9b | none |
| State sum, 60 s, scout, fighter, bomber, defender (bots) | 0xe6703a3c34a9d1bd at `5bd2d566` and `441bfe4e`; 0xc292e91e52b6f6fd at `6cf2b6bd` | as before W9b | none |
| Touchdown under aim steering with side spin (the most spin a soft landing allowed: side held 0.225 s before touchdown) | nose at most 1.1° off the aim, back within 0.5 s | – | negligible |
| Thrusters at cap, pilot taps the same way for 0.1 s with the thrusters still held | turn 360°/s during the tap, **16°/s** just after it, 1.14 s back to 360 | – | see N8 |

### Mutations against `SideThrustersTest`

| Fault put back | Test that fails |
|---|---|
| B1: the clamp on `sideSpin` alone, `[-most, most]` (the code at `6cf2b6bd`) | `thePilotsTurnAndTheThrustersTurnTogether…` |
| B1, half: the clamp on the whole turn only while a side is held, not while the turn dies away | **none**, see B3 |
| B2: `side` set for a landed ship | `aLandedShipsThrustersNeitherMoveItNorBurnFuel` |
| N4: the side share burnt only outside a burst | `theThrustersBurnTheirShareInAnAfterburnerBurstToo` |
| N3: aim target without `- sideSpin` | `withAimSteeringTheNoseStaysOnTheAimWhileTheThrustersPush` |
| N5: `offset` without `sizeFactor` | none (the ADR says so under "Not checked") |
| State sum: `side` and `sideSpin` summed for every class with thrusters (the code at `6cf2b6bd`) | none in `SideThrustersTest`; no reference sum in the repository includes a scout |

### Verdicts on the first round

- **B1, fixed.** `Ships.java:430-432` keeps `sideSpin` within `[-most - turnRate, most - turnRate]` as well as `[-most, most]`. The whole turn reached 360°/s and never more, in every case I tried, including 3,000 random segments. Aim steering can now ask the pilot's own `turnRate` for up to twice the class's rate, since its target is `wanted - sideSpin` (`Ships.java:382`). The clamp still keeps the whole turn at the class's rate for any `|turnRate| <= 2·most`, which is as far as `target` reaches, and nothing outside `Ships` reads the pilot's share alone (only `hash` and the sum in `state`). The test catches the old fault, but only while the side is held: see B3.
- **B2, fixed.** `Ships.java:396` sets `side` for a landed ship only when it gives gas. I measured no fuel burnt, no movement, no turn and `side` 0, with keys and with aim steering. Lift-off with gas and side works as before. The test catches the old fault.
- **N1, answered.** `0112` gives the laden figures (68 e/s², 5.5 rad/s²) and the tap and hold figures, and asks the customer about the scout's values (question 2).
- **N2, answered.** The reading is put to the customer as question 1 in `0112`. It is still open until the human check.
- **N3, fixed.** The nose stays within 0.022° of the aim while the thrusters push, and it comes back without overshoot when they stop. The test catches the old fault. The test is untagged, which I read as right, since FX_R03.14 does not ask for it.
- **N4, fixed.** The side share is burnt during a burst (+0.151 in 0.5 s, the side's own rate). The test catches the old fault.
- **N5, fixed.** The angular acceleration doubles at half size, as `1/s` says. No test, as `0112` says under "Not checked". See N9.
- **N6, answered.** `0112` has a paragraph, "Touching down and being seen", for both choices.
- **The state sum (the builder's own change, asked for by another review).** A match without side buttons sums as at `5bd2d566`, with scouts flown by bots, by a script and mixed with the other classes. At `6cf2b6bd` the same matches summed differently. The lab's sum is unchanged.

### New findings

#### B3. Brist: the new cap test does not reach the case where the thrusters' turn dies away

- **What:** `SideThrustersTest.thePilotsTurnAndTheThrustersTurnTogetherAreNeverFasterThanTheClassesTurnRate` holds the turn key and the side button together from the start. The pilot's turn reaches the class's rate within 0.05 s, so the clamp keeps `sideSpin` at 0 from then on. When the side is let go there is no turn left to die away, and the test's second half checks nothing new. The comment says the pilot "keeps turning while their turn dies away", and `0112` lists the test as "while they push or after". I changed the clamp to apply only while a side is held. The test passed, and the scout turned at 648°/s when the thrusters' turn was built up first and the pilot then turned the same way (measured; random input reached 618°/s).
- **Why it matters:** the code at `441bfe4e` is right (360°/s, measured). But the part of B1 that is new in this commit, the clamp while the turn dies away, has no test that would catch a regression. The ADR also says it has one.
- **Fix:** in the test, build the thrusters' turn first: hold the side alone until `turnRate` is at the class's rate, then hold the turn key the same way, with and without the side, and check the largest turn. Or correct the ADR's test line.

#### N7. Notering: no test pins that a match without side buttons sums as before W9b

- **What:** `Ships.hash` sums `side` and `sideSpin` only while either is not zero (`Ships.java:528`). I measured that this holds the pre-W9b sum in three scout matches. But the two reference sums in the repository (`DeterminismTest`, `MatchDeterminismTest`) fly fighters only, and putting back the code from `6cf2b6bd` fails no test.
- **Why it matters:** `0112` says "every recorded reference sum holds". That is true, but none of them would have noticed. The claim that a scout match sums as before W9b rests on my measurement alone.
- **Suggestion:** none needed if the customer accepts that. Otherwise, a small test that plays a scout match without side buttons with and without the `sideThrusters` field and compares the sums.

#### N8. Notering: a turn key tapped the same way removes the thrusters' turn for good

- **What:** the clamp does not just limit the whole turn. It cuts `sideSpin` itself, and the cut stays. Thrusters held left at full turn (360°/s), then the left turn key tapped for 0.1 s, side still held: the turn stays at 360°/s during the tap, falls to 16°/s right after it, and takes 1.14 s to build back up (measured). Turning against the thrusters does not do this: there the clamp's lower bound is 0, and `sideSpin` is kept.
- **Why it matters:** a pilot who taps the turn key the way the ship is already turning finds the ship turning less after the tap than before it. That fits FX_R02.01 (the pilot's key stops the turn when let go), and it may feel like the stabiliser at work. It may also feel like a stutter. It is something to fly at the human check.
- **Suggestion:** leave it to the human check. If it is unwanted, keep `sideSpin` unclamped by the pilot's share and clamp only the turn applied to the heading and reported: `applied = clamp(sideSpin, -most - turnRate, most - turnRate)`. That would bring back the first round's behaviour that the thrusters' turn comes back after the tap, at the class's rate.

#### N9. Notering: the size scaling has no test

- **What:** `offset * sizeFactor` (`Ships.java:421`) is right (measured, ×2 at half size). Taking it out fails no test. `0112` says so under "Not checked".
- **Why it matters:** no shipped pickup changes size, so nothing depends on it today.
- **Suggestion:** none beyond what the ADR says. A test would be one assertion in `PickupTest`'s style if a level ever ships a size pickup.

### Not checked in this round

- The uncommitted changes in the `w9b-a` worktree, including a new aim-steering test in `SideThrustersTest`.
- How any of this feels to fly, including N8. That is the W9b human check.
- Touchdown with the thrusters' turn at its cap. No soft landing I could make had more than about 70°/s of side spin, which moved the nose 1.1° off the aim. Estimated from the ramp, a touchdown at the cap would move it about 12° for a tenth of a second. This is computed, not measured.
- The state sum on other operating systems, `./gradlew check` and `soak`.
