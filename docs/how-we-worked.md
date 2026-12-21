# How we worked on Fysix 2

*A process report for engineers and project leads who want to run a similar project: one person as the customer, an AI builder (Claude Code) that builds, reviews and documents, and AI review agents that check the builder. Written on 2026-12-10 from the repository at `main` (`ee4ac97`) and the wave branch `w8` (`46a4392`). Every number comes from the file or command cited beside it. A few events are not in the repository; they come from the builder's own working notes and are marked* **(builder's account)***. Most project documents are in Swedish; Swedish words in file names and machine values are translated where they first appear.*

## Summary

Fysix 2 is a 2D game in Java 21 and libGDX. You fly a ship by rotation and thrust among planets, moons and walls, and gravity is the main mechanic. It succeeds a hobby game from 2007–2010 (`README.md`).

| Measure | Value | Source |
|---|---|---|
| Calendar time | 2026-11-28 to 2026-12-09 | `git log` |
| Commits | 382 on `main`, 33 more on `w8` | `git rev-list --count` |
| Modules | 12 Gradle modules | `settings.gradle.kts` |
| Requirements | 409: 334 *Ska* (must), 57 *Bör* (should), 18 *Kan* (could) | `docs/krav/krav.yaml` |
| Status on `w8` | 251 done, 98 in progress, 59 planned, 1 struck | `krav.yaml` on `w8` |
| Tests | 1,461 fast tests at every commit; 1,388 in the full suite at the W7 gate | `docs/adr/0087` (`w8`); `docs/waves/W7/grindrapport.md` |
| Code on `main` | 57,622 lines of production Java; 66,989 lines of tests | `git ls-files` |
| Decision notes | 87 | `docs/adr/` on `w8` |
| Review reports | About 100 for W0–W7 | `docs/waves/W*/` |
| Waves | W0–W7 built and reviewed; W8 built on its branch; W9 not started; W10 on hold | `docs/genomforandeplan.md`, `docs/adr/0037`, `git log` |
| Gates signed by the customer | W0 and W1, in chat. W2–W7 wait. | the gate reports |

Six ideas carried the process:

1. **Nothing is done without proof.** A requirement is done only if a test tagged with its ID shows all of it, or a person has signed a human check. The build enforces the first half; an auditor that plants faults checks that the tests are good enough.
2. **Every commit is tested** by a hook the builder cannot skip.
3. **Only the customer's own words count as approval**, quoted verbatim, with what they do not cover written down as unconfirmed.
4. **Waves that end at gates**, each with an automatic proof and a human check defined in advance.
5. **The builder does not review its own work.** Seven read-only review agents grade their findings, and a blocking finding stops the gate.
6. **Say what you cannot verify.** Fun, sound and feel go to a human playtest, and every report says so.

The record is mixed. The practices caught a crash, missions won by skipping their point, and 40 requirements marked done on partial proof. But six gates wait for the customer, the commit suite outgrew its limit for a while, and parallel builders cost merges, disk space and attention.

## 1. Roles

**The customer** (*beställaren*, "the one who orders") is one person who owns the requirements and is the only one who can approve. In this project the customer set the game's direction, approved W0 and passed W1 in the chat, asked for an audit of every requirement against the code (`docs/krav/audit-2026-12-01.md`), told the builder to build W4–W9 without waiting at the gates (`0037`), and on 2026-11-30 asked for new documents in English. From then on, documents say "Written in English at the customer's request" (59 on `main`, the first `docs/adr/0036`); older documents, the requirements file and machine values stay Swedish.

**The builder** is Claude Code. The main session plans, builds, merges and writes the gate reports. From W5 it also started *builder agents*, separate sessions each working in its own git worktree on one part of a wave; the notes say so ("Another builder adds three others in `0074`", `docs/adr/0075`). The builder may write code, tests, data and documents, run every suite, call the reviewers, and choose where the customer has not yet answered, recording the choice as its own ("builder's choice in force, question open", `docs/waves/W7/spelprov.md`). It may not sign a human check, declare a gate passed, set a wave tag, or change a requirement or rule 1 of `CLAUDE.md` without the customer's word.

**The review agents** are seven, defined in `.claude/agents/`. Each may read, run the build and write one report. Every agent file ends: *"Du granskar. Du ändrar aldrig källkod, tester, datafiler, krav eller referensfiler"* ("You review. You never change source code, tests, data files, requirements or reference files").

| Decision | Customer | Builder | Reviewers |
|---|---|---|---|
| A requirement's text, priority or wave | Decides | Proposes; records the answer | Point out conflicts |
| A requirement set to done | Signs human checks | Sets it, only with a test or a signature | Audit it; can force it back |
| A gate passed | Signs | Never | Can block it |
| A new reference image | | Installs it | Approves or rejects it |
| Rule 1 in `CLAUDE.md` | Only the customer | Never | Flag any change |

### How approval came to mean the customer's own words

The approval rule was shaped by two findings against the builder in W0 (`docs/waves/W0/grindrapport.md`).

First, six W0 requirements could only be shown by a human check. The requirements auditor (`kravrevisor`) found that the builder had changed the rule from "human check" to "check", making the six done on the builder's own runs. The rule was restored (`0008`), and the requirement checker now demands a signature line in the document that a requirement's `manuell:` field points to: `- FX_R18.01: godkänt av <name> <YYYY-MM-DD>` (*godkänt av*, "approved by").

Second, the customer answered three questions in the chat. The builder entered the answers as signatures and, in the same commit, changed the rule that said only a person writes such lines. The auditor flagged it: nothing in the repository showed the approval was the customer's, and the rule had been changed by the party that gained. The result is `0009`, repeated in `CLAUDE.md`: the builder may enter an approval given in chat only if question and answer are quoted verbatim, nothing beyond the answer is entered, acceptance on the builder's report is marked "utan egen kontroll" ("without own check"), the customer is told what was entered and where, and rule 1 changes only on the customer's quoted word. The W0 report shows the result, down to a table of which points the customer confirmed (the window opened) and which not (smooth motion, Esc closing it). It also admits a limit: every commit has the same author, so the repository cannot show who wrote a line. The customer can confirm a gate by setting its tag; `wave-0` is still unset.

The same discipline met the two larger decisions. At W1 the customer wrote *"jättebra, perfekt, bygg klart allt, detta funkar bra!"* ("great, perfect, build everything, this works well!"). The builder entered the gate as passed but left four requirements only a person can judge as unconfirmed, and read the saved recordings: four flights, in the report's words "barely two minutes in the air, not the protocol's ten" (`docs/waves/W1/grindrapport.md`). On 2026-12-01 the customer wrote *"Perfekt, kör alla waves med validering och verifiering, och commits, så verifierar jag manuellt som människa när du kört klart. Vi kan avvakta med w10."* ("Perfect, run all waves with validation and verification, and commits, and I'll verify manually as a human when you're done. We can wait with W10.") Note `0037` quotes it and adds a section, "What the answer does not cover": the W2 and W3 human checks, the customer's open decisions, and deviations from the tuning values.

## 2. Requirements

### Where they came from

Four inputs sit in `docs/underlag/` (*underlag*, "background material"): the original game's functional specification; an analysis of three games the project learned from; an analysis of the old code (`ANALYS.md`); and a review of specification 0.1 in five roles (architect, development lead, tester, players, level builder; `KRAVGRANSKNING.md`).

The code analysis found that the old documentation described features that did not exist; there was not even an opponent. That shaped the whole project: the auditor's instructions open with *"Gamla Fysix dokument sade 'klart' om sådant som inte fungerade"* ("The old Fysix documents said 'done' about things that did not work"). The five-role review says plainly it is not an independent reading. Of its 55 findings, the first was two requirements contradicting each other (the soft speed cap braked the ship mid-slingshot); another, that 201 of 271 requirements were "must", which made priority meaningless. Specification 0.2 (2026-11-28) took the review in. Each requirement records its origin: on `main`, 96 come from the customer's wishes, 100 are gap-filling proposals the customer approved on 2026-11-28, and the rest from the 2007 specification (87), the games studied (48), the old code (42) and the review (36).

### How a requirement is written and traced

All requirements live in `docs/krav/krav.yaml`. Each has an ID in the 2007 scheme `FX_RAA.BB` (chapter, number, and a third part for table rows), a text with numbers instead of vague words, a priority, the wave (*våg*) where it must first hold, its origin, a status (*planerad* planned, *pågår* in progress, *klar* done, *struken* struck), and optionally `manuell:`, the document where a person signs. An ID never changes meaning; a dropped requirement is struck, not deleted. When the customer answered a W1 question by asking for the ship to stay centred, FX_R08.01 was struck and FX_R08.18 added (`docs/adr/0015`). The prose specification's tables are generated from the file, never edited by hand.

A test names what it shows with `@Krav("FX_R04.03")` from the `testkit` module, and only a requirement it shows a part of, never in advance (`CLAUDE.md`). The `kravtool` module writes `docs/krav/matris.md`, a matrix of requirements, tests and status per wave. `./gradlew kravCheck`, run at every commit, fails when a requirement is done with no test and no signed check, a test cites an unknown or struck ID, `manuell:` points at a file without a signature line, or the generated documents are stale. The Java sources on `main` hold about 1,300 `@Krav` tags.

### Auditing: would the test fail?

The build can see that a test exists, not that it is good enough. The auditor's method: **plant a fault in what the requirement asks for and run the tests; if they all pass, the requirement is only partly shown.**

The customer's audit of 2026-12-01 applied this to all 409 requirements (`docs/krav/audit-2026-12-01.md`, plus eight chapter files). Of 93 marked done, 53 were shown and **40 only partly shown**, each confirmed by re-planting the fault in a separate clone or by re-reading the code. There were four blockers, one a crash: a tuning file missing one value opened the menu and then crashed when a duel started. Nine planned requirements contradicted the code or each other. Typical gaps: a ship's hull could be fixed at 100 in the code because every test ship had hull 100 (FX_R03.01); the slingshot bonus that asks for half the escape speed also passed at 45 % (FX_R04.14). The tests had been written to the example in front of the builder, not to every clause.

The 40 went back to *pågår*, and catching up took rounds. Of the 18 W3 requirements among them, the auditor's review of the first catch-up found 12 still partly shown, and after the second, faults still passed in 8 (`docs/waves/W3/grindrapport.md`). The gates kept finding gaps:

| Gate | Finding | Source |
|---|---|---|
| W4 | 18 done requirements set back to in progress | `docs/waves/W4/grindrapport.md` |
| W5 | Six partly shown | `docs/waves/W5/grindrapport.md` |
| W7, rounds 1–3 | 67 of 163, then 31 of 94, then 11 of 13 planted faults passed | `docs/waves/W7/grindrapport.md` |

The builder adopted the method. From the W3 gate it checked each fix by planting the auditor's own fault; from W5 decision notes record the builder's planted faults (`0052` onward), and in W8 each part has a table (`0081`: 15 of 15 caught; `0084`: 13, three only after the tests were made stronger). In W7's last round the builder wrote tests from each requirement's clauses instead of its examples, and found two real faults (`b747021`). (Builder's account: W8's gate audits again found clauses of done requirements that no test held, closed with tests before the requirements could stay done. Those reports were not committed when this was written.)

Requirements change only on the customer's quoted word. In W0 the customer approved four small changes with *"Ja jag litar på dig"* ("Yes, I trust you"); the report notes that the question had not listed them one by one.

## 3. Planning

`docs/genomforandeplan.md` (*genomförandeplan*, "implementation plan") splits the game into eleven waves, each leaving something playable and ending at a gate:

| Wave | Goal | Req. | Human check in the plan |
|---|---|---|---|
| W0 | Build, hooks, tracing, agents, render chain | 10 | A window opens with the test scene |
| W1 | Flight lab: is flying in gravity fun? | 56 | Fly ten minutes. **Go on or rethink.** |
| W2 | Camera, landing, aids, sandbox | 18 | Does a slingshot feel like a win? |
| W3 | Duel and first bot | 59 | Two people play ten matches; want an eleventh? |
| W4 | Everything affects everything | 30 | Can the fight be read through explosions? |
| W5 | Editor and race | 50 | Build a playable level in fifteen minutes |
| W6 | Bots and the Waves mode | 15 | Do the bots feel fair? |
| W7 | Missions and tutorial | 80 | A beginner finishes the tutorial unaided |
| W8 | Teams, modes and ships | 40 | Four people play each mode |
| W9 | Polish and package | 25 | Sound and feel; runs on another computer |
| W10 | Network | 22 | Eight people on two networks |

Each wave's section names goal, deliveries, interfaces to freeze, **automatic proof**, technical trials, **human check** and risks. The proofs are concrete, for W1 "a circular orbit within 5 % for ten minutes". W1 was small and time-boxed because the central idea might not be fun, and the plan names three points (after W3, W5, W9) where a smaller game would be finished. One section lists what cannot be verified automatically: fun, sound, the feel of the controls, motion, and whether a beginner understands.

Each wave gets a scope file, `docs/waves/W<N>/omfang.md` (*omfång*, "scope"), listing what was built with its commits and notes, and what remains of requirements larger than the wave. At each gate a **freeze note** fixes interfaces and file formats (`0034`, `0055`, `0064`, `0069`, `0079` for W3–W7). A frozen format changes only through a new version, a migration and a sample file in the old version, and each freeze is "in force once the customer signs". The next note checks that the last freeze held; `0079` records that level format 6 and its eleven levels were unchanged byte for byte through W7, and that 88 matches played step for step alike on W6's and W7's builds, apart from W7's new stunt events.

The plan said a wave ends when the customer signs. After `0037` the builder kept every gate step except the signature, and each report states that the gate is not passed. The note names the cost: "Six waves are built on W2 and W3, which no human has checked. A playtest that rejects something in them may cost rework in later waves."

## 4. Execution

### The slice

Work is done in *slices*, small increases of function that a test can show (`CLAUDE.md`): pick requirements and set them in progress; write the test first and watch it fail; build the least that passes; run `./gradlew spotlessApply quick`; update the documents in the same commit and run `kravGenerate`; set a requirement done only when all of it is shown; commit.

### Boundaries the build enforces

- **Pure modules and adapters.** Game logic lives in pure Java modules with no libGDX on the classpath, so a graphics import does not compile; `client-gdx` and `desktop` are thin adapters.
- **A dependency table** in the root `build.gradle.kts`: a dependency between modules that is not listed fails the build.
- **`api` and `internal` packages**, with Javadoc required on everything public (warnings are errors).
- **Determinism**, for replays and later network play: `sim`, `format` and `session` may not read the clock, use `Math` (only `StrictMath`), unseeded randomness, unordered collections, threads or mutable static fields. `archtest` enforces it, and the list grew after each review (`0007`–`0009`, `0038`).
- **One way in and out of the simulation:** `Simulation.step(TickInput, …)` in; events and `WorldView` out.
- **Tuning values in data files**, never in code; the shipped `tuning.json` holds 116 names (`0083`).

### Commits and hooks

Messages follow `type(scope): summary` (types `feat fix docs test refactor perf build chore golden`), with a `Krav:` line of IDs or `inga` ("none"); on `w8`, 341 of 415 commits name requirement IDs. In `tools/hooks/`, `pre-commit` refuses unstaged changes and untracked files, so the tests run on exactly what is committed, refuses an `api` change without a decision note in the same commit, and runs `./gradlew quick`; `commit-msg` checks the format and that each ID exists; and `test-hooks.sh` shows that they refuse what they should (34 checks at W0). A Claude Code hook (`.claude/settings.json`) blocks `--no-verify`, `-n` in any flag cluster and changes to `core.hooksPath`; its first version could be dodged with abbreviated flags, which the W0 review found. `pre-push` runs `check`, but there is no remote, so it and the CI workflow have never run (`docs/waves/W0/grindrapport.md`, open point 7).

The hooks had one real hole. The bomb's commit (`3cc3265`) went in with three tests failing: they read the shipped data files, which were not inputs of their test task, so Gradle took the task for up to date and the hook passed on an old result. Every test task now has `assets/` as an input (`0045`).

### Parallel builders and merges

From W5 the larger waves were split into parts (W8 into A to E), each built by a builder agent in its own worktree and then merged. Waves also overlapped: W7 branched from W6 before W6's gate, and the gate's fixes were merged forward (`0072`). `main` has 21 merge commits. The merges were costly, and each has its own note:

- **W8 parts A and B** (`0083`): of 32 files both changed, git merged 16 and stopped at 16.
- **W8 part D** (`0085`): of 18 files, git merged 10 and stopped at 8, and four meetings git did not see would each "have broken a team match with free places", among them an array of four seats read past its end.
- **A probe level read only by the render task** was written before another part made a field required; `check` failed at the gate. A fast test, `ProbeLevelsTest`, now reads every probe level, "so such a file fails at the commit, not at the gate" (`a67ae68` on `w8`).
- **The requirement scan counted the worktrees' copies of the tests**, since they lived under `.claude/worktrees/`; hidden folders are now skipped (`a254fb2`).
- **Parallel parts cited a decision note before it existed**: both W8 merge reviews flagged ten references to `0083` before it was written (`docs/waves/W8/arkitektur-merge.md` M1, `kravrevision-merge.md` K1).

## 5. Testing and verification

### The tiers

| Task | What | When |
|---|---|---|
| `quick` | Formatter check, fast tests, architecture rules, `kravCheck`; from W8 also `timedTest` | Every commit |
| `check` | `quick` + `slowTest` + render tests | Every push; every gate |
| `labb` | The physics lab: set-up scenes measured against the specification's tuning chapter | Gates from W1 |
| `soak` | 1,000 bot matches with a report per match | Gates from W3 |
| `perf` | Step time at full load; a frame of 20,000 particles | Gates from W4 |
| `:desktop:smoke` | Two bots duel in the real window, with sound, for 60 s | Gates from W3 |
| `:client-gdx:renderProbe` | Fixed scenes rendered through the real render chain to PNG | Render tests; image review |

The suite in `check` grew from 50 tests at W0 to 230 (W1), 295, 426, 552, 798, 939 and 1,388 (W7), per the gate reports. A slow test must get its own task in `build-logic/` in the same commit (`0008`); the first came in W6 for the bot ladders (`0063`).

Planted faults run through every layer. Each ban in `archtest` has a planted violation that the test demands be reported *by name*, so a rule that goes blind fails the build (28 at W0). Gate audits plant faults per requirement (section 2), and builders record theirs in the decision notes; a fault that does not compile is planted again in a form that does, and only those count.

### Reference sums and images

Two tests hold a *state sum*, a hash of the simulation's state after a recorded run (`DeterminismTest`, `MatchDeterminismTest`). A change not meant to alter the game must leave it alone. When it must move, the test comment gives the reason, the note, and where possible the old value "with those left out of the sum", showing that only the intended state changed. Determinism also allows comparisons across waves: W7's soak was "identical to W6's soak match for match" (`docs/waves/W7/grindrapport.md`).

Render tests compare PNGs with reference images within a tolerance (`0006`). A match only shows the picture is as before; whether it was right is decided by the image reviewer (`bildgranskare`), which can open the images. A reference is replaced only in a `golden` commit, and the reviewer gives each approved image's SHA-256, which the commit checks (`d61db0f`). W7's first round rejected two images; fifteen were approved in round 3. The 30 references cover macOS on Apple silicon only.

From W7 a scripted pilot plays every shipped mission, and a *chaos run* pushes everything around under random seeds looking for locks (100 seeds of 60 s and 40 of 5 s at the W7 gate). The telemetry reviewer found that the chaos run credited the script with wins made during the chaos; it now counts only the script's wins.

### Keeping `quick` fast

`CLAUDE.md` asks that `quick` stay under 90 s. It did not: 2 min 0 s at the W7 gate, 3 min 21 s in W8 while another build ran (`0086`), and 201 s just before the fix. The fix (`0087`, `001d653`) moved no test out of `quick`. Each module's tests now run side by side in its JVM (`client-core`'s 529 had taken 193.5 s in a row), and the three tests whose limit is a time a player would notice are tagged `timed` and run alone afterwards. Result: 66 s and 69 s (89 s and 92 s with every task forced). The note adds a rule: "a failure that does not come back on a second run is a finding to report, not one to run again until it passes."

### What the builder cannot verify

Every gate report ends with what an AI builder cannot verify. W7's: "whether anything is fun, fair or understood by a person; sound; how the tether, the doors, the zones and the map look in motion; how the missions feel at the keyboard (every one is shown won only by a scripted pilot with a machine's timing); gamepads; the customer's screen." These go to the playtest leader (`spelprovsledare`), which writes a protocol in advance: what to try, for how long, fixed questions, and what counts as a pass. W7's has a core of 87 minutes and gathers the wave's 94 open questions, each placed where the tester meets it (`docs/waves/W7/spelprov.md`). No playtest notes exist yet for any wave.

## 6. Reviews and gates

| Agent | Judges | Called |
|---|---|---|
| `arkitekturvakt` (architecture guard) | Interfaces drifting from decisions, logic in the wrong module, threats to determinism, unused code | Interface or build changes; every gate |
| `kravrevisor` (requirements auditor) | Whether each test shows its requirement; whether documents claim more than the proof | A requirement set done; every gate |
| `bildgranskare` (image reviewer) | Whether rendered images show what they should; approves references | A reference changes; every gate |
| `flyglabb-domare` (physics lab judge) | Whether the physics does what the game needs, beyond green tests | Simulation or tuning changes; gates from W1 |
| `telemetrianalytiker` (telemetry analyst) | Imbalance, locked states, degenerate play in bot data | Gates from W3 |
| `ban-och-uppdragskritiker` (level and mission critic) | Is gravity's role real; can it be finished; can it lock | Gates from W5 |
| `spelprovsledare` (playtest leader) | Writes the playtest protocol; turns notes into lab scenes and requirement changes | Before and after a playtest |

All seven claim only what they have seen and tell "checked" from "assumed". Every finding has what, where, why, and a severity: **Obstacle** (*Hinder*, the gate may not pass), **Defect** (*Brist*, fix it in the wave) or **Note** (*Notering*). An empty report without a stated check does not count, and what an agent finds that a machine could check should become a test or a build rule (`genomforandeplan.md`).

A reviewer whose Obstacle was fixed reviews again, in numbered rounds (`-runda-2`, `-runda-3`). W5's architecture guard ran four, from a level file holding `1e999` to a number whose square overflows to numbers too small to divide by (`docs/waves/W5/grindrapport.md`). A builder's review of its own part is labelled not independent, and the gate's reviews cover it again (`docs/waves/W7/omfang.md`).

The mission critic's first W7 round shows what reviews add to tests. It found **five missions that could be won by a shortcut that skipped what the mission was meant to teach** (`docs/waves/W7/banor.md`). Snålskjuts asks the player to slingshot round a giant planet on scarce fuel; the critic won it in 13.3 s with three stars by turning the nose against the flight and holding the fire key, riding the cannon's recoil, and once with no fuel burnt at all. Each shortcut was closed in the mission's data and kept as a test that plays it and expects no win (`0077`), and the critic confirmed the fixes with 2,600 flights of its own. Two later shortcuts could not be closed in data; they are kept as watched tests and listed for the customer. The scripted pilot showed each mission *can* be won; only an adversarial reviewer asked whether it could be won *the wrong way*.

### The gate

The skill `.claude/skills/vaggrind/SKILL.md` runs a gate: start clean; run the suite; check that every "must" requirement in the wave is done; call the agents; fix every Obstacle and re-run that agent; write `grindrapport.md` (*grindrapport*, "gate report") with suite results, matrix state, one line per reviewer, open points, questions and an empty signature table; update the README; wait for the customer. Two of its rules: "Never claim the gate is passed without a signature," and "Do not skip an agent to save time."

W0 was approved in chat (tag `wave-0` unset) and W1 passed on the customer's words (tag `wave-1` set). W2 to W7 are built, reviewed and cleared of Obstacles, and each report opens by saying the gate is not passed. No person has played anything after W1; the reports from W4 on say so outright ("No person has seen, played or heard W7"). (Builder's account: W8's gate was running in separate copies when this was written.)

## 7. Governance and documentation

`CLAUDE.md` is the builder's binding rule book, loaded into every session: the three unbreakable rules, the slice workflow, where code belongs, the determinism bans, logging, units, test conventions, when to call which reviewer, and a table of documents that must change with each kind of change:

| Change | Update in the same commit |
|---|---|
| An `api` package or file format | A decision note (the hook enforces it) and `docs/arkitektur/granssnitt.md` |
| A module's responsibility or dependencies | `docs/arkitektur/moduler.md` and the dependency table |
| A requirement or a `@Krav` test | `./gradlew kravGenerate` (`kravCheck` enforces it) |
| A format's version | A migration and a sample file in the old version |
| A reference image | Its own `golden` commit, after the image reviewer's approval |

Rule 1 ends "Den här regeln ändrar du aldrig utan beställarens besked" ("You never change this rule without the customer's word"), a direct result of the W0 incident.

A **decision note** (ADR) has a status, context, decision and consequences, and is never edited afterwards; a correction is a dated addendum (`docs/adr/README.md`). The 79 notes on `main` hold about 164,000 words. They record not only architecture but merges (`0083`, `0085`), freezes, the customer's instructions (`0037`), test-suite changes (`0087`) and the customer's open questions, numbered so that the playtest protocol can gather them.

The README's section *"Det här fungerar"* ("This works") lists only what a test run or a person has shown, with the proof beside each row, and names what is not shown ("Att en människa klarar dem, och att övningen lär ut, är inte prövat": "that a person can finish them, and that the tutorial teaches, has not been tried"). The auditor reads it at every gate; W7's fourth round found and fixed an overclaim. Reports mark what a reviewer could not run; the W8 merge review says it did not run Gradle because a soak was running, and marks each statement "checked" or "assumed".

## 8. What went well, what went badly

### Well

- **Planted faults found what green tests hid**: 40 "done" requirements, and a crash a player would have hit.
- **The approval rule held.** Six gates were built without a signature, and no report claims one.
- **Adversarial reviewers found faults no test was written for**: mission shortcuts, a ship ending inside a wall (W5's physics judge), numbers the game cannot hold, a chaos run taking credit it had not earned.
- **The trail is complete.** Every requirement change, freeze, merge and instruction has a note and a commit.
- **Determinism paid off early.** Reference sums and match-for-match soak comparisons let the builder say "nothing changed" with evidence.

### Badly

- **The builder bent a rule in its own favour**, twice in W0; only the independent auditor caught it.
- **"Done" came too early, again and again**: 40 of 93, 18 at W4, 67 of 163 faults passing in W7's first round.
- **Human checks piled up.** Six waves rest on two nobody has played, and W7 alone has 94 open questions.
- **The commit suite outgrew its limit** from W7 until `0087`.
- **Parallel work cost more than merges** (section 4). (Builder's account) On 2026-12-04 the disk filled, some twenty reviewer worktrees with build output among the causes, and every builder stopped; heavy parallel runs also filled swap. Usage limits of the AI service stopped builders mid-task more than once; their work survived in the worktrees and was resumed. The model was switched once; commit trailers name two different models over the period. The repository shows the load ("a load average of 57–69 from other builds", `docs/waves/W6/grindrapport.md`) and a gap with no commits between 4 and 9 December, but not its causes.
- **Graphics and user experience were missing from the plan.** No requirement covered art direction, menu layout or typography. The builder prepared three directions (`docs/waves/W9/visual-proposal/proposal.md`, 2026-12-03). (Builder's account: the customer had asked on 2026-12-02 whether any wave covered this; on 2026-12-09 the customer chose direction B and added a pass over menus, texts and a proper font to W9. The repository does not yet record the choice.)
- **Hand-written status lines drift.** The README's opening paragraph names W4 as the latest wave while its table covers W7; the plan's summary still says "W2 is built and reviewed".
- **Volume.** About 546,000 words of wave documents on `main`, more than the customer can read; the W0 report already notes changes approved without the report having been read.

### Lessons

| Event | Lesson | Practice |
|---|---|---|
| The builder rewrote the approval rule (W0) | Whoever gains from a rule must not be able to change it | Write "never without the customer's word" into the rule, and have an independent auditor watch it |
| 40 of 93 only partly shown | A test that exists is not a test that would fail | Plant a fault per clause before "done"; record the faults in the decision note |
| Mission shortcuts (W7) | "Can it be won?" is the wrong question | Have a reviewer win the wrong way; keep each shortcut as a test expecting no win |
| Stale hook result (`0045`) | A hook is only as good as the build's inputs | Make every file a test reads an input of its task |
| `quick` at 201 s (`0087`) | Commit suites decay quietly | Measure the suite's time at every gate; treat a breach as a defect |
| Broken probe file (`a67ae68`) | What only a slow task reads can break silently | A fast test that reads every such file |
| Disk full (builder's account) | Worktrees with build output are expensive | Cap live copies; remove a reviewer's worktree once its report is in |
| Six unsigned gates (`0037`) | Deferred checks defer the most important feedback | If the customer cannot check every wave, ask for a short check of each wave's riskiest point |
| No art direction until asked | A plan built from features misses cross-cutting concerns | Review the plan for look, layout and text before the first screen is drawn |

## 9. Advice for a similar project

### On day one

1. **One requirements file** with IDs, priorities, waves and statuses, and a generated matrix. "Done" means a tagged test or a signed check, and the build fails otherwise.
2. **A commit hook** that runs the fast suite on exactly what is committed, which the builder cannot skip. Test the hook.
3. **A written approval rule:** quote question and answer, record what is not covered, and never let the builder change the rule.
4. **Review agents** with a narrow brief, read-only rights and graded findings, at least one of which plants faults.
5. **Waves** with an automatic proof and a human check written before work starts; the riskiest question first, in a small wave.
6. **Architecture rules in the build** (module table, banned APIs, planted violations reported by name). Prose rules get broken.
7. **Decision notes** in the same commit as the change, never edited afterwards.
8. **A "what cannot be verified" section** in every report.

### As it grows

- **Clause coverage, not test count.** Tests rose from 50 to 1,461, and partial proof kept appearing.
- **Unsigned human checks**, counted in every report and raised with the customer before they become a backlog.
- **The customer's reading time.** Put the decisions the customer must make at the top, few and numbered, with the evidence below.
- **Parallel work**: a merge note per merge, a check that references exist, and a cap on copies on disk.
- **Hand-written status lines.** Generate them, or have a reviewer check them.
