# W8 Teams, modes and ships: gate report

Closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Date: 2026-12-10. Commit: `aa0eaa5` for every suite; the commit after it adds this report, the reports it cites, the freeze note `0098` and the status column of `granssnitt.md`. Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is not passed.** The wave is built and reviewed, and every Obstacle the reviews found is fixed and checked again. The gate waits for the customer's playtest and signature at the end of this report. No person has seen, played or heard W8. The customer has asked for W4 to W9 to be built before the human checks (`docs/adr/0037`). The gates of W2 to W7 are not signed either.

## Suites

All five were run alone, one after the other, on `aa0eaa5`.

| Suite | Result |
|---|---|
| `./gradlew quick` | Green at every commit (the commit hook runs it). With every task forced it took 2 min 4 s under other builds' load (requirements audit, round 4); the hook's ordinary runs took from 49 s to over 2 min, depending on other builds running on the machine (open point 3). |
| `./gradlew check --rerun-tasks` | Green: 1,614 tests, none skipped or failed, in 17 min 26 s, every task forced: 1,526 fast, 69 image tests against the references the image reviews approved (none skipped: since `f7ac6c5` a missing reference fails on this platform), 13 slow (the bot ladder, the class balance, the team balance, personalities, the enemy ladder, the chaos runs over missions), 5 timed and the soak's test. The run before it, at `f7ac6c5`, found one real fault, a mission that could lock; it is fixed in `aa0eaa5` (`0097`). |
| `./gradlew labb` | 98 of 98 requirements, 6 of 6 guide values within tolerance. The state sum after 120 s is `0x3109249f7b185a09`, as at the start of the gate. |
| `./gradlew soak` | The duels: 1,000 bot matches, 17,034,797 steps (39.4 hours of game time): 888 decided, 112 drawn, 321 ended by the 180 s limit; no problem; W7's headline numbers, and byte for byte the gate's first run at `a67ae68`. W8's part: 1,200 team matches (every team mode on each of its levels, 2 against 2 and 4 against 4, the game's named bots, first to 3) and 1,920 class duels; no problem. Both files are byte for byte those of the run at `16a0993`. |
| `./gradlew perf` | A step at the full load of FX_R19.02: 1.382 ms on average (at most 4 ms); with eight live waves 1.507 ms. 20,000 particles: 1.030 ms a frame. Memory: −0.23 bytes per object and step (at most 1). |
| `./gradlew :desktop:smoke` | A duel between two bots in the real window for 60 s: 5,874 frames in 68.7 s, the main menu drawn 4.49 s after the program started and the duel 0.07 s after its key (FX_R19.04: at most 5 s and 2 s), 100 sounds started, no warning or error logged (open point 4: the menu's time). |

The reference sums held through every fix: `DeterminismTest` `0xf4e9a937045e0a77`, `MatchDeterminismTest` `0x67babce9189b0f90`, the flight recording `65d12372cebf7c6f`.

## The requirements of the wave

40 requirements: **30 done, 2 in progress, 8 planned.** The matrix is `docs/krav/matris.md`, section W8. The scope, with what remains of each requirement larger than the wave, is `omfang.md`.

| Requirement | Status | What is missing |
|---|---|---|
| FX_R07.03 | in progress | The table of objects spans later milestones (the wormhole, FX_R07.03.15) |
| FX_R09.01 | in progress | The table of modes spans later milestones |
| FX_R03.13, FX_R03.14, FX_R06.11, FX_R06.12, FX_R07.03.15, FX_R07.07, FX_R11.20, FX_R12.05 | planned | Priority Kan (may); not in the plan's deliveries for W8 and not built. Whether they stay for later or are struck is the customer's question (below) |

Four rounds of requirement audits went over the wave. No requirement changed status in the gate's fix rounds; each audit's planted faults that passed were answered with tests that then caught them. The last round planted 24 faults: 20 caught by `quick`, 3 only by `check` (two in the class balance, one in the image tests), and one, the code before `0097`, by both.

## Reviews

| Reviewer | Reports | Verdict |
|---|---|---|
| `arkitekturvakt` | `arkitektur.md`, `arkitektur-runda-2.md`, `-3.md`, `-4.md` | Round 1 (`a67ae68`): 0 Obstacles, 2 Defects (`Simulations.check` silent on the team modes; documents behind parts C and E), fixed (`46a4392`, `fc640e9`). Round 2 (`8d1a7ce`): 0 Obstacles; D1 the formats' documents, D2 the bots' Javadoc, D3 `check` red on purpose (the class balance); D1, D2 and N3 (a personality could scale a whole number) fixed (`d4fbe8f`), D3 by `0093`. Round 3 (`16a0993`): 0 Obstacles; D1 no whole `check` at the tip, answered by the runs above, with slow tests now bounded in time (`60634db`). Round 4 (`aa0eaa5`): the freeze note sentence by sentence; 0 Obstacles, 5 Defects in the draft and `granssnitt.md`'s status column, taken in before this commit. |
| `kravrevisor` | `krav-a.md`, `krav-b.md`, `krav-runda-2.md`, `-3.md`, `-4.md` | Round 1 (two independent audits, `a67ae68`): 0 Obstacles, 3 and 6 Defects, fixed in the fix round (`0088`). Round 2: 0 Obstacles, 2 Defects, fixed (`028fc5e` to `521e02b`). Round 3 (`8d1a7ce`): 0 Obstacles; its Defect was already fixed; six faults on the bots' personality and level passed `quick` and were caught only by slow tests, now caught by fast tests (`82402c1`). Round 4 (`aa0eaa5`): 0 Obstacles, 0 Defects; every planted fault caught. |
| `bildgranskare` | `bilder.md`, `bilder-runda-2.md`, `-3.md`, `-4.md` | Round 1: 17 of 19 approved, 4 Defects (`0089`). Round 2: 26 of 27. Round 3: the 9 moved or new, all approved. Round 4: the 6 team scenes moved by the new seating, all approved. The 27 are installed (`9d6a873`), each checked against its approved sum. |
| `flyglabb-domare` | `flyglabb.md`, `flyglabb-runda-2.md`, `-3.md` | Round 1: 1 Obstacle (a team match lost to running dry), 1 Defect; round 2 measured both closed and found B2 (a ship brought back dry swept along its way), fixed (`e978efa`). Round 3 (`cf3bc71`): 0 Obstacles, 0 Defects; the class values move no physics; N12 (stunt points on the way home) fixed (`be38afd`). |
| `telemetrianalytiker` | `telemetri.md`, `telemetri-runda-2.md`, `-3.md` | Round 1: 1 Obstacle (the game's bots crashed and Cleo's ladder failed; the proofs flew another bot), fixed (`0092`). Round 2 (`cf3bc71`): 0 Obstacles, 4 Defects: Håll zonen locked on Vågskålen and without contact on Månkarusellen, and the seating favoured the person, fixed (`0096`); the class balance per personality is the customer's (`0093`). Round 3 (`16a0993`): 0 Obstacles, 3 Defects left open (open point 1). |
| `ban-och-uppdragskritiker` | `banor.md`, `banor-runda-2.md` | Round 1: 1 Obstacle (the same running dry), 6 Defects, fixed (`0090`, `0091`). Round 2 (`cf3bc71`): 0 Obstacles, no mission that can lock, 2 Defects (a Belägringen text that loses the mission; "first to 3" ends Håll zonen and Samlarkamp in seconds), fixed (`0094`). |
| `spelprovsledare` | `spelprov.md` | The protocol, checked against `f298626`: a core of about 90 minutes, a 60-minute short version. It gathers the decision notes' open questions in one table (section 12). Its finding N1 (a gamepad could not use the second weapon, the tether or the map) is fixed (`0095`). |

## Fixed after the reviews

- **Running dry in a team match** (`0090`): a ship landed dry is brought back after `respawn.delay`, one flying dry after `mode.dryTime`; its load is dropped, its tether let go, and since `be38afd` it has passed no body on the way. The same mid-step sweep was found and fixed in the race's and Waves' dry returns.
- **The bots** (`0092`): the W6 proofs now fly the bots the game makes, and hold; crashes from an empty tank and from their own bombs are gone; bots hold a zone on a moving moon, hook a ball on the floor and carry flags. Fast tests now catch faults on their personality and level (`82402c1`).
- **The class balance** (`0093`): with the game's neutral pilot the six class pairs lie within 40.0–56.3 % after four hull and shield values moved toward chapter 3's table; per personality it is the customer's question.
- **Missions** (`0091`, `0094`, `0097`): a held load is lost with its ship; Samlaren's, Belägringen's and Snålskjuts' faults; Belägringen's texts follow what is knocked out; a goal to collect fails once too few crystals are left, so no mission can lock that way (found by the full `check`).
- **The team modes' limits** (`0094`): each mode offers limits scaled to how it scores (Samlarkamp 20, Håll zonen 60 by default).
- **Gamepads** (`0095`): every action a keyboard player has; Back holds the map, Start pauses.
- **Håll zonen and the seats** (`0096`): bots go round a body to a rival in their zone and send some of the team to the other team's zone; the named bots take the free places by a team order (personalities format 2), so the person's side no longer wins 82–95 % of Strid.
- **Images** (`0089`): the shared camera's safe area, the radar fading over team objects, mother ships drawn over the particles; 27 references installed.
- **Tests and build** (`0087`, `0088`, `60634db`, `f7ac6c5`): `quick` back near its limit; slow tests bounded in time; a test holds `granssnitt.md`'s format versions to the code; a missing reference image fails on this platform.

## What this gate freezes

`docs/adr/0098-what-the-w8-gate-freezes.md`, in force once the customer signs, checked sentence by sentence by the architecture review's round 4:
- **Level format 8, tuning format 8** (118 names; `camera.fightDistance` and `mode.dryTime` not frozen), **ship format 5** and **weapon format 4**.
- **`sim.api`'s W8 additions**, `TeamStatus`, the slot order with mother ships' parts and fighters, and the contract of `Simulations.check` with the team modes.
- **The recording's setup lines** for the team modes and missions of several players, in recording format 2.

Not frozen, because open questions would change them: the mother ship's, flags' and zones' states, the bots' factories, the gamepad's state and layout, and the bots, personalities, ranking, standings, tournament, mission, campaign and progress formats beyond "a file that reads today reads after".

## Open points

1. **The bots in the team modes** (`telemetri-runda-3.md`): Håll zonen still leans to the person's side (66–78 % on five of six rows) because of which bot holds the other team's zone; Samlarkamp on Månkarusellen at 20 is a race without contact; the soak plays every team mode at first to 3, so it cannot see the zone contest. Proposals, for the customer to choose before or in W9: choose the holder by personality; bots that contest crystals; the soak at the game's limits. These are bots against bots; the human check is four people.
2. **The class balance** holds for the neutral pilot only, five points inside the band at its nearest pair; per personality 18 of 48 pairs are outside it (`0093`).
3. **`quick`'s time:** 2 min 4 s with every task forced under load, 49 s to over 2 min in the hook's ordinary runs while other builds ran. The rule is under 90 s.
4. **The smoke test's menu** came up 4.49 s after start, against 1.82 s at W7's gate and a limit of 5 s, at a load average of about 10. Not investigated.
5. **A team match's recording** is saved as `duell-…`, and the log names a duel (`FlightFiles`).
6. **Architecture notes:** the team modes' limits are numbers in `DuelSetup`, as the setup's other choices are (move all four tables to data together if one moves); "can it shoot at it" is answered in two places, one for walls and one for bodies; the per-personality class table is a five-minute report inside `check`; no test holds `granssnitt.md`'s status column; bots format 4 was made within the fix round.
7. **Images' notes** (`bilder-runda-3.md`, `-4.md`): the results drawn straight on the world, a wall line through their title (W9's menu pass); in the split screen a text over player 2's ship and a goal arrow in player 2's colour; no still shows the radar faded over a team object any more.
8. **Physics notes:** the shield pulse goes through walls; nothing on screen says why a dry ship came back; a Bomber with three crystals is held on Vågskålen's planet about two minutes.
9. **Missions:** Belägringen has no body and so no gravity role (`0091`, question 2); a lost Belägringen run shows its turret and engine goals ticked; its texts do not count the shield generator.
10. **Gamepads** are untried on real hardware; the menus' help lines name only keyboard keys (W9).
11. **Carried from earlier gates:** the W4 protocol's key counts (W5 playtest F5), W6's protocol to be checked again after W8's bot changes (W6 F8), W7's protocol against the final build (P17). The flight lab's own level is not held by the role check.
12. **No remote repository:** the build has only run on this machine; no CI has run.

## Questions for the customer

The protocol gathers the open questions of `0080`–`0097`, each where the tester meets it (`spelprov.md`, section 12). The ones that touch what is played most:

1. **The class balance per personality** (`0093`, `0092` D2): must the 35–65 % band hold for every named bot, or only the neutral pilot (the builder's reading in force)? If for each: retune the classes, give the bots class tactics, or judge it in play.
2. **Should bots contest a zone** (`0092`, question 3)? The builder's choice in force (`0096`), with the seating order.
3. **The team modes' limits** (`0094`): 20 for Samlarkamp and 60 for Håll zonen, or "most points" for Samlarkamp as FX_R09.01.07's "flest kristaller" reads?
4. **The gamepad layout** (`0095`): the builder's choice in force; buttons chosen in the settings come with FX_R02.05.
5. **Running dry in a team match** (`0090`): ships brought back (in force), or unlimited fuel, or pads on every team level?
6. **Belägringen's body** (`0091`, question 2): give the level a body with a real role, or leave it without?
7. **The class values against chapter 3's table** (`0090`, `0093`): the Scout's acceleration and toughness, the Defender's hull.
8. **The eight Kan requirements of W8** not built: keep for later, or strike?
9. **Two builder's choices in the freeze note** (`0098`): a change of meaning inside a format not frozen needs no new version; an atmosphere's drag is the same at every height, so air that thins would need level format 9.

Answered on 2026-12-11 (`docs/adr/0107`, word for word there): questions 1 (the band holds for the neutral bot only), 2 (the bots keep contesting), 3 (the limits stay as built), 5 (the dry rule stays, and the screen says why), 6 (Belägringen gets a body with a real role) and 8 (the eight are built in a wave of their own, W9b). Questions 4, 7 and 9 are still open.

## The human check

From the plan (`docs/genomforandeplan.md`, W8): **"Fyra personer spelar varje läge."**

The protocol is `spelprov.md`. Its core, about an hour and a half:
1. Start, controls for all four seats, the five-minute gamepad check.
2. One counted match and one more for each of Strid, Erövra flaggan, Samlarkamp, Boll and Håll zonen, four people, the five team levels, each person on each class once.
3. The questions that decide the check, then the rest.

Optional parts take the free places with bots, duels against named bots, Belägringen, Samlaren together, the ranking and a tournament, and atmospheres in the editor.

No W8 requirement carries `manuell:`; the check decides the gate.

**What a builder cannot verify:** whether anything is fun, fair or understood by a person; sound (every new weapon sounds as the cannon; the jump, captures, goals, dry returns and the mother ship have no sound); how the team modes, the mother ship and the camera look in motion; gamepads in the hand; the customer's screen.

| | |
|---|---|
| Played by | |
| Date | |
| Build (commit) | |
| Result | |
| Signature of the customer | |
