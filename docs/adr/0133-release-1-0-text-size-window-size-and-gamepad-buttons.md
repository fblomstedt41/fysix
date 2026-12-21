# 0133 Release 1.0: the text size everywhere, the window's size and the gamepad's buttons

**Status:** in force. 2026-12-21, release 1.0, stream B. Written in English, as the release's documents are. It changes `clientcore.api` (`EditorSession`, `LabSession`, `ScreenLayout`, `InputMapper`, `GameSession`) and `format.api` (`SettingsDef`, `FormatVersion.SETTINGS`), and grows with the stream's commits.

## Context

The release closes the requirements whose part was still missing in the code (`docs/release/1.0/lage.md`). Stream B's are the player's: the text size of the settings in the editor's panel and the flight lab (FX_R16.15), the window's size in the settings (FX_R16.06), the gamepad's buttons bound anew (FX_R02.05) and a match behind the main menu (FX_R16.13).

## 1. The text size in the editor's panel and the flight lab (FX_R16.15)

The settings' text size (75 % to 200 %) held in the menus and the displays, not in the editor's panel or the lab.

- **The editor's panel.** `EditorSession.textScale()` is the settings' size when the editor was opened, at most `ScreenLayout.EDITOR_MOST_SCALE`, 1.5. `ScreenLayout.editorScale` and `editorPanelWidth` give the panel's size and width: the panel, 400 px at the standard size, grows with its text, so every row fits as it does at the standard size (`EditorPanelFitTest` stays true at every size). At 200 % the panel would take 800 of the smallest window's 1024 px and leave the canvas too little; 150 % leaves it 424 px. `client-gdx` loads VisUI's skin with the interface's font at that size (`EditorSkin.load(double)`, `InterfaceFont.standard(float)`), and makes the skin anew when the size changed since it was loaded.
- **The flight lab.** `LabSession.Environment` has the settings' text size (a constructor without it keeps the standard size), and `LabSession.drawing(width, height)` places the lab's text, the measurements, the tuning panel and the key help or, stopped, what stopped it, as `client-gdx`'s `LabInterface` placed it before, at the settings' size, as large as the window holds every line. `LabInterface.paint` draws the drawing; its old methods that placed the lines are gone. The desktop program passes the settings' size to the lab and to the editor's skin.
- **Shown by** `TextSizeEverywhereTest` in `client-core`: the editor's size follows the setting up to 150 %, the panel grows with it and leaves the canvas more than 40 % of the smallest window; the lab's text grows with the setting, and at every size, with the panel open or closed, in 1280 × 720 and 1024 × 640, no line passes the window's edge or lies over another.
- **Only in the window:** how VisUI lays the larger font out in the panel's widgets, and whether it is pleasant to read. The render probe's editor picture is drawn at the standard size and does not change.

## 2. Settings format 4: the window's size and the players' gamepad buttons

The two new settings are saved, so the settings' format takes one step, version 3 to 4, for both (one version for the release, as W9 had one for the wave).

- `SettingsDef.windowSize`: one of `SettingsDef.WINDOW_SIZES`, `1280x720` (the window the game always opened, `DEFAULT_WINDOW`), `1600x900`, `1920x1080` and `screen`, a window as large as the screen. A fixed list keeps the row a choice of left and right like the others and the file simple to check; a size the list lacks is refused, naming the file and the field.
- `SettingsDef.padButtons`: four maps, one for each player, from the action's name to the button's (`PadControl`'s name). An action not named keeps the default buttons (`0095`), so an empty map is the default layout, and the default stays the default: a file that chose nothing says nothing. The buttons sit in the settings, not in `PlayerControlsDef`, which the profiles also hold: changing that record would have changed the profiles' format too.
- `SettingsV3ToV4` gives a file of version 3 `1280x720` and four empty maps, and refuses one that already names either. The shipped `assets/data/settings.json` is of version 4; the version 3 sample `format/src/test/resources/data/v3/settings.json` is the shipped file of W9. The constructor with W9's 24 values stays and gives both fields their defaults, so code that does not know them still builds; `withWindowSize` and `withPadButtons` copy the settings with one changed, and `SettingsEditor` carries both through every change.

## 3. The window's size (FX_R16.06)

- The settings' picture group has the row **Window size** after full screen; left and right step through the sizes, shown as "1280 × 720" and so on, or "the screen's size".
- `ScreenLayout.windowSize(choice, screenWidth, screenHeight)` gives the window's width and height: the size chosen, no larger than the screen and never smaller than 1024 × 640, the smallest window the interface is laid out for (`0070`), which the window's limits keep as before.
- The desktop's `Game.apply` gives the window that size at start and whenever the setting changes; in full screen it is kept for when full screen ends. Leaving full screen now returns to the chosen size, not to the size read from the window before full screen began (read in pixels, with `HdpiMode.Pixels`, while the window is sized in the screen's points). `DesktopLauncher` is unchanged: the window still opens at 1280 × 720 and takes the chosen size on the first frame.
- **Shown by** `WindowSizeSettingTest` (the row, its values, saved, kept through a change of language; the size within the screen and the smallest window) and `WindowAndPadSettingsFormatTest` (the format).
- **Only in the window:** that the window takes the size on macOS, and how a window as large as the screen sits under the menu bar.

## 4. The gamepad's buttons (FX_R02.05)

- On a player's controls page, a player on a gamepad can choose a new button for each action a button drives (`InputMapper.padRebindable`): fire, the ability, the second weapon, the tether, turning against the travel, the side thrusters, the zooms and the map. The stick still steers and the right trigger still gives gas; those rows cannot be chosen.
- Choosing a row asks for the next button of that player's gamepad (`rebind.padPrompt`), as the keyboard's rows ask for the next key; Start or Escape cancels. Every button and the left trigger can be chosen (`InputMapper.padChoosable`), not Start, which goes back in the menus and pauses a match, so a player cannot lose the way out. The menus keep A to choose and Start to go back whatever a player chose.
- A chosen button drives its action alone, and the action it was a default of loses it; a button the player chose for another action is refused (`rebind.padTaken`), as a key in use is. There is no row that resets the layout: choosing the default button again gives it back.
- `InputMapper.takePadPress(pad)` gives the button pressed last; `InputMapper.holdPads(before)` takes the pads' state over when the controls are made anew after a change, so a button or the stick held through the change is not pressed again. Before, holding the stick on the device's row stepped once for every frame after the first.
- **A name the game does not know** (fix round, `docs/release/1.0/arkitektur.md` finding 10). The settings' check (`DataChecks`) cannot know `client-core`'s `Action` and `PadControl`, so it refuses only a blank name; `InputMapper` leaves out an entry whose action or button it does not know, as before, and since the fix round logs a warning naming it, where the rest of the settings is refused by name. `PadButtonsTest.aButtonOrActionTheGameDoesNotKnowIsLeftOutWithAWarningInTheLog`.
- **Shown by** `PadButtonsTest`: the default layout for a player who chose nothing, a chosen button driving its action alone, the page taking the next button and refusing one in use, Start cancelling, the choice saved per player, and a stick held through a change counting once.
- **Only with a gamepad in hand:** the customer has none, so no button has been pressed on real hardware (`docs/release/1.0`).

## 5. A duel of bots behind the main menu (FX_R16.13)

The requirement asks for "a recorded match" behind the main menu. A shipped recording is replayed step by step through the simulation, so any change to the tuning, a ship or a level after it was made would replay it into another match; the release would carry a file that has to be made anew at every such change. A duel of two bots played live shows the same, needs no file, and is made by what the game already has: the setup a tournament uses for two bots (`DuelSetup.tournamentMatch`) and `GameMatch`, as the smoke test and the bots' soak play them.

- `internal` `MenuDemo` plays the duel: on the shipped duel levels in turn (never a level of the player's own), the hardest bots, the standard rule set, each level for at most 60 s (`MenuDemo.MOST_SECONDS`) or until the match ends, then the next.
- It starts on the first frame after the main menu has been drawn (`GameFlow.menuDrawing`), so the menu comes first and the start check's time to the menu is unchanged; any item chosen stops it, and it starts again, on the next level, when the main menu is drawn anew.
- It is silent: the duel's events never reach the sound. Nothing of it is kept: its recording is never handed on, and no best time, profile, ranking, tournament or progress is written, for only `GameFlow`'s end of a player's match does that. Its input mapper is its own, which no key reaches: the keys steer the menu.
- `GameSession.demoPanes(width, height)` gives its panes, the world only, without displays and radar; `ScreenPainter` draws them where it draws a match, and the menu over them. `GameSession.menuArt` then lays the ground over the whole window at 60 % (`MenuDemo.DIM`) instead of the line art, and the backdrop round the menu's text it lays over a match.
- **Fewer flashes:** with fewer flashes on, the menu stays still: no duel, the line art as before. The switch is there for players whom flashes and sudden light bother, and a match nobody asked to watch is the first thing to leave out for them.
- **Shown by** `MenuDemoTest` (behind the menu once drawn, dimmed, the world only, the bots flying, the keys steering the menu, stopped by a choice and back with the main menu, the same sounds as the menu alone and no file written over 70 s, still with fewer flashes) and `MenuDemoTurnsTest` (the levels in turn, the next after the longest).
- **Only in the window:** whether the dimmed duel is pleasant behind the menu, and how long the first frame with the duel takes on the customer's Mac. The render probe draws the main menu on its first frame, before the duel starts, so `game-menu.png` is expected not to change.

## 6. The shipped missions' words in English (FX_R16.09)

Added in the release's fix round (stream H), from the architecture review (`docs/release/1.0/arkitektur.md`, finding 5), to record what stream B built with REL.25 and REL.26 (`0131`). The `TextsDef` format did not change; a contract was added to a file a translator edits.

- **The keys.** `assets/text/names/en.json`, which since `0103` names the shipped levels and rule sets, also holds the other words of the shipped missions, campaigns and levels:
  - `missions.<file>.name`, `.briefing`, `.summaryWon`, `.summaryLost`, `.texts.<id>` and `.goals.<id>`;
  - `campaigns.<file>.name` and `.description`;
  - `levels.<file>.description`.

  `<file>` is the file's name without `.json`, its dashes taken out by a capital (`GameData.camel`): `missions/krokta-skott.json` is `missions.kroktaSkott`.
- **An id as a key part.** A text's or a goal's id is made a part of a key by `MissionWords.part`: å and ä become a, ö becomes o, é becomes e, and each word after the first starts with a capital, so `"i störzon nord"` is `iStorzonNord`. Two ids of one shipped mission that fold to the same part would share a key; `MissionsInEnglishTest` refuses that, and requires every key of every shipped file to be in the English file.
- **Whose words.** Swedish has no file of names: the files' own words are shown. A mission, campaign or level of the player's own has no key and shows its own words in either language.
- **The simulation never sees the translated mission.** `GameMatch` keeps two: `mission`, the file's own, which the simulation plays and the recording names; and `shownMission`, the same mission with its words in the language in force, which only the picture and the menus are given. A recording is therefore the same in every language, and plays back in either.
