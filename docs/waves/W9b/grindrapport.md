# W9b The eight Kan requirements: gate report

Closed by release 1.0's gate: `docs/release/1.0/grindrapport.md` (`docs/adr/0131`).

Date: 2026-12-19. Commit: `9425d1de` for every suite (its code is that of `332fa502`; the commits after `332fa502` change documents only). The commit after it adds this report, the telemetry review's round 4, the `manuell:` lines of the five requirements in progress and README's W9b rows. Computer: Apple M1, macOS. Written in English at the customer's request.

**State: the gate is not passed.** The wave is built and reviewed in five rounds, and every Brist the reviews found is fixed and checked again. No review found a Hinder. The gate waits for the customer's playtest, answers and signature at the end of this report. No person has seen, played or flown W9b. W9b was built before W9's gate on the customer's answer "ja, bygg W9b" (`docs/adr/0111`); the gates of W2 to W9 are not signed either.

## Suites

All were run one after the other on `9425d1de`, in a clean worktree outside the editor, every task forced (`--rerun-tasks`). A first `check` in the builder's folder failed after 17 s in `build-logic`'s compilation, before any test ran: the editor's Java extension builds the same `build-logic` and the two overwrote each other's generated files, as at W9's gate. Other programs loaded the machine throughout: the editor's Java extension, Spotlight's indexing, and, through most of `check`, the telemetry review's own soak in another worktree (load average 34 when `check` ended and `labb` began, 28 when `soak` began, about 9 when `perf` and the smoke test began).

| Suite | Result |
|---|---|
| `./gradlew quick` | Green at every commit (the commit hook runs it). |
| `./gradlew check --rerun-tasks` | Green: 2,049 tests, none skipped or failed, in 27 min 11 s: 1,944 fast, 82 image tests against the approved references (`game-crew.png` among them, so the image still matches after the helm fixes), 18 slow and 5 timed. |
| `./gradlew labb` | 103 of 103 requirements, 6 of 6 guide values within tolerance. The state sum after 120 s is `0x1e14f245d0ef8b0a`, as through every round of the gate. |
| `./gradlew soak` | Green in 24 min 24 s. The duels: 1,000 bot matches, 17,104,104 steps (39.6 hours of game time): 879 decided, 121 drawn, 335 ended by the 180 s limit; no problem; the telemetry review's figures of rounds 1 to 4. W8's part: 1,760 team matches and 1,920 class duels (3,680 lines); no problem. |
| `./gradlew perf` | Green. A step at the full load of FX_R19.02: 1.463 ms on average (at most 4 ms); with eight live waves 1.521 ms. 20,000 particles: 1.141 ms a frame (at most 4 ms). Memory: 0.17 bytes per object and step (at most 1). |
| `./gradlew :desktop:smoke` | Green. A duel between two bots in the real window for 60 s: 18,581 frames in 68.8 s, the main menu drawn 3.72 s after the program started and the duel 0.06 s after its key (FX_R19.04: at most 5 s and 2 s), 152 sounds started, no warning or error logged. |
| `./gradlew kravCheck` | Green (below). |

Not run at this gate: W9's `frameTime` and `packageCheck`, which are W9's proof and change with nothing in W9b that they measure; they wait for W9's own rerun on a quiet machine (`docs/waves/W9/grindrapport.md`, question 1). Both were run after the merge, at `76fffde8` on 2026-12-19: the package passed, and the frame time was within the limit in one run (`docs/waves/W9/grindrapport.md`, addendum of 2026-12-19). The smoke test plays a duel only: no mother ship, wormhole or wall that wears was drawn in the real window by any suite. The image tests draw them through the same drawing chain, off screen.

## The plan's automatic proof

From `docs/genomforandeplan.md`, W9b:

| The plan says | Shown by | Result |
|---|---|---|
| **Simulation** (side thrusters, the shield in directions, wormholes, walls that wear): tests in `sim` for each behaviour, among them that a wormhole keeps the speed and that a worn wall wears the same in two runs; the flight lab's scenes for the new objects, judged by `flyglabb-domare`; reference sums that move explained exactly in the decision note | The tests of parts A, C, D and E (`0112`, `0114`, `0115`, `0116`); `./gradlew labb`; `flyglabb-a.md` … `flyglabb-h.md` and `flyglabb-grind.md` | Met. The tests pass in `check`. The lab's sum moved in the parts where the notes explain it; through the gate's five rounds it held at `0x1e14f245d0ef8b0a`. |
| **Formats** (new fields for wormholes, walls that wear, shield per direction and ship outlines): a version with a migration and an example file, and the editor reads and writes the fields | Ship format 6, rule format 2, level format 10 (each with migration and an example file in the old version); the level editor's wormhole tool and the wall's `Seghet` field; the ship editor | Met, **except** the shield in directions: it is a rule set's field (rule format 2), and no editor reads or writes rule files. The protocol asks whether that is acceptable (decision C3). |
| **Bara laser:** a rule set played in a match test where one hit destroys | `LaserOnlyInTheGameTest` (`0113`) | Met. |
| **A mother ship flown by two:** a test where two players' controls steer one mother ship, one the helm and engine, the other the guns, and a recording plays back to the same state | `CrewedMotherShipGameTest.twoPeopleOfATeamCrewItsMotherShipOneSteersOneAimsAndFiresAndItPlaysBack` and `CrewedMotherShipTest` (`0117`) | Met. |
| **The ship editor:** tests in `editor-core` where a shape and a class are built, saved, read and flown, and the format's check refuses a faulty shape by name | `EditorShipTest`, `ShipDocumentTest` (`0118`) | Met. |
| **The bots:** at the highest level the bot slings round a body and hits with curved shots in a measured series of bot matches, with seed; lower levels do not | `BotTricksSeriesTest` (slow), `BotTricksTest` (`0119`) | **Partly met.** The sling, and "lower levels do not", are shown in the measured series (16 seeds). Hits round a body are 2 grazes in 64 duels, not asserted; they are shown in `BotTricksTest`'s purpose-built scene. Whether that scene may stand in is the customer's decision H5 (`krav-grind.md`, the FX_R12.05 row). |
| **Images:** probe images of the directed shield, worn terrain and wormholes, approved by `bildgranskare` | `game-shield.png`, `game-shield-parts.png`, `game-wormhole.png`, `game-worn.png`, and `game-crew.png`, `editor-ship.png` | Met (`bild-c.md` … `bild-g.md`, `bild-grind.md`). |

## The requirements of the wave

8 requirements, all priority Kan: **3 done, 5 in progress, 0 planned.** The matrix is `docs/krav/matris.md`, section W9b.

Done by their tests: FX_R03.14 (side thrusters), FX_R06.11 (the shield in directions), FX_R06.12 (Bara laser). They are still part of the plan's human check, and an answer may change their values; a "no" on question 2 a, 2 b or 2 e would leave a done requirement with a failed check (protocol N4).

| Requirement | Status | What is missing |
|---|---|---|
| FX_R03.13, a mother ship flown by two | in progress | The human check below (question 1) |
| FX_R07.03.15, wormholes | in progress | The human check below (question 2 c) |
| FX_R07.07, walls that wear | in progress | The human check below (question 2 d) |
| FX_R11.20, the ship editor | in progress | The human check below (question 3) |
| FX_R12.05, bots that sling and curve their shots | in progress | The human check below (question 4, with 4 b or 4 c "yes"), **and** either a series that shows curved hits round a body or the customer's "yes" to decision H5. A signature on the human check is not by itself that "yes" (`krav-grind.md`, N1). The customer gave that "yes" on 2026-12-19 (`0121`), so the human check is what remains. |

The five now have `manuell: docs/waves/W9b/grindrapport.md`, so that the customer's signature of their own row under "Signature" can move them; FX_R12.05 moves only if H5 is also answered "yes" or a series shows curved hits round a body. Until the customer has signed, they stay `pågår`.

`./gradlew kravCheck` at `9425d1de`: green, 414 requirements, 273 done, 369 cited by tests.

## Reviews

The gate ran in five rounds after parts A–H were merged (`02a1e42a`): round 1 on `02a1e42a`, round 2 on `2bb08ee9`, round 3 on `65975c2f`, round 4 on `e0312b79` and round 5 on `ee12fb25`. Each report lies in `docs/waves/W9b/`, a section per round; each part also had its own reviews (`arkitektur-a.md` … `krav-h.md`).

| Reviewer | Report | Verdict |
|---|---|---|
| `arkitekturvakt` | `arkitektur-grind.md` | No Hinder in any round. Brister B1–B3 (round 1: `moduler.md` not updated by parts A–G; what `Bara laser` and `Riktad sköld` do to a mother ship; which gate freezes first), R2-B1, R2-B2, R3-B1 and R4-B1 all fixed in documents or two checks and closed. Round 5: no Brist; one new Notering (R5-N1: the step apart keeps its own list of obstacles, not tied to `clear`). Open Noteringar listed under open point 7. |
| `kravrevisor` | `krav-grind.md` | No Hinder in any round. The statuses are right: 3 `klar`, 5 `pågår`; no requirement is `klar` on an unsigned check. Brister B1–B4, R2-B1 (two tags that showed less than their requirement, dropped), R3-B1 and R4-B1 (the protocol behind the code) closed. Round 5: no Brist; R5-N1 (`0117` behind the protocol; fixed in `c8f60651`) and R5-N2 (step 5 tells the players the way out, so it cannot show that an untold player finds it; carried below). |
| `bildgranskare` | `bild-grind.md` | No Hinder and no Brist. All W9b images approved; `game-crew.png` approved again in round 3 after the bots stand off (`9b09345a`). The code changed after that in `f692d493`, `e0312b79` and `332fa502`; the image tests in `check` at `9425d1de` show whether the image still matches (Suites). |
| `flyglabb-domare` | `flyglabb-grind.md` | No Hinder in any round. Brister B1–B3 (round 1: no opposition to a crewed mother ship; part H's deferrals; an own class's engine force), R2-B1, R2-B2 and R3-B1 (the helm sliding along slanted faces) closed. Round 4 and round 5: no Brist. Round 5: the step away holds the acceleration bound, the 25 e/s cap, no overlap and determinism; lab sum `0x1e14f245d0ef8b0a`, 103 of 103, 6 of 6. Two new Noteringar (R5-N1 an invisible shiver almost head on against a slanted face; R5-N2 a moon round a moving planet passes into a mother ship, older than W9b's gate and on no shipped level). |
| `ban-och-uppdragskritiker` | `banor-grind.md` | No Hinder in any round. Brister B1 (a crewed carrier wedged in a corner), B2 (no level to try wormholes on), R2-B1, R3-B1, R3-B2, R4-B1 (a carrier wedged against the planet alone) and R4-B2 (the protocol) closed. Every shipped mission is won by its script in every round. Round 5 measured 213 wedges of nine kinds and found none held. Two new Noteringar (R5-N1 a carrier pinned by the idle other carrier at the planet, which gets out once the other moves; R5-N2 step 5 takes about 3 minutes). |
| `telemetrianalytiker` | `telemetri-grind.md` | No Hinder in any round. Brister B1 and B2 (round 1: the wave's one new team level outside every bot measurement, and the setup for a crew stalls) and R2-B1 (bots shooting a core that takes no damage) closed. Rounds 3 and 4: no Brist. Round 4 (`ee12fb25`): the soak's 1,000 duels and 3,680 W8 lines with no problem, the slow series unchanged, no crewed match stalled in 800, bots' crashes into a crewed carrier down from 155 to 2 in 160 matches with both crewed. Two new Noteringar (R4-N1 a bot can sit pressed into its own uncrewed carrier, decision F11; R4-N2 four crashes into a crewed carrier in 320 matches). The numbers do not show whether the game is fun. |
| `spelprovsledare` | `spelprov.md` | Rounds 1 and 2 by `spelprovsledare`: a core of about 90 minutes, a 50-minute short version, the decisions of `0111`–`0119` gathered in section 9; no Hinder, no Brist, notes N1–N8. Rounds 3, 4 and 5 were checked by the builder against `9b09345a`, `332fa502` and `ee12fb25`, after the other reviews asked for it; the requirements review's rounds 4 and 5 and the levels review's round 5 checked rounds 3 and 4 against the code; round 5, text only, was read by the requirements review's round 6. Read, not played: no reviewer started the game. |

## Fixed after the reviews

- **The crewed mother ship's helm** (levels B1, R3-B2, R4-B1; flight lab R2-B2, R3-B1): the carrier keeps room to turn, slides along an edge, a wall or the planet at a slant, two carriers draw apart, and a carrier that can neither move, slide nor turn steps straight away from whatever holds it (`41fd894b`, `65975c2f`, `f692d493`, `e0312b79`, `332fa502`; `0117`'s addenda).
- **Opposition for a crew** (flight lab B1; telemetry B1, B2, R2-B1): the other team's bots and a mother ship's fighters go after a crewed carrier's turrets, then its shield generators, then its core, from outside its reach, and keep clear of every crewed carrier's parts (`41fd894b`, `65975c2f`, `e0312b79`).
- **The ship format's bounds** (flight lab B3; architecture R2-B1): every value an own class can set has a bound in format 6, the side thrusters' force and settling among them (`41fd894b`, `65975c2f`; `0118`'s addendum).
- **Documents:** `moduler.md`, `granssnitt.md`, the freeze order (`0112`'s addendum), what the rule sets do to a mother ship (`0117`), the notes' "How to try it", and the playtest protocol brought up to each round's code.
- **A test of the carriers' speed bound** (flight lab R4-N3): `3bcb180f`.

## What the gate freezes, and when

**Ship format 6, rule format 2, level format 10 and bots format 5.** The customer answered P2 on 2026-12-19: "ja, W9:s grind först" (`0120`). So these formats freeze once the customer signs this gate, and not before W9's gate is signed. The W9 versions W9b reads (level format 9, tuning format 9, settings format 3, records format 2, profiles format 2) freeze at W9's gate. A change W9's gate asks for is made on `w9` and merged into `w9b` before the freeze (`0112`, addendum of 2026-12-18). Unanswered, a format freezes as built, and a later answer that changes it takes a new version. The freeze note in `docs/adr/` is written when this gate is signed.

## Open points

1. **FX_R12.05's proof** (`krav-grind.md`; decision H5): the series does not show curved hits round a body; only the purpose-built scene does. The customer answered H5 on 2026-12-19: the scene may stand in (`0121`).
2. **The pinned carrier** (levels R3-N2, R5-N1; flight lab R4-N2; `0117`, fourth and fifth rounds): a carrier pressed against the planet by the other, which then stands idle against it, can be held by turning one way, and rarely by every control, until the other helm moves off. It is not a lock. Whether a person finds the way out without being told is unconfirmed: step 5 of the protocol tells the players (requirements R5-N2), so only the main match can show it.
3. **Two mother ships placed overlapping freeze** (levels R4-N4), and **a moon circling a moving planet passes into a mother ship** (flight lab R5-N2). No shipped level has either; a level made in the editor could. The fix would be for the match's check to refuse such a level.
4. **The bots do not see a mother ship no one crews** and may fly into it, or sit pressed into a notch of its hull: 5 of the telemetry review's 880 probe matches had such a spell of 5 s or more, the longest 39 s (`telemetri-grind.md`, R4-N1; `0117`; decision F11). Seeing every mother ship would move the soak's and the balance series' figures. In the telemetry review's probes, a scripted crew, idle, still or steering, lost its carrier in about 30–40 s and won none of 360 matches (R3-N3; flight lab R3-N2). Moderskeppen's row in the balance series is 0.25 points inside its band (R2-N3), so a "yes" to F11 could take it out. Four bots still crashed into a crewed carrier in 320 matches with eight ships or both carriers crewed (R4-N2).
5. **No shipped level has a wormhole or a wall that wears** (decisions D5, E1). The duel of the human check needs a level made in the editor (protocol part 2 A).
6. **The shield in directions has no editor** (decision C3), and under `Riktad sköld` the classes are out of balance: the bomber takes 17.5 % against the defender (decision C1).
7. **Architecture notes** (`arkitektur-grind.md`, round 5's list): the `MatchSetup` row's status in `granssnitt.md`; a `static {}` block fills a map in `LevelV9ToV10`, as in two W9 migrations; the plan's W10 section names only `ShipState.side` among W9b's changed records; `0118`'s question 3 does not name side thrusters; `moduler.md`'s `format` row cites version numbers no test holds; the step apart keeps its own list of obstacles (R5-N1); and the parts' carried notes.
8. **The flight lab's shiver** (R5-N1): pressed within about 1° of head on against a slanted face or in the planet pin, the carrier reverses across the face by at most 0.0006 e. Invisible by the numbers; the protocol asks the players to note it if seen.
9. **Carried from earlier gates:** W9's gate and its open points (`docs/waves/W9/grindrapport.md`), and the gates of W2 to W8, all waiting for the customer.
10. **No remote repository:** the build has only run on this machine; no CI has run.

## Questions for the customer

The protocol gathers every question the notes `0111`–`0119` leave to the customer (`spelprov.md`, section 9). None stops the build, and none decides the gate. **Eleven are wanted before the gate**, because they touch a format that freezes there: **P2, C1, D4, E2, F1, G1, G4, G6, G9, H1 and H3.** **All eleven are answered**, in the chat on 2026-12-19, without the customer's own check: P2 in `0120` (W9's gate first), the other ten in `0121`, each as built, so no format changes. **H5** is answered too (`0121`): "det räcker. behöver inte visa mer." The purpose-built scene may stand in for curved hits in the series. FX_R12.05 still needs question 4 and the signature before it can be `klar`. The protocol's other decisions are still open.

## The human check

From the plan (`docs/genomforandeplan.md`, W9b): **"Två personer flyger ett moderskepp tillsammans. En spelare provar sidomotorerna, den riktade skölden, maskhålen och den förstörbara terrängen i en duell, och läget med bara laser. En skeppsform byggs i skeppseditorn och flygs. En match spelas mot botarna på högsta nivån."**

The protocol is `spelprov.md`: one sitting of about an hour and a half, the last 40 minutes with a second person; a short version of about 50 minutes. Questions 1–4 of its section 8 decide the check, by the conditions in its "Decided in advance":

1. **Moderskepp** (FX_R03.13, part 6): two people crewed one mother ship through at least one match of Strid; the helm and the guns each rated 3 or higher.
2. **The duel and Bara laser** (FX_R03.14, FX_R06.11, FX_R07.03.15, FX_R07.07, FX_R06.12, parts 2 A, 4 and 5): each tried, each rated 3 or higher.
3. **The ship editor** (FX_R11.20, parts 2 B–C): a shape built, saved and flown; the editor rated 3 or higher.
4. **The bots** (FX_R12.05, part 3): a duel against a bot at `svår`, rated 3 or higher as an opponent.

And for all four: nothing named "must change before W10". Play on `main` at `b653bb1a` or later, in the folder `fysix2` (`0122`: since 2026-12-19 everything built lies there).

**What a builder cannot verify:** whether any of it is fun or understood by a person; how the side thrusters' turn feels; whether the shield's arcs, a wormhole's flight and a wall wearing read in play; whether two people can crew a mother ship together, and how the helm's slide and step away feel; whether the ship editor serves its purpose; whether the hard bot is seen to sling and aim round planets. No reviewer and no builder started the game for W9b.

## Signature

None yet. A requirement moves to `klar` only on its own row below. A row left empty, "not tried" or "not passed" moves nothing. A signature in `spelprov.md` section 13 is copied here, word for word. The gate is passed when the customer has answered questions 1–4 and signed here (`spelprov.md`, sections 12 and 13, has the form). If the answers come in the chat, the builder copies them here word for word, as `docs/adr/0009` says, and says where.

| | |
|---|---|
| Played by | |
| Date | |
| Build (commit) | |
| FX_R03.13, question 1 (passed / not passed / not tried) | |
| FX_R07.03.15, question 2 c | |
| FX_R07.07, question 2 d | |
| FX_R11.20, question 3 | |
| FX_R12.05, question 4, with 4 b or 4 c "yes" | |
| FX_R12.05, decision H5 (yes / no / not answered; without "yes", FX_R12.05 stays `pågår` whatever is signed) | Yes. The customer, in the chat, 2026-12-19, without their own check: "det räcker. behöver inte visa mer." Question and answer word for word in `0121`. This row alone moves nothing: the row above must be signed too. |
| FX_R03.14, FX_R06.11, FX_R06.12 (already `klar`), questions 2 a, 2 b, 2 e | |
| Must change before W10 | |
| Signature of the customer | |
