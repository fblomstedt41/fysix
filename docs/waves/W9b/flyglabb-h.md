# Flight-lab judge, W9b part H: bots that sling and curve their shots (FX_R12.05)

Reviewed: commit `2e9c756d` against its parent `80285cde`, run at the merge `e7112844` (detached, branch w9b-h), with `docs/adr/0119`. The merge adds part G's ship editor and nothing that touches the bots. My HEAD runs reproduce the ADR's "after" numbers to the count.

**Verdict.** What the ADR says about the code is true in every case I ran:

- `easy` and `medium` fly exactly as before.
- The hard bot chooses slings and is given the sling stunt and bonus while it flies them, about 39 times per 16 duels, far above the limit of 20.
- It finds bent shots round a planet in the way, and hits with them.
- Every "before/after" table in the ADR (series, `BotLadderTest`, `ClassBalanceTest`) reproduces exactly. I got the "before" numbers by planting the hard level's old data (`aim: path`, `slings: false`) into format 5.
- The lab's state sum is unchanged.

The weak point is the measured limit for bent hits:

- **M = 4** sits inside the spread that any small change produces. Three of the eight neighbouring settings I tried give 3 and fail the test.
- The ADR's reason for raising `curveSpan` from 1.05 to 1.3 does not hold up. It says a wider search finds a heading that 1.05 missed. The count is not monotone in the span, and the shipped span with a denser search gives 3. The 7 hits at the shipped values are a lucky draw.

I found no **Hinder**, one **Brist** (B1) and seven **Noteringar**.

## How it was checked

- **Code read.** The whole diff in `ai` (`DuelBot`, `CurvedAim`, `Orders`), `BotsV4ToV5`, `DataChecks.tricks`, `bots.json`, and the tests `BotTricksTest`, `BotTricksSeriesTest` and `BentShots`. In context I also read `DuelBot.aimAt`/`byPath`/`mayFire`/`push`, `Personalities.scaled`, `Bodies.pull`/`escapeSpeedAt`, the cannon and the four player classes, and the bodies of the duel maps.
- **Lab.** `./gradlew labb` gave exit 0, 103 of 103 `krav` rows, 6 of 6 reference values within tolerance, and state sum `0x1e14f245d0ef8b0a`.
- **Quick tests.** `./gradlew :ai:test --rerun` ran 89 tests with 0 failures, including `BotTricksTest` (5) and `MatchDeterminismTest` (2, the medium duel's reference sum). `:client-core:test --tests '*LaserOnlyInTheGameTest'` ran 2 tests with 0 failures.
- **Slow tests.** I ran `./gradlew :ai:slowTest` on `BotTricksSeriesTest`, `BotLadderTest`, `ClassBalanceTest`, `PersonalityTest` and `EnemyLadderTest`: 12 min 42 s, all green. The task is `slowTest`, defined in `build-logic/src/main/kotlin/fysix.java-base.gradle.kts:71`. The series takes 32 s, the ladder 228 s and the class balance 400 s.
- **Determinism.** The series ran twice with identical numbers in every cell: at HEAD, and under plant P2, which turned out to be inert.
- **Plants.** I made 17 changes, one or two at a time, each restored with `git checkout`. Two of them were throwaway probes in `BotTricksTest` and `BotTricksSeriesTest`, also restored. They are listed below.
- **Hand calculations.** Deflection bounds, escape speeds, and pull against engine (below).
- **Clean-up.** `git status` is clean apart from this report.

## Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab state sum after 120 s | `0x1e14f245d0ef8b0a` | same | none |
| Lab `krav` rows / reference values | 103 of 103 / 6 of 6 | all | none |
| Series at HEAD, all 6 rows | identical to the ADR's second table | ADR | none |
| Series, `hard` flown as before (plant P1) | Tvillingarna 22 / 40 / 0 / 432 / 0 of 8; Månringen 15 / 24 / 1 / 416 / 1 of 8 | ADR's first table | none |
| `easy`, `medium` rows, HEAD against P1 | identical in every cell | "exactly as before" | none |
| Ladder, P1 against HEAD (Cleo, Dag, Esme, Frej, Gry, Holger, and the crash table) | every number in the ADR's ladder table | ADR | none |
| ClassBalance, P1 against HEAD | Dag 56.3→53.8, 42.5→47.5, 40.0→46.3, 48.8→46.3, 53.8→56.3, 52.5; clock 42→44; Holger 63.7→70.0 and 65.0→67.5; the other "on the clock" numbers as stated; largest move 7.5 points (Holger scout v bomber) | ADR | none |
| Sling stunts / bonuses while slinging, `hard`, both maps | 38 / 37 (limit 20) | at least 20 | none. Stable: 37 to 40 across every plant that did not touch the sling, and 158 / 155 with 16 seeds (≈ 39.5 per 4 seeds). |
| Hits with bent shots, `hard`, both maps | 7 (limit 4) | at least 4 | **B1**: 3 to 14 under small changes |
| Crashed duels, `hard` | 0 of 16 (limit 1.2); 0 of 64 with 16 seeds | at most 7.5 % | none (N4) |
| Cannon shot grazing a surface, upper bound of the turn | 11.1° Tvillingarna (gR 38 400), 16.4° Månringen (60 000); 30° needs gR ≈ 125 700 | ADR: 11°, 16°, ≈126 000 | none. The pull never exceeds g·(R/r)² (`Bodies.pull`), so these are true upper bounds. |
| Escape speed from the surface, with the range fade | Tvillingarna 257 e/s, Månringen 320 e/s; × 0.6 = 154 and 192 e/s | – | under `cruiseSpeed` 220: `slingEntry` is inert (N2) |
| Pull at the lowest pass (R + 6 + 55) against the fighter's engine (2200 / 11 = 200 e/s²) | Tvillingarna 85, Månringen 82, Skuggsidan 354 (excluded), Flyglabbet's Jätten 199 | "could climb away" | N6 |
| Cost bound of one decision | 46 paths, asserted in `BotTricksTest`; at most 9 seen without a search | 46 | none |
| Laser test without the body-distance rule (plant P7) | `twoHardBots…Meet…` fails (seed 0, slings 1 and 1); `LaserOnlyInTheGameTest` fails ("the weapons fired: []") | ADR | none (N5) |

### Planted faults and sensitivity runs

"Series" is `BotTricksSeriesTest`. "Quick" is `BotTricksTest`. The hits column is `hard`'s bent hits over both maps (Tvillingarna + Månringen).

| # | Change | Series | Quick | Bent hits |
|---|---|---|---|---|
| P1 | `hard`: `aim: path`, `slings: false` | fails (slings, bent hits); the crash test **passes** with the parent's 1 of 16 | – | 0 |
| P2 | `slingEntry` 0.6 → 0.3 | identical to HEAD in every cell | passes | 7 |
| P3 | Search only when the straight line crosses a body (drops the "ends on a body" trigger) | passes | passes | 10 (0 + 10) |
| P4 | Sling chosen but not steered: coasts instead of `push` (`DuelBot.java:705`) | fails: 5 stunts while slinging, and 2 crashed duels | **passes** (N1) | – |
| P5a | `curveSpan` 1.05 | fails | – | **3** (0 + 3) |
| P5b | `curveSpan` 1.2 | fails | – | **3** (0 + 3) |
| P5c | `curveSpan` 1.4 | passes | – | 5 |
| P8a | `curveAimed` 0.005 | passes | – | 8 |
| P8b | `curveMiss` 6 | passes | – | 5 |
| P8c | `curveHeadings` 32, span 1.3 | fails | – | **3** (0 + 3) |
| P8d | `slingPass` 1.8 | passes | – | 14 |
| P9 | `curveHeadings` 32, span 1.05 | passes | – | 7 (ADR's claim confirmed) |
| P6 | Probe: `SEEDS` 4 → 16 at the shipped values (93 s) | passes | – | 33 (**9** + 24) |
| P7 | No body-distance rule (`DuelBot.java:659`) | – | fails (meeting test); LaserOnly fails | – |
| PA | Gas and afterburner while aiming bent (`!curved` dropped at `:1142`, `:1638`) | fails, but only by noise (3) | passes | 3 |
| PB | Bent shots only within the firing range, not the gun's reach (`:548`) | passes | **fails** | 4 |

## Findings

### B1 — Brist: the bent-hit limit M = 4 sits inside the noise, and the ADR's reason for `curveSpan` 1.3 does not hold

- **Where.**
  - `BotTricksSeriesTest.java:273` (`LEAST_BENT_HITS = 4`) and `:54` (`SEEDS = 4`).
  - `bots.json` `curveSpan` 1.3.
  - `0119`, the last paragraph of "Other measured numbers that moved", and the sentence "Its bent shots hit only on Månringen, whose planet is the larger".
- **Measured.**
  - The series counts 7 bent hits from 16 ships: 17 shots on Månringen, 5 on Tvillingarna.
  - Under changes that should not matter to the requirement, the count was 3, 3, 5, 8, 5, 3, 14 and 7 (P5a to P9 in the table). Three of the eight fail the test.
  - The count is not monotone in the span: 1.05 → 3, 1.2 → 3, 1.3 → 7, 1.4 → 5.
  - The shipped span with a denser search (32 headings) gives 3. The old span with 32 headings gives 7.
  - So the move from 1.05 to 1.3 did not find "the heading round the larger planet that 1.05 missed". It drew a different set of duels. Any change to a bot changes every duel's course after its first divergence, and with 16 ships the bent-hit count is a handful of events.
  - With 16 seeds (P6) the count is 33, about 8 per 4 seeds, and 9 of them are on Tvillingarna. "Only on Månringen" is an artefact of the small sample.
- **Why it matters.**
  - The ADR says the limits are "about half of what was measured, so that a change elsewhere in the bots does not fail them by a few counts". For bent hits that is not so: an unrelated change to the bots has roughly a one-in-three chance of failing this test.
  - Then the next builder will retune `curveSpan` or another value until the count comes back, which is what happened here.
  - The ADR's account of why 1.3 was chosen is the explanation a reader will trust, and it is wrong.
- **Suggested fix.**
  - Measure bent hits over more duels: 16 seeds cost 93 s in a slow task of about 25 min. Set M at about half of that count (about 15 at the current values).
  - Alternatively, assert the rate per bent shot fired, which is steadier. With 16 seeds it was 33 of 165.
  - Rewrite the ADR's paragraph on `curveSpan`. Either say that 1.3 was kept because the 4-seed series passed with it, or choose the span from the larger series.
  - Remove "only on Månringen".

### N1 — Notering: `BotTricksTest` does not show that the sling is flown; only the slow series does

- **What.** Plant P4 makes the bot choose a sling and then only coast with its nose on the aim, with no push toward the pass. `BotTricksTest` stays green.
- **Probe.** The bot attacks for about 0.6 s first and reaches 190 to 210 e/s eastward. It then falls through the planet's field under `Doing.SLING`. The simulation gives it the stunt and the bonus, and `AVOID_CRASH` takes over near the surface.
- **Why it matters.** The series catches P4 (5 stunts against the limit of 20), so the requirement is held in `check`. But the quick test, which the ADR lists as showing the sling, would pass with no sling steering at all.
- **Suggested fix.** In the sling scene, also assert that the bot pushes while slinging. Or assert that its nearest pass lies between `lowest` and `slingPass` radii in the planned sense.

### N2 — Notering: `slingEntry` 0.6 does nothing on the maps the bot slings on

- **Where.** `DuelBot.java:693` takes the larger of `cruiseSpeed` (220) and `slingEntry × escape speed`.
- **Calculation.** The escape speed from the surface, with the range fade, is 257 e/s on Tvillingarna and 320 e/s on Månringen. 0.6 × those is 154 and 192 e/s, both below 220. The value only acts above about 0.69 (Månringen) or 0.86 (Tvillingarna).
- **Check.** Plant P2 (0.3) gives a series identical to HEAD in every cell.
- **Why it matters.** The ADR's table presents `slingEntry` as a tuned value, and says 0.5 to 1.0 were tried. Most of that range is the same as 220 e/s. Not a fault, but a reader tuning the sling will turn a knob that does nothing.

### N3 — Notering: in the game's own measure of a curved shot, the hard bot does not out-curve the lower levels

- **Measured.**
  - In the 4-seed series, the aerobatics `CURVED_SHOT` (a turn of 30° or more) went 1 → 0 for `hard`. `easy` and `medium` have 1 each.
  - With 16 seeds: `hard` 1, `medium` 3, `easy` 1.
- **Calculation.** The ADR's bounds are right (table): the cannon cannot be turned 30° by these planets unless the shot leaves slower than 600 e/s.
- **Why it matters.**
  - The plan's proof asks that the bot "träffar med krökta skott … lägre nivåer gör det inte".
  - Under FX_R13.05's definition, which the game shows the player, the lower levels do it as often as `hard`. What the hard bot does instead is aim round a planet (P3 shows those hits are with the planet on the straight line), turning the shot by at most 11 to 16°.
  - The ADR asks this as question 2, and FX_R12.05 is correctly `pågår`. I note it so that the human check sees the numbers.

### N4 — Notering: the crash limit cannot tell the parent from this part

- **Where.** `BotTricksSeriesTest.theHardestLevelDiesOfAPlanetOrAWallNoMoreOftenThanTheLadderAllows`. 7.5 % of 16 duels is 1.2.
- **Measured.**
  - The parent's 1 crash in 16 duels passes it (P1).
  - The ADR's summary "duels with a crash 1 → 0" reads as an improvement. In the ladder, `hard` crashes went 1 → 3 of 240 (Dag 0 → 1, Frej 0 → 1), as the ADR's own ladder table shows.
  - With 16 seeds the series had 0 of 64 for `hard`.
- **Assessment.** I see no sign that slinging raises crashes. The 4-seed series is simply too small to show either way. More seeds (B1) would help here too.

### N5 — Notering: the laser test's pass hangs on the body-distance rule

- **Check.** Plant P7 confirms the ADR: without the rule, both the meeting test and `LaserOnlyInTheGameTest` fail.
- **Assessment.** The rule is sound in general: a target as near the body can come round it, and two bots slinging the same way chase each other round it. But it is only exercised from mirrored starts.
- **Why it matters.** The laser test is one match, and whether both ships fire before the first hit depends on how they meet. A later change to the sling or the meeting is likely to fail it again for reasons unrelated to the laser.

### N6 — Notering: the "could climb away" test has no headroom

- **Where.** `DuelBot.java:739` compares the pull at the lowest pass with the bot's current acceleration, at par.
- **Calculation.** On Flyglabbet, Jätten pulls 199 e/s² at that height. A fighter with a full tank pushes 200, so a hard bot would sling round it with 1 e/s² to spare. That is not enough to climb.
- **Scope.** Flyglabbet is not one of the game's duel levels (`DuelLevelsTest.java:37`). A level built in the editor can have such a body. A factor such as 0.7 of the engine would make the stated intent hold.

### N7 — Notering: two details the ADR states are held by no test beyond noise

- **PA. No gas while aiming a bent shot.** The quick test stays green. The series drops to 3 bent hits, but 3 is also what unrelated changes give (B1), so it does not discriminate.
- **PB. Bent shots fired out to the gun's reach.** The quick test catches this; the series does not.

Also by reading:

- A hard computer ship (`tricks` false) reaches the path aim through `aimAt`, since `curved` is not `straight` or `local`. Its sling returns null, so it flies as `hard` did before.
- `EnemyLadderTest` and `PersonalityTest` (medium only) ran green. I did not compare their numbers with the parent's.

## Not checked

- Whether the tricks make the hard bot feel harder or more fun. That is the W9b human check. By the numbers they do not make it stronger:
  - ladder wins in the six moved rows went 200 → 197 of 240;
  - series hits went 848 → 840;
  - Esme's class duels "on the clock" went 103 → 120, consistent with a bot that holds its fire more.
- Slings round moving bodies, in team modes, and by computer ships: none of them sling.
- The format side (`BotsV4ToV5`, `BotsFormatTest`), beyond reading. That is for the architecture and requirement reviewers.
- The "16.2 s" meeting time in the ADR. The test asserts within 30 s and passed.

## Round 2

Reviewed: commit `929ff1e3` (detached, branch w9b-h), which answers round 1, against `e7112844`. The commit changes only tests, the format's list of whole values, Javadoc and documents. No bot code and no value in `bots.json` changed.

**Verdict.** Every round-1 finding is now either closed or properly noted:

- **B1 is closed.** The series runs 16 seeds. The hit limit (`LEAST_SEARCHED_HITS` 16) sits well below anything that ten neighbouring settings produced (25 to 44). The test's name and the ADR now claim only what the series shows. The ADR's account of `curveSpan` 1.3 is corrected, and its new numbers for 1.05 reproduce.
- **N1 is closed.** The quick test now fails when a sling is chosen but only coasted.
- **Every ADR table I re-ran reproduces to the count:** the series before and after, the ladder, and the class balance.
- **The lab is unchanged.**

I found no **Hinder** and no **Brist**, and add two small **Noteringar**.

### How it was checked

- **Lab.** `./gradlew labb --rerun-tasks` gave 103 of 103 `krav` rows met, 6 of 6 reference values within tolerance, and state sum `0x1e14f245d0ef8b0a`.
- **Slow tests.** `./gradlew :ai:slowTest --rerun` passed all six classes in 20 min 15 s:
  - `BotTricksSeriesTest`: 4 tests, 121 s. The ADR says "about 110 s".
  - `BotLadderTest`: 2 tests, 129 s.
  - `ClassBalanceTest`: 2 tests, 341 s.
  - `EnemyLadderTest`: 4 tests, 51 s.
  - `PersonalityTest`: 1 test, 2 s.
  - `TeamBalanceTest`: 1 test, 559 s.
- **Quick tests.** `./gradlew :ai:test :format:test --rerun` ran 90 and 174 tests with 0 failures. That includes `BotTricksTest` (6), `MatchDeterminismTest` (2) and `StandingsFormatTest`.
- **Code read.** The whole diff: `BentShots`, `BotTricksTest`, `BotTricksSeriesTest`, `PersonalityTest`, `BotsDef.WHOLE_VALUES`, `StandingsChecks` and `StandingsFormatTest`. Also the ADR's changed sections and `SimEvent.Fired` and `Combat.fire`. The shot leaves from the ship's centre, which is the point `Fired` reports, so `BentShots`'s line from the muzzle starts in the right place.
- **Plants.** I made 16 runs with plants: 5 against the quick test and 11 against the series. Each was applied with `sed` and restored with `git checkout`. The diff and log of each are kept. There was also one throwaway probe in `BentShots`, restored.
- **Determinism.** I ran the series twice at HEAD's bot code: once in the slow task, and once under the `BentShots` probe, which changes only what is counted. Every column the probe does not touch was identical.
- **Clean-up.** `git status` is clean apart from this report.

### Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab state sum after 120 s | `0x1e14f245d0ef8b0a` | same | none |
| Lab `krav` rows / reference values | 103 of 103 / 6 of 6 | all | none |
| Series at HEAD, 16 seeds, all 6 rows | identical to the ADR's second table in every cell; `hard` 158 / 155 stunts / bonuses while slinging, 163 shots and 33 hits along a searched aim (9 + 24), 2 round a body, 0 of 64 crashed | ADR | none |
| Series, `hard` flown as before (plant P1), all 6 rows | identical to the ADR's first table in every cell; `hard` crashed 1 of 64 | ADR | none |
| Series, `curveSpan` 1.05 | 32 hits along a searched aim, 151 shots, 2 round a body | ADR: 32, 151, 2 | none |
| Ladder at HEAD | every "after" number in the ADR's ladder and crash tables | ADR | none |
| ClassBalance at HEAD | Dag 53.8, 47.5, 46.3, 52.5, 46.3, 56.3 %, clock 44; Holger 70.0 and 67.5 %; clock Ada 11, Cleo 215, Esme 120, Frej 9, Holger 25 | ADR | none |
| `LEAST_SLINGS` 75 against the spread | 142 to 160 stunts and bonuses across 10 settings that keep the sling | well above 75 | none: the lowest is 1.9 × the limit |
| `LEAST_SEARCHED_HITS` 16 against the spread | 25 to 44 across 10 settings (table below) | well above 16 | none: the lowest is 1.6 × the limit, 9 counts clear |
| Hits round a body in the series | 2 to 6 across the same settings; at HEAD both are round static planets (probe) | reported, not asserted | – (R2-N1) |
| `hard` curved hits ≥ 30° in the series | 0 to 3 across the settings; `medium` 3 at HEAD | – | N3 stands |
| Crashed duels, `hard`, series | 0 to 2 of 64 across the settings; 1 of 64 before this part | at most 4.8 | none; the limit cannot tell 0 from 1 (N4, now said in the ADR) |

### Plants and sensitivity, round 2

The series figures are `hard` over both maps. "Stunts / bonuses" means those flown while slinging. "Hits" means hits along a searched aim, and "round" means the ones of those round a body.

| # | Change | Quick (`BotTricksTest`) | Series | Stunts / bonuses | Shots | Hits | Round | Crashed |
|---|---|---|---|---|---|---|---|---|
| – | HEAD | passes | passes | 158 / 155 | 163 | 33 | 2 | 0 |
| P1 | `hard`: `aim: path`, `slings: false` | – | fails (slings 0, hits 0) | 0 / 0 | 0 | 0 | 0 | 1 |
| P5a | `curveSpan` 1.05 | – | passes | 155 / 150 | 151 | 32 | 2 | 0 |
| P5b | `curveSpan` 1.2 | – | passes | 156 / 153 | 133 | 28 | 2 | 0 |
| P5c | `curveSpan` 1.4 | – | passes | 158 / 154 | 137 | 28 | 2 | 1 |
| P8c | `curveHeadings` 32 | – | passes | 160 / 158 | 152 | 25 | 2 | 0 |
| P8b | `curveMiss` 6 | – | passes | 158 / 155 | 113 | 29 | 2 | 2 |
| P8a | `curveAimed` 0.005 | – | passes | 156 / 154 | 132 | 39 | 3 | 0 |
| P8d | `slingPass` 1.8 | – | passes | 145 / 142 | 186 | 44 | 6 | 0 |
| PA | Gas and afterburner while aiming bent (`!curved` dropped at `DuelBot.java:1142`, `:1638`) | passes | passes | 160 / 157 | 128 | 25 | 2 | 0 |
| PB | Search only within the firing range, not the gun's reach (`DuelBot.java:541`) | **fails** (no seed searches) | **fails** (hits 9) | 158 / 155 | – | 9 | 1 | – |
| P4 | Sling chosen but coasted, not pushed (`DuelBot.java:705`) | **fails**: `slingPushes` 0 in every seed, though each seed still has its stunt and bonus | **fails**: stunts 37; crash test 5 of 64 | 37 / 47 | – | 50 | – | 5 |
| Q2 | `tricks` true for the computer's ships (`Orders.java:183`) | **fails** (`aComputerShipOfTheHardestLevel…`: "slung round the planet") | – | – | – | – | – | – |
| Q3 | `curveSpan` 0.3 | passes | – | – | – | – | – | – |
| Probe | `BentShots` counts a body as in the way only if it stands still | – | passes; every other column identical to HEAD | – | – | 33 | 2 | – |

### Round-1 findings

- **B1. Closed.**
  - `SEEDS` is 16, and the limits are about half of what was measured.
  - The hits limit is 16 against a spread of 25 to 44, and the slings limit is 75 against 142 to 160.
  - In round 1, three of eight neighbouring settings failed the limit. Here none of the nine neighbours did, and the nearest stays 9 counts clear.
  - Two plants that do break the tricks fail the series: P1, and PB with 9 hits. Round 1's 4-seed series let PB pass.
  - The test is renamed `theHardestLevelHitsAlongAimsItSearchedWhenABodyWasInTheWayInTheMeasuredSeries`. Together with the ADR's bold sentence ("The series does not yet show hits with shots bent round a body"), it no longer claims more than it shows.
  - The ADR's paragraph on `curveSpan` now says 1.3 is kept only because the tables were measured with it. Its numbers for 1.05 (32 / 151 / 2) reproduce.
  - "Only on Månringen" is gone. The hits now come on both maps, 9 and 24.
- **N1. Closed.**
  - `BotTricksTest` now asks, in each seed it counts, for at least one step of gas while slinging. P4 fails it.
  - Before this commit P4 would have passed: the plant's run shows every seed still earned its stunt and bonus.
  - The check is the weakest that catches P4 (see R2-N2).
- **N2. Closed.** The ADR's value table says that `slingEntry` 0.6 has no effect on the duel levels, and gives the thresholds.
- **N3. Noted.**
  - The ADR now states the matter plainly, in "Not checked" and in question 2.
  - In round 2's settings, `hard` made 0 to 3 curved hits (≥ 30°) against `medium`'s 3 at HEAD. The plan's "lägre nivåer gör det inte" for curved hits in that sense is still not met, and FX_R12.05 correctly stays `pågår`.
- **N4. Closed.**
  - The ADR now gives the crash counts both ways: the ladder 1 → 3 of 240, the series 1 → 0 of 64. It says neither is large enough to tell.
  - With 64 duels the limit is 4.8. P4 now fails it with 5, so it does catch a badly broken sling.
- **N5, N6. Noted** in the ADR's review section, as round 1 left them.
- **N7. Partly closed.** PB is now caught by the series as well as the quick test. PA is still caught by neither: 25 hits in the series, above the limit. The ADR states the rule ("gives no gas and lights no afterburner"), and no test holds it.

### New findings

#### R2-N1 — Notering: `BentShots` judges "round a body" against where the bodies are at the hit, not along the shot's flight

- **Where.** `BentShots.java:113` to `:125` (`throughABody`). It uses `bodies`, taken in `beforeStep` of the step that hurts.
- **Why it matters.**
  - On Månringen the moons circle at 2 000 e in 60 s, about 210 e/s. On Tvillingarna the moon circles at 1 000 e in 45 s, about 140 e/s. A shot of the gun flies for up to a few seconds, so a moon moves several of its own radii (90 to 120 e) between firing and hit.
  - A straight shot whose line a moon has since crossed would count as "round a body". A shot bent round a moon that has since moved on would not.
  - Today it changes nothing. The probe that ignores moving bodies gives the same 2 round hits, so both are round static planets. And the count is reported, not asserted.
  - But it is the column the ADR points to as the missing evidence for FX_R12.05. If a later part asserts it, the check should use the bodies' positions when the shot was fired, or only bodies that stand still. The quick scene's planet stands still, so `BotTricksTest` is unaffected.

#### R2-N2 — Notering: the sling's new "steering" check is one step of gas

- **Where.** `BotTricksTest.java:151` (`c[6] += slinging && mine.thrust() > 0`) and `:247` (`f.slingPushes() > 0`).
- **Why it matters.**
  - It catches the coasting plant P4. But one step of gas in up to 1 344 steps of `SLING` would satisfy it.
  - A sling that steered for its pass only briefly, then coasted into the stunt by chance, would pass the quick test. The series' 75-stunt limit would most likely still catch that: P4 gave 37.
  - Asking for gas in a fair share of the sling's steps before the near zone, or that the pass lies between `lowest` and `slingPass` radii as round 1 suggested, would make the quick test hold the steering on its own.

### Not checked in round 2

- The ADR's "16.2 s" meeting time and "shots turn 26–28°" in `BotTricksTest`'s scene. The tests assert "within 30 s" and "the straight line goes through the planet", and both passed.
- `TeamBalanceTest`, `EnemyLadderTest` and `PersonalityTest` numbers against the parent's. They passed, and the ADR says they are unchanged, but I did not compare them.
- The format side of `WHOLE_VALUES` beyond reading and the green `StandingsFormatTest`. That is for the architecture reviewer.
- Whether any of this feels harder or more fun to play against. That is the W9b human check.
