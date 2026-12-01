# 0050 Duels are recorded, and the version comes from the build

**Status:** in force. 2026-12-01. Wave W4. Changes `ReplayHeader` in `session.api`, the recording format (version 1 to 2), and `GameSession.Environment` in `clientcore.api`. Written in English at the customer's request.

## Context

FX_R18.09 asks that a match can be recorded as start state, seed and input, and played back with the same result. FX_R18.23 asks that a recording carries the program version and the checksums of the level and the data files, and is refused when they do not match. Until now only the flight lab recorded: `0034` left the recording of duels to W4, because the header could not say how a duel was set up. And the program version was a label set by hand (`"w1-dev"` through W2, `"w3-dev"` since), which the audit of 2026-12-01 found (`docs/krav/audit-2026-12-01/chapter-18.md`, F1, F2, F7).

## Decisions

- **`ReplayHeader` gets a `setup` line:** what the recording program needs to set the match up again, in its own words. The flight lab writes `-` (`ReplayHeader.NO_SETUP`); a duel writes `duel <level> <rule set> <lives>:<ability> ...`, one entry per slot. The session module does not read it; the client does.
- **The recording format is version 2:** a `setup` line follows the `seed` line. Version 1, the lab's recordings so far, is still read, with the setup `-`. A sample in version 1 lies in `session/src/test/resources/replay/v1/flight.replay`.
- **Every duel is recorded** (`DuelRecording`, `client-core`): the header carries the program version, the checksum of the level file, and one checksum of the tuning, the fighter, the cannon, the bomb, the shrapnel and the rule set played. When a duel ends, played out or left from the pause menu, its recording goes to `GameSession.Environment.recordings`. The window program saves it next to the lab's flights, as `duell-<time>-<n>.replay`, when the Gradle task `run` started it.
- **Playing a duel back** (`DuelRecording.play`) sets the match up from the setup line and the game's own files, checks the header against them, and runs the steps; the playback fails unless the duel ends in the state it was recorded in. Every slot flies the fighter on its own team, as every duel does now.
- **The program version is the commit it was built from:** the build of `desktop` runs `git describe --always --dirty --abbrev=12` and writes the result into the program's resources (`fysix2/version.txt`). The lab and the game both carry it. A program not built by Gradle says `unknown`.

## Consequences

- `GameSession.Environment` has two more fields; the window program and the render probe pass them.
- A recording made by one commit is refused by another. Two builds from the same commit with uncommitted changes both say `-dirty` and are not told apart; the end-state check still refuses a recording that no longer leads to its end.
- Watching a recorded duel in the game (the demo behind the main menu, FX_R16.13) is a later wave's work; this decision gives it the recordings to play.
