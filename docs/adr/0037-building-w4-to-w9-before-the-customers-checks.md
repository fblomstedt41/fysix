# 0037 Building W4 to W9 before the customer's checks

**Status:** in force. 2026-12-01. Changes the working method in `genomforandeplan.md` (each wave closes with a gate the customer signs) for W4–W9. Written in English at the customer's request.

## Context

The W2 and W3 human checks are unanswered. The W2 gate report asked whether the builder's reading of "bygg klart allt" was right: that the waves are built on without waiting for the customer at each gate. After the requirements audit of 2026-12-01 (`docs/krav/audit-2026-12-01.md`), the builder told the customer that seven waves remain (W4–W10). The builder also said the audit's catch-up work in W0–W3 should come before W4. The builder's message ended:

> Besides the new waves, there's catch-up work in W0–W3: the 40 requirements the audit set back to in progress need tests, plus the crash fix. I'd do that before W4, so new work isn't built on gaps.

The customer answered in the chat on 2026-12-01:

> Perfekt, kör alla waves med validering och verifiering, och commits, så verifierar jag manuellt som människa när du kört klart. Vi kan avvakta med w10.

## Decision

- **The builder first does the audit's catch-up work, then builds W4 to W9 in order.** It does not wait for the customer between waves.
- **Each wave is built and checked as before:**
  - tests first;
  - commits that pass `quick`;
  - the full gate suite;
  - every review agent;
  - a gate report.
- **No gate is passed.** Each gate report keeps its human check and signature line open. The customer checks the waves by hand when the builder is done.
- **W10, network play, waits.**

**What the answer does not cover**, so it stays unconfirmed:
- whether the W2 and W3 human checks pass;
- the customer's decisions in the W1–W3 gate reports and in the audit;
- the chapter 21 deviations.

Where the builder must choose before the customer has answered, it writes down the choice as its own, not the customer's. It also lists that choice for the customer.

## Consequences

- Six waves are built on W2 and W3, which no human has checked. A playtest that rejects something in them may cost rework in later waves.
- Requirements that only a human check can close stay `pågår` until the customer has checked them.
- `wave-2` to `wave-9` stay unset until the customer has signed.
