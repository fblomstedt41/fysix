# W9 architecture review (gate, round 1)

Reviewer: `arkitekturvakt`. Worktree `fysix2-w9`, branch `w9` at `f37d628d`, compared with `main` at `0e3e6201` (W8 merged): `git diff main...w9`, 408 files, +37,980 / −1,636. The earlier gate round's reports were lost; nothing in them was assumed. I changed no source, test, data, requirement or reference file; this report is the only file I wrote.

"Checked" below means I read the code or ran the command myself. "Assumed" means I did not.

## What I ran and read

- Read `docs/arkitektur/moduler.md`, the W9 rows of `docs/arkitektur/granssnitt.md`, `docs/genomforandeplan.md` § W9, and the W9 decision notes `0099`–`0107` where they touch interfaces, formats, packaging and code-versus-data choices.
- `./gradlew quick --console=plain`: **BUILD SUCCESSFUL in 19 s**, 98 tasks, 2 executed, 96 up to date. `archtest:test` and every module's `test` and `timedTest` were up to date from the earlier runs on the same commit. `kravCheck`: 414 requirements, 270 done, 361 cited by tests. Because everything came from the cache, **this run does not show how long a cold `quick` takes now**. I did not rerun it, since other reviewers are building in the same worktree.
- Checked for weakened rules: `build-logic/`, the root `build.gradle.kts` (`allowedModuleDependencies`), `settings.gradle.kts` and `ArchitectureRules` are unchanged since `main`. The only archtest change is three new entries in `SwedishLiterals` (the folder name `byggblock`, and two words of the failure screen). W9 added no `@Disabled`, no assumptions, no excluded tags and no `ignoreFailures`. It added two `@SuppressWarnings`, each with a stated reason (`ColourVision`: ImmutableEnumChecker; `HomeFiles`: ReturnsNullCollection). `-Xdoclint:all/protected` is still on `compileJava`.
- **FX_R18.25, per commit:** a script over every non-merge commit in `main..w9` looked for commits that change `*/api/*.java`, `FormatVersion`, `JsonCodec`, `DataChecks` or a `*VnToVm` migration without anything staged under `docs/adr/`. It found **none**. For merges, `git show --cc` lists six that resolved conflicts in `format.api`/`format.internal` files (`a9fb22e8`, `a0d05e6f`, `563d8f87`, `917de06d`, `cf0a1ef7`, `a573b09f`). Each joins W9's "one version for the wave" (level 9, tuning 9, settings 3), which `0100`, `0101`, `0105` and `0106` (addendum D1) record. No merge brought an interface change that no note covers.
- Every type W9 adds to an `api` package (`ColourVision`, `Glow`, `Light`, `StressMatch`, `BlockDef`, `DecorDef`, `LooksDef`, `MusicDef`) has a row in `granssnitt.md`. So do the changed `Match.setSlowdown`, `FreeBodyState.angle/spin` and `FormatVersion`. `FormatVersionRowTest` is in `quick`.
- Format versions: an old-version sample exists for each version W9 raised (`levels/v8`, `data/v8/tuning.json`, `data/v2/settings.json`, `records/v1`, `profiles/v1`). Each has its migration registered in `Formats` (`LevelV8ToV9`, `TuningV8ToV9`, `SettingsV2ToV3`, `RecordsV1ToV2`, `ProfilesV1ToV2`).
- Read in full or in their W9 diff: `ScreenPainter`, `InterfaceLayer`, `EditorSkin`, `PropertyPanel` and the conditionals in the `client-gdx` render diff; in `desktop`, `Game`, `LabMode`, `DesktopLauncher`, `StartCheck` and `build.gradle.kts`; in `sim`, `Mover`, `FreeBodies`, `World`, `Waves`, `Combat`, `Mission` and `FreeBodyState`; `Match`, `Slowdown`, `StressMatch`, `Ghost`, `BendingGrid`, `Glow`, `Light`, `ColourVision`, `FrameContext`, `LevelV8ToV9` and `SettingsV2ToV3`.
- Ran scans over the code W9 changed:
  - threads, clocks and unordered collections in `client-core`, `client-gdx`, `desktop`, `editor-core` and `ai`;
  - non-final statics;
  - every `submit(`/`.step(` into the simulation from client code;
  - methods W9 added that nothing references, or that only tests reference;
  - the shaders and new sounds, checked for use.
- Not run: `tools/hooks/test-hooks.sh`. It clones the repository, and the disk has 12 GB free (98 % full). I read its W9 diff instead.

## State per module

| Module | State after W9 | Kind of change |
|---|---|---|
| `format` | Level 9, tuning 9, settings 3, records 2, profiles 2; new formats music 1, audio 1, looks 1, block 1. Every raised version has a migration and a sample in the old version, and a note. | Interface and file formats, documented |
| `sim` | Loose objects turn (`FreeBodies.angle/spin`, `Mover.slideAndTurn`, `LooseCollisions.rub`). Waves are damped behind walls and bodies (`Waves.shade`). The world wave (`WORLD_WAVE`). A won mission spares the players' ships (`Combat.judgeWith(Mission)`). Every new computation uses `StrictMath` and fixed-order arrays; the reference hashes were recorded again with the reason given. | Behaviour; `api` additions to `FreeBodyState` and `SimEvent` doc |
| `session` | `Match.setSlowdown(share)` scales real time to steps only; the steps and the recording do not change (`DuelSessionTest`). | `api` addition, note `0105` |
| `ai` | Only `MatchDeterminismTest`'s reference value changed. | None in main |
| `editor-core` | Decor, building blocks and turning objects in the editor (`Edit`, `LevelDocument`, `ObjectKind`). | `api` additions, note `0106` |
| `client-core` | All of W9's effects, audio and logic live here, as `moduler.md` says. Effects: glow and light (`Lights`, `Glow`, `Light`), dust, the bending grid, wakes, speed lines, slowdown, the ghost, looks, decor and colour vision. Audio: `MusicSynth`, `MusicMood`, `AudioDirector`. Also the font metrics, the text pass, and `StressMatch`. Every effect reads `WorldView` or the events. None holds a `Simulation` or a `Match`; only `GameMatch`, `DuelRecording`, `LabSession`, `LabTuning` and `StressMatch` do. | Large, pure Java |
| `client-gdx` | Thin. `ScreenPainter` (one frame drawn the same by the game and the probe), `InterfaceLayer`, `InterfaceFont` (gdx-freetype), the two-step `GlowStage`, `LightStage`, and VisUI recoloured to the palette. The conditionals W9 added there are about geometry, glyph pages and cache size, none about game rules. No numeric tuning in the stages; shader values arrive in `FrameContext`. | Adapters |
| `desktop` | `Game` now delegates drawing to `ScreenPainter`. `StartCheck` (`--start-check`): a pass/fail on time to menu and logged errors, the measurement of the package, not game rules. `build.gradle.kts` gains `appImage`, `packageCheck` and `frameTime` (about 350 lines). | Adapters plus build tasks |
| `archtest` | Rules unchanged; three exemptions for Swedish literals. | — |
| `kravtool` | Accepts the wave `W9b` and the origin `Obekräftat` (`0107`). | Tool |

Module dependencies: no project dependency changed. The only new external library is `gdx-freetype` (+ its natives), in `client-gdx` and `desktop` only. `moduler.md` names it, and `0103` gives the reason.

## Findings

No **Obstacle** and no **Defect** found. Seven notes.

### N1. Two static, final, mutable maps in the deterministic `format` module (Note)

- **What:** `LevelV8ToV9.ADDED` (`format/src/main/java/net/force2dev/fysix2/format/internal/LevelV8ToV9.java:23`) and `SettingsV2ToV3.ADDED` (`.../SettingsV2ToV3.java:23`) are `private static final Map<String, JsonNode> ... = new LinkedHashMap<>()`, filled in a `static {}` block. They are the first of their kind in `format`, `sim`, `session` and `ai`; I searched all four.
- **Why it matters:** the class comment of `ArchitectureRules` (lines 25–29) says that a final static field of a mutable type passes the rules and is "for the reviewer". Here it does no harm: the maps are private, filled once, in insertion order, and `apply` hands out `deepCopy()` of each value. But the pattern is shared mutable state in a module that promises none. The next one may not be private or copied.
- **Rule instead of a reminder:** an ArchUnit rule for the deterministic modules: no static initializer (`<clinit>`) may call the constructor of a `java.util` collection class. Plant one fault per collection kind. The two migrations would then hold their table as `List.of(new Added("music", ...), ...)`, which `List.of` already allows.

### N2. Two comments in `sim` and `format` disagree with the code (Note)

- **What:**
  - `sim/src/main/java/net/force2dev/fysix2/sim/internal/Waves.java:265` says of `shade`: "The bodies are where they are now". The class comment (lines 16–17) and the code (`bodyX[w][b]`, `bodyY[w][b]`, stored when the wave starts) take them where they were when the wave started. That change is the `0104` addendum.
  - `format/src/main/java/net/force2dev/fysix2/format/api/Formats.java:75` describes level 8 to 9 as "the music ... and its star dust". It leaves out the decor, which `LevelV8ToV9` and `FormatVersion.LEVEL`'s Javadoc both include.
- **Why it matters:** a reader who trusts the method's comment gets the shadow of a moving body wrong. Both are one-line fixes. Neither can be checked by a machine.

### N3. Public constructors in `api` that only tests call (Note, FX_R18.11)

- **What:**
  - `FreeBodyState`'s 13-value constructor "as before W9" (`sim/src/main/java/net/force2dev/fysix2/sim/api/FreeBodyState.java`, after the compact constructor). Only `client-core/src/test/.../ParticlesAtWallsTest.java` calls it.
  - `FrameContext(int, int, List<Ring>)`, whose Javadoc says "for tests of a single stage". Nothing in `src/main` calls it, nor the 5-value constructor.
  - `BendingGrid.displacement` and `Game.drawMatch` are also used only by tests, but their Javadoc says so and why (the bend's specification, and the frame-time run).
- **Why it matters:** FX_R18.11 forbids code that is not used. These constructors are small and keep old tests compiling, but in an `api` package they become part of the contract that W10 will freeze.
- **Rule:** an archtest source rule could list every public constructor and method in an `api` package that no class under `src/main` references, with an allow-list that names the reason for each entry. The allow-list makes an exception visible.

### N4. `StressMatch` ships in the game's API and jar (Note, choice open to the customer)

- **What:** `client-core/.../api/StressMatch.java` and `assets/stress/` (~130 KB) ship in the game. Only `desktop`'s test-side `FrameTimeRun` and `StressMatchTest` use them. Its load constants (`WAVE_PUSH`, `WAVE_REACH`, `PARTICLE_LIFE`) are in code, not data.
- **Why it matters:** it is production code that the game never runs. `0102` records the reason (so the frame time can be measured from the package on another computer) and the alternative (test fixtures), and leaves the choice to the customer. It drives the simulation only through `match.submit(Command.Explode)`, the ordinary way in. I note it so the customer's decision is not lost.

### N5. Clean merges still bypass `quick` and the conflict-marker check (Note, carried from W6 N6)

- **What:** `tools/hooks/` has `pre-commit`, `commit-msg` and `pre-push`, but no `pre-merge-commit`. W9 made the conflict-marker check part of `pre-commit` and showed it in `test-hooks.sh`. But a `git merge` without conflicts does not run `pre-commit`. W9 has 17 merges. For three of them (`bca8de5d`, `f37d628d`, `7c9d3ec1`) the tree equals `git merge-tree --write-tree` of the parents, so they could have been committed without the hook. **I cannot tell whether the hook ran.** The lead's memory note says merges are made with a stop before the commit; I assume that, but did not see it.
- **Why it matters:** CLAUDE.md rule 2 ("Varje commit är testad") then depends on habit, not on the build.
- **Rule:** a `pre-merge-commit` that runs `pre-commit`, with a case in `test-hooks.sh` that shows a clean merge carrying a planted conflict marker, or a failing `quick`, being refused.

### N6. Packaging logic lives in `desktop/build.gradle.kts` (Note)

- **What:** about 350 lines of Kotlin script: telling a native library's system and architecture from its path, rewriting jars without other systems' natives, `jpackage`, the start check, and the frame-time task. `packageCheck` shows its own native-library filter on 14 planted names before it trusts it, which is good. But that self-test runs only in `packageCheck`. That task needs a display and is in neither `quick` nor `check`.
- **Why it matters:** a change to `nativeTarget` is first caught when someone builds the package. CI's `package` job is written down as not yet exercised: no remote, only macOS built.
- **Rule:** move `nativeTarget`/`foreignNatives` into a `build-logic` plugin with a unit test of the 14 planted names, so that `quick` sees a mistake.

### N7. The reference replay's hash changes in `feat`/`fix` commits (Note)

- **What:** `session/src/test/resources/replay/v1/flight.replay` (`end` line) changed in `0a100230` (feat) and `d5150686` (fix). The determinism reference constants changed with them, each with a comment explaining why. The comment says that with the new tuning values left out, the hash equals the old one.
- **Why it matters:** CLAUDE.md asks for a `golden` commit for "en referensbild eller annan referensfil". W5–W8 treated this file the same way (`866fa1b7`, `1a039356` and others), so W9 follows the practice, not the letter. The customer or the lead should either say that this hash is not a reference file in that sense, or keep it in `golden` commits from now on.

## What I checked and found in order

- **Game logic in `client-gdx`/`desktop`:** none found. `ScreenPainter` and `InterfaceLayer` only order draw calls. `EditorSkin` recolours the skin. `StartCheck` judges a measurement. Settings such as colour vision and fewer flashes are decided in `client-core`, and `client-gdx` receives the result in `FrameContext`/`GamePane`.
- **Ways into the simulation other than `TickInput` (FX_R05.15, FX_R12.01, FX_R18.19):** none found.
  - The client-core calls into the simulation are `submit(...)` in `LabSession`, `GameMatch` (`SetOffEvent`) and `StressMatch` (`Explode`), plus `step(...)` in `GameMatch`. All existed before W9 except `StressMatch`'s.
  - `Match.setSlowdown` changes only how many steps a second of real time holds (`Match.java:148–171`); `DuelSessionTest` shows the same course with and without it.
  - The ghost, dust, grid, wakes, decor, looks and music read `WorldView`/events and hold no `Simulation`. `sim`, `session` and `ai` never mention decor, music or dust.
  - `ai` main is unchanged.
- **Determinism:**
  - New `sim` code uses `StrictMath` and indexed arrays.
  - Iteration in `Waves.shade` cannot depend on order: it returns at the first hit.
  - The state sum adds `angle`/`spin` only when either is non-zero, so old worlds hash as before.
  - `Mover` has two branches (turning against not turning) that compute the velocity along the surface by different formulas. Which branch runs depends only on the object's state, not on platform or memory, so the result is the same on every run. The changed hashes are explained.
  - No threads, `volatile`, `synchronized`, executors, clocks or unseeded randomness in `client-core`, `client-gdx`, `desktop`, `editor-core` or `ai` main code. The exceptions: `FrameTimer`, which takes its clock from the caller, and `StartCheck`'s wall clock, which is the measurement itself.
  - `MusicSynth` seeds from `String.hashCode()`, which the language defines, and uses `StrictMath`.
  - No `HashMap`/`HashSet` in the code W9 changed. `client-core` uses `LinkedHashMap`, plus empty `Map.of()` only.
  - The two non-final statics in the client code (`desktop/Window.java:8–9`) predate W9.
- **Unused dependencies and files:** `gdx-freetype` is used by `InterfaceFont`. All six shaders are loaded (`GlowStage`, `LightStage`, `Shaders`). The four new sounds are `Sound` constants. Of the 287 method names W9 added, none is unreferenced (apart from the override `removeEldestEntry`). Those referenced only by tests are listed in N3.
- **Public interfaces are documented and readable:** doclint enforces the Javadoc. I read `Glow`, `Light`, `ColourVision`, `FrameContext`, `GameSession.menuArt/menuFrame/colours`, `Match.setSlowdown` and `FreeBodyState`. Each says its units, its ranges and what it refuses. `Glow.add` and `Light.brighten` say "the shader computes the same", and `GlowAndLightRenderTest` holds the shader to them (lines 77, 220).
- **Code against data:** W9's look constants in code (`SceneBuilder.LINE`, `BODY_FILL`, rim values, `Palette.GREY`, `ColourVision`'s colours, `MenuArt`'s layout) follow `0100`'s recorded decision that the look's colours and line widths are code. The effects' tuning is in `ClientTuning`/`tuning.json`/`audio.json`/`looks.json`.

## Verdict

No Obstacle and no Defect: from the architecture's side the W9 gate can be passed. The seven notes (N1–N7) can be done in W9b or W10; N1, N3, N5 and N6 each come with a build rule that would check them by machine.
