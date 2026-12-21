# Architecture review: the interface in Swedish and English (W5)

Reviewer: `arkitekturvakt`. Date: 2026-12-01.
Commit under review: `75be670` ("feat(client): the interface in Swedish and English, from text files"), on top of `dbd388b`. Requirement: FX_R16.09 (and FX_R07.10).

**Result: no blocker. Four flaws (B1–B4) to fix in the wave, seven notes.**

## What I did

- **Read:**
  - `docs/adr/0059`, and the ADRs it touches: `0014` (what "frozen" means), `0029`, `0033`, `0034`, `0036`, `0037`, `0055`, `0057`;
  - `docs/arkitektur/granssnitt.md` and `moduler.md`, as changed in the commit;
  - the whole diff of `75be670`: format, client-core, client-gdx, desktop, testkit, archtest, assets, docs.
- **Ran `./gradlew quick --rerun-tasks`** in this worktree: BUILD SUCCESSFUL, 79 of 79 tasks executed, 59 s wall time.
  - Test results from `build/test-results`: format 43, sim 224, ai 13, session 32, client-core 200, client-gdx 10, desktop 6, archtest 26, testkit 3, lab 12, kravtool 13. No failures, no skips.
  - The two new archtest tests ran: `noInterfaceTextIsWrittenInSwedishInTheCodeButOnlyInTheTextFiles` and `theRuleOnSwedishLiteralsFindsThePlantedWordsAndNothingElse`.
- **Looked for disabled or weakened rules:**
  - The commit does not touch `build-logic/`, the root `build.gradle.kts`, `settings.gradle.kts` or `gradle/`.
  - There is no `@Disabled`, `ignoreFailures` or `enabled = false` in the tree.
  - The only `assumeTrue` is the existing one in `RenderChainTest`.
  - archtest gained a rule and lost none.
- **Scanned all 49 JSON files in the repository for duplicate keys,** with a Python script (`object_pairs_hook`). None has one.
- **Wrote and ran a scratch probe** against the built classes. It lived outside the repository and changed nothing in it. It checked two things:
  - the message for a duplicate field inside a level's wall;
  - what `LabSession.help()` and `panelHelp()` do when the text files are missing.
- **Checked `main` since `dbd388b`** (13 commits) for new string literals in `client-core`, `client-gdx` and `desktop`. Only level file paths were added, which the new rule lets stand.
- **Not run:** `check`, the render tests and `renderProbe`. They need an awake screen and open a window. I have not seen the reference images with the new texts.

## State per module

| Module | State after `75be670` |
|---|---|
| `format` | **New:** `TextsDef`, `Formats.readTexts`, `FormatVersion.TEXTS = 1`, `DataChecks.texts`. `JsonCodec` now refuses a duplicate field in every file (see N2).<br>**Determinism rules hold:** `LinkedHashMap`, `StrictMath`, static fields are `final`, and archtest passes.<br>Every public item has Javadoc. |
| `sim`, `ai`, `session` | Untouched (`git diff dbd388b 75be670 -- sim session ai` is empty). |
| `client-core` | **All the language logic is here,** where it belongs:<br>- the texts (`Texts`);<br>- choosing the language and falling back to Swedish (`GameFlow`, `LabSession`);<br>- the settings row (`SettingsEditor`);<br>- every screen's words.<br>**Determinism:** the texts do not reach the simulation, the recording header or the data checksum (`DuelRecording.DATA` lists only `data/` files). `GameMatch` passes `Texts` only to `GameView`.<br>**Problems:** a public api method throws in a state it documents (B3), and one method is never used (B4). |
| `client-gdx` | Still thin. `LabInterface.paint` takes one more string, and that line's Swedish literal moved into `client-core` (`LabSession.panelHelp()`). No rule logic was added. |
| `desktop` | Still thin. `Game.java:129–130` passes `game.settings().language()` to `LabMode`, which passes it on to `LabSession.Environment`. |
| `testkit` | **New:** `JavaLiterals`. It is used by one client-core test (`TextKeysTest`) and by archtest (`SwedishLiterals`), so it was not added in advance. No project dependencies. |
| `archtest` | **New source rule:** `SwedishLiterals`, with planted words in `planted/text/Words.java`. The planted file has three words the rule must report, and log, path and English literals it must not report.<br>**Build file:** `assets/text` is declared as a test input. |
| `assets/text` | `sv.json` and `en.json`, 127 keys each. Both are listed in `docs/material.md`. |

## Findings

### B1. ADR 0059 changes frozen interfaces without naming the decisions it overrides. **Brist**

- **What:**
  - **`Action.label()` is removed.** `docs/adr/0034` line 19 freezes the signatures of `InputMapper`, `Action` and `MenuKey` at the W3 gate. Only new actions and new queries count as additions there and in `0014`. Removing a public method is a change, not an addition.
  - **`InputMapper.keyFor` means something new.** `docs/adr/0055` line 42 (addendum) says `keyFor` gives a gamepad player "handkontroll N". It now gives "–", and the new `gamepadDrives` tells the rest.
- **Where:**
  - `docs/adr/0059-the-interface-in-swedish-and-english.md` line 3 (status) and lines 19–20 name the changes but neither `0034` nor `0055`.
  - `docs/arkitektur/granssnitt.md` line 39 still has the status "ny i W3, fryses vid W3-grinden (`docs/adr/0034`)". It describes the removal in the purpose column, but does not say that the freeze was set aside.
- **Why it matters:**
  - The ADR README says a new decision is written as a new note that replaces the old one. A reader of `0034` or `0055` today finds no pointer to `0059`, and `0055` still states a `keyFor` behaviour that no longer holds.
  - The W3 gate is not passed (`docs/waves/W3/grindrapport.md` line 5), so the freeze has arguably not taken effect yet. But `0059` does not say that either, and the customer should decide with that stated.
- **Fix:** in `0059`'s status line, say that it changes `0034` (a signature removed from `Action`, frozen at the W3 gate, which is not yet passed) and replaces the `keyFor` point of `0055`'s addendum. Put the same in the status column of `granssnitt.md`.

### B2. The render probe does not see the text files, which now hold every word in the reference images. **Brist**

- **What:** the `renderProbe` task declares as inputs only `assets/shaders` and the test runtime classpath (`client-gdx/build.gradle.kts` lines 56–57). It reads everything else from `assets/` through its working directory.
  - **Before:** every word on the menu, HUD and lab images was a literal in `client-core`, so it was on the classpath and was an input.
  - **Now:**
    - the words are in `assets/text/*.json`;
    - `RenderProbe.java` lines 243–247 sends `text/` to the shipped assets even for the frozen lab sets, whose other files are classpath resources.
- **Why it matters:** after a change to `sv.json` alone, Gradle finds `renderProbe` up to date. `renderTest` then compares the old images, and `check` passes on a stale result. This is the same failure `docs/adr/0045` fixed for the unit tests (`fysix.java-base.gradle.kts` line 46).
  - The gap already existed for the level and data files the game screens read. The commit extends it to every word, and to the lab images, which until now came entirely from the classpath.
- **Status:** I derived this from reading the build file. I did not run the probe.
- **Fix, as a build rule:** declare `inputs.dir(assetsDir).withPathSensitivity(PathSensitivity.RELATIVE)` on `renderProbe`, as `fysix.java-base` does for every `Test` task.

### B3. `LabSession.help()` and `panelHelp()` throw when the lab opened stopped because the text files are missing. **Brist**

- **What:**
  - When `Texts.read` fails, the lab keeps `Texts.builtIn()`. That holds five keys, and neither `lab.help` nor `lab.panelHelp` is among them.
  - Both methods call `texts.get(...)` whether or not the lab has stopped:
    - `client-core/.../api/LabSession.java` lines 488–490 (`panelHelp`);
    - lines 507–509 (`help`).
- **Checked:** the probe opened a lab whose asset reader returns null for `text/`.
  - `stopped()` was `true`.
  - `failureLines()` was `[Flyglabbet kan inte startas:, text/sv.json: the file is missing, , Esc avslutar.]`.
  - `help()` threw `IllegalArgumentException: no text 'lab.help' in the game's own words`.
  - `panelHelp()` threw the same for `lab.panelHelp`.
- **Why it matters:**
  - `LabSession.open` promises "Never throws for a missing or broken file: the lab then opens stopped" (line 144). The sibling methods `statusLines`, `panelNames` and `panelValues` return empty when stopped. These two are documented as "@return one line" with no exception.
  - Before this commit, `help()` was a constant and could not throw.
  - The desktop does not crash today only because `LabMode.java` line 108 checks `lab.stopped()` first. The next adapter, such as the editor's test flight, the probe, or a second window, inherits a crash on a broken text file.
- **Fix:** return `""` when `stopped()`, and say so in the Javadoc. Add a test that opens the lab without text files and calls every query.

### B4. `Texts.language()` and its field are never used. **Brist**

- **What:** `client-core/.../internal/Texts.java` line 39 (`private final String language`) and lines 140–147 (`public String language()`). Neither main nor test code calls `language()` on a `Texts`. Every `.language()` call in the tree goes to `SettingsDef` or `LabSession.Environment`.
- **Why it matters:** this breaks FX_R18.11 and "Inget i förväg".
- **Fix:** remove the field, the accessor and the constructor parameter.
- **Build rule I propose:** an archtest rule that every public or package-private method in an `..internal..` package of a production module has at least one caller in production classes. ArchUnit can do this with `JavaMethod.getAccessesToSelf()`. Plant one uncalled method.

### N1. "The log stays Swedish" is not what the code does in three places. **Notering**

- **What:** ADR 0059 line 28 says "The log stays Swedish where it was, whatever the language in force." But:
  - `LabSession.java` line 326 logs `heading`, which is `texts.get(headingKey)`. In English, the log says "The flight lab stopped:".
  - `LabHud.java` line 77 logs status lines 2 and 3, which now come from `lab.timing` and `lab.counts`. In English, the log says "fps … step … ms".
  - `GameFlow.java` lines 118–124 logs a Swedish sentence followed by `InputMapper.unknownActions` output, which is now English ("player 1: JUMP").
- **Why it matters:** this does no harm, but the ADR describes something other than the code.
- **Fix:** correct the sentence in 0059, or log fixed words in those places.

### N2. Refusing a duplicate field in every file: low risk, but the message names no place. **Notering**

- **Where:** `format/.../internal/JsonCodec.java` line 29 (`FAIL_ON_READING_DUP_TREE_KEY`), and lines 33–34 and 89–92 (the message).
- **The check does cover every file the game reads.** `JsonCodec.read` reads every format into a tree first (line 53), so it applies to:
  - levels, tuning, ships, weapons, rules, settings, sounds, records and texts;
  - old versions before they are migrated;
  - the `lab` module's scenes, which go through `Formats`.

  Replays do not go through `JsonCodec`.
- **Risk to existing files:**
  - None of the 49 JSON files in the repository has a duplicate key (checked with the script).
  - The files the game writes (settings, records, and levels from the coming editor) are written by Jackson, which never writes a duplicate.
  - Only a hand-edited file can be hit:
    - a shipped one is then refused, by the strict-reading policy;
    - a player's own one is set aside with a notice (`0057`).

  A valid file the game ever wrote stays valid, so no format version change is needed. I find this consistent with strict reading and low risk.
- **But the message names no place.** For a duplicate inside a nested object, the probe gave `levels/flyglabb.json: the field 'id' is given twice`. There is no path (`walls[0].id`) and no line. FX_R19.05 asks for file and field, and every other refusal in `JsonCodec` gives the path. In a level with dozens of walls, this message does not say which one.
- **Fragile detection:** the code recognises the case by matching Jackson's English wording `Duplicate field '…'`. `TextsFormatTest` asserts the resulting text, so a Jackson upgrade that changes the wording fails a test rather than passing silently. That is acceptable.
- **Fix:** add the line and column from `e.getLocation()`, or switch to `StreamReadFeature.STRICT_DUPLICATE_DETECTION`, which carries a location.

### N3. The fallback to Swedish is decided in two places. **Notering**

- **Where:**
  - `GameFlow.java` lines 104–114;
  - `LabSession.java` lines 154–163.

  Both check whether the language is one the game has, log a warning, and use `Texts.DEFAULT`.
- **Why it matters:** this is a small rule written twice, in the same module.
- **Fix:** move it into `Texts`, for example a method that picks the texts for a language and logs the fallback.

### N4. The lab's Javadoc does not say that it reads the text files. **Notering**

- **Where:** `LabSession.java` line 147 says `@param assets reads the level, the tuning values and the ship`.
- **What is missing:** the lab now also reads `text/sv.json` and `text/en.json`. It stops when they are missing or disagree.
- **Why it matters:** any `Assets` implementation must now provide them. `RenderProbe` needed a special case for exactly this (lines 243–247).
- **Fix:** say it in the Javadoc of `open` and of `Assets`.

### N5. Two rows of `moduler.md` lag behind the code. **Notering**

- **The `format` row** (line 25), which this commit edited to add `TextsDef`:
  - still says "Banformat version 4" and "avstämningsformat version 4", but `FormatVersion` has `LEVEL = 5` and `TUNING = 5`;
  - does not mention `RecordsDef`.
- **The `ai` row** (line 27) does not mention `Bots.racer`.

Both gaps come from earlier commits (`ff718aa`, `cb7a52a` and before), not from `75be670`.

### N6. The Swedish-words rule names its modules by hand. **Notering**

- **Where:** `ArchitectureTest.java` lines 393–394 list `client-core`, `client-gdx` and `desktop`.
- **What is coming:** the editor is being built in parallel. `editor-core` and `docs/adr/0058` exist on branch `worktree-agent-a02cc02096b185723`. Its interface words will not be checked unless someone remembers to add the module.
- **Build rule I propose:** make the list the complement of a named list of modules that show no text, such as `sim`, `format`, `ai`, `session`, `lab` and `kravtool`. A new module is then checked by default, and the test fails when a module is in neither list.
- **Limits of the heuristic,** which ADR 0059 states honestly:
  - it misses words under three letters;
  - it misses words spelled the same in both files;
  - it misses any Swedish word without å, ä or ö that `sv.json` does not use.

  The human language check stays necessary.

### N7. An English player sees a Swedish suffix. **Notering**

- **Where:** `HomeDirectory.java` lines 61 and 63 set a file aside under the suffix `.trasig`.
- **What the player sees:** the English notices put that name into the sentence, for example "Your settings could not be read and were saved as settings.json.trasig".
- **Why the rule lets it through:** it treats the literal as a file name.
- **Who decides:** whether the suffix should be language-neutral is the customer's question, with the names from data files that ADR 0059 already lists.

## Questions asked, answered

| Question | Answer |
|---|---|
| Is the logic in the right modules? Do `client-gdx` and `desktop` stay thin? | **Yes.** `client-gdx` gained one string parameter and lost a literal. `desktop` passes the language through. All choices are in `client-core`. |
| Is anything public that should be internal, or the reverse? | **No leak.**<br>- `Texts` is public in `clientcore.internal`, because the api classes `LabSession` and `GameSession` in the same module use it. It never appears in an api signature, and archtest's `internalsStayInside` keeps other modules out.<br>- `TextsDef.placeholders` belongs in `format.api`: `client-core` needs the format's own definition of a placeholder, and cannot reach `format.internal`.<br>- `Texts.LANGUAGES` and `Texts.file` could be package-private, since they are only used inside `clientcore.internal` and its test. That is trivial.<br>- One unused public method: B4. |
| Do the ADR and the two architecture documents describe the code? | **Mostly.** Exceptions:<br>- the frozen-interface status (B1);<br>- the log language (N1);<br>- the lab's assets (N4);<br>- stale rows in `moduler.md` (N5). |
| Does anything contradict earlier ADRs? | **`0034` and `0055`: yes**, through what is not said (B1).<br>**`0029`: no contradiction.** `conflicts` still lets the settings refuse a key given twice (`SettingsEditor.bind` uses only `isEmpty()`). The language setting from 0029 is now read.<br>**`0033`: no contradiction.** Menus and HUD are still text decided in `client-core`, and settings are still saved on leaving the menu.<br>**`0057`: no contradiction.** The notices keep its Swedish words, and the log lines are unchanged. |
| Is the global duplicate-field strictness a risk? | **Low.** See N2. The only flaw is a message without a path. |
| Any determinism concern? | **None.**<br>- `sim`, `session` and `ai` are untouched.<br>- The `format` additions follow the rules, and archtest's deterministic-module rules pass on them.<br>- The texts reach neither the simulation nor the recording checksums.<br>- `Jackson` maps `Map<String,String>` to a `LinkedHashMap`, and `TextsDef` copies it into one again, so the order is fixed. |
| Anything added in advance? | **`Texts.language()`** (B4). Everything else new has a caller: `FormatVersion.TEXTS`, `Formats.readTexts`, `TextsDef.placeholders`, `JavaLiterals` with all its members, `SettingsEditor.withLanguage` and `InputMapper.gamepadDrives`. |

## Build rules proposed

1. **`renderProbe`:** `inputs.dir(assetsDir)` (B2).
2. **archtest:** every method in an `internal` package has a caller in production code (B4).
3. **archtest:** the Swedish-words rule checks every module that is not named as text-free (N6).
4. **Lab test:** a lab opened without its text files answers every query without throwing (B3). This is a test rather than a rule.

## Not checked

- Whether the English reads well.
- Whether every text fits at every text size.
- Whether the probe images still match their references. `check` was not run, and no images were looked at.
