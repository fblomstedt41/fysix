**Verdict: no Hinder. Three Brister (B1–B3) and seven Noteringar (N1–N7).** From the architecture side, W9b's gate can be passed once B1–B3 are answered. All three are fixed in documents and need no change to a format. B3 and N1 should be settled before ship format 6, level format 10, rule format 2 and bots format 5 freeze.

# W9b gate: architecture review of the whole wave

Reviewer: `arkitekturvakt`. Reviewed: `02a1e42a` (w9b with parts A–H merged), against `f6249d33`, which is `git merge-base 02a1e42a w9`. `w9` has not moved since then. The diff is 44 commits, 235 files, +22 739/−572. I worked in the detached worktree `gate-arkitektur`. Written in English at the customer's request.

The per-part reviews (`arkitektur-a.md` … `arkitektur-h.md`) each looked at one part. This review covers what lies between the parts: the formats several parts share, `granssnitt.md` and `moduler.md` as a whole, how one part's rules meet another's, and what the freeze at this gate depends on.

## What I ran

- **`./gradlew quick` (once).** BUILD SUCCESSFUL in 3 min 25 s, on a machine loaded by the gate's `check` in another worktree, so the time says nothing about the 90 s limit. `kravCheck: 414 requirements, 273 done, 369 cited by tests`.
- **Build files and rules.** No file under `build-logic/` and no `*.gradle.kts` is in the wave's diff, so `allowedModuleDependencies` is unchanged. `archtest` has one change, an `Exemption` in `SwedishLiterals` for the folder name `"skepp"` in `GameFlow.java` (`bf71098e`, `0118`). It follows the same pattern and gives the same kind of reason as the existing `banor`, `uppdrag` and `byggblock` exemptions. No rule is switched off or weakened.
- **A script over every tracked JSON file:** every level of format 10 (18 files, including `assets/data/editor/defaults.json`, the two `client-gdx` probes and `format/src/test/resources/levels/v10/minimal.json`) has `wormholes`, and every wall material in them has `toughness`. Part D's and part E's shared version 10 is therefore whole in the tree.

## State per module

| Module | W9b in it | State |
|---|---|---|
| `format` | Four versions raised, each once for the wave: level 10 (`0115`, `0116`), ship 6 (`0112`), rules 2 (`0113`, `0114`), bots 5 (`0119`). Tuning stays 9, weapon 4, settings 3; the new side-thruster keys arrive in an old settings file through `SettingsEditor.withMissingKeys`, and the format does not change (`0112`). | Each raise has its migration, and a sample in the old version that a test reads: `levels/v9/minimal.json`, `data/v5/ships/enemy-carrier.json`, `data/v1/rules/modern.json`, `data/v4/bots.json`. Each migration refuses an old file that names a new field. Shipped files stay at their versions and are migrated as they are read; only `scout.json` (ship 6) and `bara-laser.json`/`riktad-skold.json` (rules 2) are in a W9b version. The two private Javadocs lag (N2). |
| `sim` | `Crew`, `WornWall`, `ShipState.side`, `ShipStatus.sectors`, `MotherShipState` crew, `MatchSetup.crews`, `Pilot.armedBy`, `SimEvent.WentThrough`/`BrokeOff`, two `PlayerInput` bits; in `internal`, `Wormholes`, wear in `Walls`/`Terrain`, crews in `MotherShips`, and the rules in `Rules.hash`. | My scan of the added lines in `sim`, `format`, `session` and `ai` main code found no `Math.`, `HashMap`/`HashSet`, thread, clock, `Random` or mutable static field. The only `sort` (`Walls.java:435`) sorts `Double`s by their natural order, which is a total order. The lab's sum `0x1e14f245d0ef8b0a` is reported unchanged by every part's flight lab; I did not run `labb`. |
| `ai` | The sling and the curved aim, `hard` only, the duel's bots only. | Reads `WorldView`, gives `PlayerInput`. Still reads `view.walls()`, the walls as built (N4). |
| `session` | A crewed mother ship's turret shots are counted as its gunner's in `MatchStats`. | — |
| `editor-core` | `ShipDocument` (the ship editor), `ObjectKind.WORMHOLE`, the toughness field. | Depends on `format` and `sim` as before. Its responsibility in `moduler.md` is still the level editor only (B1). |
| `client-core` | The ship tool, crews and seats, wormhole and wear marks, side-thruster actions. | — |
| `client-gdx` | Two lines that map the d-pad's left and right in `GdxGamepads`. | Still thin adapters; no game logic was added. |
| `lab` | Scenes in `WorldScene`. | — |
| `desktop` | Nothing. | — |

All 31 `api` files the wave changes are named in `granssnitt.md`. The commit hook demands an ADR when an `api` file or a format changes, and every one of these files is in a part's feature or fix commit, next to its ADR.

## Findings

### B1 (Brist): `moduler.md` was not updated by parts A to G

- **Where:** `docs/arkitektur/moduler.md`. The wave changed only two places in it, both from part H: the `ai` row, and the bots' format in the `format` row (`git diff f6249d33 02a1e42a -- docs/arkitektur/moduler.md`).
  - The `format` row (line 25) still says "Banformat version 9". Its ship classes stop at version 5, and `RuleSet` has no version.
  - The `sim` row ends at "since W9". It has nothing of the wormholes, wear, crews, side thrusters, the shield in directions or the rules that arm a pilot.
  - The `editor-core` row (line 30) gives the module's **Ansvar** as "Banredigerarens logik utan fönster". The module now also holds the ship editor (`ShipDocument`, `0118`), and its content list does not name it, `ObjectKind.WORMHOLE` or the toughness field.
  - The `client-core` row has nothing of the ship tool, the crew seats, or the wormhole and wear marks. The `session` row does not say that a gunner's turret shots are counted as the gunner's.
- **Why it matters:** CLAUDE.md asks for `moduler.md` in the same commit when a module's responsibility changes. `editor-core`'s has changed. The per-part reviews could not see this, since each saw its own part. Part H's R2-N2 saw only the bots' line, which it fixed.
- **Fix:** bring the five rows up to W9b, and give `editor-core`'s Ansvar the ship editor.
- **Rule instead of a reminder:** the test that holds `granssnitt.md`'s `FormatVersion` row to `FormatVersion` could also hold the version numbers that `moduler.md`'s `format` row cites. Better, the row could stop citing numbers and point to `granssnitt.md` alone, as it already half does.

### B2 (Brist): what "Bara laser", one hit and "Riktad sköld" do to a mother ship is decided nowhere, and part F lets players crew one

- **Where (read, not run):**
  - **The combination is offered.** `GameData.LEVELS` (`GameData.java:42-60`) offers `levels/moderskeppen.json` among the duel's levels, and all four rule sets in `GameData.RULE_SETS` (`GameData.java:125-130`) can be chosen with it.
  - **The one weapon reaches only pilots.** `onlyWeapon` arms pilots only (`Pilot.armedBy`, `Pilot.java:120`). A mother ship's turrets keep their own weapons.
  - **One hit reaches only ships.** `oneHit` applies only where a ship is hurt (`Combat.java:674`, `:726`). A mother ship's parts are loose objects, and they take a shot's damage through `hurtObject` (`Combat.java:532`), with no one hit.
  - **The shield in directions reaches only ships.** `shieldsInDirections` goes only to the ships (`World.java:283`), not to the mother ship's shield.
- **What follows:** under "Bara laser" on Moderskeppen, a player at a crewed mother ship's guns fires its turrets' own weapons, not the laser. One such shot destroys any ship at once, while the mother ship itself is not destroyed by one hit.
- **What the notes say:**
  - `0113` says "each player's ship" has the laser alone, and that one hit "holds for every ship, the computer's too". It does not mention mother ships, which exist since W8 (`0084`).
  - `0114` does not mention them either. `0117` mentions no rule set.
  - No test plays a crewed mother ship under either rule set.
- **Why it matters:** FX_R06.12 says "alla bara har laser". Since part F, a person at a mother ship's guns is one of "alla". This is a rule between three parts, so no single part's review could see it.
- **Fix:**
  - Decide the rule, and write it in an addendum to `0117`, or to `0113` and `0114`. The builder can choose; the choice could also be put to the customer at the human check.
  - Then add a test that holds it, or have the setup refuse the combination.

### B3 (Brist): no document says whether W9's gate or W9b's freeze comes first

- **What the documents say:**
  - `0115:13` says level format 9 "is frozen at W9's gate". The `LevelDef` row of `granssnitt.md` gives version 9 as "not frozen".
  - `0111` decides that W9b is built before W9's gate, and lists W9's gate under "Does not decide". W9's gate still waits for the playtest and the signature (`docs/waves/W9/grindrapport.md`).
  - Level 10 is level 9 plus two fields (`LevelV9ToV10`). Tuning 9, settings 3, records 2 and profiles 2 are W9's versions too, and are equally unfrozen.
- **Why it matters:** suppose this gate freezes level 10, as `0112`, `0113` and `0115` say it will, and W9's human check then changes a field of level 9 in place on `w9`. That change would reach a frozen level 10 through the merge, without a version. In the other order, a change made at W9's gate after W9b has frozen needs a version 11. Neither path is written down. Nothing has gone wrong yet: `w9` has had no commit since `f6249d33`.
- **Fix:** one paragraph in the gate's freeze note. Either W9b's formats freeze only after W9's gate is signed, or this freeze also freezes W9's versions and any later W9 change gets a new version. In either case, W9's gate fixes are made on `w9` and merged into `w9b` before the freeze.

### N1 (Notering): customer questions whose answers would change a format that freezes here

Only `0118` question 1 says it must be answered before the freeze. These would also change a format or a recording:

| Question | What an answer other than "as built" would change |
|---|---|
| `0114` Q1: shield in directions as a class's, not a rule set's | a field in ship format 6, and removing one from rule format 2 |
| `0118` Q1: reach 1.5 radii and 24 corners | the check of ship format 6 (already marked) |
| `0118` Q6: a display name of its own for a class | a field in ship format 6 |
| `0117` Q1: the crew chosen in the setup | crews are derived again on playback today (part F, N1). A chosen crew must be recorded, so the recording's words change, and so does `Crew`, which `granssnitt.md` lists as "not frozen (`0117`, questions 1–3)" |
| `0116` Q2: the size of a piece | if it becomes a tuning value, tuning format 10 (`0116` says so) |
| `0115` Q4: showing which mouth leads where | possibly a field of `WormholeDef` in level 10 |
| `0119` Q1 and Q3: computer ships sling; slinging under the classic rules | possibly a flag in bots format 5, as `slings` is per level |

Suggestion: the gate's human check puts these first, or the freeze note states that an answer after the freeze goes through a new version. At the same time, the status column of each W9b row in `granssnitt.md` should get its freeze. Today it says "not frozen" (`Crew`, `ShipDocument`, `WormholeDef`, `WallDef.Material.toughness`). The `MatchSetup` row's status column still ends at W8 (part F's N3, still open).

### N2 (Notering): `Formats`' list of migrations lags behind the migrations

- **Where:**
  - `Formats.java:80` says "9 to 10: no wormholes". `LevelV9ToV10` also gives every wall's material a toughness of 0 (`0116`).
  - `Formats.java:102-103` stops at "3 to 4". It leaves out 4 to 5 (W8) and 5 to 6 (`0112`).
  - W9's N2 is still open: "8 to 9" still leaves out the decor (`Formats.java:79-80`).
- **Why it matters:** these comments are what a reader checks a migration against. Two parts sharing one version is exactly the case in which the second part's addition goes missing from the summary.
- **Fix:** three lines.

### N3 (Notering): a third mutable static map in `format`'s migrations

- **Where:** `LevelV9ToV10.java:24`, `private static final Map<String, JsonNode> ADDED = new LinkedHashMap<>()`, filled in a `static {}` block with one entry.
- **Why it matters:** W9's N1 named the first two (`LevelV8ToV9`, `SettingsV2ToV3`) and proposed an ArchUnit rule: no static initializer in the deterministic modules may construct a `java.util` collection. The rule was not taken up, and the pattern has been copied. It does no harm today: the map is private, and `apply` hands out `deepCopy()`.
- **Fix:** the rule W9 proposed. For one entry, `List.of` or a plain field would do.

### N4 (Notering): a pointer from part E to part H that part H did not take up

- **Where:**
  - `0116:72` says "The computer's pilots do not know walls wear (part H)". `0119` does not mention wear, wormholes, crews or mother ships.
  - The bots read `view.walls()`, the walls as built: `DuelBot.java:537, 935, 1139, 1214, 1371, 1409, 1480` and `TeamTasks.java:243, 252`.
- **What follows:** a bot neither shoots through a hole nor flies through one, and it steers clear of rock that is already gone. `0115` Q3 asks the same question about wormholes.
- **Why it matters:** the pointer says part H would answer it, and nothing does.
- **Fix:** either make it a question to the customer alongside `0115` Q3, or put it under "Not checked" in `0119`, and remove "(part H)" from `0116`.

### N5 (Notering): the plan's W10 section names one of W9b's shape changes, and there are more

- **Where:** `docs/genomforandeplan.md`, W10, "Leveranser". It asks the codec to name fields and to carry `ShipState.side` (part A's N1).
- **What it leaves out:** W9b changed more of what the network will carry:
  - `ShipStatus.sectors` (`0114`);
  - `MotherShipState`'s `helm`, `gunner` and `aim`, and `MatchSetup.crews` (`0117`);
  - `PlayerInput`'s bits 4 and 5 (`0112`);
  - `WorldView.wornWalls()`, the state of each piece, which a server must send (`0116`);
  - `SimEvent.WentThrough` and `BrokeOff`;
  - the widened `by` of `Damaged`, `Destroyed` and `ObjectDestroyed`, which can now name a gunner (`0117`).
- **Why it matters:** a W10 builder who reads only the plan finds one of these.
- **Fix:** widen the sentence to "W9b's changed records (`0112`, `0114`, `0116`, `0117`)".

### N6 (Notering): the ship editor neither shows nor sets side thrusters

- **Where:** `ShipDocument.VALUES` (`ShipDocument.java:35-47`) has twelve values and no side thrusters. `RecordFields.with` keeps every other component. So a class begun from the scout keeps the scout's side thrusters, unseen, and a class begun from any other has none and cannot be given any.
- **What the note says:** `0118` does not mention side thrusters. Its question 3 asks about weapons, equipment and magazines only.
- **Why it matters:** side thrusters are ship format 6's only new field, so they are what freezes at this gate. The editor cannot write them.
- **Fix:** one line in `0118`, and the field added to question 3.

### N7 (Notering): Noteringar carried from the parts, as they stand at `02a1e42a`

I checked whether each was answered against the ADRs' "Reviews" sections and the commit list. I re-read code only where named.

- **Closed after their round 2:**
  - **Part E R2-B1** (the pieces' outline): `World.wornNow` now builds each piece from `walls.outlineOf(p)` (`World.java:148`). Read.
  - **Part F R2-B1 and R2-B2:** `SimEvent` and `MatchStats` were changed in `9ec173a9`, according to `0117`. I did not re-run them.
  - **Part B N6** (`onlyWeapon` in the sum): `d3218c56`, according to `0113`.
  - **Part G R2-N2 and R2-N3:** `6acc5a76`.
  - **Part H R2-N2:** I saw that the `format` row now has bots 5.
- **Left open, and relevant to the freeze:**
  - **Part C A3:** "a full part holds the class's shield" is worked out in three places (`Ships`, `DuelBot`, `GameScene`). If `0114` Q2 is answered "split", all three must change.
  - **Part F N1:** crews are derived again on playback (see N1).
  - **Part F N3:** the `MatchSetup` row's status (see N1).
  - **Part G R2-N1:** "a match flown only in the game's classes keeps its checksum" is held by no test.
- **Left open, small:**
  - **Part E:** N3, the view's list is rebuilt per frame; R2-N3, a cut can be found twice in `split`.
  - **Part F:** N2, seat places in `GameView`; N5, layout numbers.
  - **Part G:** N5, a checkpoint test play forgets the class.
  - **Part H:**
    - N2, the near-zone radius is copied into `ai` and `format`;
    - N3, `BotsV4ToV5.SHIPPED` is a third copy of the shipped values, and the format 4 constructor is unused;
    - N4, public test counters on `DuelBot`;
    - R2-N1, `WHOLE_VALUES` is kept by hand.
  - **Part B N7:** a race in `kravCheck`. It did not occur in my run.

## What I checked

- The wave's first-parent history: `5bd2d566` (`0111`), then eight merges in order A to H. G and H were built side by side from `80285cde`. H merged `w9b` with G (`e7112844`) before its review, and its round-1 report covers that merge.
- `FormatVersion` against the `FormatVersion` row of `granssnitt.md`, the four new migrations, and `Formats`' lists of migrations, `MAY_BE_NULL` and `writeShip`.
- That level 10 is shared correctly between parts D and E: the script above, `LevelV9ToV10`, and `defaults.json`.
- That ship 6 holds only `sideThrusters`. Part C's first design had put a field in it, and its round 2 moved that field to rule format 2. I checked that `ShipDef` now has one added component and two helpers (`withWeapons`, `MOST_CORNERS`/`MOST_REACH`), and that `ShipV5ToV6` handles only `sideThrusters`.
- The ADRs' questions to the customer, to find any whose answer changes a format (N1).
- The rule flags in every main module (`oneHit`, `onlyWeapon`, `shieldsInDirections`), which led to B2.
- How wormholes treat crew: a crew member's own ship is marked `destroyed` while aboard (`MotherShips.java:289`), so `Wormholes` skips it (`Wormholes.java:107`).
- Determinism scan of the added main code (see the module table). Logging: no `System.out`, `System.err` or `printStackTrace` added.
- `client-gdx`, `desktop` and `lab` main diffs.

## Not checked

- I ran no `labb`, no `check` and no render test; the gate runs `check` elsewhere. I re-ran none of the per-part probes.
- B2 is from reading. I did not run a match of "Bara laser" on Moderskeppen.
- Whether the round-2 fixes of parts E and F do all that their ADRs say, beyond the lines named in N7.
- Frame time, feel and the pictures: those belong to the human check and to `bildgranskare`.

## Round 2

**Verdict: no Hinder. Round 1's B1, B2 and B3 are closed. Two new Brister (R2-B1, R2-B2) and four Noteringar (R2-N1 to R2-N4).** Both Brister are fixed in documents, or with two lines in `DataChecks`, and both should be settled before ship format 6 freezes.

Reviewed: `2bb08ee9` (branch `w9b-gate`: `02a1e42a`, then the gate fixes `41fd894b` (code) and `7372a62a` (docs), then the round-1 reports and the playtest protocol), against `02a1e42a`. I worked in the detached worktree `gate2-arkitektur`.

### What I ran

- **`./gradlew quick` (once), on the unchanged tree.** BUILD SUCCESSFUL in 6 min 46 s, on a machine loaded by the gate's suite in another worktree; the time says nothing about the 90 s limit. `kravCheck: 414 requirements, 273 done, 369 cited by tests`. The new tests ran in it with no failures: `CrewedMotherShipTest` 13 tests, `CrewedMotherShipBotsTest` 1, `ShipBoundsFormatTest` 3 (their XML results under `build/test-results/test`).
- **Two planted faults, run together** (`:sim:test --tests CrewedMotherShipTest`, `:format:test --tests ShipBoundsFormatTest`), then reverted:
  - **P1:** in `Turrets`' constructor, a mother ship's mounted turrets take the rule set's one weapon. `underTheRuleSetsAMotherShipKeepsItsTurretsWeaponsItsPartsHullsAndItsOneShield` fails at "the turret fires its own weapon: [TurretFired[… weaponId=laser …]]". So B2's decision is held from the turret side as well as from the side of one hit, which the builder planted.
  - **P2:** the bound on a piece of equipment's mass removed from `DataChecks.ship`. `eachBoundRefusesAValueBeyondItByName` fails ("Expected FormatException … but nothing was thrown"). So the bounds are held one by one, not only together, which the builder planted.
- **One probe**, a test file in `format`, run once and deleted: the scout read with mass 2, engine force 2 000, side-thruster force 10 000 and `settle` 10⁹. It is accepted (R2-B2).
- The worktree is clean but for this file (`git status`).
- **Build files and rules.** No file under `build-logic/`, no `*.gradle.kts` and nothing in `archtest` is in `git diff 02a1e42a 2bb08ee9`. No rule is switched off or weakened.

### Round 1's Brister

**B1 (`moduler.md`): closed.** I read the five rows in `git diff 02a1e42a 2bb08ee9 -- docs/arkitektur/moduler.md`:
- `format` now has level 10, ship 6, rules 2 with their ADRs, and the new bounds.
- `sim` has the side thrusters, the rules, wormholes, wear and crews, and the gate's two changes: the helm's room to turn, and the jet held to the cap.
- `editor-core`'s **Ansvar** names the ship editor (`ShipDocument`, `0118`), and its content names `ObjectKind.WORMHOLE` and the toughness.
- `client-core` has the side thrusters' actions, the rule sets, the arcs, the wormhole and wear marks, the crews and the ship tool.
- `session` counts a gunner's shots.

My round-1 suggestion, a test that holds the version numbers the row cites, was not taken up (R2-N1).

**B2 (rule sets and mother ships): closed.**
- **The decision.** `0117`'s addendum ("What the rule sets do to a mother ship") decides it: the mother ship is the level's. It keeps its turrets' weapons and its parts' damage under every rule set, and has one shield. A turret's shot still destroys a ship by one hit under `oneHit`. The choice is the builder's, and question 10 puts it to the customer.
- **The test.** `CrewedMotherShipTest.underTheRuleSetsAMotherShipKeepsItsTurretsWeaponsItsPartsHullsAndItsOneShield` holds all four points. I read it, it passed in `quick`, and it caught P1.
- **Code.** As the addendum says, no main code changed for this. I checked `Combat`, `Turrets` and `World` against round 1's line numbers.

**B3 (which comes first, W9's gate or W9b's freeze): closed in the documents.** `0112`'s addendum of 2026-12-18 sets out both orders:
- the builder's proposal is that W9's gate comes first, with its fixes made on `w9` and merged into `w9b` before the freeze;
- the alternative is that W9b's freeze also freezes level 9, tuning 9, settings 3, records 2 and profiles 2.

Question 4 of `0112` asks the customer to choose, before the freeze. That is the paragraph round 1 asked for. The question does not yet reach the customer, though: see R2-B1.

### New findings

#### R2-B1 (Brist): the playtest protocol's list of questions predates the gate's fixes, and leaves out the freeze-order question

- **Where:** `docs/waves/W9b/spelprov.md`, section 9 (lines 270–353), and line 53. The file came in `2bb08ee9` and says it was written for "`02a1e42a` or later".
- **What its list of questions leaves out,** compared with the ADRs at `2bb08ee9`:
  - **`0112`:** the list has A1–A2. It lacks Q3, the lingering turn, which section 4 does mention as a thing to notice, and **Q4, which gate comes first**.
  - **`0113`:** "`0113` has no questions for you" (line 285). It now has five.
  - **`0114`:** Q3, the field without an editor.
  - **`0115`:** Q5, a shipped wormhole level.
  - **`0116`:** Q6, the bots and wear.
  - **`0117`:** Q10, the rule sets and a mother ship (B2's decision), and Q11, how the bots treat mother ships.
  - **`0118`:** Q9, the format's bounds.
- **What it marks "before the gate":** only C1 and G1, and line 53 names only G1. The ADRs now say an answer is wanted before the freeze for:
  - `0112` Q4;
  - `0115` Q4 (D4);
  - `0116` Q2 (E2);
  - `0117` Q1 (F1);
  - `0118` Q4, Q6 and Q9 (G4, G6 and the missing G9);
  - `0119` Q1 and Q3 (H1, H3).
- **It is also out of date elsewhere.** Section 11 (line 394) still says `0112` to `0115` have no "How to try it". Each has one since `7372a62a`.
- **Why it matters:** the customer answers by number from this list. Round 1's B3, and the bounds that freeze with ship format 6, are settled only once the customer answers `0112` Q4 and `0118` Q9. As it stands, neither would be asked. This is round 1's N1 again: the questions that touch a freezing format should come first at the human check.
- **Fix:**
  - Bring section 9 and line 53 up to the ADRs at `2bb08ee9`, and mark each question that is wanted before the gate.
  - Put `0112` Q4 first, since its answer decides what the freeze means.
  - Correct line 394.
- **Rule instead of a reminder:** the ADRs' "Questions for the customer" are numbered lists. A small check, run where `kravCheck` runs, could compare each ADR's count of questions with the protocol's rows for its letter. I propose it, and do not insist: the protocol is written per wave.

#### R2-B2 (Brist): ship format 6's bounds leave the side thrusters' push and settle open, and `0118` says every value is bounded

- **Where:**
  - `DataChecks.sideThrusters` (`DataChecks.java:281-291`) bounds `force` at `MOST_SIDE_FORCE` (10 000) and `offset` by the radius. It does not bound `force` over the mass, as `MOST_ACCELERATION` (1 000 e/s²) bounds the engine's force over the mass. It gives `settle` no upper bound.
  - `0118`'s addendum says "each value of a class has bounds".
- **Seen (the probe above):** a class of mass 2 with side thrusters of force 10 000 and `settle` 10⁹ is read without complaint. Its side push is 5 000 e/s², five times what the format now allows its engine.
  - I found no harm beyond that. The hard cap holds the speed, and `Ships.turnBySideThrusters` caps the turn, so a huge `settle` only keeps the thrusters' turn until the pilot turns the other way.
  - `MotherDef` (`maxSpeed`, `pull`, `pullRange`, `launchEvery` and others), `PartDef`'s values and the magazines are not bounded either. The ship editor does not make mother ships, so these matter less. They still make "each value" untrue.
- **Why it matters:** `0118` itself says a tighter bound after this gate needs ship format 7. Question 9 asks the customer whether the table is right, and the table does not show what is left unbounded.
- **Fix (either will do):**
  - add `sideThrusters.force / mass <= MOST_ACCELERATION` (the scout's is about 108) and a `MOST_SETTLE`, with their lines in `ShipBoundsFormatTest`;
  - or narrow `0118`'s sentence to the values in the table, and add one row that names what is not bounded, so that question 9 covers it.

#### R2-N1 (Notering): `moduler.md`'s `format` row still cites version numbers that nothing holds

- **Where:** `docs/arkitektur/moduler.md`, line 25.
- **What it cites:** level 10, ship 6, rules 2, bots 5, tuning 9 and settings 3, all correct today.
- **Why it matters:** round 1's B1 arose because these numbers were kept by hand. `granssnitt.md`'s `FormatVersion` row is held to `FormatVersion` by a test; this row is not.
- **Fix:** the same test reads this row too. Alternatively, the row points to `granssnitt.md` and stops citing numbers.

#### R2-N2 (Notering): `0113`'s question 1 does not point to the mother ship's decision

- **Where:** `0113` Q1 (line 62) lists who keeps their own weapons under "Bara laser": the computer's ships, a mother ship's fighters and a level's turrets. It does not mention a crewed mother ship's turrets and gunner, which `0117`'s addendum and Q10 decide.
- **Why it matters:** a reader of `0113` meets the question round 1's B2 was about, and does not find the answer.
- **Fix:** one clause: "a mother ship's turrets, its gunner's included, see `0117` (addendum of the W9b gate, Q10)".

#### R2-N3 (Notering): the freeze-order addendum is found only from `0112`

- **Where:**
  - `0115:13` still says level format 9 "is frozen at W9's gate".
  - `granssnitt.md`'s `LevelDef` row gives levels 9 and 10 as "not frozen", with no pointer.
  - The rule on which gate comes first is in `0112`, the side thrusters' note, which a reader of the level format has no reason to open.
- **Fix:** a pointer to `0112`'s addendum in `0115:13` and in the status column of the `LevelDef` row. Once the customer has answered, also in the `RuleSet`, `ShipDef` and `BotsDef` rows.

#### R2-N4 (Notering): round 1's Noteringar at `2bb08ee9`

- **Closed:**
  - **N2:** `Formats`' migration Javadoc now names the decor (8 to 9), the toughness (9 to 10) and ship 4 to 5 and 5 to 6. `FormatVersion.LEVEL`'s Javadoc names the toughness.
  - **N4:** `0116:72` now says part H did not take it up. Each of `0113` to `0116` has an addendum, and `0119` has "What part H did not take up".
- **Partly closed:**
  - **N1:** the ADRs now mark their questions that are wanted before the freeze (see R2-B1 for the list).
  - **Still open:** the `MatchSetup` row of `granssnitt.md` still ends at W8 (part F's N3). The W9b rows still say "not frozen", which is right until the freeze.
- **Open:**
  - **N3:** `LevelV9ToV10.java:26`, a `static {}` block filling a map.
  - **N5:** the plan's W10 "Leveranser" still names only `ShipState.side`.
  - **N6:** `0118` does not mention side thrusters in the ship editor, and its Q3 does not name them.
  - **N7:** as round 1 left it.

### What I checked in round 2

- `git diff 02a1e42a 2bb08ee9`, all 33 files. The reports and the protocol were read only where they bear on the freeze.
- **FX_R18.25.** The only `api` change in the code commit is `ShipDef`'s bounds. `0118`'s addendum and `granssnitt.md`'s `ShipDef` row are in the same commit (`41fd894b`). `7372a62a` changes only Javadoc in `format.api`, together with its ADRs. No `sim.api`, `ai` or `session` public type changed.
- **Determinism in the added main code** (`MotherShips`, `Jets`, `DuelBot`, `DataChecks`): no `Math.`, `HashMap`/`HashSet`, `Set.of`/`Map.of`, `Random`, thread, clock, non-final static field or `System.out` was added.
  - `Jets` now writes `vx + ax·dv` through a two-element buffer and `SpeedLimits.cap`. That is the same double as before, unless the result is over the hard cap. This agrees with the unchanged sums `0118` reports, which I did not re-run.
- **`ai`:** `DuelBot.crewedPart` reads `WorldView.motherShips()` and builds a local `ShipState`. It gives only `PlayerInput`, and changes no simulation state. Its new import of `format.api.PartDef` follows the existing `EnemyDef` import.
- **Bounds:**
  - `DataChecks.bounds` refuses NaN, since every comparison with NaN is false.
  - The bounds are applied wherever `DataChecks.ship` runs, so to every version after its migration.
  - The only ship class JSON outside `assets/data/ships` and the test samples is `assets/stress/sprayer.json`, which `ShipBoundsFormatTest` includes.
- **Documents:** the questions and addenda in `0112` to `0119`.

### Not checked

- No `check`, `labb`, soak, balance series or render test. They run in the other worktree. The reference sums and Moderskeppen's soak and balance numbers in `0117` are the builder's, and I did not re-run them.
- I made no plant for the shield-in-directions half of B2, because a mother ship's shield has no sectors to switch on. That half rests on the test's last three asserts, which I read.
- Whether the helm's room to turn (`MotherShips.move`) does what `0117` says: that belongs to the levels review and the flight-lab judge. I scanned it only for determinism.

**Round 2 verdict: no Hinder.** From the architecture side, the gate can pass once R2-B1 and R2-B2 are answered. Both should be settled before ship format 6 freezes.

## Round 3

**Verdict: no Hinder. Round 2's R2-B1 and R2-B2 are closed, as are R2-N2 and R2-N3. One new Brist (R3-B1) and four Noteringar (R3-N1 to R3-N4).** R3-B1 is a fix to the playtest protocol, not to code or a format, and should be made before the customer answers the questions wanted before the freeze.

Reviewed: `65975c2f` (branch `w9b-gate`: `2bb08ee9`, then the round-2 reports and the updated protocol `4e4166c4`, then the round-2 fixes `65975c2f`), against `2bb08ee9`. I worked in the detached worktree `r3-ark`.

### What I ran

- **`./gradlew quick` (once), on the unchanged tree.** BUILD SUCCESSFUL in 10 min 9 s, on a loaded machine; the time says nothing about the 90 s limit. `kravCheck: 414 requirements, 273 done, 369 cited by tests`. 59 tasks came from Gradle's build cache, which keys on the inputs, so their results are this tree's. In the XML results: `ShipBoundsFormatTest` 3 tests, `CrewedMotherShipTest` 15, `CrewedMotherShipBotsTest` 3, no failures. `CrewedMotherShipTest` holds the uncrewed mother ship's sum `0x3f354362c124d271`.
- **`:archtest:test`** ran inside `quick`: `ArchitectureTest`, 27 tests, no failures.
- **Two planted faults, run one at a time** (`:format:test --tests '*ShipBoundsFormatTest'`), then reverted. Each run was fresh, since the plant changed the inputs:
  - **P1:** the side thrusters' bound over the mass loosened a billionfold in `DataChecks.sideThrusters`. `eachBoundRefusesAValueBeyondItByName` fails at `ShipBoundsFormatTest.java:89` (force 6 001 on the scout's mass 6): "Expected FormatException … but nothing was thrown".
  - **P2:** `MOST_SETTLE` loosened a billionfold in the same method. The same test fails at line 93 (`settle` 10.5) with the same message.
  - So each new bound is held on its own. This agrees with what `0118` says the builder planted.
- The worktree was clean after the plants (`git status`). The only change I leave is this section.
- **Build files and rules.** No file under `build-logic/`, no `*.gradle.kts` and nothing in `archtest` is in `git diff 2bb08ee9 65975c2f`. No rule is switched off or weakened.

### Round 2's findings

**R2-B1 (the protocol's questions): closed, as of `4e4166c4`.**
- Section 9 of `spelprov.md` now has a row for every question in `0112` to `0119`. I counted each note's numbered "Questions for the customer" against the rows under its letter: A1–A3 and P2 (`0112` has 4), B1–B5, C1–C3, D1–D5, E1–E6, F1–F11, G1–G9, H1–H5. They match.
- All eleven questions wanted before the freeze are marked: P2, C1, D4, E2, F1, G1, G4, G6, G9, H1, H3. P2, `0112`'s Q4, comes first.
- The stale line on "How to try it" is answered in section 11 (round-2 note on N3).
- `65975c2f` then changed `0117` Q11 and `0118` Q9 again, and the protocol has not followed: see R3-B1.

**R2-B2 (ship format 6's bounds): closed.**
- **Code.** `DataChecks.sideThrusters` (`DataChecks.java:283-303`) now refuses `force / mass > MOST_ACCELERATION`, the same expression as the engine's (`DataChecks.java:130-138`), and `settle > MOST_SETTLE`. NaN and a mass of 0 are refused too: every comparison with NaN is false, and `positive(mass)` runs first. P1 and P2 show each bound is held.
- **`api`.** `ShipDef.MOST_SETTLE` is new and has Javadoc. `MOST_SIDE_FORCE`'s Javadoc names the bound over the mass. `0118`'s addendum and `granssnitt.md`'s `ShipDef` row are changed in the same commit, as FX_R18.25 asks. The row names both new bounds, and what has no upper bound.
- **Wording.** `0118:129` now says "each value in the table below", and "What is not bounded" (`0118:154-160`) lists the rest. Q9 asks whether those may freeze unbounded.
- **I checked the list against the records and `DataChecks.mother`.** It is true:
  - `MotherDef`: `maxSpeed`, `sight`, `standoff`, `launchEvery`, `pull` and `pullRange` are checked only as positive or not negative, and finite. `launchMost` (1 to 16) and `launchTotal` (1 to 1 000) have upper bounds.
  - `PartDef`: `hull` and a turret's `turnRate` are checked only as positive and finite. `fieldOfViewDegrees` is above 0 and at most 360. Place and radius lie within the class's radius.
  - `SideThrustersDef.offset` is held within the radius.
  - Every numeric component of `ShipDef`, `MotherDef`, `PartDef` and `SideThrustersDef` is either in the table or in the list, apart from two small gaps (R3-N2).
- **The claim about the editor.** "The ship editor makes no mother ship and shows no side thrusters" is true. `ShipDocument` refuses a mother ship (`ShipDocument.java:75`, `:98`). Nothing in `editor-core` or the editor's part of `client-core` reads or sets `sideThrusters`.

**R2-N1 (`moduler.md`'s version numbers): open.** Not taken up. The numbers are still right: level 10, ship 6, rules 2, tuning 9, bots 5 agree with `FormatVersion`.

**R2-N2 (`0113` Q1): closed.** Q1 now says a mother ship's turrets, the gunner's included, keep their weapons, and points to `0117`'s addendum and its Q10.

**R2-N3 (finding the freeze-order addendum): closed as asked.**
- `0115:13` now points to `0112`'s addendum and its Q4.
- The `LevelDef` row's status column does the same.
- As I asked, the `RuleSet`, `ShipDef` and `BotsDef` rows wait for the customer's answer. See R3-N3 for what the `BotsDef` and `TuningSet` rows lack meanwhile.

**R2-N4 (round 1's Noteringar):**
- **N6: mostly closed.** `0118:160` now says the editor shows no side thrusters. Q3 still names weapons, equipment and magazines only.
- **Still open:**
  - N3: `LevelV9ToV10.java:26`, the `static {}` block.
  - N5: the plan's W10 "Leveranser" names only `ShipState.side`.
  - The `MatchSetup` row ends at W8.
  - N7: as before.

### Determinism, `ai` and `moduler.md`

- **Added main code** (`MotherShips`, `DuelBot`, `DataChecks`, `ShipDef`). I scanned every added line. There is no `Math.`, `HashMap`/`HashSet`, `Set.of`/`Map.of`, `Random`, thread, clock, parallel stream, non-final static field or `System.out`/`err`. The slide's trigonometry is `StrictMath.cos`/`sin`/`toRadians`, in a fixed loop order.
- **The slide.** `MotherShips.slides` and `takes` write position, velocity and heading only for a steered mother ship. They run inside `move`, as the existing `tryStep` does.
- **`DuelBot`** has a new field, `partOf`. It holds a `MotherShipState`, a record from `WorldView`, and is reset at each choice. The new methods `partAhead`, `attackPart` and `nearestPart` only read the view, and the bot still returns only a `PlayerInput`. No simulation state is reached other than through `TickInput`.
- **No tuning constants were added to `ai`.** `attackPart` uses only the bots format's existing `margin` and `closeIn` and the level's `reactionTime`, so bots format 5 is not touched.
- **`moduler.md`.** I compared the old and new text of the `format`, `sim` and `ai` rows word by word. The only additions:
  - `format`: the side thrusters' force over the mass and `settle` (`MOST_SETTLE`).
  - `sim`: the helm "slides along a wall, the field's edge or a body instead of stopping".
  - `ai`: "then its shield generators", and "it stands off outside that ship's reach, and its crash check sees that ship's parts".
  - Each agrees with the code above. No module's dependencies changed, and `allowedModuleDependencies` needs no change.

### Formats that freeze at this gate

- **The constants.** `FormatVersion` has `LEVEL = 10`, `SHIP = 6`, `RULES = 2`, `BOTS = 5`, `TUNING = 9`. `granssnitt.md`'s `FormatVersion` row and `moduler.md`'s `format` row agree.
- **Who owns which.** Ship 6, rules 2, level 10 and bots 5 are W9b's. Tuning 9 is W9's, and freezes here only if the customer answers P2 (`0112` Q4) for W9b's gate first.
- **No format changed in `65975c2f`.** Ship format 6 gained two checks. A tighter check on a format that has not yet frozen is what `0118` says must happen now, not after. No shipped class or sample breaks it: the "lies well inside" test passed.

### New findings

#### R3-B1 (Brist): the protocol's G9 and F11 predate `65975c2f`; G9 does not ask what `0118` Q9 now asks

- **Where:** `docs/waves/W9b/spelprov.md`.
  - Line 365 (G9) asks "Are the format's bounds right for format 6?", listing the table's bounds.
  - `0118` Q9 (`0118:181`) now also asks "may the values under 'What is not bounded' (a mother ship's motion, fighters and parts, a side thruster's offset) freeze unbounded?".
  - R2-B2 was closed by narrowing `0118`'s claim rather than bounding those values. That closure rests on Q9's second half reaching the customer ("Question 9 covers them", `0118:160`). As the protocol stands, it does not reach them.
- **Also out of date, and lighter:**
  - **F11 (line 351):** it still says the bots go after "Västra's nearest turret, then its core". `0117` Q11 now says turrets, then shield generators, then the core, and that the bots fire from outside the ship's reach. It also says two medium bots break up an idle crew's carrier in 30–48 s.
  - **Part 6:**
    - Line 232 has the same order of targets.
    - Line 245 says the helm, driven at an edge or a corner, "stops where it still has that room". Since `65975c2f` it slides along the edge, and into the corner (`0117`, "Second round").
    - The box after step 5 asks "stops short of the edge, odd".
  - **The build:** lines 58 and 485 name `2bb08ee9` "or later". The protocol says to have it checked against a later build, and `65975c2f` changes part 6's play.
- **Why it matters:** G9 is one of the eleven questions wanted before the freeze. The customer answers by number from this list. Unanswered, the unbounded values freeze unbounded by default, which is what the narrowed wording asked the customer to decide.
- **Fix:**
  - Carry `0118` Q9's second half into G9, naming the side thrusters' two new bounds.
  - Bring F11, line 232 and line 245 (and the box) up to `0117`'s second round.
  - Name `65975c2f` as the build.
  - This is for the protocol's author. No code or format changes.

#### R3-N1 (Notering): `SLIDE_STEP` and `SLIDE_STEPS` are fairly treated as resolution, but the Javadoc says a little too much

- **Where:** `MotherShips.java:79-87`.
- **Fair as resolution.** They set the grain and the extent of a search for a step that fits. That is the same kind of number as constants already in code:
  - `ShipCollisions.SEARCH_STEPS` and `SLIDE_PASSES`;
  - `Respawns.DIRECTIONS`;
  - `Turrets.NEWTON_ROUNDS`.

  No player or level designer would choose them, so they need not be tuning names, and no tuning format changes.
- **Where the Javadoc says too much.** "It sets how near the slide comes to running exactly along an edge … not how the ship flies" is not quite true. Two effects follow from the code; I worked them out and did not measure them:
  - **The cut-off.** `SLIDE_STEPS = 29` stops the search at 87°. On a wall that is not the field's edge (the field's edge is handled by the axis-only steps), a helm leaning within 3° of straight into the wall stops rather than creeps.
  - **The grain.** The first angle that fits is up to 3° past the wall's. A single step's slide then keeps `cos(α + 3°)` of the speed instead of `cos α`. Near α = 80°, that is about 30 % less for that step.
  - Both are small, and `0117` states the 87°.
- **Fix (optional):** say in the Javadoc that the 87° is also where a helm pointed almost straight at a wall stops. The feel is for the human check (`0117`, Not checked).

#### R3-N2 (Notering): `0118`'s bounds table has a wrong shipped extreme, and the unbounded list misses two values

- **The shipped extreme.** The table's row "each of `magazines`" (`0118:150`) gives "the minelayer's 6 mines" as the shipped extreme. In `assets/data/ships`, `enemy-minelayer.json` has `mine: 8`, `enemy-bomber.json` has `bomb: 8`, and `scout.json` has `missile: 6`. So the extreme is 8.
- **Two values not in "What is not bounded":**
  - the number of a mother ship's parts, which has no upper bound (only "at least one");
  - a part's `directionDegrees`, which is checked only as finite.

  Neither is harmful: the parts lie within a bounded radius, and an angle wraps.
- **Why it matters:** only for the customer's reading of Q9.
- **Fix:** 8 in the row. Optionally, the two values in the list.

#### R3-N3 (Notering): the `BotsDef` and `TuningSet` rows of `granssnitt.md` do not say their W9b or W9 version is unfrozen

- **Where:**
  - `granssnitt.md:34`, the `BotsDef` row. Its status column is "ny i W6"; version 5 appears only in the description.
  - `granssnitt.md:17`, the `TuningSet` row. Its status column ends at W8; "version 9 is W9's one version" is in the description.
- **How the other rows do it:** `LevelDef`, `ShipDef` and `RuleSet` say in their status column that their W9b version is not frozen until W9b's gate.
- **Why it matters:** these are the two formats whose freeze P2 decides (bots 5 at W9b's gate; tuning 9 at W9's, or at W9b's if P2 goes that way). A reader of the status column cannot tell.
- **Fix:** with the pointer R2-N3 asked for once the customer has answered, or now:
  - in `BotsDef`: "version 5 in W9b, one version for the wave, not frozen until W9b's gate (`0119`)";
  - in `TuningSet`: "version 9 in W9, not frozen; see `0112`, addendum".

#### R3-N4 (Notering): open from earlier rounds

R2-N1; round 1's N3, N5 and N7; the `MatchSetup` row; and N6's Q3 (see above). None blocks the freeze.

### What I checked in round 3

- **The diff.** `git diff 2bb08ee9 65975c2f`. In full: the code of `65975c2f`, `0113`, `0115`, `0117` and `0118`'s changes, and `granssnitt.md` and `moduler.md`. For the questions and the freeze: `spelprov.md`'s sections 1, 6, 9 and "Round 2".
- **FX_R18.25.** The only `api` change is `ShipDef.MOST_SETTLE` and Javadoc. Its ADR (`0118`) and `granssnitt.md` row are in the same commit.
- **Javadoc.** Every public member added or changed (`MOST_SETTLE`, `MOST_SIDE_FORCE`) has it. I read both. `compileJava` runs with `-Xdoclint:all/protected` (`build-logic/.../fysix.java-base.gradle.kts:34`), and compiled clean in `quick`.
- **The records against the checks.** `ShipDef`, `MotherDef`, `PartDef` and `SideThrustersDef`, component by component, against `DataChecks.ship`, `bounds`, `sideThrusters` and `mother`.
- **The protocol.** Each ADR's count of questions against the protocol's rows for its letter.

### Not checked

- No `check`, `labb`, soak, balance series or render test. The figures in `0117`'s second round are the builder's, and I did not re-run them: the slide table, the bots' probe, the soak and `:ai:slowTest` unchanged, the balance row.
- Whether the slide and the bots' stand-off behave and feel as `0117` says. That belongs to the flight-lab judge, the levels review and the human check. I read them for determinism and for module boundaries only.
- I made no plant in `MotherShips` or `DuelBot`. `0117` lists the builder's plants.

**Round 3 verdict: no Hinder.** From the architecture side, the gate can pass once R3-B1 is answered in the protocol. The freeze of ship format 6, level format 10, rule format 2 and bots format 5 (and tuning 9, if P2 goes that way) is consistent in code, ADRs and `granssnitt.md`. `0118`'s narrowed claims are true, but for the shipped extreme in R3-N2.

## Round 4

**Verdict: no Hinder. Round 3's R3-B1 is closed, as are R3-N1, R3-N2 and R3-N3. One new Brist (R4-B1, `moduler.md` one round behind) and two Noteringar (R4-N1, R4-N2).** R4-B1 is a two-sentence fix to a document; no code or format changes.

Reviewed: `e0312b79` (branch `w9b-gate`: `65975c2f`, then the golden `9b09345a`, then `f692d493` and `e0312b79`), against `65975c2f`. I worked in the detached worktree `r4-ark`.

### What I ran

- **`./gradlew :sim:test --tests '*CrewedMotherShipTest' :ai:test --tests '*CrewedMotherShipBotsTest' :archtest:test` (once).** BUILD SUCCESSFUL in 39 s. In the XML results:
  - `CrewedMotherShipTest`: 18 tests, no failures. It holds the uncrewed mother ship's sum `0x3f354362c124d271` (`CrewedMotherShipTest.java:1169`).
  - `CrewedMotherShipBotsTest`: 4 tests, no failures.
  - `ArchitectureTest`: 27 tests, no failures.
- I did not run `quick`, `check` or the rest of `:sim:test` and `:ai:test`. The machine was shared and loaded.
- **Build files and rules.** No file under `build-logic/`, no `*.gradle.kts` and nothing in `archtest` is in `git diff 65975c2f e0312b79`. No rule is switched off or weakened.
- **No `api` package, format, data file or `FormatVersion` changed.** The code changes are in `sim.internal.MotherShips` and `ai.internal.DuelBot` only, so FX_R18.25 asks for no new ADR.
- The worktree was clean after the run (`git status`). The only change I leave is this section.

### Round 3's findings

**R3-B1 (the protocol's G9, F11 and part 6): closed, as of `f692d493`.**
- G9 (`spelprov.md:365`) now carries both halves of `0118` Q9: the side thrusters' two new bounds, and whether the values with no upper bound may freeze so. It names the same values as `0118`'s "What is not bounded", the part count and direction included.
- F11 and part 6's "What is new" give the order turrets, shield generators, core, the stand-off and the probe's times, as `0117` Q11 and its second round do.
- Part 6 step 3 and its box ask about the slide, not about stopping short.
- The build is moved on, but to `9b09345a`, which predates the slide that part 6 now describes: see R4-N2.

**R3-N1 (`SLIDE_STEP`/`SLIDE_STEPS` Javadoc): closed.** `MotherShips.java:81-93` now says the slide may keep a little less speed than running exactly along a wall, that the field's edges are slid along exactly, and that a helm within 3° of straight at a wall or a body stops. That is what I worked out in round 3.

**R3-N2 (`0118`'s table and list): closed.**
- `0118:150` gives 8 mines and 8 bombs. I checked them in `assets/data/ships/enemy-minelayer.json:20` and `enemy-bomber.json:20`.
- `0118:158` adds the part count and `directionDegrees`, with why each is harmless.

**R3-N3 (`BotsDef` and `TuningSet` rows): closed.**
- `granssnitt.md`'s `BotsDef` status column says version 5 is W9b's one version, not frozen until W9b's gate, and points to `0119` and `0112`'s Q4.
- The `TuningSet` status column says version 9 is W9's and not yet frozen, at W9's gate or at W9b's as the customer answers (`0112`, addendum, Q4).

**R3-N4 (open from earlier rounds): unchanged.** R2-N1 (`moduler.md`'s `format` row version numbers, still right), round 1's N3 (`LevelV9ToV10`'s `static {}` block), N5, N7, the `MatchSetup` row and N6's Q3. None of them is in this diff. None blocks the freeze.

### Determinism, tuning numbers and Javadoc in the new code

- **Added and changed lines in `sim/src/main` and `ai/src/main`.** I scanned every one. There is no `Math.`, `HashMap`/`HashSet`, `Set.of`/`Map.of`, `Random`, thread, clock, parallel stream, non-final static field or `System.out`/`err`.
  - `drawsApart`, `slides` and `reach` use `StrictMath` throughout (`cos`, `sin`, `sqrt`, `toRadians`, `hypot`, `max`, `abs`).
  - They loop in a fixed order: parts by index, free bodies by index, the two axis steps, then `k = 1 … SLIDE_STEPS`.
  - The ties in `slides` are settled by that order ("of two that keep as much, the one tried first"), not by anything that varies.
  - `Math.` appears only in the new tests. They are outside the determinism rules, like the 358 other uses in `sim/src/test`.
- **The slide's choice.** I checked the arithmetic behind "turned further, a step keeps less" (`MotherShips.java:713` on). A turned step's velocity, dotted with the asked one, is `cos² k·SLIDE_STEP · |v|²`. An axis step's is `nvx²` or `nvy²`. Both are in the same units. The first turned step that fits is the best of the turned steps, and the `break` on `kept <= best` is sound.
- **`drawsApart` reads and writes only the mother ship's own arrays.** It reads the other mother ships' parts through `FreeBodies`' `anchored`, `mother`, `x`, `y` and `defs`. It runs only for a steered mother ship (`helm != Crew.NONE`, engine standing; `MotherShips.java:586`, `:602-604`). So an uncrewed mother ship moves as before, and the uncrewed sum holds.
- **No tuning numbers.** `drawsApart`'s threshold, `touch`, is derived from the class's `maxSpeed`, `turnRate` and reach, and from `DT`. The step's speed and acceleration are the class's own. No literal was added apart from the axis array's layout. Bots format 5 and ship format 6 are not touched.
- **`DuelBot.awayFromCrash`** (`DuelBot.java:1302-1312`) now loops over `view.motherShips()`, an ordered list from `WorldView`. It skips the destroyed ones and those with no crew, and only reads. The bot still returns only a `PlayerInput`. `partOf` is still used (`DuelBot.java:1950`, the stand-off), and its Javadoc is updated.
- **Javadoc.** All the new and changed members are private, so the build's doclint does not see them. I read them all anyway: `drawsApart`, `slides`, `allows`, `reach`, the two constants and the class comment. They agree with the code, but for one sentence (R4-N1).

### Docs against code

- **`0117`'s third round** describes `drawsApart`, the new slide choice and the bots' crash check as the code has them. It names the order (after the turn in place, before getting away), the touch distance (0.41 e for the game's carrier), and that only a steered mother ship next to another is affected. It also says the sum of directions is not shown to be needed. That is said honestly in "Not checked".
- **`granssnitt.md`** needs no new row: no `api` changed.
- **`moduler.md`** lags: R4-B1.

### New findings

#### R4-B1 (Brist): `moduler.md`'s `sim` and `ai` rows stop at `0117`'s second round

- **Where:** `docs/arkitektur/moduler.md:26` (`sim`) and `:27` (`ai`).
  - The `ai` row ends "it stands off outside that ship's reach, and its crash check sees that ship's parts (`0117`, addendum of the W9b gate and its second round)". Since `e0312b79` the crash check sees the parts of every mother ship that people crew, its own team's included (`DuelBot.java:1302`).
  - The `sim` row says a steered mother ship "slides along a wall, the field's edge or a body … and gets away from a wall or corner (`0117`, addendum and its second round)". Since `e0312b79` it also draws apart from another mother ship whose parts hold it (`MotherShips.drawsApart`). Since `f692d493` the slide takes the step that keeps most speed.
- **Why it matters:** the row is the module's description. Round 3 found it in step and said so. `e0312b79` changed what both modules do and did not touch it. The `ai` row now reads as if a bot sees only the carrier it attacks, which is the behaviour the telemetry and flight-lab reviews found wrong.
- **Fix:**
  - `ai`: "… its crash check sees the parts of every mother ship people crew (`0117`, … second and third rounds)".
  - `sim`: add "and draws apart from another mother ship whose parts hold it (third round)".
  - No dependency changes, so `allowedModuleDependencies` stays as it is.

#### R4-N1 (Notering): `drawsApart`'s Javadoc says it comes last, and its review reference is ambiguous

- **Where:** `MotherShips.java:638-646`.
- **The order.** The Javadoc says it is tried "when nothing else it tries moves it". It is tried before `getsAway` (`:603`), as `0117:296` and the class comment say, and that order is why it works (`0117`'s third round). The method's comment says the opposite of the code.
- **The reference.** "gate review W9b, round 3, R3-B2" does not say which review. This file's round 3 has no R3-B2; it is `banor-grind.md`'s. `0117` names it ("levels review R3-B2").
- **A behaviour I worked out and did not measure.** A steered carrier whose helm is idle but still has speed can reach `drawsApart` too. With the helm idle, `turn` is 0 and the asked velocity is 0. If the slowing step does not fit and no slide fits, it then accelerates away from the touching parts, by `accel·DT` that step. It is a small push, the size of one step's braking, and it acts only between two mother ships in contact. `0117` does not mention it. It is for the flight-lab judge or the human check, not for the architecture.
- **Fix (optional):** "when the move, the slide and the turn in place have failed, before getting away", and "(levels review, `banor-grind.md` R3-B2)".

#### R4-N2 (Notering): the protocol names `9b09345a`, a build in which the slide it describes still held

- **Where:** `spelprov.md:7`, `:58` and `:499-501` name `9b09345a` as the build it was checked against, and "or later" as the one to play.
- **Why it matters:** part 6 step 3 now says the helm "slides along … a wall or the planet at a slant". That is true from `f692d493`, not at `9b09345a`, where the flight-lab judge measured 1 e in 60 s along a 45° face (`0117`, third round). A player at exactly `9b09345a` would see the helm held.
  - `e0312b79`'s two changes make no line of part 6 untrue. Östra is the computer's there, so no two helms meet. The team-1 bots now also keep clear of Västra's parts while they attack something else, but the protocol does not describe the crash check.
  - The protocol's own rule ("if you play a later build, ask the builder first to check this protocol against it") covers this.
- **Fix:** name `e0312b79`, or the merge into `w9b`, as the build. Say "builds before `f692d493` lack the slide along a slanted face".

### Also not shown

- **Whether `game-crew.png` still matches at `e0312b79`.** It was approved and committed (`9b09345a`) against `65975c2f`. `f692d493` changes the helm's slide, and `e0312b79` changes which mother ships every bot's crash check sees. If the probe has a bot that does not attack Västra, its check now sees Västra too. I did not check the probe's seats. Render tests run in `check`, not in what I ran, and `0117`'s third round does not mention them. The gate's `check` will show it.

### What I checked in round 4

- **The code diff,** in full: `git diff 65975c2f e0312b79` for `sim/src/main`, `ai/src/main` and the two test files' added lines.
- **The docs diff:** `0117`'s third round and its "Not checked", `0118`'s two lines, `granssnitt.md`'s two rows, `moduler.md`'s `sim` row, and `spelprov.md`'s changes and "Round 3".
- **Each of round 3's findings** against those diffs and against the ship data files.

### Not checked

- `quick`, `check`, `labb`, the soak, `:ai:slowTest` and the balance series. The figures in `0117`'s third round are the builder's: the slide and draw-apart tables, the bots' contact counts, and the unchanged soak and bots reports. I did not re-run them.
- Whether the slide and drawing apart behave and feel as `0117` says. That is for the flight-lab judge, the levels review and the human check. I made no plant in `MotherShips` or `DuelBot`; `0117` lists the builder's.

**Round 4 verdict: no Hinder.** From the architecture side, the gate can pass once R4-B1 is fixed in `moduler.md`. The new code keeps to the determinism rules, adds no tuning numbers, and changes no `api` or format. The freeze of ship format 6, level format 10, rule format 2 and bots format 5 (and tuning 9, if P2 goes that way) is unaffected by this round.

## Round 5

**Verdict: no Hinder, and no open Brist. Round 4's R4-B1 is closed, as are R4-N1 and R4-N2. One new Notering (R5-N1).** `332fa502` changes only `sim.internal`, and its documents follow it: `0117`'s fourth round and `moduler.md`'s `sim` row. It changes no `api` package, format, data file or `FormatVersion`.

Reviewed: `ee12fb25` (branch `w9b-gate`: `e0312b79`, then `3bcb180f` (the speed bound's test, `moduler.md`, `drawsApart`'s Javadoc and the round-4 reports), `332fa502` (the step apart from whatever holds a carrier) and `ee12fb25` (the protocol)), against `e0312b79`. I worked in the detached worktree `r5-ark`.

### What I ran

- **`./gradlew :sim:test --tests '*CrewedMotherShipTest' :ai:test --tests '*CrewedMotherShipBotsTest' :archtest:test` (once).** BUILD SUCCESSFUL in 1 min 59 s, on a machine with a load average near 80. In the XML results:
  - `CrewedMotherShipTest`: 21 tests, no failures. That is round 4's 18 and `332fa502`'s three: the wedge against the planet, the press against the planet, and the corner, path and anchored object.
  - `CrewedMotherShipBotsTest`: 4 tests, no failures. `:ai:test` came from Gradle's build cache, which keys on the inputs, so the result is this tree's.
  - `ArchitectureTest`: 27 tests, no failures.
- **`:ai:test --tests '*MatchDeterminismTest'`:** 2 tests, no failures. So the medium duel's reference sum holds. `CrewedMotherShipTest.aMatchWithoutCrewsSumsAsBeforeThem` holds the uncrewed mother ship's sum `0x3f354362c124d271`, and it passed in the run above.
- **One probe**, a test file in `sim`, run twice and deleted. The game's carrier, crewed, on a 4 000 e field with a wall edge and with a soft edge, was driven at full throttle for 120 s at headings 90°, 0°, 45° and 200°, then held at full throttle for 5 s more. I wanted to know whether the step apart now makes a carrier driven head on at an edge shiver instead of stop. It does not:
  - head on (90° and 0°), it stands with its centre 178 e from the edge, the room it keeps. Over the 5 s it creeps along the edge by under 0.000 03 e, at under 0.000 01 e/s. That is the float drift the existing corner test allows for ("a millionth of an e/s");
  - into the corner (45°), it does not move at all;
  - at 200°, it slides along the edge at 8.6 e/s.
  - Edge kind made no difference. With its room kept, no part comes within the touch distance (0.41 e) of the edge, so the step apart is not reached. I did not probe a carrier that has lost its room.
- The worktree was clean after the runs (`git status`). The only change I leave is this section.
- **Build files and rules.** No file under `build-logic/`, no `*.gradle.kts` and nothing in `archtest` is in `git diff e0312b79 ee12fb25`. No rule is switched off or weakened.
- I did not run `quick`, `check`, `labb` or the rest of `:sim:test` and `:ai:test`, since the machine was loaded.

### Round 4's findings

**R4-B1 (`moduler.md` one round behind): closed, in `3bcb180f` and `332fa502`.** I compared the old and new rows word by word (`git diff --word-diff e0312b79 ee12fb25 -- docs/arkitektur`).
- `ai` (`moduler.md:27`): "its crash check sees the parts of every mother ship people crew, its own team's too (`0117`, addendum of the W9b gate and its second and third rounds)". That is what `DuelBot.awayFromCrash` does, and the text I proposed.
- `sim` (`moduler.md:26`): the helm slides "taking the step that keeps the most speed" (`f692d493`), and "draws apart from whatever holds its parts, another mother ship, a body, a wall or the field's edge (`0117`, addendum and its second, third and fourth rounds)" (`e0312b79`, `332fa502`).
  - The row does not name a moon's path or an anchored object. "A body" and `0117` cover them, so I do not count that as a gap.
- No module's responsibility or dependencies changed, so `allowedModuleDependencies` needs nothing.

**R4-N1 (`drawsApart`'s Javadoc): closed.**
- **The order.** The Javadoc now says "when the move, the slide and the turn in place have failed, before it tries to get away along its nose or tail". That is what the call at `MotherShips.java:603-605` does.
- **The reference.** It now says "levels review of the W9b gate, R3-B2 and R4-B1", which is `banor-grind.md`'s.
- **The idle helm.** I said a steered carrier whose helm is idle can reach the step apart. Since `332fa502` it can do so against anything, not only another mother ship. I worked it out again and did not measure it. The change of velocity is held to `accel·DT`, as when braking, and it only turns the last braking step into a step of up to 0.067 e/s away from what touches. That is too small to matter for the architecture.

**R4-N2 (the protocol's build): closed, as of `ee12fb25`.** `spelprov.md:7` and `:58` now name `332fa502`, the last code commit, and say what each older build lacks: "before `f692d493` … the slide along a slanted face or the planet". The protocol's "Round 4" says what changed. Part 6 gains the step away and the two-carriers try, and F11 asks about uncrewed mother ships.

### `332fa502` against the rules

- **FX_R18.25 and the documents.** The code change is in `sim.internal` only: `MotherShips`, `Bodies` and `Walls`. No `api` type, format, data file, `FormatVersion` or tuning value changed, so no new ADR is required and `granssnitt.md` needs no row. `0117`'s fourth round and `moduler.md`'s `sim` row are in the same commit anyway, and they describe the code:
  - what the carrier steps away from;
  - the order: after the turn in place, before getting away;
  - that only a carrier at the helm reaches the rule;
  - the touch distance;
  - the speed bound.
- **What touches is what `clear` refuses.** I compared `drawsApart` (`MotherShips.java:653-712`) with `clear` (`:924-957`), kind by kind:
  - the field's bounds: `cx - r < touch` against `cx - r < 0`, and the same for the other three sides;
  - the walls: `Walls.addAway` against `distanceToNearestEdge`. Both skip the same `off` edges, so an open door and a worn piece count the same way in both;
  - a body, at `nextX`/`nextY`, against the same;
  - a body circling a still centre: `Bodies.addAwayFromPath` against `inPathOf`, with the same centre and the same gap;
  - an anchored object: `free.anchored[f] && free.mother[f] != m` in both. The third round's `free.mother[f] < 0` exclusion is gone, as the Javadoc says.

  `clear` also refuses a centre inside a wall (`walls.contains`), which `drawsApart` has no term for. A standing part is never inside a wall, since every step is taken only where `clear` holds, so this is not a gap. See R5-N1 for how the two lists are kept together.
- **Determinism.** I scanned every added line in `sim/src/main`. There is no `Math.`, `HashMap`/`HashSet`, `Set.of`/`Map.of`, `Random`, thread, clock, parallel stream, non-final static field or `System.out`/`err`.
  - The only new `static` is a method, `MotherShips.addAway`.
  - Square roots, `abs`, `min` and `max` are `StrictMath`.
  - The sum is built in a fixed order: parts by index, then the edge, walls by edge index, bodies by index, and anchored objects by index.
  - The integer terms of the field's edge add `+0` or `±1` exactly.
  - `new double[2]` per call is only on the path where the move has already failed.
- **"The same step as the third round".** `0117` says that where only another mother ship touches, the code adds the same directions in the same order. The order is the same. The touch test is now `apart - (r + R) < touch`, where it was `apart - r - R < touch`. These two can differ in the last bit, but only for a gap within one rounding of the touch distance. That is no threat to determinism, since each run computes the same, and no recorded sum includes a crewed carrier in contact.
- **Javadoc.** The new methods are package-private or private, so doclint does not see them. I read them all anyway: the class comment, `drawsApart`, `MotherShips.addAway`, `Walls.addAway` and `Bodies.addAwayFromPath`. Each agrees with its code.
- **Nothing unused.** `Walls.addAway` and `Bodies.addAwayFromPath` are each called once, from `drawsApart`.
- **No tuning numbers.** No literal was added apart from the field edge's `1` and `0`. The touch distance is derived as before.
- **The test of `3bcb180f`.** The two-carrier tests and the edge test now check every step that a carrier's speed grows by no more than its acceleration allows in a step, and stays within its top speed. `0117` reports the plant that caught the third round's step apart without that bound. I did not re-plant it.

### New findings

#### R5-N1 (Notering): the step apart keeps its own copy of what `clear` refuses

- **Where:**
  - `MotherShips.drawsApart` (`:668-684`) lists the kinds of things that touch, and `clear` (`:924-957`) lists the kinds it refuses. The Javadoc ties them together ("What touches is what `clear` keeps its parts from"), and so does `0117`. Nothing in the code does.
  - `Walls.addAway` (`Walls.java:717-735`) repeats `Geometry.distanceToSegment`'s projection line for line, to get the nearest point as well as the distance.
  - `Bodies.addAwayFromPath` (`Bodies.java:199-216`) repeats `inPathOf`'s centre and gap test. Its caller tests `circlesStillCentre` before the call, and the method tests it again.
- **Why it matters:** `332fa502`'s fourth-round plants show that the step apart needs each kind it has today. No test fails if `clear` gains a kind that `drawsApart` lacks, or if one copy of the projection or the centre changes and the other does not. A carrier could then be held again by the new kind, which is the shape of the levels review's R4-B1.
- **Fix (optional):**
  - a `Geometry` helper that gives the nearest point on a segment, used by both `distanceToSegment` and `Walls.addAway`;
  - a `Bodies` helper for a path's centre;
  - a line in `clear`'s Javadoc pointing to `drawsApart`.

  There is no build rule to propose: this is a pairing inside one class.

### Findings still open across all rounds

None is a Hinder or a Brist. None blocks the gate or the freeze.

- **Round 1 N1, remainder (= part F's N3):** the status column of `granssnitt.md`'s `MatchSetup` row still ends at W8's freeze (`0098`). `MatchSetup.crews` is in the description only.
- **Round 1 N3:** `LevelV9ToV10.java:26` fills a private static map in a `static {}` block, as W9's `LevelV8ToV9.java:25` and `SettingsV2ToV3.java:25` do. The ArchUnit rule W9 proposed (no static initializer in a deterministic module constructs a `java.util` collection) is not taken up.
- **Round 1 N5:** the plan's W10 "Leveranser" (`genomforandeplan.md:375`) still names only `ShipState.side` among W9b's changed records.
- **Round 1 N6, remainder:** `0118` Q3 (`0118:101`) asks about weapons, equipment and magazines in the ship editor, not side thrusters. `0118:160` does say the editor shows none.
- **Round 1 N7:** the per-part Noteringar, as round 1 listed them:
  - part C A3;
  - part F N1 (crews derived again on playback), N2 and N5;
  - part G R2-N1 (no test that a match in the game's classes keeps its checksum) and N5;
  - part E N3 and R2-N3;
  - part H N2, N3, N4 and R2-N1;
  - part B N7.
- **R2-N1:** `moduler.md`'s `format` row cites version numbers that no test holds. They are still right: level 10, ship 6, rules 2, bots 5, tuning 9 and settings 3 agree with `FormatVersion`.
- **R5-N1:** above.

Closed over the rounds: B1–B3, N2, N4; R2-B1, R2-B2, R2-N2, R2-N3; R3-B1, R3-N1, R3-N2, R3-N3; R4-B1, R4-N1, R4-N2. R2-N4, R3-N4 and N7 itself are summaries of others.

### Also not shown

- **Whether `game-crew.png` still matches.** It was approved against `65975c2f`. `f692d493`, `e0312b79` and `332fa502` each change how a crewed carrier or the bots near it move. Render tests run in `check`, which I did not run, so the gate's `check` will show it.
- **The levels review's R4-N4,** two mother ships placed overlapping still freeze. `0117` leaves it open as a change to the match's check. It is not an architecture finding, and I name it only because the check would live in `sim`'s `LevelRules`.

### What I checked in round 5

- **The code diff,** in full: `git diff e0312b79 ee12fb25 -- sim/src/main`, and the test names and helpers of `CrewedMotherShipTest`.
- **The docs diff:**
  - `moduler.md`, word by word;
  - `0117`'s fourth round and its "Not checked";
  - `spelprov.md`'s changes and its "Round 4".
- **The open findings of rounds 1 to 4,** each against the tree at `ee12fb25`. I read the `granssnitt.md` `MatchSetup` row, `0118:101` and `:160`, `genomforandeplan.md:375`, the three `static {}` blocks in `format/internal` and `moduler.md:25`.

### Not checked

- `quick`, `check`, `labb`, the soak, `:ai:slowTest` and the balance series. The figures in `0117`'s fourth round are the builder's, and I did not re-run them: the 144 presses, the table, the plants, and the soak shown by reading.
- A carrier that has lost its room, pressed head on, and whether it shivers there. Whether the step apart feels as `0117` says belongs to the flight-lab judge, the levels review and the human check. I made no plant in `MotherShips`.

**Round 5 verdict: no Hinder, and no open Brist.** From the architecture side the gate can pass. `332fa502` keeps to the determinism rules, adds no tuning numbers, and changes no `api` or format, and `moduler.md` and `0117` follow it. The freeze of ship format 6, level format 10, rule format 2 and bots format 5 (and tuning 9, if P2 goes that way) is unaffected. The open Noteringar above can be carried past the gate.
