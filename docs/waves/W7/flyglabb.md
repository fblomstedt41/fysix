# Flight-lab judge's report, W7 gate

Date: 2026-12-03. Commit reviewed: `eead394` (the tip of branch `w7`), in a worktree of its own. Machine: Apple M1, macOS. Other runs shared the machine (load average 20–41).
Written by the review agent `flyglabb-domare`, in English at the customer's request. I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository, and it is not committed.

**Outcome: 0 Obstacles (Hinder), 2 Defects (Brist), 11 Notes (Notering).**

## Summary

What holds:
- **The lab passes 65 of 65 requirements and 6 of 6 guide values, the same in four runs.**
- **Nothing in the lab moved since W6 without a W7 reason.** I built W6's gate commit (`4c7f4c2`) in a scratch copy and ran its lab beside W7's.
  - Every one of W6's rows in `matvarden.csv` is the same to the last digit, except the state sum and the three step times.
  - All five plots are byte for byte the same.
  - The state sum changed because it takes every tuning value and 14 are new. The tuning file's diff holds additions only: no old value changed.
  - This agrees with the architecture review's finding that W6's modes play identically.
- **The tether is sound physics.** Momentum is kept to 4·10⁻¹⁵ over 300 yanks. Energy (kinetic plus the rope's stretch) never rises. Two masses on a rope round a planet keep their angular momentum to 2·10⁻¹³ for ten minutes. A break gives no kick. A wreck of mass 30 in tow leaves the ship 50.83 e/s², as Bogseringen says.
- **The earlier tether review's three findings are fixed**, one with a small remainder (N6).
- **Doors never crush, push, add energy or let anything through**, in 600 single flights and twelve chaos runs with door speeds from 30 to 20 000 e/s.
- **Each of the eight missions leans on physics the simulation really has.** The numbers the builder gives are the numbers I measured (section 3). Two need the customer's eye: what Slungan's speed comes from (N1), and pressure waves through walls (N5).
- **The same run gives the same state**: the lab four times, all 11 shipped missions twice in one process and in three processes, and the door chaos runs twice.
- **Step time is unchanged**: 0.71–1.15 ms against W6's 0.72–1.22 ms, run alternately on the same machine.

What does not hold:
- **B1. A landing on a moving body is recognised every time the ship touches down, with nothing between.** One frame of engine whenever landed gave 790 landings and 790 stunts in 60 s on Kometen's comet, hopping 1.2 e. At the shipped 100 points that is 79 000 points a minute.
- **B2. A cargo is put back without looking at bodies.** Kometen's probe has its home in the comet's way. Put back while the comet was over it, the probe lay up to 88.9 e inside the comet. In two runs of four it was then thrown out the far side and drifted for 68 s, while the mission's text says the comet takes it up on the next lap.

I cannot see, hear or feel the game. Whether a cargo on a rope feels like a cargo, whether a person can hold Samlaren's orbit or land on the comet, and whether a "Slunga!" for a straight slow pass feels earned, are for the play test.

## 1. How the review was done

| What | How |
|---|---|
| The lab | `./gradlew labb` in the worktree, then three more times with `--rerun-tasks`. W6's lab from `git archive 4c7f4c2` in my scratchpad, four times, alternating with W7's. I compared `matvarden.csv` and the five SVGs, and looked at three plots rendered to images (the sling gain, the ten-minute orbit, the gravity curves) |
| My own probes | Eleven small programs, compiled outside the repository against the worktree's built classes and reading its shipped data. Raw probes use only the public `Simulation` API with the shipped tuning, fighter, rules and weapons. Mission probes use the builder's own scripted pilots (`MissionScripts`, `MissionRun`, `Flight`), which I did not change. They and their output are in my scratchpad (`fj7/`) |
| Read | `Tethers`, `Doors`, `Resets`, `Feats`, `SlingPassages`, `SpeedLimits`, `Landing`, the step order and the movers in `World`, `Combat.moveShots`, the diff of `Bodies`, `StuntScore`; ADRs `0068`, `0070` (aerobatics), `0072`, and the physics lines of `0073`, `0075`, `0076`; chapter 21; the eight missions and their levels; `docs/waves/W6/flyglabb.md` with rounds 2 and 3; `docs/waves/W7/flyglabb-vajer.md` |
| Not done | `./gradlew quick`, `check`, `perf` and the soak. I did not open the game or the editor. Nothing was flown under Klassisk |

"Run" means I ran it myself. "Read" means I read it in the code. "Computed" means I worked it out by hand.

## 2. The lab against chapter 21 and against W6 (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 65 of 65 requirements, 6 of 6 guide values, in four runs | – | – |
| W6's rows in `matvarden.csv` | 128 of 132 identical to W6's; the other four are the state sum and three step times | the same | none |
| The five plots | byte for byte W6's | the same | none |
| New rows | 15, all in the scene "Vajern och lasten" | W7's tether | – |
| State sum, scripted flight, 120 s | `0x175966add711e377` in all four runs (W6: `0x8288cb588ae79475`) | the same in every run | none. The sum takes every tuning value |
| Tuning file | 109 names; the diff from W6 adds 14 and changes none | no old value changed | none |
| Turn at half / full escape speed | 80.05° / 38.00° | about 85° / 40° | −6 % / −5 %, unchanged |
| Largest speed gain past the moon | 66.17 e/s | at most 240 | within, unchanged |
| Speed out minus speed in, past a still body | 2.9·10⁻⁷, 1.9·10⁻⁷ and 9.9·10⁻⁷ e/s | 0 | none |
| A cannon hit on a laden Fighter | 2.22 e/s | just over 2 | unchanged |
| Circular orbit at two surface radii, 10 min | 599.5–600.5 e; the plot shows no drift | within 5 % | ±0.08 %, unchanged |
| Pull | at most the surface gravity; 0 at the end of the range | – | within, unchanged |
| Step time, mean, W7 / W6, four alternating pairs | 0.73 / 0.72, 0.71 / 1.22, 1.11 / 1.09, 1.15 / 1.10 ms | FX_R19.02: at most 4 ms; W6 reported 1.232 | no difference beyond the machine's load |

`Feats` adds a square root and an `atan2` for each ship and body. In the step-time scene that is 200 of each a step, a few microseconds of 700 (computed). The pairs above show nothing.

## 3. The missions' physics (run, with the builder's scripted pilots)

All eight are won by their scripts with three stars.

| Mission | What it leans on | Measured | Verdict |
|---|---|---|---|
| **Slungan** | 644 e/s beside the moon against a cap of 450; through the gate at 604 | Highest 648.4 e/s, 85.6 e above the moon, where the cap plus the local escape speed is 450 + 200; through the gate at 604.2 | Real, but see **N1**: almost all of it is the cap's rule, not the moon's motion |
| **Snålskjuts** | A burn nearest the giant gives more | Burn at 1 138–1 248 e from the centre, at 562–736 e/s; 2.40 fuel; into the lane at 554 e/s (asked: 450). The same fuel burnt at the start gives 375 e/s (computed from the start's energy) | Real. Coasting inside the range, the energy for each unit of mass changes by at most 2.1 (e/s)² a frame, where half the speed squared is 5 000 to 170 000 |
| **Bogseringen** | 51 e/s² with the wreck in tow against a pull of 110 | Ship mass 13.29, engine alone 165.5 e/s². Two seconds of full thrust on a taut rope with a cargo of 30: ship and cargo both 50.83 e/s² (expected 50.82). Peak tension 0.24 of the limit; in the script's run 0.36 | Real |
| **Samlaren** | An orbit at 467–488 e/s, above the cap | 23 s within 1 300 e of the giant at 471–727 e/s. In 1 249 coasting frames above 450 e/s the energy changed by at most 2.6 a frame and −32 in all, of 29 551. A lap is told once each 14.8 s | Real. The cap takes nothing inside a body's range. That is FX_R04.15 as written: its limit is the cap plus the local escape speed, about 1 100 e/s at the ring, and the orbit is under it |
| **Kometen** | Landing on a body at 157 e/s with a limit of 60; lifting with a cargo | Comet at 157.1 e/s. The ship touched down at 159.7 e/s absolute, 14.7 relative; the landing was told with speed 5.05. Tension while lifting and carrying at most 0.21 | Real. The limit is relative to the surface (FX_R04.26). But see **B1** and **B2** |
| **Krökta skott** | Shots at 600 e/s bent round a pull of 700 | 11 shots followed for their whole flight: at most 4.49 e from my own fine integration of the pull the view gives, and 0.22° in the angle turned. Speeds 589–709 e/s; energy kept to 0.9 % | Real. A shot feels gravity, the hard cap plus its muzzle speed, and a level's or zone's drag and current; it does not feel the soft cap or a soft edge (read). See **N4** |
| **Rivningen** | Waves through walls; a chain within 0.1 s of the wave's travel time | The bomb went off on the west wall's outer face. The barrel 178 e away inside the sealed bunker went off 26 steps later (travel 26.7), the next three after 33, 34 and 44 steps (travel 33, 33, 45) | Real, each within one step. That waves pass walls is decided nowhere: **N5** |
| **Tjuven** | A glide bent more than 100° | Engine off for 20.5 s: in at 188.1 e/s, out at 188.1; highest 472 e/s, 50.6 e above the ground; turned 164.6° | Real. Above the cap inside the range, and not braked |

## 4. The tether and cargo as physics

| Point | Measured (run unless marked) | Expected | Deviation |
|---|---|---|---|
| Momentum, 300 yanks in free space (cargo 1–60, slack 20–75 e, burns 0.05–1.25 s), coasting 6 s | drift at most 3.5·10⁻¹⁵ of the total | 0 | none |
| Energy, kinetic plus the rope's stretch, the same runs | never more than 1.6 % above its value at cut-off, in a single step as the rope comes taut; 0.72 of it left after 6 s on average | never rising | within a step's ripple |
| A break (4 of the 300) | momentum and energy change by exactly 0 in the step | no kick | none |
| Ship with cargo 5 / 30, taut, full thrust 2 s | 120.32 / 50.83 e/s² for both ends | 120.26 / 50.82 | none |
| Ship and cargo 5 on the rope round the landable planet, engine off, 10 min | energy never above its start; angular momentum drift 2.5·10⁻¹³; taut in 93 % of the steps; peak tension 0.11; no hit, no break | conserved or falling | none |
| The same with cargo 30 | energy never above its start; drift 1.8·10⁻¹³; peak tension 0.20; ship's distance 490–852 e | – | none |
| Cargo 5 towed at 250 e/s past the lab's moon in orbit, 17 passes from 800 e ahead to 800 e behind | gains −52 to +49 e/s, against −44 to +58 for the ship alone on a slightly different path; peak tension 0.08–0.17; never broke; nothing inside the moon while alive | at most 240; no break | within |
| The same, flown into the moon | ship hit at 341 e/s, then its own cargo hit it at 359 e/s and destroyed it | – | N9 |
| A cargo towed out beyond a soft edge | taken out as its centre crosses; back at its home, at rest, the next step; the ship's velocity untouched; the tether gone; a new press hooks nothing | ADR `0068` | none |
| A hooked cargo shot to pieces (fragility 5) | destroyed at step 32, back whole at its home at step 33, not hooked | ADR `0068` | none |
| A ship destroyed on a star while towing | the cargo keeps its velocity (234 e/s); the tether is still in the view for that one step; the cargo comes to rest on the star, gap 0.00, and stays | let go | N8 |
| Hooking behind a 10 e wall / across a closed door | not hooked; a cargo in sight is | fixed (earlier B1) | none |
| Hooked across an open door, which then closes | the door closes fully; the tether holds | left as a note in `0068` | N7 |
| A ship landed 0.5 / 2 / 6 e beside a door that opens | 5 / 0 / 0 more landings (earlier: 476) | 0 | N6 |
| The lab's afterburner pick-up | 40 e of slack for cargo 5, 20 e for cargo 20 | measured (earlier B3) | – |

## 5. Doors (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Four stones drifting through the doorway at 3 e/s while the door is told to close 20 times; door speeds 50–20 000 e/s | every stone keeps exactly 3.000000 e/s; the door waits; nearest a stone came to the door 0.004 e outside it. At 200 e/s one stone met the door's side and bounced, at 3 e/s | never pushed | none |
| 600 stones flown at a closing door, speeds 20–520 e/s, door speeds 30–20 000 e/s | tunnelled 0; never inside the door after a step; 123 struck it; largest rise of a stone's energy in a step 2.6·10⁻⁸ | 0; ≤ 0; 0 | none |
| Chaos: 8 stones, 2 cargo, a ship with random controls, the door told to open or close at random; zero g and 35 e/s²; door speeds 100 and 2 000 e/s; 12 runs of 120 s, twice each | objects through the door or the walls beside it: 0. Shots through: 0 in 157 000 shot-steps. Nothing inside the door after a step. NaN 0. Every state sum the same twice | 0 | none |

A shot in the doorway as the door comes out is removed on its next step (read: `Combat.moveShots` asks the door's edges as they stand).

## 6. Aerobatics (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Landed on the comet, sitting still 30 s | 0 more landings, 0 stunts | 0 | none |
| **One frame of engine whenever landed, 60 s** | **790 landings, 790 stunts `MOVING_LANDING`; highest hop 1.2 e; 13 fuel; hull untouched** | one landing, one stunt | **B1** |
| A straight pass 120 / 150 / 205 / 220 e from the centre of a body of radius 100 that pulls 0.5 e/s², at 68 e/s | sling and near pass / sling / sling / nothing; the path bent 0.5–1.0° | – | N2 |
| The same pass 41.0 / 42.0 / 42.3 e from a body of radius 20 (a quarter turn is at 42.43 e), at 34–450 e/s | 41.0: a sling at every speed. 42.0: a sling up to 203 e/s, none at 305 and 450. 42.3: a sling at 34 e/s only | the same at every speed | N2 |
| Falling toward a planet nose up and burning away again, 120 s | 2 near passes | – | not worth farming |
| A ship at rest for 95 s while a moon circles it every 30 s | 3 laps; the ship moved 0.004 e | – | N3 |
| Samlaren's orbit | one lap told every 14.8 s, which is the orbit's period | one a lap | none |
| Krökta skott's whole run | no stunt `CURVED_SHOT`; its shots turned at most 27.7° | – | N4 |

Every feat is counted per simulation step of 1/120 s, never per drawn frame (read), so the frame rate cannot change it.

## 7. The same run, the same state (run)

| Run | Result |
|---|---|
| The lab, four times | identical apart from the step times |
| The 11 shipped missions with their scripts, twice in one process, then in two more processes | the same sum every second and at the end, every time; the per-frame logs are byte for byte the same between processes |
| Door chaos, 12 runs, twice each | every sum the same |

## 8. Defects (Brist)

### B1. A landing on a moving body is recognised at every touch-down

**What (run, `F2`).** On Kometen I let the builder's script land on the comet, then held the engine for one frame whenever the ship stood landed. In 60 s that gave 790 `Landed` events and 790 `Aerobatics` events of the kind `MOVING_LANDING`. The ship never rose more than 1.2 e. It cost 13 units of fuel and no damage.

**Where.**
- `Feats.java` lines 77–83: every `Landed` on a body whose orbit runs is a stunt. Nothing asks how long the ship flew, how far it rose, or when it last landed.
- `StuntScore.java` lines 35–45: every stunt adds its points.
- `World.java` lines 403–406: any thrust lets a landed ship go, so a tap is a take-off.

**Why it matters.**
- FX_R13.05 is `klar`: aerobatics shall give points and visible recognition. At the shipped 100 points a landing, tapping the engine on any moon gives 79 000 points a minute, against 100 for a sling. The display shows "+100" thirteen times a second.
- ADR `0070` says the points may come to unlock looks in W9 (FX_R13.12), or to win a mode.
- The same holds on every body with an orbit, since a ship can stand on any body that is no star (read). The shipped levels have six: Kometen's comet, Månporten's moon, Månringen's two, Tvillingarna's, and the lab level's.
- A mission event on the trigger "landed" with `repeat` is set off as often (read: the same `Landed` events).

**What would change it.** Count a landing on a moving body only after the ship has been clear of that body: out of its near zone, or flying for some seconds, or as the near pass does it, once per visit. A lab row or a test should hop on a moon and count one.

### B2. A cargo is put back without looking at bodies

**What (run, `T4`).** `Resets.clear` asks whether a ship or a loose object lies at an object's home. It does not ask the bodies. Kometen's probe has its home 110 e ahead of where the comet starts, in the comet's way, by design. I blew the probe out of the field so that it was lost at different moments of the comet's lap:

| Lost and put back when the comet's centre was | What happened |
|---|---|
| 2 994 e from the home | At rest until the comet came, taken up at 60 s, riding the comet from then on. As the mission's text says |
| 44.5 e from the home | Put back 53.5 e inside the comet. Pushed out; riding the comet |
| 9.1 e from the home | Put back 88.9 e inside the comet. Thrown out the far side at 38.7 e/s; drifted for 68 s until it left the field, and was put back again |
| 64.1 e from the home | Put back 33.9 e inside. Thrown out at 38.7 e/s; 66 s adrift |

No `Crushed` was told in any run.

**Where.** `Resets.java` lines 133–147 (`clear`) and 99–103. `World.fits` (lines 486–500) is the question that does ask walls and bodies.

**Why it matters.**
- An object is placed inside a solid body by the simulation itself, and in two of four runs it came out on the far side (FX_R04.18).
- For an anchored object the level's check refuses a place in a moving body's path, for this reason (ADR `0062`, `0068`). A cargo is never checked so, and here its home is in the path on purpose.
- Kometen tells the player "Kometen tar upp den på nästa varv". When it goes wrong the probe is adrift for over a minute of a 240 s mission.
- It is rare: the comet covers the home for about 1.2 s of its 60 s lap.
- ADR `0068` lists "an object caught inside a body and put back" as not shown by a test.

**What would change it.** Let `clear` also wait while a body lies over the home, as it waits for a ship. A test: a cargo lost while a moon covers its home comes back when the moon has passed.

## 9. Notes (Notering)

- **N1. Slungan's speed is the cap's rule, not the moon's motion.**
  - With a simple pilot of my own (full gas at a point under the moon, then along the path), the best pass of 75 with the moon in orbit crossed the gate at 650.7 e/s. With the same moon held still near the same place, the best of 42 crossed at 639.3 e/s (run, `F3`).
  - So the moon's own speed gives about 11 e/s. The rest, about 190 e/s over the cap, is FX_R04.15: within a pull the engine may give the cap plus the local escape speed, which leaves √(450² + 2·450·escape) outside it. ADR `0073` gives that formula.
  - The mission's text says "månens egen fart följer med den som passerar bakom den". It does, with about 11 e/s of the 90 the gate asks over the cap. A pass by a moon that stands still clears the 540 gate too (run). By the same rule so would a pass in front of it (not run).
  - This is the simulation doing what the requirement says. What the mission teaches is for the level review and the customer.
- **N2. A sling and a near pass are measures of where the ship flew, not of what gravity did.**
  - A straight pass at 68 e/s past a body pulling 0.5 e/s², bent 0.5–1.0°, is a "sling". Any pass within 2.12 radii of a body's centre is (computed: a quarter turn of a straight line through a zone of three radii).
  - The mission goal's sling is the same rule (`Mission.SLING_SWEEP`), so Slungan's, Snålskjuts' and Tjuven's optional goals are reached by any such pass.
  - ADR `0070` says so and asks the customer (its question 6). The numbers above are for that answer.
  - At the edge of the quarter turn the answer depends on speed: the steps in which the ship comes into and leaves the zone are not counted. For a body of radius 20 the edge moves by up to 1.4 e between 34 and 450 e/s. For the shipped bodies (radius 90 and more) it is a fraction of a percent.
- **N3. A lap is counted round the body, whoever moves.** A ship at rest with a moon circling it got 3 laps in 95 s. The builder's test pins this. No shipped level has a body whose range holds its whole orbit, so no shipped level can be farmed this way (read from the levels). A builder's level can.
- **N4. The mission Krökta skott gives no curved-shot stunt.** Only a hit on a ship counts (ADR `0070`), and its targets are a turret and a mast. Its winning shots turned at most 27.7°, under `feat.curveDegrees` (30). The turn is measured from the shot's first direction to its last, so a zone's current that bends a shot counts as gravity (read, not run).
- **N5. Pressure waves pass through walls, and nothing decides it.** Rivningen is built on it (run: the barrel behind a 40 e wall went off on time). FX_R14.02 does not speak of walls. ADR `0076` asks the customer (its question 7). **This needs the customer's answer before the mission is frozen**: if walls come to shelter, Rivningen must be built anew.
- **N6. A ship landed beside an opening door still lands again, 5 times instead of 476.** At 0.5 e from the door's side it is let go in the last 0.08 s of the opening, as the last of the slab draws back past it (`Doors.java` lines 157–168). At 2 e and 6 e: none. A mission counting landings would count five too many.
- **N7. The rope goes through walls, doors and bodies, and only walls are written down.** `Tethers.pull` asks nothing of what lies between (read). ADR `0068` says so for walls. A door closes across a rope and the tether holds (run), so "has" holds through a lock when the cargo was hooked while the door was open. For bodies nothing is written.
- **N8. What a destroyed ship leaves.** The tether is still in `WorldView.tethers()` for the one step in which its ship was destroyed. The cargo keeps its velocity; in my run it came to rest on the star and stays there: not lost, not put back, and to be fetched from inside the star's heat. No `TetherReleased` is told for a destroyed ship or a lost cargo, as its Javadoc says.
- **N9. A ship that stops is rammed by its own cargo.** Flown into the moon at 341 e/s, the ship survived the moon and was destroyed by its cargo of 5 arriving at 359 e/s. The earlier review saw the mild form of this. It is physics; whether it is fun is for the play test.
- **N10. Samlaren's ship gets a sling bonus for leaving an orbit.** Dimjätten has a bonus of 0.1, and the ship that had circled it twice got +56.9 e/s as it left the near zone. That is FX_R04.14 as built in W2 (the bonus grows with how far round, up to half a turn). The mission does not need it.
- **N11. The lab measures the tether and nothing else of W7.** It has no row for a door, an object put back, a feat, or a body an event changes. B1 and B2 are both things one row each would have shown. Bodies whose strength or orbit an event changes, and groups sent in by an event, are used by no shipped mission; I read them and did not run them.

## 10. Not checked

- How any of it looks, sounds or feels.
- Anything under Klassisk, where there is no soft cap: Slungan's and Samlaren's premises are Modern's.
- Events that change a body's pull or stop its orbit, and groups sent in by an event (read only). A stopped body stops in one step; what rests on it loosely keeps its speed (read).
- State sums on other operating systems.
- `./gradlew quick`, `check`, `perf` and the soak.
- W6's open notes (rounds 2 and 3): their code is as W6 left it, by the lab's unchanged rows; I did not run them again.

## 11. The gate

**No Obstacle.** Nothing I ran contradicts a requirement of the physics, locks a match or gains energy.

**B1 and B2 belong in this wave.** Each is a few lines and a test. B1 touches FX_R13.05, which is `klar`. B2 touches a shipped mission.

**Two notes need the customer's word**: N5 (waves through walls, which Rivningen is built on) and N2 (what counts as a sling). Both are already asked in ADRs `0076` and `0070`.

Everything else W7 added to the simulation does what its numbers say, and the same way every time.
