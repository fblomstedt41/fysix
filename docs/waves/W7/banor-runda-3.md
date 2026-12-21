# W7: level and mission review, round 3 (narrow: D1–D3 and the fixes of `0077`'s second addendum)

Reviewed: commit `ebfb09e` (tip of `w7`), 2026-12-04, in a worktree of its own. Reviewer: the level and mission critic. Round 2 is `docs/waves/W7/banor-runda-2.md`; the fixes are `docs/adr/0077`, addendum "after the second mission review". I wrote nothing but this report. The probes were one temporary test class beside the mission tests, removed again (`git status --short` shows only this file).

## Verdict

**The missions may go to the customer's playtest as they stand.** I found no obstacle and no lock: every mission I flew ends, by a win, a loss or its clock. D1 and D2 are closed. D3 is partly closed: the weapons lock stops shots and bombs, but the ship's hull can push the capsules home, for three stars, and `0077` says that family is closed. Two more defects are about what the player is told: Slungan's new moon text starts over at each landing, and Snålskjuts runs on to its clock after a missed sling, with nothing on the board to say so. The tester can be told about all three before the playtest. None of them blocks it.

| Grade | Count |
|---|---|
| Obstacle | 0 |
| Defect | D1 and D2 closed, D3 partly closed; 3 new (D4–D6) |
| Note | 5 new (M15–M19) |

## What was run, what was read, what only a person can judge

**Run, in the worktree:**

- `./gradlew :client-core:slowTest`: passed in 4 min 2 s. Its report `client-core/build/chaos/uppdrag.md` matches the two tables of `0077`'s second addendum number for number, and its list of seeds lost on the clock matches seed for seed.
- `./gradlew :client-core:test` for fourteen classes: the eleven mission classes, `ShippedMissionsTest`, `ShippedMissionChaosTest` and `SetupFitTest`. All 85 tests passed. Among them are the fixer's tests for D1–D3, the turret's hull, the moon text, the loss texts and the tether's key.
- **About 700 flights of my own**, in one temporary class, on the shipped files. Each is a `MissionRun.Match` flown with player 1's keys through the game's own key mapper (`Flight`). The board probes play from the menu through `MissionRun.fromMenu` and read the display's board every frame. Where I followed a chaos seed, I copied `ShippedMissionChaosTest.play`'s rule exactly: the same draws in the same order. The recipes are in the last section.
- A script that read the eleven mission files for text lengths, events that name a missing text, flag or zone, and texts that are never shown.

**Read, not run:** the diff of the level and mission files from `42c0915` to `ebfb09e`; `0077`'s second addendum; `MessageBoard.show` (a text shown again is typed again from its first letter); `Mission.java` (the trigger `landed`, delayed events, `MOST_WAITING` 8); `World.java` line 406 (the engine lets a landed ship go); `Landing.landIfTouchingDownSoftly` (a ship lands only with the engine off); `LooseCollisions` (the damage when a ship strikes a loose thing); `Combat.canHit`; `Bodies.heatAt`; `Texts.number` and the fuel line in `GameView` (`%.0f`); the playtest protocol's lines on Snålskjuts (`spelprov.md` 261, 464, 529).

**Not done:** I rendered no image and looked at none. I did not fly Tjuven again, since its files did not change; I only followed two of its chaos seeds. The new text events of Budet, Bogseringen and Kometen I only read, and ran the fixer's tests for them. I did not fly the ground zone `ytan` for a ship that only skims the planet.

**Only a person can judge:** how a stuck player works the keys on the moon (D5 rests on that); whether a beginner sees that a Snålskjuts try is lost (D6); whether ramming capsules is a fair way to rescue them (D4); whether six hits on the turret are too many by hand; sound. Every remark below about how hard something is for a person is an estimate, and is marked as one.

## D1–D3

| Defect | State | Evidence |
|---|---|---|
| **D1** Rivningen's tank of ten bursts | **Closed** | Below |
| **D2** Krökta skott's close defence never explained | **Closed** | Below |
| **D3** Bärgning won by shooting the capsules home | **Partly closed**: shots and bombs closed; the hull's push remains (**D4**) | Below |

**D1, flown.**
- *My G3 again:* nose north, engine on, the afterburner pressed again for each burst. In 20 s that was 39 bursts. The tank read 100.00 after them, and the fuel counted was 0.00. The mission's script then won at 52.9 s with two stars. In the old G3, flown to the clock, the tank stood at 100 throughout; the mission was lost on the clock only because that pilot never bombs.
- *Does unlimited fuel open a shortcut?* I attacked it by bombing from farther out, coming in fast. The pilot was the script until the guard turret fell, then the bomb flight. It started from a standstill on the script's own line to the first barrel, ran in toward the barrel and let the bomb go as soon as a bomb could reach the wall at that speed. Then it turned for the start, on the afterburner or the engine.

  | Speed when the bomb is let go | Engine alone | Afterburner |
  |---|---|---|
  | at rest, the script's stand (411 e from the barrel) | won, 3 stars, no damage | won, 3 stars, no damage |
  | 152 e/s (630 e) / 166 e/s (651 e) | won, 2 stars, 49 damage | won, 3 stars, no damage |
  | 251 e/s (784 e) / 411 e/s (1 014 e) | won, 1 star, 119 damage | won, 1 star, 97 damage |
  | 352 e/s (913 e) | lost, the wave | – (asked for 350, the afterburner overshot to 411 e/s: the row above) |
  | 450 e/s (1 043 / 1 066 e) | lost, the wave | won, 1 star, 121 damage |

  The faster the run-in, the worse the outcome. A ship coming in fast lets the bomb go farther out, but it is still flying toward the wall when the reactor goes. Unlimited fuel adds no speed (450 e/s was the most reached), so it opens nothing. I did not fly the run past the turret before it turns, or the attempt to outrun the wave from the wall, myself. The fixer's test `RivningenTest.fuelThatDoesNotRunOutIsNoWayPastTheGuardTurretAndOutrunsNoWaveFromByTheWall` flies both, and it passed.

**D2, flown from the menu, the board read every frame.**
- I flew four pilots, three lives each. The board text left after each loss, and how long it stood:
  - Over the rim and at the turret: `bränd`, 4.80 s.
  - At rest west of the planet: `nedfallen`, 9.25 s.
  - At a stand in the turret's sight: `igen`, 4.82 s.
  - Straight at the planet at 400 e/s: `nedfallen`, 4.82 s.

  Each text stood until my pilot, already back in play, flew into a jamming zone again and got `störd`. A text of about 105 characters is typed in about 2.6 s at the board's 40 characters a second. No loss text was replaced before it was typed out, and none named the wrong cause.
- *The turret's hull of 90 and the mission's own way:* the script wins at 32.2 s with three stars, 16 shots. Held back 30, 60 or 80 s, it still wins, at 62.2, 92.2 and 112.2 s. The turret's hull went 90 → 75 → 60 → 45 → 30 → 15 → gone, at 22.1, 26.0, 31.7, 31.9, 32.0 and 32.2 s. Once the aim is found, the hits come within 10 s. By my estimate the larger hull does not change how the mission plays, but the count of hits in `0077` is wrong (**M15**).
- *Is any loss now told wrongly?* None of the four. A ship that dives into the planet at speed is told "Svartklotet drog ned skeppet …". That fits loosely, but it names the right cause. Two minor points are in **M18**.

**D3.** The fixer's tests passed: no shot or bomb is fired, inside the field or beyond its east edge, and in neither order is a capsule pushed home by fire. The brake cannot move a capsule. That leaves the hull, which no lock stops: **D4**.

## New findings

### Defects

**D4. Bärgning: the capsules can be rammed home, for three stars. `0077` says that family is closed.**
- *What:* the ship can push a capsule toward the sick bay by striking it with its hull, and the strike does it no harm at all. A capsule weighs 4 and the ship about 13.3. By `LooseCollisions`, an impact hurts only when its energy (half the reduced mass times the closing speed squared, in thousands) is above `damage.shipThreshold`, 20. That happens only above about 114 e/s of closing speed (computed from those numbers; the strikes I flew, at up to 95 e/s, took nothing off any capsule).
- *Probe:* the pilot flew to the liner, so that the capsules were sent out. For each capsule, nearest the star first, it went to a point 70 e behind it on the star's side, matched its speed, and then flew at it 95 e/s faster than the capsule moved. Then the mission's own script caught each capsule on its way and let it go in the sick bay.
  - **Won at 65.0 s with three stars:** damage 0, fuel 29.7, all three capsule hulls at 100, no shot fired. The pushes ended at 17.4, 24.2 and 37.5 s, each capsule then flying home at 96–106 e/s. The script's own run: 58.7 s, three stars.
  - At 50 e/s faster: won at 87.4 s with two stars.
  - At 70 e/s faster: lost at 46.7 s. `kapsel-1` was gone (out over the field's edge or broken; I did not look at which).
  - In the reverse order (farthest from the star first), at 50, 70 and 95 e/s: lost at 42.6–42.7 s each time. The star's order still rules.
- *Why it matters:* this is D3's family, the capsule sent home without a tow against the star, done with the hull instead of the gun. The addendum says the lock "closes the family" and that "no capsule comes home without being towed" (`0077`, addendum, D3). Neither holds. Question 16 to the customer ("so that no shot can push a capsule home") rests on that premise. Like D3, it asks order and haste, so it is a defect and not an obstacle.
- *Proposal:* the honest fix may be words. Correct `0077` and question 16, and let the customer decide whether nudging capsules home is a fair rescue. I found no data change that closes it without changing the mission. `maxDamage` and `minHull` cannot see a strike that does no damage. Heavier capsules would lower the speed at which a strike hurts, but would make the tow heavier too.

**D5. Slungan: the moon text starts over at each landing. A player tapping the engine never sees it typed out.**
- *What:* `på månen` (trigger `landed` on Månen, repeat, delay 3 s) queues the text `månen` three seconds after every landing. The engine lets a landed ship go (`World.java` 406), and a ship touching ground with the engine off lands again. So every press and release of Up on the moon is a new landing. `MessageBoard.show` types a text shown again from its first letter. The text is 95 characters, which takes 2.4 s to type.
- *Probe:* the pilot landed on the moon at 11.75 s, then pressed the engine outward in taps:
  - 20 frames on, 40 off: 31 landings in 30 s, and the text was told 28 times, once a second from 15.1 s.
  - 30 on, 30 off: also 31 landings, the text told 28 times.
  - 10 on, 80 off: told every 1.5 s.

  Played from the menu with the 20/40 taps for 25 s, the whole text was never on the board (0.00 s). It was begun 26 times and never got past about 40 characters ("Står skeppet på Månen? Där drar den hård…"). The words that matter, "efterbrännaren (komma) lyfter dig", were never shown.
- *By contrast:* with the engine held, or with no key at all, the text stands. In chaos seed 9049 it was told twice in 130 s and stood about 70 s each time (M16).
- *Why it matters:* the text was added (M1, `0077`) for exactly the player who is stuck on the moon. Tapping Up to try to lift is a likely thing for that player to do (estimate). The longer clock (195 s) lengthens the stay on the moon for a player who does not find the afterburner. Computed from a landing at 11.75 s, that is up to 183 s.
- *Proposal:* show the text once per stay. For example, an event that does not repeat, or one held back by a flag that a timer clears. Or let `MessageBoard.show` keep typing when it is given the text it is already showing. That change is in `client-core`, and it helps every repeating text.

**D6. Snålskjuts: a missed sling is not told. The mission runs on to its clock, and the text `runt` promises the lane to a ship that will not reach it.**
- *Probe, a person's likely mistake:* the script's own push south, then the rest of the allowance burnt prograde from a fixed time *t* instead of at the nearest point. I flew 33 times, from *t* = 8 s to 40 s. The script burns at 25.6 s and passes nearest the giant at 25.8 s.
  - **Won: 15 times**, for *t* from 16 to 30 s, at 33.8–55.9 s.
  - **Struck the giant: 6 times** (*t* 10, 12, 13, 15, 34, 35 s), lost at 44.8–80.7 s. That ends the mission, since it has one life.
  - **Lost on the clock: 12 times** (*t* 8, 9, 11, 14, 31–33, 36–40 s), at 90.0 s, with 2.40 of the 2.5 burnt.
  - In three of those twelve the ship crossed the lane, at 397, 412 and 437 e/s, under the 450 asked. Nothing was told when it did.
  - In nine of the twelve, the text `runt` ("Runt Jätten! Nu bär farten ända till fyrleden.") was told, and the ship then never reached the lane at 450.
- *The meter does not show it either:* the display writes the tank in whole numbers (`Texts.number(fuel, 0)`, `%.0f`). A tank of 97.6 reads 98, which is just what the briefing allows ("mätaren får inte visa under 98"). From 98 the player cannot tell whether 0.9 is left or nothing.
- *The chaos run's six seeds are the same state (task 4):* 5001, 5009, 5019, 5020, 5031 and 5039, followed with the run's own rule. The 5 s of chaos burnt 1.25 to 2.0 of the 2.5. The script then burnt to 2.40, and the ship drifted to 90 s, never in the lane at 450 (5001 crossed it at 441 e/s, 5020 at about 310). From the hand-over in 5001, 5009 and 5019, I tried 204 burns of what was left: 17 start times from 0 to 40 s after the hand-over, times 12 headings from prograde. They won 1, 0 and 0 times. So these are not only the script's failures: after the chaos the mission can hardly be won, and it is not lost until the clock.
- *Why it matters:* this is round 2's D1 family, a state that is easy to reach and that nothing on the board names. Snålskjuts is the third mission of the campaign. A tester who burns at the wrong moment waits up to about 80 s (by the measurements above), or ends it by burning more (the fuel goal fails at once), or by `Börja om uppdraget`. It is not a lock. **This corrects round 2**, where I wrote "Dead wait left: none found" for Snålskjuts. The playtest protocol line 464 says "One life: every failure ends the try". As measured here, a mistimed burn does not end the try. The same line, and T24, ask the right question: does the tester know the try is lost?
- *Proposal:* make `runt` promise nothing it cannot keep. For example: "Runt Jätten! Har du bränt resten nära den bär farten till fyrleden." Add a text that says a try is lost once the allowance is spent and the lane cannot be reached, if the triggers can express that (I did not check). At least, say in the briefing or a text that `Börja om uppdraget` is the way to a new try. Correct the protocol's "every failure ends the try" before the playtest.

### Notes

- **M15. The turret's hull of 90 is six hits, not nine.**
  - Measured on the script: each hit took 15 points. The cannon's 10, plus its impact share: 0.0005 × ½ × 0.05 × *v*², which is about 5 at 630 e/s.
  - So hull 60 was four hits, and 90 is six.
  - `0077` (N15: "the turret wants nine hits where it wanted six") and question 17 ("takes nine hits") should say six and four.
  - The margin against wrecks, which is the reason for the change, is not affected.
- **M16. Slungan at 195 s, and the moon text's other cases.**
  - *Dead waits at 195 s:* the moon is the only one I found. Fuel does not run out, and a ship in flight can always wait for the next pass.
  - *The script on the moon, chaos seed 9049:* the script, which never uses the afterburner, sat on the moon's ground for 130 s with its engine on (7 839 frames, landed in 2 of them). The text was told at 120.4 and 190.4 s, each time it let go and landed. That is the script's failure, but it is also the wait the text is for.
  - *The text after a quick lift-off:* the text is also shown to a ship that is no longer on the moon. Flown: landed at 11.75 s, off the ground on the afterburner at 11.77 s, told "Står skeppet på Månen?" at 14.74 s, by then well away. The question form makes that harmless.
  - *Chaos seed 9013:* the script stood at the start from 75 s to the clock with the ship free and the tank full. A script failure, not a state of the mission.
- **M17. The other chaos seeds (task 4).**
  - *Krökta skott, 5013, 9000 and 9019:* the ship stood at (1 650, 2 000) and fired 121–147 shots without a hit. In all three, stones that the harness throws in were lying on the planet's ground, 158 e from its middle. Some lay on the north-east side, where the bent shots pass: at bearings 43° (5013), 69° (9000) and 75° (9019). I read their positions; I did not trace the shots. Stones are the harness's own; the shipped level has none. So these are not states of the mission.
  - *Krökta skott's long run:* 20 runs lost on the clock, as before the hull went to 90 (`0077`'s first table: also 20). The larger hull changed nothing there.
  - *Tjuven 5010 and 5025:* the script crept at 3–4 e/s for 115 s with 57 fuel and three lives, as round 2 read it.
  - *Tjuven 9045, 9063 and 9083:* lost on the clock with an empty tank and three lives: the chaos's random afterburner, pressed out of earshot. I did not look further. For a person it needs about ten bursts unheard (estimate: unlikely, as in round 2).
- **M18. Krökta skott, small points.**
  - The third loss ends the mission at once, and the results' summary ("Tornet står kvar. Stanna i skuggan …") names no cause. The first two losses were told by cause, so this is minor.
  - `tips` comes at a fixed 40 s. A ship lost just before then has its loss text replaced after about 2 s (computed from the events, not flown).
- **M19. The texts.**
  - Every text of the eleven missions is 125 characters or fewer; the longest is the tutorial's step 5, at 125.
  - No event names a missing text, flag or zone, and every text is shown by some event (my script).
  - The changed texts read true to what the missions now do: Rivningen's briefing, `igen` and summary; Bärgning's briefing and `ute`; Krökta skott's briefing, `störd`, `ytan`, `bränd` and `nedfallen`; Kometen's `borta`, `igen`, `hettan`, `glöden` and `förlorat`; Samlaren's briefing and summary; Budet's `vajern`; Bogseringen's `start`; the tutorial's step 5; Snålskjuts' goal.
  - The Glödens hetta zone (corners 440 e from the star's middle) contains the heat's reach (420 e from the middle, `Bodies.heatAt`), so a ship burnt there is told `glöden`.
  - The tutorial's "svaga ring" is drawn: the display draws each body's reach as a faint outline (`SceneBuilder` 223).
  - Budet's `vajern` comes when the ship enters the quay zone, 250 e from where it starts, after `start` has been typed (57 characters in 1.4 s).
  - Bärgning's `ute` no longer says "till lasarettet"; the goal line says it.
  - Exception: Snålskjuts' `runt`, which was not changed (D6).

## Probe recipes

All on the shipped data at `ebfb09e`: one frame is two steps, and the pilot works `Flight`'s keys. "Script" means the mission's own pilot in `MissionScripts`. "Chaos" means `ShippedMissionChaosTest.play`'s rule, copied.

| Probe | Mission | Rule | Result |
|---|---|---|---|
| R1 | Rivningen | Nose north, `thrust()` and `afterburner()` for 20 s, then the script; and the same to the clock | 39 bursts, tank 100.00, burnt 0.00; won 52.9 s, 2 stars. To the clock: tank 100 |
| R2 | Rivningen | The script until the guard turret falls; then still at the script's line to `tunna-1`, plus 1 800 e; nose in, engine (and `afterburner()`) to *v* = 0, 150, 250, 350, 450; bomb when `0.75 · (muzzle + speed) · life` reaches the wall; then `flyTo` the start, as the script flees | The D1 table |
| B1 | Bärgning | To the liner; for each capsule (nearest the star first, or reversed), a point 70 e behind it on the star's side, `meet` its velocity, then `steer` at it 50 / 70 / 95 e/s faster; then the script | D4 |
| K1 | Krökta skott | From the menu; the fixer's three pilots (close defence, ground, turret fire) and a dive at 400 e/s; board read every frame, three lives | D2 |
| K2 | Krökta skott | The script after 0, 30, 60, 80 s of no key; the turret's hull logged | D2, M15 |
| S1 | Slungan | `land` on the moon, then the engine outward in taps of 20/40, 30/30 and 10/80 frames for 30 s; landings and texts counted | D5 |
| S2 | Slungan | From the menu: landed, taps of 20/40 for 25 s; the board read every frame | D5 |
| S3 | Slungan | `land`, then at once `thrust()` and `afterburner()` outward | M16 |
| N1 | Snålskjuts | The script's push, then the rest burnt prograde from *t* = 8 … 40 s by 1 s, until 2.4 is burnt; lane entry and texts logged | D6 |
| N2 | Snålskjuts | Chaos seeds 5001, 5009, 5019, 5020, 5031, 5039 for 5 s, then the script, the state every 10 s; and for 5001, 5009, 5019, from the hand-over, no key until 0 … 40 s by 2.5, then the rest burnt along prograde + 0 … 330° by 30 | D6 |
| C1 | chaos | Krökta skott 5013 (5 s), 9000, 9019 (60 s); Tjuven 5010, 5025 (5 s), 9045 (60 s); Slungan 9013, 9049 (60 s); Rivningen 9005 (60 s): the state every 15 s; Krökta skott's loose things near the planet 15 s after the hand-over | M16, M17 |
