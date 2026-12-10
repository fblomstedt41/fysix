# 0096 Bots contest the zone in Håll zonen

**Status:** in force. 2026-12-10, wave W8, the gate's fix round. Answers the telemetry review's round 2 (`gate8/reports/telemetri-runda-2.md`, reviewed at `cf3bc71`), its defects D1 (Håll zonen on Vågskålen locks) and D2 (Håll zonen on Månkarusellen: the teams never meet). Adds to `0081` (the team modes), `0088` (`defendEvery`) and `0092` (the bots hold a zone that goes round with a moon; its question 3). Changes the bots' behaviour only, in `ai` (`TeamTasks`); no rule of the simulation. Widens what the bots' value `defendEvery` means (the Javadoc of `BotsDef.Behaviour`, `format.api`); no file format changes and no value moves. Whether the bots should contest at all was put to the customer in `0092` (question 3) and is not answered: this is the lead builder's choice, open to the customer (below). Written in English at the customer's request.

## Context

**D1, Vågskålen (checked by the reviewer, the line of fire assumed).** Vågskålen has one zone, a ring of 420–620 e round its central planet (radius 260). A zone with ships of both teams in it scores for nobody (`TeamPlay.hold`). The hold task went to the point of the ring nearest the ship, on its own side, and attacked only a ship within notice (600 e). The teams come from opposite ends, so each sat on its side of the ring, about 1,050–1,079 e apart. In the soak, 10 of 40 two-against-two matches ended 0–0, 8 of them without a death.

**Why nobody fought (verified here, by reading the code and the geometry; no shot traced).** Two ships on the ring across the planet are beyond notice, and the hold task attacks only within notice. They are also beyond the firing range of a medium bot of neutral traits (1,000 × 0.75 = 750 e), though not of the most aggressive (Frej at medium about 1,200 e). And the line between them runs through the planet: two ships 1,079 e apart (the most the reviewer measured as their nearest) at the same distance r from the middle are joined by a line that passes the middle at √(r² − 539.5²), which is less than the planet's radius of 260 e unless r is 598 e or more, within 22 e of the ring's outer edge; the bots hold the ring's middle, 520 e. A shot fired along it would meet the planet. The bot's own check of a line of sight (`Walls.clearLine`) sees walls only, not bodies.

**D2, Månkarusellen (checked by the reviewer).** Each team held the moon zone nearest its spawn. Nothing sent a ship to the other moon. In 40 three-minute matches with no limit, no ship of one team came within 1,530 e of the other team, nobody died, and 30 were drawn.

## Decision

Both rules are in `TeamTasks.holdTask` and the new `TeamTasks.zoneFor`, `contests`, `rivalIn` and `clearOfBodies`.

1. **A shared zone is contested.** A bot inside its zone with a ship of another team in it (its *rival*, the nearest such ship in play) attacks a target within notice, as before, but only when the line to that target passes clear of every body. Otherwise it no longer sits on its own side: its place in the zone is on the rival's side. In a zone held in an orbit (Vågskålen: the pull there is stronger than `orbitPull`) it orbits the way that is shorter to the rival, so two bots on opposite sides go round toward each other. In a zone that goes round with a moon, and in a still zone with a weak pull, it flies to the place on the rival's side as it flew to its own. Once the rival is within notice with a clear line, the existing attack takes over.
2. **A ship of a team of two or more goes to contest the other team's zone.** Of each `defendEvery` ships of a team, by slot, the first holds and the others contest. So with the shipped value 3 a team of two has one of each, and a team of four holds with its first and fourth and contests with its second and third. A contesting ship goes to the nearest zone another team holds alone, when there is one, and otherwise to the nearest zone, as every ship did before. A ship inside a zone its team holds, with no other ship of its team in it, keeps that zone, so a ship that has taken the other team's zone stays there rather than turning home. Once the contesting ship arrives, the zone is shared, and rule 1 applies. On a level of one zone (Vågskålen, Fyrklövern) rule 2 changes nothing: the nearest zone is the only one. A team of one holds its nearest zone, as before: one against one on Månkarusellen is still a race on two moons (below).

**No new number.** Rule 2 uses `defendEvery`, which in Erövra flaggan already says how many ships of a team share one home guard (`0088`). In Håll zonen it now says the same, with the first of each so many staying home (in the flag mode it is the last, and only in teams of `defendEvery` or more). Its Javadoc in `BotsDef.Behaviour` says so. Rule 1 uses `notice` and the bodies' radii. No value in `assets/data/bots.json` moved, and the bots' format stays at version 4.

## Before and after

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

## Tests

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

## What stays the customer's

- **Whether the bots should contest at all** (`0092`, question 3). It is not answered. The lead builder chose to make them contest because without it two of Håll zonen's three levels are not a contest among bots (D1, D2). The customer may undo it.
- **How many go.** One in each `defendEvery` (3) of a team holds. So two against two splits one and one, four against four two and two. A different split needs only another value of `defendEvery`, but that value also sets Erövra flaggan's home guards.
- **One against one on Månkarusellen** stays two parallel holds: a team of one has nobody to send. A bot could leave its own zone to contest when it leads, or trails; not done.
- **The limit** (`0094`): at 60, Månkarusellen ends in about 70 s, and Vågskålen never reaches it in three minutes.

## What only a person can judge

Whether a contest on the ring of Vågskålen, or a trip to the other moon, is fun to play against or with. Whether a bot teammate who leaves the person's zone to contest the other one feels like help or like desertion. Whether one bot coming to the person's moon is too many, or too few. None of this is in the numbers.

## Images that may move

Rendered team scenes in `client-gdx` (`RenderProbe.teamProbe`) fly two seats and bots in the free places. `game-hold.png` (Håll zonen on Vågskålen, 20 s in) may move: each team there is a seat and a bot, and the bot goes round the ring toward a ship of the other team in the zone (rule 1). Vågskålen has one zone, so rule 2 does not act there. Nothing was rendered for this note.
