# 0106 W9 part E: decor, building blocks, the ghost and looks

**Status:** being written on branch `w9-e`, in steps with the part's commits; each later step is a dated addendum below. In force when part E is merged into `w9`. 2026-12-10, wave W9, part E (`0099`). Written in English at the customer's request. This first step changes `format.api` (level format 9 gets `decor`, a new record `DecorDef`), `editorcore.api` (`ObjectKind.DECOR`, `Edit.AddDecor`) and `clientcore.api` (`EditorSession.Tool.DECOR_BACK` and `DECOR_FRONT`), additions as `0034` counts them.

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
