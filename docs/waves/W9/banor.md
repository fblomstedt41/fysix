# W9 gate: levels and missions review (round 1 of this gate run)

Reviewer: the levels and missions reviewer (`.claude/agents/`), on 2026-12-11, in the worktree `fysix2-w9` on branch `w9` at `f37d628d`. Written in English at the customer's request; names of levels, missions and machine values are kept in Swedish.

An earlier gate run on this branch had its reports lost. Its fixes are merged (`83bd8af0`, `f37d628d`). I judged afresh and assumed no earlier verdict. Where I cite an ADR's figure without having measured it myself, I say so.

## What I ran and read

**Read:** `assets/levels/novan.json`, `assets/missions/flykten.json`, `assets/levels/belagringen.json`, `assets/missions/belagringen.json`, `assets/campaigns/stjarnvagen.json`, `git diff main...w9 --stat -- assets/` and the diff of every level file, `docs/adr/0104` (all of it, its three addenda included), `docs/adr/0091` (D4 and the two addenda of 2026-12-11), `docs/adr/0107` answers 10 and 11, FX_R01.08 and FX_R07.13 in `docs/krav/krav.yaml`.

**Ran (all on `f37d628d`, nothing changed in the worktree but this report):**

| Run | Result |
|---|---|
| `:client-core:test` with `FlyktenTest`, `BelagringenTest`, `ShippedMissionsTest`, `ShippedLevelsTest`, `ShippedMissionChaosTest`, `TeamLevelsTest` | 9 + 7 + 7 + 5 + 5 + 2 tests, 0 failures (fresh run, 10:06 UTC) |
| `:ai:test` with `BotLevelsTest`, `GravityRolesTest`, `DuelLevelsTest`, `TeamBotsTest`, `WideLevelTest`, `RaceBotTest` | 5 + 7 + 4 + 8 + 1 + 1 tests, 0 failures (fresh run, 10:07 UTC) |
| `:client-core:slowTest --tests '*ShippedMissionChaosTest*'`, under `nice` | 1 test, 0 failures, 508.6 s (started 10:07 UTC); no mission locked; report `client-core/build/chaos/uppdrag.md` of this run |
| The editor's check (`LevelCheck.check`, with `ShippedMatches.play`) on each of the 30 files under `assets/levels`, by a probe of mine | 0 problems in every file, errors and warnings alike |
| Each shipped mission's script, bare match, by a probe of mine | all 13 won with three stars (table below) |
| Flykten flown by my own pilots: 208 held-throttle runs (north and south flank), 1 579 ways round, 25 odd pilots, 6 runs with every damage event logged | below |
| Belägringen: a pilot that takes out the hangar and lands on Klippan at 11 angles, through `BelagringenTest`'s own `hold` by reflection | below |

The probes were scratch code compiled against a copy of the test classes, in my session folder, not in the repository.

The scripts, bare match (`MissionRun.Match`, `MissionRun.script`):

| Mission | Result |
|---|---|
| Bärgning | won 58.68 s, 3 stars, fuel 29.68, damage 0 |
| Belägringen | won 89.53 s, 3 stars, damage 0 |
| Bogseringen | won 32.59 s, 3 stars |
| Budet | won 40.51 s, 3 stars |
| Flykten | won 8.36 s, 3 stars, fuel 8.36, damage 0 |
| Kometen | won 43.93 s, 3 stars, fuel 13.32 |
| Krökta skott | won 32.20 s, 3 stars |
| Övningen | won 71.98 s, 3 stars |
| Rivningen | won 34.68 s, 3 stars |
| Samlaren | won 40.75 s, 3 stars, fuel 8.47 |
| Slungan | won 45.77 s, 3 stars |
| Snålskjuts | won 34.27 s, 3 stars, fuel 2.40 |
| Tjuven | won 26.88 s, 3 stars |

Kometen, Bärgning, Belägringen, Samlaren and Snålskjuts agree with the figures `0104` and `0091` give, to the hundredth.

## Levels and missions

### Novan (level) — passes

Role `sling` (FX_R01.08), and the numbers bear it out. Novan has radius 250, surface gravity 900, falloff 2 and range 2 500, so the escape speed is √(2·900·250²/r): **483 e/s** at 482 e from the centre (where the script passes), 401 e/s at 700 e and 320 e/s at 1 100 e. Inside the range the engine may take a ship to the soft cap plus that (FX_R04.15), about 930 e/s where the run passes. Outside the range the cap is 450. The sling bonus is 0.2. The pull at the start point (1 500 e out) is 900·(250/1 500)² = **25 e/s²**, an eighth of the fighter's 200. So the ship can leave, but it falls in if it does nothing (my idle pilot was caught by the wave at 7.33 s, 669 e from the centre). The turn the star gives at the pass is small: at 900 e/s and 482 e it pulls 242 e/s², against 1 680 needed for a circle. The star gives the speed and the engine does the turning, as the briefing tells it ("låt draget slunga dig österut").

There is one start point, so there is nothing to compare for fairness, and the level is offered to one player only (`MissionTogetherTest`'s rule: no more players than start points). The level is not symmetric, but it does not need to be: my held runs over the **south** flank gave a grid identical to the north's, digit for digit.

**Nowhere to be trapped:** Novan's surface gravity (900) is above the engine's 200, so a ship cannot lift off it. But a ship cannot stand there either: the surface destroys it (my logged runs: `Destroyed … cause=BODY` at 256–260 e from the centre), and `ShippedMissionsTest.theGroundOfEveryBodyAShipCannotLiftFrom…` passes. The soft edge lies 25 000 e east of the system's edge, and the mission is over by 10.88 s whatever is flown. The editor's check finds nothing.

**Bots:** the level is `modes: ["mission"]` only and has no computer ships, so there is no bot run for it.

### Flykten (mission) — passes, with notes

**Goals and events.** There is one required goal, `ut` (reach `systemgränsen`), and the zone exists. The events:

- `början` at the start;
- `varning` at 2 s;
- `novan` at 6.5 s: the flag, a world wave of 20 000 from the star's centre, the camera to (3 000, 4 500) for 1.5 s, and the text `vågen`;
- `vågen hann före`: the wave comes to `systemgränsen`, the text `sent` and the mission lost;
- `stjärnan` and `tagen`: the ship destroyed, told apart by the flag `novan gick` being 0 or 1.

Every text named is defined, and every defined text is used. The flag is declared. The time limit is 40 s.

**It cannot lock.** Whatever the pilot does, the wave reaches the edge at 6.5 + 3 500/800 = 10.875 s and ends the mission lost. In 1 818 flights of mine the latest end was **10.88 s**, including pilots that flew north, south far, west, and that never touched the controls. There is nothing the mission needs that can be pushed, destroyed or lost (no objects, so FX_R07.13 does not apply). The quick chaos run passes. In the slow run (my own), after 60 s of chaos all 100 runs were over during the chaos (lost on lives), and after 5 s of chaos 38 of 40 were handed to the script, which won none (38 lost on lives). Each run ends; none is held. That the script cannot save a run that has wasted 5 s is the mission's design (a ten-second race), and `ShippedMissionChaosTest.ownWorldWave` is the narrow exception that allows it, tested by `theRunsExceptionForAWaveIsOnlyForAMissionsOwnWorldWaveSetOffAtATime`.

**The pass round the star is still the only way out (answer 11 of `0107`).** My held grid, with the throttle held from a wait and the nose at a point 300–1 500 e above the star's centre until past it and then at the middle of the edge, is identical, cell for cell, to the one in `0104`'s addendum ("Flykten a little easier"), on both flanks. It wins from every wait up to 3.0 s and from none at 3.5 s. Then the ways round I chose myself, not the test's sweep, 1 579 flights:

- 675 rectangle paths: up to a height of 900–3 500 e above the star's line, east, then to the edge;
- 204 arcs: a heading of 10–170° for 0.5–6 s, then the edge;
- 700 waypoints: x −1 000 to 5 000, 300–4 400 e above the star.

197 of these won. **The widest kept 1 099 e from the star's centre** (an arc at 60° for 3.0 s), then 1 010 and 987. None passed outside 1 100 e, which is deep inside the 2 500 e range, where the escape speed is still 320 e/s. No flight that stayed outside the pull came near to winning: no rectangle path at a height of 1 200 e or more won (the 15 that won flew at 900–1 100 e and came within 940 e of the centre). This matches `0104`'s own figures (widest win 1 099 e), which I have now measured myself.

**Earliest win: 7.70 s** over all my flights, so every win comes after the star explodes at 6.5 s, and the win's summary ("Bakom dig sveper Novans tryckvåg ut") is always true.

**Stars:** the second star asks for at most 60 damage; the third for 11 s and at most 10 damage. A clean pass earns three. A pass that grazes the heat (aim 410 e: 17.4 damage) or a half throttle (10.74 s) earns two, as `0104`'s correction says.

**The texts.**

- The briefing (593 characters) says what is true: six and a half seconds, the way round is too long, full throttle at once, close past the north flank but outside the heat, the weapons are locked.
- The start text and the warning ("Starta nu! Tätt norr om Novan, sedan österut!", 45 characters) are short and clear for a beginner. `FlyktenTest.theWholeWarningIsTypedBeforeTheLastStartThatWins` passes, and my grid agrees that 3.0 s still wins and 3.5 s does not.
- One loss text names the wrong cause; see N1.

### Belägringen (level) — passes

Role `shelter`, and Klippan bears it out. Klippan stands at (2 600, 1 708), radius 100, surface gravity 50, falloff 2, range 600: its centre 292 e south of Härskaren's straight path at y 2 000.

- The escape speed at its surface is √(2·50·100) = **100 e/s**. Its pull is 1.4 e/s² at its range, so it gives no sling worth the name; the role does not claim one.
- Its surface gravity, 50, is a quarter of the engine's 200, so a landed ship lifts off at will. There is no trap.
- The mother ship stops only for walls, bodies and anchored objects (`MotherShips.fits`); a player's ship bounces. So no player can block Härskaren against the moon, and the scripted run shows it passes the moon without stopping.

**The lee, measured by me.** A pilot took out the hangar first, then landed on Klippan and stayed while Härskaren went by. I ran it at 11 places round the moon, through `BelagringenTest`'s own pilot. The angles are measured from due south, east positive. "In reach" is the time a turret was within reach, summed over the turrets:

| Landed | In reach | Turret damage |
|---|---|---|
| 60° west of south | 47.9 s | 178 |
| 45° west | 38.6 s | 150 |
| 30° west | 53.4 s | 43 |
| 15° west | 51.8 s | 0 |
| due south | 51.2 s | 0 |
| 15° east | 52.1 s | 0 |
| 30° east | 53.5 s | 0 |
| 45° east | 63.1 s | 0 |
| 60° east | 83.9 s | 0 |
| 75° east | 94.1 s | 0 |
| due east | 104.0 s | 0 |

So the texts' "rakt söder eller sydost om den" is true with a margin: the lee runs from about 15° west of south round to due east. West of south it is not a lee.

The description names one role ("ett skydd"), and `ShippedLevelsTest`'s FX_R01.08 checks pass. There is one start point. The editor's check finds nothing. There is no bot run for a mission level; the hangar's fighters are the mission's.

### Belägringen (mission) — passes

Only texts changed in the mission file: the briefing gained the moon's sentence, and `igen` gained "eller i lä bakom Klippan". The goals and events are as at W8.

- I read them through again: the four required goals in an order that can be met (generator, port aft turret, engine, core), the two texts after the turret or the engine told by the counter `utslagna`, `kärnan för tidigt` ending the mission lost, `framme` ending it lost at the station, and a time limit of 300 s.
- Nothing the mission needs leaves the level: the parts are anchored and move with their ship, which moves only where it fits in the field.
- The script wins (89.53 s, 3 stars, no damage), and `BelagringenTest`'s seven tests pass. In the slow chaos run, after 60 s of chaos 68 of 100 runs were over during the chaos (lives), and the script won 17 of the 32 it was handed (8 lost on lives, 7 at the station). After 5 s of chaos it won all 40. These are the counts `0091`'s addendum gives, and none ended on the clock.
- The briefing is now 791 characters, the second longest after Rivningen's (799); see N3.

### Stjärnvägen (campaign) — passes

Flykten comes after Samlaren, at the end of the tether branch, and the description says so. `ShippedMissionsTest`'s campaign tests pass: each mission is opened by one before it, and each branch stays shut until its opener is won.

### The other shipped levels — no regression

The other 18 level files in the diff changed only `formatVersion` 8 → 9 and gained `music`, `decor: []` and `dust`. I filtered each diff for any other changed line and found none. The 12 level files not in the diff are untouched.

- The editor's check finds no problem in any of the 30 files.
- Every script of the other 11 missions wins with three stars (table above).
- The bot runs that exist for the match levels pass (`BotLevelsTest`, `GravityRolesTest`, `DuelLevelsTest`, `TeamBotsTest`, `WideLevelTest`, `RaceBotTest`).
- `TeamLevelsTest` passes.

W9's physics changes (turning objects, the wave's shadow, a won mission sparing the player) reach these levels only through the simulation. Bärgning's and Kometen's figures moved by hundredths, as `0104` records.

## Findings

No obstacle. No defect.

**N1 (Note). Flykten: a ship that strikes Novan's surface just after 6.5 s is told it was the wave.**

- **What.** The loss text is chosen only by the flag `novan gick`, so a ship destroyed by the star's surface after the explosion is told `tagen`: "Tryckvågen hann ikapp skeppet. Dyk mot Novans flank genast."
- **Where.** `assets/missions/flykten.json`, the events `stjärnan` and `tagen`. Measured with every damage event logged:
  - held runs started at 4.0 s (aim 450 e), 3.8 s (aim 350 e) and 4.0 s (aim 300 e) were destroyed with `cause=BODY` at 6.76, 6.54 and 6.64 s and told `tagen`;
  - runs started at 4.2 and 4.5 s were destroyed with `cause=WAVE` and rightly told `tagen`.
- **Why it matters.** The text names the wrong cause, and its advice ("dive at the flank") is what the player just did too close. `0104`'s addendum of 2026-12-10 accepts this ("the wave reaches any ship that close within half a second"), but the wave does not get there first in these runs. The window is narrow (about 6.5–6.8 s, only for late starters already lost), and the loss summary names every cause, so this is a note.
- **What would mend it.** Data only: the event `tagen` could ask for a condition that tells the causes apart, if the format has one.

**N2 (Note). Flykten's widest wins keep a little over 1 000 e from the star.**

- **What.** Two of my 1 579 ways round won keeping 1 010 and 1 099 e from the centre: arcs at 60° for 2.5 and 3.0 s, then the edge, with 0 damage and three stars.
- **Where.** My probe's `round` run. `0104`'s addendum reports the same 1 099 e.
- **Why it matters.** `FlyktenTest`'s sweep holds the line at 1 000 e, so it is the test's own boundary that a few wins cross. Both are well inside Novan's 2 500 e range, where the escape speed is still about 320 e/s, so they are still a pass round the star using its pull, and answer 11 holds. It is a note so that a later change to the timing does not widen the corridor unseen. The test's 1 000 e is not the line answer 11 draws; the pull's range is.

**N3 (Note). Belägringen's lee lies where the goals do not.**

- **What.** The lee is south and east of Klippan, on Härskaren's starboard side. The goals ask for the port aft turret "ovanifrån" and the engine and core from astern.
- **Where.** `assets/levels/belagringen.json`; `assets/missions/belagringen.json`, the briefing and the texts `sköld` and `torn`.
- **Why it matters.**
  - The shelter is real (measured above), but whether a player uses it, or only rests there, is a question for a person. `0091`'s addendum leaves it to the human check too.
  - The briefing, now 791 characters, carries the moon's advice as one more instruction before the four goals; whether a beginner reads that far is for the play test.
  - The customer's option named a path that bends round the moon; the builder chose a straight path, and gave the measured reason (`0091`).

**N4 (Note). The question put to the customer for answer 10 said Belägringen was "the only shipped level" whose gravity had no role. It was not.**

- **What.** Depån (Rivningen's level) and Kanalen also have `gravityRole: none`, on `main` and on `w9` alike. My check run lists them, and so do the files.
- **Where.** `docs/adr/0107`, answer 10 (quoted, rightly, word for word), and `docs/adr/0091`'s addendum, which quotes it. The phrase came from W8's `docs/waves/W8/banor-runda-2.md`, N5 ("the only shipped level of 28 played levels with role `none`").
- **Why it matters.** The customer decided on a premise that was not quite true. The decision is probably unaffected (Belägringen's role is now real and measured), and the record must stay verbatim, but the error should not be repeated in the gate report or README.

**N5 (Note). After Novan "explodes" it still stands, pulls and burns.**

- **What.** The world wave leaves the body as it was: my late runs were destroyed by its surface at 6.5–6.8 s, and its heat kept hurting them (`cause=STAR`).
- **Where.** `assets/missions/flykten.json`, event `novan`, which has no action that removes the star.
- **Why it matters.** It does not change the play: a ship near the star then is lost either way. Whether it looks right that an exploded star is still there is for the human check of Flykten's look.

## What I could not verify

I cannot judge:

- whether the cut to the star for 1.5 s reads as "the star exploded, run" or is jarring;
- whether a beginner reads "Starta nu!" in time;
- whether the sling feels like the way out;
- how the explosion and wave look and sound;
- whether a player finds Klippan's lee or uses it.

These are left to W9's human check (`docs/waves/W9/grindrapport.md`). I did not render or view any image. The bot runs I name are the existing tests; I wrote no bot run of my own.

## Verdict

**Passes:** Novan, Flykten, Belägringen (level and mission) and the campaign stand. No mission can lock, the pass round the star is still the only way out of Flykten, no other level or mission regressed, and five notes are left for the builder and the human check.
