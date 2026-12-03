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
