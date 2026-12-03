# 0070 Around a mission: stars, campaigns, progress, the board, the map and aerobatics

**Status:** in force. 2026-12-03. Wave W7, part A: what a player meets around a mission. Written in English at the customer's request. This note grows with the part: each section below came with the commit that built it.

Changes so far: the mission format 1 gets the fields `stars`, `summaryWon` and `summaryLost` (`MissionDef.Star`, `MissionDef.MOST_STARS`); `sim.api` `MissionStatus` gets `fuel`, `damage` and `stars`.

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

## Consequences

- **What the tests show** (`format`: `MissionFormatTest`; `sim`: `MissionStarsTest`; `client-core`: `MissionGameTest`):
  - the format reads one to three stars and none, refuses a fourth, a star asking less than the one before it by any of the three limits, and a negative limit; it reads the two summaries and refuses a mission without one;
  - a mission won within every limit earns three stars; each of time, fuel and damage holds back the stars it limits; a lost mission and a mission without stars earn none; the fuel is what the engine burnt and the damage what the shield and hull lost;
  - the results of a won mission show its stars and the time, fuel and damage.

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
