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
