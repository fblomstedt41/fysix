# W9b part H: requirements audit (kravrevisor)

Audited at `e7112844` (the merge of `2e9c756d`, "hard bots sling round planets and curve their shots") on 2026-12-18, in a detached scratch worktree (`rev-krav-h`). Written in English at the customer's request. Requirement IDs, statuses, file names and the game's words are given as the repository has them. The audit covers `2e9c756d` against its parent `80285cde`. That commit:

- sets FX_R12.05 ("På högsta svårighetsgrad ska datorstyrda skepp kunna använda slungor och krökta skott.") to `pågår`;
- adds `docs/adr/0119`, `CurvedAim`, the sling in `DuelBot`, `Orders.tricks` and version 5 of the bots' format (`BotsV4ToV5`, `DataChecks.tricks`);
- tags nine tests with FX_R12.05: five in `BotTricksTest` (quick) and four in `BotTricksSeriesTest` (slow).

**Verdict: `pågår` is right.** The plan's automatic proof is shown for the sling and for "lägre nivåer gör det inte" (as `0119` reads it: they never choose a sling or search for a bent shot). It is shown for curved shots in the quick test's own scene, where the shots really do go round the planet. It is only weakly shown in the measured series, which is where the plan puts it. No Hinder. Two Brist, four Notering.

| Requirement | Status | Judgement | Why |
|---|---|---|---|
| FX_R12.05 | `pågår` | partly shown (correct for `pågår`) | Sling: shown, in the quick scene and in the series. Curved shots: shown in the quick scene, where every counted hit's straight line from muzzle to target passes through the planet. In the series the counted hits are shots past the rim, turned by 2–4° (B1). Lower levels: shown. "Datorstyrda skepp" in Vågor and the missions: left to question 1 and not tested (N3). The human check has not been done. |

## What I did

- **What I read.**
  - `CLAUDE.md`, my role file, the plan's W9b section (`genomforandeplan.md` lines 340–369), and `0119` in full.
  - The diff of `DuelBot`, `Orders` and `CurvedAim` in full, plus the additions to `DataChecks`, `bots.json`, `krav.yaml` and `granssnitt.md`.
  - `BotTricksTest`, `BotTricksSeriesTest` and `BentShots` in full.
  - For "How to try it": `assets/text/sv.json` (the `setup.*` and `player.name` keys), `DuelSetup.rows` and `botLabel` (lines 380–391 and 856–1006), `GameMatch` lines 205–237 (the duel's bot is `Bots.rival`), and `assets/levels/tvillingarna.json` and `manringen.json` (bodies and start points).
  - I checked the ADR's physics: 2·asin(1/(1 + v²/gR)) gives 11.1° for gR = 38 400, 16.4° for gR = 60 000, and needs gR ≈ 125 700 for 30°. The claims hold. Tvillingarna's planets are radius 320 with surface gravity 120; Månringen's is radius 600 with 100.
  - I checked the ADR's description of the sling and the curved aim against the code. The checks I made all match the code: the order of `Doing.SLING`; the five start conditions, including `nearer`; the three ways a sling ends; firing to `gunReach` with `curveAimed`; holding fire when nothing is found; no gas or afterburner while `curved`; and the path bound 7 + 1 + 2 + 24 + 2 × 6 = 46.
- **Unfaulted runs.**
  - `./gradlew quick kravCheck`: passed in 4 min 6 s for the whole build, with parts from cache.
  - `kravCheck`: `414 requirements, 273 done, 369 cited by tests`.
  - FX_R12.05 is `pågår` in `krav.yaml` line 1726, `kravspecifikation.md` line 670 and `matris.md` line 464. The matrix row lists the nine tagged tests, and its "Mänsklig kontroll" column is "–".
  - `BotTricksTest` 5/5 passed. It took 16.2 s inside the loaded `quick` run (10.8 + 3.4 + 1.9 s) and 1.6 s when run alone. The ADR says "about two seconds".
  - `:ai:slowTest --tests '*BotTricksSeriesTest'`: 4/4 passed in 76 s. `ai/build/bots/slungor.md` matches `0119`'s "measured series" table cell for cell.
- **Probes.** These were temporary test classes, deleted afterwards and never committed.
  - **Series probe.** It ran the series' `hard` duels with `BentShots`' own matching rule. For each hit it counts as bent, it recorded:
    - the weapon fired;
    - the shot's turn between leaving the gun and the hit;
    - whether the straight line from the firing point to the hit point crosses a body.
  - **Quick-scene probe.** It did the same for every hit at every level in `BotTricksTest`'s curved-shot scene, marking whether the shot was fired along a curved aim.
  - **"How to try it" probe.** On Tvillingarna under Modern rules, it flew the game's bot (`Bots.rival`, slot 1) at `medium` and `hard`, for each of the eight personalities, against a ship that does nothing, for 20 s.
- **Planted faults.** Each was reverted with `git checkout`, and the tree is clean.

| # | Fault | Result |
|---|---|---|
| P1 | `bots.json`: `hard` `"slings": false` | `theHardestLevelSlingsRoundAPlanetBetweenItAndItsTarget` fails ("slung round the planet in 0") |
| P2 | `bots.json`: `hard` `"aim": "path"` | `theHardestLevelHitsWithShotsBentRoundAPlanetInTheWay` and `aDecisionOfTheHardestLevelFollowsABoundedNumberOfPaths` ("the search was flown: 7") fail |
| P3 | `DuelBot.curving()`: every level with `tricks` aims curved | `theLowerLevelsNeverChooseToSlingNorSearchForABentShot` and the path-bound test fail. `easy` then found 11 curved aims and made 11 hits with them in seed 0 |
| P4 | `DuelBot.sling`: the `nearer` rule taken out | `twoHardBotsFacingEachOther…` fails ("not within reach of each other in 30.0 s; slings 1 and 1"), as `0119` says |
| P5 | `CurvedAim.aim`: never searches | `theHardestLevelHitsWithShotsBentRoundAPlanetInTheWay` fails |
| P6 | `CurvedAim.aim`: three paths per narrowing round instead of two | the path-bound test fails (51 > 46) |
| P7 | `Orders.computer(…)`: `tricks` true | **every `:ai:test` test passes** (N3) |

What the quick-scene probe showed (all levels, four seeds, 30 s):

| Level | Fired along | Hits | Straight line muzzle → hit point | Turn of the shot |
|---|---|---|---|---|
| hard | curved aim | 44 | through the planet, 134–145 e inside its surface | 26.4–27.7° |
| hard | other aims | 78 | clear of the planet | ≤ 1° |
| medium | (no curved aim) | 115 | clear of the planet | ≤ 1.1° |
| easy | (no curved aim) | 19 | clear of the planet | ≤ 0.5° |

So in that scene a hit counted as bent is one that no straight shot could make. The lower levels hit only after flying round to a clear line. The test fails when the search is removed (P5) or given to the lower levels (P3). The quick test is a real proof of "krökta skott" in a scene built for it.

## Findings

**B1 (Brist). The measured series does not show hits with shots bent round a body. The plan asks for exactly that there.**

- **Plan.** `genomforandeplan.md` line 362 asks that the bot "träffar med krökta skott i en uppmätt serie botmatcher".
- **Test.** `BotTricksSeriesTest.theHardestLevelHitsWithShotsBentRoundABodyInTheMeasuredSeries` (lines 294–299) asserts at least `LEAST_BENT_HITS` = 4 such hits. It measured 7, all on Månringen.
- **What the probe found.** I followed each of those 7 hits. The shot's turn from gun to hit was 2.1–3.7° for the six cannon shots. For every one of the 7, the straight line from the firing point to the hit point clears the planet by 4–15 e.
  - These are shots fired close past the rim of Månringen's planet, at a moving target, where the path aim's own shot would have struck the planet.
  - They are not shots bent round a planet that hides the target.
  - A straight shot along that line would have passed the planet too.
- **Where the ADR says more.** The search finds them, and the aim allows for the few degrees of bend, but `0119` claims more:
  - line 88: "hits … with shots fired along a bent aim";
  - line 102: "Its bent shots hit only on Månringen";
  - the test's name: "…ShotsBentRoundABody…".
  - Each implies more than the measurement shows.
- **Related.** No hit at any level turns 30° (the game's `CURVED_SHOT`). The ADR reports this and asks it as question 2.
- **Why it matters.** The series is the plan's proof that the bot does this in real matches on the shipped maps. As it stands, only the purpose-built quick scene shows a shot going round a body.
- **Remedy.** Either narrow what `0119` and the test's name claim to what is measured ("shots past a body's rim along a searched aim, turned by a few degrees"), or count in the series only hits whose straight muzzle-to-hit line crosses a body. The second may need a map or a scene where that happens.
- **Effect on status.** This does not block `pågår`. It must be settled before FX_R12.05 can be `klar` on the strength of the series.

**B2 (Brist). "How to try it" (`0119` lines 138–145) points the human check at a comparison the code barely makes.**

- **What the ADR says.** "Played at `medel`, the same bot flies straight at you."
- **What I measured.** On the route the ADR names (the bot at Tvillingarna's start (8100, 1000), the player at (900, 5000)):
  - the `medium` bot passed 577–791 e from the centre of the planet 'öster', inside its near zone of 960 e;
  - it earned the sling bonus by chance with seven of the eight personalities;
  - the `hard` bot chose its sling at the first step and passed 459 e from the centre, earning the bonus with all eight.
- **Why the comparison is weak.** Both levels swing round the same planet. The difference a person would see is a pass about 120–330 e closer.
- **The curved shot on that map.** The series has `hard` making 0 hits along a curved aim on Tvillingarna (17 aims found, 5 shots fired). Bent hits happen only on Månringen.
- **Why it matters.** The human check ("En match spelas mot botarna på högsta nivån") is what remains before `klar`. These instructions point the customer at the map where the curved shot is not seen to hit, and at a contrast they are unlikely to see.
- **Remedy.**
  - Say that a `medel` bot also falls round the planet on that route. The difference is that `svår` chooses the way round on purpose.
  - Add Månringen for the curved shots.
  - Do not promise that `medel` "flies straight at you".

**N1 (Notering). `BentShots` counts every weapon, not only the gun.**

- **The code.** Line 58 counts any `SimEvent.Fired` from a bot whose aim is curved, bombs included. A hit is matched to such a firing by the age of the nearest shot.
- **The effect.** Of the series' 7 counted hits, one (Månringen, seed 3, slot 1, hit at step 8816) matches a bomb released at step 8655. No cannon shot was fired within 3 steps of that time.
- **Does it change the verdict?** The assertion still holds with 6. But the class Javadoc ("a shot fired along an aim the curved aim found") says more than the class does. Counting only `Fired` events of the gun (mount 0) would remove the doubt.

**N2 (Notering). The bent shots of the quick scene turn 26.4–27.7°, just under the game's own 30° "curved shot".**

- **Why it matters.** `BotTricksTest`'s scene was built so that a shot must go round a small heavy planet. Even there, no hit earns the aerobatics `CURVED_SHOT` (`Flown.curvedHits` = 0 in all four seeds).
- **What the ADR says.** Its question 2 explains why on the shipped maps, but does not give the turns the bot's bent hits actually reach.
- **Suggestion.** Add the figure to question 2. It tells the customer how far apart the bot's "krökta skott" and the game's "krökt skott" are.

**N3 (Notering). That a computer ship never slings or bends its shots is stated but not tested.**

- **Where it is stated.** `0119` ("Only the duel's bots…", and "a computer ship of the level `hard` aims by the path as before and never slings") and `granssnitt.md` line 51 ("a computer ship of `Bots.computer` never does either").
- **What the plant showed.** With `Orders.computer` given `tricks` true (P7), every test in `:ai:test` passed. I did not run the `client-core` wave and mission tests under that fault.
- **Why only a Notering.** The choice is the open question 1, and the requirement asks for the ability, not its absence elsewhere. If the answer keeps the choice, a test should guard it.

**N4 (Notering). Step 3 of "How to try it" does not use the menu's words.**

- **What the ADR says.** "Spelare 2: bot, Svårighetsgrad: svår".
- **What the menu shows.** A duel's setup has no "Svårighetsgrad" row; that row is only shown for Uppdrag (`DuelSetup.java` lines 889–899). The seat row "Spelare 2" is stepped through its choices, and a bot's choice shows as "bot {name}, svår" (`setup.botNamed`, `sv.json` line 1440).
- **The other steps.** "Spela", "Läge: Duell", "Bana: Tvillingarna" and "Regler: Modern" match the menu. "Start the match" is the row "Starta".

## Not checked

- I did not run the parent `80285cde` again. The ADR's "before" table, and its `BotLadderTest` and `ClassBalanceTest` changes, are the builder's measurements. The `easy` and `medium` rows of my series run equal the ADR's "before" rows, as the ADR says they should.
- I did not run `BotsFormatTest` or the version 4 migration separately; it is tagged FX_R18.07 and FX_R19.05. It passed as part of `quick`.
- I did not run `LaserOnlyInTheGameTest`, `BotLadderTest` or `ClassBalanceTest`, except as `quick` includes them.
- I did not play the game. Whether the sling and the bent shots are visible, and feel like the hardest level, is for the human check.

## Round 2

Audited at `929ff1e3` ("bot tricks round 1: honest bent hits, whole values, computer") on 2026-12-18, in a detached scratch worktree (`rev-krav-h2`). The round covers `git diff e7112844 929ff1e3` and `0119` as it now stands, in particular "Tests", "Not checked", "How to try it", the questions, "Reviews of part H" and "Requirements".

**Verdict: `pågår` is still right, and the record is now honest about the main gap.** `0119` says plainly, in four places, that hits with shots bent round a body are not shown in a measured series. The quick scene's round-body hits are a sound partial proof. The four Notering of round 1 are closed. B1 is closed as to wording, but the assertion that replaced it does not test what its name and the ADR say (R2-B1). B2 is closed for Tvillingarna, but the new Månringen paragraph promises a contrast the game barely shows (R2-B2). No Hinder. Two Brist, two Notering.

| Requirement | Status | Judgement | Why |
|---|---|---|---|
| FX_R12.05 | `pågår` | partly shown (correct for `pågår`) | Sling: shown, quick and series; the quick test now also needs gas while slinging (planted, Q2). Curved shots: shown in the quick scene only, with hits whose straight muzzle-to-hit line goes 134–145 e into the planet (round 1's probe; the criterion is now asserted and planted against, Q1). In the series the round-body hits are 2, both grazes, not asserted (R2-N2). The series' assertion on hits along a searched aim passes with the searched heading thrown away (R2-B1). Lower levels: shown. A computer ship never slinging or searching: now tested (Q3, Q4). The human check has not been done. |

### What I did

- **What I read.**
  - `git diff e7112844 929ff1e3` for `ai`, `format`, `docs/adr/0119`, `docs/arkitektur` and `docs/krav`.
  - `BentShots`, the changed parts of `BotTricksTest` and `BotTricksSeriesTest`, `Orders` (`duel`, `of`), and `DuelBot` lines 500–616 (the attack aim and `curving()`), 636–700 (the sling) and 1590–1660 (firing and thrust).
  - `0119` in full. FX_R12.05 is `pågår` in `krav.yaml` line 1726, `kravspecifikation.md` line 670 and `matris.md` line 464. The matrix row lists ten tests, now including `aComputerShipOfTheHardestLevelNeitherSlingsNorBendsItsShots` and the renamed series test. The "Mänsklig kontroll" column is "–".
  - For "How to try it": `sv.json` (`setup.mode`, `setup.level`, `setup.rules`, `setup.start`, `setup.botNamed`, `setup.difficultyHard`), `bots.json` (`firingRange` 1000; `eagerness` 0.75 for `medium` and 1 for `hard`; aims `local` and `curved`), `cannon.json` (600 e/s, life 3 s: the gun reaches 1 800 e), `fighter.json` (radius 6), `manringen.json` and `tvillingarna.json`. The line from Tvillingarna's far start (8100, 1000) to the player's (900, 5000) passes both planets 826 e from their centres, inside their 960 e near zones, as the ADR says.
- **Unfaulted runs.**
  - `./gradlew quick kravCheck`: passed in 3 min 46 s, with parts from cache.
  - `kravCheck`: `414 requirements, 273 done, 369 cited by tests`.
  - `BotTricksTest` 6/6 passed inside `quick`.
  - `:ai:slowTest --tests '*BotTricksSeriesTest'`: 4/4 passed in 134 s (the ADR says about 110 s). `ai/build/bots/slungor.md` matches `0119`'s table cell for cell, including "Of them round a body" 1 and 1.
- **Probes.** Temporary test classes, deleted afterwards and never committed.
  - **Series probe.** It re-ran the series' `medium` and `hard` duels on both maps, with `BentShots`' matching rule. For each hit along a curved aim it recorded how far the straight line from the firing point to the hit point goes inside the nearest body, and the angle between the shot's heading at the hit and that line. Its 9 + 24 hits equal the series' 33.
  - **Planet probe.** On Månringen, for `medium` and `hard`, it counted the gun's shots that ended on the big planet `mitten`, leaving out the series' first second of random input.
- **Planted faults.** Each was reverted with `git checkout`. The tree is clean but for this report.

| # | Fault | Result |
|---|---|---|
| Q1 | `BentShots.throughABody` always false | `theHardestLevelHitsWithShotsBentRoundAPlanetInTheWay` fails ("hit with bent shots in 0"; 11 hits along a curved aim in each seed, none counted round a body) |
| Q2 | `DuelBot.sling`: coasts instead of pushing toward its pass | `theHardestLevelSlingsRoundAPlanetBetweenItAndItsTarget` fails ("slung round the planet in 0"). The coasting bot was still given the stunt and the bonus, so the new gas condition is what catches it |
| Q3 | `Orders.of(…)`: `tricks` true | `aComputerShipOfTheHardestLevelNeitherSlingsNorBendsItsShots` fails ("slung round the planet") |
| Q4 | `DuelBot.curving()`: ignores `orders.tricks()` | the same test fails ("searched for a bent shot") |
| S1 | `DuelBot.think`: the search runs and sets `curved`, but the bot keeps the path aim instead of `bent.heading()` | quick: `theHardestLevelHitsWithShotsBentRoundAPlanetInTheWay` fails. **Series: all four tests pass.** `hard` makes 5 + 17 = 22 "hits along a searched aim" (16 needed) and 0 + 4 "round a body" (R2-B1) |

### Round 1 findings

| Finding | State | How |
|---|---|---|
| B1 | closed as to wording; see R2-B1 | `0119` lines 76, 91, 142 and 169 say the series does not show hits round a body. The series test is renamed `theHardestLevelHitsAlongAimsItSearchedWhenABodyWasInTheWayInTheMeasuredSeries`. `BentShots` reports round-body hits apart and does not assert them. This is the first remedy I offered: narrowing the claim |
| B2 | closed for Tvillingarna; see R2-B2 | Line 152 now says a `medel` bot also falls round the planet and often earns the bonus. The pass distances it cites (about 460 e against 580–790 e) are round 1's measurements, correctly given. Månringen is added |
| N1 | closed | `BentShots` takes the gun's weapon id, counts only its `Fired` events, and matches hits only to the gun's shots. The round-1 bomb case (Månringen, seed 3, hit at step 8816) is now matched to a cannon shot fired at step 8657 |
| N2 | closed | Question 2 gives 26–28° for the quick scene and "a few degrees" on the shipped maps |
| N3 | closed | `aComputerShipOfTheHardestLevelNeitherSlingsNorBendsItsShots`, planted against: Q3 catches the sling and Q4 the search |
| N4 | closed | Step 3 now reads "Spelare 2: step the row until it shows 'bot {name}, svår'", which matches `setup.botNamed` and `setup.difficultyHard`. No "Svårighetsgrad" row is named |

### Is the quick scene's round-body proof sound?

Yes, as a partial proof.

- **What the test asks.** At least two hits in at least three of four seeds whose straight muzzle-to-hit line passes through the planet.
- **What I found.**
  - Round 1's probe put those lines 134–145 e inside the surface: far more than the fighter's 6 e radius plus the shot's 1.5 e, so no straight shot could make them.
  - The test fails when the criterion is turned off (Q1), when the search is removed (round 1, P5), and when the found heading is discarded (S1).
  - The lower levels are held to no search and no such shot in the same scene.
- **Its limits.** The `0119` text states them:
  - the scene is built for it: a planet with surface gR of about 105 000 e²/s², against 38 400 and 60 000 on the shipped maps;
  - the target does nothing and floats just outside the pull;
  - the shots turn 26–28°, short of the game's 30° `CURVED_SHOT`.
- **What it shows.** That the bot can bend a shot round a body onto a target that cannot be hit straight. It does not show that the bot does so in real matches. That is the part of the plan's proof that is still missing.

### Findings

**R2-B1 (Brist). The series assertion that replaced B1 passes when the searched heading is thrown away.**

- **What the test and the ADR say.**
  - The test is `theHardestLevelHitsAlongAimsItSearchedWhenABodyWasInTheWayInTheMeasuredSeries` (`BotTricksSeriesTest.java` lines 303–312), with `LEAST_SEARCHED_HITS` = 16 (line 284).
  - `0119` line 91 says it asserts that `hard` "hits at least 16 times with shots of its gun fired along an aim its search found (33 measured)".
- **What the plant showed.** In plant S1 the bot still searched and set `curved`, so it held its thrust and used the narrow firing window, but it fired along the path aim, not the heading the search found.
  - The series still counted 22 hits "along a searched aim" and passed.
  - Unfaulted, it counts 33.
  - The limit of 16, "about half of what was measured", sits below both. The test cannot tell a working search from one whose result is ignored.
  - The quick test does catch S1.
- **Why the path aim still hits.** Not checked. One likely reason: `curveMiss` is 4 e, less than the fighter's radius plus the shot's (7.5 e). A path-aim shot predicted to pass the target's centre by 4–7.5 e starts a search, yet strikes the ship. Another: the target does not coast as predicted.
- **Why it matters.** This test is the plan's "uppmätt serie" proof for the curved half of FX_R12.05. As written it shows that `hard` hits while it is in its curved-aim mode. It does not show that the aim it searched for makes those hits.
- **Remedy.** Either:
  - assert something the searched heading causes: for example, count only hits whose shot left at least `curveAimed` (or the aim's own tolerance) off the path aim, or set the limit above what S1 gives, with the S1 figure recorded; or
  - narrow line 91, the test's name and `LEAST_SEARCHED_HITS`' Javadoc to "hits while it aims by its search", and say that the series does not tell them from hits the path aim would have made.
- **Effect on status.** None for `pågår`.

**R2-B2 (Brist). The Månringen paragraph of "How to try it" (`0119` line 154) promises a contrast the game barely shows.**

- **What the ADR says.** "Where the path aim's shot would strike the planet, `svår` fires a shot that passes close by the planet's rim, or holds its fire; `medel` fires into the planet."
- **What I measured.** In the series' 32 Månringen duels per level, the first second left out:
  - `hard` fired 503 cannon shots that ended on `mitten`, 4.0 % of its 12 613 gun shots;
  - `medium` fired 920, 6.0 % of 15 284.
- **What the human check will see.** A person will see the hardest bot fire into the planet about eight times a duel, against about fourteen for `medel`. The sentence is true under its condition, but no player can see where the path aim's shot "would" go. As written, it invites the reading that `svår` does not fire into the planet.
- **The distance is ambiguous.** "Within about 1 800 e of it" refers grammatically to the planet. 1 800 e is the gun's reach (600 e/s × 3 s) from the bot. Two ships each within 1 800 e of the planet's centre, on opposite sides, can be 3 600 e apart: twice the reach.
- **Why it matters.** "How to try it" directs the human check, which is the last step before `klar`. This is the same kind of fault as round 1's B2.
- **Remedy.**
  - Say that both levels fire into the planet, `svår` about two thirds as often per shot, and that the bent shot past the rim is the thing to look for.
  - Say "within about 1 800 e of the bot (its gun's reach)".

**R2-N1 (Notering). The "Requirements" section and the questions leave the missing series proof to be inferred.**

- **What the section says.** Line 173: "FX_R12.05 stays `pågår` until the W9b human check". Read alone, that makes the human check the only step left.
- **What is still open.** The plan's automatic proof, "träffar med krökta skott i en uppmätt serie botmatcher", is not met. Lines 91 and 142 say so, and line 169 calls it "not yet shown".
- **What CLAUDE.md allows.** A signed human check can make a requirement `klar`. So the customer could sign "En match spelas mot botarna på högsta nivån" without being asked about the missing series proof.
- **What question 2 asks.** Whether a shot bent past or round a planet is what was meant. It does not ask whether the purpose-built quick scene may stand in for the series.
- **Suggestion.** Name the missing series proof in "Requirements", and put that choice to the customer in question 2 or a new question.

**R2-N2 (Notering). The series' two hits "round a body" are grazes, and `BentShots` claims more for them than the criterion holds at that margin.**

- **What the probe found.** The two hits the series counts round a body:
  - Tvillingarna, seed 23, slot 1, hit at step 4671: the straight line passes 12.5 e inside `väster`'s surface; the shot arrives 8.3° off that line;
  - Månringen, seed 27, slot 1, hit at step 1683: 5.3 e inside `mitten`'s surface; 2.9° off.
- **The rest.** The other 31 hits clear every body, by 2–465 e. 20 of Månringen's other 23 pass `mitten` by under 40 e. The shots arrive 0.1–8.8° off their straight lines.
- **Why the margin matters.** The damage point is on the target's hull (`Combat.java` line 229 passes the shot's end point). A straight shot needs only to clear the surface by its 1.5 e radius and strike somewhere on a 6 e hull. So a line a few e inside the rim does not show that "no straight shot could have made them", as `BentShots`' Javadoc says.
- **The count is also noisy.** Under plant S1 the round-body count doubled, from 2 to 4.
- **Why only a Notering.** The count is reported and not asserted, and `0119` does not lean on it.
- **Suggestion.** If it is ever asserted, require a depth margin of, say, more than a ship's diameter. Also take the bodies' positions at the firing step, not the hit step: Månringen's moons move.

### Not checked

- I did not play the game. Whether the sling and the bent shots can be seen, and whether `svår` feels harder, is for the human check.
- Why the path aim still hits under S1. The `curveMiss` explanation is a likely reason, not a measured one.
- `BotsDef.WHOLE_VALUES`, `StandingsChecks` and the `PersonalityTest` change (the architecture review's B1) I read but did not plant against. They passed in `quick`.
- I did not re-run `BotLadderTest`, `ClassBalanceTest` or `LaserOnlyInTheGameTest` beyond what `quick` runs. The ADR's tables of them are the builder's measurements.
