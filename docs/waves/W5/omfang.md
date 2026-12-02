# W5 Editor and race: scope

**Goal** (`docs/genomforandeplan.md`, W5): the player builds levels of their own, and the game has a mode for a single player. Written in English at the customer's request.

## What was built

| Part | Module | Commits | Decision |
|---|---|---|---|
| A level says how its world behaves: edge (wall, wrap, soft), drag, fuel, modes, gravity's role, description, builder, camera limits; the engine burns fuel | `format`, `sim`, `client-core` | 568f9f9, 7da76a4 | `docs/adr/0052` |
| Walls have a material for bounce, friction and damage, drawn red when sharp and dotted when springy | `format`, `sim`, `client-core` | 19ca54a, e23f9f5 | `0053` |
| Gravity points; pads that refuel, mend, change equipment and hold a checkpoint; zones that pull, drag, carry, hurt and forbid firing; all drawn by what they do | `format`, `sim`, `client-core` | 3273966, 3516fbe, 38154b6, f10d206, 4888d93 | `0054` |
| The race: numbered gates on time, or first to the finish; a time limit; a dry racer brought back; best times per level and rule set, marked "Ändrade regler" | `sim`, `ai`, `client-core` | 9f98c6e, 05ea39d, cb7a52a, ff718aa, 0ba8743, 058ced9, a8f6702 | `0056`, `0057` |
| Equipment and ammunition weigh; the load chosen in the menu and swapped on a pad; the display shows mass and acceleration | `format`, `sim`, `client-core` | 3391c9d, 058ced9, 4cc48b6 | `0060` |
| The player's own files in `~/.fysix2`: settings, records, profiles and own levels; a broken file set aside and named | `client-core`, `desktop` | ff718aa, dbd388b, ec7b6ba, 71e3363 | `0057`, `0061` |
| The interface in Swedish and English, from text files | `format`, `client-core`, `archtest` | d3db81d, cc95e8d | `0059` |
| Player profiles: name, colour, keys, statistics | `format`, `client-core` | 71e3363 | `0061` |
| Ten shipped levels: five duel levels, two of them caves, and five race levels, one 100,000 e wide | `assets` | 3048e6d, e393311, a8f6702 | – |
| The editor's logic: a document with 500 steps of undo, the schema of every field, the check, the mirror, the physics aids, the object list | `editor-core` (new) | 1f06775–cd2f8d5, 2fb50d8 | `0058` |
| The editor's window in scene2d with VisUI, as a mode of the game: canvas, tools, panels, aids, test play | `client-core`, `client-gdx`, `desktop` | 13c5559, f5c9123, 07eae66, 0f7d380, 54f23b7 | `0058` (addenda) |
| Lab scenes for W4's and W5's physics | `lab` | 286525c, 126332a | – |
| Tests the W4 gate found missing: drawn ahead along y, the ring's arrow, each effect on its own, a body too large for the view | `client-core` | 0347361, 13e3818 | – |
| Measurements: the main menu and a level's load time; the step time with eight live waves | `client-core`, `desktop`, `sim` | bfcac96, 69789ab, e854ee2 | – |

## Reviews during the wave

The level critic (`banor.md`) found two ways a race could lock up and six defects; the fixes are in `a8f6702`, `1693bd3` and `059eec4`. Two rounds of image review (`bilder.md`, `bilder-runda-2.md`) found the level's marks drawn over ships, fixed in `4888d93`. The editor's core and window had two architecture and two requirements reviews each (`arkitektur-editor-*.md`, `krav-editor-*.md`); the language work had one (`arkitekturvakt-sprak.md`).

## What is larger than the wave

| Requirement | Built in W5 | What remains | Comes |
|---|---|---|---|
| FX_R13.09, FX_R19.09 | Profiles and the player's files | Progress in missions | W7 |
| FX_R03.15 | Fuel burnt and refilled on pads and from pickups | (pickups come with W6's objects) | W6 |
| FX_R07.03.09 | Zones with gravity, drag, current, damage, no fire | Triggers | W7 |
| FX_R11.12, FX_R11.26 | The check and opening every shipped level | Goals, events and missions | W7 |
| FX_R16.09 | Every interface text in both languages | Names and descriptions of levels and rule sets are data, in Swedish: a question for the customer | Customer |
| FX_R19.04 | The game's own start and every level's load measured | The window's start: measured by the smoke run, not a test | Human check |

## What a test cannot tell

Whether a playable level can be built in fifteen minutes without help (the plan's human check); how the editor feels; sound, feel and fun; whether the levels are fair; whether scarce fuel is scarce; the English texts and whether they fit. These are in the playtest protocol, `spelprov.md`.
