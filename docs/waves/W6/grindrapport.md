# W6 Bots and Waves: gate report

Closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Date: 2026-12-03. Commit: `183e4f0` for every suite; the commits after it rename two tests, change one assertion's message and add documents. Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is not passed.** The wave is built and reviewed, and every Obstacle the reviews found is fixed and checked again. The gate waits for the customer's playtest and signature at the end of this report. No person has seen, played or heard W6. The customer has asked for W4 to W9 to be built before the human checks (`docs/adr/0037`). The gates of W2 to W5 are not signed either.

## Suites

The first round of reviews ran at `fa526c3` and `9a6a186`. The runs below are on the code after every fix.

| Suite | Result |
|---|---|
| `./gradlew quick` | Green at every commit (the commit hook runs it). |
| `./gradlew check` | Green: 939 tests, none skipped or failed: 897 quick tests, the 36 image tests and the 6 slow ones (the bot and enemy ladders), rerun from scratch. Its run already compiled the two tests renamed after `183e4f0`. |
| `./gradlew labb` | 59 of 59 requirements, 6 of 6 guide values within tolerance (`build/labb/rapport.md`). Its numbers and plots are byte for byte those of the physics review's second round; only the step times differ. |
| `./gradlew soak` | 1,000 bot matches, 17,034,797 steps (39.4 hours of game time): 888 decided, 112 drawn, 321 ended by the 180 s limit; no problem (no NaN, no ship in a wall, no failed respawn). All 321 end when run on (telemetry). The soak plays duels only: no Waves and no level with W6's objects (open point 6). |
| `./gradlew perf` | A step at the full load of FX_R19.01: 1.232 ms on average (at most 4 ms); with eight live waves 1.276 ms. 20,000 particles: 0.775 ms a frame. Memory: no bytes allocated per object and step (−0.16). Measured at a load average of 57–69 from other builds. |
| `./gradlew :desktop:smoke` | A duel between two bots in the real window for 60 s: 11,176 frames in 68.8 s (163 a second), the main menu drawn 2.84 s after the program started and the duel 0.05 s after its key (FX_R19.04: at most 5 s and 2 s), 160 sounds started, no warning or error logged. |

## The requirements of the wave

15 requirements: **12 done, 3 in progress.** The matrix is `docs/krav/matris.md`, section W6. The scope, with what remains of each requirement larger than the wave, is `omfang.md`.

| Requirement | What is missing |
|---|---|
| FX_R06.10 | Turrets on mother ships (W8). The turret difficulty `0062` promised was not built; every turret leaves gravity out (decision J) |
| FX_R07.03.11 | What the pickup's "vapen" means (decision I) |
| FX_R11.22 | Groups sent in by an event: W7's missions, unless a wave may count as one (decision D) |

The playtest decides two done requirements that no test can (`spelprov.md`, part 2): FX_R12.04 (three difficulties: can the customer beat the easy bot, and does the hard one win?) and FX_R09.01.04 (whether the Waves are worth playing).

## Reviews

| Reviewer | Reports | Verdict |
|---|---|---|
| `arkitekturvakt` | `arkitektur.md`, `arkitektur-runda-2.md`, `-3.md` | Round 1: D1 (Javadoc behind the code) and D2 (number guards that did not reach W6's objects), fixed (`9299d37`). Round 2: no Obstacle; D3 (a null made readers and the check throw) and D4 (the freeze draft against W7), fixed (`825bc92`; `0069`). Round 3: no Obstacle; D5 (three sentences of the freeze draft were false) corrected in `0069`; N7 (a tuning set made in memory without a value made the check throw) and N8 (the walls of play built in two places) fixed (`183e4f0`). |
| `kravrevisor` | `krav.md`, `krav-runda-2.md`, `-3.md` | Round 1: two Defects (no scope document; a README row), fixed (`9299d37`). Round 2: no Obstacle; three Defects (two tags that claimed too much, an addendum's claim, the scope's "every task"), fixed (`75f8ec1`). Round 3: 0 Obstacles, 0 Defects; all 10 new tags shown, each by a caught planted fault; FX_R19.05 and FX_R19.10 stand whole. |
| `bildgranskare` | `bilder-grind.md`, `bilder-runda-2.md`, `-3.md` | 0 Obstacles, 0 Defects left. The editor, the lab screen and W6's objects (`fa526c3`), the four enemy classes (`f09a0e5`) and the Waves on Vågbrytaren (`9908d19`) approved and installed. Notes N10–N18 stand (open point 8). |
| `spelprovsledare` | `spelprov.md` | The protocol: 30 minutes in short. The pass rule is set in advance: of six duels on Tvillingarna, the customer wins at least one of three against the easy bot, the hard bot wins at least one of three, and the customer calls the bots fair or mostly fair. Findings F1–F8 are notes. |
| `flyglabb-domare` | `flyglabb.md`, `flyglabb-runda-2.md`, `-3.md` | Round 1: 1 Obstacle (H1, a ship pushed into a wall when a wave comes in), 3 Defects. Round 2: "the physics can pass"; H1, B1–B3 and W5's N4 fixed, measured by rerunning each case; one new Defect, B4 (the check did not see the frame or the pads), fixed (`530f342`). Round 3: 0 Obstacles, 0 Defects, "the physics can pass the W6 gate": B4 and the turret's stall fixed; the lab, the Waves on Vågbrytaren and six 30-minute chaos runs give round 2's numbers and sums. |
| `telemetrianalytiker` | `telemetri.md` | 0 Obstacles, 3 Defects, 8 Notes. D1 (no bot could land on a pad on a planet), D2 (an enemy hung still above a landed ship) and D3 (the minelayer rammed its own mines) fixed. W5's D1 and D2 are answered: touching bots fight on (0 of 1,000 soak matches with resting contact, 28 at W5), and the bots on Gruvan's shelves no longer fall. |
| `ban-och-uppdragskritiker` | `banor.md`, `banor-runda-2.md` | Round 1: 1 Obstacle (H1, the Waves could lock), 2 Defects. Round 2: 0 Obstacles, 0 Defects; 816 of 816 bot matches on Vågbrytaren ended, the longest after 569 s; all three fixes were needed. |

## Fixed after the reviews

- **A ship coming in pushes into room, never into a wall** (flight lab H1; `cf24d12`, `b435315`, `7977413`). What stands where a ship of a wave or a returning ship comes in goes straight away if there is room there, else in the nearest of 32 directions that has room. A computer ship's place needs room for a ship it pushes aside. A circle whose middle is in a wall is led out, not deeper in.
- **The Waves cannot lock** (level critic H1; `2260ac6`, `c0e47ea`, `4fd88e3`):
  - a player's ship landed with an empty tank comes back at its start, fuelled, with its lives;
  - a bot lands on a pad that stands on a planet;
  - a ship above a landed target comes within its gun's reach;
  - every one of the enemy ladder's matches now ends, and a test says so (`58f88d1`).
- **The minelayer** lays an anchored mine behind its motion, not in a moving body's way; an unarmed mine is solid and harmless to touch (flight lab B1, B3; `925825e`, `08c478a`). Its own mines caused 3 of its 60 deaths, where they caused 19 of 58.
- **A turret leads for the level's drag** (flight lab B2, `3f5bde0`): 95–100 % of shots hit where 0–48 % did; a stall near the meeting point is ended (`9dea5f3`).
- **Nulls and unreadable files** (architecture D3; `2eee2f9`, `56cf26c`, `6b05ade`, `4493923`). Every reader refuses a field given as null and names it, except four fields that may be null; a file whose bytes are no text is refused naming the file; both checks name a null field instead of throwing; a player's file that cannot be read is set aside and the game starts.
- **The check sees the frame and the pads** (flight lab B4, `530f342`), and the push and the check share one gap (`ba49d6c`). The world and the check take their walls from one place (`183e4f0`).
- **The check never throws:** a tuning set made in memory without one of the simulation's values is named, not thrown on (architecture round 3, N7; `183e4f0`).
- **Weapons and turrets** (architecture N1, N3, N5; `23268eb`, `e4588b3`): a weapon needs a name; a turret may not carry a mine-laying weapon; a path point outside the field is a problem.
- **Requirements and images:** tags that claimed too much removed (`31938e3`, `75f8ec1`); the images approved and installed (above).

## What this gate freezes

`docs/adr/0069`, once the customer signs:

- level format 6, with its value lists and bounds;
- tuning format 6 (95 names) and weapon format 3;
- W6's additions to `sim.api`, the order of the slots, and the present shapes of `MatchSetup`, `ShipStatus`, `BodyState` and `FreeBodyState`;
- the contract of `Simulations.check`;
- the `Bot` interface.

W7's branch already adds the mode `mission`, doors and cargo to the level format. As built, they come as level format 7 (question 1 below).

## Open points

These are carried forward. Each needs the customer's approval to stay open (`docs/adr/0009`); none has it yet.

1. **The camp on Bastionerna** (W5 level critic B1) is unchanged: the bot destroyed a camper on a pad 0 times. For the playtest, with two people.
2. **The turret difficulty** `0062` promised with the bots was not built. Every turret leaves gravity out (decision J).
3. **The Waves' rescue** (levels round 2, N1, N2; flight lab round 2, N7):
   - it covers only a ship landed upright; a dry ship lying tilted, or floating beyond the pull, is not brought back, though turning costs no fuel and the cannon's recoil moves it;
   - it gives a full repair and rearm at no cost (question 2).
4. **The physics' notes** (`flyglabb-runda-2.md`):
   - a pushed ship can lie on another for up to 0.15 s (N1);
   - a turret misses a ship that coasts on a drag level (N3) and does not lead for a zone's drag or current;
   - a moon of a moving body passes through anchored mines (N4);
   - the lead-out of a wall does not work where walls share an edge or overlap (N5); seven shipped levels have such walls;
   - teammates still ram armed mines (N6; question 3);
   - a ship that starts on its own team's anchored mine with a wall behind it stays overlapping it (N8);
   - the lab covers none of W6's physics (N9).
5. **The levels' notes** (`banor-runda-2.md`): the ring ships of waves 5 and 6 never come to the planet (N3); the pad's ends form a step two bots died on in 816 matches (N5); a dry enemy beside idle players holds a wave (N6).
6. **The bots** (telemetry): they never seek pickups and never drop their bombs; the hard bot wins 85–90 % of three- and four-player matches; under Klassisk on Bastionerna a bot's crash avoidance can reach 1,291 e/s. The soak plays no Waves and no level with objects.
7. **Shown only by bot play, not by a person:** whether a player stranded in the Waves notices what happened; no text tells them.
8. **Image notes** N10–N18: the minelayer and its fresh mine read as one at 1×; the bomber reads as a triangle; the probe's enemies are on player 2's team; **the shared pad's white is also player 3's colour** (N13, playtest F7); both images depend on the bots (N14); the image test's tolerance cannot tell a drone hanging at the edge from one coming in (N17).
9. **From the playtest protocol:** the bot's difficulty is not on screen (F3); a test play from the editor has no bot seat (F6); W8 will change the bots, so the protocol's key presses and screen words are checked again before the customer plays (F8).
10. **Architecture notes kept for later:** a pickup's weapon is not checked against the match's; the seam check's radii leave out containers, mines and the computer's classes; no hook runs on a merge without conflicts; the check's cost with very many computer ships, and the per-step cost of leading resting objects out of walls, are for `perf` (it holds, above); nothing stops the game from writing a null its reader refuses, though no writer does (round 3, N6); the fields that may be null are listed three times (N10).
11. **Requirement notes** (`krav.md`, `krav-runda-2.md`, `-3.md`):
    - an escort does not defend the ship it escorts: a fault there survives every `ai` test, while `0065` describes the defence (round 1, N2);
    - nothing tests the direction of the editor's path arrow (round 1, N4);
    - the priority order of a ship that flees is not tested (`omfang.md` says so);
    - `BotFlightTest.aBotLowOnFuelLandsOnAPadThatStandsOnAPlanetAndFillsUp` passes on a dry fall onto the pad (round 2, N1);
    - the tag FX_R12.06 on `ComputerShipTest.aMatchIsRefusedWhenAComputerShipCannotFlyThere` is thin (round 2, N6);
    - that the edge arrow points at a computer ship in the Waves is not tested; FX_R08.14 is shown for duels (round 3, N1);
    - in play, a ship whose middle is deeper in a wall than its radius stays there; the check keeps such places out of a level (round 3, N4, for FX_R04.19 later).

## Questions for the customer

Answers are written into this report with the question and the answer, word for word (`docs/adr/0009`).

The playtest protocol (`spelprov.md`, section 8) asks decisions A to M, from `0062`, `0063`, `0065`, `0066` and the reviews. Three of them are needed at this gate: D (may a wave count as the event of FX_R11.22?), I (a pickup's "vapen") and J (how hard turrets aim). Two are best answered before level format 6 is frozen: A (endless Waves) and F (a group of a class and a count). These are new since the protocol was written:

1. **Level format 6 now, or at W7?** As built, `0069` freezes level format 6 at this gate, and W7's additions (the mode `mission`, doors, cargo) come as level format 7 with a migration. The other choice is to leave level format 6 open until the W7 gate.
2. **A dry player in the Waves** comes back at its start, fuelled and repaired, with its lives. Should it rather lose a life, or stay where it is? (`0065`, gate fixes, question 1)
3. **A mine and its own team:** a teammate that rams an armed mine sets it off. Should "lets its team pass" cover a ram? (`0065`, gate fixes, question 2)
4. **A mine not yet armed** is solid and harmless to touch, but a shot or blast sets it off. Is that what arming should mean? (question 3)
5. **A turret that lays mines** is refused. Is it wanted, as a new kind of object? (question 4)
6. **A turret's lead** knows the level's drag, not a zone's drag or current, nor gravity. Should a harder turret lead for those? (question 5)
7. **The null tightening:** a null in a field that takes none is now refused in every format, frozen ones among them, without a new version (`0069`). Were such files ever meant to be read?

The builder's choices listed earlier still stand. Those for W6 are in `omfang.md` and the ADRs `0062`, `0063`, `0065`, `0066` and `0069`.

## What only a person can judge

These are in the protocol, `spelprov.md`:

- whether the bots feel fair, whether the easy one can be beaten and the hard one wins (the plan's question);
- whether the Waves are fun and grow harder as they should;
- how the enemies read in flight and at play zoom, and whether the four classes can be told apart;
- whether a player notices being brought back when stranded;
- the wave's sound, and sound, feel and fun in general;
- gamepads;
- Windows and Linux.

## The human check

What to try: `spelprov.md`, the short version (30 minutes: part 2 and questions 1 to 3, the plan's two questions), or all of it. The plan's question decides the check: are the bots fair, can the easy one be beaten, and does the hard one win?

Customer's signature, date and answers:

- Signed: ______________________ Date: __________
