# 0070 Around a mission: stars, campaigns, progress, the board, the map and aerobatics

**Status:** in force. 2026-12-03. Wave W7, part A: what a player meets around a mission. Written in English at the customer's request. This note grows with the part: each section below came with the commit that built it.

Changes so far: the mission format 1 gets the fields `stars`, `summaryWon` and `summaryLost` (`MissionDef.Star`, `MissionDef.MOST_STARS`); `sim.api` `MissionStatus` gets `fuel`, `damage` and `stars`. Two new file formats in `format.api`: the campaign format 1 (`CampaignDef`, `Formats.readCampaign`, `FormatVersion.CAMPAIGN`) and the progress format 1 (`ProgressDef`, `Formats.readProgress`, `writeProgress`, `FormatVersion.PROGRESS`), the latter a new file in the player's own files, `framsteg.json`. The game ships a campaign, `campaigns/prov.json`, and a second test mission, `missions/provflygning.json`. `clientcore.api` `Sound` gets `TYPE` (an addition, `0034`); the tuning format 7 gets the client value `board.charsPerSecond`. `clientcore.api` `Action` gets `MAP` (an addition, `0034`), and the shipped settings its keys. `sim.api` `SimEvent` gets `Aerobatics` and `Stunt` (additions, `0055`); the tuning format 7 gets the simulation's `feat.nearPass` and `feat.curveDegrees` and the client's points for each stunt and `feat.shownSeconds`, and the reference sums are recorded anew. A mission is recorded, its setup line naming the mission and the level of difficulty, and the level of difficulty is part of the mission's state sum.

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

### The message board (FX_R10.07)

- **One board, three places.** A message board (`MessageBoard` in `clientcore.internal`) types a text out character by character, at `board.charsPerSecond` characters a second (40), a client value of the tuning file. It types:
  - **the briefing before the mission**, on a screen of its own between the setup and the match (`Genomgång: Provuppdraget`), with one row, "Starta uppdraget". Enter starts the mission whether the text is typed out or not; Escape goes back to the setup. A mission played again from the results goes straight to the match;
  - **the mission's texts during it** (FX_R10.04.20): the display's line `> …` types each new text out, from its first character;
  - **the summary after it**: the mission's `summaryWon` or `summaryLost`, typed out first in the results.
- **With sound.** Each character typed, other than a space, sounds the interface's new sound `TYPE` (`sounds/type.json`, a short square click with noise, made into `type.wav` by `./gradlew sounds`); at 40 characters a second and 60 frames a second, that is one click a character. `Sound.TYPE` is an addition to the frozen `Sound` as `0034` counts additions, as `WAVE` was in W6.
- **Interface sounds now end outside a match.** Until now the interface's sounds gave their voices back only while a match ran: in the menus, after 32 sounds the next of the same priority was not heard. The board would reach that in a second. `AudioDirector.pass` lets time pass in the menus, and a match's frame does it as before.
- **The tuning format 7** gets `board.charsPerSecond` (the client's; the simulation never sees it, so no state sum changes). Version 7 is not frozen (`0068`), so the name is added to it, and a version 6 file gets it from `TuningV6ToV7`, with the value the game ships.

### The map view (FX_R16.08)

- **Held, not toggled.** A player who holds the map key (`Action.MAP`: N for player 1 and Tab for player 2 in the shipped settings; it can be rebound like the others) sees the map instead of the world in the player's pane, and the world comes back when the key is let go, as the zoom keys work while held. `Action.MAP` is an addition to the frozen `Action` as `0034` counts additions, as `TETHER` was; an older settings file gets the shipped keys for it, as it got the tether's.
- **What the map shows** (`MapView` in `clientcore.internal`): the whole field fitted into the pane with a margin, its edge as a frame; the walls and the doors as far as they are out; every body where it is now, at least three pixels across; for a body with an orbit, the circle it follows, round the body it circles where that body is now, or round its fixed centre; the goals still to reach, ringed as in the world (`MissionMarks`, FX_R10.08); and the ships as dots in their colours, the pane's own players ringed so that the player finds their own position at once.
- **What it leaves out:** the radar and the arrows at the edge (the map is the whole level), and the bending of explosions. The display stays. In a pane shared by several players, any one of them holding the key shows the map to all in that pane.
- **Drawn as a pane's world is drawn**, so `client-gdx` needed no change: the pane's scene is the map, its overlay empty and its rings none.

### Aerobatics (FX_R13.05)

- **Recognised in the simulation, scored in the game.** What counts as a piece of aerobatics is physics, and must be the same in every run and in a recording played back, so the simulation recognises it, step by step (`Feats` in `sim.internal`), and tells of it as a new event, `SimEvent.Aerobatics` with its kind, `SimEvent.Stunt`, the ship's slot and the body. What a stunt is worth is the game's, as the display is: the client's tuning gives the points, and `StuntScore` adds them up per player. No mode is won by points yet; when one is, or when looks are unlocked by them (FX_R13.12, W9), the points may move into the simulation.
- **The five stunts:**
  - **a sling:** at least a quarter of a turn round a body within its near zone, three radii (FX_R04.14), without touching it; told as the ship leaves the zone. This is the same sling as a mission's goal Aerobatics asks for (FX_R10.02.08); `Feats` takes the quarter turn from `Mission.SLING_SWEEP`, so the two cannot drift apart;
  - **a near pass:** in the same pass, the ship's hull came within `feat.nearPass` (a quarter) of the body's radius of its surface, without touching it. A pass can be both a sling and near; each gives its points;
  - **a full lap:** a whole turn round a body, flown within the body's range without landing, leaving the range or being destroyed, as the goal counts its laps; told once for each lap. Riding round a planet landed on its moon is no lap;
  - **a hit with a curved shot:** a shot of a ship hits another ship after gravity has turned it by at least `feat.curveDegrees` (30°) since it was fired; told for the ship that fired it. A shot now keeps the way it flew as it was fired (`Shots.firstAngle`). Only a hit on a ship counts, not on an object or a turret;
  - **a landing on a moving body:** a ship lands on a body whose orbit runs.
- **Seen on the display.** The player's display shows the stunt just flown and its points, `Slunga! +100`, for `feat.shownSeconds` (2.5 s), and the sum, `Flygkonst 300 p`, once there is one. The results end with each player's points when anyone has any. A computer ship's stunts give no one points.
- **The tuning format 7** gets two values of the simulation, `feat.nearPass` (0.25) and `feat.curveDegrees` (30), and six of the client, `feat.slingPoints` (100), `feat.nearPassPoints` (50), `feat.lapPoints` (200), `feat.curvedShotPoints` (150), `feat.movingLandingPoints` (100) and `feat.shownSeconds` (2.5). A version 6 file gets them from `TuningV6ToV7`.
- **The state sum changed, the physics did not.** The sum takes every tuning value of the simulation, and now also what each ship is doing round each body and the way each shot was fired. So the reference sums are recorded anew: `DeterminismTest` (`0x0acdee8adce132c5`), `MatchDeterminismTest` (`0xb7ca0e6fb7ca6af2`) and the version 1 recording sample's end (`4c1345d61a85079d`). With the two new values, the new state and the shots' first way left out of the sum, each of the three gives its old value, which shows that nothing moves differently.

### A mission is recorded (`0067`'s addendum)

- **The recording's setup line of a mission** reads `mission <mission's file> <rule set> <level of difficulty> <slot>`, the slot as a duel's: lives, equipment, rounds and who flew it. Its level checksum is the mission's level's, and its data checksum takes in the mission's file after the data and the rule set, since the mission decides what happens. `ReplayHeader` and the recording format 2 are unchanged: the setup line has been the game's own words since `0050`.
- **Played back** (`DuelRecording.play`), the mission is found by its file, the player flies what the mission starts it with, and the match is set up at the recorded level of difficulty. A recording of a mission the game lacks, or of another version of its file, is refused.
- **The level of difficulty is now part of the mission's state sum.** It decides what a condition finds and how the computer ships fly; without it, a recording played back at another level could end in the same sum and pass. A match that is no mission adds nothing to its sum, as before.
- So `0067`'s "a mission is not recorded yet" no longer holds. FX_R09.01.03 stays in progress for its other half: 2–4 players together (FX_R09.12).

## Consequences

- **What the tests show** (`format`: `MissionFormatTest`; `sim`: `MissionStarsTest`; `client-core`: `MissionGameTest`):
  - the format reads one to three stars and none, refuses a fourth, a star asking less than the one before it by any of the three limits, and a negative limit; it reads the two summaries and refuses a mission without one;
  - a mission won within every limit earns three stars; each of time, fuel and damage holds back the stars it limits; a lost mission and a mission without stars earn none; the fuel is what the engine burnt and the damage what the shield and hull lost; fuel taken on at a pad does not count back, and the damage of a ship lost counts on in the next life, each holding back a star in the win that follows;
  - the results of a won mission show its stars and the time, fuel and damage.
- **What the tests show of campaigns and progress** (`format`: `CampaignFormatTest`; `client-core`: `CampaignGameTest`, `internal.ProgressTest`):
  - a campaign is read with its missions in order and a mission opened by two others; a mission opened by one listed after it or by itself, a mission listed twice, no mission and no name are refused; progress is written and read back, and progress of four stars, of a mission without a name, or of one player's win given twice in another case is refused;
  - the test campaign (`0073`) is shown beside the setup's rows with its stars, and its second mission is locked and cannot be started; winning the first opens it, shows the stars won in the campaign and in the mission's row, and keeps the progress in `framsteg.json`, which the next start reads; a better win raises the stars, in the file and at the next start, and a worse one does not lower them;
  - a mission opened by two is opened when both are won, not one; each player's progress is its own, whatever the case of its name; a profile's win is its own and the guest's campaign stays locked; the profile's page shows its wins and stars, a new name keeps them and taking the profile away takes them;
  - a campaign that names a mission the game lacks stops the game at start, naming the file; a broken progress file is set aside and the main menu says so.
- **What the tests show of the board** (`client-core`: `internal.MessageBoardTest`, `MissionGameTest`):
  - a text is typed at the board's rate, each character but a space counted to be heard; a new text starts from its first character;
  - the briefing has a screen of its own, typed out over a few seconds with a `TYPE` sound as each character comes, more than 25 of them in a second; Escape goes back, and Enter starts the mission;
  - the mission's first text is typed out on the display over a second and a half, heard as it comes;
  - a mission's summary, the win's after a win and the loss's after a loss, is typed out first in its results: a few characters after three frames, about twenty after half a second, each with a `TYPE` sound, then whole, and the board silent.
- **Not shown by a test, and not to be judged by its builder:** how the click sounds, whether 40 characters a second reads well, and how the board looks. These are for a person.
- **What the tests show of the map** (`client-core`: `MapViewTest`): in a duel on Tvillingarna, holding the key shows a frame of the field's shape filling the pane, a body where it lies, the moon's orbit round its planet with the orbit's radius, and player 1 ringed in its colour at its start point, with no radar and no bending; letting go brings the radar back. After three seconds of thrust and two of gliding, the one ring in player 1's colour is where the ship is now, well away from the start point, and the moon's disc is where the moon is now in its orbit and not where it started. In Provuppdraget, the sphere is in the middle of the map, the three crystals and the home pad are ringed, and the hidden goal is not.
- **Not shown by a test:** how the map looks and whether it reads at a glance; that is for a person, and no probe image has it yet.
- **What the tests show of aerobatics** (`sim`: `AerobaticsTest`; `client-core`: `AerobaticsGameTest`):
  - a pass whose hull comes 20 e from a planet of radius 100 is a sling and near, told as the ship leaves the near zone and not before; 60 e out it is a sling and not near; through the planet's edge it is neither; 260 e from its centre, 60° round it within the near zone, it is no sling;
  - a moon circling the ship gives a lap after a turn and another after two; riding round a planet landed on its moon gives none, and neither does going round a moon outside its range;
  - a hit with a shot a pull of 1000 e/s² has turned 40° is curved, for the one who fired; one turned 9° is not;
  - a landing on the moon of chapter 21 in its orbit is a landing on a moving body; on the same moon standing still it is not;
  - on the display each stunt shows its name and points, fades after its time, and adds to the sum; the other player's display is its own; the results' line names each player's points; a stunt of a computer ship's slot, one after the players', gives no one points and no line.
- **What the tests show of recording a mission** (`client-core`: `MissionGameTest`): a mission won at the hard level is recorded, its setup line names the mission, the rule set and the level, and it plays back to its own end; with another version of the mission's file it is refused for its data, and played back at another level it ends elsewhere and is refused; a mission lost is recorded too.
- **Not shown by a test, and for a person:** whether the stunts feel earned, whether the points are fair, and whether the recognition is seen in the heat of a match.

## Questions for the customer

1. **Damage for a star** counts what the shield and the hull lost together. Should a hit the shield took count, or only the hull's loss?
2. **"Unlocked by one or more others"** is built as: a mission opens when every mission it names is won. Should a campaign also be able to open a mission when any one of several is won?
3. **Progress lives in `framsteg.json`, per profile by name and for the player without a profile,** rather than in profiles format 2 as `0064` foresaw. Is that acceptable as the profile "keeping" its progress (FX_R13.09)?
4. **Provflygningen and Provkampanjen** are shipped to show a campaign in the game until part C brings the real ones. Should they stay as a practice campaign, or go when part C's campaign comes?
5. **The stars of Provuppdraget and Provflygningen** are first guesses (see above). Are they fair once flown?
6. **What counts as aerobatics.** A sling is the mission goal's sling, so a straight pass close enough to go a quarter of a turn round a body counts; a near pass is within a quarter of the body's radius; a shot is curved when gravity has turned it 30°, and only a hit on a ship counts; the points are 100, 50, 200, 150 and 100. Are those the lines and the worth the customer wants?
7. **The briefing starts on Enter at once**, whether its text is typed out or not, and a mission played again from the results goes straight to the match without it. Should the first Enter show the whole text and the second start, or should a retry show the briefing again?
8. **The map is held on a key of its own** (N and Tab), not toggled, and it shows the whole level in the player's pane. Is holding right, and should it also be offered from the pause?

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
| B1 the board shows a text whole at once | `MessageBoardTest` (both), `MissionGameTest.theBriefingIsTypedOutOnTheBoardWithASoundAndTheMissionStartsFromIt`, `MissionGameTest.theMissionsTextsAreTypedOutOnTheDisplayWithASound` |
| B2 a space is heard | `MessageBoardTest.aTextIsTypedOutAtTheBoardsRateAndEachCharacterTypedIsCounted` (first planted with two equal branches, which Error Prone refuses; planted again) |
| B3 the briefing and the summary typed without a sound | `MissionGameTest.theBriefingIsTypedOutOnTheBoardWithASoundAndTheMissionStartsFromIt` |
| B4 the display types without a sound | `MissionGameTest.theMissionsTextsAreTypedOutOnTheDisplayWithASound` |
| B5 the display shows a mission's text whole at once | `MissionGameTest.theMissionsTextsAreTypedOutOnTheDisplayWithASound` |
| B6 a win's summary is the loss's | `MissionGameTest.aWonMissionsSummaryIsTypedOutInItsResultsCharacterByCharacterWithASound` and `aLostMissionsSummaryIsItsOwnAndIsTypedOutTheSameWay`, planted again 2026-12-03 when the test it named was replaced (first planted in a form that did not compile; planted again) |
| B7 no briefing before the mission | `MissionGameTest.theBriefingIsTypedOutOnTheBoardWithASoundAndTheMissionStartsFromIt` |
| B8 a new text goes on from where the old one was | `MessageBoardTest.aNewTextStartsOverFromItsFirstCharacter` |
| B9 the interface's sounds never end outside a match | `MissionGameTest.theBriefingIsTypedOutOnTheBoardWithASoundAndTheMissionStartsFromIt` |
| B10 the board's rate is not the tuning's | `MessageBoardTest` (both), and the two `MissionGameTest` tests of typing |
| P1 no orbits on the map | `MapViewTest.theMapShowsTheWholeLevelItsBodiesTheirOrbitsAndThePlayersOwnPosition` |
| P2 an orbit round a body drawn round the fixed point | the same |
| P3 bodies not where they are | both `MapViewTest` tests |
| P4 no goals on the map | `MapViewTest.inAMissionTheMapRingsTheGoalsStillToReach` |
| P5 the player's own position not ringed | `MapViewTest.theMapShowsTheWholeLevelItsBodiesTheirOrbitsAndThePlayersOwnPosition` |
| P6 the map fitted so that the field spills out of the pane | both `MapViewTest` tests |
| P7 the map key does nothing | both `MapViewTest` tests |
| P8 the radar stays over the map | `MapViewTest.theMapShowsTheWholeLevelItsBodiesTheirOrbitsAndThePlayersOwnPosition` |
| A1 no sling is ever recognised | `AerobaticsTest.aSlingAndANearPassAreRecognisedWhenTheShipLeavesTheNearZoneUntouched` |
| A2 a pass that touched the body counts | the same |
| A3 every pass is near | the same |
| A4 the near pass measured from the ship's centre, not its hull | the same; the test's pass was put where the two differ before the fault was planted |
| A5 a lap is two turns | `AerobaticsTest.aWholeLapRoundABodyIsRecognisedOnceForEachLap` |
| A6 a lap counts while landed | `AerobaticsTest.goingRoundAPlanetLandedOnItsMoonIsNoLap`, written for it before it was planted |
| A7 every hit is curved | `AerobaticsTest.aHitWithAShotThatGravityBentIsRecognisedForTheOneWhoFired` |
| A8 a curved hit credited to the one hit | the same |
| A9 a landing on a still body counts as moving | `AerobaticsTest.aLandingOnABodyThatMovesIsRecognisedAndOnOneThatStandsStillNot` (first planted where formatting had moved the line; planted again) |
| A10 a shot's turn measured from a fixed way, not its first | `AerobaticsTest.aHitWithAShotThatGravityBentIsRecognisedForTheOneWhoFired` |
| A11 a near pass worth a sling's points | `AerobaticsGameTest.eachStuntIsShownWithItsPointsAndTheSumIsKept` |
| A12 a stunt shown for ever | the same |
| A13 the points not added up | the same |
| A14 the display shows no stunt | the same (first planted in a form Error Prone refused; planted again) |
| R1 the setup line names another level of difficulty | `MissionGameTest.aMissionIsRecordedWithItsMissionAndDifficultyAndPlaysBackToTheSameEnd` |
| R2 the mission's file is not among the data | the same (first planted with a call that does not exist; planted again) |
| R3 a mission played back at another level of difficulty | the same |
| R4 a mission is not recorded | the same, and `MissionGameTest.aMissionLostEndsWithItsResults` |
| R5 the level of difficulty is not in the mission's state sum | the same (first planted in a form Error Prone refused; planted again) |
| K1 the progress never written to the player's files (the review's) | `CampaignGameTest.winningAMissionOpensTheNextAndTheProgressIsKeptForTheNextStart`, `CampaignGameTest.aProfileKeepsItsOwnProgressThroughARenameAndShowsIt`, `ProgressTest.eachPlayerKeepsTheBestStarsOfEachWinUnderItsNameWhateverItsCase` |
| K2 the results show no summary (the review's) | `MissionGameTest.aWonMissionsSummaryIsTypedOutInItsResultsCharacterByCharacterWithASound` and `aLostMissionsSummaryIsItsOwnAndIsTypedOutTheSameWay`, planted again 2026-12-03 when the test it named was replaced |
| K7 a profile's page shows the guest's progress (the review's) | `CampaignGameTest.aProfileKeepsItsOwnProgressThroughARenameAndShowsIt` |
| K9 the stunt just flown never shown, only the sum (the review's) | `AerobaticsGameTest.eachStuntIsShownWithItsPointsAndTheSumIsKept` |
| K10 the board typing with the menu's sound (the review's) | `MissionGameTest.theBriefingIsTypedOutOnTheBoardWithASoundAndTheMissionStartsFromIt` |
| K12 the bodies drawn as rings, not discs, on the map (the review's, as `docs/waves/W7/krav-spela.md` has it) | the `MapViewTest` tests, all three when planted again 2026-12-03 |

**The count.** 69 faults were planted, 63 while the part was built and 6 by its review (`docs/waves/W7/krav-spela.md`); every one was caught. Eight (C2, C9, B2, B6, A9, A14, R2 and R5) were first planted in a form that did not compile, or where formatting had moved the line, and were planted again so that they compiled; those first tries are not counted as caught. One, C8, survived every test at first, and `CampaignGameTest.aLostMissionOpensNothingAndIsNotKept` was written for it. One equivalent fault was thought of and not planted: a star counted on its own rather than after the ones before it, which the format's order of the stars makes the same.

## Addendum, 2026-12-03: what the part's own review found

The part was reviewed by the methods of `arkitekturvakt` (`docs/waves/W7/arkitektur-spela.md`) and `kravrevisor` (`docs/waves/W7/krav-spela.md`).

**Done:**
- **Code used only by a test** (FX_R18.11): `MessageBoard.done` and `finish` were gone from the game's use once the briefing was made to start on Enter whether typed out or not. Both are removed; the board's tests show the same through what is visible.
- **A touch in the step a ship comes into a near zone** was not counted: the collision was looked for only for a ship already in the zone, and the zone's entry then cleared the mark. A ship fast enough to come into the near zone and hit a small body in one step would have had its pass counted as a sling or a near pass. `Feats` now marks each step's hits first and counts them in the step the ship enters. No test shows this case: it needs a ship that covers two radii of a body in 1/120 s. The reference sums are unchanged by it.
- **Probe images for the image review:** the probe now renders the mission's setup with its campaign (`game-campaign.png`), the briefing a second into being typed out (`game-briefing.png`) and the map of Provuppdraget (`game-map.png`). No reference image is installed for them.

**Left, and said:**
- **`lab-screen.png` and `editor.png` differ from their reference images**, at the tip of `w7` before this part as after it (the render test fails for both there too). This part changes `lab-screen.png` once more: the tuning panel's count of values below the fold goes from 76 to 85, the nine new tuning names. `editor.png` is the same as before this part. Both are for the image review and a `golden` commit; none is installed here.
- **A sling and a lap are counted twice in the simulation**, by the mission's goal (`Mission.flown`) and by `Feats`, by one rule: the quarter turn (`Mission.SLING_SWEEP`) and the near zone (`SlingPassages.NEAR_ZONE_RADII`) are shared, the walk round the body is not. The goal measures round where the body stood at the start of the step, `Feats` round where it stands at its end, as the sling bonus does; on a moving body the two can differ by a step. One shared walk is for a later part.
- **The tuning format 7 grew without a new version**: nine names were added to it, as `0068` added five. A version 7 file written before this part would now be refused for the names it lacks; none was shipped or written outside the repository. Version 7's names should be counted again when W7's gate freezes it.

## Addendum, 2026-12-03 (later): the test campaign is no longer shipped

Question 4 is settled by part C (`0073`): the game now ships the campaign Stjärnvägen, the tutorial and the missions after it. Provkampanjen, Provuppdraget, Provflygningen and their level are no longer among the game's files; they are test files in the test kit, and the tests of this note play them from there under the same paths. The game no longer has a list of missions in its code (`GameData.MISSIONS`): it offers the missions its campaigns list. Where this note says the game ships them, that no longer holds.

## Addendum 2026-12-03: what the independent architecture review found

From `docs/waves/W7/arkitektur-oberoende.md`:

- **D1, a profile made before W7 had no key for the tether or the map.** `0068` and this note gave the shipped keys to an older settings file, but a seated profile's keys replaced the settings' keys as they were. Now the keys a match is flown with are filled in the same way after the profiles are seated (`GameFlow.startMatch`, `SettingsEditor.withMissingKeys`): an action a profile has no key for gets the shipped key of that seat, where no one seated has that key. The profile's file is not rewritten. Test: `ProfilesTest.aProfileMadeBeforeAnActionCameFliesWithTheShippedKeyForItWhereThatKeyIsFree`. Where the shipped key is taken, the action stays without a key until the player gives it one on the profile's page.
- **D2, `Progress` caught only `FormatException`.** It now catches `RuntimeException`, as `ProfileStore`, `BestTimes` and `SettingsStore` do since W6's gate. No input is known that makes the reader throw anything else, so no test fails without the change; it is a contract brought in line, not a crash fixed.

## Addendum 2026-12-03: what the independent requirements audit found

From `docs/waves/W7/krav-oberoende-a.md`, the audit of the play side. It found one statement of this note about the tests that was false (H1), five places where a requirement or a decision of this note was shown less than claimed (D2 to D6), and three lines no test pinned (N1). In every case the game did what this note says and no test showed it; **no production code and no shipped file was changed**, only tests and this note. What the audit found of the tutorial (D1) is in `0073`'s addendum.

**Done:**

- **H1, "a star asking less than the one before it by any of the three limits, and a negative limit"** was asserted for the seconds and the damage, and a negative limit for the fuel only. `MissionFormatTest.aStarAsksNoLessThanTheOneBeforeItAndNoLimitIsNegative` now asserts the fuel too (with 40 units asked by the second star, the third can ask neither 60 nor none, and may ask 40), and a negative limit for the seconds and the damage, in a third star whose second star asks nothing, where the file would otherwise be read. The sentence under "What the tests show" is true now.
- **D2, the summary (FX_R10.07).** The old test `theSummaryIsTypedOutAfterTheMission` asserted only that the whole text stood first in the results 100 frames after they came. It is replaced by `MissionGameTest.aWonMissionsSummaryIsTypedOutInItsResultsCharacterByCharacterWithASound` and `aLostMissionsSummaryIsItsOwnAndIsTypedOutTheSameWay`: a test mission with a summary of over fifty characters for a win and another for a loss is played through the game session to its results; three frames in, fewer than five characters of the right summary stand first; half a second later between 15 and 30, with more than ten `TYPE` sounds in between; then the whole text; and then no `TYPE` sound in half a second.
- **D3, the map (FX_R16.08).** `MapViewTest.theMapsOwnPositionFollowsTheShipAndABodyInOrbitIsWhereItIsNow`: in the duel on Tvillingarna, after three seconds of thrust and two of gliding the map has one ring in player 1's colour, where the ship is now, more than 50 pixels from the start point; and the moon's disc is where the moon is now, more than 30 pixels along its orbit, with no disc where it started.
- **D4, what a star's fuel and damage measure over a pad and several lives.** `MissionStarsTest.fuelTakenOnAtAPadDoesNotCountBackAndHoldsTheStarBackAllTheSame`: a ship hops off a fuel pad on 0.3 units, comes down and is filled; the mission's fuel stays 0.3 with the tank full, and a second star asking at most 0.15 is not earned, one asking 0.5 is. `MissionStarsTest.damageIsCountedInEveryLifeAndHoldsTheStarBackInTheLifeThatWins`: the first ship is lost in a zone that hurts, 150 points; the second flies through the zone and wins having lost less than 100; the mission's damage is the two together, and a second star asking at most 100 is not earned.
- **D5, a better win reaches the file (FX_R13.06, FX_R19.09).** `CampaignGameTest.aBetterWinRaisesTheStarsInThePlayersFileAndTheNextStartShowsThem`: with one star in `framsteg.json`, a win of two is written to the file, and the next start of the game shows two in the campaign and in the mission's row. `ProgressTest.eachPlayerKeepsTheBestStarsOfEachWinUnderItsNameWhateverItsCase` now reads the file back right after the better win, before anything else is saved.
- **D6, three stale places of this note** are corrected above: "a text can be shown whole" is struck (the board has had `show`, `type` and `visible` only since the part's own review); row B8 names `MessageBoardTest.aNewTextStartsOverFromItsFirstCharacter`; and K12 is described as the review planted it and `krav-spela.md` has it, the bodies drawn as rings and not discs. Planted again so, it is caught by all three `MapViewTest` tests. Rows B6 and K2 named the replaced summary test; both faults were planted again and are caught by the two new ones.
- **N1, three lines of the aerobatics pinned:** `AerobaticsTest.aPassThroughTheNearZoneOfLessThanAQuarterTurnIsNoSling` (a straight pass 260 e from the centre of a planet of radius 100, 60° round it within the near zone), `AerobaticsTest.goingRoundABodyOutsideItsRangeIsNoLap` (the lap test's moon with a range of 300 e, 400 e away), and `AerobaticsGameTest.aComputerShipsStuntGivesNoOnePoints` (in the test mission, a stunt told of slot 1, a computer ship's, shows nothing on the player's display and gives the results no line). **What "a computer ship" means there:** the computer's ships of a mission or the waves, whose slots come after the players'. A bot seated as a player in a duel flies a player's slot; by `StuntScore` it has a sum of its own and a place in the results' line, and no test looks at that.
- **FX_R10.07 and FX_R16.08 are set to done again** on these tests. FX_R10.07: the briefing, the mission's texts and the summary, each typed character by character with a sound. FX_R16.08: the whole level, the bodies where they are now, the orbits, the goals and the own position where the ship is now.

**The audit's faults, planted again.** Each was planted alone in the working tree, the tests named run, and the file put back.

| Fault planted | Where | Caught by |
|---|---|---|
| S-c a later star may ask less fuel | `MissionChecks.stars`, the fuel's `noLess` removed | `MissionFormatTest.aStarAsksNoLessThanTheOneBeforeItAndNoLimitIsNegative` |
| S-d a negative damage limit read | `MissionChecks.stars`, the damage's `>= 0` removed | the same |
| S-a fuel taken on counts back | `Mission.note`, the guard `fuel < lastFuel` removed | `MissionStarsTest.fuelTakenOnAtAPadDoesNotCountBackAndHoldsTheStarBackAllTheSame` |
| S-b damage forgotten at a new life | `Mission.note`, the damage set to nothing at `SimEvent.Respawned` | `MissionStarsTest.damageIsCountedInEveryLifeAndHoldsTheStarBackInTheLifeThatWins` |
| C-a a better win's stars not written | `Progress.win`, no `save()` when the stars are raised | `CampaignGameTest.aBetterWinRaisesTheStarsInThePlayersFileAndTheNextStartShowsThem`, `ProgressTest.eachPlayerKeepsTheBestStarsOfEachWinUnderItsNameWhateverItsCase` |
| M1 the summary whole at once, silent | `GameFlow`, `board.type(100_000)` after the summary's `board.show` | both new `MissionGameTest` tests of the summary |
| M1, its other half: the summary typed without a sound | `GameFlow`, the `TYPE` sound for the briefing only | the same two |
| M2 no summary after a lost mission | `GameFlow`, the loss's summary replaced by nothing | `MissionGameTest.aLostMissionsSummaryIsItsOwnAndIsTypedOutTheSameWay` |
| P-own the own ring stays at the start point | `MapView`, the ring drawn at the slot's start point | `MapViewTest.theMapsOwnPositionFollowsTheShipAndABodyInOrbitIsWhereItIsNow` |
| P-moon bodies in orbit left off the map | `MapView`, `continue` after the orbit's circle | the same |
| A-b any pass through the near zone is a sling | `Feats.follow`, the sweep compared with 0 | `AerobaticsTest.aPassThroughTheNearZoneOfLessThanAQuarterTurnIsNoSling` |
| A-d a lap counts outside the body's range | `Feats.follow`, the range dropped from `lap` | `AerobaticsTest.goingRoundABodyOutsideItsRangeIsNoLap` |
| A-c a computer ship's stunt gives player 1 points | `StuntScore.add`, a slot after the players' counted as slot 0 | `AerobaticsGameTest.aComputerShipsStuntGivesNoOnePoints` |
| B6, K2 and K12 of the table above | as there | as the corrected rows say |

B6 was first planted here with both branches the same, which Error Prone refuses, and planted again with the two summaries swapped; that first try is not counted. S-b's form is this builder's reading of the audit's "damage forgotten at a new life"; the audit does not give its code.

**Left, and said:**

- **N2** (FX_R01.09 shown through `GameSession`, not the window), **N4** (three readings that wait for the customer) and **N5** (the part's own review judged FX_R10.07 and FX_R16.08 shown) are as the audit says; nothing is changed for them. **N6** (the editor's form for a star's limits) is the editor's.
- **Not shown by a test, as before:** how the summary's typing sounds and reads, and how the map looks. The summary's and the map's tests look at what the game session hands the window, not at the window.

## Addendum 2026-12-03: a landing on a moving body is one landing until the ship has left it

The physics review at the W7 gate (`docs/waves/W7/flyglabb.md`, B1) flew Kometen's ship on the comet with a frame of engine whenever it stood: 790 landings and 790 stunts in a minute, 79 000 points against a sling's 100. Every `Landed` on a moving body was told of as the stunt.

- **Decision.** A landing on a moving body is told of once for a ship and a body. It can be told of again when the ship has been out of the body's near zone (the same zone a sling is judged in), or has been destroyed and come back. `Feats` keeps this per ship and body, and it is part of the state sum.
- **Test.** `AerobaticsTest.aShipHoppingOnAMovingBodyWithoutLeavingItHasLandedOnItOnce` (its name since the second audit, below): a ship that lifts a hair and lands again for a minute lands more than twenty times and earns one stunt; before the change it earned 3 424.
- **The state sum changed, the physics did not.** With the new state left out of the sum in a copy, the three reference tests passed at their old values. With it in, they are `0xe647ccfbd394ee05` (`DeterminismTest`), `0x9623fde489aaff52` (`MatchDeterminismTest`) and `d1114fd9596a463d` (the version 1 recording sample).
- **Not decided here:** the review's notes that a sling and a near pass are judged by geometry alone (question 6 above), and that a ship at rest with a moon circling it earns laps.

## Addendum 2026-12-03: the setup's campaign list fits its window (the W7 image review, H1)

Changes `clientcore.api`: the new `ScreenLayout` and `TextMetrics`; `MenuScreen` gains `side`, text beside the rows (the constructor without it stays); `GameSession` gains `menu(width, height)`, and `menu()` is the menu of the window the game opens with. `client-gdx`'s `MenuPainter` and `HudPainter` place text by `ScreenLayout` and no longer hold the numbers themselves. No file format changes.

**What was wrong.** The image review of the W7 gate (`docs/waves/W7/bilder-grind.md`, H1) rejected `game-campaign.png`: with the shipped campaign of eleven missions the setup printed the campaign's list under the briefing, through the key help and out of the window; missions 8 to 11 could not be seen whichever was chosen. The tests asserted the lines, not where they land.

### Decisions

- **The campaign stands beside the setup's rows, not under the briefing.** The setup has 21 rows in every mode, and at 720 pixels of height they leave ten lines above the key help, which the briefing and the message need. The room to the right of the rows' values was empty. `MenuScreen.side` is text in a column there, its first line level with the first row; the mission setup puts the campaign in it: its name, its description, its missions in order.
- **The list is fitted to the window by the logic** (`CampaignList`, `ScreenLayout.Menu`), and the painter draws what it is given:
  - it takes at most one line beside each row, and none lower than stands clear of the key help; it does not go on beside the text under the rows, which may reach it;
  - a campaign with more missions than that shows the missions round the one chosen, between a line that says how many lie above and one that says how many lie below (`(12 till ovanför)`, `(27 till nedanför)`, as the lab's panel does). Moving through the missions with the mission's row moves the list, so every mission is seen;
  - the mission chosen is always among those shown and marked `>`;
  - the description takes at most three lines and then ends in `...`; with room for few lines the missions keep theirs and the heading and description go first;
  - a line wider than the room to the window's right edge is cut and ends in `...`.
- **The campaign format sets no limit** on how many missions a campaign has, nor on how long a name is (`CampaignChecks.structure`, `MissionChecks`). So the list is built to hold for any number, not for eleven: the tests use sixty missions with names far wider than the column.
- **The mission's own row keeps its lock and its stars in view:** the name is cut, not what follows it (`Ett långt nam... (låst)`), and the value never reaches the campaign beside it.
- **The lines under a menu's rows are fitted too,** in every menu: a line wider than the window is cut, and lines there is no room for above the key help are left out, with a last line that says how many (`(3 rader till får inte plats)`). In the setup the message, which says why a match cannot start, is kept in view under that line. The briefing's board, which is typed out, shows its latest lines instead, under a line that says how many lie above. Lines that fit are passed on untouched.
- **One place for where text stands** (`ScreenLayout`): the menu's margins, columns and line heights, and the corners of the displays. The painters draw by it and the logic fits by it, so that what the logic takes to fit is what is drawn. The numbers are the ones the painters had.
- **The widths of text are known to the logic** (`TextMetrics`): the line height and each letter's advance in the interface's font, libGDX's built-in `lsans-15`, as a table. It is a copy of the font's numbers, so a test beside the painters (`InterfaceFontTest`, without a window) holds it to the font's own file: the line height, every letter's advance, the mark for a letter the font lacks, and that no pair of letters is drawn wider apart than their advances. A width is the sum of the advances; the last letter's shape may pass that by up to four pixels (an I with an accent), so a width is right to within four pixels and otherwise on the wide side.
- **The smallest window is taken to be 1024 by 640** (`ScreenLayout.SMALLEST_WIDTH`, `SMALLEST_HEIGHT`). Nothing had said what the smallest window is: the game opens at 1280 by 720, the interface is laid out for a height of 720 and grows with a higher window, and the window can be dragged to any size. 1024 by 640 is a window with room to spare on a display of 1366 by 768. There the setup's rows leave six lines above the key help: the longest shipped briefing is five. **The window is not stopped from being made smaller.** In a smaller one the lists still show only what fits, counted, and never lie on the key help; but below about 520 pixels of height the setup's own 21 rows reach the help, in every mode, as before (reckoned from the layout's numbers; no test asserts it).
- **The player's text size (FX_R16.15)** is part of the fitting: at a larger size fewer lines fit and fewer are shown. The setup's own rows are not fitted: at 125 % they stand clear of the key help at 720 pixels of height, and at 150 % and above they reach it, with or without a campaign (reckoned from the layout's numbers; the tests measure at the standard size only). That is FX_R16.15's, which is in progress, and is not changed here.

### What the tests show, and what they do not

- **A guard on where text lands** (`ScreenFit`, a helper of `client-core`'s tests): it places every line of a menu where `ScreenLayout` places it, measures it with `TextMetrics`, and names what passes the window's edge, reaches the key help, or reaches the column beside it: the title, each row's label and value, the text beside the rows, the lines under them, the help. It measures at the standard text size, in the window the game opens with and in the smallest.
- `SetupFitTest`:
  - the setup of the campaign the game ships with, each of its eleven missions chosen in turn, in both windows: nothing outside the window or on the help; the mission chosen marked; every mission seen with its stars or its lock; and at 1280 by 720 the whole campaign in view at once;
  - a campaign of sixty missions with long names and a long description: the same in both windows, every mission seen by moving through the list, the lines above and below counting the rest, and the mission's row ending in its lock or its stars;
  - windows from 720 pixels of height down to 300: no line of the briefing or the campaign on the help or outside the window; the lines left out counted; the briefing's board showing its latest lines.
  The first two were written first and failed on the list as it was: with the shipped campaign, missions 4 to 11 were named as reaching the key help.
- `CampaignGameTest` reads the campaign's lines beside the rows (`side`) where it read them under the briefing; what it asserts of them is unchanged. `TextWalkTest` reads the marks of the text beside the rows too.
- **FX_R10.11 and FX_R13.06 stay `klar`.** The image review found that a player could not see the stars or the state of missions 8 to 11. `SetupFitTest` now shows, by where each line lands, that every mission of the shipped campaign is in view with its stars or its lock, in both windows, and that in a longer campaign every mission comes into view as the chosen one moves. Both tests carry the two requirements.
- **Not shown by a test:** the picture. The guard measures text by the font's numbers and the layout's; it does not see what is drawn. `game-campaign.png` was rendered again and looked at by the builder (below); the image review judges it. **Not covered:** other text sizes than the standard; other fonts; the editor's window, which libGDX's widgets lay out (see `0074`).

### Images

Rendered with `./gradlew :client-gdx:renderProbe`. `game-campaign.png` changes: the campaign stands to the right of the rows, all eleven missions in view, the briefing under the rows, the key help clear. The moved painters change no other image: `game-menu.png`, `game-setup.png` and the other installed references are byte-identical, and so are the seven images approved at the W7 gate (`game-briefing.png`, `game-map.png`, `game-tutorial.png`, `editor.png`, `editor-mission.png`, `game-objects.png`, `lab-screen.png`), by their SHA-256.

### Questions for the customer

9. **The campaign beside the rows.** The list now stands to the right of the setup's rows, and a campaign longer than the rows shows the missions round the chosen one. Is that where the campaign should be, or should the setup of a mission lose the rows it cannot use (players 2 to 4, lives, equipment, bombs) and give their room to the campaign?
10. **The smallest window** is taken as 1024 by 640, and the window is not stopped from being dragged smaller. Is that the size to support, and should the window refuse to go below it? (Since the second architecture review the window is held at 1024 by 640 or larger, as the builder's choice; the question stays open.)
11. **A briefing longer than the room under the setup's rows** (ten lines at 720, six at 640) is cut there with a count; the whole text is on the board before the mission. Is that enough, or should the setup scroll it?

## Addendum 2026-12-03 (later): the same guard on the other lists that grow

Changes `clientcore.api`: `ScreenLayout.Hud.room(corner)`, how wide a line of a display may be. Nothing else of the interfaces changes.

The image review asked whether the lists it had not seen have the same fault as the two it rejected (its B2). The guard of the addendum above was put on the three other lists that grow with the game's data or the player's: the panel of a test play from the editor (`0071`), the results of a mission, and the player's display during a mission.

### What the guard found

- **The test play's panel, with the shipped missions:** the line of the event to set off by hand passed the pane's right edge in Bärgning (`F6 F7 väljer, F8 utlöser: i Härden kapsel-1`, 270 pixels where a display has 230 and the pane's edge is 14 further). The test stops at the first mission with a fault, so it is not known whether another had one.
- **The test play's panel, with a mission of forty goals, counters, flags and timers:** 177 lines in a pane with room for 38, and names passing the right edge.
- **The display, with the same mission:** 47 lines in the same pane.
- **The results:** nothing with the shipped missions. A mission with a long summary and forty more goals has more lines than stand above the key help; the addendum above's rule for the lines under a menu's rows counts and cuts them, and the test here shows that it does.
- **The display and the results of the eleven shipped missions,** each played through from the menu by its scripted pilot: nothing.

### Decisions

- **The test play's panel is fitted to its pane** (`TestPanel`):
  - its four lists (goals, counters, flags, timers) share the lines the pane has left when the heading lines, the latest eight events and the keys have theirs: each list shows its beginning, as many of each as fit, and a line under it that says how many more it has (`  (n till)`). Every heading stays, so the builder sees that the list is there;
  - a name too long for its line is cut and ends in `...`, and not the state or the number after it;
  - the event to set off by hand stands on the line of its keys when it fits there, as before; when it does not, its name has a line of its own under the keys, so that the builder always reads which event F8 sets off.
- **The display's mission lines are fitted to the pane** (`GameView`): of more goals than the pane has room for, the first are shown and a last line says how many more there are (`(n mål till)`); a goal's text or the mission's text too wide for the pane is cut, and not the mark or the count round it. The lines that may follow the goals (outside the field, protected, aerobatics) keep their room.
- **Only what comes from data is cut.** A line's own words are the interface's and fit by how they are written; a name, a goal's text and a mission's text are the builder's and may be any length (`TextFit`).
- **The results need no rule of their own:** they are lines under a menu's rows, which are counted and cut as the addendum above says. What is left out is the end: the goals after the first ones, and the aerobatics line if it comes to that.

### What the tests show, and what they do not

- `ListsFitTest`:
  - the test play of each of the eleven shipped missions, as it starts and with up to eight of its events set off by hand one after another: no line of the panel or the display outside the pane, in both windows. Written first; it failed on Bärgning as above;
  - a mission with forty each of goals, counters, flags and timers, twelve events and long names: the same; each of the four lists shows its beginning and counts the rest, every goal is shown or counted, the latest events and the keys are there with the event's name on its own line, and the display lists the goals it has room for and counts the rest. Written first; it failed as above;
  - the results of a won mission with a summary of several lines and more than forty goals: nothing on the key help or outside the window, the summary first, the stars in view, the last line counting what was left out.
- `MissionRun.fromMenu`, which every shipped mission's own test plays it through: every other second of the mission the display is measured in both windows, and at the end the results, with the summary typed out. A fault fails the mission's test.
- `TestPlayPanelTest` is unchanged and passes: a panel that fits is what it was.
- **Not covered:** the results of a duel, a race and the waves with four players, which no test measures (their lines do not grow with data: a row per player); a split screen's panes with a mission, which the game does not have; the test play's panel beside a second player's display, which a test play does not have; other text sizes than the standard. **Not shown:** the pictures. The probe draws a test play's panel and a mission's results (the addendum below names the images); the image review judges them.

### Questions for the customer

12. **Which goals the display shows when not all fit.** The first in the mission's order are shown and the rest counted. Should the goals not yet reached come first, or the required ones?
13. **A test play's panel that is cut** shows the beginning of each list. Should the builder be able to page through a list during the test play?

## Addendum 2026-12-03 (later still): what the new probe images showed

The image review's B1 and B2 asked for images of what no image showed: a moving door, a tether, a test play's panel and a mission's results. The probe was given them (the images are listed at the end). Two of them showed faults that no test had seen, since the tests counted shapes and compared lengths and did not look where things stand. Both are mended here, each with a test written first and seen to fail. No interface changes.

- **A moving door's chevron pointed the wrong way on an upright door** (`DoorMarks`, `0068`). The chevron at a moving door's end is to point the way the end goes. Its tip was placed as if the screen's y went down, and its arms as if the door lay along an axis: on a door that lies along x it was right; on an upright door it pointed back into the slab while the door closed and away from it while it opened; on a slanted door its arms did not stand across the door. The probe's first picture of two upright doors showed it. Now the tip is ahead of the end along the door and the arms start on either side of it, whichever way the door lies. `DoorChevronTest` places a door half out along seven directions, closing and opening, and measures the tip and both arms; it failed on the upright door closing.
- **The results' numbers did not stand under their headings** (`GameFlow.resultLines`, FX_R13.02). Each row was spaced by a count of characters under a header written to match, which lines up only where every letter is one width. In the interface's font it does not: the probe's picture of a mission's results had the flight time under "krascher" and the fuel under "flygtid". Now each number ends where its heading ends, set by the font's widths (`TextMetrics`) to within half a space. Each language's header names its nine columns two spaces or more apart and leaves room before the first for a player's name with "bot" after it; both headers were given that room. `ResultsTableTest` measures a mission's results in both languages, and the duel's results against a bot are measured in `GameSessionTest` (Swedish) and `LanguageTest` (English), where the rows were held to line up by having as many characters. It failed on the first column, 23 pixels off. (Since `0128` the results are a table drawn in columns, and the test measures the drawn menu.)

### The new probe images

Rendered with `./gradlew :client-gdx:renderProbe`. None has a reference image, and none is installed here: the image review judges them first.

- **`game-tether.png`** (B1): a duel on a probe level of its own (`probe/tether.json`), where each ship has a cargo within its tether's reach and both have hooked theirs. Player 1 stays, and its tether hangs slack; player 2 thrusts away from its cargo, and its tether is taut with the cargo carried after it. The probe stops if the tethers are not one slack and one taut.
- **`game-door.png`** and **`game-door-map.png`** (B1): two seconds into the probe's own mission, on its own level (`probe/mission.json`; the mission is made in the probe, through the mission format's writer): a door half out and closing and one half in and opening, each with its chevron, clear of the radar; and the same moment on the map, which draws each door as far as it is out. The probe stops if a door is not half way and moving. `game-objects.png`, which is approved, is not touched.
- **`game-results.png`** (B2): the same mission won by flying straight into its zone: the summary typed out on three lines, the table, two stars of three (`**·`), the goals, and the aerobatics line, for a near pass of the body the ship starts beside. The probe stops if the stars or the aerobatics are not there.
- **`editor-testplay.png`** (B2): a test play of the same mission from the editor, 3.7 seconds in: the panel with three goals, one of them hidden, a counter, a flag, a timer, six events set off, the last by hand, and the event to set off next on a line of its own under the keys.
- **`editor-campaign-long.png`** and **`layout.txt`** are `0074`'s (its addendum of the same day).

What the builder saw in them is in the report of the work; what they show is the image review's to judge. Not in any image: a tether near its break (yellow, red), a cargo or a door in the editor's canvas, and an orbit on the map.

## Addendum 2026-12-03: the second architecture review (`docs/waves/W7/arkitektur-runda-2.md`)

- **D2, the smallest window was read by tests only.** `ScreenLayout.SMALLEST_WIDTH` and `SMALLEST_HEIGHT` said what the interface is measured to fit, and nothing in the program used them. Now the desktop window opens at `ScreenLayout`'s reference size and is not let go below the smallest (`DesktopLauncher.configuration`; test `DesktopLauncherTest.theWindowOpensAtTheSizeTheInterfaceIsLaidOutForAndGoesNoSmallerThanItFits`, which reads libGDX's configuration; no one has dragged the window). This is the builder's choice for question 10 above, which stays open: the customer may want another size, or no limit.
- **D1, `EditorSession`'s class comment** said the title stays the level's with the campaign tool in hand; it is the campaign's (`0074`), and the comment says so now.
- **Notes mended:** `ProgressDef`'s example names a mission that ships; `Walls`' class comment describes the door's cells as they are since the objects' review; the two reference sums' comments name the re-recording at the gate and the values before; `granssnitt.md` names tuning 6's freeze with 95 names.
- **Notes left, as open points for the gate report:** the interface's font is named in three places (`InterfaceFontTest`, `TextPainter`, `EditorSkin`), so a painter given another font would not fail the test that ties `TextMetrics` to it (to settle with the visual direction before W9); the window's size is still written in four more places; `EditorScreen.cut()` and `PropertyPanel.cut()` are called by tests only, as `0074` decided; `CampaignCheck.check` lists a line twice for a hand-made campaign whose `after` names a mission twice; no sample file by version exists yet for the mission and campaign formats (needed at their freeze).
- **Two things round 1 noted that no note had recorded:** a progress file from a newer game is set aside by an older one, as records, profiles and settings are since W5 (a question for the customer: question 14 here); and a test play from a checkpoint starts its computer pilots anew, since the bots see none of the steps wound forward (`0071` should say so; recorded there).

## Addendum 2026-12-03: the second audit, a landing on a moving body made again (FX_R13.05)

The second requirements audit at the W7 gate (`docs/waves/W7/krav-runda-2.md`, D8) found that the addendum above decides when a landing on a moving body can be told of again, and that no test left the body: with the landing never forgotten when the ship leaves, not forgotten when the ship is lost, and kept as one for every body, each test passed. **No code changed:** `Feats` does what the addendum decides. Three tests were added to `AerobaticsTest`, and the test of the hopping ship was given a name that says what it shows. The lab was not run and no reference sum moved.

The three tests fly on a small moon the engine beats: 20 e/s² at its surface of radius 100, against the Fighter's 200, going 10 e/s round its orbit. The moon of chapter 21, which the earlier tests land on, pulls 200 e/s² at its surface, as much as the Fighter's engine gives with a full tank.

- `aShipThatHasLeftAMovingBodysNearZoneAndLandsOnItAgainHasMadeTheStuntAgain`: the ship lands, goes up out of the near zone of three radii, comes down and lands again: two stunts, and none for leaving.
- `aShipLostAndComeBackThatLandsOnTheMovingBodyAgainHasMadeTheStuntAgain`: the ship lands and a blast beside it destroys it. Its start point lies against the moon, so it comes back inside the near zone, and it lands again without having been out of the zone: two stunts.
- `aLandingOnOneMovingBodyIsNotALandingOnAnotherInItsNearZone`: two such moons side by side, the gap between them inside the near zone of both. The ship lands on the first, pushes off and lands on the second without leaving the first's near zone: a stunt for each, each named with its body.
- `aShipHoppingOnAMovingBodyHasLandedOnItOnceUntilItHasLeftTheBody` is now `aShipHoppingOnAMovingBodyWithoutLeavingItHasLandedOnItOnce`: it never leaves the body, as the audit said, and the first of the three above shows the leaving. What it asserts is unchanged.

**Planted again**, each alone with the audit's own text (its `scope3.py`), `:sim:test --tests '*AerobaticsTest*'` run, and the file put back. **All three are caught.**

| The audit's fault | Where | Caught by |
|---|---|---|
| A13b a landing is never a stunt again once made, though the ship leaves | `Feats.follow` | `AerobaticsTest.aShipThatHasLeftAMovingBodysNearZoneAndLandsOnItAgainHasMadeTheStuntAgain` |
| A13c a ship lost and back has still landed | `Feats.forget` | `AerobaticsTest.aShipLostAndComeBackThatLandsOnTheMovingBodyAgainHasMadeTheStuntAgain` |
| A13d landed on one body is landed on all | `Feats.step` | `AerobaticsTest.aLandingOnOneMovingBodyIsNotALandingOnAnotherInItsNearZone` |

**Not shown by a test:** "synligt erkännande" in the heat of a match, which is a person's to judge.

## Addendum 2026-12-03: the second audit, the play side (FX_R16.08, FX_R10.08, FX_R13.09)

The second requirements audit at the W7 gate (`docs/waves/W7/krav-runda-2.md`) found FX_R16.08 partly shown, and FX_R10.08 with it (its D2): three faults passed every test. It found one stale sentence in this note (D9), a passing fault in the keys a profile is given (note 5), and a tag that stretches (note 10). FX_R16.08 and FX_R10.08 were set back to `pågår` after it. **No code changed for any of this:** each fault was planted in code that is right. The briefing's text (D1) and the lock on the results' way to a mission (D3) are `0078`'s addendum of the same day.

**The map and the marks (D2).** Three tests added to `MapViewTest`:

- `theMapShowsTheLevelsWallsEachWhereItStands`: each of the four walls of Tvillingarna is on the map as a closed outline in the walls' colour, corner for corner where the map's frame puts it, and there is no other outline of that colour.
- `inAMatchOfTwoEachPanesMapRingsItsOwnPlayerAndNotTheOther`: both players hold their map keys. Each pane has one ring of the own position's size, at its own player's ship and in that player's colour.
- `aGoalReachedLosesItsMarkInTheWorldOnTheRadarAndOnTheMapAndAGoalShownLaterGetsOne` (FX_R16.08 and FX_R10.08): the test mission with two events more: a second in, the optional goal of the gate is set reached; two seconds in, the hidden goal of the boulder is shown. At the start the gate is ringed in the world, dotted on the radar and ringed on the map, and the boulder in none of the three. After the first event the gate's mark is gone from all three while the pad's stays; after the second the boulder is marked in all three, where it is then. The world's rings are placed by how they lie from the pad's ring at the picture's own scale, the radar's dots by the radar's frame of the field, and the map's rings by the map's frame.

**The stale sentence (D9)** under "What the tests show of campaigns and progress" said "the shipped campaign is shown under the briefing with its stars". It is corrected in place: the campaign `CampaignGameTest` plays is the test campaign since `0073`, and it is read beside the setup's rows since the addendum on the list's fit.

**A profile's missing keys (FX_R13.09, note 5).** `ProfilesTest.aProfileSeatedAsPlayerTwoGetsThatSeatsShippedKeyWhereItIsFreeAndNoKeySomeoneHas`: a profile without the tether and the map, its fire on the key the shipped settings give the second seat's map, seated as player 2. It flies with the second seat's shipped key for the tether, keeps its own key for the fire, and gets no key for the map; the first seat keeps the first seat's keys. That a profile seated as player 2 gets its missing keys was held by a test of the settings file only; this test of the profile holds it too (the audit's P13a is caught by it).

- **The audit's fault P13b cannot be seen, as the code stands.** It gives a later player a key someone already has. `SettingsEditor.withMissingKeys` gives a key through `SettingsEditor.bind`, and `bind` refuses any key that would be held twice by anyone (`InputMapper.conflicts`); a key in the set of used keys is always held by someone, since keys are only added. So the set of used keys guards nothing that `bind` does not guard, and with the fault planted the player still gets no key. Planted again with the new test in place and all of `:client-core:test` run: passed, as an equivalent fault. The guard is left as it is.

**A tag removed (note 10).** `DoorChevronTest.aMovingDoorsChevronPointsTheWayItsEndGoesWhicheverWayTheDoorLies` cited FX_R07.03.06, "vägg som öppnas och stängs av händelser. Egenskaper: tillstånd, fart". Where the mark of a moving door points is how a door is drawn; it shows no clause of that text. The test now cites no requirement, and its comment says why. FX_R07.03.06 keeps the tests that play a door.

**Planted again**, each alone with the audit's own text (its `client1.py` and `scope3.py`), the named test class of `client-core` run, and the file put back.

| The audit's fault | Where | Caught by |
|---|---|---|
| M16a a goal reached is still marked | `MissionMarks.of` | `MapViewTest.aGoalReachedLosesItsMarkInTheWorldOnTheRadarAndOnTheMapAndAGoalShownLaterGetsOne` |
| M16b every pane rings player 1 as its own | `MapView.build` | `MapViewTest.inAMatchOfTwoEachPanesMapRingsItsOwnPlayerAndNotTheOther` |
| M16e the walls are left off the map | `MapView.build` | `MapViewTest.theMapShowsTheLevelsWallsEachWhereItStands` |
| P13a only player 1 gets the missing keys (caught before, by a test of FX_R02.05) | `SettingsEditor.withMissingKeys` | `ProfilesTest.aProfileSeatedAsPlayerTwoGetsThatSeatsShippedKeyWhereItIsFreeAndNoKeySomeoneHas` |
| P13b a key someone has is given to a later player | `SettingsEditor.withMissingKeys` | none: equivalent, see above |

**Requirements.** FX_R16.08 and FX_R10.08 are `klar` again: the walls, the own position in each pane, and a goal's mark that goes when the goal is reached and comes when a goal is shown, in the world, on the radar and on the map. **Not shown by a test:** that the marks and the map are seen and understood, which is a person's; no image was looked at or changed for this.

## Addendum 2026-12-04: the third audit, the board, the lock and the map (FX_R10.07, FX_R10.11, FX_R16.08)

The third requirements audit at the W7 gate (`docs/waves/W7/krav-runda-3.md`) found the earlier fixes holding and the three requirements still partly shown: of its new faults aimed at their clauses, F07a, F07c, L11a, L11b, K16a, K16b and K16c passed every test (its D1, D2 and D4). Its remark on method is followed here: **the tests are written from each requirement's clauses and from the kinds the format, the menus and the shipped files have, not from the list of faults.** Each clause is asserted over each kind in one table-driven test where the behaviour lives, with missions and levels made in the test. **No production code changed for these three:** the game did what the clauses ask, and what was missing was in the tests. The goals (FX_R10.08) are `0067`'s addendum of the same day.

### FX_R10.07, the board

Clauses: (1) the texts are shown on a message board; (2) typed character by character; (3) with a sound; (4) as a briefing before the mission; (5) as a summary after it.

Kinds: the three boards (the briefing's screen, the display's line of a mission's text, the results' board); every text of a mission (the briefing, two texts in turn, the summary won and the summary lost), for each of five missions of a campaign, the first of the game's list and four that are not, each with texts of its own; the ways that show a briefing (the setup's start row, the results' `Nästa uppdrag`) and the ways that start a mission at once (`Flyg igen`, `Försök igen`, `Börja om uppdraget`, `0078`).

- `CampaignKit`: the campaign of five, `Första`, `Andra`, `Tredje`, `Fria`, `Sista`, and the hands that play it through the menus. `CampaignKit.assertTypedOut` follows a board frame by frame from the moment it is given a text: it is this text and no other, from its first character, never more than one character more in a frame, one typing sound for each character other than a space and none in a frame where none came, and once whole it stands, in silence.
- `MissionBoardTest.everyTextOfEveryMissionIsItsOwnTypedCharacterByCharacterEachWithASoundWonAndLost`: each of the five is started from the setup, won and lost: its briefing, its two texts, and its summary, each typed out; between the texts and after the last, no typing sound.
- `CampaignLockTest.onEveryWayIntoAMissionTheLockIsThatOfThePlayerSeatedAndTheWinsAreKeptForThatPlayer` (below) follows the boards on each way too: the briefing where the way shows one, and the texts and summary of the mission flown.

### FX_R10.11, the campaign and the lock

Clauses: (1) missions are ordered in a campaign; (2) a mission is opened by one other; (3) or by several, each of them won; (4) the progress is saved, and read again.

Kinds: every way into a mission (the setup's start row, the results' `Nästa uppdrag`, `Flyg igen` and `Försök igen`, the pause menu's `Börja om uppdraget`), for every kind of player (seated with a profile, the player without one, a second profile), and missions open from the start, opened by one, by two, and two opened by the same win.

- `CampaignLockTest.onEveryWayIntoAMissionTheLockIsThatOfThePlayerSeatedAndTheWinsAreKeptForThatPlayer`: Anna, seated with her profile, walks the campaign from nothing won by each of the five ways; then the player without a profile does the same, and meets it as shut as Anna did; the game is started anew and each of the three, Bo among them, is read from the files: Anna's, the guest's and Bo's own. Bo then walks it too. At each step the setup's mission row and the campaign's list beside it are read for every mission (open, won with its stars, or shut with the missions still to win), the start row is asserted on or off and, when off, passed by; the results' rows are asserted whole; the mission flown is read from its recording; and the player's file is read after each win and loss.

### FX_R16.08, the map

Clauses: (1) the map shows the whole level; (2) its bodies; (3) their orbits; (4) the goals; (5) the own position.

Kinds: walls of three, four and five corners, a pad, a door closed, open and on its way; a body that stands still, one round a fixed point, one round the still one, and a moon round that one as it goes; goals at a gate, a zone and a pad, objects, ships and bodies (`0067`); panes of one player in a mission, alone against the computer, two players in one pane, and the screen split; two windows, wide and tall.

- `MapPicture.assertShows` reads a map pane whole against the level and the world: the frame in the field's proportions, inside the pane and filling it one way; each wall corner for corner and each pad as a slab, and no other outline; each door from its frame end as far as it is out now, and no other line; each body where it is now at its size; the orbit of each body that has one, round its fixed centre or round the body it circles where that body is now, with the body on it, and no other circle; the goals still to reach ringed and nothing else; each ship in play a dot in its colour, each of the pane's own players larger and ringed in its colour, and no other ship ringed.
- `MapKindsTest.inAPaneTwoPlayersShareTheMapIsShownWhenEitherHoldsTheKeyAndRingsBothEachInItsColour`, `aloneAgainstTheComputerTheMapRingsThePlayerAndNotTheComputersShip`, `withTheScreenSplitEachPanesMapIsItsOwnPlayersAndTheOtherPaneKeepsTheWorld`: a level made in the test with every kind above but the goals, played as a duel; the first read twice, four seconds apart, so that every orbit has moved.
- `GoalKindsTest` and `ShippedGoalsOnScreenTest` (`0067`) read the map at every step of a mission: the goals, a door on its way out, and, in Kometen, the shipped comet's orbit round its fixed point (`levels/kometbanan.json`).

### Planted

The audit's seven that passed, with its own text, and faults of other kinds, each alone; the five new test classes run (`:client-core:test --tests` with `MissionBoardTest`, `CampaignLockTest`, `GoalKindsTest`, `MapKindsTest`, `ShippedGoalsOnScreenTest`), and the file put back by writing its text again. **All are caught.** Those marked * were written by the builder who began this work and planted again here against the finished tests; three forms that the compiler refused (an unused variable, a duplicate branch) were written again so that they compile, and only the compiled forms are counted.

| Fault | Where | Caught by |
|---|---|---|
| F07a (audit) the summary is the game's first mission's | `GameFlow`, the summary | `CampaignLockTest`, `MissionBoardTest` |
| F07c (audit) the display's typing sound in every frame | `GameFlow`, the match's frame | `CampaignLockTest`, `MissionBoardTest` |
| B07s* a space sounds as a character | `MessageBoard.type` | `CampaignLockTest`, `MissionBoardTest` |
| B07w* a text that takes another's place stands whole at once | `MessageBoard.show` | `CampaignLockTest`, `MissionBoardTest` |
| B07b* the briefing's board sounds on once whole | `GameFlow`, the board's frame | `CampaignLockTest`, `MissionBoardTest` |
| B07r* `Börja om uppdraget` starts the game's first mission, not the one flown | `GameFlow`, the pause menu | `CampaignLockTest` |
| B07d the display's text stands whole at once | `GameView`, the mission's text | `CampaignLockTest`, `MissionBoardTest` |
| B07l a lost mission's summary is the won one | `GameFlow`, the summary | `CampaignLockTest`, `MissionBoardTest` |
| B07f the briefing's and the results' board type twice as fast | `GameFlow`, the board's frame | `CampaignLockTest`, `MissionBoardTest` |
| L11a (audit) the results' rows by the progress of the player without a profile | `GameFlow.afterResults` | `CampaignLockTest` |
| L11b (audit) the setup's lock by the same | `GameFlow.stillToWin` | `CampaignLockTest` |
| M11i* the setup's lock for the player who flew last | `GameFlow.stillToWin` | `CampaignLockTest` |
| M11b* any profile seated judged by the first profile's progress | `GameFlow.progressPlayer` | `CampaignLockTest` |
| M11a* a win kept for the player without a profile, whoever flew | `GameFlow.keepProgress` | `CampaignLockTest` |
| M11g* a mission opened by several waits for the last of them only | `Progress.stillToWin` | `CampaignLockTest` |
| M11d* the results offer the first mission a win opened only | `GameFlow.afterResults` | `CampaignLockTest` |
| M11s a win kept in memory and not saved | `Progress.win` | `CampaignLockTest` |
| M11f any player's win counts for every player | `Progress.find` | `CampaignLockTest` |
| K16a (audit) the doors left off the map | `MapView.build` | `GoalKindsTest`, the three of `MapKindsTest` |
| K16b (audit) an orbit round a fixed point drawn round (0, 0) | `MapView.build` | the three of `MapKindsTest`, `ShippedGoalsOnScreenTest` (Kometen) |
| K16c (audit) only the first owner of a pane ringed | `MapView.build` | `MapKindsTest` (the shared pane) |
| Q16a* an orbit round another body drawn round where the level file has that body | `MapView.build` | the three of `MapKindsTest` |
| Q16d* a door drawn whole however far it is out | `MapView.build` | `GoalKindsTest`, the three of `MapKindsTest` |
| Q16e* the pads left off the map | `MapView.build` | `GoalKindsTest`, `MapKindsTest`, `ShippedGoalsOnScreenTest` |
| Q16f* in a pane two share, only the first player's key shows the map | `GameView.pane` | `MapKindsTest` (the shared pane) |
| Q16h* the computer's ship one of the pane's own, and ringed | `GameView.panes`, the pane's owners | `MapKindsTest` (against the computer) |
| Q16s* a still body given a circle of its own | `MapView.build` | every test that reads a map |
| Q16w* the map fitted by the pane's width alone | `MapView.build` | `GoalKindsTest`, `MapKindsTest`, `ShippedGoalsOnScreenTest` |
| Q16g the goals left off the map | `MapView.build` | `GoalKindsTest`, `ShippedGoalsOnScreenTest` |
| Q16r an orbit drawn at half its radius | `MapView.build` | `GoalKindsTest`, the three of `MapKindsTest`, `ShippedGoalsOnScreenTest` |

**Requirements.** FX_R10.07, FX_R10.11 and FX_R16.08 are `klar` again: each clause is asserted over each kind above. **Not shown by a test**, and for the gate's human check as the audit lists it: how the typing sounds and whether the board's pace reads well; whether the campaign's list and the lock's words are understood in the window; whether the map is understood. No image was looked at or changed for this.

## Addendum 2026-12-04: the fourth audit, a text shown again and several cargo (FX_R10.07, FX_R10.08, FX_R11.12, FX_R13.01)

The fourth requirements audit at the W7 gate (`docs/waves/W7/krav-runda-4.md`) found two clauses beside the kinds the third audit's tests covered, and FX_R10.07 and FX_R10.08 were set to `pågår` for them: a text shown again on the display was not held to be typed again (its D1, fault B4d), and a goal to deliver several cargo was not held to mark each (its D2, fault G4b). Its notes 5 and 6 named two claims that were true by reading but held by no test. **No production code changed:** the game did what each clause and claim says; what was missing was in the tests.

### FX_R10.07: a text shown again is a new showing

A shipped mission shows the same text again when the same thing happens again: Krökta skott's `störd` on each jamming zone, its `igen` after each loss, and the like in Rivningen and Kometen. Each showing is typed out again from its first character, each character heard.

- `CampaignKit`'s five missions show their second text a second time, at 3 s, after it has stood whole for a while; a mission now lasts 4.5 s.
- `CampaignKit.flyToTheResults` asserts that the second text stands whole in silence until then, and that the showing again is typed out from its first character with a sound for each character (`assertTypedOut`). `MissionBoardTest` and `CampaignLockTest` fly every mission through it, won and lost, on every way in.

### FX_R10.08: each cargo of a goal to deliver

- `GoalKindsTest`'s level has a second cargo, `lådan-2`, and its goal `lämna` names both.
- The screen is read against `GoalPicture`'s table after each event, as before: each cargo is ringed where it lies, dotted on the radar and ringed on the map, and the zone to leave them at with them.
- It asserts besides that the goal's places are the two cargo and the zone, and that its line counts `(0/2)`.

**Bärgning is not added to `ShippedGoalsOnScreenTest`**, for two reasons:

- Its optional goal `oskadda` protects the same three capsules and stays pending through the scripted win. Its rings fall on the same places, and the readers compare places as sets, so a fault in the delivery goal's marks would not show there.
- Another builder is changing Bärgning's mission file.

### FX_R11.12: every problem with the mission's start leaves the start point judged (the audit's note 5)

`CheckOfModesAndGoalsTest.aStartPointInAWallOrABodyOrPulledTooHardIsAnErrorInALevelForEveryMode` has two more cases beside the unknown ship class:

- A mission that starts the Fighter with nine bombs, where four fit. The check lists `mission: start: bomb: 9 rounds, but 0 to 4 fit`, and then judges the start point in a wall, in a body and pulled too hard.
- A mission that starts the Fighter with a brake, judged with a Fighter whose file has none. The game's Fighter carries a brake, so with the shipped data this cannot happen; the test makes the play data. The check lists `the class fighter cannot carry the brake` and judges the start point as above.

### FX_R13.01: what `0078` says of the results' count (the audit's note 6)

- `MissionGameTest.theResultsTableOfAMissionStopsItsTopSpeedAtTheMissionsEndThoughTheShipFliesOnFaster`. The engine is held through the two seconds between the win and the results, so the ship goes faster after the end than at it (about 140 e/s at the end, over 400 at the results).
  - The table's top speed is the ship's speed at the frame the mission ended in, or the frame before it.
  - It is not the speed the ship reaches after the end.
- `DuelSessionTest.aDuelThatIsOverGoesOnCountingFlightTimeFuelAndTopSpeedUntilItsResultsUnlikeAMission`. A duel of one life each is shot to its end, and the winner flies on with its engine for the 240 steps (two seconds) the game shows the end before the results.
  - Its flight time is every step, the end's two seconds included.
  - Its fuel and top speed grow after the end.

### Planted

Each fault was planted alone, compiled and run against its module's whole test task (`:client-core:test`, 487 tests; `:editor-core:test --rerun`, 111; or `:session:test --rerun`, 34, with `:client-core:test`), and the file was put back from git after each. The five the audit named passed every test when it planted them. Each item has one or two more of the builder's own (marked *). **All are caught.**

| Fault | Where | Caught by |
|---|---|---|
| B4d (audit) a text shown again while the display holds it is not typed again, and makes no sound | `GameView.update`, the mission's text | `MissionBoardTest`, `CampaignLockTest`: "the second text shown again is typed from its first character, not shown at once" |
| B4e* a text shown again while the display holds it whole is typed again, but in silence | `GameView.update` | `MissionBoardTest`, `CampaignLockTest`: "the second text shown again: a sound for each character so far" |
| G4b (audit) a goal to deliver marks only the first cargo it names | `MissionMarks.of`, deliver | `GoalKindsTest`: "not marked [(1250, 282)]" |
| G4e* a goal to deliver several cargo does not mark the zone to leave them at | `MissionMarks.of`, deliver | `GoalKindsTest`: "not marked [(2500, 1500)]" |
| N4 (audit) only an unknown ship class leaves the start point to be judged alone | `Checks.missionMatches` | `CheckOfModesAndGoalsTest`, the bombs' case |
| N4c* the same for equipment only | `Checks.missionMatches` | `CheckOfModesAndGoalsTest`, the brake's case |
| N4b* of the start's problems only an unknown ship class is listed | `Checks.missionMatches` | `CheckOfModesAndGoalsTest`, the bombs' case |
| R13a (audit) top speed goes on being counted after a mission's end | `MatchStats.stepped` | `MissionGameTest.theResultsTableOfAMissionStopsItsTopSpeed…` (table 429, end 140–143) |
| R13b (audit) the count stops when any match is over, a duel too | `MatchStats.stepped` | `DuelSessionTest.aDuelThatIsOverGoesOnCounting…` (flight 2.28 s, expected 4.28) |
| R13c* top speed stops when any match is over; flight time and fuel go on | `MatchStats.stepped` | `DuelSessionTest.aDuelThatIsOverGoesOnCounting…` |

**Requirements.** FX_R10.07 and FX_R10.08 are `klar` again:
- FX_R10.07: each showing of a text is typed and heard, the first and one again.
- FX_R10.08: a goal to deliver is marked at each cargo it names.

**Not shown by a test:**
- the clauses of FX_R10.07 and FX_R10.08 that the gate's human check judges, as the audit lists them;
- Bärgning's own screen;
- the audit's B4b, the text line left off while the map is held, which no test in `quick` catches (its note 1).

No image was looked at or changed for this.
