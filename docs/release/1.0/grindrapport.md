# Release 1.0: gate report

Date: 2026-12-21, and 2026-12-22 for the second candidate. Commit: `9fe3ac84` (the second release candidate: the game named Fysix, `docs/adr/0138`; the first was `c64ec9ef`, the code of `0216bdc0` with the lab screen's new reference; the tag `v1.0.0` is set on the final commit after the signature). Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is not passed.** It is passed when the customer has approved the closing list and signed below. This one gate replaces the signatures of the wave gates W0 and W2–W9b, and closes the open questions of W1's passed gate (`docs/adr/0131`). No wave tags are set; the tag `v1.0.0` holds.

## What the release holds

- **Fysix, version 1.0.0** (named so by the customer, `docs/adr/0138`; first built as "Fysix 2"), for macOS on Apple silicon: `Fysix-1.0.0-macos-arm64.zip` with the program (its own Java), the player's handbook in Swedish and English, the licences (`LICENSE`: "© 2026 Fysix", all rights reserved; third-party licences) and the release notes (`docs/release/1.0/versionsanteckningar.md`). The second release candidate's zip, built from `9fe3ac84`: 47.3 MB, SHA-256 `6a7b55fb3edf86d0fd1139409c332c016ef6076dc839c3ade58fbda2dcdd5b2b` (the first's, `Fysix2-1.0.0-macos-arm64.zip` from `c64ec9ef`: `75fe0650e7d5612cc6d1c480e97299400bf319e8dafba09e8190e79b91f70204`); the released zip is built again from the tag and its SHA-256 written in the release notes.
- **Waves W0 to W9b**, everything built, on `main` in one folder (`docs/adr/0122`), with the release's own work: the streams A–I of the plan (A–F built, G moved the last feel values, H fixed the reviews' findings, I wrote the tests the audit found missing).
- **Not in 1.0**, by the customer's word of 2026-12-21: the network (W10, 22 requirements and FX_R17.16, `planerad`) and Windows and Linux (FX_R18.26 and FX_R04.31, `Senare`).
- **The requirements** at the release candidate: 416 in all; `klar` 345, `planerad` 25 (W10 23, `Senare` 2), `struken` 4, `pågår` 42: the 40 with a `manuell:` line here, closed by the human check; FX_R07.03, which follows its part FX_R07.03.15 (one of the 40); and FX_R19.04, until the start check passes on a quiet machine. After the customer's approval: `pågår` 0 (`grep -c "status: pågår" docs/krav/krav.yaml`).
- **Every open question** of the waves is decided in `docs/adr/0131`. What only a person can judge is on the closing list, `docs/release/1.0/beslut.md`.

## The automatic evidence

Run by the integrator in a clean worktree outside the editor, on the release candidate (`scratchpad/rc.sh`, 2026-12-21 16:31–22:00). The machine was heavily loaded the whole time, by programs outside the project (the editor's Java language server, Spotlight's indexing, another project's build): load averages 30–165 on 8 cores. The suites that count work were not disturbed by it; the three that measure time were, and are run again on a quiet machine before the signature.

| Suite | Command | Commit | Result |
|---|---|---|---|
| Every test, the render tests among them | `./gradlew check --rerun-tasks` | `0216bdc0` | 2,203 tests, 1 failure: `lab-screen.png`, the lab panel's count of values (147 → 153, the six camera values of ADR 0137). bildgranskare approved the new picture; reference in `c64ec9ef`; `:client-gdx:renderTest --rerun-tasks` at `c64ec9ef`: 85 tests, 0 failures |
| Bot matches over game time | `./gradlew soak` | `0216bdc0` | 1,000 duels, 17.1 million steps (39.6 h of game time), problems 0; W8's 1,760 team matches and 1,920 class duels, problems 0 |
| Step time, memory | `./gradlew perf` | `0216bdc0` | Step 1.807 ms on average at level A and B's full load, 1.820 ms with eight live waves (at most 4 ms, FX_R19.02); 20,000 particles 1.346 ms a frame (FX_R05.01.03); 1,556 bytes a step with 2,244 more objects, −0.33 per object (FX_R18.17) |
| Bots and balance | `./gradlew :ai:slowTest` | `0216bdc0` | In `check`: 14 tests, 0 failures |
| Missions and scripted pilots | `./gradlew :client-core:slowTest` | `0216bdc0` | In `check`: 3 tests, 0 failures |
| The physics lab | `./gradlew labb` | `0216bdc0` | 123 of 123 requirements, 6 of 6 guide values |
| The real window, 60 s | `./gradlew :desktop:smoke` | `0216bdc0` | A bot duel for 60 s, 53 frames a second, warnings and errors 0; the duel drawn 0.29 s after its key (at most 2 s); the menu at 8.41 s under load (see the start check) |
| The package from an empty home folder, start time (FX_R19.04) | `./gradlew :desktop:packageCheck` | `0216bdc0` | Run 1, load 59: menu at 7.78 s, failed. Run 2, load 27: **passed**, menu at 4.32 s, warnings 0; the self-checks of native code and unused entries passed |
| The release zip | `./gradlew :desktop:releaseZip` | `c64ec9ef` | The zip built, 47.3 MB, SHA-256 above; its own start check from the unpacked zip at load 54: menu at 5.62 s, failed. **To run again on a quiet machine** |
| The frame time, nothing else running (FX_R19.01, `docs/adr/0131` REL.17) | `./gradlew :desktop:frameTime` | `0216bdc0` | Not with nothing else running: at load 69, 2.30 % of frames over 16.7 ms; at load 61, 5.26 % (at most 1 %); 111 frames a second on average, the match's work 3.98 ms a frame. **To run again on a quiet machine** |
| The requirement register | `./gradlew kravGenerate kravCheck` | `c64ec9ef` | 416 requirements, 345 done, 374 cited by tests |
| The reference images rendered twice, equal | `./gradlew :client-gdx:renderProbe` (twice) | `1ef6050e` | Byte-identical; the 28 changed images approved (`docs/release/1.0/bilder.md`), golden commit `716a3bbe`; `lab-screen.png` from the release candidate, `c64ec9ef` |

### The second release candidate: the name Fysix

Run by the integrator in the same clean worktree, 2026-12-22 00:00–00:12, at load 10–50. The rename (`docs/adr/0138`) changed texts, the program's and the zip's names, the bundle and the player's folder; no simulation, bot, format or tuning code. So the suites that measure those (`soak`, `perf`, `labb`, the slow tests) are carried over from the first candidate; `check` runs again in the push hook.

| Suite | Command | Commit | Result |
|---|---|---|---|
| The reference images | `./gradlew :client-gdx:renderTest --rerun-tasks`, then `:client-gdx:renderProbe` compared byte for byte | `f1a9c60c` | 85 tests, 1 failure: `game-menu.png`, the title "FYSIX 2" → "FYSIX"; the other 56 references identical. bildgranskare approved (`docs/release/1.0/bilder.md`); reference in `d5ef03de` |
| The real window, 60 s | `./gradlew :desktop:smoke` | `9fe3ac84` | A bot duel for 60 s, 65 frames a second, warnings and errors 0; the duel drawn 0.05 s after its key; the menu at 7.81 s under load |
| The package from an empty home folder (FX_R19.04) | `./gradlew :desktop:packageCheck` | `9fe3ac84` | At load about 22: menu at 5.49 s, **failed**; warnings 0 |
| The release zip | `./gradlew :desktop:releaseZip` | `9fe3ac84` | `Fysix-1.0.0-macos-arm64.zip` built, 47.3 MB, SHA-256 above; it holds `Fysix.app`, `Handbok.html`, `Handbook.html`, `LICENSE.txt`, `Licenses/` and `Release notes.html`. Its own start check from the unpacked zip: **passed**, menu at 4.05 s, warnings and errors 0 |

The start check passed from the zip and failed from the package image minutes before, at a higher load; FX_R19.04 still waits for a run on a quiet machine, as does the frame time.

## The reviews

| Reviewer | Report | Verdict |
|---|---|---|
| `kravrevisor` | `docs/release/1.0/kravrevision.md` | 75 open requirements audited, 54 faults planted by the auditor itself; every one shown whole is `klar`; FX_R02.13 and FX_R04.15 closed afterwards by the tests the final audit proposed, each failing its fault |
| `arkitekturvakt` | `docs/release/1.0/arkitektur.md` | Nothing to fix before release; 5 should-fix and 7 notes, all handled (its last section) |
| `flyglabb-domare` | `docs/release/1.0/flyglabb.md` | Nothing moved that should not; 5 notes, handled by stream H |
| `bildgranskare` | `docs/release/1.0/bilder.md` | 29 images approved, none rejected; notes N38–N41 |
| `spelprovsledare` | `docs/release/1.0/spelpass.md` | The play session written: six parts, yes or no answers, each naming its requirements |

## The human check

1. **The play session**, `docs/release/1.0/spelpass.md`: 30–45 minutes on the release candidate's package, started from Finder; yes or no answers. Its answers are part (a) of the closing list.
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
