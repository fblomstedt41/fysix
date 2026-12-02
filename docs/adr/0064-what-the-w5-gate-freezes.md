# 0064 What the W5 gate freezes

**Status:** in force once the customer signs the W5 gate. 2026-12-02. Wave W5, after the gate's reviews (`docs/waves/W5/`). No `api` signature changes; Javadoc in `sim.api`, `format.api` and `clientcore.api` corrected. Written in English at the customer's request.

## Context

The gate's architecture review (`docs/waves/W5/arkitektur.md`) asked for a decision on what this gate freezes, as `0055` did for W4. It made two conditions:

- **D1:** level format 5 must refuse what the simulation cannot hold, before it is frozen. Tightening a frozen format later would need format 6. This is done in `0052`'s addenda of 2026-12-02. The second answers the review's second round (D3): every number is bounded to 1,000,000 either way, since a finite number whose square overflows still turned ships to NaN. The third round's addendum adds the small end (D6): a number other than zero is at least 0.000001 either way, and a whole-number field takes no fraction.
- **D2:** the documents and the Javadoc must say what the code does. This is done in the same commit as this note.

## Decisions

**Frozen at this gate**, once the customer signs it. Later waves change a frozen item only by a new version with a migration and a file in the old version, or by what `0034` counts as additions.

| Item | What exactly | A later change means |
|---|---|---|
| Level format 5 | **Fields:** every field as at the gate, including `description`, `builder`, `edge`, `drag`, `fuel`, `modes`, `gravityRole`, `minView`, `maxView`, the wall's `material`, `gravityPoints`, `pads`, `zones` and `gates`.<br>**Value lists:** `EDGES`, `FUELS`, `MODES`, `ROLES` and `PadDef.SERVICES`.<br>**Bounds:** those of `LevelChecks`, among them a field of at most 200,000 e each way, no number beyond 1,000,000 either way, and none but zero below 0.000001 either way (`0052`). Both are the builder's choice; the customer's signature accepts them unless the customer says otherwise. | A new value in a list is a change, since an older game would refuse it. W6's objects, W7's zone triggers and any new mode therefore mean level format 6. |
| Tuning format 5 | 84 names: the 77 of `0055` and `fuel.engineRate`, `fuel.scarceShare`, `edge.softPush`, `pad.fuelRate`, `pad.repairRate`, `race.respawnPenalty` and `race.lostTime` | Version 6 |
| Ship format 3 | `equipment` by name with its mass, and `magazines` by weapon | New equipment (W8) means version 4 |
| Records format 1, profiles format 1 | Both live in the player's directory, which an update must not break (FX_R19.09) | Progress in missions (W7, `0061`) means profiles format 2, with a migration |
| Weapon format 2 | As `0055` froze it. `0060` let `ammoCost` be a whole number of rounds where it had to be 0. Every file that was valid still means the same, so this widened the format rather than changed it, and the version stays 2. Since the gate's third round, every format reads a whole-number field strictly: a fraction there, `3.5` or `3.0` alike, is refused, where it was cut to its whole part (`0052`). No shipped file held one. | Version 3 |
| `sim.api`, W5's additions | `MatchSetup` and its modes (`DUEL`, `RACE`, `RACE_FIRST`), `Pilot.rounds`, `ShipStatus` (equipment, rounds, mass, acceleration), `RaceStatus`, `Ability.item`, `GatePassed`, `EquipmentChanged`, `DamageCause.ZONE`, `WorldView.race` and `gates`; and `Respawned.spawn` may be −1 (`0054`) | New modes, events and queries are additions |
| `HomeFiles` | Its four methods, as their Javadoc now says. This is the boundary every file of the player's passes. | A new method is an addition; a changed meaning is not |
| The contract of `Simulations.check` | For any level, it returns a list of problems and does not throw (`0052`) | — |

**Not frozen:**

- **`editorcore.api` and `EditorSession`.** `0058` says they are not frozen, and W7 adds goals, events and missions to both the check and the document.
- **`GameSession` with its `Environment`, and `LabSession`.** They have changed in every wave.
- **`Bot` and `Bots`.** W6 builds the bots.
- **Texts format 1 and its keys.** They are the game's own files, not the player's, and `TextKeysTest` guards them.
- **`InputMapper`, `Action` and `MenuKey`.** The W3 freeze (`0034`) stands, in the form `0059` gave it.

## Consequences

- **W6 changes level format 5 at once.** The W6 branch built before the gate (objects, `0062`) brings level format 6 and tuning format 6, each with a migration from 5. Bringing that branch in after the gate is what this note allows, on one condition: the merge keeps every fix of this gate. That branch split off before them, without the bounds, the number walk and `race.lostTime`. `0062` lies on that branch and comes with it.
- **Known limits of a frozen item**, listed in the gate report as open:
  - **`HomeFiles.setAside`** returns the name the file would have had even when the move fails. The program logs the failure. The menu still says the file was set aside, and a later save may write over it. This is the architecture review's N6.
  - **`HomeFiles.read`** gives no bytes for a file that is there but cannot be read, so the game treats it as broken. The Javadoc now says so.
- **What the review proposed and this note does not decide:**
  - letting the hook treat format code outside `api` as a format change (N2);
  - building the archtest's module lists from `settings.gradle.kts` (N8);
  - confining reflection to named classes (N4).

  These are build rules, for a later wave. Until then they hold by discipline, as N2 says.
