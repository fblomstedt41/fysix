# 0038 What the audit's catch-up changed

**Status:** in force. 2026-12-01. Replaces the line on catch blocks in `0011` ("Tomma `catch`-block stoppas av Error Prone vid kompilering, inte av arkitekturtesterna"). No interface or file format changes. Written in English at the customer's request.

## Context

The audit of 2026-12-01 (`docs/krav/audit-2026-12-01.md`) set 40 `klar` requirements back to `pågår`. The catch-up wrote tests for 33 of them and set them back to `klar`. Along the way the builder changed some code and data, and made two readings of requirement texts. The architecture guard reviewed the catch-up (`docs/waves/W3/arkitektur-catch-up.md`). This note records what changed and why.

## Decisions

- **The game checks the client's tuning values when it opens.** The lab's check is now one method, `ClientTuning.check`, used by both. It covers names no part of the game uses, missing values, and values the client cannot use. A wrong `data/tuning.json` names the file and the value on the error screen. Before, it crashed when a duel started (FX_R19.05).
- **The engine stays the deepest sound at every throttle** (FX_R15.01).
  - The engine plays at 55 Hz times a pitch of up to 1.6. The explosion now falls to 95 Hz instead of 60 Hz.
  - **The customer must judge by ear** whether the explosion still sounds right.
- **The full-zoom key shows the largest view whatever the player's own zoom** (FX_R08.11). Before, after zooming in by hand, it showed only part of it.
- **The shared camera moves like each player's own camera** (FX_R08.16, the builder's reading).
  - It eases toward the view it wants, in the zoom-out and zoom-in times.
  - While anyone fires, it moves at half that pace.
  - Before, it followed the ships at once, whoever fired.
  - **The customer may say the requirement meant a player's own camera only.**
  - The easing is one method, `AutoZoom.approach`, that both cameras use.
- **The game's panes draw the exhaust and the ring the way the lab does,** using `SceneBuilder`'s method and values in place of copies of their own (FX_R14.07, FX_R08.10).
- **Architecture rules:**
  - Image I/O (`javax.imageio`) is banned in the pure modules (FX_R18.03).
  - Every ban in `ArchitectureRules` has a planted fault, and a test names each one by its whole name. Removing any single ban fails a test.
  - Fixture types stand in for libGDX's graphics and network packages and for LWJGL.
- **No catch block may swallow its error** (FX_R18.10).
  - `CatchBlocks` reads the source of every module. Each catch block must throw, log, or hand the error to a method named `fail` or `failed`.
  - The test lists the modules it read, so a new module must be added there.
  - The sources are inputs of the test task, so a change runs it again.

## Consequences

- `CatchBlocks` reads text, not code, so the right words can fool it: a "throw" in a comment, a `.log(` that is not a logger, or a brace in a string. All 27 catch blocks in the code today are real; the rule stops the plain mistake.
- The 30 reference images are unchanged by the drawing and camera changes.
- **Still open from the audit** (seven requirements):
  - FX_R08.03 needs the radar (FX_R08.07, FX_R08.14, W4).
  - FX_R04.22 is the collision grid (W4).
  - FX_R18.09 and FX_R18.23 are recording a duel, and the program's version (W4).
  - FX_R18.16 is the measured draw time (W4).
  - FX_R04.18 waits for the customer's answer to W1 question 15 d.
  - FX_R18.11 needs a human check.
- **Tuning numbers still in code:** the engine's pitch range and the quiet thresholds in `AudioDirector`. They move to the tuning file with the effect values in W4.
