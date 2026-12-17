# W9b part A: architecture review (side thrusters, FX_R03.14)

Reviewer: `arkitekturvakt`. Reviewed: commit `6cf2b6bd` on top of `5bd2d566` (branch `w9b-a`), with `docs/adr/0112`. Written in English at the customer's request.

## Verdict

No Hinder. The interface changes are built the way earlier waves built theirs: old constructors kept, a format version with a migration and a sample in the old version, null by design listed in both places. Module boundaries and the determinism rules hold. Two things in the decision note are not true as written, and one Javadoc lags behind the meaning it now has. These are Brister to fix in the part.

## State per module

| Module | What changed | State |
|---|---|---|
| `sim` | `PlayerInput` bits 4 and 5, `ShipState.side`, `Ships.side`/`sideSpin`, `turnBySideThrusters`, `sidePush`, fuel in `Abilities`, reset in `Respawns`, landed case in `World` | StrictMath throughout; no new collections; fixed order in the state sum; the only way in is still `PlayerInput` |
| `format` | Ship format 6, `ShipDef.sideThrusters`, `SideThrustersDef`, `ShipV5ToV6`, checks, `MAY_BE_NULL` | Migration and v5 sample present (the sample is the shipped `enemy-carrier.json`, which I compared field by field: same) |
| `client-core` | `Action.SIDE_LEFT/RIGHT`, `PadControl.DPAD_LEFT/RIGHT`, mapping, settings texts, `Particles.emitSideExhaust` | Logic stays here; `Math` is allowed in this module |
| `client-gdx` | Two lines in `GdxGamepads` that report the d-pad | A thin adapter, no game rules |
| build, `archtest` | Unchanged | No rule removed or weakened (no file under `archtest/` or `build-logic/` in the diff) |

## Findings

### B1 (Brist): the claim that "every sum of before W9b holds" is false for every match with a scout

- **Where:** `sim/src/main/java/net/force2dev/fysix2/sim/internal/Ships.java:521-525`; `docs/adr/0112-w9b-part-a-side-thrusters.md:35`; the commit message ("and so are the state sums of before").
- **What:** `side` and `sideSpin` are mixed into the sum for every class that *has* side thrusters, even when they never fire. The scout now has them, so any match where a scout flies gets a new sum, though nothing moves differently.
- **Measured** (my own probe in a scratch worktree, since removed): two medium duel bots on scouts, Månringen, Modern, 20 s, seed 0. At `5bd2d566` the sum is `0x6e16849a31fcec0e`, and at `6cf2b6bd` it is `0x75c27c480fc5bf0e`. Ship 0's x is `6045.20345499431` in both, so the motion is identical and only the sum's coverage changed. The two recorded reference sums (`DeterminismTest`, flight lab, no class; `MatchDeterminismTest`, fighter) do not move, and I ran both and they pass. That is why nothing caught it.
- **Why it matters:** the plan (`docs/genomforandeplan.md:361`) asks that "referenssummor som rör sig förklaras exakt i beslutsnoteringen". The note says no sum moves, and a later reviewer or a cross-platform comparison with scouts would trust that.
- **Fix:** either (a) mix the two values only when either is non-zero (`side[i] != 0 || sideSpin[i] != 0`). That keeps every earlier sum, including the scout's when the thrusters are unused, and is still deterministic. Or (b) keep the code and correct 0112 and the commit text: "every sum of a match without the scout holds; with a scout the sum changes even when the thrusters are not used". Option (a) matches what the note promises.

### B2 (Brist): `docs/arkitektur/granssnitt.md` still says the d-pad has only up and down

- **Where:** `docs/arkitektur/granssnitt.md:74`, the `PadControl` row: "… Back, Start, the d-pad up and down".
- **What:** the `InputMapper` row (line 60) mentions `DPAD_LEFT`/`DPAD_RIGHT`, but the row for `PadControl` itself was not updated. CLAUDE.md requires `granssnitt.md` to follow an `api` change.
- **Fix:** "… Back, Start, the d-pad up and down, and since W9b left and right (`0112`)".

### B3 (Brist): `ShipState.turnRate` changed what it covers, and its Javadoc does not say so

- **Where:** `sim/src/main/java/net/force2dev/fysix2/sim/api/ShipState.java:11` ("current rotation in radians per second, counter-clockwise positive"); `Ships.java:501` reports `turnRate[i] + sideSpin[i]`; `docs/adr/0112…:33` says it is "the whole turn, the pilot's and the thrusters'".
- **Why it matters:** this is a frozen `api` record, and 0112:43 says "nothing that was there changes meaning". The new meaning is a reasonable reading of "current rotation", and the client's extrapolation (`SceneBuilder.java:143, 735`, `GameScene.java:278`, `Lights.java:103`) needs exactly the whole turn. But a reader of the `api` must not need the implementation to know it.
- **Fix:** extend the `@param turnRate` text: "the whole turn: the pilot's and, for a class with side thrusters, theirs (docs/adr/0112)".

### N1 (Notering): a new record component is a changed shape, not an addition "in the sense of 0034"

- **Where:** `docs/adr/0112…:43`; compare `docs/adr/0098-what-the-w8-gate-freezes.md:285`: "A changed shape is a decision of its own."
- **What I checked:**
  - **Record patterns:** there is no record deconstruction pattern on `ShipState` anywhere in the repository, and nothing outside `Ships.state` builds one in main code (all other `new ShipState(` calls are in `client-core` tests, through the kept 8- and 9-value constructors).
  - **Binary compatibility:** the 9-value signature survives, so it stays compatible.
  - **`equals`/`hashCode`:** they now include `side`. Nothing in main code compares `ShipState`s for equality.
  - **Serialisation:** no file holds `ShipState`. The replay writes `PlayerInput.buttons()` as one number (`session/…/Replay.java:132`), and `Ghost` and `MatchStats` read single fields.
- **Why it matters anyway:**
  - A record pattern `ShipState(var x, …)` written against the old nine components would no longer compile. 0034's list of additions (constants, queries) does not cover that.
  - W10's planned "världens läge begränsat till synfältet" will serialise ship state. Its codec must carry `side`, or remote clients draw no side exhaust.
- **Suggestion:** word 0112:43 as 0069 and 0080 did ("a changed shape, decided here; old constructors kept"). Then add a line to the W10 notes: a network codec for `sim.api` records names its fields, never positions. A build rule for record patterns is not cheap with ArchUnit (patterns compile to `instanceof` plus accessor calls), so I do not propose one.

### N2 (Notering): "one ship version for the wave" is sound, given two conditions that should be written down

- **Where:** `docs/adr/0112…:19`; `format/…/internal/JsonCodec.java:34` (`FAIL_ON_MISSING_CREATOR_PROPERTIES`).
- **What:**
  - **Missing fields are refused.** The codec refuses a missing field, so a later part (C's directional shield, G's ship editor) that adds a component to version 6 makes every version 6 file written before it unreadable until that file gains the field. Today that is only `assets/data/ships/scout.json`.
  - **No player files exist yet.** No player-written ship files exist before part G.
  - **No release from the branch.** The W9 playtest build comes from `w9`, not `w9b`.
  - **Precedent.** This matches level format 9 and tuning format 8 and 9.
- **Conditions to state:**
  1. Version 6 is not frozen until W9b's gate, and nothing is shipped from `w9b` before then.
  2. A later part extends `ShipV5ToV6` and rewrites the version 6 files in the repository. It does not add `ShipV6ToV7`.
  
  The `ShipDef` row in `granssnitt.md:31` gives no status for version 6. Adding "version 6 in W9b, one version for the wave, not frozen" would make condition 1 visible.

### N3 (Notering): the reflection helper in the settings test works but is brittle

- **Where:** `format/src/test/java/net/force2dev/fysix2/format/AccessibilitySettingsFormatTest.java:45-68`, used at line 90.
- **What:**
  - **It passes.** I ran it and its 3 tests pass. It rebuilds `SettingsDef` through its canonical constructor found by reflection, swapping only `players`.
  - **Brittle in two ways.** Each later W9b part that adds an action (part F's two-seat mother ship is likely to) must extend a list hard-coded as "keys of W9b". And reflection plus a wrapped `IOException` hides what the test means.
- **Suggestion:** remove the keys from the shipped JSON as a tree (Jackson is already on the format test class path) and read the result with `Formats.readSettings`. That keeps the comparison in the format's own path, needs no reflection, and could take the list of "keys added after W8" from one constant.
- **New settings version:** no new settings version is needed, and I checked why. The format does not validate action names (`DataChecks.java:548-561`). `InputMapper` skips unknown names (`InputMapper.java:98-117`). `SettingsEditor.withMissingKeys` fills missing ones for keyboard players, both from the settings file (`GameFlow.java:198`) and from a profile (`GameFlow.java:886`). The shipped keys O, P, Z and C collide with no other shipped binding.

### N4 (Notering): the replay sentence in 0112 says more than the replay allows

- **Where:** `docs/adr/0112…:21` ("a recording of before W9b reads as it did"); `session/…/api/Replay.java:91-104`.
- **What:** the button encoding is unchanged, which is true. But a recording made by another build is refused by `requireMatches` (build, level checksum, data checksum), so no recording from before W9b plays in this build anyway.
- **Suggestion:** "the replay's button field is unchanged; bits 4 and 5 are new values in it".

### N5 (Notering, for `flyglabb-domare`): two physics details the note's wording does not cover

- **Fuel during a burst.** `sim/…/internal/Abilities.java:101-106`: during an afterburner burst (`burst[i] > 0`) the side thrusters burn no fuel, since their share is added only inside `burst[i] == 0`.
- **The cap on the turn.** 0112:25 and :51 say the turn is "never faster than the class's full turn rate". That holds for `sideSpin` alone. With the pilot steering the same way, `ShipState.turnRate` can reach twice the class's rate. `SideThrustersTest.theTurnFromTheThrustersIsNeverFasterThanTheClassesTurnRate` (line 154) tests only without steering.

Both are game decisions, not architecture. Word the note precisely or change the code.

### N6 (Notering): no flight-lab scene

`docs/genomforandeplan.md:361` asks for "flyglabbets scener för de nya föremålen" for deliveries 2, 3, 5 and 6. Side thrusters are not a new object, so the sentence may not apply, but the commit adds no lab scene and 0112 does not say why. Leave this to `flyglabb-domare`.

## What I checked

- **The diff and the notes.** I read the whole of `git show 6cf2b6bd`, ADRs 0112, 0111, 0034 and 0098 (the freeze rules), and the W9b and W10 sections of the plan.
- **Uses of the changed types.** `new ShipState(` and record patterns across the repository; every main-code consumer of `ShipState.turnRate`; the step order in `World.advance` (steer, then abilities with the dry zeroing, then `moveShip`). The side push is zeroed before it is used on an empty tank and while landed.
- **Serialisation.** `Respawns` resets both new arrays. Nothing copies ship arrays (no checkpoint snapshot). `Replay`, `Playback`, `Ghost` and `MatchStats` hold no `ShipState`.
- **Settings and the codec.** Settings loading and key filling; the shipped key table for collisions; `JsonCodec`'s strictness.
- **Javadoc.** Present on every new public type, constant, constructor and method in `api`, and on `ShipV5ToV6`.
- **Documents.** ADR present; `granssnitt.md` rows for `PlayerInput`, `ShipState`, `ShipDef`, `FormatVersion` and `InputMapper` updated (`PadControl` row not updated, B2); migration and v5 sample present; requirement files regenerated. No module dependency changed, so `moduler.md` is not due.
- **Run** in my own detached worktree at `6cf2b6bd`, targeted tasks only, since removed and pruned:
  - `:archtest:test`: 27 tests, 0 failures.
  - `:format:test` for `SideThrustersFormatTest`, `NullsTest`, `AccessibilitySettingsFormatTest` and `JsonCodecMigrationTest`: all pass.
  - `:sim:test` for `SideThrustersTest` (6) and `DeterminismTest` (3): pass.
  - `:ai:test` for `MatchDeterminismTest` (2): pass.
  - The scout probe for B1, at both commits.

## What I did not check

- `./gradlew quick` or `check` as a whole: forbidden here, so I ran targeted tasks only.
- Render tests and images of the side exhaust.
- The d-pad on a real gamepad.
- How the thrusters feel.
- `client-core` tests (`InputMapperTest`, `ParticlesTest`): I read them but did not run them.
- The lab (`./gradlew labb`).
- Whether a shipped level or mission makes enemies fly the scout: a search for `"scout"` under `assets/` finds only the class file and the English texts.

## Round 2 (441bfe4e)

Reviewed: commit `441bfe4e` on top of `6cf2b6bd`, the builder's answer to round 1, with the new text of `0112` and the changed rows of `granssnitt.md`. Narrow scope: each round 1 finding, the new wording on frozen shapes against `0098` and `0034`, and what the fixes themselves bring.

### Verdict

No Hinder and no Brist. B1, B2 and B3 are fixed, and I measured B1 again. N1 to N6 are answered. Two new Noteringar, N7 and N8, need no change before the part goes on.

### Round 1 findings

| Finding | Answered? | What I saw |
|---|---|---|
| B1, the state sum with a scout | **Yes, measured** | `Ships.java:528` mixes `side` and `sideSpin` only while either is not zero (fix (a)). My probe is the same file as in round 1: two medium duel bots (seeds 0 and 1) on scouts, Månringen, Modern, the shipped weapons, 20 s, setup seed 0. I ran it in my own detached worktrees. At `441bfe4e` the sum is `0x6e16849a31fcec0e` and ship 0's x is `6045.20345499431`. At `5bd2d566` I ran it again and got the same sum and x. Unused thrusters can never make `sideSpin` non-zero: it starts at 0, the stop branch keeps 0 at 0, and the new clamp (`Ships.java:430-432`) always lets 0 through, because the pilot's `turnRate` stays within ±the class's rate while `sideSpin` is 0 (`PlayerInput` refuses a `turn` outside [-1, 1], and `steer` is the only place that sets `turnRate` apart from `Respawns`). The text in 0112 ("The state sum") now matches the code. |
| B2, `PadControl` row | **Yes** | `granssnitt.md:74` now says "… and since W9b left and right (`0112`)". |
| B3, `turnRate` Javadoc | **Yes** | `ShipState.java:11-12` says it is the whole turn, the pilot's and, for a class with side thrusters, theirs (`0112`). The `granssnitt.md` row for `ShipState` says the same. |
| N1, a changed shape | **Yes** | 0112 ("Frozen interfaces") now calls `side` a changed shape decided here (`0098`) and names the record pattern risk. That is `0098:285`'s rule ("A changed shape is a decision of its own"), worded as `0069`/`0079` did. I searched again: there is still no record pattern on `ShipState` (`instanceof`/`case ShipState(` or a typed deconstruction) anywhere in the repository. The W10 codec condition is in 0112. It is not in the plan's W10 section, so a W10 builder finds it only through 0112. I leave that as advice and do not require it. |
| N2, one ship version | **Yes** | Both conditions are written in 0112. The `ShipDef` row of `granssnitt.md:18` says "version 6 in W9b, one version for the wave, not frozen until W9b's gate". `ShipDef` keeps three non-canonical constructors (`ShipDef.java:114, 179, 241`), so the format 5 constructor that 0112 names exists. |
| N3, the settings test | **Yes** | `AccessibilitySettingsFormatTest` now removes the keys from the shipped file as a JSON tree and reads the result with `Formats.readSettings`. There is no reflection left. It also asserts that four keys were removed, so a renamed key fails loudly. The key names are still written out in the test, which is acceptable. 3 tests pass. |
| N4, the replay sentence | **Yes** | 0112 now says the button field is unchanged and that bits 4 and 5 are new values in it. It also says an old recording is refused on playback because `scout.json` is in every duel recording's data checksum. I checked that: `DuelRecording.java:36` lists `data/ships/scout.json` among the files it sums. |
| N5, fuel in a burst and the turn cap | **Yes, in code** | During a burst the thrusters now burn their share (`Abilities.java:102-109`). The whole turn is now capped at the class's rate (`Ships.java:430-432`). Both have new tests (`theThrustersBurnTheirShareInAnAfterburnerBurstToo` and `thePilotsTurnAndTheThrustersTurnTogetherAreNeverFasterThanTheClassesTurnRate`). For classes without thrusters, all three changes leave the arithmetic exactly as it was: `x - 0.0` is `x`, and the fuel line skipped at `share == 0` was a no-op before. `MatchDeterminismTest` and `DeterminismTest` pass unchanged. Whether the values feel right is for `flyglabb-domare` to judge. |
| N6, no lab scene | **Yes** | 0112 ("No flight-lab scene") gives the reason. Whether that is enough is for `flyglabb-domare` to judge. |

### New findings

#### N7 (Notering): `PlayerInput`'s new bits are "additions in the sense of `0034`" by analogy only

- **Where:**
  - 0112, "Frozen interfaces": "The new constants of `PlayerInput` and `Action` are additions in the sense of `0034`".
  - `0034:19` counts new constants of `Action` as additions. `0098:285` says "new constants of an enum (`0034`: `Action`, `Sound`)".
  - `PlayerInput.java:46-52, 70-73`.
- **What:**
  - **Outside 0034's rule.** `PlayerInput` was frozen at the W1 gate, not by `0034`. Its `BUTTON_` values are `int` bits, not enum constants.
  - **Wider validation.** A new bit also widens `ALL_BUTTONS`, so the compact constructor now accepts bits 4 and 5, which it used to refuse. No earlier wave added a bit (`BUTTON_TETHER` was reserved since W1, `0068:50`), so this is the first time the rule is applied to `PlayerInput`.
- **Why it matters:** it matters little today, because builds must match for a replay and a match alike. But W10 sends `PlayerInput` over the network, and the same reading will be applied to the next button.
- **Suggestion:** one clause in 0112: "an addition by analogy with `0034`'s rule for `Action`. The constructor now also accepts bits 4 and 5". No code change.

#### N8 (Notering, for `flyglabb-domare`): with aim steering, the clamp can hold `sideSpin` after the thrusters stop

- **Where:** `Ships.java:382` (the aim target less `sideSpin`) together with `Ships.java:430-432` (the clamp against the pilot's `turnRate`).
- **What I read (not measured):**
  - **The pilot's turn passes the class's rate.** With aim steering, the target can be up to twice the class's rate when the thrusters turn the ship away from the aim. The pilot's internal `turnRate` can then pass the class's rate.
  - **The clamp holds `sideSpin` up.** The clamp then holds `sideSpin` at `-most - turnRate` rather than letting it settle over `settle` seconds.
  - **The two can hold each other still.** While the aim is far off, the two can hold each other still. The total stays at the class's full rate toward the aim, which is what a ship without thrusters does, and it unwinds as the nose nears the aim.
- **What the state shows:**
  - **Nothing wrong is visible.** `ShipState` shows only the total, which is right.
  - **The sum stays deterministic.** The state sum covers `sideSpin` while it is not zero, so determinism and the sum's coverage hold.
  - **Only the inside differs.** The only point is that "the stabiliser takes it away … over `settle` seconds" (0112, "The turn") describes only part of what the state does inside.
- **Suggestion:** none for architecture. `flyglabb-domare` may want a test with aim steering against the thrusters' turn (thrusters pushing away from an aim behind the ship, then released).

### What I checked in round 2

- **The commit.** I read all of `git show 441bfe4e` outside the review reports, the new 0112 in full, and the changed `granssnitt.md` rows. I compared the frozen-shape wording with `0034` (its table) and `0098` (ship format 5, `:186-207`, and `:285`).
- **A search.** I searched for record patterns on `ShipState` and for every write to `turnRate[`/`sideSpin[` in `sim`.
- **Runs.** These ran in my own detached worktrees at `441bfe4e` and `5bd2d566`, both removed and pruned afterwards. I used targeted tasks only, with no `quick`:
  - `:archtest:test`: 27, 0 failures.
  - `:sim:test`: `SideThrustersTest` 10 and `DeterminismTest` 3.
  - `:ai:test`: `MatchDeterminismTest` 2.
  - `:format:test`: `AccessibilitySettingsFormatTest` 3, `SideThrustersFormatTest` 3, `NullsTest` 1 and `JsonCodecMigrationTest` 3.
  - `:client-core:test`: `InputMapperTest` 11 and `ParticlesTest` 9.
  - All pass.
  - The B1 probe at both commits.
- **Not checked:**
  - The rest of `0111`/`0107`/the plan's changed paragraph, which is about process and not interfaces.
  - The size scaling of the point of action with a shrinking pickup, which no test or shipped pickup exercises.
  - N8 by measurement.
  - Anything that needs a screen, a gamepad or a hand on the controls.
