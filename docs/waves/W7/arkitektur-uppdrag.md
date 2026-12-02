# W7, missions: architecture review

Reviewer: `arkitekturvakt`, 2026-12-02. Commits `573104e` (the mission format and the mission system in `sim`) and `ca438e5` (the client's mode Mission), checked against `docs/adr/0067`, `docs/arkitektur/granssnitt.md`, `docs/arkitektur/moduler.md` and `CLAUDE.md`. I read the code and ran the checks listed below. I changed no file except this report.

## State per module

- **format:** `MissionDef` and `MissionChecks` are in `api` and have Javadoc. The checks use `StrictMath`, `List.of` and `ArrayList`. Every number is bounded to ±1,000,000 and must be 0 or at least 0.000001. `references` catches the format's refusal and returns it as a problem. I found no way for it to throw. **In order.**
- **sim:** All new logic is in `internal`. The new state is all in the state sum, and it is added only when the match is a mission: strengths, orbit clocks, turret teams, counters, flags, timers, goals, waiting runs, signals and the checkpoint (`Mission.java:1386–1444`, `Bodies.java:227`, `GravityPoints.java:65`, `Turrets.hashTeams`). A stopped orbit is still a pure function of the tick (`Bodies.own`). Its velocity, a finite difference, becomes 0. `String.hashCode` in the sum (`Mission.java:1470`) is fixed by the language. Name lookups use `List.indexOf` in the mission's order. Only the player takes pickups (`World.java:228`, `takers = players`), as the ADR says. **One defect: the check can throw (below).**
- **client-core:** The display logic is in `internal`: `MissionMarks`, `GameView`, `Radar`, `GameFlow` and `DuelSetup`. It reads only `WorldView` and the events. `MissionDef` and `MissionStatus` are immutable, so the client cannot change the simulation except through `TickInput`. `clientcore.api` is unchanged. **In order.**
- **client-gdx, desktop, build, archtest:** Neither commit touches them. No rule is turned off or weakened.

## Findings

### Hinder

None.

### Brist

1. **`Simulations.check(MatchSetup)` throws when the difficulty is null.**
   - Where: `sim/.../internal/MissionRules.java:30`, `MissionDef.DIFFICULTIES.contains(setup.difficulty())`. `List.of(...).contains(null)` throws `NullPointerException`.
   - Checked: I compiled and ran a probe outside the repository against the built classes. The probe used `MatchSetup.mission(..., "medium")` with the shipped mission, which gives `[]`, and then `MatchSetup.mission(..., null)`, which gives `NullPointerException at MissionRules.problems(MissionRules.java:30)`. A null mission is reported correctly as a problem.
   - Why it matters: `Simulations.check` is frozen, and its contract says that it never throws (`Simulations.java:49`, `granssnitt.md` row `Simulations`, ADR 0067 "never throwing"). No shipped caller passes null today; the editor's test play will be the next caller.
   - Fix: compare without `contains` on an immutable list, or test for null first.
   - Rule to add: a test in `sim` that sets each component of `MatchSetup` to null in turn, by reflection over the record's components, and asserts that `check` returns problems and does not throw. It would also cover components added later.

### Notering

2. **The mission's difficulty and the bots' levels share their names by chance.** `DuelSetup.difficulty()` (`DuelSetup.java:87`) returns a name from `BOT_LEVELS`, which `GameData` checks against `bots.json`. The simulation expects `MissionDef.DIFFICULTIES`. Both lists are `easy, medium, hard` today. If one of them changes, a `difficulty` condition stops holding without any error, because `GameMatch` does not run `check`. Rule to add: a test that requires `BOT_LEVELS` to equal `MissionDef.DIFFICULTIES`, or take the mission's list directly.
3. **A mission's sound names are not checked.** `GameData.readMission` (`GameData.java:189–216`) does not check that a `sound` action names a `Sound`. `AudioDirector` (`AudioDirector.java:185–192`) silently drops a name it does not know. The shipped `explosion` happens to exist. Rule to add: `GameData` refuses a shipped mission whose sound names no `Sound.id()`, as it refuses an unknown bot level.
4. **The same rule is written twice.**
   - `Mission.SLING_RADII = 3.0` (`Mission.java:46`) repeats `SlingPassages.NEAR_ZONE_RADII` (`SlingPassages.java:13`). Both come from FX_R04.14's near zone.
   - `MissionChecks.MAX_NUMBER`, `MAX_BLAST` and the `numbers` walk (`MissionChecks.java:16, 28, 531–557`) copy `LevelChecks` (`LevelChecks.java:25, 54, 468–490`).
   - If one copy is changed, the other is left behind. Share each constant.
5. **Public API with no use outside tests (FX_R18.11).**
   - `MissionStatus.shownGoals()` (`MissionStatus.java:51`): the client filters by index instead, because this method loses the index it needs to find the goal's text.
   - `MissionDef.MODE` (`MissionDef.java:46`) is an alias of `LevelDef.MODE_MISSION`.
   - `Computers.send(String)` returns a count that its only caller ignores (`Mission.java:940`).
6. **A mission in a match of another mode is ignored without a word.** `MatchSetup` accepts a `mission` and a `difficulty` with any mode (`MatchSetup.java:71–82`). The probe showed that a duel setup carrying a mission is judged only on the level's mode. The Javadoc says "null for any other mode". `check` could report it.
7. **The interface overview is behind.**
   - In `granssnitt.md`, the status column still reads "tillägg i W5 och W6" for `SimEvent` (line 12) and `WorldView` (line 13), and "W5" for `MatchSetup` (line 9). The W7 additions are described only in the purpose column.
   - ADR 0067's list of changes does not name the new meaning of `WorldView.pullFrom`, nor that `gravityAt` and `predictPath` now follow a mission's strengths and stopped orbits. `granssnitt.md` names `pullFrom`.
   - ADR 0014 lets additions to a frozen interface through, so this is a matter of documentation only.
8. **The results list a goal that was never shown.** `GameFlow.java:1146` lists a hidden goal if an event settled it while it was hidden. The ADR addendum says the results list "the goals the player was shown".

## What I checked

- **Determinism:** I searched every new and changed file in `format` and `sim` for `Math.`, `Random`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, threads, the clock and non-final statics, and found none.
- **Floating point:** `Bodies` and `GravityPoints` multiply by `strength`. That leaves a match that is no mission bit-identical (×1.0 is exact), which agrees with "no reference sum changed".
- **Decision notes and docs:** each commit has its decision note in the same commit (FX_R18.25). `moduler.md` is updated in both commits. No module dependency is new.
- **Javadoc:** `-Xdoclint:all/protected` passes.
- **Build:** `./gradlew quick` gives BUILD SUCCESSFUL. The tasks were up to date, and the wall time is not meaningful while other builds share the machine.
- **Test times:**
  - The test results on disk showed `MissionGameTest.aMissionLostEndsWithItsResults` at 1015 s.
  - I ran it again alone and it took 1.5 s, so it is not a finding.
  - The `sim` mission suites take under 1 s.
- **Not checked:** I did not run `check`, `labb` or the render tests.
