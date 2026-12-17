# 0111 W9b is built as the plan proposes

**Status:** in force. 2026-12-17, wave W9b, its start. Written in English at the customer's request. Changes no code, no `api` package and no file format.

## Context

`0107` put the eight Kan requirements in a wave of their own, W9b, after W9's gate and before W10. The plan's section "W9b De åtta Kan-kraven" (`docs/genomforandeplan.md`) is the builder's proposal and says it waits for the customer's word.

On 2026-12-17, with W9's gate waiting for the customer's playtest, the builder proposed in the session to build W9b meanwhile, on a branch of its own from `w9`, so that the build the customer plays for W9 does not change. The builder wrote that it would build the section as it stands and gather the customer's changes afterwards. The question and the answer are copied word for word below, as `0009` asks.

**This answer is not a signature.** No human check is signed by it, no requirement is set to `klar` by it, and no line "godkänt av" is written from it.

## The answer

> Q: "Ska jag börja bygga W9b enligt planens förslag?"
>
> A: "ja, bygg W9b"

- **Decides:** W9b is built now, on the branch `w9b` from `w9`, with the plan's section as it stands: its goal, its eight deliveries, its proof for each kind, and its human check.
- **Does not decide:**
  - W9's gate. It still waits for the frame time on a quiet machine, the playtest and the signature.
  - Any detail the section leaves open. Each part's note in `docs/adr/` gives the builder's choice for such a detail, marked as the builder's, for the customer to change.
  - Whether the section's human check is the right one. It is carried as written, and the customer may change it at W9b's gate.

## The parts

The builder builds the wave in eight parts, one at a time, each on a branch from `w9b` with its own note and reviews, merged when its reviews are answered. The order goes from what touches least to what touches most, so that the format's version moves as few times as the parts allow:

| Part | Requirement | Touches |
|---|---|---|
| A | FX_R03.14, side thrusters that turn the ship | `sim`, the ship classes |
| B | FX_R06.12, a mode with only lasers where one hit destroys | the rule sets, `sim` |
| C | FX_R06.11, a shield in directions, put out one by one | `sim`, the formats, the HUD |
| D | FX_R07.03.15, wormholes | the level format, `sim`, the editor, the picture |
| E | FX_R07.07, terrain worn away | the level format, `sim`, the picture |
| F | FX_R03.13, a mother ship flown by two | `session`, the controls, `sim` |
| G | FX_R11.20, an editor for ship shapes and classes | `editor-core`, the client |
| H | FX_R12.05, bots that sling round bodies and shoot curved shots | `ai` |

The order is the builder's choice.

The builder told the customer in the session that the answer is recorded here.
