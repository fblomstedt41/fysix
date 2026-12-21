# W7, part A (what a player meets around a mission): audit of the requirements set to done

Auditor: the part's builder, by the method of `kravrevisor` (`.claude/agents/kravrevisor.md`), 2026-12-03. A review of my own work, so not independent: the W7 gate's `kravrevisor` should plant its own faults. Commits `e05fa6f` to `e09d256` and the fix commit that brings this report, against `64b6faf`.

## What was checked

- **Checked:** `./gradlew quick` passes: `kravCheck: 409 requirements, 210 done, 292 cited by tests` (202 done at `64b6faf`).
- **Checked:** `git diff 64b6faf -- docs/krav/krav.yaml` changes only `status:` lines: FX_R10.07, FX_R10.10, FX_R10.11, FX_R13.05, FX_R13.06, FX_R16.08 from planned to done, and FX_R13.09 and FX_R19.09 from in progress to done. No requirement's text changed.
- **Read:** the text of each of the eight, and every test of the part that cites them: `MissionFormatTest` (the stars' and summaries' tests), `CampaignFormatTest`, `MissionStarsTest`, `AerobaticsTest`, `MissionGameTest`, `CampaignGameTest`, `MapViewTest`, `AerobaticsGameTest`, `internal.ProgressTest` and `internal.MessageBoardTest`; and the code they exercise.
- **Checked by planting faults.** While building, 63 faults were planted one at a time in the worktree, each in a form that compiles, the named tests run, and the file put back by a script (`docs/adr/0070`, "Planted faults"). For this audit I planted six more of my own, aimed at the parts of each text the first set had not aimed at:

| # | Fault planted | Requirement | Result |
|---|---|---|---|
| K1 | The progress is written to another file than the one read | FX_R10.11 "saved", FX_R19.09 | caught by `CampaignGameTest` (two tests) and `ProgressTest` |
| K2 | The results show no summary | FX_R10.07 "a summary after" | caught by `MissionGameTest.theSummaryIsTypedOutAfterTheMission` |
| K7 | A profile's page shows the guest's progress | FX_R13.09 "progress" | caught by `CampaignGameTest.aProfileKeepsItsOwnProgressThroughARenameAndShowsIt` |
| K9 | The stunt just flown is never shown, only the sum | FX_R13.05 "visible recognition" | caught by `AerobaticsGameTest` |
| K10 | The board types with the menu's sound | FX_R10.07 "with sound" | caught by `MissionGameTest.theBriefingIsTypedOutOnTheBoardWithASoundAndTheMissionStartsFromIt` |
| K12 | The bodies are drawn as rings, not discs, on the map | FX_R16.08 "bodies" | caught by both `MapViewTest` tests |

  All 69 were caught. One, C8 (a lost mission kept as won), survived every test when first planted; a test was written for it. Eight first tries did not compile, or missed their line after formatting, and were planted again; they are not counted as caught on the first try.
- **Not checked:** how the board sounds and reads, how the map and the campaign look, whether the stars and the points are fair, and whether a person sees the recognition in a match. These are for a person. `./gradlew check` and its slow tests were not run.

## Requirements marked done

| Requirement | Text, in short | Verdict |
|---|---|---|
| FX_R10.10 | the builder gives limits for one to three stars by time, fuel and damage | shown (note 1) |
| FX_R13.06 | missions give stars by FX_R10.10, and the campaign shows them | shown |
| FX_R10.11 | missions in a campaign, one opened by one or more others; progress saved | shown (note 2) |
| FX_R10.07 | a board typed out character by character with sound; a briefing before and a summary after | shown (note 3) |
| FX_R16.08 | a map of the whole level with bodies, orbits, goals and the own position | shown (note 4) |
| FX_R13.05 | points and visible recognition for a sling, a near pass, a full lap, a curved shot's hit and a landing on a moving body | shown (note 5) |
| FX_R13.09 | a profile keeps a name, a colour, keys, progress and statistics | shown (note 6) |
| FX_R19.09 | settings, profiles, records, progress and own levels in the home directory, surviving an update | shown (note 7) |

How each part of each text is shown:

- **FX_R10.10.** "One to three": `MissionFormatTest.theBuilderGivesLimitsOfTimeFuelAndDamageForOneToThreeStars` (three read, none read, a fourth refused). "By time, fuel and damage": `MissionStarsTest.eachOfTimeFuelAndDamageHoldsBackTheStarsThatLimitIt`, one limit at a time, and faults S1–S3 each caught there. The limits' order and sign: `aStarAsksNoLessThanTheOneBeforeItAndNoLimitIsNegative`.
- **FX_R13.06.** "Give stars": `MissionStarsTest` (earned on a win, none on a loss). "The campaign shows them": `CampaignGameTest.winningAMissionOpensTheNextAndTheProgressIsKeptForTheNextStart` (`> 1. Provuppdraget  **·`), and fault C13 caught there. The results also show them (`MissionGameTest.aMissionWonShowsTheStarsItEarnedAndWhatTheyWereEarnedWith`).
- **FX_R10.11.** "Ordered": `CampaignFormatTest` and the campaign's lines in order. "Opened by one or more": `ProgressTest.aMissionOpenedByMoreThanOneOpensWhenEveryOneOfThemIsWon` (two missions, both needed; fault C6 caught), and in the game a locked mission that cannot start and opens on a win. "Saved": the next start reads it (`CampaignGameTest`), and K1.
- **FX_R10.07.** "Character by character": `MessageBoardTest` and the briefing's and the display's text growing over frames (B1, B5). "With sound": a `TYPE` sound as characters come, more than 25 in a second (B3, B4, K10). "A briefing before": a screen of its own before the match (B7). "A summary after": the mission's summary first in the results (B6, K2).
- **FX_R16.08.** "The whole level": a frame of the field's shape filling the pane (P6). "Bodies" (P3, K12), "orbits" (P1, P2), "goals" (P4) and "the own position" (P5), each with a fault caught.
- **FX_R13.05.** Each of the five stunts in `AerobaticsTest` (A1–A10); "points" and "visible recognition" in `AerobaticsGameTest` (A11–A14, K9).
- **FX_R13.09.** Name, colour, keys and statistics: `ProfilesTest`, as before. Progress: `CampaignGameTest.aProfileKeepsItsOwnProgressThroughARenameAndShowsIt` and `ProgressTest` (C9, C10, C11, C16, K7).
- **FX_R19.09.** Settings, profiles, records and own levels: the tests cited before this part (`GameSessionTest`, `ProfilesTest`, `BestTimesTest`, `HomeDirectoryTest`). Progress: written through `HomeFiles` and read by the next start (`CampaignGameTest`, K1).

## Findings

No Hinder and no Brist.

### Notering

1. **FX_R10.10: the builder gives the stars in the mission's file**, as the builder gives every other part of a mission until part B's forms. The forms must offer the three stars' limits; FX_R10.14 ("nothing requires programming") stays in progress for that.
2. **FX_R10.11: "one or more" is read as "all of them".** The test shows a mission that needs two wins. Whether a mission should also be openable by any one of several is question 2 of `docs/adr/0070`.
3. **FX_R10.07: the sound is shown played, not heard.** The test sees `Sound.TYPE` asked for as each character comes. How the click sounds, and whether 40 characters a second reads well, is for the human check.
4. **FX_R16.08: the map is shown as shapes, not as an image.** No reference image has it; `game-map.png` is rendered for the image review and not installed. In it, the display's block overlaps the map's top left corner.
5. **FX_R13.05: what counts as each stunt is the builder's choice** (`docs/adr/0070`): a sling and a lap as the mission's goal counts them, a near pass within a quarter of a radius, a curved shot turned 30°, a landing on a body whose orbit runs. Only a hit on a ship counts as a curved shot's. The customer may want other lines.
6. **FX_R13.09: the progress is the profile's by its name, in a file of its own** (`framsteg.json`), not in the profile's file. The tests show that it is kept, shown on the profile's page, carried through a rename and taken away with the profile. Whether that is "the profile keeps" it is question 3 of `docs/adr/0070`.
7. **FX_R19.09: "survive an update" is shown as a restart that reads the files back.** The files lie in the user's directory, outside the game's (`HomeDirectoryTest`), and every format has a version and its migrations; no test installs a newer game over an older one.
8. **`docs/adr/0070` corrected before this report:** two rows of its fault table said a fault had survived until a test was changed; the test had been changed before the fault was planted, so the rows now say so.

## Requirements left in progress, touched by this part

| Requirement | Why it is not done |
|---|---|
| FX_R09.01.03 | The mode Mission is for one player; 2–4 together come with FX_R09.12. A mission is now recorded (`0067`'s other reason is gone). |
| FX_R10.09 | Whether a checkpoint should take the mission's state back is `0067`'s question 2. |
| FX_R10.14 | The editor's forms are part B. |

`README.md` makes no claim about missions, campaigns, the map or aerobatics; this part did not change it.
