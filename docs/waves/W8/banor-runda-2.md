# W8 gate: level and mission review, round 2

Reviewed: the `w8m` worktree, branch `w8` at `cf3bc71`, 2026-12-10. Reviewer: the level and mission critic. Round 1: `gate8/reports/banor.md` at `46a4392`/`a67ae68`. I wrote nothing in the repository and ran no Gradle (the endurance run holds that build). This file is the only thing I wrote.

## Verdict

**Round 1's Obstacle H1 is closed**, and so are Defects D1, D2, D3, D4 and D6. D5 (Boll on Brunnarna) is much improved and is now a Note.

Two new Defects, and no Obstacle:

- **B1. Belägringen.** If the player takes out the engine before the aft turret, the board tells them to shoot the core. Doing that now loses the mission. The text was fixed for D3 and the loss rule was added for D2; together they make this trap.
- **B2. The team setup's default of "first to 3" ends Håll zonen and Samlarkamp in seconds.** Now that the bots hold zones and carry crystals, those matches end before the levels' gravity can matter. On Månkarusellen this takes 10–24 s, and the two teams never meet.

I found no mission that can lock. Each one ends by its clock, by lives, or by its own rule.

| Grade | Count |
|---|---|
| Obstacle | 0 |
| Defect | 2 (B1, B2) |
| Note | 9 (N1–N9) |

## What I did, and how sure each part is

**Read** (checked by reading):
- **ADRs:** `0090`, `0091` (with both addenda), `0092` (with its addenda) and `0093`.
- **Changed data files since `a67ae68`:** `assets/missions/samlaren.json`, `belagringen.json` and `snalskjuts.json`, and the level files `kristallringen.json`, `belagringen.json`, `vagskalen.json`, `brunnarna.json`, `dubbelstjarnan.json`, `fyrklovern.json` and `mankarusellen.json`. I also read the descriptions of `kometbanan`, `skuggsidan`, `sparren`, `jatten` and `manporten`.
- **Unchanged data I relied on:** `assets/data/ships/enemy-carrier.json`, `weapons/cannon.json`, `weapons/bomb.json`, `assets/data/bots.json` and `tuning.json`.
- **Code:**
  - `sim.internal.Mission`: `note`, `loseLoad`, `isLost`, `triggered`, `fire`/`happen`. A one-shot event is spent only when it happens. A timer action restarts the timer.
  - `TeamPlay.stillDry` and `hold`, and the crystal scoring.
  - `World` 500–568 (`bringBackDry`).
  - `Waves.step`: waves hurt free bodies, so they also hurt a mother ship's parts.
  - `DuelBot`'s fuel saving (`saving`, lines 459–465 and 1284–1295).
  - `DuelSetup`: `GOALS = {0, 3, 5, 10}` with default index 1, so first to 3 points; length 3 minutes.
- **Tests:** `BelagringenTest`, `SnalskjutsTest` (the two lane tests) and the test names of the other classes below.

**Test results I read but did not run.** The worktree's `build/test-results/test/` holds XML files timestamped 15:02–15:04 local time. That is just after `cf3bc71` was committed (15:02:15), on a clean worktree. All of these show zero failures:
- `SamlarenTogetherTest` (4)
- `BelagringenTest` (5)
- `SnalskjutsTest` (8)
- `TeamLevelsTest` (2)
- `ShippedLevelsTest` (5)
- `ShippedMissionsTest` (7)
- `StrandedInTeamModesTest` (3)
- `BroughtBackDryTest` (7)
- `MissionPlayersTest` (9)
- `TeamBotsTest` (6)

I take these as the branch's own record. I did not see them run.

**Computed by me** (Python, from the files):
- Kristallringen's start points are 3 451–3 463 e from Dimjätten's middle, against its range of 3 400.
- Belägringen's start point is 618 e from the nearest turret's track (turret reach 450).
- Månkarusellen's moons at the start: each is 1 171 e from one team's start points and 3 071 e from the other's. They move at 85.3 e/s.
- A fighter's cannon does 60 hull a second against the core's 300 and the engine's 200.

**Taken from the ADRs, not measured by me:**
- all bot and match numbers (`0090` TeamFuel, `0092` TeamRun and soak, `0093` class tables);
- the chaos run;
- `TeamBalanceTest`.

The endurance data in `gate8/soak/` covers only the W7 duel part, from before these fixes. It has no team rows, so it says nothing about the team levels.

## Round 1's findings

| Round 1 | State | How it was closed, and what I checked |
|---|---|---|
| **H1** dry ships stranded in the team modes | **Closed** | A rule in `sim`, not in data (`0090`). In a team mode a ship comes back if it sits landed on an empty tank for 2 s (`respawn.delay`), or has had an empty tank for 10 s (`mode.dryTime`) at all. It drops what it carries with its velocity. The B2 addendum adds: it is put at its start point with nothing swept on the way, and its tethers let go. I read `TeamPlay.stillDry` and `World.bringBackDry`, and the result files show `StrandedInTeamModesTest` and `BroughtBackDryTest` passing. `0090`'s probe after the fix: every 10-minute Samlarkamp match plays to 596–600 s, and no ship is dry for more than 10 s at a time (before: last point at 212–291 s, dry 388–397 s). That probe flew the bots from before `0092`. `0092`'s bots burn less: the afterburner is lit only above 80 % of the tank. Since the rule is in the simulation it applies whatever the bot does. Not measured since `0092`: ten-minute team matches (see "Not checked") |
| **D1** Samlaren: one shared count of what is on board | **Closed** | `Mission.loseLoad`: what a destroyed player's ship holds is lost with it, and only that. It never comes home, and the trigger `lost` with no object names it. `samlaren.json` no longer has `ombord` or `hemma`. `lasten förlorad` (`lost`) stands before `slukad`, so `slukad` is told only for an empty ship, as its text says. The start points moved to x 1 150, beyond the giant's range (computed: 3 451–3 463 e against 3 400), so an idle ship is not pulled. My S1–S4 flights are now tests (`SamlarenTogetherTest`, passing in the result file). The briefing's rule ("ett tomt skepp kostar bara ett liv") is now true for each ship. Open for the customer (`0091` question 1): one player diving with a load still ends the mission for every player. That is the design, now stated |
| **D2** Belägringen won without the turret and the engine | **Closed in data, with a remainder** | The counter `utslagna` is raised by `tornet utslaget` and `motorn utslagen`. `kärnan för tidigt` comes before them in the file: when the core goes while the counter is below 2, it tells `för tidigt` and the mission is lost. `fire` checks the condition when the trigger comes, and events run in file order, so the step in which the core takes the turret with it sees the counter below 2. `BelagringenTest.theTurretAndTheEngineAreNotKnockedOut…` flies my plan B: lost, told `för tidigt`. Remainder (`0091` says so itself): the lost mission's goal list shows the turret and the engine ticked (N6). The fix creates B1 below |
| **D3** the text after the engine named the armoured side | **Closed for the order turret first, then engine** | `motor` now says "Kärnan ligger öppen bakifrån, i luckan där motorn satt: skjut den därifrån". The test flies the texts in that order and wins with the core 7.7 s after the engine. The same text is wrong when the engine goes first: B1 |
| **D4** Belägringen's planet sheltered from no turret | **Closed** | The planet is removed. The role is `none`, and the description says nothing pulls but the mother ship, weakly, out to 700 e. That matches `enemy-carrier.json` (`pull` 6, `pullRange` 700). The briefing's sentence about the planet is gone. `ShippedLevelsTest` now reads the 12 mission levels as well (addendum). `BelagringenTest.theLevelCallsItsGravityAShelterOnlyIf…` ties the role "shelter" to a body within the turrets' reach. The level is now the one shipped level whose gravity has no role (N5) |
| **D5** Boll on Brunnarna nearly goalless with the game's bots | **Improved; now a Note (N2)** | `0092` D5: a bot may come down to a contact gap of 8 e to touch the ball's waiting place or a flag on a surface. `TeamBotsTest.aCautiousBotComesDownNearTheFloorToHookTheBallLyingThere` passes. Measured by `0092`, 200 two-minute 2v2 matches: Brunnarna Boll has a goal in 94 (was 46), 0.56 points a match (was 0.27). `TeamBalanceTest` (cannon-only bot): 182 of 400 matches with points (was 97). Still the least-scoring row, and weak at 4v4 (N2) |
| **D6** Snålskjuts: `sakta` ended tries the engine could still win | **Closed** | `sakta` now says "Gasa i färdriktningen om bränslet räcker: här ute når motorn 450. Annars är försöket över." It sets `för sakta`; `ikapp i norr`/`söder` clear it and `över`; `slut` needs `över` set. I checked by reading `Mission.fire`/`happen` that `slut` is not spent when its condition fails, and that a later reason (`tillbaka`, `sakta i leden`) restarts the timer, so a try that has topped up can still be ended later. The thresholds are 449.5, which the display writes as 450. `runt` after `sakta` no longer contradicts it. `SnalskjutsTest.aTryOutOfThePullJustUnderTheLanesSpeed…` flies my M4: two of the nine top-ups now win, and seven are ended when they fall back, told why |
| N1 Snålskjuts' burn from 30.5 s waits 46 s for the clock | Open, unchanged | `0091`: the wide loop, not touched. It ends at 90 s. Still a Note (N7) |
| N2 the ball resting on a planet | Open | For the play test |
| N3 Månkarusellen's crystals and pull | Closed (text) | The description now says only the four crystals nearest the planet feel it, weakly |
| N4 Vågskålen's two role words; a loaded heavy ship trapped on the planet | Words closed (role `obstacle`). Trap: open | The flight-lab judge ran it (`0090` addendum, `StuckBomber`): a Bomber with three crystals stays on the ground under full gas until 126.6 s. Then it has burnt enough fuel to lift off. That is about two minutes stuck, not a lock. Question for the play test |
| N5 descriptions saying more than the files | Closed | Brunnarna, Dubbelstjärnan and Fyrklövern now say what their files hold (`TeamLevelsTest.eachTeamLevelsDescriptionSaysOnlyWhatItsFileHolds`). I checked these against the files: Brunnarna has two slabs at y 1 500–1 600, bases at y 900 of 2 400 near the side walls, and the ball at (2 400, 40) on the floor between the slabs. Vågskålen's planet sits at y 1 600, the bases' height, so the straight way passes through it |
| N6 "babord", "akter", "ovanifrån" | Open | For the play test |
| N7 `fullt` said "ombord" | Closed | Now "Sex kristaller är tagna …" |

**Correction to round 1.** Round 1 said Belägringen's start point lies "700 e north of the path". It lies south: (3 800, 1 300), against the path at y 2 000. The distance (618 e to the nearest turret's track) and the conclusion are unchanged.

## A paragraph per level and mission

**Dubbelstjärnan** (sling; Strid, Erövra flaggan, Boll). The geometry is unchanged, so round 1's exact half-turn mirroring stands. The description now calls the sling a choice ("på den raka vägen … drar de bara svagt, men … kan ta fart runt en av dem"), which is honest. With `0092`'s bots, Erövra flaggan scores 1.61 points a match (2v2, 2 min) with 4 wall or body deaths in 200, and Boll 1.05. `TeamBalanceTest`'s shares are unchanged (`0090`). Verdict: works with bots. Whether the sling is worth taking is for a person.

**Månkarusellen** (obstacle; Strid, Håll zonen, Samlarkamp). The description is now honest about Samlarkamp: the bases and six crystals lie in no pull. `0092` D1 makes the bots ride with the moons: 94 % of their time in a ring, against 1 % before. That works. Each team's moon starts 1 171 e from its own start points and 3 071 e from the other team's (computed). Each team holds "its" zone, the two never meet, and at the default limit the match is over in about ten seconds (B2). The moving-obstacle role is then hardly felt. Verdict: works mechanically, but at the shipped default it is not a match (B2).

**Brunnarna** (obstacle; Erövra flaggan, Samlarkamp, Boll). The description now matches the file. The name "Brunnarna" remains with no wells (N8). The dry rule brings back a ship that falls dry to the floor: landed and dry for 2 s. Boll is improved but still the weakest row, and very weak at 4v4 (N2). Erövra flaggan at 4v4 has idle spells, two a match: `0092`'s soak, which by its look were the bases' defenders. Verdict: works; Boll is for the play test.

**Vågskålen** (now obstacle; Erövra flaggan, Håll zonen, Samlarkamp). The role field and the description agree, and both match the file. With `0092`'s bots, Erövra flaggan has points in 171 of 200 matches (was 137), and wall or body deaths fell from 40 to 17. A flag dropped on the planet is now fetched (`TeamBotsTest.aBotTouchesAFlagLyingOnAPlanetsSurfaceAndTakesIt`). A heavy loaded ship can still be held on the planet for about two minutes (N4 above). Verdict: works with bots.

**Fyrklövern** (shelter; Strid, Boll, Håll zonen). The description now names one role word, but it still describes slinging in other words: "runt planeterna kan man ta fart mot målen" (N9). It also says "planeterna står mellan lagen". That holds in x: the start points lie west and east of all four planets. The straight line between the goals passes 800 e from each planet's middle, so the cover is off the direct line. Whether that matters is for a person. One zone, so Håll zonen is contested, but at the default limit it still ends at the first 3 seconds held alone (B2). Verdict: works with bots.

**Belägringen** (mission, role `none`). The level is open space with the mother ship's weak pull, as the description says. FX_R01.08 allows the role "ingen". I found no lock:
- the core is open from astern once the engine is gone;
- the hangar is optional, and it runs out of drones;
- the station zone loses the mission;
- the clock (300 s) ends it;
- an early core loses it.

FX_R07.13 holds: the parts are anchored to the ship, and losing the core ends the mission. The new rule makes the order binding, and the briefing says so. But `motor`'s text is wrong when the engine goes before the turret (B1). An edge I only read, not flew: one bomb front that destroys both the last of the turret or engine and the core in the same step would be judged "för tidigt". The events run in file order with `kärnan för tidigt` first. The two parts' distances from the bomb would have to match within one step of the front, so I count it unlikely and do not grade it.

**Samlaren** (mission, Kristallringen, role resource). Each ship's load is now its own. Every flight of mine from round 1 now ends as the briefing says (tests passing). No lock: a loaded ship lost ends the mission, an empty one costs a life, and the clock is 150 s. Nothing pulls on an idle ship at the start. The ring's pull, 202 e/s² at the crystals (computed), is more than a fighter's engine, so gravity's role as the thing that makes the orbit necessary is real. The briefing names the brake key "komma", which is player 1's (N8).

**Snålskjuts** (mission, Jätten, role resource). D6 is closed as above, and no lock is possible: every path ends by `slut` or by the 90 s clock. One text still says "over" where the try can be won: `leden` (N7). Gravity's role is real: the Oberth burn at the bottom of the fall is the mission.

## Findings

### Defects

**B1. Belägringen: a player who takes out the engine before the aft turret is told to shoot the core, and shooting it loses the mission.**
- **What, and where:**
  - `assets/missions/belagringen.json`, event `motorn tyst`: trigger goal `motorn` done, **no condition**, action text `motor`.
  - `motor` reads "Motorn är utslagen och Härskaren står still. Kärnan ligger öppen bakifrån, i luckan där motorn satt: skjut den därifrån."
  - The new event `kärnan för tidigt` ends the mission lost when the core goes while `utslagna` < 2, that is, while the turret still stands.
- **Why a player gets there:**
  - The goal list says "Slå ut motorn innan Härskaren når stationen", and the mother ship reaches the station about 150 s in if nothing stops it (round 1, computed). A player who finds the turret hard (it fires back within 450 e) has every reason to stop the ship first.
  - The engine can go before the generator, too: `BelagringenTest.theCoreIsNotHurtWhileTheShieldGeneratorStands…` flies exactly that and the engine goes. The `motor` text then comes even earlier.
  - From astern the core lies straight behind the engine's gap. The cannon does 60 hull a second against the core's 300 (computed from `cannon.json` and the carrier's parts). Five seconds of fire through the gap after the generator is gone ends the mission.
- **Not flown.** No test flies engine before turret. `theTextAfterTheEngineSendsThePlayerToTheSideTheCoreIsOpenFrom` and the script always take the turret first. I could not run Gradle to fly it. The outcome is read from the file and `Mission.fire`.
- **Why it matters:** the mission's own advice leads to a loss. The loss is then explained as "De skulle slås ut först", after the board told the player to do it. This is the kind of text defect D3 was.
- **Proposal, data only:**
  - Split `motorn tyst` by the counter: with `utslagna` ≥ 2 keep the text; below it, tell something like "Motorn är utslagen och Härskaren står still. Slå ut aktertornet innan kärnan: går kärnan först är uppdraget förlorat."
  - Likewise `torn`: when the engine is already gone, point to the core, not to the engine.
  - Check in which order a goal's signal and the `destroyed` event of the same part are handled in a step before choosing the condition's value.
  - Add a test that flies generator, engine, then the texts.

**B2. The team setup's default "first to 3" ends Håll zonen and Samlarkamp within seconds of the first score.**
- **What, and where:**
  - `DuelSetup.GOALS = {0, 3, 5, 10}`, `goal = 1`: every team mode defaults to first to 3 points.
  - `TeamPlay.hold` gives a point for each whole second a team holds a zone alone.
  - The crystal score gives one point per crystal brought home, and `collect.carry` is 3, so one full load home is 3 points.
- **Measured, by `0092` (not by me):**
  - The soak's W8 part, 3 min, first to 3: Håll zonen ended at the limit in 108 of 120 (2v2) and 109 of 120 (4v4) matches, with the first point after 17 s and 27 s on average. Samlarkamp ended at the limit in 120 of 120, first point at 14 s.
  - On Månkarusellen both modes "end in 10–24 s". In Håll zonen there, each team holds the zone of the moon nearest its start points, and "the two never meet".
- **Why it matters:**
  - With the shipped default, a person who picks Håll zonen or Samlarkamp gets a match that ends seconds after the first arrival.
  - What the levels are built for never comes into play: keeping pace with a moon (Månkarusellen), falling ships in Vågskålen's ring, the heavy carry home.
  - FX_R09.10 asks for "en standard per läge". The modes' points come at very different rates (a point a second against a capture that most two-minute matches never see), and one shared default does not serve them.
  - Before `0092` this was hidden because the bots did not hold zones. Now it is the first thing a play tester will meet.
- **Proposal:** a default limit per mode: for example "most points" or a limit in the tens for Håll zonen, and more crystals than one load for Samlarkamp. This is the customer's choice (`0092` question 3). Set it before the four-person play test, or tell the testers which limits to choose.

### Notes

- **N1. Ten-minute team matches with `0092`'s bots were not measured** for dry time and idle ships. `DuelBot` has a fuel saving: a bot below a quarter tank with no pad gives no gas to close in or back off, and does not dodge. In Strid such a bot might sit landed with fuel left, so neither half of the dry rule applies. It would stay until shot. Reasoned from `DuelBot` 459–465 and 1284–1295, not seen. The soak's idle spells in Strid are 0.02 a match, but those are 3-minute matches. The new endurance run, or the play test's 10-minute Samlarkamp and Erövra flaggan, should look at it.
- **N2. Boll is weak at 4v4 on every level** (`0092`'s soak, 3 min): Brunnarna 31 of 40 matches without a goal, Dubbelstjärnan 24, Fyrklövern 26. Boll with eight ships has a wall or body death in 37 of 120 matches. At 2v2 Brunnarna has a goal in about half the matches. `TeamBalanceTest` still flies the cannon-only bot, and its floor is a fifth of the matches with points. It passes (`0092`, 478 s). Whether Boll feels alive is for the play test (`0092` question 4).
- **N3. A dry ship landed in a hold zone** is taken out after 2 s (`0090` question). Right for the rule, but a person may read it as a fault: nothing on screen says why (`0090` N11).
- **N4. Vågskålen holds a Bomber with three crystals on the planet for about two minutes** (the judge's `StuckBomber`, `0090` addendum). Not a lock. Should the game say "too heavy"? For the play test.
- **N5. Belägringen's gravity has no role.** It is the only shipped level of 28 played levels with role `none`, in a game about gravity. Allowed by FX_R01.08. Whether to give it a real body is `0091` question 2.
- **N6. A lost Belägringen run lists the turret and the engine as ticked goals** beside the text `för tidigt` (`Mission.settle` never changes a settled goal; `0091` says so). Whether a player understands it is for the play test.
- **N7. Snålskjuts' remaining edges.**
  - **The burn from 30.5 s** still waits 46 s for the clock (round 1's N1).
  - **`leden`.** It says "För sakta. Försöket är över" on entering the lane below 449.5. The lane's goal is met wherever in the lane the speed is reached (`Mission.reached`), so a ship with fuel left that tops up inside the lane within the 6 s wins after being told "over". After this round's fix only a ship that braked out there can come into the lane slow: `aShipThatComesIntoTheLaneTooSlow…` uses the brake. So this is narrow. `0091` leaves it unflown, and so do I.
- **N8. Small text points.**
  - Brunnarna keeps its name ("the wells") though the description now says two slabs.
  - Samlaren's briefing names the brake key "komma", which is player 1's key, while the mission is offered for up to four players.
  - Månkarusellen's description says "zonen att hålla" (singular), and the file has two zones.
- **N9. Fyrklövern still describes a sling without the word.** "Runt planeterna kan man ta fart mot målen" is the same thing Dubbelstjärnan calls its sling role. The word test passes because the word is avoided. Round 1's point, that a description should name one role, is met in its words but not fully in what it describes. For a person reading it.

## Not checked

- **Nothing was run by me.** No Gradle, no probe, no bot match, no mission flight: the worktree was read-only and its build was busy. The test results above are the branch's own files.
- **B1's flight**, engine before turret, then following `motor`, is reasoned from the file and `Mission`, not flown.
- **The new endurance run's W8 rows** were not ready. `gate8/soak/` holds only the W7 duel part from before the fixes, with no team data. For the team levels I relied on `0090`'s TeamFuel probe (pre-`0092` bots), and on `0092`'s TeamRun probe, soak run and `TeamBalanceTest` run.
- **Ten-minute team matches with `0092`'s bots** (N1).
- **`ShippedMissionChaosTest` after these fixes.** The worktree's chaos report is from 9 Dec 23:16, before them. `0091` reports a passing run elsewhere.
- **Images.** I looked at none: no picture of the levels, of Belägringen without its planet, or of Kristallringen's moved start points.
- **For the play test, which only a person can judge:**
  - whether the team modes are fun against these bots;
  - whether a 10 s dry return feels fair, and whether anyone understands why it happened;
  - whether the Scout (engine 2 150, hull 80, shield 50) and the Defender (hull 210) feel right;
  - whether two to four people find Samlaren fair when one diver can end it for all;
  - whether a player understands `för tidigt` beside ticked goals;
  - whether "babord", "akter", "ovanifrån" and "resursen, ett verktyg" are understood;
  - whether a person drags a ball off a planet or Brunnarna's floor;
  - sound.
