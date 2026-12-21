# Release 1.0, stream B: what the player notices

Stream B built the parts the player notices that were still missing in the code (`lage.md`): the own ship on the radar, the map's legend, the text size everywhere, the missions in English, the window's size, the gamepad's buttons and the duel behind the main menu. Decisions are in `docs/adr/0133`; this page says what was done, how it is shown, and what only a person can judge.

## Commits

| Commit | What | Requirements |
|---|---|---|
| `536ed305` | The radar rings each pane's own player's ship | FX_R08.14 |
| `b2ad23fc` | The map's legend names orbits, doors and other ships | FX_R16.08 |
| `c0449a19` | The shipped missions' and levels' words in English | FX_R16.09 |
| `d2e25894` | The text size holds in the editor's panel and the lab | FX_R16.15 |
| `7a291fbe` | Settings format 4: the window's size and each player's gamepad buttons | FX_R16.06, FX_R02.05 |
| `43c8ab73` | A duel of bots behind the main menu | FX_R16.13 |

## The items

### 1. The own ship on the radar (FX_R08.14)

`Radar.map` rings the ship of each player a pane belongs to, in the player's colour; a shared pane rings every person's ship, a split pane only its own; the computer's ships are not ringed.
Shown by `RadarAndMapLookTest.theRadarRingsThePlayersOwnShipAndNotTheComputers` and `eachSplitPaneRingsItsOwnPlayersShipAndASharedPaneRingsEveryPersons`.

### 2. The map's legend (FX_R16.08)

`MapLook` names only the kinds of mark the level has, each drawn as the map draws it: body, orbit, wall, door, goal, other ship and "you". New texts `map.orbit`, `map.door`, `map.ship` in both languages.
Shown by `RadarAndMapLookTest.theLegendNamesOnlyTheKindsOfMarkTheLevelHasEachDrawnAsTheMapDrawsIt` and `aLevelWithADoorHasTheDoorInTheLegendAsALine`. No shipped level has a door, so the text walk lists `map.door` as not reached and names that test.

### 3. The text size in the editor's panel and the flight lab (FX_R16.15)

The editor's panel follows the settings' text size up to 150 % and widens with it; the lab's text is placed by `LabSession.drawing` at the settings' size, as large as the window holds it.
Shown by `TextSizeEverywhereTest`. Only in the window: how VisUI lays out the larger font in the panel's widgets.

### 4. The missions and levels in English (FX_R16.09)

Every shipped mission's name, briefing, texts, goals and summaries, the campaign's name and description, and the 31 shipped levels' descriptions have English words in `assets/text/names/en.json` (keys `missions.<file>.*`, `campaigns.<file>.*`, `levels.<file>.description`). Swedish keeps the files' own words (ADR 0103: there is no Swedish names file). A mission of the player's own shows its own words in either language.
Shown by `MissionsInEnglishTest` (four tests), `TextWalkTest.inEnglishTheShippedMissionsCampaignAndLevelsTakeTheirWordsFromTheFileOfNames`, and the slow `ScreenWalkFitTest.everyShippedMissionsBriefingFitsTheSmallestWindowInBothLanguagesAtEveryTextSize`.
The English campaign description was shortened to fit the smallest window at 200 %.

### 5. The window's size (FX_R16.06)

The settings' picture group has a row *Window size*: 1280 × 720, 1600 × 900, 1920 × 1080 or the screen's size. The desktop gives the window that size at start and on change, within the screen and never below 1024 × 640; leaving full screen returns to it.
Shown by `WindowSizeSettingTest` and, for the format, `WindowAndPadSettingsFormatTest`. Only in the window: that macOS gives the window that size, and how a window as large as the screen sits under the menu bar.

### 6. The gamepad's buttons (FX_R02.05)

A player on a gamepad picks a new button on the controls page, as a key is picked: Start or Escape cancels, a button the player chose for another action is refused, the stick and the throttle stay. An action not chosen keeps the default buttons, so the default stays the default. Saved per player in settings format 4.
Shown by `PadButtonsTest`. Not tried with a real gamepad: the customer has none.

### 7. A duel of bots behind the main menu (FX_R16.13)

Once the main menu has been drawn, two of the hardest bots fight on the shipped duel levels in turn, a level at most 60 s, dimmed under the menu, silent; any item chosen stops it. Nothing is recorded or written. With fewer flashes the menu stays still.
Shown by `MenuDemoTest` and `MenuDemoTurnsTest`. Only in the window: whether the dimmed duel is pleasant behind the menu.

## For the customer's play session

- The window's size row: each size, and the screen's size, out of full screen and back.
- The main menu with the duel behind it: readable, not distracting; with *Färre blixtar* on, the still menu.
- The editor's panel and the flight lab at 150 % and 200 % text.
- The English missions: read a briefing or two in English.
- The gamepad buttons cannot be tried without a gamepad.

## Reference images expected to change

- Every match picture that shows a radar (the own ship's ring).
- The map probe's picture (the legend's kinds).
- The flight lab's pictures, possibly: their text is now placed by `LabSession.drawing`.
- `game-menu.png` is expected not to change: the probe draws the main menu on its first frame, before the duel starts.
- The editor's pictures are drawn at the standard size and are not expected to change.

## Proposals for `krav.yaml` (not edited here)

- FX_R16.13: "En förevisning som spelar upp en inspelad match bakom huvudmenyn" → "En förevisning där botar spelar en duell bakom huvudmenyn, samt eftertexter." A live duel of bots replaces the recorded match (ADR 0133, section 5).
- FX_R08.14 and FX_R16.08: the wording of proposals 2 and 3 in `docs/waves/W9/kravforslag-utseende.md`, which the radar's ring and the legend now follow.
- FX_R16.06: name the window's size among the picture's settings: "bild (fönstrets storlek, fönster eller helskärm, …)", since the game never changes the screen's resolution (FX_R16.07).

## Outside the stream's area

- `desktop`'s `Game` and `LabMode` pass the text size to the lab and the editor's skin (item 3), and `Game.apply` and `Window` give the window its size (item 5). `DesktopLauncher` is unchanged.
- `GameFlow.makeSetup` is package-private now, for `MenuDemo`.

## Open

- The English words' open questions from the translation: "Fyr-" in the level names (beacon or four), "Gravity is the resource, a tool", and "the Overlord". The words in the file are a choice; a native reader may improve them.
- No gamepad has pressed a button on real hardware.
