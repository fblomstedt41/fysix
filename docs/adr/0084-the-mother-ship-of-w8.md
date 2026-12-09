# 0084 The mother ship of W8

**Status:** being written. 2026-12-09. Wave W8, part C. Changes `format.api` (ship format 5: `ShipDef.mother`, `MotherDef`, `PartDef`; level format 8: `LevelDef.motherShips`, `MotherShipDef`; tuning format 8: `camera.fightDistance`; `MissionFields.isPart`), `sim.api` (`WorldView.motherShips()`, `MotherShipState`, `FreeBodyState.Kind.PART`), `editorcore.api` (`ObjectKind.MOTHER_SHIP`) and `clientcore.api` (`EditorSession.Tool.MOTHER_SHIP`). Written in English at the customer's request.

## Context

W8's plan brings "moderskepp i delar, med kameran som zoomar ut inför det", and as its automatic proof for it: the camera frames a mother ship within fighting distance. The requirements: FX_R03.12 (a mother ship of parts, each with its own hull, destroyed one by one), FX_R07.03.17 (the mother ship as a level object: parts, weapons, behaviour), FX_R12.08 (it moves sluggishly, its turrets aim one by one, it launches fighters, it changes behaviour as parts are lost), FX_R08.04 (the camera zooms out to show the whole of an enemy ship five times one's own length within fighting distance), and, as Kan, FX_R07.12 (a large ship's own weak gravity) and FX_R03.13 (a mother ship flown by two players).

## Decisions

The sections below are filled in as the part is built.
