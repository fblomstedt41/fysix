# Release 1.0: the play session

For the customer, alone, on the release candidate's package, started from Finder. **30–45 minutes, keyboard only** (no gamepad, your answer of 2026-12-21); part 5 also needs the trackpad or a mouse. Every question is answered **Ja** or **Nej**. The answers fill part (a) of the closing list, `docs/release/1.0/beslut.md`. Requirement IDs refer to `docs/krav/krav.yaml`; image notes are named as in `docs/adr/0131`, "Image-review notes".

The game starts in Swedish and stays so until part 6. Words on screen are written `LIKE THIS` (menus show capitals), with the English in brackets.

**Checked against** `main` at `bfc6a2b6`, by reading only: `assets/text/sv.json`, `assets/text/en.json`, `assets/data/settings.json`, the handbook and the menu code. I did not start the game. Release candidate's commit, filled in by the builder before the session: `9fe3ac84` (the second candidate, after the game was named Fysix, `docs/adr/0138`); the package is `build/release-candidate/Fysix-1.0.0-macos-arm64.zip` in the repository folder (SHA-256 `6a7b55fb…`), and its credits show the version `1.0.0+9fe3ac845f45`. The folder `Fysix2-1.0.0-macos-arm64` beside it is the first candidate's: do not use it.

## Before you start (4 min)

1. The builder gives you the path of `Fysix-1.0.0-macos-arm64.zip` (made by `./gradlew :desktop:releaseZip`). Double-click it in Finder.
2. Nothing to do: since the game is named Fysix (`docs/adr/0138`) it keeps your files in `~/.fysix`, which does not exist on your Mac yet, so it starts as for a new player (Swedish, a 1280 × 720 window, 100 % text). The folder `~/.fysix2` from earlier tries is no longer read; you may delete it after the session.
3. Double-click `Fysix.app`. The first time, macOS refuses it: click **Done**, then **System Settings → Privacy & Security → Open Anyway** (handbook, "Starting the game the first time").
4. Sound on, at the volume you usually play at.

**Menus:** Up/Down choose a row, Left/Right change its value, Enter selects, Esc goes back. **Flying (player 1):** ← → turn, ↑ thrust, ↓ turns the nose against your travel, `.` fires, `-` drops a bomb, `,` is the ability (brake or afterburner), N (hold) shows the map, M zooms all the way out, L/K zoom in/out. Esc pauses; `AVBRYT MATCHEN` (Quit match) leaves.

| Part | 1 Start, menu | 2 Flight lab | 3 Duel | 4 Tutorial | 5 Editor | 6 Settings | Sheet |
|---|---|---|---|---|---|---|---|
| Minutes | 5 | 6 | 9 | 7 | 6 | 8 | 2 |

## 1. Start and main menu with the demo behind it (5 min)

1. The main menu: `SPELA`, `TURNERING`, `FLYGLABB`, `EDITOR`, `INSTÄLLNINGAR`, `PROFILER`, `EFTERTEXTER`, `AVSLUTA`. Behind it two bots fight a duel, dimmed and silent, a level at most 60 s. Watch for a minute; move up and down the rows.
2. `EFTERTEXTER` (Credits, Down six times): note the version and build at the top of the sheet; the fonts are named there. Esc.
3. `SPELA` (Play): the panel `MATCH` and a card per player, with a picture of the level. Go Down to `SKEPP` on `SPELARE 1`'s card: the picture shows the ship. Esc.

- **1.1** Did the game start from Finder after the one-time Gatekeeper step, without asking for Java, and open in a window without the screen changing resolution? — FX_R19.08, FX_R16.07
- **1.2** Is the duel behind the menu pleasant: does it give life without making the menu harder to read? — FX_R16.13†
- **1.3** Do the headings (Audiowide, capitals) and the text (Titillium Web) read sharp and well, letter spacing included, and does every Swedish text you met fit? — FX_R16.17, FX_R16.18, image note W9 `runda-4` N10
- **1.4** Do the menus and the setup read well: the chosen row clear, the match apart from the players' cards, the picture of the level and the ship helpful and well placed (the ship is drawn large, in one thin line), and `SKEPP` naming both the match's ship count and a player's ship acceptable? — FX_R16.21, FX_R16.16, ADR0129.1, image notes W9 `runda-3` N4, `runda-7` N22, N24
- **1.O** *Open:* what struck you first?

## 2. The flight lab: steering and gravity (6 min)

`FLYGLABB` (Flight lab, Down twice). A planet you can land on, a giant with a moon in orbit, a rock and a passage. The lab has no sound, no background grid and no speed lines; those are in part 3.

1. Fly freely for two minutes: turn, thrust, let the ship glide, turn against travel with ↓ and brake.
2. Land gently on the planet, take off, hover near it.
3. Dive close past the giant at full thrust: a good sling shows `SLUNGA +… e/s`. Try three times.
4. Fly toward the level's edge and watch the camera; Z/X zoom. Esc back.

- **2.1** Does the ship turn at once and glide on under inertia, and does it feel tuned for play rather than sluggish or twitchy? — FX_R01.01, FX_R01.06
- **2.2** Is gravity what shapes your flight most, and could you use it for speed (the sling) and for a course? — FX_R01.02
- **2.3** Is the ship the right size on screen, is it held in the middle with the picture stopping at the level's edge, does the zoom near a planet feel right, and is the picture smooth? — W1.Q5, W1.Q6, W1.Q8, W2.O1, ADR0017.44
- **2.O** *Open:* what would you change in how the ship flies?

## 3. A duel against a bot: display, radar, sound and music (9 min)

`SPELA`. `LÄGE` stays `DUELL`, `BANA` `TVILLINGARNA` (the first). On `SPELARE 2` press Right until it reads `bot …, medel`. `STARTA`: Up once from `LÄGE`. Three lives each.

1. Read your panel: name, `FART` (speed), the two dials, the weapon and equipment marks.
2. The radar: a round screen with a sweep; your ship has a ring in your colour. Hold **N**: the map, with a legend at the bottom.
3. Fly slowly down toward a planet and away again (the gravity tone). Fly toward the bot (music: tension), fire with `.` and drop a bomb with `-` (battle). Dive close past a planet at full thrust (speed lines, a rising tone). Get an explosion close to you (a thump as its ring passes).
4. Land on a planet a little too fast, then brush a wall at the same speed, and watch the hull dial.
5. Press **M**: can you tell your ship from the bot's when they are small?
6. Play until the results table (or after six minutes: Esc, `AVBRYT MATCHEN`).

- **3.1** Do the panel, its marks (the bomb, the brake's two bars, hollow rings for spent rounds, no mark when the ship has no equipment), text over the world and the results table read well? — FX_R16.16, FX_R16.20, FX_R16.21, image notes W9 `runda-8` N31, N33
- **3.2** Do the radar and the map read well: your own ship's ring clear, the radar's look (thin rim, marks inside it, no label) acceptable, the legend helpful? — FX_R08.14†, FX_R16.08†, image notes W9 `runda-5` N11, N13, N14
- **3.3** Does the sound work for you: the gravity tone rising near a planet, the thump and dip at a passing wave, the music moving between calm, tension and battle, the explosion, the shots and the bomb each with its own sound, the rising tone at a sling? — FX_R15.04, FX_R15.05, FX_R15.06, W4.C1, ADR0038.1, FX_R14.15, FX_R15.02†
- **3.4** Does it look right in motion: line art on dark in few colours, you and the bot told apart by colour and shape (also small, after M), the background grid bending toward bodies and rippling with waves, speed lines at a sling, the camera as in 2.3? — FX_R14.19, FX_R14.10, FX_R14.15, W1.Q5, W1.Q6, W1.Q8, W2.O1, ADR0017.44, image note W3 N3
- **3.5** Does a touchdown or wall touch that is a little too fast read as "too hard" (a bounce and a small loss of hull), not as a bug? Landing and wall damage now meet at 60 e/s. — FX_R02.11 (the judgement only; a test shows the numbers)
- **3.O** *Open:* was it fun, and what would make it more so?

## 4. The tutorial, the first minutes (7 min)

`SPELA`, `LÄGE` Right four times: `UPPDRAG` (Mission). The row below says `Övningen` (Training). `STARTA`, read the briefing, Enter. Follow the steps for about five minutes, from the step texts alone. The briefing names the keys (`,` brakes here).

- **4.1** Did each step tell you what to do, one at a time, so that you could do it from the text alone, and do you judge a beginner would get through it? — FX_R02.16, PLAN.8e
- **4.2** In the first step, could you see the target to shoot, apart from the ring around it? — image note W7 `bilder-grind` N12
- **4.3** Is the tutorial's length and pace right for a first player? — W7.73.8 (the tutorial's length only)
- **4.O** *Open:* where did you hesitate?

## 5. A look in the editor (6 min)

`EDITOR` (Down three times). It opens on a new, empty level; the side panel is on the right, the keys on the line at the bottom.

1. Press **B** and click in the level: a planet. **S** and click: a start point.
2. **F5**: test play. Fly a little, Esc back. Press **T** and click elsewhere: test play from there. Esc back.
3. Press **J**: the panel shows the mission. Click `Nytt uppdrag` (New mission), then `Nytt mål` (New goal), and look at the form.
4. Leave with Esc; with unsaved changes the first Esc only warns, the second leaves.

- **5.1** Do levels look buildable this way, by keys and clicks, without programming? — FX_R01.05
- **5.2** Did each test play start where asked, and did you go in and out within about two seconds? — FX_R11.01
- **5.3** Does a mission look buildable from its forms (goals, events, texts), without programming? — FX_R01.11
- **5.4** Does the editor's panel belong with the rest of the game's look, and were the panel and its list of errors in sight in the 1280 × 720 window? — FX_R16.16, image notes W5 `bilder-grind` N14, `bilder-runda-3` N19
- **5.O** *Open:* what was missing?

## 6. Settings: text size, window size, English (8 min)

`INSTÄLLNINGAR` (Down four times). Go Down until a row is lit; Left/Right change it.

1. `BILD`, `FÖNSTRETS STORLEK` (Window size): `1600 × 900`, `1920 × 1080`, `skärmens storlek` (the screen's size), back to `1280 × 720`. Then `HELSKÄRM` `på` and `av`. Drag the window's corner to its smallest and look at this page.
2. `FÖRVRÄNGNING`, `SKÄRMSKAK`, `BLIXTAR`, `PARTIKLAR` to `0 %`; play a duel as in part 3 for a minute; set them back to `100 %`.
3. `LÄSBARHET OCH SPRÅK`: `FÄRRE BLIXTAR` `på`, Esc: the menu stands still. Set it back. Look at `FÄRGSEENDE` and, under `SPEL`, `GAS` and `FÖRMÅGA` (hold or toggle).
4. `TEXTSTORLEK` to `150 %`, then `200 %` (the page becomes a scrolled list). Each time look at the main menu, the flight lab (Esc) and the editor (Esc). Back to `100 %`.
5. `SPRÅK` (Language, just above `TILLBAKA`): Right, to English. Walk the main menu, the settings, `Play` with `Mode` `Mission`: `Training` and its briefing. Set the language as you want it.

- **6.1** Did each window size give the window that size, did full screen go and come back to it without changing the screen's resolution, and did the page fit the smallest window? — FX_R16.06†, FX_R16.07, FX_R16.18
- **6.2** At 150 % and 200 %, did the menus, the flight lab's text and the editor's panel grow, stay sharp and fit? — FX_R16.15†, FX_R16.17, FX_R16.18, image note W5 `bilder-grind` N18
- **6.3** With the four effects at 0 %, was the duel fully playable; with fewer flashes, did the menu stand still; are the colour vision and hold-or-toggle choices where you would look for them? — FX_R14.16, FX_R16.10
- **6.4** In English, did every screen you walked read well and consistently, the tutorial's name and briefing included? — FX_R16.18, FX_R16.09†
- **6.O** *Open:* what did you miss most? — W1.Q9

† Not a line of `beslut.md` part (b); the answer is entered in part (a) all the same.

## What counts as passed (fixed before the session)

- **Ja** closes the requirements and rows named on the question: the question and your answer are quoted word for word in `beslut.md` part (a), and they leave part (b). A requirement named on several questions closes when all of them are Ja.
- **Nej** becomes, decided with you, either **a fix in one round**, after which only that question is asked again on the fixed build, or **a known issue** named in the release notes (`versionsanteckningar.md`). Name what failed in the comment: of a question that bundles several things, only the requirements of the failing thing stay open.
- **Not seen or not heard** (write that in the comment) answers nothing: those requirements stay in part (b).
- **What the session does not reach** stays in `beslut.md` part (b), "utan egen kontroll", and is approved or not with that list.

## Answer sheet

Version and build from `EFTERTEXTER`: ______  Date: ______  Speakers or headphones: ______

| Part | Q | Ja/Nej | Comment |
|---|---|---|---|
| 1 | 1.1 | | |
| 1 | 1.2 | | |
| 1 | 1.3 | | |
| 1 | 1.4 | | |
| 2 | 2.1 | | |
| 2 | 2.2 | | |
| 2 | 2.3 | | |
| 3 | 3.1 | | |
| 3 | 3.2 | | |
| 3 | 3.3 | | |
| 3 | 3.4 | | |
| 3 | 3.5 | | |
| 4 | 4.1 | | |
| 4 | 4.2 | | |
| 4 | 4.3 | | |
| 5 | 5.1 | | |
| 5 | 5.2 | | |
| 5 | 5.3 | | |
| 5 | 5.4 | | |
| 6 | 6.1 | | |
| 6 | 6.2 | | |
| 6 | 6.3 | | |
| 6 | 6.4 | | |

| Open | Answer |
|---|---|
| 1.O | |
| 2.O | |
| 3.O | |
| 4.O | |
| 5.O | |
| 6.O | |

Answer here or in the chat, for example "1.1 ja, 1.2 nej: the demo flickers, …".
