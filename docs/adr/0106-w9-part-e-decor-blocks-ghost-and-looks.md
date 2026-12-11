# 0106 W9 part E: decor, building blocks, the ghost and looks

**Status:** in force since part E was merged into `w9` (`01274ad9`); written in steps with the part's commits, each later step a dated addendum below, and changed by the addenda at the end, of 2026-12-10 and 2026-12-11. 2026-12-10, wave W9, part E (`0099`). Written in English at the customer's request. This first step changes `format.api` (level format 9 gets `decor`, a new record `DecorDef`), `editorcore.api` (`ObjectKind.DECOR`, `Edit.AddDecor`) and `clientcore.api` (`EditorSession.Tool.DECOR_BACK` and `DECOR_FRONT`), additions as `0034` counts them.

## Context

`0099` gives part E decor in layers in the level and the editor, building blocks in the editor, the ghost of the best lap, looks to unlock, and split screens that join:

- **FX_R07.03.18** (Bör): "Föremålet dekor ska finnas: bakgrund och förgrund utan fysik. Egenskaper: lager, parallax."
- **FX_R07.11** (Bör): "Dekor i bakgrund och förgrund ska kunna läggas i lager som rör sig olika fort mot kameran."
- **FX_R11.18** (Bör): "Dekor ska kunna läggas i lager bakom och framför spelplanet."
- **FX_R11.13** (Bör): "Ett urval ska kunna sparas som byggblock och återanvändas i andra banor."
- **FX_R09.06** (Bör): "I Lopp ska en skugga av det egna bästa varvet kunna visas."
- **FX_R13.12** (Bör): "Utseenden som inte påverkar spelet (skeppsform, motorflammans färg, explosionsstil) ska kunna låsas upp av stjärnor och flygkonst."
- **FX_R08.17** (Kan): "Rutorna i en delad bild ska kunna gå ihop till en gemensam bild när spelarna närmar sig varandra."

Part E draws in style B (`0100`) and adds its level field to level format 9, W9's one version (`0101`). Parts B and C are built at the same time on their own branches.

This first step is the decor, in the level, in the game and in the editor.

## Decisions: decor

### In the level (level format 9)

`LevelDef.decor` is a list of `DecorDef(id, layer, parallax, points, closed, colour, strength)`:

| Field | Meaning | The format takes |
|---|---|---|
| `id` | the decor's name | unique among all the level's objects, as every object's name |
| `layer` | `back`, behind the play field, or `front`, in front of it (`DecorDef.LAYERS`) | one of the two |
| `parallax` | how much slower behind, or faster in front, than the play field the decor moves against the camera | at least 0, less than 1 |
| `points` | the line's points in e | at least two |
| `closed` | whether the line goes on from the last point to the first | |
| `colour` | `white` or `solid` (`DecorDef.COLOURS`) | one of the two |
| `strength` | how strongly it is drawn | above 0, at most 0.4 (`DecorDef.MOST_STRENGTH`) |

FX_R07.03.18 names two properties, *lager* and *parallax*. The builder reads them as two fields: the side of the play field (`layer`), and the speed against the camera (`parallax`). With both, a level has as many layers as it has speeds, on each side: FX_R07.11's "lager som rör sig olika fort". `DecorDef.speed()` is the speed as a share of the field's: `1 − parallax` behind, `1 + parallax` in front. Keeping `parallax` below 1 on both sides means a decor that is moved from one side to the other in the editor stays a decor the format takes.

The points are where the decor stands when the camera looks at the middle of the field. That is where the editor shows it. With the camera moved from the middle, the game carries the decor along by `1 − speed` of the move: a nebula at speed 0.4 is carried 0.6 of the move, so it seems to drift at 0.4 of the field's speed, far behind; a girder at 1.3 is carried back 0.3 and passes faster than the field, close in front. Every layer is drawn at the field's zoom: this is the parallax of a side-scroller, not a camera in depth. Whether a level's decor looks deep enough at the zooms the game uses only a person can judge.

`LevelV8ToV9`'s table gets one line: `decor`, empty for a level of version 8. A version 8 file that holds `decor` is refused. The 17 shipped levels of version 9, the v9 sample (`format/src/test/resources/levels/v9/minimal.json`) and the editor's defaults all get the field, empty in the levels and the sample. `LevelDef` keeps its constructor of version 9 before decor (39 arguments), which gives none, and its constructor of version 8 gives none too.

### Never in the simulation

Decor has no physics. The simulation is given the whole `LevelDef` and never reads `decor`; nothing collides with it, nothing is pulled by it, and it is in no state sum. A test flies a ship up through a level's decor and compares the world's state sum step by step with the same level without decor (`DecorTest`).

### Drawn in style B, and never taken for something solid

FX_R14.19 asks for line art against a dark ground in at most eight colours, and for players and teams to be told apart by colour and shape. Decor must not be taken for a wall, a ship or a warning. The builder's choices:

- **Two colours only:** the white of the stars and of what is shared, and the blue of what is solid. No player's colour, not the computer's red: decor is never taken for a ship, a shot or a danger.
- **Never strong:** at most 0.4 of its colour, where a wall's and a planet's outline is drawn at 1. So decor in the solid blue is at most 0.4 of a wall's line, and glows less (the glow grows from what is bright). The editor's defaults draw new decor in white at 0.25.
- **Never filled:** decor is lines, open or closed; a closed line is an outline with nothing inside. A wall is a filled closed outline at full strength, a planet a filled circle at full strength.
- **The colour-vision setting** moves neither white nor the solid blue (`0100`), so decor looks the same in every choice.

Lights fall on decor as on everything in the world (`0100`): a light can at most double a channel and never washes a colour to white, so decor stays under a wall's strength under a light.

### Drawn where, in the game

`DecorMarks` in `client-core` draws decor as lines. `GameScene` draws the decor behind the field over the stars and under everything of the field (bodies, walls, the level's marks, paths, exhaust, shots and ships), through `SceneBuilder.addWorld`'s new step between the stars and the bodies; and the decor in front of the field last, over the ships. Of each side the slowest layer is drawn first: behind, the farthest under the nearer; in front, the nearest to the eye last. Decor in front is drawn over the ships, as the requirement asks. Faint lines hide little, but whether a level's front decor ever hides a ship too much only a person can judge in play; the editor's defaults give front decor 0.25 too.

The flight lab and the map (FX_R16.08) do not draw decor: the lab is a place for measuring flight, and the map shows what matters for play.

### In the editor (FX_R11.18)

- **Two tools,** *Dekor bakom* (key 8) and *Dekor framför* (key 9), draw decor point by point as the path tool does: Enter ends it open, a click on its first point closes it, Esc cancels; one point is too few. They make `Edit.AddDecor(layer, points, closed)`, whose name, parallax, colour and strength are the defaults'; with a mirror on, its images are drawn too.
- **The usual forms:** a decor is an object of the level (`ObjectKind.DECOR`), chosen by clicking its line, listed, moved, turned, scaled, copied and removed as any object; its points are added, moved and removed as a path's; its fields are rows of the property panel made from the schema, with the layer and colour among the format's words (*bakom*, *framför*; *vit*, *fast blå*). Every change is a step of the editor's undo.
- **The check:** a decor the format refuses (a strength above 0.4, a layer it lacks) keeps the level from being saved and is listed by the check, naming it: `decor[dekor-1].strength: …`.
- **On the canvas** decor is drawn where it stands with the camera at the field's middle, in its colour and strength: behind under everything of the field, in front over everything, so that what is behind and what is in front can be seen.
- **Moving, turning and scaling** move its points; its parallax, colour, strength, layer and whether it is closed are kept (`TransformTest`'s table).

## Tests

- `DecorFormatTest` (`format`): decor behind and in front written and read back; none in the sample by default; a version 8 level has none, and one naming decor is refused; each wrong value refused and named (a layer, a parallax of 1 or below 0, a colour of a player, a strength of 0 or above 0.4, one point, a name used twice, a name a wall has); the bounds and the two colours.
- `DecorTest` (`client-core`): each layer moves against the camera at its own speed, behind slower and in front faster; the farthest of each side is drawn first; in a pane the decor behind lies under the ship and the decor in front over it, never as strong as a wall; the simulation's state sum is the same, step by step, with and without decor while a ship flies through it.
- `DecorEditingTest` (`editor-core`): decor drawn behind and in front, its fields set by path, its points edited, saved and read back, undone to the empty level; the schema offers the format's layers and colours and describes every field; mirrored and scaled as its points; a decor the format refuses listed by the check, and a layer it lacks refused.
- `EditorDecorTest` (`client-core`): the two tools by their keys, drawn with the mouse, too short at first, closed and open; the layer's and colour's words in the panel; on the canvas behind under a wall and in front over it; undone.
- `MusicFormatTest`, `PathsAndGroupsTest`, `ExtremeNumbersTest`, `TransformTest` and `TextWalkTest` follow the new field and kind, each for the reason in its change.

Faults planted, each caught by the test named:

| Fault | Caught by |
|---|---|
| decor carried the wrong way with the camera (`speed − 1`) | `eachLayerMoves…`, `layersOfTheSameSide…` |
| the slowest layer of a side drawn last | `layersOfTheSameSide…` |
| the decor in front drawn as the decor behind | `inAPaneTheBackLayerLiesUnder…` |
| `LevelV8ToV9` without its line for `decor` | `aLevelOfVersionEightHasNoDecor…`, and every test that reads an older level |
| the format taking decor at full strength | `decorOutsideWhatTheFormatTakes…`, `decorTheFormatRefusesIsListedByTheCheck…` |
| `Edit.AddDecor` ignoring the layer asked for | `decorIsDrawnBehindOrInFront…` (`editor-core`), `decorIsDrawnBehindAndInFront…` (`client-core`) |

## Statuses after this step

FX_R07.03.18, FX_R07.11 and FX_R11.18 stay `pågår`: what the tests show is the decor's format, its layers and speeds, its order and strength, the simulation never seeing it, and the editor's tools, forms, undo and check. No shipped level has decor yet, and whether decor reads as depth, and is never taken for something solid, in a real level at play zoom is for W9's play test and image review (`manuell: docs/waves/W9/grindrapport.md`).

## Addendum, 2026-12-10: split screens that join, and the ghost of the best lap

This step changes `format.api` (records format 2, `RecordsDef.Sample`; settings format 4, `SettingsDef.ghost`) and the tuning file within tuning format 9 (three client values, three lines of `TuningV8ToV9`'s table).

### Split screens that join (FX_R08.17)

Since W3 the game has one shared camera while the players fit in its largest view and one pane each when they do not (FX_R08.12); the panes joined again when the shared view came below 0.8 of the largest view, a constant in `GameView`. That is FX_R08.17's behaviour already, for any number of players: all panes join into one when all players are close. What was missing is the requirement's own proof and the rule that values live in data.

- **Two thresholds, apart.** The panes join when the shared view comes below `camera.joinShare` of the largest view, and split again only when it goes beyond the largest view. Between the two the screen stays as it was. The shared view also moves smoothly toward what the ships ask (`AutoZoom.approach`), so it cannot cross both thresholds in one frame. Players hovering at one distance therefore do not make the picture jump between one pane and two.
- **The value in data:** `camera.joinShare` = 0.8, a client value in `assets/data/tuning.json`; the check refuses 0 and 1 or more, which would leave no room between the thresholds. `GameView.splitAfter` is the rule, in `client-core`.
- **What it does not do:** with *Delad skärm från början* on, the screen stays split (FX_R08.12's "fast delad skärm"). Three or four players' panes join all at once, not two of them into one pane while the others stay apart: the builder reads "gå ihop till en gemensam bild" as all into one. The switch between one pane and two is a cut, not an animation; whether it feels abrupt only a person can judge.

### The ghost of the best lap (FX_R09.06)

- **What a lap is.** A race in Lopp is one run through every gate (`RaceStatus`); the "lap" is that run, from the race's first step to the step its ship finishes.
- **Kept as it is flown.** `Ghost` in `client-core` keeps each racing ship's place and heading at its first step, every `ghost.sampleSeconds` (0.1 s) of race time after, and at the step it finishes, as `RecordsDef.Sample(t, x, y, heading)`, read from the `WorldView` the picture already has. Race time is the simulation's step times its length, so the moments are the same at any frame rate.
- **Stored with the best time.** When a race gives a new best time, the lap of the fastest player who is a person is kept with it in `rekord.json`, per level, mode and rule set as the best times are (`0057`). That is **records format 2**: `RecordsDef.Entry.ghost`; `RecordsV1ToV2` gives a version 1 best time no ghost and refuses a version 1 file naming one; `format/src/test/resources/records/v1/rekord.json` is the version 1 sample (W5's) and `records/v2/rekord.json` a version 2 one. A ghost whose moments go back in time is refused naming the moment, so that the game sets the file aside (FX_R19.10). A bot's time keeps nothing, as before. A lap of 60 s is about 600 moments, some 60 kB of text.
- **"The player's own."** The records belong to the computer's player directory, not to a profile, so the ghost is of the best time set on this computer under those rules, by whichever person set it. Profiles could have their own later; the builder did not add that.
- **A setting shows it:** *Skugga i lopp* (on by default) in the settings menu, after *Färre blixtar*; **settings format 4** adds `ghost`, and `SettingsV3ToV4` gives a version 3 file `true`; `format/src/test/resources/data/v3/settings.json` is the version 3 sample (W9 part A's shipped settings). When a race starts with the setting on and the best time of its level, mode and rules has a ghost, the ghost is shown.
- **Drawn faint, in the player's colour, never in the simulation.** The ghost is the outline of the first person's class, at its place at this moment of the race, between two kept moments in a straight line and turned the shorter way, drawn at `ghost.strength` (0.3) of the colour of the first player who is a person, steady, without the player's mark, on the level and under everything that flies. After its last moment it is gone. It is drawn only by the picture; the simulation never sees it, and nothing collides with it. The check refuses `ghost.strength` above 0.5 so that a ghost is never as strong as a ship.
- **Told from a real ship.** A ghost is drawn at 0.3, steady and without a mark; a protected ship blinks between 1 and 0.3 five times a second, or with fewer flashes is steady at 0.55 with its mark. With several players the ghost is in the first person's colour only. Whether a ghost is ever taken for a ship in play only a person can judge.

### Tests

- `PanesJoinTest` (`client-core`, FX_R08.17): the split holds between the thresholds and changes only beyond them, from the tuning file's share, and a share of 0 or 1 is refused; two players far apart are split, come close and share one pane, drift past each other and split again, more than 15 % farther apart than they joined.
- `GhostFormatTest` (`format`): a best time with its ghost written and read back; a version 1 time has none, and one naming a ghost is refused; a ghost going back in time is refused and named; settings of version 3 show the ghost, one naming it is refused, version 4 keeps its value.
- `GhostTest` (`client-core`, FX_R09.06): the lap kept ten times a second where the ship was; the same race flown again with its own ghost keeps the ghost within 3 px of the ship for 140 frames, and the ghost is gone after its end; none without a ghost shown; between moments straight and the shorter way round; a race started from the menu shows the best time's ghost with the setting on and none with it off, and the settings row turns it off.
- `BestTimesTest` (`client-core`): a new best time keeps the fastest person's lap, not a bot's, in the file and in the next run; a slower time leaves it.
- `RecordsFormatTest`, `AccessibilitySettingsFormatTest` and `FormatVersionRowTest` follow the new versions; `LabSessionTest` counts `camera.joinShare` and `ghost.strength` among the values with a ceiling, which the lab panel stops below, as it did the gravity factors.

| Fault | Caught by |
|---|---|
| one threshold: joined whenever the view fits | `theSplitHoldsBetweenTheThresholds…` |
| the ghost turned the long way round | `betweenTwoMomentsTheGhostGoes…` |
| the ghost of the first person, not the fastest | `aNewBestTimeKeepsTheGhost…`, `aBotsTimeAndAnUnfinishedRace…` |
| the ghost drawn at full strength | `theGhostIsWhereTheBestLapsShipWas…`, `aRaceShowsTheBestTimesGhost…` |
| the setting ignored | `aRaceShowsTheBestTimesGhost…` |
| records read without `RecordsV1ToV2` | `aBestTimeOfVersionOneHasNoGhost…`, `RecordsFormatTest` |

### Statuses

FX_R08.17 is `klar`: the tests show the panes joining as the players come close, and splitting again, with the hysteresis from data. FX_R09.06 is `klar`: a ghost of the best lap is kept, stored, shown in Lopp when the setting says so, and drawn faint in the player's colour. How either feels in play is left to W9's play test.

## Addendum, 2026-12-10: looks to unlock

This step changes `format.api`: profiles format 2 (`ProfilesDef.Look`, `Profile.look`, `Stats.stuntPoints`, the lists `SHAPES`, `FLAMES`, `EXPLOSIONS`) and a new looks format 1 (`LooksDef`, `Formats.readLooks`, `data/looks.json`).

### What a look is (FX_R13.12)

Three kinds, as the requirement names them, three of each, the first the standard every profile has:

| Kind | Looks | What it changes |
|---|---|---|
| ship's shape (`shape`) | `standard`, `fins`, `spine` | lines added to the class's outline: fins out and back from the two stern corners, 0.3 and 0.2 of the class's length; or a spine along the middle from 0.9 of the nose to the middle |
| engine's flame (`flame`) | `standard`, `white`, `player` | the colour of the exhaust between its white-hot start and its red: yellow, white, or the player's own colour |
| explosion (`explosion`) | `standard`, `ring`, `embers` | the sparks of the player's ship's explosion when it is destroyed: every way at random speeds; as many in an even ring at the fastest speed; or every way, hot in the player's colour |

**Never in play.** A look is held by the profile and given to the picture (`GameView.wear`) only: the simulation, the recording and the match's setup never see one. The ship's class, outline, size and hull are its own; the flash, the smoke, the shake and the light of an explosion, and the pressure wave, are as before. An explosion is the player's ship's when a player's ship was destroyed at its place in the same step; every other explosion is drawn as always.

**Players told apart as before (FX_R14.19).** A shape look adds lines and never changes the outline or the player's mark (none, a dot, a bar across, a tail behind); the test checks that every line the standard look draws, outline and mark, is drawn the same in each look. The fins leave the stern corners slanting out, where no mark is; the spine lies inside the outline along the middle, where only the bar crosses it. Every look is drawn in the player's own colour. The flame keeps the white start and the red and grey after, so FX_R14.07's words stay true; an own-colour flame is the player's own colour, never another's. Whether a player wearing a look is ever taken for another, only the play test can say.

### What unlocks a look

`data/looks.json`, **looks format 1**: every look of the game once, with the fewest stars won in missions and points of aerobatics flown that open it; both must be reached. The standard looks are open from the start; the check refuses a look the game lacks, one named twice, one left out, a negative number, and a standard look that asks anything. The builder's first values:

| Look | Stars | Points of aerobatics |
|---|---|---|
| fins | 3 | 0 |
| spine | 12 | 0 |
| white-hot flame | 0 | 1500 |
| own-colour flame | 0 | 6000 |
| ring explosion | 6 | 0 |
| embers explosion | 6 | 3000 |

A sling is 100 points and a whole lap round a body 200 (tuning, `0070`), so 1500 is about a dozen stunts. The stars are the profile's best stars over the game's missions, as its page already shows them (`Progress.allStars`). The points of aerobatics were counted per match only; a profile now keeps their sum (`Stats.stuntPoints`), added at the end of each match played with it, as its other numbers are.

### Chosen in the profile

The profile's page has three new rows after *Ta tangenterna från spelare*: *Skeppsform*, *Motorflamma* and *Explosion*; each steps through the looks of its kind that the profile has open, and the choice is saved in `profiler.json` at once. Two new lines tell the profile's points of aerobatics and the next look to unlock: of the looks not yet open, the one that asks the fewest stars, then the fewest points. *Ta bort* moves from row 3 to row 6. A profile file that names a look not open (one written elsewhere) is drawn in the standard look of that kind.

**Profiles format 2:** `Profile.look` and `Stats.stuntPoints`; `ProfilesV1ToV2` gives a profile of version 1 the standard looks and no points, and refuses a version 1 file naming either; `format/src/test/resources/profiles/v1/profiler.json` is the version 1 sample (W5's). The profile file is not frozen (`0098`); no profile file is shipped.

### Tests

- `LooksFormatTest` (`format`): a profile of version 1 has the standard looks and no points, and one naming a look is refused; a profile's looks and points written and read back, and a look the game lacks refused and named; the shipped looks file names every look once in the game's order, the standard ones open; a looks file with a look twice, one missing, one the game lacks, a kind it lacks or a negative number refused and named.
- `LooksTest` (`client-core`): a look opens at the stars and points the data asks, both; what is worn falls back to the standard; the next look; the profile's page steps through the open looks only and the file keeps the choice and the points; a match's aerobatics counted for the profile; a shape adds two fins or one spine for each outline and keeps every line of the standard look, for each of the four players; the flame in the chosen colour between the white nozzle and the red; a player's ship explodes in its style and any other explosion as always.
- `TextWalkTest` lists the looks' texts among those the walk does not reach (it makes no profile; `LooksTest` reaches them in Swedish); `TextKeysTest` finds each named whole in `GameFlow`; `AudioTest` finds `data/looks.json` in `docs/material.md`.

| Fault | Caught by |
|---|---|
| a look opened by stars alone | `aLookOpensAtTheStars…`, `theProfilesPageOffers…` |
| the own-colour flame burning yellow | `theFlameBurnsInTheChosenColour…` |
| `ProfilesV1ToV2` left out | both `LooksFormatTest` tests of profiles |
| a shape look drawn instead of the outline | `aShapeAddsLinesToTheOutline…` |
| every explosion in the first player's style | `aPlayersShipExplodesInItsStyle…` |
| the page stepping through every look, open or not | `theProfilesPageOffers…` |

### Status

FX_R13.12 stays `pågår`. Shown: the looks, what unlocks them, the choice in the profile, and that each is drawn as chosen. Not shown by a test: a whole match played with a profile in which stunts are flown, ending with the points in the profile's file. The steps are tested apart: the match's points (`theMatchsAerobaticsAreCounted…`), and their sum in the profile file (`LooksFormatTest`). `GameFlow.keepProfileStats` joins them in one line, which no test drives. Whether the looks are worth unlocking only a person can judge (`docs/waves/W9/grindrapport.md`).

## Addendum, 2026-12-10: building blocks

This step changes `format.api` (a new block format 1: `BlockDef`, `Formats.readBlock` and `writeBlock`), `editorcore.api` (`Edit.PlaceBlock`, `LevelDocument.block`) and `clientcore.api` (`EditorSession.Tool.BLOCK`), additions as `0034` counts them.

### A selection saved and used again (FX_R11.13)

- **Block format 1:** `BlockDef(formatVersion, name, parts)`. `parts` is a level of the current level format holding the block's objects, moved so that the box round them begins at (0, 0); its field is that box. Its other fields (modes, music, edge and so on) are kept from the level the block was cut from and mean nothing to a level it is put in. A block's own check (`DataChecks.block`) asks for a name of 1 to 32 characters, a level of the current level version, at least one object, and a name of its own for every named object; it does not ask what a whole level asks (a start point, the objects a mode needs), since a block is a part of a level. The level a block is put in is judged by the editor's check as always. When the level format next changes, the block format gets a version and a migration that moves its level along. The sample is `format/src/test/resources/blocks/v1/port.json`.
- **Where blocks live:** in the player's own files, the folder `byggblock/`, one block a file, named from the block's name as an own level is (`byggblock/två-väggar.json`). No folder of the game's has that name.
- **In the editor:** a new tool, *Byggblock* (key 0). Its panel has the name to save under, a button that saves the chosen objects as a block (chosen first with the choose tool, by clicking or a box), and the blocks there are, by name, read from the folder each time the panel is shown; a block that cannot be read is left out and the status names it. With a block in hand, a click puts it in the level, the middle of its box at the place (fastened to the grid when snapping is on), and its objects are chosen.
- **Put in as a copy is:** `Edit.PlaceBlock` gives each object a name no other object of the level has, as a copy gets (`planet-2`), and what the block's objects name among themselves names the new names: a moon circles the block's own planet, a computer ship follows the block's own path. A name that the block's objects give to something outside the block is kept, and the check lists it if the level lacks it. The whole block is one step of undo. A mirror makes no images of a placed block, as of a copy.

### Tests

- `BlockFormatTest` (`format`): the sample read and written back; a name empty or too long, a level of another version, two objects of one name, a block of nothing, and a block of another version refused and named.
- `BlocksTest` (`editor-core`): a selection saved as a block in its own box, written and read back, and an empty selection refused; a planet, its moon and a wall put in another level that has a planet of the same name: each with a name of its own, the moon circling the block's planet, moved together with the box's middle at the place, and taken away in one undo; a block put twice gives each copy names of its own, and the level saves.
- `EditorBlocksTest` (`client-core`): two walls drawn, chosen with a box and saved under a name with the tool's button, after a save with nothing chosen is refused; the block listed in a new level and in the next run; a click with none in hand says so; chosen and clicked, the two walls are put in with the box's middle at the click and as far apart as they were; one undo takes them away.
- `TextWalkTest` walks the tool: decor saved as a block, put in and undone; it lists the tool's three refusals among the keys it does not reach.

| Fault | Caught by |
|---|---|
| a placed block's objects keep naming the old names | `aBlockIsPutInAnotherLevel…` |
| a block placed with its corner, not its middle, at the click | `aBlockIsPutInAnotherLevel…` |
| a block cut without moving to its own box | `aSelectionIsSavedAsABlock…` |
| two objects of a block of one name taken | `aBlockTheFormatCannotUse…` |

### Status

FX_R11.13 is `klar`: a selection is saved as a block, kept among the player's files, offered in another level and in the next run, and put in it (`EditorBlocksTest`). Whether the tool is easy to use is for the play test.

## Addendum, 2026-12-10: the probe pictures, and a fix

The render probe (`./gradlew :client-gdx:renderProbe`) draws six new pictures, with three probe levels of their own under `client-gdx/src/test/resources/probe/` (`decor.json`, `join.json`, `looks.json`, read by `ProbeLevelsTest` at every commit). No reference image is installed or changed: references move only in a `golden` commit of their own after the image review.

| Picture | What it shows | What the builder saw |
|---|---|---|
| `game-decor.png` | a duel on `decor.json` after the players have flown up a little: a nebula (white, 0.2 and 0.3) and ridges (blue, 0.3) behind the field, a girder and its struts (blue 0.2, white 0.15) in front, a planet and a pillar | the decor lies faint under the bright pillar and the planet's outline, and the ridges and girder, though blue, are clearly fainter than the pillar; whether a player could still take the ridges for a wall in motion is the image review's and the play test's |
| `editor-decor.png` | the same level in the editor, the nebula chosen | the decor drawn where it stands, behind the planet's outline; the panel's rows layer, parallax, points, closed, colour and strength |
| `editor-block.png` | the pillar chosen and saved as the block *Pelaren* with the block tool | the tool's panel: the name, the button, the block listed; the tool bar has its third row with *Dekor bakom*, *Dekor framför* and *Byggblock* |
| `game-ghost.png` | a race on Runt planeten whose best time kept a ghost, 1.5 s in | the ghost as a faint mint outline ahead of the players, who have not moved; it is small and faint at the race's zoom, which is what was meant, and whether it is seen enough only a person can say |
| `game-looks.png` | the profile Ada (fins, the flame in her own colour, the ring explosion) beside player 2 in the standard looks, both zoomed in and burning | Ada's fins splay from the stern; her exhaust is white, then mint, then red and grey, player 2's white, yellow, red and grey; player 2 keeps the dot of its mark |
| `game-joined.png` | two players who started 10 000 e apart on `join.json`, flown toward each other until their panes joined | one pane with both ships, their displays in the two corners |

While looking at `editor-decor.png` the builder found that the panel counted a decor's points as *hörn* (corners), as for a wall; it now says *punkter*, as for a path (commit `389e1f8`, with `EditorDecorTest`'s check of it).

The pictures are in the session's folder for the image review, `w9e-render/`, beside the other probe pictures as part E's branch draws them.

## Addendum, 2026-12-10: the architecture review's fixes

Part E's architecture review (`w9-reports/arkitektur-del-e.md`) found three defects and eight notes. This addendum corrects what the note says above it where the review showed it wrong. This step changes `format.api` (settings back to version 3; `ProfilesDef`'s look constants; `Formats.readBlock` migrating the block's level; `writeBlock` checking the block; the 39-argument `LevelDef` constructor removed).

**D1: settings format 4 is withdrawn; the ghost is in settings 3.** `0100` makes settings 3 the wave's one version, and parts B and C2 add their fields to it. Settings format 4, `SettingsV3ToV4` and the version 3 sample `data/v3/settings.json` are gone; `FormatVersion.SETTINGS` is 3 again and the shipped settings are version 3. `SettingsV2ToV3` is now a table of W9's fields with what a version 2 file gets (`colourVision` normal, `fewerFlashes` false, `ghost` true), one line each, in the shape of `LevelV8ToV9.ADDED`, so that B's and C2's fields merge as one line each. A version 2 file that names one is refused. `SettingsDef` keeps one convenience constructor of 20 values, the settings without W9's later fields, which gives each its default (today the ghost shown; B's and C2's fields join it at their merge). Where the note above says "settings format 4" and "`SettingsV3ToV4`" it is withdrawn; the old-version sample is `data/v2/settings.json` (W8's). A settings file written by a W9 build between parts is refused once a later part adds a field, as for level 9 (`0101`).

**D2: the block tool reads the folder when it is taken and after a save.** The parsed blocks are kept in the editor (`EditorModel.blocks`, `blockPaths`) by `BlockRows.read`, which logs and sets the status only when it reads. A click puts the kept block in. The property panel, which is rebuilt every frame, reads nothing. Where the note says the blocks are "read from the folder each time the panel is shown", it is withdrawn.

**D3:** `moduler.md`'s `format` row names decor, settings 3 with the ghost, records 2, profiles 2, looks format 1 and block format 1.

**N1: a block's level follows the level format.** `readBlock` brings `parts` up to the current level format through the level format's own migrations before reading it (`JsonCodec.read` with an inner field and its migrations), so a block saved under level format 9 reads under 10 with no block migration, and a newer level is refused naming `parts.formatVersion`. The block format changes only when the block's own shape does. The sentence above that "the block format gets a version and a migration that moves its level along" is withdrawn. A block keeps only what it needs: its objects and their box; its level's other fields are the editor's new level's (`EditorDefaults.newLevel`), not the description, music, modes or waves of the level it was cut from.

**N2:** the constructor "a level of format 9 before its decor" is removed; nothing called it. The sentence in the first step that names it is withdrawn.

**N3: what the ghost's moments are.** The ghost is kept by the picture once a frame, at the first frame past each `ghost.sampleSeconds` of race time and at the first frame after the finish. So the moments depend on the frame rate by up to a frame. The sentence above that "the moments are the same at any frame rate" is withdrawn. Each moment's time is the simulation's step times its length, so the ghost is drawn where its ship was at that race time, whatever the frame rate of the race that shows it.

**N4: the look ids are constants.** `ProfilesDef.FINS`, `SPINE`, `WHITE_FLAME`, `OWN_FLAME`, `RING` and `EMBERS`, used by the drawing code and the profile page instead of literals. `LooksTest.everyLookOfEveryKindIsDrawnUnlikeTheStandard` walks every id of every list. `LookWordsTest` checks that each id has a name of its own on the profile page, in both languages.

**N7:** a profiles version 2 sample, `format/src/test/resources/profiles/v2/profiler.json`, with a look and points; `NullsTest` walks it.

**N8:** `granssnitt.md`'s `LooksDef` row is whole; `writeBlock` runs the block's check before writing; `DataChecks.block` uses the imported types.

**Left, as the coordinator decided:** N5 (an explosion is matched to a destroyed player's ship by place and step; a slot in `SimEvent.Exploded` is for W10's review of the events) and N6 (a placed block's computer ships keep their group's name, so they join a wave of the level that sends that group).

**The order behind the play field** (decided with part C2's review, D4): the stars, with C2's light bent near heavy bodies; then the decor behind the field; then C2's bending grid; then the world. When the parts are merged, `SceneBuilder.addWorld` keeps one background hook that draws them in that order. Part E alone draws the stars, then the decor, then the world.

Tests and faults planted, each caught by the test named:

| Fault | Caught by |
|---|---|
| `SettingsV2ToV3` without its line for `ghost` | `theGhostIsShownByASettingOnForAnOlderFile…` |
| the block panel reading the folder each time it is shown | `theBlocksAreReadWhenTheToolIsTaken…` (`EditorBlocksTest`) |
| `readBlock` without the level's migrations | `aBlocksLevelOfAnOlderVersionFollows…` |
| `writeBlock` without the check | `aBlockIsCheckedBeforeItIsWritten` |
| a block keeping its source level's fields | `aSelectionIsSavedAsABlock…` (`BlocksTest`) |
| the embers explosion drawn as the standard | `everyLookOfEveryKindIsDrawnUnlikeTheStandard`, `aPlayersShipExplodesInItsStyle…` |
| the spine named as the standard on the profile page | `everyLookOfEveryKindHasANameOfItsOwn` |

## Addendum, 2026-12-10: the requirements audit's fixes

Part E's requirements audit (`w9-reports/krav-del-e.md`) found two defects and six notes. This addendum corrects what the note says above it where the audit showed it claimed more than its tests.

**D1: FX_R09.06, the whole path is now tested.** A new test (`GhostTest.aPersonsFinishedLapIsKeptAsTheBestTimesGhostAndShownInTheNextRace`) drives it from the menu.
- A person races alone on a level of one gate straight ahead, given in place of Runt planeten, and holds the engine on until the results.
- `rekord.json` then holds the best time with the lap as its ghost, starting at the start point.
- The next race from the menu draws the ghost.

The audit's fault, the finished lap given to the best times as empty (`GameFlow.keepBestTime`), fails it. FX_R09.06 stays `klar`. The earlier statement that the ghost is "kept, stored, shown" rested on a lap given by hand for "stored". It is now shown through the game itself.

**D2: FX_R13.12, one link of two is now tested.** The statement above, "Shown: the looks, what unlocks them, the choice in the profile, and that each is drawn as chosen", claimed more than its tests showed.
- **Now tested:** a profile seated in a duel from the menu flies in the looks it chose (`GameFlow.wearLooks`). Its fins add two lines and its own-colour flame puts mint in the exhaust. The audit's fault, every seat in the standard look, fails the test (`LooksTest.aSeatedProfileFliesInTheLooksItChoseAndTheMatchPlaysAsWithout`).
- **Still untested:** a match's points of aerobatics reaching the profile (`GameFlow.keepProfileStats`). No test plays a match in which a person flies a stunt.

FX_R13.12 stays `pågår`, and `grindrapport.md` says that a signature there does not make it `klar`.

**N3: looks do not affect play.** The same test plays the duel with and without the profile seated, with the same keys held for two seconds. Both matches have every ship at the same place and heading with the same status, step for step.

**N1: decor is `klar`.** The texts of FX_R07.03.18, FX_R07.11 and FX_R11.18 are shown whole by tests: the audit's five faults on them were all caught. They are `klar` without a manual check. The questions about how decor reads (depth, never taken for a wall, front decor hiding a ship, the tools' ease) move to FX_R14.19 and the play test, in `grindrapport.md`'s part E section.

**N4:** `GhostTest`'s settings row now reads the setting back from the player's files after leaving the menu, as its comment says.

**N5: in the game, decor stands where the editor shows it.** A new test places a wall corner and a decor's first point at the same place of the field and starts the player at the field's middle. In the pane the decor's point is drawn on the corner, which is where the editor draws it (`DecorTest.withTheCameraAtTheFieldsMiddleDecorStands…`). The audit's fault, the field's size given as 0, fails it.

**N6:** `grindrapport.md`'s part E section says plainly what still lacks a test.

**N2** (the reading of "det egna bästa varvet") is put to the customer in the gate report. No answer is recorded here.

## Addendum, 2026-12-11: which profiles format is frozen (the gate's architecture review, N2)

The paragraph "Profiles format 2" says "The profile file is not frozen (`0098`)". That cites the wrong note and says too little: profiles format 1, and records format 1, were frozen at the W5 gate (`0064`), and this part followed the procedure for a frozen format (a version 2, a migration from version 1 and W5's version 1 sample kept). What is not frozen is version 2 of each. `granssnitt.md`'s `RecordsDef` and `ProfilesDef` rows now say so. Nothing in the code changes.

## Addendum, 2026-12-11: the ghost per profile (the customer's answer 3 in `0107`)

The customer answered on 2026-12-11 that the ghost of the best lap is to be kept per profile, "so each player races their own best lap" (`0107`, answer 3, word for word there). This step changes `format.api` within records format 2 (`RecordsDef.ghosts`, a new record `RecordsDef.Ghost`; `RecordsDef.Entry` loses `ghost`).

**What it replaces.** The paragraph "The player's own" above says the ghost is "of the best time set on this computer under those rules, by whichever person set it", and that "Profiles could have their own later; the builder did not add that". Both sentences are withdrawn. So are "Stored with the best time" and the line "a new best time keeps the fastest person's lap" under Tests, as far as they say the ghost is kept with the best time.

### What is kept, and where

- **The best times stay the computer's** (FX_R09.05): one per level, mode and rule set, whoever set it. The question was about the ghost only.
- **The ghosts are kept beside them, one per profile** and per level, mode and rule set: `RecordsDef.Ghost(profile, level, mode, rules, seconds, lap)` in the list `ghosts` of `rekord.json`.
  - After a race, each person who finished offers their lap to their own profile's ghost. It is kept when it is faster than the profile's best lap there, or when the profile has none. It need not be a best time: a slower player keeps their own best lap.
  - A bot keeps nothing, as before.
- **A person without a profile** (a guest seat) is the builder's choice: the guests share one ghost, under the profile name "" (empty). That keeps the game as it was for a player who never makes a profile. A profile cannot be named "", so the two never mix.
- **Shown per player.** When a race starts with the setting on, each person's slot is shown their own profile's ghost: `Ghost.show(slot, lap)`. It is drawn at the slot's own colour and class (`GameView.addGhost`). Two people with profiles each see their own ghost; both ghosts are drawn in every pane, each in its player's colour. The guests' shared ghost is shown once, in the colour of the first guest.
- **A profile removed** keeps its ghosts in the file. A new profile of the same name races them. The builder left this as it is.

### Within records format 2, not a version 3

Records format 2 came with W9 and is not frozen (the addendum above on which profiles format is frozen, and `0098`, which freezes what W8's gate froze). W9 keeps one version per format for the wave, as with settings 3 (this note's architecture-review addendum, D1) and level 9 (`0101`). So the change is made within version 2:

- `RecordsV1ToV2` now gives a version 1 file an empty `ghosts`, and refuses a version 1 file that names `ghosts`.
- A version 2 file written by a W9 build before this change, with a `ghost` in a best time, is refused: the field is unknown. The game sets the file aside and starts without best times, and says so (FX_R19.10). Only W9 builds before the gate wrote such files; no version 2 file has been handed to anyone with a release.
- `format/src/test/resources/records/v2/rekord.json` is the new version 2 sample: two best times, Ada's ghost and a guest's ghost. The version 1 sample is W5's, unchanged.

### Tests

- `GhostTest.eachProfileRacesTheGhostOfItsOwnBestLap` (`client-core`, FX_R09.06), from the menu with two profiles:
  - Ada races at once and finishes.
  - Bo waits 2 s at the start, then races the same way, slower.
  - The best time is Ada's, one entry.
  - In Bo's next race, standing still for 1.5 s, his ghost stands on his ship (within 3 px). In Ada's next race, her ghost is more than 10 px ahead of hers.
  - Before the change it failed: Bo was shown Ada's ghost, 193 px ahead.
- `BestTimesTest.eachProfileKeepsTheGhostOfItsOwnBestLapAndASlowerOneLeavesIt` (FX_R09.06): one race of Ada, Bo, a guest and a bot keeps three ghosts, each its own, and none for the bot. The best time is Bo's. The file keeps them. A slower lap leaves a profile's ghost, and a faster lap that is no best time replaces it.
- `GhostFormatTest` (FX_R09.06, FX_R11.14, FX_R19.10): the version 2 sample read and written back; a version 1 file has no ghosts, and one naming them is refused; a lap going back in time, a ghost without a profile and one without a time are refused, each named; a best time carrying a `ghost`, as written before this change, is refused.
- `GhostTest`'s other tests and the render probe's `game-ghost.png` read their ghosts from the new list, as a guest's.

**Fault planted:** every slot's profile given as "" in `GameFlow.slotProfiles`. It is caught by `eachProfileRacesTheGhostOfItsOwnBestLap` ("Bo races his own lap, which waited", 193 px).

### Status

FX_R09.06 stays `klar`. With the customer's reading, "det egna bästa varvet" is the profile's own, and the tests show it kept, stored, shown and drawn per profile. Whether a ghost is ever taken for a ship is still the play test's.

## Addendum, 2026-12-11: the decor's status in the first step is withdrawn (the gate's requirements audit, D2)

The paragraph "Statuses after this step" says that FX_R07.03.18, FX_R07.11 and FX_R11.18 stay `pågår`, with `manuell: docs/waves/W9/grindrapport.md`. That paragraph is withdrawn. The addendum "the requirements audit's fixes" (its N1) replaced it: the three are `klar` on their tests, without a human check, which is what `krav.yaml` says. The questions on how decor reads belong to FX_R14.19 and the play test, in `grindrapport.md`. Nothing else changes.

**The requirements audit's N6:** `LooksTest.theMatchsAerobaticsAreCountedForTheProfile` checked the points the match's picture counts (`GameView.stuntPoints`), not the profile. It is renamed `theMatchsAerobaticsAreCountedInTheMatch`. Where this note names the old name, the new one is meant. That the points reach the profile (`GameFlow.keepProfileStats`) is still untested, as the gate report says.

## Addendum, 2026-12-11, later: a profile's ghosts follow its name (the gate's architecture review, round 2, D1)

The architecture review's second round (`scratchpad/w9-reports/arkitektur-grind-runda-2.md`, not in the repository) found that a renamed profile lost its ghosts. `GameFlow` renamed the profile's wins, its ranking row and its tournament entry, but nothing renamed a ghost. `BestTimes` matches a ghost by the profile's name, so after a rename the profile raced no ghost, and its laps stayed in `rekord.json` under the old name for any new profile of that name.

**What was done.**
- **A renamed profile's ghosts follow it.** `BestTimes.rename(from, to)` is called beside the other three when a profile is renamed. Names are matched regardless of case, as `Progress` matches them.
- **A deleted profile's ghosts go with it.** `BestTimes.forget(profile)` is called beside `Progress.forget` and `Ranking.forget`. This changes the line "A profile removed keeps its ghosts in the file … The builder left this as it is" above, which no longer holds. A ghost is the profile's own best lap (the customer's answer 3, `0107`), and wins go with the profile, so its laps go too. Otherwise a new profile that takes the name would race a stranger's lap as its own.
- **The best times stay.** They are no one's (FX_R09.05) and are not touched by a rename or a deletion.
- **A tournament under way** is renamed as before, and is not changed when a profile is deleted. That is unchanged from W8 and outside this fix.

No format changes: the file keeps its shape, and only the names in it change.

**Test.** `ProfileRenameTest.aRenamedProfileKeepsEverythingKeptByItsNameAndADeletedOneTakesItAway` (`client-core`) works through the menu. It starts from player files holding two profiles, Anna and Cilla, each with a win, a ranking row, a tournament entry and a ghost, plus a guest's ghost and a best time.
- **Renamed** Anna → Bodil: no file in the player's directory still holds "Anna", and each of the four files the game keeps by a profile's name (`framsteg.json`, `ranglista.json`, `turnering.json`, `rekord.json`) holds "Bodil". Cilla's and the guest's are unchanged.
- **Deleted:** the wins, the ranking row and the ghost are gone, and Cilla's ghost, the guest's ghost and the best time stay.
- The check over every file catches a fifth store that keeps the old name, if one is added later.

It failed before the fix ("rekord.json still holds the old name"). With the deletion fault planted (no `forget`), it fails with "rekord.json still holds the deleted one".
