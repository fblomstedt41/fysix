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
