# 0107 The customer's answers of 2026-12-11

**Status:** in force. 2026-12-11, wave W9, the gate. Written in English at the customer's request. Changes no `api` package and no file format. It changes the requirement file: five origins, and the wave of eight requirements, which now lie in a new wave `W9b`. Answer 2 (the font) is replaced by `0123` (2026-12-20): the headings take Audiowide, and Titillium Web stays for long texts.

## Context

The W8 and W9 gates left questions for the customer in their reports and decision notes. On 2026-12-11 the lead builder put twelve of them to the customer in the lead builder's session, in three rounds. The customer chose among options, or wrote an answer of their own.

The questions and answers below are copied word for word from the lead builder's record of that session. That record is a file in the session's folder, `gate9/customer-answers.md`, not in the repository. Where the record gives the text of the option chosen, it is copied too. The repository cannot show who chose; `0009` says how such answers are recorded, and this note follows it:

- each question and answer is given verbatim;
- nothing is read into an answer beyond what it covers, and each answer says below what it does not decide;
- the customer is told by the lead builder that the answers are recorded here.

**None of these answers is a signature.** No human check of W8 or W9 is signed by them, no requirement is set to `klar` by them, and no line "godkänt av" is written from them.

## The answers

### 1. The five requirements of the menu and text pass

> Q: "W9's menu and text pass added five requirements as proposals (FX_R16.16–16.20): one style through the glow on every screen, a bundled free-licence font, every screen gone through in Swedish and English fitting from 1024×640, help lines naming the device's buttons, and a backdrop behind text over the world. They are built but marked 'Obekräftat'. What should happen to them?"
>
> A: "Confirm all five (Recommended)"

- **Decides:** FX_R16.16, FX_R16.17, FX_R16.18, FX_R16.19 and FX_R16.20 are the customer's requirements. Their origin in `docs/krav/krav.yaml` changes from `Obekräftat` to `Önskemål`.
- **Does not decide:** their statuses, which do not change. Each stays as the requirement file has it, and the four with `manuell: docs/waves/W9/grindrapport.md` still wait for the human check there. Whether the screens read well through the glow, whether the text fits and reads well, and whether the backdrops are welcome are still the play test's.
- **Settles:** `0099`'s "When the customer answers, each takes the mark the answer gives it, or is struck", for all five.

The origin `Obekräftat` stays in the requirement tool for later proposals; no requirement carries it now.

### 2. The font

> Q: "The interface font is Titillium Web SemiBold (free SIL OFL licence), chosen by me from four candidates; the sample sheets are in docs/waves/W9/font-samples/. Keep it?"
>
> A: "Keep Titillium Web (Recommended)"

- **Decides:** the font is kept. It is no longer only the builder's choice.
- **Does not decide:** whether it reads well at the standard size and the largest, and whether it is sharp at every size on the screen the game is played on. Those questions stay in `grindrapport.md` ("FX_R16.17, the font"), and FX_R16.17 stays `pågår` until that check is signed.
- **Settles:** `0103`'s "The builder's choice, open to the customer, who named no font", and `0099`'s "records the choice as the builder's, open to the customer".

### 3. The ghost of the best lap

> Q: "The ghost of the best lap in races is today one per computer: the fastest lap by anyone on it. Should it be per profile instead, so each player races their own best lap?"
>
> A: "Per profile (Recommended)"

- **Decides:** the ghost of the best lap is kept, and shown, per profile. Each player races the ghost of their own best lap. It is built in this round; `0106`'s addendum of 2026-12-11 says how.
- **Does not decide:**
  - The best times themselves (FX_R09.05). The question asked about the ghost, and they stay per computer as before.
  - What a person playing without a profile sees. That is the builder's choice, recorded in `0106`'s addendum.
  - Whether a ghost is ever taken for a ship. That stays the play test's.
- **Settles:** `0106`'s "The player's own" paragraph, the requirements audit's N2 in `0106`, and the question "FX_R09.06, a question for the customer" in `grindrapport.md`'s part E section.

### 4. The slowdown at a huge explosion

> Q: "At a huge explosion the game briefly slows down (to 0.35 of its speed for about 0.6 s). It happens only with one person at the screen (bots allowed), never with two or more people, and never with 'Färre blixtar' on. Is that the right reading of 'enspelarläge' in FX_R14.18?"
>
> A: "Yes, as built (Recommended)"

- **Decides:** "enspelarläge" means one person at the screen, bots allowed, and the slowdown is off with "Färre blixtar". Nothing is changed, and FX_R14.18 stays `klar`.
- **Does not decide:** whether the moment of slowdown feels like weight or like stutter. That question stays in `grindrapport.md` ("FX_R14.18, how it feels").
- **Settles:** `0105`'s N3 and the question "FX_R14.18, the slowdown: the builder's reading, to be confirmed" in `grindrapport.md`'s part C2 section.

### 5. The class band

> Q: "W8's plan promises that each pair of ship classes wins 35–65 % of duels against each other. With the game's neutral bot (Dag) all six pairs hold (40–56 %). With each of the eight named personalities flying both sides, 18 of 48 pairs fall outside (e.g. Ada's and Frej's Scout wins 0–11 %). What must the band hold for?"
>
> A: "Neutral bot only (Recommended)"

- **Decides:** the plan's proof "Dueller mellan skeppsklasser ligger inom 35–65 %" holds for the game's neutral bot. `ClassBalanceTest` asserts it for that bot alone, as it does now. A band per named personality is not required, and no class tactics under the traits are to be built for it.
- **Does not decide:**
  - Whether the named personalities' class duels feel fair in play. The table in `0093` stays data for the play test.
  - The class values against chapter 3's table (W8 gate report, question 7; `0090`, `0093`). That question was not asked.
- **Settles:** `0092`'s D2 (choice (a)), `0093`'s question 1, which was the lead builder's reading until now, and question 1 of `docs/waves/W8/grindrapport.md`.

### 6. Bots contesting the zone

> Q: "In Håll zonen the bots now contest: they go round a planet to a rival sharing their zone, and send part of the team to the other team's zone (my choice in W8's gate). Keep that?"
>
> A: "Keep contesting (Recommended)"

- **Decides:** the bots keep contesting the zone as `0096` built it. Nothing changes.
- **Does not decide:**
  - The seating order of the named bots (`0096`; `0092`, N5). It was not asked.
  - Månkarusellen's limit and length (`0094`, open question 2, its first half), beyond what answer 7 keeps.
- **Settles:**
  - `0092`'s question 3, its half on contesting.
  - `0094`'s open question 2, the same half.
  - `0096`'s "Whether the bots should contest at all".
  - Question 2 of the W8 gate report.

### 7. The team modes' points limits

> Q: "Each team mode now has its own default points limit (my choice, from measured matches): Samlarkamp first to 20, Håll zonen first to 60, Strid, Erövra flaggan and Boll first to 3. FX_R09.01.07 describes Samlarkamp as 'flest kristaller'. Keep these defaults?"
>
> A: "Keep as built (Recommended)"

- **Decides:** the defaults of `0094` stay: Samlarkamp first to 20, Håll zonen first to 60, Strid, Erövra flaggan and Boll first to 3. Each mode still offers "most points" in the setup.
- **Does not decide:** a change to FX_R09.01.07's text. It is not changed: "most points" is still one of Samlarkamp's choices, so "flest kristaller" can still be played.
- **Settles:** `0094`'s open question 1, including whether Strid at four against four should default higher (it stays first to 3), and question 3 of the W8 gate report.

### 8 and 9. W8's eight unbuilt Kan requirements

Answer 8 was unclear. The lead builder asked again in round 3, and answer 9 is the answer that decides. Both are recorded.

> Q (8): "W8 has eight requirements with priority Kan (may) that were never built: two-player mother ships (FX_R03.13), side thrusters that turn the ship (FX_R03.14), directional shields (FX_R06.11), a laser-only one-hit mode (FX_R06.12), wormholes (FX_R07.03.15), destructible terrain (FX_R07.07), a ship editor (FX_R11.20) and bots that sling and curve shots (FX_R12.05). What should happen to them?"
>
> A (8), written in "Other": "Hantera dem."

> Q (9): "You answered 'Hantera dem.' about W8's eight unbuilt Kan requirements (two-player mother ships, side thrusters that turn the ship, directional shields, a laser-only one-hit mode, wormholes, destructible terrain, a ship editor, bots that sling and curve shots). What do you want me to do?"
>
> A (9): "Build all eight in a wave of their own"
>
> Option text: "A new wave after W9's gate and before W10 (network); roughly the size of W8, several days. Destructible terrain and directional shields change the simulation."

- **Decides:** the eight requirements are built in a wave of their own, after W9's gate and before W10. The wave is called `W9b`.
  - FX_R03.13, FX_R03.14, FX_R06.11, FX_R06.12, FX_R07.03.15, FX_R07.07, FX_R11.20 and FX_R12.05 get `vag: W9b`. Their status stays `planerad` and their priority `Kan`.
  - The requirement tool knows the wave (`Registry.WAVES`, between W9 and W10), and the generated tables list it in that order.
- **Does not decide:**
  - What the wave delivers in detail, how each requirement is proven, and what its human check is. **The section "W9b De åtta Kan-kraven" in `docs/genomforandeplan.md` is the builder's proposal, pending the customer.** The customer has not seen it.
  - The order of the eight within the wave.
  - Anything of W9's gate, which still comes first.
- **Later:** on 2026-12-17 the customer answered "ja, bygg W9b" to the builder's proposal to build W9b while W9's gate waits, on a branch of its own. W9b is therefore built before W9's gate, not after it (`0111`).
- **Settles:** question 8 of the W8 gate report ("keep for later, or strike?"): neither, they are built next.

### 10. Belägringen's body

> Q: "Belägringen (the mother-ship mission) lost its planet in W8 because the planet sheltered nothing; the level's gravity now has no role, the only shipped level like that. Should it get a body with a real role?"
>
> A: "Yes, add a body (Recommended)"
>
> Option text: "E.g. a moon the mother ship's path bends round, used to shelter or sling; I design it, the levels reviewer checks it."

- **Decides:** Belägringen gets a body with a real role. The builder designs it, and the levels reviewer checks it.
- **Does not decide:**
  - Which body, and its role. The moon is an example in the option text.
  - Whether a person finds the level fair, which only flights by a person can show.

  The work is done on another branch, in a note of its own. This note's commits do not contain it.
- **Settles:** `0091`'s question 2 and question 6 of the W8 gate report.

### 11. Flykten's margin

> Q: "Flykten (the star that explodes) is now tight: a player must start within about 2 s and aim 250–550 e above the star's surface; 28 of 72 test flights won. Make it easier now, or judge it in the play test?"
>
> A: "Make it a little easier (Recommended)"
>
> Option text: "E.g. the star explodes a second later and the warning comes before the last chance to start; the sling must still be the only way out."

- **Decides:** Flykten is made a little easier now. The pass round the star must still be the only way out.
- **Does not decide:**
  - How much easier, and by which change. The option text gives examples.
  - Whether the mission is fair on a first try. That stays in `grindrapport.md`'s Flykten check.

  The work is done on another branch, in a note of its own.
- **Settles:** the margin that `0104`'s addendum measured ("28 of 72 flights"), as a question of whether to wait for the play test: it is not left to wait.

### 12. A ship that runs dry in a team match

> Q: "In a team match, a ship that runs out of fuel is brought back to its start after a short time and drops what it carries (my fix in W8's gate; nothing on screen says why yet). Keep that rule?"
>
> A: "Keep, and show why (Recommended)"
>
> Option text: "Same rule, plus a short text like 'Tom tank, tillbaka till start' when it happens."

- **Decides:**
  - The rule of `0090` stays, and so does `mode.dryTime`.
  - Neither of the judge's alternatives is added: unlimited fuel on the team levels, or a pad at each base.
  - When a ship is brought back for running dry, its pane shows a short text saying why. It is built in this round; `0090`'s addendum of 2026-12-11 says how.
- **Does not decide:**
  - A sound for it, which N11 also asked about.
  - Whether a ship that runs dry in Håll zonen, landed in the zone, is rightly taken out of it after 2 s (`0090`'s second question). Neither was asked.
  - Whether a player understands the text. That is the play test's.
- **Settles:**
  - `0090`'s question "Does the customer want one of them as well, or instead?": neither.
  - `0090`'s N11 "should a sign or a sound say why a ship came back?": a sign.
  - `0098`'s open item on `mode.dryTime`.
  - Question 5 of the W8 gate report.

## What is still open

Of the W8 gate report's nine questions, these were not asked on 2026-12-11 and stay open:

- question 4, the gamepad layout (`0095`);
- question 7, the class values against chapter 3's table;
- question 9, the builder's two choices in `0098`.

Every question for the play test and every human check of W8 and W9 stays as the gate reports have it.

## Consequences

- `docs/krav/krav.yaml`, `kravspecifikation.md` and `matris.md` (generated) carry the new origins and the wave `W9b`. The matrix has a section for W9b, between W9 and W10.
- `KravToolTest.theWaveW9bLiesBetweenW9AndW10InTheMatrix` shows that the tool takes the wave and orders it between W9 and W10.
- `docs/genomforandeplan.md` has the section for W9b, as the builder's proposal.
- Answer 3 is built under `0106`'s addendum of 2026-12-11, answer 12 under `0090`'s. Answers 10 and 11 are built on another branch.
