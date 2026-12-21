# Flight-lab judge's report, W5

Date: 2026-12-02. Commit reviewed: `e854ee2` (`main`). Machine: Apple M1, macOS 26.2, OpenJDK 24.0.1.
Written by the review agent `flyglabb-domare`, in English at the customer's request. I changed no code, tests, requirements or data files. This file is the only thing I wrote in the repository, and I committed nothing.

**Outcome: 1 Obstacle (Hinder), 5 Defects (Brister), 11 Notes (Noteringar).**

**Summary.**

What holds:
- The lab passes 43 of 43 requirements and 6 of 6 guide values, the same in two runs.
- Every chapter 21 guide value is where it was at the W4 gate.
- Everything W5 added runs the same way twice: all ten shipped levels, both rule sets, and 30 minutes of a level of my own with every W5 feature on each kind of edge. I compared the state sums every second, in two processes.
- Drag, a gravity point's pull, a zone's current below 450 e/s, the soft edge and wall materials all do what their numbers say. A perfectly springy wall keeps a bounce for ten minutes without gaining height.
- W4's B1, B2 and B3 are answered. B4 is answered in part.

What does not hold:
- **Two W5 features put a ship inside a wall, and neither the game's check nor the editor's check stops it (H1).** They are the wrapping edge and a racer coming back at its gate. Both break FX_R04.19. Only levels a player builds can show it, and building levels is what W5 is for.
- **The soft speed cap brakes what W5 added (B1).** It brakes currents faster than 450 e/s: Solvinden's 1,200 e/s wind carries at 898 e/s where no planet is near. It also brakes passes by a gravity point, which lose up to 112 e/s and can be captured. This is the version 0.1 fault (the cap braking the sling) in two new forms.
- **The predicted path ignores drag, currents, the soft edge and the wrap (B2).** Over its 6 s it is off by up to 2,300 e on Solvinden and 1,100 e on Kanalen. A racer at rest at a gate in a current is shown a dot, but it drifts 1,200–4,800 e in those 6 s.
- **A dry racer is sent back after 2 s even while it coasts toward its gate (B3).**
- **Scarce fuel is not scarce (B4).**
- **Three places still assume the bare fighter of 200 e/s², but every player starts at 163 (B5).** The places are the start check, the flight lab and the editor's aids. A start point that the default fighter cannot lift off from passes both checks.

I cannot see the window, hear the sound or feel the controls. Whether the load, the fuel or the currents are fun is for the playtest.

## 1. The three questions I was asked

**Is scarce fuel scarce (FX_R03.09)? No, not in practice.**
- A scarce tank holds 30 units, which is 30 s at full gas. Measured as speed it can buy, it gives 6,505 e/s to a bare fighter and 5,219 e/s to a laden one. The lab's 6,000 uses the lab ship's 200 e/s² (N7).
- A sling past the lab's moon gives 66 e/s, worth 0.33 units, so the tank holds about 90 slings.
- Snålskjutsen is the race built on slings and scarce fuel. The racing bot finishes it in 81.6 s on 13.7 of 30 units, without landing.
  - With plenty of fuel it takes 81.9 s and 14.3 units.
  - Under Klassisk, with no sling bonus, it takes 82.2 s and 13.0 units.
  - So the sling saves this bot 0.6 s and no fuel.
- The sentence in FX_R03.09 holds in the narrow sense that a sling costs nothing. Its intent, that scarce fuel makes the sling the way to race, is not met. That is B4. It agrees with the level critic's B4, which is still open after the pad fix.

**Is a full load's 19 % a fair trade against agility (FX_R03.06)? The size is fair. Where it is applied is not.**
- Measured accelerations with a full tank:
  - bare: 200.0 e/s²;
  - afterburner: 191.3;
  - brake: 194.7;
  - four bombs: 169.2;
  - afterburner and four bombs: 163.0;
  - brake and four bombs: 165.4.
- A full load costs 18.5 %. That is less than the 25 % that FX_R03.04 requires between two classes, and twice the 9 % a full tank of fuel costs.
- The bombs carry 15.4 of the 18.5 points. The afterburner (0.5) and the brake (0.3) cost 4.3 % and 2.7 %, so the equipment is nearly free and the bombs are the real choice.
- The load also helps: a laden fighter is pushed 19 % less by hits and waves. A cannon hit moves it 2.22 e/s against 2.73 e/s bare.
- Turning does not depend on mass (read: `Ships.steer` uses the class's `turnRate` only). The load therefore costs acceleration and nothing else. The playtest's part 6, step 1.4 asks the customer to compare turning; they will find no difference.
- The trade is fair in size. But the menu starts every player at the heaviest load (`DuelSetup.java` lines 134–136 and 210). Meanwhile the flight lab, the editor's aids and the start check all assume chapter 21's bare 200 e/s². That is B5.

**Do zones' currents behave as their numbers say? Only up to 450 e/s, and only on a level without drag of its own.**
- In open space a zone with drag 0.5 carries a stone at 300.0 e/s for a current of 300, and 450.0 for 450 (after 60 s). The lab's 95.02 e/s after 3 s, for a current of 100 with drag 1, is exactly right.
- Above 450 e/s, the soft cap pulls back where no body is in range. A current of 600 gives 539.9 e/s and a current of 1,200 gives 899.4 e/s. That is B1.
- On a level with drag of its own, the two drags settle on a weighted mean. Kanalen's currents of 450, 300 and 150 e/s carry at 409.3, 257.2 and 111.6 e/s. That is N1.

## 2. How the review was done

| What | How |
|---|---|
| The lab | I ran `./gradlew labb` twice, the second time with `--rerun-tasks`. The two `rapport.md` and `matvarden.csv` differ only in the three step-time rows, and all five plots are byte for byte the same. I looked at two of the plots (the sling gain and the passage) rendered to images. The new scenes "Vapen, bomben och lasten" and "Banans värld" draw no plots |
| Read | Code: `World` (step order, drag, soft edge, wrap, pads, equipment), `Zones`, `GravityPoints`, `Gravity`, `SpeedLimits`, `Prediction`, `Abilities`, `Ships` (mass, tank, refill), `Race`, `Respawns`, `Combat` (push and recoil), `Mover` (materials), `LevelRules`, `LevelChecks`. Also the two new lab scenes, `PhysicsAids`, `DuelSetup` and `GameView` (where the path is drawn). Documents: ADRs `0052`–`0056` and `0060`; chapters 3, 4 and 21 and the W5 requirements in `krav.yaml`. Data: `tuning.json`, `fighter.json`, the weapon and rule files, and all eleven level files. Other reviews: my W4 report; the level critic's `banor.md` and `banor-runda-2.md`; `telemetri.md` and `spelprov.md` (untracked, other agents' files) |
| My own runs | About twenty-five small programs, E1–E14 and variants, outside the repository in the session scratchpad. I compiled them against `format`, `sim`, `ai`, `lab` and `editor-core` from `git archive e854ee2`, and they read the shipped data from the same archive. Each case below says what was set up |

What the words mean: **run** means I ran it myself. **Read** means I read it in the code. **Computed** means I worked it out by hand. **Assumed** means I took it as given without checking.

## 3. Measured against expected

### The lab and chapter 21's guide values (run)

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab outcome | 43 of 43 requirements, 6 of 6 guide values, in both runs | – | – |
| State sum of the lab's scripted flight after 120 s | `0xbcd8ad499a2aabfb` in both runs | the same | none |
| Turn at half the escape speed | 80.05° | about 85° | −6 %, within the 20 % tolerance |
| Turn at the full escape speed | 38.00° | about 40° | −5 %, within |
| Largest speed gain past the moon | 66.17 e/s | at most 240 | within |
| Past a body standing still | 2.9·10⁻⁷, 1.9·10⁻⁷ and 9.9·10⁻⁷ e/s | 0 | none |
| Circular orbit at two surface radii, ten minutes | 599.5–600.5 e | within 5 % | within (±0.08 %) |
| Pull | At most the surface gravity and 0 at the range. The largest jumps between points are 0.13 and 0.25 e/s² | – | within |
| Gravity point (strength 100, core 50, range 1,000) | 100, 25, 1.5625 and 0.1543 e/s² at 50, 100, 400 and 900 e, and 0 beyond the range | the formula of `0054` | none. It never exceeds its strength |
| A cannon hit on a fighter at rest | **2.22 e/s on the laden fighter (13.5)**. Run (E9) on a bare one (11): 2.727 | just over 2 (chapter 21), at least 2 (FX_R05.03) | within. See N5 for the margin |
| Eight hits a second against the engine | 6 a second × 2.22 = 13.3 e/s², which is 8 % of 163 (computed) | just under a tenth | within |
| Recoil per shot | 2.22 e/s on the laden fighter | 0.05 × 600 / 13.5 | none |

### W5's physics

| Point | Measured (run unless marked otherwise) | Expected | Deviation |
|---|---|---|---|
| Level drag 0.2, stone at 300 e/s, 1 s (lab) | 245.6 e/s | 300·e^−0.2 | none |
| Current 100, drag 1, stone from rest, 3 s (lab) | 95.02 e/s | 100·(1 − e^−3) | none |
| Current in open space, drag 0.5, after 60 s (E4) | 300 → 300.0 and 450 → 450.0, but **600 → 539.9 and 1,200 → 899.4** | the current | **B1** above 450 |
| Solvinden's wind (1,200 e/s, drag 0.5), stone from rest at x 2,500 (E4) | x 5,000: 864.8 e/s. x 8,005: 897.3. x 9,002: 985.5. x 12,000: 1,154. Then 1,176–1,236 to x 93,000. x 94,500: 1,046.7. x 96,000: 940.7 | 1,200 | **B1**. It is about 900 where no body is in range: x below about 8,350 and above about 93,600 (computed from the ranges) |
| Kanalen's currents with the level's drag of 0.1, stone from rest, 12 s (E4) | rapids (450, drag 1.0): 409.3. Upper channel (300, 0.6): 257.2. Middle channel (150, 0.3): 111.6 | 450, 300, 150 by the numbers. 409.1, 257.1 and 112.5 by c·d_zone/(d_zone + d_level) (computed) | N1 |
| Laden fighter at full gas for 6 s in Kanalen (E4) | Middle channel, upstream: −268.6 e/s. Upper channel, upstream: **+24.0**. Rapids, upstream: **+260.9**. Rapids, across: 147.8 north while carried 408.7 east | – | The engine loses to the upper channel and the rapids, by the level's design. That matches (c·d_zone − a)/(d_zone + d_level) |
| Gravity-point pass, strength 300, core 300, range 5,000, entry 150/300/400 e/s, 7 offsets each (E5) | Highest speeds 578/608/639. **Speed out minus speed in: as low as −112, −88 and −110 e/s.** A pass at 150 e/s, 250 e off the centre, is **captured**: it comes back out through 1,000 e at 202, 154 and 102 e/s and has not left after 400 s | 0, as past a body (FX_R04.15's intent) | **B1** |
| The same pass with the soft cap set to 100,000 (E5) | Leaves after one pass at 149.98 e/s | 150 | none. The cap is the cause |
| A body with the same pull: radius 300, 300 e/s², range 5,000 (E5) | change of speed ±0.00 | 0 | none |
| Predicted path (6 s) against the path taken with the engine off, six moments of a racing bot's run (E4) | Kanalen: off by 599 e on average and 1,123 at worst. Solvinden: 1,569 and 2,296. Snålskjutsen, no zones: 25 and 151 | the path the step takes | **B2** |
| Fighter at rest at a gate in a current: predicted against actual movement in 6 s (E4) | Kanalen gate 8: 0 against **2,082 e**. Kanalen gate 2: 0 against 1,180. Solvinden gate 1: 0 against 4,483. Solvinden gate 2: 895 against 4,778 | – | **B2** |
| Soft edge, stone out at 200 e/s (lab) | 141.4 e beyond, and back inside within 10 s | 200/√2 | none |
| Soft edge in my W5 level (E10) | Farthest a ship went beyond the field in 30 min: 438 e. In a 10-minute run, 85 % of the steps a ship spent beyond the edge were at the end of a current that runs into it | – | N2 |
| **Wrapping edge with a floor along the bottom edge**, fighter flies up out of the top (E7) | It wraps to y = 1.5, **204.5 e deep inside the floor**. Modern: it is inside for 189 steps, then destroyed by the wall. Klassisk: inside for 23 steps, then destroyed. Both the game's check and the editor's check say `[]` | never inside a wall (FX_R04.19) | **H1** |
| Stone wrapping into a wall that touches the opposite edge, 100 and 600 e/s (E7) | **Inside the wall for 14,281 and 14,380 of 14,400 steps (120 s)**, and still there at the end | never inside | **H1** |
| Planet reaching 100 e over a wrapping edge (E7) | A wrapped stone is 105 e inside it for one step, then pushed out. The pull falls from 28.9 to 0 e/s² across the seam, and the escape speed from 134.8 to 0. Both checks: `[]` | – | N9 |
| **Racer brought back at a gate whose centre lies on a small wall (a buoy)** (E14) | Placed inside the wall each time, at 5, 10, 15 and 20 s. It stays inside for 1,801 of 2,400 steps and never moves on, and the race never ends. Both checks: `[]` | never inside | **H1** |
| Falling through a vertical wrap at −35 e/s², Brunnen's gravity, with no walls (E7) | Modern: 555 e/s, the soft cap's limit of 450 + 3 × 35 (computed). Klassisk: 1,500 e/s, the hard cap, after 45 s | – | none |
| Springy wall (bounce 2, so a restitution of 1), stone dropped from 500 e at −50 e/s² (E6) | Top of each bounce 501.281 e for all 67 bounces in 10 min | no gain | none. Energy is kept exactly |
| Standard and sharp walls, the same drop (E6) | First bounce 125.5 and 45.2 e, then dying away | restitution 0.5 and 0.3 | none |
| Stone at 1,500 e/s between two springy walls, 10 min (E6) | Never inside a wall (x 1,005.5–2,994.6, radius 5). The soft cap takes it to 450 e/s | – | none |
| Fighter coming down at 30 e/s, upright, on a springy floor (E6) | Lands at once | lands below 60 e/s | none |
| Fuel: full gas until dry (E1) | Scarce: 30.0 s, 6,505 e/s bare and 5,219 laden. Plenty: 100 s, 20,968 and 16,931 | – | B4 |
| Afterburner on a scarce tank (E1) | 10 units a burst, so 3 bursts empty the tank. 172 e/s a burst laden, which is about 17 e/s a unit against the engine's 172–214 | – | – |
| Racing bot, one racer, laden (E1) | Snålskjutsen: 81.6 s on 13.7 of 30 units (16.3 left), with 4 sling bonuses (+225 e/s). The same with plenty: 81.9 s. Klassisk: 82.2 s and 13.0 units. Runt planeten: 7 units. Kanalen: 49 of 100. Brunnen: 44 of 100 | – | B4 |
| Racing bot on Snålskjutsen with smaller tanks (E2) | A share of 0.15 (15 units): finishes without running dry. 0.12: dry once, brought back, race time 90.9 s | – | – |
| Simple bots in duels, 6 matches a level (E3) | 0.10–0.54 units burnt a second in flight. No tank ran dry on plenty. With scarce fuel: 4 on Månringen and 2 on Gruvan | – | N10 |
| **Dry racer coasting at 450 e/s, 691 e (1.5 s) short of the finish** (shipped tuning, scarce, a straight course of mine) (E2) | Brought back 13,409 e to gate 1 at 32.00 s, with 5 s added | to coast home | **B3** |
| Dry racer 596 e above Snålskjutsen's fuel pad (shipped tuning, hovering until dry) (E2) | Brought back after 2 s. In a duel, where no rule brings it back, a dry fighter dropped from about the same height reaches the pad in 7.3 s | – | **B3** |
| Pad fills a scarce tank (E11) | to 30.0 | the level's tank (`0054`, last addendum) | none |
| Equipment pad, three presses (E11) | Brake 11.60 (189.7 e/s²), then none 11.30 (194.7), then afterburner 11.80 (186.4). Rounds filled to the chosen 2 | as `0060` | none |
| Brake held while landed, 10 s (E11) | Fuel 100 → 90, and the ship does not move | – | N4 |
| **Start point pulling 173 e/s², between laden (163) and bare (200)** (E13) | Game's check with laden pilots: `[]`. Editor's check: `[]`. **The laden fighter is 0.0 e off the ground after 5 s at full gas**, the bare one 984 e | an error (FX_R07.09) | **B5** |
| Strongest pull at any shipped start point (E13) | 76.9 e/s² (Flyglabbet). Caves 40 and 50 | below 163 | none |
| Current of 5,000 e/s with drag 10, which the checks allow (E9) | The view reports a ship at up to 1,780 e/s and shots at up to 2,380. Every step is held to 12.50 e | hard cap 1,500 | N3 |
| Cannon push against a target flying away from the shooter (E9) | Bare: 2.727, 2.591, 2.455, 2.273 and 2.000 at 0, 30, 60, 100 and 160 e/s. **Laden: 2.222, 2.111, 2.000, 1.852 and 1.630** | at least 2 | N5 |

### The same run, the same state (run)

| Run | Result |
|---|---|
| The lab, twice | identical apart from the step times |
| The lab's own check "four firing ships among asteroids, two runs" | 0 seconds differ. See N7 for what that match contains |
| E8: the five race levels × Modern and Klassisk × four racing bots, to the finish (37–134 s), twice | 0 differences at 944 checkpoints |
| E8: the five duel levels × shipped and scarce fuel × four simple bots with seeded random interruptions, 180 s, twice | 0 differences at 1,800 checkpoints |
| E8 again, in a second process | every end sum identical (combined `0x90ec769a1fce68bc`) |
| E10: a level of mine with everything W5 added. It has level drag; four zones (a current of 600, damage, no fire, pull); an attracting and a pushing gravity point; a pad with all four services; springy, sharp and standard walls; a planet with a moon; eight rocks and asteroids; and four bots. 30 min on each kind of edge, twice | 0 differences at 3 × 1,800 checkpoints. NaN: 0. No ship or loose object overlapping a wall or body inside the field. 131–184 ships destroyed and 984–1,478 zone-damage events per run |

## 4. Obstacles (Hinder)

### H1. Two W5 features put a ship inside a wall, and no check stops them

**What (run, E7 and E14).**
- **The wrapping edge** moves whatever crosses it to the other side, with no look at what is there.
  - Case: a cave of 6,000 × 4,000 with a wrapping edge and a floor along the bottom edge, which is a natural level. A fighter flies up out of the top and appears **204.5 e deep inside the floor**. Under Modern it stays there for 189 steps (1.6 s) until the wall destroys it. Under Klassisk it lasts 23 steps.
  - Case: a stone that wraps into a wall touching the opposite edge stays inside that wall for the rest of a 120 s run, at 100 e/s and at 600 e/s alike.
- **A racer comes back at the centre of its last gate.** If that centre lies on a wall, it is put inside the wall. My case is a 40 e buoy in the middle of a 400 e gate.
  - A dry racer (given a small tank so that it ran dry quickly) was put inside the buoy at 5, 10, 15 and 20 s, and never moved on. A destroyed racer comes back at the same place (`Respawns.java` lines 46–58).
  - The race never ends.
- `Simulations.check(...)` and the editor's `LevelCheck.check(...)` both return no problems for all three levels.

**Where.**
- `World.java` lines 276–278 and 441–454: `wrap()` sets the position directly at the end of the step.
- `Respawns.java` lines 46–58 put a racer at its gate. `taken` (lines 96–115) looks at ships, loose objects and bodies, but not at walls.
- `Race.java` line 113: the gate's centre becomes the place to come back.
- `LevelChecks.java` lines 151–162 check a gate's number and width, but not where it stands.
- Neither `LevelRules` nor the editor's `Checks` mentions the wrap.

**Why it matters.**
- FX_R04.19 says that an object must never remain inside a wall after a step. The lab checks this as a requirement, and it is what H1 in W3 and W4 measured.
- W5's purpose is that players build their own levels. The wrapping edge and gates are among its new objects.
- The human check of the wave is "build a playable level in a quarter of an hour". Wrap and a floor is an obvious thing to try, and nothing warns.
- The shipped levels do not show it. I checked:
  - Brunnen's walls run the full height on both sides;
  - every shipped gate's centre is a free place for a fighter (run, E14);
  - the bot finished every race.

**What would change it** (for the builder):
- Refuse, in the format's checks and the editor's, a wall or body that touches a wrapping edge without its match on the other side.
- Refuse a gate whose centre is in or near a wall or body, or whose pull is above the laden engine (see B5).
- Alternatively, make the wrap and the return look for a free place, as `Respawns` does for start points.
- Lab scenes that would have shown it are listed under N7.

## 5. Defects (Brister)

### B1. The soft cap brakes currents above 450 e/s and passes by gravity points

**What (run, E4 and E5).** `SpeedLimits.fallBack` lets speed above 450 e/s fall back with a time constant of 3 s everywhere except within a body's range. It does not know about zones or gravity points.
- **Currents.**
  - A current c with zone drag d settles at 450 + (c − 450)·3d/(1 + 3d) where no body is in range (computed). That fits the measured 539.9 for 600 and 899.4 for 1,200.
  - On Solvinden, a stone in the wind moves at 865–898 e/s for the first 6 km.
  - Within the planets' ranges the same wind carries at 1,154–1,236 e/s.
  - At the end of the race the speed falls back to 941 e/s.
  - The bot's top speed there is 933 e/s under Modern and 1,031 under Klassisk, which has no soft cap (E8).
- **Gravity points.**
  - A pass by an attracting point whose speed goes above 450 e/s leaves slower than it came: up to 112 e/s slower in my runs (strength 300, core 300).
  - A slow pass (150 e/s, 250 e off centre) is captured into an orbit that decays with every pass.
  - With the cap set out of reach, the same pass leaves at 149.98 e/s.
  - A body with the same pull changes nothing.

**Where.**
- `SpeedLimits.java` lines 50–59.
- `World.java` lines 479 and 522, which pass `bodies.inAnyRange` as the only exemption.
- `Bodies.java` lines 116–125.
- ADR `0054` line 18 says the cap "ignores gravity points … a gravity point's pull therefore cannot carry a ship past the cap. Whether it should is left for the customer." It does not say that a pass is braked and can be captured.

**Why it matters.**
- This is the fault of version 0.1, where the cap braked the sling, appearing again for two new sources of speed.
- FX_R04.15 forbids the cap to slow a pass by a body. A gravity point is "a source without a body" (FX_R07.03.03), so the letter does not cover it, but the intent does.
- A builder who writes a current of 1,200 gets 900 wherever no planet is near, and nothing in the editor says so.
- The lab's current scene uses 100 e/s and its gravity-point scene stays below 160 e/s, so neither can show this.

**What would change it.**
- Choice 1: exempt the inside of a zone with a current and the range of a gravity point from `fallBack`, as body ranges are.
- Choice 2: limit currents to the soft cap in the checks, and refuse attracting points that can take a pass above it.
- Either way, the customer should decide with these numbers. The lab should get a pass by a gravity point and a current above 450.

### B2. The predicted path ignores drag, currents, the soft edge and the wrap

**What (run, E4).**
- On Kanalen, the predicted 6 s path ends 599 e from where the ship really goes on average, and 1,123 e at worst. On Solvinden it is 1,569 e on average and 2,296 at worst.
- A fighter at rest at a gate in a current is shown a path of 0 e, or 895 e from gravity on Solvinden's gate 2. In the same 6 s it drifts 1,180–4,778 e.
- A racer comes back at rest at its last gate. In Kanalen's rapids and Solvinden's wind, that is where the drawn path is most wrong.

**Where.**
- `Prediction.java` lines 52–88 apply gravity, `fallBack` and the hard cap. They leave out the level's drag, the zones' drag and current, the soft edge's push (`World.java` lines 392–438) and the wrap.
- `GameView.java` lines 153 and 539–549 draw the path for every human player when the rules (Modern: `predictedPath: true`) and the player's settings allow it.
- The editor's probe and cursor readings use the same prediction (`PhysicsAids.java` lines 193 and 257–259).

**Why it matters.**
- FX_R04.21 (`klar`) asks for a path "under gravity" for the screen, the editor and bots. That is met in its letter.
- But `SpeedLimits` exists "so that a predicted path is the path the step then takes". On two of the five shipped race levels the game now draws a path that points the player 1–5 km wrong.
- The editor's probe (FX_R11.08) is the builder's tool for exactly these levels, and it is wrong in them too.

**What would change it.** Drag, current and the soft edge depend only on position and velocity, so `Prediction` can apply them in the same order as the step. The wrap can be applied too, or the path cut at the edge.

### B3. A dry racer is sent back after 2 s, even while it coasts to its gate

**What (run, E2).**
- `Race.stillDry` counts the steps with an empty tank. After `respawn.delay` (2 s) it brings the racer back, whatever the racer is doing.
- With the shipped values on a straight course of mine, a racer runs dry at 450 e/s, 1,583 e from the finish. Two seconds later it is 691 e (1.5 s) from the line. It is brought back 13,409 e to gate 1, with 5 s added.
- On Snålskjutsen, a racer whose tank empties 596 e above the fuel pad is brought back before it gets there. In a duel, where no rule brings it back, a dry fighter dropped from about the same height reaches the pad in 7.3 s.

**Where.** `Race.java` lines 142–153; `World.java` lines 258–262; ADR `0056`, line 53.

**Why it matters.**
- FX_R03.09 wants the free sling to be how one races on scarce fuel. Coasting on an empty tank is the stingiest way to fly, and this rule punishes it.
- FX_R03.15 says fuel is refilled on pads. A dry racer cannot glide down to one.
- The rule was made to free a racer that is stuck (level critic, H2), but it also catches a racer that is not stuck. The level critic's second round (`banor-runda-2.md`, N10) saw the same from the level side and left it to the customer. I make it a defect because it goes against the intent of a requirement the wave is meant to meet.

**What would change it.** Bring a dry racer back only when it makes no progress. For example: its speed is below the landing speed for the delay, or its predicted coast reaches neither the next gate nor a pad. The level critic's H3 (Solvinden) asks for a "no progress" rule as well.

### B4. Scarce fuel is not scarce

**What (run, E1, E2 and E3).**
- The numbers are in section 1. The racing bot ends Snålskjutsen with 16.3 of 30 units. Its time is the same with plenty of fuel, and the same without sling bonuses.
- The bot runs dry with a tank of 12 units (a share of 0.12), but not with 15.
- The lab compares a scarce tank's 6,000 e/s with a sling's 66 e/s. The comparison is right in kind: a scarce tank holds about 90 slings.
- At the soft cap the engine burns its full rate and adds no speed along the path (N4). That makes the tank last less in the hands of someone who holds the gas, but it does not reward slings.

**Where.** `tuning.json`: `fuel.scarceShare` 0.3 and `fuel.engineRate` 1. `snalskjutsen.json` (sling bonus 0.35, pads with fuel).

**Why it matters.** FX_R03.09 is `pågår`, which is right. It cannot become `klar` until the tank, the engine's rate or the course make the sling worth taking. The level critic's B4 stands after the pad fix.

**What would change it.** This is the customer's decision F in the playtest protocol. These numbers are for that decision:
- a tank of about 10 units binds for this bot;
- a scarce tank holds about 90 slings.

Making the tank smaller makes B3 bite more often. B3 should be settled first.

### B5. The 200 e/s² fighter is assumed in three places, but every player starts at 163

**What.**
- **The start check (run, E13).** I put a start point on a planet where the pull is 173 e/s². `Simulations.check` with laden pilots and the editor's check both return no problems. The laden fighter (the menu's default) is 0.0 e off the ground after 5 s at full gas; a bare one climbs 984 e.
- **The menu (read).** Every player starts with the afterburner and four bombs, which gives 13.5 and 163 e/s² (`DuelSetup.java` lines 134–136 and 210; ADR `0060` line 82).
- **The flight lab (read).** Its ship flies at the tuning's 200 e/s² (ADR `0060` line 69). The new scene shows 163 for the laden fighter, but not that this is what players fly.
- **The editor's aids (read).** `PhysicsAids.fighterAcceleration` is the bare fighter with a full tank (line 43). FX_R11.07 draws the border where the pull equals the Fighter's acceleration, so it draws it at 200 rather than 163.

**Where.**
- `LevelRules.java` lines 116–127: `engineForce / totalMass(fuel)` leaves out the pilot's equipment and rounds, which ADR `0060` added to the mass.
- `Ships.java` lines 204–206 have the mass that the game itself uses.

**Why it matters.**
- FX_R07.09 (`klar`) asks that a start point where the pull exceeds the Fighter's acceleration gives an error, "not an unplayable level". With the load, it does not.
- Chapter 21's first starting value is the Fighter's 200 e/s². Chapter 4 sorts bodies by their pull as a share of it: 0.3–0.6 is landable and 1.0–2.5 is a sling body. For the default player every share is 23 % higher:
  - Flyglabbet's planet goes from 0.40 to 0.49;
  - Snålskjutsen's planets go from 0.50 to 0.58 with its scarce tank, and to 0.61 with a full one, at the top of "landable";
  - a sling body of 250 goes from 1.25 to 1.53.
- The customer tunes in the lab at 200 and plays at 163. The difference of 18.5 % is as large as the lab's own tolerances on guide values (15–20 %).
- No shipped start point is affected; the strongest pull at one is 76.9 e/s².

**What would change it.**
- The start check should use each pilot's real mass, as the game does.
- The customer should decide what the fighter flies by default: a lighter default load, or an engine force of about 2,700 so that the laden fighter makes 200.
- The lab and the editor should fly what the game's default flies, or say which they fly.

## 6. Notes (Noteringar)

- **N1. The level's drag dilutes a zone's current.**
  - Two drags settle on c·d_zone/(d_zone + d_level) (computed).
  - Kanalen's 450, 300 and 150 e/s carry at 409, 257 and 112 e/s, which is 9 %, 14 % and 25 % short (run).
  - This follows from ADR `0054` ("added after the level's"), but a builder reading "150" will not expect 112.
  - The editor could show the speed a zone really carries at.
- **N2. A current that runs into a soft edge holds ships at the edge.**
  - In a 10-minute run of my W5 level (run, E10), 85 % of the steps that ships spent beyond the field were at the end of a current of 600 e/s that meets the soft edge. The current pushes out and the edge pushes back.
  - A dry ship there stays for good.
  - Solvinden's wind stops 3,000 e short of its edge, so a finished racer can still be carried out and back across the edge (computed, not run). Fuel is unlimited there, so no racer is stuck.
- **N3. Currents have no upper limit** (`LevelChecks.java` lines 140–147).
  - A current of 5,000 e/s with drag 10 passes the checks.
  - The view then reports a ship at 1,780 e/s and shots at 2,380 e/s, though each step stays at 12.5 e (run, E9).
  - This adds to my W4 N2: speeds above the hard cap in the view.
- **N4. Fuel is burnt for nothing in two cases** (read: `Abilities.java` lines 54 and 61–65).
  - At the soft cap, full gas burns 1 unit a second and adds no speed along the path. In E2's straight course the racer reached 450 e/s after about 2.6 s and ran dry at 30.0 s, so about 27 of its 30 units bought no speed (computed from the run).
  - The brake burns 1 unit a second while held, even landed: 100 → 90 in 10 s (run, E11). On an equipment pad, holding the button after the swap burns as well.
- **N5. FX_R05.03's margin is smaller with the load.**
  - A hit moves the laden fighter 2.22 e/s at rest.
  - The push comes from the relative speed (`Combat.java` lines 287–293). A laden target flying away from the shooter at more than 60 e/s gets less than 2 e/s per hit. Bare, the limit was 160 e/s (run, E9).
  - Shots slowed by drag push less again. On Kanalen, a shot from a shooter at rest gives a laden fighter less than 2 e/s of push after about 1.05 s of flight (computed from 600·e^−0.1t).
- **N6. The load costs acceleration only, and the default is the heaviest.**
  - Turning is the class's.
  - Fuel is 9 % of the bare fighter, so the fighter gains up to 10 % as its tank empties (200 → 220; laden 163 → 176). A scarce tank starts it 6.8 % quicker than a full one (213.6).
  - This is as chapter 3 asks ("the mass changes while one plays"). The customer should know that the playtest's comparison of turning will show nothing.
- **N7. The lab's new scenes.**
  - In "Vapen, bomben och lasten", only slot 0 ever throws a bomb, because `(t + slot·30) % 240 == 0` with t below 120 holds only for slot 0 (`WeaponsScene.java` line 256). Run (E12): it threw 4 bombs, the others none. The match does have 340 shots, 6 explosions, 9 hits and 2 asteroids destroyed.
  - In "Banans värld", the fuel row multiplies by `ship.thrustAccel` (200, `WorldScene.java` line 193) rather than the fighter's real 172–214 e/s². The measured totals are 5,219–6,505 e/s against the 6,000 the lab reports.
  - Neither scene draws a plot.
  - Scenes that would have caught this wave's findings:
    - a current above 450 and a pass by a gravity point (B1);
    - the predicted path against the path taken in a current (B2);
    - a wrap into a wall (H1);
    - the same run twice with zones, gravity points, pads and each kind of edge.
- **N8. Gravity points are left out of the escape speed** (read).
  - `Bodies.escapeSpeedAt` (lines 89–103) sums bodies only. The engine's limit (`World.java` line 477) and the editor's cursor readings of escape speed and circular speed (`PhysicsAids.java` lines 214–234) ignore gravity points.
  - Near a gravity point the editor will show an escape speed of 0. I did not run that reading.
- **N9. Gravity stops at a wrapping seam.**
  - A planet near the seam pulls 28.9 e/s² on one side and 0 on the other, so a ship gains or loses the well's energy by crossing (run, E7).
  - ADR `0052` says gravity does not reach across the seam. No check warns a builder who places a body near a wrapping edge.
- **N10. A dry ship in a duel is never brought back**, and no rule set has a time limit.
  - On plenty no bot tank ran dry (E3).
  - On scarce, 4 tanks ran dry on Månringen and 2 on Gruvan in six matches each. One dry ship drifted for 234 s.
  - The telemetry review's D1 shows the bot-against-bot form of this.
- **N11. W4's open points.**

  | W4 point | Now |
  |---|---|
  | B1 bomb throws its thrower | **Answered.** The lab: the thrower gets 157, 85 and 6 e/s against the target's 184, and takes 4.4, 0 and 0 damage against 25.7, at 60, 150 and 280 e. 157 e/s into a wall is 38 damage (computed) |
  | B2 own shots turned back | **Answered** (run, E11). I fired for 1 s, then set off the bomb's, the medium and the large wave 300 or 600 e ahead, at mass 11 and 13.5: 0 own hits in all 12 cases |
  | B3 jet misses large objects | **Answered** (run, E11). A stone of mass 400 touching the tail gets the full push, 0.092 e/s in two steps, at every radius from 5 to 100 |
  | B4 no lab scene for W4 | **In part.** The cannon, the bomb's thrower, weapons twice and the load are covered. Waves by size, the jet, collisions with loose objects and the shooter's risk at an asteroid are not |
  | N1 wave sizes | The bomb (2,500 over 250 e) now falls 10 per e against the waves' 2. Its greatest push on a fighter, 227 e/s bare (computed), is below the 380 e/s that a wall needs to kill |
  | N2 speeds above the hard cap in the view | Still there. Zones add a way (N3) |
  | N4 waves ignore the self-hit and friendly-fire rules | Still open by `0055`. I did not run it again |
  | N6 recoil past the soft cap | Unchanged in the code (`Combat.java` lines 146–150, read) |
  | N3, N5, N7, N8, N9 | Not checked again |
  | N10 shrapnel at a full level B | Fixed by `0055`. I read it and did not run it |

## 7. Not checked

- How any of this looks, sounds or feels. That includes whether a 163 e/s² fighter is fun, and whether the currents can be read on screen.
- State sums on other operating systems.
- `./gradlew perf` and the soak. I left both to the telemetry review.
- A person racing on scarce fuel: how often they run dry, and whether B3 bites in practice.
- The editor's cursor readings near a gravity point (N8): read, not run.

## 8. The gate

**H1 must be fixed before the gate.** A check in the format and the editor is enough: walls and bodies at a wrapping edge, and the places gates give back. After that, a lab scene or test with a wrap into a wall should show that nothing stays inside one.

- **B1, B2 and B3** are faults in how W5's new rules meet the old ones. They belong in this wave.
- **B4 and B5** need the customer's word:
  - how scarce scarce is (decision F);
  - what the fighter flies by default.

  The start check in B5 is a plain fault and can be fixed now.
- The Noteringar can wait. N1, N2 and N9 are worth putting in the editor's checks or texts while the editor is fresh.
