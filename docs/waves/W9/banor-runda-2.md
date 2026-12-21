# W9 gate: levels and missions review, round 2

Reviewer: the levels and missions reviewer (`.claude/agents/`), on 2026-12-11, in the worktree `fysix2-w9` on branch `w9` at `f6f41214`. The code is that of merge `853f5bf4`. Written in English at the customer's request; names of levels, missions and machine values are kept in Swedish.

Round 1 is `docs/waves/W9/banor.md` (at `f37d628d`): no Obstacle, no Defect, five Notes. Since then two merges reach the levels and missions:

- `853f5bf4`: a heap at rest stops turning (`docs/adr/0104`, addendum "a heap at rest stops turning").
- `134a7b2d`: the team bots share tasks by personality (`0108`, `0109`).

No file under `assets/` changed: `git diff f37d628d f6f41214 -- assets/` is empty. So every level and mission file is as I judged it in round 1. What can have moved is how the simulation and the bots play them.

## What I ran and read

**Read:**

- `0104`'s new addendum, and `0108` and `0109` in full.
- The diff of `LooseCollisions`, `World` and `Mission` between `134a7b2d` and `853f5bf4`.
- The Kometen script (`MissionScripts.kometen`) and the chaos harness (`ShippedMissionChaosTest.play`, `check`).
- The fresh soak report `build/soak/rapport.md` (15:38).
- The holding zones and bodies of the team levels; Kometbanan's bodies, zones and events.

**Ran (all on `f6f41214`; I changed nothing in the worktree but this report):**

| Run | Result |
|---|---|
| `:client-core:test --rerun` with `FlyktenTest`, `BelagringenTest`, `ShippedMissionsTest`, `ShippedLevelsTest`, `ShippedMissionChaosTest` (quick), `TeamLevelsTest`, `TeamTasksInTheGameTest`, `BotLevelInTheGameTest`, `MissionTogetherTest` | 9 + 7 + 7 + 5 + 5 + 2 + 1 + 1 + 3 tests, 0 failures (14:39 UTC) |
| `:ai:test --rerun` with `BotLevelsTest`, `GravityRolesTest`, `DuelLevelsTest`, `TeamBotsTest`, `WideLevelTest`, `RaceBotTest` | 5 + 7 + 4 + 10 + 1 + 1 tests, 0 failures (14:39 UTC) |
| `:client-core:slowTest --rerun --tests '*ShippedMissionChaosTest*'`, under `nice` | 1 test, 0 failures, 739.8 s (started 14:40 UTC, load average 70–120); report `client-core/build/chaos/uppdrag.md` |
| Each shipped mission's script, by a probe of mine: bare match (`MissionRun.Match`) and from the menu (`MissionRun.fromMenu`) | all 13 won with three stars, both ways (table below) |
| The editor's check (`LevelCheck.check` with `ShippedMatches.play`) on each of the 30 files under `assets/levels`, by a probe of mine | 0 problems in every file, errors and warnings alike |
| Kometen's chaos seeds 9038 and 9086, replayed through the test's own `play` (by reflection) and by a copy of its loop that logs the deaths and the probe | below, N6 |

The probes were scratch code in my session folder, compiled against the test classes. They are not in the repository and are deleted.

**The soak.** I did not run it. Its report is from a run that started at 14:08:56 UTC (15:08:56 local) and took 1 778 s (`ai/build/test-results/soakTest`). `sim`'s `LooseCollisions.class` was compiled at 15:06:03 local, and it contains `settle`, the heap rule. So the soak ran with both merges' code. I infer this from the timestamps; I did not check the code byte for byte.

## Missions

### Can any shipped mission now lock? No

**What the heap rule can do** (read in `LooseCollisions.settle`, `sim/src/main/java/net/force2dev/fysix2/sim/internal/LooseCollisions.java:390–411`):

- It skips anchored objects (line 393).
- It sets an object's spin to 0 and puts back the angle of that step (line 408 on). It does not touch position or velocity.
- So it cannot carry a needed object anywhere, or keep one from being hooked, pushed or reset.
- It reaches the cargo of Bärgning, Bogseringen, Budet and Kometen, and the stones the chaos run throws into every mission.
- It does not reach Krökta skott's mast, Övningen's target or Rivningen's barrels, which are anchored.
- Flykten, Slungan, Snålskjuts and Tjuven have no loose object of their own.

**Measured:**

- **The quick chaos run passes.**
- **The slow chaos run passes**: no run locked, and none stood stranded.
- **The slow run's report matches round 1's, apart from one line.** I diffed it against round 1's report (copied before the run). The short push (40 seeds, 5 s) is the same character for character. The long push (100 seeds, 60 s) is the same except Kometen:

  | Kometen, 60 s of chaos | Won by the script | Lost after |
  |---|---|---|
  | Round 1 | 99 | 1, on the clock |
  | Now | 98 | 2: 1 on the clock, 1 on lives (seed 9038) |

  Seed 9038 ends at 163.8 s, before the 180 s limit, so it is an end and not a lock. What happened is N6.
- **The thrown stones are loose objects.** So the heap rule can change a chaos run's course even where the scripts' own runs do not move. This is the likely reason seed 9038 went another way, but I did not trace the fork.

### Does each mission still win by its script with its stars? Yes

| Mission | Bare match | From the menu |
|---|---|---|
| Bärgning | won 58.68 s, 3 stars, fuel 29.68, damage 0 | won 58.69 s, 3 stars |
| Belägringen | won 89.53 s, 3 stars, damage 0 | won 98.49 s, 3 stars, damage 14.8 |
| Bogseringen | won 32.59 s, 3 stars, fuel 15.88 | won 32.54 s, 3 stars |
| Budet | won 40.51 s, 3 stars, fuel 6.50 | won 40.53 s, 3 stars |
| Flykten | won 8.36 s, 3 stars, fuel 8.36, damage 0 | won 8.35 s, 3 stars |
| Kometen | won 43.93 s, 3 stars, fuel 13.32 | won 44.18 s, 3 stars |
| Krökta skott | won 32.20 s, 3 stars | won 32.22 s, 3 stars |
| Övningen | won 71.98 s, 3 stars | won 71.99 s, 3 stars |
| Rivningen | won 34.68 s, 3 stars | won 34.69 s, 3 stars |
| Samlaren | won 40.75 s, 3 stars, fuel 8.47 | won 40.77 s, 3 stars |
| Slungan | won 45.77 s, 3 stars | won 45.77 s, 3 stars |
| Snålskjuts | won 34.27 s, 3 stars, fuel 2.40 | won 34.19 s, 3 stars |
| Tjuven | won 26.88 s, 3 stars, fuel 2.43 | won 26.90 s, 3 stars |

- **The bare times equal round 1's to the hundredth** in all 13 missions. That agrees with the builder's "no course moved" for the scripts. I did not check it in his way (with the drift left out of the sum).
- **Belägringen from the menu** (98.49 s, damage 14.8) is the figure `0091` gives ("from the menu at 98.5 s with damage 15"). It is not new.
- **`ShippedMissionsTest.everyShippedMissionHasAScriptThatPlaysItThrough` passes.** It also holds each win to the third star's margins.

### The missions one by one

- **Flykten, Belägringen and their levels** stand as in round 1. Their files are unchanged and their scripts give the same figures. `FlyktenTest` (9) and `BelagringenTest` (7) pass. The heap rule cannot reach Flykten: Novan has no loose object, and the rule acts on loose objects only. I did not fly my round 1 grids again.
- **The four cargo missions** (Bärgning, Bogseringen, Budet, Kometen) win as before. `ShippedMissionsTest`'s cargo tests pass: the tether's key is named before the first hook. The chaos harness's `check` would have failed on a lost cargo not back within 30 s, and it did not.
- **Kometen** has one new chaos result (N6). It is not a lock.
- **The other missions**: no change in any figure I have.
- **The campaign**: `ShippedMissionsTest`'s campaign tests pass.

## Team levels with the new bots

`0109` changes who holds and who contests in Håll zonen, and in Samlarkamp it sends the contesting ship after the other team's carriers. These are the team levels where those modes are played:

- **Håll zonen:** Månkarusellen, Vågskålen, Fyrklövern.
- **Samlarkamp:** Månkarusellen, Brunnarna, Vågskålen.

The figures below are from the soak report of 15:38, two rows per level and mode: "soak" seating and "person" seating. In Håll zonen and Samlarkamp, the shares and counts I compared with `0109`'s tables are the same:

- Månkarusellen hold: 57.5 and 65.0 % for the person's side.
- Månkarusellen collect: 58.8 %, with 26 of 40 matches at 20.
- Brunnarna collect: 43.8 %, with 35 of 40 at 20.
- Vågskålen collect, four against four: 30.0 %.

Boll moved a little since the W9 telemetry (drawn 128 of 240 against 126; 70 of 120 four-against-four matches without a goal, against 71). That fits the heap rule reaching the ball. I assume this and did not trace it.

### Månkarusellen (obstacle that moves) — plays as its role says

**The role in the numbers:**

- The zones are rings 110–280 e round two moons. The moons orbit the hub at 950 e every 70 s, so at 2π·950/70 = **85 e/s**.
- A holder must fly a curve at that speed. It needs 85²/950 = 7.7 e/s² toward the hub, and the hub gives 90·(220/950)² = 4.8.
- Within its ring the moon pulls 8.9 e/s² at 110 e and 1.4 at 280 e.

**What the soak shows:**

- **Håll zonen:**
  - Every one of its 160 matches reaches 60, in a mean of 76–88 s.
  - Ships spend 0.44–0.49 of their time in a zone.
  - Wall or body deaths are 0.05–0.15 a match.
  - The nearest approach between the teams is 16–60 e: the contest happens.
- **Samlarkamp:** the teams now meet (nearest approach 14–21 e, where `0109`'s "before" was 2 444 e at two against two). Wall or body deaths are 0–0.03 a match.

**Tests:** `TeamBotsTest.inHoldTheZoneOnTheMoonCarouselTheGamesBotsKeepPaceWithTheMoonsAndHoldTheirZones`, the two new `TeamBotsTest` tests and `TeamTasksInTheGameTest` pass.

The moons are still the thing to keep pace with. The new bots add contact; they do not remove the role. The clock now decides 13–14 of 40 Samlarkamp matches at two against two. That is a pace question `0109` leaves to the customer, not a matter of the gravity role.

### Vågskålen (obstacle) — plays as its role says; see N7

- **The ring zone** lies 420–620 e from a planet of radius 260 and surface gravity 110. The planet pulls 42 e/s² at its inner edge and 19 e/s² at its outer edge. A ship that stands still falls, as the description says; a circular orbit there runs 133–109 e/s.
- **The test:** `TeamBotsTest.inHoldTheZoneTwoBotsSharingTheRingRoundVagskalensPlanetGoRoundItToEachOther` passes.
- **Håll zonen in the soak:** none of 160 matches reaches 60.
  - Points of both teams: 43–44 a match at two against two, and 8.9–11.4 at four against four.
  - Longest spell without a point: 66–70 s at four against four.
  - Shot down: 12–24 a match. Wall or body: 0.10–0.23.
- **Samlarkamp in the soak:** 37–40 of 40 matches reach 20, and wall or body deaths are about 0 a match.
- **`0109` says its change cannot reach Håll zonen here**, since there is one zone. Its before and after columns give "180 s (none at 60)" for both. I did not re-measure "before".

### Fyrklövern (shelter) — plays as its role says

- **The saddle.** The four planets stand 1 063 e from the saddle's centre and each pulls 2.3 e/s² there, cancelling at the centre. So the zone (radius 260) is a place "where a ship stays with a light hand on the throttle".
- **The soak's idle spells.** A spell counts when a ship stays within 25 e for 10 s. There are 0.68–0.70 a match in Håll zonen at two against two, and none to speak of in the other modes. That fits ships sitting in the saddle; I assume this and did not trace it.
- **Håll zonen reaches 60** in 25–27 of 40 matches at two against two, and 11–17 of 40 at four against four.
- **Battle and Boll** do not use the new rule (`0109`: the same matches to the step before the heap merge).

### Brunnarna (obstacle) — plays as its role says

- **Gravity** is uniform, 20 e/s² downward.
- **Samlarkamp:**
  - 34–39 of 40 matches reach 20.
  - Crystals are dropped 1.4–3.8 times a match, with no wall or body deaths to speak of (0–0.03).
- **The chase.** With the new rule, a carrier shot down drops its crystals, and they fall to the floor, as the description says. Both teams together score 35–36.5 points a match, which suggests that dropped crystals are fetched again (assumed; I did not trace a dropped crystal).

### Dubbelstjärnan

Not played in Håll zonen or Samlarkamp, so `0109` does not reach it. Its Boll rows may move with the heap rule (see above). No row sits outside what round 1 saw for a sling level. I did not fly it.

## Round 1's notes: which still stand

- **N1 (Flykten: a ship struck by Novan's surface just after 6.5 s is told it was the wave)** stands. `flykten.json` is unchanged, and the rule cannot reach the ship's flight. I did not fly the 6.5–6.8 s window again.
- **N2 (Flykten's widest wins keep a little over 1 000 e from the star)** stands, for the same reason. The script's 8.36 s is unchanged. Not re-flown.
- **N3 (Belägringen's lee lies where the goals do not)** stands. It is now carried to the human check: `docs/waves/W9/grindrapport.md`, line 67, asks it.
- **N4 (the question for answer 10 called Belägringen "the only shipped level" without a role)** stands as a record. The phrase appears only in the verbatim quotes in `0107` and `0091`, not in README or the gate report (searched).
- **N5 (Novan still stands, pulls and burns after it "explodes")** stands. The data is unchanged.

## Findings

No Obstacle. No Defect.

**N6 (Note). Kometen: the probe can come to rest on Glöden's surface, where nothing puts it back. Two pilots died trying to fetch it.**

- **What.** In the slow chaos run, seed 9038 (60 s of chaos), the script takes over at 60.0 s with the probe hooked. It hauls the probe home in a straight line that passes Glöden. The probe swings into the star's heat:
  - at 110 s the probe is 192 e from Glöden's centre;
  - at 112.5 s the ship is destroyed by the star (`cause=STAR`, at 3 756, 2 656).
- **The probe stays on the star.** From 115 s it lies at rest on Glöden's surface: (3 754, 2 532), 168 e from the centre, velocity 0, inside the heat (full 25 a second at the surface). The cargo has fragility 0, so the star does not break it. It has not left the level, so it is not "lost" and is not put back.
- **The script fails to fetch it.** It hooks the probe "from above", not from the side away from the star. It dies by the star at 137.4 s and 163.8 s, and the mission ends lost on lives.
- **My own pilot fails too.** It came from the side away from the star and was switched in at 115 s. It died at the surface (140.9 s), and the probe came off the star as it did; I did not find out whether its hook or its wreck moved it. The clock then ran out while it chased the probe westward.
- **Where.**
  - `assets/missions/kometen.json`: no event for the probe at Glöden.
  - Compare `assets/missions/bargning.json`, lines 476–540: the events `i Härden kapsel-1…3` end Bärgning lost when a capsule enters the star's ground zone `ytan` (`0075`, B6).
  - The script: `MissionScripts.kometen`, the `hook(probe, 0, 1)` branch for a probe off the comet.
- **Why it matters.**
  - In that state the required goal `sonden` can only be met by a dive into the star's heat to within the tether's 80 e of its surface. I have not shown that a person can do it, and two scripted pilots could not.
  - The mission does not lock: it ends on lives or at its 180 s clock (here at 163.8 s). FX_R07.13 asks for a reset only when the object is destroyed or leaves the level, so this is a Note, not a Defect.
  - A player could be left for up to three minutes with a goal that seems in reach but is not. Bärgning already ends on the same kind of state.
  - The state is not caused by the heap rule: a probe can lie at rest on the star with or without it. The rule only (likely) moved the chaos run that found it.
- **What would mend it.** Data only, one of:
  - an event when `sonden` enters a zone on Glöden's ground that puts it back where it started (the action `move`, as `borta`'s reset does), with a text;
  - or one that ends the mission lost, as Bärgning does.
  
  The script could also route home round the star, but that only changes the test.

**N7 (Note). At the game's default limits, Håll zonen on Vågskålen never reaches 60, and Fyrklövern four against four seldom does.**

- **What.** The soak now plays to the setup's limits (`0109`, part 3). In its report:
  - Vågskålen Håll zonen: 0 of 160 matches reach 60. Four against four, both teams together score 8.9–11.4 points in 180 s, with spells of 66–70 s without a point.
  - Fyrklövern Håll zonen: 11–17 of 40 reach 60 at four against four.
  - Månkarusellen: 160 of 160 reach 60.
- **Where.** `build/soak/rapport.md`, the Håll zonen rows. The limit is `DuelSetup.GOALS`/`DEFAULT_GOAL`. The comment there says a match of the default length should be "decided by play and not over seconds after the first arrival" (`0094`).
- **Why it matters.**
  - On the one-zone levels, the gravity role puts every ship of both teams in one place: a ring where standing still means falling (Vågskålen), or a saddle (Fyrklövern). Among bots that place becomes a brawl in which seldom one team holds it alone.
  - The clock, not the limit, then ends the match. It is decided by points, so it ends and nothing locks.
  - `0109` shows this was so before its change ("180 s (none at 60)"). It is visible now only because the soak plays to 60.
  - Whether a three-minute brawl for ten points is fun, or whether the limit on these levels should differ, is for the customer and the play test. The telemetry reviewer may want to look at it too.

## What I could not verify

- **Whether a person can fetch Kometen's probe** from Glöden's surface (N6).
- **Whether a bot teammate that leaves its crystals to chase a carrier** feels like help (`0109` leaves this to a person).
- **Whether the one-zone brawls of N7 are fun.**
- **How a heap at rest looks.**

I rendered no image and viewed none. I did not run the soak, `TeamBalanceTest` or the whole `check`. The bot runs I name are the existing tests and the soak's report; I wrote no bot run of my own.

## Verdict

**Passes:** no shipped mission can lock, all 13 still win by their scripts with three stars, and the team levels still play as their gravity roles say with the new bots; round 1's five notes stand, and two new notes (N6 Kometen's probe on the star, N7 the one-zone Håll zonen limit) are left for the builder and the human check.
