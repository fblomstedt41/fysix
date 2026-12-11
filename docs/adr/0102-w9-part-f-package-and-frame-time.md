# 0102 W9 part F: the package with its own Java, three systems, and the frame time

**Status:** in force. 2026-12-10. Wave W9, part F (`0099`). Adds one type to `clientcore.api`, `StressMatch`, not frozen; no file format change (the stress level's files are a level, a ship and a weapon in their existing formats). Adds the tasks `:desktop:appImage`, `:desktop:packageCheck` and `:desktop:frameTime`, and a job to the CI workflow. Written in English at the customer's request.

## Context

W9's automatic proof (`docs/genomforandeplan.md`) includes "Bildtiden enligt FX_R19.01 på referensdatorn" and "Paketet startar och når menyn i en skriptad körning"; its human check includes "Paketet går på en annan dator". Part F builds what those need, for three requirements:

- **FX_R19.08:** the game can be handed over as a package with its own Java, so that a player need not install Java.
- **FX_R18.26:** the game can be built and run on Windows, macOS and Linux.
- **FX_R19.01:** 60 frames a second at 1920 × 1080 on the reference computer (Apple M1, built-in graphics) in a stress level of 200 bodies, 2,000 light objects, 20,000 particles and 8 pressure waves; at most 1 % of the frames over 16.7 ms in a minute.

Until now the game ran from the Gradle class path (`./gradlew run`, the smoke test), with the assets in the `desktop` jar (FX_R18.14). `0045` measured the simulation's step and the client's particles under this load without a window, and left the frame time "for the human check in the real window".

## Decisions

### The package (FX_R19.08)

**`./gradlew :desktop:appImage`** runs `jpackage` from the JDK the build compiles with (the Gradle toolchain, Temurin 21.0.11 here) and makes an app image for the system the build runs on: `desktop/build/package/image/Fysix2.app` on macOS, a folder with `Fysix2.exe` on Windows, one with `bin/Fysix2` on Linux. jpackage can only build for the system it runs on.

- **The runtime** is made by jlink inside jpackage from five modules: `java.base`, `java.desktop`, `java.logging`, `java.sql`, `jdk.unsupported`. They are what `jdeps --print-module-deps` finds in the program's jars, and `java.logging`, which carries the game's log through `System.Logger`. `java.desktop` and `java.sql` are asked for by Jackson and by libGDX's backend (Java beans, the date types, opening a web link, recording sound), parts the game does not call; leaving `java.desktop` out would save 23 MB, but that every path of the game works without it is not shown, so it stays. jlink strips debug data, headers, manual pages and the runtime's own commands, and compresses the modules (`--compress=zip-6`).
- **Size on the builder's M1:** `Fysix2.app` is **67.7 MB** (65 MiB as `du -h` counts it): the runtime 51.4 MB, the game's jars with its assets about 16 MB. The task prints the size.
- **The jars** are the `desktop` jar, with the game's assets inside it, and its runtime class path. A library's native code for another system is left out of the package (`lwjgl-*-natives-windows*` and `-linux*` on macOS); the build's class path keeps them all.
- **Java options:** `-XstartOnFirstThread` on macOS, as `./gradlew run` has. The bundle is named "Fysix 2", identifier `net.force2dev.fysix2`, version 1.0.
- **Not signed and not notarised.** jpackage gives the macOS bundle an ad hoc signature, which Gatekeeper does not trust from another computer (see Consequences). The runtime is the build JDK's: built on this M1 it is for Apple silicon (arm64) only, and runs on no Intel Mac.

### The scripted run of the package

**`./gradlew :desktop:packageCheck`** builds the package and starts it: the packaged program, not the class path, with the argument `--start-check <report>`.

- **`StartCheck`** (in `desktop`, reached from `DesktopLauncher.main` only by that argument) opens the game as a player starts it, notes every warning and error logged, and once the main menu has been drawn for a second ends the game. It writes `build/package-check/report.md`: the seconds from the process's start, as the system saw it, to the first frame with the main menu, the frames drawn, which Java ran, and what was logged. It ends the program with 0 when the menu came within FX_R19.04's 5 s and nothing was logged as an error, otherwise 1. A program that draws no menu in 60 s is ended and fails. Its verdict and report are tested without a window (`StartCheckTest`).
- **The task** starts the launcher from an empty folder, with `JAVA_TOOL_OPTIONS=-Duser.home=build/package-check/home`, so that the game finds neither the source tree's assets nor the builder's own files, as on a computer that has never run it. On macOS it keeps the display awake and wakes it (`caffeinate -d -i -u`); it fails when the program runs longer than 90 s, exits with other than 0, or writes no report. The program's output is in `build/package-check/output.log`; a line in it with `Exception`, `GLFW Error` or `ERROR`, which libGDX and GLFW write past the game's log, also fails the task.
- **Result on the builder's M1, 2026-12-10, at `c6154d2`:** passed. The main menu came **4.73 s** after the start the first time the new package was started, and **1.79, 1.87 and 1.89 s** the three times after; no warning or error logged; Java 21.0.11 from the package's own runtime. Rebuilt with this part's stress level and `Game.drawMatch`, the first start took 3.64 s, again with no warning or error. The first start's time includes macOS checking the new program. 4.73 s is close to the 5 s; W8's smoke test saw 4.49 s from the class path (open point 4 of `docs/waves/W8/grindrapport.md`). The machine was loaded by other builds (load average 10 to 14).

### Three systems (FX_R18.26)

- **The build has no tool or path of one system without a guard.** `caffeinate` and `system_profiler` (`smoke`, `renderProbe`, `packageCheck`, `frameTime`) run on macOS only, `-XstartOnFirstThread` is given on macOS only, the JDK's tools are found through the Gradle toolchain with `.exe` on Windows, and `gradlew.bat` is there. The commit hooks are shell scripts, which Git for Windows runs.
- **The native libraries of all three are on the class path:** LWJGL 3.3.3 for Windows x64 and x86, Linux x64, arm32 and arm64, macOS x64 and arm64; libGDX's `natives-desktop` and Jamepad's jar carry theirs for the same. Windows on ARM has none of its own.
- **The CI workflow** (`.github/workflows/ci.yml`) gets a job `package` that runs `:desktop:appImage` on Ubuntu, macOS and Windows and the start check on macOS and, under a virtual display, on Linux, and keeps the packages. **It has never run:** the repository has no remote, and none is set up in this part.

### The frame time (FX_R19.01)

**The stress level's world** is data in `assets/stress`: `level.json` (12,000 × 8,000 e, walls round it and two cliffs, a planet with a moon in orbit, 196 rocks with seven-sided outlines spread by a seeded generator and left as data, four start points in the corners), `sprayer.json` (the fighter with a hull that does not run out, so that no ship leaves the load) and `spray.json` (a fan of 12 shots, 60 times a second, five seconds' life). It ships in the game's jar, about 130 KB, and is in no menu; with `StressMatch` it is in the package so that the frame time can be measured from the same code on another computer later, at the cost of 130 KB (moving both to test fixtures is the alternative). **How the measurement drives it** (the waves' places, reach and push, the filled particles' life and speed, the ships' controls) are constants in `StressMatch`, not data: they are the measurement's own conditions, which shape no game a player plays, and changing them changes what the gate's number means, so they change with a note like this one. The builder's choice, open to the customer.

**The reading of the requirement**, as in `0045`: "200 kroppar" are level A, ships and rocks (FX_R05.01.01: ships, cargo, asteroids, mines and ship parts); "2 000 lätta föremål" are level B, shots; "20 000 partiklar" level C; "8 tryckvågor" eight live shockwaves.

**`StressMatch`** (`clientcore.api`) plays it as a match: the four ships turn, thrust and spray; before each simulation step it sets off shockwaves (`Command.Explode`) at eight places round the planet to replace those that will end in that step, so that eight are live (seven for one step when a wave ends in the second step of a frame); the picture (`GameView`, as a duel of four bots draws it) follows the events, with its exhaust, sparks, smoke, flashes and shake; and the particle store is filled up to 20,000 with smoke spread over the level. The eight places' waves reach from 1,100 to 1,800 e, so that they end at different times. `load()` says what it holds. `StressMatchTest` (in `quick`, `@Krav("FX_R19.01")` for this part only) shows the load held each frame for a second after two, in frames of 1/60 s and of 1/250 s, on one pane of 1920 × 1080. `GameView` gives its particles to it (`particles()`).

**`./gradlew :desktop:frameTime`** (`FrameTimeRun`, among `desktop`'s tests, as the smoke test is) opens the real window, sets it to 1920 × 1080 pixels (on the M1's Retina display a window of 960 × 540 points), turns vertical sync off and the frame cap with it, so that each frame takes the time it needs, and draws the stress level through `Game.drawMatch`, the code the game draws a match with, with the four displays. After 10 s of warm-up it measures 60 s (`-Pfysix.frameSeconds` changes it) and writes `build/frame-time/report.md`: the time between frames (mean, 50th, 90th, 95th, 99th and 99.9th percentile, longest, the share over 16.7 ms against the 1 % allowed), where a frame's time goes, the load held, and the conditions; every frame's time in `frames.csv` and the collector's log in `gc.log`; with `-Pfysix.frameProfile=true` a Flight Recorder profile, `profile.jfr`. It does not fail on the time: it is a measurement for the gate. No sound is played and no menu is drawn.

**Measured on the builder's M1, 2026-12-10**: a 13-inch MacBook Pro (`MacBookPro17,1`) with its built-in Retina display at 60 Hz, OpenGL 2.1 on Metal, macOS 26.2, Java 21.0.11; at `c6154d2` with this part's changes, before parts A and C.

| Run | Waves | Frames a second | Mean | 50th | 95th | 99th | 99.9th | Longest | Over 16.7 ms | Load average |
|---|---|---|---|---|---|---|---|---|---|---|
| 1 | together, not held at 8 | 263.8 | 3.79 ms | 3.55 ms | 6.68 ms | 7.67 ms | 38.18 ms | 174.62 ms | 0.25 % | 41 to 34 |
| 2 | together | 242.5 | 4.12 ms | 4.32 ms | 7.42 ms | 8.62 ms | 21.82 ms | 25.97 ms | 0.29 % | 60 to 63 |
| 3 | apart (as built) | 294.2 | 3.40 ms | 3.73 ms | 5.09 ms | 6.59 ms | 10.42 ms | 149.31 ms | 0.03 % | 44 to 42 |

All three within the limit. Run 3 is the stress level as committed: it held 200 bodies, 2,047 shots on average (2,012 at the fewest), 20,000 particles and 8.00 live waves on average. Of its mean frame: 1.56 ms the match and the picture moved on, 0.27 ms the panes made into shapes, 0.82 ms the drawing calls, 0.75 ms the rest (the graphics card, the buffer swap and the collector).

**The first two runs**, and why the waves were set apart:
- In run 1 the waves were not held at eight: at some hundreds of frames a second several frames fell between two steps, and each set off waves again (14.8 live on average). Fixed before run 2: waves are set off once a step, and `StressMatchTest` has the short frames that would have caught it.
- In runs 1 and 2 the eight waves had one reach, so they ended in the same step and all eight were set off again in the next, every 1.9 s (1,500 e at 800 e/s). The frames over 16.7 ms came at that period, with 6.7 ms of the frame's own work and 14.8 ms outside it on average in run 2; the period points to the eight explosions at once, each with its flash, sparks, smoke and a new ring for the image to bend, though what the graphics card did in those frames was not measured. That is a burst of eight explosions in one step, which the requirement does not name; it asks for eight waves in the level. Their reaches were set apart so that the waves are replaced one at a time. The burst was within the limit too (0.29 %).

**Where the time goes.** A Flight Recorder profile of 20 s of the stress level, made between runs 2 and 3 with the waves still together: of the processor's samples of Java code, 27 % are the simulation's shots against ships and loose objects (`Combat.walk`), 11 % the particles moved (`Particles.update`), 14 % the loose objects' collisions, 8 % `StrictMath.pow` in gravity, and some 8 % the drawing calls (`ShapeRenderer`, `DrawListPainter`). Of the memory allocated, half is the particles' shapes made anew each frame (`SceneBuilder.addParticles`), a tenth lists that grow, 8 % the rest of the scene. In run 3 that came to some 550 MB of garbage a second, about 1.9 MB a frame: G1 collected the young generation every 0.43 s, in about 1 ms at the median; one pause of 144 ms made the longest frame, 149 ms.

**All three runs were made on a machine loaded by other builds** (load averages 34 to 63 on eight cores; two other test JVMs at 2 to 3 cores each at the time), which lengthens both the frames and the collector's pauses. That an idle machine does as well or better is likely, but not shown.

## Consequences

- **A package from another computer may be stopped by Gatekeeper.** A program downloaded, sent by AirDrop or unpacked from an archive that was downloaded carries macOS's quarantine mark, and an app without a Developer ID signature and notarisation is then refused at the first start ("Apple could not verify 'Fysix 2' is free of malware"). The person must, once: try to open it, then in System Settings, Privacy & Security, choose "Open Anyway" for Fysix 2 and confirm; or in Terminal run `xattr -dr com.apple.quarantine Fysix2.app`. A package copied straight from a disk without the mark starts directly. To hand it over as one file: `ditto -c -k --keepParent Fysix2.app Fysix2.zip`. Signing and notarising need an Apple developer account and are not part of W9.
- **Requirements, none set to `klar`:**
  - FX_R19.08 `pågår`: the package is built and started here; the human check "Paketet går på en annan dator" is the gate's.
  - FX_R18.26 `pågår`: shown here is macOS only. Windows and Linux are neither built nor run; nothing in this part has run on them.
  - FX_R19.01 `pågår`: measured within the limit, but before part A's glow and light and part C's star dust and grid, which add to the drawing, and on a loaded machine. The plan names the gate's measurement as the proof; it is to be run again when A and C are merged, on the M1 awake and with nothing else running, and recorded in the gate report.
- **`Game.drawMatch`** is the match's drawing taken out of `Game.render` unchanged, so that the measurement draws as the game does. Part A changes the pipeline it calls and may change `Game`; whoever merges keeps the two together. No rendering code (`RenderPipeline`, `glow.frag`, `DrawListPainter`) is changed by this part.
- **`quick`** gains `StressMatchTest`, 3.5 to 5 s in `client-core`'s test JVM beside its other tests, and `StartCheckTest`, under a second.

### What only a person can check

- That the package starts and plays on another Mac, after the Gatekeeper step above, and on an Intel Mac not at all (the runtime is arm64).
- That the game builds and runs on Windows and Linux.
- How the game looks and plays at the frame rate measured: the measurement counts frames, not whether the picture is smooth to the eye with vertical sync on, as the game runs.

## Addendum 2026-12-11: only this system's native code, from every jar (the gate's architecture review, D1)

The W9 gate's architecture review found that the package still carried other systems' native code, although this note says "A library's native code for another system is left out of the package". The stripping ran only over `*-natives-desktop.jar`, and other jars were dropped only by `-natives-windows` or `-linux` in their names. Jamepad's jar (`jamepad-2.26.5.0.jar`, which `gdx-controllers-desktop` 2.2.4 brings) is named neither way and shipped whole: its Windows `.dll`s, its Linux `.so`s and its macOS x64 `.dylib`. So did LWJGL's `-natives-macos` jars for x64 and the x64 `.dylib`s of libGDX and FreeType, beside a runtime that is arm64 only.

- **Decided:** a native library for another system, *or for another architecture of this one*, is left out of the package, from every runtime jar that carries one (`nativesForThisSystem`, `desktop/build.gradle.kts`). A jar left with nothing but its `META-INF` (LWJGL's natives for another system) is left out whole. The build's class path is unchanged and keeps them all.
- **How a library's system and architecture are told:** the system by the file's ending (`.dll` Windows, `.so` Linux, `.dylib` or `.jnilib` macOS); the architecture by LWJGL's folder (`<system>/x64|x86|arm64|arm32/`), else by the end of the file's name as libGDX, its FreeType extension and Jamepad write it (`64` x64, `arm` arm32, `arm64`, `riscv64`, nothing x86). This system's architecture is the build JVM's `os.arch`, which is also the runtime's that jpackage takes from it.
- **`packageCheck` now checks the image itself:** it lists every native library inside every jar of the built package and fails on any not for this system and architecture, naming the jar and the entry. Before that it shows the rule on a jar of planted libraries, one per other system and architecture in both ways of naming, and this system's own: it fails unless every other is named and this system's is not.
- **Shown on the builder's M1 (macOS arm64):** the check passed and named all 12 planted others. With the stripping turned off by hand, the check failed and named 24 libraries, among them all seven of Jamepad's for other systems; the change was put back. In the package that passed, each jar holds only arm64 `.dylib`s: `libgdxarm64`, `libgdx-freetypearm64`, `libjamepadarm64`, and LWJGL's `macos/arm64` jars. `Fysix2.app` is **67.1 MB** (the runtime 51.4 MB); the main menu was drawn 3.63 s and 2.87 s after the start in two runs, with no warning or error logged. The libraries left out come to about 4.4 MB of compressed jar entries, counted from the library jars, not by building the old package again.
- **Not shown:** Windows and Linux are not built (FX_R18.26 as above); the rule's naming of their libraries is shown only on the planted jar. No gamepad was connected during the start check, so that Jamepad's arm64 library loads and works from the package is not shown beyond the start logging no error.
