# 0103 W9 part B: the font and the text pass

**Status:** in force since part B was merged into `w9` (`7c9d3ec1`); changed by the addenda at the end, of 2026-12-10 and 2026-12-11. 2026-12-10, wave W9, part B (`0099`). Written in English at the customer's request. Changes `clientcore.api`: `TextMetrics` (the font's file, size, letters and advances), `DrawList.Panel` (new), `ScreenLayout.Menu.MARKER`, `labelLeft` and `rowsRoom` (new), `GameSession.menuFrame` (new) and what `GameSession.menuArt` and `GamePane.overlay` hold, `InputMapper.padInUse` (new); a new file of names per language, `assets/text/names/en.json`, in the texts format; `format.api.SettingsDef` (two fields in settings format 3, `toggleThrust` and `toggleAbility`, and a constructor without them); and `client-gdx`'s render package (`InterfaceFont`, `InterfaceLayer`, `ScreenPainter`, `GlowStage.over`, `RenderPipeline.render(FrameContext, InterfacePainter)` and `present(x, y, width, height)`, all new). Grows with the part's commits.

## Context

`0099` gives part B the menu and text pass the customer asked for on 2026-12-09, and the font the customer wrote of the same day ("JAg vill också att vi använder en lämplig font för text"). The five requirements of the pass are proposals the customer has not confirmed (origin `Obekräftat`): FX_R16.16 to FX_R16.20. Until now every text was drawn in libGDX's built-in `lsans-15`, scaled up for larger windows and text sizes: blurry when scaled, and without `²`, which the painters wrote as a plain 2.

## Decisions

### The font (FX_R16.17)

**Titillium Web SemiBold**, under the SIL Open Font License 1.1. The builder's choice, open to the customer, who named no font.

**How it was chosen.** Eleven files of eight free families were fetched from Google Fonts' repository on GitHub (`github.com/google/fonts`, folder `ofl/`) and one family from its own (`github.com/sevmeyer/oxanium`): Titillium Web, Oxanium, Share Tech, Exo 2, Chakra Petch, Electrolize, Aldrich and Rajdhani, each with its OFL text. Each was checked for the letters the game's texts use (å, ä, ö, `²`, ×, −, –, …) and for digits of one width in its default figures, which FreeType draws (it applies no OpenType features, so a font's tabular figures behind a feature do not count):

| Font | Missing | Digits of one width |
|---|---|---|
| Titillium Web (Regular, SemiBold) | only the soft hyphen | yes |
| Oxanium (Medium) | none | yes |
| Share Tech | none | yes |
| Exo 2, Chakra Petch, Electrolize, Aldrich | `…` (Electrolize), else none | no |
| Rajdhani | `²` and other raised digits | no |

The four with tabular digits, Titillium Web Regular and SemiBold, Oxanium Medium and Share Tech, were set side by side in style B's colours on its ground, as a menu, a display of four players and a line of the letters, at 16 and 24 pixels, with and without a rough glow (`docs/waves/W9/font-samples/fonts-plain.png` and `fonts-glow.png`, made outside the game with Java's own text drawing; the sizes are the fonts' em, so Titillium Web, whose capitals are tall for its em, stands larger than the others). Titillium Web SemiBold was chosen: open shapes that read at the smallest size, strokes heavy enough to keep their shape under the glow, a slightly square, technical cut that suits B's vector look without the squared letters of Oxanium, which read less easily in the long lines of a briefing or a field's help, and Share Tech, which is narrow and small at the same size. Titillium Web was made at the Accademia di Belle Arti di Urbino.

**It ships with the game:** `assets/fonts/TitilliumWeb-SemiBold.ttf` and its licence `assets/fonts/TitilliumWeb-OFL.txt`, unchanged, both listed in `docs/material.md`. The licence allows the font to be bundled with software and sold with it, as long as the licence travels with it and the font is not sold alone.

**How it is drawn.** libGDX's FreeType extension (`gdx-freetype`, the same version as libGDX, with its native code for Windows, Linux and macOS in `gdx-freetype-platform:natives-desktop`) makes the font from its file at each whole pixel size the interface is drawn at (`InterfaceFont`), so that each size is drawn sharp at one texture pixel per screen pixel, not a small font scaled up. The standard size is 15 pixels (`TextMetrics.SIZE`), the size of the old font, so that lines keep their length; a line is 18 pixels high, as before. The eight sizes used last are kept made.

**What the logic counts is what is drawn.** `TextMetrics` holds each letter's advance: the font's own, unhinted, at 15 pixels, rounded to a whole pixel. The painters place each letter by these advances times the text size (`InterfaceFont.place`), not by the font's own hinted advances at the size drawn, and round each letter to a whole pixel. So a text's width at any size is its width in `TextMetrics` times the size, to within a pixel; the editor's panel, which VisUI lays out by the font's own numbers, gets the font at the standard size with these advances (`InterfaceFont.standard`). Pairs of letters are not kerned. The letters made are those of Latin-1 the font has and fourteen more the texts use or may use: dashes, quotes, the bullet, the ellipsis, the minus, the euro and three signs of comparison (`TextMetrics.LETTERS`); a letter outside them is drawn as the font's mark for a missing letter and counted as wide.

`²` is now drawn as `²`: the stand-in that wrote it as a plain 2 is gone from the painters and the editor.

### The interface through the glow (FX_R16.16)

`0100` drew the menus' art, the menus, the displays and the radar after the chain, outside the glow. Now every part of the interface is drawn into a **clear layer of its own** (`InterfaceLayer`): its text and shapes, the glow's two halos made of the layer's bright parts by the same `GlowStage` with the same values as the world's, and the layer laid over the picture with its halos (`glow-over.frag`; the layer's colours are already times their cover, so it is laid with one and one less the cover). So the interface glows as the world does, but the world's glow is not made twice where a menu lies over it, and the interface is still never lit or bent (FX_R14.03). Each pane's radar, arrows and displays are drawn in the pane's layer, after its chain (`RenderPipeline.render(FrameContext, InterfacePainter)`, then `present(x, y, width, height)`); a menu, its art and its backdrop in a layer the size of the window, with the frame `GameSession.menuFrame` gives (the tuning's glow and the colours for colour vision, no light). The program and the render probe now draw a frame of the game through one painter (`ScreenPainter`), so that the probe's pictures are the game's. The flight lab, a tool for the developer, keeps drawing its text after its chain.

Lines and text drawn in the layer blend their colour by their strength and add their cover to the layer's (`glBlendFuncSeparate`); on the world's opaque targets this changes nothing.

### Text over the world stands on a backdrop (FX_R16.20)

W8's image review found the results drawn straight on the world (N27, N34). Now:

- a menu shown over a match, the pause and the results, has **one panel of the ground's colour round all its text**, from four pixels above the title to a line below the key help's top, padded 8 pixels at the standard size (`Backdrops.menu`, in `GameSession.menuArt`); a menu with nothing under it has none;
- each player's display, and the panel of a test play, has a panel round its lines, padded 4 pixels, drawn first in the pane's interface so that the radar and the arrows lie over it (`Backdrops.under`, in `GamePane.overlay`);
- the panel lays the ground over the world at **0.9** of its strength (`Backdrops.STRENGTH`). Over full white, the dimmest text the interface writes there, the key help at half strength, keeps a contrast of 4.6 to 1, above the 4.5 to 1 that WCAG asks of text; the builder's choice, a little more than the dark glass of the sketch.

A panel is a new shape of `DrawList`, `Panel`: a filled rectangle.

The rows' labels now stand level: the marker of the selected row, `> `, stands at the left edge and every label after its room (`ScreenLayout.Menu.labelLeft`), where the unselected rows were indented by three spaces, two pixels short of the marker in the new font.

### Help lines for the device in use (FX_R16.19)

W8's play test found the menus' help naming only keys (N3 of its protocol). Every help line now has a wording for a gamepad (`help.choose.pad` and so on, in both files), naming the buttons that steer the menus as `InputMapper` has them (`0095`): the stick steps, A chooses, Start goes back. Which is shown follows the device last used: `InputMapper.padInUse` is true from the moment a gamepad's button is pressed or its stick or a trigger moves, and false again at the next key. A game starts with the keys. The keyboard's wording keeps naming the keys that always work in the menus (FX_R02.07: the arrows, Enter, Esc).

Two texts stay the keyboard's whatever the device, since what they ask for is done on the keyboard: the name being typed (`name.help`) and the prompt for a new key (`rebind.prompt`); the gamepad's help of the controls menu says that the new key is chosen on the keyboard. The editor and the flight lab are steered with the keyboard and the mouse and keep their help.

The help lines' wording changed with it, in both languages, to one form: the key, a colon and what it does, the parts set apart by a middle dot (`Upp/ned: välj rad  ·  Enter: välj`), where the Swedish lines read "Upp och ned väljer rad   Enter väljer" and the English "Up/Down: choose   Enter: select", parted by three spaces, which in the new font are only nine pixels.

### Hold or toggle thrust and the ability (FX_R16.10)

Two settings, global like the other accessibility settings, after "Färre blixtar": **Gas** (thrust) and **Förmåga** (ability), each *håll* (hold) or *växla* (toggle).

- **Thrust toggled:** a press of a keyboard player's thrust key turns the engine on at full thrust and the next press turns it off. A gamepad's throttle toggles too: a pull past its dead zone turns it on at full thrust and the next pull turns it off; the throttle's steps are lost while toggled, which is what toggling asks.
- **The ability toggled:** a press turns on an ability that acts while held, which today is only the **brake**, and the next press turns it off. The afterburner, the jump and the shield pulse act once per press whether held or not; toggled, they would act only at every other press, so they keep reaching the ship press by press. Which ability a ship carries the input reads from the world (`ShipStatus.ability`), as an equipment pad may change it.
- What is toggled on is turned off when the screen changes (a pause, the results, a new match), so that no engine runs on into the next.

The builder's reading of FX_R16.10's "val mellan att hålla och växla för gas och förmågor"; whether a choice per player would serve better, when two players at one computer need different things, is for the customer.

**The settings file.** Part A made settings format 3 within W9 (`0100`); the two fields join it, not a version 4: `toggleThrust` and `toggleAbility`, both false in the shipped settings. `SettingsV2ToV3` gives a version 2 file both held, as the game had it, and refuses a version 2 file that names either. A version 3 file written during W9 before these fields, which no released game wrote, would be refused for the missing fields.

### English names for the shipped levels and rule sets (FX_R16.09)

`0059` left the names from the data files in Swedish in both languages, a question for the customer. They now have English names, shown when English is chosen and at once when the language changes: in the setup's level and rules rows and in the line of the best time.

**Where they live: a file of names per language, `assets/text/names/en.json`, in the texts format, keyed by file** (`levels.` and the level file's name with its dashes taken out by a capital, such as `levels.runtPlaneten`; `rules.` and the rule set's id). Why:

- **No level or rule format changes.** A name per language in each level file would change the level format (a version, a migration, a sample) and every shipped level; the names are the interface's words, and the texts already live per language under `assets/text`.
- **Keyed by file, not by name**, so that a level of the player's own named like a shipped one keeps its own name, and a shipped level that is renamed is still found. The keys follow the texts format's rule of dotted names, which a name with å or a space would not.
- **Swedish has no file:** the files' own names are Swedish. A language without a name for something shows the file's own name, as it does for the player's levels.
- The names are kept out of `sv.json` and `en.json`, whose every key the code names whole (`TextKeysTest`): these keys come from the data, not the code.

`GameData.nameKeys` gives each shipped name its key; the game's `Texts` are told them (`Texts.naming`), and `Texts.name` gives a name in the language in force. The English names are the builder's: The Twins, The Cave, The Moon Ring, Round the Planet and so on, and Modern and Classic; whether they read well is for the customer. The missions' names and briefings stay Swedish in both languages: FX_R16.09's open part named the levels and rule sets, and a mission's briefing is a text of its own file; that is open.

### Credits (FX_R16.13)

A row **Eftertexter** (Credits) in the main menu, before Avsluta, opens a screen naming the game; the font, Titillium Web by the Accademia di Belle Arti di Urbino, its licence, the SIL Open Font License 1.1, and where the licence ships (`fonts/TitilliumWeb-OFL.txt`); the libraries the program carries and their licences (libGDX, gdx-freetype, gdx-controllers and VisUI under the Apache License 2.0, LWJGL under a BSD licence, Jackson under the Apache License 2.0); that sound and music are made by code; and FreeType's acknowledgement, which its licence asks for, in its own English words in both languages. Each part is wrapped at whole words to the window (`TextFit.wrap`), with a blank line between parts; its one row, or Esc, goes back.

**The demo behind the main menu**, FX_R16.13's other half (a recorded match played behind it), **is not built**: the time went to the pass over the screens. The main menu keeps part A's line art. FX_R16.13 stays in progress.

### The walk over every screen (FX_R16.18)

`ScreenWalkFitTest` walks the screens a player reaches with the keys, with the shipped texts, in Swedish and English, at the standard text size, 150 % and the largest, 200 %, and measures each in the window the game opens with and in the smallest, 1024 × 640: the main menu, the setup of every mode, the tournament, the settings, a keyboard player's and a gamepad player's controls, the key tester, the profiles, the credits, a duel's displays and its pause, a mission's briefing, displays and results. At the standard size everything fitted already, in both languages, with the new font. At 200 % the rows of the setup and the settings reached the key help, and the campaign beside a mission's rows passed the right edge. What changed, and why:

| Change | Why |
|---|---|
| **The rows scroll** when the window has no room for them all (`ScreenLayout.Menu.rowsRoom`): the rows round the chosen one, with a row above saying how many more stand above, and one below how many below (`menu.rowsAbove`, `menu.rowsBelow`), which cannot be chosen; the window follows the choice | at 200 % in 1024 × 640 the settings' 26 rows and the setup's twenty or so reached past the key help. While the rows scroll, the text under and beside them (a level's description, a mission's campaign) is not shown: there is no room for it |
| **The text beside the rows is left out where its column has under 160 pixels** at the standard size | at 200 % the column starts past the window's edge; at 150 % in 1024 × 640 it would hold a few letters and "...". No test holds this: no screen of the walk fits its rows and has so little room beside them |
| **The rows' labels stand level**, the marker of the chosen row before them | in the new font three spaces are two pixels narrower than the marker |
| **The help lines read "key: what it does"**, parted by a middle dot, in both languages | the Swedish and English forms differed, and three spaces part too little in the new font |
| **The help lines name the gamepad's buttons** once a gamepad is used | FX_R16.19 |
| **A Credits row** before Avsluta | FX_R16.13 |
| **Hold or toggle rows** after Färre blixtar | FX_R16.10 |
| **The shipped levels and rule sets named in English** in English | FX_R16.09 |
| **The editor's panel takes style B's colour roles**: the skin's white is B's white, its blue (what is chosen, links) the solid blue, its red B's red | one set of colour roles (FX_R16.16); its grey shapes are VisUI's own and stay |

Wording read and left as it was: the other titles, rows and lines of the walk read consistently in each language; English texts that are longer than their Swedish fit at every size. Whether the wording reads well to a player is for a person.

Not walked: the editor's window, which VisUI lays out (its panel is held to 400 pixels by `EditorPanelFitTest`, at the standard size, in Swedish); the flight lab's screen; a split screen of four.

## Tests

`InterfaceFontTest` in `client-gdx` reads the font file with FreeType, without a window (FX_R16.17):

- the font and its licence are under `assets/fonts`, and the licence is the OFL naming the font's makers;
- every letter of `TextMetrics.LETTERS` is in the font, and its advance in `TextMetrics` is the font's own unhinted advance at 15 pixels, rounded; a letter the font lacks counts as the font's mark for one;
- the font has å, ä, ö, Å, Ä, Ö, `²`, ×, −, – and …, and its ten digits have one advance;
- every letter stands within its line: no higher than four pixels above the capitals, no lower than a line height below them.

| Fault planted | Caught by |
|---|---|
| `a` one pixel wider | `everyLetterTheLogicCountsWith…` |
| the line 12 pixels high | `everyLetterStandsWithinItsLine…` |
| the missing mark 11 pixels wide (the old font's) | `everyLetterTheLogicCountsWith…` |
| `1` one pixel narrower | `everyLetterTheLogicCountsWith…`, `theFontHasTheSwedishLetters…` |

A line 14 pixels high was planted too and not caught: every letter of the font stands within 14 pixels, so the test does not hold the line to 18; 18 is a choice of spacing, not the font's.

Every other test of the client logic passed with the new numbers unchanged: the new font's letters at 15 pixels are within a pixel or two of the old font's.

`TextBackdropTest` in `client-core` (FX_R16.20) measures each line where the painters place it:

- the pause and the results over a mission's world, in both windows: every line of the title, rows, values, lines, side text and key help lies within a backdrop, of the ground's colour, under which the key help over full white keeps a contrast of at least 4.5 to 1;
- the main menu and the setup, with nothing under them, have no backdrop;
- every line of every display stands on a backdrop, and the backdrops are the pane's first interface shapes;
- the panel of a test play of a shipped mission stands on one.

| Fault planted | Caught by |
|---|---|
| no backdrop under a menu over a match | `thePauseAndTheResults…` |
| a backdrop of 0.7 | `thePauseAndTheResults…`, `everyDisplay…` (contrast 3.1) |
| the menu's backdrop stops at the key help's top | `thePauseAndTheResults…` |
| the displays' backdrops drawn over the radar | `everyDisplay…` |

The first run found the panel of a test play without a backdrop: it is added to the pane after the pane is built (`GameMatch.panes`), and now brings its own. Eight tests of the map (`MapViewTest`, `MapPicture`, `GoalKindsTest` and others through them) held that no radar is drawn over the map by an empty overlay; they now allow the displays' backdrops in it and nothing else.

`HelpLinesTest` in `client-core` (FX_R16.19), in both languages: the main menu starts with the keys' help; after a step of the gamepad's stick the main menu, the setup, the settings and a match's pause (reached and paused with the gamepad alone) name its buttons and no key, the setup naming Start to go back; a key brings back the keys' help. Every help line has a gamepad's wording that names A or Start and neither Enter nor Esc, and a keyboard's that names Enter or Esc and not Start.

| Fault planted | Caught by |
|---|---|
| a gamepad never counts as in use | `onceAGamepadMoves…` |
| a key does not bring back the keys' help | `onceAGamepadMoves…` |
| the pause's gamepad help names Esc | both |

`TextWalkTest` lists the gamepad's help lines among the keys its walk does not reach (`HelpLinesTest` reaches them), and the keyboard's help of the key tester, since its walk holds a gamepad's button there. `LanguageTest`'s two English help lines follow the new wording.

`HoldOrToggleTest` in `client-core` (FX_R16.10, FX_R16.06): held, the engine runs while the key is down and the throttle gives as much as it is pulled; toggled, a press or a pull turns it on and the next off, player by player. Toggled, the brake stays on from one press to the next, and the afterburner reaches the ship at each press and is let go after it; held, the brake is off when let go. The rows "Gas" and "Förmåga" go from *håll* to *växla*, are saved, and the game's controls toggle at once. `AccessibilitySettingsFormatTest` in `format`: a version 2 file gets both held; a version 2 file naming `toggleThrust` is refused; both are read and written back unchanged.

| Fault planted | Caught by |
|---|---|
| toggled thrust ignored on the keyboard | `heldTheEngineRuns…`, `thrustAndTheAbility…` |
| the throttle never toggles | `heldTheEngineRuns…` |
| every ability toggled, the afterburner too | `toggledTheBrakeStaysOn…` |
| the migration gives a version 2 file toggled thrust | `aVersionTwoSettingsFile…` |
| the migration lets a version 2 file name `toggleThrust` | `aVersionTwoSettingsFile…` |

Two plants first seemed caught by the failures of the plant before them: they did not compile under Error Prone, and the old results were read. The planting script now clears the results first and says when a plant does not build; both were planted again in a form that builds, and were caught. `TextWalkTest` lists `value.toggle` among the keys its walk does not reach.

`DataNamesTest` in `client-core` (FX_R16.09): every shipped level and rule set has an English name under its key, and every key is of a shipped level or rule set; there is no file of Swedish names; the setup names the level and the rules in Swedish, and in English, The Twins and Classic, at once after the language changes, and so does the next level chosen.

| Fault planted | Caught by |
|---|---|
| the rules row not named in the language | `theSetupNamesTheLevel…` |
| Grottan without an English name | both |
| the game's texts not told the keys | `theSetupNamesTheLevel…` |

`CreditsTest` in `client-core` (FX_R16.13, FX_R16.17): in both languages the main menu's row before the way out opens the credits, which name Fysix 2, Titillium Web, the SIL Open Font License 1.1, the licence's file, libGDX, LWJGL and The FreeType Project; Esc and the row go back. In the smallest window, at the standard and the largest text size, the credits fit (`ScreenFit`) and no line is cut; at the standard size every line is in view.

| Fault planted | Caught by |
|---|---|
| the English credits do not name the font's licence | `theCreditsNameTheGame…` |
| the credits' parts cut to the window, not wrapped | `theCreditsAreWrapped…` |

The first credits called Fysix 2 "ett spel om flygning"; `ArchitectureTest`'s rule on Swedish words in the code takes its words from `sv.json`, and then found "flygning-", a file name's start in `FlightFiles`. The credits now say "ett rymdspel". The tests that list the main menu's rows (`GameSessionTest`, `LanguageTest`) have the new row.

`ScreenWalkFitTest` in `client-core` (FX_R16.18): the walk above, in two languages, three text sizes and two windows: no fault. `TextSizeTest` (FX_R16.15, FX_R16.06): the row Textstorlek goes from 100 % to 200 %; the size is in force at once and saved; the menu and display layouts grow with it; in 1024 × 640 fewer rows have room, the chosen row stays in view between a row of those above and one of those below, and every row is reached by moving down.

| Fault planted | Caught by |
|---|---|
| rows never scrolled | `everyScreenFits…` (630 faults) |
| the English key help of the setup made longer | `everyScreenFits…` (26 faults) |
| the scrolled rows always from the first | `theTextSizeIsChosen…` |
| the side text kept with no room | not caught: see the table of changes |

`TextWalkTest` lists `menu.rowsAbove` and `menu.rowsBelow` among the keys its walk, at the standard size, does not reach.

## Images

Every reference image moves: the font, the glow on the interface and the backdrops. This branch installs none; the render tests that compare with references fail until the image review approves new ones and a `golden` commit installs them, as part A's do. The probe's pictures of this branch were rendered on 2026-12-10 (the builder's scratch folder `w9b-render`, 68 pictures) and looked at by the builder: the menus, the setup, the pause and results over the world, split screens and the editor show the new font sharp, with `²`, glowing; the backdrops show as a darker panel under the results. FreeType's `Pixmap already disposed!` appears in the probe's output, from libGDX's own disposal of a generated font; it names no error and changes no picture.

## Statuses

| Requirement | Status | Why |
|---|---|---|
| FX_R16.16 | pågår, human check | the menus, displays, results and radar are drawn through the glow and in one set of colour roles and type sizes; the editor's panel takes the colours and the font but keeps VisUI's grey shapes and is not drawn through the glow; how it looks is a person's |
| FX_R16.17 | pågår, human check | the font, its licence in the game and the credits, `²` and digits of one width are tested; sharp at every size is seen in the pictures, not tested |
| FX_R16.18 | pågår, human check | every screen walked fits at 1024 × 640 in both languages and at every text size; whether the wording reads well is a person's |
| FX_R16.19 | klar | `HelpLinesTest` shows the whole requirement |
| FX_R16.20 | pågår, human check | the backdrops and their contrast over white are tested; readability in play is a person's; the flight lab's text has none |
| FX_R16.06 | pågår | the language and text size act at once (`LanguageTest`, `TextSizeTest`) and hold or toggle is a setting; the requirement's other parts are not this part's |
| FX_R16.09 | pågår | the shipped levels and rule sets have English names; the missions' names and briefings are Swedish in both languages, and the customer has not read the English |
| FX_R16.10 | pågår | hold or toggle is built and tested; part A's colour vision and fewer flashes wait for a person |
| FX_R16.13 | pågår | the credits are built and tested; the demo behind the main menu is not built |
| FX_R16.15 | pågår | the text size acts on the menus and displays at once; the editor's panel and the flight lab keep the standard size (W5's N18) |

FX_R16.16 to FX_R16.20 stay proposals the customer has not confirmed, whatever their status (`0099`).

## What only a person can judge

Listed for the gate in `docs/waves/W9/grindrapport.md`: whether Titillium Web suits the game and reads at every size; whether the text reads through the glow or the halo tires the eye; whether the backdrops keep the text readable in play and look right; whether the Swedish and English wording, the new help lines and the English names read well; whether 200 % is usable in a small window. The builder cannot see the game in motion or judge its feel.

## Open

- The demo behind the main menu (FX_R16.13).
- The editor's panel through the glow and in B's shapes; the editor and the flight lab at the player's text size.
- The flight lab's text over its world without a backdrop.
- The missions' names and briefings in English.
- Hold or toggle per player rather than for all.

## Addendum 2026-12-10: after the architecture review

`arkitekturvakt` reviewed part B before its merge (`scratchpad/w9-reports/arkitektur-del-b.md`, not kept in the repository): two obstacles, eight defects, nine notes. `w9` (part A after its reviews, `27a76d74`) was merged into `w9-b` first; its conflicts in `SettingsDef`, `SettingsStore`, `granssnitt.md` and `matris.md` were resolved by keeping both sides. What changed, finding by finding:

- **O1, the screen that says the game cannot start crashed.** `GameSession.menuFrame` built the glow from the tuning values on every frame, and that screen has none. The glow is now made once when the game opens, and is `Glow.NONE` without data. `GameSessionTest.theScreenThatSaysTheGameCannotStartIsPaintedWithBrokenDataOrTextsAndAGamepad` opens the game with a missing level and with a broken English text file and makes every query the painter makes each frame (`settings`, `colours`, `matchVisible`, `panes`, `menu`, `menuArt`, `menuFrame`), before and after a gamepad is used (FX_R19.05, FX_R07.10). With the review's code planted back, nine tests of `GameSessionTest` fail. This also answers note N5: the tuning is no longer read again on every frame.
- **O2, toggled thrust and the toggled brake never reached the ship.** `clearPresses`, which the game calls before every step of a match, also turned the toggles off. That is now `InputMapper.releaseToggles`, called only when the screen changes (`GameFlow.go`). `clearPresses` does what its Javadoc says again, and nothing more. `InputMapper` was frozen at the W3 gate (`0034`); `releaseToggles` and the constructor below are additions to it. `HoldOrToggleTest` now plays a duel: with thrust toggled, the engine runs after the key is let go and the ship speeds up by more than 20 e/s in a second, and the next press stops it; with the brake toggled, the brake stays on and the next press turns it off. Both fail with the fault planted back.
- **D2, which device steers the menus was lost** whenever the game made a new `InputMapper`: when leaving a match, when the controls changed, and when leaving the settings. A new constructor, `InputMapper(SettingsDef, boolean padInUse)`, carries it over, and `GameFlow` uses it at every replacement. `HelpLinesTest.theGamepadsHelpStaysWhenTheSettingsOrAMatchAreLeftWithTheGamepad` fails without it.
- **D3, the game's own words lacked the gamepad's help of the failure screen.** `Texts.BUILT_IN` has `help.failed.pad`, "A: avsluta"; `SwedishLiterals` exempts it as it does the others. The test of O1 fails without it.
- **N4, the brake.** The brake is the one ability that acts while held, and it is named as such in `InputMapper.actsWhileHeld`. The simulation tells no ability's kind, so the input repeats what `Abilities` does. A ship whose ability acts once per press now keeps nothing toggled: a ship that takes the brake at an equipment pad starts with it off.
- **D1, the interface's glow and part A's rule.** Part A's addendum made the world's glow add a halo in proportion to the room a point has below its own full strength, (1 − brightest)², scaled back to full (`Glow.add`). The interface layer's shader still added halos and cut each channel at full, so yellow text with its halo went towards white. `glow-over.frag` now computes `Glow.layer`: the layer's colour, times its cover, with the halo added by `Glow.add`'s rule on the layer's own colour, and the cover kept. Where the layer is clear, only the halo is laid over the picture. There it adds as light does, by the layer's room, because the shader that lays the layer cannot see the picture under it. That is a limit: a halo of the interface over a bright part of the world is not held back by the world's room. `InterfaceGlowTest` (client-core) holds the rule. `GlowAndLightRenderTest.theInterfacesLayerGlowsByTheWorldsRule…` (render) draws a filled yellow disc in the layer with the shipped glow (`interface-glow.png`), checks that its middle is B's yellow within three levels, and checks that a halo lies on the ground just outside. With the old combine planted back, its green channel was 255 against 219.
- **D4, the English names were looked up by the name shown.** A level of the player's own named "Grottan" was shown in English as "The Cave", though this note said otherwise. The setup now looks up a name only for a shipped level, whose rows come before the player's own (`DuelSetup`'s `ownFrom`). The lookup goes from the shipped level's name to its file's key, and `DataNamesTest.everyShippedLevelHasANameOfItsOwn…` holds the shipped levels' names apart, so that the name leads to one file. `DataNamesTest.aLevelOfThePlayersOwnNamedLikeAShippedOneKeepsItsOwnNameInEnglish` shows "Grottan (yours)" beside "The Cave". With the review's code planted back, it fails.
- **D7, the backdrop's strength is a tuning value**, `backdrop.strength`, 0.9, in tuning format 9, beside part A's values: `TuningV8ToV9` gives it to a version 8 file, the shipped `tuning.json` has it, `ClientTuning` holds it to 0 to 1, and `LookTuningFormatTest` checks it. `TextBackdropTest` holds each panel to the shipped file's value, and its contrast check stops a value that would leave the help unreadable: 0.7 in the shipped file gives 3.1 to 1 and fails.
- **D5, the module and interface documents.**
  - `docs/arkitektur/moduler.md` now gives `client-gdx` its FreeType library and its new classes, `desktop` its painter and FreeType's native code, and `client-core` its new duties.
  - `granssnitt.md`'s row for `TextsDef` names the file of names and its keys.
  - The drawing chain's flow line ends in `present(x, y, w, h)` and the interface's layer.
- **D6, frozen interfaces.**
  - `DrawList` was frozen at the W3 gate (`0034`), where a new shape is a change, not an addition: the shapes are a sealed type that every painter must draw. `DrawList.Panel` is such a change to a frozen interface. `DrawListPainter` draws it, and the tests that go through every shape (`StyleTest`, `CameraAndSceneTest`) name it.
  - `InputMapper` too was frozen (`0034`, `0098`). `padInUse`, `releaseToggles` and the constructor with the device in use are additions. The change to what `clearPresses` did, made in part B and found by O2, is undone.
- **D8, the "Pixmap already disposed!" message was ours.** The earlier text above put it down to libGDX's own disposal of a generated font, and that was wrong. `EditorSkin` gave one font two names. The skin frees each resource it holds, so the font's page, and with it its pixmap, was freed twice. Each name now has a font of its own. The probe's output no longer shows the message (see the images below).
- **N1, the package.**
  - The jars that carry every system's native code (`-natives-desktop`: libGDX's and its FreeType extension's) are copied into the package with only this system's libraries (`nativesForThisSystem` in `desktop/build.gradle.kts`), as the task's comment intends. On this Mac the package's two such jars hold only `.dylib` files.
  - The font's licence travels beside the program, in its own files (`--app-content`): on macOS at `Fysix2.app/Contents/fonts/TitilliumWeb-OFL.txt`, where the credits point. `packageCheck` fails if it is missing.
  - `packageCheck` passed after the change: the main menu was drawn 4.25 s after the program's start, within FX_R19.04's 5 s, with nothing logged as an error.
  - Not checked: Windows and Linux, and whether `runtimeModules` still matches what `jdeps` finds.
- **N3, the least room beside the rows** stays in `GameFlow` as `SIDE_LEAST`, beside the logic that uses it; no test holds it, as said above.
- **N6, stale Javadoc.** `OverlayPainter`'s class comment, and `ScreenLayout`'s "the font's own size", now named "the standard size", are corrected.
- **N7, only `assets/fonts` is an input of `client-gdx`'s tests**, so that a change to the game's data does not run them again.
- **N2, the credits' list of libraries and licences**, which may lack what the package carries through LWJGL, gdx-controllers and the Java runtime, is left to the human check (`docs/waves/W9/grindrapport.md`). Whether the list is complete enough is a licensing question for a person.
- **Images after the review.** The probe was run again after these fixes, on the branch with `w9` merged: 73 pictures, among them the new `interface-glow.png`. It printed "Pixmap already disposed!" none of the 14 times it did before. The builder looked at the results over the world: the white text keeps its shape through the glow, and yellow keeps its yellow. As before, the branch installs no reference image.

## Addendum 2026-12-10: after the requirements audit

`kravrevisor` audited part B (`scratchpad/w9-reports/krav-del-b.md`, not kept in the repository). What changed, and what this note said that was more than was shown:

- **FX_R16.19.** `HelpLinesTest.everyMenuReachedWithTheGamepadAloneNamesItsButtons` reaches with the gamepad alone, after a step of its stick, the following menus, and each names the gamepad's buttons: a keyboard player's controls, the key tester, the profiles, the ranking, the credits, the tournament's setup, a mission's briefing and its results. The audit's three plants (controls, results and briefing always with the keys' help) are now caught. The name being typed and the prompt for a new key keep the keys' wording by design, as said above. A profile's page and the tournament's table are not reached; they choose their help line as every other menu does. FX_R16.19 stays `klar`, as built and proposed; the customer has not confirmed it.
- **FX_R02.07.** `HelpLinesTest.everyHelpLineNamesOnlyTheKeysAndButtonsThatActInTheMenus` holds each part "key: what it does" of every help line, in both languages, to the keys that act in every menu (the arrows, Enter, Esc), and each gamepad line to the stick, A and Start. "Tab: välj" in Swedish is caught.
- **FX_R16.20.** `TextBackdropTest` measures the pause, the results and the displays at 100, 150 and 200 % text size. The backdrops laid at size 1.0, whatever the player chose (the audit's two plants), are caught.
- **FX_R16.09.** The best time's line names the rule set in English: `BestTimesTest`'s English case tells the texts the shipped keys and expects "Classic". Before, it expected "Klassisk", as this note's claim went untested. `README.md`'s W5 row no longer says that the names are Swedish.
- **FX_R16.10.** `HoldOrToggleTest.aToggledEngineIsTurnedOffWhenTheScreenChanges…`: thrust toggled on, the match paused and resumed, and the engine is off. Removing the release from `GameFlow.go` is caught.
- **FX_R19.05.** `GameSessionTest.aBrokenFileOfEnglishNamesIsNamedOnTheScreenThatSaysTheGameCannotStart`: a broken `text/names/en.json` names the file on that screen, and every query the painter makes still answers.
- **FX_R16.18, a correction.** This note said: "At the standard size everything fitted already, in both languages, with the new font". Its statuses table said: "every screen walked fits at 1024 × 640 in both languages and at every text size". Both say more than was shown. `ScreenFit` counts only text that passes an edge or reaches the key help. It does not count text the logic cut with "..." or left out behind "(n rader till får inte plats)". The audit, counting those as well, found the following, and they are open:
  - at the standard size in 1024 × 640, in both languages, the setup of the five team modes shows only the first line of the level's description;
  - at 200 %, a mission's results cut the statistics table and leave lines out;
  - at 200 %, the credits leave out the last lines, FreeType's acknowledgement among them, and `CreditsTest`'s check passed without seeing it;
  - at 200 %, a line of the key tester is cut.

  Screens the walk does not reach: the editor, the flight lab, a split screen of four, a duel's results, the race and team displays, the map, the tournament's table and match, a profile's page, the name being typed, the prompt for a new key, and the failure screen. FX_R16.18 stays `pågår`.
- **FX_R16.15.** The displays are drawn at the chosen text size by `ScreenPainter`, which reads it from the settings. No fast test holds the painter to it; the displays' backdrops at 150 and 200 % hold the layout the logic gives.

## Addendum 2026-12-11: nothing left out where the player cannot reach it (D2)

(Since `0128` the tables of the results, the tournament and the ranking are drawn in columns. They are still split into parts that fit, now by `Table.parts`, and a table read on through or scrolled among the rows keeps its heading on top.)

The requirements audit's D2 found that `ScreenFit` counted text the logic cut with "..." or left out behind "(n rader till får inte plats)" as fitting. What changed:

- **The check.** `ScreenFit` now names every line, row and value that ends in "...". The walk (`ScreenWalkFitTest`) also names a display's line that is cut (`ScreenFit.cuts`). With the check alone, the walk found 26 faults on this branch: the five team modes' setups at the standard size in 1024 × 640 (one line of the level's description shown), the key tester's last line cut at 200 %, the credits at 200 % (3 and 8 lines left out, FreeType's acknowledgement among them), and a mission's results at 200 % (the statistics table cut, 4 and 6 lines left out). All in both languages.
- **Lines are wrapped, not cut.** A line under the rows wider than the window is wrapped at its words. That fixes the key tester's line, and the notices under the main menu now stand whole.
- **Text the window has no room for is read on to.** The line "(n rader till får inte plats)" (`menu.more`) is gone. In its place:
  - when there is room under the rows for three lines or more, the lines scroll: a line says how many stand above (`menu.above`), and one how many below (`menu.below`, new: "(n rader nedanför)", "(n lines below)"). Down on the last row reads on a line at a time. Up reads back before it moves the choice. Down at the end goes to the first row again. A message under the setup stays in view under them;
  - the briefing's board shows its latest lines as it types them, as before, and Up on its row reads back to the first;
  - when the rows themselves have no room, as before they scroll round the chosen one. The text under and beside them now follows the rows in the same list, wrapped to its width, and Down on the last row reads on to it. Before, it was left out: the level's description, the setup's message and a mission's campaign at 200 %. A mission's campaign is listed whole there, whatever room there was beside the rows.
  - The keys are the menus' own (Up and Down, the stick), so the help lines are unchanged. Where the text was read to is forgotten when the screen changes.
- **The level's description beside the setup's rows.** Where it has no room under the rows, and room whole beside them, it stands beside them, in the column the campaign uses for a mission. That is the five team modes' setups at the standard size in 1024 × 640. Where it has room under the rows, it stays there.
- **The results' table is split** into tables of the columns that fit the window, one under the other, each with the players' names. At 200 % that is two or three tables.
- **The walk reads on.** For each screen and window where the menu says lines or rows stand below (or above, on the briefing's board), the walk presses Down (or Up) until none do. It measures each step, and fails if any line or row is not reached a press at a time. It then reads back. At 150 % and 200 %, it reads through the setups, the settings, the credits and a mission's results.
- **The credits** (`CreditsTest.everyLineOfTheCreditsIsReached…`): in both languages, both windows and at 100, 150 and 200 %, reading on with Down reaches every part of the credits whole, FreeType's acknowledgement among them. The old test checked the last line only at the standard size.
- **What is still cut by design.** A name of the player's own far longer than the column beside the setup's rows is cut there (`SetupFitTest`'s long campaign); so is an event's name in the test play's panel (`ListsFitTest`). Those tests say so. The walk holds the game's own texts to no cut.
- **FX_R16.19.** `HelpLinesTest.aProfilesPageAndTheTournamentsTableReachedWithTheGamepadAlone…` reaches a profile's page and the tournament's table with the gamepad alone, and each names its buttons. With the table's help planted back to the keys' wording, it fails. Two screens keep the keys' wording by design: the name being typed (`name.help`), which is typed on the keyboard, and the prompt for a new key (`rebind.prompt`), which waits for a key on the keyboard. FX_R16.19 stays `klar`, as built and proposed; the customer has not confirmed it.
- **FX_R16.18 stays `pågår`.** The walk now shows that the screens it reaches fit, and that what does not fit is reached, in both languages, at every text size. Screens it does not reach are listed in the addendum above. Whether reading on a line at a time at 200 % is usable, and whether the description beside the team modes' rows reads well, is for a person. The builder cannot judge it.

## Addendum 2026-12-11: after the merge with the rest of W9

`w9` (parts F, D, A, C1, E and C2, `a68f8c85`) was merged into `w9-b`. Where the parts met:

- **Settings format 3** holds every part's fields, each one line of `SettingsV2ToV3`'s table with what a version 2 file gets: `colourVision` and `fewerFlashes` (part A), `ghost` (E), `grid` (C2), then `toggleThrust` and `toggleAbility` (B, both held). `SettingsDef` has one constructor without W9's later fields, which gives each its default. The settings menu runs: Färre blixtar (16), Gas (17), Förmåga (18), Skugga i lopp (19), Bakgrundsnät (20), then the players' controls from 21.
- **The settings no longer fit 1024 × 640 at the standard size.** They have 28 rows, and that window holds 27. They scroll there, as at larger sizes, and the walk reads through them. `TextSizeTest` now holds that all 28 fit the window the game opens with. Whether one row of scrolling in the smallest window is acceptable is for a person.
- **Tuning format 9** ends with part B's `backdrop.strength` (0.9), after C1's, E's and C2's values. `ClientTuning` holds it to 0 to 1, and its values with a ceiling are now 15.
- **Novan**, part C1's level for Flykten, is "The Nova" in English (`assets/text/names/en.json`).
- **The walk** now also reaches, in both languages and at every size, a profile's page with the looks it wears (part E), a tournament's setup and its table, and Flykten (part C1): its setup with every mission open, its briefing, its displays after the star has exploded, and its results after the wave. The settings' rows of the ghost and the grid are walked with the rest. Everything fitted, or was read on to; nothing needed changing. The editor, with part E's decor and block tools, is not walked: VisUI lays it out.

## Addendum 2026-12-11: a display's backdrop fades over what is in play (the gate's image review, D1)

The W9 gate's image review refused `game-mission-together.png`: in a split screen, player 2's ship stood inside player 1's display, and the display's backdrop laid the ground over it at 0.9, so that a ship in play was hidden by the interface, with no arrow to make up for it. The radar already fades while a ship is under it (`Radar.FADED`).

- **A display's backdrop now fades in the same way.** `Backdrops.under` takes what is in play in the pane: each ship not destroyed and each shot, as a circle on the pane (`Backdrops.inPlay`, through the camera the pane's picture is drawn with). A backdrop that any of them reaches into is laid at `backdrop.strength` × `Radar.FADED` (0.9 × 0.25), so about three quarters of the ship's light comes through. The others keep their strength. The decision is made in `client-core`; nothing in `client-gdx` changed.
- **The panel of a test play** fades in the same way: `GameView` keeps what each pane of its last `panes` showed, and `GameMatch` passes pane 0's to the panel it adds.
- **Not faded:** the display's text, which is thin enough for the ship to show between its letters; the backdrop of a menu over a stopped match (the pause, the results), where nothing is in play; the displays over the map (FX_R16.08), whose ships are drawn as the map's marks; and a team mode's objects, which the shared camera keeps clear of the interface (`0089`). While a backdrop is faded, the text over it reads less well over a bright world. That is the trade this makes: the ship before the text, for as long as the ship is there.
- **Test:** `GameViewTest.aShipUnderAnotherPlayersDisplayShowsThroughItsFadedBackdrop` (FX_R16.20) places player 2 under player 1's display in a split screen and asks that at least half of the ship's light comes through, and that player 2's display, with nothing under it, keeps the tuning's strength. It failed before the change (the backdrop laid 0.9).
- **Images:** of the probe images, only `game-mission-together.png` moved; it returns to the image review. Every other image is byte-equal to the gate's render.
- **Requirement:** the test is marked FX_R16.20 only. FX_R14.17 speaks of effects, and a backdrop is interface; the review's D1 rested on the requirement's intent, not its words.
