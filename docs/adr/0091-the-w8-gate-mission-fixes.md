# 0091 The W8 gate's mission fixes

**Status:** in force. 2026-12-10. Wave W8, the gate's fix round. Answers the level and mission review of the W8 gate (`gate8/reports/banor.md`, reviewed at `46a4392`): its defects D1 to D4 and D6, and its notes N3 to N5 and N7. Adds to `0077` (W7's mission review), `0084` (the mother ship) and `0086` (missions for several players). No `api` package and no file format changes. One rule of the simulation changes (`sim.internal.Mission`, below), and otherwise mission files, level files and tests. Written in English at the customer's request; the game's texts stay Swedish. Corrected by the addendum of 2026-12-10 below (what `ShippedLevelsTest` reads). The rule of D1 is completed by `0097`: a goal to collect fails when the loads lost leave too few pickups for it.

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
| Plan B: hangar, bow, generator, then `babord3` and the core from port | `theTurretAndTheEngineAreNotKnockedOutForThePlayerByBlowingUpTheCoreFirst` | **won** at 81.8 s with three stars (the reviewer: 81.8 s) | lost at 81.8 s, told `för tidigt` (81.1 s on the final files, without the planet, D4) |
| Plan A: hangar, bow, generator, the engine and the core from astern; the turret skipped | (flown with the probe, not kept as a test: the same event ends it) | **won** at 107.3 s with one star (107.3 s) | lost at 107.3 s, told `för tidigt` |
| The script | `belagringenIsWonFromTheMenuPartByPart` | won at 94.7 s with three stars | the same (93.0 s on the final files) |

### D3 Belägringen: the text after the engine names the core's open side

`motor` said "Kärnan ligger öppen bakom generatorn: skjut den framifrån". From ahead the armour `pansar` (hull 500) and the hull sections cover the core; from astern the engine's gap is open. It now says "Kärnan ligger öppen bakifrån, i luckan där motorn satt: skjut den därifrån." `Siege`'s comment, which said "the core from ahead" while its code fired from astern, is corrected.

**The test** (`theTextAfterTheEngineSendsThePlayerToTheSideTheCoreIsOpenFrom`) reads the side the text names ("bakifrån" or "framifrån") and flies a pilot that does what the texts say: hangar, bow and generator from ahead, the turret from above and astern, the engine from astern, and the core from the side named. It asks that the mission is won and the core goes within 20 s of the engine.
- **Before:** the core from ahead went 58.5 s after the engine (86.9 → 145.4 s), won with one star (the reviewer: 58.4 s).
- **After:** 7.8 s after it (86.9 → 94.7 s), won with three stars. On the final files, without the planet (D4): 7.7 s (85.3 → 93.0 s), where the core from ahead takes 46.8 s.

### D4 Belägringen: its gravity's role corrected to none, and the planet taken away

**What was wrong.** The level's role was `shelter`; its description and the briefing said that no turret fires through the planet Skyddet. The planet's surface lay 998 e from the nearest turret's track, and the turrets reach 450 e (450 e/s for a second): no ship within their reach ever had the planet between itself and them.

**Which, and why: the words, and the planet with them.** A shelter from the turrets cannot be built with this planet. Its diameter, 440 e, is nearly the turrets' reach, so a ship on its far side is out of reach whatever the planet shelters it from; a body small enough would have to stand beside the mother ship's path, where its parts must keep clear of it (`MotherShips.fits`), and whether that plays well is for a flight by a person. Nor is it a shelter from the launched fighters, as the reviewer thought it might be. Flown with a probe for 120 s: a ship landed on the planet's far side was never approached and took no damage, but neither did a ship held still in open space at the same distance from the path (x 1 800); a ship landed on the side toward the path was hunted down and lost three times from 90.7 s. The distance from the mother ship, whose hangar launches while it sees a ship within 2 000 e, is what protects, not the planet. Its pull reached the script's stand for the turret only at the edge of its range: without the planet the scripted run is 93.0 s, 1.7 s sooner, with the same damage and three stars.

So the planet shelters from nothing the mission has, and a stated role nobody needs is a defect (W7's B4). The planet is taken out of `levels/belagringen.json`, the role is `none`, and the description says so: "Gravitationen spelar ingen roll här: ingen kropp drar, och moderskeppets egen dragning är svag och når bara 700 e ut." The briefing's sentence on the planet is gone.

**The test** (`BelagringenTest.theLevelCallsItsGravityAShelterOnlyIfABodyStandsWithinTheTurretsReachOfTheirTrack`) works out from the files each turret's track along the mother ship's path (the carrier's parts, the path, the turret's weapon), and how near each body's surface comes to it. A body within the turrets' reach must stand there exactly when the level's role is `shelter` and when the briefing and the description say "ett skydd".
- **Before:** the nearest body's surface was 998 e from a turret's track, and the level and the briefing called it a shelter: failed.
- **After:** no body; the role is `none`; nothing promises a shelter. `ShippedLevelsTest` asks that nothing pulls on a level whose role is none.

### D6 Snålskjuts: a ship out of the pull just under the lane's speed may still top up

**What was wrong.** `sakta`, told when a ship leaves the giant's pull below 450, said "Här ute ger motorn inte mer än 450, och fyrleden kräver minst det. Försöket är över." and started the six-second timer that ends the try. But out of the pull the engine brings a ship to the soft cap, 450, and the lane takes 450: the reviewer's flight M4 (the burn from 14.5 to 35.5 s, 0.1 or 0.3 of the allowance kept back and burnt along the flight once out of the pull) came out at 401 to 449.8 in eleven tries of twelve, nine of them then reached 450.00 within the allowance and were told `runt` ("… räcker den") 0.1 to 0.6 s after `sakta`, and all eleven were ended six seconds after `sakta`.

**A second thing found on the way: 450 is a knife's edge.** The engine stops at the soft cap, and a ship topped up with its nose not quite along its flight comes out at 449.98 or 450.00. The display writes the speed in whole numbers ("Fart 450" from 449.5), while the lane, the speed triggers and `runt` asked for 450.00. In the first run of the test after the text was mended, ships topped up to 450.0 by the display were told `sakta` a second time on crossing from one zone of open space to the other, or came into the lane "too slow" at 449.9.

**What was done** (`missions/snalskjuts.json`):
- **The lane and the triggers take what the display shows as 450:** the goal `leden`'s least speed and the seven speed triggers at 450 (`runt`, `fort` and `ikapp` in each zone of open space, `fort i leden`) are 449.5, the least speed the display writes as 450. The texts keep saying 450, which is what the player sees. This is how `0077` made the fuel meter's "98" the limit.
- **A top-up keeps the try going:** `sakta` also sets a flag `för sakta`; new events `ikapp i norr` and `ikapp i söder` (the speed trigger in each zone of open space, with that flag set) clear it and `över`; and the event `slut`, which ends the try when the timer runs out, now needs `över` set. The format cannot stop a timer (a timer's seconds must be above 0), so the timer runs out and finds the try going on. Falling back toward the giant, or coming into the lane too slow, sets `över` and the timer anew, as before.
- **The words:** `sakta` now says "Ute ur Jättens drag i under 450. Gasa i färdriktningen om bränslet räcker: här ute når motorn 450. Annars är försöket över." The briefing says a try is over when the ship leaves the pull below 450 "och når inte 450 på det bränsle som är kvar".

**The test** (`SnalskjutsTest.aTryOutOfThePullJustUnderTheLanesSpeedThatTopsUpToItIsNotEndedForBeingSlow`) flies M4 with the reviewer's pilot (copied into `burnFrom`, which now can keep some of the allowance back and top up), judges each try as `0077`'s table of burn times does (won, or ended before the clock with its reason standing on the board for five seconds, and `runt` never told below the lane's speed), and asks that no try that reached the lane's speed out of the pull within the allowance is ended by `sakta`. It also reads `sakta`'s words.

| Burn from, kept back | Before (the reviewer's M4) | After (the same pilot) |
|---|---|---|
| 14.5 s, 0.1 | `sakta`, `runt`; lost at 36.3 s | `sakta`, `runt`; then out of open space and back into it below 450, `sakta` again; `tillbaka` at 39.6 s, lost at 45.6 s |
| 14.5 s, 0.3 | reached 448.5 only; `sakta`, lost at 37.9 s | the same |
| 15.0 s, 0.1 | `sakta`, `runt`; lost at 36.6 s | `sakta`, `runt`; `tillbaka` at 41.0 s, lost at 47.0 s |
| 15.0 s, 0.3 | `sakta`, `runt`; lost at 38.1 s | **won** at 49.9 s |
| 15.5 s, 0.1 | `sakta`, `runt`; lost at 36.8 s | out at 449.82, `runt` at once; `tillbaka` at 44.2 s, lost at 50.2 s |
| 15.5 s, 0.3 | `sakta`, `runt`; lost at 38.2 s | **won** at 47.9 s |
| 34.0 s, 0.1 | `runt`, `tillbaka`; lost at 60.3 s | the same |
| 34.0 s, 0.3 | `sakta`, `runt`; lost at 48.5 s | `sakta`, `runt`, `tillbaka`; lost at 60.9 s |
| 34.5 s, 0.1 and 0.3 | `sakta`, `runt`; lost at 48.3 and 48.9 s | `sakta`, `runt`, `tillbaka`; lost at 60.7 and 61.2 s |
| 35.5 s, 0.1 | `sakta`, `runt`; lost at 49.1 s | `sakta`, `runt`, `tillbaka`; lost at 61.6 s |
| 35.5 s, 0.3 | reached 447.9 only; `sakta`, lost at 49.7 s | the same |

So of the nine that topped up, two now win, and seven fly on and are ended when they fall back toward the giant, told why: their paths did not lead into the lane, which the reviewer had not flown. The reviewer's M3 (the burn from 7.5 to 41.5 s, 0.1 kept back and no top-up), replayed with its probe: 14 won, 16 told `sakta`, 3 told `tillbaka`, one struck the giant, as before but for the burn from 15.5 s, which comes out at 449.82: it is now told `runt` at once and `tillbaka` when it falls back (lost at 50.2 s), where it was told `sakta`. The burn from 30.5 s still waits for the clock (the reviewer's N1, which this does not touch). The scripted run is unchanged: 34.3 s, 2.40 fuel, three stars.

### N3, N4 and N5: the team levels' descriptions say what their files hold

Texts only; no object, body, base or zone was moved. Each sentence the reviewer found untrue was rewritten to what the file holds, and Vågskålen's role field was set to what its description and its file say.

| Level | Said | Now says | Why |
|---|---|---|---|
| Månkarusellen (obstacle) | "kristallerna ligger där planeten drar" | "Baserna och de flesta kristallerna ligger utanför dragen; bara de fyra närmast planeten känner den, och svagt." | Four crystals of ten lie within a pull (the reviewer: 1.3 to 3.0 e/s²); six, and both bases, lie in none (N3) |
| Brunnarna (obstacle) | "Två brunnar i en grotta …, med lagens baser högt uppe vid väggarna" | "En grotta där allt faller nedåt, med två tak som hänger mitt i den och lagens baser vid väggarna, under halva höjden." | The file has two hanging slabs, and the team bases stand at y 900 of 2 400 (N5). The level keeps its name |
| Dubbelstjärnan (sling) | "den som bär flaggan eller drar bollen hem tar fart runt en planet" | "på den raka vägen mellan baserna drar de bara svagt, men den som bär flaggan eller drar bollen kan ta fart runt en av dem" | The straight way between the bases feels at most 5.5 e/s²: the sling is a choice (N5) |
| Fyrklövern (shelter) | "Gravitationen är ett skydd och en slunga: … där ett skepp står stilla men knuffas ut av minsta stöt, och runt planeterna slungar man sig mot målen" | "Gravitationen är ett skydd: planeterna står mellan lagen. … där dragen är så svaga att ett skepp håller sig kvar med en lätt hand på gasen, och runt planeterna kan man ta fart mot målen" | The saddle's zone pulls 0.3 to 2.9 e/s² (N5), and a description names one role (N4's point) |
| Vågskålen (**sling → obstacle**) | "Gravitationen är både hinder och resurs: … måste runt planeten eller slunga sig förbi den" | "En tung planet mitt emellan lagens baser, på den raka vägen mellan dem. Gravitationen är ett hinder: den som vill över till andra sidan måste runt planeten, …" | The file's role and the description named three roles between them (N4). What the file holds is a planet on the straight way between the bases and a zone where a ship standing still falls: an obstacle. Its slinging is no more than any planet's |

**The tests:**
- `ShippedLevelsTest.everyLevelsDescriptionNamesNoRoleForItsGravityButTheOneItsFileGives` (all 29 shipped levels): a description uses no other role's word than its own; "ingen" is a common word and is not asked. **Before:** Vågskålen (sling) said "hinder" and "resurs", Fyrklövern (shelter) "slunga". **After:** none.
- `TeamLevelsTest.eachTeamLevelsDescriptionSaysOnlyWhatItsFileHolds`: a table of sentences, the old and the new, each with what the file must hold for it to be true, judged when the words are in the description, worked out from the file and a match on it, with the fighter's engine as the measure ("weak" is at most a tenth of it). Every team level must have a sentence judged. **Before:** the four old sentences above were not so. **After:** every sentence judged is so: four crystals of ten within a pull and the bases in none; the team bases below half the height and two walls; at most a tenth of the engine on the straight way between Dubbelstjärnan's bases and in Fyrklövern's saddle; Vågskålen's planet across the straight way, and more than a tenth of the engine everywhere in its zone.

Not judged by a test: Fyrklövern's "planeterna står mellan lagen" (their start points lie west and east of all four planets) and the reviewer's other remarks on these levels (N2, the ball on a planet; Vågskålen's surface trapping a loaded heavy ship, computed only), which ask for more than words.

## What was not done, and why

- **D5** (Boll on Brunnarna) is the bots builder's.
- **W7's D4** (Bärgning's rammed capsules) stays as the W7 gate left it: watched, a question for the customer (`0077`, question 20).
- **Snålskjuts' `leden`** ("In i fyrleden i under 450: för sakta. Försöket är över.") is the same kind of text as `sakta` was: the lane takes a ship that reaches its speed anywhere inside it, so one that comes in slow with fuel left could still top up there. No flight of the reviewer's or mine did that, and the text was not changed without one.
- **Snålskjuts' N1** (the burn from 30.5 s waits 46 s for the clock) is the wide loop `0077` names; not touched.

## Consequences

- **The rule of D1 touches `sim.internal.Mission`** (a pickup's state "lost with its ship", what the trigger `lost` counts as needed). No `api` type changes; `granssnitt.md`'s row of `MatchSetup` says it. Only Samlaren among the shipped missions has pickups, so no other shipped mission plays differently. No reference sum moved: `DeterminismTest`, `MatchDeterminismTest` and `flight.replay` are no missions and pass unchanged. The flight lab was not run: it has no mission, and nothing of the physics changed.
- **Tests added:** `sim`: one (`MissionPlayersTest`); `client-core`: four in the new `SamlarenTogetherTest`, three in `BelagringenTest`, one in `SnalskjutsTest`, one in `ShippedLevelsTest`, one in `TeamLevelsTest`. `MissionRun.together` gained a look at each frame, and its result the mission's time and each player's lives; `Siege` can follow a test's plan of parts and sides. `./gradlew cleanTest cleanTimedTest quick --no-build-cache` on the final files: 65 s, at a load average of 20 to 42 from other builders' work. By their classes' own times in that run, `BelagringenTest` takes 33.7 s (five tests, each a flight of up to 145 s of the mission; `0087` measured it at 15.9 s with two), `SamlarenTogetherTest` 14.3 s, `SnalskjutsTest` 5.5 s, and the rest about a second each. The classes run side by side, so `BelagringenTest` is now among the longest and bounds `client-core`'s share of `quick`.
- **The mission scripts' runs, on the final files:** Samlaren 40.8 s, 8.47 fuel, three stars; Belägringen 93.0 s, 29 damage, three stars; Snålskjuts 34.3 s, 2.40 fuel, three stars. Each keeps more than a quarter to spare on its third star's limits (`ShippedMissionsTest`).
- **The slow chaos run** (`./gradlew :client-core:slowTest --tests '*ShippedMissionChaosTest*'`, 421 s at a load average of 34 to 66) passes on the final files. From the report (`client-core/build/chaos/uppdrag.md`): after 60 s of chaos, Samlaren was over in 15 runs of 100 (all by `lasten förlorad`), and the script won 83 of the 85 it was handed (2 lost by `lasten förlorad`); Belägringen was over in 64 (all on lives), and the script won 24 of 36 (7 lost on lives, 5 at the station), none ended by `kärnan för tidigt`; Snålskjuts was over in all 100 on the fuel goal, as before. After 5 s, the script won every mission but Snålskjuts (1 of 17, the rest on lives and `slut`), Tjuven (22 of 35), Budet (30 of 37), Krökta skott (39 of 40) and Samlaren (39 of 40, one lost by `lasten förlorad`). No run was failed for a ship held down.
- **Images:** no reference image changes. Kristallringen's start points moved, so the probe image `game-mission-together.png` (Samlaren flown by two, not a reference) will show the ships 350 e farther west. Nothing was rendered here.
- **Merging:** besides the mission and level files and their tests, this touches `Mission.java` in `sim` and `MissionRun.java`, `Siege.java` and the shipped-level tests in `client-core`. The team levels' fuel and pads are untouched; five of their descriptions and Vågskålen's role changed.

## Questions for the customer

1. **Samlaren together: a loaded ship lost ends the mission for every player**, as it does for a lone player. Or shall a loaded ship's crystals go back to the ring and the ship lose only its life, which would be gentler for two to four beginners? The second would be another rule of the simulation, or a mission format that can put a pickup back.

2. **Belägringen without its planet.** The planet Skyddet sheltered from nothing and is gone, and the level's gravity has no role. Shall the level get a body whose role is real, for example one the mother ship's path passes close by, so that a ship in its lee is hidden from a turret within reach? That needs flights by a person.

## What only a person can judge

Whether a player who reads `sakta` tops up in time, within the six seconds; whether two to four people find Samlaren fair when one of them can end it for all by diving with a load; whether a player who blows up Belägringen's core too early understands `för tidigt` beside a list of goals that shows the turret and the engine ticked; whether Belägringen looks the poorer without its planet; whether the new texts and descriptions are read and understood, and whether they match the levels as a person sees them (no image was looked at here).

## Addendum, 2026-12-10: what `ShippedLevelsTest` reads (the requirements audit, round 2, D2)

**What was wrong.** Under "N3, N4 and N5" this note says that `ShippedLevelsTest.everyLevelsDescriptionNamesNoRoleForItsGravityButTheOneItsFileGives` covers "all 29 shipped levels", and under D4 that `ShippedLevelsTest` asks that nothing pulls on a level whose role is none. Both tests read the 16 levels of `GameData.LEVELS` only. No mission level was read, Belägringen among them: the auditor changed its role to `sling` (K17) and added "en slunga" to Kristallringen's description (K18), and both passed every test of `client-core`.

**What the tests read now.** Both of `ShippedLevelsTest`'s FX_R01.08 tests read 28 levels: the 16 of `GameData.LEVELS` and the 12 that the missions of the game's campaigns name. The 29th file under `assets/levels`, `flyglabb.json`, is the flight lab's (`LabSession.LEVEL_FILE`), not a level to play, and is left out. The test asks that these 28 and the lab's are every file under `assets/levels`, so a level added later is read or the test fails.

**What they found, and what was changed.**
- Kometbanan, Kristallringen, Skuggsidan and Spärren have the role `resource`; their descriptions said "Gravitationen är verktyget", which names no role of FX_R01.08's list. They now say "Gravitationen är resursen, ett verktyg: …", the rest unchanged. These descriptions are not shown in the game: a mission's setup shows its briefing (`GameFlow.setupLines`), and the reference images that open a mission in the editor open Övningen and Belägringen, whose descriptions are unchanged.
- The test's word for an obstacle is now "hinder" or its definite form "hindret". Budvägen, Blyklotet and Härden say "Gravitationen är hindret", which is the role's word.
- The test's rule for a sling now accepts a body in orbit as well as one with a sling bonus. Månporten, Slungan's level, has the role `sling` and no sling bonus; its moon goes round the planet and lends a ship passing behind it its speed, as its description says. Whether that is the sling FX_R01.08 means is the reading of this note, not a ruling.
- No mission level's role changed.

**Faults planted again.** K17 (Belägringen's role `sling`): caught by `everyLevelSaysWhatGravityIsForAndIsBuiltForIt` ("Belägringen says in its description that gravity is slung"). K18 ("en slunga" in Kristallringen's description): caught by `everyLevelsDescriptionNamesNoRoleForItsGravityButTheOneItsFileGives`.

**Not covered.** The flight lab's level (role `resource`, and its description names no role). Whether a person reading "resursen, ett verktyg" understands it is for the play test.

## Addendum, 2026-12-10: the gate's architecture review, round 2

The architecture review of the gate, round 2 (`gate8/reports/arkitektur-runda-2.md`, on `8d1a7ce`, note N4), found that the rule of D1 above changes what a mission file means, and that `MissionDef`, where a mission's author looks, did not say so. The format and its version are unchanged; only the Javadoc of `format.api.MissionDef` changes:

- `Trigger.LOST`: an object is lost, the one named or, with no object named, any the mission needs. A pickup a player's ship holds and has not brought home is lost with that ship when it is destroyed, and only what that ship holds; a goal to collect makes every pickup of the level one the mission needs (`Mission.loseLoad` and the needed objects, `sim.internal.Mission`).
- `Condition.HAS`: a pickup lost with the ship that held it, destroyed before it brought the pickup home, is held no more and never comes back.

`docs/arkitektur/granssnitt.md` already said this (the `MatchSetup` row); it is not changed for this.

## Addendum, 2026-12-11: Belägringen gets a body whose role is real

D4 above took the planet Skyddet away and left Belägringen's gravity without a role, and the note asked the customer (question 2). The customer answered on 2026-12-11 (recorded word for word in `0107`). The question: "Belägringen (the mother-ship mission) lost its planet in W8 because the planet sheltered nothing; the level's gravity now has no role, the only shipped level like that. Should it get a body with a real role?" The answer: "Yes, add a body (Recommended)", whose option read "E.g. a moon the mother ship's path bends round, used to shelter or sling; I design it, the levels reviewer checks it." What D4 says of Skyddet stands; the level is now as below.

### The moon Klippan, a shelter

- **The body** (`levels/belagringen.json`): the moon Klippan at (2 600, 1 708), radius 100, surface gravity 50, falloff 2, range 600, no sling bonus. Its centre is 292 e south of Härskaren's path (y 2 000, unchanged), on the mother ship's starboard side. Its surface is 110 e from the track of the starboard turrets (82 e out from the path) and 100 e from the nearest part of the mother ship as it passes, so the mother ship never has to stop for it (`MotherShips.fits`).
- **The role is `shelter`** (FX_R01.08). A turret fires only with no wall or body between it and its target, and its shots stop at a body (`Turrets`, `Combat`). Klippan is small enough and near enough that a ship on its south side, landed in its lee, is within the starboard turrets' 450 e as Härskaren goes by and is hidden from them by the moon. The port turrets do not see that side (their fields of view). Its weak pull holds a landed ship there.
- **The texts** (Swedish, as every mission's): the level's description says "Gravitationen är ett skydd: Klippan står så nära Härskarens väg att ett skepp på dess södra sida är inom styrbordstornens räckhåll men skyms av månen, och ett torn skjuter inte genom en kropp. Månens svaga drag håller ett landat skepp kvar där." The briefing adds, after the turrets' reach: "Månen Klippan, som Härskaren går tätt förbi, är ett skydd: landa på dess södra sida, så skyms du för tornen fast de är nära." The text told when the player's ship is lost (`igen`) now reads "Håll dig utom tornens räckhåll, 450 e, eller i lä bakom Klippan, och skjut jaktskeppen först."

**Why a straight path and not a bend.** The customer's option named a moon the path bends round. I tried that first, with probes that played the mission's script and a pilot that hid behind the moon (scratch code, not in the repository):

| Variant | The script (bare match) | The lee |
|---|---|---|
| No moon, as before | won, 93.0 s, damage 29.4, 3 stars | — |
| Path bent 200 e south round a moon north of it at x 2 600 | won, 108.1 s, damage 134, **2 stars** | landed; 101 turret damage over the whole flight, not split by place |
| Bent round a moon north of it at x 1 700 / 1 900 | won, 99.9 s / 109.5 s, damage 104 / 87, **2 stars** | 0 turret damage landed |
| Bent 120 e north round a moon south of it at x 2 600 / 3 000 | won, 107.2 s / 103.5 s, damage 30.5 / 29.6, 3 stars | 0 landed; 439 / 412 at the same spot without the moon |
| Straight, a moon north of the path at x 1 700 | won, 100.3 s, damage 44.7, 3 stars | 0 landed, 9 s within reach |
| **Straight, a moon south of the path at x 2 600 (chosen)** | **won, 89.5 s, damage 0, 3 stars** | **0 landed, 51 s within reach; 439 at the same spot without the moon** |

A bend turns the mother ship while the script, and a person, is firing at it from a stand that turns with it; every bend tried cost the script time and damage, and the mission's own check (`ShippedMissionsTest`: the run takes at most 1/1.25 of the third star's 140 s and half of its 60 damage) failed for all but one, which kept 0.4 damage of margin. A moon north of the path lies where the script fights the port turret, the second goal. The chosen moon stands south, beside a straight path, where the script passes only on its way. The shelter is the same either way: a ship landed in the lee is never fired at. Whether the bend the customer named would play better for a person is the play test's question; it is a change of the path's points, and the tests below would judge it.

**The test** (`BelagringenTest.aShipLandedInTheLeeOfTheMoonIsWithinTheTurretsReachAndNotFiredAtWhereInTheOpenItIs`, FX_R01.08): a pilot takes out the hangar first, so that no fighter hunts it, then lands on Klippan's side away from the path and stays while Härskaren goes by. It landed at 36.3 s at (2 600, 1 602); a standing turret was within its reach for 51.2 s (summed over the turrets), and the turrets' fire took nothing from it there. The same pilot hovering at the same place on the level with the moon taken out (the file changed in the test) was within reach for 14.5 s, and the fire took 439 there. It was run before the moon was added and failed (no body).

`theLevelCallsItsGravityAShelterOnlyIfABodyStandsWithinTheTurretsReachOfTheirTrack` (D4's test) now finds a body whose surface is 110 e from a turret's track, and asks that the role is `shelter` and that the briefing and the description say "ett skydd": they do. `ShippedLevelsTest`'s FX_R01.08 checks read the level: it says "skydd", names no other role, and something pulls. `ShippedMissionsTest` opens it in the editor with no problem and saves it back byte for byte.

**The script** (`Siege`, unchanged) wins with three stars: in a bare match at 89.5 s with no damage (93.0 s and 29.4 before), from the menu at 98.5 s with damage 15 (94.5 s and 14.6 at the gate). Every other test of `BelagringenTest` passes as it stands: the core blown up first still loses (`för tidigt`), the text after the engine still sends the player astern, the engine before the turret still sends the player to the turret.

**Faults planted**, one at a time, each caught and taken out again:
- the moon moved 608 e farther south, to y 1 100: the lee test ("within the turrets' reach": 0.0 s) and D4's test (the surface 718 e from the track, but the role is `shelter`);
- turrets that fire through bodies and shots that pass through them (`Turrets.clear` and `Combat`'s shots blind to bodies): the lee test (the fire took 275 there).

**A reference image moves.** `editor-mother.png` (`GameRenderTest.theEditorDrawsAMotherShipWhereTheLevelPlacesItWithItsPanel`) opens this level in the editor and now shows the moon on the canvas, on the small map and in the list of objects. It is replaced in a `golden` commit of its own after the image review.

**What only a person can judge.** Whether a player sees Klippan as a place to hide and uses it; whether a shelter on the starboard side, while the goals ask for the port turret and the engine astern, is any use in play, or only a rest; whether the bend the customer named would be better; and how the moon looks beside the mother ship.

**The slow chaos run** (`./gradlew :client-core:slowTest --tests '*ShippedMissionChaosTest*'`, alone under `nice`, 5 min 11 s, on `45d320b8`) passes: no mission locked. Belägringen: after 60 s of chaos, 68 of 100 runs were over during the chaos (all on lives), and the script won 17 of the 32 it was handed (8 lost on lives, 7 at the station); before the moon the same run gave 64 over and 24 of 36 won (7 on lives, 5 at the station). After 5 s of chaos the script won all 40, as before.

## Addendum, 2026-12-11, later: Klippan's texts say where the lee is (the W9 gate's levels review, round 2, N4)

The levels review's second round (`scratchpad/w9-reports/banor-grind-runda-2.md`, on `w9` at `83bd8af0`, not in the repository) flew lee pilots landed round the moon's far side. Landed due south, 30° east of south and 60° east of south, the turrets took nothing. Landed 30° west of south they took 43, and 60° west of south 278. The texts said "landa på dess södra sida" (land on its south side), which promises the south-west face too.

**What was done.** The two texts now name the part of the moon the measurements show to shelter, and no more:
- the briefing: "landa rakt söder eller sydost om den, så skyms du för tornen fast de är nära";
- the level's description: "ett skepp landat rakt söder eller sydost om den är inom styrbordstornens räckhåll men skyms av månen".

"Sydost" (45° east of south) lies inside what the reviewer measured as safe (up to 60° east of south), so the text is true with a margin. The text after a lost ship ("eller i lä bakom Klippan") names no side and is unchanged. The moon, the level and the mission's rules are unchanged.

**Test.** `BelagringenTest.aShipLandedInTheLeeOfTheMoon…` now also lands 45° east of the far side, south-east of the moon at (2 676, 1 634). A turret was within reach there for 63.1 s summed over the turrets, and its fire took 0. Due south, as before: 51.2 s, 0. The test also asks that the briefing and the level's description say "rakt söder eller sydost om", and not "södra sida". It was run before the texts changed: the landing south-east passed and the text check failed.

**What only a person can judge.** Whether a player finds that part of the moon and lands there, and whether the lee is any use while the goals lie ahead, to port and astern (the review's questions, unchanged).
