# 0093 The class balance at the W8 gate

**Status:** in force. 2026-12-10, wave W8, the gate. Written in English at the customer's request. Changes no `api` package and no file format: values of three ship files (`assets/data/ships/scout.json`, `bomber.json`, `defender.json`; ship format 4 as before) and the proof `ClassBalanceTest`. Its reading of the plan's proof is the lead builder's, open to the customer (below).

## Context

W8's plan (`docs/genomforandeplan.md`, "W8 Lag, lägen och skepp") has the automatic proof "Dueller mellan skeppsklasser ligger inom 35–65 %". `0080` showed it with `ClassBalanceTest` (module `ai`, tag `slow`, marked FX_R03.04): the duel bot with all its kit and no personality, after the class values were tuned in the data files. `0092` (D2) made the proof fly the bots the game fields (`GameBots`) and asked for the band for every one of the eight named personalities. With `0092`'s bot fixes (O1) the test failed: 25 of 48 pairs outside the band, no personality holding all six, the neutral one included (the Scout won 77.5 % of its duels with the Defender on the test's seeds). `0092` left the question to the customer: (a) the proof is for the neutral pilot only and the classes are retuned; (b) class tactics under the traits later, and the band waits; (c) the band is judged by the play test.

## Decision

### The reading of the proof (the builder's, open to the customer)

**The plan's proof is read as `0080` first showed it: duels between the classes flown by the game's neutral pilot.** That is `0092`'s choice (a). It is the lead builder's reading, not the customer's answer: whether the band must also hold for every named personality is still `0092`'s question D2, and stays open (below).

**The neutral pilot is Dag.** The personalities' file (`data/personalities.json`) gives Dag aggression ½ and caution ½. A trait of ½ multiplies every value it touches by `factor^0` = 1, and the keep-away is `keepAway × (2 × caution − 1)` = 0 (`PersonalitiesDef`'s Javadoc), so Dag flies exactly as the bots' data says: as `PersonalitiesDef.NEUTRAL` does, which `PersonalityTest` shows flies step for step as the duel bot with all its kit. Dag is chosen over the unnamed `NEUTRAL` because he is a bot the game fields (the fourth seat of a duel, any place in a tournament or a team mode), so the proof flies a bot a player meets. The test checks that Dag's two traits are ½ before it plays, so a change to Dag's traits fails it by name instead of quietly testing another pilot.

### The test, split

`ClassBalanceTest` has two tests, both in `slowTest`:

- **`eachPairOfShipClassesWinsBetweenAThirdAndTwoThirdsOfItsDuelsWithTheGamesNeutralPilot`** (`@Krav("FX_R03.04")`, as before): the six class pairs flown by Dag on both sides, 40 duels a pair as `0080` describes them (the five duel levels, Modern and Klassisk with a 180 s limit, both start places, two seeds, one with both bots at medium and one at hard; each class with all it carries, the afterburner and full magazines; a draw counts half), seeds unchanged. Each pair's share must lie within 35–65 %. Its table goes to `ai/build/bots/klasser-neutral.md`. About 24 s.
- **`theClassDuelsOfEveryNamedPersonalityAreReported`** (no requirement): the same 40 duels a pair for each of the eight named personalities, written to `ai/build/bots/klasser.md`, for the customer's question. It asserts only that every pair was played 40 times; the band is not asserted. About 5 minutes (295 s); it plays Dag a second time, which costs 24 s and keeps the two tests apart.

### The class values, retuned against the neutral pilot

Only hull and shield points changed. They do not enter a ship's mass (`ShipDef.totalMass` is the bare mass and the fuel), so no acceleration, turn rate or lift-off moves. Every change moves the value toward chapter 3's table (`kravspecifikation.md`), read as `0080` reads it (shields halved, as the Fighter's 100 is its 50); in brackets the table's value.

| Class | Value | Old (`0080`) | New | Table |
|---|---|---|---|---|
| Scout | hull | 90 | **80** | (60) |
| Scout | shield | 60 | **50** | (20) |
| Bomber | hull | 180 | **165** | (160) |
| Defender | hull | 180 | **210** | (300) |

Everything else in the three files is as it was, and the Fighter is untouched. The Scout's engine stays at `0090`'s 2 150.

How it got there, in four rounds on the test's own seeds and five more sets of seeds (each 40 duels a pair, 240 a pair in all; a temporary probe outside the repository that calls the test's `duel`): Scout 80/45 and Bomber 165 swung the Scout from too strong to too weak against the Fighter (42.5 % over three sets) and left the Defender the weakest class; Scout shield 50 and Defender hull 200 gave every pair 53–56 % for the first class named, an even slope Scout > Fighter > Bomber > Defender; Defender 220 tipped it the other way against the Defender's opponents (45.2 % Scout v Defender, 46.7 % Fighter v Defender); 210 is the middle.

### The neutral pilot's table, before and after

A's share of its duels, a draw half; outside 35–65 % in bold. "Test seeds" is the asserted test (40 duels a pair); "240 duels" is the mean over the test's seeds and five more sets (`1000 × pair + base`, bases 500 000, 900 000, 1 300 000, 1 700 000 and 2 100 000), same values.

| Pair | Before, test seeds | Before, 240 duels | After, test seeds (W–L–D) | After, 240 duels | After, lowest and highest set of 40 |
|---|---|---|---|---|---|
| Scout v Fighter | 60.0 | 64.8 | 56.3 (21–16–3) | 52.5 | 40.0 – 62.5 |
| Scout v Bomber | 63.8 | **67.3** | 42.5 (15–21–4) | 52.9 | 40.0 – 65.0 |
| Scout v Defender | **77.5** | **71.0** | 40.0 (16–24–0) | 49.8 | 40.0 – 58.8 |
| Fighter v Bomber | **33.8** | 42.5 | 52.5 (19–17–4) | 51.9 | 47.5 – 55.0 |
| Fighter v Defender | 51.3 | 57.9 | 48.8 (18–19–3) | 50.4 | 45.0 – 55.0 |
| Bomber v Defender | 63.8 | **66.2** | 52.5 (15–13–12) | 52.7 | 46.3 – 60.0 |

(`0092` printed the before row as 60.0, 63.7, 77.5, 33.8, 51.2, 63.7: the same duels, 25.5 of 40 rounded the other way.)

**What the margin is.** On the test's seeds the nearest pair is the Scout against the Defender, 40.0 %, five points inside the band; the farthest from even is the Scout against the Fighter, 56.3 %. Over 240 duels every pair lies within 49.8–52.9 %. A share of 40 duels has a standard error of about 8 points, so one set of 40 can land near an edge by chance even at an even match: of the 36 sets of 40 after, the lowest was 40.0 and the highest 65.0 (the Scout against the Bomber on one set, on the edge). The test's seeds are fixed, so it does not flicker; a change to the bots or the levels can tip a pair, as `0092` says of the ladder.

### The named personalities after (data for the customer's question)

`theClassDuelsOfEveryNamedPersonalityAreReported`, the test's seeds, with the new values (W–L–D, A's share):

| Personality | Scout v Fighter | Scout v Bomber | Scout v Defender | Fighter v Bomber | Fighter v Defender | Bomber v Defender | Outside | On the clock |
|---|---|---|---|---|---|---|---|---|
| Ada | **2–38–0, 5.0** | **0–40–0, 0.0** | **2–38–0, 5.0** | **11–28–1, 28.7** | 20–20–0, 50.0 | **34–5–1, 86.3** | 5 | 9 of 240 |
| Bruno | 20–19–1, 51.2 | 17–20–3, 46.3 | 21–16–3, 56.3 | 20–18–2, 52.5 | 13–21–6, 40.0 | 20–12–8, 60.0 | 0 | 36 |
| Cleo | **29–0–11, 86.3** | **17–3–20, 67.5** | **2–18–20, 30.0** | 8–4–28, 55.0 | **3–24–13, 23.8** | **3–18–19, 31.3** | 5 | 216 |
| Dag (neutral) | 21–16–3, 56.3 | 15–21–4, 42.5 | 16–24–0, 40.0 | 19–17–4, 52.5 | 18–19–3, 48.8 | 15–13–12, 52.5 | 0 | 43 |
| Esme | 18–9–13, 61.3 | 21–9–10, 65.0 | 18–16–6, 52.5 | 15–17–8, 47.5 | 14–19–7, 43.8 | 15–10–15, 56.3 | 0 | 103 |
| Frej | **4–35–1, 11.3** | **0–40–0, 0.0** | **1–39–0, 2.5** | **8–32–0, 20.0** | 19–20–1, 48.8 | **31–6–3, 81.3** | 5 | 6 |
| Gry | **28–7–5, 76.3** | **21–7–12, 67.5** | 19–15–6, 55.0 | 16–14–10, 52.5 | **3–32–5, 13.8** | 12–18–10, 42.5 | 3 | 105 |
| Holger | 19–21–0, 47.5 | 17–23–0, 42.5 | 24–13–3, 63.7 | 17–20–3, 46.3 | 25–13–2, 65.0 | 21–13–6, 60.0 | 0 | 23 |

18 of 48 pairs lie outside the band, against 25 before (`0092`'s table "after"); Bruno, Dag, Esme and Holger hold all six, against none before. The aggressive pair (Ada, Frej) is as `0092` found it: their Scout loses nearly every duel and their Bomber beats the Defender eight or nine times in ten. The cautious pair (Cleo, Gry) still has the Fighter beating the Defender three or four times in four, and Cleo's duels run to the clock in 216 of 240. The values were not tuned against these rows. That class values alone could not even them without unbalancing the neutral pilot is my judgement, not shown: the same pair on the same seeds goes 0–40 for Ada and 15–21–4 for Dag, and this round's changes moved Dag's Scout against the Bomber from 63.8 to 42.5 % while Ada's went from 5.0 to 0.0 %.

## Consequences

- **FX_R03.04** stays `klar`: its test for the plan's band passes with the neutral pilot, and the 25 % is shown by `ClassValuesTest` and `ClassesAsFlownTest`, which pass unchanged (no acceleration or turn rate moved). The requirement's own text does not name the band; the band is the plan's proof.
- **Lift-off** is unchanged: no mass or engine moved, and the game still opens with every shipped level judged with every class (`GameData`; the client-core tests that open the game pass, `TeamClassesGameTest`'s Bomber refused on a level of 140 e/s² too).
- **Reference sums do not move:** `DeterminismTest` `0xf4e9a937045e0a77` and `MatchDeterminismTest` `0x67babce9189b0f90` pass, and `./gradlew labb` gives the state sum `0x3109249f7b185a09` after 120 s. None of them flies the Scout, the Bomber or the Defender. The lab's scene `vapen-w8` flies a Scout and a Defender; its numbers are as before (the missile's turn 0.06 of its rate, 105.9 e above the surface, the beam level and 40 damage), for a hull or shield point changes none of them.
- **Images.** The display shows a player's hull and shield as numbers ("Skrov {0}   Sköld {1}"). `game-classes.png` (`RenderProbe`, player 1 a Defender, player 2 a Scout) therefore shows the new numbers. It has no installed reference yet (`GameRenderTest` skips it until the image review approves its first one, `0089`), so no reference image moves; the image to be reviewed changes. `game-setup-bomber.png` shows the setup's rows (class, equipment, mines), not hull or shield, and should not move. Not rendered here.
- **No code of the bots changed,** and no tactics by class: data only.

## Checks run

- **`./gradlew spotlessApply kravGenerate quick`** passes, and the commit hook ran `quick` again at the commit (`94182ac`). It holds `ClassValuesTest` and `ClassesAsFlownTest` (FX_R03.04's 25 %), `DeterminismTest`, `MatchDeterminismTest`, `LabTest`, `DuelBotKitTest`, `TeamKitTest`, and the client-core tests that open the game with every shipped level judged with every class (`ClassesGameTest`, `TeamClassesGameTest`, `GameSessionTest`, `WavesGameTest`).
- **`./gradlew labb`**: the state sum after 120 s is `0x3109249f7b185a09`, as in `0090` and `0092`; `vapen-w8`'s numbers as above.
- **`./gradlew :ai:slowTest --rerun`, the whole task, hung.** Started at 05:03 at a load average of 5–18, with other builds on the machine. By 05:12 four of its five classes had written their reports (`stege.md`, `klasser.md`, `klasser-neutral.md`, `fiender.md`, `personalities.md`), each the same as in the runs below save the line of seconds; `TeamBalanceTest` never wrote `lag.md`. The run then stood with no CPU for 9 h 41 min while the disk fell to 731 MB free (the machine swapping), until the lead builder stopped it; it wrote no test results, so it gives no verdict. Why it hung was not traced: low disk and swap under a load of up to 88 is the likeliest cause, not shown. On the lead builder's word the whole task was not run again; each class was run alone instead (`./gradlew :ai:slowTest --tests … --rerun`, one at a time, the free disk checked before each, 5.7–8.6 GB):

| Class | Result | Time | What it gave |
|---|---|---|---|
| `ClassBalanceTest` | passes (2 tests) | 6 min 6 s (neutral 43 s, eight personalities 321 s, at a load average falling from 63 to 10) | the tables above, the same duel for duel as the first run (24 s and 295 s at a lower load) |
| `BotLadderTest` | passes (2 tests) | 1 min 24 s (82 s in the test) | `0092`'s table "after", every cell the same; it flies fighters only |
| `PersonalityTest` (its slow test) | passes | 6 s | `0092`'s numbers: the cautious bot fires from 543 e against 447, two cautious bots 6.6 % at close quarters against 14.9 %, the aggressive bot 76.2 shots a duel against 37.7 |
| `EnemyLadderTest` | passes (4 tests) | 45 s | the computer's ships, no player class |
| `TeamBalanceTest`, last and alone | passes | 8 min 49 s (527 s in the test) | team 0's share 47.6–54.0 % on every row, `0092`'s rows; it flies the cannon-only bot in fighters |

## What was not done

- **The band for every named personality** (`0092`, D2 (b) and (c)) was not built or judged: no class tactics under the traits, and the play test has not been run. The table above is the data for that question.
- **The values were tuned against one seed set's luck as little as possible**: the means over 240 duels were the target, not the test's 40; the test's seeds were not changed.
- **Weapons** were not touched; only hull and shield points of three classes.
- **The flight-lab judge and the image review** were not called in this round; the lab report and `game-classes.png` are for them.

## What only a person can judge

Whether the Scout at 80 hull and 50 shield still feels quick and worth choosing, or simply fragile; whether the Defender at 210 hull feels tough enough for its slowness; whether the classes are fun against each other when people fly them, as the bots' shares say nothing about feel. I cannot play the game; that is the wave's human check, four people playing every mode.

## Question for the customer

1. **`0092`'s D2, still open:** is the plan's band for the neutral pilot only (this note's reading), or must it also hold for every named personality, either by class tactics under the traits (b) or by the play test (c)?
2. **The values:** the three changes move toward chapter 3's table but stay far from it (the Scout's shield 50 against 20, the Defender's hull 210 against 300). Acceptable, with `0080`'s first question?
