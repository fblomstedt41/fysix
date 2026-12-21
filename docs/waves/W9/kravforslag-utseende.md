# W9: proposed requirement wording after the new look

2026-12-20. Written in English at the customer's request; the requirement texts are in Swedish, as `docs/krav/krav.yaml` has them.

**Nothing here is in force.** These are the builder's proposals, as the approved plan's step 6 says (`docs/waves/W9/utseende-2/plan.md`): "Förslag till ändrad lydelse (till exempel "som mätare") läggs fram för beställaren och förs inte in utan besked." No requirement in `krav.yaml` has been changed. Each proposal waits for the customer's answer, and an answer is written into `krav.yaml` only as the customer gives it.

## Why

On 2026-12-20 the customer chose a new look: typeface 5 and sketch B, the cockpit (`docs/adr/0123`). It is built in `0124` to `0129`. Three requirements describe content that is still there but say nothing of how it is shown. The menus' requirement names the screens but not what the customer found missing in them.

The present wording is not broken by the new look. Each proposal only makes a requirement say what the customer chose, so that a later change cannot quietly undo it.

## The proposals

### 1. FX_R16.01, the display (status `klar`)

- **Now:** "HUD ska visa skrov, sköld, energi, bränsle, fart, valt vapen med ammunition, liv eller poäng och aktuellt mål."
- **Proposed:** "HUD ska visa skrov, sköld, energi och bränsle som mätare med siffra, och fart, valt vapen med ammunition, liv eller poäng och aktuellt mål."
- **Shown by:**
  - `HudLookTest.aShipInPlayIsReadOffTwoDialsWithTheirNamesAndItsOtherLinesStayText`: two dials, each with two rings and their numbers, for the hull, the shield, the energy and the fuel. It uses made-up values.
  - `GameViewTest.theDrawnDisplayReadsTheShipsHullShieldEnergyFuelSpeedMassAndAcceleration`: in a real duel, after fuel burnt, energy spent and the hull hit, the dials' numbers are the ship's own, and so are the speed, the mass, the acceleration and the weapon (round 4's B1).
  - `TextWalkTest` shows only that a dial's line is not also written out as text. It does not read the dial's values.
- **Open for the customer:** the plan named lives as small ships. They are a line of text in the display (round 4's N7).

### 2. FX_R08.14, the radar (status `klar`)

- **Now:** "En radar ska visa kroppar, väggar, skepp och mål utanför bilden, och pilar i bildens kant ska peka mot närmaste mål och närmaste fiende."
- **Proposed:** "En rund radar ska visa hela banan med kroppar, väggar, skepp och mål, det egna skeppet märkt, och pilar i bildens kant ska peka mot närmaste mål och närmaste fiende."
- **Shown by:** `RadarAndMapLookTest` (round screen, the whole level inside the rim). **Not shown:** "det egna skeppet märkt". On the radar the own ship is the same mark as the others, in the player's colour (round 5's N11). If the customer wants this part, it needs building and a test first. Until then the status would be `pågår`.

### 3. FX_R16.08, the map view (status `klar`)

- **Now:** "En kartvy ska visa hela banan med kroppar, banor, mål och den egna positionen."
- **Proposed:** "En kartvy ska visa hela banan med kroppar, banor, mål och den egna positionen, inom en ram och med en teckenförklaring."
- **Shown by:** `RadarAndMapLookTest` (the frame, and the legend's words under the field).
- **Open for the customer:** the legend names body, wall, goal and you. It does not name orbits, other ships or doors (round 5's N14).

### 4. A new requirement for what the customer missed in the menus

- **Now:** FX_R16.04 names the screens: "Menyerna ska omfatta huvudmeny (Spela, Editor, Inställningar, Avsluta), val av läge, bana, skepp och utrustning, paus och resultat." It says nothing of the three faults the customer named: "bara en textlista", "för mycket på en skärm", "svårt att se vad som är valt".
- **Proposed, as a new ID (FX_R16.21, Bör, W9, ursprung Önskemål):** "Menyerna ska visa den valda raden tydligt, dela uppställningen i matchen och ett kort per spelare, visa tabeller i kolumner och visa en bild av vald bana eller valt skepp."
- **Shown by:**
  - `MenuLookTest`: the selected row in a lit band, and the setup's match and players on cards of their own;
  - `ResultsTableTest` and `TableTest`: columns;
  - `SetupPreviewTest`: the picture.
- Whether the menus now look thought through and good can only be judged by the customer. The status would be `pågår` with `manuell: docs/waves/W9/grindrapport.md` until the customer has said so.

## Not proposed

- **FX_R16.16** (the interface in the game's style) and **FX_R16.17** (a free font with å, ä, ö) already cover the look and the typeface. Both are `pågår`.
  - FX_R16.17's wording needs no change for Audiowide. The game gives its digits one width (`TextMetrics`, `0124`); the font's own digits differ, from 5 px for "1" to 14 px. Its licence ships and is named in the credits (`CreditsTest`).
  - Whether it is sharp at every text size is still the human check's.
- **FX_R13.02** (a results screen after every match) is unchanged in content.
