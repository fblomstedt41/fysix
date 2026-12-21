# Release 1.0: gate report

Date: ______. Commit: ______ (the release candidate; the tag `v1.0.0` is set on it after the signature). Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is not passed.** It is passed when the customer has approved the closing list and signed below. This one gate replaces the signatures of the wave gates W0 and W2–W9b, and closes the open questions of W1's passed gate (`docs/adr/0131`). No wave tags are set; the tag `v1.0.0` holds.

## What the release holds

- **Fysix 2, version 1.0.0**, for macOS on Apple silicon: `Fysix2-1.0.0-macos-arm64.zip` with the program (its own Java), the player's handbook in Swedish and English, the licences (`LICENSE`: "© 2026 Fysix 2", all rights reserved; third-party licences) and the release notes (`docs/release/1.0/versionsanteckningar.md`). The zip's SHA-256: ______.
- **Waves W0 to W9b**, everything built, on `main` in one folder (`docs/adr/0122`), with the release's own work: the streams A–D of the plan, merged in that order.
- **Not in 1.0**, by the customer's word of 2026-12-21: the network (W10, 22 requirements and FX_R17.16, `planerad`) and Windows and Linux (FX_R18.26 and FX_R04.31, `Senare`).
- **The requirements** at the release candidate: ______ in all; `klar` ______, `planerad` ______, `Senare` ______, `struken` ______, `pågår` 0 (`grep -c "status: pågår" docs/krav/krav.yaml`).
- **Every open question** of the waves is decided in `docs/adr/0131`. What only a person can judge is on the closing list, `docs/release/1.0/beslut.md`.

## The automatic evidence

Run by the integrator in a clean worktree outside the editor, on the release candidate. Placeholders until then.

| Suite | Command | Commit | Result |
|---|---|---|---|
| Every test, the render tests among them | `./gradlew check --rerun-tasks` | | |
| Bot matches over game time | `./gradlew soak` | | |
| Step time, memory | `./gradlew perf` | | |
| Bots and balance | `./gradlew :ai:slowTest` | | |
| Missions and scripted pilots | `./gradlew :client-core:slowTest` | | |
| The physics lab | `./gradlew labb` | | |
| The real window, 60 s | `./gradlew :desktop:smoke` | | |
| The package from an empty home folder, start time (FX_R19.04) | `./gradlew :desktop:packageCheck` | | |
| The release zip | `./gradlew :desktop:releaseZip` | | |
| The frame time, nothing else running (FX_R19.01, `docs/adr/0131` REL.17) | `./gradlew :desktop:frameTime` | | |
| The requirement register | `./gradlew kravGenerate kravCheck` | | |
| The reference images rendered twice, equal | `./gradlew :client-gdx:renderProbe` (twice) | | |

## The reviews

| Reviewer | Report | Verdict |
|---|---|---|
| `kravrevisor` | | |
| `arkitekturvakt` | | |
| `flyglabb-domare` | | |
| `bildgranskare` | | |
| `spelprovsledare` | `docs/release/1.0/spelpass.md` | |

## The human check

1. **The play session**, `docs/release/1.0/spelpass.md` (written later): 30–45 minutes on the release candidate's package, started from Finder; yes or no answers. Its answers are part (a) of the closing list.
2. **The closing list**, `docs/release/1.0/beslut.md`: part (a), what the customer answered in the play session; part (b), what the customer accepts "utan egen kontroll".

Every requirement whose `manuell:` line points here is closed by one of the two. What the customer remarks on in the play session is fixed in one round; what does not fit is named in the release notes as known.

## The wave gates this gate replaces

| Wave | Gate report | Before this gate |
|---|---|---|
| W0 | `docs/waves/W0/grindrapport.md` | Human check answered; not tagged |
| W1 | `docs/waves/W1/grindrapport.md` | Passed 2026-11-28; open questions left |
| W2–W9b | `docs/waves/W2/grindrapport.md` … `docs/waves/W9b/grindrapport.md` | Not signed |

## The customer's approval and signature

The rule (`docs/adr/0009`): an approval given in the chat may be written in by the builder only if

1. the question the customer answered is given here word for word, with the answer;
2. what is written covers no more than the answer, and points not expressly confirmed are written as unconfirmed;
3. what the customer accepts without having checked it is marked "utan egen kontroll";
4. the customer is told that it is written in, and where, and may object;
5. the rule of evidence (rule 1 in `CLAUDE.md`) is changed only on the customer's word, quoted.

Silence, a general "go on", or the builder's own judgement is never an approval.

| | |
|---|---|
| The question put to the customer, word for word | |
| The customer's answer, word for word | |
| Approved without own check (`utan egen kontroll`) | |
| Not covered by the answer (unconfirmed) | |
| Played by | |
| Date | |
| Build (commit, tag) | |
| Signature of the customer | |
