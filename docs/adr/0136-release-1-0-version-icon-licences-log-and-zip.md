# 0136 Release 1.0: one version, the icon, the licences, the log and the zip

**Status:** in force. 2026-12-21. Release 1.0, stream D. Changes the contract of one method in `clientcore.api`, `HomeFiles.setAside` (its return value when the move fails; the signature is unchanged); no file format changes. Adds the tasks `:desktop:appIcon` and `:desktop:releaseZip`, and checks to `:desktop:packageCheck`. Written in English at the customer's request. The names of the program, the zip, the player's folder and the log are replaced by `0138` (`Fysix.app`, `Fysix-1.0.0-macos-arm64.zip`, `~/.fysix`, `fysix.0.log`).

## Context

The customer's decisions for release 1.0 (2026-12-21, `docs/adr/0131`): macOS on Apple silicon only; the name "Fysix 2", version 1.0.0; all rights reserved, with no personal name, "© 2026 Fysix 2"; the package stays ad hoc signed and not notarised, which needs an Apple developer account.

Before this, the package could not be handed out as a release:

- **The version.** `git describe` fed `fysix2/version.txt`, which every recording carries (FX_R18.23); jpackage had its own `--app-version "1.0"`, typed by hand; the game showed no version anywhere.
- **No icon.** The bundle had jpackage's default Java icon.
- **The licences.** Only the fonts' licences travelled with the package (`0103`, `0124`). The credits named libGDX, its extensions, LWJGL and Jackson; W9's playtest asked (question 12.8) whether OpenAL Soft, GLFW, SDL and the Java runtime also ship and need their licences, and nobody had looked.
- **No log and no recordings from the package.** Nothing was written to a file, and recordings were saved only when `fysix.flightDir` was set, which only `./gradlew run` does (W9 protocol, N1).
- **`HomeDirectory.setAside` said a file had moved when it had not.** When the move failed it logged the error and returned the name the file would have had.
- **No release.** No zip, no handbook, no release notes, no `LICENSE`.

## Decisions

### One version

- **`gradle.properties` holds `version=1.0.0`**, the one place the release version is set.
- **The program version is `<release>+<commit>`**, as `1.0.0+693c59f25e5f`, with `-dirty` when the tree had changes (semantic versioning's build metadata). The commit is `git describe --always --dirty --abbrev=12 --exclude=*`: tags are excluded, so that the commit is named also at the tag `v1.0.0`, where plain `describe` would print only the tag. Recordings carry the whole and refuse another, as before.
- **jpackage's `--app-version` is the release version.** `packageCheck` requires it in `Info.plist` (`CFBundleShortVersionString`).
- **The credits show it**, after the game's line: "Version 1.0.0 (build 693c59f25e5f)" in English, "Version 1.0.0 (bygge …)" in Swedish (`credits.version`). A program version without a plus, as a program not built by Gradle has ("unknown"), is shown whole as the build (`credits.build`). The split is in `client-core` (`GameFlow.versionLine`), which already had the program version through `GameSession.Environment.build`; nothing else in `client-core` changed.

### The icon

- **Drawn from the game's own look** by the task `:desktop:appIcon`: the fighter's outline, read from `assets/data/ships/fighter.json`, in player 1's mint, nose up and to the right, with its exhaust from fresh yellow to cooling red; behind it the edge of a planet in the solids' blue and its dashed orbit, as the main menu draws them, and a few faint stars, on the dark of empty space in macOS's rounded tile. Every line glows: drawn wide, blurred by three box blurs and laid under the sharp line twice, a wide glow and a tight one.
- **Java2D in the build script** draws it at 16 to 1024 pixels, each size drawn, not scaled; `iconutil` makes `Fysix2.icns`. The same input gives the same picture. On another system than macOS no `.icns` is made.
- **jpackage gets it with `--icon`.** `packageCheck` requires the bundle's `Contents/Resources/Fysix2.icns` to be byte for byte the drawn one, since jpackage puts its own icon under the same name when given none.
- **`docs/release/1.0/icon.png`** is the 1024-pixel picture, for the customer to see; a copy of the build's, not used by it.

### The licences

- **What the package carries was found, not assumed** (`docs/material.md`, "Third-party software in the package"): libGDX 1.14.2 with gdx-backend-lwjgl3, gdx-freetype and gdx-jnigen-loader; gdx-controllers 2.2.4; Jamepad 2.26.5.0, whose native library holds SDL 2.26.5; SDL_GameControllerDB; VisUI 1.5.9; Jackson 2.23 with FastDoubleParser and Schubfach inside; LWJGL 3.3.3 with GLFW 3.4, OpenAL Soft 1.23.1, jemalloc 5.3.0 and stb; FreeType; JLayer 1.0.1 and JOrbis 0.0.17, which libGDX's backend brings for MP3 and Ogg; and the Java runtime, Eclipse Temurin 21.0.11. The review's list in question 12.8 was right, and missed jemalloc, stb, JLayer, JOrbis, Jamepad and the parts inside Jackson.
- **The texts** are in `desktop/licenses/`, one file per licence, taken unchanged from each project at the version shipped or from the jar itself, with an index, `README.txt`, that names each part, its version, its licence, its file, and where the LGPL parts' source is. jpackage puts the folder in the bundle as `Contents/licenses/`, beside `Contents/fonts/`. The Java runtime keeps its own `legal/` folder, which jlink writes.
- **`packageCheck` requires** every file of `desktop/licenses/`, both fonts' licences and the runtime's `legal/java.base/LICENSE`.
- **The credits name each part** (`credits.libraries`), and keep FreeType's acknowledgement (`credits.freetype`).
- **The game's own licence**, `LICENSE` at the root: "Copyright © 2026 Fysix 2. All rights reserved.", and that the third-party parts are under their own licences, in the package's licence folder. The credits carry the copyright line (`credits.copyright`) in both languages.

### The log and the recordings

- **The program logs to `~/.fysix2/logs/`** from its first line (`ProgramFiles.startLog`): a `java.util.logging.FileHandler` on the root logger, which `System.Logger` writes through. A new file is begun at each start, `fysix2.0.log`, and the four before it are kept as `fysix2.1.log` to `fysix2.4.log`; a file over 1 MB is rolled the same way. One line per message, with the time, level and logger, and any error with its causes and where they were thrown. The first line names the program version, the Java and the player's folder. When the folder cannot be written, the game starts without the file and logs a warning.
- **Not `fysix2.log`, as the task first said**, because `FileHandler` names its generations by number; `fysix2.0.log` is always the newest. The handbook says so.
- **Recordings are saved to `~/.fysix2/flygningar/`**, every match's and every lab flight's, unless `fysix.flightDir` names another folder, as `./gradlew run` still does (the repository's `flygningar/`).
- **`packageCheck` requires the log**: started from an empty home, the package must write `~/.fysix2/logs/fysix2.0.log` naming its version. The start check's own measure is unchanged; the log costs nothing measurable.

### `setAside` tells the truth

`HomeDirectory.setAside` returns the new name when the move succeeds and **the file's own name when it fails**, so that a caller can tell the two apart (`HomeFiles`'s Javadoc says so). The callers in `client-core` are unchanged: their notices say the file "is kept as" the name returned, which is now true either way.

### The release zip

**`./gradlew :desktop:releaseZip`** (macOS on Apple silicon only) makes `desktop/build/release/Fysix2-1.0.0-macos-arm64.zip`, holding one folder, `Fysix2-1.0.0-macos-arm64/`, with:

- `Fysix2.app`;
- `Handbok.html` and `Handbook.html`, from `docs/handbok/handbok.md` and `handbook.md`;
- `Release notes.html`, from `docs/release/1.0/versionsanteckningar.md` (since the fix round, the folder of the version's major and minor number; see the second addendum);
- `LICENSE.txt`;
- `Licenses/`, the third-party licences, with the fonts' in `Licenses/fonts/`.

The pages are made by a small converter in the build script (`markdownPage`) that knows the Markdown the documents use, in the game's colours. The app is copied and the zip made with `ditto`, which keeps the bundle's links, permissions and signature (`ditto -c -k --keepParent`). The zip's SHA-256 is written beside it, `Fysix2-1.0.0-macos-arm64.zip.sha256`, in the form `shasum -a 256 -c` reads. The task then unpacks the zip with `ditto -x -k`, checks that it holds everything above and what `packageCheck` requires of the app, verifies the app's signature (`codesign --verify --deep --strict`), and starts the unpacked app as `packageCheck` does (`startPackage`, which both tasks share).

## Consequences

- **The version is set in one place**; a release after 1.0.0 changes `gradle.properties` and nothing else in the build, and writes its release notes where the second addendum says. A recording from 1.0.0 is not played by a later build, as before.
- **`packageCheck` and `releaseZip` fail** when a licence, the icon, the version, the runtime's legal folder or the log is missing.
- **Every match is recorded** in the player's folder, a few kilobytes each. Only the newest 200 are kept (see the addendum); the handbook says where they are and how to start over.
- **Not signed with a Developer ID and not notarised.** A player must open the game once through System Settings, Privacy & Security, "Open Anyway" (on macOS 14 and earlier also right-click, Open); the handbook shows it.
- **macOS on Apple silicon only.** `releaseZip` refuses to run elsewhere. The icon task makes no `.icns` on other systems, and jpackage then uses its own icon there; `packageCheck`'s icon and version checks are for macOS.
- **The first start of a new package can pass 5 s** when the machine is heavily loaded: at this stream's run, with five other builds going (load average about 100), the first start drew the menu at 5.97 s and the next at 3.88 s. W9's runs saw the same on a quieter machine (4.73 s first, under 2 s after, `0102`).
- **JLayer and JOrbis** ship because libGDX's backend depends on them, though the game plays only WAV. Leaving them out is not shown safe and is not done.

## Addendum, 2026-12-21: at integration

- **libGDX's default font is left out of the package.** `lsans-15.fnt` and `lsans-15.png` (Liberation Sans, `docs/material.md`) ship inside libGDX's jar without their licence, and the game never loads them: they are read only by `new BitmapFont()`, which neither the game nor libGDX, its LWJGL 3 backend, gdx-freetype or VisUI calls. The package's copy of the jar is made without them, in the same step that leaves out other systems' native code, and `packageCheck` fails if either is in the package. This settles FX_R15.12's last open part without shipping another licence.
- **The folder keeps the newest 200 recordings.** Since the package saves every match and lab flight in `~/.fysix2/flygningar`, `FlightFiles` deletes the recordings it named beyond the newest 200, by the time they were written and then by their number, each with its file of tuning values. Other files in the folder are left alone. `MatchFilesTest.theFolderKeepsTheNewestRecordingsAndAnOlderOneGoesWithItsValues` shows it; it fails with the pruning left out ("the oldest recording goes") and with the order turned round.

## Addendum, 2026-12-21: the release's fix round (stream H)

From the architecture review (`docs/release/1.0/arkitektur.md`, findings 4, 6 and 7):

- **Pruning is in every folder.** `FlightFiles` keeps the newest `KEPT` (200) recordings in whatever folder it is given: the player's `~/.fysix2/flygningar` in the package, and the repository's `flygningar/` that `./gradlew run` names too. Reviewers who want more than the newest 200 of a playtest copy them away. The Consequences above said "Nothing clears them"; that was before the addendum at integration.
- **A failed deletion is not a failed save.** Old recordings are deleted after the new one is saved and logged, in a step of its own: a file that cannot be deleted is logged as "Gamla inspelningar kunde inte tas bort i …", and the new recording is reported as saved (`MatchFilesTest.aRecordingThatCannotBeClearedAwayIsLoggedAsThatAndTheNewOneAsSaved`).
- **The release notes follow the version.** `releaseZip` read `docs/release/1.0/versionsanteckningar.md` by name, so a 1.0.1 or 1.1.0 zip would have carried 1.0's notes. It now takes the folder from `releaseVersion`'s major and minor number (`releaseNotes` in `desktop/build.gradle.kts`): 1.0.1 shares `docs/release/1.0/` with 1.0.0, whose notes it updates, and 1.1.0 needs `docs/release/1.1/versionsanteckningar.md`, without which the task fails on its missing input. The build changes nowhere else for a new version.
- **The check of unused entries checks itself.** Before `packageCheck` trusts its rule that libGDX's `lsans-15` font must not ship, it plants a jar holding the two entries by their own names and a font of another name, and fails unless the rule names the two and only them, as the check of native code does with its planted libraries. A misspelt entry in `unusedEntries` now fails the task, where it passed in silence (shown by planting `lsans15.fnt` in the set: "The check of unused entries does not name the planted […] alone"). `hasNatives` is renamed `needsTrimming`, for it also picks a jar that carries only an unused entry.
