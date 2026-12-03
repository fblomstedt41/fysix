# W7: level and mission review (the tutorial and the campaign of ten)

Reviewed: commit `b99de43` (tip of `w7`), 2026-12-03. Reviewer: the level and mission critic. Nothing but this report was written; the probes were temporary tests, removed again (`git status --short` shows only this file).

## Verdict

**The gate must not be passed as the missions stand: five of the ten campaign missions are won by a shortcut that leaves out what the mission is there to show** (Snålskjuts, Tjuven, Bärgning, Krökta skott, Slungan), each shown by a scripted pilot holding only player 1's keys. No mission locks in the strict sense (every one ends), but the clock hides dead states of up to 171 s that the chaos run counts as a pass. The tutorial cannot lock by anything I found; its fifth step's hint does not work.

| Grade | Count |
|---|---|
| Obstacle | 5 (H1–H5) |
| Defect | 10 (B1–B10) |
| Note | 12 (N1–N12) |

## What was run, what was read, what only a person can judge

**Run, in the worktree:**

- `./gradlew :client-core:test` for `OvningenTest`, `SlunganTest`, `SnalskjutsTest`, `BudetTest`, `BogseringenTest`, `KroktaSkottTest`, `SamlarenTest`, `RivningenTest`, `BargningTest`, `TjuvenTest`, `KometenTest`, `ShippedMissionsTest`, `ShippedMissionChaosTest`, `ShippedLevelsTest`: 49 tests in 14 classes, all passed. `ShippedMissionsTest.everyShippedMissionOpensInTheEditorWithoutAProblemAndIsSavedBackAsItsFiles` is the editor's check (`LevelCheck.check` with the mission) of every level: it lists nothing.
- `./gradlew :client-core:slowTest`: the chaos run of 100 seeds of 60 s, passed in 70 s. For the tutorial that means won by the script in 100 of 100 (the test fails otherwise).
- **Nineteen probes of my own**, as a temporary test class beside the mission tests, each a `MissionRun.Match` on the shipped data flown by a `MissionPilot` built from `Flight`'s manoeuvres (so: player 1's keys through the game's own mapper, nothing set by hand in the world). The class is removed; each probe's rule and numbers are given with its finding, so that it can be flown again. Their outputs lay in the session's scratch folder and are not kept.

**Read, not run:** the mission and level files; `docs/adr/0067`, `0068`, `0073`, `0075`, `0076`; `Mission.java`, `SpeedLimits.java`, `Abilities.java`, `Combat.java`, `Resets.java`, `Respawns.java`, `LooseCollisions.java` in `sim/internal`; the scripts (`MissionScripts`, `Flight`, `Sling`, `Glide`, `FireStand`, `CurvedFire`); the pause menu's texts. **Nothing was flown under the rule set Klassisk.** The eleven older levels were not flown; I read W7's diffs of the simulation for rules that touch them (N12).

**Only a person can judge:** whether a beginner completes the tutorial without help; whether the missions are fun and fair; how hard each really is by hand (my figures below are windows measured with a machine, and my reading of them is an estimate, said so each time); the star limits; how the levels look; sound.

## A row per mission

"Person" is my estimate from the measured windows, not a playtest. "Lock" means a state that neither ends nor can be won.

| # | Mission | 1. Is the role real? | 2. By a person (estimate) | 3. Lock | 4. Departures | 5. Place in the order | 6. Texts |
|---|---|---|---|---|---|---|---|
| 0 | Övningen | Yes at the sling step: 695 and 629 e/s at the gate against the engine's 450 | Steps 1–4 and 6 forgiving; step 5 is where a beginner stops (B6) | None found; won after chaos 100 of 100 | Brake step without the brake, rotation as a target: both fine for a beginner. Klassisk: B10 | First: right | At most 123 characters; keys only in the briefing, which cannot be read again (B7) |
| 1 | Slungan | Yes for the engine (450 without the moon, 604 with). **Bypassed by a bomb: H5** | Fair: the pass may be 209–434 e from the moon's middle; three more passes after the first | None; a dry ship drifts to the clock (B1) | Klassisk: B10 | Right after the tutorial's sling | Good |
| 2 | Snålskjuts | Yes for the engine (377 e/s straight, 554 round the giant). **Bypassed by the cannon's recoil: H1** | Fair: first push 0.7–1.1 s, second burn from 2 000 e inbound on (N4) | None (one life, every failure ends it) | – | Right | Good; the ship starts with its nose the wrong way for "knuff söderut" (N9) |
| 3 | Budet | **Weak: the planet is flown round outside its pull with three stars (B4)** | Easy to fair | None | – | First use of the tether: right, and taught in its briefing | Good; Enter named with a reservation |
| 4 | Bogseringen | Mass: yes (the rope, a third of the engine). **Gravity: at most 2.5 e/s² in the scripted run (B5)** | Fair; the rope breaking is not told (known) | None | Wreck put back and not the end: acceptable | Right | Good |
| 5 | Krökta skott | Yes for shots. **Bypassed by ramming the turret: H4** | Very hard: the aim is 0.65° wide, or 9 e of standing place | None in the strict sense; **171 s stranded on the planet (B1)** | No-fire zones as "cannot be seen": acceptable fiction, but the turret can be flown to | **Too early (B8)** | Good |
| 6 | Samlaren | Yes for the collecting. **Won by a ship the giant took (B2)** | Hard: an orbit within about 20 e of the ring at 477 e/s | None; the atmosphere works as meant | Crystals that lie still: fine | Late: right | Its text on a lost ship invites B2 |
| 7 | Rivningen | Yes: the chain is the only way in (tests run) | Fair, once the bomb's key is known (B7) | None; a life lost gives three new bombs | No gravity, said by the level ("none"); the wave through walls is told in the briefing; **the goal to get clear is hollow (B3)** | Could come earlier (B8) | The bomb's key is named nowhere (B7) |
| 8 | Bärgning | Yes once the capsules fall. **Bypassed: the capsules never fall (H3)** | Fair to hard: 36, 57 and 91 s | None | **Capsules sent out on arrival is the hole (H3)** | Right | Good |
| 9 | Tjuven | Yes for a glide. **Bypassed by shooting the guards: H2** | Hardest: 14 of 915 nose-and-burn pairs from the start glide in | None; a glide that misses ends by sight, the planet or the clock | – | Last or next to last: right | Good; the path shown is 6 s of a 20 s glide (known) |
| 10 | Kometen | Yes: the comet's pull sets the ship down and holds the probe | Fair: it lands from half the comet's speed (N1) | None | "Landed inside a zone": fine | **Easier than its place (B8)** | Good |

## Each level and mission

**Övningsfältet / Övningen.** The level says "sling" and means it: Järnklotet (130 e/s² at 280 e, bonus 15 %) takes a ship at full thrust through the gate at 695 e/s when the nose is fixed 350 e beside its middle and 629 e/s at 500 e beside; aimed 800 e beside or more, the ship misses the gate or comes too slow and must go round again. Nothing in the level pulls harder than the engine. The mission's six events each fire once on a goal that is reached once, the target is anchored, the lives are 99 and the fuel unlimited: I found no way to lock it, and the chaos run wins it every time. Its weakness is the fifth step (B6) and that the keys are told once (B7).

**Månporten / Slungan.** "Sling", and real for the engine: with the moon 2 800 e away the ship passes the gate at exactly 450 e/s; behind the moon at 604. The corridor is wide (nearest the moon's middle 209 e: 627 e/s; 434 e: 548 e/s; 506 e: 531 e/s, too slow; 177 e: grazed, 87 points of damage). The moon passes the gate at about 22 s, 92 s, 162 s and 232 s (the scripted run's pass and the 70 s lap; not timed by me). One bomb replaces the moon (H5).

**Jätten / Snålskjuts.** "Resource", and real for the engine: all the fuel burnt straight north comes to the lane at 377 e/s. The intended flight has a generous second burn. The cannon makes the fuel limit meaningless (H1).

**Budvägen / Budet.** "Obstacle", but the planet's pull ends 400 e short of the field's north and south edges, and the way round outside it costs 12 s (B4). The cargo's mass and swing are real. No lock: a broken box ends the mission, a lost one is put back.

**Blyklotet / Bogseringen.** "Obstacle". The mass is real: by the builder's sum the engine gives 51 e/s² with the wreck, and a rope yanked breaks (tests run). The planet is a slow clock and no more for a pilot who goes at once (B5).

**Skuggsidan / Krökta skott.** "Resource": straight fire hits nothing and bent fire does (tests run). But the turret is a thing in the world with a hull of 60, and a ship is too (H4). The planet strands a ship that touches it gently (B1).

**Kristallringen / Samlaren.** The level's field says "sling" where its description says an orbit (N10). The orbit is real: asked to circle at 1 125 e the pilot took 9 crystals in a minute; at 1 095 e, 2; at 1 145 and 1 155 e, none. Once in the ring's orbit the ship stays there with no key held (it circled for 150 s untouched). The atmosphere ends a ship that sinks, as meant. The way home can be skipped (B2).

**Depån / Rivningen.** "None", and there is no body: consistent, and FX_R01.08 is met by saying so. The chain works by the wave's rules (tests run). The last goal asks nothing of a whole ship (B3).

**Härden / Bärgning.** "Obstacle": the star is the clock once the capsules are out (tests run). They need never be sent out (H3).

**Spärren / Tjuven.** "Resource": for a ship that glides, only the planet turns it. The guards neither hear guns nor answer fire (H2).

**Kometbanan / Kometen.** "Resource", and real: the comet's pull catches a ship that is roughly with it and holds the probe. The best-built of the ten by my probes: no shortcut found, no dead state found.

## Findings

### Obstacles

**H1. Snålskjuts is won without the giant, on the cannon's recoil.**
- *What:* the cannon pushes the ship back by each shot's momentum (`sim/internal/Combat.java` 147–152), costs energy that comes back by itself, burns no fuel, and is not held by the soft cap, which limits the engine's push only (`SpeedLimits.addThrust`).
- *Probe and numbers:* (a) control: 2.4 units burnt straight north, then nothing: 377 e/s at the lane's line, lost at 34 s. (b) the same burn, then the nose turned against the flight and the fire key held: 44 shots, **468 e/s at the lane, won with three stars in 13.3 s** (the scripted flight round the giant takes 35 s). (c) **no fuel at all**: fire held with the nose north until the predicted path clears the giant by half its radius, then the nose kept against the flight and fire held: 237 shots, 489 e/s at the lane, **won in 57.8 s with 0.00 fuel burnt**, two stars.
- *Why it matters:* "Rakt på räcker det inte" is false, and (b) is easier than the mission: two keys, no timing.
- *Proposal:* a zone that forbids fire over the whole of `levels/jatten.json` (data only), and the ship started without bombs (`"rounds" : [ 0, 0 ]`). The same for every mission that rests on what the engine cannot do (H5), and for the tutorial's east half. The deeper question, whether recoil and blasts should give speed above the soft cap at all, is for the customer.

**H2. Tjuven is won with the engine, after the guards are shot from where they neither see nor hear.**
- *What:* the goal Unseen counts a guard only while it is in play, and only the engine or afterburner as heard (`Mission.java` 796–816, `burning` at 800). The guards stand on their posts and do not answer fire from outside them. A guard shot down does not come back.
- *Probe and numbers:* from the start to (250, 3 078), nose east, the engine on for 340 e (it is off before the west guard's 1 800 e), then gliding at about 300 e/s with fire held: the west guard gone at 16.5 s, the north one, in line behind it, at 20 s; the same from (3 900, 2 900) southward for the third; then flown into the vault with the engine. **Won in 38.6 s, two stars, no damage, "ohörd" reached, the planet never rounded.** The north guard moved 60 e while hit; none fired.
- *Why it matters:* the mission's whole idea is left out, and by an easier flight than the glide: the targets lie dead ahead on a straight line outside every pull.
- *Proposal:* forbid fire on the level (a zone over all of `levels/sparren.json`), which also takes away steering a glide by recoil (not flown by me, but nothing forbids it). Whether a guard should hear guns is a question for the mission format.

**H3. Bärgning's capsules need never fall: one shot out of the liner's zone before the ship comes there, and the star does nothing.**
- *What:* the capsules are sent out by the event `ute` (`missions/bargning.json` 101) when the player enters `vid Aurora` and the counter `räddade` is 0. A capsule left in the sick bay first makes the condition false for good.
- *Probe and numbers:* the ship flew round the zone to (2 150, 1 187), east of it, and fired three single shots west along the liner (two hit; the capsule's hull 91). A capsule drifted west at 8 e/s and left the zone; the ship, waiting at (1 050, 1 187) outside it, hooked it there and left it in the sick bay at 83 s. Then the mission's own script fetched the other two from beside the liner. **Events fired: `början`, `räddad` three times, `en`, `två`; never `ute`. No capsule was ever nearer the star than 2 806 e (its pull reaches 2 500). Won in 113.8 s with two stars.**
- *Why it matters:* this is the departure of question 4 ("sent out when the ship reaches the liner"), and it is what opens the hole. The star's order and times, the mission's idea, never come into play.
- *Proposal:* send the capsules out on any of three triggers, guarded by a flag instead of the counter: the player enters the zone; a capsule leaves the zone; a time (say 25 s). Or forbid fire on the level and start without bombs, which closes the way I flew but not a capsule pushed out by other means.

**H4. Krökta skott is won without a shot, by flying into the turret.**
- *What:* a turret is a loose object with a hull of 60 (`levels/skuggsidan.json` 168); a ship that strikes it hurts both by the speed over 20 e/s times 0.3 (`LooseCollisions.java` 277), 129 points at 450 e/s. The mission is over the step the turret falls, and a ship lost with a life left does not lose it.
- *Probe and numbers:* steer for a point 165–215 e above or below the planet's middle, then straight at the turret, asking for 450 or 600 e/s; 44 runs of three lives each. **9 runs won, the player's shots 0 in all of them.** The fastest: **won at 4.0 s on the first life** (over the rim at 195 e; the scripted run takes 15.4 s); in one the ship lived (hull 34, three lives left, 8.7 s). The rest were shot down three times.
- *Why it matters:* gravity's part, the bent shot, is left out. It is no sure thing (one run in five with a crude pilot), but three lives make it three tries a start, each of some seconds, against an aim 0.65° wide.
- *Proposal:* one of: the turret on the planet's ground or in a niche a ship cannot reach; a damaging zone round it; a hull that a ship's impact cannot take in one blow; or the mission lost when a ship is lost (one life).

**H5. Slungan's gate is passed without the moon, on a bomb's blast.**
- *What:* the mission starts with full magazines (`missions/slungan.json` 9: four bombs). A blast pushes a ship, and that push is not the engine's, so the soft cap does not hold it.
- *Probe and numbers:* the ship waits 700 e before the gate until the moon is on the far side of its planet (never nearer than 2 790 e in the run); nose 4°, 6° or 8° off the line to the gate; thrust to 120 e/s, the bomb let go ahead, full thrust on past it; the bomb bursts two seconds later just behind the ship. **At the gate 573, 559 and 549 e/s (asked: 540): won.** The same runs without the bomb: 450 e/s, not won. The timing is narrow: of sixteen runs with a bomb three won, and one came through at 537; let go at 140 e/s or more the ship reached 493–576 e/s but was back at 450 at the gate.
- *Why it matters:* "motorn räcker inte, så månen måste användas" is not so while the ship carries bombs. It is the hardest of the five to do by hand, and I grade it by the rule given (a shortcut shown), not by how likely a player is to find it.
- *Proposal:* `"rounds" : [ 0, 0 ]` in Slungan (and in the tutorial, whose last step has the same gate; not flown there).

### Defects

**B1. A ship that cannot lift, or is dry, waits for the clock: up to 171 s shown.**
- *Krökta skott:* a ship let go at rest 315 e or 400 e west of the planet's middle falls, lives through the knock (hull 22 and 2), and stands landed on the planet's west face from 9 s to the clock at 180 s, with three lives. It cannot lift (700 e/s² against 165, or 330 with the afterburner), cannot fire (it is in a jammed zone), and the turret does not see it. Let go 500 e out it is destroyed and comes back.
- *Slungan:* a ship that has burnt its fuel drifts between the soft edges until 240 s (215 s in my run, which burnt the tank on the afterburner). The same holds for every mission but the tutorial.
- *What is and is not so:* this is not a lock by the letter, since the clock ends it, and the pause menu has "Avbryt matchen" (read in `assets/text/sv.json` 95–96; it has no "start again"). But it is exactly the state the chaos run cannot see: it only asks that the mission is over when its time is up.
- *Proposal:* bring such a ship back in a mission as the race and the waves do (`0073`'s question 6), or, with data only, a damaging zone on the ground of every body that pulls harder than the engine (Månen, Jätten, Skuggsidan's planet, Smygklotet), as Samlaren's atmosphere already does.

**B2. Samlaren is won by a ship the giant took.** Probe: the script's orbit until six crystals are held (26 s), then the brake's key and nothing else: the ship sank, was destroyed at 29 s, came back at the base with the crystals, and the mission was **won at 30.2 s, one star, two lives left**: sooner than the scripted run (38.8 s) and without the way out, which is the hardest part by hand. Two of three lives can be spent so. The text `slukad` (`missions/samlaren.json` 29) says the crystals are kept. *Proposal:* an event that ends the mission lost when the ship is destroyed, or one life, or say plainly that the idea's "utan att sugas in" is not asked.

**B3. Rivningen's goal "Klara dig undan reaktorns tryckvåg" asks nothing of a whole ship.** Probe: after the bomb the ship flew toward the wall and stood 160 e west of it, 757 e from the reactor: thrown to 563 e/s, 63 points of damage, alive, **won** (one star). A ship that has just bombed the west wall cannot be nearer the reactor than 600 e when the chain goes. And by `Mission.java` 536 a ship destroyed with a life left still counts (the known departure; not flown to that end). So the goal only costs stars. *Proposal:* with what the format has: a flag set when the reactor goes, and an event `playerDestroyed` with that flag that ends the mission lost; and a reactor that does destroy at the wall, if getting clear is to mean something.

**B4. Budet's planet can be left out with three stars.** The pull's range is 1 400 e round (3 200, 1 800) on a field 3 600 e high. Probe: box hooked as the script does, then by way of (1 700, 3 330) and (4 700, 3 330) at 150 e/s: **most pull on the box 0.00 e/s², won in 53.1 s with three stars and the box unhurt** (limits 55 s, fuel 9; the script's own way: 40.5 s, most pull 29 e/s²). *Proposal:* a range that spans the field (1 800 e or more), or the three-star time under 50 s.

**B5. In Bogseringen gravity is not felt by a pilot who goes at once.** Measured in the scripted run: hooked at 14.9 s, 2 004 e from the planet, where the pull is 2.27 e/s²; the most pull on the wreck while towed 2.49 e/s². Left alone the wreck is pulled at 5.6 e/s² after 30 s and 13 after 35 s. The line where the tow cannot hold (441 e) is never near. *Proposal:* start the wreck deeper or already falling (an event can move it, as `nedslag` does), so that the hook comes where the pull is a real share of the 51 e/s².

**B6. The tutorial's fifth step tells the beginner something that does not work.** The text (`missions/ovningen.json` 30): "Sikta bredvid planeten, så böjer den banan." Probe: from the step's checkpoint, at rest, nose at a point 300, 400 or 600 e beside Klotet's middle, thrust to 80, 110, 140, 170, 200, 250, 300 or 400 e/s, then nothing for 90 s. **One of the 24 flights made the lap** (140 e/s aimed 300 e beside, after 55 s and a graze of the ground); the others landed on Klotet, struck it, or left for the far end of the field. The speed gravity bends into a circle there is 60–100 e/s (my sum from the level's values, 400–1 000 e out), and the engine gives that in half a second. *Proposal:* say the speed and the hand: for instance "flyg sakta, under 100, och styr runt Klotet med korta gaspådrag" (the lap counts anywhere within 1 300 e, flown with the engine or not).

**B7. Keys the player needs are told once or not at all.**
- The bomb's key (minus, in the shipped settings) is named in no briefing and no text, and the tutorial does not teach bombs; Rivningen cannot be won without it.
- The map and the predicted path are named nowhere; Snålskjuts and Tjuven lean on them.
- The tutorial's five keys are in its briefing only; the steps say "skjut" and "använd bromsen" without them, and the pause menu has no way back to the briefing (read, not run). A beginner who forgets "punkt skjuter" stands at step 1.
- *Proposal:* `0073`'s question 3 (a placeholder the board fills with the player's key) answers all three; until then, the shipped key with the reservation Budet's briefing has, in Rivningen's briefing and in the steps' texts.

**B8. The order puts the second-hardest mission fifth, in a chain with no way round it.** By the measured windows (the row table) I estimate, easiest first: Budet, Bogseringen, Slungan, Snålskjuts, Kometen, Rivningen, Bärgning, Samlaren, Krökta skott, Tjuven. The shipped order has Krökta skott fifth (`assets/campaigns/stjarnvagen.json` 11), and each mission is opened only by the one before, so a player who cannot find a 0.65° aim sees no more of the campaign. Kometen, last, lands from half the comet's speed. *Proposal:* keep Slungan, Snålskjuts, Budet as they are (each uses what the tutorial or its own briefing teaches), then **two branches from Budet, as the two builders first had it**: Bogseringen → Kometen → Bärgning → Samlaren, and Rivningen → Krökta skott → Tjuven. The campaign format's `after` carries it. This is an estimate until the playtest.

**B9. The first seconds of Slungan decide its third star, and the chaos run proves less than its name for three missions.** Two things the tests cannot show:
- The three-star time of Slungan is 30 s and the moon's first pass is at 22 s; the next is at 92 s. So the third star needs the first pass, and the run for it must start about 10 s into the mission (my sum: 4 770 e to fly). Krökta skott's 23 s and Tjuven's 37 s likewise allow one try that is right at once. These are stars for knowing the answer (N6).
- In Snålskjuts, Tjuven and Krökta skott the script almost never takes over after the chaos (0, 3 and 8 of 100 by the builders' count; not counted again by me). "Always ends" is shown there, but only because the clock ends them; that they can still be won from a disturbed state is not shown, and B1's stranded ship is such a state.
- *Proposal:* say so where the run is described, and add to the run a rule for a ship that has stood landed on a body it cannot lift from for more than a few seconds.

**B10. Every mission can be started under Klassisk (read, not run).** No soft cap: the tutorial's sling step and Slungan's gate ask nothing of gravity (the audit's measurement, `docs/waves/W7/krav-oberoende-a.md`); walls kill and no path is predicted, which bears hardest on Tjuven and on the walled edge of Krökta skott. *Proposal:* the setup offers no rule set for a mission, or the mission fixes it (`0073`'s question 4). Until then nothing shown above holds under Klassisk.

### Notes

- **N1. Kometen's landing is kinder than its briefing.** Probe: the ship brought 200 e ahead of the comet on its way at 0.5, 0.7, 0.85 and 1.0 of the comet's speed, then engine off and the nose kept away from the comet: landed after 2–6 s each time, the goal reached, 19, 8, 4 and 0 points off the shield. "Håll dess fart" need only be half true.
- **N2. Tjuven's window, measured.** Where the script lets go (188 e/s), the glide ends in the vault for headings about 3° wide, and at a fixed heading 5 % more or less speed already misses. From the start point at rest, with the nose 0–60° from east a degree apart and the burn 0.90–1.60 s in steps of 0.05 s: 14 of 915 pairs glide in, in a band where a degree of nose answers 0.05 s of burn. A miss ends on the planet (the ship comes back, a new try), in a guard's sight (lost) or on the wall. My estimate: the mission fewest players will finish.
- **N3. Krökta skott's window, measured.** From the script's first stand, 1 044 e from the mast: headings from 7.70° to 8.35° off the straight line hit, 0.65° in all; with the nose held, the ship may stand 5 e to one side and 4 e to the other. The scripts bring the nose there with taps of one frame (0.6°, `Flight.turnFine`); a hand's tap is longer. A person would have to drift across the window with the fire key held. Estimate: very hard, and three stars (23 s) out of reach.
- **N4. Snålskjuts' window, measured.** First push south of 0.9 or 1.1 s, and the rest burnt along the flight from anywhere between 2 000 e inbound and past the nearest point: three stars; with 0.7 s, from 2 000 to 1 200 e inbound. 0.3 s falls into the giant; 0.5 s wins only if the second burn starts 3 000 e out; 1.3 s and more comes to the lane at 379–404 e/s. The display shows the fuel in whole numbers.
- **N5. The scripts with coarse hands.** With the script's keys allowed to change only every tenth of a second, six scripts still win (Bärgning 76 s, Bogseringen 40 s, Budet 48 s and Slungan 23 s with three stars; Kometen 67 s and Samlaren 48 s with two); Krökta skott, Rivningen, Tjuven, Snålskjuts and the tutorial do not. That says which scripts rest on single-frame taps and exact burns; it is not a model of a person, who plans ahead where a delayed rule cannot.
- **N6. The star limits.** With keys a tenth of a second coarse the machine is already within 7–15 % of the three-star time in Bärgning, Bogseringen and Budet and past a limit in Kometen (67 s against 62) and Samlaren (fuel 13.0 against 12). My estimate: three stars will be rare by hand everywhere, and are a matter of knowing the answer in Slungan, Krökta skott and Tjuven. The two-star limits (1.6 to 3.3 times the three-star) look fair. Set them from the playtest, as `0076`'s question 5 asks.
- **N7. What the chaos run cannot see.** A state that the clock will end but that cannot be won (B1; bombs all thrown away; a dry tank); a mission without its idea (H1–H5); anything that needs a sequence random keys do not make (a capsule delivered before the liner is reached; a probe left at the drop before the landing); a required goal other than Destroy that has lost what it needs.
- **N8. Two things `0073` says that I saw otherwise.** "Nothing can land softly on a body that pulls harder than the engine": the ship stood landed on Slungan's moon (shield 37 of 50) and on Krökta skott's planet. "A ship that comes to rest on the moon cannot lift": with the afterburner pressed anew each half second it lifted and left the moon's pull, for 50 units of fuel in five seconds.
- **N9. Snålskjuts starts the ship with its nose north** (`levels/jatten.json`, spawn heading 90°) and tells it to push south: 0.7 s of turning while it falls. A heading of 270° would make the first step the push itself.
- **N10. Names and fields.** Two different planets are called Blyklotet (Bogseringen's, radius 300 and 110 e/s²; Krökta skott's, radius 150 and 700 e/s²). Kristallringen's `gravityRole` is `sling` where its description says an orbit holds the ship up.
- **N11. A thing put back is not kept out of a body** (`Resets.java` 134–146 asks only for ships and loose objects; read, not run). Kometen's probe is put back on the comet's own path; if that happens while the comet covers the place (1.15 s of each 60 s lap) it is lost and put back step after step, with its text each time, until the comet has passed, and then waits a lap. An end, not a lock.
- **N12. The older levels.** W7's changes to the simulation that I read touch them in one way a player can use: the tether has a key in every mode and hooks another ship within 80 e (`0068`). Aerobatics points are scored, and nothing else in their rules changed that I found. Not flown; the reference sums changed, by `0068` for the new tuning values.

## The questions asked, in short

1. **Is the role real, and is the shortcut ruled out the only one?** No, in five missions: H1–H5; and weakly so in two more: B4, B5. The shortcuts tried that did **not** work: the afterburner (the cap holds it; read in `SpeedLimits`), recoil alone at Slungan's gate (my sum: about 476 e/s; not flown), a straight dive for Samlaren's crystals (the builders' test, run), cannon and bombs at Rivningen's walls (the builders' test, run).
2. **By a person?** Estimates in the table and N1–N6. Fair: Slungan, Snålskjuts, Budet, Bogseringen, Kometen, Rivningen. Hard: Bärgning, Samlaren. Very hard: Krökta skott, Tjuven.
3. **Can it lock?** Not by the letter. B1 is what lies nearest. The tutorial: no lock found, and I looked for one in each step's goal, its event, its checkpoint and the bodies' pulls.
4. **The departures.** Bärgning's capsules on arrival: not acceptable as built (H3). Bogseringen's wreck put back: acceptable. No decaying orbits, still crystals, no-fire zones for sight: acceptable; the first loses Bärgning's "Banor". Rivningen without gravity and with waves through walls: consistent and told; won by a ship the wave took: B3. The tutorial's brake and rotation steps: fine. Klassisk: B10.
5. **The order.** B8.
6. **The texts.** Every text is 123 characters or fewer (counted). No text in play names a key; four briefings name Enter with "om tangenterna inte är ändrade", the tutorial's names five as "förvalda". They say what to do; why a try failed is told by the summary, which is one text per mission for every way of losing. Missing: B6, B7. Kometen's and Samlaren's text on a lost ship is shown whatever destroyed it.
7. **The tutorial for a beginner**, step by step:
   - *Before:* five keys in one briefing of 283 characters, not shown again (B7).
   - *1, vrid:* the target is 500 e away and 40 e in radius, so 4.6° either way: forgiving. The stop is not knowing the fire key.
   - *2, gasa:* nothing stops a beginner; but the hall has no drag, and the engine gives 165 e/s², so the ship is fast at once.
   - *3, bromsa:* the square is 500 e; from more than about 400 e/s the brake cannot stop inside it, and the beginner comes from step 2 with the engine held. They will overshoot and come back; no lock. The brake held inside the square does stop the ship dead, which is kind.
   - *4, sväva:* the four seconds are counted in all, so passes add up: kind.
   - *5, bana:* the stop of the tutorial (B6).
   - *6, slunga:* works when flown as told (629–695 e/s for 500 asked); a pass 800 e out or more misses, and the text does not say that the gate counts only eastward or that one flies back for a new try.

## Probe recipes

All on the shipped data at `b99de43`, rule set as `ShippedMatches.setup` gives it, one frame = two steps, pilot = `Flight`'s keys.

| Probe | Mission | Rule | Result |
|---|---|---|---|
| A | Krökta skott | `steer` to (2 400, 1 500 ± h), h = 165…215 by 5, then at the turret; 450 and 600 e/s | 9 of 44 won; fastest 4.0 s; 0 shots |
| B | Snålskjuts | burn to 2.4 north; then nose against the flight and fire. And: fire only | 468 e/s, 3 stars, 13.3 s. And: 0.00 fuel, 57.8 s |
| C | Slungan | wait at (gate − 700) till the moon's x < 2 000; nose 4–10° off; thrust to 120–180 e/s; bomb; thrust | won at 4°, 6°, 8° with 120 e/s: 573, 559, 549 e/s; 450 without the bomb |
| D | Tjuven | runs from (250, 3 078) east for 340 e and (3 900, 2 900) south for 540 e; `aim` and fire while gliding; then `flyTo` the vault | three guards gone; won 38.6 s |
| E | Bärgning | round the zone to (2 150, 1 187); single shots west; hook the capsule that leaves the zone from (1 050, 1 187); tow; then the script | `ute` never fired; won 113.8 s |
| F | Samlaren | script to six crystals; then the brake's key | destroyed 29 s; won 30.2 s |
| G | Rivningen | script to the bomb; then `flyTo` (3 700, 1 800) | 63 damage; won |
| H | Krökta skott | `flyTo` (2 085 / 2 000 / 1 900, 1 500), stop, no keys | landed, hull 22 / 2, to 180 s; / destroyed |
| I | Snålskjuts | push south 0.3–1.8 s; second burn from nine places | N4 |
| J | Övningen | script to step 5 or 6; then the naive flights | B6; the sling's numbers |
| K | Budet | hook as the script; by (1 700, 3 330), (4 700, 3 330) | 53.1 s, three stars, pull 0.00 |
| L | Bogseringen | the script, the pull at the wreck logged | hook 14.9 s at 2.27 e/s² |
| M | Samlaren | `orbit` at 1 075…1 200 e for 60 s | crystals 5, 2, 5, 9, 9, 9, 0, 0, 4, 0 |
| N | Kometen | `meet` 200 e ahead at a share of the comet's speed; then nose outward | N1 |
| O | Tjuven | `predictPath` from the script's release and from the start | N2 |
| P | Slungan | `land` on the moon; thrust outward with the ability's key pressed anew | N8; dry and adrift to 240 s |
| Q | Krökta skott | a shot's flight from the script's stand, headings 0.05° apart | N3 |
| S | Slungan | `Sling` with the pass at 1.2–5 radii | the corridor above |
| T | all | the script's keys changing every 6 frames, 0–24 frames late | N5 |
