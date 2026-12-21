# The playtests and the new look: proposed edits to W9's and W9b's protocols

**Carried into both protocols and the gate report's descriptive text on 2026-12-20**, but A15 is settled by the builder's check, not as proposed: in 1024 × 640 at 100 % the settings are still one scrolled list (a probe on `main` at `54062671`: panels only at 1280 × 720 and 100 %), so W9:253's question stays, with a note that the settings stand in six panels only in the large window at 100 %.

By the playtest leader (`spelprovsledare`), 2026-12-20. **A proposal. Nothing here is approved, and nothing here changes a gate.** The protocols `docs/waves/W9/spelprov.md` and `docs/waves/W9b/spelprov.md` are not edited. The builder decides what to carry into them. Where this note says "W9:123" it means line 123 of W9's protocol; "W9b:123" means line 123 of W9b's.

**Why.** Both protocols were read against `76fffde8` and older builds. On 2026-12-20 the customer chose Audiowide and the cockpit look (`docs/adr/0123`), and the builder built it (`0124`–`0129`). The build is now `main` at `54062671`. The keys and the menu routes are unchanged. What the customer sees has changed: words in capitals, panels, dials, a round radar, a map legend, tables in columns and a picture in the setup.

**How.** I read the code, the texts and the reference images. I did not start the game, run Gradle or run a test. A route ("Down four times") is worked out from the code's lists, as in the protocols, not pressed. Section 5 lists what was read.

**What the customer is asked in this note** stays in the protocols' form: short steps, a box to fill in, and questions on the protocols' scale (1 must change before the game is handed over … 5 as I wished).

---

## 1. What the customer sees now, in one paragraph

Proposed as a new paragraph under "The screen text is in Swedish" (W9:71 and W9b:69):

> **Since 2026-12-20 the menus, the display, the radar and the map look new** (the cockpit look, `docs/adr/0123`). Keys and routes are as before. What differs on screen:
> - **Titles and row names are in CAPITALS** in the font Audiowide. `Spela` reads `SPELA`, `Spelare 2` reads `SPELARE 2`. A row's value is written as before: `människa`, `bot Bruno, medel`, `jagare, efterbrännare`. Long texts are in Titillium Web, as before.
> - **The chosen row is a yellow band** with a dot. A value you can change with Left and Right stands between two small yellow arrows.
> - **The help at the bottom is drawn as keys**: `UPP/NED` in a frame, then `välj rad`, and so on.
> - **The setup** has a panel `MATCH` (`LÄGE`, `BANA`, `REGLER` …) and a card for each player (`SPELARE 1` with `LIV`, `SKEPP`, `BOMBER`). A seat set to `ingen` is a card of one line. **`STARTA` is a button at the bottom left.** Down still goes row by row as before; past the last card it reaches `STARTA`. Up once from `LÄGE` also reaches it. A picture of the level, or of the ship while a `SKEPP` row is chosen, stands under the cards.
> - **The settings** are in six panels: `LJUD`, `BILD`, `KAMERA`, `LÄSBARHET OCH SPRÅK`, `SPEL`, `STYRNING`. All 28 rows show at once in the 1280 × 720 window. `TILLBAKA` is a button at the bottom left. Down still goes in the old order, so it jumps between panels.
> - **The display** in a match is a panel per player: the name and `FART` at the top, two dials (hull and shield, energy and fuel), the weapon and the equipment beside them, then the other lines as text.
> - **The radar** is a round screen with a turning sweep. **The map** (hold N, or Tab for player 2) has a frame and a legend at the bottom.
> - **The results, the tournament and the ranking** are tables in columns.

---

## 2. Steps that no longer match the game

**Severity**, as in the role: **Hinder** (the gate may not pass), **Brist** (must be fixed before the customer plays), **Notering**.

### 2.1 W9's protocol

| No. | Where | It says now | What the game does at `54062671` | Proposed text | Shown by | Severity |
|---|---|---|---|---|---|---|
| A1 | W9:7–9 | Every word on screen holds at `76fffde8` | The look changed after that. Words are in capitals; the help, settings and setup are drawn differently; the display is dials | Add a paragraph: "Checked again on 2026-12-20 against `54062671`, after the new look (`0123`–`0129`). Routes, keys and counts hold. What is drawn changed; see the paragraph under 'The screen text is in Swedish' and part 6 B." | `git log 76fffde8..54062671` (12 commits, `bb7cf5ad` to `54062671`) | Brist |
| A2 | W9:19 | "Titillium Web stays" (settled by `0107`) | `0123` replaces `0107`'s answer 2. Headings, rows and the display are in Audiowide; long texts in Titillium Web | "…the five menu and text requirements are yours; **the headings are in Audiowide and the long texts in Titillium Web (`0123`, replacing `0107`'s answer 2)**; the ghost…" | `docs/adr/0123` "The answer"; `0124` | Brist |
| A3 | W9:71–85, table "On screen" | Words as written: `Spela`, `Läge`, `Spelare 2` … | Row labels and titles are drawn in capitals; values are not | Add the paragraph of section 1 above the table. The table itself can stay: the words are the same | `MenuLook.java:183–185` (`caps`), `:285` (label), `:303–311` (value as written); `game-menu.png`, `game-setup.png` | Notering |
| A4 | W9:79 | `Ljud: allt` … are "the first rows of `Inställningar`" | Still the first four rows, now in the panel `LJUD`, drawn `LJUD: ALLT` … | "…the four volumes, in the panel `LJUD` at the top left of `Inställningar`" | `SettingsEditor.java:66–72, 120–122`; `sv.json:174, 180–183` | Notering |
| A5 | W9:80 | `Textstorlek` … `Bakgrundsnät` are "settings rows 15–21, in that order" | Still rows 15–21 by Down. On screen they are in two panels: `Textstorlek`, `Färgseende`, `Färre blixtar` in `LÄSBARHET OCH SPRÅK`; `Gas`, `Förmåga`, `Skugga i lopp`, `Bakgrundsnät` in `SPEL` | "…settings rows 15–21 by Down. On screen the first three are in the panel `LÄSBARHET OCH SPRÅK`, the last four in `SPEL`" | `SettingsEditor.java:120–122` (`GROUP_OF`) | Notering |
| A6 | W9:81 | `Språk` is "near the bottom, just above `Tillbaka`" | It is the last row of the panel `LÄSBARHET OCH SPRÅK`, under `Färre blixtar`. By Down it is still just before `TILLBAKA`, which is a button at the bottom left. Down from `Färre blixtar` goes to `Gas`, not to `Språk` | "`Språk`: `svenska` | the language, last in the panel `LÄSBARHET OCH SPRÅK`. Up once from `TILLBAKA` (the button at the bottom left) reaches it" | `SettingsEditor.java:101–103, 120–122`; `MenuList.java:31–43` (Up and Down by the list's order, round the end) | Notering |
| A7 | W9:82 | `Upp/ned: välj rad  ·  Enter: välj`, "the new form of the help line" | Same words, drawn as keys: `UPP/NED` in a frame, `välj rad`, `ENTER` in a frame, `välj` | "the help at the bottom, drawn as keys in frames: `UPP/NED` välj rad, `ENTER` välj" | `MenuLook.java:210–257`; `sv.json:11`; `game-menu.png` | Notering |
| A8 | W9:83 | `(3 rader nedanför)` shows when there is more | In the 1280 × 720 window the setup and the settings now show every row, in panels. The counting lines appear only where a menu is shown as one list: a larger text size or the small window | "…in the small window or at a larger text size, more lines below or above…" | `0125`, "Panels side by side … a list everywhere else"; `MenuLookTest.theSettingsStandInGroupsEachWithItsName` (28 rows at once) | Notering |
| A9 | W9:98 (1.5) | Check `Ljud: allt` 80 %, `Ljud: musik` 60 %, `Färgseende`, `Färre blixtar`, `Bakgrundsnät` | Same rows and values, in three panels | Add: "(`LJUD` top left; `Färgseende` and `Färre blixtar` in `LÄSBARHET OCH SPRÅK`; `Bakgrundsnät` in `SPEL`)" | as A4–A5 | Notering |
| A10 | W9:133 (2 A) | "On `Spelare 2` press Right … `Starta`." | `SPELARE 2` heads the second player's card. `STARTA` is the button at the bottom left | "On `SPELARE 2` (the top row of the second card) press Right… Then `STARTA`, the button at the bottom left: Down past the last card, or Up once from `LÄGE`." | `DuelSetup.java:967–975, 1004–1013`; `MenuList.java:37–43`; `game-setup.png` | Notering |
| A11 | W9:247, 249 (6, 6.1) | The font is Titillium Web; the sample sheets are `font-samples/fonts-plain.png` and `fonts-glow.png`. "Does Titillium Web read well at this size?" | Two faces: Audiowide for titles, rows, the display's names and numbers; Titillium Web for long texts, the help's words and the texts beside the dials. The old sheets show Titillium only. Audiowide's sample is number 5 in `docs/waves/W9/utseende-2/typsnitt.png` | Replace 6.1 by part 6 B step 8 (section 3) | `0123`, `0124`; `MenuLook.java:18–22` (class comment); `HudLook` addendum in `0126` | **Brist**: the question asks about one font when two are drawn |
| A12 | W9:250 (6.2) | "A display's backdrop fades while a ship is under it" | There is no separate backdrop: each display is its own panel, and the panel fades | "A display's panel fades while a ship is under it" | `0126` "`Backdrops.under` is gone"; `bilder-runda-4.md` N5 | Notering |
| A13 | W9:251 (6.3) | The editor's panel "in B's colours but keeps VisUI's grey shapes" | Unchanged, and it keeps Titillium only (`0124`: "The editor's panel keeps the body's font"). Next to the cockpit menus the difference is larger than when the question was written | Keep the question, add: "The menus now have rounded panels and capitals in Audiowide; the editor has neither." | `0124` "The painters"; `0125`, `0129` "The editor's and the lab's panels are unchanged" | Notering |
| A14 | W9:252 (6.4) | "Read the help lines at the bottom (`Upp/ned: välj rad  ·  Enter: välj`)" | Drawn as keys (A7). In English: `UP/DOWN` choose, `ENTER` select. The settings' panel `Spel` is `PLAY` in English, the same word as the main menu's `PLAY` | Add: "In English the settings' group `PLAY` has the same name as the main menu's `PLAY`: clear enough?" | `en.json:5, 11, 178` | Notering |
| A15 | W9:253 (6.5) | "The settings have 28 rows. In this window [1024 × 640] they scroll by one even at 100 %" | **Probably no longer true.** By my reading, at 1024 × 640 and 100 % three columns of 307 px fit (`MenuLook.columnWidth`, 300 px least), and the six panels' heights fit the window, so the settings are drawn in panels without scrolling. *Assumed, not run.* The setup at 1024 × 640 is still a list (`SetupPreviewTest.wherePanelsDoNotFitSideBySide…`), so "The rows scroll" at 200 % and "the description beside the rows" at 100 % still hold by reading | The builder should check the settings at 1024 × 640 and 100 %. If they are in panels: strike "The settings have 28 rows … acceptable?" and ask instead "In the small window, do the settings' panels read well?" | `MenuLook.java:138–148, 482–557`; `SettingsEditor.java:120–122` | Brist (a question about a behaviour that may be gone) |
| A16 | W9:253 (6.5) | "the results' table is split into two or three tables" | Still split (`0128`), now in columns with a blue heading that **stays on top while you read on** | Add: "Each part has its heading in blue over a line. While you read on with Down, the heading stays at the top." | `0128` "The heading stays on top"; `Table.inView` | Notering |
| A17 | W9:254 (6.6) | The credits name "the font's OFL" | They name both fonts, Audiowide (Astigmatic) and Titillium Web, both under the OFL, and both licence files | "…VisUI, LWJGL, Jackson, **both fonts (Audiowide and Titillium Web) and their OFL**, and FreeType's acknowledgement" | `sv.json:34`; `0124` "The licence" | Brist (the customer checks the list against the screen) |
| A18 | W9:257, 382–383, 410–411 (box, R4, R5, section 11) | R5: "The font reads well at the standard size and at the largest" (one font). R4: "Menus, displays, results and radar read well through the glow?" | Two faces; the display is dials, the radar round, the map framed, the tables columns | R5: "**Both fonts**: Audiowide in titles, rows and the display; Titillium in long texts." R4: add "(the new look: see part 6 B and R18–R24)" | as A11 | Notering |
| A19 | W9:351–352 (9 A) | "look at the radar too" | The radar is round, and a ring of the display runs red under a quarter | Add: "On the round radar, can you find each player? In the display, can you see when a dial runs red, and which one?" | `0126` ("told by its place and its name, not only its colour", FX_R16.10); `0127` | Notering |
| A20 | W9:354 (9 B) | What `Färre blixtar` turns off | Unchanged. The radar's sweep keeps turning under it (it is motion, not a flash) | Optional, add: "The radar's sweep still turns. Should it stop under `Färre blixtar`?" | `Radar.java:43–46, 381–400` (no setting read) | Notering |
| A21 | W9:459 (13) | Older waves' protocols were written for an older build | Even more so now: every menu and the display look different | Add: "and since 2026-12-20 the menus and the display look different (`0123`)" | `0123` | Notering |
| A22 | W9:475 (14) | "Whether text reads well, in either language and at any size, through the glow" | Also: the dials, the radar, the map, the tables, the picture | Add a line: "Whether the new look is thought through and good: the menus, the dials, the round radar, the map's legend, the tables and the setup's picture." | `0125`–`0129` "Consequences" | Notering |

**Checked and found unchanged** in W9's protocol: the main menu's eight rows and their order (W9:75; `game-menu.png`); every route and count in parts 2–9 (the rows' order is unchanged, `GameFlow.java:484–495` moves by the list's index); `Läge`, `Bana`, `Uppdrag`, the seats' values (W9:76–78); the pause's rows (W9:84; `game-pause.png`); `Tom tank, tillbaka till start` and `Röda … - Blå …` (W9:85, 335), which are still text lines in the display (`sv.json:303, 1432`; `game-flag.png`, `game-crew.png`); Flykten's warning, which is a mission line in the panel (W9:180); the profile's line `Flygkonst … poäng` (W9:319), still a text line (`GameFlow.java:2081`); the profile's rows `Skeppsform`, `Motorflamma`, `Explosion` (W9:314), now in capitals; `Försök igen` in the results (W9:170).

### 2.2 W9b's protocol

| No. | Where | It says now | What the game does at `54062671` | Proposed text | Shown by | Severity |
|---|---|---|---|---|---|---|
| B1 | W9b:7, 58 | Checked at `ee12fb25`; build `b653bb1a` or later | Read as A1 | Add as A1 | as A1 | Brist |
| B2 | W9b:74 | "`Läge`, `Bana`, `Regler`, `Serie`, then per player `Spelare 1` … `liv`, `skepp`, `bomber` … `Starta` is the last" | The rows are in a panel `MATCH` and a card per player; an empty seat's card is one line; in the team modes a card has no `LIV`. `STARTA` is still last by Down, drawn as a button at the bottom left | "`LÄGE`, `BANA`, `REGLER`, `SERIE` in the panel `MATCH`; each player's `LIV`, `SKEPP`, `BOMBER` (or `MISSILER`) on a card headed `SPELARE n`. `STARTA` is the button at the bottom left: last by Down, or Up once from `LÄGE`" | `DuelSetup.java:948–1013`; `game-setup.png`, `game-team-setup.png` | Notering |
| B3 | W9b:79 | The HUD under `Riktad sköld` reads `Skrov 80   Sköld F 50 V 50 B 50 H 50` | **That line is no longer drawn.** The hull is the outer ring of the left dial. The shield is four arcs on its inner ring: front up, left to the left, back down, right to the right. Each arc is lit as far as its part is full. The white number under the hull's number is the four parts' mean | "The display under `Riktad sköld`: on the left dial, the outer ring and the top number are the hull; the inner ring is four arcs, front at the top, left at the left, back at the bottom, right at the right, each as long as its part is full. The small white number is the parts' mean." | `0126` "A shield in directions", addendum; `sv.json:259` (`hud.hullSectors`, kept for tests, not drawn: `0126` "the dials' lines not written out as well"); `game-shield-parts.png` | **Brist**: the customer is told to look for words that are not on screen |
| B4 | W9b:194 (4 b) | "The HUD reads `Skrov 80   Sköld F 50 …`. Let the other ship hit one side until that part is gone" | As B3 | "In your display, the left dial's inner ring shows the four parts (B3). Let the other ship hit one side until that part is gone: its arc disappears round the ship **and** on the dial." | as B3 | Brist |
| B5 | W9b:195 (4 b) | "Can you tell a worn part from a full one at a glance, in play?" (round the ship) | The same parts are now also four arcs on the dial | Add: "And on the dial in your display?" | as B3 | Notering |
| B6 | W9b:147 (2 C) | "On `Spelare 1`'s row `skepp` … Left once: `pil (egen)`" | While a `SKEPP` row is chosen, the picture under the cards shows that class's outline, in the player's colour, named by the class | Add: "While you are on `SKEPP`, the picture under the cards shows the class's outline. Does it look like what you built?" | `0129`; `SetupPreview.java:104–134`; `game-setup-bomber.png` (approved in `bilder-runda-7.md`) | Notering |
| B7 | W9b:181 (4) | "`Bana`: Right until `Grottan (egen)`" | The picture shows the level, but **not its wormholes**, and the walls that wear look like any wall | Add: "The picture under the cards shows Grottan's walls and start points, but not the wormholes: they are not drawn there." | `SetupPreview.java:36–94` (field, walls, bodies, orbits, start points only) | Notering |
| B8 | W9b:237 (6.2) | `Bana` Right three times: `Moderskeppen` | The picture shows the level without its mother ships | Add as B7: "The picture does not draw the mother ships." | as B7 | Notering |
| B9 | W9b:243 (6.3) | "The display reads `Rorsman på Västra, fart …` and `Skytt på Västra`" | Holds. Aboard, a display has no dials: the name, then the lines as text | No change. Optional: "(your display has no dials while you are aboard)" | `0126` "A display without dials"; `game-crew.png` | — (holds) |
| B10 | W9b:106 (1.4), 236 (6.1) | `Inställningar`, `Styrning, spelare 1` (or 3), Enter | Holds. The row is in the panel `STYRNING`, drawn `STYRNING, SPELARE 1` | Optional: "(in the panel `STYRNING`)" | `SettingsEditor.java:96–99, 120–122`; `sv.json:213` | Notering |

**Checked and found unchanged** in W9b's protocol: `Regler`'s four values and order (W9b:75); the seats' values (W9b:76); the classes and equipment on `skepp`, already named `skepp` (W9b:77; `sv.json:126`); the keys (W9b:85–94; `settings.json` unchanged); the editor and the ship editor (W9b part 2: `0124`, `0129` keep the editor's panel); the HUD naming the laser (W9b:219: the weapon stands beside the dials, `Laser (energi)` in `game-shield-parts.png`); the crew's lines (W9b:80, 243; `game-crew.png`).

---

## 3. What the new look needs the customer to judge: a new part 6 B for W9

Proposed as **part 6 B, after part 6, 20 minutes, alone.** It goes in sitting 1 (W9:36) and not in the core. It replaces 6.1's font question (A11). The image reviews of rounds 3 to 7 leave these points to a person (`docs/waves/W9/bilder-runda-3.md` to `-7.md`); the note numbers are theirs.

**What it decides.** Nothing for the gate, as W9:53 says for part 6, unless you say before you start that it should. Its answers count toward FX_R16.16, FX_R16.17, FX_R16.18 and FX_R16.20, which `docs/waves/W9/grindrapport.md` signs, and inform FX_R16.04, FX_R16.01, FX_R08.14 and FX_R16.08. FX_R16.04 has no `manuell:` line, so an answer does not move it by itself (as W9's N4).

### Part 6 B. The new look (20 min)

You said on 2026-12-20 that the menus, the display and the mini-map were not good-looking or thought through, and chose sketch B, "Cockpit" (`docs/waves/W9/utseende-2/full/cockpit-*.png`). This part asks whether what was built answers that.

1. **The menus** (3 min). Go through the main menu, `SPELA`, `INSTÄLLNINGAR`, `PROFILER`, `EFTERTEXTER` and a pause (Esc in a match).
   - Do the menus look thought through and good? Do they answer "bara en textlista", "för mycket på en skärm" and "svårt att se vad som är valt"?
   - Is the chosen row easy to see as you move up and down? Watch it in `SPELARE 2`'s card, which is yellow too, and with the `STARTA` button, which has a yellow frame (round 3, N1).
   - Did you find `STARTA` at the bottom left, and get to it naturally (round 3, N3)?
   - In a team mode's setup, `SKEPP` means the number of ships in `MATCH` and the ship on each card. Clear (round 3, N4)?
2. **The picture in the setup** (3 min). In `SPELA`, step `BANA` through a few levels. Go down to `SKEPP` on a card and step through the classes. Set `SPELARE 2` to `människa` and choose its `SKEPP`. Then `LÄGE` to `Strid`.
   - Does the picture help you choose a level? A ship?
   - It stands in the middle, under player 1's and 3's cards. Better there, or at the right (N22)?
   - In a team mode it shows no bases, ball or zones (N23). Should it?
   - The ship fills the picture as one thin line, whatever its size (N24). Larger, smaller, or right?
   - The small dots are the start points. Did you read them so (N25)?
3. **The display in play** (5 min). A duel on `Tvillingarna` against `bot …, medel` for two minutes. Then the same with `SPELARE 3` and `SPELARE 4` as bots too, for four smaller panels.
   - Can you read the dials in play without looking away for long: hull and shield, energy and fuel? Get hit until a ring runs red: did you notice which?
   - The numbers nearly touch the inner ring, more in the smaller panels (N9). Is a number ever misread?
   - Some words have an uneven gap, as `EN ERGI` and `BRÄN SLE` (N10). Does it bother you?
   - Lives stand under the dials, not at the top beside the name as in the sketch (N7). Fine?
   - With four panels, are they still readable? Did the camera keep every ship in view (N6)?
   - When a ship passes behind a panel, the panel fades (N5). Pleasant, or restless?
   - *If you play a team mode:* the score `Röda … - Blå …` stands in every panel, not once at the top as in the sketch (N4). Fine?
4. **A mission's panel** (2 min). `Övningen` (part 2 B), or Flykten after part 3. The step's text is typed out in your panel, and the panel widens as it types (N2).
   - Is a panel that grows while you fly restless?
5. **The round radar** (2 min). In any match, watch the radar at the bottom.
   - Can you find your own ship at a glance? Player 1's mark is mint, the same colour as the sweep (N11).
   - A level now looks smaller on the radar (N12). Still readable?
   - It differs from the sketch: a thin rim, the marks inside it, no `RADAR` label, a fan of lines for the trail (N13). Fine, or more like the sketch?
   - The sweep turns once in four seconds. Calm, or restless?
   - The arrows at the edge of the picture are as before. Do they need anything in the new look (`0127`)?
6. **The map** (2 min). In `Övningen`, hold **N** (player 2: Tab).
   - The legend says `KARTA`, `Kropp`, `Vägg`, `Mål`, `Du`. It does not explain the other ships (small dots), orbits (faint rings), doors (drawn as walls) or start points (N14, N25). Is it enough?
   - The map's top left corner lies under your panel, dimmed (N16). Should the map keep clear of the panel?
   - The legend's words sit a little higher than `KARTA` (N14). Notice it?
7. **The tables** (2 min). After a duel and after a mission, read the results. `PROFILER`, `RANGLISTA`. If you played a tournament, its table.
   - Do the columns make the results easier to read than before?
   - Is the blue heading easy to read, also over a bright part of the level behind it (N19)?
   - The results' dark panel is now wider, and can cut through a planet behind it (N17). The title's line and the table's line have different widths (N18). Does either bother you?
8. **The two fonts** (1 min, in place of 6.1). Audiowide is in the titles, the rows and the display's names and numbers. Titillium Web is in the long texts and the help's words. Its sample is number 5 in `docs/waves/W9/utseende-2/typsnitt.png`.
   - Does Audiowide read well at the standard size? Is it sharp at every size you see, the small dial names included?
   - Do the two fonts sit well together?

*In part 6.4 and 6.5 (English, small window, 200 %), look at the new look too:* the panels or the list in the small window, the map's legend in English (`MAP Body Wall Goal You`), and a results table read on with Down, its heading staying at the top. No picture shows these (round 3 N5, round 4 N3, round 5 N15, round 6 N21, round 7 N27).

```
Menus look thought through and good 1-5: …   chosen row easy to see: …   STARTA found: …   SKEPP twice clear: …
Setup picture helps 1-5: …   middle / right: …   bases in team modes: …   ship size: …   start dots read: …
Dials read in play 1-5: …   red ring noticed: …   numbers misread: …   word gaps bother: …   four panels readable: …
Panel fades under a ship: …   score in every panel: …   mission panel widening: …
Radar 1-5: …   own ship found: …   smaller level readable: …   like the sketch: …   sweep calm: …   edge arrows: …
Map legend enough: …   keep clear of the panel: …
Tables 1-5: …   heading readable: …   wide panel / lines bother: …
Audiowide reads well (standard / small): … / …   two fonts together: …
Must change before the game is handed over: …
```

### Questions to add to section 10 (W9:377–395)

- **R18 FX_R16.16, FX_R16.04 the menus** (6 B.1). Thought through and good, 1–5. Do they answer your three complaints? The chosen row, `STARTA`, `SKEPP` twice.
- **R19 FX_R16.04 the setup's picture** (6 B.2). Does it help, 1–5? Where, what it shows, the ship's size.
- **R20 FX_R16.16, FX_R16.01 the display** (6 B.3–4). The dials read in play, 1–5. A red ring noticed; the numbers by the ring; four panels; the mission panel widening.
- **R21 FX_R16.16, FX_R08.14 the radar** (6 B.5). 1–5. Own ship found; like the sketch; the sweep.
- **R22 FX_R16.08 the map's legend** (6 B.6). Enough? Keep clear of the panel?
- **R23 FX_R16.16, FX_R16.20 the tables** (6 B.7). 1–5. The heading; the wide panel.
- **R24 FX_R16.17 the two fonts** (6 B.8). Audiowide reads well and is sharp, standard size and small; the two together. *This replaces R5's "the font".*

Section 11's table (W9:401–426) would gain a row group "The new look (`0123`–`0129`)", part 6 B, R18–R24. Section 16's form (W9:548–550) would gain `R18: … R24:`.

### Additions to W9b's protocol

Only B3–B8 above. No new part: W9b's check is about the eight Kan requirements, not the look. The shield on the dial (B4, B5) belongs with 4 b and its question 2 b; it does not change what 2 b decides.

---

## 4. For the builder: the gate report is out of date too

Not my file to change; noted so that the report asks what the protocol asks.

- `docs/waves/W9/grindrapport.md:138`, FX_R16.17: asks only about Titillium Web and cites `0107` answer 2, which `0123` replaced.
- `:139`, FX_R16.16: does not name the dials, the round radar, the map's legend, the tables or the picture.
- `:141`, FX_R16.18: quotes the help line as text; it is drawn as keys.
- `:142`, FX_R16.13: "the font's OFL"; the credits now name two fonts.
- `:143`: "In 1024 × 640 at the standard size, the team modes' setup shows the level's description beside the rows". Holds by reading for the setup (a list there); see A15 for the settings.

---

## 5. What was checked, and findings

**Read, at `54062671`:**
- this role, `CLAUDE.md`, both protocols whole;
- `docs/adr/0123`–`0129` whole;
- `docs/waves/W9/bilder-runda-3.md` (findings and "What only a person can judge"), `-4.md` from its findings on, `-5.md` from line 60, `-6.md` and `-7.md` whole;
- `docs/waves/W9/grindrapport.md:125–150`;
- `docs/krav/krav.yaml`: FX_R16.01, .04, .06, .08, .16, .17, .18, .20, FX_R08.14;
- `assets/text/sv.json` (main, help, setup, settings, results, hud, map, credits, profile, ranking, tournament keys), `assets/text/en.json` (the same keys for the new look), `assets/data/settings.json` (the map keys);
- in `client-core`: `MenuLook` (the caps, the help as keys, a row and its value, the column width, the cards), `SettingsEditor` (the rows and `GROUP_OF`), `DuelSetup` (the rows and groups), `MenuList.move`, `GameFlow` (Up and Down, the profile's lines, the credits), `SetupPreview` whole, `Radar` (the sweep's settings), `MenuLookTest.theSettingsStandInGroupsEachWithItsName`, `SetupPreviewTest`;
- `git log` from `76fffde8` to `54062671`.

**Looked at** (reference images, `client-gdx/src/test/resources/golden/macos-aarch64/`): `game-menu`, `game-setup`, `game-campaign`, `game-pause`, `game-tournament-setup`, `game-results`, `game-team-results`, `game-split`, `game-shield-parts`, `game-crew`, `game-map`. The setup's picture I saw in the lead's render `scratchpad/render-preview1/game-setup.png` and `game-team-setup.png`, which `bilder-runda-7.md` approves; at `54062671` the installed `game-setup.png` is still the one without the picture.

**Not done:** the game was not started; no Gradle task or test was run; no route was pressed. The settings at 1024 × 640 (A15) are worked out from the code, not seen. No image shows the settings at all (round 3, N5), so A4–A6 and A9 are read in the code only.

**Findings:**

- **S1. W9b's protocol tells the customer to read a HUD line that is no longer drawn.** **Brist.**
  - *What:* W9b:79 and W9b:194 quote `Skrov 80   Sköld F 50 V 50 B 50 H 50`. Since `0126` the shield in four parts is four arcs on a dial and the number shown is their mean (`game-shield-parts.png`).
  - *Why it matters:* part 4 b is in W9b's gate check (question 2 b). The customer would look for words that are not there. B3 and B4 give the text.
- **S2. W9's font question and its "already settled" line contradict `0123`.** **Brist.**
  - *What:* W9:19 says Titillium Web stays; W9:247–249, R5 (W9:383) and the gate report (`grindrapport.md:138`) ask about Titillium only. Headings, rows and the display are now in Audiowide.
  - *Why it matters:* FX_R16.17 is signed on this question. A signature on "Titillium reads well" would not cover the face most of the interface is now drawn in. A2, A11, A18 and part 6 B step 8.
- **S3. W9's credits step lists one font.** **Brist.** W9:254 against `sv.json:34`. The customer checks the list on screen against the protocol. A17.
- **S4. The settings in the small window may no longer scroll.** **Brist** if confirmed. W9:253 asks whether scrolling by one is acceptable. By my reading the settings fit in panels at 1024 × 640 (A15). The builder should check before the customer plays.
- **S5. Nothing in either protocol asks about the new look.** **Brist.**
  - *What:* the customer's complaint of 2026-12-20 was the look itself. `0125`–`0129` each leave its judgement to the customer ("Consequences"), and rounds 3–7 of the image review leave N1, N3, N4 (round 3), N2, N4–N7, N9, N10 (round 4), N11–N14, N16 (round 5), N17–N19 (round 6) and N22–N25 (round 7) to a person.
  - *Why it matters:* FX_R16.16 and FX_R16.17 stay `pågår` until the customer signs, and the gate report would have nothing to sign for the new look. Part 6 B and R18–R24 ask it in 20 minutes.
- **S6. Every route and count still holds by reading.** **Notering.** The rows' order is unchanged; only their drawing moved. But Down now jumps between panels and columns (A5, A6, A10). A customer who looks for the next row below on screen may be surprised; section 1's paragraph says so.
- **S7. The setup's picture leaves out what W9b's parts 4 and 6 are about.** **Notering.** It draws no wormholes and no mother ships (`SetupPreview.java:36–94`). B7, B8. Whether it should is the customer's (with N23).

No **Hinder**: nothing here stops the gate. The **Brist** findings ask the builder to correct the protocols before the customer plays them.
