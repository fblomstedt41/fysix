# Release 1.0: gate report

Date: 2026-12-21, and 2026-12-22 for the second candidate, the measurements on a quieter machine and the approval. Commit: `9fe3ac84` (the second release candidate: the game named Fysix, `docs/adr/0138`; the first was `c64ec9ef`, the code of `0216bdc0` with the lab screen's new reference; the tag `v1.0.0` is set on the final commit after the signature). Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is passed, 2026-12-22.** The customer approved the closing list without a play session, "utan egen kontroll", and FX_R19.04 on its measurements; both answers are quoted word for word below. The start check and the frame time passed on `f45614ea` (the second release candidate's code with the README and the reports). This one gate replaces the signatures of the wave gates W0 and W2–W9b, and closes the open questions of W1's passed gate (`docs/adr/0131`). No wave tags are set; the tag `v1.0.0` holds.

## What the release holds

- **Fysix, version 1.0.0** (named so by the customer, `docs/adr/0138`; first built as "Fysix 2"), for macOS on Apple silicon: `Fysix-1.0.0-macos-arm64.zip` with the program (its own Java), the player's handbook in Swedish and English, the licences (`LICENSE`: "© 2026 Fysix", all rights reserved; third-party licences) and the release notes (`docs/release/1.0/versionsanteckningar.md`). The second release candidate's zip, built from `9fe3ac84`: 47.3 MB, SHA-256 `6a7b55fb3edf86d0fd1139409c332c016ef6076dc839c3ade58fbda2dcdd5b2b` (the first's, `Fysix2-1.0.0-macos-arm64.zip` from `c64ec9ef`: `75fe0650e7d5612cc6d1c480e97299400bf319e8dafba09e8190e79b91f70204`); the released zip is built again from the tag and its SHA-256 written in the release notes.
- **Waves W0 to W9b**, everything built, on `main` in one folder (`docs/adr/0122`), with the release's own work: the streams A–I of the plan (A–F built, G moved the last feel values, H fixed the reviews' findings, I wrote the tests the audit found missing).
- **Not in 1.0**, by the customer's word of 2026-12-21: the network (W10, 22 requirements and FX_R17.16, `planerad`) and Windows and Linux (FX_R18.26 and FX_R04.31, `Senare`).
- **The requirements** at the release candidate: 416 in all; `klar` 345, `planerad` 25 (W10 23, `Senare` 2), `struken` 4, `pågår` 42: the 40 with a `manuell:` line here, closed by the human check; FX_R07.03, which follows its part FX_R07.03.15 (one of the 40); and FX_R19.04, until the start check passes on a quiet machine. After the customer's approval: `klar` 387, `pågår` 0 (`grep -c "status: pågår" docs/krav/krav.yaml`).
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

The start check passed from the zip and failed from the package image minutes before, at a higher load; FX_R19.04 still waited for a run on a quieter machine, as did the frame time; both followed the same day (below).

### The measurements on a quieter machine, 2026-12-22

Run by the integrator in a clean worktree at `f45614ea`. The customer closed the old release candidate's app and Teams; the editor's Java language server and a background part of Teams kept running, and on the customer's answer "Avsluta Java och Teams" the integrator stopped both. The editor started its Java language server again at once, and it ran at 120–200 % of a core through the second frame-time run. So neither measurement is "with nothing else running"; both passed at a load that only makes them slower.

| Suite | Command | Commit | Result |
|---|---|---|---|
| The package from an empty home folder, start time (FX_R19.04) | `./gradlew :desktop:packageCheck` | `f45614ea` | 13:16, load 11.4 at the start and 14.2 at the end: **passed**, the main menu at 4.24 s (at most 5 s), 46 frames in 5.1 s, warnings and errors 0; the package's licences, icon, version and native code checked, every planted fault named |
| The frame time, run 1 (FX_R19.01) | `./gradlew :desktop:frameTime` | `f45614ea` | 13:17, load 13.9–16.0, on the external display: **over the limit**, 2.06 % of frames over 16.7 ms (at most 1 %), 111.8 frames a second, the full load held |
| The frame time, run 2 (FX_R19.01, FX_R05.01) | `./gradlew :desktop:frameTime` | `f45614ea` | 15:43, after the two programs were stopped, load 23.2 at the start and 11.4 at the end, on the built-in display, 1,920 × 1,080 pixels: **within the limit**, 0.18 % of frames over 16.7 ms (15 of 8,311), 138.5 frames a second, the longest 27.3 ms; level A 200 ships and rocks, level B 2,008–2,047 shots, level C 20,000 particles, 8 live waves; warnings and errors 0 |

The frame time counts run 2 as the proof: REL.17 (`docs/adr/0131`) asked for a run with nothing else running, and the customer accepted run 2 though it was taken under load (answer 3 below). Run 1 is written here because it failed, not left out. Run 2's report is kept at `docs/release/1.0/frame-time.md`.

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

The customer wrote "kör release" in the chat on 2026-12-22. Three questions followed, asked with fixed options in the chat.

| | |
|---|---|
| The question put to the customer, word for word | 1. "Releasen kräver ditt uttryckliga godkännande av stängningslistan docs/release/1.0/beslut.md: cirka 50 krav och omdömen som bara en människa kan avgöra (känsla, ljud, utseende, handkontroll med mera). Jag får inte godkänna den åt dig. Godkänner du listan?" (options: "Godkänner, utan spelpass", "Jag spelar först", "Nej")<br>2. "Kravet FX_R19.04 ("Spelet ska nå huvudmenyn inom 5 s och ladda en bana inom 2 s") står inte på stängningslistan och har inget test som visar det. Mätningarna: packageCheck i dag 13:16, menyn efter 4,24 s från tom hemkatalog (belastning cirka 11); röktestet 22 dec 00:06, duellen ritad 0,05 s efter tangenten. Godkänner du att FX_R19.04 stängs på de mätningarna, utan egen kontroll?" (options: "Ja, stäng den", "Nej, låt den stå")<br>3. "Bildtidskravet FX_R19.01 (och FX_R05.01 med delar) skulle visas av en mätning "med inget annat igång". Körning 2 i dag 15:43 gjordes med VS Codes Java-server igång (120–200 % CPU), belastning 23→11, och klarade ändå gränsen: 0,18 % långa bildrutor (gräns 1 %). Körning 1 vid 13:17 föll på 2,06 %. Godkänner du att körning 2 räknas som beviset, fast den gjordes under belastning?" (options: "Ja, körning 2 räknas", "Nej, mät på lugn dator"; asked after the requirement auditor found that run 2 was not run with nothing else running) |
| The customer's answer, word for word | 1. "Godkänner, utan spelpass"<br>2. "Ja, stäng den"<br>3. "Ja, körning 2 räknas" |
| Approved without own check (`utan egen kontroll`) | Every line of the closing list's part (b), `docs/release/1.0/beslut.md`; FX_R19.04 on its measurements; the frame time's run 2, taken under load, as the proof of FX_R19.01 and FX_R05.01 |
| Not covered by the answer (unconfirmed) | Everything the play session would have judged: how the game feels, sounds and looks to a person, the editor and the tutorial in a person's hands, several people at one computer, gamepads with real hardware. The release notes say so. The start time was taken at load 11–14, and the customer accepted FX_R19.04 on that measurement; that 60 fps holds with nothing else running is not measured |
| Played by | No one; the play session was not played |
| Date | 2026-12-22 |
| Build (commit, tag) | Measured at `f45614ea`; the tag `v1.0.0` is set on the commit that writes this approval in |
| Signature of the customer | Given in the chat by the answers above; written in by the builder (`docs/adr/0009`) |

### The requirements closed by the approval

- FX_R01.01: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R01.02: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R01.04: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R01.05: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R01.06: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R01.11: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R02.04: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R02.06: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R02.16: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R03.13: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R05.01: godkänt av Fredrik Blomstedt 2026-12-22 (utan egen kontroll; the frame time of run 2 above, 0.18 %, accepted under load by answer 3)
- FX_R05.01.01: godkänt av Fredrik Blomstedt 2026-12-22 (utan egen kontroll; the frame time of run 2 above, 0.18 %, accepted under load by answer 3)
- FX_R05.01.02: godkänt av Fredrik Blomstedt 2026-12-22 (utan egen kontroll; the frame time of run 2 above, 0.18 %, accepted under load by answer 3)
- FX_R05.01.03: godkänt av Fredrik Blomstedt 2026-12-22 (utan egen kontroll; the frame time of run 2 above, 0.18 %, accepted under load by answer 3)
- FX_R05.13: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R07.02: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R07.03.15: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R07.07: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R11.01: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R11.20: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R12.05: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R13.12: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R14.10: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R14.15: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R14.16: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R14.19: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R15.04: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R15.05: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R15.06: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R16.06: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R16.07: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R16.10: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R16.16: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R16.17: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R16.18: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R16.20: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R16.21: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R18.11: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))
- FX_R19.01: godkänt av Fredrik Blomstedt 2026-12-22 (utan egen kontroll; the frame time of run 2 above, 0.18 %, accepted under load by answer 3)
- FX_R19.04: godkänt av Fredrik Blomstedt 2026-12-22 (utan egen kontroll; the start check above, 4.24 s, and the duel drawn 0.05 s after its key in the smoke run of the second candidate)
- FX_R19.08: godkänt av Fredrik Blomstedt 2026-12-22 (på byggarens redovisning, utan egen kontroll; the closing list, part (b))

FX_R07.03, the umbrella of the level's objects, is `klar` with its last part FX_R07.03.15 (`docs/adr/0131`, REL.29).

## The release

The tag `v1.0.0` is set on `f6493eb0`. `./gradlew :desktop:releaseZip` from the tag, 2026-12-22 19:26: `Fysix-1.0.0-macos-arm64.zip`, 47.3 MB, SHA-256 `402d228fb603fbaa0075c9f933d22502af979ed3bdbc5fe70894b8878359650b`; the program reports `Fysix 1.0.0+f6493eb05a51`; its own start check from the unpacked zip **passed**, the main menu at 4.73 s, warnings and errors 0.
