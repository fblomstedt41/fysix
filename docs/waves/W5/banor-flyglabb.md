# Level review, wave W5: the flight lab's second start point

Reviewer: `ban-och-uppdragskritiker`. Date: 2026-12-01. Platform: macOS 26.2, arm64, OpenJDK 24.0.1. Worktree branch `worktree-agent-a02cc02096b185723`, HEAD `509d4b4`. Written in English at the customer's request.

This is a narrow review of one change: `assets/levels/flyglabb.json` gets a second start point, `{ "x" : 2500, "y" : 3694, "headingDegrees" : -90 }`, in commit `b40f11d`. The commit's diff to the level is that one line and nothing else. The reason is given in `docs/adr/0058-the-editors-logic.md`, line 53. I did not judge the rest of the level, the gravity role, or the staged changes to `EditorDefaults.java` and `DocumentTest.java` that were in the worktree when I started. They are not mine, and I left them as they were. This file is the only thing I wrote in the repository, and I committed nothing.

**Verdict: 0 Obstacles (Hinder), 0 Defects (Brister), 5 Notes (Noteringar). The new start point is sound, and adding it is the right fix. It changes nothing the flight lab measures.**

## The start point

Checked, by running or by reading:

- **Not in a wall.** The simulation's check passes with one and with two players: `Simulations.check(level, tuning, 1)` and `(…, 2)` both return `[]`. `WorldView.placementProblem(2500, 3694, 6)` is empty. The nearest wall is `gång-uppe`, 2 114 e away; the nearest wall to the first start point is `port-uppe`, 2 150 e away. I computed both from the file.
- **Not in a body.** The point is exactly 306 e from the centre of `hemma`, which is the planet's radius of 300 plus the ship's radius of 6. So the ship touches the surface, just as it does at the first start point. The check rejects only a distance that is strictly shorter (`LevelRules.java` line 189). In a two-player duel world, both ships are `landed` from the first step. Each gets one `Landed` event, and neither moves in 10 s of idling. The positions stay exactly (2500, 4306) and (2500, 3694).
- **Gravity is below the engine.** The simulation measures the pull as 76.8935 e/s² at both points, toward `hemma`: (0, −76.89) at the first point and (0, +76.89) at the new one. That is 80 · (300/306)². The Fighter's acceleration is 2200 / 11 = 200 e/s² with a full tank. The escape speed is 190.70 e/s at both points (`escapeSpeedAt`). No other body reaches x = 2500. `jätten` (range 2 400) reaches only to x = 4 900, and `slungan` (range 900, on a ring of 1 600 around x = 7 300) only to x = 4 800. The measured pull has no x component, which agrees. A ship at full thrust is 667 e out and moving at 484 e/s after 3 s, measured from each point.
- **Not in a moving body's path.** `slungan` circles `jätten` (7300, 4000) at a radius of 1 600. The new point is 4 800 e from that centre, which leaves 3 044 e to spare after the body's radius of 150 and the ship's 6. The simulation's path rule (`LevelRules.java` lines 205–209) passes.
- **`sten` does not run into it.** I let the lab world run for 120 s with the ship idle. `sten` stays 598.85–600.18 e from the centre of `hemma`. It comes no nearer than 293.0 e (centre to centre) to the new point, and 294.0 e to the first. Contact would need less than 20 e (6 + 14). The editor's check does not look at loose objects' paths. If `sten` were knocked onto a start point, a ship coming back would take the next free point or push it aside (`Respawns.java` lines 56–66, 92–137). I read that code but did not run a case where `sten` is knocked off its orbit.
- **The editor's check.** `LevelCheck.check` gives `[]` for the shipped level. For the same level with only the first start point, it gives exactly one error: `modes: a duel needs two start points or more; the level has one`. I ran both.
- **Fair as a duel start.** The new point mirrors the first exactly in the line y = 4000, which runs through the centre of `hemma` and the middle of the field. The heading is mirrored too (90° → −90°, away from the planet in both cases). I measured mirrored behaviour in a two-player duel world (Modern rules, Fighters):
  - Both ships lifting straight off: at 3 s, y − 4000 = ±973.0949. At 10 s it is ±3933.6557, and both ships hit the frame (`ram-uppe` and `ram-nere`) on the same tick, 1120, at 455.18 e/s.
  - Two simple bots: the deaths happen on the same ticks at mirrored places, (2091, 4074) and (2091, 3926).
  - The planet blocks the line between the two points, so neither ship can shoot the other from the start.

  The level itself is not a full mirror (N3), and the start is close (N2).

## Is adding it the right fix?

Yes. The other options are worse:

- **Naming the race instead.** A race needs at least one gate (`LevelChecks.java` line 165). That would put a gate in the lab and claim a mode the lab is not built for. Whether the lab draws gates, and so whether its reference images would change, I did not check.
- **Naming no mode, or a mode for levels that are not played as a match.** This is a format change. The format requires at least one mode from `LevelDef.MODES` = `duel`, `race` (`LevelChecks.java` lines 67–72, `LevelDef.java` line 85). It would need a decision note, the schema's list of choices, and possibly the migration.
- **Leaving the lab out of the check's test.** This breaks W5's automatic proof, "Alla medföljande banor klarar kontrollen" (`docs/genomforandeplan.md` line 292).

The second start point costs one line and does not touch the lab (see below). It makes the level's claim true in the sense the simulation can enforce: a two-player duel on the level passes `Simulations.check(MatchSetup)` under both Modern and Classic rules. Two simple bots also finish such a duel.

## What it changes in the flight lab

Nothing that is measured. Checked:

- **The physics lab, old level against new.** I ran `LabRunner` twice, once on the worktree's `assets` and once on a scratch copy where `flyglabb.json` alone is replaced by its version before `b40f11d`. `diff` of the two files shows only the start-point line. The two `rapport.md` files, and the two `matvarden.csv` files, differ only in the three step-time rows, which are wall-clock times. All five SVG plots are byte-identical. "Hinder för att spela banan" is 0, "Dragning vid startpunkten" is 76.89 e/s², and the idle ship's movement and collisions are 0 in both. The state sum after 120 s is `0xbcd8ad499a2aabfb` in both.
- **My own run.** The scripted flight of `DeterminismScene` (lift off, 20 s toward the moon, then seeded controls), run on the old and new level, gives the same 120 per-second state sums. The 60 s idle run gives the same 60 sums.
- **Why, from the code.** The simulation uses the start-point list in two places only:
  - Slot *i* starts at point *i* (`Ships.java` line 159). The lab has one slot (`LabSession.java` line 163; the lab scenes call `create(level, tuning, 1)`).
  - Respawns (`World.java` line 150) run only for a ship with lives left (`Respawns.java` line 33). A lab ship has no pilot, so it has 0 lives (`Ships.java` lines 145–152).

  The editor's physics aids try the level's start points in order, so they still use the first (`ProbeWorld.java` line 84).
- **The level's checksum changes** (SHA-256 `df28074c…` before, `5e228582…` after). A lab recording made before the change would be refused as "another level". It is already refused for another program version, because the version is the commit. The stored sample `session/src/test/resources/replay/v1/flight.replay` is played against its own header, not against the shipped file.
- **Tests.** `./gradlew :editor-core:test --rerun :sim:test --rerun :lab:test --rerun`: 55, 224 and 12 tests, no failures and nothing skipped, including `CheckTest.everyShippedLevelPassesTheCheck` and `LevelRulesTest.theShippedFlightLabLevelIsPlayableWithTheShippedTuning`. I also ran `:client-core:test --tests '*LabSessionTest' --rerun`: 30 tests, no failures. Its unplayable-level case moves only the first start point and still finds `spawns[0]`.

## Findings

| # | Severity | What | Where | Why it matters |
|---|---|---|---|---|
| N1 | **Note** | The level names the duel only because format 5's migration put it there for every older level. It was not a choice for the lab. The duel is also inert: the game's menu does not offer `flyglabb` (`GameData.LEVELS` holds the other four levels). | `LevelV4ToV5.java` line 55; `docs/adr/0052…` line 14; `GameData.java` lines 28–33 | The fix is still right (see above). Whether the lab should name a mode at all is a question for the customer. If the answer is no, that is a format decision, not a level edit. I recommend keeping the second start point either way. |
| N2 | **Note** | As a duel, the start is very close. The two points are 612 e apart through the planet and 961 e apart along its surface. The first two start points of the shipped duel levels are 6 000 (`grottan`), 7 600 (`manringen`) and 8 237 e (`tvillingarna`) apart. Two simple bots (Modern rules, 3 lives) made their first kills at 4.69 s and finished in 17.9 s on all 10 seeds. On the duel levels the first kills came at 22.07, 27.81 and 38.98 s, and the matches lasted 70.0, 87.2 and 120.9 s. | My runs; spawn lists of `assets/levels/*.json` | It is not unfair, because the points are mirrored and the planet covers both. But the lab would make a short and crowded duel. That matters only if it is ever offered as a duel level. |
| N3 | **Note** | The level is not a full mirror in y = 4000, even though the start points are: <br>– `sten` starts 274 e above the first point (gap between surfaces). A ship lifting straight off from the first point passes 175.9 e from it, while a ship lifting off from the new point stays at least 579 e from it for 10 s. <br>– The corridor (`gång-nere`, `gång-uppe`) lies on the new point's side only. <br>– `klippa` and `tak` are not exact mirrors: mirrored, `klippa` would reach y = 5 900 at x = 4 600, while `tak` reaches y = 6 000 at x = 4 550. <br>– `slungan` starts at the top. | `flyglabb.json` lines 11–12, 14–15, 21, 25 | The effects are small and far from the start: the bots' deaths in the first 18 s were exactly mirrored. These are features of the lab level, not of this change. Worth knowing before the lab is ever called a fair duel level. |
| N4 | **Note** | The level holds two players, while a duel is for 2–4 (FX_R09.01.01), and the shipped duel levels have room for four (`DuelLevelsTest.java` line 59). The editor requires only two for a duel (`Checks.java` line 91), in line with `0056` ("a duel two"). A three-player duel on the lab level is refused: `the level has 2 start points but 3 are needed` (run under both rule sets). | `Checks.java` line 91; `DuelLevelsTest.java` line 59 | It does no harm now. Anything that later offers a duel on any level that names it (the editor's test play, a menu) must use `Simulations.check(MatchSetup)` to limit the number of players. The game's setup already does (`GameData.java` line 96, read, not run). |
| N5 | **Note**, outside this change | Two identical simple bots always draw on mirrored levels. They die on the same tick at mirrored places, every life. This happened on all 10 seeds on `flyglabb` and on each of the three shipped duel levels. | My runs (`MatchStatus.winner` = −1) | `DuelLevelsTest.twoSimpleBotsFinishADuelOnEveryLevel` checks only that the match ends, which it does. It shows nothing about whether a duel can be won. That is for the W6 bots and the playtest, not for this level. |

## What I did not check

- How the second start point looks in the editor or in the game. I saw no image.
- Whether a duel on the lab level is fun or feels fair. Nobody can judge that without playing it, and only the customer can.
- Whether the lab draws gates (relevant only to the rejected option of naming the race).
- `sten` knocked off its orbit by rams or blasts. I reasoned about it from `Respawns.java` but did not run it.
- The level's gravity role (`resource`) and the rest of the level: outside this narrow review.
