# 0092 The W8 gate's bot fixes

**Status:** being written, 2026-12-10, wave W8, the gate. Written in English at the customer's request. Changes `format.api` and a file format: bots format 4 (`BotsDef.Behaviour.burstAbove`, `FormatVersion.BOTS`), and the meaning of one value of the personalities' file (`keepAway`, below; the format version stays 1). No `ai.api` signature changes; `Bots.rival`'s Javadoc says what a cautious bot now does.

## Context

At W8's gate the telemetry analyst (`telemetrianalytiker`, report of 2026-12-10 on `46a4392`) found that the bots the game fields, the named opponents of `Bots.rival` that `GameMatch` makes, are not the bot the proofs fly (`Bots.duel` with the cannon only, or with the kit but no personality), and that they fail W6's two bot proofs: one Obstacle (O1), three Defects (D1–D3) and notes N3–N6. The level review (`ban-och-uppdragskritiker`) found Boll on Brunnarna almost goalless with the game's bots (D5). This note records what this round did with O1, D1, D2, D3, D5/N3 and N5.

The method: the proofs were first made to fly the bot the game makes (`GameBots`, a test helper that builds a bot as `GameMatch` does: `Bots.rival` with the shipped bots' and personalities' data, all the game's weapons in the game's order, and a pilot of the class with the setup's default equipment, the afterburner, and full magazines; the game seeds a bot by its slot, the tests by the duel, so that no two duels fly alike). Each changed test was run on the code as it was (`32a54f4`) and seen to fail; then the bot was changed until it passed. Faults were planted alone on the finished code, each from a copy of the file, and the file put back after.

All measurements below were made on this machine at load averages of 13–40, by the tests themselves or by probes outside the repository built on the analyst's (`telemetri-w8/probe`, reused and extended: `LadderRun`, `LadderSeeds`, `CrashProbe`, `ClassRun`, `ClassSeeds`, `TeamRun`, `TeamTrace`, `DuelTrace`). "Before" is `32a54f4` (the analyst's `46a4392` plus `0088`–`0090`; the fighter's duels did not change between them, the Scout's engine did).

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

For each death against a planet or a wall the probe logged the 2 s before it. In 120 duels of the neutral bot: 14 of 21 crash deaths came with an **empty tank** (the ship was dry and could not keep out of a crash), and most of the rest within 1.5 s of a bomb's blast at 8–20 e from the ship, its own bomb's in most of them. Where the fuel went, per duel of two ships: the afterburner 105–157 fuel (it burns 20 a second, twenty times the engine; the bot lit it again at every thought while closing in, down to half the tank), crash avoidance 33–65, dodging 8–35, the attack's gas 39–73. Of the cautious bots, Cleo's traits gave `closeIn` 1.20 (she stopped closing in beyond her own firing range, so two Cleos never fired) and `dodgeBelow` 1.05 (she dodged every shot whatever her shield), and the keep-away flew her at full thrust away from her target with no look at the scenery, ahead of the duel bot's own crash avoidance.

### What was done

All in `DuelBot` unless said; the duel bot of the computer's ships and the cannon-only `Bots.duel` fly as before (each change below asks `orders.abilities()`, true only for the bot with all its kit, or applies only to a personality), so `MatchDeterminismTest`, the soak's duels and every enemy test fly as before.

1. **The afterburner** is lit only where the attack gives gas anyway (closing slower than its approach speed), and only while the tank holds more than `burstAbove` of the most it has had: 0.8, in the bots' data (below). Before: at every thought while closing, down to half the tank.
2. **Bombs:** the kit bot lets a bomb go only when, coasting, it would be beyond the bomb's blast reach both where the bomb meets the target and where the bomb's life ends. A milder rule (let it go unless its own wave would throw it into a wall, a body or the edge, by the wave's impulse over its mass) was tried; it kept more bombs and let more ships die (below).
3. **Fuel:** a kit bot low on fuel (below `refuelBelow` of its tank) with no pad to fill up at, or that gave up its trip to one, saves its fuel for keeping out of a crash: it neither dodges nor gives gas to close in or back off.
4. **The keep-away** moves from `RivalBot` (which replaced the duel bot's controls after it had chosen them, at every step, with full thrust away from the target) into the duel bot's attack, below keeping out of a crash and dodging fire. With `s = keepAway × (2·caution − 1)` and the keep distance `s` of the distance the bot closes in to (`closeIn` of its firing range), a cautious bot backs off while the gap to its target closes within the keep distance, and whatever the gap does within `s` of the keep distance: a bot of the most caution always within its keep distance (`PersonalityTest`'s cautious bot), Cleo (`s` 0.8) only once her target is nearer still. It backs off only to a clear place (in the field, not in or within its margin of a wall or body, in sight) on its own side of the target at the keep distance, at most at the cruise speed and making up for gravity, as it flies to any place; otherwise it stands and fights. Two variants were measured and left: backing off whenever within the keep distance (the harder Cleo, whose firing range is longer, then backed off where the easier one fired: hard beat medium in 43 % of 120 duels on other seeds) and backing off only while the gap closes (`PersonalityTest`'s two cautious bots then spent 17.8 % of their time within 400 e, against 8.9 % allowed). The keep distance had been a share of the firing range; as a share of where the bot stops closing in, it never lies beyond where the bot fires. `keepAway` goes from 0.7 to 1 in `data/personalities.json` (the bound is 0 to 1); `PersonalitiesDef`'s Javadoc says what it means now; the file's version stays 1.
5. **The personalities' effects on `closeIn`** (`data/personalities.json`): aggression's factor 0.4 → 0.6, caution's 1.5 → 1.2. With the old factors a bot of little aggression had `closeIn` above 1 (Cleo 1.20, Esme 0.96) and stopped closing in before it could fire; now the eight bots lie between 0.36 (Frej, Ada) and 0.85 (Cleo). `PersonalityTest`'s scaling test asserts the new factors. The dodge factors were left as they were: making them milder did not change the outcome (probe runs, not kept).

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
