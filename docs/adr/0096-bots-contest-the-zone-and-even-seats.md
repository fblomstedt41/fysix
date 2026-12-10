# 0096 Bots contest the zone, and the team seats are even

**Status:** in force. 2026-12-10, wave W8, the gate's fix round. Answers the telemetry review's round 2 (`gate8/reports/telemetri-runda-2.md`, reviewed at `cf3bc71`): its defects D1 (Håll zonen on Vågskålen locks), D2 (Håll zonen on Månkarusellen: the teams never meet) and D4 (the default team for one person faces the bots that lose). Adds to `0081` (the team modes), `0085` (the free places' named bots), `0088` (`defendEvery`) and `0092` (the bots hold a zone that goes round with a moon; its question 3 and its note N5). Part 1 changes the bots' behaviour only, in `ai` (`TeamTasks`); no rule of the simulation; it widens what the bots' value `defendEvery` means (the Javadoc of `BotsDef.Behaviour`, `format.api`), and no value moves. Part 2 changes a file format: the named opponents' format 2 (`PersonalitiesDef.teamOrder`, `FormatVersion.PERSONALITIES`, `format.api`), with a migration from version 1 and a sample of it, and the seating of the free places in `client-core` (`DuelSetup`, `GameFlow`). Whether bots should contest (`0092`, question 3) and how the seats are dealt are the lead builder's choices, open to the customer (below). Written in English at the customer's request.

## Part 1: bots contest the zone (D1, D2)

### Context

**D1, Vågskålen (checked by the reviewer, the line of fire assumed).** Vågskålen has one zone, a ring of 420–620 e round its central planet (radius 260). A zone with ships of both teams in it scores for nobody (`TeamPlay.hold`). The hold task went to the point of the ring nearest the ship, on its own side, and attacked only a ship within notice (600 e). The teams come from opposite ends, so each sat on its side of the ring, about 1,050–1,079 e apart. In the soak, 10 of 40 two-against-two matches ended 0–0, 8 of them without a death.

**Why nobody fought (verified here, by reading the code and the geometry; no shot traced).** Two ships on the ring across the planet are beyond notice, and the hold task attacks only within notice. They are also beyond the firing range of a medium bot of neutral traits (1,000 × 0.75 = 750 e), though not of the most aggressive (Frej at medium about 1,200 e). And the line between them runs through the planet: two ships 1,079 e apart (the most the reviewer measured as their nearest) at the same distance r from the middle are joined by a line that passes the middle at √(r² − 539.5²), which is less than the planet's radius of 260 e unless r is 598 e or more, within 22 e of the ring's outer edge; the bots hold the ring's middle, 520 e. A shot fired along it would meet the planet. The bot's own check of a line of sight (`Walls.clearLine`) sees walls only, not bodies.

**D2, Månkarusellen (checked by the reviewer).** Each team held the moon zone nearest its spawn. Nothing sent a ship to the other moon. In 40 three-minute matches with no limit, no ship of one team came within 1,530 e of the other team, nobody died, and 30 were drawn.

### Decision

Both rules are in `TeamTasks.holdTask` and the new `TeamTasks.zoneFor`, `contests`, `rivalIn` and `clearOfBodies`.

1. **A shared zone is contested.** A bot inside its zone with a ship of another team in it (its *rival*, the nearest such ship in play) attacks a target within notice, as before, but only when the line to that target passes clear of every body. Otherwise it no longer sits on its own side: its place in the zone is on the rival's side. In a zone held in an orbit (Vågskålen: the pull there is stronger than `orbitPull`) it orbits the way that is shorter to the rival, so two bots on opposite sides go round toward each other. In a zone that goes round with a moon, and in a still zone with a weak pull, it flies to the place on the rival's side as it flew to its own. Once the rival is within notice with a clear line, the existing attack takes over.
2. **A ship of a team of two or more goes to contest the other team's zone.** Of each `defendEvery` ships of a team, by slot, the first holds and the others contest. So with the shipped value 3 a team of two has one of each, and a team of four holds with its first and fourth and contests with its second and third. A contesting ship goes to the nearest zone another team holds alone, when there is one, and otherwise to the nearest zone, as every ship did before. A ship inside a zone its team holds, with no other ship of its team in it, keeps that zone, so a ship that has taken the other team's zone stays there rather than turning home. Once the contesting ship arrives, the zone is shared, and rule 1 applies. On a level of one zone (Vågskålen, Fyrklövern) rule 2 changes nothing: the nearest zone is the only one. A team of one holds its nearest zone, as before: one against one on Månkarusellen is still a race on two moons (below).

**No new number.** Rule 2 uses `defendEvery`, which in Erövra flaggan already says how many ships of a team share one home guard (`0088`). In Håll zonen it now says the same, with the first of each so many staying home (in the flag mode it is the last, and only in teams of `defendEvery` or more). Its Javadoc in `BotsDef.Behaviour` says so. Rule 1 uses `notice` and the bodies' radii. No value in `assets/data/bots.json` moved, and the bots' format stays at version 4.

### Before and after

Probe outside the repository (`scratchpad/w8con-probe/ContestProbe.java`, after the reviewer's `TeamR2`): `TeamMatches.playGame`'s loop, the game's bots (`GameBots`, medium, fighters with the afterburner) seated as the soak seats them (the named bot of place i is the data's (seed + i) mod 8, and teams alternate by place), seeds 1–10 in both orders: 20 matches a row, 180 s, at the new default limit 60 (`0094`) and with no limit. Before is `f298626`'s classes and data; after is this change, with the same data. "Locked" is a match with no point and no death. "Ship time with an enemy within 600 e" is the share of the ships' time in play, after the first second, with a ship of another team within notice. "Nearest approach" is the least distance between ships of different teams in a match, after the first second.

**Limit 60**

| Level, ships | No point | Locked | Drawn | Deaths a match | Wall or body deaths | Ship time with an enemy within 600 e | Nearest approach, median | At the limit | Time to the limit, median |
|---|---|---|---|---|---|---|---|---|---|
| Vågskålen, 2 v 2 | 8 → **0** | 6 → **0** | 8 → 1 | 4.0 → 10.1 | 5 of 80 → 1 of 202 | 0.30 → 0.65 | 24 → 15 e | 0 → 0 | – |
| Vågskålen, 4 v 4 | 1 → 0 | 0 → 0 | 1 → 1 | 20.2 → 23.6 | 4 of 405 → 4 of 471 | 0.68 → 0.74 | 12 → 12 e | 0 → 0 | – |
| Månkarusellen, 2 v 2 | 0 → 0 | 0 → 0 | 2 → 0 | **0.0 → 2.5** | 0 of 0 → 1 of 51 | **0.00 → 0.63** | **1,530 → 26 e** | 20 → 20 | 67 → 77 s |
| Månkarusellen, 4 v 4 | 0 → 0 | 0 → 0 | 0 → 0 | **0.0 → 6.8** | 0 of 0 → 2 of 136 | **0.00 → 0.66** | **1,530 → 18 e** | 20 → 20 | 66 → 69 s |
| Fyrklövern, 2 v 2 | 0 → 0 | 0 → 0 | 0 → 1 | 8.4 → 8.6 | 0 of 169 → 0 of 171 | 0.72 → 0.73 | 14 → 12 e | 13 → 14 | 154 → 155 s |
| Fyrklövern, 4 v 4 | 0 → 0 | 0 → 0 | 0 → 0 | 24.1 → 24.6 | 0 of 482 → 0 of 491 | 0.70 → 0.70 | 12 → 12 e | 9 → 11 | 148 → 157 s |

**No limit** (Vågskålen's rows are the same as at 60, which no match there reached)

| Level, ships | No point | Locked | Drawn | Deaths a match | Wall or body deaths | Ship time with an enemy within 600 e | Nearest approach, median |
|---|---|---|---|---|---|---|---|
| Månkarusellen, 2 v 2 | 0 → 0 | 0 → 0 | **16 → 0** | 0.0 → 7.3 | 0 of 0 → 3 of 147 | 0.00 → 0.68 | 1,530 → 18 e |
| Månkarusellen, 4 v 4 | 0 → 0 | 0 → 0 | **14 → 0** | 0.0 → 20.1 | 0 of 0 → 2 of 402 | 0.00 → 0.71 | 1,530 → 12 e |
| Fyrklövern, 2 v 2 | 0 → 0 | 0 → 0 | 0 → 1 | 9.8 → 9.1 | 0 of 197 → 0 of 182 | 0.71 → 0.73 | 14 → 12 e |
| Fyrklövern, 4 v 4 | 0 → 0 | 0 → 0 | 0 → 0 | 25.9 → 26.9 | 0 of 519 → 0 of 538 | 0.72 → 0.71 | 12 → 12 e |

What the rows say:

- **Vågskålen** has no match left without a point, and none locked, in 40 two-against-two matches (8 and 6 before). Its points stay few: 39 a match in 180 s, both teams together (14 before), so no match reached 60. At the default limit the clock decides there. Whether 60 suits Vågskålen is `0094`'s question, not this note's.
- **Månkarusellen** is no longer a race without contact. The teams meet (nearest approach 12–26 e; an enemy within notice in about two thirds of the ships' time), ships die, and no match is drawn. A match at 60 still ends in 69–77 s, as the holders keep scoring while the zones are not shared.
- **Fyrklövern** does not move beyond noise: its one zone is a saddle 520 e across, with no body in it, so a rival there was always within notice with a clear line, and rule 1 seldom acts.
- **Crashes.** Contesting ships on Månkarusellen fly across the hub planet to the other moon. Wall or body deaths there went from 0 to 1–3 per 20 matches: 6 of 736 deaths over the four Månkarusellen rows. The duel bot's crash avoidance is unchanged. A path round the planet was not added.

### Tests

In `ai`, `TeamBotsTest`, fast (in `quick`). `TeamMatches.Played` gets `closest`: the least distance between ships of different teams in play, after the first second.

| Test | Shows | Time |
|---|---|---|
| `inHoldTheZoneTwoBotsSharingTheRingRoundVagskalensPlanetGoRoundItToEachOther` (FX_R09.09), **new** | One against one on Vågskålen, no limit, 60 s, the two pairs and seeds the soak's seating gives that sat apart (seed 3, Dag against Esme; seed 5, Frej against Gry): the two come within notice of each other. One against one, so that rule 2 cannot act: it is rule 1 that brings them together. | 2.0 s |
| `inHoldTheZoneOnTheMoonCarouselABotOfEachTeamGoesToContestTheZoneTheOtherTeamHolds` (FX_R09.09), **new** | Two against two on Månkarusellen (Ada, Bruno, Cleo, Dag as the four seats name them), no limit, 45 s, seeds 1 and 2: ships of the two teams come within notice of each other. | 4.3 s |
| `inHoldTheZoneOnTheMoonCarouselTheGamesBotsKeepPaceWithTheMoonsAndHoldTheirZones` (FX_R09.09), **changed** | It flew two against two and asked that the ships spend most of their time in a zone and score more than 60 points in a minute. With rule 2 a contesting ship spends its trip outside a zone: seed 2 gave 0.45 of the time in a zone (71 points). It now flies one against one (Ada, Bruno), where no ship contests, so it still shows what it was written for: a bot keeps pace with a moon and holds its zone (`0092`). | 2.7 s (9.3 s before) |

**Seen failing before the change** (the bot code of `f298626`, with the tests and `closest` added): the Vågskålen test, "seed 3, Dag against Esme: the two came within notice, 600 e, of each other in a minute; nearest 1079 e"; the Månkarusellen test, "seed 1: … nearest 1530 e".

**Faults planted**, each alone in `TeamTasks`, the three hold tests run, then restored:

| Fault | Result |
|---|---|
| Rule 1 off: the rival is never found (`rival` always −1) | caught by the Vågskålen test only ("nearest 1079 e") |
| Rule 2 off: `contests` always false | caught by the Månkarusellen contest test only ("nearest 1530 e") |

The changed holding test passes under both faults, as it should: it flies a team of one.

**Not shown by these tests.** They show that the rules act, on a few seeds, not how much they score; the probe's tables do that, and they are not a test. The game seeds a bot by its slot, the tests and the probe by the match.

## Part 2: the team seats (D4)

### Context

**What was wrong (checked by the reviewer, read here).** A team mode's free places took the named opponents in the data's order, skipping the names the seats' bots have (`DuelSetup.freeName`, `0085`), and the teams alternate by place (`DuelSetup.teamOf`). With one person and empty seats the places go person, Ada, Bruno, Cleo, Dag, Esme, Frej, Gry, so the person's team always had Bruno, Dag and Frej, and the other team Ada, Cleo, Esme and Gry. With a neutral bot in the person's place, the person's side won 82.5–95 % of Strid (two against two) in the reviewer's probe. The soak seated its bots the same way, by the parity of the data's order (`SoakTest.teamMatch`), so every one of its team matches put the same four against the other four.

**How strong each named bot is in a team (measured here).** Strid, two against two, the named bot and a neutral bot against two neutral bots, 60 matches each (Dubbelstjärnan, Månkarusellen, Fyrklövern; seeds 1–10 in both orders; first to 3, 180 s); the named bot's side's share, a draw half: Dag 51.7 % (both traits ½: the neutral bot, a check of the probe), Bruno 46.7, Holger 45.0, Gry 41.7, Esme 40.0, Frej 37.5, Ada 30.0, Cleo 15.0. No named bot is stronger in a team than the neutral one, and Cleo, who backs off, is much weaker. With 60 matches a share has a standard error of about 6.5 points.

### Decision

**The order is data.** The named opponents' file gets `teamOrder`, every bot's name once: the order in which a team mode's free places take the names. The seats' bots keep their names from `bots` (seat 1 Ada, seat 2 Bruno and so on), so duels and tournaments do not change. `DuelSetup.nameBots` takes the team order beside the names; `freeName` and `botNameOf` say the team order over and over instead of the data's order, skipping the seats' bots' names the first time and numbering the names after it, as before. The rule is unchanged; only the list it walks is new. The logic is in `client-core`, the order in `assets/data/personalities.json`.

**The shipped order** is `Gry, Frej, Holger, Ada, Bruno, Dag, Esme, Cleo`. With one person in the first seat, the first bot faces the person, the second is the person's teammate, and so on, alternating:

| Ships | The person's team | The other team |
|---|---|---|
| 2 v 2 | person, Frej | Gry, Holger |
| 4 v 4 | person, Frej, Ada, Dag | Gry, Holger, Bruno, Esme |

Cleo, last, plays from nine ships on. Two people in the first two seats are on opposite teams, and the bots then pair off in the same order: Gry with the first person, Frej with the second, and so on.

**How it was chosen.** From the strengths above, five orders were tried that balance the sums of the bots' shortfalls from the neutral bot; each was then measured as below (Strid, 40 matches a row). The one chosen was the most even over both sizes: the others gave the person's side 52.5–60 and 35–65 % (Gry, Ada, Frej, Bruno, Dag, Holger, Esme, Cleo), 35–57.5 and 45–58.8 % (Bruno, Esme, Holger, Dag, Gry, Ada, Frej, Cleo), 32.5–35 and 21.2–55 % (Ada, Cleo, Frej, Bruno, Holger, Gry, Esme, Dag), and 40–55 % two against two (Gry, Ada, Esme, Bruno, Dag, Holger, Frej, Cleo). Which order is best is within the noise of 40 matches between the closest of these.

**Format 2.** `PersonalitiesDef` gets the component `teamOrder`; the format's check asks that it names every bot once ("teamOrder: a list of every bot's name once", "teamOrder[i]: 'X' is not a bot's name", "teamOrder[i]: 'X' twice"). `PersonalitiesV1ToV2` gives a file of version 1 the order of its `bots`, so it seats its bots as the game seated them before, and refuses `teamOrder` in a file of version 1. The sample `format/src/test/resources/data/v1/personalities.json` is the shipped file of version 1.

**The soak** (`SoakTest.teamMatch`) seats as the game seats a seat's bot and the free places after it: the first place flies a named bot that turns with the seed (the data's order, seed mod 8), and the others take the team order, skipping that one's name. The teams alternate by place as before. Every named bot thereby plays on both sides of the order's split, and the soak's team-0 share says something about the seating. The soak was not run for this note.

### Before and after

Probe as in part 1, with a neutral bot in the person's place (slot 0) and the free places' bots in slots 1 on, as the game seats one person (`DuelSetup` gives exactly these teams: `TeamSeatsTest` below). The game's bots, medium, fighters, 180 s, seeds 1–20 in both orders: 40 matches a row; the share of the person's side, a draw half. Strid at its default limit 3, Håll zonen at 60 (`0094`), both with part 1 in place. Before is the data's order (Ada, Bruno, Cleo, Dag, Esme, Frej, Gry), after the shipped team order.

| Mode, level | 2 v 2 before | 2 v 2 after | 4 v 4 before | 4 v 4 after |
|---|---|---|---|---|
| Strid, Dubbelstjärnan | 90.0 % | **52.5 %** | 77.5 % | **53.8 %** |
| Strid, Fyrklövern | 82.5 % | **65.0 %** | 72.5 % | **53.8 %** |
| Strid, Månkarusellen | 95.0 % | **42.5 %** | 70.0 % | **48.8 %** |
| Håll zonen, Fyrklövern | 92.5 % | 75.0 % | 95.0 % | 77.5 % |
| Håll zonen, Månkarusellen | 77.5 % | 67.5 % | 85.0 % | 72.5 % |
| Håll zonen, Vågskålen | 100.0 % | 66.2 % | 83.8 % | 53.8 % |

Two people (two neutral bots in the first two places), Strid, the first person's side: before 57.5 / 50.0 / 45.0 % two against two and 42.5 / 20.0 / 40.0 % four against four (Dubbelstjärnan, Fyrklövern, Månkarusellen); after 33.8 / 45.0 / 70.0 % and 42.5 / 27.5 / 45.0 %. The order was not chosen for two people, and four against four the second person's side wins more, before and after.

What the rows say:

- **Strid** is within 42.5–65 % on every row, against 70–95 % before. A share of 40 mirrored matches has a standard error of about 8 points.
- **Håll zonen** is better but still leans to the person's side, 53.8–77.5 %. The neutral bot in the person's place is the first of its team, so it holds while its teammate contests (part 1), and the neutral bot is the strongest in a team. No order of the named bots made it even in both modes; the order was chosen on Strid, the mode the review measured.
- **What the person is.** A neutral bot is not a person. Whether the shipped teams feel even to a person is the playtest's.

### Tests

| Test | Shows | Time |
|---|---|---|
| `client-core`, `TeamSeatsTest.onePersonInStridGetsTheTeamOrdersBotsDealtToBothTeams` (FX_R09.09), **new** | The game's setup with the shipped data, one person, Strid: two against two the teams are person and Frej against Gry and Holger; four against four person, Frej, Ada, Dag against Gry, Holger, Bruno, Esme. | 1.3 s |
| `client-core`, `RivalsInTheGameTest.theFreePlacesOfATeamModeAreNamedOpponentsTooEachNameOnceAndThenNumbered` (FX_R12.09), **changed** | Sixteen ships, a bot in the third seat (Cleo): the free places take the team order without Cleo, then the order again with numbers (Gry, Frej, Holger, Ada, Bruno, Dag, Esme, Gry 2 … Dag 2), each with the traits of the bot whose name it bears. It asserted the data's order before. | as before |
| `format`, `StandingsFormatTest.aFileOfTheNamedOpponentsOfVersionOneSeatsTheTeamsFreePlacesInTheOpponentsOrder` (FX_R18.07), **new** | The sample of version 1 is read as version 2 with the team order of its bots, the same bots and effects as the shipped file; `teamOrder` in a file of version 1 is refused, naming it. | fast |
| `format`, `StandingsFormatTest.theTeamOrderNamesEveryOpponentOnce` (FX_R19.05), **new** | A team order is read; one naming a bot that is not there, one naming a bot twice and one missing a bot are each refused, naming the place and the name. | fast |
| `format`, `NullsTest` | now also walks the sample of version 1 (its reader matched the shipped path only). | as before |

The new seating test was written with the shipped order in the data and run against `DuelSetup` walking the data's order (fault F3 below): it failed, "expected [[person, Frej], [Gry, Holger]] but was [[person, Bruno], [Ada, Cleo]]".

**Faults planted**, each alone, the module's tests named run, then restored:

| Fault | Where | Caught by |
|---|---|---|
| F3: the free places take the data's order (`named = names`) | `DuelSetup.nameBots` | `TeamSeatsTest` ("[[person, Bruno], [Ada, Cleo]]") and `RivalsInTheGameTest` ("[Cleo, Ada, Bruno, Dag …]") |
| F4: a file of version 1 gets its bots' order reversed | `PersonalitiesV1ToV2` | the version 1 test ("expected [Ada, Bruno, …] but was [Holger, Gry, …]") |
| F5: a name twice is let through | `StandingsChecks.personalities` | `theTeamOrderNamesEveryOpponentOnce` ("Expected FormatException … but nothing was thrown") |

**Not shown by these tests.** That the shipped order is even: the probe's tables show that, on 40 matches a row, and they are not a test.

## The reference sums and the slow tests

- **The reference sums** did not move: `DeterminismTest` (`0xf4e9a937045e0a77`) and `MatchDeterminismTest` (`0x67babce9189b0f90`) pass in `quick`, run by the commit hook for each of the two commits. Neither plays a team mode or reads the team order.
- **Slow tests in `ai`**, one class at a time (`./gradlew :ai:slowTest --tests …`), after both parts, at a load average of 18–43 from other builds: `BotLadderTest` passes (60 s; duels, which neither part touches); `PersonalityTest` passes (5 s); `ClassBalanceTest` passes (4 min 15 s; duels); `TeamBalanceTest`, last and alone, passes (12 min 34 s; 750 s in the test). It flies the cannon-only bot, two against two, whose hold task part 1 changes: team 0's share 47.6–54.0 % on every row. The Håll zonen rows: Månkarusellen 50.0 % (400 at the limit of 3, 12 drawn, as `0092` reported), Vågskålen 50.2 % and Fyrklövern 49.8 % (400 at the limit each). At its limit of 3 the matches end before a contesting ship arrives on Månkarusellen, so the test hardly sees part 1. The soak and `check` were not run.

## What stays the customer's

- **Whether the bots should contest at all** (`0092`, question 3). It is not answered. The lead builder chose to make them contest because without it two of Håll zonen's three levels are not a contest among bots (D1, D2). The customer may undo it.
- **How many go.** One in each `defendEvery` (3) of a team holds. So two against two splits one and one, four against four two and two. A different split needs only another value of `defendEvery`, but that value also sets Erövra flaggan's home guards.
- **One against one on Månkarusellen** stays two parallel holds: a team of one has nobody to send. A bot could leave its own zone to contest when it leads, or trails; not done.
- **The limit** (`0094`): at 60, Månkarusellen ends in about 70 s, and Vågskålen never reaches it in three minutes.
- **The seating** (`0092`, N5; telemetry D4). The order deals the named bots by their strength in a team as measured among bots, with a neutral bot for the person. The customer may want another rule: the person's teammates by the person's choice, the same bots on both sides, or the old order (`teamOrder` set to the order of `bots`). The values are in `assets/data/personalities.json`.
- **Håll zonen still leans to the person's side** with a neutral bot there (53.8–77.5 %), and two people with bots are not balanced by this order (27.5–70 %).

## What only a person can judge

Whether a contest on the ring of Vågskålen, or a trip to the other moon, is fun to play against or with. Whether a bot teammate who leaves the person's zone to contest the other one feels like help or like desertion. Whether one bot coming to the person's moon is too many, or too few. Whether a person with bots in Strid now finds the match even, too hard or too easy: a person is not a neutral bot. Whether it matters to a person which named bots are on their side. None of this is in the numbers.

## Images that may move

The rendered team scenes in `client-gdx` (`RenderProbe.teamProbe`, compared in `GameRenderTest`) fly the two default seats, two people who do not steer, and bots in the free places. All five may move:

- `game-battle.png`, `game-flag.png`, `game-collect.png`, `game-ball.png`, `game-hold.png`: the free places' bots are now Gry (the first person's team) and Frej (the second's), not Ada and Bruno (part 2). They fly with other traits, and their names on the display change.
- `game-hold.png` also by part 1: on Vågskålen each team is a seat and a bot, and the bot goes round the ring toward a ship of the other team in the zone (rule 1). Vågskålen has one zone, so rule 2 does not act there.

The duel, race, mission and tournament scenes have no free places and should not move. Nothing was rendered for this note.

## Addendum, 2026-12-10: the gate's architecture review, round 3

- **N1, the interface table and its build rule.** `granssnitt.md`'s `FormatVersion` row said "personligheter 1" and then "personalities 2 since `0096`"; it now says "personligheter 2 (`0082`, `0096`)" once. `moduler.md`'s `format` row said the four files of `0082` were each version 1; it now gives the personalities' 2 and the others' 1. The `PersonalitiesDef` row began its `keepAway` clause with "en andel av skjutavståndet", which `0092` made untrue; it now says only what `DuelBot` flies: a share of the distance it closes in to. The rule the review has asked for since round 1 is built: `format`'s fast test `FormatVersionRowTest` reads the row from `docs/arkitektur/granssnitt.md` and requires each format named there with a version ("skepp 5") once and equal to the constant in `FormatVersion`; a name with a version it does not know (such as "personalities 2") fails it, and so does a constant of `FormatVersion` that the test's table of names lacks. `format`'s `test` task has the table as an input, so a change to it runs the test again. Seen to fail on the row as it stood ("personalities 2"), and with a planted "skepp 6" (`FormatVersion.SHIP is 5`) and with "turnering 1" taken out; it passes on the corrected row.
- **N3, the soak's seating.** "The soak seats as the game seats" (part 2, above) is approximate. `SoakTest.teamMatch` now says that its seating differs from the game's on purpose: in the game (`DuelSetup.nameBots`, `botNameOf`) a seat's bot is always the seat's own named opponent, so each named bot is always on the same side; the soak's first place turns its named bot with the seed, so that every named bot plays on both sides of the team order's split. Nothing ties the copy to `DuelSetup`; `TeamSeatsTest` shows the game's seating.
- **N6 of the review, `0095`'s gamepad layout.** `InputMapper.PAD_LAYOUT` is now an unmodifiable map over its `EnumMap`, made once. It is a private field; no api signature or public Javadoc changed.
