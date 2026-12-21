# 0131 Release 1.0: the closing decisions

**Status:** decided by the builder on the customer's mandate of 2026-12-21, awaiting the customer's approval of the closing list (`docs/release/1.0/beslut.md`). 2026-12-21, release 1.0. Written in English at the customer's request; requirement texts are in Swedish, as the register has them. Changes no `api` package and no file format. It proposes changes to `docs/krav/krav.yaml` (`docs/release/1.0/kravandringar.md`), which only the integrator makes. The name of answer 3 and REL.31 is replaced by `0138`: the game is named Fysix.

**Nothing in this note is the customer's approval.** Every decision below is the builder's, taken on the customer's mandate quoted in the next section. No requirement becomes `klar` by this note. The customer approves the closing list at the end of the release (the plan's step 6); that approval, quoted word for word, is written into the release gate `docs/release/1.0/grindrapport.md` by the rule of `docs/adr/0009`.

## Context: the customer's words

The customer's messages in the chat of 2026-12-21, word for word:

> "Gör en plan att färdigställa allt nu som en första release, där allt är med. Så vi inte har något kvar att hantera. Vi ska inte sikta mot stjärnorna, vi ska göra det bra, snyggt, grymt, proffsigt, men vi ska inte "överarbeta" i detta skede. Färdigställ allt och "knyt ihop säcken". Det ska inte vara några utesstående frågor efter detta. Om jag inte har svarat på allt så tar vi beslut och stänger öppna frågor enligt bästa förmåga."

> "Vi kan avvakta med w10, dvs. nätverkskommunikation."

> "det är det enda vi kan vänta med."

> "skapa planen så vi snabbt och effektivt kan genomföra den, men implementation, test och release. Så effektivt och smart som möjligt med hög kvalitet, enligt vår kodstruktur som vi har nu."

> "kan vara så att våra textuella beskrivningar, statusar och doc är gamla, koden kan vara nyare, säkerställ detta innan vi börjar något"

> "gör klart alla steg, så att jag kan testa av slutsteget, då allt är sammanslaget och klart"

The questions put to the customer the same day, with the option chosen and, where the option had one, its description, word for word:

1. > Q: "114 krav väntar på sådant bara en människa kan avgöra: känsla, ljud, om det är roligt och läsbart. Hur vill du stänga dem inför releasen?"
   >
   > A: "Kort spelpass + delegering (Recommended)"
   >
   > Option text: "Jag tar fram en lista på högst 30–45 minuter med bara det som kan genera en release (ljud, styrkänsla, den nya visningen). Allt annat beslutar jag enligt bästa förmåga och bokför som ditt uppdrag, 'utan egen kontroll'."

2. > Q: "Vilka system ska första releasen gälla? Paketet är i dag bara byggt och startat på din Mac (Apple Silicon). Windows och Linux kan inte byggas eller provas härifrån."
   >
   > A: "Bara macOS (Recommended)"
   >
   > Option text: "Release 1.0 är macOS-paketet. Kraven om Windows och Linux flyttas till 'Senare' med ett bokfört beslut, så att inget står öppet."

3. > Q: "Spelet heter 'Fysix 2 (arbetsnamn)' i dokumenten. Vad ska det heta i releasen?"
   >
   > A: "Fysix 2 (Recommended)"
   >
   > Option text: "Arbetsnamnet blir det riktiga namnet, version 1.0."

4. > Q: "Filen docs/how-we-worked.md är din och ligger ocommittad. Ska den med i repot?"
   >
   > A: "Ja, committa den"

5. > Q: "22 krav saknar en del i koden. Hur ska de stängas inför 1.0?"
   >
   > A: "Bygg det spelaren märker (Recommended)"
   >
   > Option text: "Cirka 12 saker byggs: ombindning av handkontrollens knappar, egna ljud för plock, tankning och de nya vapnen, uppdragen på engelska, textstorlek i editorn och flyglabbet, eget skepp märkt på radarn, ett klämt skepp skadas, landningsglappet 60–80 e/s, fönsterstorlek i inställningarna med mera. Rent tekniska krav som inte märks i spel (kapsel- och månghörnsformer, rutnät för skeppspar, omladdning av datafiler under utveckling) skrivs om till det som är byggt."

6. > Q: "Fyra Kan-krav är inte byggda. Du sa att bara nätverket får vänta, så de byggs eller stryks. Vilka ska byggas? De du inte väljer stryks."
   >
   > A: "Demo bakom huvudmenyn"
   >
   > The options not chosen: "Adaptiv svårighetsgrad", "Botar som lär sig", "Egna skript i uppdrag".

7. > Q: "Har du en handkontroll att koppla in under ditt korta spelpass? Ingen handkontroll har någonsin provats med riktig hårdvara."
   >
   > A: "Nej"
   >
   > Option text: "Handkontrollstödet släpps på sina tester, märkt i versionsanteckningarna som oprovat med riktig hårdvara. Kraven stängs på ditt uppdrag, utan egen kontroll."

8. > Q: "Spelet saknar licensfil och eftertexterna nämner ingen upphovsperson. Vad ska gälla i releasen?"
   >
   > A: "Utan namn"
   >
   > Option text: "Alla rättigheter förbehållna, men utan personnamn: '© 2026 Fysix 2'."

**The plan.** The builder's plan for the release (`/Users/fredrikblomstedt/.claude/plans/curious-sprouting-newell-of-ba4741de-d218-40d6-82e2-290cd639bb8f.md`, outside the repository) was approved through the chat's plan approval prompt on 2026-12-21. The approval carries no words of the customer's own; the tool answered: "User has approved your plan." This is recorded as `docs/waves/W9/utseende-2/plan.md` recorded the approval of 2026-12-20. The plan says how this note is used; it does not widen any answer above.

**What the answers cover, and what they do not.** Answer 1 lets the builder decide what only a person can judge, but only as "utan egen kontroll" and only once the customer approves the list; that is why those requirements are listed in `docs/release/1.0/beslut.md` and not decided here. Answer 5's option text lets technical requirements be reworded to what is built; this note uses it for the rewordings in "Requirement texts to change". Answer 2 moves Windows and Linux to `Senare`. The first message is the mandate for every other decision: "tar vi beslut och stänger öppna frågor enligt bästa förmåga".

## Decision

### The rules used

1. **The default is "as built".** An open question is decided for what the build does at `693c59f2` (read in the code where the documents might be stale). Where the requirement's text and the build differ, the text is made precise to the build, keeping its meaning, and the new text is listed under "Requirement texts to change".
2. **What the release builds** is decided "built in 1.0" and names its stream (A simulation, B what is seen and heard, C evidence, D the release). The decision stands once the stream's work is merged and its test passes.
3. **What only a person can judge** (fun, feel, sound, readability, beginners, four people, colour vision, another computer, gamepad hardware) is not decided here. It is the play session's (`docs/release/1.0/spelpass.md`) or the closing list's, part (b), "utan egen kontroll".
4. **Questions the customer already answered** are marked `Answered` with the record that holds the answer (`docs/adr/0107`, `0120`, `0121`, `0123`, or a signed gate). They are listed so that the list is complete; nothing here changes them.
5. **Image-review notes** are accepted as they are, as a group (counts under "Image-review notes"). Only those the play session looks at are named.
6. **One release gate.** `docs/release/1.0/grindrapport.md` replaces the signatures of W0 and W2–W9b. Each wave's gate report carries a line pointing there. No wave tags are set afterwards; the tag `v1.0.0` holds. W1's gate is passed; its remaining open questions are closed by the same gate. The freezes that waited for a wave gate's signature (`0098`, `0120`) take force when the release gate is signed.
7. **Every `manuell:` line of an open requirement** points to the release gate, whose human check is the play session and the closing list.
8. **W10 waits.** Its 22 requirements stay `planerad`, as the customer said ("Vi kan avvakta med w10"). FX_R17.16 joins them. Windows and Linux go to `Senare` (answer 2).

### Tags in the tables

`As built` · `Built in 1.0 (A|B|C|D)` · `Answered (…)` · `Done since (…)`: fixed or built in a later wave · `Struck` · `To Senare` · `To W10` · `Adopted` · `Known limitation`: accepted, and named in the release notes (`docs/release/1.0/versionsanteckningar.md`) · `Closing list`: a person's judgement, carried to `docs/release/1.0/beslut.md` · `Same as …`: the question is asked again elsewhere and decided there.

Every row is decided by the builder on the customer's mandate of 2026-12-21, awaiting the customer's approval of the closing list.

## Decisions taken with the plan

The decisions the plan names, and the questions with no wave source.

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| REL.1 | docs/release/1.0/lage.md:16 | Collision shapes: circle, capsule and convex polygon? | As built, text made precise: moving objects collide as circles; a shaped stone is drawn with its outline; walls are polygons | Answer 5: "kapsel- och månghörnsformer … skrivs om till det som är byggt" | FX_R04.17 |
| REL.2 | docs/release/1.0/lage.md:17 | A grid with neighbour cells for every pair? | As built, text made precise: the grid serves walls; pairs of ships and shots are all tried, within the step-time limit of `perf` (FX_R19.02) | Answer 5: "rutnät för skeppspar" | FX_R04.22 |
| REL.3 | docs/release/1.0/lage.md:19 | Are particles (level C) and exhaust pushed by waves, jets and zones? | As built, texts made precise: particles and exhaust are picture, not objects; they feel gravity, walls and bodies, and are not pushed by waves | Particles have no mass in the simulation (`Particles`, FX_R05.15); W4 gate question 2 | FX_R05.02, FX_R05.06, FX_R01.03 |
| REL.4 | docs/release/1.0/lage.md:22 | Can a level turn off self-hits and team damage? | As built, text made precise: self-hit and friendly fire are chosen in the rule set | The rule set is where a match's rules live | FX_R06.08 |
| REL.5 | docs/release/1.0/lage.md:23 | Turrets: gravity at higher difficulty; turret difficulty levels? | As built, text made precise: turrets lead their shot without gravity; how hard they are is set by the level's values for the turret | Turret difficulty of `0062` was never built; the level's values give the same range | FX_R06.10 |
| REL.6 | docs/release/1.0/lage.md:24 | Does the mirror cover copies and a reopened level? | As built, text made precise: the mirror applies to what is drawn while it is on | `0058`; W5 protocol C | FX_R11.10 |
| REL.7 | docs/release/1.0/lage.md:33 | Reload data files when they change, in development? | As built, text made precise: data files are read at start | Answer 5: "omladdning av datafiler under utveckling" | FX_R18.07 |
| REL.8 | docs/release/1.0/lage.md:46 | The largest view cuts Månringen: zoom out further? | As built, text made precise: the level's largest view (2,400 e by default, `camera.maxView`) holds; a body that does not fit is FX_R08.07's case | FX_R08.07 already says what happens when a body cannot fit | FX_R08.03, FX_R08.07 |
| REL.9 | docs/release/1.0/lage.md:15 | Determinism compared between macOS, Windows and Linux? | To Senare: the comparison between systems becomes a new requirement FX_R04.31 (`Senare`); FX_R04.03 keeps determinism within one system | Answer 2: only macOS is released | FX_R04.03, FX_R04.31 |
| REL.10 | docs/release/1.0/lage.md:34 | Build and run on Windows and Linux? | To Senare | Answer 2: "Bara macOS (Recommended)" | FX_R18.26 |
| REL.11 | docs/release/1.0/lage.md:197 | Lag-compensated hit judgement | To W10 | It is about the network, which waits | FX_R17.16 |
| REL.12 | docs/release/1.0/lage.md:177 | Own scripts in missions | Struck | Answer 6: not chosen | FX_R10.15 |
| REL.13 | docs/release/1.0/lage.md:178 | Adaptive difficulty | Struck | Answer 6: not chosen | FX_R12.11 |
| REL.14 | docs/release/1.0/lage.md:179 | Bots that learn | Struck | Answer 6: not chosen | FX_R12.12 |
| REL.15 | docs/release/1.0/lage.md:30 | A demo behind the main menu | Built in 1.0 (B): a bot match plays behind the main menu | Answer 6: "Demo bakom huvudmenyn" | FX_R16.13 |
| REL.16 | docs/release/1.0/lage.md:176 | The network (W10) | To W10: its 22 requirements stay `planerad` | "Vi kan avvakta med w10" | FX_R01.10, FX_R13.08, FX_R16.12, FX_R17.01–FX_R17.15, FX_R17.17–FX_R17.20 |
| REL.17 | docs/release/1.0/lage.md:108 | W9 question 1: does the frame-time measurement count as proof of 60 fps? | As built: `:desktop:frameTime` is the proof; it is run again on the release candidate with nothing else running and recorded in the release gate | A timing test means something only on the quiet reference machine | FX_R19.01 |
| REL.18 | docs/release/1.0/lage.md:18 | A crushed object takes no damage; with no room it stays inside the moon | Built in 1.0 (A): a crushed ship or object takes damage, and is destroyed when there is no room | Answer 5: "ett klämt skepp skadas"; W1 question 15 d | FX_R04.28, FX_R04.18 |
| REL.19 | docs/release/1.0/lage.md:14 | Landing limit 60 e/s, wall damage from 80 e/s: a gap | Built in 1.0 (A): the landing limit and the start of wall damage meet (`tuning.json`, then `labb`); text made precise for the speed along the surface (W2.G3b) | Answer 5: "landningsglappet 60–80 e/s" | FX_R02.11 |
| REL.20 | docs/release/1.0/lage.md:44 | A match's time counts real time (`GameMatch.overFor`) | Built in 1.0 (A): game time | FX_R02.13's own text | FX_R02.13 |
| REL.21 | docs/release/1.0/lage.md:28 | No window size in the settings | Built in 1.0 (B): window size chosen in the settings, none below 1024 × 640 | Answer 5: "fönsterstorlek i inställningarna" | FX_R16.06 |
| REL.22 | docs/release/1.0/lage.md:13 | Gamepad buttons cannot be rebound | Built in 1.0 (B): gamepad buttons rebindable per player; the menu keys stay fixed (W3.PA) | Answer 5: "ombindning av handkontrollens knappar" | FX_R02.05 |
| REL.23 | docs/release/1.0/lage.md:27 | No own sound for pickup, refuelling, homing and the new weapons | Built in 1.0 (B); text made precise to the listed events, every weapon's shot among them. The jump, the pulse, a capture and a dry return have no own sound: Known limitation (W8.80.7) | Answer 5: "egna ljud för plock, tankning och de nya vapnen" | FX_R15.02 |
| REL.24 | docs/release/1.0/lage.md:31 | Text size does not reach the editor and the flight lab | Built in 1.0 (B) | Answer 5: "textstorlek i editorn och flyglabbet" | FX_R16.15 |
| REL.25 | docs/release/1.0/lage.md:29 | Missions in Swedish only | Built in 1.0 (B): mission names, briefings, texts and goals in English | Answer 5: "uppdragen på engelska" | FX_R16.09 |
| REL.26 | docs/waves/W5/spelprov.md:380 | The 31 shipped levels' descriptions are Swedish only (found while closing W5.PD) | Built in 1.0 (B), with the missions' English texts, in the same names file and pattern. If it is not in the release candidate, the release notes name it as a Known limitation | An English player reads them in the setup; it is the same kind of work as REL.25 | FX_R16.09 |
| REL.27 | docs/waves/W8/omfang.md:79 | Chapter 9's "Sandlåda, 1–4": a sandbox mode in the game, or the flight lab's? | As built, text made precise: the sandbox is the flight lab's, flown by one (FX_R09.13) | The other nine modes are built and `klar` | FX_R09.01 |
| REL.28 | docs/waves/W0/arkitektur.md:257 | Swedish names in the requirement tracking (`@Krav`, `kravtool`, `kravCheck`, `kravGenerate`) | As built, text made precise: they are proper names, like `FX_R`, and are exempt | `0005` named `@Krav`; renaming touches every marked test for no player's sake | FX_R18.18 |
| REL.29 | docs/release/1.0/lage.md:168 | The umbrella of the level's objects | As built: it follows its parts; it becomes `klar` when FX_R07.03.01–FX_R07.03.16 are | It holds nothing of its own | FX_R07.03 |
| REL.30 | docs/genomforandeplan.md:412 | Gamepads have never been tried with real hardware | Closing list: released on their tests, marked in the release notes as untried with real hardware | Answer 7: "Nej" | FX_R02.04, FX_R02.06, FX_R02.07 |
| REL.31 | – | The release's name and licence | Built in 1.0 (D): the game is "Fysix 2", version 1.0.0; `LICENSE` and the credits say "© 2026 Fysix 2", all rights reserved, with no personal name; third-party licences ship in the package | Answers 3 and 8 | FX_R15.12, FX_R16.13 |
| REL.32 | docs/release/1.0/lage.md:155 | The package: ad hoc signed, not notarised, Apple silicon only | As built: the handbook and release notes give the Gatekeeper step | Notarising needs an Apple developer account; answer 2 | FX_R19.08 |
| REL.33 | – | The wave gates W0 and W2–W9b, unsigned; tags `wave-0` … `wave-9b` | Adopted: one release gate replaces their signatures; no wave tags afterwards; `v1.0.0` holds | The mandate; the plan's step 1 | – |
| REL.34 | – | The `manuell:` lines of open requirements point at wave gates | Adopted: each points to `docs/release/1.0/grindrapport.md` (list in `kravandringar.md`) | Rule 6 above | see `kravandringar.md` |
| REL.35 | – | Kravförslag 1–4 (`docs/waves/W9/kravforslag-utseende.md`) | Adopted: rows W9K.1–W9K.4 | The plan | FX_R16.01, FX_R08.14, FX_R16.08, FX_R16.21 |

### `docs/genomforandeplan.md`, sections 8 and 9

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| PLAN.8a | docs/genomforandeplan.md:401 | Is the game fun? | Closing list: the play session | Only a person | FX_R01.02 |
| PLAN.8b | docs/genomforandeplan.md:402 | How does it sound? | Closing list: the play session (a duel: sound and music) | Only a person | FX_R15.04, FX_R15.05, FX_R15.06 |
| PLAN.8c | docs/genomforandeplan.md:403 | How does the steering feel? | Closing list: the play session (the flight lab) | Only a person | FX_R01.01, FX_R01.06 |
| PLAN.8d | docs/genomforandeplan.md:404 | How does it look in motion? | Closing list: the play session | Only a person | FX_R14.10, FX_R14.15, FX_R16.16 |
| PLAN.8e | docs/genomforandeplan.md:405 | Does a beginner understand? | Closing list, part (b): no beginner has tried; accepted on the tutorial's scripted runs | No beginner is available | FX_R02.16 |
| PLAN.9a | docs/genomforandeplan.md:411 | Render tests on Linux without a screen; a remote build | To Senare: with FX_R18.26; no remote exists | Answer 2 | FX_R18.26 |
| PLAN.9b | docs/genomforandeplan.md:412 | Gamepads on this computer; the gamepad library with libGDX 1.14 | Same as REL.30 | Answer 7 | FX_R02.04, FX_R02.06 |
| PLAN.9c | docs/genomforandeplan.md:413 | Is scene2d with VisUI enough for the editor? | Done since (W5): the editor is built on it; FX_R18.15 is re-audited by stream C | Built | FX_R18.15 |
| PLAN.9d | docs/genomforandeplan.md:414 | Frame time on integrated graphics at full load | Done since (W9, `:desktop:frameTime`); measured again on the release candidate (REL.17) | Measured | FX_R19.01 |

## Decisions by source

Each wave's open questions, its protocol's "Decisions you can give at any time", the builder's choices listed for the customer, the decision notes' unanswered questions and the gate reports' open points. Line numbers are at `693c59f2`, except in the gate reports, which this commit shifts by two lines and whose numbers are given after it.

### W0 gate report (docs/waves/W0/grindrapport.md)

The human check (sections 1–3) is answered word for word in the report; no question to the customer is open. Only the open points remain.

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W0.O1 | docs/waves/W0/grindrapport.md:116 | Eight unanswered questions on `sim.api` before W1's freeze | Done since (docs/adr/0010): each of the eight decided in W1 | Decided in its table | – |
| W0.O2 | docs/waves/W0/grindrapport.md:117 | `RenderStage` cannot do a two-pass glow, lacks `resize`, leaks | Done since (docs/adr/0036, 0100): stays a draft; `RenderStage.prepare` and `GlowStage` built in W9 | W9's glow is built on it | – |
| W0.O3 | docs/waves/W0/grindrapport.md:118 | `FrameContext` and `Ring` to move to `client-core` | Done since (W1): both in `clientcore.api` | In the code | – |
| W0.O4 | docs/waves/W0/grindrapport.md:119 | The planted faults against the build are done by hand; should be a script | As built: planted by hand at gates; `tools/hooks/test-hooks.sh` checks the hooks | Accepted; no player effect | – |
| W0.O5 | docs/waves/W0/grindrapport.md:120 | A dependency given as a jar file is not stopped by the pure-module rule | As built: accepted, as `docs/adr/0009` (Följder) says | Stops mistakes, not intent | FX_R18.03 |
| W0.O6 | docs/waves/W0/grindrapport.md:121 | `archtest` cannot see `client-gdx` and `desktop` | Done since: `archtest` reads both (`ArchitectureTest`, `archtest/build.gradle.kts:7–8`); the libGDX rule is Built in 1.0 (C) | In the code | FX_R18.02 |
| W0.O7 | docs/waves/W0/grindrapport.md:122 | `pre-push` hook and GitHub Actions never run; no remote | Known limitation: no remote; `ci.yml` unrun; release built and checked locally | No remote exists | – |
| W0.O8 | docs/waves/W0/grindrapport.md:123 | Windows and Linux untried, render tests without a screen too | To Senare: with FX_R18.26 (customer: "Bara macOS (Recommended)") | Customer's answer of 2026-12-21 | FX_R18.26 |
| W0.O9 | docs/waves/W0/grindrapport.md:124 | Render tests need a logged-in session | As built: the build wakes the screen on macOS; accepted | Release is checked on this Mac | – |
| W0.O10 | docs/waves/W0/grindrapport.md:125 | Thin lines uneven at the wave front; glow a placeholder | Done since (docs/adr/0100): W9's two-step glow; line look reviewed in W9's image rounds | Replaced | FX_R14.03 |
| W0.O11 | docs/waves/W0/grindrapport.md:126 | Wave-front height test has a small margin | As built: accepted; it has not failed falsely since | Test note only | – |
| W0.O12 | docs/waves/W0/grindrapport.md:127 | Window fills, moves smoothly, resizes, Esc closes: not confirmed | Closing list: the play session starts the package from Finder | A person's check | FX_R16.07 |
| W0.O13 | docs/waves/W0/grindrapport.md:128 | ADR hook accepts any file; formats outside `api` unguarded | As built: accepted; reviews catch it | Process note | – |
| W0.O14 | docs/waves/W0/grindrapport.md:129 | Tool versions newest at choice | As built: no problem seen | Nothing to decide | – |
| W0.O15 | docs/waves/W0/grindrapport.md:130 | Rules see use, not behaviour | As built: accepted, as `docs/adr/0007` says | Reviews cover the rest | – |

### W1 gate report (docs/waves/W1/grindrapport.md) and protocol (docs/waves/W1/spelprov-protokoll.md)

The gate is passed (2026-11-28, "jättebra, perfekt, bygg klart allt, detta funkar bra!"). Its open questions are listed at grindrapport.md:154–173.

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W1.Q1 | docs/waves/W1/grindrapport.md:110 | Is it fun to fly in gravity: continue or rethink? | Answered (W1 grindrapport.md:164–170): "bygg klart allt" = continue | Customer's words | FX_R01.02 |
| W1.Q2 | docs/waves/W1/grindrapport.md:111 | Did the ship turn at once and glide with the right inertia? | Closing list: play session, flight lab | Feel | FX_R01.01 |
| W1.Q3 | docs/waves/W1/grindrapport.md:112 | Was gravity clear and usable (fall, land, orbit, sling)? | Closing list: play session, flight lab | Feel | FX_R01.02 |
| W1.Q4 | docs/waves/W1/grindrapport.md:113 | Game or simulator? | Closing list | Feel | FX_R01.06 |
| W1.Q5 | docs/waves/W1/grindrapport.md:114 | Ship the right size on screen? | Closing list: play session, the display (the auto zoom of W2 replaced the fixed start view) | Look | FX_R08.02, FX_R08.10 |
| W1.Q6 | docs/waves/W1/grindrapport.md:115 | Ship centred; picture stops at the level's edge; stars show motion? | Closing list (camera built per the customer's 15 a, docs/adr/0015; FX_R08.18 `klar` on tests) | Only the customer can say it is what was meant | FX_R08.18, FX_R14.09 |
| W1.Q7 | docs/waves/W1/grindrapport.md:116 | Window/full screen with F, no black, no mode change? | Closing list | A person's check on the screen | FX_R16.07 |
| W1.Q8 | docs/waves/W1/grindrapport.md:117 | Picture smooth, no jerks? | Closing list | Motion only a person sees | FX_R04.01 |
| W1.Q9 | docs/waves/W1/grindrapport.md:118 | What did you miss most? | Closing list: the 1.0 play session's own open question replaces it | Open question | – |
| W1.Q10 | docs/waves/W1/grindrapport.md:119 | Are your final lab values the best? | As built: the shipped values in `assets/data/tuning.json` stand; they have been tuned in every wave since | Lab values of W1 are long replaced | FX_R01.07 |
| W1.Q11 | docs/waves/W1/grindrapport.md:123 | Picture fills the window, no black edges? | Closing list (with W0.O12) | A person's check | FX_R16.07 |
| W1.Q12 | docs/waves/W1/grindrapport.md:124 | Picture follows a resized window? | Closing list (with W0.O12) | A person's check | FX_R16.07 |
| W1.Q13 | docs/waves/W1/grindrapport.md:125 | Did Esc close the program? | As built: Esc now pauses in play and goes back in menus; the program quits from the main menu (FX_R16.05, stream C re-audits) | The question's behaviour was replaced in W3 | FX_R16.05 |
| W1.Q14 | docs/waves/W1/grindrapport.md:129 | The 18 bigger-than-wave requirements follow to later waves? | Answered (W1 grindrapport.md:146, 157): "Ja, …" | Customer's words | FX_R07.03.05 and the 17 others of grindrapport.md:155 |
| W1.Q15a | docs/waves/W1/grindrapport.md:130 | Camera offset capped by the build | Answered (W1 grindrapport.md:147, docs/adr/0015): ship centred, picture stops at the edge; FX_R08.01 struck, FX_R08.18 added | Customer's words | FX_R08.01, FX_R08.18 |
| W1.Q15b | docs/waves/W1/grindrapport.md:130 | Zoom 1 = 720 e of height on every screen, not 1 e per pixel | As built: the same share of the world shows on every screen (docs/adr/0011); chapter 3's units read so | Fair on every screen; not a requirement in krav.yaml | – |
| W1.Q15c | docs/waves/W1/grindrapport.md:130 | A key acts within 1/60 s, not 1/120 s | As built, text made precise: keys are read each frame and act in that frame's first step | Input is read per frame at 60 fps | FX_R19.03 |
| W1.Q15d | docs/waves/W1/grindrapport.md:130 | An object at a wall is overrun by a moving moon | Built in 1.0 (A): a crushed object with no room is destroyed | The plan's item with FX_R04.28 | FX_R04.18, FX_R04.28 |
| W1.Q16 | docs/waves/W1/grindrapport.md:134 | Speed cap: A (450 max) or B (450 falls back) | Answered (W1 grindrapport.md:148): "16.B" | Customer's words | FX_R04.15 |
| W1.Q16B | docs/waves/W1/grindrapport.md:173 | Follow-up to B: may thrust in free space take the ship over 450? | As built, text made precise: no; the engine does not raise speed above the soft cap plus local escape speed; speed above the cap falls back only in open space (docs/adr/0016) | The builder's default since W2; slings keep their gain | FX_R04.15 |
| W1.O1 | docs/waves/W1/grindrapport.md:80 | Keys, full screen, saving on Esc, motion not tried in the window | Closing list: play session from the package | A person's check | FX_R16.07 |
| W1.O2 | docs/waves/W1/grindrapport.md:81 | Only macOS; state sum and images not compared on another system | To Senare: with FX_R18.26 and FX_R04.03's comparison between systems | Customer's "Bara macOS" | FX_R18.26, FX_R04.03 |
| W1.O3 | docs/waves/W1/grindrapport.md:82 | Last fixes not re-reviewed | Done since: every later gate reviewed the whole code | Superseded | – |
| W1.O4 | docs/waves/W1/grindrapport.md:83 | `LabSession` does too much; split before W2 | Done since (docs/adr/0020): split in W3 | Built | – |
| W1.O5 | docs/waves/W1/grindrapport.md:84 | Free objects do not collide with each other or the ship | Done since (W3–W4): collisions by mass | Built | FX_R04.20 |
| W1.O6 | docs/waves/W1/grindrapport.md:85 | Rules cannot see `desktop` calling the simulation directly | Done since: `archtest` reads `desktop`; internals stay inside (`ArchitectureRules.internalsStayInside`); calls through `sim.api` are allowed | `desktop` may use `api` | FX_R18.03 |
| W1.O7 | docs/waves/W1/grindrapport.md:86 | Ship small at the start view | Done since (W2, docs/adr/0017): automatic zoom; look in the play session (W1.Q5) | Replaced | FX_R08.02 |
| W1.O8 | docs/waves/W1/grindrapport.md:87 | Zoom 0.5–0.17: ship 6–2 px with no mark | Done since (W2): the ring with arrow, never under 6 px | Built | FX_R08.10 |
| W1.O9 | docs/waves/W1/grindrapport.md:88 | Tag `wave-0` not set | As built: no wave tags are set afterwards; `v1.0.0` holds (release gate) | ADR 0131's gate rule | – |
| W1.O10 | docs/waves/W1/grindrapport.md:89 | FX_R11.14 proposed to W5 | Done since (W2): FX_R11.14 `klar` (W2 grindrapport.md:46) | Built | FX_R11.14 |
| W1.O11 | docs/waves/W1/grindrapport.md:90 | An object at a wall overrun by a moving moon | Built in 1.0 (A): as W1.Q15d | Plan's item | FX_R04.18, FX_R04.28 |

### W2 gate report (docs/waves/W2/grindrapport.md) and protocol (docs/waves/W2/spelprov-protokoll.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W2.PA | docs/waves/W2/spelprov-protokoll.md:45 | Speed cap: may thrust in free space take the ship over 450? | As built, text made precise: no (= W1.Q16B) | Default since W2 | FX_R04.15 |
| W2.PB | docs/waves/W2/spelprov-protokoll.md:46 | Camera: "edge" read as the level's outer edge, not inner walls. As meant? | As built: the picture stops at the level's outer edge; the customer sees it in the play session | Literal reading of the customer's 15 a; FX_R08.18 `klar` on tests | FX_R08.18 |
| W2.PC1 | docs/waves/W2/spelprov-protokoll.md:47 | The same share of the world on every screen | As built (= W1.Q15b) | docs/adr/0011 | – |
| W2.PC2 | docs/waves/W2/spelprov-protokoll.md:47 | A key acts within 1/60 s | As built, text made precise (= W1.Q15c) | Input per frame | FX_R19.03 |
| W2.PC3 | docs/waves/W2/spelprov-protokoll.md:47 | A crushed object with no room stays inside the moon | Built in 1.0 (A): destroyed instead | Plan's item | FX_R04.18, FX_R04.28 |
| W2.G3a | docs/waves/W2/grindrapport.md:92 | Precision: no sling bonus after touching the body | As built, text made precise: a ship that touches the body during the pass gets no bonus | Built and tested since W2 | FX_R04.14 |
| W2.G3b | docs/waves/W2/grindrapport.md:92 | Precision: landing also needs low speed along the surface | As built, text made precise: landing needs speed along the surface at most `landing.maxSlide` (20 e/s); stream A makes the landing limit and wall damage meet | Built since W2 | FX_R02.11 |
| W2.G4 | docs/waves/W2/grindrapport.md:93 | The builder's reading of "bygg klart allt": build on without waiting at each gate | Answered (docs/adr/0037): "Perfekt, kör alla waves med validering och verifiering, …" | Customer's words | – |
| W2.O1 | docs/waves/W2/grindrapport.md:64 | No person has seen W2 in motion | Closing list: play session (flight lab, a duel) | A person's check | FX_R08.02, FX_R04.14 |
| W2.O2 | docs/waves/W2/grindrapport.md:65 | Five flights after W1, version unknown | As built: no action | Record only | – |
| W2.O3 | docs/waves/W2/grindrapport.md:66 | `World` and `LabSession` split in W3 | Done since (docs/adr/0020) | Built | – |
| W2.O4 | docs/waves/W2/grindrapport.md:67 | `DrawList`, `RenderStage`, `FrameContext` frozen at W3 | Done since (docs/adr/0034, 0036) | Decided | – |
| W2.O5 | docs/waves/W2/grindrapport.md:68 | Crushing gives many events and a false `Crushed` | Built in 1.0 (A): crushing reworked with FX_R04.28; repeated landing sounds are held back since docs/adr/0036 | Plan's item | FX_R04.28 |
| W2.O6 | docs/waves/W2/grindrapport.md:69 | Landing on a moving moon is harder (2 of 8 unaided) | Closing list: feel | Only a flight shows it | FX_R04.26, FX_R04.27 |
| W2.O7 | docs/waves/W2/grindrapport.md:70 | Text does not shrink under 720 px height | As built: the screens are laid out from 1024×640 (FX_R16.18); smaller windows are not supported | W9's text pass set the floor | FX_R16.18 |
| W2.O8 | docs/waves/W2/grindrapport.md:71 | Only macOS | To Senare (= W1.O2) | Customer's "Bara macOS" | FX_R18.26 |
| W2.O9 | docs/waves/W2/grindrapport.md:72 | Tags `wave-0`, `wave-2` | As built (= W1.O9): `v1.0.0` holds | ADR 0131's gate rule | – |

### W3 gate report (docs/waves/W3/grindrapport.md), protocol (docs/waves/W3/spelprov-protokoll.md), omfang.md and krav-catch-up-2.md

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W3.G1 | docs/waves/W3/grindrapport.md:34 | Slower zoom while firing also for the shared camera, or a player's own only? | As built, text made precise: the automatic zoom, own and shared, changes at most half as fast while firing; hand zoom keys are not slowed (also krav-catch-up-2.md N4) | Built and tested so (docs/adr/0038) | FX_R08.16 |
| W3.PA | docs/waves/W3/spelprov-protokoll.md:144 | Menu keys (arrows, Enter, Space, Esc) cannot be changed. OK? | As built, text made precise: the menu keys are fixed so no setting locks a player out; all play keys and gamepad buttons are rebindable (gamepad rebinding Built in 1.0 (B)) | Safety; docs/adr/0029 | FX_R02.05 |
| W3.PB | docs/waves/W3/spelprov-protokoll.md:145 | Menus and display drawn as text, not scene2d | As built: menus and display drawn by the game's own painters in the cockpit look (docs/adr/0125–0128); the editor uses scene2d with VisUI | A departure from the plan, not a requirement | FX_R16.04, FX_R18.15 |
| W3.PC | docs/waves/W3/spelprov-protokoll.md:146 | Loose objects stop shots but are not pushed | Done since (W4): shots push loose objects | Built | FX_R04.20, FX_R05.03 |
| W3.PD | docs/waves/W3/spelprov-protokoll.md:147 | The brake uses no fuel. OK? | Done since: the brake burns fuel like the engine (`Abilities.java:99–110`) | Built | FX_R06.04.10 |
| W3.PE | docs/waves/W3/spelprov-protokoll.md:148 | Without auto zoom the scale is fixed at 600 e to the top edge | As built: 2 × `camera.openView` (300) = 600 e (`GameView.fixedHalf`) | Tested; in data | FX_R09.14, FX_R08.11 |
| W3.PF | docs/waves/W3/spelprov-protokoll.md:149 | Players' colours and marks | As built: four player colours of the eight, each with its own mark (`Palette`), colour-vision choices since W9; readability in the play session | Built | FX_R14.19, FX_R16.10 |
| W3.PG | docs/waves/W3/spelprov-protokoll.md:150 | The font `lsans-15`'s licence unchecked | Built in 1.0 (C): `lsans-15` is no longer drawn (Titillium Web, Audiowide; docs/adr/0103, 0123); it only ships unused in libGDX's jar; stream C writes its source and licence in `docs/material.md` | Plan's item | FX_R15.12 |
| W3.PH | docs/waves/W3/spelprov-protokoll.md:151 | Shots have their own hard cap, 2,100 e/s | As built, text made precise: a shot's hard cap is the hard cap plus its weapon's muzzle speed (`Combat.java:428`) | A shot always leaves a ship at top speed | FX_R04.15, FX_R06.01 |
| W3.PI | docs/waves/W3/spelprov-protokoll.md:152 | Values that differ from chapter 21 (wall damage, shield, cannon, mass, gravity, widths, zoom times) | As built: the values in `assets/data` stand; chapter 21's numbers are starting values, not requirements | Tuned and measured by soak, lab and balance tests since | FX_R01.07 |
| W3.PJ | docs/waves/W3/spelprov-protokoll.md:162 | Grottan's start points 194 e up; an idle ship loses its lives | As built: the level's start points and 2 s protection stand | Idle players losing is fair | FX_R02.10 |
| W3.PK | docs/waves/W3/spelprov-protokoll.md:163 | A protected ship that rams hurts the other but not itself | As built | Protection protects its holder only (docs/adr/0023, 0024) | FX_R02.10, FX_R05.12 |
| W3.PL | docs/waves/W3/spelprov-protokoll.md:164 | The soft cap in Grottan acts like air drag (~570 e/s falling) | As built | FX_R04.15's soft cap under Modern | FX_R04.15 |
| W3.OM1 | docs/waves/W3/omfang.md:66 | Ammunition cost must be 0 until ships carry ammunition | Done since (W8): bomb, mine and missile cost 1 round each | Built | FX_R06.03 |
| W3.OM2 | docs/waves/W3/omfang.md:67 | Weapon mounts are a list; the first is the main weapon | As built | docs/adr/0021 | – |
| W3.OM3 | docs/waves/W3/omfang.md:68 | HUD: weapon name from data; Duel's goal fixed text | As built: each mode and mission gives its own goal text since W7–W8 | Built | FX_R16.01 |
| W3.OM4 | docs/waves/W3/omfang.md:69 | Flight time = time in play not landed; fuel = what left the tank | As built | docs/adr/0026 | FX_R13.01 |
| W3.OM5 | docs/waves/W3/omfang.md:70 | No music yet | Done since (W9, docs/adr/0101); how it sounds in the play session | Built | FX_R15.06 |
| W3.KC-N2 | docs/waves/W3/krav-catch-up-2.md:166 | Sling entry speed measured absolutely, not against a moving body | As built: measured in the level's frame | The text does not say; every shipped sling body is at rest or slow | FX_R04.14 |
| W3.KC-N6 | docs/waves/W3/krav-catch-up-2.md:169 | Is the results screen a menu Esc goes back from? | As built, text made precise: the results screen is left through its rows; Esc does nothing there (`GameFlow.back()`) | A result is not dismissed by accident | FX_R16.05 |
| W3.O1 | docs/waves/W3/grindrapport.md:74 | The 19 Must requirements not `klar` | As built: each is given its action in `docs/release/1.0/lage.md` | Release covers them | – |
| W3.O2 | docs/waves/W3/grindrapport.md:75 | The customer's decisions A–L and omfang's precisions | As the W3.P* and W3.OM* rows | – | – |
| W3.O3 | docs/waves/W3/grindrapport.md:80 | The game's text is Swedish only | Done since (W5, docs/adr/0059): Swedish and English; missions in English Built in 1.0 (B) | Built | FX_R16.09 |
| W3.O4a | docs/waves/W3/grindrapport.md:83 | Physics N18: a ram against a ship at a wall missed when the rammer bounces | Known limitation: rare; release notes | Not seen in soak | FX_R04.20 |
| W3.O4b | docs/waves/W3/grindrapport.md:84 | Physics N21: separation time grows with wall edges | As built: `perf` holds the step-time limit on the shipped levels | Measured | FX_R19.02 |
| W3.O4c | docs/waves/W3/grindrapport.md:86 | Architecture N10: no test for FX_R18.02 | Built in 1.0 (C): an `archtest` rule | Plan's item | FX_R18.02 |
| W3.O4d | docs/waves/W3/grindrapport.md:87 | Architecture N11: duel reference sum blind to collision changes | As built: accepted; collision behaviour has its own tests | Test note | – |
| W3.O4e | docs/waves/W3/grindrapport.md:88 | Architecture N12: hook does not guard frozen types outside `api` | As built: accepted; reviews catch it | Process note | – |
| W3.O4f | docs/waves/W3/grindrapport.md:89 | Architecture N13: ADRs edited after the fact | As built: changes since are written as dated addenda | Practice since W4 | – |
| W3.O4g | docs/waves/W3/grindrapport.md:90 | Architecture N14: the rule for unknown settings is in no ADR | As built: accepted | Behaviour tested | – |
| W3.O4h | docs/waves/W3/grindrapport.md:91 | Architecture N15: state sum leaves out class, weapon, team, ability | As built: accepted; the sum is a check, not the replay | Replays tested by outcome | FX_R04.03 |
| W3.O4i | docs/waves/W3/grindrapport.md:92 | Architecture N16: constants and smoke methods in code | Built in 1.0 (C): tuning numbers moved to data or justified | Plan's item | FX_R01.07 |
| W3.O4j | docs/waves/W3/grindrapport.md:94 | Requirements N11: crash damage tested only between equal masses | As built: accepted | Test note | FX_R04.20 |
| W3.O4k | docs/waves/W3/grindrapport.md:95 | Requirements N12: smoke test fails only on a severe log line | As built: accepted | Test note | FX_R19.06 |
| W3.O4l | docs/waves/W3/grindrapport.md:96 | Requirements N15: no 2,100 e/s shot at a thin wall | As built: the swept test covers walls at the hard cap | Test note | FX_R04.18 |
| W3.O4m | docs/waves/W3/grindrapport.md:98 | Images N9: silent sound port logs false errors | As built: accepted | Test log only | – |
| W3.O4n | docs/waves/W3/grindrapport.md:99 | Images N10: no image of fixes since `dc3eca1` | Done since: every client change since has new references (W4–W9 image rounds) | Superseded | – |
| W3.O4o | docs/waves/W3/grindrapport.md:100 | Images N11: three older notes in the shared view | Accepted with the image notes ("Image-review notes") | Group rule | – |
| W3.O4p | docs/waves/W3/grindrapport.md:101 | Images N12: references change with English | Done since (W5, W9) | Superseded | – |
| W3.O4q | docs/waves/W3/grindrapport.md:103 | Telemetry N11: two ships may stay touching long | As built: accepted; soak shows no locked match | Measured | – |
| W3.O4r | docs/waves/W3/grindrapport.md:104 | Telemetry N12: per-match data soak lacks | As built: accepted | Tool note | – |
| W3.O4s | docs/waves/W3/grindrapport.md:105 | Four-player Grottan draws; slot 1's edge with three | As built: accepted; fairness of four people is the play session's | Older finding | FX_R07.14 |
| W3.O4t | docs/waves/W3/grindrapport.md:106 | A ship at a pile's bottom flips landed/not landed | As built: only the sound is held back (docs/adr/0036) | No player effect | FX_R04.27 |

### ADRs 0009–0029 (W0–W3)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| ADR0009.F3 | docs/adr/0009-godkannanden-och-preciseringar-efter-slutgranskningen-av-w0.md:42 | Before `sim.api`'s freeze: player slots, `stateHash()` across platforms, sign of `turn` | Done since (docs/adr/0010) | Decided in W1 | – |
| ADR0010.1 | docs/adr/0010-banformat-v1-och-simuleringens-granssnitt.md:7 | Eight `sim.api` questions | Done since: answered in its own table | – | – |
| ADR0013.77 | docs/adr/0013-efter-granskningen-av-w1.md:77 | Three precisions wait for the customer (camera cap, zoom 1, key delay) | As W1.Q15a (Answered), W1.Q15b and W1.Q15c (As built) | – | FX_R08.01, FX_R19.03 |
| ADR0015.24 | docs/adr/0015-kameran-haller-skeppet-i-mitten.md:24 | How the picture stops at an edge while the zoom changes | Done since (W2, docs/adr/0017): `Camera` with `AutoZoom` | Built | FX_R08.18 |
| ADR0016.13 | docs/adr/0016-landning-fartak-och-banprognos.md:13 | The unanswered follow-up on thrust over the cap in free space | As built (= W1.Q16B) | – | FX_R04.15 |
| ADR0017.44 | docs/adr/0017-automatisk-zoom-och-flyghjalp.md:44 | Does the camera feel right near a planet? | Closing list (= W2.O1) | Feel | FX_R08.02, FX_R08.03 |

ADRs 0014, 0018, 0022, 0027 and 0029 hold no open question to the customer (the grep hits are about API queries); 0029's fixed menu keys are W3.PA.

### W4 gate report (docs/waves/W4/grindrapport.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W4.G1 | `docs/waves/W4/grindrapport.md:82` | Shots in a wave or jet pushed as if they weighed at least 50: right? | As built: `wave.leastMass` 50 in `tuning.json`, used by `Waves.java:269` and `Jets.java:91`; text made precise | At 5 a ship's own shots came back and destroyed it; 50 is a tuning value | FX_R05.08, FX_R14.02 |
| W4.G2 | `docs/waves/W4/grindrapport.md:83` | Is level C (exhaust, sparks, smoke) part of "everything that moves"? | As built: particles are picture, not objects; they feel gravity, not waves (the decided row on FX_R05.02, FX_R05.06, FX_R01.03); FX_R05.08 text made precise | Already decided for 1.0 | FX_R01.03, FX_R05.08, FX_R14.02 |
| W4.G3 | `docs/waves/W4/grindrapport.md:84` | Should the step-time test include eight live waves? | As built: `StepTimeTest` runs the same load with eight live waves (1.15 ms against 1.19 ms); text made precise to name the waves, and the 4 ms limit is asserted for that run too (one assertion, stream C) | FX_R19.02 says "vid samma last", and FX_R19.01's load has 8 waves; today only the run without waves is asserted | FX_R19.02 |
| W4.G4 | `docs/waves/W4/grindrapport.md:85` | Explosions sized in three steps by mass, only shrapnel by mass itself: enough for "scaled by the mass"? | As built: the wave's size (small/medium/large) follows the mass; flash, sparks, smoke, sound and shake scale with the wave's push; shrapnel with the mass (`0048`); text made precise | Mass-exact sizes would need the mass in `Exploded`; no player tells two masses in one step apart | FX_R14.13, FX_R14.05 |
| W4.G5 | `docs/waves/W4/grindrapport.md:86` | Is the bomb's wave "large"? | As built: the bomb is a close weapon with its own blast (push 2,500, reach 250, `bomb.json`, `0055`), outside the three sizes | Changed at the gate; "large" no longer applies | FX_R06.04.07, FX_R14.05 |
| W4.G6 | `docs/waves/W4/grindrapport.md:87` | A destroyed ship's wave is booked on its destroyer; a destroyer killed by it counts as its own crash. Which booking? | As built: kept as the telemetry review (N4) describes | Consistent with shrapnel belonging to the wreck's player (`0041`); affects only statistics | FX_R13.03 |
| W4.G7a | `docs/waves/W4/grindrapport.md:88` | Sound's numbers moved to the tuning file in W9, not W4: acceptable? | Done since (W9, `0101`): sound values lie in `assets/data/audio.json` and the parameter files in `assets/sounds/` | Delivered | FX_R01.07 |
| W4.G7b | `docs/waves/W4/grindrapport.md:88` | State sums compared between platforms moved to W10: acceptable? | To Senare: the comparison between systems in FX_R04.03 (the decided row) | Only macOS is released | FX_R04.03 |
| W4.C1 | `docs/waves/W4/grindrapport.md:90` | Builder's choice: the explosion's pitch falls to 95 Hz (`0038`) | Closing list: how the explosion sounds | Only a person can hear it | FX_R15.01, FX_R14.13 |
| W4.C2 | `docs/waves/W4/grindrapport.md:90` | Builder's choice: the shared camera eases like a player's own and moves at half pace while anyone fires (`0038`) | As built | The builder's reading of FX_R08.16; no fault found in play tests | FX_R08.16 |
| W4.C3 | `docs/waves/W4/grindrapport.md:90` | Builder's choice: the fighter carries the bomb | As built (same as W4.PA) | Since W8 the Fighter and the Defender carry bombs | FX_R06.04.07 |
| W4.C4 | `docs/waves/W4/grindrapport.md:90` | Builder's choice: asteroid shrapnel belongs to no one | As built (same as W4.PC) | No player caused it | FX_R05.09 |
| W4.C5 | `docs/waves/W4/grindrapport.md:90` | Builder's choice: the energy note on K01 (energy set to 100 on refill) | Done since: `Ships.java:265` and `:556` refill to the class's own energy | Fixed in a later wave | FX_R03.01 |
| W4.O1 | `docs/waves/W4/grindrapport.md:72` | Lab scenes for W4's physics (flight lab B4) | Built in 1.0 (A): waves by size, the jet and loose collisions; recoil, the bomb's thrower, determinism with weapons and asteroids are already in `WeaponsScene` | Plan's stream A table | FX_R05.03, FX_R05.05, FX_R05.08 |
| W4.O2 | `docs/waves/W4/grindrapport.md:73` | The bot stops fighting when it touches another ship (telemetry B1) | Done since (W6, `docs/waves/W6/telemetri.md:12`): 0 of 1,000 soak matches with resting contact | Fixed by W6's bots | FX_R12.01 |
| W4.O3 | `docs/waves/W4/grindrapport.md:74` | Tests still due: step time with eight waves, image with eight rings, the window's lines C8 and E01b | Built in 1.0 (B): the image with eight rings (FX_R14.03) and the hand-off line C8 (FX_R14.04); E01b by stream C (FX_R16.05); eight waves see W4.G3 | Plan's stream B and C tables | FX_R14.03, FX_R14.04, FX_R16.05, FX_R19.02 |
| W4.O4 | `docs/waves/W4/grindrapport.md:75` | No shipped level has asteroids | Done since: `skuggsidan.json` and `ovningsfaltet.json` each carry a destructible loose object; whether asteroids work as weapon and tool goes to the closing list (FX_R05.13) | Levels added in later waves | FX_R05.13 |
| W4.O5 | `docs/waves/W4/grindrapport.md:76` | Notes kept: wave damage ignores the self-hit/friendly-fire rules; an event's index for a loose object may point elsewhere after the step; `GameView` is large | As built: a blast hurts everyone in its reach, its thrower and team-mates included (`Waves.java` reads no rule); the other two are engineering notes, not seen in play | A blast is not a shot; the rule set's choices govern shots (FX_R06.08) | FX_R06.08, FX_R14.02 |

### W4 protocol (docs/waves/W4/spelprov.md, section 9)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W4.PA | `docs/waves/W4/spelprov.md:212` | The fighter carries the bomb as its second weapon | As built: Fighter and Defender carry the bomb (`fighter.json` `weapons`) | Ship classes of W8 kept it | FX_R06.04.07 |
| W4.PB | `docs/waves/W4/spelprov.md:213` | The bomb's values (speed, fuse, energy, push, reach, damage) | As built: the gate's values, 150 e/s, 2 s fuse, 30 energy, 2 live, 4 in the magazine, push 2,500, reach 250 (`bomb.json`, `fighter.json`) | Changed at the gate to a close weapon; `WeaponsScene` measures the thrower; the feel is the play session's | FX_R06.04.07, FX_R03.06 |
| W4.PC | `docs/waves/W4/spelprov.md:220` | Shrapnel belongs to the wreck's player; asteroid shrapnel to no one | As built (`0041`, `0043`) | Consistent booking | FX_R05.09 |
| W4.PD | `docs/waves/W4/spelprov.md:221` | Explosions in three sizes; "scaled by the mass" | As built (see W4.G4); FX_R14.13 text made precise | As W4.G4 | FX_R14.05, FX_R14.13 |
| W4.PE | `docs/waves/W4/spelprov.md:226` | The gamepad has no bomb button; the bot does not bomb or allow for recoil | Done since: the gamepad drives every action (`0095`); the bot drops bombs (`DuelBot.java:426`) | Built in W8 and W6 | FX_R02.07, FX_R12.01 |
| W4.PF | `docs/waves/W4/spelprov.md:227` | Shots pushed by waves and jets as if they weighed at least 5 | As built: at 50 (see W4.G1) | Raised at the gate | FX_R05.08, FX_R14.02 |
| W4.PG | `docs/waves/W4/spelprov.md:228` | The collision search tests every pair, not a grid: reword FX_R04.22, build the grid, or decide later? | As built: FX_R04.22 reworded (the decided row: the grid serves walls, ship and shot pairs all tried within `perf`'s step limit) | Already decided for 1.0 | FX_R04.22 |

### W5 gate report (docs/waves/W5/grindrapport.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W5.O1 | `docs/waves/W5/grindrapport.md:121` | Two bots that touch stop fighting; Gruvan's shelf bots fall | Done since (W6, `docs/waves/W6/grindrapport.md:43`, `telemetri.md:12–14`) | Fixed by W6's bots | FX_R12.01 |
| W5.O2 | `docs/waves/W5/grindrapport.md:125` | The camp on Bastionerna, for two people | Closing list: needs two people playing | Only people can judge it; the bot broke a camp 0 times (W6) | FX_R09.01.01 |
| W5.O3 | `docs/waves/W5/grindrapport.md:126` | Scarce fuel and the default load wait for questions 4 and 5; the editor's aids use the bare Fighter | As built (see W5.G4, W5.G5); FX_R11.07 text made precise to the Fighter with a full tank and no equipment (`PhysicsAids.java:43`, 200 e/s²) | Decided below | FX_R03.09, FX_R03.06, FX_R11.07 |
| W5.O4 | `docs/waves/W5/grindrapport.md:127` | `HomeFiles.setAside` reports a name even when the move failed | Built in 1.0 (D): `HomeDirectory.setAside` says the truth when the move fails | Plan's stream D table | FX_R07.10 |
| W5.O5 | `docs/waves/W5/grindrapport.md:128` | Brunnen's wrapping edge has no drawn seam | Built in 1.0 (B): the seam drawn where Brunnen's edge wraps (`SceneBuilder`) | Plan's stream B table | FX_R07.13 |
| W5.O6 | `docs/waves/W5/grindrapport.md:129` | Untested in the window: W4 C8 and E01b, and the window's start | Built in 1.0 (B): C8 (FX_R14.04); E01b (FX_R16.05) and the start (FX_R19.04 by `packageCheck`) by stream C | Plan's stream B and C tables | FX_R14.04, FX_R16.05, FX_R19.04 |
| W5.O7 | `docs/waves/W5/grindrapport.md:130` | Architecture notes kept: N2, N3, N4, N5, N8, N9, N10, N20, N21, N23, N24 | As built: accepted as they are | Engineering notes, none seen in play; no reviewer called them a Defect | – |
| W5.O8 | `docs/waves/W5/grindrapport.md:137` | Image notes N15–N22 (help line, orbit fields, problems list below the panel) | As built: accepted with the image notes ("Image-review notes"); the editor's text size is built in 1.0 (B, FX_R16.15) | Group rule for image notes | FX_R16.15, FX_R07.04 |
| W5.O9 | `docs/waves/W5/grindrapport.md:138` | Physics notes: pulling zones switch the soft cap off (N1); a dry drifting racer never taken back (N2); the predicted path leaves out sling bonuses (N5); a racer can come back inside a moon (N7); no lab scene for W5 (N9) | As built: N1, N2, N5 kept; N7 a known limitation for the release notes; N9 done since (`WorldScene` in `lab`) | N1, N2, N5 are behaviour the build defines and no play test failed on; N7 is rare and untested | FX_R04.15, FX_R16.03, FX_R09.02 |
| W5.O10 | `docs/waves/W5/grindrapport.md:144` | The race gives no notice when the lost-racer rule takes a racer back (+5 s) | As built: the time shows the 5 s; no message | Small; the play session may raise it | FX_R09.02 |
| W5.G1 | `docs/waves/W5/grindrapport.md:150` | "Ändrade regler": the level's standard read as the mode's standard. Right, or should a level name its own? | As built: the mode's standard rule set (`GameData.standardRules`); records kept per level, mode and rule set (`BestTimes`); text made precise | A level naming its own standard needs a format change no player asked for | FX_R13.04 |
| W5.G2 | `docs/waves/W5/grindrapport.md:151` | "Alla lägen ska kunna ha tidsgräns": close for the modes that exist, or wait for W8's? | As built: every mode can have a limit, from the rule set's `timeLimit`, a mission's limit, or a team mode's setup row (2–10 min, `DuelSetup.java:113`); the W8 modes' tests are re-audited by stream C; text made precise | All modes exist now and have a limit | FX_R09.03 |
| W5.G3 | `docs/waves/W5/grindrapport.md:152` | A bot's race time is not saved as a record. Right? | As built | Records are a player's | FX_R13.04, FX_R09.05 |
| W5.G4 | `docs/waves/W5/grindrapport.md:153` | The load: masses, 19 % slower at full load; what should the Fighter fly with by default? | As built: afterburner 0.5, brake 0.3, four bombs of 0.5; the setup starts each player on the class's first equipment and a full magazine (`DuelSetup.java:422`) | The setup lets each player change it; whether the load feels like a choice is the play session's | FX_R03.06 |
| W5.G5 | `docs/waves/W5/grindrapport.md:158` | Scarce fuel is not scarce: raise `fuel.engineRate` or lower `fuel.scarceShare`? | As built: `fuel.scarceShare` 0.3, `fuel.engineRate` 1 | A sling costs no fuel, so it is the cheapest speed as FX_R03.09 says; whether the tank feels scarce is the play session's | FX_R03.09 |
| W5.G6 | `docs/waves/W5/grindrapport.md:159` | The bomb as a close weapon: thrower at 60 e thrown at 157 e/s and hurt 4.4; at 150 e not at all. Right? | As built (`bomb.json`) | Gives a real cost to bombing close, no self-kill | FX_R06.04.07 |
| W5.G7 | `docs/waves/W5/grindrapport.md:160` | The level's bounds: field ≤ 200,000 e, no number beyond 1,000,000, none but zero below 0.000001 | As built (`0052`) | Twice the largest shipped level; protects memory | FX_R07.02 |
| W5.G8 | `docs/waves/W5/grindrapport.md:161` | Level and rule-set names in English too? | Done since (W9, `0103`): `assets/text/names/en.json` names every shipped level and rule set; level descriptions: REL.26 | Built | FX_R16.09 |
| W5.G9 | `docs/waves/W5/grindrapport.md:162` | Profile keys: keyboard only. Right? | As built: a profile keeps keyboard keys; gamepad buttons are set per player in the settings (FX_R02.05, built in 1.0 (B)) | A gamepad is a seat's device, not a person's | FX_R13.11, FX_R02.05 |
| W5.G10 | `docs/waves/W5/grindrapport.md:163` | Racer rules: back after 12 s without nearing the gate (+5 s); dry and landed back after 2 s; held at the edge instead of wrapping into a wall | As built | Keeps races from locking; tested | FX_R09.02 |
| W5.G11a | `docs/waves/W5/grindrapport.md:170` | Named materials for walls | As built: a wall's material is four numbers (bounce, friction, damage, toughness; `editor/defaults.json`); FX_R11.03 text made precise | Every material can be made; names add no play | FX_R11.03 |
| W5.G11b | `docs/waves/W5/grindrapport.md:171` | Angle steps for moved corners | As built: snapping to grid and angle applies while a wall is drawn (`Snapping`) | Moving a corner is a fine adjustment | FX_R11.03 |
| W5.G11c | `docs/waves/W5/grindrapport.md:172` | The editor window's measures in the defaults file | As built | Layout constants, not tuning | FX_R01.07 |
| W5.G11d | `docs/waves/W5/grindrapport.md:173` | A second start point in the flight lab's level | As built | Changes nothing the lab measures | FX_R07.03.16 |
| W5.G11e | `docs/waves/W5/grindrapport.md:174` | Players per level, 4 or 2 | As built: a level is offered when four Fighters can play it under every rule set (`GameData.checkPlayable`) | One rule for shipped and own levels | FX_R07.02 |
| W5.G11f | `docs/waves/W5/grindrapport.md:175` | The orbit's position fields | As built: an orbiting body takes its place from its orbit; its x and y, and the orbit's centre when it circles a body, are unused while it orbits; FX_R07.04 text made precise | The fields are used when the body does not orbit | FX_R07.04 |
| W5.G11g | `docs/waves/W5/grindrapport.md:176` | The mirror's choices | As built: two or four parts; FX_R11.10 reworded (the decided row) | Already decided for 1.0 | FX_R11.10 |

### W5 protocol (docs/waves/W5/spelprov.md, section 11)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W5.PA | `docs/waves/W5/spelprov.md:365` | Walls' material as three numbers, not named; the 15° snap only while drawing | As built (see W5.G11a, W5.G11b) | As W5.G11a | FX_R11.03 |
| W5.PB | `docs/waves/W5/spelprov.md:370` | Several objects chosen show only "n föremål valda"; the default only in the tooltip | As built (`editor.chosenMany`); FX_R11.06 text made precise | Editing one at a time is enough for the editor's tasks | FX_R11.06 |
| W5.PC | `docs/waves/W5/spelprov.md:375` | The mirror and copies: a copy gets no image; a reopened level loses its links | As built: FX_R11.10 reworded (the decided row: the mirror applies to what is drawn while it is on) | Already decided for 1.0 | FX_R11.10 |
| W5.PD | `docs/waves/W5/spelprov.md:380` | What stays Swedish in English: level and rule-set names, level descriptions, the editor's error lines, `.trasig` | Done since (`0103`) for names; missions built in 1.0 (B); as built for the editor's error lines (they name file fields) and the `.trasig` file suffix; level descriptions: REL.26 | Names and missions are what a player meets | FX_R16.09 |
| W5.PE | `docs/waves/W5/spelprov.md:381` | The masses: afterburner 0.5, brake 0.3, four bombs of 0.5 | As built (see W5.G4) | As W5.G4 | FX_R03.06 |
| W5.PF | `docs/waves/W5/spelprov.md:386` | Scarce fuel: 30 % tank, 1 a second; the racing bot finishes on 14 of 30; Klassisk slings give nothing round a still planet | As built (see W5.G5) | As W5.G5 | FX_R03.09 |
| W5.PG | `docs/waves/W5/spelprov.md:392` | "Ändrade regler": the mode's standard, a level cannot name its own | As built (see W5.G1) | As W5.G1 | FX_R13.04 |
| W5.PH | `docs/waves/W5/spelprov.md:393` | Giving a level: the file in the hidden `~/.fysix2/banor/`; the game never shows where | As built: a file put in the folder is offered; the handbook names the folder (D); the other game's offer is tested by stream C | Handbook covers "var filer sparas" | FX_R11.15 |
| W5.PI | `docs/waves/W5/spelprov.md:398` | A time limit: no rule set has one and the duel setup offers none, so a camp can last forever | As built: duels end by the series; team modes offer a limit; a rule set may set `timeLimit` (see W5.G2) | Whether a camp locks Bastionerna is a two-person check (W5.O2) | FX_R09.03 |
| W5.PX1 | `docs/waves/W5/spelprov.md:401` | Should gravity points carry a ship past the soft speed cap (`0054`)? | As built: the soft cap holds outside a body's range; a gravity point's pull does not carry a ship past it | Keeps gravity points from becoming speed boosts | FX_R04.15 |
| W5.PX2 | `docs/waves/W5/spelprov.md:402` | The editor's window constants; should the flight lab name a mode (`0058`)? | As built | Neither is seen in play | FX_R11.01 |
| W5.PX3 | `docs/waves/W5/spelprov.md:403` | The frozen interfaces changed by `0059` | As built: accepted; the release gate replaces the wave freezes | Nothing in a released format depends on them | FX_R16.09 |

### ADRs 0037–0064 (W4 and W5)

ADRs 0065 and 0066 belong to W6 and are mapped there.

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| ADR0037.1 | `docs/adr/0037-building-w4-to-w9-before-the-customers-checks.md:38` | `wave-2` to `wave-9` stay unset until the customer signs | As built: no wave tags are set; the release gate replaces the signatures and `v1.0.0` holds | Release decision of ADR 0131 | – |
| ADR0038.1 | `docs/adr/0038-what-the-audit-catch-up-changed.md:14` | Does the explosion falling to 95 Hz still sound right? | Closing list (same as W4.C1) | Only a person can hear it | FX_R15.01 |
| ADR0038.2 | `docs/adr/0038-what-the-audit-catch-up-changed.md:20` | Did FX_R08.16 mean a player's own camera only? | As built (same as W4.C2) | As W4.C2 | FX_R08.16 |
| ADR0041.1 | `docs/adr/0041-a-ships-explosion.md:25` | Shrapnel booked on the wreck's player: the builder's reading | As built (same as W4.PC) | As W4.PC | FX_R05.09 |
| ADR0044.1 | `docs/adr/0044-the-bomb.md:22` | The fighter carries the bomb | As built (same as W4.PA) | As W4.PA | FX_R06.04.07 |
| ADR0045.1 | `docs/adr/0045-how-many-objects-and-how-fast.md:28` | The grid serves walls only | As built (same as W4.PG) | Already decided for 1.0 | FX_R04.22 |
| ADR0052.1 | `docs/adr/0052-a-level-says-how-its-world-behaves.md:46` | The field's size limit, the builder's choice | As built (same as W5.G7) | As W5.G7 | FX_R07.02 |
| ADR0054.1 | `docs/adr/0054-gravity-points-and-the-objects-of-a-level.md:18` | Should a gravity point carry a ship past the soft cap? | As built (same as W5.PX1) | As W5.PX1 | FX_R04.15 |
| ADR0054.2 | `docs/adr/0054-gravity-points-and-the-objects-of-a-level.md:56` | Is Solvinden still fair with its wind at 1,200 e/s? | Closing list: fairness of a race | Only play can tell | FX_R07.02 |
| ADR0055.1 | `docs/adr/0055-what-the-w4-gate-fixed-and-what-it-freezes.md:37` | Who a destroyed ship's wave is booked on | As built (same as W4.G6) | As W4.G6 | FX_R13.03 |
| ADR0055.2 | `docs/adr/0055-what-the-w4-gate-fixed-and-what-it-freezes.md:38` | Wave damage ignores the self-hit and friendly-fire rules | As built (same as W4.O5) | As W4.O5 | FX_R06.08 |
| ADR0056.1 | `docs/adr/0056-the-race.md:23` | "First to the finish" as its own ending is not built: enough? | As built: a race ends when all have finished or its time is out | Best time already shows who was first | FX_R09.02 |
| ADR0057.1 | `docs/adr/0057-best-times-in-the-players-own-files.md:24` | May the level's standard differ from the mode's? | As built (same as W5.G1) | As W5.G1 | FX_R13.04 |
| ADR0058.1 | `docs/adr/0058-the-editors-logic.md:69` | Should a copy get mirror images? | As built (same as W5.PC) | Already decided for 1.0 | FX_R11.10 |
| ADR0058.2 | `docs/adr/0058-the-editors-logic.md:97` | Should the flight lab name a mode? | As built (same as W5.PX2) | As W5.PX2 | FX_R11.01 |
| ADR0059.1 | `docs/adr/0059-the-interface-in-swedish-and-english.md:27` | Names from data files not translated | Done since (same as W5.G8) | Built in W9 | FX_R16.09 |
| ADR0059.2 | `docs/adr/0059-the-interface-in-swedish-and-english.md:31` | `.trasig` suffix kept in the English notice? | As built | A file suffix, not a text | FX_R16.09 |
| ADR0060.1 | `docs/adr/0060-equipment-and-ammunition-weigh.md:78` | The masses are the builder's choice | As built (same as W5.G4) | As W5.G4 | FX_R03.06 |
| ADR0060.2 | `docs/adr/0060-equipment-and-ammunition-weigh.md:97` | Checks wait for what the Fighter flies by default | As built: the setup's default (W5.G4) stands; the check uses what a pilot starts with | As W5.G4 | FX_R03.06 |

### W6 gate report (docs/waves/W6/grindrapport.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W6.G1 | docs/waves/W6/grindrapport.md:112 | Freeze level format 6 at the W6 gate, or leave it open to W7? | Done since (`0072`, level format 7 with migration): format 6 frozen; W7's additions came as format 7 | Built that way; format 8+ followed; nothing to undo | – |
| W6.G2 | docs/waves/W6/grindrapport.md:113 | A dry player in the Waves: brought back at start with full repair, or lose a life / stay? | As built: brought back at its start, fuelled and repaired, lives kept | Keeps the mode playable; no requirement asks otherwise | FX_R09.01.04 |
| W6.G3 | docs/waves/W6/grindrapport.md:114 | Should a mine's "lets its team pass" also cover a teammate's ram? | As built: the team passes on approach; a ram on an armed mine sets it off (`Mines.java:46`) | Consistent physical rule; no requirement text conflicts | FX_R07.03.14 |
| W6.G4 | docs/waves/W6/grindrapport.md:115 | Is "not yet armed" = solid, harmless to touch, but set off by shot/blast right? | As built | Matches the requirement's arming; tested | FX_R07.03.14 |
| W6.G5 | docs/waves/W6/grindrapport.md:116 | Is a mine-laying turret wanted as a new object? | As built: refused; no such object | No requirement asks for it; not overworked | – |
| W6.G6 | docs/waves/W6/grindrapport.md:117 | Should harder turrets lead for zone drag/current and gravity? | As built: turrets lead for shot speed and level drag, not gravity; difficulty from the level's values (taken decision FX_R06.10) | Recorded decision of the plan; text made precise | FX_R06.10 |
| W6.G7 | docs/waves/W6/grindrapport.md:118 | Null tightening without new versions: were such files ever meant to be read? | As built: nulls refused, no migration | No writer ever produced them; no player has such files | – |
| W6.G8 | docs/waves/W6/grindrapport.md:120 | The builder's choices for W6 in `omfang.md`, `0062`, `0063`, `0065`, `0066`, `0069` stand, open to the customer | As built: every listed builder's choice is kept | Default as built; none is contradicted by a requirement | FX_R12.01–.07, FX_R11.22–.23 |

### W6 gate report, open points (docs/waves/W6/grindrapport.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W6.O1 | docs/waves/W6/grindrapport.md:78 | Bots never destroyed a camper on a Bastionerna pad | As built: no anti-camping rule | No requirement asks for one; bots are judged in the play session's duel | FX_R12.04 |
| W6.O2 | docs/waves/W6/grindrapport.md:79 | Turret difficulty promised in `0062` was not built | As built: decided by the taken FX_R06.10 decision; text made precise | The plan's decision | FX_R06.10 |
| W6.O3 | docs/waves/W6/grindrapport.md:80 | The Waves' rescue covers only an upright landed ship and is free | As built | Same as W6.G2; a stranded tilted ship is rare and still ends the wave by the clock or lives | FX_R09.01.04 |
| W6.O4 | docs/waves/W6/grindrapport.md:83 | Physics notes N1, N3–N6, N8, N9 (pushed ship on another 0.15 s; turret misses coasting ship; moon through anchored mines; lead-out where walls share an edge; teammates ram mines; start on own mine; lab lacks W6 physics) | As built: accepted as known physics behaviour; N9's lab scenes are stream A's lab item (W4 open point) | Soak and chaos runs show no ship left in a wall; no requirement broken | FX_R04.19 |
| W6.O5 | docs/waves/W6/grindrapport.md:91 | Level notes: ring ships of waves 5–6 never reach the planet; pad step; a dry enemy holds a wave | As built | Waves still end; Vågbrytaren balance stands on the ladders | FX_R09.01.04 |
| W6.O6 | docs/waves/W6/grindrapport.md:92 | Bots never seek pickups or drop bombs; hard bot wins 85–90 % of crowded matches; soak plays no Waves | As built: no pickup seeking (none in `ai/`); later waves' bot work (W8, W9, W9b) stands as it is | No requirement asks bots to take pickups; balance is measured by the ladders | FX_R12.04 |
| W6.O7 | docs/waves/W6/grindrapport.md:93 | Whether a stranded player notices being brought back; no text says so | Closing list: a person's reading | Only a person can judge | FX_R09.01.04 |
| W6.O8 | docs/waves/W6/grindrapport.md:94 | Image notes N10–N18, among them the shared pad's white = player 3's colour (N13) | Done since (`0099`, palette B): player 3 is rose, player 4 indigo, enemies orange-red; shared things stay white. Remaining notes accepted ("Image-review notes") | The colour clash is gone with style B | FX_R14.19 |
| W6.O9 | docs/waves/W6/grindrapport.md:95 | Protocol F3 (bot level not on screen), F6 (no bot seat in a test play), F8 (protocol re-check after W8) | As built for F3 (`Spelare {0} (bot)`) and F6 (`GameMatch.java:462`); F8 done since: W6's protocol is replaced by the release play session (`docs/release/1.0/spelpass.md`) | No requirement asks for either; release gate replaces wave protocols | FX_R12.04, FX_R11.21 |
| W6.O10 | docs/waves/W6/grindrapport.md:96 | Architecture notes (pickup weapon unchecked against the match; seam radii; no merge hook; null writer; nullable list kept three times) | As built: accepted | Internal; no player effect; no requirement broken | – |
| W6.O11 | docs/waves/W6/grindrapport.md:97 | Requirement notes (escort does not defend; path arrow direction; flee priority; dry fall onto pad; thin FX_R12.06 tag; edge arrow at computer ships in the Waves; ship deeper in a wall than its radius) | As built: accepted as test gaps outside the release; the requirements stay as their tests show them | Each named requirement is `klar` on its other tests or decided elsewhere | FX_R12.06, FX_R08.14, FX_R04.19 |

### W6 protocol, decisions (docs/waves/W6/spelprov.md, section 8)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W6.PD | docs/waves/W6/spelprov.md:266 | May a wave count as the event of FX_R11.22? | Done since (W7, `0067`): missions' events send groups (`send` action); FX_R11.22 is `klar` | The question was overtaken by W7's events | FX_R11.22 |
| W6.PI | docs/waves/W6/spelprov.md:267 | A pickup's "vapen": rounds of a carried weapon, or a weapon the ship lacks? | As built: rounds of a weapon the ship's class carries, up to its magazine (`PickupDef`); text made precise | What is built and tested | FX_R07.03.11 |
| W6.PJ | docs/waves/W6/spelprov.md:268 | How hard turrets aim | As built: taken decision FX_R06.10 (lead without gravity; difficulty by the level's values) | The plan's decision | FX_R06.10 |
| W6.PA | docs/waves/W6/spelprov.md:272 | Endless Waves? | As built: the match is won when the last wave is beaten | FX_R09.01.04 is met by the level's rising waves | FX_R09.01.04 |
| W6.PF | docs/waves/W6/spelprov.md:273 | A group of a class and a count, placed by the game? | As built: a group is the ships the builder placed and named | No format change; FX_R11.22 is `klar` | FX_R11.22 |
| W6.PB | docs/waves/W6/spelprov.md:277 | Enemies protected for 2 s as they come in? | As built: protected 2 s | Same rule as a ship that comes back | FX_R12.06 |
| W6.PC | docs/waves/W6/spelprov.md:278 | Enemy classes separate from W8's player classes? | As built: separate `enemy-…` classes | Lets enemies be tuned apart from players | FX_R12.06 |
| W6.PE | docs/waves/W6/spelprov.md:279 | A count per group in a wave's panel? | As built: on/off per group | Enough for the shipped level; not overworked | FX_R11.23 |
| W6.PG | docs/waves/W6/spelprov.md:280 | The wave's line: 3 s in each display? | As built: 3 s (`waves.bannerSeconds`) in each player's display | Tuning value in data; readability goes to the play reading of the display | FX_R09.01.04 |
| W6.PH | docs/waves/W6/spelprov.md:281 | A new group's name follows the interface's language? | As built: `grupp-1` / `group-1` | Consistent with the interface | FX_R11.23 |
| W6.PK | docs/waves/W6/spelprov.md:282 | Bot crashes in the Waves counted per ship (≤ 2.5 %) or per match? | As built: per ship | Enemy ships, not matches, are the unit that crashes; the ladders hold it | FX_R12.06 |
| W6.PL | docs/waves/W6/spelprov.md:283 | What a mine does to the ship that sets it off (9–18 damage, ~90 e/s) | As built | Tuned values in data; no requirement conflict | FX_R07.03.14 |
| W6.PM | docs/waves/W6/spelprov.md:284 | The mass pickup's bounds 0.25–4 | As built | The editor's bounds; a builder chooses within them | FX_R07.03.11, FX_R03.15 |

### ADR 0065, 0066, 0069 (W6 questions, all met above)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| ADR0069.1 | docs/adr/0069-what-the-w6-gate-freezes.md:147 | Level format 6 now or at W7? | Same as W6.G1 | One question | – |
| ADR0069.2 | docs/adr/0069-what-the-w6-gate-freezes.md:148 | Two format-changing questions (`0065` q1, `0066` q3) | Same as W6.PA and W6.PF | One question each | FX_R09.01.04, FX_R11.22 |
| ADR0069.3 | docs/adr/0069-what-the-w6-gate-freezes.md:151 | The null tightening | Same as W6.G7 | One question | – |

Mapping, no separate rows: `0065` q1–3 = W6.PA, W6.PC, W6.PB; `0065` gate-fix q1–5 = W6.G2–G6; `0065` addendum (crash unit) = W6.PK; `0066` q1–5 = W6.PD, W6.PE, W6.PF, W6.PG, W6.PH; `0062` = W6.PI, W6.PJ.

### W7 gate report (docs/waves/W7/grindrapport.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W7.G1 | docs/waves/W7/grindrapport.md:92 | Do missions written as files the editor opens and re-saves byte for byte count as "byggda i den egna editorn"? | Same as W7.73.1 | – | FX_R09.16 |
| W7.G2 | docs/waves/W7/grindrapport.md:93 | A mission flown under Modern only, or names its own rule set? | Same as W7.73.4 | – | FX_R02.16 |
| W7.G3 | docs/waves/W7/grindrapport.md:94 | A ship that cannot lift in a mission | Same as W7.73.6 | – | – |
| W7.G4 | docs/waves/W7/grindrapport.md:95 | Pressure waves pass through walls (Rivningen) | Same as W7.76.7 | – | FX_R05.08 |
| W7.G5 | docs/waves/W7/grindrapport.md:96 | The smallest window 1024 × 640 | Same as W7.70.10 | – | FX_R16.06 |
| W7.G6 | docs/waves/W7/grindrapport.md:97 | The visual direction before W9: A, B, C or a mix | Answered (ADR 0099 §1): "B: made for the glow (Recommended)" | The customer's word | FX_R14.19 |

### W7 gate report, open points (docs/waves/W7/grindrapport.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W7.O1 | docs/waves/W7/grindrapport.md:76 | Mission critic's round 3 fixes not looked at again | Done since: W9's mission rounds (`docs/waves/W9/banor.md`, `banor-runda-2.md`): all 13 missions win by script with three stars; chaos run green | Later review covered them | FX_R09.16 |
| W7.O2 | docs/waves/W7/grindrapport.md:77 | Bärgning capsules rammed home; Budet's box through the belt | As built: kept as watched tests (same as W7.77.20, W7.77.19) | The format cannot tell towed from pushed; both still need the player's flight | FX_R09.16 |
| W7.O3 | docs/waves/W7/grindrapport.md:78 | Chaos-run seeds lost on the clock are the test pilot's failures | As built: "always ends" rests on the clock | Every mission ends; tested | FX_R10.03 |
| W7.O4 | docs/waves/W7/grindrapport.md:79 | `quick` close to its 90 s limit | As built: the hook's rule stands; the integrator watches it at the release runs | No requirement; a build-time matter | – |
| W7.O5 | docs/waves/W7/grindrapport.md:80 | Architecture's known limits in `0079` (font named in three places, window size in several, test-only `cut()`, etc.) | As built: accepted | Internal; no player effect | – |
| W7.O6 | docs/waves/W7/grindrapport.md:81 | Physics notes: waves through walls; tether through doors and bodies; tiny body makes every landing a stunt; Kometen's probe dragged off | As built (waves through walls: W7.76.7) | No shipped content broken; Kometen's text says so | FX_R04.24, FX_R13.05 |
| W7.O7 | docs/waves/W7/grindrapport.md:82 | Image notes (tether colours unseen, door 1 px on the map, "spelare 1 50 p", results on the world) | Done since (W9, FX_R16.20): results' backdrop built; other image notes accepted ("Image-review notes") | Later look work and the play session cover the rest | FX_R16.20, FX_R16.08 |
| W7.O8 | docs/waves/W7/grindrapport.md:83 | Soak plays duels only; mission step time unmeasured; Krökta skott never gives the curved-shot stunt | As built: missions are covered by the chaos run (`:client-core:slowTest`); W8 added team matches to the soak; curved-shot stunt as W7.77.12 | Each part is covered elsewhere or decided | FX_R19.02, FX_R13.05 |
| W7.O9 | docs/waves/W7/grindrapport.md:84 | No shipped level has a door; no shipped mission uses timer, camera, sound, gravity, orbit, explosion, send, turret or pickup actions; recordings cannot be watched | As built, except Flykten's `gravity` action, which stream A uses (Novan's pull ends); recordings are bound to the build and played back in tests only | Requirements ask that the actions exist; they are tested | FX_R10.06, FX_R08.13, FX_R07.03.06 |
| W7.O10 | docs/waves/W7/grindrapport.md:85 | Seat 2 with seat 1 empty untested; test play keeps no progress untested; test play types without sound; players 3–4 have no map key | As built: players 3–4 have no keyboard MAP key (they play on gamepads, `0095`); the rest accepted | No requirement broken | FX_R16.08 |
| W7.O11 | docs/waves/W7/grindrapport.md:86 | W4 protocol key counts; W6 protocol re-check after W8 | Done since: wave protocols replaced by the release play session (`docs/release/1.0/spelpass.md`) | One release gate replaces wave gates | – |

### W7 protocol, decisions (docs/waves/W7/spelprov.md, section 10)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W7.67.1 | docs/waves/W7/spelprov.md:584 | Mission in the level file, or a file of its own naming its level? | As built: a file of its own (`missions/`, own in `uppdrag/`); text made precise | Built, tested and shipped so | FX_R10.01 |
| W7.67.2 | docs/waves/W7/spelprov.md:585 | Should a checkpoint restore counters, flags, timers and goals? | As built: a checkpoint saves the place to come back at (and a status for the view and test play); the mission's counters, flags, timers and goals go on as they stand (`Mission.java:1348`); text made precise | Built and tested; rewinding goals would undo progress | FX_R10.09 |
| W7.67.3 | docs/waves/W7/spelprov.md:586 | A destroy goal counts an object caught in a body or beyond a soft edge? | As built: counted as destroyed | It is gone from play | FX_R10.03 |
| W7.67.4 | docs/waves/W7/spelprov.md:587 | Only the player takes pickups in a mission? | As built | Keeps every mission winnable | FX_R07.03.11 |
| W7.67.5 | docs/waves/W7/spelprov.md:588 | Guards of `osedd` see all round; field of view wanted? | As built: all round, farther when the engine burns | No format change | FX_R10.03 |
| W7.67.6 | docs/waves/W7/spelprov.md:589 | A timer started again while running | As built: restarts; remainder forgotten | Simple rule; no shipped mission uses timers | FX_R10.04 |
| W7.68.1 | docs/waves/W7/spelprov.md:590 | Should every object a mission names be put back without the builder marking it? | As built: the builder marks it; cargo always put back | FX_R07.13 is `klar` on it | FX_R07.13 |
| W7.70.1 | docs/waves/W7/spelprov.md:591 | Star damage: shield + hull, or hull only? | As built: shield and hull together | One number in game and test play (`0071` addendum) | FX_R10.10 |
| W7.70.2 | docs/waves/W7/spelprov.md:592 | A campaign opens a mission when any one of several is won? | As built: when all named are won | No format change; the shipped campaign needs no more | FX_R10.11 |
| W7.70.3 | docs/waves/W7/spelprov.md:593 | Progress in `framsteg.json` per profile name, not in the profiles' file: counts as the profile keeping it? | As built | It is kept per profile, which is what FX_R13.09 asks | FX_R13.09 |
| W7.70.4 | docs/waves/W7/spelprov.md:594 | Keep Provflygningen/Provkampanjen as a practice campaign? | Done since (`0073`): test files, not shipped | Settled by a later note | – |
| W7.70.5 | docs/waves/W7/spelprov.md:595 | Stars of Provuppdraget/Provflygningen fair? | Done since: not shipped; shipped missions' stars at W7.73.8 | Moot | – |
| W7.70.6 | docs/waves/W7/spelprov.md:596 | What counts as aerobatics, and the points | As built: sling 100, near pass 50, lap 200, curved shot 150, moving-body landing 100 | Tested; worth is tuning in data | FX_R13.05 |
| W7.70.7 | docs/waves/W7/spelprov.md:597 | First Enter starts at once; retry skips the briefing | As built | Tested; the play session sees the tutorial's start | FX_R10.07 |
| W7.70.8 | docs/waves/W7/spelprov.md:598 | The map held on a key, not toggled, not in the pause | As built | Tested | FX_R16.08 |
| W7.70.9 | docs/waves/W7/spelprov.md:599 | The campaign beside the setup's rows | As built; since W9 the setup is composed in the cockpit look (`0125`, `0129`) | Later layout work stands | FX_R10.11 |
| W7.70.10 | docs/waves/W7/spelprov.md:600 | Smallest window 1024 × 640, refused below? | As built: opens at 1280 × 720, limited at 1024 × 640 (`DesktopLauncher.java:32`); window size in settings (stream B, FX_R16.06) offers no size below it | Fits FX_R16.18's "från 1024×640", whose text the customer confirmed (`0107` §1) | FX_R16.06, FX_R16.18 |
| W7.70.11 | docs/waves/W7/spelprov.md:601 | A long briefing cut with a count in the setup | As built | Whole text is on the board before the mission | FX_R10.07 |
| W7.70.12 | docs/waves/W7/spelprov.md:602 | Which goals show when not all fit | As built: first in order | No shipped mission overflows | FX_R10.08 |
| W7.70.13 | docs/waves/W7/spelprov.md:603 | Page through a cut test-play panel? | As built: beginning and a count | Not overworked | FX_R11.21 |
| W7.70.14 | docs/waves/W7/spelprov.md:604 | A newer progress file set aside by an older game | As built | Same rule as records, profiles, settings | FX_R19.10 |
| W7.71.1 | docs/waves/W7/spelprov.md:605 | The setup offers the player's own missions? | As built: own missions are built, saved and test played in the editor only (`0074` addendum) | Offering them needs new interface and loading; not in the requirements | FX_R11.26 |
| W7.71.2 | docs/waves/W7/spelprov.md:606 | An event set off by hand ignores its conditions and repeats | As built | A builder's tool; tested | FX_R11.21 |
| W7.71.3 | docs/waves/W7/spelprov.md:607 | Test play from a checkpoint winds the play forward; refused after changes | As built | Tested (FX_R11.28) | FX_R11.28 |
| W7.71.4 | docs/waves/W7/spelprov.md:608 | In that test play the ship stands where it was | As built | Tested | FX_R11.28 |
| W7.71.5 | docs/waves/W7/spelprov.md:609 | Panel keys F6–F8, fixed | As built | Editor-only keys | FX_R11.21 |
| W7.71.6 | docs/waves/W7/spelprov.md:610 | Star damage as the test play shows it | Done since (`0071` addendum): one number, shield and hull | Settled | FX_R10.10 |
| W7.71.7 | docs/waves/W7/spelprov.md:611 | New goal/event/counter names in English | As built | Identifiers, like file names | FX_R11.11 |
| W7.71.8 | docs/waves/W7/spelprov.md:612 | Move goals/events up and down? | As built: added last; removed | Not overworked | FX_R11.11 |
| W7.73.1 | docs/waves/W7/spelprov.md:613 | "Byggda i den egna editorn": files in the editor's form that open and save back byte for byte | As built: counts; text made precise | Every mission opens, checks and re-saves unchanged in the editor | FX_R09.16 |
| W7.73.2 | docs/waves/W7/spelprov.md:614 | Tutorial step 1 teaches rotation by a target | As built | No format change; teaching judged in the closing list (FX_R02.16) | FX_R02.16 |
| W7.73.3 | docs/waves/W7/spelprov.md:615 | Texts name player 1's shipped keys | As built: shipped keys written out with "om du inte har bytt dem" | No format change; the reservation is in the text | FX_R02.16, FX_R10.07 |
| W7.73.4 | docs/waves/W7/spelprov.md:616 | Mission rule set fixed or chosen | As built: Modern, shown and fixed (`0078`) | Keeps the gates working; no format change | FX_R02.16 |
| W7.73.5 | docs/waves/W7/spelprov.md:617 | Show a goal's fuel and time limit on the display? | As built: not shown | Not overworked | FX_R10.08 |
| W7.73.6 | docs/waves/W7/spelprov.md:618 | A ship that cannot lift: brought back, or the clock is the rule | As built: lethal ground where a body holds a ship; Slungan's fuel endless; `Börja om uppdraget` in the pause | Every mission ends; the player can restart | FX_R10.09 |
| W7.73.7 | docs/waves/W7/spelprov.md:619 | Missions in both languages? | Built in 1.0 (B): names, briefings, texts and goals in English via `assets/text/names/en.json` | The customer's answer "Bygg det spelaren märker" | FX_R16.09 |
| W7.73.8 | docs/waves/W7/spelprov.md:620 | Star limits fair once flown; tutorial length | Closing list: fairness and length by hand | Only a person can judge | FX_R10.10, FX_R02.16 |
| W7.73.9 | docs/waves/W7/spelprov.md:621 | The display does not wrap a mission text | As built: one line, ≤ 125 characters, cut with `...` | Tested | FX_R10.07 |
| W7.73.10 | docs/waves/W7/spelprov.md:622 | Names (Stjärnvägen, Övningsfältet, …) | As built | Names are the builder's | FX_R09.16 |
| W7.73.11 | docs/waves/W7/spelprov.md:623 | Step 3 can be done without the brake | As built: with or without | No format change; teaching judged in the closing list | FX_R02.16 |
| W7.74.1 | docs/waves/W7/spelprov.md:624 | The setup offers own missions and campaigns? | Same as W7.71.1 | – | FX_R11.26 |
| W7.74.2 | docs/waves/W7/spelprov.md:625 | Campaign tool's undo/redo/check/save division | As built | Tested | FX_R11.19 |
| W7.74.3 | docs/waves/W7/spelprov.md:626 | Campaign file name from its name | As built | – | FX_R11.19 |
| W7.74.4 | docs/waves/W7/spelprov.md:627 | A first mission waiting for a later one refused | As built | – | FX_R11.19 |
| W7.74.5 | docs/waves/W7/spelprov.md:628 | A removed mission stays named, listed as an error | As built | The check shows it | FX_R11.19 |
| W7.74.6 | docs/waves/W7/spelprov.md:629 | Key 1 takes the campaign tool | As built | Every letter taken | FX_R11.19 |
| W7.74.7 | docs/waves/W7/spelprov.md:630 | "Any one of several" in the tool | Same as W7.70.2 | – | FX_R10.11 |
| W7.74.8 | docs/waves/W7/spelprov.md:631 | "Texter" in FX_R11.19 = name and description | As built | FX_R11.19 is `klar` on it | FX_R11.19 |
| W7.74.9 | docs/waves/W7/spelprov.md:632 | Mission level judged with one ship and the tuning's engine | As built | – | FX_R11.12 |
| W7.74.10 | docs/waves/W7/spelprov.md:633 | "Öppnas av" as boxes | As built | Shipped campaign fits | FX_R11.19 |
| W7.74.11 | docs/waves/W7/spelprov.md:634 | Window title is the campaign's with the tool in hand | As built | – | FX_R11.19 |
| W7.74.12 | docs/waves/W7/spelprov.md:635 | Editor panel 400 px in every window | As built | Text size in the editor is stream B's (FX_R16.15) | FX_R16.15 |
| W7.75.1 | docs/waves/W7/spelprov.md:636 | Bärgning's capsules sent out on arrival | As built | – | FX_R09.16 |
| W7.75.2 | docs/waves/W7/spelprov.md:637 | Bogseringen's wreck put back when it strikes | As built | – | FX_R07.13 |
| W7.75.3 | docs/waves/W7/spelprov.md:638 | Cargo with a start velocity? | As built: at rest | No format change | FX_R07.03.12 |
| W7.75.4 | docs/waves/W7/spelprov.md:639 | A pickup in orbit? | As built: still | No format change | FX_R07.03.11 |
| W7.75.5 | docs/waves/W7/spelprov.md:640 | "Land on a body" as a zone | As built | No format change | FX_R10.03 |
| W7.75.6 | docs/waves/W7/spelprov.md:641 | A trigger for a broken tether? | As built: none | No format change | FX_R10.04 |
| W7.75.7 | docs/waves/W7/spelprov.md:642 | Samlaren's atmosphere destroys a sinking ship | As built (with W7.77.6) | – | – |
| W7.75.8 | docs/waves/W7/spelprov.md:643 | Order and star limits of the four missions | As built: branch order (W7.77.11); fairness in the closing list with W7.73.8 | – | FX_R10.10 |
| W7.75.9 | docs/waves/W7/spelprov.md:644 | Names (Blyklotet, Kristallringen, …) | As built | – | FX_R09.16 |
| W7.75.10 | docs/waves/W7/spelprov.md:645 | Briefings name Enter as the tether key | Same as W7.73.3 | – | FX_R04.24 |
| W7.76.1 | docs/waves/W7/spelprov.md:646 | Ammunition that runs out (cannon on energy) | As built: energy comes back | – | FX_R06.02 |
| W7.76.2 | docs/waves/W7/spelprov.md:647 | Goal for a loose object brought to a zone | As built: only cargo let go from the tether | No format change | FX_R10.03 |
| W7.76.3 | docs/waves/W7/spelprov.md:648 | Krökta skott's jamming as no-fire zones | As built | No format change | – |
| W7.76.4 | docs/waves/W7/spelprov.md:649 | A turret's shots destroy another turret | As built: they do; the mast was moved (`0077`) | Builder's choice kept | FX_R06.10 |
| W7.76.5 | docs/waves/W7/spelprov.md:650 | Star limits from a person's play? | As built: from the script; fairness in the closing list (W7.73.8) | – | FX_R10.10 |
| W7.76.6 | docs/waves/W7/spelprov.md:651 | Predicted path 6 s; longer for a mission? | As built: 6 s | Finding it by trying is the point | FX_R16.03 |
| W7.76.7 | docs/waves/W7/spelprov.md:652 | Pressure waves through walls | As built: through walls | Rivningen is built on it; FX_R05.08 says "alla föremål den passerar" | FX_R05.08, FX_R14.02 |
| W7.76.8 | docs/waves/W7/spelprov.md:653 | Show a guard's sight? | As built: one zone drawn | – | FX_R10.08 |
| W7.76.9 | docs/waves/W7/spelprov.md:654 | `överleva` counts a ship with a life left | As built (Rivningen's event ends it; `0077`) | Builder's choice kept | FX_R10.03 |
| W7.76.10 | docs/waves/W7/spelprov.md:655 | Either rule set for missions | Same as W7.73.4 | – | – |
| W7.76.11 | docs/waves/W7/spelprov.md:656 | Names (Skuggsidan, Depån, …) | As built | – | FX_R09.16 |
| W7.77.1 | docs/waves/W7/spelprov.md:657 | Recoil held by the soft cap, or cost? | As built: not held; three levels forbid fire | Physics consistent; tested | FX_R04.15 |
| W7.77.2 | docs/waves/W7/spelprov.md:658 | Own bomb pushes beyond the engine | As built | – | FX_R05.08 |
| W7.77.3 | docs/waves/W7/spelprov.md:659 | Turret rammable; wreck shrapnel hurts the target | As built: both | – | – |
| W7.77.4 | docs/waves/W7/spelprov.md:660 | Turret shots hurt own side | Same as W7.76.4 | – | – |
| W7.77.5 | docs/waves/W7/spelprov.md:661 | A wave hurts turrets | As built | – | FX_R05.08 |
| W7.77.6 | docs/waves/W7/spelprov.md:662 | Samlaren: ship lost with crystals loses the mission | As built; since `0091` a ship's unbanked crystals are lost with it (a sim rule) | – | – |
| W7.77.7 | docs/waves/W7/spelprov.md:663 | Rivningen: staying is the end; afterburner for a clean flight | As built | – | – |
| W7.77.8 | docs/waves/W7/spelprov.md:664 | Afterburner missions: pad, self-filling tank, or brought back when dry | As built: Slungan endless fuel; Rivningen unlimited fuel since `0077` D1; Tjuven can run dry | – | FX_R03.09 |
| W7.77.9 | docs/waves/W7/spelprov.md:665 | Krökta skott's ship has the brake | As built | – | – |
| W7.77.10 | docs/waves/W7/spelprov.md:666 | Clocks 2.5–4.5× the scripted runs: long enough by hand? | Closing list: by hand only | Only a person can judge | FX_R10.10 |
| W7.77.11 | docs/waves/W7/spelprov.md:667 | Campaign branches after Budet | As built | – | FX_R10.11 |
| W7.77.12 | docs/waves/W7/spelprov.md:668 | Krökta skott never gives the curved-shot stunt | As built: no stunt there; rule unchanged (hit on a ship, 30°) | The stunt exists elsewhere | FX_R13.05 |
| W7.77.13 | docs/waves/W7/spelprov.md:669 | Belts and locked weapons told by briefing and outline | As built | Look judged by the play session if met | – |
| W7.77.14 | docs/waves/W7/spelprov.md:670 | Names (Svartklotet, vapenlåset, …) | As built | – | – |
| W7.78.1 | docs/waves/W7/spelprov.md:671 | Own folders Swedish (`banor/`, `uppdrag/`, `kampanjer/`), game's English | As built | Keeps them apart; documented in the handbook (stream D) | FX_R11.26 |
| W7.78.2 | docs/waves/W7/spelprov.md:672 | Modern fixed, or a mission names its rule set | Same as W7.73.4 | – | – |
| W7.78.3 | docs/waves/W7/spelprov.md:673 | `Börja om uppdraget` at once, no question, no briefing | As built | – | FX_R16.05 |
| W7.78.4 | docs/waves/W7/spelprov.md:674 | Results' rows after a won mission | As built | – | FX_R13.02 |
| W7.78.5 | docs/waves/W7/spelprov.md:675 | Where the star limits stand | As built | – | FX_R10.10 |
| W7.78.6 | docs/waves/W7/spelprov.md:676 | Results rounded up to the limits' precision | As built | A shown number within a limit kept it | FX_R10.10 |
| W7.78.7 | docs/waves/W7/spelprov.md:677 | Recording prefixes; mission name in the file name? | As built: `duell-`, `lopp-`, `vagor-`, `uppdrag-`, no mission name; team matches get `lag-` (Built in 1.0, B) | Nothing reads a recording by name | – |

### ADR 0077, questions added after the protocol (docs/adr/0077-the-missions-after-the-mission-review.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| ADR0077.15 | docs/adr/0077-the-missions-after-the-mission-review.md:743 | Decimal comma or point on screen? | As built: point (`Locale.ROOT`) in both languages | One form in code, texts and data | FX_R16.18 |
| ADR0077.16 | docs/adr/0077-the-missions-after-the-mission-review.md:929 | Bärgning without weapons over the whole level | As built | Closes the shot-home shortcut | – |
| ADR0077.17 | docs/adr/0077-the-missions-after-the-mission-review.md:930 | Krökta skott's turret takes six hits | As built | – | – |
| ADR0077.18 | docs/adr/0077-the-missions-after-the-mission-review.md:746 | Slungan's clock 195 s | As built | Judged by hand only in the closing list with W7.77.10 | FX_R10.10 |
| ADR0077.19 | docs/adr/0077-the-missions-after-the-mission-review.md:747 | Budet's box through the belt wins two stars | As built | Watched test | – |
| ADR0077.20 | docs/adr/0077-the-missions-after-the-mission-review.md:931 | A capsule pushed home by the hull counts as rescued? | As built: counts | The format cannot tell towed from pushed; no format change | – |
| ADR0077.21 | docs/adr/0077-the-missions-after-the-mission-review.md:932 | Snålskjuts: one pass per try | As built | Ends a try that cannot be won | – |
| ADR0077.22 | docs/adr/0077-the-missions-after-the-mission-review.md:933 | Slungan's moon text told once | As built | – | FX_R10.07 |

### ADR 0079 (all met above)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| ADR0079.1 | docs/adr/0079-what-the-w7-gate-freezes.md:100 | Level format 8 questions (cargo velocity, pickup orbit, jamming turret, W6's two) | Same as W7.75.3, W7.75.4, W7.76.3, W6.PA, W6.PF: no format change | – | – |
| ADR0079.2 | docs/adr/0079-what-the-w7-gate-freezes.md:101 | Mission format 2 questions | Same as W7.73.4, 73.7, 73.3, 73.2, 73.11, 75.5, 75.6, 76.2, 67.5, 67.1. Only 73.7 changes anything, without a format change | – | FX_R16.09 |
| ADR0079.3 | docs/adr/0079-what-the-w7-gate-freezes.md:102 | Campaign format questions | Same as W7.70.2, 74.4, 74.8: no change | – | – |
| ADR0079.4 | docs/adr/0079-what-the-w7-gate-freezes.md:103 | Where progress is kept; an older game and a newer progress file | Same as W7.70.3, W7.70.14 | – | FX_R13.09 |

Mapping, no separate rows: `0067` q1–2 = W7.67.1–2; `0068` q1 = W7.68.1; `0073` q1 = W7.73.1; `0070`–`0078` lists = the W7 protocol rows above.

### W8 gate report (docs/waves/W8/grindrapport.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W8.G1 | docs/waves/W8/grindrapport.md:88 | Must the 35–65 % class band hold per named bot or for the neutral pilot only? | Answered (ADR 0107 §5): neutral bot only. | Customer's answer 2026-12-11. | FX_R03.04, FX_R09.09 |
| W8.G2 | docs/waves/W8/grindrapport.md:89 | Should bots contest a zone? | Answered (ADR 0107 §6): keep contesting. | Customer's answer 2026-12-11. | FX_R09.01 |
| W8.G3 | docs/waves/W8/grindrapport.md:90 | Team modes' limits (Samlarkamp 20, Håll zonen 60) or "most points"? | Answered (ADR 0107 §7): keep as built. | Customer's answer 2026-12-11. | FX_R09.01.07 |
| W8.G4 | docs/waves/W8/grindrapport.md:91 | The gamepad layout (`0095`)? | Built in 1.0 (B): the layout of `0095` stays the default; the buttons become rebindable per player in the settings. | The customer chose "Bygg det spelaren märker"; rebinding is FX_R02.05's missing part. | FX_R02.05, FX_R02.06 |
| W8.G5 | docs/waves/W8/grindrapport.md:92 | Running dry in a team match: bring back, unlimited fuel, or pads? | Answered (ADR 0107 §12): keep the rule and show why. | Customer's answer 2026-12-11. | FX_R09.01 |
| W8.G6 | docs/waves/W8/grindrapport.md:93 | Belägringen's body? | Answered (ADR 0107 §10): add a body; built (`0091` addendum, moon Klippan). | Customer's answer 2026-12-11. | FX_R01.08 |
| W8.G7 | docs/waves/W8/grindrapport.md:94 | Class values against chapter 3's table (Scout acceleration and toughness, Defender hull)? | As built: the retuned values of `0093` stand (Scout 80/50, Bomber 165/70, Defender 210/85). | Chapter 3's table says "Värdena är startvärden"; balance is proven for the neutral bot (0107 §5); no requirement text holds the table. | FX_R03.01, FX_R03.04 |
| W8.G8 | docs/waves/W8/grindrapport.md:95 | The eight unbuilt Kan requirements: keep or strike? | Answered (ADR 0107 §9): built in W9b. | Customer's answer 2026-12-11; built (`0111`–`0119`). | FX_R03.13, FX_R03.14, FX_R06.11, FX_R06.12, FX_R07.03.15, FX_R07.07, FX_R11.20, FX_R12.05 |
| W8.G9 | docs/waves/W8/grindrapport.md:96 | Two builder's choices of `0098`: no new version for a change of meaning in an unfrozen format; drag the same at every height. | As built: both choices stand. | Nothing outside the project reads those formats yet; thinning air would need level format 9 for no requirement's sake. | FX_R07.04 |
| W8.O1 | docs/waves/W8/grindrapport.md:71 | Bots in the team modes: three proposals for the customer. | Done since (ADR 0108, 0109): the customer chose "All three now"; built. | Settled in W9. | FX_R09.09, FX_R12.09 |
| W8.O2 | docs/waves/W8/grindrapport.md:72 | Class balance per personality outside the band. | Answered (ADR 0107 §5): neutral bot only. | As W8.G1. | FX_R03.04 |
| W8.O3 | docs/waves/W8/grindrapport.md:73 | `quick` over 90 s under load. | As built: the rule concerns the hook's ordinary runs; the integrator's final runs record the time. | A development matter, not the player's. | – |
| W8.O4 | docs/waves/W8/grindrapport.md:74 | The smoke test's menu at 4.49 s under load. | Done since (W9 gate addendum 2026-12-19, `packageCheck`: menu at 2.95 s); measured again on the release candidate. | Within 5 s on a quieter machine; FX_R19.04 is stream C's. | FX_R19.04 |
| W8.O5 | docs/waves/W8/grindrapport.md:75 | A team match's recording is saved as `duell-…`. | Built in 1.0 (B): team recordings are named `lag-…`. | In the release's build list. | – |
| W8.O6 | docs/waves/W8/grindrapport.md:76 | Architecture notes (limits in `DuelSetup`, two "can it shoot" paths, five-minute report in `check`, no test of `granssnitt.md`'s status column). | As built. | Notes, no fault; no player effect. | – |
| W8.O7 | docs/waves/W8/grindrapport.md:77 | Images' notes (results over the world, split-screen text, radar fade unseen). | As built: accepted with the image notes ("Image-review notes"). | Since redrawn in the cockpit look (`0125`–`0130`). | FX_R16.20 |
| W8.O8 | docs/waves/W8/grindrapport.md:78 | Physics notes: pulse through walls; no sign why a dry ship came back; loaded Bomber held on Vågskålen. | As built: pulse as W8.90.2; the sign is done since (ADR 0107 §12, `0090` addendum); the Bomber as W8.90.4. | Each decided in its own row. | FX_R05.08 |
| W8.O9 | docs/waves/W8/grindrapport.md:79 | Belägringen: no body; a lost run shows turret and engine ticked; texts do not count the shield generator. | Built in 1.0 (A): the counter counts the shield generator; the body is done since (ADR 0107 §10); the ticked goals of a lost run stay as built. | The counter is in the release's build list. | FX_R10.02 |
| W8.O10 | docs/waves/W8/grindrapport.md:80 | Gamepads untried; help lines name only keys. | Done since (W9, FX_R16.19 `klar`) for the help lines; hardware: Closing list (released on its tests, marked untried with real hardware). | The customer answered "Nej" to a gamepad in the play session. | FX_R16.19, FX_R02.04, FX_R02.06 |
| W8.O11 | docs/waves/W8/grindrapport.md:81 | Earlier protocols to be checked against the final build; the lab's level not held by the role check. | As built: superseded by the release play session (`docs/release/1.0/spelpass.md`, ADR 0131); the lab level is no level to play. | One release gate replaces the wave gates. | FX_R01.08 |
| W8.O12 | docs/waves/W8/grindrapport.md:82 | No remote repository; no CI. | To Senare: with FX_R18.26 (other systems). | Release 1.0 is the macOS package ("Bara macOS"). | FX_R18.26 |

### W8 protocol, section 12 (docs/waves/W8/spelprov.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W8.80.1 | docs/waves/W8/spelprov.md:497 | Classes' hull/shield/engines moved from chapter 3's table: accept? | As built: as W8.G7. | The table gives start values. | FX_R03.01, FX_R03.04 |
| W8.80.2 | docs/waves/W8/spelprov.md:498 | Table lengths read as collision diameters; Defender 9.5 to fit Vågbrytaren. | As built. | Fits the shipped level; no requirement names the length. | FX_R03.03 |
| W8.80.3 | docs/waves/W8/spelprov.md:499 | The class decides the weapons, or the player chooses? | As built: the class decides. | A choice would need `Pilot` and the recording changed; FX_R03.07 is met by equipment. | FX_R03.07 |
| W8.80.4 | docs/waves/W8/spelprov.md:500 | Rocket takes energy, missile six rounds: intended? | As built. | Gives the Bomber something always to fire. | FX_R06.01 |
| W8.80.5 | docs/waves/W8/spelprov.md:501 | The jump stops short of walls; pass a thin one? | As built: stops short. | Keeps FX_R04.18 (nothing through walls). | FX_R04.18 |
| W8.80.6 | docs/waves/W8/spelprov.md:502 | The pulse needs any shield, hurts within a quarter of its reach. | As built. | Same rule as every wave. | FX_R05.08 |
| W8.80.7 | docs/waves/W8/spelprov.md:503 | A jump has no sound; make one? | Known limitation: the jump, the pulse's own sound, captures, goals and a dry return have no own sound in 1.0; named in the release notes. | Not in FX_R15.02's list; stream B builds the listed sounds and the new weapons'. | FX_R15.02 |
| W8.81.1 | docs/waves/W8/spelprov.md:504 | Dropped flag returns at a teammate's touch, or must be carried? | As built: return by touch. | Keeps matches moving; `FlagStatus` as built. | FX_R09.01 |
| W8.81.2 | docs/waves/W8/spelprov.md:505 | Strid: a ship lost on its own costs a point? | As built: no point lost. | Simple scoring; the results show the losses. | FX_R09.01 |
| W8.81.3 | docs/waves/W8/spelprov.md:506 | Håll zonen: only a team alone scores? | As built. | `ZoneStatus` as built; a contested zone scores for none. | FX_R09.01 |
| W8.81.4 | docs/waves/W8/spelprov.md:507 | Samlarkamp: three at most, crystal back at once. | As built. | Measured matches play to the limit. | FX_R09.01.07 |
| W8.81.5 | docs/waves/W8/spelprov.md:508 | Team balance proof: 400 matches, 45–55 %. | As built: that proof stands. | It is the slow suite's measure. | FX_R09.09 |
| W8.81.6 | docs/waves/W8/spelprov.md:509 | Free places' bots at medium; a row for their level? | As built: medium (`DuelSetup.enemyLevel`). | Fewer setup rows; duels choose a seat's level. | FX_R09.09, FX_R12.04 |
| W8.82.1 | docs/waves/W8/spelprov.md:510 | Elo between profiles only; count bot matches? | As built. | A rating against fixed bots would need format changes. | FX_R13.09 |
| W8.82.2 | docs/waves/W8/spelprov.md:511 | Losing profiles counted as drawn when a bot or third player wins. | As built. | A simple, symmetric rule. | FX_R13.09 |
| W8.82.3 | docs/waves/W8/spelprov.md:512 | Tournament uses settings' player 1 and 2 keys. | As built. | One keyboard, the settings' bindings. | FX_R13.07 |
| W8.82.4 | docs/waves/W8/spelprov.md:513 | Tournament is one level and rule set. | As built. | FX_R13.07 asks for no rotation. | FX_R13.07 |
| W8.82.5 | docs/waves/W8/spelprov.md:514 | Fixed seat order of the named bots; let a player choose? | As built: the seating of `personalities.json` (`teamOrder`, `0096`). | Even teams among bots; the data can change it. | FX_R12.09 |
| W8.82.6 | docs/waves/W8/spelprov.md:515 | A grudge within one match, or across a series? | As built: within one match. | FX_R12.09 is met; no format change. | FX_R12.09 |
| W8.84.1 | docs/waves/W8/spelprov.md:516 | Core untouchable while a shield generator stands. | As built. | Gives the part-by-part order. | FX_R03.12 |
| W8.84.2 | docs/waves/W8/spelprov.md:517 | What each part's loss does; the hangar as a sixth kind; engine stops turning? | As built. | The parts of FX_R03.12 are there; the hangar adds to them. | FX_R03.12, FX_R12.07 |
| W8.84.3 | docs/waves/W8/spelprov.md:518 | Mother ship not moved by gravity, waves, shots or collisions. | As built. | Keeps its path and the missions' scripts sure. | FX_R12.07 |
| W8.84.4 | docs/waves/W8/spelprov.md:519 | Camera fighting distance fixed 1 200 e. | As built. | One tuning value, `camera.fightDistance`. | FX_R08.04 |
| W8.84.5 | docs/waves/W8/spelprov.md:520 | Hangar first meets no fighters: too easy? | As built. | Belägringen wins by script with three stars; a reward for good order. | FX_R10.02 |
| W8.84.7 | docs/waves/W8/spelprov.md:521 | Shipped carrier departs from chapter 3's mother-ship row. | As built: the carrier stands (mass 4 000, 8 e/s², 8 °/s, one shield while a generator stands). | Chapter 3's table gives start values; FX_R03.12's parts are met. | FX_R03.12 |
| W8.84.8 | docs/waves/W8/spelprov.md:522 | A turret with the spreader fires one shot, not the fan. | As built. | No shipped turret carries the spreader. | FX_R06.10 |
| W8.86.1 | docs/waves/W8/spelprov.md:523 | Which missions for several players? Today only Samlaren. | As built: Samlaren. | FX_R10.x asks for missions that can be played together, not how many. | FX_R10.13 |
| W8.86.2 | docs/waves/W8/spelprov.md:524 | "The player" = any player; a goal for all (mission format 2)? | As built. | No format change for 1.0. | FX_R10.02 |
| W8.86.3 | docs/waves/W8/spelprov.md:525 | Each player own lives, or shared? | As built: own lives. | Same as Vågor. | FX_R10.13 |
| W8.86.4 | docs/waves/W8/spelprov.md:526 | Stars: players' sums against limits × players. | As built. | `MissionStatus` as built. | FX_R10.10 |
| W8.86.5 | docs/waves/W8/spelprov.md:527 | A mission won together counts for the first seat's profile only. | As built. | Simple progress per computer. | FX_R13.06 |
| W8.86.6 | docs/waves/W8/spelprov.md:528 | Atmosphere's drag the same at every height. | As built (as W8.G9). | Thinning needs level format 9. | FX_R07.03.09 |
| W8.86.7 | docs/waves/W8/spelprov.md:529 | FX_R06.12 (laser only, one hit) not built. | Done since (W9b, ADR 0113). | Built in W9b on 0107 §9. | FX_R06.12 |
| W8.89.1 | docs/waves/W8/spelprov.md:530 | Shared camera zooms out and raises the picture to keep objects clear of displays and radar. | As built (with `0130`'s fading goal-box ground). | Keeps the mode's objects visible; later refined by `0130`. | FX_R08.02, FX_R08.04 |
| W8.90.1 | docs/waves/W8/spelprov.md:531 | Running dry: also unlimited fuel or pads? Dry ship in Håll zonen out after 2 s? | Answered (ADR 0107 §12): neither alternative. The 2 s rule in a zone: as built. | Customer's answer covers the first half; the second follows the same rule. | FX_R09.01 |
| W8.90.2 | docs/waves/W8/spelprov.md:532 | Should a wall stop a pressure wave (the pulse's or every one's)? | As built: walls damp waves as W9 built (FX_R14.06); the pulse acts as built. | No further change for 1.0. | FX_R05.08, FX_R14.06 |
| W8.90.3 | docs/waves/W8/spelprov.md:533 | A sign or a sound for a dry return? | Answered (ADR 0107 §12): a sign ("Tom tank, tillbaka till start"); no sound (see W8.80.7). | Customer's answer. | FX_R09.01 |
| W8.90.4 | docs/waves/W8/spelprov.md:534 | Tell a carrier it is too heavy, or change the carry limit or the Bomber? | As built. | Rare; the way out exists. | FX_R09.01.07 |
| W8.90.5 | docs/waves/W8/spelprov.md:535 | Editor warns of dense air, or a lower drag cap? | As built. | No shipped level has air; the editor shows the value. | FX_R07.03.09 |
| W8.91.1 | docs/waves/W8/spelprov.md:536 | Samlaren together: a loaded ship lost ends the mission for all? | As built. | Same rule as alone; no format change. | FX_R10.13 |
| W8.91.2 | docs/waves/W8/spelprov.md:537 | Belägringen without its planet: a body with real shelter? | Answered (ADR 0107 §10). | Built (`0091` addendum). | FX_R01.08 |
| W8.92.3 | docs/waves/W8/spelprov.md:538 | Håll zonen on Månkarusellen: limit, length, contest? | Answered (ADR 0107 §6 and §7). | Contest kept, limits kept. | FX_R09.01 |
| W8.92.5 | docs/waves/W8/spelprov.md:539 | The default team for one wins 83–91 % among bots. | As built. | A person is not a bot; the play session's duel and the closing list cover feel. | FX_R09.09 |
| W8.92.6 | docs/waves/W8/spelprov.md:540 | Bots drop far fewer bombs. Right? | As built. | They no longer bomb themselves. | FX_R12.01 |
| W8.93.1 | docs/waves/W8/spelprov.md:541 | The class balance band per personality? | Answered (ADR 0107 §5). | Neutral bot only. | FX_R03.04 |
| W8.93.2 | docs/waves/W8/spelprov.md:542 | Retuned classes far from chapter 3's table: acceptable? | As built (as W8.G7). | Start values. | FX_R03.01 |
| W8.94.1 | docs/waves/W8/spelprov.md:543 | Each team mode's limits; Samlarkamp default "most points"? Strid 4v4 higher? | Answered (ADR 0107 §7). | Keep as built. | FX_R09.01.07 |
| W8.94.2 | docs/waves/W8/spelprov.md:544 | Håll zonen on Månkarusellen (same as 92.3). | Answered (ADR 0107 §6 and §7). | As W8.92.3. | FX_R09.01 |
| W8.95.1 | docs/waves/W8/spelprov.md:545 | The gamepad's layout; choosing buttons is FX_R02.05's remaining part. | Built in 1.0 (B): as W8.G4. | Rebinding is in the build list. | FX_R02.05 |

### W8 decision notes (ADRs 0080–0098): questions not in section 12

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| ADR0096.2 | docs/adr/0096-bots-contest-the-zone-and-even-seats.md:156 | How many bots go to contest (`defendEvery` 3)? | As built. | Even splits at 2v2 and 4v4; one value. | FX_R09.09 |
| ADR0096.3 | docs/adr/0096-bots-contest-the-zone-and-even-seats.md:157 | One against one on Månkarusellen stays two parallel holds. | As built. | A team of one has nobody to send. | FX_R09.09 |
| ADR0098.1 | docs/adr/0098-what-the-w8-gate-freezes.md:3 | 0098's freeze is "in force once the customer signs the W8 gate"; that gate is no longer signed. | As built: 0098's freeze takes force when the release gate (`docs/release/1.0/grindrapport.md`) is signed. | One release gate replaces the wave gates (ADR 0131). | – |

### W9 gate report (docs/waves/W9/grindrapport.md)

Rows `W9.V<n>` are the decisions put as questions in the gate report's human-check sections, not numbered there.

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W9.G1 | docs/waves/W9/grindrapport.md:100 | Does the gate's frame-time measurement count as FX_R19.01's proof? | As built: the `:desktop:frameTime` measurement is the proof; it is measured again on the release candidate and recorded in the release gate. | Decided (plan step 4); a timing test means something only on the quiet reference machine. | FX_R19.01 |
| W9.V1 | docs/waves/W9/grindrapport.md:142 | FX_R03.05: mass and thrust ratio as numbers after marks, no words: enough? (also `docs/adr/0130`:27) | As built: the marks stand; FX_R03.05 stays `klar` on its tests. | The customer chose the icon panel ("Ikonerna med den smalare panelen och listen under", `0130`). | FX_R03.05, FX_R16.16 |
| W9.V2 | docs/waves/W9/grindrapport.md:145 | Credits' licences: complete; must OpenAL Soft, GLFW, SDL, the Java runtime ship? | Built in 1.0 (D): third-party licences in the package, checked against its contents; `packageCheck` requires them. | In the release's build list. | FX_R16.13, FX_R15.12 |
| W9.V3 | docs/waves/W9/grindrapport.md:146 | What does not fit: reading on with Down; the description beside the rows in 1024 × 640. | As built. | Nothing is cut where it cannot be reached (`0103` addendum). | FX_R16.18 |
| W9.V4 | docs/waves/W9/grindrapport.md:147 | Goal box with four players in 1024 × 640 at 200 % lies over a lower panel's corner: accept? | As built: accepted in that one case. | Every other size and count is clear; the case is the smallest window at the largest text. | FX_R16.18, FX_R16.15 |
| W9.V5 | docs/waves/W9/grindrapport.md:148 | Is 200 % text usable in a small window? | As built; text size in the editor and the flight lab is built in 1.0 (B). | Rows scroll and follow; the missing places are in the build list. | FX_R16.15 |
| W9.V6 | docs/waves/W9/grindrapport.md:157 | The slowdown's reading of "enspelarläge". | Answered (ADR 0107 §4). | "Yes, as built". | FX_R14.18 |
| W9.V7 | docs/waves/W9/grindrapport.md:175 | Would Belägringen's path bending round the moon play better? | As built: the straight path. | Every bend tried cost the scripted pilot its third star or margin. | FX_R01.08 |
| W9.V8 | docs/waves/W9/grindrapport.md:200 | FX_R09.06: ghost per profile. | Answered (ADR 0107 §3). | Built. | FX_R09.06 |
| W9.O1 | docs/waves/W9/grindrapport.md:85 | The Håll zonen lean (62–74 % on four of six rows). | Closing list: whether the lean feels wrong; carried there as `0110` carried it to the playtest; named in the release notes. | Only a person can judge it; the customer chose to judge it in play (`0110`). | FX_R09.09 |
| W9.O2 | docs/waves/W9/grindrapport.md:86 | Heaps: wedged stones, lost turns, a deep heap on an orbiting moon never at rest. | Known limitation: named in the release notes. | Rare in shipped levels; no shipped level shows a heap of shaped stones. | FX_R04.25 |
| W9.O3 | docs/waves/W9/grindrapport.md:87 | Tests that show less than their names (heap bound read off seeds; slow objects keep spin untested). | Built in 1.0 (A): a slow object keeps its rotation; the heap test without a seed-dependent bound. The hold tests' names: as built. | In stream A's list. | FX_R04.25 |
| W9.O4 | docs/waves/W9/grindrapport.md:88 | `quick`'s time. | As built (as W8.O3). | Development matter. | – |
| W9.O5 | docs/waves/W9/grindrapport.md:89 | Package: unsigned, Apple silicon only; menu near 5 s; no recordings or log unless from Terminal. | Built in 1.0 (D): log and recordings under `~/.fysix2`; the handbook gives the Gatekeeper step. Ad hoc signing, no notarising and Apple silicon only: as built. | Notarising needs an Apple developer account; "Bara macOS". | FX_R19.08, FX_R19.04 |
| W9.O6 | docs/waves/W9/grindrapport.md:90 | No remote; no CI; Windows and Linux untried. | To Senare (with FX_R18.26). | "Bara macOS (Recommended)". | FX_R18.26 |
| W9.O7 | docs/waves/W9/grindrapport.md:91 | Architecture notes N1–N7, R2-N1, R2-N2 (static maps in migrations, `StressMatch` in the game, …). | As built. | Notes, no fault; `StressMatch` as W9.12.12. | – |
| W9.O8 | docs/waves/W9/grindrapport.md:92 | Images' notes N1–N7. | As built: accepted with the image notes ("Image-review notes"). | Notes, no fault. | FX_R16.18 |
| W9.O9 | docs/waves/W9/grindrapport.md:93 | Levels' notes: Novan pulls after exploding; a hit after 6.5 s told as the wave; Belägringen's lee off the goals; Kometen's probe at rest on Glöden; Håll zonen on Vågskålen never reaches 60. | Built in 1.0 (A): Novan stops pulling and burning when it explodes. The rest: as built. | Novan is in the build list; the rest are notes, and the time limit ends Vågskålen. | FX_R10.02 |
| W9.O10 | docs/waves/W9/grindrapport.md:94 | Carried from earlier gates: W8's questions 4, 7, 9 and open points; old protocols. | As built: decided in rows W8.G4, W8.G7, W8.G9, W8.O1–O12; the release play session replaces the protocols. | One release gate. | – |

### W9 protocol, section 12 (docs/waves/W9/spelprov.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W9.12.1 | docs/waves/W9/spelprov.md:527 | One gravity tone for all players, or one per pane? | As built: one tone. | Players share one pair of speakers (`0101`). | FX_R15.04 |
| W9.12.2 | docs/waves/W9/spelprov.md:528 | Music moved only by enemies near and fights; also a race's position or a mission's clock? | As built. | FX_R15.06's calm, tension, battle are met. | FX_R15.06 |
| W9.12.3 | docs/waves/W9/spelprov.md:529 | The builder's reading of style B (colours, lines, light). | As built. | The customer chose B (`0099`); the interface since in the cockpit look (`0123`). | FX_R14.12, FX_R14.19 |
| W9.12.4 | docs/waves/W9/spelprov.md:530 | An explosion's flash close up as a disc: too much? | As built. | Softened by "Färre blixtar". | FX_R14.13 |
| W9.12.5 | docs/waves/W9/spelprov.md:531 | Fewer flashes as one switch, or one setting each? | As built: one switch. | It is FX_R16.10's "möjlighet att minska blixtar". | FX_R16.10 |
| W9.12.6 | docs/waves/W9/spelprov.md:532 | Hold or toggle one setting for all players, or per player? | As built: one for all. | FX_R16.10's choice is met. | FX_R16.10 |
| W9.12.7 | docs/waves/W9/spelprov.md:533 | Missions in English? | Built in 1.0 (B): names, briefings, texts and goals in English. | In the build list ("uppdragen på engelska"). | FX_R16.09 |
| W9.12.8 | docs/waves/W9/spelprov.md:534 | Credits' licences complete; ship them? | Built in 1.0 (D) (as W9.V2). | "Utan namn": © 2026 Fysix 2, licences in the package. | FX_R16.13, FX_R15.12 |
| W9.12.9 | docs/waves/W9/spelprov.md:535 | The demo behind the main menu: later or strike? | Built in 1.0 (B). | The customer chose "Demo bakom huvudmenyn". | FX_R16.13 |
| W9.12.10 | docs/waves/W9/spelprov.md:536 | Unsigned package, Apple silicon only: enough? | As built: ad hoc signed, not notarised, Apple silicon; the handbook and release notes say how to open it. | Notarising needs an Apple developer account; "Bara macOS". | FX_R19.08 |
| W9.12.11 | docs/waves/W9/spelprov.md:537 | Windows and Linux: leave `pågår`? | To Senare: FX_R18.26. | "Bara macOS (Recommended)". | FX_R18.26 |
| W9.12.12 | docs/waves/W9/spelprov.md:538 | The stress level ships in the game (130 KB): keep? | As built: keep. | Lets the frame time be measured on another computer. | FX_R19.01 |
| W9.12.13 | docs/waves/W9/spelprov.md:539 | Flykten ends the tether branch: right place? | As built. | The campaign wins by script; order kept. | FX_R09.16 |
| W9.12.14 | docs/waves/W9/spelprov.md:540 | Rivningen's reactor throws at 40 % of before. | As built. | Follows FX_R14.06 (waves damped behind walls). | FX_R14.06 |
| W9.12.15 | docs/waves/W9/spelprov.md:541 | Panes join all at once: right reading of FX_R08.17? | As built. | FX_R08.17's text is met. | FX_R08.17 |
| W9.12.16 | docs/waves/W9/spelprov.md:542 | Guests share one ghost: keep? | As built. | No profile, no own ghost. | FX_R09.06 |
| W9.12.17 | docs/waves/W9/spelprov.md:543 | The W9b plan: approve or change? | As built: W9b as built is accepted as the plan; its open questions are closed by the W9b rows. | Built on "ja, bygg W9b" (`0111`). | FX_R03.13, FX_R03.14, FX_R06.11, FX_R06.12, FX_R07.03.15, FX_R07.07, FX_R11.20, FX_R12.05 |
| W9.12.18 | docs/waves/W9/spelprov.md:544 | The teams' marks by shape (circle red, square blue): keep? | As built. | Teams differ by shape as well as colour (FX_R14.19). | FX_R14.19 |

### W9 look protocol note (docs/waves/W9/spelprov-utseende.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W9U.S7 | docs/waves/W9/spelprov-utseende.md:206 | The setup's picture draws no wormholes or mother ships: should it? | As built. | The picture shows the level's shape; not named by FX_R16.04. | FX_R16.04 |

The note's other edits were carried into the protocols on 2026-12-20 (its line 3); none waits for the customer.

### W9 requirement proposals (docs/waves/W9/kravforslag-utseende.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W9K.1 | docs/waves/W9/kravforslag-utseende.md:15 | FX_R16.01: the display as dials with numbers. Open: lives as small ships (:23). | Adopted: new text ("Requirement texts to change"). Lives as small ships: done since (`0130`). | shown by `HudLookTest`, `GameViewTest`. | FX_R16.01 |
| W9K.2 | docs/waves/W9/kravforslag-utseende.md:25 | FX_R08.14: a round radar of the whole level, own ship marked. | Adopted; Built in 1.0 (B): own ship marked on the radar. | The new text is applied together with stream B's test. | FX_R08.14 |
| W9K.3 | docs/waves/W9/kravforslag-utseende.md:31 | FX_R16.08: map in a frame with a legend. Open: legend lacks orbits, ships, doors (:36). | Adopted; Built in 1.0 (B): the legend names orbits, ships and doors. | Decided (ADR 0131). | FX_R16.08 |
| W9K.4 | docs/waves/W9/kravforslag-utseende.md:38 | New FX_R16.21: what the customer missed in the menus. | Adopted: new ID, Bör, W9, Önskemål, status `pågår`, `manuell:` the release gate. | shown by `MenuLookTest`, `ResultsTableTest`, `TableTest`, `SetupPreviewTest`; the look is judged by a person. | FX_R16.21, FX_R16.04 |

### W9 decision notes (ADRs 0099–0110, 0120, 0123–0130): questions not in section 12

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| ADR0110.1 | docs/adr/0110-the-hall-zonen-lean-stays-for-the-playtest.md:24 | The start side's lean in Håll zonen (57 % / 44 %), not asked. | As built. | Within the noise of the measure's spread on two levels; no requirement names it. | FX_R09.09 |
| ADR0110.2 | docs/adr/0110-the-hall-zonen-lean-stays-for-the-playtest.md:25 | Samlarkamp's slower pace (`0109`), not asked. | As built. | Matches still reach the limit or the time. | FX_R09.01.07 |
| ADR0120.1 | docs/adr/0120-the-customers-answer-of-2026-12-19-w9s-gate-first.md:3 | W9's and W9b's formats freeze at their gates' signatures; those gates are no longer signed. | As built: the W9 and W9b formats (level 9 and 10, tuning 9, settings 3, records 2, profiles 2, ship 6, rules 2, bots 5) freeze when the release gate is signed. | One release gate (ADR 0131); the order of 0120 is kept within it. | – |
| ADR0127.1 | docs/adr/0127-the-radar-and-the-map-in-the-cockpit-look.md:47 | Do the edge arrows need more in the new look? | As built. | They point as FX_R08.14 asks. | FX_R08.14 |
| ADR0129.1 | docs/adr/0129-a-picture-of-the-level-or-the-ship-in-the-setup.md:48 | Does the setup's picture help; ship larger or smaller? | Closing list: the play session's setup step. | Only a person can judge. | FX_R16.04, FX_R16.21 |

ADRs 0099–0109, 0123–0126, 0128 and 0130 leave no customer question beyond those above and section 12 (0130's FX_R03.05 question is W9.V1; 0103's licence N2 is W9.V2; 0104's N4/N5 are W9.12.13/12.14; 0105's N3 answered by 0107 §4).

### W9b gate report (docs/waves/W9b/grindrapport.md)

The section "Questions for the customer" (`:94–96`) asks nothing of its own; it points to the protocol's section 9. Its open points:

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W9b.O1 | docs/waves/W9b/grindrapport.md:85 | FX_R12.05's proof: may the purpose-built scene stand in for curved hits in the series? | Answered (ADR 0121 §H5): "det räcker. behöver inte visa mer." | The customer's words; the human check (question 4) is what remains. | FX_R12.05 |
| W9b.O2 | docs/waves/W9b/grindrapport.md:86 | A carrier pinned against the planet by the idle other carrier; does a person find the way out untold? | Known limitation: not a lock; the carrier gets free once the other helm moves. | 213 measured wedges, none held (banor-grind R5); only play could show more, and no level forces it. | FX_R03.13 |
| W9b.O3a | docs/waves/W9b/grindrapport.md:87 | Two mother ships placed overlapping freeze. | Built in 1.0 (A): the match's check refuses a level with overlapping mother ships. | The plan's stream A item; no shipped level has it, an editor level could. | FX_R03.13 |
| W9b.O3b | docs/waves/W9b/grindrapport.md:87 | A moon circling a moving planet passes into a mother ship. | Known limitation: no shipped level has it; named in the release notes. | Older than W9b; only an editor level could make it; refusing it needs orbit prediction, beyond 1.0's scope. | FX_R04.18 |
| W9b.O4 | docs/waves/W9b/grindrapport.md:88 | Bots do not see a mother ship no one crews and may fly into or sit in its notch. | As built: bots keep clear of crewed carriers only (decision F11). | Seeing every carrier would move the soak's and balance series' figures; 5 of 880 probe matches had a spell ≥ 5 s. | FX_R03.13, FX_R12.05 |
| W9b.O5 | docs/waves/W9b/grindrapport.md:89 | No shipped level has a wormhole or a wall that wears. | As built: both are made in the editor (decisions D5, E1). | The objects are tested and drawn; levels' balance is measured without them. | FX_R07.03.15, FX_R07.07 |
| W9b.O6 | docs/waves/W9b/grindrapport.md:90 | The shield in directions has no editor; under `Riktad sköld` the classes are out of balance. | Answered (ADR 0121 §C1): "Regel, som byggt"; the band holds for the standard rules only. The editor half: as built (C3). | The customer chose the rule set; it is set in the rule set's data file. | FX_R06.11, FX_R03.04 |
| W9b.O7 | docs/waves/W9b/grindrapport.md:91 | Architecture notes (MatchSetup row's status, `static {}` in `LevelV9ToV10`, the W10 section's record list, `0118` Q3 wording, `moduler.md` versions, the step apart's obstacle list). | As built: notes with no effect in play; left as they are. | Noteringar, no Brist; none changes behaviour or a format. | – |
| W9b.O8 | docs/waves/W9b/grindrapport.md:92 | The carrier's shiver of ≤ 0.0006 e almost head on against a slanted face. | As built: invisible by the numbers. | 0.0006 e is far below a pixel at any zoom. | FX_R03.13 |
| W9b.O9 | docs/waves/W9b/grindrapport.md:93 | Carried from earlier gates: W2–W9 wait for the customer. | Adopted: one release gate (`docs/release/1.0/grindrapport.md`) replaces the signatures of W0 and W2–W9b; no wave tags afterwards. | The customer's mandate of 2026-12-21; the plan step 1. | – |
| W9b.O10 | docs/waves/W9b/grindrapport.md:94 | No remote repository; no CI has run. | Known limitation: built and tested on one Mac; named in the release notes. | The release is macOS only ("Bara macOS"); a remote is not part of 1.0. | FX_R18.26 |

### W9b protocol, section 9 (docs/waves/W9b/spelprov.md)

| Row | Source | Question | Decision | Reason | Req. |
|---|---|---|---|---|---|
| W9b.P1 | docs/waves/W9b/spelprov.md:302 | Is the plan's W9b human check (crew a mother ship, duel with the new parts, Bara laser, ship editor, hard bots) the right one? (`0111`) | As built: the check's description stands; it is carried by release 1.0's gate, and the five W9b requirements are closed in the closing list (`utan egen kontroll`). | The play session (30–45 min, no second person, no gamepad) cannot hold a two-person crew; the release gate replaces W9b's. | FX_R03.13, FX_R07.03.15, FX_R07.07, FX_R11.20, FX_R12.05 |
| W9b.P2 | docs/waves/W9b/spelprov.md:303 | Which gate first, W9's or W9b's? (`0112` Q4) | Answered (ADR 0120): "ja, W9:s grind först". Both gates are now replaced by release 1.0's gate; the formats freeze at `v1.0.0`. | The customer's words; the release gate comes after both. | – |
| W9b.A1 | docs/waves/W9b/spelprov.md:309 | FX_R02.01's "no rotational inertia som förval": may the side thrusters' turn die away over 0.5 s? | As built: the pilot's own turn stops within 0.05 s; the thrusters' turn dies away over the class's `settle`. Text made precise. | It comes only from the side buttons, a choice the player makes. | FX_R02.01, FX_R03.14 |
| W9b.A2 | docs/waves/W9b/spelprov.md:310 | The scout's thruster values (force 650, 1 e ahead, settle 0.5 s) right in the hand? | As built: the values stay. How they feel is not judged; named in the release notes. | Tested (`0112`); feel is a person's, and FX_R03.14 is `klar` on its tests. | FX_R03.14 |
| W9b.A3 | docs/waves/W9b/spelprov.md:311 | A turn key tapped while the thrusters turn cuts their turn (≈16°/s left, builds back in 1 s). Keep? | As built: the cap cuts the thrusters' turn too. | Keeps FX_R02.01's direct turn under the pilot's hand. | FX_R02.01, FX_R03.14 |
| W9b.B1 | docs/waves/W9b/spelprov.md:317 | "Alla" in Bara laser = all players, bots in seats included; the computer's ships and turrets keep their weapons? | As built: that reading. Text made precise. | FX_R06.12 is `klar` on it; a mode about the players' duel. | FX_R06.12 |
| W9b.B2 | docs/waves/W9b/spelprov.md:318 | Should Vågor offer Bara laser (player laser alone, enemies keep weapons, one hit for all)? | As built: Vågor offers it so. | A harder variant at no cost; nothing breaks. | FX_R06.12, FX_R09.01 |
| W9b.B3 | docs/waves/W9b/spelprov.md:319 | Should a mission be flyable under Bara laser? | As built: missions fly under Modern only. | Missions are tuned and scripted under one rule set. | FX_R06.12, FX_R10.01 |
| W9b.B4 | docs/waves/W9b/spelprov.md:320 | The hardest duel bot hesitates with the laser (3–14 shots in 2 min). Change its aim first? | As built: the aim stays. | Balance of a Kan mode; the bot still fights and the soak holds. | FX_R06.12, FX_R12.05 |
| W9b.B5 | docs/waves/W9b/spelprov.md:321 | The setup offers bombs under Bara laser, which do nothing. Hide the row? | Known limitation: the row stays; named in the release notes. | Harmless, the setup change is outside stream B's list; not worth a late UI change. | FX_R06.12 |
| W9b.C1 | docs/waves/W9b/spelprov.md:327 | Shield in four parts: a rule set or a class's? | Answered (ADR 0121 §C1): "Regel, som byggt (Recommended)". | The customer's words. | FX_R06.11, FX_R03.04 |
| W9b.C2 | docs/waves/W9b/spelprov.md:328 | Each part holds the class's whole shield (four times as much in all), or split? | As built: each part holds the whole shield. | A part hit from one side lasts as a whole shield did; the rule set is optional. | FX_R06.11 |
| W9b.C3 | docs/waves/W9b/spelprov.md:329 | No editor reads or writes rule files, so "editorn läser och skriver fälten" is not met for the shield. Acceptable? | As built: the field is a rule set's, set in its data file; no rule editor in 1.0. | C1 made it a rule set's; FX_R11.20 asks for ships, not rules. | FX_R06.11, FX_R11.20 |
| W9b.D1 | docs/waves/W9b/spelprov.md:335 | A thing comes out at the far side of the pair, or the near side? | As built: the far side. | Tested; keeps speed and direction as FX_R07.03.15 says. | FX_R07.03.15 |
| W9b.D2 | docs/waves/W9b/spelprov.md:336 | A tether snaps at a mouth, or goes through? | As built: it snaps. | A tether across two places cannot be drawn or simulated straight. | FX_R07.03.15 |
| W9b.D3 | docs/waves/W9b/spelprov.md:337 | Should the computer's pilots use wormholes? | As built: they fly as if there were none. | No shipped level has a pair (D5). | FX_R07.03.15, FX_R12.05 |
| W9b.D4 | docs/waves/W9b/spelprov.md:338 | Should a level show which mouth leads to which? | Answered (ADR 0121 §D4): "Nej, som byggt (Recommended)". | The customer's words. | FX_R07.03.15 |
| W9b.D5 | docs/waves/W9b/spelprov.md:339 | Should a shipped duel level have a wormhole pair? | As built: none; a pair is placed in the editor. | Shipped levels are measured and balanced as they are. | FX_R07.03.15 |
| W9b.E1 | docs/waves/W9b/spelprov.md:345 | Should every, some or no wall of a shipped level wear? | As built: none; a level chooses wall by wall in the editor. | As D5. | FX_R07.07 |
| W9b.E2 | docs/waves/W9b/spelprov.md:346 | Is a 16 e piece the right grain? | Answered (ADR 0121 §E2): "16 e, som byggt". | The customer's words. | FX_R07.07 |
| W9b.E3 | docs/waves/W9b/spelprov.md:347 | A blast wears only what it sees of the face, or a crater? | As built: a crater. | Simple and deterministic; tested. | FX_R07.07 |
| W9b.E4 | docs/waves/W9b/spelprov.md:348 | Should `Skada` also make a wall harder to wear, or `Seghet` alone? | As built: `Seghet` alone. | One field, one meaning. | FX_R07.07 |
| W9b.E5 | docs/waves/W9b/spelprov.md:349 | A ship or stone that breaks a piece goes on through, or bounces? | As built: it bounces. | No passing through a wall in the step it breaks (FX_R04.18). | FX_R07.07, FX_R04.18 |
| W9b.E6 | docs/waves/W9b/spelprov.md:350 | Should the computer's pilots fly through holes and shoot walls open? | As built: they see the walls as built. | No shipped level has a wall that wears (E1). | FX_R07.07, FX_R12.05 |
| W9b.F1 | docs/waves/W9b/spelprov.md:356 | Choose the crew in the setup? | Answered (ADR 0121 §F1): "Som byggt (Recommended)". | The customer's words. | FX_R03.13 |
| W9b.F2 | docs/waves/W9b/spelprov.md:357 | The helm's thrust a throttle, or a push? | As built: a throttle. | A carrier's mass suits a held speed; tested. | FX_R03.13 |
| W9b.F3 | docs/waves/W9b/spelprov.md:358 | The gunner aims all turrets as one, or each by turns? | As built: all as one. | One aim line, one control. | FX_R03.13 |
| W9b.F4 | docs/waves/W9b/spelprov.md:359 | Score for losing a crewed mother ship: a point per crew member, or one for the ship? | As built: a point to the other team per crew member; the computer's carrier scores nothing. | Each crew member is a player lost, as a ship would be. | FX_R03.13, FX_R09.01 |
| W9b.F5 | docs/waves/W9b/spelprov.md:360 | Should the other team's missiles go after a crewed mother ship first? | As built: no seeker is fired at a mother ship. | F11 settles the bots as built; missiles follow. | FX_R03.13 |
| W9b.F6 | docs/waves/W9b/spelprov.md:361 | May a crew member leave in a fighter of their own? | As built: no. | Not asked by FX_R03.13; new behaviour beyond 1.0. | FX_R03.13 |
| W9b.F7 | docs/waves/W9b/spelprov.md:362 | Seats 1 and 3 share a team's ship; group the setup's seats by team instead? | As built: seats alternate team, as in every team mode. | Consistent with the setup everywhere. | FX_R03.13 |
| W9b.F8 | docs/waves/W9b/spelprov.md:363 | One person alone on a team: go aboard, or fly own ship and leave the carrier to the computer? | As built: they take the helm alone. | `0117`: a team with one person puts them at the helm. | FX_R03.13 |
| W9b.F9 | docs/waves/W9b/spelprov.md:364 | Crewed turrets fire in the computer's red, radar shows it as any carrier. Mark them in the crew's colours? | As built: the outline in the helm's colour; shots and radar mark as any carrier. | Approved images (`bild-f.md`); a colour change would move references late. | FX_R03.13, FX_R14.19 |
| W9b.F10 | docs/waves/W9b/spelprov.md:365 | Should a mother ship's turrets follow the rule set (laser under Bara laser, one-hit parts)? | As built: the mother ship is the level's under every rule set. | Held by a test (`CrewedMotherShipTest`); a one-hit carrier makes no match. | FX_R03.13, FX_R06.12 |
| W9b.F11 | docs/waves/W9b/spelprov.md:366 | How should bots treat mother ships (crewed first? the computer's? missiles, turrets? keep clear of uncrewed)? | As built: bots go for a crewed enemy carrier's turrets, generators, core when it is nearest or none else; leave the computer's alone; keep clear of crewed carriers only. | Seeing every carrier moves the soak and balance figures (Moderskeppen 0.25 inside its band). | FX_R03.13, FX_R12.05 |
| W9b.G1 | docs/waves/W9b/spelprov.md:372 | An outline's reach 1.5 radii and 24 corners? | Answered (ADR 0121 §G1): "Som byggt (Recommended)". | The customer's words. | FX_R11.20 |
| W9b.G2 | docs/waves/W9b/spelprov.md:373 | Move corners with the mouse on the canvas? | As built: corners are set in the page's rows. | Works and is tested; mouse editing is beyond 1.0. | FX_R11.20 |
| W9b.G3 | docs/waves/W9b/spelprov.md:374 | Choose a class's weapons, equipment and magazines in the ship editor? | As built: a class keeps those of the class it starts from (side thrusters too, protocol N1). | FX_R11.20 asks for shapes and classes; loadouts are chosen in the setup. | FX_R11.20 |
| W9b.G4 | docs/waves/W9b/spelprov.md:375 | Hold an own class to narrower ranges? | Answered (ADR 0121 §G4): "Nej, fritt (Recommended)". | The customer's words. | FX_R11.20 |
| W9b.G5 | docs/waves/W9b/spelprov.md:376 | Should free-place bots, the computer's ships or missions use own classes? | As built: a bot in a seat flies the class chosen for it; nothing else uses own classes. | Missions and team bots are tuned to the game's classes. | FX_R11.20 |
| W9b.G6 | docs/waves/W9b/spelprov.md:377 | Is the file name enough as a class's name? | Answered (ADR 0121 §G6): "Det räcker (Recommended)". | The customer's words. | FX_R11.20 |
| W9b.G7 | docs/waves/W9b/spelprov.md:378 | A recording with a since-changed own class is refused; warn and play instead? | As built: refused. | Playing it would not reproduce the match (determinism). | FX_R11.20, FX_R04.03 |
| W9b.G8 | docs/waves/W9b/spelprov.md:379 | A class of radius ≥ 9.97 e cannot start on Vågbrytaren, so the editor refuses it. Save and offer only where it fits? | As built: the editor refuses to save it, naming why. | Every own class then plays on every shipped level. | FX_R11.20 |
| W9b.G9 | docs/waves/W9b/spelprov.md:380 | Are ship format 6's bounds right, and may the unbounded values freeze so? | Answered (ADR 0121 §G9): "Ja, som byggt (Recommended)". | The customer's words. | FX_R11.20 |
| W9b.H1 | docs/waves/W9b/spelprov.md:386 | Which of the computer's ships sling and bend shots at the hardest level? | Answered (ADR 0121 §H1): "Som byggt (Recommended)". | The customer's words. | FX_R12.05 |
| W9b.H2 | docs/waves/W9b/spelprov.md:387 | Is a shot bent round or past a planet onto its target what "krökta skott" means, or should the bot seek the 30° shot? | As built: a shot gravity bends round or past a body onto its target. Text made precise. | The 30° is the aerobatics' own bar, not FX_R12.05's; shipped levels rarely allow 30°. | FX_R12.05 |
| W9b.H3 | docs/waves/W9b/spelprov.md:388 | Should the hard bot sling under Klassisk too? | Answered (ADR 0121 §H3): "Ja, som byggt (Recommended)". | The customer's words. | FX_R12.05 |
| W9b.H4 | docs/waves/W9b/spelprov.md:389 | Hardest level: always hold fire rather than shoot into a planet, or keep firing? | As built: as `0119` built it (holds fire when the shot would hit the body). | Tested in `BotTricksTest`; the soak holds. | FX_R12.05 |
| W9b.H5 | docs/waves/W9b/spelprov.md:390 | May the purpose-built scene stand in for curved hits in the series? | Answered (ADR 0121 §H5): "det räcker. behöver inte visa mer." | The customer's words. | FX_R12.05 |
| W9b.L1 | docs/waves/W9b/spelprov.md:392 | Left to the check by the reviews: a worn shield part's faintness, full arcs like a dashed ring, mouths stacking at far zoom, the exit flash, the `.` key, the bot not turning its strong side. | Closing list: readability in play; the play session does not try these. The bot's side: as built. | Only a person can judge reading in motion. | FX_R06.11, FX_R07.03.15 |

## Requirement texts to change

Proposed new texts, in Swedish as the register is. The integrator writes them into `docs/krav/krav.yaml`; the machine list with every other field is `docs/release/1.0/kravandringar.md`. Old texts are copied from `krav.yaml` at `693c59f2`. Each keeps the requirement's meaning and makes it say what is built (rule 1), except where the customer's answer 5 asked for a rewording to the build (REL.1, REL.2, REL.7). Two IDs are new: FX_R04.31 takes the comparison between systems out of FX_R04.03 (`Senare`), and FX_R16.21 is kravförslag 4.

| ID | Old text | New text | Row |
|---|---|---|---|
| FX_R01.03 | Allt som syns i spelvärlden och rör sig ska ha massa och hastighet och kunna påverka annat enligt kapitel 5. | Allt som syns i spelvärlden och rör sig ska ha massa och hastighet och kunna påverka annat enligt kapitel 5, utom partiklarna i nivå C, som är bild. | REL.3, W4.G2 |
| FX_R02.01 | Rotation ska styras direkt: vinkelhastigheten når skeppsklassens maxvärde inom 0,1 s och upphör inom 0,05 s när tangenten släpps. Ingen rotationströghet som förval. | Rotation ska styras direkt: vinkelhastigheten når skeppsklassens maxvärde inom 0,1 s och upphör inom 0,05 s när tangenten släpps. Ingen rotationströghet som förval; den vridning som sidomotorerna ger (FX_R03.14) får klinga av under skeppsklassens tid. | W9b.A1 |
| FX_R02.05 | Alla tangenter och knappar ska gå att ändra i inställningarna, per spelare. | Alla tangenter och knappar för spelet ska gå att ändra i inställningarna, per spelare. Menyernas tangenter (pilarna, Enter, mellanslag och Esc) är fasta, så att ingen inställning kan stänga ute en spelare. | W3.PA, REL.22 |
| FX_R02.11 | Landning ska lyckas på plattor och fasta ytor när farten mot ytan är under gränsvärdet och skeppet lutar högst 20° från ytans normal. Hårdare landning ger studs och skada. | Landning ska lyckas på plattor och fasta ytor när farten mot ytan är under gränsvärdet, farten längs ytan är låg och skeppet lutar högst 20° från ytans normal. Hårdare landning ger studs och skada. | W2.G3b, REL.19 |
| FX_R04.03 | Simuleringen ska vara deterministisk: samma startläge och samma indata ska ge exakt samma förlopp i samma programversion på macOS, Windows och Linux. Den får inte läsa datorns klocka eller använda slump utan angivet frö. | Simuleringen ska vara deterministisk: samma startläge och samma indata ska ge exakt samma förlopp i samma programversion på samma system. Den får inte läsa datorns klocka eller använda slump utan angivet frö. Jämförelsen mellan system är FX_R04.31. | REL.9 |
| FX_R04.14 | Varje kropp ska kunna ha en slungbonus (0–50 %): en fartökning i färdriktningen när skeppet lämnar kroppens närzon, som är området inom två ytradier från ytan. Bonusen ska stå i proportion till den vinkel passagen svepte, högst 180°, ges högst en gång per passage, och kräva att skeppet kom in i minst halva kroppens flykthastighet. Förval 0 på landbara kroppar. | Varje kropp ska kunna ha en slungbonus (0–50 %): en fartökning i färdriktningen när skeppet lämnar kroppens närzon, som är området inom två ytradier från ytan. Bonusen ska stå i proportion till den vinkel passagen svepte, högst 180°, ges högst en gång per passage, och kräva att skeppet kom in i minst halva kroppens flykthastighet och inte rörde kroppen under passagen. Förval 0 på landbara kroppar. | W2.G3a |
| FX_R04.15 | Skepp och andra föremål i nivå A ska ha ett mjukt fartak: när farten överstiger takfarten plus den lokala flykthastigheten ska ett motstånd föra farten tillbaka mot den gränsen med en tidskonstant på 3 s. Taket får inte minska farten under en passage förbi en kropp. Föremål i nivå B och C ska inte ha något mjukt tak. Ett hårt tak ska gälla alla föremål som säkerhetsgräns. | Skepp och andra föremål i nivå A ska ha ett mjukt fartak: motorn ska inte kunna höja farten över takfarten plus den lokala flykthastigheten, och fart över takfarten ska föras tillbaka mot takfarten med en tidskonstant på 3 s där ingen kropp, gravitationspunkt eller zon drar eller bär. Taket får inte minska farten under en passage förbi en kropp. Föremål i nivå B och C ska inte ha något mjukt tak. Ett hårt tak ska gälla alla föremål som säkerhetsgräns; för skott är det hårda taket plus vapnets mynningsfart. | W1.Q16B, W2.PA, W3.PH, W5.PX1 |
| FX_R04.17 | Kollisionsformer ska vara cirkel, kapsel och konvex polygon. Väggar ska vara polygoner. | Rörliga föremål ska krocka som cirklar; ett föremål med form ritas med sin form men krockar som sin cirkel. Väggar ska vara polygoner. | REL.1 |
| FX_R04.22 | Sökningen efter möjliga krockar ska använda ett rutnät som också kontrollerar grannrutor. | Sökningen efter möjliga krockar mot väggar ska använda ett rutnät som också kontrollerar grannrutor. Par av skepp och skott prövas alla, så länge simuleringssteget håller tidsgränsen i FX_R19.02. | REL.2, W4.PG |
| FX_R04.31 (new) | – | Samma startläge och samma indata ska ge exakt samma förlopp i samma programversion på macOS, Windows och Linux. | REL.9 |
| FX_R05.02 | Alla tre nivåerna ska påverkas av gravitation (med sin gravitationsfaktor), tryckvågor och zoners motstånd. | Nivåerna A och B ska påverkas av gravitation (med sin gravitationsfaktor), tryckvågor och zoners motstånd. Nivå C är bild: den påverkas av gravitation och av väggar och kroppar (FX_R05.07), men inte av tryckvågor. | REL.3 |
| FX_R05.06 | Motorstoftet ska födas med skeppets hastighet plus utblåsets, och därefter röra sig fritt under gravitation, tryckvågor och andra motorstrålar. | Motorstoftet ska födas med skeppets hastighet plus utblåsets, och därefter röra sig fritt under gravitation. Det är bild och knuffas inte av tryckvågor eller andra motorstrålar. | REL.3 |
| FX_R05.08 | En tryckvåg ska ge alla föremål den passerar en knuff utåt från centrum, i omvänd proportion till föremålets massa (kapitel 14). | En tryckvåg ska ge alla föremål i nivå A och B som den passerar en knuff utåt från centrum, i omvänd proportion till föremålets massa (kapitel 14). Skott och splitter knuffas som om de vägde minst `wave.leastMass` (50). Partiklar i nivå C är bild och knuffas inte. | W4.G1, W4.G2 |
| FX_R06.08 | Egna skott ska kunna träffa det egna skeppet efter 0,5 s. En bana ska kunna stänga av det, liksom skada mellan lagkamrater. | Egna skott ska kunna träffa det egna skeppet efter 0,5 s. Regeluppsättningen ska kunna stänga av det, liksom skada mellan lagkamrater. | REL.4 |
| FX_R06.10 | Kanontorn på banor och på moderskepp ska sikta själva, med begränsad vridfart och synfält, och ta hänsyn till skottets fart men inte till gravitationen på lägsta svårighetsgrad. | Kanontorn på banor och på moderskepp ska sikta själva, med begränsad vridfart och synfält, och ta hänsyn till skottets fart men inte till gravitationen. Hur svåra de är sätts av banans värden för tornet. | REL.5, W6.G6, W6.PJ |
| FX_R06.11 | Sköld i riktningar (fram, sidor, bak) som kan slås ut var för sig. | Sköld i riktningar (fram, vänster, bak, höger), vald som regel för matchen, där varje del kan slås ut var för sig. | W9b.C1 (ADR 0121 §C1) |
| FX_R06.12 | Ett läge där alla bara har laser och en träff förstör skeppet. | Ett läge där alla spelare, botar på spelarplatser inräknade, bara har laser och en träff förstör skeppet. Datorns egna skepp och banans torn behåller sina vapen. | W9b.B1 |
| FX_R07.03.11 | Föremålet plock ska finnas: föremål som tas upp vid beröring. Egenskaper: bränsle, energi, vapen, massa- eller storleksändring. | Föremålet plock ska finnas: föremål som tas upp vid beröring. Egenskaper: bränsle, energi, ammunition till ett vapen som skeppet bär, massa- eller storleksändring. | W6.PI |
| FX_R07.04 | Varje egenskap som lagras i en banfil ska ha verkan i spelet och gå att ändra i editorn. Fält som läses in men inte används får inte förekomma. | Varje egenskap som lagras i en banfil ska ha verkan i spelet och gå att ändra i editorn. Fält som läses in men inte används får inte förekomma. En kropp i bana får sin plats av banan: dess x och y, och banans mitt när den går runt en annan kropp, används inte medan den går i bana. | W5.G11f |
| FX_R08.03 | När skeppet är närmare en stor kropps yta än tre ytradier, eller dragningen från den överstiger ett tröskelvärde, ska kameran zooma ut så att både skeppet och kroppen syns. | När skeppet är närmare en stor kropps yta än tre ytradier, eller dragningen från den överstiger ett tröskelvärde, ska kameran zooma ut så att både skeppet och kroppen syns, inom banans största vy (förval 2 400 e). Ryms inte kroppen gäller FX_R08.07. | REL.8 |
| FX_R08.14 | En radar ska visa kroppar, väggar, skepp och mål utanför bilden, och pilar i bildens kant ska peka mot närmaste mål och närmaste fiende. | En rund radar ska visa hela banan med kroppar, väggar, skepp och mål, det egna skeppet märkt, och pilar i bildens kant ska peka mot närmaste mål och närmaste fiende. | W9K.2 |
| FX_R08.16 | Medan spelaren skjuter ska zoomen ändras högst hälften så fort som annars. | Medan spelaren skjuter ska den automatiska zoomen, i egen och i gemensam bild, ändras högst hälften så fort som annars. | W3.G1 |
| FX_R09.01 | Lägena i tabellen ska finnas, i de milstolpar som anges. | Lägena i tabellen ska finnas, i de milstolpar som anges. Sandlådan är flyglabbets och flygs av en spelare (FX_R09.13). | REL.27 |
| FX_R09.03 | Alla lägen ska kunna ha tidsgräns. | Alla lägen ska kunna ha tidsgräns, angiven i regeluppsättningen, i uppdraget eller i lagmatchens inställning. | W5.G2 |
| FX_R09.16 | Spelet ska levereras med ett övningsuppdrag och en kampanj på minst 10 uppdrag, byggda i den egna editorn. | Spelet ska levereras med ett övningsuppdrag och en kampanj på minst 10 uppdrag, i det format den egna editorn sparar. Varje uppdrag ska gå att öppna, kontrollera och spara i editorn utan att ändras. | W7.73.1 |
| FX_R10.01 | Ett uppdrag ska bestå av en bana, en lista av mål, en lista av händelser, startutrustning och texter, lagrat i banfilen. | Ett uppdrag ska bestå av en bana, en lista av mål, en lista av händelser, startutrustning och texter, lagrat i en egen uppdragsfil som namnger sin bana. | W7.67.1 |
| FX_R10.09 | Kontrollpunkter ska spara uppdragets läge, och ett förstört skepp ska fortsätta därifrån. | En kontrollpunkt ska spara var ett förstört skepp fortsätter, och skeppet ska fortsätta därifrån. Uppdragets räknare, flaggor, tidur och mål fortsätter som de står. | W7.67.2 |
| FX_R11.03 | Väggar ska ritas som polygoner: lägga till, flytta och ta bort punkter, med fästning mot rutnät och vinklar, och val av material. | Väggar ska ritas som polygoner: lägga till, flytta och ta bort punkter, med fästning mot rutnät och vinklar medan väggen ritas, och med väggens material (studs, friktion, skada och tålighet) som egna värden. | W5.G11a, W5.G11b |
| FX_R11.06 | En egenskapspanel ska visa alla egenskaper hos det markerade, med enhet och förval. | En egenskapspanel ska visa alla egenskaper hos det markerade föremålet, med enhet, och förvalet i fältets hjälptext. Med flera markerade visar den hur många de är. | W5.PB |
| FX_R11.07 | Gravitationsfältet ska kunna visas ovanpå banan, med räckvidd per källa och den gräns där dragningen är lika med Fighterns acceleration. | Gravitationsfältet ska kunna visas ovanpå banan, med räckvidd per källa och den gräns där dragningen är lika med Fighterns acceleration med full tank och utan utrustning. | W5.O3 |
| FX_R11.10 | Ett spegelverktyg ska kunna hålla en bana symmetrisk i två eller fyra delar, för rättvisa flerspelarbanor. | Ett spegelverktyg ska kunna hålla en bana symmetrisk i två eller fyra delar, för rättvisa flerspelarbanor. Spegeln gäller det som ritas medan den är på; kopior och en bana som öppnas på nytt får inga spegelbilder. | REL.6, W5.PC |
| FX_R12.05 | På högsta svårighetsgrad ska datorstyrda skepp kunna använda slungor och krökta skott. | På högsta svårighetsgrad ska datorstyrda skepp kunna använda slungor och krökta skott: skott som gravitationen böjer runt eller förbi en kropp mot målet. | W9b.H2 |
| FX_R13.04 | Rekord ska sparas per bana och regeluppsättning. Ett rekord satt med andra regler än banans standard ska märkas "Ändrade regler". | Rekord ska sparas per bana, läge och regeluppsättning. Ett rekord satt med andra regler än lägets standardregeluppsättning ska märkas "Ändrade regler". | W5.G1 |
| FX_R14.02 | När fronten passerar ett föremål ska det få en knuff utåt, en gång per våg, som avtar med avståndet och delas med föremålets massa. Nära centrum ska vågen också skada. | När fronten passerar ett föremål ska det få en knuff utåt, en gång per våg, som avtar med avståndet och delas med föremålets massa, för skott och splitter minst `wave.leastMass`. Nära centrum ska vågen också skada. | W4.G1 |
| FX_R14.13 | En explosion ska bestå av blixt, splitter, gnistor, rök, tryckvåg, ljud och skärmskak, alla skalade efter det förstörda föremålets massa. | En explosion ska bestå av blixt, splitter, gnistor, rök, tryckvåg, ljud och skärmskak. Tryckvågens storlek (liten, medel, stor) följer det förstörda föremålets massa; blixt, gnistor, rök, ljud och skärmskak skalas efter tryckvågen, och splittret efter massan. | W4.G4, W4.PD |
| FX_R15.02 | Varje händelse ska ha ett eget ljud: skott, sköldträff, skrovträff, väggkontakt, explosion i varje storlek, plock, landning, tankning, målsökning och varningar för lågt bränsle och skrov. Inga två ska dela ljud. | Varje händelse i listan ska ha ett eget ljud: skott från varje vapen, sköldträff, skrovträff, väggkontakt, explosion i varje storlek, plock, landning, tankning, målsökning och varningar för lågt bränsle och skrov. Inga två ska dela ljud. | REL.23 |
| FX_R16.01 | HUD ska visa skrov, sköld, energi, bränsle, fart, valt vapen med ammunition, liv eller poäng och aktuellt mål. | HUD ska visa skrov, sköld, energi och bränsle som mätare med siffra, och fart, valt vapen med ammunition, liv eller poäng och aktuellt mål. | W9K.1 |
| FX_R16.05 | Esc ska pausa under spel och gå tillbaka i menyer. Programmet ska avslutas från menyn. | Esc ska pausa under spel och gå tillbaka i menyer. Resultatskärmen lämnas genom sina val. Programmet ska avslutas från menyn. | W3.KC-N6 |
| FX_R16.08 | En kartvy ska visa hela banan med kroppar, banor, mål och den egna positionen. | En kartvy ska visa hela banan med kroppar, banor, mål och den egna positionen, inom en ram och med en teckenförklaring. | W9K.3 |
| FX_R16.21 (new) | – | Menyerna ska visa den valda raden tydligt, dela uppställningen i matchen och ett kort per spelare, visa tabeller i kolumner och visa en bild av vald bana eller valt skepp. | W9K.4 |
| FX_R18.07 | Skepp, vapen, material, effekter, regeluppsättningar och avstämningsvärden ska ligga i JSON-filer i en datakatalog, och i utvecklingsläge läsas om när de ändras. | Skepp, vapen, material, effekter, regeluppsättningar och avstämningsvärden ska ligga i JSON-filer i en datakatalog, som läses när spelet startar. | REL.7 |
| FX_R18.18 | Namn i koden ska vara på engelska. | Namn i koden ska vara på engelska. Kravspårningens namn (`@Krav`, `kravtool`, `kravCheck`, `kravGenerate`) är egennamn, som `FX_R`, och undantagna. | REL.28 |
| FX_R19.02 | Ett simuleringssteg ska i snitt ta högst 4 ms vid samma last. | Ett simuleringssteg ska i snitt ta högst 4 ms vid samma last som FX_R19.01: 200 föremål i nivå A, 2 000 i nivå B och åtta levande tryckvågor. | W4.G3 |
| FX_R19.03 | Tiden från tangenttryck till verkan i simuleringen ska vara högst ett steg. | Tangenterna ska läsas varje bildruta, och ett tryck ska verka i det första simuleringssteget efter att det lästs, så att tiden från tryck till verkan är högst en bildruta. | W1.Q15c, W2.PC2 |

## Image-review notes

Accepted as they are, as a group: 278 notes in 37 reviews. A note is an observation the reviewer did not count as a defect; every image they concern was approved. The 14 named below are the ones the play session looks at; the play session's answer on them is the customer's.

| Wave | Reviews (notes) | Notes | Named for the play session |
|---|---|---|---|
| W0 | `bilder.md` (N1–N7) | 7 | – |
| W1 | `bilder.md` (N1–N17) | 17 | – |
| W2 | `bilder.md` (N1–N14) | 14 | – |
| W3 | `bilder.md` (N1–N12) | 12 | N3: in ring mode the players' marks differ by 2–3 px |
| W4 | `bilder-lab-screen.md` (2), `bilder.md` (7), `bilder-runda-2.md` (4 new) | 13 | – |
| W5 | `bilder-lab-screen.md` (4), `bilder.md` (8), `bilder-runda-2.md` (5 new), `bilder-grind.md` (5 new), `bilder-runda-3.md` (4 new), `bilder-runda-4.md` (1 new) | 27 | `bilder-grind.md` N14: the editor's right panel half out of sight at the default window size; N18: the editor's text has one size (built in 1.0, B); `bilder-runda-3.md` N19: the problems list out of view |
| W6 | `bilder-grind.md` (9), `bilder-runda-2.md` (7), `bilder-runda-3.md` (2) | 18 | – |
| W7 | `bilder-grind.md` (16), `bilder-runda-2.md` (12), `bilder-runda-3.md` (1) | 29 | `bilder-grind.md` N12: the tutorial's first target cannot be told from its ring |
| W8 | `bilder.md` (15), `bilder-runda-2.md` (11), `bilder-runda-3.md` (6), `bilder-runda-4.md` (4) | 36 | – |
| W9 | `bilder.md` (7), `bilder-runda-2.md` (7), `bilder-runda-3.md` (7), `bilder-runda-4.md` (10), `bilder-runda-5.md` (6), `bilder-runda-6.md` (5), `bilder-runda-7.md` (6), `bilder-runda-8.md` (10) | 58 | `runda-3` N4: "SKEPP" names two rows; `runda-4` N10: the heading face's letter spacing; `runda-5` N11: own ship on the radar (built in 1.0, B), N13: the radar against sketch B, N14: the legend's four marks (built in 1.0, B); `runda-7` N22, N24: the setup picture's place, the ship drawn large and thin; `runda-8` N31: the four marks may be read as something else, N33: no chip without equipment |
| W9b | `bild-c.md` (8), `bild-d.md` (8), `bild-e.md` (9), `bild-f.md` (8), `bild-g.md` (7), `bild-grind.md` (7) | 47 | – (the play session tries no W9b part) |

## Counts

| Source | Rows | As built | Built | Answered | Done since | Struck | Senare | W10 | Adopted | Known lim. | Closing list | Same as |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| Decisions taken with the plan | 35 | 13 | 11 |  |  | 3 | 2 | 2 | 3 |  | 1 |  |
| `docs/genomforandeplan.md`, sections 8 and 9 | 9 |  |  |  | 2 |  | 1 |  |  |  | 5 | 1 |
| W0 gate report | 15 | 7 |  |  | 5 |  | 1 |  |  | 1 | 1 |  |
| W1 gate report and protocol | 31 | 6 | 2 | 4 | 7 |  | 1 |  |  |  | 11 |  |
| W2 gate report and protocol | 17 | 9 | 2 | 1 | 2 |  | 1 |  |  |  | 2 |  |
| W3 gate report, protocol, omfang.md and krav-catch-up-2.md | 43 | 30 | 3 |  | 7 |  |  |  |  | 1 |  | 2 |
| ADRs 0009–0029 (W0–W3) | 6 | 1 |  |  | 3 |  |  |  |  |  | 1 | 1 |
| W4 gate report | 18 | 10 | 2 |  | 4 |  | 1 |  |  |  | 1 |  |
| W4 protocol | 7 | 6 |  |  | 1 |  |  |  |  |  |  |  |
| W5 gate report | 27 | 21 | 3 |  | 2 |  |  |  |  |  | 1 |  |
| W5 protocol | 12 | 11 |  |  | 1 |  |  |  |  |  |  |  |
| ADRs 0037–0064 (W4 and W5) | 19 | 16 |  |  | 1 |  |  |  |  |  | 2 |  |
| W6 gate report | 8 | 7 |  |  | 1 |  |  |  |  |  |  |  |
| W6 gate report, open points | 11 | 9 |  |  | 1 |  |  |  |  |  | 1 |  |
| W6 protocol, decisions | 13 | 12 |  |  | 1 |  |  |  |  |  |  |  |
| ADR 0065, 0066, 0069 (W6 questions, all met above) | 3 |  |  |  |  |  |  |  |  |  |  | 3 |
| W7 gate report | 6 |  |  | 1 |  |  |  |  |  |  |  | 5 |
| W7 gate report, open points | 11 | 8 |  |  | 3 |  |  |  |  |  |  |  |
| W7 protocol, decisions | 94 | 82 | 1 |  | 3 |  |  |  |  |  | 2 | 6 |
| ADR 0077, questions added after the protocol | 8 | 8 |  |  |  |  |  |  |  |  |  |  |
| ADR 0079 (all met above) | 4 |  |  |  |  |  |  |  |  |  |  | 4 |
| W8 gate report | 21 | 7 | 3 | 7 | 3 |  | 1 |  |  |  |  |  |
| W8 protocol, section 12 | 49 | 39 | 1 | 7 | 1 |  |  |  |  | 1 |  |  |
| W8 decision notes (ADRs 0080–0098): questions not in section 12 | 3 | 3 |  |  |  |  |  |  |  |  |  |  |
| W9 gate report | 19 | 10 | 4 | 2 |  |  | 1 |  |  | 1 | 1 |  |
| W9 protocol, section 12 | 18 | 14 | 3 |  |  |  | 1 |  |  |  |  |  |
| W9 look protocol note | 1 | 1 |  |  |  |  |  |  |  |  |  |  |
| W9 requirement proposals | 4 |  |  |  |  |  |  |  | 4 |  |  |  |
| W9 decision notes (ADRs 0099–0110, 0120, 0123–0130): questions not in section 12 | 5 | 4 |  |  |  |  |  |  |  |  | 1 |  |
| W9b gate report | 11 | 4 | 1 | 2 |  |  |  |  | 1 | 3 |  |  |
| W9b protocol, section 9 | 50 | 36 |  | 12 |  |  |  |  |  | 1 | 1 |  |
| **All** | **578** | **374** | **36** | **36** | **48** | **3** | **10** | **2** | **8** | **8** | **31** | **22** |

Rows that make a requirement's text precise: 39, giving the 42 changed texts above (several rows share a text). Questions already answered by the customer: 36 rows, listed only for completeness. What only a person can judge: 31 rows, carried to `docs/release/1.0/beslut.md`.

## Consequences

- **For the streams.** Stream A builds REL.18–REL.20, W9.O3, W9.O9, W8.O9, W9b.O3a and the W4 lab scenes (W4.O1). Stream B builds REL.15, REL.21–REL.26, W9K.2, W9K.3, W5.O5, W8.O5 and the tests of W4.O3. Stream C adds the 4 ms assertion with eight live waves (W4.G3), re-audits the requirements whose missing part was built later, and writes `lsans-15` into `docs/material.md` (W3.PG). Stream D builds REL.31, REL.32, W5.O4 and W9.O5.
- **For `krav.yaml`.** 42 texts made precise, two new requirements, three struck, three moved (FX_R18.26 and FX_R04.31 to `Senare`, FX_R17.16 to W10), and every `manuell:` line of an open requirement to the release gate. The integrator makes the changes (`docs/release/1.0/kravandringar.md`); this note does not.
- **For the release notes.** Each `Known limitation` row is named there, with the gamepad's untried hardware (REL.30), the unnotarised package (REL.32), and the play session's open points.
- **For the customer.** What only a person can judge is in `docs/release/1.0/beslut.md`: part (a) is the play session, part (b) is what the customer approves "utan egen kontroll". Nothing here is closed until the customer approves that list, word for word, in the release gate.
- **Undoing.** Any row can be reversed by the customer's word; the rows say what is built, so reversing one means building something, or striking a requirement, after 1.0.

## Addendum, 2026-12-21: added at integration

Decided by the integrator on the same mandate, awaiting the customer's approval of the closing list. The texts are in `docs/release/1.0/kravandringar.md`, section "Added at integration".

| Row | Source | Question | Decision | Reason | Requirements |
|---|---|---|---|---|---|
| INT.1 | `docs/release/1.0/omrevision.md` | Must values that shape the feel be changeable while the game runs, in a development mode? | Text made precise: the values lie in data files and change without recompiling. The six values the re-audit found in code are moved to data files in 1.0 | Data files are read at start (REL.7); the flight lab's panel already changes the flight values while it runs | FX_R01.07 |
| INT.2 | `docs/release/1.0/omrevision.md` | A broken level file "goes back to the menu": what if it is one of the game's own? | Text made precise to what is built: a player's own broken level leaves the choices and is named; a missing or broken file of the game's own gives an error screen that names it | Without its own files the game has no menu to go back to | FX_R07.10 |
| INT.3 | `docs/release/1.0/omrevision.md` | Points 5–6 of the zoom's list (a locked target, mission points) | Text made precise: the zoom holds points 1–4; the nearest enemy and the goals are pointed out by the radar's arrows | The game has no locked target; the arrows already point to both (FX_R08.14) | FX_R08.02 |
| INT.4 | `docs/release/1.0/stream-b.md`, `docs/adr/0133` | The demo behind the main menu: a recorded match, or bots playing? | Text made precise: bots play a duel behind the main menu, as built; the meaning, a match shown behind the menu, is kept | A live duel needs no shipped recording and never goes stale when the simulation changes | FX_R16.13 |
| INT.5 | `docs/release/1.0/stream-b.md` | "Upplösning" among the picture's settings, when the game never changes the screen's resolution (FX_R16.07)? | Text made precise: the window's size is the setting | Full screen keeps the screen's resolution; the window's size is what a player chooses | FX_R16.06 |
| INT.6 | `docs/release/1.0/kravrevision.md`, stream I | A squeezed object "takes damage": always, or as a contact does? | Text made precise: damage as at a contact with the body, when the impact is over the damage threshold | A slow squeeze is a slow contact; the threshold is the game's one rule for contact damage (FX_R02.11) | FX_R04.28 |
| INT.7 | stream I's `LevelFieldsActTest` | Two level fields, the builder and the gravity role, are read by nothing in the game, only in the editor | Text made precise: they are information the editor shows and checks; every other field acts in the game | The gravity role is given to the player in the level's description (FX_R01.08); showing the fields in the menus would change the menu images for no play value | FX_R07.04 |
| INT.8 | `docs/release/1.0/kravrevision.md`, final audit | The hard cap "for all objects": particles (level C) too? | Text made precise: the hard cap holds for levels A and B | Particles are picture, not objects of the simulation (FX_R05.02, made precise in 0131); they live seconds and touch nothing | FX_R04.15 |
