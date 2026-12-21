# 0128 The tables of a menu in columns

**Status:** in force. 2026-12-20, wave W9, before its gate. Written in English at the customer's request. It changes the meaning of `MenuScreen.lines` in `clientcore.api`, an addition: a line without a tab means what it meant. It builds the part of the plan's step 3 that `0125` left: "the table of the results and of the tournament is still text lined up with spaces".

## Context

On 2026-12-20 the customer said the menus are not thought through and not pretty: "bara en textlista". The plan answers that for the tables of the results, the tournament and the ranking with real columns in place of spaces.

Until now each of those tables was text. The logic set each number after as many spaces as brought its right edge nearest to the right edge of its column's heading, by the font's widths (`GameFlow.columnEnds`, `TournamentMenu.aligned`, `0103`). A space is 3 px wide at the standard size, so a number stood up to 1.5 px off its heading. The header and the rows were drawn as plain body lines, one text each, with nothing to set the heading apart.

## Decision

### A row of a table is a line of cells

`MenuScreen.lines` keeps its type. A line whose cells are parted by a tab (`\t`) is a row of a table, and rows one after another are one table. A row whose first cell is blank is the table's heading: its first cell stands over the rows' names. A name is never blank: the profiles' and the ranking's files hold none (`StandingsChecks`). A tab inside a cell, as a name in a file edited by hand may hold, is made a space (`Table.row`). The logic composes the results, the tournament's table and the ranking so (`clientcore.internal.Table`). Each language's header still names its columns two spaces or more apart, and the logic parts it there (`Table.headings`). The spaces that stood before the first heading, room for the names, mean nothing now and are gone from both languages' texts.

A table's text rows are also a `MenuRow` of the kind `TEXT` when the window has no room for the menu's rows and its lines follow them in one scrolled list (`GameFlow.scrolled`, `0103`). `MenuRow.Kind.TEXT` says so.

### The menu's look draws the columns

`MenuLook` draws a table in columns, in the body's face at the standard size of a line, so that the logic's count of lines holds:

- The first column, the names, is set from the left.
- Each other column is as wide as its widest cell, its heading included. Its cells are set against its right edge, so a number stands exactly under the right edge of its heading.
- The columns stand 18 px apart at the standard size (`Table.GAP`).
- The heading is in `SOLID`, the frame's colour, over a faint rule as wide as the table.

It does so in the lines under the rows, in the lines under the first panel where the menu is shown in panels side by side, and among the rows where a menu too long for the window scrolls its lines as rows. Where the menu is shown in panels, a table wider than the line's room under the first panel sends the menu back to one list, as a line too wide for it does.

### The heading sets the columns, and stays in view

A table read on through, or scrolled among the rows, shows only some of its rows. If the columns were measured from the rows in view, they would move at every step. So:

- **The heading alone sets the columns.** `Table.parts` pads each cell of a table's heading with spaces before it until it is at least as wide as its column, and the heading's blank first cell until it is as wide as the widest name. The padding cannot be seen: a heading's cell is set against its column's right edge, and a blank cell is not drawn.
- **The heading stays on top.** Where the first line in view is a row inside a table and at least two lines are in view, its table's heading takes its place (`Table.inView`, for the lines read on through and, through the same method, for the rows of `GameFlow.scrolled`). The row it hides was in view one step before, and the count of lines above stays right: the heading is one of them and is shown, the hidden row is not.
- **With room for one line, the line itself is shown.** Otherwise the heading would take the only place at every step and no row would ever be seen. The architecture review's re-review of round 3 found this (R3R-H1): the tournament at the largest text size in a window 680 px high, read through, never drew a name.

A first version laid every other row on a faint band. In a table read on through, the bands changed rows at every step, so they are gone.

### The logic fits every table to the window

All three tables go through `Table.parts`, in the room of a line among the rows (`ScreenLayout.Menu.rowTextRoom`), which is the narrower of the two places a table may be shown:

- A table wider than the room is split into tables of the columns that fit, one under the other, each with the names, as the results were before (`0103`, addendum 2026-12-11).
- A name too long to stand beside even one column is cut with "..." (`TextMetrics.fit`). A name is at most 16 characters; at the largest text size in the smallest window, a name of wide letters may not fit beside a column.
- `Table.width` measures a table as the look draws it, so the two agree.
- The wrapping of lines (`GameFlow.whole`) keeps a row of a table whole.

## Consequences

- `GameFlow.headerParts`, `GameFlow.columnEnds` and `TournamentMenu.aligned` are gone.
- `ResultsTableTest.assertColumns` now measures the drawn menu: nine numbers on a player's row, each with its right edge within half a pixel of its heading's. Before, the test measured the line's text to within a space. With the numbers set left in their columns, a planted fault, the test fails: "column 1: 0 ends at 134.0, its heading skott at 158.0".
- `TableTest` holds the rest, and each test failed on its planted fault:
  - a table too wide is split into parts that fit, each heading setting its columns alone (fails with the heading unpadded);
  - a name too long is cut so that every part fits;
  - read on inside a table, its heading takes the first place in view, and a row's columns stand still at every step (both fail without the heading in view);
  - a table among the rows of a scrolled menu is drawn in columns, with no tab drawn (fails with those rows drawn as text);
  - the tournament's table is split and its names cut to fit the room (fails with the tournament unfitted).
- **The fit test names a letter the font lacks.** `ScreenFit` now reports any drawn character not in its face's letters (`TextMetrics.letters`), in the menus and the displays. A tab drawn as text is shown as the mark for a missing letter and fits the window, so the fit test did not see it. With the scrolled rows drawn as text, a planted fault, `ScreenWalkFitTest` reports 38 faults, the first: `sv 2.0 1024x640 a mission's results: read on: "…skott	träffar…" has a letter its font lacks: U+0009`.
- **A press that reads on shows something new.** `ScreenWalkFitTest`'s read-through now also names a press after which the menu shows the same texts, in the same places and colours, as before it (the lines that count what stands above and below left out). With the heading taking the only place in view, a planted fault, it reports 5 faults in the walk's own windows, the first in Flykten's results at 1024 × 640, and a new test fails: `aTournamentsTableIsReadThroughRowByRowWhereTheWindowHasRoomForOneLine` reads the tournament through at the largest text size in 1024 × 680 and 1280 × 680, and asks that each entrant's row is drawn. `TableTest.withRoomForOneLineEveryRowOfATableIsShownInItsTurn` fails too.
- **The rows' panel is as wide as a table among them is drawn.** The list's panel measured a table row as plain text, each tab as a 4 px mark, so a scrolled table stood up to 76 px past the panel's frame (R3R-B1). Now a run of table rows is measured by `Table.width`. With the old measure, a planted fault, `TableTest.aTableAmongTheRowsOfAMenuTooLongForTheWindowIsDrawnInColumns` fails: "krascher ends at 440.0, the frame at 433.0".
- **A cut name.** `ScreenFit` names a text cut with "..." as a fault. The walk has no name long enough to be cut. A name cut on purpose is held by `TableTest`, as the lists' cut names are held by `ListsFitTest`.
- The tests that read a row's text look for cells parted by tabs.
- The fit test (`ScreenWalkFitTest`, FX_R16.18) measures each cell as a text where it is drawn, in both languages and at every text size, and passes.
- The reference images that show a table change: the results and the tournament.
- The editor's and the lab's panels have no tables and are unchanged.
- **Open, for before `MenuScreen` is frozen:** the tab is a marker in the text, with no type to guard it. The architecture review's round 3 (`docs/waves/W9/arkitektur-runda-3.md`, R3-N1) accepts it for W9 with the fit test's rule above, and asks for a choice between it and a typed table in `MenuScreen` before the interface is frozen.
- Pictures of a level or a ship beside the setup are still not built. That is the rest of the plan's step 3.
