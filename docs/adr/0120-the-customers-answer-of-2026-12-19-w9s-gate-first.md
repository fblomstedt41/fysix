# 0120 The customer's answer of 2026-12-19: W9's gate first

**Status:** in force. 2026-12-19, wave W9b, before the gate. Written in English at the customer's request. Changes no `api` package and no file format. It answers `0112`'s question 4, the W9b protocol's decision P2, so it decides when formats freeze. It changes the status column of `docs/arkitektur/granssnitt.md` for level format 10, tuning format 9 and bots format 5. Its way of working ("made on `w9` … merged into `w9b`") is replaced by `0122`: such a change is made on `main`. The order of the gates stands.

## Context

W9b's gate freezes ship format 6, rule format 2, level format 10 and bots format 5. Level format 10 is built on level format 9. Level format 9 belongs to W9, and so do tuning format 9, settings format 3, records format 2 and profiles format 2. W9's gate is not signed either. `0112`'s addendum of 2026-12-18 sets out the two orders and proposes that W9's gate comes first. The W9b protocol asks it as P2, first of the eleven decisions wanted before the gate (`docs/waves/W9b/spelprov.md`, section 9). The gate report says the same (`docs/waves/W9b/grindrapport.md`, "What the gate freezes, and when").

On 2026-12-19 the builder asked the customer in the chat, at the end of a summary of the W9b gate work. The question and answer below are copied word for word. This note follows `0009`:

- the question and the answer are given verbatim;
- nothing is read into the answer beyond what it covers, and the note says below what it does not decide;
- the customer is told in the chat that the answer is recorded here.

**The answer is no signature.** It signs no human check of W9 or W9b. It sets no requirement to `klar`. No line "godkänt av" is written from it.

## The answer

> Q: "En fråga, eftersom den avgör när formaten fryses: ska W9:s grind komma före W9b:s, som jag föreslår?"
>
> A: "ja, W9:s grind först"

The question named the proposal but did not repeat it. The customer accepted it on the builder's account, without checking `0112`'s addendum themselves (*utan egen kontroll*, `0009`).

- **Decides:**
  - W9's gate comes before W9b's. W9b's formats (ship 6, rules 2, level 10, bots 5) freeze only once W9's gate is signed, and then only when W9b's gate is signed.
  - The W9 versions W9b reads (level 9, tuning 9, settings 3, records 2, profiles 2) freeze at W9's gate, not at W9b's.
- **How the builder works under that order** (`0112`'s proposal, now in force on the builder's account): a change asked for at W9's gate is made on `w9`, in W9's versions, as W9's gate fixes have been. It is then merged into `w9b` before W9b freezes. If it touches level format 9, `LevelV9ToV10` and the version 10 files in the tree are brought up to it in the same merge.
- **Does not decide:**
  - Whether either gate passes. That still needs the customer's playtest and signature, W9's first.
  - The other ten decisions wanted before the W9b gate (C1, D4, E2, F1, G1, G4, G6, G9, H1, H3), or H5.
  - That the playtests must be played in that order. The protocols may be played in either order. Only the order of the signatures, and so of the freezes, is decided.
- **Settles:** `0112`'s question 4 and its addendum's "Nothing in it is decided until the customer answers question 4 below". It also settles the protocol's P2 and the gate report's "at the time decision P2 says". The architecture review's B3 (`docs/waves/W9b/arkitektur-grind.md`) asked for a paragraph saying which order holds. This note is that paragraph. The freeze note itself, with `granssnitt.md`'s frozen statuses, is written when W9b's gate is signed.

## Consequences

- `granssnitt.md`: the rows for level format 10 and bots format 5 now freeze at W9b's gate, after W9's. Tuning format 9 freezes at W9's gate.
- If W9b's gate is signed before W9's, despite this order, the W9b formats still do not freeze until W9's gate is signed.
- `w9` has had no commit since W9b branched from it (`f6249d33`). Nothing needs merging today.
