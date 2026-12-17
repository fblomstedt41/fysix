# Flight-lab judge, W9b part B: the laser alone, and one hit (FX_R06.12)

Reviewed: commit `23629a26` on `w9b-b`, with `docs/adr/0113`. Written in English at the customer's request.

**Verdict.** The arming is right for every way a player's ship enters a match that I checked. One hit works as the note says for beams, turret shots and ships' shots. But it also applies to **shrapnel**, which the note does not mention. Shrapnel is fired as a `SHOT`, so under "Bara laser" every piece of a wreck is lethal. When a ship lasers another at close range, the wreck's shrapnel often destroys the shooter, and that kill is booked on the dead player. I saw this happen in a match between the shipped bots. The HUD also names the class's own weapon instead of the laser. Both are **Brist**. There is no **Hinder**. The physics is untouched: the lab's state sum is unchanged and the run is deterministic. The builder's figures for the duel bot reproduce exactly.

## How it was checked

- I read the diff, and in context: `Pilot.armedBy`, `World(MatchSetup)`, `Ships` (setup and respawn reload), `Combat` (`fire`, `fireOne`, `mounted`, `beam`, `hit`, `hurt`, `destroy`, `wreck`, `canHit`), `Explosions`, `TeamPlay` (Strid scoring), `LevelRules`, `Rules`, `GameMatch` (bot creation, `timed`, test play, `picture.classes`), `GameView.hud`/`weaponLine`, `DuelSetup` (`ruleSet`, `secondWeapon`, the rounds row) and `GameFlow.missionRules`. I also read both tests and `bara-laser.json`.
- I created a detached scratch worktree at `23629a26` and ran `./gradlew labb` there; it exited 0. I also wrote three throwaway probe tests, all deleted afterwards along with the worktree (`git worktree remove --force`, `git worktree prune`):
  1. Every shipped duel level, two "hard" bots, 2 minutes each, under Modern and under Bara laser, played the way `LaserOnlyInTheGameTest` plays them (`DuelSetup.tournamentMatch` and `GameMatch`). It counted shots, beam hits and kills by cause, and read the HUD lines for slot 0 after the first step.
  2. A replay of the Gruvan match under Bara laser up to step 2100, with positions and events.
  3. A `sim` scene. Two shipped-value fighters sit in open space under rules with `onlyWeapon: laser`, plus the shipped shrapnel weapon, which every game match has (`GameData.weapons()`). Fighter A lasers B at distance *d*, at 120 bearings spaced 3° apart, and the probe records whether B's wreck destroys A within 2.5 s. It runs once with `oneHit` and once without.

## Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: state sum after 120 s | 0x1e14f245d0ef8b0a | 0x1e14f245d0ef8b0a (builder) | none |
| Lab exit | 0 | 0 | none |
| Shots in 2 min, hard bots, Modern (Tvillingarna / Grottan / Månringen / Gruvan / Bastionerna, both slots) | 471 / 400 / 327 / 166 / 440 | 166 to 471 (ADR) | none |
| Laser shots in 2 min, Bara laser, same levels | 11 / 3 / 14 / 3 / 10 | 3 to 14 (ADR) | none |
| Ships destroyed in 2 min, Bara laser | 0 / 3 / 3 / 4 / 5 | none on Tvillingarna, some on the others (ADR) | none |
| Weapons fired under Bara laser | only `laser` | only the laser | none |
| Kills under Bara laser not caused by a beam | 1 (Gruvan, step 2066: by shrapnel) | 0 (ADR's definition of one hit) | see B1 |
| Shooter destroyed by its victim's shrapnel, stationary, one hit on: *d* = 50 / 100 / 150 / 200 / 300 / 450 / 500 e | 44 % / 23 % / 16 % / 12 % / 8 % / 6 % / 0 % | not mentioned in ADR | see B1 |
| Same, one hit off | laser cannot kill a full fighter; no trade | – | – |
| HUD weapon line, fighter, Modern / Bara laser | "Kanon (energi)" / "Kanon (energi)" | "Laser (energi)" under Bara laser | see B2 |
| HUD mass / acceleration, fighter, Modern / Bara laser | 13.5 / 163 e/s²; 11.5 / 191 e/s² | ADR: "everything else about the class is kept" | see N1 |
| Second button under Bara laser | fires nothing (`Combat.mounted` returns null for mount 1) | nothing | none |

## Arming, per way a ship enters a match (checked by reading the code unless stated)

- **Match start:** `World.java:192` arms every pilot. Ships take class, rounds and load from the armed pilot (`Ships.java:235–250`).
- **Respawn:** a ship is reloaded from `load`, which comes from the armed pilot (`Ships.java:490`). Pads also refill to `load` (`World.java:660`). Both are right.
- **Team modes:** a free place's bot goes through the same loop in `GameMatch` and gets `armedBy(rules).ship()`. `timed()` copies both new fields (`GameMatch.java:361–363`). Right.
- **Waves:** the players are armed and the computer's ships are not, which is the ADR's reading of "alla". One hit still applies to the computer's ships (N2).
- **Tournaments:** the rule set is chosen by index. The match is a `DuelSetup.tournamentMatch` played through `GameMatch`, the same path the game test uses. Right (measured via probe 1).
- **Missions:** `DuelSetup.ruleSet()` returns `missionRules`, which `GameFlow.java:257` sets to the mission's standard rule set. Bara laser cannot reach a mission. Editor test play uses `standardRules(mode)` (`GameMatch.java:478`). Right.
- **Replays:** `DuelRecording` stores the rule set's path and the unarmed pilots, and replays through `Simulations.create(setup)`. `World` arms them again. Right (read, not run).
- **Bots:** `Bots.rival` gets the armed class. Measured: the bots fire only the laser.
- **Second weapon's button:** fires nothing (read, and covered by `LaserOnlyTest`).
- **HUD and setup menu:** they still show the unarmed class (B2, N1).
- **Magazines and mass:** the second weapon's rounds are gone, so the ship is lighter (N1). No class has a magazine for the laser, so that branch of `armedBy` is untested by shipped data.

## "One hit", per source (checked by reading the code unless stated)

- **Beam** (`Combat.java:228`) and **shot** (`Combat.java:634`): one hit, as the ADR says. Measured: every beam hit destroyed its target in the same step.
- **Turret shots:** these are shots, so one hit, as the ADR says. The kill is booked on no one (`slotOf` gives -1).
- **Shrapnel of a wreck or an asteroid:** these are shots too, so one hit. The ADR does not say this (B1).
- **Self-hit:** the beam skips its own ship (`Combat.java:206`). A player has no other weapon, so `selfHit: true` changes nothing in Bara laser.
- **Friendly fire:** the beam skips teammates when friendly fire is off. `canHit` spares a turret's own team. Right.
- **Blasts, waves, ramming, walls, bodies, stars, zones:** these carry other causes and hurt as before. `LaserOnlyTest` covers ramming.
- **Invulnerability and a won mission:** `hurt` returns before the one-hit branch (`Combat.java:657–663`), and `destroy` checks the same conditions. Right.
- **damageFactor 0:** `amount > 0` fails, so nothing destroys. That is consistent with "nothing hurts", but the ADR does not state it.

## Findings

### B1 (Brist): shrapnel counts as a one-hit shot, so a kill at close range often kills the shooter too, and the kill is booked on the dead player

- **What.** `Combat.java:664` destroys on any `cause == SHOT`. Shrapnel goes through `Combat.hit` (`Combat.java:634`) with cause `SHOT`. A destroyed ship throws 4 to 64 pieces at 300 e/s, which live for 1.5 s (`Explosions.java:51–58`, `150–164`, `assets/data/weapons/shrapnel.json`). Those pieces belong to the dead ship's slot. Under Bara laser each piece destroys whatever it touches. In Modern a piece does 4 damage.
- **Where.**
  - `Combat.java:634` and `:664`; `Explosions.java:51–58`.
  - The ADR's `docs/adr/0113…md:24` lists what one hit is ("from a ship or a turret … books the kill on whoever fired") and what hurts as before. Shrapnel is in neither list.
  - Measured in a real match: on Gruvan, slot 0 lasered slot 1 at 225 e (step 2033). At step 2066, slot 0 was destroyed with cause `SHOT`, booked on slot 1, which had fired nothing all match.
  - Measured in the scene: a stationary shooter dies 44 % of the time at 50 e, 23 % at 100 e, 12 % at 200 e and 6 % at 450 e, until shrapnel range runs out near 500 e.
- **Why it matters.**
  - The ADR says one hit "books the kill on whoever fired". Here a player who fired nothing gets the kill, and the real shooter loses a life.
  - In Strid, `TeamPlay.java:374–382` gives a point for any `Destroyed` whose `by` is on another team. So the losing ship's team scores from its own wreck, and the shooter's teammates near the wreck are also at risk.
  - Wrecks can chain-kill when ships cluster.
  - Lasering an asteroid sends out unowned shrapnel (`Combat.java:611`) that kills anyone nearby, the shooter included.
  - The game test stops at the first kill, so it never sees what happens next. `LaserOnlyTest` lists no shrapnel in its match weapons, so the case cannot arise there.
- **Fix.** The builder decides, the customer can overrule. Either:
  - (a) apply one hit only to fired weapons and turrets, not to shrapnel. For example, in `Combat.hit`, pass the one-hit decision only when `!weapon.id().equals(Explosions.SHRAPNEL)`, or give shrapnel a cause of its own. Add a `sim` test: a laser kill at 100 e leaves the shooter alive and only grazed by shrapnel.
  - (b) keep it as a deliberate risk of close-range kills. Then say so in the ADR, with the figures, and pin it with a test. Also add it to the human check's questions.

  Either way, extend `LaserOnlyInTheGameTest` (or a sibling test) past the first kill.

### B2 (Brist): the HUD names the class's own weapon, not the laser

- **What.** `GameMatch.java:312` gives the picture `flies`, the classes as chosen and not as armed. `GameView.java:1292` builds the weapon line from that.
- **Where.** Measured with the shipped data and Swedish texts: a fighter under Bara laser shows "Fart 3   Kanon (energi)", the same as under Modern. The rounds line is correctly empty only because `status.rounds().size()` is 1 (`GameView.java:1315`).
- **Why it matters.** The player is told they carry a cannon in the one mode where everyone carries the laser. FX_R06.12 is about what everyone carries.
- **Fix.** Pass `pilots.get(slot).armedBy(rules).ship()` to `picture.classes` (the outline is unchanged, since `armedBy` keeps the shape). Add one assertion on the HUD line to the game test.

### N1 (Notering): the armed ship is lighter and accelerates harder, and the setup still offers its rounds

- **What.** `armedBy` drops the second weapon's rounds (`Pilot.java:152`). Measured on the fighter: mass falls from 13.5 to 11.5 and acceleration rises from 163 to 191 e/s² (+17 %).
- **Where.**
  - `docs/adr/0113…md:22` says "Everything else about the class is kept: … engine". The engine is kept, but the load is not, so the ship flies differently.
  - The setup menu still shows the rounds row for the second weapon (`DuelSetup.java:980–984`), and the choice now does nothing.
- **Why it matters.** It is probably the right outcome (no bombs, no bomb mass), but it is a flight change the ADR does not mention, and the menu offers a choice that does nothing.
- **Fix.** Add a sentence to the ADR, and hide or grey the rounds row when the chosen rule set names one weapon.

### N2 (Notering): in Waves, one hit applies to the computer's ships as well

- **What.** `hurt` does not tell players from computer ships, so one laser shot destroys an `enemy-carrier` (hull 1000, shield 200). In turn, any enemy cannon or spreader pellet, or a direct bomb hit, destroys a player. Rule sets can be chosen in Waves (`DuelSetup.java:869`, selectable for every mode but Mission).
- **Why it matters.** It is consistent with the ADR's wording ("destroys a ship"), but it changes Waves a great deal and nobody stated it. I read this in the code and did not measure it.
- **Fix.** Say it in the ADR, or decide that one hit covers only the players' ships. Add it to the human check.

### N3 (Notering): the duel bot claim reproduces exactly

- The ADR's numbers are 3 to 14 laser shots in two minutes against 166 to 471 under Modern, and no kill on Tvillingarna. I measured the same (table above).
- The bot sat 3 of the 5 levels with one slot firing nothing at all (Grottan and Gruvan: 3/0).
- So the claim is accurate. It still means Bara laser against a bot is mostly waiting, which is for part H and the human check.

### N4 (Notering): `armedBy` copies `ShipDef` field by field

- **What.** `Pilot.java:131–151` copies all 20 components by hand.
- **Why it matters.** FX_R06.11 (directional shields) is in the same wave and may add a field to `ShipDef`. If that change is not mirrored here, an armed ship silently loses the new field, and no test would notice.
- **Fix.** Whoever changes `ShipDef` next should extend `armedBy`. Or add a test that `armedBy` keeps every component but `weapons` and `magazines`.

## Does the lab need a scene?

No. Part B changes no physics, and no lab scene uses a rule set with `onlyWeapon` or `oneHit`, which is why the state sum is unchanged. The one physical effect, the lighter load, is plain arithmetic and visible on the HUD. The shrapnel question (B1) belongs in a `sim` test whichever way it is decided, not in the lab.

## Not checked

- How the mode feels: whether one laser shot as a kill is fun, and whether the shrapnel trade feels fair or random. That is for the human check.
- Waves, Strid and the other team modes under Bara laser were not played; I only read the code for them.
- Network play and replays of a Bara laser match were not run.

## Round 2 (d7512154)

Reviewed: `git diff 23629a26 d7512154` (commits `e065fd89` and `d7512154`) and `0113` as it now stands. I worked in my own detached worktree at `d7512154` under the scratchpad. It is removed and pruned. Probe tests and planted faults were made there only and reverted before removal.

**Verdict.** Both Brister are answered, in the code and by a test that fails when the fix is taken out. The physics is untouched: the lab's state sum is unchanged. One new Notering: `ShipDef.withWeapons` is guarded only for some of the components it must keep, so an armed class could fly heavier or turn slower and no test would notice (N5). No Hinder, no Brist.

### How it was checked

- `./gradlew labb`: exit 0.
- `./gradlew quick`: passed on its second run. The first run failed in `kravCheck` on a race that has nothing to do with part B (see `arkitektur-b.md`, round 2, N7).
- I re-ran round 1's scene probe (probe 3) with the shipped fighter, tuning, weapons and `bara-laser.json`. Fighter A lasers B at distance *d*, at 120 bearings 3° apart, then 300 steps follow. I ran it at `d7512154` and again with the shrapnel exclusion taken out.
- I re-ran round 1's game probe (probe 1). Every shipped duel level, two hard bots, 2 minutes under Bara laser through `DuelSetup.tournamentMatch` and `GameMatch`. It counted shots by slot and weapon and kills with cause and shooter, flagged every `SHOT` damage that did not destroy, and read slot 0's HUD.
- I planted faults one at a time and ran the part's tests (table below).

### Table

| Point | Measured | Expected | Deviation |
|---|---|---|---|
| Lab: state sum after 120 s | 0x1e14f245d0ef8b0a | 0x1e14f245d0ef8b0a | none |
| Lab exit | 0 | 0 | none |
| Shooter destroyed by its victim's shrapnel, *d* = 50 / 100 / 150 / 200 / 300 / 450 e | 0 / 0 / 0 / 0 / 0 / 0 of 120 | 0 (`0113`: shrapnel is no hit) | none |
| Shooter hit by that shrapnel, same distances | 53 / 27 / 19 / 15 / 9 / 7 of 120 | some; it hurts by its damage | none |
| Same scene with the exclusion taken out | destroyed 53 / 27 / 19 / 15 / 9 / 7 (44 % … 6 %) | round 1's figures | none: reproduces round 1 exactly |
| Target destroyed by the one laser shot | 120 of 120 at every distance | all | none |
| HUD weapon line, fighter, Bara laser, all five duel levels | "Fart 0   Laser (energi)" | "Laser (energi)" | none |
| HUD mass and acceleration, same | 11.5 / 191 e/s² | as `0113` now states | none |
| Kills in 2 min, Bara laser (Tvillingarna / Grottan / Månringen / Gruvan / Bastionerna) | 0 / 3 / 3 / 4 / 5, every one cause `SHOT` by the slot that fired the laser | – | none |
| Laser shots in 2 min, same levels | 11 / 3 / 14 / 4 / 10 | 3 to 14 (`0113`) | Gruvan 4, was 3. Slot 0 now survives step 2066, so the match runs on and slot 1 fires once. |
| `SHOT` damage on a ship that did not destroy it | 1 (Gruvan: a shrapnel graze) | only shrapnel | none |
| Gruvan: slot 0 destroyed at step 2066 by slot 1's wreck | does not happen | – | round 1's B1 case is gone |

### Faults planted

| # | Fault | Caught by |
|---|---|---|
| P2 | One hit for every cause (`Combat.hurt`, the cause check dropped) | `LaserOnlyTest.theOneHitDestroysByTheClassesOwnWeaponTooButNotByAnythingButAShot` (the new ramming assertion, line 189) and `aWrecksShrapnelHurtsByItsDamageAndDestroysNoOneByOneHit`. All 583 tests of `:sim:test` ran. |
| P3 | Shrapnel destroys by one hit (the exclusion at `Combat.java:645` dropped) | `LaserOnlyTest.aWrecksShrapnelHurtsByItsDamageAndDestroysNoOneByOneHit` |
| P4 | The display given the unarmed class (`GameMatch.java:206`, `flies.add(ship)`) | `LaserOnlyInTheGameTest.inALaserOnlyMatch…` (the display assertions, line 81) |
| P9 | `ShipDef.withWeapons` doubles the mass and halves the turn rate | **Not caught.** All of `LaserOnlyTest` and `LaserOnlyInTheGameTest` pass. See N5. |

### Round 1 findings

| Finding | Verdict | Grounds |
|---|---|---|
| B1 (Brist): shrapnel as a one-hit shot | **Answered** | `Combat.hit` passes one hit only when the weapon is not `Explosions.SHRAPNEL` (`Combat.java:636–645`). That covers a wreck's pieces and a rock's, which use the same weapon. The scene now gives 0 shooter deaths where round 1 gave up to 44 %. The new test catches the fault (P3). `0113` states the decision. Beams (`Combat.java:228`) and turret shots still destroy by one hit. |
| B2 (Brist): the HUD names the class's own weapon | **Answered** | `GameMatch.java:206` gives the picture the armed class. On all five levels the HUD reads "Laser (energi)". The tagged game test asserts the laser and the absence of the cannon, and catches P4. |
| N1: the lighter armed ship; the setup still offers rounds | **Answered by the note** | `0113` now gives the mass (13.5 to 11.5) and acceleration (163 to 191 e/s²) and says the bombs row does nothing. The row is not hidden. That stays for the human check. |
| N2: one hit for the computer's ships in Waves | **Answered by decision** | `0113` "What one hit is" says it holds for every ship, the computer's too. I did not play Waves. |
| N3: the duel bot claim | **Still holds** | Re-measured as above. The only change, Gruvan's fourth shot, follows from B1's fix. |
| N4: `armedBy` copies `ShipDef` by hand | **Partly answered** | The copy is now `ShipDef.withWeapons`, in the record, through its canonical constructor, with a Javadoc line that a new field is to be carried there. The test I suggested, that every other component is kept, is only partly there (N5). |

### New findings

#### N5 (Notering): `withWeapons` is guarded for some of what it must keep, not all

- **What.** The new tagged test `LaserOnlyInTheGameTest.everyClassAPlayerMayFly…` (line 122) compares the armed class with the class on hull, shield, engine force and side thrusters. It checks the energy on the unarmed class, not the armed one (line 137). Nothing compares mass, turn rate, radius, shape, shield delay and rate, energy rate, fuel, fuel mass or `mother`. No `format` test calls `withWeapons` at all.
- **Where.** `format/…/api/ShipDef.java:317`. Planted fault P9: a `withWeapons` that doubles the mass and halves the turn rate passes every test of the part.
- **Why it matters.** Mass and turn rate are how the ship flies. A later W9b part that adds a component to ship format 6, such as FX_R06.11's directional shields, and keeps a 20-value constructor would compile here too. The armed ship would then fly or defend differently under Bara laser alone, and nothing would notice. `0112`'s condition 2 does not name `withWeapons`.
- **Fix.** One line in a `format` test: for every shipped class, `ship.withWeapons(ship.weapons(), ship.magazines())` equals `ship`. That is the same round trip `LaserOnlyRulesFormatTest` line 69 already does for `withTimeLimit`.

### Not checked

- Waves and the team modes under Bara laser, played. I only read the code.
- A recording of a Bara laser match played back.
- How the mode feels. That is the human check.
