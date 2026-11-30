# 0036 What the W3 gate review changed

**Status:** in force. 2026-11-30. Wave W3. Changes two points in `0034` (`RenderStage` is not frozen; the duel's reference sum) and corrects an example in `0023`. No interface or file format changes. Written in English at the customer's request.

## Context

The W3 gate review at `974ce11` (`docs/waves/W3/`) found, among other things:

- **Telemetry B4.** Since `58466ee` the bot backed away from every ship nearer than 300 e, without firing. It was meant for a landed target in Grottan (telemetry B3), but it also made two bots circle each other over Månringen's planet: 34 of 1,000 soak matches ran out of time, against none before.
- **Physics N16 and playtest F1.** A ship resting on another, or at the bottom of a pile, made a crash sound in every step and a landing sound in every other step. With two ships in a pile all 32 voices were taken, and engines and shots elsewhere went silent.
- **Architecture B2 (b).** `0034` froze `RenderStage` and said that W9's glow would be two stages, each reading the previous one. `0007` had said a chain of such stages cannot express a glow: when the second stage runs, the sharp image is in the buffer it draws into. `0034` did not say why it now could.
- **Physics N7.** `0023`'s example of crash damage at 300 e/s is wrong.

## Decisions

- **The bot backs away only from a landed target.** A target in flight it fights at any distance, as before `58466ee`. The duel's reference sum (`MatchDeterminismTest`, one minute between two bots on Månringen under Modern) is now `0x67d26a5ea75034a6`, in place of `0x80c01b845523e324` in `0034`; the bot was changed on purpose.
- **Quiet bumps between ships are not heard**, as quiet contacts with walls and bodies already were: a `ShipsCollided` slower than 20 e/s makes no sound. **A ship that lands again within a second of its last landing is not heard again.** Both are in `AudioDirector`; the simulation's events are unchanged.
- **`RenderStage` is not frozen at the W3 gate.** It stays a draft until the glow is built in W9, as `GamepadState` does. W9 decides then whether a stage may own targets of its own. `RenderPipeline.InterfacePainter` stays frozen as `0034` says.
- **The example in `0023` is corrected here, not in `0023`:** two fighters meeting at 300 e/s each lose their whole shield and 18.3 hull, not "half a shield and some hull" (the physics judge, `docs/waves/W3/flyglabb.md`, N7). The damage rule in `0023` is right; only the example was wrong.

## Consequences

- In the soak at the same seeds, 1 match of 1,000 runs out of time, against 34. Månringen duels last 96 s on average, against 131. 616 matches are decided, against 609 (`build/soak/rapport.md`).
- Telemetry N11 is open again: with the old bot and the new collisions, two ships stayed touching for 110 s in one soak match. The standoff hid it; with this change it may come back. The soak does not yet measure it.
- A ship at the bottom of a pile still flips between landed and not landed in the simulation. Only the sound of it is held back. Whether the simulation should keep it landed is left to the physics judge (`docs/waves/W3/grindrapport.md`).
- A pile is quiet. A real bump, 20 e/s or more, is heard as before, and so is a landing after a second or more in the air.
