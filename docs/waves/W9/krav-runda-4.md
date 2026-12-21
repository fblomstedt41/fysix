# W9: requirements audit (kravrevisor), round 4: the new look

Audited on `main` at `54062671`, 2026-12-20. Written in English at the customer's request. Requirement IDs, statuses and file names are as the repository has them. Round 3 is `docs/waves/W9/krav-runda-3.md`.

This round covers the rework of the look after the customer's choice of 2026-12-20 (`docs/adr/0123` to `0129`):

- **The commits.** The brief named `ee0f14b3^..HEAD` (11 commits). The rework starts earlier, at `bb7cf5ad` (`0123`), and `dadfb739` and `233c9a52` add `MenuLookTest` and change `GameSessionTest`. So I audited `bb7cf5ad^..54062671` (15 commits).
- **The builder's proposals.** `docs/waves/W9/kravforslag-utseende.md`. It is uncommitted.
- **What the documents claim about FX_R16.16, FX_R16.17 and FX_R16.18.**

## What I did

- **Requirements and matrix.**
  - `docs/krav/krav.yaml` and `kravspecifikation.md` are unchanged over the range (`git diff --quiet bb7cf5ad^..HEAD`), and in the working tree.
  - I compared every row of `docs/krav/matris.md` at `bb7cf5ad^` and at HEAD with a script. Ten rows changed, and no status changed. The only citations that went away are two `InterfaceFontTest` tests that were renamed (FX_R16.17).
  - `kravGenerate` in a clean worktree left the matrix unchanged.
- **What I read.**
  - Every new or changed test with `@Krav` over the range: `HudLookTest`, `RadarAndMapLookTest`, `MenuLookTest`, `SetupPreviewTest`, `TableTest`, `ScreenWalkFitTest`, `ResultsTableTest` and `InterfaceFontTest`.
  - The changes to `GameViewTest`, `GameSessionTest`, `TournamentGameTest`, `TextBackdropTest`, `TextWalkTest`, `SharedFramingTest` and `CreditsTest`.
  - The display's code: `HudLook.java`, and `GameView.hud` and `GameView.gauges`.
  - ADRs `0123` to `0129`, `kravforslag-utseende.md`, `grindrapport.md` (committed at `a01a9410`), `bilder-runda-4.md` and `-7.md`, and README's uncommitted W9 row.
- **A scratch worktree.** I made a detached worktree at `54062671` in my scratchpad. I planted faults there one at a time and reverted each with `git checkout -- .`. `git status` there was empty after each revert. I changed nothing in `fysix2`.
- **Unfaulted runs.**
  - `./gradlew kravCheck`: `414 requirements, 273 done, 369 cited by tests`, exit 0.
  - `:client-core:test`, 17 classes, the new and changed ones and those of FX_R16.01, FX_R08.14 and FX_R16.08: 162 tests, 0 failures.
  - `:client-gdx:renderTest`: 82 tests, **5 failed** (H1, N4).
- **Not run.** No `check` as a whole, `soak`, `perf`, `smoke`, `frameTime` or `packageCheck`.

### Faults planted

All in `GameView.gauges` (`client-core/src/main/java/net/force2dev/fysix2/clientcore/internal/GameView.java:1535`). This is what the display's dials and the lines beside them read from for a ship in play.

| # | Fault | Ran | Result |
|---|---|---|---|
| A | The hull and the fuel read from the class's file instead of the ship (always full). The mass is always `10.0` and the acceleration always `100.0` | All of `:client-core:test` (130 classes, 774 tests) | **Not caught.** See B1. |
| B | A shield in directions passed to the display as one whole (`List.of()` in place of `status.sectors()`) | All of `:client-core:test` (774 tests) | **Not caught.** See N6. |

My first try at fault A swapped the hull and the shield. Error Prone stopped it at compile time (`ArgumentSelectionDefectChecker`), so I used the fault above instead.

## Requirements whose evidence moved, or whose display changed

| ID | Status | Verdict | Grounds |
|---|---|---|---|
| FX_R16.01 | klar | **partly shown** | Its three quick tests (`GameViewTest.java:231`, `:461`, `:497`) are unchanged and green. But they read `HudBlock.lines()`. For a ship in play, the display no longer draws lines 1–5 (`HudLook.rest`, `HudLook.java:251`). It draws the hull, shield, energy, fuel, speed, weapon and rounds from `GameView.gauges`, which no test ties to the ship (fault A). Its render test is red at HEAD (H1). |
| FX_R03.05 | klar | **partly shown** | It has one test, `GameSessionTest.java:420`, which reads the line `Massa 12.3   Acceleration 179`. That line is not drawn. The drawn "Massa" and "Acceleration" come from `gauges`, and fault A (mass 10.0, acceleration 100.0) passes every quick test. |
| FX_R08.14 | klar | shown | Its six tests from before are unchanged and green. `theWholeLevelStandsInsideTheRoundScreen` shows a part: a round radar must not clip the level's corners, or things outside the picture would go unshown. `theRadarIsARoundScreenWithItsRimRingsOfRangeAndASweepThatTurns` shows no part of the text (B2). |
| FX_R16.08 | klar | shown | Its 17 tests from before are unchanged and green, the two map render tests too. The two new `RadarAndMapLookTest` marks show none of its text (B2). |
| FX_R06.11 | klar | shown | Shown by the simulation's tests, as before. In the display, `HudLookTest.aShieldInDirectionsIsFourArcsRoundTheDialsMiddleTheFrontUp` shows a part gone as a missing arc, with made-up values. See N6. |
| FX_R08.12 | klar | shown by its quick tests | `SharedFramingTest` was changed to read the composed grounds and the round plate. It still measures what the camera frames against the interface. Its render tests `aSplitDuel…` and `aSharedDuel…` are red (H1). |
| FX_R13.11 | klar | shown | `TournamentGameTest` is only adjusted to cells split by tabs (`"1. Anna\t"`, `"\t1016\t"`). Every assertion is kept. No `TableTest` cites it. |
| FX_R13.02 | pågår | – | It is the results screen, not the HUD's mass. `ResultsTableTest` now measures the drawn table: each of nine numbers within 0.5 px of its heading's right edge. That is stronger than before. |

The brief listed FX_R13.02 as "mass and acceleration in the HUD". In `krav.yaml` it is "En resultatskärm ska visas efter varje match och uppdrag", status `pågår`. I checked FX_R03.05 for the HUD's mass, and FX_R13.02 as the results screen.

### Did any `klar` requirement lose its proof?

Partly, yes: FX_R16.01 and FX_R03.05.

- No test was removed, and none was weakened.
- But the display now shows these values by a path the tests do not follow. Before `67d8848f`, the painter wrote each line of `HudBlock`. So a test of the lines was a test of what the player read, and `game-split` checked the pixels. Now the lines that the tests read are left out of the drawing. The dials take their values from `GameView.gauges`, and that is tested only through `HudLookTest`, with made-up values (B1).
- The one rendered proof, `GameRenderTest.aSplitDuel…`, fails at HEAD (H1). Even green, it renders one fresh frame, where the hull and the fuel are full. So it cannot catch the case `theDisplayShowsTheFuelBurntAndTheLivesLost` was written for (round 1's P18b): a display that shows what the ship started with.

### Does the matrix agree?

Yes. It is what `kravGenerate` writes. No status differs from `krav.yaml`. The ten changed rows are FX_R06.11, FX_R08.14, FX_R16.04, FX_R16.06, FX_R16.08, FX_R16.16, FX_R16.17, FX_R16.18 and FX_R16.20, all gaining citations, and FX_R16.17 with two renamed tests.

## The new and changed marks

| Test (file:line of `@Krav`) | Marks | Verdict |
|---|---|---|
| `HudLookTest` `:61`, `:109`, `:141`, `:151` | FX_R16.16 | Part shown: one style, colour roles, one text size. |
| `HudLookTest` `:121` | FX_R06.11 | Part shown (the display of the parts), with made-up values. |
| `RadarAndMapLookTest` `:68` (rim, rings, sweep) | FX_R16.16, **FX_R08.14** | FX_R16.16 yes. **FX_R08.14 no.** A rim, rings of range and a sweep are not in its text. They are proposal 2's "rund radar" (B2). |
| `RadarAndMapLookTest` `:108` (the field inside the rim) | FX_R16.16, FX_R08.14 | Part shown. |
| `RadarAndMapLookTest` `:125` (frame and legend) | FX_R16.16, **FX_R16.08** | FX_R16.16 yes. **FX_R16.08 no.** A frame and a legend are proposal 3's added words, not the text in force (B2). |
| `RadarAndMapLookTest` `:168` (the frame drawn before the grounds) | **FX_R16.08**, FX_R16.20 | FX_R16.20 yes (text stays readable over what is under it). **FX_R16.08 no**: draw order is not in its text (B2). |
| `MenuLookTest` `:90` | FX_R16.16, FX_R16.17 | Part shown: the two faces in their roles. |
| `MenuLookTest` `:114`, `:134` | FX_R16.16 | Part shown. |
| `MenuLookTest` `:156` | FX_R16.16, FX_R16.04 | Part shown: the setup with its mode and the players' rows. The comment at `:175` claims more than it asserts (N2). |
| `MenuLookTest` `:190` | FX_R16.16, FX_R16.06 | Part shown: settings for sound, picture and controls exist, in groups. |
| `SetupPreviewTest` `:58`, `:80` | FX_R16.16, **FX_R16.04** | FX_R16.16 yes. A picture of the level or the ship is not in FX_R16.04's text. It is proposal 4's new FX_R16.21 (N1). |
| `SetupPreviewTest` `:102` | FX_R16.18 | Part shown (fits at 1024 × 640). |
| `TableTest` `:39`, `:60`, `:76`, `:91`, `:182` | FX_R16.18 | Part shown: fits, every row reached. |
| `TableTest` `:104`, `:141` | FX_R16.16, FX_R16.18 | Part shown. |
| `ScreenWalkFitTest` (`aTournamentsTableIsReadThroughRowByRow…`) | FX_R16.18 | Part shown. |
| `ResultsTableTest` `:90` | FX_R13.02 | Part shown, stronger than before. |
| `InterfaceFontTest` `:61`, `:77`, `:112`, `:166` | FX_R16.17 | Part shown: both fonts ship, and the logic's widths are the fonts' own. The headings' digits are given one width by the game. |

The tournament table's mark that architecture round 3 found (FX_R13.11 on `TableTest.theTournamentsTableIsSplit…`) is gone. `TableTest.java:182` is FX_R16.18 only.

## The builder's proposals (`kravforslag-utseende.md`)

- **Marked as not in force?** Yes. Line 5 says so in bold, and adds that no requirement was changed and that an answer is written in only as the customer gives it. `krav.yaml` is unchanged, which agrees. FX_R16.21 is not taken in `krav.yaml` (grep).
- **Proposal 1, FX_R16.01** (line 19). The `HudLookTest` claim is true, but only for made-up values. The `TextWalkTest` claim, "a dial's line is drawn as its dial", is more than the test shows. `TextWalkTest.java:170` asserts that a dial's line is *not written*. It does not assert that the dial shows the line's values. The walk uses marked texts, so it cannot read values. If adopted as worded, the requirement could stay `klar` only after B1's test (N3).
- **Proposal 2, FX_R08.14** (line 26). The "shown by" claim is true. "Not shown: det egna skeppet märkt", and the status that follows from it (`pågår` until built and tested), are stated correctly.
- **Proposal 3, FX_R16.08** (line 32). True: `RadarAndMapLookTest.java:125` shows the frame and the legend's words under the field. Status `klar` would hold under that wording. The open point (the legend names no orbits, other ships or doors) is stated.
- **Proposal 4, the new FX_R16.21** (lines 38–43). Each "shown by" is true. "Tydligt" is a judgement, so `pågår` with `manuell:` is the right status, and it is stated.
- **"Not proposed"** (line 47). "Audiowide meets FX_R16.17 as it is" claims a `pågår` requirement is met (B3).

## FX_R16.16, FX_R16.17, FX_R16.18: claims of done or of approval

Nothing I read claims that these three are done, or that the customer approved the new look, except kravforslag line 47 (B3). What I checked:

- **`0123` line 37:** the customer chose from still pictures, "They have not seen the look move or played with it". **Line 39:** "FX_R16.16 and FX_R16.17 stay `pågår`".
- **`0125` line 117, `0126` line 103, `0127` line 70:** each leaves the judgement of the look to the customer and `grindrapport.md`.
- **`bilder-runda-3.md` to `-7.md`:** every "approved" is the image reviewer's verdict on a reference. Each round leaves "whether it is what the customer chose" to the customer.
- **README's W9 row** (uncommitted, line 60): "Om det är snyggt och lättläst har ingen människa avgjort". But it cites the image tests as evidence, and five of them fail at HEAD (H1, N4).
- **`grindrapport.md`** (committed at `a01a9410`, before the rework) still has "None yet" for the signature, and line 51 leaves FX_R16.16–16.18 to the human check. But the question at line 138 is still about Titillium Web alone (B4). An uncommitted rewrite in the working tree, by someone else, updates that question.
- **`0123` line 18** says "The builder's plan was approved", without the customer's words (N5).

## Findings

One Hinder, four Brister, six notes.

### H1 (Hinder): two render tests of `klar` requirements fail at HEAD against their own approved references

- **What.** `GameRenderTest.aSplitDuelHasAPaneForEachPlayerWithADividerAndTheirDisplays` (FX_R08.12, FX_R16.01) and `aSharedDuelShowsBothPlayersInTheirColoursInOnePane` (FX_R08.12, FX_R14.19) both fail: "player 1's numbers ==> expected: <true> but was: <false>". The failing lines are `client-gdx/src/test/java/net/force2dev/fysix2/client/gdx/GameRenderTest.java:92` and `:115`.
  - Each asserts more than 1000 white pixels in (0,30)–(300,140).
  - My render of `game-split.png` is identical to the reference installed in `c4c86e7b`: 0 of 921 600 pixels differ. It has 672 such pixels, and `game-shared.png` has 672 too.
  - The reference before `c4c86e7b` had 2 636.
  - The dials' numbers are fewer white pixels than the old lines of text, and the threshold was not changed.
- **Why it matters.**
  - These tests are FX_R16.01's only rendered proof, and two of FX_R08.12's.
  - They stop before `assertMatchesReference`, so the comparison with the approved image never runs.
  - `check` fails at HEAD.
  - Rounds 4–6 of the image review rendered with `renderProbe`, which does not run these assertions. Nothing in the range shows that `renderTest` was run.
- **Fix (suggested).** Set the threshold from the approved reference (or count the dials' white and the panel's lines). Then run `:client-gdx:renderTest` and see it green.

### B1 (Brist): the drawn display of a ship in play is not tied to the ship by any test (FX_R16.01, FX_R03.05)

- **What.** `HudLook.rest` (`HudLook.java:251`) leaves out lines 1–5 of a ship in play (`HUD_GAUGE_LINES = 5`, `GameView.java:53`). The dials, the header's speed and the column beside the dials are drawn from `GameView.gauges` (`GameView.java:1535–1563`).
  - FX_R16.01's three quick tests read `HudBlock.lines()`: `GameViewTest.java:231`, `:461` and `:497`.
  - FX_R03.05's only test reads the line `Massa 12.3   Acceleration 179` (`GameSessionTest.java:445–452`).
  - `HudLookTest` passes made-up values to `HudLooks.gauges(…)`.
  - So no test reads the drawn display of a real match for its values. Fault A gave full hull and fuel always, mass 10.0 and acceleration 100.0, and passed all 774 tests of `:client-core:test`.
- **Why it matters.**
  - Both requirements are `klar`, and what they name is what the player reads. That path is now untested: it is "partly shown", which the role makes a Brist.
  - `0126` line 103 says "FX_R16.01 is unchanged: the display still shows all it names". That holds for the lines, which are no longer drawn.
  - The render test (H1), when green, renders one fresh frame with the hull and fuel full. It would not catch fault A's fuel.
- **Fix (suggested).** Add a test in `client-core` that plays a duel as `theDisplayShowsTheFuelBurntAndTheLivesLost` does, then reads `pane.display().texts()`. It should check that:
  - the dials' numbers are the ship's hull, shield, energy and fuel;
  - "Massa …" and "Acceleration …" are the ship's mass and acceleration;
  - the speed and the weapon are there.

  Mark it FX_R16.01 and FX_R03.05, and see it fail with fault A.

### B2 (Brist): three marks on `klar` requirements show the proposed wording, not the text in force

- **What.**
  - `RadarAndMapLookTest.java:68`, `theRadarIsARoundScreenWithItsRimRingsOfRangeAndASweepThatTurns`, is marked FX_R08.14. It asserts a rim, two rings and a sweep that turns a quarter in a second. None of that is in "En radar ska visa kroppar, väggar, skepp och mål utanför bilden, och pilar …". It is proposal 2's "En rund radar".
  - `RadarAndMapLookTest.java:125`, `theMapIsFramedWithItsNameAndWhatItsMarksMeanUnderIt`, is marked FX_R16.08. It asserts a frame and the legend's words. These are proposal 3's added "inom en ram och med en teckenförklaring". The test does not check that the map shows bodies, orbits, goals or the own position.
  - `RadarAndMapLookTest.java:168`, `theMapsFrameLiesUnderTheDisplaysGroundsSoNoLineOfItCrossesTheirText`, is marked FX_R16.08. It asserts that the frame is drawn before the first ground. That is FX_R16.20's part, not FX_R16.08's.
- **Why it matters.** CLAUDE.md rule 1: "Märk bara ett test med krav som det visar en del av; märk aldrig i förväg." The matrix now lists them as proof of two `klar` requirements. The requirements are still shown by their earlier tests, so no status is wrong. This is the same kind of mark as the FX_R13.11 tag that architecture round 3 found.
- **Fix (suggested).**
  - `:68` and `:125`: `FX_R16.16` only.
  - `:168`: `FX_R16.20` only, or with FX_R16.16.
  - Add FX_R08.14 or FX_R16.08 back if the customer adopts proposals 2 or 3.

### B3 (Brist): the proposals say Audiowide meets FX_R16.17, which is `pågår`

- **What.** `kravforslag-utseende.md:47`: "Audiowide meets FX_R16.17 as it is: its ten digits are one width (14 px at the standard size, `TextMetrics`), and its licence ships and is named in the credits."
  - FX_R16.17 also asks for "skarpt i varje textstorlek". That waits for the human check that `manuell: docs/waves/W9/grindrapport.md` points to.
  - Audiowide's own digits are not one width. `0124` line 20: "Audiowide's own digits differ, from 5 px for "1" to 14 px". The game's table gives them one width, and `InterfaceFont.place` centres them. `InterfaceFontTest.java:94–96` tests the table, not the font.
- **Why it matters.** Rule 1: never write that something works if it is not shown. The sentence goes to the customer. It claims a `pågår` requirement is met and credits the font with what the game does.
- **Fix (suggested).** "FX_R16.17's wording needs no change for Audiowide: the game gives its digits one width (`TextMetrics`, `0124`; the font's own differ), and its licence ships and is named in the credits (`CreditsTest`). Whether it is sharp at every text size is still the human check's."

### B4 (Brist): the human check for FX_R16.16 to FX_R16.18 still asks about the look before the rework

- **What.** `grindrapport.md:138`: "FX_R16.17, the font. Is Titillium Web SemiBold a suitable font for the game …". The report was last committed at `a01a9410`, before `0123`. It names neither Audiowide nor the cockpit look (grep: 0 hits). FX_R16.16, 16.17 and 16.18 have `manuell: docs/waves/W9/grindrapport.md`.
- **Why it matters.** A signature there makes these requirements `klar`. As written, it would sign a question about a font that is no longer the headings', the menu rows' or the display's.
- **Fix (suggested).** Before the customer plays, rewrite lines 136–143: Audiowide in the headings, rows and display at every text size and in split screen; the dials, round radar and framed map through the glow; the setup's picture and the tables.
- **Being fixed as I write.** As I finished, `grindrapport.md` and `spelprov.md` had uncommitted changes in the working tree, made by others.
  - The new FX_R16.17 question names both faces: "The interface has two faces: Audiowide for headings, menu rows and the display, and Titillium Web SemiBold for long texts … Is each sharp at every text size".
  - The new FX_R16.16 question asks "Is the new look thought through and good, and does it read in play?"
  - I grepped that diff for "approv", "godk", "klar", "done" and "signed" and found no claim of done or of approval.
  - I did not review the rest of either draft. B4 closes when the rewrite is committed.

### N1 (Notering): the setup's picture is marked FX_R16.04

`SetupPreviewTest.java:58` and `:80` are marked FX_R16.04 ("Menyerna ska omfatta huvudmeny …, val av läge, bana, skepp och utrustning, paus och resultat"). The choice of level and ship is shown elsewhere. The picture of what is chosen is proposal 4's FX_R16.21, not FX_R16.04's text. FX_R16.04 is `pågår`, so no status depends on it. **Fix:** FX_R16.16 only, until the customer decides on FX_R16.21.

### N2 (Notering): a comment claims more than its test asserts

`MenuLookTest.java:175`: "A player's card shows the player's lives, ship and bombs". The test counts only the `LIV` captions (`:176–181`). **Fix:** assert the ship's and bombs' captions too, or say "lives".

### N3 (Notering): proposal 1's "shown by" is stronger than its tests

`kravforslag-utseende.md:19` cites `TextWalkTest` for "a dial's line is drawn as its dial". `TextWalkTest.java:170` asserts only that such a line is not written out. `HudLookTest` uses made-up values. **Fix:** cite the test from B1 once it exists, and say that until then the dials' values are shown with made-up input only.

### N4 (Notering): three setup references wait for their `golden` commit

At HEAD, `GameRenderTest.theMainMenuAndTheDuelSetupMatchTheirReferences` (FX_R16.04), `aTeamModesSetup…` and `theDuelSetupNamesTheBomber…` fail. The renders differ from the references by 41 112, 31 253 and 22 361 pixels. `54062671` changed the setup, and no `golden` commit follows it. `bilder-runda-7.md`, uncommitted, approves the three renders for installation. README's uncommitted W9 row cites "bildtesterna i `client-gdx`" and "`bilder-runda-3.md` till `-7.md`". **Fix:** install the references and fix H1 before README's row is committed.

### N5 (Notering): "the approved plan" is not in the repository

- `0123` line 18 says "The builder's plan was approved". It gives neither the customer's words nor where the plan is.
- `kravforslag-utseende.md:5` quotes "the approved plan's step 6".
- `utseende-2/README.md` line 20 says "The plan is in the builder's plan for this work".

`0009` asks that an approval be quoted word for word. This is the approval of a plan, not of the look, and nothing is signed on it. **Fix:** quote the customer's approval and put the plan, or its steps, in the repository.

### N6 (Notering): the display of a shield in directions

- `GameViewTest.java:2306` (FX_R06.11) asserts the line "Sköld F 0 V … B … H …". That line is no longer drawn.
- The display now shows four arcs and one number, the parts' average (`HudLook.sectors`). Before, each part's number was shown.
- Fault B (the parts passed as one whole) passes all 774 `client-core` tests.

FX_R06.11's text, "kan slås ut var för sig", is shown by the simulation's tests and by `HudLookTest.java:121`, so this is a note. B1's test could cover the arcs too.

### Seen in passing

- `0126`'s table (lines 88–94) and `0127`'s table (lines 52–56) list the marks I question in B2 as they are. They record them; they do not argue for them.
- `TextBackdropTest.everyDisplayOverTheWorldStandsOnABackdropDrawnBeforeTheRadar` says "the painter draws the display's shapes before the overlay". That is `client-gdx`'s order, and the test does not check it. FX_R16.20 is `pågår`.

## What I did not check

- `check` as a whole, `soak`, `perf`, `smoke`, `frameTime` and `packageCheck`. I ran only `client-gdx`'s `renderTest`, and `client-core`'s tests as stated.
- Whether any picture is right. That is the image reviewer's, and I compared pixel counts only.
- `spelprov.md` and README beyond the lines cited. Both are being changed in the working tree by others.
- `editor-gdx` and the editor's panel under FX_R16.16.
- That the customer's words in `0123` are the customer's.

## Verdict

**Not ready for the gate from the requirements' side: one Hinder and four Brister.**

- H1: `GameRenderTest`'s split and shared duels fail at HEAD on a threshold the new display no longer meets.
- B1: FX_R16.01 and FX_R03.05 are `klar`, but no test ties what the display draws to the ship.
- B2: three marks put proposals 2 and 3 on `klar` requirements before the customer has answered.
- B3: kravforslag says a `pågår` requirement is met.
- B4: the committed human check for the look still asks about the old font. An uncommitted rewrite is under way.

No requirement text or status was changed, the matrix agrees with `krav.yaml`, and the proposals are clearly marked as not in force. No document claims that the customer has approved the new look, or that FX_R16.16, 16.17 or 16.18 are done, beyond kravforslag line 47.

This is not a signature; the gate still waits for the customer.

## Addendum, 2026-12-20: recheck of the builder's answers

Rechecked at `9ec8e6ef`, on `main`. Three commits are new since round 4: `a07e10db` (golden), `dc19e34b` and `9ec8e6ef`. The changes to the documents are uncommitted.

### What I did

- **A clean worktree.** I made a detached worktree at `9ec8e6ef` in my scratchpad and planted faults there one at a time. Each was reverted with `git checkout -- .`, and `git status` there was empty at the end. I then removed the worktree.
- **The requirements and the matrix.**
  - `kravCheck`: `414 requirements, 273 done, 369 cited by tests`.
  - `kravGenerate` left `matris.md` unchanged.
  - I compared the matrix with round 4's with the same script. FX_R16.01 and FX_R03.05 gain `GameViewTest.theDrawnDisplayReads…`. FX_R08.14 loses `theRadarIsARoundScreen…`. FX_R16.08 loses the two `RadarAndMapLookTest` tests. FX_R16.04 loses the two `SetupPreviewTest` tests.
  - No status changed, and `krav.yaml` is unchanged.
- **Test runs.**
  - `:client-core:test --tests '*GameViewTest'` unfaulted: passed.
  - `:client-gdx:renderTest --tests '*GameRenderTest*'`: 48 tests, 0 failures.
- **Not run.** The full `check`, which the coordinator has running.

### Faults planted

All in `GameView.gauges`. Each run was `:client-core:test --tests '*GameViewTest'`.

| Fault | Failed | Message (shortened) |
|---|---|---|
| `flies.fuel()` for `status.fuel()` | `theDrawnDisplayReads…` | "expected: <[95, 0, 90, 89]> but was: <[95, 0, 90, 100]>" |
| `flies.shield()` for `status.shield()` | `theDrawnDisplayReads…` | "… but was: <[95, 50, 90, 89]>" |
| mass `10.0` | `theDrawnDisplayReads…` | "the mass: [… Massa 10.0 …]" |
| acceleration `100.0` | `theDrawnDisplayReads…` | "the acceleration: [… Acceleration 100 …]" |
| `List.of()` for `status.sectors()` (round 4's fault B) | `aShieldInDirectionsIsShownInFourParts…` | "four arcs on the dial ==> expected: <4> but was: <1>" |

I did not plant the builder's other three faults (hull, energy, speed). The test asserts each of them in the same way: the dial order, and "FART n".

### Verdicts

| Finding | Verdict | Grounds |
|---|---|---|
| **H1** | **Closed** | `GameRenderTest.java` counts (0,30)–(300,170) and (640,30)–(940,170), with the threshold still 1000. On the references: split P1 1127, P2 1269; shared P1 1129. This is my own count, and it matches the builder's. My render of `game-split` and `game-shared` is identical to the references (0 pixels differ), and all 48 `GameRenderTest` tests pass, so the reference comparison runs again. See R4-N1 on the margin. |
| **B1** | **Closed** | `GameViewTest.theDrawnDisplayReadsTheShipsHullShieldEnergyFuelSpeedMassAndAcceleration` (`@Krav({"FX_R16.01", "FX_R03.05"})`) reads `pane.display().texts()` of a real duel after fuel is burnt, energy spent and the hull hit. It asserts the dial numbers in dial order, "FART n", "Massa x.x", "Acceleration n" and "Kanon (energi)". Four of fault A's parts failed it in my runs. FX_R16.01 and FX_R03.05 are now **shown**: what they name is read where the player reads it, from the ship. The lives and the goal stay as lines, which `TextWalkTest` holds as drawn. `0126`'s Consequences now say why the test reads the drawn display. |
| **B2** | **Closed** | `RadarAndMapLookTest.java:68` and `:125` are `FX_R16.16` only, and `:168` is `FX_R16.20` only. `:108` keeps FX_R08.14, which round 4 accepted. `0127`'s table follows. FX_R08.14 and FX_R16.08 rest on their earlier tests, which are unchanged. |
| **B3** | **Closed** (uncommitted) | `kravforslag-utseende.md`'s "Not proposed" now says that both requirements are `pågår`. It says "FX_R16.17's wording needs no change for Audiowide", that the game gives the digits one width while "the font's own digits differ, from 5 px for "1" to 14 px", and that sharpness "is still the human check's". Nothing in it now claims a requirement is met. |
| **B4** | **Open** | As the builder says: it closes when the rewrite of `grindrapport.md` is committed. |
| **N1** | **Closed** | `SetupPreviewTest.java:58` and `:80` are `FX_R16.16` only. `0129` says "(FX_R16.16, and FX_R16.18 for the menu that still fits)", which matches `:102`. |
| **N2** | **Closed** | `MenuLookTest.java:175` says "lives", as asserted. |
| **N3** | **Closed** (uncommitted) | Proposal 1's "Shown by" now says `HudLookTest` "uses made-up values". It cites the new `GameViewTest` for the real duel. It says `TextWalkTest` "does not read the dial's values". All three are true. |
| **N4** | **Closed** | `a07e10db` installs the three setup references. The three setup tests are among the 48 that pass. |
| **N5** | **Closed, with R4-N2** (uncommitted) | `docs/waves/W9/utseende-2/plan.md` holds the plan. It says the approval was the chat's plan prompt, "carries no words of the customer's own", and that the tool answered "User has approved your plan." `0123` line 18 now says the same, and that the approval covers "the plan's steps, not the look". `utseende-2/README.md` and kravforslag point to it. I cannot check that the plan is verbatim, or the time of the approval. Both are on the builder's word. |
| **N6** | **Closed** | `aShieldInDirectionsIsShownInFourPartsAndAPartKnockedOutIsNot` now reads the lit arcs round the hull dial in the drawn display: 4, then 3 with none above the middle and the left, right and back present. Fault B fails it. |

### New notes

#### R4-N1 (Notering): the panel's count clears its threshold by about 13 %

- **What.** Player 1's panel holds 1127 white pixels (shared 1129), against a threshold of 1000.
- **Why it matters.** A later change of the display that is otherwise right could take it under again. The same happened in `c4c86e7b`: 2 636 fell to 672. The builder gives the same region without a panel as 0–4. In `game-shared`, (640,30)–(940,170) holds 8 by my count. The point stands either way: the threshold tells a panel from none by a wide margin.
- **Fix (suggested).** None needed now. When the display changes, check the count along with the reference.

#### R4-N2 (Notering): kravforslag's quotation of the plan is shortened without a mark

- **What.** `kravforslag-utseende.md:5` quotes "Förslag till ändrad lydelse läggs fram för beställaren och förs inte in utan besked." `plan.md:106` reads "Förslag till ändrad lydelse (till exempel "som mätare") läggs fram för beställaren och förs inte in utan besked."
- **Why it matters.** The meaning is the same, but a quotation in quote marks should be word for word or mark what it leaves out.
- **Fix (suggested).** Add "(…)", or quote it whole.

### Verdict after the recheck

**From the requirements' side: no Hinder. One Brist is open, B4, and it closes when `grindrapport.md`'s rewrite is committed.**

- H1, B1, B2, B3, N1–N6 are closed. B3, N3 and N5 are closed in uncommitted documents and hold once those are committed as I read them.
- FX_R16.01 and FX_R03.05 are now shown.
- No `klar` requirement lacks its proof, and the matrix agrees with `krav.yaml`.
- Two new notes, R4-N1 and R4-N2, are wording and margin only.

This is not a signature; the gate still waits for the customer.
