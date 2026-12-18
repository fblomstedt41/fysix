# W9b part F: architecture review (a mother ship flown by two, FX_R03.13)

Reviewer: `arkitekturvakt`. Reviewed: commit `071c18a1` against its parent (detached worktree), with `docs/adr/0117`. Written in English at the customer's request.

## Verdict

No Hinder. Three Brister, six Noteringar.

- **B1:** `Simulations.check`'s Javadoc and `granssnitt.md`'s `Simulations` row do not list the seven crew checks. The ADR says `check` makes them, and part E (N2) and `0113` set the pattern of naming them there.
- **B2:** the frozen `SimEvent.Destroyed` now also comes for a crew member whose ship was already out of play, with cause `WAVE` and no hull run out. Neither its Javadoc, the `SimEvent` row nor the ADR says so. Because of this, a crewed mother ship lost in Strid scores the destroyer's team a point per crew member. ADR question 4 assumes it scores none.
- **B3:** `Turrets.bears` is new and unused (FX_R18.11).
- N1 to N6: re-deriving crews on playback (sound, with one condition); the "seat in play" rule that lives only in `GameView`; the `MatchSetup` row's frozen status; two test gaps; two layout numbers in code; the reference image that is not yet in the tree.

The interface changes follow the pattern of earlier additions to frozen records:

- `MatchSetup` gains `crews` as its last component. The constructor of eleven fields is kept, with Javadoc, and gives none, as W8 kept the ten-field one when `scoreLimit` came (`0081`).
- `MotherShipState` gains `helm`, `gunner` and `aim` last, and keeps the 16-field constructor. Its row was not frozen (`0084`).
- `Crew` is new and is marked not frozen.
- The ADR is in the same commit.

Module boundaries and the determinism rules hold. `client-gdx` gains only test code. `./gradlew quick` passes.

## State per module

| Module | What changed | State |
|---|---|---|
| `sim` | `Crew` (api, new record); `MatchSetup.crews`, `withCrews`, the kept 11-field constructor (api); `MotherShipState.helm`, `gunner`, `aim`, `aboard(slot)`, the kept 16-field constructor (api); `LevelRules.crews`; `MotherShips.crew`, `steer`, `aboard`, the helm in `move`, the crew in `breakUp` and the hash; `Turrets.command`, `bears`; `Respawns` skips a slot aboard; `World` wires it | Deterministic. Only `StrictMath`, arrays and lists. No new static state. Ships and turrets are walked in index order. The crew is summed only when a crew exists (`crewed`), so the lab's sum cannot move. The only way in is still `Simulation.step`: `steer` reads the crew slots' `PlayerInput` before `move` (`World.java:598`). `create` throws on any problem `check` reports, so `MotherShips.crew` may trust its indices. A destroyed ship's turrets are all removed in `breakUp` (`MotherShips.java:738-744`), so a stale `commandAim` cannot fire. See B1, B2, B3. |
| `client-core` | `Crews` (internal, the policy); `GameMatch` and `DuelRecording` call it; `GameView.aboard`, `focus`, `inPlay`, the camera's width when aboard, the HUD's post line; `MotherMarks` draws the helm's colour and the gunner's aim; `GameData` ships `levels/moderskeppen.json`; texts | Everything is under `internal`. `Math` is allowed here. `Crews.of` is a pure function of the level, the pilots' teams, who flies each slot and the mode. See N1, N2, N5. |
| `client-gdx` | Only test sources: `RenderProbe.renderCrew`, `GameRenderTest.aMotherShipFlownByTwo…` | Still thin. No main code changed. See N6. |
| `format` | Nothing in code. A new level file of version 10 (`FormatVersion.LEVEL = 10`) | No format change, as the ADR says. The file is a battle level only, with two `enemy-carrier` mother ships on teams 0 and 1. `TeamLevelsTest` holds the claims made about it. |
| `ai`, `session`, `editor-core`, `desktop`, `lab`, build, `archtest` | Unchanged | No file under `archtest/`, `build-logic/` or any `*.gradle.kts` is in the diff. No rule is turned off or weakened. `moduler.md` needs no change. |
| Documents | `0117`, `granssnitt.md` (`MatchSetup`, `MotherShipState`, new `Crew`), `material.md`, `krav.yaml` (FX_R03.13 `pågår`), generated tables | The ADR is in the same commit as the api change (FX_R18.25). FX_R03.13 is `pågår`, not `klar`, and waits for the human check, as rule 1 requires. See B1, B2, N3. |

## Findings

### B1 (Brist): the crew checks are not in `Simulations.check`'s Javadoc or the `Simulations` row

**What.** The ADR says "`Simulations.check` names each crew it cannot seat" and lists seven cases. `LevelRules.crews` makes all seven (`LevelRules.java:355-395`). But:

- the public Javadoc of `Simulations.check(MatchSetup)` (`Simulations.java:63-102`) lists every other thing it refuses and says nothing of crews;
- the `Simulations` row in `granssnitt.md` gained "since W9b … reports rules that name one weapon the match does not have (`0113`)" for part B, but nothing for part F.

The `MatchSetup` row does say "checked by `Simulations.check`", but not what is checked.

**Why it matters.** An editor or menu author learns what makes a crew unseatable only by reading `LevelRules`. This is the same gap as part E's N2, and part E closed it.

**Fix.** Add one sentence to `check`'s Javadoc. It should cover: a crew names a mother ship of the level, no ship twice; at least one post taken, not one slot at both; each slot a player's, aboard one ship only, on the ship's team (`docs/adr/0117`). Add "and the crews (`0117`)" to the `Simulations` row.

### B2 (Brist): `Destroyed` is widened for the crew, and in Strid it scores a point per crew member

**What.** When a crewed mother ship breaks up, `MotherShips.breakUp` emits a `SimEvent.Destroyed` for each crew slot (`MotherShips.java:757-772`):

- with `cause = DamageCause.WAVE`;
- placed at the mother ship's centre;
- for a ship that was already `destroyed` since the match began, and whose hull never ran out.

`SimEvent` is frozen at the W4 gate. `Destroyed`'s Javadoc says "A ship's hull ran out and it was destroyed" (`SimEvent.java:225-226`). The `SimEvent` row in `granssnitt.md` does not mention the new case. The ADR's header lists the api changes but not this one, and its text says only "as if their own ship were destroyed by the one who destroyed the core". It does not mention the event or its cause. When `0090` widened `Respawned`, it updated the Javadoc and the row. That is the precedent.

There is a consequence in play, which I found by reading the code; I did not run it:

- `TeamPlay.kills` gives a Strid `KILL` point for each `Destroyed` whose `by` is a player of another team (`TeamPlay.java:375-385`).
- It runs after `motherShips.step` on the same list of events (`World.java:611`, `:621`).
- `by` is `coreBy[m]`, the slot that destroyed the core (`MotherShips.java:461-463`, `:737`).

So destroying a crewed mother ship gives the destroyer's team one point per crew member: two with a full crew. Destroying an uncrewed one gives none.

ADR question 4 asks "What should losing a crewed mother ship score: a life each, as now, or a point to the other team?" Its premise is that no point is given now. But the code already gives points, per crew member. No test holds either reading. `CrewedMotherShipTest` plays a `DUEL`, and the game test never destroys the ship.

**Why it matters.** The customer will answer question 4 at the human check from a false premise. A client reader of `Destroyed` (`GameView.java:384`, the explosion style of a player's ship) gets an event that its Javadoc says cannot happen.

**Fix.**
- In `Destroyed`'s Javadoc and the `SimEvent` row, say that it also comes for each player aboard a mother ship that breaks up: where the ship was, booked on the one who destroyed the core, cause `WAVE` (`0117`).
- In `0117`, state the cause, and correct question 4 to say what Strid scores now.
- Add a test in a team battle: a crewed ship lost to the other team gives that team its points (or none, if the customer prefers that, and then change `kills`).

### B3 (Brist): `Turrets.bears` is unused

**What.** `Turrets.bears(int, double)` (`Turrets.java:231-235`), new in this commit, has no caller in main or test code (`grep -rn "bears("` finds only the declaration). A commanded turret's limit to its view is applied in `turn(t, aim)`, not here.

**Why it matters.** FX_R18.11 and CLAUDE.md ("Inget i förväg") forbid code nothing uses.

**Fix.** Remove it.

### N1 (Notering): re-deriving crews on playback is sound, but it ties the recording's meaning to `Crews`

A recording does not carry the crews. `DuelRecording.play` gives the setup `Crews.of(level, pilots, flown, mode)` from the setup line (`DuelRecording.java:363-376`), as `GameMatch` does when it records (`GameMatch.java:236`, `:264`).

I judge this sound for two reasons:

- `Crews.of` reads only what the header holds: the level, each pilot's team, the `flown` word of each slot (`person` from both sides), and the mode.
- `play` refuses a recording made with another program version, level or data (FX_R18.23, `DuelRecording.java:288-290`). So the policy cannot change under a recording that is accepted.

`CrewedMotherShipGameTest` plays a crewed recording back to its `endHash`. The crew is in the hash when one exists, so a playback without crews would differ. This is the same choice as `0113`, where the simulation re-derives each pilot's arms from the rules.

**Condition.** If the customer answers question 1 with "chosen in the setup", the crews no longer follow from the header. They must then be written in the setup line, which is a change to the recording's content and needs its own decision. Neither the ADR nor `DuelRecording`'s class Javadoc (which lists what the header names) says that crews are derived and not recorded. Only `Crews`' Javadoc does. **Suggestion:** one sentence in `DuelRecording`'s Javadoc, and a line under question 1 in `0117`.

### N2 (Notering): "where a seat is" is decided in `GameView` alone

`GameView.focus` and `inPlay` (`GameView.java:1020-1054`) make a seat aboard a mother ship follow that ship, for the camera, the shared view's bounds, the sound's listener and the HUD. Other readers in `client-core` still treat a crew seat as out of play, with its ship at its old start point:

- `SharedFrame.under` (`SharedFrame.java:180`): in a shared screen, the crewed ship is not kept clear of the displays and the radar;
- `Radar.nearestEnemy` (`Radar.java:401-405`): no enemy arrow for the crew;
- `MusicMood.situation` (`MusicMood.java:110`): the crew count as not in a fight.

None of this is wrong by the ADR, which does not mention them, and none of it breaks a rule. But the rule now lives in one class while five others ask the old question. **Suggestion:** move `aboard`, `focus` and `inPlay` into a small internal class (for example `Seats`), and let the other readers use it. Or list in `0117` what the crew deliberately do not get, so that the W9b human check knows what to look for.

### N3 (Notering): the `MatchSetup` row's status column does not cover W9b's additions

The `MatchSetup` row's status column ends at "W8's additions … frozen at the W8 gate (`0098`)". W9b's `Pilot.armedBy` (`0113`) and now `crews`/`withCrews` (`0117`) are described only in the description column. The status of `withCrews` (frozen or not) is therefore not stated. The new `Crew` row says "not frozen". **Suggestion:** add "W9b's additions (`0113`, `0117`) not frozen" to the status column, as the `SimEvent` row does for `WentThrough` and `BrokeOff`.

### N4 (Notering): two test gaps

- **"A player aboard two ships"**, which the ADR lists, is the one crew check that `theCheckNamesEachCrewItCannotSeat` does not exercise. Its test level has one mother ship (`CrewedMotherShipTest.java:280-302`), so the branch at `LevelRules.java:385-387` is never run.
- **"A crew is in the sum."** `aCrewedMatchRunsToTheSameStateTwice` turns the gunner's aim the other way and asserts that the hash differs (`:258-269`). But the turrets' barrels follow the aim, and `Turrets.hash` already sums each barrel (`Turrets.java:475`). So the assertion would pass without the three crew lines in `MotherShips.hash`. To isolate it, compare two runs that differ only in the aim while no turret can turn, or test that a crewed and an uncrewed match with no input differ at tick 0.

Also, the game test detects "a turret fired" by a shot with owner -1 within `radius + 150` of Västra (`CrewedMotherShipGameTest.java:86-93`). It would also count Östra's turret shots landing near Västra. The ADR says a planted fault (fire held and ignored) fails it, so it works today. The `TurretFired` event, which the sim test uses, would be exact.

### N5 (Notering): two layout numbers in client code

- `MotherMarks.AIM_REACH = 120` e (`MotherMarks.java:38`) sets how far past the rim the gunner's aim is drawn.
- `GameView` widens a crew seat's view to `radius + cameraFightDistance / 2` (`GameView.java:548`).

Both are presentation, not play, and they sit beside the module's other named mark constants (`BARREL`, `RADAR_MARK`). The `/ 2` is unnamed. If the human check asks for a wider or narrower crew view, that change is a code change. **Suggestion:** name the share, or make it a `camera.*` tuning value when the tuning format next changes.

### N6 (Notering): the reference image is not in the tree

`GameRenderTest.aMotherShipFlownByTwoShowsItsHelmsColourAndItsGunnersAim` asserts `game-crew.png`. The image is not in the commit or the tree (`find` gives nothing), so `check` fails until the `golden` commit after `bildgranskare`. That is CLAUDE.md's order, as in parts D and E (part E's N5, answered by `1523d242`).

Smaller points, not counted as findings:

- `docs/material.md` puts `moderskeppen` before `mankarusellen`. The table is otherwise alphabetical.
- `Crews.of` has no `@param level` (package-private, so the build does not require it).
- `MotherShips` and `Turrets` write `java.util.Arrays.fill` fully qualified.

## What I checked

- **ADR against code.** Apart from B2's points, what `0117` says matches the code:
  - the seven checks (`LevelRules.crews`), run only when the earlier checks pass;
  - the crew's own ships destroyed at start with lives kept and no wait (`MotherShips.crew`), and kept out by `Respawns` while aboard (`Respawns.java:79-82`);
  - the helm's turn, capped at the class's rate, or its pointing turned toward as fast, and its throttle as a share of top speed, only while the engine part stands (`MotherShips.java:485-496`);
  - one aim, set by pointing or turned at the fastest turret's rate (`steer`, `fastestTurret`);
  - each turret turns toward the aim within its view and fires only while the trigger is held and the barrel is within `turretAimTolerance` (`Turrets.java:262-275`);
  - no gunner: turrets aim themselves (`commandAim` NaN); no helm: the behaviour runs;
  - on break-up, each crew member loses a life, is placed at the centre and comes back after `respawnDelay`, as `Combat.wreck` does (`Combat.java:925-929`);
  - the policy in `Crews.of`: team modes only, people only, slot order, helm first, one person at the helm.
- **Frozen interfaces.**
  - `MatchSetup` (frozen at W5, with ADR'd additions since): the new component is last, the old canonical constructor is kept with Javadoc, and `withCrews` is the only way to add crews. Every caller in the tree compiles unchanged. I found no record pattern on `MatchSetup` that a new component would break.
  - `MotherShipState`: not frozen, constructor kept.
  - `WorldView.motherShips()` (frozen at W8): unchanged.
  - `SimEvent`: no new type, but see B2.
- **Public Javadoc.** `Crew`, its components and `NONE`; `MatchSetup.crews`, the kept constructor and `withCrews`; `MotherShipState`'s three components, the kept constructor and `aboard`. All are documented and readable without the implementation, except B1 and B2.
- **Logic in `client-gdx`.** None. Only `RenderProbe` and `GameRenderTest` changed.
- **Tuning in code.** The helm and gunner use the class's `turnRate`, `maxSpeed`, `engineForce`/`mass`, each part's `turnRate` and `tuning.turretAimTolerance`/`respawnDelay`. No new number in `sim`. See N5 for the client.
- **Determinism.** I searched the diff for `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, `System.out`, threads and `@Disabled`. In main code `Math` appears only in `client-core`, where it is allowed. `NaN` in `MotherShipState.aim` compares equal in the record's `equals`, as records use `Double.compare`.
- **Recording.** See N1. `flown` is the same list in `GameMatch` (recorded) and `DuelRecording.play` (`person` for a person).
- **`./gradlew quick`** in the worktree: exit 0, `kravCheck: 414 requirements, 273 done, 367 cited by tests`, 2 min 9 s. The build was partly cached and other work ran on the machine, so this says nothing about the 90 s limit.
- Everything above is from reading the code, except `quick`. B2's scoring follows from the order of `World.step` and the code of `TeamPlay.kills`. I did not run it.

## Not checked

- The lab's state sum, which `0117` says is unchanged. I did not run `./gradlew labb`. By reading, `MotherShips.hash` adds nothing when `crewed` is false, and the lab has no setup.
- That the planted fault (a gunner's fire held and ignored) fails the game test.
- How flying a mother ship by two feels or looks. That belongs to `flyglabb-domare`, `bildgranskare` and the W9b human check.

## Round 2

Reviewer: `arkitekturvakt`. Reviewed: commit `f02b093e` against `071c18a1` (detached worktree), with the section "Reviews of part F" of `docs/adr/0117`.

### Verdict

No Hinder. All three round-1 Brister are closed. The fix for the flight lab's B2 (the gunner is credited with what the turrets destroy, via `Combat.slotOf`) brings two new Brister. Both are about the `by` slot reaching readers the fix did not update.

- **R2-B1:** the `by` of `Damaged`, `Destroyed` and `ObjectDestroyed` can now be a gunner, whose own ship is out of play. Their Javadoc and the `SimEvent` row still say "the ship that caused it".
- **R2-B2:** `MatchStats` now books a gunner's hits and kills but none of the gunner's shots. The results table and the saved profile will show more hits than shots fired.
- Three Noteringar.

`./gradlew quick` passes.

### Round-1 findings

| Finding | State | What I checked |
|---|---|---|
| B1: crew checks not in `check`'s Javadoc or the `Simulations` row | **Closed** | `Simulations.java:92-96` names all seven checks. I compared them one by one with `LevelRules.crews` (`LevelRules.java:355-401`) and they match. The `Simulations` row ends "and each crew it cannot seat, by its index (`0117`)". |
| B2: `Destroyed` widened without saying so; Strid scores per crew member | **Closed** | `SimEvent.java:226-229` says it, and the `SimEvent` row says it. `0117` states the rule and the cause ("by its wave"), and question 4 now gives the true premise. `inStridBreakingUpACrewedMotherShipScoresAPointForEachOfItsCrew` checks 2, 1 and 0 points. One small point is left over: see R2-N1. |
| B3: `Turrets.bears` unused | **Closed** | It is removed. `grep -rn "bears("` over the tree finds nothing. |
| N1: crews derived, not recorded | **Closed** | `0117` has a paragraph on it, with the condition for question 1. The call site has a comment (`DuelRecording.java:375-376`). The comment is not in the class Javadoc, but that is enough. |
| N2: "where a seat is" lives in `GameView` | Open, noted | Unchanged, as the ADR says. |
| N3: `MatchSetup` row status | Open, noted | Unchanged. |
| N4: test gaps | **Closed** (two of three parts) | `theCheckNamesEachCrewItCannotSeat` now has a level with two mother ships and checks "aboard another mother ship". `aCrewedMatchRunsToTheSameStateTwice` now swaps the posts with no input and asserts the same heading and aim but a different sum, so the posts are in the sum on their own. `aMatchWithoutCrewsSumsAsBeforeThem` pins the reference sum `0x3f354362c124d271`. Still open: the game test's turret-shot detection by distance. |
| N5: layout numbers in client code | Open, noted | Unchanged. |
| N6: reference image missing | **Closed** after the reviewed commit | `bf3854c2` (`golden`) adds `game-crew.png`. That is the order CLAUDE.md asks for. |

The `LevelRules.crews` change keeps the checks deterministic. It walks posts with an `int[]`, and `aboard` is a `List`. It also fixes the double naming (flight lab N2) without hiding "aboard another mother ship" when the posts differ. `Combat.slotOf` went from `static` to an instance method. It reads only `motherShips`' arrays and adds no static state. `carrierOf` is a linear walk, but it only runs when a hit or blast happens. No file under `archtest/`, `build-logic/` or any `*.gradle.kts` is in the diff.

### R2-B1 (Brist): the `by` of three frozen events now names a gunner, and their Javadoc does not say so

**What.** `Combat.slotOf` (`Combat.java:857-868`) now turns a turret's shot into the slot of the gunner of the mother ship that carries it. It is used for:

- a ship hit (`hurt`, `:665`), which gives `Damaged.by` and, at the end, `Destroyed.by`;
- a loose object or part hit (`hurtObject`, `:534`), which gives `ObjectDestroyed.by` and `MotherShips.coreBy`;
- an exploding shot's blast (`:543`, `:554`), and so the wave's `by` and everything the wave hurts.

The frozen records' Javadoc still says:

- `Damaged.by`: "the slot of the ship that caused it, or -1 when no ship did" (`SimEvent.java:207`);
- `Destroyed.by`: the same (`:233`);
- `ObjectDestroyed.by`: "the slot of the player whose shot destroyed it, or of the ship it hit…" (`:186`).

A gunner's ship is out of play while aboard. So `by` now names a slot whose ship caused nothing and fired nothing.

The `SimEvent` row in `granssnitt.md` gained only the crew's own `Destroyed` (R1 B2). The ADR says it in the text ("a ship they destroy is booked on the gunner"), but it is not in the header's list of api changes (R2-N1).

**Why it matters.** This is the same kind of gap as round 1's B2, on the same frozen interface, made by the fix for it. Readers outside `sim` already act on `by`:

- `TeamPlay.kills` (intended);
- `MatchStats` (R2-B2);
- `RivalBot`'s grudge (`RivalBot.java:91-96`). It now holds a grudge against a gunner, and `DuelBot.grudged` passes over that while the gunner's ship is destroyed, so it is harmless.

A reader learns that `by` can name a gunner only by reading `Combat`.

**Fix.** Add one sentence to the `by` of `Damaged`, `Destroyed` and `ObjectDestroyed`, for example: "since W9b, for a turret of a crewed mother ship, its gunner (`0117`)". Add the same to the `SimEvent` row.

### R2-B2 (Brist): a gunner gets hits and kills in the stats but no shots

**What.** `MatchStats` (`session.api`) counts:

- shots from `SimEvent.Fired` only (`MatchStats.java:63`);
- hits from `Damaged` with cause `SHOT` and `by >= 0` (`:64-70`);
- kills from `Destroyed.by` (`:72-78`).

A turret emits `TurretFired`, never `Fired` (`Turrets.java:280`). After R2-B1, its hits and kills are booked on the gunner. So a player who spends a match at the guns finishes with 0 shots fired and N hits.

The numbers go to the results table (`GameFlow.java:2470-2473`). They are also added to the player's saved profile (`GameFlow.java:1081-1085`) and shown as "shots fired / hits" (`profile.stats2`, `:1928`).

`MatchStats`' class Javadoc promises that it "books every shot, hit and destroyed ship on the right player (FX_R06.09)". Before the fix, the turrets' hits went to no one, which was at least consistent.

No test covers a gunner's stats. I found this by reading the code; I did not run it.

**Why it matters.** It is a public promise of `session.api` that is now broken. The broken numbers are written to a file that lasts beyond the match.

**Fix.** Choose one, and state it in `0117` with a test:

- book a crewed ship's `TurretFired` on its gunner in `MatchStats`. `WorldView.motherShips()` gives the gunner and each part's `id`.
- or leave the turrets' hits and kills out of a gunner's stats. Only the Strid point follows the gunner.

### R2-N1 (Notering): the ADR's header still lists only the new records

`0117`'s status line says "Changes `sim.api` (`Crew`, `MatchSetup.crews` and `withCrews`, `MotherShipState.helm`, `gunner`, `aim` and `aboard`)". The widening of the frozen `SimEvent.Destroyed` and the new meaning of `by` (R2-B1) are only in the text. The header is where a reader checking frozen interfaces against FX_R18.25 looks first. **Suggestion:** add "and widens `SimEvent.Destroyed` and the `by` of `Damaged`, `Destroyed` and `ObjectDestroyed`".

### R2-N2 (Notering): edges of the gunner's booking that the ADR does not mention

- **A team's mother ship parts are spared by crewed turrets but not by uncrewed ones.** `MotherShips.absorb` spares a part from a `by` of its own team unless friendly fire is on (`MotherShips.java:437`). A crewed ship's shots and blasts now carry the gunner as `by`, so they spare another mother ship of the same team. An uncrewed turret's carry -1 and do not. A turret's shot skips only its own carrier (`Combat.java:483`). This matters only on a level with two mother ships on one team. Moderskeppen has one per team.
- **Shots in the air when the ship breaks up go to no one.** `breakUp` clears `gunner[m]` (`MotherShips.java:777`), so `slotOf` gives -1 for them. That is a fair choice, but "what a crewed ship's turrets do is the gunner's" reads as if it covered them too.
- **A crew member lost to no one counts as an own crash.** When the core is lost to the computer (a turret of the computer's, a rock, a computer fighter), the crew's `Destroyed` has `by = -1`. `MatchStats` then counts it in `crashes`, which the profile shows as own crashes (`MatchStats.java:76-77`). This dates from round 1 and only became visible with R2-B2.

**Suggestion:** one line each in `0117`, or fold them into the answer to R2-B2.

### R2-N3 (Notering): the game test's turret-shot detection

Round 1's N4 third point is unchanged (`CrewedMotherShipGameTest.java:86-93`). The sim test `aGunnersTurretFiresNoMoreShotsAtOnceThanItsWeaponAllows` also counts by `owner() == -1`, but on a level with no other turret, so it is exact there.

### What I checked in round 2

- **The diff `071c18a1..f02b093e`.** Every main-code hunk:
  - `Combat.slotOf`, `MotherShips.gunnerOf`, `LevelRules.crews`, `Turrets` (the removal), `Simulations` and `SimEvent` Javadoc, `DuelRecording`;
  - the level description and its claim in `TeamLevelsTest`;
  - the two `granssnitt.md` rows, the ADR's new and changed text, and `matris.md`.
- **Who reads `by` and acts on it.** I grepped for `.by()` in `sim`, `session`, `ai` and `client-core` main code. I also followed `slotOf` through `hurt`, `hurtObject`, `setOff`, `MotherShips.absorb` and `lose`, `Explosions` and `Waves`.
- **Docs against code.**
  - The `check` Javadoc against `LevelRules.crews`: they match.
  - The `Destroyed` Javadoc against `MotherShips.breakUp` (`:762-775`): they match.
  - ADR question 4 against `TeamPlay.kills` and the new test: they match.
- **Tests read.** I read the new tests in `CrewedMotherShipTest` (`:246-560`), with the round-1 N4 points in mind.
- **Determinism.** The diff adds no `Math.`, `HashMap`, `HashSet`, `Set.of`, `Map.of`, threads or non-final statics to main code. Every `Math.` it adds is in test code.
- **`./gradlew quick`** in the worktree: exit 0, `kravCheck: 414 requirements, 273 done, 367 cited by tests`, `BUILD SUCCESSFUL in 3m 50s`. Other work ran on the machine, so the time says nothing about the 90 s limit. No rule is turned off or weakened.
- **Not run:** R2-B2's numbers and R2-N2's edges come from reading the code. I did not run `labb`, so I did not check the reference sum against the parent myself. The test asserts it, and the flight lab reports it.
