# 0092 The W8 gate's bot fixes

**Status:** in force, with addenda on D2 (2026-12-10, `0093`) and question 3 (2026-12-10, `0096`). 2026-12-10, wave W8, the gate. Written in English at the customer's request. Changes `format.api` and a file format: bots format 4 (`BotsDef.Behaviour.burstAbove`, `FormatVersion.BOTS`), and the meaning of one value of the personalities' file (`keepAway`, below; the format version stays 1). No `ai.api` signature changes; `Bots.rival`'s Javadoc says what a cautious bot now does.

## Context

At W8's gate the telemetry analyst (`telemetrianalytiker`, report of 2026-12-10 on `46a4392`) found that the bots the game fields, the named opponents of `Bots.rival` that `GameMatch` makes, are not the bot the proofs fly (`Bots.duel` with the cannon only, or with the kit but no personality), and that they fail W6's two bot proofs: one Obstacle (O1), three Defects (D1–D3) and notes N3–N6. The level review (`ban-och-uppdragskritiker`) found Boll on Brunnarna almost goalless with the game's bots (D5). This note records what this round did with O1, D1, D2, D3, D5/N3 and N5.

The method: the proofs were first made to fly the bot the game makes (`GameBots`, a test helper that builds a bot as `GameMatch` does: `Bots.rival` with the shipped bots' and personalities' data, all the game's weapons in the game's order, and a pilot of the class with the setup's default equipment, the afterburner, and full magazines; the game seeds a bot by its slot, the tests by the duel, so that no two duels fly alike). Each changed test was run on the code as it was (`32a54f4`) and seen to fail; then the bot was changed until it passed. Faults were planted alone on the finished code, each from a copy of the file, and the file put back after.

All measurements below were made on this machine at load averages of 2–40, by the tests themselves or by probes outside the repository built on the analyst's (`telemetri-w8/probe`, reused and extended: `LadderRun`, `LadderSeeds`, `CrashProbe`, `ClassRun`, `ClassSeeds`, `TeamRun`, `TeamTrace`, `DuelTrace`). "Before" is `32a54f4` (the analyst's `46a4392` plus `0088`–`0090`; the fighter's duels did not change between them, the Scout's engine did).

## O1. The game's bots crash, and the ladder fails for the cautious (Obstacle)

### The proof now flies the game's bots

`BotLadderTest` (FX_R12.03, FX_R12.04) flew `BotWorlds.bot`, the cannon-only `Bots.duel` that no production code makes. It now flies `GameBots`: for each of the eight named personalities on both sides, fighters with all their kit, the two steps medium against easy and hard against medium, 40 duels each (five duel levels, both rule sets, both start places, two seeds, 180 s). A ship of a level and personality may die of a planet or a wall, whoever pushed it there, in at most 7.5 % of that level's duels (W6's bound, unchanged): easy and hard fly 40 duels a personality, medium 80. The eight personalities are played side by side; the test takes about a minute. Tests: `aHarderBotBeatsAnEasierOneInMoreThanHalfTheDuelsAtEachStepWhateverItsPersonality` (FX_R12.04), `botsOfEveryLevelAndPersonalityDieOfPlanetsAndWallsInFewDuels` (FX_R12.03). The old test names are gone from the matrix.

Run on `32a54f4`: both failed. Wins of the harder bot, W–L–D, and duels with a crash (easy / medium / hard):

| Personality | Medium v easy | Hard v medium | Crashes easy | medium | hard |
|---|---|---|---|---|---|
| Ada | 38–0–2 | 36–4–0 | **5 of 40** | 3 of 80 | 3 of 40 |
| Bruno | 35–3–2 | 33–4–3 | 0 | **8** | 3 |
| Cleo | 21–1–18 | **13–4–23** | **26** | **28** | **17** |
| Dag (neutral) | 39–0–1 | 38–1–1 | **6** | **15** | **5** |
| Esme | 32–0–8 | 32–3–5 | 3 | **11** | **6** |
| Frej | 35–3–2 | 35–3–2 | **5** | **13** | 3 |
| Gry | 28–5–7 | 28–4–8 | **12** | **26** | **13** |
| Holger | 34–3–3 | 36–3–1 | **5** | **13** | 3 |

### Why they crashed (probe `CrashProbe`)

For each death against a planet or a wall the probe logged the 2 s before it. In 120 duels of the neutral bot: 14 of 21 crash deaths came with an **empty tank** (the ship was dry and could not keep out of a crash), and most of the rest within 1.5 s of a bomb's blast at 8–20 e from the ship, its own bomb's in most of them. Where the fuel went, per duel of two ships, measured after a first version of the fixes (the afterburner already held back while closing fast): the afterburner still 105–157 fuel (it burns 20 a second, twenty times the engine, and the bot lit it down to half the tank), crash avoidance 33–65, dodging 8–35, the attack's gas 39–73. Of the cautious bots, Cleo's traits gave `closeIn` 1.20 (she stopped closing in beyond her own firing range, so two Cleos never fired) and `dodgeBelow` 1.05 (she dodged every shot whatever her shield), and the keep-away flew her at full thrust away from her target with no look at the scenery, ahead of the duel bot's own crash avoidance.

### What was done

All in `DuelBot` unless said; the duel bot of the computer's ships and the cannon-only `Bots.duel` fly as before (each change below asks `orders.abilities()`, true only for the bot with all its kit, or applies only to a personality), so `MatchDeterminismTest`, the soak's duels and every enemy test fly as before.

1. **The afterburner** is lit only where the attack gives gas anyway (closing slower than its approach speed), and only while the tank holds more than `burstAbove` of the most it has had: 0.8, in the bots' data (below). Before: at every thought while closing, down to half the tank.
2. **Bombs:** the kit bot lets a bomb go only when, coasting, it would be beyond the bomb's blast reach both where the bomb meets the target and where the bomb's life ends. A milder rule (let it go unless its own wave would throw it into a wall, a body or the edge, by the wave's impulse over its mass) was tried; it kept more bombs and let more ships die (below).
3. **Fuel:** a kit bot low on fuel (below `refuelBelow` of its tank) with no pad to fill up at, or that gave up its trip to one, saves its fuel for keeping out of a crash: it neither dodges nor gives gas to close in or back off.
4. **The keep-away** moves from `RivalBot` (which replaced the duel bot's controls after it had chosen them, at every step, with full thrust away from the target) into the duel bot's attack, below keeping out of a crash and dodging fire. With `s = keepAway × (2·caution − 1)` and the keep distance `s` of the distance the bot closes in to (`closeIn` of its firing range), a cautious bot backs off while the gap to its target closes within the keep distance, and whatever the gap does within `s` of the keep distance: a bot of the most caution always within its keep distance (`PersonalityTest`'s cautious bot), Cleo (`s` 0.8) only once her target is nearer still. It backs off only to a clear place (in the field, not in or within its margin of a wall or body, in sight) on its own side of the target at the keep distance, at most at the cruise speed and making up for gravity, as it flies to any place; otherwise it stands and fights. Two variants were measured and left: backing off whenever within the keep distance (the harder Cleo, whose firing range is longer, then backed off where the easier one fired: hard beat medium in 43 % of 120 duels on other seeds) and backing off only while the gap closes (`PersonalityTest`'s two cautious bots then spent 17.8 % of their time within 400 e, against 8.9 % allowed). The keep distance had been a share of the firing range; as a share of where the bot stops closing in, it never lies beyond where the bot fires. `keepAway` goes from 0.7 to 1 in `data/personalities.json` (the bound is 0 to 1); `PersonalitiesDef`'s Javadoc says what it means now; the file's version stays 1.
5. **The personalities' effects on `closeIn`** (`data/personalities.json`): aggression's factor 0.4 → 0.6, caution's 1.5 → 1.2. With the old factors a bot of little aggression had `closeIn` near or above 1 (Cleo 1.20, Esme 0.96) and stopped closing in at or beyond its firing range; now the eight bots lie between 0.33 (Frej) and 0.85 (Cleo). `PersonalityTest`'s scaling test asserts the new factors. The dodge factors were left as they were: a milder pair was tried in probe runs and was not needed for the proofs.

**Bots format 4.** `burstAbove` replaces the half tank that was a number in the code (CLAUDE.md: tuning values in data files). `BotsDef.Behaviour` gets the component last; a new constructor of format 3's components gives 0.8, as the old one of format 2's chains to it. `BotsV3ToV4` gives a version 3 file the shipped 0.8, so every file the game shipped before flies as the game now flies, the same rule `0088` chose for version 3, and refuses a version 3 file that holds the field. The check: above 0 and at most 1. The sample `format/src/test/resources/data/v3/bots.json` is the shipped file as it was, byte for byte. Tests (`BotsFormatTest`, FX_R18.07, FX_R19.05): `aFileOfVersionThreeGetsTheAfterburnersShareAsTheGameShipsIt` (and the version 1 and 2 tests read version 4 files); `aValueTheBotsHaveNoMeaningForIsNamed` names `burstAbove` at 0 and at 1.5, and version 5 as a newer game's.

### After

`BotLadderTest`, both tests pass (the committed seeds):

| Personality | Medium v easy | Hard v medium | Crashes easy | medium | hard |
|---|---|---|---|---|---|
| Ada | 38–2–0 | 35–5–0 | 0 of 40 | 2 of 80 | 0 of 40 |
| Bruno | 37–2–1 | 39–1–0 | 0 | 3 | 0 |
| Cleo | 32–0–8 | 23–4–13 | 2 | 2 | 1 |
| Dag (neutral) | 39–0–1 | 37–0–3 | 3 | 3 | 0 |
| Esme | 35–1–4 | 37–0–3 | 1 | 4 | 0 |
| Frej | 35–3–2 | 36–3–1 | 1 | 2 | 0 |
| Gry | 28–2–10 | 28–2–10 | 1 | 2 | 0 |
| Holger | 38–0–2 | 39–1–0 | 2 | 4 | 0 |

The nearest to the bounds: Dag at easy, 3 of 40 (the bound allows 3), and Cleo's hard bot, 23 of 40 against medium (more than 20 needed). **On other seeds** (`LadderSeeds`, six seeds a level, rule set and start place, 120 duels a step, seeds from 100 001): with the finished bot Cleo's steps came to 74 and 62 %, Gry's 76 and 70 %, Bruno's 93 and 93 %, and their crashes per level to 0.8–4.2 %; with the bot before `keepAway` went to 1 (the other five personalities fly the same either way, for their caution is ½ or below) the harder bot won 84–97 % of its step and crashes per level were 0–6.7 % (Dag at easy 8 of 120 the highest), in all 3.8 % of easy, 2.5 % of medium and 1.7 % of hard duels. So the bounds hold with a margin of about one duel in a hundred for crashes at their worst, and of about one step in ten for Cleo's hard bot; a change to the bot can tip a cell of 40 duels. The test's seeds are fixed, so it does not flicker.

`PersonalityTest`'s slow test (FX_R12.09) failed with `keepAway` 0.7 and backing off only while the gap closed (above) and passes with the finished bot: the cautious bot fired from 543 e against the neutral 447, two cautious bots spent 6.6 % of their time within 400 e against the neutral pair's 14.9 %, and the aggressive bot fired 76.2 shots a duel against 37.7.

**Faults planted** (each alone on the finished code, the ladder run by `LadderRun`, which calls the test's own `ladder`):

| Fault | Where | Result |
|---|---|---|
| F1, the old keep-away: `RivalBot` as it was at `32a54f4`, replacing the controls with full thrust away from a target within a share of the firing range, at every step | `RivalBot.decide` | caught by both tests: Cleo 8–2–30 and 5–3–32, Gry medium v easy 11–1–28; crashes Cleo 4 / 12 / 7, Gry 13 of 80 and 12 of 40 (8 cells in all) |
| F1′, the same flight away at full thrust, but inside the attack, below crash avoidance and dodging | `DuelBot.backOff` | **not caught**: every cell within the bound (Cleo 23–2–15 twice, crashes at most 4 of 80). The fault's harm was the override after crash avoidance; below it the fixes elsewhere hold |
| F2, the old afterburner: down to half the tank, whatever the closing speed | `DuelBot.equipment` | caught: 5 cells over the bound (Ada hard 4 of 40, Cleo hard 4, Dag easy 4, Esme medium 7 of 80, Gry easy 4) |
| F3, bombs let go within their own blast | `DuelBot.bombWouldHit` | caught: 3 cells (Dag easy 4, Dag hard 5, Esme easy 4) |
| F4, no saving of fuel | `DuelBot.think` | caught: 1 cell (Cleo easy 4 of 40) |

F2–F4 were planted on the bot before `keepAway` went to 1 (with 0.7 and backing off only while the gap closed); F1 and F1′ on the finished bot. A first try at F1–F4 did not compile (an unused variable, an unreachable line and a comparison Error Prone refuses are errors here) and ran the finished bot; it is not counted. Each fault was planted again in a form that compiles.

The milder bomb rule of item 2 (the wave's throw checked instead of the blast's reach): 2 of the 24 cells over the bound on the committed seeds (Dag medium 8 of 80, Esme easy 4 of 40); it is not used.

**Requirements.** FX_R12.03 and FX_R12.04 stay `klar`: their tests now fly the bots the game fields and pass. Neither went back to `pågår`.

## D2. Class balance under the personalities

### The proof now flies the game's bots, every personality

`ClassBalanceTest` (the plan's proof for W8, tagged FX_R03.04) flew `Bots.duel` with the kit and no personality. It now flies `GameBots`, each of the eight named personalities on both sides of each class pair, 240 duels a personality as before (1 920 in all, about five minutes). Every named personality, because the game fields all eight: the four seats Ada, Bruno, Cleo and Dag in a duel, any of them in a tournament, all of them in a team mode's free places. Test: `eachPairOfShipClassesWinsBetweenAThirdAndTwoThirdsOfItsDuelsWhateverThePersonality`. The bound is the plan's, 35–65 %, unchanged. Its report, `ai/build/bots/klasser.md`, is a table by personality.

### Measured: the proof fails, before and after

A's share of 40 duels, a draw half; outside 35–65 % in bold.

Before (`32a54f4`, the game's bots as they were):

| Personality | Scout v Fighter | Scout v Bomber | Scout v Defender | Fighter v Bomber | Fighter v Defender | Bomber v Defender | Outside |
|---|---|---|---|---|---|---|---|
| Ada | **20.0** | **17.5** | **3.8** | **25.0** | 47.5 | **85.0** | 5 |
| Bruno | 56.3 | 48.8 | 42.5 | 55.0 | 51.2 | 62.5 | 0 |
| Cleo | 61.3 | 40.0 | **20.0** | 42.5 | **25.0** | 40.0 | 2 |
| Dag | 61.3 | 48.8 | 56.3 | 45.0 | 60.0 | 51.2 | 0 |
| Esme | 62.5 | 50.0 | 38.8 | 37.5 | 40.0 | 65.0 | 0 |
| Frej | **20.0** | **2.5** | **0.0** | **21.3** | 63.7 | **88.8** | 5 |
| Gry | **68.8** | **32.5** | 35.0 | **15.0** | **27.5** | **66.3** | 5 |
| Holger | 51.2 | 42.5 | 58.8 | **31.3** | 56.3 | **71.3** | 2 |

After (this round's bot):

| Personality | Scout v Fighter | Scout v Bomber | Scout v Defender | Fighter v Bomber | Fighter v Defender | Bomber v Defender | Outside |
|---|---|---|---|---|---|---|---|
| Ada | **17.5** | **5.0** | **10.0** | **12.5** | 58.8 | **92.5** | 5 |
| Bruno | 63.7 | **67.5** | 62.5 | 36.3 | 48.8 | 58.8 | 1 |
| Cleo | **85.0** | 63.7 | 45.0 | 56.3 | **25.0** | **28.7** | 3 |
| Dag | 60.0 | 63.7 | **77.5** | **33.8** | 51.2 | 63.7 | 2 |
| Esme | **78.8** | **68.8** | 65.0 | 48.8 | 51.2 | 63.7 | 2 |
| Frej | **6.3** | **8.8** | **0.0** | **20.0** | 57.5 | **93.8** | 5 |
| Gry | **82.5** | **76.3** | **73.8** | 56.3 | **25.0** | 46.3 | 4 |
| Holger | 53.8 | 60.0 | **80.0** | 51.2 | **72.5** | **71.3** | 3 |

**The test fails, and is left failing.** 19 of 48 pairs lay outside before, 25 after. Not one personality holds all six pairs after; before, Bruno, Dag and Esme did. The bound was not loosened.

### What moved it, and what was tried

- **The O1 fixes cost the neutral bot its balance.** On 120 duels a pair (`ClassSeeds`, other seeds) the neutral bot as it was gave 46.3–62.5 %; with this round's bot the Scout wins 70–71 % against the Fighter and the Defender. Each fix was taken out alone: the bombs and the afterburner decide it. The Fighter and the Defender carry bombs, and the blast rule of O1 takes most of their bombs away near the target; the heavy Defender needs the afterburner to catch the Scout. The variants that kept the neutral bot within the band (the afterburner at half the tank with the closing rule, and the milder bomb rule: 56–63 % on 120 duels a pair) failed the ladder's crash bound in 4 of 24 cells, and reached 7.5 % on other seeds. FX_R12.03 is a `Ska` requirement with a test; the band is the plan's proof. This round chose the crash bound.
- **Aggressive traits** (Ada, Frej): the Scout loses nearly every duel and the Bomber wins nine in ten against the Defender, before and after. A floor under how near the bot closes in (300 e, tried in a probe for Ada, Frej, Dag and Cleo) changed nothing: Ada's Scout 8.8 / 5.0 / 2.5 %. Aggression also lowers `dodgeBelow` (Ada 0.33): the aggressive Scout, with the least hull and shield, trades fire instead of dodging. Not traced further.
- **Cautious traits** (Cleo, Gry): after, the Scout wins 82–85 % against the Fighter, and the Defender loses three duels in four to the Fighter. The cautious bots now close into range and fight (O1); how the Scout's seeking missiles and the Defender's slow turn play into it was not traced.
- **Class tactics under the traits were not built.** The finding's example, aggression making the Scout close to cannon range, did not prove to be the cause (above), and the class values were tuned in `0080` and `0090` against the neutral bot only; tuning the classes again is the flight-lab judge's and the customer's call, and changes FX_R03.04's margins.

**Question for the customer (D2).** The plan's proof "Dueller mellan skeppsklasser ligger inom 35–65 %" holds for no named personality of the game's bots, before this round for three. Choose one: (a) the proof is for the neutral pilot only and the classes are retuned against this round's bot (the Scout too strong by 5–6 points against the Fighter and the Defender); (b) the bots get class tactics under their traits in a later round, and the band waits; (c) the band is judged by the play test, people against people. `ClassBalanceTest` fails in `check` until one is chosen. FX_R03.04's own text (the four classes, 25 % apart in acceleration or turn rate) is shown by `ClassesAsFlownTest` and `ClassValuesTest`, which pass; its status is not changed here.

## D1. Håll zonen on Månkarusellen: no bot held a zone (Defect)

**What was found.** Each zone to hold on Månkarusellen is a ring (110–280 e) round a moon that goes round the planet at about 85 e/s. `TeamTasks.holdTask` aimed at the ring's middle as it stood and cruised there; the orbit it holds round a still zone it does not use for a moving one; so the bots trailed at 300–370 e from the moon and held nothing after their first approach.

**What was done.** A zone whose middle is a moving body is held in that body's frame (`TeamTasks.follow`): the bot's wanted velocity is the body's, plus a closing on its place in the ring (the point midway between the radii on its own side) at the place gain, at most the cruise speed, making up for gravity, as it keeps by a ship it escorts. So it leads the zone instead of trailing it. Still zones are held as before.

**Test.** `TeamBotsTest.inHoldTheZoneOnTheMoonCarouselTheGamesBotsKeepPaceWithTheMoonsAndHoldTheirZones` (FX_R09.09): four of the game's bots (Ada, Bruno, Cleo, Dag, teams alternating as the setup makes them), a minute with no limit of points, seeds 1 and 2: more than half the ships' time in play inside a ring, and more than 60 points by holding. Fault planted, the moving branch never taken: caught, "most of the ships' time in a zone, seed 1: … pointsByKind={HOLD=2} … inZone=0.0165625".

**Measured** (probe `TeamRun`, the game's bots in fighters with their kit, the eight named bots turning with the seed, two against two, 20 seeds each played with the teams in both orders):

| Månkarusellen, Håll zonen | Before | After |
|---|---|---|
| 120 s, first to 3: at the limit / drawn, of 40 | 2 / 28 | 40 / 4 |
| First point, mean | 8.5 s | 7.8 s |
| 120 s, no limit: points a match | 3.7 | 225.8 |
| Share of the ships' time in play inside a ring | 0.01 | 0.94 |

**What it shows.** The bots now hold their zones; the match is no longer empty. But each team holds the zone nearest it and the two never meet: with no limit 34 of 40 matches were drawn, nobody died, and at the setup's limit of three points a match is over in about ten seconds. Whether a team should go for the zone the other holds is a new task, not built here (questions below).

## D5 and N3. Boll and Erövra flaggan score little (level review D5, telemetry N3)

**What was found** (traces, `TeamTrace`). In Boll on Brunnarna the ball lies on the floor of the field, and the hook reaches 80 e from its middle: a ship must hover within about 90 e of the floor, where its crash avoidance (its margin 55 e, and the path it would coast in the pull of 20 e/s²) pushed it up again. Two bots hovered 100–200 e over the ball for up to a minute without hooking it. In Erövra flaggan on Vågskålen a flag dropped on the planet lay on its surface; the bot sent to return it circled the planet for a minute, held off by the same margin, and its team could not capture, for a capture needs its own flag home. Carriers of a flag were shot down on their way home in most runs (taken 4.5 flags a match, dropped 2.5).

**What was done.** No level was changed.

1. **Touching an object on a surface.** A team task can name a place it goes to touch (`Flier.touch`): the ball's waiting place, or a flag to take or return that lies within the bot's margin of a wall, the edge or a body. Within its normal reach (radius and margin) of that place, and coming no faster than its cruise speed, the bot lets its coming path pass as near a surface as its contact gap (8 e) instead of its margin, and a path that ends on a body there is no danger. It comes to such a flag slowly and stops there (`steer`), instead of cruising through. This is the pad's rule (`0063`, level review W6 B1) for another kind of place.
2. **A flag's carrier dodges** fire whatever its shield: its team scores only if it comes home. Not the ball's: tried on both, a bot dodging with the heavy ball on its tether swung into the scenery (Fyrklövern: 42 crash deaths in 200 matches against 25, and fewer goals), so the ball's carrier trades fire as before.
3. A flag's carrier waiting at home for its own flag was let fight a ship that came near (probe only): no change in captures; not kept.

**Measured** (probe `TeamRun`: the game's bots in fighters with their kit, medium, the eight named bots turning with the seed, two against two, 100 seeds each played with the teams in both orders, 200 matches a row, 120 s, first to 3, as `TeamBalanceTest` plays):

| Level | Mode | Matches with points, before | after | Points a match, before | after | Wall or body deaths in 200, before | after |
|---|---|---|---|---|---|---|---|
| Dubbelstjärnan | Erövra flaggan | 178 | 172 | 1.45 | 1.61 | 16 | 4 |
| Brunnarna | Erövra flaggan | 176 | 175 | 1.59 | 1.70 | 29 | 3 |
| Vågskålen | Erövra flaggan | 137 | 171 | 1.00 | 1.42 | 40 | 17 |
| Dubbelstjärnan | Boll | 118 | 128 | 0.93 | 1.05 | 70 | 28 |
| Brunnarna | Boll | 46 | 94 | 0.27 | 0.56 | 30 | 9 |
| Fyrklövern | Boll | 106 | 131 | 0.83 | 0.99 | 49 | 23 |

Every level of both modes scores more points a match (on Dubbelstjärnan's flags in slightly fewer matches), and Boll on Brunnarna has a goal in 47 % of matches against 23 %. **Not reached:** three captures in two minutes stay rare (no flag match of the 600 reached the limit; eleven Boll matches did), the first point still comes after about a minute, and Boll on Brunnarna is still the least scoring row. The O1 fixes cost Erövra flaggan points before the carrier's dodge (with them and the touch, at `keepAway` 0.7: Brunnarna 1.31 a match, Vågskålen 0.94): the bots shoot better and lose fewer ships to their own bombs and walls, so carriers lived less long.

**Faults planted** (each alone, the same probe and rows, 200 matches):

| Fault | Result |
|---|---|
| P1, no touch at the ball's waiting place (`f.touch` given a reach of −1) | Boll on Brunnarna 78 matches with points and 0.42 points a match, against 94 and 0.56: caught by the probe |
| P2, no touch for a flag (it cruises to it, as before) | Erövra flaggan 169 / 169 / 170 matches with points, 1.63 / 1.68 / 1.40 a match, against 172 / 175 / 171 and 1.61 / 1.70 / 1.42: **no difference beyond chance**. The trace above shows a flag on Vågskålen's planet returned in 7 s that lay a minute before; how often a flag lands on a surface is too rare to move these rows |
| P3, a flag's carrier dodges only below its shield's share, as before | Brunnarna 1.47 and Vågskålen 1.07 points a match against 1.70 and 1.42: caught on those two; Dubbelstjärnan 1.65 against 1.61, not |

No test of the repository asserts these numbers: they are a probe's, and `TeamBalanceTest`'s floor (a fifth of each row's matches with points) is far below them. The soak's W8 part (D3) now reports every row's points, matches without a point and the objects taken, dropped and returned, so a gate reads them.

**`TeamBalanceTest`** (the plan's proof of the team sides; it flies the cannon-only `Bots.duel`, whose team tasks D1 and D5 change too) was run once after (`./gradlew :ai:slowTest --tests '*TeamBalanceTest'`, 478 s): it passes, team 0's share 47.6–54.0 % on every row. Rows that moved against `0088`'s table: Månkarusellen Håll zonen 400 of 400 matches at the limit (was 38; drawn 12, was 232); Brunnarna Boll 182 matches with points (was 97); Vågskålen Erövra flaggan 338 (was 306); Brunnarna Erövra flaggan 294 (was 317). The test still flies the old bot; making it fly the game's would be a change of the plan's proof, which this round did not make (below).

## N5. The default team for one person, measured again

The setup's default for one person and three free places in a team mode of four: the person and Bruno against Ada and Cleo (`DuelSetup`, read by the analyst). Measured as the analyst did (`TeamRun`, a neutral bot in the person's place, 50 seeds each played with the sides swapped, 100 matches a row, 120 s, first to 3), the share of the person's side, a draw half:

| Level | Mode | Before | After |
|---|---|---|---|
| Dubbelstjärnan | Strid | 69.5 % | 90.5 % |
| Dubbelstjärnan | Erövra flaggan | 53.5 % | 63.5 % |
| Dubbelstjärnan | Boll | 58.0 % | 70.0 % |
| Månkarusellen | Strid | 67.0 % | 89.0 % |
| Månkarusellen | Håll zonen | 49.0 % | 46.0 % |
| Månkarusellen | Samlarkamp | 51.0 % | 51.0 % |
| Brunnarna | Erövra flaggan | 61.0 % | 81.5 % |
| Brunnarna | Samlarkamp | 57.0 % | 57.0 % |
| Brunnarna | Boll | 54.5 % | 66.0 % |
| Vågskålen | Erövra flaggan | 51.5 % | 66.0 % |
| Vågskålen | Håll zonen | 70.5 % | 67.5 % |
| Vågskålen | Samlarkamp | 52.0 % | 62.0 % |
| Fyrklövern | Strid | 90.0 % | 83.0 % |
| Fyrklövern | Boll | 67.0 % | 58.0 % |
| Fyrklövern | Håll zonen | 72.0 % | 70.0 % |

**The default team is more lopsided after, not less**, in every mode with fighting: the person's side wins 83–91 % of Strid. The O1 fixes did not even the sides; why the side of the neutral bot and Bruno gains was not traced. It is the playtest's question whether a person with Bruno as a teammate feels helped or finds the opponents weak; the setup's choice of who plays whom is not changed here.

## D3. The soak plays W8 (Defect)

**What was found.** `./gradlew soak` played the five duel levels with the old cannon-only bot in fighters, and so nothing of W8.

**What was done.** `SoakTest` keeps its thousand duels exactly as before, the same bot, levels, rule sets, seeds and report, so that their numbers compare with W6's and W7's, and then plays a second part with the game's own named bots (`TeamMatches.playGame`, `GameBots`):

- every team mode on each of its shipped levels, two against two and four against four, fighters as a team mode's free places fly them, medium, three minutes and first to three as the setup gives a team mode, twenty seeds each played with the teams in both orders (1 200 matches); the named bots turn with the seed, the teams alternate by place as the setup makes them;
- duels between every pair of ship classes, both sides one named personality, for each of the eight: the five duel levels under both rule sets, the start places and the levels medium and hard taking turns, forty duels a pair (1 920 duels).

Each W8 match is checked as the duels are (every number a number, no ship in play inside a wall, the match ends at its limit), and has a line in `matcher-w8.jsonl` beside `matcher.jsonl`: the level, mode, ships, seed, named bots, winner, scores, points by kind, deaths by cause (wall and body apart), objects taken, dropped and returned, bombs and mines let go, afterburner bursts, idle spells (a ship in play staying within 25 e of one place for 10 s), when the first point came, the longest spell without one and the share of time in a zone. The report, `build/soak/rapport.md`, gets a section "W8: the team modes and the classes" with a row per level, mode and size and a row per personality and class pair. The W8 part runs on four threads (`fysix.soak.threads`), each match on its own, so its results do not depend on the threads; `fysix.soak.w8seeds` sets its seeds. No test asserts its numbers beyond the checks: it is a log for the telemetry review.

**Run once** (`./gradlew soak`, 13 min 3 s at a load average of 3–6; a first run with six seeds took 10 min 4 s, and the seeds were raised to twenty for steadier rows). The duel part is W7's to the byte: `matcher.jsonl` is the gate's (`gate8/soak/matcher.jsonl`) byte for byte, 1 000 matches, 17 034 797 steps, 888 decided, 112 drawn, 321 at the limit, 0 problems. The W8 part: 1 200 team matches and 1 920 class duels in 285 s on four threads, **0 problems**. Its summary, by mode over the five levels (two against two / four against four; per match):

| Mode | At the limit | With no point | Points | First point (s) | Shot down | Wall or body deaths | Taken / dropped / returned | Bombs | Idle spells |
|---|---|---|---|---|---|---|---|---|---|
| Strid | 119 / 120 of 120 | 0 / 0 | 4.0 / 4.1 | 27 / 13 | 3.8 / 3.9 | 0.03 / 0.07 | – | 6.8 / 5.8 | 0.02 / 0 |
| Erövra flaggan | 13 / 1 | 4 / 27 | 2.5 / 1.3 | 67 / 75 | 4.1 / 11.3 | 0.09 / 0.17 | 5.8 / 2.7 / 1.8 and 6.9 / 5.1 / 3.0 | 10.6 / 19.7 | 0.05 / 1.32 |
| Boll | 7 / 1 | 34 / 81 | 1.2 / 0.44 | 73 / 91 | 8.0 / 15.3 | 0.12 / 0.41 | – | 12.6 / 20.4 | 0.68 / 0.09 |
| Håll zonen | 108 / 109 | 10 / 4 | 3.9 / 3.8 | 17 / 27 | 0.6 / 4.3 | 0 / 0.04 | – | 1.7 / 6.7 | 0 / 0 |
| Samlarkamp | 120 / 120 | 0 / 0 | 4.7 / 4.6 | 14 / 14 | 0 / 0.2 | 0 / 0 | 6.2 / 0 / 0 and 7.6 / 0.3 / 0 | 0.1 / 0.4 | 0 / 0 |

What the rows say beyond the probes: with four against four Boll scores less than with two (Brunnarna 31 of 40 matches without a goal, Dubbelstjärnan and Fyrklövern 24 and 26), and Erövra flaggan on Brunnarna with eight ships has idle spells, two a match (a ship staying put for ten seconds or more, by the probe's look the bases' defenders); Samlarkamp and Håll zonen on Månkarusellen end in 10–24 s at the setup's limit of three; Boll with eight ships has a wall or body death in 37 of 120 matches, every other mode in at most 18. The class duels give each class's share of its duels by personality, the same picture as D2 on other seeds: the Scout 4–5 % for Ada and Frej and 63–81 % for the others, the Bomber 89–90 % for Ada and Frej.

## Checks run

- **Reference sums did not move.** `DeterminismTest` (`0xf4e9a937045e0a77`) and `MatchDeterminismTest` (`0x67babce9189b0f90`) pass, run again with `--rerun` after the last change; the flight lab's sum after 120 s is `0x3109249f7b185a09`, as in `0090` (`./gradlew labb`). None of them flies the kit bot or a team mode; the old cannon-only `Bots.duel` and the computer's ships fly exactly as before (each change asks for the kit or a personality), which the soak's duel part shows to the byte.
- **Slow tests changed or touched, run one at a time:** `BotLadderTest` passes; `PersonalityTest` passes; `TeamBalanceTest` passes (478 s); `ClassBalanceTest` **fails** (D2); `EnemyLadderTest` passes (four tests, 43 s; the computer's ships fly as before).
- **`./gradlew quick`** passes, by the commit hook at each commit.
- **Not run:** the full `check` (render tests and every module's slow tests); nothing this round changes the renderer or another module's slow tests.

## What was not done, and why

- **The class balance (D2) does not hold** for any named personality; the proof fails and is left failing. Class tactics under the traits were not built; one tried (a floor under how near a bot closes in) did nothing. The question is the customer's (above).
- **`TeamBalanceTest` still flies the old cannon-only bot.** Making the plan's proof of the team sides fly the game's bots changes the proof; the analyst found the sides fair with the game's bots too (N2), and this round's soak and probe show the game's bots per row. Not changed without the customer's word.
- **The teams in Håll zonen do not contest each other's zone**, and Samlarkamp stays a race the teams run apart (N4): no task for going after the other team's zone or crystals was built.
- **Three captures in two minutes stay rare**, and the first point still decides most flag and ball matches (N3); Boll on Brunnarna is improved but still the least scoring row. The levels were not changed.
- **Crash deaths by an enemy's bomb** count against a level's bound, as W6's test counts every death against a wall or a body; the bots do not dodge bombs. The bound holds with them counted.
- **The default team for one person** (N5) is more lopsided than before; the setup's seating was not changed.
- **`BotLadderTest`'s margins are thin** in two cells (Dag at easy 3 of 40, the bound; Cleo's hard step 23 of 40); on other seeds the bounds held (above). The test keeps W6's sample of two seeds.
- The probes stay outside the repository (`telemetri-w8/`, `botprobe/` in the session's scratchpad).

## Questions for the customer and the playtest

1. **D2.** Which of (a)–(c) above for the class balance under the named personalities?
2. **Cautious bots.** Play a duel against Cleo (seat 3) on Tvillingarna and Gruvan. She now backs off to a clear place and fights; does she read as careful, or as shy? Among bots, 35–39 of her 40 ladder duels at each step still ran to the clock.
3. **Håll zonen on Månkarusellen.** The bots now ride with the moons and hold their zones; at the setup's limit of three points a match is over in about ten seconds, and each team holds its own zone. Which limit and length, and should bots contest the other team's zone?
4. **Boll and Erövra flaggan.** Do matches against the bots now feel alive on Brunnarna and Vågskålen? Bots score a goal on Brunnarna in about half the matches of two minutes, and a flag match against bots seldom reaches three.
5. **The default team** (N5): with Bruno as a teammate a person's side wins 83–91 % of Strid among bots. Does it feel too easy?
6. **Bombs.** The game's bots now drop a bomb only when they are outside its blast, a quarter to a third as many as before. Do they still feel dangerous with bombs?

## What only a person can judge

Whether the cautious bots read as characters, whether the team modes are fun against these bots, whether a ship lifting the ball off Brunnarna's floor or settling onto a planet to return a flag looks like a pilot or a glitch. I cannot watch the game; these are for the playtest.

## Addendum, 2026-12-10: the gate's architecture review, round 2

The architecture review of the gate, round 2 (`gate8/reports/arkitektur-runda-2.md`, on `8d1a7ce`), found that documents and Javadoc had not followed this note (D1, D2), and that a personality's effects could reach the new bot values with no bound (N3). What changed:

**D1, the documents.**
- `docs/arkitektur/granssnitt.md`: the `FormatVersion` row says bots 4 (`0088`, `0092`), not 3. The `PersonalitiesDef` row no longer says a cautious bot backs off only while the gap closes, the variant this note measured and left (item 4 above); it says what `DuelBot` does: with `s = keepAway × (2 × caution − 1)` the keep distance is `s` of the distance the bot closes in to (`closeIn` of its firing range), and the bot backs off from a target that closes in within the keep distance, and from one nearer than `s` of the keep distance whatever the target does (`DuelBot.java`, the attack's keep-away). The `Bot`, `Bots` row gets the kit bot's three changes (D2 below).
- `docs/arkitektur/moduler.md`: the `format` row names tuning 8's `mode.dryTime` (`0090`).
- `StandingsChecks`' refusal of `keepAway` now reads "a share of the distance a bot closes in to (closeIn of its firing range), 0 to 1", not "a share of the firing range".

**D2, `Bots.duel` with the kit.** Its Javadoc now says what the kit bot does since this note: it lets no bomb or rocket go when, coasting on its own predicted path, it would itself lie within the blast's reach where the bomb meets the target or where the bomb's life ends (item 2); it lights the afterburner only while closing slower than its approach speed (`approachSpeed` times its level's eagerness) and while its tank holds more than `BotsDef.Behaviour.burstAbove` of the most it has had (item 1); and, below `refuelBelow` of its tank with no pad of its team that gives fuel, or after giving up its trip to one, it neither dodges fire nor gives gas to close in (item 3). It also says the shield pulse waits for a shield of at least the share below which the bot dodges, as the code has done since `0080`. `Bots.rival`'s Javadoc adds that a cautious bot does not back off while it saves its fuel. No signature changes.

**N3, a personality's scaled values.**
- **Whole numbers are not effect targets.** `StandingsChecks.traitValues` offered every `double` of `BotsDef.Behaviour` and `Level`, so a personalities file could scale `defendEvery`, a count of ships that `TeamTasks.defends` cuts to a whole number with `(int)`. It now leaves it out, and the refusal says "a number of the bots' data that is not a whole one". `defendEvery` is the only whole number among them: the other `double` values are lengths, times, speeds, gains, angles and shares, and `reactionTime`, which `DuelBot` rounds to steps on purpose. Test: `StandingsFormatTest.theNamedOpponentsHaveTraitsAndEffectsOnTheBotsNumbersOnly` refuses an effect on `defendEvery` (FX_R12.09; run before the change and seen to fail, then passing).
- **Shares above 1 are kept, not clamped.** A personality may carry a share past the bound the bots' format sets on its file, and the bot flies by it: Cleo's `dodgeBelow` about 1.05 (she dodges whatever her shield, and never sends a shield pulse), the hard level's `eagerness` about 1.6 for Frej, 1.46 for Ada and 1.1 for Bruno and Gry (Ada and Frej also above 1 at medium). Clamping them would change how the shipped bots fly and move this note's measurements. `PersonalitiesDef`'s Javadoc now lists what each share above 1 means: `dodgeBelow`, `refuelBelow`, `repairBelow`, `serviceUntil`, `closeIn`, `burstAbove` (never lights the afterburner), `ballWait`, `hookReach`, `ballGuard` and `eagerness`. Each was read in `DuelBot` and `TeamTasks`. The two values above 1 with the shipped data are `dodgeBelow` and `eagerness`; the rest are what a changed file would get.
- **Test:** `PersonalityTest.everyNamedOpponentFliesByFiniteValuesAboveNothingAndTheWholeNumbersAsTheDataHasThem` (ai, fast) scales the shipped bots' data, `behaviour` and each level, for each of the eight named personalities, and asks that every value is finite, above nothing where the data's is (the hard level's `aimError` stays 0), and that `defendEvery` is unchanged. Fault planted: an effect of 1.6 on `defendEvery` added to the shipped effects in the test; caught ("Ada, defendEvery: 3.0 becomes 4.369354087262593, a whole number"). It carries no requirement tag: it guards the data, it does not show a requirement.
- **No shipped bot changes.** `assets/data/personalities.json` names no `defendEvery`, and the scaling code is unchanged, so every named bot flies by the same values as before. The reference sums did not move: `DeterminismTest` (`0xf4e9a937045e0a77`) and `MatchDeterminismTest` (`0x67babce9189b0f90`) pass, run with `--rerun` after the change. Neither flies a named personality, so they show only that nothing else moved.

Not done: the review's build rule for D1 (a test that reads `granssnitt.md`'s `FormatVersion` row against the constants) was not built.

## Addendum, 2026-12-10: the gate's requirements audit, round 3

The requirements audit of the gate, round 3 (`gate8/reports/krav-runda-3.md`, on `8d1a7ce`), found that faults on the game's bot passed every fast test and were caught only by slow ones in `check`: K19, D1 and K31 on the personality (its note N1, round 2's N1 not closed), B1 on the level (N2); and that this note's D5 rules had no test at all (N8). Its defect D1 (`granssnitt.md` described the rejected keep-away) and its note N7 (`StandingsChecks`' stale `keepAway` message) were already fixed in `d4fbe8f` (the addendum above). This round adds fast tests in `quick`; no production code changes, and no seam was needed.

**Tests added.**

| Test | Module | Tag | What it shows |
|---|---|---|---|
| `PersonalityTest.theGamesNamedOpponentFliesTheValuesItsPersonalityGivesItAtItsLevel` | ai | FX_R12.09 | `Bots.rival` of each of the eight named opponents, at each level, flies step for step for 4 s as a `RivalBot` over a kit `DuelBot` built from `Personalities.behaviour`/`level` of that personality and level and `PersonalitiesDef.keepAway(who)`; and each one but the neutral Dag flies otherwise than the neutral `Bots.duel` at some level, so the scene tells the values apart (1.9 s) |
| `PersonalityTest.aCautiousBotBacksAwayFromATargetTooNearWhereANeutralOneHoldsItsGround` | ai | FX_R12.09 | A target standing 350 e off: a bot of caution 1 moves back more than 100 e in 3 s, and 50 e more than a neutral bot (which drifts back by its recoil only), at medium (−138 against −57 e) and hard (−248 against −52 e). The easy level is left out: there the cautious bot keeps 360 e, too little to tell from the drift (0.5 s) |
| `PersonalityTest.anAggressiveBotOpensFireOnAFarTargetSoonerThanANeutralOne` | ai | FX_R12.09 | A target standing 1 200 e off: a bot of aggression 1 fires within 3 s at each level and before the neutral one (steps 216, 0, 0 against never, 234, 138) (0.4 s) |
| `BotLevelInTheGameTest.eachBotOfAMatchFliesTheLevelChosenForItsSeat` | client-core | FX_R12.04 | A `GameMatch` of two bot seats the setup names no one (so neutral), at each of the three levels: the controls the match takes from each, step for step for 5 s, are those of `Bots.duel` with all its kit at the level chosen, the seat's class, seeded by the slot as the game seeds it (2.5 s, most of it reading the game's data) |
| `TeamBotsTest.aCautiousBotComesDownNearTheFloorToHookTheBallLyingThere` | ai | none | Boll on Brunnarna: Cleo, whose caution gives the widest margin, hooks the ball lying on the floor within a minute at each level (22–39 s) (1.0 s) |
| `TeamBotsTest.aBotTouchesAFlagLyingOnAPlanetsSurfaceAndTakesIt` | ai | none | Vågskålen with team 1's flag and base moved onto the planet's surface: the game's bot (Dag, medium) takes the flag within 30 s (it does in 10.4 s) (0.4 s) |
| `TeamBotsTest.aBotCarryingAFlagDodgesFireWithItsShieldFullWhereWithoutTheFlagItTakesTheShot` | ai | none | In the same scene, a shot added from above (`AlteredView`), the shield full: on the way to the flag the bot does not dodge; carrying it, it dodges at every fourth step of 5 s where it is not keeping out of a crash (1.1 s) |

The D5 tests carry no tag. FX_R09.09 asks that free places of the multiplayer modes can be filled with bots; these show how a bot plays a ball or a flag that lies on a surface and how a carrier flies, not that a place is filled, and no other requirement's text names these rules.

**Faults planted**, each alone, from the file as committed, put back after; the module's fast tests run (`:ai:test`, and `:client-core:test --tests '*BotLevelInTheGameTest'` for the personality and level faults):

| Fault | Where | Result |
|---|---|---|
| K19: `Bots.rival` builds its duel bot and keep-away from `NEUTRAL`, keeping name and traits | `Bots.rival` | **caught in quick** by all three new `PersonalityTest` tests ("Ada at easy"; "medium: the cautious bot moved −56.9, the neutral −56.9"; "easy: first shots at steps −1 and −1") |
| D1: the cautious bot never backs off (`keepAway > 0` → `keepAway > 1`) | `DuelBot`, the attack's keep-away | **caught in quick** by the caution test ("medium: the cautious bot moved −56.9, the neutral −56.9"; at the first scene tried, 400 e, by −62 against −35) |
| K31: aggression has no effect (`Bots.rival` scales by `(who.name, 0.5, who.caution)`) | `Bots.rival` | **caught in quick** by the values test ("Ada at easy") and the aggression test ("easy: first shots at steps −1 and −1") |
| B1: `Bots.rival` flies every level as medium | `Bots.rival` | **caught in quick** by `BotLevelInTheGameTest` ("easy, step 0") and the values test ("Ada at easy") |
| B1′: `GameMatch` passes `"medium"` to `Bots.rival` instead of the seat's level | `GameMatch` | **caught in quick** by `BotLevelInTheGameTest` ("easy, step 0"); `RivalsInTheGameTest` and `GameSessionTest` (whose level test reads the recording's header) pass |
| P1: no touch at the ball's waiting place (`f.touch` given a reach of −1) | `TeamTasks.ballTask` | **caught in quick** by the ball test ("easy: … the ship's lowest 104.7"). The first version flew Dag, medium: it hooked the ball with or without the rule (34.5 s and 38.3 s), so it was changed to Cleo, who in a probe of 90 s at each level never hooked it without the rule (3 of 3; 9 of the 24 personality and level pairs in all), and always with it |
| P2: no touch for a flag (it cruises to it, as before `0092`) | `TeamTasks.toTouch` | **caught in quick** by the flag test, and by the carrier test, which needs the flag taken |
| P3: a flag's carrier dodges only below its shield's share, as before | `DuelBot.dodge` | **caught in quick** by the carrier test ("with the flag, step 308: expected AVOID_SHOT but was TASK") |

Each test passes with the code as committed. The reference sums did not move (no production code changed): `DeterminismTest` `0xf4e9a937045e0a77` and `MatchDeterminismTest` `0x67babce9189b0f90` pass in `quick`.

**Not shown by these tests.** The scenes are single ones on one seed each: they show that the rules act, not how much they score over many matches, which stays with the slow `PersonalityTest`, `BotLadderTest` and the probes above. The caution test uses a bot of caution 1, not a shipped personality (Cleo, caution 0.9, backs off in the same scene at hard but not at medium, where her keep distance is shorter); the values test covers the shipped ones. Whether the bots read as their characters stays with the playtest.

## Addendum, 2026-12-10: D2 and `0093`

`0093` takes D2's choice (a) as the lead builder's reading, open to the customer: `ClassBalanceTest` asserts the 35–65 % band for the game's neutral pilot (Dag, both traits ½) alone, and reports the eight named personalities in `ai/build/bots/klasser.md` without asserting them. The hull and shield of the Scout, the Bomber and the Defender were retuned in the ship files against this note's bot; the neutral pilot's six pairs now lie within 40.0–56.3 % on the test's seeds, and 18 of the 48 personality pairs lie outside the band (25 in D2's table "after"). D2's question, whether the band must hold for every named personality, stays open; `0093` has the tables.

## Correction, 2026-12-10: a test's time

The addendum of the requirements audit's round 3 gives `BotLevelInTheGameTest` 2.5 s. Its builder measured about 3 s alone and 8.1 s inside the commit hook's `quick`, under another build's load.

## Addendum, 2026-12-10: question 3 and `0096`

Question 3 asked whether bots should contest the other team's zone in Håll zonen. It has no answer from the customer. The telemetry review's round 2 found two of the mode's three levels without a contest among bots: on Vågskålen a quarter of two-against-two matches ended 0–0 (D1), and on Månkarusellen the teams never came within 1,530 e (D2). `0096` makes the bots contest, as the lead builder's choice, open to the customer: a bot that shares its zone with a ship it cannot shoot at goes round the zone toward it, and of a team of two or more one in each `defendEvery` holds while the others go to the zone the other team holds alone. The test `TeamBotsTest.inHoldTheZoneOnTheMoonCarouselTheGamesBotsKeepPaceWithTheMoonsAndHoldTheirZones`, named in this note, now flies one against one, where no bot contests; `0096` says why. The question stays open.
