# 0070 Around a mission: stars, campaigns, progress, the board, the map and aerobatics

**Status:** in force. 2026-12-03. Wave W7, part A: what a player meets around a mission. Written in English at the customer's request. This note grows with the part: each section below came with the commit that built it.

Changes so far: the mission format 1 gets the fields `stars`, `summaryWon` and `summaryLost` (`MissionDef.Star`, `MissionDef.MOST_STARS`); `sim.api` `MissionStatus` gets `fuel`, `damage` and `stars`. Two new file formats in `format.api`: the campaign format 1 (`CampaignDef`, `Formats.readCampaign`, `FormatVersion.CAMPAIGN`) and the progress format 1 (`ProgressDef`, `Formats.readProgress`, `writeProgress`, `FormatVersion.PROGRESS`), the latter a new file in the player's own files, `framsteg.json`. The game ships a campaign, `campaigns/prov.json`, and a second test mission, `missions/provflygning.json`.

## Context

ADR 0067 built the mission system and left out what a player meets around a mission. This part builds it:

- **FX_R10.10:** the mission's builder gives limits for one to three stars by time, fuel and damage.
- **FX_R13.06:** missions give stars by FX_R10.10, and the campaign shows them.
- **FX_R10.11:** missions ordered in a campaign, a mission unlocked by one or more others; the progress saved.
- **FX_R10.07:** texts on a message board, typed out character by character with sound, and as a briefing before and a summary after the mission.
- **FX_R16.08:** a map view of the whole level with bodies, orbits, goals and the player's own position.
- **FX_R13.05:** aerobatics give points and visible recognition: a sling, a near pass, a full lap in orbit, a hit with a curved shot, a landing on a moving body.
- **FX_R13.09, FX_R19.09:** a profile keeps progress, and progress is kept in the player's own files. Both were left in progress at W5 for the missions.

Left out, for other parts of W7: the editor's forms, its test-play panel and the assembly of a campaign in the editor (part B, `0071`); the tutorial and the ten missions (part C); the level format 7 (`0069`). This part does not change `LevelDef`, `LevelV5ToV6` or the level format's version.

## Decisions

### Stars (FX_R10.10, FX_R13.06)

- **In the mission's file.** The mission format 1 is not frozen (`0067`), so the mission gets a field rather than a version: `stars`, a list of none to three `Star`s, the first star first. A star has three limits, `seconds`, `fuel` and `damage`; 0 is none. A file without the field is refused, as every file of the game refuses a missing field; the four mission files there were (the shipped `missions/prov.json` and three among the tests) have it now.
- **What each limit measures.** `seconds`: the mission's time when it was won. `fuel`: the fuel the player burnt from the start, which fuel taken on at a pad does not take off. `damage`: what the player's ships lost, the shield's and the hull's points together, in every life; a ship destroyed outright counts what it had left. The shield counts too: a player who is hit but whose shield holds has still been hit.
- **Earned in order.** A win earns star *n* when it kept every limit of star *n* and of every star before it. The format refuses a star that asks less than the one before it: where the one before has a limit, it must have one too, no larger. So the stars are earned from the first, and two stars are never "the first and the third".
- **A lost mission earns none.** A mission with no stars gives none, won or lost; the results then show no star line.
- **Counted in the simulation.** The mission (`Mission` in `sim.internal`) adds up the damage from `SimEvent.Damaged` of the player's slot, as it already added up the fuel for a goal's fuel limit, and counts the stars in the step the mission is won. `MissionStatus` tells the fuel, the damage and the stars, and the state sum takes the damage and the stars. A match that is no mission adds nothing to its sum, so no reference sum changed.
- **Shown in the results.** The results of a mission with stars show a line `Stjärnor **·   tid 63 s, bränsle 12, skada 30`: a mark per star the mission gives, `*` for one earned and `·` for one not. The game's built-in font has no star sign. The campaign's view of them comes with the campaign, below.
- **`Provuppdraget` has stars**: one for winning; two within 300 s and 100 points of damage; three within 180 s, 90 units of fuel and 40 points of damage. These are the builder's first guess; only a person who flies it can say whether they are fair.

### A summary after the mission (FX_R10.07, the format's half)

- **Two texts in the mission's file**, `summaryWon` and `summaryLost`, each perhaps empty: what the player is told after the mission, as the `briefing` is what the player is told before it. The board that types them out comes in its own section below.

### Campaigns (FX_R10.11, FX_R13.06)

- **A new file format, the campaign format 1** (`CampaignDef`, `Formats.readCampaign`, `FormatVersion.CAMPAIGN`): a file of its own, `campaigns/<name>.json`, with a `name`, a `description` and its `missions` in order. Each names its mission's file (`mission`) and the missions of the same campaign that must all be won before it opens (`after`); none for a mission open from the start. A campaign is not part of a mission's file: a mission does not know its campaign, and the same mission can stand in two.
- **What the format refuses:** no mission; a mission listed twice; a mission opened by one that is not listed before it, itself included, which could never open; one named twice in `after`. So every mission of a campaign can be opened, and the campaign's order is an order in which they can be won.
- **"One or more"** is read as: the missions named must all be won. Whether "any one of them" should be possible too is a question below.
- **What the game checks** (`GameData`): each campaign it ships (`GameData.CAMPAIGNS`) names only missions it has; one that names another stops the game at start, naming the file, as a broken mission does.
- **In the setup.** The mode Mission is chosen as before; its row of missions offers every mission. Under the mission's briefing stand its campaign's name, description and missions in order, each with its stars (`*` earned, `·` not) or with the missions still to win before it opens, and a `>` at the one chosen. A locked mission is shown as `Provflygningen (låst)`; it can be chosen and read about, but its start row is shut and says `låst`. A mission won shows its best stars in its row. The setup's rows are the same rows as before; only their words change.
- **A second shipped mission, and the shipped campaign.** To show a mission opened by another in the shipped game, the game gets `missions/provflygning.json`, "Provflygningen", on the same level as "Provuppdraget" (fly east through the gate under the sphere, then land on the home pad), and `campaigns/prov.json`, "Provkampanjen": Provuppdraget, then Provflygningen once Provuppdraget is won. Both are tests of the system, as `prov.json` is; the ten missions and their campaign are part C's, and replace them.

### Progress (FX_R10.11, FX_R13.09, FX_R19.09)

- **A new file in the player's own files, `framsteg.json`**, format `ProgressDef` 1 (`Formats.readProgress`, `writeProgress`, `FormatVersion.PROGRESS`): for each player and each mission won, the best stars a win of it earned. A mission that is not listed is not won.
- **Whose progress.** A player is a profile, by its name, or the player without one, by an empty name. The mission's flier is the first seat that plays (`0067`); its profile's progress is the one the setup shows and a win adds to. Names are matched whatever their case, as the profiles' names are. Renaming a profile renames its progress; taking a profile away takes its progress with it.
- **Why a file of its own, not profiles format 2.** `0064` foresaw progress as profiles format 2, with a migration. A player without a profile has progress too, and a profile file is set aside whole when it breaks; progress in a file of its own keeps the guest's progress and leaves profiles format 1, frozen at W5, as it is. The profile keeps its progress by name: its page shows the missions it has won and their stars (`profile.progress`), and the progress follows the profile through a rename and goes with it when it is taken away.
- **How it fits `HomeFiles`, frozen at W5 (`0064`).** `HomeFiles` is unchanged: no method is added and none changes its meaning. Its Javadoc now names the progress among the files it holds. Its Javadoc says the game decides what the files hold and the program where they lie; `framsteg.json` is one more name the game reads and writes through the four methods, as `rekord.json` and `profiler.json` are. On the desktop it lies in `~/.fysix2` beside them, where an update of the game does not reach it (FX_R19.09). This note is the decision that adds it; it is not a change to the frozen interface.
- **A broken file** is set aside as `framsteg.json.trasig`, the game starts with nothing won, logs a warning, and the main menu says so (`notice.progress`), as for the records and the profiles (FX_R19.10).
- **A win keeps the better stars.** A worse win of a mission already won leaves its stars as they were; a lost mission adds nothing.

## Consequences

- **What the tests show** (`format`: `MissionFormatTest`; `sim`: `MissionStarsTest`; `client-core`: `MissionGameTest`):
  - the format reads one to three stars and none, refuses a fourth, a star asking less than the one before it by any of the three limits, and a negative limit; it reads the two summaries and refuses a mission without one;
  - a mission won within every limit earns three stars; each of time, fuel and damage holds back the stars it limits; a lost mission and a mission without stars earn none; the fuel is what the engine burnt and the damage what the shield and hull lost;
  - the results of a won mission show its stars and the time, fuel and damage.
- **What the tests show of campaigns and progress** (`format`: `CampaignFormatTest`; `client-core`: `CampaignGameTest`, `internal.ProgressTest`):
  - a campaign is read with its missions in order and a mission opened by two others; a mission opened by one listed after it or by itself, a mission listed twice, no mission and no name are refused; progress is written and read back, and progress of four stars, of a mission without a name, or of one player's win given twice in another case is refused;
  - the shipped campaign is shown under the briefing with its stars, and its second mission is locked and cannot be started; winning the first opens it, shows the stars won in the campaign and in the mission's row, and keeps the progress in `framsteg.json`, which the next start reads; a better win raises the stars and a worse one does not lower them;
  - a mission opened by two is opened when both are won, not one; each player's progress is its own, whatever the case of its name; a profile's win is its own and the guest's campaign stays locked; the profile's page shows its wins and stars, a new name keeps them and taking the profile away takes them;
  - a campaign that names a mission the game lacks stops the game at start, naming the file; a broken progress file is set aside and the main menu says so.

## Questions for the customer

1. **Damage for a star** counts what the shield and the hull lost together. Should a hit the shield took count, or only the hull's loss?
2. **"Unlocked by one or more others"** is built as: a mission opens when every mission it names is won. Should a campaign also be able to open a mission when any one of several is won?
3. **Progress lives in `framsteg.json`, per profile by name and for the player without a profile,** rather than in profiles format 2 as `0064` foresaw. Is that acceptable as the profile "keeping" its progress (FX_R13.09)?
4. **Provflygningen and Provkampanjen** are shipped to show a campaign in the game until part C brings the real ones. Should they stay as a practice campaign, or go when part C's campaign comes?
5. **The stars of Provuppdraget and Provflygningen** are first guesses (see above). Are they fair once flown?

## Planted faults

Each fault was planted alone in the working tree, in a form that compiles, the tests named run, and the file put back. A fault counts as caught only when a test failed.

| Fault planted | Caught by |
|---|---|
| S1 a star's time limit ignored | `MissionStarsTest.eachOfTimeFuelAndDamageHoldsBackTheStarsThatLimitIt` |
| S2 a star's fuel limit ignored | `MissionStarsTest.eachOfTimeFuelAndDamageHoldsBackTheStarsThatLimitIt` |
| S3 a star's damage limit ignored | `MissionStarsTest.eachOfTimeFuelAndDamageHoldsBackTheStarsThatLimitIt` |
| S4 a lost mission earns stars | `MissionStarsTest.aLostMissionEarnsNoStarAndOneWithoutLimitsGivesNone` |
| S5 the damage counts the hull only | `MissionStarsTest.eachOfTimeFuelAndDamageHoldsBackTheStarsThatLimitIt`, `MissionStarsTest.theFuelIsWhatTheEngineBurntAndTheDamageWhatTheShieldAndHullLost` |
| S6 a limit of 0 read as a limit, not as none | `MissionStarsTest.aMissionWonWithinEveryLimitOfAStarEarnsIt`, `MissionStarsTest.eachOfTimeFuelAndDamageHoldsBackTheStarsThatLimitIt` |
| S7 a fourth star let through | `MissionFormatTest.theBuilderGivesLimitsOfTimeFuelAndDamageForOneToThreeStars` |
| S8 a star may ask less than the one before | `MissionFormatTest.aStarAsksNoLessThanTheOneBeforeItAndNoLimitIsNegative` |
| S9 a negative fuel limit let through | `MissionFormatTest.aStarAsksNoLessThanTheOneBeforeItAndNoLimitIsNegative` |
| S10 the results show no star earned | `MissionGameTest.aMissionWonShowsTheStarsItEarnedAndWhatTheyWereEarnedWith` |
| C1 a mission may be opened by one listed after it | `CampaignFormatTest.aCampaignThatCouldNeverOpenAMissionIsRefused` |
| C2 a mission listed twice in a campaign | `CampaignFormatTest.aCampaignThatCouldNeverOpenAMissionIsRefused` (first planted as `size() >= 0`, which Error Prone refuses; planted again so that it compiles) |
| C3 progress of four stars read | `CampaignFormatTest.progressOfNoMeaningIsRefused` |
| C4 one player's win given twice in another case | `CampaignFormatTest.progressOfNoMeaningIsRefused` |
| C5 no mission is ever locked | `CampaignGameTest` (three tests), `ProgressTest.aMissionOpenedByMoreThanOneOpensWhenEveryOneOfThemIsWon` |
| C6 any one of the missions named opens it | `ProgressTest.aMissionOpenedByMoreThanOneOpensWhenEveryOneOfThemIsWon` |
| C7 a worse win lowers the stars | `CampaignGameTest.winningAMissionOpensTheNextAndTheProgressIsKeptForTheNextStart`, `ProgressTest.eachPlayerKeepsTheBestStarsOfEachWinUnderItsNameWhateverItsCase` |
| C8 a lost mission is kept as won | `CampaignGameTest.aLostMissionOpensNothingAndIsNotKept`; it survived every test at first, and that test was written for it |
| C9 every win is the guest's | `CampaignGameTest.aProfileKeepsItsOwnProgressThroughARenameAndShowsIt` (first planted in a form that did not compile; planted again) |
| C10 a renamed profile loses its wins | `CampaignGameTest.aProfileKeepsItsOwnProgressThroughARenameAndShowsIt`, `ProgressTest.eachPlayerKeepsTheBestStarsOfEachWinUnderItsNameWhateverItsCase` |
| C11 a profile taken away leaves its wins | the same two |
| C12 a broken progress file is not set aside | `CampaignGameTest.aBrokenProgressFileIsSetAsideAndTheMainMenuSaysSo` |
| C13 the campaign shows no star won | `CampaignGameTest.winningAMissionOpensTheNextAndTheProgressIsKeptForTheNextStart` |
| C14 a campaign naming a mission the game lacks is accepted | `CampaignGameTest.aCampaignThatNamesAMissionTheGameLacksStopsTheGameAtStart` |
| C15 a locked mission can be started | `CampaignGameTest.theCampaignShowsItsMissionsInOrderWithTheirStarsAndKeepsALockedOneShut` |
| C16 a profile's page counts every player's wins | `ProgressTest.eachPlayerKeepsTheBestStarsOfEachWinUnderItsNameWhateverItsCase` |
