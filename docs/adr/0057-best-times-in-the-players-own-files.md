# 0057 Best times in the player's own files

**Status:** in force. 2026-12-01. Wave W5. Changes `clientcore.api`: `GameSession.Environment` gets the player's own files (`HomeFiles`). Adds a file format to `format.api`: the best times (`RecordsDef`, version 1). Written in English at the customer's request.

## Context

FX_R09.05 asks that the best time per level is saved. FX_R13.04 asks that records are kept per level and rule set, and that a record set with other rules than the level's standard is marked "Ändrade regler". FX_R19.09 asks that settings, profiles, records, progress and own levels are kept in the user's home directory, where an update of the game does not reach them. FX_R19.10 asks that a broken settings, profile or save file is set aside and replaced by defaults, with a message to the player.

Until now only the desktop program touched the user's directory: it reads and writes `~/.fysix2/settings.json` itself (`docs/adr/0029`).

## Decisions

- **`HomeFiles`** in `clientcore.api` is the player's own files: `read(name)` (null when there is none), `write(name, bytes)`, and `setAside(name)`, which moves a broken file out of the way, keeps it, and returns its new name. The game decides what the files hold; the program around it decides where they lie. The desktop's `HomeDirectory` keeps them in `~/.fysix2`, beside the settings. It writes a file beside its place and then moves it there, so a crash while writing leaves the old one whole. A file set aside gets the suffix `.trasig`, then `.trasig2` and onward, so an earlier one is not lost.
- **`GameSession.Environment`** gets a seventh component, `home`.
- **The best times** are the file `rekord.json`, format `RecordsDef` version 1: a list of entries, each with the level's file, the mode, the rule set's id, whether the rules were changed, and the time in seconds. One entry per level, mode and rule set. A time must be positive and finite, and level, mode and rules must be given; otherwise the file is refused.
- **After a race,** the fastest time a person flew is offered. It is kept, and the file written, when it beats the saved one or there is none. A bot's time is not the player's record, and a ship that did not finish has no time. The results show the best time on the level with the rule set played, and "Nytt rekord!" when it was just set.
- **"Ändrade regler"**: a level names no rule set of its own; a rule set names the modes it is the standard of (`standardFor`). So "the level's standard" is read as the standard rule set of the mode played: Modern is now the standard of both the duel and the race. A time set with another rule set, such as Klassisk, is kept under that rule set and marked "Ändrade regler", on file and in the results.
- **A broken records file** is set aside when the game starts. The game goes on without best times, logs a warning, and the main menu says "Rekorden gick inte att läsa och är sparade som rekord.json.trasig." The next record writes a new file.
- **In a race from the menu,** a bot is the racing bot (`Bots.racer`, `0056`), not the duel bot.

## Consequences

- **The settings still go their old way:** a broken `settings.json` is logged and replaced by the shipped settings, but it is not set aside and the player is not told. Moving the settings onto `HomeFiles` comes with the profiles (FX_R13.09). Until then FX_R19.10 is in progress, and so is FX_R19.09 (profiles, progress and own levels are not built).
- **Whether "the level's standard" may differ from the mode's** is a question for the customer. A level could name its own standard rule set in a later format.
- **The duel's results** show no record: a duel has no time to beat.

## Addendum, 2026-12-01: the settings in the player's own files

- **`GameSession.open(assets, environment)`** reads the settings itself, from `settings.json` in the player's own files. When there is none, it uses the shipped settings. The old third argument, the settings, is gone, and so is `Environment.saveSettings`. Leaving the settings menu writes the file through `HomeFiles`. The desktop's own `SettingsFile` is removed; the file is the same `~/.fysix2/settings.json` as before, so a player's settings carry over.
- **A broken settings file** is set aside like the records, and the game starts with the shipped settings. The main menu says "Inställningarna gick inte att läsa och är sparade som settings.json.trasig; spelet börjar med förvalen." Before, the file was only logged and left in place, and the player was not told.
- **A game that cannot read its own data** still opens to name what is wrong. When it has no settings of the player's, it uses settings with no player keys; the menu keys are fixed and need none.
- **FX_R19.10** still waits for the profile file, which comes with the profiles.

## Addendum, 2026-12-01: the player's own levels, and the shipped files in the program

- **`HomeFiles.list(folder)`** gives the files of a folder in the player's directory, in alphabetical order; none when it is missing. `write` now makes the folders a file needs.
- **The player's own levels** lie in `banor/` in the player's directory (`~/.fysix2/banor/` on the desktop), one `.json` file each (FX_R18.14). The game reads and checks them as it does its own, and offers them after the shipped levels of their modes, marked "(egen)" / "(yours)". A recording names such a level by `banor/<file>`.
- **An own level that cannot be read or played** is left out and named in the main menu, and logged. It is not set aside: it is the player's work, perhaps half done in the editor.
- **The desktop program carries the game's files** in its own package (the `assets` folder as resources), so that libGDX's internal files find them through the class path wherever the program is started from.
