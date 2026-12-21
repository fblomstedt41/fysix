# W7 Missions and tutorial: gate report

Closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Date: 2026-12-04. Commit: `4240bed` for every suite; the commit after it adds this report and two `manuell:` lines. Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is not passed.** The wave is built and reviewed, and every Obstacle the reviews found is fixed and checked again. The gate waits for the customer's playtest and signature at the end of this report. No person has seen, played or heard W7. The customer has asked for W4 to W9 to be built before the human checks (`docs/adr/0037`). The gates of W2 to W6 are not signed either.

## Suites

| Suite | Result |
|---|---|
| `./gradlew quick` | Green at every commit (the commit hook runs it). With every task forced, compiling every module, it took 2 min 0 s at a load average of 6–12; the hook's ordinary runs took 46–93 s (open point 4). |
| `./gradlew check --rerun-tasks` | Green: 1,388 tests, none skipped or failed, in 5 min 36 s, every task forced. Among them the 49 image tests against the references the image review approved, the chaos run over every shipped mission (100 seeds of 60 s and 40 of 5 s), and the bot and enemy ladders. |
| `./gradlew labb` | 65 of 65 requirements, 6 of 6 guide values within tolerance (`build/labb/rapport.md`). Since W6 only the state sum and the step times moved (physics review). |
| `./gradlew soak` | 1,000 bot matches, 17,034,797 steps (39.4 hours of game time): 888 decided, 112 drawn, 321 ended by the 180 s limit; no problem. Identical to W6's soak match for match (telemetry): W7 changed nothing in W6's modes. The soak plays duels only: no mission, no Waves. |
| `./gradlew perf` | A step at the full load of FX_R19.01: 1.274 ms on average (at most 4 ms); with eight live waves 1.307 ms. 20,000 particles: 0.754 ms a frame. Memory: 0.06 bytes per object and step (at most 1). |
| `./gradlew :desktop:smoke` | A duel between two bots in the real window for 60 s: 7,239 frames in 68.7 s, the main menu drawn 1.82 s after the program started and the duel 0.05 s after its key (FX_R19.04: at most 5 s and 2 s), 160 sounds started, no warning or error logged. |

## The requirements of the wave

80 requirements: **71 done, 9 in progress.** The matrix is `docs/krav/matris.md`, section W7. The scope, with what remains of each requirement larger than the wave, is `omfang.md`.

| Requirement | What is missing |
|---|---|
| FX_R02.16 | The plan's first human check: a beginner through the tutorial without help |
| FX_R01.11 | The plan's second human check: a person builds a mission with three goals and two events in the window |
| FX_R09.16 | "Byggda i den egna editorn" (`0073`, question 1), and whether the missions are fair for a person |
| FX_R07.13 | Flags and balls of the team modes (W8) |
| FX_R09.01.03 | Missions for two to four players (W8) |
| FX_R10.01 | Whether a mission lies in its level's file (`0067`, question 1) |
| FX_R10.04, FX_R10.04.32 | The action that changes the music (W9) |
| FX_R10.09 | Where the ship starts from a checkpoint (`0067`, question 2) |

Four rounds of requirement audits went over the wave (below). Each set back to "in progress" what it found partly shown, and each was set done again only after tests written for the missing clause caught the audit's own planted faults.

## Reviews

| Reviewer | Reports | Verdict |
|---|---|---|
| `arkitekturvakt` | `arkitektur-oberoende.md`, `arkitektur-runda-2.md`, `-3.md` | Round 1 (independent, `1fe210e`): 0 Obstacles; D1 (an old profile lacked the tether and map keys), D2 (progress caught less than the other stores), D3 (`Command`'s Javadoc), fixed (`cfd2fc5`). W6's freeze held: 88 matches identical step for step on W6's and W7's builds but for the new stunts. Round 2 (`44532e8`): 0 Obstacles; D1 (a false class comment), D2 (the smallest window read by tests only), fixed (`6bcdac4`); the freeze list. Round 3 (`ebfb09e`): 0 Obstacles; seven Defects, all false or missing sentences in the freeze note and two Javadoc it rests on, corrected as given (`9d7c232`). |
| `kravrevisor` | `krav-oberoende-a.md`, `-b.md`, `krav-runda-2.md`, `-3.md`, `-4.md` | Round 1 (two independent audits, `1fe210e`): no Obstacle but H1 (a false claim of tests in `0070`); 67 of 163 planted faults passed; eleven requirements set back, then shown and set done (`ce1c6e5`, `eead394`). Round 2 (`44532e8`): 0 Obstacles; four partly shown, 31 of 94 faults passed; fixed (`0a17641`). Round 3 (`0559eb2`): 0 Obstacles; four still partly shown, 11 of 13 new faults passed; tests written from the clauses, two real faults fixed (`b747021`). Round 4 (`ebfb09e`): 0 Obstacles; two narrow clauses and a README overclaim, fixed (`f2770b5`, `8442235`). Every fault the rounds sampled from the fix tables was caught. |
| `bildgranskare` | `bilder-grind.md`, `bilder-runda-2.md`, `-3.md` | Round 1: two images rejected (the campaign's list did not fit the setup; the campaign page cut at the panel's edge), two Defects. Round 2: both closed; two new Defects in new images (a slack tether drawn straight; the results giving two times for one flight). Round 3: both closed; fifteen images approved and installed (`d61db0f`). Notes stand (open point 7). |
| `spelprovsledare` | `spelprov.md` | The protocol, checked against `0559eb2`: a core of 87 minutes, the beginner's tutorial first. It gathers the 94 open questions in one table. Of its findings P1–P22, ten are closed in the build. |
| `flyglabb-domare` | `flyglabb.md`, `flyglabb-runda-2.md` | Round 1: 0 Obstacles, 2 Defects (a landing on a moving body a stunt at every touch-down; an object put back inside a body), fixed (`ad7badc`). Round 2: 0 Obstacles, 0 Defects; both fixes measured; four notes. |
| `telemetrianalytiker` | `telemetri.md` | 0 Obstacles, 2 Defects: a dry ship waiting for the clock (answered by clocks fitted to each mission, `Börja om uppdraget`, and data per mission), and the chaos run crediting the script with wins made during the chaos (rewritten: it counts only the script's wins and lists every seed lost on the clock). |
| `ban-och-uppdragskritiker` | `banor.md`, `banor-runda-2.md`, `-3.md` | Round 1 (`b99de43`): five Obstacles, five missions won by a shortcut; ten Defects. Fixed (`0559eb2`, `0077`). Round 2 (`0559eb2`): 0 Obstacles, all five closed by its own 2,600 flights; three Defects, fixed (`82b67f3`). Round 3 (`ebfb09e`): "the missions may go to the customer's playtest as they stand"; 0 Obstacles, no lock; three Defects, fixed after it (`4240bed`) and not looked at again by the critic (open point 1). |

The mission core, the objects and the tether had independent reviews during the wave (`arkitektur-uppdrag.md`, `krav-uppdrag.md`, `arkitektur-foremal.md`, `krav-foremal.md`, `flyglabb-vajer.md`). The builders' own reviews of parts A and B and the campaign tool (`arkitektur-spela.md`, `krav-spela.md`, `arkitektur-editor.md`, `krav-editor.md`, `arkitektur-kampanj.md`, `krav-kampanj.md`) are not independent; the gate's reviews went over the same ground.

## Fixed after the reviews

- **Five missions had a shortcut that left out what they are there to show** (mission review round 1, H1–H5): recoil in Snålskjuts, the guards shot in Tjuven, the capsules shot out in Bärgning, the turret rammed in Krökta skott, a bomb's blast in Slungan and in the tutorial. Each is closed in the mission's data and kept as a test that plays the shortcut and expects no win (`0077`). Two more holes of the same kind were found and closed on the way. Round 2's three Defects (Rivningen's tank, Krökta skott's close defence never told, Bärgning won by shooting the capsules home) are closed (`0077`, addendum).
- **Dead waits:** a ship stranded on a body it cannot leave is lost at once on three planets; clocks are fitted to each mission; a mission's pause menu has `Börja om uppdraget` (`0077`, `0078`).
- **The campaign** runs in two branches after Budet; a test asks for the tutorial and ten missions, and a file for the tester opens every mission (`tools/playtest/framsteg-alla-oppna.json`).
- **Lists that outgrew their windows** with eleven missions: the setup's campaign list stands beside the rows, the campaign page wraps its boxes; layout is decided in `client-core` and measured by tests at 1280 × 720 and 1024 × 640, and the window is held at or above the smaller (`0070`, `0074`).
- **A mission's menus** (`0078`): start again, try again, the next mission, the star limits shown, one rule set (Modern) for a mission, recordings named by their mode, the player's own missions and campaigns in folders of their own.
- **Simulation** (`ad7badc`): a landing on a moving body is one stunt until the ship has left the body; nothing is put back while a body lies over its place. The state sum moved; with the new state left out of it the old reference values hold.
- **An old profile flies with the new keys** for the tether and the map; the progress file is read as the other stores are (`cfd2fc5`).
- **The results' table** counts a mission's time and fuel to its end, as the stars do (`0105713`).
- **Tests the three requirement audits asked for:** round 1 found 67 of 163 planted faults passing, round 2 31 of 94, round 3 11 of 13 aimed at four requirements. The last fix round wrote its tests from each requirement's clauses and from every kind the format and the shipped missions have, and found two real faults (a goal to destroy a group marked nothing; the editor left a mission level's start point unchecked) (`b747021`).
- **Images:** fifteen references approved and installed (`d61db0f`), each checked against its approved sum.
- **After the last round** (`9d7c232` to `4240bed`): the freeze note's sentences and the Javadoc it rests on corrected (architecture round 3); a text shown again is typed again, and a delivery of several cargo marks each, now tested (requirements round 4); Slungan's moon text told once and typed whole, a Snålskjuts try that can no longer be won ended with a text that says why, Krökta skott's hint and loss summary (mission round 3). Bärgning's capsules rammed home at low speed could not be closed in data: the format cannot tell a towed capsule from a pushed one (open point 2).

## What this gate freezes

`docs/adr/0079-what-the-w7-gate-freezes.md`, in force once the customer signs:
- **Level format 7** (doors, cargo, anchored and put back, the mode `mission`) and **tuning format 7** (109 names).
- **`sim.api`'s W7 additions**, the slot order with a mission's groups, and the contract of `Simulations.check` with a mission.
- **The recording of a mission** in recording format 2.

The mission, campaign and progress formats are new at version 1 and are **not frozen** beyond "a file that reads today reads after", because more than twenty open questions would change them (0079, Consequences). The client's layout types, the editor's API and the player's folder names are not frozen either.

## Open points

1. **The mission critic's round 3 Defects** were fixed after its round and not looked at by it again. The fixes are held by tests that play each case from the menu, and the chaos run passes.
2. **Bärgning:** the capsules can be rammed home at low speed, unharmed, for three stars; kept as a watched test (`0077`, question 20). **Budet:** the box thrown through the belt wins with two stars; watched.
3. **The chaos run's seeds lost on the clock** after the script took over are the test pilot's failures, traced by the critic: Krökta skott (21), Tjuven (19), Budet (7), Rivningen (2), Slungan (2). There "always ends" rests on the clock. In Snålskjuts a wide closed orbit can still wait for the clock, and a try that falls back is ended by rule.
4. **`quick`'s time:** close to its limit: 2 min 0 s with every task forced and every module compiled, and 46–93 s in the hook's ordinary runs while other builds ran on the machine; the client tests have grown by about 20 s in W7. The rule is under 90 s.
5. **The architecture's known limits**, listed in `0079`: the interface's font named in three places; the window's size written in several places; two `cut()` methods called by tests only; a campaign line listed twice for a hand-made campaign; copied bounds in `MissionChecks`; a sling and a lap counted by two walks; the editor's check of a mission under every rule set; `ScreenLayout.Hud.BLOCK_WIDTH` public; a 4:3 or 5:4 window not measured; no sample file by version for the mission and campaign formats.
6. **The physics' notes** (`flyglabb.md`, `flyglabb-runda-2.md`): pressure waves pass through walls, which Rivningen is built on (`0076`, question 7); the tether passes through doors and bodies, and only walls are written down; a body smaller than half a ship makes every landing a stunt again (no shipped body is); Kometen's probe put back just behind the comet is dragged off (its text now says so).
7. **The images' notes** (`bilder-grind.md`, `-runda-2.md`, `-runda-3.md`): among them, no image shows the tether's yellow or red tension, or a door or cargo in the editor's canvas; a door on the map is a 1 px line like a short wall; "Flygkonst: spelare 1 50 p" reads as 150 at a glance; the results and the test play's panel stand straight on the world (W9's).
8. **Telemetry:** the soak plays duels only, no mission and no Waves; a step's time with a mission running is not measured; Krökta skott never gives the curved-shot stunt (`0077`, question 12).
9. **What the shipped game never shows:** no shipped level has a door, and no shipped mission uses the timer, camera, sound, gravity, orbit, explosion, send, turret or pickup actions (`spelprov.md`, P5); a person cannot watch a recording, which plays back only in tests and only in the build that made it (P3).
10. **Requirement audit notes** (`krav-runda-4.md`): a player in seat 2 with seat 1 empty is held by no test; nothing holds that a test play keeps no progress; a test play types its texts without sound, and players 3 and 4 have no map key (both questions for the customer).
11. **Carried from earlier gates:** the W4 protocol's key counts (W5 playtest F5), and W6's protocol to be checked again after W8's bot changes (W6 F8).

## Questions for the customer

The 94 open questions of W7's decision notes are gathered, each where the tester meets it, in `spelprov.md` (section 10, numbered by note: 67.1 to 78.7). Those a builder's choice answers for now are marked "builder's choice in force, question open". The ones that would change a format are listed in `0079`. The ones that touch what can be played most:

1. **"Byggda i den egna editorn"** (`0073`, question 1): the missions were written as files in the form the editor saves, and the editor opens, checks and re-saves each byte for byte. Does that count?
2. **A mission flown under Modern only** (`0073` question 4, `0078` question 2): the builder's choice in force; or a mission that names its own rule set (mission format 2).
3. **A ship that cannot lift in a mission** (`0073`, question 6): brought back, or the mission must end it (as now: clocks and lethal ground).
4. **Pressure waves pass through walls** (`0076`, question 7): Rivningen is built on it.
5. **The smallest window** (`0070`, question 10): 1024 × 640 is the builder's choice in force.
6. **The visual direction before W9** (`docs/waves/W9/visual-proposal/proposal.md`): A, B, C or a mix; A if no choice.

## The human check

From the plan (`docs/genomforandeplan.md`, W7): **"En nybörjare klarar övningsuppdraget utan hjälp. Bygg ett eget uppdrag med tre mål och två händelser."**

The protocol is `spelprov.md`. Its core, about an hour and a half:
1. A beginner, who has not flown the game, flies the tutorial Övningen without help; the tester notes where each step stops them.
2. Slungan from the menu, with its real lock.
3. With the tester's progress file, Budet, Krökta skott and Tjuven: is each doable by hand, are the star limits fair, does the difficulty rise?
4. A mission with three goals and two events built in the editor's window, test played with its panel, an event set off by hand, a checkpoint, saved and opened again.
5. The questions.

These requirements rest on the check, and carry `manuell:` pointing at this report: FX_R02.16, FX_R01.11. The check also judges what no test can of FX_R09.16, FX_R01.09, FX_R10.07 (how the typing sounds), FX_R10.08, FX_R10.11, FX_R11.11, FX_R11.16, FX_R11.19, FX_R11.21, FX_R11.28, FX_R13.05, FX_R13.06, FX_R16.08, FX_R04.24, FX_R06.04.08 and FX_R08.13 (`krav-runda-3.md`, the human-check list).

**What a builder cannot verify:** whether anything is fun, fair or understood by a person; sound; how the tether, the doors, the zones and the map look in motion; how the missions feel at the keyboard (every one is shown won only by a scripted pilot with a machine's timing); gamepads; the customer's screen.

| | |
|---|---|
| Played by | |
| Beginner | |
| Date | |
| Build (commit) | |
| Result | |
| Signature of the customer | |
