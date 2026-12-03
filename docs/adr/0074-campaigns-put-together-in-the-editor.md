# 0074 Campaigns put together in the editor

**Status:** in force. 2026-12-03. Wave W7: putting campaigns together in the editor (FX_R11.19). This note decides the format's half: `format.api` gains `Formats.writeCampaign` and `CampaignChecks`. The campaign format stays version 1, and no file changes. The editor's half comes in its addenda, as it is built. Written in English at the customer's request.

## Context

ADR 0070 built the campaign format 1 (`CampaignDef`, `Formats.readCampaign`), the shipped campaign and the players' progress, and left "the assembly of a campaign in the editor" for a later part. ADR 0071 built the mission tool and left the campaigns to the part that had the format. This part builds them:

- **FX_R11.19:** campaigns are put together in the editor: order, unlocking and texts.

The rule is 0071's: what the editor offers and checks comes from the format, not from copies in the editor. The format could read a campaign and check it, but only as it read a file: the check was internal (`DataChecks.campaign`), and nothing wrote a campaign.

## Decisions

### Writing a campaign (`Formats.writeCampaign`)

- The editor saves a campaign through the format's writer and opens it through its reader. `writeCampaign` writes the current version as readable JSON, as `writeMission` does, and refuses a campaign that says it is of another version. It writes what it is given: the check is the reader's and `CampaignChecks`'s, as for a mission.

### The format's check, for a campaign made in memory (`CampaignChecks`)

- **`CampaignChecks.structure(campaign, source)`** is the check `Formats.readCampaign` makes of a file, made public for a campaign that is not read from a file, as `LevelChecks.structure` and `MissionChecks.structure` are for a level and a mission. The rules are 0070's, unchanged, and their words too: a name; at least one mission; no mission listed twice; a mission opened only by missions listed before it, none named twice. It stops at the first problem. The reader now calls it.
- **No field is added, and the version stays 1.** Order is the list's order, unlocking is `after`, and the texts are `name` and `description`: the format already holds all that FX_R11.19 names.

## Consequences

- **What the tests show** (`CampaignFormatTest`): a campaign written reads back equal, with its order, what opens each mission and its texts; a campaign of another version is not written; a campaign made in memory is refused by `CampaignChecks.structure` with the words the reader has for the same campaign written to a file.
- **No file changes.** The shipped campaign and missions are as they were.

## Addendum, 2026-12-03: the campaign as a document, and its check

Changes `editorcore.api`: the new `CampaignDocument` and `CampaignCheck`; `Problem`'s Javadoc says that a problem may be a campaign's. Nothing that was there changes.

- **A document of its own, beside the level's.** A campaign names its missions by their files and is a file of its own (`0070`); it names no level. So it is not part of `LevelDocument` and its history, as the mission is (`0071`): `CampaignDocument` holds one campaign, with its own steps to undo and do again, as many as a level's (`UNDO_STEPS`, 500).
- **Its changes are methods, not `Edit`s:** `setName`, `setDescription`, `add(mission)`, `remove(index)`, `move(index, places)` and `setOpenedBy(index, by, opens)`. A campaign has six things to change; a sealed type for them would only be passed through. Each is one step; a change that leaves the campaign as it was is none; a change that cannot be made throws and changes nothing.
- **What a change refuses** is what could never be meant: a mission added twice; a mission opened by itself, or by one that is not in the campaign. What can be meant for a while is let through and left to the check: a mission moved above one that opens it, missions that open each other, and an empty name.
- **A mission removed is not taken out of what opens the others.** One that it opened goes on naming it, the check lists it, and the builder chooses anew. This is the rule a mission's removed entries follow (`0071`): the editor does not decide silently that a mission that was locked is now open. The name left behind can always be turned off.
- **Saved in two steps, as a level and a mission:** `file(name)` runs the format's check (`CampaignChecks.structure`) and writes through `Formats.writeCampaign`, so that what is saved reads back equal; `saved(name)` marks it saved once the bytes are written. A campaign the format refuses is not made a file.
- **A new campaign** has the name it is given, no description and no mission. The name comes from the one who makes it (the window, in the interface's language), since a campaign's name is shown to the player; the format refuses the campaign until it has a mission.

### The check (`CampaignCheck.check(campaign, missions)`)

The check lists every problem it finds, mission by mission in the campaign's order, each an error whose message begins with `campaign: ` and where it is. The one who calls it says which mission files there are.

| Rule | Listed as | The format |
|---|---|---|
| A mission whose file is not there | `missions[n].mission: there is no mission file '…'` | does not know the files; the campaign is saved all the same |
| A mission listed twice | `missions[n].mission: '…' is listed more than once` (the format's words) | refuses it |
| A mission opened by one outside the campaign | `missions[n].after: '…' is not a mission of the campaign, so it could never be won to open this one` | refuses it |
| A mission that opens itself | `missions[n].after: a mission cannot open itself` | refuses it |
| Missions that wait for each other, two or more in a ring | `missions[n].after: '…' waits for this mission in its turn, so neither could ever be opened`, at each mission of the ring | refuses it |
| A first mission that is locked | `missions[0].after: the campaign's first mission is locked: it waits for '…', and the first must be open from the start` | refuses it |
| A mission opened by one listed after it, with no ring | `missions[n].after: '…' is listed after it, and a mission is opened by missions listed before it; move one of them` | refuses it |
| What the format refuses besides: no name, no mission, a name twice among those that open a mission | the format's own message, its first only | refuses it |

- **The format's rule is one, the check's words are several.** The format refuses any mission opened by one "not listed before it" (`0070`), which is true of a mission outside the campaign, of the mission itself, of a ring, of a locked first mission and of two missions in the wrong order alike. The builder is helped by knowing which: a ring is mended by taking a choice out, the wrong order by moving a mission. The check says which; the format's own message is then not listed again for the same field.
- **The check and the format agree.** With every file there, the check finds nothing exactly when the format takes the campaign: a test draws two thousand campaigns with a seed and compares the two.
- **The first mission's rule is the format's, not the game's.** The game opens a mission when the missions it names are won, whatever their order (`Progress.stillToWin`), so a first mission that waits for a later, open one could be played. The format asks for an order the missions can be won in, and the check follows the format, since the file must be read.

**What the tests show** (`CampaignDocumentTest`, `CampaignCheckTest`): a new campaign named, described, given three missions and what opens each, saved through the format and read back equal; a mission moved up and down, and past either end refused; a mission removed, with what it opened left naming it, and the name turned off; a mission not added twice, not opened by itself or by one outside the campaign; every change undone and done again step by step, and five hundred steps kept; a campaign the format refuses not made a file; every shipped campaign opened, passing the check, saved back equal, and saved under another name with its missions; each rule of the table above listed with its words, and gone when mended; nothing listed twice; and the check and the format agreeing on two thousand drawn campaigns.
