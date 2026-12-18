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
