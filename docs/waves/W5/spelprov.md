# Playtest W5: the editor and the race

You play alone. A second person helps in part 5 (the camp on Bastionerna) and part 8 (two profiles). The full version takes about 85 minutes and splits well after part 4. The short version takes 25 minutes and is below.

**All of it is optional.** The build goes on either way (`docs/adr/0037`). Anything you do not answer stays unconfirmed until you do. Answer in the chat whenever you like, for example "1 yes at 12:40, 2 yes, T3 immediate". Or write in `docs/waves/W5/spelprov-anteckningar.md`. A form to copy is in section 15, and the signature line is in section 16.

Written 2026-12-02 for commit `e854ee2`. You will play after W9, so first ask the builder to check the key presses and on-screen words below against that build (F7).

| Part | Time | Who |
|---|---|---|
| 1 Start | 2 min | |
| 2 **The core:** build a level in a quarter of an hour, then play it | 15 + 5 min | you alone |
| 3 The race: on time, first to the finish, best times | 8 min | you, against the racing bot |
| 4 Four race levels and what gravity does in them | 15 min | you |
| 5 Gruvan and Bastionerna | 8 min | the camp needs two people |
| 6 Load, bombs, and a pad that swaps | 8 min | you |
| 7 The editor's aids, and the shipped levels in the editor | 7 min | you |
| 8 Profiles, and a restart | 6 min | one or two |
| 9 English | 5 min | you |
| 10 Questions | 5 min | |

**Short version (25 min).** Do part 1 and part 2, then answer questions 1, 2 and 6. That answers the plan's question, and it is all the gate needs from you. With 10 more minutes, add part 3 steps 1–2 and Snålskjutsen from part 4. That answers question 3 and T6.

**Read only up to the end of part 2 before you do part 2.** Part 2 asks you to build without help, and part 7 describes the editor.

**W4 is separate.** W4's protocol (`docs/waves/W4/spelprov.md`) does not depend on this one, and this one does not depend on it. Its counted key presses no longer fit this build (F5). If you do both on one day, do this part 2 first, while you are fresh, because it is timed.

## Decided in advance

- **Questions 1 and 2 decide the check, and nothing else does.** They are the plan's human check for W5 (`docs/genomforandeplan.md`, W5): *"Bygg en spelbar bana på en kvart, utan hjälp."*
- **The check is passed if all four of these hold:**
  1. **Without help.** Nobody shows or tells you anything, and you read nothing about the editor: not part 7 of this protocol, the ADRs or the code. You may use everything the game itself shows: its buttons, the help line, the tooltips, the status line and its list of errors. You may look at a shipped level in the editor, but that time counts.
  2. **Your own level.** You build from the new, empty level the editor opens with. A shipped level saved under a new name does not count. When you stop the clock, the level holds at least one planet or gravity point, and at least one more thing you put there yourself, for example a wall, a pad, a zone or a gate. It may be a duel level or a race level.
  3. **A quarter of an hour.** Start the clock when you press Enter on `Editor`. Stop it when the line under the canvas says `Sparad som banor/… Spelet erbjuder den nu.` That message means the game has accepted the level. Test plays in between count. If the editor says `Spelet erbjuder den när felen är rättade`, the level is saved but not accepted yet, so the clock keeps running.
  4. **It plays.** From the main menu, after the clock, your level is in the setup and one match on it reaches the results screen. You then answer question 2 "yes" or "mostly".
- **What a "no" means:**
  - **Over time, help needed, or a match that locks up:** the check is not passed.
  - **The next step:** every point where you got stuck becomes a fix. You then try again on a later build, with a new level. Say in your answer that it is your second try, because you will have seen the editor once.
  - **"Mostly" on question 2:** passes. What differed becomes fixes.
- **The rest does not decide the check.** Questions 3–6, the checks T1–T14 and decisions A–I become fixes, values to try or proposed changes to requirements. Some of them can close an open requirement (section 12). Say if any of them must be done before you sign.
- **No answer stops the build.** The W5 gate is passed only when you have answered questions 1 and 2 and signed section 16.

## What to note while you play

- **In part 2:**
  - the clock time of your first test play, and of the save that the game accepted;
  - every point where you got stuck: what you looked for, roughly how long it took, and how you found it, or that you did not;
  - the name the setup shows for your level, and how the match on it ended.
- **In the races:** the level, the rules, your time and the bot's, the best-time line, whether you ran out of fuel and how often, and the fuel left at the finish.
- **Anything that froze, stuttered or looked wrong:** where it happened and what you had just done.
- **Optional:** record the screen during part 2 (Cmd+Shift+5 on the Mac). The recording stays on this computer and shows the playtest leader where you got stuck.

The log goes to `flygningar/spelprov-w5.log`. Every duel and race started from the menu is saved in `flygningar/`, where the playtest leader can replay it. Test plays from the editor are not saved. Your own levels lie in `~/.fysix2/banor/`.

**The screen text is in Swedish.** Below, what you see on screen is written `like this`. Distances are in the game's unit e, and speeds in e/s. A fighter is 12 e long.

| On screen | Means |
|---|---|
| `Spela`, `Flyglabb`, `Editor`, `Inställningar`, `Profiler`, `Avsluta` | Play, Flight lab, Editor, Settings, Profiles, Quit |
| `Läge`: `Duell`, `Lopp`, `Lopp, först i mål` | mode: duel, race on time, race first to the finish |
| `Bana`, `Regler` (`Modern`, `Klassisk`), `Serie`, `Starta` | level, rules, series, start |
| `Spelare 1`–`4`: `människa`, `bot`, `ingen` | player: a person, a bot, nobody |
| `liv`, `skepp och utrustning`, `bomber` | lives, ship and equipment, bombs |
| `jagare, efterbrännare` / `broms` / `ingen utrustning` | fighter with the afterburner / the brake / no equipment |
| `Port 2 av 5   Tid 31.4 s`, `I mål på 81.6 s` | gate 2 of 5, time; finished in |
| `Massa 13.5   Acceleration 163`, `Efterbrännare   Bomber 4` | mass, acceleration; equipment, bombs left |
| `Skrov`, `Sköld`, `Energi`, `Bränsle`, `Fart` | hull, shield, energy, fuel, speed |
| `Utanför banan – vänd tillbaka` | outside the level, turn back |
| `Bästa tid på banan med Modern: … s`, `Nytt rekord!`, `(Ändrade regler)` | best time on this level with Modern rules; new record; changed rules |
| `(egen)` | your own level |
| `Paus`: `Fortsätt`, `Avbryt matchen`; `Till menyn` | pause: continue, abort the match; to the menu |

## 1. Start (2 min)

1. Make sure the screen is awake and the sound is on. Have a stopwatch at hand, for example your phone.
2. In the folder `fysix2`, run:

   ```
   ./gradlew run 2>&1 | tee flygningar/spelprov-w5.log
   ```

   The game opens full screen, because the saved settings on this computer say so.
3. In the main menu, Up and Down choose a row, Enter picks it, and Esc goes back. Up from the top row goes to the bottom row. In the setup, Left and Right change a row's value.

| | Player 1 | Player 2 |
|---|---|---|
| Turn | Left and Right arrows | A and D |
| Thrust | Up arrow | W |
| Turn the nose against your motion | Down arrow | S |
| Fire the cannon | full stop | left Shift |
| Use the equipment (afterburner or brake). On a pad that changes equipment: swap it | comma | Q |
| Drop a bomb | the key shown at `Andra vapnet` (see below) | R |
| Zoom all the way out while held | M | E |
| Pause | Esc | Esc |

**The bomb key.** The settings file on this computer is from before W4 and has no bomb key. The game now fills in the shipped key when no player uses it already: `-` for player 1 and `R` for player 2. I read this in the code; I did not run it. To see or change player 1's key:
1. Choose `Inställningar` (Down three times, Enter), then `Styrning, spelare 1`.
2. Go to `Andra vapnet` and press Enter, then press the key you want.
3. Press Esc twice. That saves it.

The game names keys by their place on an American keyboard, which is assumed, not checked (W4's F4). So `-` may be the key right of 0, which is marked `+` on a Swedish keyboard.

## 2. The core: build a level in a quarter of an hour (15 min), then play it (5 min)

**This part decides:** the plan's check, and FX_R01.05 ("Banor ska kunna byggas i en inbyggd editor utan programmering"). **It informs:** FX_R11.01 (T3), and FX_R11.03, .06, .17, .24 and FX_R18.15 (T1, T2).

**Build (the clock runs).**

1. Read the four conditions under "Decided in advance" once more.
2. Start the clock. In the main menu, choose `Editor` (Down twice, Enter). The editor opens with a new, empty level; its title says `Editor: ny bana`.
3. Build a level you would want to fly, for a duel or for a race. Test it as you like.
4. Stop the clock when the line under the canvas says `Spelet erbjuder den nu.` Note the time.

If 15 minutes pass, note the time and what you are doing. You may go on to 25 minutes; question 1 is then answered "over time". If you stop without a level, note where it stopped. You may then read part 7 and finish the level with its help, for the rest of this protocol.

**Play it (outside the clock).**

1. Leave the editor with Esc. You may need to press it more than once. With changes not saved, the first time only warns.
2. Choose `Spela`. The setup's choices are back to their defaults after the editor saved a level (F2).
3. Set up the match:
   - **A duel level:** go Down to `Bana` and press Left once. From the first level it wraps to the last, which is your own if you have only one. It is marked `(egen)`. Then go Down to `Spelare 2`, press Right once for `bot`, go Down to `Starta` (the last row) and press Enter.
   - **A race level:** at `Läge`, the top row, press Right once for `Lopp`. Go Down to `Bana` and press Left once for your level. At `Spelare 2`, press Right until it says `ingen`, or `bot` for the racing bot. Start.
4. Play until the results screen. Note the name the setup showed for your level (F3), and how the match ended.
5. Answer questions 1 and 2 now, before you read on.

---

*Parts 3–9 can be done in any order.*

## 3. The race: on time, first to the finish, best times (8 min)

**This part decides nothing that is open.** FX_R09.01.02, FX_R09.05, FX_R09.02 and FX_R13.04 are done on tests, and your answer is an impression on top of them. **It informs:** question 3, T4, T5, and Runt planeten in question 4.

**Setting up.**
1. Choose `Spela`. At `Läge`, press Right once for `Lopp`. The title changes to `Lopp`, `Bana` shows `Runt planeten`, and the level's description is shown under the menu.
2. Go Down to `Spelare 2` and press Right once for `bot`. In a race this is the racing bot, which does not fire.
3. Go Down to `Starta` and press Enter.

**What you should see,** as I read it in `docs/adr/0056`:
- The display says `Port 1 av 5   Tid 0.0 s`.
- The next gate is drawn brighter, with a chevron pointing the way through it.
- The radar marks every gate, the next one larger. An arrow in white at the edge of the picture points to the next gate.
- A destroyed ship comes back at the last gate it passed, and 5 s is added to its time.
- At the finish, the display says `I mål på … s`.

**Steps.**
1. **The race on time.** It ends when both of you have finished. The results show the winner and the time, the line `Bästa tid på banan med Modern: … s`, and `Nytt rekord!` the first time. A bot's time is never kept as a record.
   - To race again with the same choices: press Enter (`Till menyn`), then Enter (`Spela`), then Up (to `Starta`), then Enter.
2. **First to the finish.** At `Läge`, press Right once more for `Lopp, först i mål`. This race ends the moment the first ship passes the last gate.
3. **Changed rules.** At `Regler`, press Right for `Klassisk`. Under Klassisk:
   - walls are deadly, but pads are not;
   - there is no sling bonus, no predicted path and no automatic zoom.

   Race once. The best-time line should now end with `(Ändrade regler)`.
4. **Beat your time.** Set `Regler` back to `Modern` and try once to beat your first time. A faster time should replace the old record.

## 4. Four race levels and what gravity does in them (15 min)

**This part can decide:**
- **FX_R07.02**, through T8: levels "spelas på samma sätt oavsett storlek" (play the same whatever their size).
- **FX_R03.09**, through T6 and decision F: "med knappt bränsle ska gravitationsslungan vara det billigaste sättet att få fart" (with scarce fuel, the sling should be the cheapest way to gain speed).
- **FX_R01.08**, through question 4, with part 5.

**It informs:** the level critic's open points (`docs/waves/W5/banor.md`).

**Setting up.** At `Läge`, choose `Lopp`, and at `Regler`, `Modern`. At `Spelare 2`, choose `ingen` to fly alone, or `bot` to race the bot. Play one race on each level. Read the description under `Bana` before you start.

*Updated by the builder after the gate's fixes, 2026-12-02 (level critic, round 3, N17).* A racer who comes no nearer the next gate for 12 s comes back at the last gate, with 5 s added (`race.lostTime`). This also applies to a racer swept past a gate. The display gives no warning when it happens; the time just jumps by 5 s (level critic, N16). Note whether that ever surprised you.

- **Snålskjutsen** (scarce fuel; the role is the sling).
  - The tank holds 30 of 100; watch `Bränsle`. The engine burns 1 a second at full thrust, and the afterburner 20 a second while it fires (`tuning.json`).
  - The pads on the two planets refill the tank to 30.
  - If the tank runs dry while you sit landed, you come back at your last gate 2 s later, with 5 s added and a tank of 30. If you run dry while gliding or falling, you fly on; the 12 s rule above takes you back if you come no nearer your gate (`docs/adr/0056`, the addenda of 2026-12-02).
  - The racing bot finishes on 14 of its 30 units without landing (level critic, measured).
  - Note whether you ran dry, the fuel left at the finish, whether you landed, and whether swinging round a planet was the cheap way to speed.
  - If there is time, race once under `Klassisk`. There is no sling bonus there, and these planets stand still, so a sling should give no speed (level critic, measured).
- **Kanalen** (no gravity; the race is about currents, drag and walls).
  - The upper channel flows with you. The middle channel flows against you, with calm water along its edges. The lower channel is rapids.
  - You start inside a zone where you cannot fire. The outer walls in the bends are rubber.
  - Gates 3 to 6 now reach from wall to wall, so the inside of a bend no longer leads past a gate (`docs/waves/W5/banor-runda-3.md`, B8).
  - Note whether you can see where each current runs and how strong it is.
- **Brunnen** (gravity is a resource; the edge wraps).
  - Whatever falls out at the bottom comes in at the top, with its speed kept. The arrow to the next gate points the short way, through the edge (`1693bd3`).
  - The camera jumps when you wrap, and no seam is drawn.
  - The racing bot still climbs the long way (its code has not changed since the level review), so you can beat it by falling.
  - Note whether you found the fall, and whether you could follow your ship across the wrap.
- **Solvinden** (gravity is an obstacle; 100,000 e long).
  - A wind blows to the right through the middle of the level. The level critic measured that full thrust against it still leaves you moving with it.
  - The wind now carries at its full 1,200 e/s (since `1e39b02`). The planets beside the gates pull only off the centre line (level critic, round 3, N15).
  - Fuel is unlimited. The edge is soft: beyond it, a growing push sends you back, and the display says `Utanför banan – vänd tillbaka`.
  - The arrow that shows the wind is drawn only once, near the middle of the level, and the radar is about 11 times coarser here than on a small level (level critic, N3).
  - Note whether you could see the wind, and what a missed gate cost. Does it play like a small level? Did it take noticeably long to start?

## 5. Gruvan and Bastionerna (8 min)

**This part can decide** FX_R01.08, with part 4 and question 4. **It informs:** the level critic's B1 (the camp) and N1 (Gruvan under Klassisk), decision I, and how pads, zones and gravity points are drawn (T10).

**Setting up.** At `Läge`, choose `Duell`. At `Bana`, choose `Gruvan`, and later `Bastionerna`. At `Spelare 2`, choose `bot` if you are alone, or `människa` for two people.

- **Gruvan.** A cave where everything falls at 50 e/s² (Grottan: 40).
  - The pads on the ledges refuel and repair.
  - The red spikes in the roof do 2.5 times the damage of a plain wall.
  - The dotted walls are rubber: the keel under the middle block, and the walls under the ledges.
  - Play one match under Modern. If there is time, play one under Klassisk. There, a ship left idle at a floor start falls and is destroyed half a second after its protection ends (level critic, N1).
- **Bastionerna.** Four bases in the corners.
  - Each base has a pad under a shield of reversed gravity, which pushes shots and ships away. The shield's core is drawn red.
  - Nobody can fire inside a shelter; it is a zone that bars firing.
  - The edge is soft, as on Solvinden.
- **The camp (two people, 3 minutes).**
  1. Player 1 lands on a pad under a shield and stays there.
  2. Player 2 tries to destroy player 1 within three minutes: by firing from outside the shelter, by dropping bombs, or by ramming.
  3. If there is time, swap roles.

  Good to know:
  - A pad repairs 20 a second.
  - These pads do not refill bombs, so each life has four.
  - The bot never broke a camp in the level critic's runs (B1).
  - Neither rule set has a time limit, and the setup offers none (decision I).

  Alone, skip the camp.
- **On any pad,** check what is drawn:
  - Can you still see your own ship and its nose with the pad's marks inside it? The marks are fuel (yellow), repair (green) and equipment (white).
  - Can you see where the zone that bars firing ends?
  - Can you tell the red core of a shield from a red spiked wall?

## 6. Load, bombs, and a pad that swaps (8 min)

**This part decides nothing that is open.** FX_R03.05, FX_R03.06, FX_R03.07, FX_R02.12 and FX_R07.03.08 are done on tests. **It informs:** question 5, T11 and decision E.

**The load.** In the setup, each player has a row `skepp och utrustning` (afterburner, brake or nothing) and a row `bomber` (0–4). The display shows the mass and acceleration, and the equipment and bombs left. I computed these from the data; I did not run the game:

| Load (full tank) | Mass | Acceleration (e/s²) |
|---|---|---|
| afterburner, 4 bombs | 13.5 | 163 |
| brake, 4 bombs | 13.3 | 165 |
| no equipment, 4 bombs | 13.0 | 169 |
| no equipment, no bombs | 11.0 | 200 |

1. **Light against heavy.**
   1. Set up a duel against the bot on `Tvillingarna`: `Läge` is `Duell`, `Bana` is `Tvillingarna`, and `Spelare 2` is `bot`.
   2. Under `Spelare 1`, press Left once at `skepp och utrustning` for `jagare, ingen utrustning`, and Right once at `bomber` for 0. Fly for a minute, then abort (Esc, `Avbryt matchen`).
   3. Play again with `jagare, efterbrännare` and `bomber 4`.
   4. Compare turning, and climbing out of a planet's pull. Did you feel the difference, or only see it on the display?
2. **A pad that swaps.** No shipped level has such a pad (F1), so you make one. You may now use part 7's key card.
   1. Choose `Editor`. Open the level from part 2 (`Öppna`, at the bottom of the side panel), or use the new level.
   2. Press P and click to place a pad. In its properties, under `Tjänster`, tick `utrustning`.
   3. Press F5 to test play; you need not save first. A test play's fighter starts with no equipment and four bombs (F10).
   4. Land gently on the pad, at no more than 60 e/s.
   5. Press comma several times. The display should go `Ingen utrustning` → `Efterbrännare` → `Broms` and round again, and the mass should go 13.0 → 13.5 → 13.3 with it (computed, as in the table). On this pad, the press swaps the equipment and does not fire it.
   6. Drop two bombs elsewhere, then land on the pad again. It should fill your bombs back to 4, the load a test play starts with.
   7. Esc goes back to the editor.

## 7. The editor's aids, and the shipped levels in the editor (7 min)

**This part can decide:** the editor half of FX_R09.11 ("Alla ska gå att öppna i editorn") in the real window (T12), and FX_R11.01's two seconds in the real window (T3). **It informs:** FX_R11.07, .08, .17 and .24, which wait for the gate's requirement audit; FX_R11.10 (decision C); FX_R11.06 (decision B); and FX_R11.03 (decision A).

**The key card.** The editor's help line at the bottom says the same.

| Key | Does |
|---|---|
| V | Select: click, Shift-click or drag a box; dragging a chosen object moves it |
| R, E | Turn, scale the chosen objects |
| W, Z | Draw a wall or a zone corner by corner. Enter, or a click on the first corner, finishes; Delete takes back the last corner; Esc lets go |
| B, A, S, G, P, O | Place a planet, a loose object, a start point, a gravity point, a pad, a gate |
| Q | Probe: press where it starts, drag for its speed, release; its predicted path is drawn |
| T, F5 | Test play from where you click; test play from the first start point |
| F, M, N | Gravity field; mirror (none, left–right, top–bottom, half turn, four parts); snap to a 50 e grid and 15° |
| Home, arrows, wheel | Whole level; pan; zoom. The middle or right mouse button drags the view. A click in the small map in the canvas's lower left corner moves the view there |
| Ctrl or Cmd + Z, Y, D, S, N | Undo, redo, copy, save an own level, new |
| Delete, Esc | Delete; step back (a drawing, then the tool, then the choice, then the editor) |

**The side panel,** from the top:
- the properties of what is chosen, or of the level when nothing is chosen. Hold the mouse over a field's name for its help and its default.
- `Föremål`: the level's objects, with `Sök` to search. A click on a line goes to that object.
- `Fel och varningar`: the level's errors and warnings. A click on a line chooses the object it is about.
- `Vid markören`: the escape speed, the speed of a circular orbit, and how far a pass at `Passagens fart` turns.
- `Speltid`: a slider for the game time shown.
- `Öppna`: a list of the shipped levels and your own.
- `Spara som egen`: type a name in the field to the left of the button, then click it.

**Steps.**
1. **Open every shipped level.** Use `Öppna` for each of the ten, and the flight lab's. Does each look as the game draws it?
2. **The aids, on `Månringen`.**
   - Press F. Arrows show the pull; they are red where it beats a fighter's engine. Each source shows its reach and the line where its pull equals the engine.
   - Move `Speltid`: the moons should move along their circles.
   - Drop a probe near a moon.
   - Read `Vid markören` at a few places.
3. **The mirror.** On a new level (Ctrl+N), press M until it says half a turn, and place a planet. Does its image appear? Copy it with Ctrl+D. Does the copy get an image (decision C)?
4. **Several chosen.** Choose two objects with Shift-click. What does the property panel show (decision B)?
5. **The switch.** Open `Solvinden` and press F5, then Esc, five times. Does the switch to the match and back feel immediate (T3)?
6. **Leaving.** Esc out. With changes not saved, the first Esc should only warn.

**If there is time (1 minute each),** from the image reviews:
- **The flight lab's panel.** In the flight lab, press Tab and scroll with W and S. Can you reach and change the six new rows: `fuel.engineRate`, `fuel.scarceShare`, `edge.softPush`, `pad.fuelRate`, `pad.repairRate` and `race.respawnPenalty`?
- **The edge of a level.** In a duel in `Grottan`, fly to the edge and zoom all the way out. Does a second outline of walls show outside the level's own frame?

## 8. Profiles, and a restart (6 min)

**This part decides nothing.** FX_R13.09 and FX_R19.09 also ask for mission progress, which comes in W7. **It informs:** T13.

1. **A profile.** In the main menu, choose `Profiler` (Down four times). Choose `Ny profil`, type a name and press Enter. The profile's page has:
   - `Namn`;
   - `Färg`, changed with Left and Right;
   - `Ta tangenterna från spelare`, where Left and Right choose the player and Enter takes that player's keys;
   - `Ta bort`;
   - the statistics.
2. **A second profile.** A new profile gets player 1's keys.
   1. Choose `Spela`. Set `Spelare 1` to the first profile and `Spelare 2` to the second, by pressing Right on each row. Choose `Starta`. The setup should refuse, with `Spelare 1 och 2 har samma tangent: …`.
   2. Go back to the second profile, set `Ta tangenterna från spelare` to 2, and press Enter.
3. **Play with profiles.** Play a duel with the two profiles (two people), or with one profile against the bot. Each ship should be drawn in its profile's colour, and the display should show its name. Afterwards, the profile's statistics should have grown.
4. **The restart.**
   1. In the main menu, choose `Avsluta` (Up once).
   2. Start the game again with `./gradlew run 2>&1 | tee -a flygningar/spelprov-w5.log`.
   3. Are the language, the profiles, the best times and your own levels still there?

## 9. English (5 min)

**This part can decide** FX_R16.09, with decision D. `docs/adr/0059` keeps it in progress until you have read the English and decided on the names from the data files.

1. Choose `Inställningar` (Down three times, Enter). Go Up twice to `Språk` and press Right for `English`. The menus change at once. Esc saves the choice.
2. Look at:
   - the main menu;
   - the setup, for a duel and for a race;
   - a race's display and results;
   - the profiles;
   - the editor: its panel, its help line and its list of errors.
3. As built, these stay as they are (`0059`; `krav-editor-window.md`, finding 8; `arkitekturvakt-sprak.md`, N7):
   - the names of levels and rule sets;
   - the level descriptions, which stay Swedish under English rows;
   - what a file check says, which is English in both languages;
   - the editor's error lines, which are partly English in Swedish too;
   - the suffix `.trasig` in the notice about a broken file.
4. Switch back to `svenska` if you prefer.

## 10. Questions

1. **The plan's question.** Within a quarter of an hour of opening the editor, and without help, did you save a level of your own that the game accepted? (yes, at mm:ss / over time, at mm:ss / no: where it stopped)
2. Played from the main menu, did your level play as you built it? (yes / mostly: what differed / no: what)
3. Would you race again, alone, to beat your own best time? (yes / once is enough / no: why)
4. On the levels you played, did gravity do what the description under `Bana` said it would? (all / all but: which / few: which)
5. Does what you carry, equipment and bombs, feel like a choice worth making? (yes / I see it on the display but do not feel it / no difference / I would rather not choose)
6. What did you miss most, or what bothered you most? (one sentence is enough)

**The checks:**

- **T1 Times in part 2.** The clock time of your first test play, and of the save the game accepted. How did the match on your level end?
- **T2 Where you got stuck in part 2.** What you looked for, roughly how long it took, and how you found it, or that you did not. Was the lower part of the side panel out of sight, and did the mouse wheel scroll it (F4)?
- **T3 Test play and back.** Did F5 into the match and Esc back to the editor feel immediate (parts 2 and 7)? (immediate / about a second / two seconds or more: about how long, on which level)
- **T4 Reading a race.** Could you always tell the next gate, the way through it, and where the arrow pointed? With a third player, could you tell the white gate arrow from player 3's white? (always / mostly / lost it: where)
- **T5 How races end, and best times.** (as expected / not: what). Did the results show your best time, `Nytt rekord!`, and `(Ändrade regler)` under Klassisk? (yes / no: what). Which ending do you prefer? (on time / first to the finish / both)
- **T6 Snålskjutsen.** (ran dry: how often / finished with … of 30), (landed on a pad: yes / no), (slings were the cheap way to speed / I used the engine anyway / slings gave nothing), and under Klassisk, if you tried it.
- **T7 Brunnen.** (found the fall through the bottom: yes / only after a while / no), (followed my ship across the wrap: yes / lost it for a moment / lost it)
- **T8 Solvinden.** (plays like a small level / harder to read: what / no), (saw the wind: yes / only its edges / no), (missed a gate: no / yes, it cost about … s), (slow to start: no / yes)
- **T9 The duel levels.** Bastionerna, with two people: was the camp broken within three minutes? (yes, by ramming / by bombs / by shots from outside / no). Gruvan: (fair / harsh: where, under which rules)
- **T10 What the levels draw.** On a pad, could you see your own ship and its nose? Could you tell the fuel, repair and equipment marks apart without their colours? Could you see where a zone that bars firing ends? Could you tell a shield's red core from a red spiked wall? Did you see which walls were rubber (dotted) and which were spiked (red) before you hit them? Could you read Kanalen's currents and their strengths? If you placed a gravity point, could you tell it from a small moon? (yes to all / no: which)
- **T11 Load and the swapping pad.** Did the display's mass and acceleration change with the load, and with each swap on the pad? Did the pad swap on the equipment key, and fill your bombs back? (yes / no: what)
- **T12 The editor.** (all ten opened and looked as in the game / all but: which), the aids (useful / seen but not useful: which / not found: which), the mirror (kept the level symmetric / did not: when)
- **T13 Profiles and the restart.** Name, colour, keys, statistics after a match, and the clash message. After the restart, were the language, the profiles, the best times and your own levels kept? (yes / no: what)
- **T14 English.** (reads well / small things: which / no: what), (nothing cut off or overlapping / cut off or overlapping: where), (what stays Swedish is fine / should not stay Swedish: what)

## 11. Decisions you can give at any time

These are choices the builder made alone in W5, or questions the ADRs leave to you. Each touches something you see in play. Until you answer, what is built stands.

- **A. Walls' material (FX_R11.03).**
  - The property panel gives a wall three numbers (bounce, friction, damage), not a named material such as ice, rubber or spikes. `0053` expected named materials in W5's editor.
  - The 15° snap applies only while you draw a new wall or zone, not to a corner you move or add later (`krav-editor-window-fixes.md`, finding 3).

  (three numbers are enough / named materials to choose from / snap moved corners too)
- **B. Several objects chosen (FX_R11.06).**
  - With several objects chosen, the panel shows only "n föremål valda" and no fields.
  - A field's default is shown only in its tooltip.

  (one object at a time is enough / show the fields they share / show the default on the row)
- **C. The mirror and copies (FX_R11.10).**
  - A copy made with the mirror on gets no image.
  - A level opened again has lost its links, so moving an object leaves its image behind. The mirror button still shows the mirror on.

  (as built / copies get images / reopened levels are linked again)
- **D. What stays Swedish in English (FX_R16.09).** Level names, rule-set names and level descriptions; the editor's English error lines in Swedish; the `.trasig` suffix (`0059`). (as built / English names and descriptions for the shipped levels / errors in the language in force / other)
- **E. The masses (FX_R03.06; `0060`).**
  - The afterburner weighs 0.5 and the brake 0.3.
  - A fighter carries four bombs of 0.5 each, and each bomb uses up one of them. Before W5, bombs were limited only by energy, firing rate and two in the air.

  (as built / other: say what)
- **F. Scarce fuel (FX_R03.09; level critic B4).**
  - A scarce tank is 30 % of the full one, and the engine burns 1 a second at full thrust.
  - The racing bot finishes Snålskjutsen on 14 of its 30 units without landing.
  - Under Klassisk, a sling round a planet that stands still gives no speed.

  (as built / scarcer: try a share of … / a moving body for Klassisk / other)
- **G. "Ändrade regler" (FX_R13.04; `0057`).** A time set under a rule set other than the standard for its mode is marked as changed. Modern is the standard for both the duel and the race, and a level cannot name a standard of its own. (as built / a level names its own standard)
- **H. Giving a level to someone (FX_R11.15).**
  - Your level is the file `~/.fysix2/banor/<name>.json`. The folder is hidden, and the game never shows where it is.
  - A file put in that folder is offered by the game.

  (enough / show where the file lies / import a file from elsewhere)
- **I. A time limit (FX_R09.03, done in the simulation).** Neither rule set has a time limit, and the setup offers none. So a camp on Bastionerna, or a stalemate, can last forever (B1). (as built / a time-limit row in the setup / a limit in Modern duels / change Bastionerna's pads)

Questions the ADRs leave to you that play does not touch are not listed here:
- whether gravity points should carry a ship past the soft speed cap (`0054`);
- the editor's window constants, and whether the flight lab should name a mode (`0058`);
- the frozen interfaces changed by `0059`.

---

*If you are playing, you need read no further, except the form in section 15 and the signature in section 16. No answer is written in below. The answers are yours, and are written in word for word only once you have given them.*

## 12. Traceability: what each part can decide

The status is as in `docs/krav/matris.md` at commit `e854ee2`. "Klar" means the requirement is done on tests; your answer is then an impression on top of that. "Can close" means your signed answer is the evidence that `manuell:` may point at. Whether the requirement is then set to `klar` is for the builder and `kravrevisor` to settle.

| Part or question | Requirement | Status | What your answer can do |
|---|---|---|---|
| Part 2, Q1, Q2 | The plan's W5 check; FX_R01.05 | pågår | **Decides the check.** With Q1 "yes", Q2 "yes" or "mostly", and your signature, it can close FX_R01.05. The audit names this check as what FX_R01.05 lacks (`krav-editor-window.md`, FX_R01.05 row). |
| T3 | FX_R11.01 | pågår | **Can close** the two seconds in the real window, with "immediate" or "about a second". The tests measure the switch in the logic only (`krav-editor-window.md`, finding 6). The rest of the requirement is tested. |
| T1, T2 | FX_R11.03, FX_R11.06, FX_R11.17, FX_R11.24; FX_R18.15 (Bör) | pågår | Inform. Stuck points become fixes. FX_R11.03 and FX_R11.06 also wait for decisions A and B; FX_R11.17 and FX_R11.24 wait for the gate's audit of tests added since the last one. |
| Part 3, Q3, T4, T5 | FX_R09.01.02, FX_R09.05, FX_R09.02, FX_R13.04; FX_R08.14 (W4) | klar | Impression. A "no" becomes a fix. |
| T6, F | FX_R03.09 | pågår | **Can close** with "slings were the cheap way to speed" and F "as built". Otherwise F gives values to try. |
| T8 | FX_R07.02 | pågår | **Can close** the "plays the same" half with "plays like a small level". `WideLevelTest` shows the simulation's half. |
| Q4 (parts 3–5) | FX_R01.08 (Bör) | pågår | **Can close** with "all". "All but" names levels to change; see F9. |
| T7, T9, T10 | Level critic B1, B2, N1, N3, N5, N6; image reviews N3, N4, N5, N8, N9, N11 | findings | Inform: fixes to levels or to how things are drawn. B1 may need decision I. |
| T10 | FX_R07.03.09 (zones); FX_R14.19 (W1; colour and shape) | pågår | Impression. Zones wait for triggers (W7); the service marks differ by colour alone (`bilder-runda-2.md`, N11). |
| Part 6, Q5, T11, E | FX_R03.05 (Bör), FX_R03.06, FX_R03.07, FX_R02.12, FX_R07.03.08 | klar | Impression. E may change the values. |
| T12 | FX_R09.11 | pågår | Adds the real window to "Alla ska gå att öppna i editorn". In the logic it is shown by `EditorWindowTest.everyShippedLevelOpensInTheEditorAndIsSavedAsOwn`, which is not tagged FX_R09.11 (F11). |
| T12 | FX_R11.07, FX_R11.08, FX_R11.17, FX_R11.24 | pågår | Impression; they wait for the gate's audit. |
| T12, C | FX_R11.10 (Bör) | pågår | With decision C. |
| T12 | FX_R11.26 | pågår | Cannot close: missions come in W7. |
| Part 8, T13 | FX_R13.09, FX_R19.09 | pågår | Cannot close: mission progress comes in W7. The restart is an impression. |
| Part 9, T14, D | FX_R16.09 | pågår | **Can close** with "reads well" and an answer to D. |
| H | FX_R11.15 | pågår | A decision, not a check. |
| I | FX_R09.03 | klar | A decision. It bears on B1. |

**Not decided here:**
- FX_R03.15: fuel picked up comes in W6.
- FX_R07.01.
- FX_R07.04: the editor cannot change a loose object's outline, and four orbit fields are stored without effect (`krav-editor-window.md`, finding 3).
- FX_R11.12: goals come in W7.
- FX_R19.10: a broken file is not provoked here.
- FX_R19.04: the window's smoke run measures it. I read `build/smoke/rapport.md` (written 2026-12-02 02:27): main menu at 1.53 s, duel at 0.04 s.

**How the answers are read.**
- Question 1 needs the time. "Yes" without a time, or a general "yes" or "build on", does not answer it.
- A "yes" to a decision you did not try yourself, for example H, is written as given "without your own check" (`docs/adr/0009`).
- **Where the answers go.** They are written into W5's gate report (`docs/waves/W5/grindrapport.md`, written at the gate) under "Beställarens svar", as `docs/adr/0009` says:
  - the question and the answer, word for word;
  - the date, and where the answer was given;
  - nothing beyond what the answer covers.

  You are told that your answer is written in, and where.
- **After the playtest.** The playtest leader reads your answers, the log and the recordings, and writes `docs/waves/W5/spelprov-resultat.md`.

## 13. What the builder cannot judge

- Whether a person can build a level in a quarter of an hour without help, and where they get stuck.
- Whether the editor's canvas, panels, tools and keys feel right, and whether the aids help.
- Whether a race is worth racing again, and which ending is better.
- Whether gravity does on each level what its description says, as felt in a race or a duel.
- Whether a person runs out of fuel on Snålskjutsen, finds the fall in Brunnen, can follow the ship across Brunnen's wrap, can see Solvinden's wind, and can break a camp on Bastionerna.
- Whether the load is felt, and whether the swap on a pad is clear.
- Whether pads, zones, gravity points and wall materials can be read in motion.
- Whether the English reads well and fits.
- How long the switches take in the real window on this screen.

The author of this protocol has read the code, the data and the documents. They have not started the program, seen the screen or heard anything.

## 14. For the builder: what was checked, and findings

**Scope.** Checked 2026-12-02 against commit `e854ee2` on `main`. Every file was read through `git show e854ee2:…`, so other reviewers' changes to the working tree do not affect what I read.
- **Run:** only `git` and a short Python script that summarised the eleven level files (modes, roles, fuel, edges, pads, zones, gravity points, gates and wall materials).
- **Not run:** no Gradle task, no game window, nothing heard.
- **Changed:** nothing in the repository except this file. Nothing was committed.

**Read.**
- **Documents:** the plan's W5 section; the W5 requirements in `krav.yaml` and `matris.md`; `docs/adr/0052`–`0061`; W4's protocol and the start of its gate report.
- **Reports:** every report in `docs/waves/W5/`, including `banor.md`, `banor-flyglabb.md`, `bilder.md`, `bilder-runda-2.md`, `bilder-lab-screen.md`, `krav-editor-window.md`, `krav-editor-window-fixes.md` and `arkitekturvakt-sprak.md`. Also `build/smoke/rapport.md`.
- **Data:** the eleven levels; `assets/data/editor/defaults.json`; `settings.json`, `tuning.json`, `rules/modern.json`, `rules/klassisk.json`, `ships/fighter.json` and `weapons/bomb.json`; `assets/text/sv.json` and `en.json`.
- **On this computer:** `~/.fysix2/settings.json`, version 1, with no bomb key. `~/.fysix2/` holds no `banor/`, `rekord.json` or `profiler.json` yet.
- **Code:** as in the table below.
- **History:** `git log` and `git diff --stat` from `e393311`, the commit the level critic reviewed, to `e854ee2`.

| Claim in the protocol | Where (read, not run) |
|---|---|
| Main menu: `Spela`, `Flyglabb`, `Editor`, `Inställningar`, `Profiler`, `Avsluta` | `GameFlow.java` 769–776, 400–415 |
| The setup's rows: `Läge`, `Bana`, `Regler`, `Serie`, then four rows per player, then `Starta`; Left and Right change a row; the cursor starts at the top and skips rows that cannot be chosen | `DuelSetup.java` 232–331; `MenuList.java`; the menu path in `build/smoke/rapport.md` |
| The setup's choices are kept until the editor saves an own level, which rebuilds the setup | `GameFlow.java` 570–575, `makeSetup` |
| A person's seat cycles: guest, each free profile, bot, nobody; in a race a bot is the racing bot | `DuelSetup.java` 95–122; `0057` |
| Results: only `Till menyn` once a one-match series is won | `GameFlow.java` 782–787 |
| `Språk` is second from the bottom of the settings; `Andra vapnet` is in each player's controls | `SettingsEditor.java` 40–69, `controlRows` |
| A missing key is filled in from the shipped settings when no player uses it | `SettingsEditor.java` 257–287; `assets/data/settings.json` |
| The editor opens with a new level: the defaults' fields and four start points, no objects | `EditorModel.java` 168–173; `EditorDefaults.java` 29; `Levels.settings` |
| The editor's title, keys, tools and help line | `EditorModel.java` 86–103, 183–186, 398–452; `sv.json` (`editor.help`) |
| `Spara som egen` takes its name from a bare field; Ctrl+S on a new level says "Ge banan ett namn…"; the status lines after saving | `EditorScreen.java` 68, 164–175; `EditorModel.java` 876–921 |
| A key typed while a field has focus goes to the field; Esc lets go of it | `EditorScreen.java` 208–216 |
| A test play is player 1 alone, a race when the level has gates for one, under the mode's standard rules; Esc goes back | `GameMatch.java` 171–200; `GameFlow.java` 283–292, 541–560 |
| A duel with one team at the start ends only when no ship is left | `Duel.java` 39–49 |
| Only a pad with `equipment` swaps equipment and fills bombs | `World.java` 335, 358–375; `0060` |
| Profiles: the rows, colours, `Ta tangenterna från spelare`, the clash message; saved at every change | `GameFlow.java` 366–381, 417–449, 605–627, 799–806; `ProfileStore.java` 80–125 |
| The level data quoted in parts 4–6 | `assets/levels/*.json`; `tuning.json` lines 27–37 |

**Computed, not run.**
- **The masses** in part 6: hull 10, fuel 100 × 0.01, afterburner 0.5 or brake 0.3, and bombs of 0.5 each. The engine force 2,200 divided by the mass gives the acceleration (`fighter.json`, `bomb.json`). The image review read 13.5 and 163 on screen (`bilder.md`).

**Assumed.**
- That `tee` passes the game's log through, as W4 assumed.
- That libGDX names keys by their place on an American keyboard (W4's F4).

**Not checked.**
- Whether the side panel's lower part is visible on this screen in full screen.
- Whether the wheel scrolls the panel or zooms the canvas when the mouse is over the panel (F4).
- How long anything takes in the real window, apart from the smoke run's two figures.

No obstacles (*Hinder*) and no defects (*Brister*). Severity: **Notering** (note).

| No. | Severity | What | Where | Why it matters, and proposal |
|---|---|---|---|---|
| F1 | Notering | No shipped level has a pad that changes equipment, so no shipped level lets a player swap equipment or refill bombs. A ship gets its chosen bombs back only when it comes back after being destroyed | Pads' `services`: `gruvan.json` 404, 415 and `bastionerna.json` 297–330 (fuel and repair); `snalskjutsen.json` 78, 88 (fuel); `World.java` 335, 370 | The swap is a W5 feature (FX_R03.07, FX_R02.12, FX_R07.03.08, all `klar`), but no shipped play shows it. Part 6 has the customer build such a pad after the core. Proposal: give one shipped level a pad with `equipment`. Gruvan's ledges are a candidate; on Bastionerna it would change the camp |
| F2 | Notering | After the editor saves an own level, leaving it rebuilds the setup. Mode, level, seats, equipment and bombs go back to their defaults | `GameFlow.java` 570–575 (`setup = makeSetup(data)`) | A player back from the editor finds their seats reset. Part 2 warns the customer. Proposal: keep the choices and only refresh the level lists |
| F3 | Notering | A new level is named "New level", in English. `Spara som egen` uses the typed name for the file only | `assets/data/editor/defaults.json` line 3; `EditorModel.java` 889–901; `GameData.java` 233–238 (the setup lists the level's `name`) | Unless the player changes `Namn` in the panel, every own level appears in the Swedish setup as "New level (egen)", and two of them cannot be told apart (FX_R16.09). Part 2 asks the customer to note the name shown. Proposal: let `Spara som egen` also set the level's name while it still has the default, and make the default name a text |
| F4 | Notering | The field for `Spara som egen` has no label or hint: it is a bare text field left of the button, at the bottom of the side panel. At 1280 × 720 it lies below the panel's fold (`krav-editor-window.md`, finding 9). Whether the wheel scrolls the panel there is not checked; a wheel turn that no widget handles zooms the canvas | `EditorScreen.java` 68, 170–175, 264–270 | Saving as one's own is the core's last step; if it cannot be found, question 1 fails there. Ctrl+S on a new level does say "Ge banan ett namn och spara den som egen." (`EditorModel.java` 876–879). No proposal before the playtest, because this is what the core tests. T2 records it |
| F5 | Notering | W4's protocol's counted key presses no longer fit `e854ee2`. The main menu now has `Editor` enabled and a `Profiler` row, so W4's "`Inställningar` (Down twice)" opens the editor. The setup has a fourth row per player (`bomber`), so W4's "Down seven times to `Spelare 2`" lands on player 1's bombs | `GameFlow.java` 769–776, against `81e39d2`'s 394–398; `DuelSetup.java` 232–285; `docs/waves/W4/spelprov.md` lines 62, 91, 110–113, 129 | The customer will play W4 after W9. W4's line 5 already asks for a re-check; this says it is needed now. Proposal: name rows rather than count presses |
| F6 | Notering | When this was written, `docs/waves/W5/` held no report by the telemetry analyst or the flight-lab judge for W5. The only flight-lab file is the level critic's narrow review of the lab's start point | `docs/waves/W5/` | Their questions for the playtest are not here. Add them when their reports come. Likely candidates: the racing bot on Brunnen and Solvinden, and the bomb against a camper |
| F7 | Notering | This protocol is for `e854ee2`, and the customer will play after W9. The parts most likely to move: the setup's rows (W6 bots, W8 ship classes and modes), the main menu, and the editor's tools (W6 paths and groups, W7 forms) | Plan, W6–W9 | The core's question holds whatever the editor holds then, but a larger editor can make a quarter of an hour harder or easier. Proposal: before the customer plays, re-check every key press and on-screen word, and update parts 3–9 |
| F8 | Notering | The level critic's B1 (the camp on Bastionerna) is unchanged: `bastionerna.json` and both rule sets have not changed since `e393311`, both rule sets have `timeLimit` 0, and the setup has no row for a time limit | `git diff --stat e393311 e854ee2`; `rules/*.json`; `DuelSetup.java` 232–285 | Only two people can answer it (part 5). Alone, T9's first half stays open, and B1 with it |
| F9 | Notering | Tvillingarna's description still states its role only by implication ("Mellan dem tar den som slungar sig runt en planet farten."). The other nine say "Gravitationen är …" | `tvillingarna.json` (`description`); `banor.md`, N8; `bilder-runda-2.md`, N7 | FX_R01.08 (Bör) asks for the role "angiven i banans beskrivning". Question 4 may come back "all but Tvillingarna". Rewording it changes `game-setup.png` |
| F10 | Notering | A test play of a duel level puts player 1 alone on it, and that duel ends only when the ship has lost every life, or on Esc. Its fighter also starts with no equipment, while the setup starts every player with the afterburner. The test-play pilot is built with `Pilot(ship, team, lives)`, which gives `Ability.NONE` | `GameMatch.java` 171–200; `Pilot.java` 72–73; `DuelSetup.java` 132–136; `Duel.java` 39–49 | A builder can test flying in the editor but not fighting, and flies a little lighter than in the game (13.0 against 13.5, computed), without the afterburner. For this reason, part 2 has the customer play one match from the main menu against the bot. Proposal: test play with the setup's default load, and with a bot once W6 brings selectable bots |
| F11 | Notering | FX_R09.11's last sentence, "Alla ska gå att öppna i editorn", is shown in the logic by `EditorWindowTest.everyShippedLevelOpensInTheEditorAndIsSavedAsOwn`. That test is tagged FX_R11.26, FX_R11.02 and FX_R11.15, not FX_R09.11 | `EditorWindowTest.java` 91–93; `matris.md`, FX_R09.11 row | For `kravrevisor`. T12 adds the real window |

## 15. Answers

*No answer is written in.* Copy the form, fill in what you like, and give it in the chat or in `docs/waves/W5/spelprov-anteckningar.md`.

```
Date:              Played by: (alone / with …)       Build (commit):
Computer, screen:  (for example: MacBook, built-in screen, full screen)
First try of part 2, or a later one:
Part 2 times:      first test play mm:ss    accepted mm:ss    the name the setup showed:
1:
2:
3:
4:
5:
6:
T1:      T2:
T3:      T4:      T5:
T6:      T7:      T8:
T9:      T10:
T11:     T12:     T13:     T14:
A:  B:  C:  D:  E:  F:  G:  H:  I:
Anything else:
```

## 16. Signature

This is the human check for W5 in `docs/genomforandeplan.md`: *Bygg en spelbar bana på en kvart, utan hjälp.*

**Not signed.** Nothing in this protocol is approved.

```
Answered and signed by the customer: ______________________________

Date: ______________     Answers given in: (the chat / spelprov-anteckningar.md)
```

Only you sign. The gate report (`/vaggrind W5`) has the same line. If you answer in the chat, the builder copies your words into both places, as `docs/adr/0009` says, and tells you where.
