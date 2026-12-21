# Flight-lab review: the tether, cargo and doors (W7)

Reviewer: `flyglabb-domare`, 2026-12-03, at commit `d68af2d`. Written in English at the customer's request.

What I judged: is the rope model sound and stable, do the shipped values (`tether.length` 80, `tether.stiffness` 800, `tether.damping` 0.3, `tether.breakForce` 8 000, `cargo.hull` 100) give a cargo that swings and drags the fighter believably with a fair breaking limit, and what is missing that a lab measurement should show. I compared against ADR 0068 (the cargo and tether addendum and the flight-lab addendum), FX_R04.24, `Tethers.java`, `Doors.java` and `assets/data/tuning.json`.

## In short

The rope model is sound and stable. It is semi-implicit, it pulls but never pushes, it damps only along the rope, and the impulses at its two ends are equal and opposite. Momentum is conserved to 1e-12. A bolas keeps its length, energy and angular momentum unchanged for ten minutes. The stiffness cap never comes into play at the shipped values, and it keeps even a cargo of mass 1e-6 stable.

Both things FX_R04.24 asks for hold:

- **It swings:** the period is 0.9 % from a pendulum's.
- **It drags the ship:** a laden ship reaches 13/18 of the speed of an empty one. Under a hovering ship, a swinging cargo moves the ship 38.6 e against an expected 38.5 e.

At normal thrust the breaking limit is fair. It never breaks when a ship lifts a cargo it can carry. A cargo of 5 breaks when snatched at about 230 e/s, a cargo of 20 at about 155 e/s. A towed fighter can tear loose by dashing past the ship that tows it.

I found **no Hinder**. I found **three Brist**:

1. The tether hooks through walls and closed doors, and "has" holds through a lock.
2. A ship landed beside an opening door is let go and lands again every step.
3. The heavy-cargo pick-up with the afterburner, which the ADR's choice of key rests on, is never measured. It breaks at 30 e of slack or more.

There are seven Noterings. One of them: a cargo with a radius over 14 e hangs inside the fighter's jet, which undoes the ADR's reason for the 80 e length.

## What I ran (checked) and what I did not

- **Checked:** I ran `./gradlew labb` twice in the worktree: 65 of 65 requirements met and 6 of 6 reference values within tolerance, both times. `build/labb/matvarden.csv` was the same in both runs except the three step-time rows.
- **Checked:** I ran my own probes in a copy made with `git archive HEAD` outside the repository (the scratchpad, `w7tether/repo`). They were a JUnit class in `lab` and one in `sim`, run against the public `Simulation` API with the shipped tuning, fighter, rules and weapons. The door probes use the test kit's tuning, which has the same tether values. To compile that throwaway code, `-Werror` was turned off in the copy. Nothing in the repository was changed apart from this report.
- **Read:** `Tethers.java`, `Doors.java`, `Jets.java`, the step order in `World.java`, `LooseCollisions.java`, `TetherScene.java`, `TetherTest`, `DoorTest`, ADR 0068, and the cargo checks in `LevelChecks.java`.
- **Not checked:** how the tether and cargo feel in the hand or look on screen, the tether's colours, and sound.

## Table 1: the standard checks (from `build/labb/rapport.md`)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Passage at the surface, half escape speed: turn | 80.05° | about 85° | −5.8 % (within the lab's 20 %) |
| Passage at the surface, full escape speed: turn | 38.00° | about 40° | −5.0 % |
| Largest gain behind a moon in orbit | 66.17 e/s | at most 2 × moon speed (240) | within |
| Stationary body, no sling bonus: speed out − speed in | 2.9e-7 / 1.9e-7 e/s; moon held still 9.9e-7 | 0 | none |
| Cannon hit on a fighter at rest | 2.22 e/s | a little over 2 e/s | as expected |
| Circular orbit at two radii, ten minutes | 599.5 to 600.5 e | 600 ± 5 % | ±0.08 % |
| Pull: strongest / at the edge of range | 80 and 250 (= surface); 0 at the edge | ≤ surface; 0 | none |
| The same run twice | 0 checkpoints differ; state sum `0xd2ca3de0dadcf84a` in both lab runs | equal | none |

## Table 2: the tether, cargo and doors

"Lab" means the shipped scene `TetherScene`; "probe" means my own run (outside the repository). Fighter mass 13 (loaded), engine 2 200, so 169 e/s² at full thrust.

| # | Point | Measured | Expected | Deviation |
|---|---|---|---|---|
| 1 | Stretch of a cargo of 5 hanging still, g 80 (lab) | 0.49999991 e | 5·80/800 = 0.5 | 0.0 % |
| 2 | Tension share hanging (lab) | 0.050 | 400/8 000 = 0.05 | 0.0 % |
| 3 | Swing period at 66.3° from a landed ship (lab) | 6.908 s | 6.849 s (80 e pendulum at that width) | +0.9 % |
| 4 | Laden / empty speed after 2 s of thrust (lab) | 0.7222 | 13/18 = 0.7222 | 0.0 % |
| 5 | Cargo of 5 swung from 60° under a **hovering** ship, 20 s (probe) | ship moves 38.57 e sideways; centre of mass moves 0.0000 e; swing still ±60° | 2·(5/18)·80·sin 60° = 38.49; 0 | +0.2 % |
| 6 | Momentum through a yank, zero g, 117 cases (probe) | change ≤ 9.2e-13 | 0 | none |
| 7 | Bolas, cargo of 5, ten minutes on a wrapping field, twice (probe) | length 80.502 e throughout; relative energy and angular momentum unchanged to all printed digits; state sum `0x29b9da8bf60ec97e` both times | conserved; equal | none |
| 8 | Bounce-back after a yank that holds (probe, 60 to 110 e/s) | 0.36 to 0.39 of the approach speed; 21 % of the energy lost | e^(−ζπ/√(1−ζ²)) = 0.37 | about 0 |
| 9 | Snatch speed that breaks the tether, ship coasting, slack 40 (probe) | cargo 5: 230 to 240 e/s; cargo 20: 150 to 160; a towed fighter: 170 to 180 | 229 / 155 / 171 (damped jerk, ζ 0.3, at the 14.5° the probe met) | within the 10 e/s step |
| 10 | Pick-up from the floor at full thrust, g 80, cargo 5/10/14, slack 1 to 68 e (probe) | no breaks; peak 0.13 to 0.77 of the limit | no break for what a fighter can lift (≤ 14.5) | – |
| 11 | Same pick-up with the **afterburner** pressed again as each burst ends (probe) | cargo 5: no breaks; 14: breaks at slack ≥ 50 e; 20, 30, 40: break at slack ≥ 30 e, hold at ≤ 10 e | not stated anywhere | see B3 |
| 12 | Greatest slack taken up at full thrust from rest, cargo straight behind, zero g (probe; lab 65 / 45) | with jet: cargo 5: 64 e, 10: 56, 20: 44; with `jet.range` 0: 5: ≥ 68, 10: ≥ 68, 20: 52 | lab's 65 and 45 | lab agrees; the jet takes 4 to 12 e or more off (N3) |
| 13 | Hovering at the share that holds ship plus cargo of 5, cargo hanging at 80 e, 5 s (probe) | cargo radius 6, 8, 14: ship sinks 3.2 e; radius 20: 94.9 e; radius 30: 261 e | no jet on the cargo | from radius 15 (N1) |
| 14 | Extreme masses hanging from a landed ship (probe) | 1e-6 to 0.05: stable, stretch g·dt² = 0.0056 (cap active); 1 and 50: stretch exactly weight/k; 72 and up: breaks when dropped from zero stretch | break at about 8 000/(1.37·80) = 73 | −1 % |
| 15 | Chain: ship A tows B, B tows C, 60 s of thrust bursts (probe) | no NaN; top speed 408 e/s; no breaks (one tether let go when C hit the field wall) | stable | – |
| 16 | Hooked across a wrapping edge, 2 s full thrust (probe) | held, no break, both ends at 244.4 e/s | pulls the short way round | – |
| 17 | Pull in one step on a snatch at speed, cargo 5 (probe) | 200 e/s: 1.06 × the limit, no break, view shows 0.83; 440 e/s: 2.25 × before it breaks; cargo thrown at 109 to 133 e/s | ADR: the stretch alone decides | N2 |
| 18 | Pendulum from a landed ship, released at 60°, ten minutes (probe) | widest 60.0° in the first 10 s, 50.9° in the last 10 s | slow loss from the stretching mode | plausible (N6) |
| 19 | Fast ship (full thrust) across or head-on into a door closing at 100, 1 000, 20 000 e/s, 546 runs (probe) | deepest overlap of a live ship −0.04 e (never inside) | ≤ 0 | none |
| 20 | Ship landed on the floor 0.5 e from a door's side while the door opens over 4 s (probe) | 476 `Landed` events; at 2 e: 0 | 0 | B2 |
| 21 | Hook across an open door, which then closes (probe) | still hooked; "has" fired; 5 s full thrust neither breaks nor frees it, the cargo rests against the door's face | – | B1 |
| 22 | Cargo 30 e behind a 10 e wall (probe) | hooked; full thrust away snaps the tether once the cargo hits the wall | – | B1, N5 |

## Findings

### B1 (Brist): the tether hooks through walls and closed doors

- **What:** `hook` looks only at distance (`Tethers.java:112-145`, lines 118 and 132) and never at what lies between. The rope does not meet walls either (`pull`, lines 190-233).
  - In the probe, a ship hooked a cargo 30 e beyond a wall 10 e thick (row 22).
  - It hooked a cargo across a door. The door then closed across the rope, which a closing door does not treat as in its way (`Doors.inTheWay`). After that the ship held the cargo through the closed door, and the mission condition "has c" kept firing (row 21).
  - The same goes for hooking another ship through a wall.
- **Why it matters:** this wave makes doors into locks (FX_R07.03.06) and gives a mission the condition "the player has the cargo" (FX_R10.04.17). A cargo behind a closed lock can be "had" without opening the lock, and a mission that hangs something on "has" can be short-circuited. A builder's only defence is to keep every cargo more than 80 e from any door or thin wall, and nothing in the level check tells them that.
- **Suggestion:** hook only with a clear line between the two centres. A sight query already exists for turrets and for the Unseen goal. The ADR should also say what a rope does at a wall (see N5).

### B2 (Brist): a ship landed beside an opening door lands again every step

- **What:** `Doors.letGo` (`Doors.java:167-175`) lets go every ship that is landed on any wall within its radius + 1 e of the door, on every step while the door opens. It does not check whether that ship rests on the door at all.
  - A ship landed on the floor 0.5 e from a door's side was let go, and landed again, 476 times while the door opened over 4 s (row 20).
  - At 2 e from the door it was left alone.
- **Why it matters:** each landing is a `SimEvent.Landed`. The mission trigger "landed" matches every such event (`Mission.java:843-849`, read from the code), so a repeating event on landing would fire about 120 times a second. The sound is protected by `LANDING_AGAIN` (`AudioDirector.java:178`), but the mission is not. The rule in ADR 0068 is "a ship landed **on or against** a door that opens lets go". A ship that stands on the floor next to the door is neither.
- **Suggestion:** let go only a ship whose support is the door, for example by remembering which wall a ship landed on, or by testing whether it still rests on a wall that is not the door.

### B3 (Brist): the heavy pick-up the ADR relies on is not measured, and it breaks with slack

- **What:** ADR 0068 gives the tether its own key so that "a ship can carry a cargo and still use its afterburner or brake, which a heavy cargo needs".
  - In g 80 a fighter lifts at most about 14.5 on its engine (2 200/80 − 13). Anything heavier needs the afterburner.
  - The lab measures only plain thrust. In the probe, a pick-up from the floor with the afterburner snapped the tether for cargo of 14 at 50 e of slack or more, and for cargo of 20, 30 and 40 at 30 e or more (row 11).
  - It held only when the slack was 10 e or less. Plain thrust never broke it (row 10).
- **Why it matters:** the natural move is to hover over a heavy crate, hook it and burn, and that snaps the rope. The technique that works is to take up the slack on the engine first, then burn. It is learnable, but nothing measures it, nothing says it, and it is the case the ADR names as the reason for the key.
- **Suggestion:** add the afterburner pick-up (and the slack it tolerates per mass) to `TetherScene`, and take the result to the play test as a question about feel. Then either accept it as skill, or soften the jerk (for example, a limit counted on the slack taken up, or a lower stiffness for heavy cargo).

### N1 (Notering): a cargo with a radius over 14 e hangs inside the jet

`Jets.change` measures the jet from the near side of an object (`Jets.java:118`, `near = d − radius`). A cargo hanging at 80 e under a fighter therefore reaches into the 60 e jet once its radius exceeds 80 − 60 − 6 = 14 e.

At the thrust that holds ship plus cargo, the probe's ship sank 3.2 e in 5 s with radius 14, 95 e with radius 20 and 261 e with radius 30 (row 13). Full thrust still climbs.

The level check bounds the radius only from below (`LevelChecks.java:281`), and the editor's sample is 8 e. ADR 0068 chose the length so that "a ship's own jet does not blow away the cargo hanging under it". For large crates that does not hold. Either say so, or bound the cargo radius.

### N2 (Notering): the pull can exceed the breaking limit for a step, and the view under-reads it

The break test counts only the stretch (`Tethers.java:210-215`). The damping term, `damping × apart` (line 220), adds to the pull without being counted.

- On a snatch at 200 e/s the rope pulled 1.06 × its limit in one step without breaking, while the view showed 0.83 (row 17).
- At 440 e/s it pulled 2.25 × before it broke, and threw the cargo at about 110 e/s.

This is what the ADR says ("the stretch alone"), and it is plausible in play. But the tether's colour (yellow from half, red near the break) follows the stretch only, so it reads low during a hard jerk.

### N3 (Notering): the lab's "greatest slack" includes the jet, and the ADR's "30 e" understates it

`TetherScene.breaks` places the cargo straight behind the ship, so for gaps under about 72 e the cargo sits in the jet, which blows it backwards.

- With `jet.range` set to 0, a cargo of 20 tolerated 52 e of slack instead of 44 (row 12).
- The lab's "65 e" for a cargo of 5 is the top of the range tried, not a limit found.
- The ADR's values paragraph says "a fighter can take up 30 e of slack … with a cargo of 5". Its own lab addendum says 65 e. Both are true, but the first reads as a limit.

The scene should name the measurement for what it is: thrust plus jet from straight behind.

### N4 (Notering): the lab shows the swing with a fixed pivot only

The requirement says "the cargo swings **and drags the ship**". The lab's swing hangs from a landed ship, which does not move. Its drag is a straight-line pull.

The coupled case holds: the ship moves 38.57 e against an expected 38.49 e, and the centre of mass stays put (row 5). It belongs in the lab, together with three other measurements: the breaking snatch speed per mass (row 9), conservation of momentum (row 6) and the ten-minute bolas (row 7). Those are what the play test will need, to judge whether the limit is fair.

### N5 (Notering): the rope ignores walls

The rope passes through walls (this is common in the genre). A cargo dragged round a corner catches on it, and a ship pulling away from a cargo held by a wall snaps the rope by its own jerk (row 22).

A landed ship is an anchor of any strength. It held hanging masses up to the breaking load without moving (row 14), and a landed towed ship holds the ship towing it. This follows from "a ship that stands landed is held by what it stands on" (FX_R04.27), but the ADR does not spell out what it means for a rope.

### N6 (Notering): slow loss of swing, and bounce on a jerk

- A pendulum released at 60° from a landed ship swings at 51° after ten minutes (row 18). Damping acts only along the rope, so this loss comes through the stretching mode. It is mild and plausible.
- A jerk that holds sends the cargo back at about 0.37 of the approach speed (row 8). That makes the rope a little springy rather than dead. This is for the play test.

### N7 (Notering): a towed ship cannot let go

Only the towing ship's key releases. A towed fighter pulling steadily away never breaks the tether (peak 0.23). Dashing past the ship that tows it breaks the tether in 1.4 s (probe). So there is a way out, and it is a skill. Whether being towed in a duel is fun is for the play test.

## Model soundness, item by item

| Asked | Verdict | Evidence |
|---|---|---|
| Semi-implicit | Yes | The pull uses the stretch and the relative speed at the start of the step and changes velocities before anything moves (`World.java:375`, `Tethers.java:221-231`). The bolas holds its length to 1e-3 e for ten minutes. |
| Stiffness capped by the lighter end | Yes, by the reduced mass (≤ the lighter) | `Tethers.java:206`. It binds only below a reduced mass of 800·dt² = 0.056, so never at shipped values. Masses down to 1e-6 are stable (row 14). The damping cap at line 209 binds only below about 0.02. A ship holding two ropes, as in a chain, is stable (row 15). |
| Damping only along the rope | Yes | `apart` is the speed along the rope (line 218). The swing under a hovering ship keeps ±60° for 20 s, and the bolas keeps its angular momentum. |
| Never pushes | Yes | Slack does nothing (line 196); the pull is clamped at 0 (line 220). |
| Equal and opposite | Yes | Momentum change ≤ 9.2e-13 over 117 jerks (row 6). |
| Same run, same sum | Yes | Lab twice: identical apart from step times. Probe bolas twice: `0x29b9da8bf60ec97e` both times. |

## Values, item by item

- **Length 80 against jet 60:** correct for a hanging or trailing cargo of radius ≤ 14 e (N1). At pick-up the cargo can lie inside the jet. The jet shortens the safe slack by 4 to 12 e or more when the cargo is straight behind (N3), and does nothing when the cargo rests on the floor below (row 10).
- **Stiffness 800:** a cargo of 5 stretches the rope 0.5 e. The stretching oscillation has a period of about 0.42 s (computed, 2π√(3.61/800)), so it reads as a rope, not a spring.
- **Damping 0.3:** about 21 % of the energy is lost per jerk, with a bounce-back of 0.37. Plausible.
- **Break 8 000:** it holds about 100 hanging statically (computed) and about 72 dropped (measured), far beyond what a fighter lifts (14.5, or about 42 burning, computed from the engine force). So the limit is felt only through jerks:
  - plain thrust never breaks it when lifting;
  - snatching breaks it from about 230 e/s (cargo 5) or 155 e/s (cargo 20), against a soft cap of 450;
  - the afterburner breaks heavy cargo with slack (B3).

  This is fair for plain flight. The afterburner case needs a decision.
- **Cargo hull 100:** a knock costs (speed − 80) × 0.5 × the wall's material × fragility (`World.java:796-803`, computed). A pendulum-speed knock (≤ 113 e/s) costs about 16, and a cargo of fragility 1 breaks only from an impact of about 280 e/s. When a ship braked by turning round, its trailing cargo caught it up: the cargo of 5 lost 5.4 hull and the cargo of 20 lost 18 (probe). With a cargo of 20 at 300 e/s, the cargo then flew past into the jet and snapped the rope. Fair.

## Doors

Within what I probed, the doors do what ADR 0068 says:

- They never close on a live ship. Across 546 crossings at door speeds from 100 to 20 000 e/s, across the door and head-on into its tip, no live ship was ever inside a door (row 19).
- They never push anything.
- A door shutting in front of a ship at full speed destroys it as a wall would.

The two door findings are B1 (the rope through a closed door) and B2 (landing again beside an opening door).

## What I cannot judge

How the cargo flies, swings and breaks to the hand, whether the springiness after a jerk feels like a rope, the tether's colours, and the sound. These are for the play test.
