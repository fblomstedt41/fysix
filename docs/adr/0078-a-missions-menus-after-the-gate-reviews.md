# 0078 A mission's menus after the gate reviews, and folders of their own for own missions and campaigns

**Status:** in force. 2026-12-03. Wave W7, after the gate's reviews. No file format changes and the simulation is untouched. Written in English at the customer's request.

## Context

The reviews for the W7 gate (`docs/waves/W7/`) found a set of small faults in what stands around a mission: its menus, its recording and the files of a mission built by the player. This note decides the ones that needed a decision. Each section names the finding it answers. The editor's three (the checkpoint button's label, the checkpoint kept when another mission is opened, and a checkpoint reached after an event set off by hand) are addenda to `0071`.

## Decisions

### Own missions and own campaigns lie in folders of their own (`arkitektur-kampanj.md` 6; `0074` "left"; `0071` question 1)

`0071` saved the player's own missions under `missions/` among the player's files, and `0074` the own campaigns under `campaigns/`: the folder names the game's own have among its files. A shipped mission saved as one's own under its name then had the path of the shipped one, and a path is all that names a mission in the progress (`framsteg.json`), in a recording's setup line and in a campaign's entries. `0074` let the game's file win in the campaign tool and left the rest as a question.

- **The player's own missions lie under `uppdrag/` and the own campaigns under `kampanjer/`,** as the own levels lie under `banor/` against the game's `levels/` since W5. No folder of the player's files has the name of a folder of the game's, so a path names one file, and says whose it is.
- **The three names stand together** (`GameFlow.OWN_LEVELS`, `OWN_MISSIONS`, `OWN_CAMPAIGNS`), and a test holds them apart from the folder of every file the game ships with: its levels, its campaigns, the missions they list and those missions' levels.
- **The campaign tool offers an own mission whatever its file is called.** The rule of `0074`, "an own file under a path the game has is the game's here", has nothing left to decide and is gone.
- **No migration of the player's files.** Own missions and own campaigns came in W7, and no one outside the project has files from W7: the wave has not passed its gate and nothing of it has been given out. A file a builder of the project saved under `missions/` or `campaigns/` in their own files during W7 is no longer listed; it is moved by hand to `uppdrag/` or `kampanjer/`, and a campaign among them that names an own mission is edited to name it under `uppdrag/`.
- **`HomeFiles`, frozen at W5 (`0064`), is unchanged:** the folders are names the game passes to its four methods.
- **`format.api` changes in its Javadoc only:** `MissionDef` and `CampaignDef` say where a file of each lies among the game's files and among the player's own. The formats do not know the folders; nothing they read or refuse changes.
- **The word `uppdrag` in the code** is let stand by the rule against Swedish interface text in the code (`archtest`, `SwedishLiterals.EXEMPT`), with its reason: it is a folder's name, the same in every language, as `banor` is. `banor` and `kampanjer` needed no line there only because the interface's texts do not happen to hold those words.

**What the tests show:** `OwnFoldersTest` (the three folders are none of the game's, read from the game as it ships); `EditorCampaignTest.aShippedMissionSavedAsOnesOwnUnderItsNameHasAPathOfItsOwnAndBothGoInACampaign` (the test campaign's `missions/prov.json` opened and saved as one's own under the name `prov` gives `uppdrag/prov.json`, nothing of the player's has the game's path, the file list shows both, the campaign tool offers both, and a campaign saved with both names both). Both were written first and seen to fail. Every test that saved or planted an own mission or campaign follows the new names (`EditorCampaignTest`, `EditorMissionTest`, `EditorWindowTest`, `EditorPanelFitTest`, `ListsFitTest`, `MissionFormsTest`, `CheckpointPlayTest`, `TestPlayPanelTest`, `TextWalkTest`, and `RenderProbe`'s long campaign).

**Left:** the game still does not read own missions or own campaigns outside the editor (`0071` question 1, `0074` question 1). When it does, a win of `uppdrag/x.json` and a win of `missions/x.json` are two entries of the progress.

## Questions for the customer

1. **The folder names** of the player's own files are Swedish (`banor/`, `uppdrag/`, `kampanjer/`) and the game's own are English (`levels/`, `missions/`, `campaigns/`). That is what keeps them apart. Are the names wanted, or others?
