# W5 Editor and race: gate report

Closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Date: 2026-12-02. Commits: `2d25c76` for `check`; `6f4bf51` for the other suites (the one commit between them changes only how the editor rounds what its tools compute). Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is not passed.** The wave is built and reviewed, and every Obstacle the reviews found is fixed and checked again. The gate waits for the customer's playtest and signature at the end of this report. No person has seen, played or heard W5. The customer has asked for W4 to W9 to be built before the human checks (`docs/adr/0037`). The gates of W2, W3 and W4 are not signed either.

## Suites

The first run was at `e854ee2`, before the reviews. The run below is on the code after every fix.

| Suite | Result |
|---|---|
| `./gradlew quick` | Green at every commit (the commit hook runs it). |
| `./gradlew check` | Green at `2d25c76`: 798 tests, none skipped or failed, the 33 image tests among them, rerun from scratch. |
| `./gradlew labb` | 43 of 43 requirements, 6 of 6 guide values within tolerance (`build/labb/rapport.md`). |
| `./gradlew soak` | 1,000 bot matches, 9,370,782 steps (21.7 hours of game time): 679 decided, 321 drawn, 11 out of time; no problem (no NaN, no ship in a wall, no failed respawn). The same as before the fixes, which touch races, zones, gravity points and wrapping edges, none of which the soak's duel levels meet. |
| `./gradlew perf` | A step at the full load of FX_R19.01: 1.242 ms on average (at most 4 ms); with eight live waves 1.293 ms. 20,000 particles: 0.704 ms a frame. Memory: no bytes allocated per object and step. |
| `./gradlew :desktop:smoke` | A duel between two bots in the real window for 60 s: 7,360 frames in 68.8 s (107 a second; other builds ran at the same time), the main menu drawn 2.27 s after the program started and the duel 0.04 s after its key (FX_R19.04: at most 5 s and 2 s), 76 sounds started, no warning or error logged. |

## The requirements of the wave

50 requirements: **28 done, 22 in progress.** The matrix is `docs/krav/matris.md`, section W5. The scope, with what remains of each requirement larger than the wave, is `omfang.md`.

The requirements review (`krav.md`) audited the 28 requirements then marked done, planting 57 faults. It found 22 of them shown and 6 only partly shown:

- **Four are shown now,** each by a new test that a planted fault fails (`9fb7297`):
  - FX_R08.14: the radar marks every gate, the next one larger, and the arrow points toward it;
  - FX_R07.03.10: a gate counts only within its width;
  - FX_R07.05: the soft edge's pull grows with the distance out;
  - FX_R09.01.02: four racers race from the menu to the results.
- **Two are back in progress,** for the customer's answer (questions 1 and 2 below):
  - FX_R09.03: "all modes" can have a time limit;
  - FX_R13.04: "the level's standard" rule set.

FX_R07.01 and FX_R09.11 are done after tagging older tests that showed what was missing: FX_R07.01's size and global gravity, and FX_R09.11's opening of every shipped level in the editor (the protocol's F11). FX_R11.08, FX_R11.17 and FX_R11.24 are done as the review found them shown whole (`3c0d67b`).

These Ska requirements of W5 are in progress, and why:

| Requirement | What is missing |
|---|---|
| FX_R01.05, FX_R11.01 | Building a playable level without help, and the editor felt in use: the human check (part 2 of the playtest) |
| FX_R03.09 | Scarce fuel is not scarce in practice (question 5) |
| FX_R03.15 | Fuel to pick up comes with W6's objects, merged into the W6 branch after this gate's fixes |
| FX_R07.02 | The simulation's half is shown (`WideLevelTest`); "spelas på samma sätt oavsett storlek" is for the playtest (T8) |
| FX_R07.03.09 | Zone triggers (W7) |
| FX_R07.04 | An orbit's position fields are read but unused in play (image note N16; question 11) |
| FX_R09.03, FX_R13.04 | The customer's answers (questions 1 and 2) |
| FX_R11.03, FX_R11.06 | The choice of material by name (question 11) |
| FX_R11.07 | The circle where the pull equals the Fighter's acceleration uses the bare Fighter; which load counts is question 4 |
| FX_R11.12 | Goals and missions to check come with W7 |
| FX_R11.15, FX_R11.26 | Missions (W7) |
| FX_R13.09 | Progress in missions (W7) |
| FX_R16.09 | Level and rule set names are data, in Swedish (question 8) |
| FX_R19.09 | Progress in missions (W7) |

## Reviews

The first round ran at `e854ee2`. A reviewer whose Obstacle was fixed reviewed again.

| Reviewer | Report | Verdict |
|---|---|---|
| `arkitekturvakt` | `arkitektur.md`, `arkitektur-runda-2.md` to `-4.md` | Four rounds, no Obstacle in any:<br>- **Round 1:** D1 (numbers the game cannot hold) and D2 (documents). Both fixed.<br>- **Round 2:** D3 (a number whose square overflows), D4 (a slow seam check), D5 (the check's contract unwritten). All fixed (`18f989d`).<br>- **Round 3:** D6 (numbers too small to divide by) and D7 (a wall that fills the grid and runs out of memory), and the rest of D4. All fixed (`6f4bf51`).<br>- **Round 4:** those confirmed by probing, among them 4.2 million grid queries against a full scan. One new Defect, D8: the small bound refused numbers the editor's tools compute. Fixed after the round (`2d25c76`), with a test and a planted fault; **the reviewer has not looked at that fix.**<br>- **Notes kept open:** N20, N21, N23, N24 (see open point 7). |
| `kravrevisor` | `krav.md` | 0 Obstacles, 6 Defects, 7 Notes. Four Defects closed by tests, two back to in progress (above). |
| `bildgranskare` | `bilder-grind.md`, `bilder-runda-3.md`, `bilder-runda-4.md` | 0 Obstacles, 0 Defects left. The main menu, the flight lab's screen, the editor (its B1 fixed) and the race were approved and installed (`a8ff5e8`, `fa2addb`, `3aca189`). Notes N15–N23 stand; N20 and N23: no image shows a moved or widened gate's line, only its radar dot. |
| `spelprovsledare` | `spelprov.md` | The protocol for the playtest: 85 minutes in full, 25 in short. F1–F3 fixed (`5b5af7e`). F5 (W4's protocol counts key presses that no longer fit) is fixed at the end of W9. |
| `flyglabb-domare` | `flyglabb.md`, `flyglabb-runda-2.md` | Round 1: 1 Obstacle (H1, a ship inside a wall), 5 Defects. Round 2: "the physics can pass the W5 gate now"; H1, B1, B2, B3 and B5's start check fixed, measured by running each case; four new Defects D1–D4, none on a shipped level, all fixed (`2f9d492`). B4 (scarce fuel) waits for the customer. |
| `telemetrianalytiker` | `telemetri.md` | 0 Obstacles, 2 Defects, 7 Notes. All 1,000 soak matches end. D1 and D2 are the bots' (below). |
| `ban-och-uppdragskritiker` | `banor.md`, `banor-runda-2.md`, `banor-runda-3.md` | Round 3: 0 Obstacles. H3 (Solvinden could lock) and B7 fixed, checked over about 1,800 races; every race the shipped bot flew finished. B8 (two more Kanalen gates passable beside) fixed (`2f9d492`); B1 (the camp on Bastionerna) is for the playtest. |

## Fixed after the reviews

- **Numbers the game cannot hold** (architecture D1, `8cebcbd`). A level file holding `1e999`, or a field wider than 200,000 e, is refused, and the field is named. `Simulations.check` never throws. An own level that cannot be read is named in the menu, and the game opens without it.
- **No level may lead a ship into a wall** (flight lab H1, `8e9eb28`):
  - where the edge wraps, each place along a seam must be as open on one side as on the other;
  - a race gate's centre must have room for the racers who come back there.
- **The start check weighs the load** (flight lab B5, `8e9eb28`). The game uses each pilot's own load; the editor uses the heaviest a player may choose.
- **A racer who is lost or dry comes back** (level critic H3 and B7, flight lab B3; `0990515`, `ebf5c69`):
  - a racer who comes no nearer its next gate for 12 s (`race.lostTime`) comes back to its last gate;
  - a dry racer counts as stuck only while landed;
  - Kanalen's gate 7 can be reached.
- **The soft cap spares what the level moves** (flight lab B1, `1e39b02`). A current carries at its own speed, and a pass by a gravity point is not braked.
- **The predicted path follows** drag, currents, the soft edge and the wrap (flight lab B2, `b8d480c`).
- **Images:**
  - the main menu's image installed (`a8ff5e8`);
  - the editor's overview map no longer shows what lies under it (`6b97372`).
- **Documents and the freeze:** D2, and `docs/adr/0064` (`3e935c4`).
- **The second rounds** (`18f989d`, `2f9d492`):
  - every number of a level within 1,000,000 either way;
  - a seam check that asks the wall grid (finished in the third round, below);
  - `Simulations.check`'s contract in its Javadoc;
  - an object that would wrap into a wall is held at the edge instead;
  - a race gate's centre needs room for a racer pushed aside, and an engine that can leave it;
  - a predicted path that wraps is drawn in pieces;
  - Kanalen's gates 3 to 6 reach from wall to wall.
- **The third and fourth rounds** (`6f4bf51`, `2d25c76`):
  - a number other than zero is at least 0.000001 either way, and a whole-number field takes no fraction, in any file;
  - a wall edge is listed in the grid only where it passes, so a zigzag wall across the largest field no longer exhausts memory;
  - the seam check carries "inside" from place to place unless an edge crosses the step, so small objects cost no more than large ones. The reviewer's slowest case, 1,000 walls with objects of 0.5–25 e, takes 0.29 s, where it took 29 s;
  - the editor rounds what its tools compute to zero where it lies closer to it than the format allows.
- **Requirements:** the four tests above (`9fb7297`); FX_R11.08, FX_R11.17, FX_R11.24 and FX_R09.11 done as the review found them shown (`3c0d67b`, `7a6deed`).

## What this gate freezes

`docs/adr/0064`, once the customer signs:

- level format 5, with its bounds;
- tuning format 5 (84 names);
- ship format 3, records format 1, profiles format 1 and weapon format 2;
- W5's additions to `sim.api`;
- `HomeFiles`;
- the contract of `Simulations.check`.

The W6 branch built before the gate brings level and tuning format 6, each with a migration from 5.

## Open points

These are carried forward. Each needs the customer's approval to stay open (`docs/adr/0009`); none has it yet.

1. **The bots (telemetry D1, D2; W4 B1).**
   - Two bots that touch stop fighting. With fuel, they can land dry and never end a match. Two of the 1,000 soak matches ran on only because of the soak's limit.
   - On Gruvan, the bots that start on the shelves fall to the floor.
   - W6's bots, now merged into the W6 branch, are to answer both. They are checked again at W6's gate.
2. **The camp on Bastionerna** (level critic B1): for the playtest, with two people. If it holds, it is an Obstacle for the level.
3. **Scarce fuel and the default load** wait for questions 4 and 5. The editor's aids and the lab scene "Banans värld" use the bare Fighter's 200 e/s² until then.
4. **`HomeFiles.setAside`** reports a name even when the move failed (architecture N6). The menu then says the file was set aside when it was not.
5. **Brunnen's wrapping edge has no drawn seam.** The camera stops at the edge and then jumps.
6. **Untested in the window:** two lines of the desktop window (W4 C8 and E01b), and the window's start (FX_R19.04), which only the smoke run measures.
7. **Architecture notes kept for later:**
   - from round 1: N2 (the hook checks format files only in `api`), N3 and N4 (the editor's loose ends), N5 (`GameFlow` is 1,100 lines), N8 (the archtest's module lists by hand), N9 and N10;
   - from round 4:
     - N20: the seam check can be wrong by a rounding step where an edge runs along the seam, which the simulation's own hold at the edge covers;
     - N21: the grid's rounding margin is shown only by the reviewer's probes;
     - N23: a 5 MB own level can still exhaust memory;
     - N24: the gate's room restates the push distance.
8. **Image notes** N15–N22, as `bilder-runda-3.md` leaves them. Among them: the help line breaks and leaves out keys (N15); the orbit's position fields show 0 (N16); the problems list is below the panel's edge at the default size (N19).
9. **From the second physics round's notes** (`flyglabb-runda-2.md`):
   - any zone that pulls or carries switches the soft cap off within it, so a 1 e/s breeze over a whole level lets ships fall to the hard cap (N1);
   - a dry racer drifting slowly toward its gate is never taken back (N2);
   - the predicted path leaves out sling bonuses (N5, from before W5);
   - a racer coming back at a gate on a moon's path can be placed inside the moon (N7);
   - the lab has no scene for W5's physics (N9).
10. **The race gives no notice** when the lost-racer rule takes a racer back; the time jumps by 5 s (level critic, N16). The playtest asks about it.

## Questions for the customer

Answers are written into this report with the question and the answer, word for word (`docs/adr/0009`).

1. **"Ändrade regler" (FX_R13.04).** A level names no rule set of its own, so "the level's standard" is read as the mode's standard (Modern for the duel and the race). Is that right, or should a level name its own?
2. **"Alla lägen ska kunna ha tidsgräns" (FX_R09.03).** Both modes that exist have one. May the requirement be closed for the modes that exist, or should it wait for W8's modes?
3. **A bot's race time is not saved as a record.** Is that right?
4. **The load** (`docs/adr/0060`):
   - Afterburner 0.5, brake 0.3, the bomb a round of 0.5; the fighter carries 4.
   - Full load is about 19 % slower than bare: 163 against 200 e/s².
   - What should the Fighter fly with by default? The menu starts each player with the heaviest load.
   - Turning does not depend on mass, so the load costs only acceleration (flight lab).
5. **Scarce fuel is not scarce** (FX_R03.09). 30 units give about 6,000 e/s of speed; a sling gives 66 e/s. Should `fuel.engineRate` rise, or `fuel.scarceShare` fall?
6. **The bomb as a close weapon.** Thrown at a target 60 e away, it throws its thrower at 157 e/s and hurts it for 4.4; at 150 e, not at all. Is that right?
7. **The level's bounds** (`docs/adr/0052`): a field of at most 200,000 e each way, twice the largest shipped level; no number beyond 1,000,000 either way; none but zero below 0.000001 either way. Are they right? They are frozen with format 5 unless you say otherwise.
8. **Level and rule set names in English** (FX_R16.09). They are data, in Swedish. Should they have English names too?
9. **Profile keys:** keyboard only. Is that right?
10. **The racer rules:**
    - one who comes no nearer its next gate for 12 s comes back with 5 s added;
    - one who is dry and landed comes back after 2 s;
    - one who would wrap into a wall is held at the edge instead.

    Do these fit how you want a race to feel?
11. **From the editor's builders:**
    - named materials for walls (FX_R11.03);
    - angle steps for moved corners;
    - the window's measures in the defaults file;
    - a second start point in the flight lab's level;
    - players per level, 4 or 2;
    - the orbit's position fields (FX_R07.04);
    - the mirror's choices.

The builder's choices listed earlier still stand. Those for W5 are in `omfang.md` and the ADRs `0052`–`0061`, `0064`.

## What only a person can judge

These are in the protocol, `spelprov.md`:

- whether a level can be built in a quarter of an hour without help (the plan's question);
- how the editor feels;
- whether the races are fair, now that Solvinden's wind carries at its full speed;
- whether the camp on Bastionerna can be broken;
- whether the load is a real choice;
- the English texts;
- sound, feel and fun;
- gamepads;
- Windows and Linux.

## The human check

What to try: `spelprov.md`, the short version (25 minutes: parts 1 and 2 and questions 1, 2 and 6), or all of it. The plan's question decides the check: can a person build a playable level in a quarter of an hour without help?

Customer's signature, date and answers:

- Signed: ______________________ Date: __________
