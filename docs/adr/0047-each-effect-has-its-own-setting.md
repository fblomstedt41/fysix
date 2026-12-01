# 0047 Each effect has its own setting

**Status:** in force. 2026-12-01. Wave W4. Changes `SettingsDef` in `format.api` and the settings file format, from version 1 to 2. Written in English at the customer's request.

## Context

FX_R14.16 asks that distortion, screen shake, flashes and the amount of particles can each be set from 0 to 100 %, and that the game is fully playable with all of them at 0. Settings version 1 (`0029`) had one share, `effects`, for everything. The distortion (`0046`) and the particles already read it; the screen shake (FX_R08.15) and the flashes of explosions (FX_R14.13) come in this wave and need their own.

## Decisions

- **Settings format version 2** replaces `effects` with four shares, each 0 to 1: `distortion`, `shake`, `flashes` and `particles`. The checks name the field that is out of range.
- **A version 1 file is carried over** (`SettingsV1ToV2`): each of the four gets the share `effects` had, so a player who turned the effects down keeps them down. A version 1 file that already has one of the new fields is refused, as any unknown field is. A sample in the old version lies in `format/src/test/resources/data/v1/settings.json`.
- **`SettingsDef` keeps a constructor with one share** for code that sets all four at once, and `effects()` gives the largest of the four. Neither is written to the file.
- **The settings screen has a row for each,** in place of the one row for effects.

## Consequences

- `FormatVersion.SETTINGS` is 2. `docs/arkitektur/granssnitt.md` now also gives the level, tuning and weapon versions as they are (4, 4 and 2); that row had not followed `0043`, `0040` and `0044`.
- What each share does is in the code that draws it: the distortion scales the strength of the rings (`0046`), the particles scale exhaust, sparks and smoke, and the shake and flashes come with their own changes in this wave.
- Whether the game is fully playable with all four at 0 is shown by a test when the shake and the flashes are in; until then FX_R14.16 is in progress.
