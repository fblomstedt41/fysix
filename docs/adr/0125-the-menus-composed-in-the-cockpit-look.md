# 0125 The menus composed in the cockpit look

**Status:** in force. 2026-12-20, wave W9, before its gate. Written in English at the customer's request. It changes `clientcore.api`:
- `MenuRow` and `MenuScreen`, additions;
- `ScreenLayout.Menu`, a change;
- `GameSession.menuDrawing`, new;
- `InterfaceDrawing` and `MenuGroup`, new.

It retires `client-gdx`'s `MenuPainter`. It builds the menu part of the customer's choice in `0123`. The display and the radar follow in notes of their own.

## Context

On 2026-12-20 the customer said the menus are "inte genomtänkta" and "inte snygga". They named three things: only a list of text, too much on one screen, and hard to see which row is chosen. They chose Audiowide (`0124`) and the cockpit look, sketch B in `docs/waves/W9/utseende-2/` (`0123`).

A menu was a `MenuScreen` of plain rows. The style was decided by `client-gdx`'s `MenuPainter`: where each text stands, its colour and its strength. It placed the text at the places `ScreenLayout.Menu` gives, and it had a `"> "` before the chosen row. The fit tests (`ScreenFit`) worked out again where the painter would put each text.

The players' rows in the setup stood in under the player's row, three spaces in. The only sign of the groups was those spaces.

## Decision

### The logic composes a menu, and the painter draws it

- **`InterfaceDrawing`.** The interface as it is to be drawn: lists of shapes (`DrawList`, each with its own line width), then texts. Each `InterfaceDrawing.Text` has:
  - its place: left, and the top of its capitals;
  - its size, face, colour and strength.

  `width()`, `right()` and `bottom()` measure it as `TextMetrics` places its letters.
- **`GameSession.menuDrawing(width, height)`.** Gives the menu shown now as a drawing, or null while a match is played. The composer, `clientcore.internal.MenuLook`, decides every place, colour and face. `ScreenPainter` draws the shapes through `OverlayPainter` and the texts through `TextPainter.text(Text)`, at each text's own size. `MenuPainter` is gone.
- **The look**, as sketch B:
  - The title is in capitals in the headings' face, with a rule under it: a yellow mark at its start and a dot at its end. A title too wide for the window is drawn smaller.
  - The rows are in a rounded panel. A row's label is in capitals in the headings' face. Its value stands at the panel's right, in the headings' face too.
  - **The selected row is a lit band.** A yellow fill and frame, with a dot before the label. There is no more `"> "` marker.
  - **A setting's selected value stands between two yellow arrows.** It is a row whose value left and right change.
  - The text under the rows and beside them is in the body's face.
  - The key help is drawn as keys. Each "key: what it does" becomes the key in capitals in a frame, then its words. Where the keys would not fit, the help is one line.

### The menu model knows kinds and groups

- **`MenuRow.kind`:**
  - `ITEM`, a row to choose. The old three-argument constructor makes this kind.
  - `SETTING`, whose value left and right change. The setup's rows and the settings' rows are marked so, except the rows that open a page, such as the controls.
  - `TEXT`, a line of text among the rows. A list too long for the window shows its lines and its "(n rader nedanför)" this way. It is drawn in the body's face and is never chosen.
- **`MenuRow.group` and `MenuScreen.groups`.** Groups (`MenuGroup`: a caption and a frame colour) that rows name by index. `MenuRow.in(index)` and `as(kind)` copy a row. The old five- and six-argument `MenuScreen` constructors give no groups.
  - **The setup** has the match's group ("Match", in `SOLID`) and one group per player, in the player's colour (`PlayerLook.COLOURS`). A player's group has no caption: its first row, "Spelare n", heads the card. The rows no longer start with spaces.
  - **The settings** have six groups: Ljud, Bild, Kamera, Läsbarhet och språk, Spel and Styrning. Their rows keep their order, so no row index changes. The language row is in "Läsbarhet och språk".

  New texts, both languages: `setup.match`, `settings.sound`, `settings.picture`, `settings.camera`, `settings.reading`, `settings.play`, `settings.controls`.

### Panels side by side where they fit, a list everywhere else

- **A grouped menu is shown in panels** where the window holds them: two or three columns, each at least 300 px at the standard size.
  - The first group's panel stands at the top left, with the menu's lines under it, wrapped to its width.
  - Each other group's panel stands in the column that is shortest so far.
  - The rows in no group, the setup's "Starta" and the settings' "Tillbaka", are buttons at the foot of the first column.
  - In a panel, a row whose label and value are too wide together has its value on a second line.
  - A row that cannot be chosen and has no value is left out, such as an empty place's lives. A player who does not play has a card of one line.
- **Every other menu, and a grouped one that does not fit, is the list**:
  - in a larger text size, in the smallest window, and in a mission's setup, whose campaign stands beside the rows;
  - `GameFlow.view` asks the composer (`MenuLook.inCards`), and only the list goes through the old fitting and scrolling;
  - in the list, a group's rows under the row that heads it stand in 18 px, and those that cannot be chosen and have no value are left out, as in the panels. The logic counts the rows the list shows (`MenuLook.shown`).

### `ScreenLayout.Menu`, the list's places

Rows stand in bands of 28 px; before, they were lines of 18 px. The geometry:

| What | Where |
|---|---|
| The title | 48 px in from the top-left corner |
| The rule under it | 36 px under the title |
| The panel | 18 px under the rule; 14 px out past the content's edge to the left |
| Inside the panel | 10 px above the first band and below the last |
| A row's label | 26 px in |
| The panel's right edge | 20 px before the text beside it |
| A value | ends 28 px before the panel's right edge, and is at most 220 px wide in the headings' face (`valueRoom`) |
| The key help | its frames reach 4 px above the help's text |
| The content | stays 16 px above the help (`floor()`) |

The methods:
- New: `rowHeight`, `right`, `panelLeft`, `panelRight`, `ruleY`, `panelTop`, `panelBottom`, `floor`, `lineRoomBeside` and `rowTextRoom`.
- `labelLeft` is now where a label stands after the dot, 26 px in. `valueLeft` and `MARKER` are gone. Only the logic reads `ScreenLayout.Menu` now; `client-gdx` reads `ScreenLayout.Hud`.
- `linesBeside()` no longer takes the rows. Text beside the rows may now reach down to the key help. Lines under the rows then keep to the panel's width (`lineRoomBeside`), so the two columns stand apart.

Descriptions and briefings are wrapped where they stand, evenly, and not twice. They are cut at 80 letters as before, or narrower where the place is narrower.

### Texts

The setup's ship row is now "skepp", not "skepp och utrustning". At 150 % text in the list, "SKEPP OCH UTRUSTNING" in capitals ran into its value. The value, as "jagare, efterbrännare", says what the row holds. English keeps "ship and loadout", which fits. The W9b protocol names the row as it now reads.

## Tests

- **`ScreenFit` measures what is drawn.** A menu is composed as the game composes it. Each text is measured in its own face where it stands. A fault is a text that:
  - passes an edge of the window;
  - reaches the key help, unless it is the help;
  - overlaps another text;
  - was cut by the logic.

  This is stricter than before, when the test worked out where the painter would place each text, in one face. `ScreenWalkFitTest`, `SetupFitTest`, `StarLimitsTest`, `ListsFitTest`, `CreditsTest` and `MissionRun` measure through it unchanged.
- **`TextBackdropTest`** covers each text of the pause and the results where the drawing places it. `Backdrops.menu` lays its panel round all the drawing's texts and panels.
- **`MenuLookTest`, new**, with planted faults. With the arrows given to no row and the panels never fitting, three of its four tests fail.

  | Test | Shows |
  |---|---|
  | `theTitleAndTheRowsAreInTheHeadingsFaceAndTheTextAndTheHelpInTheBodys` (FX_R16.16, FX_R16.17) | which face each kind of text is drawn in |
  | `theSelectedRowStandsInALitBandAndASettingsValueBetweenArrows` (FX_R16.16) | the lit band and the arrows |
  | `theSetupShowsTheMatchAndEachPlayerOnACardOfTheirOwnAndTheStartAsAButton` (FX_R16.16, FX_R16.04) | the setup's cards and its start button |
  | `theSettingsStandInGroupsEachWithItsName` (FX_R16.16, FX_R16.06) | the settings' groups, all 28 rows at once in the window the game opens with |

- **Tests changed with the look:**
  - The tests that chose a player's rows by their three leading spaces now name them without them.
  - `SetupFitTest` finds the lowest window with a board of three lines, which is now a little higher than 230 px.
  - `TextWalkTest` reads a `TEXT` row as text, and walks the settings' rows down. It now reaches `menu.rowsAbove` and `menu.rowsBelow`, and the groups' captions.

## Consequences

- Nearly every reference image with a menu changes. They are rendered again, reviewed by `bildgranskare` and committed as `golden`.
- The table of the results and of the tournament is still text lined up with spaces. Pictures of a level or a ship beside the setup are not built yet. Both are in the plan's step 3. The editor and the lab keep their own panels.
- FX_R16.04, FX_R16.16 and FX_R16.18 stay `pågår`. Whether the menus look thought through and good, and whether the chosen row is easy to see, is the customer's to judge (`docs/waves/W9/grindrapport.md`).

## Addendum, 2026-12-20: the image review's findings

The image review of this change (`docs/waves/W9/bilder-runda-3.md`) approved 12 of the 13 changed images. It rejected `game-tournament-setup`, finding B1: the tournament's setup has no arrows, though left and right change its rows. Each such row is now marked `SETTING`:
- the tournament's setup, all rows but the start (`TournamentMenu.rows`);
- a profile's colour, keys to take and looks;
- the controls' device and steering.

Its finding N2 is acted on too. An empty place's name, as "SPELARE 4 ingen", was in the player's colour, dimmed, about 2.4:1 against the ground. It is now in white, dimmed, as the old list had it.

A new test shows B1: `MenuLookTest.everyRowThatLeftAndRightChangeHasItsArrowsInTheTournamentsSetupAsInTheDuels` (FX_R16.16). With the tournament's rows left as `ITEM`, it fails.

The images that change with this are rendered again and reviewed again before they go in.
