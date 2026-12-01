# 0061 Player profiles

**Status:** in force. 2026-12-01. Wave W5. Adds a file format to `format.api`: the players' profiles (`ProfilesDef`, version 1). Written in English at the customer's request.

## Context

The requirements:
- **FX_R13.09:** a player profile keeps a name, a colour, keys, progress and statistics.
- **FX_R19.09:** profiles are kept in the user's home directory.
- **FX_R19.10:** a broken profile file is set aside, the game starts with the defaults, and the player is told.

The settings already hold the keys of players 1 to 4, by seat. Four colours tell the players apart, and each also has a mark of its own (FX_R14.19).

## Decisions

### The file

**`profiler.json`** lies in the player's own files (`HomeFiles`, `docs/adr/0057`), format `ProfilesDef` version 1. Each profile has:
- a name of 1 to 16 characters, unique whatever its case;
- a colour, one of green, yellow, white or red: the four players' colours;
- the keys and gamepad steering, as a player's controls in the settings;
- statistics added up over the matches played: matches, wins, shots, hits, kills, losses, own crashes and seconds flown.

**Progress** in missions comes with the missions (W7). Until then FX_R13.09 and FX_R19.09 are in progress.

### The profile screens

The main menu's "Profiler" row leads to:
- **the list,** each profile and "Ny profil";
- **a profile's page:**
  - its name, which can be renamed;
  - its colour, changed with left and right;
  - "Ta tangenterna från spelare 1–4", which gives the profile that player's keys from the settings;
  - "Ta bort";
  - the statistics.
- **name entry:** the letters and digits typed, Backspace, Enter to keep and Escape to leave. A letter is capital at the start of a word.

A new profile gets player 1's keys and the first colour no other profile has.

### Playing with a profile

- **The seat row.** In the setup, a person's seat row cycles: a guest ("människa"), each profile no other seat has, the bot, no one. No row is added, so the setup's picture changes only when a profile is chosen.
- **Keys.** A player with a profile plays with its keys; the settings are not changed, and after the match the settings' own keys are in force again.
- **Clashes.** Two people whose keys share a key cannot start. The setup says which players and which key.
- **Looks and names.** A profile's ship is drawn in its colour and the display shows its name. A colour another profile in the match has already taken goes to the next free one, and so does a guest's whose own colour a profile took. The marks go with the colours, so no two ships share either (`GameView.dress`).
- **Statistics.** When a match ends, what each player with a profile did is added to the profile. A bot's seat has no profile; an aborted match adds nothing.

### A broken file

A broken file is set aside, the game starts without profiles, and the main menu says so, as for the settings and the records.

## Consequences

- **The main menu has a sixth row,** so the main menu's reference image changes and goes to the image review.
- **Gamepads:** a profile's keys are only a keyboard's; which gamepad a person holds still follows the seat. Gamepads come in W9.
