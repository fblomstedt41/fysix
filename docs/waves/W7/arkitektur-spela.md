# W7, part A (what a player meets around a mission): architecture review

Reviewer: the part's builder, by the method of `arkitekturvakt` (`.claude/agents/arkitekturvakt.md`), 2026-12-03. This is a review of my own work, so it is not independent; an `arkitekturvakt` run at the W7 gate should read it as a list of what to look at, not as a verdict. Commits `e05fa6f`, `3824de2`, `8ff637d`, `56e6119`, `1a03935` and `e09d256`, against `64b6faf` (the tip of `w7` before the part), checked against `docs/adr/0070`, `docs/arkitektur/granssnitt.md`, `docs/arkitektur/moduler.md` and `CLAUDE.md`. The fixes this review asked for are in the commit that brings this report.

## State per module

- **format:** two new formats, `CampaignDef` (campaign 1) and `ProgressDef` (progress 1), and three new fields in the mission format 1 (`stars`, `summaryWon`, `summaryLost`). All in `api` with Javadoc; the checks in `internal.DataChecks` and `MissionChecks`. Both new readers refuse a missing list, a gap in one, an unknown field (the strict reader) and every value of no meaning. The level format is untouched: `LevelDef`, `LevelV5ToV6` and `FormatVersion.LEVEL` (6) have no diff. The tuning format 7 grew by nine names without a new version (finding 4). **In order.**
- **sim:** `MissionStatus` has three new components; `SimEvent` a new record and enum (additions as `0055` counts them). The new logic is in `internal`: `Feats`, and small changes to `Mission`, `Combat`, `Shots`, `Tuning` and `World`. Everything new that decides a later event is in the state sum: what each ship is doing round each body, a shot's first way, a mission's damage, stars and level of difficulty. The reference sums changed for that and for the two tuning names; with those left out of the sum, `DeterminismTest`, `MatchDeterminismTest` and the version 1 recording sample give their old values (I ran this). **One defect, fixed (finding 2).**
- **session:** no change in `main`; the test fixture's tuning and the version 1 sample's end sum.
- **client-core:** the display, menus and files: `Progress`, `MessageBoard`, `MapView`, `StuntScore`, `Stars`, and changes to `GameFlow`, `GameView`, `GameData`, `GameMatch`, `DuelRecording`, `AudioDirector`, `ClientTuning`. It reads only `WorldView`, the events and the game's files; nothing reaches the simulation but `TickInput`. In `api`: `Sound.TYPE` and `Action.MAP` (additions, `0034`), and a sentence in the Javadoc of `HomeFiles`. **Two methods used only by a test, removed (finding 1).**
- **client-gdx, desktop:** no change in `main`. The map, the board and the campaign are drawn by what draws a pane and a menu today. The test-only `RenderProbe` renders three new probe images.
- **build, archtest:** no change. No rule is turned off or weakened.

## Findings

### Hinder

None.

### Brist

1. **Code used only by a test (FX_R18.11).** `MessageBoard.done()` and `finish()` (`client-core/.../internal/MessageBoard.java`) were called only from `MessageBoardTest` once the briefing was made to start on Enter whether typed out or not. **Fixed:** both removed; the test shows the same through `visible()`.
2. **A touch in the step a ship enters a near zone was not counted.** `Feats.step` looked for a ship's collisions with a body only when the ship was already in the body's near zone from the step before, and the zone's entry then set the touch to false. A ship that came into the zone and hit the body in one step would have its pass told as a sling or a near pass although it touched. **Fixed:** each step's hits are marked first (`hitNow`) and counted in the step of entry and of leaving. No test shows the case: it needs a ship that covers two radii of a body in 1/120 s, which only a small body and a very fast ship allow. The reference sums did not change.

### Notering

3. **A sling and a lap are counted by two pieces of code.** `Mission.flown` (the goal Aerobatics, FX_R10.02.08) and `Feats` (FX_R13.05) share the quarter turn (`Mission.SLING_SWEEP`, made package-visible for it) and the near zone (`SlingPassages.NEAR_ZONE_RADII`), but each walks round the body itself: the goal round where the body stood at the start of the step (`bodies.x`), `Feats` round where it stands at its end (`bodies.nextX`), as `SlingPassages` does. On a moving body they can disagree for one step. A shared walk would remove the doubt; this part did not touch the goal's tested code.
4. **The tuning format 7 grew without a version.** Nine names were added (`board.charsPerSecond`, `feat.nearPass`, `feat.curveDegrees`, five points and `feat.shownSeconds`), as `0068` added five. `TuningV6ToV7` gives a version 6 file all of them. A version 7 file written between `0068` and this part would now be refused for the missing names; none was shipped. When W7's gate freezes version 7, its names should be counted from the file, not from this note.
5. **Two reference images already differ, and this part changes one of them.** At `64b6faf`, before the part, `./gradlew :client-gdx:renderTest` fails for `lab-screen.png` (128 pixels differ) and `editor.png` (49,863); I ran it on an exported copy. After the part: `lab-screen.png` 122 pixels (the tuning panel's "(76 till nedanför)" becomes "(85 till nedanför)", the nine new names), and `editor.png` byte for byte the same as before. Both are for `bildgranskare` and a `golden` commit.
6. **Progress follows a profile by its name.** `framsteg.json` names a profile, not an id. A rename in the game carries the progress along and a deletion removes it; a profile renamed by editing `profiler.json` by hand loses its progress. Profiles have no id in format 1, which is frozen.
7. **A mission's playback rebuilds the pilot from the mission**, not from the slot recorded in the setup line (`DuelRecording.playMission`). A recording made with another start would end in another state and be refused by the end sum, so nothing wrong passes; the recorded slot is kept for a reader of the file.
8. **A shrapnel hit can count as a curved shot.** `Feats.hit` looks at any shot of a ship that hits another; shrapnel is booked to the ship whose shot destroyed its source. Only a strong field turns shrapnel 30° before it hits, so it will be rare; the customer may want only aimed shots counted.
9. **`HomeFiles`, frozen at W5 (`0064`), is unchanged in its methods.** Only its class Javadoc gained "the progress in missions". `framsteg.json` goes through `read`, `write` and `setAside` as the records and the profiles do.

## What I checked

- **Decision notes in the same commit:** every commit of the part that touches an `api` package or a format has `docs/adr/0070` staged (the hook requires it, and `git show --stat` of each confirms it): `e05fa6f` (`MissionDef`, `MissionChecks`, `MissionStatus`), `3824de2` (`CampaignDef`, `ProgressDef`, `Formats`, `FormatVersion`, `HomeFiles`), `8ff637d` (`Sound`), `56e6119` (`Action`), `1a03935` (`SimEvent`). `granssnitt.md` is updated in each of them; `moduler.md` in each from `3824de2` on, which also added the first commit's stars to it.
- **Logic in client-gdx or desktop:** `git diff 64b6faf --name-only` lists only `client-gdx/src/test/.../RenderProbe.java` among them.
- **A way into the simulation besides `TickInput`:** the new client classes read `WorldView`, `MissionStatus` (immutable) and the events. `MapView` builds a `DrawList`; `StuntScore` counts events.
- **Determinism:** I searched every added line in `sim/src/main` and `format/src/main` for `Math.`, `Random`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, threads, the clock and non-final statics, and found none. `Feats` uses `StrictMath` and arrays, walks ships and bodies in index order, and clears its per-step marks with `Arrays.fill`.
- **The physics unchanged:** with the two new tuning names, `Feats.hash` and the shots' first way left out of the sum, the three reference sums are the old ones (run on the worktree, then put back).
- **Unused code:** each new method is called by the game (`grep`): `Progress`'s eight, `StuntScore`'s, `MapView.build`, `GameView.takeTyped` and `aerobaticsResults`, `AudioDirector.pass`, `DuelRecording.missionHeader`, every new `ClientTuning` accessor. The two that were not are finding 1.
- **Javadoc:** `-Xdoclint` passes in `quick`.
- **Build:** `./gradlew quick --rerun-tasks` passed in 83 s, under the 90 s of `CLAUDE.md` but close to it. `./gradlew labb`: 65 rows marked as requirements, all met.
- **Not checked:** `./gradlew check` and its slow tests (the forty 180 s chaos seeds), and how anything looks or sounds.
