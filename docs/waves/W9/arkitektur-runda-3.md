# W9 architecture review (round 3): the tables of a menu in columns

Reviewer: `arkitekturvakt`. Main checkout `fysix2`, `HEAD` at `b139f6ae`, with an uncommitted change on top: `git diff HEAD` (9 files, +223 / −222) and two untracked files, `client-core/.../internal/Table.java` and `docs/adr/0128-the-tables-of-a-menu-in-columns.md`. I left out `docs/how-we-worked.md` (the customer's) and `docs/waves/W9/bilder-runda-5.md` (another reviewer's). I changed no source, test, data, requirement or reference file. This report is the only file I wrote in the repository. It is not committed.

"Checked" means I read the code or ran it myself. "Assumed" means I did not.

## What I ran and read

- **The change, in full.** `MenuScreen` (Javadoc of `lines`), `Table` (new), the `GameFlow`, `MenuLook` and `TournamentMenu` diffs, and the four changed tests. `ADR 0128` and the `granssnitt.md` row.
- **The code around the change.** Every other path in `GameFlow` that hands `MenuScreen.lines` on:
  - `view` (`GameFlow.java:1661`);
  - `whole` (`:1741`);
  - `readable`, the "read on" paging (`:1759`);
  - `scrolled` (`:1847`), which turns the lines into rows;
  - `cards` (`:1709`).

  Also `MenuLook.row` (`:249`, how a `TEXT` row is drawn), `MenuLook.width` (`:171`) and `TextMetrics.advance`/`width` (`:167–213`).
- **Every reader of `MenuScreen` outside `client-core`'s main code** (grep for `MenuScreen` and `.lines()` in every module, `tools/` and the tests):
  - `client-gdx` and `desktop` main code: none, since `0125` they draw `InterfaceDrawing`.
  - `RenderProbe.java:2211`, `:2424–2425`: they look for "Turneringen är slut.", "\*\*·" and " p", none of which is in a table row.
  - `SmokeRun.java:134`: reads rows only.
  - `TextWalkTest`, `ScreenFit`, `ScreenWalkFitTest`, `ListsFitTest`.
- **Probes, run myself, in a copy of the tree.** The copy was `git archive HEAD` plus the changed and untracked files, in the scratchpad (`/private/tmp/claude-501/s/847755036103/scratchpad/r3`), so the main checkout's build was not touched. I wrote three throwaway tests there, ran them with `./gradlew :client-core:test --tests …`, and deleted them:
  1. A duel against a bot, then its results in both languages, at text sizes 1.0, 1.5 and 2.0, in 1280×720 and 1024×640. I read on with Down to the end. For each step I printed the lines, `ScreenFit.faults`, every `MenuRow` label with a tab, and every drawn text with a tab.
  2. The same for a running tournament of eight (two guests' slots plus six guests, as `TournamentGameTest` makes one), in Swedish. I also printed the drawn x of each cell of one row as the view reads on.
  3. `Table.width` of the tournament's and the ranking's heading with a row whose name is the longest a player can type ("8. " and 16 letters), in both languages, and `ScreenLayout.Menu.lineRoom()`/`rowTextRoom()` at each size and window.
- **`./gradlew :client-core:test`** on the same copy, after deleting the probes: BUILD SUCCESSFUL in 1 min 40 s. The whole `client-core` suite passes on the change.
- **Not run:** `quick`, `check` (the render tests), `kravGenerate`, `tools/hooks/test-hooks.sh`.

## State per module

| Module | What changed | Kind |
|---|---|---|
| `client-core` `api` | `MenuScreen.lines`' Javadoc: a line with tabs is a table row, a run of rows is one table, an empty first cell marks the heading. No signature changed. | `api` meaning, note `0128`, `granssnitt.md` row |
| `client-core` `internal` | New `Table` (encode, measure, split). `GameFlow.resultLines` composes the results through `Table.parts`. `GameFlow.whole` keeps a row whole. `TournamentMenu` composes the tournament's table and the ranking as rows. `MenuLook` draws a run of rows as columns, with the heading over a rule and a band on every other row. `headerParts`, `columnEnds` and `aligned` are removed. | Internal |
| `client-gdx`, `desktop`, others | None | — |

No module dependency changed, so `moduler.md` and `allowedModuleDependencies` need nothing. No `@Krav` test was renamed or added (the diff renames no test method), so `kravGenerate` would leave `matris.md` as it is (assumed; not run).

## Findings

One **Obstacle**, two **Defects**, five notes.

### R3-H1. A table that the menu scrolls as rows is drawn with its tabs (Obstacle)

- **What:** when the window has no room for a menu's rows, `GameFlow.scrolled` turns every line under the rows into a `TEXT` row:
  - `whole(text, room)` at `GameFlow.java:1852` now keeps a table row whole (`:1744`);
  - `:1860` makes it `new MenuRow(line, "", false).as(MenuRow.Kind.TEXT)`;
  - `MenuLook.row` draws such a row's label as one text (`MenuLook.java:258–260`).

  So the row reaches the sheet with its tabs in it. A tab is not in the font. `TextMetrics.advance` gives a missing letter the width of the mark drawn in its place (`TextMetrics.java:163–188`, and `LETTERS`' Javadoc at `:113–119`). By that Javadoc the painters draw a "letter missing" mark for each tab, and the cells are not in columns. I did not render it.
- **Seen (probe 2):** a running tournament at text size 2.0 in 1024×640 takes the `scrolled` path (4 rows, no lines). As I read on with Down, the drawn texts include:
  - `"\tspelade\tvunna\toavgjorda\tförlorade\tpoäng"` as one text ending at x = 654;
  - `"1. Gäst 1\t0\t0\t0\t0\t0"` … `"1. Gäst 8\t0\t0\t0\t0\t0"`, each one text.

  `ScreenFit.faults` reported nothing for any of these steps. At 1.0 and 1.5, and in 1280×720 at 2.0, the table goes through `readable` instead and no tab is drawn. The results of a duel never took the `scrolled` path in my probe (one row). A results screen with more rows, or the tournament's end (two rows), could also take it (assumed).
- **Why it is an obstacle:**
  - It is a regression on a screen a player reaches at a text size the settings offer. Before, the same line was text with spaces, wrapped by `whole` to the row's width, and readable.
  - The fit test reaches it and does not see it. `ScreenWalkFitTest.walkTheProfiles` looks at "a tournament's table" (`ScreenWalkFitTest.java:220–222`) at sizes 1.0, 1.5 and 2.0 in 1024×640, and reads through it. `ScreenFit` measures each text's box (`ScreenFit.java:65–91`), and a 4 px mark per tab keeps the box inside the window. So the claim in `0128` line 38, that the fit test "measures each cell as a text where it is drawn … and passes", is true but does not cover this path.
  - It also breaks the contract the change itself writes into the `api`: `0128` and `granssnitt.md` say a line with tabs is drawn in columns. Here the logic itself hands one on as a row label, which nothing documents (`MenuRow.Kind.TEXT`, `MenuRow.java:20–26`).
- **Fix (for the builder to choose):** either draw a run of `TEXT` rows that are table rows as a table in `MenuLook` (the same `Table.columns`), or have `scrolled` fit a table to `rowTextRoom` as `resultLines` does and draw it as columns. Do not turn the tabs back into spaces: that brings back the 1.5 px error that `0128` removes. Then add the path to `0128`.
- **Rule instead of a reminder:** in `ScreenFit.faults`, report any drawn text with a character not in `TextMetrics.LETTERS` (or `HEADING_LETTERS` for its face). The walk would then have failed here, and it would catch any later in-band marker that leaks. It is a few lines and needs no new rule in `archtest`.

### R3-B1. Reading on through a table moves its columns (Defect)

- **What:** `MenuLook.lines` (`MenuLook.java:772`) finds each run of rows among the lines it is given, and `table` sizes the columns from that run alone (`Table.columns(rows)`, `:813`). In the "read on" paging, `readable` gives it only the lines in view (`GameFlow.java:1768`). So when the heading scrolls out above, the columns are sized from the numbers alone and close up to the left. The band counter `under` also starts at the first row in view (`MenuLook.java:822`, `:832`), so the bands swap rows at each step.
- **Seen (probe 2, tournament, size 2.0, 1280×720):**
  - At step 5, with the heading in view, the row "1. Gäst 1" has its cells' right edges at 344, 458, 622, 776 and 892.
  - At step 6, with the heading just above the view, the same row has them at 258, 310, 362, 414 and 466.
  - The last column moves 426 px left between two presses of Down.

  At step 6 and later the rows have no heading at all. That part was so before too, but the columns stayed where they were.
- **Why it matters:** the change is meant to make the tables easier to read (`0128`, Context). On every screen that reads on through a table, which includes the results at 2.0 in both windows and at 1.5 in 1024×640 (probe 1), the columns jump as the player reads. Nothing in `0128` mentions it, and no test reads on through a table while measuring the cells' x.
- **Fix:** size a table's columns from the whole table, not from the part in view. One way is for `readable` to keep a table's rows together with its heading. Another is for the logic to pass the widths along. Count the bands from the table's heading, not from the view. A test like `ResultsTableTest.assertColumns` at a step after the heading has scrolled out would hold it.

### R3-B2. The tournament's table and the ranking are not fitted to the room, and are no longer wrapped (Defect)

- **What:** `GameFlow.whole`'s Javadoc says "a row of a table is kept whole: its table is made to fit when it is composed" (`GameFlow.java:1737–1739`). Only the results are composed to fit (`Table.parts`, `GameFlow.java:2566`). `TournamentMenu` adds the tournament's table and the ranking row by row with no measure against any room (`TournamentMenu.java:276–289`, `:332–341`). Before the change, a line too wide was wrapped by `whole`, badly lined up but inside the window. Now it is kept whole whatever its width.
- **Measured (probe 3), standard pixels:** with the longest name a player can type, the table is:

  | Table | sv | en |
  |---|---|---|
  | Tournament | 552 | 475 |
  | Ranking | 551 | 486 |

  The room under the rows (`lineRoom`), and in `scrolled` (`rowTextRoom`):

  | Size and window | `lineRoom` | `rowTextRoom` |
  |---|---|---|
  | 1.5 in 1024×640 | 587 | 551 |
  | 2.0 in 1280×720 | 544 | 508 |
  | 2.0 in 1024×640 | 416 | 380 |

  So at size 2.0 such a table is wider than its room in both windows. In 1024×640 it is about 1,100 px wide at that size, and would pass the window's right edge (computed, not drawn). The walk's tournament has Anna and Bo, short names, so it does not reach this. Whether an ordinary name of 12 to 14 letters also passes 416 I did not measure (assumed likely, since the headings and gaps alone take most of it).
- **Why it matters:** FX_R16.18 (status `pågår`, `manuell: docs/waves/W9/grindrapport.md`) asks that every screen's texts fit from 1024×640. Ranked profiles have names the player types. The new code makes a too-wide line worse than before: whole and off the edge, not wrapped.
- **Fix:** compose the tournament's table and the ranking through `Table.parts` (or a variant for tables with a fixed set of columns) with the room `GameFlow` already knows, as the results are. Then correct `whole`'s Javadoc and `0128`'s section "The logic splits a table that is too wide", which names only the results by implication. Add a long name to the walk's profiles (`TournamentGameTest.annaAndBo`, or a third profile in the walk) so that `ScreenWalkFitTest` reaches the case.

### R3-N1. Cells marked with a tab in a `List<String>` instead of a typed model (Note; the question asked)

- **Assessment:** it works within `client-core`'s design. Since `0125` the only module that draws a `MenuScreen` is `client-core` itself (`MenuLook`), and outside it nothing in main code reads `lines` (checked by grep). The `api` keeps its signatures, so the change is source- and binary-compatible, and `0128` and `granssnitt.md` state the new meaning. On those grounds I accept it as an addition in the sense `0125` used for `MenuRow.kind` and `groups`, for W9.
- **But the encoding is in-band and has no guard.** R3-H1 is the cost: the compiler could not find the one reader in `GameFlow` that still treats a line as plain text, and neither could the tests. Three more weaknesses:
  - **No escape.** A cell cannot hold a tab. Typed profile names are letters, digits and spaces (`GameFlow.java:1374–1406`). But `DataChecks.profiles` checks only that a name is not blank and has at most 16 characters (`format/.../internal/DataChecks.java:934–936`). A hand-edited `profiler.json`, or a name in the ranking's file, with a tab in it would make a false cell, or a false heading if it starts with one. I found no check on control characters in either.
  - **The heading is a convention.** It is marked by an empty first cell (`Table.heading`, `Table.java:493–495`), so a row whose name is empty is drawn as a heading. No name is empty today (checked for the three composers).
  - **The "two spaces or more" split is written twice.** `header.strip().split(" {2,}")` is at `GameFlow.java:2566` and `TournamentMenu.java:352`. A `Table.heading(String)` would hold it once.
- **A typed model, as an addition, would be:**
  - a record `MenuTable(int at, List<String> heading, List<List<String>> rows)`;
  - a list of them in `MenuScreen`, with the old constructors kept, as `0125` added `groups`.

  Then `whole`, `readable` and `scrolled` would each have to say what they do with a table, and R3-H1 and R3-B1 would have been compile-time or design-time questions. It costs a new component and the paging logic's handling. **Recommendation:** keep the tab encoding for W9 once R3-H1 is fixed and the `ScreenFit` rule from R3-H1 is in. Decide between it and a typed `MenuTable` before `MenuScreen` is frozen. `granssnitt.md` gives it no freeze status; when it is frozen is assumed, not checked. Record the choice in `0128`.

### R3-N2. `Table.width` and `Table.columns` agree; the band is not counted (Note; the question asked)

- **Checked: they agree exactly.**
  - `Table.width` sums `Table.columns` and `GAP` between columns (`Table.java:544–551`).
  - `MenuLook.table` puts each column's right edge at the running sum of `columns × s` and `GAP × s` (`MenuLook.java:813–818`). Its total width is `wide`, which is `Table.width × s`.
  - Each cell is right-aligned with `MenuLook.width`, which is `TextMetrics.width × size` (`MenuLook.java:171–173`). That is the same measure `columns` uses, at the same face, `BODY`.
  - The panels' check (`MenuLook.java:731`) and `GameFlow`'s split (`Table.parts`) both use `Table.width` in standard pixels against a room in standard pixels.

  `ResultsTableTest` holds the right edges to 0.5 px. In probe 2 every column's cells and heading share one right edge.
- **Not counted:** the band on every other row is drawn from `left − 6s` to `left + wide + 6s` (`MenuLook.java:832–838`). `Table.width` does not count it, and `ScreenFit` measures texts only. At today's margins it stays inside the window. Note it in `Table`'s Javadoc, or count it, if a table is ever set against an edge.

### R3-N3. The docs are complete in form, not in content (Note)

- **Present:**
  - `0128` exists and goes in the same commit (the hook will see it).
  - The `granssnitt.md` row for `GameSession`, `MenuScreen` and `MenuRow` states the new meaning, and that a line without a tab means what it meant.
  - `MenuScreen`'s Javadoc points to `0128`.
  - `moduler.md` is not affected.
  - `matris.md` is not affected (no `@Krav` test renamed).
- **Missing or not right:**
  - **`0128` describes only the composed screen.** It says nothing of what reading on does to a table (R3-B1), nor of the `scrolled` path (R3-H1). Its line 38 claims the fit test covers the change (R3-H1). Its section "The logic splits a table that is too wide" holds for the results only (R3-B2).
  - **`MenuRow.Kind.TEXT`'s Javadoc** (`MenuRow.java:20–26`) does not say whether a `TEXT` row's label may be a table row. After the fix it should say one way or the other.
  - **The older notes are not pointed forward.** `0070` line 373 and `0103`'s addendum of 2026-12-11 describe the spacing that `0128` removes, with no pointer to `0128`. A one-line addendum in each would keep the trail.
  - **The header texts keep dead padding.** Each header in `assets/text/sv.json` and `en.json` (`results.header` line 165, `ranking.header` 1455, `tournament.header` 1474) still begins with 20 to 26 spaces of "room for a player's name" (`0070`). The logic now strips it. It does no harm, but `0128` says "the texts are unchanged" without saying the padding no longer means anything.

### R3-N4. The reference images will be out of date until a `golden` commit (Note)

`0128` line 39 says the results and tournament reference images change. None is in this diff. By CLAUDE.md that is right: the new images go in their own `golden` commit after `bildgranskare`. Until then the render tests in `check` will fail, assumed from `0128` line 39 (I did not run `check`). `quick` does not run them. The order should be: this change, the `bildgranskare` round (`bilder-runda-5.md`, in progress), then the `golden` commit, before the gate's `check`.

### R3-N5. No test of `Table` on its own (Note)

`Table` is tested only through the game's screens:

- `ResultsTableTest`;
- the walk;
- the tests that read a row's text.

Two of its edges have no test of their own:

- `parts` always takes at least one column, even one wider than the room (`Table.java:569`);
- a row with fewer numbers than headings (`:594`).

A small `TableTest` in `clientcore.internal` would pin both. It would also pin the agreement in R3-N2 (`width(rows)` equals the last column's right edge from `columns`), so a later change to one side fails at once.

## Other checks (nothing found)

- **Raw tabs elsewhere.** Apart from R3-H1, every other path is safe:
  - `RenderProbe` and `SmokeRun` read no table row.
  - `TextWalkTest` only collects the marks in a line (`TextWalkTest.java:118–124`), and a mark is not split by the tabs. The suite passes, so `results.header`, `ranking.header` and `tournament.header` are still reached.
  - The panels path (`MenuLook.java:715`, `:731`) keeps rows whole and falls back to one list when a table is too wide.
  - `readable`'s "above"/"below" lines are not rows, so they end a table correctly.
- **Game logic in `client-gdx`/`desktop`.** None. They did not change.
- **Unused code.** `Table.CELL`, `GAP`, `isRow`, `heading`, `row`, `cells`, `columns`, `width` and `parts` all have callers in main code. `GameFlow.GAP` (`:76`) is still used by the key tester and the series line. No import is left unused in the files I read.
- **Javadoc.** `Table` is package-private and documented. `MenuScreen.lines`' Javadoc states the encoding.

## Verdict

**Not yet.** R3-H1 must be fixed before this change is committed: a table that the menu scrolls as rows is drawn with its tabs, at an offered text size in the smallest window, and the fit test passes over it. Fix R3-B1 and R3-B2 in the wave. With those three done, and the `ScreenFit` rule from R3-H1 in, the tab encoding is acceptable for W9 (R3-N1). The choice between it and a typed `MenuTable` should be made before `MenuScreen` is frozen.

## Re-review (same day, after the builder's fixes)

The tree is the same main checkout on `b139f6ae`, still uncommitted. The change is now:

- `git diff HEAD`: 17 files, +303 / −257, now also `assets/text/{sv,en}.json`, `MenuRow.java`, `ScreenFit.java`, `TournamentTest.java`, `0070`, `0103`, `granssnitt.md` and `matris.md`;
- the untracked files `Table.java`, `TableTest.java` and `0128`.

I read the whole new diff, `Table.java`, `TableTest.java` and the rewritten `0128`.

**What I ran.** I copied the tree again into the scratchpad (`git archive HEAD` plus every changed and untracked file, `/private/tmp/claude-501/s/847755036103/scratchpad/r4`; `diff -rq` against `client-core/src` showed no difference). There I ran:

- **A probe test,** deleted afterwards, at text size 2.0, with an 8-entrant tournament and a duel's results:
  - in 1024×640 and 1280×720;
  - and, new this time, at every window height from 640 to 900 in steps of 2 (results: steps of 4, at 1.5 and 2.0).

  For each, it read on with Down to the end. It recorded every drawn text, the right edge of the numbers, the largest x of any closed outline (the panels' frames), and `ScreenFit.faults`.
- **The full `./gradlew :client-core:test`:** BUILD SUCCESSFUL in 1 min 41 s. 129 classes, 769 tests, 0 failures, 0 errors, 0 skipped.
- **One plant, for R3-H1.** In the copy only, I made `MenuLook`'s list draw table rows among the rows as plain text (`MenuLook.java:350`, `&& row.label().isEmpty()` added). `ScreenWalkFitTest` then failed with "38 faults". The first was `sv 2.0 1024x640 a mission's results: read on: "…skott\ttäffar…" has a letter its font lacks: U+0009`, as the builder reported. I reverted the plant; the copy's `MenuLook.java` is identical to the checkout's again.
- **Not run:** `quick`, `check`, `kravGenerate`, and the builder's other plants (I took those from `0128`'s Consequences, unchecked).

### The round's findings now

| Finding | Now | Evidence |
|---|---|---|
| **R3-H1**, tabs drawn in scrolled rows | **Fixed.** `MenuLook.list` collects the `TEXT` rows that are table rows and draws each run as a table at those rows' tops (`MenuLook.java:340–374`, `inRows` at `:387`). In the probe, a tournament at 2.0 in 1024×640, read through all 28 steps of the `scrolled` path, drew no text with a tab. `ScreenFit.addMissing` (`ScreenFit.java:184–197`, called for menus at `:84` and displays at `:257`) catches the old fault (plant above). | Probe; plant; read |
| **R3-B1**, columns move as the view reads on | **Fixed for views of two or more lines**, but see R3R-H1. The heading is padded to set every column (`Table.padded`, `Table.java:202`). `Table.inView` (`:85`) and `GameFlow.scrolled` (`GameFlow.java:1874–1883`) put the heading in place of a first row inside a table. The bands are gone. In the probe the number columns kept one right edge (792 at 2.0 in 1024×640) at every step of the first part. | Probe; read |
| **R3-B2**, tables not fitted | **Fixed.** All three tables go through `Table.parts` in `rowTextRoom()` (`GameFlow.java:1994`, `:2076`, `:2087–2089`). Names are cut with `TextMetrics.fit` to `room − GAP − widest − 2 spaces` (`Table.java:177`). By the padding rule (each padded cell overshoots by less than one space) that bounds a part of one column by the room. `TableTest.theTournamentsTableIsSplitAndItsNamesCutToFitTheRoom` holds it. The scrolled table starts at `panelLeft + 20s` = `left + 6s` (`ScreenLayout.java:158–178`), where a `TEXT` row's text starts too, and `rowTextRoom` is `lineRoom − 36`, so it stays inside the window. | Read; arithmetic; test passes |
| **R3-N1**, tab encoding | **Recorded as open** in `0128` (Consequences, last but one). `Table.row` turns a tab in a cell into a space (`Table.java:104–111`). `Table.headings` holds the split once. `Table.heading` now means "first cell blank", and a name cannot be blank: `StandingsChecks.named` (`format/.../StandingsChecks.java:50`) and the "N. " prefix. `TextMetrics.fit` never returns a blank text. | Read |
| **R3-N2**, width agrees with drawing | **Still agrees.** The padding is in the heading's text, so `Table.width` and `columns` include it. The band is gone, so nothing is drawn outside `Table.width`. | Read |
| **R3-N3**, docs | **Done, one sentence wrong** (R3R-H1): `0128` line 35, "the row it hides was in view one step before". `MenuRow.Kind.TEXT` is documented (`MenuRow.java:25–29`). `0070` and `0103` point forward. The headers' leading spaces are gone. `granssnitt.md` and `matris.md` are updated. | Read |
| **R3-N4**, reference images | **Stands, unchanged.** A `golden` commit is still needed after the image review. | — |
| **R3-N5**, no `Table` test | **Done.** `TableTest`, 7 tests. | Read; suite passes |

### Your two questions

- **Does the count of lines above stay right when the heading takes the first row's place? Yes, in number.**
  - In `readable`, the marker says `first` (`GameFlow.java:1767`). The lines not in view before the last shown one are lines `0 … first−1` less the heading (shown) plus line `first` (hidden): `first` lines again.
  - In the probe's scrolled tournament the sums hold at every step: above + shown + below = 29. For example (8) + 2 + (19) at step 9, and (27) + 2 + (0) at the last step.
  - Each press still moves one line, which is what `ScreenWalkFitTest.readThrough` counts.
  - The marker's word "above" is loose for the one hidden row, which follows the heading. I accept that.
  - **But with a view of one line the count is right and the content is gone:** see R3R-H1.
- **Does anything else read a `TEXT` row's `MenuRow.label`? No, apart from one width (R3R-B1).** In main code (grep for `label()` in `clientcore`), these touch a `TEXT` row's label:
  - `MenuLook.row` (`:258–260`) draws it, now only for a label that is not a table row;
  - `MenuLook.list` (`:350–351`) gathers it into a table;
  - `GameFlow.scrolled` (`:1878`) finds the heading;
  - `MenuLook.cards` (`:577–580`) measures `TEXT` rows, but `cards` returns null for any menu with a `TEXT` row (`:456–460`), so a scrolled menu never reaches it;
  - `MenuLook.list` (`:324–326`) measures the panel's width (R3R-B1).

  The editor's `label()` callers (`MissionRows`, `PropertyRows`, `ShipTool`) read their own rows, which are never `TEXT` rows from `scrolled`. In tests, `TextWalkTest.menu` only collects marks from it (`TextWalkTest.java:135–137`), and `ScreenFit.count` matches the above/below markers. Outside `client-core` nothing reads it: `SmokeRun.java:134` reads the selected row, which is never a `TEXT` row.

### R3R-H1. With one line in view, a table's rows are never shown (Obstacle)

- **What:** `Table.inView` replaces the first line in view with its table's heading whenever that line is a row inside the table (`Table.java:85–92`). When the view is one line long, that line is the only one, so every row of the table is replaced by its heading, at every step. `readable` makes a one-line view whenever the room under the rows is 3 lines, or 4 with the setup's message kept (`GameFlow.java:1762`: `shown = room − 2 − (keep ? 1 : 0)`). `readable` runs for any `room ≥ LEAST_READ` = 3. `scrolled` has the same rule (`:1866`, `Math.max(1, …)`, `:1879–1883`). I did not find a height ≥ 640 where `scrolled` shows one row; `readable` does.
- **Seen (probe):** the 8-entrant tournament at size 2.0, in 1024×680 and in 1280×680, takes `readable` with one line in view. Read through with Down:
  - 1024×680: 27 steps, the marker counting down from (24 below) to 0;
  - 1280×680: 15 steps, from (13 below) to 0.

  Each step's single line was the heading (`spelade … förlorade`, then the second part's `poäng`), or a blank, rule or "Match 1 av 28" line. **No guest's name and no number was drawn at any step.** `ScreenFit.faults` was empty at every step. The counts add up, so `readThrough` would pass too. But the walk does not see it anyway: it uses only 1280×720 and 1024×640 (`ScreenWalkFitTest.java:25`), where the view is two lines or more.
- **Why it is an obstacle:**
  - A screen of the game becomes unreadable: the tournament's standings at the largest text size in a window 680 px tall.
  - It breaks the rule this whole mechanism serves: "nothing is left out where the player cannot reach it" (`0103`, addendum 2026-12-11, quoted in `GameFlow.view`'s Javadoc at `:1655–1660`).
  - Before this round the rows were shown, so it is a regression of the B1 fix. Its sentence in `0128` (line 35, "the row it hides was in view one step before") is false exactly here.
  - The results never took a one-line view at any height I tried (1024 wide, 640–900, at 1.5 and 2.0). A results screen with more rows (a series, a mission) could (assumed).
- **Fix:** replace the first line with the heading only when the view has room for the heading and at least one more line (`end − first ≥ 2`). Then add the condition to `0128` line 35. The same applies in `scrolled` (`shown ≥ 2`).
- **Rule instead of a reminder:** in `ScreenWalkFitTest.readThrough`, collect every text drawn while reading through. Then assert that every row name of every table in the menu's full lines was drawn at least once. Also walk one window of an in-between height (for example 1024×680), not only the two corners. Either alone would have found this; `TableTest.readOnInsideATableItsHeadingTakesTheFirstPlaceInView` tests only four-line views.

### R3R-B1. A table among the scrolled rows runs past its panel's frame (Defect)

- **What:** the list's panel is as wide as its widest row. For a `TEXT` row it takes `width(BODY, row.label()) + 24s` (`MenuLook.java:320–332`). A table row's label is its cells end to end, with each tab counted as one missing-letter mark (4 px, `TextMetrics.java:58`), not as the 18 px `GAP` the table is drawn with. So for a table of n columns, the panel is about `(14·(n−1) − 18)·s` narrower than the table, plus the right edge's rounding. The `inRows` fix (R3-H1) draws the table in columns over a panel measured as text.
- **Seen (probe):** the tournament at 2.0 in 1024×640, scrolled, at steps 9 to 16:
  - the numbers' right edge is at x = 792;
  - the largest x of any closed outline on the screen (the panel's frame, and the key help's) is 716.

  The table's last column stands 76 px outside its panel. At steps 0–2 the frame was at 874 only because a wider heading-face row was in view. `ScreenFit` measures texts against the window, not against their panel, so it is silent. `TableTest.aTableAmongTheRowsOfAMenuTooLongForTheWindowIsDrawnInColumns` has a "Till menyn" row in the heading face, which keeps the panel wide, so it does not show this.
- **Why it matters:** FX_R16.16 (the menus in the game's style, with the same spacing on every screen). A table spilling out of its frame is the kind of fault `0128` is meant to remove. It appears exactly on the screens H1's fix was for.
- **Fix:** measure a `TEXT` row that is a table row by `Table.width` of its run, not by `TextMetrics.width` of its label, in `MenuLook.java:324–326`. A check in `ScreenFit` that each list's text stands inside the list's panel would hold it, if the panel's rectangle can be read from the drawing; the frame is a closed `Polyline`.

### R3R-N1. A tournament test is tagged with the ranking's requirement (Note)

`TableTest.theTournamentsTableIsSplitAndItsNamesCutToFitTheRoom` is tagged `@Krav({"FX_R13.11", "FX_R16.18"})` (`TableTest.java:152`):

- FX_R13.11 is "En lokal ranglista mellan profiler ska bestå mellan spelomgångar och uppdateras efter varje match" (status `klar`).
- The test builds a tournament (`TournamentMenu.tableLines`) and measures its width. It shows nothing of the ranking: neither that it lasts nor that it is updated. FX_R13.07, the tournament, would be the match if any.

CLAUDE.md: "Märk bara ett test med krav som det visar en del av". `matris.md` now lists the test under FX_R13.11. This is for `kravrevisor` to confirm; it does not affect the architecture.

### R3R-N2. A cut name is a fault to `ScreenFit` (Note)

`0128` now cuts a name too long beside one column with "..." (`Table.java:177–181`). `ScreenFit` reports any text cut with `TextMetrics.CUT` as a fault, and the walk holds the game's own texts to no cut (`ScreenFit.shortened`, `ScreenFit.java:126`, called at `:83`). The walk's profiles have short names, so the two do not meet today.

The cut is defensible: a name the player typed, as on the displays, where `ListsFitTest` allows it by design. But the exemption lives only in `0128`'s text. If the walk ever adds a long profile name to reach R3R-H1's rule, `ScreenFit` will flag the cut. Say in `ScreenFit` or `0128` which cuts are allowed.

### Re-review verdict

**Not yet.** One new obstacle, R3R-H1: with a one-line view the tournament's rows are never shown. It is a regression of the B1 fix, in a window 680 px tall at the largest text size. The fix is one condition in `Table.inView` and one in `GameFlow.scrolled`, plus a line in `0128`. Fix R3R-B1 (the panel's width) in the wave.

R3-H1, R3-B1 (for views of two lines or more), R3-B2, R3-N2, R3-N3 and R3-N5 are done, and checked. R3-N1 is recorded as open before the freeze, as asked. R3-N4 waits for the `golden` commit. The rest of the change has no architectural objection:

- the `api` change is documented in `0128`, `granssnitt.md`, `MenuScreen` and `MenuRow`, all in the same uncommitted change;
- no module dependency changed;
- `ScreenFit`'s new rule is the machine check I asked for.

## Second re-review (same day)

**What I ran.** The same main checkout on `b139f6ae`, still uncommitted, with `ScreenWalkFitTest.java` now changed too. I copied it to the scratchpad again (`/private/tmp/claude-501/s/847755036103/scratchpad/r5`; `diff -rq` against `client-core/src` showed no difference). There I:

- read the new `Table.inView`, `GameFlow.readable`/`scrolled`, `MenuLook.list`/`tableWidth`, the `ScreenWalkFitTest` diff and ADR `0128`;
- ran a probe (deleted afterwards): the 8-entrant tournament at 2.0, read through with Down in five windows, recording every drawn text and how far each number's right edge stands from the furthest panel frame;
- ran the full `./gradlew :client-core:test`: BUILD SUCCESSFUL in 1 min 40 s, 771 tests, 0 failures, 0 errors, 0 skipped;
- re-planted the old rule (`view.size() >= 1` in `Table.inView`, `Table.java:105`). Three tests failed: `TableTest.withRoomForOneLineEveryRowOfATableIsShownInItsTurn`, `ScreenWalkFitTest.aTournamentsTableIsReadThroughRowByRowWhereTheWindowHasRoomForOneLine`, and the main walk with "5 faults", the first `sv 2.0 1024x640 Flykten's results: read on: a press showed nothing new`, as reported. I reverted the plant, and the file matches the checkout again.

| Finding | Now | Evidence |
|---|---|---|
| **R3R-H1**, one-line view hides the rows | **Fixed.** `Table.inView(things, texts, first, end)` replaces the first line only when `view.size() >= 2` (`Table.java:102–108`). `readable` (`GameFlow.java:1769`) and `scrolled` (its `Table.inView(all, labels, first, end)`) both call it, so the rule is in one place. In the probe all eight guests' rows were drawn while reading through in 1024×640 (28 presses), 1024×680 (26), 1280×680 (14), 1024×700 (24) and 1280×720 (13). `ScreenFit` found no fault. The walk now catches the fault in its own windows: the "a press showed nothing new" check, and the new 680-px test that asks for Anna's and Bo's rows. | Probe; plant; read |
| **R3R-B1**, table past its panel | **Fixed.** `MenuLook.list` measures a run of table rows by `Table.width × s + 24s` (`MenuLook.java:320–336`, `tableWidth` at `:396–398`). The table is drawn from `left + 6s`, so it ends 18s inside the frame. Probe at 1024×640 (scrolled, the table in the panel): the numbers' right edge is at most −36 px from the furthest frame (before: +76). In the other four windows the table is drawn under the rows, outside any panel, so that comparison does not apply there. | Probe; read; `TableTest` passes |
| **R3R-N1**, tag | **Fixed.** `theTournamentsTableIsSplitAndItsNamesCutToFitTheRoom` is tagged `FX_R16.18` only (`TableTest.java:182`). `matris.md` no longer lists a `TableTest` under FX_R13.11. | Read |
| **R3R-N2**, cut name | **Recorded** in `0128` (Consequences, "A cut name"). | Read |

`0128` lines 35–36 now state the two-line condition and why. Line 61 records the panel width.

### R3R2-N1. In a one-line view the row stands in its own columns (Note)

- **What:** with one line in view, a table row is shown without its heading. `MenuLook.table` sizes the columns from that one row (`Table.columns`), so its numbers stand closer together than when the heading is in view.
- **Why it is only a note:**
  - with a single line on screen there is no other row or heading to line up with;
  - the row's cells are still in order and readable;
  - every row now comes into view.
- **If wanted:** carry the heading's widths to the look. Not needed for the gate.

### Second re-review verdict

**No Obstacle and no Defect left** from round 3 or its re-review.

- R3-H1, R3-B1, R3-B2, R3R-H1 and R3R-B1 are fixed and checked.
- R3-N2, R3-N3, R3-N5, R3R-N1 and R3R-N2 are done.
- **Still open, by design:**
  - R3-N1: tab encoding versus a typed `MenuTable`, before `MenuScreen` is frozen, recorded in `0128`.
  - R3-N4: the `golden` commit after the image review.
  - The note above.

From the architecture's side the change can be committed. The `api` change, `0128`, `granssnitt.md` and `matris.md` must go in the same commit.
