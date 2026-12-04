# W7: level and mission review, round 2 (the tutorial and the campaign of ten, after `0077` and `0078`)

Reviewed: commit `0559eb2` (tip of `w7`), 2026-12-04, in a worktree of its own. Reviewer: the level and mission critic. Round 1 is `docs/waves/W7/banor.md`. Nothing but this report was written; the probes were temporary test classes beside the mission tests, removed again (`git status --short` shows only this file).

## Verdict

**The missions may go to the customer's playtest as they stand. No obstacle remains by my probes: each of the five shortcuts of round 1 is closed, and attacking the fixes opened no new way to win a mission without its idea.** No mission locks: every one ends, and I found no state that can be neither won nor lost. Three new defects should be mended in the wave or told to the tester (Rivningen's tank of ten bursts, Krökta skott's close defence that is never explained, Bärgning's capsules shot home). Dead waits remain in three missions and are listed.

| Grade | Count |
|---|---|
| Obstacle | 0 new; H1–H5 closed |
| Defect | 3 new (D1–D3); of B1–B10: seven closed, three partly closed (B1, B7, B9) |
| Note | 14 new (M1–M14) |

## What was run, what was read, what only a person can judge

**Run, in the worktree:**

- `./gradlew :client-core:slowTest`: passed in 3 min 39 s; its report `client-core/build/chaos/uppdrag.md` is, number for number, the table in `0077`.
- `./gradlew :client-core:test` for the eleven mission classes, `ShippedMissionsTest`, `ShippedMissionChaosTest`, `ShippedLevelsTest`, `MissionMenusTest`, `StarLimitsTest`, `SetupFitTest`, `CampaignGameTest`: 93 tests in 18 classes, all passed. `ShippedMissionsTest.everyShippedMissionOpensInTheEditorWithoutAProblemAndIsSavedBackAsItsFiles` is the editor's check of every level and mission.
- **Twenty-nine probes of my own** (about 2 600 flights), each a `MissionRun.Match` on the shipped data flown with player 1's keys through the game's mapper (`Flight`); the menu probes through `GameSessionTest.Game`. Where a probe changed a mission (Tjuven's equipment and fuel), it did so in a copy of the files in memory, as `ShippedMissionChaosTest` plants its fault. Recipes and numbers are in the last section.
- A map of where Tjuven's guards hear an engine, worked out by me from the level file with the rule of `Mission.java` 795–826 (a script outside the repository), and then checked at four places by flight.

**Read, not run:** `0077`, `0078` (headings and decisions), the eleven mission files and their levels, the campaign file; `Mission.java` (goals, `seen`, `move`, `isLost`), `Combat.java` (fire and the no-fire zone), `Abilities.java`, `SpeedLimits.java`, `Zones.java`, `Edges.java`, `Resets.java`, `Turrets.java` (aim), `Explosions.java`, `Feats.java` (the lap); `LevelMarks.java` and `MessageBoard.java` in `client-core`; the scripts `Glide`, `Sling`, `MissionScripts`; the fixer's shortcut tests. `0073`'s addendum "after the mission review" is there (line 189); I did not read it through.

**Not done:** nothing was flown under Klassisk (it can no longer be chosen for a mission). The eleven older levels were not flown. Round 1's probes I, N, Q, S and T (the windows of Snålskjuts, Kometen and Krökta skott, the sling's corridor, coarse hands) were not flown again. No image was rendered or looked at.

**Only a person can judge:** whether a beginner makes the tutorial; whether the missions are fun and fair; every estimate below of how hard something is by hand (each is marked as an estimate); whether the new outlines and crosses on the screen are understood; whether the texts are read in time; sound.

## The round 1 findings

| Finding | State | My evidence |
|---|---|---|
| **H1** Snålskjuts by recoil | **Closed** | Round 1's two flights again: 0 shots; 376 e/s at the lane and lost at 34.8 s (was 468 e/s, won at 13.3 s); with no fuel, lost at 17.9 s on the giant (was won at 57.8 s). Fire and bomb keys held through five more flights: 0 shots, the farthest beyond a soft edge 242 e of the zone's 1 200 |
| **H2** Tjuven by shooting the guards | **Closed** | Round 1's flight again: 0 shots, lost at 18.1 s in the west guard's sight. The afterburner's key in a glide: lost that instant. No pocket east of the wall where an engine is unheard (worked out, 0 of 11 000 points) |
| **H3** Bärgning's capsules never fall | **Closed**; the variant the fixer left open is flown: **D3** | A capsule shot out of the liner's zone from outside: `ute kapsel-1` fired when it left (57.1 s), all three fell, the first was in the star 36 s later |
| **H4** Krökta skott by ramming | **Closed** | Round 1's 44 runs again: 0 won (was 9), the turret's hull at the least 38 of 60. 74 more suicide runs aimed for shrapnel and for the turret's own fire: the turret never under 37 |
| **H5** Slungan by a bomb | **Closed** | No bombs on board (and none in the tutorial). Afterburner all the way, and afterburner then recoil, with the moon 1 023 e away at the nearest: 457, 476 and 470 e/s at the gate for the 540 asked |
| **B1** stranded and dry ships | **Partly closed** | Stranded: closed (Krökta skott: lost 1.5 to 3.2 s after it was let go, from three heights). Dry and held: three waits left, **M1** |
| **B2** Samlaren won by a lost ship | **Closed** | Round 1's flight again: lost at 28.2 s by `lasten förlorad` (was won at 30.2 s); with two crystals: lost at 18.0 s |
| **B3** Rivningen's hollow goal | **Closed** | Staying: lost. The window measured: **M5** |
| **B4** Budet round the pull | **Closed** for the ship; the box can still be thrown round: **M6** | Round 1's two ways again: the ship lost in the belt 230 e in, three times; mission lost |
| **B5** Bogseringen's pull | **Closed** | Hooked at 14.9 s, 1 685 e out: 8.27 e/s², the most in tow 9.74 (was 2.27 and 2.49). What it costs: **M7** |
| **B6** the tutorial's lap hint | **Closed** | Two pilots of mine that do what the words say: 18 of 18 and 48 of 48 laps. A third, which keeps its distance, 0 of 36: **M8** |
| **B7** keys | **Partly closed** | **M9** |
| **B8** the order | **Closed** | The campaign file read; the setup flown at four stages of progress: each branch shut until its own opener is won, and told so |
| **B9** the third star's timing; what the chaos run proves | **Partly closed** | Slungan: closed (the run for the first pass leaves the start at 36.5 s, not 10 s). The chaos run counts honestly now, and still hides script failures as "lost: clock": **M12** |
| **B10** Klassisk | **Closed** | The row `Regler` reads `Modern`, is dimmed, and Down passes it by (flown: the rows Down selects are Uppdrag, Svårighetsgrad, Spelare 1, Starta, Läge) |

**Round 1's notes.** Closed: N8 (addendum), N9 (the nose starts south), N10 (Svartklotet; `resource`), N11 (`Resets.clear` now asks for bodies, where they are and where they will be: read). Updated here: N2 (M4), N7 (M12). **Still open, for the gate report: N1** (Kometen lands from half the comet's speed), **N3** (Krökta skott's aim 0.65° wide; not measured again, and the turret and planet stand where they stood), **N4, N5** (not flown again), **N6** (the star limits, now changed, to be set from the playtest), **N12** (the older levels not flown).

## A row per mission

"Person" is my estimate from measured windows, not a playtest.

| # | Mission | Shortcut of round 1 | New way round found? | Dead wait left | Person (estimate) | Verdict |
|---|---|---|---|---|---|---|
| 0 | Övningen | – (H5's family closed) | No: recoil from the hall gives 478–480 e/s at the zone's edge and 498–499 at the gate, as the engine alone | None; no clock, and nothing holds a ship | Step 5 now works by its words; watch M8 | **Ready** |
| 1 | Slungan | Closed | No | On the moon without the afterburner: 113 s shown | Fair; exactly two passes inside the clock (M2) | **Ready** |
| 2 | Snålskjuts | Closed | No | None found: every failure I flew ended on the giant or by the fuel goal within 46 s | Fair | **Ready** |
| 3 | Budet | Closed for the ship | A throw of the box: harder, two stars (M6) | None | Easy to fair | **Ready** |
| 4 | Bogseringen | – | No | None | Fair; the optional goal needs the hook by about 20 s (M7) | **Ready** |
| 5 | Kometen | – | Not looked for again | None | Fair (N1) | **Ready** |
| 6 | Bärgning | Closed | Capsules shot home: three stars, 12 s slower than the script (**D3**) | None | Fair to hard | **Ready, with D3** |
| 7 | Samlaren | Closed | No | None | Hard, and strict: one crystal on board and a ship lost ends it | **Ready** |
| 8 | Rivningen | Closed | No | Dry after ten bursts: 105 s shown (**D1**); no bombs on the last life | Fair; one reaction of at most 1.5 s decides it (M5) | **Ready, with D1** |
| 9 | Krökta skott | Closed | No; a bomb bent past the rim is the mission's own idea | None | Very hard (N3); 120 s is short for finding the aim | **Ready, with D2** |
| 10 | Tjuven | Closed | No | A glide that misses and rests where engines are heard | Hardest: 25 of 915 nose-and-burn pairs glide in | **Ready** |

## New findings

### Defects

**D1. Rivningen's tank is ten bursts of the afterburner, and nothing says so.**
- *What:* a burst draws 20 units a second for half a second (`data/tuning.json`), the tank is 100, the level's fuel is `plenty`.
- *Probe:* the afterburner's key pressed anew from the start: the tank empty at 5.0 s after 10 presses, and the ship adrift to the clock at 110.0 s. In my flight from the wave with the key pressed anew to the end, the tank was empty too (fuel burnt 100.00).
- *Why it matters:* the mission before it on this key, Slungan, says "Bränslet tar inte slut här", and Rivningen's briefing tells the player to "dra på efterbrännaren" without a word of the cost. A beginner who uses it to get to the bunker, 3 100 e away, has a dead engine before the first bomb. The chaos run shows the same state (38 of 46 runs handed over dry). `Börja om uppdraget` is the way out, for a player who has understood that the engine is dead.
- *Proposal:* with data only, one of: a sentence in the briefing and in `start` ("efterbrännaren tömmer tanken på tio stötar: spara den till flykten"); or `"fuel" : "unlimited"` in `levels/depan.json`, with the third star's fuel limit dropped as in Slungan. That the script flew differently with endless fuel is no reason to keep the trap: see M4 for what such a script failure is worth.
- *To the fixer's question* (is `Börja om uppdraget` the answer?): for the playtest, yes, as an exit. As the design, no for Rivningen, where the dry state is easy to reach and untold. For Tjuven, yes: its briefing warns off the key, and I see no likely way to an empty tank there.

**D2. Krökta skott's close defence takes a ship without the player ever being told what did it.**
- *What:* the zone `närförsvaret` does 3 000 points a second; the briefing does not name it; its text is shown when a ship comes into it, and the text `igen` when the ship is lost. The board shows one text and a new one takes its place at once (`MessageBoard.show`, read).
- *Probe:* over the rim and at the turret: the events' texts at `närförsvar` 3.492 s, `igen` 3.533 s. The explanation stands for 0.04 s, and what the player reads is "Håll dig i skuggan, där tornet inte ser dig."
- *The same for the planet's ground:* a ship let go west of Svartklotet gets `störd` ("Här ser tornet dig ... Tillbaka in i skuggan väster om Svartklotet!") at 7.4 s, while it falls in that shadow, and `igen` at 8.15 s. Neither says that the ground takes a ship. Tjuven's and Snålskjuts' briefings do not say it of their planets either; there it cannot be met gently (M1).
- *Why it matters:* task 4 asks whether the new zones tell the player what they are. This one does not, at the one moment it matters, and the ember outline has no name on the screen or the map (`LevelMarks.addZone`, read: an outline, and a cross for no fire; no label).
- *Proposal:* name the close defence in the briefing ("närförsvaret bränner ned den som flyger dit"), and let `igen` not follow a death in the zone (a flag set by `i närförsvaret` and a condition on `igen`), or make `igen`'s words fit all three deaths.

**D3. Bärgning is won, with three stars, by shooting the capsules home.**
- *What:* a shot pushes a capsule by 7.5 e/s and takes 3 of its 100 points; the required goal has no limit on damage. This is the variant `0077` lists as "not flown, and plausible".
- *Probe:* to the liner (`ute` at 7.3 s); then, for each capsule, nearest the star first, to a stand 130 e beyond it as seen from the sick bay and single aimed shots until it goes homeward at a speed; then the mission's own script, which hooks each on its way and lets it go in the sick bay. Homeward at 70 e/s: **won at 70.9 s with three stars**, 32 shots, the capsules' hulls 53, 53 and 58, the pushes done at 18.3, 26.9 and 38.9 s, no capsule deeper than 2 199 e (they start at 2 250). At 45 e/s: won at 85.3 s with two stars. At 25 e/s: lost at 34.7 s, the first capsule gone (broken; I did not find by what).
- *What it is and is not:* it is not faster than the mission's way (the script: 58.7 s) and it fails the optional goal. The star's order still ruled my flight: I pushed nearest first; the other order was not flown. But from 39 s on the star does nothing, and no capsule is ever towed against a pull. I grade it a defect and no obstacle: order and haste, the mission's idea, are still asked.
- *Also measured:* in the scripted run the star is hardly felt either. The capsules are hooked at 13.6, 30.2 and 49.7 s, having fallen 34, 85 and 52 e from where they started; the pull there is under 3 e/s².
- *Proposal:* one of: a no-fire zone over the star's pull, as three levels now have; the required goal with a limit on damage (`maxDamage`, as Budet's has); or leave it and say so.

### Notes

- **M1. The dead waits that are left** (B1's rest).
  - *Slungan, on the moon:* landed at 11.8 s; with no key, and with the engine alone held outward (never 0.1 e off the ground), the ship stood to the clock at 125.0 s. With the afterburner pressed anew it was out of the moon's range 2.7 s later. Told in the briefing, not in play.
  - *Rivningen, dry:* D1. *Rivningen, no bombs on the last life:* the fixer's test shows the clock ends it; nothing tells the player that a lost ship brings three new bombs.
  - *Tjuven:* a glide that misses and comes to rest where engines are heard can only wait, lose by the engine's key, or start again. That is the mission's own rule, and `Försök igen` is one key away.
  - *Not reachable by flight within the rules:* a ship at rest on Smygklotet or Jätten. A glide from where the engine may burn strikes Smygklotet at about 500 e/s (flown: destroyed on impact, came back); the fall from Snålskjuts' start strikes Jätten and ends the mission at 17.9 s (flown), and braking against it breaks the fuel goal (flown: 2.5 units in 2.5 s). The two ground zones are belt and braces.
- **M2. The clocks** (estimates, from the scripted times and the cycles measured).
  - *Slungan* is the one that stands out: the script leaves the start at 36.5 s and wins at 45.8 s; a script held back 38 s or more takes the second pass and wins at 115.8 s with two stars, 4.2 s under the two-star limit and 9.2 s under the clock. A third pass would be at about 186 s. One mistake is allowed, a second is the clock. For the first mission after the tutorial I would give it the third pass (a clock of 195 s); endless fuel means no wait there is dead.
  - *Krökta skott:* 120 s to find an aim 0.65° wide by watching shots, where round 1 had 180 s; short for a first try, by my estimate.
  - *The others:* the clock is not what binds. Bogseringen's wreck strikes every 24.5 s (flown: 24.5, 49.0, 73.6, 98.1, 122.6) and a script held back 30 s still wins at 68.6 s of 130. Bärgning is bound by the star (the first capsule in 36 s). Kometen has two more laps of the comet. Budet has time for two tries at half the script's pace. Rivningen's bomb falls at 26 s of 110.
- **M3. The third star of Slungan** is fair now: it still asks for the first pass, but the player has 36 s to read and get into place.
- **M4. Tjuven is not fragile; its script is.**
  - *The mission's window, by real flights:* from the start at rest, the nose 0–60° from east a degree apart and the burn 0.90–1.60 s in steps of 0.05 s: **25 of 915 pairs glide in** (round 1 predicted 14), in a band from 28°/1.35 s to 35°/1.00 s.
  - *With the brake in the afterburner's place* (mass 13.30 for 13.50): 26 of 915, the same band; **and the shipped script won, at 26.4 s with three stars.** I could not reproduce `0077`'s statement for this change.
  - *With fuel that does not run out:* the same 25 pairs of the 144 flown there; the script lost on the clock. With both changes: 26 pairs; the script won at 32.8 s.
  - *So:* the glide is the same whatever the ship carries (gravity does not ask the mass); the script is a search that small differences tip over. No change should be kept out of a mission because its script failed.
  - *But do not give Tjuven the brake as the simulation stands:* the guards hear `thrust` and `burst` only (`Mission.java` 800). Flown in the copy: the brake held in a glide from 323 e/s to rest, 1 340–1 610 e from the west guard, whose hearing is 1 800, and `ohörd` stayed pending. A silent brake would trim the glide's speed, which is what the window is narrow in.
- **M5. Rivningen's flight from the wave, measured.** The bomb is let go 821 e from the reactor, which goes 2.32 s later. Turning away after a wait:

  | Wait before turning | Engine alone | With the afterburner |
  |---|---|---|
  | 0 s | won, no damage, three stars | won, no damage |
  | 0.5 s | won, 8 damage | won, no damage |
  | 1.0 s | won, 90 damage, one star | won, 6 damage |
  | 1.5 s | won, 143 damage (of 150) | won, 82 damage |
  | 2.0 s and more, or staying | lost | lost |

  - A pilot who turns at once does not need the afterburner (`0077` says the script took 69 damage on the engine; mine took none). One who is a second late needs it.
  - *By hand (estimate):* fair, once known; unforgiving the first time, since the one text in play that says "vänd direkt" (`tornet`) is shown only to a player who shot the turret, and `vågen` comes when the reactor goes, too late. The briefing says it. A lost try costs the 26 s of the way back.
  - *A corner not shown:* a ship lost just before the reactor goes is not in play when the flag is set, and by `Mission.java` 536 the goal still counts it. I tried to fly it (bombing under the turret's fire) and my pilot was shot down before it bombed, in 24 runs of 24.
- **M6. Budet: the box can be thrown round, outside the pull.** Hooked as the script hooks, towed north to y 3 250, let go eastward at 160 e/s before the belt; the ship through the gap between belt and planet, and the box caught east of the belt: **won at 50.0 s with two stars**, no damage, fuel 21.4, the most pull on the box 2.85 e/s² (the script's own way: 29.0). Zones hurt ships only, so the belt lets the box through. It is harder than the mission's way, cannot earn the third star (fuel 9), and five of my six clean-route flights failed. No more than a note.
- **M7. Bogseringen's first fall is shorter.** The wreck strikes at 24.5 s (36 s before). The script hooks at 14.9 s; held back 4 s it hooks at 18.7 s and wins with three stars; held back 8 s it hooks at 22.9 s, 710 e out, and the wreck strikes all the same (the optional goal lost, 44 damage). So the optional goal asks for the hook by about 20 s. By my estimate few will have it on a first play; the required goal has four more falls.
- **M8. The tutorial's lap counts only inside Klotet's range, and the step does not say so.** The lap is a whole turn within 1 300 e while flying (`Feats.java` 139, read); the step's checkpoint is 1 420 e out. My pilot that keeps the planet abeam from where it stands stayed mostly outside the range for 240 s (nearest 960–1 400 e, farthest 3 000–6 500 e) and made 0 laps of 36. The two that fly in first made every lap (N in 37–54 s). Every flight of N came down to the ground on the way (nearest 226 e, which is 220 + 6), and the flights of Q that I read knocked against it 3 and 4 times; no damage, and no landing in any. For the human check: watch for a tester who circles wide.
- **M9. Keys (B7), where they stand.**
  - *Named now:* the tutorial's steps 1–3 (arrows, full stop, Up, comma, Down), and its briefing (those, N for the map, the line from the ship). Minus and comma in Rivningen's briefing and three of its texts. Comma as afterburner in Slungan, Rivningen and Tjuven; as brake in six briefings. N in Slungan, Snålskjuts, Tjuven and Kometen. Enter in the four tether missions' briefings.
  - *Still told once only:* the tether's key, in briefings, and the tutorial does not teach the tether. The pause menu has no briefing (flown: `Fortsätt`, `Börja om uppdraget`, `Avbryt matchen`, and no lines), and `Börja om uppdraget` starts at once without it (flown: the mission's clock at 0.02 s). A player who forgot Enter must leave the mission to read it.
  - *Never told in a mission:* that Esc pauses, and so that a mission can be started again.
- **M10. What the new zones show and say.**
  - *On the screen:* an outline in ember for a zone that damages, in light with a cross at its middle for one that forbids fire; no name, in play or on the map (read). The crosses of the three whole-level zones stand in open space: near (6 200, 5 800) on Jätten, (2 100, 1 575) on Spärren, (8 250, 2 600) on Övningsfältet, between the two bodies and 1 400 e from the sling step's checkpoint. Whether a player takes a cross for a place to fly to is for a person, and for the image review.
  - *In words:* Budet's belts are told in the briefing and by a text that stands (flown: the ship lives 1.5 s in the belt). Snålskjuts', Tjuven's and the tutorial's locked weapons are told in the briefings. Krökta skott's close defence: D2. The three grounds: nowhere.
- **M11. The changed texts.** Every text is 124 characters or fewer (counted, all eleven files); no event names a text, goal, zone or object that is missing, and no text is never shown (checked by a script of mine). True to what the missions now do, with these reservations:
  - Tjuven: "Rör du gasen innanför hörhållet är uppdraget förlorat" is truer than the world. The zone is drawn wider than the guards hear: a wall or the planet hides an engine (flown: the engine burnt 1.5 s unheard at (2 011, 1 172), inside the zone, and at (2 581, 615), 1 300 e from the south guard behind the wall; heard at (2 599, 1 288)). On the safe side, and no way in: every point east of the wall is heard by some guard.
  - Snålskjuts: "mätaren får inte visa under 98" for a limit of 2.5 of 100; how the display rounds I did not see.
  - Samlaren: the rule is in the briefing and in `slukad`, which is shown after an empty ship is lost. When the mission ends by it, the summary does not name it, and the display then shows lives left. My estimate: fair, strict, and the customer's question 6.
  - Krökta skott: D2.
- **M12. The chaos run: what it shows now, and what it still cannot see.**
  - *It shows:* the counts of `0077`, reproduced. Wins are the script's only when the mission was still going on.
  - *Its "lost: clock" after the short push are script failures, not states of the missions.* I played the 40 short seeds again for four missions and looked at each loss:
    - Kometen, seed 5003: the ship was set down on the station; `Flight.land` answers "landed" for a ship landed anywhere, so the script waited 175 s with a full tank and nothing holding it.
    - Budet, seeds 5009 and 5032: the script hung over the drop and waited for the box to slow under 40 e/s; in open space it swings round the ship at 42–52 e/s for good. A person lets go. (In the seven "cargo" losses, seeds 5002, 5005, 5012, 5014, 5022, 5029, 5039, the box broke, before the script had it or in its tow; I did not look into which.)
    - Krökta skott, seed 5013: a stone of the harness lay on the planet's rim in the shots' way; the script fired 121 shots along the same line.
    - Tjuven, twelve seeds (5010, 5012, 5019, 5020, 5021, 5025, 5027, 5030, 5031, 5032, 5034, 5038): the script crept at 5 e/s or less toward a new start, or stood, for 115 s.
  - In each the ship had fuel and lives and the goals were pending: no lock. But the report gives no seed for a loss, so nobody is led to look. *Proposal:* write the seeds of every "lost: clock" beside the count.
  - *It still cannot see:* a mission without its idea (D3, M6); a dry or held ship that the clock will end (it counts the dry ones and fails neither); a text that never stands (D2); a state that needs a sequence (a capsule shot before the ship arrives; a ship lost just before the reactor goes); and, as the fixer says, a stranded ship, since random flight does not set one down.
- **M13. The two holes of the same family.**
  - *The reactor's wave and the guard turret:* closed as described, by the fixer's test, which I ran and which passes. I flew no probe of my own for it.
  - *The turret and its own mast:* closed as described (no ship can stand beyond the mast), and I add what the proof leaves out. The turret aims where a ship will be and asks for a free line to that point only (`Turrets.java` 190–216), and a wreck throws its ten pieces on at fixed headings (`Explosions.java` 129–136). In the 58 runs of A3 and A4, ships lost near the turret, the mast kept all 30 points in 39, lost some in 19, stood at 3, 5, 5, 6 and 6 at the worst, and was never destroyed; I did not separate the turret's shots from the shrapnel. It costs every life, so it wins nothing.
  - *Bombs:* a bomb let go in the shadow at speed, bent past the rim, destroyed the mast in 3 of 16 runs and took at most 23 points off the turret together with three wrecks. It is bent by the planet as a shot is: the mission's idea, not a way round it.
- **M14. The branches (B8), as the game shows them.** With Budet not won: "5. Bogseringen låst: vinn först Budet" and "9. Rivningen låst: vinn först Budet", the start row "låst" and dimmed. Budet opens 5 and 9; Rivningen opens 10 and nothing of the other branch; Bogseringen opens 6. The list is numbered 1 to 11 in one column, so the branches are told by the lock lines and the campaign's description, not by the picture. **Does each branch rise (estimate)?** The tether's: yes, gently (Bogseringen, Kometen, Bärgning, Samlaren). The weapons': yes, steeply: Rivningen is fair, Krökta skott very hard, Tjuven a window of 25 in 915. The step from Rivningen to Krökta skott is the largest in the campaign; the other branch now gives a player somewhere else to go.

## The questions asked, in short

1. **Each obstacle: closed, and did closing it open another?** All five closed; nothing opened. What I attacked, beyond the table above:
   - *No-fire zones.* They stop the cannon and the bomb only (`Combat.fire`, read). The brake works in one (flown in Snålskjuts: braking seen, and its fuel counted); the afterburner works in one (flown in Tjuven: heard); the tether is not asked (read). A lost ship comes back inside each zone. Tjuven's zone is the field exactly, and the edge is a wall. Nothing fired outside can do the work: the tutorial and Slungan carry no bomb, and in the two whole-level zones there is no outside.
   - *The tutorial's sling.* The script's sling with fire and bomb keys held: 0 shots in the step, won. Recoil gathered in the hall: 478–480 e/s at x 3 880, then the engine along a lane 1 100 e beside Järnklotet: 498–499 e/s at the gate's line, not through; the engine alone on the same lane: 500 as shown, not through either.
   - *Krökta skott's turret:* by wrecks, at most 23 of 60; by a bomb, only bent; no cargo or loose thing is in the level and the mast is anchored (read); the brake does nothing to it.
   - *Bärgning's flag:* D3.
   - *Slungan:* by afterburner, by recoil after it, by waiting (the fixer's test): no.
2. **The two holes:** M13.
3. **The defects:** the table; M1 (B1, B9), M11 (B2), M5 (B3), M6 (B4), M7 (B5), M8 (B6), M9 (B7), M14 (B8).
4. **New things:** the clocks M2; the zones M10 and D2; the texts M11; Tjuven's fragility M4.
5. **Locks and dead states:** no lock found in any of the eleven; the waits M1; the chaos run M12.
6. **Round 1's notes still open:** N1, N3, N4, N5, N6, N12.

## Probe recipes

All on the shipped data at `0559eb2`, one frame = two steps, pilot = `Flight`'s keys, a mission's clock unless said. "Script" is the mission's own in `MissionScripts`.

| Probe | Mission | Rule | Result |
|---|---|---|---|
| A2 | Krökta skott | `steer` to (2 400, 1 500 ± h), h = 165…215 by 5, then at the turret, asking 450 and 600 e/s; three lives | 0 of 44 won; turret ≥ 38 |
| A3 | Krökta skott | to a point 950 e from the turret on a bearing 26…46° by 2 off the west axis, both sides; then at the turret asking 900 e/s | 22 runs; turret ≥ 37; mast ≥ 3 |
| A4 | Krökta skott | by (x, 2 450), x = 2 300…2 800, then at a point 100, 140 or 165 e from the turret on the mast's line, 600 and 900 e/s | 36 runs; mast 30 in 31, 11–18 in 5 |
| A5 | Krökta skott | a run of 1 150 e in the shadow toward a point 60–240 e beside the turret, nose forward or turned back; a bomb when `predictPath` puts its burst within 90 e of the turret | 16 runs; bombs in 7; mast destroyed in 3; turret ≥ 37 |
| H2 | Krökta skott | `flyTo` (2 085 / 2 000 / 1 900, 1 500), stop, no keys | lost to the ground zone at 8.2, 7.8, 8.2 s; a life each |
| B2 | Snålskjuts | round 1's B, twice; the script with fire and bomb held; 2.3 units along 180°, −90°, 90°, 135° with keys held; no key; the brake from 3 s | 0 shots in all; the numbers above |
| C2 | Slungan | `flyTo` (gate + 600) asking 5 000 e/s with `afterburner()`; the same and, from x 3 550 or 4 300, the nose against the flight and fire | 457, 476, 470 e/s |
| C3 | Slungan | the script after 0…80 s of no keys | 45.8 s, three stars, up to 34 s; 115.8 s, two stars, from 38 s |
| P2 | Slungan | `land` on the moon; no key / thrust outward / thrust and `afterburner()` | to the clock; to the clock; out in 2.7 s |
| D2 | Tjuven | round 1's D; a glide from (250, 2 200) and the equipment's key from x 1 100; `flyTo` (2 000, 1 150), (2 600, 600), (2 660, 1 000…1 700) with thrust held; a glide along y 1 880 | above |
| O2 | Tjuven | at the start: nose to 0…60° (`turnFine`), thrust for 0.90…1.60 s, then no key, 45 s; shipped, and three changed copies | 25 / 26 of 915; 25 / 26 of 144 |
| E2 | Bärgning | round to (2 150, 1 187), 30 shots west at a third of a second, then no key | `ute kapsel-1` 57.1 s; lost 93.1 s |
| E3 | Bärgning | D3's rule, to 25, 45 and 70 e/s | lost; won 85.3 s; won 70.9 s |
| F2 | Samlaren | script to six crystals, or one; then the brake's key | lost 28.2 s; 18.0 s |
| G2 | Rivningen | script to the bomb; wait 0…3 s; nose away from the reactor and thrust, with or without `afterburner()`; or nothing | M5's table |
| G3 | Rivningen | nose north, thrust and `afterburner()` from the start | dry at 5.0 s, 10 presses; clock |
| K2 | Budet | round 1's K by y 3 330 and y 270 | lost in the belt |
| K3 | Budet | M6's rule along y 3 150…3 350 at 150 and 170 e/s, the ship by (2 560, 2 560), (3 200, 2 440), (3 900, 2 440) | won once of six: 50.0 s, two stars |
| L2 | Bogseringen | the script after 0…30 s of no keys, the pull at the wreck logged | M7 |
| J2 | Övningen | script to step 6; its sling with keys held; from (1 000, lane): thrust to 448 e/s, nose west and fire (or thrust on) to x 3 880, then toward (10 700, lane) | above |
| J3 | Övningen | script to step 5, to rest at the checkpoint; N: nose at a point 300/500/800 e beside Klotet, thrust a third of the time below 50/70/90 e/s, brake above 100. Q: the same in, then the planet kept abeam within 15/30°, keys changed every 6 or 12 frames. P: abeam from the start | N 18 of 18; Q 48 of 48; P 0 of 36 |
| X | chaos | `ShippedMissionChaosTest.play`'s rule copied, seeds 5000–5039, 5 s, for Kometen, Budet, Krökta skott, Tjuven; the state logged every 20 s | M12 |
| Y | menus | the setup with 3, 4, 5 and 6 missions won; Down through the rows; Snålskjuts started, paused, started again, lost | M14, B10, M9 |
