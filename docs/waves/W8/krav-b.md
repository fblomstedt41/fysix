# W8 gate, the requirements audit, part B

Auditor: `kravrevisor`, 2026-12-09. Audited at `a67ae68` (the tip of `w8`), in a detached worktree of its own. Part A, the other requirements of the wave, is audited by another auditor in parallel. Written in English at the customer's request.

**Scope, as the caller set it:**

- set done in W8: FX_R07.03.13, FX_R09.01.05, .06, .07, .08, .09, FX_R09.07, FX_R09.08, FX_R09.09, FX_R09.17, FX_R12.09, FX_R13.07, FX_R13.10, FX_R13.11;
- from W7, set done in W8: FX_R07.13 (its last part, flags and balls);
- in progress: FX_R09.01 (the parent);
- planned and not built: FX_R11.20, FX_R12.05;
- the plan's automatic proof that falls here (`docs/genomforandeplan.md:326`): the win share of each team on mirrored levels, and the flag rule of the functional specification;
- the notes K2–K4 of the earlier review of FX_R13.10 (`docs/waves/W8/kravrevision-merge.md`).

**Verdict in a line:** no obstacle; six defects. Every requirement set done has tests that show a part of it, and none is shown by nothing. Of my 17 planted faults, 10 were caught (one only by a test of another requirement) and 7 passed every test I ran. Six of the seven change the shipped game, or a level a builder makes with the shipped editor, and no test of the requirement notices: they are the defects D1–D6, on FX_R09.07, FX_R09.08, FX_R09.01.09, FX_R09.01.07, FX_R07.13 and FX_R12.09. The seventh confirms the earlier review's K2 on FX_R13.10, which is still open (note N3). The plan's balance proof passes in my own run, but it counts a draw as half a win, so a level and mode where no team can score passes it exactly (note N2).

## What was checked, and what was not

- **Run by me, at `a67ae68`:**
  - `./gradlew quick`: `BUILD SUCCESSFUL` in 3 min 45 s on a machine loaded by another worktree's `check`, `labb` and `soak`; `kravCheck: 409 requirements, 251 done, 332 cited by tests`. `:client-core:test`, `:lab:test` and `:archtest:test` ran; the other modules' test tasks came from the build cache.
  - `FlagRuleTest` and `TeamModesTest` with `--rerun`: 3 and 11 tests, none failed. This is the plan's flag rule, run by me.
  - **17 faults planted, one at a time** (section 4). Each was compiled and run against the whole test task of its module and of the modules above it that play the team modes (for a fault in `sim`: all of `:sim:test` and `:ai:test --tests 'net.force2dev.fysix2.ai.Team*'`, and for the faults that passed also all of `:client-core:test`; for `client-core`: all of `:client-core:test`; for `ai`: all of `:ai:test`, or `PersonalityTest`; for `format`: `TeamFormatTest` and `TeamObjectsEditorTest`). Each file was put back with `git checkout` after its run, and `git status --short` was empty before the next.
  - `./gradlew :ai:slowTest --tests '…TeamBalanceTest' --tests '…PersonalityTest' --rerun`, once, with no fault planted: `BUILD SUCCESSFUL` in 14 min 1 s. `TeamBalanceTest` passed in 835 s and `PersonalityTest`'s seeded duels in 3 s. The reports they wrote, `ai/build/bots/lag.md` and `personalities.md`, equal the tables of `0081` and `0082` number for number (section 3).
- **Read by me:**
  - the texts of all eighteen requirements in `docs/krav/krav.yaml`, chapter 9's table and chapter 21 of `kravspecifikation.md`, the W8 section of `genomforandeplan.md`, and section 3.4.3 of `docs/underlag/Fysix_fs_rev01p.txt` (the flag rule);
  - in full: `FlagRuleTest`, `TeamModesTest`, `TeamFormatTest`, `TeamObjectsEditorTest`, `TeamLevelsTest`, `TeamGameTest`, `TeamClassesGameTest`, `TeamBotsTest`, `TeamBalanceTest`, `TeamMatches`, `TeamKitTest`, `PersonalityTest`, `RivalsInTheGameTest`, `TournamentTest`, `TournamentGameTest`, `RankingTest`, `StandingsFormatTest`;
  - in full: `sim.internal.TeamPlay`; in part: `World` (the loose objects' motion), `LevelRules.teamMode`, `LevelChecks.teamObjects`, `ai.internal.TeamTasks` (the flag task), `RivalBot`, `GameMatch` (the pilots and bots), `DuelSetup` (the bots' names), `GameFlow.keepRanking`, `Ranking`, `Tournament`;
  - `docs/adr/0081`, `0082`, `0083`, `0085` whole; `0080`'s questions and statuses; `0086`'s statuses; `docs/arkitektur/granssnitt.md`'s W8 rows; `README.md`'s "Det här fungerar"; `docs/waves/W8/kravrevision-merge.md`; the shipped data `assets/data/standings.json`, `personalities.json`, the two names of `tuning.json` and the five team levels' modes, bases, zones, orbits and edges;
  - `git diff ee4ac97..a67ae68 -- docs/krav/krav.yaml`: only `status:` lines changed in W8, so every test still cites the text it was written against.
- **Not checked:**
  - the full `check`, the render tests, the lab, the soak, the window, any sound;
  - part A's requirements;
  - the planted faults of `0081`, `0082`, `0083` and `0085` beyond the ones I planted again in my own form;
  - whether the modes are fun, whether the bots are worthy opponents, whether a team is told at a glance: the plan's human check ("Fyra personer spelar varje läge"), which is not made; no requirement of this part has a `manuell:` line.
- **Assumed, not seen:** what each fault that passed would do in play is told from the code and the shipped levels' files, not seen in a window. That `TeamBalanceTest` would pass with fault B3 in place is worked out from its arithmetic (section 3); I did not run it with a fault.

## 1. Verdicts

| Requirement | Prio | Verdict | Finding |
|---|---|---|---|
| FX_R07.03.13 the flag, the ball and the crystal, with mass and a home | Ska | **shown** | |
| FX_R07.13 a mode's objects put back when destroyed or out of the level (flags and balls) | Ska | **partly shown** | D5 |
| FX_R09.01.05 Strid | Ska | **shown** | |
| FX_R09.01.06 Erövra flaggan | Ska | **shown** | |
| FX_R09.01.07 Samlarkamp | Ska | **partly shown** | D4 |
| FX_R09.01.08 Boll | Ska | **shown** | |
| FX_R09.01.09 Håll zonen | Ska | **partly shown** | D3 |
| FX_R09.07 the flag rule | Ska | **partly shown** | D1 |
| FX_R09.08 flags, crystals and balls with mass | Ska | **partly shown** | D2 |
| FX_R09.09 free places filled with bots | Ska | **shown** | N1 |
| FX_R09.17 three levels per team mode | Ska | **shown** | |
| FX_R12.09 named bots with a personality and a memory | Bör | **partly shown** | D6, N4 |
| FX_R13.07 a tournament | Bör | **shown** | |
| FX_R13.10 every ship and weapon from the start | Ska | **shown** | N3 |
| FX_R13.11 a local ranking list | Ska | **shown** | N7 |
| FX_R09.01 the table of modes (`pågår`) | Ska | in progress, fairly | N5 |
| FX_R11.20, FX_R12.05 (`planerad`) | Kan | no tag, no claim | N8 |

## 2. Each requirement: its clauses and the evidence

The clauses are my own reading of the text. "Passed" means every test of the runs in the section above passed with the fault in place.

### FX_R07.03.13: "Föremålet flagga, boll, kristall ska finnas: spelföremål för lägena i kapitel 9. Egenskaper: massa, hemmabas."

Clauses: (1) the three objects exist, for the modes; (2) each has a mass; (3) each has a home base.

- (1) and (2): `TeamFormatTest.aLevelWithEveryTeamObjectIsReadWithEachFieldInPlace` reads each with its fields, and writes and reads it back the same (`TeamFormatTest.java:57`); `eachFieldOfTheTeamObjectsIsCheckedAndAWrongOneIsNamed` refuses a mass or radius of 0 for each (`:111`); `aLevelHoldsTheObjectsOfItsModesAndWhatEachModeNeeds` holds each to its mode (`:170`); `TeamObjectsEditorTest` places and changes each, and saves it (`TeamObjectsEditorTest.java:63`).
- (3): a flag must stand in a base of its team, in the format and in the editor's check (`TeamFormatTest.java:127`, `TeamObjectsEditorTest.java:134`); each object goes back to its home after a score or a loss (`FlagRuleTest.java:149`, `TeamModesTest.java:171`, `:313`).
- Fault B9 (the crystal's mass not checked) was caught.

**Shown.**

### FX_R07.13: "Föremål som ett läge eller uppdrag behöver (flagga, boll, last, uppdragsföremål) ska återställas till sin utgångsplats när de förstörs eller lämnar banan."

W7 showed the rule for loose objects, containers and cargo, and left flags and balls to W8 (`docs/waves/W7/omfang.md:31`). The team modes put their objects back through their own code, `TeamPlay.lost` (`TeamPlay.java:616`), not through W7's `Resets`. Clauses for this half: a flag or ball (and a crystal, also an object a mode needs) is put back at its home (1) when it leaves the level, (2) when it is destroyed, which for these objects is to be caught inside a body (`0081`: "lost (caught inside a body, or beyond a soft edge)").

- (1): `FlagRuleTest.aDroppedFlagThatLeavesTheFieldIsPutBackAtHome` (`:212`) and `TeamModesTest.aBallThatLeavesTheFieldIsPutBackAtHome` (`:496`), each over a soft edge.
- (2): no test. **Fault B4** (`TeamPlay.java:623`, the object caught inside a body not counted as lost) **passed**.

**Partly shown (D5).**

### FX_R09.01.05: "Läget Strid ska finnas (2–16, alla mot alla eller lag): flest poäng när tiden är ute, eller först till ett antal."

- 2–16: `TeamModesTest.eachTeamModeIsForTheNumberOfPlayersAndTheTeamsItNames` tries 1, 2, 16 and 17 (`:445`).
- All against all: `TeamGameTest.battleAllAgainstAllOffersUpToSixteenShipsAndEachIsATeamOfItsOwn` (`:88`); three ships alone in `whenTheTimeIsOutTheMostPointsWinAndEvenPointsAreADraw` (`:97`). In teams: one against one (`TeamModesTest.java:65`), and two against two to three points in `TournamentGameTest.aTeamMatchRanksEachProfileAgainstTheProfilesOfTheOtherTeamNotItsTeammates` (`:279`).
- The most points when the time is out, an even score a draw (`TeamModesTest.java:97`); the first to the limit (`:65`).
- Fault B5 (the limit reached only above it) was caught.

**Shown.**

### FX_R09.01.06: "Läget Erövra flaggan ska finnas (Två lag): hämta motståndarens flagga och ta hem den medan den egna står kvar."

- Two teams: refused otherwise (`TeamModesTest.java:478`).
- Fetch the other's flag and bring it home while the own stands: `FlagRuleTest.aTeamScoresOnlyWhenItsOwnFlagStandsAtHomeAndAfterAScoreBothFlagsAreHome` (`:73`), the plan's flag rule; bots do it (`TeamBotsTest`, `TeamKitTest`); a person and five bots play it from the setup (`TeamGameTest.java:33`).
- Faults B8 (a captured flag never goes home) and B16 (a bot carrying the flag does not head home) were caught. B8 was caught by an exception in `TeamPlay.status` (index −1), not by an assertion; it is caught all the same.

**Shown.**

### FX_R09.01.07: "Läget Samlarkamp ska finnas (2–8, ensam eller lag): flest kristaller hemburna till basen; den som bär är tyngre."

Clauses: (1) 2–8; (2) alone or in teams; (3) a point for each crystal brought home to the base; (4) the carrier is heavier.

- (1), (2): the check, as for Strid (`TeamModesTest.java:448`, `:470`); `TeamLevelsTest` plays each shipped level's check alone and in teams.
- (3): `TeamModesTest.aCrystalBroughtHomeScoresAndItsCarrierIsHeavierUntilThen` (`:146`), into a base of every team (team −1, `:138`). No test brings crystals to a base of a team, its own or the other's.
- (4): the same test, `:160` and `:168`; `aShipCarriesNoMoreCrystalsThanTheTuningAllows` (`:179`).
- **Fault B6** (`TeamPlay.java:601`: in Samlarkamp any base of any team counts as home) **passed**. Two of the three shipped Samlarkamp levels, Brunnarna and Vågskålen, have a base of team 0 and one of team 1 in play beside those of every team (`assets/levels/brunnarna.json`, `vagskalen.json`).

**Partly shown (D4).**

### FX_R09.01.08: "Läget Boll ska finnas (Två lag): dra en tung boll i vajer till motståndarens mål."

- Two teams: refused otherwise (`TeamModesTest.java:478`).
- A ball pulled on the tether into the other team's goal scores for the pulling team and goes home (`TeamModesTest.java:284`); its mass is 40 (`:278`); bots score goals (`TeamBotsTest`).
- Fault B7 (the ball weighs 1) was caught.

**Shown.**

### FX_R09.01.09: "Läget Håll zonen ska finnas (2–8): poäng för varje sekund i en zon, till exempel en bana runt en måne."

- 2–8: the check (`TeamModesTest.java:450`).
- A point each second for a team alone in a zone, none for a zone of two teams (`TeamModesTest.java:321`).
- A zone round a moon: `aZoneRoundAMoonGoesRoundWithIt` (`:346`) asserts only where `WorldView.teams().zones()` says the zone is (`:367`–`:369`). `TeamPlay.status` works the zone's place out afresh for the view (`TeamPlay.java:745`); the score is counted in `hold` from the arrays `zoneX`, `zoneY` (`:572`). No test scores in a zone that moves.
- **Fault B3** (`TeamPlay.java:572`: the score counted round the zone's own `x`, `y` from the file, not round its moon) **passed**. Månkarusellen's two zones go round its two moons and stand at `x` 0, `y` 0 in the file (`assets/levels/mankarusellen.json`). With B3, a ship in a zone as it is drawn, on its moon, scores nothing; the points are counted in a ring round the level's corner instead.

**Partly shown (D3).**

### FX_R09.07: "I Erövra flaggan ska ett lag få poäng när motståndarens flagga förs till den egna basen medan den egna flaggan står där. En tappad flagga ska ligga kvar som ett föremål i världen tills den tas eller återförs."

The functional specification (FS 3.4.3) adds: a flag the own team lacks must be brought back before any score; after a score both flags are home; a time limit or a capture limit.

Clauses: (1) a score when the other's flag comes to the own base while the own flag stands there; (2) none while the own is away; (3) both home after a score; (4) a dropped flag lies in the world as an object; (5) until it is returned; (6) or until it is taken.

- (1)–(3): `FlagRuleTest.java:73`, step by step: no score in the base while the own flag is away (`:140`–`:142`), the own flag returned by touch, then the score (`:144`–`:146`), both home and anchored after (`:149`–`:153`).
- (4), (5): dropped, not anchored, carried on with its carrier's velocity, lies until a ship of its own team returns it (`FlagRuleTest.java:115`–`:119`, `:157`–`:209`).
- (6): no test. In `TeamPlay.touch` a ship of the other team takes a flag at home or dropped alike (`TeamPlay.java:450`). **Fault B1** (only a flag at home can be taken: once dropped, the attackers can never pick it up again) **passed**, in `sim`, in the team bots' tests, and in all of `client-core`.
- A time limit or a capture limit: both, as for Strid.

**Partly shown (D1).** The plan's "Flaggregeln ur funktionsspecifikationen" is shown whole: clauses (1)–(3) and the limits. What is missing is the requirement's own last words, "tills den tas".

### FX_R09.08: "Flaggor, kristaller och bollar ska vara föremål i nivå A med massa, så att de faller i gravitation, kan knuffas och gör bäraren tyngre."

| | falls in gravity | can be pushed | makes the carrier heavier |
|---|---|---|---|
| crystal | `TeamModesTest.java:240`–`:244` | by a blast, `:246`–`:252` | `:160` |
| ball | `TeamModesTest.java:275`–`:279` | by a blast, `:518`; on the tether, `:284` | not carried: towed (the tether's mass, W7) |
| flag | **no test**: `FlagRuleTest`'s field has no gravity | **only** `assertFalse(dropped.anchored())` (`FlagRuleTest.java:119`); nothing pushes one | `FlagRuleTest.java:104`–`:105` |

**Fault B2** (`World.java:874`: a loose flag takes no gravity) **passed**. In the shipped game it would leave a flag dropped in Brunnarna's cave (20 e/s² down), or near Dubbelstjärnan's or Vågskålen's planets, hanging where its carrier was shot.

**Partly shown (D2).**

### FX_R09.09: "Lediga platser i flerspelarlägen ska kunna fyllas med datorstyrda skepp."

- Filled: a flag match of one person and five bots (`TeamGameTest.java:33`), a Strid of two persons and fourteen bots (`:88`), a team match of two persons and two bots recorded with each slot's bot level and played back (`TeamClassesGameTest.java:101`), a free place's bot drawn in its own class (`:178`).
- Flown: **fault B11** (`GameMatch.java:221`: a free place's ship gets no controls at all) was **caught only by `RivalsInTheGameTest.theFreePlacesOfATeamModeAreNamedOpponentsTooEachNameOnceAndThenNumbered`**, which cites FX_R12.09: no free place's bot was shot down within a minute. Every test that cites FX_R09.09 passed. `TeamGameTest`'s flag match asserts the results' title only by its pattern, which a draw at 0 - 0 meets (`TeamGameTest.java:77`–`:78`), and `aBotInAFreePlaceIsDrawnInItsOwnClassNotInPlayerOnes` saw the free place's ship in player 1's view though it was given no controls.
- `TeamKitTest`'s two tests cite FX_R09.09 but fill no free place (the earlier review's K6, unchanged).

**Shown** by the suite, not by its own tests (N1).

### FX_R09.17: "Spelet ska levereras med minst 3 banor för varje lagläge."

- `TeamLevelsTest.everyTeamModeShipsWithThreeLevelsOrMoreThatArePlayedAndEdited` (`:31`): each team mode on three levels or more of `GameData.LEVELS`, each playable by every number of ships its mode allows, opened in the editor without a problem and saved back the same. By the files: each of the five modes is on exactly three of the five team levels.
- Fault B10 (Brunnarna not shipped) was caught ("flag: 2 shipped levels").

**Shown.**

### FX_R12.09: "Datorstyrda motståndare i flerspelarlägen ska ha namn och personlighet (anfallslust, försiktighet) och minnas vem som senast sköt ned dem."

Clauses: in the multiplayer modes, the computer's opponents (1) have names, (2) have a personality of aggression and caution, (3) remember who last shot them down.

- (1): in the setup and the results (`TournamentGameTest.java:343`); every bot of a match is its seat's named rival (`RivalsInTheGameTest.java:33`); a team mode's free places too, each name once and then numbered (`:84`).
- (2) in the bot: `PersonalityTest` shows that a trait scales the bot's numbers it names (`:66`), and over seeded duels that a cautious bot fires from farther and an aggressive one fires more (`:401`, slow; run by me, as listed above).
- (2) in the game: **no test.** `GameMatch.character` hands `Bots.rival` the named bot's aggression and caution (`GameMatch.java:316`). `RivalsInTheGameTest` checks each rival's `name()` and `DuelSetup.botPersonalityOf`, which returns a name (`DuelSetup.java:329`), and `Rival` shows no trait. **Fault B12** (every bot of the game given aggression and caution ½, under its own name) **passed** all of `client-core`.
- (3): `PersonalityTest.java:147`, `:296`; in the game, from the match's own events (`RivalsInTheGameTest.java:76`–`:80`). Fault B17 (the memory kept, the grudge not acted on) was caught.

**Partly shown (D6).** Race bots are named without a personality (N4).

### FX_R13.07: "En turnering för upp till åtta lokala spelare ska kunna spelas, alla mot alla, med 3 poäng för vinst och 1 för oavgjort."

- Up to eight: the setup's eight rows (`TournamentGameTest.java:142`–`:157`); eight guests make 28 matches (`:229`); fewer than two cannot start (`:269`–`:274`).
- All against all: every pair once, no one twice in a round, for 2 to 8 (`TournamentTest.java:48`).
- 3 and 1: asserted as numbers in the table (`TournamentTest.java:94`, `:98`) and in the shipped `data/standings.json` (`StandingsFormatTest.java:196`–`:197`); played from the menu with its table between matches, kept and resumed after a restart (`TournamentGameTest.java:136`).
- Fault B15 (a draw gives a win's points) was caught.

**Shown.**

### FX_R13.10: "I flerspelarlägen ska alla skepp och vapen vara tillgängliga från början."

- Offered: every mode but Uppdrag offers the four classes with each of their five choices, in a game with no profile or progress (`TeamClassesGameTest.java:49`); the classes carry every weapon but the shrapnel (`ClassesGameTest`).
- Flown: the chosen class is flown in the duel (`ClassesGameTest`) and in Erövra flaggan (`TeamClassesGameTest.java:128`–`:129`).
- **Fault B13** (Håll zonen flies the fighter whatever is chosen) **passed** all of `client-core`. This is the earlier review's K2, now shown by a planted fault (N3).

**Shown**, as the earlier review judged: "tillgängliga" is asserted in every mode; that the choice is then flown rests on one line for all modes (`GameMatch.java:173`).

### FX_R13.11: "En lokal ranglista mellan profiler ska bestå mellan spelomgångar och uppdateras efter varje match."

- Between profiles: Elo by pairs on different sides, not teammates, not against bots (`RankingTest.java:79`, `TournamentGameTest.java:279`).
- Lasting: saved after the match, read at the next start (`RankingTest.java:52`, `TournamentGameTest.java:90`, `:112`); a broken or newer file set aside (`RankingTest.java:137`).
- After every match: a duel, a tournament's duel and a Strid in teams are ranked (N7).
- Fault B14 (the list not saved after a match) was caught by four tests.

**Shown.**

### FX_R09.01 (`pågår`): "Lägena i tabellen ska finnas, i de milstolpar som anges."

Chapter 9's table has ten modes. Built and done: Duell (.01), Lopp (.02), Uppdrag for one and for two to four together (.03, FX_R09.12, `0086`), Vågor (.04), Strid, Erövra flaggan, Samlarkamp, Boll and Håll zonen (.05–.09), and Sandlåda for one (FX_R09.13, W2). **Missing:** the table's "Sandlåda, 1–4". The sandbox is the flight lab's (`LabSession`), flown by one; the game's list of modes has no sandbox (`GameData.java:61`). Staying `pågår` is fair. But `0086:114` says it stays in progress because the mother ship's mode is not done, and the table has no such mode (N5). The one test that cites it, `TeamLevelsTest`, shows a part: the team modes' levels.

### FX_R11.20 and FX_R12.05 (`planerad`)

No test cites either (`git grep`). No ADR, README row or wave document claims either is built; `0080:153` names FX_R11.20 "not this part's". No W8 document says what becomes of FX_R12.05 (N8).

## 3. The plan's automatic proof

**The flag rule** (`FlagRuleTest`, run by me): shown, clauses (1)–(3) of FX_R09.07 and both limits. See FX_R09.07 above for what it leaves out.

**"På speglade banor ligger vinstchansen per lag inom 50 ± 5 %"** (`TeamBalanceTest`, tag `slow`): **passed in my run**, 835 s. Each of its fifteen rows equals `0081`'s table number for number. Team 0's share lies between 48.4 % (Brunnarna, Boll) and 54.0 % (Fyrklövern, Strid). 5,114 of the 6,000 matches end with points scored. That the five levels are mirrored I took from `0081:78`; I did not check their coordinates.

What it measures, by reading `TeamBalanceTest.java:48`–`:93`:

- **A draw counts half to each team** (`share0`, `:48`–`:50`). A level and mode where no team ever scores gives exactly 50 % and passes. The guard against that, "most matches end with points scored" (`:91`–`:93`), is summed over all fifteen rows, not held per row. So fault B3, which moves Månkarusellen's scoring zones to the level's corner, where no bot goes, would pass it: that row's 400 matches become draws, or nearly all, and a draw counts 50 %; the other rows' matches with points (`0081`'s table: 5,114 of 6,000, of which Månkarusellen's Håll zonen 400) still make far more than half. Worked out, not run.
- **Rows that are mostly draws say little.** Brunnarna's Boll has 305 draws of 400, and 97 matches with points. Its share of the decided matches alone is 43.2 % (41 of 95), outside 45–55 %; with 95 decided matches the interval is about ±10 points, so the test cannot tell. The "95 % interval" in its report is computed over all 400 matches (`:113`), as if a draw were as informative as a win.
- **It flies `Bots.duel` with the cannon only, in the fighter** (`TeamMatches.java:82`, `:100`; `BotWorlds.java:121`; `0083`): not the game's bots, which are named rivals with every class's kit and a personality (`0085`).
- `0081`'s question 5 to the customer ("Is this the proof the plan means?") is open.

## 4. Every fault planted

Each was planted alone, compiled, run, and put back. "sim + team bots" is all of `:sim:test` (58 classes) and `:ai:test --tests 'net.force2dev.fysix2.ai.Team*'` (`TeamBotsTest`, `TeamKitTest`); "client-core" is all of `:client-core:test` (79 classes).

| # | Requirement | Fault | Where | Run | Result |
|---|---|---|---|---|---|
| B1 | FX_R09.07 | a dropped flag cannot be taken by the other team, only returned | `TeamPlay.java:450` | sim + team bots; client-core | **passed** |
| B2 | FX_R09.08 | a loose flag takes no gravity | `World.java:874` | sim + team bots; client-core | **passed** |
| B3 | FX_R09.01.09 | a zone's score counted round its place in the file, not round its moon | `TeamPlay.java:572` | sim + team bots; client-core | **passed** |
| B4 | FX_R07.13 | an object caught inside a body is not lost, so never put back | `TeamPlay.java:623` | sim + team bots; client-core | **passed** |
| B5 | FX_R09.01.05 | first to N needs N + 1 | `TeamPlay.java:663` | sim | caught: `TeamModesTest.inBattleEachShipDestroyedByAnotherTeamScoresAndTheFirstToTheLimitWins` ("two kills to the limit": 3) |
| B6 | FX_R09.01.07 | in Samlarkamp any team's base takes crystals | `TeamPlay.java:601` | sim + team bots; client-core | **passed** |
| B7 | FX_R09.01.08 | the ball weighs 1 | `TeamPlay.java:635` | sim + team bots | caught: `TeamModesTest.droppedCrystalsAndTheBallFallInGravityAndArePushed` (mass 1.0, not 40) |
| B8 | FX_R09.01.06, FX_R09.07 | a captured flag never goes home | `TeamPlay.java:485` | sim + team bots | caught, by an exception (index −1 in `TeamPlay.status`): `FlagRuleTest`'s score test, `TeamBotsTest`, `TeamKitTest` |
| B9 | FX_R07.03.13 | a crystal's mass not checked | `LevelChecks.java:364` | `TeamFormatTest`, `TeamObjectsEditorTest` | caught: `TeamFormatTest.eachFieldOfTheTeamObjectsIsCheckedAndAWrongOneIsNamed` |
| B10 | FX_R09.17 | Brunnarna not shipped | `GameData.java:56` | `TeamLevelsTest`, `TeamGameTest` | caught: `TeamLevelsTest` ("flag: 2 shipped levels") |
| B11 | FX_R09.09 | a free place's ship gets no controls | `GameMatch.java:221` | client-core | caught, **only** by `RivalsInTheGameTest.theFreePlacesOfATeamModeAreNamedOpponentsTooEachNameOnceAndThenNumbered` (FX_R12.09) |
| B12 | FX_R12.09 | every game bot flies aggression and caution ½ under its own name | `GameMatch.java:316` | client-core | **passed** |
| B13 | FX_R13.10 | Håll zonen flies the fighter whatever is chosen | `GameMatch.java:173` | client-core | **passed** |
| B14 | FX_R13.11 | the ranking list not saved after a match | `Ranking.java:134` | client-core | caught: `RankingTest.aWinBetweenTwoNewProfiles…`, three of `TournamentGameTest` |
| B15 | FX_R13.07 | a draw gives a win's points | `Tournament.java:236` | `TournamentTest`, `TournamentGameTest` | caught: `TournamentTest.theTableGivesThreeForAWinAndOneForADrawAndOrdersByPointsThenWins` |
| B16 | FX_R09.01.06 | a bot carrying the other's flag does not head home | `TeamTasks.java:240` | all of `:ai:test` | caught: `TeamBotsTest.botsScoreInEveryTeamModeAndEveryMatchEnds` ("flag: the bots scored in four matches") |
| B17 | FX_R12.09 | a shot-down bot remembers but keeps no grudge | `RivalBot.java:85` | `PersonalityTest` | caught: `aBotPrefersTheShipThatLastShotItDown…`, `inATeamModeABotKeepsItsGrudge…` |

## 5. The earlier review's notes K2–K4

`0083`'s "Consequences" took in K1 and K5 and left K2 and K4 "for the wave"; K3 waits for the customer. At `a67ae68`:

- **K2, the chosen class flown only in the duel and in Erövra flaggan: open.** Confirmed by B13. No test was added: `TeamClassesGameTest` is unchanged since `b8846c2`, the commit that review looked at.
- **K3, "all weapons" read as "every weapon carried by some class": open.** `0080`'s question 3 to the customer is unanswered in every document I read.
- **K4, a chosen class refused on a player's own level: open.** `setup.cannotStart` is still listed as reached by no walk (`TextWalkTest.java:1025`–`:1026`).
- K6 (not asked, but beside K2): `TeamKitTest` still cites FX_R09.09 and fills no free place.

## 6. Claims in documents

- **The data against the texts and chapter 21.** Chapter 21 has no value of its own for the team modes, the tournament or the bots. The values the modes lean on, `respawn.delay` 2 and `respawn.invulnerable` 2 (`assets/data/tuning.json:27`–`:28`), are its "Återuppståndelse: 2 s väntan, 2 s osårbarhet". `data/standings.json` gives 3 for a win and 1 for a draw, as FX_R13.07 says. `mode.reach` 4 and `collect.carry` 3 (`tuning.json:118`–`:119`) and the eight named bots of `personalities.json` are as `0081` and `0082` give them. Each team level has the modes `0081`'s table gives it, and each team mode is on exactly three levels.
- **`README.md`** "Det här fungerar" has no W8 row, and names none of the modes, the tournament, the ranking or the bots' names. Nothing to strike.
- **`docs/arkitektur/granssnitt.md`**, the W8 rows (`RankingDef`, `StandingsDef`, `PersonalitiesDef`, `TournamentDef`, `TeamStatus`, `FlagStatus`, `ZoneStatus`, the five object records, `ObjectKind`, `Bots.rival`, `Rival`): each describes what the code has; none claims a test.
- **`0081`, "What the tests show":**
  - "a zone round a moon goes round with it" is true of the view only (D3).
  - "bots score in every mode (a kill, a capture, crystals, a goal, a held second)": true by reading `TeamPlay`, where a mode scores only its own kind; `TeamBotsTest` does not assert the kind (N6).
  - The rest holds against the tests as I read them.
- **`0081`, the balance:** "the test shows the levels fair to that precision" is too strong for the rows that are mostly draws (section 3). Its numbers agree with my run (section 3).
- **`0082`:** the measured table of personalities agrees with my run number for number; its planted faults name tests that exist.
- **`0085`:** "`botPersonalityOf` the named bot whose traits it flies with. Shown by `RivalsInTheGameTest…`: … "Cleo 2" flying Cleo's personality". The test shows that the place is *assigned* Cleo's name as its personality (`RivalsInTheGameTest.java:141`); that it flies with Cleo's traits is shown by nothing (B12, D6).
- **`0086:114`:** FX_R09.01 "stays in progress: every mode of its table but the mother ship's is now done". The table has no mother ship's mode; what is missing is Sandlåda for two to four (N5).

## Findings

### Obstacle

None. Every requirement set done has tests that show a part of it, and no document claims a W8 requirement works that is not at least partly shown.

### Defect

**D1. FX_R09.07: that a dropped flag can be taken again is not shown.**
- **What.** The requirement says a dropped flag lies in the world "tills den tas eller återförs". The tests show it returned by its own team (`FlagRuleTest.java:157`); none lets a ship of the other team pick a dropped flag up.
- **Where.** Fault B1, `TeamPlay.java:450` (`!hasFlag` → `!hasFlag && item.where == Where.HOME`): passed `sim`, the team bots' tests and all of `client-core`.
- **Why it matters.** With it, once a carrier is shot down its teammates can no longer pick the flag up where it fell; it lies until the defenders return it. That changes every flag match in which a carrier is shot down, and no test would notice.
- **Missing.** In `FlagRuleTest`, a second ship of the attacking team that touches the dropped flag and carries it on (`ObjectTaken`, `FlagStatus.Where.CARRIED`).

**D2. FX_R09.08: that a flag falls in gravity and can be pushed is not shown.**
- **What.** The crystal and the ball are shown to fall, lie and be pushed; the flag only to be not anchored (`FlagRuleTest.java:119`), in a field with no gravity.
- **Where.** Fault B2, `World.java:874`: passed every run.
- **Why it matters.** The requirement names all three objects. Brunnarna is built round "what is dropped falls to the bottom" (`0081:84`). The shared code makes a flag fall today; no test would see one that stopped falling or could not be pushed.
- **Missing.** In `TeamModesTest.droppedCrystalsAndTheBallFallInGravityAndArePushed` or a flag test of its own: a flag dropped under a pull falls, and a blast moves it.

**D3. FX_R09.01.09: scoring in a zone that moves with its moon is not shown; the test reads only the view.**
- **What.** `TeamModesTest.aZoneRoundAMoonGoesRoundWithIt` (`:346`) compares `WorldView`'s zone with the moon. The view's place is worked out in `TeamPlay.status`; the score uses `zoneX`, `zoneY` in `hold`.
- **Where.** Fault B3, `TeamPlay.java:572`: passed every run.
- **Why it matters.** Månkarusellen, one of the three shipped Håll zonen levels, has its two zones round its two moons. With the fault, a ship in a zone as the screen draws it scores nothing. The points are counted in a ring round the level's corner (0, 0), where the file places the zones. `0081:94` says "a zone round a moon goes round with it", which only the view bears out. And the balance proof would not see it (section 3).
- **Missing.** A ship that keeps pace with the moon inside its zone scores a point a second, and one at the zone's `x`, `y` in the file does not.

**D4. FX_R09.01.07: that crystals score only in a base of the carrier's team, or of every team, is not shown.**
- **What.** Both crystal tests use one base of every team (`TeamModesTest.java:138`). No test brings crystals into a team's base.
- **Where.** Fault B6, `TeamPlay.java:601` (in Samlarkamp, any base counts): passed every run.
- **Why it matters.** "hemburna till basen" is home, to the own base. Brunnarna and Vågskålen ship Samlarkamp with a base of each team in play beside the shared ones. With the fault, a ship that flies into the other team's base scores there.
- **Missing.** In two teams with a base each: crystals brought into the other team's base score nothing and stay carried; into the own, they score.

**D5. FX_R07.13, flags and balls: "när de förstörs" is not shown for the team modes' objects.**
- **What.** The team modes put back their objects through `TeamPlay.lost` (`:616`), apart from W7's `Resets`. Its branch for an object caught inside a body is not tested; its branch for a soft edge is.
- **Where.** Fault B4, `TeamPlay.java:623` (`free.crushed[f] || outside` → `outside`): passed every run.
- **Why it matters.** A flag, ball or crystal caught by a moving body would never come back, and the match would go on without it. Of the shipped team levels only Månkarusellen has moving bodies, and its modes have crystals, not flags or balls. So in the shipped game the fault touches only crystals there. It touches every level a builder makes with a moon and a flag or a ball, and the editor allows that. W7 set this requirement aside for exactly this half (`docs/waves/W7/omfang.md:31`), and only half of it is shown.
- **Missing.** A ball or flag crushed by a moving body (as `ResetTest` does for W7's objects) is put back at its home when the place is clear.

**D6. FX_R12.09: that the game's bots fly with their named personality is not shown.**
- **What.** `PersonalityTest` shows `Bots.rival` acting on a personality it is given. In the game, `GameMatch.character` (`:316`) gives each bot its named bot's aggression and caution. No test reads what the game gives. `RivalsInTheGameTest` and `TournamentGameTest` check names, and a name returned by `botPersonalityOf`.
- **Where.** Fault B12 (every bot given ½ and ½ under its own name): passed all of `client-core`.
- **Why it matters.** The requirement is about the opponents in the game's multiplayer modes. With the fault, Ada, Cleo and Frej would all fly as Dag, and every test would pass. `0085` says the test shows "Cleo 2" flying Cleo's personality; it shows the name only.
- **Missing.** For a seat's bot and a free place's bot, assert the aggression and caution the rival was made with (`Rival` could expose its personality), or compare its controls with a `Bots.rival` made with the named traits over a few hundred steps.

By rule 1 of `CLAUDE.md`, each of FX_R09.07, FX_R09.08, FX_R09.01.09, FX_R09.01.07, FX_R07.13 and FX_R12.09 should go back to `pågår` until its missing assertion is there, or the assertion should be added before the gate report is written.

### Note

**N1. FX_R09.09 is held by a test of another requirement.** Fault B11 (the free places' ships get no controls) was caught only by `RivalsInTheGameTest` (FX_R12.09). The deciding assertion is that a free place's bot gets shot down within a minute. No test that cites FX_R09.09 sees whether a free place is flown; `TeamGameTest`'s check of the results' title allows a draw at 0 - 0. Tagging `RivalsInTheGameTest`'s free-place test FX_R09.09, or asserting in `TeamGameTest` that a free place's ship moves and fires, would put the evidence where the matrix looks. K6 (`TeamKitTest`'s tags) is unchanged.

**N2. The balance proof cannot fail for a mode no team can score in.** Section 3. A per-row floor of matches with points, or the share counted over decided matches with the interval taken from their number, would make it bite. It also flies `Bots.duel` with the cannon only, not the game's bots (`0083`). `0081`'s question 5 is open.

**N3. FX_R13.10: the earlier review's K2–K4 are still open at the gate.** `0083` left K2 and K4 "for the wave", and K3 waits for the customer (section 5). K2 is now confirmed by fault B13. The fix it asked for, each mode started in a class other than the fighter, is still the one that would close it.

**N4. FX_R12.09 in the race.** A race's bot is named and has no personality (`0085`'s table: "None: the racing bot"). A race is a multiplayer mode and its bot an opponent. That the requirement covers only the fighting modes is the builder's reading, not put to the customer among `0082`'s six questions.

**N5. FX_R09.01's reason in `0086:114` is wrong.** It says the mother ship's mode is all that is left. The table has no such mode. What is left is Sandlåda for 1–4: the sandbox is in the flight lab for one, and not among the game's modes (`GameData.java:61`).

**N6. `TeamBotsTest`'s table of modes has a third column, the kind each mode scores (`:28`–`:34`), that the test never reads.** It asserts points of any kind (`:46`–`:48`). By reading `TeamPlay`, each mode scores only its own kind, so the claim in `0081:95` holds; the assertion it seems meant to have is not there.

**N7. FX_R13.11, "efter varje match":** a duel, a tournament's duel and a Strid in teams are ranked in tests. A race and the other four team modes go through the same `GameFlow.keepRanking` (`:837`), by reading, untested. Low weight.

**N8. FX_R12.05 is planned for W8, and no W8 document says what becomes of it.** FX_R11.20 is named "not this part's" in `0080:153`. Neither has a tag or a claim. The gate report should say whether both are left out of W8 or moved.

**N9. The team bots' shares are numbers in code:** `TeamTasks.DEFENDED_TEAM` (3), `TETHER_SHARE` (0.7), `GUARD_SHARE` (0.3) and `HOOK_SHARE` (0.97) (`TeamTasks.java:144`, `:409`, `:412`, `:454`). `CLAUDE.md` puts tuning values in data files. This is for `arkitekturvakt` to weigh; it does not change any verdict here.

## What I cannot verify

Whether the modes are fun and fair for people, and whether a cautious or aggressive bot reads as a character. Whether a person tells the teams apart, and finds a dropped flag, the ball or a zone round a moon on the screen. Whether a tournament of eight works on one keyboard. These are the plan's human check, four people playing each mode, which is not made.

## Counts

| | Planted | Caught | Passed |
|---|---|---|---|
| Aimed at clauses I suspected were not asserted | 8 (B1–B4, B6, B11, B12, B13) | 1 (B11, only by another requirement's test) | 7 |
| Aimed at clauses the tests name | 9 (B5, B7–B10, B14–B17) | 9 | 0 |
| **All** | **17** | **10** | **7** |

Of the seven that passed, six change a match in the shipped game or in a level the shipped editor can make, and are the defects D1–D6. The seventh, B13, is the earlier review's K2 (N3).
