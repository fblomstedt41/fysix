# 0091 The W8 gate's mission fixes

**Status:** in force. 2026-12-10. Wave W8, the gate's fix round. Answers the level and mission review of the W8 gate (`gate8/reports/banor.md`, reviewed at `46a4392`): its defects D1 to D4 and D6, and its notes N3 to N5 and N7. Adds to `0077` (W7's mission review), `0084` (the mother ship) and `0086` (missions for several players). No `api` package and no file format changes. One rule of the simulation changes (`sim.internal.Mission`, below), and otherwise mission files, level files and tests. Written in English at the customer's request; the game's texts stay Swedish.

## Context

The reviewer flew the shipped missions with pilots of its own and found that Samlaren, flown by several players, counted what was on board for all of them at once (D1), that Belägringen was won without two of its required goals (D2), that a text and a stated role of Belägringen were wrong (D3, D4), and that Snålskjuts ended tries the engine could still win (D6). Its probes were temporary; their sources and outputs were kept in the session's scratch folder, and the flights below were replayed with them or with tests that copy them.

The method is `0077`'s: **each shortcut or wrong outcome the reviewer flew becomes a permanent test that plays it** through the game's own key mapper and expects the right outcome. It is run and seen to fail on the shipped files before they are changed, and the mission's own script must still win it with three stars (`ShippedMissionsTest`, `ShippedMissionChaosTest`).

Left to others: D5 (Boll on Brunnarna almost goalless with the game's bots) is the bots builder's. W7's D4 (Bärgning's capsules rammed home) stays watched as the W7 gate left it. The team levels' fuel and pads are not touched here: the physics builder handles the empty tank by a rule.

## Decisions

### D1 Samlaren for two to four players: each ship's load is its own (FX_R09.12)

**What was wrong.** Samlaren's rule against W7's shortcut B2 (a ship the giant takes brings its crystals home when it comes back at the base) was a shared counter, `ombord`: taken crystals added to it, any player entering the base set it to nothing, and a player lost while it was above nothing lost the mission. With several players a zone trigger sees the players as one (`0086`), and the counter could not tell whose crystals they were. And three of the four start points lay in 10.6 to 11.0 e/s² of the giant's pull, so a ship nobody flew fell into it in 13.6 s.

**Why not in data.** The mission format has no counter, trigger or condition of one player: every one of them is the players' together (`0086`). No arrangement of events can tell whose ship was lost or whose crystals came home. So the rule moved into the simulation, where the holder of each pickup is already known.

**The rule (`sim.internal.Mission`).** What a player's ship holds and has not brought home is **lost with that ship**, and nothing else is:

- the pickup leaves `MissionStatus.held`, does not count for a goal to collect, does not make the condition `has` hold, and never comes home;
- it is told to the trigger `lost`: by its name, and, with no object named, when a goal to collect counts it (the pickups a goal to collect counts are among the objects the mission needs);
- what another player holds, and what is home, is untouched.

A lone player's Samlaren is played as before: a ship lost with crystals on board loses the mission, an empty one costs a life.

**Samlaren's files.**
- `missions/samlaren.json`: the counter `ombord` and the event `hemma` are gone. `lasten förlorad` is set off by the trigger `lost` with no object, and ends the mission lost; it stands before `slukad`, so that a loaded ship's loss ends the mission before the text for an empty one is told. `slukad` has no condition: a ship whose loss does not end the mission was empty. The briefing's rule ("Ett skepp som jätten tar med kristaller ombord tar uppdraget med sig; ett tomt skepp kostar bara ett liv") is now true of each ship.
- **N7:** `fullt`, told when the players have taken six together, said "Sex kristaller ombord", which two ships of three each are not. It now says "Sex kristaller är tagna. … flyg hem till basen med dem."
- `levels/kristallringen.json`: the four start points stand at x 1 150, y 3 200 to 3 800, in the base and 3 450 e or more from the giant's middle, beyond its range of 3 400: **nothing pulls at a ship that is not flown.** They stood at x 1 300 and 1 500.

**The tests** (`client-core`, `SamlarenTogetherTest`, each from the menu with every seat on its own keys; `sim`, `MissionPlayersTest`):

| The reviewer's flight | Test | Before (shipped files) | After |
|---|---|---|---|
| S1: player 2 dives into the giant empty while player 1 carries | `anEmptyTeammateLostCostsItsOwnLifeWhileAnotherCarriesCrystalsAndTheMissionGoesOn` | **lost** at 26.4 s (the reviewer: 22.1 s) | player 2 loses one life; won at 40.8 s (one star: the dive's damage counts) |
| S3: player 2 waits in the base; player 1 brings three home, then dives empty | `aTeammateWaitingInTheBaseLeavesAnotherShipThatBroughtItsCrystalsHomeOneLifeToLoseEmpty` | **lost** at 40.7 s (36.4 s) | player 1 loses one life; won at 85.8 s with one star |
| S2: player 2 steps out of the base and in; player 1 then dives with its crystals | `aShipTheGiantTakesWithCrystalsOnBoardLosesTheMissionWhateverItsTeammateDid` | **won** at 30.2 s with one star (30.2 s) | lost at 30.4 s, player 1 diving with six crystals and two lives left |
| S4: three and four players, the third and fourth seats never touched | `aSeatThatNeverMovesIsNotTakenByTheGiantAndTheOthersWin` | **lost** at 29.2 s with three players (29.2 s; four: 24.0 s), the third seat lost twice | won at 40.8 s with three stars by the two scripted seats, with three players and with four; no idle ship is lost; every start point feels no pull |
| (the rule itself) | `MissionPlayersTest.whatAShipHoldsIsLostWithItAndOnlyItsOwnLoadIsLost` | the crystal stayed held after its ship's loss | an empty teammate's loss loses nothing; the holder's loses the crystal, which is not brought home when the ship comes back in the base |

"Before" for the four flights is the shipped files with the old rule (the rule's change was set aside, the tests run, and the change put back). W7's single-player tests of the rule (`SamlarenTest`) pass unchanged.

**The scripted run** is now 40.8 s and 8.47 fuel (38.8 s and 8.0 before: the start is 350 e farther west), within the third star's 54 s and 12 with more than a quarter to spare.

### D2 Belägringen: the turret and the engine count only while the core stands

**What was wrong.** When the core goes, every part left breaks up and is told as destroyed (`0084`), in the same step. The goals `tornet` and `motorn` (Destroy) were then reached with it, so a pilot who took out the hangar, the bow and the generator, then a hull section and the core from the side, won with three stars and never fired at the turret or the engine.

**What was done, in data** (`missions/belagringen.json`). A counter `utslagna` counts the turret and the engine as each is destroyed (events `tornet utslaget`, `motorn utslagen`, set off by the trigger `destroyed` of each part). An event before them in the file, `kärnan för tidigt`, set off when the core is destroyed while the counter is below two, tells `för tidigt` ("Kärnan gick innan tornet och motorn var utslagna, och tog dem med sig. De skulle slås ut först.") and ends the mission lost. Events are judged in the file's order within a step, so in the step the core takes the turret with it, the count is still below two. The briefing says it ("går kärnan före tornet och motorn tar den dem med sig, och då är uppdraget förlorat"), and so does the summary of a lost mission.

**Why not "the core may be hurt only once they are gone".** That is the mother ship's rule (the shield generator keeps the core whole), and the format has nothing to add a part to it. A rule that parts broken by the core's loss do not count for the player would be a change of `0084`, and the reviewer names it as the customer's question. The data fix gives the same verdict, the mission is not won that way, and tells the player why.

**What remains.** In the step the core goes, the goals `tornet` and `motorn` are still settled as reached, before the event ends the mission: a goal once settled is not changed (`Mission.settle`). The results then show a lost mission whose list of goals has them ticked; the board and the summary say why it was lost.

**The tests** (`BelagringenTest`, the reviewer's pilot as `Siege` with a plan of parts and sides):

| The flight | Test | Before | After |
|---|---|---|---|
| Plan B: hangar, bow, generator, then `babord3` and the core from port | `theTurretAndTheEngineAreNotKnockedOutForThePlayerByBlowingUpTheCoreFirst` | **won** at 81.8 s with three stars (the reviewer: 81.8 s) | lost at 81.8 s, told `för tidigt` |
| Plan A: hangar, bow, generator, the engine and the core from astern; the turret skipped | (flown with the probe, not kept as a test: the same event ends it) | **won** at 107.3 s with one star (107.3 s) | lost at 107.3 s, told `för tidigt` |
| The script | `belagringenIsWonFromTheMenuPartByPart` | won at 94.7 s with three stars | the same |

### D3 Belägringen: the text after the engine names the core's open side

`motor` said "Kärnan ligger öppen bakom generatorn: skjut den framifrån". From ahead the armour `pansar` (hull 500) and the hull sections cover the core; from astern the engine's gap is open. It now says "Kärnan ligger öppen bakifrån, i luckan där motorn satt: skjut den därifrån." `Siege`'s comment, which said "the core from ahead" while its code fired from astern, is corrected.

**The test** (`theTextAfterTheEngineSendsThePlayerToTheSideTheCoreIsOpenFrom`) reads the side the text names ("bakifrån" or "framifrån") and flies a pilot that does what the texts say: hangar, bow and generator from ahead, the turret from above and astern, the engine from astern, and the core from the side named. It asks that the mission is won and the core goes within 20 s of the engine.
- **Before:** the core from ahead went 58.5 s after the engine (86.9 → 145.4 s), won with one star (the reviewer: 58.4 s).
- **After:** 7.8 s after it (86.9 → 94.7 s), won with three stars.

### D4 Belägringen: its gravity's role corrected to none, and the planet taken away

**What was wrong.** The level's role was `shelter`; its description and the briefing said that no turret fires through the planet Skyddet. The planet's surface lay 998 e from the nearest turret's track, and the turrets reach 450 e (450 e/s for a second): no ship within their reach ever had the planet between itself and them.

**Which, and why: the words, and the planet with them.** A shelter from the turrets cannot be built with this planet. Its diameter, 440 e, is nearly the turrets' reach, so a ship on its far side is out of reach whatever the planet shelters it from; a body small enough would have to stand beside the mother ship's path, where its parts must keep clear of it (`MotherShips.fits`), and whether that plays well is for a flight by a person. Nor is it a shelter from the launched fighters, as the reviewer thought it might be. Flown with a probe for 120 s: a ship landed on the planet's far side was never approached and took no damage, but neither did a ship held still in open space at the same distance from the path (x 1 800); a ship landed on the side toward the path was hunted down and lost three times from 90.7 s. The distance from the mother ship, whose hangar launches while it sees a ship within 2 000 e, is what protects, not the planet. Its pull reached the script's stand for the turret only at the edge of its range: without the planet the scripted run is 93.0 s, 1.7 s sooner, with the same damage and three stars.

So the planet shelters from nothing the mission has, and a stated role nobody needs is a defect (W7's B4). The planet is taken out of `levels/belagringen.json`, the role is `none`, and the description says so: "Gravitationen spelar ingen roll här: ingen kropp drar, och moderskeppets egen dragning är svag och når bara 700 e ut." The briefing's sentence on the planet is gone.

**The test** (`BelagringenTest.theLevelCallsItsGravityAShelterOnlyIfABodyStandsWithinTheTurretsReachOfTheirTrack`) works out from the files each turret's track along the mother ship's path (the carrier's parts, the path, the turret's weapon), and how near each body's surface comes to it. A body within the turrets' reach must stand there exactly when the level's role is `shelter` and when the briefing and the description say "ett skydd".
- **Before:** the nearest body's surface was 998 e from a turret's track, and the level and the briefing called it a shelter: failed.
- **After:** no body; the role is `none`; nothing promises a shelter. `ShippedLevelsTest` asks that nothing pulls on a level whose role is none.


## What was not done, and why

- **D5** (Boll on Brunnarna) is the bots builder's.
- **W7's D4** (Bärgning's rammed capsules) stays as the W7 gate left it: watched, a question for the customer (`0077`, question 20).

## Questions for the customer

1. **Samlaren together: a loaded ship lost ends the mission for every player**, as it does for a lone player. Or shall a loaded ship's crystals go back to the ring and the ship lose only its life, which would be gentler for two to four beginners? The second would be another rule of the simulation, or a mission format that can put a pickup back.

2. **Belägringen without its planet.** The planet Skyddet sheltered from nothing and is gone, and the level's gravity has no role. Shall the level get a body whose role is real, for example one the mother ship's path passes close by, so that a ship in its lee is hidden from a turret within reach? That needs flights by a person.

## What only a person can judge

Whether two to four people find Samlaren fair when one of them can end it for all by diving with a load; whether the new texts are read and understood.
