# W5 architecture review: `editor-core`

Reviewer: the `arkitekturvakt` agent. Date: 2026-12-01. Scope: commits `d81f40f..509d4b4` (six `feat(editor-core)` commits on top of `ff718aa`) and the uncommitted, staged change to `EditorDefaults` and `DocumentTest`. This report changes nothing else.

Severities: **Hinder** (the gate may not be passed), **Brist** (to be fixed in this wave), **Notering** (a note).

## Verdict

No Hinder. The module is well placed. It is pure, split into `api` and `internal`, and wired into the dependency table and `archtest`. It reaches the simulation only through `sim.api` (`Simulations.check`, `Simulations.create`, `Simulation.step(TickInput, …)`, `WorldView`). Every commit that changed an `api` package also changed `docs/adr/0058` and `granssnitt.md`. Five Brister should be fixed in W5:

- the editor's check judges levels differently from the game;
- the physics aids depend on sim behaviour that `sim.api` does not promise;
- nobody has decided where the editor window's logic will live;
- the staged change cannot be committed as it stands;
- the ADR's StrictMath claim is not enforced, and the module doc says otherwise.

## What I checked

Checked (run, read or seen myself):

- `./gradlew quick`: BUILD SUCCESSFUL. Every task was up to date from an earlier build of the same inputs. `kravCheck`: 409 requirements, 111 done, 191 cited by tests.
- `./gradlew :editor-core:test --rerun` and `:archtest:test --rerun`, so that I saw them run on this tree, staged change included. editor-core: 55 tests in 8 classes, 0 failures. archtest: 25 tests, 0 failures, `editorLogicHasNoClockRandomnessThreadsOrStaticState` among them.
- No rule was switched off or weakened in the range. `build-logic/`, `tools/hooks/`, `ArchitectureRules.java`, `CatchBlocks.java` and the planted faults are unchanged (`git diff ff718aa..HEAD` over them is empty). There is no `@Disabled`, `@Tag` or assumption in the editor-core or archtest tests. The test task still excludes only `render`, `soak` and `perf`.
- FX_R18.25 per commit: all six commits touch `editor-core/.../api/` together with `docs/adr/0058-the-editors-logic.md`, `docs/arkitektur/granssnitt.md` and `moduler.md`.
- Read in full: every main source file of editor-core (`api` and `internal`); `AidsTest`, `CheckTest` and `Shipped`, and the parts of `CommandsTest`, `SchemaTest`, `UndoTest`, `ObjectListTest` and `DocumentTest` cited below; ADR 0058; `docs/arkitektur/moduler.md`; the `granssnitt.md` rows. Also the diffs to `build.gradle.kts`, `settings.gradle.kts`, `archtest/build.gradle.kts`, `ArchitectureTest.java`, `assets/levels/flyglabb.json` and `docs/material.md`.
- Read for context: `ArchitectureRules`, `CatchBlocks`, `tools/hooks/pre-commit`; `Simulations`, `WorldView` (the gravity queries), `LevelRules`, `Ships.acceleration`, `Jets`, `Abilities.brake`, `World.java:412`, `Bodies.java:145-160`, `Tuning.problem`; `GameData.java:80-101`; `FormatException`, `LevelChecks`; ADRs 0002, 0007, 0011 and 0038 (the passages on module kinds, client rules and catch blocks) and 0056 (the duel needs two); the W5 section and module table of `docs/genomforandeplan.md`.
- Greps over editor-core main code:
  - no `Math.` (only `StrictMath`);
  - no `HashMap`, `HashSet`, `Set.of` or collectors;
  - `Map.of` three times, each with a single entry;
  - no threads, clock or `Random`;
  - reflection only in `RecordFields`, `Schema` and `Levels`;
  - no `setAccessible`;
  - all static fields `final`.
- A rough scan for methods that are declared but never called in editor-core main code. It found none in `internal`; the `api` methods without a caller are listed in N6.
- Commits in the range touch no file under `client-gdx/` or `desktop/`.

Not checked or only assumed (each one says so where it is used):

- I did not reread every earlier ADR in full, only the passages listed above.
- I did not measure how long the physics aids take.
- I did not change code to try a mutation, so "a test would catch it" is reasoned from reading the tests.

## State per module

| Module | State |
|---|---|
| `editor-core` (new) | Pure (`fysix.pure-module`), `api` + `internal`; depends on `format` and `sim` (`api` scope, which is needed because `PhysicsAids.probe` returns `sim.api.PredictedPath`), tests on `testkit`. Whole-state undo over immutable records; reflection kept in one place. Under the client's rules in `archtest` (no clock, seeded randomness only, no threads, no mutable static state), plus `api`/`internal` layout, no presentation libraries, no outside libraries, no console and no network. |
| `archtest` | editor-core added to `GAME_MODULES`, `PURE_MODULES`, `GAME_CODE`, the classpath import, the catch-block module list and `ownCodeOnly`. No rule changed. |
| Root build | `allowedModuleDependencies` has `:editor-core → {format, sim}`, tests `{testkit}`; `archtest` tests may use it. Agrees with `moduler.md`'s row. |
| `format`, `sim`, `session`, `client-core`, `ai` | Unchanged in the range. |
| `client-gdx`, `desktop` | Unchanged in the range; no editor code yet. |
| Data | New `assets/data/editor/defaults.json` (level format 5, listed in `docs/material.md`). `assets/levels/flyglabb.json` gets a second start point (recorded in ADR 0058's check addendum). |

## Findings

### B1 — Brist: the check judges start points with another ship and other rules than the game and the aids

- **What:** `LevelCheck` calls `Simulations.check(level, tuning, 1)` (`internal/Checks.java:47`). With no pilots, the simulation judges start points with the flight-lab ship: `tuning.shipRadius` and `tuning.shipThrustAccel` (`sim/.../LevelRules.java:118-119`), under the lab's rules (`Rules.lab`, `LevelRules.java:31`). The game judges every shipped level differently. It calls `Simulations.check(new MatchSetup(level, tuning, set, weapons, pilots, 0L, mode))` with four Fighters, for every rule set and every mode, and refuses to start if one fails (`client-core/.../GameData.java:85-101`). The physics aids measure "too strong" against the Fighter, at engine force over full mass (`api/PhysicsAids.java:43`).
- **Why it matters:** today the two engines agree only because the data happen to give the same numbers: `ship.thrustAccel` = 200, and the Fighter gets 2200 / (10 + 100 × 0.01) = 200; both radii are 6. `CheckTest.java:95` even calls the lab value "the Fighter's 200". The check could drift from the game in two ways:
  - a change to `fighter.json` or `tuning.json`;
  - a rule set with `gravityFactor` ≠ 1, or a new ship class.

  Then the editor would pass levels the game refuses at start-up, and the check and the gravity overlay would disagree about the same start point (FX_R11.07 vs FX_R11.12). The editor also keeps its own copy of "a race needs a gate" (`Checks.java:94-96`). The format has that rule (`LevelChecks.java:165-167`), and so does the simulation's match check (`LevelRules.java:46`).
- **Fix:** let the check ask the simulation what the game asks: `Simulations.check(MatchSetup)` for each mode the level names, with the Fighter (and the rule sets), exactly as `GameData` does. Then the duplicate mode rules can go. How many players a level built by a player must hold is the customer's call. The game requires four for shipped levels, and the editor two for a duel (ADR 0056). Whatever is decided should be one number, used in both places.

### B2 — Brist: the physics aids depend on sim behaviour that `sim.api` does not promise (question 1)

- **What:** `internal/ProbeWorld` builds a private world by stripping the level down to its gravity:
  - it empties the walls and other objects, and sets `modes` to `["duel"]`;
  - it searches up to 64 grid places, plus the level's own start points, for one that `Simulations.check` accepts;
  - it sets `ship.thrustAccel` to `Double.MAX_VALUE` (`ProbeWorld.java:47-59, 83-106`).

  It then steps that world from tick 0 to the time asked for (`ProbeWorld.java:72-78`).
- **What I found when I read the sim:** the trick works today. It touches only a private copy of the tuning and a private `Simulation`, and it goes through `TickInput` and `WorldView` like any client. No real match is affected. A test exercises it. `AidsTest.java:141-145` sets the level's pull to (0, −250), stronger than the 200 e/s² engine everywhere, so building the world can only succeed if the start-point check is bypassed. This last point is inferred from reading; I did not remove the trick to watch the test fail. But the trick rests on three things `sim.api` does not say:
  1. With no pilots, `Simulations.check` measures the engine as `ship.thrustAccel` (`LevelRules.java:119`).
  2. An idle lab ship never multiplies that value by anything greater than zero. I read the three uses: `World.java:412` is `thrustShare × acceleration`, which is 0 with no throttle; `Abilities.java:98` applies only while braking; `Jets.java:43` only while the engine is used. A future use, such as a factor applied with no input, would put Infinity or NaN into the probe ship.
  3. `Tuning.problem` has no upper bound for `ship.thrustAccel` (`Tuning.java:212`). Gravity values do have one.

  The world also has a ship nobody wants, and costs 1 to 65 calls to `Simulations.check` per `PhysicsAids.of`, plus one more world per gravity point. Because it can only step forward, moving the time slider backwards replays from tick 0, which costs in proportion to the time shown. The simulation, though, places bodies straight from the tick (`Bodies.java:145-160`). I did not measure the cost; this point is assumed.
- **Judgement:** acceptable as a stop-gap, not as the design. `sim.api` should offer what the editor needs. The smallest addition is to let `Simulations.create(level, tuning, 0)` make a world without ships, where only the level's structure is checked. The richer one is a read-only gravity view of a level at any tick, with `gravityAt`, `pullFrom`, `escapeSpeedAt`, `predictPath` and the bodies. Either is an addition to a frozen interface and needs its own decision note. Either removes the tuning trick, the mode rewrite and the search for a start point, and the second makes the slider O(1). If it cannot be done in W5, the minimum is a test in `sim` that pins down the contract the editor relies on (points 1 to 3), and a line in `Simulations.check`'s Javadoc saying that with no pilots it judges the tuning's ship.

### B3 — Brist: nothing says where the editor window's logic will live (question 5)

- **What:** `moduler.md:35` gives `client-gdx` the dependency "client-core (senare editor-core)". ADR 0058 (Consequences) says "`client-gdx` may depend on `editor-core` when the window is built", and the plan lists `client-gdx → client-core, editor-core` (`docs/genomforandeplan.md:95`). Neither says where these go:
  - tool state, selection and hit-testing;
  - turning a drag into an `Edit`, and applying snapping and the mirror preview;
  - the editor's camera, pan, zoom and overview map (FX_R11.17);
  - the switch to test play and back (FX_R11.01).

  The plan puts "editorn med scene2d och VisUI" in `client-gdx`.
- **Why it matters:** CLAUDE.md and ADR 0002 keep `client-gdx` to thin adapters. If the window depends on `editor-core` directly, that logic will land beside the scene2d widgets. The editor's level view would then also repeat the game's scene building and camera, which live in `clientcore.internal` and are reachable only through `clientcore.api`. Test play needs `GameSession`/`Match`, which are in `client-core` too.
- **Fix, before the window's first commit:** decide in an ADR. My suggestion is an `EditorSession` in `clientcore.api`, beside `GameSession` and `LabSession`. It would hold the tools, selection, camera and test-play switch on top of `editor-core`, and produce a `DrawList`. `client-gdx` would only host the VisUI panels and menus and pass on their events. The table then gets `:client-core → {session, editor-core}`, `:client-gdx` stays `{client-core}`, and `moduler.md`'s row and diagram change to match (see N8). **Proposed build rule:** an archtest rule, with a planted fault, that no class in `client.gdx` constructs an `editorcore.api.Edit` record or calls `LevelDocument.apply`. Edits would then be made only in pure code.

### B4 — Brist: the staged change cannot be committed as it stands

- **What:** the staged change removes the public method `EditorDefaults.prototypes()` from `editor-core/.../api/EditorDefaults.java` and adds `DocumentTest.defaultsWithoutAnObjectOfEachKindAreRefused`. No file under `docs/adr/` is staged.
- **Why it matters:** `tools/hooks/pre-commit:24-29` refuses any commit that stages an `/api/` Java file without a `docs/adr/` file (FX_R18.25).
- **Fix:** add a line to ADR 0058's bullet on the defaults, for example that prototypes are given one kind at a time by `prototype(kind)`. Stage it with the change. The removal itself is right (FX_R18.11).

### B5 — Brist: the StrictMath claim is not enforced, and the module doc says otherwise (question 4)

- **What:** ADR 0058 says editor-core "is not held to the replay rules … but it uses `StrictMath` so that a saved level comes out the same on every platform". `moduler.md:11` says "`client-core` och `editor-core` får använda `Math`". The archtest test applies only the client's four rules (`ArchitectureTest.java:115-126`), whose own Javadoc says "what it computes is saved". ADR 0011:28 allowed `Math` in `client-core` because "det den räknar visas bara" (what it computes is only shown). That reason does not hold for a module whose output is saved.
- **Why it matters:** a future `Math.sin` in `Transforms` would break the ADR's promise, and no rule would notice.
- **Fix (a build rule, not an appeal):** add `ArchitectureRules.strictMathOnly(EDITOR_CORE)` to `editorLogicHasNoClockRandomnessThreadsOrStaticState`. By my grep it passes today, since there is no `Math` in editor-core main code. Then change `moduler.md:11` to say editor-core uses `StrictMath`.

  Optionally add `stableIterationOrder` too. It needs only three single-entry `Map.of` replaced (`ProbeWorld.java:91, 99`, `EditorDefaults.java:29`), and gives byte-stable saves.

  Hash order cannot affect anything today. I checked that the only hashed collections are a `LinkedHashSet<ObjectId>` (insertion order) and an `EnumMap`. The full replay rules are not needed: nothing in editor-core is replayed, and it reaches the simulation only through `sim.api`.

### N1 — Notering: `Checks.failed` stretches the catch-block convention (question 2)

- **What:** `Checks.readable` catches `FormatException` and passes it to `failed(e, out)` (`internal/Checks.java:65-84`). `failed` puts the message into the list of problems the user sees, unless it is already there. It does not log. `CatchBlocks` accepts this because of the name (`CatchBlocks.java:22-24`). Its Javadoc says a method named `fail` or `failed` "log it" (`CatchBlocks.java:14-16`). ADR 0038:28 says only "hand the error to a method named `fail` or `failed`". The one other `failed` in the code (`AudioDirector.java:385`) does log.
- **Judgement:** within the intent of FX_R18.10 ("Fel får inte sväljas tyst"). The error is not silent: it becomes the check's result and is shown to the builder, and a validation result needs no stack trace. But the name now carries two meanings, and the rule's Javadoc is no longer true. ADR 0038:34 already admits the rule "reads text, not code".
- **Suggestion:** best is to remove the catch. A non-throwing check in `format.api` (for example `LevelChecks.problems(level)` returning a list) would also lift the limit in ADR 0058 that "only the first is listed". Otherwise, change `CatchBlocks`' Javadoc to "log it or hand it to the user as a result", and record that in ADR 0058. **Proposed build rule:** let `CatchBlocks` also check that each `fail`/`failed` method declared in the same file throws or logs. That flags this case, so the rule and the format addition would go together.

### N2 — Notering: reflection over the records (question 3)

- **Judgement:** acceptable and well contained. The work is done in one class (`internal/RecordFields`); `Schema` and `Levels` read record components. It uses only public `format.api` records and their canonical constructors, with no `setAccessible`. A refused value names the field, and `SchemaTest` fails for any field without a description. That is the right trade for a property panel generated from the format (FX_R11.06, FX_R07.04). The cost is weak typing in the `api`: `SetField(…, Object value)`, `SetLevelField(…, Object)`, `LevelObject.def(): Record`, `SchemaField.defaultValue: Object`. Mistakes show up when the code runs, not when it compiles; the schema gives the panel the types.
- **Limit:** "a field added to the format needs no editor code" holds for setting a field and for the schema, not for geometry. These are hand-written lists:
  - `RecordFields.NULLABLE` (`RecordFields.java:21`);
  - `FieldTexts`' choices;
  - `Mirrors.OWN` (`Mirrors.java:24`);
  - `ObjectKind`;
  - above all, `Transforms.apply`'s per-type list of which fields move, turn or scale (`Transforms.java:51-133`).

  A new direction or size field, say a pad's heading, would be copied unchanged by Move, Rotate, Scale and the mirror. No test would fail.
- **Proposed build rules:**
  1. A test that classifies every field of every object record as place, direction, size or kept, and fails on an unclassified field, the way the schema test does for descriptions. Better still, put that class in `FieldTexts` and let `Transforms` read it.
  2. An archtest rule, with a planted fault, that only `editorcore.internal.RecordFields`, `editorcore.api.Schema` and `editorcore.internal.Levels` may depend on `java.lang.reflect`, so that reflection does not spread into `sim` or `format`.

  Whether a field may be null belongs to the format, beside `LevelDef.EDGES` and the other lists, rather than in the editor.

### N3 — Notering: a second calculation of where a body in orbit is

- **What:** `Transforms.atTimeZero` (`Transforms.java:199-221`) works out a body's place at time zero itself. It is used when a moon is moved alone (its new orbit radius and phase) and by `ObjectList.locate`. The simulation does the same in `Bodies.java:145-160`, adding the terms in a different order. The physics aids take the simulation's answer instead (`PhysicsAids.bodies`).
- **Why it matters:** today the two differ only in the last bits of a double. If the simulation's orbit rules change (the phase, the sense of a negative period, how a moon follows its body), moved moons and "go to" would be wrong. No test compares the two: `CommandsTest.java:218-224` and `ObjectListTest.java:71-76` use numbers worked out by hand.
- **Suggestion:** a test that compares `ObjectList.locate` with `PhysicsAids.bodies(0)` for every shipped level and for seeded random orbits. Or take the places from the `sim.api` addition in B2.

### N4 — Notering: the check reads where a problem is from message texts

- **What:** `Checks` finds the object a problem is about by matching `^(\w+)\[([^\]]*)\]` against the texts from the simulation and the format (`Checks.java:27, 193-206`). It strips `"level: "` off `FormatException` (`Checks.java:80`), and avoids listing a problem twice by comparing texts word for word (`Checks.java:81`, and the copied wordings at `Checks.java:89-95, 113-118`).
- **Why it matters:** neither `Simulations.check` ("each naming the offending entry") nor `LevelChecks` promises the `list[key]: …` form. If a wording changes, the problem loses its object or is listed twice. `CheckTest.only(...)` asserts the object for several messages, so this is partly guarded.
- **Proposed build rule:** write the `list[key]: …` form into the Javadoc of `Simulations.check` and `LevelChecks.structure`, and add a test in `sim` and `format` that every message they give matches it. Better is a structured problem record in those APIs.

### N5 — Notering: public documentation that does not match behaviour

- `CursorReading.Pass` says the paths before and after are worked out "with the bodies moving as they will" (`api/CursorReading.java:16-19`). The path before is a forward prediction of a throw in the opposite direction (`PhysicsAids.java:258-259`). That is the past path only when bodies stand still. ADR 0058 describes it correctly ("thrown the other way"); the Javadoc should too.
- `EditorDefaults.of` documents that it throws when the level lacks "a body with an orbit around a fixed point". The ADR says the defaults use "its first body with an orbit around a fixed point". The code instead requires that the *first* body with any orbit circles a fixed point (`EditorDefaults.java:31-50`). Make the three agree.
- `LevelDocument.apply(List.of())` records an empty undo step (`LevelDocument.java:183-194`). Either refuse it or document it.
- `FieldSample` promises that gravity points and zones are included. `WorldView.gravityAt`'s Javadoc mentions only bodies and the uniform pull (`sim/.../WorldView.java:150-159`), although the simulation does include them (`World.java:664-667` uses the same `Gravity` as `LevelRules`). The sim Javadoc should say so, since the editor relies on it.

### N6 — Notering: an `api` method nothing uses (FX_R18.11)

`LevelDocument.symmetry()` (`LevelDocument.java:145-147`) has no caller in main code and no test. The staged change removed `EditorDefaults.prototypes()` for the same reason. Either test it or leave it out until the window needs it. `PhysicsAids.fighterAcceleration`, `canUndo`, `canRedo` and `fileName` are used only by tests; that fits the rule's exception for an interface the next step will fill.

### N7 — Notering: static tables that could be changed

`FieldTexts.TEXTS` and `CHOICES` are `static final` `LinkedHashMap`s, filled in a static block (`FieldTexts.java:25-37`). They are never changed afterwards: `put` is private and called only from that block. They pass `noMutableStaticState`, which checks only `final`. `ArchitectureRules`' Javadoc leaves such fields to the reviewer. Wrapping them with `Collections.unmodifiableMap` makes them constant in fact.

### N8 — Notering: the dependency diagram in `moduler.md`

In `moduler.md:47-49` the `↑` under `client-gdx` hangs from editor-core's line. By the diagram's own key ("En pil pekar på det som används", an arrow points at what is used), that says editor-core uses `client-gdx`. It also shows an edge the dependency table does not have, although `moduler.md:17` requires the two to say the same. Redraw it when B3 is decided.

### N9 — Notering: the schema is not where the plan put it

The plan's module table gives `format` the "egenskapsschema" (property schema) (`docs/genomforandeplan.md:90`). It is in `editor-core`, and the units of the format's fields are a table in the editor (`internal/FieldTexts`), although units belong to the format (ADR 0004). ADR 0058 describes the design but not that it departs from the plan. Add a sentence on why: the format stays free of interface texts, and the schema test forces a description in the same commit as a new field.

## Answers to the five questions

1. **ProbeWorld and `ship.thrustAccel` = `Double.MAX_VALUE`:** acceptable as a stop-gap. It neither touches a real match nor bypasses `TickInput`, and a test exercises it. But it rests on sim behaviour that `sim.api` does not promise, so `sim.api` should offer a world without ships or a read-only gravity view (B2).
2. **`Checks.failed`:** within FX_R18.10's intent, because the error reaches the user as a listed problem. It stretches `CatchBlocks`' documented assumption that `failed` logs. Prefer a non-throwing format check, or update the rule's Javadoc and tighten it (N1).
3. **Reflection:** acceptable and well contained. The promise "no editor code for new fields" does not cover geometry or the other hand lists; add a classification test and a rule confining reflection (N2).
4. **Determinism rules:** the client's rules are the right base, but the module saves what it computes. Add `strictMathOnly` now, which is free; `stableIterationOrder` is optional (B5).
5. **`client-gdx` → `editor-core`:** decide before the window is built where tools, selection, the editor camera and test play live. I suggest `client-core` (`EditorSession`) with `:client-core → {session, editor-core}`, `client-gdx` unchanged, and an archtest rule that `client-gdx` makes no `Edit`s (B3, N8).

## Proposed build rules (summary)

| Finding | Rule |
|---|---|
| B5 | `strictMathOnly(EDITOR_CORE)` in the editor's archtest test (passes today); optionally `stableIterationOrder` |
| B3 | archtest: no class in `client.gdx` constructs `editorcore.api.Edit` records or calls `LevelDocument.apply`; planted fault |
| B2 | a `sim` test that pins down what the probe world relies on, if `sim.api` gets no world without ships in W5 |
| N1 | `CatchBlocks`: a `fail`/`failed` method in the same file must itself throw or log |
| N2 | a test that classifies every object-record field for `Transforms`; archtest: `java.lang.reflect` only in `RecordFields`, `Schema`, `Levels` |
| N4 | `sim`/`format` tests: every check message begins `list[key]` or `field:` as documented |

## What I cannot judge

Whether the editor is pleasant to use, whether the gravity overlay reads well, and whether a level can be built in a quarter of an hour (the W5 human check) need the window and a person. None of it is shown here.
